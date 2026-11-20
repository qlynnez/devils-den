# -*- coding: utf-8 -*-
"""O LOOT NOS MÓVEIS NO SAVE (a L1 da Alpha jogável, o pacote 1, 20/11/2026): lê as regiões de um mundo salvo (Anvil, 1.20.1), sem o jogo,
e conta os blocos com ficha de cada chunk: os baús e os barris do jogo (a meta é 0), os guardados da decoração com a tabela e sem, a
tabela de cada um (os 25 papel x nível da L0, o cofre fechado, os 14 de antes) e os blocos com ficha por chunk (a mediana, o p99, o
máximo; o alarme acima de 128).

    python lab/conta_loot_moveis.py <pasta do mundo> [--x0 X --z0 Z --x1 X --z1 Z] [--json saida.json]

A pasta do mundo é a do save (a que tem a region/). Sem a caixa, o mundo inteiro que foi gerado. Só lê: nada no save muda.
"""
import argparse
import io
import json
import os
import struct
import sys
import zlib
from collections import Counter

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

BAUS = ("minecraft:chest", "minecraft:trapped_chest", "minecraft:barrel")
GUARDADO = "devilsden_decoracao:guardado"


def nbt(buf, i, t):
    """Um valor NBT do tipo t em buf[i:]: (valor, o índice depois dele)."""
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
        return None, i + 4 + n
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
        return None, i + 4 + 4 * n
    if t == 12:
        n = struct.unpack_from(">i", buf, i)[0]
        return None, i + 4 + 8 * n
    raise ValueError("tipo NBT desconhecido: %d" % t)


def chunks(pasta):
    """Cada chunk salvo das regiões: (cx, cz, a raiz NBT)."""
    region = os.path.join(pasta, "region")
    for nome in sorted(os.listdir(region)):
        if not nome.endswith(".mca"):
            continue
        dados = open(os.path.join(region, nome), "rb").read()
        if len(dados) < 8192:
            continue
        for k in range(1024):
            off = struct.unpack_from(">I", dados, 4 * k)[0]
            setor, _ = off >> 8, off & 0xFF
            if setor == 0:
                continue
            p = setor * 4096
            n = struct.unpack_from(">I", dados, p)[0]
            comp = dados[p + 4]
            corpo = dados[p + 5:p + 4 + n]
            if comp == 2:
                bruto = zlib.decompress(corpo)
            elif comp == 1:
                import gzip
                bruto = gzip.decompress(corpo)
            else:
                continue
            raiz, _ = nbt(bruto, 3 + struct.unpack_from(">H", bruto, 1)[0], 10)
            yield raiz.get("xPos"), raiz.get("zPos"), raiz


def contar(pasta, caixa=None):
    baus = []
    guardados = Counter()
    tabelas = Counter()
    por_chunk = []
    chunks_lidos = 0
    for cx, cz, raiz in chunks(pasta):
        if raiz.get("Status") not in ("minecraft:full", "full"):
            continue
        if caixa and not (caixa[0] <= cx * 16 <= caixa[2] and caixa[1] <= cz * 16 <= caixa[3]):
            continue
        chunks_lidos += 1
        bes = raiz.get("block_entities") or []
        por_chunk.append(len(bes))
        for be in bes:
            i = be.get("id")
            if i in BAUS:
                baus.append((i, be.get("x"), be.get("y"), be.get("z"), be.get("LootTable", "")))
            elif i == GUARDADO:
                t = be.get("LootTable")
                guardados["com tabela" if t else ("com itens" if be.get("Items") else "vazio")] += 1
                if t:
                    tabelas[t] += 1
    por_chunk.sort()

    def q(f):
        return por_chunk[min(len(por_chunk) - 1, int(f * len(por_chunk)))] if por_chunk else 0

    return {
        "chunks": chunks_lidos,
        "baus_do_jogo": len(baus),
        "baus": baus[:50],
        "guardados": dict(guardados),
        "tabelas": dict(sorted(tabelas.items())),
        "fichas_por_chunk": {"mediana": q(0.5), "p99": q(0.99), "maximo": por_chunk[-1] if por_chunk else 0,
                             "acima_de_128": sum(1 for n in por_chunk if n > 128)},
    }


def main():
    a = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    a.add_argument("mundo")
    a.add_argument("--x0", type=int)
    a.add_argument("--z0", type=int)
    a.add_argument("--x1", type=int)
    a.add_argument("--z1", type=int)
    a.add_argument("--json")
    o = a.parse_args()
    caixa = (o.x0, o.z0, o.x1, o.z1) if None not in (o.x0, o.z0, o.x1, o.z1) else None
    r = contar(o.mundo, caixa)
    texto = json.dumps(r, ensure_ascii=False, indent=1)
    if o.json:
        io.open(o.json, "w", encoding="utf-8").write(texto)
    print(texto)


if __name__ == "__main__":
    main()
