package com.solucao.hexagonal.contatos.adapters.persistence.mapper.contato;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.ContatoEntity;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.support.domain.contato.ContatoSupport;
import com.solucao.hexagonal.contatos.support.entity.contato.ContatoEntitySupport;

class ContatoMapperTest {

	private final ContatoMapper contatoMapper = Mappers.getMapper(ContatoMapper.class);

	@DisplayName("Given entity When toDomain Then map all fields")
	@Test
	void givenEntityWhenToDomainThenMapAllFields() {
		final var entity = ContatoEntitySupport.defaultContatoEntity().create();

		final var actual = contatoMapper.toDomain(entity);

		verifyGivenEntityWhenToDomainThenMapAllFields(actual, entity);
	}

	private void verifyGivenEntityWhenToDomainThenMapAllFields(final Contato actual, final ContatoEntity expected) {
		assertThat(actual.getId()).isEqualTo(expected.getId());
		assertThat(actual.getNome()).isEqualTo(expected.getNome());
		assertThat(actual.getTelefone()).isEqualTo(expected.getTelefone());
		assertThat(actual.getEmail()).isEqualTo(expected.getEmail());
		assertThat(actual.getSituacao()).isEqualTo(expected.getSituacao());
		assertThat(actual.getEndereco().getCep()).isEqualTo(expected.getEndereco().getCep());
	}

	@DisplayName("Given domain When toEntity Then map all fields")
	@Test
	void givenDomainWhenToEntityThenMapAllFields() {
		final var contato = ContatoSupport.defaultContato().create();

		final var actual = contatoMapper.toEntity(contato);

		verifyGivenDomainWhenToEntityThenMapAllFields(actual, contato);
	}

	private void verifyGivenDomainWhenToEntityThenMapAllFields(final ContatoEntity actual, final Contato expected) {
		assertThat(actual.getNome()).isEqualTo(expected.getNome());
		assertThat(actual.getTelefone()).isEqualTo(expected.getTelefone());
		assertThat(actual.getEmail()).isEqualTo(expected.getEmail());
		assertThat(actual.getSituacao()).isEqualTo(expected.getSituacao());
		assertThat(actual.getEndereco().getCep()).isEqualTo(expected.getEndereco().getCep());
	}

}
