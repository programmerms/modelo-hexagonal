package com.solucao.hexagonal.contatos.adapters.persistence.adapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.ContatoEntity;
import com.solucao.hexagonal.contatos.adapters.persistence.mapper.contato.ContatoMapper;
import com.solucao.hexagonal.contatos.adapters.persistence.repository.ContatoRepository;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.ports.out.ContatoPersistencePort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ContatoPersistenceAdapter implements ContatoPersistencePort {

	private final ContatoRepository contatoRepository;
	private final ContatoMapper contatoMapper;

	// @Transactional fica aqui, não no service: cadastrar() chama BuscarEnderecoPort (HTTP
	// externo) antes de salvar, e isso não deve ficar dentro do limite da transação de banco.
	@Override
	@Transactional
	public Contato salvar(final Contato contato) {
		final ContatoEntity entity = contatoRepository.save(contatoMapper.toEntity(contato));
		return contatoMapper.toDomain(entity);
	}

	@Override
	public Optional<Contato> buscarPorId(final UUID id) {
		return contatoRepository.findById(id).map(contatoMapper::toDomain);
	}

	@Override
	public List<Contato> listarTodos() {
		return contatoRepository.findAll().stream().map(contatoMapper::toDomain).toList();
	}

}
