---
title: A caminhada do medidor não vê o lugar raro e longe da estrada; ele se conta no mundo inteiro
atualizado: 14/11/2026
forca: FORTE
tema: build
responde: "a fonte do medidor deu zero" · "a cena da base, da indústria ou do metrô mediu 0 por caminhada" · "o medidor cobre o lugar raro?" · "o VariedadeTest cheio"
---

## A regra
- A caminhada do medidor anda pelas rodovias como o jogador e conta o que fica a até 64 blocos da estrada. O lugar raro e longe dela (a
  base militar, o distrito industrial, o metrô por dentro) quase nunca cai nesse corredor: a fonte dele sai vazia, e a cena dele mede 0.
- Esse zero é defeito da medida, não do mundo ([[um-zero-na-medida-e-defeito]]). O lugar raro se conta num censo do mundo inteiro, uma vez
  por lugar, cômodo a cômodo; a caminhada fica para o que o jogador vê da estrada.

## O que foi medido
- **13/11/2026, a autoauditoria final da decoração parte 3:** nas 60 caminhadas, nenhuma base e nenhum prédio da indústria chegou a 64
  blocos da estrada: as fontes da base e da indústria saíram vazias, e as cenas delas mediram 0. O `CensoDaParte3` conta o mundo inteiro dos
  dois sais, cômodo a cômodo: 35 bases, 82 distritos e 90 metrôs. A largada às pressas saiu em 7 das 35 bases, o turno trancado em 15 dos 82
  distritos e o abrigo no metrô em 18 dos 90 metrôs.

## Como usar
- Antes de confiar numa fonte nova, olhe quantos lugares dela a caminhada viu. Se for zero ou quase, conte pelo censo.
- O teto por caminhada (λ ≤ 0,5) vale para o que fica perto da estrada; o do lugar raro se dá por lugar (em quantas das N bases).

## Os limites
- A frequência por km de estrada tem a regra dela ([[a-frequencia-por-km-se-mede-na-regiao-inteira]]).

## De onde veio
O `CensoDaParte3` e as fontes novas do medidor (`mods/dev/.../variedade/fontes/`) · a autoauditoria final no
`docs/design/estudos/decoracao3/LEIA.md` · [[../arquitetura/05-ferramentas-de-teste]]
