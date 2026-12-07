package com.solucao.hexagonal.contatos.application.core.domain.contato;

import com.solucao.hexagonal.contatos.application.core.exception.CepInvalidoException;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Endereco {

	private final String cep;
	private final String logradouro;
	private final String bairro;
	private final String cidade;
	private final String uf;

	@Builder
	private Endereco(final String cep, final String logradouro, final String bairro,
			final String cidade, final String uf) {
		if (cep == null || !cep.matches("\\d{8}")) {
			throw new CepInvalidoException("CEP deve conter exatamente 8 dígitos numéricos");
		}
		if (cidade == null || cidade.isBlank()) {
			throw new IllegalArgumentException("Cidade do endereço é obrigatória");
		}
		if (uf == null || uf.isBlank()) {
			throw new IllegalArgumentException("UF do endereço é obrigatória");
		}
		this.cep = cep;
		this.logradouro = logradouro;
		this.bairro = bairro;
		this.cidade = cidade;
		this.uf = uf;
	}

	public static Endereco criar(final String cep, final String logradouro, final String bairro,
			final String cidade, final String uf) {
		return Endereco.builder()
				.cep(cep)
				.logradouro(logradouro)
				.bairro(bairro)
				.cidade(cidade)
				.uf(uf)
				.build();
	}

}
