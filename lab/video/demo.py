# -*- coding: utf-8 -*-
"""AS DEMONSTRAÇÕES DO ALPHA 1.0 (19/10/2026): três vídeos verticais curtos (30 a 45 s) cortados da gravação de tela do dono
andando pela cidade, um por tema (o transporte, os locais internos, a cena urbana), como "gostinho" do Trailer 2. O efeito: a noite
com a lanterna do celular (a luz cai com a distância de cada ponto, estimada por um modelo de profundidade local), o VHS com a estática (lab/video/pos.py) e os textos ("Demonstração do
Alpha 1.0" no alto e o @ do dono embaixo, lab/video/titulos.py). O som é um ambiente gerado por código (o vento, o grave, o chiado
da fita e a estática nos cortes), sem o som da gravação. O documento: docs/video/demo-alpha-1-0.md.

    python lab/video/demo.py conferir          a folha dos cortes (3 quadros de cada trecho, já no recorte vertical)
    python lab/video/demo.py teste             um quadro de cada vídeo com todos os efeitos
    python lab/video/demo.py NOME [NOME...]    renderiza e codifica (transporte, internos, urbana; ou todos)
"""
import math
import os
import subprocess
import sys

import numpy as np
import onnxruntime as ort
from PIL import Image, ImageDraw
from scipy.io import wavfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pos  # noqa: E402
import som  # noqa: E402
import titulos as T  # noqa: E402

RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
GRAVACAO = r"C:\Users\pedro\Videos\Gravações de Tela\Gravação de Tela 2026-10-19 201332.mp4"
PASTA = r"C:\Users\pedro\.devilsden-build-video\video\demo-alpha"
DESTINO = os.path.join(RAIZ, "docs", "video", "reels", "demo-alpha-1-0")
W, H, FPS = 1080, 1920, 30
# o recorte vertical da gravação (1918 x 1198): sem a barra da janela (y < 30), sem os corações, a hotbar e a barra de tarefas
# (y > 1000); 542 x 964 no meio, ampliado para 1080 x 1920
RECORTE = "crop=542:964:688:32"
TEXTO = "Demonstração do Alpha 1.0"

# os trechos de cada vídeo, na ordem: (o segundo da gravação, a duração em s). Saíram do mapa da gravação (um quadro a cada 4 s,
# 19/10/2026), longe do chat dos comandos, das dicas de item, dos anéis verdes de carregamento e do personagem na rua.
CLIPES = {
    # o ponto de ônibus, a placa, o ônibus, o abrigo; a entrada do metrô, a plataforma, o trem, as placas, o túnel, o corredor, a
    # escada de saída e a rua
    # (19/10/2026: o trecho do trem perdeu o pulo para dentro do vagão e a queda, 4:21 a 4:22,8, a pedido do dono)
    "transporte": [(322, 4.0), (399, 3.0), (406, 3.0), (411, 3.0), (231.5, 3.0), (257, 3.5), (262.9, 3.0), (275, 3.0), (284, 3.0),
                   (298, 2.5), (306, 3.5), (311, 3.0)],
    # o mercado (o caixa, as gôndolas), a lanchonete (os bancos, a estufa), o restaurante, a loja, a casa, o outro mercado; o hospital
    # (a vidraça que trinca no ponto do golpe e estoura, 0:42 a 0:47,5, a pedido do dono; a recepção, os quartos, o corredor, a cama)
    "internos": [(151, 3.5), (155, 3.0), (168, 2.5), (360.5, 2.5), (363, 3.0), (339.5, 2.5), (371, 3.0), (423, 3.5),
                 (42.0, 5.5), (48.5, 3.0), (63, 3.0), (71, 3.0), (88.5, 2.5)],
    # a calçada, a ambulância, o carro enferrujado, a lixeira, a moto, a bicicleta na placa, a avenida, a rua com os carros, o
    # hidrante, os prédios destruídos; a entrada da igreja e a capela com a cruz (o fim)
    "urbana": [(7.5, 3.0), (12, 3.5), (98, 3.0), (139, 3.0), (195, 3.0), (334, 3.0), (395, 2.5), (327.5, 3.0), (383.5, 3.5),
               (459, 3.0), (491, 3.0), (495.5, 7.0)],
}
# o som de criatura (o dono, 19/10/2026: sutil, que dê medo e não se reconheça), nos trilhos do metrô: (o trecho, o segundo dentro
# dele, o tipo)
CRIATURA = {"transporte": [(6, 0.9, "rosnado"), (8, 0.8, "grito")]}
MODELO = os.path.join(os.path.dirname(PASTA), "modelos", "depth-anything-v2-small", "model.onnx")
PW, PH = 266, 476   # a entrada do modelo de profundidade (múltiplos de 14, em pé)
NOMES = {"transporte": "demo-1-transporte", "internos": "demo-2-locais-internos", "urbana": "demo-3-cena-urbana"}

_yy, _xx = (m.astype(np.float32) for m in np.mgrid[0:H, 0:W])
LUMA = np.array([0.2126, 0.7152, 0.0722], np.float32)
_cache = {}


def profundidade(img):
    """O inverso da distância de cada ponto (maior = mais perto), no tamanho da entrada: o Depth Anything V2 Small (Apache-2.0),
    rodando no computador pelo onnxruntime (19/10/2026, ~0,2 s por quadro)."""
    if "sessao" not in _cache:
        op = ort.SessionOptions()
        op.intra_op_num_threads = 5
        _cache["sessao"] = ort.InferenceSession(MODELO, op, providers=["CPUExecutionProvider"])
    peq = np.asarray(Image.fromarray((img * 255).astype(np.uint8)).resize((PW, PH), Image.BILINEAR), np.float32) / 255.0
    x = ((peq - [0.485, 0.456, 0.406]) / [0.229, 0.224, 0.225]).transpose(2, 0, 1)[None].astype(np.float32)
    sessao = _cache["sessao"]
    return sessao.run(None, {sessao.get_inputs()[0].name: x})[0][0]


_PE = np.clip((H - 5 - np.arange(H, dtype=np.float32)) / 160.0, 0, 1)[:, None, None]   # o pé da tela some no escuro


def lanterna(img, t, estado):
    """A noite com a lanterna do celular (a referência do dono, 19/10/2026): a luz sai da câmera e cai com o quadrado da distância,
    então o que está perto fica claro e o fundo fica quase preto; o foco é largo, no meio, e balança como na mão; entre quatro
    paredes a luz rebate e clareia um pouco o resto. 'estado' guarda a escala e a profundidade do quadro anterior (zera no corte),
    para a luz não piscar."""
    inv = profundidade(img)
    if estado.get("inv") is not None:
        inv = 0.65 * inv + 0.35 * estado["inv"]
    estado["inv"] = inv
    k = float(np.percentile(inv, 98)) + 1e-6
    estado["k"] = k if estado.get("k") is None else 0.85 * estado["k"] + 0.15 * k
    perto = np.clip(inv / estado["k"], 0.0, 1.5).astype(np.float32)
    dist = 1.0 / np.maximum(np.asarray(Image.fromarray(perto).resize((W, H), Image.BILINEAR)), 0.03)
    cx = W / 2 + 22 * math.sin(2 * math.pi * 0.23 * t) + 7 * math.sin(2 * math.pi * 0.71 * t + 1.3)
    cy = H * 0.53 + 18 * math.sin(2 * math.pi * 0.19 * t + 0.7) + 6 * math.sin(2 * math.pi * 0.9 * t)
    r = np.sqrt((_xx - cx) ** 2 + ((_yy - cy) * 0.9) ** 2) / 560.0
    direta = 1.35 * np.exp(-r ** 2.5) * (1 + 0.2 * np.exp(-(r / 0.35) ** 2)) / dist ** 2
    rebate = 0.10 * float(np.mean(np.minimum(direta, 1.0)))
    estado["rebate"] = rebate if estado.get("rebate") is None else 0.9 * estado["rebate"] + 0.1 * rebate
    perto_g = np.minimum(1.0 / dist, 1.0)                                       # o rebate só alcança o que está perto
    luz = (direta + estado["rebate"] * perto_g ** 2)[..., None] * np.array([1.0, 0.97, 0.92], np.float32)
    out = (img ** 2.2) * (luz + np.array([0.0015, 0.002, 0.0035], np.float32))  # mais o luar, quase nada
    out = (1.0 - np.exp(-1.7 * out)) ** 1.2                                     # o joelho do celular no claro e o preto afundado
    out = out ** (1 / 2.2)
    return out * _PE


def estatica(img, a, rng):
    """O chuvisco da fita (o grão grosso e as faixas), misturado por cima da imagem."""
    if a <= 0:
        return img
    g = rng.random((H // 3, W // 3), dtype=np.float32)
    g = np.repeat(np.repeat(g, 3, 0), 3, 1)
    ruido = np.clip(g * 0.8 + rng.random((H, 1), dtype=np.float32) * 0.35, 0, 1)[..., None]
    return img * (1 - a) + ruido * a


def quadro(img, q, t, corte, a, rng, estado):
    if "topo" not in _cache:
        _cache["topo"] = T.texto_rgba(TEXTO, 5, (0.95, 0.95, 0.92))
    out = estatica(lanterna(img, t, estado), a, rng)
    out = pos.vhs(out, q, intensidade=0.9, corte=corte)
    topo = _cache["topo"]
    T.cola(out, topo, (W - topo.shape[1]) // 2, 300, opacidade=0.9)
    return pos._com_marca(out)


def _trecho(t0, d, filtro):
    return subprocess.Popen(["ffmpeg", "-v", "error", "-ss", f"{t0:.3f}", "-i", GRAVACAO, "-t", f"{d:.3f}", "-vf", filtro,
                             "-f", "rawvideo", "-pix_fmt", "rgb24", "-"], stdout=subprocess.PIPE)


def fontes(nome):
    """Os quadros dos trechos, em sequência: (a imagem de 0 a 1, o trecho, o quadro dentro do trecho)."""
    tam = W * H * 3
    for k, (t0, d) in enumerate(CLIPES[nome]):
        p = _trecho(t0, d, f"{RECORTE},scale={W}:{H}:flags=lanczos,fps={FPS}")
        ultimo = None
        for i in range(int(round(d * FPS))):
            b = p.stdout.read(tam)
            if len(b) < tam:
                b = ultimo
            if b is None:
                break
            ultimo = b
            yield np.frombuffer(b, np.uint8).reshape(H, W, 3).astype(np.float32) / 255.0, k, i
        p.stdout.close()
        p.wait()


def trilha(nome, dur, cortes, caminho):
    """O ambiente: o vento, o grave que respira, o chiado da fita e a estática no começo, em cada corte e no fim."""
    rng = np.random.default_rng(20261019 + len(nome))
    n = int(round(dur * som.TAXA))
    t = np.arange(n) / som.TAXA
    vento = np.cumsum(rng.standard_normal(n))
    vento = som._banda(vento - vento.mean(), 60, 800, 2)
    vento *= (0.6 + 0.4 * np.sin(2 * np.pi * t / 5.3) * np.sin(2 * np.pi * t / 3.1)) / (np.abs(vento).max() + 1e-9)
    grave = som._banda(rng.standard_normal(n), 28, 85, 4)
    grave *= (0.7 + 0.3 * np.sin(2 * np.pi * t / 8.0)) / (np.abs(grave).max() + 1e-9)
    chiado = som._banda(rng.standard_normal((n, 2)), 3000, 12000, 2)
    mix = np.stack([vento * 0.16 + grave * 0.22, np.roll(vento, 700) * 0.16 + grave * 0.22], 1)
    mix += chiado / (np.abs(chiado).max() + 1e-9) * 0.03

    def rajada(i0, m, ganho, env):
        r = som._banda(rng.standard_normal((m, 2)), 400, 9000, 2)
        k = min(m, n - i0)
        if k > 0:
            mix[i0:i0 + k] += (r / (np.abs(r).max() + 1e-9) * env[:, None])[:k] * ganho

    m = int(0.5 * som.TAXA)
    rajada(0, m, 0.35, som._env(m, 0.004, 0.18))
    for c in cortes:
        m = int(0.12 * som.TAXA)
        rajada(int(c * som.TAXA), m, 0.22, som._env(m, 0.003, 0.04))
    m = int(1.0 * som.TAXA)
    rajada(n - m, m, 0.3, np.linspace(0, 1, m) ** 1.5)
    inicio = np.concatenate([[0], np.cumsum([d for _, d in CLIPES[nome]])])
    for k, dt, tipo in CRIATURA.get(nome, []):
        c = criatura(tipo, rng)
        i0 = int((inicio[k] + dt) * som.TAXA)
        m = min(len(c), n - i0)
        if m > 0:
            mix[i0:i0 + m] += c[:m] * (0.16 if tipo == "rosnado" else 0.09)
    mix *= np.clip(t / 0.25, 0, 1)[:, None] * np.clip((dur - t) / 0.2, 0, 1)[:, None]
    mix *= 10 ** (-1 / 20) / (np.abs(mix).max() + 1e-9)
    wavfile.write(caminho, som.TAXA, (mix * 32767).astype(np.int16))


def criatura(tipo, rng):
    """Um bicho que não existe, feito por código (nada copiado de filme): o rosnado rouco que cresce e some, ou o grito agudo e
    trêmulo, longe; os dois com o eco do túnel."""
    from scipy.signal import fftconvolve
    taxa = som.TAXA
    if tipo == "rosnado":
        n = int(1.8 * taxa)
        t = np.arange(n) / taxa
        f = 62 + 18 * np.sin(2 * np.pi * 0.7 * t) + np.cumsum(rng.standard_normal(n)) * 0.02
        onda = np.sign(np.sin(2 * np.pi * np.cumsum(f) / taxa)) * (0.5 + 0.5 * rng.random(n))
        voz = som._banda(onda, 250, 520, 2) + 0.7 * som._banda(onda, 750, 1100, 2) + 0.4 * som._banda(rng.standard_normal(n), 300, 2200, 2)
        env = np.sin(np.pi * np.clip(t / 1.8, 0, 1)) ** 1.5
    else:
        n = int(1.4 * taxa)
        t = np.arange(n) / taxa
        f = 1150 + 260 * np.sin(np.pi * t / 1.4) + 40 * np.sin(2 * np.pi * 9 * t)
        voz = som._banda(np.tanh(3 * np.sin(2 * np.pi * np.cumsum(f) / taxa)) + 0.3 * rng.standard_normal(n), 700, 3200, 2)
        env = np.clip(t / 0.25, 0, 1) * np.clip((1.4 - t) / 0.6, 0, 1)
    x = voz * env
    x /= np.abs(x).max() + 1e-9
    m = int(2.2 * taxa)
    ir = som._banda(rng.standard_normal(m) * np.exp(-np.arange(m) / (0.45 * taxa)), 150, 5000, 2)
    ir[0] += 6 * np.abs(ir).max()
    lados = np.stack([fftconvolve(x, ir), fftconvolve(x, np.roll(ir, 211))], 1)
    return lados / (np.abs(lados).max() + 1e-9)


def renderizar(nome):
    os.makedirs(PASTA, exist_ok=True)
    os.makedirs(DESTINO, exist_ok=True)
    quadros = [int(round(d * FPS)) for _, d in CLIPES[nome]]
    total = sum(quadros)
    cortes = list(np.cumsum(quadros)[:-1] / FPS)
    wav = os.path.join(PASTA, NOMES[nome] + ".wav")
    trilha(nome, total / FPS, cortes, wav)
    saida = os.path.join(DESTINO, NOMES[nome] + ".mp4")
    enc = subprocess.Popen(["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS),
                            "-i", "-", "-i", wav, "-c:v", "libx264", "-preset", "slow", "-crf", "21", "-maxrate", "16M",
                            "-bufsize", "32M", "-pix_fmt", "yuv420p", "-profile:v", "high", "-level", "4.2", "-c:a", "aac",
                            "-b:a", "192k", "-shortest", "-movflags", "+faststart", saida], stdin=subprocess.PIPE)
    rng = np.random.default_rng(7 + len(nome))
    q, estado = 0, {}
    for img, k, i in fontes(nome):
        if i == 0:
            estado.clear()
        corte, a = ((1.0, 0.5), (0.55, 0.25), (0.1, 0.08))[i] if (k > 0 and i < 3) else (0.0, 0.0)
        if q < 6:
            a = 1.0
        elif q < 15:
            a = max(a, 1 - (q - 6) / 9)
        fim = total - q
        if fim <= 30:
            a = max(a, min(1.0, (30 - fim) / 18))
        out = quadro(img, q, q / FPS, corte, a, rng, estado)
        if fim <= 6:
            out = out * (fim / 6)
        enc.stdin.write((np.clip(out, 0, 1) * 255 + 0.5).astype(np.uint8).tobytes())
        q += 1
        if q % 150 == 0:
            print(nome, q, "/", total, flush=True)
    enc.stdin.close()
    enc.wait()
    print(nome, "pronto:", saida, f"{total / FPS:.1f} s", flush=True)


def conferir():
    """A folha dos cortes: para cada vídeo, uma coluna por trecho com o começo, o meio e o fim, já no recorte vertical."""
    tw, th = 100, 178
    folhas = []
    for nome, clipes in CLIPES.items():
        f = Image.new("RGB", (len(clipes) * tw, 3 * th + 16), (0, 0, 0))
        d = ImageDraw.Draw(f)
        for k, (t0, dur) in enumerate(clipes):
            d.text((k * tw + 3, 2), f"{int(t0) // 60}:{int(t0) % 60:02d}", fill=(255, 255, 0))
            for j, tt in enumerate((t0 + 0.2, t0 + dur / 2, t0 + dur - 0.2)):
                p = _trecho(tt, 0.05, f"{RECORTE},scale={tw}:{th}")
                b = p.stdout.read(tw * th * 3)
                p.stdout.close()
                p.wait()
                if len(b) == tw * th * 3:
                    f.paste(Image.frombytes("RGB", (tw, th), b), (k * tw, 16 + j * th))
        folhas.append(f)
    larg = max(f.width for f in folhas)
    tudo = Image.new("RGB", (larg, sum(f.height + 6 for f in folhas)), (40, 40, 40))
    y = 0
    for f in folhas:
        tudo.paste(f, (0, y))
        y += f.height + 6
    os.makedirs(PASTA, exist_ok=True)
    tudo.save(os.path.join(PASTA, "conferir_cortes.png"))
    print("ok", os.path.join(PASTA, "conferir_cortes.png"))


def teste():
    """Um quadro do meio de cada vídeo com todos os efeitos, lado a lado (360 x 640 cada)."""
    rng = np.random.default_rng(1)
    partes = []
    for nome, clipes in CLIPES.items():
        t0, d = clipes[len(clipes) // 2]
        p = _trecho(t0 + d / 2, 0.05, f"{RECORTE},scale={W}:{H}:flags=lanczos")
        img = np.frombuffer(p.stdout.read(W * H * 3), np.uint8).reshape(H, W, 3).astype(np.float32) / 255.0
        p.stdout.close()
        p.wait()
        out = quadro(img, 100, 3.0, 0.0, 0.0, rng, {})
        partes.append(Image.fromarray((np.clip(out, 0, 1) * 255).astype(np.uint8)).resize((360, 640), Image.LANCZOS))
    folha = Image.new("RGB", (360 * len(partes), 640))
    for i, p in enumerate(partes):
        folha.paste(p, (360 * i, 0))
    folha.save(os.path.join(PASTA, "teste_efeitos.png"))
    print("ok", os.path.join(PASTA, "teste_efeitos.png"))


if __name__ == "__main__":
    args = sys.argv[1:]
    if args == ["conferir"]:
        conferir()
    elif args == ["teste"]:
        teste()
    elif args:
        for nome in (CLIPES if args == ["todos"] else args):
            renderizar(nome)
    else:
        print(__doc__)
