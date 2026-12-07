package com.solucao.hexagonal.contatos.application.core.domain.contato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.solucao.hexagonal.contatos.application.core.domain.contato.enums.SituacaoContatoEnum;
import com.solucao.hexagonal.contatos.support.domain.contato.ContatoSupport;
import com.solucao.hexagonal.contatos.support.domain.contato.EnderecoSupport;

class ContatoTest {

	@DisplayName("Given valid data When cadastrar Then create active contato")
	@Test
	void givenValidDataWhenCadastrarThenCreateActiveContato() {
		final var endereco = EnderecoSupport.defaultEndereco().create();

		final var actual = Contato.cadastrar("João da Silva", "11999999999", "joao@example.com", endereco);

		verifyGivenValidDataWhenCadastrarThenCreateActiveContato(actual, endereco);
	}

	private void verifyGivenValidDataWhenCadastrarThenCreateActiveContato(final Contato actual,
			final Endereco expectedEndereco) {
		assertThat(actual.getNome()).isEqualTo("João da Silva");
		assertThat(actual.getTelefone()).isEqualTo("11999999999");
		assertThat(actual.getEmail()).isEqualTo("joao@example.com");
		assertThat(actual.getEndereco()).isEqualTo(expectedEndereco);
		assertThat(actual.getSituacao()).isEqualTo(SituacaoContatoEnum.ATIVO);
	}

	@DisplayName("Given blank nome When cadastrar Then throw illegal argument")
	@Test
	void givenBlankNomeWhenCadastrarThenThrowIllegalArgument() {
		final var endereco = EnderecoSupport.defaultEndereco().create();

		final var actual = catchThrowable(() -> Contato.cadastrar(" ", "11999999999", "joao@example.com", endereco));

		verifyGivenBlankNomeWhenCadastrarThenThrowIllegalArgument(actual);
	}

	private void verifyGivenBlankNomeWhenCadastrarThenThrowIllegalArgument(final Throwable actual) {
		assertThat(actual).isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Nome do contato é obrigatório");
	}

	@DisplayName("Given active contato When inativar Then situacao becomes inativo")
	@Test
	void givenActiveContatoWhenInativarThenSituacaoBecomesInativo() {
		final var contato = ContatoSupport.defaultContato().create();

		contato.inativar();

		verifyGivenActiveContatoWhenInativarThenSituacaoBecomesInativo(contato);
	}

	private void verifyGivenActiveContatoWhenInativarThenSituacaoBecomesInativo(final Contato actual) {
		assertThat(actual.getSituacao()).isEqualTo(SituacaoContatoEnum.INATIVO);
	}

}
