package com.solucao.hexagonal.contatos.application.ports.out;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;

public interface BuscarEnderecoPort {

	Endereco buscarPorCep(String cep);

}
