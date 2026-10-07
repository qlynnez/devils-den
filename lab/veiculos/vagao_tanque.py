# -*- coding: utf-8 -*-
"""O VAGÃO TANQUE (M4A1b): o tanque de 12 m (192 px) e 2,6 m de diâmetro (42 px) deitado no estrado; 200 x 46 x 67 px de
corpo (12,5 x 2,9 x 4,2 m no domo), 216 px de engate a engate (13,5 m). O chão do modelo (y = 0) é o TOPO DO TRILHO
(lab/veiculos/_trem.py).

O tanque é a CASCA de um cilindro em degraus (sete camadas): só as faces de fora, em planos (as de pé e os degraus
deitados), não sete blocos maciços (os topos escondidos de cada bloco pediam três vezes a textura). Os tampos das pontas em
degraus, as duas cintas que o prendem nos berços, o domo com a tampa da boca de carga (a "tampa" do jogo: porta_malas,
dobradiça atrás dela), a passarela de grade em cima, as escadas do meio e a válvula de descarga embaixo.

Uma cor: a do tanque (Pinturas.vagao: preto, branco, cinza, prata, às vezes uma cor). O estrado e os truques em preto. Os
amassados: os lados (os planos de pé do tanque); sem o teto (o domo é o alto). Sem vidro. Sem letreiro, sem o losango, sem
número.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

M = tr.MEIO
Z0, Z1 = -100, 100
ZT = 96                     # o corpo do tanque, de -ZT a ZT (os tampos passam 3 px)
# as camadas do tanque, de baixo para cima: (meia largura, y de baixo, y de cima)
CAMADAS = ((9, 20, 24), (15, 24, 28), (19, 28, 34), (21, 34, 50), (19, 50, 56), (15, 56, 60), (9, 60, 63))
TRUQUES = (-68, 68)

META = {
    "tipo": "VAGAO_TANQUE",
    "categoria": "TREM",
    "comprimento": 200,
    "largura": 46,
    "passo": 216,
    "truque": TRUQUES[1],
    "raio": tr.RAIO_VAGAO,
    "portas": 4,
    "abertura": -1.3,
    "massa": 25.0,
    "eixoFrente": -68,
    "eixoTras": 68,
    "fundoSemRodas": 5,
    "perfil": [[-100, 100, 63], [-8, 8, 67]],
    "amassa": True,
}


def casca(m):
    """A casca do tanque: os planos de pé (os lados de cada camada) e os degraus deitados entre as camadas e o topo. O fundo
    é o piso do estrado (no mesmo plano: o fundo do tanque, a mais, brigava com ele)."""
    for k, (meia, a, b) in enumerate(CAMADAS):
        for lado, s, zona in tr.lados():
            tr.painel(m, f"tanque{k}", s * meia, a, b, -ZT, ZT, "pintura", lado, passo=64, zona=zona if 2 <= k <= 4 else None,
                      uv=f"tanque/lado{k}")
    # os degraus: entre a camada k e a k+1, a faixa deitada que sobra da mais larga
    for k in range(len(CAMADAS) - 1):
        m0, _, y = CAMADAS[k]
        m1 = CAMADAS[k + 1][0]
        if m0 == m1:
            continue
        a, b = sorted((m0, m1))
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * a, s * b))
            tr.chapa(m, f"degrau{k}_{lado}", xa, xb, y, -ZT, ZT, "pintura", passo=192, uv=f"tanque/degrau{k}")
    meia, a, b = CAMADAS[-1]
    tr.chapa(m, "tanque_topo", -meia, meia, b, -ZT, ZT, "pintura", passo=192)
    # os tampos das pontas: cada camada um pouco mais para dentro (o tampo abaulado)
    for z, s, nome in ((-ZT, -1, "f"), (ZT, 1, "t")):
        for k, (meia, a, b) in enumerate(CAMADAS):
            fundo = 3 if 2 <= k <= 4 else 2
            za, zb = sorted((z, z + s * fundo))
            # o pé do de baixo fica no piso: "nada"
            tr.cubo(m, f"tampo_{nome}{k}", (-meia + 1.5, a, za), (meia - 1.5, b, zb), "pintura", {"b": "nada"} if k == 0 else None,
                    uv=f"tanque/tampo{k}")


def modelo():
    m = tr.gc.Modelo("vagao_tanque", lado=512)
    tr.preparar(m, tr.SO_LADOS, vidro=False)
    tr.vagao(m, Z0, Z1, TRUQUES, longarina=tr.PRETO, piso=tr.PRETO)
    casca(m)
    # os berços e as cintas: o pé do berço (no piso) e a face de dentro das cintas (na casca) são "nada"; o topo do berço fica a
    # FOLGA embaixo do degrau da casca (no mesmo plano, brigava com ele)
    for k, z in enumerate((-60, 60)):
        tr.cubo(m, f"berco_{k}", (-16, tr.Y_PISO, z - 6), (16, CAMADAS[0][2] - tr.FOLGA, z + 6), tr.PRETO, {"b": "nada"}, uv="tanque/berco")
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * 21, s * 21.4))
            tr.cubo(m, f"cinta_{lado}{k}", (xa, 28, z - 1), (xb, 56, z + 1), tr.PRETO, {"l" if s < 0 else "o": "nada"}, uv=f"tanque/cinta_{lado}")
        tr.cubo(m, f"cinta_topo_{k}", (-15, 63, z - 1), (15, 63.4, z + 1), tr.PRETO, {"b": "nada"}, uv="tanque/cinta_topo")
    # o domo (o pé, no topo da casca, é "nada"), a tampa da boca (abre: a "tampa" do jogo) e a passarela de grade
    tr.cubo(m, "domo", (-8, 63, -8), (8, 66, 8), "pintura", {"b": "nada"})
    m.grupo("porta_malas", (0, 66, 6))
    tr.cubo(m, "domo_tampa", (-6, 66, -6), (6, 67, 6), tr.PRETO, None, "porta_malas")
    tr.chapa(m, "passarela_f", -5, 5, 63.3, -84, -9, "grade_aco", uv="tanque/passarela")
    tr.chapa(m, "passarela_t", -5, 5, 63.3, 9, 84, "grade_aco", uv="tanque/passarela")
    # as escadas do meio (os dois lados) e a válvula de descarga embaixo
    for lado, s, _ in tr.lados():
        tr.cubo(m, f"escada_meio_{lado}", (s * 22, tr.Y_PISO, 12), (s * 22, 50, 18), "escada", uv="tanque/escada")
    # a válvula atravessa a viga central (mais fina que ela: com a mesma largura, os lados brigavam)
    tr.cubo(m, "valvula", (-2.5, 9, -2.5), (2.5, 21, 2.5), tr.PRETO)
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "rodas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
