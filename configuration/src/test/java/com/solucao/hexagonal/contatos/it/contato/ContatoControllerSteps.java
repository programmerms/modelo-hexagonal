package com.solucao.hexagonal.contatos.it.contato;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoRequest;
import com.solucao.hexagonal.contatos.it.CucumberSpringConfiguration;
import com.solucao.hexagonal.contatos.support.request.contato.ContatoRequestSupport;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step Definitions deste contexto. Plain POJO: o cucumber-spring injeta os beans pelo
 * construtor, sem nenhuma anotação (mesma convenção dos testes JUnit do projeto).
 */
public class ContatoControllerSteps {

	private final MockMvc mockMvc;
	private final ObjectMapper objectMapper = new ObjectMapper();

	private ContatoRequest request;
	private ResultActions response;

	public ContatoControllerSteps(final MockMvc mockMvc) {
		this.mockMvc = mockMvc;
	}

	@Given("uma requisição de contato válida")
	public void dadoUmaRequisicaoDeContatoValida() {
		request = ContatoRequestSupport.defaultContatoRequest().create();
	}

	@And("a ViaCEP tem o endereço para o cep dessa requisição")
	public void eAViaCepTemOEnderecoParaOCepDessaRequisicao() {
		final var cep = request.cep();
		final var cepComHifen = cep.substring(0, 5) + "-" + cep.substring(5);
		CucumberSpringConfiguration.WIRE_MOCK.stubFor(get(urlEqualTo("/" + cep + "/json/")).willReturn(okJson("""
				{"cep": "%s","logradouro": "Avenida Paulista","bairro": "Bela Vista","localidade": "São Paulo","uf": "SP"}"""
				.formatted(cepComHifen))));
	}

	@When("a requisição é enviada via POST \\/api\\/v1\\/contatos")
	public void quandoARequisicaoEEnviadaViaPostApiV1Contatos() throws Exception {
		response = mockMvc.perform(
				post("/api/v1/contatos").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)));
	}

	@Then("a resposta tem status 201")
	public void entaoARespostaTemStatus201() throws Exception {
		response.andExpect(status().isCreated());
	}

	@And("o corpo da resposta tem o contato persistido enriquecido com o endereço da ViaCEP")
	public void eOCorpoDaRespostaTemOContatoPersistidoEnriquecidoComOEnderecoDaViaCep() throws Exception {
		response.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.nome").value(request.nome()))
				.andExpect(jsonPath("$.endereco.cidade").value("São Paulo"))
				.andExpect(jsonPath("$.situacao").value("Ativo"));
	}
}
