package io.github.almondshin.errorguide.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import io.github.almondshin.errorguide.TestcontainersConfiguration;
import io.github.almondshin.errorguide.catalog.ErrorCodeRepository;
import io.github.almondshin.errorguide.diagnosis.AiReportException;
import io.github.almondshin.errorguide.diagnosis.Diagnosis;
import io.github.almondshin.errorguide.diagnosis.DiagnosisRepository;
import io.github.almondshin.errorguide.diagnosis.GeminiReportWriter;
import io.github.almondshin.errorguide.diagnosis.Notice;
import io.github.almondshin.errorguide.diagnosis.Report;
import io.github.almondshin.errorguide.diagnosis.ReportRequest;
import io.github.almondshin.errorguide.resolution.ResolutionCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Runs the whole application against a real PostgreSQL. Only the AI call is replaced. */
@SpringBootTest(properties = { "AGENT_PASSWORD=agent-test", "ADMIN_PASSWORD=admin-test" })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ApplicationTest {

	private static final RequestPostProcessor AGENT = user("agent").roles("AGENT");

	private static final RequestPostProcessor ADMIN = user("admin").roles("AGENT", "ADMIN");

	@Autowired
	MockMvc mvc;

	@Autowired
	DiagnosisRepository diagnoses;

	@Autowired
	ErrorCodeRepository errorCodes;

	@Autowired
	ResolutionCaseRepository cases;

	@MockitoBean
	GeminiReportWriter ai;

	@ParameterizedTest
	@ValueSource(strings = { "/", "/diagnoses", "/errors", "/cases", "/errors/new" })
	void requiresLogin(String path) throws Exception {
		mvc.perform(get(path)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/", "/diagnoses", "/errors", "/errors?q=PAY-2", "/errors/new", "/errors/1/edit", "/cases",
			"/cases/new?errorCode=PAY-2001", "/cases/1/edit" })
	void showsEveryPageToAdmins(String path) throws Exception {
		mvc.perform(get(path).with(ADMIN)).andExpect(status().isOk());
	}

	@Test
	void showsLoginPage() throws Exception {
		mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("비밀번호")));
	}

	@Test
	void agentsCanReadButNotChangeTheCatalog() throws Exception {
		mvc.perform(get("/errors").with(AGENT))
			.andExpect(status().isOk())
			.andExpect(content().string(not(containsString("/errors/1/delete"))));
		mvc.perform(get("/errors/new").with(AGENT)).andExpect(status().isForbidden());
		mvc.perform(post("/errors/1/delete").with(AGENT).with(csrf())).andExpect(status().isForbidden());
		mvc.perform(post("/cases/1/delete").with(AGENT).with(csrf())).andExpect(status().isForbidden());
		assertThat(errorCodes.existsById(1L)).isTrue();
	}

	@Test
	void rejectsRequestsWithoutCsrfToken() throws Exception {
		mvc.perform(post("/errors/1/delete").with(ADMIN)).andExpect(status().isForbidden());
	}

	@Test
	void masksTheLogBeforeSendingAndStoringIt() throws Exception {
		given(ai.enabled()).willReturn(true);
		given(ai.write(any())).willReturn(report("요약"));

		Diagnosis saved = diagnose("PAY-2001 card=4111111111111111 phone=010-1234-5678");

		ArgumentCaptor<ReportRequest> sent = ArgumentCaptor.forClass(ReportRequest.class);
		verify(ai).write(sent.capture());
		assertThat(sent.getValue().maskedLog()).isEqualTo("PAY-2001 card=[CARD] phone=[PHONE]");
		assertThat(sent.getValue().pastCases()).hasSize(2);
		assertThat(saved.getMaskedLog()).isEqualTo("PAY-2001 card=[CARD] phone=[PHONE]");
		assertThat(saved.getSource()).isEqualTo(Diagnosis.Source.AI);
	}

	@Test
	void fallsBackToTheGuideWhenAiFails() throws Exception {
		given(ai.enabled()).willReturn(true);
		given(ai.write(any())).willThrow(new AiReportException(Notice.AI_QUOTA, "quota", null));

		Diagnosis saved = diagnose("ERROR PAY-3001 timeout");

		assertThat(saved.getSource()).isEqualTo(Diagnosis.Source.GUIDE);
		assertThat(saved.getEvidence()).containsExactly("ERROR PAY-3001 timeout");
		assertThat(saved.getActions()).hasSize(2);
		mvc.perform(get("/diagnoses/" + saved.getId()).with(AGENT))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString(Notice.AI_QUOTA.getText())));
	}

	@Test
	void escapesHtmlFromTheAi() throws Exception {
		given(ai.enabled()).willReturn(true);
		given(ai.write(any())).willReturn(report("<script>alert(1)</script>"));

		Diagnosis saved = diagnose("PAY-2001");

		mvc.perform(get("/diagnoses/" + saved.getId()).with(AGENT))
			.andExpect(content().string(containsString("&lt;script&gt;alert(1)")))
			.andExpect(content().string(not(containsString("<script>alert(1)"))));
	}

	@Test
	void asksForACodeWhenTheLogHasNone() throws Exception {
		mvc.perform(post("/diagnoses").with(AGENT).with(csrf()).param("code", "").param("rawLog", "timeout"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("등록된 오류코드를 찾지 못했습니다")));
		assertThat(diagnoses.count()).isZero();
	}

	@Test
	void keepsACodeThatCasesStillUse() throws Exception {
		Long id = errorCodes.findByCode("PAY-2001").orElseThrow().getId();
		mvc.perform(post("/errors/" + id + "/delete").with(ADMIN).with(csrf())).andExpect(redirectedUrl("/errors"));
		assertThat(errorCodes.existsById(id)).isTrue();
	}

	@Test
	void validatesAndCreatesErrorCodes() throws Exception {
		long before = errorCodes.count();
		mvc.perform(newCode("PAY-1001")).andExpect(content().string(containsString("이미 등록된 코드입니다")));
		mvc.perform(newCode("1001")).andExpect(content().string(containsString("PAY-1234 형식")));
		assertThat(errorCodes.count()).isEqualTo(before);

		mvc.perform(newCode("PAY-9001")).andExpect(redirectedUrl("/errors"));
		assertThat(errorCodes.existsByCode("PAY-9001")).isTrue();
	}

	@Test
	void masksCasesAndRecordsWhoWroteThem() throws Exception {
		mvc.perform(post("/cases").with(ADMIN)
			.with(csrf())
			.param("errorCode", "PAY-4001")
			.param("symptom", "a@example.com 고객 문의")
			.param("resolution", "다른 카드 안내")).andExpect(redirectedUrl("/cases"));

		var saved = cases.findTop3ByErrorCodeOrderByIdDesc("PAY-4001").getFirst();
		assertThat(saved.getSymptom()).isEqualTo("[EMAIL] 고객 문의");
		assertThat(saved.getCreatedBy()).isEqualTo("admin");
	}

	private Diagnosis diagnose(String log) throws Exception {
		mvc.perform(post("/diagnoses").with(AGENT).with(csrf()).param("code", "").param("rawLog", log))
			.andExpect(status().is3xxRedirection());
		return diagnoses.findAll().getLast();
	}

	private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder newCode(String code) {
		return post("/errors").with(ADMIN)
			.with(csrf())
			.param("code", code)
			.param("title", "이름")
			.param("layer", "NETWORK")
			.param("flowStep", "승인 요청")
			.param("cause", "원인")
			.param("action", "조치")
			.param("customerMessage", "안내");
	}

	private static Report report(String summary) {
		return new Report(summary, "원인", List.of("조치"), List.of(), "안내", 10);
	}

}
