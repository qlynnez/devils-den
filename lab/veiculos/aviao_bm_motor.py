# -*- coding: utf-8 -*-
"""O MOTOR do bimotor (a nacele de 4,4 m e a hélice de 3 pás; o esquerdo e o direito são o mesmo tipo): a hélice e o spinner são o
acessório "helice" (com as caixas do disco: a que falta tira o desenho e a colisão) e a torta é a forma "bocal_amassado"; as
tampas do lado abrem e somem.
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
META = {"tipo": "AVIAO_BM_MOTOR", "categoria": "AVIAO", "familia": "bimotor", "papel": "MOTOR", "massa": 0.25, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'helice': 1}}


def modelo():
    return im.bm_motor("aviao_bm_motor")
