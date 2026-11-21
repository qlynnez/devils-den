---
title: Ao mudar a base de uma animação, confira a emenda de TODAS as ações com ela, nos dois lados, e não só a da ação que motivou a mudança
atualizado: 21/11/2026
forca: FORTE
tema: jogo
responde: "vou mudar a pose de partida (a base) de uma animação" · "a ação passou a espelhar: a emenda com a base continua certa?" · "o conserto de uma ação mexe nas outras?"
---

## A regra
- A base de uma animação (a pose de partida e de volta: na criatura, o rastejar e as esperas) é a emenda de TODAS as ações: cada ação sai
  dela e volta a ela. Quem muda a base (o lado, a pose, o espelho) muda a emenda de todas, e não só a da ação que motivou a mudança.
- Ao mudar a base ou o lado de uma ação, confira a emenda de cada ação com a base nos dois lados (a destra e a canhota espelhada): toda
  transição de fase sai em 0°, e a canhota emenda igual à destra.

## O que foi medido
21/11/2026, a V3 da Alpha ([[../arquitetura/21-as-criaturas]], a seção 7.10). O conserto da revisão independente fez a base tocar do lado
da criatura (a canhota em 1.033 de 2.000 sementes), para o atordoado e o levantar espelharem. O sair da terra e o enterrar não espelhavam e
ficaram fora da conferência: nas canhotas, a emenda abriu 53,6° (a cabeça de −25° a +25° em Y, o pescoço 13° e 18°, o broto_1 62°) no fim
de todo EMERGINDO (0,2 s) e no começo de todo ENTERRANDO e SUMIDA (0,12 s), ou seja, na revelação, nos vultos à vista, no amanhecer e na
graça. A reverificação o achou (a regressão N12). O teste novo, o `asEmendasComABaseFicamDoMesmoLado` do `JeitoDasAcoesTest` (as quatro
transições de fase em 0° nos dois lados; em toda ação, a canhota emenda igual à destra), falhou com a junção 17 (o sair da terra e o
enterrar a 61,7° na canhota) e passa com o conserto `b1249f9b` (toda ação segue o lado da criatura).

## Como usar
- Ao mudar a base (o lado, a pose, o espelho) ou o lado de uma ação: rode a conferência de TODAS as emendas com a base, nas duas mãos (na
  criatura, o `asEmendasComABaseFicamDoMesmoLado`).
- A ação nova entra na conferência: a lista do teste é a das ações do jogo, e não a das ações que o conserto tocou.
- O olho na vitrine não basta: a emenda dura de 0,12 a 0,2 s, e a vitrine mostra uma ação por vez, em laço.

## Os limites
- Medido nas ações da criatura (a V3: o formato 1 das ações sobre o PartPose). A animação que não volta a uma base (a de um tiro só) não
  tem emenda a conferir.
- A conferência é a conta sobre os JSON (os ângulos dos ossos), e não o desenho: os braços que a V2 monta com outra geometria vão pelo IK
  dos alvos e ficam fora da conta.

## De onde veio
[[../arquitetura/21-as-criaturas]] (as seções 7.6 e 7.10) · `mods/criaturas/src/test/java/com/devilsden/criaturas/JeitoDasAcoesTest.java` ·
o commit `b1249f9b` (a V3, a 2ª onda, 21/11/2026) · [[nada-com-cara-de-padrao]]
