---
title: A frequência por km de estrada se mede numa região inteira, não perto das metrópoles
atualizado: 17/10/2026
forca: FORTE
tema: jogo
responde: "a cobertura bate no teste mas não no mapa" · "quantos km de rodovia têm X?" · "a amostra do RodoviasDeAntesTest serve para medir?" · "o alvo por km saiu fora"
---

## A regra
Uma frequência POR KM DE RODOVIA (a rodovia com poste, com linha, com fio) se mede numa **região inteira** do mapa (todas as rodovias de
um quadrado de ~24 × 24 km), nunca só nas rodovias perto das metrópoles. As rodovias "a até raio + 420 das metrópoles" (a amostra do
`RodoviasDeAntesTest`, boa para as digitais) são quase todas de metrópole a vila: o pedaço perto da metrópole pesa muito mais que no mapa,
onde a maioria das rodovias é de vila a vila. E o pedaço da rodovia que virou rua dentro da metrópole não conta (o `Rodovias.faixaConstruida`).

## O que foi medido
17/10/2026, a frente 1E da atualização de variação (a rede da rodovia, `RedeDaRodoviaTest`):
- **Perto das metrópoles** (252 rodovias, 444 km de pé): 50% dos km na zona de metal da metrópole, a rodovia com poste em 90,5%.
- **Numa região de 24 × 24 km** (113 rodovias, 204 km de pé): a zona da metrópole é 7% dos km, a da vila domina; com a zona da vila do plano
  (o raio + 300 a 900), 89,8% com poste, acima do alvo de 85 a 88%. Calibrada pela região (o raio + 200 a 700): 86,1%.

## Como usar
- O teste de uma frequência por km tem DUAS amostras: a das digitais (perto das metrópoles, a mesma do `RodoviasDeAntesTest`) para as provas,
  e a da região para o alvo e o teto.
- O comprimento de pé de cada trecho: das pontas (80) até o fim, menos o pedaço da metrópole (`faixaConstruida`).
- A calibração de uma zona "do raio da cidade + N" lê a distância média entre as cidades do mapa (as vilas a ~2 km): a zona das duas
  pontas come a maior parte da rodovia de vila a vila.

## Os limites
- A frequência POR CIDADE (a subestação de 85% das metrópoles) mede-se pelas cidades, não pelos km.
- A palavra final é a caminhada do medidor da onda 2 (a 2P), que anda pelas rodovias como o jogador.

## De onde veio
A frente 1E da atualização de variação (17/10/2026) · [[../arquitetura/18-a-energia]] (as medidas) · `RedeDaRodoviaTest.aCoberturaDaRegiao` ·
vizinhos: [[o-detalhe-de-todos-vira-padrao]]
