---
title: O chão de mentira dos testes se calibra pelo jogo, senão a medida mede o chão e não a regra
atualizado: 07/10/2026
forca: FORTE
tema: jogo
responde: "no teste dava certo e no jogo não" · "quantos cabem no chão?" · "o lote cabe no terreno?" · "vamos medir a regra num mundo de mentira"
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

## Como usar
- Medida nova que depende do relevo: rodar no chão de relevo (`MundoDaFerrovia.relevo`, ou o RelevoDeMentira direto), nunca só no
  ondulado; e dizer no documento de que chão saiu o número.
- Antes de propor uma regra de "cabe no terreno", procurar a contagem do jogo que a confere, e pedir ao integrador uma se não houver.
- O teste de calibração (o `oChaoDeRelevoEDoJogo` do PlantaDoTerminalTest) fica: se alguém suavizar o chão, ele falha.

## Os limites
- Uma semente e poucos lugares no jogo (19 terminais, 2 aeroportos): a calibração acerta a ordem, não a casa decimal.
- O chão de mentira não tem as crateras nem as ravinas (o chão cru do gerador também não: elas vêm depois); a obra no mundo lê o
  chão de verdade.

## De onde veio
`mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/RelevoDeMentira.java` · o PlantaDoTerminalTest · os JSON do
`/dd ferrovia carga` em `saida/m4a1b_carga/` e `saida/m4a1b_procura_*/` · [[../arquitetura/10-a-ferrovia]], "A terraplenagem do
terminal" · o que o chão de relevo mostrou depois, nas divisas da obra: [[a-obra-nova-nao-acorda-o-limiar-pela-metade]]
