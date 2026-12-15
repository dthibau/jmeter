package org.formation;

import org.formation.jwt.JWTFilter;
import org.formation.jwt.TokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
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
public class SecurityConfig {

	@Bean
	@Order(1)
	public SecurityFilterChain apiFilterChain(HttpSecurity http, TokenProvider tokenProvider) throws Exception {
		http.antMatcher("/api/**")
			.authorizeHttpRequests(authorize -> authorize
				.antMatchers("/api/authenticate").permitAll()
				.anyRequest().authenticated())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.addFilterBefore(new JWTFilter(tokenProvider), UsernamePasswordAuthenticationFilter.class)
			.csrf(csrf -> csrf.disable());
		return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
		http.requestMatcher(new RegexRequestMatcher("^((?!api).)*$", null))
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(authorize -> authorize
				.antMatchers("/error").permitAll()
				.anyRequest().authenticated())
			.formLogin(form -> {})
			.logout(logout -> logout
				.logoutUrl("/logout")
				.invalidateHttpSession(true)
				.permitAll());
		return http.build();
	}

	/**
	 * Déclaré en tant que bean afin qu'il reçoive le MessageSource de
	 * l'application : les messages d'erreur restent ceux par défaut ("Bad
	 * credentials"), indépendamment de la locale du serveur. Les TPs JMeter
	 * vérifient ce message.
	 */
	@Bean
	public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		return provider;
	}

	/**
	 * Exposé pour {@link org.formation.controller.rest.UserJWTController}.
	 */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}
}
