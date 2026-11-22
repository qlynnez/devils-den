# A AA-1b: a autoauditoria da Alpha com tudo junto (os gráficos, as noites com o shader, as pranchas, o kit e a 2ª noite do dono)

atualizado: 22/11/2026
cobre: a 2ª metade do pacote 1 da autoauditoria da Alpha jogável (o corte do integrador, 21/11/2026): o medidor das linhas dos gráficos (a G0, a G1, a G3 e a G0b) e das ~49 linhas que a AA-1a deixou (as capturas, o FPS, o WAV e o kit), o custo do desenho da criatura nos degraus, as noites medidas com o shader (uma por roteiro), o achado A-11 da 1ª noite (o controle e a prova do conserto), a luma da noite nos degraus, as pranchas do dono (as criaturas, o loot e os degraus), o kit de escuta final (o eco, o vento e a voz), a 2ª noite do dono pronta para ele, os achados com a frente dona e o conserto mínimo, o não feito e o custo

> Tudo aqui é medida e julgamento do agente da AA-1b; as metas são as PROPOSTAS do plano e das listas, não números do dono. O que o
> dono pediu: "o jogador, ele tem que ter medo da noite" ([[../../03-alpha-jogavel]], `:39`) e a qualidade gráfica "do mais realista ao mais
> básico" (`:94`). Os consertos não são da AA: voltam aos MESMOS agentes das frentes, pelo integrador. O molde é a [[aa-1a]].

## 1. A base e o corte

- **O ramo:** `alpha-aa1b` (o worktree `C:\Users\pedro\.devilsden-build\wt-alpha-aa1b`, sem fotos e sem vídeo pelo sparse checkout), a partir
  da junção 23 (`e3860069`). Os merges, na ordem: o `27dd8db5` (a junção 23 com a V4-p2f e a V5-p1j, o conserto do A-10; o código final da
  noite, 01:54) o `4dd026d8` (a junção 24 com o conserto do A-11 da V5-p1, o `9bc04e81`; 04:42) e o `5b3a84fb` (**o main final**, o 25º expresso todo
  verde, com a 8ª onda da V4-p2 e da V5-p1; 10:05). O 26º que vem só leva o laço da porta da V4-p2, e não toca a encenação nem o ensino. Só arquivos novos: os roteiros
  `alpha-aa1b-*`, este relatório e as pranchas `aa-1b-*.jpg`.
- **As pastas fora do Git:** a de medida, `C:\Users\pedro\.devilsden-build\wt-alpha-aa1b-build` (o lote `aa1b_lote*.sh`, as filas
  `aa1b_vez*.sh` e `aa1b_cadeia*.sh`, as contas `aa1b_analise.py`, as saídas em `resultados\<tipo>\`); a de jogo do dono,
  `C:\Users\pedro\.devilsden-build\wt-alpha-dono2-build` (a seção 8).
- **Tudo junto:** a chave `-Pdevilsden.render=iris` (o Sodium 0.5.13, o Iris 1.7.6 e o Devils Den Shaders entregue no `preLaunch`) e a
  `-Pdevilsden.som` (o Sound Physics Remastered 1.5.1 com o preset do pack, que agora vem pelo build: o A-03 da AA-1a consertado, provado na
  R0: "15 tags de material na refletividade e 15 na oclusão"). Sem o shader só o kit (o som não depende do desenho) e o controle do A-11.
- **A tela:** a janela pedida do tamanho da tela (o `overrideWidth` 1920 e o `overrideHeight` 1200 no `options.txt` da base da E1, a reserva
  da lição [[../../../aprendizados/a-tela-cheia-cai-com-a-sessao-bloqueada]]), mas **a tela cheia pegou em todas as 30 medidas de FPS desta
  noite** (1.920 × 1.200, `tela_cheia=sim` no `resumo.csv` de cada uma).
- **O corte do integrador (22/11, 01:25 e 05:03):** a máquina era o gargalo. O FPS dos degraus nas 3 cenas é o da G3 e o dos perfis, o da
  G1-p2 (o mesmo shader final); a AA-1b mediu só o que nenhuma medida cobria: o custo do desenho nos degraus, o FPS do jogador nas noites
  com o Baixo, a luma da noite nos 5 degraus.

## 2. Como foi medido

| a rodada | o roteiro | o mundo (a semente) | a trava | quando (22/11/2026) |
|---|---|---|---|---|
| R0, o aquecimento (o 1º build da pasta nova, as chaves) | `alpha-aa1b-aquece` | `teste_aa1b_aquece` (20261003) | a fila | 01:39 a 01:43 |
| R2, o custo do desenho da criatura (0, 5, 10 e 20; de perto, a meia distância e de longe; no Mínimo, no Baixo e no Ultra) | `alpha-aa1b-custo` | `teste_aa1b_custo` (20261003) | a máquina sozinha | 01:52 a 02:06 |
| R5, as 4 noites da N3 forçada, uma por roteiro (o ermo parado, o ermo foge, a avenida foge, o mercado parado), o Baixo | `alpha-aa1b-n-ermo-parado`, `-n-ermo-foge`, `-n-rua-foge`, `-n-mercado-parado` | `medida_alpha_aa_7` (20261003) | a máquina sozinha | 02:23 a 03:08 |
| R6, a 1ª noite natural (o A-10), o ermo batendo (N3) e o abrigo posto (N5), o Baixo | `alpha-aa1b-n1`, `-n-ermo-bate`, `-n5-abrigo` | `medida_alpha_aa_8` e `_9` (20261003) | a máquina sozinha | 03:08 a 03:44 |
| o controle do A-11 (a N1 sem shader, a distância 12, no mesmo ponto e olhar) | `alpha-aa1b-n1-sem` | `medida_alpha_aa_10` (20261003) | a máquina sozinha | 04:14 a 04:29 |
| a prova do conserto do A-11 (a N1 com o Baixo, o jogador virando uma vez em cada janela) | `alpha-aa1b-n1-k` | `medida_alpha_aa_11` (20261003) | a máquina sozinha | 04:55 a 05:09 |
| R7, a prova do caminho da 2ª noite do dono (até o `entregar`) | `alpha-aa1b-dono2-prova` | `teste_aa1b_dono2` (20261122), a pasta do dono | a fila | 05:14 a 05:19 |
| a prova dos vultos do A-11 (o jogador virando 10 s a cada ~37 s), no main final (`5b3a84fb`) | `alpha-aa1b-n1-v` | `medida_alpha_aa_12` (20261003) | a máquina sozinha | 10:35 a 10:48 |
| R4, as pranchas (as 16 ações, de perto, as condições reais, a caça no escuro, o loot), o Baixo | `alpha-aa1b-pranchas` | `teste_aa1b_pranchas` (20261003) | a fila | 07:38 a 07:47 |
| R3, o kit de escuta (o vento, o eco, a voz, os 5 materiais novos), com o WAV do jogo | `alpha-aa1b-kit` | `teste_aa1b_kit` (20261003) | a máquina sozinha + o `som_wav.sh` | 08:00 a 08:23 |
| a luma da rua à meia-noite nos 5 degraus (o brilho 0,5 e o 1,0) | `alpha-aa1b-luma` | `teste_aa1b_luma` (20261003) | a fila | 08:25 a 08:32 |
| de perto refeito (na R4, a vitrine de 1 não caiu na frente da câmera; aqui o `summon` a 3 blocos) | `alpha-aa1b-perto` | `teste_aa1b_perto` (20261003) | a fila | 08:3x a 08:48 |

Sem o jogo, depois: `lab/calibra_noite.py noites|presa`, `lab/entidades_no_save.py`, `lab/captura.py`, `lab/analisa_som.py tudo|kit` e o
`aa1b_analise.py` da pasta de medida (o FPS de fundo das noites, o custo alinhado às janelas do `MedidorDoDesenho`, a luma, as pranchas).
Cada rodada passou por uma fila que **cede** à V4-p2, à V5-p1, ao build com a pista reservada e, depois do 24º, à fumaça da P1 (o pedido do
integrador); as medidas, pela trava `maquina-sozinha`.

## 3. O medidor (as linhas da AA-1b)

O ✓ e o ✗ são do medido hoje, ou da medida da frente que a cobre, citada; o "—" diz por que não se refez.

### 3.1 Os gráficos (a G0, a G1, a G3 e a G0b: 66 linhas, 56 do mundo ou de uma medida)

| as linhas | hoje | a prova |
|---|---|---|
| G0.1 a guarda do quadro | ✓ (o `ContaDaGuardaTest` no trem: 1.637 casos no 23º) | o relatório do expresso 23 |
| G0.2 a prova com a sombra | ✓ coberta (a G0, 20/11; a sombra dos BEs no ULTRA de hoje, a G1-p2) | `g0-sombra-antes-depois.jpg`, `g1-sombra-dos-veiculos.jpg` |
| G0.3 a chave do render | ✓ (os jars do Sodium e do Iris do `cache-mods` com o sha512 do manifesto, lido hoje; "Loading 74 mods"; nenhum erro de mixin em 11 rodadas) | os logs `saida_alpha-aa1b-*` |
| G0.3b nenhuma janela modal | ✓ (a vigia: "abriu com a propriedade" em toda rodada com o render; e matou, às 04:01, o controle que abriu sem o Sodium: o lote da AA-1b, consertado) | os `vigia.log` |
| G0.4 a G0.7 o FPS de base, do Sodium, do Iris e do Photon cru | ✓ coberto (a G0, 20/11, a tela cheia e a máquina sozinha; a base não muda com a junção) | o doc 24 §3 |
| G0.8 a G0.15, G0.17 as regressões | ✓ coberto (a G0 sem shader; a Atmosfera debaixo do shader final, a G1-p2: `g1-atmosfera-ultra.jpg`) | o doc 24 §4 e §7.6 |
| G0.16 os veículos com o Iris (a G0b) | ✓ hoje (o ônibus, o hatch, a ambulância e o baú da vitrine da L2 no Baixo: inteiros, a ferrugem e os vidros, nada do avesso) | `aa-1b-loot.jpg` |
| G0.18 a criatura com o Sodium e o Iris | ✓ hoje (as 20 criaturas inteiras no Mínimo, no Baixo e no Ultra; a sombra delas no Ultra) | as fotos `aa1b_custo_*_20_*` |
| G0.19 o log | ✓ hoje (0 "Failed to load model" e 0 "Invalid rotation" em todas as rodadas; o único ERROR, o 401 do dev) | os logs |
| G1.1 a cópia do Photon | ✓ hoje (o sha512 do `photon-b7a37418.zip` igual ao do manifesto; o `LICENSE` MIT) | lido |
| G1.2 o nome e o crédito | ✓ hoje pela leitura (o `option.INFO = Devils Den Shaders`, o `CREDITOS.txt`); a tela do Iris, a G1 | lido |
| G1.3 o viés da sombra | ✓ a G1 (lido, anotado no `CREDITOS.txt`) | — |
| G1.4 sem o Nether, G1.5 os idiomas | ✓ hoje (nenhum `world-1`, 0 linhas `world-1`; o `pt_br.lang` e o `en_us.lang`) | lido |
| G1.6 o BAIXO ≥ 60 no jogador na avenida | ✗ (a G1-p2: 41 no jogador a 8 chunks; hoje, na noite da avenida com a caçada, **45 FPS de média e o 1% a 15**): a Q53 do dono | a seção 4.4 |
| G1.7 a G1.9 os perfis MEDIO, ALTO e ULTRA | ✓ anotados (a G1-p2); hoje, o Ultra num chão vazio à noite, 29 FPS ("pede placa forte") | a seção 5 |
| G1.10 os 4 perfis abrem | ✓ hoje ("Using shaderpack: DevilsDenShaders.zip" em toda rodada com o shader; 0 "Failed to create shader rendering pipeline") | os logs |
| G1.11 a G1.14 a Atmosfera debaixo do shader | ✓ coberto (a G1-p2, o mesmo shader) | `g1-atmosfera-parcial.jpg`, `g1-atmosfera-ultra.jpg` |
| G1.15 o diff só no shader | ✓ (histórico: o ramo da G1) | — |
| G1.16 a G1.18 a noite pelo alvo | ✓ hoje: a rua à meia-noite na mesma tela e na mesma rodada, contra o Mínimo (20,84 no 0,5; 29,76 no 1,0): a imagem de +1,1% a +3,9% no 0,5 e de +3,5% a +5,4% no 1,0; a rua de -0,3% a -3,1% (o critério ±8%); nenhuma rua abaixo de -8% | `aa-1b-degraus.jpg`; `resultados\luma\` |
| G1.19 o FPS de cada perfil, G1.20 as fotos, G1.21 o doc | ✓ a G1-p2 | o doc 24 §7 |
| G3.1 a G3.3 o botão, a tela, o "Personalizado" | ✓ a G3 (21/11) | `g3-telas.jpg` |
| G3.4 a escolha guardada | ✓ hoje ("o degrau guardado: baixo (22/11/2026 03:33)" na abertura seguinte) | `saida_alpha-aa1b-n1-k.log` |
| G3.5 o `ddc graficos` | ✓ hoje (o `degrau` em toda rodada com o shader; o `primeira` na R7) | os `roteiro.log` |
| G3.6 a G3.10 o aplicar e o terror igual | ✓ hoje (sem reiniciar; a simulação 12 e o brilho 0,5 em toda medida) | os `resumo.csv` |
| G3.11 a G3.14 a 1ª abertura | ✓ hoje (a R7, a pasta nova do dono: "o degrau guardado: nenhum (a 1ª abertura pergunta)", sem shader até a escolha, a tela em português com a placa, a sugestão do Baixo e o áudio posicional) | `aa1b_dono2_primeira.png` |
| G3.15 a G3.17 o zip no jar, a cópia, o pacote | ✓ hoje ("COPIADO" nas duas pastas novas; o SHA-256 do zip do jar `40511760...` igual nos dois builds de pastas diferentes: reprodutível; era `3599704e...` na G3, antes do shader da G1-p2; "o iris.properties conferido: NADA") | os logs da R0 e da R7 |
| G3.18, G3.19 os padrões do YOSBR | ✓ hoje pela leitura (`version:3465`, as opções do Baixo, `directionalAudio:true`, nenhum brilho; o `iris.properties` com o nosso desligado) | lido |
| G3.20 a JUnit | ✓ o trem | — |
| G3.21 o FPS dos degraus | ✓ com ressalva, a G3 (a janela de 1.920 × 1.175); não refeito (o corte do integrador). A tela cheia pegou em toda medida desta noite: a G3.21 em tela cheia pede só o lote da G3 (42 min) com a máquina livre | o doc 24 §8.7 |
| G3.22 a luma da noite em cada degrau | ✓ hoje: o Baixo +3,9%, o Médio +1,9%, o Alto +2,0%, o Ultra +1,1% (o 0,5): **o Médio, o Alto e o Ultra, que clareavam a noite de 7,5% a 12% na G3 (o shader do WIP), agora ficam a +2%** (o shader da G1-p2) | `aa-1b-degraus.jpg` |
| G3.23, G3.24 a pasta nova e a troca | ✓ a G3; a pasta nova de novo hoje (a R0 e a R7) | — |
| G3.25 o log | ✓ hoje (nenhum ERROR do `devilsden_graficos`, nenhuma exceção do Sodium ou do Iris) | os logs |

### 3.2 As linhas que a AA-1a deixou (~49: as capturas, o FPS, o WAV e o kit)

| as linhas | hoje | a prova |
|---|---|---|
| V1.29 o custo do desenho com a máquina sozinha (nunca tinha rodado) | ✓ (a seção 5) | `resultados\custo\` |
| V2.66 o FPS da vitrine de 48 | ✓ a V2 (20/11, a máquina sozinha); hoje, as 20 nos 3 degraus (a seção 5) | — |
| V1.24 a 2ª passada a 3 blocos | — a foto de perto (3 blocos, o chão aceso, 2 sementes, 3 degraus) não distingue a 2ª passada (a úmida) em nenhum degrau; o código a prova (a V1). O que a foto mostra: a observação O-1 da seção 9 | `resultados\perto\` |
| V1.27 a escala e a sombra | ✓ hoje: a sombra embaixo de cada uma no Ultra (o perfil desenha a sombra das entidades); no Mínimo e no Baixo, as sombras das entidades desligadas pelo degrau, sem sombra | `aa-1b-criaturas-reais.jpg` (a 1ª linha) |
| V2.65 a prancha das condições reais | ✓ hoje, no Baixo e no Mínimo: pela lua, com a tocha no chão, queimando e com a tocha na mão. ⚠ As distâncias saíram ~11 e ~27 blocos, não 8 e 24 (a vitrine de 3 caiu 3 blocos mais longe, do lugar do jogador), e a tocha no chão, a ~7 blocos delas. Pela lua, só o contorno; queimando, lê-se o fogo; a tocha na mão só ilumina com o shader (a Q44) | `aa-1b-criaturas-reais.jpg` |
| V3 P-05 e A-01 a A-16 as 16 ações no jogo | ✓ hoje: as 18 capturas (as 16 ações, o rastejar em 2 velocidades e o bote canhoto) sem quadro perdido, no Baixo; as poses se leem (o sair da terra pela metade, o enterrar quase todo, o atordoado caído, o de pé erguido, o roer e o bater com a pose da V4-p2f) | `aa-1b-criaturas-acoes.jpg`; as folhas e os vídeos em `resultados\pranchas\aa1b_v3_*\` |
| V3 P-06 o bote com o aviso, de noite | ✓ a captura (14 s; o bote a 1,3 bloco 14 s depois de invocada); **no escuro, no Baixo e no brilho 0,5, ela quase não se vê até chegar** (a folha: um vulto escuro); o aviso se ouve (o kit), não se lê na imagem | `resultados\pranchas\aa1b_caca_no_escuro\` (a folha e o vídeo) |
| V3 R-08 o braço solto, R-09 a mistura (nenhum salto ao parar e ao andar) | — o julgamento do movimento é do olho, nos vídeos (`video.mp4` de cada captura); a AA-1b viu um quadro de cada | — |
| V3 R-10 a escalada | — nenhuma semente que escala nas capturas | — |
| E1-1 o `medir_fps`, E1-6 o `andar` e o `olhar` | ✓ hoje (31 medidas; o `olhar` nas viradas da prova do A-11; o `andar` no kit) | os `roteiro.log` |
| E1-2 o FPS de base | ✓ a E1 (20/11); não refeito: a referência de hoje é o Mínimo de cada medida | — |
| E1-13, E1-14, E1-17 o WAV do jogo, o `gravar_som`, o `volume` | ✓ hoje (o "Wave File Writer" no log; 34 trechos com os segundos pedidos; o vento e o clima calados no eco) | `resultados\kit\` |
| E1-15, E1-18 o `gravar` e o `captura.py` | ✓ hoje (19 capturas, 0 quadros perdidos; as folhas e os vídeos) | `resultados\pranchas\` |
| E1-19 o `analisa_som.py`, E1-21 o kit | ✓ hoje (o `tudo` em 33 trechos; o trecho de 600 s não coube na memória do `tudo` e do espectrograma, e o `vento` dele rodou à parte; o kit de 30 sons) | `C:\Users\pedro\.devilsden-build\kit-escuta\AA-1b\` |
| E1-16 o peso da captura | ✓ a E1 (20/11); não refeito (nenhuma medida de FPS durante uma gravação) | — |
| E1-20 a estação em lote | — não usada: as pranchas e o kit saíram do lote da AA-1b e do `analisa_som.py kit`, uma rodada por tipo | — |
| S0 os 5 materiais novos "a ouvir" | ✓ gravados (os passos e o quebrar de cada um; os centroides se separam: o vidro ~6,1 kHz, o plástico ~3 a 5 kHz, o saco ~3 kHz, o papel ~1,4 a 1,6 kHz, a borracha ~0,7 a 1,3 kHz); o ouvido é do dono (o kit, de 21 a 30) | o kit |
| S1.4, S1.4b o FPS com o mod | ✓ a S1 (no dispositivo de verdade, a perda de -1,7% a +1,3%); hoje o SPR ligado em toda medida | o doc 23 S1.8 |
| S1.5a o RT60 dentro e fora | ✓ hoje, **igual à S1 no preset padrão**: o ar livre 0,03 / 0,08 s (o EDT / o T20); o quarto 1,01 / 2,83; a igreja 0,07 / 0,21; o mercado 0,42 / 2,92; o metrô 1,16 / 3,00; o galpão 0,78 / 3,52 | `resultados\kit\analise.csv` |
| S1.5b os passos e a criatura dentro e fora | ✓ hoje (os passos dentro viram um evento só, com a cauda; a voz a 5 blocos no metrô, o T20 2,0 s) | idem |
| S1.6 o kit dos 3 presets | ✓ a S1 (`kit-escuta\S1\`); a escolha entre o sutil, o padrão e o catedral é do dono | o doc 23 S1.7 |
| S2.19 a gravação de 10 min do vento | ✓ hoje: 600 s ao ar livre no leito seco, a autocorrelação do envelope sem pico de repetição (a descorrelação em 1,7 s; o maior pico depois de 2 s, 0,30 em 2,0 s, é o fim dela) | `resultados\kit\aa1b_vento_dia\vento.png` |

### 3.3 O medidor em números

| o grupo | as linhas | ✓ hoje | ✓ coberto pela medida da frente (citada) | ✗ | — (o porquê na linha) |
|---|---|---|---|---|---|
| os gráficos (a G0, a G1, a G3; a G0b é a G0.16) | 66 | 32 | 33 | 1 (a G1.6: o Baixo abaixo dos 60 na cidade, a Q53) | 0 |
| as que a AA-1a deixou (V1, V2, V3, E1, S0, S1, S2) | 45 | 25 | 9 | 0 | 11 (a V1.24 não se lê na foto; o movimento da V3, R-08 e R-09, ao olho do dono; a R-10 sem semente que escala; a E1-20 não usada) |
| **o total** | **111** | **57** | **42** | **1** | **11** (nenhum cortado calado) |

## 4. As noites com tudo junto

### 4.1 As 4 noites da N3 (a R5: o código final da noite, o Baixo, o SPR, a tela cheia)

O mundo `medida_alpha_aa_7`, os mesmos lugares e o mesmo roteiro da AA-1a (o modo de medida, o jogador de teste da E1), **uma noite por
roteiro**, e o FPS do jogador de fundo pela noite inteira (o `medir_fps 560 ... jogador fundo`). A conta: `python lab/calibra_noite.py noites`.

| a noite | o DEPOIS da AA-1a (`3e387735`, sem shader) | **a AA-1b (`27dd8db5`, o Baixo)** | o FPS do jogador (o 1% mais lento) |
|---|---|---|---|
| o ermo, PARADO | 181 s, 47,0 blocos; o contato em 8 s; morreu 26 s depois de nascer (9 golpes) | 287 s, 59,4 blocos; o contato 19 s depois de nascer; **morreu 32 s depois de nascer** (8 golpes); a graça | 59,4 (29) |
| o ermo, FOGE | 214 s, 61,3; 130 s; morreu 4,4 min depois | 249 s, 45,3; 75 s; **atordoada pelo fogo 58 tiques** (caiu na lava passageira de uma erupção: o vulcão, a Q13), voltou e **o matou 3,9 min depois de nascer** (8 golpes; a fome em 11) | 59,0 (24) |
| a avenida, FOGE | 182 s, 55,7; 157 s; sobreviveu, 0 golpes | 280 s, 59,4; 162 s; **sobreviveu**, 0 golpes; "Noite 2 sobrevivida" | **45,4 (15)** |
| DENTRO do mercado, PARADO | 199 s, 44,4; 8 s; morreu 22 s depois; 2 vultos | 287 s, 32,8; 6 s; **morreu 19 s depois de nascer** (7 golpes); 1 vulto e 2 `sem_lugar` | 49,7 (17) |

- **O horário dentro das faixas** (a V5-05, 06, 13): os sinais 4 a 8 ✓; os vultos 1 a 2, a 25,8 a 58,6 blocos ✓; a 1ª pista 37 a 88 s ✓;
  o nascer de 249 a 287 s depois das 13.000 (180 a 300) ✓, a 32,8 a 59,4 blocos (24 a 64) ✓, na luz 0 ✓; o aviso 5 a 10 s antes ✓.
- **O que segue aberto, igual ao DEPOIS:** o parado morre (o A-02: 32 s no ermo, 19 s no mercado); o corredor do ermo morre (o A-01); a
  avenida salva quem foge. **O tempo presa** (o A-04): 4 minutos de perseguição, o p95 **2 s** por minuto (a AA-1a, 3; a meta, < 1) ✗.
- **O som:** a música `CORTADA` de noite; os canais 3/247 + 2/8, sem canal 0, perdidos 0; o Sound Physics no jogo (o fator 1,00).

### 4.2 A 1ª noite natural: o A-10 consertado e o achado A-11 (a R6, o controle e as provas)

**A N1 da R6** (o mundo novo `medida_alpha_aa_8`, nada forçado, o golpe de verdade, o jogador de teste PARADO no ponto de nascer, que caiu
em (22,5; 70; 195,5), o olhar no yaw 0): o kit ✓, o chamado ✓, o título ✓, o aviso ✓; **o A-10 consertado** (a vida mínima 20, 0 mortes,
"Noite 1 sobrevivida — recorde: 1"). Mas **a revelação e os 2 vultos saíram "nenhum lugar serviu a tempo"** e **a caçada de ensino não
chegou**: ela nasceu a 52,9 blocos, com 19 s de ensino, e chegou no máximo a 19,6 blocos (se enterrou pelo tempo). Um jogador novo que
fica parado ouviria o aviso e nada mais.

**O controle** (o mesmo roteiro SEM o shader, a distância 12, no mesmo código, um mundo novo da mesma semente, o jogador posto no mesmo ponto
e olhar, lidos do save): **a revelação e os 2 vultos falharam igual** (o degrau não entra na conta); o ensino nasceu a 31,4 blocos, fez
contato em 6 s e bateu 1 vez (a vida 16,3), sem morte. Na N1 do DEPOIS da AA-1a, de (13,5; 72; 184,5), 2 blocos mais alto e ~14 ao lado,
a revelação tinha saído a 40,1 blocos. O A-11 virou dois achados (a seção 9): o lugar da revelação e dos vultos sorteado só no cone do olhar
(o A-11a) e o ensino que nasce longe e não chega (o A-11b).

**A prova do conserto** (o `9bc04e81` da V5-p1 na junção 24: o ensino nasce de 24 a 32 blocos, com o tempo contado do contato; o sorteio
cobre os 60° do "à vista", metade dos sorteios em toda a volta, e o melhor lugar fica GUARDADO e dispara quando o jogador vira para ele; o
mundo novo `medida_alpha_aa_11`, o Baixo, o mesmo ponto; o jogador virou para o yaw 180 por ~10 s às ~12.900 e às ~18.000):

| o que | o R6 (o Baixo, o `27dd8db5`) | o controle (sem shader, o `27dd8db5`) | **a prova (o Baixo, o `9bc04e81`)** |
|---|---|---|---|
| a revelação | "nenhum lugar" | "nenhum lugar" | **✓ às 12.982, a 30,5 blocos, "à vista, contra o céu do crepúsculo, no chão mole; olha 2,1 s"**: 3 s depois da virada, atrás do olhar de antes (o lugar guardado); saiu andando para o escuro |
| os vultos | 0 ("nenhum lugar" × 2) | 0 (× 2) | 0 (× 2): as janelas, [16.805 a 17.405] e [21.898 a 22.498], caíram fora das viradas; não prova nem reprova (a prova dos vultos, a seção 4.3) |
| o ensino | nasceu a 52,9 blocos; no máximo a 19,6; sem contato | 31,4 blocos; o contato em 6 s; 1 golpe (a vida 16,3) | **25,6 blocos; o contato em 4 s, a 12,2; até 0,75 bloco; 1 golpe (a vida 17)**; saiu pela saída de emergência 7 s depois do contato |
| a noite | sobrevivida | sobrevivida | **sobrevivida** |

### 4.3 A prova dos vultos no main final (o `5b3a84fb`; a mesma N1 com o Baixo, o jogador virando 10 s a cada ~37 s)

- **A revelação ✓:** às 13.028, a 27,5 blocos, "à vista, contra o céu do crepúsculo, no chão mole; olha 2,5 s"; saiu andando para o escuro.
- **O vulto ✓:** o plano tinha 1 (às 20.734); ele saiu às 21.183, 22 s depois, numa virada (o lugar guardado), a 27,5 blocos, "à vista,
  contra o céu, no chão mole; olha 3,2 s", e se enterrou no chão mole à vista (5,7 s: o que a lista aceita). As 3 rodadas de antes, com o
  olhar fixo, tinham dado 0.
- **O ensino ✗ (o achado A-11d):** nasceu a 30,1 blocos (24 a 32 ✓) e chegou a 19,0 blocos em 6 s; 10 s depois de nascer, "[caca] perdeu
  Player902 a 31,5 blocos: procura"; rondou a ~35 blocos até o teto de 60 s e se enterrou ("o fim do ensino: o tempo"): **sem contato, sem
  golpe** (a vida mínima 20, a menor distância 18,5). Na prova das 04:55 (o `9bc04e81`) ela tinha feito contato em 4 s.
- "Noite 1 sobrevivida — recorde: 1", 0 mortes ✓.

### 4.4 O ermo batendo, o abrigo na N5, o FPS das noites e nada no disco

- **O ermo batendo** (N3, a espada de ferro): ele a atordoou 1 vez; ela voltou e o matou 22 s depois de nascer, com 7 golpes (o LUTADOR; o
  DEPOIS da AA-1a: 2 atordoamentos, 6 golpes) ✓.
- **O abrigo posto na N5** (o cômodo fechado de 73 blocos de pedregulho, sem porta: o defeito da porta aberta, que a revisão achou às 03:25,
  não se mede aqui; a criatura do cômodo tirada, a caçada do diretor): a espreitadora aos 127 s (36,6 blocos), a caçadora aos 158 s (50,1);
  **a brecha em 18,1 s** (1 bloco; a lista: 15 a 30) ✓; ela o pegou 1 vez com a graça, e as 2 se enterraram ✓; 0 vultos (fechado, nada à
  vista). **A marca do posto** (a V4C-05): 53/73, depois da brecha 52/72, a 2.000 blocos 0, de volta 52/72 ✓.
- **O FPS do jogador nas noites, no Baixo, a tela cheia** (o VSync e o teto de 120 do jogo): no ermo, de 59,0 a 59,8 (o 1% mais lento de 24
  a 33); no mercado, 49,7 (17); **na avenida fugindo, 45,4 (o 1% a 15, o p95 de 43 ms)**: o Baixo abaixo dos 60 na cidade (a G1.6, a Q53).
- **Nada no disco e nada vivo ao meio-dia:** `vivas=0` ao meio-dia nas 7 noites; 0 entidades `devilsden_` nos saves `_7`, `_8` e `_9`. O save
  `_7` guarda 87 blocos de cascalho caindo em 2 chunks (o terreno sem apoio que cai quando o chunk carrega e é salvo no meio da queda: a
  AA-1a viu 15; não é da criatura).

## 5. O custo do desenho da criatura nos degraus (a R2: a V1.29 e a V2.66)

O chão de concreto à meia-noite, as mesmas sementes da V1 (`20261200` a `20261219`), sem IA, a câmera parada; o `medir_fps 20` livre em cada
estado; a tela cheia de 1.920 × 1.200; a máquina sozinha. O quadro é a mediana; "o desenho" é o do `MedidorDoDesenho` (o tempo da CPU dentro
do nosso desenhista, que com o shader corre em paralelo à placa: o custo de verdade é a diferença do quadro).

| o degrau | 0 | 5 de perto | 10 | 20 (perto) | 20 a meia distância | 20 de longe | 0 de novo |
|---|---|---|---|---|---|---|---|
| Mínimo (o Sodium sem shader): FPS; o quadro | 771; 1,20 ms | 388; 2,37 ms | 274; 3,52 ms | 168; 5,83 ms | 162; 5,93 ms | 187; 5,16 ms | 801; 1,19 ms |
| o desenho delas; as criaturas por quadro; os vértices | — | 2,0 ms; 5; 38.248 | 2,9 ms; 10; 66.328 | 5,1 ms; 20; 93.920 | 5,3 ms; 20; 56.184 | 5,0 ms; 20; 32.416 | — |
| Baixo: FPS; o quadro | 140; 6,93 ms | 128; 7,75 ms | 115; 7,84 ms | 95; 9,85 ms | 101; 8,99 ms | 106; 8,41 ms | 140; 6,99 ms |
| Ultra: FPS; o quadro | 29,2; 33,9 ms | 28,3; 34,8 ms | 28,1; 35,0 ms | 25,6; 42,2 ms | 25,6; 39,5 ms | 25,4; 38,5 ms | 28,8; 34,1 ms |
| Ultra: as criaturas desenhadas por quadro | — | 10 | 20 | **40** | 40 | 40 | — |

- **5 criaturas de perto** (o pior caso de uma noite: a N5 tem 2 caçadoras e a espreitadora) custam ao quadro +1,2 ms no Mínimo, +0,8 no
  Baixo e +0,9 no Ultra. **20** custam +4,6, +2,9 e +8,3 ms (o Ultra cai de 29 para 26 FPS).
- **No Alto e no Ultra cada criatura se desenha 2 vezes** (o `ENTITY_SHADOWS` do perfil: a passada da sombra), e a sombra dela aparece no
  chão (as fotos `aa1b_custo_ultra_20_*`); no Mínimo, no Baixo e no Médio, não. É o "pede placa forte", não um defeito.
- Os vértices batem com a V1 (20 → 88.440 na V1, 93.920 aqui com 11 no nível 0 e 9 no nível 1). A V1.29 rodou enfim com a máquina sozinha.

## 6. As pranchas do dono (pequenas, jpg, em `docs/design/estudos/alpha-jogavel/`)

| a prancha | o que mostra | o que a AA-1b viu |
|---|---|---|
| `aa-1b-criaturas-acoes.jpg` | as 16 ações da criatura no jogo (18 capturas: o rastejar em 2 velocidades e o bote canhoto), no Baixo, 3 sementes; um quadro a 45% de cada captura, recortado e clareado 1,6× | as poses se leem; as 3 criaturas têm contornos diferentes; a pele é escura (o desenho do dono), quase sem detalhe à meia-noite mesmo no chão aceso |
| `aa-1b-criaturas-reais.jpg` | de perto nos 3 degraus, as 20 com e sem a sombra, as condições reais (a lua, a tocha no chão, o fogo, a tocha na mão) no Baixo e no Mínimo, e a caça no escuro | de perto (refeito pelo `summon`, 2 sementes): o contorno e o volume se leem, as 2 sementes bem diferentes; **com o shader, a pele fica mais escura que no Mínimo sob a mesma luz** (a O-1); no escuro e pela lua, só o contorno (o terror); queimando, o fogo se lê de longe; a tocha na mão só ilumina com o shader; na caça no escuro, ela é um vulto até o bote |
| `aa-1b-loot.jpg` | os 6 móveis que guardam mais perto do centro da metrópole, de fora e abertos (a tela do jogo com os itens), e 2 veículos abertos com o sinal da tampa | **1 dos 6 móveis tinha itens** (o armário de cozinha: maçãs e carne); a geladeira, o gaveteiro, o guarda-roupa, o criado-mudo e a estante abriram vazios (a conta da L1: ~29% dos guardados da metrópole têm a tabela); o ônibus deu 1 maçã e o baú, os pães (a vitrine cheia da L2). Só itens da Alpha. Um defeito do roteiro: a foto "de fora" do criado-mudo pegou a tela anterior ainda aberta |
| `aa-1b-degraus.jpg` | a rua da avenida à meia-noite nos 5 degraus, no brilho 0,5 e no 1,0 | a noite igual em todos (a seção 3.1, a G3.22) |

Pela [[aa-1a]]: `aa-1a-vitrine.jpg` e `aa-1a-sintetico.jpg`; pela G1 e pela G3: `g1-noite-5-degraus.jpg`, `g1-atmosfera-ultra.jpg`,
`g1-sombra-dos-veiculos.jpg`, `g3-degraus.jpg` e `g3-telas.jpg` (o dia nos 5 degraus, com o shader do WIP).

## 7. O kit de escuta final (`C:\Users\pedro\.devilsden-build\kit-escuta\AA-1b\`, fora do Git: 30 sons, 106 MB)

O `analisa_som.py kit`, na convenção da S1 e da V6: os WAV e os espectrogramas numerados e o `OUVIR.txt` (o que ouvir em cada um e as
medidas). O preset do eco é o padrão do pack; o vento e o clima calados no eco e na voz (o volume 0 PARA o laço do vento: ele foi gravado
antes). Para ouvir de fone:

| os números | o que | as medidas |
|---|---|---|
| 01 a 03 | **o vento**: de dia (o 1º minuto; os 600 s inteiros ficam em `resultados\kit\aa1b_vento_dia\`), à meia-noite e dentro de uma caixa de pedra | o mesmo nível de dia e de noite (-26,8 e -26,5 dBFS), o tom da noite ~17% mais baixo; dentro, 10 dB abaixo e abafado (o centroide ~470 Hz); os 10 min sem repetição |
| 04 a 12 | **o eco**: o ar livre (a referência), o quarto, a igreja, o mercado, o metrô e o galpão, os estalos e os passos | o EDT de 0,03 s (fora) a 1,16 s (o metrô); o T20 de 0,08 a 3,5 s (a S1.5a) |
| 13 a 20 | **a voz**: a 5, 15, 30 e 60 blocos ao ar livre, a 5 no metrô, a silenciosa a 12 (nada) e a 5, e os eventos (o aviso, o bote) | -30, -38, -44 e -51 dBFS pela distância, a camada de longe mais escura (846 Hz contra ~1.290); no metrô, a cauda de 2,0 s |
| 21 a 30 | **os 5 materiais novos da S0**: o vidro, o plástico, o papel, a borracha e o saco, os passos e o quebrar | os centroides separados (a S0 "a ouvir") |

## 8. A 2ª noite do dono (a Q23), pronta para ele

**O que é:** o senhor joga um mundo NOVO do zero por 3 noites (~1 h; a 1ª noite cai ~10 min depois de nascer), com TUDO como o jogador vai
ter: a criatura, o loot nos móveis e nos veículos, o som (o eco do Sound Physics com o preset do pack, o vento que não se repete, a criatura)
e os gráficos (o Sodium, o Iris e o Devils Den Shaders, com o menu "Qualidade gráfica"). O mundo é o `dono_alpha_2`, a semente 20261122
(nenhuma noite do senhor a usou: a 1ª foi a 20261121); ele não se apaga, e o senhor pode voltar a ele.

**Como começa (o integrador abre, de preferência com o main final no ramo `alpha-aa1b`):**

    bash /c/Users/pedro/.devilsden-build/integrador/maquina_sozinha.sh DONO2 bash /c/Users/pedro/.devilsden-build/integrador/rodada_em.sh \
      /c/Users/pedro/.devilsden-build/wt-alpha-aa1b /c/Users/pedro/.devilsden-build/wt-alpha-dono2-build \
      -Pdevilsden.render=iris -Pdevilsden.som alpha-aa1b-dono2

1. O jogo abre na tela do senhor (na janela: o **F11** põe a tela cheia), cria o mundo e põe o senhor no ponto de nascer, de dia, na neblina
   da manhã do ermo, em sobrevivência, no Normal, com o kit da 1ª noite (4 tochas e 2 pães).
2. Abre a tela **"Escolha a qualidade gráfica"**, a mesma que o jogador novo vê na 1ª vez: "Sua placa de vídeo: AMD Radeon(TM) Graphics
   (integrada). Sugerimos o Baixo.", a medida, os 5 degraus, o "use fones" e o áudio posicional. O Esc não a fecha: a escolha é um clique.
   **A noite e as criaturas são iguais em todos os degraus**; o Mínimo (sem shader) dá os 60 FPS; o Baixo tem o shader mais leve (na cidade,
   à noite, ~45 FPS). Para trocar depois: Opções > "Qualidade gráfica...".
3. Depois do clique, o jogo é do senhor: o teclado e o mouse voltam (o `entregar`). A criatura fere e mata (o modo de medida desligado);
   nenhum comando de tempo (a noite conta).

**A pasta de jogo do senhor** (`C:\Users\pedro\.devilsden-build\wt-alpha-dono2-build`, fora do Git): nova, com os padrões do pack (o YOSBR
copiado à mão, como ele faz na 1ª vez: o `options.txt` do degrau Baixo com o áudio direcional e o `iris.properties` com o shader desligado até
a escolha) e **`lang:pt_br`, um acréscimo da pasta do dono, não do pack** (o pack não escolhe a língua; as opções do senhor de 19/10/2026
dizem `en_us` e a tela cheia). Sem o `graficos.json`: por isso a tela da 1ª abertura aparece. O brilho fica em 0,5 (o padrão do jogo: o
terror se julga sem a visão noturna). O mundo do roteiro nasce no criativo com os comandos liberados (como o `dono_alpha_1`); o jogador vai
ao sobrevivência pelo roteiro. Use fones.

**Ao fim de cada noite, 3 notas de 1 a 5, por voz:** o MEDO (1 nenhum, 5 muito), o TÉDIO (1 nenhum, 5 muito) e a FRUSTRAÇÃO (1 nenhuma, 5
muita); e o que o senhor fez (escondeu, correu, lutou, construiu, acendeu fogo), e o degrau que escolheu.

**O que olhar em cada noite** (o guia inteiro é a seção 8.9 do [[../../../arquitetura/21-as-criaturas]]):

| a noite | o que deve acontecer | o que olhar |
|---|---|---|
| antes da 1ª | o kit ao entrar; ~1 min antes de escurecer, um som longe (o chamado: a hora de voltar) | o chamado se ouve e se entende como aviso? |
| a 1ª (a N1, a encenada) | o título "Noite 1"; a revelação no crepúsculo (ela sai do chão a ~30 a 48 blocos, olha e vai para o escuro, sem caçar; se o senhor olhar para outro lado, ela espera o senhor virar, até as 13.200); 1 a 2 vultos; 4 a 8 sinais; a caçada de ensino entre 3 e 6 min de noite, com o aviso antes: ela nasce a 24 a 32 blocos, vem, bate e vai embora quando o senhor quebra a vista dela ou depois de 15 a 25 s; ela nunca tira o último ponto de vida | deu medo sem matar? o aviso chegou antes dela? ela sumiu na frente do senhor (defeito)? ficou presa num canto (defeito)? |
| a 2ª (a N2 se o senhor mudar de lugar; a N3 se ficar a ≤ 64 blocos de onde a 1ª começou) | a caçada de verdade (na N3, em toda noite, 3 a 5 min depois de escurecer); a silenciosa ainda não vem; ela ouve correr a 24 blocos e andar a 12 (agachado, nada); a tocha de frente a faz recuar e dar a volta; o fogo aos pés a derruba por 45 a 120 s; a espada, por 4 a 8 s, e ela volta mudada; a porta posta ela abre em 6 a 10 s, o vidro em 1 a 2, o pedregulho em 15 a 30; a fogueira com lenha a segura a 4 a 6 blocos | o senhor entendeu sozinho a luz e o fogo? a caçada cansou (tédio) ou apertou (medo)? morrer pareceu justo? |
| a 3ª (a N3, a N4 ou a N5, pelo que o senhor fizer: ficar sobe) | na N5, a espreitadora (ronda fora da vista) e, em 1 de 5 noites, a noite pesada (o vento morre no pôr do sol, 2 caçadoras, o roer mais rápido); da 3ª noite de verdade em diante, a silenciosa pode vir | ela ainda assusta na 3ª vez? a escalada pareceu justa ou depressa demais? as criaturas pareceram diferentes umas das outras? o FPS caiu com ela perto? |

**O que mudou desde a 1ª noite do senhor** (o main `71ad5ffc`, 21/11/2026, ao código final): as ondas de consertos da revisão independente
(a fogueira segura o aviso e o bote; o golpe não atravessa parede nem vidro; a tocha de parede deixa de ser zona segura eterna; o PROCURA não
sabe onde o senhor está; a silenciosa só depois da 2ª noite de verdade), a caçada de ensino que não mata (o A-10), a revelação e o ensino
que não se perdem quando o senhor olha para outro lado (o A-11), o eco com os materiais do pack (o A-03), o shader e o menu de qualidade.

**Depois das 3 noites:** `python lab/calibra_noite.py noites C:/Users/pedro/.devilsden-build/wt-alpha-dono2-build/run/saida` lê o registro
do diretor do senhor (o `dono_noite2/noite.csv`); as notas e o registro, lado a lado, dizem o que trocar nos números da noite e da caça. As
ressalvas do senhor viram pacotes (o pedido da AA, 4.1, item 5).

**O caminho provado** (a R7, 22/11/2026 05:14 a 05:19, o mesmo passo a passo no mundo `teste_aa1b_dono2`, na mesma pasta de jogo, sobre o
ramo com a junção 24): o build da pasta nova; "a entrega do shader: COPIADO"; "o degrau guardado: nenhum (a 1ª abertura pergunta)"; o mundo
criado (o ponto de nascer em (523, 68, 198)); o kit; a dificuldade Normal (o `level.dat`: 2; o jogo em pt_br escreve "Padrão"); a tela da 1ª
abertura em português (`aa1b_dono2_primeira.png`); "roteiro entregue ao dono" e, 2 s depois, "a entrada do jogador é o teclado do dono (o
KeyboardInput do jogo)". O lote fechou de fora só o java daquela pasta, sem escolher degrau: a pasta segue sem o `graficos.json`.

## 9. Os achados (a lista que o integrador devolve às frentes)

| # | a frente dona | o achado | a prova | o conserto sugerido |
|---|---|---|---|---|
| A-11a | a V5-p1 (o diretor: a N1 encenada) — **consertado no `9bc04e81`** (a revelação provada; os vultos, a 4.3) | **A revelação e os vultos dependiam de onde o jogador olha:** o lugar era sorteado só no cone de ±45° do olhar e tinha de estar à vista; o jogador parado no ponto de nascer da semente 20261003, olhando a encosta ao sul, não teve revelação nem vulto, com e sem o shader | `resultados\noites2\aa1b_n123\noite.csv`, `resultados\n1-sem\aa1b_n123_sem\noite.csv` ("nenhum lugar serviu a tempo") | o sorteio nos 60° do "à vista", metade em toda a volta e o melhor lugar guardado até o jogador virar (feito); um GameTest com o jogador olhando uma parede (o `oVultoGuardadoDisparaQuandoEleVira`, da V5-p1) |
| A-11b | a V5-p1 — **consertado no `9bc04e81`** | **O ensino que nasce longe não chega:** nascida a 52,9 blocos com 19 s de ensino, ela chegou a 19,6 blocos e se enterrou pelo tempo, sem contato | `resultados\noites2\aa1b_n1_parado\jogador_resumo.txt` (o `distancia_min` 19,56) | o ensino nasce a 24 a 32 blocos e o tempo conta do contato, o teto de 60 s (feito; provado: 25,6 blocos, o contato em 4 s) |
| A-11d | a V5-p1 (o ensino encenado) e a V4 (a caça) — **no main final** | **O ensino perde o jogador parado e não chega:** no `5b3a84fb`, ela nasceu a 30,1 blocos, chegou a 19,0, "perdeu" o jogador a 31,5 blocos e caiu no PROCURA (no escuro ela só vê a 8 blocos e não ouve quem está parado); rondou a ~35 blocos até o teto de 60 s. Sem contato, sem golpe: o jogador novo que para na 1ª noite não ganha a caçada de ensino | `resultados\n1-v\aa1b_n123_v\noite.csv`, `aa1b_n1_v_parado\jogador.csv`, `saida_alpha-aa1b-n1-v.log` (o "[caca] perdeu") | o ensino sabe onde o jogador está até o contato (o saber da encenação), com o tempo contado do contato; um GameTest com o jogador parado no escuro a 30 blocos |
| A-11c | a V5-p1 (observação, a julgar) | **O ensino dá 1 golpe, não 2 a 3:** com o jogador parado que não olha para ela, a vista se quebra cedo, e ela sai pela saída de emergência 7 a 9 s depois do contato (no controle e na prova) | o `sumiu` às 19.331 em `resultados\n1-k\aa1b_n123_k\noite.csv` | se o ensino deve dar sempre 2 a 3 golpes, a vista quebrada conta só depois do 2º golpe (a V5-p1 olha o caminho que encerrou o ensino) |
| A-01, A-02, A-04 | a V4, a V5 e o dono (abertos desde a AA-1a) | o corredor do ermo e o parado ainda morrem; o tempo presa, o p95 2 s por minuto | a seção 4.1 | os da AA-1a (a Q51 e a decisão do integrador) |
| O-1 | a G2 (o `entity.properties` da criatura, no anel 3) e a G1; o dono decide | **Com o shader, a pele da criatura fica mais escura que no Mínimo sob a mesma luz de bloco 15:** de perto (3 blocos), os pixels escuros dela com a luma mediana 18,4 no Mínimo, 12,1 no Baixo e 14,7 no Ultra (o chão aceso em volta, 106, 92 e 96): ~24% menos contraste contra o chão no Baixo, e o detalhe da pele (o que separa uma criatura da outra) quase some. A noite da cena é igual (a G1); a criatura, não. Pode ser bom para o terror, ou um degrau que esconde a variedade | `resultados\perto\aa1b_perto_minimo.png` e `_baixo.png` (o mesmo enquadramento) | a G2 mapear a criatura no `entity.properties` (o material e a emissão) e medir de novo de perto; ou o dono aceitar (a pergunta) |
| — | a G1 e o dono (a Q53) | o Baixo na cidade, de noite, com a caçada: 45 FPS de média e o 1% a 15 (a tela cheia) | `resultados\noites1\aa1b_rua_foge_fps\resumo.csv` | a resposta da Q53 (o MakeUp no Baixo, o Baixo sem shader, ou fica) |

## 10. O que não foi feito (com o porquê)

- **A noite que o próprio dono joga:** é dele (a seção 8: pronta, com o caminho provado).
- **O FPS dos degraus nas 3 cenas em tela cheia (a G3.21):** o corte do integrador (a G3 e a G1-p2 cobrem); a tela cheia pegou em toda medida
  desta noite, e a receita é o lote da G3 (`bash .../maquina_sozinha.sh G3 bash C:/Users/pedro/.devilsden-build-alpha-g3/g3_lote.sh
  <worktree> <BD> fps`, 42 min) com a máquina livre.
- **A porta aberta no abrigo** (o defeito da revisão, 03:25): o cômodo da N5 é fechado; a V4-p2 mede e conserta.
- **O jogador sintético de novo:** fora do corte da AA-1b (a AA-1a mediu o ANTES e o DEPOIS).

## 11. O custo

A transcrição desta AA-1b (o `custo_da_frente.py`, 22/11/2026 10:49): **~33,3 M eq** (310 chamadas; o cache novo 14,0 M, o lido 140,6 M,
a saída 0,34 M), com o fecho do relatório ~34 M eq (o alvo 30, o teto 45; ~6,7 pontos da semanal). Nenhum subagente. ⚠ O que pesou foi
a ESPERA: a noite teve 3 builds (o 23º, o 24º e o 25º) e as rodadas da V4-p2 e da V5-p1 na frente; com a espera acima dos 5 min do cache, cada
volta da notificação regravou o contexto inteiro (~42% do custo é o cache novo). As esperas foram pelo shell (as filas `aa1b_vez*.sh` e as
cadeias `aa1b_cadeia*.sh`) e pelas notificações, não por chamadas de consulta.
