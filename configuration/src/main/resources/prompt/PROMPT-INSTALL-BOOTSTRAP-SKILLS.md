# Prompt para instalar as skills `feature-orchestrator` + `bootstrap-hexagonal-project` + `detect-project-structure`

Copie esta mensagem inteira (do início ao fim) e cole como prompt pro agente de código (Claude
Code ou equivalente com ferramentas de arquivo) rodando no ambiente da empresa. Ele não precisa
de internet, git nem zip — só criar os arquivos abaixo exatamente como estão.

---

## Instrução pro agente

Crie, dentro do projeto atual, a pasta `.claude/skills/` (se não existir) e, dentro dela, cada um
dos arquivos listados abaixo, no caminho exato indicado, com o conteúdo exato indicado (entre os
marcadores de código de 4 crases ```` ```` ````). Não resuma, não reformate, não "corrija" nada —
copie literalmente, inclusive os blocos de 3 crases que aparecem DENTRO de alguns arquivos (eles
são conteúdo do arquivo, não marcador de fim). Depois de criar todos, confirme a lista de
arquivos criados.

Esses 3 skills dependem um do outro: `feature-orchestrator` chama `detect-project-structure`
sempre, e `bootstrap-hexagonal-project` quando o projeto ainda não é modular. Sem os 3 juntos,
nenhum funciona sozinho.

### Arquivo: `.claude/skills/feature-orchestrator/SKILL.md`

````markdown
---
name: feature-orchestrator
description: >
  Use when asked to set up, configure, bootstrap or scaffold the initial hexagonal structure of
  a Spring Boot project ("configurar a estrutura inicial hexagonal neste projeto", "iniciar
  arquitetura hexagonal", "bootstrap this project with hexagonal architecture"), or to add a
  whole feature in natural language (e.g. "add endpoint to cancel an order", "create a Product
  resource", "criar recurso Pedido") to one. Entry point for this hexagonal-scaffolding-skills
  package: decomposes the request by layer and invokes the right scaffolding skill from this
  same package in order (detection, bootstrap, domain, ports, service, adapters, web, tests).
  Always generates the modular Gradle/Maven layout (application/adapters/configuration
  modules), never a single-module or generic domain/application/infrastructure layout. Prefer
  this over a generic hexagonal-architecture advisory skill whenever files must actually be
  created or an existing project modified.
---

# Feature orchestrator

Não escreve arquivo nenhum por conta própria — só decide **qual skill chamar, em que ordem**, e
com que contexto (amend vs create). Quem escreve é a skill de cada camada.

## Passo 0 — checagem de estrutura (sempre primeiro, sem exceção)

Invocar `detect-project-structure`. Ramificar pelo `state` reportado:
- `none` ou `single-module` → invocar `bootstrap-hexagonal-project`, confirmando build tool
  com o usuário se ainda não souber, e seguir pro passo 1 tratando o projeto como recém-criado
  (sem agregação existente pra estender).
- `partial-multi-module` → **parar**, mostrar o relatório de detecção pro usuário, pedir
  resolução explícita antes de continuar. Nunca decidir sozinho.
- `complete-multi-module` → seguir direto pro passo 1, usando `basePackage`/`moduleNames`
  reportados.

## Passo 1 — tabela de decisão (heurística inicial, não exaustiva)

| Sinal em linguagem natural | Camadas tocadas | Skills, em ordem |
|---|---|---|
| "criar recurso/agregação X com campos..." | domínio, portas, service, persistência, web, teste | `domain-aggregate` → `domain-enum` (se houver campo de status/categoria) → `port-out` → `port-in-usecase` (um por verbo: criar/buscar/listar) → `application-service` → `persistence-entity-adapter` → `web-controller-dto-mapper` → `unit-test-support` (depois de cada arquivo acima) → `integration-test-testcontainers-wiremock` |
| "adicionar endpoint pra `<verbo>` um X já existente" (ex.: cancelar pedido) | domínio (método novo), port-in, service, web | `domain-aggregate` *(amend — novo método de negócio)* → `port-in-usecase` *(novo verbo)* → `application-service` *(amend)* → `web-controller-dto-mapper` *(amend)* → `unit-test-support` → `integration-test-testcontainers-wiremock` *(amend — novo Scenario no `.feature` existente)* |
| "X precisa buscar dado de sistema externo Y" | port-out, feign adapter | `port-out` (variante dado externo) → `feign-out-adapter` → amarrar no `application-service` existente → `integration-test-testcontainers-wiremock` (stub WireMock pro cenário) |
| "adicionar caso de erro/resposta de falha pra X" | exceção de domínio, handler | `domain-exception` → `exception-handling-rfc9457` *(amend — novo `@ExceptionHandler` na classe única)* |

Quando o pedido não casa limpo com uma linha, raciocinar a partir do pedido real, sempre
preferindo **menos invocações mais cirúrgicas** a refazer a cadeia inteira de "nova agregação"
quando a agregação já existe em sua maior parte.

## Passo 2 — checagem amend-vs-create antes de cada chamada

Antes de invocar qualquer skill de tipo de classe, checar se o arquivo-alvo já existe. Cada
skill já documenta isso no próprio Gotchas ("não regenerar o arquivo inteiro, só adicionar a
peça nova") — o trabalho do orquestrador aqui é só passar adiante "isto é amend" vs "isto é
create", não duplicar essa lógica.

## Passo 3 — ordem fixa

`port-out`/`port-in-usecase` → `application-service` → `persistence-entity-adapter` →
`web-controller-dto-mapper` → `unit-test-support`. Sempre nessa direção
(`application`→`adapters`→`configuration`), porque `application-service` depende das interfaces
de porta já existirem, e os adapters implementam essas portas — fora de ordem quebra compilação
intermediária.

## Passo 4 — relatório final

Reportar sempre: build tool e estado detectados, skills invocadas em ordem, arquivos
criados vs alterados, e lembrete de rodar o build (`./gradlew clean check` ou
`mvn -q clean verify`, conforme o build tool detectado) — o orquestrador **não roda o build
sozinho** sem autorização explícita.

## Nomenclatura

Todo nome de classe, atributo e método gerado por qualquer skill chamada em sequência é sempre
em **inglês** (`OrderService`, `findById`, `customerName`) — mesmo quando o pedido original do
usuário veio em pt-BR. Exceções que continuam pt-BR, já documentadas na skill de cada camada:
mensagem de exceção de domínio, texto de `.feature`/anotações `@Given`/`@When`/`@Then`, e o
campo `description` de enum de domínio — são conteúdo de negócio, não identificador de código.

## Gotchas
- Agente pula o passo 0 "porque já sabe que o projeto existe" — sempre rodar detecção primeiro,
  mesmo quando parece óbvio; é o único jeito de pegar `partial-multi-module` a tempo.
- Agente traduz o pedido pt-BR do usuário direto pra identificador pt-BR no código gerado
  (`CadastrarPedidoUseCase`, `nomeCliente`) — sempre inglês; só mensagem de exceção, `.feature`/
  `@Given`/`@When`/`@Then` e `description` de enum continuam pt-BR.
- Agente decide sozinho sobre estrutura `partial-multi-module` e segue adiante — sempre parar e
  perguntar, nunca advinhar.
- Agente refaz a cadeia inteira de "nova agregação" pra um pedido que só precisa de amend numa
  camada — sempre preferir a invocação mínima que o pedido realmente exige.
- Agente roda o build sozinho ao final sem ter sido autorizado — só lembrar o comando, não
  executar.
````

### Arquivo: `.claude/skills/detect-project-structure/SKILL.md`

````markdown
---
name: detect-project-structure
description: >
  Use before any other hexagonal-scaffolding skill runs, and whenever asked "this project
  already has hexagonal structure?" or "is this Gradle or Maven?". Never guess build tool or
  project state — this skill establishes both facts from real files, not from assumption.
---

# Detecção de estrutura do projeto

Toda skill deste pacote (exceto esta) assume que você já rodou esta checagem na conversa atual.
Se não rodou, rode antes de escrever qualquer arquivo.

## O que checar, nesta ordem

### 1. Build tool
- `settings.gradle` ou `settings.gradle.kts` na raiz → **Gradle**.
- `pom.xml` na raiz com `<modules>` → **Maven multi-módulo**.
- `pom.xml` na raiz sem `<modules>`, ou `build.gradle` sem `include` → **single-module** (tem
  build file, mas não é modular — ainda precisa de bootstrap).
- Nenhum dos dois → **nenhum build tool** (`none`).

### 2. Estrutura hexagonal modular
Procure, não pelos nomes exatos do projeto `contatos`, mas pelo **formato**:
- Um módulo com `src/main/java/**/core/domain/**` (ou equivalente) e zero import de
  `jakarta.persistence`/`org.springframework.web`/`org.mapstruct` nesse caminho — domínio puro.
- Esse mesmo módulo com `core/ports/in/` (interfaces de use case) e `core/ports/out/` (interfaces
  de porta de saída) separados, dentro de `core/` — nunca confundir: `core/ports/in` = o que a
  app oferece, `core/ports/out` = o que a app precisa. Se encontrar `ports/in`/`ports/out` soltos
  (sem `core/`), é o layout antigo — relatar como achado, não presumir que é equivalente.
- Pelo menos um módulo de adapter (`adapters/persistence`, `adapters/web`, ou nomes
  equivalentes da empresa) implementando as interfaces de `core/ports/out`.
- Um módulo de composição (`configuration` ou equivalente) com a única classe
  `@SpringBootApplication` do projeto e o único lugar com plugin Boot real aplicado.

### 3. Pacote base
Leia a primeira classe de domínio encontrada, ou o `group`/`groupId` do build file, pra
determinar `<base>` (ex.: `com.empresa.hexagonal.pedidos`).

### 4. Sanidade da direção de dependência
Confirme que o módulo de domínio não depende de nenhum módulo `adapters:*`, e que o módulo de
composição é o único que depende de todos os outros. Se isso estiver violado (ex.: domínio com
import de JPA), **relate como achado, não corrija silenciosamente**.

## Saída

Reporte sempre estes 4 fatos, mesmo que sejam "desconhecido":

```
buildTool: gradle | maven | none
state: none | single-module | partial-multi-module | complete-multi-module
basePackage: <pacote ou "não determinado">
moduleNames: [lista ou "não aplicável"]
```

## Gotchas
- Agente assume Gradle só porque viu um `build.gradle` de um módulo filho, sem checar a raiz —
  sempre checar `settings.gradle`/`pom.xml` da raiz primeiro.
- Agente vê uma pasta chamada `domain/` e já conclui "estrutura completa" — tem que confirmar
  que `core/ports/in` e `core/ports/out` também existem e que o domínio é limpo (sem import de
  framework).
- Agente encontra estrutura parcial (ex.: só `adapters/web` existe, falta `adapters/persistence`)
  e decide sozinho rodar bootstrap por cima — isso é exatamente o caso que deve **parar e
  perguntar**, nunca decidir sozinho; bootstrapping em cima de estrutura parcial quebra wiring
  de flag de compilador de forma silenciosa.
- Agente usa nome de módulo específico do projeto `contatos` (`adapters/persistence`) como se
  fosse obrigatório — o formato importa, não o nome exato; outro projeto da empresa pode chamar
  o módulo de outro jeito.
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/SKILL.md`

````markdown
---
name: bootstrap-hexagonal-project
description: >
  Use when detect-project-structure reports state "none" or "single-module" and the user wants
  a new hexagonal Spring Boot project, or when asked directly to "configurar a estrutura
  inicial hexagonal neste projeto", bootstrap or scaffold one from scratch. Always produces a
  modular layout (Gradle or Maven, application/adapters/configuration modules — never
  single-module, never a generic domain/application/infrastructure layout). Never run this on
  "partial-multi-module" without explicit human override.
---

# Bootstrap de projeto hexagonal

Pré-requisito: rode `detect-project-structure` antes. Só prossiga se `state` for `none` ou
`single-module`. Em `partial-multi-module`, pare e peça confirmação explícita — não decida
sozinho.

## Perguntas a resolver antes de escrever qualquer arquivo

Apresente as perguntas abaixo como um menu — uma de cada vez ou em bloco único, mas sempre
**estruturadas e explícitas** (lista enumerada ou checklist), nunca diluídas em prosa corrida.
Todo item é **obrigatório e incondicional**: nenhum pode ser assumido, pulado ou decidido
sozinho porque "o valor óbvio já está claro" — isso vale mesmo quando `detect-project-structure`
já reportou algo no disco.

1. **Build tool**: `Gradle` ou `Maven` — escolha única. Decisão de mão única pra vida do
   projeto.
2. **Versão Java** — menu só com os números, sem descrição ao lado (a combinação
   Boot/Cloud/dependency-management aparece **depois**, numa aba própria, nunca colada na
   opção):
   ```
   ( ) 25
   (x) 21 (Recomendado)
   ( ) 17
   ( ) 11
   ```
   Assim que a versão for escolhida, mostre a aba **"Spring Boot"** com a combinação
   Boot/`io.spring.dependency-management`/Cloud daquela versão — valores vêm da Matriz abaixo,
   **já pré-mapeada**; não chame Context7 nesta etapa (ver "Matriz de versões verificadas e
   manutenção" abaixo — Context7 é coisa de manutenção da skill, não de uma invocação de
   bootstrap). Se a versão escolhida for `11`, a aba "Spring Boot" não existe — avise que nenhuma
   versão atual do Spring Boot suporta Java 11 (mínimo é Java 17 desde o Boot 3.0) e peça pro dev
   escolher 17, 21 ou 25 antes de seguir.
3. **Adapters** (checklist, múltipla escolha) — apresente só a lista, sem nota explicando por que
   `application`/`common`/`configuration` não entram (isso é regra interna da skill, não
   aparece pro dev):
   ```
   [ ] messaging
   [ ] persistence
   [ ] queue
   [x] web
   ```
   `web` vem pré-marcado como sugestão; o dev pode desmarcar. `application`, `common` e
   `configuration` **nunca entram nessa pergunta** — são sempre gerados, sem exceção. Se o dev
   não confirmar nenhum adapter, crie só a pasta `adapters/` vazia (sem subpasta, sem build
   file/pom — ela não é módulo Gradle/Maven próprio, só o diretório que os agruparia); nunca
   omita o diretório inteiro nesse caso. Registre no relatório final quando isso acontecer.
   Proibido assumir "todos" ou "nenhum" sem essa pergunta ter sido feita e respondida.
4. **Pacote base/group** (`<base>`): pergunta **obrigatória e incondicional**, sempre na mesma
   mensagem em que outras perguntas forem feitas. Formato fixo de menu (2 opções, nunca texto
   livre):
   ```
   1 - Manter <valor> (recomendado)
   2 - Trocar
   ```
   onde `<valor>` é o que `detect-project-structure` já reportou (inclusive de build file
   remanescente de tentativa cancelada/incompleta, com `src/` ainda ausente) ou, se nada foi
   reportado, o default `com.template.demo`. Se o dev escolher "2 - Trocar", peça o valor em
   seguida. Vale mesmo quando esse valor bate com a convenção conhecida da empresa/projeto de
   referência. Proibido decidir sozinho que a pergunta "não tem alternativa real" ou "não é
   genuína" e pular por isso — convenção conhecida não é confirmação do usuário nesta invocação;
   só prossiga sem perguntar se o group já veio explícito no próprio pedido desta invocação.
5. Nomes dos módulos: padrão `application`, `common`, `configuration`, `adapters/persistence`,
   `adapters/web`, `adapters/messaging`, `adapters/queue` — pode variar por convenção da empresa,
   mas o **formato** (domínio isolado, adapters implementando portas, um módulo de composição só)
   é obrigatório.

## Matriz de versões verificadas e manutenção

A compatibilidade Java/Boot/Cloud/`io.spring.dependency-management` já é conhecida **antes** de
qualquer bootstrap — mapeada aqui na skill, não descoberta durante o atendimento ao dev.
Context7 só entra em cena quando alguém está **mantendo esta skill** (mapeando uma versão Java
nova ainda sem linha na Matriz, ou atualizando uma linha existente pra uma release mais nova do
Boot/Cloud) — nunca como parte de uma invocação normal de bootstrap.

### Matriz (pré-mapeada — uma invocação de bootstrap só lê esta tabela)

| Java | Spring Boot | `io.spring.dependency-management` | Spring Cloud | Situação |
|---|---|---|---|---|
| 25 | 4.2.0 | 1.1.7 | 2026.0.0 | Dentro do intervalo do Boot 4.2.x (Java 17–27); combo idêntica à 21, build real ainda não repetido nesta versão específica de Java |
| 21 | 4.2.0 | 1.1.7 | 2026.0.0 | **Default/recomendado** — único ponto com build real verificado (Gradle e Maven, ver "Ramo Gradle"/"Ramo Maven") |
| 17 | 4.2.0 | 1.1.7 | 2026.0.0 | Piso mínimo do Boot 4.2.x; combo idêntica à 21, build real ainda não repetido nesta versão específica de Java |
| 11 | — | — | — | **Incompatível.** Nenhuma versão atual do Spring Boot suporta Java 11 — o piso subiu pra Java 17 a partir do Boot 3.0 e continua 17 no Boot 4.x. Não ofereça combinação nenhuma; avise o dev e peça 17/21/25. |

Fonte: `docs.spring.io/spring-boot/4.0-SNAPSHOT/system-requirements.html` (Boot 4.x: Java 17–27)
e `docs.spring.io/spring-boot/3.5/system-requirements.html` (Boot 3.5.x: Java 17–25) — consultados
via Context7 na manutenção desta skill. 21 segue sendo o único com build real rodado ponta a
ponta (projeto de referência `contatos`/`modelo-hexagonal` em Gradle, reactor Maven descartável
citado no "Ramo Maven"); 25 e 17 usam a mesma combinação Boot/Cloud/dependency-management por
estarem dentro do intervalo suportado, mas sem repetição do build real nesta sessão.

### Fluxo de manutenção da Matriz (não roda durante um bootstrap comum)

Só segue este fluxo quem está **editando esta skill-fonte** pra mapear Java/Boot novo:

1. `resolve-library-id` para "Spring Boot", depois `query-docs` sobre requisitos de versão Java
   (`system-requirements`) e compatibilidade de Spring Cloud/`io.spring.dependency-management`
   pra aquela versão de Boot.
2. Escreva a linha nova (ou atualize a existente) na tabela acima, com a fonte consultada.
3. Nunca edite os `.template` files como efeito colateral desse mapeamento — a Matriz é só texto
   de referência; os `.template` continuam com os placeholders (`{{javaVersion}}`,
   `{{springBootVersion}}`, etc.) preenchidos em cada bootstrap individual a partir da linha da
   Matriz escolhida pelo dev.

Durante um bootstrap normal, os valores da linha escolhida na Matriz preenchem direto os
placeholders `{{javaVersion}}`, `{{springBootVersion}}`, `{{dependencyManagementVersion}}`,
`{{springCloudVersion}}` já existentes nos templates (`root-build.gradle.template`,
`root-pom.xml.template`) — nenhuma consulta a Context7, nenhuma edição de `.template`.

## Layout sempre gerado (modular, nunca single-module)

`application`, `common` e `configuration` são sempre gerados. `adapters/*` só nasce o que foi
escolhido no checklist da pergunta 3 — o diagrama abaixo mostra os 4 possíveis, mas um bootstrap
real só cria as pastas marcadas. Se nenhum adapter foi marcado, crie `adapters/` como pasta vazia
mesmo assim (não é módulo Gradle/Maven, não entra em `settings.gradle`/`<modules>` — só o
diretório que os agruparia quando algum for adicionado depois):

```
<projeto>/
├── application/                 core/{domain/{exception,enums},ports/{in,out},service}, utils — zero Spring exceto spring-context
├── common/                       placeholder, só package-info.java
├── configuration/                composição: único @SpringBootApplication, único módulo com plugin Boot real
└── adapters/                     só os escolhidos no checklist:
    ├── persistence/              entity/mapper/adapter/repository/config (JPA)
    ├── web/                      controller/dto/mapper/config (REST + clientes HTTP externos)
    ├── messaging/               placeholder, só package-info.java
    └── queue/                    placeholder, só package-info.java
```

`application` em detalhe (tudo sob `core/`, único nível de agregação é `core.domain.<modulo>` —
exceção e enum são pacotes compartilhados, não por agregado):
```
application/src/main/java/<base>/
├── (bare)
├── utils/
└── core/
    ├── domain/
    │   ├── <modulo>/             por agregado — criado por domain-aggregate, não no bootstrap
    │   ├── exception/            compartilhado — domain-exception
    │   └── enums/                compartilhado — domain-enum ("enum" é palavra reservada, usa-se "enums")
    ├── ports/
    │   ├── in/                   port-in-usecase
    │   └── out/                  port-out
    └── service/
        └── <modulo>/             por agregado — application-service
```

Grafo de dependência: `application` não depende de nada local; `adapters:*` dependem só de
`application`; `configuration` depende só dos adapters que foram gerados. `common` independente.

## Pacote base: `<base>` puro em todo módulo, nunca com sufixo de módulo

**Regra dura**: o pacote Java é sempre `<base>` — exatamente o mesmo texto, char por char, em
`application`, `common`, `configuration` e em qualquer `adapters/<nome>` gerado (`persistence`,
`web`, `messaging`, `queue`). Quem diferencia um módulo do outro é o módulo Gradle/Maven (pasta +
`build.gradle`/`pom.xml` separado), nunca o namespace Java. Nunca escreva `<base>.application`,
`<base>.adapters.web`, `<base>.adapters.persistence`, `<base>.adapters.messaging`,
`<base>.adapters.queue` nem `<base>.common` — o nome do módulo não entra no pacote.

Sub pacotes de propósito (não de módulo) continuam normalmente direto sob `<base>`, criados por
cada skill de camada quando rodar — ex.: `<base>.core.domain.<modulo>`,
`<base>.core.domain.exception`, `<base>.core.domain.enums`, `<base>.core.ports.in`,
`<base>.core.ports.out`, `<base>.core.service.<modulo>`, `<base>.entity.<modulo>`,
`<base>.mapper.<modulo>`, `<base>.repository`, `<base>.adapter`, `<base>.config`,
`<base>.dto.<modulo>`. Tudo isso fica **sob `core/`** dentro de `application` — nunca
`<base>.ports.in`/`<base>.ports.out`/`<base>.service` soltos (caminho antigo, descontinuado).
Exceção: as 6 pastas-esqueleto de `application` (`core.domain`, `core.domain.exception`,
`core.domain.enums`, `core.ports.in`, `core.ports.out`, `core.service`) já nascem vazias no
bootstrap (ver lista abaixo) — as outras (`core.domain.<modulo>`, `entity`, `mapper`,
`repository`, `adapter`, `config`, `dto`, etc.) continuam só nascendo quando a skill de camada
correspondente rodar (`domain-aggregate`, `persistence-entity-adapter`,
`web-controller-dto-mapper`, etc.).

Mesmo sem nenhuma classe de feature ainda, **todo módulo gerado** sai do bootstrap com o pacote
base materializado em disco — nunca só o `build.gradle`/`pom.xml` sem a pasta
`src/main/java/<base-como-caminho>/` correspondente. Crie um `package-info.java` vazio
(`package <base>;`) em cada um destes módulos:
- `application` → `package-info.java` em `<base>` (bare), `<base>.utils`, `<base>.core.domain`,
  `<base>.core.domain.exception`, `<base>.core.domain.enums`, `<base>.core.ports.in`,
  `<base>.core.ports.out` **e** `<base>.core.service` — as 8 pastas-esqueleto sempre, mesmo sem
  nenhuma classe de domínio/port/service ainda; conteúdo real (agregado, exceção, enum,
  use-case, port-out, `@Service`) fica pra `domain-aggregate`, `domain-exception`, `domain-enum`,
  `port-in-usecase`, `port-out`, `application-service` criarem quando a feature concreta pedir.
- `adapters/web` (se escolhido) → `package-info.java` em `<base>` (bare).
- `adapters/persistence` (se escolhido) → `package-info.java` em `<base>` (bare).
- `common` → `package-info.java` em `<base>` (bare) — módulo inteiro é só isso por enquanto.
- `adapters/messaging` (se escolhido) → subpacotes `<base>.adapter`, `<base>.config`,
  `<base>.service` (propósito, não módulo), cada um com seu próprio `package-info.java` vazio —
  convenção do projeto de referência, mesmo módulo ainda sem integração real.
- `adapters/queue` (se escolhido) → mesmo padrão do `messaging`: subpacotes `<base>.adapter`,
  `<base>.config`, `<base>.service`, cada um com `package-info.java` vazio.
- `configuration` → `<base>` (raiz) com classe real (`@SpringBootApplication`) em vez de
  `package-info.java` — único módulo que já tem conteúdo real no bootstrap.

Sem isso, módulo fica com `src/main/java` fisicamente vazio — parece (e por IDE é exibido como)
"group não configurado", mesmo o `build.gradle` estando correto.

## Ramo Gradle

Templates em `templates/gradle/`:
- `settings.gradle.template`
- `root-build.gradle.template`
- `application-build.gradle.template`
- `adapters-persistence-build.gradle.template` (só se `persistence` escolhido)
- `adapters-web-build.gradle.template` (só se `web` escolhido)
- `configuration-build.gradle.template`

`messaging` e `queue` não têm `build.gradle` próprio (ver "herdam `subprojects{}`" abaixo).

**Placeholders de adapter condicional** (preenchidos a partir do checklist da pergunta 3, nunca
com os 4 fixos):
- `settings.gradle.template` → `{{includesAdapters}}`: uma linha `include 'adapters:<nome>'` por
  adapter escolhido (zero linhas se nenhum foi escolhido).
- `configuration-build.gradle.template` → `{{dependenciasAdapters}}`: uma linha
  `implementation project(':adapters:<nome>')` por adapter escolhido.

Regras obrigatórias (confirmadas no projeto de referência `contatos`):
- `-parameters` no compilador, em **todo** módulo (raiz, bloco `subprojects{}`) — sem a flag,
  `@PathVariable`/`@RequestParam` sem `name=` explícito quebra em runtime, porque só
  `configuration` tem o plugin Boot real agora (antes, em projeto single-module, o plugin Boot
  ligava isso sozinho).
- `-Amapstruct.unmappedTargetPolicy=ERROR` só nos módulos com mapper (`adapters/persistence`,
  `adapters/web`), nunca na raiz.
- Sem `java-test-fixtures`/`src/testFixtures` em nenhum módulo — projeto não usa esse source set;
  Instancio é `testImplementation` direto em cada módulo que precisar (`application`,
  `adapters/persistence`, `adapters/web`, `configuration`), nunca `testFixturesApi`. Ver
  `unit-test-support` pra onde os `Support` ficam.
- Plugin Boot real (`org.springframework.boot`) só em `configuration`; nos demais módulos, só
  `apply false` na raiz.
- BOM do Cucumber só em `configuration/build.gradle`, nunca na raiz.
- `common`, `adapters/messaging` e `adapters/queue` **não** ganham `build.gradle` próprio —
  herdam o bloco `subprojects{}` da raiz; crie só `package-info.java` vazio dentro deles.

`common`, `adapters/messaging` e `adapters/queue` (os dois últimos só se escolhidos): crie só
`package-info.java` vazio (sem build.gradle).

## Ramo Maven

Templates em `templates/maven/`:
- `root-pom.xml.template` (parent, `<packaging>pom</packaging>`, `<modules>`)
- `application-pom.xml.template`
- `adapters-persistence-pom.xml.template` (só se `persistence` escolhido)
- `adapters-web-pom.xml.template` (só se `web` escolhido)
- `configuration-pom.xml.template`
- `common-pom.xml.template`
- `adapters-messaging-pom.xml.template`, `adapters-queue-pom.xml.template` (mínimos, placeholder,
  só se `messaging`/`queue` escolhidos)

**Placeholders de adapter condicional** (mesmo princípio do Gradle, nunca os 4 adapters fixos):
- `root-pom.xml.template` → `{{modulosAdapters}}`: uma linha `<module>adapters/<nome></module>`
  por adapter escolhido.
- `configuration-pom.xml.template` → `{{dependenciasAdaptersMaven}}`: um bloco
  `<dependency>` completo (`groupId`/`artifactId adapters-<nome>`/`version`) por adapter
  escolhido.

Sem `src/testFixtures`/test-jar em nenhum módulo — mesma regra do Gradle (ver "Ramo Gradle"):
Instancio é `<dependency>` de escopo `test` direto em cada `pom.xml` que precisar, sem
`<classifier>tests</classifier>`/`<type>test-jar</type>` entre módulos.

**Verificado** (reactor de 6 módulos instanciado num projeto descartável, `mvn validate` e
`mvn compile` com dependências reais baixadas do Maven Central):
- Reactor inteiro (`mvn validate`/`compile`) resolve o parent, os 6 módulos e os BOMs (Boot,
  Cloud, Cucumber) sem erro.
- `-Amapstruct.unmappedTargetPolicy=ERROR` + `annotationProcessorPaths` (mapstruct-processor +
  lombok-mapstruct-binding) no `maven-compiler-plugin` de `adapters/persistence`: compilou uma
  entity + mapper reais e gerou `PedidoMapperImpl.java` em `target/generated-sources/annotations`
  — a ordem dos `annotationProcessorPaths` que era o ponto de maior risco funcionou de primeira.

**Ainda não verificado** contra convenção Maven real da empresa (só testado isolado):
- `spring-boot-maven-plugin`/`repackage` em `configuration` com classe `@SpringBootApplication`
  real (só testado o branch Gradle até esse ponto).

Diferença real de comportamento Maven vs Gradle a registrar: escopo `compile` do Maven propaga
transitivamente (diferente do `implementation` do Gradle) — ainda assim, declare as
dependências de `configuration` explicitamente (não confie só na transitividade), pra manter
simetria com o comportamento Gradle e não surpreender quem troca de projeto.

Só `configuration/pom.xml` aplica o `spring-boot-maven-plugin` (goal `repackage`).

## Depois de gerar

Não crie nenhuma classe de agregação específica — isso é trabalho das outras skills
(`domain-aggregate`, etc.), chamadas em seguida pelo `feature-orchestrator` ou manualmente.

Se o dev pediu uma versão Java sem linha completa na Matriz (hoje não acontece — 25/21/17 têm
linha; só 11 fica de fora por ser incompatível), registre isso no relatório final. Atualizar a
Matriz é trabalho de manutenção da skill-fonte (ver seção acima), nunca algo que acontece sozinho
dentro de um bootstrap.

## Gotchas
- Agente gera projeto single-module "porque é mais simples pra começar" — nunca: a regra do
  usuário é sempre modular, mesmo pro primeiro commit.
- Agente aplica o plugin Boot real em mais de um módulo (ex.: em `application` também) — só
  `configuration` pode ter o plugin Boot de verdade; os demais usam `apply false`/nada.
- Agente esquece a flag `-parameters` por achar que o Spring Boot já cuida disso sozinho — isso
  só era verdade em projeto single-module com o plugin Boot aplicado ali; em multi-módulo,
  precisa declarar explicitamente em todo módulo.
- Agente bootstrap em cima de `partial-multi-module` sem perguntar — pare, sempre.
- Agente vê `basePackage` já reportado por `detect-project-structure` (ex.: sobra de build file
  de uma tentativa cancelada, `src/` ainda ausente) e trata como decisão já tomada — sempre
  perguntar "manter ou trocar o group `<valor>`?" antes de escrever qualquer arquivo, mesmo
  quando o valor já está no disco.
- Agente decide sozinho que a pergunta do group "não tem alternativa real" por bater com
  convenção conhecida (ex.: `com.solucao.hexagonal` do projeto de referência) e só pergunta a
  versão de Java, chamando essa de "única pergunta genuína" — group é pergunta obrigatória
  sempre, nunca fica de fora do lote de perguntas por julgamento do agente sobre ser óbvia.
- Agente cria `build.gradle`/`pom.xml` e para por aí em `application`, `adapters/web` e
  `adapters/persistence`, deixando `src/main/java` fisicamente vazio — sempre materialize o
  `package-info.java` do pacote base de cada módulo (ver seção acima), mesmo sem nenhuma classe
  de feature ainda.
- Agente repete o nome do módulo dentro do pacote Java (ex.: `<base>.adapters.persistence`,
  `<base>.adapters.web`, `<base>.application`, `<base>.common`) — errado, mesmo copiando do
  projeto de referência `contatos` (que usa esse padrão antigo). Pacote é sempre `<base>` puro;
  diferenciação é só por módulo Gradle/Maven, nunca por namespace Java.
- Agente chama Context7 durante um bootstrap comum pra "confirmar" Java 25/21/17 — errado, a
  Matriz já está pré-mapeada; Context7 só roda em manutenção da skill-fonte, nunca atendendo um
  dev.
- Agente deixa o dev escolher Java 11 e segue com alguma combinação Boot "mais antiga" sem
  avisar — errado: nenhuma versão atual do Spring Boot (3.5.x nem 4.x) suporta Java 11, a skill
  não tem combinação pra oferecer; sempre bloquear e pedir 17/21/25.
- Agente mostra a descrição completa da combinação Boot/Cloud/dependency-management colada na
  própria opção do menu de versão Java (ex.: "21 (recomendado) — única combinação verificada...")
  — errado; o menu de versão Java mostra só os números, a combinação aparece depois, na aba
  "Spring Boot" separada.
- Agente mostra a nota "(application, common e configuration sempre são gerados, não entram
  aqui)" junto do checklist de adapters pro dev — errado; isso é regra interna da skill, a
  pergunta mostra só a lista de adapters.
- Agente pergunta o group como texto livre ("qual o group?") em vez do menu de 2 opções
  ("1 - Manter `<valor>` (recomendado)" / "2 - Trocar") — formato é sempre esse, texto livre só
  entra depois, se o dev escolher "2 - Trocar".
- Agente, com nenhum adapter marcado no checklist, omite a pasta `adapters/` inteira — errado;
  crie a pasta vazia mesmo assim (ver "Layout sempre gerado").
- Agente cria só `<base>` (bare) e `<base>.utils` em `application`, deixando `core.domain`,
  `core.domain.exception`, `core.domain.enums`, `core.ports.in`, `core.ports.out` e
  `core.service` pra nascerem só quando uma skill de camada rodar — errado; essas 6
  pastas-esqueleto (com `package-info.java` vazio) já nascem no bootstrap, sem esperar
  `domain-aggregate`/`domain-exception`/`domain-enum`/`port-in-usecase`/`port-out`/
  `application-service`.
- Agente cria `core/exception`, `ports/in`, `ports/out` ou `service` soltos (fora de `core/`) —
  caminho antigo, descontinuado; tudo isso vive dentro de `core/` agora.
- Agente mistura convenção Gradle e Maven no mesmo projeto (ex.: gera `pom.xml` e
  `build.gradle` juntos) — escolha é única e exclusiva, perguntada uma vez.
- Agente esquece `repositories { mavenCentral() }` dentro do bloco `subprojects{}` da raiz —
  sem isso nenhuma dependência resolve e o build falha na primeira sincronização, não só no
  build final.
- Agente usa `org.testcontainers:junit-jupiter`/`org.testcontainers:postgresql` (sem prefixo)
  pra Testcontainers 2.x — esses artefatos pararam em 1.21.x; a partir do 2.0.0 o nome mudou pra
  `testcontainers-junit-jupiter`/`testcontainers-postgresql`. Erro só aparece na resolução de
  dependência do módulo `configuration`, não antes.
- Agente gera os 4 adapters (`messaging`, `persistence`, `queue`, `web`) direto "porque é o
  padrão" sem fazer a pergunta 3 — errado, checklist de adapters é obrigatório sempre, igual ao
  group; nenhum adapter nasce sem ter sido escolhido na resposta desta invocação.
- Agente preenche `{{dependenciasAdapters}}`/`{{dependenciasAdaptersMaven}}` em
  `configuration` com um adapter que o dev não marcou no checklist (cópia de memória do padrão
  antigo, sempre-3-adapters) — quebra o build na hora, porque o módulo Gradle/Maven daquele
  adapter nem existe.
- Agente aplica `java-test-fixtures` (Gradle) ou `maven-jar-plugin`/goal `test-jar` (Maven) em
  algum módulo, ou declara Instancio como `testFixturesApi` — não usar; projeto não tem
  `src/testFixtures`, Instancio é sempre `testImplementation`/`<scope>test</scope>` direto em
  cada módulo que precisar (ver `unit-test-support`).
- Agente gera identificador (classe/atributo/método) em pt-BR nos templates — convenção agora é
  inglês pra tudo isso; só mensagem de exceção, texto de `.feature`/`@Given`/`@When`/`@Then` e
  `description` de enum continuam pt-BR.
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/gradle/settings.gradle.template`

````groovy
rootProject.name = '{{projeto}}'

include 'application', 'common', 'configuration'
{{includesAdapters}}
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/gradle/root-build.gradle.template`

````groovy
plugins {
	id 'org.springframework.boot' version '{{springBootVersion}}' apply false
	id 'io.spring.dependency-management' version '{{dependencyManagementVersion}}' apply false
}

ext.springCloudVersion = '{{springCloudVersion}}'

subprojects {
	apply plugin: 'java-library'
	apply plugin: 'io.spring.dependency-management'

	group = '{{groupId}}'
	version = '{{version}}'

	java {
		toolchain {
			languageVersion = JavaLanguageVersion.of({{javaVersion}})
		}
	}

	repositories {
		mavenCentral()
	}

	dependencyManagement {
		imports {
			mavenBom "org.springframework.boot:spring-boot-dependencies:{{springBootVersion}}"
			mavenBom "org.springframework.cloud:spring-cloud-dependencies:${springCloudVersion}"
		}
	}

	dependencies {
		compileOnly 'org.projectlombok:lombok'
		annotationProcessor 'org.projectlombok:lombok'
		testCompileOnly 'org.projectlombok:lombok'
		testAnnotationProcessor 'org.projectlombok:lombok'
		testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
	}

	// Mandatório em todo módulo: só 'configuration' tem o plugin Boot real agora, que antes
	// ligava -parameters sozinho num projeto single-module. Sem isto, @PathVariable/@RequestParam
	// sem name= explícito quebra em runtime.
	tasks.withType(JavaCompile).configureEach {
		options.compilerArgs += ['-parameters']
	}

	tasks.named('test') {
		useJUnitPlatform()
	}
}
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/gradle/application-build.gradle.template`

````groovy
plugins {
	id 'java-library'
}

dependencies {
	// Único dep Spring deste módulo: domínio e portas ficam puros, só @Service precisa disto.
	implementation 'org.springframework:spring-context'

	testImplementation 'org.instancio:instancio-junit:{{instancioVersion}}'
	testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/gradle/adapters-persistence-build.gradle.template`

````groovy
plugins {
	id 'java-library'
}

// Unmapped target field vira erro de compilação — nunca deixar campo sem mapear em silêncio.
tasks.withType(JavaCompile).configureEach {
	options.compilerArgs += ['-Amapstruct.unmappedTargetPolicy=ERROR']
}

dependencies {
	implementation project(':application')
	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'

	implementation 'org.mapstruct:mapstruct:{{mapstructVersion}}'
	annotationProcessor 'org.mapstruct:mapstruct-processor:{{mapstructVersion}}'
	// Mandatório: sem isto, MapStruct não enxerga getters/builders gerados pelo Lombok.
	annotationProcessor 'org.projectlombok:lombok-mapstruct-binding:{{lombokMapstructBindingVersion}}'

	runtimeOnly 'com.h2database:h2'
	runtimeOnly 'org.postgresql:postgresql'

	testImplementation 'org.instancio:instancio-junit:{{instancioVersion}}'
	testImplementation 'org.junit.jupiter:junit-jupiter'
	testImplementation 'org.assertj:assertj-core'
}
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/gradle/adapters-web-build.gradle.template`

````groovy
plugins {
	id 'java-library'
}

tasks.withType(JavaCompile).configureEach {
	options.compilerArgs += ['-Amapstruct.unmappedTargetPolicy=ERROR']
}

dependencies {
	implementation project(':application')
	implementation 'org.springframework.boot:spring-boot-starter-webmvc'
	implementation 'org.springframework.boot:spring-boot-starter-validation'
	implementation 'org.springframework.cloud:spring-cloud-starter-openfeign'

	implementation 'org.mapstruct:mapstruct:{{mapstructVersion}}'
	annotationProcessor 'org.mapstruct:mapstruct-processor:{{mapstructVersion}}'
	annotationProcessor 'org.projectlombok:lombok-mapstruct-binding:{{lombokMapstructBindingVersion}}'

	testImplementation 'org.instancio:instancio-junit:{{instancioVersion}}'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testImplementation 'com.fasterxml.jackson.core:jackson-databind'
}
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/gradle/configuration-build.gradle.template`

````groovy
plugins {
	id 'org.springframework.boot'
}

// BOM do Cucumber só aqui: único módulo que roda Gherkin IT.
dependencyManagement {
	imports {
		mavenBom "io.cucumber:cucumber-bom:{{cucumberVersion}}"
	}
}

bootJar {
	archiveBaseName = '{{projeto}}'
}

bootRun {
	systemProperty 'spring.profiles.active', System.getProperty('spring.profiles.active', 'local')
}

dependencies {
	// Dependências 'implementation' de outros módulos não vazam pro classpath de compilação de
	// quem consome — @SpringBootApplication e @EnableFeignClients vivem aqui, então precisam
	// ser declaradas direto, mesmo já vindo de adapters/web em runtime.
	implementation 'org.springframework.boot:spring-boot-starter'
	implementation 'org.springframework.cloud:spring-cloud-starter-openfeign'

	implementation project(':application')
	implementation project(':common')
	{{dependenciasAdapters}}

	testImplementation 'org.instancio:instancio-junit:{{instancioVersion}}'
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testImplementation 'com.fasterxml.jackson.core:jackson-databind'

	testImplementation 'org.springframework.boot:spring-boot-testcontainers'
	// Artefatos renomeados no Testcontainers 2.x: junit-jupiter/postgresql (sem prefixo) só
	// existem até 1.21.x; a partir de 2.0.0 o nome é testcontainers-junit-jupiter/-postgresql.
	testImplementation 'org.testcontainers:testcontainers-junit-jupiter:{{testcontainersVersion}}'
	testImplementation 'org.testcontainers:testcontainers-postgresql:{{testcontainersVersion}}'
	testImplementation 'org.wiremock:wiremock-standalone:{{wiremockVersion}}'

	testImplementation 'io.cucumber:cucumber-java'
	testImplementation 'io.cucumber:cucumber-spring'
	testImplementation 'io.cucumber:cucumber-junit-platform-engine'
	testImplementation 'org.junit.platform:junit-platform-suite'
}
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/root-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<groupId>{{groupId}}</groupId>
	<artifactId>{{projeto}}</artifactId>
	<version>{{version}}</version>
	<packaging>pom</packaging>

	<modules>
		<module>application</module>
		<module>common</module>
		<module>configuration</module>
		{{modulosAdapters}}
	</modules>

	<properties>
		<maven.compiler.release>{{javaVersion}}</maven.compiler.release>
		<spring-boot.version>{{springBootVersion}}</spring-boot.version>
		<spring-cloud.version>{{springCloudVersion}}</spring-cloud.version>
		<lombok.version>{{lombokVersion}}</lombok.version>
		<mapstruct.version>{{mapstructVersion}}</mapstruct.version>
		<lombok-mapstruct-binding.version>{{lombokMapstructBindingVersion}}</lombok-mapstruct-binding.version>
		<instancio.version>{{instancioVersion}}</instancio.version>
		<testcontainers.version>{{testcontainersVersion}}</testcontainers.version>
		<wiremock.version>{{wiremockVersion}}</wiremock.version>
		<cucumber.version>{{cucumberVersion}}</cucumber.version>
	</properties>

	<dependencyManagement>
		<dependencies>
			<dependency>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-dependencies</artifactId>
				<version>${spring-boot.version}</version>
				<type>pom</type>
				<scope>import</scope>
			</dependency>
			<dependency>
				<groupId>org.springframework.cloud</groupId>
				<artifactId>spring-cloud-dependencies</artifactId>
				<version>${spring-cloud.version}</version>
				<type>pom</type>
				<scope>import</scope>
			</dependency>
		</dependencies>
	</dependencyManagement>

	<dependencies>
		<dependency>
			<groupId>org.projectlombok</groupId>
			<artifactId>lombok</artifactId>
			<scope>provided</scope>
		</dependency>
	</dependencies>

	<build>
		<pluginManagement>
			<plugins>
				<plugin>
					<groupId>org.apache.maven.plugins</groupId>
					<artifactId>maven-compiler-plugin</artifactId>
					<configuration>
						<!-- Mandatório em todo módulo, igual à flag -parameters do Gradle: sem isto,
						     @PathVariable/@RequestParam sem name= explícito quebra em runtime, porque só
						     'configuration' tem o plugin Boot real. -->
						<parameters>true</parameters>
					</configuration>
				</plugin>
			</plugins>
		</pluginManagement>
	</build>
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/application-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
	</parent>

	<artifactId>application</artifactId>

	<dependencies>
		<!-- Único dep Spring deste módulo: domínio e portas ficam puros, só @Service precisa disto. -->
		<dependency>
			<groupId>org.springframework</groupId>
			<artifactId>spring-context</artifactId>
		</dependency>

		<dependency>
			<groupId>org.instancio</groupId>
			<artifactId>instancio-junit</artifactId>
			<version>${instancio.version}</version>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/adapters-persistence-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
		<relativePath>../../pom.xml</relativePath>
	</parent>

	<artifactId>adapters-persistence</artifactId>

	<dependencies>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>

		<dependency>
			<groupId>org.mapstruct</groupId>
			<artifactId>mapstruct</artifactId>
			<version>${mapstruct.version}</version>
		</dependency>

		<dependency>
			<groupId>com.h2database</groupId>
			<artifactId>h2</artifactId>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>org.postgresql</groupId>
			<artifactId>postgresql</artifactId>
			<scope>runtime</scope>
		</dependency>

		<dependency>
			<groupId>org.instancio</groupId>
			<artifactId>instancio-junit</artifactId>
			<version>${instancio.version}</version>
			<scope>test</scope>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-compiler-plugin</artifactId>
				<configuration>
					<!-- Ordem verificada: compila entity+mapper reais e gera o *Impl corretamente
					     (testado num reactor descartável antes de publicar este template). -->
					<annotationProcessorPaths>
						<path>
							<groupId>org.projectlombok</groupId>
							<artifactId>lombok</artifactId>
							<version>${lombok.version}</version>
						</path>
						<path>
							<groupId>org.mapstruct</groupId>
							<artifactId>mapstruct-processor</artifactId>
							<version>${mapstruct.version}</version>
						</path>
						<path>
							<groupId>org.projectlombok</groupId>
							<artifactId>lombok-mapstruct-binding</artifactId>
							<version>${lombok-mapstruct-binding.version}</version>
						</path>
					</annotationProcessorPaths>
					<compilerArgs>
						<!-- Unmapped target field vira erro de compilação. -->
						<arg>-Amapstruct.unmappedTargetPolicy=ERROR</arg>
					</compilerArgs>
				</configuration>
			</plugin>
		</plugins>
	</build>
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/adapters-web-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
		<relativePath>../../pom.xml</relativePath>
	</parent>

	<artifactId>adapters-web</artifactId>

	<dependencies>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.cloud</groupId>
			<artifactId>spring-cloud-starter-openfeign</artifactId>
		</dependency>

		<dependency>
			<groupId>org.mapstruct</groupId>
			<artifactId>mapstruct</artifactId>
			<version>${mapstruct.version}</version>
		</dependency>

		<dependency>
			<groupId>org.instancio</groupId>
			<artifactId>instancio-junit</artifactId>
			<version>${instancio.version}</version>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-compiler-plugin</artifactId>
				<configuration>
					<annotationProcessorPaths>
						<path>
							<groupId>org.projectlombok</groupId>
							<artifactId>lombok</artifactId>
							<version>${lombok.version}</version>
						</path>
						<path>
							<groupId>org.mapstruct</groupId>
							<artifactId>mapstruct-processor</artifactId>
							<version>${mapstruct.version}</version>
						</path>
						<path>
							<groupId>org.projectlombok</groupId>
							<artifactId>lombok-mapstruct-binding</artifactId>
							<version>${lombok-mapstruct-binding.version}</version>
						</path>
					</annotationProcessorPaths>
					<compilerArgs>
						<arg>-Amapstruct.unmappedTargetPolicy=ERROR</arg>
					</compilerArgs>
				</configuration>
			</plugin>
		</plugins>
	</build>
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/configuration-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
	</parent>

	<artifactId>configuration</artifactId>

	<!-- BOM do Cucumber só aqui: único módulo que roda IT Gherkin. -->
	<dependencyManagement>
		<dependencies>
			<dependency>
				<groupId>io.cucumber</groupId>
				<artifactId>cucumber-bom</artifactId>
				<version>${cucumber.version}</version>
				<type>pom</type>
				<scope>import</scope>
			</dependency>
		</dependencies>
	</dependencyManagement>

	<dependencies>
		<!-- @SpringBootApplication e @EnableFeignClients vivem aqui: declare direto, mesmo já
		     vindo de adapters-web em runtime. -->
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.cloud</groupId>
			<artifactId>spring-cloud-starter-openfeign</artifactId>
		</dependency>

		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
		</dependency>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>common</artifactId>
			<version>${project.version}</version>
		</dependency>
		{{dependenciasAdaptersMaven}}

		<dependency>
			<groupId>org.instancio</groupId>
			<artifactId>instancio-junit</artifactId>
			<version>${instancio.version}</version>
			<scope>test</scope>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-testcontainers</artifactId>
			<scope>test</scope>
		</dependency>
		<!-- Artefatos renomeados no Testcontainers 2.x: junit-jupiter/postgresql (sem prefixo) só
		     existem até 1.21.x; a partir de 2.0.0 o nome é testcontainers-junit-jupiter/-postgresql. -->
		<dependency>
			<groupId>org.testcontainers</groupId>
			<artifactId>testcontainers-junit-jupiter</artifactId>
			<version>${testcontainers.version}</version>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.testcontainers</groupId>
			<artifactId>testcontainers-postgresql</artifactId>
			<version>${testcontainers.version}</version>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.wiremock</groupId>
			<artifactId>wiremock-standalone</artifactId>
			<version>${wiremock.version}</version>
			<scope>test</scope>
		</dependency>

		<dependency>
			<groupId>io.cucumber</groupId>
			<artifactId>cucumber-java</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>io.cucumber</groupId>
			<artifactId>cucumber-spring</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>io.cucumber</groupId>
			<artifactId>cucumber-junit-platform-engine</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.junit.platform</groupId>
			<artifactId>junit-platform-suite</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<!-- Único módulo com o plugin Boot real aplicado, igual ao Gradle. -->
			<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
				<executions>
					<execution>
						<goals>
							<goal>repackage</goal>
						</goals>
					</execution>
				</executions>
			</plugin>
		</plugins>
	</build>
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/common-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
	</parent>

	<artifactId>common</artifactId>

	<!-- Placeholder: módulo independente, sem dependência própria ainda. Diferente do Gradle
	     (que dispensa build.gradle próprio pra módulo placeholder), Maven exige um pom.xml por
	     módulo mesmo vazio. -->
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/adapters-messaging-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
		<relativePath>../../pom.xml</relativePath>
	</parent>

	<artifactId>adapters-messaging</artifactId>

	<dependencies>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
		</dependency>
	</dependencies>

	<!-- Placeholder: sem integração de mensageria real ainda. -->
</project>
````

### Arquivo: `.claude/skills/bootstrap-hexagonal-project/templates/maven/adapters-queue-pom.xml.template`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
		xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>

	<parent>
		<groupId>{{groupId}}</groupId>
		<artifactId>{{projeto}}</artifactId>
		<version>{{version}}</version>
		<relativePath>../../pom.xml</relativePath>
	</parent>

	<artifactId>adapters-queue</artifactId>

	<dependencies>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
		</dependency>
	</dependencies>

	<!-- Placeholder: sem integração de fila real ainda. -->
</project>
````


---

## Skills adicionais de camada (geração de código feature a feature)

As 12 skills abaixo (uma por tipo de classe) são usadas pelo `feature-orchestrator` pra
decompor um pedido de feature em domínio → portas → service → adapters → web → exceção →
testes, sempre nessa direção (nunca ao contrário — quebra compilação). Mesmo padrão de
instalação dos 3 arquivos acima: copie cada arquivo abaixo literalmente, no caminho exato
indicado.

### Arquivo: `.claude/skills/domain-aggregate/SKILL.md`

````markdown
---
name: domain-aggregate
description: >
  Use when creating or amending a domain aggregate/entity class in a hexagonal Spring Boot
  project's application module (core/domain). Enforces zero-framework domain, private
  validating constructor, builder-on-constructor, business methods instead of setters.
---

# Domain aggregate

Pré-requisito: rode `detect-project-structure` antes, pra confirmar `<base>` e a pasta certa
de domínio.

Escreve em: `application/src/main/java/<base>/core/domain/<modulo>/<Entidade>.java`

Template: `templates/Entidade.java.template`.

## Regras obrigatórias
- Zero import de `jakarta.persistence`, `org.springframework.*` (exceto `lombok.*`, que é só
  annotation-processor, sem rastro em runtime), `org.mapstruct.*`.
- `@Data`, `@Setter`, `@NoArgsConstructor` sem justificativa, `@AllArgsConstructor` indiscriminado
  — proibidos.
- `@Getter` liberado. `@Builder` só sobre o construtor privado que valida — nunca a nível de
  classe (o builder não pode produzir estado inválido).
- Validação NOT-NULL é **opt-in por campo, nunca default**: só valida o campo que foi
  **explicitamente** pedido como obrigatório (pelo usuário, ou já documentado como invariante de
  negócio da agregação) — campo sem essa indicação explícita **não** ganha validação nenhuma,
  nem `Utils.required`, nem `if` inline, nada. Nunca presuma "campo final/não-opcional no
  construtor = obrigatório"; falta de indicação explícita é sinal de "sem validação", não de
  "obviamente obrigatório".
- Quando um campo É explicitamente obrigatório: `Utils.required(valor, campo)` — uma chamada por
  campo, nunca `if (campo == null) { throw ... }` inline repetido (padrão antigo,
  descontinuado). `Utils.required` lança `IllegalArgumentException` com a mesma mensagem de
  sempre (`"<Campo> é obrigatório"`).
- Fábrica estática nomeada por verbo de negócio (ex.: `cadastrar`, não `create`/`of` genérico),
  chamando o builder com os defaults de criação.
- Mudança de estado sempre por método nomeado de negócio (ex.: `inativar()`), nunca setter.
- Nunca adicionar setter público, ctor sem validação, ou método que só existe pra ajudar um
  mapper (`fromEntity`, `restaurar`) — se o mapper precisar de um jeito de construir que o
  domínio não oferece, o ajuste fica no mapper (`default`/`@ObjectFactory`), não no domínio.

## Classe utilitária `Utils` (`<base>.utils.Utils`)

Template: `templates/Utils.java.template`. Mora em
`application/src/main/java/<base>/utils/Utils.java` — pacote que o `bootstrap-hexagonal-project`
já materializa vazio (só `package-info.java`) em todo projeto.

- `final`, construtor privado, método(s) `static` — zero import de framework, mesma regra de
  domínio puro das entidades.
- `required(String valor, String campo)` e a sobrecarga `required(Object valor, String campo)`
  (pra campo não-`String`, ex.: `UUID`, enum, `BigDecimal`) — ambas lançam
  `IllegalArgumentException(campo + " é obrigatório")` se `valor == null`.
- **Crie o arquivo só se ainda não existir** — é compartilhada por todo agregado do módulo
  `application`; nunca duplique `Utils` por agregado nem crie uma variante local dentro de
  `<Entidade>.java`. Primeira invocação de `domain-aggregate` no projeto que precisar validar
  NOT-NULL é quem a cria; as seguintes só reusam.

## Amend (classe já existe)
Se `<Entidade>.java` já existir, **não regenere o arquivo inteiro**. Adicione só o campo ou
método de negócio pedido, preservando o resto: construtor existente ganha o novo parâmetro, com
`Utils.required` só se esse campo novo foi explicitamente pedido como obrigatório (mesma regra
de opt-in — nunca adicionar validação por padrão); método de negócio novo não mexe nos
existentes.

## Gotchas
- Agente usa `@Data` ou `@Setter` "pra facilitar o teste" — nunca; teste usa `Support`/Instancio
  (`unit-test-support`), não precisa de setter.
- Agente coloca `@Builder` na classe inteira em vez de no construtor — permite estado inválido
  (builder pula a validação do construtor anotado errado).
- Agente cria método `fromEntity`/`restaurar` só pra o mapper chamar — essa ponte é
  responsabilidade do mapper (`persistence-entity-adapter`), nunca do domínio.
- Agente importa `jakarta.validation` (`@NotNull` etc.) no domínio achando que é "só anotação" —
  validação de domínio é sempre código Java no construtor, nunca anotação de framework.
- Agente gera `if ({{campoFinal}} == null) { throw new IllegalArgumentException(...); }` inline
  repetido por campo — padrão antigo, não gerar mais; quando o campo for explicitamente
  obrigatório, usar `Utils.required(valor, campo)`.
- Agente valida todo campo do construtor com `Utils.required` "por padrão/segurança", sem ter
  sido pedido explicitamente — errado; validação é opt-in por campo, nunca o default. Campo sem
  pedido explícito de obrigatoriedade fica sem validação nenhuma.
- Agente assume que todo campo marcado `final` no construtor é "obviamente obrigatório" e valida
  mesmo sem indicação explícita — `final` é só imutabilidade, não é sinal de invariante
  NOT-NULL.
- Agente cria uma classe `Utils` nova (ou duplicada) por agregado, ou reimplementa `required`
  dentro da própria `<Entidade>.java` — `Utils` é única, compartilhada por todo `application`;
  crie só se `<base>.utils.Utils` ainda não existir no projeto.
````

### Arquivo: `.claude/skills/domain-aggregate/templates/Entidade.java.template`

````java
package {{base}}.core.domain.{{modulo}};

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

// import {{base}}.utils.Utils; — só se {{campoFinal}} (ou outro campo) for explicitamente obrigatório; remover se nenhum for

@Getter
public class {{Entidade}} {

	private final UUID id;
	private final {{CampoTipo}} {{campoFinal}};
	private {{CampoMutavelTipo}} {{campoMutavel}};

	@Builder
	private {{Entidade}}(final UUID id, final {{CampoTipo}} {{campoFinal}}, final {{CampoMutavelTipo}} {{campoMutavel}}) {
		// Utils.required({{campoFinal}}, "{{Campo}}"); — só se este campo for explicitamente obrigatório; senão, remover a linha (sem validação nenhuma pra ele)
		this.id = id;
		this.{{campoFinal}} = {{campoFinal}};
		this.{{campoMutavel}} = {{campoMutavel}} != null ? {{campoMutavel}} : {{DefaultEnum}}.{{DEFAULT_VALUE}};
	}

	public static {{Entidade}} {{verboDeNegocio}}(final {{CampoTipo}} {{campoFinal}}) {
		return {{Entidade}}.builder()
				.{{campoFinal}}({{campoFinal}})
				.{{campoMutavel}}({{DefaultEnum}}.{{DEFAULT_VALUE}})
				.build();
	}

	public void {{acaoDeNegocio}}() {
		this.{{campoMutavel}} = {{NovoEnum}}.{{VALOR}};
	}

}
````

### Arquivo: `.claude/skills/domain-aggregate/templates/Utils.java.template`

````java
package {{base}}.utils;

public final class Utils {

	private Utils() {
	}

	public static void required(final String valor, final String campo) {
		if (valor == null) {
			throw new IllegalArgumentException(campo + " é obrigatório");
		}
	}

	public static void required(final Object valor, final String campo) {
		if (valor == null) {
			throw new IllegalArgumentException(campo + " é obrigatório");
		}
	}

}
````

### Arquivo: `.claude/skills/domain-enum/SKILL.md`

````markdown
---
name: domain-enum
description: >
  Use when creating a domain enum in a hexagonal Spring Boot project's application module
  (core/domain/enums — pacote compartilhado, não por agregado). Enforces the "Enum" suffix, a
  description field for pt-BR display/validation, and a case-insensitive fromDescription
  factory.
---

# Domain enum

Escreve em: `application/src/main/java/<base>/core/domain/enums/<Nome>Enum.java` — pacote
**compartilhado** por todo o módulo `application` (não `core/domain/<modulo>/enums` por
agregado); o prefixo do agregado vai no nome da classe (`SituacaoContatoEnum`), não no caminho.

Template: `templates/NomeEnum.java.template`.

## Regras obrigatórias
- Sufixo `Enum` obrigatório na classe (`SituacaoContatoEnum`, nunca `Situacao`).
- `@RequiredArgsConstructor @Getter`, campo `private final String description` — tradução
  pt-BR, usada só pra validação/exibição, nunca pra conversão de código de banco.
- `fromDescription(String)` estático, case-insensitive, lança `IllegalArgumentException` com
  mensagem pt-BR clara quando não encontra valor correspondente.
- Se o módulo já tem uma classe própria de conversão de código (ex.: `*Codes`), essa lógica fica
  separada — `description` não é o mecanismo de conversão pra persistência.

## Amend
Adicionar um valor novo a um enum existente: só adicionar a constante nova com sua descrição,
não tocar nas demais nem no `fromDescription` (ele já itera `values()`).

## Gotchas
- Agente usa o `description` como chave de persistência (ex.: grava a descrição no banco em vez
  do `name()` do enum via `@Enumerated(EnumType.STRING)`) — `description` é só pra
  validação/exibição pt-BR, nunca o valor persistido.
- Agente faz `fromDescription` sensível a maiúsculas/minúsculas (`equals` em vez de
  `equalsIgnoreCase`) — tem que ser case-insensitive.
- Agente esquece o sufixo `Enum` no nome da classe — convenção obrigatória, distingue de
  qualquer outra classe de domínio à primeira vista.
- Agente cria `core/domain/<modulo>/enums` por agregado (padrão antigo) — pacote é único e
  compartilhado, `core/domain/enums`, pra todo o módulo.
- Agente nomeia o pacote `core/domain/enum` (singular) — `enum` é palavra reservada do Java,
  não compila como nome de pacote; sempre `enums` (plural).
````

### Arquivo: `.claude/skills/domain-enum/templates/NomeEnum.java.template`

````java
package {{base}}.core.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum {{Nome}}Enum {

	{{VALOR_A}}("{{Descricao A}}"),
	{{VALOR_B}}("{{Descricao B}}");

	private final String description;

	public static {{Nome}}Enum fromDescription(final String description) {
		for (final {{Nome}}Enum value : values()) {
			if (value.description.equalsIgnoreCase(description)) {
				return value;
			}
		}
		throw new IllegalArgumentException("{{NomeDeNegocio}} desconhecido: " + description);
	}

}
````

### Arquivo: `.claude/skills/domain-exception/SKILL.md`

````markdown
---
name: domain-exception
description: >
  Use when creating a new domain failure case (exception) in a hexagonal Spring Boot project's
  application module (core/domain/exception). One plain RuntimeException subclass per distinct
  business failure, message-only constructor.
---

# Domain exception

Escreve em: `application/src/main/java/<base>/core/domain/exception/<Motivo>Exception.java`

Template: `templates/MotivoException.java.template`.

## Regras obrigatórias
- Estende `RuntimeException`, um único construtor recebendo a mensagem (`final String
  mensagem`), sem campo extra.
- Um arquivo por falha de negócio distinta (`ContatoNotFoundException`,
  `InvalidZipCodeException`) — nunca uma exceção genérica reaproveitada pra vários motivos.
- Mensagem passada no `throw`, em pt-BR, não fixada dentro da classe — a classe só carrega o
  tipo do erro, quem lança decide o texto exato.
- Toda exceção nova precisa de um `@ExceptionHandler` correspondente em
  `ApiExceptionHandler` (skill `exception-handling-rfc9457`) — sem isso ela vira 500 genérico.

## Gotchas
- Agente estende `Exception` checked em vez de `RuntimeException` — força `throws` em toda a
  cadeia de chamada, contra a convenção do projeto (domínio nunca lança checked exception).
- Agente adiciona campo extra (código HTTP, timestamp) na exceção de domínio — isso é
  responsabilidade do `ApiExceptionHandler`, a exceção só carrega a mensagem.
- Agente reaproveita uma exceção existente pra um motivo de falha diferente do original — cria
  uma classe nova; cada motivo de negócio tem a sua.
````

### Arquivo: `.claude/skills/domain-exception/templates/MotivoException.java.template`

````java
package {{base}}.core.domain.exception;

public class {{Motivo}}Exception extends RuntimeException {

	public {{Motivo}}Exception(final String mensagem) {
		super(mensagem);
	}

}
````

### Arquivo: `.claude/skills/port-in-usecase/SKILL.md`

````markdown
---
name: port-in-usecase
description: >
  Use when creating a use-case interface (driving port) in a hexagonal Spring Boot project's
  application module. One interface per business verb, never CRUD-generic, paired with a
  command record when the input has more than one field.
---

# Port in (use case)

Escreve em: `application/src/main/java/<base>/core/ports/in/<Verbo><Entidade>UseCase.java`
(+ `<Verbo><Entidade>Comando.java` no mesmo pacote, se precisar de mais de um campo de entrada).

Templates: `templates/VerboEntidadeUseCase.java.template`, `templates/VerboEntidadeComando.java.template`.

## Regras obrigatórias
- Uma interface por caso de uso (método abstrato único), nomeada pelo verbo de negócio
  (`CadastrarContatoUseCase`, `CancelarPedidoUseCase`) — nunca `CrudUseCase` genérico.
- `core/ports/in` = o que a aplicação **oferece** pro mundo externo (controller, outro adapter
  "driving"). Nunca confundir com `core/ports/out`.
- Parâmetro de entrada: se for mais de um campo, criar um `record` "Comando" no mesmo pacote,
  nunca passar a entidade de domínio inteira como parâmetro de entrada de use case.
- Retorno: o tipo de domínio (`<Entidade>`), nunca DTO — quem converte pra DTO é o
  `web-controller-dto-mapper`, na camada de adapter.

## Amend
Adicionar um **novo verbo** a uma agregação existente é sempre uma interface nova (um arquivo
novo), nunca um método a mais numa interface de use case já existente — cada interface continua
de método único.

## Gotchas
- Agente cria uma única interface `<Entidade>UseCase` com vários métodos (`criar`, `buscar`,
  `listar`) — errado; cada verbo é sua própria interface de método único, implementadas todas
  juntas pela mesma classe de `application-service`.
- Agente passa a entidade de domínio como parâmetro do método de criação — o parâmetro de
  entrada de criação é sempre um "Comando", nunca o próprio domínio (que ainda não existe nesse
  ponto).
- Agente mistura port-in com port-out na mesma interface ou no mesmo pacote — pastas sempre
  separadas (`core/ports/in` vs `core/ports/out`).
- Agente usa o caminho antigo `ports/in` (sem `core/`) — pacote correto é `core/ports/in`, igual
  ao resto do módulo `application` (tudo sob `core/`).
````

### Arquivo: `.claude/skills/port-in-usecase/templates/VerboEntidadeComando.java.template`

````java
package {{base}}.core.ports.in;

public record {{Verbo}}{{Entidade}}Comando({{Campo1Tipo}} {{campo1}}, {{Campo2Tipo}} {{campo2}}) {
}
````

### Arquivo: `.claude/skills/port-in-usecase/templates/VerboEntidadeUseCase.java.template`

````java
package {{base}}.core.ports.in;

import {{base}}.core.domain.{{modulo}}.{{Entidade}};

public interface {{Verbo}}{{Entidade}}UseCase {

	{{RetornoTipo}} {{metodo}}({{ParametroTipo}} {{parametro}});

}
````

### Arquivo: `.claude/skills/port-out/SKILL.md`

````markdown
---
name: port-out
description: >
  Use when creating an outbound port interface (driven port) in a hexagonal Spring Boot
  project's application module — persistence or external-data access. "Port out" is not a
  synonym for database; an HTTP call to an external service is also a port out.
---

# Port out

Escreve em: `application/src/main/java/<base>/core/ports/out/`.

Duas formas, templates:
- `templates/EntidadePersistencePort.java.template` — persistência (salvar/buscar/listar).
- `templates/BuscarConceitoPort.java.template` — dado externo (HTTP, outro serviço) — nome
  sempre pelo verbo + conceito buscado, nunca "Repository" (reservado pra persistência JPA real,
  que fica dentro do adapter, não na porta).

## Regras obrigatórias
- `core/ports/out` = o que a aplicação **precisa** do mundo externo. Nunca confundir com `core/ports/in`.
- Porta de persistência: métodos de negócio (`salvar`, `buscarPorId`, `listarTodos`), nunca
  vazando tipo JPA (`JpaRepository`, `Specification`, etc.) na assinatura.
- Porta de dado externo (ex.: ViaCEP, serviço de terceiro): um método por consulta, retornando
  tipo de domínio, nunca o DTO bruto da resposta externa (quem converte é o adapter que a
  implementa, via `WebMapper`).
- Service (`application-service`) só injeta a interface da porta, nunca o adapter concreto nem
  `JpaRepository` direto.

## Gotchas
- Agente nomeia porta de dado externo como algo "Repository" — confunde com persistência; usar
  `Buscar<Conceito>Port`.
- Agente deixa a porta retornar o DTO da resposta HTTP externa em vez do tipo de domínio — a
  conversão é responsabilidade de quem implementa a porta (o adapter), a porta em si só conhece
  domínio.
- Agente injeta `JpaRepository` direto na classe de `application-service` "pra simplificar" — a
  porta existe exatamente pra impedir isso; é sempre a interface, nunca a implementação JPA.
- Agente usa o caminho antigo `ports/out` (sem `core/`) — pacote correto é `core/ports/out`.
````

### Arquivo: `.claude/skills/port-out/templates/BuscarConceitoPort.java.template`

````java
package {{base}}.core.ports.out;

import {{base}}.core.domain.{{modulo}}.{{Conceito}};

public interface Buscar{{Conceito}}Port {

	{{Conceito}} buscarPor{{Chave}}({{ChaveTipo}} {{chave}});

}
````

### Arquivo: `.claude/skills/port-out/templates/EntidadePersistencePort.java.template`

````java
package {{base}}.core.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import {{base}}.core.domain.{{modulo}}.{{Entidade}};

public interface {{Entidade}}PersistencePort {

	{{Entidade}} salvar({{Entidade}} {{entidade}});

	Optional<{{Entidade}}> buscarPorId(UUID id);

	List<{{Entidade}}> listarTodos();

}
````

### Arquivo: `.claude/skills/application-service/SKILL.md`

````markdown
---
name: application-service
description: >
  Use when creating or amending the @Service class that implements one or more use-case
  interfaces in a hexagonal Spring Boot project. Only injects ports, never JPA/Feign/DTO
  directly. Decides where @Transactional belongs based on whether an outbound call happens
  before persisting.
---

# Application service

Escreve em: `application/src/main/java/<base>/core/service/<modulo>/<Entidade>Service.java`.

Template: `templates/EntidadeService.java.template`.

## Regras obrigatórias
- `@Service @RequiredArgsConstructor`, implementa uma ou mais interfaces de `core/ports/in` (uma
  classe por agregação, implementando todos os verbos daquela agregação).
- Só injeta portas (`core/ports/in` que ela implementa não se injeta a si mesma; `core/ports/out` que
  precisa), nunca `JpaRepository`, `FeignClient`, DTO web, ou o adapter concreto.
- **Decisão de `@Transactional` — regra viva, não abstrata**: se o método faz uma chamada de
  saída (HTTP externo via `core/ports/out`) **antes** de persistir, `@Transactional` **não** vai
  aqui — vai no método do adapter de persistência (`persistence-entity-adapter`), pra não
  manter a transação de banco aberta durante uma chamada de rede. Exemplo real já vivido no
  projeto de referência: `ContatoService.cadastrar` chama `BuscarEnderecoPort` (ViaCEP) antes de
  `contatoPersistencePort.salvar` — por isso `@Transactional` fica em
  `ContatoPersistenceAdapter.salvar`, não em `ContatoService`. Se o método do service só chama
  portas de persistência (sem I/O externo antes), `@Transactional` pode ficar aqui.
- Erro "não encontrado": lançar exceção de domínio (`<Entidade>NotFoundException`) a partir
  de `port.buscarPorId(id).orElseThrow(...)`, nunca retornar `null`/`Optional` pro controller.

## Amend
Adicionar um verbo novo a uma agregação existente: implementar a nova interface de use case
nesta mesma classe (`implements ..., NovoVerboUseCase`), adicionar só o método novo — não tocar
nos métodos existentes.

## Gotchas
- Agente injeta `JpaRepository`/`FeignClient` direto no service pra "economizar uma camada" — é
  exatamente isso que a porta existe pra impedir.
- Agente coloca `@Transactional` no service por padrão, sem checar se há chamada de I/O externo
  antes do `salvar` — copiar esse hábito genérico quebra a regra real do projeto; sempre checar
  a ordem das chamadas primeiro.
- Agente retorna `Optional<Entidade>`/`null` do método de busca em vez de lançar a exceção de
  "não encontrado" — o controller não deve lidar com ausência, isso é trabalho do
  `ApiExceptionHandler` a partir da exceção lançada aqui.
- Agente usa caminho antigo (`service/<modulo>` sem `core/`, `ports/in`/`ports/out` sem `core/`,
  `core/exception` em vez de `core/domain/exception`) — tudo isso mudou de lugar, ver seção
  "Escreve em" e os imports do template.
````

### Arquivo: `.claude/skills/application-service/templates/EntidadeService.java.template`

````java
package {{base}}.core.service.{{modulo}};

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import {{base}}.core.domain.{{modulo}}.{{Entidade}};
import {{base}}.core.domain.exception.{{Entidade}}NotFoundException;
import {{base}}.core.ports.in.{{Verbo1}}{{Entidade}}UseCase;
import {{base}}.core.ports.in.{{Verbo1}}{{Entidade}}Comando;
import {{base}}.core.ports.in.{{Verbo2}}{{Entidade}}UseCase;
import {{base}}.core.ports.in.{{Verbo3}}{{Entidade}}UseCase;
import {{base}}.core.ports.out.{{Entidade}}PersistencePort;
import {{base}}.core.ports.out.Buscar{{Conceito}}Port;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class {{Entidade}}Service implements {{Verbo1}}{{Entidade}}UseCase, {{Verbo2}}{{Entidade}}UseCase, {{Verbo3}}{{Entidade}}UseCase {

	private final {{Entidade}}PersistencePort {{entidade}}PersistencePort;
	private final Buscar{{Conceito}}Port buscar{{Conceito}}Port;

	@Override
	public {{Entidade}} {{verbo1}}(final {{Verbo1}}{{Entidade}}Comando comando) {
		final {{Conceito}} enriquecido = buscar{{Conceito}}Port.buscarPor{{Chave}}(comando.{{chave}}());
		final {{Entidade}} {{entidade}} = {{Entidade}}.{{fabrica}}(comando.{{campo1}}(), enriquecido);
		return {{entidade}}PersistencePort.salvar({{entidade}});
	}

	@Override
	public {{Entidade}} {{verbo2}}(final UUID id) {
		return {{entidade}}PersistencePort.buscarPorId(id)
				.orElseThrow(() -> new {{Entidade}}NotFoundException("{{Entidade}} não encontrado: " + id));
	}

	@Override
	public List<{{Entidade}}> {{verbo3}}() {
		return {{entidade}}PersistencePort.listarTodos();
	}

}
````

### Arquivo: `.claude/skills/persistence-entity-adapter/SKILL.md`

````markdown
---
name: persistence-entity-adapter
description: >
  Use when creating or amending the JPA persistence side of an aggregate in a hexagonal Spring
  Boot project: entity, MapStruct mapper, Spring Data repository, adapter implementing the
  out-port, and the one-per-module JPA config. All five are authored together.
---

# Persistence entity + mapper + adapter

Escreve em `adapters/persistence/src/main/java/<base>/`:
- `entity/<modulo>/<Entidade>Entity.java` (+ `<ValueObject>Embeddable.java` se houver VO)
- `mapper/<modulo>/<Entidade>Mapper.java`
- `adapter/<Entidade>PersistenceAdapter.java`
- `repository/<Entidade>Repository.java`
- `config/PersistenceConfig.java` — **uma vez por módulo, não por agregação**: cheque se já
  existe antes de criar outra.

Templates: `templates/EntidadeEntity.java.template`, `templates/ValueObjectEmbeddable.java.template`,
`templates/EntidadeMapper.java.template`, `templates/EntidadePersistenceAdapter.java.template`,
`templates/EntidadeRepository.java.template`, `templates/PersistenceConfig.java.template`.

## Regras obrigatórias

**Entity**: `@Entity @Table @Getter @Builder @NoArgsConstructor(access = PROTECTED)
@AllArgsConstructor`. `@NoArgsConstructor` protegido é só pra reflexão do Hibernate.
`@AllArgsConstructor` é obrigatório pra o `toEntity` do mapper não esbarrar no ctor protegido.
Nunca `@Setter` — escrita só via mapper + `repository.save`. `@Version` pro lock otimista.

**Mapper**: `@Mapper(componentModel = "spring")`, sem Lombok, sem lógica de negócio. Ignorar
`version` explicitamente no `toEntity` (`@Mapping(target = "version", ignore = true)`) — é
controlado pelo JPA, não existe no domínio, e o módulo compila com
`-Amapstruct.unmappedTargetPolicy=ERROR` (campo sem mapear é erro de compilação, não warning).
Mapper adapta pro domínio, nunca o contrário — se o domínio não oferece jeito de construir,
resolver no mapper (`default`/`@ObjectFactory`), nunca adicionando setter/ctor no domínio.

**Adapter**: `@Component @RequiredArgsConstructor`, implementa a interface de `core/ports/out`
(dentro do módulo `application`) — não `ports/out` sem `core/`, caminho antigo.
`@Transactional` no método de escrita (`salvar`) — ver a regra completa em
`application-service` sobre por que fica aqui e não no service.

**Repository**: `interface <Entidade>Repository extends JpaRepository<<Entidade>Entity, UUID>`
— sem implementação própria.

**Config**: `@Configuration @EnableJpaRepositories(basePackages = "<base>.repository")`,
uma classe só pro módulo inteiro.

## Amend
Nova agregação com entity/mapper/adapter/repository próprios: cria os 4 arquivos normalmente,
mas **reaproveita** o `PersistenceConfig` existente — nunca cria um segundo.

## Gotchas
- Agente esquece `@Mapping(target = "version", ignore = true)` — build quebra com
  `-Amapstruct.unmappedTargetPolicy=ERROR`; sempre lembrar campo técnico (version, auditoria)
  que não existe no domínio.
- Agente usa `@Component` genérico em vez de confirmar se o projeto já tem convenção de
  `@Repository` nos adapters de persistência — checar o que o resto do projeto já usa antes de
  escolher (ambos funcionam como bean, mas manter consistência).
- Agente cria um `PersistenceConfig` novo por agregação — duplica `@EnableJpaRepositories`;
  sempre checar se já existe primeiro.
- Agente deixa o mapper chamar `new Entidade(...)` direto (ctor público) em vez de passar pelo
  builder/fábrica do domínio — domínio só é construído do jeito que ele mesmo expõe.
````

### Arquivo: `.claude/skills/persistence-entity-adapter/templates/EntidadeEntity.java.template`

````java
package {{base}}.entity.{{modulo}};

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "{{tabela}}")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class {{Entidade}}Entity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(nullable = false, updatable = false)
	private UUID id;

	@Version
	private Long version;

	@Column(nullable = false)
	private {{CampoTipo}} {{campo}};

}
````

### Arquivo: `.claude/skills/persistence-entity-adapter/templates/EntidadeMapper.java.template`

````java
package {{base}}.mapper.{{modulo}};

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import {{base}}.entity.{{modulo}}.{{Entidade}}Entity;
import {{base}}.core.domain.{{modulo}}.{{Entidade}};

@Mapper(componentModel = "spring")
public interface {{Entidade}}Mapper {

	{{Entidade}} toDomain({{Entidade}}Entity entity);

	// "version" é controlado pelo JPA (lock otimista) e não existe no domínio; ignorado
	// explicitamente pra satisfazer -Amapstruct.unmappedTargetPolicy=ERROR.
	@Mapping(target = "version", ignore = true)
	{{Entidade}}Entity toEntity({{Entidade}} domain);

}
````

### Arquivo: `.claude/skills/persistence-entity-adapter/templates/EntidadePersistenceAdapter.java.template`

````java
package {{base}}.adapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import {{base}}.entity.{{modulo}}.{{Entidade}}Entity;
import {{base}}.mapper.{{modulo}}.{{Entidade}}Mapper;
import {{base}}.repository.{{Entidade}}Repository;
import {{base}}.core.domain.{{modulo}}.{{Entidade}};
import {{base}}.core.ports.out.{{Entidade}}PersistencePort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class {{Entidade}}PersistenceAdapter implements {{Entidade}}PersistencePort {

	private final {{Entidade}}Repository {{entidade}}Repository;
	private final {{Entidade}}Mapper {{entidade}}Mapper;

	// @Transactional fica aqui, não no service: ver application-service sobre chamada externa
	// antes de persistir.
	@Override
	@Transactional
	public {{Entidade}} salvar(final {{Entidade}} {{entidade}}) {
		final {{Entidade}}Entity entity = {{entidade}}Repository.save({{entidade}}Mapper.toEntity({{entidade}}));
		return {{entidade}}Mapper.toDomain(entity);
	}

	@Override
	public Optional<{{Entidade}}> buscarPorId(final UUID id) {
		return {{entidade}}Repository.findById(id).map({{entidade}}Mapper::toDomain);
	}

	@Override
	public List<{{Entidade}}> listarTodos() {
		return {{entidade}}Repository.findAll().stream().map({{entidade}}Mapper::toDomain).toList();
	}

}
````

### Arquivo: `.claude/skills/persistence-entity-adapter/templates/EntidadeRepository.java.template`

````java
package {{base}}.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import {{base}}.entity.{{modulo}}.{{Entidade}}Entity;

public interface {{Entidade}}Repository extends JpaRepository<{{Entidade}}Entity, UUID> {
}
````

### Arquivo: `.claude/skills/persistence-entity-adapter/templates/PersistenceConfig.java.template`

````java
package {{base}}.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// Uma classe só por módulo — não criar outra por agregação. Checar se já existe antes de gerar.
@Configuration
@EnableJpaRepositories(basePackages = "{{base}}.repository")
public class PersistenceConfig {
}
````

### Arquivo: `.claude/skills/persistence-entity-adapter/templates/ValueObjectEmbeddable.java.template`

````java
package {{base}}.entity.{{modulo}};

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class {{ValueObject}}Embeddable {

	@Column(name = "{{vo}}_{{campo1}}")
	private String {{campo1}};

	@Column(name = "{{vo}}_{{campo2}}")
	private String {{campo2}};

}
````

### Arquivo: `.claude/skills/web-controller-dto-mapper/SKILL.md`

````markdown
---
name: web-controller-dto-mapper
description: >
  Use when creating or amending the REST web side of an aggregate in a hexagonal Spring Boot
  project: request/response DTOs, the WebMapper, and the controller. All three are authored
  together. Never returns domain/entity objects from a controller, always a DTO.
---

# Web DTO + mapper + controller

Escreve em `adapters/web/src/main/java/<base>/`:
- `dto/<modulo>/<Entidade>Request.java`, `<Entidade>Response.java` (+ `<ValueObject>Response.java`
  se houver VO)
- `mapper/<modulo>/<Entidade>WebMapper.java` — sufixo `WebMapper` obrigatório, evita colisão de
  bean com o mapper de persistência (`persistence-entity-adapter`), que não leva sufixo.
- `in/<Entidade>Controller.java`

Templates: `templates/EntidadeRequest.java.template`, `templates/EntidadeResponse.java.template`,
`templates/EntidadeWebMapper.java.template`, `templates/EntidadeController.java.template`.

## Regras obrigatórias
- DTOs são `record`, só com anotação `jakarta.validation` no Request (`@NotBlank`, `@Email`,
  `@Pattern`); Response nunca leva anotação de validação.
- Controller nunca retorna domínio/entity — sempre DTO vindo do `WebMapper`.
- `@Mapper(componentModel = "spring")`; se usar outro mapper (`uses = ...`), adicionar
  `injectionStrategy = InjectionStrategy.CONSTRUCTOR` — permite instanciar o mapper sem contexto
  Spring em teste unitário (`new XxxWebMapperImpl(new YyyWebMapperImpl())`).
- Enum de domínio exposto como `String` na Response via método `default` no mapper
  (`valor.getDescription()`), nunca expondo o enum Java bruto.
- `POST` retorna `ResponseEntity.created(URI.create(...))`, nunca `200 OK` puro, pra criação.
- Controller só injeta use cases (`core/ports/in`) + o `WebMapper`, nunca porta de saída direto.

## Amend
Novo endpoint numa agregação existente (ex.: `PATCH /cancelar`): adicionar só o método no
controller + método correspondente no `WebMapper` se precisar de DTO novo — não regenerar a
classe inteira.

## Gotchas
- Agente esquece o sufixo `WebMapper` e nomeia igual ao mapper de persistência — colide o nome
  de bean Spring entre os dois mappers.
- Agente expõe o enum de domínio bruto na Response (`SituacaoContatoEnum` serializado direto) em
  vez de converter pra `String` descritiva via `default` method no mapper.
- Agente injeta porta de saída (`core/ports/out`) direto no controller "pra ser mais rápido" — o
  controller só fala com use case (`core/ports/in`).
- Agente usa caminho antigo `ports/in`/`ports/out` sem `core/` — ambos migraram pra dentro de
  `core/` no módulo `application`.
- Agente usa `@Mapper(uses = ...)` sem `injectionStrategy = InjectionStrategy.CONSTRUCTOR` —
  quebra o teste unitário do mapper, que precisa instanciar sem Spring.
````

### Arquivo: `.claude/skills/web-controller-dto-mapper/templates/EntidadeController.java.template`

````java
package {{base}}.in;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import {{base}}.dto.{{modulo}}.{{Entidade}}Request;
import {{base}}.dto.{{modulo}}.{{Entidade}}Response;
import {{base}}.mapper.{{modulo}}.{{Entidade}}WebMapper;
import {{base}}.core.domain.{{modulo}}.{{Entidade}};
import {{base}}.core.ports.in.{{Verbo1}}{{Entidade}}UseCase;
import {{base}}.core.ports.in.{{Verbo2}}{{Entidade}}UseCase;
import {{base}}.core.ports.in.{{Verbo3}}{{Entidade}}UseCase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/{{recursos}}")
@RequiredArgsConstructor
public class {{Entidade}}Controller {

	private final {{Verbo1}}{{Entidade}}UseCase {{verbo1}}UseCase;
	private final {{Verbo2}}{{Entidade}}UseCase {{verbo2}}UseCase;
	private final {{Verbo3}}{{Entidade}}UseCase {{verbo3}}UseCase;
	private final {{Entidade}}WebMapper {{entidade}}WebMapper;

	@PostMapping
	public ResponseEntity<{{Entidade}}Response> {{verbo1}}(@Valid @RequestBody final {{Entidade}}Request request) {
		final {{Entidade}} dominio = {{verbo1}}UseCase.{{verbo1}}({{entidade}}WebMapper.toComando(request));
		final {{Entidade}}Response response = {{entidade}}WebMapper.toResponse(dominio);
		return ResponseEntity.created(URI.create("/api/v1/{{recursos}}/" + response.id())).body(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<{{Entidade}}Response> {{verbo2}}(@PathVariable final UUID id) {
		final {{Entidade}} dominio = {{verbo2}}UseCase.{{verbo2}}(id);
		return ResponseEntity.ok({{entidade}}WebMapper.toResponse(dominio));
	}

	@GetMapping
	public ResponseEntity<List<{{Entidade}}Response>> {{verbo3}}() {
		final List<{{Entidade}}Response> response = {{verbo3}}UseCase.{{verbo3}}().stream()
				.map({{entidade}}WebMapper::toResponse)
				.toList();
		return ResponseEntity.ok(response);
	}

}
````

### Arquivo: `.claude/skills/web-controller-dto-mapper/templates/EntidadeRequest.java.template`

````java
package {{base}}.dto.{{modulo}};

import jakarta.validation.constraints.NotBlank;

public record {{Entidade}}Request(
		@NotBlank(message = "{{Campo}} é obrigatório") String {{campo}}) {
}
````

### Arquivo: `.claude/skills/web-controller-dto-mapper/templates/EntidadeResponse.java.template`

````java
package {{base}}.dto.{{modulo}};

import java.util.UUID;

public record {{Entidade}}Response(
		UUID id,
		String {{campo}},
		String {{campoEnumComoString}}) {
}
````

### Arquivo: `.claude/skills/web-controller-dto-mapper/templates/EntidadeWebMapper.java.template`

````java
package {{base}}.mapper.{{modulo}};

import org.mapstruct.Mapper;

import {{base}}.dto.{{modulo}}.{{Entidade}}Request;
import {{base}}.dto.{{modulo}}.{{Entidade}}Response;
import {{base}}.core.domain.{{modulo}}.{{Entidade}};
import {{base}}.core.domain.enums.{{Nome}}Enum;
import {{base}}.core.ports.in.{{Verbo}}{{Entidade}}Comando;

@Mapper(componentModel = "spring")
public interface {{Entidade}}WebMapper {

	{{Verbo}}{{Entidade}}Comando toComando({{Entidade}}Request request);

	{{Entidade}}Response toResponse({{Entidade}} domain);

	// MapStruct detecta automaticamente este método default pra campo Enum -> String.
	default String toDescricao(final {{Nome}}Enum valor) {
		return valor.getDescription();
	}

}
````

### Arquivo: `.claude/skills/feign-out-adapter/SKILL.md`

````markdown
---
name: feign-out-adapter
description: >
  Use when creating a Feign client and the adapter that implements an external-data out-port in
  a hexagonal Spring Boot project's web module. Covers the client interface, its error-decoder
  config, and the adapter that converts the external response into a domain value object.
---

# Feign out adapter

Escreve em `adapters/web/src/main/java/<base>/`:
- `config/feign/<Provedor>FeignClient.java`
- `config/feign/<Provedor>FeignConfig.java`
- `out/<Provedor><Conceito>Adapter.java` — implementa a interface de `port-out` (variante dado
  externo).

Templates: `templates/ProvedorFeignClient.java.template`, `templates/ProvedorFeignConfig.java.template`,
`templates/ProvedorConceitoAdapter.java.template`.

**Antes de escrever**: confirmar com `detect-project-structure` se o projeto já mantém Feign
sob `adapters/web` (como no projeto de referência) ou em pacote/módulo próprio — não assumir o
caminho sem checar o que já existe.

## Regras obrigatórias
- `@FeignClient(name = "...", url = "${<provedor>.url}", configuration = <Provedor>FeignConfig.class)`
  — URL sempre via property (`${...}`), nunca hardcoded, pra WireMock poder substituir em teste.
- `FeignConfig`: `Logger.Level.BASIC` + `ErrorDecoder` próprio traduzindo status HTTP externo em
  exceção de domínio (`<Conceito>NotFoundException`), nunca deixando a exceção genérica do
  Feign vazar pro controller.
- Adapter implementa a porta de saída, nunca expõe o DTO de resposta externa pra fora de si —
  converte pra domínio via `WebMapper` antes de retornar.
- Checar explicitamente `response == null || Boolean.TRUE.equals(response.erro())` (ou campo
  equivalente) antes de converter — resposta de sucesso de APIs externas às vezes nem inclui o
  campo de erro; usar `Boolean` wrapper, nunca `boolean` primitivo (bug real já vivido: resposta
  de sucesso real não tinha o campo `erro`, e `boolean` primitivo assumia `false` silenciosamente
  de um jeito que mascarava o problema de modelagem).
- `@EnableFeignClients` já deve existir na classe `@SpringBootApplication` do módulo
  `configuration` — checar antes de assumir, nunca adicionar uma segunda anotação.

## Gotchas
- Agente modela o campo de erro da resposta externa como `boolean` primitivo — usar `Boolean`
  (wrapper) + `Boolean.TRUE.equals(...)`, porque resposta de sucesso real de API externa às vezes
  omite o campo inteiro.
- Agente deixa a URL do provedor hardcoded no `@FeignClient` — sempre `${<provedor>.url}`, senão
  WireMock não consegue substituir em teste de integração.
- Agente deixa a exceção padrão do Feign (`FeignException`) vazar até o controller — sempre
  traduzir via `ErrorDecoder` pra exceção de domínio.
- Agente cria uma segunda `@EnableFeignClients` por módulo — só uma, na classe
  `@SpringBootApplication`.
- Agente importa a exceção de domínio de `<base>.core.exception` (caminho antigo) — hoje é
  `<base>.core.domain.exception`, e a porta de saída é `<base>.core.ports.out` (não
  `<base>.ports.out`).
````

### Arquivo: `.claude/skills/feign-out-adapter/templates/ProvedorConceitoAdapter.java.template`

````java
package {{base}}.out;

import org.springframework.stereotype.Component;

import {{base}}.config.feign.{{Provedor}}FeignClient;
import {{base}}.dto.{{modulo}}.{{Provedor}}Response;
import {{base}}.mapper.{{modulo}}.{{ValueObject}}WebMapper;
import {{base}}.core.domain.{{modulo}}.{{Conceito}};
import {{base}}.core.domain.exception.{{Conceito}}NotFoundException;
import {{base}}.core.ports.out.Buscar{{Conceito}}Port;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class {{Provedor}}{{Conceito}}Adapter implements Buscar{{Conceito}}Port {

	private final {{Provedor}}FeignClient {{provedor}}FeignClient;
	private final {{ValueObject}}WebMapper {{valueObject}}WebMapper;

	@Override
	public {{Conceito}} buscarPor{{Chave}}(final String {{chave}}) {
		final {{Provedor}}Response response = {{provedor}}FeignClient.buscarPor{{Chave}}({{chave}});
		if (response == null || Boolean.TRUE.equals(response.erro())) {
			throw new {{Conceito}}NotFoundException("Nenhum(a) {{conceito}} encontrado(a) para: " + {{chave}});
		}
		return {{valueObject}}WebMapper.toDomain(response);
	}

}
````

### Arquivo: `.claude/skills/feign-out-adapter/templates/ProvedorFeignClient.java.template`

````java
package {{base}}.config.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import {{base}}.dto.{{modulo}}.{{Provedor}}Response;

@FeignClient(name = "{{provedor}}", url = "${{{provedor}}.url}", configuration = {{Provedor}}FeignConfig.class)
public interface {{Provedor}}FeignClient {

	@GetMapping("/{{{chave}}}/{{path}}")
	{{Provedor}}Response buscarPor{{Chave}}(@PathVariable("{{chave}}") String {{chave}});

}
````

### Arquivo: `.claude/skills/feign-out-adapter/templates/ProvedorFeignConfig.java.template`

````java
package {{base}}.config.feign;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.Logger;
import feign.codec.ErrorDecoder;

import {{base}}.core.domain.exception.{{Conceito}}NotFoundException;

@Configuration
public class {{Provedor}}FeignConfig {

	@Bean
	Logger.Level feignLoggerLevel() {
		return Logger.Level.BASIC;
	}

	@Bean
	ErrorDecoder {{provedor}}ErrorDecoder() {
		return (methodKey, response) -> {
			if (response.status() == 404) {
				return new {{Conceito}}NotFoundException("{{mensagem404}}");
			}
			return new {{Conceito}}NotFoundException("Falha ao consultar {{provedor}} (status " + response.status() + ")");
		};
	}

}
````

### Arquivo: `.claude/skills/exception-handling-rfc9457/SKILL.md`

````markdown
---
name: exception-handling-rfc9457
description: >
  Use when creating or amending the single ApiExceptionHandler of a hexagonal Spring Boot
  project's web module, mapping domain exceptions to RFC 9457 ProblemDetail responses. One
  class per whole module, never one per aggregate.
---

# Exception handling (RFC 9457 / ProblemDetail)

Escreve em / amenda: `adapters/web/src/main/java/<base>/exception/ApiExceptionHandler.java`
— **classe única por projeto**: se já existir, adicionar só o método `@ExceptionHandler` novo,
nunca regenerar a classe inteira (perde os handlers já existentes de outras agregações).

Templates: `templates/ApiExceptionHandler.java.template` (classe completa, só na primeira
criação) + `templates/ExceptionHandlerMethod.java.template` (snippet pra adicionar na classe
existente).

## Regras obrigatórias
- `@Slf4j @RestControllerAdvice`, estende `ResponseEntityExceptionHandler` (pra sobrescrever o
  tratamento de `@Valid`/bind errors junto).
- Retorno sempre `ProblemDetail.forStatusAndDetail(status, mensagem)` — nunca `ResponseEntity`
  cru com corpo customizado.
- Mapeamento de status por categoria de falha: "não encontrado" → `404 NOT_FOUND`; falha de
  validação de negócio/invariante (ex.: CEP inválido) → `422 UNPROCESSABLE_ENTITY`; erro de bind
  de `@Valid` → `400 BAD_REQUEST` com lista de campos.
- Exceções com o mesmo status podem ser agrupadas num único método
  `@ExceptionHandler({A.class, B.class})`.
- **Handler genérico (`Exception.class`) sempre loga com `log.error` antes de responder 500** —
  bug real já vivido no projeto de referência: handler engolia exceção inesperada sem logar
  nada, dificultando debug em produção. Nunca remover esse log.

## Amend
Nova exceção de domínio precisa de um `@ExceptionHandler` novo (ou entrar no grupo de um método
já existente, se o status for o mesmo) — nunca reescrever a classe toda.

## Gotchas
- Agente remove ou esquece o `log.error` no handler genérico "pra deixar o código mais limpo" —
  exatamente o bug real já corrigido uma vez neste projeto; nunca repetir.
- Agente cria um `@RestControllerAdvice` por módulo/aggregate — só pode existir um por projeto
  inteiro, todos os `@ExceptionHandler` juntos nessa única classe.
- Agente retorna corpo customizado (`Map<String,Object>`, DTO próprio de erro) em vez de
  `ProblemDetail` — RFC 9457 é o contrato do projeto, sempre `ProblemDetail`.
- Agente mapeia toda exceção pra 500 "porque é mais simples" — cada categoria de falha de
  negócio tem seu status HTTP correto, nunca generalizar.
- Agente importa a exceção de domínio de `<base>.core.exception` (caminho antigo) — hoje é
  `<base>.core.domain.exception`, dentro do módulo `application`.
````

### Arquivo: `.claude/skills/exception-handling-rfc9457/templates/ApiExceptionHandler.java.template`

````java
package {{base}}.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import {{base}}.core.domain.exception.{{Entidade}}NotFoundException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler({{Entidade}}NotFoundException.class)
	public ProblemDetail handle{{Entidade}}NotFound(final {{Entidade}}NotFoundException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleGeneric(final Exception ex) {
		log.error("Erro inesperado ao processar a requisição", ex);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erro inesperado ao processar a requisição");
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(final MethodArgumentNotValidException ex,
			final HttpHeaders headers, final HttpStatusCode status, final WebRequest request) {
		final ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Erro de validação");
		problemDetail.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.toList());
		return ResponseEntity.badRequest().body(problemDetail);
	}

}
````

### Arquivo: `.claude/skills/exception-handling-rfc9457/templates/ExceptionHandlerMethod.java.template`

````java
	@ExceptionHandler({{Motivo}}Exception.class)
	public ProblemDetail handle{{Motivo}}(final {{Motivo}}Exception ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.{{STATUS}}, ex.getMessage());
	}
````

### Arquivo: `.claude/skills/unit-test-support/SKILL.md`

````markdown
---
name: unit-test-support
description: >
  Use when writing a unit test for any class created by another skill in this package (domain,
  service, controller, mapper), together with its Instancio-based Support class. Enforces
  Given/When/Then naming, strict body order, and private-constructor Support factories.
---

# Unit test + Support class

Escreve em (sempre `src/test`, mesmo módulo da classe testada — nunca `src/testFixtures`, esse
source set não existe mais neste projeto):
- `src/test/java/<base>/<pacote-da-classe-testada>/<ClasseTestada>Test.java`
- `src/test/java/<base>/<pacote-da-classe-testada>/<Nome>Support.java` — **mesmo pacote** da
  classe testada (domínio, dto, entity, etc.), não um pacote `support` dedicado. Ex.: Support de
  `Contato` (produção em `<base>.core.domain.contato`) fica em
  `src/test/java/<base>/core/domain/contato/ContatoSupport.java`, pacote
  `<base>.core.domain.contato` — igual ao de produção, só debaixo de `src/test`.

Templates: `templates/ClasseTestadaTest.java.template`, `templates/NomeSupport.java.template`.

Sem `testFixtures`, um Support não é visível fora do próprio módulo — se outro módulo
(ex.: `configuration` num teste de integração) precisar de dado equivalente, ele cria sua própria
cópia local do Support, nunca importa de outro módulo.

## Regras obrigatórias — teste
- Nome do método de teste = texto do `@DisplayName` em camelCase: `"Given X When Y Then Z"` →
  `givenXWhenYThenZ()`.
- Corpo sempre na ordem: Dados → `setupGiven...` (se houver algo a mockar) → Ação →
  `verifyGiven...` (sempre existe, mesmo sem setup), com linha em branco entre cada bloco.
- Cenário de exceção: ação via `catchThrowable(() -> ...)`, passa o `Throwable` pro
  `verifyGiven...`.
- Uma cenário por método de teste. `final var` em variável local. Injeção só por construtor —
  nunca `@Autowired` em campo, nunca `new` direto pra um colaborador mockado (só pro SUT).
- Não criar `setupGiven...` vazio quando não há nada a mockar — omitir o método inteiro, mas
  manter sempre o `verifyGiven...`.

## Regras obrigatórias — Support
- Construtor privado; método estático `default<Nome>()` retorna `InstancioApi<T>` — **não** uma
  instância já construída — pra quem chama poder encadear `.set(...)` antes de `.create()`.
- Fixar só os campos relevantes pro cenário; o resto o Instancio randomiza.
- Pra campo que precisa ser `null`: `.set(field(...), null)`, nunca `.ignore(...)` (modo
  estrito, mantém a possibilidade de reconfigurar depois).
- Objeto composto: montar chamando outro `Support.default...().create()`, não duplicando os
  campos manualmente.

## Gotchas
- Agente nomeia o método de teste diferente do `@DisplayName` — tem que ser o mesmo texto, só
  em camelCase.
- Agente cria `setupGiven...` vazio "pra manter o padrão" — omitir o método inteiro quando não
  há nada a configurar, mas nunca omitir o `verifyGiven...`.
- Agente usa `.ignore(field(...))` no Support em vez de `.set(field(...), null)` — quebra o modo
  estrito do Instancio e esconde quando um campo deveria ser obrigatório.
- Agente retorna instância já criada (`.create()`) do método `default<Nome>()` em vez de
  `InstancioApi<T>` — impede quem chama de sobrescrever campo antes de criar.
- Agente coloca a prova de que o mapper está registrado como bean Spring só no teste unitário —
  isso só é provado em teste de integração (roundtrip flush/clear), nunca no unit test.
- Agente cria o Support em `src/testFixtures` ou num pacote `support.<camada>.<modulo>` dedicado
  — errado; sempre `src/test`, pacote igual ao da classe testada, sem `testFixtures`.
````

### Arquivo: `.claude/skills/unit-test-support/templates/ClasseTestadaTest.java.template`

````java
package {{base}}.{{pacoteDaClasseTestada}};

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class {{ClasseTestada}}Test {

	@Mock
	private {{Colaborador}} {{colaborador}};

	private {{ClasseTestada}} {{sut}};

	@BeforeEach
	void setUp() {
		{{sut}} = new {{ClasseTestada}}({{colaborador}});
	}

	@DisplayName("Given {{contexto}} When {{acao}} Then {{resultado}}")
	@Test
	void given{{Contexto}}When{{Acao}}Then{{Resultado}}() {
		final var input = {{Nome}}Support.default{{Nome}}().create();
		final var expected = {{Nome}}Support.default{{Nome}}().create();
		setupGiven{{Contexto}}When{{Acao}}Then{{Resultado}}(expected);

		final var actual = {{sut}}.{{metodo}}(input);

		verifyGiven{{Contexto}}When{{Acao}}Then{{Resultado}}(actual, expected);
	}

	private void setupGiven{{Contexto}}When{{Acao}}Then{{Resultado}}(final {{Tipo}} expected) {
		given({{colaborador}}.{{metodo}}(any())).willReturn(expected);
	}

	private void verifyGiven{{Contexto}}When{{Acao}}Then{{Resultado}}(final {{Tipo}} actual, final {{Tipo}} expected) {
		assertThat(actual).isEqualTo(expected);
	}

}
````

### Arquivo: `.claude/skills/unit-test-support/templates/NomeSupport.java.template`

````java
package {{base}}.{{pacoteDoTipo}};

import static org.instancio.Select.field;

import org.instancio.Instancio;
import org.instancio.InstancioApi;

public final class {{Nome}}Support {

	private {{Nome}}Support() {
	}

	public static InstancioApi<{{Nome}}> default{{Nome}}() {
		return Instancio.of({{Nome}}.class)
				.set(field({{Nome}}::{{getterOuAccessor}}), {{valorDeterministico}});
	}

}
````

### Arquivo: `.claude/skills/integration-test-testcontainers-wiremock/SKILL.md`

````markdown
---
name: integration-test-testcontainers-wiremock
description: >
  Use when writing a Cucumber/Gherkin integration test (BDD, Testcontainers + WireMock) for a
  hexagonal Spring Boot project. Writes exclusively inside the configuration module — the only
  module allowed to hold the single project-wide Cucumber runner, Spring config and hooks.
---

# Integration test (Cucumber + Testcontainers + WireMock)

Escreve **exclusivamente** em `configuration/src/test/java/<base>/it/` e
`configuration/src/test/resources/features/` — nunca em `adapters/persistence` ou
`adapters/web`, mesmo quando o cenário só exercita um adapter isolado (ex.: persistência sem
web, ou chamada externa sem banco). Se pedirem pra colocar IT em outro módulo, recusar e
explicar por quê.

Arquivos criados **uma vez por projeto, idempotente** (checar se já existem antes de criar):
- `it/CucumberIT.java` (`@Suite @IncludeEngines("cucumber")`)
- `it/CucumberSpringConfiguration.java` (`@CucumberContextConfiguration @SpringBootTest
  @AutoConfigureMockMvc`, Testcontainers Postgres + WireMock singleton estático)
- `it/WireMockHooks.java` (`@Before` reseta WireMock, `@AfterAll` para o servidor)

Arquivos criados **por feature/contexto de negócio**:
- `it/<contexto>/<Contexto>Steps.java`
- `src/test/resources/features/<contexto>.feature`

Templates: `templates/CucumberIT.java.template`, `templates/CucumberSpringConfiguration.java.template`,
`templates/WireMockHooks.java.template`, `templates/ContextoSteps.java.template`,
`templates/contexto.feature.template`.

## Regras obrigatórias
- **Boot 4**: `@AutoConfigureMockMvc` mudou de pacote —
  `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`, não
  `org.springframework.boot.test.autoconfigure.web.servlet` (pacote antigo, Boot 3). Checar a
  versão efetiva do Boot (via `detect-project-structure`) antes de escolher o import.
- **Um único** `@CucumberContextConfiguration`/runner/hooks pro projeto inteiro — nunca
  duplicar por módulo ou por agregação.
- `@ServiceConnection` no Testcontainers Postgres estático — substitui `application.yml` de
  datasource automaticamente em teste.
- WireMock: servidor estático com porta dinâmica, URL exposta via `@DynamicPropertySource`
  (nunca porta fixa, evita conflito entre execuções paralelas).
- Step Definitions: POJO puro (sem anotação de classe — `cucumber-spring` injeta via construtor
  nativamente), um arquivo por contexto de negócio, pacote `<base>.it.<contexto>`; step
  genérico cross-cutting vai em `<base>.it.comum`.
- Texto do `.feature` e das anotações `@Given`/`@When`/`@Then` em **pt-BR**; nome de classe e
  método em inglês — diferente do `@DisplayName` do unit test, que é todo em inglês.
- Preferir dirigir o cenário via `MockMvc`/HTTP real quando existe endpoint; chamar o use case
  direto só quando não há entrada HTTP pra aquele comportamento.
- Cada cenário novo roda num hook que reseta o WireMock (`resetAll()`) antes — nunca deixar stub
  de um cenário vazar pro próximo.
- Sem `src/testFixtures` neste projeto (ver `unit-test-support`): se o Step precisa de uma
  `Support` equivalente à de outro módulo (ex.: dados de domínio criados em `application`), crie
  uma cópia local dentro de `configuration/src/test/java/<base>/it/`, nunca importe o `Support`
  de outro módulo — não é visível daqui.

## Amend
Feature nova numa agregação já coberta por IT: adicionar só o `Scenario:` novo no `.feature`
existente (ou criar `.feature` novo se for contexto de negócio diferente) + os `@Given/@When/@Then`
que ainda não existem no `Steps` — reaproveitar os que já existem, nunca duplicar step com texto
igual.

## Gotchas
- Agente usa `org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc`
  (pacote do Boot 3) num projeto Boot 4 — quebra em `does not exist`; pacote novo é
  `org.springframework.boot.webmvc.test.autoconfigure`.
- Agente cria um `CucumberSpringConfiguration`/runner por módulo "porque só quer testar esse
  adapter isolado" — sempre um só, pro projeto inteiro, mesmo testando um adapter isolado.
- Agente usa porta fixa pro WireMock — sempre porta dinâmica (`dynamicPort()`), exposta via
  `@DynamicPropertySource`.
- Agente esquece de resetar o WireMock entre cenários — stub de um cenário contamina o próximo,
  erro intermitente difícil de debugar.
- Agente anota a classe de Step Definitions com `@Component`/`@Service` — é POJO puro, o
  `cucumber-spring` já injeta via construtor sem anotação de classe.
- Agente mistura texto de step em inglês — texto do Gherkin e das anotações `@Given/@When/@Then`
  é sempre pt-BR; só nome de classe/método fica em inglês.
````

### Arquivo: `.claude/skills/integration-test-testcontainers-wiremock/templates/contexto.feature.template`

````gherkin
Feature: {{nome de negocio em portugues}}
  {{referencia a secao do PRD, em portugues}}

  Scenario: {{nome do cenario em portugues}}
    Dado {{contexto inicial}}
    E {{complemento}}
    Quando {{acao}}
    Então {{resultado}}
    E {{complemento}}
````

### Arquivo: `.claude/skills/integration-test-testcontainers-wiremock/templates/ContextoSteps.java.template`

````java
package {{base}}.it.{{contexto}};

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class {{Contexto}}Steps {

	private final {{Colaborador}} {{colaborador}};
	private {{EstadoVar1Tipo}} {{campo1}};
	private {{EstadoVar2Tipo}} {{campo2}};

	public {{Contexto}}Steps(final {{Colaborador}} {{colaborador}}) {
		this.{{colaborador}} = {{colaborador}};
	}

	// Anotação em inglês (@Given/@When/@Then), texto do step em português dentro da string.
	@Given("{{textoEmPortugues}}")
	public void dado{{MetodoEmIngles}}() {
		{{campo1}} = {{Nome}}Support.default{{Nome}}().create();
	}

	@When("{{textoEmPortugues}}")
	public void quando{{MetodoEmIngles}}() throws Exception {
		{{campo2}} = {{colaborador}}.{{acao}}({{campo1}});
	}

	@Then("{{textoEmPortugues}}")
	public void entao{{MetodoEmIngles}}() {
		assertThat({{campo2}}).isNotNull();
	}

}
````

### Arquivo: `.claude/skills/integration-test-testcontainers-wiremock/templates/CucumberIT.java.template`

````java
package {{base}}.it;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "{{base}}.it")
public class CucumberIT {
}
````

### Arquivo: `.claude/skills/integration-test-testcontainers-wiremock/templates/CucumberSpringConfiguration.java.template`

````java
package {{base}}.it;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import io.cucumber.spring.CucumberContextConfiguration;

@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

	@ServiceConnection
	static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

	public static final WireMockServer WIRE_MOCK = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

	static {
		POSTGRES.start();
		WIRE_MOCK.start();
	}

	@DynamicPropertySource
	static void register{{Provedor}}Url(final DynamicPropertyRegistry registry) {
		registry.add("{{provedor}}.url", WIRE_MOCK::baseUrl);
	}

}
````

### Arquivo: `.claude/skills/integration-test-testcontainers-wiremock/templates/WireMockHooks.java.template`

````java
package {{base}}.it;

import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;

public class WireMockHooks {

	@Before
	public void resetWireMock() {
		CucumberSpringConfiguration.WIRE_MOCK.resetAll();
	}

	@AfterAll
	public static void stopWireMock() {
		CucumberSpringConfiguration.WIRE_MOCK.stop();
	}

}
````
