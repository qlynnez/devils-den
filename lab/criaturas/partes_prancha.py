# -*- coding: utf-8 -*-
"""A PRANCHA DE SILHUETAS da V2 (a Alpha jogável, o pacote 2, 20/11/2026): 100 sementes fora do jogo, e a conta de quanto elas se parecem.

Lê o despejo das árvores POSTAS que o teste do mod escreve (o `PartesDaCriaturaTest`, com `-Ddevilsden.prancha=<pasta>`: a árvore de cada
indivíduo com as peças das famílias, a pose da biblioteca com o desconto e a pose de partida da `MontagemDoFenotipo.postura`), faz a conta do
`ModelPart` (o translate, o rotationZYX e a escala de cada parte; o espelho do `lab/criaturas/corpo.py`) e desenha:

1. a prancha das SILHUETAS: cada criatura de lado e de frente, rastejando, em metros do mundo (a escala do desenhista x o tamanho do
   genoma), com o jogador de 1,8 m de régua; a legenda é a semente, o plano, o tamanho e os braços;
2. a conta da SEMELHANÇA: a silhueta de lado de longe (o nível 2: só o que fica de 32 blocos) num quadro de 64 x 40 com o chão embaixo, e a
   interseção sobre a união (IoU) de cada par; o par mais parecido e a fração de pares acima de 0,8 (o "lê igual" de longe);
3. a prancha dos 12 PARES mais parecidos, lado a lado, para os olhos.

    python lab/criaturas/partes_prancha.py <pasta do despejo> [--saida PASTA]
    python lab/criaturas/partes_prancha.py --fotos <pasta das fotos do jogo> [--saida PASTA]   as pranchas das condições reais e da vitrine

Tudo fora do Git e do OneDrive (o cru); o que for para o Git vai comprimido (o jpg pequeno).
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

SAIDA = os.path.join(os.path.expanduser("~"), ".devilsden-build", "previas", "criaturas")
ESCALA = 0.9375
CHAO = 24.0
FUNDO = (232, 230, 226)
TINTA = (24, 22, 22)
REGUA = (176, 186, 204)
TEXTO = (40, 40, 40)
PX_M = 46

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass


def _fonte(n):
    try:
        return ImageFont.truetype(r"C:\Windows\Fonts\arial.ttf", n)
    except OSError:
        return ImageFont.load_default()


def _rot(x, y, z):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


def cantos(partes, nivel=0):
    """As caixas visíveis no nível de detalhe dado, cada uma os 8 cantos no espaço do modelo (px)."""
    por = {p["n"]: p for p in partes}
    mats, vis = {}, {}
    mostra = {0: ("SEMPRE", "DETALHE", "FINO"), 1: ("SEMPRE", "DETALHE"), 2: ("SEMPRE",)}[nivel]

    def m(nome):
        if nome in mats:
            return mats[nome]
        p = por[nome]
        if p["p"] is None or p["p"] not in por:
            pai, vp = np.eye(4), True
        else:
            pai = m(p["p"])
            vp = vis[p["p"]]
        x, y, z, a, b, c, sx, sy, sz = p["t"]
        M = np.eye(4)
        M[:3, :3] = _rot(a, b, c) @ np.diag([sx, sy, sz])
        M[:3, 3] = (x, y, z)
        mats[nome] = pai @ M
        vis[nome] = vp and p["v"] and p["nv"] in mostra
        return mats[nome]

    saida = []
    for p in partes:
        M = m(p["n"])
        if not vis[p["n"]]:
            continue
        for c in p["c"]:
            if c[6] not in mostra:
                continue
            x0, y0, z0, x1, y1, z1 = c[:6]
            q = np.array([[x, y, z, 1.0] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)])
            saida.append((M @ q.T).T[:, :3])
    return saida


def no_mundo(pts, escala):
    """Do modelo (px) para o mundo (m): o scale(-1, -1, 1), a escala do desenhista x o genoma e o chão (o translate de 1,501)."""
    e = ESCALA * escala
    pts = np.asarray(pts)
    return np.stack([-e * pts[..., 0] / 16.0, -e * (pts[..., 1] / 16.0 - 1.501), e * pts[..., 2] / 16.0], axis=-1)


def _casco(pts):
    pts = sorted(set((round(float(a), 2), round(float(b), 2)) for a, b in pts))
    if len(pts) < 3:
        return pts

    def cruz(o, a, b):
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0])

    baixo, cima = [], []
    for p in pts:
        while len(baixo) >= 2 and cruz(baixo[-2], baixo[-1], p) <= 0:
            baixo.pop()
        baixo.append(p)
    for p in reversed(pts):
        while len(cima) >= 2 and cruz(cima[-2], cima[-1], p) <= 0:
            cima.pop()
        cima.append(p)
    return baixo[:-1] + cima[:-1]


def desenhar(d, caixas, eixo, origem, px_m, cor):
    """As caixas projetadas: 'lado' (o z na horizontal, a frente à esquerda) ou 'frente' (o x); o y para cima."""
    ox, oy = origem
    for c in caixas:
        h = c[:, 2] if eixo == "lado" else c[:, 0]
        pts = [(ox + a * px_m, oy - b * px_m) for a, b in zip(h, c[:, 1])]
        casco = _casco(pts)
        if len(casco) >= 3:
            d.polygon(casco, fill=cor)


def mascara(caixas_m, largura=64, altura=40, m_por_px=0.075):
    """A silhueta de lado num quadro fixo (o chão embaixo, o centro do corpo no meio), para a conta da semelhança."""
    img = Image.new("L", (largura, altura), 0)
    d = ImageDraw.Draw(img)
    if caixas_m:
        todos = np.concatenate(caixas_m)
        meio = (todos[:, 2].min() + todos[:, 2].max()) / 2.0
    else:
        meio = 0.0
    for c in caixas_m:
        pts = [(largura / 2 + (z - meio) / m_por_px, altura - 1 - y / m_por_px) for z, y in zip(c[:, 2], c[:, 1])]
        casco = _casco(pts)
        if len(casco) >= 3:
            d.polygon(casco, fill=255)
    return np.asarray(img) > 127


def fotos(pasta, saida):
    """As pranchas das FOTOS do jogo (a rodada alpha-v2): os 12 pares a 8 e a 24 blocos (e o recorte de 24 ampliado 2x), e a vitrine de 48."""
    import glob
    f, ft = _fonte(15), _fonte(20)

    def ultima(nome):
        achadas = sorted(glob.glob(os.path.join(pasta, nome + "*.png")), key=os.path.getmtime)
        return Image.open(achadas[-1]).convert("RGB") if achadas else None

    largura = 560
    for parte, pares in (("a", range(1, 7)), ("b", range(7, 13))):
        linhas = []
        for k in pares:
            achadas = sorted(glob.glob(os.path.join(pasta, f"v2_par{k:02d}_*_8*.png")))
            if not achadas:
                continue
            cond = os.path.basename(achadas[0]).split("_")[2]
            a8, a24 = ultima(f"v2_par{k:02d}_{cond}_8"), ultima(f"v2_par{k:02d}_{cond}_24")
            linhas.append((k, cond, a8, a24))
        if not linhas:
            continue
        alto = int(largura * 9 / 16)
        img = Image.new("RGB", (3 * largura + 40, len(linhas) * (alto + 34) + 44), (20, 20, 22))
        d = ImageDraw.Draw(img)
        d.text((12, 10), "V2-p2: as condições reais (de noite, sem a visão noturna, o brilho 0,5): o par a 8 blocos, a 24, e o de 24 ampliado 2x",
               fill=(230, 230, 230), font=ft)
        for i, (k, cond, a8, a24) in enumerate(linhas):
            y = 44 + i * (alto + 34)
            d.text((12, y + 4), f"o par {k} ({cond})", fill=(230, 230, 230), font=f)
            for j, im in enumerate((a8, a24)):
                if im is not None:
                    img.paste(im.resize((largura, int(im.height * largura / im.width))).crop((0, 0, largura, alto)), (10 + j * (largura + 10), y + 26))
            if a24 is not None:
                w, h = a24.size
                rec = a24.crop((w // 4, h // 4, 3 * w // 4, 3 * h // 4)).resize((largura, alto), Image.NEAREST)
                img.paste(rec, (10 + 2 * (largura + 10), y + 26))
        arq = os.path.join(saida, f"prancha_v2p2_reais_{parte}.jpg")
        img.save(arq, quality=82)
        print("a prancha:", arq)
    filas = [ultima(f"v2_vn48_fila{k}") for k in range(1, 7)] + [ultima("v2_vn48_todas"), ultima("v2_noite48_todas")]
    filas = [x for x in filas if x is not None]
    if filas:
        alto = int(largura * 9 / 16)
        img = Image.new("RGB", (2 * largura + 30, ((len(filas) + 1) // 2) * (alto + 10) + 44), (20, 20, 22))
        ImageDraw.Draw(img).text((12, 10), "V2-p2: a vitrine de 48 com a visão noturna (só a forma), fileira a fileira; as 48; as 48 sem ela",
                                 fill=(230, 230, 230), font=ft)
        for i, im in enumerate(filas):
            img.paste(im.resize((largura, int(im.height * largura / im.width))).crop((0, 0, largura, alto)),
                      (10 + (i % 2) * (largura + 10), 44 + (i // 2) * (alto + 10)))
        arq = os.path.join(saida, "prancha_v2p2_vn48.jpg")
        img.save(arq, quality=82)
        print("a prancha:", arq)
    return 0


def pecas_prancha(saida):
    """A prancha das PEÇAS das famílias (o lab, antes do jogo): cada uma em 3/4, as faces sombreadas, no tamanho do desenho."""
    sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    from criaturas import corpo as CP
    from criaturas import partes_base as PB
    pecas = PB.todas()
    col, cel = 9, 150
    img = Image.new("RGB", (col * cel, ((len(pecas) + col - 1) // col) * cel + 40), FUNDO)
    d = ImageDraw.Draw(img)
    f = _fonte(11)
    d.text((10, 8), f"V2-p2: as {len(pecas)} peças das 10 famílias (em 3/4; a escala de cada uma enche o quadro)", fill=TEXTO, font=_fonte(18))
    ry, rx = math.radians(35), math.radians(-25)
    R = np.array([[math.cos(ry), 0, math.sin(ry)], [0, 1, 0], [-math.sin(ry), 0, math.cos(ry)]])
    R = np.array([[1, 0, 0], [0, math.cos(rx), -math.sin(rx)], [0, math.sin(rx), math.cos(rx)]]) @ R
    luz = np.array([0.4, -0.8, -0.45])
    luz = luz / np.linalg.norm(luz)
    faces = ((0, 1, 3, 2), (4, 5, 7, 6), (0, 1, 5, 4), (2, 3, 7, 6), (0, 2, 6, 4), (1, 3, 7, 5))
    for i, p in enumerate(pecas):
        raiz = CP.montar(PB.bbmodel(p))
        caixas = [c for _n, _b, c in CP.cantos_no_modelo(raiz)]
        pts = np.concatenate(caixas) @ R.T
        mn, mx = pts.min(axis=0), pts.max(axis=0)
        k = (cel - 40) / max(1e-6, max(mx[0] - mn[0], mx[1] - mn[1]))
        cx, cy = (i % col) * cel + cel / 2, (i // col) * cel + 40 + (cel - 20) / 2
        poligonos = []
        for c in caixas:
            q = c @ R.T
            centro = q.mean(axis=0)
            for fc in faces:
                v = q[list(fc)]
                n = np.cross(v[1] - v[0], v[2] - v[0])
                if np.linalg.norm(n) < 1e-9:
                    continue
                n = n / np.linalg.norm(n)
                if np.dot(n, v.mean(axis=0) - centro) < 0:
                    n = -n
                if n[2] > 0:                          # a câmera olha para +z: a face que aponta para ela tem o n z negativo
                    continue
                tom = int(60 + 120 * max(0.0, float(np.dot(n, -luz))))
                poligonos.append((float(v[:, 2].mean()), [(cx + (a - (mn[0] + mx[0]) / 2) * k, cy + (b - (mn[1] + mx[1]) / 2) * k) for a, b in v[:, :2]], tom))
        for _z, pol, tom in sorted(poligonos, key=lambda t: -t[0]):
            d.polygon(pol, fill=(tom, tom - 8, tom - 12), outline=(20, 20, 20))
        d.text(((i % col) * cel + 6, (i // col) * cel + 40 + cel - 18), p.nome, fill=TEXTO, font=f)
    arq = os.path.join(saida, "prancha_v2p2_pecas.png")
    img.save(arq)
    print("a prancha das peças:", arq)
    return 0


def main(argv):
    if not argv or argv[0].startswith("--") and argv[0] not in ("--fotos", "--pecas"):
        print(__doc__)
        return 2
    if argv[0] == "--pecas":
        return pecas_prancha(argv[argv.index("--saida") + 1] if "--saida" in argv else SAIDA)
    if argv[0] == "--fotos":
        return fotos(argv[1], argv[argv.index("--saida") + 1] if "--saida" in argv else SAIDA)
    pasta = argv[0]
    saida = argv[argv.index("--saida") + 1] if "--saida" in argv else SAIDA
    os.makedirs(saida, exist_ok=True)
    dados = json.load(open(os.path.join(pasta, "arvores_v2p2.json"), encoding="utf-8"))["criaturas"]
    n = len(dados)
    # 1. a prancha das silhuetas
    col, cel_w, cel_h = 5, 330, 150
    linhas = (n + col - 1) // col
    img = Image.new("RGB", (col * cel_w, linhas * cel_h + 40), FUNDO)
    d = ImageDraw.Draw(img)
    f, ft = _fonte(11), _fonte(18)
    d.text((10, 8), f"V2-p2: {n} criaturas, rastejando (a pose de partida), de lado e de frente; a régua é o jogador de 1,8 m", fill=TEXTO, font=ft)
    mascaras, alturas, larguras = [], [], []
    for i, cr in enumerate(dados):
        cx, cy = (i % col) * cel_w, (i // col) * cel_h + 40
        partes = cr["poses"]["pose_rastejar"]
        caixas = [no_mundo(c, cr["escala"]) for c in cantos(partes, 0)]
        chao_y = cy + cel_h - 22
        d.line([(cx + 6, chao_y), (cx + cel_w - 6, chao_y)], fill=(160, 156, 150))
        d.rectangle([cx + 8, chao_y - 1.8 * PX_M, cx + 8 + 0.6 * PX_M * 0.5, chao_y], fill=REGUA)
        desenhar(d, caixas, "lado", (cx + 95, chao_y), PX_M, TINTA)
        desenhar(d, caixas, "frente", (cx + 245, chao_y), PX_M, TINTA)
        todos = np.concatenate(caixas)
        alturas.append(float(todos[:, 1].max()))
        larguras.append(float(todos[:, 0].max() - todos[:, 0].min()))
        d.text((cx + 6, cy + cel_h - 18), f"{cr['semente']}  {cr['plano'].lower()}  x{cr['escala']:.2f}  {cr['bracos']} braços"
               + ("  (volta)" if cr["volta"] else ""), fill=TEXTO, font=f)
        mascaras.append(mascara([no_mundo(c, cr["escala"]) for c in cantos(partes, 2)]))
    arq = os.path.join(saida, "prancha_v2p2_silhuetas.png")
    img.save(arq)
    img.convert("RGB").resize((img.width // 2, img.height // 2), Image.LANCZOS).save(arq.replace(".png", ".jpg"), quality=80)
    # 2. a semelhança de longe
    iou = np.zeros((n, n))
    for a in range(n):
        for b in range(a + 1, n):
            u = np.logical_or(mascaras[a], mascaras[b]).sum()
            iou[a, b] = iou[b, a] = np.logical_and(mascaras[a], mascaras[b]).sum() / max(1, u)
    pares = sorted(((iou[a, b], a, b) for a in range(n) for b in range(a + 1, n)), reverse=True)
    acima = sum(1 for v, _a, _b in pares if v > 0.8)
    vals = np.array([v for v, _a, _b in pares])
    print(f"as silhuetas de longe (o nível 2, de lado, {n} criaturas, {len(pares)} pares): a IoU mediana {np.median(vals):.3f}, o p95 "
          f"{np.percentile(vals, 95):.3f}, a maior {vals.max():.3f}; os pares acima de 0,8: {acima} ({100.0 * acima / len(pares):.2f}%)")
    print(f"a altura (m): {min(alturas):.2f} a {max(alturas):.2f}; a largura de frente (m): {min(larguras):.2f} a {max(larguras):.2f}")
    print("os 12 pares mais parecidos (os índices da prancha e a IoU):", ", ".join(f"{a}-{b} ({v:.2f})" for v, a, b in pares[:12]))
    # 3. os 12 pares mais parecidos
    pw, ph = 2 * 300, 150
    img2 = Image.new("RGB", (2 * pw, 6 * ph + 40), FUNDO)
    d2 = ImageDraw.Draw(img2)
    d2.text((10, 8), "V2-p2: os 12 pares de silhueta mais parecidos de longe (o nível 2, de lado; a IoU)", fill=TEXTO, font=ft)
    for k, (v, a, b) in enumerate(pares[:12]):
        cx, cy = (k % 2) * pw, (k // 2) * ph + 40
        chao_y = cy + ph - 22
        for j, idx in enumerate((a, b)):
            cr = dados[idx]
            caixas = [no_mundo(c, cr["escala"]) for c in cantos(cr["poses"]["pose_rastejar"], 2)]
            desenhar(d2, caixas, "lado", (cx + 80 + j * 290, chao_y), PX_M, TINTA)
            d2.text((cx + 10 + j * 290, cy + ph - 18), f"{cr['semente']} {cr['plano'].lower()}", fill=TEXTO, font=f)
        d2.text((cx + 250, cy + 6), f"IoU {v:.2f}", fill=(150, 30, 30), font=f)
    arq2 = os.path.join(saida, "prancha_v2p2_pares.png")
    img2.save(arq2)
    img2.resize((img2.width // 2, img2.height // 2), Image.LANCZOS).save(arq2.replace(".png", ".jpg"), quality=80)
    print("as pranchas:", arq, arq2)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
