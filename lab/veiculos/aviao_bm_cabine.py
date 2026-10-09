# -*- coding: utf-8 -*-
"""A CABINE do bimotor (o Baron 58 de referência, sem marca nem nome; 5,6 m): o nariz com o bagageiro, o para-brisa, a porta da
frente do lado direito e a de trás do lado esquerdo (abrem), as janelas, os 6 bancos e o trem do nariz ("trem"; o quebrado).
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
META = {"tipo": "AVIAO_BM_CABINE", "categoria": "AVIAO", "familia": "bimotor", "papel": "NARIZ", "massa": 1.2, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return im.bm_cabine("aviao_bm_cabine")
