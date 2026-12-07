package com.solucao.hexagonal.contatos.it;

import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;

/**
 * Hooks genéricos deste módulo: reseta os stubs antes de cada cenário (servidor é singleton
 * estático, compartilhado por toda a execução da suíte) e encerra o WireMock ao fim de todos os
 * cenários.
 */
public class WireMockHooks {

	@Before
	public void resetWireMock() {
		CucumberSpringConfiguration.WIRE_MOCK.resetAll();
	}

	@AfterAll
	public static void stopWireMock() {
		CucumberSpringConfiguration.WIRE_MOCK.stop();
	}
}
