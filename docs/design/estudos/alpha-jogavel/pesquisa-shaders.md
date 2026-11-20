# Pesquisa: os gráficos da Alpha — o Sodium, o Iris, os shaders que podemos modificar, os perfis e o menu de qualidade

atualizado: 19/11/2026
cobre: o Sodium, o Iris e o Indium para o 1.20.1 (versões, IDs da CurseForge, licenças, conflitos com os nossos mixins de neblina e céu), as licenças dos pacotes de shader para um fork "Devils Den Shaders", os perfis e a entrega no modpack, a API do Iris e o menu "Qualidade gráfica" com os presets

O pesquisador "gráficos" da frota de planejamento da Alpha (19/11/2026), atendendo o 4º pedido de
`docs/design/03-alpha-jogavel.md` (os shaders com a qualidade configurável "do mais realista ao mais básico").
Só leitura no projeto; nada foi compilado, aberto no jogo ou baixado. **FATO** = lido no código do projeto, no código do jogo
(`python lab/fonte_mc.py`, nomes Mojmap, as linhas são as do código decompilado que o script imprime), no código-fonte de terceiros ou
na página citada; **PROPOSTA** = ideia minha; **não confirmado** = não achei fonte. Os textos de licença estão **parafraseados** (com o
número da cláusula e a URL); o texto integral fica na URL.

## 0. O resumo

1. **FATO:** a pilha de shaders do Fabric 1.20.1 é **Sodium 0.5.13 + Iris 1.7.6** (as mais novas para o 1.20.1, ambas de
   03/03/2025; os dois declaram quebrar o OptiFabric). O Iris declara que depende do Sodium 0.5.x. Os dois estão na CurseForge: Sodium projeto 394468, arquivo 6260639; Iris
   projeto 455508, arquivo 6258195.
2. **FATO:** nenhum mod nosso usa a Fabric Rendering API; **o Indium não entra** (ele só serve a mods como o Continuity).
3. **FATO:** os nossos 3 mixins de cliente (neblina, céu fechado, tremor) são `@Inject` e não colidem com os `@Redirect` do Sodium nem
   com os mixins do Iris. Mas, **com um pacote de shader ligado, a neblina da manhã, as tempestades e o céu fechado só aparecem se o
   pacote ler os uniforms `fogStart`/`fogEnd`/`fogColor`/`skyColor`**, e o Iris desliga o corte por neblina do Sodium. Nos dois
   pacotes em que conferi (Complementary e Super Duper Vanilla) nenhuma opção usa a neblina do jogo; nos outros, não confirmado.
4. **PREVISÃO pelo código (não medida): com um pacote que desenha a sombra dos block entities, a `GuardaDoQuadro` deixa os aviões, as
   cancelas e os fios INVISÍVEIS na imagem principal** (só a sombra aparece). O conserto é de uma linha com a API pública do Iris.
5. **FATO (licenças):** o **Photon era MIT até o commit `b7a37418` (08/01/2025)** e mudou para uma licença própria em `2f54e66b`
   (10/01/2025); o **MakeUp Ultra Fast é LGPL-3.0**; o **Miniature é MIT**; o **Noble é GPL-3.0**; o **Super Duper Vanilla** deixa
   publicar a versão modificada e pôr no modpack, com condições; o **Complementary** deixa a versão modificada só com condições duras
   (uma delas: código novo **escrito por humano**) e só entra em modpack pelo sistema da CurseForge/Modrinth; **BSL, Solas, Sildur's,
   Nostalgia e Bliss** pedem permissão do autor para modificar e redistribuir.
6. **PROPOSTA:** o "Devils Den Shaders" nasce do **Photon no commit `b7a37418` (MIT)**: 4 perfis do pacote (Baixo, Médio, Alto, Ultra)
   mais o **Mínimo sem shader**; o menu "Qualidade gráfica" é um mod de cliente nosso que mexe nas opções do jogo, do Sodium e do Iris.
7. **FATO que vira regra (PROPOSTA):** a **distância de simulação decide onde as criaturas nascem** (o nascimento natural só roda nos
   chunks que tiquetam) e o servidor integrado copia a opção do cliente: o preset **não pode mexer nela**, nem na distância das entidades.
8. **Não medido:** o FPS na Radeon 680M do dono. Não há medida confiável na web; o FPS dos veículos nunca foi medido nem sem shader.

## 1. O que o projeto tem hoje (FATO)

- **O pack:** o `manifest.json` só referencia o Fabric API (projeto 306612, arquivo 9295874) — `lab/monta_modpack.py:30`; os 6 mods
  próprios viajam em `overrides/mods` (`docs/curseforge/01-o-pacote.md`). **Não há Sodium, Iris nem shader.**
- **A máquina do dono:** notebook, Ryzen 7 7735HS (8 núcleos), Radeon 680M integrada, 23 GB, sem placa dedicada
  (`docs/video/trailer-03-fora-das-cidades.md:105`).
- **Os mixins de renderização** (só a Atmosfera; `mods/atmosfera/src/client/resources/devilsden_atmosfera.client.mixins.json:5-9`):
  - `NeblinaMixin`: `@Inject` no RETURN de `FogRenderer.setupFog` (troca o começo e o fim pelo `RenderSystem.setShaderFogStart/End`) e no
    RETURN de `FogRenderer.setupColor` (troca `fogRed/Green/Blue` e o `clearColor`) —
    `mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/mixin/NeblinaMixin.java:35-55`;
  - `CeuNubladoMixin`: `@Inject` no RETURN de `ClientLevel.getSkyColor`, `getCloudColor` e `getSkyDarken` — `CeuNubladoMixin.java:24-50`;
  - `TremorMixin`: `@Inject` no HEAD de `GameRenderer.bobHurt` — `TremorMixin.java:25-37`.
  - Nenhum `@Redirect` nem `@Overwrite` (`"overwrites": {"requireAnnotations": true}` no mesmo json).
- **Sem Fabric Rendering API:** a busca por `FabricBakedModel`, `RendererAccess`, `QuadEmitter`, `MeshBuilder`, `emitBlockQuads` e
  `net.fabricmc.fabric.api.renderer` em `mods/` só acha o comentário que diz justamente "nada de FabricBakedModel, nada de Indium"
  (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/ModelosDosTrilhos.java:61-66`). Os modelos da ferrovia são `BakedModel` do
  jogo, com o mapa de quads em `ConcurrentHashMap` (seguro para as threads de montagem do Sodium) — `ModelosDosTrilhos.java:312-341`.
- **Sem shader próprio (core shader):** zero `ShaderInstance`, `CoreShaderRegistrationCallback` ou `RenderType.create` em `mods/`. Os
  block entities desenham com `RenderType.entityCutoutNoCull` (ex.: `mods/carros/src/client/java/com/devilsden/carros/client/CarroRenderer.java:205`).
  Isto importa porque o Iris não sabe desenhar shader próprio de mod (`docs/usage/incompatible-mods.md` do Iris: o caso do Botania).
- **Os líquidos coloridos** usam `SimpleFluidRenderHandler.coloredWater` (`mods/terra/src/client/java/com/devilsden/terra/client/DevilsDenTerraClient.java:28-31`),
  o caso exato que o changelog do Sodium 0.5.13 diz ter consertado (as cores erradas de fluidos próprios em alguns mods): usar
  **0.5.13, não uma 0.5 mais velha**.
- **Os block entities grandes:** carros até 128 blocos, aviões até 256 (`CarroRenderer.java:56-57`), desenhados um a um a cada quadro, sem
  nível de detalhe; o FPS nunca foi medido (`docs/design/estudos/rota-nova/plano.md:969-972`). Carros, cancelas e fios pedem
  `shouldRenderOffScreen` (`CarroRenderer.java:319`, `CancelaRenderer.java:139`, `FiosRenderer.java:306`) e passam pela `GuardaDoQuadro`
  (seção 2.4).
- **Nenhuma tecla registrada** pelos nossos mods (zero `KeyMapping`/`KeyBindingHelper`): as teclas padrão do Iris (R recarrega, K liga e
  desliga, O abre a escolha do pacote) não colidem com nada nosso.

## 2. (a) O Sodium, o Iris e o Indium para o 1.20.1

### 2.1 As versões, os IDs e as licenças (FATO, conferido em 19/11/2026)

| | Sodium | Iris | Indium |
|---|---|---|---|
| versão mais nova para 1.20.1 | `mc1.20.1-0.5.13-fabric`, 03/03/2025, `sodium-fabric-0.5.13+mc1.20.1.jar` | `1.7.6+1.20.1`, 03/03/2025, `iris-1.7.6+mc1.20.1.jar` | `1.0.36+mc1.20.1`, 25/02/2025, `indium-1.0.36+mc1.20.1.jar` |
| CurseForge: projeto / arquivo | **394468 / 6260639** | **455508 / 6258195** | **459496 / 6237037** (o arquivo vale para 1.20.1, 1.20.5 e 1.20.6) |
| Modrinth | `sodium` (id AANobbMI) | `iris` | `indium` |
| licença | **PolyForm Shield 1.0.0** no ramo `1.20.1/stable-0.5`, de onde sai a 0.5.13 (o `LICENSE.md` do ramo e a página da CurseForge); o ramo `1.20.1/stable` antigo (0.5.8) era **LGPLv3** | **LGPL-3.0-only** (`fabric.mod.json` do ramo 1.20.1; a CurseForge diz LGPLv3) | **Apache-2.0** |
| depende de | minecraft 1.20.1, loader ≥ 0.12.0, `fabric-rendering-data-attachment-v1`, `fabric-rendering-fluids-v1` | loader ≥ 0.12.3, minecraft 1.20.1, **sodium 0.5.x** | Sodium 0.5 |
| lado | só cliente | só cliente | só cliente |

- O changelog do Sodium 0.5.13 exige **Iris ≥ 1.7.6** e **Indium ≥ 1.0.36**. O Iris 1.7.6 foi compilado contra o Sodium
  `mc1.20.1-0.5.12-beta.2-fabric` (`build.gradle.kts` do ramo 1.20.1 do Iris); o changelog dele diz que traz consertos do Iris 1.8 e a
  compatibilidade com o Sodium 0.5.12.
- O nosso build usa Fabric API 0.92.12 e Loader 0.19.5 (`docs/arquitetura/04-os-mods-do-pack.md`): atende o que os dois pedem (o Sodium
  0.5.13 foi compilado com Fabric API 0.92.3 e Loader 0.16.10).
- **A licença na prática:** referenciados pelo `manifest.json`, quem baixa é o app da CurseForge; nós não redistribuímos nada (a regra da
  CurseForge: mod que está na CurseForge entra pelo manifest). O PolyForm Shield proíbe produto que **concorra** com o Sodium; um modpack
  não concorre. **PROPOSTA:** nunca pôr o jar do Sodium nem do Iris em `overrides/`.

### 2.2 O Indium: quem precisa (FATO)

- O Sodium 0.5 declara `"fabric-renderer-api-v1:contains_renderer": true` no `fabric.mod.json`, a chave que desliga o Indigo, o
  renderizador da Fabric API (`net/fabricmc/fabric/impl/client/indigo/IndigoMixinConfigPlugin.java:32` da Fabric API 0.92.12, pelo
  `lab/fonte_mc.py`), mas **não implementa** a Fabric Rendering API; o Indium a devolve. Pela página do Indium, todo mod que usa a Fabric
  Rendering API precisa dele junto do Sodium; os exemplos citados: Campanion, Bits and Chisels, LambdaBetterGrass, **Continuity** e
  Packages. A partir do Sodium 0.6 o Indium deixou de ser preciso e passou a ser incompatível, mas **não existe Sodium 0.6 para o 1.20.1**.
- **Os nossos mods não usam a API** (seção 1) → **o Indium não entra**. Ele só volta se o pack ganhar um mod como o Continuity (texturas
  conectadas).

### 2.3 Os nossos mixins diante do Sodium e do Iris (FATO, salvo o marcado)

| nosso mixin (alvo, tipo) | Sodium 0.5.13 | Iris 1.7.6 | com um pacote de shader ligado |
|---|---|---|---|
| `NeblinaMixin` → `FogRenderer.setupFog` (`@Inject` RETURN) | nenhum mixin no `setupFog` entre os 3 mixins de céu lidos (a pasta `features/render/world/sky`). O **corte por neblina** (`useFogOcclusion`, ligado por padrão) lê `RenderSystem.getShaderFogEnd()` e, com a neblina opaca, corta as seções além do fim + 0,5 bloco (`RenderSectionManager.getEffectiveRenderDistance`): a nossa neblina curta **vira ganho de FPS**, sem mudar a imagem | `MixinFogRenderer`: `@Inject` HEAD do `setupFog` (só a densidade da neblina da água) | o Iris **desliga o corte por neblina do Sodium enquanto há pacote** (o próprio javadoc: o shader pode não desenhar neblina); `fogStart`/`fogEnd` viram uniforms lidos do `RenderSystem` — **o pacote decide se usa** |
| `NeblinaMixin` → `FogRenderer.setupColor` (`@Inject` RETURN) | `@Redirect` da chamada `CubicSampler.sampleColor` **dentro** do método (outro ponto: compatível) | `@Inject` TAIL copia `fogRed/Green/Blue` para o estado capturado; a ordem entre o nosso RETURN e o TAIL dele **não é definida** (os dois com a prioridade padrão) | o uniform `fogColor` vem do `RenderSystem.getShaderFogColor()`, que já leva a nossa cor; só o valor capturado pelo Iris pode sair sem ela (efeito pequeno, **não medido**) |
| `CeuNubladoMixin` → `ClientLevel.getSkyColor`, `getCloudColor`, `getSkyDarken` (`@Inject` RETURN) | `@Redirect` do `CubicSampler.sampleColor` **dentro** do `getSkyColor` (compatível) | nenhum mixin nesses métodos | o uniform `skyColor` é `level.getSkyColor(...)`, então **leva o céu fechado**; as nuvens e o "dia mais escuro" (o `getSkyDarken` mexe no lightmap) dependem do pacote; o Iris ainda pode sobrepor a opção de nuvens quando o pacote manda (`MixinOptions_CloudsOverride`) |
| `TremorMixin` → `GameRenderer.bobHurt` (`@Inject` HEAD) | nada | `MixinModelViewBobbing`: com pacote ligado, troca o `PoseStack` do `bobHurt` para a model-view, **sem cancelar a chamada** | o tremor continua, aplicado na model-view em vez da projeção (**não medido**) |

- O mixin de céu do Sodium só cancela o céu com a câmera **debaixo d'água** (`WorldRendererMixin` do ramo `1.20.1/stable-0.5`).
- O Iris desliga o gráfico **Fabuloso** enquanto os shaders estão ligados (`MixinDisableFabulousGraphics`: volta para Fancy).
- **Conclusão:** pela construção (os nossos `@Inject` e os `@Redirect` deles em pontos diferentes), **não se espera crash na abertura**.
  O que muda é a **imagem com shader**: sem o fork ler os uniforms, a Atmosfera some debaixo do pacote. Isto só se confirma no jogo.

### 2.4 O achado grave: a guarda do quadro e a sombra dos block entities (FATO no código; o efeito é PREVISÃO não medida)

- **A guarda:** `WorldRenderEvents.START` limpa a lista e anula o frustum; `AFTER_SETUP` guarda o frustum; `desenhar()` deixa desenhar uma
  vez por quadro e, com frustum nulo, **sempre deixa** (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/GuardaDoQuadro.java:39-53`).
  O próprio javadoc avisa do risco com "um mod de sombras" (comentário em `GuardaDoQuadro.java:22-23` e `CarroRenderer.java:48`).
- **A ordem do quadro no 1.20.1:** o `START` dispara no HEAD do `renderLevel`; o `AFTER_SETUP`, no RETURN do `setupRender` (Fabric API
  0.92.12, `net/fabricmc/fabric/mixin/client/rendering/WorldRendererMixin.java:62-72` pelo `lab/fonte_mc.py`). No `renderLevel`, o
  `renderSky` vem **antes** do `setupRender` (`net/minecraft/client/renderer/LevelRenderer.java:1132` e `:1136`) e os block entities
  bem depois (`:1205`).
- **O Iris:** a passada de sombra roda **logo antes da chamada do `renderSky`** (`MixinLevelRenderer` do ramo 1.20.1) e desenha os
  block entities pelo `BlockEntityRenderDispatcher.render` (`ShadowRenderer.renderBlockEntities`), o que chama o nosso renderer. A
  diretiva `shadowBlockEntities` vale **true** por padrão (`PackShadowDirectives`).
- **A consequência (PREVISÃO):** na passada de sombra o frustum ainda é nulo → `desenhar()` aceita e marca o avião, a cancela e o fio →
  na passada principal `desenhar()` recusa → **eles somem da imagem e só a sombra fica.** Vale para todo pacote com sombra e
  `shadowBlockEntities` ligada (o MakeUp com sombra, o Photon no Ultra, o Complementary conforme a opção `ENTITY_SHADOW`).
- **O conserto (PROPOSTA, uma linha):** em `GuardaDoQuadro.desenhar`, se o Iris estiver carregado e
  `IrisApi.getInstance().isRenderingShadowPass()` for verdadeiro, **não marcar** (ou não desenhar na sombra, que é mais barato). E, no
  fork, `shadowBlockEntities=false` em todos os perfis (a sombra dos veículos dobraria o custo do desenho, que já é o gargalo).

### 2.5 Outros conflitos declarados (FATO)

- **O Sodium 0.5.13 quebra** (`breaks` do `fabric.mod.json`): `optifabric`, `canvas`, `iris < 1.7.6`, `indium < 1.0.36`,
  `sodium-extra < 0.5.4`, `reeses-sodium-options < 1.7.1`, `immersive_portals <= 5.1.3`, `bobby < 5.0.1` e outros (lista na URL).
- **O Iris 1.7.6 quebra:** `iris-explorer`, `batchedentityrendering`, `canvas`, `optifabric`, `distanthorizons <= 2.0.1`,
  `immersive_portals <= 1.4.2`, `physicsmod <= 3.0.13` e outros.
- **O Sodium Extra mexe na neblina:** `@Inject` no TAIL do `setupFog` (Yarn `applyFog`) que reescreve o começo e o fim, e uma opção que
  deixa a neblina transparente (ramo `1.20.1/stable`, `MixinBackgroundRenderer`). Com ele, o jogador **desliga a neblina do terror** e a
  ordem contra o nosso RETURN fica indefinida. **PROPOSTA:** não pôr o Sodium Extra no pack.
- **O Iris documenta** como incompatíveis o Botania (shader próprio), o CC: Tweaked (já contornado), o Colored Lights, o Immersive Portals
  (água) e o freecam do Tweakeroo (`docs/usage/incompatible-mods.md`). Nenhum é nosso.

## 3. (b) Os pacotes de shader: o que a licença deixa modificar e redistribuir

### 3.1 A tabela (FATO; paráfrase das cláusulas)

| pacote | licença lida | modificar e publicar o modificado | no modpack | serve de base para o fork? |
|---|---|---|---|---|
| **Photon** (SixthSurge) — atual | "Photon Shaders License Agreement", © 2021-2025 | modificar: só uso pessoal; redistribuir partes modificadas ou não: sim, **exceto** em plataforma que paga criador (o texto cita Modrinth e CurseForge) sem permissão escrita, e sem cobrar | **sim**, como parte de modpack (até comercial), com a licença junto | só com permissão escrita para a CurseForge |
| **Photon até o commit `b7a37418` (08/01/2025)** | **MIT** (o `LICENSE` em `aa9627d3`, 02/03/2023, e em `b7a37418`); trocado em `2f54e66b` (10/01/2025) | **livre**, mantendo o aviso de copyright e a licença MIT | **livre** | **SIM — a recomendada** (seção 4) |
| **MakeUp Ultra Fast** (XavierFST / javiergcim) | **LGPL-3.0** (GitHub), LGPL-3.0-or-later (Modrinth), LGPLv3 (CurseForge 431203) | sim; o arquivo modificado continua LGPL; a página pede crédito | sim | sim (forte no fraco, fraco no realista) |
| **Miniature Shader** (mateuskreuch) | **MIT** (GitHub e Modrinth) | livre | livre | sim, mas o estilo é "maquete", não realista |
| **Noble** (BelmuTM) | **GPL-3.0** (GitHub `NobleRT`; Modrinth GPL-3.0-only) | sim; o fork inteiro fica GPL-3.0 | sim | sim, mas pesado (pede GTX 950 / R7 370 ou melhor) |
| **Super Duper Vanilla** (Eldeston) | "FlameRender (C) Studios License" 1.6 (08/11/2024), © 2023 Eldeston | **sim** (§1.4): mesma licença, cópia da licença e do copyright, crédito na descrição, nome **sem** "Super Duper Vanilla"; e "modificado" exige ser **visual e funcionalmente diferente** — mudar só valores não conta (§0.6); os termos podem mudar a qualquer hora (§3.3) | **sim** (§1.3): cópia da licença e crédito na descrição do modpack | sim (tem exatamente 5 perfis: POTATO, LOW, MEDIUM, HIGH, ULTRA) |
| **Complementary Reimagined / Unbound** (EminGT) | "Complementary License Agreement 1.8" (`License.txt` do repositório Reimagined; a CurseForge mostra "Custom License" nos dois, projetos 627557 e 385587) | **sim, com condições (§1.3)**: crédito e link ao site oficial; o arquivo da licença intacto dentro; nome sem "Complementary" e com pelo menos 3 letras de diferença; **visivelmente diferente** em várias cenas comuns, inclusive o dia na superfície; nenhum outro termo de licença; **código novo significativo escrito por humano** (§1.3f) | **só o original sem mudança nenhuma (§1.2c), só pelo sistema da CurseForge/Modrinth, nunca como arquivo enviado (§1.2d)**, com crédito se vier ligado por padrão (§1.2a) | **não recomendado** (a §1.3f com código escrito por agente de IA é risco; a §1.2d impede o `overrides/`; a §2.1 proíbe usar material feito com o pacote para treinar IA) |
| **BSL** (Capt Tatsu) | All Rights Reserved (CurseForge 322506) | só uso pessoal; publicar versão "muito modificada" **só com permissão**; não renomear | redistribuir **só com permissão** | não (pedir permissão) |
| **Solas** (Septonious) | "Terms and Conditions", All Rights Reserved salvo o escrito | modificação privada livre; **pública só com permissão explícita**, mesma licença, crédito, trabalho original relevante | não fala de modpack; só links oficiais, nada de cópia hospedada | não |
| **Bliss** (X0nk) | o `LICENSE.md` é só "© 2020 Chocapic13, todos os direitos reservados"; a descrição diz "edição do Chocapic v9" | nenhuma permissão escrita | nenhuma | não (pedir a X0nk e seguir as regras do Chocapic13) |
| **Chocapic13** | CurseForge 367167, All Rights Reserved; as regras de edição só numa **cópia de terceiros** (fonte secundária, **não confirmado**) | edição permitida com nome "(Chocapic13' Shaders edit)", crédito, as mesmas regras, sem link monetizado, base ≥ V4; mais que isso, permissão escrita | — | não |
| **Sildur's Vibrant / Enhanced Default** | All Rights Reserved (CurseForge 544096) | **proibido** editar, copiar código ou redistribuir com outro nome | **sim sem pedir**, se o modpack estiver na CurseForge/Modrinth e usar o sistema da plataforma; **nunca** o zip dentro do pacote | não (só referência) |
| **Nostalgia** (RRe36) | Modrinth: All Rights Reserved; CurseForge 326302: "Custom License" (a página da licença deu 404) | não | não confirmado | não |

### 3.2 Os perfis de cada base (FATO, lido no `shaders.properties`)

| pacote | perfis (`profile.*`) | a sombra dos block entities | neblina do jogo (`fogStart`/`fogEnd`) | Iris 1.7 |
|---|---|---|---|---|
| Photon `b7a37418` | low, medium, high, ultra | `BLOCK_ENTITY_SHADOWS` só no ultra (senão `shadowBlockEntities = false`) | não confirmado no GLSL | comentário de conserto para o Iris 1.7; `iris.features.optional` (nada obrigatório); o README cita Iris 1.5+ e um **upscaling temporal para máquina fraca** (desligado por padrão) |
| MakeUp UF | no_effects, shadowless_low, shadowless_medium, shadowless_high, low, medium, high, extremeplus | sem a diretiva (padrão do Iris: liga) | não confirmado | — |
| Super Duper Vanilla 1.3.8 | POTATO, LOW, MEDIUM, HIGH, ULTRA (encadeados) | desliga sem `BLOCK_ENTITY_SHADOWS` | **não**: neblina própria por densidade | a 1.3.8 (08/07/2025) cobre 1.18.2–1.21.8 |
| Complementary r5.10 (18/11/2026) | POTATO, VERYLOW, LOW, MEDIUM, HIGH, VERYHIGH, ULTRA, COMPLEMENTARY | conforme `ENTITY_SHADOW` | **nenhuma opção** de neblina do jogo | detecta o Iris 1.7+; recursos só opcionais |
| Noble | POTATO, LIGHT, MEDIUM, HIGH, ULTRA (com `RENDER_SCALE_OPTION` 75–100) | sem a diretiva | não confirmado | — |
| Miniature | LOWEST, LOW, NORMAL, HIGH | depende de `SHADOW_ENTITY` | não confirmado | — |

### 3.3 Outros pacotes abertos que rodam no fraco e chegam ao alto (FATO como declarado no Modrinth; os arquivos `LICENSE` não lidos)

Busca no Modrinth por shaders de código aberto com 1.20.1 (316 resultados), as categorias de desempenho declaradas pelo autor:

| pacote | licença | desempenho declarado | nota |
|---|---|---|---|
| Forget-Me-Not | LGPL-3.0-only | low, medium, high | |
| 2KS | GPL-3.0-only | potato a high | |
| Muuf A.G.I | GPL-3.0-or-later | low a high | |
| Aurora Fantasy | LGPL-3.0-or-later | low, high | estilo fantasia |
| Sundial Lite | GPL-3.0-or-later | medium | |
| Escheridia | GPL-3.0-only | medium | |
| TrueLightFX | MIT | medium, high | |
| Velocity | MIT | potato, medium, high | |
| Steadfast (coderbot, o autor do Iris) | GPL-3.0-only | potato, low | |
| KUDA (2026) | BSD-3-Clause | medium | **origem não confirmada**: o README diz "inspirado" no KUDA do DeDelner, sem falar de permissão |
| Lethal Shaders | GPL-3.0-or-later | potato, low | ideia de terror |
| HyShaders – Horror Edition | MIT | low | ideia de terror |
| Flashlight Shader (Silvager) / Flashlight Shader (GN) | MIT / Apache-2.0 | potato | **o efeito de lanterna**: código que dá para estudar e aproveitar com crédito |
| Spooklementary | licença Complementary | — | edição de terror do Complementary: só inspiração (mesma CLA) |

### 3.4 A Radeon 680M (não medido)

Não achei medida confiável de shader nessa placa: a busca trouxe só um vídeo curto sem números legíveis, um relato de fórum (Sildur's no
Ryzen 9 6900HX) e páginas de estimativa geradas. **PROPOSTA:** medir no PC do dono, sozinho (a regra da máquina só para a medida), cada
preset em três cenas fixas (o ermo ao meio-dia, a metrópole com veículos, a noite com tempestade), o FPS médio e o 1% baixo.

## 4. A base do "Devils Den Shaders" (PROPOSTA)

### 4.1 A escolha

- **Base: o Photon no commit `b7a37418`** (o último em que o `LICENSE` lido é MIT; nada a partir de `2f54e66b`, que já é da licença nova).
  - **Por quê:** MIT (o mais livre: entra no `overrides/` e passa na regra da CurseForge de "MIT/GPL ou equivalente"); visual
    realista e "focado no jogo"; 4 perfis prontos; a sombra dos block entities já desligada fora do Ultra; upscaling temporal para
    máquina fraca; compatível com o Iris 1.7 pelo próprio comentário.
  - **Cuidados:** nunca puxar commits do Photon depois de `2f54e66b` (só os nossos); manter o `LICENSE` MIT original
    ("Copyright © 2025 Benjamin Stott") dentro do zip; o README credita "o método de viés da sombra" ao Complementary — conferir que é
    reimplementação e não código copiado (**não confirmado**); o nome é nosso, com crédito ao Photon na página.
- **Plano B (se o Photon pesar demais na 680M no perfil Baixo):** o **MakeUp UF (LGPL-3.0)** para Baixo e Médio, com o Photon para Alto e
  Ultra — dois pacotes, ou um só fork com o núcleo do MakeUp. Mais trabalho; só se a medida pedir.
- **Plano C:** o **Super Duper Vanilla** (os 5 perfis batem com os 5 presets), aceitando a licença FlameRender (o fork fica sob ela, com a
  exigência de ser visual e funcionalmente diferente).
- **Fora:** Complementary (as condições da §1.3, a §1.3f de código escrito por humano e a §1.2d que impede o envio direto), BSL, Solas,
  Sildur's, Nostalgia e Bliss (sem permissão do autor).

### 4.2 O que o fork precisa ter para o Devils Den (PROPOSTA)

1. **A Atmosfera debaixo do shader:** quando `fogEnd` for bem menor que `far` (o alcance), aplicar a neblina linear do jogo com
   `fogStart`, `fogEnd` e `fogColor` por cima da neblina do pacote. Assim a neblina da manhã, as tempestades de areia e de poeira, a
   erupção e o "limpo dentro, tempestade fora" (o começo da neblina na janela) seguem iguais, sem API nova. Usar `skyColor` para o céu
   fechado dos raios secos.
2. **A noite do terror:** a lua fraca e o mínimo de luz do céu bem baixo à noite (a medir com o dono: escuro demais vira injogável); a luz
   da mão pelo `heldBlockLightValue` e o `heldItemId` (a lanterna e a tocha contam como defesa na lore). Estudar o efeito de lanterna dos
   pacotes Flashlight (MIT e Apache-2.0).
3. **O pós-apocalipse:** a correção de cor dessaturada e quente de cinza e poeira, a névoa de cinza no horizonte, a chuva ácida com a
   textura verde-amarelada que já existe (`assets/minecraft/textures/environment/rain.png` da Atmosfera).
4. **Os nossos blocos e criaturas:** um `block.properties` gerado por um script do `lab/` a partir dos registros dos mods (o metal reflete,
   o vidro sujo e quebrado é vidro, as luzes brilham, as águas contaminada e radioativa contam como água) — o formato aceita bloco de mod
   (`namespace:nome`) e estado (`nome:prop=valor`); um `entity.properties` para a criatura da noite (o uniform `entityId`); um
   `item.properties` para a lanterna e a tocha. Sem isso, os nossos blocos saem como material genérico.
5. **O custo:** `shadowBlockEntities=false` em todos os perfis; sem programas do Nether (o Nether está desligado no pack).
6. **Os perfis em português:** `profile.BAIXO`, `profile.MEDIO`, `profile.ALTO`, `profile.ULTRA` e `shaders/lang/pt_br.lang` (`profile.BAIXO=Baixo`).
7. **O crédito:** o `LICENSE` do Photon, um `CREDITOS.txt` com o commit de origem e a página do modpack citando o Photon.

### 4.3 O caminho mais rápido (PROPOSTA, em ordem)

| passo | o quê | pronto quando |
|---|---|---|
| G0 | Sodium 0.5.13 + Iris 1.7.6 no `manifest` e no jogo de teste (`modLocalRuntime` no `mods/dev/build.gradle`, atrás de uma chave); o conserto da `GuardaDoQuadro` | o log abre sem erro; neblina, céu fechado, tremor e veículos iguais **sem** shader; FPS medido na vitrine dos veículos |
| G1 | o fork cru do Photon `b7a37418` como pasta no `shaderpacks/` do jogo de teste (o Iris aceita pasta; tecla R recarrega), renomeado, com `shadowBlockEntities=false` | abre nos 4 perfis; aviões, cancelas e fios visíveis com sombra ligada |
| G2 | a Atmosfera e a noite no GLSL (4.2, itens 1 a 3) | fotos antes/depois: manhã, tempestade, dentro de casa, noite |
| G3 | o `block.properties` gerado, o `entity.properties`, o `item.properties` | o metal, o vidro e as luzes nas fotos |
| G4 | o mod do menu "Qualidade gráfica" (seção 6) e a distância dos veículos por preset | os 5 presets aplicam sem reiniciar; FPS de cada um medido na 680M |
| G5 | a entrega: o zip do fork, as configurações padrão, os créditos, o `lab/monta_modpack.py` | o pacote novo testado numa instância da CurseForge |

## 5. (c) Os perfis e a entrega no modpack

### 5.1 O perfil no `shaders.properties` e como o Iris mostra (FATO)

- **A sintaxe** (documentação de shaders do OptiFine, que o Iris segue): `profile.NOME=<lista>`, e a lista aceita `OPCAO:valor` ou
  `OPCAO=valor`, `OPCAO` (liga), `!OPCAO` (desliga), `profile.OUTRO` (copia outro perfil) e `!program.nome` (desliga um programa, com a
  dimensão no nome, ex.: `world-1/gbuffers_water`). O perfil atual é **detectado** pelos valores; se nenhum bater, vira "Custom". O botão
  aparece onde o `screen=` tiver `<profile>`; o nome e a dica traduzem no `shaders/lang/*.lang` (`profile.LOW=Low`, `profile.LOW.comment=...`).
- **No Iris 1.7.6:** o `ShaderProperties` lê toda chave `profile.*` do arquivo original (antes do pré-processador) numa lista ordenada.
  O `ProfileElementWidget` mostra o rótulo `options.iris.profile` com o nome do perfil (traduzido por `profile.<nome>`) ou "Custom" em
  **amarelo** (`options.iris.profile.custom`) quando os valores pendentes não batem com nenhum; avançar e voltar chamam
  `Iris.queueShaderPackOptionsFromProfile(perfil)`, que só **enfileira** os valores para o próximo carregamento (o "Apply" da tela recarrega).
- Os pacotes lidos põem `<profile>` na tela principal (Photon, Complementary, MakeUp, Miniature).

### 5.2 Os arquivos do Iris (FATO, código do ramo 1.20.1)

- **`config/iris.properties`** (`FabricLoader.getConfigDir().resolve("iris.properties")`), lido e escrito pelo `IrisConfig`:

| chave | padrão se faltar | nota |
|---|---|---|
| `shaderPack` | nenhum pacote | o nome do arquivo ou da pasta dentro de `shaderpacks/`; vazio ou `(internal)` = nenhum |
| `enableShaders` | **true** (só `false` desliga) | |
| `maxShadowRenderDistance` | 32 | a opção "Max Shadow Distance" do Iris |
| `disableUpdateMessage` | false | |
| `enableDebugOptions` | false | |
| `colorSpace` | SRGB | |

- **`shaderpacks/<nome>.txt`**: o Iris monta `getShaderpacksDirectory().resolve(nome + ".txt")` — para `DevilsDenShaders.zip` o arquivo é
  **`DevilsDenShaders.zip.txt`**. Antes de carregar, lê esse arquivo (formato `Properties`), junta por cima a fila de opções enfileiradas e
  limpa a fila; depois de carregar, regrava os valores em uso (e apaga o arquivo se não sobrar nenhum).
- **Pacote que sumiu:** se o `shaderPack` aponta para um zip que não existe, o Iris registra o erro, **desliga os shaders e cai no jogo sem
  shader** (sem aviso na tela). Ver o risco da troca de nome na 5.3.
- O Iris aceita **pasta** além de zip (a pasta precisa de uma subpasta `shaders`) — bom para o desenvolvimento (G1).

### 5.3 Como o modpack entrega o pacote e o padrão

- **FATO (a CurseForge, artigo de 22/06/2025):** o zip tem o `manifest.json` e a pasta `overrides`; em `overrides` vão a `config` e
  "qualquer outra pasta que o pack precise". Mod de fora da CurseForge só entra em `overrides/mods` se estiver na lista aprovada, com
  licença MIT/GPL ou equivalente, sem exigência além do crédito, e **permissão pessoal não vale**. O artigo **não fala de shader**.
- **FATO (comunidade, não oficial):** um instalador de terceiros relata que o app da CurseForge roteia os arquivos do `manifest` pela
  classe do projeto (shader = classe 6552) para `shaderpacks/`; o Prism Launcher ainda exporta shader como `overrides` (issue aberta).
- **Os dois caminhos para o fork (PROPOSTA):**
  1. **`overrides/shaderpacks/DevilsDenShaders.zip`** — o mais rápido; com base MIT, cabe na regra de licença acima (o risco é a moderação
     tratar shader como mod de terceiro; **não confirmado**).
  2. **Um projeto próprio na CurseForge (categoria Shaders)**, referenciado no `manifest` pelo projeto e arquivo — o caminho mais limpo
     para a moderação, e o **único** se a base fosse o Complementary (§1.2d). Precisa da conta e do sim do dono (a regra do projeto: o envio
     à CurseForge só sai com ele).
- **O padrão sem atropelar o jogador (PROPOSTA):** o mod **YOSBR** ("Your Options Shall Be Respected", LGPL-3.0-only, 1.20.1 Fabric,
  só cliente) copia `config/yosbr/options.txt` para `options.txt` e `config/yosbr/config/<arq>` para `config/<arq>` **só se o destino não
  existir** (FATO pela página). Então: `config/yosbr/config/iris.properties` com `shaderPack=DevilsDenShaders.zip`, `enableShaders=true`
  ou `false` conforme o padrão escolhido, `disableUpdateMessage=true`; e `config/yosbr/options.txt` com as opções do preset padrão. Para o
  `shaderpacks/DevilsDenShaders.zip.txt`, o YOSBR não cita a pasta (**não confirmado**): o nosso mod escreve na primeira abertura.
  O comportamento do app da CurseForge ao **atualizar** o pack sobre arquivos de `overrides` que o jogador mudou não foi confirmado.
- **O nome do zip fixo (PROPOSTA):** sempre `DevilsDenShaders.zip`, sem versão no nome. Se o nome mudar numa versão nova e o
  `iris.properties` antigo ficar (o YOSBR não regrava), o Iris cai sem shader em silêncio (5.2). Reforço: o nosso mod confere na abertura
  se o pacote configurado existe e, se não, aponta para o nosso.
- **O `lab/monta_modpack.py` (PROPOSTA):** acrescentar ao `files` do `manifest` (`lab/monta_modpack.py:30`) o Sodium (394468/6260639) e o
  Iris (455508/6258195), e ao zip `overrides/shaderpacks/` e `overrides/config/yosbr/`; o `modlist.html` e a página da CurseForge passam a
  creditar o Photon (MIT).

## 6. (d) A API do Iris e o menu "Qualidade gráfica"

### 6.1 A API pública do Iris (`net.irisshaders.iris.api.v0`, FATO no ramo 1.20.1; revisão menor 2)

| método | o que faz |
|---|---|
| `IrisApi.getInstance()` | a instância |
| `isShaderPackInUse()` | true se o pipeline atual não é o do jogo (pacote carregado e compilado) |
| `isRenderingShadowPass()` | true durante a passada de sombra (o conserto da 2.4) |
| `openMainIrisScreenObj(Object pai)` | **cria e devolve** a tela de pacotes (`new ShaderPackScreen(pai)`), **sem abrir**: quem chama faz o `setScreen` |
| `getMainScreenLanguageKey()` | `options.iris.shaderPackSelection` |
| `getConfig()` → `IrisApiConfig` | `areShadersEnabled()`; `setShadersEnabledAndApply(boolean)`, que liga ou desliga, **salva o `iris.properties` e chama `Iris.reload()`** |
| `getSunPathRotation()`, `createTextVertexSink(...)`, `getMinorApiRevision()` | não interessam ao menu |

- **O que a API pública NÃO faz:** trocar o pacote nem o perfil. Para isso, o código interno do Iris 1.7.6 (estável na prática: é a
  última versão para o 1.20.1): `Iris.getIrisConfig().setShaderPackName(String)` + `save()`; `Iris.queueShaderPackOptionsFromProperties(Properties)`
  ou `Iris.queueShaderPackOptionsFromProfile(Profile)`; `Iris.reload()` (lança `IOException`); `Iris.getCurrentPackName()`;
  `Iris.getShaderpacksDirectory()`.
- **O caminho só com API pública (PROPOSTA):** escrever o `shaderpacks/DevilsDenShaders.zip.txt` com os valores do perfil e chamar
  `setShadersEnabledAndApply(true)`, que recarrega e lê o arquivo. Só o nome do pacote exige o código interno (e o `iris.properties`
  de fábrica já resolve isso).
- **Compilar contra o Iris (PROPOSTA; o compilador decide):** o Maven do Modrinth no formato que o próprio Iris usa para o Sodium
  (`maven.modrinth:<projeto>:<versão>`): `modCompileOnly "maven.modrinth:iris:1.7.6+1.20.1"` e `"maven.modrinth:sodium:mc1.20.1-0.5.13-fabric"`,
  com o repositório `https://api.modrinth.com/maven`; toda chamada dentro de uma classe-ponte só tocada quando
  `FabricLoader.getInstance().isModLoaded("iris")` (ou `"sodium"`) for verdadeiro, para o mod abrir sem eles.
- **Custo da troca (não medido):** cada `Iris.reload()` recompila o pacote; o jogo trava alguns segundos. A tela avisa "Aplicando...".

### 6.2 As opções do jogo (`net.minecraft.client.Options`, Mojmap 1.20.1, FATO pelo `lab/fonte_mc.py`)

`Minecraft.getInstance().options`; cada opção é um `OptionInstance<T>` com `get()`/`set(T)`. O `set` só chama o "ao mudar" da opção se o
valor mudou e o jogo está rodando (`OptionInstance.java:142-155`). O MCP `mcmodding` não lista estes acessores sem parâmetro; a fonte do
jogo é a verdade.

| acessor (linha) | tipo | chave no `options.txt` | o que o "ao mudar" já faz |
|---|---|---|---|
| `renderDistance()` (`Options.java:1027-1034`) | Integer 2–32 (16 sem 64 bits/1 GB) | `renderDistance` | `levelRenderer.needsUpdate()` |
| `simulationDistance()` (`:1035-1042`) | Integer 5–32 | `simulationDistance` | nada |
| `graphicsMode()` (`:165-196`) | `GraphicsStatus` FAST/FANCY/FABULOUS | `graphicsMode` | **nada no `set`**: o `allChanged()` só roda pelo botão (`:182-190`) → **chamar `levelRenderer.allChanged()` à mão** |
| `cloudStatus()` (`:130-159`) | `CloudStatus` OFF/FAST/FANCY | `renderClouds` | limpa o alvo das nuvens no Fabuloso |
| `particles()` (`:660-667`) | `ParticleStatus` ALL/DECREASED/MINIMAL | `particles` | nada |
| `entityShadows()` | Boolean | `entityShadows` | nada |
| `ambientOcclusion()` (`:197-199`) | Boolean | `ao` | `allChanged()` sozinho |
| `biomeBlendRadius()` | Integer 0–7 | `biomeBlendRadius` | `allChanged()` sozinho (`:359`) |
| `entityDistanceScaling()` | Double | `entityDistanceScaling` | — |
| `mipmapLevels()` | Integer | `mipmapLevels` | o jogo só aplica ao sair da tela de vídeo (`updateMaxMipLevel` + `delayTextureReload`, `VideoSettingsScreen.java:119-124`) → **o preset não mexe** |
| `framerateLimit()`, `enableVsync()` | | `maxFps`, `enableVsync` | aplicam na janela |

- Gravar: `options.save()` (`Options.java:1310`).
- **O servidor integrado copia a opção do cliente a cada tique:** `renderDistance` e `simulationDistance` (`IntegratedServer.java:96-105`).
- **O nascimento das criaturas depende da simulação:** `ServerLevel.isNaturalSpawningAllowed(ChunkPos)` é `entityManager.canPositionTick(...)`,
  isto é, só nos chunks que tiquetam (`ServerLevel.java:1543-1545`, `PersistentEntitySectionManager.java:297-299`), e o raio que tiqueta é a
  distância de simulação. Mudar a simulação por preset **muda o terror** (onde e quanto a criatura nasce e anda) — ver a regra na 6.5.

### 6.3 As opções do Sodium (FATO, ramo `1.20.1/stable-0.5`; código interno, sem API estável)

- `me.jellysquid.mods.sodium.client.SodiumClientMod.options()` devolve `me.jellysquid.mods.sodium.client.gui.SodiumGameOptions`, com
  campos públicos: `quality.weatherQuality` e `quality.leavesQuality` (enum `GraphicsQuality`: DEFAULT/FANCY/FAST), `quality.enableVignette`;
  `performance.chunkBuilderThreads`, `alwaysDeferChunkUpdates`, `animateOnlyVisibleTextures`, `useEntityCulling`, `useFogOcclusion`,
  `useBlockFaceCulling`, `useNoErrorGLContext`; `advanced.enableMemoryTracing`, `useAdvancedStagingBuffers`, `cpuRenderAheadLimit`.
  Gravar: `SodiumGameOptions.writeToDisk(SodiumGameOptions)` (lança `IOException`), no arquivo `config/sodium-options.json`.
- O Sodium troca a tela de vídeo do jogo: o botão de vídeo da `OptionsScreen` abre `SodiumOptionsGUI.createScreen(pai)`
  (`OptionsScreenMixin`). O Iris acrescenta coisas às páginas do Sodium (`MixinSodiumGameOptionPages`; conteúdo não lido).

### 6.4 O menu: onde entra e como aplica (PROPOSTA)

- **Um mod de cliente novo**, `devilsden_graficos` (nascido do molde `lab/mod-teste/`), com o Iris e o Sodium como "suggests" no
  `fabric.mod.json` e as pontes isoladas da 6.1.
- **O botão:** `ScreenEvents.AFTER_INIT` da Fabric API (`net/fabricmc/fabric/api/client/screen/v1/ScreenEvents.java`, assinatura
  `afterInit(Minecraft, Screen, int, int)`) + `Screens.getButtons(tela).add(...)` (`Screens.java:41`) quando a tela for a `OptionsScreen`:
  "Qualidade gráfica..." perto do botão de vídeo. Sem mixin. Também pelo Mod Menu, se ele entrar.
- **A tela:** os 5 presets em botões grandes, o preset atual marcado ("Personalizado" se o jogador mexeu à mão), o FPS do momento, e dois
  atalhos: "Mais opções de vídeo" (`SodiumOptionsGUI.createScreen(this)` com Sodium, senão a `VideoSettingsScreen` do jogo) e "Ajustes
  finos do shader" (`setScreen((Screen) IrisApi.getInstance().openMainIrisScreenObj(this))`).
- **A primeira abertura, como um jogo da Steam:** se não existir `config/devilsden/graficos.json`, abrir uma tela "Escolha a qualidade
  gráfica" com a sugestão pela placa: `GlUtil.getRenderer()` e `GlUtil.getVendor()` (`com/mojang/blaze3d/platform/GlUtil.java:19-29`);
  integrada (AMD "Radeon(TM) Graphics", Intel UHD/Iris Xe) sugere **Baixo**, dedicada sugere **Alto**. O texto exato que a 680M devolve
  **não foi medido** (os logs do jogo de teste não o imprimem; a tela F3 mostra).
- **A distância dos veículos por preset:** hoje é constante (128 e 256 blocos, `CarroRenderer.java:56-57`); os fios vão a 128 e 256
  (javadoc do `FiosRenderer`). O preset grava a distância e os renderers a leem (o maior ganho possível na 680M, se a medida confirmar que
  os veículos pesam).

### 6.5 Os presets (PROPOSTA; os valores são ponto de partida, a acertar pela medida na 680M)

| | Mínimo | Baixo | Médio | Alto | Ultra |
|---|---|---|---|---|---|
| shader | **desligado** (`setShadersEnabledAndApply(false)`) | perfil BAIXO (sem sombra, upscaling temporal) | MEDIO | ALTO | ULTRA |
| distância de renderização (chunks) | 6 | 8 | 10 | 12 | 16 |
| **distância de simulação** | **fixa** (o valor que a frente das criaturas medir; sugestão 8) | fixa | fixa | fixa | fixa |
| **distância das entidades** | **100%, fixa** (a criatura tem de aparecer igual para todos) | 100% | 100% | 100% | 100% |
| gráficos | FAST | FANCY | FANCY | FANCY | FANCY |
| partículas | MINIMAL | DECREASED | ALL | ALL | ALL |
| nuvens | OFF | FAST | FAST | FANCY | FANCY |
| sombras de entidade (as manchas do jogo) | não | não | sim | sim | sim |
| suavização de bioma | 0 | 1 | 2 | 2 | 3 |
| oclusão de ambiente | sim | sim | sim | sim | sim |
| Sodium: chuva / folhas / vinheta | FAST / FAST / não | FANCY / FAST / sim | FANCY / FANCY / sim | FANCY / FANCY / sim | FANCY / FANCY / sim |
| veículos / aviões / fios (blocos) | 64 / 128 / 64 | 96 / 160 / 96 | 128 / 256 / 128 | 128 / 256 / 128 | 160 / 256 / 256 |

- Com shader ligado, o Iris pode sobrepor nuvens (pela diretiva do pacote) e proíbe o Fabuloso; o preset nunca usa o Fabuloso.
- A chuva ácida tem dano e textura própria: o FAST do Sodium só no Mínimo.
- A distância de renderização também pesa no processador (o servidor integrado gera o mundo, e as nossas cidades são caras de gerar).

### 6.6 O esboço do código (PROPOSTA, não compilado; os nomes conferidos na fonte do 1.20.1 e no código do Sodium e do Iris)

```java
// aplicar um preset (no fio do render)
Minecraft mc = Minecraft.getInstance();
Options o = mc.options;
o.renderDistance().set(p.chunks());
o.simulationDistance().set(SIMULACAO_FIXA);      // nunca muda com o preset
o.entityDistanceScaling().set(1.0);              // nunca muda com o preset
o.particles().set(p.particulas());
o.cloudStatus().set(p.nuvens());
o.entityShadows().set(p.sombrasDeEntidade());
o.biomeBlendRadius().set(p.suavizacao());        // já chama allChanged()
GraphicsStatus antes = o.graphicsMode().get();
o.graphicsMode().set(p.graficos());
if (antes != p.graficos()) mc.levelRenderer.allChanged();   // o set() não chama
o.save();
if (FabricLoader.getInstance().isModLoaded("sodium")) PonteSodium.aplicar(p); // options().quality...; writeToDisk(...)
if (FabricLoader.getInstance().isModLoaded("iris")) PonteIris.aplicar(p);     // grava DevilsDenShaders.zip.txt;
                                                                               // getConfig().setShadersEnabledAndApply(p.shader())
```

## 7. (e) Outros mods visuais a considerar (só a lista; licença e 1.20.1 Fabric conforme o Modrinth)

| mod | licença | por que considerar | cuidado |
|---|---|---|---|
| LambDynamicLights | "Lambda License" (própria) | a luz na mão no Mínimo, sem shader: a tocha e a lanterna como defesa | o shader já faz a luz da mão; ler a licença antes |
| Entity Culling (tr7zw) | "tr7zw Protective License" (própria) | esconde entidades e block entities fora da vista: os veículos são block entities | ler a licença; conferir com o `shouldRenderOffScreen` |
| ImmediatelyFast | LGPL-3.0-or-later | acelera o desenho de entidades, partículas, texto e HUD | |
| Dynamic FPS | MIT | baixa o consumo com a janela em segundo plano (notebook) | |
| Mod Menu | MIT | a porta das telas de configuração; o Iris já se integra (`compat/modmenu`) | |
| Reese's Sodium Options | MIT | tela de vídeo do Sodium mais clara | o Sodium quebra versões < 1.7.1 |
| Continuity | LGPL-3.0-only | texturas conectadas (o vidro) | **exige o Indium** com o Sodium 0.5 |
| Entity Texture Features / Entity Model Features | LGPL-3.0-only | texturas e modelos aleatórios de entidade (formato OptiFine): ajuda o "nunca a mesma criatura" por resource pack | a frente das criaturas decide |
| Particle Rain | MIT | chuva em partículas | conferir que respeita a textura e o dano da chuva ácida |
| Visuality | MIT | partículas cosméticas | |
| Chunks fade in | GPL-3.0-only | os chunks aparecem suave | exige o Sodium |
| YOSBR | LGPL-3.0-only | as opções padrão só na primeira abertura (5.3) | não é visual, mas resolve a entrega |
| **Sodium Extra** | LGPL-3.0-only | muitas opções | **NÃO**: o jogador desliga a neblina (2.5) |
| **Distant Horizons** | LGPL-3.0-only | ver muito longe | **NÃO na Alpha**: o horizonte longe briga com a neblina e o terror; o Iris quebra versões ≤ 2.0.1; não medido com a nossa geração |

## 8. Os riscos

1. **Aviões, cancelas e fios invisíveis com shader** (2.4): previsão firme pelo código, não medida. Consertar antes de qualquer foto com shader.
2. **A Atmosfera some debaixo de um pacote que não lê os uniforms** (2.3): vale para o Complementary e para todo pacote pronto; o fork
   precisa do item 1 da 4.2.
3. **O FPS na 680M é desconhecido**, com e sem shader; os veículos (block entities sem nível de detalhe) podem ser o gargalo. A sombra
   dos block entities dobraria o custo deles.
4. **Licença:** usar commit do Photon depois de `2f54e66b` traz a licença nova (CurseForge só com permissão escrita); o Complementary
   pede código escrito por humano para versão modificada; o crédito ao Photon e o `LICENSE` MIT têm de ir no zip.
5. **A moderação da CurseForge** pode tratar o shader em `overrides/` como conteúdo de terceiro (o artigo não fala de shader;
   **não confirmado**); a saída é publicar o fork como projeto próprio.
6. **A troca do nome do zip** numa versão nova deixa o jogador sem shader em silêncio (5.2, 5.3).
7. **Código interno** do Iris e do Sodium (trocar pacote e perfil, as opções do Sodium): seguro enquanto o pack ficar no Iris 1.7.6 e no
   Sodium 0.5.13 (as últimas para o 1.20.1), mas sem garantia; isolar em classes-ponte.
8. **A distância de simulação** muda onde as criaturas nascem: se o preset mexer nela, o terror muda com a placa de vídeo.
9. **A tecla K do Iris** liga e desliga o shader no meio do jogo (o jogador pode clarear ou escurecer a noite); a recompilação a cada
   troca de preset trava o jogo alguns segundos.
10. **A ordem de dois `@Inject` no fim do `setupColor`** (o nosso e o do Iris) não é definida; o efeito esperado é pequeno.

## 9. As perguntas ao dono

1. O **Mínimo sem shader nenhum** (só o Sodium) serve como "o mais básico"? E na primeira abertura: a tela de escolha com a sugestão pela
   placa, ou já ligar num preset?
2. Podemos publicar o **"Devils Den Shaders" como projeto próprio na CurseForge** (na conta dele), com o crédito ao Photon, ou vai dentro do
   zip do modpack?
3. O jogo pode **travar a distância de simulação e a das entidades** em todos os presets, para o terror ser igual para todos?
4. Quão escura é a noite? (escuro de verdade, onde só a tocha e a lanterna mostram o caminho, ou a noite "de filme"?) Quer o **efeito de
   lanterna em cone** no shader?
5. O visual do pós-apocalipse: cinza e poeira dessaturados (proposta), ou outra cor de referência (um filme, um jogo)?

## 10. As fontes

- Sodium: https://api.modrinth.com/v2/project/sodium/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D ·
  https://modrinth.com/mod/sodium/version/mc1.20.1-0.5.13-fabric · https://api.modrinth.com/v2/project/sodium ·
  https://www.curseforge.com/minecraft/mc-mods/sodium · https://www.curseforge.com/minecraft/mc-mods/sodium/files/all?version=1.20.1 ·
  https://www.curseforge.com/minecraft/mc-mods/sodium/files/6260639 · https://api.github.com/repos/CaffeineMC/sodium/branches?per_page=100 ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/LICENSE.md ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/build.gradle.kts ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable/README.md ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable/build.gradle.kts ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/resources/fabric.mod.json ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/mixin/features/render/world/sky/BackgroundRendererMixin.java ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/mixin/features/render/world/sky/ClientWorldMixin.java ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/mixin/features/render/world/sky/WorldRendererMixin.java ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/client/render/chunk/RenderSectionManager.java ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/client/gui/SodiumGameOptions.java ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/client/SodiumClientMod.java ·
  https://raw.githubusercontent.com/CaffeineMC/sodium/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/mixin/features/gui/hooks/settings/OptionsScreenMixin.java ·
  https://github.com/CaffeineMC/sodium/issues/2400
- Iris: https://api.modrinth.com/v2/project/iris/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D ·
  https://www.curseforge.com/minecraft/mc-mods/irisshaders · https://www.curseforge.com/minecraft/mc-mods/irisshaders/files/all?version=1.20.1 ·
  https://www.curseforge.com/minecraft/mc-mods/irisshaders/files/6258195 · https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/build.gradle.kts ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/resources/fabric.mod.json ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/api/v0/IrisApi.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/api/v0/IrisApiConfig.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/apiimpl/IrisApiV0Impl.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/apiimpl/IrisApiV0ConfigImpl.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/Iris.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/config/IrisConfig.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/shaderpack/properties/ShaderProperties.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/shaderpack/properties/PackShadowDirectives.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/mixin/MixinLevelRenderer.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/shadows/ShadowRenderer.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/uniforms/FogUniforms.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/uniforms/CommonUniforms.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/mixin/MixinFogRenderer.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/mixin/MixinModelViewBobbing.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/mixin/fabulous/MixinDisableFabulousGraphics.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/sodiumCompatibility/java/net/irisshaders/iris/compat/sodium/mixin/options/MixinRenderSectionManager.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/sodiumCompatibility/java/net/irisshaders/iris/compat/sodium/mixin/shadow_map/MixinRenderSectionManager.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/gui/element/widget/ProfileElementWidget.java ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/docs/usage/incompatible-mods.md ·
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/docs/usage/limitations.md
- Indium: https://api.modrinth.com/v2/project/indium ·
  https://api.modrinth.com/v2/project/indium/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D ·
  https://www.curseforge.com/minecraft/mc-mods/indium/files/all?version=1.20.1 · https://www.curseforge.com/minecraft/mc-mods/indium/files/6237037
- Documentação de shaders (OptiFine, seguida pelo Iris): https://raw.githubusercontent.com/sp614x/optifine/master/OptiFineDoc/doc/shaders.properties ·
  https://raw.githubusercontent.com/sp614x/optifine/master/OptiFineDoc/doc/shaders.txt
- Complementary: https://raw.githubusercontent.com/ComplementaryDevelopment/ComplementaryReimagined/main/License.txt ·
  https://raw.githubusercontent.com/ComplementaryDevelopment/ComplementaryReimagined/main/shaders/shaders.properties ·
  https://www.curseforge.com/minecraft/shaders/complementary-reimagined · https://www.curseforge.com/minecraft/shaders/complementary-unbound ·
  https://api.modrinth.com/v2/project/complementary-reimagined/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22iris%22%5D
- BSL: https://www.curseforge.com/minecraft/shaders/bsl-shaders · https://capttatsu.com/bslshaders/
- Photon: https://raw.githubusercontent.com/sixthsurge/photon/main/LICENSE · https://api.github.com/repos/sixthsurge/photon/commits?path=LICENSE&per_page=20 ·
  https://raw.githubusercontent.com/sixthsurge/photon/aa9627d3/LICENSE · https://raw.githubusercontent.com/sixthsurge/photon/b7a37418/LICENSE ·
  https://raw.githubusercontent.com/sixthsurge/photon/2f54e66b/LICENSE · https://raw.githubusercontent.com/sixthsurge/photon/main/shaders/shaders.properties ·
  https://raw.githubusercontent.com/sixthsurge/photon/b7a37418/shaders/shaders.properties · https://raw.githubusercontent.com/sixthsurge/photon/b7a37418/README.md
- MakeUp Ultra Fast: https://api.github.com/repos/javiergcim/MakeUpUltraFast · https://api.modrinth.com/v2/project/makeup-ultra-fast-shaders ·
  https://raw.githubusercontent.com/javiergcim/MakeUpUltraFast/master/shaders/shaders.properties · https://www.curseforge.com/minecraft/shaders/makeup-ultra-fast-shader
- Solas: https://raw.githubusercontent.com/Septonious/Solas-Shader/main/LICENSE
- Bliss e Chocapic13: https://api.github.com/repos/X0nk/Bliss-Shader · https://raw.githubusercontent.com/X0nk/Bliss-Shader/Stable/LICENSE.md ·
  https://www.curseforge.com/minecraft/shaders/chocapic13-shaders · https://raw.githubusercontent.com/NoComment1105/YoFPS-Chocapic13-edit/main/LICENSE
- Sildur's: https://www.curseforge.com/minecraft/shaders/sildurs-vibrant-shaders
- Super Duper Vanilla: https://raw.githubusercontent.com/Eldeston/Super-Duper-Vanilla/master/LICENSE ·
  https://raw.githubusercontent.com/Eldeston/Super-Duper-Vanilla/master/shaders/shaders.properties ·
  https://api.modrinth.com/v2/project/super-duper-vanilla/version?game_versions=%5B%221.20.1%22%5D · https://www.curseforge.com/minecraft/shaders/super-duper-vanilla-shaders
- Nostalgia: https://www.curseforge.com/minecraft/shaders/nostalgia-shader · https://api.modrinth.com/v2/project/nostalgia-shader
- Miniature: https://api.modrinth.com/v2/project/miniature-shader · https://api.github.com/repos/mateuskreuch/minecraft-miniature-shader ·
  https://raw.githubusercontent.com/mateuskreuch/minecraft-miniature-shader/main/shaders/shaders.properties
- Noble: https://api.modrinth.com/v2/project/noble · https://api.github.com/repos/BelmuTM/NobleRT ·
  https://raw.githubusercontent.com/BelmuTM/NobleRT/master/shaders/shaders.properties
- KUDA: https://api.modrinth.com/v2/project/kuda-shaders · https://api.github.com/repos/T1taniumF0rge-Industries-Inc/kuda-shaders ·
  https://raw.githubusercontent.com/T1taniumF0rge-Industries-Inc/kuda-shaders/main/README.md
- Busca de shaders abertos no Modrinth: https://api.modrinth.com/v2/search?facets=%5B%5B%22project_type%3Ashader%22%5D%2C%5B%22open_source%3Atrue%22%5D%2C%5B%22versions%3A1.20.1%22%5D%5D&index=downloads&limit=40 (e a mesma com `&offset=40`)
- CurseForge e modpack: https://support.curseforge.com/support/solutions/articles/9000198500-exporting-a-modpack-for-curseforge-project-submission ·
  https://github.com/PrismLauncher/PrismLauncher/issues/5426 · https://github.com/kristianwind/yggdrasil/pull/408 · https://api.modrinth.com/v2/project/yosbr
- Outros mods: https://api.modrinth.com/v2/projects?ids=%5B%22lambdynamiclights%22%2C%22continuity%22%2C%22entityculling%22%2C%22immediatelyfast%22%2C%22sodium-extra%22%2C%22reeses-sodium-options%22%2C%22dynamic-fps%22%2C%22modmenu%22%2C%22distanthorizons%22%2C%22entitytexturefeatures%22%2C%22entity-model-features%22%2C%22chunks-fade-in%22%2C%22particle-rain%22%2C%22visuality%22%2C%22spooklementary%22%5D ·
  https://raw.githubusercontent.com/FlashyReese/sodium-extra-fabric/1.20.1/stable/src/main/java/me/flashyreese/mods/sodiumextra/mixin/fog/MixinBackgroundRenderer.java
- A 680M (sem medida útil): https://www.youtube.com/shorts/A79BBASyF4Q · https://hypixel.net/threads/amd-igpus-are-incredibly-good.5708172/ ·
  https://www.pcgamebenchmark.com/gpu/amd-radeon-680m
