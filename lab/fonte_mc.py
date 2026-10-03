# -*- coding: utf-8 -*-
"""CODIGO DO MINECRAFT 1.20.1 — a fonte que nao mente sobre a API (03/10/2026).

*** POR QUE ISTO EXISTE ***

A documentacao de modding e' quase toda de versoes mais novas: no MCP mcmodding nao ha' NENHUMA
pagina Fabric marcada 1.20.1 (contado em 03/10/2026). O unico texto que descreve o 1.20.1 com
certeza e' o proprio codigo do jogo, com nomes Mojmap, que o Loom gera com `gradlew.bat genSources`
dentro de `lab/mod-teste/.gradle/loom-cache/`. Este script acha esse codigo e responde em um
comando, sem precisar saber o caminho comprido do cache.

*** COMO RODAR ***

    python lab/fonte_mc.py Item                    mostra a classe (busca pelo nome do arquivo)
    python lab/fonte_mc.py Item --linhas 380-430   so' um trecho
    python lab/fonte_mc.py --busca setId           procura o texto em todo o codigo do jogo
    python lab/fonte_mc.py --busca "class .*Zombie" --regex

Se disser que o codigo nao existe: rodar `gradlew.bat genSources` em `lab/mod-teste/` (~1 min).
"""
import glob
import os
import re
import sys
import zipfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(RAIZ, "lab", "mod-teste", ".gradle", "loom-cache")
# ⚑ dois jars do jogo: `common` (servidor + compartilhado) e `clientOnly` (so' cliente: telas,
# render). E os modulos da Fabric API 0.92.12, que o Loom remapeou para Mojmap. ⚠ O javadoc
# online da Fabric API usa nomes Yarn (Identifier, ItemGroup); esta copia local usa os nossos
# (ResourceLocation, CreativeModeTab) — conferido em 03/10/2026.
JARS = sorted(glob.glob(os.path.join(CACHE, "minecraftMaven", "**", "minecraft-*-sources.jar"),
                        recursive=True))
JARS += sorted(glob.glob(os.path.join(CACHE, "remapped_mods", "**", "fabric-*-sources.jar"),
                         recursive=True))


def lado_de(jar):
    if "remapped_mods" in jar:
        return "fabric-api"
    return "cliente" if "clientOnly" in jar else "comum"


def arg(nome):
    if nome in sys.argv:
        i = sys.argv.index(nome)
        return sys.argv[i + 1] if i + 1 < len(sys.argv) else None
    return None


if not JARS:
    print("  *** o codigo do Minecraft 1.20.1 (e da Fabric API) nao foi gerado.")
    print("      rode `gradlew.bat genSources` dentro de lab/mod-teste/ e tente de novo.")
    sys.exit(1)

busca = arg("--busca")
if busca:
    rx = re.compile(busca if "--regex" in sys.argv else re.escape(busca))
    achados = 0
    for j in JARS:
        lado = lado_de(j)
        with zipfile.ZipFile(j) as z:
            for n in z.namelist():
                if not n.endswith(".java"):
                    continue
                for i, l in enumerate(z.read(n).decode("utf-8", "replace").splitlines(), 1):
                    if rx.search(l):
                        achados += 1
                        if achados <= 60:
                            print(f"  [{lado}] {n}:{i}: {l.strip()[:110]}")
    print(f"\n  {achados} ocorrencia(s) de '{busca}' no Minecraft 1.20.1 + Fabric API"
          + (" (mostrando 60)" if achados > 60 else ""))
    sys.exit(0)

alvo = next((a for a in sys.argv[1:] if not a.startswith("--") and a != arg("--linhas")), None)
if not alvo:
    print(__doc__)
    sys.exit(0)

candidatos = []
for j in JARS:
    with zipfile.ZipFile(j) as z:
        for n in z.namelist():
            if n.endswith("/" + alvo + ".java") or n == alvo or n.endswith("/" + alvo):
                candidatos.append((j, n))
if not candidatos:
    print(f"  nenhuma classe chamada {alvo} no Minecraft 1.20.1 nem na Fabric API"
          " (e' nome Yarn? ver docs/aprendizados/yarn-nao-e-mojmap.md)")
    sys.exit(1)
if len(candidatos) > 1:
    print(f"  {len(candidatos)} classes com esse nome; passe o caminho completo:")
    for _j, n in candidatos:
        print(f"     {n}")
    sys.exit(1)

j, n = candidatos[0]
with zipfile.ZipFile(j) as z:
    linhas = z.read(n).decode("utf-8", "replace").splitlines()
ini, fim = 1, len(linhas)
faixa = arg("--linhas")
if faixa:
    a, _, b = faixa.partition("-")
    ini, fim = int(a), int(b or a)
print(f"  [{lado_de(j)}] {n}  ({len(linhas)} linhas, versao 1.20.1, nomes Mojmap)\n")
for i in range(ini, min(fim, len(linhas)) + 1):
    print(f"{i:5d}  {linhas[i - 1]}")
