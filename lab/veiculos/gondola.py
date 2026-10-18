# -*- coding: utf-8 -*-
"""A GÔNDOLA (M4A1b): o vagão aberto de minério e de sucata. 180 x 46 x 48 px de caixa (11,25 x 2,9 x 3,0 m), 196 px de
engate a engate (12,25 m). O chão do modelo (y = 0) é o TOPO DO TRILHO (lab/veiculos/_trem.py).

As paredes (planos, a face de dentro pintada também: de cima, vê-se o lado de dentro, tão enferrujado quanto o de fora), os
montantes de fora a cada 20 px, a borda de cima, as testas com os montantes e o piso de aço. Uma cor (Pinturas.vagao); o
estrado e os truques em preto.

A CARGA, como acessório (o estudo dos trens, 5.1: minério 40%, sucata 15%, vazia 45%; um ou outro, nunca os dois:
Pinturas.vagao): "minerio", o monte de minério de ferro em três camadas (desde 18/10/2026, a decoração parte 3, a resposta 6 do dono: com a cara do
MINÉRIO DE FERRO EMPOBRECIDO, a pedra cinza com pouca pinta de ferro; só a arte mudou), e "sucata", as chapas e as vigas tortas jogadas.
Os amassados: os lados; sem teto. Sem vidro. Sem letreiro, sem número.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

M = tr.MEIO
Z0, Z1 = -90, 90
Y0 = tr.Y_PISO
YT = 48
PAREDE = M - 1
TRUQUES = (-58, 58)

META = {
    "tipo": "GONDOLA",
    "categoria": "TREM",
    "comprimento": 180,
    "largura": 46,
    "passo": 196,
    "truque": TRUQUES[1],
    "raio": tr.RAIO_VAGAO,
    "portas": 0,
    "abertura": 0.0,
    "massa": 22.0,
    "eixoFrente": -58,
    "eixoTras": 58,
    "fundoSemRodas": 5,
    "perfil": [[-90, 90, 48]],
    "extras": {"minerio": 0.0, "sucata": 0.0},
    "amassa": True,
}


def modelo():
    m = tr.gc.Modelo("gondola", lado=512)
    tr.preparar(m, tr.SO_LADOS, vidro=False)
    tr.vagao(m, Z0, Z1, TRUQUES, piso="cor:4A4440")
    # as paredes e os montantes por fora (a face de dentro do montante, no plano da parede, e o pé, no do piso, são "nada": a
    # gôndola é aberta, e de cima se vê a parede por dentro)
    for lado, s, zona in tr.lados():
        tr.painel(m, "parede", s * PAREDE, Y0, YT - 2, Z0 + 2, Z1 - 2, "pintura", lado, passo=44, uv="gondola/parede")
        xa, xb = sorted((s * PAREDE, s * M))
        for i, z in enumerate(range(Z0 + 2, Z1 - 1, 20)):
            tr.cubo(m, f"montante_{lado}{i}", (xa, Y0, z), (xb, YT - 2, z + 1), "pintura", {"l" if s < 0 else "o": "nada", "b": "nada"}, zona=zona,
                    uv=f"gondola/montante_{lado}")
        xa, xb = sorted((s * (PAREDE - 1), s * M))
        tr.seg(m, f"borda_{lado}", (xa, YT - 2, Z0), (xb, YT, Z1), "pintura", None, passo=90, zona=zona, uv="gondola/borda")
    for z, s, nome, zona in ((Z0 + 2, -1, "f", "frente"), (Z1 - 2, 1, "t", "traseira")):
        dentro = "s" if s < 0 else "n"
        tr.cubo(m, f"testa_{nome}", (-PAREDE, Y0, z), (PAREDE, YT - 2, z), "pintura", {dentro: "nada"}, zona=zona)
        # a borda da testa entre as bordas dos lados (passando por elas, as faces dos cantos brigavam)
        za, zb = sorted((z, z + s * 2))
        tr.cubo(m, f"testa_borda_{nome}", (-PAREDE + 1, YT - 2, za), (PAREDE - 1, YT, zb), "pintura", zona=zona, uv="gondola/testa_borda")
        for i, x in enumerate((-12, -1, 10)):
            za, zb = sorted((z, z + s))
            tr.cubo(m, f"testa_montante_{nome}{i}", (x, Y0, za), (x + 2, YT - 2, zb), "pintura", {dentro: "nada"}, zona=zona,
                    uv=f"gondola/testa_montante_{nome}")
    # a carga: o minério (três camadas, o monte mais baixo nas pontas) e a sucata (as peças tortas)
    m.grupo("extra_minerio", (0, Y0, 0))
    # (a de baixo fica meio px para dentro das paredes: no plano delas, a beira brigava com elas, vista de fora; a largura
    # fica inteira, 43 px: a caixa de UV do jogo segue o tamanho em px, e o gerador arredonda)
    for k, (mx, mz, a, b) in enumerate(((PAREDE - 0.5, Z1 - 3, Y0, 36), (17, 68, 36, 42), (10, 42, 42, 46))):
        # só o que aparece de cima: o topo e os lados de cada camada (a de baixo enche a caixa até 36)
        tr.cubo(m, f"minerio_{k}", (-mx, a if k else b - 1, -mz), (mx, b, mz), "minerio_empobrecido", {"b": "nada"}, "extra_minerio")
    m.grupo("extra_sucata", (0, Y0, 0))
    pecas = ((-18, -70, 14, 30, 3, 12, 0), (2, -44, 18, 24, 2, -18, 9), (-14, -8, 22, 16, 4, 6, -12), (-2, 22, 3, 44, 3, 25, 4),
             (-20, 54, 16, 22, 2, -8, 15), (4, 60, 14, 14, 10, 0, 0))
    for k, (x0, z0, w, d, h, giro_y, giro_z) in enumerate(pecas):
        tr.cubo(m, f"sucata_{k}", (x0, Y0 + 1, z0), (x0 + w, Y0 + 1 + h, z0 + d), "aco", None, "extra_sucata")
        if giro_y or giro_z:
            c = m.cubos[-1]
            tr.am.girar(c, ((c["de"][0] + c["ate"][0]) / 2, c["de"][1], (c["de"][2] + c["ate"][2]) / 2), ry=giro_y, rz=giro_z)
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
