---
title: No modelo de entidade, o X invertido inverte também o sentido da rotação das partes
atualizado: 06/10/2026
forca: ÚTIL
tema: jogo
responde: "a porta (a tampa, o braço) gira para o lado errado" · "a parte aberta sumiu dentro do modelo" · "o que abre para fora no Blockbench abre para dentro no jogo"
---

## A regra
- O jogo monta os modelos de entidade (ModelPart) com X e Y trocados de sinal e desvira no desenho
  (a escala (-1, -1, 1), como nos mobs). A rotação de uma parte em volta de **X e de Y** troca de
  sentido; a em volta de Z, não (a conta: S·R·S com S = diag(-1, -1, 1)). ⛑ 06/10/2026 — esta lição
  dizia "Y e Z"; a conta e o porta-malas do sedã (xRot) mostraram que é X e Y.
- Só as rotações das PARTES (xRot, yRot, zRot, e a "rotation" dos grupos do .bbmodel) invertem. As da
  pilha antes da escala (o rumo, a inclinação da rua, o capotar, no CarroRenderer) agem no espaço do
  gerador e não invertem: a inclinação positiva (a frente mais alta) é XP(+inclinação).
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

## Como usar
- Ao animar (M4b: o porta-malas e as portas abrindo), parta dos sinais do CarroRenderer e do
  TipoDeCarro.abertura, que já foram conferidos em foto.
- Para uma peça nova que gira, faça a conta antes e confira na foto.

## Os limites
- Vale para os modelos montados como os dos mobs (o ModeloDoCarro). O modelo de bloco (o JSON do
  blockstate) gira de outro jeito: em passos de 90 graus, sem inverter.

## De onde veio
`mods/carros/src/client/java/com/devilsden/carros/client/CarroRenderer.java` ·
[[../arquitetura/09-os-carros]]
