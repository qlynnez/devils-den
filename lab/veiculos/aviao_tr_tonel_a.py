# -*- coding: utf-8 -*-
"""O TONEL "a" do turbo-hélice (4,5 m; 1 no ATR 42, 2 no ATR 72): as janelas a cada 0,75 m, a cega em outro lugar que a da "b".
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
META = {"tipo": "AVIAO_TR_TONEL_A", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "TONEL", "massa": 2.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1}}


def modelo():
    return im.tr_tonel("aviao_tr_tonel_a", "a")
