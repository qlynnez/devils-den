---
title: Ficha — Fabric API
atualizado: 20/11/2026
cobre: a ficha do Fabric API no pack: o arquivo exato da CurseForge (306612 / 8784061), a versão, o lado, a licença e o erro do arquivo da 26.3 que os zips de 30/10 a 05/11 levavam
---

# Fabric API

- **Nome e origem:** a biblioteca do Fabric, na CurseForge `https://www.curseforge.com/minecraft/mc-mods/fabric-api` (o projeto
  306612) e no Maven do Fabric.
- **Versão exata:** 0.92.12+1.20.1, o arquivo **8784061** da CurseForge (`fabric-api-0.92.12+1.20.1.jar`, Release, 2.137.232
  bytes, enviado em 01/09/2026; conferido na CurseForge em 19/11 e em 20/11/2026). É a mesma versão com que os nossos módulos
  compilam (o `fabric_api_version` do `mods/gradle.properties`), e o jar do cache do Gradle tem o mesmo tamanho.
- ⚠ **O arquivo 9295874 é o 0.165.0+26.3**, da 26.3: os zips de 30/10 a 05/11 (1.0.0, 1.0.1 e 1.0.2) o levavam no manifest por
  engano; o `lab/monta_modpack.py` agora recusa montar com ele.
- **Lado:** ambos.
- **Depende de:** o Fabric Loader.
- **Licença:** a do projeto na CurseForge (o pack só o referencia pelo manifest: nada é redistribuído).
- **Conflitos conhecidos:** nenhum.
- **Por que está no pack:** todos os nossos módulos pedem o `fabric-api` no `fabric.mod.json`.

Volta para: [[00-catalogo]]
