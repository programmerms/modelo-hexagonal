# Projeto "Contatos" — exemplo hexagonal (fonte de templates para futuras Skills)

## O que é isto

Projeto Spring Boot de exemplo — cadastro de contatos com endereço enriquecido via ViaCEP —
construído para servir de **template real** de cada camada de uma arquitetura hexagonal
modular, seguindo as convenções próprias do usuário (não genéricas do Spring).

Objetivo final (roadmap, ainda não iniciado): usar as classes deste projeto como referência
para criar Claude Code Skills de scaffolding (uma por tipo de classe: controller, service, dto,
mapper, adapter, port, usecase, teste, etc.) e, depois, um agente orquestrador que recebe uma
feature em linguagem natural e gera as camadas inteiras. Skills AWS (Lambda, API Gateway,
DynamoDB) ficam para um incremento futuro dedicado.

Plano original completo (contexto, decisões, passo a passo): procurar por "Plano — Projeto
exemplo Contatos" nos plans salvos desta máquina, ou pedir ao Claude para reler esta sessão.

## Stack

- Java 21 (toolchain Gradle), Spring Boot 4.2.0, Spring Framework 7, Spring Cloud 2026.0.0
  (OpenFeign), Hibernate ORM 7.4.15, grupo `com.solucao.hexagonal`, artefato `contatos`.
- H2 em dev (`spring.jpa.hibernate.ddl-auto=update`), Postgres via Testcontainers nos testes de
  integração.
- ViaCEP (`https://viacep.com.br/ws/{cep}/json/`) via Feign — sem auth, pública.
- Lombok + MapStruct 1.6.3 (`-Amapstruct.unmappedTargetPolicy=ERROR` — nunca deixar campo sem
  mapear silenciosamente).
- Instancio 5.0.2 (dados de teste), Testcontainers 2.0.5 (artefatos renomeados no 2.x:
  `testcontainers-junit-jupiter`, `testcontainers-postgresql`), WireMock 3.13.2 (mandatório para
  qualquer chamada HTTP externa em teste — nunca chamada real).

Antes de usar qualquer API do Spring Boot 4 / Framework 7 / Hibernate 7 cuja assinatura ou
pacote não tenha 100% de certeza (ex.: `AutoConfigureMockMvc` mudou de pacote no Boot 4), **usar
o Context7 MCP antes de escrever o código**, não confiar em conhecimento prévio — esse padrão já
causou retrabalho neste projeto.

## Convenções obrigatórias (ler antes de gerar qualquer classe nova)

- `/home/molivio/workspace/desenvol/java/template/padrao-lombok-mapstruct.md`
- `/home/molivio/workspace/desenvol/java/template/padrao-de-testes.md`

Resumo rápido (ler os docs para o detalhe completo):

- **Domínio puro**: `application/core/*` nunca importa Spring/JPA/MapStruct. Classes de domínio
  usam `@Getter`, construtor **privado** validando invariantes + `@Builder` sobre esse
  construtor, fábrica estática (`Contato.cadastrar(...)`), nunca setters — mudança de estado via
  método de negócio nomeado (ex.: `inativar()`).
- **Enums de domínio**: sufixo `Enum`, campo `description` em pt-BR,
  `@RequiredArgsConstructor @Getter`, `fromDescription(String)` case-insensitive lançando
  `IllegalArgumentException`.
- **Fora do domínio** (entity, DTO): `@Getter @NoArgsConstructor(PROTECTED) @AllArgsConstructor
  @Builder` liberados, sem restrição.
- **Mappers**: MapStruct fora do domínio; domínio↔entity em `adapters/persistence/mapper/`;
  domínio↔DTO em `adapters/web/mapper/` com sufixo `WebMapper` (evita colisão de bean);
  `@Mapper(componentModel="spring")`; usar `injectionStrategy = InjectionStrategy.CONSTRUCTOR`
  quando o mapper depende de outro mapper (`uses = ...`) e precisar ser instanciado sem contexto
  Spring em teste unitário.
- **Testes**: unit = mesmo pacote da produção + sufixo `Test`; `@DisplayName("Given ... When ...
  Then ...")` igual ao nome do método; corpo sempre: dado → `setupGiven<Nome>` → ação →
  `verifyGiven<Nome>` (verify sempre existe, mesmo sem setup); exceptions via `catchThrowable`;
  dados de teste via classes `Support` (`default<Classe>()` retornando `InstancioApi<T>`, modo
  estrito — usar `.set(field(...), null)` explícito, nunca `.ignore(...)`). Unit tests continuam
  JUnit5 puro e ficam no módulo da própria camada (`adapters:persistence`, `adapters:web`,
  `application`).
  Teste de integração (Cucumber/Gherkin BDD + Testcontainers) fica **só no módulo
  `configuration`**, nunca nos demais — mesmo quando o cenário cobre só um adapter isolado (ex.:
  persistência sem web, ViaCEP sem banco). Uma única configuração Cucumber pra todo o projeto:
  um `CucumberIT` (`@Suite`, glue recursivo em `com.solucao.hexagonal.contatos.it`) e um
  `CucumberSpringConfiguration` (`@CucumberContextConfiguration` + `@SpringBootTest` sem
  `classes=` — contexto completo via `ContatosApplication`, `container`/`WireMock` singleton
  estático, sem `@Testcontainers`/`@RegisterExtension`, que são só JUnit Jupiter), os dois direto
  em `configuration/src/test/java/.../it`. Step Definitions ficam em subpacotes por assunto
  (`it.persistencia`, `it.viacep`, `it.contato`) só pra organização — não criam contexto Spring
  próprio, todos usam o mesmo `CucumberSpringConfiguration`. `.feature` em
  `src/test/resources/features/`. **Texto Gherkin (Feature/Scenario/Given/When/Then) e as
  anotações `@Given`/`@When`/`@Then` das Step Definitions são em português** — diferente do
  `@DisplayName` dos unit tests (esses continuam em inglês). `./gradlew test` já precisa de
  Docker no módulo `configuration` (não só `check`).

## Estrutura de módulos (Gradle multi-módulo)

Desde 06/12/2026 o projeto é multi-módulo Gradle — um módulo por camada hexagonal, não só
pacote por convenção. A direção de dependência é imposta pelo compilador (cada `build.gradle`
só declara os módulos de que depende), não só por convenção de código.

```
contatos (root)
├── application              módulo — core/{domain,exception}, service, ports/{in,out}
│   (testFixtures: support/domain/* — ContatoSupport, EnderecoSupport)
├── common                    módulo — placeholder, sem código ainda, só package-info.java
├── configuration              módulo — bootstrap (@SpringBootApplication, application.properties),
│   │                          único que aplica o plugin Spring Boot (bootJar/bootRun);
│   │                          único lugar com contexto Spring completo → ContatoControllerIT mora aqui
│   └── configuration/        (placeholder — OpenAPI/CORS, ainda sem release confirmado p/ Boot 4)
└── adapters
    ├── persistence           módulo — adapter/config/entity/mapper/repository (JPA/H2+Postgres)
    ├── web                   módulo — config/feign (ViaCEP), exception, in, out, dto, mapper
    │   (testFixtures: support/request/contato/ContatoRequestSupport)
    └── messageria            módulo — placeholder vazio (adapter/config/service), sem integração ainda
```

Grafo de dependência: `application` não depende de nada; `adapters:persistence`,
`adapters:web` e `adapters:messageria` dependem só de `application`; `configuration` depende de
todos (é quem monta o app). `common` é independente, usado por quem precisar.

Pontos de atenção específicos de multi-módulo (ver `build.gradle` raiz e de cada módulo):
- `-parameters` no compilador precisa ser explícito no `build.gradle` raiz — o plugin Spring
  Boot só aplicava isso automaticamente quando era um módulo único; sem ele, `@PathVariable`
  sem `name` explícito quebra em runtime.
- `-Amapstruct.unmappedTargetPolicy=ERROR` só nos módulos que usam MapStruct
  (`adapters:persistence`, `adapters:web`), não no root.
- Todo teste de integração (Cucumber/Testcontainers) mora em `configuration`, mesmo o que exercita
  só `adapters:persistence` ou só `adapters:web` isoladamente — não existe bootstrap Spring
  próprio por adapter: todas as Step Definitions usam o único `CucumberSpringConfiguration`
  (contexto completo via `ContatosApplication`), injetando direto o bean do adapter que
  precisam (`ContatoPersistenceAdapter`, `ViaCepAddressAdapter`, `MockMvc`).
- Compartilhamento de test support entre módulos via plugin `java-test-fixtures`
  (`src/testFixtures`), não `src/test` — `src/test` de um módulo não é visível para outro.

Regra dura (continua valendo, agora também reforçada por módulo): `ports/in` expõe casos de uso
(um comando dedicado por caso de uso, nunca a entidade de domínio); `ports/out` não é sinônimo de
banco (`BuscarEnderecoPort` é uma chamada HTTP externa); `ContatoService` só injeta as duas
ports, nunca JPA/DTO/Feign diretamente.

## Comandos

```bash
./gradlew clean build              # compila + testa todo módulo (unit + *IT Cucumber; precisa Docker)
./gradlew test                      # mesma coisa isolada (unit + *IT Cucumber, mesmo sourceSet)
./gradlew check                     # test + verificações estáticas, todo módulo
./gradlew :configuration:bootRun    # roda local com H2
```

Smoke test manual (ViaCEP real, sem stub):

```bash
curl -X POST localhost:8080/api/v1/contatos -H 'Content-Type: application/json' \
  -d '{"nome":"Fulano","email":"fulano@ex.com","cep":"01310100"}'
curl localhost:8080/api/v1/contatos
```

## Estado atual (06/12/2026)

Projeto completo e funcional: domínio, ports, service, adapter de persistência (JPA/H2+Postgres),
adapter ViaCEP (Feign+WireMock), controller REST, `ApiExceptionHandler` (RFC 9457 ProblemDetail),
testes unit + integration cobrindo todas as camadas. `./gradlew clean build` verde (unit +
integration).

Revisão arquitetural feita via proxy do agente `spring-architect` (plugin
`spring-boot-4-skills`, ainda não registrado nesta sessão como `subagent_type` nativo — precisa
restart do Claude Code para registrar). Resultado: arquitetura hexagonal aprovada, 2 ajustes não
bloqueantes já aplicados:

1. `Endereco.criar` lança `CepInvalidoException` (não `IllegalArgumentException` genérica) —
   consistente com o 422 do `ApiExceptionHandler`.
2. `@Transactional` está em `ContatoPersistenceAdapter.salvar` (não em `ContatoService`), porque
   o service chama a ViaCEP (HTTP externo) antes de persistir e isso não deve ficar dentro da
   transação de banco.

Três bugs reais encontrados via smoke test manual (não pelos testes automatizados originais,
testes foram fortalecidos depois para cobrir o caso real):
- `ApiExceptionHandler` engolia exceções inesperadas sem logar — corrigido com `log.error`.
- `ViaCepResponse.erro` era `boolean` primitivo; resposta real de sucesso da ViaCEP **não** tem
  o campo `erro` — corrigido para `Boolean` (wrapper) + `Boolean.TRUE.equals(...)`.
- ViaCEP real retorna `cep` com hífen (`"01310-100"`); `Endereco` exige 8 dígitos puros —
  corrigido com normalização (`@Named("normalizarCep")` no `EnderecoWebMapper`).

## Modularização Gradle (06/12/2026)

Projeto migrado de módulo único pra multi-módulo Gradle (ver "Estrutura de módulos" acima),
a pedido explícito do usuário — layout exato deu dele, não inferido. `./gradlew clean check`
verde (unit + integration, todo módulo) e smoke test manual contra ViaCEP real repetido com
sucesso após a migração. Revisão de camadas supervisionada pela skill `hexagonal-architecture`
(plugin `spring-boot-4-skills`) durante a migração — nenhum problema encontrado (ports in/out
já separados, `@Transactional` já fora do domínio, sem uso de `@MockBean`/aop legado).

## Pendências / próximos passos

- Marketplace `rrezartprebreza/spring-boot-skills` já instalado globalmente (plugin
  `spring-boot-4-skills`). Specialists disponíveis: `spring-architect`, `spring-implementer`,
  `spring-reviewer`, `spring-test-engineer`. Para usá-los como `subagent_type` nativo (não
  proxy), reiniciar a sessão do Claude Code.
- Roadmap de longo prazo (não iniciado): transformar cada tipo de classe acima em uma Skill de
  scaffolding própria (`domain-aggregate`, `domain-enum`, `port-in-usecase`, `port-out`,
  `application-service`, `persistence-adapter`, `web-controller`+`web-dto`+`web-mapper`,
  `feign-out-adapter`, `exception-handling-rfc9457`, `unit-test-support`,
  `integration-test-testcontainers`/`-wiremock`) e depois um agente orquestrador que decompõe uma
  feature em linguagem natural por camada e invoca essas skills em sequência. Skills AWS
  (Lambda, API Gateway, DynamoDB) entram num incremento futuro dedicado.
- `adapters:messageria` é só placeholder (pastas `adapter/config/service` vazias, com
  `package-info.java`) — sem integração de mensageria real ainda; preencher quando houver uma
  feature concreta que precise (Kafka/RabbitMQ/etc.).
