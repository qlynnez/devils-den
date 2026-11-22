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
import io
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


# --- a P1 (22/11/2026): o zip do shader na trava do commit, os padrões do YOSBR no zip de teste e o confere-export ----------------------

def zip_do_shader_do_commit(mudar=None, tirar=None):
    """O zip do shader como o build o monta (o zipDoShader do mods/graficos/build.gradle): a pasta do commit, fora o que o Zip do
    Gradle deixa de fora; `mudar` acrescenta uma linha a um arquivo, `tirar` deixa um de fora."""
    pasta = mm.GERADOS_NO_BUILD["graficos"]["devilsden_graficos/DevilsDenShaders.zip"]
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w", zipfile.ZIP_DEFLATED) as z:
        for rel in mm.arquivos_do_commit(pasta):
            dentro = rel[len(pasta) + 1:]
            if Path(dentro).name in mm.FORA_DO_ZIP_DO_GRADLE or dentro == tirar:
                continue
            dados = (mm.RAIZ / rel).read_bytes()
            z.writestr(dentro, dados + b"\n// mudado" if dentro == mudar else dados)
    return buf.getvalue(), pasta


def test_a_trava_aceita_o_zip_do_shader_do_commit():
    dados, pasta = zip_do_shader_do_commit()
    assert mm.confere_zip_do_shader(dados, pasta) == []


def test_a_trava_recusa_o_zip_do_shader_mudado_ou_sem_a_licenca():
    dados, pasta = zip_do_shader_do_commit(mudar="shaders/shaders.properties")
    assert mm.confere_zip_do_shader(dados, pasta) == ["diferente do commit no zip do shader: shaders/shaders.properties"]
    dados, pasta = zip_do_shader_do_commit(tirar="LICENSE")
    problemas = mm.confere_zip_do_shader(dados, pasta)
    assert "falta no zip do shader: LICENSE" in problemas
    assert "o zip do shader não traz o LICENSE MIT do Photon (sixthsurge)" in problemas


def test_o_zip_de_teste_leva_o_config_yosbr_inteiro_do_commit(commit, tmp_path):
    jar = tmp_path / "devilsden-teste.jar"
    jar.write_bytes(b"o jar de mentira")
    zipado = mm.monta_zip_de_teste(jar, commit, tmp_path / "teste.zip", completo=True)
    with zipfile.ZipFile(zipado) as z:
        dentro = {n[len("overrides/config/yosbr/"):]: z.read(n) for n in z.namelist() if n.startswith("overrides/config/yosbr/")}
    assert dentro == dict(mm.padroes_do_yosbr())
    assert {"options.txt", "config/iris.properties", "config/sound_physics_remastered/soundphysics.properties"} <= set(dentro)
    assert b"version:3465\n" in dentro["options.txt"] and b"directionalAudio:true\n" in dentro["options.txt"]
    assert b"\r\n" not in b"".join(dentro.values())


def export_falso(tmp_path, mexe=None, mais=(), yosbr=None):
    """Um zip como o do Export do app: o manifest com os 5 de fora e o nosso projeto de mod (um ID de mentira), e o config/yosbr do
    commit nos overrides. `mexe` muda o manifest; `mais` acrescenta (nome, bytes); `yosbr` muda o dicionário do config/yosbr."""
    manifest = {"minecraft": {"version": "1.20.1", "modLoaders": [{"id": "fabric-0.19.5", "primary": True}]},
                "manifestType": "minecraftModpack", "manifestVersion": 1, "name": "Devils Den", "version": mm.PACK_VERSAO,
                "author": "o dono", "overrides": "overrides",
                "files": [{"projectID": a["projectID"], "fileID": a["fileID"], "required": True} for a in [mm.FABRIC_API] + mm.DE_FORA]
                + [{"projectID": 999999, "fileID": 1234567, "required": True}]}
    if mexe:
        mexe(manifest)
    tmp_path.mkdir(parents=True, exist_ok=True)
    destino = tmp_path / "exportado.zip"
    with zipfile.ZipFile(destino, "w") as z:
        z.writestr("manifest.json", json.dumps(manifest))
        z.writestr("modlist.html", "<ul></ul>")
        padroes = dict(mm.padroes_do_yosbr())
        if yosbr:
            yosbr(padroes)
        for nome, dados in sorted(padroes.items()):
            z.writestr(f"overrides/config/yosbr/{nome}", dados)
        for nome, dados in mais:
            z.writestr(nome, dados)
    return destino


def test_o_export_certo_confere(tmp_path):
    linhas = mm.confere_export(export_falso(tmp_path), projeto_do_mod=999999)
    assert any(x.startswith("os overrides: só o config/yosbr") for x in linhas)
    assert any("o projeto 999999" in x for x in linhas)


def test_o_export_com_desvio_e_recusado(tmp_path):
    def sound_physics_beta(man):
        for f in man["files"]:
            if f["projectID"] == 535489:
                f["fileID"] = 6352921
    casos = [export_falso(tmp_path / "a", mais=[("overrides/mods/devilsden-0.2.0+1.20.1.jar", b"jar")]),
             export_falso(tmp_path / "b", mais=[("overrides/options.txt", b"renderDistance:32\n")]),
             export_falso(tmp_path / "c", mexe=sound_physics_beta),
             export_falso(tmp_path / "d", mexe=lambda man: man["files"].pop())]
    for caso in casos:
        with pytest.raises(mm.Recusa):
            mm.confere_export(caso, projeto_do_mod=999999)
    with pytest.raises(mm.Recusa):
        mm.confere_export(export_falso(tmp_path / "e"), projeto_do_mod=111111)


# --- a 7ª onda (a revisão independente, 22/11/2026): a trava 4, o zip gerado na trava 2 e o config/yosbr no confere-export ------------

def test_a_trava_4_recusa_o_som_sem_a_linha_de_credito(tmp_path):
    def jar(nome, arquivos):
        p = tmp_path / nome
        with zipfile.ZipFile(p, "w") as z:
            for n, d in arquivos.items():
                z.writestr(n, d)
        return p
    pasta = "assets/devilsden_criaturas/sounds/"
    graficos = jar("graficos.jar", {"fabric.mod.json": "{}"})
    certo = jar("certo.jar", {pasta + "criatura/a01.ogg": b"ogg",
                              pasta + "creditos.txt": "# o cabeçalho\ncriatura/a01.ogg | crédito: elevenlabs.io\n"})
    assert "cobre os 1 .ogg (1 do ElevenLabs" in mm.confere_creditos({"criaturas": certo, "graficos": graficos})[0]
    sem_linha = jar("sem-linha.jar", {pasta + "criatura/a01.ogg": b"ogg", pasta + "criatura/b01.ogg": b"ogg",
                                      pasta + "creditos.txt": "criatura/a01.ogg | crédito: elevenlabs.io\n"})
    with pytest.raises(mm.Recusa):
        mm.confere_creditos({"criaturas": sem_linha, "graficos": graficos})


def jar_do_graficos_do_commit(pasta, com_o_zip=True):
    """O jar do gráficos como o build o monta, só do commit: os recursos (o ${version} expandido), um .class vazio por .java e, se
    pedido, o zip do shader do commit onde o build o põe."""
    pasta.mkdir(parents=True, exist_ok=True)
    versao = mm.mod_version()
    p = pasta / f"devilsden-graficos-{versao}.jar"
    with zipfile.ZipFile(p, "w") as z:
        for raiz in ("mods/graficos/src/main/resources", "mods/graficos/src/client/resources"):
            for rel in mm.arquivos_do_commit(raiz):
                dados = (mm.RAIZ / rel).read_bytes()
                if rel.endswith("fabric.mod.json"):
                    dados = dados.replace(b"${version}", versao.encode("utf-8"))
                z.writestr(rel[len(raiz) + 1:], dados)
        for raiz in ("mods/graficos/src/main/java", "mods/graficos/src/client/java"):
            for rel in mm.arquivos_do_commit(raiz):
                if rel.endswith(".java"):
                    z.writestr(rel[len(raiz) + 1:-len(".java")] + ".class", b"")
        if com_o_zip:
            z.writestr("devilsden_graficos/DevilsDenShaders.zip", zip_do_shader_do_commit()[0])
    return p, versao


def test_a_trava_2_aceita_o_graficos_com_o_zip_gerado_e_recusa_sem_ele(tmp_path):
    jar, versao = jar_do_graficos_do_commit(tmp_path / "com")
    assert mm.confere_jar("graficos", jar, versao) == []
    jar, versao = jar_do_graficos_do_commit(tmp_path / "sem", com_o_zip=False)
    assert mm.confere_jar("graficos", jar, versao) == [
        "falta no jar: devilsden_graficos/DevilsDenShaders.zip (o build o gera de pack/shaderpacks/DevilsDenShaders)"]


def test_o_export_com_o_config_yosbr_mudado_ou_faltando_e_recusado(tmp_path):
    def options_a_mais(d):
        d["options.txt"] = d["options.txt"] + b"fov:1.0\n"

    def sem_o_sound_physics(d):
        del d["config/sound_physics_remastered/soundphysics.properties"]

    for i, mexe in enumerate((options_a_mais, sem_o_sound_physics)):
        with pytest.raises(mm.Recusa):
            mm.confere_export(export_falso(tmp_path / str(i), yosbr=mexe), projeto_do_mod=999999)
