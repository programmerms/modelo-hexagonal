package com.solucao.hexagonal.contatos.adapters.persistence.entity.contato;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EnderecoEmbeddable {

	@Column(name = "endereco_cep", nullable = false, length = 8)
	private String cep;

	@Column(name = "endereco_logradouro")
	private String logradouro;

	@Column(name = "endereco_bairro")
	private String bairro;

	@Column(name = "endereco_cidade", nullable = false)
	private String cidade;

	@Column(name = "endereco_uf", nullable = false, length = 2)
	private String uf;

}
