---
title: A função de densidade não recebe a semente; ela chega por um ruído
atualizado: 03/10/2026
forca: FORTE
tema: jogo
responde: "como sortear onde fica cada vulcão (cidade, cratera)?" · "o terreno e a feature precisam concordar no lugar" · "a DensityFunction não tem a seed"
---

## A regra
Para o terreno sortear lugares pela semente do mundo (um vulcão por quadrado de 4 km, por exemplo),
crie um **ruído próprio** (`worldgen/noise/*.json`) e use-o só como fonte de um "sal":
- **a função de densidade** recebe o ruído já ligado à semente no `mapAll` (pelo
  `visitor.visitNoise`) e calcula o sal ali, uma vez;
- **as features e o servidor** pedem o mesmo ruído com
  `level.getChunkSource().randomState().getOrCreateNoise(RUIDO)` (SalDosVulcoes).
Os dois caminhos devolvem o mesmo ruído, então o mesmo sal e as mesmas posições. Com o sal, a
geometria é conta pura (hash), testável sem o jogo.

## O que foi medido
03/10/2026, o vulcão do M1h (`mods/terra/.../vulcao/`):
- Vulcoes (conta pura), SalDosVulcoes (o sal) e DensidadeVulcao (a função "devilsden_terra:vulcao").
- O relevo (o cone de 100 blocos) e as features (a caldeira só no chunk do centro) caíram no mesmo
  ponto: a caldeira saiu exatamente no topo do cone, em (-967, 934), na semente 20261003.
- Em 33×33 km, as regiões vulcânicas deram 5,1% do mapa (alvo 5%).

## Como usar
- A função de densidade é um `record` (o jogo guarda as funções num mapa pela igualdade) e
  registra o tipo em `BuiltInRegistries.DENSITY_FUNCTION_TYPE` no início do mod.
- Lá dentro não pode haver estado mutável: o terreno é gerado em várias threads.
- O sal sai de amostras longe umas das outras (o valor do ruído perto de zero é parecido em
  sementes diferentes, mas três amostras espalhadas não).

## Os limites
- `RandomState.getOrCreateNoise` só existe no servidor. No cliente, peça o dado ao servidor.
- Antes de ligar (sem semente), o ruído é nulo: a função cai num sal 0. Nunca é o caso na geração.

## De onde veio
`mods/terra/src/main/java/com/devilsden/terra/vulcao/` · [[../arquitetura/06-o-chao-do-mundo]] · [[bioma-por-geometria-pela-temperatura]]
