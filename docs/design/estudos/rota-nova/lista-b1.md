# A lista da frente B1 da rota nova: a memória dos testes e os guardados por bytes

atualizado: 28/11/2026
cobre: a frente B1 (o invólucro em `pedidos/B1.md`; o pedido na seção "B1" do `plano.md`, a 3.2): o que mudou, onde e a prova de cada linha; a medida de antes (M1) e as de depois (M2, M3); quem segurava a memória; o executor; os guardados por bytes e os orçamentos; o que ficou de fora, com a razão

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

## Quem segurava (o JFR no fim de cada executor da M1)

- **O `IndustriasDoMundo.POR_MUNDO`** (`ruinas/.../industria/IndustriasDoMundo.java`): 64% das amostras no 1º executor, 88% no 2º, 72%
  no 3º e 66% no 4º. Um `WeakHashMap` estático pelo `Rodovias` cujo valor segurava a chave (as lambdas dos postos e da junção leem o
  `Rodovias`): o mapa fraco nunca soltava, e todo mundo de teste que pediu os distritos ficava vivo até o fim da JVM.
- **O campo `mundos` do `ArticuladosNoMapaDoJogoTest`** (`carros/src/test`): 31% no 1º executor; os mundos 11 e 22 do mapa do jogo, que o
  `@AfterAll` não soltava.
- O resto é fixo (os desenhos e os JSON dos modelos, ~3%) ou é o mundo da classe que roda.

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

## O que não deu, e por quê

- **Os outros guardados com teto por contagem** (~26 nas Ruínas, ~64 no Carros, ~8 na decoração): o pedido nomeou os primeiros; os
  outros seguem por contagem e ficam para quem tocar nos arquivos deles (os terminais e as estações do `Rodovias` não têm teto, mas são
  poucos por mundo).
- **As plantas com orçamento baixo:** a planta refeita tem ruas novas, e há contas que comparam as ruas pela identidade (a
  `Frota.cidade`, o `ChaoDaMetropole`, o bairro da `NaCalcada`). Os orçamentos ficaram largos (~570 metrópoles, ~1.900 vilas); baixar
  pede antes as ruas pela semente (o doc 05).
- **Os orçamentos que os testes de mundo inteiro alcançam** (a linha do log na M2): as sinalizações das cidades, os carros de cada
  trecho e a cidade de cada rua no `ArticuladosNoMapaDoJogoTest` (os mundos 11 e 22 do mapa do jogo, inteiros); os volumes no
  `Frente3RTest`, no `Frente4RTest` e no `Decoracao3INasBuscasTest`; as plantas das ruínas no `EpiDasGaragensDoMedidorTest` e no
  `Veiculos2CNasBuscasTest`. O que sai é refeito igual (as digitais ficaram iguais), mas custa CPU: na M3, o `ArticuladosNoMapaDoJogoTest` levou 297 s (278 no 35b) e o `QuedasNaMetropoleTest` 377 s (341); a soma
  das classes do Carros, 69,8 min contra 69,5.
- **O mundo do jogo preso ao trocar de mundo na mesma sessão** (o `Rodovias.POR_MUNDO`, um mapa fraco pelo `ServerLevel` cujo valor lê o
  `ServerLevel`): o mesmo defeito do `IndustriasDoMundo`, mas no jogo, e o conserto pede a prova no jogo; vai ao integrador.
- **O `vaga_leve.sh`** ainda pede 6 GB para o executor do Carros (a tabela da memória); com o executor de 3 GB, pode pedir 3. O script é
  do integrador.
