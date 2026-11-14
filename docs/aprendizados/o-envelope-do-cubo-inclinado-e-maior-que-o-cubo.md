---
title: O envelope do cubo comprido e inclinado é maior que o cubo; confira a colisão em pedaços curtos
atualizado: 14/11/2026
forca: ÚTIL
tema: jogo
responde: "a conferência de colisão acha o que não encosta" · "o painel inclinado bate no que passa por cima" · "o auto de linha andou de marca" · "a caixa alinhada aos eixos de um cubo girado"
---

## A regra
- A conferência de colisão pelo envelope do mundo (a caixa alinhada aos eixos) de um cubo comprido e inclinado sobe e desce pelo
  comprimento × o seno do ângulo: ela acha o que passa por cima ou por baixo do cubo sem encostar nele.
- Confira o cubo em pedaços curtos (cada pedaço com o envelope dele), ou no espaço do próprio cubo.

## O que foi medido
- **14/11/2026, a última passada da autoauditoria final:** com o terceiro trilho no nível certo na rampa, a 1ª marca do auto de linha do
  metrô andava 12 fileiras. O envelope do painel inclinado (6 blocos a 4,9°: 8 px de altura a mais) achava o isolador do terceiro trilho,
  que não encostava no painel. O `AutoDeLinhaDoMetro` passou a conferir o cubo em pedaços de até 4 px (o `PEDACO`), e os 19 voltaram à
  marca, com os mesmos cones.

## Como usar
- Num cubo girado mais comprido que 1 bloco, conte quanto o envelope cresce (o comprimento × o seno) antes de confiar nele.
- Se crescer mais que a folga da conferência, corte em pedaços.

## Os limites
- O cubo curto ou pouco inclinado cabe no envelope com folga; o custo dos pedaços só vale onde o crescimento passa da folga.

## De onde veio
O `AutoDeLinhaDoMetro.cubosNoMundo` (o `PEDACO`) · a autoauditoria final no `docs/design/estudos/decoracao3/LEIA.md` ·
[[quem-le-o-desenho-muda-junto]] · [[../arquitetura/09-os-carros]]
