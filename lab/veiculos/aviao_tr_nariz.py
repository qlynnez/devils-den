# -*- coding: utf-8 -*-
"""O NARIZ do turbo-hélice regional (o ATR 72 de referência, sem marca nem nome; 6,0 m): o radome curto, a cabine com os vidros,
a porta de carga da frente (esquerda) e a de serviço (direita), as primeiras janelas, o trem do nariz de duas rodas e a cinta.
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
META = {"tipo": "AVIAO_TR_NARIZ", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "NARIZ", "massa": 4.0, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_tras': 1, 'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return im.tr_nariz("aviao_tr_nariz")
