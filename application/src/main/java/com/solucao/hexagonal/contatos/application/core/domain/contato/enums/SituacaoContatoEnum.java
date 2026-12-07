package com.solucao.hexagonal.contatos.application.core.domain.contato.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SituacaoContatoEnum {

	ATIVO("Ativo"),
	INATIVO("Inativo");

	private final String description;

	public static SituacaoContatoEnum fromDescription(final String description) {
		for (final SituacaoContatoEnum situacao : values()) {
			if (situacao.description.equalsIgnoreCase(description)) {
				return situacao;
			}
		}
		throw new IllegalArgumentException("Situação de contato desconhecida: " + description);
	}

}
