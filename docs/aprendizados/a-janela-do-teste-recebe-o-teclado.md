---
title: A janela do jogo de teste recebe o teclado e o mouse do dono
atualizado: 03/10/2026
forca: ÚTIL
tema: build
responde: "a foto saiu em outro lugar" · "o jogador andou sozinho" · "o ir_bioma foi longe demais" · "posso usar o computador durante o teste?"
---

## A regra
O jogo de teste abre **na tela do dono** e pode roubar o foco. Tecla ou clique que chega à janela
move o jogador e gira a câmera, e o roteiro tira a foto no lugar errado sem dar erro. Por isso, o
executor do roteiro **solta todas as teclas e libera o mouse** no começo de cada tick, enquanto o
roteiro roda. Para confirmar onde cada foto saiu, leia a linha "câmera de NOME em (x, y, z)" do
`roteiro.log`.

## O que foi medido
03/10/2026, primeira rodada do roteiro m1g (o ermo sem as lajotas):
- O jogador entrou no mundo em (25, 186). O mapa mostrava o ermo a uns 55 blocos dali, mas o
  primeiro `/dd ir_bioma` levou a câmera a (204, -698), quase 900 blocos longe. As fotos do "depois"
  saíram no leito seco.
- Entre duas chamadas, o ponto de partida não batia com o teleporte anterior: o jogador andou uns
  30 blocos em 7 s sem nenhum comando.
- O jogador ganhou a conquista "Idade da Pedra" no modo criativo. Nenhum comando do roteiro dá
  itens.
- **A conclusão** (provável, não vista ao vivo): teclado ou mouse chegou à janela. Nada no
  roteiro move o jogador sem `/dd ir`.
- **A correção:**
  - `ExecutorRoteiro.ignorarTecladoEMouse`, no começo de cada tick;
  - o log passou a registrar a câmera de cada foto;
  - as fotos de antes e depois passaram a usar `/dd ir` com coordenadas fixas.
- **A rodada seguinte** pôs as três câmeras exatamente em (18, 279), no ângulo pedido. Nela
  nenhuma tecla chegou.
- **Visto em ação no M2** (rodada m2-atmosfera, 03/10/2026, 17:20:09): o log avisou "⚠ teclado ou
  mouse chegou à janela do jogo: ignorado". As fotos seguintes saíram no lugar pedido, e o
  roteiro terminou normalmente.

## Como usar
- O dono pode usar o computador durante a rodada: o que ele digitar não chega ao jogo.
- Foto fora do lugar: compare a linha "câmera de NOME em" com o que o roteiro pediu.
- Antes e depois: use `/dd ir X Z` com as coordenadas que o log da rodada anterior escreveu
  ("[dd] em BIOMA (x, z)"). O `/dd ir_bioma` parte de onde o jogador está, e cada mundo novo nasce
  num ponto um pouco diferente (medido: até 13 blocos entre rodadas).

## Os limites
- Entre um clique e o tick seguinte (até 50 ms), o mouse ainda pode girar um pouco a câmera.
- F1, F3 e F11 são lidos direto pelo jogo, sem passar pelas teclas soltas. O F1 não atrapalha: a
  foto já esconde a interface. O F11 troca o tamanho da janela, e a foto sai com outro tamanho.
- Esc abre o menu de pausa, e o executor fecha o menu sozinho.

## De onde veio
`mods/dev` (ExecutorRoteiro, ComandosDev) · [[../arquitetura/05-ferramentas-de-teste]] · [[comando-do-roteiro-so-envia]]
