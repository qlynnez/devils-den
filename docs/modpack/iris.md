---
title: Iris 1.7.6 (Fabric 1.20.1) — os shaders, sobre o Sodium
atualizado: 20/11/2026
cobre: a ficha do Iris 1.7.6+mc1.20.1 (a Alpha jogável, o pedido 4: os gráficos): a origem, a versão, o arquivo e o hash, a licença, o lado, o que o fabric.mod.json declara (o Sodium 0.5.x, as bibliotecas aninhadas), o que ele mexe no jogo (a sombra antes do setupRender, a sombra dos BEs, a neblina e o céu pelos uniforms), o que se conferiu com os nossos mods e o que se mediu no jogo de teste (a G0, 20/11/2026), e por que está no pack
---

# Iris 1.7.6

- **Nome e origem:** Iris Shaders (coderbot, IMS212 e outros). Modrinth `YL57xq9U`, a versão `s5eFLITc` (https://modrinth.com/mod/iris);
  CurseForge, o projeto 455508 e o arquivo 6258195.
- **Versão exata:** `1.7.6+1.20.1` (03/03/2025), o arquivo `iris-1.7.6+mc1.20.1.jar`, 2.726.899 bytes; o sha512 (`f1337b04...`) no
  `manifesto.json` do cache local (`C:\Users\pedro\.devilsden-build\cache-mods\`), conferido contra o Modrinth em 20/11/2026. Fabric e
  Minecraft 1.20.1. A última do 1.20.1.
- **Licença:** LGPL-3.0 (o `fabric.mod.json`: `LGPL-3.0-only`). Vai ao jogador pelo manifesto da CurseForge, nunca o jar dentro do zip.
- **Lado:** só o cliente (`"environment": "client"`).
- **Depende de / quebra com** (o que o `fabric.mod.json` declara): depende do Fabric Loader ≥ 0.12.3, do Minecraft 1.20.1 e do **Sodium
  0.5.x** (a página da CurseForge não lista a dependência: o manifesto do pack tem de trazer o [[sodium]]); quebra com o Distant Horizons ≤
  2.0.1, o OptiFabric, o Canvas e outros 8. Aninha 3 bibliotecas (o `glsl-transformer` 2.0.1, o `antlr4-runtime` 4.13.1 e o `jcpp`
  1.4.14) e 2 módulos da Fabric API (o `fabric-api-base` e o `fabric-key-binding-api-v1`). Desliga 3 grupos de mixins do Sodium (o céu, as
  entidades e a fonte da interface: o `sodium:options` do `fabric.mod.json`).
- **O que mexe:** 177 mixins de cliente declarados em 11 arquivos de mixins (48 só na ponte com o Sodium). Com um shader ligado: desenha a
  sombra ANTES do `setupRender` principal (no `INVOKE` do `renderSky`), chamando o `setupRender` com o frustum da sombra e desenhando nela as
  entidades e, se o pack quiser (o `shadowBlockEntities`), os BEs comuns e os globais; passa ao shader a neblina do jogo (os uniforms
  `fogStart`, `fogEnd` e `fogColor` do `RenderSystem`) e a cor do céu (o `skyColor`); o que aparece na tela, decide o pack. Sem shader, o
  jogo desenha como com o Sodium. Guarda a escolha em `config/iris.properties` (o `enableShaders`, o `shaderPack`) e as opções de cada pack
  em `shaderpacks/<pack>.txt`; a tecla K liga e desliga o shader. Nenhum registro, nenhuma geração do mundo.
- **Com os nossos mods** (FATO pelo código, 20/11/2026): a sombra marcava a cancela, os fios e os aviões na guarda do quadro das Ruínas, e
  a imagem os recusava: **consertado na G0** (a guarda abre uma passada em cada `setupRender`). A neblina da Atmosfera chega ao shader pelos
  uniforms; se ela aparece, decide o shader (a G1 casa o "Devils Den Shaders" com ela). O que se viu no jogo está abaixo.
- **No jogo de teste** (desde a G0, 20/11/2026): só com a chave `-Pdevilsden.render=iris` do `mods/dev/build.gradle` (o Iris e o Sodium do
  cache, `--offline`; as 3 bibliotecas aninhadas entram à parte, porque o Loom tira os jars aninhados do mod que remapeia). A base, o FPS e
  as regressões: `docs/design/estudos/alpha-jogavel/docs-novos/24-os-graficos.md`.

## O que se mediu (a G0, 20/11/2026)

(a preencher com a medida)

## Por que está no pack

O pedido 4 do dono: "da gente adicionar gráficos mais realistas e o jogador ser capaz de controlar como se fosse um videogame da vida real"
([[../design/03-alpha-jogavel]], [[pedido-alpha-jogavel]]). O Iris roda o "Devils Den Shaders" (a G1, do Photon `b7a37418`) nos degraus
Baixo a Ultra do menu "Qualidade gráfica" (a G3). O sim do dono aos downloads (a Q1) veio em 20/11/2026, ~14:30.
