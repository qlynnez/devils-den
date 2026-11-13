---
title: A conta não é o mundo: o que vai ao jogo se prova no que o mundo aceita
atualizado: 13/11/2026
forca: FORTE
tema: build
responde: "a conta diz que tem N, a foto mostra vazio" · "o teste conta os itens do plano" · "o item novo está no mundo?" · "pela conta está certo" · "a peça planejada não nasceu" · "sumiu na meia laje"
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
- **30/10/2026, a frente 2R (a tampa de bueiro):** a tampa era planejada nas ruas pela conta, mas a Estrada cobre parte da
  pista de terra (a cobertura, o buraco, a borda esfarelada), e ali a tampa não nasceu: a foto `d3r_b_tampa` mostrou a rua
  coberta de terra, sem a tampa. O conserto: a tampa só onde a Estrada põe o asfalto, pela mesma conta do `Estrada.pista`
  (3.910 tampas de ferro; antes da regra, 4.251; [[../arquitetura/08-cidades-e-estradas]], "A frente 2R da cidade").
- **30/10/2026, a frente 2C (a pista de meia laje):** a pista da rodovia sobe em meia laje (meio bloco acima do chão), e a regra do mundo
  descarta o que ficaria no ar: a peça de veículo mais baixa que meio bloco perdia a célula do meio (25 de 62 peças; o teto e as portas do
  carro cortado no resgate não apareciam no jogo), e o miúdo, que pede a face firme, nunca nascia na pista (o desencarcerador do resgate).
  Os testes passavam porque o chão deles era inteiro. Os consertos: a peça baixa ganha a célula do meio (o `Estacionar.celulaDoMeio`), e o
  desencarcerador e os cones vão só para uma coluna de topo inteiro, ao lado do carro ou no acostamento (o `Resgates.chaoInteiro`: nas 20
  cenas da amostra, os 82 miúdos em topo inteiro e o desencarcerador em todas). Na encosta, os pertences do bloqueio procuram o chão a até
  2 blocos da altura da conta ([[../arquitetura/09-os-carros]], "A decoração parte 3, a frente 2C").
- **31/10/2026, a frente 3R (a rua, a obra e a rodovia):** três coisas que a conta não via, e só as fotos acharam: a laje de baixo da rua
  de meio bloco recusava a peça (agora vira laje dupla debaixo dela); a cruz caía na coluna da defensa e era recusada (agora não nasce
  onde a defensa está); e 4 das 19 cruzes da conta e a defensa amassada do contrato caíam dentro das cidades das pontas (o
  `Defensas.naCidadeDaPonta` as tira de lá).
- **10/11/2026, a frente 4A (a asa, a meia laje e a laje da rua):** quatro peças que a conta punha e o mundo trocava ou recusava. O
  macaco erguido com a sapata ia no meio do hangar, e o mundo, sem a asa em cima, o trocava pelo comum: quase nenhum ficava. Agora ele é
  a conta do MUNDO, pelo plano dos aviões (o `Aeroporto4A.debaixoDasAsas`: em 60% dos hangares com o avião, nas células com a asa a 2
  blocos). A lixeira de inox da estação de meia-laje era recusada: agora cada lixeira do metrô passa pelo plano do chunk (o
  `InterioresDoMetro.assentaNoPlano`). A do ponto da avenida caía na frente do banco, na laje do asfalto: agora vai na ponta da
  plataforma, de lado do banco. E a lixeira do mercado da 1ª busca caía no entulho do estrago (no save, a rocha destruída), e o mundo a
  recusa, como deve.
- **10 a 13/11/2026, a frente 4R (as obras que dependem do terreno):** a conta põe a pista de obstáculos e o pórtico caído, as macas,
  o extintor dos tanques, o tombador erguido e o torto, a caçamba da oficina (só nas minas grandes), o auto de linha e o sinal caído. O
  jogo não os achou a até 32.000 blocos de duas origens: as bases e as minas dependem do terreno, e as fotos deles são as da vitrine.

## Como usar
- **Ao medir uma colocação nova:** além de contar no plano, chame a regra de colocação do mundo (o `Mobiliar.cabe`, o
  `Mobiliar.cabeNaLaje`, o suporte) sobre o chão que a obra faz de verdade. O número que vale é o dos aceitos.
- **Quando a conta e a foto discordam:** leia o save (a região, bloco a bloco) antes de mexer na câmera ou na busca.
- **Na entrega:** "N no plano" e "N no mundo" são frases diferentes; diga qual foi medida.
- **A peça que vai sobre a obra de outro** (a tampa na pista da Estrada): planeje pela regra de quem escreve aquele chão no
  mundo, não pela planta.
- **O chão que sobe em meia laje** (a pista da rodovia, a plataforma do metrô): ponha a meia laje no chão do teste e passe a peça pela
  regra do mundo; o que é mais baixo que meio bloco, ou pede a face firme, não nasce ali.

## Os limites
- **O chão do teste:** no relevo de mentira dos testes, o y é o do teste; no jogo, vale o da obra de verdade
  ([[o-chao-de-mentira-se-calibra-pelo-jogo]]).
- **A prova final:** continua sendo a foto num mundo novo ([[foto-de-mudanca-so-em-mundo-novo]]).

## De onde veio
`mods/decoracao` (o `InterioresDoMetro.assentaNoPlano`, o `Mobiliar.cabe`, o `Mobiliar.cabeNaLaje`) ·
[[../arquitetura/05-ferramentas-de-teste]] ("O metrô vazio nas fotos") · [[../arquitetura/11-o-metro]] ·
[[conserto-do-metro]]
