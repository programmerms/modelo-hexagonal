package com.solucao.hexagonal.contatos.adapters.web.in;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoResponse;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.EnderecoResponse;
import com.solucao.hexagonal.contatos.adapters.web.exception.ApiExceptionHandler;
import com.solucao.hexagonal.contatos.adapters.web.mapper.contato.ContatoWebMapper;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.core.exception.ContatoNaoEncontradoException;
import com.solucao.hexagonal.contatos.application.ports.in.BuscarContatoUseCase;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoUseCase;
import com.solucao.hexagonal.contatos.application.ports.in.ListarContatosUseCase;
import com.solucao.hexagonal.contatos.support.domain.contato.ContatoSupport;
import com.solucao.hexagonal.contatos.support.request.contato.ContatoRequestSupport;

@ExtendWith(MockitoExtension.class)
class ContatoControllerTest {

	@Mock
	private CadastrarContatoUseCase cadastrarContatoUseCase;

	@Mock
	private BuscarContatoUseCase buscarContatoUseCase;

	@Mock
	private ListarContatosUseCase listarContatosUseCase;

	@Mock
	private ContatoWebMapper contatoWebMapper;

	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		final var controller = new ContatoController(cadastrarContatoUseCase, buscarContatoUseCase,
				listarContatosUseCase, contatoWebMapper);
		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				.setControllerAdvice(new ApiExceptionHandler())
				.build();
	}

	@DisplayName("Given valid request When POST contatos Then return 201 with location")
	@Test
	void givenValidRequestWhenPostContatosThenReturn201WithLocation() throws Exception {
		final var request = ContatoRequestSupport.defaultContatoRequest().create();
		final var contato = ContatoSupport.defaultContato().create();
		final var response = toResponse(contato);
		setupGivenValidRequestWhenPostContatosThenReturn201WithLocation(contato, response);

		final var actual = mockMvc.perform(post("/api/v1/contatos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)));

		verifyGivenValidRequestWhenPostContatosThenReturn201WithLocation(actual, response);
	}

	private void setupGivenValidRequestWhenPostContatosThenReturn201WithLocation(final Contato contato,
			final ContatoResponse response) {
		given(cadastrarContatoUseCase.cadastrar(any())).willReturn(contato);
		given(contatoWebMapper.toResponse(contato)).willReturn(response);
	}

	private void verifyGivenValidRequestWhenPostContatosThenReturn201WithLocation(
			final ResultActions actual, final ContatoResponse expected)
			throws Exception {
		actual.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nome").value(expected.nome()))
				.andExpect(jsonPath("$.email").value(expected.email()));
	}

	@DisplayName("Given existing id When GET contatos by id Then return 200")
	@Test
	void givenExistingIdWhenGetContatosByIdThenReturn200() throws Exception {
		final var id = UUID.randomUUID();
		final var contato = ContatoSupport.defaultContato().create();
		final var response = toResponse(contato);
		setupGivenExistingIdWhenGetContatosByIdThenReturn200(id, contato, response);

		final var actual = mockMvc.perform(get("/api/v1/contatos/{id}", id));

		verifyGivenExistingIdWhenGetContatosByIdThenReturn200(actual, response);
	}

	private void setupGivenExistingIdWhenGetContatosByIdThenReturn200(final UUID id, final Contato contato,
			final ContatoResponse response) {
		given(buscarContatoUseCase.buscarPorId(id)).willReturn(contato);
		given(contatoWebMapper.toResponse(contato)).willReturn(response);
	}

	private void verifyGivenExistingIdWhenGetContatosByIdThenReturn200(
			final ResultActions actual, final ContatoResponse expected)
			throws Exception {
		actual.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value(expected.nome()));
	}

	@DisplayName("Given missing id When GET contatos by id Then return 404 problem detail")
	@Test
	void givenMissingIdWhenGetContatosByIdThenReturn404ProblemDetail() throws Exception {
		final var id = UUID.randomUUID();
		setupGivenMissingIdWhenGetContatosByIdThenReturn404ProblemDetail(id);

		final var actual = mockMvc.perform(get("/api/v1/contatos/{id}", id));

		verifyGivenMissingIdWhenGetContatosByIdThenReturn404ProblemDetail(actual);
	}

	private void setupGivenMissingIdWhenGetContatosByIdThenReturn404ProblemDetail(final UUID id) {
		given(buscarContatoUseCase.buscarPorId(id))
				.willThrow(new ContatoNaoEncontradoException("Contato não encontrado: " + id));
	}

	private void verifyGivenMissingIdWhenGetContatosByIdThenReturn404ProblemDetail(
			final ResultActions actual) throws Exception {
		actual.andExpect(status().isNotFound());
	}

	@DisplayName("Given existing contatos When GET contatos Then return list")
	@Test
	void givenExistingContatosWhenGetContatosThenReturnList() throws Exception {
		final var contato = ContatoSupport.defaultContato().create();
		final var response = toResponse(contato);
		setupGivenExistingContatosWhenGetContatosThenReturnList(contato, response);

		final var actual = mockMvc.perform(get("/api/v1/contatos"));

		verifyGivenExistingContatosWhenGetContatosThenReturnList(actual, response);
	}

	private void setupGivenExistingContatosWhenGetContatosThenReturnList(final Contato contato,
			final ContatoResponse response) {
		given(listarContatosUseCase.listarTodos()).willReturn(List.of(contato));
		given(contatoWebMapper.toResponse(contato)).willReturn(response);
	}

	private void verifyGivenExistingContatosWhenGetContatosThenReturnList(
			final ResultActions actual, final ContatoResponse expected)
			throws Exception {
		actual.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].nome").value(expected.nome()));
	}

	private ContatoResponse toResponse(final Contato contato) {
		final var endereco = contato.getEndereco();
		return new ContatoResponse(contato.getId(), contato.getNome(), contato.getTelefone(), contato.getEmail(),
				new EnderecoResponse(endereco.getCep(), endereco.getLogradouro(), endereco.getBairro(),
						endereco.getCidade(), endereco.getUf()),
				contato.getSituacao().getDescription());
	}

}
