Feature: Busca de endereço na ViaCEP
  Enriquecimento do Endereco via o serviço externo ViaCEP, simulado com WireMock — nenhuma
  chamada de rede real é feita nos testes.

  Scenario: Dado um cep existente quando buscarPorCep então retorna o endereco
    Dado que o cep "01310100" está cadastrado na ViaCEP
    Quando o endereco é buscado pelo cep "01310100"
    Então o endereco retornado corresponde à resposta da ViaCEP

  Scenario: Dado um cep desconhecido quando buscarPorCep então lança endereco nao encontrado
    Dado que o cep "00000000" é desconhecido pela ViaCEP
    Quando o endereco é buscado pelo cep "00000000"
    Então uma exceção de endereco nao encontrado é lançada
