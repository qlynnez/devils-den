---
title: A ficha idêntica derruba o medidor: dois veículos iguais na mesma caminhada reprovam a variedade
atualizado: 31/10/2026
forca: ÚTIL
tema: build
responde: "o medidor da variedade falhou e não diz qual carro" · "o VariedadeTest caiu depois do veículo novo" · "a cor fixa do veículo novo" · "o mesmo sorteio nos dois lados"
---

## A regra
O medidor da variedade (o `VariedadeTest`) reprova quando dois veículos têm a FICHA idêntica numa caminhada de 10 km. A pose não entra
na ficha; a cor e os acessórios entram. Um veículo novo com a cor e os acessórios fixos, ou o mesmo sorteio usado duas vezes, faz
gêmeos. As saídas: o tom da cor (±10 por canal) em todo veículo novo, e um sorteio que leva o lado, o índice ou o lugar de cada um.

## O que foi medido
- **31/10/2026, a frente 3C:** o build das 21:09 caiu no medidor. Eram duas causas: a cor fixa do mototáxi, do carro-forte, da
  barricada, da defensa e do branco da picape, e o carro batido na defensa sorteado com a mesma semente dos dois lados da ponte. Os
  consertos: o tom da cor em todos eles, e o lado da ponte no sorteio. O medidor não diz qual carro é; um diagnóstico com as
  caminhadas do teste achou os gêmeos em 1 minuto.

## Como usar
- Veículo novo: tom da cor desde o começo, nunca uma cor fixa.
- Mesmo veículo em dois lugares que nascem juntos (os dois lados da ponte, os dois sentidos da pista): o sorteio leva o lado.
- Quando o medidor cair, rode as caminhadas do teste e liste os pares de fichas iguais, antes de mexer nos tetos.

## Os limites
- O medidor olha a ficha, não o desenho: dois veículos de pose diferente e ficha igual também reprovam.

## De onde veio
O `VariedadeTest` · o `Frente3CTest` · [[../arquitetura/09-os-carros]] · a frente 3C no `docs/design/estudos/decoracao3/LEIA.md`
