# -*- coding: utf-8 -*-
"""A CAUDA do teco-teco triciclo (3,75 m de cone, mais a deriva enflechada e o profundor de 3,4 m).
Proposta do agente (M4A2b, 08/10/2026); as peças e as regras estão em lab/veiculos/_intermunicipal.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _intermunicipal as im  # noqa: E402

# ⚠ um dicionário, não uma conta do _intermunicipal: o gerador lê esta pasta enquanto o _aviao ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_TT_CAUDA", "categoria": "AVIAO", "familia": "teco_teco", "papel": "CAUDA", "massa": 0.1, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return im.tt_cauda("aviao_tt_cauda", bequilha=False)
