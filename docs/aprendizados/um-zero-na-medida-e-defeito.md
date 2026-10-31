---
title: Um zero na medida é defeito: todo item novo tem um teste que exige ao menos um no mundo de amostra
atualizado: 30/10/2026
forca: FORTE
tema: build
responde: "os testes passaram, mas não aparece nenhum" · "a medida deu 0" · "o teste de não encostar passou" · "todos verdes e a foto vazia" · "é só raro"
---

## A regra
Os testes de proteção ("não encosta", "não sobrepõe", "não sai do lote", "é raro") passam com zero itens: nada encosta em nada.
Todo item novo precisa também de um teste que EXIJA ao menos um no mundo de amostra (ou a faixa medida); sem ele, uma regra que
recusa tudo passa verde. Na medida da entrega, um zero não é "raro": é um defeito a explicar antes do build.

## O que foi medido
- **30/10/2026, a frente 2C:** a 1ª medida deu 0 rebocadores em 8 aeroportos (o nariz do avião para a 12 blocos do terminal, e o
  rebocador engatado pede uns 10) e 0 camburões nos bloqueios (a regra "nenhuma reserva",
  [[a-troca-no-lugar-confere-so-o-que-e-novo]]). Os dois passavam por todos os testes de "não encosta". Os consertos: sem lugar na
  frente do nariz, o rebocador fica solto ao lado do avião (7 em 8 aeroportos); o camburão troca 190 de 817 viaturas dos bloqueios.

## Como usar
- Para cada linha nova da frente, ponha um mínimo no teste (">0 no mundo de amostra", ou a faixa da ficha) ao lado dos testes de
  proteção, e o teto quando a ficha pede raridade.
- Item que só tem teto (`<= N`) ou que passa com `== 0 ||` não está provado.

## Os limites
- O mínimo vale no mundo de amostra do teste; no jogo, a prova é a foto num mundo novo ([[a-conta-nao-e-o-mundo]]).

## De onde veio
[[../arquitetura/09-os-carros]] ("A decoração parte 3, a frente 2C") · o `Frente2CTest` · a frente 2C no
`docs/design/estudos/decoracao3/LEIA.md`
