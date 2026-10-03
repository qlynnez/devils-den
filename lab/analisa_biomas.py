# -*- coding: utf-8 -*-
"""MEDE o tamanho dos biomas como o jogador sente: andando em linha reta e olhando do alto de uma torre.

Le o clima medido no jogo (`/dd biomas ...` salva clima_amplo.csv), classifica cada ponto com as
MESMAS regras e limites de lab/gera_terra.py, e responde:

  1. ANDANDO EM LINHA RETA: a cada quantos blocos (e segundos, andando e correndo) o bioma muda?
  2. DA TORRE: quantas manchas de bioma (contando repeticoes) cabem no campo de visao, para
     distancias de renderizacao de 12, 16 e 32 chunks?

O pedido do dono (03/10/2026): nao trocar de bioma "a cada 15 segundos" andando reto, nem passar
horas sem ver outro; e da torre ver "cerca de 15 biomas, com repeticoes".

    python lab/analisa_biomas.py <clima_amplo.csv>
"""
import os
import sys

import numpy as np
from scipy import ndimage

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_terra as gt  # noqa: E402  (as mesmas regras e limites do gerador)

ANDANDO, CORRENDO = 4.317, 5.612   # blocos por segundo no Minecraft
NOMES = ["leito_seco", "floresta_morta", "ermo_de_pedra", "terras_vulcanicas", "deserto_queimado"]


def classificar(t, h, c, e):
    """As caixas de fonte_de_biomas(), em numpy. Devolve o indice do bioma em NOMES.
    O vulcanico e' onde o roteador pos a temperatura dos vulcoes (>= VULCANICO); o resto e' clima."""
    b = np.full(t.shape, -1)
    vulcao = t >= gt.VULCANICO
    terra = ~vulcao & (c >= gt.LIMITE_LEITO)
    b[~vulcao & ~terra] = 0
    frio = terra & (t < gt.QUENTE)
    b[frio & (h >= gt.UMIDO)] = 1
    b[frio & (h < gt.UMIDO)] = 2
    b[vulcao] = 3
    b[terra & (t >= gt.QUENTE)] = 4
    return b


def carregar(csv):
    d = np.genfromtxt(csv, delimiter=",", names=True)
    xs, zs = np.unique(d["x"]), np.unique(d["z"])
    passo = int(xs[1] - xs[0])
    grade = classificar(d["t"], d["h"], d["c"], d["e"]).reshape(len(zs), len(xs))
    return grade, passo


def travessias(grade, passo):
    """Comprimento dos trechos de mesmo bioma ao longo das linhas e colunas da grade."""
    trechos = []
    for linha in list(grade) + list(grade.T):
        mudou = np.flatnonzero(np.diff(linha)) + 1
        bordas = np.concatenate(([0], mudou, [len(linha)]))
        # descarta o primeiro e o ultimo trecho: estao cortados pela borda da amostra
        trechos.extend(np.diff(bordas)[1:-1] * passo)
    return np.array(trechos)


def manchas_na_visao(grade, passo, raio, amostras=400, semente=7):
    """Quantas manchas (componentes conexos) tocam um disco de 'raio' blocos, em centros sorteados."""
    rotulos = np.zeros(grade.shape, dtype=int)
    proximo = 0
    for b in range(len(NOMES)):
        lab, n = ndimage.label(grade == b)
        rotulos[lab > 0] = lab[lab > 0] + proximo
        proximo += n
    r = int(raio / passo)
    rng = np.random.default_rng(semente)
    yy, xx = np.mgrid[-r:r + 1, -r:r + 1]
    disco = (xx ** 2 + yy ** 2) <= r * r
    contagens = []
    for _ in range(amostras):
        cy = rng.integers(r, grade.shape[0] - r)
        cx = rng.integers(r, grade.shape[1] - r)
        janela = rotulos[cy - r:cy + r + 1, cx - r:cx + r + 1][disco]
        contagens.append(len(np.unique(janela)))
    return np.array(contagens)


if __name__ == "__main__":
    grade, passo = carregar(sys.argv[1])
    print(f"  amostra: {grade.shape[1]}x{grade.shape[0]} pontos a cada {passo} blocos "
          f"({grade.shape[1] * passo / 1000:.0f}x{grade.shape[0] * passo / 1000:.0f} km)")
    print("  area: " + " · ".join(f"{nome} {100 * (grade == b).mean():.1f}%" for b, nome in enumerate(NOMES)))
    tr = travessias(grade, passo)
    print(f"\n  ANDANDO EM LINHA RETA: o bioma muda a cada {np.median(tr):.0f} blocos (mediana); "
          f"media {tr.mean():.0f}; 25% dos trechos tem menos de {np.percentile(tr, 25):.0f}")
    print(f"     = {np.median(tr) / ANDANDO:.0f} s andando, {np.median(tr) / CORRENDO:.0f} s correndo (mediana)")
    for b, nome in enumerate(NOMES):
        sub = []
        for linha in list(grade) + list(grade.T):
            mudou = np.flatnonzero(np.diff(linha)) + 1
            bordas = np.concatenate(([0], mudou, [len(linha)]))
            for i in range(1, len(bordas) - 2):
                if linha[bordas[i]] == b:
                    sub.append((bordas[i + 1] - bordas[i]) * passo)
        if sub:
            print(f"     {nome:18s} travessia mediana {np.median(sub):5.0f} blocos ({np.median(sub) / ANDANDO:4.0f} s andando)")
    print("\n  DA TORRE (manchas de bioma no campo de visao, contando repeticoes):")
    for chunks in (12, 16, 32):
        m = manchas_na_visao(grade, passo, chunks * 16)
        print(f"     renderizacao {chunks:2d} chunks (raio {chunks * 16} blocos): mediana {np.median(m):.0f} manchas "
              f"(de {np.percentile(m, 10):.0f} a {np.percentile(m, 90):.0f})")
