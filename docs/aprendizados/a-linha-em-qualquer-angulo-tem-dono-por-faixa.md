---
title: O que segue a estrada em qualquer ângulo não emenda com peça presa ao meio do bloco; emenda com um dono por faixa e a junta pela borda dividida
atualizado: 22/11/2026
forca: FORTE
tema: jogo
responde: "a defensa (o muro, a cerca, a barreira) não se conecta na diagonal" · "vou girar a peça de 22,5 em 22,5 graus para seguir a rodovia" · "na estrada torta saiu a escada" · "o pedaço de um bloco começa de lado em relação ao do vizinho" · "nas subidas sobra o degrau" · "vou fazer os bloqueios seguirem a rodovia torta" · "a existência pela conta pura do chão cru"
---

## A regra
- A peça que é a MESMA caixa em todo bloco, presa ao meio dele e só girada (o JSON gira de 22,5 em 22,5: a lição
  [[o-giro-do-modelo-so-tem-cinco-angulos]]), só emenda a 0°, a 90° e na diagonal exata de 45°. Na estrada em qualquer outro ângulo, o
  meio de cada bloco fica até 8 px fora da reta e as pontas não se encontram (o dente de serra); a faixa de colunas pega dois blocos no
  mesmo x (a escada); e cada bloco fica num nível (o degrau na subida).
- O que emenda é o princípio dos trilhos: a LINHA verdadeira (a paralela ao eixo da estrada), as JUNTAS onde ela corta cada x inteiro (no
  segmento de eixo maior x) ou cada z inteiro, e UM DONO por pedaço (a coluna do ponto da linha no meio da faixa). A junta sai só dos dados
  do segmento: os dois vizinhos, cada um no seu chunk, acham o mesmo número. A peça de cada dono vai de junta a junta, e a altura sai de
  uma conta contínua (o greide), nunca do bloco.
- A GEOMETRIA é conta pura; a EXISTÊNCIA de cada pedaço pode (e, onde a estrada atravessa o que o chão cru não vê, deve) ler o mundo da
  PRÓPRIA coluna dona: o chão que a obra já leu. A ponta de cada lado não se decide na geração (o chunk do vizinho pode nem existir): o
  desenho a decide pelo vizinho que ESTÁ (de pé: continua; sem ele: a ponta ou o corte).
- O desenho de junta a junta em qualquer ângulo é do block entity (a ficha com os pontos, como a lança da cancela, o arame da cerca e a
  defensa) ou do modelo assado em código (os trilhos, com os estados contados: nunca uma propriedade de muitos valores).

## O que foi medido
22/11/2026, o escopo dos ajustes da Alpha (a seção B3) no save do dono: 856 defensas em 107 fileiras; 71% a ±22,5°; das 661 emendas, 504
abriam (76%), 497 nas fileiras tortas; no eixo, 144 de 160 fechavam; 52 (8%) com o degrau. Depois do conserto (a frente B3, o
`DefensaContinuaTest`, nas rodovias do mundo do hash): 48.048 pedaços em 13 rodovias, nenhum sem dono, repetido ou fora do acostamento;
47.263 juntas iguais pelos dois vizinhos em janelas diferentes; os cantos de cada emenda a menos de 1e-4 bloco; a inclinação da lâmina
nunca passa a do greide.

A 1ª versão decidia a existência pela conta pura do chão cru (o `getBaseHeight` do greide), para os dois vizinhos acharem o mesmo sem o
mundo. A revisão da junção 30 (22/11/2026) achou os dois preços: o chão cru não vê o cânion, a ravina nem a cratera, e a defensa sumiu das
pontes deles (na curva torta do print do dono, 62 de 334 defensas a menos nas 21 regiões da rodada); e cada medida custa ~2 ms (~32 por
chunk de rodovia, ~64 a 200 ms). Com a existência pela coluna e a ponta pelo vizinho que está, nenhuma medida e a ponte da ravina de volta.
Os números e as fotos: [[../arquitetura/08-cidades-e-estradas]], "A defensa contínua".

## Como usar
- Para qualquer coisa que corre ao longo da estrada (a defensa, uma mureta, uma cerca, a barreira em chicana, os sacos de areia): a linha,
  as juntas pelo eixo maior de cada segmento, um dono por faixa, a troca de eixo perto de 45° num pedaço só (da última junta de x à
  primeira de z). O molde é o `TracadoDaDefensa` (as Ruínas).
- A existência: pelo chão que a obra já leu na coluna dona (nunca uma medida do chão cru por coluna: ~2 ms cada). O que fica em volta e
  depende dela (a outra coluna da faixa, o poste no mesmo lugar) pergunta pela mesma regra, com o chão dela.
- A ponta: no cliente, pelo bloco do vizinho (o fim padrão da ficha só quando ele não está).
- O teste prova a emenda sem o jogo (a saída de um é a entrada do vizinho calculado pela janela do chunk dele, e os cantos da seção
  coincidem) e passa pelas colunas de verdade da obra (o `Estrada.colunas`), não só pelo traçado.

## Os limites
- Peças de blocos cheios (a mureta de concreto da ponte) fazem a escada normal de blocos na diagonal: não há lâmina para emendar.
- O dono garante um bloco por faixa da MESMA estrada; no cruzamento, a coluna pode ser de outra (o vizinho falta, e a ponta desce).
- O block entity tem custo por quadro e distância de desenho (até 256 com a `GuardaDoQuadro`); a medida da defensa está no doc 08.
- O servidor não confere o vizinho: a colisão é a das pontas continuando.

## De onde veio
[[../arquitetura/08-cidades-e-estradas]] ("A defensa contínua") · [[../arquitetura/10-a-ferrovia]] (o dono e a via contínua) ·
`docs/design/estudos/alpha-jogavel/ajustes-22-11/escopo.md` (a seção B3) · `mods/ruinas/src/main/java/com/devilsden/ruinas/estrada/TracadoDaDefensa.java` ·
`mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/DefensaContinuaTest.java` · [[o-giro-do-modelo-so-tem-cinco-angulos]]
