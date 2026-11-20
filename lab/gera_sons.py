# -*- coding: utf-8 -*-
"""GERA os sons do Devils Den por codigo (ruido filtrado), como as texturas: nada copiado da Mojang.

*** REGRAS (as mesmas das texturas, memoria arte-texturas-e-modelos) ***

- Som NOSSO, do zero: ruido sintetizado e filtrado, nenhum trecho de audio de terceiros.
- O codigo serve ao RUIDO (o vento, a rajada, o estalo): o som com voz (o rangido, a criatura, a respiracao) nao sai daqui
  (a licao o-som-organico-nao-sai-do-codigo). Nenhuma agua.
- Semente fixa: rodar de novo da' o mesmo som (o Git so' muda quando o som muda). Os 6 de hoje saem iguais byte a byte.
- O jogo pede OGG Vorbis; o que tem posicao e' MONO. O numpy e o scipy fazem o WAV; o ffmpeg (ja' instalado na maquina, pelo
  winget) converte.
- O dono aprova ouvindo DENTRO do jogo.

    python lab/gera_sons.py            todos: os 6 de hoje, o vento novo e o humor das ruinas
    python lab/gera_sons.py hoje       so' os 6 de hoje
    python lab/gera_sons.py vento      so' o vento novo (os OGG, o manifesto e as linhas dele no sounds.json)
    python lab/gera_sons.py ruina      so' o humor das ruinas (os OGG de sounds/ruina/ e o evento ruina.humor no sounds.json)
    python lab/gera_sons.py prova      a prova dos 10 min (a autocorrelacao), sobre os OGG gerados (lab/vento/prova.py)
    python -m pytest lab/vento -q -p no:cacheprovider      os testes

Os sons de hoje (mod devilsden_atmosfera, assets/devilsden_atmosfera/sounds/):
  vento.ogg        12 s, o fundo dos biomas; emenda sem pulo (o jogo repete sem parar)
  rajada_1..3.ogg  ~3 s, as rajadas das tempestades de areia e de poeira
  tremor_1..2.ogg  ~3 s, o ronco do terremoto e da grande erupcao

O vento que nao se repete (a S2 da Alpha jogavel, o pacote 1, 20/11/2026; a sintese em lab/vento/sintese.py), em sounds/vento/:
  cama_01..24      a cama, estereo, 20 a 40 s (primos em tiques), as pontas suaves de 4 s     ambient.vento.cama.NN
  dentro_01..24    a gemea de dentro de cada segmento (o passa-baixa, as mesmas lufadas)       ambient.vento.dentro.NN
  assobio_31/37/43 os lacos do assobio, mono, circulares                                      ambient.vento.assobio.P
  rajada_01..36    as rajadas, mono, para tocar com posicao                                    vento.rajada.NN e vento.rajada
  manifesto.json   a costura com o motor do cliente (o pacote 2): as duracoes, os alvos, as regras

O humor das ruinas (a S2, o pacote 2, a parte 2; 20/11/2026; a sintese em lab/vento/ruina.py), em sounds/ruina/, no lugar do
ambient.cave dos 5 biomas (o mood_sound, pela BiomasAtmosfera):
  estalo_01..08    a estrutura que cede (o transiente, o baque, o toque curto, o eco da sala)      ruina.humor
  entulho_01..08   o entulho caindo longe (os impactos abafados, o cascalho, a sala)               ruina.humor
  fresta_01..08    o vento pela fresta (a faixa estreita de ruido que incha e some)                ruina.humor
"""
import json
import os
import shutil
import subprocess
import sys
import tempfile

import numpy as np
from scipy import signal
from scipy.io import wavfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SAIDA = os.path.join(RAIZ, "mods", "atmosfera", "src", "main", "resources", "assets", "devilsden_atmosfera", "sounds")
TAXA = 44100


def banda(x, baixo, alto, ordem=4):
    """Filtro passa-faixa (ou passa-baixa, se baixo for None)."""
    if baixo is None:
        sos = signal.butter(ordem, alto, btype="lowpass", fs=TAXA, output="sos")
    else:
        sos = signal.butter(ordem, [baixo, alto], btype="bandpass", fs=TAXA, output="sos")
    return signal.sosfiltfilt(sos, x)


def ruido_marrom(rng, n):
    """Ruido 'marrom' (grave, como vento ao longe): soma do ruido branco, sem a deriva."""
    x = np.cumsum(rng.standard_normal(n))
    return banda(x - np.mean(x), 20, 8000, ordem=2)


def curva_lenta(rng, n, periodos, minimo=0.0, maximo=1.0):
    """Uma curva suave (soma de senos lentos de fase sorteada), de 'minimo' a 'maximo'."""
    t = np.arange(n) / TAXA
    c = sum(np.sin(2 * np.pi * t / p + rng.uniform(0, 2 * np.pi)) for p in periodos)
    c = (c - c.min()) / (c.max() - c.min() + 1e-9)
    return minimo + (maximo - minimo) * c


def normalizar(x, pico_db=-3.0):
    return x / (np.max(np.abs(x)) + 1e-9) * 10 ** (pico_db / 20)


def vento():
    """O vento de fundo: grave e constante, com lufadas lentas e um assobio fraco. Gera 14 s e
    funde os 2 s do fim com os do começo: o laço de 12 s emenda sem pulo."""
    rng = np.random.default_rng(9001)
    n, f = 14 * TAXA, 2 * TAXA
    base = banda(ruido_marrom(rng, n), 50, 650) * curva_lenta(rng, n, (3.1, 5.3, 8.7), 0.45, 1.0)
    assobio = banda(rng.standard_normal(n), 500, 900) * curva_lenta(rng, n, (2.3, 4.1), 0.0, 1.0) ** 2
    x = normalizar(base) + 0.12 * normalizar(assobio)
    fusao = np.linspace(0, 1, f)
    laco = x[:12 * TAXA].copy()
    laco[:f] = x[12 * TAXA:] * (1 - fusao) + x[:f] * fusao
    return normalizar(laco, -9.0)


def rajada(semente, centro):
    """Uma rajada: um sopro forte que sobe em meio segundo e some em um segundo e meio."""
    rng = np.random.default_rng(semente)
    n = int(3.2 * TAXA)
    t = np.arange(n) / TAXA
    envelope = np.clip(t / 0.5, 0, 1) * np.clip((3.2 - t) / 1.6, 0, 1)
    chiado = banda(rng.standard_normal(n), centro * 0.4, centro * 2.2) * curva_lenta(rng, n, (0.7, 1.3), 0.5, 1.0)
    grave = banda(ruido_marrom(rng, n), 60, 500)
    return normalizar((normalizar(chiado) + 0.6 * normalizar(grave)) * envelope, -3.0)


def tremor(semente):
    """O ronco do chão: grave fundo, pulsando, com estalos de pedra no meio."""
    rng = np.random.default_rng(semente)
    n = int(3.0 * TAXA)
    t = np.arange(n) / TAXA
    envelope = np.clip(t / 0.3, 0, 1) * np.clip((3.0 - t) / 1.2, 0, 1)
    # ⛑ 03/10/2026 — so' abaixo de 90 Hz, o ronco some em caixa de som de notebook: um corpo de 90 a
    # 260 Hz junto faz o tremor ser ouvido em qualquer lugar.
    grave = banda(rng.standard_normal(n), None, 140, ordem=6) + 0.5 * banda(rng.standard_normal(n), 90, 260)
    ronco = grave * (0.7 + 0.3 * np.sin(2 * np.pi * 7 * t))
    estalos = np.zeros(n)
    for _ in range(9):
        inicio = rng.integers(0, n - TAXA // 4)
        duracao = int(rng.uniform(0.03, 0.12) * TAXA)
        trecho = rng.standard_normal(duracao) * np.exp(-np.linspace(0, 6, duracao))
        estalos[inicio:inicio + duracao] += trecho * rng.uniform(0.3, 1.0)
    estalos = banda(estalos, 120, 900)
    return normalizar((normalizar(ronco) + 0.2 * normalizar(estalos)) * envelope, -2.0)


SONS = [
    ("vento", vento),
    ("rajada_1", lambda: rajada(9101, 700)),
    ("rajada_2", lambda: rajada(9102, 900)),
    ("rajada_3", lambda: rajada(9103, 550)),
    ("tremor_1", lambda: tremor(9201)),
    ("tremor_2", lambda: tremor(9202)),
]


def ffmpeg():
    caminho = shutil.which("ffmpeg")
    if caminho is None:
        print("  *** ffmpeg nao encontrado no PATH (o winget instala: Gyan.FFmpeg)")
        sys.exit(1)
    return caminho


def gera_hoje(exe):
    """Os 6 sons de hoje (iguais byte a byte ao que esta' no Git: conferido em 20/11/2026)."""
    os.makedirs(SAIDA, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        for nome, gerar in SONS:
            onda = os.path.join(tmp, nome + ".wav")
            wavfile.write(onda, TAXA, (gerar() * 32767).astype(np.int16))
            destino = os.path.join(SAIDA, nome + ".ogg")
            subprocess.run([exe, "-y", "-loglevel", "error", "-i", onda, "-ac", "1", "-c:a", "libvorbis", "-q:a", "4",
                            "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", destino], check=True)
            print(f"  {destino} ({os.path.getsize(destino) // 1024} KB)")


# ------------------------------------------------------------------------------------- o vento que nao se repete (a S2)
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vento import sintese as VS  # noqa: E402

PASTA_VENTO = os.path.join(SAIDA, "vento")
MANIFESTO = os.path.join(PASTA_VENTO, "manifesto.json")
SOUNDS_JSON = os.path.join(os.path.dirname(SAIDA), "sounds.json")


def json_por_linha(m):
    """O JSON com as listas de objetos um por linha (o manifesto fica legivel e o diff mostra so' o arquivo que mudou)."""
    linhas, chaves = ["{"], list(m)
    for i, k in enumerate(chaves):
        fim = "," if i < len(chaves) - 1 else ""
        v = m[k]
        if isinstance(v, list) and v and isinstance(v[0], dict):
            linhas.append(f'  "{k}": [')
            linhas += ["    " + json.dumps(it, ensure_ascii=False) + ("," if j < len(v) - 1 else "") for j, it in enumerate(v)]
            linhas.append("  ]" + fim)
        else:
            linhas.append(f'  "{k}": ' + json.dumps(v, ensure_ascii=False) + fim)
    return "\n".join(linhas + ["}"]) + "\n"


def escrever_se_mudou(caminho, texto):
    antes = open(caminho, encoding="utf-8").read() if os.path.exists(caminho) else None
    if antes != texto:
        with open(caminho, "w", encoding="utf-8") as fh:
            fh.write(texto)
    return antes != texto


def atualiza_sounds_json(p):
    """Reescreve no sounds.json so' os eventos da S2 (os de hoje ficam como estao, na mesma ordem e no mesmo formato)."""
    with open(SOUNDS_JSON, encoding="utf-8") as fh:
        atual = json.load(fh)
    novo = {k: v for k, v in atual.items() if not VS.e_da_s2(k)}
    novo.update(VS.eventos(p))
    return escrever_se_mudou(SOUNDS_JSON, json.dumps(novo, indent=2, ensure_ascii=False) + "\n")


def decodificado(exe, ogg, canais, taxa, com_pontas):
    """O pico (dBFS) e a loudness (LUFS, no corpo, sem as pontas) do OGG decodificado: o que o jogo vai ler (acima de 0, ele corta)."""
    bruto = subprocess.run([exe, "-v", "error", "-i", ogg, "-f", "f32le", "-"], capture_output=True, check=True).stdout
    x = np.frombuffer(bruto, np.float32).astype(np.float64).reshape(-1, canais)
    corpo = x[int(VS.CRUZAMENTO_S * taxa):len(x) - int(VS.CRUZAMENTO_S * taxa)] if com_pontas else x
    return float(20 * np.log10(np.max(np.abs(x)) + 1e-12)), VS.loudness(corpo, taxa)


def gera_vento(exe):
    """As 4 camadas do vento novo: sintetiza (44,1 kHz), mede, reamostra para a taxa do arquivo, codifica; depois o manifesto e
    as linhas do sounds.json. Apaga o OGG da pasta vento/ que saiu do plano."""
    p = VS.plano()
    os.makedirs(PASTA_VENTO, exist_ok=True)
    medidas, feitos = {}, set()
    with tempfile.TemporaryDirectory() as tmp:
        for fam in ("cama", "dentro", "assobio", "rajada"):
            taxa, canais, q = VS.ARQUIVO[fam]
            for item in p[fam]:
                destino = os.path.join(PASTA_VENTO, item["id"] + ".ogg")
                teto, ajuste, bruto = VS.PICO_MAX_DB, 0.0, VS.BRUTOS[fam](item)
                for _ in range(8):      # o Vorbis sobe o pico e a loudness do ruido: confere o decodificado e corrige este arquivo
                    x, corpo = VS.gerar(fam, item, teto, ajuste, bruto)
                    y = VS.reamostrar(x, taxa)
                    onda = os.path.join(tmp, item["id"] + ".wav")
                    wavfile.write(onda, taxa, (np.clip(y, -1.0, 1.0) * 32767).astype(np.int16))
                    subprocess.run([exe, "-y", "-loglevel", "error", "-i", onda, "-ac", str(canais), "-c:a", "libvorbis",
                                    "-q:a", str(q), "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact",
                                    destino], check=True)
                    pico, lufs = decodificado(exe, destino, canais, taxa, VS.COM_PONTAS[fam])
                    erro = lufs - VS.ALVO[fam]
                    if pico <= VS.PICO_DECODIFICADO_MAX_DB and abs(erro) <= VS.TOLERANCIA_LU:
                        break
                    if pico > VS.PICO_DECODIFICADO_MAX_DB:
                        teto -= pico - VS.PICO_DECODIFICADO_MAX_DB + 0.3
                    if abs(erro) > VS.TOLERANCIA_LU:
                        ajuste -= erro
                else:
                    raise SystemExit(f"  *** {item['id']}: o decodificado segue fora (pico {pico:.2f} dBFS, {lufs:.2f} LUFS)")
                feitos.add(item["id"] + ".ogg")
                medidas[item["id"]] = {"tiques": len(x) // VS.TIQUE, "segundos": round(len(x) / VS.TAXA, 4),
                                       "amostras": len(y), "taxa": taxa, "canais": canais,
                                       "lufs": round(lufs, 2), "pico_dbfs": round(VS.pico_db(x), 2),
                                       "teto_dbfs": round(teto, 2), "ajuste_db": round(ajuste, 2),
                                       "pico_decodificado_dbfs": round(pico, 2),
                                       "bytes": os.path.getsize(destino)}
                m = medidas[item["id"]]
                print(f"  vento/{item['id']}.ogg  {m['segundos']:6.2f} s  {m['lufs']:6.2f} LUFS  pico {m['pico_decodificado_dbfs']:6.2f}"
                      f"  (o teto {m['teto_dbfs']:5.2f}, o ajuste {m['ajuste_db']:+.2f})  {m['bytes'] // 1024} KB")
    for velho in sorted(set(f for f in os.listdir(PASTA_VENTO) if f.endswith(".ogg")) - feitos):
        os.remove(os.path.join(PASTA_VENTO, velho))
        print(f"  apagado (saiu do plano): vento/{velho}")
    man = VS.manifesto(p, medidas)
    escrever_se_mudou(MANIFESTO, json_por_linha(man))
    mudou = atualiza_sounds_json(p)
    print(f"  {MANIFESTO}")
    print(f"  {SOUNDS_JSON} ({'mudou' if mudou else 'igual'}; {len(VS.eventos(p))} eventos da S2)")
    print(f"  o vento novo: {len(medidas)} arquivos, {man['bytes_total'] / 1e6:.2f} MB")


# ------------------------------------------------------------------------------------- o humor das ruinas (a S2, o pacote 2, a parte 2)
from vento import ruina as VR  # noqa: E402

PASTA_RUINA = os.path.join(SAIDA, "ruina")


def gera_ruina(exe):
    """O humor das ruinas: os 24 OGG de sounds/ruina/ (o estalo, o entulho, a fresta), cada um conferido decodificado (a loudness do
    tipo e o pico), e o evento ruina.humor no sounds.json (os outros eventos ficam como estao). Apaga o OGG que saiu do plano."""
    p = VR.plano()
    taxa, canais, q = VR.ARQUIVO
    os.makedirs(PASTA_RUINA, exist_ok=True)
    feitos, total = set(), 0
    with tempfile.TemporaryDirectory() as tmp:
        for item in p:
            destino = os.path.join(PASTA_RUINA, item["id"] + ".ogg")
            teto, ajuste, bruto = VS.PICO_MAX_DB, 0.0, VR.BRUTOS[item["tipo"]](item)
            for _ in range(8):
                x, _corpo = VR.gerar(item, teto, ajuste, bruto)
                y = VS.reamostrar(x, taxa)
                onda = os.path.join(tmp, item["id"] + ".wav")
                wavfile.write(onda, taxa, (np.clip(y, -1.0, 1.0) * 32767).astype(np.int16))
                subprocess.run([exe, "-y", "-loglevel", "error", "-i", onda, "-ac", str(canais), "-c:a", "libvorbis",
                                "-q:a", str(q), "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact",
                                destino], check=True)
                pico, lufs = decodificado(exe, destino, canais, taxa, False)
                erro = lufs - VR.ALVO[item["tipo"]]
                if pico <= VS.PICO_DECODIFICADO_MAX_DB and abs(erro) <= VS.TOLERANCIA_LU:
                    break
                if pico > VS.PICO_DECODIFICADO_MAX_DB:
                    teto -= pico - VS.PICO_DECODIFICADO_MAX_DB + 0.3
                if abs(erro) > VS.TOLERANCIA_LU:
                    ajuste -= erro
            else:
                raise SystemExit(f"  *** {item['id']}: o decodificado segue fora (pico {pico:.2f} dBFS, {lufs:.2f} LUFS)")
            feitos.add(item["id"] + ".ogg")
            total += os.path.getsize(destino)
            print(f"  ruina/{item['id']}.ogg  {len(x) / VS.TAXA:5.2f} s  {lufs:6.2f} LUFS  pico {pico:6.2f}  (o teto {teto:5.2f}, "
                  f"o ajuste {ajuste:+.2f})  {os.path.getsize(destino) // 1024} KB")
    for velho in sorted(set(f for f in os.listdir(PASTA_RUINA) if f.endswith(".ogg")) - feitos):
        os.remove(os.path.join(PASTA_RUINA, velho))
        print(f"  apagado (saiu do plano): ruina/{velho}")
    with open(SOUNDS_JSON, encoding="utf-8") as fh:
        atual = json.load(fh)
    novo = {k: v for k, v in atual.items() if not VR.e_da_ruina(k)}
    novo.update(VR.eventos(p))
    mudou = escrever_se_mudou(SOUNDS_JSON, json.dumps(novo, indent=2, ensure_ascii=False) + "\n")
    print(f"  {SOUNDS_JSON} ({'mudou' if mudou else 'igual'}; o evento {VR.EVENTO})")
    print(f"  o humor das ruinas: {len(feitos)} arquivos, {total / 1e6:.2f} MB")


if __name__ == "__main__":
    pedido = sys.argv[1] if len(sys.argv) > 1 else "todos"
    if pedido not in ("todos", "hoje", "vento", "ruina", "prova"):
        print(__doc__)
        sys.exit(2)
    if pedido == "prova":
        from vento import prova
        sys.exit(prova.main(sys.argv[2:]))
    exe = ffmpeg()
    if pedido in ("todos", "hoje"):
        gera_hoje(exe)
    if pedido in ("todos", "vento"):
        gera_vento(exe)
    if pedido in ("todos", "ruina"):
        gera_ruina(exe)
