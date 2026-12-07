package com.solucao.hexagonal.contatos.adapters.web.config.feign;

import feign.Logger;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.solucao.hexagonal.contatos.application.core.exception.EnderecoNaoEncontradoException;

@Configuration
public class ViaCepFeignConfig {

	@Bean
	Logger.Level feignLoggerLevel() {
		return Logger.Level.BASIC;
	}

	@Bean
	ErrorDecoder viaCepErrorDecoder() {
		return (methodKey, response) -> {
			if (response.status() == 404) {
				return new EnderecoNaoEncontradoException("CEP não encontrado na ViaCEP");
			}
			return new EnderecoNaoEncontradoException(
					"Falha ao consultar a ViaCEP (status " + response.status() + ")");
		};
	}

}
