# -*- coding: utf-8 -*-
"""A PRÉVIA dos veículos sem abrir o jogo: desenha um tipo de lab/gera_carros.py visto de lado (o lado
esquerdo), de frente, de cima e de trás, com as texturas que o gerador faz e do mesmo jeito que o jogo
monta o modelo (ModeloDoCarro + CarroRenderer): cada grupo é uma parte com o pivô no "origin", cada cubo
uma caixa com a caixa de UV de entidade (a conta dos polígonos é a do ModelPart.Cube do 1.20.1), X e Y
trocados de sinal na montagem e desvirados no desenho.

O modelo é o que o gerador escreve (gera_carros.gerar: os amassados, as caixas de UV e as texturas); o cubo
girado (a chapa dobrada do amassado) vira uma sub-parte, como no ModeloDoCarro.

Serve para conferir a forma, as proporções e a textura de um modelo novo (o agente lê o PNG); a palavra
final é a foto dentro do jogo. No ônibus, --aberta direita (a porta da frente) e --aberta esquerda (a do meio)
dobram as duas folhas da porta para dentro (pose_das_portas).

    python lab/previa_carros.py TIPO [--cor RRGGBB] [--cor2 RRGGBB] [--vidro inteiro|trincado|sem] [--ferrugem 0..3]
                                     [--rodas 0|1|2] [--aberta esquerda|direita|malas] [--extras todos|nenhum|a,b]
                                     [--amassado frente=2,teto=1] [--saida ARQ.png] [--escala N]
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_carros as gc  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

LUZ = {"c": 1.0, "b": 0.5, "n": 0.8, "s": 0.8, "l": 0.65, "o": 0.65}


def arg(nome, padrao):
    if f"--{nome}" in sys.argv:
        i = sys.argv.index(f"--{nome}")
        if i + 1 < len(sys.argv):
            return sys.argv[i + 1]
    return padrao


# ------------------------------------------------------------------------------ a conta do jogo


def rot_x(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def rot_y(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rot_z(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def poligonos_do_cubo(de, ate, o, u, v):
    """Os 6 polígonos do cubo como o ModelPart.Cube monta: a caixa no espaço do modelo (X e Y trocados,
    como no ModeloDoCarro.grupo), os 4 vértices de cada face e o (u, v) de cada vértice, em pixels."""
    x0 = -(ate[0] - o[0])
    y0 = -(ate[1] - o[1])
    z0 = de[2] - o[2]
    w, h, d = ate[0] - de[0], ate[1] - de[1], ate[2] - de[2]
    f, g, hh = x0, y0, z0
    s, t, uu = x0 + w, y0 + h, z0 + d
    V = [None,
         (f, g, hh), (s, g, hh), (s, t, hh), (f, t, hh),
         (f, g, uu), (s, g, uu), (s, t, uu), (f, t, uu)]
    # as larguras da caixa de UV usam as medidas arredondadas, como empacotar/regioes
    wi, hi, di = (int(round(x)) for x in (w, h, d))
    us = [u, u + di, u + di + wi, u + di + wi + wi, u + di + wi + di, u + di + wi + di + wi]
    vs = [v, v + di, v + di + hi]
    faces = {
        # face do gerador: (vértices na ordem do jogo, u0, v0, u1, v1)
        # o DOWN do jogo é o y menor do modelo, que é o ALTO no mundo (o Y está trocado): a face "c"
        "c": ((6, 5, 1, 2), us[1], vs[0], us[2], vs[1]),
        "b": ((3, 4, 8, 7), us[2], vs[1], us[3], vs[0]),
        "o_jogo": ((1, 5, 8, 4), us[0], vs[1], us[1], vs[2]),
        "n": ((2, 1, 4, 3), us[1], vs[1], us[2], vs[2]),
        "l_jogo": ((6, 2, 3, 7), us[2], vs[1], us[4], vs[2]),
        "s": ((5, 6, 7, 8), us[4], vs[1], us[5], vs[2]),
    }
    saida = []
    for nome, (idx, a0, b0, a1, b1) in faces.items():
        uvs = [(a1, b0), (a0, b0), (a0, b1), (a1, b1)]
        pts = [np.array(V[i], float) for i in idx]
        # no espaço do modelo o X está trocado: a face WEST do jogo é a do +X do gerador (leste, "l")
        face = {"o_jogo": "l", "l_jogo": "o"}.get(nome, nome)
        saida.append((face, pts, uvs))
    return saida


def montar(m, pose):
    """Os polígonos do modelo inteiro, já no espaço do gerador (Y para cima, a frente em -Z), com as
    partes giradas pela pose (as portas abertas) e os grupos escondidos fora."""
    pais = getattr(m, "pais", {})
    # as rotações do arquivo (graus, no espaço do gerador, como o Blockbench) viram as do modelo como o
    # ModeloDoCarro faz: X e Y trocam de sinal; as da pose (as portas abertas, em radianos, já no espaço do
    # modelo, como o CarroRenderer põe) substituem
    rotacoes = {g: (-math.radians(r[0]), -math.radians(r[1]), math.radians(r[2])) for g, r in getattr(m, "rotacoes", {}).items()}
    rotacoes.update(pose.get("rotacoes", {}))
    ocultos = set(pose.get("ocultos", ()))

    def matriz_do_grupo(nome):
        """A matriz e a translação do grupo até a raiz (o espaço do modelo, antes da escala -1,-1,1)."""
        cadeia = []
        g = nome
        while g is not None:
            cadeia.append(g)
            g = pais.get(g, "carro" if g != "carro" else None)
        R = np.eye(3)
        T = np.zeros(3)
        for g in reversed(cadeia):
            o = m.grupos[g]
            p = m.grupos[pais.get(g, "carro")] if g != "carro" else (0, 0, 0)
            off = np.array([-(o[0] - p[0]), -(o[1] - p[1]), o[2] - p[2]], float)
            T = T + R @ off
            rx, ry, rz = rotacoes.get(g, (0, 0, 0))
            R = R @ (rot_z(rz) @ rot_y(ry) @ rot_x(rx))
        return R, T

    def visivel(g):
        while g is not None:
            if g in ocultos:
                return False
            g = pais.get(g, "carro" if g != "carro" else None)
        return True

    polis = []
    cache = {}
    for c in m.cubos:
        g = c["grupo"]
        if not visivel(g):
            continue
        if g not in cache:
            cache[g] = matriz_do_grupo(g)
        R, T = cache[g]
        o = m.grupos[g]
        for face, pts, uvs in poligonos_do_cubo(c["de"], c["ate"], o, *c["uv"]):
            mundo = []
            for p in pts:
                q = R @ p + T
                mundo.append(np.array([-q[0], -q[1], q[2]]))   # a escala (-1, -1, 1) do CarroRenderer
            polis.append((face, mundo, uvs))
    return polis


# --------------------------------------------------------------------------------- o desenho


VISTAS = {
    # nome: (direita da tela, cima da tela, para onde se olha)
    "lado esquerdo": (np.array([0, 0, 1.0]), np.array([0, 1.0, 0]), np.array([1.0, 0, 0])),
    "lado direito": (np.array([0, 0, -1.0]), np.array([0, 1.0, 0]), np.array([-1.0, 0, 0])),
    "frente": (np.array([-1.0, 0, 0]), np.array([0, 1.0, 0]), np.array([0, 0, 1.0])),
    "cima": (np.array([1.0, 0, 0]), np.array([0, 0, -1.0]), np.array([0, -1.0, 0])),
    "trás": (np.array([1.0, 0, 0]), np.array([0, 1.0, 0]), np.array([0, 0, -1.0])),
}


def desenhar(polis, textura, vista, escala):
    direita, cima, olhar = VISTAS[vista]
    todos = np.array([p for _, pts, _ in polis for p in pts])
    sx = todos @ direita
    sy = todos @ cima
    minx, maxx, miny, maxy = sx.min() - 2, sx.max() + 2, sy.min() - 2, sy.max() + 2
    W = int((maxx - minx) * escala) + 1
    H = int((maxy - miny) * escala) + 1
    img = np.zeros((H, W, 3), float)
    img[:] = (226, 224, 218)
    zbuf = np.full((H, W), np.inf)
    th, tw = textura.shape[:2]
    for face, pts, uvs in polis:
        P = np.array([[(p @ direita - minx) * escala, (maxy - p @ cima) * escala, p @ olhar] for p in pts])
        UV = np.array(uvs, float)
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = P[list(tri)]
            ua, ub, uc = UV[list(tri)]
            x0 = int(max(0, math.floor(min(a[0], b[0], c[0]))))
            x1 = int(min(W - 1, math.ceil(max(a[0], b[0], c[0]))))
            y0 = int(max(0, math.floor(min(a[1], b[1], c[1]))))
            y1 = int(min(H - 1, math.ceil(max(a[1], b[1], c[1]))))
            if x1 < x0 or y1 < y0:
                continue
            det = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(det) < 1e-9:
                continue
            yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1]
            px, py = xx + 0.5, yy + 0.5
            l1 = ((b[1] - c[1]) * (px - c[0]) + (c[0] - b[0]) * (py - c[1])) / det
            l2 = ((c[1] - a[1]) * (px - c[0]) + (a[0] - c[0]) * (py - c[1])) / det
            l3 = 1 - l1 - l2
            dentro = (l1 >= -1e-6) & (l2 >= -1e-6) & (l3 >= -1e-6)
            if not dentro.any():
                continue
            z = l1 * a[2] + l2 * b[2] + l3 * c[2]
            u = l1 * ua[0] + l2 * ub[0] + l3 * uc[0]
            v = l1 * ua[1] + l2 * ub[1] + l3 * uc[1]
            ui = np.clip(np.floor(u).astype(int), 0, tw - 1)
            vi = np.clip(np.floor(v).astype(int), 0, th - 1)
            tex = textura[vi, ui]
            opaco = tex[..., 3] > 25
            sub = zbuf[y0:y1 + 1, x0:x1 + 1]
            vence = dentro & opaco & (z < sub - 1e-6)
            if not vence.any():
                continue
            sub[vence] = z[vence]
            alvo = img[y0:y1 + 1, x0:x1 + 1]
            alvo[vence] = tex[..., :3][vence] * LUZ.get(face, 0.8)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))


def textura_composta(base, det, ferr, cor, vidro, ferrugem, base2=None, cor2=None):
    """As passadas do CarroRenderer numa textura só: a pintura tingida com a cor, a pintura 2 tingida com a cor 2
    (se o modelo tem), os detalhes do vidro e a ferrugem."""
    t = base.astype(float).copy()
    t[..., :3] *= np.array(cor, float) / 255.0
    if base2 is not None:
        b2 = base2.astype(float)
        b2[..., :3] *= np.array(cor2 or cor, float) / 255.0
        a = b2[..., 3:4] > 0
        t[..., :3] = np.where(a, b2[..., :3], t[..., :3])
        t[..., 3:4] = np.maximum(t[..., 3:4], b2[..., 3:4])
    for camada in [det[vidro]] + ([ferr[ferrugem - 1]] if ferrugem > 0 else []):
        a = camada[..., 3:4] > 0
        t[..., :3] = np.where(a, camada[..., :3], t[..., :3])
        t[..., 3:4] = np.maximum(t[..., 3:4], camada[..., 3:4])
    return t


# o quanto a folha da porta dobrável gira aberta (radianos): o TipoDeCarro.FOLHA_ABERTA do jogo
FOLHA_ABERTA = 1.45


def no_grupo(m, c, grupo):
    """O cubo está no grupo (ou num filho dele: a forma amassada, a sub-parte do cubo girado)?"""
    g = c["grupo"]
    while g is not None:
        if g == grupo:
            return True
        g = m.pais.get(g, "carro" if g != "carro" else None)
    return False


def giro_da_folha(m, folha):
    """O yRot (radianos, no modelo) da folha aberta da porta dobrável (o ônibus: porta_*_f0, _f1): o que leva a ponta
    da folha para dentro do veículo. No modelo, o ponto a dz da dobradiça vai para x = -dz·sen(yRot) no gerador (o X
    invertido: lição o-modelo-invertido-inverte-a-rotacao); a prévia tira o sinal da geometria (a ponta vai para o
    lado contrário ao da dobradiça), e o CarrosTest confere o do jogo (TipoDeCarro.giroDaFolha) do mesmo jeito."""
    px, _, pz = m.grupos[folha]
    zs = [z for c in m.cubos if no_grupo(m, c, folha) for z in (c["de"][2], c["ate"][2])]
    dz = max(zs, key=lambda z: abs(z - pz)) - pz
    return FOLHA_ABERTA if dz * px > 0 else -FOLHA_ABERTA


def pose_das_portas(m, meta, aberta):
    """As rotações (radianos, no espaço do modelo, como o CarroRenderer põe) da porta aberta: 'esquerda', 'direita' ou
    'malas'. A porta de duas folhas (o ônibus) não gira: as folhas dobram para dentro."""
    rot = {}
    porta = {"esquerda": "porta_esquerda", "direita": "porta_direita"}.get(aberta)
    abertura = meta.get("abertura", getattr(m, "abertura", 1.2))
    if porta and f"{porta}_f0" in m.grupos:
        for k in (0, 1):
            rot[f"{porta}_f{k}"] = (0, giro_da_folha(m, f"{porta}_f{k}"), 0)
    elif aberta == "esquerda":
        rot["porta_esquerda"] = (0, 1.1, 0)
    elif aberta == "direita":
        rot["porta_direita"] = (0, -1.1, 0)
    elif aberta == "malas":
        # a porta de trás da ambulância e a do baú abrem de lado (em Y), como o CarroRenderer
        rot["porta_malas"] = (0, abertura, 0) if meta.get("tampaDeLado") else (abertura, 0, 0)
    return rot


def main():
    if len(sys.argv) < 2 or sys.argv[1].startswith("--"):
        print(__doc__)
        sys.exit(1)
    nome = sys.argv[1]
    m = gc.gerar(nome)
    base, det, ferr = m.texturas
    meta = gc.METAS.get(nome, {})
    # o cubo girado vira uma sub-parte, com o pivô dele (como o ModeloDoCarro faz)
    for c in m.cubos:
        if "rot" in c:
            sub = c["nome"] + "_r"
            m.grupos[sub] = tuple(c["pivo"])
            m.pais[sub] = c["grupo"]
            m.rotacoes[sub] = tuple(c["rot"])
            c["grupo"] = sub
    # as formas pedidas de cada zona (--amassado frente=2,teto=1); as outras zonas, a normal
    formas = {}
    for par in filter(None, arg("amassado", "").split(",")):
        zona, forma = par.split("=")
        formas[zona] = int(forma)
    cor_hex = arg("cor", "A8AAAC")
    cor = tuple(int(cor_hex[i:i + 2], 16) for i in (0, 2, 4))
    cor2_hex = arg("cor2", "D8D2C0")
    cor2 = tuple(int(cor2_hex[i:i + 2], 16) for i in (0, 2, 4))
    # os acessórios (os grupos extra_*): todos, nenhum, ou os nomes pedidos (--extras giroflex,escada)
    pedidos = arg("extras", "todos")
    vidro = arg("vidro", "inteiro")
    ferrugem = int(arg("ferrugem", "1"))
    rodas = int(arg("rodas", "0"))
    aberta = arg("aberta", "")
    escala = int(arg("escala", "6"))
    pose = {"ocultos": [], "rotacoes": {}}
    pose["ocultos"] += ["aros"] if rodas != 1 else ["rodas"]
    if rodas == 2:
        pose["ocultos"] += ["rodas", "aros"]
    pose["rotacoes"].update(pose_das_portas(m, meta, aberta))
    for g in m.grupos:
        if "__" in g and not g.endswith("_r"):
            # as formas dos amassados: só a pedida (ou a normal) de cada zona
            zona, i = g.split("__")[1].rsplit("_", 1)
            if int(i) != formas.get(zona, 0):
                pose["ocultos"].append(g)
        elif g in getattr(m, "ocultos_padrao", ()) and g != "aros":
            pose["ocultos"].append(g)
    for g in m.grupos:
        if g.startswith("extra_"):
            if pedidos == "nenhum" or (pedidos != "todos" and g[6:] not in pedidos.split(",")):
                pose["ocultos"].append(g)
    textura = textura_composta(base, det, ferr, cor, vidro, ferrugem, getattr(m, "pintura2", None), cor2)
    polis = montar(m, pose)
    vistas = [desenhar(polis, textura, v, escala) for v in VISTAS]
    margem = 10
    lado, direito, frente, cima, tras = vistas
    topo = 34
    linha2 = topo + lado.height + margem + 14
    linha3 = linha2 + direito.height + margem + 14
    esquerda_larg = max(lado.width, direito.width, frente.width + margem + tras.width)
    largura = margem + esquerda_larg + margem + cima.width + margem
    altura = max(linha3 + max(frente.height, tras.height), topo + cima.height) + margem
    folha = Image.new("RGB", (largura, altura), (200, 198, 192))
    d = ImageDraw.Draw(folha)
    d.text((margem, 4), f"{nome}: cor {cor_hex}, vidro {vidro}, ferrugem {ferrugem}, rodas {rodas}, aberta {aberta or '-'}"
           f"{', amassado ' + arg('amassado', '') if formas else ''}  ({len(m.cubos)} cubos, textura {m.lado}x{m.altura_textura})",
           fill=(20, 20, 20))
    posicoes = [(margem, topo), (margem, linha2), (margem, linha3), (margem + esquerda_larg + margem, topo),
                (margem + frente.width + margem, linha3)]
    for (px, py), img, nome_vista in zip(posicoes, vistas, VISTAS):
        d.text((px, py - 14), nome_vista, fill=(20, 20, 20))
        folha.paste(img, (px, py))
    destino = arg("saida", os.path.join(os.environ.get("TEMP", "."), f"previa_{nome}.png"))
    folha.save(destino)
    print("prévia:", destino, folha.size)


if __name__ == "__main__":
    main()
