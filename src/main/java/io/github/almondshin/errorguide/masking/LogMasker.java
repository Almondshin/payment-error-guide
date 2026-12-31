package io.github.almondshin.errorguide.masking;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * Removes personal and secret values from a log. It runs before the log is stored or sent to the AI.
 * It works on known patterns, so it lowers the risk but cannot promise to catch everything.
 */
@Component
public class LogMasker {

	private static final Pattern AUTH_HEADER = Pattern.compile("(?i)\\b(Bearer|Basic)\\s+[A-Za-z0-9._~+/=-]{6,}");

	private static final Pattern SECRET_FIELD = Pattern.compile(
			"(?i)([\\w-]*(?:password|passwd|secret|token|api[_-]?key|signature|cvc|cvv)\"?\\s*[:=]\\s*)(\"[^\"]*\"|[^\\s,;&}\\]]+)");

	private static final Pattern NAME_FIELD = Pattern.compile(
			"(?i)((?:customer|buyer|payer|user|holder|card_?holder|receiver)_?name\"?\\s*[:=]\\s*)(\"[^\"]*\"|[^\\s,;&}\\]]+)");

	private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+");

	private static final Pattern RESIDENT_NUMBER = Pattern.compile("(?<!\\d)\\d{6}-?[1-8]\\d{6}(?!\\d)");

	private static final Pattern PHONE = Pattern
		.compile("(?<!\\d)(?:\\+82[ -]?1[016-9]|01[016-9])[ -]?\\d{3,4}[ -]?\\d{4}(?!\\d)");

	private static final Pattern CARD_CANDIDATE = Pattern.compile("(?<!\\d)\\d(?:[ -]?\\d){12,18}(?!\\d)");

	public String mask(String text) {
		if (text == null || text.isBlank()) {
			return "";
		}
		String masked = AUTH_HEADER.matcher(text).replaceAll("$1 [SECRET]");
		masked = SECRET_FIELD.matcher(masked).replaceAll("$1[SECRET]");
		masked = NAME_FIELD.matcher(masked).replaceAll("$1[NAME]");
		masked = EMAIL.matcher(masked).replaceAll("[EMAIL]");
		// Cards go first: a 16-digit card can contain something that looks like a phone number.
		masked = CARD_CANDIDATE.matcher(masked)
			.replaceAll(m -> isCardNumber(m.group()) ? "[CARD]" : Matcher.quoteReplacement(m.group()));
		masked = RESIDENT_NUMBER.matcher(masked).replaceAll("[ID_NUMBER]");
		return PHONE.matcher(masked).replaceAll("[PHONE]");
	}

	/** Luhn check, so that long order numbers and timestamps stay readable. */
	private static boolean isCardNumber(String candidate) {
		String digits = candidate.replaceAll("\\D", "");
		int sum = 0;
		for (int i = 0; i < digits.length(); i++) {
			int d = digits.charAt(digits.length() - 1 - i) - '0';
			if (i % 2 == 1) {
				d = d * 2 > 9 ? d * 2 - 9 : d * 2;
			}
			sum += d;
		}
		return sum % 10 == 0;
	}

}
