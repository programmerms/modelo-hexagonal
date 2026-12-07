package com.solucao.hexagonal.contatos.adapters.web.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import com.solucao.hexagonal.contatos.application.core.exception.CepInvalidoException;
import com.solucao.hexagonal.contatos.application.core.exception.ContatoNaoEncontradoException;
import com.solucao.hexagonal.contatos.application.core.exception.EnderecoNaoEncontradoException;

class ApiExceptionHandlerTest {

	private final ApiExceptionHandler apiExceptionHandler = new ApiExceptionHandler();

	@DisplayName("Given contato nao encontrado When handle Then return 404 problem detail")
	@Test
	void givenContatoNaoEncontradoWhenHandleThenReturn404ProblemDetail() {
		final var exception = new ContatoNaoEncontradoException("Contato não encontrado: 1");

		final var actual = apiExceptionHandler.handleContatoNaoEncontrado(exception);

		verifyGivenContatoNaoEncontradoWhenHandleThenReturn404ProblemDetail(actual, exception.getMessage());
	}

	private void verifyGivenContatoNaoEncontradoWhenHandleThenReturn404ProblemDetail(final ProblemDetail actual,
			final String expectedDetail) {
		assertThat(actual.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
		assertThat(actual.getDetail()).isEqualTo(expectedDetail);
	}

	@DisplayName("Given endereco nao encontrado When handle Then return 422 problem detail")
	@Test
	void givenEnderecoNaoEncontradoWhenHandleThenReturn422ProblemDetail() {
		final var exception = new EnderecoNaoEncontradoException("Nenhum endereço encontrado para o CEP: 123");

		final var actual = apiExceptionHandler.handleEnderecoOuCepInvalido(exception);

		verifyGivenEnderecoNaoEncontradoWhenHandleThenReturn422ProblemDetail(actual, exception.getMessage());
	}

	private void verifyGivenEnderecoNaoEncontradoWhenHandleThenReturn422ProblemDetail(final ProblemDetail actual,
			final String expectedDetail) {
		assertThat(actual.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
		assertThat(actual.getDetail()).isEqualTo(expectedDetail);
	}

	@DisplayName("Given cep invalido When handle Then return 422 problem detail")
	@Test
	void givenCepInvalidoWhenHandleThenReturn422ProblemDetail() {
		final var exception = new CepInvalidoException("CEP inválido");

		final var actual = apiExceptionHandler.handleEnderecoOuCepInvalido(exception);

		verifyGivenCepInvalidoWhenHandleThenReturn422ProblemDetail(actual);
	}

	private void verifyGivenCepInvalidoWhenHandleThenReturn422ProblemDetail(final ProblemDetail actual) {
		assertThat(actual.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
	}

	@DisplayName("Given unexpected exception When handle Then return 500 without leaking details")
	@Test
	void givenUnexpectedExceptionWhenHandleThenReturn500WithoutLeakingDetails() {
		final var exception = new RuntimeException("stack trace sensível");

		final var actual = apiExceptionHandler.handleGenerico(exception);

		verifyGivenUnexpectedExceptionWhenHandleThenReturn500WithoutLeakingDetails(actual);
	}

	private void verifyGivenUnexpectedExceptionWhenHandleThenReturn500WithoutLeakingDetails(
			final ProblemDetail actual) {
		assertThat(actual.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
		assertThat(actual.getDetail()).doesNotContain("stack trace sensível");
	}

}
