package com.solucao.hexagonal.contatos.support.domain.contato;

import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;

public final class EnderecoSupport {

	private EnderecoSupport() {
	}

	public static InstancioApi<Endereco> defaultEndereco() {
		return Instancio.of(Endereco.class)
				.set(field(Endereco::getCep), "01310100")
				.set(field(Endereco::getLogradouro), "Avenida Paulista")
				.set(field(Endereco::getBairro), "Bela Vista")
				.set(field(Endereco::getCidade), "São Paulo")
				.set(field(Endereco::getUf), "SP");
	}

}
