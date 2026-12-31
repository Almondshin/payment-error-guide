package io.github.almondshin.errorguide.diagnosis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;
import java.util.Map;

import io.github.almondshin.errorguide.catalog.ErrorCode;
import io.github.almondshin.errorguide.catalog.ErrorCodeForm;
import io.github.almondshin.errorguide.catalog.Layer;
import io.github.almondshin.errorguide.config.AppProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

class GeminiReportWriterTest {

	private static final String LOG = "ERROR PAY-2001 signature mismatch";

	private final JsonMapper json = JsonMapper.builder().build();

	private final RestClient.Builder builder = RestClient.builder();

	private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

	private final GeminiReportWriter writer = new GeminiReportWriter(new AppProperties(null,
			new AppProperties.Gemini("test-key", "test-model", "https://ai.test")), builder, json);

	@Test
	void sendsKeyInHeaderAndAsksForNoStorage() {
		server.expect(requestTo("https://ai.test/v1beta/interactions"))
			.andExpect(header("x-goog-api-key", "test-key"))
			.andExpect(jsonPath("$.model").value("test-model"))
			.andExpect(jsonPath("$.store").value(false))
			.andRespond(withSuccess(response(report(List.of("다시 서명합니다."), List.of())), MediaType.APPLICATION_JSON));

		Report report = writer.write(request());

		assertThat(report.summary()).isEqualTo("서명 오류입니다.");
		assertThat(report.actions()).containsExactly("다시 서명합니다.");
		assertThat(report.totalTokens()).isEqualTo(42);
		server.verify();
	}

	@Test
	void dropsEvidenceThatIsNotInTheLog() {
		respondWith(response(report(List.of("확인"), List.of("signature mismatch", "clientId=9999"))));

		assertThat(writer.write(request()).evidence()).containsExactly("signature mismatch");
	}

	@ParameterizedTest
	@CsvSource({ "429, AI_QUOTA", "400, AI_FAILED", "503, AI_FAILED" })
	void reportsHttpErrors(int status, Notice notice) {
		server.expect(requestTo("https://ai.test/v1beta/interactions"))
			.andRespond(withStatus(HttpStatus.valueOf(status)));

		assertFailsWith(notice);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "not json", "{}", "{\"status\":\"failed\"}", "{\"status\":\"completed\",\"steps\":[]}" })
	void rejectsUnusableResponses(String body) {
		respondWith(body);

		assertFailsWith(Notice.AI_FAILED);
	}

	@Test
	void rejectsReportWithoutActions() {
		respondWith(response(report(List.of(), List.of())));

		assertFailsWith(Notice.AI_FAILED);
	}

	private void assertFailsWith(Notice notice) {
		assertThatThrownBy(() -> writer.write(request())).isInstanceOfSatisfying(AiReportException.class, ex -> {
			assertThat(ex.getNotice()).isEqualTo(notice);
			assertThat(ex.getMessage()).doesNotContain("test-key");
		});
	}

	private void respondWith(String body) {
		server.expect(requestTo("https://ai.test/v1beta/interactions"))
			.andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
	}

	private String response(Map<String, Object> report) {
		return json.writeValueAsString(Map.of("status", "completed", "steps",
				List.of(Map.of("type", "model_output", "content",
						List.of(Map.of("type", "text", "text", json.writeValueAsString(report))))),
				"usage", Map.of("total_tokens", 42)));
	}

	private static Map<String, Object> report(List<String> actions, List<String> evidence) {
		return Map.of("summary", "서명 오류입니다.", "likelyCause", "키가 다릅니다.", "actions", actions, "evidence", evidence,
				"customerMessage", "잠시 후 다시 시도해 주세요.");
	}

	private static ReportRequest request() {
		ErrorCode error = new ErrorCode("PAY-2001",
				new ErrorCodeForm("PAY-2001", "서명 불일치", Layer.SECURITY, "요청 검증", "원인", "조치", "안내"));
		return new ReportRequest(error, List.of(), LOG);
	}

}
