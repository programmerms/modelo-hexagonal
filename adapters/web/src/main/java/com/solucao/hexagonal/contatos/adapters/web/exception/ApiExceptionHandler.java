package com.solucao.hexagonal.contatos.adapters.web.exception;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.solucao.hexagonal.contatos.application.core.exception.CepInvalidoException;
import com.solucao.hexagonal.contatos.application.core.exception.ContatoNaoEncontradoException;
import com.solucao.hexagonal.contatos.application.core.exception.EnderecoNaoEncontradoException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(ContatoNaoEncontradoException.class)
	public ProblemDetail handleContatoNaoEncontrado(final ContatoNaoEncontradoException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler({ EnderecoNaoEncontradoException.class, CepInvalidoException.class })
	public ProblemDetail handleEnderecoOuCepInvalido(final RuntimeException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleGenerico(final Exception ex) {
		log.error("Erro inesperado ao processar a requisição", ex);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				"Erro inesperado ao processar a requisição");
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(final MethodArgumentNotValidException ex,
			final HttpHeaders headers, final HttpStatusCode status, final WebRequest request) {
		final ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"Um ou mais campos são inválidos");
		final List<String> erros = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.toList();
		problemDetail.setProperty("errors", erros);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
	}

}
