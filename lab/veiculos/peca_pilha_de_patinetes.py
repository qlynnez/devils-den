# -*- coding: utf-8 -*-
"""A PILHA DE PATINETES (a 2ª parte da frente 4C, 10/11/2026; o corte da 1C, a linha `patinete` da lista, RU 14: "a PILHA (2 a 4 jogados um
por cima do outro)"): 2 a 4 patinetes elétricos de aluguel deitados de lado, empilhados cabeça com pé, um corpo só (PECA). O desenho de cada um
é o do lab/veiculos/patinete.py (os mesmos cubos e materiais), deitado sobre o lado direito, SEM A BATERIA (a caixa vazia debaixo do deck: a
pilha é onde alguém juntou os patinetes e levou a energia) e sem o descanso (recolhido). Proposta do agente; a palavra final é a foto no jogo.

COMO ASSENTA (nada flutuando): o patinete deitado se apoia na quina do deck (o deck de lado tem 4 px de alto) e na ponta de baixo do guidão,
VIRADO ~70 graus em volta da coluna (o grupo girado "guidao": o guidão de 9 px de ponta a ponta fica com os mesmos 4 px de alto do deck, uma
ponta embaixo e a outra em cima). O de cima vem virado de cabeça para baixo na pilha (o giro de 180 graus em volta do eixo vertical) e 1 px
para o lado: a ponta de baixo do guidão dele deita no deck do de baixo, e o deck dele na ponta de cima do guidão do de baixo; cada camada a 4 px
da outra. Cada camada anda ao comprido (DESLOC_Z, as contas do agente: as duas pontas de cada guidão caem no deck certo com 1,7 px de sobra, e a
pilha não sai alinhada). A coluna fica com o tombo de 10 graus do patinete (o grupo "haste", girado), do pescoço até o guidão; o visor no alto
dela (fora dos girados: é o que dá a ponta da caixa da ficha). Conferido no espaço do gerador (os cantos girados): nenhum cubo de um patinete
dentro do de outro, e cada um com a folga de 0,03 px no apoio dos dois lados.

A base são 2 (o de baixo e o de cima); os acessórios "patinete_3" e "patinete_4" (a chance 0: quem liga é o lugar, mods/carros Pecas4C2, e o 4
só com o 3) põem o terceiro (como o de baixo, 8 px acima) e o quarto (como o segundo, 12 px acima). As cores: o 1º e o 3º na pintura, o 2º e o
4º na pintura 2 (a frota da cidade em dois tons). 24 x 21 px (o deitado tem 20 x 20; o de cima, 1 px para o lado e 4 ao comprido), 8 px de alto
com 2, 12 com 3 e 16 com 4 (o perfil dos acessórios no META: os girados de dentro deles não contam na medida). Não amassa. Não tem portas.
"""
import copy
import os
import sys

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)

import gera_carros as gc  # noqa: E402

# a altura de cada camada (o deck deitado de lado) e o giro do guidão em volta da coluna (graus: as pontas dele com os mesmos 4 px de alto)
PASSO = 4
GIRO_DO_GUIDAO = 70.5
# o deslocamento de cada camada ao comprido (px): a ponta de baixo do guidão de cada uma no deck da de baixo, e o deck dela na ponta de cima
# do guidão da de baixo (as duas com 1,7 px de sobra); a base (as duas primeiras) com o meio em z = 0
DESLOC_Z = (2, -2, 3, 0)

META = {
    "tipo": "PECA_PILHA_DE_PATINETES",
    "categoria": "PECA",
    "comprimento": 24,
    "largura": 21,
    "perfil": [[-12, 12, 8]],
    "alturaMaxima": 16,
    "eixoFrente": -8,
    "eixoTras": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.04,
    "amassa": False,
    "fundoSemRodas": 0,
    # o 3º e o 4º patinete (a chance 0; o lugar liga, e o 4 só com o 3); o perfil deles medido pelo agente (os grupos girados de dentro
    # deles, o guidão e a coluna, não entram na conta do lab/tipos_java.py)
    "extras": {"patinete_3": 0.0, "patinete_4": 0.0},
    "perfilExtras": {"patinete_3": [-7, 13, 3 * PASSO], "patinete_4": [-10, 10, 4 * PASSO]},
}

# as normais das faces (o espaço do gerador: X para a direita, Y para cima, Z para trás)
NORMAIS = {"l": (1, 0, 0), "o": (-1, 0, 0), "c": (0, 1, 0), "b": (0, -1, 0), "s": (0, 0, 1), "n": (0, 0, -1)}
# deitado sobre o lado direito: o giro de -90 graus em Z (o alto do patinete vai para +X, o lado direito para baixo)
DEITAR = np.array([[0, 1, 0], [-1, 0, 0], [0, 0, 1]], float)
# cabeça com pé: o giro de 180 graus em Y
VIRAR = np.array([[-1, 0, 0], [0, 1, 0], [0, 0, -1]], float)
# os grupos do patinete que ficam de fora (o descanso recolhido, a bateria levada, os aros: a roda sem o pneu)
FORA = ("descanso", "extra_bateria", "aros")
DO_GUIDAO = ("guidao", "manopla_e", "manopla_d")


def _mapa_das_faces(rot):
    """Para onde vai cada face com o giro 'rot' (de 90 em 90 graus)."""
    inversa = {v: k for k, v in NORMAIS.items()}
    return {k: inversa[tuple(int(round(x)) for x in rot @ np.array(v, float))] for k, v in NORMAIS.items()}


def _grupo_de_cima(p, gr):
    """O grupo de cima do patinete que decide o destino do cubo: "haste" (a coluna girada), "guidao", ou None (o corpo)."""
    while gr and gr != "carro":
        if gr == "haste":
            return "haste"
        gr = p.pais.get(gr, "carro")
    return None


def _fora(p, gr):
    while gr and gr != "carro":
        if gr in FORA:
            return True
        gr = p.pais.get(gr, "carro")
    return False


def deitado(m, k, grupo, pintura):
    """O k-ésimo patinete da pilha (k de 0), deitado de lado, dentro do 'grupo' (sem giro): o de baixo de cada par como o patinete.py deitado,
    o de cima virado de cabeça para baixo e 1 px para o lado; a camada k a k·PASSO px do chão. 'pintura': o material da pintura dele."""
    import patinete
    p = patinete.modelo()
    rot = DEITAR if k % 2 == 0 else VIRAR @ DEITAR
    faces = _mapa_das_faces(rot)
    # depois do giro: o patinete deitado vai de 0 a 20 em X (da roda ao visor) e de -2 a 2 em Y (o deck); fica com o meio da pilha em X = 0 (o
    # de baixo de -10,5 a 9,5, o de cima de -9,5 a 10,5) e o chão da camada em Y = k·PASSO
    desloc = np.array([-10.0 if k % 2 == 0 else 10.0, 2.0 + k * PASSO, float(DESLOC_Z[k])])
    if k % 2 == 1:
        desloc[0] += 1.0
    desloc[0] -= 0.5

    def ponto(v):
        return rot @ np.array(v, float) + desloc

    sub_haste = f"p{k + 1}_haste"
    sub_guidao = f"p{k + 1}_guidao"
    # a coluna: o tombo de 10 graus em X do patinete de pé vira -10 em Y deitado (o giro conjugado; o de cima, virado, também)
    m.grupo(sub_haste, tuple(ponto(p.grupos["haste"])), pai=grupo, rotacao=(0, -10, 0))
    # o guidão virado em volta da coluna (deitada ao longo de X): o giro em X do mundo, no meio dele; o mesmo sentido em todas as camadas (a
    # ponta de baixo para -Z, a de cima para +Z: a conta do DESLOC_Z)
    m.grupo(sub_guidao, tuple(ponto((0, 18.5, -5))), pai=grupo, rotacao=(GIRO_DO_GUIDAO, 0, 0))
    for c in p.cubos:
        if _fora(p, c["grupo"]):
            continue
        cantos = [ponto((x, y, z)) for x in (c["de"][0], c["ate"][0]) for y in (c["de"][1], c["ate"][1]) for z in (c["de"][2], c["ate"][2])]
        de = [round(float(min(q[i] for q in cantos)), 4) for i in range(3)]
        ate = [round(float(max(q[i] for q in cantos)), 4) for i in range(3)]
        mats = {faces[f]: (pintura if mat.split("+")[0] == "pintura" else mat) for f, mat in c["faces"].items()}
        destino = sub_guidao if c["nome"] in DO_GUIDAO else sub_haste if _grupo_de_cima(p, c["grupo"]) == "haste" else grupo
        m.cubo(f"p{k + 1}_{c['nome']}", de, ate, "nada", mats, destino)


def modelo():
    m = gc.Modelo("peca_pilha_de_patinetes", lado=128)
    m.amassa = False
    m.ferrugem_fina = True
    for k, (grupo, pintura) in enumerate((("p1", "pintura"), ("p2", "pintura2"), ("extra_patinete_3", "pintura"), ("extra_patinete_4", "pintura2"))):
        m.grupo(grupo, (0, 0, 0))
        deitado(m, k, grupo, pintura)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
    normais = [c for c in mm.cubos if c["grupo"] in ("p1", "p2")]
    print("x:", min(c["de"][0] for c in normais), max(c["ate"][0] for c in normais), "z:", min(c["de"][2] for c in normais),
          max(c["ate"][2] for c in normais), "y:", max(c["ate"][1] for c in normais))
