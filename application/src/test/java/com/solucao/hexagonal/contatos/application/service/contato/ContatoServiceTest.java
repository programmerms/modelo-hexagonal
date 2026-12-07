package com.solucao.hexagonal.contatos.application.service.contato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;
import com.solucao.hexagonal.contatos.application.core.exception.ContatoNaoEncontradoException;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoComando;
import com.solucao.hexagonal.contatos.application.ports.out.BuscarEnderecoPort;
import com.solucao.hexagonal.contatos.application.ports.out.ContatoPersistencePort;
import com.solucao.hexagonal.contatos.support.domain.contato.ContatoSupport;
import com.solucao.hexagonal.contatos.support.domain.contato.EnderecoSupport;

@ExtendWith(MockitoExtension.class)
class ContatoServiceTest {

	@Mock
	private ContatoPersistencePort contatoPersistencePort;

	@Mock
	private BuscarEnderecoPort buscarEnderecoPort;

	private ContatoService contatoService;

	@BeforeEach
	void setUp() {
		contatoService = new ContatoService(contatoPersistencePort, buscarEnderecoPort);
	}

	@DisplayName("Given valid comando When cadastrar Then enrich address and save contato")
	@Test
	void givenValidComandoWhenCadastrarThenEnrichAddressAndSaveContato() {
		final var comando = new CadastrarContatoComando("João da Silva", "11999999999", "joao@example.com", "01310100");
		final var endereco = EnderecoSupport.defaultEndereco().create();
		final var contatoSalvo = ContatoSupport.defaultContato().create();
		setupGivenValidComandoWhenCadastrarThenEnrichAddressAndSaveContato(endereco, contatoSalvo);

		final var actual = contatoService.cadastrar(comando);

		verifyGivenValidComandoWhenCadastrarThenEnrichAddressAndSaveContato(actual, contatoSalvo, comando.cep());
	}

	private void setupGivenValidComandoWhenCadastrarThenEnrichAddressAndSaveContato(final Endereco endereco,
			final Contato contatoSalvo) {
		given(buscarEnderecoPort.buscarPorCep(any())).willReturn(endereco);
		given(contatoPersistencePort.salvar(any())).willReturn(contatoSalvo);
	}

	private void verifyGivenValidComandoWhenCadastrarThenEnrichAddressAndSaveContato(final Contato actual,
			final Contato expected, final String expectedCep) {
		assertThat(actual).isEqualTo(expected);
		verify(buscarEnderecoPort).buscarPorCep(expectedCep);
		verify(contatoPersistencePort).salvar(any());
	}

	@DisplayName("Given existing id When buscarPorId Then return contato")
	@Test
	void givenExistingIdWhenBuscarPorIdThenReturnContato() {
		final var id = UUID.randomUUID();
		final var contato = ContatoSupport.defaultContato().create();
		setupGivenExistingIdWhenBuscarPorIdThenReturnContato(contato);

		final var actual = contatoService.buscarPorId(id);

		verifyGivenExistingIdWhenBuscarPorIdThenReturnContato(actual, contato);
	}

	private void setupGivenExistingIdWhenBuscarPorIdThenReturnContato(final Contato contato) {
		given(contatoPersistencePort.buscarPorId(any())).willReturn(Optional.of(contato));
	}

	private void verifyGivenExistingIdWhenBuscarPorIdThenReturnContato(final Contato actual, final Contato expected) {
		assertThat(actual).isEqualTo(expected);
	}

	@DisplayName("Given missing id When buscarPorId Then throw contato nao encontrado")
	@Test
	void givenMissingIdWhenBuscarPorIdThenThrowContatoNaoEncontrado() {
		final var id = UUID.randomUUID();
		setupGivenMissingIdWhenBuscarPorIdThenThrowContatoNaoEncontrado();

		final var actual = catchThrowable(() -> contatoService.buscarPorId(id));

		verifyGivenMissingIdWhenBuscarPorIdThenThrowContatoNaoEncontrado(actual);
	}

	private void setupGivenMissingIdWhenBuscarPorIdThenThrowContatoNaoEncontrado() {
		given(contatoPersistencePort.buscarPorId(any())).willReturn(Optional.empty());
	}

	private void verifyGivenMissingIdWhenBuscarPorIdThenThrowContatoNaoEncontrado(final Throwable actual) {
		assertThat(actual).isInstanceOf(ContatoNaoEncontradoException.class);
	}

	@DisplayName("Given existing contatos When listarTodos Then return all")
	@Test
	void givenExistingContatosWhenListarTodosThenReturnAll() {
		final var contatos = List.of(ContatoSupport.defaultContato().create());
		setupGivenExistingContatosWhenListarTodosThenReturnAll(contatos);

		final var actual = contatoService.listarTodos();

		verifyGivenExistingContatosWhenListarTodosThenReturnAll(actual, contatos);
	}

	private void setupGivenExistingContatosWhenListarTodosThenReturnAll(final List<Contato> contatos) {
		given(contatoPersistencePort.listarTodos()).willReturn(contatos);
	}

	private void verifyGivenExistingContatosWhenListarTodosThenReturnAll(final List<Contato> actual,
			final List<Contato> expected) {
		assertThat(actual).isEqualTo(expected);
		verifyNoMoreInteractions(buscarEnderecoPort);
	}

}
