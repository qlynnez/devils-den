# -*- coding: utf-8 -*-
"""A FILA DE RENDER do Reel 01 (17/10/2026): renderiza as cenas uma depois da outra no Blender em segundo plano (blender -b), sem a
janela do Blender. Cada .blend tem o "não sobrescrever" e o "reservar o quadro" ligados: se a fila parar, rodar de novo continua de
onde parou. O registro (o começo e o fim de cada cena, os quadros prontos) vai para <video>\\reel-01\\fila_render.log.

    python lab/video/fila_render.py            (de preferência desacoplado: Start-Process, para sobreviver ao terminal)
"""
import datetime
import os
import subprocess
import sys

BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
PASTA = r"C:\Users\pedro\.devilsden-build-video\video\reel-01"
# (o .blend, a cena) na ordem: o corpo primeiro (o mais importante), a introdução por último
FILA = [
    ("rodovia", "DD_rodovia"),
    ("cidade", "DD_cidade"),
    ("bioma_deserto", "DD_bioma_deserto"),
    ("bioma_vulcanico", "DD_bioma_vulcanico"),
    ("bioma_leito", "DD_bioma_leito"),
    ("bioma_floresta", "DD_bioma_floresta"),
    ("industria", "DD_industria"),
    ("militar", "DD_militar"),
    ("cidade", "DD_cidade_fim"),
    ("intro", "DD_intro"),
]


def registra(msg):
    linha = f"{datetime.datetime.now():%d/%m/%Y %H:%M:%S}  {msg}"
    print(linha, flush=True)
    with open(os.path.join(PASTA, "fila_render.log"), "a", encoding="utf-8") as f:
        f.write(linha + "\n")


def quadros_prontos():
    n = 0
    for sub in ("corpo", "intro"):
        d = os.path.join(PASTA, "quadros", sub)
        if os.path.isdir(d):
            n += sum(1 for f in os.listdir(d) if f.endswith(".png") and os.path.getsize(os.path.join(d, f)) > 20000)
    return n


def limpa_reservas():
    """O quadro reservado (o arquivo vazio do "placeholder") de uma fila interrompida seria pulado na volta: apaga."""
    n = 0
    for sub in ("corpo", "intro"):
        d = os.path.join(PASTA, "quadros", sub)
        if os.path.isdir(d):
            for f in os.listdir(d):
                p = os.path.join(d, f)
                if f.endswith(".png") and os.path.getsize(p) == 0:
                    os.remove(p)
                    n += 1
    return n


def main():
    so = sys.argv[1:]
    registra(f"a fila começa ({quadros_prontos()} quadros prontos; {limpa_reservas()} reservas vazias apagadas)")
    for blend, cena in FILA:
        if so and cena not in so:
            continue
        caminho = os.path.join(PASTA, "blend", blend + ".blend")
        registra(f"{cena}: começa")
        r = subprocess.run([BLENDER, "-b", caminho, "-S", cena, "-a"], capture_output=True, text=True, errors="replace")
        erros = [l for l in (r.stdout + r.stderr).splitlines() if "Error" in l or "rror:" in l][:5]
        registra(f"{cena}: terminou (saída {r.returncode}; {quadros_prontos()} quadros prontos){' ERROS: ' + ' | '.join(erros) if erros else ''}")
    registra("a fila acabou")


if __name__ == "__main__":
    main()
