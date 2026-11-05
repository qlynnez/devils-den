---
title: No Volume do prédio, o NADA também é vazio: a busca que pede o AR perde o vão entre as árvores do parque
atualizado: 05/11/2026
forca: ÚTIL
tema: jogo
responde: "o parque não tem nenhum" · "a árvore nunca recebe" · "a busca das células vazias acha pouco"
---

## A regra
- O Volume tem dois vazios: o AR (posto de propósito, o que limpa) e o NADA (o que a Construcao não toca: o chão e o ar de antes ficam).
- Quem procura a célula vazia ao lado de uma peça aceita os dois. Quem procura o CHÃO firme pede a peça sólida (`Peca.solida()`), nunca
  "não é ar": o NADA embaixo é o terreno, que a conta não sabe.

## O que foi medido
- **05/11/2026, a frente 3I:** a busca dos ganchos (a sacola no tronco morto do parque) pedia a célula de AR ao lado do tronco: o parque,
  que é quase todo NADA, deu 5 células em 7 cidades e nenhuma sacola. Aceitando o NADA, 11 sacolas no tronco; o chão da base passou a
  ser o sólido.

## Como usar
- Antes de escrever a busca no Volume, decida se ela procura o vazio (o AR e o NADA) ou o firme (a peça sólida).
- Se a busca acha muito menos do que a conta espera num lugar aberto (o parque, o pátio), suspeite do NADA.

## Os limites
- A conta não sabe o que o NADA tem no mundo (pode ser o terreno, uma árvore, o ar): a peça posta nele passa pela regra de colocação do
  mundo ([[a-conta-nao-e-o-mundo]]).

## De onde veio
O `Rua3I` (os ganchos, a base 4) · o `Frente3ITest` · [[../arquitetura/14-a-decoracao]] · [[../arquitetura/08-cidades-e-estradas]] · a
frente 3I no `docs/design/estudos/decoracao3/LEIA.md`
