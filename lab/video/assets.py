# -*- coding: utf-8 -*-
"""Os modelos e as texturas dos blocos como o jogo os monta (o 1.20.1), para o importador do mundo (lab/video/mundo.py).

De onde vem cada coisa: o jogo base sai do jar do Minecraft 1.20.1 que o Loom baixou (o cache do Gradle); os mods saem das
pastas de recursos de cada um (mods/<mod>/src/main/resources/assets); o mod vem antes do jar, como no jogo (o Atmosfera troca a
textura da chuva do jogo base).

A conta é a do jogo, a mesma da lab/previa_blocos.py, mais o que o mundo inteiro pede: o blockstate com "variants" e com
"multipart", a herança dos modelos (a cadeia de "parent" até o block/cube do jogo base), a UV que falta (a do BlockElement:
calculada pelo from/to), o "rescale" do elemento girado, a UV travada (uvlock) e a escolha da variante pela posição (o
Mth.getSeed e o LegacyRandomSource do 1.20.1: o mesmo desenho que o jogo mostra naquela posição).

Cada face sai em coordenadas do bloco (0 a 1; x leste, y cima, z sul), com a UV em texels da textura (0 a 16), a textura, a face
que a esconde (cullface, já girada) e o tintindex.
"""
import io
import json
import math
import os
import zipfile

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
JAR = os.path.join(os.path.expanduser("~"), ".gradle", "caches", "fabric-loom", "1.20.1", "minecraft-client.jar")
MODS = ["atmosfera", "carros", "decoracao", "nucleo", "ruinas", "terra"]

DIRS = {"down": (0, -1, 0), "up": (0, 1, 0), "north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}
NOME_DIR = {v: k for k, v in DIRS.items()}

# as quatro pontas de cada face (de cima à esquerda, no sentido do relógio, vistas de fora com a textura em pé): a ordem do
# FaceBakery, a mesma da lab/previa_blocos.py
PONTAS = {
    "north": lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    "south": lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    "west": lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    "east": lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    "up": lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    "down": lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}

# os líquidos (o bloco sem elementos que o jogo desenha pelo FluidRenderer): a textura parada e a cor (o coloredWater do mod Terra)
LIQUIDOS = {
    "minecraft:water": ("minecraft:block/water_still", (0x3F, 0x76, 0xE4)),
    "minecraft:lava": ("minecraft:block/lava_still", None),
    "devilsden_terra:agua_contaminada": ("minecraft:block/water_still", (0x6B, 0x6A, 0x30)),
    "devilsden_terra:agua_radioativa": ("minecraft:block/water_still", (0x58, 0xE0, 0x3C)),
    "devilsden_terra:magma_radioativo": ("devilsden_terra:block/magma_radioativo_still", None),
    "devilsden_terra:lava_passageira": ("minecraft:block/lava_still", None),
}
# os blocos que não se desenham
INVISIVEIS = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:barrier", "minecraft:structure_void",
              "minecraft:light", "minecraft:moving_piston"}
# a cor das faces com tintindex (o bioma do jogo pinta; aqui, a cor de um campo comum)
TINTAS = {"grass": (0x91, 0xBD, 0x59), "foliage": (0x77, 0xAB, 0x2F), "water": (0x3F, 0x76, 0xE4), "spruce": (0x61, 0x99, 0x61),
          "birch": (0x80, 0xA7, 0x55), "redstone": (0xFF, 0x00, 0x00)}


def tinta_do_bloco(nome):
    n = nome.split(":")[-1]
    if "spruce_leaves" in n:
        return TINTAS["spruce"]
    if "birch_leaves" in n:
        return TINTAS["birch"]
    if "leaves" in n or "vine" in n or n in ("lily_pad",):
        return TINTAS["foliage"]
    if "water" in n or "cauldron" in n:
        return TINTAS["water"]
    if "redstone" in n:
        return TINTAS["redstone"]
    return TINTAS["grass"]


class Assets:
    def __init__(self):
        self.jar = zipfile.ZipFile(JAR)
        self.jar_nomes = set(self.jar.namelist())
        self.raizes = [os.path.join(RAIZ, "mods", m, "src", "main", "resources") for m in MODS]
        self._json = {}
        self._tex = {}
        self._modelo = {}
        self._estado = {}

    # ------------------------------------------------------------------ os arquivos
    def _bytes(self, caminho):
        """'assets/<ns>/...': o do mod primeiro, depois o do jar."""
        for r in self.raizes:
            p = os.path.join(r, *caminho.split("/"))
            if os.path.exists(p):
                with open(p, "rb") as f:
                    return f.read()
        if caminho in self.jar_nomes:
            return self.jar.read(caminho)
        return None

    def ler_json(self, caminho):
        if caminho not in self._json:
            b = self._bytes(caminho)
            self._json[caminho] = json.loads(b.decode("utf-8")) if b else None
        return self._json[caminho]

    @staticmethod
    def separa(ref, padrao_ns="minecraft"):
        ref = ref.lstrip("#")
        if ":" in ref:
            ns, p = ref.split(":", 1)
        else:
            ns, p = padrao_ns, ref
        return ns, p

    def textura(self, ref):
        """A textura (RGBA uint8, a primeira imagem da animada) pelo nome 'ns:block/x'; None se não existe."""
        if ref not in self._tex:
            ns, p = self.separa(ref)
            b = self._bytes(f"assets/{ns}/textures/{p}.png")
            if b is None:
                self._tex[ref] = None
            else:
                im = Image.open(io.BytesIO(b)).convert("RGBA")
                w, h = im.size
                if h > w and h % w == 0:
                    im = im.crop((0, 0, w, w))
                self._tex[ref] = np.array(im, np.uint8)
        return self._tex[ref]

    # ------------------------------------------------------------------ os modelos
    def modelo(self, ref):
        """O modelo resolvido: as texturas (do pai para o filho) e os elementos (do primeiro da cadeia que os tem)."""
        ns, p = self.separa(ref)
        chave = f"{ns}:{p}"
        if chave in self._modelo:
            return self._modelo[chave]
        m = self.ler_json(f"assets/{ns}/models/{p}.json")
        if m is None:
            self._modelo[chave] = {"textures": {}, "elements": None}
            return self._modelo[chave]
        texturas, elementos = {}, None
        pai = m.get("parent")
        if pai and not pai.startswith("builtin/"):
            mp = self.modelo(pai if ":" in pai else f"minecraft:{pai}")
            texturas.update(mp["textures"])
            elementos = mp["elements"]
        for k, v in m.get("textures", {}).items():
            texturas[k] = v if v.startswith("#") or ":" in v else f"minecraft:{v}"
        if "elements" in m:
            elementos = m["elements"]
        self._modelo[chave] = {"textures": texturas, "elements": elementos}
        return self._modelo[chave]

    @staticmethod
    def resolver(texturas, ref):
        vistos = 0
        while ref.startswith("#") and vistos < 20:
            ref = texturas.get(ref[1:], "")
            vistos += 1
        return ref or None

    # ------------------------------------------------------------------ o blockstate
    def opcoes(self, nome, props):
        """A lista de 'partes' do estado: cada parte é a lista ponderada de variantes [(peso, {model, x, y, uvlock})]."""
        ns, p = nome.split(":", 1)
        bs = self.ler_json(f"assets/{ns}/blockstates/{p}.json")
        if bs is None:
            return []
        partes = []
        if "variants" in bs:
            achou = False
            for chave, v in bs["variants"].items():
                regra = dict(x.split("=", 1) for x in chave.split(",")) if chave else {}
                if all(props.get(k) == val for k, val in regra.items()):
                    partes.append(_lista(v))
                    achou = True
                    break
            if not achou:
                # ⚑ o mundo gravado ANTES de o bloco ganhar uma propriedade nova (a "variante" da decoração, de 16/10/2026) não a
                # tem: o jogo, ao abrir, dá a ela o valor padrão. Aqui: a primeira chave que casa com o resto (a de valor 0)
                for chave, v in bs["variants"].items():
                    regra = dict(x.split("=", 1) for x in chave.split(",")) if chave else {}
                    if all(props.get(k) == val for k, val in regra.items() if k in props):
                        partes.append(_lista(v))
                        break
        for parte in bs.get("multipart", []):
            if _casa(parte.get("when"), props):
                partes.append(_lista(parte["apply"]))
        return partes


def _lista(v):
    lista = v if isinstance(v, list) else [v]
    return [(int(x.get("weight", 1)), x) for x in lista]


def _casa(quando, props):
    if quando is None:
        return True
    if "OR" in quando:
        return any(_casa(q, props) for q in quando["OR"])
    if "AND" in quando:
        return all(_casa(q, props) for q in quando["AND"])
    for k, v in quando.items():
        if str(props.get(k)) not in str(v).split("|"):
            return False
    return True


# ---------------------------------------------------------------------- a escolha pela posição (o jogo)
_MULT = 0x5DEECE66D
_MASCARA48 = (1 << 48) - 1


def semente(x, y, z):
    """O Mth.getSeed(x, y, z) do 1.20.1 (números do Java, com o estouro de 64 bits)."""
    def i32(v):
        v &= 0xFFFFFFFF
        return v - (1 << 32) if v >= 1 << 31 else v

    def i64(v):
        v &= (1 << 64) - 1
        return v - (1 << 64) if v >= 1 << 63 else v
    lx = i32(x * 3129871)
    l = i64(lx ^ i64(z * 116129781) ^ y)
    l = i64(l * l * 42317861 + l * 11)
    return l >> 16


def _proximo(s, bits):
    s = (s * _MULT + 0xB) & _MASCARA48
    v = s >> (48 - bits)
    if v >= 1 << (bits - 1):
        v -= 1 << bits
    return s, v


def escolha(lista, x, y, z):
    """A variante que o WeightedBakedModel pega na posição: random.setSeed(semente); |(int) nextLong()| % peso total."""
    if len(lista) == 1:
        return lista[0][1]
    total = sum(p for p, _ in lista)
    s = (semente(x, y, z) ^ _MULT) & _MASCARA48
    s, a = _proximo(s, 32)
    s, b = _proximo(s, 32)
    nl = ((a << 32) + b) & ((1 << 64) - 1)
    i32 = nl & 0xFFFFFFFF
    if i32 >= 1 << 31:
        i32 -= 1 << 32
    alvo = abs(i32) % total
    for p, v in lista:
        alvo -= p
        if alvo < 0:
            return v
    return lista[-1][1]


# ---------------------------------------------------------------------- a geometria
def _rot(eixo, graus):
    a = math.radians(graus)
    c, s = math.cos(a), math.sin(a)
    if eixo == "x":
        return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if eixo == "y":
        return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def uv_padrao(face, a, b):
    """A UV que o BlockElement dá à face sem "uv" (pelo from/to), em texels."""
    if face == "down":
        return [a[0], 16 - b[2], b[0], 16 - a[2]]
    if face == "up":
        return [a[0], a[2], b[0], b[2]]
    if face == "north":
        return [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]]
    if face == "south":
        return [a[0], 16 - b[1], b[0], 16 - a[1]]
    if face == "west":
        return [a[2], 16 - b[1], b[2], 16 - a[1]]
    return [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]]


def _uv_do_lugar(direcao, pts):
    """A UV travada (uvlock): a de um cubo cheio, pela posição final das pontas (em pixels)."""
    saida = []
    for x, y, z in pts:
        if direcao == "up":
            saida.append((x, z))
        elif direcao == "down":
            saida.append((x, 16 - z))
        elif direcao == "north":
            saida.append((16 - x, 16 - y))
        elif direcao == "south":
            saida.append((x, 16 - y))
        elif direcao == "west":
            saida.append((z, 16 - y))
        else:
            saida.append((16 - z, 16 - y))
    return saida


def faces_da_variante(assets, v):
    """As faces de uma variante do blockstate: [(pts 4x3 em blocos, uv 4x2 em texels, textura, cullface, tintindex)]."""
    m = assets.modelo(v["model"])
    elementos = m["elements"] or []
    gx, gy = v.get("x", 0), v.get("y", 0)
    giro = _rot("y", -gy) @ _rot("x", -gx)
    meio = np.array([8.0, 8.0, 8.0])
    uvlock = v.get("uvlock", False) and (gx or gy)
    saida = []
    for e in elementos:
        a, b = e["from"], e["to"]
        r = e.get("rotation")
        for nome, f in e.get("faces", {}).items():
            if nome not in PONTAS:
                continue
            tex = assets.resolver(m["textures"], f.get("texture", ""))
            if tex is None:
                continue
            pts = [np.array(p, float) for p in PONTAS[nome](a, b)]
            if r and r.get("angle", 0):
                o = np.array(r["origin"], float)
                R = _rot(r["axis"], r["angle"])
                esc = np.ones(3)
                if r.get("rescale"):
                    k = 1.0 / math.cos(math.radians(abs(r["angle"])))
                    esc = np.array([1.0 if r["axis"] == "x" else k, 1.0 if r["axis"] == "y" else k, 1.0 if r["axis"] == "z" else k])
                pts = [R @ ((p - o) * esc) + o for p in pts]
            pts = [giro @ (p - meio) + meio for p in pts]
            # a direção final da face (para o cullface e para a UV travada)
            n0 = np.array(DIRS[nome], float)
            n1 = giro @ n0
            dfinal = NOME_DIR.get(tuple(int(round(c)) for c in n1), nome)
            if uvlock:
                uvs = _uv_do_lugar(dfinal, pts)
            else:
                u0, v0, u1, v1 = f.get("uv") or uv_padrao(nome, a, b)
                uvs = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
                k = (int(f.get("rotation", 0)) // 90) % 4
                uvs = [uvs[(i - k) % 4] for i in range(4)]
            cull = f.get("cullface")
            if cull:
                cn = giro @ np.array(DIRS[cull], float)
                cull = NOME_DIR.get(tuple(int(round(c)) for c in cn))
            saida.append((np.array(pts) / 16.0, np.array(uvs, float), tex, cull, f.get("tintindex", -1)))
    return saida


def eh_cubo_cheio(assets, faces):
    """O cubo cheio e opaco (esconde a face do vizinho): um elemento de 0 a 16, as seis faces, todas as texturas sem furo."""
    if len(faces) != 6:
        return False
    for pts, _uv, tex, _c, _t in faces:
        lo, hi = pts.min(axis=0), pts.max(axis=0)
        ext = hi - lo
        if np.count_nonzero(ext > 0.999) != 2 or np.count_nonzero(ext < 1e-6) != 1:
            return False
        if lo.min() < -1e-6 or hi.max() > 1 + 1e-6:
            return False
        t = assets.textura(tex)
        if t is None or t[..., 3].min() < 255:
            return False
    return True
