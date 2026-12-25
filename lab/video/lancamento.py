# -*- coding: utf-8 -*-
"""O VÍDEO DO LANÇAMENTO (25/12/2026): ~30 s de cortes dos trailers já feitos (o Reel 01, o Trailer 2 e o Trailer 3) na batida de
"Bonesaw" (Ghostemane, a música do Trailer 3), terminando no letreiro com "Já disponível" e "Baixe agora · link na bio". Python
(numpy, Pillow) e ffmpeg, no molde do montagem_d3.py; o documento é docs/video/lancamento.md.

    python lab/video/lancamento.py mapa          a linha do tempo: cada plano, de onde vem e quando entra
    python lab/video/lancamento.py teste Q ...   quadros de teste (lancamento\\teste\\) e a folha deles
    python lab/video/lancamento.py render        o vídeo inteiro (com e sem a música) e a prévia leve

O trecho da música: de 20,31 s a 50,61 s do arquivo (o último grave da introdução, a subida, a 1ª estrofe e o começo da pausa que
o dono ouviu "perto dos 49"). A grade (medida em 22/10/2026, docs/video/trailer-03-fora-das-cidades.md): a batida k cai em
21,165 + k x 0,857143 s da música, ou seja, em 0,855 + k x 0,857143 s do vídeo. Os quatro buracos da batida (23,05, 26,90, 30,00
e 34,70 s da música) levam o VHS forte; o letreiro entra de pancada na batida 28.
"""
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pos as P  # noqa: E402
import titulos as T  # noqa: E402

FPS, W, H = 24, 1080, 1920
RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
REELS = os.path.join(RAIZ, "docs", "video", "reels")
FONTE = {
    "r1": os.path.join(REELS, "reel-01-devils-den", "reel-01-devils-den-sem-musica.mp4"),
    "t2": os.path.join(REELS, "trailer-02-decoracoes", "trailer-02-decoracoes-sem-musica.mp4"),
    "t3": os.path.join(REELS, "trailer-03-terror", "trailer-03-terror-sem-musica.mp4"),
}
PASTA = os.path.join(P.VIDEO, "lancamento")
MUSICA = os.path.join(P.VIDEO, "trailer-03", "musica.mp3")
DESTINO = os.path.join(REELS, "lancamento")

M0 = 20.31                                   # o começo do trecho, na música
DURACAO = 30.30
N = int(round(DURACAO * FPS))                # 727 quadros
B0, BAT = 21.165 - M0, 0.857143              # a batida 0 no vídeo e o período
BURACOS = [(a - M0, b - M0) for a, b in ((23.05, 23.75), (26.90, 27.60), (30.00, 30.60), (34.70, 35.65))]
B_LETREIRO = 28
AMARELO = (0.98, 0.80, 0.16)

# (fonte, início e fim do plano na fonte, batidas). O 1º plano vai do quadro 0 até a batida 0.
PLANOS = [
    ("t3", 7.4, 12.3, None),       # a cidade de noite, a subida
    # I. o mundo de dia (Reel 01), 2 batidas por plano
    ("r1", 11.6, 14.2, 2),         # a caminhonete no ermo
    ("r1", 22.9, 25.6, 2),         # as ruínas
    ("r1", 28.6, 29.9, 2),         # o pátio dos trens
    ("r1", 31.4, 34.1, 2),         # a cidade em ruínas
    # II. as decorações (Trailer 2), 1 batida por plano
    ("t2", 12.0, 14.5, 1),         # a caçamba e o braço
    ("t2", 19.0, 20.1, 1),         # a loja
    ("t2", 20.6, 21.9, 1),         # as carteiras da escola
    ("t2", 25.1, 26.5, 1),         # a lavanderia
    ("t2", 26.6, 28.0, 1),         # os armários
    ("t2", 28.1, 29.0, 1),         # as prateleiras
    ("t2", 33.3, 34.0, 1),         # o vaso
    ("t2", 36.8, 40.1, 1),         # o restaurante
    # III. fora das cidades, de noite (Trailer 3), 1 batida por plano
    ("t3", 5.6, 7.2, 1),           # o avião caído
    ("t3", 15.0, 15.8, 1),         # a visão noturna
    ("t3", 16.7, 18.9, 1),         # a sala azul
    ("t3", 18.9, 19.8, 1),         # a visão noturna de cima
    ("t3", 22.7, 26.7, 1),         # a mão e a lanterna
    ("t3", 26.7, 27.7, 1),         # a visão noturna no corredor
    ("t3", 29.5, 30.3, 1),         # o acampamento
    ("t3", 40.4, 41.6, 1),         # a fogueira
    ("t3", 45.0, 52.8, 1),         # a porta
    ("t3", 58.0, 59.5, 1),         # a fuga
    ("t3", 65.9, 67.0, 1),         # a visão noturna na fuga
    ("t3", 70.0, 71.7, 1),         # a criatura
]


def tb(b):
    """O tempo (s, no vídeo) da batida b."""
    return B0 + b * BAT


def qt(t):
    return int(round(t * FPS))


def linha_do_tempo():
    """[(q0, q1, plano)] e o quadro do letreiro."""
    segs, b = [], 0
    segs.append((0, qt(tb(0)), PLANOS[0]))
    for p in PLANOS[1:]:
        segs.append((qt(tb(b)), qt(tb(b + p[3])), p))
        b += p[3]
    assert b == B_LETREIRO, b
    return segs, qt(tb(B_LETREIRO))


_cache = {}


def ler_plano(p):
    """Os quadros do plano (o trecho da fonte inteiro, float 0..1), lidos uma vez."""
    chave = (p[0], p[1])
    if chave not in _cache:
        dur = p[2] - p[1]
        r = subprocess.run(["ffmpeg", "-v", "error", "-ss", f"{p[1]:.3f}", "-i", FONTE[p[0]], "-t", f"{dur:.3f}",
                            "-f", "rawvideo", "-pix_fmt", "rgb24", "-"], capture_output=True, check=True)
        a = np.frombuffer(r.stdout, np.uint8).reshape(-1, H, W, 3)
        _cache[chave] = a
    return _cache[chave]


def no_buraco(t):
    for a, b in BURACOS:
        if a <= t < b:
            return (t - a) / (b - a)
    return None


def letreiro(i):
    """A caveira na frente do símbolo, MINECRAFT, DEVILS DEN com o sangue, 'Já disponível' inclinado e 'Baixe agora · link na
    bio'. O fundo: a criatura (o último plano), escura. 'i' é o quadro desde a entrada."""
    if "fundo" not in _cache:
        a = ler_plano(PLANOS[-1])
        _cache["fundo"] = a[-1].astype(np.float32) / 255.0
    base = _cache["fundo"] * 0.30
    t = i / FPS
    pulso = math.exp(-((t % BAT) / BAT) * 6.0)
    if "trifolio" not in _cache:
        _cache["trifolio"] = T.simbolo_radioativo(560)
    entra = min(1.0, (i + 1) / 3.0)
    esc = 1.18 - 0.18 * (1 - (1 - min(1.0, i / 6.0)) ** 3)
    tri = Image.fromarray((_cache["trifolio"] * 255).astype(np.uint8), "RGBA").rotate(-i * 0.35, Image.BICUBIC)
    tri = P._escala_rgba(np.asarray(tri, np.float32) / 255.0, esc)
    cy = 560
    halo = P._brilho(tri, 26, 0.55 + 0.45 * pulso, (1.0, 0.8, 0.2), chave=("lanc", 26, round(esc, 4)))
    T.cola(base, halo, (W - halo.shape[1]) // 2, cy - halo.shape[0] // 2, opacidade=entra)
    T.cola(base, tri, (W - tri.shape[1]) // 2, cy - tri.shape[0] // 2, opacidade=entra)
    verde = (0.30 + 0.5 * pulso, 1.0, 0.20 + 0.3 * pulso)
    cav = P._escala_rgba(T.caveira_rgba(14, olho=verde), esc)
    T.cola(base, cav, (W - cav.shape[1]) // 2, cy - cav.shape[0] // 2 + 20, opacidade=entra)

    def surge(atraso, dur=4.0):
        return min(1.0, max(0.0, (i - atraso) / dur))
    if "minecraft" not in _cache:
        _cache["minecraft"] = T.texto_rgba("MINECRAFT", 11, (0.95, 0.95, 0.93))
        t2 = T.texto_rgba("DEVILS DEN", 16, (0.70, 0.04, 0.06), sombra=(0.16, 0.0, 0.0))
        _cache["devils"] = (t2, T.gotas(T.mascara_do_texto("DEVILS DEN"), 16, n=13))
        s = T.texto_rgba("Já disponível", 9, AMARELO, sombra=(0.30, 0.20, 0.0))
        _cache["sub"] = np.asarray(Image.fromarray((s * 255).astype(np.uint8), "RGBA").rotate(5, Image.BICUBIC, expand=True),
                                   np.float32) / 255
        _cache["baixe"] = T.texto_rgba("Baixe agora · link na bio", 5, (0.93, 0.93, 0.90))
    t1 = _cache["minecraft"]
    T.cola(base, t1, (W - t1.shape[1]) // 2, 875, opacidade=surge(2))
    t2, gs = _cache["devils"]
    camada = np.zeros((H, W, 4), np.float32)
    x2, y2 = (W - t2.shape[1]) // 2, 975
    camada[y2:y2 + t2.shape[0], x2:x2 + t2.shape[1]] = t2
    T.desenha_gotas(camada, (x2, y2), gs, 16, min(1.0, max(0.0, (i - 6) / 70.0)))
    camada[..., 3] *= surge(4)
    T.cola(base, camada, 0, 0)
    s = _cache["sub"]
    pisca = 1.0 if i < 24 else (0.75 + 0.25 * pulso)
    T.cola(base, s, (W - s.shape[1]) // 2, 1195, opacidade=surge(10) * pisca)
    d = _cache["baixe"]
    T.cola(base, d, (W - d.shape[1]) // 2, 1350, opacidade=surge(22, 6))
    return P._com_marca(base)


def quadro(q, segs, q_let):
    t = q / FPS
    if q >= q_let:
        i = q - q_let
        img = letreiro(i)
        if i < 6:                                            # a pancada: o clarão e a falha
            img = P.vhs(img, q, 0.9, max(0.0, 1.0 - i / 6.0), semente=5)
            img = np.clip(img + 0.55 * math.exp(-i / 1.6), 0, 1)
        fim = qt(DURACAO - 0.5)
        if q > fim:                                          # o fim apaga
            img = img * max(0.0, 1.0 - (q - fim) / (N - fim))
        return img
    for q0, q1, p in segs:
        if q0 <= q < q1:
            break
    a = ler_plano(p)
    k = q - q0
    img = a[min(k, len(a) - 1)].astype(np.float32) / 255.0
    if q0 == 0:                                              # a entrada: do preto, com o chiado
        img = img * min(1.0, q / 10.0)
    u = no_buraco(t)
    if u is not None:                                        # o buraco da batida: a fita falha
        return P.vhs(img, q, 0.95, 0.35 + 0.6 * abs(math.sin(q * 0.7)), semente=3)
    if 0 < q0 and k < 3:                                     # o corte: a falha curta
        return P.vhs(img, q, 0.6, 0.7 * (1 - k / 3.0), semente=1)
    return img


def mapa():
    segs, q_let = linha_do_tempo()
    for q0, q1, p in segs:
        print(f"{q0 / FPS:6.2f} a {q1 / FPS:6.2f} s ({q1 - q0:3d} q)  {p[0]} {p[1]:5.1f} s")
    print(f"{q_let / FPS:6.2f} a {DURACAO:.2f} s  o letreiro;  {N} quadros")


def testes(qs):
    os.makedirs(os.path.join(PASTA, "teste"), exist_ok=True)
    segs, q_let = linha_do_tempo()
    ims = []
    for q in qs:
        im = Image.fromarray((np.clip(quadro(q, segs, q_let), 0, 1) * 255 + 0.5).astype(np.uint8))
        im.save(os.path.join(PASTA, "teste", f"q{q:04d}.jpg"), quality=88)
        ims.append(im.resize((270, 480)))
    folha = Image.new("RGB", (270 * min(8, len(ims)), 480 * ((len(ims) + 7) // 8)))
    for k, im in enumerate(ims):
        folha.paste(im, ((k % 8) * 270, (k // 8) * 480))
    folha.save(os.path.join(PASTA, "teste", "folha_teste.jpg"), quality=85)
    print(os.path.join(PASTA, "teste", "folha_teste.jpg"))


def render():
    import time
    os.makedirs(DESTINO, exist_ok=True)
    os.makedirs(PASTA, exist_ok=True)
    com = os.path.join(DESTINO, "lancamento.mp4")
    sem = os.path.join(DESTINO, "lancamento-sem-musica.mp4")
    previa = os.path.join(PASTA, "previa_540x960.mp4")
    segs, q_let = linha_do_tempo()
    filtro = f"atrim=start={M0}:duration={DURACAO},asetpts=PTS-STARTPTS,afade=t=in:d=0.05,afade=t=out:st={DURACAO - 0.8}:d=0.8"
    cmd = ["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-",
           "-i", MUSICA, "-map", "0:v", "-map", "1:a", "-af", filtro, "-c:v", "libx264", "-preset", "medium", "-crf", "20",
           "-maxrate", "16M", "-bufsize", "32M", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "192k",
           "-t", f"{N / FPS:.3f}", "-movflags", "+faststart", com]
    ff = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    t0 = time.time()
    for q in range(N):
        ff.stdin.write((np.clip(quadro(q, segs, q_let), 0, 1) * 255 + 0.5).astype(np.uint8).tobytes())
        if q % 120 == 0:
            print(f"  quadro {q} de {N} ({time.time() - t0:.0f} s)", flush=True)
    ff.stdin.close()
    ff.wait()
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", com, "-map", "0:v", "-c", "copy", "-movflags", "+faststart", sem], check=True)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", com, "-vf", "scale=540:960", "-c:v", "libx264", "-crf", "27",
                    "-c:a", "aac", "-b:a", "128k", "-movflags", "+faststart", previa], check=True)
    print(f"pronto em {time.time() - t0:.0f} s:", com, sem, previa)


def main():
    a = sys.argv[1:]
    if not a or a[0] == "mapa":
        mapa()
    elif a[0] == "teste":
        testes([int(x) for x in a[1:]])
    elif a[0] == "render":
        render()
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
