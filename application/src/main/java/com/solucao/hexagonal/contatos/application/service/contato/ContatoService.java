package com.solucao.hexagonal.contatos.application.service.contato;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;
import com.solucao.hexagonal.contatos.application.core.exception.ContatoNaoEncontradoException;
import com.solucao.hexagonal.contatos.application.ports.in.BuscarContatoUseCase;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoComando;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoUseCase;
import com.solucao.hexagonal.contatos.application.ports.in.ListarContatosUseCase;
import com.solucao.hexagonal.contatos.application.ports.out.BuscarEnderecoPort;
import com.solucao.hexagonal.contatos.application.ports.out.ContatoPersistencePort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContatoService implements CadastrarContatoUseCase, BuscarContatoUseCase, ListarContatosUseCase {

	private final ContatoPersistencePort contatoPersistencePort;
	private final BuscarEnderecoPort buscarEnderecoPort;

	@Override
	public Contato cadastrar(final CadastrarContatoComando comando) {
		final Endereco endereco = buscarEnderecoPort.buscarPorCep(comando.cep());
		final Contato contato = Contato.cadastrar(comando.nome(), comando.telefone(), comando.email(), endereco);
		return contatoPersistencePort.salvar(contato);
	}

	@Override
	public Contato buscarPorId(final UUID id) {
		return contatoPersistencePort.buscarPorId(id)
				.orElseThrow(() -> new ContatoNaoEncontradoException("Contato não encontrado: " + id));
	}

	@Override
	public List<Contato> listarTodos() {
		return contatoPersistencePort.listarTodos();
	}

}
