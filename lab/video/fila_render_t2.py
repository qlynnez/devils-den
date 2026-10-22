"""A fila de render do Trailer 2 (21/10/2026): um Blender por faixa de quadros contínua de cada locação, em segundo plano.

    python lab/video/fila_render_t2.py [locação ...]

Os quadros saem em trailer-02\\quadros\\<locação>\\f_NNNN.png. A cena já guarda use_overwrite = False e use_placeholder = True:
se o Blender fechar, rodar de novo continua do quadro que faltava. O andamento fica em trailer-02\\quadros\\andamento.txt.
"""
import os
import subprocess
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import trailer02 as T

ORDEM = ["palco", "comercio", "escola2", "banco2", "shopping2", "cabeleireiro2", "centro", "bar"]


def faixas(loc):
    """Os planos da locação juntados em faixas de quadros contínuas."""
    fs = sorted(T.quadros(n) for n in T.PLANOS[loc])
    out = []
    for a, b in fs:
        if out and a <= out[-1][1] + 1:
            out[-1][1] = max(out[-1][1], b)
        else:
            out.append([a, b])
    return out


def limpa_reservas():
    """Os quadros vazios (a reserva) de uma fila interrompida seriam pulados na volta: apaga."""
    base = os.path.join(T.PASTA, "quadros")
    for raiz, _d, arqs in os.walk(base):
        for f in arqs:
            p = os.path.join(raiz, f)
            if f.endswith(".png") and os.path.getsize(p) == 0:
                os.remove(p)


def main():
    locs = sys.argv[1:] or ORDEM
    pasta = os.path.join(T.PASTA, "quadros")
    os.makedirs(pasta, exist_ok=True)
    log = os.path.join(pasta, "andamento.txt")
    limpa_reservas()
    t0 = time.time()
    for loc in locs:
        blend = os.path.join(T.PASTA, "blend", loc + ".blend")
        for a, b in faixas(loc):
            t1 = time.time()
            r = subprocess.run([T.BLENDER, "-b", blend, "-s", str(a), "-e", str(b), "-a"], capture_output=True, text=True,
                               encoding="utf-8", errors="replace")
            ok = r.returncode == 0
            with open(log, "a", encoding="utf-8") as f:
                f.write(f"{time.strftime('%H:%M:%S')} {loc} {a}-{b}: {'ok' if ok else 'ERRO ' + str(r.returncode)} "
                        f"em {time.time() - t1:.0f} s (total {time.time() - t0:.0f} s)\n")
            if not ok:
                with open(os.path.join(pasta, f"erro_{loc}_{a}.log"), "w", encoding="utf-8") as f:
                    f.write(r.stdout[-6000:] + "\n" + r.stderr[-3000:])
    with open(log, "a", encoding="utf-8") as f:
        f.write(f"{time.strftime('%H:%M:%S')} FIM em {time.time() - t0:.0f} s\n")


if __name__ == "__main__":
    main()
