# -*- coding: utf-8 -*-
"""A CABINE do teco-teco triciclo (o Cessna 172 de referência, sem marca nem nome; 4,5 m): o spinner e a hélice de 2 pás, o capô,
o para-brisa, as portas (abrem), as janelas de trás e a de cima, as escoras da asa, o trem do nariz e o principal de mola ("trem"),
o trem quebrado (a perna do nariz deitada) e a carenagem das rodas (acessório).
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
META = {"tipo": "AVIAO_TT_CABINE", "categoria": "AVIAO", "familia": "teco_teco", "papel": "NARIZ", "massa": 0.6, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'carenagem_das_rodas': 0, 'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return im.tt_cabine("aviao_tt_cabine", bequilha=False)
