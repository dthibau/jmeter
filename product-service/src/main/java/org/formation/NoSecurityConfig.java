package org.formation;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Version sans sécurité (appli.security.enabled=false, profil Maven
 * sans-securite) : toutes les requêtes sont autorisées, sans authentification.
 * Utilisée par les premiers TPs.
 */
@Configuration
@ConditionalOnProperty(name = "appli.security.enabled", havingValue = "false")
public class NoSecurityConfig {

	@Bean
	public SecurityFilterChain permitAllFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
			.csrf(csrf -> csrf.disable());
		return http.build();
	}

	/**
	 * /api/authenticate reste disponible (inutile dans ce mode).
	 */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}
}
