package com.solucao.hexagonal.contatos.adapters.web.mapper.contato;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoRequest;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoResponse;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoComando;
import com.solucao.hexagonal.contatos.support.domain.contato.ContatoSupport;
import com.solucao.hexagonal.contatos.support.request.contato.ContatoRequestSupport;

class ContatoWebMapperTest {

	// uses=EnderecoWebMapper.class: instancia o impl diretamente com sua dependência,
	// em vez de Mappers.getMapper (sem contexto Spring, conforme padrao-de-testes.md).
	private final ContatoWebMapper contatoWebMapper = new ContatoWebMapperImpl(new EnderecoWebMapperImpl());

	@DisplayName("Given request When toComando Then map all fields")
	@Test
	void givenRequestWhenToComandoThenMapAllFields() {
		final var request = ContatoRequestSupport.defaultContatoRequest().create();

		final var actual = contatoWebMapper.toComando(request);

		verifyGivenRequestWhenToComandoThenMapAllFields(actual, request);
	}

	private void verifyGivenRequestWhenToComandoThenMapAllFields(final CadastrarContatoComando actual,
			final ContatoRequest expected) {
		assertThat(actual.nome()).isEqualTo(expected.nome());
		assertThat(actual.telefone()).isEqualTo(expected.telefone());
		assertThat(actual.email()).isEqualTo(expected.email());
		assertThat(actual.cep()).isEqualTo(expected.cep());
	}

	@DisplayName("Given contato When toResponse Then map situacao to its description")
	@Test
	void givenContatoWhenToResponseThenMapSituacaoToItsDescription() {
		final var contato = ContatoSupport.defaultContato().create();

		final var actual = contatoWebMapper.toResponse(contato);

		verifyGivenContatoWhenToResponseThenMapSituacaoToItsDescription(actual, contato);
	}

	private void verifyGivenContatoWhenToResponseThenMapSituacaoToItsDescription(final ContatoResponse actual,
			final Contato expected) {
		assertThat(actual.situacao()).isEqualTo(expected.getSituacao().getDescription());
		assertThat(actual.nome()).isEqualTo(expected.getNome());
		assertThat(actual.endereco().cidade()).isEqualTo(expected.getEndereco().getCidade());
	}

}
