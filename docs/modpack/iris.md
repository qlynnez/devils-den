---
title: Iris 1.7.6 (Fabric 1.20.1) — os shaders, sobre o Sodium
atualizado: 21/11/2026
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
  entidades e, se o pack quiser (o `shadowBlockEntities`), os BEs comuns e os globais; passa a neblina do jogo (os uniforms `fogStart`,
  `fogEnd` e `fogColor` do `RenderSystem`) só aos programas `gbuffers` (lido no jar pela G1, 21/11/2026), e a cor do céu (o `skyColor`);
  o que aparece na tela, decide o pack. Sem shader, o
  jogo desenha como com o Sodium. Guarda a escolha em `config/iris.properties` (o `enableShaders`, o `shaderPack`) e as opções de cada pack
  em `shaderpacks/<pack>.txt`; a tecla K liga e desliga o shader. Nenhum registro, nenhuma geração do mundo.
- **Com os nossos mods** (FATO pelo código, 20/11/2026): a sombra marcava a cancela, os fios e os aviões na guarda do quadro das Ruínas, e
  a imagem os recusava: **consertado na G0** (a guarda abre uma passada em cada `setupRender`). Com ele, mesmo sem shader, os veículos
  perdiam as camadas de cima: **consertado na G0b** (abaixo). A neblina da Atmosfera só chega aos programas `gbuffers` do shader (os
  composites e o final recebem o `FogMode.OFF`): a G1 a lê por uma sonda num `gbuffers` e a aplica no pós-processamento do "Devils Den
  Shaders" (a lição [[../aprendizados/a-neblina-do-jogo-so-chega-aos-gbuffers]]). O que se viu no jogo está abaixo.
- **No jogo de teste** (desde a G0, 20/11/2026): só com a chave `-Pdevilsden.render` valendo iris, do `mods/dev/build.gradle` (o Iris e o Sodium do
  cache, `--offline`; as 3 bibliotecas aninhadas entram à parte, porque o Loom tira os jars aninhados do mod que remapeia). A base, o FPS e
  as regressões: [[../arquitetura/24-os-graficos]].

## O que se mediu (a G0, 20/11/2026)

- **Abre no jogo de teste** sobre o Sodium, sem erro de mixin no log ("Shaders are disabled because enableShaders is set to false" sem
  shader; "Using shaderpack: photon-b7a37418.zip" com o Photon cru).
- **O FPS sem shader** (as 3 cenas da E1, a 680M na tela cheia de 1.920 × 1.200, a máquina sozinha): quase o do Sodium sozinho (o livre
  da avenida 243 contra 265 FPS; o ermo 674 contra 685); o jogador vê os mesmos 60 da tela. A noite: a luma média +1,2% contra sem nada.
- **O FPS com o Photon cru `b7a37418`** (o perfil de fábrica, com a sombra dos BEs ligada): o ermo 45 FPS no livre, a avenida 28 e 29, a
  placa a 96% do quadro; o jogador vê 38 no ermo e 18 na cidade, com o 1% mais lento a 7 e 8 FPS. Não cabe na 680M assim: os perfis de
  baixo e o upscaling são da G1. A noite do Photon cru é 17% mais clara que a do jogo (a G1 a casa com o alvo do Mínimo).
- **A sombra:** o defeito da guarda do quadro (a cancela, os fios e os aviões só na sombra) e a prova antes e depois: o doc 24 da G0.
- ~~⚠ **Os veículos perdem as camadas de cima com o Iris, mesmo sem shader**~~ ⛑ **Consertado na G0b (20/11/2026).** O defeito (a G0,
  20/11/2026): o carro saía sem a ferrugem e os faróis, o avião sem as linhas e a sujeira, o caminhão da escada sem a pintura laranja; com o
  Sodium sozinho, tudo aparecia. O Iris liga sempre a fila de desenho de entidades dele (o `batchedentityrendering`), e ela devolvia as 2 a 4
  passadas coplanares de cada veículo na ordem INVERSA (só as entidades vêm num grupo da fila). O conserto: o `CarroRenderer` abre o grupo
  da fila do Iris em volta das passadas de cada veículo (a `OrdemDasPassadas` do Carros, pela reflexão; sem o Iris, nada muda). A prova
  antes e depois: o doc 24, a seção 4, e o [[../arquitetura/09-os-carros]] ("O desenho"); a lição é a
  [[../aprendizados/o-iris-inverte-as-passadas-do-block-entity]].

## Por que está no pack

O pedido 4 do dono: "da gente adicionar gráficos mais realistas e o jogador ser capaz de controlar como se fosse um videogame da vida real"
([[../design/03-alpha-jogavel]], [[pedido-alpha-jogavel]]). O Iris roda o "Devils Den Shaders" (a G1, do Photon `b7a37418`) nos degraus
Baixo a Ultra do menu "Qualidade gráfica" (a G3). O sim do dono aos downloads (a Q1) veio em 20/11/2026, ~14:30.
