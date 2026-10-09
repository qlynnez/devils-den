# -*- coding: utf-8 -*-
"""O TONEL DA ASA do turbo-hélice (5,0 m): a carenagem da asa em cima, os sponsons dos trens embaixo, o trem principal de duas
rodas de cada lado (e o quebrado) e as cintas. A origem dele é o meio do avião.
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
META = {"tipo": "AVIAO_TR_TONEL_ASA", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "TONEL_ASA", "massa": 4.5, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1, 'trem_d': 1, 'trem_e': 1, 'trem_quebrado_d': 0, 'trem_quebrado_e': 0}}


def modelo():
    return im.tr_tonel_asa("aviao_tr_tonel_asa")
