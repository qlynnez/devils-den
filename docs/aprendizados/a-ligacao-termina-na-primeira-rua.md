---
title: O que liga os povoados termina na primeira rua da cidade grande (e a rua fica na altura dele)
atualizado: 06/10/2026
forca: ÚTIL
tema: jogo
responde: "a rodovia corta a cidade" · "quarteirões vazios em diagonal" · "como ligar a cidade grande à rede?" · "trilho, linha de energia ou duto entre as cidades"
---

## A regra
- A ligação entre dois povoados desenhada **de centro a centro** atravessa a cidade grande na
  diagonal. A grade dela não tem lugar para a ligação, e os lotes que encostam nela ficam vazios.
- Na cidade com grade própria, a ligação **termina na primeira rua, vindo de fora** (o encontro); o
  resto, até o centro, não é construído. Dentro, quem leva ao centro são as ruas.
- As duas esquinas da rua do encontro ficam **presas na altura da ligação ali**. Fecha sem degrau
  porque o perfil da ligação não depende da planta da cidade: a planta lê a ligação, nunca o
  contrário, e o chunk de qualquer lado chega à mesma altura.
- A rede continua a mesma (quem liga com quem); só muda o pedaço construído.

## O que foi medido
06/10/2026, as metrópoles do M3c3 (mod Ruínas), metrópole em (-2720, -4573), raio 485:
- **Rodada 1 (mundo teste_m3l):** duas rodovias iam até a praça, e os quarteirões que elas cortavam
  ficaram sem prédio (foto m3c3_centro_de_cima: um quarto do centro vazio).
- **Rodada 2 (mundo teste_m3m):** terminando na primeira rua, elas ficaram na borda (a de oeste numa
  rua norte-sul, a de nordeste no fim de uma rua leste-oeste), e o centro ganhou os quarteirões: de
  219 para 238 edifícios, de 60 para 64 torres. No teste, a rodovia de 4.303 blocos termina numa
  avenida a 412 blocos do centro (raio 460), na altura dela.

## Como usar
- Qualquer rede nova entre os povoados (um trilho, uma linha de energia, um duto): pare na borda da
  cidade grande, na primeira rua, e prenda a altura da rua na da rede.
- A vila pequena (raio de 90 a 150) aceita a rodovia até a praça: o trecho dentro dela é curto, e os
  lotes se afastam do corredor.

## Os limites
- **O encontro é a primeira rua cruzada**, que pode ser o fim de uma linha curta na borda.
- **Duas ligações podem prender a mesma rua** em alturas diferentes: vale a primeira, e a outra fica
  com um degrau. Raro: as rodovias de uma metrópole chegam por lados diferentes (no mundo de
  teste, duas).

## De onde veio
`mods/ruinas/.../cidade/PlantaDaMetropole.java` (o encontro) · `estrada/Rodovias.java`
(faixaConstruida) · fotos das rodadas m3c3-metropoles · [[../arquitetura/08-cidades-e-estradas]]
