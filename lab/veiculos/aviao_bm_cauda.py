# -*- coding: utf-8 -*-
"""A CAUDA do bimotor (3,5 m de cone, a deriva enflechada e o profundor de 4,2 m).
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
META = {"tipo": "AVIAO_BM_CAUDA", "categoria": "AVIAO", "familia": "bimotor", "papel": "CAUDA", "massa": 0.15, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return im.bm_cauda("aviao_bm_cauda")
