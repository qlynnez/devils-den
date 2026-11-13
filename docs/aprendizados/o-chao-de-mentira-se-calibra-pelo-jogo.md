---
title: O chão de mentira dos testes se calibra pelo jogo, senão a medida mede o chão e não a regra
atualizado: 12/11/2026
forca: FORTE
tema: jogo
responde: "no teste dava certo e no jogo não" · "quantos cabem no chão?" · "o lote cabe no terreno?" · "vamos medir a regra num mundo de mentira" · "quantas quedas de avião acham lugar?" · "a base que o teste achou não está no jogo" · "para onde o roteiro manda a câmera?" · "a busca do /dd travou o jogo"
---

## A regra
Toda regra que depende do relevo (o lote cabe no chão cru, o desnível até o piso, a subida, o vão da ponte) mede o CHÃO quando
roda num chão de mentira: se ele for suave, a regra passa sempre. Antes de confiar numa medida dessas:
1. medir no jogo uma contagem que o relevo decide (o `/dd ferrovia carga`, o desvio do chão cru do `/dd aeroporto contar`);
2. calibrar o chão de mentira para dar a mesma ordem nessa contagem (as oitavas, a rugosidade, os picos);
3. deixar um teste que FALHE se o chão ficar suave de novo (a regra antiga no chão calibrado tem de dar o que o jogo deu).
**A contagem do jogo é a referência**; o chão de mentira é só um modelo dela.

## O que foi medido
07/10/2026 (a terraplenagem do terminal, [[../arquitetura/10-a-ferrovia]]):
- **No teste**, num chão ondulado de ±3 a cada ~60 blocos, a fila de galpões (que parava no primeiro lote cujo chão cru passava de
  4 do piso) dava **4,67 galpões por terminal e 2 de 145 terminais sem galpão**;
- **no jogo** (o mundo teste_m4j, semente 20261003, 7 centros), a mesma regra deu **1,0 galpão por terminal e 12 de 19 sem
  galpão**: quase não havia trem nem máquina (a proporção do dono é por galpão);
- **o chão de relevo** (o RelevoDeMentira: 7 oitavas de 2.048 a 32 blocos, a rugosidade de 6.000 e os picos), calibrado pelo desvio
  dos aeroportos do jogo (médias 3,8 e 10,7 entre o p10 3,5 e o p90 18,3 daqui) e pela regra antiga, deu **0,88 e 99 de 145 sem
  galpão**, a ordem do jogo. Só nele a correção (a terraplenagem) pôde ser medida: 9 de 145 sem galpão, todos num desnível de
  verdade;
- o que pesou foram as **oitavas curtas** (de 256 a 32 blocos): com amplitudes de 7 a 1,5, o desvio dos aeroportos já batia, mas a
  regra antiga deixava só 41% sem galpão (3 mundos); com 14 a 4,5, 65% (68% nos 5 mundos do teste).

09/10/2026 (as quedas de avião fora dos aeroportos, [[../arquitetura/12-os-aeroportos]]; a mesma armadilha, outra regra):
- **No teste**, no chão suave do FerroviasTest, a regra do chão das quedas (o corredor inteiro variando até 8 numa grade de 16) achava
  lugar para **100%** das quedas, de todo porte;
- **no jogo** (o mundo teste_m4s, a semente 20261003), a mesma regra deu **3 de 8** achadas (5 sem lugar, 63%), 34 de 57 lugares
  recusados pelo chão, e as achadas (as 3 e as 4 das buscas a até 32.000) eram todas de teco-teco: os corredores de 100 a 450 blocos dos
  jatos quase nunca são planos no relevo de verdade;
- **no chão de relevo** (o RelevoDeMentira, sem mexer na calibração de 07/10/2026), a regra antiga nos mundos de teste deixou **39 de 63
  sem lugar (62%)**, a ordem do jogo, o chão recusou 181 de 356 lugares (51%; no jogo, 34 de 57, 60%), e os jatos acharam lugar em 21%
  a 40%. Só nele a correção (a regra dos assentos: só o assento do destroço principal plano) pôde ser medida: 97% no ermo e 91% na
  aproximação, todo porte a 88% ou mais (depois da revisão do mesmo dia, com o corte e o aterro conferidos em cada coluna:
  [[o-canto-da-celula-e-o-teto-da-coluna]]). O teste de calibração das quedas é o `oChaoDasQuedasEDoJogo` do QuedasDoMundoTest (a regra
  antiga no chão dos testes dá a ordem do jogo; no suave, não), e o mod Carros lê o mesmo chão (o testImplementation das classes de
  teste das Ruínas);
- ⛑ a revisão do mesmo dia: a parte do chão nos lugares recusados era conferida no mundo vazio, onde só o chão e a planta do aeroporto
  recusam (1.404 de 1.466, 96%, em qualquer chão que reprove algo): a conferência quase não falhava. Uma contagem do jogo se compara
  num mundo de teste que tem as mesmas coisas que recusam no jogo (os povoados, as rodovias, os vulcões); agora ela é conferida nos
  mundos de teste, numa faixa de 3 desvios do jogo (de 40% a 79%), e o mundo suave sai dela.

30/10/2026 (as bases por fora, a frente 2B da onda 2 da decoração 3, [[../arquitetura/16-as-bases-militares]] e
[[../arquitetura/05-ferramentas-de-teste]], "A frente 2B"; a mesma armadilha, agora no LUGAR):
- **No teste**, o `CampanhaNasBuscasTest` (o chão de relevo, o sal do jogo, a semente 20261003) achava cada alvo do roteiro de fotos a
  até 64.000 da metrópole das rodadas, nas 34 bases e nos 110 bloqueios da conta;
- **no jogo**, o sítio e o porte de cada base medem o chão de verdade, e as bases são outras: o posto da metrópole das rodadas fica a
  ~260 de onde a conta o põe; a metrópole (-2385, -8151) tem a base aérea na conta e o posto no jogo; a sala de rádio mais perto fica a
  ~25.600 e a barraca grande inteira, a ~57.800. A barraca hospital, o mastro partido e as quedas de lado e capotada não estão a até
  64.000 no jogo (na conta, 1 hospital e 1 capotada no círculo);
- **a 1ª rodada de fotos** buscou no jogo e esperou pouco: a varredura de 64.000 levou 6,5 min (as plantas das bases no chão de
  verdade), e a câmera fotografou antes de chegar. As rodadas seguintes foram aos pontos que o jogo achou, com o `/dd ir` em cada um.

31/10/2026 (a saúde e os interiores da base, a frente 2S da onda 2, [[../arquitetura/14-a-decoracao]] e
[[../arquitetura/05-ferramentas-de-teste]], "A frente 2S"; agora nos PRÉDIOS da cidade):
- **No teste**, o `Saude2SNasBuscasTest` achava o hospital de cada setor e as cenas raras perto da metrópole das rodadas;
- **no jogo**, o hospital da metrópole sai ~35 blocos deslocado do da conta e com outros setores; a capela, o corredor lotado e o foco
  caído mais perto ficam a 18 a 21 km;
- **a busca do jogo cresce com a área:** a 16.000 blocos leva ~1 min 40 s, a 32.000 ~6 min, e a de 64.000 travou o servidor por mais de 6
  min na 1ª rodada. Cada busca ganhou o seu limite: o hospital a até 16.000, as cenas raras a até 32.000, a base a até 64.000.
- **a busca andava com a câmera** (a frente 2A, no mesmo dia): o `/dd` buscava a partir de onde a câmera estava, e o kit de prontidão saiu
  a 5.000 blocos da garagem; a origem fixa (`/dd publicos2a origem`) resolveu. Os riscos da delegacia, a 125 blocos na conta, estavam a
  5.500 no jogo.
- **a mina do jogo tem outra forma** (a frente 3O, no mesmo dia): a cava é de poço no jogo onde a conta a faz de encosta, ou o contrário,
  e a busca do jogo a até 32.000 não achou três variantes que a amostra do teste tem (a peneira de reserva, a torre desabada, a placa de
  EPIs da oficina).
- **a busca da mina guarda a conta** (a frente 3C, no mesmo dia): a busca da mina a 32.000 blocos sem a conta guardada travou o servidor
  por 5,7 min; com a conta guardada, leva 15 s.
- **06/11/2026, a frente 4C (o erro repetido):** a regra já dizia que o roteiro vai aos pontos que o jogo achou, e a 4C mandou as
  fotos ao ponto do teste. Do ponto do `Veiculos4CNasBuscasTest`, o `/dd veiculos4c perto` não achou no jogo o jipe carregado, os
  helicópteros, a pá do rotor e o reboque engatado a até 12.000 blocos, nem a picape de comando a 3.000 (6 fotos erradas). A passada
  do `/dd veiculos4c onde` (só o registro) achou a picape a 11.206 (no teste, 4.676), o jipe carregado a 13.858 e o helicóptero
  amarrado a 25.712 (no teste, ~4.400; a busca levou 877 s). A base perto e a cidade longe batem nos dois: o blindado e o shelter a
  ~700, o auto-tanque a 9.863.
- **10/11/2026, a frente 4A (a base do jogo não é a do teste):** a base que o teste achava a ~4.400 blocos, com a torre, o console e a
  central de rádio, não existe no jogo. No jogo, o console da sala de rádio saiu a 44.431 e a central a 47.056, e a torre da base,
  nenhuma a até 48.000: a foto dela é a da vitrine. O aeroporto caiu onde o teste diz (o medidor a 28.310, o macaco a 13.049); a
  indústria nem sempre (o reator a 11.677 no jogo e a 14.893 no teste: o distrito mais perto é outro).

## Como usar
- Medida nova que depende do relevo: rodar no chão de relevo (`MundoDaFerrovia.relevo`, ou o RelevoDeMentira direto), nunca só no
  ondulado; e dizer no documento de que chão saiu o número.
- Antes de propor uma regra de "cabe no terreno", procurar a contagem do jogo que a confere, e pedir ao integrador uma se não houver.
- Os testes de calibração (o `oChaoDeRelevoEDoJogo` do PlantaDoTerminalTest e o `oChaoDasQuedasEDoJogo` do QuedasDoMundoTest) ficam:
  se alguém suavizar o chão, eles falham.
- Roteiro de fotos de coisa cujo lugar depende do chão (o sítio, o porte, a queda): o teste prova o alcance da busca, não o lugar.
  Rode a busca uma vez no jogo, guarde os pontos que ele achou e mande o roteiro a eles (o `/dd ir`); a varredura longa leva minutos no
  jogo, e a câmera espera por ela. A frequência da conta e a do mundo são números diferentes: diga de que chão saiu cada uma.
- Limite cada busca do `/dd` pelo alvo (o comum perto, o raro mais longe): a varredura cresce com a área e trava o jogo. Isso vale também
  para os prédios da cidade, que saem deslocados no jogo. E a busca parte de uma origem fixa, não de onde a câmera está.
- A regra que muda pela medida do jogo guarda a regra antiga no código (um `Regra` com as duas, como o PlantaDoTerminal e a
  QuedasDoMundo): é ela que confere a calibração.

## Os limites
- Uma semente e poucos lugares no jogo (19 terminais, 2 aeroportos): a calibração acerta a ordem, não a casa decimal.
- O chão de mentira não tem as crateras nem as ravinas (o chão cru do gerador também não: elas vêm depois); a obra no mundo lê o
  chão de verdade.
- A calibração vale para a contagem que a calibrou. O relevo foi calibrado pelo desvio dos aeroportos e pelas contagens de lugar, e é
  liso abaixo da oitava de 32: o campo das quedas sem teto dava nele até 3, e no jogo cortou 14 (09/10/2026,
  [[o-canto-da-celula-e-o-teto-da-coluna]]). Medida nova no relevo de poucos blocos (uma crista entre os nós de 16, um dente de serra):
  o caso do jogo vira um teste de mentira próprio, e não se confia no relevo.

## De onde veio
`mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/RelevoDeMentira.java` · o PlantaDoTerminalTest · os JSON do
`/dd ferrovia carga` em `saida/m4a1b_carga/` e `saida/m4a1b_procura_*/` · [[../arquitetura/10-a-ferrovia]], "A terraplenagem do
terminal" · o que o chão de relevo mostrou depois, nas divisas da obra: [[a-obra-nova-nao-acorda-o-limiar-pela-metade]] · as quedas de
avião (09/10/2026): o QuedasDoMundoTest e o QuedasTest no relevo, o `/dd aviao contar` e o `/dd aviao quedas`,
[[../arquitetura/12-os-aeroportos]], "Medido no jogo" e "O que o dono decide" · a lição vizinha, do teto de cada coluna (o chão cru em
células de 4): [[o-canto-da-celula-e-o-teto-da-coluna]] · as bases por fora (30/10/2026): o `CampanhaNasBuscasTest` e o
`/dd campanha`, [[../arquitetura/05-ferramentas-de-teste]] ("A frente 2B") · a saúde (31/10/2026): o `Saude2SNasBuscasTest` e o `/dd saude2s` ("A frente 2S") · a lição irmã, da colocação: [[a-conta-nao-e-o-mundo]]
