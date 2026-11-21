# A lista da G0: a guarda, o Sodium e o Iris no jogo de teste

atualizado: 20/11/2026
cobre: a 1ª tarefa da frente G0 (anel 2; o pedido 4, os gráficos): o conserto da guarda do quadro e a prova dele com a sombra do Iris, a chave que põe o Sodium e o Iris no jogo de teste, o FPS das 3 cenas da E1 com cada um contra a base, cada regressão a conferir (a cena que o jogo acha, o que se fotografa e o critério) e os docs; o pedido é o `pedidos/G0.md`, o plano, a 2.4 do `plano.md`

> O que está aqui é **PROPOSTA do agente** (os nomes, as cenas, os critérios), salvo as palavras do dono ("o jogador consiga configurar a
> qualidade dos gráficos que ele quer dentro do jogo, do mais realista ao mais básico", `docs/design/03-alpha-jogavel.md:93-94`) e as regras
> dele (a noite igual em todos os degraus; o terror julgado sem a visão noturna; a neblina do terror não some com o Sodium). A G0 é a base
> que a G3 (os degraus) e a G1 (o shader) pedem: ela não muda nenhuma opção do jogador e não entra no pacote.

## 1. A guarda do quadro

| id | o que | onde | o critério |
|---|---|---|---|
| G0.1 | o conserto: o conjunto dos desenhados se limpa também no `AFTER_SETUP` (o fim de cada `setupRender`: o da sombra do Iris e o principal), e o campo de visão é o daquela passada | `GuardaDoQuadro` (o cliente das Ruínas) sobre a `ContaDaGuarda` (pura, no `main` das Ruínas: o teste a carrega) | o teste puro `ContaDaGuardaTest`: dois quadros seguidos com um `setupRender` entre eles (a sombra e a principal); o BE desenhado na sombra é desenhado de novo na principal; o pedido repetido na mesma passada é negado; o campo de visão de cada passada decide; sem passada aberta, desenha; e o cliente liga o `AFTER_SETUP` à passada nova (o teste lê o código, como o `LuzDaViaTest`) |
| G0.2 | a prova com a sombra: o Photon cru `b7a37418` com a sombra dos BEs ligada (`BLOCK_ENTITY_SHADOWS=true`; o Photon só a liga no ULTRA), às 9h | o roteiro `alpha-g0-sombra` duas vezes no mesmo mundo novo: ANTES (o worktree congelado no WIP sem o conserto) e DEPOIS (o ramo) | antes: a cancela, os fios e o avião somem da imagem (só as sombras); depois: os três na imagem e com a sombra no chão; nenhum erro no log |

## 2. O Sodium e o Iris no jogo de teste

| id | o que | onde | o critério |
|---|---|---|---|
| G0.3 | a chave `-Pdevilsden.render` (`=sodium`: só o Sodium 0.5.13; `=iris`: o Sodium e o Iris 1.7.6) no `runClient` | `mods/dev/build.gradle` (a família build, do integrador: a mudança mínima, conferida no merge) | os jars do `cache-mods` (o sha512 do `manifesto.json`), `--offline`, nenhum repositório remoto; o Loom remapeia os dois; as 3 bibliotecas que o Loom tira do Iris (o glsl-transformer, o antlr4-runtime, o jcpp) entram à parte; no log: "Loading N mods" com o `sodium 0.5.13+mc1.20.1` e o `iris 1.7.6+mc1.20.1`; nenhum erro de mixin; sem a chave, o jogo de teste de sempre |
| G0.3b | **nenhuma janela modal na tela do dono** (achado na 1ª rodada, 20/11/2026 16:54: a janela "Sodium Renderer - Unsupported LWJGL") | a chave põe no client o `-Dsodium.checks.issue2561=false`; a vigia do lote mata o jogo que abrir sem ela | o jogo abre com o Sodium sem janela; a vigia diz "abriu com a propriedade" em cada rodada com a chave |

> ⚑ **A lição (o integrador, 20/11/2026): o Loom sobe o LWJGL do dev para o 3.3.2 quando o Gradle roda no Java ≥ 19.** O
> `LWJGL3UpgradeLibraryProcessor` do Loom 1.18.4 troca o LWJGL de todo run quando o `JavaVersion.current()` (o Java do GRADLE, o 25 que
> o Loom 1.18 exige) é o 19 ou mais novo, mesmo com o jogo rodando no 17; o `Version.getVersion()` diz "3.3.2-snapshot". O jogo do
> jogador (o launcher) roda o 3.3.1 do 1.20.1. O Sodium 0.5.13 recusa qualquer LWJGL que não o 3.3.1 com uma janela modal na área de
> trabalho (o `PreLaunchChecks`, a checagem 2561). O caminho: a propriedade que o próprio Sodium lê, `sodium.checks.issue2561=false`, só
> com a chave. O LWJGL 3.3.1 no dev daria pela propriedade `fabric.loom.runtimeJavaCompatibilityVersion=17` do Loom, mas os natives do
> 3.3.1 não estão no cache do Gradle: fica o 3.3.2 (a decisão do integrador; nada se baixa).

## 3. O FPS (o roteiro `alpha-g0-fps`: o `e1-fps-base` passo a passo, com a trava `maquina-sozinha`)

As 3 cenas da E1, 60 s cada, livre e como o jogador, a 680M, 1.920 × 1.200, 12 chunks, num mundo novo; a criatura desligada (a regra
`criaturasDaNoite`: a medida é dos gráficos; a V1 mede a criatura com o Sodium). **O `run/options.txt` é o da base da E1** (a tela
cheia, o Detalhado, as nuvens detalhadas): a pasta de build nova não tem o `options.txt`, e o jogo abriu numa janela de 854 × 480 (a 1ª
base da G0, 20/11/2026 16:43: o ermo deu 918 FPS no livre contra 462 da E1; descartada e guardada à parte).

| id | a configuração | a chave e o que fica em `run/` | o critério |
|---|---|---|---|
| G0.4 | sem nada (a base de novo, no main de hoje) | nenhuma | as 6 medidas passam no conferidor da E1 (uma linha do CSV por quadro, os segundos a ±1%, a ordem mediana ≤ p95 ≤ p99 ≤ pior, o VSync e o teto de cada modo); comparada com a base da E1 (o doc 05) |
| G0.5 | com o Sodium | `-Pdevilsden.render=sodium`; o `sodium-options.json` de fábrica | idem; o FPS contra a G0.4, cena a cena |
| G0.6 | com o Sodium e o Iris, sem shader | `-Pdevilsden.render=iris`; `config/iris.properties` com `enableShaders=false` | idem |
| G0.7 | com o Photon cru (a referência para a G1 e a G3, não a meta) | `-Pdevilsden.render=iris`; `enableShaders=true`, `shaderPack=photon-b7a37418.zip`, `BLOCK_ENTITY_SHADOWS=true` | idem; anotado com o aviso: o perfil de fábrica do Photon com a sombra dos BEs, sem ajuste |

## 4. As regressões (o roteiro `alpha-g0-fotos`, as 4 configurações lado a lado, no mesmo mundo `medida_alpha_g0_1`)

Os lugares são os que o jogo acha (o `/dd`), a partir da âncora da avenida da E1 (-2716, -4624). O critério compara cada foto com a de
"sem nada"; o Photon cru só se anota (o visual com shader é da G1 e da G2).

| id | a regressão | a cena | o critério |
|---|---|---|---|
| G0.8 | a luz da face rente da via | `dd ferrovia ir divisa 0 lado 6 2` | as faces de lado da via com a luz de sem nada; nenhuma face preta à luz do dia (a lição `a-face-paralela-pega-a-luz-do-vizinho`) |
| G0.9 | o sorteio da variante do trilho | `dd ferrovia ir divisa 0 ao_longo 10 2` | as mesmas peças nos mesmos lugares; se mudarem, só se anota (o contrato é a proporção da mistura, não a peça de cada lugar) |
| G0.10 | os translúcidos | `dd vidro ir trincado 0 frente 3 0`; `dd vidro ir furado 0 frente 6 0 loja` | o vidro à vista, o de dentro visto através dele, nenhum buraco nem vidro sumido |
| G0.11 | as águas tingidas | `dd ir_bioma ...floresta_morta`, `dd ir_fluido devilsden_terra:agua_contaminada 32 10 0 55` | a cor oliva turva de sem nada, não o azul da água do jogo (a 0.5.13 consertou a cor dos fluidos de mod) |
| G0.12 | a neblina da manhã | o ermo da E1 às 6h (`time set 0`) | a vista fecha a ~40 blocos na mesma cor: **a neblina do terror não some com o Sodium** |
| G0.13 | a tempestade de areia | `dd ir_bioma ...deserto_queimado 1 30 3`, `clima evento tempestade_de_areia` | a vista fecha a ~9 blocos; 1 s e 10 s depois do `clima parar`, o que estava atrás da areia volta inteiro (o corte por neblina do Sodium: nenhum chunk faltando) |
| G0.14 | o céu fechado | `clima evento raios_secos` no ermo | o céu cinza escuro e as nuvens escuras, como sem nada |
| G0.15 | o tremor | `clima evento terremoto` e o `gravar 3 g0_tremor 10` | a câmera treme na folha (os quadros deslocados entre si), como sem nada |
| G0.16 | os carros desenhados com a escala −1 | a avenida da E1 e `dd ir_carro avenida 0 diagonal 6 2` | o carro inteiro, cada face do lado certo (nenhum "do avesso": a 0.5.13 consertou o BE espelhado) |
| G0.17 | a noite igual | a rua da avenida à meia-noite, sem tempestade, `brilho 0.5`, sem a visão noturna (o fim do `alpha-g0-fps`) | a luminância média da foto igual à de sem nada (±5%) com o Sodium e com o Iris sem shader; o Photon cru só se anota (casar a noite é a G1) |
| G0.18 | a criatura (o desenhista da V1) | três de vitrine sem IA, à meia-noite, com a visão noturna (a forma) | a criatura inteira, a pele e as partes como sem nada |
| G0.19 | o log | as 4 rodadas e as 2 da sombra | nenhum erro de mixin, nenhum "Invalid rotation" nem "Failed to load model", nenhuma exceção do Sodium ou do Iris |

Também se olham, nas mesmas fotos: a cancela, os fios e o avião ao meio-dia (os nossos desenhistas com a guarda, com e sem o Iris).

## 5. Os docs e a passagem

- O doc 24 (`docs/arquitetura/24-os-graficos.md`, novo): a base (a guarda, a chave, o FPS, as regressões e o como medir de novo); as linhas do
  `00-mapa.md` (no mapa desde 21/11/2026; antes, num arquivo à parte, até a Q8).
- As fichas do Sodium e do Iris em `docs/modpack/` (a licença, a versão, o lado, o que mexe, o que se mediu) e a linha de cada uma no
  `00-catalogo.md`.
- O `python lab/t_docs.py` passa. As linhas da memória vão na passagem ao integrador.

## 6. O julgamento (20/11/2026, 22:30)

| id | o resultado |
|---|---|
| G0.1 | ✔ o `ContaDaGuardaTest`: 5 de 5 (a vaga leve, 16:32) |
| G0.2 | ✔ antes: o avião, a lança e a cruz da cancela e o fio somem (só as sombras); depois: à vista e com a sombra (a prancha `g0-sombra-antes-depois.jpg`) |
| G0.3 | ✔ o Sodium e o Iris abrem do cache, `--offline`; nenhum ERROR além do 401 do dev, nenhum erro de mixin nas 12 rodadas que abriram o mundo |
| G0.3b | ✔ depois do conserto, a vigia confirmou a propriedade em todas as rodadas com a chave; ✘ as 2 janelas de 16:54 e 16:55 (antes da trava) |
| G0.4 a G0.7 | ✔ as 24 medidas (a tela cheia, a máquina sozinha); a 1ª base (a janela de 854 × 480) descartada |
| G0.8 a G0.15, G0.17, G0.18 | ✔ iguais com o Sodium e com o Iris sem shader; o Photon cru apaga a neblina, a areia e o céu fechado e clareia a noite (a G1) |
| G0.16 | ✘ **com o Iris, os veículos perdem as camadas de cima** (o Sodium sozinho: ✔): o conserto é do desenhista do Carros |
| G0.19 | ✔ nenhum "Invalid rotation" nem "Failed to load model" |
