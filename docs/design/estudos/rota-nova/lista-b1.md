# A lista da frente B1 da rota nova: a memória dos testes e os guardados por bytes

atualizado: 29/11/2026
cobre: a frente B1 (o invólucro em `pedidos/B1.md`; o pedido na seção "B1" do `plano.md`, a 3.2): o que mudou, onde e a prova de cada linha; a medida de antes (M1) e as de depois (M2, M3, M4); quem segurava a memória; o executor; os guardados por bytes e os orçamentos; a rodada da revisão independente (29/11/2026); o que ficou de fora, com a razão

> O pedido: achar quem segura o mundo das Ruínas na memória dos testes do Carros e soltá-lo; baixar o executor dos testes do Carros
> (6.144 MB e o `forkEvery` de 20); trocar os guardados com teto que esvaziam inteiros por LRU por BYTES, seguros entre threads, com
> o orçamento escrito; a seção no doc 05. Nenhuma digital muda: só a CPU e a memória mudam. Os orçamentos e o teto do heap do jogo são
> PROPOSTA do agente. Os caminhos são relativos a `mods/`; o "como medir" e os números inteiros estão no doc 05, "A memória dos testes e
> os guardados por bytes". Os instrumentos e os dados ficam na pasta de build da frente (`wt-rota-b1-build/b1/`, fora do Git).

## As medidas

| a medida | o quê | o resultado |
|---|---|---|
| **M1** (o antes, 18:06 às 19:20) | o `:carros:test` sozinho no main `67d7ce83`, o executor de 6.144 MB e o `forkEvery` de 20, com o log do GC, o JFR dos objetos velhos e o histograma a cada 150 s | 68 classes, 384 casos, 0 falhas, 72 min 16 s; 6 executores; o vivo chegava a 3.405, 3.324, 1.040, 773, 1.359 e 851 MB, com até 29 `Rodovias` vivos |
| **M2** (o build inteiro, 19:38 às 21:05) | o ramo com tudo, o executor de 3.072 MB e um só, com os mesmos instrumentos (o histograma a cada 300 s) | 1.764 casos, 0 falhas; as 87 digitais iguais às da 0.2.3; o vivo do Carros de 77 a 1.396 MB, sem crescer; o build em 86 min 43 s com as 4 suítes juntas |
| **M3** (o tempo limpo) | o build com só o `:carros:test` refeito (como o 35b), sem os instrumentos (só o log do GC) | o build em 70 min 08 s e o `:carros:test` em 69 min 54 s (o 35b: 69 min 57 s e 69 min 41 s); 1.764 casos, 0 falhas; as 87 digitais iguais; as pausas do GC 65 s |
| **M4** (o build inteiro da revisão, 29/11/2026, 00:20 às 01:49) | o ramo com a rodada da revisão, as 4 suítes juntas, sem os instrumentos | 1.781 casos, 0 falhas; as 87 digitais iguais às da 0.2.3; o build em 88 min 31 s (o `:carros:test` em 88 min 17 s) |

## Quem segurava (o JFR no fim de cada executor da M1)

- **O `IndustriasDoMundo.POR_MUNDO`** (`ruinas/.../industria/IndustriasDoMundo.java`): 64% das amostras no 1º executor, 88% no 2º, 72%
  no 3º e 66% no 4º. Um `WeakHashMap` estático pelo `Rodovias` cujo valor segurava a chave (as lambdas dos postos e da junção leem o
  `Rodovias`): o mapa fraco nunca soltava, e todo mundo de teste que pediu os distritos ficava vivo até o fim da JVM.
- **O campo `mundos` do `ArticuladosNoMapaDoJogoTest`** (`carros/src/test`): 31% no 1º executor; os mundos 11 e 22 do mapa do jogo, que o
  `@AfterAll` não soltava.
- O resto é fixo ou é o mundo da classe que roda. O fixo maior eram os desenhos dos aviões: ~3% das AMOSTRAS do JFR, mas 409 MB (o
  `.bbmodel` inteiro de cada avião guardado, também no jogo); a revisão os baixou para 38,5 MB (R3, abaixo).

## As linhas

| # | o que mudou | onde | a prova |
|---|---|---|---|
| 1 | **A medida M1** (o histograma no começo, no meio e no fim de cada executor; as raízes pelo JFR) | a pasta de build, `b1/` (o init script, o `amostra.sh`, o `raizes.py`, o `hist.py`, o `gc.py`) | os números aqui e no doc 05 |
| 2 | **O `IndustriasDoMundo` guardado no próprio `Rodovias`**, pelo `sitioDaVariacao` (o gancho que as linhas e as subestações já usam); o mapa fraco estático saiu | `ruinas/.../industria/IndustriasDoMundo.java` (os dois `de`) | a M2: nenhum `IndustriasDoMundo` nas raízes; 1 a 5 `Rodovias` vivos; as digitais iguais |
| 3 | **O `ArticuladosNoMapaDoJogoTest` solta os mundos** no `@AfterAll` | `carros/src/test/.../ArticuladosNoMapaDoJogoTest.java` | a M2 |
| 4 | **O executor do Carros**: 3.072 MB e um só (sem o `forkEvery`); antes, 6.144 MB e um novo a cada 20 classes | `carros/build.gradle` | a M2: o pico do vivo 1.396 MB (45% do executor), nenhum GC completo por falta de espaço; a M3 |
| 5 | **O `GuardadoPorBytes`**: o LRU por bytes (o `CacheBuilder` do Guava do jogo, o `maximumWeight`, um segmento), seguro entre threads, com o contador do que o orçamento soltou e uma linha no log no 1º | `ruinas/.../estrada/GuardadoPorBytes.java` (novo) | os testes de peso; a M2 |
| 6 | **Os pesos** do volume, da sinalização, dos bloqueios e das plantas, calibrados pelo medido | `ruinas/.../estrada/PesoDosGuardados.java` (novo); `PesoDosGuardadosTest` (novo) | a razão estimado ÷ medido: os volumes 0,98, as sinalizações das cidades 1,12, as vilas 0,96, as metrópoles 1,15 |
| 7 | **Os guardados do `Rodovias` por bytes**: os volumes (128 MB), as sinalizações das cidades (128 MB) e das rodovias (8 MB), os bloqueios (4 MB) e as plantas, que não tinham teto (as metrópoles 192 MB, as vilas 64 MB, as ruínas e os postos 8 MB cada) | `ruinas/.../estrada/Rodovias.java` | as digitais iguais (M2) |
| 8 | **O mobiliado por bytes** (16 MB) e os baús e os móveis da indústria (2 MB cada), estáticos | `decoracao/.../Mobiliar.java`; `PesoDoMobiliadoTest` (novo) | a razão 0,98; as digitais iguais |
| 9 | **A `Frota` por bytes**: os carros de cada trecho (16 MB) e a cidade de cada rua (1 MB), estáticos | `carros/.../Frota.java` | as digitais iguais |
| 10 | **O orçamento escrito** de cada guardado (o javadoc e as constantes `ORCAMENTO_*`) e a soma, 577 MB, abaixo do teto proposto (10% do heap do jogo: 614 MB com 6 GB) | os três arquivos e o doc 05 | o doc 05 |
| 11 | **O doc 05**, a seção "A memória dos testes e os guardados por bytes", e a nota na seção da autoauditoria; a lição do build inteiro com a regra do mapa fraco | `docs/arquitetura/05-ferramentas-de-teste.md`; `docs/aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor.md` e as duas linhas do índice | o `t_docs` |

## A revisão independente (29/11/2026): a rodada de consertos

O workflow wf_d2adf729-8df (17 agentes, 4 lentes e um cético por achado médio ou alto): 28 achados, 13 de pé na 2ª opinião; a medida e o
conserto do vazamento dos testes se confirmaram. O que esta rodada mudou, sobre o `b74d6b22`:

| # | o que mudou | onde | a prova |
|---|---|---|---|
| R1 | **O mundo de antes solto no jogo**: o `SERVER_STOPPED` esquece os `Rodovias` e os `Povoados` dos mundos (o `Rodovias.POR_MUNDO` era o mesmo defeito do `IndustriasDoMundo`, pelo `ServerLevel`) | `ruinas/.../estrada/Rodovias.java` (o `esquecerOsMundos`), `ruinas/.../povoado/SalDosPovoados.java`, `ruinas/.../DevilsDenRuinas.java` | o roteiro `b1-mundos` (os passos novos `titulo` e `histograma`): com o mundo B aberto, antes 2 `Rodovias`, 2 `Povoados`, 2 `IndustriasDoMundo`, 6 `ServerLevel` e 2 `IntegratedServer`; depois 1, 1, 1, 3 e 1. O `RodoviasDoMundoSoltoTest` |
| R2 | **O `PorMundo` do dev apagado** (o mesmo mapa fraco que segurava a chave) | `dev/.../variedade/fontes/` | as digitais do dev |
| R3 | **Os aviões sem o `.bbmodel` guardado**: o `DesenhoDoModelo` lê, usa e solta o JSON; o cubo guarda as `Faces` (as nulas e os uv) | `carros/.../DesenhoDoModelo.java`, o `AvioesBaseTest` e o `InternacionalTest` (os uv) | o `PesoDosDesenhosTest`: os 48 aviões de 409,0 para 38,5 MB; as digitais dos aviões |
| R4 | **As ruas pela semente** no `Frota.cidade` e no `NaCalcada.bairro` (o `Frota.temARua`) | `carros/.../Frota.java`, `NaCalcada.java` | o `RuaVelhaDoBloqueioTest` (a metrópole 3853559948427164370 e a vila -979010097023596933 do mapa do jogo): o mutante pela identidade reprova os dois casos; com a semente, passam |
| R5 | **O contrato das threads**: o guarda por thread (a conta que pede o mesmo guardado reprova na hora, em vez de travar), o null reprova, o javadoc e o doc 05 | `ruinas/.../estrada/GuardadoPorBytes.java` | o `GuardadoPorBytesTest` (o LRU acima do orçamento, o valor refeito igual, os volumes reais, o peso quebrado, as threads, as exceções) |
| R6 | **Os pesos no mapa do jogo**: os 8 do `Rodovias` conferidos (os pequenos em cópias), a sinalização recalibrada, as plantas das ruínas e dos postos, as barricadas nos bloqueios, os baús com a entrada; a Frota medida | `PesoDosGuardados.java`, o `PesoDosGuardadosTest`, o `PesoDaFrotaTest`, o `PesoDoMobiliadoTest` | as razões de 0,68 a 1,66 (o doc 05) |
| R7 | **A soma dos orçamentos guardada**: as 13 instâncias contra 10% de 6 GB | o `OrcamentoDosGuardadosTest` (a decoração) | 577 de 614 MB |
| R8 | **O contador e a linha do log**: as saídas nas potências de 2, zeradas no `esquecer` | `GuardadoPorBytes.java` | o `GuardadoPorBytesTest` |
| R9 | **O `EsquecerDepoisDaClasse`** esquece também as composições e os veículos do pátio dos aeroportos; o javadoc sem o `forkEvery` | `carros/src/test/.../EsquecerDepoisDaClasse.java` | as digitais do Carros |
| R10 | **Os instrumentos no Git**, sem caminho fixo | `lab/memoria_do_executor/` e a linha no `01-ambiente.md` | o doc 05 |
| R11 | **Os textos**: o doc 05 (a folga e o perfil do GC da M3, o pico no `ArticuladosTest`, o teto por mundo aberto, as contas por identidade, o que ficou com o dono e o gatilho), os docs 08, 09, 14 e 15, a lição, o javadoc do `naQueda` e os comentários do `computeIfAbsent` | os docs e o `Rodovias.java` | o `t_docs` |

## O que não deu, e por quê (depois da revisão)

- **Os outros guardados com teto por contagem** (~23 nas Ruínas, ~61 no Carros, ~2 na decoração): a frente que tocar cada arquivo,
  antes da megalópole (a 8.5g mede o heap).
- **Os mundos de teste em campos estáticos das Ruínas e da decoração** (688 MB no fim das 20 classes que a revisão mediu): anotados no doc
  05 com o peso de cada um; o conserto (os `@AfterAll` e uma extensão como o `EsquecerDepoisDaClasse`) é de uma frente das Ruínas antes da
  megalópole.
- **Os orçamentos das plantas das metrópoles e das vilas** não descem nesta frente (o pedido da revisão): só depois de toda conta que
  compara ruas de planta ir pela semente.
- **A tabela de memória do `vaga_leve.sh`** (o Carros com 3 GB): o integrador.
- **O +36 s do `QuedasNaMetropoleTest`** na M3: sem linha de orçamento que o explique; o GC explica ~3 s.
