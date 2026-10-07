# -*- coding: utf-8 -*-
"""A PLATAFORMA (M4A1b): o vagão de contêiner. O piso de 230 px (14,4 m) a 1,25 m do trilho, 46 px de largura; 246 px de
engate a engate (15,4 m). O chão do modelo (y = 0) é o TOPO DO TRILHO (lab/veiculos/_trem.py).

As longarinas de barriga de peixe (mais fundas no meio, entre os truques), o piso de chapa, as oito TRAVAS dos contêineres
(os "twistlocks": um de 40 pés com as pontas em ±97, ou dois de 20 pés de 96 px com a folga de 2 px no meio) e o volante
do freio. O CONTÊINER é outro veículo (CONTEINER_20, CONTEINER_40), posto em cima, com o chão no piso desta (y = 20).

Uma cor (Pinturas.vagao). Não amassa (sem paredes nem teto: a ferrugem é o desgaste). Sem vidro. Sem letreiro.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

M = tr.MEIO
Z0, Z1 = -115, 115
TRUQUES = (-82, 82)
# as travas: embaixo das quinas do contêiner de 40 pés (194 px, de -97 a 97) e dos dois de 20 pés (96 px, de -97 a -1 e de 1
# a 97: 2 px de folga no meio)
TRAVAS_Z = (-96, -2, 2, 96)
TRAVAS_X = 17.5             # o contêiner tem 39 px (19,5 de cada lado do meio): a trava fica 2 px para dentro

META = {
    "tipo": "PLATAFORMA",
    "categoria": "TREM",
    "comprimento": 230,
    "largura": 46,
    "passo": 246,
    "truque": TRUQUES[1],
    "raio": tr.RAIO_VAGAO,
    "portas": 0,
    "abertura": 0.0,
    "massa": 18.0,
    "eixoFrente": -82,
    "eixoTras": 82,
    "fundoSemRodas": 5,
    "perfil": [[-115, 115, 21]],
    "amassa": False,
}


def modelo():
    m = tr.gc.Modelo("plataforma", lado=512)
    tr.preparar(m, tr.NADA, vidro=False)
    m.amassa = False
    tr.vagao(m, Z0, Z1, TRUQUES, piso="cor:4A4440")
    # a barriga de peixe: a longarina desce mais entre os truques
    for lado, s, _ in tr.lados():
        tr.painel(m, "barriga", s * M, 10, tr.Y_ESTRADO, -64, 64, "pintura", lado, passo=128, zona=None, uv="plataforma/barriga")
        for k, (a, b) in enumerate(((-72, -64), (64, 72))):
            tr.painel(m, f"barriga_ponta{k}", s * M, 13, tr.Y_ESTRADO, a, b, "pintura", lado, passo=8, zona=None, uv="plataforma/barriga_ponta")
    for i, z in enumerate(TRAVAS_Z):
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * (TRAVAS_X - 1), s * (TRAVAS_X + 1)))
            # o pé da trava, no plano do piso, é "nada"
            tr.cubo(m, f"trava_{lado}{i}", (xa, tr.Y_PISO, z - 1), (xb, tr.Y_PISO + 1, z + 1), "aco_escuro", {"b": "nada"}, uv="plataforma/trava")
    # o volante do freio de mão, de pé na cabeceira de trás, embaixo do piso (o vagão de contêiner não tem nada acima dele)
    tr.cubo(m, "volante_freio", (8, 5, Z1 - 1), (17, 14, Z1), "aco_escuro", {"n": "aro_lado", "s": "aro_lado"})
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
