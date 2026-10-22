# -*- coding: utf-8 -*-
"""A PÓS-PRODUÇÃO do Trailer 2 (22/10/2026): a montagem na grade das batidas, o aviso, o glitch de câmera velha, o letreiro, o @
do dono, o som e o vídeo final. Python (numpy, Pillow) e ffmpeg, como o Reel 01 (lab/video/pos.py).

    python lab/video/pos_t2.py                  monta tudo (os quadros, o som, os dois mp4)
    python lab/video/pos_t2.py quadros Q0 Q1    refaz só os quadros finais de Q0 a Q1
    python lab/video/pos_t2.py som              só o som (com e sem a música)
    python lab/video/pos_t2.py codificar        só os dois mp4
    python lab/video/pos_t2.py teste Q SAIDA    um quadro final, para conferir

A música é a do dono, "Falling Down" (Ghostemane), medida em 22/10/2026 (o fluxo espectral, sem ouvir): ~159,0 batidas por
minuto (0,37736 s por batida, 9,057 quadros); as batidas da grade caem em 172,110 + k x 0,37736 s. De 170 a 181 s a música para
e só dá uma pancada a cada 8 batidas (172,11, 175,13, 178,15, 181,17 s); de 181 s ela volta e cresce; a virada (a música inteira)
entra em 193,24 s, a batida 56 da grade. O trailer começa na pancada da batida 8 (175,13 s): o gancho e a rua no quase silêncio
das pancadas, cada plano de 8 batidas; o vidro estoura na virada; os interiores cortam a cada compasso (4 batidas); os insertos
a cada 2; o bar no embalo; o letreiro na batida 120.

Os quadros vêm do render (trailer-02\\quadros\\<locação>\\f_NNNN.png, numerados no tempo do roteiro). A montagem pega de cada
plano o trecho que cabe nas batidas dele (a ação importante ancorada numa batida: a tampa que bate, o vidro que estoura).
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageFilter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pos as P  # noqa: E402
import som as S  # noqa: E402
import titulos as T  # noqa: E402

PASTA = os.path.join(P.VIDEO, "trailer-02")
# a música do dono (veio dos Downloads em 22/10/2026; a cópia de trabalho fica aqui: a dos Downloads sumiu no meio da pós)
MUSICA = os.path.join(PASTA, "musica.mp3")
FPS, W, H = 24, 1080, 1920
G0, BAT = 172.110, 60.0 / 159.0          # a grade: a batida k em G0 + k x BAT (s, na música)
M = G0 + 8 * BAT - 0.05                  # o segundo da música no quadro 0 (50 ms antes da pancada, para não comer o ataque)
K_FIM = 132                              # a música some e o vídeo acaba na batida 132


def tq(k):
    """O quadro do vídeo final da batida k."""
    return int(round((G0 + k * BAT - M) * FPS))


N = tq(K_FIM)
QB = BAT * FPS                           # quadros por batida (9,057)

# o plano: a locação do render, a 1ª e a última batida, (o quadro do render, a batida onde ele cai); None = o trecho do meio
LOC = {1: "palco", 2: "palco", 3: "palco", 4: "palco", 5: "palco", 6: "palco", 7: "comercio", 8: "escola2", 9: "banco2",
       10: "shopping2", 11: "palco", 12: "cabeleireiro2", 13: "centro", 14: "centro", 15: "centro", 16: "bar"}
CORTES = [
    (1, 8, 16, (0, None)),        # a garrafa rolando; a pancada de 178 s no corte
    (2, 16, 24, (72, 16)),        # a grua e a rajada
    (3, 24, 32, (168, 24)),       # a porta (a música volta em 181,17 s, o corte)
    (4, 32, 39.5, (240, 32)),     # o porta-malas sobe
    (5, 39.5, 48.5, (370, 46)),   # a tampa bate na batida 46
    (6, 48.5, 58, (466, 56)),     # os golpes a cada 2 batidas; o vidro estoura na virada (batida 56)
    (7, 58, 62, None),            # a farmácia
    (8, 62, 66, None),            # a escola
    (9, 66, 70, None),            # o banco
    (10, 70, 74, None),           # o shopping
    (11, 74, 78, None),           # a lavanderia
    (12, 78, 82, None),           # o cabeleireiro
    (13, 82, 88, None),           # o mercado saqueado
    (14, 88, 96, (888 - 72, 88)), # a igreja (os 72 quadros dela)
    (15, 96, 98, (888, 96)),      # os 4 insertos, 2 batidas cada
    (15, 98, 100, (906, 98)),
    (15, 100, 102, (924, 100)),
    (15, 102, 104, (942, 102)),
    (16, 104, 120, (960, 104)),   # o bar da última rodada
]
K_BORRA = (112, 116)      # o bar borra da batida 112 à 116 (a câmera chegando na mesa; a garrafa tomba depois, já no borrado)
K_LETREIRO = 114          # o letreiro surge por cima do bar que borra
K_ESTOURO = 120           # a garrafa se espatifa (só o som, de fundo)
RENDER = {1: (0, 71), 2: (72, 155), 3: (156, 239), 4: (240, 311), 5: (312, 395), 6: (396, 491), 7: (492, 539), 8: (540, 587),
          9: (588, 635), 10: (636, 683), 11: (684, 719), 12: (720, 755), 13: (756, 815), 14: (816, 887), 15: (888, 959),
          16: (960, 1103)}
_cache = {}


def mapa():
    """Para cada quadro do vídeo: (o plano, o quadro do render) ou None (o letreiro); e os quadros de corte."""
    m, cortes = [None] * N, []
    for n, k0, k1, anc in CORTES:
        a, b = (0 if k0 == 8 else tq(k0)), tq(k1)
        cortes.append(a)
        ra, rb = RENDER[n] if n != 15 else (anc[0], anc[0] + 17)    # cada inserto só nos 18 quadros dele
        if anc is None:
            s0 = ra + max(0, (rb - ra + 1 - (b - a)) // 2)
        elif anc[1] is None:
            s0 = anc[0]
        else:
            s0 = anc[0] - (tq(anc[1]) - a) if anc[1] != k0 else anc[0]
        for q in range(a, b):
            m[q] = (n, min(rb, max(ra, s0 + q - a)))
    cortes.append(tq(K_LETREIRO))
    return m, cortes


def saida_do_render(n, s):
    """O quadro do vídeo onde o quadro s do render (plano n) aparece (o primeiro), ou None."""
    for q, v in enumerate(mapa()[0]):
        if v == (n, s):
            return q
    return None


# ------------------------------------------------------------------------------------------- o glitch da câmera velha
def _rajadas(cortes):
    """Os quadros com o defeito: em corte sim, corte não (2 a 3 quadros), e solto a cada 2 a 4 s (1 a 4 quadros). Fixo pela semente."""
    rng = np.random.default_rng(20261022)
    f = {}
    for i, c in enumerate(cortes):
        if i % 2 == 1 or c == tq(56) or c == tq(K_LETREIRO):
            for j in range(int(rng.integers(2, 4))):
                f[c + j] = 1.0 - 0.3 * j
    q = int(rng.integers(30, 60))
    while q < N - 30:
        if q > 72:                                            # o aviso fica limpo
            for j in range(int(rng.integers(1, 5))):
                f.setdefault(q + j, float(rng.uniform(0.45, 0.9)))
        q += int(rng.integers(48, 100))
    return f


def glitch(img, q, forca):
    """O defeito de uma câmera velha: faixas que escorregam de lado, a cor que separa, a imagem que pula na vertical, linhas
    que somem e o brilho que pisca."""
    rng = np.random.default_rng(q * 7919 + 13)
    out = img.copy()
    for _ in range(int(3 + 7 * forca)):                      # as faixas que escorregam
        y = int(rng.integers(0, H - 8))
        h = int(rng.integers(6, 90))
        out[y:y + h] = np.roll(out[y:y + h], int(rng.integers(-60, 60) * forca), axis=1)
    d = int(4 + 12 * forca)                                   # a cor separada
    out[..., 0] = np.roll(out[..., 0], d, axis=1)
    out[..., 2] = np.roll(out[..., 2], -d, axis=1)
    if rng.random() < 0.5 * forca:                            # o pulo na vertical
        out = np.roll(out, int(rng.integers(-40, 40)), axis=0)
    for _ in range(int(2 + 6 * forca)):                       # as linhas que somem (pretas ou estouradas)
        y = int(rng.integers(0, H - 3))
        out[y:y + int(rng.integers(1, 4))] = 0.0 if rng.random() < 0.6 else 0.95
    blocos = rng.random() < 0.6 * forca                        # os blocos da compressão
    if blocos:
        for _ in range(int(4 * forca) + 1):
            x, y = int(rng.integers(0, W - 120)), int(rng.integers(0, H - 60))
            w, h = int(rng.integers(40, 160)), int(rng.integers(16, 60))
            out[y:y + h, x:x + w] = out[y:y + h, x:x + w].mean((0, 1))
    return np.clip(out * (1.0 + float(rng.uniform(-0.18, 0.22)) * forca), 0, 1)


def grao(img, q):
    """O grão leve e o canto um pouco mais escuro: a câmera velha o tempo todo, sem virar VHS."""
    if "vinheta" not in _cache:
        yy, xx = np.mgrid[0:H, 0:W]
        r = np.hypot((xx - W / 2) / (W / 2), (yy - H / 2) / (H / 2))
        _cache["vinheta"] = (1.0 - 0.22 * np.clip(r - 0.55, 0, 1) ** 1.5)[..., None].astype(np.float32)
    rng = np.random.default_rng(q)
    g = rng.standard_normal((H // 2, W // 2, 1)).astype(np.float32)
    g = np.repeat(np.repeat(g, 2, 0), 2, 1)
    return np.clip(img * _cache["vinheta"] + g * 0.018, 0, 1)


# ------------------------------------------------------------------------------------------- os textos
def aviso(img, q):
    """O aviso das animações (o dono: "extremamente importante"): letra pequena no alto, fora da faixa do Instagram, até os 3 s."""
    if q >= 72:
        return img
    if "aviso" not in _cache:
        _cache["aviso"] = (T.texto_rgba("As animações deste trailer", 4, (0.96, 0.95, 0.92)),
                           T.texto_rgba("são cinematográficas", 4, (0.96, 0.95, 0.92)))
    alfa = min(1.0, q / 4.0) * min(1.0, (72 - q) / 12.0) * 0.92
    out = img.copy()
    y = 292
    for t in _cache["aviso"]:
        T.cola(out, t, (W - t.shape[1]) // 2, y, opacidade=alfa)
        y += t.shape[0] + 10
    return out


def borra(img, q):
    """O bar que borra e escurece (revisão 1 do dono, 22/10/2026): da batida 112 à 116 o desfoque cresce até 22 px e a luz
    cai a 40 %; depois fica assim, atrás do letreiro. O quadro passa 12 % maior, para a borda do desfoque não aparecer."""
    a, b = tq(K_BORRA[0]), tq(K_BORRA[1])
    u = min(1.0, max(0.0, (q - a) / (b - a)))
    u = u * u * (3 - 2 * u)
    if u <= 0:
        return img
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
    k = 1.0 + 0.12 * u
    im = im.resize((int(W * k), int(H * k)), Image.BILINEAR)
    x0, y0 = (im.width - W) // 2, (im.height - H) // 2
    im = im.crop((x0, y0, x0 + W, y0 + H)).filter(ImageFilter.GaussianBlur(22 * u))
    return np.asarray(im, np.float32) / 255.0 * (1.0 - 0.60 * u)


def letreiro(base, q):
    """O letreiro (o plano 17) por cima do bar borrado: o do Trailer 1 (pos.encerramento), mais o "TRAILER 2" e o subtítulo
    inclinado. Entra devagar (sem o branco do tranco: não há corte)."""
    q0 = tq(K_LETREIRO)
    i = q - q0
    base = base.copy()
    pulso = math.exp(-((i % QB) / QB) * 6.0)
    if "trifolio" not in _cache:
        _cache["trifolio"] = T.simbolo_radioativo(560)
    entra = min(1.0, i / 10.0)
    esc = 1.25 - 0.25 * (1 - (1 - entra) ** 3)
    tri = Image.fromarray((_cache["trifolio"] * 255).astype(np.uint8), "RGBA").rotate(-i * 0.35, Image.BICUBIC)
    tri = P._escala_rgba(np.asarray(tri, np.float32) / 255.0, esc)
    cy = 590
    halo = P._brilho(tri, 26, 0.55 + 0.45 * pulso, (1.0, 0.8, 0.2), chave=("t2", 26, round(esc, 4)))
    T.cola(base, halo, (W - halo.shape[1]) // 2, cy - halo.shape[0] // 2, opacidade=entra)
    T.cola(base, tri, (W - tri.shape[1]) // 2, cy - tri.shape[0] // 2, opacidade=entra)
    verde = (0.30 + 0.5 * pulso, 1.0, 0.20 + 0.3 * pulso)
    cav = P._escala_rgba(T.caveira_rgba(14, olho=verde), esc)
    T.cola(base, cav, (W - cav.shape[1]) // 2, cy - cav.shape[0] // 2 + 20, opacidade=entra)

    def surge(atraso, dur=5.0):
        return min(1.0, max(0.0, (i - atraso) / dur))
    t1 = T.texto_rgba("MINECRAFT", 11, (0.95, 0.95, 0.93))
    T.cola(base, t1, (W - t1.shape[1]) // 2, 905, opacidade=surge(2))
    if "devils" not in _cache:
        t2 = T.texto_rgba("DEVILS DEN", 16, (0.70, 0.04, 0.06), sombra=(0.16, 0.0, 0.0))
        _cache["devils"] = (t2, T.gotas(T.mascara_do_texto("DEVILS DEN"), 16, n=13))
    t2, gs = _cache["devils"]
    camada = np.zeros((H, W, 4), np.float32)
    x2, y2 = (W - t2.shape[1]) // 2, 1005
    camada[y2:y2 + t2.shape[0], x2:x2 + t2.shape[1]] = t2
    T.desenha_gotas(camada, (x2, y2), gs, 16, min(1.0, max(0.0, (i - 6) / 70.0)))
    camada[..., 3] *= surge(4)
    T.cola(base, camada, 0, 0)
    if "sub" not in _cache:
        t3 = T.texto_rgba("TRAILER 2", 9, (0.96, 0.78, 0.12), sombra=(0.30, 0.20, 0.0))
        s = T.texto_rgba("Alpha 1.0 · Decorações", 6, (0.93, 0.93, 0.90))
        s = np.asarray(Image.fromarray((s * 255).astype(np.uint8), "RGBA").rotate(5, Image.BICUBIC, expand=True), np.float32) / 255
        t4 = T.texto_rgba("Disponível em breve na CurseForge", 4, (0.93, 0.93, 0.90))
        _cache["sub"] = (t3, s, t4)
    t3, s, t4 = _cache["sub"]
    T.cola(base, t3, (W - t3.shape[1]) // 2, 1228, opacidade=surge(9))     # na batida 121
    T.cola(base, s, (W - s.shape[1]) // 2, 1286, opacidade=surge(18))      # na 122
    T.cola(base, t4, (W - t4.shape[1]) // 2, 1420, opacidade=surge(27, 8))
    escuro = max(0.0, (q - (N - 14)) / 14.0)
    return np.clip(base * (1.0 - escuro), 0, 1)


# ------------------------------------------------------------------------------------------- a montagem
def quadro_final(q, m, rajadas, anterior=None):
    v = m[q] if m[q] is not None else (16, RENDER[16][1])      # depois do bar, o último quadro dele parado (borrado)
    if True:
        n, s = v
        cam = os.path.join(PASTA, "quadros", LOC[n], f"f_{s:04d}.png")
        if os.path.exists(cam) and os.path.getsize(cam) > 20000:
            img = P.ler(cam)
        else:
            print(f"  ⚠ falta {cam}: repito o anterior")
            img = anterior if anterior is not None else np.zeros((H, W, 3), np.float32)
    base = img
    if q >= tq(K_BORRA[0]):
        img = borra(img, q)
    if q >= tq(K_LETREIRO):
        img = letreiro(img, q)
    img = grao(img, q)
    if q in rajadas:
        img = glitch(img, q, rajadas[q])
    img = aviso(img, q)
    return P._com_marca(img), base


def montar(q0=0, q1=None):
    q1 = N - 1 if q1 is None else q1
    m, cortes = mapa()
    raj = _rajadas(cortes)
    pasta = os.path.join(PASTA, "final")
    os.makedirs(pasta, exist_ok=True)
    ant = None
    for q in range(q0, q1 + 1):
        img, ant = quadro_final(q, m, raj, ant)
        P.gravar(img, os.path.join(pasta, f"v_{q:04d}.png"))
        if q % 100 == 0:
            print("quadro", q, "de", N, flush=True)
    return pasta


# ------------------------------------------------------------------------------------------- o som
def _ruido(rng, seg, baixo, alto, ataque, queda, ordem=2):
    m = int(seg * S.TAXA)
    x = S._banda(rng.standard_normal(m), baixo, alto, ordem)
    return x / (np.max(np.abs(x)) + 1e-9) * S._env(m, ataque, queda)


def _rangido(rng, seg, f0, f1):
    """A dobradiça: um dente de serra que treme entre f0 e f1, filtrado."""
    m = int(seg * S.TAXA)
    t = np.arange(m) / S.TAXA
    f = f0 + (f1 - f0) * t / seg + 25 * np.sin(2 * np.pi * 7 * t) + 15 * rng.standard_normal(m).cumsum() / np.sqrt(m)
    fase = np.cumsum(f) / S.TAXA
    x = 2 * (fase % 1.0) - 1.0
    x = S._banda(x, 500, 4000, 2) * np.minimum(1, t / 0.05) * np.minimum(1, (seg - t) / 0.1)
    return x / (np.max(np.abs(x)) + 1e-9)


def _vidro(rng, seg=1.1, cacos=70):
    m = int(seg * S.TAXA)
    estalo = S._banda(rng.standard_normal(m), 2500, 14000, 2) * S._env(m, 0.002, 0.12)
    tilim = np.zeros(m)
    for _ in range(cacos):
        i = int(rng.uniform(0, 0.75 * seg) * S.TAXA)
        k = int(0.09 * S.TAXA)
        tt = np.arange(k) / S.TAXA
        if i + k < m:
            tilim[i:i + k] += np.sin(2 * np.pi * rng.uniform(2500, 7000) * tt) * np.exp(-tt * 45) * rng.uniform(0.2, 0.6)
    return estalo / (np.max(np.abs(estalo)) + 1e-9) * 0.8 + tilim / (np.max(np.abs(tilim)) + 1e-9) * 0.45


def efeitos(n):
    """Os sons dos props, gerados por código (ruído filtrado, como o lab/gera_sons.py), no quadro em que a ação aparece."""
    rng = np.random.default_rng(20261022)
    fx = np.zeros((n, 2), np.float32)

    def t(plano, s):
        q = saida_do_render(plano, s)
        return None if q is None else q / FPS

    def poe(som, tt, ganho):
        if tt is not None:
            S._poe(fx, som, tt, ganho)
    # a garrafa rolando no asfalto (quadros 4 a 52) e o toque no aro
    rola = _ruido(rng, 2.1, 300, 2600, 0.15, 9.0)
    rola *= (0.6 + 0.4 * np.abs(np.sin(2 * np.pi * 5.5 * np.arange(len(rola)) / S.TAXA)))
    rola *= np.clip((2.1 - np.arange(len(rola)) / S.TAXA) / 0.25, 0, 1)
    poe(rola, t(1, 4), 0.28)
    poe(_ruido(rng, 0.4, 1500, 9000, 0.001, 0.05) * 0.7 + _ruido(rng, 0.4, None, 300, 0.002, 0.08), t(1, 52), 0.45)
    # a rajada que levanta os jornais
    raj = _ruido(rng, 2.6, 120, 3000, 0.6, 1.2)
    poe(np.stack([raj, np.roll(raj, 1400)], 1), t(2, 80), 0.32)
    # a porta do carro, o porta-malas e a tampa abrindo ficaram SEM som: o dono achou os rangidos e o puxão horríveis
    # (revisão 1, 22/10/2026). Da caçamba fica só a tampa que bate.
    m = int(1.4 * S.TAXA)
    tt = np.arange(m) / S.TAXA
    metal = sum(np.sin(2 * np.pi * f * tt) * np.exp(-tt * d) for f, d in ((96, 5), (233, 7), (517, 11), (1130, 16))) / 3
    poe(metal * S._env(m, 0.002, 0.6) + _ruido(rng, 1.4, None, 160, 0.003, 0.35), t(5, 370), 0.7)
    poe(_ruido(rng, 1.6, 200, 2500, 0.05, 0.6), t(5, 371), 0.18)
    # a vitrine: três golpes (o baque e a trinca) e o estouro na virada
    for g in (410, 428, 446):
        poe(_ruido(rng, 0.35, None, 250, 0.002, 0.07) + 0.6 * _ruido(rng, 0.35, 2000, 9000, 0.001, 0.04), t(6, g), 0.55)
    est = _vidro(rng, 1.3, 90) + _ruido(rng, 1.3, None, 140, 0.004, 0.45)
    poe(np.stack([est, np.roll(est, 300)], 1), t(6, 466), 0.85)
    # o bar: a garrafa tomba na mesa e rola
    poe(_ruido(rng, 0.2, 1200, 6000, 0.001, 0.05), t(16, 1069), 0.35)
    poe(_ruido(rng, 0.6, 400, 3000, 0.05, 0.4), t(16, 1077), 0.15)
    # a garrafa se espatifa no chão, atrás do bar borrado e do letreiro, com o baque grave
    tl = tq(K_ESTOURO) / FPS
    poe(_vidro(rng, 1.0, 50), tl, 0.6)
    poe(_ruido(rng, 2.2, None, 110, 0.004, 0.55, ordem=4), tl, 0.8)
    # o chiado curto em cada falha da câmera
    m_, cortes = mapa()
    for q, f in _rajadas(cortes).items():
        poe(_ruido(rng, 1.0 / FPS, 1500, 12000, 0.001, 0.03) * f, q / FPS, 0.10)
    return fx


def montar_som():
    os.makedirs(os.path.join(PASTA, "som"), exist_ok=True)
    n = int(round(N / FPS * S.TAXA))
    t = np.arange(n) / S.TAXA
    # os efeitos +12 dB: medidos na 1ª mistura (22/10/2026), ficaram 15 a 20 dB abaixo da música, sem se ouvir
    fx = efeitos(n) * 4.0
    saidas = [("som_sem_musica.wav", (fx,))]
    if os.path.exists(MUSICA):
        i0 = int(round(M * S.TAXA))
        musica = S._ler_audio(MUSICA)[i0:i0 + n]
        ganho = np.minimum(1.0, t / 0.03) * np.clip((n / S.TAXA - t) / 1.6, 0, 1)
        # até a virada a música fica ~4 dB abaixo (os sons da rua aparecem; a virada bate mais forte)
        ganho *= np.where(t < tq(56) / FPS - 0.01, 0.62, 1.0)
        saidas.insert(0, ("som_com_musica.wav", (musica * ganho[:, None] * 0.9, fx)))
    else:
        print("⚠ falta a música em", MUSICA, "- só o som sem a música")
    for nome, faixas in saidas:
        mix = sum(faixas)
        # o limite suave acima de 0,7 (o pico pela tangente), sem abaixar a mistura inteira por um pico só
        a = np.abs(mix)
        mix = np.where(a > 0.7, np.sign(mix) * (0.7 + 0.25 * np.tanh((a - 0.7) / 0.25)), mix)
        pico = np.max(np.abs(mix))
        mix = mix * (10 ** (-1 / 20) / max(pico, 1e-9))
        S.wavfile.write(os.path.join(PASTA, "som", nome), S.TAXA, (mix * 32767).astype(np.int16))
        print(nome, f"{n / S.TAXA:.3f} s, pico normalizado de {pico:.2f}")


def codificar():
    destino = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "docs", "video", "reels",
                           "trailer-02-decoracoes")
    os.makedirs(destino, exist_ok=True)
    pasta = os.path.join(PASTA, "final")
    if os.path.exists(MUSICA):
        P.codificar(pasta, os.path.join(PASTA, "som", "som_com_musica.wav"), os.path.join(destino, "trailer-02-decoracoes.mp4"))
    P.codificar(pasta, os.path.join(PASTA, "som", "som_sem_musica.wav"),
                os.path.join(destino, "trailer-02-decoracoes-sem-musica.mp4"))
    print("vídeos em", destino)


def main():
    a = sys.argv[1:]
    if a and a[0] == "teste":
        m, cortes = mapa()
        img, _ = quadro_final(int(a[1]), m, _rajadas(cortes))
        P.gravar(img, a[2])
        print("ok", a[2])
    elif a and a[0] == "quadros":
        montar(int(a[1]), int(a[2]))
    elif a and a[0] == "som":
        montar_som()
    elif a and a[0] == "codificar":
        codificar()
    elif a and a[0] == "mapa":
        m, cortes = mapa()
        print("quadros", N, f"({N / FPS:.2f} s); cortes", cortes)
        for n, k0, k1, _ in CORTES:
            qs = [v[1] for v in m[(0 if k0 == 8 else tq(k0)):tq(k1)]]
            print(f"plano {n:2d}: batidas {k0}-{k1}, quadros {0 if k0 == 8 else tq(k0)}-{tq(k1) - 1}, render {qs[0]}-{qs[-1]}"
                  f"{' (segura)' if len(set(qs)) < len(qs) else ''}")
    else:
        montar()
        montar_som()
        codificar()


if __name__ == "__main__":
    main()
