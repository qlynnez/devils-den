# -*- coding: utf-8 -*-
"""A CABINE do teco-teco de BEQUILHA (o trem convencional, o Cessna 180 de referência, sem marca nem nome; 4,5 m): a hélice de 3
pás, o capô, o para-brisa, as portas (abrem), a janela de trás (sem a de cima), as escoras, o trem principal mais à frente ("trem";
a bequilha é da cauda), o trem quebrado (a mola esquerda dobrada: o cavalo-de-pau) e a carenagem das rodas (acessório).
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
# a massa (1,25: o motor e a cabine, como no triciclo; ⛑ 08/10/2026, a revisão do M4A2b, era 0,65): o centro de massa do avião fica
# 0,72 m atrás das rodas principais (a bequilha leva ~12% do peso)
META = {"tipo": "AVIAO_TT_CABINE_B", "categoria": "AVIAO", "familia": "teco_teco", "papel": "NARIZ", "massa": 1.25, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'carenagem_das_rodas': 0, 'helice': 1, 'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return im.tt_cabine("aviao_tt_cabine_b", bequilha=True)
