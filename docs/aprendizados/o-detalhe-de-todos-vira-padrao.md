---
title: O detalhe que todos de um tipo têm, no mesmo lugar, vira padrão (o dono vê a repetição)
atualizado: 13/11/2026
forca: FORTE
tema: jogo
responde: "todas as torres com…" · "todo prédio destruído perde o alto" · "um enfeite para todos os X" · "isso está com cara de padrão"
---

## A regra
- Um detalhe que **todos os objetos de um tipo** têm, no mesmo lugar, vira padrão visível, mesmo
  quando a quantidade agrada. A lógica do gerador pode ser padronizada; a impressão do jogador não
  ([[nada-com-cara-de-padrao]]).
- Faça do detalhe uma **chance por objeto**, com o lugar e o tamanho sorteados (qualquer andar,
  qualquer lado). O grau de estrago (o índice de destruição) muda a chance, não a regra.
- **Meça a variedade** no teste: quantos têm, onde aparece (por exemplo, por terço da altura) e
  quantos não têm.

## O que foi medido
06/10/2026, as torres do M3c3 (mod Ruínas):
- **Antes:** todo prédio alto com estado abaixo de 0,6 perdia o alto e mostrava o aço lá em cima; na
  metrópole, quase todas as torres. O dono achou a quantidade de aço "excelente", mas não "em todas
  elas", e não "apenas nos andares superiores".
- **Depois** (ArquitetoTest, 120 torres de 18 andares, estado 0,2 a 0,8): 76 com o aço no terço de
  cima, 81 com o aço nos dois terços de baixo, 13 sem aço à mostra. O aço mais baixo de cada uma
  ficou no terço de baixo em 51, no do meio em 42 e no de cima em 25. Dos prédios de andares, 6,6%
  desabaram de um lado (500 sorteados). No jogo (mundo teste_m3n), a torre de 28 andares que antes
  tinha a fachada inteira ganhou uma ferida no meio.
- **12/11/2026, a frente 4R (o posto repetido):** o medidor (o `VariedadeTest`) pegou dois postos de saúde com a mesma fachada na
  mesma caminhada. Agora a fachada varia: as janelas a cada 2 ou 3, a marquise curta, longa ou nenhuma.

## Como usar
- Antes de mostrar as fotos, procure o que se repete igual em todos (o mesmo enfeite no mesmo lugar,
  o mesmo estrago na mesma altura).
- Nos próximos marcos: os carros abandonados (M4), as crateras (M5), a flora (M7). Nem todos os
  carros com a porta aberta, nem todas as crateras do mesmo tamanho.
- O desgaste espalhado por igual na superfície é o mesmo erro em pequeno (a ferrugem em manchas vira
  camuflagem): [[a-mancha-grande-vira-pele-de-onca]].

## Os limites
- A chance alta demais volta a ser padrão ("quase todos"); a baixa demais some ("nunca vi"). O dono
  pediu o meio: "não muito frequentemente, mas também não tão raro a ponto de nunca ver".
- A lógica pode continuar igual para todos (o mesmo sorteio): o que não pode é o resultado sair igual.

## De onde veio
`mods/ruinas/.../cidade/Arquiteto.java` (estrago) · fotos da rodada m3c3-ajustes ·
[[../arquitetura/08-cidades-e-estradas]] · [[../design/01-capitulo-1-ambientacao]]
