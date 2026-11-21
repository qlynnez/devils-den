---
title: A convenção do sinal mora num lugar só; a fórmula de fora é convertida para ela e conferida nos cantos
atualizado: 21/11/2026
forca: FORTE
tema: jogo
responde: "a fórmula do desenho diz +, o código diz -" · "o carro ficou com uma roda no ar" · "o teste passa e a foto mostra o carro torto" · "vamos inclinar (girar) mais uma coisa"
---

## A regra
- Cada pose tem UMA convenção de sinal, escrita num lugar só. No mod Carros é a Postura: a rolagem
  positiva DESCE o lado direito do veículo (girarZ(-rolagem)); a inclinação positiva levanta a frente.
- A fórmula que vem de fora (um desenho, outro agente, um tutorial) foi escrita na convenção de quem a
  escreveu. Antes de usar, converta para a convenção da casa, e diga no comentário de qual veio.
- Confira pela geometria, não pelo sinal: ponha a pose num caso torto (o carro girado na subida, não
  o reto) e meça os quatro cantos de baixo contra o chão. O teste que só olha o caso fácil (o carro
  alinhado com a rua) não vê o sinal trocado, porque ali o termo errado vale zero.

## O que foi medido
06/10/2026, o ajuste do M4a (a subida que o dono viu "invertida, levitando"):
- **Antes:** o Frota calculava a rolagem do carro torto na subida com o sinal da fórmula do desenho da
  inclinação, que supunha que a rolagem positiva LEVANTA a direita. A Postura faz o contrário. Num sedã
  numa subida de 6 graus, em 4 direções de estrada e com o giro de 0 a 360, os quatro cantos de baixo
  ficavam até **0,366 bloco** fora do plano da rua: uma roda no ar e a outra no asfalto. O teste da
  subida passava, porque só olhava os carros com |cos rumo| >= 0,95 (os alinhados).
- **Depois:** com o sinal convertido (atan(+sobe·sen giro)), os cantos ficam a 0,0 do plano. O teste
  novo (CarrosTest.oBatidoNaSubidaApoiaAsQuatroRodas) mede os quatro cantos dos batidos de lado para a
  subida (|sen rumo| > 0,5) e exige que caibam em 0,05 bloco.
- **14/11/2026, a última passada da autoauditoria final:** o dono da via do metrô grava o nível da borda MAIS BAIXA do bloco (o
  `GeometriaDoTrilho.dono`: a rampa soma só do lado que sobe), e o `Metro4R.nivel` somava a meia rampa com o sinal. Na rampa de descida,
  o terceiro trilho ficava 2 px baixo no meio do bloco, e o teste aceitava 2 px com um porquê errado. O conserto: o módulo da rampa; o
  teste trava no arredondamento (0,5 px; 1.400 das 1.651 peças exatas).

## Como usar
- Ao escrever uma pose nova (a moto no descanso, o veículo no barranco, um braço que gira), parta da
  Postura e do comentário dela; uma fórmula copiada de um desenho é convertida antes.
- O teste de uma pose sempre inclui o caso torto e mede os cantos (ou o ponto que encosta), não o
  ângulo.

## Os limites
- A conferência pelos cantos vale para o que se apoia num plano. No degrau de meio bloco (a laje), os
  cantos não encostam todos ao mesmo tempo: compare com o plano liso da subida, não com os degraus.

## De onde veio
`mods/carros/src/main/java/com/devilsden/carros/Frota.java` (carroCom) ·
`mods/carros/src/main/java/com/devilsden/carros/Postura.java` · [[../arquitetura/09-os-carros]] ·
[[o-modelo-invertido-inverte-a-rotacao]]

Onde valeu de novo: [[../arquitetura/21-as-criaturas]] (a pose do corpo da criatura conferida pela geometria, a 2.5).
