package com.solucao.hexagonal.contatos.application.core.domain.contato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.solucao.hexagonal.contatos.application.core.exception.CepInvalidoException;

class EnderecoTest {

	@DisplayName("Given valid cep When criar Then create endereco")
	@Test
	void givenValidCepWhenCriarThenCreateEndereco() {
		final var actual = Endereco.criar("01310100", "Avenida Paulista", "Bela Vista", "São Paulo", "SP");

		verifyGivenValidCepWhenCriarThenCreateEndereco(actual);
	}

	private void verifyGivenValidCepWhenCriarThenCreateEndereco(final Endereco actual) {
		assertThat(actual.getCep()).isEqualTo("01310100");
		assertThat(actual.getCidade()).isEqualTo("São Paulo");
		assertThat(actual.getUf()).isEqualTo("SP");
	}

	@DisplayName("Given invalid cep When criar Then throw cep invalido")
	@Test
	void givenInvalidCepWhenCriarThenThrowCepInvalido() {
		final var actual = catchThrowable(
				() -> Endereco.criar("123", "Avenida Paulista", "Bela Vista", "São Paulo", "SP"));

		verifyGivenInvalidCepWhenCriarThenThrowCepInvalido(actual);
	}

	private void verifyGivenInvalidCepWhenCriarThenThrowCepInvalido(final Throwable actual) {
		assertThat(actual).isInstanceOf(CepInvalidoException.class)
				.hasMessage("CEP deve conter exatamente 8 dígitos numéricos");
	}

}
