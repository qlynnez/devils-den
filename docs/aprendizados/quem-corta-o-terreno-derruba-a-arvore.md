---
title: Feature que corta o terreno derruba a árvore inteira, senão o galho fica voando
atualizado: 04/10/2026
forca: ÚTIL
tema: jogo
responde: "a estrada (o prédio, a cratera) abre espaço no terreno" · "tem bloco solto no ar perto da obra" · "como limpar o chão para construir?"
---

## A regra
- Uma feature que tira blocos (o corte de uma estrada, o chão nivelado de um prédio) corta as
  árvores pela metade: o tronco sai, e o **galho de fora da área cortada fica no ar**.
- Ao tirar um **tronco** (tag `minecraft:logs`), derrube também os troncos **encostados** nele,
  inclusive na diagonal, até um limite de blocos. Não passe dos chunks vizinhos: na geração, só se
  escreve até 1 chunk de distância.
- O que a própria obra pôs (o poste da estrada) não entra na limpeza.

## O que foi medido
04/10/2026, as rodovias do M3a (mod Ruínas):
- **Antes**, na rodada 1 do roteiro m3a-estradas (foto m3a_corte), havia um bloco solto no ar
  acima do corte do morro, na Floresta Morta.
- **Depois**, com o "derrubar" (até 64 troncos por árvore), as fotos da rodada 2 não mostraram
  galho voando no corte nem na floresta.

## Como usar
- Toda limpeza de terreno: as ruínas e as vilas nivelando o chão (M3b), as crateras (M5).
- Mesma ideia para outros blocos presos a algo que saiu: um bloco que cai sozinho (areia, cascalho)
  na parede do corte pode desabar quando alguém mexer perto. Na estrada, isso é aceito.

## Os limites
- **Só pega o que já existe.** Uma árvore que nasce depois, num chunk vizinho ainda não decorado,
  pode pôr um galho em cima da estrada pronta.
- **Pode derrubar uma árvore vizinha** encostada na cortada. Com árvores esparsas, é raro.

## De onde veio
`mods/ruinas/.../estrada/Estrada.java` (limparAcima e derrubar) · [[../arquitetura/08-cidades-e-estradas]]
