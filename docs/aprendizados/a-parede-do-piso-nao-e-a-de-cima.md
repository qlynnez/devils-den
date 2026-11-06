---
title: O que se pendura na parede confere a parede no bloco onde ele fica, não a do piso: a janela começa no bloco de cima
atualizado: 06/11/2026
forca: FORTE
tema: jogo
responde: "vou pendurar algo na parede (o quadro, o relógio, o extintor, o espelho, a TV, o ar-condicionado)" · "o enfeite de parede ficou no ar, na frente da janela" · "o cômodo diz que a célula encosta na parede" · "o varal (o fio) vai de parede a parede" · "a peça fica no bloco de cima do piso"
---

## A regra
- A parede que o cômodo conhece (`Comodo.paredes`, das Ruínas pelo Volume) é a do **piso**: a peça vizinha no mesmo y da célula. A
  janela, o vidro, a grade e o vão começam quase sempre no bloco de **cima** (o y + 1): a parede do piso é o peitoril.
- Tudo o que se pendura num bloco acima do piso (o quadro, o relógio, o extintor, o espelho, a ponta do varal; e, depois, a TV no suporte, o
  ar-condicionado, o mural) confere a parede **no bloco onde ele fica**: no Volume, a peça de trás no y dele é uma parede de verdade
  (`Comodos.encostavel`); no mundo, o bloco de trás tem a face firme virada para ele (`isFaceSturdy`), **só quando ele é do mesmo
  chunk**. As duas, porque o Volume e o mundo divergem onde o estrago e a queda passaram; mas a parede do chunk vizinho pode ainda não
  existir (o prédio dele só é posto quando ele for decorado), e o enfeite sairia ou não pela ordem dos chunks: lá, vale a conta.
- Sem a conferência, o enfeite fica no ar, colado na frente da janela, e nenhum teste de "dentro do Volume" reprova: o bloco dele é ar.

## O que foi medido
17/10/2026, a parte 2 da decoração (a frente 2D da atualização de variação): o primeiro `InterioresTest` com os de parede reprovou um
extintor sem a parede atrás no bloco de cima. Na amostra do teste (20 tipos de prédio, 40 a 200 de cada), o QUADRO NA PAREDE da 4ª leva,
posto pela parede do piso e desenhado no bloco de cima, estava sem parede atrás em **739 de 2.094** (35%): o vão vazio da janela em 272, o
vidro inteiro ou quebrado em 426, a grade em 19, o vidro fumê em 21, a viga em 1. O conserto da parte 2: o pós-passe confere a parede no
y + 1 do Volume (`Interiores.Sala.paredeEmCima`), e o `Mobiliar` conferia a face firme no mundo para os de parede e para o quadro. A
revisão da frente (17/10/2026) achou que essa conferência lia também o chunk vizinho (a parede atrás do enfeite da beira do chunk): o
enfeite saía ou não pela ordem dos chunks. Ficou assim: o quadro sem a parede no y + 1 sai na conta (o pós-passe, `Interiores.Sala.carregar`;
a receita dele não mudou, a digital das receitas fica igual), e o mundo só é lido dentro do chunk (`Mobiliar.paredeAtras`).
- **06/11/2026, a frente 3D (o cômodo refeito):** o cômodo REFEITO (o `refazer` da 3D, da 2S e da 2A: a receita direto no Arranjo)
  não passa pelo `Sala.carregar`, que é onde sai o quadro sem a parede de verdade no bloco de cima; o quarto de criança refeito deixou
  o quadro no ar, na frente da janela (o `conferir` do `InterioresTest` acusou). O conserto: a mesma regra depois do refeito
  (`Sala.semQuadroNoAr`).

## Como usar
- Pôr algo pendurado: confira a parede de trás no y da peça na conta pura (o Volume) e o ar no bloco dela; no mundo, só a parede do
  mesmo chunk (a do vizinho, pela conta: o mesmo jeito do móvel de dois blocos, que nunca lê o vizinho).
- O fio entre duas paredes (o varal, depois o cabo, a corda): as duas pontas, cada uma no y do fio.
- A peça baixa de parede (o extintor, o espelho) também olha o que está embaixo: o móvel do piso que passa do bloco (o monitor, a caixa
  registradora, a torneira: `Mobilia.passaDoBloco`) ocupa o pé do bloco de cima.

## Os limites
- Medido nos prédios da cidade (o Volume das Ruínas); a indústria (as obras) não tem o pós-passe e não foi medida.
- O 35% é do quadro na amostra do teste, não do mundo: no mundo o estrago e a queda tiram outras paredes.
- Ainda não visto no jogo (as fotos são do integrador: `variacao-decoracao2.txt`).

## De onde veio
[[../arquitetura/14-a-decoracao]] ("A parte 2") ·
`mods/decoracao/src/main/java/com/devilsden/decoracao/Interiores.java` (Sala.paredeEmCima, Sala.livreEmCima) ·
`mods/decoracao/src/main/java/com/devilsden/decoracao/Mobiliar.java` (paredeAtras) ·
`mods/decoracao/src/test/java/com/devilsden/decoracao/InterioresTest.java` ·
[[o-detalhe-de-todos-vira-padrao]] · [[a-feature-do-vizinho-escreve-no-chao-de-antes]] (o mundo que muda com a ordem dos chunks)
