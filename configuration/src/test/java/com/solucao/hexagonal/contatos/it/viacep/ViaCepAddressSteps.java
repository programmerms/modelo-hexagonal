package com.solucao.hexagonal.contatos.it.viacep;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.solucao.hexagonal.contatos.adapters.web.out.ViaCepAddressAdapter;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;
import com.solucao.hexagonal.contatos.application.core.exception.EnderecoNaoEncontradoException;
import com.solucao.hexagonal.contatos.it.CucumberSpringConfiguration;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step Definitions deste contexto. Plain POJO: o cucumber-spring injeta os beans pelo
 * construtor, sem nenhuma anotação (mesma convenção dos testes JUnit do projeto).
 */
public class ViaCepAddressSteps {

	private final ViaCepAddressAdapter viaCepAddressAdapter;

	private Endereco endereco;
	private Throwable thrown;

	public ViaCepAddressSteps(final ViaCepAddressAdapter viaCepAddressAdapter) {
		this.viaCepAddressAdapter = viaCepAddressAdapter;
	}

	@Given("que o cep {string} está cadastrado na ViaCEP")
	public void dadoQueOCepEstaCadastradoNaViaCep(final String cep) {
		CucumberSpringConfiguration.WIRE_MOCK.stubFor(get(urlEqualTo("/" + cep + "/json/")).willReturn(okJson("""
				{"cep": "01310-100","logradouro": "Avenida Paulista","bairro": "Bela Vista","localidade": "São Paulo","uf": "SP"}""")));
	}

	@Given("que o cep {string} é desconhecido pela ViaCEP")
	public void dadoQueOCepEDesconhecidoPelaViaCep(final String cep) {
		CucumberSpringConfiguration.WIRE_MOCK
				.stubFor(get(urlEqualTo("/" + cep + "/json/")).willReturn(okJson("{ \"erro\": true }")));
	}

	@When("o endereco é buscado pelo cep {string}")
	public void quandoOEnderecoEBuscadoPeloCep(final String cep) {
		thrown = catchThrowable(() -> endereco = viaCepAddressAdapter.buscarPorCep(cep));
	}

	@Then("o endereco retornado corresponde à resposta da ViaCEP")
	public void entaoOEnderecoRetornadoCorrespondeARespostaDaViaCep() {
		assertThat(endereco.getCep()).isEqualTo("01310100");
		assertThat(endereco.getCidade()).isEqualTo("São Paulo");
		assertThat(endereco.getUf()).isEqualTo("SP");
	}

	@Then("uma exceção de endereco nao encontrado é lançada")
	public void entaoUmaExcecaoDeEnderecoNaoEncontradoELancada() {
		assertThat(thrown).isInstanceOf(EnderecoNaoEncontradoException.class);
	}
}
