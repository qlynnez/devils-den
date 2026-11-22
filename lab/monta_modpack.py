# -*- coding: utf-8 -*-
"""O PACOTE DO DEVILS DEN PARA A CURSEFORGE: o jar único do projeto de mod e o zip de teste do modpack (a P0 da Alpha, 20/11/2026).

*** O QUE MONTA ***

  o jar único   devilsden-<mod_version>+1.20.1.jar: os 8 módulos do pack (MODS) dentro de um jar só, no formato jar-in-jar do Fabric
                Loader (os jars em META-INF/jars/ e a lista "jars" do fabric.mod.json: o mesmo que o `include` do Loom gera), sem mudar
                o build. É o arquivo do projeto de mod na CurseForge (um projeto só: a Q3 do dono). O `dev` nunca entra.
  o zip de teste (a fumaça)  o manifest.json com o Fabric API e os mods de fora pelo projectID e o fileID (nada deles é redistribuído) e
                o jar único em overrides/mods. SÓ PARA O TESTE LOCAL: a CurseForge recusa mod de fora dela em overrides/mods no pack
                publicado; o zip que sobe sai do export do app da CurseForge (Share Profile, Export), depois de o mod ser aprovado (a P1).

*** AS TRAVAS (o script para em cada uma) ***

  1. O Fabric API é o 8784061 (0.92.12+1.20.1). O 9295874 que os zips de 30/10 a 05/11 levavam é o da 26.3.
  2. A trava do commit: os jars saem do build verde do trem (o relatório mais novo da pasta do build: o build e o GameTest verdes), do
     commit cujo `mods/` E `pack/` são iguais aos do HEAD (o `pack/shaderpacks/` entra no jar dos gráficos); em cada jar, o id e a
     versão, cada recurso do commit idêntico byte a byte (o fabric.mod.json com a versão expandida), cada .java com o .class, nenhum
     .class de topo sem o .java, nenhum recurso fora do commit, nenhum jar mudado depois do relatório. O único recurso que o build gera
     é o zip do shader do gráficos (`devilsden_graficos/DevilsDenShaders.zip`, a G3): ele se confere arquivo a arquivo contra a pasta
     `pack/shaderpacks/DevilsDenShaders/` do commit (a P1, 22/11/2026: antes, a trava o recusava como "recurso fora do commit"). Não
     monta durante o build inteiro (a vaga1).
  3. O portão dos sons (a Q15, o contrato com a V6): o jar de ENVIO só sai com `python lab/sons_da_criatura.py --portao` aberto; o de
     teste sai com o aviso.
  4. Os créditos dentro do jar (a P1): o `LICENSE` MIT do Photon (sixthsurge) e o `CREDITOS.txt` no zip do shader do gráficos; o
     `creditos.txt` das criaturas com uma linha por `.ogg` da pasta dos sons.

*** OS PADRÕES DO YOSBR (a G3 e a S1) ***

  Os zips de teste levam a pasta `pack/config/yosbr/` do commit inteira em `overrides/config/yosbr/` (o options.txt, o iris.properties e
  o preset do Sound Physics), o fim de linha em LF; o options.txt tem de ter o `version:3465` e o `directionalAudio:true`, e o
  iris.properties o `shaderPack=DevilsDenShaders.zip` com o `enableShaders=false`. É o mesmo `config/yosbr` que o pack publicado leva
  pelo export do app (a P1); antes, o zip de teste levava só um options.txt de 2 linhas.

*** COMO RODAR ***

    python lab/monta_modpack.py teste      o jar único e os 2 zips de teste (o completo e o mínimo) em <saída>/teste/
    python lab/monta_modpack.py envio      o jar único para a CurseForge em <saída>/envio/ (só com o portão dos sons aberto)
    python lab/monta_modpack.py confere    só as travas, sem montar nada
    python lab/monta_modpack.py servidor [--gametest] [--espera]
                                           a prova FORA do dev: o jar de teste num servidor dedicado de produção (o Fabric Loader
                                           0.19.5 e as bibliotecas do app da CurseForge, o Java 17 do app, o servidor 1.20.1 do cache
                                           do Loom, o Fabric API 0.92.12 do cache do Gradle). A rodada A (só o pacote) carrega os mods
                                           e para no aviso do EULA (nada se aceita); a B (--gametest: o pacote e o jar do dev) roda os
                                           GameTests do dev no modo de teste do Fabric, o mesmo do trem. O jar provado é SEMPRE o
                                           montado dos jars do commit que a trava validou (em <saída>/servidor/, com o commit no nome;
                                           nunca o teste/ de antes), e tem de ser o mesmo arquivo do envio/, se ele existir (senão
                                           recusa: monte o envio de novo); a saída diz o commit, o sha256 e o MD5 dele junto do
                                           PASSOU. O jeito certo é pela fila, por dentro da trava: bash <integrador>/maquina_sozinha.sh
                                           P0 python lab/monta_modpack.py servidor --gametest (com DD_SENHA_DESDE para guardar a
                                           hora). Sozinho, toma uma vaga leve e recusa (ou espera, com --espera) durante o build
                                           inteiro e a medida da máquina sozinha.
    python lab/monta_modpack.py confere-export ZIP [--projeto-do-mod ID]
                                           o zip que o app exportou (Share Profile, Export) contra a lista da 2.5 do plano, sem
                                           build nem trava: o 1.20.1 e o Loader 0.19.5; os 5 de fora com os arquivos certos (o
                                           Sound Physics é o 7032237, um Alpha: o app pode oferecer outro) e o nosso projeto de mod;
                                           nenhum jar no zip; os overrides só com o config/yosbr, igual ao pack/config/yosbr do commit
  opções: --build PASTA (padrão: a pasta do build do trem), --saida PASTA (padrão: C:\\Users\\pedro\\.devilsden-build\\curseforge),
          --commit-do-build HASH (quando a pasta do build não tem o relatório do trem)

Saída fora do OneDrive, como tudo o que é gerado. A montagem é reprodutível: as datas de dentro são a do commit, e o mesmo commit dá o
mesmo hash. A porta: docs/curseforge/00-curseforge.md; o pacote: docs/curseforge/01-o-pacote.md.
"""
import argparse
import hashlib
import io
import json
import re
import shutil
import subprocess
import sys
import zipfile
from datetime import datetime
from pathlib import Path

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass

RAIZ = Path(__file__).resolve().parent.parent
BUILD_DO_TREM = Path(r"C:\Users\pedro\.devilsden-build\wt-alpha-trem-build")
SAIDA_PADRAO = Path(r"C:\Users\pedro\.devilsden-build\curseforge")
VAGA_DO_BUILD = Path(r"C:\Users\pedro\.devilsden-build\vagas\vaga1")
LOGO = SAIDA_PADRAO / "logo-400.png"   # o avatar da página (400 x 400, da sessão "Conteúdo e Divulgação", 30/10/2026)

MODS = ["nucleo", "terra", "atmosfera", "ruinas", "carros", "decoracao", "criaturas", "graficos"]
NUNCA_NO_PACK = {"dev"}
MINECRAFT = "1.20.1"
LOADER = "0.19.5"
DATA_VERSION = 3465   # SharedConstants da 1.20.1: o "version:" do options.txt padrão (o YOSBR passa pelo conversor se faltar)

# Os arquivos da CurseForge, conferidos em 20/11/2026 na própria CurseForge (www.curseforge.com/api/v1/mods/<projeto>/files/<arquivo>):
# o nome e o tamanho de cada um; os tamanhos batem com os jars do cache dos mods baixados com o sim do dono (a Q1, 20/11/2026).
FABRIC_API = {"nome": "Fabric API", "projectID": 306612, "fileID": 8784061,
              "arquivo": "fabric-api-0.92.12+1.20.1.jar", "bytes": 2137232, "tipo": "Release"}
DE_FORA = [
    {"nome": "Sodium", "projectID": 394468, "fileID": 6260639,
     "arquivo": "sodium-fabric-0.5.13+mc1.20.1.jar", "bytes": 971552, "tipo": "Release"},
    {"nome": "Iris Shaders", "projectID": 455508, "fileID": 6258195,
     "arquivo": "iris-1.7.6+mc1.20.1.jar", "bytes": 2726899, "tipo": "Release"},
    {"nome": "Sound Physics Remastered", "projectID": 535489, "fileID": 7032237,
     "arquivo": "sound-physics-remastered-fabric-1.20.1-1.5.1.jar", "bytes": 205569, "tipo": "Alpha"},
    {"nome": "YOSBR", "projectID": 374274, "fileID": 4581910,
     "arquivo": "yosbr-0.1.2.jar", "bytes": 17373, "tipo": "Release"},
]
O_FABRIC_API_ERRADO = 9295874   # o 0.165.0+26.3: o que os zips de 30/10 a 05/11 levavam
PACK_VERSAO = "1.1.0-alpha"     # a versão do pack da Alpha jogável ("Devils Den Alpha 1.1", Release): a do export no app (a P1)

# O que o build GERA dentro de um jar (não é arquivo rastreado em mods/<m>/src): o zip do shader do gráficos, que o
# mods/graficos/build.gradle (o zipDoShader) monta da pasta do pack. A trava o confere contra a pasta do commit, arquivo a arquivo.
GERADOS_NO_BUILD = {"graficos": {"devilsden_graficos/DevilsDenShaders.zip": "pack/shaderpacks/DevilsDenShaders"}}
# Os nomes que o Zip do Gradle deixa de fora por padrão (os "default excludes"): o .gitattributes da pasta do shader não entra no zip.
FORA_DO_ZIP_DO_GRADLE = {".gitattributes", ".gitignore", ".gitmodules", ".DS_Store", ".cvsignore", ".hgignore", ".bzrignore"}
YOSBR_DO_PACK = "pack/config/yosbr"   # os padrões que o YOSBR copia na 1ª abertura (a G3 e a S1): o único override do pack


class Recusa(Exception):
    """Uma trava fechou: o script para e diz por quê."""


def git(*args):
    r = subprocess.run(["git", "-C", str(RAIZ), *args], capture_output=True, text=True, encoding="utf-8")
    if r.returncode != 0:
        raise Recusa(f"git {' '.join(args)}: {r.stderr.strip()}")
    return r.stdout


def mod_version():
    m = re.search(r"^mod_version=(\S+)", (RAIZ / "mods" / "gradle.properties").read_text(encoding="utf-8"), re.M)
    if not m:
        raise Recusa("o mods/gradle.properties não tem o mod_version")
    return m.group(1)


def pid_vivo(pid):
    r = subprocess.run(["tasklist", "/FI", f"PID eq {pid}", "/NH"], capture_output=True, text=True)
    return f" {pid} " in r.stdout


def build_rodando():
    quem = VAGA_DO_BUILD / "quem"
    if not quem.exists():
        return None
    texto = quem.read_text(encoding="utf-8", errors="replace")
    m = re.search(r"^pid=(\d+)", texto, re.M)
    if m and not pid_vivo(m.group(1)):
        return None
    return texto.splitlines()[0] if texto else "?"


def relatorio_do_trem(build):
    """O relatório mais novo da pasta do build: o commit, o build verde e o GameTest verde."""
    rels = sorted(build.glob("relatorio-*.md"), key=lambda p: p.stat().st_mtime)
    if not rels:
        return None
    rel = rels[-1]
    texto = rel.read_text(encoding="utf-8", errors="replace")
    m = re.search(r"o ramo do trem: `([0-9a-f]{7,40})", texto)
    build_ok = re.search(r"build, o fim [^\n]*exit=0", texto) is not None
    gametest_ok = re.search(r"junit\.xml[^\n]*VERDE", texto) is not None
    return {"arquivo": rel, "commit": m.group(1) if m else None, "build_ok": build_ok, "gametest_ok": gametest_ok,
            "quando": rel.stat().st_mtime}


def arquivos_do_commit(pasta_rel):
    """Os arquivos rastreados de uma pasta do repositório (o caminho relativo à raiz)."""
    saida = git("ls-files", "-z", "--", pasta_rel)
    return [p for p in saida.split("\0") if p]


def iguais(a, b):
    """Byte a byte; o texto (sem byte nulo) também com o fim de linha igualado: o checkout no Windows tem CRLF (core.autocrlf) e o
    `expand` do Gradle reescreve o fabric.mod.json com LF."""
    if a == b:
        return True
    if b"\0" in a or b"\0" in b:
        return False
    return a.replace(b"\r\n", b"\n") == b.replace(b"\r\n", b"\n")


def confere_zip_do_shader(dados, pasta_rel):
    """O zip do shader que o build pôs no jar dos gráficos contra a pasta do commit: os mesmos arquivos (fora os que o Zip do Gradle
    deixa de fora), cada um idêntico (o fim de linha igualado), e os créditos: o LICENSE MIT do Photon e o CREDITOS.txt (a P1)."""
    problemas = []
    esperados = {}
    for rel in arquivos_do_commit(pasta_rel):
        dentro = rel[len(pasta_rel) + 1:]
        if Path(dentro).name not in FORA_DO_ZIP_DO_GRADLE and not dentro.endswith("~"):
            esperados[dentro] = rel
    if not esperados:
        return [f"a pasta {pasta_rel} não está no commit"]
    try:
        z = zipfile.ZipFile(io.BytesIO(dados))
    except zipfile.BadZipFile:
        return ["o zip do shader não abre"]
    with z:
        nomes = {n for n in z.namelist() if not n.endswith("/")}
        for dentro in sorted(set(esperados) - nomes):
            problemas.append(f"falta no zip do shader: {dentro}")
        for dentro in sorted(nomes - set(esperados)):
            problemas.append(f"no zip do shader e fora do commit: {dentro}")
        for dentro in sorted(nomes & set(esperados)):
            if not iguais(z.read(dentro), (RAIZ / esperados[dentro]).read_bytes()):
                problemas.append(f"diferente do commit no zip do shader: {dentro}")
        licenca = z.read("LICENSE").decode("utf-8", "replace") if "LICENSE" in nomes else ""
        if "MIT License" not in licenca or "sixthsurge" not in licenca:
            problemas.append("o zip do shader não traz o LICENSE MIT do Photon (sixthsurge)")
        if "CREDITOS.txt" not in nomes:
            problemas.append("o zip do shader não traz o CREDITOS.txt")
    return problemas


def confere_jar(m, jar, versao):
    """A trava do commit para um módulo: devolve a lista dos problemas (vazia = o jar é do commit)."""
    problemas = []
    base = f"mods/{m}/src"
    gerados = GERADOS_NO_BUILD.get(m, {})
    with zipfile.ZipFile(jar) as z:
        nomes = {n for n in z.namelist() if not n.endswith("/")}
        fmj = json.loads(z.read("fabric.mod.json").decode("utf-8"))
        if fmj.get("id") != f"devilsden_{m}":
            problemas.append(f"o id é {fmj.get('id')}, não devilsden_{m}")
        if fmj.get("version") != versao:
            problemas.append(f"a versão é {fmj.get('version')}, não a {versao} do mods/gradle.properties")
        esperados = set()
        for raiz_rec in (f"{base}/main/resources", f"{base}/client/resources"):
            for rel in arquivos_do_commit(raiz_rec):
                dentro = rel[len(raiz_rec) + 1:]
                esperados.add(dentro)
                local = (RAIZ / rel).read_bytes()
                if dentro == "fabric.mod.json":
                    local = local.replace(b"${version}", versao.encode("utf-8"))
                if dentro not in nomes:
                    problemas.append(f"falta no jar: {dentro}")
                elif not iguais(z.read(dentro), local):
                    problemas.append(f"diferente do commit: {dentro}")
        fontes = set()
        for raiz_java in (f"{base}/main/java", f"{base}/client/java"):
            for rel in arquivos_do_commit(raiz_java):
                if rel.endswith(".java"):
                    fontes.add(rel[len(raiz_java) + 1:-len(".java")])
        for f in sorted(fontes):
            if f.endswith("package-info"):
                continue
            if f + ".class" not in nomes:
                problemas.append(f"falta o .class de {f}.java")
        for n, pasta in gerados.items():
            if n not in nomes and arquivos_do_commit(pasta):
                problemas.append(f"falta no jar: {n} (o build o gera de {pasta})")
        for n in sorted(nomes):
            if n.startswith("META-INF/"):
                continue
            if n in gerados:
                problemas += confere_zip_do_shader(z.read(n), gerados[n])
                continue
            if n.endswith(".class"):
                topo = n[:-len(".class")].split("$")[0]
                if topo not in fontes:
                    problemas.append(f".class sem o .java no commit: {n}")
            elif n not in esperados:
                problemas.append(f"recurso fora do commit: {n}")
    return problemas


def jars_do_commit(build, commit_dado, saida):
    """As travas 2 e a cópia dos jars para uma pasta própria. Devolve (o commit, a versão, {módulo: jar copiado}, as linhas da prova)."""
    prova = []
    for m in MODS:
        if m in NUNCA_NO_PACK:
            raise Recusa(f"o {m} nunca entra no pacote")
    quem = build_rodando()
    if quem:
        raise Recusa(f"o build inteiro está rodando (a vaga1: {quem}); monte depois do fim dele")
    versao = mod_version()
    rel = relatorio_do_trem(build)
    commit = commit_dado or (rel and rel["commit"])
    if not commit:
        raise Recusa(f"sem o relatório do trem em {build}: diga o commit do build com --commit-do-build")
    if rel and not commit_dado:
        if not (rel["build_ok"] and rel["gametest_ok"]):
            raise Recusa(f"o relatório {rel['arquivo'].name} não diz o build E o GameTest verdes")
        prova.append(f"o relatório do trem: {rel['arquivo'].name} (o commit {commit}; o build exit=0; o GameTest VERDE)")
    commit = git("rev-parse", "--short=8", commit).strip()
    head = git("rev-parse", "--short=8", "HEAD").strip()
    # o pack/ também entra no build: o pack/shaderpacks/ vira o zip do shader dentro do jar dos gráficos (a G3)
    diff = subprocess.run(["git", "-C", str(RAIZ), "diff", "--quiet", commit, "HEAD", "--", "mods/", "pack/"])
    if diff.returncode != 0:
        raise Recusa(f"o mods/ ou o pack/ do HEAD {head} difere do commit do build {commit}: os jars são velhos; peça um build novo "
                     "(o trem)")
    sujo = git("status", "--porcelain", "--", "mods/", "pack/").strip()
    if sujo:
        raise Recusa("o mods/ ou o pack/ deste checkout tem mudança fora do commit: a trava confere contra o commit, não contra o "
                     "rascunho")
    prova.append(f"o mods/ e o pack/ do HEAD {head} são iguais aos do commit do build {commit}; o mod_version {versao}")
    copia = saida / f"jars-{commit}"
    copia.mkdir(parents=True, exist_ok=True)
    copiados = {}
    for m in MODS:
        jar = build / "mods" / m / "libs" / f"devilsden-{m}-{versao}.jar"
        if not jar.exists():
            raise Recusa(f"falta o jar do {m}: {jar}")
        if rel and not commit_dado and jar.stat().st_mtime > rel["quando"]:
            raise Recusa(f"o jar do {m} mudou depois do relatório do trem ({jar}): outro build mexeu; monte de novo depois do trem")
        destino = copia / jar.name
        shutil.copy2(jar, destino)
        problemas = confere_jar(m, destino, versao)
        if problemas:
            raise Recusa(f"o jar do {m} não é do commit {commit}: " + "; ".join(problemas[:6])
                         + (f" (e mais {len(problemas) - 6})" if len(problemas) > 6 else ""))
        copiados[m] = destino
        prova.append(f"{m}: {destino.name} ({destino.stat().st_size:,} bytes) é do commit".replace(",", "."))
    prova += confere_creditos(copiados)
    return commit, versao, copiados, prova


def confere_creditos(copiados):
    """A trava 4 (a P1): os créditos que viajam dentro do jar. O creditos.txt das criaturas tem a linha de cada .ogg da pasta dos sons;
    o LICENSE do Photon e o CREDITOS.txt do shader a trava 2 já conferiu no zip do gráficos. Devolve a linha da prova."""
    pasta = "assets/devilsden_criaturas/sounds/"
    with zipfile.ZipFile(copiados["criaturas"]) as z:
        nomes = z.namelist()
        oggs = {n[len(pasta):] for n in nomes if n.startswith(pasta) and n.endswith(".ogg")}
        texto = z.read(pasta + "creditos.txt").decode("utf-8", "replace") if pasta + "creditos.txt" in nomes else ""
    linhas = [x for x in texto.splitlines() if x.strip() and not x.startswith("#")]
    sem = sorted(oggs - {x.split("|")[0].strip() for x in linhas})
    if sem:
        raise Recusa(f"o creditos.txt das criaturas não tem a linha de {len(sem)} sons (ex.: {', '.join(sem[:3])})")
    eleven = sum(1 for x in linhas if "elevenlabs.io" in x)
    with zipfile.ZipFile(copiados["graficos"]) as z:
        shader = any(n in z.namelist() for n in GERADOS_NO_BUILD["graficos"])
    return [f"os créditos: o creditos.txt das criaturas cobre os {len(oggs)} .ogg ({eleven} do ElevenLabs, com o elevenlabs.io); "
            + ("o LICENSE MIT do Photon e o CREDITOS.txt no zip do shader do gráficos" if shader else "o gráficos SEM o zip do shader")]


def padroes_do_yosbr():
    """Os padrões do YOSBR do commit: a pasta pack/config/yosbr inteira (a G3 e a S1), o fim de linha em LF. Devolve
    [(o caminho dentro de config/yosbr, os bytes)]; recusa sem as garantias do options.txt, do iris.properties e do Sound Physics."""
    if git("status", "--porcelain", "--", YOSBR_DO_PACK).strip():
        raise Recusa(f"o {YOSBR_DO_PACK} deste checkout tem mudança fora do commit")
    arquivos = []
    for rel in arquivos_do_commit(YOSBR_DO_PACK):
        dados = (RAIZ / rel).read_bytes()
        if b"\0" not in dados:
            dados = dados.replace(b"\r\n", b"\n")
        arquivos.append((rel[len(YOSBR_DO_PACK) + 1:], dados))
    texto = {nome: d.decode("utf-8", "replace") for nome, d in arquivos}
    opcoes = texto.get("options.txt", "").splitlines()
    iris = texto.get("config/iris.properties", "").splitlines()
    faltas = [g for g, ok in (
        (f"o options.txt com o version:{DATA_VERSION}", f"version:{DATA_VERSION}" in opcoes),
        ("o options.txt com o directionalAudio:true", "directionalAudio:true" in opcoes),
        ("o iris.properties com o shaderPack=DevilsDenShaders.zip", "shaderPack=DevilsDenShaders.zip" in iris),
        ("o iris.properties com o enableShaders=false", "enableShaders=false" in iris),
        ("o preset do Sound Physics", "config/sound_physics_remastered/soundphysics.properties" in texto)) if not ok]
    if faltas:
        raise Recusa(f"os padrões do YOSBR ({YOSBR_DO_PACK}) sem: " + "; ".join(faltas))
    return sorted(arquivos)


def portao_dos_sons():
    r = subprocess.run([sys.executable, str(RAIZ / "lab" / "sons_da_criatura.py"), "--portao"], cwd=RAIZ,
                       capture_output=True, text=True, encoding="utf-8", errors="replace")
    return r.returncode == 0, (r.stdout + r.stderr).strip()


def data_do_commit(commit):
    iso = git("show", "-s", "--format=%cI", commit).strip()
    d = datetime.fromisoformat(iso)
    return (d.year, d.month, d.day, d.hour, d.minute, d.second - d.second % 2)


def entra(z, nome, dados, quando, comprime=True):
    info = zipfile.ZipInfo(nome, date_time=quando)
    info.compress_type = zipfile.ZIP_DEFLATED if comprime else zipfile.ZIP_STORED
    info.external_attr = 0o644 << 16
    z.writestr(info, dados)


def icone():
    if not LOGO.exists():
        return None
    try:
        from PIL import Image
    except ImportError:
        return None
    img = Image.open(LOGO).convert("RGBA").resize((128, 128), Image.LANCZOS)
    buf = io.BytesIO()
    img.save(buf, format="PNG", optimize=False)
    return buf.getvalue()


def credito_dos_sons(copiados):
    """O crédito que os sons de dentro pedem (o creditos.txt do módulo das criaturas): o ElevenLabs pede "elevenlabs.io" (a Q15)."""
    with zipfile.ZipFile(copiados["criaturas"]) as z:
        nome = "assets/devilsden_criaturas/sounds/creditos.txt"
        texto = z.read(nome).decode("utf-8", "replace") if nome in z.namelist() else ""
    return " Creature sounds made with ElevenLabs (elevenlabs.io)." if "elevenlabs.io" in texto else ""


def monta_jar(copiados, versao, commit, destino):
    quando = data_do_commit(commit)
    v = f"{versao}+{MINECRAFT}"
    png = icone()
    fmj = {
        "schemaVersion": 1,
        "id": "devilsden",
        "version": v,
        "name": "Devils Den",
        "description": "The core of the Devils Den modpack in one jar: the wasteland terrain, the atmosphere, the ruined cities, the "
                       "abandoned vehicles, the furniture with the loot inside, and the night creatures."
                       + credito_dos_sons(copiados) + " / O núcleo do modpack Devils Den num jar só.",
        "authors": ["Devils Den"],
        "license": "All-Rights-Reserved",
        "environment": "*",
        "depends": {"fabricloader": f">={LOADER}", "minecraft": f"~{MINECRAFT}", "java": ">=17", "fabric-api": "*"},
        "jars": [{"file": f"META-INF/jars/{copiados[m].name}"} for m in MODS],
    }
    if png:
        fmj["icon"] = "assets/devilsden/icon.png"
    manifesto = (f"Manifest-Version: 1.0\r\nImplementation-Title: Devils Den\r\nImplementation-Version: {v}\r\n"
                 f"Fabric-Minecraft-Version: {MINECRAFT}\r\nFabric-Loader-Version: {LOADER}\r\n\r\n")
    destino.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(destino, "w") as z:
        entra(z, "META-INF/MANIFEST.MF", manifesto.encode("utf-8"), quando)
        entra(z, "fabric.mod.json", (json.dumps(fmj, indent=2, ensure_ascii=False) + "\n").encode("utf-8"), quando)
        if png:
            entra(z, "assets/devilsden/icon.png", png, quando, comprime=False)
        for m in MODS:
            entra(z, f"META-INF/jars/{copiados[m].name}", copiados[m].read_bytes(), quando, comprime=False)
    with zipfile.ZipFile(destino) as z:
        if z.testzip() is not None:
            raise Recusa(f"o jar montado não abre: {destino}")
    return destino


def monta_zip_de_teste(jar, commit, destino, completo):
    quando = data_do_commit(commit)
    arquivos = [FABRIC_API] + [d for d in DE_FORA if completo or d["nome"] == "YOSBR"]
    if FABRIC_API["fileID"] == O_FABRIC_API_ERRADO:
        raise Recusa("o Fabric API do manifest é o da 26.3")
    dia = datetime.now().strftime("%Y%m%d")
    manifest = {
        "minecraft": {"version": MINECRAFT, "modLoaders": [{"id": f"fabric-{LOADER}", "primary": True}]},
        "manifestType": "minecraftModpack",
        "manifestVersion": 1,
        "name": f"Devils Den teste {dia}" + ("" if completo else " minimo"),
        "version": f"teste-{dia}",
        "author": "qlynnez",
        "files": [{"projectID": a["projectID"], "fileID": a["fileID"], "required": True} for a in arquivos],
        "overrides": "overrides",
    }
    lista = "".join(f'<li><a href="https://www.curseforge.com/projects/{a["projectID"]}">{a["nome"]}</a> ({a["arquivo"]})</li>\n'
                    for a in arquivos)
    lista += f"<li>Devils Den ({jar.name}, o jar único com os módulos: {', '.join(MODS)})</li>\n"
    padroes = padroes_do_yosbr()   # o mesmo config/yosbr que o pack publicado leva pelo export do app
    destino.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(destino, "w") as z:
        entra(z, "manifest.json", (json.dumps(manifest, indent=2, ensure_ascii=False) + "\n").encode("utf-8"), quando)
        entra(z, "modlist.html", f"<ul>\n{lista}</ul>\n".encode("utf-8"), quando)
        for nome, dados in padroes:
            entra(z, f"overrides/config/yosbr/{nome}", dados, quando)
        entra(z, f"overrides/mods/{jar.name}", jar.read_bytes(), quando, comprime=False)
    with zipfile.ZipFile(destino) as z:
        if z.testzip() is not None:
            raise Recusa(f"o zip montado não abre: {destino}")
        lido = json.loads(z.read("manifest.json"))
        for campo in ("minecraft", "manifestType", "manifestVersion", "name", "version", "author", "files", "overrides"):
            if campo not in lido:
                raise Recusa(f"o manifest do zip não tem o campo {campo}")
    return destino


def confere_export(caminho, projeto_do_mod=None):
    """O zip que o app exportou (Share Profile, Export) contra a lista da 2.5 do plano (a P1): o manifest nunca se escreve à mão, mas se
    confere. Devolve as linhas da conferência; recusa no primeiro desvio. Não precisa do build: nada de jar se lê."""
    if not caminho.exists():
        raise Recusa(f"não achei o zip: {caminho}")
    linhas = []
    with zipfile.ZipFile(caminho) as z:
        if z.testzip() is not None:
            raise Recusa("o zip exportado não abre")
        nomes = [n for n in z.namelist() if not n.endswith("/")]
        if "manifest.json" not in nomes:
            raise Recusa("o zip não tem o manifest.json na raiz")
        man = json.loads(z.read("manifest.json").decode("utf-8-sig"))
        mc = man.get("minecraft") or {}
        if mc.get("version") != MINECRAFT:
            raise Recusa(f"o Minecraft do manifest é {mc.get('version')}, não o {MINECRAFT}")
        primarios = [x.get("id") for x in mc.get("modLoaders") or [] if x.get("primary")]
        if primarios != [f"fabric-{LOADER}"]:
            raise Recusa(f"o loader do manifest é {primarios}, não o fabric-{LOADER}")
        if man.get("manifestType") != "minecraftModpack" or man.get("manifestVersion") != 1:
            raise Recusa("o manifest não é do formato minecraftModpack, versão 1")
        esperados = {d["projectID"]: d for d in [FABRIC_API] + DE_FORA}
        outros = []
        for f in man.get("files") or []:
            p, a = f.get("projectID"), f.get("fileID")
            if not f.get("required", False):
                raise Recusa(f"o projeto {p} está como opcional no manifest (required false)")
            if p in esperados:
                e = esperados.pop(p)
                if a != e["fileID"]:
                    raise Recusa(f"o {e['nome']} é o arquivo {a}, não o {e['fileID']} ({e['arquivo']}): troque o arquivo no perfil do app")
                linhas.append(f"{e['nome']}: o projeto {p}, o arquivo {a} ({e['arquivo']})")
            else:
                outros.append((p, a))
        if esperados:
            raise Recusa("faltam no manifest: " + ", ".join(e["nome"] for e in esperados.values()))
        if len(outros) != 1:
            raise Recusa(f"o manifest tem {len(outros)} projetos além dos 5 de fora (o esperado: só o nosso projeto de mod): {outros}")
        p, a = outros[0]
        if projeto_do_mod and p != projeto_do_mod:
            raise Recusa(f"o projeto a mais é o {p}, não o nosso projeto de mod {projeto_do_mod}")
        linhas.append(f"o nosso projeto de mod: o projeto {p}, o arquivo {a}"
                      + ("" if projeto_do_mod else " (o ID não conferido: passe --projeto-do-mod)"))
        jars = [n for n in nomes if n.lower().endswith(".jar")]
        if jars:
            raise Recusa(f"o zip leva jar (a CurseForge recusa mod de fora dela no pack): {jars[:3]}")
        ov = (man.get("overrides") or "overrides").strip("/") + "/config/yosbr/"
        fora = [n for n in nomes if n not in ("manifest.json", "modlist.html") and not n.startswith(ov)]
        if fora:
            raise Recusa(f"o zip leva o que não é do config/yosbr: {fora[:5]} (no Export, marque só a pasta config/yosbr)")
        padroes = dict(padroes_do_yosbr())
        dentro = {n[len(ov):]: n for n in nomes if n.startswith(ov)}
        if set(dentro) != set(padroes):
            raise Recusa(f"o config/yosbr do zip não é o do commit: faltam {sorted(set(padroes) - set(dentro))}, "
                         f"sobram {sorted(set(dentro) - set(padroes))}")
        difere = sorted(n for n in padroes if not iguais(z.read(dentro[n]), padroes[n]))
        if difere:
            raise Recusa(f"o config/yosbr do zip difere do {YOSBR_DO_PACK} do commit em: {difere}")
        linhas.append(f"os overrides: só o config/yosbr, os {len(padroes)} arquivos iguais aos do {YOSBR_DO_PACK} do commit")
        ram = mc.get("recommendedRam")
        linhas.append(f"a RAM recomendada no manifest: {ram} MB" if ram else
                      "AVISO: o manifest sem a RAM recomendada (o recommendedRam): ponha a memória medida no perfil antes do Export")
        nome, versao = man.get("name"), man.get("version")
        linhas.append(f"o nome \"{nome}\", a versão \"{versao}\", o autor \"{man.get('author')}\""
                      + ("" if (nome, versao) == ("Devils Den", PACK_VERSAO)
                         else f" (AVISO: o plano diz o nome \"Devils Den\" e a versão \"{PACK_VERSAO}\")"))
    return linhas


def resumo(p):
    dados = p.read_bytes()
    return f"{p}  {len(dados) / 1e6:.2f} MB  sha256 {hashlib.sha256(dados).hexdigest()}"


# --- o servidor de fumaça (a prova fora do dev) ------------------------------------------------------------------------------------
APP = Path(r"C:\Users\pedro\curseforge\minecraft\Install")   # o app da CurseForge: só lido, nada se muda nele
JAVA_DO_APP = APP / "java" / "java-runtime-gamma" / "bin" / "java.exe"   # o Java 17 que o app usa na 1.20.1
PERFIL_DO_APP = APP / "versions" / f"fabric-loader-{LOADER}-{MINECRAFT}" / f"fabric-loader-{LOADER}-{MINECRAFT}.json"
SERVIDOR_DO_LOOM = Path.home() / ".gradle" / "caches" / "fabric-loom" / MINECRAFT / "minecraft-server.jar"
FABRIC_API_DO_GRADLE = Path.home() / ".gradle" / "caches" / "modules-2" / "files-2.1" / "net.fabricmc.fabric-api" / "fabric-api"
VAGAS = Path(r"C:\Users\pedro\.devilsden-build\vagas")
SO_NO_CLIENTE = {"graficos"}   # o environment "client" do fabric.mod.json: o servidor não o carrega
PRIMEIRA_ABERTURA = ("Failed to load properties from file: server.properties", "Failed to load eula.txt")
# O jar do Fabric API publicado não traz o módulo do GameTest (só o build de desenvolvimento o tem): a rodada B o soma, do cache do
# Gradle, como o arnês do teste (igual ao jar do dev); ele nunca entra no pacote.
GAMETEST_DO_GRADLE = FABRIC_API_DO_GRADLE.parent / "fabric-gametest-api-v1"


def vaga_ocupada(nome):
    quem = VAGAS / nome / "quem"
    if not quem.exists():
        return None
    texto = quem.read_text(encoding="utf-8", errors="replace")
    m = re.search(r"^pid=(\d+)", texto, re.M)
    if m and not pid_vivo(m.group(1)):
        return None
    if datetime.now().timestamp() - quem.stat().st_mtime > 6 * 3600:
        return None
    return texto.splitlines()[0] if texto else "?"


def memoria_livre_gb():
    import ctypes

    class Estado(ctypes.Structure):
        _fields_ = [("dwLength", ctypes.c_ulong), ("dwMemoryLoad", ctypes.c_ulong), ("ullTotalPhys", ctypes.c_ulonglong),
                    ("ullAvailPhys", ctypes.c_ulonglong), ("ullTotalPageFile", ctypes.c_ulonglong),
                    ("ullAvailPageFile", ctypes.c_ulonglong), ("ullTotalVirtual", ctypes.c_ulonglong),
                    ("ullAvailVirtual", ctypes.c_ulonglong), ("ullAvailExtendedVirtual", ctypes.c_ulonglong)]
    e = Estado()
    e.dwLength = ctypes.sizeof(Estado)
    ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(e))
    return e.ullAvailPhys / 2 ** 30


def dentro_da_maquina_sozinha():
    """Rodando por dentro do maquina_sozinha.sh: ele exporta DD_MAQUINA_DONO com o PID dele, o mesmo do quem da trava."""
    import os
    dono = os.environ.get("DD_MAQUINA_DONO")
    quem = VAGAS / "maquina-sozinha" / "quem"
    if not dono or not quem.exists():
        return False
    return re.search(rf"^pid={re.escape(dono)}\s*$", quem.read_text(encoding="utf-8", errors="replace"), re.M) is not None


def toma_vaga_leve(gb_precisa, espera):
    """Uma das 2 vagas leves (o formato do travas.sh: a pasta e o quem com o pid). Por dentro da máquina sozinha, nenhuma: a máquina
    é nossa e as vagas leves estão fechadas (devolve None)."""
    import os
    import time
    if dentro_da_maquina_sozinha():
        if memoria_livre_gb() < gb_precisa:
            raise Recusa(f"a memória livre é {memoria_livre_gb():.1f} GB; o servidor pede {gb_precisa} GB")
        return None
    while True:
        motivo = None
        for nome in ("vaga1", "vaga1-reserva", "maquina-sozinha"):
            quem = vaga_ocupada(nome)
            if quem:
                motivo = f"a {nome} está ocupada ({quem})"
                break
        if not motivo and memoria_livre_gb() < gb_precisa:
            motivo = f"a memória livre é {memoria_livre_gb():.1f} GB; o servidor pede {gb_precisa} GB"
        if not motivo:
            for n in (1, 2):
                pasta = VAGAS / f"vaga-leve-{n}"
                try:
                    pasta.mkdir()
                except FileExistsError:
                    if vaga_ocupada(pasta.name):
                        continue
                    shutil.rmtree(pasta, ignore_errors=True)
                    try:
                        pasta.mkdir()
                    except FileExistsError:
                        continue
                (pasta / "quem").write_text(f"P0 o servidor de fumaça (lab/monta_modpack.py servidor)\npid={os.getpid()}\n"
                                            f"desde={datetime.now():%d/%m/%Y %H:%M}\nfrente=P0\n", encoding="utf-8")
                return pasta
            motivo = "as 2 vagas leves estão ocupadas"
        if not espera:
            raise Recusa(motivo + " (rode com --espera para esperar)")
        print(f"esperando: {motivo} ({datetime.now():%H:%M})", flush=True)
        time.sleep(60)


def prepara_servidor(base):
    """As bibliotecas do app, o servidor desempacotado do bundler do Loom e o classpath de produção (o mesmo do perfil do app)."""
    for p in (JAVA_DO_APP, PERFIL_DO_APP, SERVIDOR_DO_LOOM):
        if not p.exists():
            raise Recusa(f"falta {p}")
    libs = base / "libs"
    libs.mkdir(parents=True, exist_ok=True)
    classpath = []
    perfil = json.loads(PERFIL_DO_APP.read_text(encoding="utf-8"))
    for lib in perfil["libraries"]:
        grupo, nome, versao = lib["name"].split(":")[:3]
        origem = APP / "libraries" / Path(*grupo.split(".")) / nome / versao / f"{nome}-{versao}.jar"
        if not origem.exists():
            raise Recusa(f"falta a biblioteca do perfil do app: {origem}")
        destino = libs / origem.name
        if not destino.exists():
            shutil.copy2(origem, destino)
        classpath.append(destino)
    servidor = base / "servidor"
    with zipfile.ZipFile(SERVIDOR_DO_LOOM) as z:
        for lista, pasta in (("META-INF/versions.list", "META-INF/versions/"), ("META-INF/libraries.list", "META-INF/libraries/")):
            for linha in z.read(lista).decode("utf-8").splitlines():
                if not linha.strip():
                    continue
                caminho = linha.split("\t")[2]
                destino = servidor / pasta.split("/")[1] / caminho
                if not destino.exists():
                    destino.parent.mkdir(parents=True, exist_ok=True)
                    destino.write_bytes(z.read(pasta + caminho))
                if pasta.endswith("versions/"):
                    jogo = destino
                else:
                    classpath.append(destino)
    classpath.append(jogo)
    candidatos = sorted(FABRIC_API_DO_GRADLE.glob(f"*/*/{FABRIC_API['arquivo']}"))
    fapi = [c for c in candidatos if c.stat().st_size == FABRIC_API["bytes"]]
    if not fapi:
        raise Recusa(f"o {FABRIC_API['arquivo']} do cache do Gradle não tem os {FABRIC_API['bytes']} bytes do arquivo "
                     f"{FABRIC_API['fileID']} da CurseForge")
    return classpath, jogo, fapi[0]


def roda_servidor(base, rotulo, mods, classpath, jogo, xmx, gametest, limite_s):
    pasta = base / rotulo
    shutil.rmtree(pasta, ignore_errors=True)
    (pasta / "mods").mkdir(parents=True)
    for m in mods:
        shutil.copy2(m, pasta / "mods" / m.name)
    cmd = [str(JAVA_DO_APP), f"-Xmx{xmx}", f"-Dfabric.gameJarPath={jogo}"]
    if gametest:
        cmd += ["-Dfabric-api.gametest", f"-Dfabric-api.gametest.report-file={pasta / 'junit.xml'}"]
    cmd += ["-cp", ";".join(str(c) for c in classpath), "net.fabricmc.loader.impl.launch.knot.KnotServer", "nogui"]
    inicio = datetime.now()
    try:
        r = subprocess.run(cmd, cwd=pasta, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=limite_s)
        codigo, saida = r.returncode, r.stdout + r.stderr
    except subprocess.TimeoutExpired as e:   # o run() já matou o java; a saída capturada vem em bytes
        partes = [x.decode("utf-8", "replace") if isinstance(x, bytes) else (x or "") for x in (e.stdout, e.stderr)]
        codigo, saida = "TEMPO", "".join(partes) + f"\n[o tempo de {limite_s} s acabou]"
    (pasta / "saida.log").write_text(saida, encoding="utf-8")
    log = pasta / "logs" / "latest.log"
    texto = log.read_text(encoding="utf-8", errors="replace") if log.exists() else str(saida)
    linhas = texto.splitlines()
    carregados = []
    for i, linha in enumerate(linhas):
        if re.search(r"Loading \d+ mods:", linha):
            carregados.append(linha.split("]: ")[-1])
            for seguinte in linhas[i + 1:]:
                if not seguinte.startswith(("\t", " ")):
                    break
                carregados.append(seguinte.rstrip())
            break
    erros, pula = [], False
    for x in linhas:   # o servidor novo sempre avisa que não achou o server.properties e o eula.txt: é a 1ª abertura, não erro
        if x.startswith("["):
            pula = any(b in x for b in PRIMEIRA_ABERTURA)
            if not pula and re.search(r"/(ERROR|FATAL)\]", x):
                erros.append(x)
        elif not pula and re.search(r"Exception|Caused by", x):
            erros.append(x)
    modulos = {m for m in MODS if f"[devilsden_{m}] carregado" in texto}
    duracao = (datetime.now() - inicio).total_seconds()
    return {"rotulo": rotulo, "codigo": codigo, "segundos": round(duracao), "carregados": carregados, "erros": erros,
            "modulos": modulos, "eula": any("agree to the EULA" in x for x in linhas),
            "log": log if log.exists() else pasta / "saida.log", "junit": pasta / "junit.xml"}


def junit_resumo(p):
    if not p.exists():
        return "sem o junit.xml"
    t = p.read_text(encoding="utf-8", errors="replace")
    casos = len(re.findall(r"<testcase\b", t))
    falhas = len(re.findall(r"<failure\b", t))
    erros = len(re.findall(r"<error\b", t))
    return f"{casos} casos, {falhas} falhas, {erros} erros"


def jar_da_prova(copiados, versao, commit, saida):
    """O jar que a fumaça prova: SEMPRE montado dos jars do commit que a trava acabou de validar, num caminho com o commit (nunca o
    teste/ de uma montagem anterior: o nome dele não leva o commit, e o mod_version fica igual entre os trens). A montagem é
    reprodutível: o mesmo commit dá o mesmo arquivo do modo envio. Devolve o caminho, o sha256 e o MD5."""
    jar = monta_jar(copiados, versao, commit, saida / "servidor" / f"devilsden-{versao}+{MINECRAFT}-{commit}.jar")
    dados = jar.read_bytes()
    return jar, hashlib.sha256(dados).hexdigest(), hashlib.md5(dados).hexdigest()


def confere_envio(saida, versao, sha):
    """O jar de envio, se já existe, tem de ser o mesmo arquivo do provado; senão a fumaça provaria um jar que não é o que se envia."""
    envio = saida / "envio" / f"devilsden-{versao}+{MINECRAFT}.jar"
    if not envio.exists():
        return f"o de envio ainda não existe ({envio})"
    sha_envio = hashlib.sha256(envio.read_bytes()).hexdigest()
    if sha_envio != sha:
        raise Recusa(f"o jar de envio ({envio}, sha256 {sha_envio[:12]}…) não é o do commit validado (sha256 {sha[:12]}…): monte "
                     "o envio de novo (python lab/monta_modpack.py envio) antes da fumaça")
    return f"é o mesmo arquivo do de envio ({envio})"


def servidor_de_fumaca(a, commit, versao, copiados):
    jar, sha, md5 = jar_da_prova(copiados, versao, commit, a.saida)
    sobre_o_envio = confere_envio(a.saida, versao, sha)
    provado = f"o jar provado: {jar.name} (o commit {commit}; sha256 {sha}; MD5 {md5}); {sobre_o_envio}"
    print(provado, flush=True)
    dev = a.build / "mods" / "dev" / "libs" / f"devilsden-dev-{versao}.jar"
    if a.gametest:
        if not dev.exists():
            raise Recusa(f"falta o jar do dev: {dev}")
        copia_dev = a.saida / f"jars-{commit}" / dev.name
        shutil.copy2(dev, copia_dev)
        problemas = confere_jar("dev", copia_dev, versao)
        if problemas:
            raise Recusa("o jar do dev não é do commit: " + "; ".join(problemas[:4]))
        dev = copia_dev
        arnes = sorted(p for p in GAMETEST_DO_GRADLE.glob("*/*/fabric-gametest-api-v1-*.jar") if "-sources" not in p.name)
        if not arnes:
            raise Recusa(f"falta o módulo do GameTest do Fabric API no cache do Gradle ({GAMETEST_DO_GRADLE})")
        arnes = arnes[-1]
    base = a.saida.parent / "fumaca-servidor"
    vaga = toma_vaga_leve(6 if a.gametest else 4, a.espera)
    try:
        classpath, jogo, fapi = prepara_servidor(base)
        onde = vaga.name if vaga else "a máquina sozinha (o maquina_sozinha.sh)"
        print(f"a vaga: {onde}; o Java do app; o Fabric API {fapi.name} ({fapi.stat().st_size:,} bytes, o tamanho do "
              f"{FABRIC_API['fileID']})".replace(",", "."), flush=True)
        rodadas = [roda_servidor(base, "a-so-o-pacote", [jar, fapi], classpath, jogo, "2G", False, 300)]
        if a.gametest:
            rodadas.append(roda_servidor(base, "b-pacote-e-gametests", [jar, fapi, dev, arnes], classpath, jogo, "4G", True,
                                         1800))
    finally:
        if vaga:
            shutil.rmtree(vaga, ignore_errors=True)
    ok = True
    for r in rodadas:
        print(f"\nA RODADA {r['rotulo']}: o código {r['codigo']}, {r['segundos']} s; o log {r['log']}")
        for linha in r["carregados"]:
            print("  " + linha)
        servidor = {m for m in MODS if m not in SO_NO_CLIENTE}
        faltam = sorted(servidor - r["modulos"])
        print(f"  os módulos que disseram \"carregado\": {', '.join(sorted(r['modulos'])) or 'nenhum'}"
              + (f"; FALTAM: {', '.join(faltam)}" if faltam else "") + f"; os erros no log (fora a 1ª abertura): {len(r['erros'])}")
        for linha in r["erros"][:15]:
            print("    " + linha[:220])
        if r["rotulo"].startswith("a-"):
            passou = r["eula"] and not r["erros"] and not faltam
            print("  " + ("PASSOU: os módulos carregaram sem erro e o servidor parou no aviso do EULA" if passou else "NÃO PASSOU"))
        else:
            resumo_j = junit_resumo(r["junit"])
            passou = r["codigo"] == 0 and r["junit"].exists() and " 0 falhas, 0 erros" in resumo_j and not faltam
            print(f"  o junit: {resumo_j}; " + ("PASSOU" if passou else "NÃO PASSOU"))
        ok = ok and passou
    print(f"\n{'PASSOU' if ok else 'NÃO PASSOU'}: {provado}")
    return 0 if ok else 1


def main():
    ap = argparse.ArgumentParser(description="o pacote do Devils Den para a CurseForge (ver o docstring)")
    ap.add_argument("modo", choices=["teste", "envio", "confere", "servidor", "confere-export"])
    ap.add_argument("zip", nargs="?", type=Path, help="confere-export: o zip que o app exportou")
    ap.add_argument("--projeto-do-mod", type=int, help="confere-export: o ID do nosso projeto de mod na CurseForge")
    ap.add_argument("--build", type=Path, default=BUILD_DO_TREM)
    ap.add_argument("--saida", type=Path, default=SAIDA_PADRAO)
    ap.add_argument("--commit-do-build")
    ap.add_argument("--gametest", action="store_true", help="servidor: também a rodada B, com o jar do dev e os GameTests")
    ap.add_argument("--espera", action="store_true", help="servidor: espera a vaga em vez de recusar")
    a = ap.parse_args()
    try:
        if a.modo == "confere-export":
            if not a.zip:
                raise Recusa("diga o zip exportado: python lab/monta_modpack.py confere-export <zip> [--projeto-do-mod ID]")
            for linha in confere_export(a.zip, a.projeto_do_mod):
                print("  " + linha)
            print(f"CONFERE: {a.zip}")
            return 0
        commit, versao, copiados, prova = jars_do_commit(a.build, a.commit_do_build, a.saida)
        if a.modo == "servidor":
            for linha in prova:
                print("  " + linha)
            return servidor_de_fumaca(a, commit, versao, copiados)
        aberto, texto_portao = portao_dos_sons()
        prova.append("o portão dos sons: " + ("ABERTO" if aberto else "FECHADO (a Q15)"))
        if a.modo == "envio" and not aberto:
            raise Recusa("o portão dos sons está fechado: o jar de envio espera a Q15 do dono (ou a reserva da V6)\n" + texto_portao)
        feitos = []
        if a.modo == "envio":
            feitos.append(monta_jar(copiados, versao, commit, a.saida / "envio" / f"devilsden-{versao}+{MINECRAFT}.jar"))
        elif a.modo == "teste":
            jar = monta_jar(copiados, versao, commit, a.saida / "teste" / f"devilsden-{versao}+{MINECRAFT}.jar")
            feitos.append(jar)
            feitos.append(monta_zip_de_teste(jar, commit, a.saida / "teste" / f"DevilsDen-teste-{versao}.zip", completo=True))
            feitos.append(monta_zip_de_teste(jar, commit, a.saida / "teste" / f"DevilsDen-teste-{versao}-minimo.zip",
                                             completo=False))
        print("AS TRAVAS:")
        for linha in prova:
            print("  " + linha)
        if not aberto:
            print("  AVISO: " + texto_portao.splitlines()[0] + " O jar de teste serve só ao teste local.")
        for p in feitos:
            print(resumo(p))
        return 0
    except Recusa as e:
        print(f"RECUSADO: {e}")
        return 1


if __name__ == "__main__":
    sys.exit(main())
