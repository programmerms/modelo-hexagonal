package com.solucao.hexagonal.contatos.application.core.exception;

public class EnderecoNaoEncontradoException extends RuntimeException {

	public EnderecoNaoEncontradoException(final String mensagem) {
		super(mensagem);
	}

}
