# -*- coding: utf-8 -*-
"""O NARIZ do jato_largo (11 m): o radome, a cabine com os vidros, as portas 1E e 1D (abrem), duas janelas, o trem do nariz (e o
quebrado), o escorregador e a cinta de trás.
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
META = {"tipo": "AVIAO_JL_NARIZ", "categoria": "AVIAO", "familia": "jato_largo", "papel": "NARIZ", "massa": 70.0, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_tras': 1, 'escorregador': 0, 'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return jl.nariz("aviao_jl_nariz")
