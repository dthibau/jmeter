package org.formation;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * Documentation OpenAPI 3 (springdoc) :
 * <ul>
 * <li>UI : /swagger-ui.html</li>
 * <li>JSON : /v3/api-docs</li>
 * </ul>
 */
@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI productServiceOpenAPI() {
		return new OpenAPI().info(new Info().title("Product Service API").version("0.0.1-SNAPSHOT"));
	}

	@Bean
	public GroupedOpenApi swaggerApi() {
		return GroupedOpenApi.builder()
				.group("product-service-api")
				.packagesToScan("org.formation.controller.rest")
				.build();
	}
}
