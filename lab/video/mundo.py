# -*- coding: utf-8 -*-
"""O IMPORTADOR DO MUNDO para os vídeos (17/10/2026): lê uma área de um mundo salvo do jogo de teste e escreve a malha dela,
bloco a bloco, para o Blender (lab/video/blender_mundo.py). Nada é inventado: cada face vem de um bloco que o mod gerou, com o
modelo e a textura que o jogo usa (lab/video/assets.py) e os veículos com a ficha gravada no mundo (lab/video/veiculos.py).

    python lab/video/mundo.py MUNDO X0 Z0 X1 Z1 [--y0 N] [--y1 N] [--saida PASTA] [--nome NOME] [--sem-veiculos] [--separar ARQ.json]

MUNDO é o nome da pasta em C:\\Users\\pedro\\.devilsden-build\\run\\saves (ou um caminho). A área vai de X0,Z0 (incluído) a
X1,Z1 (excluído), em blocos. Sem --y0, a área começa 6 blocos abaixo do chão mais baixo dela (o subsolo que ninguém vê fica
fora). A saída (o padrão é C:\\Users\\pedro\\.devilsden-build\\video\\mundo\\NOME) tem:
- NOME.npz: os vértices (em blocos, relativos à 'origem'), as faces (quads), a UV no atlas, o material de cada face;
- NOME_atlas.png e NOME_props.png: as texturas dos blocos juntas e as propriedades de cada texel (aspereza, metal, brilho, vidro);
- NOME_veiculos.png e NOME_veiculos_props.png: as texturas compostas dos veículos (a pintura, a cor, os vidros, a ferrugem);
- NOME.json: o resumo (os blocos sem modelo, as contagens, a origem, os veículos e, com o --separar, os grupos: os objetos à
  parte, cada um com o pivô, o eixo e o ângulo de aberto; ver "os objetos separados", abaixo).

A conta: os cubos cheios e opacos escondem a face do vizinho (a do jogo); o modelo com "cullface" some contra o cubo opaco; fora
da área conta como opaco (a borda da área não vira parede). A face guarda a textura original (o atlas tem 1 texel de borda
repetida para o filtro "Closest" do Blender não pegar o vizinho).
"""
import json
import math
import os
import sys
import time

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import assets as A  # noqa: E402
import nbt  # noqa: E402

# ⚑ 17/10/2026 (a regra combinada com a sessão do modpack): a frente de vídeo só usa a pasta DELA, C:\Users\pedro\.devilsden-build-video
# (o jogo de teste do vídeo, os mundos e as saídas); a .devilsden-build é do desenvolvimento (lá os saves teste_* são apagados antes de
# cada rodada). Um mundo de lá só entra copiado para cá.
SAVES = os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "run", "saves")
SAIDA = os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "video", "mundo")

INVISIVEL, CUBO, MODELO, LIQUIDO = 0, 1, 2, 3
# o material de cada face no Blender
MAT_BLOCOS, MAT_LIQUIDO, MAT_VEICULOS = 0, 1, 2
ORDEM_DIRS = ["down", "up", "north", "south", "west", "east"]


def arg(nome, padrao):
    if f"--{nome}" in sys.argv:
        i = sys.argv.index(f"--{nome}")
        if i + 1 < len(sys.argv):
            return sys.argv[i + 1]
    return padrao


def separa_estado(chave):
    if "[" in chave:
        nome, resto = chave.split("[", 1)
        props = dict(p.split("=", 1) for p in resto[:-1].split(","))
        return nome, props
    return chave, {}


# ------------------------------------------------------------------------------------------- a área
def carregar_area(mundo, x0, z0, x1, z1, y0, y1):
    """Os blocos da área (ids na paleta global, [x][y][z]), a paleta e as fichas (block entities) de dentro dela."""
    nx, ny, nz = x1 - x0, y1 - y0, z1 - z0
    ids = np.zeros((nx, ny, nz), np.int32)
    paleta = ["minecraft:air"]
    indice = {"minecraft:air": 0}
    fichas = []
    for cx in range(x0 >> 4, ((x1 - 1) >> 4) + 1):
        for cz in range(z0 >> 4, ((z1 - 1) >> 4) + 1):
            c = mundo.chunk(cx, cz)
            if not c:
                continue
            for be in c.get("block_entities", []):
                if x0 <= be["x"] < x1 and z0 <= be["z"] < z1 and y0 <= be["y"] < y1:
                    fichas.append(be)
            for s in c.get("sections", []):
                bs = s.get("block_states")
                if not bs:
                    continue
                sy = s["Y"] * 16
                if sy + 16 <= y0 or sy >= y1:
                    continue
                mapa = []
                for e in bs["palette"]:
                    k = nbt.nome_do_estado(e)
                    if k not in indice:
                        indice[k] = len(paleta)
                        paleta.append(k)
                    mapa.append(indice[k])
                g = np.array(mapa, np.int32)[nbt.indices_da_secao(bs)].reshape(16, 16, 16).transpose(2, 0, 1)  # [x][y][z]
                bx, bz = cx * 16, cz * 16
                ax0, ax1 = max(x0, bx), min(x1, bx + 16)
                ay0, ay1 = max(y0, sy), min(y1, sy + 16)
                az0, az1 = max(z0, bz), min(z1, bz + 16)
                ids[ax0 - x0:ax1 - x0, ay0 - y0:ay1 - y0, az0 - z0:az1 - z0] = \
                    g[ax0 - bx:ax1 - bx, ay0 - sy:ay1 - sy, az0 - bz:az1 - bz]
    return ids, paleta, fichas


def chao_mais_baixo(mundo, x0, z0, x1, z1):
    """O chão mais baixo da área (o heightmap WORLD_SURFACE dos chunks), para cortar o subsolo."""
    menor = None
    for cx in range(x0 >> 4, ((x1 - 1) >> 4) + 1):
        for cz in range(z0 >> 4, ((z1 - 1) >> 4) + 1):
            c = mundo.chunk(cx, cz)
            if not c or "Heightmaps" not in c or "WORLD_SURFACE" not in c["Heightmaps"]:
                continue
            longs = c["Heightmaps"]["WORLD_SURFACE"].view(np.uint64)
            bits = 9
            por = 64 // bits
            desl = np.arange(por, dtype=np.uint64) * np.uint64(bits)
            v = ((longs[:, None] >> desl[None, :]) & np.uint64(511)).reshape(-1)[:256].astype(int) - 64
            m = int(v.min())
            menor = m if menor is None else min(menor, m)
    return menor if menor is not None else 0


# ------------------------------------------------------------------------------------------- a escolha vetorizada
def escolha_vetor(lista, xs, ys, zs):
    """O índice da variante de cada posição: a escolha do jogo (assets.escolha), em numpy (o estouro do int64 é o do Java)."""
    n = len(xs)
    if len(lista) == 1:
        return np.zeros(n, np.int64)
    with np.errstate(over="ignore"):
        x = xs.astype(np.int64)
        y = ys.astype(np.int64)
        z = zs.astype(np.int64)
        lx = (x * 3129871).astype(np.int32).astype(np.int64)
        l = lx ^ (z * np.int64(116129781)) ^ y
        l = l * l * np.int64(42317861) + l * np.int64(11)
        sem = l >> np.int64(16)
        mult = np.int64(0x5DEECE66D)
        m48 = np.int64((1 << 48) - 1)
        s = (sem ^ mult) & m48
        s = (s * mult + np.int64(0xB)) & m48
        a = (s >> np.int64(16)).astype(np.uint32).view(np.int32).astype(np.int64)
        s = (s * mult + np.int64(0xB)) & m48
        b = (s >> np.int64(16)).astype(np.uint32).view(np.int32).astype(np.int64)
        nl = (a << np.int64(32)) + b
        i32 = nl.astype(np.int32).astype(np.int64)
    pesos = np.array([p for p, _ in lista], np.int64)
    alvo = np.abs(i32) % int(pesos.sum())
    limites = np.cumsum(pesos)
    return np.searchsorted(limites, alvo, side="right")


# ------------------------------------------------------------------------------------------- a malha
class Malha:
    """As faces juntadas: pontas (Q,4,3) em blocos absolutos, uv (Q,4,2) em texels, a chave da textura, o material e o grupo (0 é o
    mundo; desde 21/10/2026, os objetos separados do --separar levam o número deles)."""

    def __init__(self):
        self.pts, self.uv, self.tex, self.mat, self.grp = [], [], [], [], []

    def junta(self, pts, uv, chave_tex, mat, grupo=0):
        n = len(pts)
        if n == 0:
            return
        # ⚑ a ordem das pontas do jogo (a do FaceBakery) dá a normal para DENTRO no Blender (conferido na face de cima: o produto
        # vetorial aponta para baixo); invertida, a normal fica para fora, como a dos veículos (o ModelPart.Cube já sai para fora)
        inv = [0, 3, 2, 1]
        self.pts.append(np.asarray(pts, np.float32).reshape(n, 4, 3)[:, inv])
        self.uv.append(np.asarray(uv, np.float32).reshape(n, 4, 2)[:, inv])
        self.tex.append(np.full(n, chave_tex, np.int32))
        self.mat.append(np.full(n, mat, np.int8))
        self.grp.append(np.full(n, grupo, np.int16))

    def arrays(self):
        if not self.pts:
            return (np.zeros((0, 4, 3), np.float32), np.zeros((0, 4, 2), np.float32), np.zeros(0, np.int32), np.zeros(0, np.int8),
                    np.zeros(0, np.int16))
        return (np.concatenate(self.pts), np.concatenate(self.uv), np.concatenate(self.tex), np.concatenate(self.mat),
                np.concatenate(self.grp))


class Texturas:
    """As texturas usadas (com a tinta, se a face tem tintindex): cada chave vira um ladrilho do atlas."""

    def __init__(self, assets):
        self.assets = assets
        self.chaves = {}
        self.imagens = []
        self.nomes = []

    def chave(self, ref, tinta=None):
        k = (ref, tinta)
        if k not in self.chaves:
            im = self.assets.textura(ref)
            if im is None:
                im = np.zeros((16, 16, 4), np.uint8)
                im[..., 0] = 255
                im[..., 2] = 255
                im[..., 3] = 255
            if tinta is not None:
                im = im.copy()
                im[..., :3] = (im[..., :3].astype(np.float32) * np.array(tinta, np.float32) / 255.0).astype(np.uint8)
            self.chaves[k] = len(self.imagens)
            self.imagens.append(im)
            self.nomes.append(ref)
        return self.chaves[k]


def montar_malha(assets, ids, paleta, x0, y0, z0, texs, log):
    nx, ny, nz = ids.shape
    tipo = np.zeros(len(paleta), np.int8)
    opaco = np.zeros(len(paleta), bool)
    desenhos = {}      # id -> (lista ponderada, [faces de cada variante]) para cubos e modelos
    liquido = {}       # id -> (textura, cor, nivel)
    sem_modelo = {}
    for p, chave in enumerate(paleta):
        nome, props = separa_estado(chave)
        if nome in A.INVISIVEIS:
            continue
        if nome in A.LIQUIDOS:
            tipo[p] = LIQUIDO
            ref, cor = A.LIQUIDOS[nome]
            liquido[p] = (ref, cor, int(props.get("level", 0)), nome)
            continue
        partes = assets.opcoes(nome, props)
        if not partes:
            sem_modelo[chave] = 0
            continue
        if len(partes) == 1:
            lista = partes[0]
            faces = [A.faces_da_variante(assets, v) for _, v in lista]
        else:
            # o multipart (as cercas, os painéis): as partes somadas, cada uma com a primeira variante da lista
            lista = [(1, None)]
            faces = [[f for parte in partes for f in A.faces_da_variante(assets, parte[0][1])]]
        if not any(faces):
            sem_modelo[chave] = 0
            continue
        cheio = all(A.eh_cubo_cheio(assets, f) for f in faces)
        tipo[p] = CUBO if cheio else MODELO
        opaco[p] = cheio
        desenhos[p] = (lista, faces, nome)

    # as posições de cada id (sem o ar), de uma vez
    plano = ids.reshape(-1)
    nz_idx = np.flatnonzero(tipo[plano] != INVISIVEL)
    vals = plano[nz_idx]
    ordem = np.argsort(vals, kind="stable")
    nz_idx, vals = nz_idx[ordem], vals[ordem]
    inicios = np.searchsorted(vals, np.arange(len(paleta)), side="left")
    fins = np.searchsorted(vals, np.arange(len(paleta)), side="right")

    def vizinho_opaco(xs, ys, zs, d):
        dx, dy, dz = A.DIRS[d]
        vx, vy, vz = xs + dx, ys + dy, zs + dz
        dentro = (vx >= 0) & (vx < nx) & (vy >= 0) & (vy < ny) & (vz >= 0) & (vz < nz)
        r = np.ones(len(xs), bool)          # fora da área conta como opaco
        r[dentro] = opaco[ids[vx[dentro], vy[dentro], vz[dentro]]]
        return r

    def vizinho_id(xs, ys, zs, d):
        dx, dy, dz = A.DIRS[d]
        vx, vy, vz = xs + dx, ys + dy, zs + dz
        dentro = (vx >= 0) & (vx < nx) & (vy >= 0) & (vy < ny) & (vz >= 0) & (vz < nz)
        r = np.full(len(xs), -1, np.int64)
        r[dentro] = ids[vx[dentro], vy[dentro], vz[dentro]]
        return r

    malha = Malha()
    contagem = {}
    for p in range(len(paleta)):
        a, b = inicios[p], fins[p]
        if a == b or tipo[p] == INVISIVEL:
            continue
        flat = nz_idx[a:b]
        xs, rest = np.divmod(flat, ny * nz)
        ys, zs = np.divmod(rest, nz)
        contagem[paleta[p]] = int(b - a)
        if tipo[p] == LIQUIDO:
            ref, cor, nivel, nome = liquido[p]
            k = texs.chave(ref, cor)
            cima = vizinho_id(xs, ys, zs, "up")
            mesmo_em_cima = np.isin(cima, [q for q in liquido if liquido[q][3] == nome])
            h = np.where(mesmo_em_cima, 1.0, 8.0 / 9.0 if nivel == 0 else max(1, 8 - (nivel % 8)) / 9.0)
            # o topo (onde não há o mesmo líquido em cima)
            s = ~mesmo_em_cima
            if s.any():
                X, Y, Z, H = xs[s] + x0, ys[s] + y0, zs[s] + z0, h[s]
                pts = np.stack([np.stack([X, Y + H, Z], 1), np.stack([X + 1, Y + H, Z], 1), np.stack([X + 1, Y + H, Z + 1], 1),
                                np.stack([X, Y + H, Z + 1], 1)], 1)
                uv = np.tile(np.array([[0, 0], [16, 0], [16, 16], [0, 16]], np.float32), (len(X), 1, 1))
                malha.junta(pts, uv, k, MAT_LIQUIDO)
            continue
        lista, faces, nome = desenhos[p]
        escolhas = escolha_vetor(lista, xs + x0, ys + y0, zs + z0)
        tinta = None
        for vi, fl in enumerate(faces):
            sel = escolhas == vi
            if not sel.any():
                continue
            X, Y, Z = xs[sel], ys[sel], zs[sel]
            for pts, uv, ref, cull, tint in fl:
                if cull:
                    vis = ~vizinho_opaco(X, Y, Z, cull)
                    if not vis.any():
                        continue
                    Xv, Yv, Zv = X[vis], Y[vis], Z[vis]
                else:
                    Xv, Yv, Zv = X, Y, Z
                tinta = A.tinta_do_bloco(nome) if tint >= 0 else None
                k = texs.chave(ref, tinta)
                base = np.stack([Xv + x0, Yv + y0, Zv + z0], 1).astype(np.float32)
                q = base[:, None, :] + pts[None, :, :].astype(np.float32)
                malha.junta(q, np.tile(uv[None].astype(np.float32), (len(Xv), 1, 1)), k, MAT_BLOCOS)
    if sem_modelo:
        log.append(f"blocos sem modelo (não desenhados): {sorted(sem_modelo)[:40]}")
    return malha, contagem, sem_modelo


# ------------------------------------------------------------------------------------------- o atlas
def empacotar(imagens, borda=1, largura=2048):
    """Prateleiras: cada imagem com 'borda' texels repetidos em volta. Devolve o atlas (RGBA) e (x, y, w, h) de cada uma."""
    ordem = sorted(range(len(imagens)), key=lambda i: -imagens[i].shape[0])
    lugares = [None] * len(imagens)
    x = y = alto = 0
    largura = max(largura, max((im.shape[1] + 2 * borda for im in imagens), default=16))
    for i in ordem:
        h, w = imagens[i].shape[:2]
        W, H = w + 2 * borda, h + 2 * borda
        if x + W > largura:
            x, y, alto = 0, y + alto, 0
        lugares[i] = (x + borda, y + borda, w, h)
        x += W
        alto = max(alto, H)
    altura = y + alto
    altura = 1 << int(np.ceil(np.log2(max(altura, 16))))
    atlas = np.zeros((altura, largura, 4), np.uint8)
    for i, (px, py, w, h) in enumerate(lugares):
        im = imagens[i]
        cheia = np.pad(im, ((borda, borda), (borda, borda), (0, 0)), mode="edge")
        atlas[py - borda:py + h + borda, px - borda:px + w + borda] = cheia
    return atlas, lugares


def props_da_textura(nome, im):
    """As propriedades de cada texel (0 a 255): R aspereza, G metal, B brilho próprio, A vidro. Pelo nome da textura."""
    n = nome.split(":")[-1].lower()
    h, w = im.shape[:2]
    p = np.zeros((h, w, 4), np.uint8)
    rug, met, emi, vid = 0.86, 0.0, 0.0, 0.0
    if any(s in n for s in ("vidro", "glass")):
        rug, vid = 0.06, 1.0
        if any(s in n for s in ("quebrado", "broken", "trincado")):
            # o vidro quebrado: o furo continua furo; só os cacos que sobraram são vidro
            p[..., 0] = int(rug * 255)
            p[..., 3] = np.where(im[..., 3] > 0, 255, 0)
            return p
    elif any(s in n for s in ("chapa", "metal", "ferro", "aco", "iron", "grade", "vergalhao", "viga", "trilho", "conteiner", "tambor",
                              "porta_de_aco", "anvil", "chain", "lantern", "rail")):
        rug, met = 0.42, 0.75
    elif any(s in n for s in ("asfalto",)):
        rug = 0.93
    elif any(s in n for s in ("lava", "magma", "glow", "brasa", "luz_acesa", "lampada_acesa", "sea_lantern", "shroomlight")):
        rug, emi = 0.6, 1.0
    p[..., 0] = int(rug * 255)
    p[..., 1] = int(met * 255)
    p[..., 2] = int(emi * 255)
    p[..., 3] = int(vid * 255)
    return p


def escrever(saida, nome, malha, texs, veiculos, origem, resumo):
    os.makedirs(saida, exist_ok=True)
    pts, uv, tex, mat, grp = malha.arrays()
    atlas, lugares = empacotar(texs.imagens)
    props = np.zeros_like(atlas)
    for i, (px, py, w, h) in enumerate(lugares):
        pr = props_da_textura(texs.nomes[i], texs.imagens[i])
        props[py - 1:py + h + 1, px - 1:px + w + 1] = np.pad(pr, ((1, 1), (1, 1), (0, 0)), mode="edge")
    AH, AW = atlas.shape[:2]
    # a UV no atlas (texels da textura -> 0..1 do atlas, com o v de baixo para cima, como o Blender)
    L = np.array(lugares, np.float32)
    lx, ly, lw, lh = L[tex, 0], L[tex, 1], L[tex, 2], L[tex, 3]
    eps = 0.002
    u = np.clip(uv[..., 0], eps, 16 - eps) / 16.0
    v = np.clip(uv[..., 1], eps, 16 - eps) / 16.0
    au = (lx[:, None] + u * lw[:, None]) / AW
    av = 1.0 - (ly[:, None] + v * lh[:, None]) / AH
    uv_atlas = np.stack([au, av], -1).astype(np.float32)
    # os veículos (as texturas compostas num atlas próprio)
    if veiculos is not None and len(veiculos["pts"]):
        vpts, vuv, vimg, vprops = veiculos["pts"], veiculos["uv"], veiculos["atlas"], veiculos["props"]
        Image.fromarray(vimg).save(os.path.join(saida, f"{nome}_veiculos.png"))
        Image.fromarray(vprops).save(os.path.join(saida, f"{nome}_veiculos_props.png"))
        pts = np.concatenate([pts, vpts.astype(np.float32)])
        uv_atlas = np.concatenate([uv_atlas, vuv.astype(np.float32)])
        mat = np.concatenate([mat, np.full(len(vpts), MAT_VEICULOS, np.int8)])
        grp = np.concatenate([grp, np.asarray(veiculos.get("grupo", np.zeros(len(vpts))), np.int16)])
    # o ladrilho de cada face (64 x 64 blocos, pelo meio da face): no Blender cada ladrilho vira um objeto, e o EEVEE deixa de
    # desenhar o que está fora da câmera (a cidade inteira passa de 8 milhões de faces)
    o = np.array(origem, np.float32)
    meio = pts.mean(axis=1) - o
    lx_ = np.floor(meio[:, 0] / 64).astype(np.int32)
    lz_ = np.floor(meio[:, 2] / 64).astype(np.int32)
    ladrilho = (lx_ * 1000 + lz_).astype(np.int32)
    # os vértices repetidos viram um só (as faces vizinhas dividem as pontas; a UV fica em cada canto da face)
    plano = (pts.reshape(-1, 3) - o)
    chave = np.round(plano * 64).astype(np.int64)
    unicos, inverso = np.unique(chave, axis=0, return_inverse=True)
    verts = unicos.astype(np.float32) / 64.0
    faces = inverso.reshape(-1, 4).astype(np.int32)
    np.savez_compressed(os.path.join(saida, f"{nome}.npz"), verts=verts, faces=faces, uv=uv_atlas.reshape(-1, 2), mat=mat,
                        ladrilho=ladrilho, origem=np.array(origem, np.int64), grupo=grp)
    Image.fromarray(atlas).save(os.path.join(saida, f"{nome}_atlas.png"))
    Image.fromarray(props).save(os.path.join(saida, f"{nome}_props.png"))
    resumo.update({"faces": int(len(faces)), "vertices": int(len(verts)), "atlas": [int(AW), int(AH)], "texturas": len(texs.imagens)})
    with open(os.path.join(saida, f"{nome}.json"), "w", encoding="utf-8") as f:
        json.dump(resumo, f, ensure_ascii=False, indent=1)


def mapa(saida, nome, ids, paleta, fichas, x0, y0, z0, texs_assets, escala=3):
    """O mapa visto de cima para planejar as câmeras (sem render): a cor do bloco do topo de cada coluna (a média da textura de
    cima), sombreada pela altura e pelo degrau do vizinho; os veículos em vermelho; a grade de 16 blocos e o norte para cima.
    Escreve NOME_mapa.png e NOME_veiculos.json (a posição, o tipo, a porta aberta, o rumo e a rolagem de cada um)."""
    from PIL import ImageDraw
    nx, ny, nz = ids.shape
    cores = np.zeros((len(paleta), 3), np.float32)
    visivel = np.zeros(len(paleta), bool)
    for p, chave in enumerate(paleta):
        nome_b, props = separa_estado(chave)
        if nome_b in A.INVISIVEIS or nome_b.startswith("devilsden_carros:"):
            continue
        ref = None
        if nome_b in A.LIQUIDOS:
            ref, tinta = A.LIQUIDOS[nome_b]
        else:
            partes = texs_assets.opcoes(nome_b, props)
            if partes:
                fs = A.faces_da_variante(texs_assets, partes[0][0][1])
                cima = [f for f in fs if f[3] == "up"] or fs
                if cima:
                    ref = cima[0][2]
            tinta = None
        if ref is None:
            continue
        t = texs_assets.textura(ref)
        if t is None:
            continue
        a = t[..., 3] > 0
        if not a.any():
            continue
        c = t[..., :3][a].mean(axis=0) / 255.0
        if tinta is not None:
            c = c * np.array(tinta) / 255.0
        cores[p] = c
        visivel[p] = True
    vis = visivel[ids]
    topo = np.where(vis.any(axis=1), ny - 1 - np.argmax(vis[:, ::-1, :], axis=1), 0)       # [x][z]
    idt = ids[np.arange(nx)[:, None], topo, np.arange(nz)[None, :]]
    img = cores[idt]                                                                      # [x][z][3]
    h = topo.astype(np.float32)
    sombra = np.clip(1.0 + 0.06 * (h - np.roll(h, 1, axis=1)) + 0.04 * (h - np.roll(h, 1, axis=0)), 0.6, 1.3)
    luz = 0.75 + 0.25 * (h - h.min()) / max(1.0, h.max() - h.min())
    img = np.clip(img * (sombra * luz)[..., None], 0, 1)
    im = Image.fromarray((img.transpose(1, 0, 2) * 255).astype(np.uint8))                 # linhas = z (norte em cima), colunas = x
    im = im.resize((nx * escala, nz * escala), Image.NEAREST)
    d = ImageDraw.Draw(im)
    for k in range(0, nx, 16):
        d.line([(k * escala, 0), (k * escala, nz * escala)], fill=(255, 255, 255), width=1)
    for k in range(0, nz, 16):
        d.line([(0, k * escala), (nx * escala, k * escala)], fill=(255, 255, 255), width=1)
    lista = []
    for be in fichas:
        if be.get("id") != "devilsden_carros:carro":
            continue
        x, z = be["x"] + be.get("dx", 0.0), be["z"] + be.get("dz", 0.0)
        px, pz = (x - x0) * escala, (z - z0) * escala
        d.ellipse([px - 4, pz - 4, px + 4, pz + 4], fill=(230, 30, 30))
        lista.append({"tipo": be.get("tipo"), "x": round(x, 1), "y": be["y"], "z": round(z, 1), "rumo": round(be.get("rumo", 0.0), 1),
                      "rolagem": round(be.get("rolagem", 0.0), 1), "porta_aberta": be.get("porta_aberta", -1),
                      "porta_faltando": be.get("porta_faltando", -1), "ferrugem": be.get("ferrugem", 0)})
    d.text((6, 6), f"{nome}: x {x0}..{x0 + nx}  z {z0}..{z0 + nz}  (norte em cima; a grade a cada 16 blocos)", fill=(255, 255, 0))
    im.save(os.path.join(saida, f"{nome}_mapa.png"))
    with open(os.path.join(saida, f"{nome}_veiculos.json"), "w", encoding="utf-8") as f:
        json.dump(lista, f, ensure_ascii=False, indent=1)
    alturas = {"min": int(topo.min()) + y0, "max": int(topo.max()) + y0}
    np.save(os.path.join(saida, f"{nome}_altura.npy"), (topo + y0).astype(np.int16))
    return alturas


# ------------------------------------------------------------------------------------------- os objetos separados (21/10/2026)
# O --separar ARQ.json (o Trailer 2: os props que se mexem só no vídeo) tira da malha do mundo o que vai ser animado e o entrega como
# objetos à parte, cada um com o pivô (onde gira), o eixo e o ângulo de "aberto" (no mundo do jogo; o blender_mundo.py põe a origem do
# objeto no pivô). A lista, um item por objeto:
#   {"rotulo": "porta", "carro": [x, y, z], "parte": "porta_esquerda", "fechar": true}   a parte do modelo do veículo (o grupo do .bbmodel)
#        cujo bloco está em (x, y, z); "fechar" tira a porta aberta da ficha (o veículo começa fechado); o giro de aberto é o do jogo
#   {"rotulo": "tampa", "bloco": [x, y, z], "textura": "tampa", "pivo_modelo": [8, 18, 14.5], "eixo_modelo": "x", "angulo": 100}
#        o bloco sai da malha; as faces cuja textura tem o "textura" viram o objeto (sem ele, o bloco inteiro); o pivô e o eixo no
#        espaço do modelo (pixels), girados pelo blockstate
#   {"rotulo": "garrafa", "modelo": "devilsden_decoracao:block/garrafas_de_vidro", "elementos": [0, 1], "sem_giro": true,
#        "em": [x, y, z], "eixo": [0, 0, 1]}   uma peça solta (fora do mundo): os elementos pedidos do modelo, centrada em "em"
#   {"rotulo": "vidro_1", "modelo": "devilsden_ruinas:block/vidraca_trincado_4", "no_bloco": [x, y, z], "y": 90}
#        a peça no lugar de um bloco, girada como o blockstate (o x e o y): os estágios da vidraça no bloco do golpe
EIXOS = {"x": (1.0, 0.0, 0.0), "y": (0.0, 1.0, 0.0), "z": (0.0, 0.0, 1.0)}


def _novo_grupo(grupos, it, **kw):
    grupos.append(dict({"id": len(grupos) + 1, "rotulo": it["rotulo"]}, **kw))
    return len(grupos)


def tirar_blocos(ids, paleta, x0, y0, z0, itens):
    """Os blocos pedidos saem da malha do mundo (viram ar); devolve [(item, chave do estado)]."""
    out = []
    nx, ny, nz = ids.shape
    for it in itens:
        if "bloco" not in it:
            continue
        x, y, z = it["bloco"]
        i, j, k = x - x0, y - y0, z - z0
        if not (0 <= i < nx and 0 <= j < ny and 0 <= k < nz) or ids[i, j, k] == 0:
            print(f"  ⚠ separar: nada em {it['bloco']} ({it['rotulo']})")
            continue
        out.append((it, paleta[int(ids[i, j, k])]))
        ids[i, j, k] = 0
    return out


def juntar_blocos(assets, texs, malha, separados, grupos):
    """Os blocos tirados voltam: as faces do filtro (ou todas) no grupo novo, o resto no mundo (grupo 0)."""
    for it, chave in separados:
        x, y, z = it["bloco"]
        nome, props = separa_estado(chave)
        faces, giro = [], np.eye(3)
        for n, lista in enumerate(assets.opcoes(nome, props)):
            v = A.escolha(lista, x, y, z)
            faces += A.faces_da_variante(assets, v)
            if n == 0:
                giro = A._rot("y", -v.get("y", 0)) @ A._rot("x", -v.get("x", 0))
        base = np.array([x, y, z], float)
        if "pivo_modelo" in it:
            piv = base + (giro @ (np.array(it["pivo_modelo"], float) - 8) + 8) / 16.0
            eixo = giro @ np.array(EIXOS[it.get("eixo_modelo", "x")])
        else:
            piv, eixo = base + np.array([0.5, 0.0, 0.5]), np.array(EIXOS["y"])
        g = _novo_grupo(grupos, it, tipo="bloco", estado=chave, pivo=[float(v) for v in piv], eixo=[float(v) for v in eixo],
                        angulo=math.radians(float(it.get("angulo", 0.0))))
        filtro = it.get("textura")
        for pts, uv, ref, _cull, tint in faces:
            k = texs.chave(ref, A.tinta_do_bloco(nome) if tint >= 0 else None)
            malha.junta((pts + base)[None], uv[None], k, MAT_BLOCOS, g if (not filtro or filtro in ref) else 0)


def juntar_pecas(assets, texs, malha, itens, grupos):
    """As peças soltas: os elementos pedidos de um modelo, centrados no ponto 'em' (o pivô)."""
    for it in itens:
        if "modelo" not in it:
            continue
        m = assets.modelo(it["modelo"])
        sel = [dict(e) for i, e in enumerate(m["elements"] or []) if "elementos" not in it or i in it["elementos"]]
        if it.get("sem_giro"):
            for e in sel:
                e.pop("rotation", None)
        chave = "ddpeca:" + it["rotulo"]
        assets._modelo[chave] = {"textures": m["textures"], "elements": sel}
        faces = A.faces_da_variante(assets, {"model": chave, "x": it.get("x", 0), "y": it.get("y", 0)})
        if not faces:
            print(f"  ⚠ separar: a peça {it['rotulo']} não tem faces")
            continue
        todos = np.concatenate([f[0] for f in faces])
        if "no_bloco" in it:
            # a peça no lugar de um bloco (o x e o y do blockstate giram como no jogo): o estágio da vidraça no bloco dela
            bx, by, bz = it["no_bloco"]
            meio = np.array([-bx, -by, -bz], float)
            em = np.array([0.0, 0.0, 0.0])
            g = _novo_grupo(grupos, it, tipo="peca", modelo=it["modelo"], pivo=[bx + 0.5, by + 0.5, bz + 0.5], eixo=[0.0, 1.0, 0.0],
                            angulo=0.0, tamanho=[1.0, 1.0, 1.0])
            for pts, uv, ref, _cull, _tint in faces:
                malha.junta((pts - meio)[None], uv[None], texs.chave(ref, None), MAT_BLOCOS, g)
            continue
        meio = (todos.min(0) + todos.max(0)) / 2
        em = np.array(it.get("em", [0, 0, 0]), float)
        g = _novo_grupo(grupos, it, tipo="peca", modelo=it["modelo"], pivo=[float(v) for v in em],
                        eixo=[float(v) for v in it.get("eixo", (0, 0, 1))], angulo=0.0,
                        tamanho=[float(v) for v in todos.max(0) - todos.min(0)])
        for pts, uv, ref, _cull, _tint in faces:
            malha.junta((pts - meio + em)[None], uv[None], texs.chave(ref, None), MAT_BLOCOS, g)


def main():
    if len(sys.argv) < 6:
        print(__doc__)
        sys.exit(1)
    t0 = time.time()
    nome_mundo = sys.argv[1]
    x0, z0, x1, z1 = (int(v) for v in sys.argv[2:6])
    pasta = nome_mundo if os.path.isdir(nome_mundo) else os.path.join(SAVES, nome_mundo)
    mundo = nbt.Mundo(pasta)
    y0 = arg("y0", None)
    y0 = int(y0) if y0 is not None else max(-64, chao_mais_baixo(mundo, x0, z0, x1, z1) - 6)
    y1 = int(arg("y1", "320"))
    nome = arg("nome", f"{os.path.basename(pasta)}_{x0}_{z0}")
    saida = arg("saida", os.path.join(SAIDA, nome))
    log = []
    ids, paleta, fichas = carregar_area(mundo, x0, z0, x1, z1, y0, y1)
    t1 = time.time()
    assets = A.Assets()
    texs = Texturas(assets)
    pedido = []
    if arg("separar", None):
        with open(arg("separar", None), encoding="utf-8") as f:
            pedido = json.load(f)
    grupos = []
    separados = tirar_blocos(ids, paleta, x0, y0, z0, pedido)
    malha, contagem, sem_modelo = montar_malha(assets, ids, paleta, x0, y0, z0, texs, log)
    juntar_blocos(assets, texs, malha, separados, grupos)
    juntar_pecas(assets, texs, malha, pedido, grupos)
    t2 = time.time()
    veiculos = None
    n_veic = 0
    if "--sem-veiculos" not in sys.argv:
        import veiculos as V
        carros = [f for f in fichas if f.get("id") == "devilsden_carros:carro"]
        sep_carros = {}
        for it in pedido:
            if "carro" in it:
                s = sep_carros.setdefault(tuple(it["carro"]), {"partes": {}, "fechar": False})
                s["partes"][it["parte"]] = it["rotulo"]
                s["fechar"] = s["fechar"] or bool(it.get("fechar"))
        veiculos = V.montar_todos(carros, separar=sep_carros)
        n_veic = len(carros)
        nums = {}
        for it in pedido:
            if "carro" in it:
                a = veiculos["abre"].get(it["rotulo"])
                if a is None:
                    print(f"  ⚠ separar: a parte {it['parte']} do carro em {it['carro']} não saiu")
                    continue
                nums[it["rotulo"]] = _novo_grupo(grupos, it, tipo="carro", parte=it["parte"], pivo=a["pivo"], eixo=a["eixo"],
                                                 angulo=a["angulo"])
        veiculos["grupo"] = np.array([nums.get(r, 0) if r else 0 for r in veiculos["rotulos"]], np.int16)
    t3 = time.time()
    resumo = {"mundo": pasta, "area": [x0, y0, z0, x1, y1, z1], "origem": [x0, y0, z0], "blocos": len(contagem),
              "sem_modelo": sorted(sem_modelo), "veiculos": n_veic, "grupos": grupos,
              "fichas": sorted({f.get("id") for f in fichas}), "tempos_s": [round(t1 - t0, 1), round(t2 - t1, 1), round(t3 - t2, 1)]}
    escrever(saida, nome, malha, texs, veiculos, (x0, y0, z0), resumo)
    resumo["alturas"] = mapa(saida, nome, ids, paleta, fichas, x0, y0, z0, assets)
    print(f"{nome}: {resumo['faces']} faces, {resumo['vertices']} vértices, {resumo['texturas']} texturas, {n_veic} veículos, "
          f"y {y0}..{y1}, {round(time.time() - t0, 1)} s -> {saida}")
    for linha in log:
        print("  " + linha)


if __name__ == "__main__":
    main()
