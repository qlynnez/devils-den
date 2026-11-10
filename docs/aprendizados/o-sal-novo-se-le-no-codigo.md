---
title: O sal de uma frente nova se escolhe lendo o código inteiro, não a faixa da frente de antes
atualizado: 06/11/2026
forca: ÚTIL
tema: build
responde: "qual sal eu uso?" · "o sorteio saiu preso ao de outra frente" · "o SaisTest acusou dois donos" · "os testes do Carros passam, mas o dev falha"
---

## A regra
- O sal (`0xCA77_00xx`) de um sorteio novo se escolhe lendo o código inteiro:
  `grep -rhoE "0xCA77_[0-9A-F]{4}L" mods/*/src/main/java | sort | uniq -c`. Não pela faixa da frente de antes nem de memória.
- Dois sorteios com o mesmo sal na mesma semente saem presos um ao outro: o que um sorteia, o outro repete.
- O `SaisTest` do dev acusa o sal com dois donos, mas só quando o dev roda (o build inteiro ou o teste dele); os testes da frente, num
  mod só, passam com o sal repetido.

## O que foi medido
- **06/11/2026, a frente 4C:** escolheu 0x0070 a 0x0079, a faixa que a 3C já usava em 6 classes (o `NaMineradora3C`, o `Calcada3C`,
  o `CarrosFortes`, o `Taxis`, o `VagoesDoMetro3C`, o `Acrescimos3C`); o julgamento achou antes do build, e a faixa foi para 0x0080 a
  0x0089.

## Como usar
- Rode o grep antes do primeiro sorteio da frente e escolha uma faixa sem nenhum uso; rode o `SaisTest` (o dev) junto dos testes da
  frente.

## Os limites
- Vale para os sais do padrão `0xCA77_`; o sorteio com outra semente derivada segue a regra do mod dele.

## De onde veio
O `SaisTest` do dev · a frente 4C (a `RegraDa4C`, os sais `0xCA77_0080` a `0x0089`) no `docs/design/estudos/decoracao3/LEIA.md` ·
[[../arquitetura/09-os-carros]]
