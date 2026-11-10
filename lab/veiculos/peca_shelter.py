# -*- coding: utf-8 -*-
"""O SHELTER APEADO (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `caminhao_com_shelter`, MI 37: "o shelter apeado nos
macacos (a caixa como PECA)"): a mesma caixa do caminhão com o shelter (caminhao_com_shelter.shelter), fora do caminhão, em cima dos quatro
MACACOS de canto (a manivela, o pé de chapa no chão), a 0,6 m do chão, a porta fechada. Os acessórios: a CRUZ (a ambulância) e o MASTRO (as
comunicações). Proposta do agente. Não amassa.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402
import caminhao_com_shelter as cs  # noqa: E402

Y0 = 10                  # a base da caixa (0,6 m)
Z0, Z1 = -45, 45         # a caixa, com o meio na origem

META = {
    "tipo": "PECA_SHELTER",
    "categoria": "PECA",
    "comprimento": 96,
    "largura": 44,
    "eixoFrente": 0,
    "eixoTras": 0,
    "raio": 0,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 3.0,
    "amassa": False,
    "fundoSemRodas": 0,
    "extras": {"cruz": 0.0, "mastro": 0.0},
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def macacos(m):
    """Os quatro macacos de canto: o tubo vertical preso no canto da caixa, a manivela e o pé de chapa no chão."""
    for k, (x, z) in enumerate(((-cs.MEIA - 2, Z0 - 2), (cs.MEIA, Z0 - 2), (-cs.MEIA - 2, Z1), (cs.MEIA, Z1))):
        m.cubo(f"macaco_pe_{k}", (x - 1, 0, z - 1), (x + 4, 1, z + 4), "aco_escuro")
        m.cubo(f"macaco_tubo_{k}", (x, 1, z), (x + 2, Y0 + 14, z + 2), "pintura")
        m.cubo(f"macaco_manivela_{k}", (x + 0.5, Y0 + 14, z + 0.5), (x + 1.5, Y0 + 17, z + 1.5), "aco_escuro")
        # o braço até o canto da caixa
        xa = x + 2 if x < 0 else x - 1
        m.cubo(f"macaco_braco_{k}", (min(xa, xa + 1), Y0 + 2, z + 0.5), (max(xa, xa + 1), Y0 + 4, z + 1.5), "aco_escuro")


def modelo():
    m = gc.Modelo("peca_shelter", lado=256)
    # sem vidro: um PNG de detalhes só (o TrensTest)
    m.detalhe_unico = True
    m.amassa = False
    m.pos_pintura = mil.camuflagem
    cs.shelter(m, "carro", Y0, Z0, Z1, porta_grupo=False)
    macacos(m)
    m.grupo("extra_cruz", (0, 0, 0))
    cs.cruz(m, "extra_cruz", Y0, Z0, Z1)
    m.grupo("extra_mastro", (0, 0, 0))
    cs.mastro(m, "extra_mastro", Y0, Z0, Z1)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


META["notas"] = "SHELTER APEADO (a frente 4C): a caixa do caminhão com o shelter de z -45 a 45, a base em y 10, nos quatro macacos."
