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
- A tela também muda no meio de um lote: confira o tamanho de CADA medida e de CADA foto, não só o da 1ª, e compare só medidas da mesma
  tela.

## O que foi medido
21/11/2026, a G3 da Alpha (o FPS dos degraus, das 09:51 às 10:33, com a trava `maquina-sozinha`; [[../arquitetura/24-os-graficos]], a
seção 8.7): nas duas rodadas da manhã, o `fullscreen:true` do `options.txt` da base da E1 não pegou, com a sessão do Windows no
`LockApp.exe` e um 2º monitor ligado; a G1, às 03:07 do mesmo dia, ainda teve a tela cheia. A 2ª rodada abriu a janela do tamanho da tela
(`overrideWidth:1920`, `overrideHeight:1200`): 1.920 × 1.175, 2% menos pixels que a tela cheia de 1.920 × 1.200 da G0 e da G1. A G3.21
ficou "com ressalva", e a medida na tela cheia ficou para quando a sessão do dono estiver aberta.

O mesmo dia, a G1 ([[../arquitetura/24-os-graficos]], as seções 7.4 e 7.5): a 1ª rodada do Mínimo saiu em 1.920 × 1.080 (~01:22, a tela
trocou sozinha); às 13:09 o jogo saiu da tela cheia no meio da rodada do ULTRA (a última medida e as fotos da noite em 854 × 498: o lote
só conferia a 1ª foto), a hora em que um 2º monitor foi ligado; às 14:34 a tela cheia não pegou ao abrir (854 × 480); das 14:56 às 15:00, com a
janela pedida no `options.txt` e o 2º monitor ligado, uma rodada saiu na tela cheia sozinha. Os logs e os resultados da G1 não guardam o
estado da sessão nessas horas (nem o `LockApp.exe` nem outra pista; o `latest.log` das 14:34 foi sobrescrito pela rodada das 14:52): a
causa, de novo, não se separa. Uma medida de cada: a mesma base do BAIXO na avenida deu 34,7 FPS livres na janela com o 2º monitor
(das 14:47 às 14:52) contra 42,2 na tela cheia sem ele (12:05), ~18% a menos, com a janela, o monitor e a hora mudando juntos.

## Como usar
- Antes de comparar um FPS com a base, confira o tamanho da janela da rodada (a tela cheia desta máquina é 1.920 × 1.200); se não for,
  a medida é da janela.
- Com a sessão bloqueada (o `LockApp.exe` vivo), meça na janela do tamanho da tela e diga isso no resultado, ao lado do número.
- A madrugada com a trava `maquina-sozinha` não basta para prever: a trava é a carga da máquina, não a sessão, e a G1, às 03:07, com ela,
  teve a tela cheia. Tente a tela cheia e confira o tamanho da rodada.
- O lote confere o tamanho de cada medida (o `resumo.csv` de cada uma diz a largura, a altura e a tela cheia) e de cada foto, e para na 1ª
  que mudou.

## Os limites
- As duas condições (a sessão bloqueada e o 2º monitor) estavam juntas nas duas rodadas da G3; na G1, o estado da sessão não ficou em log:
  não se separou qual delas derruba a tela cheia. A rodada das 14:56 às 15:00 da G1, na tela cheia com o 2º monitor ligado, vai no mesmo sentido
  do código (abaixo), sem provar a sessão.
- Pelo código do jogo (o `ScreenManager.findBestMonitor` e o `Window.setMode`), um 2º monitor sozinho não deixa o jogo na janela: ele
  escolhe um monitor sempre que há algum, e só fica na janela, com o aviso "Failed to find suitable monitor for fullscreen mode" no log,
  quando não acha nenhum.
- Medido no Windows desta máquina, com a 680M; outra máquina ou outro driver pode se comportar diferente.

## De onde veio
[[../arquitetura/24-os-graficos]] (as seções 7.4, 7.5 e 8.7) · `docs/design/estudos/alpha-jogavel/lista-g3.md` (a G3.21) · os
`resumo.csv` e o log do lote da parte 2 da G1, fora do Git (`C:\Users\pedro\.devilsden-build-alpha-g1-fps\resultados\` e o
`g1_p2-1a-tentativa.log`) · [[pedido-alpha-jogavel]]
