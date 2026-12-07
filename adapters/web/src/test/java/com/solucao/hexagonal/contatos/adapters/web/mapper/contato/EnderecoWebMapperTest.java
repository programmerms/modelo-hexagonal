package com.solucao.hexagonal.contatos.adapters.web.mapper.contato;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.EnderecoResponse;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ViaCepResponse;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;
import com.solucao.hexagonal.contatos.support.domain.contato.EnderecoSupport;

class EnderecoWebMapperTest {

	private final EnderecoWebMapper enderecoWebMapper = Mappers.getMapper(EnderecoWebMapper.class);

	@DisplayName("Given viaCep response When toDomain Then rename localidade and strip cep hyphen")
	@Test
	void givenViaCepResponseWhenToDomainThenRenameLocalidadeAndStripCepHyphen() {
		// a ViaCEP real devolve o cep formatado com hífen (ex.: "01310-100").
		final var response = new ViaCepResponse("01310-100", "Avenida Paulista", "Bela Vista", "São Paulo", "SP", null);

		final var actual = enderecoWebMapper.toDomain(response);

		verifyGivenViaCepResponseWhenToDomainThenRenameLocalidadeAndStripCepHyphen(actual, response);
	}

	private void verifyGivenViaCepResponseWhenToDomainThenRenameLocalidadeAndStripCepHyphen(final Endereco actual,
			final ViaCepResponse expected) {
		assertThat(actual.getCep()).isEqualTo("01310100");
		assertThat(actual.getCidade()).isEqualTo(expected.localidade());
		assertThat(actual.getUf()).isEqualTo(expected.uf());
	}

	@DisplayName("Given endereco When toResponse Then map all fields")
	@Test
	void givenEnderecoWhenToResponseThenMapAllFields() {
		final Endereco given = EnderecoSupport.defaultEndereco().create();

		final var actual = enderecoWebMapper.toResponse(given);

		verifyGivenEnderecoWhenToResponseThenMapAllFields(actual, given);
	}

	private void verifyGivenEnderecoWhenToResponseThenMapAllFields(final EnderecoResponse actual,
			final Endereco expected) {
		assertThat(actual.cep()).isEqualTo(expected.getCep());
		assertThat(actual.logradouro()).isEqualTo(expected.getLogradouro());
		assertThat(actual.bairro()).isEqualTo(expected.getBairro());
		assertThat(actual.cidade()).isEqualTo(expected.getCidade());
		assertThat(actual.uf()).isEqualTo(expected.getUf());
	}

}
