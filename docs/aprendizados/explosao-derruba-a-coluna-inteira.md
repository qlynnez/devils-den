---
title: No estrago, a explosão derruba a coluna inteira acima dela; a laje só fica onde as paredes chegam
atualizado: 04/10/2026
forca: ÚTIL
tema: jogo
responde: "vamos explodir (desmoronar, destruir) prédios na geração" · "tem pedaço de parede ou de laje voando" · "como estragar um prédio sem bloco solto?"
---

## A regra
- Tirar só os blocos de dentro da esfera da explosão deixa a parede de cima **pendurada** sobre o
  buraco. Em cada coluna, a explosão corta no ponto mais baixo onde a esfera pega, e **tudo dali para
  cima cai junto**.
- A laje de dentro (o piso de cima, o telhado) só fica até a altura que as **quatro paredes em
  volta** (na mesma linha e na mesma coluna) ainda alcançam. Sem isso, sobra um pedaço de laje
  solto no meio de paredes que caíram.
- As duas contas usam só a ficha do prédio, as explosões e a semente: a coluna de um chunk concorda
  com a do vizinho, seja qual for gerado primeiro.

## O que foi medido
04/10/2026, as vilas do M3b (mod Ruínas):
- **PlantaDaVilaTest:** num sobrado com uma explosão na fachada, nenhuma coluna tocada pela esfera
  ficou com parede acima do ponto mais baixo dela.
- **As fotos das rodadas m3b-vilas:** vila de cima, de lado e na altura dos olhos, sem pedaço de
  parede ou de laje no ar.

## Como usar
- As metrópoles (M3c) e as crateras das bombas (M5): o mesmo Estrago serve, com explosões maiores.
- Pilares e cantos podem aguentar mais (no Estrago, 2 blocos a mais nos cantos), mas também caem
  inteiros acima do corte.

## Os limites
- **É uma aproximação de apoio.** A laje apoiada nas paredes dos quatro lados pode ainda vencer um
  vão grande; no olho, parece apoiada.
- **Não derruba o terreno.** A explosão só tira o prédio; buraco no chão é coisa das crateras (M5).

## De onde veio
`mods/ruinas/.../cidade/Estrago.java` · `PlantaDaVilaTest` · [[../arquitetura/08-cidades-e-estradas]]
