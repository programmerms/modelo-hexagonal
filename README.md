# Contatos — exemplo hexagonal

Projeto Spring Boot de exemplo: cadastro de contatos com endereço enriquecido via ViaCEP,
construído como **template real** de cada camada de uma arquitetura hexagonal modular,
seguindo convenções próprias (não genéricas do Spring).

## Missão

Servir de base de referência real — não um boilerplate genérico — para futuras **Claude Code
Skills de scaffolding**: uma skill por tipo de classe (controller, service, dto, mapper,
adapter, port, usecase, teste, etc.), e depois um **agente orquestrador** que recebe a
descrição de uma feature em linguagem natural e gera as camadas inteiras a partir dela.

Skills de integração AWS (Lambda, API Gateway, DynamoDB) ficam para um incremento futuro
dedicado.

## Stack

- Java 21 (toolchain Gradle), Spring Boot 4.2.0, Spring Framework 7, Spring Cloud 2026.0.0
  (OpenFeign), Hibernate ORM 7.4.15
- H2 em dev, Postgres via Testcontainers nos testes de integração
- ViaCEP (`https://viacep.com.br/ws/{cep}/json/`) via Feign
- Lombok + MapStruct 1.6.3
- Instancio (dados de teste), Testcontainers, WireMock (chamadas HTTP externas em teste)

## Arquitetura

Gradle multi-módulo, um módulo por camada hexagonal — a direção de dependência é imposta pelo
compilador, não só por convenção:

```
contatos (root)
├── application        core/{domain,exception}, service, ports/{in,out}
├── common              placeholder
├── configuration        bootstrap (@SpringBootApplication), único módulo Spring Boot completo
└── adapters
    ├── persistence     JPA (H2 + Postgres)
    ├── web             controller REST, DTO, mapper, Feign (ViaCEP)
    └── messageria       placeholder, sem integração ainda
```

`application` não depende de nada. `adapters:*` dependem só de `application`. `configuration`
depende de todos. Testes de integração (Cucumber/Gherkin + Testcontainers) vivem só em
`configuration`, mesmo quando cobrem um único adapter isolado.

Detalhe completo das convenções: ver `CLAUDE.md` e os docs em
`/home/molivio/workspace/desenvol/java/template/padrao-lombok-mapstruct.md` e
`padrao-de-testes.md`.

## Comandos

```bash
./gradlew clean build              # compila + testa todo módulo (unit + integration; precisa Docker)
./gradlew test                      # mesma coisa isolada
./gradlew check                     # test + verificações estáticas
./gradlew :configuration:bootRun    # roda local com H2
```

Smoke test manual (ViaCEP real):

```bash
curl -X POST localhost:8080/api/v1/contatos -H 'Content-Type: application/json' \
  -d '{"nome":"Fulano","email":"fulano@ex.com","cep":"01310100"}'
curl localhost:8080/api/v1/contatos
```

## Estado atual

Projeto completo e funcional: domínio, ports, service, adapters (persistência, ViaCEP),
controller REST, tratamento de erro RFC 9457, testes unit + integração cobrindo todas as
camadas. `./gradlew clean build` verde.

## Roadmap

1. Transformar cada tipo de classe do projeto em uma Skill de scaffolding própria.
2. Construir um agente orquestrador que decompõe uma feature em linguagem natural por camada
   e invoca essas skills em sequência.
3. Incremento futuro dedicado a Skills AWS (Lambda, API Gateway, DynamoDB).
