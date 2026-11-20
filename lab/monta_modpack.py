"""Monta o zip do modpack Devils Den no formato da CurseForge (manifest.json + overrides/).

Os 6 mods próprios entram em overrides/mods (jars já compilados por `gradlew.bat build` em mods/).
O Fabric API entra como dependência do manifest (projeto 306612, arquivo 9295874 = 0.92.12+1.20.1,
conferido na página da CurseForge em 30/10/2026).
Saída: C:\\Users\\pedro\\.devilsden-build\\curseforge\\ (fora do OneDrive, como o resto do que é gerado).

Uso: python lab/monta_modpack.py [versao]      (padrão: 1.0.0-alpha)
"""
import json
import sys
import zipfile
from pathlib import Path

VERSAO = sys.argv[1] if len(sys.argv) > 1 else "1.0.0-alpha"
BUILD = Path(r"C:\Users\pedro\.devilsden-build")
SAIDA = BUILD / "curseforge"
MODS = ["nucleo", "terra", "atmosfera", "ruinas", "carros", "decoracao"]

manifest = {
    "minecraft": {
        "version": "1.20.1",
        "modLoaders": [{"id": "fabric-0.19.5", "primary": True}],
    },
    "manifestType": "minecraftModpack",
    "manifestVersion": 1,
    "name": "Devils Den",
    "version": VERSAO,
    "author": "qlynnez",
    "files": [{"projectID": 306612, "fileID": 9295874, "required": True}],
    "overrides": "overrides",
}

SAIDA.mkdir(parents=True, exist_ok=True)
destino = SAIDA / f"DevilsDen-{VERSAO}.zip"
with zipfile.ZipFile(destino, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("manifest.json", json.dumps(manifest, indent=2, ensure_ascii=False))
    z.writestr(
        "modlist.html",
        "<ul>\n"
        + "".join(f"<li>Devils Den: {m}</li>\n" for m in MODS)
        + '<li><a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api">Fabric API</a></li>\n</ul>\n',
    )
    for m in MODS:
        jar = BUILD / "mods" / m / "libs" / f"devilsden-{m}-0.1.0.jar"
        z.write(jar, f"overrides/mods/{jar.name}")
print(destino, f"{destino.stat().st_size / 1e6:.1f} MB")
