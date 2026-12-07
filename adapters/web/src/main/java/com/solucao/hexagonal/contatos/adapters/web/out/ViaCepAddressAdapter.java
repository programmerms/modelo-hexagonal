package com.solucao.hexagonal.contatos.adapters.web.out;

import org.springframework.stereotype.Component;

import com.solucao.hexagonal.contatos.adapters.web.config.feign.ViaCepFeignClient;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ViaCepResponse;
import com.solucao.hexagonal.contatos.adapters.web.mapper.contato.EnderecoWebMapper;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;
import com.solucao.hexagonal.contatos.application.core.exception.EnderecoNaoEncontradoException;
import com.solucao.hexagonal.contatos.application.ports.out.BuscarEnderecoPort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ViaCepAddressAdapter implements BuscarEnderecoPort {

	private final ViaCepFeignClient viaCepFeignClient;
	private final EnderecoWebMapper enderecoWebMapper;

	@Override
	public Endereco buscarPorCep(final String cep) {
		final ViaCepResponse response = viaCepFeignClient.buscarPorCep(cep);
		if (response == null || Boolean.TRUE.equals(response.erro())) {
			throw new EnderecoNaoEncontradoException("Nenhum endereço encontrado para o CEP: " + cep);
		}
		return enderecoWebMapper.toDomain(response);
	}

}
