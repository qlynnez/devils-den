# -*- coding: utf-8 -*-
"""O TONEL "a" do jato_medio (5,9 m de fuselagem reta; 1 a 3 por avião: o comprimento). A crítica, 12: duas variantes (esta e a
"b"), com as janelas cegas em lugares diferentes, e o giro de 180 graus sorteado pela montagem.
Proposta do agente (M4A2a, 08/10/2026); as peças e as regras estão em lab/veiculos/_aviao.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _aviao as av  # noqa: E402

# ⚠ um dicionário, não uma conta do _aviao: o gerador lê esta pasta enquanto o _aviao ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JM_TONEL_A", "categoria": "AVIAO", "familia": "jato_medio", "papel": "TONEL", "massa": 18.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1}}


def modelo():
    return av.tonel("aviao_jm_tonel_a", "a")
