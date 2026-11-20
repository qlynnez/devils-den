---
title: O pacote do modpack — como o zip da CurseForge é montado
atualizado: 30/10/2026
cobre: o formato do zip (manifest.json e overrides), de onde vêm os jars, o script lab/monta_modpack.py e como gerar uma versão nova
---

# O pacote

## Como funciona

`python lab/monta_modpack.py [versao]` monta `C:\Users\pedro\.devilsden-build\curseforge\DevilsDen-<versao>.zip`
(fora do OneDrive, como tudo que é gerado: [[../aprendizados/gerado-fora-do-onedrive]]).

| parte do zip | o que é |
|---|---|
| `manifest.json` | Minecraft 1.20.1, loader `fabric-0.19.5`, versão do pack, autor `qlynnez`, a dependência Fabric API (projeto 306612, arquivo 9295874 = 0.92.12+1.20.1, conferido na CurseForge em 30/10/2026) |
| `modlist.html` | a lista legível dos mods |
| `overrides/mods/*.jar` | os 6 mods próprios: núcleo, terra, atmosfera, ruínas, carros e decoração (versão 0.1.0 cada) |

- Os jars vêm de `C:\Users\pedro\.devilsden-build\mods\<mod>\libs\devilsden-<mod>-0.1.0.jar`, depois de
  `gradlew.bat :nucleo:build :terra:build :atmosfera:build :ruinas:build :carros:build :decoracao:build -x test`
  em `mods/` (feito em 30/10/2026, 1 min 35 s, verde). O mod `dev` nunca entra no pack ([[../arquitetura/04-os-mods-do-pack]]).
- **Por que os mods próprios vão em `overrides`**: cada mod ainda não é um projeto na CurseForge; em `overrides` eles
  viajam dentro do zip. **Risco (proposta do agente, não medido)**: a moderação da CurseForge pode pedir
  que cada mod próprio vire projeto à parte.
- Tamanho: o `devilsden-carros` sozinho tem 31,7 MB (os modelos e texturas dos veículos).

## Versão nova

1. `gradlew.bat build` em `mods/`; 2. `python lab/monta_modpack.py <versao>` (ex.: `1.1.0-urban-explorer-1`);
3. subir o zip na página (aba de arquivos) com as notas tiradas da legenda do trailer; 4. atualizar
[[00-curseforge]] e o `00-catalogo` em [[../modpack/00-catalogo]].

Vizinhos: [[00-curseforge]] · [[02-pagina-e-texto]]   Origem: [[curseforge-modpack]]
