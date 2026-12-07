package com.solucao.hexagonal.contatos.support.entity.contato;

import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.ContatoEntity;
import com.solucao.hexagonal.contatos.application.core.domain.contato.enums.SituacaoContatoEnum;

public final class ContatoEntitySupport {

	private ContatoEntitySupport() {
	}

	public static InstancioApi<ContatoEntity> defaultContatoEntity() {
		return Instancio.of(ContatoEntity.class)
				.set(field(ContatoEntity::getNome), "João da Silva")
				.set(field(ContatoEntity::getTelefone), "11999999999")
				.set(field(ContatoEntity::getEmail), "joao@example.com")
				.set(field(ContatoEntity::getEndereco), EnderecoEmbeddableSupport.defaultEnderecoEmbeddable().create())
				.set(field(ContatoEntity::getSituacao), SituacaoContatoEnum.ATIVO);
	}

}
