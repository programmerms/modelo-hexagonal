package com.solucao.hexagonal.contatos.adapters.web.dto.contato;

public record ViaCepResponse(
		String cep,
		String logradouro,
		String bairro,
		String localidade,
		String uf,
		// ausente no retorno de sucesso da ViaCEP; presente e true só quando o CEP não existe.
		Boolean erro) {
}
