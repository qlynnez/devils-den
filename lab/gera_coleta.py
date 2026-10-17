# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA COLETA DO LIXO (a atualização de variação, a frente 1L, 17/10/2026; mod Ruinas; proposta do agente): as texturas
16 x 16 (por código), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us, pelo setdefault) e a tag da
picareta de:
- as três LIXEIRAS de metal na frente das casas (o pedido do dono: "como as do Brasil mesmo, que são estruturas metálicas na frente das
  casas"): a SUSPENSA (o cesto aramado redondo no poste), a DE GRADE (o cesto retangular de grade no poste) e a COM TAMPA (a caixa de grade
  com a tampa de chapa, em dois pés); cada uma nos estados inteira, torta (o poste dobrado 22,5 graus), caída (o cesto no chão, junto do
  toco) e só o poste; a ferrugem 1 a 3 em ponto, linha e escorrido (a lição da pele de onça); cheia (a sacola dentro);
- a CAÇAMBA verde do comércio (o contêiner plástico de 1.000 L, as quatro rodinhas, a tampa): inteira, gasta (o verde desbotado, a tampa
  entreaberta), tombada (deitada de costas, a tampa no chão) e sem a tampa.
Sem palavra, sem logo, sem número. A frente do modelo olha para o NORTE (a rua); o blockstate gira y. Os arquivos de material levam o
prefixo coleta_ (o plano da variação, 2.5: nenhum gerador reescreve um arquivo que já existe).

    python lab/gera_coleta.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
TAGS = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "lixeira_suspensa": ("Lixeira Suspensa", "Hanging Wire Bin"),
    "lixeira_de_grade": ("Lixeira de Grade", "Mesh Basket Bin"),
    "lixeira_com_tampa": ("Lixeira com Tampa", "Lidded Mesh Bin"),
    "cacamba_de_lixo": ("Caçamba de Lixo", "Wheelie Dumpster"),
}
FERRAMENTA = {"lixeira_suspensa": "pickaxe", "lixeira_de_grade": "pickaxe", "lixeira_com_tampa": "pickaxe", "cacamba_de_lixo": "pickaxe"}
ESTADOS_DA_LIXEIRA = ("inteira", "torta", "caida", "so_poste")
ESTADOS_DA_CACAMBA = ("inteira", "gasta", "tombada", "sem_tampa")
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def tex(nome):
    return NS + "block/" + nome


def rng(nome):
    return np.random.default_rng(zlib.crc32(("coleta/" + nome).encode("utf-8")))


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


# ================================================================================================= as texturas
FERRUGEM = np.array((122, 66, 34), float)
FERRUGEM_ESCURA = np.array((84, 46, 26), float)


def enferrujar(t, r, grau, so_onde=None):
    """A ferrugem em PONTO, LINHA e ESCORRIDO (a lição da pele de onça): o grau muda a quantidade, não o tamanho; a mancha nunca é grande."""
    pontos = (3, 7, 13)[grau - 1]
    escorridos = (0, 2, 4)[grau - 1]
    for _ in range(pontos):
        y, x = r.integers(16), r.integers(16)
        if so_onde is not None and not so_onde[y, x]:
            continue
        t[y, x, :3] = (FERRUGEM if r.random() < 0.6 else FERRUGEM_ESCURA) * (0.85 + 0.3 * r.random())
    for _ in range(escorridos):
        x = r.integers(16)
        y0 = r.integers(0, 6)
        for y in range(y0, min(16, y0 + 3 + r.integers(0, 6))):
            if so_onde is not None and not so_onde[y, x]:
                continue
            t[y, x, :3] = t[y, x, :3] * 0.55 + FERRUGEM * 0.45
    # a linha da emenda de baixo (a borda que segura a água)
    if grau >= 2:
        for x in range(16):
            if r.random() < 0.25 * grau and (so_onde is None or so_onde[15, x]):
                t[15, x, :3] = t[15, x, :3] * 0.5 + FERRUGEM_ESCURA * 0.5
    return t


def chapa(cor, nome, grau, grao=8):
    """A chapa pintada (o poste, o aro, a tampa): a cor lisa com o grão e os riscos, e a ferrugem do grau."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    for y in range(16):
        for x in range(16):
            t[y, x, :3] = c + (r.random() - 0.5) * grao
            t[y, x, 3] = 255
    for _ in range(3):
        y, x = r.integers(16), r.integers(16)
        for i in range(r.integers(2, 5)):
            if 0 <= x + i < 16:
                t[y, x + i, :3] = t[y, x + i, :3] * 1.12
    return enferrujar(t, r, grau)


def grade(nome, grau, passo, diagonal=False):
    """A tela (recorte): os arames de 1 px a cada 'passo' (a reta, ou o losango do aramado), o resto vazio (alfa 0)."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    arame = np.array((112, 114, 116), float)
    marca = np.zeros((16, 16), bool)
    for y in range(16):
        for x in range(16):
            if diagonal:
                fio = (x + y) % passo == 0 or (x - y) % passo == 0
            else:
                fio = x % passo == 0 or y % passo == 0
            if y in (0, 15):
                fio = True
            if fio:
                t[y, x, :3] = arame * (0.85 + 0.25 * r.random())
                t[y, x, 3] = 255
                marca[y, x] = True
    return enferrujar(t, r, grau, so_onde=marca)


def sacola(nome):
    """A sacola plástica de dentro: o branco sujo com as dobras cinza (sem marca)."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = 206 + (r.random() - 0.5) * 14
            t[y, x, :3] = (v, v - 4, v - 14)
            t[y, x, 3] = 255
    for _ in range(6):
        y, x = r.integers(16), r.integers(16)
        for i in range(r.integers(2, 6)):
            t[(y + i) % 16, (x + i // 2) % 16, :3] *= 0.8
    return t


def plastico(cor, nome, gasto):
    """O plástico verde da caçamba: as nervuras de reforço na vertical, o grão; o gasto desbotado, riscado e amassado."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    for y in range(16):
        for x in range(16):
            v = c + (r.random() - 0.5) * 7
            if x % 5 == 0:
                v = v * 0.84
            t[y, x, :3] = v
            t[y, x, 3] = 255
    if gasto:
        for _ in range(7):
            y, x = r.integers(16), r.integers(16)
            for i in range(r.integers(2, 6)):
                if 0 <= x + i < 16:
                    t[y, x + i, :3] = t[y, x + i, :3] * 0.6 + np.array((150, 150, 132)) * 0.4
        for _ in range(3):
            y, x = r.integers(2, 14), r.integers(2, 14)
            t[y:y + 2, x:x + 3, :3] *= 0.78
        for y in range(12, 16):
            for x in range(16):
                if r.random() < 0.35:
                    t[y, x, :3] = t[y, x, :3] * 0.6 + np.array((110, 96, 74)) * 0.4
    return t


def texturas():
    for g in (1, 2, 3):
        salvar(chapa((134, 136, 138), f"ferro_{g}", g), f"coleta_ferro_{g}")
        salvar(grade(f"grade_{g}", g, 3), f"coleta_grade_{g}")
        salvar(grade(f"arame_{g}", g, 4, diagonal=True), f"coleta_arame_{g}")
        salvar(chapa((70, 92, 70), f"chapa_{g}", g, 6), f"coleta_chapa_{g}")
    salvar(sacola("sacola"), "coleta_sacola")
    salvar(plastico((46, 112, 60), "cacamba", False), "coleta_cacamba")
    salvar(plastico((84, 124, 82), "cacamba_gasta", True), "coleta_cacamba_gasta")
    salvar(plastico((40, 100, 54), "tampa", False), "coleta_tampa")
    salvar(plastico((78, 116, 76), "tampa_gasta", True), "coleta_tampa_gasta")
    r = rng("roda")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = 44 + (r.random() - 0.5) * 8
            t[y, x] = (v, v, v + 2, 255)
    salvar(t, "coleta_roda")
    r = rng("dentro")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = 30 + (r.random() - 0.5) * 8
            t[y, x] = (v + 4, v + 8, v, 255)
            if x in (0, 15) or y in (0, 15):
                t[y, x, :3] = (40, 96, 52)
    salvar(t, "coleta_dentro")


# ================================================================================================= os modelos
def uv_da_face(face, a, b):
    """A UV da face pela conta do jogo (o BlockElement.uvsByFace do 1.20.1, a UV de quando o JSON não diz) e, onde ela sai de 0..16 (a
    peça passa do bloco: o cesto, a sacola e a tampa acima de 16 px), deslocada para dentro sem mudar o tamanho. Fora de 0..16 o jogo lê a
    textura VIZINHA no atlas (o TextureAtlasSprite.getU estica a conta para fora do desenho): o pedaço de cima do cesto e da caçamba saía
    com os pixels de outro bloco. A prévia sem "uv" estica a textura inteira na face e não mostrava (a revisão da frente 1L, 17/10/2026)."""
    if face == "down":
        u = [a[0], 16 - b[2], b[0], 16 - a[2]]
    elif face == "up":
        u = [a[0], a[2], b[0], b[2]]
    elif face == "north":
        u = [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]]
    elif face == "south":
        u = [a[0], 16 - b[1], b[0], 16 - a[1]]
    elif face == "west":
        u = [a[2], 16 - b[1], b[2], 16 - a[1]]
    else:
        u = [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]]
    for i in (0, 1):
        lo, hi = u[i], u[i + 2]
        if lo < 0:
            lo, hi = 0, min(16, hi - lo)
        if hi > 16:
            lo, hi = max(0, lo - (hi - 16)), 16
        u[i], u[i + 2] = lo, hi
    return [round(v, 3) for v in u]


def el(de, ate, textura, faces="nsewud", rot=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    a = [round(v, 3) for v in de]
    b = [round(v, 3) for v in ate]
    e = {"from": a, "to": b, "faces": {nomes[f]: {"uv": uv_da_face(nomes[f], a, b), "texture": "#" + textura} for f in faces}}
    if rot:
        e["rotation"] = rot
    return e


def girar(elementos, origem, angulo):
    """Os elementos de pé girados juntos em x (a torta: o poste dobra no pé e o cesto inclina para a rua, o norte)."""
    for e in elementos:
        e["rotation"] = {"origin": list(origem), "axis": "x", "angle": angulo}
    return elementos


def cesto(modelo, cheia, y0):
    """O cesto de pé a partir de y0: o redondo aramado (dois prismas cruzados), o de grade retangular ou a caixa com a tampa de chapa."""
    if modelo == "lixeira_suspensa":
        e = [el((3, y0, 4.5), (13, y0 + 8, 11.5), "cesto", "nsewd"), el((4.5, y0, 3), (11.5, y0 + 8, 13), "cesto", "nsewd"),
             el((7.25, y0 - 1, 7.25), (8.75, y0, 8.75), "ferro")]
        bolsa = (5, y0 + 0.5, 5, 11, y0 + 6, 11)
    elif modelo == "lixeira_de_grade":
        # as bordas de ferro da boca 0,3 px para fora da grade: rentes, as faces de fora ficavam no plano das da grade e piscavam (a lição
        # das duas faces no mesmo plano; a revisão da 1L, 17/10/2026)
        e = [el((2, y0, 4), (14, y0 + 7, 12), "cesto", "nsewd"), el((1.7, y0 + 6.5, 3.7), (14.3, y0 + 7, 4.5), "ferro"),
             el((1.7, y0 + 6.5, 11.5), (14.3, y0 + 7, 12.3), "ferro"), el((7.25, y0 - 1, 7.25), (8.75, y0, 8.75), "ferro")]
        bolsa = (4, y0 + 0.5, 5.5, 12, y0 + 5.5, 10.5)
    else:
        e = [el((2, y0, 4), (14, y0 + 8, 12), "cesto", "nsewd"), el((1.5, y0 + 8, 3.5), (14.5, y0 + 9, 12.5), "chapa"),
             el((2, y0 - 0.5, 4), (14, y0, 12), "ferro", "nsewd")]
        bolsa = (4, y0 + 0.5, 5.5, 12, y0 + 6.5, 10.5)
    if cheia:
        e.append(el(bolsa[:3], bolsa[3:], "sacola"))
    return e


def pes(modelo, ate):
    if modelo == "lixeira_com_tampa":
        return [el((2.5, 0, 7.25), (4, ate, 8.75), "ferro"), el((12, 0, 7.25), (13.5, ate, 8.75), "ferro")]
    return [el((7.25, 0, 7.25), (8.75, ate, 8.75), "ferro")]


def lixeira(modelo, estado, cheia):
    y0 = 11 if modelo == "lixeira_com_tampa" else 13 if modelo == "lixeira_suspensa" else 12
    if estado == "inteira":
        return pes(modelo, y0) + cesto(modelo, cheia, y0)
    if estado == "torta":
        baixo = pes(modelo, 5)
        cima = [el((a["from"][0], 5, a["from"][2]), (a["to"][0], y0, a["to"][2]), "ferro") for a in pes(modelo, y0)]
        return baixo + girar(cima + cesto(modelo, cheia, y0), (8, 5, 8), -22.5)
    if estado == "caida":
        # o toco quebrado e o cesto deitado no chão, para a rua (a boca para o norte); a sacola caída na frente
        e = pes(modelo, 4)
        if modelo == "lixeira_suspensa":
            e += [el((3, 0.5, 0.5), (13, 7.5, 8), "cesto", "sewud"), el((4.5, 0, 0.5), (11.5, 8, 8), "cesto", "sewud")]
        elif modelo == "lixeira_de_grade":
            e += [el((2, 0, 0.5), (14, 7, 7.5), "cesto", "sewud")]
        else:
            e += [el((2, 0, 0.5), (14, 8, 8.5), "cesto", "sewud"), el((1.5, 0, 8.5), (14.5, 1, 15.5), "chapa")]
        if cheia:
            e.append(el((5, 0, 0), (11, 4, 4), "sacola"))
        return e
    # só o poste: o cesto sumiu, o suporte ficou
    e = pes(modelo, 14)
    e.append(el((6.5, 12.5, 6.5), (9.5, 13.5, 9.5), "ferro") if modelo != "lixeira_com_tampa" else el((2.5, 11, 7.25), (13.5, 12, 8.75), "ferro"))
    return e


def cacamba(estado):
    corpo, tampa = ("cacamba_gasta", "tampa_gasta") if estado in ("gasta", "tombada") else ("cacamba", "tampa")
    if estado == "tombada":
        # deitada de costas: as rodinhas para o norte, a boca para o sul, a tampa aberta no chão
        e = [el((1, 0, 1), (15, 12, 15), corpo, "newud"),
             el((1.5, 1, 0), (3.5, 3, 1), "roda"), el((12.5, 1, 0), (14.5, 3, 1), "roda"),
             el((1.5, 9, 0), (3.5, 11, 1), "roda"), el((12.5, 9, 0), (14.5, 11, 1), "roda"),
             el((1.2, 0.5, 14.9), (14.8, 11.5, 15.05), "dentro", "s"), el((1, 0, 15), (15, 1.5, 16), tampa)]
        return e
    e = [el((1.5, 0, 2.5), (3.5, 2, 4.5), "roda"), el((12.5, 0, 2.5), (14.5, 2, 4.5), "roda"),
         el((1.5, 0, 11.5), (3.5, 2, 13.5), "roda"), el((12.5, 0, 11.5), (14.5, 2, 13.5), "roda"),
         el((1, 2, 2), (15, 18, 14), corpo, "nsewd"), el((1.25, 17.9, 2.25), (14.75, 17.95, 13.75), "dentro", "u"),
         el((0.5, 13, 5), (1, 15, 11), corpo), el((15, 13, 5), (15.5, 15, 11), corpo), el((1.5, 15, 1.5), (14.5, 16, 2), corpo)]
    if estado == "inteira":
        e.append(el((0.75, 18, 1.5), (15.25, 19.5, 14.5), tampa))
    elif estado == "gasta":
        e.append(el((0.75, 18, 1.5), (15.25, 19.5, 14.5), tampa, rot={"origin": [8, 18, 14.5], "axis": "x", "angle": 22.5}))
    return e


def modelo_e_ferrugem(nome, elementos, texturas_base):
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block",
                                                              "textures": {"particle": "#ferro", **texturas_base}, "elements": elementos})


def modelos():
    pasta_m = os.path.join(ASSETS, "models", "block")
    for bloco in ("lixeira_suspensa", "lixeira_de_grade", "lixeira_com_tampa"):
        textura_do_cesto = "coleta_arame" if bloco == "lixeira_suspensa" else "coleta_grade"
        variantes = {}
        for estado in ESTADOS_DA_LIXEIRA:
            for cheia in (False, True):
                base = f"{bloco}_{estado}" + ("_cheia" if cheia and estado != "so_poste" else "")
                if not (cheia and estado == "so_poste"):
                    escrever(pasta_m, base, {"parent": "minecraft:block/block", "textures": {"particle": "#ferro"},
                                             "elements": lixeira(bloco, estado, cheia)})
                for g in (1, 2, 3):
                    filho = f"{base}_f{g}"
                    if not (cheia and estado == "so_poste"):
                        escrever(pasta_m, filho, {"parent": NS + "block/" + base, "textures": {
                            "ferro": tex(f"coleta_ferro_{g}"), "cesto": tex(f"{textura_do_cesto}_{g}"), "chapa": tex(f"coleta_chapa_{g}"),
                            "sacola": tex("coleta_sacola"), "particle": tex(f"coleta_ferro_{g}")}})
                    for f, y in FACINGS.items():
                        v = {"model": NS + "block/" + filho}
                        if y:
                            v["y"] = y
                        variantes[f"cheia={'true' if cheia else 'false'},estado={estado},facing={f},ferrugem={g}"] = v
        escrever(os.path.join(ASSETS, "blockstates"), bloco, {"variants": variantes})
        escrever(os.path.join(ASSETS, "models", "item"), bloco, {"parent": NS + f"block/{bloco}_inteira_f1"})
        loot(bloco)
    variantes = {}
    for estado in ESTADOS_DA_CACAMBA:
        nome = f"cacamba_de_lixo_{estado}"
        escrever(pasta_m, nome, {"parent": "minecraft:block/block", "textures": {
            "particle": tex("coleta_cacamba"), "cacamba": tex("coleta_cacamba"), "cacamba_gasta": tex("coleta_cacamba_gasta"),
            "tampa": tex("coleta_tampa"), "tampa_gasta": tex("coleta_tampa_gasta"), "roda": tex("coleta_roda"), "dentro": tex("coleta_dentro")},
            "elements": cacamba(estado)})
        for f, y in FACINGS.items():
            v = {"model": NS + "block/" + nome}
            if y:
                v["y"] = y
            variantes[f"estado={estado},facing={f}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), "cacamba_de_lixo", {"variants": variantes})
    escrever(os.path.join(ASSETS, "models", "item"), "cacamba_de_lixo", {"parent": NS + "block/cacamba_de_lixo_inteira"})
    loot("cacamba_de_lixo")


def loot(nome):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    for ferramenta in sorted(set(FERRAMENTA.values())):
        caminho = os.path.join(TAGS, ferramenta + ".json")
        tag = json.load(open(caminho, encoding="utf-8")) if os.path.exists(caminho) else {"replace": False, "values": []}
        for bloco, f in FERRAMENTA.items():
            if f == ferramenta and NS + bloco not in tag["values"]:
                tag["values"].append(NS + bloco)
        with open(caminho, "w", encoding="utf-8", newline="\n") as arq:
            json.dump(tag, arq, indent=2, ensure_ascii=False)
            arq.write("\n")


def conferir():
    erros = []
    esperados = {"lixeira_suspensa": 96, "lixeira_de_grade": 96, "lixeira_com_tampa": 96, "cacamba_de_lixo": 16}
    for nome, n in esperados.items():
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if len(bs["variants"]) != n:
            erros.append(f"{nome}: {len(bs['variants'])} estados, esperava {n}")
        for v in bs["variants"].values():
            nomem = v["model"].split("/")[-1]
            while nomem:
                caminho = os.path.join(ASSETS, "models", "block", nomem + ".json")
                if not os.path.exists(caminho):
                    erros.append(f"{nome}: falta o modelo {nomem}")
                    break
                m = json.load(open(caminho, encoding="utf-8"))
                for t in m.get("textures", {}).values():
                    if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                        erros.append(f"{caminho}: falta a textura {t}")
                # toda face com a UV escrita e dentro de 0..16 (sem ela, o jogo faz a conta pela posição e lê a textura vizinha no atlas)
                for e in m.get("elements", []):
                    for f in e["faces"].values():
                        if "uv" not in f or any(v < 0 or v > 16 for v in f["uv"]):
                            erros.append(f"{nomem}: a face sem UV ou com a UV fora de 0..16")
                pai = m.get("parent", "")
                nomem = pai.split("block/")[1] if pai.startswith(NS) else None
    if erros:
        raise SystemExit("\n".join(sorted(set(erros))[:30]))
    print(f"ok: {len(NOMES)} blocos, {len(ESCRITOS)} arquivos JSON")


if __name__ == "__main__":
    texturas()
    modelos()
    nomes_e_tags()
    conferir()
