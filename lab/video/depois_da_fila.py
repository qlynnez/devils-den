# -*- coding: utf-8 -*-
"""O VIGIA da fila de render (17/10/2026): espera o "a fila acabou" no registro da fila (lab/video/fila_render.py) e então monta o
Reel 01 inteiro (lab/video/pos.py reel-01: os 956 quadros com o VHS, o encerramento e o @, e os dois mp4 em
docs/video/reels/reel-01-devils-den/). Roda desacoplado, para o vídeo sair mesmo sem ninguém olhando.

    python lab/video/depois_da_fila.py
"""
import datetime
import os
import subprocess
import sys
import time

PASTA = r"C:\Users\pedro\.devilsden-build-video\video\reel-01"
LOG = os.path.join(PASTA, "fila_render.log")
POS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "pos.py")


def registra(msg):
    with open(LOG, "a", encoding="utf-8") as f:
        f.write(f"{datetime.datetime.now():%d/%m/%Y %H:%M:%S}  {msg}\n")


def main():
    while True:
        try:
            texto = open(LOG, encoding="utf-8").read()
        except OSError:
            texto = ""
        if "a fila acabou" in texto:
            break
        time.sleep(60)
    registra("a montagem começa (pos.py reel-01)")
    r = subprocess.run([sys.executable, "-I", POS, "reel-01"], capture_output=True, text=True, errors="replace")
    fim = (r.stdout + r.stderr).strip().splitlines()[-3:]
    registra(f"a montagem terminou (saída {r.returncode}): {' | '.join(fim)}")


if __name__ == "__main__":
    main()
