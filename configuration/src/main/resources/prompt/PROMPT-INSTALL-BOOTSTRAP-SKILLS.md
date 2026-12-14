# Prompt para instalar as skills `feature-orchestrator` + `_bootstrap-hexagonal-project` + `_detect-project-structure`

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

Esses 3 skills dependem um do outro: `feature-orchestrator` chama `_detect-project-structure`
sempre, e `_bootstrap-hexagonal-project` quando o projeto ainda não é modular. Sem os 3 juntos,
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

Invocar `_detect-project-structure`. Ramificar pelo `state` reportado:
- `none` ou `single-module` → invocar `_bootstrap-hexagonal-project`, confirmando build tool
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

## Gotchas
- Agente pula o passo 0 "porque já sabe que o projeto existe" — sempre rodar detecção primeiro,
  mesmo quando parece óbvio; é o único jeito de pegar `partial-multi-module` a tempo.
- Agente decide sozinho sobre estrutura `partial-multi-module` e segue adiante — sempre parar e
  perguntar, nunca advinhar.
- Agente refaz a cadeia inteira de "nova agregação" pra um pedido que só precisa de amend numa
  camada — sempre preferir a invocação mínima que o pedido realmente exige.
- Agente roda o build sozinho ao final sem ter sido autorizado — só lembrar o comando, não
  executar.
````

### Arquivo: `.claude/skills/_detect-project-structure/SKILL.md`

````markdown
---
name: _detect-project-structure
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
- Esse mesmo módulo com `ports/in/` (interfaces de use case) e `ports/out/` (interfaces de porta
  de saída) separados — nunca confundir: `ports/in` = o que a app oferece, `ports/out` = o que a
  app precisa.
- Pelo menos um módulo de adapter (`adapters/persistence`, `adapters/web`, ou nomes
  equivalentes da empresa) implementando as interfaces de `ports/out`.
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
  que ports/in e ports/out também existem e que o domínio é limpo (sem import de framework).
- Agente encontra estrutura parcial (ex.: só `adapters/web` existe, falta `adapters/persistence`)
  e decide sozinho rodar bootstrap por cima — isso é exatamente o caso que deve **parar e
  perguntar**, nunca decidir sozinho; bootstrapping em cima de estrutura parcial quebra wiring
  de flag de compilador de forma silenciosa.
- Agente usa nome de módulo específico do projeto `contatos` (`adapters/persistence`) como se
  fosse obrigatório — o formato importa, não o nome exato; outro projeto da empresa pode chamar
  o módulo de outro jeito.
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/SKILL.md`

````markdown
---
name: _bootstrap-hexagonal-project
description: >
  Use when _detect-project-structure reports state "none" or "single-module" and the user wants
  a new hexagonal Spring Boot project, or when asked directly to "configurar a estrutura
  inicial hexagonal neste projeto", bootstrap or scaffold one from scratch. Always produces a
  modular layout (Gradle or Maven, application/adapters/configuration modules — never
  single-module, never a generic domain/application/infrastructure layout). Never run this on
  "partial-multi-module" without explicit human override.
---

# Bootstrap de projeto hexagonal

Pré-requisito: rode `_detect-project-structure` antes. Só prossiga se `state` for `none` ou
`single-module`. Em `partial-multi-module`, pare e peça confirmação explícita — não decida
sozinho.

## Perguntas a resolver antes de escrever qualquer arquivo
1. **Build tool**: Gradle ou Maven — se não veio do contexto, pergunte. É decisão de mão única
   pra vida do projeto.
2. **Pacote base/group** (`<base>`): pergunta **obrigatória e incondicional**, sempre na mesma
   mensagem em que outras perguntas forem feitas (ex.: junto da versão de Java) — nunca como
   pergunta à parte nem omitida. Formato fixo: "o group é `<valor>`, deseja manter ou informar
   outro?". Vale mesmo quando `_detect-project-structure` já reportou um `basePackage`
   (inclusive de build file remanescente de tentativa cancelada/incompleta, com `src/` ainda
   ausente) e mesmo quando esse valor bate com a convenção conhecida da empresa/projeto de
   referência. Proibido decidir sozinho que a pergunta "não tem alternativa real" ou "não é
   genuína" e pular por isso — convenção conhecida não é confirmação do usuário nesta invocação;
   só prossiga sem perguntar se o group já veio explícito no próprio pedido desta invocação.
3. Nome do projeto, versão de Java (padrão 21, mas confirme — não assuma).
4. Nomes dos módulos: padrão `application`, `common`, `configuration`, `adapters/persistence`,
   `adapters/web`, `adapters/messageria` — pode variar por convenção da empresa, mas o **formato**
   (domínio isolado, adapters implementando portas, um módulo de composição só) é obrigatório.

## Layout sempre gerado (modular, nunca single-module)

```
<projeto>/
├── application/                 core/domain, core/exception, ports/{in,out}, service — zero Spring exceto spring-context
├── common/                       placeholder, só package-info.java
├── configuration/                composição: único @SpringBootApplication, único módulo com plugin Boot real
└── adapters/
    ├── persistence/              entity/mapper/adapter/repository/config (JPA)
    ├── web/                      controller/dto/mapper/config (REST + clientes HTTP externos)
    └── messageria/               placeholder, só package-info.java
```

Grafo de dependência: `application` não depende de nada local; `adapters:*` dependem só de
`application`; `configuration` depende de todos. `common` independente.

## Pacote base: `<base>` puro em todo módulo, nunca com sufixo de módulo

**Regra dura**: o pacote Java é sempre `<base>` — exatamente o mesmo texto, char por char, em
`application`, `common`, `configuration`, `adapters/persistence`, `adapters/web` e
`adapters/messageria`. Quem diferencia um módulo do outro é o módulo Gradle/Maven (pasta +
`build.gradle`/`pom.xml` separado), nunca o namespace Java. Nunca escreva `<base>.application`,
`<base>.adapters.web`, `<base>.adapters.persistence`, `<base>.adapters.messageria` nem
`<base>.common` — o nome do módulo não entra no pacote.

Sub pacotes de propósito (não de módulo) continuam normalmente direto sob `<base>`, criados por
cada skill de camada quando rodar — ex.: `<base>.core.domain.<modulo>`, `<base>.ports.in`,
`<base>.ports.out`, `<base>.service.<modulo>`, `<base>.entity.<modulo>`, `<base>.mapper.<modulo>`,
`<base>.repository`, `<base>.adapter`, `<base>.config`, `<base>.dto.<modulo>`, `<base>.exception`.
O bootstrap em si não antecipa essas subpastas (ficam pra `domain-aggregate`,
`port-in-usecase`/`port-out`, `application-service`, `persistence-entity-adapter`,
`web-controller-dto-mapper`, etc. criarem).

Mesmo sem nenhuma classe de feature ainda, **todo módulo** sai do bootstrap com o pacote base
materializado em disco — nunca só o `build.gradle`/`pom.xml` sem a pasta
`src/main/java/<base-como-caminho>/` correspondente. Crie um `package-info.java` vazio
(`package <base>;`) em cada um destes módulos:
- `application` → `package-info.java` em `<base>` (bare).
- `adapters/web` → `package-info.java` em `<base>` (bare).
- `adapters/persistence` → `package-info.java` em `<base>` (bare).
- `common` → `package-info.java` em `<base>` (bare) — módulo inteiro é só isso por enquanto.
- `adapters/messageria` → subpacotes `<base>.adapter`, `<base>.config`, `<base>.service`
  (propósito, não módulo), cada um com seu próprio `package-info.java` vazio — convenção do
  projeto de referência, mesmo módulo ainda sem integração real.
- `configuration` → `<base>` (raiz) com classe real (`@SpringBootApplication`) em vez de
  `package-info.java` — único módulo que já tem conteúdo real no bootstrap.

Sem isso, módulo fica com `src/main/java` fisicamente vazio — parece (e por IDE é exibido como)
"group não configurado", mesmo o `build.gradle` estando correto.

## Ramo Gradle

Templates em `templates/gradle/`:
- `settings.gradle.template`
- `root-build.gradle.template`
- `application-build.gradle.template`
- `adapters-persistence-build.gradle.template`
- `adapters-web-build.gradle.template`
- `configuration-build.gradle.template`

Regras obrigatórias (confirmadas no projeto de referência `contatos`):
- `-parameters` no compilador, em **todo** módulo (raiz, bloco `subprojects{}`) — sem a flag,
  `@PathVariable`/`@RequestParam` sem `name=` explícito quebra em runtime, porque só
  `configuration` tem o plugin Boot real agora (antes, em projeto single-module, o plugin Boot
  ligava isso sozinho).
- `-Amapstruct.unmappedTargetPolicy=ERROR` só nos módulos com mapper (`adapters/persistence`,
  `adapters/web`), nunca na raiz.
- `application` ganha o plugin `java-test-fixtures`; dependência de teste do Instancio como
  `testFixturesApi` (não `implementation`) — módulos consumidores precisam de `InstancioApi<T>`
  no próprio classpath de compilação.
- Plugin Boot real (`org.springframework.boot`) só em `configuration`; nos demais módulos, só
  `apply false` na raiz.
- BOM do Cucumber só em `configuration/build.gradle`, nunca na raiz.
- `common` e `adapters/messageria` **não** ganham `build.gradle` próprio — herdam o bloco
  `subprojects{}` da raiz; crie só `package-info.java` vazio dentro deles.

`common` e `adapters/messageria`: crie só `package-info.java` vazio (sem build.gradle).

## Ramo Maven

Templates em `templates/maven/`:
- `root-pom.xml.template` (parent, `<packaging>pom</packaging>`, `<modules>`)
- `application-pom.xml.template`
- `adapters-persistence-pom.xml.template`
- `adapters-web-pom.xml.template`
- `configuration-pom.xml.template`
- `common-pom.xml.template`, `adapters-messageria-pom.xml.template` (mínimos, placeholder)

**Verificado** (reactor de 6 módulos instanciado num projeto descartável, `mvn validate` e
`mvn compile` com dependências reais baixadas do Maven Central):
- Reactor inteiro (`mvn validate`/`compile`) resolve o parent, os 6 módulos e os BOMs (Boot,
  Cloud, Cucumber) sem erro.
- `-Amapstruct.unmappedTargetPolicy=ERROR` + `annotationProcessorPaths` (mapstruct-processor +
  lombok-mapstruct-binding) no `maven-compiler-plugin` de `adapters/persistence`: compilou uma
  entity + mapper reais e gerou `PedidoMapperImpl.java` em `target/generated-sources/annotations`
  — a ordem dos `annotationProcessorPaths` que era o ponto de maior risco funcionou de primeira.

**Ainda não verificado** contra convenção Maven real da empresa (só testado isolado):
- Equivalente ao `java-test-fixtures` do Gradle via `maven-jar-plugin`/goal `test-jar` +
  `<classifier>tests</classifier>` nos consumidores — não testado com teste real cruzando
  módulo.
- `spring-boot-maven-plugin`/`repackage` em `configuration` com classe `@SpringBootApplication`
  real (só testado o branch Gradle até esse ponto).
Os templates trazem comentário `<!-- verificar contra convenção Maven real da empresa antes de
confiar -->` nesses dois pontos.

Diferença real de comportamento Maven vs Gradle a registrar: escopo `compile` do Maven propaga
transitivamente (diferente do `implementation` do Gradle) — ainda assim, declare as
dependências de `configuration` explicitamente (não confie só na transitividade), pra manter
simetria com o comportamento Gradle e não surpreender quem troca de projeto.

Só `configuration/pom.xml` aplica o `spring-boot-maven-plugin` (goal `repackage`).

## Depois de gerar

Não crie nenhuma classe de agregação específica — isso é trabalho das outras skills
(`domain-aggregate`, etc.), chamadas em seguida pelo `feature-orchestrator` ou manualmente.

## Gotchas
- Agente gera projeto single-module "porque é mais simples pra começar" — nunca: a regra do
  usuário é sempre modular, mesmo pro primeiro commit.
- Agente aplica o plugin Boot real em mais de um módulo (ex.: em `application` também) — só
  `configuration` pode ter o plugin Boot de verdade; os demais usam `apply false`/nada.
- Agente esquece a flag `-parameters` por achar que o Spring Boot já cuida disso sozinho — isso
  só era verdade em projeto single-module com o plugin Boot aplicado ali; em multi-módulo,
  precisa declarar explicitamente em todo módulo.
- Agente bootstrap em cima de `partial-multi-module` sem perguntar — pare, sempre.
- Agente vê `basePackage` já reportado por `_detect-project-structure` (ex.: sobra de build file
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
- Agente mistura convenção Gradle e Maven no mesmo projeto (ex.: gera `pom.xml` e
  `build.gradle` juntos) — escolha é única e exclusiva, perguntada uma vez.
- Agente esquece `repositories { mavenCentral() }` dentro do bloco `subprojects{}` da raiz —
  sem isso nenhuma dependência resolve e o build falha na primeira sincronização, não só no
  build final.
- Agente usa `org.testcontainers:junit-jupiter`/`org.testcontainers:postgresql` (sem prefixo)
  pra Testcontainers 2.x — esses artefatos pararam em 1.21.x; a partir do 2.0.0 o nome mudou pra
  `testcontainers-junit-jupiter`/`testcontainers-postgresql`. Erro só aparece na resolução de
  dependência do módulo `configuration`, não antes.
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/gradle/settings.gradle.template`

````groovy
rootProject.name = '{{projeto}}'

include 'application', 'common', 'configuration'
include 'adapters:persistence', 'adapters:web', 'adapters:messageria'
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/gradle/root-build.gradle.template`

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

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/gradle/application-build.gradle.template`

````groovy
plugins {
	id 'java-library'
	id 'java-test-fixtures'
}

dependencies {
	// Único dep Spring deste módulo: domínio e portas ficam puros, só @Service precisa disto.
	implementation 'org.springframework:spring-context'

	// 'api' (não 'implementation'): módulos que consomem os Support classes via testFixtures
	// precisam do tipo InstancioApi<T> no próprio classpath de compilação de teste.
	testFixturesApi 'org.instancio:instancio-junit:{{instancioVersion}}'

	testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/gradle/adapters-persistence-build.gradle.template`

````groovy
plugins {
	id 'java-library'
	id 'java-test-fixtures'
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

	testImplementation testFixtures(project(':application'))
	testImplementation 'org.instancio:instancio-junit:{{instancioVersion}}'
	testImplementation 'org.junit.jupiter:junit-jupiter'
	testImplementation 'org.assertj:assertj-core'
}
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/gradle/adapters-web-build.gradle.template`

````groovy
plugins {
	id 'java-library'
	id 'java-test-fixtures'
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

	// Este módulo exporta seus próprios Support (ex.: *RequestSupport) pro 'configuration'
	// consumir nos testes de integração.
	testFixturesApi 'org.instancio:instancio-junit:{{instancioVersion}}'

	testImplementation testFixtures(project(':application'))
	testImplementation 'org.springframework.boot:spring-boot-starter-webmvc-test'
	testImplementation 'com.fasterxml.jackson.core:jackson-databind'
}
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/gradle/configuration-build.gradle.template`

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
	implementation project(':adapters:persistence')
	implementation project(':adapters:web')
	implementation project(':adapters:messageria')

	testImplementation testFixtures(project(':application'))
	testImplementation testFixtures(project(':adapters:web'))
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

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/root-pom.xml.template`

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
		<module>adapters/persistence</module>
		<module>adapters/web</module>
		<module>adapters/messageria</module>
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

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/application-pom.xml.template`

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

	<build>
		<plugins>
			<!-- Equivalente ao plugin java-test-fixtures do Gradle: expõe as classes Support de
			     src/test pros módulos adapters/* consumirem como dependência de teste.
			     Verificar contra convenção Maven real da empresa antes de confiar: a forma mais comum
			     é o maven-jar-plugin com goal test-jar, referenciado pelos consumidores com
			     <classifier>tests</classifier>. -->
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-jar-plugin</artifactId>
				<executions>
					<execution>
						<goals>
							<goal>test-jar</goal>
						</goals>
					</execution>
				</executions>
			</plugin>
		</plugins>
	</build>
</project>
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/adapters-persistence-pom.xml.template`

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
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
			<classifier>tests</classifier>
			<type>test-jar</type>
			<scope>test</scope>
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

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/adapters-web-pom.xml.template`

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
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
			<classifier>tests</classifier>
			<type>test-jar</type>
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
			<!-- Exporta os Request Support deste módulo pro 'configuration' consumir no IT —
			     ver comentário equivalente no application-pom.xml.template. -->
			<plugin>
				<groupId>org.apache.maven.plugins</groupId>
				<artifactId>maven-jar-plugin</artifactId>
				<executions>
					<execution>
						<goals>
							<goal>test-jar</goal>
						</goals>
					</execution>
				</executions>
			</plugin>
		</plugins>
	</build>
</project>
````

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/configuration-pom.xml.template`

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
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>adapters-persistence</artifactId>
			<version>${project.version}</version>
		</dependency>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>adapters-web</artifactId>
			<version>${project.version}</version>
		</dependency>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>adapters-messageria</artifactId>
			<version>${project.version}</version>
		</dependency>

		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>application</artifactId>
			<version>${project.version}</version>
			<classifier>tests</classifier>
			<type>test-jar</type>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>{{groupId}}</groupId>
			<artifactId>adapters-web</artifactId>
			<version>${project.version}</version>
			<classifier>tests</classifier>
			<type>test-jar</type>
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

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/common-pom.xml.template`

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

### Arquivo: `.claude/skills/_bootstrap-hexagonal-project/templates/maven/adapters-messageria-pom.xml.template`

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

	<artifactId>adapters-messageria</artifactId>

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

---

## Depois de criar os arquivos

Teste com:

```
/feature-orchestrator

configurar a estrutura inicial hexagonal neste projeto, build gradle
```

Ele deve perguntar o group/pacote base antes de escrever qualquer arquivo (nunca assumir um
valor, mesmo que pareça óbvio ou já esteja em algum build file remanescente).
