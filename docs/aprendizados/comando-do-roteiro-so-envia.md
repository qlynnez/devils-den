---
title: No roteiro, "comando" só envia; o que demora pede "sincronizar"
atualizado: 13/11/2026
forca: ÚTIL
tema: build
responde: "a foto saiu antes de a câmera chegar" · "a foto saiu igual à anterior" · "o roteiro não esperou o comando" · "a foto saiu só no céu"
---

## A regra
O passo `comando` do roteiro de teste **envia** o comando ao servidor e segue em frente. O servidor
executa quando der. Depois de um comando que pode demorar, use `sincronizar` antes de
`esperar` e `foto`. Isso vale para `/dd ir_fluido` (gera chunks), `/dd ir_bioma` longe e `/dd biomas`.
O `sincronizar` só termina quando o servidor acabou tudo o que veio antes.

## O que foi medido
03/10/2026, rodada M1d:
- A foto do magma radioativo foi salva às **14:22:40** e o servidor só achou o magma às **14:22:41**.
- As fotos das duas poças saíram **iguais** à anterior, porque a câmera ainda não tinha se movido.
  As buscas que falharam geraram milhares de chunks antes de desistir.
- **A correção:** o passo `sincronizar` manda `/dd sinal N` e espera o arquivo `saida/sinal-N`. O
  servidor executa os comandos em ordem, então o sinal só aparece depois de tudo o que veio antes.

31/10/2026, a frente 2A da onda 2 da decoração 3: o `sincronizar` esperou o servidor, mas não os chunks do cliente. A 1ª foto de cada
  lugar longe (a milhares de blocos) saiu só no céu, 5 na 2ª rodada. A saída foi `esperar 500` (25 s) na chegada a cada lugar longe, antes
  da foto.

31/10/2026, a frente 3O: a 1ª rodada esgotou os 20 minutos do roteiro antes do rombo e da mina, porque a busca da mina a até 32.000 leva
  minutos. A saída foi pôr a origem da busca no meio do sítio e dividir o roteiro em rodadas.
- **06/11/2026, a frente 3D (o limite do roteiro):** o limite de 20 min do roteiro (`Roteiro.TEMPO_MAXIMO_MS`) parou a 1ª rodada da
  3D em 91 de 124 fotos; o mundo de dentro (25 s por foto) cabe em ~45 fotos por roteiro: divida antes (a vitrine num, o mundo em
  dois).
- **10/11/2026, a frente 4R (a busca que não acha):** na 1ª rodada e na `d3-4r_b`, a busca do sinal caído (nenhum a até 32.000)
  não parou o roteiro: o comando que não acha não para nada. Quem parou foi o limite de 20 minutos, e a rodada acabou em TEMPO ESGOTADO.
  A foto seguinte a uma busca sem achado saiu do lugar da busca de antes: as 7 fotos falsas foram para `descartadas_4r/`.

## Como usar
- `comando dd ir_fluido ...` → `sincronizar 12000` → `esperar 140` → `foto ...`
- Foto que saiu idêntica à anterior: falta `sincronizar`, ou o comando falhou. O log do jogo mostra
  a resposta do `/dd`.

## Os limites
- `sincronizar` espera o servidor, não a tela. O `esperar` depois dele continua necessário, para os
  chunks aparecerem desenhados. Num lugar longe, a espera curta não basta: 500 ticks (25 s) na chegada (a 2A, 31/10/2026).

## De onde veio
`mods/dev` (Roteiro, ExecutorRoteiro, ComandosDev) · [[../arquitetura/05-ferramentas-de-teste]] · a frente 2A (31/10/2026): o roteiro `d3-2a` e a passagem dela
