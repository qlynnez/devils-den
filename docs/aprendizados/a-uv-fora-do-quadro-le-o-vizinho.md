---
title: A face sem a UV explícita de um elemento que passa do bloco lê o vizinho no atlas
atualizado: 21/11/2026
forca: FORTE
tema: jogo
responde: "apareceu roxo e preto num pedaço do modelo" · "a textura saiu cortada ou de outro bloco" · "o elemento passa da borda do bloco" · "o gerador do modelo"
---

## A regra
- Num modelo do jogo, a face sem `uv` pega a UV pela posição do elemento. Se o elemento passa do bloco (de 0 a 16), essa UV sai do
  quadro da textura, e o jogo lê o vizinho no atlas: o roxo e preto, ou um pedaço de outra textura.
- Todo elemento que passa do bloco leva a `uv` explícita em cada face, dentro de 0 a 16. O gerador confere antes de escrever e recusa a
  UV de fora.

## O que foi medido
- **10/11/2026, a frente 4R:** na 1ª rodada, as folhas da porta giratória do banco saíram em roxo e preto. A UV pela posição do
  elemento que passa do bloco lia o vizinho no atlas. O conserto: o `r4_base.uv_dentro` deu a UV explícita a 152 modelos da 4R, e a
  conferência do `lab/gera_4r.py` recusa a UV fora do quadro.
- **12/11/2026, a frente 4A, o mesmo defeito por outro caminho:** a UV que o gerador calculava saía do bloco e cortava a textura na
  metade de cima: a tela do console de radar, o leque do expositor tombado, os cacos da torre de perfumes ([[o-icone-pequeno-engana]]).
- **13/11/2026, fora da 4R:** a mesma conferência acha 106 modelos de outras frentes com a UV fora do quadro por mais de 1 px. São a
  banca de jornal (36), a caçamba de entulho (30), a correia (~21), a defensa metálica (8) e a máquina de bilhetes (4). Ficam para a
  autoauditoria.
- **13/11/2026, a frente 4D (o elemento DENTRO do bloco também):** a textura de frente desenhada para o quadro inteiro mostrou só o
  pedaço que corresponde à posição do elemento: a face pequena recorta a textura, e o desenho sai cortado. É o mesmo defeito que a 4A
  achou na tela do console ([[o-icone-pequeno-engana]]). A saída é a mesma: a `uv` explícita (ou `uvs`) na face, ou as peças em relevo.
- **13/11/2026, a autoauditoria final (os modelos das outras frentes):** os 106 modelos com a UV fora do quadro por mais de 1 px (a
  banca de jornal 36, a caçamba de entulho 30, a correia ~21, a defensa metálica 8, a máquina de bilhetes 4) e os 240 com algum pedaço fora
  foram a 0. Só a `uv` de 2.046 faces mudou, e os geradores das Ruínas agora recusam a UV de fora (o `lab/uv_no_quadro.py`; 11 geradores de
  outros mods ainda sem a recusa, anotados no doc 05). As fotos de antes e depois mostram a banca e a caçamba sem as manchas do vizinho.

## Como usar
- No gerador, dê a `uv` explícita a toda face de elemento que passa do bloco e confira antes de escrever: a UV fica dentro de 0 a 16.
- Na foto, um pedaço do modelo em roxo e preto, ou com a textura de outro bloco, é este defeito. O bloco inteiro roxo e preto é a
  textura ou o modelo que falta.

## Os limites
- O elemento inteiro dentro do bloco não lê o vizinho, mas mostra só o pedaço da textura que fica na posição dele: a textura desenhada para a face inteira sai cortada (a 4A e a 4D). Dê a `uv` explícita também aí, quando a face for menor que o desenho.

## De onde veio
O `lab/r4_base.py` (o `uv_dentro`) e a conferência do `lab/gera_4r.py` · a frente 4R no `docs/design/estudos/decoracao3/LEIA.md` ·
[[o-icone-pequeno-engana]]

Onde valeu de novo: [[../arquitetura/21-as-criaturas]] (o formato 1 da biblioteca de peças da criatura, a 2.4).
