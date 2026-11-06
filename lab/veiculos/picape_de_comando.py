# -*- coding: utf-8 -*-
"""A PICAPE DE COMANDO DOS BOMBEIROS (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.2, `frota_dos_bombeiros`, EM 35: "as 3
pinturas sobre o tanque, o baú e a picape dupla"): a picape de cabine dupla (lab/veiculos/picape_dupla.py, o MESMO desenho, chamado daqui)
como um tipo próprio, MAQUINA (fora da rua: quem põe é o lugar, Bombeiros4C), para os acessórios dela não andarem os bits da picape da rua.
Proposta do agente.

- do desenho da picape dupla ficam a lataria, a cabine, a caçamba, a tampa e o santo antônio; saem o camburão (xadrez_*), os acessórios do teto
  e a capota (a caçamba é de trabalho);
- fixos: a CHAMA nas portas da frente (no grupo de cada porta: abre com ela) e a FAIXA na cor 2 da cidade na linha da cintura, do para-lama
  à traseira (o decalque a 0,3 px da lataria; o da porta no grupo dela);
- os acessórios (chance 0: o lugar liga): "giroflex" (a barra no teto da cabine; "com e sem o giroflex") e "caixa" (a caçamba com a caixa:
  o baú de alumínio de ferramentas na frente da caçamba e os rolos de mangueira atrás; sem ela, a caçamba vazia).
Não amassa nesta onda.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import picape_dupla as pd  # noqa: E402

MEIO = pd.MEIO

META = {
    "tipo": "PICAPE_DE_COMANDO",
    "categoria": "MAQUINA",
    "comprimento": 80,
    "largura": 30,
    "eixoFrente": -27,
    "eixoTras": 27,
    "raio": 5,
    "abertura": -1.5,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 2.0,
    "amassa": False,
    "fundoSemRodas": 3,
    "extras": {"caixa": 0.0, "giroflex": 0.0, "santo_antonio": 0.5},
    "cores": [["A0342A", 70], ["8E2E28", 20], ["B8B848", 10]],
    "cores2": [["D8D6CE", 75], ["C8A640", 25]],
    "notas": "",
}

SAI = ("extra_xadrez", "extra_teto", "extra_capota")


def _de_grupo_que_sai(m, g):
    while g is not None and g != "carro":
        if g.startswith(SAI):
            return True
        g = m.pais.get(g, "carro")
    return False


def decalques(m):
    """A chama nas portas da frente e a faixa na cor 2 da cintura (y 8 a 10), a 0,3 px da lataria; o pedaço da porta no grupo dela."""
    for c in m.cubos:
        if c["nome"].startswith(("para_lama_", "porta_", "quarto_", "cacamba_e", "cacamba_d")) and c["grupo"] in ("carro", "porta_esquerda",
                                                                                                        "porta_direita"):
            if c["de"][0] <= -MEIO + 1e-6:
                c["de"][0] += 0.3
            if c["ate"][0] >= MEIO - 1e-6:
                c["ate"][0] -= 0.3
    for ld, x, face, porta in (("e", -MEIO, "o", "porta_esquerda"), ("d", MEIO, "l", "porta_direita")):
        m.cubo(f"chama_{ld}", (x, 10.5, -14), (x, 16.5, -7), "nada", faces={face: "chama"}, grupo=porta)
        so = {f: "nada" for f in "nslocb"}
        # ⛑ 06/11/2026 (o julgamento da 4C): a faixa pula os arcos das rodas (z -33 a -21 e 21 a 33: a lataria cortada até y 11); por cima
        # deles, ficava no ar (a lição o-decalque-no-ar) e no plano do pneu
        for k, (z0, z1, g) in enumerate(((-39, -33, "carro"), (-21, -18, "carro"), (-18, -3, porta), (-3, 21, "carro"), (33, 38, "carro"))):
            faces = dict(so)
            faces[face] = "pintura2"
            m.cubo(f"faixa_{ld}{k}", (x, 8, z0), (x, 10, z1), "nada", faces=faces, grupo=g)


def giroflex(m):
    g = "extra_giroflex"
    m.grupo(g, (0, 25, 0))
    m.cubo("giroflex_base", (-11, 25, -15), (11, 25.5, -11), "plastico", grupo=g)
    for k, (x0, x1, cor) in enumerate(((-11, -3, "luz:B02A22"), (-3, 3, "luz:E8E4D8"), (3, 11, "luz:B02A22"))):
        m.cubo(f"giroflex_{k}", (x0, 25.5, -15), (x1, 27, -11), cor, grupo=g)


def caixa(m):
    """A caçamba com a caixa: o baú de alumínio na frente (entre as bordas, no piso, até 1 px abaixo da borda), com a tampa, as dobradiças e
    as alças; atrás, entre as caixas das rodas, dois rolos de mangueira em pé e o cone deitado."""
    g = "extra_caixa"
    m.grupo(g, (0, 0, 0))
    m.cubo("caixa_bau", (-13.7, 10, 14.3), (13.7, 16, 20.7), "aluminio", grupo=g)
    m.cubo("caixa_tampa", (-14, 16, 14.3), (14, 17, 21), "aluminio", faces={"c": "cor:B4B6B6"}, grupo=g)
    for k, x0 in enumerate((-8, 6)):
        m.cubo(f"caixa_alca_{k}", (x0, 13, 20.7), (x0 + 2, 14, 21.2), "aco_escuro", grupo=g)
    for k, x0 in enumerate((-6, -2.5)):
        m.cubo(f"caixa_rolo_{k}", (x0, 10, 24), (x0 + 3, 16, 30), "rolo_lona", grupo=g)
    m.cubo("caixa_cone", (2, 10, 26), (6, 13, 33), "cor:D8642A", faces={"s": "cor:2A2A2A", "c": "cor:D8642A+listras:E8E4D8"}, grupo=g)


def modelo():
    base = pd.modelo()
    m = gc.Modelo("picape_de_comando", lado=base.lado)
    m.amassa = False
    m.meio, m.y1 = base.meio, base.y1
    m.abertura = base.abertura
    for nome, pivo in base.grupos.items():
        if nome == "carro" or _de_grupo_que_sai(base, nome):
            continue
        m.grupo(nome, pivo, pai=base.pais.get(nome, "carro"), rotacao=base.rotacoes.get(nome), oculto=nome in base.ocultos_padrao)
    for c in base.cubos:
        if _de_grupo_que_sai(base, c["grupo"]):
            continue
        m.cubos.append(dict(c, zona=None))
    decalques(m)
    giroflex(m)
    caixa(m)
    # o que a picape dupla tem no mesmo plano (a geometria de antes dela, que o TrensTest não confere nos tipos da rua): a caixa da roda meio
    # px acima do fundo da lataria (as de trás meio px para dentro da caixa de dentro da caçamba, em z); o aro 0,3 px para dentro do pneu (o aro só
    # aparece sem o pneu); a lataria de trás cortada em volta das rodas de trás (o alto do pneu, y 10, era o alto dela: o vão da roda, com a
    # caixa de dentro da caçamba por cima)
    novos = []
    for c in m.cubos:
        n = c["nome"]
        if n.startswith("caixa_de_roda_"):
            c["de"][1] = 3.5
            if n.startswith("caixa_de_roda_t"):
                c["de"][2] += 0.5
                c["ate"][2] -= 0.5
        if n.startswith("aro_"):
            s = 1 if c["de"][0] > 0 else -1
            c["de"][0] -= s * 0.3
            c["ate"][0] -= s * 0.3
        if n == "lataria_tras":
            (x0, y0, z0), (x1, y1, z1) = c["de"], c["ate"]
            novos.append(dict(c, de=[-11, y0, z0], ate=[11, y1, z1]))
            for ld, xa, xb in (("e", x0, -11), ("d", 11, x1)):
                for k, (za, zb) in enumerate(((z0, 21), (33, z1))):
                    novos.append(dict(c, nome=f"lataria_tras_{ld}{k}", de=[xa, y0, za], ate=[xb, y1, zb], faces=dict(c["faces"])))
            continue
        novos.append(c)
    m.cubos = novos
    return m


META["notas"] = (
    "PICAPE DE COMANDO (a frente 4C): o desenho da picape dupla (picape_dupla.modelo(), sem o camburão, o teto e a capota), 80 x 30 px, a "
    "chama nas portas da frente e a faixa na cor 2 (y 8 a 10); giroflex no teto da cabine (y 25 a 27) e a caixa na caçamba (o baú de alumínio "
    "de z 14 a 21, os rolos e o cone). Não amassa."
)
