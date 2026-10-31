# -*- coding: utf-8 -*-
"""A ESTEIRA DE PORÃO (o carregador de bagagem; a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.5, `esteira_de_porao` ⚑,
AE 33): o caminhãozinho com a esteira de borracha que subia as malas para a porta do porão. 120 x 34 px (7,5 x 2,1 m): o chassi baixo com as
4 rodas, a cabine aberta do operador do lado esquerdo, atrás (o painel, o banco, o volante, o teto em dois pilares), e a ESTEIRA de 0,8 m de
largura, do lado direito, ao comprido: as duas longarinas na cor 1, os roletes (a grade de aço) e, por cima, a lona de borracha, os
corrimãos de tubo dos dois lados.

A esteira é o grupo "lanca" (o pivô na ponta de trás, a 0,75 m): o jogo a sobe pelo Mecanismo da ficha, como a escada de embarque (a ponta da
frente sobe; no arquivo, abaixada REPOUSO graus, quase deitada). Com a lança de LANCA_NA_PORTA, a ponta da frente fica a ~3 m, na soleira do
porão. Só desenho (META "foraDaCaixa", como a escada): a colisão é a do chassi e da cabine.

Os acessórios (quem sorteia é o lugar, mods/carros AtendimentoDeSolo; a chance da ficha é 0), todos na esteira (sobem com ela):
- a `lona` (a borracha por cima dos roletes; sem ela, só os roletes) ou a `lona_rasgada` (a metade de cima e a ponta pendurada);
- as malas paradas no meio da subida: `malas_1`, `malas_2`, `malas_3` (a mala rígida e a bolsa de viagem do lab/gera_miudos_2c.py, nas cores
  delas: um desenho por objeto real).
O pneu no aro, tombada (a rolagem 90) e o vidro (não tem) são do sorteio de sempre. Amassa nos lados. Sem palavra.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

W = 17                      # a meia largura (34 px)
Z0, Z1 = -60, 60
EIXOS = (-44, 40)
RAIO = 5
X_RODA = 13
LARGURA_DA_RODA = 4
Y_CHASSI = (5, 10)
XE = 6                      # o eixo da esteira (do lado direito)
ME = 6.5                    # a meia largura da esteira (13 px = 0,8 m)
PIVO = (XE, 12, 56)         # o pivô da esteira (a ponta de trás, a 0,75 m)
ZE0 = -56                   # a ponta da frente da esteira (no arquivo)
REPOUSO = 5.0               # a esteira abaixada (graus acima da horizontal, no arquivo)
YE = 12                     # a altura da esteira no arquivo (o fundo das longarinas)
# as malas paradas na esteira (o z e a cor: a mala rígida preta, a bolsa marinho, a mala grafite)
MALAS = {"malas_1": (-38, "tecido:2E2F31", (8, 5, 5)), "malas_2": (-12, "tecido:2C3E66", (10, 6, 6)), "malas_3": (16, "tecido:5A5D60", (9, 5, 5))}

META = {
    "tipo": "ESTEIRA_DE_PORAO",
    "categoria": "MAQUINA",
    "comprimento": 120,
    "largura": 34,
    "portas": 0,
    "abertura": 0.0,
    "massa": 3.5,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 3,
    "extras": {"lona": 0, "lona_rasgada": 0, "malas_1": 0, "malas_2": 0, "malas_3": 0},
    "foraDaCaixa": ["lanca"],
    # o que está na esteira (só desenho): o perfil não sobe por eles (a altura do chassi)
    "perfilExtras": {n: [-58, 58, 10] for n in ("lona", "lona_rasgada", "malas_1", "malas_2", "malas_3")},
    "amassa": True,
}


def chassi(m):
    preto = tr.PRETO
    y0, y1 = Y_CHASSI
    # o miolo do chassi entre as rodas e as laterais de fora delas, em três pedaços (o vão de cada roda aberto): a roda dentro do chassi
    # de largura inteira tinha a face de fora e a de cima nos planos do chassi (pontilhavam no jogo). As laterais amassam nos lados
    xr = X_RODA - LARGURA_DA_RODA / 2
    tr.seg(m, "chassi", (-xr, y0, Z0 + 2), (xr, y1, Z1 - 2), "pintura", {"c": "chassi"}, passo=58, zona=None)
    trechos = ((Z0 + 2, EIXOS[0] - RAIO - 0.5), (EIXOS[0] + RAIO + 0.5, EIXOS[1] - RAIO - 0.5), (EIXOS[1] + RAIO + 0.5, Z1 - 2))
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * xr, s * (W - 2)))
        for k, (za, zb) in enumerate(trechos):
            tr.seg(m, f"lateral_{lado}{k}", (xa, y0, za), (xb, y1, zb), "pintura", {"c": "chassi"}, passo=58, zona=f"lado_{lado}",
                   uv=f"esteira/lateral{k}")
    tr.cubo(m, "para_choque_f", (-W + 2, 3, Z0 + tr.FOLGA), (W - 2, 7, Z0 + 2), "borracha", {"s": "nada"}, uv="esteira/para_choque")
    tr.cubo(m, "para_choque_t", (-W + 2, 3, Z1 - 2), (W - 2, 7, Z1 - tr.FOLGA), "borracha", {"n": "nada"}, uv="esteira/para_choque")
    # a coluna de trás que segura o pivô da esteira e a de frente (o macaco que a sobe: o pé fica no chassi)
    tr.cubo(m, "coluna_pivo", (XE - 3, y1, 52), (XE + 3, YE - tr.FOLGA, 57), preto, {"b": "nada"})
    tr.cubo(m, "cilindro_pe", (XE - 1.5, y1, -10), (XE + 1.5, YE - tr.FOLGA, -6), preto, {"b": "nada"})
    # a cabine aberta do operador: o painel na frente dele, a carroceria baixa, o banco, o volante, os dois pilares e o teto
    xc0, xc1, zc0, zc1 = -W, -2, 18, 46
    tr.cubo(m, "cabine_baixa", (xc0, y1, zc0), (xc1, 18, zc1), "pintura", {"c": "interior"}, zona="lado_e")
    tr.cubo(m, "painel", (xc0 + 1, 18, zc0), (xc1 - 1, 22, zc0 + 3), "pintura", {"b": "nada"})
    tr.cubo(m, "banco", (xc0 + 3, 18, zc0 + 12), (xc1 - 3, 21, zc0 + 18), "banco", {"b": "nada"})
    tr.cubo(m, "encosto", (xc0 + 3, 21, zc0 + 17), (xc1 - 3, 27, zc0 + 18), "banco")
    tr.cubo(m, "volante", (xc0 + 4, 23, zc0 + 4), (xc0 + 10, 23.6, zc0 + 8), "plastico")
    tr.cubo(m, "coluna_volante", (xc0 + 6.5, 22, zc0 + 3), (xc0 + 7.5, 23, zc0 + 5), "plastico", {"b": "nada"})
    for k, z in enumerate((zc0 + 1, zc1 - 2)):
        tr.cubo(m, f"pilar{k}", (xc0, 18, z), (xc0 + 1.5, 32, z + 1), preto, {"b": "nada", "c": "nada"}, uv="esteira/pilar")
    tr.cubo(m, "teto", (xc0, 32, zc0), (xc1 - 4, 33, zc1), "pintura", {"b": "interior"}, zona="teto")
    tr.cubo(m, "tela_da_cabine", (xc0 + 1.5, 22, zc0 + 0.5), (xc1 - 5, 31.5, zc0 + 0.5), "grade", None)
    # o capô do motor na frente esquerda (a caixa baixa) e as faixas de alerta na ponta
    tr.cubo(m, "capo", (-W + 1, y1, Z0 + 3), (-1, 15, Z0 + 26), "pintura", {"b": "nada"}, zona="frente")
    tr.cubo(m, "alerta", (-W + 2, 7, Z0), (W - 2, 10, Z0), tr.ALERTA, None)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 9, s * 14))
        tr.cubo(m, f"lanterna_{lado}", (xa, 7, Z1), (xb, 9, Z1), "lanterna", None, uv="esteira/lanterna")


def esteira(m):
    """A esteira (o grupo "lanca", girado REPOUSO no arquivo): as longarinas, os roletes, os corrimãos; e os acessórios dela."""
    m.grupo("lanca", PIVO, rotacao=(REPOUSO, 0, 0))
    g = "lanca"
    z0, z1 = ZE0, PIVO[2] + 2
    for lado, s, _ in tr.lados():
        xa, xb = sorted((XE + s * ME, XE + s * (ME + 1.5)))
        tr.seg(m, f"longarina_{lado}", (xa, YE, z0), (xb, YE + 4, z1), "pintura", None, g, passo=58, uv=f"esteira/longarina")
        # os corrimãos: os postes a cada 28 px e o tubo de cima
        for k, z in enumerate(range(z0 + 4, z1 - 4, 28)):
            tr.cubo(m, f"poste_{lado}{k}", (xa + 0.3, YE + 4, z), (xb - 0.3, YE + 11, z + 1), "aco", {"b": "nada", "c": "nada"}, g,
                    uv="esteira/poste")
        tr.seg(m, f"corrimao_{lado}", (xa + 0.3, YE + 11, z0 + 4), (xb - 0.3, YE + 12, z1 - 6), "aco", None, g, passo=58,
               uv="esteira/corrimao")
    # as duas escoras do macaco que sobe a esteira (penduradas debaixo dela, no meio: na esteira erguida, chegam ao pé do cilindro do chassi)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((XE + s * 2.5, XE + s * 4))
        tr.cubo(m, f"escora_{lado}", (xa, YE - 22, -11), (xb, YE - tr.FOLGA, -9), "aco_escuro", {"c": "nada"}, g, uv="esteira/escora")
    # os roletes (a grade de aço) entre as longarinas
    tr.chapa(m, "roletes", XE - ME, XE + ME, YE + 2, z0, z1, "grade_aco", g, passo=58, uv="esteira/roletes")
    # a lona inteira (a borracha por cima dos roletes)
    gl = "extra_lona"
    m.grupo(gl, PIVO, pai=g)
    tr.chapa(m, "lona", XE - ME, XE + ME, YE + 3, z0, z1, "borracha", gl, passo=58, uv="esteira/lona")
    # a lona rasgada: só a metade de cima (da frente) e a ponta pendurada no rasgo
    gr = "extra_lona_rasgada"
    m.grupo(gr, PIVO, pai=g)
    zr = -6
    tr.chapa(m, "lona_metade", XE - ME, XE + ME, YE + 3, z0, zr, "borracha", gr, passo=58, uv="esteira/lona_metade")
    gp = "lona_pendurada"
    m.grupo(gp, (XE, YE + 3, zr), pai=gr, rotacao=(-70, 0, 0))
    tr.chapa(m, "lona_ponta", XE - ME + 1, XE + ME - 1, YE + 3, zr, zr + 10, "borracha", gp, uv="esteira/lona_ponta")
    # as malas paradas na subida (deitadas na lona)
    for nome, (z, cor, (lz, lx, ly)) in MALAS.items():
        gm = f"extra_{nome}"
        m.grupo(gm, PIVO, pai=g)
        tr.cubo(m, f"{nome}_corpo", (XE - lx / 2, YE + 3 + tr.FOLGA, z), (XE + lx / 2, YE + 3 + tr.FOLGA + ly, z + lz), cor, None, gm)
        tr.cubo(m, f"{nome}_alca", (XE - 1.5, YE + 3 + tr.FOLGA + ly, z + lz / 2 - 0.5), (XE + 1.5, YE + 4 + tr.FOLGA + ly, z + lz / 2 + 0.5),
                "cor:1E1E1E", {"b": "nada"}, gm)


def modelo():
    m = tr.gc.Modelo("esteira_de_porao", lado=256)
    tr.preparar(m, tr.SO_LADOS, vidro=False)
    chassi(m)
    esteira(m)
    sv.rodas(m, X_RODA, EIXOS, RAIO, LARGURA_DA_RODA, "esteira")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
