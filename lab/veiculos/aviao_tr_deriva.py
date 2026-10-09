# -*- coding: utf-8 -*-
"""A DERIVA do turbo-hélice com o profundor em T (meia escala): o topo partido arranca o T inteiro; a pintura 2 em 4 padrões.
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
META = {"tipo": "AVIAO_TR_DERIVA", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "DERIVA", "massa": 0.8, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return im.tr_deriva("aviao_tr_deriva")
