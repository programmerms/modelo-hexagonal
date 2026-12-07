package com.solucao.hexagonal.contatos.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;

public interface ContatoPersistencePort {

	Contato salvar(Contato contato);

	Optional<Contato> buscarPorId(UUID id);

	List<Contato> listarTodos();

}
