# -*- coding: utf-8 -*-
"""O MOTOR do turbo-hélice (a nacele de 6,5 m debaixo da asa e a hélice de 6 pás, Ø 3,9 m; o esquerdo e o direito são o mesmo
tipo): a hélice e o spinner são o acessório "helice" (com as caixas do disco: a que falta tira o desenho e a colisão) e a torta é a
forma "bocal_amassado".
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
META = {"tipo": "AVIAO_TR_MOTOR", "categoria": "AVIAO", "familia": "turboelice_regional", "papel": "MOTOR", "massa": 1.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'helice': 1}}


def modelo():
    return im.tr_motor("aviao_tr_motor")
