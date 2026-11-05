# -*- coding: utf-8 -*-
"""OS BLOCOS DA FRENTE 3O DA DECORACAO PARTE 3 (a industria e a energia por fora, a mina e a cerca da rodovia, 31/10/2026; a lista em
docs/design/estudos/decoracao3/lista.md, 3.6, 3.7 e 3.17; proposta do agente), chamados pelo lab/gera_energia.py (gerar(g), com g o
proprio gera_energia): as texturas 16 x 16 por codigo, os modelos (a UV de cada face sempre escrita, a mesma conta do jogo: a previa do
lab e o jogo veem igual), os blockstates (a PecaComVariante: facing x forma x variante; a placa, mais o suporte), os modelos de item, o
loot, os nomes e as tags de:
- a INDUSTRIA: a bobina de aco (deitada no berco, de pe, rolada, pendurada; a ferrugem 1 a 3), o moitao da ponte rolante, a bomba
  centrifuga (o motor, o acoplamento e a voluta no skid; sem o motor, o par, a de drenagem a diesel, a mangueira chata), o contentor IBC
  (o tanque na gaiola; so' a gaiola, tombado), a bombona (de pe, deitada, amassada; azul, branca, preta), o carretel de cabo (de pe,
  deitado, quebrado; o grande e o pequeno), a cadeira de plastico, a placa de seguranca (os 8 pictogramas, sem letra; inteira,
  desbotada, furada, torta; na parede, no alambrado, caida), a tampa da canaleta e o toco de cabo do saque do cobre;
- a ENERGIA: a chave seccionadora (aberta, fechada, desencontrada, sem a lamina, o isolador quebrado, a lamina no chao, o comando) e o
  transformador de poste (inteiro, estourado: o queimado estatico, caido, saqueado, pendurado, as aletas no chao);
- a MINA: a peneira vibratoria (a caixa inclinada de 2 blocos, os decks, as 4 molas; as telas) e o pneu gigante (a arte comum do pneu do
  plano da variacao 9.7, em escala: a banda com os gomos em V, o flanco cinza de po', o aro; de pe, deitado, o meio pneu de marco);
- a CERCA: o mourao de eucalipto (a textura do poste de madeira da 1E: o mesmo objeto), a porteira de fazenda e o latao de leite.
Sem palavra, sem marca, sem numero; nada aceso; vazios.
"""
import os

import numpy as np

G = None
TABUAS = "devilsden_terra:block/tabuas_mortas"
TRONCO = "devilsden_terra:block/tronco_morto"
TRONCO_TOPO = "devilsden_terra:block/tronco_morto_topo"
NOMES_DAS_FACES = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}


def T(nome):
    return nome if ":" in nome else G.NS + "block/" + nome


# =========================================================================================================== a geometria
def uv_auto(f, a, b):
    """A UV que o jogo calcula para a face sem 'uv' (o BlockElement.uvsByDefault do 1.20.1), trazida para dentro de 0 a 16."""
    x0, y0, z0 = a
    x1, y1, z1 = b
    uv = {"d": [x0, 16 - z1, x1, 16 - z0], "u": [x0, z0, x1, z1], "n": [16 - x1, 16 - y1, 16 - x0, 16 - y0],
          "s": [x0, 16 - y1, x1, 16 - y0], "w": [z0, 16 - y1, z1, 16 - y0], "e": [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[f]
    for i in (0, 1):
        lo, hi = min(uv[i], uv[i + 2]), max(uv[i], uv[i + 2])
        tam = min(16.0, hi - lo)
        novo = lo % 16 if 0 <= lo % 16 + tam <= 16 else 16 - tam
        if lo >= 0 and hi <= 16:
            novo = lo
        a, b = novo, novo + tam
        uv[i], uv[i + 2] = (a, b) if uv[i] <= uv[i + 2] else (b, a)
    return [round(v, 4) for v in uv]


def el(de, ate, tex, faces="nsewud", rot=None, uvs=None):
    """Um elemento; 'tex' e' a variavel de textura (ou um dict face -> variavel); a UV de cada face, a do jogo, se nao vier."""
    de = [round(float(v), 4) for v in de]
    ate = [round(float(v), 4) for v in ate]
    e = {"from": de, "to": ate, "faces": {}}
    for f in faces:
        t = tex[f] if isinstance(tex, dict) else tex
        uv = uvs[f] if uvs and f in uvs else uv_auto(f, de, ate)
        e["faces"][NOMES_DAS_FACES[f]] = {"texture": "#" + t, "uv": uv}
    if rot:
        e["rotation"] = rot
    return e


def giro(eixo, angulo, origem, escala=False):
    r = {"origin": [round(float(v), 4) for v in origem], "axis": eixo, "angle": angulo}
    if escala:
        r["rescale"] = True
    return r


# o perfil do cilindro: tres caixas (a larga e baixa, a quadrada, a estreita e alta) com os cantos quase no circulo (o poligono de 12
# lados: as pontas a 22,5, 45 e 67,5 graus), as faces de lado so'
PERFIL = ((0.97, 0.40), (0.74, 0.74), (0.40, 0.97))


def cil(eixo, c1, c2, r, a0, a1, tex, rot=None):
    """O corpo de um cilindro de raio r ao longo do eixo ('x', 'y' ou 'z'), de a0 a a1, com o meio (c1, c2) nos outros dois eixos (x: y e
    z; y: x e z; z: x e y); so' as faces de lado (as pontas sao as tampas)."""
    els = []
    for p, q in PERFIL:
        h1, h2 = r * p, r * q
        if eixo == "x":
            els.append(el((a0, c1 - h1, c2 - h2), (a1, c1 + h1, c2 + h2), tex, "nsud", rot))
        elif eixo == "y":
            els.append(el((c1 - h1, a0, c2 - h2), (c1 + h1, a1, c2 + h2), tex, "nsew", rot))
        else:
            els.append(el((c1 - h1, c2 - h2, a0), (c1 + h1, c2 + h2, a1), tex, "ewud", rot))
    return els


def tampa(eixo, c1, c2, r, pos, tex, positiva, rot=None):
    """A tampa redonda (a textura do disco, transparente fora dele) na ponta 'pos' do cilindro, olhando para fora."""
    t = 0.01 if positiva else -0.01
    f = {"x": "e" if positiva else "w", "y": "u" if positiva else "d", "z": "s" if positiva else "n"}[eixo]
    a = {"x": (pos, c1 - r, c2 - r), "y": (c1 - r, pos, c2 - r), "z": (c1 - r, c2 - r, pos)}[eixo]
    b = {"x": (pos + t, c1 + r, c2 + r), "y": (c1 + r, pos + t, c2 + r), "z": (c1 + r, c2 + r, pos + t)}[eixo]
    a, b = [min(a[i], b[i]) for i in range(3)], [max(a[i], b[i]) for i in range(3)]
    return el(a, b, tex, f, rot, {f: [0, 0, 16, 16]})


def cilindro(eixo, c1, c2, r, a0, a1, tex_lado, tex_ponta, pontas="ab", rot=None):
    els = cil(eixo, c1, c2, r, a0, a1, tex_lado, rot)
    if "a" in pontas:
        els.append(tampa(eixo, c1, c2, r, a0, tex_ponta, False, rot))
    if "b" in pontas:
        els.append(tampa(eixo, c1, c2, r, a1, tex_ponta, True, rot))
    return els


def mover(els, dx=0, dy=0, dz=0):
    """Os elementos deslocados (a UV fica a de antes: o desenho anda junto)."""
    out = []
    for e in els:
        n = {"from": [e["from"][0] + dx, e["from"][1] + dy, e["from"][2] + dz], "to": [e["to"][0] + dx, e["to"][1] + dy, e["to"][2] + dz],
             "faces": e["faces"]}
        if "rotation" in e:
            o = e["rotation"]["origin"]
            n["rotation"] = dict(e["rotation"], origin=[o[0] + dx, o[1] + dy, o[2] + dz])
        out.append(n)
    return out


def girar_todos(els, eixo, angulo, origem):
    """Todos os elementos com o mesmo giro (so' os que ainda nao giram)."""
    out = []
    for e in els:
        n = dict(e)
        if "rotation" not in e:
            n["rotation"] = giro(eixo, angulo, origem)
        out.append(n)
    return out


def escalar(els, s, centro=(8, 0, 8)):
    """Os elementos em escala em volta do centro (o carretel pequeno): a UV recalculada pela posicao nova."""
    out = []
    for e in els:
        a = [centro[i] + (e["from"][i] - centro[i]) * s for i in range(3)]
        b = [centro[i] + (e["to"][i] - centro[i]) * s for i in range(3)]
        faces = {}
        for nome, f in e["faces"].items():
            curta = [k for k, v in NOMES_DAS_FACES.items() if v == nome][0]
            fixa = f["uv"] == [0, 0, 16, 16]
            faces[nome] = {"texture": f["texture"], "uv": f["uv"] if fixa else uv_auto(curta, a, b)}
        n = {"from": [round(v, 4) for v in a], "to": [round(v, 4) for v in b], "faces": faces}
        if "rotation" in e:
            o = e["rotation"]["origin"]
            n["rotation"] = dict(e["rotation"], origin=[round(centro[i] + (o[i] - centro[i]) * s, 4) for i in range(3)])
        out.append(n)
    return out


def deitar(els):
    """Os elementos de pe deitados de costas (o contentor tombado, a cadeira, a porteira caida, o pneu deitado): (x, y, z) -> (x, 16 - z,
    y), o giro de -90 graus em x (o de tras, o z grande, vai para o chao; o alto vai para o sul); as faces trocam de nome e a UV e' a da
    posicao nova. A peca que nao encosta no z 16 fica no ar: quem chama a empurra antes (mover dz)."""
    troca = {"up": "south", "down": "north", "north": "up", "south": "down", "east": "east", "west": "west"}
    out = []
    for e in els:
        a, b = e["from"], e["to"]
        na = [a[0], 16 - b[2], a[1]]
        nb = [b[0], 16 - a[2], b[1]]
        na, nb = [min(na[i], nb[i]) for i in range(3)], [max(na[i], nb[i]) for i in range(3)]
        faces = {}
        for nome, f in e["faces"].items():
            novo = troca[nome]
            curta = [k for k, v in NOMES_DAS_FACES.items() if v == novo][0]
            fixa = f["uv"] == [0, 0, 16, 16]
            faces[novo] = {"texture": f["texture"], "uv": f["uv"] if fixa else uv_auto(curta, na, nb)}
        n = {"from": [round(v, 4) for v in na], "to": [round(v, 4) for v in nb], "faces": faces}
        if "rotation" in e:
            r = e["rotation"]
            o = r["origin"]
            ax = {"x": "x", "y": "z", "z": "y"}[r["axis"]]
            ang = -r["angle"] if r["axis"] == "z" else r["angle"]
            n["rotation"] = dict(r, axis=ax, angle=ang, origin=[o[0], 16 - o[2], o[1]])
        out.append(n)
    return out


def modelo(nome, texturas, elementos):
    t = {k: T(v) for k, v in texturas.items()}
    t.setdefault("particle", list(t.values())[0])
    G.escrever(os.path.join(G.ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": t, "elements": elementos})


def estados(bloco, nome_do_modelo, suportes=None):
    """O blockstate da PecaComVariante (4 facings x 8 formas x 4 variantes; a placa, x 3 suportes): o modelo de cada (forma, variante[, suporte])
    pela funcao (a forma e a variante que o bloco nao tem caem nas que ele tem)."""
    variantes = {}
    for forma in range(8):
        for var in range(4):
            for sup in (suportes or [None]):
                m = nome_do_modelo(forma, var) if sup is None else nome_do_modelo(forma, var, sup)
                for f, y in G.FACINGS.items():
                    v = {"model": G.NS + "block/" + m}
                    if y:
                        v["y"] = y
                    chave = f"facing={f},forma={forma},variante={var}" + ("" if sup is None else f",suporte={sup}")
                    variantes[chave] = v
    G.escrever(os.path.join(G.ASSETS, "blockstates"), bloco, {"variants": variantes})


# =========================================================================================================== as texturas
def base(nome, cor, ruido=10, alfa=255):
    r = G.rng(nome)
    t = np.zeros((16, 16, 4), float)
    t[..., :3] = np.array(cor, float)[None, None, :] + (r.random((16, 16, 1)) - 0.5) * ruido
    t[..., 3] = alfa
    return t, r


def manchas(t, r, cor, quantas, raio=1.6, forca=0.8):
    for _ in range(quantas):
        cx, cy = r.random() * 16, r.random() * 16
        for y in range(16):
            for x in range(16):
                d = np.hypot(x - cx, y - cy)
                if d < raio and t[y, x, 3] > 0:
                    k = forca * (1 - d / raio) * (0.6 + 0.4 * r.random())
                    t[y, x, :3] = t[y, x, :3] * (1 - k) + np.array(cor, float) * k


def disco(t, raio=7.95, furo=0.0):
    """O que fica fora do disco (e dentro do furo) fica transparente."""
    for y in range(16):
        for x in range(16):
            d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d > raio or d < furo:
                t[y, x, 3] = 0


def misturar(c1, c2, k):
    return tuple(c1[i] * (1 - k) + c2[i] * k for i in range(3))


def salvar(t, nome):
    G.salvar(t, nome)


def texturas():
    # ---- a bobina: o aco da chapa enrolada e a ponta das espiras, nas tres ferrugens
    for f in range(3):
        t, r = base(f"bobina_lado_{f}", (122, 120, 116), 8)
        for y in range(16):
            if y % 3 == 0:
                t[y, :, :3] *= 0.92
        manchas(t, r, (150, 82, 40), (4, 14, 30)[f], 2.2, (0.55, 0.75, 0.9)[f])
        manchas(t, r, (104, 58, 34), (1, 5, 12)[f], 1.8, 0.8)
        salvar(t, f"bobina_lado_{f}")
        t, r = base(f"bobina_ponta_{f}", (120, 116, 110), 6)
        for y in range(16):
            for x in range(16):
                d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
                if d < 2.6:
                    t[y, x, :3] = (34, 32, 30)
                    continue
                anel = 0.86 if int(d * 1.6) % 2 else 1.0
                ferrugem = min(1, max(0, (d - (6.2 - 1.8 * f)) / 2.2)) * (0.55 + 0.2 * f)
                cor = misturar((t[y, x, 0] * anel, t[y, x, 1] * anel, t[y, x, 2] * anel), (148, 78, 38), ferrugem)
                t[y, x, :3] = cor
                if d < 3.3:
                    t[y, x, :3] = (128, 128, 126)
        disco(t)
        salvar(t, f"bobina_ponta_{f}")
    t, r = base("d3o_cinta", (92, 100, 108), 6)
    t[7:9, :, :3] *= 1.18
    manchas(t, r, (130, 74, 40), 3, 1.4, 0.6)
    salvar(t, "d3o_cinta")
    # ---- o moitao: o amarelo com as listras pretas na diagonal, gasto
    t, r = base("moitao", (194, 158, 42), 8)
    for y in range(16):
        for x in range(16):
            if (x + y) % 8 < 4:
                t[y, x, :3] = (34, 32, 30)
    manchas(t, r, (120, 84, 50), 6, 1.5, 0.7)
    salvar(t, "moitao")
    t, r = base("d3o_aco", (66, 66, 68), 8)
    manchas(t, r, (110, 66, 40), 4, 1.5, 0.6)
    salvar(t, "d3o_aco")
    # ---- a bomba: a tinta de cada cor, as aletas do motor, a tampa do ventilador, a voluta
    cores = [(54, 86, 124), (64, 98, 72), (112, 114, 116), (190, 150, 44)]
    for c, cor in enumerate(cores):
        t, r = base(f"bomba_{c}", cor, 8)
        manchas(t, r, (122, 76, 46), 5, 1.4, 0.65)
        t[13:, :, :3] *= 0.85
        salvar(t, f"bomba_{c}")
        t, r = base(f"bomba_aletas_{c}", cor, 6)
        for y in range(16):
            if y % 2 == 0:
                t[y, :, :3] *= 0.62
        manchas(t, r, (122, 76, 46), 4, 1.3, 0.6)
        salvar(t, f"bomba_aletas_{c}")
        t, r = base(f"bomba_motor_ponta_{c}", cor, 6)
        for y in range(16):
            for x in range(16):
                d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
                if 2 < d < 6.5 and int(d) % 2 == 0:
                    t[y, x, :3] = (30, 30, 32)
        disco(t)
        salvar(t, f"bomba_motor_ponta_{c}")
        t, r = base(f"bomba_voluta_{c}", misturar(cor, (90, 70, 60), 0.35), 8)
        for y in range(16):
            for x in range(16):
                dx, dy = x + 0.5 - 8, y + 0.5 - 8
                d = np.hypot(dx, dy)
                a = (np.arctan2(dy, dx) + np.pi) / (2 * np.pi)
                if abs(d - (2.5 + a * 4.5)) < 0.6:
                    t[y, x, :3] *= 0.6
                if d < 2:
                    t[y, x, :3] = (70, 66, 62)
        disco(t)
        salvar(t, f"bomba_voluta_{c}")
    t, r = base("d3o_skid", (68, 72, 76), 8)
    manchas(t, r, (112, 70, 44), 5, 1.6, 0.6)
    salvar(t, "d3o_skid")
    t, r = base("bomba_furos", (68, 72, 76), 8)
    for (x, y) in ((3, 4), (12, 4), (3, 11), (12, 11)):
        t[y:y + 2, x:x + 2, :3] = (20, 20, 22)
    manchas(t, r, (112, 70, 44), 3, 1.4, 0.6)
    salvar(t, "bomba_furos")
    t, r = base("d3o_laranja", (192, 108, 52), 10)
    manchas(t, r, (150, 140, 128), 4, 1.5, 0.5)
    salvar(t, "d3o_laranja")
    t, r = base("d3o_borracha", (46, 48, 52), 6)
    t[7:9, :, :3] *= 1.15
    salvar(t, "d3o_borracha")
    t, r = base("d3o_ferro", (82, 64, 54), 10)
    manchas(t, r, (122, 70, 40), 4, 1.5, 0.6)
    salvar(t, "d3o_ferro")
    # ---- o contentor IBC: o plastico branco amarelado com a faixa seca; rachado; a gaiola galvanizada (so' as barras)
    for nome, rachado in (("contentor_tanque", False), ("contentor_rachado", True)):
        t, r = base(nome, (214, 206, 182), 6)
        t[8:11, :, :3] = np.array((184, 172, 144), float)[None, :] + (r.random((3, 16, 1)) - 0.5) * 8
        t[12:, :, :3] *= 0.9
        manchas(t, r, (150, 140, 116), 3, 2.0, 0.4)
        if rachado:
            x = 4
            for y in range(1, 15):
                x = max(1, min(14, x + int(r.integers(-1, 2))))
                t[y, x, :3] = (96, 90, 78)
        salvar(t, nome)
    t = np.zeros((16, 16, 4), float)
    r = G.rng("d3o_gaiola")
    for i in range(16):
        for j in (0, 5, 10, 15):
            for (x, y) in ((j, i), (i, j)):
                t[y, x] = (148 + r.random() * 12, 152 + r.random() * 12, 154 + r.random() * 12, 255)
    manchas(t, r, (130, 84, 50), 4, 1.3, 0.6)
    salvar(t, "d3o_gaiola")
    # ---- a bombona: as tres cores, os aneis de pega, a tampa com as duas tampinhas
    for c, cor in enumerate([(40, 82, 152), (210, 206, 192), (42, 42, 44)]):
        t, r = base(f"bombona_{c}", cor, 6)
        for y in (3, 11):
            t[y, :, :3] *= 0.7
            t[y + 1, :, :3] = np.clip(t[y + 1, :, :3] * 1.12, 0, 255)
        t[14:, :, :3] *= 0.85
        manchas(t, r, misturar(cor, (90, 80, 60), 0.6), 3, 2.0, 0.35)
        salvar(t, f"bombona_{c}")
        t, r = base(f"bombona_topo_{c}", cor, 5)
        for y in range(16):
            for x in range(16):
                d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
                if 6.6 < d < 7.4:
                    t[y, x, :3] *= 0.75
                for (bx, by, br) in ((5, 7, 1.6), (11, 7, 1.0)):
                    if np.hypot(x + 0.5 - bx, y + 0.5 - by) < br:
                        t[y, x, :3] = np.clip(np.array(cor) * 0.8 + 20, 0, 255)
        disco(t)
        salvar(t, f"bombona_topo_{c}")
    # ---- o carretel: o disco de tabuas cinza com os parafusos e o furo; a borda; o cabo preto; o cobre
    t, r = base("carretel_disco", (128, 120, 108), 10)
    for y in range(16):
        for x in range(16):
            if x % 4 == 3:
                t[y, x, :3] *= 0.6
            d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if 5.6 < d < 6.4 and (x + y) % 3 == 0:
                t[y, x, :3] = (112, 70, 42)
            if d < 2.1:
                t[y, x, :3] = (40, 38, 36)
    manchas(t, r, (96, 92, 84), 4, 2.0, 0.5)
    disco(t)
    salvar(t, "carretel_disco")
    t, r = base("d3o_tabua_borda", (118, 110, 98), 10)
    for x in range(16):
        if x % 4 == 3:
            t[:, x, :3] *= 0.65
    salvar(t, "d3o_tabua_borda")
    t, r = base("carretel_cabo", (40, 40, 42), 6)
    for y in range(16):
        for x in range(16):
            if (y + (x // 4) % 2) % 2 == 0:
                t[y, x, :3] *= 1.35
    manchas(t, r, (90, 84, 72), 3, 1.6, 0.35)
    salvar(t, "carretel_cabo")
    t, r = base("d3o_cobre", (194, 112, 52), 10)
    t[6:10, 6:10, :3] = np.clip(t[6:10, 6:10, :3] * 1.15, 0, 255)
    salvar(t, "d3o_cobre")
    # ---- a cadeira de plastico: a branca encardida e a verde
    for c, cor in enumerate([(206, 202, 190), (72, 122, 82)]):
        t, r = base(f"cadeira_{c}", cor, 6)
        manchas(t, r, misturar(cor, (110, 100, 80), 0.6), 4, 2.0, 0.35)
        salvar(t, f"cadeira_{c}")
    # ---- a placa de seguranca: os 8 pictogramas (12 x 12 no meio) em tres estados; o verso
    for p in range(8):
        for e in range(3):
            salvar(placa(p, e), f"placa_{p}_{e}")
    t, r = base("d3o_chapa_verso", (148, 150, 148), 8)
    manchas(t, r, (126, 80, 48), 3, 1.4, 0.6)
    salvar(t, "d3o_chapa_verso")
    # ---- o saque do cobre: o cabo preto e o corte com o cobre
    t, r = base("d3o_cabo_preto", (30, 30, 32), 6)
    t[6:8, :, :3] *= 1.6
    salvar(t, "d3o_cabo_preto")
    t, r = base("d3o_cobre_corte", (30, 30, 32), 4)
    for y in range(16):
        for x in range(16):
            if np.hypot(x + 0.5 - 8, y + 0.5 - 8) < 4.5:
                t[y, x, :3] = (200, 114, 50)
    salvar(t, "d3o_cobre_corte")
    # ---- a seccionadora: a lamina de cobre (o azinhavre e o marrom), o comando
    for v, (cor, mancha) in enumerate((((96, 150, 128), (150, 96, 56)), ((132, 82, 52), (96, 140, 120)))):
        t, r = base(f"seccionadora_lamina_{v}", cor, 10)
        manchas(t, r, mancha, 5, 1.5, 0.55)
        salvar(t, f"seccionadora_lamina_{v}")
    t, r = base("seccionadora_comando", (118, 122, 124), 8)
    t[2:14, 7, :3] *= 0.6
    manchas(t, r, (122, 76, 46), 3, 1.4, 0.6)
    salvar(t, "seccionadora_comando")
    # ---- o transformador de poste: o tanque com as nervuras, a tampa, o estourado (a fuligem escorrida), o de dentro vazio
    for v, cor in enumerate([(110, 124, 110), (118, 120, 122)]):
        t, r = base(f"transformador_{v}", cor, 6)
        for x in range(16):
            if x % 3 == 0:
                t[:, x, :3] *= 0.8
        for _ in range(4):
            x = int(r.integers(0, 16))
            for y in range(int(r.integers(4, 12))):
                t[y, x, :3] = misturar(t[y, x, :3], (124, 78, 46), 0.55)
        salvar(t, f"transformador_{v}")
        t, r = base(f"transformador_topo_{v}", cor, 6)
        for y in range(16):
            for x in range(16):
                d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
                if 6.4 < d < 7.4:
                    t[y, x, :3] *= 0.72
        disco(t)
        salvar(t, f"transformador_topo_{v}")
    # o ESTOURADO (a resposta do dono de 01/11/2026, "reforcar a fuligem: e' barato e resolve"; o conserto de 05/11/2026): a fuligem
    # escorrida PRETA e GROSSA, que se le' a 10 blocos do inteiro: a faixa de cima toda queimada (as linhas 0 a 6: o alto do tanque, que
    # vai das linhas 3 a 14 na UV do lado), os escorridos largos (2 a 4 colunas) ate' perto do pe', a tinta queimada (marrom) na ponta de
    # cada escorrido e so' umas tiras da tinta de antes, escurecida pelo calor; nada aceso
    preto = np.array((17, 15, 14), float)
    queimada = np.array((78, 54, 36), float)
    t, r = base("transformador_estourado", (88, 96, 86), 6)
    x = 0
    while x < 16:
        largo = int(r.integers(2, 5))
        comprido = int(r.integers(10, 16))
        curto = int(r.integers(7, 10))
        for k, coluna in enumerate(range(x, min(16, x + largo))):
            # o escorrido arredondado: as colunas da beira param uma linha antes
            fim = comprido - (1 if k in (0, largo - 1) and largo > 2 else 0)
            for y in range(16):
                if y < fim:
                    t[y, coluna, :3] = preto + (r.random(3) - 0.5) * 8
                elif y == fim:
                    t[y, coluna, :3] = queimada + (r.random(3) - 0.5) * 10
        x += largo
        # o vao entre dois escorridos: a fuligem so' no alto
        for coluna in range(x, min(16, x + int(r.integers(1, 3)))):
            for y in range(16):
                if y < curto:
                    t[y, coluna, :3] = preto + (r.random(3) - 0.5) * 8
                elif y == curto:
                    t[y, coluna, :3] = queimada + (r.random(3) - 0.5) * 10
            x += 1
    salvar(t, "transformador_estourado")
    # a tampa do estourado (a de cima, aberta, e a de baixo): o disco preto de fuligem com a borda da tinta queimada
    t, r = base("transformador_topo_estourado", (24, 22, 20), 10)
    for y in range(16):
        for x in range(16):
            d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if 6.3 < d < 7.6:
                t[y, x, :3] = misturar(t[y, x, :3], (70, 50, 36), 0.6)
    manchas(t, r, (12, 11, 10), 3, 2.4, 0.7)
    disco(t)
    salvar(t, "transformador_topo_estourado")
    # o de dentro do estourado (o que se ve' pela tampa aberta): o oleo queimado no fundo, preto com o brilho escuro; o disco
    t, r = base("transformador_dentro_estourado", (14, 12, 11), 6)
    manchas(t, r, (46, 36, 28), 3, 1.8, 0.7)
    disco(t, raio=7.6)
    salvar(t, "transformador_dentro_estourado")
    t, r = base("transformador_dentro", (36, 34, 32), 6)
    for (x, y) in ((2, 3), (13, 5), (6, 12)):
        t[y, x, :3] = (176, 100, 48)
    salvar(t, "transformador_dentro")
    # ---- a peneira: a caixa (o amarelo e o verde desbotados) com as nervuras, a tela de aco, a de borracha, a mola, a boca dos decks
    for c, cor in enumerate([(186, 160, 72), (92, 122, 82)]):
        t, r = base(f"peneira_caixa_{c}", cor, 8)
        for x in range(16):
            if x % 4 == 0:
                t[:, x, :3] *= 0.72
        t[13:, :, :3] = misturar(t[13:, :, :3].mean(axis=(0, 1)), (118, 74, 44), 0.5)
        manchas(t, r, (118, 74, 44), 4, 1.5, 0.6)
        salvar(t, f"peneira_caixa_{c}")
        t, r = base(f"peneira_bocas_{c}", cor, 8)
        for y in (3, 4, 8, 9, 13):
            t[y, 1:15, :3] = (26, 24, 22)
        salvar(t, f"peneira_bocas_{c}")
    for nome, rasgada in (("peneira_tela", False), ("peneira_tela_rasgada", True)):
        t = np.zeros((16, 16, 4), float)
        r = G.rng(nome)
        for y in range(16):
            for x in range(16):
                if x % 2 == 0 or y % 2 == 0:
                    t[y, x] = (116 + r.random() * 16, 116 + r.random() * 14, 112 + r.random() * 12, 255)
        if rasgada:
            for y in range(4, 12):
                for x in range(5, 13):
                    if np.hypot(x - 8.5, (y - 8) * 1.3) < 4 - r.random():
                        t[y, x, 3] = 0
        manchas(t, r, (122, 76, 46), 3, 1.4, 0.6)
        salvar(t, nome)
    t = np.zeros((16, 16, 4), float)
    r = G.rng("peneira_borracha")
    t[..., :3] = (198, 92, 42)
    t[..., 3] = 255
    for y in range(16):
        for x in range(16):
            if x % 4 in (1, 2) and y % 4 in (1, 2):
                t[y, x, 3] = 0
    manchas(t, r, (120, 96, 80), 3, 1.8, 0.4)
    salvar(t, "peneira_borracha")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            if (y + x // 2) % 4 < 2:
                t[y, x] = (58, 58, 60, 255) if x % 8 < 6 else (88, 88, 90, 255)
    salvar(t, "peneira_mola")
    # ---- o pneu gigante (a arte comum do pneu, 9.7, em escala): a banda com os gomos em V (nas duas direcoes da UV), a gasta, a do
    # marco; o flanco cinza de po' em 4 quadrantes de 32 x 32 (o furo do aro transparente), o gasto, o do marco; o de dentro; o aro
    for nome, gasta, marco in (("pneu_banda", False, False), ("pneu_banda_gasta", True, False), ("pneu_banda_marco", False, True)):
        for eixo in ("u", "v"):
            t, r = base(f"{nome}_{eixo}", (84, 80, 74) if not gasta else (94, 90, 82), 8)
            for y in range(16):
                for x in range(16):
                    ao_longo, de_traves = (x, y) if eixo == "u" else (y, x)
                    gomo = (ao_longo + abs(de_traves - 7.5) * 0.9) % 6
                    if gomo < 2:
                        t[y, x, :3] *= 0.5 if not gasta else 0.8
                    elif gomo > 4.5:
                        t[y, x, :3] = np.clip(t[y, x, :3] * 1.18 + 4, 0, 255)
            if gasta:
                for _ in range(3):
                    x0, y0 = int(r.integers(1, 14)), int(r.integers(1, 14))
                    for k in range(3):
                        t[min(15, y0 + k), min(15, x0 + k), :3] = (120, 126, 130)
            if marco:
                for i in range(16):
                    if (i // 4) % 2 == 0:
                        if eixo == "u":
                            t[:, i, :3] = misturar(t[:, i, :3].mean(axis=0), (196, 192, 182), 0.85)
                        else:
                            t[i, :, :3] = misturar(t[i, :, :3].mean(axis=0), (196, 192, 182), 0.85)
            salvar(t, f"{nome}_{eixo}")
    for nome, gasto, marco in (("pneu_flanco", False, False), ("pneu_flanco_gasto", True, False), ("pneu_flanco_marco", False, True)):
        r = G.rng(nome)
        img = np.zeros((32, 32, 4), float)
        for y in range(32):
            for x in range(32):
                d = np.hypot(x + 0.5 - 16, y + 0.5 - 16)
                if d > 15.95 or d < 8.0:
                    continue
                c = np.array((92, 88, 80), float) + (r.random() - 0.5) * 8
                if 9.0 < d < 10.0:
                    c *= 0.72
                if d > 14.6:
                    c *= 0.82
                a = np.arctan2(y - 16, x - 16)
                if int(a * 18) % 2 == 0 and 11 < d < 14:
                    c *= 0.94
                if gasto and int(a * 7 + d) % 9 == 0:
                    c = (40, 38, 36)
                if marco and int((a + np.pi) / (np.pi / 4)) % 2 == 0 and 10.5 < d < 15:
                    c = np.array((196, 192, 182)) * (0.85 + 0.15 * r.random())
                img[y, x, :3] = c
                img[y, x, 3] = 255
        for q in range(4):
            col, fila = q & 1, q >> 1
            y0 = 16 * (1 - fila)
            salvar(img[y0:y0 + 16, 16 * col:16 * col + 16].copy(), f"{nome}_{q}")
    t, r = base("pneu_dentro", (40, 40, 42), 6)
    salvar(t, "pneu_dentro")
    t, r = base("pneu_aro", (196, 168, 58), 8)
    for y in range(16):
        for x in range(16):
            d = np.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if 6.6 < d < 7.6:
                t[y, x, :3] *= 0.7
            if d < 3.2:
                t[y, x, :3] = (92, 92, 90)
            if abs(d - 4.6) < 0.6 and int((np.arctan2(y - 8, x - 8) + np.pi) * 1.9) % 2 == 0:
                t[y, x, :3] = (40, 40, 40)
    manchas(t, r, (120, 80, 50), 4, 1.5, 0.6)
    salvar(t, "pneu_aro")
    t, r = base("pneu_aro_lado", (180, 154, 54), 8)
    salvar(t, "pneu_aro_lado")
    t, r = base("d3o_secao", (60, 58, 56), 6)
    for y in (4, 7, 10):
        t[y, :, :3] = (124, 128, 132)
    salvar(t, "d3o_secao")
    # ---- o latao de leite (o aluminio fosco com os amassados) e a ferragem da porteira
    for nome, amassado in (("latao", False), ("latao_amassado", True)):
        t, r = base(nome, (168, 170, 170), 8)
        t[12:, :, :3] *= 0.88
        manchas(t, r, (118, 120, 120), 3 if not amassado else 8, 2.2, 0.5)
        salvar(t, nome)
    t, r = base("latao_topo", (176, 178, 178), 6)
    for y in range(16):
        for x in range(16):
            if 5.4 < np.hypot(x + 0.5 - 8, y + 0.5 - 8) < 6.4:
                t[y, x, :3] *= 0.75
    disco(t)
    salvar(t, "latao_topo")
    t, r = base("d3o_ferragem", (44, 40, 38), 8)
    manchas(t, r, (118, 70, 40), 4, 1.4, 0.7)
    salvar(t, "d3o_ferragem")


# a cor de cada pictograma e o desbotado
AMARELO, AZUL, VERDE, VERMELHO, BRANCO, PRETO, CINZA = (226, 186, 30), (30, 86, 160), (28, 132, 66), (196, 36, 32), (232, 232, 226), (24, 24, 24), (196, 198, 196)
DESBOTA = {AMARELO: (232, 220, 170), AZUL: (128, 142, 160), VERDE: (130, 168, 140), VERMELHO: (220, 150, 146), BRANCO: (226, 224, 214),
           PRETO: (70, 70, 70), CINZA: (206, 206, 202)}


def placa(p, e):
    """A chapa de 12 x 12 px (no meio de 16 x 16) com o pictograma p, sem letra; o estado e (0 inteira, 1 desbotada, 2 furada de bala)."""
    r = G.rng(f"placa_{p}_{e}")
    q = [[None] * 12 for _ in range(12)]

    def pinta(x, y, cor):
        if 0 <= x < 12 and 0 <= y < 12:
            q[y][x] = cor

    fundo = {0: CINZA, 5: VERDE, 6: BRANCO, 7: BRANCO}.get(p, BRANCO)
    for y in range(12):
        for x in range(12):
            pinta(x, y, fundo)
    if p == 0:
        # o triangulo amarelo de borda preta com o raio
        for y in range(1, 11):
            meia = (y - 1) * 0.6 + 0.5
            for x in range(12):
                if abs(x + 0.5 - 6) <= meia:
                    pinta(x, y, PRETO if abs(x + 0.5 - 6) > meia - 1.1 or y == 10 else AMARELO)
        for (x, y) in ((6, 4), (5, 5), (6, 5), (5, 6), (6, 6), (7, 6), (6, 7), (5, 8)):
            pinta(x, y, PRETO)
    elif p in (1, 2, 3, 4):
        for y in range(12):
            for x in range(12):
                d = np.hypot(x + 0.5 - 6, y + 0.5 - 6)
                if d < 5.9:
                    pinta(x, y, AZUL)
        figuras = {
            1: [(x, y) for y in (4, 5, 6) for x in range(3 + (6 - y) // 2, 9 - (6 - y) // 2 + 0)] + [(x, 7) for x in range(2, 10)],
            2: [(x, y) for y in range(3, 8) for x in (5, 6)] + [(x, y) for y in (7, 8) for x in range(5, 10)],
            3: [(x, y) for y in range(5, 9) for x in range(4, 8)] + [(x, 4) for x in (4, 5, 6, 7)] + [(x, 3) for x in (4, 6)] + [(8, 6), (9, 5)],
            4: [(3, y) for y in range(4, 8)] + [(8, y) for y in range(4, 8)] + [(x, 3) for x in range(4, 8)] + [(4, 3), (7, 3), (2, 5), (9, 5)],
        }
        for (x, y) in figuras[p]:
            pinta(x, y, BRANCO)
    elif p == 5:
        for x in range(2, 8):
            pinta(x, 5, BRANCO)
            pinta(x, 6, BRANCO)
        for x in range(7, 11):
            for y in range(5 - (10 - x), 7 + (10 - x)):
                pinta(x, y, BRANCO)
    elif p == 6:
        for y in range(12):
            for x in range(12):
                d = np.hypot(x + 0.5 - 6, y + 0.5 - 6)
                if 4.6 < d < 5.9:
                    pinta(x, y, VERMELHO)
        for (x, y) in [(x, y) for y in range(5, 9) for x in range(4, 8)] + [(4, 3), (4, 4), (5, 2), (5, 3), (5, 4), (6, 3), (6, 4), (7, 4), (8, 6)]:
            pinta(x, y, PRETO)
        for k in range(9):
            pinta(2 + k, 2 + k, VERMELHO)
            pinta(3 + k, 2 + k, VERMELHO)
    elif p == 7:
        for y in range(12):
            for x in range(12):
                if x in (0, 11) or y in (0, 11):
                    pinta(x, y, VERMELHO)
        for (x, y) in ((7, 2), (6, 3), (7, 3), (5, 4), (6, 4), (5, 5), (6, 5), (7, 5), (8, 5), (7, 6), (6, 7), (7, 7), (6, 8), (5, 9)):
            pinta(x, y, VERMELHO)
        for (x, y) in ((2, 8), (1, 9), (2, 9), (3, 9)):
            pinta(x, y, PRETO)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            cor = q[min(11, max(0, y - 2))][min(11, max(0, x - 2))]
            if e == 1:
                cor = DESBOTA.get(cor, cor)
                cor = misturar(cor, (236, 232, 222), 0.2)
            t[y, x, :3] = np.array(cor, float) + (r.random() - 0.5) * 8
            t[y, x, 3] = 255
    # a borda da chapa, os quatro parafusos e a ferrugem escorrida
    for i in range(2, 14):
        for (x, y) in ((i, 2), (i, 13), (2, i), (13, i)):
            t[y, x, :3] *= 0.86
    for (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
        t[y, x, :3] = (90, 86, 80)
        if r.random() < 0.6:
            t[min(15, y + 1), x, :3] = misturar(t[min(15, y + 1), x, :3], (128, 76, 44), 0.6)
    if e == 2:
        for _ in range(int(r.integers(3, 6))):
            x, y = int(r.integers(4, 12)), int(r.integers(4, 12))
            t[y, x, :3] = (16, 16, 16)
            for (dx, dy) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                t[y + dy, x + dx, :3] = np.clip(t[y + dy, x + dx, :3] * 0.7 + 50, 0, 255)
    return t


# =========================================================================================================== os modelos
def bobina_deitada(cintas, lingua, rolada, pendurada):
    """A bobina com o olho na horizontal (ao longo de x): no berco (o meio a 9), rolada (no chao, girada) ou pendurada (o meio a 8)."""
    cy = 8 if pendurada else 7 if rolada else 9
    els = cilindro("x", cy, 8, 7, 2, 14, "lado", "ponta")
    for k, x0 in enumerate((4.5, 10.5)[:cintas]):
        els += cil("x", cy, 8, 7.15, x0, x0 + 1, "cinta")
    if cintas == 1:
        # a cinta partida: a ponta solta pendendo do alto e o pedaco no chao
        els.append(el((10.5, cy - 2, 15.1), (11.5, cy + 6.5, 15.4), "cinta"))
        els.append(el((9, 0, 15.2), (13, 0.4, 16), "cinta"))
    if not rolada and not pendurada:
        # o berco: os dois calcos de madeira morta
        for z0 in (2, 11):
            els.append(el((3, 0, z0), (13, 3.3, z0 + 3), "berco"))
    if lingua:
        # a espira de fora desenrolada: a lingua de chapa no chao, para a frente
        els.append(el((2.5, 0, -6), (13.5, 0.5, 2.2), "lado"))
        els.append(el((2.5, 0.4, 1.2), (13.5, 2.6, 2.0), "lado"))
    if pendurada:
        # o gancho do moitao de cima passa pelo olho
        els.append(el((1, cy + 1, 7.4), (15, cy + 2.2, 8.6), "aco"))
        els.append(el((7.4, cy + 2.2, 7.4), (8.6, 16, 8.6), "aco"))
    if rolada:
        els = girar_todos(els, "y", 22.5, (8, 7, 8))
    return els


def bobina_de_pe(cintas):
    els = cilindro("y", 8, 8, 7, 0, 12, "lado", "ponta", "b")
    if cintas:
        for x0 in (5, 10):
            els.append(el((x0, 0, 0.8), (x0 + 1, 12.15, 15.2), "cinta", "nsewu"))
    return els


def modelos():
    # ---------------------------------------------------------------- a bobina de aco e o moitao
    for f in range(3):
        tx = {"lado": f"bobina_lado_{f}", "ponta": f"bobina_ponta_{f}", "cinta": "d3o_cinta", "berco": TABUAS, "aco": "d3o_aco"}
        modelo(f"bobina_de_aco_0_{f}", tx, bobina_deitada(2, False, False, False))
        modelo(f"bobina_de_aco_1_{f}", tx, bobina_deitada(1, False, False, False))
        modelo(f"bobina_de_aco_2_{f}", tx, bobina_deitada(0, True, False, False))
        modelo(f"bobina_de_aco_3_{f}", tx, bobina_de_pe(True))
        modelo(f"bobina_de_aco_4_{f}", tx, bobina_de_pe(False))
        modelo(f"bobina_de_aco_5_{f}", tx, bobina_deitada(0, False, True, False))
        modelo(f"bobina_de_aco_6_{f}", tx, bobina_deitada(2, False, False, True))
    estados("bobina_de_aco", lambda fo, v: f"bobina_de_aco_{min(fo, 6)}_{min(v, 2)}")
    tm = {"corpo": "moitao", "aco": "d3o_aco"}
    corpo = [el((4, 6, 5), (12, 15, 11), "corpo"), el((3.5, 7, 6), (12.5, 14, 10), "aco", "ew"), el((7, 15, 7), (9, 16, 9), "aco")]
    modelo("moitao_0", tm, corpo + [el((7.4, 3, 7.4), (8.6, 6, 8.6), "aco"), el((5, 1.4, 7.4), (8.6, 3, 8.6), "aco"),
                                     el((5, 3, 7.4), (6.2, 4.6, 8.6), "aco")])
    modelo("moitao_1", tm, corpo + [el((7.4, -4, 7.4), (8.6, 6, 8.6), "aco")])
    estados("moitao", lambda fo, v: f"moitao_{min(fo, 1)}")
    # ---------------------------------------------------------------- a bomba centrifuga
    for c in range(4):
        tb = {"cor": f"bomba_{c}", "aletas": f"bomba_aletas_{c}", "ponta": f"bomba_motor_ponta_{c}", "voluta": f"bomba_voluta_{c}",
              "skid": "d3o_skid", "laranja": "d3o_laranja", "ferro": "d3o_ferro", "aco": "d3o_aco", "furos": "bomba_furos",
              "borracha": "d3o_borracha"}
        modelo(f"bomba_centrifuga_0_{c}", tb, skid(4, 12) + bomba(8, 1.0, True, True))
        modelo(f"bomba_centrifuga_1_{c}", tb, skid(4, 12) + bomba(8, 1.0, True, False))
        modelo(f"bomba_centrifuga_2_{c}", tb, skid(4, 12) + bomba(8, 1.0, False, False) + [el((1.5, 1.5, 5.5), (7.5, 1.6, 10.5), "furos", "u")])
        modelo(f"bomba_centrifuga_3_{c}", tb, girar_todos(motor(8, 1.0, 3.5, 2, 9), "y", 22.5, (8, 3.5, 8)))
        modelo(f"bomba_centrifuga_4_{c}", tb, skid(0.5, 15.5) + bomba(4, 0.82, True, True) + bomba(12, 0.82, True, True))
        modelo(f"bomba_centrifuga_5_{c}", tb, drenagem())
        modelo(f"bomba_centrifuga_6_{c}", tb, [el((0, 0, 6), (16, 0.6, 10), "borracha")])
        modelo(f"bomba_centrifuga_7_{c}", tb, [el((0, 0, 6), (10, 0.6, 10), "borracha"), el((6, 0, 0), (10, 0.6, 6), "borracha"),
                                              el((8.5, 0, 8.5), (12.5, 0.55, 12.5), "borracha", rot=giro("y", 45, (8, 0, 8)))])
    estados("bomba_centrifuga", lambda fo, v: f"bomba_centrifuga_{fo}_{v}")
    # ---------------------------------------------------------------- o contentor IBC e a bombona
    for nome, rachado in (("contentor_ibc_inteiro", False), ("contentor_ibc_gasto", True)):
        tc = {"tanque": "contentor_rachado" if rachado else "contentor_tanque", "gaiola": "d3o_gaiola", "pallet": "pallet_madeira", "aco": "d3o_aco"}
        de_pe = contentor(True, rachado)
        modelo(nome, tc, de_pe)
        modelo(nome + "_tombado", tc, deitar(mover(de_pe, dz=1)))
    modelo("contentor_ibc_gaiola", {"gaiola": "d3o_gaiola", "pallet": "pallet_madeira", "aco": "d3o_aco"}, contentor(False, False))
    nomes_ibc = ["contentor_ibc_inteiro", "contentor_ibc_gasto", "contentor_ibc_gaiola", "contentor_ibc_inteiro_tombado", "contentor_ibc_gasto_tombado"]
    estados("contentor_ibc", lambda fo, v: nomes_ibc[min(fo, 4)])
    for c in range(3):
        tb = {"lado": f"bombona_{c}", "topo": f"bombona_topo_{c}"}
        tampas = [el((5.5, 14, 7), (7.5, 14.7, 9), "lado"), el((9.6, 14, 7.2), (11, 14.4, 8.6), "lado")]
        modelo(f"bombona_0_{c}", tb, cilindro("y", 8, 8, 4.5, 0, 14, "lado", "topo") + tampas)
        modelo(f"bombona_1_{c}", tb, cilindro("x", 4.5, 8, 4.5, 1, 15, "lado", "topo") + [el((15, 6, 6.5), (15.7, 8, 8.5), "lado")])
        amassada = cilindro("y", 8, 8, 4.5, 0, 13, "lado", "topo")
        amassada[0] = el((3.5, 0, 5.5), (10.5, 13, 10.5), "lado", "nsew")
        modelo(f"bombona_2_{c}", tb, amassada + mover(tampas, dy=-1))
        modelo(f"bombona_3_{c}", tb, cilindro("y", 4, 8, 3.7, 0, 14, "lado", "topo") + cilindro("y", 12, 8.4, 3.7, 0, 14, "lado", "topo"))
    estados("bombona", lambda fo, v: f"bombona_{min(fo, 3)}_{min(v, 2)}")
    # ---------------------------------------------------------------- o carretel de cabo e a cadeira de plastico
    tcar = {"disco": "carretel_disco", "borda": "d3o_tabua_borda", "cabo": "carretel_cabo", "cobre": "d3o_cobre", "tabua": TABUAS}
    for v, s in ((0, 1.0), (1, 0.75)):
        for fo in range(6):
            modelo(f"carretel_de_cabo_{fo}_{v}", tcar, escalar(carretel(fo), s))
    estados("carretel_de_cabo", lambda fo, v: f"carretel_de_cabo_{min(fo, 5)}_{min(v, 1)}")
    for c in range(2):
        tca = {"plastico": f"cadeira_{c}"}
        cad = cadeira()
        modelo(f"cadeira_de_plastico_0_{c}", tca, cad)
        modelo(f"cadeira_de_plastico_1_{c}", tca, deitar(mover(cad, dz=2.8)))
    estados("cadeira_de_plastico", lambda fo, v: f"cadeira_de_plastico_{min(fo, 1)}_{min(v, 1)}")
    # ---------------------------------------------------------------- a placa de seguranca
    for p in range(8):
        for e in range(3):
            tp = {"placa": f"placa_{p}_{e}", "verso": "d3o_chapa_verso", "aco": "d3o_aco"}
            modelo(f"placa_de_seguranca_{p}_{e}", tp, chapa(15, False))
            modelo(f"placa_de_seguranca_{p}_{e}_alambrado", tp, chapa(21, False) + [el((3, 9, 22), (4, 10, 23.2), "aco"), el((12, 9, 22), (13, 10, 23.2), "aco")])
        tp = {"placa": f"placa_{p}_0", "verso": "d3o_chapa_verso", "aco": "d3o_aco"}
        modelo(f"placa_de_seguranca_{p}_torta", tp, chapa(15, True))
        modelo(f"placa_de_seguranca_{p}_torta_alambrado", tp, chapa(21, True) + [el((3, 12, 22), (4, 13, 23.2), "aco")])
        modelo(f"placa_de_seguranca_{p}_caida", tp, [el((2, 0, 2), (14, 0.6, 14), {"u": "placa", "d": "verso", "n": "verso", "s": "verso",
                                                                                    "e": "verso", "w": "verso"},
                                                           uvs={"u": [2, 2, 14, 14]}, rot=giro("y", 22.5, (8, 0, 8)))])

    def nome_da_placa(fo, v, sup):
        if sup == "chao":
            return f"placa_de_seguranca_{fo}_caida"
        fim = "" if sup == "parede" else "_alambrado"
        return f"placa_de_seguranca_{fo}_torta{fim}" if v == 3 else f"placa_de_seguranca_{fo}_{v}{fim}"

    estados("placa_de_seguranca", nome_da_placa, ["parede", "alambrado", "chao"])
    # ---------------------------------------------------------------- a tampa da canaleta e o toco de cabo
    tt = {"concreto": "concreto", "aco": "d3o_aco"}
    argolas = [el((3, 2, 7), (5, 2.6, 9), "aco"), el((11, 2, 7), (13, 2.6, 9), "aco")]
    modelo("tampa_da_canaleta_0", tt, [el((0, 0, 2), (16, 2, 14), "concreto")] + argolas)
    modelo("tampa_da_canaleta_1", tt, girar_todos([el((0, 0, 12), (16, 12, 14), "concreto"), el((3, 10, 11.4), (5, 11, 12), "aco")], "x", -22.5, (8, 0, 14)))
    modelo("tampa_da_canaleta_2", tt, girar_todos([el((0, 0, 2), (16, 2, 14), "concreto")] + argolas, "y", 22.5, (8, 0, 8)) + [el((12, 0, 13), (15, 1.5, 15.5), "concreto")])
    modelo("tampa_da_canaleta_3", tt, [el((0, 0, 1), (7, 2, 7), "concreto", rot=giro("y", 22.5, (3, 0, 4))), el((8, 0, 3), (15, 1.5, 9), "concreto"),
                                       el((2, 0, 9), (10, 2, 15), "concreto", rot=giro("y", -22.5, (6, 0, 12)))])
    estados("tampa_da_canaleta", lambda fo, v: f"tampa_da_canaleta_{min(fo, 3)}")
    tk = {"cabo": "d3o_cabo_preto", "corte": "d3o_cobre_corte"}
    tocos = []
    for (x, y, d) in ((2, 3, 3), (5, 6, 2), (8, 4, 4), (10, 8, 2.5), (12.5, 3, 3)):
        tocos.append(el((x, y, 16 - d), (x + 1.6, y + 1.6, 16), {"n": "corte", "s": "cabo", "e": "cabo", "w": "cabo", "u": "cabo", "d": "cabo"},
                        uvs={"n": [5, 5, 11, 11]}))
    modelo("toco_de_cabo_0", tk, tocos)
    modelo("toco_de_cabo_1", tk, [el((2, 0, 3), (8, 1.2, 4.2), "cabo", rot=giro("y", 22.5, (5, 0, 3.5))), el((9, 0, 5), (14, 1.2, 6.2), "cabo"),
                                  el((4, 0, 10), (11, 1.2, 11.2), "cabo", rot=giro("y", -22.5, (7.5, 0, 10.5))), el((12, 0, 12), (13.2, 1.2, 15), "cabo")])
    feixe = []
    for (x, z) in ((6, 6), (8, 6), (7, 8), (9, 8), (6.5, 10)):
        feixe.append(el((x, 0, z), (x + 1.6, 4, z + 1.6), {"u": "corte", "n": "cabo", "s": "cabo", "e": "cabo", "w": "cabo"}, "nsewu",
                        uvs={"u": [5, 5, 11, 11]}))
    modelo("toco_de_cabo_2", tk, feixe)
    estados("toco_de_cabo", lambda fo, v: f"toco_de_cabo_{min(fo, 2)}")
    # ---------------------------------------------------------------- a chave seccionadora
    for v in range(2):
        ts = {"base": "viga_de_metal", "porcelana": "energia_porcelana", "aco": "d3o_aco", "lamina": f"seccionadora_lamina_{v}",
              "comando": "seccionadora_comando"}
        b = [el((1, 0, 6), (15, 2, 10), "base")]
        iso_a = isolador_alto(3.5, 2, 12)
        iso_b = isolador_alto(12.5, 2, 12)
        contatos = [el((2, 12, 6.6), (5, 13, 9.4), "aco"), el((11, 12, 6.6), (14, 13, 9.4), "aco")]
        fechada = el((3, 13, 7.5), (13, 14, 8.5), "lamina")
        aberta = el((3, 13, 7.5), (4.2, 23, 8.5), "lamina")
        modelo(f"chave_seccionadora_0_{v}", ts, b + iso_a + iso_b + contatos + [aberta])
        modelo(f"chave_seccionadora_1_{v}", ts, b + iso_a + iso_b + contatos + [fechada])
        modelo(f"chave_seccionadora_2_{v}", ts, b + iso_a + iso_b + contatos + [el((3, 13, 7.5), (13, 14, 8.5), "lamina", rot=giro("z", 45, (3.5, 13.5, 8)))])
        modelo(f"chave_seccionadora_3_{v}", ts, b + iso_a + iso_b + contatos)
        cacos = [el((10.5, 2, 6.5), (13, 3, 8), "porcelana", rot=giro("y", 22.5, (11.5, 2, 7))), el((13, 2, 8.5), (14.5, 2.6, 10), "porcelana")]
        modelo(f"chave_seccionadora_4_{v}", ts, b + iso_a + isolador_alto(12.5, 2, 5) + cacos + [contatos[0], aberta])
        modelo(f"chave_seccionadora_5_{v}", ts, [el((3, 0, 7.5), (13, 1, 8.5), "lamina", rot=giro("y", 22.5, (8, 0, 8)))])
        modelo(f"chave_seccionadora_6_{v}", ts, [el((5, 0, 7), (11, 6, 10), "comando"), el((10.5, 4, 8), (14, 5, 9), "aco"),
                                                 el((13, 1.5, 8), (14, 5, 9), "aco")])
    estados("chave_seccionadora", lambda fo, v: f"chave_seccionadora_{min(fo, 6)}_{min(v, 1)}")
    # ---------------------------------------------------------------- o transformador de poste
    for v in range(2):
        tt = {"lado": f"transformador_{v}", "topo": f"transformador_topo_{v}", "porcelana": "energia_porcelana", "aco": "d3o_aco",
              "fuligem": "transformador_estourado", "dentro": "transformador_dentro"}
        modelo(f"transformador_de_poste_0_{v}", tt, transformador(False))
        # o estourado: as tampas e o de dentro queimados (o conserto de 05/11/2026)
        modelo(f"transformador_de_poste_1_{v}", dict(tt, topo="transformador_topo_estourado", dentro="transformador_dentro_estourado"),
               transformador(True))
        caido = cilindro("x", 5, 8, 5, 2, 14, "lado", "topo")
        caido[1] = el((2, 0.9, 4.4), (14, 8.4, 11.6), "lado", "nsud")
        modelo(f"transformador_de_poste_2_{v}", tt, caido + [el((14, 3, 6), (15.5, 5, 8), "porcelana"), el((9, 0, 12.5), (13, 1.6, 14.1), "porcelana",
                                                                                                     rot=giro("y", 22.5, (11, 0, 13)))])
        saqueado = [el((2, 0, 3), (14, 10, 3.5), "lado", "nsud"), el((2, 0, 3), (14, 0.5, 13), "lado", "ud"), el((2, 0, 3), (2.5, 10, 13), "lado", "ew"),
                    el((13.5, 0, 3), (14, 10, 13), "lado", "ew"), el((2.5, 0.5, 3.5), (13.5, 9.5, 4), "dentro", "s"),
                    el((2.5, 0.5, 3.5), (13.5, 1, 12.5), "dentro", "u")]
        modelo(f"transformador_de_poste_3_{v}", tt, saqueado + [el((4, 0, 13.5), (12, 0.5, 16), "lado", rot=giro("y", 22.5, (8, 0, 14.5)))])
        modelo(f"transformador_de_poste_4_{v}", tt, girar_todos(mover(transformador(False), dy=-2), "x", 22.5, (8, 12, 16)))
        modelo(f"transformador_de_poste_5_{v}", tt, [el((1, 0, 2), (9, 0.6, 6), "lado", rot=giro("y", 22.5, (5, 0, 4))), el((7, 0, 8), (15, 0.6, 12), "lado"),
                                                    el((3, 0, 11), (11, 0.6, 15), "lado", rot=giro("y", -22.5, (7, 0, 13)))])
    estados("transformador_de_poste", lambda fo, v: f"transformador_de_poste_{min(fo, 5)}_{min(v, 1)}")
    # ---------------------------------------------------------------- a peneira vibratoria
    for c in range(2):
        tpn = {"caixa": f"peneira_caixa_{c}", "bocas": f"peneira_bocas_{c}", "tela": "peneira_tela", "rasgada": "peneira_tela_rasgada",
               "mola": "peneira_mola", "aco": "d3o_aco", "borracha": "peneira_borracha", "motor": "bomba_2"}
        for parte in range(2):
            modelo(f"peneira_vibratoria_0_{parte}_{c}", tpn, peneira(parte, "inteira"))
            modelo(f"peneira_vibratoria_1_{parte}_{c}", tpn, peneira(parte, "mola"))
            modelo(f"peneira_vibratoria_2_{parte}_{c}", tpn, peneira(parte, "rasgada"))
            modelo(f"peneira_vibratoria_3_{parte}_{c}", tpn, peneira(parte, "lado"))
        modelo(f"peneira_vibratoria_4_{c}", tpn, telas("tela"))
        modelo(f"peneira_vibratoria_5_{c}", tpn, telas("borracha"))
        modelo(f"peneira_vibratoria_6_{c}", tpn, [el((1, 0, 1), (15, 0.5, 15), "tela")])

    def nome_da_peneira(fo, v):
        parte, c = v & 1, v >> 1
        return f"peneira_vibratoria_{fo}_{parte}_{c}" if fo <= 3 else f"peneira_vibratoria_{min(fo, 6)}_{c}"

    estados("peneira_vibratoria", nome_da_peneira)
    # ---------------------------------------------------------------- o pneu gigante
    for fo in range(8):
        for parte in range(4):
            if fo in (6, 7) and parte > 1:
                continue
            modelo(f"pneu_gigante_{fo}_{parte}", texturas_do_pneu(fo, parte), pneu(fo, parte))
    estados("pneu_gigante", lambda fo, v: f"pneu_gigante_{fo}_{v if fo < 6 else min(v, 1)}")
    # ---------------------------------------------------------------- o mourao, a porteira e o latao
    for v, (lado, topo) in enumerate((("poste_de_madeira", "poste_de_madeira_topo"), (TRONCO, TRONCO_TOPO))):
        tmo = {"lado": lado, "topo": topo, "lascas": "energia_lascas"}
        ft = {"n": "lado", "s": "lado", "e": "lado", "w": "lado", "u": "topo", "d": "topo"}
        modelo(f"mourao_0_{v}", tmo, [el((6, 0, 6), (10, 16, 10), ft)])
        modelo(f"mourao_1_{v}", tmo, [el((6, 0, 6), (10, 6, 10), ft)])
        modelo(f"mourao_2_{v}", tmo, [el((0, 0, 6), (16, 4, 10), {"n": "lado", "s": "lado", "u": "lado", "d": "lado", "e": "topo", "w": "topo"})])
        modelo(f"mourao_3_{v}", tmo, [el((6, 0, 6), (10, 9, 10), ft), el((6.6, 9, 6.6), (9.4, 10.6, 9.4), "lascas")])
        modelo(f"mourao_4_{v}", tmo, [el((5, 0, 5), (11, 16, 11), ft)])
        modelo(f"mourao_5_{v}", tmo, [el((5, 0, 5), (11, 8, 11), ft)])
        modelo(f"mourao_6_{v}", tmo, [el((6, 0, 6), (10, 16, 10), ft, rot=giro("x", -22.5, (8, 0, 8)))])
    estados("mourao", lambda fo, v: f"mourao_{min(fo, 6)}_{min(v, 1)}")
    tpo = {"tabua": TABUAS, "ferro": "d3o_ferragem"}
    for parte in range(4):
        folha = porteira(parte)
        modelo(f"porteira_0_{parte}", tpo, folha)
        modelo(f"porteira_1_{parte}", tpo, deitar(mover(folha, dz=7)))
    estados("porteira", lambda fo, v: f"porteira_{min(fo, 1)}_{v}")
    tl = {"lado": "latao", "topo": "latao_topo", "amassado": "latao_amassado"}
    modelo("latao_de_leite_0", tl, latao(8, 8, "lado"))
    modelo("latao_de_leite_1", tl, latao(8, 8, "amassado"))
    modelo("latao_de_leite_2", tl, girar_todos(deitar(mover(latao(8, 8, "lado"), dz=5)), "y", 22.5, (8, 0, 8)))
    modelo("latao_de_leite_3", tl, latao(4.6, 8, "lado") + latao(11.4, 8.6, "amassado"))
    estados("latao_de_leite", lambda fo, v: f"latao_de_leite_{min(fo, 3)}")
    # ---------------------------------------------------------------- os itens e o loot
    for bloco, m in (("bobina_de_aco", "bobina_de_aco_0_1"), ("moitao", "moitao_0"), ("bomba_centrifuga", "bomba_centrifuga_0_0"),
                     ("contentor_ibc", "contentor_ibc_inteiro"), ("bombona", "bombona_0_0"), ("carretel_de_cabo", "carretel_de_cabo_0_0"),
                     ("cadeira_de_plastico", "cadeira_de_plastico_0_0"), ("placa_de_seguranca", "placa_de_seguranca_0_0"),
                     ("tampa_da_canaleta", "tampa_da_canaleta_0"), ("toco_de_cabo", "toco_de_cabo_2"), ("chave_seccionadora", "chave_seccionadora_0_0"),
                     ("transformador_de_poste", "transformador_de_poste_0_0"), ("peneira_vibratoria", "peneira_vibratoria_0_0_0"),
                     ("pneu_gigante", "pneu_gigante_0_0"), ("mourao", "mourao_0_0"), ("porteira", "porteira_0_0"), ("latao_de_leite", "latao_de_leite_0")):
        G.item_e_loot(bloco, m)


def skid(z0, z1):
    """O skid de perfil U ao longo de x, de z0 a z1."""
    return [el((0, 0, z0), (16, 2, z0 + 1.5), "skid"), el((0, 0, z1 - 1.5), (16, 2, z1), "skid"), el((0, 0, z0 + 1.5), (1.5, 1.5, z1 - 1.5), "skid"),
            el((14.5, 0, z0 + 1.5), (16, 1.5, z1 - 1.5), "skid"), el((1.5, 1, z0 + 1.5), (14.5, 1.5, z1 - 1.5), "skid")]


def motor(cz, s, cy, x0, x1):
    """O motor elétrico deitado (as aletas, a tampa do ventilador atras, a caixa de ligacao em cima, os pes)."""
    r = 3.5 * s
    return (cilindro("x", cy, cz, r, x0, x1, "aletas", "ponta", "a") + [el((x0 + 1, cy - r - 0.6, cz - r * 0.85), (x1 - 1, cy - r + 0.2, cz + r * 0.85), "cor"),
                                                                       el((x0 + 2.5, cy + r - 0.2, cz - 1.5 * s), (x0 + 5.5, cy + r + 1.4, cz + 1.5 * s), "cor")])


def bomba(cz, s, com_motor, protetor):
    """Uma bomba no skid: o motor (x 1 a 8), o acoplamento (8 a 10: o protetor laranja ou o eixo nu), a voluta (10 a 15) com o bocal de
    succao na ponta e o recalque para cima com os flanges."""
    cy = 2 + 4 * s
    els = []
    if com_motor:
        els += motor(cz, s, cy, 1, 8)
        if protetor:
            els.append(el((8, cy - 2 * s, cz - 2 * s), (10, cy + 2 * s, cz + 2 * s), "laranja"))
        else:
            els.append(el((8, cy - 0.5, cz - 0.5), (10, cy + 0.5, cz + 0.5), "aco"))
    els += cilindro("x", cy, cz, 4 * s, 10, 15, "cor", "voluta", "b")
    els.append(el((10.5, 1.5, cz - 2 * s), (14.5, cy - 3.5 * s + 0.5, cz + 2 * s), "cor"))
    els += [el((15, cy - 1.5 * s, cz - 1.5 * s), (16, cy + 1.5 * s, cz + 1.5 * s), "ferro"),
            el((15.5, cy - 2 * s, cz - 2 * s), (16, cy + 2 * s, cz + 2 * s), "ferro"),
            el((11.5, cy + 3.4 * s, cz - 1 * s), (13.5, cy + 6 * s, cz + 1 * s), "ferro"),
            el((11, cy + 6 * s, cz - 1.5 * s), (14, cy + 6.8 * s, cz + 1.5 * s), "ferro")]
    return els


def drenagem():
    """A bomba de drenagem a diesel nos patins (o fundo da cava): os patins, o motor diesel com a grade do radiador, o tanque, o escapamento,
    a voluta grande e o bocal da mangueira chata."""
    els = [el((0, 0, 1), (16, 1.5, 3), "skid"), el((0, 0, 13), (16, 1.5, 15), "skid"), el((-0.5, 1, 1), (0.5, 3, 3), "skid"),
           el((-0.5, 1, 13), (0.5, 3, 15), "skid"), el((1, 1.5, 3), (15, 2, 13), "skid")]
    els += [el((1, 2, 3.5), (9, 10, 12.5), "cor"), el((0.8, 3, 4.5), (1, 9, 11.5), "aletas", "w"), el((2, 10, 4.5), (8, 12, 9), "cor"),
            el((6, 10, 10.5), (7, 14.5, 11.5), "aco")]
    els += cilindro("x", 6.5, 8, 4.5, 10, 15, "cor", "voluta", "b")
    els += [el((15, 2.5, 6.5), (16.5, 5.5, 9.5), "ferro"), el((11, 11, 7), (13, 13, 9), "ferro"), el((9, 4, 6), (10, 7, 10), "aco")]
    return els


def contentor(com_tanque, rachado):
    """O contentor IBC de pe: o pallet, o tanque (com a tampa de rosca e a valvula borboleta) e a gaiola de cinco chapas finas (as barras
    dos dois lados de cada uma: a gaiola vazia mostra as barras de tras)."""
    els = [el((1, 0, 1), (15, 2, 15), "pallet")]
    if com_tanque:
        els += [el((1.6, 2, 1.6), (14.4, 15, 14.4), "tanque"), el((6.5, 15, 6.5), (9.5, 15.6, 9.5), "tanque"), el((7, 3, 0.8), (9, 5, 1.6), "aco")]
    for (a, b) in (((1, 2, 1), (15, 16, 1.2)), ((1, 2, 14.8), (15, 16, 15)), ((1, 2, 1.2), (1.2, 16, 14.8)), ((14.8, 2, 1.2), (15, 16, 14.8)),
                   ((1, 15.8, 1), (15, 16, 15))):
        e = el(a, b, "gaiola")
        if rachado and a == (14.8, 2, 1.2):
            e = el(a, b, "gaiola", rot=giro("x", 22.5, (15, 2, 8)))
        els.append(e)
    return els


def carretel(fo):
    """O carretel de cabo grande (o pequeno e' este em escala): de pe (o eixo em x) ou deitado (o eixo em y)."""
    de_pe = fo in (0, 1, 2)
    cabo = {0: 6.2, 1: 4.4, 2: 0, 3: 6.2, 4: 0, 5: 3.6}[fo]
    els = []
    if de_pe:
        for x0 in (1, 13):
            els += cilindro("x", 8, 8, 8, x0, x0 + 2, "borda", "disco")
        els += cil("x", 8, 8, 2.6, 3, 13, "borda")
        if cabo:
            els += cil("x", 8, 8, cabo, 3, 13, "cabo")
            els.append(el((9, 8 + cabo - 0.4, 7.4), (10, 8 + cabo + 0.3, 8.6), "cobre"))
        return els
    if fo == 5:
        # quebrado: deitado, o disco de cima so' pela metade, as tabuas dele no chao
        els += cilindro("y", 8, 8, 8, 0, 2, "borda", "disco")
        els += cil("y", 8, 8, 2.6, 2, 8, "borda")
        els += cil("y", 8, 8, cabo, 2, 8, "cabo")
        els += [el((0, 8, 0), (16, 9.5, 8), "tabua"), el((0, 0, 11), (13, 1, 13), "tabua", rot=giro("y", 22.5, (6, 0, 12))),
                el((5, 0, 13.5), (16, 1, 15.5), "tabua")]
        return els
    for y0 in (0, 10):
        els += cilindro("y", 8, 8, 8, y0, y0 + 2, "borda", "disco")
    els += cil("y", 8, 8, 2.6, 2, 10, "borda")
    if cabo:
        els += cil("y", 8, 8, cabo, 2, 10, "cabo")
    return els


def cadeira():
    els = [el((3, 7, 3), (13, 8, 13), "plastico")]
    for (x, z) in ((3, 3), (11.5, 3), (3, 11.5), (11.5, 11.5)):
        els.append(el((x, 0, z), (x + 1.5, 7, z + 1.5), "plastico"))
    els += [el((3, 8, 12), (13, 15, 13.2), "plastico"), el((4, 15, 12), (12, 16, 13.2), "plastico"), el((3, 10, 4), (4, 11, 12), "plastico"),
            el((12, 10, 4), (13, 11, 12), "plastico"), el((3, 8, 4), (4, 10, 5), "plastico"), el((12, 8, 4), (13, 10, 5), "plastico")]
    return els


def chapa(z0, torta):
    """A chapa de 12 x 12 da placa, de pe, com o pictograma na frente (a UV do meio da textura) e o verso galvanizado, encostada em z0 + 1."""
    e = el((2, 2, z0), (14, 14, z0 + 1), {"n": "placa", "s": "verso", "e": "verso", "w": "verso", "u": "verso", "d": "verso"},
           uvs={"n": [2, 2, 14, 14]}, rot=giro("z", 22.5, (3, 13, z0 + 0.5)) if torta else None)
    return [e]


def isolador_alto(cx, y0, y1):
    """O isolador de pe da seccionadora: o nucleo de 2 px e as saias de discos a cada 2 px (a porcelana marrom da cruzeta, empilhada)."""
    els = [el((cx - 1, y0, 7), (cx + 1, y1, 9), "porcelana")]
    for y in range(int(y0) + 1, int(y1), 2):
        els.append(el((cx - 2, y, 6), (cx + 2, y + 0.8, 10), "porcelana"))
    return els


def transformador(estourado):
    """O transformador no poste (o poste atras, em +z): o tanque de 10 px com as aletas, as tres buchas em cima, a cinta e o suporte ate' o
    tronco; o estourado: a fuligem, a tampa aberta e uma bucha partida."""
    lado = "fuligem" if estourado else "lado"
    els = cil("y", 8, 9, 5, 2, 13, lado) + [tampa("y", 8, 9, 5, 2, "topo", False)]
    if estourado:
        els.append(tampa("y", 8, 9, 5, 13, "topo", True, giro("x", 45, (8, 13, 4))))
        # o conserto de 05/11/2026: pela tampa aberta, o fundo queimado (o oleo preto) em vez do vazio (o cilindro so' tem as faces de fora)
        els.append(tampa("y", 8, 9, 4.6, 12, "dentro", True))
    else:
        els.append(tampa("y", 8, 9, 5, 13, "topo", True))
    for (x0, z0) in ((2, 6), (2, 10), (13, 6), (13, 10)):
        els.append(el((x0, 3, z0), (x0 + 1, 12, z0 + 1), lado))
    for k, x in enumerate((5.2, 8, 10.8)):
        alto = 14.5 if estourado and k == 2 else 17
        els.append(el((x - 0.8, 13, 7.2), (x + 0.8, alto, 8.8), "porcelana"))
        if alto > 15:
            els.append(el((x - 1.3, 14, 6.7), (x + 1.3, 14.7, 9.3), "porcelana"))
        else:
            # a bucha partida: o toco com a quebra preta (o conserto de 05/11/2026: a fuligem em volta da quebra, que se le' de longe)
            els.append(el((x - 1.0, 13.6, 7.0), (x + 1.0, 14.7, 9.0), "fuligem"))
    els += [el((5, 8, 13.6), (11, 11, 21), "aco"), el((2.8, 9, 3.8), (13.2, 10, 14.2), "aco", "nsew")]
    return els


def peneira(parte, jeito):
    """A metade 'parte' (0 a de baixo, a da descarga, em x de 0 a 16; 1 a de cima, de 16 a 32) da peneira: a caixa inclinada de 22,5 graus
    (as duas metades giram em volta do mesmo ponto, na divisa), os decks de tela, as 4 molas nos cantos, o motor vibrador do lado (na de
    cima), as calhas de saida (na de baixo). 'jeito': inteira, mola (uma mola partida: a ponta caida), rasgada (o deck de cima) ou lado
    (deitada no chao, a de reserva)."""
    if jeito == "lado":
        x0, x1 = (2, 16) if parte == 0 else (0, 14)
        els = [el((x0, 0, 1), (x1, 2, 15), "caixa"), el((x0, 2, 1), (x1, 12, 2.5), "caixa"), el((x0, 2, 13.5), (x1, 12, 15), "caixa"),
               el((x0, 11.5, 2.5), (x1, 12, 13.5), "tela", "u")]
        if parte == 0:
            els.append(el((2, 2, 2.5), (2.5, 11.5, 13.5), "bocas", "w"))
        return els
    queda = 2.5 if jeito == "mola" and parte == 0 else 0
    oy = 9 - queda
    x0, x1 = (2, 16) if parte == 0 else (0, 14)
    ox = 16 if parte == 0 else 0
    rot = giro("z", 22.5, (ox, oy, 8))
    tela = "rasgada" if jeito == "rasgada" else "tela"
    els = [el((x0, oy - 3, 1), (x1, oy + 4, 2.2), "caixa", rot=rot), el((x0, oy - 3, 13.8), (x1, oy + 4, 15), "caixa", rot=rot),
           el((x0, oy - 3.5, 2.2), (x1, oy - 3, 13.8), "caixa", "ud", rot=rot), el((x0, oy + 3.6, 2.2), (x1, oy + 3.7, 13.8), tela, "ud", rot=rot),
           el((x0, oy + 0.5, 2.2), (x1, oy + 0.6, 13.8), "tela", "ud", rot=rot)]
    if parte == 0:
        els.append(el((2, oy - 3, 2.2), (2.1, oy + 3.6, 13.8), "bocas", "w", rot=rot))
        for k, y in enumerate((oy - 5.5, oy - 3.5, oy - 1.5)):
            els.append(el((-1.5 + k * 0.5, y, 3 + k), (2.5, y + 0.6, 13 - k), "caixa", "ud"))
        # as molas da ponta de baixo (uma partida na 'mola': o toco e o pedaco no chao)
        els.append(el((4, 0, 2), (6, oy - 4.5, 4), "mola"))
        if jeito == "mola":
            els += [el((4, 0, 12), (6, 1.5, 14), "mola"), el((7, 0, 12.5), (11, 1.5, 14), "mola", rot=giro("y", 22.5, (9, 0, 13)))]
        else:
            els.append(el((4, 0, 12), (6, oy - 4.5, 14), "mola"))
        els += [el((2, 0, 1), (8, 0.5, 15), "aco")]
    else:
        alto = oy + 2.5
        els += [el((10, 0, 2), (12, alto, 4), "mola"), el((10, 0, 12), (12, alto, 14), "mola"), el((8, 0, 1), (14, 0.5, 15), "aco")]
        els += cilindro("z", 6, oy + 2, 2.2, -1.5, 1, "motor", "aco", "a")
        if jeito == "rasgada":
            els.append(el((2, oy + 3.7, 6), (8, oy + 4.2, 10), "rasgada", "ud", rot=giro("x", 22.5, (5, oy + 3.7, 8))))
    return els


def telas(tex):
    return [el((1, 0, 13), (15, 14, 13.5), tex, "ns", rot=giro("x", -22.5, (8, 0, 13.5))),
            el((1.5, 0, 14), (14.5, 13, 14.5), tex, "ns", rot=giro("x", -22.5, (8, 0, 14.5)))]


def texturas_do_pneu(fo, parte):
    banda = "pneu_banda_gasta" if fo in (2, 5) else "pneu_banda_marco" if fo == 6 else "pneu_banda"
    flanco = "pneu_flanco_gasto" if fo in (2, 5) else "pneu_flanco_marco" if fo == 6 else "pneu_flanco"
    q = parte + 2 if fo == 6 else parte
    return {"banda_u": banda + "_u", "banda_v": banda + "_v", "flanco": f"{flanco}_{q}", "dentro": "pneu_dentro", "aro": "pneu_aro",
            "aro_lado": "pneu_aro_lado", "secao": "d3o_secao"}


def pneu(fo, parte):
    """A parte do pneu gigante (de pe: o eixo em z, o circulo de 32 px no plano x-y das quatro partes, o meio em (16, 16); deitado: o mesmo
    deitado, a fileira de tras em z de 16 a 32; o marco: a fileira de cima de pe, enterrada ate' o meio; o cortado: a fileira da frente
    deitada, com o corte mostrando a lona). Cada parte tem as caixas do circulo recortadas no bloco dela, as tampas (o flanco) e a parede de
    dentro; com o aro, o disco do aro no meio."""
    col, fila = parte & 1, parte >> 1
    if fo == 6:
        fila = 1
    deitado = fo in (3, 4, 5, 7)
    aro = fo in (0, 3)
    r_fora, r_dentro = 16.0, 8.0
    ox, oy = 16 * col, 16 * fila
    els = []
    # as caixas do perfil (no plano do circulo: a, b sao as coordenadas no plano; o z, a largura de 1 a 15), recortadas no bloco
    for p, q in PERFIL:
        a0, a1 = 16 - r_fora * p, 16 + r_fora * p
        b0, b1 = 16 - r_fora * q, 16 + r_fora * q
        ca0, ca1 = max(a0, ox), min(a1, ox + 16)
        cb0, cb1 = max(b0, oy), min(b1, oy + 16)
        if ca1 - ca0 < 0.01 or cb1 - cb0 < 0.01:
            continue
        faces = ""
        if ca0 == a0:
            faces += "w"
        if ca1 == a1:
            faces += "e"
        if cb0 == b0:
            faces += "d"
        if cb1 == b1:
            faces += "u"
        if not faces:
            continue
        tex = {"w": "banda_v", "e": "banda_v", "u": "banda_u", "d": "banda_u"}
        els.append(el((ca0 - ox, cb0 - oy, 1), (ca1 - ox, cb1 - oy, 15), tex, faces))
    # as tampas: o flanco do quadrante (o circulo e o furo pela transparencia)
    # (a face norte vista de fora tem o leste a esquerda: o quadrante espelhado, para o meio do circulo cair no meio do par)
    els.append(el((0, 0, 0.99), (16, 16, 1), "flanco", "n", uvs={"n": [16, 0, 0, 16]}))
    els.append(el((0, 0, 15), (16, 16, 15.01), "flanco", "s", uvs={"s": [0, 0, 16, 16]}))
    # a parede de dentro (vista pelo furo) e o aro
    cx, cy = 16 - ox, 16 - oy
    if aro:
        for p, q in PERFIL:
            h1, h2 = r_dentro * p, r_dentro * q
            a0, a1 = max(0, cx - h1), min(16, cx + h1)
            b0, b1 = max(0, cy - h2), min(16, cy + h2)
            if a1 > a0 and b1 > b0:
                els.append(el((a0, b0, 3), (a1, b1, 13), "aro_lado", "ewud"))
        v0 = 0 if fila == 1 else 8
        un, us = (8 if col == 0 else 0), (0 if col == 0 else 8)
        a0, b0 = (8 if col == 0 else 0), (0 if fila == 1 else 8)
        els.append(el((a0, b0, 2.99), (a0 + 8, b0 + 8, 3), "aro", "n", uvs={"n": [un, v0, un + 8, v0 + 8]}))
        els.append(el((a0, b0, 13), (a0 + 8, b0 + 8, 13.01), "aro", "s", uvs={"s": [us, v0, us + 8, v0 + 8]}))
    else:
        for (a0, b0, a1, b1, f) in ((cx - 7, cy + 7.6, cx + 7, cy + 8, "d"), (cx - 7, cy - 8, cx + 7, cy - 7.6, "u"),
                                    (cx + 7.6, cy - 7, cx + 8, cy + 7, "w"), (cx - 8, cy - 7, cx - 7.6, cy + 7, "e")):
            ca0, ca1, cb0, cb1 = max(0, a0), min(16, a1), max(0, b0), min(16, b1)
            if ca1 - ca0 > 0.05 and cb1 - cb0 > 0.05:
                els.append(el((ca0, cb0, 1), (ca1, cb1, 15), "dentro", f))
    if fo == 7:
        els.append(el((0, 15.99, 1), (16, 16, 15), "secao", "u"))
    if deitado:
        els = deitar(mover(els, dz=1))
        # a tampa de cima: o meio do circulo no canto do par (o z da fileira da frente cresce para o meio): o v invertido; o aro pelo quadrante
        for e in els:
            f = e["faces"].get("up")
            if f and f["texture"] == "#flanco":
                f["uv"] = [0, 16, 16, 0]
            elif f and f["texture"] == "#aro":
                u0, v0 = (0 if col == 0 else 8), (0 if fila == 0 else 8)
                f["uv"] = [u0, v0, u0 + 8, v0 + 8]
    return els


def porteira(parte):
    """A parte 'parte' (0 a da dobradica, a oeste; 3 a do trinco) da folha da porteira de pe, ao longo de x, no meio do bloco (z 7 a 9): as
    quatro tabuas, os montantes das pontas, a diagonal em degraus e as ferragens."""
    els = []
    for y0 in (1.5, 5.5, 9.5, 13.5):
        els.append(el((0, y0, 7), (16, y0 + 2, 9), "tabua"))
    if parte == 0:
        els += [el((0, 0.5, 6.8), (2, 16, 9.2), "tabua"), el((-5, 2.5, 7.4), (1, 4, 8.6), "ferro"), el((-5, 12.5, 7.4), (1, 14, 8.6), "ferro")]
    if parte == 3:
        els += [el((14, 0.5, 6.8), (16, 16, 9.2), "tabua"), el((15, 8, 6.4), (17.5, 9.5, 9.6), "ferro")]
    if parte == 2:
        els.append(el((14, 0.5, 6.8), (16, 15.5, 9.2), "tabua"))
    # a diagonal: do pe da dobradica (x 2, y 1.5) ao alto do trinco (x 62, y 15.5), em degraus de 4 px, na face de tras
    for k in range(16):
        x = 2 + k * 3.75
        y = 1.5 + 14 * (x - 2) / 60
        if 16 * parte <= x < 16 * parte + 16:
            lx = x - 16 * parte
            els.append(el((lx, y - 0.5, 9), (min(16, lx + 4), y + 1.5, 9.8), "tabua"))
    return els


def latao(cx, cz, tex):
    """O latao de leite de 6 px: o corpo, o ombro, o pescoco, a tampa e as duas alcas."""
    els = cil("y", cx, cz, 3, 0, 7.5, tex) + cil("y", cx, cz, 2.4, 7.5, 8.5, tex) + cil("y", cx, cz, 1.6, 8.5, 9.8, tex)
    els += [tampa("y", cx, cz, 2.0, 9.8, "topo", True), el((cx - 3.6, 6, cz - 0.4), (cx - 3, 8, cz + 0.4), tex), el((cx + 3, 6, cz - 0.4), (cx + 3.6, 8, cz + 0.4), tex)]
    return els


# =========================================================================================================== os nomes e o registro
NOMES = {
    "bobina_de_aco": ("Bobina de Aço", "Steel Coil"),
    "moitao": ("Moitão", "Crane Hook Block"),
    "bomba_centrifuga": ("Bomba Centrífuga", "Centrifugal Pump"),
    "contentor_ibc": ("Contentor IBC", "IBC Tote"),
    "bombona": ("Bombona", "Plastic Drum"),
    "carretel_de_cabo": ("Carretel de Cabo", "Cable Reel"),
    "cadeira_de_plastico": ("Cadeira de Plástico", "Plastic Chair"),
    "placa_de_seguranca": ("Placa de Segurança", "Safety Sign"),
    "tampa_da_canaleta": ("Tampa da Canaleta", "Cable Trench Lid"),
    "toco_de_cabo": ("Toco de Cabo", "Cut Cable Stubs"),
    "chave_seccionadora": ("Chave Seccionadora", "Disconnect Switch"),
    "transformador_de_poste": ("Transformador de Poste", "Pole Transformer"),
    "peneira_vibratoria": ("Peneira Vibratória", "Vibrating Screen"),
    "pneu_gigante": ("Pneu Gigante", "Giant Tire"),
    "mourao": ("Mourão", "Fence Post"),
    "porteira": ("Porteira", "Farm Gate"),
    "latao_de_leite": ("Latão de Leite", "Milk Can"),
}
FERRAMENTA = {"bobina_de_aco": "pickaxe", "moitao": "pickaxe", "bomba_centrifuga": "pickaxe", "tampa_da_canaleta": "pickaxe",
              "chave_seccionadora": "pickaxe", "transformador_de_poste": "pickaxe", "peneira_vibratoria": "pickaxe", "latao_de_leite": "pickaxe",
              "carretel_de_cabo": "axe", "mourao": "axe", "porteira": "axe"}
ESTADOS = {nome: 128 for nome in NOMES}
ESTADOS["placa_de_seguranca"] = 384


def gerar(g):
    """Tudo da frente 3O (chamado pelo gera_energia depois dos blocos de antes)."""
    global G
    G = g
    texturas()
    modelos()
    g.NOMES.update(NOMES)
    g.FERRAMENTA.update(FERRAMENTA)
    g.ESTADOS.update(ESTADOS)
