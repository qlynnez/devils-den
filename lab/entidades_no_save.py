# -*- coding: utf-8 -*-
"""AS ENTIDADES GRAVADAS NUM SAVE do Minecraft 1.20.1 (a V0 da Alpha jogável, 20/11/2026).

Lê os entities/*.mca (o formato Anvil: a tabela de 4 KB com os setores, cada chunk com o tamanho, a compressão e o NBT) e conta, por id, as
entidades que o jogo GRAVOU no disco. A prova da criatura da noite: ela nunca vai para o disco (o disableSaving()), então nenhum id
devilsden_criaturas:* pode aparecer, nem depois de o chunk dela descarregar com ela dentro.

    python lab/entidades_no_save.py SAVE                  conta todas as entidades gravadas, por id
    python lab/entidades_no_save.py SAVE devilsden_       só as ids que começam com o filtro (sai com 1 se achar alguma)

SAVE é a pasta do mundo (a que tem o level.dat). Só lê; nada escreve.
"""
import glob
import os
import struct
import sys
import zlib
import gzip
from collections import Counter

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass


def nbt(b, i, t):
    """Um valor NBT do tipo t a partir de i; devolve (valor, i depois)."""
    if t == 1:
        return b[i], i + 1
    if t == 2:
        return struct.unpack('>h', b[i:i + 2])[0], i + 2
    if t == 3:
        return struct.unpack('>i', b[i:i + 4])[0], i + 4
    if t == 4:
        return struct.unpack('>q', b[i:i + 8])[0], i + 8
    if t == 5:
        return struct.unpack('>f', b[i:i + 4])[0], i + 4
    if t == 6:
        return struct.unpack('>d', b[i:i + 8])[0], i + 8
    if t == 7:
        n = struct.unpack('>i', b[i:i + 4])[0]
        return b[i + 4:i + 4 + n], i + 4 + n
    if t == 8:
        n = struct.unpack('>H', b[i:i + 2])[0]
        return b[i + 2:i + 2 + n].decode('utf-8', 'replace'), i + 2 + n
    if t == 9:
        et = b[i]
        n = struct.unpack('>i', b[i + 1:i + 5])[0]
        i += 5
        out = []
        for _ in range(n):
            v, i = nbt(b, i, et)
            out.append(v)
        return out, i
    if t == 10:
        out = {}
        while True:
            tt = b[i]
            i += 1
            if tt == 0:
                return out, i
            n = struct.unpack('>H', b[i:i + 2])[0]
            nome = b[i + 2:i + 2 + n].decode('utf-8', 'replace')
            i += 2 + n
            out[nome], i = nbt(b, i, tt)
    if t == 11:
        n = struct.unpack('>i', b[i:i + 4])[0]
        return list(struct.unpack('>%di' % n, b[i + 4:i + 4 + 4 * n])), i + 4 + 4 * n
    if t == 12:
        n = struct.unpack('>i', b[i:i + 4])[0]
        return list(struct.unpack('>%dq' % n, b[i + 4:i + 4 + 8 * n])), i + 4 + 8 * n
    raise ValueError('tipo NBT desconhecido %d' % t)


def chunks(caminho):
    """Os NBT de cada chunk de um arquivo .mca."""
    dados = open(caminho, 'rb').read()
    if len(dados) < 8192:
        return
    for k in range(1024):
        off = int.from_bytes(dados[4 * k:4 * k + 3], 'big')
        setores = dados[4 * k + 3]
        if off == 0 or setores == 0:
            continue
        p = off * 4096
        tam = struct.unpack('>i', dados[p:p + 4])[0]
        comp = dados[p + 4]
        bruto = dados[p + 5:p + 4 + tam]
        if comp == 2:
            bruto = zlib.decompress(bruto)
        elif comp == 1:
            bruto = gzip.decompress(bruto)
        elif comp != 3:
            continue
        if bruto[0] != 10:
            continue
        n = struct.unpack('>H', bruto[1:3])[0]
        raiz, _ = nbt(bruto, 3 + n, 10)
        yield raiz


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    save = sys.argv[1]
    filtro = sys.argv[2] if len(sys.argv) > 2 else ''
    arquivos = sorted(glob.glob(os.path.join(save, 'entities', '*.mca')))
    ids = Counter()
    chunks_lidos = 0
    for a in arquivos:
        for raiz in chunks(a):
            chunks_lidos += 1
            for e in raiz.get('Entities', []):
                ids[e.get('id', '?')] += 1
    achados = {k: v for k, v in ids.items() if k.startswith(filtro)}
    print('%s: %d arquivos entities/*.mca, %d chunks com entidades gravadas, %d entidades' % (save, len(arquivos), chunks_lidos,
                                                                                         sum(ids.values())))
    for k, v in sorted(ids.items()):
        print('  %6d  %s' % (v, k))
    if filtro:
        print('com o filtro "%s": %d entidades' % (filtro, sum(achados.values())))
        sys.exit(1 if achados else 0)


if __name__ == '__main__':
    main()
