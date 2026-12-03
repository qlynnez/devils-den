# -*- coding: utf-8 -*-
"""As provas da textura da obsidiana dos bosses do lab/gera_texturas.py (o Topo do Nether, etapa 5, 03/12/2026; a especificacao,
docs/design/estudos/topo-do-nether/05-etapa5-especificacao.md, 2.3). O dono e' daltonico: NADA se confere a olho. Tudo pela LUMA
(Rec. 709: 0,2126 R + 0,7152 G + 0,0722 B), nunca pelo matiz:
- a luma media de 22 a 38;
- a fracao de fissura (luma >= 50) de 14% a 24%;
- o miolo (luma >= 110) de 1% a 3%;
- o maximo <= 140 (o bloco nao "brilha");
- a fissura ligada: >= 90% dos pixels de fissura com outro de fissura entre os 8 vizinhos (dando a volta);
- o contraste: a luma media da fissura menos a do fundo >= 40;
- a volta: a diferenca media de luma entre a coluna 0 e a 15 (e a linha 0 e a 15) <= a media entre linhas e colunas vizinhas do meio x 1,5;
- contra a obsidiana do jogo: a textura do jogo (assets/minecraft/textures/block/obsidian.png do jar do cliente do cache do Loom,
  C:/Users/pedro/.gradle/caches/fabric-loom/1.20.1/minecraft-client.jar) foi LIDA em 03/12/2026 so' para medir (nada se copia; o teste
  nao abre o jar): a luma media 12,58, a fracao >= 50 igual a 0,0000 (o maximo 46,5). A regra da especificacao ("a fracao >= 50 e' pelo
  menos 2 x a do jogo") vale trivialmente com o 0 do jogo; por isso o teste pede tambem a luma media >= 1,5 x a do jogo (a nossa: 33,8).
  Os nossos numeros (03/12/2026, a semente 4011): a media 33,8; a fissura 20,7%; o miolo 1,6%; o maximo 127,9; ligada 100%; o contraste
  42,8; a borda 20,0 contra 21,3.
Le a imagem que o gerador ESCREVEU (o arquivo do mod) e confere que e' a mesma que ele desenha agora.

    python -m pytest lab/test_obsidiana_dos_bosses.py -q -p no:cacheprovider
"""
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_texturas as gt  # noqa: E402

ARQUIVO = os.path.join(gt.TEXTURAS["devilsden_terra"], "obsidiana_dos_bosses.png")
# a obsidiana do jogo, medida em 03/12/2026 (o docstring)
JOGO_LUMA_MEDIA = 12.58
JOGO_FRACAO_50 = 0.0


def luma(img):
    img = np.asarray(img, dtype=float)
    return 0.2126 * img[..., 0] + 0.7152 * img[..., 1] + 0.0722 * img[..., 2]


def lida():
    return luma(Image.open(ARQUIVO).convert("RGB"))


def test_o_arquivo_e_o_que_o_gerador_desenha():
    assert np.array_equal(np.asarray(Image.open(ARQUIVO).convert("RGB")),
                          np.clip(gt.obsidiana_dos_bosses(), 0, 255).astype(np.uint8))


def test_media_fissura_miolo_e_maximo():
    lu = lida()
    assert 22 <= lu.mean() <= 38, lu.mean()
    assert 0.14 <= (lu >= 50).mean() <= 0.24, (lu >= 50).mean()
    assert 0.01 <= (lu >= 110).mean() <= 0.03, (lu >= 110).mean()
    assert lu.max() <= 140, lu.max()


def test_a_fissura_e_ligada_e_contrasta():
    lu = lida()
    f = lu >= 50
    n = lu.shape[0]
    ligados = sum(1 for y, x in zip(*np.nonzero(f))
                  if any(f[(y + a) % n, (x + b) % n] for a in (-1, 0, 1) for b in (-1, 0, 1) if a or b))
    assert ligados / f.sum() >= 0.90, ligados / f.sum()
    assert lu[f].mean() - lu[~f].mean() >= 40, lu[f].mean() - lu[~f].mean()


def test_a_volta_casa():
    lu = lida()
    n = lu.shape[0]
    borda = (np.abs(lu[:, 0] - lu[:, n - 1]).mean() + np.abs(lu[0, :] - lu[n - 1, :]).mean()) / 2
    meio = np.mean([np.abs(lu[:, i] - lu[:, i + 1]).mean() for i in range(1, n - 2)]
                   + [np.abs(lu[i, :] - lu[i + 1, :]).mean() for i in range(1, n - 2)])
    assert borda <= meio * 1.5, (borda, meio)


def test_difere_da_obsidiana_do_jogo_pela_luma():
    lu = lida()
    assert (lu >= 50).mean() >= 2 * JOGO_FRACAO_50
    assert (lu >= 50).mean() > 0.10
    assert lu.mean() >= 1.5 * JOGO_LUMA_MEDIA, lu.mean()
