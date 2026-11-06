---
title: "Dentro de casa" é não ver o céu; a neblina de dentro começa na parede
atualizado: 06/11/2026
forca: ÚTIL
tema: jogo
responde: "o clima não deve entrar em casa" · "de dentro, o lado de fora tem de continuar feio" · "como saber se o jogador está abrigado?"
---

## A regra
- **Abrigado** é não ver o céu: `Level.canSeeSky` na posição dos olhos (a luz do céu ali não chega
  ao máximo). Vidro com teto de pedra conta como abrigo; folha de árvore também.
- **A neblina do jogo só sabe distância** até a câmera, não paredes. Para "limpo dentro, tempo
  ruim fora", faça a neblina COMEÇAR na distância até o céu aberto mais perto (procurada em várias
  direções na altura dos olhos) e fechar logo depois.
- **Partícula de clima** só nasce onde se vê o céu: assim aparece do lado de fora da janela, e
  nunca dentro da casa.

## O que foi medido
04/10/2026, a tempestade de areia do M2 (Ceu, mod Atmosfera):
- **Antes:** debaixo de teto, a neblina sumia toda, e pelo vidro se via o deserto limpo. O dono
  pediu: "fora, deve continuar nublado".
- **Depois:** com 16 raios de até 24 blocos, procurados a cada meio segundo, o interior da caixa
  ficou limpo, e a areia fechou a vista logo depois do vidro. Do lado de fora, a tempestade
  continuou.
- **06/11/2026, a frente 3D (o avesso, na decoração):** o "ao ar" é ver o céu. A laje da casa pedia o piso de laje embaixo e o ar em
  dois blocos em cima, e achava o SÓTÃO debaixo das duas águas (o piso de laje e o ar até a telha): a laje dividia a célula com o
  quarto do sótão. O conserto: o céu aberto até o alto do Volume.

## Como usar
- O mesmo "abrigado" serve ao servidor: a lentidão da areia usa o canSeeSky dos olhos, e a
  temperatura (M6) deve usar o mesmo.
- Sem céu aberto por perto (caverna, porão), trate como "o clima não chega".

## Os limites
- **É uma aproximação.** A neblina é uma esfera em volta da câmera, então num salão comprido com
  janela perto, o fundo do salão também fica enevoado.
- **Abrigo de vidro sem teto** (só paredes) vê o céu: conta como ao ar livre.

## De onde veio
`mods/atmosfera/.../client/Ceu.java` · [[../arquitetura/07-a-atmosfera]]
