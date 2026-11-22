---
title: O que passa do bloco se confere no fim, contra tudo o que já está; a penetração é a distância de empurrar para fora
atualizado: 22/11/2026
forca: FORTE
tema: jogo
responde: "o extintor dentro da cadeira" · "um móvel entrou no outro" · "a porta aberta atravessa a mesa" · "o tombado deita dentro da cama" · "a frente nova precisa conferir o vizinho no pôr?" · "quanto uma caixa entra na outra?"
---

## A regra
- Quem põe um móvel confere só o que existe NAQUELA hora. O passe de depois (outra frente, outro estado, a variante sorteada no fim) põe o
  vizinho sem olhar o de antes, e a briga passa calada. A briga de dois modelos se confere UMA vez, no fim, contra tudo o que foi posto,
  pela caixa real de cada modelo (com o giro dos elementos), e não por um sinal do móvel (o `passaDoBloco`) nem no pôr.
- A medida de quanto uma caixa entra na outra é a DISTÂNCIA DE EMPURRAR uma para fora da outra (o eixo separador, nos eixos do mundo
  também), não o comprimento da interseção: com uma dentro da outra, as duas divergem.

## O que foi medido
- **22/11/2026, a frente B4 dos ajustes da Alpha:** o print do dono, o extintor da parede 1,0 px dentro do encosto da cadeira de pressão.
  O de parede da parte 2 conferia a célula vazia; a cadeira veio na parte 3 (a 4S), sem olhar o de cima. No save do dono, 20 pares em
  3.108 blocos da decoração, em 5 famílias (a porta aberta, o tombado, o de parede em cima do que passa do bloco, as cédulas, os de parede).
  O passe final do `Interiores` (o `nadaDentroDeNada`, depois de todas as frentes) deixou zero nas amostras: 178 brigas nos 840 prédios
  dos 20 tipos e 555 nos 2.440 das frentes, resolvidas voltando o estado (563) ou tirando a peça (131).
- **A medida:** a porta da geladeira aberta atravessa o tampo de 1,5 px da mesa de jantar. A interseção nos eixos do mundo dava 1,5 px;
  empurrar a porta para fora do tampo pede 7,89 px (o escopo media assim). A caixa fina inteira dentro da outra só se vê pela distância de
  empurrar.

## Como usar
- A frente nova que põe decoração não confere o vizinho no pôr: o passe final resolve (primeiro volta o estado, depois sai o de menor
  prioridade). O modelo novo pede o `python lab/caixas_reais.py` (o `BlocosDaDecoracaoTest` reprova a tabela velha).
- O que é de propósito (as fileiras que emendam, os dominós, a camada do chão) entra na lista de exceções do `CaixasDaMobilia`, com o porquê.
- Para medir num save: `python lab/caixas_reais.py --conta <pasta do mundo>`.

## Os limites
- Só a decoração contra a decoração: a parede, o chão e os emprestados das Ruínas e dos Carros são outra conta (a do Volume e do mundo).
- A lista de saída que não passa pelo `parteDois` (a base, a indústria, a rua) precisa do mesmo passe no fim dela.

## De onde veio
O `Interiores.nadaDentroDeNada` e o `CaixasDaMobilia` · o pedido `docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/B4.md` e a seção B4
do `escopo.md` · [[o-envelope-do-cubo-inclinado-e-maior-que-o-cubo]] · [[o-tombado-gira-na-beira-do-lado-da-queda]] ·
[[../arquitetura/14-a-decoracao]]
