# -*- coding: utf-8 -*-
"""A PÓS-PRODUÇÃO do Trailer 3 (29/10/2026): a montagem dos 1.663 quadros do render, a visão noturna verde, o glitch de câmera
velha (sem VHS), o aviso, o letreiro (planos 37 e 38), o @ do dono, o som (a voz, os efeitos, a música com a pausa da fogueira) e
os mp4. Python (numpy, Pillow) e ffmpeg, no molde do pos_t2.py.

    python lab/video/pos_t3.py                  monta tudo (os quadros, o som, os dois mp4, a prévia, a folha)
    python lab/video/pos_t3.py mapa             o mapa: planos, pretos, visão noturna, quadros que faltam
    python lab/video/pos_t3.py teste Q SAIDA    um quadro final, para conferir
    python lab/video/pos_t3.py quadros Q0 Q1    refaz só os quadros finais de Q0 a Q1 (em paralelo)
    python lab/video/pos_t3.py som              só o som (com e sem a música) e a tabela de níveis
    python lab/video/pos_t3.py codificar        só os dois mp4 e a prévia leve
    python lab/video/pos_t3.py folha            a folha de contato (render\\pos\\folha_pos.png)
    python lab/video/pos_t3.py verificar        a duração do vídeo e do áudio, o sincronismo dos efeitos

O número do quadro do render É a linha do tempo do vídeo (24 qps, t = q / 24): 0 a 1721 (71,75 s). Os pretos (o plano 31 e o meio
do 35) não existem no disco: a pós põe o preto. Depois do 1721 vêm os planos 37 e 38 (o letreiro), feitos aqui, até 80,0 s.

A música ("Bonesaw"): para t < 41,58 s ela é a do segundo m = t + 8,0; de 41,58 a 49,6 s ela está PARADA (a fogueira em
silêncio: o grave da música some em m = 49,5 s, medido); de t = 49,6 s ela volta de onde parou, m = t (a batida inteira em
51,17 s); a última batida de grave é a de 78,6 s e depois dela a música acaba (medido).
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
import pos as P  # noqa: E402
import som as S  # noqa: E402
import titulos as T  # noqa: E402

PASTA = os.path.join(P.VIDEO, "trailer-03")
MUSICA = os.path.join(PASTA, "musica.mp3")
SONS = os.path.join(PASTA, "sons", "original", "Sons Eleven Labs")
VOZ = os.path.join(SONS, "ElevenLabs_2026-10-22T23_20_03_Leonardo - Deep & Resonant_pvc_sp100_s50_sb75_v4.mp3")
CACHE_PLANOS = os.path.join(PASTA, "planos_cache.json")
POS_RENDER = os.path.join(PASTA, "render", "pos")
FINAL = os.path.join(PASTA, "final")
RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DESTINO = os.path.join(RAIZ, "docs", "video", "reels", "trailer-03-terror")
FPS, W, H = 24, 1080, 1920
N = 1920                      # 80,0 s
Q_LET = 1722                  # o letreiro entra de pancada na batida de 71,74 s (a batida 59 da grade)
Q_PRETO = 1886                # o preto no grave de 78,6 s
Q_PAUSA = 998                 # o plano 22: a música para (41,58 s)
BAT = 0.857143                # a batida: 70 bpm
QB = BAT * FPS                # 20,57 quadros por batida
VN = (10, 13, 15, 17, 29, 33, 35, 36)
VN_DESDE = {35: 1680}         # o 35 começa em 1ª pessoa (a lanterna falha), depois o preto, depois a visão noturna
LANTERNA_FALHA = (19, 34, 35)
_cache = {}


# ------------------------------------------------------------------------------------------- o mapa
def planos():
    """{quadro: (plano, caminho ou None)} lido do cache dos .blend (planos_cache.json: os `dd_planos` e `dd_pretos`)."""
    if "planos" in _cache:
        return _cache["planos"]
    if not os.path.exists(CACHE_PLANOS):
        import fila_render_t3 as F
        c = F.ler_cenas()
        json.dump({k: {"planos": d["planos"], "pretos": d["pretos"], "saida": d["saida"]} for k, d in c.items()},
                  open(CACHE_PLANOS, "w"))
    cen = json.load(open(CACHE_PLANOS))
    m = {}
    for cena, d in cen.items():
        pretos = set()
        for a, b in d["pretos"].values():
            pretos.update(range(a, b + 1))
        for n, (a, b) in d["planos"].items():
            for q in range(a, b + 1):
                m[q] = (int(n), None if q in pretos else f"{d['saida']}{q:04d}.png")
    _cache["planos"] = m
    return m


def plano_de(q):
    return planos().get(q, (None, None))[0] if q < Q_LET else (37 if q < Q_PRETO else 38)


def eh_vn(q):
    n = plano_de(q)
    return n in VN and q >= VN_DESDE.get(n, 0)


def cortes():
    """Os quadros em que um plano começa."""
    return sorted({min(q for q in planos() if planos()[q][0] == n) for n in {v[0] for v in planos().values()}})


# ------------------------------------------------------------------------------------------- a visão noturna verde
def vn(img, q):
    """A visão noturna de câmera: o brilho em verde fósforo, as altas luzes estouradas (o bloom e o branco esverdeado), o grão que
    muda a cada quadro (mais forte no escuro), a vinheta forte, as linhas finas e uma faixa de ruído que sobe. A criatura, que não
    devolve o infravermelho, continua um vazio preto (o piso do sensor só levanta o preto até ~3 %)."""
    rng = np.random.default_rng(q * 31 + 5)
    lum = np.clip(0.30 * img[..., 0] + 0.59 * img[..., 1] + 0.11 * img[..., 2], 0, 1)
    g = np.clip(lum ** 0.9 * 1.1, 0, 1.7)
    alta = np.clip(g - 0.62, 0, None)
    pq = gaussian_filter(alta[::4, ::4], 5.0)
    bloom = np.asarray(Image.fromarray(pq.astype(np.float32), "F").resize((W, H), Image.BILINEAR))
    g = g + 1.1 * bloom
    g = g * (1.0 + 0.045 * math.sin(q * 2.1) + float(rng.uniform(-0.025, 0.025)))      # o brilho respira
    ruido = rng.standard_normal((H // 2, W // 2)).astype(np.float32)
    ruido = np.repeat(np.repeat(ruido, 2, 0), 2, 1)
    fino = rng.standard_normal((H, W)).astype(np.float32)
    g = g + (0.085 * ruido + 0.03 * fino) * (0.45 + 0.55 * (1 - np.clip(g, 0, 1)))
    if "vinvn" not in _cache:
        yy, xx = np.mgrid[0:H, 0:W]
        r = np.hypot((xx - W / 2) / (W / 2), (yy - H / 2) / (H / 2))
        _cache["vinvn"] = np.clip(1.0 - 0.62 * np.clip(r - 0.35, 0, 1.2) ** 1.5, 0.12, 1).astype(np.float32)
        _cache["linhas"] = np.where(np.arange(H) % 4 == 0, 0.86, 1.0).astype(np.float32)[:, None]
    g = g * _cache["vinvn"] * _cache["linhas"] + 0.03
    y0 = int((q * 53) % (H + 200)) - 100                                              # a faixa de ruído que sobe
    if 0 <= y0 < H - 3:
        h = int(rng.integers(8, 40))
        g[y0:y0 + h] += 0.05 + 0.05 * rng.random((min(h, H - y0), 1))
    v = np.clip(g, 0, 1)
    branco = np.clip(g - 0.92, 0, 1)
    out = np.stack([0.10 * v + 0.55 * branco, 1.0 * v + 0.25 * branco, 0.22 * v + 0.40 * branco], -1)
    return np.clip(out, 0, 1)


def grao(img, q):
    """O grão leve e o canto um pouco mais escuro: a câmera velha o tempo todo (nos planos que não são visão noturna)."""
    if "vinheta" not in _cache:
        yy, xx = np.mgrid[0:H, 0:W]
        r = np.hypot((xx - W / 2) / (W / 2), (yy - H / 2) / (H / 2))
        _cache["vinheta"] = (1.0 - 0.26 * np.clip(r - 0.5, 0, 1) ** 1.5)[..., None].astype(np.float32)
    rng = np.random.default_rng(q)
    g = rng.standard_normal((H // 2, W // 2, 1)).astype(np.float32)
    g = np.repeat(np.repeat(g, 2, 0), 2, 1)
    return np.clip(img * _cache["vinheta"] + g * 0.020 * (1.0 - 0.5 * img.mean(-1, keepdims=True)), 0, 1)


# ------------------------------------------------------------------------------------------- o glitch da câmera velha
def glitch(img, q, forca, desfaz=0.0, dip=0.0):
    """O defeito de uma câmera velha: as faixas que escorregam de lado, a cor que separa, o pulo vertical, as linhas que somem, os
    blocos e o brilho que pisca. 'desfaz' (0 a 1): a imagem se desfaz (faixas inteiras deslocadas ou trocadas por estática, para o
    final do 36). 'dip': a lanterna que falha (o quadro escurece)."""
    rng = np.random.default_rng(q * 7919 + 29)
    out = img.copy()
    for _ in range(int(3 + 8 * forca)):
        y = int(rng.integers(0, H - 8))
        h = int(rng.integers(6, 110))
        out[y:y + h] = np.roll(out[y:y + h], int(rng.integers(-70, 70) * forca), axis=1)
    d = int(4 + 14 * forca)
    out[..., 0] = np.roll(out[..., 0], d, axis=1)
    out[..., 2] = np.roll(out[..., 2], -d, axis=1)
    if rng.random() < 0.55 * forca:
        out = np.roll(out, int(rng.integers(-50, 50)), axis=0)
    for _ in range(int(2 + 7 * forca)):
        y = int(rng.integers(0, H - 3))
        out[y:y + int(rng.integers(1, 4))] = 0.0 if rng.random() < 0.6 else 0.95
    if rng.random() < 0.65 * forca:
        for _ in range(int(4 * forca) + 1):
            x, y = int(rng.integers(0, W - 120)), int(rng.integers(0, H - 60))
            w, h = int(rng.integers(40, 180)), int(rng.integers(16, 70))
            out[y:y + h, x:x + w] = out[y:y + h, x:x + w].mean((0, 1))
    if desfaz > 0:
        for _ in range(int(8 + 40 * desfaz)):
            y = int(rng.integers(0, H - 20))
            h = int(rng.integers(10, 60 + int(220 * desfaz)))
            modo = rng.random()
            if modo < 0.5:
                out[y:y + h] = np.roll(out[y:y + h], int(rng.integers(-380, 380) * desfaz), axis=1)
            elif modo < 0.8:
                e = rng.random((min(h, H - y), W // 3, 1)).astype(np.float32)
                e = np.repeat(e, 3, 1)[:, :W]
                out[y:y + h] = np.clip(out[y:y + h] * (1 - 0.8 * desfaz) + e * np.array([0.25, 1.0, 0.35]) * 0.8 * desfaz, 0, 1)
            else:
                out[y:y + h] *= max(0.0, 1.0 - desfaz)
    luz = 1.0 + float(rng.uniform(-0.18, 0.22)) * forca - dip
    return np.clip(out * luz, 0, 1)


def rajadas():
    """Os quadros com o defeito {quadro: (força, desfaz, dip)}, fixos pela semente. O grão leve e a vinheta vão o tempo todo; o
    glitch vem em rajadas: raro na introdução, mais na busca, quase nada na fogueira, MUITO na fuga (26 a 36), mais ainda quando
    a lanterna falha (19, 34, 35) e em cada corte da fuga; o final do 36 (o bote) se desfaz; o aviso (0 a 2,5 s) fica limpo."""
    if "raj" in _cache:
        return _cache["raj"]
    rng = np.random.default_rng(20261029)
    f = {}

    def poe(q, fo, de=0.0, dip=0.0):
        if 62 <= q < Q_PRETO and (q not in f or f[q][0] < fo):
            f[q] = (float(fo), float(de), float(dip))
    for a, b, esp, f0, f1, dip in ((62, 313, 75, .25, .5, 0), (313, 998, 50, .3, .65, 0), (998, 1228, 170, .2, .4, 0),
                                   (1228, 1663, 26, .5, 1.0, 0), (1663, 1709, 12, .6, 1.1, 0),
                                   (727, 810, 11, .5, .9, .45), (1608, 1663, 8, .6, 1.1, .5), (1663, 1671, 3, .8, 1.2, .55)):
        q = a + int(rng.integers(0, esp))
        while q < b:
            for j in range(int(rng.integers(1, 4))):
                poe(q + j, rng.uniform(f0, f1) * (1 - 0.15 * j), 0.0, dip)
            q += int(rng.integers(max(3, esp // 2), esp * 3 // 2 + 1))
    for c in cortes():                                       # o corte: nos da fuga o tranco forte; a VN entra e sai com falha
        n = plano_de(c)
        if n >= 26:
            poe(c, .9); poe(c + 1, .55)
        elif n in VN or plano_de(c - 1) in VN:
            poe(c, .7); poe(c + 1, .4)
    for q in range(1709, 1722):                              # o bote: a imagem se desfaz até o letreiro
        u = (q - 1709) / 12.0
        poe(q, .6 + 1.0 * u, u ** 1.2)
    for j, fo in enumerate((1.5, 1.1, .8, .5)):              # a pancada do letreiro
        poe(Q_LET + j, fo, .5 * (1 - j / 4))
    q = Q_LET + 30
    while q < Q_PRETO - 20:
        poe(q, rng.uniform(.25, .45))
        q += int(rng.integers(60, 120))
    _cache["raj"] = f
    return f


# ------------------------------------------------------------------------------------------- os textos
def aviso(img, q):
    """O aviso das animações: letra pequena no alto (y 292, fora da faixa do Instagram), de 0 a 2,5 s."""
    if q >= 60:
        return img
    if "aviso" not in _cache:
        _cache["aviso"] = (T.texto_rgba("As animações deste trailer", 4, (0.96, 0.95, 0.92)),
                           T.texto_rgba("são cinematográficas", 4, (0.96, 0.95, 0.92)))
    alfa = min(1.0, (q + 1) / 5.0) * min(1.0, (60 - q) / 12.0) * 0.92
    out = img.copy()
    y = 292
    for t in _cache["aviso"]:
        T.cola(out, t, (W - t.shape[1]) // 2, y, opacidade=alfa)
        y += t.shape[0] + 10
    return out


def fundo_do_letreiro(q):
    """O último quadro do 36 (a visão noturna), desfocado e escurecido, que vai escurecendo atrás do letreiro."""
    if "fundo36" not in _cache:
        im = P.ler(planos()[1721][1])
        im = vn(im, 1721)
        im = Image.fromarray((im * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(16))
        _cache["fundo36"] = np.asarray(im, np.float32) / 255.0
    i = q - Q_LET
    return _cache["fundo36"] * (0.30 - 0.17 * min(1.0, i / 48.0))


def letreiro(q):
    """O letreiro (os planos 37 e 38): o do Trailer 2 (a caveira na frente do símbolo nuclear pulsando na batida, MINECRAFT, DEVILS
    DEN com o sangue), com 'TRAILER 3', o subtítulo inclinado 'Alpha 1.0 · Fora das cidades' e 'Disponível em breve na CurseForge'.
    Entra de pancada na batida de 71,74 s; no grave de 78,6 s vai ao preto."""
    i = q - Q_LET
    base = fundo_do_letreiro(q).copy()
    pulso = math.exp(-((i % QB) / QB) * 6.0)
    if "trifolio" not in _cache:
        _cache["trifolio"] = T.simbolo_radioativo(560)
    entra = min(1.0, (i + 1) / 3.0)
    esc = 1.18 - 0.18 * (1 - (1 - min(1.0, i / 6.0)) ** 3)
    tri = Image.fromarray((_cache["trifolio"] * 255).astype(np.uint8), "RGBA").rotate(-i * 0.35, Image.BICUBIC)
    tri = P._escala_rgba(np.asarray(tri, np.float32) / 255.0, esc)
    cy = 590
    halo = P._brilho(tri, 26, 0.55 + 0.45 * pulso, (1.0, 0.8, 0.2), chave=("t3", 26, round(esc, 4)))
    T.cola(base, halo, (W - halo.shape[1]) // 2, cy - halo.shape[0] // 2, opacidade=entra)
    T.cola(base, tri, (W - tri.shape[1]) // 2, cy - tri.shape[0] // 2, opacidade=entra)
    verde = (0.30 + 0.5 * pulso, 1.0, 0.20 + 0.3 * pulso)
    cav = P._escala_rgba(T.caveira_rgba(14, olho=verde), esc)
    T.cola(base, cav, (W - cav.shape[1]) // 2, cy - cav.shape[0] // 2 + 20, opacidade=entra)

    def surge(atraso, dur=4.0):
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
        t3 = T.texto_rgba("TRAILER 3", 9, (0.96, 0.78, 0.12), sombra=(0.30, 0.20, 0.0))
        s = T.texto_rgba("Alpha 1.0 · Fora das cidades", 6, (0.93, 0.93, 0.90))
        s = np.asarray(Image.fromarray((s * 255).astype(np.uint8), "RGBA").rotate(5, Image.BICUBIC, expand=True), np.float32) / 255
        t4 = T.texto_rgba("Disponível em breve na CurseForge", 4, (0.93, 0.93, 0.90))
        _cache["sub"] = (t3, s, t4)
    t3, s, t4 = _cache["sub"]
    T.cola(base, t3, (W - t3.shape[1]) // 2, 1228, opacidade=surge(10))      # a batida seguinte
    T.cola(base, s, (W - s.shape[1]) // 2, 1286, opacidade=surge(21))
    T.cola(base, t4, (W - t4.shape[1]) // 2, 1420, opacidade=surge(41, 8))
    escuro = max(0.0, (q - (Q_PRETO - 4)) / 4.0)
    return np.clip(base * (1.0 - escuro), 0, 1)


# ------------------------------------------------------------------------------------------- a montagem
def quadro_final(q):
    """O quadro final q (um array float 0..1)."""
    raj = rajadas().get(q)
    if q >= Q_PRETO:
        return P._com_marca(np.zeros((H, W, 3), np.float32))
    if q >= Q_LET:
        img = letreiro(q)
        if raj:
            img = glitch(img, q, raj[0], raj[1], raj[2])
        elif q < Q_LET + 2:
            pass
        return P._com_marca(img)
    n, cam = planos()[q]
    if cam is None:                                          # o preto (o plano 31, o meio do 35): preto de verdade, sem grão
        return P._com_marca(np.zeros((H, W, 3), np.float32))
    qq = q
    while not (os.path.exists(planos()[qq][1] or "") and os.path.getsize(planos()[qq][1]) > 3000) and qq > 0:
        qq -= 1                                              # falta o quadro: repete o anterior
    if qq != q:
        print(f"  ⚠ falta o quadro {q}: repito o {qq}")
    img = P.ler(planos()[qq][1])
    img = vn(img, q) if eh_vn(q) else grao(img, q)
    if raj:
        img = glitch(img, q, raj[0], raj[1], raj[2])
    img = aviso(img, q)
    return P._com_marca(img)


def _grava(args):
    q, = args
    img = quadro_final(q)
    Image.fromarray((np.clip(img, 0, 1) * 255 + 0.5).astype(np.uint8)).save(os.path.join(FINAL, f"v_{q:04d}.png"), compress_level=3)
    return q


def montar(q0=0, q1=None):
    import multiprocessing as mp
    q1 = N - 1 if q1 is None else q1
    os.makedirs(FINAL, exist_ok=True)
    with mp.Pool(max(2, (os.cpu_count() or 4) - 1)) as pool:
        for k, q in enumerate(pool.imap(_grava, [(q,) for q in range(q0, q1 + 1)], chunksize=4)):
            if k % 100 == 0:
                print("quadro", q, "de", N, flush=True)


# ------------------------------------------------------------------------------------------- o som
def _ruido(rng, seg, baixo, alto, ataque, queda, ordem=2):
    m = int(seg * S.TAXA)
    x = S._banda(rng.standard_normal(m), baixo, alto, ordem)
    return x / (np.max(np.abs(x)) + 1e-9) * S._env(m, ataque, queda)


def _db(x):
    return 10 ** (x / 20.0)


def _rms_db(x):
    return 20 * np.log10(np.sqrt(np.mean(np.asarray(x, np.float64) ** 2)) + 1e-9)


def _arq(nome):
    import glob
    return glob.glob(os.path.join(SONS, nome + "*.mp3"))[0]


def _pico_t(x):
    """O instante (s) do trecho mais forte do som (janela de 50 ms): a pancada, para pôr no quadro da ação."""
    w = int(0.05 * S.TAXA)
    e = np.convolve(x.mean(1) ** 2 if x.ndim > 1 else x ** 2, np.ones(w) / w, "same")
    return int(np.argmax(e)) / S.TAXA


def _efeito(nome, pico_db=None, rms_db=None, corte=None):
    """Um efeito do ElevenLabs, com o ganho que cumpre o teto de pico E o de nível médio (o que for menor)."""
    x = S._ler_audio(_arq(nome))
    if corte:
        x = x[int(corte[0] * S.TAXA):int(corte[1] * S.TAXA)]
    g = 1e9
    if pico_db is not None:
        g = min(g, _db(pico_db) / (np.abs(x).max() + 1e-9))
    if rms_db is not None:
        g = min(g, _db(rms_db) / (10 ** (_rms_db(x) / 20) + 1e-12))
    return x * g


def _nivela(x, expoente=0.6):
    """Um nivelador: levanta os trechos fracos de um som que é quase só transiente (a porta que range), sem estourar o pico."""
    w = int(0.15 * S.TAXA)
    env = np.convolve(np.abs(x).mean(1), np.ones(w) / w, "same") + 1e-4
    y = x / (env[:, None] ** expoente)
    return y / (np.abs(y).max() + 1e-9)


def _suave(x, a=0.012, b=0.02):
    n = len(x)
    f = np.ones(n, np.float32)
    ia, ib = int(a * S.TAXA), int(b * S.TAXA)
    f[:ia] = np.linspace(0, 1, ia)
    f[n - ib:] = np.linspace(1, 0, ib)
    return x * (f[:, None] if x.ndim == 2 else f)


def _fade_ate(x, t_fim, dur):
    """Fade de saída que termina em t_fim (s, relativo ao começo do som)."""
    x = x.copy()
    i1, i0 = int(t_fim * S.TAXA), int((t_fim - dur) * S.TAXA)
    if i0 < len(x):
        i1c = min(i1, len(x))
        x[i0:i1c] *= np.linspace(1, 0, i1 - i0)[:i1c - i0, None]
        x[i1c:] = 0
    return x


EVENTOS = []   # (nome, t0, t1) para a tabela de níveis


def montar_som():
    os.makedirs(os.path.join(PASTA, "som"), exist_ok=True)
    rng = np.random.default_rng(20261029)
    n = int(round(N / FPS * S.TAXA))
    t = np.arange(n) / S.TAXA
    mus = np.zeros((n, 2), np.float32)
    voz = np.zeros((n, 2), np.float32)
    fx = np.zeros((n, 2), np.float32)
    EVENTOS.clear()

    def poe(trilha, som, t0, nome=None, extra=0.0):
        S._poe(trilha, som, t0, 1.0)
        if nome:
            EVENTOS.append((nome, t0 + extra, t0 + len(som) / S.TAXA))

    def poe_pico(trilha, som, t_alvo, nome=None):
        """Põe o som com a pancada dele (o pico) em t_alvo; o que cairia antes de 0 é cortado."""
        t0 = t_alvo - _pico_t(som)
        if t0 < 0:
            som = som[int(-t0 * S.TAXA):]
            t0 = 0.0
        EVENTOS.append((nome or "efeito", t_alvo - 0.1, t_alvo + 0.5))
        S._poe(trilha, _suave(som), t0, 1.0)

    # ---- a música: a pausa da fogueira (41,58 a 49,6 s) e a emenda sem estalo
    music = S._ler_audio(MUSICA)
    tp = Q_PAUSA / FPS
    ia, ib = int(8.0 * S.TAXA), int((8.0 + tp) * S.TAXA)
    seg = music[ia:ib].copy()
    seg[:int(0.02 * S.TAXA)] *= np.linspace(0, 1, int(0.02 * S.TAXA))[:, None]
    seg[-int(0.04 * S.TAXA):] *= np.linspace(1, 0, int(0.04 * S.TAXA))[:, None]
    mus[:len(seg)] = seg
    ja, jb = int(49.6 * S.TAXA), int(80.0 * S.TAXA)
    seg = music[ja:jb].copy()
    seg[:int(0.03 * S.TAXA)] *= np.linspace(0, 1, int(0.03 * S.TAXA))[:, None]
    mus[ja:ja + len(seg)] = seg
    mus *= 0.9
    # a música abaixa embaixo da voz (~2 dB) e no preto do 31 (~4 dB, para a respiração e a criatura), com rampas
    def rampa(a, b, ganho, sub=0.3):
        return 1.0 - (1.0 - ganho) * np.clip(np.minimum((t - a) / sub, (b - t) / sub), 0, 1)
    mus *= rampa(1.0, 10.9, 0.78)[:, None] * rampa(62.4, 64.8, 0.62)[:, None]
    # depois da última batida de grave (78,6 s) a música já acabou (medido); um fade curto por garantia
    mus *= np.clip((79.95 - t) / 0.25, 0, 1)[:, None]

    # ---- a voz (2ª tomada, a curta: 14,77 a 24,19 s do arquivo), limpa, de ~1,2 a ~10,6 s
    v = S._ler_audio(VOZ)
    v = v[int(14.60 * S.TAXA):int(24.35 * S.TAXA)].copy()
    tv = np.arange(len(v)) / S.TAXA + 14.60
    v *= (1.0 + 0.9 * np.clip((tv - 21.9) / 0.4, 0, 1))[:, None]          # o sussurro final (-32 dB) sobe ~5,6 dB no fader
    v = _suave(v, 0.02, 0.05)
    # o nível: a voz (só os quadros com voz) fica +8 dB acima do fundo da introdução (a música de 1 a 11 s, já abaixada)
    fundo = _rms_db(mus[int(1.2 * S.TAXA):int(10.6 * S.TAXA)])
    ativo = np.abs(v.mean(1)) > 0.5 * np.sqrt((v.mean(1) ** 2).mean())
    nivel_atual = _rms_db(v[ativo])
    VOZ_ACIMA = 6.5
    v *= _db(fundo + VOZ_ACIMA - nivel_atual)
    S._poe(voz, v, 1.2 - 0.17)
    EVENTOS.append(("voz", 1.2, 10.6))
    info = {"fundo_intro_db": round(fundo, 1), "voz_ativa_db": round(_rms_db(v[ativo]), 1), "pico_voz": round(float(np.abs(v).max()), 3)}

    # ---- o vento do ermo (ruído): fraquíssimo na introdução e mais no ermo da fuga (69,3 a 71,7 s)
    def vento(seg_, dur, db):
        m = int(dur * S.TAXA)
        x = S._banda(rng.standard_normal(m), 90, 700, 2)
        lento = 0.6 + 0.4 * np.sin(2 * np.pi * np.arange(m) / S.TAXA * rng.uniform(0.15, 0.3) + rng.uniform(0, 6))
        x = x / (np.sqrt((x ** 2).mean()) + 1e-9) * lento
        x = x * _db(db) * np.minimum(1, np.arange(m) / (0.5 * S.TAXA)) * np.minimum(1, (m - np.arange(m)) / (0.5 * S.TAXA))
        return np.stack([x, np.roll(x, 900)], 1)
    poe(fx, vento(0, 13.2, -37), 0.0, "vento intro")
    poe(fx, vento(0, 2.6, -30), 69.2, "vento ermo")

    # ---- a fogueira (41,6 a 51 s): o crepitar baixinho por código, morrendo com o fogo
    dur = 9.6
    m = int(dur * S.TAXA)
    cre = np.zeros(m, np.float32)
    for _ in range(int(dur * 16)):
        tt = rng.uniform(0, dur)
        k = int(rng.uniform(0.004, 0.03) * S.TAXA)
        pop = S._banda(rng.standard_normal(k + 400), 700, 6000, 2)[:k]
        pop = pop / (np.abs(pop).max() + 1e-9) * np.exp(-np.arange(k) / (k / 3.0)) * rng.pareto(3.0) ** 0.8 * 0.35
        i = int(tt * S.TAXA)
        j = max(0, min(k, m - i))
        cre[i:i + j] += pop[:j]
    cre += S._banda(rng.standard_normal(m), 60, 400, 2) * 0.035 * (0.6 + 0.4 * np.sin(np.arange(m) / S.TAXA * 3.1))
    cre *= np.clip(1.0 - np.arange(m) / m * 0.8, 0.2, 1) * np.minimum(1, np.arange(m) / (0.3 * S.TAXA))
    cre = cre / (np.abs(cre).max() + 1e-9) * _db(-22)
    cre[-int(1.0 * S.TAXA):] *= np.linspace(1, 0, int(1.0 * S.TAXA))
    poe(fx, np.stack([cre, np.roll(cre, 500)], 1), 41.58, "fogueira")

    # ---- a porta (plano 23, 44,1 s): o único som forte da fogueira
    porta = _nivela(S._ler_audio(_arq("Old_heavy_wooden_doo_#3")), 0.6)
    porta = porta * min(_db(-3) / np.abs(porta).max(), _db(-19) / 10 ** (_rms_db(porta) / 20))
    porta = _fade_ate(porta, 4.7, 0.5)
    poe(fx, _suave(porta, 0.05, 0.02), 44.1, "porta rangendo")

    # ---- a criatura (relances na VN, a mão na porta, o preto, o fim)
    def cri(nome, alvo, pico=-9, rms=-17, nm="criatura"):
        poe_pico(fx, _efeito(nome, pico_db=pico, rms_db=rms), alvo, f"{nm} {alvo:.2f}")
    cri("Horror_movie_creatur_#4", 371 / 24, -11, -22)           # 10: a forma no telhado do posto
    cri("Horror_movie_creatur_#1", 19.60, -7, -16)               # 13: a cabeça gira nos dois golpes (19,585 e 19,736 s)
    cri("Horror_movie_creatur_#4", 535 / 24, -12, -22)           # 15: algo cruza a pista
    cri("Horror_movie_creatur_#2", 27.55, -5, -12)               # 17: o chão se mexe, ela sai da terra
    poe(fx, _suave(_efeito("Horror_movie_creatur_#3", pico_db=-10, rms_db=-24)[:int(1.57 * S.TAXA)], 0.05, 0.3), 49.6, "criatura na fresta (25)")
    cri("Horror_movie_creatur_#3", 1430 / 24, -9, -19)           # 29: os braços por cima das mesas
    cri("Horror_movie_creatur_#2", 63.3, -9, -16, "criatura no preto (31)")
    cri("Horror_movie_creatur_#4", 64.3, -9, -18, "criatura no preto (31)")
    cri("Horror_movie_creatur_#3", 1596 / 24, -8, -18)           # 33: no teto, descendo junto
    cri("Horror_movie_creatur_#4", 70.6, -8, -17)                # 35: colada atrás dele
    gr = _efeito("Inhuman_creature_shr_#4", pico_db=-4, rms_db=-14)       # 36: o bote
    t_gr = 71.45
    t0g = t_gr - _pico_t(gr)
    gr = _fade_ate(gr, 71.82 - t0g, 0.12)
    S._poe(fx, _suave(gr, 0.01, 0.01), t0g, 1.0)
    EVENTOS.append(("grito do bote (36)", t_gr - 0.1, t_gr + 0.3))
    # 38: no preto, depois do grave de 78,6 s, a última coisa é a criatura, perto
    f1 = _efeito("Horror_movie_creatur_#1", pico_db=-5, rms_db=-13)
    f1 = _fade_ate(f1, 1.0, 0.25)
    S._poe(fx, _suave(f1[:int(1.0 * S.TAXA)], 0.01, 0.01), 79.0 - 0.0, 1.0)
    f4 = _efeito("Horror_movie_creatur_#4", pico_db=-9, rms_db=-20)
    S._poe(fx, _suave(_fade_ate(f4[:int(1.3 * S.TAXA)], 1.3, 0.3), 0.05, 0.01), 78.7, 1.0)
    EVENTOS.append(("criatura final (38)", 78.9, 79.9))

    # ---- os golpes e os móveis, na pancada do quadro da ação
    sl = _efeito("Monster_slamming_int_#4", pico_db=-1, rms_db=-11)
    poe_pico(fx, sl, 61.46, "golpe na porta de aço 1")
    poe_pico(fx, sl * 1.15, 62.29, "golpe na porta de aço 2")
    poe_pico(fx, _efeito("Metal_filing_cabinet_#3", pico_db=-4, rms_db=-13), 55.75, "arquivo tomba (27)")
    poe_pico(fx, _efeito("Metal_filing_cabinet_#4", pico_db=-2, rms_db=-9), 1401 / 24, "mesa tomba (28)")

    # ---- a respiração e os passos da fuga (ElevenLabs): a corrida do 26 ao 36, e sozinha no preto do 31
    def resp(nome, t0, db, fim=None, nm="respiração"):
        x = _efeito(nome, rms_db=db, pico_db=db + 12)
        if fim:
            x = x[:int(fim * S.TAXA)]
        x = _suave(x, 0.4, 0.5)
        poe(fx, x, t0, f"{nm} {t0:.1f}")
    resp("Panicked_heavy_breat_#1", 52.0, -19)
    resp("Panicked_heavy_breat_#4", 56.6, -19)
    resp("Panicked_heavy_breat_#1", 60.6, -18)
    resp("Panicked_heavy_breat_#2", 62.2, -15, nm="respiração no preto (31)")
    resp("Panicked_heavy_breat_#3", 63.4, -13, nm="respiração no preto (31)")
    resp("Panicked_heavy_breat_#4", 64.8, -18)
    resp("Panicked_heavy_breat_#1", 68.0, -17)

    # ---- a lanterna (ruído): os cliques e o zumbido que falha (19, 31, 34, 35)
    def clique(t0, db=-14):
        k = int(0.012 * S.TAXA)
        c = S._banda(rng.standard_normal(k + 300), 1500, 9000, 2)[:k] * np.exp(-np.arange(k) / (k / 4)) * 1.0
        th = np.sin(2 * np.pi * 70 * np.arange(int(0.06 * S.TAXA)) / S.TAXA) * np.exp(-np.arange(int(0.06 * S.TAXA)) / (0.012 * S.TAXA)) * 0.6
        y = np.zeros(len(th))
        y[:k] += c / (np.abs(c).max() + 1e-9)
        y += th
        S._poe(fx, y / (np.abs(y).max() + 1e-9) * _db(db), t0, 1.0)

    def zumbido(t0, dur, db=-26):
        m = int(dur * S.TAXA)
        tt = np.arange(m) / S.TAXA
        z = np.sign(np.sin(2 * np.pi * (120 - 40 * tt / dur) * tt)) * 0.5 + 0.5 * np.sin(2 * np.pi * 240 * tt)
        z = S._banda(z, 80, 2500, 2) * np.clip(1 - tt / dur, 0, 1) ** 1.5 * (0.6 + 0.4 * (rng.random(m // 400 + 2).repeat(400)[:m]))
        S._poe(fx, np.stack([z, z], 1) * _db(db) / (np.abs(z).max() + 1e-9), t0, 1.0)
    for q, (fo, de, dip) in sorted(rajadas().items()):
        if dip > 0 and rng.random() < 0.7:
            clique(q / FPS, -15)
    zumbido(1502 / 24, 0.35)                    # a lanterna morre
    clique(1502 / 24, -10)
    clique(63.55, -9); clique(63.95, -9)         # ele bate na lanterna
    zumbido(1552 / 24 - 0.1, 0.25, -24)
    clique(1552 / 24, -10)                      # a lanterna volta
    zumbido(1608 / 24, 0.3, -26)

    # ---- o chiado em cada falha da câmera (ruído)
    for q, (fo, de, dip) in rajadas().items():
        k = int(1.0 / FPS * S.TAXA * (1 + de))
        h = _ruido(rng, 1.0 / FPS * (1 + de), 1500, 12000, 0.001, 0.03) * min(1.0, fo) * (0.5 + de)
        S._poe(fx, np.stack([h, np.roll(h, 40)], 1), q / FPS, _db(-23))
    # o chiado contínuo da visão noturna (baixíssimo)
    for q in range(1680, 1709):
        pass

    def mixar(faixas):
        mix = sum(faixas)
        a = np.abs(mix)
        mix = np.where(a > 0.7, np.sign(mix) * (0.7 + 0.25 * np.tanh((a - 0.7) / 0.25)), mix)    # o limite suave
        pico = float(np.max(np.abs(mix)))
        return mix * (10 ** (-1 / 20) / max(pico, 1e-9)), pico
    com, p1 = mixar((mus, voz, fx))
    sem, p2 = mixar((voz, fx))
    for nome, mix in (("som_com_musica.wav", com), ("som_sem_musica.wav", sem)):
        S.wavfile.write(os.path.join(PASTA, "som", nome), S.TAXA, (np.clip(mix, -1, 1) * 32767).astype(np.int16))
        print(nome, f"{len(mix) / S.TAXA:.3f} s")
    # ---- a tabela de níveis: cada efeito contra a música do mesmo trecho (na mistura final, com a mesma escala)
    esc = com.max() / max(1e-9, (mus + voz + fx).max()) if False else None
    k1 = (10 ** (-1 / 20)) / max(p1, 1e-9)
    linhas = ["nível (dBFS RMS na mistura com música) por trecho: a música sozinha, a voz, os efeitos, e o efeito menos a música",
              f"fundo da introdução (a música de 1,2 a 10,6 s): {info['fundo_intro_db']} dB antes da escala final; a voz ativa +{VOZ_ACIMA:.0f} dB: "
              f"{info['voz_ativa_db']} dB; pico da voz {info['pico_voz']}", f"escala final da mistura com música: {20 * np.log10(k1):+.1f} dB (pico antes do limite {p1:.2f})", "",
              f"{'trecho':36s} {'t0':>6s} {'t1':>6s} {'música':>8s} {'voz':>7s} {'efeitos':>8s} {'efeito-música':>14s}"]
    for nome, a, b in sorted(EVENTOS, key=lambda e: e[1]):
        sl_ = slice(int(a * S.TAXA), int(b * S.TAXA))
        mm, vv, ff = (_rms_db(x[sl_] * k1) for x in (mus, voz, fx))
        linhas.append(f"{nome:36s} {a:6.2f} {b:6.2f} {mm:8.1f} {vv:7.1f} {ff:8.1f} {ff - mm:14.1f}")
    pic = {"música (pico geral)": mus, "voz": voz, "efeitos": fx}
    linhas += ["", "picos na mistura final (dBFS): " + ", ".join(f"{k} {20 * np.log10(np.abs(x * k1).max() + 1e-9):.1f}" for k, x in pic.items())]
    txt = "\n".join(linhas)
    open(os.path.join(PASTA, "som", "niveis.txt"), "w", encoding="utf-8").write(txt)
    print(txt)
    return com


# ------------------------------------------------------------------------------------------- a saída
def codificar():
    os.makedirs(DESTINO, exist_ok=True)
    os.makedirs(POS_RENDER, exist_ok=True)
    com = os.path.join(DESTINO, "trailer-03-terror.mp4")
    sem = os.path.join(DESTINO, "trailer-03-terror-sem-musica.mp4")
    P.codificar(FINAL, os.path.join(PASTA, "som", "som_com_musica.wav"), com)
    P.codificar(FINAL, os.path.join(PASTA, "som", "som_sem_musica.wav"), sem)
    previa = os.path.join(POS_RENDER, "previa_540x960.mp4")
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", com, "-vf", "scale=540:960", "-c:v", "libx264", "-crf", "27", "-preset", "medium",
                    "-c:a", "aac", "-b:a", "128k", "-movflags", "+faststart", previa], check=True)
    print("vídeos em", DESTINO, "e a prévia", previa)


def folha(k=48):
    """A folha de contato: k quadros de ponta a ponta com o tempo."""
    from PIL import ImageDraw
    por = 8
    w, h = 180, 320
    qs = [int(round(i * (N - 1) / (k - 1))) for i in range(k)]
    im = Image.new("RGB", (por * w, ((k + por - 1) // por) * (h + 16)), (12, 12, 12))
    d = ImageDraw.Draw(im)
    for i, q in enumerate(qs):
        p = os.path.join(FINAL, f"v_{q:04d}.png")
        if os.path.exists(p):
            im.paste(Image.open(p).convert("RGB").resize((w, h)), ((i % por) * w, (i // por) * (h + 16) + 16))
        d.text(((i % por) * w + 3, (i // por) * (h + 16) + 2), f"q{q} {q / FPS:.1f}s p{plano_de(q)}", fill=(230, 230, 200))
    os.makedirs(POS_RENDER, exist_ok=True)
    im.save(os.path.join(POS_RENDER, "folha_pos.png"))
    print("folha", os.path.join(POS_RENDER, "folha_pos.png"))


def verificar():
    for f in (os.path.join(DESTINO, "trailer-03-terror.mp4"), os.path.join(DESTINO, "trailer-03-terror-sem-musica.mp4")):
        r = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "stream=codec_type,duration,nb_frames", "-of", "csv=p=0", f],
                           capture_output=True, text=True)
        print(os.path.basename(f), r.stdout.strip().replace("\n", " | "), f"{os.path.getsize(f) / 1e6:.1f} MB")


def mapa():
    m = planos()
    falta = [q for q, (n, c) in m.items() if c and not (os.path.exists(c) and os.path.getsize(c) > 3000)]
    pretos = [q for q, (n, c) in m.items() if c is None]
    print(f"quadros {N} ({N / FPS:.2f} s); render 0-{max(m)}; letreiro {Q_LET}-{Q_PRETO - 1}; preto {Q_PRETO}-{N - 1}")
    print("faltam no disco:", falta[:20], len(falta))
    print("pretos:", min(pretos), max(pretos), len(pretos))
    for n in sorted({v[0] for v in m.values()}):
        qs = [q for q, v in m.items() if v[0] == n]
        print(f"plano {n:2d}: {min(qs)}-{max(qs)} ({min(qs) / FPS:.2f}-{(max(qs) + 1) / FPS:.2f} s){' VN' if n in VN else ''}")
    print("rajadas:", len(rajadas()), "quadros")


def main():
    a = sys.argv[1:]
    if a and a[0] == "teste":
        os.makedirs(os.path.dirname(os.path.abspath(a[2])), exist_ok=True)
        P.gravar(quadro_final(int(a[1])), a[2])
        print("ok", a[2])
    elif a and a[0] == "quadros":
        montar(int(a[1]), int(a[2]))
    elif a and a[0] == "som":
        montar_som()
    elif a and a[0] == "codificar":
        codificar()
    elif a and a[0] == "folha":
        folha()
    elif a and a[0] == "verificar":
        verificar()
    elif a and a[0] == "mapa":
        mapa()
    else:
        montar()
        montar_som()
        codificar()
        folha()
        verificar()


if __name__ == "__main__":
    main()
