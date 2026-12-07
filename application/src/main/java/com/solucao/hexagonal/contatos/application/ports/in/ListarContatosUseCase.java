package com.solucao.hexagonal.contatos.application.ports.in;

import java.util.List;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;

public interface ListarContatosUseCase {

	List<Contato> listarTodos();

}
