package com.solucao.hexagonal.contatos.application.core.exception;

public class CepInvalidoException extends RuntimeException {

	public CepInvalidoException(final String mensagem) {
		super(mensagem);
	}

}
