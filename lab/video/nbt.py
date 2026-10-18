# -*- coding: utf-8 -*-
"""O leitor dos mundos salvos do Minecraft 1.20.1 (o formato Anvil: os arquivos r.X.Z.mca e o NBT dentro), sem biblioteca de fora.

Feito para os vídeos (17/10/2026): o importador do mundo (lab/video/mundo.py) lê daqui os blocos e as fichas dos veículos de um
mundo do jogo de teste, para o Blender mostrar o que o mod gerou, bloco a bloco.

O formato, conferido nos mundos do jogo de teste: cada região tem 32 x 32 chunks; o cabeçalho tem 1024 entradas de 4 bytes
(o setor de 4 KiB onde começa o chunk e quantos setores ele ocupa); no setor, 4 bytes de tamanho, 1 de compressão (2 = zlib) e o
NBT. O chunk do 1.20.1 traz "sections" (cada uma com "Y", "block_states": a paleta e os longs) e "block_entities".
"""
import os
import struct
import zlib

import numpy as np

# os tipos do NBT
FIM, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTES, TEXTO, LISTA, MAPA, INTS, LONGS = range(13)


class _Leitor:
    def __init__(self, dados):
        self.d = dados
        self.i = 0

    def pega(self, fmt):
        v = struct.unpack_from(fmt, self.d, self.i)
        self.i += struct.calcsize(fmt)
        return v[0]

    def texto(self):
        n = self.pega(">H")
        s = self.d[self.i:self.i + n].decode("utf-8", errors="replace")
        self.i += n
        return s

    def valor(self, tipo):
        if tipo == BYTE:
            return self.pega(">b")
        if tipo == SHORT:
            return self.pega(">h")
        if tipo == INT:
            return self.pega(">i")
        if tipo == LONG:
            return self.pega(">q")
        if tipo == FLOAT:
            return self.pega(">f")
        if tipo == DOUBLE:
            return self.pega(">d")
        if tipo == BYTES:
            n = self.pega(">i")
            v = np.frombuffer(self.d, dtype=np.int8, count=n, offset=self.i).copy()
            self.i += n
            return v
        if tipo == TEXTO:
            return self.texto()
        if tipo == LISTA:
            t = self.pega(">b")
            n = self.pega(">i")
            return [self.valor(t) for _ in range(n)]
        if tipo == MAPA:
            m = {}
            while True:
                t = self.pega(">b")
                if t == FIM:
                    return m
                nome = self.texto()
                m[nome] = self.valor(t)
        if tipo == INTS:
            n = self.pega(">i")
            v = np.frombuffer(self.d, dtype=">i4", count=n, offset=self.i).astype(np.int32)
            self.i += 4 * n
            return v
        if tipo == LONGS:
            n = self.pega(">i")
            v = np.frombuffer(self.d, dtype=">i8", count=n, offset=self.i).astype(np.int64)
            self.i += 8 * n
            return v
        raise ValueError(f"tipo de NBT desconhecido: {tipo}")


def ler_nbt(dados):
    """O NBT sem compressão: a raiz (um MAPA com nome) vira dict."""
    r = _Leitor(dados)
    t = r.pega(">b")
    r.texto()
    return r.valor(t)


class Regiao:
    """Um arquivo r.X.Z.mca: o chunk (cx, cz) do mundo, pelo cabeçalho."""

    def __init__(self, caminho):
        self.caminho = caminho
        with open(caminho, "rb") as f:
            self.dados = f.read()

    def chunk(self, cx, cz):
        if len(self.dados) < 8192:
            return None
        k = 4 * ((cx & 31) + (cz & 31) * 32)
        ent = struct.unpack_from(">I", self.dados, k)[0]
        setor, n = ent >> 8, ent & 255
        if setor == 0 or n == 0:
            return None
        ini = setor * 4096
        tam = struct.unpack_from(">I", self.dados, ini)[0]
        comp = self.dados[ini + 4]
        bruto = self.dados[ini + 5:ini + 4 + tam]
        if comp == 2:
            bruto = zlib.decompress(bruto)
        elif comp == 1:
            import gzip
            bruto = gzip.decompress(bruto)
        elif comp != 3:
            raise ValueError(f"compressão {comp} não tratada em {self.caminho}")
        return ler_nbt(bruto)


class Mundo:
    """O mundo salvo: os chunks pela posição, com o cache das regiões abertas."""

    def __init__(self, pasta):
        self.pasta = pasta
        self._regioes = {}

    def regiao(self, rx, rz):
        if (rx, rz) not in self._regioes:
            p = os.path.join(self.pasta, "region", f"r.{rx}.{rz}.mca")
            self._regioes[(rx, rz)] = Regiao(p) if os.path.exists(p) else None
        return self._regioes[(rx, rz)]

    def chunk(self, cx, cz):
        r = self.regiao(cx >> 5, cz >> 5)
        return r.chunk(cx, cz) if r else None


def indices_da_secao(estados):
    """Os 4096 índices da paleta de uma seção (a ordem do jogo: y, depois z, depois x), pelos longs do 1.20.1 (sem cruzar long)."""
    paleta = estados["palette"]
    if len(paleta) == 1 or "data" not in estados:
        return np.zeros(4096, np.int32)
    bits = max(4, int(np.ceil(np.log2(len(paleta)))))
    por_long = 64 // bits
    longs = estados["data"].view(np.uint64)
    mascara = np.uint64((1 << bits) - 1)
    desloc = (np.arange(por_long, dtype=np.uint64) * np.uint64(bits))
    tudo = ((longs[:, None] >> desloc[None, :]) & mascara).reshape(-1)
    return tudo[:4096].astype(np.int32)


def nome_do_estado(entrada):
    """A chave do estado do bloco: 'minecraft:stone' ou 'minecraft:oak_log[axis=y]' (as propriedades em ordem)."""
    nome = entrada["Name"]
    props = entrada.get("Properties")
    if props:
        return nome + "[" + ",".join(f"{k}={props[k]}" for k in sorted(props)) + "]"
    return nome
