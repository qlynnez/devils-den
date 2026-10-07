---
title: A obra de terra nova não acorda pela metade a regra de limiar da obra vizinha, e o degrau da divisa se mede com e sem ela
atualizado: 07/10/2026
forca: FORTE
tema: jogo
responde: "vamos aplainar o chão em volta de X" · "o talude encosta na rua (no trilho, na cidade)" · "sobrou um paredão na borda da obra" · "o teste do talude passa, mas no jogo tem degrau"
---

## A regra
Uma terraplenagem nova (o chão de um terminal, de um aeroporto, de uma estação) encosta em obras que já têm regra própria, e
várias delas são regras de LIMIAR: a rampa do trilho só aterra o chão a até 11 abaixo do leito (mais fundo, o pontilhão, com a berma
aberta); a rampa da Estrada só aterra o chão a até 5 abaixo do asfalto (mais fundo, a ponte). Por isso:
1. **o talude morre em toda divisa que ele pula**: onde a obra não escreve (o miolo da cidade, o lado do pátio, a faixa de uma rua),
   a coluna a uma distância e da divisa fica a até ⌊e⌋ do chão que fica lá; se não houver lugar para as duas rampas de 45° (a do
   núcleo e a da divisa), a reta entre elas, e quem decide se ela fica íngreme demais é a planta (ela não faz a obra ali);
2. **o aterro nunca acorda a regra de limiar numa coluna e a deixa dormindo na vizinha**: perto do trilho fundo ou da ponte da rua,
   o chão fundo fica fundo (o teto), e o teto sobe a 45° para fora da faixa em que a regra subiria a coluna. A regra vizinha decide
   por coluna, pelo chão que encontra: um aterro contínuo que cruza o limiar dentro da faixa dela vira um degrau do tamanho do salto;
3. **o degrau se mede com e sem a obra** (o chão final, na ordem em que as obras rodam, com as regras de limiar delas): o que conta é
   o DEGRAU CRIADO, o com a obra menos o de antes dela, em cada divisa; o degrau de antes (o lado da ponte, o barranco da rua) é das
   outras obras. Um teste que só confere o talude contra ele mesmo não pega o paredão da borda.

## O que foi medido
07/10/2026 (a revisão da terraplenagem do terminal, [[../arquitetura/10-a-ferrovia]]):
- o talude do terminal só olhava a distância ao núcleo; na divisa com o pátio em pontilhão sobravam **paredões de até 27 blocos**
  (na conta do revisor, 80 pares de 8 ou mais em 7 de 77 terminais), na da cidade e da rua de fora até 18, e o teste passava: ele
  só contava os pares dentro da obra;
- com o talude morrendo nas divisas, o simulador do chão final (com e sem a obra, a ponte da rua e o pontilhão do pátio) passou a
  **criar no máximo 1 de degrau em cada divisa** e 2 dentro da obra (464 de 2,82 milhões de pares);
- cada regra de limiar apareceu numa rodada: o pontilhão (a berma aberta ao lado do aterro), a rampa do trilho que acordava numa
  coluna e não na vizinha (o degrau de 9 entre um chão a 36 e outro a 35, nível 47), a ponte da rua da cidade saindo da frente
  aterrada (o degrau de 7), a rampa da própria rua do terminal (o degrau de 5): todas com o mesmo remédio, não acordar pela metade;
- onde a obra encosta de verdade na regra vizinha (a frente do terminal no pontilhão do pátio), não há conta que resolva: a planta
  não faz a frente ali, e o terminal recua (67 de 145 no chão de relevo, 63 com galpão; os sem galpão caíram de 9 para 4).

## Como usar
- Antes de aplainar perto de outra obra, listar as regras de limiar dela (o fundo do pontilhão, o vão da ponte, o que mais houver)
  e onde a obra nova as cruzaria; a regra vizinha nunca muda por causa da obra nova.
- Medir o chão final com e sem a obra, por divisa, e deixar o teste falhar no degrau criado (no TerraplenagemDoTerminalTest, o
  `oChaoFinalEmVoltaDoTerminal`): até 1 numa divisa, e cada divisa com pares bastantes para a conferência pegar algo.
- Onde a obra não cabe sem paredão, a decisão é da planta (não fazer, recuar), não da conta do talude.

## Os limites
- O simulador repete as regras das outras obras (a ordem do Estrada.place, a ponte, o pontilhão): se elas mudarem, ele tem de mudar.
- A planta prevê o pontilhão e a ponte pelo chão cru do Greide; as crateras e as ravinas do chão de verdade não entram nela.

## De onde veio
`mods/ruinas/src/main/java/com/devilsden/ruinas/estrada/TerraplenagemDoTerminal.java` (a divisa, a rua de fora, o teto perto do
pátio) · `PlantaDoTerminal` (a frente e o recuo) · o TerraplenagemDoTerminalTest · [[../arquitetura/10-a-ferrovia]], "A terraplenagem
do terminal" · [[o-chao-de-mentira-se-calibra-pelo-jogo]]
