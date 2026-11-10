---
title: O desenho cru da cidade tem leitores: peça nova no desenho fica fora do que a queda e o medidor leem
atualizado: 06/11/2026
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
- **31/10/2026, a frente 2A (as receitas da decoração):** o mesmo vale fora do desenho da cidade. As provas das frentes de antes (a
  `DigitaisDa2STest`, três do `InterioresTest` e a da 1R) liam as receitas que a 2A muda e quebrariam por um motivo que não é delas;
  passaram a ler a regra de antes da 2A (a `RegraDa2A`).
- **31/10/2026, a frente 3R (o andaime, o tapume, o coreto e os cartazes):** as peças no desenho mudavam o sorteio do estrago. Entraram no
  fim do `Arquiteto.projetar`, pelo `Obras3R.depoisDoEstrago`: o prédio que a queda pegou fica sem a 3R, e o Volume não muda de tamanho.
  Nas receitas, a 2S e a 2A passaram a ler a regra de antes da 3R (o coreto).
- **05/11/2026, a frente 3I (o mesmo vale fora do desenho):** a lista do lixo da rua (o `LixoNasRuas.focosDoChunk`) é lida pelo
  medidor de repetição (a fonte `lixo`, a `Coleta` do dev), que separa o lixo pela distância ao ponto de coleta. Os objetos perdidos
  da 3I (o guarda-chuva e o calçado, longe da lixeira de propósito) caíram no `foco_solto`, e o build inteiro furou a
  complementaridade (68, o limite 0) depois de todos os testes da decoração passarem. O conserto foi no leitor: a família `perdido`.
  Antes de acrescentar à lista de alguém, procure quem a lê (`grep` pelo método) e decida como cada leitor conta o novo.
- **06/11/2026, a frente 4C (as provas de antes, agora no Carros):** o `CarroPartidoTest` (a prova da parte 3) lia a regra de antes
  da 2C e da 3C, não a da 4C: as trocas no lugar da 4C (a viatura com os acessórios, o jipe carregado) apareciam como "os de antes
  mudaram". O `NoPresidioTest` procurava a viatura do bloqueio igual à do `NoPresidio`, e a 4C põe nela os acessórios. A prova do
  limite da 2C rodava com a 4C ligada nos dois lados: com a 2C desligada, a frota da 4C ocupava as baias que a 2C enche. Os testes
  parciais passavam; o build inteiro achou. O conserto: o `RegraDa4C.naRegraDeAntes` nessas provas. Antes do build, procure as provas
  das frentes de antes (`grep naRegraDeAntes` e `veiculosDoChunk` nos testes) e ponha nelas a sua regra de antes.

## Como usar
- Antes de pôr uma peça no desenho, procure quem chama o `Arquiteto.desenhoCru` e decida, para cada leitor, se ele deve vê-la.
- A prova: o `HASH_DOS_PLANOS` e o `HASH_DOS_DESENHOS` de antes exatos, e a prova do limite nos desenhos (só as células da peça mudam).
- Quando a queda mudar sem que a frente mexa nela, olhe primeiro o que entrou no desenho cru.
- Outra saída: pôr a peça DEPOIS do estrago, no fim do projeto (a 3R). Os leitores do desenho cru não a veem.

## Os limites
- O desenho sem a 2R é de uma frente: a próxima que puser peça no desenho precisa da mesma separação. Nas receitas, a prova de uma
  frente de antes lê a regra de antes de cada frente que veio depois dela.

## De onde veio
[[../arquitetura/08-cidades-e-estradas]] ("A frente 2R da cidade", o quartel e a delegacia) · o `Arquiteto.desenhoCruSemA2R`, o
`CorteDaQuedaTest` e o `QuedaNaMetropoleTest` · as frentes 2R e 2A no `docs/design/estudos/decoracao3/LEIA.md`
