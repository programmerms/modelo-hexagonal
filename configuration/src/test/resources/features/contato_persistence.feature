Feature: Persistência de contato
  Persistência real do Contato via ContatoPersistenceAdapter, usando uma instância Postgres do
  Testcontainers.

  Scenario: Dado um novo contato quando salvar então persiste e atribui id
    Dado um novo contato sem id
    Quando o contato é salvo
    Então o contato é persistido e recebe um id
    E o contato pode ser encontrado pelo seu id

  Scenario: Dado um id inexistente quando buscarPorId então retorna vazio
    Dado um id aleatório que nunca foi persistido
    Quando o contato é buscado por esse id
    Então nenhum contato é encontrado
