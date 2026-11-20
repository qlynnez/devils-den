# -*- coding: utf-8 -*-
"""Os testes do humor das ruínas (a S2 da Alpha jogável, o pacote 2, a parte 2 declarada, 20/11/2026). Rodar da raiz do projeto,
depois do `python lab/gera_sons.py ruina`:

    python -m pytest lab/vento -q -p no:cacheprovider

O que se confere: o plano (8 estalos, 8 entulhos, 8 frestas, as sementes únicas); os arquivos (mono, 22.050 Hz, só os do plano); a
loudness de cada tipo e o pico no OGG decodificado; a síntese repetindo igual; o evento ruina.humor no sounds.json (os 24 arquivos, o
peso pelo tipo, a legenda nas duas línguas, sem o prefixo ambient.: o Sound Physics dá o eco da sala); a tag dos 5 biomas.
"""
import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from vento import ruina as R  # noqa: E402
from vento import sintese as S  # noqa: E402
from vento import test_vento as TV  # noqa: E402

SONS = TV.SONS
ASSETS = TV.ASSETS
TAG = os.path.join(TV.RECURSOS, "data", "devilsden_atmosfera", "tags", "worldgen", "biome", "humor_das_ruinas.json")
TOL_LU = 0.2


def test_o_plano():
    p = R.plano()
    assert len(p) == 24
    assert {t: sum(1 for it in p if it["tipo"] == t) for t in R.TIPOS} == {"estalo": 8, "entulho": 8, "fresta": 8}
    sementes = [it["semente"] for it in p]
    assert len(set(sementes)) == 24 and min(sementes) == 9701 and max(sementes) == 9724


def test_os_arquivos():
    p = R.plano()
    nomes = set()
    for it in p:
        arquivo = os.path.join(SONS, it["arquivo"] + ".ogg")
        canais, taxa, amostras = TV.cabecalho_ogg(arquivo)
        assert (taxa, canais) == R.ARQUIVO[:2], it["id"]
        a, b = R.DURACAO[it["tipo"]]
        assert a - 0.01 <= amostras / taxa <= b + 0.01, f"{it['id']}: {amostras / taxa:.2f} s"
        nomes.add(os.path.basename(arquivo))
    assert set(f for f in os.listdir(os.path.join(SONS, "ruina")) if f.endswith(".ogg")) == nomes, "nenhum OGG fora do plano"
    total = sum(os.path.getsize(os.path.join(SONS, "ruina", n)) for n in nomes)
    assert total < 1_000_000, f"o humor tem {total / 1e6:.2f} MB"


def test_a_loudness_e_o_pico():
    for it in R.plano():
        x = TV.decodificar(os.path.join(SONS, it["arquivo"] + ".ogg"))
        lufs = S.loudness(x, R.ARQUIVO[0])
        assert abs(lufs - R.ALVO[it["tipo"]]) <= TOL_LU, f"{it['id']}: {lufs:.2f} LUFS"
        pico = 20 * np.log10(np.max(np.abs(x)))
        assert pico <= S.PICO_DECODIFICADO_MAX_DB + 0.01, f"{it['id']}: o decodificado chega a {pico:.2f} dBFS"


def test_a_sintese_repete_igual():
    for it in R.plano()[::5]:
        a = R.BRUTOS[it["tipo"]](it)
        b = R.BRUTOS[it["tipo"]](it)
        assert np.array_equal(a, b), it["id"]


def test_o_evento_no_sounds_json():
    with open(os.path.join(ASSETS, "sounds.json"), encoding="utf-8") as fh:
        sj = json.load(fh)
    assert sj[R.EVENTO] == R.eventos(R.plano())[R.EVENTO]
    assert not R.EVENTO.startswith("ambient."), "o humor tem posição: o Sound Physics dá o eco da sala"
    for s in sj[R.EVENTO]["sounds"]:
        assert os.path.exists(os.path.join(SONS, s["name"].split(":", 1)[1] + ".ogg")), s["name"]
        assert "stream" not in s
    for lingua in ("pt_br", "en_us"):
        with open(os.path.join(ASSETS, "lang", lingua + ".json"), encoding="utf-8") as fh:
            assert R.SUBTITULO in json.load(fh), lingua


def test_a_tag_dos_cinco_biomas():
    with open(TAG, encoding="utf-8") as fh:
        biomas = {v["id"] for v in json.load(fh)["values"]}
    with open(TV.TAG_VENTO, encoding="utf-8") as fh:
        vento = {v["id"] for v in json.load(fh)["values"]}
    assert vento < biomas and "devilsden_terra:terras_vulcanicas" in biomas and len(biomas) == 5
