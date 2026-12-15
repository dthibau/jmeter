package org.formation;

import org.formation.jwt.JWTFilter;
import org.formation.jwt.TokenProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

/**
 * Configuration Spring Security. Deux chaînes de filtres :
 * <ul>
 * <li>API REST (/api/**) : stateless, authentification par jeton JWT obtenu
 * via /api/authenticate</li>
 * <li>Application Web (toutes les URLs ne contenant pas "api") : formulaire de
 * login, session HTTP</li>
 * </ul>
 * Les utilisateurs sont fournis par
 * {@link org.formation.service.UserDetailServiceImpl}.
 */
@Configuration
@ConditionalOnProperty(name = "appli.security.enabled", havingValue = "true", matchIfMissing = true)
public class SecurityConfig {

	@Bean
	@Order(1)
	public SecurityFilterChain apiFilterChain(HttpSecurity http, TokenProvider tokenProvider) throws Exception {
		http.securityMatcher("/api/**")
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/api/authenticate").permitAll()
				.anyRequest().authenticated())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.addFilterBefore(new JWTFilter(tokenProvider), UsernamePasswordAuthenticationFilter.class)
			.csrf(csrf -> csrf.disable());
		return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
		http.securityMatcher(new RegexRequestMatcher("^((?!api).)*$", null))
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/error", "/webjars/**").permitAll()
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")
				.permitAll())
			.logout(logout -> logout
				.logoutUrl("/logout")
				.invalidateHttpSession(true)
				.permitAll());
		return http.build();
	}

	/**
	 * Exposé pour {@link org.formation.controller.rest.UserJWTController}.
	 */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}
}
