package com.solucao.hexagonal.contatos.application.core.domain.contato;

import java.util.UUID;

import com.solucao.hexagonal.contatos.application.core.domain.contato.enums.SituacaoContatoEnum;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Contato {

	private final UUID id;
	private final String nome;
	private final String telefone;
	private final String email;
	private final Endereco endereco;
	private SituacaoContatoEnum situacao;

	@Builder
	private Contato(final UUID id, final String nome, final String telefone, final String email,
			final Endereco endereco, final SituacaoContatoEnum situacao) {
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("Nome do contato é obrigatório");
		}
		if (telefone == null || telefone.isBlank()) {
			throw new IllegalArgumentException("Telefone do contato é obrigatório");
		}
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("Email do contato é obrigatório");
		}
		if (endereco == null) {
			throw new IllegalArgumentException("Endereço do contato é obrigatório");
		}
		this.id = id;
		this.nome = nome;
		this.telefone = telefone;
		this.email = email;
		this.endereco = endereco;
		this.situacao = situacao != null ? situacao : SituacaoContatoEnum.ATIVO;
	}

	public static Contato cadastrar(final String nome, final String telefone, final String email,
			final Endereco endereco) {
		return Contato.builder()
				.nome(nome)
				.telefone(telefone)
				.email(email)
				.endereco(endereco)
				.situacao(SituacaoContatoEnum.ATIVO)
				.build();
	}

	public void inativar() {
		this.situacao = SituacaoContatoEnum.INATIVO;
	}

}
