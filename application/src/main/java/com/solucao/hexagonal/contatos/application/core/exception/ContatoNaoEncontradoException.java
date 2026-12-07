package com.solucao.hexagonal.contatos.application.core.exception;

public class ContatoNaoEncontradoException extends RuntimeException {

	public ContatoNaoEncontradoException(final String mensagem) {
		super(mensagem);
	}

}
