---
title: A conta põe a peça e a foto não mostra: leia o save antes de mexer no código
atualizado: 13/11/2026
forca: ÚTIL
tema: jogo
responde: "a peça não apareceu na foto" · "a busca achou, mas a foto mostra o chão" · "a peça está mesmo no mundo?" · "o ler_save.py"
---

## A regra
- Quando a conta diz que a peça está lá e a foto não a mostra, leia o save da rodada antes de mexer no código: o bloco e o estado, na
  posição que o log da busca deu.
- Sem o bloco no save, o defeito é a construção: a peça não nasce no mundo. Com o bloco, o defeito é o modelo ou a foto: a peça está lá
  e não se vê.

## O que foi medido
- **12/11/2026, a frente 4R (o bloco no lugar):** o save da rodada `d3-4r_b` provou a pilha de cones tombada NO LUGAR, mas o modelo
  deitado (a tombada e a com um caído) estava inteiro abaixo do chão, e o frade rolado, meio enterrado. Os dois foram consertados no
  gerador, e a conferência do `lab/gera_4r.py` recusa o modelo enterrado.
- **12/11/2026, a frente 4R (o bloco que não existia):** o sinal de mastro de aviso não saía em foto nenhuma, e o save não tinha o
  bloco: a construção não chegava lá. O conserto foi a construção, até o raio + 1000, e o save da rodada `d3-4r_g` provou o mastro e a
  cabeça no lugar.

## Como usar
- Rode o `ler_save.py` (a pasta do integrador, `C:/Users/pedro/.devilsden-build/integrador/`) no save da rodada, na posição que o log da
  busca deu.
- Com o bloco no lugar e nada na foto, olhe o modelo (enterrado, fora do bloco, a UV: [[a-uv-fora-do-quadro-le-o-vizinho]]) e o
  enquadramento.
- Sem o bloco, olhe a construção: o alcance, a ordem e quem apaga depois.

## Os limites
- O save só prova alguma coisa se for de uma rodada em mundo novo ([[foto-de-mudanca-so-em-mundo-novo]]).

## De onde veio
O `ler_save.py` do integrador · a frente 4R no `docs/design/estudos/decoracao3/LEIA.md` · [[a-conta-nao-e-o-mundo]]
