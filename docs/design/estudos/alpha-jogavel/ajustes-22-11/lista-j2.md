# A lista da J2: os assentamentos 30% maiores, na área

atualizado: 26/11/2026
cobre: a 1ª tarefa da frente J2 da jogabilidade (o pedido `pedidos/J2.md`, a causa e os números no `escopo.md`, seção "G2"): o que muda no mapa dos povoados e em quem lê o raio, onde (as linhas do main `75f4226c`), e a prova de cada linha

> O padrão é o do pedido (o integrador; o dono pode mudar): a escala num construtor novo, os mesmos centros, só os discos crescem; as
> proporções aprovadas pelo raio de antes; o que cresce junto, com a densidade de hoje; o mundo novo, sem chave. O que está marcado
> **PROPOSTA do agente** é escolha desta frente, com o porquê.

## 0. A regra que separa os leitores do raio

O `Povoado` ganha o **raio sorteado** (o de antes da escala) ao lado do raio do disco. Cada leitor do raio cai numa de três classes,
conferidas no código (o grep de `.raio()` em todos os mods, 26/11/2026):

- **a geometria** (o disco, a borda, a folga até a borda, a grade das ruas, os sítios de fora que ficam a raio + folga): lê o raio do
  disco, o maior. Não muda nada no código; são ~300 leituras (o `Ferrovias`, o `Pistas`, as `Bases`, os `Presidios`, as `Industrias`,
  os `AterrosSanitarios`, as `Mineradoras`, a `QuedaNaMetropole`, o Carros, a decoração);
- **a proporção** (quem tem metrô, aeroporto, shopping, hospital, banco, a 2ª oficina): lê o raio sorteado. Assim a fração das cidades
  com cada coisa fica a de hoje;
- **a densidade** (as contas que hoje sobem com o raio: as explosões, os estabelecimentos, os quarteirões inteiros, os bloqueios, a
  sinalização, os caminhões; e a ruína): a conta de hoje pelo raio sorteado, vezes a escala da área do povoado.

No mundo de antes, o raio sorteado É o raio e a escala é 1: toda conta nova dá o número de hoje, bit a bit.

## 1. O que muda

| # | o que muda | onde (o main `75f4226c`) | a prova |
|---|---|---|---|
| 1 | **O `Povoado` com o raio sorteado:** o 6º componente `raioSorteado`; o construtor de 5 (o de hoje) põe o raio sorteado igual ao raio (as esquinas, os sítios, os testes sintéticos). O `toString` fica o de hoje quando os dois são iguais (a `FrotaSemAQuedaTest` imprime o povoado na linha da digital), e o `HashDeAntes` (que escreve os records por reflexão) deixa o componente de fora quando ele é o raio: sem isso, o texto de toda digital que passa por um povoado mudaria | `Povoados.java:33-39`; `HashDeAntes.java:95` (teste) | o `PovoadosEscaladosTest`: os povoados do construtor de hoje com o raio sorteado igual ao raio e o texto de antes; as 79 digitais iguais no trem |
| 2 | **A escala da área e a conta pela área**, no `Povoado`: `escalaDaArea()` (o raio² ÷ o raio sorteado²: 1 no mundo de antes, ~1,30 no do jogo) e `pelaArea(n, conta)` (n vezes a escala; a parte quebrada vira a chance de mais um, num dado só dela: o sal `SAL_DA_AREA = 0xA1FA_6100L` e o canal de cada conta do enum `Povoados.Densidade`, sem andar nenhum sorteio de antes). **PROPOSTA do agente:** o arredondamento pelo dado, e não o `Math.round`: a média fica exatamente 1,3 vez a de hoje (o `round` faria 1 → 1 na ruína de um prédio e 3 → 4 na vila, sem crescer nada ou crescendo 33%) | `Povoados.java:33-39` (novo) | o teste: escala 1 dá n sempre; na escala do jogo, a média de `pelaArea` nos 5.297 povoados da área fica a 3% de n × a escala, e a média da escala a 0,01 de 1,3 |
| 3 | **O construtor novo** `Povoados(sal, proibido, escalaDaArea)` e a fábrica `Povoados.doJogo(sal, proibido)` com `ESCALA_DO_JOGO = 1,3`; o de 2 argumentos é a escala 1, o mundo de antes (o dos testes e do `HashDeAntes`) | `Povoados.java:126-130` | o teste: o mesmo sal nos dois construtores dá os mesmos centros, sementes e rodovias |
| 4 | **O raio do disco depois do centro:** o `sortear` acha o raio e o centro como hoje (a margem pelo raio sorteado) e só no fim faz o disco = `round(raio × √1,3)`: a vila de 103 a 171, a metrópole de 433 a 593, a ruína de 16 a 39 | `Povoados.java:155-163` | o teste: cada povoado do mundo escalado tem o x, o z, a semente e o raio sorteado do de antes, e o disco = `round(sorteado × √1,3)`; as faixas 103-171, 433-593, 16-39 |
| 5 | **A vila perto da metrópole** pelo raio sorteado da metrópole: nenhuma vila some | `Povoados.java:212` | o teste: as mesmas vilas e metrópoles nos dois mundos (64 × 64 km); a menor folga vila-metrópole medida (o escopo: 182) e nenhuma sobreposta |
| 6 | **A ruína** continua a 60 de folga do disco de vila e de metrópole, agora o disco maior (a geometria). Algumas ruínas da beira somem (o escopo: ~1,7%) | `Povoados.java:226` (nada muda no código) | o teste: nenhuma ruína encosta num disco; a contagem contra a de antes (a queda medida) |
| 7 | **O jogo usa o mundo escalado:** o `SalDosPovoados` chama o `Povoados.doJogo`. A J1 lê por ele | `SalDosPovoados.java:26` | o teste lê a mesma fábrica; a rodada no jogo (`/dd povoados`) |
| 8 | **O metrô pelo raio sorteado:** o corte de 465 e as chances de 2 e 3 linhas; o `0,6 × raio` da 3ª linha e as pontas ficam no disco (a geometria). O `porteDoMetro(m)` novo, público, para as buscas do dev | `PlantaDoMetro.java:48, 493, 508-511` | o teste: a fração das metrópoles com o porte do metrô igual à de antes (~37%); as plantas de uma amostra com o metrô (as linhas cabem mais, nunca menos) |
| 9 | **O aeroporto pelo raio sorteado:** o 492 e o internacional a partir de 506 | `Aeroportos.java:340, 345` | o teste: a fração com aeroporto (~20%) e a de internacionais iguais às de antes; os sítios que acharam lugar (o risco 3 do escopo: a cerca a raio + 148 de cada vila maior) |
| 10 | **Os limiares da vila pelo raio sorteado:** o shopping a partir de 120 e o hospital a partir de 100 (no `estabelecimentos` e no `kitPlanejado`) | `PlantaDaVila.java:373, 484` | o teste: a fração de vilas com cada um no `kitPlanejado` igual nos dois mapas (desde a revisão de 28/11/2026: HOSPITAL 14,4% e SHOPPING 8,7%, afirmados; a contagem do raio sorteado ≥ o limiar chama-se elegibilidade) e as provas dirigidas por faixa de raio sorteado (o `osLimiaresDaVilaPeloRaioSorteado`) |
| 11 | **Os estabelecimentos grandes da vila pela área:** `pelaArea(1 + sorteado / 45)`, o mesmo número no `estabelecimentos` e no `kitPlanejado` (a vocação das vizinhas lê o planejado) | `PlantaDaVila.java:354, 481` | o teste: o planejado e o feito com o mesmo teto. Desde a revisão (28/11/2026): os n = 1 + sorteado/45 primeiros como antes; as vagas a mais pulam o HOSPITAL e o SHOPPING; a tentativa das vizinhas pelo kit da base. O kit médio 3,09 → 3,56 (a planta, 3,00 → 3,50) |
| 12 | **As explosões da vila pela área:** `pelaArea(2 + sorteado / 40)`; cada explosão com os dados de hoje e o raio do disco (fica ~14% mais longe do centro) | `PlantaDaVila.java:236` | o teste: a média por vila ~1,3 vez a de antes |
| 13 | **Os quarteirões inteiros da metrópole pela área:** `pelaArea(6 + sorteado / 60)` | `PlantaDaMetropole.java:699` | o teste: os quarteirões inteiros por metrópole (o contador `quarteiroesInteiros()`) de 12,58 para 16,17 (×1,285; o assert de 1,2 a 1,4): desde a revisão, só no mapa do jogo, 7 entradas no fim da ordem (a TORRE, o PARQUE, o ESTACIONAMENTO, o MERCADO, o GALPAO, a ESCOLA e o SHOPPING, que já se repetiam; o canal `dado(sm, 60 + j, 702)`); sem elas, a ordem de 19 saturava em ×1,08 |
| 14 | **As explosões da metrópole pela área:** `pelaArea(8 + sorteado / 25)` | `PlantaDaMetropole.java:312` | o teste: a média por metrópole ~1,3 vez a de antes |
| 15 | **A ruína pela área:** os prédios (`1 + dado × 3`, de 1 a 3) e as explosões (1 ou 2) com `pelaArea`. **PROPOSTA do agente:** as explosões da ruína entram junto (o pedido diz "as explosões"; sem elas, a ruína maior fica com o mesmo estrago espalhado). O prédio solto (`SOLTO`) fica um | `PlantaDaRuina.java:122, 161` | o teste: os prédios por ruína ~1,3 vez os de antes; a regra B2 (o declive) segue valendo (o teste da B2 roda) |
| 16 | **O banco e a 2ª oficina da vila pelo raio sorteado:** 115, 135 e 120 | `ComercioDaCidade.java:129-134` | o teste: as provas dirigidas (nenhum BANCO abaixo de 115, nenhum 2º banco abaixo de 135, nenhuma 2ª oficina abaixo de 120, na planta com o comércio das faixas; o `osLimiaresDaVilaPeloRaioSorteado`); a elegibilidade igual nos dois mapas |
| 17 | **Os bloqueios da metrópole pela área:** `pelaArea(1 + sorteado / 150)`. **PROPOSTA do agente:** o bloqueio da vila fica nos 25% de hoje (é um por vila, como a feira, o banco e a oficina; subir a chance tiraria barricadas, que só nascem na vila sem bloqueio) | `Bloqueios.java:172` (a vila, `:182`, não muda) | o teste: os bloqueios por metrópole contra os de antes |
| 18 | **As estações dos compartilhados pela área:** o alvo de hoje (de 6 a 9, o raio/60) vezes a escala (de ~8 a ~12) | `Sinalizacao.java:1207` | o teste: as postas por metrópole de 6,83 para 8,67 (×1,268, limitadas pelo espaço; o `PlantasEscaladasTest`) |
| 19 | **O caminhão de lixo da vila pela área:** o λ da vila (0,10, a conta "metros de rua ÷ 50 km") vezes a escala. O da metrópole já é pela área (o raio² ÷ 460²): nada muda nele | `NaColeta.java:111-112` | o medidor (o caminhão por 10 km, a catraca de 0,8) |
| 20 | **As buscas do dev pelo raio sorteado:** o metrô (`IrNoMetro`), a queda na metrópole (`IrNaQuedaDaMetropole`: o "metro" do JSON e as mensagens) e o `metropolesNoRaio` (`IrNaCidade`, também usado pelo `IrNaDecoracaoDeFora`), pelo `porteDoMetro` | `IrNoMetro.java:105, 345`; `IrNaQuedaDaMetropole.java:330, 740, 1287`; `IrNaCidade.java:166` | o build do dev (a vaga leve) |
| 21 | **O medidor no mundo do jogo:** o `VariedadeTest` mede as caminhadas pelo `mundoDoJogo`: o mapa do jogo com a chave `-Dvariedade=jogo` ou `cheia-jogo`. O build mede o mapa do jogo por padrão (a decisão do integrador de 28/11/2026, depois do ponto seguro de 27/11, quando o build mediu o mapa de antes); o mapa de antes, à mão, com `-Dvariedade=antes` ou `cheia-antes`. O `mundo(sal)` de hoje fica para as buscas (os `*NasBuscasTest`). Os dois mapas do mesmo sal nunca na mesma classe de teste (as mesmas sementes nos mapas estáticos do Carros e da decoração) | `VariedadeTest.java:80-83, 101-110` | a pequena na vaga leve; a cheia (`-Dvariedade=cheia`); a catraca que estourar vai ao integrador com o número, sem afrouxar |

Não mudam (o pedido, 3.6): as células e as chances (`Povoados.java:96-101`); as rodovias de centro a centro; os vulcões; as faixas do
`sortear`; os sítios de fora e o estabelecimento solto; a regra B2; a `Construcao`, o `Rodovias` (o teto de 4.000 desenhos fica acima dos
~1.460 prédios da metrópole maior) e a `ChaveDaQuedaNaMetropole` (sem chave do mundo).

## 2. As provas

| prova | onde | o que confere |
|---|---|---|
| a classe nova do mundo escalado | `mods/ruinas/src/test/java/com/devilsden/ruinas/povoado/PovoadosEscaladosTest.java` | (a) os mesmos centros, sementes e rodovias do mundo de antes; (b) as contagens (vilas, metrópoles, ruínas) e as folgas mínimas (vila-vila, vila-metrópole, ruína-povoado), nenhuma sobreposição; (c) toda vila com estrada (a mesma regra do `PovoadosTest`); (d) a fração com o porte do metrô (~37%) e com aeroporto (~20%, metade internacional), iguais às de antes; (e) `pelaArea` e `escalaDaArea`; (f) a digital nova do mundo escalado (os povoados de 64 × 64 km), conferida pelo teste |
| as plantas no mundo escalado | o mesmo teste (ou um irmão, no relevo de mentira) | os prédios, as explosões, os estabelecimentos, os quarteirões inteiros e os bloqueios por povoado, antes e depois; nenhum prédio fora do disco |
| os sítios de fora | o mesmo teste, no mundo do medidor (o `Rodovias` inteiro, 98 × 98 km) | as frações de metrópoles com aeroporto, indústria, base, presídio, aterro e mina, antes e depois; a "metrópole sem aeroporto" (o risco 3) |
| o construtor de hoje igual ao de antes | o trem | as 79 digitais iguais (nenhum teste das digitais usa o construtor novo) |
| o medidor | `VariedadeTest` (a pequena na vaga leve; a cheia) | as caminhadas no mundo escalado; as catracas e as faixas |
| a rodada no jogo | um roteiro novo em `mods/dev/roteiros/`, num mundo NOVO | o `/dd povoados` e uma vila e uma metrópole de perto, de cima e da rua, ANTES (o main) e DEPOIS (o ramo); o tempo da 1ª visita a uma metrópole (o de 06/10/2026: 5,4 s) |
| a prancha | `prancha_fotos.py` | ANTES e DEPOIS, a mesma vila e a mesma metrópole |

## 3. As digitais

Nenhuma das 79 muda, por construção: todos os testes das digitais usam o `new Povoados(sal, proibido)` de hoje, e no mundo de antes toda
conta nova dá o número de hoje. Nasce uma digital nova, a do mundo escalado (a linha `[medida]` do `PovoadosEscaladosTest`).

## 4. Os docs

- `docs/arquitetura/08-cidades-e-estradas.md` (costura com a J1): os números dos povoados, a regra dos três leitores, o medido no mundo
  escalado e o save velho (a emenda fica na divisa dos chunks já gerados, onde ela passar, também no miolo: a cidade gerada pela metade sai com a outra metade de outra planta, com prédios e crateras cortados (o tipo dos lotes pela distância ÷ o disco, os estabelecimentos e as explosões pela área, as fachadas); os sítios de fora (o aeroporto, a base, o presídio, o aterro, a mina) também andam com o disco, e os bloqueios militares que a regra da J2 tira somem só nos chunks novos. Nada de chave do mundo: use um mundo novo);
- o 10 (a ferrovia), o 11 (o metrô), o 12 (os aeroportos), o 15 a 20: só onde citam o raio;
- o `05-ferramentas-de-teste.md` (costura com a J1): o `PovoadosEscaladosTest` e o medidor no mundo do jogo;
- a rota nova guardada (`docs/design/estudos/rota-nova/levantamento-povoados-e-escala.md`): só a nota dos números que mudam.

## 5. A parada de 27/11/2026: o medidor no mundo do jogo

> ⚑ O pedido (5) e o pedido ao subagente: "a catraca que estourar volta ao integrador com o número, sem afrouxar calado". O ponto seguro
> é o commit do ramo em que o build mede o MAPA DE ANTES (`VariedadeTest`, sem chave: os 4 testes passam, os bloqueios militares em 2); o
> mapa do jogo vai à mão (`-Dvariedade=jogo` ou `cheia-jogo`). Nada foi afrouxado. Falta: a rodada no jogo, a prancha e o tempo da 1ª visita.

A cheia (60 caminhadas, os mundos 11 e 22, 27/11/2026): no MAPA DE ANTES, as 124 checagens passam (o código de hoje); no MAPA DO JOGO,
16 de 126 furam. A pequena (o build) no mapa do jogo fura só a 2ª linha.

| tipo | a checagem | o mapa de antes | o mapa do jogo | o limite |
|---|---|---|---|---|
| duro | fachadas iguais fora de casa e sobrado (pior caminhada) | 0 | 1 | ≤ 0 |
| duro | bloqueios militares a até 512 (pior caminhada) | 2 | 3 | ≤ 2 |
| catraca | o arranjo do posto: repetições por caminhada | 0,583 | 0,633 | ≤ 0,600 |
| catraca | a silhueta repetida ÷ vista: a oficina | 0,615 | 0,644 | ≤ 0,640 |
| catraca | a silhueta repetida ÷ vista: o galpão | 0,518 | 0,590 | ≤ 0,540 |
| catraca | a silhueta repetida ÷ vista: a loja | 0,371 | 0,402 | ≤ 0,390 |
| catraca | a silhueta repetida ÷ vista: a conveniência | 0,247 | 0,283 | ≤ 0,270 |
| catraca | a silhueta repetida ÷ vista: a farmácia | 0,222 | 0,256 | ≤ 0,240 |
| catraca | a silhueta repetida ÷ vista: a torre | 0,814 | 0,840 | ≤ 0,830 |
| catraca | o veículo gêmeo: repetidos ÷ vistos | 0,122 | 0,133 | ≤ 0,130 |
| correção | os bloqueios militares com acampamento | 1 | 0,778 | 0,8 a 1 |
| catraca | a bicicleta em cima: por caminhada | 0,333 | 0,367 | ≤ 0,340 |
| catraca | o caminhão de lixo: por caminhada | 0,567 | 0,617 | ≤ 0,567 |
| teto | o corrimão de parede no corredor do hospital (o item da parte 3 no ambiente dele, e o mais comum) | abaixo do teto | 0,707 | ≤ 0,672 |
| catraca | o bota-fora: por caminhada | 0,383 | 0,417 | ≤ 0,400 |

## 6. A decisão do integrador (28/11/2026) e o que ela fez

- **As catracas por caminhada, a opção (a):** as catracas por caminhada subiram ao medido no mapa do jogo (antes → depois): o arranjo do posto 0,60 → 0,633; as silhuetas
  repetidas ÷ vista da oficina 0,64 → 0,644, do galpão 0,54 → 0,590, da loja 0,39 → 0,402, da conveniência 0,27 → 0,283, da farmácia
  0,24 → 0,256 e da torre 0,83 → 0,840; o veículo gêmeo 0,13 → 0,133; a bicicleta em cima 0,34 → 0,367; o caminhão de lixo 0,567 →
  0,617; o bota-fora 0,40 → 0,417. O porquê: a caminhada de 10 km passa mais tempo dentro da cidade (o que se conta por caminhada sobe) e
  vê mais prédios (a repetição ÷ vista sobe). Seguem catracas: quem melhorar aperta (o `Relatorio`: o `SILHUETAS_DA_J2`, o `CAMINHOES_POR_CAMINHADA`, o
  `BOTA_FORA_POR_CAMINHADA` e os tetos do posto, do gêmeo e da bicicleta; a regra do dono "o número medido no jogo vale", 01/11/2026).
- **Os dois duros, a opção (c), sem afrouxar** (a sub-frente J2-duros): os bloqueios militares (no mapa do jogo, em duas rodovias seguidas, no
  máximo 2 a até 512; o que faria o 3º não nasce, e a base fica sem o do acesso) voltam a 2; a fachada igual não se repete à vista (o
  `FachadasDaJ2`, no fim do `PlantaDaVila.de` e do `PlantaDaMetropole.de`), mas a cheia segue com 1: os dois esqueletos de duas vilas a ~4,5
  km, que só a caminhada de 10 km junta (vai ao integrador).
- **O corrimão do corredor do hospital** não define o cômodo (fora do `Relatorio.DEFINEM`): o teto é o de 60%, então era defeito. Desceu de
  65% para 55% (`Saude4S`); a `RegraDaJ2` da decoração guarda as digitais de antes (o `Frente4DTest` e o `NadaDentroDeNadaTest`, que
  mudavam na HOSPITAL, rodam nela e passam).
- **A cheia final no mapa do jogo** (28/11/2026): fura só a fachada (1) e a correção dos bloqueios com acampamento (0,778; a faixa 0,8 a 1:
  o acampamento cai no chão torto mais longe da cidade; a regra dos bloqueios não a alcança). As duas foram ao integrador.
- **A fachada, a opção (C) do integrador (28/11/2026):** no mapa do jogo, o duro da fachada igual fora de casa e sobrado vai a ≤ 1 por
  caminhada; no mapa de antes, segue ≤ 0 (o `Relatorio.duros(r, veiculos, mapaDoJogo)`). O porquê: o par que sobra são dois esqueletos
  de duas vilas a ~4,5 km uma da outra (o mundo 22, a caminhada 23), que nunca estão à vista ao mesmo tempo; a regra "não se repete à
  vista" (o `FachadasDaJ2`, a até 320) vale. O limite segue duro: uma caminhada com 2 fura. ⚑ A pergunta vai ao dono, sem travar nada; o
  padrão é aceitar. Se ele quiser zero também entre vilas vizinhas, a saída é a (A): a regra para as cidades a até 2 saltos de rodovia.
  A estimativa dela: ~6 a 10 M eq (~1 ponto da semanal: a regra com a vizinhança, os testes e duas cheias) e, no jogo, ~300 ms a mais na
  1ª visita de uma vila vizinha de metrópole (a planta crua da metrópole; entre duas vilas, ~10 a 30 ms), guardados depois.
- **Os bloqueios com acampamento, a opção (B) do integrador (28/11/2026; a regra do dono "o número medido no jogo vale", 01/11/2026):** no
  mapa do jogo, a faixa da correção vai de 0,8 a 1 para 0,77 a 1 (o medido, 0,778: 14 de 18 bloqueios perto do caminho); no mapa de
  antes, fica (0,8 a 1; 0,88 medido). O porquê: o acampamento é recusado no chão torto, e o chão é mais torto mais longe da cidade, onde
  os bloqueios ficam com o disco maior: no mundo inteiro, ele sai em 80% das entradas e 71% das bases no mapa do jogo, contra 88% e 83%
  no de antes. É anotação, não pergunta ao dono.

O porquê (a conta, não a medida): a caminhada de 10 km passa mais tempo dentro de cidade (o risco 2 do escopo G2), então o que se conta
POR CAMINHADA sobe (o caminhão, a bicicleta, o bota-fora, o posto) e o que se conta como REPETIÇÃO ÷ VISTA sobe com mais prédios vistos
(as silhuetas, o gêmeo, as fachadas). Os bloqueios militares: no mundo 11, as bases que acham lugar sobem de 17 para 20 (o
`SitiosNoMundoEscaladoTest`), e cada base tem o bloqueio do acesso; os da entrada andam para fora com a borda.

## 7. A rodada no jogo

- a rodada no jogo (28/11/2026, a 2ª, com as câmeras da revisão: o `dd ir` põe a câmera em X, Z sem recuo; o roteiro `ajuste-j2-povoados`, a semente do dono, mundo novo; ANTES o main `75f4226c`, DEPOIS o ramo): o `dd povoados` de 16 × 16 km em volta do spawn, antes → depois: 4 → 4 metrópoles, 39 → 39 vilas, 270 → 266 ruínas, 115,0 → 115,0 km de rodovia, o maior vazio 1411 → 1411 blocos; a 1ª visita à metrópole M1 (o `dd metropole ir rotatoria 0 cima 0 6`) parou o servidor 11,5 s antes e 14,5 s depois (a linha "Can't keep up"; uma medida de cada lado, com a máquina dividida; a 1ª rodada deu 12,9 e 11,9 s; o de 06/10/2026 era 5,4 s); a prancha `docs/design/estudos/alpha-jogavel/ajustes-22-11/j2-povoados-antes-depois.jpg`.
- A prancha (a 2ª rodada, as câmeras da revisão): na rua da vila A a câmera fica em r ≈ 156, dentro do disco de 160 e fora do de 140, olhando o centro; a vila de cima, a 60 do chão, ~200 ao sul; a franja da metrópole M1, a câmera em r 620, ~170 ao sul do r 450. A 1ª rodada (as câmeras que supunham o recuo) foi trocada por esta.
## 8. A revisão independente (wf_8c44b2d5-ccd, sobre o c7702b8c, 28/11/2026)

Nenhum alto. Os consertos (a sub-frente J2-revisão, o commit `18b26641`, e a J2), na ordem do integrador:

- **1, a vila:** a proporção de vilas com HOSPITAL (14,4%) e SHOPPING (8,7%) no `kitPlanejado` das 4.089 vilas fica a de antes nos dois
  mapas. ⚑ Decisão do integrador: os tipos sem limiar crescem com a área (o pedido 3.4 só fixa os tipos com limiar): a igreja
  66,4 → 74,3%, a escola 68,9 → 75,7%, a delegacia 36,7 → 46,5%, os bombeiros 11,5 → 23,6%, o galpão 13,2 → 23,7%, o mercado 89,2 → 89,2%.
- **2, a metrópole:** os quarteirões inteiros ×1,285 (a linha 13); as estações dos compartilhados ×1,268 (a linha 18).
- **3, as digitais da decoração:** a regra de antes da J2 também no `Frente3DTest` e no `Frente4STest` (as linhas "com a 3D/4S: HOSPITAL"
  seguem em 0x5A0162E980ACF380L).
- **4, as provas dirigidas** (o `PlantasEscaladasTest.osLimiaresDaVilaPeloRaioSorteado`): 1.446 vilas no kit e 160 plantas nas faixas (o
  hospital de 90 a 99: 224 e 38; o banco de 101 a 114: 325 e 51; o shopping e a 2ª oficina de 106 a 119: 361 e 56; o 2º banco de 119 a
  134: 426 e 57); nenhum abaixo do limiar.
- **6, a vila sobre a metrópole:** num mapa de 2.000 × 2.000 células de vila (5,6 s), o mapa do jogo tinha 2 pares sobrepostos (o pior
  −20,1); a vila agora é aparada a 16 do disco da metrópole (`Povoados.aparada`): 5 vilas aparadas, o menor disco 84, a menor folga 16,1;
  nenhuma vila some.
- **7, as buscas:** `Povoados.MAIOR_DISCO` = 593; o `Ferrovias.ALCANCE_DO_PAR` 3.368 → 3.441 (o alcance da linha 11.560 → 11.633) e o
  `Pistas.ALCANCE_DA_BUSCA` 1.773; o mapa de antes e as digitais iguais.
- **8, a fachada nas metrópoles com queda:** a regra roda antes do plano da queda (e, depois do comércio, só nos prédios trocados): 15
  metrópoles com queda, 0 pares.
- **9, a vista pela polilinha:** os mesmos 207 bloqueios à vista nas 3.663 consultas; os montados, das metrópoles 623 → 559 e das bases
  70 → 53. O custo cai na geração do mundo, não no tique.
- **14, a vila no morro (o risco 4):** a fração de prédios com corte ou aterro acima de 4 (a régua da B2) no relevo: 17,9% antes, 18,7% no
  miolo e 23,0% no anel novo; no morro, 37,5%, 38,1% e 40,8%. O anel novo sobe ~5 pontos no relevo: vai ao integrador.
- **15, a energia e a ferrovia** (o mundo 11, antes → no jogo): as subestações das metrópoles 95 → 96 de 97, as das vilas 859 → 859 de
  864, as linhas de transmissão 397 → 396 de 402; os ramais 30 → 25 (−17%) e as estações das vilas 19 → 15 (−21%): caem como o aterro.
- **11, os sítios de fora** (o mundo 11, o `SitiosNoMundoEscaladoTest`): o aterro 40 → 32, o presídio 48 → 42, a mina 38 → 37, a pista de
  terra 85 → 81, a base 17 → 20. É o risco 3 do escopo; as faixas do censo do medidor passam (o aterro, 0,27 por círculo de 5 km).
- **A catraca do galpão (o porquê corrigido):** as vilas com galpão crescem ×1,8 (13,2 → 23,7%) e a metrópole ganha o 3º galpão de quarteirão (17 de 150 metrópoles) e o 2º fica mais comum (59 → 71 de 150); a escola e o mercado também estão nas 7 entradas novas, junto da subida das duas catracas deles: a silhueta repetida sobe por isso, além da caminhada dentro da cidade.
- **As 6 catracas da cheia depois dos consertos** subiram ao medido (a decisão a): as silhuetas da oficina 0,644 → 0,648, do galpão
  0,590 → 0,614, da escola 0,182 → 0,195 e do mercado 0,125 → 0,132 (as duas do dono, 25/10/2026, pelo medido), a bicicleta em cima
  0,367 → 0,383 e o bota-fora 0,417 → 0,467.

## 9. A reverificação (wf_a65d1e75-589, sobre o 1611c746, 28/11/2026)

- **A 1R no mapa do jogo:** a tentativa segue pelo kit da base (o hospital e o shopping exatos); nas vagas a mais, a última pula o tipo que
  completaria o kit igual ao de uma vizinha de prioridade maior (`PlantaDaVila.planejadoEmOrdem` e `kitsDasVizinhas`), e a planta segue o
  planejado em ordem, cortado pelos quarteirões livres. A prova da 1R (`PlantaDaVilaTest.aVocacaoNoMapaDoJogo`, ≤ 1%) roda também no mapa
  do jogo, e o `PlantasEscaladasTest` afirma a planta igual ao planejado.
- **A mistura dos prédios grandes da vila:** o total dos estabelecimentos grandes da vila cresce ×1,15 a ×1,19 (o medido; não ×1,3: as vagas a mais pulam o hospital e o shopping, e as chances cortam), e a mistura muda (os bombeiros e o galpão quase dobram). ⚑ Vai ao dono pelo integrador, com o padrão (A), deixar assim; até ele responder, a catraca no total (o `PlantasEscaladasTest`, ≥ ×1,15) não deixa o número cair calado.
- **As catracas do dono (a escola e o mercado):** 0,195 e 0,132 valem até a resposta do dono (o padrão: aceitar); a subida veio dos
  consertos da revisão (o kit da vila e as 7 entradas da metrópole), sem passar antes pelo integrador. O rastro "o dono, 25/10/2026" voltou
  ao `Relatorio` (as de antes: 0,182 e 0,125).
- **A 1ª visita:** a 1ª visita custa mais na metrópole maior: 11,5 → 14,5 s (+26%) na 2ª rodada, que bate com a conta da planta da metrópole no teste (+35%, de 218 para 295 ms; com o gancho da fachada, de 159 para 313 ms) e com a sonda da reverificação; a 1ª rodada (12,9 → 11,9 s) teve a máquina dividida com as outras frentes.
- **As vilas aparadas:** a vila aparada pode ficar MENOR que no mapa de antes: até 0,53 da área (10 das 23 aparadas nos 5 sais da reverificação; no sal do teste, o disco 84 contra o sorteado 106, com 33 prédios contra 59); é ~1 vila em 1,3 milhão (a colada numa metrópole). ⚑ Vai ao dono com o padrão: a vila aparada, sem sobreposição e sem sumir.
- **O metrô:** as 7 entradas a mais entram antes do `PlantaDoMetro.de` e tiram estações e acessos do metrô (a reverificação: 4 estações e
  16 acessos em 150 metrópoles); a 2ª passada depois do metrô não coube no custo desta rodada. O `PlantasEscaladasTest` imprime as estações
  e os acessos, antes e no jogo.
- **As digitais:** as de antes ficam as do trem (a base `digitais-67cfca17`), com as linhas HOSPITAL da decoração na regra de antes da
  J2 (o `Frente3DTest`, o `Frente4STest`, o `Frente4DTest` e o `NadaDentroDeNadaTest`); a nova é a do mundo escalado. O "79" e o "por
  construção" da §3 valem para as do mapa de antes, menos essas linhas HOSPITAL.
- **O corrimão do jogo:** o `Frente4STest.oCorrimaoDaJ2NoJogo` liga a regra do jogo (55%) e confere a fração e as variantes.
- **O que ficou para depois** (baixos de texto da reverificação, fora do custo da rodada; o integrador, 28/11/2026):
  - a 2ª passada do metrô (as 7 entradas depois do `PlantaDoMetro.de`), se o dono quiser o metrô igual ao de antes;
  - o corpo do doc 10 com os números de antes (520, 3.368 e 11.560) e as notas da J2 depois do rodapé nos docs 10, 16 e 18;
  - o "voltam a 2" dos bloqueios militares sem a ressalva da regra da J2;
  - o texto do `BasesDoMundo:500`, o doc 16:26 e o número da 1ª consulta no doc 16;
  - o doc 09 (a linha que a revisão pediu).
