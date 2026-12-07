package com.solucao.hexagonal.contatos.adapters.web.dto.contato;

public record EnderecoResponse(
		String cep,
		String logradouro,
		String bairro,
		String cidade,
		String uf) {
}
