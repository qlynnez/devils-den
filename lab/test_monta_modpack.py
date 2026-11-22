# -*- coding: utf-8 -*-
"""Os testes do modo servidor do lab/monta_modpack.py (a P0 da Alpha; o conserto da revisão independente, 21/11/2026). Rodar da raiz
do projeto:

    python -m pytest lab/test_monta_modpack.py -q -p no:cacheprovider

O achado (a revisão `wf_26b31566-1ea`, confirmado pelo cético): o modo servidor provava o teste/devilsden-<versão>+1.20.1.jar sempre
que ele já existia, mesmo sendo de um commit velho (o nome não leva o commit, e o mod_version fica igual entre os trens), e
imprimia as travas do commit novo junto do PASSOU. Aqui a fumaça roda com o servidor de mentira (o roda_servidor só anota o jar que
recebeu) e se confere que o jar provado é o montado dos jars do commit validado, e que ele bate com o de envio, ou a fumaça recusa.
"""
import argparse
import hashlib
import json
import os
import sys
import zipfile
from pathlib import Path

import pytest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import monta_modpack as mm  # noqa: E402

VERSAO = "0.1.0"


def jars_falsos(pasta, marca):
    """Os 8 jars de módulo mínimos (o fabric.mod.json com a marca de qual build eles vêm), no lugar dos copiados do commit."""
    pasta.mkdir(parents=True, exist_ok=True)
    feitos = {}
    for m in mm.MODS:
        p = pasta / f"devilsden-{m}-{VERSAO}.jar"
        with zipfile.ZipFile(p, "w") as z:
            z.writestr("fabric.mod.json", json.dumps({"id": f"devilsden_{m}", "version": VERSAO, "build": marca}))
            if m == "criaturas":
                z.writestr("assets/devilsden_criaturas/sounds/creditos.txt", "criatura/a01.ogg | crédito: elevenlabs.io\n")
        feitos[m] = p
    return feitos


def aninhados(jar):
    """Os jars de dentro do jar único, pelo sha256 de cada um: o que diz de qual build ele foi montado."""
    with zipfile.ZipFile(jar) as z:
        return {n: hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n.startswith("META-INF/jars/")}


@pytest.fixture
def commit():
    return mm.git("rev-parse", "--short=8", "HEAD").strip()


@pytest.fixture
def provados(monkeypatch, tmp_path):
    """A fumaça sem o servidor de verdade: nenhuma vaga, nenhum java; o roda_servidor guarda o sha256 do jar único que recebeu."""
    lista = []
    fapi = tmp_path / "fabric-api.jar"
    fapi.write_bytes(b"o Fabric API de mentira")
    monkeypatch.setattr(mm, "toma_vaga_leve", lambda gb, espera: None)
    monkeypatch.setattr(mm, "prepara_servidor", lambda base: ([], tmp_path / "jogo.jar", fapi))

    def roda(base, rotulo, mods, classpath, jogo, xmx, gametest, limite_s):
        lista.append(aninhados(mods[0]))
        return {"rotulo": rotulo, "codigo": 0, "segundos": 1, "carregados": [f"devilsden {VERSAO}+{mm.MINECRAFT}"], "erros": [],
                "modulos": {m for m in mm.MODS if m not in mm.SO_NO_CLIENTE}, "eula": True, "log": tmp_path / "latest.log",
                "junit": tmp_path / "junit.xml"}

    monkeypatch.setattr(mm, "roda_servidor", roda)
    return lista


def argumentos(tmp_path):
    return argparse.Namespace(saida=tmp_path / "saida", build=tmp_path / "build", gametest=False, espera=False)


def test_a_fumaca_prova_o_jar_do_commit_validado_mesmo_com_um_jar_de_teste_velho(provados, commit, tmp_path):
    a = argumentos(tmp_path)
    velhos = jars_falsos(tmp_path / "build-velho", "velho")
    novos = jars_falsos(tmp_path / "build-novo", "novo")
    mm.monta_jar(velhos, VERSAO, commit, a.saida / "teste" / f"devilsden-{VERSAO}+{mm.MINECRAFT}.jar")   # o de uma montagem de antes
    esperado = aninhados(mm.monta_jar(novos, VERSAO, commit, tmp_path / "referencia.jar"))
    mm.servidor_de_fumaca(a, commit, VERSAO, novos)
    assert provados, "a rodada A não rodou"
    assert provados[0] == esperado, "a fumaça provou o jar de teste velho, não o montado dos jars do commit validado"


def test_a_fumaca_recusa_quando_o_jar_de_envio_e_de_outro_build(provados, commit, tmp_path):
    a = argumentos(tmp_path)
    velhos = jars_falsos(tmp_path / "build-velho", "velho")
    novos = jars_falsos(tmp_path / "build-novo", "novo")
    mm.monta_jar(velhos, VERSAO, commit, a.saida / "envio" / f"devilsden-{VERSAO}+{mm.MINECRAFT}.jar")   # o envio ficou para trás
    with pytest.raises(mm.Recusa):
        mm.servidor_de_fumaca(a, commit, VERSAO, novos)
    assert not provados, "a fumaça rodou com o jar de envio de outro build"


def test_a_fumaca_diz_o_commit_e_o_md5_do_jar_provado_igual_ao_de_envio(provados, commit, tmp_path, capsys):
    a = argumentos(tmp_path)
    novos = jars_falsos(tmp_path / "build-novo", "novo")
    envio = mm.monta_jar(novos, VERSAO, commit, a.saida / "envio" / f"devilsden-{VERSAO}+{mm.MINECRAFT}.jar")
    md5 = hashlib.md5(envio.read_bytes()).hexdigest()
    assert mm.servidor_de_fumaca(a, commit, VERSAO, novos) == 0
    saida = capsys.readouterr().out
    assert md5 in saida and commit in saida, "a saída não diz o MD5 e o commit do jar provado"
    assert "o mesmo arquivo do de envio" in saida
