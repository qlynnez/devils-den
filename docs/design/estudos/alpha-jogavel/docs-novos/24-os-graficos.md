---
title: Os gráficos da Alpha — a base (a G0): a guarda do quadro com a sombra do Iris, o Sodium e o Iris no jogo de teste, o FPS e as regressões
atualizado: 20/11/2026
cobre: a base dos gráficos da Alpha jogável (a frente G0, 20/11/2026): o conserto da guarda do quadro das Ruínas (bloco/ContaDaGuarda, a conta pura, e client/GuardaDoQuadro, os eventos; o teste ContaDaGuardaTest) e a prova dele com a sombra do Iris (o roteiro alpha-g0-sombra, antes e depois); a chave -Pdevilsden.render do mods/dev/build.gradle (o Sodium 0.5.13 e o Iris 1.7.6 do cache local no runClient, as bibliotecas aninhadas do Iris, o run/ de cada configuração); o FPS das 3 cenas da E1 com cada um contra a base (o roteiro alpha-g0-fps, a trava maquina-sozinha); as regressões lado a lado (o roteiro alpha-g0-fotos: a luz da via, a variante do trilho, os translúcidos, as águas tingidas, a neblina da manhã, a tempestade de areia, o céu fechado, o tremor, os carros com a escala −1, a noite igual, a criatura); o como medir de novo e o que fica para a G1 (o shader) e a G3 (os degraus)
---

# Os gráficos da Alpha: a base (a frente G0, 20/11/2026)

O pedido do dono está em [[../design/03-alpha-jogavel]]: "da gente adicionar gráficos mais realistas e o jogador ser capaz de controlar
como se fosse um videogame da vida real [...] do mais realista ao mais básico" (`:91-94`). A G0 é a base que os outros pedem: a G1 (o
shader "Devils Den Shaders", do Photon `b7a37418`) e a G3 (o menu "Qualidade gráfica" com os 5 degraus) partem daqui. A G0 não muda
nenhuma opção do jogador e nada dela entra no pacote: o Sodium e o Iris entram no jogo de teste, atrás de uma chave, para medir e para
achar o que quebra. A lista executável é a `docs/design/estudos/alpha-jogavel/lista-g0.md`; o pedido, `pedidos/G0.md`; o plano, a 2.4 do
`plano.md`. Tudo além das palavras do dono é **PROPOSTA do agente**.

## 1. A guarda do quadro e a sombra do Iris

### 1.1 O defeito (FATO, lido no código de cada um)

A guarda (desde o M4A1a) deixa os desenhistas que pedem `shouldRenderOffScreen` (a cancela, os fios dos postes e das torres, os aviões)
desenharem uma vez por quadro e só no campo de visão: o jogo os põe nas duas listas de BE, e a lista global não passa pelo frustum. Até a
G0, o conjunto dos desenhados só se limpava no `WorldRenderEvents.START` (o começo do `renderLevel`). A cadeia com o Iris:

1. o Fabric dispara o `START` na cabeça do `renderLevel` e o `AFTER_SETUP` no RETURN do `setupRender`, com o frustum que o `setupRender`
   recebeu (o `WorldRendererMixin` do fabric-rendering-v1 3.0.10, o da Fabric API 0.92.12: o `afterTerrainSetup` faz
   `context.setFrustum(frustum)` com o parâmetro);
2. no jogo, o `renderSky` vem antes do `setupRender` (`LevelRenderer.java:1132` e `:1136`, pelo `lab/fonte_mc.py`);
3. o Iris 1.7.6 desenha a sombra no `INVOKE` do `renderSky` (o `iris$renderTerrainShadows` do `MixinLevelRenderer`, lido no jar do cache
   pelo `javap`): antes do `setupRender` principal;
4. a sombra chama o `setupRender` com o frustum DELA (o `ShadowRenderer.renderShadows` chama o `invokeSetupRender` do accessor); com o
   Sodium, o `setupRender` é o `@Overwrite` do Sodium, e o `@Inject` do Fabric no RETURN continua: o `AFTER_SETUP` dispara na sombra;
5. com a sombra dos BEs ligada no pack (o `shouldRenderBlockEntities`; no Photon, a opção `BLOCK_ENTITY_SHADOWS`, só no perfil ULTRA), a
   sombra desenha os BEs comuns e os globais pelo `SodiumWorldRenderer` (o `MixinSodiumWorldRenderer` do Iris: o `renderBlockEntities` e o
   `renderGlobalBlockEntities`), cada um pelo `BlockEntityRenderDispatcher.render`, que chama o nosso desenhista;
6. a guarda marcava o BE na sombra, e na passada principal o segundo pedido era negado: **na imagem, só a sombra** da cancela, dos fios e
   dos aviões (os carros não passam pela guarda: desenham-se na sombra e na imagem).

### 1.2 O conserto

**Uma passada por `setupRender`.** A conta foi para a `ContaDaGuarda` (`mods/ruinas/src/main/java/com/devilsden/ruinas/bloco/`, pura: o
teste a roda sem o jogo; o conjunto do cliente não entra nos testes): o `comecarQuadro()` (o `START`: ninguém desenhado, nenhum campo de
visão), o `comecarPassada(campo)` (o `AFTER_SETUP`: ninguém desenhado NA PASSADA, o campo de visão dela) e o `desenhar(quem, caixa)` (só o
1º pedido de cada BE na passada, e só com a caixa no campo de visão dela; sem campo, desenha). A `GuardaDoQuadro` (o cliente) só liga os
dois eventos à conta; a assinatura do `desenhar(BlockEntity, AABB)` não mudou (a cancela, os fios e o `CarroRenderer` chamam igual).

- **Sem o Iris** nada muda: nada desenha BE entre o `START` e o `AFTER_SETUP`, e a proteção contra o desenho duplo do jogo continua.
- **Com o Iris:** a sombra é uma passada (o frustum da sombra decide: o avião fora da tela ainda faz sombra na tela), e a imagem é outra (o
  frustum da câmera decide).
- **O teste** (`ContaDaGuardaTest`, 5 casos): sem shader, uma vez por quadro em 3 quadros seguidos; o campo de visão da passada decide;
  com a sombra, o BE desenhado na sombra é desenhado de novo na imagem e o pedido repetido na mesma passada é negado; o quadro novo esquece
  o campo de visão do anterior; e o cliente liga o `AFTER_SETUP` a uma passada nova (o teste lê o código, como o `LuzDaViaTest`).
- **A alternativa que NÃO foi preciso:** o `IrisApi.getInstance().isRenderingShadowPass()` numa ponte no `devilsden_graficos` (o `modCompileOnly`
  do Iris). O conserto pelo evento do Fabric não pede dependência nenhuma nas Ruínas.

### 1.3 A prova no jogo (20/11/2026, 22:03 e 22:09)

O roteiro `alpha-g0-sombra` duas vezes, com os mesmos passos num mundo novo (`teste_alpha_g0_sombra`, a semente 20261003, às 9h: o sol
mais baixo, as sombras compridas): o Iris com o Photon cru `b7a37418` e a sombra dos BEs ligada (`BLOCK_ENTITY_SHADOWS=true` no
`shaderpacks/photon-b7a37418.zip.txt`; o Photon só a liga no perfil ULTRA). ANTES: um worktree congelado no WIP `6b51d962` (a chave do
dev, sem o conserto), com a pasta de build própria; DEPOIS: o ramo `alpha-g0`. A prancha:
`docs/design/estudos/alpha-jogavel/g0-sombra-antes-depois.jpg`.

| a cena | antes do conserto | depois |
|---|---|---|
| um avião na posição (`dd aviao ir posicao 0 diagonal 45 16`) | **só a sombra do avião no pátio; o avião some** | o avião e a sombra dele |
| a cancela da passagem de nível, de lado e de longe (`dd ferrovia ir passagem 0`) | a lança e a cruz da passagem somem; a sombra da cruz fica no asfalto | a lança, a cruz e as sombras |
| os fios do poste de metal (`dd energia ir poste 100 lado 16 4`) | o fio some (o poste, que é bloco, fica) | o fio e o poste |

Nenhum erro no log das duas rodadas. As mesmas 3 coisas aparecem, sem shader, com o Sodium e com o Iris (as fotos da seção 4), e com o
Photon cru ao meio-dia no `alpha-g0-fotos`.

## 2. O Sodium e o Iris no jogo de teste

### 2.1 A chave `-Pdevilsden.render`

O `mods/dev/build.gradle` põe os dois no `runClient` só com a chave (o `rodada_em.sh` passa ao Gradle todo argumento que começa com `-`):

    bash .../rodada_em.sh <worktree> <pasta de build> -Pdevilsden.render=sodium <roteiro>   (só o Sodium)
    bash .../rodada_em.sh <worktree> <pasta de build> -Pdevilsden.render=iris <roteiro>     (o Sodium e o Iris)

- **Os jars vêm do cache local** `C:\Users\pedro\.devilsden-build\cache-mods\` (um por pasta, o `manifesto.json` com o sha512 conferido
  contra o Modrinth; o sim do dono aos downloads em 20/11/2026, ~14:30), pelo `modLocalRuntime files(...)`. Nenhum repositório remoto: o
  build segue `--offline`. Sem a chave, o jogo de teste é o de sempre, e o trem nunca a passa.
- **O Loom (1.18.4) TIRA os jars aninhados** do mod que ele remapeia (o `ModProcessor.stripNestedJars`, lido no jar do Loom: o `jars` sai
  do `fabric.mod.json` do remapeado). Os módulos da Fabric API que o Sodium e o Iris aninham já vêm da `fabric-api` do projeto; as 3
  bibliotecas do Iris (o `glsl-transformer` 2.0.1, o `antlr4-runtime` 4.13.1 e o `jcpp` 1.4.14) entram pelo `localRuntime`, lidas de
  dentro do próprio jar do Iris (o `zipTree`). Sem elas, o Iris não compilaria nenhum shader.
- **O `run/` de cada configuração** (fora do Git; o lote da G0 o prepara antes de cada rodada): o `config/iris.properties`
  (`enableShaders=false` para o Iris sem shader; `enableShaders=true` e `shaderPack=photon-b7a37418.zip` para o shader cru;
  `disableUpdateMessage=true`), o `shaderpacks/photon-b7a37418.zip` (a cópia do cache) e o `shaderpacks/photon-b7a37418.zip.txt` (as opções
  do pack: `BLOCK_ENTITY_SHADOWS=true`). O Sodium fica com o `config/sodium-options.json` de fábrica (o jogo o cria).
- **O que não muda:** o pacote (o Sodium e o Iris entram pelo manifesto da CurseForge, nunca o jar no zip: a P0 e a P1), os nossos mods
  (nenhuma dependência nova; a ponte do Iris, se um dia precisar, mora no `devilsden_graficos`).
- **O `run/options.txt`:** a pasta de build nova não tem um, e o jogo abre numa janela de 854 × 480 (a 1ª base da G0 deu 918 FPS no ermo,
  contra os 462 da E1 na tela cheia: descartada). Para medir contra a base, o `options.txt` da base da E1 (a tela cheia de 1.920 × 1.200,
  o Detalhado, as nuvens detalhadas, 12 chunks) vai antes para o `run/`.

### 2.2 O LWJGL do dev e a janela do Sodium (a lição, 20/11/2026)

> ⚑ **O Loom sobe o LWJGL do dev para o 3.3.2 quando o Gradle roda no Java ≥ 19.**

- **O que aconteceu:** na 1ª rodada com a chave (20/11/2026, 16:54 e 16:55), o Sodium abriu na área de trabalho do dono a janela modal
  "Sodium Renderer - Unsupported LWJGL" ("Installed version: 3.3.2-snapshot / Required version: 3.3.1"), e o jogo fechou. A fila parou na
  hora; o dono viu a janela.
- **Por quê** (lido nos jars): o `LWJGL3UpgradeLibraryProcessor` do Loom 1.18.4 troca o LWJGL de todo run para o 3.3.2 quando o Java da
  conta é o 19 ou mais novo e o LWJGL do jogo (o 3.3.1 do 1.20.1) não o suporta; a conta usa o `JavaVersion.current()` (o
  `getTargetRuntimeJavaVersion` do `MinecraftLibraryProvider`): o Java do GRADLE, o 25 que o Loom 1.18 exige
  ([[../aprendizados/gradle-no-25-mod-no-17]]), e não o 17 em que o jogo roda. O LWJGL 3.3.2 diz "3.3.2-snapshot" no `Version.getVersion()`
  (a pasta `%TEMP%\lwjgl_pedro\3.3.2-snapshot` que a E1 achou). O Sodium 0.5.13 só aceita o 3.3.1 (o `PreLaunchChecks`, a checagem 2561 do
  `BugChecks`) e mostra a janela pelo `PlatformHelper.showCriticalErrorAndClose`.
- **O caminho (aceito pelo integrador):** com a chave, o client roda com `-Dsodium.checks.issue2561=false`, a propriedade que o próprio
  Sodium lê (`sodium.checks.` + o nome da checagem; provado com um Java mínimo contra o jar: falso com ela, verdadeiro sem ela). As 143
  referências do Sodium e as 190 do Iris ao LWJGL existem no 3.3.2 (conferidas classe a classe nos jars do cache). **A vigia** do lote da G0
  acha o java do jogo pela pasta de build e o MATA antes da checagem se a propriedade faltar. As outras janelas do Sodium não valem nesta
  máquina: o driver Intel ou NVIDIA velho (a placa é AMD), o RivaTuner velho e o ASUS GPU Tweak III (nenhum dos dois roda).
- **O que ficou de fora:** o LWJGL 3.3.1 no dev, pela propriedade `fabric.loom.runtimeJavaCompatibilityVersion=17` do Loom: os natives do
  3.3.1 não estão no cache do Gradle (só os do 3.3.2), e o build é `--offline`. Fica o 3.3.2 (a decisão do integrador; o WAV da E1 usa o
  OpenAL dele).
- **O jogador está a salvo:** o launcher roda o LWJGL 3.3.1 do 1.20.1, e a checagem passa calada. As janelas que sobram são as do próprio
  Sodium para qualquer jogador (o driver velho, o RivaTuner velho).

## 3. O FPS

**A medida** (20/11/2026, das 19:35 às 20:15; o roteiro `alpha-g0-fps`, que é o `e1-fps-base` passo a passo, com a criatura desligada; o
worktree da G0 no `c4085174`; um mundo novo por configuração, `teste_alpha_g0`, a semente 20261003; a 680M, a tela cheia de 1.920 × 1.200,
12 chunks, Detalhado, as nuvens detalhadas, o `options.txt` da base da E1; **com a trava `maquina-sozinha`**: nas 85 amostras do retrato da
máquina durante as 4 rodadas, nenhum outro java com CPU). 60 s cada; o FPS médio, e entre parênteses contra "sem nada" da mesma noite:

| a cena | o modo | a base da E1 (08:48) | sem nada | o Sodium 0.5.13 | o Iris 1.7.6, sem shader | o Photon cru (a sombra dos BEs) |
|---|---|---|---|---|---|---|
| (a) o ermo ao meio-dia | livre | 462,1 | 530,6 | 685,4 (+29%) | 674,0 (+27%) | 44,9 (−92%) |
| (a) | jogador | 59,8 | 59,7 | 59,7 | 59,7 | 38,1 |
| (b) a avenida com veículos, ao meio-dia | livre | 65,9 | 68,3 | **264,6 (+287%)** | 242,7 (+255%) | 28,3 (−59%) |
| (b) | jogador | 41,0 | 45,3 | **59,8** | 59,6 | 18,4 |
| (c) a avenida à meia-noite, com a tempestade | livre | 61,7 | 69,6 | **261,8 (+276%)** | 246,9 (+255%) | 29,1 (−58%) |
| (c) | jogador | 38,4 | 44,5 | **59,9** | 59,7 | 18,4 |

| a avenida (b), ao meio-dia | sem nada | o Sodium | o Iris, sem shader | o Photon cru |
|---|---|---|---|---|
| livre: a mediana, o p99 e o 1% mais lento | 14,25; 28,83; 33,51 ms | 3,59; 6,15; 6,89 ms | 3,99; 6,13; 6,91 ms | 36,09; 52,15; 57,27 ms |
| livre: a placa no quadro (o "GPU: N%" do jogo) | 67,5% (~9,6 ms) | 65% (~2,3 ms) | 69% (~2,8 ms) | 96% (~34,6 ms) |
| jogador: o p95 e o 1% mais lento | 31,37 ms; 46,68 ms (21 FPS) | 23,73 ms; 27,53 ms (36 FPS) | 23,61 ms; 26,89 ms (37 FPS) | 63,66 ms; 120,18 ms (8 FPS) |
| os chunks desenhados (a conta de cada um) | 411 | 405 | 405 | 405 |

- **O que os números dizem:** na cidade, o Sodium tira o quadro de ~14 ms para ~3,6 ms (a CPU e a placa) e o jogador passa a ver os 60
  da tela (o VSync) de dia e de noite, com o 1% mais lento de ~21 para ~36 FPS. No ermo, a máquina já sobrava. **O Iris sem shader custa
  pouco sobre o Sodium** (−3% a −8% no livre da cidade; o jogador vê o mesmo). **O Photon cru, como vem** (o perfil de fábrica, com a sombra
  dos BEs ligada para a prova da guarda), não cabe na 680M a 1.920 × 1.200: 28 a 29 FPS no livre da cidade, a placa a 96% do quadro, e o
  jogador vê 18 FPS com o 1% a 7 e 8 FPS. Os degraus de baixo (a G1: o BAIXO e o MÉDIO, o upscaling, sem a sombra dos BEs) e a G3 partem
  daqui.
- **A base de novo:** "sem nada" à noite deu de 4% a 15% acima da base da E1 (a mesma cena e os mesmos chunks; a máquina varia de uma
  hora para outra: a E1 mediu o ermo entre 428 e 465 no livre). A comparação vale dentro da mesma noite.
- **A 1ª base da G0 descartada** (16:43, 854 × 480 numa janela: a pasta de build nova não tinha o `options.txt`): o ermo deu 918 FPS.
  Guardada à parte, fora do Git.
- **Os arquivos** (fora do Git): `C:\Users\pedro\.devilsden-build-alpha-g0\resultados\fps-<config>\` (o `quadros.csv` e o `resumo.csv`
  de cada medida, as fotos das cenas, o `roteiro.log`, o `latest.log` e o retrato da máquina antes, durante e depois).
- **Os contratos:** a G3 parte destes números para os degraus (o Mínimo é o Sodium sem shader: o jogador vê os 60 na cidade); a V1 mede o
  custo da criatura com o Sodium contra a coluna do Sodium (a mesma cena, a criatura ligada).

### 3.1 A noite igual (a regra do dono)

A mesma rua da avenida à meia-noite, sem a tempestade, no brilho padrão (0,5), sem a visão noturna (a foto `g0_noite_rua`, a luma média
da imagem inteira, de 0 a 255):

| sem nada | o Sodium | o Iris, sem shader | o Photon cru |
|---|---|---|---|
| 21,57 | 21,78 (+0,9%) | 21,83 (+1,2%) | 25,29 (+17,2%) |

O Sodium e o Iris sem shader não mudam o escuro (dentro de 1,2%). O Photon cru clareia a noite em 17%: casar a noite do shader com o
alvo medido no Mínimo é a G1 ([crit-ter M4]).

## 4. As regressões

O roteiro `alpha-g0-fotos` nas 4 configurações, no mesmo mundo (`medida_alpha_g0_1`, a semente 20261003, criado na 1ª rodada e reaberto
nas outras), os lugares que o jogo achou a partir da âncora da avenida da E1 (20/11/2026, das 20:43 às 22:28). "Sem nada" rodou duas
vezes: a 1ª mostrou a vitrine da loja preta (a câmera a 6 blocos caía dentro do prédio da frente) e a água que a busca não achou; o
roteiro foi consertado (a vitrine a 2 blocos, o tanque posto à mão) antes das outras 3, e "sem nada" rodou de novo no fim, no mesmo
mundo. A comparação é foto contra foto
(a diferença média dos pixels, de 0 a 255, e a parte da imagem com mais de 30 de diferença) e de olho, nas pranchas. A prancha:
`docs/design/estudos/alpha-jogavel/g0-regressoes.jpg`; as fotos inteiras ficam fora do Git
(`C:\Users\pedro\.devilsden-build-alpha-g0\resultados\fotos-<config>\`).

| id | a regressão | o Sodium | o Iris, sem shader | o Photon cru (para a G1) |
|---|---|---|---|---|
| G0.8 | a luz da face rente da via (a divisa, de lado) | igual (a diferença média 0,6; 0,5% da imagem, as partículas e as nuvens) | igual | o sol e a sombra do shader |
| G0.9 | a variante do trilho (ao longo) | igual: as mesmas peças nos mesmos lugares (0,65; 0,3%) | igual | idem |
| G0.10 | os translúcidos (a vidraça trincada; a vitrine furada da loja) | igual (0,8 e 0,4; 0,2% e 0,1%) | igual | o vidro com a luz do shader |
| G0.11 | as águas tingidas (um tanque posto à mão no ermo: a busca a 32 chunks da Floresta Morta não achou nenhuma) | a contaminada oliva e a radioativa verde, como sem nada (0,9; 0,2%) | igual | as mesmas cores |
| G0.12 | a neblina da manhã (6h, o ermo) | **fica**: a vista fecha na mesma cor (1,45; 0,6%: as nuvens) | fica | **some**: o céu limpo do Photon |
| G0.13 | a tempestade de areia (9 blocos) e o depois | **fica** (0,2; 0,1%); 1 s e 10 s depois do `clima parar`, tudo de volta, nenhum chunk faltando (0,95; 0,3%) | fica | **some**: o deserto limpo |
| G0.14 | o céu fechado dos raios secos | **fica**: o cinza escuro | fica | **some**: o céu azul com nuvens |
| G0.15 | o tremor (o `gravar` de 3 s, o deslocamento entre quadros pela correlação de fase) | treme: 27 de 30 pares, até 8 px, a média 3,8 px (sem nada: 27 de 29, 7 px, 3,7 px) | treme: 27 de 29, 8 px, 3,9 px | treme: 28 de 29, 11 px, 5,5 px |
| G0.16 | **os carros desenhados com a escala −1** | **iguais**: inteiros, a ferrugem, os faróis, nada do avesso (a 0.5.13) | ⚠ **AS CAMADAS DE CIMA SOMEM** (abaixo) | ⚠ idem |
| G0.17 | a noite igual | +0,9% (a seção 3.1) | +1,2% | +17,2% |
| G0.18 | a criatura (a vitrine da V1, com a visão noturna) | inteira, igual (a foto difere em 12%: as nuvens da noite, que o Sodium cobre de névoa) | inteira, igual | inteira |
| — | a cancela, os fios e o avião ao meio-dia (os nossos desenhistas com a guarda) | à vista (0,4 a 0,55; 0,1%) | à vista | à vista, com a sombra |

- ⚠ **O achado da G0: com o Iris instalado, mesmo SEM shader, os veículos perdem as camadas de cima.** O carro perde a ferrugem e os
  faróis; o avião perde as linhas e a sujeira das chapas; o caminhão da escada perde a pintura laranja. Fica só a 1ª passada (a pintura
  de base). Com o Sodium sozinho, tudo aparece. O `CarroRenderer` desenha cada veículo em 2 a 4 passadas coplanares de
  `RenderType.entityCutoutNoCull(textura)`, uma textura por passada (a pintura, a pintura 2, os detalhes do vidro, a ferrugem ou o destroço
  e o queimado: o levantamento do cliente, §3.4). FATO, lido no jar: o Iris liga sempre, com ou sem shader, a sua fila de desenho de
  entidades (o `FullyBufferedMultiBufferSource` do `batchedentityrendering`, aberto no começo de todo `renderLevel`), que junta os desenhos
  e os separa por tipo de transparência (o OPAQUE antes do OPAQUE_DECAL). **A leitura (PROPOSTA, a provar):** a fila troca a ordem das
  passadas, e a camada que vem por cima, na mesma profundidade, perde para a de base. **O conserto é do dono do `CarroRenderer`** (o
  Carros, outra família). Os caminhos a medir: as camadas assadas numa textura só por variante (uma passada); as passadas de cima num tipo de
  decalque, que o Iris desenha depois do opaco; ou um afastamento mínimo das camadas de cima (cuidado com a lição `o-decalque-no-ar`). Até
  lá, **todo degrau com o Iris (o pack leva o Iris para todos) mostra os veículos limpos**: contra o "~200 anos em todo material" do dono.
- **As nuvens de longe somem na névoa com o Sodium** (o desenhista de nuvens dele as cobre com a neblina; sem nada, a parte de baixo das
  nuvens fica à vista na névoa cinza do ermo): uma diferença de vista, não um defeito; a G3 e a G1 escolhem.
- **O Photon cru apaga a Atmosfera inteira** (a neblina da manhã, a areia, o céu fechado): o previsto no plano (2.4: "um pack que desenhe
  a própria névoa apaga"). Ler os uniforms `fogStart`, `fogEnd`, `fogColor` e o `skyColor` no "Devils Den Shaders" é a G1.

## 5. O que fica para as outras frentes

- **Os veículos sem as camadas de cima com o Iris** (G0.16): o conserto no `CarroRenderer` (o Carros) e a foto de novo com o Iris; até
  lá, a P1 e a página não podem prometer os veículos enferrujados com o pack inteiro.
- **A Atmosfera debaixo do shader** (a neblina da manhã, a areia, as cinzas, o céu fechado) e **a noite do shader** (+17% com o Photon cru):
  a G1.
- **Os degraus** (a G3): o Mínimo com o Sodium sozinho dá os 60 FPS da tela na cidade; o Photon cru de fábrica não cabe na 680M.
- **A criatura com o Sodium** (a V1): a coluna do Sodium da seção 3 é a base dela.
- **O javadoc do `CarroRenderer`** (`mods/carros/src/client/java/com/devilsden/carros/client/CarroRenderer.java:49`) ainda avisa que a guarda
  pula o segundo desenho com um mod de sombras: deixou de valer com a G0 (o Carros, outra família).

## 6. Como medir de novo

- **O FPS** (só com a máquina sozinha): o `options.txt` da base da E1 no `run/` da pasta de build (a tela cheia); para o Iris, o
  `config/iris.properties` de cada configuração (a seção 2.1); e, para cada uma, uma chamada:

      bash .../maquina_sozinha.sh <frente> bash .../rodada_em.sh <worktree> <pasta de build> [-Pdevilsden.render=sodium|iris] alpha-g0-fps

  A G0 rodou as 4 seguidas por um lote fora do repo (`C:\Users\pedro\.devilsden-build-alpha-g0\g0_lote.sh`: prepara o `run/`, chama o
  `rodada_em.sh`, guarda as saídas por configuração e tira o retrato da máquina como a base da E1) e uma vigia (`vigia.ps1`, a seção 2.2).
- **As regressões:** o `alpha-g0-fotos` nas 4 configurações, no mesmo mundo `medida_alpha_g0_1` (apagado antes da 1ª); a prova da guarda,
  o `alpha-g0-sombra` com o Photon e a sombra dos BEs ligada.
- **Nenhum log com erro:** nas 4 rodadas do FPS, nenhum ERROR nem FATAL além da autenticação do dev (o 401 de sempre), nenhum erro de
  mixin, nenhum "Invalid rotation" nem "Failed to load model".

## 7. O menu "Qualidade gráfica" (a G3, 21/11/2026)

O pedido do dono: "o jogador consiga configurar a qualidade dos gráficos que ele quer dentro do jogo, do mais realista ao mais básico", como
"qualquer jogo que você baixa hoje na Steam" (`:91-94`). A G3 é o mod `devilsden_graficos` (`mods/graficos`, só cliente): o botão e a tela,
os 5 degraus, a 1ª abertura, as pontes do Sodium e do Iris, a entrega do shader e os padrões pelo YOSBR. A lista executável é a
`docs/design/estudos/alpha-jogavel/lista-g3.md`; o pedido, `pedidos/G3.md`. Tudo além das palavras do dono é **PROPOSTA do agente**.

### 7.1 Os 5 degraus

Os valores de partida da 2.4 do plano (o `Degrau`, conta pura; o `DegrauTest` confere a tabela):

| | Mínimo | Baixo | Médio | Alto | Ultra |
|---|---|---|---|---|---|
| o shader (o perfil da G1) | desligado (só o Sodium) | `BAIXO` | `MEDIO` | `ALTO` | `ULTRA` (a sombra dos veículos) |
| a distância de desenho | 6 chunks | 8 | 10 | 12 | 16 |
| os gráficos / as partículas / as nuvens | Rápidos / mínimas / não | Detalhados / reduzidas / rápidas | Detalhados / todas / rápidas | Detalhados / todas / detalhadas | idem |
| as sombras das entidades / a transição de biomas | não / 0 | não / 1 | sim / 2 | sim / 2 | sim / 3 |
| o Sodium: a chuva / as folhas / a vinheta | rápida / rápidas / não | detalhada / rápidas / sim | detalhada / detalhadas / sim | idem | idem |
| o `Desenho`: os veículos / os aviões / os fios / a cancela (blocos) | 64 / 128 / 64 / 48 | 96 / 160 / 96 / 72 | 128 / 256 / 128 / 96 | idem | 160 / 256 / 256 / 120 |

- **O terror igual para todos** (Q44, Q49): o degrau nunca escreve a distância de simulação, a distância das entidades nem o brilho (o
  `TerrorIgualTest` lê o código do cliente do mod). A noite é a do alvo medido (a G1).
- **O Mínimo não desce de 6 chunks** (FATO): o servidor só manda uma entidade ao jogador até `viewDistance × 16` blocos (`ChunkMap.java:1390`),
  e no mundo de um jogador a `viewDistance` é a distância de desenho do cliente (`IntegratedServer.java:96-100`); com 6, a criatura é vista a
  96 blocos (o `Visao.DISTANCIA` da V0), como nos outros degraus.
- **A cancela** (fora da tabela do plano) segue o fator dos veículos. **O mipmap fica de fora** (o jogo só o aplica ao sair da tela de vídeo,
  `VideoSettingsScreen.java:119-124`). **Os gráficos nunca Fabulosos** (o Iris os recusa com shader).
- **A pergunta que vai ao integrador (FATO no código, a decidir):** a criatura só tiquetea nos chunks que estão dentro da distância de desenho
  E da de simulação (o ingresso do jogador vai até a `viewDistance`, `DistanceManager.java:500-501`; o tique da entidade pede a simulação,
  `ServerLevel.java:374`). Dentro dos 96 blocos (o nascer a 24-64, a vista a 96) tudo é igual nos 5 degraus; a criatura que se afastar além
  de 96 blocos para no Mínimo (6 chunks) e anda nos outros (até 8 a 12 chunks, com a simulação de 12 do jogo). Os caminhos: fixar a
  simulação em 6 em todos os degraus (o terror igual até no longe), ou deixar como está.

### 7.2 O botão, a tela e o "Personalizado"

- **O botão "Qualidade gráfica..."** na tela de opções (a do título e a da pausa), sem mixin: o `ScreenEvents.AFTER_INIT` e o
  `Screens.getButtons` da Fabric API 0.92.12 (`BotaoNasOpcoes`). A grade do 1.20.1 não tem lugar vago (`OptionsScreen.java:60-84`): o
  "Concluído" vira dois na mesma linha (o nosso à esquerda, o "Concluído" à direita, 150 cada).
- **A tela** (`TelaQualidadeGrafica`): os 5 degraus em botões grandes, o atual marcado (» Médio «) ou "Personalizado (a partir do X)", o FPS
  do momento, a dica de cada degrau (o que liga e a distância; o Ultra com "Pede placa forte"), a frase "A noite e as criaturas são iguais em
  todos os degraus", "Mais opções de vídeo..." (a tela do Sodium, `SodiumOptionsGUI.createScreen`; sem ele, a do jogo), "Ajustes finos do
  shader..." (a do Iris, `IrisApi.openMainIrisScreenObj`; sem ele, apagado) e "Concluído". O clique pede o degrau; a tela desenha
  "Aplicando..." e aplica no tique seguinte (o Iris recompila: alguns segundos de tela parada). **Aplica sem reiniciar.**
- **O "Personalizado"** (`EstadoAtual`): o degrau guardado vale enquanto as opções que ele escreve continuam como ele as deixou: as do jogo,
  as do Sodium, o shader ligado e o pacote, e as opções do shader do `.zip.txt` contra as que o Iris deixou logo depois da escolha (a tecla K,
  a tela do Iris e a de vídeo mexem nelas).
- **A escolha guardada:** `config/devilsden/graficos.json` (o degrau, as opções do shader, a hora; a `Preferencias`). Na abertura, o fator do
  `Desenho` volta ao do degrau guardado; **sem o arquivo, todos 1,0**: o jogo de teste das outras frentes não muda.
- **O comando de cliente** `ddc graficos` (a raiz `ddc`, nunca a `dd`): `ddc graficos` (o estado), `ddc graficos degrau NOME` (o mesmo caminho
  do botão), `ddc graficos tela`, `ddc graficos primeira`, `ddc graficos opcoes`. O roteiro o chama pelo passo `comando` (a Fabric intercepta o
  `sendCommand` do jogador).

### 7.3 O aplicar

O `AplicaDegrau`, no fio do cliente:
1. **as opções do jogo:** a distância, os gráficos, as partículas, as nuvens, as sombras das entidades, a transição de biomas; FATO: o
   `graphicsMode().set` não chama o `allChanged()` (`Options.java:182-195`), então ele é chamado à mão; o `save()` grava o `options.txt`;
2. **o Sodium** pela `PonteSodium` (só com o Sodium; FATO pelo `javap` no jar do cache): `SodiumClientMod.options().quality` (a chuva, as folhas,
   a vinheta) e o `writeToDisk`; a configuração só de leitura (o `isReadOnly()`, o `IllegalStateException`) vira aviso na tela, sem cair;
3. **o `Desenho`** do núcleo: o fator dos 4 tipos;
4. **o Iris** pela `PonteIris` (só com o Iris): as opções do perfil escritas no `shaderpacks/DevilsDenShaders.zip.txt` (só as chaves do
   perfil; as outras do jogador ficam), o pacote apontado para o nosso pelo código interno (`Iris.getIrisConfig().setShaderPackName`, o 1.7.6:
   a API pública não troca o pacote nem o perfil) e o `setShadersEnabledAndApply(true)` da API pública, que grava o `iris.properties` e
   recarrega (o reload lê o `.zip.txt`, o regrava com os valores em uso e refaz os chunks); o Mínimo desliga;
5. **a escolha** no `graficos.json`.

As pontes (`PonteSodium`, `PonteIris`) compilam contra os jars do cache (o `modCompileOnly` do `mods/graficos/build.gradle`, o commit do
integrador) e só se tocam com o mod carregado (o flag mora em `ModsDeFora`, fora delas: a classe-ponte nunca se carrega sem o mod). Sem os
dois, o menu, os degraus do jogo, o `Desenho` e a 1ª abertura funcionam.

### 7.4 A 1ª abertura

Sem o `graficos.json`, no 1º tique com o título à vista (e sem a tela de carregar por cima), "Escolha a qualidade gráfica" abre sobre o
título (`PrimeiraAbertura`, `TelaPrimeiraAbertura`): a placa e a sugestão (`SugestaoDaPlaca`, pelo `GlUtil.getRenderer()` e o `getVendor()`:
a integrada o Baixo, a dedicada o Alto, a de software o Mínimo, na dúvida o Baixo), o "use fones" com o botão do áudio direcional (ligado
pelo padrão do YOSBR) e os 5 degraus. **MEDIDO:** a Radeon 680M diz "AMD Radeon(TM) Graphics" (o `latest.log` das rodadas da G0) → integrada
→ Baixo. A tela não fecha com o Esc; o clique aplica o degrau inteiro, grava o áudio direcional e volta ao título. **Até a escolha, sem
shader** (o `iris.properties` do YOSBR; nada da G3 liga o shader antes do clique).

### 7.5 A entrega do shader no `preLaunch`

- **O zip dentro do jar:** o `mods/graficos/build.gradle` monta o `pack/shaderpacks/DevilsDenShaders/` (a G1) num zip reprodutível (sem as
  datas, na ordem do nome: o mesmo shader dá o mesmo hash) em `devilsden_graficos/DevilsDenShaders.zip` do jar (o `processClientResources`).
- **A cópia** (`EntregaNoPreLaunch`, a `EntregaDoShader`): no `preLaunch` (antes do jogo e do Iris; o YOSBR copia antes, no adaptador de
  linguagem dele), o zip vai para `shaderpacks/`: copiado se falta, **regravado se o SHA-256 difere**, intocado se igual; pelo arquivo
  temporário e o `move` atômico. **O `DevilsDenShaders.zip.txt` nunca é tocado.** Por que no `preLaunch`: o Iris segura o zip aberto num
  `FileSystem` até recarregar, e no Windows o arquivo aberto não se regrava. O zip do jar sem `shaders/` não se copia; nenhum erro derruba o
  jogo.
- **O pacote configurado existe?** (`PropriedadesDoIris`, só com o Iris): o `shaderPack` que não existe em `shaderpacks/` passa a ser o nosso
  (com o `enableShaders=false` se ainda não há escolha); sem o `iris.properties` (o jogo sem o YOSBR), ele nasce com o nosso, desligado e o
  aviso de atualização calado; o pacote que existe (o Photon, a pasta da G1) e o nome vazio não se tocam.

### 7.6 Os padrões pelo YOSBR (`pack/config/yosbr/`)

- `options.txt`: `version:3465` (a versão de dados do 1.20.1; sem ela, o conversor roda desde a versão 0), as opções do jogo do Baixo (o padrão
  até a escolha) e `directionalAudio:true`; nada da simulação e nenhum brilho (o padrão do jogo, 0,5).
- `config/iris.properties`: `shaderPack=DevilsDenShaders.zip`, `enableShaders=false`, `disableUpdateMessage=true`.
- A configuração do Sound Physics da S1 continua na mesma pasta, intocada. **A prova do YOSBR de verdade fica para a instalação limpa da P1**
  (o jogo de teste não o tem); na rodada da pasta nova, a cópia é feita à mão, como ele faz.

### 7.7 O FPS dos degraus (a medir: a rodada espera a vez na máquina sozinha)

O roteiro `alpha-g3-degraus` (as 3 cenas da E1 × os 5 degraus, 60 s livre e 60 s como o jogador, cada degrau aplicado pelo `ddc graficos degrau` sem reiniciar) está pronto; a medida, com a trava `maquina-sozinha`, entra aqui.

### 7.8 As provas

- **Os testes** (a vaga leve, `:graficos:test --tests 'com.devilsden.graficos.*'`): 30 de 30 (o `DegrauTest` 5, o `TerrorIgualTest` 2, o
  `PadroesDoYosbrTest` 3, o `EntregaDoShaderTest` 5, o `PropriedadesDoIrisTest` 6, o `PerfisDoShaderTest` 3, o `SugestaoDaPlacaTest` 4, o
  `PreferenciasTest` 2). O `PerfisDoShaderTest` é o contrato com a G1: os perfis BAIXO, MEDIO, ALTO e ULTRA existem no `shaders.properties`
  dela, e a sombra dos BEs só no ULTRA. O `:graficos:compileClientJava` vê as classes do Sodium e do Iris pelo `modCompileOnly` do
  `mods/graficos/build.gradle` (o conjunto client herda o compileClasspath do main: não foi preciso a configuração por conjunto).
- **A 1ª abertura numa pasta de jogo nova** (o roteiro `alpha-g3-primeira`; o `run/` vazio, só a cópia do YOSBR feita à mão; o Sodium e o Iris
  pela chave da G0): duas rodadas (21/11/2026, 01:30 e 01:51), o mesmo resultado:
  1. no `preLaunch`, "a entrega do shader: COPIADO" (o zip do jar em `shaderpacks/`, o SHA-256 igual ao do jar) e "o iris.properties
     conferido: NADA" (o do YOSBR já aponta o nosso, que acabava de chegar);
  2. antes da escolha (`ddc graficos`): "o degrau guardado: nenhum", a distância 8 (o Baixo do YOSBR), a simulação 12, as entidades 1.0, o
     brilho 0,5, **o shader desligado**, o `Desenho` em 1,0; a placa "AMD Radeon(TM) Graphics" (INTEGRADA, a sugestão o Baixo);
  3. a escolha do Baixo (`ddc graficos degrau baixo`, o mesmo caminho do botão) **sem reiniciar**: o perfil BAIXO (as 19 opções que diferem do
     padrão do pacote no `.zip.txt`, regravado pelo Iris), o shader ligado e em uso, a Chuva, as folhas e a vinheta do Sodium, o `Desenho` em
     0,75 / 0,625 / 0,75 / 0,75, o `graficos.json` gravado; o aplicar levou 7,9 s e 6,1 s na 1ª vez (o Iris recarrega o pacote) e 2,8 s e
     2,3 s na 2ª; o Mínimo, 31 ms e 25 ms (só desliga);
  4. o "Personalizado": com a distância mexida à mão (10), o estado diz "PERSONALIZADO: distância 10" e a tela "Custom (based on Low)"; o
     Baixo de novo volta a "» Low «";
  5. as fotos (`g3-telas.jpg`): a tela da 1ª abertura (a placa, a sugestão, a medida, os 5 degraus com o sugerido marcado, o "use fones" e o
     áudio direcional ligado), a tela "Qualidade gráfica" no Personalizado e no Baixo, e a tela de opções com o "Qualidade gráfica..." ao lado do
     "Concluído" (o jogo de teste em inglês: o `lang:en_us` de sempre; o pt_br está no mod).
  **A tela da 1ª abertura sobre o título:** nas duas rodadas ela não abriu, porque a pasta nova mostra antes a tela de acessibilidade do
  próprio jogo (o `onboardAccessibility`, padrão true na 1ª abertura de qualquer 1.20.1: `Minecraft.java:603-604`), e o roteiro cria o mundo
  com ela à vista; a nossa espera o título (para o jogador, ela vem depois do "Continuar" da tela de acessibilidade).
- **A troca de versão do shader** (o roteiro `alpha-g3-troca`): numa pasta com um `DevilsDenShaders.zip` de OUTRA versão (o Photon cru `b7a37418` com o nome do nosso: 9.410.863 bytes, o SHA-256
  `2889b789...`) e um `DevilsDenShaders.zip.txt` de teste (87 bytes, `9885a0f7...`), o shader desligado: na abertura (21/11/2026, 04:38),
  "a entrega do shader: REGRAVADO"; depois, o zip em `shaderpacks/` é o do jar (3.507.582 bytes, `3599704e...`, o mesmo SHA-256) e o `.zip.txt`
  está **byte a byte o mesmo** (o SHA-256 `9885a0f7...` e a data de antes, 01:55:20).
- **O log** das rodadas: nenhum ERROR do `devilsden_graficos`, nenhuma exceção do Sodium ou do Iris, nenhum erro de mixin. As linhas
  `DefaultPreprocessorListener ... error: #endif without #if` (INFO) são do pré-processador do Iris lendo o shader; o Photon cru da G0 também
  as dá (3 no `latest.log` da G0): da G1, se valer olhar.

### 7.9 O que fica para as outras frentes

- **A G1** (o shader): os perfis com estes nomes (o `PerfisDoShaderTest`); a noite de cada degrau pelo alvo do Mínimo (a luminância de cada
  degrau na 7.7); a Atmosfera debaixo do shader.
- **A V5 / o integrador** (a pergunta da 7.1): fixar ou não a simulação em 6 chunks em todos os degraus.
- **A P1** (o pacote): o YOSBR (0.1.2), o Sodium e o Iris no manifesto; o `pack/config/yosbr/` no `overrides`; a prova do YOSBR de verdade na
  instalação limpa (que o `options.txt` e o `iris.properties` cheguem e que a 1ª abertura pergunte); o `devilsden_graficos` no pacote (o
  zip do shader vai dentro dele: o `overrides/shaderpacks/` não é preciso).
- **A G0b** (os veículos com o Iris): o `CarroRenderer`; a G3 só escreve o fator do `Desenho`.
- **O texto da medida na 1ª abertura** (`devilsden_graficos.primeira.medida`, o en_us e o pt_br) diz o FPS medido aqui na 680M; a medida
  nova muda o texto.

### 7.10 Como medir de novo

- **O lote da G3** (fora do Git): `C:\Users\pedro\.devilsden-build-alpha-g3\g3_lote.sh <worktree> <BD> primeira|troca|igual|fps` (prepara o
  `run/`, a vigia da G0, o `rodada_em.sh` com `-Pdevilsden.render=iris`, as saídas em `<BD>\resultados\<tipo>\`); o `g3_tudo.sh` roda o igual,
  o fps e a 3ª 1ª abertura numa vez só da máquina sozinha; o `g3_analise.py` faz a tabela, a luminância e a prancha.
- **O FPS** (só com a máquina sozinha): `bash .../maquina_sozinha.sh G3 bash <BD>/g3_lote.sh <worktree> <BD> fps`. O roteiro
  `alpha-g3-degraus` aplica cada degrau pelo `ddc graficos degrau NOME` (sem reiniciar), do Ultra ao Mínimo em cada cena.
