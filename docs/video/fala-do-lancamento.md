---
title: A fala do lançamento — o vídeo do dono para a câmera, com os trailers na metade de baixo
atualizado: 25/12/2026
cobre: o pedido, a análise, o plano, o levantamento e o registro do vídeo em que o dono fala para a câmera sobre o lançamento (o template de 118,3 s, com o rosto em cima e a metade de baixo preta), preenchido embaixo com os planos do Reel 01, do Trailer 2, da Demonstração 1 e do Trailer 3
---

# A fala do lançamento

## 1. O pedido (o dono, 25/12/2026)

O dono gravou um vídeo falando para a câmera, já pré-editado com os cortes do que ele queria dizer: `Template Vídeo do
Lançamento.mp4`, nos Downloads. A metade de cima tem o rosto dele, e a de baixo é "literalmente um quadrado preto". O pedido é
pegar o conteúdo que já foi produzido e pôr embaixo, para preencher o tempo do vídeo, com cenas de dentro do jogo e trechos dos
trailers. Se faltar tempo, entram imagens das pranchas. O vídeo já está no 9:16 do Instagram.

## 2. A análise

- **O template (medido em 25/12/2026):** 1080 x 1920, 30 quadros/s, 118,3 s, o som do dono em AAC estéreo. A metade de baixo é
  preta, das linhas 960 a 1919, em todos os quadros conferidos (1, 20, 40, 60, 80, 100 e 117 s).
- **O que cabe embaixo:** uma faixa de 1080 x 960. Os trailers são verticais (1080 x 1920), então cada plano entra recortado
  na faixa do meio (as linhas 480 a 1439), sem esticar. Saem desse recorte o texto do alto e o @ do dono, que já está na fala.
- **O material:** os planos medidos pela diferença entre quadros. Ficaram de fora a introdução de fora do jogo e os letreiros, o
  aviso do começo dos Trailers 2 e 3, e os planos quase pretos do Trailer 3, que se confundiriam com o preto do template. Sobram
  111,5 s nos três trailers. Para completar os 118,3 s, em vez das pranchas, entram 7 s do túnel do metrô da Demonstração 1,
  que é gravação do jogo de verdade.
- **O som:** só o do dono, sem música por baixo, porque é uma fala.
- **A trava de coerência:** como no vídeo do lançamento ([[lancamento]]), as imagens são da lore antiga, e o dono já escolheu
  usar os trailers assim.

## 3. O plano

| tempo | o quê | de onde |
|---|---|---|
| 0 a 22,7 s | o mundo de dia: a caminhonete, as ruas, as ruínas, o pátio dos trens, a cidade | Reel 01, de 11,42 a 34,12 s |
| 22,7 a 59,7 s | as decorações: a caçamba, a lavanderia, a loja, a escola, os armários, as prateleiras, o restaurante | Trailer 2, de 3,12 a 40,08 s |
| 59,7 a 66,7 s | o túnel do metrô | Demonstração 1, de 20 a 27 s |
| 66,7 a 118,3 s | fora das cidades, de noite: o avião, a visão noturna, a mão e a lanterna, a fogueira, a porta, a fuga, a criatura | Trailer 3, 10 trechos entre 2,04 e 71,71 s |

São cortes secos, na ordem de cada trailer. O ritmo da fala não comanda os cortes.

## 4. O levantamento

| material | onde |
|---|---|
| o template do dono | `C:\Users\pedro\Downloads\Template Vídeo do Lançamento.mp4` |
| os trailers e a demonstração | `docs/video/reels/<peça>/` |
| o script | `lab/video/fala_lancamento.py` (`mapa`, `render [template]`) |
| a prévia e o grafo do ffmpeg | `C:\Users\pedro\.devilsden-build-video\video\fala-lancamento\` |

**A estimativa (25/12/2026):** de 80 a 150 mil tokens, e o render é só ffmpeg, sem quadro gerado em Python.

## 5. O registro

- **25/12/2026:** o render, numa passada do ffmpeg, com uma entrada por trecho. O ffmpeg 9 não aceita mais
  `-filter_complex_script`: o grafo vai por `-/filter_complex arquivo`. O final tem 118,3 s, 1080 x 1920 e 30 quadros/s, com o
  som do dono intacto (-21,4 dB de média, -5,6 dB de pico) e 200 MB. Está em `reels/fala-do-lancamento/`. Conferi a folha de 12
  quadros, um a cada 10 s: o rosto em cima e o jogo embaixo em todos. A prévia de 540 x 960 foi enviada ao dono.
- **25/12/2026:** aprovado pelo dono ("Aprovado, commitar").

Vizinhos: [[00-videos]] · [[lancamento]] · [[demo-alpha-1-0]]   Origem: [[pedido-dos-videos]]
