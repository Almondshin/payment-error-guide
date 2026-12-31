package io.github.almondshin.errorguide.masking;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class LogMaskerTest {

	private final LogMasker masker = new LogMasker();

	@ParameterizedTest
	@CsvSource(delimiter = '|', quoteCharacter = '`', value = {
			"card=4111 1111 1111 1111 declined | card=[CARD] declined",
			"card=4111-1111-1111-1111 | card=[CARD]",
			"phone 010-1234-5678 | phone [PHONE]",
			"phone 01012345678 | phone [PHONE]",
			"phone +82 10-1234-5678 | phone [PHONE]",
			"mail to test.user+a@example.co.kr now | mail to [EMAIL] now",
			"id 900101-1234567 | id [ID_NUMBER]",
			"Authorization: Bearer abc.def-123456 | Authorization: Bearer [SECRET]",
			"{\"accessToken\":\"abc123\",\"amount\":1000} | {\"accessToken\":[SECRET],\"amount\":1000}",
			"apiKey=sk_test_1&amount=10 | apiKey=[SECRET]&amount=10",
			"password: hunter2, next | password: [SECRET], next",
			"{\"customerName\":\"홍길동\"} | {\"customerName\":[NAME]}" })
	void masksKnownPatterns(String input, String expected) {
		assertThat(masker.mask(input)).isEqualTo(expected);
	}

	@ParameterizedTest
	@ValueSource(strings = { "PAY-2001 orderId=20261214102107 amount=15000", "2026-12-14 10:21:07.123 ERROR timeout",
			"orderId=1234567890123456" })
	void keepsValuesNeededForDiagnosis(String log) {
		assertThat(masker.mask(log)).isEqualTo(log);
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = "  ")
	void returnsEmptyTextForNoLog(String log) {
		assertThat(masker.mask(log)).isEmpty();
	}

	@Test
	void masksEveryLine() {
		assertThat(masker.mask("a@example.com\n010-1234-5678")).isEqualTo("[EMAIL]\n[PHONE]");
	}

}
