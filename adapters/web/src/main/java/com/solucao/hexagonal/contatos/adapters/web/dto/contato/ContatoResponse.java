package com.solucao.hexagonal.contatos.adapters.web.dto.contato;

import java.util.UUID;

public record ContatoResponse(
		UUID id,
		String nome,
		String telefone,
		String email,
		EnderecoResponse endereco,
		String situacao) {
}
