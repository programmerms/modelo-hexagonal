package com.solucao.hexagonal.contatos.support.request.contato;

import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoRequest;

public final class ContatoRequestSupport {

	private ContatoRequestSupport() {
	}

	public static InstancioApi<ContatoRequest> defaultContatoRequest() {
		return Instancio.of(ContatoRequest.class)
				.set(field(ContatoRequest::nome), "João da Silva")
				.set(field(ContatoRequest::telefone), "11999999999")
				.set(field(ContatoRequest::email), "joao@example.com")
				.set(field(ContatoRequest::cep), "01310100");
	}

}
