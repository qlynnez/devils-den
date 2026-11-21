---
title: Os mods do pack — o build multi-projeto em mods/
atualizado: 21/11/2026
cobre: mods/settings.gradle, mods/gradle.properties, mods/build.gradle, os build.gradle de nucleo, terra, atmosfera, ruinas, carros, decoracao, criaturas, graficos e dev; onde ficam os jars e tudo o que é gerado
---

# Os mods do pack

## O que é

`mods/` é **um build Gradle com vários mods**: cada subprojeto é um mod separado, com o próprio
jar, e o `dev` abre o jogo de teste com todos juntos. A lista de mods planejados e como eles
conversam estão em [[../design/02-roteiro-capitulo-1]]. O molde de mod sozinho continua sendo o
`lab/mod-teste/` ([[02-anatomia-de-um-mod]]).

Estado em 06/10/2026 (M4a), com as linhas da decoração (15/10/2026) e da Alpha jogável (as criaturas e os gráficos, 21/11/2026):

| subprojeto | mod (id) | o que tem hoje | depende de |
|---|---|---|---|
| `mods/nucleo` | devilsden_nucleo | só carrega e escreve no log | — |
| `mods/terra` | devilsden_terra | o chão do mundo: tipo de mundo, terreno sem água nem minério, os 5 biomas, blocos, líquidos, árvores mortas, o vulcão e o Nether desligado ([[06-o-chao-do-mundo]]) | núcleo |
| `mods/atmosfera` | devilsden_atmosfera | o clima: neblina da manhã, cinzas, vento, chuva ácida e os eventos ([[07-a-atmosfera]]) | núcleo, terra |
| `mods/ruinas` | devilsden_ruinas | o mapa dos povoados (ruínas, vilas, metrópoles), as rodovias entre eles, com asfalto por bioma, pontes e postes, as vilas e ruínas com os prédios destruídos, os estabelecimentos (nas vilas, na beira das rodovias e soltos no ermo), as metrópoles com os prédios altos e o loot dos baús ([[08-cidades-e-estradas]]); desde o M4A1a, os blocos da ferrovia: o trilho em bloco dono, as curvas, a passagem de nível, o para-choque ([[10-a-ferrovia]]) | núcleo, terra |
| `mods/carros` | devilsden_carros | os veículos abandonados (M4a): quinze tipos nas rodovias, nas ruas, nas avenidas, nos estacionamentos, nos postos e nos pontos de ônibus, com a pose, os amassados e a colisão, desenhados a partir dos modelos do Blockbench ([[09-os-carros]]) | núcleo, terra, ruínas |
| `mods/decoracao` | devilsden_decoracao | os móveis dos interiores das cidades (a 1ª e a 2ª leva, 15/10/2026): o escritório, a vendinha, o mercado, a farmácia, o hospital, a praça, o shopping, as caras da loja (o bar, o restaurante, a lanchonete, a loja de roupa), a escola, a igreja e a casa, e o lixo nas calçadas, postos pelo gancho das Ruínas sem mudar os prédios ([[14-a-decoracao]]) | núcleo, terra, ruínas, carros |
| `mods/criaturas` | devilsden_criaturas | as criaturas da noite da Alpha jogável (19 a 21/11/2026): a entidade sem disco, o genoma e a variedade, o corpo e as ações, a caça e o abrigo, o diretor da noite e os sons da criatura (o doc 21, ainda em `docs/design/estudos/alpha-jogavel/docs-novos/21-as-criaturas.md`) | núcleo |
| `mods/graficos` | devilsden_graficos | só cliente: o menu "Qualidade gráfica" com os 5 degraus e a entrega do shader (a G3 da Alpha, em obra em 21/11/2026; o doc 24, ainda em `docs-novos/24-os-graficos.md`) | núcleo |
| `mods/dev` | devilsden_dev | as ferramentas de teste ([[05-ferramentas-de-teste]]); **nunca entra no pack** | todos |

- **Mod novo** entra em três lugares: o `include` do `mods/settings.gradle`, as dependências e
  o bloco loom.mods do `mods/dev/build.gradle` (o jogo de teste abre com todos), e esta tabela.

## Como funciona

### Onde fica cada coisa
- **Versões, uma vez só:** `mods/gradle.properties` (Minecraft 1.20.1, Loader 0.19.5, Loom 1.18,
  Fabric API 0.92.12, JUnit 5.14.4). Mudar ali muda todos os mods.
- **Configuração comum:** o bloco subprojects do `mods/build.gradle`. Ele aplica o Loom,
  separa main e client, usa nomes Mojmap, a toolchain 17 e os testes JUnit.
- **Cada mod:** o próprio `build.gradle` só diz de quem depende e o bloco loom.mods.

### Dependência entre os nossos mods
- Um mod que usa outro declara dois itens no próprio `build.gradle`:
  - `implementation project(path: ':nucleo', configuration: 'namedElements')`
  - `clientImplementation rootProject.project(':nucleo').sourceSets.client.output`
- E repete a dependência no `fabric.mod.json`, em "depends".
- ⚠ Dentro do bloco de dependências, o project(':x') puro devolve uma *dependência*, e não o
  projeto. Por isso é rootProject.project: o primeiro build quebrou exatamente aí.
- ⚠ Nunca usar modImplementation entre subprojetos: o Loom tentaria ler um jar que ainda não
  existe (issue 1049 do Loom).

### Tudo que é gerado fica FORA do OneDrive
- **Código e documentos:** continuam no OneDrive, como o dono decidiu
  ([[projeto-fica-no-onedrive]]).
- **O que se refaz sozinho:** vai para `C:\Users\pedro\.devilsden-build\`, pelas linhas:
  - `org.gradle.projectcachedir=C:/Users/pedro/.devilsden-build/gradle-projeto`
  - `layout.buildDirectory = new File(rootProject.foraDoOneDrive, "mods/${project.name}")`
  - `runDirectory.set(new File(rootProject.foraDoOneDrive, "run"))`
- **Por quê:** [[../aprendizados/gerado-fora-do-onedrive]].

| o quê | onde |
|---|---|
| jars dos mods | `C:\Users\pedro\.devilsden-build\mods\<mod>\libs\devilsden-<mod>-0.1.0.jar` |
| resultado dos testes | `C:\Users\pedro\.devilsden-build\mods\<mod>\test-results\` |
| cache do Gradle e do Loom deste projeto | `C:\Users\pedro\.devilsden-build\gradle-projeto\` |
| o jogo de teste (mundos, fotos, mapas) | `C:\Users\pedro\.devilsden-build\run\` |

A pasta `mods/.gradle` ainda é criada, mas fica vazia.

### Compilar e testar
- Na pasta `mods/`: gradlew.bat build compila todos os mods, roda os testes e gera os jars.
- Testes de lógica pura (JUnit, sem abrir o jogo) ficam em `src/test/java` de cada mod.
- Medido em 03/10/2026:
  - **primeiro build:** 57 s;
  - **build refeito do zero** (com os testes de novo): 11 s;
  - **testes:** 12, todos passando (6 do RoteiroTest e 6 do CoresTest).
- Em 04/10/2026, com as Ruínas: 44 testes, todos passando (terra 6, atmosfera 11, ruínas 13, dev 14).
- Em 04/10/2026, com as vilas do M3b: 53 testes, todos passando (terra 6, atmosfera 11, ruínas 22, dev 14).
- Em 06/10/2026, com o Arquiteto do M3c1: 57 testes, todos passando (terra 6, atmosfera 11, ruínas 26, dev 14).
- Em 06/10/2026, com os estabelecimentos do M3c2: 65 testes, todos passando (terra 6, atmosfera 11, ruínas 34, dev 14).
- Em 06/10/2026, com as metrópoles do M3c3: 76 testes, todos passando (terra 6, atmosfera 11, ruínas 45, dev 14).
- Em 06/10/2026, com o ajuste do estrago das torres (M3c3): 77 testes, todos passando (terra 6, atmosfera 11, ruínas 46, dev 14).
- Em 06/10/2026, com o loot (M3d): 80 testes, todos passando (terra 6, atmosfera 11, ruínas 49, dev 14).
- Em 06/10/2026, com os carros (M4a): 87 testes, todos passando (terra 6, atmosfera 11, ruínas 49, carros 7, dev 14).
- Em 06/10/2026, com o ajuste do M4a (o mobiliário das ruas, os veículos novos e os amassados): 113 testes, todos passando (terra 6, atmosfera 11, ruínas 66, carros 16, dev 14).

## Onde quebra, e como se percebe

- **"Could not get unknown property 'sourceSets'"**: faltou o rootProject antes do project.
- **"Unable to delete directory" em build/**: alguma pasta gerada voltou para dentro do OneDrive.
  Confira as três linhas acima.
- **Mod que não aparece no jogo de teste**: falta no settings.gradle, no bloco loom.mods do
  `mods/dev/build.gradle` ou nas dependências do dev.

## O que conferir antes de mexer

- **Mod novo:** um include no `settings.gradle`, uma pasta com `build.gradle` e
  `fabric.mod.json`, e a entrada no loom.mods e nas dependências do `mods/dev/build.gradle`.
- **Versão nova de qualquer coisa:** só no `mods/gradle.properties`, e todos os mods mudam juntos.

Vizinhos: [[00-mapa]] · [[05-ferramentas-de-teste]] · [[01-ambiente]]   Origem: [[ambientacao-e-a-base]] · [[java-do-build]]
