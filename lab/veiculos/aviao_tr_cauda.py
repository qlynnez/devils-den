# -*- coding: utf-8 -*-
"""A CAUDA do turbo-hélice (7,75 m): a porta de trás com a ESCADA EMBUTIDA (o acessório "escada": a porta deitada até o chão,
com os degraus; a ficha tira a porta, a "porta que falta" da esquerda), a porta de serviço, o cone que sobe e a cinta.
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
META = {"tipo": "AVIAO_TR_CAUDA", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "CAUDA", "massa": 2.6, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'escada': 0}}


def modelo():
    return im.tr_cauda("aviao_tr_cauda")
