Feature: Cadastro de contato de ponta a ponta
  Pilha completa através do contexto Spring real: controller HTTP, persistência real (Postgres
  via Testcontainers) e enriquecimento via ViaCEP (simulado com WireMock).

  Scenario: Dada uma requisição válida quando POST contatos então persiste e enriquece o endereco de ponta a ponta
    Dada uma requisição de contato válida
    E a ViaCEP tem o endereço para o cep dessa requisição
    Quando a requisição é enviada via POST /api/v1/contatos
    Então a resposta tem status 201
    E o corpo da resposta tem o contato persistido enriquecido com o endereço da ViaCEP
