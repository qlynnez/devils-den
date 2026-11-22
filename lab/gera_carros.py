# -*- coding: utf-8 -*-
"""GERA os carros abandonados (M4): o modelo de cada tipo no formato do Blockbench (.bbmodel) e as
texturas, por codigo.

O pedido do dono (03/10/2026): "carros enferrujados e abandonados no meio da estrada". A memoria
arte-texturas-e-modelos: "modelos complexos (carros, postes) passam pelo Blockbench" -> o modelo sai
num .bbmodel que o dono pode abrir no Blockbench; o jogo le o mesmo arquivo (ModelosDosCarros).

*** AS CONVENCOES (o jogo depende delas) ***

- Coordenadas em pixels (1/16 de bloco), Y para cima, a FRENTE do carro para -Z (norte), a direita do
  carro para +X. O chao e' y = 0; o meio do carro, x = 0 e z = 0.
- Cada cubo tem o "uv_offset", a caixa de UV de entidade do Blockbench (e do jogo, que monta o modelo
  como os mobs, com X e Y invertidos e desenhado de cabeca para baixo): a face de cima em (u+d, v), a
  de baixo em (u+d+w, v), a direita do carro (+X, leste) em (u, v+d), a frente (-Z) em (u+d, v+d), a
  esquerda (-X, oeste) em (u+d+w, v+d) e a de tras (+Z) em (u+2d+w, v+d). O alto de cada regiao e' o
  alto da face.
- Os grupos: "carro" (a raiz), "porta_esquerda", "porta_direita", "porta_malas", "rodas" e "aros" (a
  roda sem o pneu); o "origin" de cada grupo e' o pivo (a dobradica da porta). A porta de duas folhas (o
  onibus) tem as folhas "<porta>_f0" e "<porta>_f1", filhas dela (lab/veiculos/onibus.py, portas).
- As texturas, por tipo (256 de largura; a altura, a que couber): <tipo>_pintura.png (cinza claro, o jogo tinge com a cor do carro;
  transparente onde nao e' pintura), <tipo>_detalhes_<vidro>.png (vidro, pneu, farol, interior...;
  transparente onde e' so' pintura) com os vidros inteiro, trincado e sem, e
  <tipo>_ferrugem_<1..3>.png (manchas por cima da pintura; os aviões também têm o <tipo>_ferrugem_4.png, o destroço em
  meia resolução, e o <tipo>_ferrugem_5.png, a fuligem do queimado em um quarto: lab/veiculos/_aviao.py).
- Arte NOSSA, do zero: nada copiado da Mojang.

- Os AMASSADOS (lab/amassados.py): cada zona (frente, traseira, teto, lado_e, lado_d) ganha as formas amassadas,
  grupos "<pai>__<zona>_<forma>" escondidos; o cubo girado (a chapa dobrada) leva "rotation" e "origin" (o pivo),
  como o Blockbench guarda. A pintura de cada pedaco recorta a da peca original (amassados.pintar).

    python lab/gera_carros.py            escreve os .bbmodel e as texturas no mod
    python lab/gera_carros.py --previa   tambem salva uma previa (as texturas lado a lado) no scratchpad
    python lab/gera_carros.py TIPO ...   so os tipos pedidos
"""
import base64
import math
import io
import json
import os
import sys
import uuid
import zlib

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import amassados  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(RAIZ, "mods", "carros", "src", "main", "resources", "assets", "devilsden_carros")
MODELOS = os.path.join(ASSETS, "models", "carro")
TEXTURAS = os.path.join(ASSETS, "textures", "carro")
LADO = 256          # a textura de cada tipo (a lataria sozinha pede 158 de largura)
VIDROS = ("inteiro", "trincado", "sem")

# ------------------------------------------------------------------------------------- a geometria


class Modelo:
    """Os cubos de um carro: cada um com o grupo, o 'de' e o 'ate' (pixels) e o material de cada face."""

    def __init__(self, nome, lado=None):
        self.nome = nome
        self.cubos = []
        self.grupos = {"carro": (0, 0, 0)}
        # o grupo-pai de cada grupo (o que não está aqui é filho de "carro") e a rotação dele, em graus,
        # como o Blockbench guarda ([x, y, z] em volta do pivô, no espaço do gerador); o jogo converte
        # (ModeloDoCarro: X e Y trocam de sinal, docs/aprendizados/o-modelo-invertido-inverte-a-rotacao.md)
        self.pais = {}
        self.rotacoes = {}
        # os grupos que o jogo e o Blockbench escondem de saída (as versões amassadas, os aros)
        self.ocultos_padrao = set()
        self.lado = lado or LADO

    def grupo(self, nome, pivo, pai="carro", rotacao=None, oculto=False):
        self.grupos[nome] = pivo
        if pai != "carro":
            self.pais[nome] = pai
        if rotacao is not None and any(rotacao):
            self.rotacoes[nome] = tuple(rotacao)
        if oculto:
            self.ocultos_padrao.add(nome)

    def cubo(self, nome, de, ate, material="pintura", faces=None, grupo="carro", zona=None):
        """'material' vale para todas as faces; 'faces' troca o de algumas (n, s, l, o, c, b: norte, sul,
        leste (+X), oeste (-X), cima, baixo). 'zona' diz de que parte da lataria o cubo é, para os amassados:
        "frente", "traseira", "teto", "lado_e" (o lado esquerdo, -X), "lado_d" (+X), ou None (o que não
        amassa: rodas, interior, vidros soltos)."""
        m = {f: material for f in "nslocb"}
        if faces:
            m.update(faces)
        self.cubos.append({"nome": nome, "de": list(de), "ate": list(ate), "faces": m, "grupo": grupo, "zona": zona})


def rodas(m, x_meio, zf, zr, raio=4, largura=4):
    """As quatro rodas: x_meio e' o meio da roda (a direita, +X), zf e zr os eixos. E os AROS, a roda sem o
    pneu (1,5 pixel menor de raio, no mesmo eixo): o jogo mostra um grupo ou o outro, e o carro sem pneu
    desce 1,5 pixel (Carro.baixar). No Blockbench, os aros ficam escondidos (e dentro dos pneus)."""
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    cortar_arcos(m, x_meio, (zf, zr), raio)
    r = raio - 1.5
    for lado, x in (("e", -x_meio), ("d", x_meio)):
        fora = -1 if lado == "e" else 1
        for eixo, z in (("f", zf), ("t", zr)):
            m.cubo(f"roda_{eixo}{lado}", (x - largura / 2, 0, z - raio), (x + largura / 2, 2 * raio, z + raio), "pneu",
                   faces={"l": "roda", "o": "roda"}, grupo="rodas")
            # o aro, encostado do lado de fora (onde a roda aparece, no arco)
            xa = x + fora * 0.5
            m.cubo(f"aro_{eixo}{lado}", (xa - 1.5, raio - r, z - r), (xa + 1.5, raio + r, z + r), "aro",
                   faces={"l": "aro_lado", "o": "aro_lado"}, grupo="aros")
            # a caixa de roda, escura, dentro do arco (o carro sem a roda mostra o buraco)
            xc = x_meio + 1.05
            m.cubo(f"caixa_de_roda_{eixo}{lado}", (-xc if lado == "e" else xc - 1, 3, z - raio - 1),
                   (-xc + 1 if lado == "e" else xc, 2 * raio + 1, z + raio + 1), "chassi")


def cortar_arcos(m, x_meio, eixos, raio):
    """Os ARCOS das rodas (⛑ 06/10/2026, rodada m4a-retoques: a lateral cobria a roda inteira, e o aro
    nem aparecia): cada painel do lado (o para-lama, a porta, a traseira) que passa por cima de uma roda
    é cortado em volta dela, até 1 pixel acima do pneu."""
    topo = 2 * raio + 1
    arcos = [(z - raio - 1, z + raio + 1) for z in eixos]
    novos = []
    for c in m.cubos:
        de, ate = c["de"], c["ate"]
        do_lado = ate[0] - de[0] <= 1 and (de[0] <= -(x_meio + 1) or ate[0] >= x_meio + 1)
        pedacos = [c]
        if do_lado and de[1] < topo:
            for z0, z1 in arcos:
                proximos = []
                for p in pedacos:
                    a, b = p["de"], p["ate"]
                    if b[2] <= z0 or a[2] >= z1 or a[1] >= topo:
                        proximos.append(p)
                        continue
                    partes = []
                    if a[2] < z0:
                        partes.append(((a[0], a[1], a[2]), (b[0], b[1], z0)))
                    if b[2] > z1:
                        partes.append(((a[0], a[1], z1), (b[0], b[1], b[2])))
                    if b[1] > topo:
                        partes.append(((a[0], topo, max(a[2], z0)), (b[0], b[1], min(b[2], z1))))
                    for de2, ate2 in partes:
                        proximos.append({"nome": p["nome"], "de": list(de2), "ate": list(ate2), "faces": dict(p["faces"]), "grupo": p["grupo"],
                                         "zona": p.get("zona")})
                pedacos = proximos
        novos.extend(pedacos)
    # os nomes, únicos (o uuid do Blockbench sai do nome)
    vistos = {}
    for c in novos:
        n = vistos.get(c["nome"], 0)
        vistos[c["nome"]] = n + 1
        if n:
            c["nome"] = f"{c['nome']}_{n}"
    m.cubos = novos


PASSO = 48          # o maior comprimento de um cubo comprido (seg): a caixa de UV dele cabe na textura


def seg(m, nome, de, ate, material="pintura", faces=None, grupo="carro", passo=None, zona=None):
    """Um cubo comprido em z cortado em pedaços de até 'passo' px: a caixa de UV de cada um cabe na textura.
    As faces de dentro (as juntas) ficam "nada" (não pintam)."""
    passo = passo or PASSO
    z0, z1 = de[2], ate[2]
    n = max(1, math.ceil((z1 - z0) / passo - 1e-9))
    cortes = [z0 + round((z1 - z0) * i / n) for i in range(n)] + [z1]
    for i in range(n):
        f = dict(faces or {})
        if i > 0:
            f["n"] = "nada"
        if i < n - 1:
            f["s"] = "nada"
        m.cubo(f"{nome}_{i}" if n > 1 else nome, (de[0], de[1], cortes[i]), (ate[0], ate[1], cortes[i + 1]), material, f, grupo, zona)
        if n > 1:
            # os pedacos recortam a pintura do cubo inteiro: a sujeira, o desbote e a ferrugem correm sem emenda
            # (a revisao de 06/10/2026: sem isso, o onibus e o bau tinham uma junta a cada 3 blocos)
            m.cubos[-1]["fonte"] = {"nome": nome, "de": list(de), "ate": list(ate)}


def lado_seg(m, z0, z1, meio, y0, y1, nome, grupo="carro", material="pintura", lados="ed", zona=True):
    """Como lateral(), em pedaços, e só nos lados pedidos ("e", "d"); a zona é o lado (lado_e, lado_d)."""
    for lado, x, interno in (("e", -meio, "l"), ("d", meio - 1, "o")):
        if lado not in lados:
            continue
        gr = grupo.replace("LADO", "esquerda" if lado == "e" else "direita")
        seg(m, f"{nome}_{lado}", (x, y0, z0), (x + 1, y1, z1), material, {interno: "interior"}, gr,
            zona=(f"lado_{lado}" if zona is True else zona))


def rodas_eixos(m, x_meio, eixos, raio=8, largura=5, duplas=()):
    """As rodas de N eixos (rodas() faz 2): 'duplas' são os índices dos eixos com roda dupla (o pneu de dentro
    0,5 px para dentro do de fora). Os aros e as caixas de roda como em rodas()."""
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    cortar_arcos(m, x_meio, eixos, raio)
    r = raio - 1.5
    for lado, sx in (("e", -1), ("d", 1)):
        for i, z in enumerate(eixos):
            centros = [x_meio] + ([x_meio - largura - 0.5] if i in duplas else [])
            for k, xc in enumerate(centros):
                x = sx * xc
                m.cubo(f"roda_{i}{k}{lado}", (x - largura / 2, 0, z - raio), (x + largura / 2, 2 * raio, z + raio), "pneu",
                       faces={"l": "roda", "o": "roda"}, grupo="rodas")
                xa = x + sx * 0.5
                m.cubo(f"aro_{i}{k}{lado}", (xa - 1.5, raio - r, z - r), (xa + 1.5, raio + r, z + r), "aro",
                       faces={"l": "aro_lado", "o": "aro_lado"}, grupo="aros")
            xc = x_meio + 1.05
            m.cubo(f"caixa_de_roda_{i}{lado}", (-xc if lado == "e" else xc - 1, 3, z - raio - 1),
                   (-xc + 1 if lado == "e" else xc, 2 * raio + 1, z + raio + 1), "chassi")


def janelas(m, meio, lado, colunas, y0, y1, material="pintura2", grupo="carro"):
    """As colunas (1 px) nas posições 'colunas' e o vidro (plano) entre elas, num lado ("e" ou "d")."""
    x = -meio if lado == "e" else meio - 1
    xv = -meio + 0.5 if lado == "e" else meio - 0.5
    interno = "l" if lado == "e" else "o"
    for z in colunas:
        m.cubo(f"coluna_{lado}{z}", (x, y0, z), (x + 1, y1, z + 1), material, faces={interno: "interior"}, grupo=grupo, zona=f"lado_{lado}")
    for i in range(len(colunas) - 1):
        a, b = colunas[i] + 1, colunas[i + 1]
        if b - a >= 2:
            m.cubo(f"janela_{lado}{a}", (xv, y0, a), (xv, y1, b), "vidro", grupo=grupo)


def grupos_vazios(m, *nomes):
    """Os grupos que o jogo procura (as portas, o porta-malas, as rodas, os aros) e que este veículo não tem."""
    for n in nomes:
        if n not in m.grupos:
            m.grupo(n, (0, 0, 0), oculto=(n == "aros"))


def cabine(m, z0, z1, x_meio, y0, y1, colunas, vidro_tras=True, vidro_frente=True, laterais=None):
    """A cabine oca: o teto, as colunas e os vidros (planos), com o banco dentro."""
    m.cubo("teto", (-x_meio + 1, y1 - 1, z0 + 1), (x_meio - 1, y1, z1 - 1), faces={"b": "interior"})
    for i, z in enumerate(colunas):
        for lado, x in (("e", -x_meio), ("d", x_meio - 1)):
            m.cubo(f"coluna_{i}{lado}", (x, y0, z), (x + 1, y1 - 1, z + 1))
    if vidro_frente:
        m.cubo("para_brisa", (-x_meio + 1, y0, z0 + 0.5), (x_meio - 1, y1 - 1, z0 + 0.5), "vidro")
    if vidro_tras:
        m.cubo("vidro_traseiro", (-x_meio + 1, y0, z1 - 0.5), (x_meio - 1, y1 - 1, z1 - 0.5), "vidro")
    for (za, zb, grupo_e, grupo_d) in (laterais or []):
        m.cubo(f"vidro_e_{za}", (-x_meio + 0.5, y0, za), (-x_meio + 0.5, y1 - 1, zb), "vidro", grupo=grupo_e)
        m.cubo(f"vidro_d_{za}", (x_meio - 0.5, y0, za), (x_meio - 0.5, y1 - 1, zb), "vidro", grupo=grupo_d)


def bancos(m, y, z_frente, z_tras, x_meio):
    # o encosto acaba 1 px abaixo do teto (⛑ 06/10/2026, a revisão: no plano do teto, ele manchava o teto)
    m.cubo("banco_e", (-x_meio + 3, y, z_frente), (-2, y + 5, z_frente + 5), "interior")
    m.cubo("encosto_e", (-x_meio + 3, y + 5, z_frente + 4), (-2, y + 9, z_frente + 6), "interior")
    m.cubo("banco_d", (2, y, z_frente), (x_meio - 3, y + 5, z_frente + 5), "interior")
    m.cubo("encosto_d", (2, y + 5, z_frente + 4), (x_meio - 3, y + 9, z_frente + 6), "interior")
    m.cubo("painel", (-x_meio + 2, y + 3, z_frente - 6), (x_meio - 2, y + 6, z_frente - 3), "interior")
    if z_tras is not None:
        m.cubo("banco_tras", (-x_meio + 3, y, z_tras), (x_meio - 3, y + 4, z_tras + 5), "interior")
        m.cubo("encosto_tras", (-x_meio + 3, y + 4, z_tras + 4), (x_meio - 3, y + 9, z_tras + 6), "interior")


def lateral(m, z0, z1, x_meio, y0, y1, nome, grupo="carro"):
    """Um painel do lado (a porta ou o para-lama), 1 pixel de grossura, nos dois lados."""
    for lado, x, interno in (("e", -x_meio, "l"), ("d", x_meio - 1, "o")):
        g = grupo.replace("LADO", "esquerda" if lado == "e" else "direita")
        m.cubo(f"{nome}_{lado}", (x, y0, z0), (x + 1, y1, z1), faces={interno: "interior"}, grupo=g)


def _carga():
    """A ajuda da carga presa no carro (a atualização de variação, 17/10/2026: lab/veiculos/_carga_no_carro.py): o bagageiro, as malas,
    a lona, a bicicleta do teto e a moto da caçamba, acessórios de chance 0 que o decorador (mods/carros Variacoes) liga."""
    pasta = os.path.join(os.path.dirname(os.path.abspath(__file__)), "veiculos")
    if pasta not in sys.path:
        sys.path.insert(0, pasta)
    import _carga_no_carro
    return _carga_no_carro


def _teto(m, meio, y, z0, z1, bicicleta=True):
    """Os ACESSÓRIOS DO TETO da atualização de variação (17/10/2026): o bagageiro (teto_bagageiro) com as malas (teto_malas_a, teto_malas_b)
    ou a lona (teto_lona) e, nos que levam, a bicicleta no suporte (teto_bicicleta, teto_bicicleta_b). O perfil de cada um vai para o
    m.perfil_extras (o lab/tipos_java.py lê): o alto dos cubos que não são girados (a regra do CarrosTest)."""
    cc = _carga()
    y_carga = cc.bagageiro(m, meio, y, z0, z1)
    cc.malas_a(m, meio, y_carga, z0, z1)
    cc.malas_b(m, meio, y_carga, z0, z1)
    cc.lona(m, meio, y_carga, z0, z1)
    if bicicleta:
        m.perfil_extras = getattr(m, "perfil_extras", {})
        for v in (0, 1):
            m.perfil_extras["teto_bicicleta" + ("_b" if v else "")] = cc.bicicleta_no_teto(m, meio, y, z0, z1, v)


def _taxi(m, meio, y_teto, z_luminoso, z0_faixa, z1_faixa):
    """O TÁXI (a frente 3C, 31/10/2026; a linha `taxi`, RU 20): o LUMINOSO do teto (a caixinha na cor do carro com a faixa xadrez preta e
    branca dos lados, sem palavra: "xadrez_luminoso") e a FAIXA XADREZ na lataria de trás, que não abre ("xadrez_portas"); os nomes depois dos
    de antes (o bit é a ordem alfabética) e fora do sorteio da pintura (TipoDeCarro.ACESSORIOS_DA_3C): quem liga é o lugar (Taxis)."""
    m.grupo("extra_xadrez_luminoso", (0, 0, 0))
    m.cubo("luminoso_base", (-2.5, y_teto, z_luminoso - 1), (2.5, y_teto + 0.5, z_luminoso + 1), "plastico", grupo="extra_xadrez_luminoso")
    m.cubo("luminoso", (-4, y_teto + 0.5, z_luminoso - 2), (4, y_teto + 3.5, z_luminoso + 2), "pintura",
           faces={"l": "pintura+xadrez:262626:EEEEE8:1:3", "o": "pintura+xadrez:262626:EEEEE8:1:3", "n": "pintura+xadrez:262626:EEEEE8:1:3",
                  "s": "pintura+xadrez:262626:EEEEE8:1:3"}, grupo="extra_xadrez_luminoso")
    m.grupo("extra_xadrez_portas", (0, 0, 0))
    for lado, x, face in (("e", -meio - 0.3, "o"), ("d", meio + 0.3, "l")):
        faces = {f: "nada" for f in "nslocb"}
        faces[face] = "nada+xadrez:262626:EEEEE8:0:2"
        m.cubo(f"faixa_xadrez_{lado}", (x, 8, z0_faixa), (x, 10, z1_faixa), "nada", faces=faces, grupo="extra_xadrez_portas")


def hatch():
    m = Modelo("hatch")
    meio = 14
    m.cubo("lataria", (-meio + 1, 3, -28), (meio - 1, 13, 25), faces={"n": "frente", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -29), (meio, 6, -28), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 28), (meio, 6, 29), "plastico")
    lateral(m, -28, -7, meio, 3, 13, "para_lama")
    m.grupo("porta_esquerda", (-meio, 8, -7))
    m.grupo("porta_direita", (meio, 8, -7))
    lateral(m, -7, 8, meio, 3, 13, "porta", grupo="porta_LADO")
    lateral(m, 8, 28, meio, 3, 13, "traseira")
    cabine(m, -9, 25, meio, 13, 23, colunas=(-9, 7, 24), vidro_tras=False,
           laterais=[(-7, 7, "porta_esquerda", "porta_direita"), (8, 24, "carro", "carro")])
    bancos(m, 13, 0, 13, meio)
    # a tampa traseira (vidro e porta), presa no alto do teto
    m.grupo("porta_malas", (0, 22, 25))
    # ⛑ 22/11/2026 (a frente B5 dos ajustes da Alpha; o dono: "o porta-malas do carro fica literalmente levitando"): a tampa se ligava à
    # dobradiça só pelo vidro, um plano de espessura 0, e sem o vidro (o "sem") a chapa de baixo boiava a 9 px dela, aberta. Agora a
    # MOLDURA do vidro, na cor do carro (a face de dentro, o interior, como a da chapa): as duas colunas e a travessa de cima, de 1 px ou
    # mais em toda medida, encostadas na dobradiça (a aresta y 22, z 25) e na chapa (y 13); o vidro no vão. Dentro de z <= 25 e y <= 22:
    # o perfil manual do HATCH (lab/tipos_java.py), a ficha e a Pegada não mudam. Os amassados a cortam e a aparam como ao vidro (o
    # zonear em y 18; o teto pesado a apara no teto baixo); o carro do teto cortado a tira (lab/veiculos/_sem_teto.py)
    for lado, x0, x1 in (("e", -meio + 1, -meio + 3), ("d", meio - 3, meio - 1)):
        m.cubo(f"tampa_coluna_{lado}", (x0, 13, 24), (x1, 22, 25), faces={"n": "interior"}, grupo="porta_malas")
    m.cubo("tampa_travessa", (-meio + 3, 20, 24), (meio - 3, 22, 25), faces={"n": "interior"}, grupo="porta_malas")
    m.cubo("tampa_vidro", (-meio + 3, 13, 25), (meio - 3, 20, 25), "vidro", grupo="porta_malas")
    m.cubo("tampa", (-meio + 1, 3, 25), (meio - 1, 13, 28), faces={"s": "traseira", "n": "interior", "b": "chassi"},
           grupo="porta_malas")
    rodas(m, meio - 2, -18, 17)
    _teto(m, meio, 23, -7, 23)
    _taxi(m, meio, 23, 3, 9, 24)
    return m


def seda():
    m = Modelo("seda")
    meio = 14
    m.cubo("lataria", (-meio + 1, 3, -33), (meio - 1, 13, 33), faces={"n": "frente", "s": "traseira", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -34), (meio, 6, -33), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 33), (meio, 6, 34), "plastico")
    lateral(m, -33, -9, meio, 3, 13, "para_lama")
    m.grupo("porta_esquerda", (-meio, 8, -9))
    m.grupo("porta_direita", (meio, 8, -9))
    lateral(m, -9, 5, meio, 3, 13, "porta", grupo="porta_LADO")
    lateral(m, 5, 18, meio, 3, 13, "porta_tras")
    lateral(m, 18, 33, meio, 3, 13, "traseira")
    cabine(m, -11, 18, meio, 13, 23, colunas=(-11, 5, 17),
           laterais=[(-9, 5, "porta_esquerda", "porta_direita"), (5, 17, "carro", "carro")])
    bancos(m, 13, -3, 9, meio)
    # a tampa do porta-malas, presa na frente dela
    m.grupo("porta_malas", (0, 14, 19))
    m.cubo("tampa", (-meio + 1, 13, 19), (meio - 1, 14, 33), faces={"b": "interior"}, grupo="porta_malas")
    rodas(m, meio - 2, -22, 22)
    _teto(m, meio, 23, -9, 16)
    _taxi(m, meio, 23, -2, 6, 31)
    return m


def picape():
    m = Modelo("picape")
    meio = 15
    m.cubo("lataria", (-meio + 1, 3, -36), (meio - 1, 13, 35), faces={"n": "frente", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -37), (meio, 6, -36), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 36), (meio, 6, 37), "plastico")
    lateral(m, -36, -12, meio, 3, 13, "para_lama")
    m.grupo("porta_esquerda", (-meio, 8, -12))
    m.grupo("porta_direita", (meio, 8, -12))
    lateral(m, -12, 4, meio, 3, 13, "porta", grupo="porta_LADO")
    lateral(m, 4, 36, meio, 3, 13, "traseira")
    cabine(m, -14, 6, meio, 13, 24, colunas=(-14, 4),
           laterais=[(-12, 4, "porta_esquerda", "porta_direita")])
    bancos(m, 13, -6, None, meio)
    # a cacamba: as paredes e a tampa, presa embaixo
    for lado, x in (("e", -meio), ("d", meio - 1)):
        m.cubo(f"cacamba_{lado}", (x, 13, 7), (x + 1, 18, 35), faces={"l" if lado == "e" else "o": "interior"})
    m.cubo("cacamba_frente", (-meio + 1, 13, 7), (meio - 1, 18, 8), faces={"s": "interior"})
    m.grupo("porta_malas", (0, 13, 35))
    m.cubo("tampa", (-meio + 1, 13, 35), (meio - 1, 18, 36), faces={"n": "interior", "s": "traseira"}, grupo="porta_malas")
    rodas(m, meio - 2, -24, 23, raio=5)
    # a moto na caçamba (a atualização de variação, 17/10/2026): de pé com as cintas, ou tombada; o piso da caçamba em y 13
    cc = _carga()
    # (o meio da moto a 23,25: um quarto de px fora da grade das faces da caçamba e da tampa, nenhuma no plano de outra)
    m.perfil_extras = {"cacamba_moto": cc.moto_na_cacamba(m, 13, 23.25, False), "cacamba_moto_tombada": cc.moto_na_cacamba(m, 13, 23.25, True)}
    cc.cintas_da_moto(m, 13, 23.25)
    cc.rolo_de_cabo(m, 13, 21)
    return m


def van():
    m = Modelo("van")
    meio = 15
    m.cubo("lataria", (-meio + 1, 3, -33), (meio - 1, 12, 33), faces={"n": "frente", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -34), (meio, 6, -33), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 33), (meio, 6, 34), "plastico")
    lateral(m, -33, -26, meio, 3, 12, "para_lama")
    m.grupo("porta_esquerda", (-meio, 12, -26))
    m.grupo("porta_direita", (meio, 12, -26))
    lateral(m, -26, -12, meio, 3, 15, "porta", grupo="porta_LADO")
    lateral(m, -26, -12, meio, 26, 27, "porta_alto", grupo="porta_LADO")
    for lado, x in (("e", -meio), ("d", meio - 1)):
        g = "porta_esquerda" if lado == "e" else "porta_direita"
        m.cubo(f"porta_coluna_{lado}", (x, 15, -13), (x + 1, 26, -12), grupo=g)
    # o corpo alto: a frente com o para-brisa, o teto, as laterais de carga (sem janela) e o vidro da porta
    m.cubo("teto", (-meio + 1, 28, -28), (meio - 1, 30, 32), faces={"b": "interior"})
    m.cubo("para_brisa", (-meio + 1, 12, -28), (meio - 1, 28, -28), "vidro")
    for lado, x in (("e", -meio), ("d", meio - 1)):
        m.cubo(f"coluna_a_{lado}", (x, 12, -28), (x + 1, 28, -26))
        m.cubo(f"carga_{lado}", (x, 3, -12), (x + 1, 28, 32), faces={"l" if lado == "e" else "o": "interior"})
        m.cubo(f"acima_porta_{lado}", (x, 27, -26), (x + 1, 28, -12))
    m.cubo("vidro_porta_e", (-meio + 0.5, 15, -26), (-meio + 0.5, 26, -13), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, 15, -26), (meio - 0.5, 26, -13), "vidro", grupo="porta_direita")
    m.cubo("divisoria", (-meio + 1, 12, -10), (meio - 1, 28, -9), "interior")
    bancos(m, 12, -18, None, meio)
    # as portas de tras (uma peca so', presa no alto)
    m.grupo("porta_malas", (0, 28, 32))
    m.cubo("tampa", (-meio + 1, 3, 32), (meio - 1, 28, 33), faces={"n": "interior", "s": "traseira_alta"}, grupo="porta_malas")
    rodas(m, meio - 2, -21, 21, raio=5)
    _teto(m, meio, 30, -18, 22, bicicleta=False)
    return m


TIPOS = {"hatch": hatch, "seda": seda, "picape": picape, "van": van}
# o META de cada veiculo de lab/veiculos/ (as medidas e as regras que o jogo precisa)
METAS = {}


def tipos_de_lab_veiculos():
    """Os veículos de lab/veiculos/<nome>.py (um arquivo por tipo, cada um com a função modelo(), que devolve o
    Modelo, e o dicionário META com as medidas que o jogo precisa: ver lab/veiculos/LEIA.md)."""
    import importlib.util
    pasta = os.path.join(os.path.dirname(os.path.abspath(__file__)), "veiculos")
    achados = {}
    if not os.path.isdir(pasta):
        return achados
    METAS.clear()
    for arquivo in sorted(os.listdir(pasta)):
        if not arquivo.endswith(".py") or arquivo.startswith("_"):
            continue
        nome = arquivo[:-3]
        spec = importlib.util.spec_from_file_location(f"veiculos.{nome}", os.path.join(pasta, arquivo))
        modulo = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(modulo)
        achados[nome] = modulo.modelo
        METAS[nome] = getattr(modulo, "META", {})
    return achados


TIPOS.update(tipos_de_lab_veiculos())

# ---------------------------------------------------------------------------------- as caixas de UV


def tamanho(c):
    return [abs(c["ate"][i] - c["de"][i]) for i in range(3)]


def empacotar(m):
    """Arruma a caixa de UV de cada cubo na textura de LADO de largura (prateleiras, os mais altos
    primeiro); a altura da textura e' a potencia de 2 que couber (a van pede 512)."""
    caixas = []
    for c in m.cubos:
        w, h, d = (int(round(v)) for v in tamanho(c))
        caixas.append((c, 2 * (d + w), d + h))
    caixas.sort(key=lambda x: -x[2])
    x = y = altura = 0
    for c, largura, alt in caixas:
        if largura > m.lado:
            raise ValueError(f"{m.nome}: o cubo {c['nome']} pede {largura} de largura na textura (o modelo tem {m.lado}); "
                             "divida o cubo ou aumente o 'lado' do modelo")
        if x + largura > m.lado:
            x, y, altura = 0, y + altura, 0
        c["uv"] = [x, y]
        x += largura
        altura = max(altura, alt)
    usado = y + altura
    m.altura_textura = 16
    while m.altura_textura < usado:
        m.altura_textura *= 2


def regioes(c):
    """As regioes de cada face na textura (a caixa de UV de entidade): face -> (u0, v0, u1, v1)."""
    w, h, d = (int(round(v)) for v in tamanho(c))
    u, v = c["uv"]
    return {
        "c": (u + d, v, u + d + w, v + d),
        "b": (u + d + w, v, u + d + 2 * w, v + d),
        "l": (u, v + d, u + d, v + d + h),
        "n": (u + d, v + d, u + d + w, v + d + h),
        "o": (u + d + w, v + d, u + 2 * d + w, v + d + h),
        "s": (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
    }

# ------------------------------------------------------------------------------------ as texturas


def ruido(semente, forma, escala=4):
    """Um ruido suave 0..1 (blocos de 'escala' pixels interpolados)."""
    r = np.random.default_rng(semente)
    gh, gw = forma[0] // escala + 2, forma[1] // escala + 2
    g = r.random((gh, gw))
    ys = np.arange(forma[0]) / escala
    xs = np.arange(forma[1]) / escala
    y0 = ys.astype(int)
    x0 = xs.astype(int)
    fy = (ys - y0)[:, None]
    fx = (xs - x0)[None, :]
    a = g[y0][:, x0] * (1 - fx) + g[y0][:, x0 + 1] * fx
    b = g[y0 + 1][:, x0] * (1 - fx) + g[y0 + 1][:, x0 + 1] * fx
    return a * (1 - fy) + b * fy


# a ferrugem: do laranja (onde começa) ao marrom-escuro (onde comeu mais)
FERRUGEM_CLARA = np.array([156, 84, 36], float)
FERRUGEM_ESCURA = np.array([78, 40, 22], float)


def propensao(face, h, w, rng, bordas=True):
    """Onde a lataria enferruja primeiro (0..1): embaixo das laterais, nas bordas, e em placas no capô e no teto.
    'bordas' False: a face fina (2 px ou menos) fica sem o a mais das bordas (a moto e a bicicleta: FERRUGEM_FINA)."""
    grossa = ruido(int(rng.integers(1 << 30)), (h, w), escala=7)
    fina = ruido(int(rng.integers(1 << 30)), (h, w), escala=2)
    p = 0.62 * grossa + 0.38 * fina
    yy, xx = np.mgrid[0:h, 0:w]
    if face in ("l", "n", "o", "s"):
        # a face de pé: a parte de baixo (a saia, o pé da porta) enferruja antes
        p = p + 0.30 * ((yy + 0.5) / h) ** 2
    elif face == "c":
        # o teto e o capô: o sol e a chuva descascam a pintura (de cima, o carro tem de parecer enferrujado)
        p = p + 0.06
    if bordas or (w > 2 and h > 2):
        borda = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
        p = p + 0.12 * (borda < 1) + 0.05 * (borda < 2)
    return p


# ⛑ 07/10/2026 — a ferrugem FINA, da moto e da bicicleta (o dono: "garanta que a lógica do efeito de ferrugem também
# esteja presente nesses dois tipos"): os tubos de 1 px eram borda inteira (o a mais das bordas em toda a face), e a
# bicicleta já saía muito enferrujada no grau 1, com o 2 e o 3 quase iguais; o aço tinha a ferrugem fixa, nos
# detalhes, igual nos três graus. Com a fina, a face fina fica sem o a mais das bordas e sem os escorridos, e as
# manchas do aço e do aro vão nas camadas da ferrugem (crescem com o grau). O modelo pede com m.ferrugem_fina; os
# outros veículos não mudam. texturas() e amassados.pintar trocam a cada modelo
FERRUGEM_FINA = [False]
# o limiar da mancha do aço e do aro em cada grau (o ruído de 0 a 1: menor, mais mancha)
LIMIAR_ACO = (0.74, 0.64, 0.54)


def _ferrugem_do_aco(ferr, reg, rng, alfa=None):
    """As manchas de ferrugem do aço e do aro da ferrugem fina, uma camada por grau (cada uma com as do grau de baixo)."""
    if not ferr:
        return
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=3)
    cor = (np.array((112, 60, 30)) + (rng.random((h, w, 3)) - 0.5) * 16).clip(0, 255).astype(np.uint8)
    for k, limiar in enumerate(LIMIAR_ACO):
        alvo = mancha > limiar
        if alfa is not None:
            alvo &= alfa > 0
        ferr[k][v0:v1, u0:u1, :3][alvo] = cor[alvo]
        ferr[k][v0:v1, u0:u1, 3][alvo] = 255


def cor_hex(texto):
    return np.array([int(texto[i:i + 2], 16) for i in (0, 2, 4)], float)


# os ALGARISMOS do número pintado (os militares, M4A4): 3 x 5 px, de cima para baixo
ALGARISMOS = {
    "0": ("111", "101", "101", "101", "111"), "1": ("010", "110", "010", "010", "111"), "2": ("111", "001", "111", "100", "111"),
    "3": ("111", "001", "111", "001", "111"), "4": ("101", "101", "111", "001", "001"), "5": ("111", "100", "111", "001", "111"),
    "6": ("111", "100", "111", "101", "111"), "7": ("111", "001", "010", "010", "010"), "8": ("111", "101", "111", "101", "111"),
    "9": ("111", "101", "111", "001", "111"), "-": ("000", "000", "111", "000", "000"),
}


# a parte do número que a tinta perdeu
LASCADO = 0.07


def numero(texto, w, h, rng):
    """O alvo (h x w) do número pintado: os algarismos de 3 x 5 na maior escala inteira que cabe (1 px entre eles), no meio
    da face; LASCADO (7%) dos pixels lascados (a tinta velha). Os militares (M4A4: "numero:RRGGBB:TEXTO")."""
    alvo = np.zeros((h, w), bool)
    n = len(texto)
    if n == 0:
        return alvo
    s = max(1, min(h // 5, w // (4 * n - 1)))
    largura, altura = s * (4 * n - 1), s * 5
    x0, y0 = max(0, (w - largura) // 2), max(0, (h - altura) // 2)
    for i, ch in enumerate(texto):
        linhas = ALGARISMOS.get(ch)
        if linhas is None:
            continue
        for ly, linha in enumerate(linhas):
            for lx, bit in enumerate(linha):
                if bit == "1":
                    xa, ya = x0 + (4 * i + lx) * s, y0 + ly * s
                    alvo[ya:ya + s, xa:xa + s] = True
    alvo &= rng.random((h, w)) > LASCADO
    return alvo


def decalque(det, reg, pedido, rng):
    """Os decalques por cima da pintura, na camada dos detalhes (não tingem com a cor do carro): as faixas
    e os símbolos das viaturas e do ônibus. 'pedido' é "faixa:RRGGBB:de:ate" (as linhas da face, de cima),
    "coluna:RRGGBB:de:ate" (as colunas, da esquerda), "xadrez:RRGGBB:RRGGBB:de:ate", "cruz:RRGGBB" (ou
    "cruz:RRGGBB:lado" e "cruz:RRGGBB:lado:u:v": a cruz de 'lado' px, os braços de um terço, com o meio em (u, v)
    da face; sem, no meio), "estrela:RRGGBB" (o brasão) ou "listras:RRGGBB" (as diagonais de alerta)."""
    u0, v0, u1, v1 = reg
    w, h = u1 - u0, v1 - v0
    partes = pedido.split(":")
    tipo, cor = partes[0], cor_hex(partes[1])
    alvo = np.zeros((h, w), bool)
    yy, xx = np.mgrid[0:h, 0:w]
    if tipo == "faixa":
        a, b = int(partes[2]), int(partes[3])
        alvo[max(0, a):min(h, b), :] = True
    elif tipo == "coluna":
        a, b = int(partes[2]), int(partes[3])
        alvo[:, max(0, a):min(w, b)] = True
    elif tipo == "xadrez":
        cor2 = cor_hex(partes[2])
        a, b = int(partes[3]), int(partes[4])
        lado = max(1, (b - a) // 2)
        faixa = (yy >= a) & (yy < b)
        quadro = ((xx // lado) + ((yy - a) // lado)) % 2 == 0
        um = faixa & quadro
        dois = faixa & ~quadro
        det[v0:v1, u0:u1, :3][dois] = np.clip(cor2 + (rng.random((int(dois.sum()), 3)) - 0.5) * 10, 0, 255).astype(np.uint8)
        det[v0:v1, u0:u1, 3][dois] = 255
        alvo = um
    elif tipo == "cruz" and len(partes) > 2:
        # a cruz grega de 'lado' px, os braços de um terço (a da ambulância, o pedido do dono de 07/10/2026); o meio
        # (u, v) em bordas de pixel: lado e braço da mesma paridade ficam centrados
        lado = int(partes[2])
        braco = max(1, round(lado / 3))
        if braco % 2 != lado % 2:
            braco += 1
        cx = float(partes[3]) if len(partes) > 4 else w / 2
        cy = float(partes[4]) if len(partes) > 4 else h / 2
        px, py = xx + 0.5, yy + 0.5
        alvo = ((abs(py - cy) < braco / 2) & (abs(px - cx) < lado / 2)) | ((abs(px - cx) < braco / 2) & (abs(py - cy) < lado / 2))
    elif tipo == "cruz":
        cy, cx = h / 2 - 0.5, w / 2 - 0.5
        r = max(1.5, min(w, h) * 0.32)
        g = max(1.0, r * 0.38)
        alvo = ((abs(yy - cy) <= g) & (abs(xx - cx) <= r)) | ((abs(xx - cx) <= g) & (abs(yy - cy) <= r))
    elif tipo == "estrela":
        cy, cx = h / 2 - 0.5, w / 2 - 0.5
        r = max(2.0, min(w, h) * 0.4)
        ang = np.arctan2(yy - cy, xx - cx)
        dist = np.hypot(yy - cy, xx - cx)
        alvo = dist <= r * (0.55 + 0.45 * np.cos(5 * (ang + np.pi / 2)) ** 2)
    elif tipo == "listras":
        alvo = ((xx + yy) // 3) % 2 == 0
    elif tipo == "fuligem":
        # a frente 3C (31/10/2026): o QUEIMADO ESTÁTICO (a fuligem em manchas, mais forte embaixo; nada aceso)
        alvo = (ruido(int(rng.integers(1 << 30)), (h, w), escala=3) + (yy / max(1, h)) * 0.35) > 0.78
    elif tipo == "furos":
        # os FUROS DE BALA (a frente 3C: como nas placas): os pontos escuros com a borda clara da tinta lascada
        alvo = np.zeros((h, w), bool)
        claro = np.zeros((h, w), bool)
        for _ in range(max(1, w * h // 40)):
            x, y = int(rng.integers(1, max(2, w - 1))), int(rng.integers(1, max(2, h - 1)))
            claro[max(0, y - 1):y + 2, max(0, x - 1):x + 2] = True
            alvo[y, x] = True
        claro &= ~alvo
        det[v0:v1, u0:u1, :3][claro] = (170, 170, 164)
        det[v0:v1, u0:u1, 3][claro] = 255
    elif tipo == "rebites":
        # os REBITES da blindagem (a frente 3C): os pontos escuros em fileiras
        alvo = (yy % 5 == 1) & (xx % 4 == 1)
    elif tipo == "rasgo":
        # o RASGO na chapa (o carro-forte da frente 3C; o conserto das respostas do dono, 05/11/2026): o buraco OPACO e escuro, de borda
        # irregular, com a chapa clara rasgada em volta; nunca transparente (pelo buraco se vê o escuro de dentro, não o que há atrás)
        cy, cx = h / 2 - 0.5, w / 2 - 0.5
        ang = np.arctan2(yy - cy, xx - cx)
        dist = np.hypot((yy - cy) / max(1.0, h / 2), (xx - cx) / max(1.0, w / 2))
        borda = 0.6 + 0.16 * np.sin(5 * ang + rng.random() * 6.28) + 0.07 * np.sin(11 * ang)
        alvo = dist <= borda
        anel = (dist > borda) & (dist <= borda + 0.17)
        det[v0:v1, u0:u1, :3][anel] = (156, 154, 148)
        det[v0:v1, u0:u1, 3][anel] = 255
    elif tipo == "pontos":
        # as ESTAÇÕES da faixa do mapa (a frente 3C): os pontos claros na linha, a cada 4 px
        alvo = (xx % 4 == 1) & (yy >= h // 2 - 1) & (yy <= h // 2)
    elif tipo == "numero":
        # os militares (M4A4, 15/10/2026): o NÚMERO PINTADO ("numero:RRGGBB:TEXTO[:hv]"; o dono: sem palavra nem logo, número pode), em
        # algarismos de 3 x 5 px na escala que cabe, no meio da face, com a tinta lascada (uns pixels faltando). Só os militares
        # usam: os de antes não mudam
        alvo = numero(partes[2], w, h, rng)
        # a face de cima sai girada na caixa de UV de entidade (medido na prévia, 15/10/2026): "hv" desgira ("h" e "v": um eixo só)
        giro = partes[3] if len(partes) > 3 else ""
        if "h" in giro:
            alvo = alvo[:, ::-1]
        if "v" in giro:
            alvo = alvo[::-1, :]
    # (o "batimento", a linha do batimento que a ambulância usava no lugar da cruz, saiu em 07/10/2026: o dono, "basta
    # colocar a cruz vermelha"; a ambulância usa "cruz:RRGGBB:lado")
    det[v0:v1, u0:u1, :3][alvo] = np.clip(cor + (rng.random((int(alvo.sum()), 3)) - 0.5) * 12, 0, 255).astype(np.uint8)
    det[v0:v1, u0:u1, 3][alvo] = 255


# a camada da pintura 2 do modelo que está sendo pintado (texturas() troca a cada modelo)
PINTURA2 = [None]


def _bloco(det, reg, cor, ruido_=14, rng=None, alfa=None):
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    c = np.clip(np.array(cor, float) + ((rng.random((h, w, 1)) - 0.5) * ruido_ if rng is not None else 0), 0, 255)
    det[v0:v1, u0:u1, :3] = c.astype(np.uint8)
    det[v0:v1, u0:u1, 3] = 255 if alfa is None else alfa
    return h, w


def _aco(det, reg, rng, face, cor=(104, 104, 100)):
    h, w = _bloco(det, reg, cor, 18, rng)
    u0, v0, u1, v1 = reg
    mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=3) > 0.66
    det[v0:v1, u0:u1, :3][mancha] = (np.array((112, 60, 30)) + (rng.random((int(mancha.sum()), 3)) - 0.5) * 16).clip(0, 255).astype(np.uint8)


def _letreiro(det, reg, rng, face):
    # o letreiro de itinerário apagado: escuro, com os pontos âmbar mortos (sem texto)
    h, w = _bloco(det, reg, (24, 22, 20), 6, rng)
    u0, v0, u1, v1 = reg
    for y in range(v0 + 1, v1 - 1, 2):
        for x in range(u0 + 1, u1 - 1, 2):
            if rng.random() < 0.35:
                det[y, x, :3] = (70, 52, 22)


def _persiana(det, reg, rng, face):
    # a persiana de alumínio dos compartimentos: cinza claro, uma linha a cada 2 px (alumínio não enferruja)
    h, w = _bloco(det, reg, (176, 178, 176), 10, rng)
    u0, v0, u1, v1 = reg
    for y in range(v0 + 1, v1, 2):
        det[y, u0:u1, :3] = (det[y, u0:u1, :3] * 0.78).astype(np.uint8)


def _vazado(det, reg, rng, cor, passo_x, passo_y, grossura=1):
    """Grade, escada, cesta: as barras na cor, transparente entre elas."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    yy, xx = np.mgrid[0:h, 0:w]
    barra = np.zeros((h, w), bool)
    if passo_x:
        barra |= (xx % passo_x) < grossura
    if passo_y:
        barra |= (yy % passo_y) < grossura
    barra[:, 0] = barra[:, -1] = True
    c = np.clip(np.array(cor, float) + (rng.random((h, w, 1)) - 0.5) * 16, 0, 255).astype(np.uint8)
    det[v0:v1, u0:u1, :3][barra] = c[barra]
    det[v0:v1, u0:u1, 3][barra] = 255


def _roda_raios(det, reg, rng, face, pneu=True):
    # a roda da bicicleta vista de lado: o pneu (anel), o aro, 8 raios e o cubo; transparente no resto
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    if face not in ("l", "o"):
        _bloco(det, reg, (30, 30, 32), 8, rng)
        return
    cy, cx = h / 2 - 0.5, w / 2 - 0.5
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.hypot(yy - cy, xx - cx)
    r = min(w, h) / 2
    ang = np.arctan2(yy - cy, xx - cx)
    anel = (d <= r) & (d > r - 1.2)
    aro = (d <= r - 1.0) & (d > r - 2.0)
    raios = (d < r - 1.5) & (np.abs(((ang * 8 / (2 * np.pi)) % 1) - 0.5) > 0.42)
    cubo = d <= 1.0
    if pneu:
        det[v0:v1, u0:u1, :3][anel] = (28, 28, 30)
        det[v0:v1, u0:u1, 3][anel] = 255
    for alvo, cor in ((aro, (120, 116, 108)), (raios, (130, 128, 122)), (cubo, (60, 58, 54))):
        det[v0:v1, u0:u1, :3][alvo] = cor
        det[v0:v1, u0:u1, 3][alvo] = 255


def _motor(det, reg, rng, face):
    h, w = _bloco(det, reg, (58, 56, 54), 12, rng)
    u0, v0, u1, v1 = reg
    for y in range(v0 + 1, v1, 2):
        det[y, u0:u1, :3] = (det[y, u0:u1, :3] * 0.7).astype(np.uint8)


def _radiador(det, reg, rng, face):
    # o radiador atrás da grade (os caminhões, o bombeiro; aparece quando a batida arranca a grade): a colmeia de
    # aletas em pé, escura, o quadro de aço em volta e umas aletas amassadas e enferrujadas
    h, w = _bloco(det, reg, (52, 50, 46), 8, rng)
    u0, v0, u1, v1 = reg
    if face != "n":
        return
    for x in range(u0 + 1, u1 - 1, 2):
        det[v0:v1, x, :3] = (det[v0:v1, x, :3] * 0.62).astype(np.uint8)
    det[v0, u0:u1, :3] = (82, 80, 74)
    det[v1 - 1, u0:u1, :3] = (82, 80, 74)
    det[v0:v1, u0, :3] = (74, 72, 66)
    det[v0:v1, u1 - 1, :3] = (74, 72, 66)
    mancha = (ruido(int(rng.integers(1 << 30)), (h, w), escala=2) > 0.68) & (rng.random((h, w)) < 0.7)
    det[v0:v1, u0:u1, :3][mancha] = (np.array((104, 58, 30)) + (rng.random((int(mancha.sum()), 3)) - 0.5) * 18).clip(0, 255).astype(np.uint8)


def _estrutura(det, reg, rng, face):
    # a estrutura atrás da chapa da frente do ônibus (aparece quando a batida rasga a chapa): o fundo escuro, as
    # travessas de aço claro em pé a cada 6 px e a deitada no meio, com a ferrugem em manchas (mais claras que a grade
    # desenhada na chapa, para o rasgo não se confundir com ela)
    h, w = _bloco(det, reg, (22, 20, 18), 6, rng)
    u0, v0, u1, v1 = reg
    aco = np.zeros((h, w), bool)
    aco[:, ::6] = True
    aco[:, 1::6] = True
    aco[h // 2, :] = True
    mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=2) > 0.52
    cor = np.where(mancha[..., None], np.array((126, 66, 32), float), np.array((124, 120, 110), float)) + (rng.random((h, w, 1)) - 0.5) * 14
    det[v0:v1, u0:u1, :3][aco] = cor.clip(0, 255).astype(np.uint8)[aco]


def _tampo_tanque(det, reg, rng, face):
    # o tampo de trás do tanque: o inox, o losango de risco e o painel laranja lisos (sem números)
    _aco(det, reg, rng, face, (172, 174, 172))
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    if w >= 10 and h >= 10:
        cy, cx = v0 + h // 3, u0 + w // 2
        r = max(2, min(w, h) // 6)
        yy, xx = np.mgrid[v0:v1, u0:u1]
        los = (np.abs(yy - cy) + np.abs(xx - cx)) <= r
        det[..., :3][v0:v1, u0:u1][los[0:h, 0:w]] = (200, 160, 40)
        py = v0 + 2 * h // 3
        det[py:py + 3, cx - r:cx + r, :3] = (196, 110, 40)


MATERIAIS_FIXOS = {
    "aco": lambda det, reg, rng, face: _aco(det, reg, rng, face),
    "aco_escuro": lambda det, reg, rng, face: _aco(det, reg, rng, face, (54, 54, 52)),
    "letreiro": _letreiro,
    "persiana": _persiana,
    "escada": lambda det, reg, rng, face: _vazado(det, reg, rng, (150, 150, 146), 0, 3),
    "grade_aco": lambda det, reg, rng, face: _vazado(det, reg, rng, (90, 88, 84), 2, 2),
    "grade": lambda det, reg, rng, face: _vazado(det, reg, rng, (40, 40, 40), 2, 2),
    "cesta": lambda det, reg, rng, face: _vazado(det, reg, rng, (110, 108, 100), 2, 2),
    "roda_raios": _roda_raios,
    "aro_raios": lambda det, reg, rng, face: _roda_raios(det, reg, rng, face, pneu=False),
    "motor": _motor,
    "banco": lambda det, reg, rng, face: _bloco(det, reg, (34, 30, 28), 10, rng),
    "farol": lambda det, reg, rng, face: _bloco(det, reg, (206, 204, 168), 10, rng),
    "lanterna": lambda det, reg, rng, face: _bloco(det, reg, (122, 26, 22), 10, rng),
    "lona": lambda det, reg, rng, face: _bloco(det, reg, (92, 96, 70), 16, rng),
    "caixote": lambda det, reg, rng, face: _bloco(det, reg, (124, 96, 62), 22, rng),
    "tambor": lambda det, reg, rng, face: _aco(det, reg, rng, face, (52, 82, 120)),
    "tampo_tanque": _tampo_tanque,
    "radiador": _radiador,
    "estrutura": _estrutura,
    # a carga da gôndola (M4A1b): o minério de ferro, do vermelho-ferrugem ao quase preto, em grãos
    "minerio": lambda det, reg, rng, face: _minerio(det, reg, rng),
    # a decoração parte 3 (18/10/2026, a frente 1C): o MINÉRIO DE FERRO EMPOBRECIDO do dono (a carga da gôndola, a resposta 6: "a textura de
    # ferro é reduzida, representando pouca quantidade de ferro na pedra") e o RACHÃO da mina (a carga do fora de estrada); os de antes não
    # leem estas chaves
    "minerio_empobrecido": lambda det, reg, rng, face: _minerio_empobrecido(det, reg, rng),
    "rachao": lambda det, reg, rng, face: _rachao(det, reg, rng),
    # a logística (o ajuste do M4A1, 07/10/2026: a paleteira): a madeira do pallet, o papelão das caixas e o saco de ráfia
    "madeira_de_pallet": lambda det, reg, rng, face: _madeira_de_pallet(det, reg, rng),
    "papelao": lambda det, reg, rng, face: _papelao(det, reg, rng, face),
    "saco": lambda det, reg, rng, face: _saco(det, reg, rng),
    "lona_rasgada": lambda det, reg, rng, face: _lona_rasgada(det, reg, rng),
    # os aviões (M4A2a, 08/10/2026; lab/veiculos/_aviao.py): só os tipos AVIAO usam estes, e os 31 de antes saem byte a byte
    # iguais (as chaves novas nunca são lidas por eles)
    "aluminio": lambda det, reg, rng, face: _aluminio(det, reg, rng),
    "borracha": lambda det, reg, rng, face: _bloco(det, reg, (34, 33, 32), 8, rng),
    "interior_aviao": lambda det, reg, rng, face: _bloco(det, reg, (70, 68, 64), 10, rng),
    "assento": lambda det, reg, rng, face: _bloco(det, reg, (52, 56, 66), 12, rng),
    "isolamento": lambda det, reg, rng, face: _bloco(det, reg, (122, 110, 70), 18, rng),
    "fan": lambda det, reg, rng, face: _fan(det, reg, rng, face),
    "escape": lambda det, reg, rng, face: _bloco(det, reg, (40, 36, 34), 10, rng),
    "radar": lambda det, reg, rng, face: _aco(det, reg, rng, face, (96, 94, 88)),
    # o conserto das respostas do dono (05/11/2026): o DE DENTRO do baú blindado do carro-forte; só ele lê esta chave
    "cofre": lambda det, reg, rng, face: _cofre(det, reg, rng, face),
}


def _cofre(det, reg, rng, face):
    """O DE DENTRO DO BAÚ BLINDADO (o carro-forte; o conserto das respostas do dono, 05/11/2026: pela traseira aberta, o lado de dentro tem de
    se ler como o de dentro): a chapa de aço escura, que não tinge com a cor do carro, com as juntas das placas e os rebites; no piso ("c"),
    a chapa xadrez."""
    h, w = _bloco(det, reg, (46, 47, 49), 8, rng)
    u0, v0, u1, v1 = reg
    if face == "c":
        yy, xx = np.mgrid[0:h, 0:w]
        gomo = ((xx + yy) % 4 == 0) & (yy % 2 == 0)
        det[v0:v1, u0:u1, :3][gomo] = (76, 77, 80)
        return
    for x in range(u0 + 7, u1 - 1, 8):
        det[v0:v1, x, :3] = (30, 30, 32)
    for y in range(v0 + 2, v1 - 1, 6):
        for x in range(u0 + 3, u1 - 1, 8):
            det[y, x, :3] = (84, 84, 86)


def _aluminio(det, reg, rng):
    """O alumínio à mostra do avião (o bordo de ataque, o trem, as pás): o cinza claro com as manchas do tempo, nos detalhes
    (não tinge com a cor do avião)."""
    h, w = _bloco(det, reg, (150, 150, 146), 12, rng)
    u0, v0, u1, v1 = reg
    mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=3) > 0.68
    det[v0:v1, u0:u1, :3][mancha] = (det[v0:v1, u0:u1, :3][mancha] * 0.86).astype(np.uint8)


def _fan(det, reg, rng, face):
    """O fan do motor visto de frente: o anel escuro, as pás em raios e o cone do meio (o "spinner"); dos lados, o escuro."""
    u0, v0, u1, v1 = reg
    h, w = _bloco(det, reg, (30, 30, 32), 6, rng)
    if face not in ("n", "s") or w < 6 or h < 6:
        return
    cy, cx = h / 2 - 0.5, w / 2 - 0.5
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.hypot(yy - cy, xx - cx)
    ang = np.arctan2(yy - cy, xx - cx)
    r = min(w, h) / 2
    pas = (d < r - 0.8) & (np.abs(((ang * 18 / (2 * np.pi)) % 1) - 0.5) > 0.30)
    det[v0:v1, u0:u1, :3][pas] = (112, 112, 108)
    cone = d <= max(1.2, r * 0.28)
    det[v0:v1, u0:u1, :3][cone] = (58, 58, 56)
    det[v0:v1, u0:u1, 3][d > r + 0.3] = 0


def _lona_rasgada(det, reg, rng):
    """A lona da carreta de bagagem, desbotada e rasgada: os furos e a beira comida (transparentes)."""
    h, w = _bloco(det, reg, (84, 90, 86), 16, rng)
    u0, v0, u1, v1 = reg
    furo = ruido(int(rng.integers(1 << 30)), (h, w), escala=3) > 0.74
    if h >= 4:
        for x in range(w):
            furo[h - 1 - int(rng.integers(0, max(1, h // 5))):, x] = True
    det[v0:v1, u0:u1, 3][furo] = 0


def _madeira_de_pallet(det, reg, rng):
    """O pinho do pallet, cinza do tempo, com os veios escuros e um prego aqui e ali."""
    h, w = _bloco(det, reg, (148, 128, 98), 18, rng)
    u0, v0, u1, v1 = reg
    for y in range(v0 + 1, v1, 2):
        det[y, u0:u1, :3] = (det[y, u0:u1, :3] * 0.86).astype(np.uint8)
    pregos = rng.random((h, w)) < 0.03
    det[v0:v1, u0:u1, :3][pregos] = (70, 64, 58)


def _papelao(det, reg, rng, face):
    """O papelão desbotado; em cima, a fita (sem nada escrito) atravessando a tampa."""
    h, w = _bloco(det, reg, (150, 116, 76), 14, rng)
    u0, v0, u1, v1 = reg
    if face == "c" and h >= 3:
        meio = v0 + h // 2
        det[meio:meio + 1, u0:u1, :3] = (178, 158, 116)
    manchas = ruido(int(rng.integers(1 << 30)), (h, w), escala=3) > 0.7
    det[v0:v1, u0:u1, :3][manchas] = (det[v0:v1, u0:u1, :3][manchas] * 0.8).astype(np.uint8)


def _saco(det, reg, rng):
    """O saco de ráfia claro, a trama em xadrez fino e a costura escura nas bordas."""
    h, w = _bloco(det, reg, (176, 166, 136), 12, rng)
    u0, v0, u1, v1 = reg
    yy, xx = np.mgrid[0:h, 0:w]
    trama = (yy + xx) % 2 == 0
    det[v0:v1, u0:u1, :3][trama] = (det[v0:v1, u0:u1, :3][trama] * 0.93).astype(np.uint8)
    if h >= 3 and w >= 3:
        det[v0, u0:u1, :3] = (122, 112, 90)
        det[v1 - 1, u0:u1, :3] = (122, 112, 90)


def _minerio(det, reg, rng):
    h, w = _bloco(det, reg, (92, 56, 42), 26, rng)
    u0, v0, u1, v1 = reg
    graos = rng.random((h, w)) < 0.22
    det[v0:v1, u0:u1, :3][graos] = (np.array((52, 36, 30)) + (rng.random((int(graos.sum()), 3)) - 0.5) * 14).clip(0, 255).astype(np.uint8)


def _minerio_empobrecido(det, reg, rng):
    """A pedra cinza com POUCA pinta de ferro (o minério de ferro empobrecido do dono, 18/10/2026): a CARA DO BLOCO da frente 1M (o minerio()
    do lab/gera_mineradora.py; a costura da integração da onda 1, 18/10/2026, a resposta 6 do dono): o cinza da pedra comum (124) com o grão,
    ~5% dos pixels mais escuros (x 0,84) e ~2% de pintas de ferro nas três cores do bloco (o ocre, a ferrugem e o bege), cada uma com o pixel
    do lado (60%) e o de baixo (40%) mais escuros, a pinta de 1 a 2 px."""
    h, w = _bloco(det, reg, (124, 124, 124), 14, rng)
    u0, v0, u1, v1 = reg
    alvo = det[v0:v1, u0:u1, :3]
    escuro = rng.random((h, w)) < 0.055
    alvo[escuro] = (alvo[escuro] * 0.84).astype(np.uint8)
    cores = np.array([(160, 104, 66), (138, 82, 50), (176, 128, 86)], float)
    pintas = rng.random((h, w)) < 0.02
    for k, (y, x) in enumerate(zip(*np.nonzero(pintas))):
        c = cores[k % 3]
        alvo[y, x] = c.astype(np.uint8)
        if x + 1 < w and rng.random() < 0.6:
            alvo[y, x + 1] = (c * 0.86).astype(np.uint8)
        if y + 1 < h and rng.random() < 0.4:
            alvo[y + 1, x] = (c * 0.78).astype(np.uint8)


def _rachao(det, reg, rng):
    """O RACHÃO da mina (a carga do caminhão fora de estrada, 18/10/2026): as pedras quebradas, o cinza claro com as sombras entre elas e
    um ou outro brilho de quina."""
    h, w = _bloco(det, reg, (132, 128, 122), 30, rng)
    u0, v0, u1, v1 = reg
    sombra = rng.random((h, w)) < 0.2
    det[v0:v1, u0:u1, :3][sombra] = (np.array((78, 76, 72)) + (rng.random((int(sombra.sum()), 3)) - 0.5) * 12).clip(0, 255).astype(np.uint8)
    brilho = rng.random((h, w)) < 0.06
    det[v0:v1, u0:u1, :3][brilho] = (176, 172, 166)


def _chapa(base, det, ferr, reg, material, vidro, rng, face):
    """As chapas dos trens e dos contêineres (M4A1b): a pintura comum (que tinge com a cor do veículo) e, por cima, o
    desenho da chapa, sem palavra nem marca:
    - "juntas:N": a junta das chapas a cada N px, ao longo do comprimento (nos lados e no teto) ou da largura (nas
      testas): a linha escura e o fio claro do lado (as portas de inspeção do capô, as chapas do teto);
    - "ondulado": a chapa ondulada do contêiner (a onda de 4 px em pé nos lados e nas testas, deitada no teto);
    - "porta_conteiner": a folha da porta do contêiner, com as duas barras da tranca e as dobradiças (nos detalhes).
    Os outros materiais não passam por aqui: a cara dos carros não muda."""
    pintar_face(base, det, ferr, reg, "pintura", vidro, rng, face)
    u0, v0, u1, v1 = reg
    w, h = u1 - u0, v1 - v0
    if w <= 0 or h <= 0:
        return
    alvo = base[v0:v1, u0:u1, :3]
    em_pe = face in ("l", "o", "n", "s")
    if material.startswith("juntas:"):
        n = max(2, int(material.split(":")[1]))
        # nos lados e nas testas a junta fica em pé (colunas); no teto e no fundo, atravessada (linhas)
        if em_pe:
            for x in range(n - 1, w - 1, n):
                alvo[:, x] = (alvo[:, x] * 0.74).astype(np.uint8)
                alvo[:, x + 1] = np.minimum(255, alvo[:, x + 1] * 1.06).astype(np.uint8)
        else:
            for y in range(n - 1, h - 1, n):
                alvo[y, :] = (alvo[y, :] * 0.74).astype(np.uint8)
                alvo[y + 1, :] = np.minimum(255, alvo[y + 1, :] * 1.06).astype(np.uint8)
        return
    if material == "ondulado":
        onda = np.array([1.07, 1.0, 0.84, 0.93])
        if em_pe:
            fator = onda[np.arange(w) % 4][None, :]
        else:
            fator = onda[np.arange(h) % 4][:, None]
        alvo[...] = np.clip(alvo * fator[..., None], 0, 255).astype(np.uint8)
        return
    if material == "porta_conteiner" and face in ("n", "s"):
        # as duas barras da tranca (de cima a baixo) e as quatro dobradiças da beira de fora, no aço escuro
        for x in (u0 + w // 3, u0 + (2 * w) // 3):
            det[v0 + 1:v1 - 1, x, :3] = (74, 72, 68)
            det[v0 + 1:v1 - 1, x, 3] = 255
            # a manopla da tranca, na altura da mão
            ym = v0 + (h * 3) // 5
            det[ym:ym + 1, max(u0, x - 2):x + 1, :3] = (60, 58, 54)
            det[ym:ym + 1, max(u0, x - 2):x + 1, 3] = 255
        for y in (v0 + 3, v0 + h // 3, v0 + (2 * h) // 3, v1 - 4):
            for x in (u0, u1 - 2):
                det[y:y + 2, x:x + 2, :3] = (62, 60, 56)
                det[y:y + 2, x:x + 2, 3] = 255


# ------------------------------------------------------------------------- as peças reconhecíveis (a atualização de variação)
# 17/10/2026, a frente 1V (o pedido do dono de 16/10/2026: as peças "indistinguíveis — parecem blocos pretos genéricos"; o plano da
# variação, §5.2 B e C, §9.7): o contraste antes do detalhe. Só as peças soltas dos carros e o caminhão de lixo usam estes: os veículos
# de antes não leem nenhuma chave nova (os PNG deles só mudam onde o modelo mudou).


def _banda(det, reg, rng, face):
    """A BANDA DE RODAGEM do pneu velho (a arte comum do pneu, §9.7): a borracha cinza de pó e sol (não preta), com os sulcos na
    diagonal mais escuros, a cada 3 px."""
    h, w = _bloco(det, reg, (92, 88, 81), 10, rng)
    u0, v0, u1, v1 = reg
    yy, xx = np.mgrid[0:h, 0:w]
    sulco = ((xx + yy) % 3) == 0
    det[v0:v1, u0:u1, :3][sulco] = (np.array((60, 58, 54)) + (rng.random((int(sulco.sum()), 3)) - 0.5) * 6).clip(0, 255).astype(np.uint8)
    if face in ("n", "s", "l", "o") and h >= 3:
        # o OMBRO redondo do pneu: a linha escura em cima e embaixo da banda (na pilha, o vão escuro entre um pneu e o outro)
        det[v0, u0:u1, :3] = (44, 42, 39)
        det[v1 - 1, u0:u1, :3] = (44, 42, 39)


def _forro(det, reg, rng, face):
    """O FORRO de dentro da porta caída (de cara para cima, a porta mostra ele): o painel cinza-bege, o descanso de braço (a faixa escura
    ao comprido), a maçaneta de dentro (o ponto claro), a manivela e o alto-falante redondo (o anel escuro com o miolo)."""
    h, w = _bloco(det, reg, (132, 124, 110), 10, rng)
    u0, v0, u1, v1 = reg
    if h < 4 or w < 6:
        return
    yy, xx = np.mgrid[0:h, 0:w]
    # o descanso de braço: uma faixa de 2 px a um terço, de ponta a ponta do lado mais comprido
    if w >= h:
        faixa = (yy >= h // 3) & (yy < h // 3 + 2)
        cx, cy = w * 0.72, h * 0.70
    else:
        faixa = (xx >= w // 3) & (xx < w // 3 + 2)
        cx, cy = w * 0.70, h * 0.72
    det[v0:v1, u0:u1, :3][faixa] = (72, 68, 62)
    r = max(1.5, min(w, h) * 0.18)
    d = np.hypot(xx + 0.5 - cx, yy + 0.5 - cy)
    det[v0:v1, u0:u1, :3][(d <= r) & (d > r - 1)] = (46, 44, 42)
    det[v0:v1, u0:u1, :3][d <= max(0.6, r * 0.35)] = (70, 68, 64)
    # a maçaneta de dentro (o cromo) e a manivela
    det[v0 + max(0, h // 3 - 2), u0 + max(0, w // 5), :3] = (176, 176, 170)
    det[v0 + min(h - 1, h // 3 + 3), u0 + max(0, w // 5) + 1, :3] = (60, 58, 54)


def _esqueleto(det, reg, rng, face):
    """O ESQUELETO DE REFORÇO de baixo do capô (o primer escuro) com o X claro e as bordas: aparece do lado que levantou."""
    h, w = _bloco(det, reg, (74, 70, 62), 10, rng)
    u0, v0, u1, v1 = reg
    yy, xx = np.mgrid[0:h, 0:w]
    if h > 1 and w > 1:
        a = np.abs(yy / max(1, h - 1) - xx / max(1, w - 1)) < 0.6 / max(h, w) * 2
        b = np.abs(yy / max(1, h - 1) - (1 - xx / max(1, w - 1))) < 0.6 / max(h, w) * 2
        borda = (yy == 0) | (yy == h - 1) | (xx == 0) | (xx == w - 1)
        det[v0:v1, u0:u1, :3][a | b | borda] = (104, 98, 86)


def _lasca(det, reg, rng, face):
    """A LASCA DE VIDRO no chão (as miudezas e a moldura da porta): o vidro esverdeado com o pixel de brilho."""
    h, w = _bloco(det, reg, (124, 140, 144), 12, rng)
    u0, v0, u1, v1 = reg
    det[v0, u0, :3] = (214, 222, 224)


def _grade_de_carro(det, reg, rng, face):
    """A GRADE da frente do carro (a frente arrancada): as aletas deitadas escuras e o quadro cinza em volta."""
    h, w = _bloco(det, reg, (92, 90, 86), 8, rng)
    u0, v0, u1, v1 = reg
    for y in range(v0 + 1, v1 - 1, 2):
        det[y, u0 + 1:u1 - 1, :3] = (32, 32, 31)


def _colmeia(det, reg, rng, face):
    """A COLMEIA do radiador solto (o alumínio, em qualquer face): as aletas claras em pé com o vão escuro entre elas, o quadro de aço e
    umas aletas amassadas e enferrujadas."""
    h, w = _bloco(det, reg, (132, 130, 122), 8, rng)
    u0, v0, u1, v1 = reg
    for x in range(u0 + 1, u1 - 1, 2):
        det[v0:v1, x, :3] = (det[v0:v1, x, :3] * 0.55).astype(np.uint8)
    mancha = (ruido(int(rng.integers(1 << 30)), (h, w), escala=2) > 0.7) & (rng.random((h, w)) < 0.7)
    det[v0:v1, u0:u1, :3][mancha] = (np.array((112, 64, 34)) + (rng.random((int(mancha.sum()), 3)) - 0.5) * 18).clip(0, 255).astype(np.uint8)


MATERIAIS_FIXOS.update({
    "banda": _banda,
    "forro": _forro,
    "esqueleto": _esqueleto,
    "lasca": _lasca,
    "grade_de_carro": _grade_de_carro,
    "colmeia": _colmeia,
})


# --------------------------------------------------------------------- os materiais da frente 3C (a decoração parte 3, a onda 3, 31/10/2026)
def _esteira(det, reg, rng, face):
    """A esteira da escavadeira: as sapatas de aço escuro com as garras atravessadas (a cada 3 px), gastas e com a ferrugem nas bordas."""
    h, w = _bloco(det, reg, (52, 50, 48), 14, rng)
    u0, v0, u1, v1 = reg
    yy, xx = np.mgrid[0:h, 0:w]
    # a garra corre de lado: nas faces de lado (l, o) a correia anda em u; em cima e embaixo, em v
    corre_em_u = face in ("l", "o", "n", "s")
    k = (xx if corre_em_u else yy) % 3
    escuro = k == 0
    det[v0:v1, u0:u1, :3][escuro] = (28, 28, 27)
    claro = k == 1
    det[v0:v1, u0:u1, :3][claro] = np.clip(det[v0:v1, u0:u1, :3][claro].astype(int) + 22, 0, 255).astype(np.uint8)
    mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=3) > 0.72
    det[v0:v1, u0:u1, :3][mancha] = (96, 58, 34)


def _bag(det, reg, rng, face):
    """O bag de ráfia branco (o big bag do catador): a trama larga em xadrez, a sujeira de baixo e a costura escura."""
    h, w = _bloco(det, reg, (214, 210, 196), 10, rng)
    u0, v0, u1, v1 = reg
    yy, xx = np.mgrid[0:h, 0:w]
    trama = (yy + xx) % 2 == 0
    det[v0:v1, u0:u1, :3][trama] = (det[v0:v1, u0:u1, :3][trama] * 0.92).astype(np.uint8)
    suja = (yy > h * 0.6) & (rng.random((h, w)) < 0.35)
    det[v0:v1, u0:u1, :3][suja] = (det[v0:v1, u0:u1, :3][suja] * 0.8).astype(np.uint8)
    if face not in ("c", "b") and h >= 4:
        det[v0 + 1, u0:u1, :3] = (150, 146, 132)


def _reciclavel(det, reg, rng, face):
    """A boca do bag cheia: as garrafas PET (o verde, o azul, o transparente) e as latinhas de alumínio misturadas, sem letra."""
    h, w = _bloco(det, reg, (120, 128, 120), 30, rng)
    u0, v0, u1, v1 = reg
    cores = [(150, 196, 170), (120, 170, 200), (206, 214, 214), (176, 180, 184), (196, 198, 200), (70, 120, 80), (180, 60, 50)]
    for _ in range(max(2, w * h // 5)):
        x, y = int(rng.integers(0, w)), int(rng.integers(0, h))
        c = cores[int(rng.integers(len(cores)))]
        x1, y1 = min(w, x + 1 + int(rng.integers(2))), min(h, y + 1 + int(rng.integers(2)))
        det[v0 + y:v0 + y1, u0 + x:u0 + x1, :3] = c


def _papelao_camadas(det, reg, rng, face):
    """O papelão desmontado em camadas amarradas: o pardo com as linhas escuras de 1 px (cada folha) e a corda clara atravessando."""
    h, w = _bloco(det, reg, (156, 122, 82), 14, rng)
    u0, v0, u1, v1 = reg
    if face not in ("c", "b"):
        for y in range(1, h, 2):
            det[v0 + y, u0:u1, :3] = (det[v0 + y, u0:u1, :3] * 0.78).astype(np.uint8)
    for x in (w // 3, 2 * w // 3):
        if 0 <= x < w:
            det[v0:v1, u0 + x, :3] = (196, 184, 150)


def _anuncio(det, reg, rng, k, rasgado=False):
    """O ANÚNCIO SEM PALAVRA do vagão (a frente 3C): uma das 12 imagens do painel_de_anuncio da 1R (lab/gera_rua.py, IMAGENS: o desenho
    compartilhado), na medida da face, envelhecida; o rasgado tira tiras de alto a baixo e mostra o papel de baixo."""
    import gera_rua
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    if h < 1 or w < 1:
        return
    c = gera_rua.IMAGENS[k % len(gera_rua.IMAGENS)](max(w, 2), max(h, 2), rng)[:h, :w]
    c = c * (0.88 + rng.random((h, w, 1)) * 0.08) + np.array((150, 140, 120)) * 0.06
    if rasgado:
        for x in range(w):
            if rng.random() < 0.38:
                ate = int(rng.integers(h // 3, h + 1))
                c[:ate, x] = (214, 208, 190) if rng.random() < 0.6 else (160, 150, 130)
    det[v0:v1, u0:u1, :3] = np.clip(c, 0, 255).astype(np.uint8)
    det[v0:v1, u0:u1, 3] = 255


def _mapa_fundo(det, reg, rng, face):
    """O fundo claro da faixa do mapa sobre as portas (a arte do mapa_do_metro da 1R: o papel claro com as bordas escuras)."""
    h, w = _bloco(det, reg, (226, 222, 210), 6, rng)
    u0, v0, u1, v1 = reg
    if h >= 3:
        det[v0, u0:u1, :3] = (64, 64, 70)
        det[v1 - 1, u0:u1, :3] = (64, 64, 70)


def _colete(det, reg, rng, face):
    """O colete do mototaxista: o laranja com a faixa refletiva cinza (sem letra; o número é o decalque do lado de trás)."""
    h, w = _bloco(det, reg, (226, 112, 34), 12, rng)
    u0, v0, u1, v1 = reg
    if h >= 4:
        y = h * 2 // 3
        det[v0 + y:v0 + y + 1, u0:u1, :3] = (186, 190, 190)


def _preferencial(det, reg, rng, face, cor):
    """O assento preferencial do vagão numa cor (o azul-escuro ou o amarelo), com o pictograma branco no encosto (a cadeira de rodas, a
    bengala ou a grávida: a silhueta sem rosto, como a da placa de pedestre)."""
    h, w = _bloco(det, reg, cor, 10, rng)
    u0, v0, u1, v1 = reg
    if face in ("n", "s", "l", "o") and h >= 6 and w >= 5:
        cx, cy = w // 2, h // 2
        figura = int(rng.integers(3))
        branco = (236, 236, 230)
        det[v0 + cy - 3:v0 + cy - 2, u0 + cx - 1:u0 + cx + 1, :3] = branco
        det[v0 + cy - 2:v0 + cy + 1, u0 + cx - 1:u0 + cx + 1, :3] = branco
        if figura == 0:
            det[v0 + cy + 1:v0 + cy + 3, u0 + cx - 2:u0 + cx + 2, :3] = branco
        elif figura == 1:
            det[v0 + cy - 2:v0 + cy + 3, u0 + cx + 1:u0 + cx + 2, :3] = branco
            det[v0 + cy + 1:v0 + cy + 3, u0 + cx - 1:u0 + cx, :3] = branco
        else:
            det[v0 + cy - 1:v0 + cy + 1, u0 + cx - 2:u0 + cx - 1, :3] = branco
            det[v0 + cy + 1:v0 + cy + 3, u0 + cx - 1:u0 + cx + 1, :3] = branco


MATERIAIS_FIXOS.update({
    "esteira": _esteira,
    "bag": _bag,
    "reciclavel": _reciclavel,
    "papelao_camadas": _papelao_camadas,
    "mapa_fundo": _mapa_fundo,
    "colete": _colete,
    "preferencial_azul": lambda det, reg, rng, face: _preferencial(det, reg, rng, face, (40, 56, 110)),
    "preferencial_amarelo": lambda det, reg, rng, face: _preferencial(det, reg, rng, face, (214, 176, 40)),
})
for _k in range(12):
    MATERIAIS_FIXOS[f"anuncio_{_k}"] = (lambda kk: lambda det, reg, rng, face: _anuncio(det, reg, rng, kk))(_k)
    MATERIAIS_FIXOS[f"anuncio_rasgado_{_k}"] = (lambda kk: lambda det, reg, rng, face: _anuncio(det, reg, rng, kk, True))(_k)


# --------------------------------------------------------------------- os materiais da frente 4C (a decoração parte 3, a onda 4, 05/11/2026)
# A CHAMA DOS BOMBEIROS (a lista §3.2, `frota_dos_bombeiros`: "a chama do lab/veiculos/bombeiro.py vai para o gerador"): o desenho 8 x 8
# esticado na face, das cores do letreiro dos bombeiros (o laranja, o amarelo, o miolo claro), transparente fora dele; o mesmo do bombeiro.py
# de antes (a mesma conta, o mesmo sorteio: o bombeiro sai byte a byte igual), agora para a frota inteira (o auto-tanque, o auto-resgate, a
# picape de comando, o auto-escada)
CHAMA = (
    "....#...",
    "...##...",
    "...###..",
    "..####.#",
    ".##oo###",
    ".#oooo##",
    ".#oYYo#.",
    "..####..",
)
CORES_CHAMA = {"#": (216, 120, 46), "o": (232, 192, 74), "Y": (240, 224, 160)}


def _chama(det, reg, rng, face):
    """O material 'chama': o desenho 8 x 8 esticado na face (o pixel mais perto), transparente fora dele (só nas faces de lado)."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    if face not in ("l", "o") or h <= 0 or w <= 0:
        return
    for y in range(h):
        linha = CHAMA[min(7, y * 8 // h)]
        for x in range(w):
            # na face do lado direito (+X, "l") o desenho sai espelhado, para a chama lamber para a frente nos dois
            col = x * 8 // w if face == "o" else 7 - x * 8 // w
            ch = linha[min(7, col)]
            if ch in CORES_CHAMA:
                cor = np.clip(np.array(CORES_CHAMA[ch], float) + (rng.random(3) - 0.5) * 12, 0, 255)
                det[v0 + y, u0 + x, :3] = cor.astype(np.uint8)
                det[v0 + y, u0 + x, 3] = 255


def _chapa_conteiner(det, reg, rng, face):
    """A CHAPA DO CONTÊINER DE PORÃO na carreta (a frente 4C): o alumínio claro que não tinge, com a junta das chapas a cada 6 px (a linha
    escura) e os rebites claros ao lado dela."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    _bloco(det, reg, (176, 178, 176), 10, rng)
    yy, xx = np.mgrid[0:h, 0:w]
    junta = (xx % 6 == 5) if face in ("n", "s", "l", "o") else (yy % 6 == 5)
    det[v0:v1, u0:u1, :3][junta] = (110, 112, 112)


def _rolo_lona(det, reg, rng, face, cor=(184, 162, 122)):
    """O ROLO DE MANGUEIRA de lona bege (as persianas abertas, EM 37): nas faces de lado do rolo (l e o: o eixo dele em x), as voltas da
    mangueira em anéis (o bege com a linha escura de cada volta) e o miolo escuro; nas outras, a lona com as voltas de lado. 'cor': a da
    mangueira (o "rolo_borracha", a preta do caminhão-tanque militar, MI 36)."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    _bloco(det, reg, cor, 12, rng)
    yy, xx = np.mgrid[0:h, 0:w]
    if face in ("l", "o"):
        d = np.hypot(yy + 0.5 - h / 2, xx + 0.5 - w / 2)
        r = min(w, h) / 2
        fora = d > r + 0.2
        det[v0:v1, u0:u1, 3][fora] = 0
        volta = (np.floor(d * 1.6) % 2 == 1) & ~fora
        det[v0:v1, u0:u1, :3][volta] = (det[v0:v1, u0:u1, :3][volta] * 0.72).astype(np.uint8)
        miolo = d < max(0.8, r * 0.28)
        det[v0:v1, u0:u1, :3][miolo] = (40, 36, 30)
    else:
        volta = (xx % 2 == 1) if face in ("c", "b") else (yy % 2 == 1)
        det[v0:v1, u0:u1, :3][volta] = (det[v0:v1, u0:u1, :3][volta] * 0.8).astype(np.uint8)


def _roletes(det, reg, rng, face):
    """A MESA DE ROLETES (a carreta de contêiner, AE 34): os cilindros de aço claros a cada 2 px, o vão escuro entre eles."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    _bloco(det, reg, (150, 150, 146), 10, rng)
    yy, xx = np.mgrid[0:h, 0:w]
    vao = (yy % 2 == 1)
    det[v0:v1, u0:u1, :3][vao] = (44, 44, 44)


def _sanfona(det, reg, rng, face):
    """A SANFONA do ônibus articulado (RU 19): o fole de borracha preta canelado em dobras de 1 px (a dobra clara e a funda)."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    _bloco(det, reg, (40, 40, 42), 6, rng)
    yy, xx = np.mgrid[0:h, 0:w]
    dobra = (xx % 2 == 0) if face in ("l", "o", "c", "b") else (yy % 2 == 0)
    det[v0:v1, u0:u1, :3][dobra] = (62, 62, 64)


def _refletiva(det, reg, rng, face):
    """A FAIXA REFLETIVA (o CCI do aeroporto, o reboque de obra): as listras diagonais vermelhas e brancas desbotadas."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    _bloco(det, reg, (214, 210, 200), 8, rng)
    yy, xx = np.mgrid[0:h, 0:w]
    lista = ((xx + yy) // 3) % 2 == 0
    det[v0:v1, u0:u1, :3][lista] = (170, 50, 40)


def _seta(det, reg, rng, face, sentido):
    """O PAINEL DE SETA do reboque de sinalização (MI 38, o fundido): o painel preto com as LENTES apagadas (o âmbar baço) desenhando a seta
    para a esquerda (sentido -1) ou para a direita (1), uma lente a cada 2 px; nada aceso."""
    u0, v0, u1, v1 = reg
    h, w = v1 - v0, u1 - u0
    _bloco(det, reg, (26, 26, 24), 6, rng)
    if w < 6 or h < 4:
        return
    yy, xx = np.mgrid[0:h, 0:w]
    lente = (xx % 2 == 0) & (yy % 2 == 0)
    # a seta: a haste no meio (um terço da altura) e a ponta em triângulo no lado do sentido
    xn = (xx + 0.5) / w if sentido > 0 else 1 - (xx + 0.5) / w
    yn = np.abs((yy + 0.5) / h - 0.5)
    haste = (xn > 0.12) & (xn < 0.62) & (yn < 0.14)
    ponta = (xn >= 0.55) & (xn < 0.9) & (yn < (0.9 - xn) * 1.35)
    alvo = lente & (haste | ponta)
    det[v0:v1, u0:u1, :3][alvo] = (np.array((128, 96, 40)) + (rng.random((int(alvo.sum()), 3)) - 0.5) * 14).clip(0, 255).astype(np.uint8)


MATERIAIS_FIXOS.update({
    "seta_e": lambda det, reg, rng, face: _seta(det, reg, rng, face, -1),
    "seta_d": lambda det, reg, rng, face: _seta(det, reg, rng, face, 1),
    # a rede de carga do pallet de avião (a malha larga, vazada) e o alumínio do contêiner de porão com as juntas das chapas
    "rede_larga": lambda det, reg, rng, face: _vazado(det, reg, rng, (28, 28, 28), 4, 4),
    "chapa_conteiner": lambda det, reg, rng, face: _chapa_conteiner(det, reg, rng, face),
    "chama": _chama,
    "rolo_lona": _rolo_lona,
    "rolo_borracha": lambda det, reg, rng, face: _rolo_lona(det, reg, rng, face, (58, 58, 56)),
    "roletes": _roletes,
    "sanfona": _sanfona,
    "refletiva": _refletiva,
})


def pintar_face(base, det, ferr, reg, material, vidro, rng, face="n"):
    u0, v0, u1, v1 = reg
    if u1 <= u0 or v1 <= v0:
        return
    if "+" in material:
        # a base e os decalques por cima (na ordem)
        base_mat, *decalques = material.split("+")
        pintar_face(base, det, ferr, reg, base_mat, vidro, rng, face)
        for d in decalques:
            decalque(det, reg, d, rng)
        return
    w, h = u1 - u0, v1 - v0
    if material == "nada":
        return
    if material.startswith("juntas:") or material in ("ondulado", "porta_conteiner"):
        # as chapas dos trens (M4A1b): a pintura com as juntas, a ondulação do contêiner ou as barras da porta dele
        _chapa(base, det, ferr, reg, material, vidro, rng, face)
        return
    if material == "pintura2":
        # a segunda cor (o teto do ônibus, o baú do caminhão, a faixa): igual à pintura, mas na textura
        # <tipo>_pintura2.png, que o jogo tinge com a cor 2 do veículo
        pintar_face(PINTURA2[0], det, ferr, reg, "pintura", vidro, rng, face)
        return
    if material == "casco":
        # os aviões (M4A2a): a chapa do casco, o cinza liso que o jogo tinge com a cor; o tom (o desbote) e a ferrugem vêm
        # depois, pelo ponto no espaço (lab/veiculos/_aviao.py, pos_pintura): as placas estreitas do casco, pintadas uma a
        # uma, davam listras de ferrugem e uma junta a cada placa
        base[v0:v1, u0:u1, :3] = 214
        base[v0:v1, u0:u1, 3] = 255
        return
    if material == "vidro_trincado":
        # os aviões (M4A2a): o vidro trincado de um grupo próprio ("vidro_trincado"), pintado no PNG único dos detalhes (o
        # tipo do avião tem m.detalhe_unico: o jogo mostra o grupo do vidro da ficha, não um PNG por vidro)
        pintar_face(base, det, ferr, reg, "vidro", "trincado" if vidro == "inteiro" else vidro, rng, face)
        return
    if material == "madeira":
        # a madeira da carroceria: as tábuas no cinza da pintura 2 (tingem com a cor 2)
        pintar_face(PINTURA2[0], det, ferr, reg, "pintura", vidro, rng, face)
        alvo = PINTURA2[0]
        if face in ("c", "b"):
            for x in range(u0 + 3, u1, 4):
                alvo[v0:v1, x, :3] = (alvo[v0:v1, x, :3] * 0.72).astype(np.uint8)
        else:
            for y in range(v0 + 3, v1, 4):
                alvo[y, u0:u1, :3] = (alvo[y, u0:u1, :3] * 0.72).astype(np.uint8)
        return
    if material == "porta_bau":
        # a porta de trás do baú: a pintura 2, as duas barras de trinco e as dobradiças
        pintar_face(PINTURA2[0], det, ferr, reg, "pintura", vidro, rng, face)
        for x in (u0 + w // 4, u1 - 1 - w // 4):
            det[v0 + 1:v1 - 1, x, :3] = (70, 70, 66)
            det[v0 + 1:v1 - 1, x, 3] = 255
        for y in (v0 + 2, v1 - 3):
            det[y, u0:u0 + 2, :3] = (60, 58, 54)
            det[y, u0:u0 + 2, 3] = 255
            det[y, u1 - 2:u1, :3] = (60, 58, 54)
            det[y, u1 - 2:u1, 3] = 255
        return
    if FERRUGEM_FINA[0] and material in ("aco", "aco_escuro"):
        # o aço da moto e da bicicleta: sem a ferrugem fixa; as manchas crescem com o grau (FERRUGEM_FINA)
        _bloco(det, reg, (104, 104, 100) if material == "aco" else (54, 54, 52), 18, rng)
        _ferrugem_do_aco(ferr, reg, rng)
        return
    if material in MATERIAIS_FIXOS:
        MATERIAIS_FIXOS[material](det, reg, rng, face)
        return
    if material.startswith("luz:"):
        # a lente do giroflex: a cor viva no meio, a borda escura, um reflexo claro
        cor = cor_hex(material[4:])
        lente = np.clip(cor + (rng.random((h, w, 1)) - 0.5) * 18, 0, 255)
        if w > 2 and h > 2:
            lente[0, :] *= 0.6
            lente[-1, :] *= 0.6
            lente[:, 0] *= 0.6
            lente[:, -1] *= 0.6
            lente[1, 1:min(w - 1, 3)] = np.minimum(255, cor * 0.5 + 140)
        det[v0:v1, u0:u1, :3] = lente.astype(np.uint8)
        det[v0:v1, u0:u1, 3] = 255
        return
    if material.startswith("tecido:"):
        # o pano e o plástico da carga (a atualização de variação, 17/10/2026: as malas, as cintas, os sacos): a cor fixa na camada dos
        # detalhes, sem tingir e sem ferrugem (o pano não enferruja), com o grão do tecido
        _bloco(det, reg, cor_hex(material[7:]), 12, rng)
        return
    if material.startswith("cor:"):
        # a pintura de cor fixa (a viatura, o caminhão de bombeiro): vai na camada dos detalhes, sem tingir,
        # com o mesmo desbote, a mesma sujeira e a mesma ferrugem da pintura comum
        fixa = cor_hex(material[4:])
        provisoria = np.zeros_like(base[v0:v1, u0:u1])
        pintar_face(base_falsa := np.zeros_like(base), det, ferr, reg, "pintura", vidro, rng, face)
        tom = base_falsa[v0:v1, u0:u1, :3].astype(float) / 255.0 / 0.84
        det[v0:v1, u0:u1, :3] = np.clip(fixa * tom, 0, 255).astype(np.uint8)
        det[v0:v1, u0:u1, 3] = 255
        del provisoria
        return
    if material in ("pintura", "frente", "traseira", "traseira_alta"):
        # o cinza que o jogo tinge com a cor do carro: desbotado em manchas largas (mais no que pega sol)
        desbote = ruido(int(rng.integers(1 << 30)), (h, w), escala=6)
        tom = 0.84 + 0.06 * (rng.random((h, w)) - 0.5) + 0.10 * (desbote - 0.5) + (0.05 if face == "c" else 0)
        if face in ("l", "n", "o", "s"):
            # a sujeira (poeira e lama secas) que escurece a parte de baixo das laterais, em qualquer cor
            sujeira = ruido(int(rng.integers(1 << 30)), (h, w), escala=3)
            tom = tom - 0.16 * ((np.arange(h)[:, None] + 0.5) / h) ** 1.5 * (0.4 + sujeira)
        cinza = np.clip(tom, 0, 1)
        base[v0:v1, u0:u1, :3] = (cinza[..., None] * 255).astype(np.uint8)
        base[v0:v1, u0:u1, 3] = 255
        # a junta da lataria nas bordas da face
        if w > 2 and h > 2:
            base[v0:v1, u0, :3] = (base[v0:v1, u0, :3] * 0.8).astype(np.uint8)
            base[v0, u0:u1, :3] = (base[v0, u0:u1, :3] * 0.85).astype(np.uint8)
        p = propensao(face, h, w, rng, bordas=not FERRUGEM_FINA[0])
        escorridos = []
        if face in ("l", "n", "o", "s") and h >= 5 and (w > 2 or not FERRUGEM_FINA[0]):
            # os escorridos: a ferrugem que a chuva levou para baixo, a partir de um ponto enferrujado
            for _ in range(max(1, w // 9)):
                escorridos.append((int(rng.integers(w)), int(rng.integers(max(1, h // 2))), int(rng.integers(3, max(4, h - 1)))))
        for k, ferrugem in enumerate(ferr):
            limite = (0.80, 0.69, 0.57)[k]
            alvo = p > limite
            fundo = np.clip((p - limite) / 0.25, 0, 1)[..., None]
            cor = FERRUGEM_CLARA * (1 - fundo) + FERRUGEM_ESCURA * fundo + (rng.random((h, w, 1)) * 24 - 12)
            if k >= 1:
                for ex, ey, comprimento in escorridos[: len(escorridos) * k // 2 + 1]:
                    for y in range(ey, min(h, ey + comprimento)):
                        alvo[y, ex] = True
                        cor[y, ex] = FERRUGEM_CLARA * 0.85
            ferrugem[v0:v1, u0:u1, :3][alvo] = np.clip(cor, 0, 255).astype(np.uint8)[alvo]
            ferrugem[v0:v1, u0:u1, 3][alvo] = 255
        if material == "frente" and w >= 12 and h >= 6:
            # a grade no meio e os farois dos lados (a face da frente: da esquerda do carro para a direita)
            g0, g1 = u0 + w // 3, u1 - w // 3
            det[v0 + 2:v1 - 2, g0:g1, :3] = 40
            det[v0 + 2:v1 - 2:2, g0:g1, :3] = 70
            det[v0 + 2:v1 - 2, g0:g1, 3] = 255
            for fx in (u0 + 2, u1 - 2 - max(3, w // 6)):
                det[v1 - 6:v1 - 3, fx:fx + max(3, w // 6), :3] = (208, 206, 170)
                det[v1 - 6:v1 - 3, fx:fx + max(3, w // 6), 3] = 255
        if material in ("traseira", "traseira_alta") and w >= 12 and h >= 6:
            alto = v0 + 2 if material == "traseira_alta" else v1 - 6
            for fx in (u0 + 1, u1 - 1 - max(3, w // 7)):
                det[alto:alto + 3, fx:fx + max(3, w // 7), :3] = (120, 24, 22)
                det[alto:alto + 3, fx:fx + max(3, w // 7), 3] = 255
            # a placa, sem nada escrito
            pm = (u0 + u1) // 2
            det[v1 - 5:v1 - 2, pm - 4:pm + 4, :3] = (200, 196, 180)
            det[v1 - 5:v1 - 2, pm - 4:pm + 4, 3] = 255
        return
    cores = {
        "plastico": (52, 50, 48), "interior": (58, 50, 44), "chassi": (26, 24, 22), "pneu": (30, 30, 32),
        "roda": (30, 30, 32),
    }
    if material == "vidro":
        if vidro == "sem":
            return
        vid = np.zeros((h, w, 4), np.uint8)
        vid[..., :3] = (42, 52, 58)
        vid[..., 3] = 255
        # o reflexo em diagonal
        for i in range(-h, w, 7):
            for j in range(h):
                x = i + j
                if 0 <= x < w:
                    vid[h - 1 - j, x, :3] = (78, 92, 100)
        if vidro == "trincado":
            # ⛑ 06/10/2026 — com muitos pontos de impacto e as linhas claras, o vidro parecia camuflagem
            # (rodada m4a-carros): agora 1 ou 2 por vidro, as linhas finas e acinzentadas
            for _ in range(1 + w * h // 160):
                cx, cy = int(rng.integers(w)), int(rng.integers(h))
                vid[cy, cx, :3] = (150, 160, 164)
                for _ in range(5):
                    ang = rng.random() * 6.283
                    for t in range(1, 1 + int(rng.integers(2, 6))):
                        x = int(round(cx + np.cos(ang) * t))
                        y = int(round(cy + np.sin(ang) * t))
                        if 0 <= x < w and 0 <= y < h:
                            vid[y, x, :3] = (118, 128, 132)
        det[v0:v1, u0:u1] = vid
        return
    if material in ("aro", "aro_lado"):
        # o aro sem o pneu: aço enferrujado; de lado, o disco com o cubo escuro no meio (os cantos vazados)
        aco = np.clip(np.array((96, 84, 72), float) + (rng.random((h, w, 1)) - 0.5) * 22, 0, 255)
        if not FERRUGEM_FINA[0]:
            mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=2) > 0.6
            aco[mancha] = np.array((112, 60, 30), float) + (rng.random((int(mancha.sum()), 3)) - 0.5) * 16
        alfa = np.full((h, w), 255, np.uint8)
        if material == "aro_lado":
            cy, cx = h / 2 - 0.5, w / 2 - 0.5
            yy, xx = np.mgrid[0:h, 0:w]
            d2 = (yy - cy) ** 2 + (xx - cx) ** 2
            alfa[d2 > (min(w, h) / 2) ** 2 + 0.5] = 0
            aco[d2 <= (min(w, h) * 0.18) ** 2 + 0.3] = (44, 40, 36)
        det[v0:v1, u0:u1, :3] = np.clip(aco, 0, 255).astype(np.uint8)
        det[v0:v1, u0:u1, 3] = alfa
        if FERRUGEM_FINA[0]:
            # o aro da moto e da bicicleta (o disco de freio, a coroa): a ferrugem pelo grau (FERRUGEM_FINA)
            _ferrugem_do_aco(ferr, reg, rng, alfa)
        return
    cor = np.array(cores.get(material, (90, 90, 90)), float)
    bloco = np.clip(cor + (rng.random((h, w, 1)) - 0.5) * 14, 0, 255).astype(np.uint8)
    det[v0:v1, u0:u1, :3] = bloco
    det[v0:v1, u0:u1, 3] = 255
    if material == "roda" and w >= 4 and h >= 4:
        # o aro no meio do pneu
        cy, cx = h / 2 - 0.5, w / 2 - 0.5
        yy, xx = np.mgrid[0:h, 0:w]
        aro = (yy - cy) ** 2 + (xx - cx) ** 2 <= (min(w, h) * 0.3) ** 2
        det[v0:v1, u0:u1, :3][aro] = (112, 110, 104)
    if material == "pneu" and h >= 2:
        det[v0:v1:2, u0:u1, :3] = (22, 22, 24)


def texturas(m):
    """A pintura, os detalhes (um por vidro) e a ferrugem (3 graus) do modelo."""
    rng = np.random.default_rng(zlib.crc32(m.nome.encode("utf-8")))
    FERRUGEM_FINA[0] = bool(getattr(m, "ferrugem_fina", False))
    forma = (m.altura_textura, m.lado, 4)
    base = np.zeros(forma, np.uint8)
    base2 = np.zeros(forma, np.uint8)
    ferr = [np.zeros(forma, np.uint8) for _ in range(3)]
    det = {vid: np.zeros(forma, np.uint8) for vid in VIDROS}
    for c in m.cubos:
        reg = regioes(c)
        for face, material in c["faces"].items():
            semente = int(rng.integers(1 << 30))
            for vid in VIDROS:
                r = np.random.default_rng(semente)
                PINTURA2[0] = base2 if vid == "inteiro" else np.zeros_like(base2)
                pintar_face(base if vid == "inteiro" else np.zeros_like(base), det[vid],
                            ferr if vid == "inteiro" else [np.zeros_like(base)] * 3, reg[face], material, vid, r, face)
    m.pintura2 = base2 if (base2[..., 3] > 0).any() else None
    # a ferrugem de cada grau tem a do grau de baixo
    for k in (1, 2):
        menor = ferr[k - 1][..., 3] > 0
        ferr[k][menor] = ferr[k - 1][menor]
    return base, det, ferr

# ------------------------------------------------------------------------------------- o .bbmodel


def face_nula(c, f):
    """A face não se desenha? (os aviões, M4A2a: a "nada" e a de área zero ficam com "texture": null no .bbmodel, e o jogo não
    as monta: ModeloDoCarro passa o Set<Direction> das outras para o addBox)."""
    w, h, d = tamanho(c)
    area = {"c": w * d, "b": w * d, "n": w * h, "s": w * h, "l": d * h, "o": d * h}[f]
    return c["faces"].get(f) == "nada" or area < 1e-9


def bbmodel(m, previa_png):
    elementos = []
    ids = {}
    # só os tipos AVIAO (M4A2a) escrevem "texture": null: os 31 de antes saem byte a byte iguais
    aviao = getattr(m, "aviao", False)
    for c in m.cubos:
        ident = str(uuid.uuid5(uuid.NAMESPACE_URL, m.nome + "/" + c["nome"]))
        ids[c["nome"]] = ident
        nomes_face = {"n": "north", "s": "south", "l": "east", "o": "west", "c": "up", "b": "down"}
        reg = regioes(c)
        faces = {nome: {"uv": list(reg[f]), "texture": None if aviao and face_nula(c, f) else 0} for f, nome in nomes_face.items()}
        el = {
            "name": c["nome"], "box_uv": True, "rescale": False, "locked": False, "render_order": "default",
            "allow_mirror_modeling": True, "from": c["de"], "to": c["ate"], "autouv": 0, "color": 0,
            "origin": list(m.grupos[c["grupo"]]), "uv_offset": c["uv"], "faces": faces, "type": "cube", "uuid": ident,
        }
        if "rot" in c:
            # o cubo girado (a chapa dobrada do amassado): graus, em volta do pivo dele, como o Blockbench guarda
            el["rotation"] = list(c["rot"])
            el["origin"] = list(c["pivo"])
        elementos.append(el)
    filhos = {g: [] for g in m.grupos}
    for c in m.cubos:
        filhos[c["grupo"]].append(ids[c["nome"]])

    def grupo(nome):
        """O grupo do Blockbench com os cubos dele e os subgrupos (os filhos, pelo m.pais), a rotação e se
        aparece; os escondidos (os aros, as versões amassadas) ficam invisíveis ao abrir."""
        g = {"name": nome, "origin": list(m.grupos[nome]), "color": 0, "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, m.nome + "#" + nome)),
             "export": True, "mirror_uv": False, "isOpen": True, "locked": False, "visibility": nome not in m.ocultos_padrao,
             "autouv": 0, "children": filhos[nome] + [grupo(f) for f in m.grupos if f != "carro" and m.pais.get(f, "carro") == nome]}
        if nome in m.rotacoes:
            g["rotation"] = list(m.rotacoes[nome])
        return g

    return {
        "meta": {"format_version": "4.5", "model_format": "modded_entity", "box_uv": True},
        "name": m.nome, "model_identifier": m.nome, "modded_entity_version": "1.17", "visible_box": [4, 2, 0],
        "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
        "resolution": {"width": m.lado, "height": m.altura_textura},
        "elements": elementos,
        "outliner": [grupo("carro")],
        "textures": [{
            "path": "", "name": m.nome + "_previa.png", "folder": "", "namespace": "", "id": "0", "width": m.lado,
            "height": m.altura_textura, "uv_width": m.lado, "uv_height": m.altura_textura, "particle": False, "render_mode": "default", "visible": True, "mode": "bitmap",
            "saved": True, "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, m.nome + "@textura")),
            "source": "data:image/png;base64," + base64.b64encode(previa_png).decode("ascii"),
        }],
    }


def salvar(arr, caminho):
    Image.fromarray(arr, "RGBA").save(caminho, optimize=True)


def gerar(nome):
    """O modelo pronto: os amassados (se o veiculo amassa), as caixas de UV e as texturas (em m.texturas)."""
    m = TIPOS[nome]()
    m.amassa = METAS.get(nome, {}).get("amassa", True) and getattr(m, "amassa", True)
    amassados.amassar(m, np.random.default_rng(zlib.crc32(("amassar/" + nome).encode("utf-8"))))
    # o passo antes de empacotar (os aviões, M4A2a: a meia escala das peças planas); os outros tipos não têm
    antes = getattr(m, "antes_de_empacotar", None)
    if antes is not None:
        antes(m)
    amassados.empacotar(m)
    m.texturas = amassados.pintar(m, sys.modules[__name__])
    # o passo depois da pintura (os aviões, M4A2a: os furos das janelas, as variantes da pintura 2, a mesma arte nas duas
    # faces da asa); os outros tipos não têm
    pos = getattr(m, "pos_pintura", None)
    if pos is not None:
        pos(m)
    return m


def main():
    os.makedirs(MODELOS, exist_ok=True)
    os.makedirs(TEXTURAS, exist_ok=True)
    previas = []
    pedidos = [a for a in sys.argv[1:] if not a.startswith("--")]
    for nome, fazer in TIPOS.items():
        if pedidos and nome not in pedidos:
            continue
        m = gerar(nome)
        base, det, ferr = m.texturas
        salvar(base, os.path.join(TEXTURAS, f"{nome}_pintura.png"))
        caminho2 = os.path.join(TEXTURAS, f"{nome}_pintura2.png")
        if getattr(m, "aviao", False) or getattr(m, "pintura2_variantes", None) is not None:
            # os aviões (M4A2a) e a camuflagem dos militares (M4A4, 15/10/2026; lab/veiculos/_militar.py): a pintura 2 em VARIANTES, <tipo>_pintura2_<k>.png (k de 1 em diante; a variante 0 é sem a
            # passada), e o k vai nos bits 24 a 27 dos acessórios (TipoDeCarro.variantePintura2)
            variantes = getattr(m, "pintura2_variantes", [])
            for k, arr in enumerate(variantes, 1):
                salvar(arr, os.path.join(TEXTURAS, f"{nome}_pintura2_{k}.png"))
            for k in range(len(variantes) + 1, 16):
                velho = os.path.join(TEXTURAS, f"{nome}_pintura2_{k}.png")
                if os.path.exists(velho):
                    os.remove(velho)
            if os.path.exists(caminho2):
                os.remove(caminho2)
        elif m.pintura2 is not None:
            salvar(m.pintura2, caminho2)
        elif os.path.exists(caminho2):
            os.remove(caminho2)
        if getattr(m, "detalhe_unico", False):
            # o tipo sem vidro (os vagões, o contêiner, a empilhadeira: M4A1b): os três detalhes são iguais, e o jogo usa o
            # "inteiro" nos três (ModelosDosCarros: sem o _trincado, os três apontam para o mesmo PNG); 2 texturas a menos
            # (as marcas dos amassados sorteiam o metal de cada camada à parte: o "inteiro" serve aos três). O avião (M4A2a)
            # tem vidro, mas nos grupos "vidro_inteiro" e "vidro_trincado", que o jogo mostra pela ficha: um PNG só também
            if not getattr(m, "aviao", False) and any(f.split("+")[0] == "vidro" for c in m.cubos for f in c["faces"].values()):
                raise ValueError(f"{nome}: detalhe_unico, mas o modelo tem vidro")
            salvar(det["inteiro"], os.path.join(TEXTURAS, f"{nome}_detalhes_inteiro.png"))
            for vid in VIDROS[1:]:
                velho = os.path.join(TEXTURAS, f"{nome}_detalhes_{vid}.png")
                if os.path.exists(velho):
                    os.remove(velho)
        else:
            for vid in VIDROS:
                salvar(det[vid], os.path.join(TEXTURAS, f"{nome}_detalhes_{vid}.png"))
        for k in range(3):
            salvar(ferr[k], os.path.join(TEXTURAS, f"{nome}_ferrugem_{k + 1}.png"))
        # a ferrugem 4 dos aviões (⛑ 08/10/2026, o desgaste refeito: o destroço e o queimado, em tons de cinza e em meia resolução;
        # lab/veiculos/_aviao.py, meia_resolucao): só os tipos AVIAO têm, e os 31 de antes saem byte a byte iguais
        caminho4 = os.path.join(TEXTURAS, f"{nome}_ferrugem_4.png")
        destroco = getattr(m, "ferrugem_destroco", None)
        if destroco is not None:
            salvar(destroco, caminho4)
        elif os.path.exists(caminho4):
            os.remove(caminho4)
        # a ferrugem 5 dos aviões (⛑ 08/10/2026, a revisão do desgaste: a fuligem do queimado, com a regra dela, em tons de cinza e
        # em um quarto da resolução; lab/veiculos/_aviao.py, camada_do_queimado): também só os tipos AVIAO
        caminho5 = os.path.join(TEXTURAS, f"{nome}_ferrugem_5.png")
        queimado = getattr(m, "ferrugem_queimado", None)
        if queimado is not None:
            salvar(queimado, caminho5)
        elif os.path.exists(caminho5):
            os.remove(caminho5)
        # a previa do Blockbench: a pintura num vermelho desbotado, os detalhes e a ferrugem media
        previa = base.astype(float)
        previa[..., :3] *= np.array([0.62, 0.30, 0.26])
        for camada in (det["inteiro"], ferr[1]):
            a = camada[..., 3:4] / 255.0
            previa[..., :3] = previa[..., :3] * (1 - a) + camada[..., :3] * a
            previa[..., 3] = np.maximum(previa[..., 3], camada[..., 3])
        previa = previa.clip(0, 255).astype(np.uint8)
        buf = io.BytesIO()
        Image.fromarray(previa, "RGBA").save(buf, "PNG")
        with open(os.path.join(MODELOS, f"{nome}.bbmodel"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(bbmodel(m, buf.getvalue()), f, ensure_ascii=False, indent=1)
        previas.append(previa)
        print(f"{nome}: {len(m.cubos)} cubos, grupos {sorted(m.grupos)}")
    # a particula de quebrar o carro: metal pintado e ferrugem, 16x16
    rng = np.random.default_rng(16)
    particula = np.zeros((16, 16, 4), np.uint8)
    cinza = 150 + (rng.random((16, 16)) * 30).astype(int)
    particula[..., 0] = cinza
    particula[..., 1] = cinza
    particula[..., 2] = cinza + 4
    particula[..., 3] = 255
    mancha = ruido(7, (16, 16), escala=4) > 0.55
    particula[mancha, :3] = (np.array([118, 62, 30]) + rng.integers(-20, 20, (int(mancha.sum()), 3))).clip(0, 255)
    pasta_bloco = os.path.join(ASSETS, "textures", "block")
    os.makedirs(pasta_bloco, exist_ok=True)
    salvar(particula, os.path.join(pasta_bloco, "carro_particula.png"))
    if "--previa" in sys.argv:
        destino = os.environ.get("PREVIA", os.path.join(RAIZ, "lab", "previa_carros.png"))
        alto = max(p.shape[0] for p in previas)
        lado = np.concatenate([np.pad(p, ((0, alto - p.shape[0]), (0, 0), (0, 0))) for p in previas], axis=1)
        Image.fromarray(lado, "RGBA").resize((lado.shape[1] * 4, lado.shape[0] * 4), Image.NEAREST).save(destino)
        print("previa:", destino)


if __name__ == "__main__":
    main()
