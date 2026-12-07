package com.solucao.hexagonal.contatos.support.domain.contato;

import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.core.domain.contato.enums.SituacaoContatoEnum;

public final class ContatoSupport {

	private ContatoSupport() {
	}

	public static InstancioApi<Contato> defaultContato() {
		return Instancio.of(Contato.class)
				.set(field(Contato::getNome), "João da Silva")
				.set(field(Contato::getTelefone), "11999999999")
				.set(field(Contato::getEmail), "joao@example.com")
				.set(field(Contato::getEndereco), EnderecoSupport.defaultEndereco().create())
				.set(field(Contato::getSituacao), SituacaoContatoEnum.ATIVO);
	}

}
