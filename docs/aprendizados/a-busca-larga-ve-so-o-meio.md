---
title: A busca larga pelas plantas de perto vê só o meio do retângulo; para buscar longe, peça a planta de cada cidade
atualizado: 13/11/2026
forca: FORTE
tema: build
responde: "a busca do /dd não achou nenhum" · "vou buscar a 24.000 blocos" · "a busca está lenta" · "o plantasPerto acha a cidade?"
---

## A regra
- O `Rodovias.plantasPerto` e as ruas do `trechosPerto` olham só os povoados das células em volta do MEIO do retângulo pedido (~3
  células de vila, ~6.000 blocos), não o retângulo inteiro. A busca larga feita por eles (o `/dd ... ir` de 24.000) não vê as cidades
  de longe e diz "nenhum" em silêncio.
- Para buscar longe, percorra as células do retângulo e peça a planta de cada cidade (o `noDaCelula` em cada célula: o
  `Veiculos4C.plantasDasCidades`). O `plantasPerto` é para o chunk e o entorno.

## O que foi medido
- **06/11/2026, a frente 4C (a semente 20261003):** a busca da viatura a 24.000 blocos pelo `plantasPerto` não achou nenhuma; cidade
  por cidade, a mais perto estava a 8.242 blocos, e a busca ficou mais rápida (os 570 lotes de ruína do retângulo saíram da conta).
- **13/11/2026, a frente 4S (as variantes raras):** o armário arrombado, o espelho estilhaçado, o rolo da mangueira e o cilindro rolado
  não se acharam a 16.000 blocos da metrópole das rodadas.
  - A busca delas vai a 32.000.
  - O conjunto emendado se busca pela ponta: o do meio só existe no de 3.
  - O teste das buscas roda num mundo de mentira: o ponto da foto se confere no log da rodada, não no teste.

## Como usar
- Antes de concluir "não existe no mundo", confira o alcance da busca: a que pergunta às plantas de perto vê ~6.000 blocos em volta
  do meio.
- Limite a busca pelo alvo (a de 64.000 travou o servidor na 2S) e meça num teste a distância da mais perto.

## Os limites
- A medida é da semente 20261003 e das cidades; a vila e a rodovia têm as células delas.

## De onde veio
O `Veiculos4C.plantasDasCidades` e o `/dd veiculos4c` · [[../arquitetura/05-ferramentas-de-teste]] · [[../arquitetura/09-os-carros]] ·
a frente 4C no `docs/design/estudos/decoracao3/LEIA.md` · [[o-chao-de-mentira-se-calibra-pelo-jogo]]
