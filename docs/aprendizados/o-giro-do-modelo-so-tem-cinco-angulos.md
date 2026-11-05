---
title: O giro do elemento no modelo de bloco só vale em 0, 22,5 e 45 graus: com outro, o modelo inteiro vira o cubo roxo
atualizado: 05/11/2026
forca: FORTE
tema: jogo
responde: "o bloco virou um cubo roxo e preto" · "a variante sumiu no jogo" · "Invalid rotation found" · "posso girar 12 graus?"
---

## A regra
- O jogo só aceita a `rotation` de um elemento em -45, -22,5, 0, 22,5 e 45 graus (e um eixo só). Com outro ângulo, ele recusa o modelo
  INTEIRO (o log do cliente: "Invalid rotation -12.0 found, only -45/-22.5/0/22.5/45 allowed"), e a variante aparece como o cubo roxo e
  preto do modelo que falta.
- Nenhum teste da conta vê: o modelo só é lido no cliente. O giro "torto" se faz com 22,5 e o deslocamento, ou com duas peças.

## O que foi medido
- **05/11/2026, a frente 3I:** o estrado escorregado do andar caído da porta-pallet (as variantes 1, 2, 4 e 5) e a caixa de cima da
  pilha de pizzas (a 3 da embalagem) giravam 12 graus; a 1ª rodada de fotos mostrou o cubo roxo nas cinco. O conserto: 22,5 graus (o
  estrado de 12 × 12 para caber no bloco depois do giro) e o `GiroDosModelosTest`, que lê todos os modelos da decoração (590 giros em
  1.396 modelos) e barra o ângulo fora dos cinco. As fotos da vitrine dessa rodada mostravam o cubo roxo ao fundo e foram refeitas.

## Como usar
- No gerador: o giro só pelos ajudantes (`_giro`, `_giro_x`, `_giro_z`), com 22,5 ou 45; o teste confere o JSON gerado.
- Na rodada: procure no log do cliente "Failed to load model" e "Invalid rotation" antes de olhar as fotos; e olhe o fundo de cada foto,
  não só o objeto do meio.

## Os limites
- O teste lê os modelos da decoração; os outros mods (as Ruínas, o Carros) giram pelos seus geradores e pedem o mesmo cuidado.

## De onde veio
O `GiroDosModelosTest` · o gerador da 3I (`lab/`) · [[../arquitetura/14-a-decoracao]] · a frente 3I no
`docs/design/estudos/decoracao3/LEIA.md` · [[o-tombado-gira-na-beira-do-lado-da-queda]]
