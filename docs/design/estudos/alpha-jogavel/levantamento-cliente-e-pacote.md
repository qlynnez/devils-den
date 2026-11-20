# O cliente e o pacote: a renderização, os mixins, o desempenho e o zip da CurseForge

atualizado: 19/11/2026
cobre: o build e o zip da CurseForge (manifest, overrides, dependências, Loader, Fabric API e Java); a renderização dos 6 mods do pack e todo `*.mixins.json` com as classes-alvo; o Sodium e o Iris contra o nosso desenho; o desempenho medido e o nunca medido; a máquina do dono e as opções do cliente das fotos; como as ferramentas abrem o cliente; o teste de instalação limpa do zip nesta máquina; as opções que os mods mudam

> Levantamento da frota de planejamento da Alpha jogável (o pedido: `docs/design/03-alpha-jogavel.md`), só leitura. **FATO** = lido,
> medido ou citado, com o caminho:linha, a URL e a data. **PROPOSTA** = do agente; nada aqui foi decidido pelo dono. As linhas do jogo
> e da Fabric API saem do `python lab/fonte_mc.py` (1.20.1, Mojmap, Fabric API 0.92.12). Nada foi compilado, nenhum jogo foi aberto.

## 0. O essencial

1. **FATO.** O pack de hoje são os 6 mods próprios dentro de `overrides/mods`, mais a Fabric API 0.92.12 pelo manifest. O Loader é o 0.19.5
   e o Java é o 17. O zip não tem Sodium, Iris, `config/`, `options.txt` nem `shaderpacks/`. Ninguém instalou esse zip numa instância
   da CurseForge (`docs/curseforge/00-curseforge.md:23`).
2. **FATO.** A página pública do projeto 1774805 responde 404 em 19/11/2026, 20 dias depois do envio de 30/10. A regra da CurseForge
   recusa o pack que traga em `overrides/mods` um mod que não está na CurseForge nem na lista de terceiros. O artigo não trata do mod do
   próprio autor. ⇒ **RISCO ALTO**: o envio de 30/10 pode estar parado ou recusado por causa dos nossos jars (§1.3).
3. **FATO de código (as duas pontas lidas; o efeito na tela, a provar).** Com o Iris, que exige o Sodium, e um shader com sombra, a
   `GuardaDoQuadro` deve **esconder as cancelas, os fios e os aviões** na imagem principal. O motivo: o Iris desenha a sombra com os block
   entities, inclusive os "globais", antes da passada principal, e a guarda marca o BE como já desenhado. O conserto proposto é de uma
   linha (§4.2).
4. **FATO.** Nenhum mod nosso tem RenderType próprio, shader próprio ou mixin no desenho dos chunks. O contato com o renderizador são 3
   mixins do atmosfera (a neblina, o céu e o tremor) e 3 BlockEntityRenderers (o carro, a cancela e os fios). O trilho é um BakedModel
   comum, sem Indium.
5. **FATO.** O FPS **nunca foi medido**. Cada veículo é desenhado sozinho a cada quadro, em 2 a 4 passadas, cada uma com a sua textura e a
   sua chamada de desenho, sem nível de detalhe, até 128 blocos (o avião, 256). Com a sombra de um shader, o veículo é desenhado de novo
   na passada da sombra.
6. **FATO.** A neblina do Devils Den chega ao Sodium e aos uniforms do Iris (`fogStart`/`fogEnd`/`fogColor`): a da manhã a 40 blocos, a
   poeira a 18, a areia a 9 e as cinzas a 2,5. Com um shader, ela só aparece se o pack usar esses uniforms; o pack escolhido decide.
7. **FATO medido em 19/11/2026.** A máquina é um Ryzen 7 7735HS (8 núcleos, 16 threads) com a Radeon 680M integrada (driver
   32.0.21030.5005, 1 GB reservado), 22,7 GB e uma tela de 1920 × 1200 a 60 Hz. As fotos usam o padrão do jogo: gráficos Detalhados,
   AO, VSync e 12 chunks, menos quando o passo `distancia` do roteiro sobe até 32 nas fotos de longe. O heap das rodadas é o padrão da
   JVM, 5,68 GiB.
8. **FATO.** O app da CurseForge está instalado e já tem o Minecraft 1.20.1, o Fabric Loader 0.19.5 e o Java 17.0.8. A memória global dele
   abriu o outro pack com `-Xmx12288m`. O teste de instalação limpa dá para fazer hoje; o roteiro está no §7.
9. **FATO.** Os nossos mods não mudam nenhuma opção do cliente. O jogador recebe o padrão do jogo, **inclusive a música do Minecraft**
   (as fotos têm a música em 0).
10. **PROPOSTA de ordem.**
    1. Consertar a guarda.
    2. Pôr o Sodium e o Iris no runClient do dev.
    3. Medir o FPS numa B5 curta.
    4. Resolver os mods na CurseForge.
    5. Montar o zip novo.
    6. Fazer a instalação limpa.
    7. Pegar o sim do dono.
    8. Enviar.

---

## 1. O pacote de hoje (FATO)

### 1.1 As versões

| peça | versão | onde | nota |
|---|---|---|---|
| Minecraft | 1.20.1 | `mods/gradle.properties:13` | decisão fechada (memória `fabric-1-20-1`) |
| Fabric Loader | 0.19.5 | `mods/gradle.properties:14`; `"fabricloader": ">=0.19.5"` em todo `fabric.mod.json` (ex.: `mods/terra/src/main/resources/fabric.mod.json:25`) | o jar do Loader traz o MixinExtras 0.5.5 dentro (`META-INF/jars/mixinextras-fabric-0.5.5.jar`, lido no cache do Gradle em 19/11/2026): o `@WrapOperation` da Terra não pede dependência. A meta da Fabric marca a 0.20.1 como `stable: true` e a 0.19.5 como `stable: false` (https://meta.fabricmc.net/v2/versions/loader/1.20.1, 19/11/2026) |
| Fabric API | 0.92.12+1.20.1 | `mods/gradle.properties:16`; no manifest, projeto 306612 e arquivo 9295874 (`lab/monta_modpack.py:30`) | é a mais nova para o 1.20.1 (Modrinth: de 01/09/2026, https://api.modrinth.com/v2/project/fabric-api/version) |
| Loom | 1.18-SNAPSHOT, o plugin `net.fabricmc.fabric-loom-remap` | `mods/gradle.properties:15`; `mods/build.gradle:4` | Mojmap (`mods/build.gradle:29`); os source sets main e client separados (`:24`) |
| Gradle | 9.7.1 | `mods/gradle/wrapper/gradle-wrapper.properties` | roda no Temurin 25 (`mods/gradle.properties:3`) |
| Java dos mods | release 17 e toolchain 17 | `mods/build.gradle:49`, `:58` | o jogo de teste roda no Temurin 17.0.20.1 (`docs/arquitetura/01-ambiente.md`, tabela dos Javas) |
| Java do jogador (o app da CurseForge) | Temurin 17.0.8 (`java-runtime-gamma`) | `C:\Users\pedro\curseforge\minecraft\Install\java\java-runtime-gamma\release`, lido em 19/11/2026 | o app também tem um Temurin 21.0.4 (`Jre_21`) |
| Mixin | 0.8.7 (sponge-mixin 0.17.4) | o log do cliente de teste de 13/11/2026 (`C:\Users\pedro\.devilsden-build-d3-4d\saida_d3-4d_i.log`) | |
| versão dos mods | 0.1.0, a mesma em todos | `mods/gradle.properties:19` | o nome do jar está fixo em 0.1.0 no script (`lab/monta_modpack.py:45`) |

### 1.2 O zip e o script

- **O que o script faz.** `python lab/monta_modpack.py [versao]` grava
  `C:\Users\pedro\.devilsden-build\curseforge\DevilsDen-<versao>.zip`. O código está em `lab/monta_modpack.py:15-18`, o manifest em
  `:20-32` e a escrita em `:36-47`.
- **O manifest, inteiro:** `minecraft.version` 1.20.1, `modLoaders` `[{"id": "fabric-0.19.5", "primary": true}]`,
  `manifestType` `minecraftModpack`, `manifestVersion` 1, `name` "Devils Den", `version` (o argumento), `author` "qlynnez",
  `files` `[{"projectID": 306612, "fileID": 9295874, "required": true}]` e `overrides` "overrides".
- **Dentro do zip:** o `manifest.json`, o `modlist.html` e `overrides/mods/` com os 6 jars. **Fora dele:** `config/`, `options.txt`,
  `shaderpacks/`, `resourcepacks/` e qualquer padrão de opções. O mod `dev` nunca entra.
- **Os zips da pasta, medidos em 19/11/2026:**

  | arquivo | bytes | data | carros (sem compressão) |
  |---|---|---|---|
  | `DevilsDen-1.0.0-alpha.zip` | 42.117.736 | 01/11/2026 (remontado igual ao 1.0.1) | 37,17 MB; ruínas 5,33; decoração 1,64 |
  | `DevilsDen-1.0.1-alpha.zip` | 42.117.736 | 01/11/2026 | igual ao 1.0.0 |
  | `DevilsDen-1.0.2-alpha.zip` | 42.207.425 | 05/11/2026 | 37,26 MB; ruínas 5,34; decoração 1,64; atmosfera 0,16; terra 0,13; núcleo 0,003 |

  O arquivo que foi enviado em 30/10 tinha 35,6 MB (`docs/curseforge/00-curseforge.md:27`).
- **Os jars que o script lê estão velhos.** Ele lê de `C:\Users\pedro\.devilsden-build\mods\<mod>\libs\`. Ali, as ruínas, os carros e a
  decoração são de 06/11/2026, 12:34 (o carros já com 43.232.475 bytes); o núcleo, a terra e a atmosfera são de 16/10/2026. O main tem
  commits nos mods até 14/11/2026 (`a2abe942`). **O script não confere se o jar é do commit atual**: um zip montado sem o build antes
  sairia velho, calado.
- **O script e a pasta estão fora do Git.** O `lab/monta_modpack.py` e o `docs/curseforge/` não têm commit (`git status` de 19/11/2026:
  `??`). Outra sessão é a dona deles, e um worktree novo nasce sem o script.

### 1.3 O estado na CurseForge

- **O que o doc diz:** o projeto foi criado em 30/10 e o arquivo "Devils Den Alpha 1.0" foi enviado e ficou em "Processing"
  (`docs/curseforge/00-curseforge.md:26-27`).
- **O que se vê de fora, em 19/11/2026:** https://www.curseforge.com/minecraft/modpacks/devils-den e
  https://www.curseforge.com/projects/1774805 respondem **404**. O projeto não está público, e o motivo não aparece de fora; o painel do
  autor e o e-mail são do dono.
- **A regra**, no artigo "Exporting a Modpack for CurseForge Project Submission"
  (https://support.curseforge.com/support/solutions/articles/9000197908):
  - o mod que não está na CurseForge só pode ir em `overrides/mods` se estiver na lista de terceiros aprovados; fora dela, o pack é
    recusado;
  - "Personal permissions will not be accepted";
  - os jars de projetos que estão na CurseForge vão pelo `manifest.json`, nunca soltos no zip;
  - o artigo não fala do mod do próprio autor.

  O risco já estava escrito como proposta em `docs/curseforge/01-o-pacote.md:23-25`; agora tem a regra e o 404.
- **O manifest aceita a RAM recomendada.** O app guarda o manifest de cada pack no modelo dele, com `minecraft.recommendedRam` e
  `minecraft.additionalJavaArgs`, mais `isLocked` em cada arquivo. Isso está em `minecraftinstance.json`, na instância "Chocolate Edition
  Minecraft" desta máquina (lido em 19/11/2026; ali `recommendedRam: null`). A opção "Recommended by Author" existe desde o app v1.275
  (https://blog.curseforge.com/curseforge-april-newsletter-inzoi-modding-hogwarts-winners). A unidade do campo não está documentada:
  provavelmente MB, como o `allocatedMemory` da instância, mas é **a conferir**.
- **O manifest instala shader pack.** A mesma instância recebeu pelo manifest o "Complementary Shaders - Reimagined": projeto 627557,
  arquivo 6137620, o `ComplementaryReimagined_r5.4.zip`, posto em `shaderpacks/`. Ao lado dele está o arquivo das opções do shader,
  `shaderpacks/ComplementaryReimagined_r5.4.zip.txt`, com a data de 04/05/2026 em outro fuso (EDT): sinal de que veio pronto do pack,
  pelos overrides. O shader se liga em `config/oculus.properties` (`enableShaders=true`, `shaderPack=...`), que foi regravado nesta
  máquina em 12/10/2026; no Iris, o arquivo equivalente é o `config/iris.properties`.

### 1.4 Os documentos que divergem (a trava de coerência)

- **O catálogo está velho.** `docs/modpack/00-catalogo.md:16-19` diz: "O pack ainda não tem nenhum mod" (03/10/2026). O zip medido tem 6.
  O passo 4 de "Versão nova", em `docs/curseforge/01-o-pacote.md`, manda atualizar o catálogo, e isso nunca foi feito. Vale o medido, o
  zip; a pergunta vai ao dono só para o registro.
- **O tamanho do carros mudou.** `docs/curseforge/01-o-pacote.md:26` diz "o devilsden-carros sozinho tem 31,7 MB". No zip 1.0.2 são
  37,26 MB, e no jar de 06/11, 43,23 MB.
- **Os 6 GB não foram medidos.** `docs/curseforge/02-pagina-e-texto.md:54-60` pede "pelo menos 6 GB de RAM", e o próprio doc avisa que é
  proposta sem medida.
- **O doc dos mods é antigo.** `docs/arquitetura/04-os-mods-do-pack.md` é de 06/10/2026. A estrutura que ele descreve continua valendo,
  mas as contagens de teste são de outubro (113 casos, contra os 1.269 de hoje).

---

## 2. Os mixins: todos os `*.mixins.json` e as classes-alvo (FATO)

Os 5 arquivos do projeto: 3 nos mods do pack e 2 no molde `lab/mod-teste`, que não entra no pack. As ruínas, os carros, a decoração, o
núcleo e o dev **não têm mixin**: a busca por `@Mixin(` não acha nada neles. O desenho desses mods passa pela Fabric API.

| config (lado) | mixin | alvo no 1.20.1 (jogo) | ponto | o que faz | Sodium 0.5 / Iris 1.7 |
|---|---|---|---|---|---|
| `mods/atmosfera/src/client/resources/devilsden_atmosfera.client.mixins.json` (cliente) | `NeblinaMixin` (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/mixin/NeblinaMixin.java:35-55`) | `FogRenderer.setupFog` (`net/minecraft/client/renderer/FogRenderer.java:204`) e `FogRenderer.setupColor` (`:45`) | `@Inject` RETURN nos dois | troca o começo e o fim da neblina (`RenderSystem.setShaderFogStart/End`) e puxa a cor (os `fogRed/Green/Blue` e o `clearColor`) pelo `Ceu`; não age debaixo d'água, na lava, na neve em pó, com cegueira ou com escuridão (`NeblinaMixin.java:57-63`) | o Sodium lê a neblina do `RenderSystem` (a conferir no jogo). No Iris, os uniforms `fogStart`, `fogEnd` e `fogColor` saem do `RenderSystem` (`FogUniforms.java`, ramo 1.20.1), e o pack decide se usa. O `MixinFogRenderer` do Iris também lê a cor no TAIL do `setupColor`; a ordem entre o RETURN nosso e o TAIL dele não é garantida (a conferir) |
| idem | `TremorMixin` (`.../TremorMixin.java:25-37`) | `GameRenderer.bobHurt` (`GameRenderer.java:938`) | `@Inject` HEAD | gira e desloca a câmera no terremoto e na grande erupção | nenhum conflito conhecido; conferir com shader |
| idem | `CeuNubladoMixin` (`.../CeuNubladoMixin.java:24-50`) | `ClientLevel.getSkyColor` (`ClientLevel.java:617`), `getCloudColor` (`:663`) e `getSkyDarken` (`:607`) | `@Inject` RETURN, cancelável | nos raios secos: o céu puxa para o cinza (75%), as nuvens escurecem 55% e a luz do céu cai 25% | no Iris, o uniform `skyColor` vem do `getSkyColor`, e o pack decide. O escurecer mexe no lightmap, que cada pack reinterpreta |
| `mods/atmosfera/src/main/resources/devilsden_atmosfera.mixins.json` (comum) | `ChuvaNoChaoMixin` (`mods/atmosfera/src/main/java/com/devilsden/atmosfera/mixin/ChuvaNoChaoMixin.java:25-30`) | `Block.handlePrecipitation` (`Block.java:423`) | `@Inject` HEAD | a chuva ácida mata a plantação e contamina a água; roda só no servidor | fora do desenho |
| `mods/terra/src/main/resources/devilsden_terra.mixins.json` (comum) | `MundoEstavelMixin` | `WorldDimensions.isStableOverworld` | HEAD, cancelável | o mundo com o terreno `devilsden_terra:ermo` conta como "estável": sem o aviso de experimental e sem o pedido de backup | fora do desenho |
| idem | `SemMobsComunsMixin` | o `tick` do `PhantomSpawner`, do `PatrolSpawner`, do `CatSpawner`, do `VillageSiege` e do `WanderingTraderSpawner` | HEAD, cancelável | desliga esses geradores (sem phantom: importa para a regra "sem dormir" da Alpha) | fora do desenho |
| idem | `GarrafaNaoPotavelMixin` | `BottleItem.use` | `@WrapOperation` no `FluidState.is` | a água contaminada e a radioativa não enchem o frasco | fora do desenho; o MixinExtras vem no Loader |
| idem | `NetherDesligadoMixin` | `PortalShape.findEmptyPortalShape` | HEAD, cancelável | o portal não acende | fora do desenho |
| idem | `ServidorSemNetherMixin` | `MinecraftServer.isNetherEnabled` | HEAD, cancelável | o servidor sem Nether | fora do desenho |
| `lab/mod-teste/src/client/resources/devilsden_teste.client.mixins.json` (não entra no pack) | `ExemploClientMixin` | `Minecraft.run` | HEAD | o molde | — |
| `lab/mod-teste/src/main/resources/devilsden_teste.mixins.json` (não entra no pack) | `ExemploMixin` | `MinecraftServer.loadLevel` | HEAD | o molde | — |

- Nenhum `@Overwrite` e nenhum access widener (a busca não acha nada). Todos têm `"required": true` e `"defaultRequire": 1`: se outro mod
  mudar o alvo, o jogo não abre e o erro sai no log, nunca em silêncio. O log da instalação limpa com o Sodium e o Iris é a prova.
- **PROPOSTA:** nenhum dos nossos mixins precisa mudar para o Sodium; o que pede trabalho é a guarda (§4.2) e, com shader, a neblina
  (§4.3).

---

## 3. A renderização dos nossos mods (FATO)

### 3.1 O atmosfera
- **O Ceu, a cada tick do cliente** (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/Ceu.java`):
  - **As visões com o efeito cheio:** a manhã a 40 blocos, a poeira a 18, a areia a 9 e as cinzas a 2,5 (`Ceu.java:44-47`).
  - **Debaixo de teto**, a neblina começa no céu aberto mais perto. Ele é procurado em 16 direções até 24 blocos, a cada 10 ticks
    (`:49`, `:98-100`, `:136-150`), pela conta de `:203-214`.
  - **As partículas**: até 45, 30 e 60 por tick, só onde se vê o céu (`:153-172`).
  - **Os sons**: as rajadas e o tremor, pelo `playLocalSound` em `WEATHER` e `AMBIENT` (`:175-186`).
- **A partícula** `ParticulaAoVento` usa o `PARTICLE_SHEET_TRANSLUCENT`
  (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/ParticulaAoVento.java:50-53`).
- **A textura da chuva**: o mod troca a do jogo, em `mods/atmosfera/src/main/resources/assets/minecraft/textures/environment/rain.png`.
- **O escuro**: nenhum mixin no `LightTexture` nem no gamma. O único escurecer é o `getSkyDarken` × (1 − 0,25·nublado), nos raios secos.
  **A noite é a do jogo.**

### 3.2 A terra
- As duas águas usam `SimpleFluidRenderHandler.coloredWater` e a camada translúcida. O magma tem textura própria; a lava passageira usa a
  textura da lava do jogo; o fogo radioativo vai no recorte
  (`mods/terra/src/client/java/com/devilsden/terra/client/DevilsDenTerraClient.java:28-41`).

### 3.3 As ruínas
- **As camadas.** Listas de `BlockRenderLayerMap` (recorte e translúcido) e dois `ColorProviderRegistry.BLOCK`, que tingem pela
  propriedade "cor" (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/DevilsDenRuinasClient.java:20-80`).
- **O trilho** passa pelo `ModelLoadingPlugin` (`DevilsDenRuinasClient.java:35`):
  - é um **BakedModel comum**, com "nada de FabricBakedModel, nada de Indium"
    (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/ModelosDosTrilhos.java:66`);
  - os quads vão só na lista sem lado (`:325-330`), sem oclusão de ambiente;
  - o sorteio da variante usa o `RandomSource` que o jogo passa.
- **A cancela** é um BER (`DevilsDenRuinasClient.java:23`). Cada peça é um bloco desenhado pelo `renderSingleBlock`. Ela pede
  `shouldRenderOffScreen`, vai até 96 blocos e passa pela guarda
  (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/CancelaRenderer.java:59`, `:139-146`).
- **Os fios** são um BER registrado em `mods/ruinas/src/client/java/com/devilsden/ruinas/client/CamadasDaEnergia.java:28`:
  - a fita usa o `RenderType.leash()`, com 24 pedaços (a fita, até 400; o arame, até 240);
  - pedem `shouldRenderOffScreen` e vão até 128 blocos (as torres, 256);
  - passam pela guarda (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/FiosRenderer.java:47`, `:53`, `:306-319`).
- **A `GuardaDoQuadro`**:
  - o `WorldRenderEvents.START` limpa o conjunto e zera o frustum; o `AFTER_SETUP` guarda o frustum
    (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/GuardaDoQuadro.java:39-43`);
  - o `desenhar` põe o BE no conjunto; o segundo pedido no mesmo quadro é negado, e o frustum nulo deixa desenhar (`:47-53`);
  - o próprio javadoc avisa que "um mod de sombras que desenhe o mundo duas vezes no mesmo quadro pularia o segundo" (`:22-23`).

### 3.4 Os carros
- **O desenhista** é um BER (`mods/carros/src/client/java/com/devilsden/carros/client/DevilsDenCarrosClient.java:14`):
  - de 2 a 4 passadas de `RenderType.entityCutoutNoCull(textura)`: a pintura, a pintura 2, os detalhes do vidro e a ferrugem, ou o
    destroço e o queimado (`mods/carros/src/client/java/com/devilsden/carros/client/CarroRenderer.java:205-230`);
  - a escala (−1, −1, 1) (`:125`) e o `shouldRenderOffScreen` (`:319`);
  - vai até 128 blocos; o avião, 256, contados do meio dele (`:56-57`, `:333-339`);
  - o interior (`perto_*`) só até 48 blocos (`:59`);
  - a guarda só nos aviões, desligável com `-Ddevilsden.semGuardaNosAvioes=true` (`:61`, `:89`).
- **Os modelos** saem dos `.bbmodel` a cada recarga de recursos
  (`mods/carros/src/client/java/com/devilsden/carros/client/ModelosDosCarros.java:34-65`); o log de 13/11 diz "142 modelos de carro
  lidos".
- **O tamanho dos modelos** (medido em 19/11/2026 nos 142 `.bbmodel`):
  - a mediana é de 176,5 cubos e 667 faces com textura;
  - o hatch tem 819 cubos e 4.914 faces; o ônibus, 1.503 e 9.018; a moto, 110 e 660;
  - o maior é o `aviao_jl_cauda`, com 5.091 e 5.376.

  As formas dos amassados contam no arquivo, mas ficam escondidas. O que se desenha por passada é menos, e **não foi medido**.
- **As texturas**: 1.061 PNG e 319,5 MB em RGBA (`docs/design/estudos/rota-nova/levantamento-veiculos.md`, §1.1, medido em 14/11/2026).
- **As chamadas de desenho** (conta pelo código):
  - o `entityCutoutNoCull(textura)` não está entre os buffers fixos do jogo (`net/minecraft/client/renderer/RenderBuffers.java:16-35`);
  - trocar de RenderType fecha o lote anterior (`MultiBufferSource.java:40-55`);
  - **cada veículo custa de 2 a 4 desenhos por quadro, cada um com a sua textura.** A cancela usa as folhas de blocos, que são buffers
    fixos.

### 3.5 A decoração
- Todos os móveis vão no recorte (`mods/decoracao/src/client/java/com/devilsden/decoracao/client/DevilsDenDecoracaoClient.java:14-16`).
  Nenhum BER.

### 3.6 O que não existe nos 6 mods (FATO pela busca)
- Nenhum `RenderType.create` nem `RenderStateShard` próprio, nenhum `ShaderInstance` nem core shader, nenhum `PostChain` e nenhuma tela.
- Nenhuma tecla, nenhuma mudança nas `Options`, nenhuma música e nenhum resource pack embutido. O jogo de teste carrega 66 mods: os 7
  nossos, a Fabric API com ~55 módulos, o Loader, o Java e o Minecraft. **Nunca rodou com o Sodium nem com o Iris** (o log de 13/11/2026).

---

## 4. O Sodium e o Iris contra o nosso desenho

### 4.1 As versões possíveis (FATO, consultado em 19/11/2026)

| mod | versão para 1.20.1 | data | CurseForge (projeto / arquivo) | dependência |
|---|---|---|---|---|
| Sodium | `mc1.20.1-0.5.13-fabric` (Modrinth `OihdIimA`, `sodium-fabric-0.5.13+mc1.20.1.jar`) | 03/03/2025 | 394468 / 6260639 (https://www.curseforge.com/minecraft/mc-mods/sodium/files/6260639) | — |
| Iris | `1.7.6+1.20.1` (`iris-1.7.6+mc1.20.1.jar`) | 03/03/2025 | 455508 / 6258195 (https://www.curseforge.com/minecraft/mc-mods/irisshaders/files/6258195) | o Sodium 0.5.12-beta.2 ou mais novo, pelo Modrinth; a página da CurseForge não lista a dependência, e então o **manifest tem de trazer o Sodium** |
| Indium | `1.0.36+mc1.20.1` | 25/02/2025 | — | só para mod que usa a FRAPI; **não é o nosso caso** (§3.3) |

- **As notas da 0.5.13** (https://api.modrinth.com/v2/project/sodium/version/mc1.20.1-0.5.13-fabric):
  - o Iris precisa ser o 1.7.6 ou mais novo, e o Indium, o 1.0.36 ou mais novo;
  - consertou o block entity desenhado "do avesso": o nosso carro desenha com a escala −1 (§3.4);
  - consertou a cor errada dos fluidos de mod: as nossas águas tingidas (§3.2).

  ⇒ **PROPOSTA: a 0.5.13, nunca a 0.5.11.**
- **A linha do 1.20.1 não ganha mais nada.** Nada saiu para o 1.20.1 depois de 03/2025, nem do Sodium nem do Iris (as listas da API do
  Modrinth). O Sodium 0.6, só para o 1.21, trouxe "Major improvements for translucent blocks" e a FRAPI de fábrica (a 0.6.0 beta 1 de
  22/08/2024). A 0.5 não tem nenhum dos dois.

### 4.2 O risco maior: a guarda some com a sombra do Iris

**A cadeia, toda lida:**
1. O Fabric dispara o `START` no começo do `renderLevel` e o `AFTER_SETUP` no fim do `setupRender`
   (`net/fabricmc/fabric/mixin/client/rendering/WorldRendererMixin.java:62-73`, Fabric API 0.92.12).
2. A ordem do jogo é o `renderSky` (`net/minecraft/client/renderer/LevelRenderer.java:1132`), depois o `setupRender` (`:1136`), depois os
   block entities (`:1205`), com os globais em `:1236-1237`.
3. O Iris desenha a sombra **antes do `renderSky`**: é o `iris$renderTerrainShadows` em
   https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/mixin/MixinLevelRenderer.java.
4. Dentro da sombra, ele chama o `levelRenderer.invokeSetupRender` com o frustum da sombra
   (https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/shadows/ShadowRenderer.java). Por isso o
   `AFTER_SETUP` também dispara na sombra.
5. Com o Sodium, a sombra desenha os BEs comuns **e os globais**, pelo `renderBlockEntities` e pelo `renderGlobalBlockEntities`
   (https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/sodiumCompatibility/java/net/irisshaders/iris/compat/sodium/mixin/shadow_map/MixinSodiumWorldRenderer.java),
   e chama o `BlockEntityRenderDispatcher.render` de cada um.
6. A sombra dos BEs vem ligada por padrão: o `shouldRenderBlockEntities` é `true` se o pack não disser o contrário
   (https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/shaderpack/properties/PackShadowDirectives.java).
7. A guarda marca o BE na sombra (`GuardaDoQuadro.java:47-53`). Na passada principal, o `DESENHADOS.add` dá falso, e o BE **não é
   desenhado**.

**As consequências (PROPOSTA de leitura, a provar com uma rodada e as fotos):**
- **somem na imagem:** as cancelas, os fios (os postes, as torres, as fitas zebradas, as pipas, o arame farpado da cerca) e os aviões com
  a guarda ligada; ficam só as sombras deles;
- **os carros sem a guarda** aparecem, mas são desenhados duas vezes, uma na sombra e outra na imagem: **o custo de CPU deles dobra.**

Os avisos de antes: o javadoc da guarda (`GuardaDoQuadro.java:22-23`), a crítica do M4A2
(`docs/design/estudos/m4a2/critica.md`, item 17: "com um mod de sombras (Iris), todos os 31 tipos sumiriam") e o "o que medir" dos
aviões (`docs/arquitetura/13-os-avioes.md:1332`).

**O conserto (PROPOSTA, uma linha):** limpar o conjunto também no `AFTER_SETUP`.

```java
WorldRenderEvents.AFTER_SETUP.register(contexto -> {
	DESENHADOS.clear(); // a sombra do Iris desenha antes do setupRender principal
	frustum = contexto.frustum();
});
```

- **Por que serve:** cada `setupRender` (o da sombra e o principal) abre uma janela própria. Sem o Iris, nada desenha BE entre o `START`
  e o `AFTER_SETUP`, e a proteção contra o desenho duplo do jogo continua de pé (o MC-278464, https://bugs-legacy.mojang.com/browse/MC-278464).
- **A alternativa:** a API do Iris tem `IrisApi.getInstance().isRenderingShadowPass()` e `isShaderPackInUse()`
  (https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/api/v0/IrisApi.java). Ela pede uma
  dependência opcional; a linha acima não pede.
- **A prova:** uma rodada com o Sodium, o Iris e um pack com sombra, com as fotos da passagem de nível, dos postes e de um avião.

### 4.3 A neblina, o céu e o tremor com shader (FATO de código; PROPOSTA de leitura)
- **No Sodium.** O chunk do Sodium usa a neblina do `RenderSystem`, a mesma que o nosso mixin escreve: deve funcionar (a conferir). A
  opção "Use Fog Occlusion" vem ligada e corta os chunks atrás da névoa. Mods de névoa pedem para desligá-la, por causa do chunk que
  "aparece de repente" (https://modrinth.com/mod/foggypalegarden). Com a nossa névoa, que muda (a manhã vai até o meio-dia; as
  tempestades entram e saem em ~1 s), conferir esse "aparecer" na prova.
- **No Iris.** Os uniforms `fogStart`, `fogEnd` e `fogColor` saem do `RenderSystem`
  (https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/uniforms/FogUniforms.java): a nossa
  neblina chega ao shader. **Se aparece na tela, decide o pack.** Um pack que desenhe a própria névoa apaga:
  - a manhã de 40 blocos;
  - a areia de 9 e as cinzas de 2,5, que são **jogabilidade**: "bloqueará totalmente a visão", disse o dono (`Ceu.java`, o javadoc).

  ⇒ **PROPOSTA:** se o shader for nosso (o pedido 4, "criar o nosso próprio"), que ele leia esses uniforms; se for de terceiros, conferir
  na prova antes de escolher.
- **O céu e o tremor.** O `skyColor` sai do `getSkyColor`: o céu fechado só aparece se o pack usar o uniform. O tremor entra no
  `PoseStack` antes do mundo: deve valer com shader (a conferir).

### 4.4 Os outros pontos para a prova (PROPOSTA)
- **A ferrovia com o Sodium.** O modelo é comum e não pede Indium. Nunca foram conferidos com o Sodium:
  - a luz da face "rente" e o desenho que passa para a coluna vizinha (`docs/arquitetura/10-a-ferrovia.md:2119-2121`;
    `docs/aprendizados/a-face-paralela-pega-a-luz-do-vizinho.md:68`);
  - o sorteio da variante em cada posição (`docs/design/estudos/rota-nova/plano.md:2564-2566`).
- **Os translúcidos com o Sodium 0.5**: os vidros quebrado, sujo e fumê de antes, a vidraça, o guichê, a porta giratória e as águas. A
  0.5 não tem a melhora de translúcidos da 0.6 (§4.1).
- **O custo da sombra.** Cada veículo vai de novo na sombra (§4.2). O Iris pula a sombra inteira com a distância de sombra em 0
  (`ShadowRenderer.java`, o começo do `renderShadows`). O pack pode desligar a sombra dos BEs (`shadowBlockEntities`). ⇒ Os degraus de
  baixo da qualidade gráfica sem sombra de BE.
- **O `RenderType.leash()` dos fios e o `entityCutoutNoCull` dos carros com o Iris**: são tipos do jogo e devem servir; a foto confirma.
- **O dev nunca rodou com nenhum dos dois.** ⇒ **PROPOSTA:**
  - pôr o Sodium e o Iris como `modLocalRuntime` no `mods/dev/build.gradle`, pelo Maven do Modrinth, com o `iris.properties` e o pack em
    `run/` antes da rodada;
  - os mods do pack e o zip não mudam;
  - o Iris pode pedir as bibliotecas dele no runtime de dev (a conferir no `docs/development` do Iris);
  - o `rodada_em.sh` roda `--offline`: baixar uma vez antes.

### 4.5 Os mods de desempenho candidatos (FATO: as versões pelo Modrinth em 19/11/2026; PROPOSTA: o uso)

| mod | a versão mais nova que serve no 1.20.1 | o que mexe no nosso caso | o risco (PROPOSTA) |
|---|---|---|---|
| ImmediatelyFast | 1.5.5+1.20.4-fabric (30/06/2026; a lista do 1.20.1 traz essa) | junta os desenhos do modo imediato: as 2 a 4 passadas por veículo (§3.4) e os fios | o que mais promete para os carros; medir antes e depois |
| Entity Culling | 1.12.1 (13/11/2026; pede a Fabric API) | não desenha a entidade nem o BE escondido atrás de parede | o nosso BE é maior que o bloco (o carro, o avião, os fios): pode sumir de canto. Só com a lista de exceção, e com foto |
| FerriteCore | 6.0.1 (22/10/2023) | menos memória por estado de bloco | os nossos blocos têm muitos estados (o trilho tem 1.920 e a curva 10.368: `ModelosDosTrilhos.java`, o javadoc); medir o heap |
| Lithium | mc1.20.1-0.11.4-fabric (27/11/2025) | a lógica do servidor | baixo; conferir as digitais do mundo |
| ModernFix | 5.25.2+mc1.20.1 (08/12/2025) | o tempo de abrir e a memória | as opções de recurso dinâmico contra os modelos feitos em código (o `ModelLoadingPlugin`) e o `.bbmodel` relido; conferir |
| C2ME (não consultado) | — | a geração em várias linhas | **não sem prova**: a geração das ruínas e dos carros guarda contas entre chunks |

Fontes: `https://api.modrinth.com/v2/project/<id>/version?game_versions=["1.20.1"]&loaders=["fabric"]` com os ids `immediatelyfast`,
`entityculling`, `ferrite-core`, `lithium` e `modernfix`.

---

## 5. O desempenho: o medido e o que nunca se mediu

### 5.1 A máquina (FATO, medido em 19/11/2026 pelo WMI e pelo Java)

| peça | valor |
|---|---|
| CPU | AMD Ryzen 7 7735HS: 8 núcleos e 16 threads |
| GPU | "AMD Radeon(TM) Graphics" (a 680M integrada); driver 32.0.21030.5005, de 14/10/2025; `AdapterRAM` de 1.073.741.824 bytes, o reservado. O resto vem da RAM compartilhada, que o Windows divide (conhecimento geral) |
| RAM | 22,7 GB |
| tela | 1920 × 1200 a 60 Hz: com o VSync, o teto real é 60 FPS |
| heap do jogo de teste | sem `-Xmx`: nem o `mods/dev/build.gradle` (`:69-77`) nem o `launch.cfg` do Loom o põem. O padrão da JVM no Temurin 17 desta máquina é `MaxHeapSize = 6.094.323.712` bytes, ~5,68 GiB (25% da RAM; `-XX:+PrintFlagsFinal`) |
| o cliente do vídeo | ~3,5 GB no processo, em 17/10/2026 (memória `duas-instancias-do-minecraft`) |
| a memória global do app da CurseForge | lançou o outro pack com `-Xmx12288m` e `-Xms256m` (o `instance_audit.txt` de 12/10/2026, na instância "Chocolate Edition Minecraft") |

O que se sabe do jogo com shader nesta máquina (FATO, em 12/10/2026): o outro pack, um Forge 1.19.2 com o Oculus, rodou com:
- 8 chunks de distância, 6 de simulação, gráficos Rápidos, sem mipmap e partículas reduzidas;
- o Complementary Reimagined r5.4 com os Euphoria Patches 1.5.2, com a sombra a 64 blocos.

Não dá para saber se foi escolha do dono ou o padrão daquele pack. É a única referência de "realista" nesta 680M.

### 5.2 Medido (FATO)

- **Abrir o jogo de teste** (o log de `C:\Users\pedro\.devilsden-build-d3-4d\saida_d3-4d_i.log`, 13/11/2026):
  - 15:31:56: o Loader com 66 mods;
  - 15:32:34: o atlas dos blocos, de 2048 × 1024 × 4;
  - 15:32:36: "142 modelos de carro lidos";
  - 15:32:55: "Preparing start region";
  - 15:33:05: "Time elapsed: 10020 ms";
  - 15:33:07: o jogador no mundo.

  São ~40 s até o menu e **~71 s do lançar até o mundo novo**, no runtime de dev e com o mod dev.
- **O mundo de partida** espera 441 chunks prontos (`net/minecraft/server/MinecraftServer.java:481-483`). Nas 20 rodadas mais novas
  (4D, 4S, 4R, 4A e a pasta comum), o "Time elapsed" foi de **9,0 a 20,4 s; a mediana, 10,0 s**. É o ermo em volta do ponto de partida,
  não a cidade.
- **O atlas dos blocos** passou de 1024 × 1024 × 4 para 2048 × 1024 × 4 nas rodadas da onda 4.
- **A CPU da geração, nos testes:**
  - o `QuedasNaMetropoleTest.oCusto`: 312,5 ms de CPU sob a carga do build, contra a trava de 300 (`docs/arquitetura/05-ferramentas-de-teste.md:868-869`);
  - o lugar das peças do Carros: 0,23 ms por chunk (o pior, 1,1 ms), mais 0,29 ms do `veiculosDoChunk` (`docs/arquitetura/09-os-carros.md:1567-1568`).
- **O "Can't keep up" das rodadas** chegou a 260 s de atraso (a d3-4s_d). Quem causa são as buscas do `/dd`, que rodam na linha do
  servidor (`docs/arquitetura/05-ferramentas-de-teste.md:1678-1682`): **não é o custo do jogador.**
- **O build**:
  - o inteiro leva 55 a 65 min (13 e 14/11/2026, `levantamento-veiculos.md` §4.3);
  - só os jars, com `-x test`, levaram 1 min 35 s em 30/10/2026 (`docs/curseforge/01-o-pacote.md`).

### 5.3 Nunca medido (FATO de ausência)
- **O FPS e o tempo do quadro** (`docs/arquitetura/13-os-avioes.md:1327-1329`; `levantamento-veiculos.md` §4.5). A B5 da rota nova é a
  prova com 300, 600 e 1.000 veículos e com o horizonte de torres (`docs/design/estudos/rota-nova/plano.md:968-982`). Ficou desenhada
  e não rodou; a rota nova está guardada.
- **O heap do jogo, o tempo de carregar os chunks ao andar ou voar, o uso de VRAM e o zip numa instância da CurseForge.** Os guardados
  contam itens, não bytes (a B1, `plano.md:861-879`):
  - o `VOLUMES = 4000` e o `SINAIS = 2000` do `Rodovias.java`;
  - o `GUARDADOS_MAX = 1500` do `Mobiliar.java`, estático;
  - o teto de 8.192 cidades no `Frota.java`.

  ⇒ **Os "6 GB" da página não têm base.**
- **O F3 + L existe no 1.20.1**: grava 10 s de métricas do cliente e do servidor (`net/minecraft/client/KeyboardHandler.java:183-186`).
  O `Minecraft.getFps()` também (`net/minecraft/client/Minecraft.java:1264`). ⇒ **PROPOSTA:**
  - um passo novo no roteiro do dev, `medir_fps SEGUNDOS`, que anote a média e o pior quadro no log, para comparar sem e com o Sodium,
    o Iris e o pack, sem olho humano;
  - uma B5 curta: a metrópole do `jogar-a-mao.txt` e um engarrafamento, com a máquina sozinha (`plano.md:315-317`).

### 5.4 As opções do cliente das fotos (FATO)

O `C:\Users\pedro\.devilsden-build\run\options.txt` é de 19/10/2026; as instâncias `-d3-*` dos worktrees, de 25/10 a 13/11/2026.

| opção | as fotos | o padrão do jogo (o jogador sem nada) |
|---|---|---|
| `renderDistance` / `simulationDistance` | 12 / 12 | 12 / 12 em 64 bits (`net/minecraft/client/Options.java:1027-1042`) |
| `graphicsMode` | 1 (Detalhado) | Detalhado (`Options.java:194`) |
| `ao` | true | true (`Options.java:198`) |
| `maxFps` / `enableVsync` | 120 / true | 120 / true (`Options.java:383`) |
| `mipmapLevels` | 4 | 4 (`Options.java:335-342`) |
| `biomeBlendRadius`, `particles`, `entityDistanceScaling` | 2, 0 (todas), 1.0 | iguais |
| `fullscreen` | true (o vídeo: false, em 1280 × 720) | false |
| `renderClouds` | "true" na pasta comum; "false" nas `-d3-*` | "true" |
| `soundCategory_music` | 0.0 (o vídeo: 1.0) | 1.0 |
| `pauseOnLostFocus` / `onboardAccessibility` | false / false (o `ExecutorRoteiro.java:84-85` do dev desliga) | true / true (`Options.java:703`) |
| `lang`, `resourcePacks` | `en_us`, `["vanilla","fabric"]` | o idioma do sistema; os mesmos packs |

⇒ **As fotos e o jogador sem nada recebem o mesmo desenho**: o padrão do jogo, sem o Sodium. Fogem disso só as fotos de longe, em que
o passo `distancia` do roteiro sobe até 32 chunks e volta a 12 antes de sair (`docs/arquitetura/05-ferramentas-de-teste.md`, a tabela
dos passos). A diferença está no que se ouve (a música) e na janela.

---

## 6. Como as ferramentas abrem o cliente (FATO)

- **O runClient do Loom**:
  - a pasta do jogo é `foraDoOneDrive/run` (`mods/dev/build.gradle:69-77`);
  - a variável `DEVILSDEN_BUILD` troca a raiz (`mods/build.gradle:10`);
  - o `launch.cfg` do Loom põe só propriedades: `fabric.development=true`, o log4j e os caminhos. Fica em
    `C:\Users\pedro\.devilsden-build\gradle-projeto\loom-cache\projects\dev\launch.cfg`.
- **O mod dev roda os roteiros** (`docs/arquitetura/05-ferramentas-de-teste.md:16-24`). Ele mexe nas opções do cliente
  (`mods/dev/src/client/java/com/devilsden/dev/client/ExecutorRoteiro.java:84-85`, `:179`, `:244-254`): desliga o
  `onboardAccessibility` e o `pauseOnLostFocus`, aplica o passo `distancia` e o `hideGui` da foto.
- **O `rodada_em.sh`** está em `C:\Users\pedro\.devilsden-build\integrador\`, fora do Git:
  - não abre se a vaga `vagas/cliente-video` existir;
  - toma a trava exclusiva `vagas/cliente-modpack` com `mkdir`; depois de 90 min, a dá por abandonada;
  - apaga os saves `teste_*` do roteiro e copia o `roteiro.txt`;
  - roda `gradlew.bat :dev:runClient --offline -q --project-cache-dir "$BD/gradle-projeto"` (linhas 7 a 22).

  O `rodada.sh`, mais antigo, é do main.
- **O cliente do vídeo** é o `lab/video/rodar_jogo_do_video.ps1` (`:21-58`):
  - roda com `DEVILSDEN_BUILD=C:\Users\pedro\.devilsden-build-video`;
  - a vaga dele é a `cliente-video`;
  - não abre se a `cliente-modpack` estiver aberta;
  - marca a janela com o `marca_janela.ps1`.
- **Nenhuma ferramenta abre o pack como o jogador o abre.** O jogador usa os jars de produção (intermediary), sem o mod dev, com o Java
  da CurseForge e, na Alpha, com o Sodium e o Iris. **Só a instalação limpa prova o zip** (§7).

---

## 7. O teste de instalação limpa nesta máquina

### 7.1 O que já existe (FATO, lido em 19/11/2026, sem abrir nada)
- **O app da CurseForge** está em `C:\Users\pedro\AppData\Local\Programs\CurseForge Windows\CurseForge.exe`. Os arquivos são de 15/11/2026,
  e a pasta foi tocada em 19/11 às 19:36.
- **As instâncias** ficam em `C:\Users\pedro\curseforge\minecraft\Instances\`. Há uma só, "Chocolate Edition Minecraft": Forge 1.19.2,
  instalada e jogada em 12/10/2026. **Não mexer nela.**
- **`C:\Users\pedro\curseforge\minecraft\Install\versions\`** já tem o `1.20.1` e o `fabric-loader-0.19.5-1.20.1`, de 29 e 30/09/2026.
  O Loader do nosso manifest **já é oferecido pelo app**.
- **Os Javas do app**: o `java-runtime-gamma` (Temurin 17.0.8) e o `Jre_21` (21.0.4).
- **A importação.** O app importa o zip local em "Create Custom Profile", "Import" e "Import Profile .zip", e cria a instância nova
  (https://support.curseforge.com/en/support/solutions/articles/9000197912). Importar não envia nada a ninguém.
- **A memória.** A global lançou com 12.288 MB (§5.1). A instância aceita a sua própria memória, que fica no `isMemoryOverride` e no
  `allocatedMemory` do `minecraftinstance.json`.

### 7.2 O roteiro (PROPOSTA)

| passo | quem | o quê | tempo (estimativa) |
|---|---|---|---|
| 0 | agente | a vaga de build livre, a `cliente-video` conferida e a sessão do vídeo avisada (memória `duas-instancias-do-minecraft`) | — |
| 1 | agente | o build do main pela vaga (o inteiro do integrador, ou só os jars com `-x test`) | 2 a 65 min |
| 2 | agente | `python lab/monta_modpack.py <versão>`; conferir no zip a data e o tamanho de cada jar contra o build | 1 min |
| 3 | dono (ou agente pelo controle do computador, se o dono autorizar) | no app: importar o zip; antes de abrir, a memória da instância em 6.144 MB | 2 a 5 min |
| 4 | dono | jogar uma vez: criar um mundo "Padrão" (o preset do Devils Den entra sozinho no `minecraft:normal`) com os comandos ligados | 2 min |
| 5 | agente | ler o `Instances\<nome>\logs\latest.log`: "Loading N mods" (6 nossos, a Fabric API e os módulos), nenhum erro de mixin, "142 modelos de carro lidos", nenhuma textura faltando | 5 min |
| 6 | dono + agente | ir a uma metrópole de um mapa já gerado: a mesma semente dá o mesmo mapa, com `/tp` (o `/dd` é do dev e não existe no pack). Ver a neblina, os carros, os fios, a cancela e os móveis. Forçar os eventos com o `/clima evento <tipo> [segundos]` (é do pack e pede os comandos ligados: `mods/atmosfera/src/main/java/com/devilsden/atmosfera/ComandoClima.java:35-48`; os tipos são `tempestade_de_areia`, `tempestade_de_poeira`, `raios_secos`, `terremoto` e `grande_erupcao`). F3 para o FPS e a memória; F3 + L para os 10 s de métricas (vão para `debug/profiling/`) | 20 a 30 min |
| 7 | dono + agente | repetir com a memória em 4.096 e 8.192 MB, para escrever a RAM recomendada com número | 20 min |
| 8 | agente | numa **segunda** instância, ou na mesma depois: o Sodium, o Iris e o shader pelo "Add More Content" do app; repetir o 6; depois "Export Profile" e comparar o manifest que o app gera com o nosso. Vale como **gabarito do formato**: os IDs, o shader pack, a RAM recomendada e o `isLocked` | 30 a 45 min |
| 9 | dono | só com o sim dele, na hora: subir a versão (memória `pedido-alpha-jogavel`) | — |

- **A máquina sozinha** nos passos 6 a 8: nenhum build, nenhum outro cliente e o render do vídeo combinado (`plano.md:315-317`).
- **O que não fazer:**
  - mudar a memória **global** do app;
  - abrir ou mudar a instância do outro pack;
  - pôr o jar do dev na instância "limpa". Para rodadas automáticas, usar uma cópia separada e chamar de cópia.

---

## 8. As opções que os nossos mods mudam por padrão (FATO: nenhuma)

- A busca nos 6 mods do pack não acha `options.`, `OptionInstance`, `KeyMapping`, tela, música nem resource pack embutido; só o dev mexe
  nas opções (§6). O zip não leva `options.txt` nem `config/`.
- **O jogador recebe o padrão do jogo**, e isso tem três consequências:
  - **A música do Minecraft toca**: os biomas não têm o efeito `music`. São os 5 JSON de
    `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/`, com `fog_color`, `sky_color`, `water_color`,
    `water_fog_color`, `mood_sound` e `particle`, e o `ambient_sound` só nas terras vulcânicas. As fotos e os vídeos tiveram a música em
    0, então ninguém ouviu o pack como o jogador vai ouvir. ⇒ É uma pergunta para a frente do som.
  - **O brilho é do jogador**: o gamma vai de 0 a 1 (o padrão é 0,5). O terror da noite depende disso, e o pack não trava o brilho sem
    código.
  - **A tela de acessibilidade** aparece na primeira abertura, como no jogo.
- **PROPOSTA de opções padrão sem atropelar o jogador:**
  - o **YOSBR** ("Your Options Shall Be Respected": LGPL-3.0; Fabric; 1.20.1; https://api.modrinth.com/v2/project/yosbr) copia
    `config/yosbr/options.txt` e as configs dos mods só quando o arquivo não existe;
  - ou um `preLaunch` nosso no núcleo, que faça o mesmo;
  - não pôr `options.txt` nem `iris.properties` soltos em `overrides`: o app reaplica os overrides em cada atualização e apaga a escolha
    do jogador (conhecimento geral sobre os overrides; a conferir no passo 8 do §7.2). O outro pack desta máquina traz o `.zip.txt` do
    shader pronto, pelo que indica a data dele (§1.3).

---

## 9. O que o zip da Alpha precisa (PROPOSTA)

1. **Os nossos mods como projetos da CurseForge** (§1.3). As saídas, para o dono escolher:
   - **A:** um projeto só, o "Devils Den", com os 6 mods dentro do jar (o jar-in-jar do Loom, `include`). Uma página e uma moderação.
     A provar no build.
   - **B:** um projeto por mod. Seis páginas, seis moderações.
   - **C:** pedir a entrada na lista de terceiros. É o caminho de mod de fora, não o nosso.

   **O padrão proposto é a A.**
2. **O manifest**:
   - a Fabric API 306612/9295874;
   - o Sodium 394468/6260639 e o Iris 455508/6258195;
   - o shader pack pelo projeto, como o 627557 do outro pack (a licença e a escolha são da frente dos gráficos);
   - os mods do som, se a frente do som escolher algum;
   - o YOSBR;
   - o `minecraft.recommendedRam`, só depois do passo 7 do §7.2; a unidade se confere pelo export do passo 8.
3. **Os overrides**:
   - `mods/` só enquanto a saída do item 1 não existir;
   - `config/yosbr/...` com o `options.txt` do degrau padrão, o `iris.properties` com `enableShaders=false` no primeiro início (o
     jogador escolhe o degrau), o `sodium-options.json` e o `.zip.txt` do shader com o degrau.
4. **O `lab/monta_modpack.py`**, que é da outra sessão:
   - a lista `MODS`;
   - a versão do jar (hoje fixa em 0.1.0);
   - a lista de arquivos do manifest;
   - os overrides extras;
   - a RAM recomendada;
   - **a trava de que o jar é do commit atual**;
   - e o commit dele no Git, combinado antes com a dona.
5. **O nome e o número da versão** (a Alpha jogável) e as notas, pela regra de `docs/curseforge/00-curseforge.md` (as versões são os
   lançamentos dos trailers).
6. **A ordem**: o conserto da guarda (§4.2), depois a prova no dev com o Sodium e o Iris, depois a B5 curta, a saída do item 1, o zip, a
   instalação limpa (§7), o sim do dono e o envio.

---

## 10. Riscos

1. **ALTO: as cancelas, os fios e os aviões somem com o shader** (§4.2). A prova é uma rodada; o conserto, uma linha.
2. **ALTO: a moderação.** Os jars em `overrides/mods` contrariam a regra escrita, e a página dá 404 depois de 20 dias (§1.3).
3. **ALTO na 680M: o desenho dos veículos.** São 2 a 4 desenhos por veículo, sem nível de detalhe, até 128 blocos, dobrados pela sombra,
   e o FPS nunca foi medido (§3.4, §5.3). Uma avenida parada põe centenas na tela.
4. **MÉDIO: a jogabilidade some com o shader.** A névoa da manhã, das tempestades e das cinzas pode sumir com um pack de terceiros (§4.3).
5. **MÉDIO: o zip velho.** O script empacota o jar que estiver na pasta, sem conferir o commit; os de hoje são de 06/11 (§1.2).
6. **MÉDIO: o script e o doc do pacote fora do Git**, e com outra sessão como dona (§1.2): a briga de arquivo com as frentes da Alpha.
7. **MÉDIO: a RAM e a VRAM sem medida.** Os guardados contam itens; são 319,5 MB de textura de veículo, com 1 GB reservado na GPU
   integrada; e a página promete 6 GB (§5.3).
8. **BAIXO a MÉDIO: o Sodium 0.5** pode mudar a luz da face rente da ferrovia, o sorteio da variante e os translúcidos (§4.4).
9. **BAIXO: a linha do 1.20.1 está congelada.** O Sodium 0.5.13 e o Iris 1.7.6 são os últimos, de 03/2025: nada de conserto novo, mas
   também nada de mudança no caminho.
10. **BAIXO: o padrão do jogador.** Ele ouve a música do Minecraft e controla o brilho; nada disso aparece nas fotos (§8).

## 11. Perguntas ao dono

1. A CurseForge respondeu sobre o arquivo de 30/10 (aprovado, recusado ou em análise)? Só ele vê o painel e o e-mail.
2. Os nossos mods na CurseForge: um projeto só com os 6 dentro (a A, o padrão proposto), um por mod (a B) ou outro caminho?
3. O nome e o número da versão da Alpha jogável, e se ela substitui a 1.0.x na página.
4. Pode clicar o "Import" no app para o teste da instalação limpa (2 min), ou autoriza o agente a fazer pelo controle do computador?
5. A música do Minecraft fica, sai ou é trocada? (Toca a frente do som.)
6. Mod de desempenho além do Sodium (o ImmediatelyFast, que junta os desenhos; o Lithium; o FerriteCore; o ModernFix; o Entity
   Culling): pode entrar o que a medida provar, sem defeito na foto? O padrão proposto é sim, um por vez e medido.
7. No primeiro início, o jogador começa sem shader e escolhe o degrau, ou começa num degrau médio? O padrão proposto é sem shader.
8. Registro: o catálogo do modpack ainda diz "nenhum mod" (03/10/2026), e o zip tem 6. O agente corrige pelo medido, se o dono não
   disser o contrário.

## 12. Fontes

**Do projeto:** `docs/design/03-alpha-jogavel.md` · `docs/arquitetura/04-os-mods-do-pack.md` · `docs/arquitetura/01-ambiente.md` ·
`docs/arquitetura/05-ferramentas-de-teste.md` · `docs/arquitetura/07-a-atmosfera.md` · `docs/arquitetura/09-os-carros.md` ·
`docs/arquitetura/10-a-ferrovia.md` · `docs/arquitetura/13-os-avioes.md` · `docs/aprendizados/a-face-paralela-pega-a-luz-do-vizinho.md` ·
`docs/curseforge/00-curseforge.md` · `docs/curseforge/01-o-pacote.md` · `docs/curseforge/02-pagina-e-texto.md` ·
`docs/modpack/00-catalogo.md` · `docs/design/estudos/rota-nova/plano.md` · `docs/design/estudos/rota-nova/levantamento-veiculos.md` ·
`docs/design/estudos/m4a2/critica.md` · `lab/monta_modpack.py` · `lab/fonte_mc.py` · `lab/video/rodar_jogo_do_video.ps1` ·
`mods/settings.gradle` · `mods/gradle.properties` · `mods/build.gradle` · os `build.gradle` e os `fabric.mod.json` de cada mod ·
os 5 `*.mixins.json` e os 9 mixins · `Ceu.java` · `DevilsDenAtmosferaClient.java` · `ParticulaAoVento.java` ·
`DevilsDenTerraClient.java` · `DevilsDenRuinasClient.java` · `GuardaDoQuadro.java` · `CancelaRenderer.java` · `FiosRenderer.java` ·
`CamadasDaEnergia.java` · `ModelosDosTrilhos.java` · `DevilsDenCarrosClient.java` · `CarroRenderer.java` · `ModelosDosCarros.java` ·
`ModeloDoCarro.java` · `DevilsDenDecoracaoClient.java` · `ExecutorRoteiro.java` · `Rodovias.java` · `Mobiliar.java` · `Frota.java` ·
os 142 `.bbmodel` · os biomas da Terra.

**Da máquina (lidos em 19/11/2026):**
- `C:\Users\pedro\.devilsden-build\run\options.txt` e os das pastas `-d3-*` e `-video`;
- `C:\Users\pedro\.devilsden-build\curseforge\` (os 3 zips);
- `C:\Users\pedro\.devilsden-build\mods\*\libs\`;
- `C:\Users\pedro\.devilsden-build\integrador\rodada_em.sh` e `rodada.sh`;
- `C:\Users\pedro\.devilsden-build\gradle-projeto\loom-cache\projects\dev\launch.cfg`;
- os logs `saida_d3-*` das rodadas de 10 a 13/11/2026;
- `C:\Users\pedro\AppData\Local\Programs\CurseForge Windows\`;
- `C:\Users\pedro\curseforge\minecraft\Install\` (as versões e os Javas);
- a instância "Chocolate Edition Minecraft" (o `minecraftinstance.json`, o `manifest.json`, `logs\instance_audit.txt`,
  `shaderpacks\` e `config\oculus.properties`);
- o WMI (a CPU, a GPU e a RAM);
- o `java -XX:+PrintFlagsFinal`;
- a memória (`curseforge-modpack`, `pedido-alpha-jogavel`, `duas-instancias-do-minecraft`, `instancia-do-jogo-separada`,
  `java-do-build`, `vaga-um-build-por-vez`).

**Do jogo e da Fabric API (`lab/fonte_mc.py`):** `FogRenderer.java:45`, `:204` · `GameRenderer.java:938` ·
`ClientLevel.java:607`, `:617`, `:663` · `Block.java:423` · `LevelRenderer.java:1092`, `:1132`, `:1136`, `:1205`, `:1236-1237` ·
`MultiBufferSource.java:40-55` · `RenderBuffers.java:16-35` · `Options.java:194`, `:198`, `:335-342`, `:383`, `:703`, `:1027-1042` ·
`KeyboardHandler.java:183-186` · `Minecraft.java:1264` · `MinecraftServer.java:481-483` ·
`net/fabricmc/fabric/mixin/client/rendering/WorldRendererMixin.java:62-73`.

**Da web (consultada em 19/11/2026):**
- o Modrinth:
  - https://api.modrinth.com/v2/project/sodium/version (1.20.1);
  - https://api.modrinth.com/v2/project/sodium/version/mc1.20.1-0.5.13-fabric;
  - https://api.modrinth.com/v2/project/iris/version (1.20.1);
  - https://api.modrinth.com/v2/project/indium/version;
  - https://api.modrinth.com/v2/project/fabric-api/version;
  - https://api.modrinth.com/v2/project/yosbr;
  - https://api.modrinth.com/v2/project/sodium/version (1.21, a 0.6.0 beta 1);
  - https://modrinth.com/mod/foggypalegarden;
- a meta da Fabric: https://meta.fabricmc.net/v2/versions/loader/1.20.1;
- a CurseForge:
  - https://www.curseforge.com/minecraft/mc-mods/sodium/files/6260639;
  - https://www.curseforge.com/minecraft/mc-mods/irisshaders/files/6258195;
  - https://www.curseforge.com/minecraft/modpacks/devils-den (404);
  - https://www.curseforge.com/projects/1774805 (404);
  - https://support.curseforge.com/support/solutions/articles/9000197908;
  - https://support.curseforge.com/en/support/solutions/articles/9000197912;
  - https://blog.curseforge.com/curseforge-april-newsletter-inzoi-modding-hogwarts-winners;
- o Iris, no ramo 1.20.1, em `https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/`:
  - `src/main/java/net/irisshaders/iris/mixin/MixinLevelRenderer.java`;
  - `src/main/java/net/irisshaders/iris/mixin/MixinFogRenderer.java`;
  - `src/main/java/net/irisshaders/iris/shadows/ShadowRenderer.java`;
  - `src/sodiumCompatibility/java/net/irisshaders/iris/compat/sodium/mixin/shadow_map/MixinSodiumWorldRenderer.java`;
  - `src/main/java/net/irisshaders/iris/shaderpack/properties/PackShadowDirectives.java`;
  - `src/main/java/net/irisshaders/iris/uniforms/FogUniforms.java`;
  - `src/main/java/net/irisshaders/iris/api/v0/IrisApi.java`;
  - `src/main/java/net/irisshaders/iris/api/v0/IrisApiConfig.java`;
- o bug do jogo: https://bugs-legacy.mojang.com/browse/MC-278464.

**O que não foi feito:**
- nenhum build e nenhum jogo aberto;
- o código do Sodium não foi lido: a névoa no chunk e a "Fog Occlusion" vêm de terceiros e são "a conferir";
- o painel de autor da CurseForge não foi visto;
- a pasta `_Produtor de Conteúdo LinkedIn/` não foi lida (a regra do dono).
