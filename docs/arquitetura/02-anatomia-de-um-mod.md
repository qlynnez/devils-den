---
title: Anatomia de um mod — o molde lab/mod-teste
atualizado: 03/10/2026
cobre: lab/mod-teste (build.gradle, gradle.properties, settings.gradle, fabric.mod.json, mixins, a classe DevilsDenTeste); como compilar, como abrir o jogo de teste, como nasce um mod novo
---

# Anatomia de um mod

## O que é

`lab/mod-teste/` é um mod Fabric 1.20.1 mínimo, feito em 03/10/2026 a partir do template oficial
(`FabricMC/fabric-example-mod`, ramo 1.20.1, commit cf6a528 de 26/09/2026). Tem duas funções:
**provar que o ambiente funciona** e servir de **molde** para todo mod novo. Ele **não** é um
mod do Devils Den e não entra no pack.

Ele registra um item (`devilsden_teste:item_teste`, "Item de Teste") e escreve uma linha no log
ao carregar. Também tem os dois mixins do template, para provar que mixins aplicam.

## Como funciona

### Os arquivos

| arquivo | para quê |
|---|---|
| `settings.gradle` | nome do projeto: `rootProject.name = 'devilsden-teste'`; repositório do Fabric para os plugins |
| `gradle.properties` | **as versões** e o Java que roda o Gradle (tabela abaixo) |
| `build.gradle` | plugin Loom, mappings Mojmap, dependências, toolchain 17 |
| `gradle/wrapper/gradle-wrapper.properties` | qual Gradle baixar (9.7.1) |
| `src/main/resources/fabric.mod.json` | a identidade do mod para o Fabric: id, nome, entradas, mixins, dependências |
| `src/main/java/com/devilsden/teste/DevilsDenTeste.java` | entrada principal: registra o item e escreve no log |
| `src/main/java/.../mixin/ExemploMixin.java` | mixin no início de MinecraftServer.loadLevel() |
| `src/client/java/.../DevilsDenTesteClient.java` | entrada do cliente (vazia) |
| `src/client/java/.../mixin/ExemploClientMixin.java` | mixin no início de Minecraft.run() |
| `src/main/resources/devilsden_teste.mixins.json` e o `.client.mixins.json` | a lista de mixins de cada lado |
| `src/main/resources/assets/devilsden_teste/lang/pt_br.json` e `en_us.json` | o nome do item em cada idioma |

O código fica em dois conjuntos, `main` (servidor e cliente) e `client` (só cliente), pela
chamada `splitEnvironmentSourceSets()` do Loom.

### As versões (gradle.properties, 03/10/2026)

| chave | valor | de onde |
|---|---|---|
| Minecraft | `minecraft_version=1.20.1` | decisão do dono ([[fabric-1-20-1]]) |
| Fabric Loader | `loader_version=0.19.5` | o mais novo estável para 1.20.1 (meta.fabricmc.net) |
| Loom | `loom_version=1.18-SNAPSHOT` | o template; resolveu para 1.18.2 |
| Fabric API | `fabric_api_version=0.92.12+1.20.1` | o mais novo para 1.20.1 (Modrinth, 01/09/2026) |
| Java do Gradle | `org.gradle.java.home=C:/Users/pedro/.jdks/temurin-25` | [[../aprendizados/gradle-no-25-mod-no-17]] |

E no `build.gradle`:
- mappings: `mappings loom.officialMojangMappings()`, ou seja, nomes **Mojmap**
  ([[../aprendizados/yarn-nao-e-mojmap]]);
- Java do código e do jogo: `languageVersion = JavaLanguageVersion.of(17)` e
  `options.release = 17`.

### Compilar

Na pasta do mod: gradlew.bat build. Sai em `build/libs/`:
- `devilsden-teste-1.0.0.jar`, que é o mod (9,9 KB): o arquivo que iria para a pasta `mods/`
  de uma instância;
- `devilsden-teste-1.0.0-sources.jar`, só o código-fonte.

Medido em 03/10/2026: primeira vez **1 min 57 s** (com downloads), depois **11 s**. O bytecode
saiu versão 61, que é Java 17.

### Abrir o jogo de teste

Na pasta do mod: gradlew.bat runClient. Abre uma janela do Minecraft 1.20.1 com o mod e a Fabric
API, com um jogador offline ("Player273"). Medido em 03/10/2026:
- o jogo rodou no **Java 17** (o executável era o do Temurin 17), não no 25 do Gradle;
- o log `run/logs/latest.log` mostrou "Loading Minecraft 1.20.1 with Fabric Loader 0.19.5",
  "Loading 60 mods" (o nosso e os módulos da Fabric API) e a nossa linha
  "[devilsden_teste] carregado; item registrado: devilsden_teste:item_teste";
- do início ao menu: cerca de 22 s.

Avisos **esperados** nesse log, que não são defeito:
- "Failed to verify authentication" (401): o jogador de teste não tem conta Microsoft;
- "Unable to load model ... item_teste": o item de teste não tem modelo nem textura, então
  aparece como o cubo roxo e preto.

Fechar o jogo matando o processo faz o Gradle dizer "BUILD FAILED". Também é esperado: quem
falhou foi o encerramento, não o mod.

### Como nasce um mod novo

1. Copiar `lab/mod-teste/` **sem** `build/`, `.gradle/` e `run/`.
2. Trocar o nome em **todos** estes lugares (o id é minúsculo, com `_`; o nome do projeto usa `-`):
   `rootProject.name` no `settings.gradle`; o `group` no `gradle.properties`; o bloco
   `mods { ... }` do `build.gradle`; id, nome, entradas e mixins do `fabric.mod.json`; o
   pacote Java; os dois `.mixins.json` (nome do arquivo e campo `package`); a pasta
   `assets/<id>/`; as chaves dos arquivos de idioma.
3. Apagar os mixins de exemplo, se o mod não precisar deles.
4. gradlew.bat build e, se mexer no jogo, gradlew.bat runClient, lendo o log.
5. Entrar no [[../modpack/00-catalogo]] se for para o pack.

## Onde quebra, e como se percebe

- **"requires at least JVM runtime version 25"**: falta a linha da `org.gradle.java.home`.
- **"cannot find symbol" em Identifier, Registries ou Item.Settings**: código Yarn copiado de
  tutorial ([[../aprendizados/yarn-nao-e-mojmap]]).
- **Método que não existe no 1.20.1**: exemplo tirado da documentação 26.x
  ([[../aprendizados/mcp-devolve-a-versao-mais-nova]]).
- **Mixin com nome de método errado**: com `"defaultRequire": 1` no `.mixins.json`, o jogo
  **trava ao carregar** a classe alvo, com a mensagem do Mixin no log. É de propósito: erro
  barulhento é melhor que mixin que não aplica em silêncio.

## O que conferir antes de mexer

- Mudar uma versão no `gradle.properties` muda **todo** o ambiente daquele mod. A Fabric API
  precisa ser `+1.20.1`.
- O molde é a referência dos mods novos: mudança nele (Java, versões) vale ser repetida nos mods
  que já existirem, e registrada aqui.

Vizinhos: [[00-mapa]] · [[01-ambiente]]   Origem: [[fabric-1-20-1]] · [[java-do-build]]
