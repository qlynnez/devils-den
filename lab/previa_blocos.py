# -*- coding: utf-8 -*-
"""A PRÉVIA dos blocos com modelo (os JSON do mod Ruinas) sem abrir o jogo: monta uma CENA de blocos, cada um pelo
blockstate de verdade (a chave das propriedades e o sorteio da lista, escolhido pelo índice), com o modelo e as texturas
que os geradores escrevem, e desenha de 3/4 (ou de frente, de lado, de cima), como o jogo monta: o giro de cada elemento
(origin, axis, angle; pela mão direita, como o FaceBakery do 1.20.1), depois o x e o y do blockstate em volta do meio do
bloco (o BlockModelRotation: -y em Y, -x em X), a UV de cada face nas quatro pontas (e o "rotation" dela).

Serve para conferir as emendas (o braço que encosta no poste, o gancho na abraçadeira) e a cara das peças; a palavra
final é a foto no jogo. Criado em 07/10/2026 para as juntas do poste (o pedido do dono antes do M4A2).

    python lab/previa_blocos.py CENA [--vista 3/4|3/4_tras|frente|lado|cima] [--escala N] [--saida ARQ.png] [--desenho N]
    python lab/previa_blocos.py --modelo NOME [--vista ...]     um modelo sozinho (models/block/NOME.json)

CENA: rua (o poste de luz inteiro, o braço e a luminária), semaforo (o poste com o braço da avenida, a segunda cabeça na
abraçadeira e a cabeça da ponta), quebrados (o toco, o caído partido e o arrancado, a ponta partida com a cabeça no
chão, o amassado meio e forte), abrigo (só a estrutura: os pilares e a viga), lotes (a luminária da praça no alto do
poste, a cruz da igreja, o poste do estacionamento e o poste partido dos lotes, com as lascas), antes (o defeito: o poste, o braço e a luminária de antes) e,
desde as juntas em toda parte (07/10/2026), aeroporto (o mastro com a coroa de uma barra e a de duas, com uma luminária
caída e a abraçadeira vazia; o toco do mastro; o mastro caído com a luminária caída na ponta; a biruta caída; a luz de
aproximação quebrada; o poste partido da cerca) e outros (o totem do metrô caído e o mastro da passagem de nível sem o
topo; o poste da rotatória é o da rua: a cena rua).
Desde 15/10/2026, a decoração: --mod decoracao lê os assets do devilsden_decoracao, e a cena decoracao (ou decoracao_escritorio,
_loja, _mercado, _farmacia, _hospital, _praca; e, da 2ª leva, _shopping, _bar, _escola, _igreja, _casa, _lixo; e, da 3ª, _guardados, _delegacia, _industria; e, da 4ª, _controle, _oficina, _lavanderia, _enfeites, _laje) mostra cada móvel nos três
estados (o inteiro, o gasto e o tombado).
--desenho N escolhe o N-ésimo modelo da lista do blockstate (o sorteio pela posição do jogo) em todos os blocos.
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas")
NS = "devilsden_ruinas:"
CEU = (214, 205, 190)
# os cubos do jogo: as texturas de cima, de baixo e do lado
CUBOS = {"minecraft:block/cube_all": ("#all", "#all", "#all"), "minecraft:block/cube_bottom_top": ("#top", "#bottom", "#side"),
         "minecraft:block/cube_column": ("#end", "#end", "#side")}


def arg(nome, padrao):
    if f"--{nome}" in sys.argv:
        i = sys.argv.index(f"--{nome}")
        if i + 1 < len(sys.argv):
            return sys.argv[i + 1]
    return padrao


# ------------------------------------------------------------------------------ os arquivos
_texturas = {}


def textura(nome):
    """A textura (RGBA, 16x16) pelo nome 'devilsden_ruinas:block/x' (a primeira imagem da animada)."""
    if nome not in _texturas:
        pasta = ASSETS
        if nome.startswith("devilsden_ruinas:") and NS != "devilsden_ruinas:":
            # a decoração empresta a arte das Ruínas (o mostrador do relógio de parede, a parte 2)
            pasta = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas")
        arquivo = os.path.join(pasta, "textures", "block", nome.split("block/")[1] + ".png")
        im = Image.open(arquivo).convert("RGBA")
        w = im.size[0]
        _texturas[nome] = np.array(im.crop((0, 0, w, w)).resize((16, 16), Image.NEAREST), float)
    return _texturas[nome]


def modelo(nome):
    """O modelo resolvido: os elementos (do primeiro da cadeia que os tem) e as texturas (do pai para o filho)."""
    caminho = os.path.join(ASSETS, "models", "block", nome.split("block/")[-1] + ".json")
    m = json.load(open(caminho, encoding="utf-8"))
    texturas = {}
    elementos = m.get("elements")
    pai = m.get("parent", "")
    if pai in CUBOS:
        # o cubo do jogo (cube_all, cube_bottom_top, cube_column): as seis faces cheias
        cima, baixo, lado = CUBOS[pai]
        elementos = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
            **{d: {"uv": [0, 0, 16, 16], "texture": lado} for d in ("north", "south", "east", "west")},
            "up": {"uv": [0, 0, 16, 16], "texture": cima}, "down": {"uv": [0, 0, 16, 16], "texture": baixo}}}]
    if pai.startswith(NS):
        p = modelo(pai)
        texturas.update(p["textures"])
        if elementos is None:
            elementos = p["elements"]
    texturas.update(m.get("textures", {}))
    return {"textures": texturas, "elements": elementos or []}


def resolver(texturas, ref):
    while ref.startswith("#"):
        ref = texturas.get(ref[1:], "")
    return ref


def variante(bloco, props, desenho):
    """O modelo e o giro do blockstate para as propriedades (a chave que casa; da lista, o 'desenho'-ésimo)."""
    bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))["variants"]
    for chave, v in bs.items():
        regra = dict(p.split("=") for p in chave.split(",")) if chave else {}
        if all(props.get(k) == val for k, val in regra.items()):
            lista = v if isinstance(v, list) else [v]
            return lista[desenho % len(lista)]
    raise KeyError(f"{bloco} {props}: nenhuma chave do blockstate casa")


# ------------------------------------------------------------------------------ a conta do jogo
def rot(eixo, graus):
    a = math.radians(graus)
    c, s = math.cos(a), math.sin(a)
    if eixo == "x":
        return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if eixo == "y":
        return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


# as quatro pontas de cada face, de cima à esquerda no sentido do relógio, vistas de fora com a textura em pé
PONTAS = {
    "north": lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    "south": lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    "west": lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    "east": lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    "up": lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    "down": lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}


def poligonos(bloco, props, pos, desenho=0):
    """Os polígonos de um bloco na cena (em pixels do mundo: x leste, y para cima, z sul)."""
    v = variante(bloco, props, desenho)
    m = modelo(v["model"])
    giro = rot("y", -v.get("y", 0)) @ rot("x", -v.get("x", 0))
    meio = np.array([8.0, 8.0, 8.0])
    base = np.array(pos, float) * 16
    saida = []
    for e in m["elements"]:
        a, b = e["from"], e["to"]
        r = e.get("rotation")
        for nome, f in e["faces"].items():
            pts = [np.array(p, float) for p in PONTAS[nome](a, b)]
            if r and r.get("angle", 0):
                o = np.array(r["origin"], float)
                R = rot(r["axis"], r["angle"])
                pts = [R @ (p - o) + o for p in pts]
            pts = [giro @ (p - meio) + meio + base for p in pts]
            u0, v0, u1, v1 = f.get("uv", [0, 0, 16, 16])
            uvs = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
            k = int(f.get("rotation", 0)) // 90
            uvs = [uvs[(i - k) % 4] for i in range(4)]
            tex = textura(resolver(m["textures"], f["texture"]))
            saida.append((pts, uvs, tex))
    return saida


def vista(nome):
    az, el = {"3/4": (35, 28), "3/4_tras": (215, 28), "frente": (90, 4), "lado": (0, 4), "cima": (90, 89)}[nome]
    a, e = math.radians(az), math.radians(el)
    olhar = np.array([math.cos(e) * math.cos(a), -math.sin(e), math.cos(e) * math.sin(a)])
    direita = np.cross(olhar, np.array([0, 1.0, 0]))
    direita /= np.linalg.norm(direita)
    cima = np.cross(direita, olhar)
    return direita, cima, olhar


def desenhar(polis, nome_vista, escala):
    direita, cima, olhar = vista(nome_vista)
    luz = np.array([-0.4, 1.0, -0.6])
    luz /= np.linalg.norm(luz)
    todos = np.array([p for poli in polis for p in poli[0]])
    sx, sy = todos @ direita, todos @ cima
    minx, maxx, miny, maxy = sx.min() - 4, sx.max() + 4, sy.min() - 4, sy.max() + 4
    W = int((maxx - minx) * escala) + 1
    H = int((maxy - miny) * escala) + 1
    img = np.zeros((H, W, 3), float)
    img[:] = CEU
    zbuf = np.full((H, W), np.inf)
    for pts, uvs, tex in polis:
        n = np.cross(pts[1] - pts[0], pts[3] - pts[0])
        if np.linalg.norm(n) < 1e-9:
            continue
        n /= np.linalg.norm(n)
        sombra = 0.55 + 0.45 * abs(float(n @ luz))
        P = np.array([[(p @ direita - minx) * escala, (maxy - p @ cima) * escala, p @ olhar] for p in pts])
        UV = np.array(uvs, float)
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = P[list(tri)]
            ua, ub, uc = UV[list(tri)]
            x0 = int(max(0, math.floor(min(a[0], b[0], c[0]))))
            x1 = int(min(W - 1, math.ceil(max(a[0], b[0], c[0]))))
            y0 = int(max(0, math.floor(min(a[1], b[1], c[1]))))
            y1 = int(min(H - 1, math.ceil(max(a[1], b[1], c[1]))))
            if x1 < x0 or y1 < y0:
                continue
            det = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(det) < 1e-9:
                continue
            yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1]
            px, py = xx + 0.5, yy + 0.5
            l1 = ((b[1] - c[1]) * (px - c[0]) + (c[0] - b[0]) * (py - c[1])) / det
            l2 = ((c[1] - a[1]) * (px - c[0]) + (a[0] - c[0]) * (py - c[1])) / det
            l3 = 1 - l1 - l2
            dentro = (l1 >= -1e-6) & (l2 >= -1e-6) & (l3 >= -1e-6)
            if not dentro.any():
                continue
            z = l1 * a[2] + l2 * b[2] + l3 * c[2]
            u = l1 * ua[0] + l2 * ub[0] + l3 * uc[0]
            v = l1 * ua[1] + l2 * ub[1] + l3 * uc[1]
            ui = np.clip(np.floor(u).astype(int), 0, 15)
            vi = np.clip(np.floor(v).astype(int), 0, 15)
            texel = tex[vi, ui]
            sub = zbuf[y0:y1 + 1, x0:x1 + 1]
            vence = dentro & (texel[..., 3] > 25) & (z < sub - 1e-6)
            if not vence.any():
                continue
            sub[vence] = z[vence]
            alvo = img[y0:y1 + 1, x0:x1 + 1]
            alvo[vence] = texel[..., :3][vence] * sombra
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))


# ------------------------------------------------------------------------------ as cenas
def chao(x0, x1, z0, z1, bloco="calcada"):
    return [(bloco, {}, (x, -1, z)) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)]


def poste(x, y, z, eixo="y"):
    return ("poste", {"axis": eixo}, (x, y, z))


def peca(forma, facing, x, y, z):
    return ("peca_do_poste", {"forma": forma, "facing": facing}, (x, y, z))


def cabeca(estado, facing, pendurado, x, y, z):
    return ("semaforo", {"estado": estado, "facing": facing, "pendurado": pendurado}, (x, y, z))


# a decoração (15/10/2026; --mod decoracao): os móveis de cada ambiente, cada um nos três estados (de trás para a frente: o inteiro, o
# gasto e o tombado), virados para o norte (a frente para quem olha de 3/4)
AMBIENTES_DA_DECORACAO = {
    "escritorio": ("mesa_de_escritorio", "mesa_de_baia", "cadeira_giratoria", "arquivo_de_aco", "bebedouro_de_galao", "copiadora",
                   "vaso_de_planta_seca", "quadro_branco", "papelada"),
    "loja": ("balcao", "balcao_com_caixa", "prateleira_de_parede", "freezer_horizontal", "geladeira_de_bebidas", "engradados", "banquinho"),
    "mercado": ("gondola", "caixa_de_mercado", "carrinho_de_compras", "cesta", "banca_de_caixotes"),
    "farmacia": ("prateleira_de_remedios", "balanca_de_farmacia", "cadeira_de_espera"),
    "hospital": ("cama_hospitalar", "cadeira_de_rodas", "suporte_de_soro", "biombo", "armario_de_remedios", "carrinho_de_emergencia",
                 "cilindro_de_oxigenio", "monitor_hospitalar"),
    "praca": ("banco_de_praca", "lixeira_de_poste", "balanco", "escorregador", "gangorra", "mesa_de_jogos", "bebedouro_seco"),
    # a 2ª leva (15/10/2026)
    "shopping": ("manequim", "arara_de_roupas", "banco_de_shopping", "escada_rolante", "mesa_de_lanchonete", "cadeira_de_plastico",
                 "balcao_de_vidro"),
    "bar": ("mesa_de_bar", "cadeiras_empilhadas", "mesa_de_sinuca", "garrafas_quebradas", "fogao_industrial", "mesa_de_restaurante",
            "cadeira_de_madeira"),
    "escola": ("carteira", "mesa_do_professor", "quadro_negro", "armario_de_aco", "estante_de_livros"),
    "igreja": ("banco_de_igreja", "altar", "ambao", "castical", "pia_batismal"),
    "casa": ("cama_de_casal", "cama_de_solteiro", "criado_mudo", "guarda_roupa", "sofa", "poltrona", "tv_de_tubo", "mesa_de_centro",
             "tapete_sujo", "fogao", "geladeira", "pia_de_cozinha", "mesa_de_jantar", "privada", "pia_de_banheiro", "box_de_banheiro"),
    "lixo": ("saco_de_lixo", "sacos_de_lixo", "entulho_solto", "lixo_espalhado", "pneu_solto", "caixa_de_papelao"),
    # a 3ª leva (16/10/2026)
    "guardados": ("gaveteiro", "armario_de_cozinha", "armario_de_armas", "armario_de_bombeiro", "bancada_de_ferramentas", "tambor"),
    "delegacia": ("grade_de_cela", "porta_de_cela", "beliche", "privada_de_aco", "mangueira_enrolada", "capacetes_no_gancho"),
    "industria": ("prateleira_porta_pallet", "mesa_de_refeitorio", "lixo_na_laje", "papelada_na_laje"),
    # a 4ª leva (16/10/2026): a sala de controle, a oficina, a lavanderia, o cabeleireiro, os enfeites, o lixo de volume na meia-laje
    # e os retocados (a gôndola, a mangueira)
    "controle": ("painel_de_controle", "quadro_eletrico", "gondola", "mangueira_enrolada"),
    "oficina": ("pilha_de_pneus", "macaco_hidraulico", "carrinho_de_ferramentas"),
    "lavanderia": ("maquina_de_lavar", "cesto_de_roupa", "cadeira_de_cabeleireiro", "bancada_com_espelho", "secador_de_cabelo"),
    "enfeites": ("quadro_na_parede", "vaso_decorativo", "cortina_rasgada"),
    "laje": ("saco_na_laje", "sacos_na_laje", "caixa_na_laje", "entulho_na_laje", "pneu_na_laje"),
    # a atualização de variação (a frente 1L, 17/10/2026): o lixo novo das ruas (os miúdos) e o pneu redondo, a pilha tombada
    "miudos": ("sacola_rasgada", "jornal_no_chao", "garrafa_pet", "garrafas_de_vidro", "latas_amassadas", "cacos_de_vidro", "pneu_solto",
               "pilha_de_pneus", "garrafas_quebradas", "lixo_espalhado"),
}
# a parte 2 (a frente 2D, 17/10/2026): os 10 novos e as variantes desenhadas (a cena decoracao_parte2 e a decoracao_variantes)
AMBIENTES_DA_DECORACAO["parte2"] = ("cadeira_de_diretor", "cadeira_fixa", "arquivo_revirado", "papeis_espalhados", "relogio_de_parede",
                                    "extintor", "espelho_de_banheiro", "botijao_de_gas", "cadeira_em_longarina", "livros_caidos")
# as variantes: o móvel e quantas ele tem (a 0 é a de antes)
VARIANTES_DA_DECORACAO = {"mesa_de_escritorio": 6, "cadeira_giratoria": 3, "balcao": 4, "mesa_de_bar": 2}
# os de dois blocos (a parte "cabeceira" e a "pes", os pés à frente)
DUPLOS_DA_DECORACAO = {"cama_hospitalar", "escada_rolante", "mesa_de_sinuca", "cama_de_casal", "cama_de_solteiro"}


def cena_das_variantes():
    """As variantes desenhadas da parte 2 (a mesa, a giratória, o balcão, a mesa de bar): cada uma inteira, numa fila por móvel."""
    cena = []
    for j, (b, n) in enumerate(VARIANTES_DA_DECORACAO.items()):
        for v in range(n):
            cena.append((b, {"estado": "inteiro", "facing": "north", "variante": str(v)}, (v * 2, 0, j * 3)))
    return cena


def cena_da_decoracao(nome):
    if nome == "decoracao_variantes":
        return cena_das_variantes()
    qual = nome.split("_", 1)[1] if "_" in nome else None
    blocos = [b for a, lista in AMBIENTES_DA_DECORACAO.items() if qual in (None, a) for b in lista]
    cena = []
    for i, b in enumerate(blocos):
        for j, estado in enumerate(("inteiro", "gasto", "tombado")):
            props = {"estado": estado, "facing": "north", "variante": "0"}
            if b in DUPLOS_DA_DECORACAO:
                cena.append((b, {**props, "parte": "cabeceira"}, (i * 2, 0, j * 3)))
                cena.append((b, {**props, "parte": "pes"}, (i * 2, 0, j * 3 - 1)))
            else:
                cena.append((b, props, (i * 2, 0, j * 3)))
    return cena


def cena_da_coleta():
    """A coleta do lixo (a atualização de variação, a frente 1L, 17/10/2026): as três lixeiras nos quatro estados (cheias, menos a de grade;
    a ferrugem de 1 a 3 alternando) e a caçamba nos quatro, viradas para o norte (a rua), na calçada; e os blocos do aterro sanitário."""
    c = chao(-1, 12, -1, 13)
    for i, b in enumerate(("lixeira_suspensa", "lixeira_de_grade", "lixeira_com_tampa")):
        for j, est in enumerate(("inteira", "torta", "caida", "so_poste")):
            props = {"cheia": "true" if i != 1 else "false", "estado": est, "facing": "north", "ferrugem": str(1 + (i + j) % 3)}
            c.append((b, props, (j * 3, 0, i * 3)))
    for j, est in enumerate(("inteira", "gasta", "tombada", "sem_tampa")):
        c.append(("cacamba_de_lixo", {"estado": est, "facing": "north"}, (j * 3, 0, 9)))
    c += [("lixo_compactado", {}, (0, 0, 12)), ("lodo_seco", {}, (3, 0, 12)), ("manta_de_pead", {"facing": "north"}, (6, 0, 12)),
          ("poste", {"axis": "y"}, (9, 0, 12)), ("poste", {"axis": "y"}, (9, 1, 12)), ("tampa_de_dreno", {"facing": "north"}, (9, 2, 12))]
    return c


def cena(nome):
    if nome.startswith("decoracao"):
        return cena_da_decoracao(nome)
    if nome == "coleta":
        return cena_da_coleta()
    if nome == "antes":
        # o defeito que o dono viu: o braço (POSTE deitado) no bloco vizinho e a luminária solta embaixo
        return chao(-3, 1, -1, 1) + [poste(0, y, 0) for y in range(6)] + [poste(-1, 5, 0, "x"), poste(-2, 5, 0, "x"),
                                                                          ("luminaria", {"presa": "teto"}, (-2, 4, 0))]
    if nome == "rua":
        return chao(-3, 1, -1, 1) + [poste(0, y, 0) for y in range(5)] + [
            peca("cotovelo", "west", 0, 5, 0), poste(-1, 5, 0, "x"), peca("ponta", "west", -2, 5, 0),
            ("luminaria", {"presa": "braco"}, (-2, 4, 0))]
    if nome == "semaforo":
        return chao(-5, 1, -1, 1) + [poste(0, y, 0) for y in (0, 1, 3, 4)] + [
            cabeca("inteiro", "east", "false", 0, 2, 0), peca("cotovelo", "west", 0, 5, 0), poste(-1, 5, 0, "x"),
            peca("abracadeira", "west", -2, 5, 0), cabeca("inteiro", "south", "true", -2, 4, 0), poste(-3, 5, 0, "x"),
            peca("ponta", "west", -4, 5, 0), cabeca("inteiro", "south", "true", -4, 4, 0)]
    if nome == "quebrados":
        return chao(-2, 12, -4, 2) + [
            # o toco (os dois desenhos), o caído partido encostado no toco e o arrancado
            peca("toco", "north", 0, 0, 0),
            peca("toco", "north", 0, 0, -3),
            peca("caido_partido", "north", 0, 0, -4), ("poste_caido", {"axis": "z"}, (0, 0, -5)),
            peca("caido_arrancado", "east", 3, 0, 0), ("poste_caido", {"axis": "x"}, (4, 0, 0)),
            # a ponta partida do braço, com a cabeça caída embaixo
            poste(7, 0, 0), poste(7, 1, 0), poste(7, 2, 0), peca("cotovelo", "west", 7, 3, 0), peca("partida", "west", 6, 3, 0),
            cabeca("caido", "north", "false", 5, 0, 0),
            # o amassado: o toco e o poste torto, meio e forte
            poste(10, 0, 0), ("poste_torto", {"facing": "north", "inclinacao": "meia"}, (10, 1, 0)),
            poste(12, 0, 0), ("poste_torto", {"facing": "south", "inclinacao": "forte"}, (12, 1, 0)),
        ]
    if nome == "abrigo":
        return chao(-1, 4, -1, 1) + [poste(0, y, 0) for y in range(3)] + [poste(3, y, 0) for y in range(3)] + [
            peca("cotovelo", "east", 0, 3, 0), poste(1, 3, 0, "x"), poste(2, 3, 0, "x"), peca("cotovelo", "west", 3, 3, 0)]
    if nome == "lotes":
        # o poste partido dos lotes (a revisão de 07/10/2026): 2 de cano e o alto com as lascas (o TOCO_DO_POSTE do desenho)
        partido = [poste(10, 0, 0), poste(10, 1, 0), peca("toco", "east", 10, 2, 0)]
        return chao(-1, 11, -1, 1) + partido + [poste(0, y, 0) for y in range(5)] + [("luminaria", {"presa": "poste"}, (0, 5, 0))] + [
            poste(3, y, 0) for y in (0, 1, 3)] + [peca("cruz", "east", 3, 2, 0), poste(2, 2, 0, "x"), poste(4, 2, 0, "x")] + [
            poste(7, y, 0) for y in range(4)] + [peca("cotovelo", "north", 7, 4, 0), peca("ponta", "north", 7, 4, -1),
                                                 ("luminaria", {"presa": "braco"}, (7, 3, -1))]
    if nome == "aeroporto":
        luz = lambda x, y, z: ("luminaria", {"presa": "braco"}, (x, y, z))
        # o mastro (mais baixo que no aeroporto) com a coroa de uma barra, de través (a cruz e as duas pontas)
        um = [poste(0, y, 0) for y in range(5)] + [peca("cruz", "east", 0, 5, 0), peca("ponta", "east", 1, 5, 0), peca("ponta", "west", -1, 5, 0),
                                                   luz(1, 4, 0), luz(-1, 4, 0)]
        # a de duas barras: a de baixo no outro eixo; a luminária do sul caiu (a abraçadeira vazia)
        dois = [poste(5, y, 0) for y in range(4)] + [peca("cruz", "north", 5, 4, 0), peca("cruz", "east", 5, 5, 0), peca("ponta", "east", 6, 5, 0),
                                                     peca("ponta", "west", 4, 5, 0), luz(6, 4, 0), luz(4, 4, 0), peca("ponta", "north", 5, 4, -1),
                                                     peca("ponta", "south", 5, 4, 1), luz(5, 3, -1)]
        toco = [poste(9, 0, 0), peca("toco", "north", 9, 1, 0)]
        caido = [peca("toco", "south", 12, 0, -2), peca("caido_partido", "south", 12, 0, -1), ("poste_caido", {"axis": "z"}, (12, 0, 0)),
                 ("poste_caido", {"axis": "z"}, (12, 0, 1)), ("luminaria", {"presa": "chao"}, (12, 0, 2))]
        biruta = [peca("toco", "south", 15, 0, -2), peca("caido_partido", "south", 15, 0, -1), ("poste_caido", {"axis": "z"}, (15, 0, 0)),
                  ("poste_caido", {"axis": "z"}, (15, 0, 1))]
        aproximacao = [poste(18, 0, 0), peca("toco", "west", 18, 1, 0)]
        cerca = [peca("toco", "east", 21, 0, 0), poste(23, 0, 0), poste(23, 1, 0), poste(23, 2, 0)]
        return chao(-2, 24, -3, 3) + um + dois + toco + caido + biruta + aproximacao + cerca
    if nome == "bloqueio":
        # o bloqueio policial e o presídio (M4A3, 16/10/2026): os cones em pé e caídos, os cavaletes em pé e caído, a barreira de
        # concreto em linha e o holofote apagado da guarita (a concertina é multipart: --modelo concertina_side)
        cone = lambda x, z, f="north", caido="false": ("cone", {"facing": f, "caido": caido}, (x, 0, z))
        cav = lambda x, z, f="north", caido="false": ("cavalete", {"facing": f, "caido": caido}, (x, 0, z))
        return chao(-1, 9, -2, 3, "asfalto") + [
            cone(0, 0), cone(1, 0, "east", "true"), cone(2, 0), cone(3, 0, "south", "true"),
            cav(0, 2), cav(1, 2), cav(2, 2, "west", "true"),
            ("barreira_de_concreto", {"facing": "north"}, (5, 0, 0)), ("barreira_de_concreto", {"facing": "north"}, (6, 0, 0)),
            ("barreira_de_concreto", {"facing": "east"}, (8, 0, 0)), ("holofote", {"facing": "south"}, (7, 0, 2))]
    if nome == "comercio":
        # o comércio das cidades (16/10/2026): os dois caixas eletrônicos (o aberto e o arrancado), a porta do cofre (2 x 2) com as
        # gavetas atrás, o elevador de carro (as duas colunas, os braços para dentro), as bancas da feira (as seis formas) e uma barraca
        # (os canos, as bancas, a lona em cima, a aba caída na frente, a lona no chão); a porta amassada é multipart (--modelo
        # porta_de_aco_amassada_side)
        atm = lambda x, forma: [("caixa_eletronico", {"facing": "north", "half": "lower", "forma": forma}, (x, 0, 0)),
                                ("caixa_eletronico", {"facing": "north", "half": "upper", "forma": forma}, (x, 1, 0))]
        cofre = [("porta_do_cofre", {"facing": "north", "parte": str(p)}, (3 + (p & 1), p >> 1, 0)) for p in range(4)]
        gavetas = [("gavetas_do_cofre", {"facing": "north"}, (x, y, 2)) for x in (3, 4) for y in (0, 1, 2)]
        elevador = [("coluna_do_elevador", {"facing": "east", "parte": p}, (7, y, 0)) for y, p in enumerate(("baixo", "meio", "cima"))] + [
            ("coluna_do_elevador", {"facing": "west", "parte": p}, (10, y, 0)) for y, p in enumerate(("baixo", "meio", "cima"))]
        bancas = [("banca_da_feira", {"facing": "north", "forma": f}, (13 + i, 0, 0)) for i, f in
                  enumerate(("podre", "seca", "vazia", "balanca", "tombada", "chao"))]
        lona = lambda x, y, z, cor, forma="inteira", f="north": ("lona_da_feira", {"facing": f, "cor": cor, "forma": forma}, (x, y, z))
        barraca = [poste(x, y, z) for x in (13, 16) for z in (3, 4) for y in (0, 1)] + [
            ("banca_da_feira", {"facing": "north", "forma": "podre"}, (14, 0, 3)), ("banca_da_feira", {"facing": "north", "forma": "balanca"},
                                                                                 (15, 0, 3))] + [
            lona(x, 2, z, "laranja", "rasgada" if (x + z) % 3 == 0 else "inteira") for x in range(13, 17) for z in (2, 3, 4)] + [
            lona(14, 1, 2, "laranja", "caida"), lona(15, 1, 2, "laranja", "caida")] + [
            lona(x, 0, z, "azul", "rasgada") for x in (18, 19) for z in (3, 4)]
        return chao(-1, 20, -2, 5) + atm(0, "aberto") + atm(1, "arrancado") + cofre + gavetas + elevador + bancas + barraca
    if nome == "outros":
        # o totem do metrô caído (o pé arrancado, o cano no chão e o painel) e o mastro da passagem de nível sem o topo
        return chao(-1, 6, -1, 4) + [peca("caido_arrancado", "south", 0, 0, 1), ("poste_caido", {"axis": "z"}, (0, 0, 2)),
                                     ("painel_azul", {}, (0, 0, 3)), poste(4, 0, 0), poste(4, 1, 0), peca("toco", "south", 4, 2, 0)]
    raise SystemExit(f"cena desconhecida: {nome}")


def main():
    global ASSETS, NS
    if arg("mod", "ruinas") == "decoracao":
        ASSETS = os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources", "assets", "devilsden_decoracao")
        NS = "devilsden_decoracao:"
    escala = float(arg("escala", "6"))
    nome_vista = arg("vista", "3/4")
    desenho = int(arg("desenho", "0"))
    if "--modelo" in sys.argv:
        nome = arg("modelo", "")
        m = modelo(NS + "block/" + nome)
        polis = []
        for e in m["elements"]:
            a, b = e["from"], e["to"]
            r = e.get("rotation")
            for fn, f in e["faces"].items():
                pts = [np.array(p, float) for p in PONTAS[fn](a, b)]
                if r and r.get("angle", 0):
                    o = np.array(r["origin"], float)
                    pts = [rot(r["axis"], r["angle"]) @ (p - o) + o for p in pts]
                u0, v0, u1, v1 = f.get("uv", [0, 0, 16, 16])
                polis.append((pts, [(u0, v0), (u1, v0), (u1, v1), (u0, v1)], textura(resolver(m["textures"], f["texture"]))))
        titulo = nome
    else:
        titulo = sys.argv[1]
        polis = []
        for bloco, props, pos in cena(titulo):
            polis += poligonos(bloco, props, pos, desenho)
    img = desenhar(polis, nome_vista, escala)
    saida = arg("saida", os.path.join(os.environ.get("TEMP", "."), f"previa_{titulo.replace('/', '_')}.png"))
    os.makedirs(os.path.dirname(saida), exist_ok=True)
    img.save(saida)
    print(saida, img.size)


if __name__ == "__main__":
    main()
