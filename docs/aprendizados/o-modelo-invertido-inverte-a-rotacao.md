---
title: No modelo de entidade, o X invertido inverte também o sentido da rotação das partes
atualizado: 21/11/2026
forca: ÚTIL
tema: jogo
responde: "a porta (a tampa, o braço) gira para o lado errado" · "a parte aberta sumiu dentro do modelo" · "o que abre para fora no Blockbench abre para dentro no jogo" · "girei um cubo no Blockbench e no jogo ele ficou reto"
---

## A regra
- O jogo monta os modelos de entidade (ModelPart) com X e Y trocados de sinal e desvira no desenho
  (a escala (-1, -1, 1), como nos mobs). A rotação de uma parte em volta de **X e de Y** troca de
  sentido; a em volta de Z, não (a conta: S·R·S com S = diag(-1, -1, 1)). ⛑ 06/10/2026 — esta lição
  dizia "Y e Z"; a conta e o porta-malas do sedã (xRot) mostraram que é X e Y.
- Só as rotações das PARTES (xRot, yRot, zRot, e a "rotation" dos grupos do .bbmodel) invertem. As da
  pilha antes da escala (o rumo, a inclinação da rua, o capotar, no CarroRenderer) agem no espaço do
  gerador e não invertem: a inclinação positiva (a frente mais alta) é XP(+inclinação).
- **O cubo girado** (a "rotation" e o "origin" de um elemento do .bbmodel: a chapa dobrada do amassado, ou
  um cubo que o dono girar no Blockbench) não cabe no addBox: vira uma sub-parte "<cubo>_r", com o pivô
  no "origin" dele e a mesma troca de sinal (X e Y). É o que o exportador do Blockbench faz (o osso
  "<cubo>_r1"). Sem isso, o jogo ignora a rotação em silêncio.
- O sentido de abrir depende de onde está a dobradiça: a porta da esquerda e a da direita giram com
  sinais opostos; a tampa presa em cima e a presa embaixo também (TipoDeCarro.abertura).
- Faça a conta da ponta da peça (onde ela vai parar) e confira numa foto de perto, de um ângulo em
  que ela apareceria aberta.

## O que foi medido
06/10/2026, os carros do M4a (mod Carros), rodada m4a-carros:
- **Antes:** a porta da esquerda com yRot -1,1 e a da direita com +1,1 giravam para dentro da cabine
  e sumiam; na foto do carro de porta aberta, nada aparecia aberto.
- **Na conta:** a dobradiça da porta da esquerda fica em x = 14 no modelo, e a porta vai de 0 a 15 em
  z. Com yRot -1,1, a ponta dela vai para x = 0,6 (o meio do carro); com +1,1, para x = 27,4 (para
  fora).
- **Depois:** com os sinais trocados, a porta aparece aberta para fora na foto (m4a_porta). A tampa da
  caçamba da picape, presa embaixo, abre com o sinal contrário ao da tampa do hatch, presa em cima.
- **O cubo girado** (06/10/2026, os amassados): a conta de 2.000 combinações de grupo girado, cubo girado
  e vértice (o desenho dos amassados, no scratchpad) deu diferença 0 entre o Blockbench e o jogo com a
  sub-parte e os sinais trocados; sem trocar, a ponta ia para o lado oposto.

## Como usar
- Ao animar (M4b: o porta-malas e as portas abrindo), parta dos sinais do CarroRenderer e do
  TipoDeCarro.abertura, que já foram conferidos em foto.
- Para uma peça nova que gira, faça a conta antes e confira na foto.

## Os limites
- Vale para os modelos montados como os dos mobs (o ModeloDoCarro). O modelo de bloco (o JSON do
  blockstate) gira de outro jeito: em passos de 90 graus, sem inverter.

## De onde veio
`mods/carros/src/client/java/com/devilsden/carros/client/CarroRenderer.java` ·
`mods/carros/src/client/java/com/devilsden/carros/client/ModeloDoCarro.java` ·
[[../arquitetura/09-os-carros]]

Onde valeu de novo: [[../arquitetura/21-as-criaturas]] (a pose do corpo da criatura conferida pela geometria, a 2.5).
