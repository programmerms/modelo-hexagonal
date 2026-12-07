package com.solucao.hexagonal.contatos.application.ports.in;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;

public interface CadastrarContatoUseCase {

	Contato cadastrar(CadastrarContatoComando comando);

}
