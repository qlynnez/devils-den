---
title: A conta não é o mundo: o que vai ao jogo se prova no que o mundo aceita
atualizado: 30/10/2026
forca: FORTE
tema: build
responde: "a conta diz que tem N, a foto mostra vazio" · "o teste conta os itens do plano" · "o item novo está no mundo?" · "pela conta está certo"
---

## A regra
Contar o que o plano QUER pôr não prova o que o mundo RECEBE. Entre a lista do plano e o bloco no mundo fica a
regra de colocação (a face firme embaixo, o ar livre, o chão que a obra fez), e ela recusa em silêncio. O teste
que prova uma colocação passa cada item pela mesma regra que o mundo usa, no chão que a obra constrói, e falha se
o item seria recusado; na dúvida, lê o save.

## O que foi medido
- **25/10/2026, o conserto da onda 1 da decoração 3:** o agente deu "a 1F está certa" pela conta, os miúdos do metrô
  da metrópole das fotos contados no plano.
- **As fotos de três estações:** o metrô saiu vazio. O save `teste_d3_conserto`, lido bloco a bloco em 30/10/2026:
  nas 106 seções do metrô geradas, nenhum miúdo de chão, só 4 relógios de parede.
- **A causa:** a plataforma de 37 das 42 estações da amostra é a meia-laje de baixo, e o `Mobiliar.cabe` pede a face
  firme embaixo, que a laje de baixo não tem. O miúdo da via ficava um bloco no ar: a base 10 dava o y do ar de cima
  do lastro.
- **A prova depois do conserto:** o `InterioresDoMetro.assentaNoPlano` passa cada miúdo pelo plano do chunk dele, o
  mesmo que o `ObrasDoMetro` constrói. Nas 4 metrópoles de teste, os 609 miúdos de chão assentam; antes, só 345.

## Como usar
- **Ao medir uma colocação nova:** além de contar no plano, chame a regra de colocação do mundo (o `Mobiliar.cabe`, o
  `Mobiliar.cabeNaLaje`, o suporte) sobre o chão que a obra faz de verdade. O número que vale é o dos aceitos.
- **Quando a conta e a foto discordam:** leia o save (a região, bloco a bloco) antes de mexer na câmera ou na busca.
- **Na entrega:** "N no plano" e "N no mundo" são frases diferentes; diga qual foi medida.

## Os limites
- **O chão do teste:** no relevo de mentira dos testes, o y é o do teste; no jogo, vale o da obra de verdade
  ([[o-chao-de-mentira-se-calibra-pelo-jogo]]).
- **A prova final:** continua sendo a foto num mundo novo ([[foto-de-mudanca-so-em-mundo-novo]]).

## De onde veio
`mods/decoracao` (o `InterioresDoMetro.assentaNoPlano`, o `Mobiliar.cabe`, o `Mobiliar.cabeNaLaje`) ·
[[../arquitetura/05-ferramentas-de-teste]] ("O metrô vazio nas fotos") · [[../arquitetura/11-o-metro]] ·
[[conserto-do-metro]]
