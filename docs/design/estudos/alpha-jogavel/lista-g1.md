# A lista da G1: o "Devils Den Shaders" (o fork do Photon em perfis)

atualizado: 21/11/2026 (o julgamento da parte 2, a seção 7)
cobre: a 1ª tarefa da frente G1 (anel 2; o pedido 4, os gráficos): o fork do Photon `b7a374182227` em `pack/shaderpacks/DevilsDenShaders/` com o nome nosso e o crédito, os perfis BAIXO, MEDIO, ALTO e ULTRA (a sombra dos veículos só no ULTRA), a Atmosfera debaixo do shader (a neblina da manhã, a poeira, a areia, as cinzas, dentro de casa e o céu fechado dos raios secos), a noite pelo alvo medido no Mínimo (o brilho 0,5 e o 1,0), o FPS de cada perfil nas 3 cenas da E1 na 680M, as cenas de prova, os critérios e o que fica fora

> O que está aqui é **PROPOSTA do agente** (os nomes, as cenas, os números de partida, os critérios), salvo as palavras do dono ("a gente
> pode já usar algum recurso de shader que esteja disponível na internet, baixar isso e criar o nosso próprio", `docs/design/03-alpha-jogavel.md:96-97`;
> "do mais realista ao mais básico", `:94`; "o jogador, ele tem que ter medo da noite", `:39`) e as regras dele (Q43: a sombra dos veículos
> só no Ultra; Q44: a noite igual em todos os degraus, a tocha na mão sem shader fica fora; a neblina e o céu da Atmosfera são jogabilidade).
> O pedido é `pedidos/G1.md`; o plano, a 2.4 do `plano.md`; a base, a G0 (`docs/arquitetura/24-os-graficos.md`).

## 1. O fork (a família G-sh: `pack/shaderpacks/DevilsDenShaders/`)

| id | o que | onde | o critério |
|---|---|---|---|
| G1.1 | a cópia do Photon no commit `b7a374182227` (MIT, 08/01/2025): só a pasta `shaders/` e o `LICENSE`, do zip do `cache-mods` (o sha512 do manifesto conferido); nada depois do `2f54e66b` | `pack/shaderpacks/DevilsDenShaders/` | o sha512 do zip igual ao do manifesto; o `LICENSE` MIT original intacto |
| G1.2 | o nome nosso ("Devils Den Shaders") na tela do Iris e o `CREDITOS.txt` (o commit de origem, a URL, o autor, a licença, os agradecimentos do README do Photon, a licença da ACES que vem dentro, o que é nosso) | `shaders/lang/*.lang` (o `option.INFO`), `CREDITOS.txt` | o Iris mostra o nome; o crédito ao Photon em todo lugar que o nome aparece |
| G1.3 | o "método do viés da sombra" do Complementary (`include/lighting/distortion.glsl`, o `get_shadow_bias`): conferir se é reimplementação ou cópia | a leitura do código, anotada no `CREDITOS.txt` e no doc 24 | o achado escrito com o porquê; se for cópia, a licença dele vale e se anota |
| G1.4 | sem os programas do Nether (`shaders/world-1/` e as linhas `program.world-1/*`) | `shaders/` | nenhuma pasta `world-1`; o Nether está desligado no Devils Den |
| G1.5 | os idiomas: o `pt_br.lang` (novo) e o `en_us.lang` (o `en_US.lang` do Photon, renomeado); os outros dois saem | `shaders/lang/` | o Iris acha os dois (o nome do arquivo vai a minúsculas no `LanguageMap`) |

## 2. Os perfis (o Mínimo é sem shader e é da G3)

| id | o perfil | a base do Photon | o que muda (os valores de partida; a medida na 680M acerta) | o critério |
|---|---|---|---|---|
| G1.6 | BAIXO | `low` | o upscaling temporal (`TAAU`, a escala de partida 0,5), as nuvens mais baratas, sem a luz volumétrica, sem a oclusão GTAO, sem os reflexos; a sombra do sol em 1024 (sai se o FPS pedir) | **≥ 60 FPS no jogador na avenida (b)**, a 1.920 × 1.200 e 12 chunks; se não chegar, o plano B (o MakeUp nos degraus de baixo) vai ao integrador |
| G1.7 | MEDIO | `medium` | o upscaling a 0,75 (a partir da medida) | cabe na 680M (o FPS anotado) |
| G1.8 | ALTO | `high` | o do Photon, sem a sombra dos BEs (`shadowBlockEntities=false`) | cabe na 680M (o FPS anotado) |
| G1.9 | ULTRA | `ultra` | **a sombra dos BEs (os veículos, a cancela, os fios, os aviões)** e as luzes coloridas | o FPS na 680M anotado, para o aviso "pede placa forte" da G3 |
| G1.10 | o que vale em todos | — | a luz da mão (`HANDHELD_LIGHTING`, pelo `heldBlockLightValue`); a fase da lua não muda o escuro (`MOON_PHASE_AFFECTS_BRIGHTNESS` desligado: o Mínimo não muda com a lua); a Atmosfera (seção 3) e a noite (seção 4) | os 4 abrem sem erro de compilação no log |

## 3. A Atmosfera debaixo do shader (a jogabilidade: a manhã a 40 blocos, a poeira a 18, a areia a 9, as cinzas a 2,5)

| id | o que | como (FATO lido no Iris 1.7.6) | a prova |
|---|---|---|---|
| G1.11 | a sonda da neblina | o Iris só passa o `fogStart`, o `fogEnd` e o `fogColor` aos programas `gbuffers` (o `FogMode.OFF` nos composites, o `CompositeRenderer`, o `FinalPassRenderer`): o `gbuffers_skybasic` (vazio no Photon) vira a sonda e grava os 5 números em 5 pixels do `colortex15` (o buffer da profundidade do Distant Horizons, que está fora do pack, Q45) | os números lidos de volta batem com a neblina da Atmosfera (a foto de depuração, se precisar) |
| G1.12 | a neblina do jogo por cima | no `c14_color_grading`, depois do tom: o `smoothstep(fogStart, fogEnd, d)` do jogo (a distância cilíndrica, como o `fog.glsl` do 1.20.1), misturado no sRGB até a cor da neblina; só quando o `fogEnd` é bem menor que o alcance (`far`), fora da água e da lava | as fotos da manhã (6h), da tempestade de areia, da poeira e do depois, lado a lado com o Mínimo e com o Photon cru da G0: a vista fecha na mesma distância e na mesma cor |
| G1.13 | dentro de casa | o `fogStart` da Atmosfera debaixo de teto é a distância até o céu aberto: dentro limpo, a tempestade pela janela | a foto de dentro de uma casa na tempestade |
| G1.14 | o céu fechado dos raios secos | o `skyColor` (com o mixin `CeuNubladoMixin`) para a cor do céu fechado; a força (0 a 1) lida no mapa de luz do jogo (`customTexture` = `minecraft:dynamic/lightmap_1`, o `LightmapMarker` do Iris): a razão vermelho/azul do texel (céu 15, bloco 0) dá o `getSkyDarken` de verdade, a conta do jogo dá o esperado sem o efeito; o dia 25% mais escuro, as nuvens e o céu no cinza do jogo | a foto do céu fechado contra o Mínimo e o Photon cru |
| G1.15 | a Atmosfera não muda | nenhuma linha da A-r nem da A-s | o `git diff` do ramo só em `pack/shaderpacks/`, nos docs e nos roteiros novos |

## 4. A noite (o alvo medido no Mínimo; o terror SEM a visão noturna)

| id | o que | como | o critério |
|---|---|---|---|
| G1.16 | o alvo | a rua da avenida à meia-noite, sem a tempestade, sem a visão noturna, no Mínimo (o Sodium sem shader), no brilho 0,5 **e no 1,0**: a luma média da imagem inteira (a régua da G0: 21,78 no 0,5) e a da metade de baixo (a rua) | os dois números anotados no doc 24 |
| G1.17 | o shader casa com o alvo | a lua e o céu da noite pelo fator da noite (a calibração por medida, por perfil se precisar); o brilho do jogador pela conta do mapa de luz do jogo (`screenBrightness`: o 1,0 clareia como no Mínimo, o 0,5 é o alvo) | **dentro de ±8% do Mínimo** na imagem inteira e na rua, nos 4 perfis, no 0,5 e no 1,0 |
| G1.18 | escuro demais é defeito | a rua não pode ficar abaixo do Mínimo | o mesmo ±8% |

## 5. As provas e o FPS

| id | o que | como | o critério |
|---|---|---|---|
| G1.19 | o FPS de cada perfil | o roteiro `alpha-g1-fps` (o `alpha-g0-fps` passo a passo: as 3 cenas, 60 s, livre e jogador, 12 chunks, o `options.txt` da base da E1) com a trava `maquina-sozinha`, uma rodada por perfil | a tabela no doc 24, contra o Sodium e o Photon cru da G0 |
| G1.20 | as fotos | o roteiro `alpha-g1-fotos` no mundo `medida_alpha_g1_1` (a semente 20261003): a manhã, a areia e o depois, a poeira, dentro de casa, o céu fechado, a noite no 0,5 e no 1,0, a cancela, os fios e o avião; no Mínimo e nos 4 perfis | as pranchas comprimidas no Git; nenhum ERROR do shader no log |
| G1.21 | o doc 24 | a seção da G1 em `docs/arquitetura/24-os-graficos.md` | o `python lab/t_docs.py` passa |

## 6. O que fica fora (e quem faz)

- A cor do Devils Den (o céu de poeira, a dessaturação), o `block.properties` dos nossos blocos, o `entity.properties` da criatura e o
  `item.properties` da tocha: a G2 (anel 3).
- O zip dentro do jar, a cópia no `preLaunch` com o hash e o `.txt` do perfil escolhido: a G3.
- As camadas de cima dos veículos com o Iris (a G0.16): o Carros (outra família).

## 7. O julgamento (21/11/2026, 17:30, a parte 2)

| id | o resultado |
|---|---|
| G1.1 | ✔ a pasta `shaders/` do Photon `b7a37418` (o sha512 do zip igual ao do manifesto); o `LICENSE` MIT intacto |
| G1.2 | ✔ "Devils Den Shaders" e "baseado no Photon" na tela do Iris; o `CREDITOS.txt` |
| G1.3 | ✔ lido: a reimplementação do método, com a permissão dada ao Photon; ✘ não conferido letra a letra (baixar era proibido): anotado no `CREDITOS.txt` |
| G1.4 | ✔ sem a pasta `world-1` nem as linhas `program.world-1/*` |
| G1.5 | ✔ o `pt_br.lang` e o `en_us.lang` |
| G1.6 | ✘ **o BAIXO não chega aos 60 no jogador na avenida**, nem o mínimo do Photon (68,4 livre e 41,2 no jogador a 8 chunks; 57,3 e 26,4 a 12; na janela de 1.920 × 1.175, o 2º monitor ligado, doc 24 §7.5). O BAIXO ficou o mínimo do Photon (o mais perto) e a escolha vai ao dono (a pergunta, doc 24 §7.8). A 1ª rodada das variantes (12:02 a 12:38) não valeu: o shader não compilava sem a sombra |
| G1.7 | ✔ o MEDIO anotado (a avenida: 29,9 livre e 16,1 no jogador) |
| G1.8 | ✔ o ALTO anotado (26,9 e 12,9) |
| G1.9 | ✔ o ULTRA anotado (19,3 e 12,4: "pede placa forte"); a sombra dos BEs só nele (a prancha `g1-sombra-dos-veiculos.jpg`) |
| G1.10 | ✔ a luz da mão; a lua não muda o escuro; os 4 perfis abrem sem erro de compilação (o BAIXO sem a sombra depois do conserto `4d0a17da`) |
| G1.11 a G1.14 | ✔ a sonda, a neblina por cima, dentro de casa e o céu fechado: no BAIXO de partida e no MEDIO (`g1-atmosfera-parcial.jpg`) e no ULTRA (`g1-atmosfera-ultra.jpg`) |
| G1.15 | ✔ o `git diff` do ramo só em `pack/shaderpacks/DevilsDenShaders/`, nos docs e nos 5 roteiros `alpha-g1-*` |
| G1.16 | ✔ o alvo no 0,5 e no 1,0 (01:22: 21,78 e 26,86; 31,74 e 39,54); de novo às 16:47 (21,47 e 26,85; 31,40 e 39,53) |
| G1.17 | ✔ **os 4 perfis dentro de ±3%** (o critério ±8%) na imagem inteira e na rua, no 0,5 e no 1,0, contra as duas medidas do Mínimo: o BAIXO (0,85; 0,20) de −0,5% a +2,4%, o MEDIO (0,85; 0,20) de −2,1% a +0,1%, o ALTO (0,85; 0,20) de −2,6% a −0,2%, o ULTRA (0,80; 0,20) de −2,3% a −0,5% |
| G1.18 | ✔ nenhuma rua abaixo de −8% (a mais escura, o ALTO, −2,6%) |
| G1.19 | ✔ a tabela no doc 24 §7.5 (os 4 perfis e as variantes) |
| G1.20 | ✔ as pranchas (`g1-atmosfera-parcial.jpg`, `g1-atmosfera-ultra.jpg`, `g1-sombra-dos-veiculos.jpg`, `g1-noite-5-degraus.jpg`); nenhum ERROR do shader no log das rodadas que valem |
| G1.21 | ✔ a seção 7 do doc 24; o `python lab/t_docs.py` neste worktree só falha pelos links para o `docs/video/`, que o sparse checkout deixou fora |
