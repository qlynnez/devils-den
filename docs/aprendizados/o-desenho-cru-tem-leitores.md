---
title: O desenho cru da cidade tem leitores: peça nova no desenho fica fora do que a queda e o medidor leem
atualizado: 30/10/2026
forca: FORTE
tema: jogo
responde: "vamos pôr a peça no desenho do prédio" · "os planos da queda mudaram" · "o HASH_DOS_PLANOS mudou" · "a silhueta mudou sem a gente mexer nela" · "por que a queda mudou se a frente é da rua?"
---

## A regra
O desenho cru do `Arquiteto` (o prédio antes do estrago) não é só da obra: a varredura da queda na metrópole o lê para planejar o
corte, e o medidor de variedade o lê para as silhuetas. Uma peça posta no desenho (a sirene na torre, o poste de descida, uma parede)
muda os planos da queda e as silhuetas, e as digitais de antes quebram por um motivo que não é da frente. Peça nova no desenho entra
de um jeito que os leitores não vejam: eles leem o desenho SEM ela (o `Arquiteto.desenhoCruSemA2R`), ou ela entra depois do sorteio.

## O que foi medido
- **30/10/2026, a frente 2R (o quartel e a delegacia):** a sirene da torre, o poste de descida e as paredes de cima da delegacia
  entraram no desenho. Nos 300 desenhos do hash de antes, só o quartel e a delegacia mudaram (a prova do limite). Mas a varredura da
  queda e o medidor liam o desenho cru: com as peças miúdas, os planos da queda e as silhuetas mudariam. O conserto: os dois leem o
  `Arquiteto.desenhoCruSemA2R`; o `HASH_DOS_PLANOS` ficou o de antes (`0x1670BCC282AA849E`), e o `HASH_DOS_DESENHOS` também.

## Como usar
- Antes de pôr uma peça no desenho, procure quem chama o `Arquiteto.desenhoCru` e decida, para cada leitor, se ele deve vê-la.
- A prova: o `HASH_DOS_PLANOS` e o `HASH_DOS_DESENHOS` de antes exatos, e a prova do limite nos desenhos (só as células da peça mudam).
- Quando a queda mudar sem que a frente mexa nela, olhe primeiro o que entrou no desenho cru.

## Os limites
- O desenho sem a 2R é de uma frente: a próxima que puser peça no desenho precisa da mesma separação.

## De onde veio
[[../arquitetura/08-cidades-e-estradas]] ("A frente 2R da cidade", o quartel e a delegacia) · o `Arquiteto.desenhoCruSemA2R`, o
`CorteDaQuedaTest` e o `QuedaNaMetropoleTest` · a frente 2R no `docs/design/estudos/decoracao3/LEIA.md`
