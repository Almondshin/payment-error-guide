package io.github.almondshin.errorguide.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(Users users, Gemini gemini) {

	public record Users(String agentPassword, String adminPassword) {
	}

	public record Gemini(String apiKey, String model, String baseUrl) {

		public boolean enabled() {
			return apiKey != null && !apiKey.isBlank();
		}

		/** Keeps the key out of logs if the settings are ever printed. */
		@Override
		public String toString() {
			return "Gemini[model=" + model + ", enabled=" + enabled() + "]";
		}

	}

}
