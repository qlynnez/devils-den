# -*- coding: utf-8 -*-
"""A ASA do turbo-hélice (uma por lado, a direita é a esquerda girada 180 graus; meia escala; 12,75 m da raiz à ponta).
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
META = {"tipo": "AVIAO_TR_ASA", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "ASA_EXT", "massa": 2.4, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return im.tr_asa("aviao_tr_asa")
