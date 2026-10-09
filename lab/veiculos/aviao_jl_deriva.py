# -*- coding: utf-8 -*-
"""A DERIVA do jato_largo (8,5 m acima da coroa): as peles, o bordo de ataque, o leme de direção e o topo; a pintura 2 nos 4
padrões do jato médio (a cauda é a tela da companhia, sem letra nem emblema).
Proposta do agente (M4A2d, 08/10/2026); as peças e as regras estão em lab/veiculos/_jato_largo.py (e a base, em _aviao.py).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _jato_largo as jl  # noqa: E402

# ⚠ um dicionário, não uma conta do _jato_largo: o gerador lê esta pasta enquanto o _jato_largo ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JL_DERIVA", "categoria": "AVIAO", "familia": "jato_largo", "papel": "DERIVA", "massa": 12.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return jl.deriva("aviao_jl_deriva")
