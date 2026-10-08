# -*- coding: utf-8 -*-
"""O NARIZ do jato_medio (7,0 m): o radome, a cabine com os vidros, as portas 1E e 1D (abrem), o trem do nariz (e o quebrado), o
escorregador e a cinta de trás.
Proposta do agente (M4A2a, 08/10/2026); as peças e as regras estão em lab/veiculos/_aviao.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _aviao as av  # noqa: E402

# ⚠ um dicionário, não uma conta do _aviao: o gerador lê esta pasta enquanto o _aviao ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JM_NARIZ", "categoria": "AVIAO", "familia": "jato_medio", "papel": "NARIZ", "massa": 40.0, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_tras': 1, 'escorregador': 0, 'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return av.nariz("aviao_jm_nariz")
