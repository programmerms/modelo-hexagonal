package com.solucao.hexagonal.contatos.support.entity.contato;

import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.EnderecoEmbeddable;

public final class EnderecoEmbeddableSupport {

	private EnderecoEmbeddableSupport() {
	}

	public static InstancioApi<EnderecoEmbeddable> defaultEnderecoEmbeddable() {
		return Instancio.of(EnderecoEmbeddable.class)
				.set(field(EnderecoEmbeddable::getCep), "01310100")
				.set(field(EnderecoEmbeddable::getLogradouro), "Avenida Paulista")
				.set(field(EnderecoEmbeddable::getBairro), "Bela Vista")
				.set(field(EnderecoEmbeddable::getCidade), "São Paulo")
				.set(field(EnderecoEmbeddable::getUf), "SP");
	}

}
