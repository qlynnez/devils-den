# -*- coding: utf-8 -*-
"""O VÍDEO DE FALA DO LANÇAMENTO (25/12/2026): o vídeo do dono falando para a câmera (o template, 1080 x 1920, 30 quadros/s,
118,3 s) tem a metade de cima com o rosto dele e a de baixo preta (as linhas 960 a 1919). Este script preenche a metade de baixo
com os planos dos trailers já feitos, em ordem (o dia do Reel 01, as decorações do Trailer 2, o metrô da Demonstração 1 e a noite
do Trailer 3), cada um recortado na faixa do meio (1080 x 960, das linhas 480 a 1439), com cortes secos. O som é só o do dono.
O documento é docs/video/fala-do-lancamento.md.

    python lab/video/fala_lancamento.py mapa            a lista dos trechos e a soma
    python lab/video/fala_lancamento.py render [TPL]    o vídeo final e a prévia (TPL: o caminho do template)
"""
import os
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pos as P  # noqa: E402

RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
REELS = os.path.join(RAIZ, "docs", "video", "reels")
FONTE = {
    "r1": os.path.join(REELS, "reel-01-devils-den", "reel-01-devils-den-sem-musica.mp4"),
    "t2": os.path.join(REELS, "trailer-02-decoracoes", "trailer-02-decoracoes-sem-musica.mp4"),
    "t3": os.path.join(REELS, "trailer-03-terror", "trailer-03-terror-sem-musica.mp4"),
    "d1": os.path.join(REELS, "demo-alpha-1-0", "demo-1-transporte.mp4"),
}
TEMPLATE = os.path.join(os.path.expanduser("~"), "Downloads", "Template Vídeo do Lançamento.mp4")
PASTA = os.path.join(P.VIDEO, "fala-lancamento")
DESTINO = os.path.join(REELS, "fala-do-lancamento")
FPS = 30

# Os planos de cada trailer (início e fim em s, medidos pela diferença entre quadros em 25/12/2026). Saíram: a introdução de
# fora do jogo e os letreiros (o Reel 01), o aviso do começo e o letreiro (os Trailers 2 e 3), e os planos quase pretos do
# Trailer 3, que na faixa de baixo se confundiriam com o preto do template.
TRECHOS = [
    ("r1", 11.42, 34.12),                                      # o Reel 01: o mundo de dia
    ("t2", 3.12, 40.08),                                       # o Trailer 2: as decorações
    ("d1", 20.0, 27.0),                                        # a Demonstração 1: o túnel do metrô
    ("t3", 2.04, 3.75), ("t3", 5.46, 20.88), ("t3", 22.00, 30.29), ("t3", 33.79, 34.50),   # o Trailer 3: de noite
    ("t3", 34.88, 40.17), ("t3", 40.33, 52.79), ("t3", 58.00, 59.71), ("t3", 60.92, 62.38),
    ("t3", 65.92, 69.50), ("t3", 70.00, 71.71),
]


def duracao(f):
    return float(subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", f],
                                capture_output=True, text=True).stdout)


def mapa(total=None):
    soma = 0.0
    for n, a, b in TRECHOS:
        print(f"{soma:7.2f} s  {n} {a:6.2f} a {b:6.2f} ({b - a:5.2f} s)")
        soma += b - a
    print(f"soma: {soma:.2f} s" + (f"; o template: {total:.2f} s" if total else ""))
    return soma


def render(tpl):
    os.makedirs(PASTA, exist_ok=True)
    os.makedirs(DESTINO, exist_ok=True)
    total = duracao(tpl)
    soma = mapa(total)
    assert soma >= total - 0.05, "os trechos não cobrem o template"
    entrada = []                                         # cada trecho é uma entrada (a 0 é o template): -ss e -t na entrada
    for n, a, b in TRECHOS:
        entrada += ["-ss", f"{a:.3f}", "-t", f"{b - a:.3f}", "-i", FONTE[n]]
    partes, rotulos = [], []
    for k, (n, a, b) in enumerate(TRECHOS):
        partes.append(f"[{k + 1}:v]setpts=PTS-STARTPTS,fps={FPS},crop=1080:960:0:480,setsar=1[p{k}]")
        rotulos.append(f"[p{k}]")
    grafo = ";".join(partes) + ";" + "".join(rotulos) + f"concat=n={len(TRECHOS)}:v=1:a=0,trim=duration={total},setpts=PTS-STARTPTS[baixo];" \
        "[0:v]setpts=PTS-STARTPTS[cima];[cima][baixo]overlay=0:960:eof_action=pass[v]"
    script = os.path.join(PASTA, "grafo.txt")
    with open(script, "w", encoding="utf-8") as fh:
        fh.write(grafo)
    saida = os.path.join(DESTINO, "fala-do-lancamento.mp4")
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", tpl] + entrada +
                   ["-/filter_complex", script, "-map", "[v]", "-map", "0:a", "-c:v", "libx264", "-preset", "medium",
                    "-crf", "20", "-maxrate", "16M", "-bufsize", "32M", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "192k",
                    "-t", f"{total:.3f}", "-movflags", "+faststart", saida], check=True)
    previa = os.path.join(PASTA, "previa_540x960.mp4")
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", saida, "-vf", "scale=540:960", "-c:v", "libx264", "-crf", "27",
                    "-c:a", "aac", "-b:a", "128k", "-movflags", "+faststart", previa], check=True)
    print("pronto:", saida, previa)


def main():
    a = sys.argv[1:]
    if not a or a[0] == "mapa":
        mapa()
    elif a[0] == "render":
        render(a[1] if len(a) > 1 else TEMPLATE)
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
