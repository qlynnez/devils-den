# -*- coding: utf-8 -*-
"""Os testes do vento que não se repete (a S2 da Alpha jogável, o pacote 1, 20/11/2026). Rodar da raiz do projeto, depois do
`python lab/gera_sons.py vento`:

    python -m pytest lab/vento -q -p no:cacheprovider

O que se confere (a docs/design/estudos/alpha-jogavel/lista-s2.md): o plano (as contagens, as durações primas e distintas, os
timbres, as forças, as sementes); os arquivos contra o manifesto (a taxa, os canais e as amostras lidos no cabeçalho do OGG; o
tamanho < 10 MB); o sounds.json (os eventos da S2, o prefixo `ambient.`, o stream, a distância das rajadas, os 3 de hoje
intocados); os 6 sons de hoje byte a byte; a loudness de cada família; as pontas suaves; a gêmea (abafada, as mesmas lufadas, a
onda diferente); o laço do assobio sem costura; e a prova dos 10 min (o controle enxerga a repetição, o vento novo não tem pico).
"""
import hashlib
import json
import os
import struct
import subprocess
import sys

import numpy as np
import pytest
from scipy import signal

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from vento import prova as P  # noqa: E402
from vento import ruina as R  # noqa: E402
from vento import sintese as S  # noqa: E402

SONS = P.PASTA_SONS
ASSETS = os.path.dirname(SONS)
RECURSOS = os.path.dirname(os.path.dirname(ASSETS))
TAG_VENTO = os.path.join(RECURSOS, "data", "devilsden_atmosfera", "tags", "worldgen", "biome", "vento.json")

# os 6 sons de hoje, como estão no Git (o gerador os refaz iguais: conferido em 20/11/2026)
HOJE_SHA1 = {
    "vento.ogg": "25789d0cb39fb30593ec6de6b91f9c5bc3806c7a",
    "rajada_1.ogg": "02c30753ff00a8ffa4f8dcef906ac5f2f85af727",
    "rajada_2.ogg": "b4285482a1e63294fb3c1c1f33b0b61e547a98e6",
    "rajada_3.ogg": "5e3c586c5e39a7d01d3dd0dbbf0fc114c581266c",
    "tremor_1.ogg": "48d2331027b8a74b869e0f73fcb0198bbd7bf4fc",
    "tremor_2.ogg": "8c7802dfdbc9891e7e3b5fb9d06aaba13a018a28",
}
HOJE_EVENTOS = {
    "ambiente.vento": {"sounds": [{"name": "devilsden_atmosfera:vento", "stream": True}]},
    "tempestade.rajada": {"subtitle": "subtitles.devilsden_atmosfera.rajada",
                          "sounds": ["devilsden_atmosfera:rajada_1", "devilsden_atmosfera:rajada_2", "devilsden_atmosfera:rajada_3"]},
    "terremoto.tremor": {"subtitle": "subtitles.devilsden_atmosfera.tremor",
                         "sounds": ["devilsden_atmosfera:tremor_1", "devilsden_atmosfera:tremor_2"]},
}
TOL_LU = S.TOLERANCIA_LU + 0.05     # a loudness do arquivo decodificado (o gerador a corrige pelo decodificado)


@pytest.fixture(scope="module")
def plano():
    return S.plano()


@pytest.fixture(scope="module")
def man():
    return P.ler_manifesto()


@pytest.fixture(scope="module")
def itens(man):
    return [(f, it) for f in ("cama", "dentro", "assobio", "rajada") for it in man[f]]


def caminho(it):
    return os.path.join(SONS, it["arquivo"] + ".ogg")


def cabecalho_ogg(arquivo):
    """Os canais e a taxa (o cabeçalho de identificação do Vorbis) e as amostras por canal (a posição do último pedaço)."""
    dados = open(arquivo, "rb").read()
    i = dados.index(b"\x01vorbis")
    canais, taxa = dados[i + 11], struct.unpack("<I", dados[i + 12:i + 16])[0]
    j = dados.rindex(b"OggS")
    amostras = struct.unpack("<q", dados[j + 6:j + 14])[0]
    return canais, taxa, amostras


def decodificar(arquivo, taxa=None):
    """O OGG em float, (n, canais), na taxa do arquivo (ou na pedida)."""
    canais = cabecalho_ogg(arquivo)[0]
    cmd = ["ffmpeg", "-v", "error", "-i", arquivo] + (["-ar", str(taxa)] if taxa else []) + ["-f", "f32le", "-"]
    x = np.frombuffer(subprocess.run(cmd, capture_output=True, check=True).stdout, np.float32).astype(np.float64)
    return x.reshape(-1, canais)


# ------------------------------------------------------------------------------------------------- o plano
def test_o_plano(plano):
    cama, dentro, assobio, rajada = plano["cama"], plano["dentro"], plano["assobio"], plano["rajada"]
    assert 16 <= len(cama) <= 24 and len(dentro) == len(cama)
    assert 24 <= len(rajada) <= 48
    tiques = [it["tiques"] for it in cama]
    assert len(set(tiques)) == len(tiques), "as durações da cama são todas diferentes"
    assert all(S.TIQUES_MIN <= t <= S.TIQUES_MAX and S._primo(t) for t in tiques), "20 a 40 s, um número primo de tiques"
    assert {t: sum(it["timbre"] == t for it in cama) for t in S.TIMBRES} == {t: len(cama) // 4 for t in S.TIMBRES}
    assert {f: sum(it["forca"] == f for it in cama) for f in S.FORCAS} == S.FORCAS
    assert {t: sum(it["tipo"] == t for it in rajada) for t in S.TIPOS_DE_RAJADA} == S.TIPOS_DE_RAJADA
    for c, d in zip(cama, dentro):
        assert (d["de"], c["gemea"]) == (c["id"], d["id"])
        assert (d["tiques"], d["timbre"], d["forca"], d["semente_da_lufada"]) == (c["tiques"], c["timbre"], c["forca"], c["semente"])
        assert 500 <= d["corte_hz"] <= 800
    periodos = [it["segundos"] for it in assobio]
    assert periodos == [31, 37, 43]
    assert all(np.gcd(a, b) == 1 for i, a in enumerate(periodos) for b in periodos[i + 1:]), "primos entre si"
    assert np.lcm.reduce(periodos) / 3600 > 13, "os três só voltam juntos ao mesmo ponto depois de 13 h"
    sementes = [it["semente"] for f in plano for it in plano[f]]
    assert len(set(sementes)) == len(sementes), "uma semente por arquivo"
    eventos = [it["evento"] for f in plano for it in plano[f]]
    assert len(set(eventos)) == len(eventos)


def test_as_pontas_somam_a_potencia_igual():
    g = S.pontas_suaves(10 * S.CRUZAMENTO)
    saida, entrada = g[-S.CRUZAMENTO:], g[:S.CRUZAMENTO]
    assert np.allclose(saida ** 2 + entrada ** 2, 1.0)
    assert entrada[0] < 0.01 and saida[-1] < 0.01


def test_a_loudness_bate_com_o_ffmpeg():
    """A nossa BS.1770 contra o ebur128 do ffmpeg no vento de hoje (-25,0) e nas rajadas de hoje (-18,7, -19,8, -17,6)."""
    for nome, esperado in (("vento", -25.0), ("rajada_1", -18.7), ("rajada_2", -19.8), ("rajada_3", -17.6)):
        x = decodificar(os.path.join(SONS, nome + ".ogg"))
        assert abs(S.loudness(x, 44100) - esperado) < 0.1, nome


def test_a_sintese_repete_igual(plano):
    for fam, i in (("rajada", 0), ("rajada", 9)):
        a, _ = S.GERADORES[fam](plano[fam][i])
        b, _ = S.GERADORES[fam](plano[fam][i])
        assert np.array_equal(a, b)


# ------------------------------------------------------------------------------------------------- os arquivos e o manifesto
def test_os_arquivos_contra_o_manifesto(man, itens):
    nomes = set()
    total = 0
    for fam, it in itens:
        canais, taxa, amostras = cabecalho_ogg(caminho(it))
        assert (canais, taxa, amostras) == (it["canais"], it["taxa"], it["amostras"]), it["id"]
        assert (taxa, canais) == S.ARQUIVO[fam][:2], it["id"]
        if fam == "assobio":
            assert amostras == it["segundos"] * taxa, "o laço do assobio tem os segundos exatos"
        else:
            assert abs(amostras / taxa - it["tiques"] / 20) <= 1.0 / taxa, it["id"]
        assert os.path.getsize(caminho(it)) == it["bytes"]
        total += it["bytes"]
        nomes.add(os.path.basename(caminho(it)))
    assert set(f for f in os.listdir(os.path.join(SONS, "vento")) if f.endswith(".ogg")) == nomes, "nenhum OGG fora do plano"
    assert total == man["bytes_total"]
    assert total < 10_000_000, f"o vento novo tem {total / 1e6:.2f} MB (o pedido: < 10 MB)"
    assert man["cruzamento"]["tiques"] == 80 and man["amostras_por_tique"] == 2205


def test_a_paleta_cobre_a_tag_vento(man):
    with open(TAG_VENTO, encoding="utf-8") as fh:
        biomas = {v["id"] for v in json.load(fh)["values"]}
    assert set(man["paleta"]) == biomas
    for pesos in man["paleta"].values():
        assert set(pesos) == set(S.TIMBRES) and min(pesos.values()) >= 1, "nenhum timbre fora (o sorteio não encolhe)"


def test_o_sounds_json(plano):
    with open(os.path.join(ASSETS, "sounds.json"), encoding="utf-8") as fh:
        sj = json.load(fh)
    # o humor das ruínas (o pacote 2, a parte 2) tem o teste dele (test_ruina.py)
    assert {k: v for k, v in sj.items() if not S.e_da_s2(k) and not R.e_da_ruina(k)} == HOJE_EVENTOS, "os 3 eventos de hoje ficam como estão"
    da_s2 = {k: v for k, v in sj.items() if S.e_da_s2(k)}
    assert da_s2 == S.eventos(plano)
    for k, v in da_s2.items():
        fundo = k.startswith("ambient.")
        assert fundo != k.startswith("vento.rajada"), "o fundo leva o ambient. (o Sound Physics pula); a rajada não"
        for s in v["sounds"]:
            assert os.path.exists(os.path.join(SONS, s["name"].split(":", 1)[1] + ".ogg")), s["name"]
            if ".cama." in k or ".dentro." in k:
                assert s.get("stream") is True
            else:
                assert "stream" not in s, "o assobio e as rajadas são estáticos"
            if not fundo:
                assert s["attenuation_distance"] == S.DISTANCIA_RAJADA
    for lingua in ("pt_br", "en_us"):
        with open(os.path.join(ASSETS, "lang", lingua + ".json"), encoding="utf-8") as fh:
            assert "subtitles.devilsden_atmosfera.rajada" in json.load(fh)


def test_os_sons_de_hoje_byte_a_byte():
    for nome, sha in HOJE_SHA1.items():
        with open(os.path.join(SONS, nome), "rb") as fh:
            assert hashlib.sha1(fh.read()).hexdigest() == sha, f"{nome} mudou: o clima de hoje não pode mudar"


# ------------------------------------------------------------------------------------------------- o som
def test_a_loudness_e_o_pico_de_cada_arquivo(itens):
    for fam, it in itens:
        x = decodificar(caminho(it))
        corpo = x
        if fam in ("cama", "dentro"):
            f = int(S.CRUZAMENTO_S * it["taxa"])
            corpo = x[f:len(x) - f]
        lufs = S.loudness(corpo, it["taxa"])
        assert abs(lufs - S.ALVO[fam]) <= TOL_LU, f"{it['id']}: {lufs:.2f} LUFS"
        assert abs(lufs - it["lufs"]) < 0.02, it["id"]
        pico = 20 * np.log10(np.max(np.abs(x)))
        assert pico <= S.PICO_DECODIFICADO_MAX_DB + 0.01, f"{it['id']}: o decodificado chega a {pico:.2f} dBFS (o jogo corta acima de 0)"
        assert abs(pico - it["pico_decodificado_dbfs"]) < 0.02, it["id"]


def test_as_pontas_comecam_e_acabam_no_silencio(man):
    for fam in ("cama", "dentro"):
        for it in man[fam]:
            x = decodificar(caminho(it))
            q = it["taxa"] // 20
            rms = lambda v: np.sqrt(np.mean(v * v)) + 1e-12  # noqa: E731
            meio = rms(x[len(x) // 3:2 * len(x) // 3])
            assert rms(x[:q]) < meio * 10 ** (-30 / 20) and rms(x[-q:]) < meio * 10 ** (-30 / 20), it["id"]


@pytest.mark.parametrize("k", [0, 8, 16, 23])
def test_a_gemea_de_dentro(man, k):
    c, d = man["cama"][k], man["dentro"][k]
    xc, xd = decodificar(caminho(c), 8000), decodificar(caminho(d))
    n = min(len(xc), len(xd))
    xc, xd = xc[:n], xd[:n]
    # abafada: quase nada acima de 1,5 kHz
    esp = np.abs(np.fft.rfft(xd.mean(axis=1))) ** 2
    f = np.fft.rfftfreq(n, 1 / 8000)
    assert esp[f > 1500].sum() / esp.sum() < 10 ** (-30 / 10), d["id"]
    # as mesmas lufadas: o envelope lento (em dB, quadros de 0,5 s) da cama e da gêmea andam juntos
    def lento(x):
        m = len(x) // 4000
        return 10 * np.log10(np.mean(x[:m * 4000].reshape(m, 4000, -1) ** 2, axis=(1, 2)) + 1e-12)
    corpo = slice(int(S.CRUZAMENTO_S * 2), -int(S.CRUZAMENTO_S * 2))
    assert np.corrcoef(lento(xc)[corpo], lento(xd)[corpo])[0, 1] >= 0.8, d["id"]
    # a onda diferente: a cama passada pelo mesmo passa-baixa não se parece com a gêmea (sem filtro de pente na porta)
    sos = signal.butter(4, d["corte_hz"], fs=8000, output="sos")
    for ch in range(2):
        r = np.corrcoef(signal.sosfiltfilt(sos, xc[:, ch]), xd[:, ch])[0, 1]
        assert abs(r) <= 0.2, f"{d['id']}: a onda da gêmea segue a da cama ({r:.2f})"


def test_o_laco_do_assobio_emenda(man):
    for it in man["assobio"]:
        x = decodificar(caminho(it))[:, 0]
        assert len(x) == it["segundos"] * it["taxa"]
        passo = np.abs(np.diff(x))
        emenda = abs(x[0] - x[-1])
        assert emenda <= np.percentile(passo, 99.9), f"{it['id']}: a emenda do laço é um degrau ({emenda:.4f})"
        # o nível de um tique antes contra o de um tique depois: na emenda, igual ao de um ponto qualquer do meio do laço
        q = it["taxa"] // 20

        def salto(i):
            a, b = np.take(x, range(i - q, i), mode="wrap"), np.take(x, range(i, i + q), mode="wrap")
            return abs(20 * np.log10((np.sqrt(np.mean(a * a)) + 1e-9) / (np.sqrt(np.mean(b * b)) + 1e-9)))

        meio = [salto(int(i)) for i in np.random.default_rng(1).integers(q, len(x) - q, 500)]
        assert salto(0) <= np.percentile(meio, 99), f"{it['id']}: o nível pula na emenda ({salto(0):.1f} dB)"


# ------------------------------------------------------------------------------------------------- a prova dos 10 min
def test_a_prova_dos_10_minutos():
    saida, _ = P.rodar(minutos=10, sementes=1, imprimir=False)
    c = saida["controle"]
    assert c["textura"]["nos_periodos"]["o vento de hoje"] >= P.CONTROLE_MIN, "o controle não enxerga o laço de 12 s"
    assert c["envelope"]["nos_periodos"]["o vento de hoje"] >= P.CONTROLE_MIN
    for nome, r in saida["casos"].items():
        if r["conta"]:
            tex = r["textura"]
            assert max(tex["nos_periodos"].values()) < P.LIMIAR, f"{nome}: pico nos períodos das camadas {tex['nos_periodos']}"
            if P.mistura_inteira(nome):
                assert tex["maior_pico"] < P.LIMIAR, f"{nome}: pico de {tex['maior_pico']} em {tex['no_atraso_s']} s"
    piores = [r for nome, r in saida["casos"].items() if nome.startswith("PIOR CASO: o assobio parado, sozinho")]
    assert piores and max(piores[0]["textura"]["nos_periodos"].values()) >= 0.2, "a medida enxerga o laço do assobio parado"
    assert saida["passa"]
