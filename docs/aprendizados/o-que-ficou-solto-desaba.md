---
title: Depois do estrago, o que ficou sem ligação com o chão desaba e vira entulho
atualizado: 06/10/2026
forca: FORTE
tema: jogo
responde: "vamos explodir (desmoronar, destruir) prédios na geração" · "tem pedaço de parede, laje ou viga voando" · "como estragar uma estrutura sem bloco solto?"
---

## A regra
- **Desenhe o prédio inteiro antes** (um volume de peças), estrague à vontade (o alto que caiu,
  explosões, buracos) e, no fim, **derrube o que ficou solto**: uma busca a partir do chão, pelas
  seis faces, marca tudo o que está ligado; o resto cai.
- **Parte do que cai vira entulho** no primeiro bloco firme lá embaixo (no Arquiteto, um terço). O
  prédio fica com montes de entulho onde as coisas desabaram, como o dono pediu ("restos de blocos
  dentro das estruturas").
- Regras locais (cada coluna olhando só as vizinhas) não bastam: uma laje apoiada numa viga que
  apoia num pilar cortado só se descobre solta olhando a estrutura toda.

## O que foi medido
06/10/2026, o Arquiteto do M3c1 (mod Ruínas):
- **ArquitetoTest:** 400 prédios sorteados (casas, sobrados, esqueletos e muros, de 8 a 13 blocos,
  com e sem explosão, estados de 0,1 a 0,97): nenhuma peça solta.
- **Antes (M3b):** o estrago era regra por coluna (a explosão derruba a coluna acima, a laje só onde
  as paredes chegam). Funcionava para caixas simples, mas não servia para telhado de duas águas,
  sacada, escada, caixa d'água e vigas.
- **06/10/2026, os estabelecimentos do M3c2:** a mesma busca segurou desenhos bem mais soltos (a
  cobertura do posto em cima dos pilares, a quadra coberta, o átrio do shopping, o totem, o mastro):
  600 estabelecimentos sorteados, de 8 a 40 blocos, com e sem explosão, nenhuma peça solta. A peça
  de dois blocos (a bomba de combustível) pediu uma regra a mais: a metade que fica sem a outra sai.

## Como usar
- Toda estrutura que se estraga na geração: os estabelecimentos (M3c2), as metrópoles (M3c3) e as
  crateras das bombas (M5).
- O aço que sobra (as vigas) também passa pela busca: viga sem pilar que a segure cai.

## Os limites
- **"Ligado" não é "firme".** Uma viga comprida presa por uma ponta fica, em balanço; parece um ferro
  torto que sobrou.
- **Só vale dentro do desenho.** O que é posto depois, fora dele (o entulho espalhado na rua), tem de
  ir em cima de chão firme por conta própria.

## De onde veio
`mods/ruinas/.../cidade/Arquiteto.java` (desabar) · `ArquitetoTest` · [[../arquitetura/08-cidades-e-estradas]]
