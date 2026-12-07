package com.solucao.hexagonal.contatos.application.ports.in;

import java.util.UUID;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;

public interface BuscarContatoUseCase {

	Contato buscarPorId(UUID id);

}
