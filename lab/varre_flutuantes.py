# -*- coding: utf-8 -*-
"""OS PEDAÇOS SOLTOS DE UM SAVE do Minecraft 1.20.1, sem o jogo (a frente B1 dos ajustes da Alpha, 22/11/2026: o solo que flutua).

Lê as regiões (o formato Anvil) e acha os pedaços de blocos SEM LIGAÇÃO COM O CHÃO pelas 6 faces, acima de Y0. O chão é tudo o que se
liga à camada Y0 (a rocha de baixo). Cada pedaço sai com o tamanho, a caixa, os blocos e o VÃO: em cada coluna do pedaço, quantos blocos
de ar há entre o bloco mais baixo dele e o primeiro bloco cheio embaixo; o vão do pedaço é o da coluna mais alta (o "vão ≥ 20" do escopo
da B1). Nasceu dos scripts do escopo (`escopo.md`, a seção "B1": o leitor de NBT e a varredura por região).

A classe de cada pedaço:
  - arvore:  tem tronco do mod Terra (a árvore morta: os galhos se tocam só pela diagonal, é o desenho dela, não chão solto);
  - obra:    tem bloco de um mod das estruturas (Ruínas, decoração, Carros, criaturas) ou um bloco do jogo que o terreno não põe
             (o tijolo, o concreto, o vidro... das ruínas);
  - terreno: só blocos do chão do mundo (a lama seca, o cascalho, a pedra, a areia queimada, a rocha destruída, o basalto...).

O ACIMA de cada pedaço é o bloco mais baixo dele menos o chão em volta (a mediana do topo do chão num anel de 8 blocos em volta da caixa
dele). A TRAVA (o --zero) conta os pedaços de terreno de duas espécies, e os dois vêm do relevo de ruído (a lição o-factor-baixo-solta-o-chao):
  - ALTO: vão >= VAO (20) e acima >= ACIMA (8): a ilha no céu (a lente de 47 blocos do print do dono: vão 140, acima 120);
  - ILHA: 10 blocos ou mais, vão >= 8 e acima >= 4: a ilha baixa ou a cabeça de pináculo solta (a de 158 blocos do roteiro da B1, em
    (-3364..-3356, 77..88, 1123..1129): vão 17, acima 7). Desde a revisão da junção 30 (22/11/2026: a ILHA passava pela trava).
A tampa fina sobre a ravina e o pedaço dentro de um buraco do chão ficam no nível do chão em volta ou abaixo dele (acima < 4): não são do
relevo e ficam fora da trava. ⚠ A trava vale na área do roteiro `ajuste-b1-flutuantes` (a prova da B1: 0 no DEPOIS). Noutras áreas, as
outras fontes (o degrau do espinho de rocha, a tampa larga da ravina) também disparam: estão na lista do depois da B1.

Só os chunks prontos ("full") contam. O pedaço que encosta num chunk que falta, ou na borda do que foi lido, fica INCERTO e não conta. A
área se lê em ladrilhos de 256 x 256 com uma margem de 64 em volta: o pedaço que cruza a divisa de duas regiões conta inteiro, uma vez
(no ladrilho do seu canto de x e z menores).

    python lab/varre_flutuantes.py SAVE [--caixa X0 Z0 X1 Z1] [--vao 20] [--acima 8] [--y0 30] [--json saida.json] [--zero]

SAVE é a pasta do mundo (a que tem a region/) ou a própria region/. --caixa: só os pedaços com o canto (x e z menores) dentro dela, em
blocos, inclusivo (sem ela, todos os chunks prontos). --vao e --acima: os limites do ALTO. --zero: sai com 1 se houver pedaço de TERRENO
na trava (ALTO ou ILHA): a prova do conserto da B1. Só lê; nada no save muda.
"""
import argparse
import gzip
import json
import os
import struct
import sys
import time
import zlib
from collections import Counter

import numpy as np
from scipy import ndimage

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

YTOP = 320
LADO = 256          # o lado do ladrilho (blocos, múltiplo de 16)
MARGEM = 64         # a margem lida em volta de cada ladrilho (blocos, múltiplo de 16)
# A ILHA da trava (a revisão da junção 30, 22/11/2026): o pedaço de terreno grande com vão médio e o fundo acima do chão em volta. Medido no
# save do dono (37.212 chunks): com o "acima >= 4", ela pega as 11 ilhas do ruído das zonas de factor < 3,5 (a de 158 blocos entre elas) e
# só 4 pedaços das zonas onde o piso não age; sem ele, pegaria 18 destes (as tampas das ravinas e os pedaços de pedra dentro das cavernas).
ILHA_N, ILHA_VAO, ILHA_ACIMA = 10, 8, 4
AR = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
ARVORE = ("devilsden_terra:tronco_morto",)
MODS_DAS_OBRAS = ("devilsden_ruinas:", "devilsden_decoracao:", "devilsden_carros:", "devilsden_criaturas:")
# os blocos que o chão do mundo põe (a regra de superfície e as features do lab/gera_terra.py, os do jogo que ficaram e os do vulcão)
TERRENO = {
    "minecraft:" + b for b in (
        "stone", "cobblestone", "gravel", "sand", "sandstone", "packed_mud", "mud", "dirt", "coarse_dirt", "rooted_dirt",
        "hanging_roots", "basalt", "blackstone", "magma_block", "tuff", "deepslate", "bedrock", "dead_bush", "lava", "fire",
        "bone_block", "glow_lichen", "calcite", "smooth_basalt", "pointed_dripstone", "dripstone_block")
} | {
    "devilsden_terra:" + b for b in (
        "areia_queimada", "rocha_destruida", "escoria_radioativa", "fogo_radioativo", "magma_radioativo", "agua_contaminada",
        "agua_radioativa", "lava_passageira", "respiradouro", "bomba_de_lava")
}


# ------------------------------------------------------------------------------------------------ o NBT e o Anvil
def nbt(buf, i, t):
    """Um valor NBT do tipo t a partir de i; devolve (valor, i depois). Os long arrays (os block_states) viram numpy."""
    if t == 1:
        return struct.unpack_from(">b", buf, i)[0], i + 1
    if t == 2:
        return struct.unpack_from(">h", buf, i)[0], i + 2
    if t == 3:
        return struct.unpack_from(">i", buf, i)[0], i + 4
    if t == 4:
        return struct.unpack_from(">q", buf, i)[0], i + 8
    if t == 5:
        return struct.unpack_from(">f", buf, i)[0], i + 4
    if t == 6:
        return struct.unpack_from(">d", buf, i)[0], i + 8
    if t == 7:
        n = struct.unpack_from(">i", buf, i)[0]
        return bytes(buf[i + 4:i + 4 + n]), i + 4 + n
    if t == 8:
        n = struct.unpack_from(">H", buf, i)[0]
        return buf[i + 2:i + 2 + n].decode("utf-8", "replace"), i + 2 + n
    if t == 9:
        tt = buf[i]
        n = struct.unpack_from(">i", buf, i + 1)[0]
        i += 5
        lista = []
        for _ in range(n):
            v, i = nbt(buf, i, tt)
            lista.append(v)
        return lista, i
    if t == 10:
        d = {}
        while True:
            tt = buf[i]
            i += 1
            if tt == 0:
                return d, i
            n = struct.unpack_from(">H", buf, i)[0]
            nome = buf[i + 2:i + 2 + n].decode("utf-8", "replace")
            i += 2 + n
            d[nome], i = nbt(buf, i, tt)
    if t == 11:
        n = struct.unpack_from(">i", buf, i)[0]
        return np.frombuffer(buf, dtype=">i4", count=n, offset=i + 4).astype(np.int64), i + 4 + 4 * n
    if t == 12:
        n = struct.unpack_from(">i", buf, i)[0]
        return np.frombuffer(buf, dtype=">i8", count=n, offset=i + 4).astype(np.int64), i + 4 + 8 * n
    raise ValueError("tipo NBT desconhecido: %d" % t)


def raiz_de(bruto):
    t = bruto[0]
    n = struct.unpack_from(">H", bruto, 1)[0]
    return nbt(bruto, 3 + n, t)[0]


class Mundo:
    """Os chunks prontos de uma pasta region/, lidos sob demanda: cada um vira ids[y - y0, z, x] (int16, na paleta global)."""

    def __init__(self, pasta, y0):
        self.pasta = pasta
        self.y0 = y0
        self.h = YTOP - y0
        self.paleta = {n: k for k, n in enumerate(AR)}
        self.tabelas = {}        # (rx, rz) -> (os bytes do arquivo, os 1024 deslocamentos)
        self.cache = {}          # (cx, cz) -> ids ou None (o chunk que falta ou não está pronto)

    def regiao(self, rx, rz):
        if (rx, rz) not in self.tabelas:
            caminho = os.path.join(self.pasta, "r.%d.%d.mca" % (rx, rz))
            if not os.path.exists(caminho) or os.path.getsize(caminho) < 8192:
                self.tabelas[(rx, rz)] = None
            else:
                with open(caminho, "rb") as f:
                    dados = f.read()
                self.tabelas[(rx, rz)] = (dados, struct.unpack_from(">1024I", dados, 0))
        return self.tabelas[(rx, rz)]

    def existentes(self):
        """Os chunks que têm dados nas regiões (cx, cz), só pela tabela de cada arquivo (sem ler o NBT)."""
        saida = []
        for nome in sorted(os.listdir(self.pasta)):
            if not (nome.startswith("r.") and nome.endswith(".mca")):
                continue
            rx, rz = [int(v) for v in nome.split(".")[1:3]]
            tab = self.regiao(rx, rz)
            if tab is not None:
                saida += [(rx * 32 + k % 32, rz * 32 + k // 32) for k in range(1024) if tab[1][k] >> 8]
        return saida

    def chunk(self, cx, cz):
        if (cx, cz) in self.cache:
            return self.cache[(cx, cz)]
        self.cache[(cx, cz)] = None
        tab = self.regiao(cx >> 5, cz >> 5)
        if tab is None:
            return None
        dados, offs = tab
        setor = offs[(cx & 31) + (cz & 31) * 32] >> 8
        if setor == 0:
            return None
        p = setor * 4096
        n = struct.unpack_from(">I", dados, p)[0]
        comp = dados[p + 4]
        corpo = dados[p + 5:p + 4 + n]
        if comp == 2:
            bruto = zlib.decompress(corpo)
        elif comp == 1:
            bruto = gzip.decompress(corpo)
        else:
            return None
        raiz = raiz_de(bruto)
        if raiz.get("Status") not in ("minecraft:full", "full"):
            return None
        ids = np.zeros((self.h, 16, 16), dtype=np.int16)
        for sec in raiz.get("sections", []):
            sy = sec["Y"] * 16
            if sy + 16 <= self.y0 or sy >= YTOP:
                continue
            arr = self.secao(sec)
            if arr is None:
                continue
            a, b = max(sy, self.y0), min(sy + 16, YTOP)
            ids[a - self.y0:b - self.y0] = arr[a - sy:b - sy]
        self.cache[(cx, cz)] = ids
        return ids

    def secao(self, sec):
        """A seção 16 x 16 x 16 (y, z, x) em ids da paleta global; None se é toda de ar."""
        bs = sec.get("block_states")
        if not bs:
            return None
        paleta = bs["palette"]
        nomes = np.array([self.paleta.setdefault(p["Name"], len(self.paleta)) for p in paleta], dtype=np.int16)
        if "data" not in bs or len(paleta) == 1:
            return np.full((16, 16, 16), nomes[0], dtype=np.int16)
        data = np.ascontiguousarray(bs["data"], dtype=np.int64).view(np.uint64)
        bits = max(4, int(np.ceil(np.log2(len(paleta)))))
        por_long = 64 // bits
        idx = np.arange(4096)
        vals = ((data[idx // por_long] >> ((idx % por_long) * bits).astype(np.uint64)) & np.uint64((1 << bits) - 1)).astype(np.int64)
        return nomes[np.minimum(vals, len(nomes) - 1)].reshape(16, 16, 16)

    def esquecer_antes_de(self, cx_min):
        """Tira da memória os chunks de x menor (o ladrilho seguinte da mesma fileira não os lê)."""
        for k in [k for k in self.cache if k[0] < cx_min]:
            del self.cache[k]


# ------------------------------------------------------------------------------------------------ a varredura
def classe(blocos):
    if any(b in ARVORE for b in blocos):
        return "arvore"
    if any(b.startswith(MODS_DAS_OBRAS) or b not in TERRENO for b in blocos):
        return "obra"
    return "terreno"


def ladrilho(mundo, x0, z0, lado, caixa):
    """Os pedaços soltos com o canto (x e z menores) em [x0, x0+lado) x [z0, z0+lado), dentro da caixa. Devolve (pedaços, incertos,
    os chunks prontos do miolo)."""
    wx0, wz0 = x0 - MARGEM, z0 - MARGEM
    nc = (lado + 2 * MARGEM) // 16
    ids = np.zeros((mundo.h, nc * 16, nc * 16), dtype=np.int16)
    conhecido = np.zeros((nc, nc), dtype=bool)
    for i in range(nc):
        for j in range(nc):
            c = mundo.chunk((wx0 >> 4) + i, (wz0 >> 4) + j)
            if c is not None:
                ids[:, j * 16:j * 16 + 16, i * 16:i * 16 + 16] = c
                conhecido[j, i] = True
    miolo = {((wx0 >> 4) + i, (wz0 >> 4) + j) for i in range(nc) for j in range(nc) if conhecido[j, i]
             and MARGEM <= i * 16 < MARGEM + lado and MARGEM <= j * 16 < MARGEM + lado}
    if not conhecido.any():
        return [], 0, miolo
    solido = ids > len(AR) - 1        # os ids 0..2 são os ares
    desc = np.repeat(np.repeat(~conhecido, 16, axis=0), 16, axis=1)
    solido[:, desc] = False
    rot, n = ndimage.label(solido)
    if n == 0:
        return [], 0, miolo
    e_chao = np.zeros(n + 1, dtype=bool)
    e_chao[np.unique(rot[0])] = True
    e_chao[0] = False
    incerto = np.zeros(n + 1, dtype=bool)
    for face in (rot[:, 0, :], rot[:, -1, :], rot[:, :, 0], rot[:, :, -1], rot[-1]):
        incerto[np.unique(face)] = True
    viz = ndimage.binary_dilation(desc) & ~desc
    if viz.any():
        incerto[np.unique(rot[:, viz])] = True
    incerto[0] = False
    nomes = {v: k for k, v in mundo.paleta.items()}
    caixas = ndimage.find_objects(rot)
    chao = e_chao[rot]
    topo_chao = np.where(chao.any(axis=0), mundo.h - 1 - np.argmax(chao[::-1], axis=0), -1)   # (z, x), em índice de y
    del chao
    pedacos, incertos = [], 0
    for k in range(1, n + 1):
        if e_chao[k]:
            continue
        sl = caixas[k - 1]
        bx, bz = wx0 + sl[2].start, wz0 + sl[1].start           # o canto de x e z menores
        if not (x0 <= bx < x0 + lado and z0 <= bz < z0 + lado):
            continue
        if caixa and not (caixa[0] <= bx <= caixa[2] and caixa[1] <= bz <= caixa[3]):
            continue
        if incerto[k]:
            incertos += 1
            continue
        sub = rot[sl] == k
        ys, zs, xs = np.nonzero(sub)
        ys, zs, xs = ys + sl[0].start, zs + sl[1].start, xs + sl[2].start
        blocos = Counter()
        for v, c in zip(*np.unique(ids[ys, zs, xs], return_counts=True)):
            blocos[nomes[int(v)]] = int(c)
        baixo = {}
        for y, z, x in zip(ys.tolist(), zs.tolist(), xs.tolist()):
            if (z, x) not in baixo or y < baixo[(z, x)]:
                baixo[(z, x)] = y
        vaos = []
        for (z, x), y in baixo.items():
            embaixo = np.nonzero(solido[:y, z, x])[0]
            vaos.append(int(y - embaixo[-1] - 1) if len(embaixo) else int(y))
        # ACIMA: o bloco mais baixo do pedaço menos o chão em volta (a mediana do topo do chão num anel de 8 blocos em volta da caixa
        # dele): a ilha no céu fica bem acima (o print: ~120); a tampa fina sobre a ravina fica no nível do chão (~0)
        za, zb = max(sl[1].start - 8, 0), min(sl[1].stop + 8, topo_chao.shape[0])
        xa, xb = max(sl[2].start - 8, 0), min(sl[2].stop + 8, topo_chao.shape[1])
        anel = topo_chao[za:zb, xa:xb].copy()
        anel[sl[1].start - za:sl[1].stop - za, sl[2].start - xa:sl[2].stop - xa] = -1
        anel = anel[anel >= 0]
        acima = int(ys.min() - np.median(anel)) if len(anel) else None
        pedacos.append({
            "classe": classe(blocos), "n": int(len(ys)), "acima": acima,
            "x": [int(wx0 + xs.min()), int(wx0 + xs.max())],
            "y": [int(mundo.y0 + ys.min()), int(mundo.y0 + ys.max())],
            "z": [int(wz0 + zs.min()), int(wz0 + zs.max())],
            "vao": max(vaos), "vao_min": min(vaos), "blocos": dict(blocos.most_common()),
        })
    return pedacos, incertos, miolo


def main():
    ap = argparse.ArgumentParser(description="os pedaços soltos (sem ligação com o chão pelas 6 faces) de um save, sem o jogo")
    ap.add_argument("save", help="a pasta do mundo (com a region/) ou a própria region/")
    ap.add_argument("--caixa", nargs=4, type=int, metavar=("X0", "Z0", "X1", "Z1"), help="o recorte, em blocos, inclusivo")
    ap.add_argument("--vao", type=int, default=20, help="o vão mínimo da contagem principal (o padrão, 20, é o do escopo da B1)")
    ap.add_argument("--acima", type=int, default=8, help="o ALTO: o fundo do pedaço a pelo menos isto acima do chão em volta")
    ap.add_argument("--y0", type=int, default=30, help="a camada do chão (a rocha de baixo); só se olha acima dela")
    ap.add_argument("--json", help="escreve todos os pedaços neste arquivo")
    ap.add_argument("--zero", action="store_true",
                    help="sai com 1 se houver pedaço de terreno na trava: ALTO (vão >= VAO e acima >= ACIMA) ou ILHA (10 blocos ou mais, "
                         "vão >= 8 e acima >= 4)")
    a = ap.parse_args()
    pasta = os.path.join(a.save, "region") if os.path.isdir(os.path.join(a.save, "region")) else a.save
    t0 = time.time()
    mundo = Mundo(pasta, a.y0)
    if a.caixa:
        cx0, cz0, cx1, cz1 = a.caixa
        caixa = (min(cx0, cx1), min(cz0, cz1), max(cx0, cx1), max(cz0, cz1))
        x0, z0, x1, z1 = caixa
    else:
        caixa = None
        existentes = mundo.existentes()
        if not existentes:
            print("  nenhum chunk em", pasta)
            return 2
        x0 = min(c[0] for c in existentes) * 16
        z0 = min(c[1] for c in existentes) * 16
        x1 = max(c[0] for c in existentes) * 16 + 15
        z1 = max(c[1] for c in existentes) * 16 + 15
    gx0, gz0 = (x0 // LADO) * LADO, (z0 // LADO) * LADO
    pedacos, incertos, chunks = [], 0, set()
    for tz in range(gz0, z1 + 1, LADO):
        mundo.cache.clear()
        for tx in range(gx0, x1 + 1, LADO):
            p, i, miolo = ladrilho(mundo, tx, tz, LADO, caixa)
            pedacos += p
            incertos += i
            chunks |= {c for c in miolo if caixa is None or (x0 <= c[0] * 16 + 15 and c[0] * 16 <= x1
                                                              and z0 <= c[1] * 16 + 15 and c[1] * 16 <= z1)}
            mundo.esquecer_antes_de((tx + LADO - MARGEM) >> 4)
    print("  o save: %s" % pasta)
    print("  a área: x %d..%d, z %d..%d, y %d..%d; %d chunks prontos nela; %.0f s" % (x0, x1, z0, z1, a.y0, YTOP - 1, len(chunks),
                                                                                    time.time() - t0))
    acima = lambda p: p["acima"] if p["acima"] is not None else -999   # noqa: E731
    alto = lambda p: p["vao"] >= a.vao and acima(p) >= a.acima   # noqa: E731
    ilha = lambda p: p["n"] >= ILHA_N and p["vao"] >= ILHA_VAO and acima(p) >= ILHA_ACIMA   # noqa: E731
    na_trava = lambda p: p["classe"] == "terreno" and (alto(p) or ilha(p))   # noqa: E731
    soma = lambda l: "%d / %d" % (len(l), sum(p["n"] for p in l))   # noqa: E731
    print("  os pedaços soltos (sem ligação com o chão pelas 6 faces), por classe (peças / blocos):")
    print("     %-8s %15s %15s %15s %15s %8s" % ("classe", "todos", "vão >= %d" % a.vao, "ALTOS", "ILHAS", "o topo"))
    for c in ("terreno", "arvore", "obra"):
        todos = [p for p in pedacos if p["classe"] == c]
        altos, ilhas = [p for p in todos if alto(p)], [p for p in todos if ilha(p)]
        print("     %-8s %15s %15s %15s %15s %8s" % (c, soma(todos), soma([p for p in todos if p["vao"] >= a.vao]), soma(altos), soma(ilhas),
                                                   max([p["y"][1] for p in altos + ilhas], default="-")))
    print("  incertos (encostam num chunk que falta ou na borda lida): %d" % incertos)
    print("  (o ACIMA é o fundo do pedaço menos o chão em volta, a mediana do topo do chão num anel de 8 blocos. O ALTO: vão >= %d e" % a.vao)
    print("   acima >= %d, a ilha no céu. A ILHA: %d blocos ou mais, vão >= %d e acima >= %d, a ilha baixa ou a cabeça de pináculo solta." % (
        a.acima, ILHA_N, ILHA_VAO, ILHA_ACIMA))
    print("   A trava (--zero) conta os dois, de terreno; a tampa fina sobre a ravina e o pedaço dentro do buraco ficam fora)")
    trava = [p for p in pedacos if na_trava(p)]
    lista = sorted([p for p in pedacos if p["classe"] == "terreno" and (p["vao"] >= a.vao or ilha(p))],
                   key=lambda p: (not na_trava(p), -p["n"], p["x"][0]))
    print("  na trava: %s de terreno (ALTO ou ILHA)" % soma(trava))
    if lista:
        print("  os pedaços de TERRENO da trava e os com vão >= %d (os da trava primeiro, os maiores antes):" % a.vao)
        for p in lista[:50]:
            print("     %-9s %5d blocos  x %6d..%-6d y %4d..%-4d z %6d..%-6d vão %3d  acima %4s  %s" % (
                "+".join(([] if not alto(p) else ["ALTO"]) + ([] if not ilha(p) else ["ILHA"])), p["n"], p["x"][0], p["x"][1],
                p["y"][0], p["y"][1], p["z"][0], p["z"][1], p["vao"], p["acima"],
                ", ".join("%s %d" % (k.split(":")[1], v) for k, v in list(p["blocos"].items())[:4])))
        if len(lista) > 50:
            print("     ... e mais %d" % (len(lista) - 50))
    if a.json:
        with open(a.json, "w", encoding="utf-8") as f:
            json.dump({"save": pasta, "caixa": [x0, z0, x1, z1], "y0": a.y0, "vao": a.vao, "acima": a.acima,
                       "ilha": [ILHA_N, ILHA_VAO, ILHA_ACIMA], "chunks_prontos": len(chunks), "incertos": incertos,
                       "na_trava": len(trava), "pedacos": pedacos}, f, ensure_ascii=False, indent=1)
    return 1 if a.zero and trava else 0


if __name__ == "__main__":
    sys.exit(main())
