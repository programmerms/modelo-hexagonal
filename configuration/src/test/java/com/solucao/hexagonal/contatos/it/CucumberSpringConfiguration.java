package com.solucao.hexagonal.contatos.it;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import io.cucumber.spring.CucumberContextConfiguration;

/**
 * Única classe com {@code @CucumberContextConfiguration} deste módulo (o cucumber-spring não
 * aceita mais de uma). Sem {@code classes=}: o {@code @SpringBootTest} encontra
 * {@code ContatosApplication} subindo pelo pacote a partir daqui, igual ao ContatoControllerIT
 * original. {@code @Testcontainers}/{@code @Container} e {@code WireMockExtension} são
 * mecanismos da JUnit Jupiter e não participam do ciclo de vida do Cucumber, por isso tanto o
 * container quanto o servidor WireMock nascem como singletons estáticos (padrão documentado
 * pelo Testcontainers; o Ryuk continua limpando o container ao fim da JVM mesmo sem a extensão).
 */
@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

	@ServiceConnection
	static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

	public static final WireMockServer WIRE_MOCK = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

	static {
		POSTGRES.start();
		WIRE_MOCK.start();
	}

	@DynamicPropertySource
	static void registerViaCepUrl(final DynamicPropertyRegistry registry) {
		registry.add("viacep.url", WIRE_MOCK::baseUrl);
	}
}
