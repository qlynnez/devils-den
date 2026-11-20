# -*- coding: utf-8 -*-
"""A PRÉVIA DAS CRIATURAS fora do jogo (a Alpha jogável, a frente V1, o pacote 1, 19/11/2026): para os olhos, antes do jogo.

Desenha o que o JOGO vai desenhar: a biblioteca do mod (mods/criaturas/.../models/criatura/*.bbmodel) montada pelo espelho do leitor e do
ModelPart (lab/criaturas/corpo.py), nas formas A, B e C e nas poses do trailer, em metros do mundo (a escala 0,9375 e o chão do
LivingEntityRenderer). Sai uma prancha com quatro partes:

1. as silhuetas de frente e de lado (de pé e rastejando, nas 3 formas), com a altura medida e o jogador de 1,8 m ao lado, para a escala;
2. a vista de 3/4 com as faces sombreadas (a mesma câmera da folha do trailer, "de pé, forma A"), para comparar com a folha que o dono aprovou;
3. a conferência: o contorno de cada bloco como o Blender o põe (o assado) em vermelho, por cima da silhueta do jogo (o preto); onde não
   se vê vermelho fora do preto, o jogo desenha igual ao trailer;
4. as ilhas da UV de caixa na textura de 128 x 128 (a textura de conferência do .bbmodel, ampliada).

    python lab/previa_criaturas.py                 a prancha em C:\\Users\\pedro\\.devilsden-build\\previas\\criaturas\\
    python lab/previa_criaturas.py --saida PASTA   noutra pasta

A prancha fica fora do Git e do OneDrive (o cru); o que for para o Git vai comprimido.
"""
import base64
import io
import json
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
from criaturas import corpo as CP  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

SAIDA = os.path.join(os.path.expanduser("~"), ".devilsden-build", "previas", "criaturas")
FUNDO = (232, 230, 226)
GRADE = (205, 202, 196)
CHAO = (150, 146, 140)
TEXTO = (30, 30, 30)
JOGADOR = (188, 196, 210)
PX_POR_M = 112                       # a escala comum de todos os quadros (o tamanho se compara de quadro a quadro)
LADO = 320                           # o quadro (px)
NOMES_POSE = {"de_pe": "de pé", "rastejar": "rastejando", "rastejar_meio": "rastejando (meio passo)", "teto": "no teto (sem o giro)"}


def _fonte(n, negrito=False):
    try:
        return ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf" if negrito else r"C:\Windows\Fonts\arial.ttf", n)
    except OSError:
        return ImageFont.load_default()


def _casco(pts):
    """O casco convexo (a cadeia monótona) de pontos 2D: a projeção de uma caixa é o casco dos 8 cantos."""
    pts = sorted(set((round(float(x), 3), round(float(y), 3)) for x, y in pts))
    if len(pts) < 3:
        return pts

    def giro(o, a, b):
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0])
    baixo, cima = [], []
    for p in pts:
        while len(baixo) >= 2 and giro(baixo[-2], baixo[-1], p) <= 0:
            baixo.pop()
        baixo.append(p)
    for p in reversed(pts):
        while len(cima) >= 2 and giro(cima[-2], cima[-1], p) <= 0:
            cima.pop()
        cima.append(p)
    return baixo[:-1] + cima[:-1]


def _vista(pts, vista):
    """Do mundo (m) para a tela do quadro (x à direita, y para cima, m): 'frente' olha a cara dela (do sul para o norte: o x do mundo à
    direita); 'lado' olha do leste (a frente dela, o sul, fica à esquerda)."""
    pts = np.asarray(pts)
    if vista == "frente":
        return np.stack([pts[:, 0], pts[:, 1]], axis=1)
    return np.stack([-pts[:, 2], pts[:, 1]], axis=1)


def _quadro_base(titulo, sub, centro_x=0.0, jogador=True):
    im = Image.new("RGB", (LADO, LADO + 34), FUNDO)
    d = ImageDraw.Draw(im)
    chao_y = LADO - 36

    def tela(x, y):
        return LADO / 2 + (x - centro_x) * PX_POR_M, chao_y - y * PX_POR_M
    for k in range(-3, 4):
        x0, _ = tela(k + centro_x, 0)
        d.line([(x0, 0), (x0, chao_y)], fill=GRADE)
    for k in range(1, 4):
        _, y0 = tela(0, k)
        d.line([(0, y0), (LADO, y0)], fill=GRADE)
    if jogador:
        a, b = tela(centro_x + 1.15, 0), tela(centro_x + 1.75, 1.8)
        d.rectangle([a[0], b[1], b[0], a[1]], fill=JOGADOR)
        d.text((a[0] - 2, b[1] - 15), "1,8 m", fill=(90, 98, 112), font=_fonte(11))
    d.line([(0, chao_y), (LADO, chao_y)], fill=CHAO, width=2)
    d.text((6, LADO + 2), titulo, fill=TEXTO, font=_fonte(14, True))
    d.text((6, LADO + 18), sub, fill=(70, 70, 70), font=_fonte(12))
    return im, d, tela


def _cantos_no_mundo(raiz):
    return [(nome, bloco, CP.no_mundo(c)) for nome, bloco, c in CP.cantos_no_modelo(raiz)]


def silhueta(raiz, vista, titulo, sub):
    cantos = _cantos_no_mundo(raiz)
    tudo = np.concatenate([c for _n, _b, c in cantos])
    centro = float(_vista(tudo, vista)[:, 0].mean())
    im, d, tela = _quadro_base(titulo, sub, centro_x=round(centro * 2) / 2 - 0.4)
    for _n, _b, c in cantos:
        d.polygon([tela(x, y) for x, y in _casco(_vista(c, vista))], fill=(16, 15, 15))
    return im


def tres_quartos(raiz, titulo, sub):
    """As faces sombreadas, da câmera da folha do trailer ("de pé, forma A": (-3,4; -4,8; 1,9) no Blender = (-3,4; 1,9; 4,8) no mundo,
    a criatura olhando para o sul), em projeção paralela; o pintor desenha das faces de trás para as da frente."""
    olho = np.array([-3.4, 1.9, 4.8])
    f = -olho / np.linalg.norm(olho)                       # a direção da câmera
    direita = np.cross(f, [0.0, 1.0, 0.0])
    direita /= np.linalg.norm(direita)
    cima = np.cross(direita, f)
    luz = np.array([-0.45, 0.8, 0.4])
    luz /= np.linalg.norm(luz)
    faces = []
    idx = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]
    for _n, _b, c in _cantos_no_mundo(raiz):
        meio = c.mean(axis=0)
        for q in idx:
            p = c[list(q)]
            n = np.cross(p[1] - p[0], p[3] - p[0])
            if np.linalg.norm(n) < 1e-12:
                continue
            n /= np.linalg.norm(n)
            if np.dot(n, p.mean(axis=0) - meio) < 0:
                n = -n
            if np.dot(n, f) >= 0:                           # de costas para a câmera
                continue
            tom = 34 + 92 * max(0.0, float(np.dot(n, luz))) + 14 * max(0.0, float(n[1]))
            faces.append((float(np.dot(p.mean(axis=0), f)), p, int(tom)))
    faces.sort(key=lambda t: -t[0])
    tudo = np.concatenate([t[1] for t in faces])
    xs, ys = tudo @ direita, tudo @ cima
    im = Image.new("RGB", (LADO, LADO + 34), FUNDO)
    d = ImageDraw.Draw(im)
    k = PX_POR_M * 0.95
    cx, cy = (xs.min() + xs.max()) / 2, (ys.min() + ys.max()) / 2

    def tela(p):
        return LADO / 2 + (p @ direita - cx) * k, LADO / 2 - (p @ cima - cy) * k
    for _prof, p, tom in faces:
        d.polygon([tela(v) for v in p], fill=(tom, tom - 2, tom - 4), outline=(max(0, tom - 18),) * 3)
    d.text((6, LADO + 2), titulo, fill=TEXTO, font=_fonte(14, True))
    d.text((6, LADO + 18), sub, fill=(70, 70, 70), font=_fonte(12))
    return im


def conferencia(raiz, corpo, assado, pose, forma, vista):
    """A silhueta do jogo em preto e o contorno de cada bloco como o Blender o põe (o assado), em vermelho, por cima."""
    cantos = _cantos_no_mundo(raiz)
    tudo = np.concatenate([c for _n, _b, c in cantos])
    centro = float(_vista(tudo, vista)[:, 0].mean())
    im, d, tela = _quadro_base(f"conferência: {NOMES_POSE[pose]}, {forma.upper()}, {vista}",
                               "preto: o jogo · vermelho: o Blender (o assado)", centro_x=round(centro * 2) / 2 - 0.4, jogador=False)
    for _n, _b, c in cantos:
        d.polygon([tela(x, y) for x, y in _casco(_vista(c, vista))], fill=(16, 15, 15))
    blender = CP.cantos_no_blender(corpo, assado, pose, forma)
    for v in blender.values():
        modelo = np.stack([v[:, 0], CP.CHAO - v[:, 2], v[:, 1]], axis=1)      # do trailer para o modelo: X = x, Y = 24 - z, Z = y
        casco = [tela(x, y) for x, y in _casco(_vista(CP.no_mundo(modelo), vista))]
        d.line(casco + casco[:1], fill=(220, 30, 30), width=1)
    return im


def ilhas(bb):
    tex = next((t for t in bb.get("textures", []) if t.get("source", "").startswith("data:image/png;base64,")), None)
    if tex is None:
        return None
    im = Image.open(io.BytesIO(base64.b64decode(tex["source"].split(",", 1)[1]))).convert("RGBA")
    fundo = Image.new("RGBA", im.size, (250, 250, 250, 255))
    fundo.alpha_composite(im)
    grande = fundo.convert("RGB").resize((im.width * 2, im.height * 2), Image.NEAREST)
    q = Image.new("RGB", (LADO, LADO + 34), FUNDO)
    q.paste(grande, ((LADO - grande.width) // 2, (LADO - grande.height) // 2))
    d = ImageDraw.Draw(q)
    d.text((6, LADO + 2), f"as ilhas da UV ({im.width} x {im.height}, x2)", fill=TEXTO, font=_fonte(14, True))
    d.text((6, LADO + 18), f"{len(bb['elements'])} cubos, nenhuma sobreposta", fill=(70, 70, 70), font=_fonte(12))
    return q


def prancha(saida):
    with open(CP.ARQUIVO_DO_CORPO, encoding="utf-8") as fh:
        bb = json.load(fh)
    corpo = CP.corpo_do_trailer()
    assado = CP.ler_assado()
    raiz = CP.montar(bb)
    linhas = []
    medidas = {}
    for pose in ("de_pe", "rastejar"):
        linha = []
        for forma in CP.FORMAS:
            CP.posar(raiz, bb, forma, pose)
            m = CP.medida_no_jogo(raiz)
            medidas[(pose, forma)] = m
            sub = f"altura {m['altura']:.2f} m · topo {m['max'][1]:.2f} · largura {m['max'][0] - m['min'][0]:.2f}"
            for vista in ("frente", "lado"):
                linha.append(silhueta(raiz, vista, f"{NOMES_POSE[pose]}, forma {forma.upper()}, de {vista}", sub))
        linhas.append(linha)
    linha = []
    for pose in ("de_pe", "rastejar"):
        for forma in ("a", "c"):
            CP.posar(raiz, bb, forma, pose)
            linha.append(tres_quartos(raiz, f"3/4: {NOMES_POSE[pose]}, forma {forma.upper()}", "a câmera da folha do trailer"))
    CP.posar(raiz, bb, "b", "teto")
    linha.append(tres_quartos(raiz, "3/4: no teto, forma B", "a pose sem o giro da cena (de cabeça para cima)"))
    linha.append(ilhas(bb))
    linhas.append(linha)
    linha = []
    for pose, forma, vista in (("rastejar", "b", "frente"), ("rastejar", "b", "lado"), ("de_pe", "c", "frente"), ("de_pe", "c", "lado"),
                               ("rastejar_meio", "a", "lado"), ("teto", "b", "lado")):
        CP.posar(raiz, bb, forma, pose)
        linha.append(conferencia(raiz, corpo, assado, pose, forma, vista))
    linhas.append(linha)
    colunas = max(len(l) for l in linhas)
    topo = 46
    im = Image.new("RGB", (colunas * LADO, topo + len(linhas) * (LADO + 34)), (24, 24, 24))
    d = ImageDraw.Draw(im)
    d.text((10, 6), "Devils Den · a criatura no jogo (a V1, o corpo do Trailer 3 convertido) · o que o jogo desenha, em metros do mundo",
           fill=(255, 220, 0), font=_fonte(18, True))
    d.text((10, 27), f"o .bbmodel da biblioteca pelo espelho do leitor e do ModelPart · o trailer {corpo.sha256[:12]} · a mesma escala em "
                     f"todos os quadros ({PX_POR_M} px por metro; a grade de 1 m)", fill=(200, 200, 200), font=_fonte(13))
    for i, linha in enumerate(linhas):
        for j, q in enumerate(linha):
            if q is not None:
                im.paste(q, (j * LADO, topo + i * (LADO + 34)))
    os.makedirs(saida, exist_ok=True)
    caminho = os.path.join(saida, "criatura_v1_previa.png")
    im.save(caminho, optimize=True)
    for (pose, forma), m in sorted(medidas.items()):
        print(f"  {NOMES_POSE[pose]:12s} {forma.upper()}: altura {m['altura']:.3f} m (y de {m['min'][1]:.3f} a {m['max'][1]:.3f}), "
              f"largura {m['max'][0] - m['min'][0]:.2f} m, fundo {m['max'][2] - m['min'][2]:.2f} m")
    print(f"  a prancha: {caminho} ({os.path.getsize(caminho) // 1024} KB, {im.width} x {im.height})")
    return caminho


if __name__ == "__main__":
    args = sys.argv[1:]
    prancha(args[args.index("--saida") + 1] if "--saida" in args else SAIDA)
