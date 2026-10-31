---
title: Ao ar não é fora do cômodo: a decoração conta como cômodo o pátio sem teto entre as células com teto
atualizado: 31/10/2026
forca: FORTE
tema: jogo
responde: "é a céu aberto, a decoração não chega lá" · "a peça no pátio mudou os móveis do galpão" · "as digitais da decoração mudaram sem a gente mexer nela" · "posso pôr peça no pátio da obra?"
---

## A regra
A decoração não pergunta só "tem teto?". Ela trata como cômodo o chão sem teto entre as células com teto, a até 16 blocos (o
"buraco no teto" do pátio entre os galpões). Uma peça que outro mod ponha ali muda a forma do cômodo e, pelo sorteio, todos os móveis
da obra. Quem põe peça no pátio usa ANTES a mesma conta que a decoração usa (a máscara) e foge dessas faixas. A prova são as digitais
da decoração exatas, com a peça nova ligada.

## O que foi medido
- **31/10/2026, a frente 3O (a indústria por fora):** com as peças da 3O no pátio, a digital dos SILOS no `InterioresDaIndustriaTest`
  reprovou, e um diagnóstico achou o mesmo em cinco das seis obras. A causa eram as faixas do pátio a céu aberto que a decoração
  mobília como cômodo. O conserto foi a máscara `Obras3O.daDecoracao`, a mesma conta da decoração, chamada antes de pôr a peça. Com
  ela, as seis digitais (ARMAZEM, ENTRADA, METALURGICA, QUIMICA, SILOS e SUBESTACAO) saíram iguais com a 3O ligada.

## Como usar
- Antes de pôr uma peça no chão de uma obra que a decoração mobília, pergunte à máscara se a célula é de cômodo para ela.
- A prova: as digitais da decoração daquela obra, exatas com a frente ligada. Se mudarem, procure primeiro uma peça num pátio "a céu
  aberto".

## Os limites
- A máscara copia a regra de hoje da decoração. Se a decoração mudar o que chama de cômodo, a máscara muda junto. Parar de mobiliar
  essas faixas é uma escolha do dono e trabalho da decoração.

## De onde veio
[[../arquitetura/15-a-industria]] · o `Obras3O.daDecoracao` e o `InterioresDaIndustriaTest` · a frente 3O no
`docs/design/estudos/decoracao3/LEIA.md` · a lição vizinha, de quem lê o que você muda: [[o-desenho-cru-tem-leitores]]
