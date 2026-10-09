# -*- coding: utf-8 -*-
"""AJUDA das PEÇAS SOLTAS DOS AVIÕES (M4A2e2, 08/10/2026: as cenas e as peças soltas; o plano do M4A2, 3.1 e 4.3, com a crítica). O
"_" do nome: o gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são os peca_*.py
desta pasta.

O pedido do dono (08/10/2026, docs/design/01-capitulo-1-ambientacao.md, "Os ajustes vistos pelo dono, e o pedido do M4A2"): a
"literal destruição deles, onde as partes ficarão espalhadas pelo ambiente". As seções do avião já são os pedaços grandes (o nariz, os
tonéis, as asas, o motor); estas são as PEÇAS SOLTAS, comuns a todas as famílias (o plano, 3.1): a roda, a perna do trem do corredor
único e o truque de 4 rodas do widebody, a fileira de 3 poltronas, o contêiner de porão, o painel de chapa do casco, a porta (com o
escorregador como acessório) e o escombro do teto do hangar. Cada uma é um veículo do mod Carros (TipoDeCarro, categoria PECA, a ficha
do perfil, como o truque solto do M4A1b), posto pelo Avioes (mods/carros) perto do avião avariado, partido ou destroçado.

*** AS CONVENÇÕES *** (as de lab/gera_carros.py e lab/veiculos/_trem.py)
Pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X, o chão em y = 0, o meio em x = z = 0. As peças encostadas a
FOLGA (0,3 px) umas das outras, ou com a face escondida "nada" (o TrensTest procura as faces pintadas no mesmo plano). Sem palavra,
sem letra, sem número, sem logotipo.

*** A RODA *** (roda): o pneu em degraus (as colunas de z, sem se cobrir: a do meio, a do meio-alto e a de fora), com o DISCO nas
faces do lado (o alfa fora do raio; a borracha do flanco e, no meio, o aro e o cubo pintados): o grupo "rodas" (o pneu cheio, a
ficha com as rodas 0), o grupo "aros" (o pneu MURCHO: a borracha amassada, 1,5 px mais baixa, que o jogo mostra com as rodas 1) e,
sempre, o ARO (a roda sem o pneu: com as rodas 2, só ele, e a peça desce o fundoSemRodas). Os três por dentro uns dos outros, a pelo
menos 0,25 px (as faces dos lados nunca no mesmo plano).

*** O DESGASTE *** (⛑ 08/10/2026, o dono: "Mais fina e menos"; a regra é a do lab/veiculos/_aviao.py, "o desgaste")
A peça é do avião: a ferrugem dela segue a do avião, não a dos carros (as manchas grandes, a "pele de onça"). O pos_pintura troca as
três camadas dos carros pela regra fina: na CHAPA pintada (o painel, a porta, o contêiner, o escombro), a sujeira na linha das bordas,
a ferrugem em pontos nos rebites delas, os pontos soltos e o pó no que olha para cima; no AÇO (a perna, o aro, o truque), os pontos em
grupinhos; a borracha, a lona e o tecido não enferrujam. E as camadas dos aviões: a 4, o DESTROÇO (a corrosão pesada em manchas, em
tons de cinza e em meia resolução: o <tipo>_ferrugem_4.png), e a 5, a FULIGEM do QUEIMADO (no que olha para cima, em tons de cinza e
em um quarto: o <tipo>_ferrugem_5.png), que o CarroRenderer tinge (PinturasDeAviao.camada e tinta valem para qualquer tipo que tenha
os PNG). Proposta do agente; a palavra final é a foto no jogo.
"""
import math
import os
import sys
import zlib

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)

# ⚠ as constantes vêm ANTES do import do gerador (o aviso do _trem.py: o gerador, rodando como script, lê esta pasta de novo durante o
# import)
FOLGA = 0.3
# a fuligem do queimado das peças: a densidade a partir da qual o ponto tem fuligem, e o mínimo de texels com ela no bloco de 4 x 4
LIMIAR_DA_FULIGEM = 0.36
MINIMO_DA_FULIGEM = 12
# o limiar do destroço (o ruído acima dele vira mancha; o aço come mais)
LIMIAR_DO_DESTROCO = 0.56
# a chance de ferrugem nos texels da borda (os rebites da chapa) e dos pontos soltos, por camada (pouca, média, muita): a regra fina do
# avião (lab/veiculos/_aviao.py, GRAUS), um pouco mais na peça solta (que ficou no tempo, longe do avião)
REBITE = (0.03, 0.07, 0.13)
PINTA = (0.002, 0.005, 0.012)
BORDA_SUJA = (0.25, 0.42, 0.62)
POEIRA = (0.015, 0.03, 0.05)
ACO = (0.06, 0.12, 0.20)

import gera_carros as gc  # noqa: E402
import _aviao as av  # noqa: E402


def preparar(m):
    """As chaves de toda peça solta: a textura do múltiplo de 16, um PNG de detalhes (sem vidro), sem os amassados (a destruição é a
    da cena: a peça solta já é o pedaço), o desgaste do avião (pos_pintura)."""
    m.altura_livre = True
    m.corte_local = True
    m.cortes_da_ponta = False
    m.detalhe_unico = True
    m.amassa = False
    m.permitidas = {"frente": ("normal",), "traseira": ("normal",), "teto": ("normal",), "lado_e": ("normal",), "lado_d": ("normal",)}
    m.pos_pintura = pos_pintura
    return m


def cubo(m, nome, de, ate, material, faces=None, grupo="carro", uv=None, **marcas):
    """Um cubo (o gc.Modelo.cubo), com a chave de textura 'uv' (as peças iguais dividem a caixa de UV) e as marcas da arte (o disco
    da roda)."""
    m.cubo(nome, de, ate, material, faces, grupo, None)
    c = m.cubos[-1]
    if uv:
        c["uv_chave"] = uv
    c.update(marcas)
    return c


def grupos_do_carro(m):
    """Os grupos que o jogo procura nos carros (as portas, o porta-malas, as rodas, os aros) e a peça não tem."""
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")


# ================================================================================================================= a roda


def _colunas_do_pneu(r, f1=0.5, f2=0.833):
    """As colunas do pneu de raio r (px), de dentro para fora: (a meia largura em z de onde ela começa, onde acaba, a meia altura em
    y). O meio cheio, o meio-alto e a de fora (a altura do círculo na beira de dentro de cada uma); f1 e f2, onde cada coluna acaba
    (as frações do raio: o pneu, o murcho e o aro com frações diferentes, para as faces de um nunca caírem no plano das do outro)."""
    a1 = round(r * f1 * 2) / 2
    a2 = round(r * f2 * 2) / 2
    b2 = round(math.sqrt(r * r - a1 * a1) * 2) / 2
    b3 = round(math.sqrt(r * r - a2 * a2) * 2) / 2
    return ((0.0, a1, r), (a1, a2, b2), (a2, r, b3))


def roda(m, nome, xc, yc, zc, r, largura, chave, pneu=True):
    """Uma RODA de avião de pé (o eixo em x): o pneu cheio (grupo "rodas"), o murcho (grupo "aros") e o aro (sempre, na base), com o
    disco pintado nas faces do lado (o pos_pintura). 'chave': as rodas iguais dividem a caixa de UV. O fundo do aro fica a r - raio do
    aro do chão (o fundoSemRodas da peça)."""
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    x0, x1 = xc - largura / 2, xc + largura / 2
    # o pneu cheio: as colunas do meio para fora, sem se cobrirem (as faces do lado nunca no mesmo plano)
    if pneu:
        for k, (a0, a1, b) in enumerate(_colunas_do_pneu(r)):
            for s, lado in ((-1, "f"), (1, "t")) if a0 > 0 else ((0, "m"),):
                za, zb = (zc - a1, zc + a1) if a0 == 0 else sorted((zc + s * a0, zc + s * a1))
                cubo(m, f"{nome}_pneu{k}{lado}", (x0, yc - b, za), (x1, yc + b, zb), "borracha", None, "rodas", uv=f"{chave}/pneu{k}{lado}",
                     disco=(yc, zc, r, r * 0.6))
        # o murcho: a borracha amassada, o fundo 1,5 px acima do chão do cheio (o jogo desce a peça o 1,5: TipoDeCarro.fundo), um pouco
        # mais baixa em cima e mais larga embaixo; 0,25 px para dentro dos lados do cheio
        rm = r - 1.0
        fundos = (1.5, 2.0, 3.5)
        for k, (a0, a1, b) in enumerate(_colunas_do_pneu(rm, 0.5, 0.8125)):
            for s, lado in ((-1, "f"), (1, "t")) if a0 > 0 else ((0, "m"),):
                za, zb = (zc - a1, zc + a1) if a0 == 0 else sorted((zc + s * a0, zc + s * a1))
                baixo = yc - r + fundos[k]
                cubo(m, f"{nome}_murcho{k}{lado}", (x0 + 0.25, baixo, za), (x1 - 0.25, yc - 0.5 + b, zb), "borracha", None, "aros",
                     uv=f"{chave}/murcho{k}{lado}", disco=(yc - 0.5, zc, rm, r * 0.6, yc - r + 1.5))
    # o aro: a roda sem o pneu (o metal, o cubo no meio), 0,75 px para dentro dos lados do cheio
    ra = round(r * 0.6 * 2) / 2
    for k, (a0, a1, b) in enumerate(_colunas_do_pneu(ra, 0.35, 0.68)):
        for s, lado in ((-1, "f"), (1, "t")) if a0 > 0 else ((0, "m"),):
            za, zb = (zc - a1, zc + a1) if a0 == 0 else sorted((zc + s * a0, zc + s * a1))
            cubo(m, f"{nome}_aro{k}{lado}", (x0 + 0.75, yc - b, za), (x1 - 0.75, yc + b, zb), "aluminio", None, "carro", uv=f"{chave}/aro{k}{lado}",
                 disco=(yc, zc, ra, ra, None))
    return r - ra


# ============================================================================================================== a arte


def _disco(c, face, P, sl, base, det, ferr):
    """O DISCO da roda na face do lado: o alfa fora do raio (todas as camadas) e, dentro, a borracha do flanco (com o anel do talão), o
    aro de metal (os furos dos parafusos, o cubo escuro). O murcho: a borracha amassada embaixo, sem o fundo redondo."""
    yc, zc, r, ra = c["disco"][:4]
    chao = c["disco"][4] if len(c["disco"]) > 4 else None
    y, z = P[..., 1], P[..., 2]
    d = np.hypot(y - yc, z - zc)
    fora = d > r + 0.05
    if chao is not None:
        # o murcho: o fundo achatado (a borracha que encosta no chão), sem o círculo embaixo
        fora = (d > r + 0.05) & ~((y < yc) & (y >= chao) & (np.abs(z - zc) <= r * 0.95))
    for camada in [base, det] + list(ferr):
        camada[sl][fora, 3] = 0
    dentro = ~fora
    rng = np.random.default_rng(zlib.crc32(f"disco/{c['nome']}/{face}".encode("utf-8")))
    ruido = (rng.random(d.shape) - 0.5) * 8
    cor = np.zeros(d.shape + (3,))
    borracha = np.array((36, 35, 34), float)
    aro = np.array((146, 146, 142), float)
    cor[...] = borracha
    talao = (d > ra) & (d <= ra + 0.9)
    cor[talao] = (52, 50, 48)
    metal = d <= ra
    cor[metal] = aro
    furos = metal & (np.abs(d - ra * 0.62) < 0.55) & (np.mod(np.degrees(np.arctan2(y - yc, z - zc)) + 360, 45) < 12)
    cor[furos] = (70, 68, 64)
    cor[d <= max(1.2, ra * 0.28)] = (58, 56, 52)
    cor = np.clip(cor + ruido[..., None], 0, 255).astype(np.uint8)
    det[sl][dentro, :3] = cor[dentro]
    det[sl][dentro, 3] = 255
    base[sl][..., 3] = 0


def _marcas(c, P, sl, base, det):
    """As MARCAS pintadas em cima da chapa (a face de cima): as janelas sem vidro (o escuro, sem a tinta da pintura) e as linhas (a
    porta do painel, o rebaixo da maçaneta): cada uma {x0, x1, z0, z1, tipo} no espaço da peça."""
    x, z = P[..., 0], P[..., 2]
    for (x0, x1, z0, z1, tipo) in c["marcas"]:
        dentro = (x >= x0) & (x <= x1) & (z >= z0) & (z <= z1)
        if tipo == "janela":
            canto = ((x - x0 < 0.7) | (x1 - x < 0.7)) & ((z - z0 < 0.7) | (z1 - z < 0.7))
            alvo = dentro & ~canto
            det[sl][alvo, :3] = av.ESCURO
            det[sl][alvo, 3] = 255
            base[sl][alvo, 3] = 0
        else:
            perto = (x >= x0 - 0.6) & (x <= x1 + 0.6) & (z >= z0 - 0.6) & (z <= z1 + 0.6)
            linha = perto & ~((x > x0 + 0.6) & (x < x1 - 0.6) & (z > z0 + 0.6) & (z < z1 - 0.6))
            det[sl][linha, :3] = av.ESCURO
            det[sl][linha, 3] = 255


def classe(mat):
    """Que desgaste a face da peça leva: "chapa" (a pintura, as juntas, o ondulado), "aco" (o metal: o alumínio, o aço pintado), None (a
    borracha, a lona, o tecido, o escuro: não enferrujam)."""
    m = mat.split("+")[0]
    if m in ("pintura", "ondulado") or m.startswith("juntas:"):
        return "chapa"
    if m in ("aluminio",) or m.startswith("cor:"):
        return "aco"
    return None


def _bordas(P, Pu, c, face, largura=1.0):
    """Os texels a até 'largura' px da beira da face (a borda da chapa: a linha da emenda, onde ficam os rebites)."""
    tam = [abs(c["ate"][i] - c["de"][i]) for i in range(3)]
    eu, _, ev, _ = av.am.EIXOS_UV[face]
    u = Pu[..., eu] + tam[eu] / 2
    v = Pu[..., ev] + tam[ev] / 2
    return (u < largura) | (u > tam[eu] - largura) | (v < largura) | (v > tam[ev] - largura)


def pos_pintura(m):
    """Depois da pintura (gera_carros.gerar chama): o disco das rodas e o DESGASTE do avião (o começo do arquivo): as três camadas do
    parado refeitas pela regra fina, a camada 4 do destroço (meia resolução) e a 5 da fuligem (um quarto)."""
    base, det, ferr = m.texturas
    d = det["inteiro"]
    destroco = np.zeros_like(base)
    queimado = np.zeros_like(base)
    s = zlib.crc32(m.nome.encode("utf-8")) & 0x7FFFFFFF
    for c in m.cubos:
        if "uv_de" in c:
            continue
        reg = gc.regioes(c)
        for face, mat in c["faces"].items():
            if mat == "nada":
                continue
            u0, v0, u1, v1 = reg[face]
            if u1 <= u0 or v1 <= v0:
                continue
            sl = (slice(v0, v1), slice(u0, u1))
            P, Pu = av.pontos_da_face(c, face)
            if c.get("disco") and face in ("l", "o"):
                _disco(c, face, P, sl, base, d, ferr)
            if c.get("marcas") and face == "c":
                _marcas(c, P, sl, base, d)
            k = classe(mat)
            # a ferrugem dos carros sai (as manchas): a peça é do avião
            for f in ferr:
                f[sl][..., 3] = 0
            pintada = k == "chapa"
            opaco = (base[sl][..., 3] > 0) if pintada else (d[sl][..., 3] > 0)
            if not opaco.any():
                continue
            up = av.para_cima(c, face)
            _fuligem(queimado[sl], P, opaco, up, k, s)
            if k is None:
                continue
            _parado(m, c, face, P, Pu, opaco, [f[sl] for f in ferr], k, up, s)
            _destroco(destroco[sl], P, opaco, up, k, s)
    visivel = (base[..., 3] > 0) | (d[..., 3] > 0)
    m.ferrugem_destroco = av.meia_resolucao(destroco, visivel)
    m.ferrugem_queimado = av.reduzir(queimado, visivel, av.FULIGEM_FATOR, MINIMO_DA_FULIGEM)


def _parado(m, c, face, P, Pu, opaco, camadas, k, up, s):
    """As marcas do PARADO nas camadas 1 a 3 (cada uma com as da de baixo: o mesmo acaso, a chance maior)."""
    def acaso(sal):
        return av.acaso3d(P, s + sal)

    def cores(cor, var, sal):
        return np.clip(cor + (acaso(sal)[..., None] - 0.5) * 2 * var, 0, 255)

    marrom = av.cor_da_ferrugem(acaso(21), acaso(22))
    for g in range(3):
        alvo = camadas[g]
        if up > 0.3:
            av.pintar(alvo, opaco & (acaso(1) < POEIRA[g] * up), cores(av.POEIRA, 6, 2))
        if k == "chapa":
            borda = _bordas(P, Pu, c, face) & opaco
            av.pintar(alvo, borda & (acaso(6) < BORDA_SUJA[g]), cores(av.ENCARDIDO, 6, 8))
            av.pintar(alvo, borda & (acaso(23) < REBITE[g]), marrom)
            av.pintar(alvo, opaco & (acaso(24) < PINTA[g]), marrom)
        else:
            junto = 0.5 + av.ruido3d(P, 2.0, s + 27)
            av.pintar(alvo, opaco & (acaso(26) < ACO[g] * junto), marrom)


def _destroco(alvo, P, opaco, up, k, s):
    """A camada 4 (o DESTROÇO, na resolução da pintura; o meia_resolucao reduz no fim): a corrosão pesada em manchas do ruído 3D, em
    tons de cinza (o L de 0,3 a 1); o aço come mais."""
    p = 0.62 * av.ruido3d(P, 8.0, s + 2) + 0.38 * av.ruido3d(P, 2.5, s + 3) + 0.06 * up
    limiar = LIMIAR_DO_DESTROCO - (0.10 if k == "aco" else 0.0)
    marca = (p > limiar) & opaco
    if not marca.any():
        return
    fundo = np.clip((p - limiar) / 0.25, 0, 1)
    v = np.round(np.clip(1.0 - 0.55 * fundo + (av.acaso3d(P, s + 62) - 0.5) * 0.14, 0.3, 1.0) * 255).astype(np.uint8)
    for i in range(3):
        alvo[..., i][marca] = v[marca]
    alvo[..., 3][marca] = 255


def _fuligem(alvo, P, opaco, up, k, s):
    """A camada 5 (a FULIGEM do QUEIMADO): o fogo sobe, a fuligem fica no que olha para cima e em manchas largas (o ruído de 10 px); no
    lado, menos; nada embaixo. Em tons de cinza pela densidade (o L de 0,92 a 0,34, como o do avião)."""
    dens = (0.25 + 0.6 * up) * (0.55 + 0.6 * av.ruido3d(P, 10.0, s + 81))
    if k == "aco":
        dens = np.maximum(dens, 0.35 + 0.35 * av.ruido3d(P, 6.0, s + 84))
    grao = 0.8 + 0.4 * av.ruido3d(P, 5.0, s + 86)
    marca = (dens * grao > LIMIAR_DA_FULIGEM) & opaco
    if not marca.any():
        return
    grosso = np.clip((dens - LIMIAR_DA_FULIGEM) / 0.45, 0, 1)
    v = np.round(np.clip(0.92 - 0.58 * grosso, 0.3, 0.95) * 255).astype(np.uint8)
    for i in range(3):
        alvo[..., i][marca] = v[marca]
    alvo[..., 3][marca] = 255


def medir(m):
    """As medidas da geometria normal (sem os acessórios e sem o murcho): para conferir o META."""
    cs = [c for c in m.cubos if c["grupo"] not in ("aros",) and not c["grupo"].startswith("extra_")]
    return {"largura": max(c["ate"][0] for c in cs) - min(c["de"][0] for c in cs),
            "comprimento": max(c["ate"][2] for c in cs) - min(c["de"][2] for c in cs),
            "z": (min(c["de"][2] for c in cs), max(c["ate"][2] for c in cs)),
            "alto": max(c["ate"][1] for c in cs), "cubos": len(m.cubos)}
