---
title: A medida de FPS em tela cheia falhou com a sessão do Windows bloqueada e um 2º monitor ligado, as duas juntas; a janela do tamanho da tela é a reserva, dita no resultado
atualizado: 21/11/2026
forca: ÚTIL
tema: jogo
responde: "o FPS saiu numa janela menor que a tela" · "o fullscreen:true não pegou" · "vou medir o FPS de madrugada, com a máquina sozinha"
---

## A regra
- O `fullscreen:true` do `options.txt` não pegou com a sessão do Windows bloqueada (o `LockApp.exe` na frente) e um 2º monitor ligado,
  as duas juntas (não se separou qual derruba): o jogo abriu numa janela, e o FPS medido não é o da tela cheia.
- A reserva é a janela do tamanho da tela, pelo `overrideWidth` e o `overrideHeight` do `options.txt`: ~2% menos pixels (a barra de título
  come 25 linhas). O resultado diz a janela usada, a comparação com a tela cheia fica com a ressalva, e a medida em tela cheia se refaz
  com a sessão aberta.

## O que foi medido
21/11/2026, a G3 da Alpha (o FPS dos degraus, das 09:51 às 10:33, com a trava `maquina-sozinha`; [[../arquitetura/24-os-graficos]], a
seção 8.7): nas duas rodadas da manhã, o `fullscreen:true` do `options.txt` da base da E1 não pegou, com a sessão do Windows no
`LockApp.exe` e um 2º monitor ligado; a G1, às 03:07 do mesmo dia, ainda teve a tela cheia. A 2ª rodada abriu a janela do tamanho da tela
(`overrideWidth:1920`, `overrideHeight:1200`): 1.920 × 1.175, 2% menos pixels que a tela cheia de 1.920 × 1.200 da G0 e da G1. A G3.21
ficou "com ressalva", e a medida na tela cheia ficou para quando a sessão do dono estiver aberta.

## Como usar
- Antes de comparar um FPS com a base, confira o tamanho da janela da rodada (a tela cheia desta máquina é 1.920 × 1.200); se não for,
  a medida é da janela.
- Com a sessão bloqueada (o `LockApp.exe` vivo), meça na janela do tamanho da tela e diga isso no resultado, ao lado do número.
- A madrugada com a trava `maquina-sozinha` não basta para prever: a trava é a carga da máquina, não a sessão, e a G1, às 03:07, com ela,
  teve a tela cheia. Tente a tela cheia e confira o tamanho da rodada.

## Os limites
- As duas condições (a sessão bloqueada e o 2º monitor) estavam juntas nas duas rodadas: não se separou qual delas derruba a tela cheia.
- Pelo código do jogo (o `ScreenManager.findBestMonitor` e o `Window.setMode`), um 2º monitor sozinho não deixa o jogo na janela: ele
  escolhe um monitor sempre que há algum, e só fica na janela, com o aviso "Failed to find suitable monitor for fullscreen mode" no log,
  quando não acha nenhum.
- Medido no Windows desta máquina, com a 680M; outra máquina ou outro driver pode se comportar diferente.

## De onde veio
[[../arquitetura/24-os-graficos]] (a seção 8.7) · `docs/design/estudos/alpha-jogavel/lista-g3.md` (a G3.21) · [[pedido-alpha-jogavel]]
