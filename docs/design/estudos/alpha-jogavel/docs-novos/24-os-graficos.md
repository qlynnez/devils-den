---
title: Os gráficos da Alpha — a base (a G0) e o shader (a G1): a guarda do quadro com a sombra do Iris, o Sodium e o Iris no jogo de teste, o FPS, as regressões e o "Devils Den Shaders"
atualizado: 21/11/2026
cobre: a base dos gráficos da Alpha jogável (a frente G0, 20/11/2026): o conserto da guarda do quadro das Ruínas (bloco/ContaDaGuarda, a conta pura, e client/GuardaDoQuadro, os eventos; o teste ContaDaGuardaTest) e a prova dele com a sombra do Iris (o roteiro alpha-g0-sombra, antes e depois); a chave -Pdevilsden.render do mods/dev/build.gradle (o Sodium 0.5.13 e o Iris 1.7.6 do cache local no runClient, as bibliotecas aninhadas do Iris, o run/ de cada configuração); o FPS das 3 cenas da E1 com cada um contra a base (o roteiro alpha-g0-fps, a trava maquina-sozinha); as regressões lado a lado (o roteiro alpha-g0-fotos: a luz da via, a variante do trilho, os translúcidos, as águas tingidas, a neblina da manhã, a tempestade de areia, o céu fechado, o tremor, os carros com a escala −1, a noite igual, a criatura); o como medir de novo e o que fica para a G1 (o shader) e a G3 (os degraus); e a G1 (21/11/2026, a parte 1): o "Devils Den Shaders" (o fork do Photon b7a374182227 em pack/shaderpacks/DevilsDenShaders, a licença e o viés da sombra), os perfis BAIXO a ULTRA, a Atmosfera debaixo do shader (a sonda da neblina no gbuffers_skybasic, a neblina e o céu fechado no c14, o mapa de luz do jogo), a noite pelo alvo medido no Mínimo, o FPS do BAIXO na 680M e o que fica para a parte 2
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

## 7. O shader: o "Devils Den Shaders" (a frente G1, 20 e 21/11/2026)

O pedido do dono: "a gente pode já usar algum recurso de shader que esteja disponível na internet, baixar isso e criar o nosso próprio"
(`docs/design/03-alpha-jogavel.md:96-97`), "do mais realista ao mais básico" (`:94`) e "o jogador, ele tem que ter medo da noite" (`:39`). A
lista é a `lista-g1.md`; o pedido, `pedidos/G1.md`. Tudo além das palavras do dono é **PROPOSTA do agente**.

### 7.1 O fork e a licença

- **A pasta** `pack/shaderpacks/DevilsDenShaders/` (a família G-sh), versionada: a pasta `shaders/` do Photon no commit `b7a374182227`
  (08/01/2025, o último MIT; o zip do `cache-mods`, o sha512 do manifesto conferido), o `LICENSE` MIT original intacto e o `CREDITOS.txt`
  (a origem, o autor, a URL, os agradecimentos do README do Photon, a licença da ACES que vem em `shaders/include/aces/license.md`, o que
  é nosso). Nada depois do `2f54e66b`. Saíram: os programas do Nether (`shaders/world-1`, e as linhas `program.world-1/*`) e as traduções
  russa e chinesa. O `.gitattributes` da pasta marca o `.dat` e o `.png` como binários (o `core.autocrlf` do repositório).
- **O nome:** o Iris mostra "Devils Den Shaders" e "baseado no Photon, de SixthSurge" (o `option.INFO` do `shaders/lang/*.lang`). Os
  idiomas: o `en_us.lang` (o `en_US.lang` do Photon renomeado; o `LanguageMap` do Iris 1.7.6 põe o nome do arquivo em minúsculas, lido
  no jar) e o `pt_br.lang` novo (os perfis, as telas principais e as opções do Devils Den em português; o resto em inglês).
- **O viés da sombra do Complementary** (`shaders/include/lighting/distortion.glsl`, o `get_shadow_bias`): três linhas de conta, com o
  comentário do Photon "Many thanks to Emin for letting me use it", escritas com os nomes, as constantes e as funções do próprio Photon.
  **A leitura: reimplementação do método, com a permissão do autor dada ao Photon; NÃO conferida letra a letra contra o código do
  Complementary** (baixar outro pacote não fazia parte da frente). O achado está no `CREDITOS.txt`; se um dia se provar cópia, a licença
  do Complementary vale para essa função, e o caminho simples é trocá-la por um viés escrito do zero.
- **O que é nosso no código** fica marcado "Devils Den" nos comentários: `shaders/include/devilsden/atmosfera.glsl` (novo), o
  `world0/gbuffers_skybasic` (a sonda), o `program/c14_color_grading` (o vértice e o fragmento), o `settings.glsl` (as opções `DD_*`, a
  luz da mão, a fase da lua), o `shaders.properties` (os perfis, a tela `[devilsden]`, o mapa de luz, sem o Nether) e o
  `include/sky/sky.glsl` (as estrelas sem a sombra, a seção 7.5).
- **Um defeito do próprio Photon** (FATO, o log do Iris, 21/11/2026 12:16): com a sombra desligada (`SHADOW=false`) e as estrelas ligadas, o
  `deferred4` não compila (`'celestial_dir' : undeclared identifier`: o `draw_sky` só declarava a direção das estrelas dentro do
  `#if defined SHADOW`), e o Iris desliga o pacote inteiro ("Failed to create shader rendering pipeline, disabling shaders!"). O conserto
  (o commit `4d0a17da`) tira a guarda: o `shadowModelViewInverse` vem do ângulo do sol e o Iris o passa a todo programa, com ou sem a
  passada da sombra (FATO, o `javap` do `MatrixUniforms` do jar 1.7.6: o `addShadowMatrix` é chamado sem condição, com o
  `ShadowRenderer.createShadowModelView`); o `d0` e o `d4`, os dois que incluem o `sky.glsl`, o declaram sempre.

### 7.2 Os perfis

Os 4 do Photon com os nomes nossos (`profile.BAIXO` a `profile.ULTRA`, o `shaders.properties:4-7`); o que muda (PROPOSTA, acertado pela
medida da seção 7.5):

| o perfil | a base | o que muda |
|---|---|---|
| BAIXO | `low` | o upscaling temporal (`TAAU`) a 0,5; sem a oclusão (`SHADER_AO_NONE`: no Photon, o `!GTAO` do `low` ainda calculava o GTAO no `d3_ao` e o jogava fora); **desde a parte 2, o mínimo do Photon:** sem a sombra do sol (`!SHADOW`), sem as nuvens volumétricas (as cúmulus, as congestus, as altocúmulus, as cirrus, as noctilucentes e a sombra delas), sem o bloom, sem o FXAA e sem o CAS (a seção 7.5: nenhuma variante chegou aos 60 no jogador; ficou a que chegou mais perto, e a escolha vai ao dono) |
| MEDIO | `medium` | o upscaling a 0,75; sem a oclusão |
| ALTO | `high` | o do Photon (a sombra das entidades, os reflexos, o GTAO, a luz volumétrica), **sem a sombra dos BEs** (`shadowBlockEntities=false`) |
| ULTRA | `ultra` | **a sombra dos BEs** (os veículos, a cancela, os fios, os aviões: a Q43), as luzes coloridas, a sombra de 4096 |

- **Em todos:** a luz da mão (`HANDHELD_LIGHTING`, pelo `heldBlockLightValue`; no Photon vinha desligada); a fase da lua não muda o escuro
  (`MOON_PHASE_AFFECTS_BRIGHTNESS` desligado: o mapa de luz do jogo não muda com a lua, e o Mínimo tem de jogar a mesma noite).
- **O `.txt` do perfil** (a G3 o escreve; o lote da G1 o gera do `profile.<NOME>`): cada perfil lista todas as opções que mudam entre eles,
  para a troca de um para outro não herdar nada. Com o BAIXO da parte 2, o MEDIO, o ALTO e o ULTRA passaram a listar também a sombra, as
  nuvens, a sombra delas, o bloom, o FXAA e o CAS ligados (a G3 só escreve as chaves do perfil no `.zip.txt`: sem elas, quem descesse ao
  Baixo e voltasse ficaria sem a sombra).
- **Os padrões do `settings.glsl` são os do ALTO** (o pacote sem perfil escolhido, ou o "Personalizado" do Iris, abre como o ALTO): só a
  noite mudou (o `DD_NOITE_CHAO` e o `DD_NOITE_CEU` vinham em 1,00, a noite do Photon cru); o resto já era o do `high`.
- **A Q44 e a luz da mão:** sem shader a tocha na mão não ilumina (o LambDynamicLights ficou fora); com o shader, ilumina. É a única
  diferença de jogo que fica entre o Mínimo e os perfis à noite (o dono escolheu as duas coisas na Q44); a medida da noite é sem tocha.

### 7.3 A Atmosfera debaixo do shader

**O problema (FATO, lido no jar do Iris 1.7.6):** o Iris só passa o `fogStart`, o `fogEnd` e o `fogColor` aos programas `gbuffers` (o
`FogUniforms.addFogUniforms` só os registra com o `FogMode.PER_VERTEX` ou `PER_FRAGMENT`); os composites e o final recebem o `FogMode.OFF`
(o `CompositeRenderer`, o `FinalPassRenderer` e o `IrisRenderingPipeline`). E o Photon desenha a própria névoa: a da Atmosfera some (a
G0.12 a G0.14).

**A sonda** (`world0/gbuffers_skybasic.vsh` e `.fsh`): no Photon o programa não desenhava nada. Agora, o 1º triângulo de cada desenho do
céu do jogo (o disco, o leque do pôr do sol, o horizonte do Iris) vira um triângulo de 12 × 3 pixels no canto de baixo à esquerda, e o
fragmento grava o `fogStart`, o `fogEnd` e o `fogColor` nos pixels (0..4, 0) do `colortex15` (o buffer da profundidade do Distant
Horizons, que está fora do pack pela Q45; com o Distant Horizons a sonda e a Atmosfera se desligam). O céu do jogo se desenha com a
neblina `FOG_SKY`: o fim e a cor são os mesmos do terreno (o `NeblinaMixin` muda os dois modos; o começo do céu ao ar livre é 0, o do
terreno 5% do fim; debaixo de teto, os dois começam no céu aberto mais perto). **As estrelas não contam:** o jogo as desenha com o
`FogRenderer.setupNoFog()` (o começo em `Float.MAX_VALUE`); na 1ª rodada, o desenho delas apagava a neblina da madrugada.

**A neblina por cima** (`program/c14_color_grading`, depois do tom, na tela): o vértice lê a sonda uma vez por quadro; o fragmento faz
a conta do `fog.glsl` do jogo (o `linear_fog` com o `smoothstep`, a distância cilíndrica do `FogShape.CYLINDER`), mistura em sRGB até a
cor da neblina, como o jogo. Só quando o fim fica bem antes do alcance (a força sobe de 0 a 1 entre 95% e 80% do `far`: o jogo sem efeito
fecha a neblina no alcance) e fora da água e da lava. **A profundidade sem os translúcidos** (`depthtex1`): com o `depthtex0`, cada
partícula da tempestade virava um buraco para o céu limpo atrás dela (a 1ª rodada); com o `depthtex1`, a partícula perto some na
neblina do fundo (no jogo, ela quase some também). A criatura é `entityCutoutNoCull` (opaca): ela entra no `depthtex1`.

**O céu fechado dos raios secos:** o `CeuNubladoMixin` baixa o `getSkyDarken` em até 25%, puxa o `skyColor` para o cinza e escurece as
nuvens. O shader lê a força (0 a 1) no **mapa de luz do jogo** (`customTexture.dd_lightmap = minecraft:dynamic/lightmap_1`, o
`shaders.properties:127`; o `LightmapMarker` do Iris, lido no `ShaderPack` do jar): o texel (bloco 0, céu 15) é a conta do
`LightTexture.updateLightTexture` do 1.20.1, e a razão vermelho/azul antes da curva do brilho é `0,65 f + 0,35`, o `getSkyDarken` de
verdade (o clarão do raio some na razão). A conta do jogo dá o esperado sem o efeito (a hora pelo `sunAngle`, a chuva e a trovoada); a
diferença é o céu fechado (a zona morta cresce à noite, onde o 8 bits do texel erra mais). Com ele: os pixels do céu vão 85% para o céu
do jogo (o `skyColor` no alto, a cor da neblina perto do horizonte, como o disco do céu a 16 blocos com a neblina `FOG_SKY`), e o mundo
escurece pela mesma conta do mapa de luz (o dia mais escuro).

### 7.4 A noite

**O alvo** (o Mínimo: o Sodium sem shader; a rua da avenida à meia-noite, sem tempestade, sem a visão noturna; a luma de 0 a 255, a
régua da G0; 1.920 × 1.200; o roteiro `alpha-g1-fotos`, o mundo `medida_alpha_g1_1`, a semente 20261003, 21/11/2026 01:22):

| o brilho | a imagem inteira | a rua (a metade de baixo) | o céu e os prédios (a de cima) | o céu sozinho (a câmera para cima) |
|---|---|---|---|---|
| 0,5 (o padrão) | **21,78** (a G0 mediu 21,78 no Sodium) | **26,86** | 16,69 | **12,56** |
| 1,0 | **31,74** | **39,54** (×1,47: a conta do mapa de luz dá ×1,46) | 23,95 | — |

**Como o shader casa** (o vértice do `c14`): (1) o brilho do jogador pela conta do mapa de luz do jogo: a razão entre o texel do céu 15
com o brilho de agora e com o 0,5, elevada a 1,45 (medido: o HDR ×2,26 deu a rua ×1,77 na tela; o mapa de luz multiplica a cor na tela,
o shader a luz antes do tom); de dia a razão é 1, à noite o 1,0 clareia como sem shader; (2) a noite calibrada por perfil (`DD_NOITE_CHAO`
para o mundo, `DD_NOITE_CEU` para o céu, misturados pelo `time_midnight` do Photon), antes do tom.

A medida (o mesmo roteiro e o mesmo mundo; a diferença contra o Mínimo na imagem inteira e na rua; o critério da `lista-g1.md`: ±8%):

| o perfil (a noite: o mundo; o céu) | o brilho 0,5: inteira; rua | o brilho 1,0: inteira; rua | o céu sozinho |
|---|---|---|---|
| o Photon cru (a G0, o `high` com a sombra dos BEs) | 25,29 (+16,1%); 25,10 (−6,6%) | — | — |
| BAIXO, a 1ª rodada (1,15; 0,30; o brilho a ^2,2) | +17,5%; +16,9% | +39,5%; +40,8% | +12% |
| **BAIXO (0,90; 0,25; o brilho a ^1,45)** | **21,40 (−1,7%); 26,50 (−1,3%)** | **31,05 (−2,2%); 39,28 (−0,6%)** | **12,55 (−0,1%)** |
| MEDIO (0,90; 0,25) | 22,68 (+4,1%); 27,46 (+2,2%) | 32,81 (+3,4%); 40,63 (+2,8%) | 13,82 (+10%): o céu do MEDIO, do ALTO e do ULTRA a 0,20 |
| MEDIO (0,90; 0,20), o FPS das 12:47 | 22,66 (+4,0%); 27,68 (+3,1%) | 33,02 (+4,0%); 41,01 (+3,7%) | — |
| ALTO (0,90; 0,20), o FPS das 12:58 | 22,51 (+3,4%); 27,40 (+2,0%) | 32,75 (+3,2%); 40,55 (+2,6%) | — |
| ULTRA (0,90; 0,20), o FPS das 13:10 | ⚠ na janela de 854 × 498: +7,5%; +7,6% | +7,3%; +8,0% | — |

A noite do BAIXO se repetiu idêntica no roteiro do FPS (o mundo `teste_alpha_g1`, depois da cena com a tempestade): 21,40 e 26,51; 31,06
e 39,30. A 1ª rodada do Mínimo saiu em 1.920 × 1.080 (a tela trocou sozinha naquela hora); foi refeita em 1.920 × 1.200.

**A noite final (a parte 2, 21/11/2026, das 16:47 às 17:05; o roteiro `alpha-g1-noite` e o `alpha-g1-fotos` no ULTRA, o mundo
`medida_alpha_g1_1`):** o Mínimo medido de novo às 16:47 (1.920 × 1.200: 21,47 e 26,85 no 0,5; 31,40 e 39,53 no 1,0; contra a parte 1,
−1,4% e 0,0% na imagem inteira e na rua: o céu do Mínimo varia com as nuvens do jogo); os perfis na janela de 1.920 × 1.175 (o 2º monitor,
a seção 7.5; a mesma conta da imagem, 25 linhas a menos). O BAIXO novo (o mínimo do Photon, sem a sombra) clareava a noite com os valores
de antes (o FPS das 15:2x, 0,90 e 0,25: a imagem inteira +7,8%, a rua +3,8%; sem as nuvens, o alto da imagem +13%), e o MEDIO e o ALTO
ficavam de +2% a +5% (na régua da G3, perto dos 8%: o parágrafo das duas réguas, abaixo):

| o perfil (a noite: o mundo; o céu) | o brilho 0,5: inteira; rua | o brilho 1,0: inteira; rua | contra o Mínimo da parte 1 (0,5: inteira; rua) |
|---|---|---|---|
| **BAIXO, o mínimo do Photon (0,85; 0,20)** | **21,97 (+2,4%); 26,73 (−0,5%)** | **32,02 (+2,0%); 39,61 (+0,2%)** | +0,9%; −0,5% |
| **MEDIO (0,85; 0,20)** | **21,49 (+0,1%); 26,30 (−2,0%)** | **31,29 (−0,4%); 39,00 (−1,3%)** | −1,3%; −2,1% |
| **ALTO (0,85; 0,20)** | **21,43 (−0,2%); 26,17 (−2,6%)** | **31,20 (−0,6%); 38,76 (−1,9%)** | −1,6%; −2,6% |
| **ULTRA (0,80; 0,20)** | **21,35 (−0,5%); 26,45 (−1,5%)** | **31,01 (−1,2%); 39,13 (−1,0%)** | −2,0%; −1,5% |

- **Os 4 dentro de ±3%** do Mínimo nas duas medidas dele, no 0,5 e no 1,0 (o critério é ±8%). O céu sozinho do BAIXO novo: 13,35 contra
  12,60 (+6%); as estrelas aparecem sem a passada da sombra (o conserto da seção 7.1).
- **Os valores foram escolhidos pela conta e conferidos pela medida** (o `g1_chao.py`: a luma da rua segue o CHAO elevado a ~0,7; o
  palpite de 0,80 no ULTRA saiu a −1,5% na rua); estão no `shaders.properties` (os perfis) e o do ALTO é o padrão do `settings.glsl`.
- A prancha: `docs/design/estudos/alpha-jogavel/g1-noite-5-degraus.jpg` (a rua à meia-noite no 0,5 e no 1,0, nos 5 degraus).

**As duas réguas da noite (a G1 e a G3, 21/11/2026).** A G3 mediu a noite degrau contra degrau (a seção 8.7: o Baixo +2,2%, o Médio +7,5%,
o Alto +8,1%, o Ultra +12,0% contra o Mínimo); a G1 mede o shader sozinho (o BAIXO −1,7%, o MEDIO +4,1%). As duas valem, cada uma para
uma pergunta, e batem quando se olha a referência:
- **a G3 usou o shader do WIP 3/4** (os 4 perfis com 0,90 e 0,25); o céu do MEDIO, do ALTO e do ULTRA passou a 0,20 no WIP 5;
- **o Mínimo da G3 está a 6 chunks** (o degrau inteiro: a distância, os gráficos rápidos, sem nuvens) e mediu **20,90**; o Sodium sem
  shader a 12 chunks mede 21,78 (a G1) e 21,57 (a G0): **a noite do Mínimo a 6 chunks é de 3% a 4% mais escura** que a 12. Contra o
  21,78, as fotos da G3 dão: o Baixo (21,37) −1,9%, o Médio (22,47) +3,2%, o Alto (22,59) +3,7% e o Ultra (23,41) +7,5%; a G1 mediu −1,7%,
  +4,1%, +3,4% e +7,5% (o ULTRA na janela de 854 × 498, a seção 7.5).
- **O que isso pede** (PROPOSTA do agente): cada perfil perto de 0% na régua da G1, para que a régua do jogador (a da G3) fique dentro
  dos ±8% também. A parte 2 acertou assim (a tabela da noite final, acima): de +0,2% a −2,6% na régua da G1; na régua da G3 (o Mínimo a 6
  chunks, ~3,5% mais escuro), isso dá de ~+1% a ~+6%. A conferir quando a G3 medir de novo os degraus na tela cheia (a seção 8.7).

### 7.5 O FPS na 680M

O roteiro `alpha-g1-fps` (o `alpha-g0-fps` passo a passo: as 3 cenas da E1, 60 s, 12 chunks, o `options.txt` da base da E1), com a trava
`maquina-sozinha`, a pasta de build própria das medidas (`C:\Users\pedro\.devilsden-build-alpha-g1-fps`). O BAIXO de partida (o `low` com o
upscaling a 0,5, sem a oclusão, as nuvens mais baratas), 21/11/2026 03:01, contra a G0:

| a cena | o modo | o BAIXO de partida | o Sodium (G0) | o Photon cru (G0) |
|---|---|---|---|---|
| (a) o ermo ao meio-dia | livre | 70,6 (a placa 95%, ~12,9 ms) | 685,4 | 44,9 |
| (a) | jogador | 48,6 | 59,7 | 38,1 |
| (b) a avenida ao meio-dia | livre | **40,5** (a placa 94%, ~23,0 ms; o 1% a 27 FPS) | 264,6 | 28,3 |
| (b) | jogador | **19,7** (o 1% a 8 FPS) | 59,8 | 18,4 |
| (c) a avenida à meia-noite, com a tempestade | livre | 43,4 | 261,8 | 29,1 |
| (c) | jogador | 19,3 | 59,9 | 18,4 |

- **Longe do alvo** (≥ 60 no jogador na avenida). A cidade dobra o tempo da placa contra o ermo (12,9 para 23 ms com o upscaling já a 0,5):
  o que pesa é a geometria (a passada da sombra refaz a cidade num raio de 192 blocos) e o que tem tamanho fixo na tela cheia (o TAA, o
  bloom, o FXAA, o CAS). No jogador (o VSync), o quadro de 24 ms cai para 2 e 3 intervalos da tela: 19,7 FPS.
**Os outros 3 perfis** (21/11/2026, das 12:38 às 13:10, o mesmo roteiro, a máquina sozinha, a tela cheia de 1.920 × 1.200; o FPS médio, e
a placa no quadro no livre):

| a cena | o modo | MEDIO | ALTO | ULTRA |
|---|---|---|---|---|
| (a) o ermo ao meio-dia | livre | 43,4 (97%, ~20,7 ms) | 34,6 (97%, ~26,3 ms) | 20,1 (97%, ~47,0 ms) |
| (a) | jogador | 37,7 | 29,4 | 18,8 |
| (b) a avenida ao meio-dia | livre | 29,9 (99%, ~31,3 ms) | 26,9 (98%, ~35,2 ms) | 19,3 (97%, ~49,8 ms) |
| (b) | jogador | 16,1 | 12,9 | 12,4 |
| (c) a avenida à meia-noite, com a tempestade | livre | 29,4 (100%, ~32,6 ms) | 28,2 (99%, ~34,0 ms) | 19,7 (96%, ~48,2 ms) |
| (c) | jogador | 14,9 | 15,1 | 12,0 ⚠ |

- **A placa é o gargalo em todos** (de 96% a 100% do quadro). O ULTRA pesa o dobro do ALTO no ermo (o mapa de sombra de 4.096, as luzes
  coloridas, a sombra dos BEs): "pede placa forte" (a G3).
- ⚠ **A última medida do ULTRA (c, jogador) e as fotos da noite dele saíram em 854 × 498:** às 13:09 o jogo saiu da tela cheia sozinho (o
  lote só conferia o tamanho da 1ª foto). O número fica anotado e não vale contra os outros; a noite do ULTRA se refez na parte 2.
- **A interferência das 12:48 às 12:50** (o `javac` e o JUnit da V5-p1): o ALTO abriu às 12:49:13 e a 1ª medida dele começou às 12:51:48;
  os retratos da máquina a cada ~28 s, das 12:49:26 às 12:59:25, não mostram outro java trabalhando ("fora o jogo desta medida: 0"). O ALTO
  vale. A memória livre ficou baixa em todas as rodadas (a mediana de 1,2 a 2,4 GB de 22,7; o ALTO a mais baixa).

**⚑ A 1ª rodada das variantes do BAIXO NÃO mediu o shader** (21/11/2026, das 12:02 às 12:38; a trava de coerência: o que se leu na fila
era "sem a sombra, 59,9 livre e 50,4 no jogador"). Com `SHADOW=false`, o `deferred4` não compilava (a seção 7.1) e o Iris desligou o
pacote nas 5 rodadas sem a sombra e no FPS completo do "BAIXO escolhido": o `latest.log` de cada uma tem "Failed to create shader
rendering pipeline, disabling shaders!". As marcas: o livre preso em 60 com a placa a 33-66% do quadro, e a noite do "BAIXO" a +0,2% do
Mínimo (a mesma imagem sem shader). Só a base (42,2 livre e 24,0 no jogador, 12:05) valeu. O `g1_escolhe.py` não lia o log; o
`g1_escolhe2.py` lê (a seção 7.7), e a parte 2 refez as variantes com o conserto.

**As variantes da parte 2** (21/11/2026, das 14:47 às 15:16, a máquina sozinha, o shader em uso em todas: "Using shaderpack" no log e
nenhuma falha do pipeline). ⚠ **A tela:** às ~13:09 um 2º monitor foi ligado (o DISPLAY2, 1.920 × 1.080 com a escala de 125%); com ele, a
tela cheia não pegou às 14:34 (o jogo abriu em 854 × 480 e o lote parou na 1ª rodada), e a parte 2 mediu na janela do tamanho da tela
(o `overrideWidth:1920`, `overrideHeight:1200` do `options.txt`, o mesmo da G3: 1.920 × 1.175), com a base medida de novo nela. Uma rodada
(a sombra curta sem as nuvens) saiu na tela cheia sozinha, sem mudança no `options.txt`. A avenida ao meio-dia, 30 s livre e 30 s como o
jogador; a ordem é a do que menos corta (o `g1_p2_fps.sh`: a 8 chunks, o degrau Baixo da G3, até a 1ª que passasse):

| o BAIXO na avenida | a tela | os chunks desenhados | livre (a placa no quadro) | jogador |
|---|---|---|---|---|
| a base, **12 chunks** | janela | 410 | 34,7 (96%, ~27,5 ms) | 21,7 |
| a base, 12 chunks, a tela cheia (12:05, sem o 2º monitor) | cheia | 405 | 42,2 (96%, ~22,5 ms) | 24,0 |
| a sombra curta (`shadowDistance=64`), 8 chunks | janela | 182 | 43,7 (96%, ~22,0 ms) | 22,1 |
| a sombra curta, sem as nuvens volumétricas | **cheia** | 177 | 48,9 (92%, ~18,4 ms) | 28,4 |
| sem a sombra | janela | 182 | 50,9 (97%, ~18,9 ms) | 31,3 |
| sem a sombra, sem as nuvens | janela | 182 | 57,4 (91%, ~16,1 ms) | 34,8 |
| sem a sombra, sem as nuvens, sem o bloom | janela | 182 | 62,9 (86%, ~13,5 ms) | 37,7 |
| **o mínimo do Photon** (e sem o FXAA e o CAS) | janela | 182 | **68,4** (82%, ~11,7 ms) | **41,2** |

- **Nenhuma passou** (o critério: ≥ 59 no jogador e ≥ 75 no livre), nem a 8 chunks. No jogador (o VSync), o quadro do shader nunca fica
  abaixo dos 16,7 ms com folga: o mínimo do Photon dá a mediana de 14,2 ms no livre e de 20,6 ms no jogador (o 1% mais lento a 17 FPS).
- **O tempo da placa em cada corte** (a 8 chunks, na janela): a sombra curta 22,0 ms; sem a sombra 18,9; sem as nuvens 16,1; sem o
  bloom 13,5; sem o FXAA e o CAS 11,7. A sombra inteira a 8 chunks não foi medida nesta rodada (o Baixo da G3, de manhã, 46,6 livre na
  mesma janela, num mundo já aberto; aqui cada rodada cria o mundo de novo). No mínimo do Photon, a placa já não enche o quadro (82%): o
  resto é o processador.
- **A janela e o 2º monitor custam** ~18% na 680M: a mesma base, 34,7 na janela com os dois monitores contra 42,2 na tela cheia sem o
  2º (12:05). Na tela do jogador sem o 2º monitor, o mínimo do Photon a 8 chunks iria a ~80 livre pela mesma razão (CONTA, não medida).

**O BAIXO da parte 2 (o mínimo do Photon) nas 3 cenas** (o `alpha-g1-fps`, 12 chunks, 21/11/2026 15:16 a 15:27, a janela de 1.920 × 1.175
com o 2º monitor; o shader em uso, nenhuma falha no log):

| a cena | o modo | o BAIXO da parte 2 | o BAIXO de partida (tela cheia, 03:0x) |
|---|---|---|---|
| (a) o ermo ao meio-dia | livre | 99,5 (95%, ~9,2 ms) | 70,6 |
| (a) | jogador | 53,9 | 48,6 |
| (b) a avenida ao meio-dia | livre | 57,3 (87%, ~15,5 ms) | 40,5 (na janela: 34,7) |
| (b) | jogador | 26,4 | 19,7 (na janela: 21,7) |
| (c) a avenida à meia-noite, com a tempestade | livre | 61,6 (86%, ~13,9 ms) | 43,4 |
| (c) | jogador | 31,6 | 19,3 |

- O livre sobe ~65% na avenida (na mesma janela: 34,7 para 57,3); o jogador, só ~22% (21,7 para 26,4): com o VSync, o quadro de ~17 ms
  ainda perde a batida da tela e cai para dois intervalos (a mediana do jogador na avenida é 34,0 ms).

### 7.6 As provas

- `docs/design/estudos/alpha-jogavel/g1-atmosfera-parcial.jpg`: o Mínimo, o BAIXO e o MEDIO na manhã (a rua e o ermo, às 6h), dentro de
  uma loja na manhã, na tempestade de poeira, no céu fechado, nas cinzas e na rua à meia-noite. A neblina da Atmosfera fecha a vista na
  mesma distância e na mesma cor; dentro da loja, limpo; o céu fechado, cinza. As fotos inteiras ficam fora do Git
  (`C:\Users\pedro\.devilsden-build-alpha-g1\resultados\fotos-<config>\`). A tempestade de areia: o Mínimo e o MEDIO na câmera fixa
  (374, 76, 168); o BAIXO desta rodada saiu de frente para um barranco (o `spreadplayers` sorteava o lugar).
- `docs/design/estudos/alpha-jogavel/g1-atmosfera-ultra.jpg` (a parte 2): o Mínimo, o MEDIO e o **ULTRA** nas mesmas 7 cenas (a rua e o
  ermo às 6h, dentro da loja, a poeira, o céu fechado com o raio seco, a areia na câmera fixa, as cinzas): a Atmosfera fecha a vista igual
  debaixo do perfil mais pesado. O BAIXO novo (o mínimo do Photon) não foi fotografado nas cenas de dia: a neblina é a mesma conta no
  `c14`, que não depende da sombra nem das nuvens (a sua noite, sim: a seção 7.4).
- `docs/design/estudos/alpha-jogavel/g1-sombra-dos-veiculos.jpg` (a parte 2): o MEDIO (sem a sombra dos BEs) contra o ULTRA (com ela, a
  Q43): o avião, a escada e a turbina fazem sombra no chão só no ULTRA; os fios do poste também; a cancela caída no chão não mostra a
  diferença (a sombra fica debaixo do braço).
- `docs/design/estudos/alpha-jogavel/g1-noite-5-degraus.jpg` (a parte 2): a rua à meia-noite no 0,5 e no 1,0 nos 5 degraus, com a luma e a
  diferença de cada um contra o Mínimo (a seção 7.4).
- **Nenhum erro de shader** no log das rodadas que valem: os 4 perfis abriram (o ALTO e o ULTRA às 12:4x e 12:59, a noite de cada um às
  16:5x e 17:0x), e o BAIXO sem a sombra só depois do conserto (`4d0a17da`, a seção 7.1); as rodadas sem o conserto (12:02 a 12:38) não
  valem.

### 7.7 Como medir de novo

- O lote da G1 fica fora do Git, em `C:\Users\pedro\.devilsden-build-alpha-g1\` (o molde do da G0): o `g1_lote.sh <worktree> <pasta de
  build> <fotos|fps> <config...>` (as configs: `minimo`, `BAIXO`, `MEDIO`, `ALTO`, `ULTRA`; o `G1_EXTRA="CHAVE=valor"` por cima do
  perfil), o `g1_perfil.py` (o `.txt` do Iris a partir do `profile.<NOME>`), o `g1_analise.py` (a noite, o FPS, as pranchas) e a vigia da
  G0 (o jogo com o Sodium só abre com o `-Dsodium.checks.issue2561=false`).
- **O FPS só com a máquina sozinha:** `bash .../maquina_sozinha.sh G1 bash g1_lote.sh <worktree> <pasta> fps BAIXO MEDIO ALTO ULTRA`.
- **As fotos:** `bash g1_lote.sh <worktree> <pasta> fotos minimo BAIXO MEDIO ALTO ULTRA` (o mundo `medida_alpha_g1_1`, apagado antes da
  1ª config). Conferir que todas saem na mesma tela (a 1ª rodada do Mínimo saiu em 1.920 × 1.080, as outras em 1.920 × 1.200: o lote
  agora escreve a tela de cada rodada).
- **Nenhum erro de shader:** o Iris registra os erros de compilação no `latest.log`; os avisos "Unable to resolve shader pack option menu
  element" e as linhas `DefaultPreprocessorListener` ("Expected identifier", "#endif without #if") já vêm do Photon cru (a G0 tem as
  mesmas).
- **⚑ A rodada só vale com o shader em uso** (a parte 2, 21/11/2026): um programa que não compila NÃO para o jogo; o Iris escreve
  "Failed to create shader rendering pipeline, disabling shaders!" e o jogo segue sem shader, com o FPS e a noite do Mínimo. Foi o que
  aconteceu com as variantes do BAIXO sem a sombra na 1ª rodada (a seção 7.5). O `g1_escolhe2.py` (fora do Git, ao lado do lote) só aceita
  a rodada com "Using shaderpack: DevilsDenShaders" no log, sem a falha do pipeline, e com as duas medidas na mesma tela (1.920 × 1.200
  na tela cheia, ou a janela do tamanho da tela, 1.920 × 1.175, quando um 2º monitor impede a tela cheia); o lote da parte 2 para na 1ª
  rodada que não vale. O resumo de cada medida (o `resumo.csv`) diz a largura, a altura e a tela cheia: comparar só rodadas da mesma tela.
- **A parte 2** (fora do Git, em `C:\Users\pedro\.devilsden-build-alpha-g1\`): o `g1_p2.sh` roda o `g1_p2_fps.sh` dentro da máquina
  sozinha (as variantes do BAIXO a 8 e a 12 chunks, da que menos corta à que mais corta, até a 1ª que passa; o FPS completo da escolhida)
  e depois o `g1_p2_noite.sh` em rodadas comuns (a noite de cada perfil e as fotos do ULTRA); o `g1_chao.py` lê a noite de uma rodada
  contra o Mínimo e propõe o `DD_NOITE_CHAO` (o modelo: a luma da rua segue o CHAO elevado a ~0,7; com duas rodadas, o expoente medido).

### 7.8 O que fica para as outras frentes e o não feito

- **A parte 2 da G1** (21/11/2026, das 13:2x às 17:3x) fez o que a 1ª deixou: o conserto do `sky.glsl`, as variantes do BAIXO de
  novo (desta vez com o shader), o BAIXO no mínimo do Photon, a noite dos 4 perfis, os padrões do ALTO no `settings.glsl` e as pranchas.
- **⚑ A pergunta ao dono (o Baixo na 680M):** nenhum ajuste do BAIXO chega aos 60 FPS do jogador na avenida (a seção 7.5). As saídas: (a)
  fica assim (o Baixo é o shader mais leve, abaixo dos 60 na cidade, e o Mínimo, sem shader, é o degrau de quem quer 60); (b) o MakeUp
  Ultra Fast (LGPL-3.0) no Baixo, com o download pelo sim do dono e a neblina e a noite refeitas nele; (c) o Baixo sem shader, só o
  Sodium e as opções do jogo. O plano B não foi baixado (nenhum download nesta frente).
- **A medir de novo na tela cheia, sem o 2º monitor** (quando a tela do dono estiver só a do notebook): o BAIXO novo nas 3 cenas e a 8
  chunks (a parte 2 mediu na janela com o 2º monitor ligado, ~18% mais pesado), com o `g1_p2_fps.sh` ou o lote da G3.
- **A cor do Devils Den** (os céus de poeira dos biomas, que o Photon troca pelo azul): a G2. **O `.txt` do perfil e a entrega no
  `preLaunch`:** a G3. **As camadas de cima dos veículos com o Iris** (a G0.16): o Carros.
- **As partículas da tempestade** somem na neblina do fundo (o `depthtex1`); no jogo quase somem também.
- **A luz da mão** só existe com o shader (a Q44); a noite medida é sem tocha.
