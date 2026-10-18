# -*- coding: utf-8 -*-
"""A PÓS-PRODUÇÃO dos vídeos (17/10/2026): o filtro VHS, os clarões, as falhas nos cortes, a legenda, o encerramento, o @ do dono,
o som e o vídeo final. Python (numpy, Pillow) e ffmpeg; nada de programa de edição.

    python lab/video/pos.py vhs ENTRADA.png SAIDA.png [QUADRO]      testa o VHS num quadro
    python lab/video/pos.py reel-01                                  monta o Reel 01 inteiro (os quadros, o som, o mp4)
    python lab/video/pos.py reel-01 Q0 Q1                            refaz só os quadros prontos de Q0 a Q1 (sem o mp4)
    python lab/video/pos.py codificar                                só os dois mp4, dos quadros prontos e do som atual
    python lab/video/pos.py fim QUADRO SAIDA.png                     testa um quadro do encerramento

O Reel 01 (docs/video/reel-01-devils-den.md): 24 quadros/s, 956 quadros (0 a 955 = 39,8 s). Cada plano é renderizado com os
números de quadro do vídeo final (o plano que cobre os quadros 274 a 341 grava f_0274 a f_0341), então a montagem só procura o
quadro na pasta do plano que o cobre (PLANOS).

O VHS (o pedido do dono: "recursos escassos"): a imagem amaciada como a fita (a resolução horizontal da luminância cai a ~1/2 e a
da cor a ~1/6), a cor deslocada para a direita, as linhas de varredura, o ruído, a faixa de chiado no pé da imagem (a troca da
cabeça), o tremor de linha e, nos cortes, a falha de "tracking" (faixas que escorregam por 2 ou 3 quadros).
"""
import json
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageFilter
from scipy.ndimage import gaussian_filter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import titulos as T  # noqa: E402

VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
FPS = 24
W, H = 1080, 1920


# ------------------------------------------------------------------------------------------- o VHS
def _yuv(rgb):
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    y = 0.299 * r + 0.587 * g + 0.114 * b
    u = -0.147 * r - 0.289 * g + 0.436 * b
    v = 0.615 * r - 0.515 * g - 0.100 * b
    return y, u, v


def _rgb(y, u, v):
    r = y + 1.140 * v
    g = y - 0.395 * u - 0.581 * v
    b = y + 2.032 * u
    return np.stack([r, g, b], -1)


def _borra_h(a, k):
    """Borrão horizontal (média móvel de k pixels), linha por linha."""
    if k <= 1:
        return a
    k = k | 1                       # ímpar (⛑ com k par a saída ganhava uma coluna)
    c = np.cumsum(np.pad(a, ((0, 0), (k // 2 + 1, k // 2)), mode="edge"), axis=1)
    return (c[:, k:] - c[:, :-k]) / k


def vhs(img, quadro, intensidade=1.0, corte=0.0, semente=0):
    """O quadro (float 0..1, H x W x 3) com o VHS. 'corte' de 0 a 1: a força da falha de tracking (perto de um corte)."""
    rng = np.random.default_rng(semente * 100003 + quadro)
    h, w = img.shape[:2]
    y, u, v = _yuv(img)
    # a fita: a luminância perde detalhe na horizontal; a cor perde muito mais, e anda para a direita
    y = _borra_h(y, int(3 * intensidade) + 1)
    u = np.roll(_borra_h(u, int(15 * intensidade) + 1), int(5 * intensidade), axis=1)
    v = np.roll(_borra_h(v, int(15 * intensidade) + 1), int(4 * intensidade), axis=1)
    # o tremor de linha: cada linha anda um pouco (o "jitter" da fita), mais forte no corte
    desl = (rng.normal(0, 0.35 + 6 * corte, h) * intensidade).astype(int)
    if corte > 0:
        # as faixas que escorregam: 2 a 4 faixas de 20 a 120 linhas, deslocadas de 20 a 120 px
        for _ in range(int(2 + 2 * corte)):
            a = int(rng.integers(0, h - 140))
            b = a + int(rng.integers(20, 120))
            desl[a:b] += int(rng.integers(-120, 120) * corte)
    if np.any(desl):
        idx = (np.arange(w)[None, :] - desl[:, None]) % w
        rows = np.arange(h)[:, None]
        y, u, v = y[rows, idx], u[rows, idx], v[rows, idx]
    # o ruído (o chiado fino da fita) e as linhas de varredura (~480 linhas no quadro todo)
    y = y + rng.normal(0, 0.022 * intensidade, (h, w))
    linhas = 1.0 - 0.045 * intensidade * (0.5 + 0.5 * np.sin(np.arange(h) * (2 * math.pi / 4.0)))
    y = y * linhas[:, None]
    # a faixa de chiado no pé (a troca da cabeça): as últimas ~18 linhas deslocadas e com ruído forte
    pe = int(18 * intensidade)
    if pe > 0:
        y[-pe:] = np.roll(y[-pe:], int(rng.integers(8, 40)), axis=1) + rng.normal(0, 0.12, (pe, w))
    # os riscos brancos soltos (o "dropout"), raros
    for _ in range(int(rng.poisson(0.6 * intensidade + 4 * corte))):
        ly = int(rng.integers(0, h))
        lx = int(rng.integers(0, w - 200))
        y[ly:ly + 2, lx:lx + int(rng.integers(30, 220))] += 0.5
    out = _rgb(y, u, v)
    # a cor da fita: preto levantado, um pouco menos de saturação, quente
    cinza = out.mean(axis=-1, keepdims=True)
    out = cinza + (out - cinza) * (1 - 0.12 * intensidade)
    out = out * (1 - 0.06 * intensidade) + 0.035 * intensidade
    out[..., 0] *= 1.0 + 0.02 * intensidade
    out[..., 2] *= 1.0 - 0.03 * intensidade
    # a vinheta
    yy, xx = np.mgrid[0:h, 0:w]
    r = np.sqrt(((xx - w / 2) / (w / 2)) ** 2 + ((yy - h / 2) / (h / 2)) ** 2)
    out *= (1 - 0.28 * intensidade * np.clip(r - 0.55, 0, 1) ** 1.5)[..., None]
    return np.clip(out, 0, 1)


# ------------------------------------------------------------------------------------------- o encerramento (quadros 819 a 955)
FOTO_FIM = r"C:\Users\pedro\.devilsden-build-video\run\screenshots_rodada1\vid_fim_torre.png"
F_FIM0, F_FIM1 = 819, 955
BATIDA = 0.70948 * FPS           # quadros por batida (17,03)
_cache = {}


def _fundo_fim():
    """A foto real do jogo (o sol do fim da tarde atrás das torres, a instância do vídeo, 17/10/2026), em pé (9:16 em volta do
    sol), do tamanho do vídeo, desfocada e escurecida. Guardada uma vez."""
    if "fundo" not in _cache:
        im = Image.open(FOTO_FIM).convert("RGB")
        w, h = im.size
        cw = int(h * 9 / 16)
        cx = int(w * 0.265)
        x0 = max(0, min(w - cw, cx - cw // 2))
        im = im.crop((x0, 0, x0 + cw, h)).resize((int(W * 1.12), int(H * 1.12)), Image.LANCZOS)
        im = im.filter(ImageFilter.GaussianBlur(22))
        _cache["fundo"] = np.asarray(im, np.float32) / 255.0
    return _cache["fundo"]


def _escala_rgba(img, k):
    if abs(k - 1.0) < 1e-3:
        return img
    h, w = img.shape[:2]
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8), "RGBA")
    im = im.resize((max(1, int(w * k)), max(1, int(h * k))), Image.NEAREST)
    return np.asarray(im, np.float32) / 255.0


def _brilho(img_rgba, raio, forca, cor, chave=None):
    """O halo (o brilho em volta), pela máscara do alfa desfocada. A tela cresce 4 raios de cada lado ANTES do desfoque, e o halo
    sai maior que a imagem, com o mesmo centro (cole-o centrado como ela): na tela do tamanho da imagem a luz batia na borda e
    aparecia cortada num quadrado (o dono viu no Reel 01, 18/10/2026). O desfoque é em ponto flutuante, para o fim da luz não
    virar degraus. 'chave' guarda o desfoque para os quadros seguintes (só quando o alfa não muda com ela)."""
    if chave is not None and ("halo", chave) in _cache:
        a = _cache[("halo", chave)]
    else:
        m = int(math.ceil(4 * raio)) + 2
        a = gaussian_filter(np.pad(img_rgba[..., 3].astype(np.float32), m), raio)
        if chave is not None:
            _cache[("halo", chave)] = a
    out = np.zeros(a.shape + (4,), np.float32)
    out[..., :3] = cor
    out[..., 3] = np.clip(a * forca, 0, 1)
    return out


def encerramento(q):
    """O quadro q (819 a 955) do encerramento, sem o VHS e sem o @ (a montagem põe os dois)."""
    t = (q - F_FIM0) / FPS
    fundo = _fundo_fim()
    # o zoom lento do fundo (de 1,0 a 1,06) e o escurecido
    k = 1.0 + 0.06 * (q - F_FIM0) / (F_FIM1 - F_FIM0)
    fh, fw = fundo.shape[:2]
    ch, cw = int(H * 1.12 / k), int(W * 1.12 / k)
    y0, x0 = (fh - ch) // 2, (fw - cw) // 2
    base = np.asarray(Image.fromarray((fundo[y0:y0 + ch, x0:x0 + cw] * 255).astype(np.uint8)).resize((W, H), Image.BILINEAR),
                      np.float32) / 255.0 * 0.42
    # a batida: o pulso (1 na batida, cai em ~6 quadros)
    fase = ((q - F_FIM0) % BATIDA) / BATIDA
    pulso = math.exp(-fase * 6.0)
    # o trifólio: entra no tranco (de 1,25 a 1) e gira devagar; o brilho pulsa
    if "trifolio" not in _cache:
        _cache["trifolio"] = T.simbolo_radioativo(620)
    entra = min(1.0, (q - F_FIM0) / 6.0)
    esc = 1.25 - 0.25 * (1 - (1 - entra) ** 3)
    tri = Image.fromarray((_cache["trifolio"] * 255).astype(np.uint8), "RGBA").rotate(-(q - F_FIM0) * 0.35, Image.BICUBIC)
    tri = np.asarray(tri, np.float32) / 255.0
    tri = _escala_rgba(tri, esc)
    cy = 770
    # o halo: o alfa do símbolo é o disco inteiro, que não muda ao girar; o desfoque fica guardado por escala
    halo = _brilho(tri, 28, 0.55 + 0.45 * pulso, (1.0, 0.8, 0.2), chave=("trifolio", 28, round(esc, 4)))
    T.cola(base, halo, (W - halo.shape[1]) // 2, cy - halo.shape[0] // 2, opacidade=entra)
    T.cola(base, tri, (W - tri.shape[1]) // 2, cy - tri.shape[0] // 2, opacidade=entra)
    # a caveira: os olhos verdes acendem na batida
    verde = (0.30 + 0.5 * pulso, 1.0, 0.20 + 0.3 * pulso)
    cav = T.caveira_rgba(16, olho=verde)
    cav = _escala_rgba(cav, esc)
    T.cola(base, cav, (W - cav.shape[1]) // 2, cy - cav.shape[0] // 2 + 22, opacidade=entra)
    # o título: o "MINECRAFT" e o "DEVILS DEN" com o sangue escorrendo
    t1 = T.texto_rgba("MINECRAFT", 12, (0.95, 0.95, 0.93))
    a1 = min(1.0, max(0.0, (q - F_FIM0 - 2) / 5.0))
    T.cola(base, t1, (W - t1.shape[1]) // 2, 1135, opacidade=a1)
    if "devils" not in _cache:
        t2 = T.texto_rgba("DEVILS DEN", 16, (0.70, 0.04, 0.06), sombra=(0.16, 0.0, 0.0))
        _cache["devils"] = (t2, T.gotas(T.mascara_do_texto("DEVILS DEN"), 16, n=13))
    t2, gs = _cache["devils"]
    a2 = min(1.0, max(0.0, (q - F_FIM0 - 4) / 5.0))
    camada = np.zeros((H, W, 4), np.float32)
    x2, y2 = (W - t2.shape[1]) // 2, 1255
    camada[y2:y2 + t2.shape[0], x2:x2 + t2.shape[1]] = t2
    T.desenha_gotas(camada, (x2, y2), gs, 16, min(1.0, max(0.0, (q - F_FIM0 - 6) / 70.0)))
    camada[..., 3] *= a2
    T.cola(base, camada, 0, 0)
    # o "Disponível em breve na CurseForge"
    t3 = T.texto_rgba("Disponível em breve na CurseForge", 5, (0.93, 0.93, 0.90))
    a3 = min(1.0, max(0.0, (q - F_FIM0 - 18) / 8.0))
    T.cola(base, t3, (W - t3.shape[1]) // 2, 1418, opacidade=a3)
    # o branco do tranco (os 3 primeiros quadros) e o escuro do fim (os 14 últimos)
    if q - F_FIM0 < 3:
        base = base + (1.0 - (q - F_FIM0) / 3.0) * 0.85
    escuro = max(0.0, (q - (F_FIM1 - 14)) / 14.0)
    base = base * (1.0 - escuro)
    return np.clip(base, 0, 1)


def _com_marca(img):
    """O @ do dono por cima (nítido, depois do VHS: a autoria legível em todo quadro)."""
    if "marca" not in _cache:
        _cache["marca"] = T.marca_do_dono(W, H)
    out = img.copy()
    T.cola(out, _cache["marca"], 0, 0)
    return out


# ------------------------------------------------------------------------------------------- a montagem do Reel 01
PASTA_R1 = os.path.join(VIDEO, "reel-01")
# os cortes do corpo (a batida de cada plano): a falha de fita nos 2 primeiros quadros de cada um
CORTES = [274, 342, 376, 410, 479, 547, 615, 632, 649, 666, 683, 717, 751]
F_CLARAO = 132
F_ONDA = 250


def _fonte_do_quadro(q):
    if q < 274:
        return os.path.join(PASTA_R1, "quadros", "intro", f"i_{q:04d}.png")
    if q < F_FIM0:
        return os.path.join(PASTA_R1, "quadros", "corpo", f"f_{q:04d}.png")
    return None


def _legenda(img, q):
    """A legenda do compasso 1 (proposta do agente, para deixar claro o "nada inventado"): no alto, fora da faixa do Instagram."""
    a0, a1 = 280, 336
    if not (a0 <= q <= a1):
        return img
    alfa = min(1.0, (q - a0) / 6.0, (a1 - q) / 6.0)
    if "legenda" not in _cache:
        _cache["legenda"] = T.texto_rgba("Tudo gerado pelo próprio jogo", 5, (0.96, 0.95, 0.92))
    t = _cache["legenda"]
    out = img.copy()
    T.cola(out, t, (W - t.shape[1]) // 2, 300, opacidade=0.92 * alfa)
    return out


def quadro_final(q, anterior=None):
    """O quadro q do vídeo pronto (float RGB, 1080 x 1920)."""
    fonte = _fonte_do_quadro(q)
    if fonte is None:
        img = encerramento(q)
        img = vhs(img, q, intensidade=0.55, corte=1.0 if q - F_FIM0 < 2 else 0.0)
        return _com_marca(img)
    if os.path.exists(fonte) and os.path.getsize(fonte) > 20000:
        img = ler(fonte)
        if img.shape[:2] != (H, W):
            img = np.asarray(Image.fromarray((img * 255).astype(np.uint8)).resize((W, H), Image.LANCZOS), np.float32) / 255.0
    else:
        print(f"  ⚠ falta o quadro {q} ({fonte}): repito o anterior")
        img = anterior if anterior is not None else np.zeros((H, W, 3), np.float32)
    corte = 0.0
    for c in CORTES:
        if 0 <= q - c < 2:
            corte = 1.0 - 0.45 * (q - c)
    # a introdução: o clarão (5,5 s), o branco da onda (de 250 a 262) e a fita que falha até o corte (262 a 273)
    if F_CLARAO <= q < F_CLARAO + 10:
        img = img + (1.0 - (q - F_CLARAO) / 10.0) ** 2 * 0.75
    if F_ONDA <= q < 274:
        if q < 256:
            img = img + ((q - F_ONDA + 1) / 6.0) * 1.2
        elif q < 263:
            img = np.ones_like(img) * 0.98
        else:
            img = np.ones_like(img) * max(0.0, 1.0 - (q - 262) / 6.0)
            corte = 1.0
    img = np.clip(img, 0, 1)
    img = vhs(img, q, intensidade=1.0, corte=corte)
    img = _legenda(img, q)
    return _com_marca(img)


def montar_reel01(q0=0, q1=955):
    pasta = os.path.join(PASTA_R1, "quadros", "final")
    os.makedirs(pasta, exist_ok=True)
    anterior = None
    for q in range(q0, q1 + 1):
        fonte = _fonte_do_quadro(q)
        img = quadro_final(q, anterior)
        if fonte is not None and os.path.exists(fonte):
            anterior = ler(fonte)
        gravar(img, os.path.join(pasta, f"v_{q:04d}.png"))
        if q % 50 == 0:
            print("quadro", q)
    return pasta


def codificar(pasta_quadros, som, saida):
    """O mp4 do Instagram. CRF 21 com teto de 16 Mbps: o chiado do VHS, novo a cada quadro, quase não comprime, e o CRF 17 deu
    385 MB no Reel 01; assim deu 74 MB, que o Instagram recomprime de qualquer jeito (18/10/2026)."""
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-framerate", str(FPS), "-i", os.path.join(pasta_quadros, "v_%04d.png"), "-i", som,
                    "-c:v", "libx264", "-preset", "slow", "-crf", "21", "-maxrate", "16M", "-bufsize", "32M",
                    "-pix_fmt", "yuv420p", "-profile:v", "high", "-level", "4.2",
                    "-c:a", "aac", "-b:a", "256k", "-ar", "48000", "-shortest", "-movflags", "+faststart", saida], check=True)


def codificar_reel01():
    """Os dois mp4 do Reel 01 (com e sem a música) dos quadros prontos e do som de trabalho, na pasta da entrega."""
    destino = os.path.join(r"C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den", "docs", "video", "reels",
                           "reel-01-devils-den")
    os.makedirs(destino, exist_ok=True)
    pasta = os.path.join(PASTA_R1, "quadros", "final")
    codificar(pasta, os.path.join(PASTA_R1, "som", "som_com_musica.wav"), os.path.join(destino, "reel-01-devils-den.mp4"))
    codificar(pasta, os.path.join(PASTA_R1, "som", "som_sem_musica.wav"), os.path.join(destino, "reel-01-devils-den-sem-musica.mp4"))
    print("vídeos em", destino)


def ler(caminho):
    return np.asarray(Image.open(caminho).convert("RGB"), np.float32) / 255.0


def gravar(img, caminho):
    Image.fromarray((np.clip(img, 0, 1) * 255 + 0.5).astype(np.uint8)).save(caminho)


def main():
    if len(sys.argv) >= 4 and sys.argv[1] == "vhs":
        img = ler(sys.argv[2])
        q = int(sys.argv[4]) if len(sys.argv) > 4 else 0
        gravar(vhs(img, q), sys.argv[3])
        print("ok", sys.argv[3])
        return
    if len(sys.argv) >= 4 and sys.argv[1] == "fim":
        # testa um quadro do encerramento (com o VHS leve e o @): python lab/video/pos.py fim QUADRO SAIDA.png
        q = int(sys.argv[2])
        img = vhs(encerramento(q), q, intensidade=0.55, corte=1.0 if q - F_FIM0 < 2 else 0.0)
        img = _com_marca(img)
        gravar(img, sys.argv[3])
        print("ok", sys.argv[3])
        return
    if len(sys.argv) >= 2 and sys.argv[1] == "reel-01":
        q0 = int(sys.argv[2]) if len(sys.argv) > 2 else 0
        q1 = int(sys.argv[3]) if len(sys.argv) > 3 else 955
        montar_reel01(q0, q1)
        if q0 == 0 and q1 == 955:
            codificar_reel01()
        return
    if len(sys.argv) >= 2 and sys.argv[1] == "codificar":
        # só os dois mp4, dos quadros prontos e do som atual (depois de refazer um trecho ou de trocar o som)
        codificar_reel01()
        return
    print(__doc__)


if __name__ == "__main__":
    main()
