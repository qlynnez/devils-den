# -*- coding: utf-8 -*-
"""A RODA SOLTA (M4A2e2, 08/10/2026): a roda do trem principal de um jato, arrancada no acidente ou largada no pátio. O pneu de 1,13
m (18 px: o do trem principal do jato_medio, RAIO_PRINCIPAL do lab/veiculos/_aviao.py) e 0,56 m de largura (9 px: a peça fina passa
a ter a colisão de 0,55 m; o pneu do widebody tem 0,53), de pé (o eixo em x). As rodas da ficha (o jogo): 0 o pneu cheio, 1 o MURCHO
(a borracha amassada, a peça desce 1,5 px), 2 SÓ O ARO (a peça desce o fundoSemRodas: o pneu menos o aro). De pé (rolagem 0) ou
deitada (rolagem ±90: a face do lado no chão). Proposta do agente; as peças e o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

# ⚠ um dicionário literal (o aviso do _trem.py: o gerador lê esta pasta enquanto o _peca ainda carrega)
META = {
    "tipo": "PECA_RODA",
    "categoria": "PECA",
    "comprimento": 18,
    "largura": 9,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.15,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 3.5,
    "perfil": [[-9, 9, 18]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_roda", lado=128)
    pc.preparar(m)
    pc.roda(m, "roda", 0.0, 9.0, 0.0, 9.0, 9.0, "roda")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
