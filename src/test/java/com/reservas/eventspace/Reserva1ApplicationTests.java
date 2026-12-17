package com.reservas.eventspace;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@SpringBootTest
class Reserva1ApplicationTests {

	@Autowired
	private CorsConfigurationSource corsConfigurationSource;

	@Test
	void contextLoads() {
	}

	@Test
	void corsAllowsTheAngularDevelopmentOriginAndLoginPreflight() {
		MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/usuario/login");
		CorsConfiguration configuration = corsConfigurationSource.getCorsConfiguration(request);

		assertThat(configuration).isNotNull();
		assertThat(configuration.getAllowedOrigins()).contains("http://localhost:4200");
		assertThat(configuration.getAllowedMethods()).contains("OPTIONS", "POST");
		assertThat(configuration.getAllowedHeaders()).contains("Content-Type", "Authorization");
	}

}
