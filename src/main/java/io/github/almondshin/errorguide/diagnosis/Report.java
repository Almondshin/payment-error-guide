package io.github.almondshin.errorguide.diagnosis;

import java.util.List;

/**
 * @param evidence lines or phrases copied from the masked log
 * @param totalTokens null when no AI was used
 */
public record Report(String summary, String likelyCause, List<String> actions, List<String> evidence,
		String customerMessage, Integer totalTokens) {
}
