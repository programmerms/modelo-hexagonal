package com.solucao.hexagonal.contatos.adapters.web.in;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoRequest;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoResponse;
import com.solucao.hexagonal.contatos.adapters.web.mapper.contato.ContatoWebMapper;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.ports.in.BuscarContatoUseCase;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoUseCase;
import com.solucao.hexagonal.contatos.application.ports.in.ListarContatosUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/contatos")
@RequiredArgsConstructor
public class ContatoController {

	private final CadastrarContatoUseCase cadastrarContatoUseCase;
	private final BuscarContatoUseCase buscarContatoUseCase;
	private final ListarContatosUseCase listarContatosUseCase;
	private final ContatoWebMapper contatoWebMapper;

	@PostMapping
	public ResponseEntity<ContatoResponse> cadastrar(@Valid @RequestBody final ContatoRequest request) {
		final Contato contato = cadastrarContatoUseCase.cadastrar(contatoWebMapper.toComando(request));
		final ContatoResponse response = contatoWebMapper.toResponse(contato);
		return ResponseEntity.created(URI.create("/api/v1/contatos/" + response.id())).body(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ContatoResponse> buscarPorId(@PathVariable final UUID id) {
		final Contato contato = buscarContatoUseCase.buscarPorId(id);
		return ResponseEntity.ok(contatoWebMapper.toResponse(contato));
	}

	@GetMapping
	public ResponseEntity<List<ContatoResponse>> listar() {
		final List<ContatoResponse> contatos = listarContatosUseCase.listarTodos().stream()
				.map(contatoWebMapper::toResponse)
				.toList();
		return ResponseEntity.ok(contatos);
	}

}
