package org.formation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest(properties = "appli.security.enabled=false")
class ProductServiceSansSecuriteTests {

	@Autowired
	ApplicationContext context;

	@Test
	void contextLoadsWithoutSecurity() {
		assertThat(context.getBeansOfType(NoSecurityConfig.class)).hasSize(1);
		assertThat(context.getBeansOfType(SecurityConfig.class)).isEmpty();
	}
}
