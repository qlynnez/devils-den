# -*- coding: utf-8 -*-
"""A ASA DE DENTRO do jato_largo (da fuselagem a 10 m do eixo; o lado direito é ela girada 180 graus): as peles, o bordo de
ataque, o flap e as carenagens dos trilhos ("_baixo" na esquerda, "_cima" na direita).
Proposta do agente (M4A2d, 08/10/2026); as peças e as regras estão em lab/veiculos/_jato_largo.py (e a base, em _aviao.py).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _jato_largo as jl  # noqa: E402

# ⚠ um dicionário, não uma conta do _jato_largo: o gerador lê esta pasta enquanto o _jato_largo ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JL_ASA_INT", "categoria": "AVIAO", "familia": "jato_largo", "papel": "ASA_INT", "massa": 34.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'carenagens_baixo': 1, 'carenagens_cima': 0}}


def modelo():
    return jl.asa("aviao_jl_asa_int", "int")
