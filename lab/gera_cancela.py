# -*- coding: utf-8 -*-
"""GERA os JSON da sinalizacao da passagem de nivel (o M4A1a; a decisao do dono de 07/10/2026, D5: "A lanca pode ser
desenhada em qualquer angulo, pois fica mais bonita assim"): os blockstates, os modelos de bloco e de item e as
tabelas de loot do pe' da cancela (cancela), do sinal das duas luzes (sinal_da_ferrovia), da cruz da ferrovia
(cruz_da_ferrovia) e das pecas que so' o desenho da cancela usa (peca_da_cancela: a caixa, o contrapeso e os gomos
da lanca, girados em qualquer angulo pelo CancelaRenderer). As texturas saem de lab/gera_texturas.py; a placa de
aviso (placa_passagem) sai de lab/gera_mobiliario.py, com as outras placas.

*** AS CONVENCOES ***
- Os modelos sao desenhados virados para o NORTE (a frente olha para -Z), como no gera_mobiliario.
- O sinal e a cruz giram em 16 passos (a propriedade rotation, o ROTATION_16 do jogo): a frente olha para o rumo
  r x 22,5 (0 sul, 4 oeste, 8 norte, 12 leste: a convencao do letreiro em pe' do jogo e do PoseDaCancela.rotacao16).
  O blockstate so' gira de 90 em 90 (o "y", no sentido do relogio visto de cima); o resto e' o giro dos elementos
  (so' -45/-22,5/22,5/45, e o positivo gira no sentido CONTRARIO ao do relogio: o FaceBakery usa a mao direita em +Y).
  Com k = (r + 8) mod 16 (o giro, a partir do modelo virado para o norte, em passos de 22,5 no sentido do relogio):
  y = 90 x (k div 4) e o elemento gira {0, -22,5, -45} para k mod 4 = 0, 1, 2; com k mod 4 = 3, y + 90 e +22,5.
  O pedaco do mastro nao gira (o cano fica alinhado com o POSTE de cima e de baixo).
- A conferencia do fim (conferir) reprova o estado que nao casa com exatamente uma chave do blockstate, o modelo
  citado que nao existe, a coordenada fora de -16..32, o angulo recusado e, para cada rotation, a frente do modelo
  que nao olha para o rumo r x 22,5 (a conta do giro do elemento e do y do blockstate, feita aqui).

    python lab/gera_cancela.py
"""
import itertools
import json
import math
import os

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
NS = "devilsden_ruinas:"
ESCRITOS = {"blockstates": [], "block": [], "item": [], "loot": []}
ESTADOS_DO_SINAL = ("apagado", "quebrado", "falta_uma")
ESTADOS_DA_CRUZ = ("inteira", "desbotada", "meia")
PARTES = ("caixa", "contrapeso", "lanca", "lanca_desbotada", "ponta", "ponta_desbotada", "partida", "partida_desbotada")
# o giro do elemento de cada familia (k mod 4) e quanto o y do blockstate soma
FAMILIAS = {0: (0, 0), 1: (-22.5, 0), 2: (-45, 0), 3: (22.5, 90)}


def escrever(pasta, nome, obj, tipo):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS[tipo].append(nome)


def modelo(nome, obj):
    escrever(os.path.join(ASSETS, "models", "block"), nome, obj, "block")


def estados(nome, obj):
    escrever(os.path.join(ASSETS, "blockstates"), nome, obj, "blockstates")


def item(nome, obj):
    escrever(os.path.join(ASSETS, "models", "item"), nome, obj, "item")


def loot(nome, entradas):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": entradas,
                                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, "loot")


def tex(nome):
    return NS + "block/" + nome


def face(uv, textura, rotacao=None):
    f = {"uv": uv, "texture": textura}
    if rotacao:
        f["rotation"] = rotacao
    return f


def caixa(de, ate, faces, giro=None):
    e = {"from": de, "to": ate, "faces": faces}
    if giro:
        e["rotation"] = {"origin": giro[0], "axis": giro[1], "angle": giro[2]}
    return e


def cubo(de, ate, textura, sem=()):
    """Uma caixa com as seis faces da mesma textura; o uv de cada face e' o pedaco do bloco que ela cobre (dentro de 0..16)."""
    (x0, y0, z0), (x1, y1, z1) = de, ate

    def c(v):
        return max(0.0, min(16.0, v))

    faces = {"north": face([c(16 - x1), c(16 - y1), c(16 - x0), c(16 - y0)], textura),
             "south": face([c(x0), c(16 - y1), c(x1), c(16 - y0)], textura),
             "west": face([c(z0), c(16 - y1), c(z1), c(16 - y0)], textura),
             "east": face([c(16 - z1), c(16 - y1), c(16 - z0), c(16 - y0)], textura),
             "up": face([c(x0), c(z0), c(x1), c(z1)], textura),
             "down": face([c(x0), c(16 - z1), c(x1), c(16 - z0)], textura)}
    for d in sem:
        faces.pop(d, None)
    for f in faces.values():   # a face fora do bloco (o uv achatado) pega uma tira de 1 pixel
        u0, v0, u1, v1 = f["uv"]
        if u0 == u1:
            f["uv"][2] = min(16, u0 + 1) if u0 < 16 else 16
            f["uv"][0] = f["uv"][2] - 1
        if v0 == v1:
            f["uv"][3] = min(16, v0 + 1) if v0 < 16 else 16
            f["uv"][1] = f["uv"][3] - 1
    return caixa(list(de), list(ate), faces)


def girar(elementos, origem, eixo, angulo):
    if not angulo:
        return elementos
    return [dict(e, rotation={"origin": origem, "axis": eixo, "angle": angulo}) for e in elementos]


def var(m, y=0):
    v = {"model": NS + "block/" + m}
    if y:
        v["y"] = y
    return v


def chave(**props):
    return ",".join(f"{k}={v}" for k, v in sorted(props.items()))


def familia(r):
    """A familia (k mod 4), o giro do elemento e o y do blockstate do ROTATION_16 r."""
    k = (r + 8) % 16
    f = k % 4
    angulo, mais = FAMILIAS[f]
    return f, angulo, (90 * (k // 4) + mais) % 360


# ======================================================================================= o pe' da cancela
def mastro(ate_y=16):
    """O cano de 4 pixels do mastro (a textura do poste)."""
    alto = ate_y
    return caixa([6, 0, 6], [10, ate_y, 10], {**{d: face([6, 16 - alto, 10, 16], "#poste") for d in ("north", "south", "east", "west")},
                                              "up": face([6, 6, 10, 10], "#poste"), "down": face([6, 6, 10, 10], "#poste")})


BASE = cubo([4, 0, 4], [12, 2, 12], "#base")


def pe():
    texturas = {"particle": tex("poste"), "poste": tex("poste"), "base": tex("concreto")}
    modelo("cancela_inteira", {"parent": "minecraft:block/block", "textures": texturas, "elements": [mastro(), BASE]})
    # o toco: o cano partido a 5 pixels, com as lascas tortas em cima
    lascas = [cubo([7, 5, 6], [10, 6.5, 8], "#poste"), cubo([6, 5, 7.5], [8, 7, 10], "#poste")]
    modelo("cancela_toco", {"parent": "minecraft:block/block", "textures": texturas, "elements": [mastro(5), BASE] + lascas})
    estados("cancela", {"variants": {"estado=inteira": var("cancela_inteira"), "estado=toco": var("cancela_toco")}})
    # o item: o pe' com a caixa e um pedaco da lanca (meio bloco, para caber no quadro do inventario), no cubo do eixo
    modelo("cancela_item", {"parent": "minecraft:block/block",
                            "textures": dict(texturas, caixa=tex("caixa_da_cancela"), metal=tex("luminaria"), lanca=tex("lanca")),
                            "elements": [mastro(), BASE] + CAIXA + [lanca_elemento(8, 16, 13.5, 13)]})
    item("cancela", {"parent": NS + "block/cancela_item"})
    # quebrado, o pe' inteiro volta como cancela; o toco, como poste
    loot("cancela", [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": NS + "poste", "conditions": [{"condition": "minecraft:block_state_property",
                                                                         "block": NS + "cancela", "properties": {"estado": "toco"}}]},
        {"type": "minecraft:item", "name": NS + "cancela"}]}])


# ======================================================================================= as pecas do desenho
# a caixa do mecanismo, no quadro do pe' (antes do giro): o corpo em volta do mastro, a tampa e o cubo do eixo, de
# onde a lanca sai (o pivo em x 8, y 14,5, z 13,75: PoseDaCancela.PIVO). O cubo fica ATRAS do mastro (+Z, o lado do
# trilho): a frente (-Z) e' a do sinal e da cruz (o rumo - 90). (07/10/2026, a revisao: na frente, a lanca levantada
# atravessava a caixa de luz do sinal.)
CAIXA = [cubo([3, 10, 4], [13, 18, 12], "#caixa"), cubo([2.5, 18, 3.5], [13.5, 19, 12.5], "#caixa"),
         cubo([7, 13.5, 12], [9, 15.5, 14.5], "#metal")]


def lanca_elemento(x0, x1, y0=7, z0=7.25):
    """Um gomo da lanca de x0 a x1: 2 px de altura e 1,5 de largura; as listras correm ao longo de x (u)."""
    y1 = y0 + 2
    z1 = z0 + 1.5
    return caixa([x0, y0, z0], [x1, y1, z1], {
        "north": face([16 - x1, 7, 16 - x0, 9], "#lanca"), "south": face([x0, 7, x1, 9], "#lanca"),
        "up": face([x0, 7.25, x1, 8.75], "#lanca"), "down": face([x0, 7.25, x1, 8.75], "#lanca"),
        "east": face([7.25, 7, 8.75, 9], "#lanca"), "west": face([7.25, 7, 8.75, 9], "#lanca")})


def pecas():
    base = {"parent": "minecraft:block/block", "ambientocclusion": False}
    modelo("peca_caixa", dict(base, textures={"particle": tex("caixa_da_cancela"), "caixa": tex("caixa_da_cancela"),
                                              "metal": tex("luminaria")}, elements=CAIXA))
    # o contrapeso, no quadro da lanca (o eixo dela em y 8 e z 8; a lanca vai para +x, o contrapeso para -x)
    modelo("peca_contrapeso", dict(base, textures={"particle": tex("concreto"), "metal": tex("luminaria"), "peso": tex("concreto")},
                                   elements=[cubo([-5, 7.25, 7.5], [0, 8.75, 8.5], "#metal"), cubo([-9, 5, 6.5], [-5, 11, 9.5], "#peso")]))
    t = {"particle": tex("lanca"), "lanca": tex("lanca"), "refletor": tex("sinal_lente")}
    modelo("peca_lanca", dict(base, textures=t, elements=[lanca_elemento(0, 16)]))
    # a ponta: o refletor vermelho (3 x 3) no fim; a lanca para antes dele (sem face no mesmo plano)
    refletor = caixa([14.5, 6.5, 6.75], [16, 9.5, 9.25], {"east": face([0, 0, 16, 16], "#refletor"),
                                                          **{d: face([2, 2, 4, 14], "#refletor") for d in ("north", "south", "up", "down", "west")}})
    modelo("peca_ponta", dict(base, textures=t, elements=[lanca_elemento(0, 14.5), refletor]))
    # a ponta partida: as lascas desencontradas do fim
    lascas = [caixa([12, 7, 7.25], [15, 8, 8], {d: face([12, 7, 15, 8], "#lanca") for d in ("north", "south", "up", "down", "east", "west")}),
              caixa([12, 8, 8], [14, 9, 8.75], {d: face([12, 8, 14, 9], "#lanca") for d in ("north", "south", "up", "down", "east", "west")})]
    modelo("peca_partida", dict(base, textures=t, elements=[lanca_elemento(0, 12)] + lascas))
    for p in ("lanca", "ponta", "partida"):
        modelo(f"peca_{p}_desbotada", {"parent": NS + f"block/peca_{p}", "textures": {"particle": tex("lanca_desbotada"),
                                                                                       "lanca": tex("lanca_desbotada")}})
    estados("peca_da_cancela", {"variants": {f"parte={p}": var(f"peca_{p}") for p in PARTES}})


# ======================================================================================= o sinal
def sinal():
    for estado, (f, (angulo, _)) in itertools.product(ESTADOS_DO_SINAL, FAMILIAS.items()):
        caixas = [cubo([-2, 3, 2], [3, 8, 4.5], "#fundo"), cubo([13, 3, 2], [18, 8, 4.5], "#fundo")]
        for c in caixas:
            c["faces"]["north"] = face([0, 0, 16, 16], "#lente")
        palas = [cubo([-2.5, 8, 1], [3.5, 8.5, 4.5], "#fundo"), cubo([12.5, 8, 1], [18.5, 8.5, 4.5], "#fundo")]
        if estado == "falta_uma":
            caixas, palas = caixas[:1], palas[:1]
        girados = [cubo([-2, 8.5, 5], [18, 10, 6], "#fundo"), cubo([-3, 2, 4.5], [4, 9, 5], "#fundo"),
                   cubo([12, 2, 4.5], [19, 9, 5], "#fundo")] + caixas + palas
        lente = "sinal_lente_quebrada" if estado == "quebrado" else "sinal_lente"
        modelo(f"sinal_da_ferrovia_{estado}_{f}", {
            "parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": tex("sinal_fundo"), "poste": tex("poste"), "fundo": tex("sinal_fundo"), "lente": tex(lente)},
            "elements": [mastro()] + girar(girados, [8, 8, 8], "y", angulo)})
    variantes = {}
    for estado, r in itertools.product(ESTADOS_DO_SINAL, range(16)):
        f, _, y = familia(r)
        variantes[chave(estado=estado, rotation=r)] = var(f"sinal_da_ferrovia_{estado}_{f}", y)
    estados("sinal_da_ferrovia", {"variants": variantes})
    item("sinal_da_ferrovia", {"parent": NS + "block/sinal_da_ferrovia_apagado_0"})
    loot("sinal_da_ferrovia", [{"type": "minecraft:item", "name": NS + "sinal_da_ferrovia"}])


# ======================================================================================= a cruz
TEXTURAS_DA_CRUZ = {"inteira": ("cruz_da_ferrovia", "cruz_verso"), "desbotada": ("cruz_desbotada", "cruz_verso"),
                    "meia": ("cruz_meia", "cruz_meia_verso")}


def cruz():
    # a chapa de 20 x 20 px na frente do mastro (z 5,25 a 5,75): a frente com o X, o verso cinza, as bordas pela coluna da textura
    chapa = caixa([-2, 0, 5.25], [18, 20, 5.75], {
        "north": face([0, 0, 16, 16], "#cruz"), "south": face([0, 0, 16, 16], "#verso"),
        "east": face([0, 0, 1, 16], "#cruz"), "west": face([15, 0, 16, 16], "#cruz"),
        "up": face([16, 0, 0, 1], "#cruz"), "down": face([16, 15, 0, 16], "#cruz")})
    for estado, (f, (angulo, _)) in itertools.product(ESTADOS_DA_CRUZ, FAMILIAS.items()):
        frente, verso = TEXTURAS_DA_CRUZ[estado]
        modelo(f"cruz_da_ferrovia_{estado}_{f}", {
            "parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": tex(frente), "poste": tex("poste"), "cruz": tex(frente), "verso": tex(verso)},
            "elements": [mastro(9)] + girar([chapa], [8, 10, 8], "y", angulo)})
    variantes = {}
    for estado, r in itertools.product(ESTADOS_DA_CRUZ, range(16)):
        f, _, y = familia(r)
        variantes[chave(estado=estado, rotation=r)] = var(f"cruz_da_ferrovia_{estado}_{f}", y)
    estados("cruz_da_ferrovia", {"variants": variantes})
    item("cruz_da_ferrovia", {"parent": "minecraft:item/generated", "textures": {"layer0": tex("cruz_da_ferrovia")}})
    loot("cruz_da_ferrovia", [{"type": "minecraft:item", "name": NS + "cruz_da_ferrovia"}])


# ======================================================================================= a conferencia
PROPRIEDADES = {
    "cancela": {"estado": ["inteira", "toco"]},
    "sinal_da_ferrovia": {"estado": list(ESTADOS_DO_SINAL), "rotation": [str(i) for i in range(16)]},
    "cruz_da_ferrovia": {"estado": list(ESTADOS_DA_CRUZ), "rotation": [str(i) for i in range(16)]},
    "peca_da_cancela": {"parte": list(PARTES)},
}


def frente_girada(angulo, y):
    """A frente (o -Z do modelo) depois do giro do elemento (mao direita em +Y: o positivo e' anti-horario visto de
    cima) e do y do blockstate (horario visto de cima): o vetor (x, z) no mundo."""
    a = math.radians(angulo)
    x, z = -math.sin(a), -math.cos(a)                # rotY(a) aplicado em (0, 0, -1)
    b = math.radians(-y)                             # o blockstate gira por rotY(-y)
    return x * math.cos(b) + z * math.sin(b), -x * math.sin(b) + z * math.cos(b)


def conferir():
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_m = os.path.join(ASSETS, "models", "block")
    modelos = {}
    for n in os.listdir(pasta_m):
        modelos[n[:-5]] = json.load(open(os.path.join(pasta_m, n), encoding="utf-8"))
    erros = 0
    for nome, props in PROPRIEDADES.items():
        bs = json.load(open(os.path.join(pasta_bs, nome + ".json"), encoding="utf-8"))["variants"]
        regras = [dict(p.split("=") for p in k.split(",")) for k in bs]
        nomes = list(props)
        for combo in itertools.product(*props.values()):
            estado = dict(zip(nomes, combo))
            quantos = sum(all(estado[k] == v for k, v in r.items()) for r in regras)
            if quantos != 1:
                print("ERRO", nome, estado, "casa com", quantos, "chaves")
                erros += 1
        for v in bs.values():
            for x in (v if isinstance(v, list) else [v]):
                m = x["model"].split("block/")[1]
                if m not in modelos:
                    print("ERRO", nome, "modelo inexistente", m)
                    erros += 1
    for n in ESCRITOS["block"]:
        for e in modelos[n].get("elements", []):
            for c in e["from"] + e["to"]:
                if c < -16 or c > 32:
                    print("ERRO", n, "fora de -16..32", e["from"], e["to"])
                    erros += 1
            if "rotation" in e and e["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                print("ERRO", n, "angulo", e["rotation"]["angle"])
                erros += 1
    # a frente de cada rotation olha para o rumo r x 22,5: (-sen, cos)
    for nome in ("sinal_da_ferrovia", "cruz_da_ferrovia"):
        bs = json.load(open(os.path.join(pasta_bs, nome + ".json"), encoding="utf-8"))["variants"]
        for k, v in bs.items():
            r = int(dict(p.split("=") for p in k.split(","))["rotation"])
            m = modelos[v["model"].split("block/")[1]]
            angulos = {e["rotation"]["angle"] for e in m["elements"] if "rotation" in e} or {0}
            if len(angulos) != 1:
                print("ERRO", nome, k, "elementos girados com angulos diferentes", angulos)
                erros += 1
                continue
            x, z = frente_girada(angulos.pop(), v.get("y", 0))
            ex, ez = -math.sin(math.radians(r * 22.5)), math.cos(math.radians(r * 22.5))
            if abs(x - ex) > 1e-6 or abs(z - ez) > 1e-6:
                print("ERRO", nome, k, "a frente olha para", (round(x, 3), round(z, 3)), "e devia olhar para", (round(ex, 3), round(ez, 3)))
                erros += 1
    print({k: len(v) for k, v in ESCRITOS.items()}, "erros:", erros)
    return erros


if __name__ == "__main__":
    pe()
    pecas()
    sinal()
    cruz()
    raise SystemExit(1 if conferir() else 0)
