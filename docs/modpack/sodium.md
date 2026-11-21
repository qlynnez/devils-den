---
title: Sodium 0.5.13 (Fabric 1.20.1) — o motor de desenho, base do Iris e dos degraus gráficos
atualizado: 20/11/2026
cobre: a ficha do Sodium mc1.20.1-0.5.13-fabric (a Alpha jogável, o pedido 4: os gráficos): a origem, a versão, o arquivo e o hash, a licença, o lado, o que o fabric.mod.json declara, o que ele mexe no jogo, o que se conferiu com os nossos mods e o que se mediu no jogo de teste (a G0, 20/11/2026), e por que está no pack
---

# Sodium 0.5.13

- **Nome e origem:** Sodium, da CaffeineMC. Modrinth `AANobbMI`, a versão `OihdIimA` (https://modrinth.com/mod/sodium); CurseForge,
  o projeto 394468 e o arquivo 6260639.
- **Versão exata:** `mc1.20.1-0.5.13-fabric` (03/03/2025), o arquivo `sodium-fabric-0.5.13+mc1.20.1.jar`, 971.552 bytes; o sha512
  (`81c64f9c...`) no `manifesto.json` do cache local (`C:\Users\pedro\.devilsden-build\cache-mods\`), conferido contra o Modrinth em
  20/11/2026. Fabric e Minecraft 1.20.1 (o `fabric.mod.json`: `"minecraft": "1.20.1"`). É a última do 1.20.1: a linha não ganha mais nada.
  A 0.5.13 consertou o BE desenhado "do avesso" (o nosso carro desenha com a escala −1) e a cor dos fluidos de mod (as nossas águas
  tingidas); nunca a 0.5.11.
- **Licença:** PolyForm Shield 1.0.0 (o `fabric.mod.json`). Usar e distribuir pode; fazer um produto que concorra com ele, não. Vai ao
  jogador pelo manifesto da CurseForge, nunca o jar dentro do zip (o pack com mod de fora em `overrides/mods` é recusado).
- **Lado:** só o cliente (`"environment": "client"`).
- **Depende de / quebra com** (o que o `fabric.mod.json` declara): depende do Fabric Loader ≥ 0.12.0, do Minecraft 1.20.1 e de dois módulos
  da Fabric API (o `fabric-rendering-data-attachment-v1` e o `fabric-rendering-fluids-v1`); aninha 5 módulos da Fabric API (o
  `fabric-api-base`, o `fabric-block-view-api-v2`, os dois de cima e o `fabric-resource-loader-v0`), que a Fabric API do pack já traz.
  Quebra com 23 mods, entre eles o Iris < 1.7.6, o Indium < 1.0.36, o Sodium Extra < 0.5.4, o OptiFabric e o Canvas.
- **O que mexe:** 77 mixins de cliente (o `sodium.mixins.json`). Troca o desenho do terreno inteiro (o `setupRender` e o desenho das
  camadas do `LevelRenderer` são `@Overwrite` dele), põe cada BE numa lista só (a de corte ou a global; o jogo põe o global nas duas), a luz
  dos blocos, as nuvens, a cor do céu e da neblina por bioma (o `features.render.world.sky`, que o Iris desliga) e a tela de vídeo própria
  (o `config/sodium-options.json`). Nenhum registro, nenhum bloco, nenhuma geração do mundo.
- **Com os nossos mods** (FATO pelo código, 20/11/2026): os 4 mixins de cliente da Atmosfera (o `NeblinaMixin`, o `CeuNubladoMixin`, o
  `TremorMixin` e o `MusicaDaNoiteMixin`) são `@Inject` e não colidem com os `@Redirect` e os `@Overwrite` dele; o `AFTER_SETUP` do Fabric
  continua no RETURN do `setupRender` dele (a guarda do quadro das Ruínas depende disso); o corte por neblina dele ("Use Fog Occlusion",
  ligado de fábrica) lê a neblina que o `NeblinaMixin` escreve. O que se viu no jogo está abaixo.
- **No jogo de teste** (desde a G0, 20/11/2026): só com a chave `-Pdevilsden.render` do `mods/dev/build.gradle`, do jar do cache
  (`--offline`). A base, o FPS e as regressões: `docs/design/estudos/alpha-jogavel/docs-novos/24-os-graficos.md`.

## O que se mediu (a G0, 20/11/2026)

- **Abre no jogo de teste** com os nossos 8 mods e a Fabric API, sem erro de mixin no log, só com a checagem do LWJGL desligada pela
  propriedade dele (`sodium.checks.issue2561`): o dev roda o LWJGL 3.3.2 que o Loom põe quando o Gradle roda no Java 25, e sem ela o Sodium
  abre uma janela modal na área de trabalho e fecha o jogo (aconteceu na 1ª rodada, 20/11/2026 16:54). O jogador, no launcher, tem o
  LWJGL 3.3.1 e não vê a janela.
- **O FPS** (as 3 cenas da E1, 60 s, a 680M na tela cheia de 1.920 × 1.200, 12 chunks, a máquina sozinha), contra o jogo sem nada da
  mesma noite: o ermo 685 FPS no livre (+29%); a avenida da metrópole com veículos ao meio-dia **265 FPS no livre (+287%)**, e o jogador
  (o VSync, a tela de 60 Hz) vê 59,8 em vez de 45,3, com o 1% mais lento de 21 para 36 FPS; a mesma avenida à meia-noite com a tempestade,
  262 (+276%) e 59,9 em vez de 44,5.
- **A noite igual:** a mesma rua à meia-noite no brilho padrão, a luma média +0,9% contra sem nada.
- As regressões (a luz da via, os translúcidos, a neblina, a areia, o céu, o tremor, as águas, os carros): o doc 24 da G0.

## Por que está no pack

O pedido 4 do dono, os gráficos configuráveis "do mais realista ao mais básico" ([[../design/03-alpha-jogavel]], [[pedido-alpha-jogavel]]):
o Sodium é o degrau Mínimo do menu "Qualidade gráfica" (a G3, sem shader) e o que o Iris 1.7.6 pede para rodar (o Iris declara o Sodium
0.5.x). O sim do dono aos downloads (a Q1) veio em 20/11/2026, ~14:30. Ver o [[iris]].
