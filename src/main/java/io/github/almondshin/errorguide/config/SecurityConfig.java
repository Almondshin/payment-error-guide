package io.github.almondshin.errorguide.config;

import java.time.Clock;
import java.time.ZoneId;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AppProperties.class)
class SecurityConfig {

	private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/app.css", "/app.js", "/error").permitAll()
				// Agents read the catalog and cases. Only admins change them.
				.requestMatchers(HttpMethod.GET, "/errors", "/cases").authenticated()
				.requestMatchers("/errors/**", "/cases/**").hasRole("ADMIN")
				.anyRequest().authenticated())
			.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/"))
			.logout(logout -> logout.logoutSuccessUrl("/login?logout"))
			.headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
					"default-src 'none'; style-src 'self'; script-src 'self'; img-src 'self' data:; font-src 'self'; "
							+ "form-action 'self'; base-uri 'none'; frame-ancestors 'none'")))
			.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	UserDetailsService users(AppProperties properties, PasswordEncoder encoder) {
		return new InMemoryUserDetailsManager(
				user("agent", properties.users().agentPassword(), encoder, "AGENT"),
				user("admin", properties.users().adminPassword(), encoder, "AGENT", "ADMIN"));
	}

	private static UserDetails user(String name, String password, PasswordEncoder encoder, String... roles) {
		if (password == null || password.isBlank()) {
			password = UUID.randomUUID().toString();
			log.warn("No password set for '{}'. Generated for this run only: {}", name, password);
		}
		return User.withUsername(name).password(encoder.encode(password)).roles(roles).build();
	}

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	/** Used by the templates to show stored UTC times. */
	@Bean
	ZoneId displayZone() {
		return ZoneId.of("Asia/Seoul");
	}

}
