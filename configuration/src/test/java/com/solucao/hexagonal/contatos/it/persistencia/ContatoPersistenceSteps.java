package com.solucao.hexagonal.contatos.it.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;

import java.util.Optional;
import java.util.UUID;

import com.solucao.hexagonal.contatos.adapters.persistence.adapter.ContatoPersistenceAdapter;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.support.domain.contato.ContatoSupport;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step Definitions deste contexto. Plain POJO: o cucumber-spring injeta os beans pelo
 * construtor, sem nenhuma anotação (mesma convenção dos testes JUnit do projeto).
 */
public class ContatoPersistenceSteps {

	private final ContatoPersistenceAdapter contatoPersistenceAdapter;

	private Contato contatoToSave;
	private Contato savedContato;
	private UUID idNeverPersisted;
	private Optional<Contato> foundContato;

	public ContatoPersistenceSteps(final ContatoPersistenceAdapter contatoPersistenceAdapter) {
		this.contatoPersistenceAdapter = contatoPersistenceAdapter;
	}

	@Given("um novo contato sem id")
	public void dadoUmNovoContatoSemId() {
		contatoToSave = ContatoSupport.defaultContato().set(field(Contato::getId), null).create();
	}

	@When("o contato é salvo")
	public void quandoOContatoESalvo() {
		savedContato = contatoPersistenceAdapter.salvar(contatoToSave);
	}

	@Then("o contato é persistido e recebe um id")
	public void entaoOContatoEPersistidoERecebeUmId() {
		assertThat(savedContato.getId()).isNotNull();
		assertThat(savedContato.getNome()).isEqualTo(contatoToSave.getNome());
	}

	@Then("o contato pode ser encontrado pelo seu id")
	public void entaoOContatoPodeSerEncontradoPeloSeuId() {
		assertThat(contatoPersistenceAdapter.buscarPorId(savedContato.getId())).isPresent();
	}

	@Given("um id aleatório que nunca foi persistido")
	public void dadoUmIdAleatorioQueNuncaFoiPersistido() {
		idNeverPersisted = UUID.randomUUID();
	}

	@When("o contato é buscado por esse id")
	public void quandoOContatoEBuscadoPorEsseId() {
		foundContato = contatoPersistenceAdapter.buscarPorId(idNeverPersisted);
	}

	@Then("nenhum contato é encontrado")
	public void entaoNenhumContatoEEncontrado() {
		assertThat(foundContato).isEmpty();
	}
}
