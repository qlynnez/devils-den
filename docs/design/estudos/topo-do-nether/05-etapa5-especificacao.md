---
title: Topo do Nether, etapa 5 — a especificação (o portal: a obsidiana dos bosses, a regra do quadro, o acender, a vitória sem o Nether real)
atualizado: 03/12/2026
cobre: a especificação da etapa 5 da mudança de rota (os portais do Nether voltam a acender, mas só com a obsidiana dos bosses; entrar no portal aceso é a vitória do modpack, na leitura do agente; nada do Nether real é gerado nem carregado; a obsidiana comum não acende), escrita só com leitura e gravada pelo implementador com as decisões do agente e as correções dos críticos; o pedido é o 00-pedido.md (a seção A dimensão e o portal) e a lore docs/lore/03-o-teto-do-nether.md (O objetivo); a base é o ramo topo-e4 no aa942243, com o merge do topo-e4 atual (o 4af38834, o GameTest do abrigo) em 03/12/2026; a implementação está no ramo topo-e5
---

> **A situação (03/12/2026):** o código no ramo `topo-e5` (saiu do `topo-e4` no `aa942243`; o `4af38834`, o
> GameTest do abrigo no servidor de testes, entrou pelo merge da revisão, 03/12/2026), NÃO aprovado: as 16 perguntas da seção 13 esperam o dono
> (a pergunta 0, "a vitória vem ao acender ou ao entrar?", é a primeira). Os números medidos estão no "como funciona"
> ([[../../../arquitetura/06-o-chao-do-mundo]], "O portal dos bosses"); a prancha (com a luma embaixo de cada recorte) é a
> `e5-portal-prancha.jpg` desta pasta. **Os desvios medidos:** Na revisão (03/12/2026 04:38 a 04:42) o `-comum`, o `-antigo` e o `-vitoria` rodaram de novo: o comum, os cantos, o
> misto e o comum do save antigo com `portais` 0 e `fogo` 1 (o fogo chegou ao servidor); o jogador da vitória com 3 pilhas e 11 itens antes
> e depois; o `confere_portal.py --nomes e5_antes,e5_depois` PASSOU; a prancha com a tela nova ("You crossed the portal..."). (1) o isqueiro usado no quadro do x 6 no save antigo não pôs o fogo
> (2 rodadas). A causa (achada na revisão, na fonte do 1.20.1): o olho do jogador em 0,5 201,62 0,5 e o centro do bloco 6 199 3 ficam a
> 7,04 blocos, e o servidor descarta EM SILÊNCIO o uso a mais de 6 do olho ao centro do bloco (`ServerGamePacketListenerImpl
> .handleUseItemOn`, l. 1086, `MAX_INTERACTION_DISTANCE`); o `SUCCESS` do cliente era só a previsão dele. Não é defeito do portal: o roteiro
> `-antigo` usa o isqueiro de perto e o passo `usar` agora registra ERRO e não usa fora desse alcance; (2) na 1ª rodada do `-mobs` o
> piglin caçou o hoglin na mesma cerca (o Nether seguiu com 0 chunks e 0 entidades): cada um no seu portal; (3) os 2 controles dos
> GameTests (`oControleForaDoDevilsDen`, `oControleDoPiglinZumbi`) não rodam no mundo do Devils Den: ficam para o trem. ⚑ Por isso o
> "sem piglin zumbi" (o `PortalSemPiglinZumbiMixin`) NÃO está provado: o `-mobs` não prova (12 blocos de portal por 400 tiques dão ~3,5
> `randomTick` no portal, cada um com 1 em 2.000 por nível de dificuldade: o 0 sairia sem o mixin), e o `semPiglinZumbiDoPortal` só vale
> com o controle verde no trem.

> **As decisões do agente (03/12/2026; o padrão de cada pergunta; o dono pode mudar qualquer uma; as perguntas estão na seção 13):**
> 0. **A vitória vem ao ENTRAR no portal aceso** (e ficar dentro o tempo do jogo: 80 tiques, 4 s; 1 tique no criativo), não ao acender.
>    ⚑ É uma LEITURA DO AGENTE, não do pedido: o dono disse "completar o portal para o 'mundo real' é a vitória do modpack" e a lore diz
>    "escapar para a dimensão normal acendendo um portal do Nether". A pergunta 0 vai ao dono. Trocar para "ao acender" é um gancho no
>    `BaseFireBlock.onPlace`/`PortalShape.createPortalBlocks` (o quadro dos bosses completo), e a `VitoriaDoDevilsDen.vencer` serve aos dois.
> 1. **O bloco novo** é `devilsden_terra:obsidiana_dos_bosses` ("Obsidiana dos Bosses"), no mod terra, a textura nossa 16 × 16 por código
>    (`lab/gera_texturas.py`), distinta da obsidiana do jogo pela LUMINÂNCIA (fissuras claras sobre fundo escuro), nunca só pelo matiz.
> 2. **O quadro:** TODO bloco do quadro é a obsidiana dos bosses; o mínimo é o do jogo, **10 blocos sem os cantos** (2 × 3 por dentro). Os
>    cantos não contam, como no jogo (pergunta 1: 14 com os cantos). Qualquer tamanho válido do jogo (até 21 × 21) acende, sempre todo dos
>    bosses (pergunta 2).
> 3. **A obsidiana comum** continua nascendo da lava com a água do balde (como o jogo) e **não acende** o portal em mundo nenhum do Devils Den.
>    Um quadro misto (9 dos bosses e 1 comum) também não acende.
> 4. **A obsidiana dos bosses quebra e se recoloca:** com qualquer picareta (não existe picareta de diamante no jogo hoje: nenhum loot a dá),
>    lenta como a obsidiana (dureza 50, resistência 1.200), cai ela mesma; não se move com pistão; o ITEM não queima na lava. O item no chão
>    some em 5 min como todo item (pergunta 4).
> 5. **O acender** é o do jogo: o isqueiro (e qualquer fogo que nasça dentro do quadro: a carga de fogo, a lava que acende, o fogo radioativo
>    do vulcão, que é um `BaseFireBlock`), também pela face de dentro da coluna (a correção do crítico, 4).
> 6. **PROPOSTA de mecânica (não fiel ao pedido): entrar é a vitória, como a saída do End.** O jogador some do mundo, recebe a NOSSA tela
>    (nunca o poema do End) e, ao fechar, renasce com tudo no ponto de renascer dele (a cama ou o ponto do mundo), pelo mesmo caminho do jogo
>    (`wonGame` e o `PERFORM_RESPAWN`). ⚑ Isso o DEVOLVE ao teto do Nether, de onde a lore diz que ele escapou (pergunta 7). Nada do Nether
>    real é chamado: nem o `changeDimension`, nem o `PortalForcer`, nem o nível do Nether.
> 7. **O portal aceso é o roxo do jogo** (o pedido fala em "acender um portal do Nether"; pergunta 13).
> 8. **Vale em todo mundo do Devils Den** (o `ehMundoDevilsDen`, o mesmo teste do `NetherDesligadoMixin` de antes: os mundos da 0.2.4
>    também), e fora do Devils Den o portal é o do jogo.
> 9. **PROPOSTA de mecânica: a vitória é por jogador e vale a cada entrada** (sem "só a primeira vez"): no padrão, o jogador pode "vencer"
>    quantas vezes quiser (pergunta 9).
>
> **As correções dos críticos que ENTRAM (valem sobre o texto abaixo; cada uma com a prova na fonte do 1.20.1):**
> - **O jogador fora do mundo fica invulnerável** (gravidade alta): o `ServerPlayer.changeDimension` liga o `isChangingDimension` ANTES do
>   `removePlayerImmediately` (l. 731 e 736), e o `isInvulnerableTo` (l. 948-950) é `super || isChangingDimension()`; o jogador removido
>   segue tiquetando pela conexão (`ServerGamePacketListenerImpl.tick` → `doTick`), e o dedicado e o mundo em LAN não pausam. O `vencer`
>   liga o campo (o acessor `JogadorMudandoDeDimensaoAcessor`) e apaga o fogo (`clearFire`) antes de tirar o jogador; o GameTest
>   `foraDoMundoNaoApanha` põe fogo e veneno, vence e roda 100 `doTick`: a vida não muda.
> - **A segunda trava no servidor dedicado:** o `DedicatedServer.isNetherEnabled` (l. 290-292) devolve o allow-nether SEM chamar o super,
>   então o `ServidorSemNetherMixin` nunca rodava no dedicado. Entra o `DedicadoSemNetherMixin` (o mesmo, no `DedicatedServer`). A fumaça do
>   servidor de produção ainda não rodou com ele (fica no trem).
> - **O GameTest 12 com o doMobSpawning LIGADO e o controle sem a chave:** o `GameTestServer` (l. 57-58) desliga o doMobSpawning, e o
>   `NetherPortalBlock.randomTick` (l. 51-53) só põe o piglin zumbi com ele; sem ligar, o 0 não provaria nada. O controle
>   (`oControleDoPiglinZumbi`) espera mais de 0.
> - **O GameTest 3 com o jogador em SOBREVIVÊNCIA e o isqueiro na mão:** o `makeMockPlayer` (l. 208-224) é um `Player` criativo, e o
>   `FlintAndSteelItem.useOn` só gasta com `ServerPlayer` fora do criativo.
> - **O isqueiro pela face de dentro da coluna:** o `BaseFireBlock.isPortal` (l. 184-193) pergunta pela obsidiana do jogo DIRETO, fora das 5
>   leituras do `FRAME`. Entra o `PortalPeloFogoMixin` (o `@WrapOperation` no `is(Block)` do `isPortal`, que aceita também a dos bosses) e o
>   GameTest `oIsqueiroPelaColuna`.
> - **O jogador que venceu sai da lista no fim do GameTest** (o renascer do jogo e o `PlayerList.remove`), e o `setPortalCooldown` vem antes do
>   `vencer` no mixin (como o `Entity`, l. 2018).
> - **A vitória ao acender ou ao entrar** vira a pergunta 0, e as decisões 6 e 9 ficam marcadas como PROPOSTA de mecânica (as perguntas 7 e 9
>   dizem às claras que, no padrão, o jogador volta ao teto do Nether e pode "vencer" de novo).
> - **Os bosses ficam para depois:** a seção 7 se reduz ao mínimo (o bloco existe e NENHUMA tabela de loot o dá, fora a do próprio bloco: o
>   teste é só negativo). Saem desta etapa a tag `#devilsden_terra:bosses`, o pool modelo da tabela de cada boss (1 bloco,
>   `killed_by_player`), a exigência futura do teste e as tags `wither_immune` e `dragon_immune`: são PROPOSTAS para a etapa dos bosses.
> - **O Nether real RODA a cada tique, mesmo vazio** (o fato entra na trava e na pergunta 11): o `MinecraftServer.tickChildren` (l. 874) tica
>   todo nível; o `ServerLevel.tick` (l. 313-358) roda a borda, o clima, o tempo, os block ticks e fluid ticks, as raids e o `chunkSource.tick`
>   sem olhar jogadores (só as entidades param depois de 300 tiques vazio). O `/dd portal estado` passou a medir o tique do nível do Nether
>   (o `START_WORLD_TICK`/`END_WORLD_TICK` da Fabric) para o dono decidir com o número.
> - **A tela inteira é PROPOSTA à espera do texto do dono** (o título, as linhas, o dia); a frase "só repetem as palavras do pedido" saiu: o
>   dia é acréscimo. A contagem de vitórias NÃO aparece ao jogador: o `VitoriasDoMundo` é só a prova das medidas.
> - **Fora:** a crítica "o cliente apaga o portal na tela" (a escolha 2) vale menos do que o texto dizia: o cliente só roda o `updateShape`
>   para as mudanças que ELE prevê (o `setServerVerifiedBlockState` dos pacotes usa a flag 19, com o `UPDATE_KNOWN_SHAPE`:
>   `ClientPacketListener`, l. 699 e 793), e o portal nasce só no servidor. A `MOLDURA` aceitar a dos bosses sempre continua (é barato e
>   cobre a quebra prevista no cliente); o roteiro do mundo antigo não precisa do "vizinho que muda".

> **A trava de coerência (vai ao dono e ao orquestrador; nada foi escolhido em silêncio):**
> - **"A pasta DIM-1 não nasce" é impossível hoje, sem mexer no tipo de mundo.** Medido em 03/12/2026 nos 5 saves de teste da etapa 4
>   (`C:/Users/pedro/.devilsden-build-topo-e4/run/saves/`): todos têm `DIM-1/data/raids.dat`, e nada mais em `DIM-1`. A causa, na fonte do
>   1.20.1: o `ServerChunkCache` (l. 87-88) faz o `mkdirs` do `data` de TODO nível ao abrir o mundo, e o nível do Nether existe porque o tipo
>   de mundo do Devils Den tem a dimensão `minecraft:the_nether`. **O critério desta especificação:** `DIM-1` sem `region/`, `entities/` e
>   `poi/`, só o `data/raids.dat`; e 0 chunks carregados no nível do Nether antes e depois da vitória.
> - **O Nether vazio é ticado a cada tique** (a correção do crítico): "nada roda dentro do Nether real" (o pedido) não vale ao pé da letra
>   hoje; a leitura literal é tirar o Nether do tipo de mundo (a pergunta 11), e o padrão de manter o Nether vazio é o desvio que precisa do
>   sim do dono. O custo medido está no relatório da entrega e no [[../../../arquitetura/06-o-chao-do-mundo]].
> - **A base `topo-e4` não tem o `02-etapa2-especificacao.md`** (ele está só no main). Esta especificação o cita pelo nome, SEM o link.
> - **A memória `nether-desligado` dizia** "falta o dono confirmar se o portal só acende com a obsidiana dos bosses"; a memória
>   `mudanca-de-rumo-topo-do-nether` e o pedido desta etapa dizem que ele confirmou em 02/12/2026. A linha se corrigiu na entrega.

# Topo do Nether, etapa 5: o portal

> Especificação para o implementador. Escrita em 03/12/2026 só com leitura e gravada pelo implementador com as correções acima.
> O pedido está em `docs/design/estudos/topo-do-nether/00-pedido.md` ("A dimensão e o portal") e na lore `docs/lore/03-o-teto-do-nether.md`
> ("O objetivo"). As decisões de antes: [[01-etapa1-especificacao]] (o tipo `devilsden_terra:ermo`), o `02-etapa2-especificacao.md` do main
> (o `RegrasDoNether`, a troca do piglin sem obsidiana), [[03-etapa3-especificacao]] (o molde de bloco novo com textura por código) e
> [[04-etapa4-especificacao]] (o molde dos GameTests e dos roteiros).
> Os nomes do jogo foram conferidos com `python lab/fonte_mc.py` (1.20.1, Mojmap). **Quem decide é o `gradlew.bat build`.** Todo número que o
> dono não deu é **PROPOSTA**.

## 0. O pedido, em uma frase por item, e o que o código tinha

| o dono (02/12/2026) | antes desta etapa | o que esta etapa faz |
|---|---|---|
| "os portais do Nether voltam a funcionar" | o `NetherDesligadoMixin` devolvia `Optional.empty()` no `PortalShape.findEmptyPortalShape` em todo mundo do Devils Den | sai o `NetherDesligadoMixin`; entra a regra do quadro (seção 3) |
| "só acendem com a obsidiana dos bosses" | não existia o bloco | o bloco `obsidiana_dos_bosses` (seção 2) e a moldura que só aceita ele (seção 3) |
| "os bosses vêm depois" | nada | só o bloco e o teste negativo (seção 7) |
| "completar o portal para o 'mundo real' é a vitória do modpack" | nada | a vitória ao entrar (seção 5; a pergunta 0) |
| "nada roda dentro do Nether real" | o `ServidorSemNetherMixin` (só no servidor integrado) | ele FICA, mais o `DedicadoSemNetherMixin`; a vitória não passa pelo Nether; nenhuma entidade viaja (seção 5.4) |
| "o piglin nunca dropa obsidiana" | o `PiglinSemTrocaMixin` e o `PiglinLootTest` | nada muda |

## 1. As escolhas de desenho (e por quê)

1. **O portal do jogo, com outra moldura.** O `minecraft:nether_portal` e a conta do `PortalShape` ficam os do jogo; muda só a pergunta "este
   bloco serve de moldura?", o campo `FRAME` (l. 30), lido em 5 lugares (l. 98, 105, 122, 133 e 138). Trocar as 5 leituras troca a regra no
   acender (o `BaseFireBlock.onPlace`, l. 138-152), no apagar (o `NetherPortalBlock.updateShape`, l. 68-77) e na conferência da vitória. O
   `isPortal` do `canBePlacedAt` (l. 176-197) pergunta pela obsidiana do jogo direto e tem o mixin próprio (a correção do crítico).
2. **A mesma resposta no servidor e no cliente.** A moldura aceita a dos bosses SEMPRE e só recusa a comum onde a regra vale; no cliente, a
   regra se lê pelo tipo do ermo. (O cliente só roda o `updateShape` para as próprias previsões: a nota "Fora" do quadro.)
3. **A vitória pelo caminho do End, com a tela nossa** (`ServerPlayer.changeDimension`, l. 730-743; `handleClientCommand`, l. 1556-1566).
4. **Nenhum caminho até o Nether.** A conta do tempo dentro do portal (`Entity.handleNetherPortal`, l. 2007-2036) é trocada, no mundo do Devils
   Den, por uma nossa que nunca chama o `getLevel(NETHER)` nem o `changeDimension`; o `ServidorSemNetherMixin` e o `DedicadoSemNetherMixin`
   são a segunda trava.
5. **Tudo barato.** A moldura só se pergunta quando um fogo nasce ou um vizinho do portal muda (e só a comum consulta o mundo); a injeção na
   entidade lê primeiro dois campos e só então o mundo.

## 2. O bloco: `devilsden_terra:obsidiana_dos_bosses`

### 2.1 O registro (`BlocosTerra.OBSIDIANA_DOS_BOSSES`)

As propriedades da obsidiana do jogo (`Blocks.OBSIDIAN`: `COLOR_BLACK`, `BASEDRUM`, `requiresCorrectToolForDrops`, `strength(50, 1200)`) mais o
`pushReaction(PushReaction.BLOCK)` (a do jogo não se move por uma lista fixa no `PistonBaseBlock.isPushable`, que não pega a nossa). O item com
`fireResistant()`. Um `registrarComItem(nome, bloco, propriedadesDoItem)` ao lado do `registrar`. Fora das abas do criativo (PROPOSTA). Sem luz.

### 2.2 Os dados (à mão, como os blocos do terra)

| arquivo | conteúdo |
|---|---|
| `assets/devilsden_terra/blockstates/obsidiana_dos_bosses.json` | as 4 variantes de `y`, o molde do `rocha_destruida.json` |
| `assets/devilsden_terra/models/block/obsidiana_dos_bosses.json` e `models/item/` | o `cube_all` e o pai do bloco |
| `assets/devilsden_terra/lang/pt_br.json` e `en_us.json` | "Obsidiana dos Bosses" / "Boss Obsidian" (pergunta 10); as chaves da tela (5.3) |
| `data/devilsden_terra/loot_tables/blocks/obsidiana_dos_bosses.json` | 1 item dela mesma, com o `survives_explosion` |
| `data/minecraft/tags/blocks/mineable/pickaxe.json` (o do terra) | mais o bloco. **Sem** o `needs_diamond_tool` (decisão 4; pergunta 3) |

As tags `wither_immune`, `dragon_immune` e `#devilsden_terra:bosses` ficam para a etapa dos bosses (a correção do crítico).

### 2.3 A textura (nossa, 16 × 16 por código, `lab/gera_texturas.py`, a semente 4011)

O fundo: o `ruido` em 2 escalas e o grão, na rampa de 5 tons `#120D10` a `#332326`. As fissuras: uma por quarto do bloco (4 caminhos de 10 a
14 pixels que dão a volta, com 1 ramo cada), nos tons `#5C2E28`, `#7A3C33`, `#96503F`, e o miolo `#B8735A` em 4 pixels, no meio das fissuras.
As regras por NÚMERO (a luma Rec. 709) no `lab/test_obsidiana_dos_bosses.py`:

| regra | valor (PROPOSTA) | medido (03/12/2026) |
|---|---|---|
| a luma média | de 22 a 38 | 33,8 |
| a fração de fissura (luma ≥ 50) | de 14% a 24% | 20,7% |
| o miolo (luma ≥ 110) | de 1% a 3% | 1,6% |
| o máximo | ≤ 140 | 127,9 |
| a fissura ligada (8 vizinhos, dando a volta) | ≥ 90% | 100% |
| o contraste fissura − fundo | ≥ 40 | 42,8 |
| a volta (as bordas contra o meio × 1,5) | borda ≤ meio × 1,5 | 20,0 ≤ 21,3 |
| contra a obsidiana do jogo | a fração ≥ 50 é ≥ 2 × a do jogo e a luma média ≥ 1,5 × a do jogo | o jogo: a média 12,58, a fração 0 (lida no jar do cliente do cache do Loom, só para medir); a nossa: 33,8 e 20,7% |

⚑ A regra "≥ 2 × a do jogo" vale trivialmente (a do jogo é 0): por isso o teste pede também a luma média ≥ 1,5 × a do jogo.

## 3. A regra do portal (`PortalDosBosses` e os mixins)

### 3.1 A chave

`PortalDosBosses.ativo(BlockGetter)`: a chave dos testes (`forcarNosTestes`, só o dev liga); no servidor, `ehMundoDevilsDen`; no cliente,
`ehTipoDoErmo`; o resto, não. `serveDeMoldura(ehDosBosses, ehComum, regraAtiva) = ehDosBosses || (ehComum && !regraAtiva)`. A `MOLDURA`
consulta o mundo só para a comum. `QUADRO_MINIMO = 10`.

### 3.2 Os mixins (sai o `NetherDesligadoMixin`)

| mixin | alvo | faz |
|---|---|---|
| `PortalDosBossesMixin` | `PortalShape`, as 5 leituras do `FRAME` (`@ModifyExpressionValue`, `require = 5`, `allow = 5`) | a `MOLDURA` no lugar do `FRAME` |
| `PortalPeloFogoMixin` | `BaseFireBlock.isPortal`, o `BlockState.is(Block)` (`@WrapOperation`) | aceita também a dos bosses ao lado do fogo |
| `PortalSemPiglinZumbiMixin` | `NetherPortalBlock.randomTick` (HEAD) | cancela onde a regra vale (3.4) |
| `PortalDaVitoriaMixin` | `Entity.handleNetherPortal` (HEAD) | a conta da vitória (5.1) |
| `JogadorMudandoDeDimensaoAcessor` | `ServerPlayer.isChangingDimension` | o acessor (5.2) |
| `DedicadoSemNetherMixin` | `DedicatedServer.isNetherEnabled` (HEAD) | o Nether desligado no dedicado |
| `ServidorSemNetherMixin` (FICA) | `MinecraftServer.isNetherEnabled` | só o javadoc novo |

### 3.3 O que a regra dá (a tabela que os testes conferem)

| o quadro (2 × 3 por dentro; sem os cantos = 10 blocos) | no Devils Den | fora (o jogo) |
|---|---|---|
| 10 da obsidiana comum | **não acende** (0) | acende (6) |
| 10 dos bosses | **acende (6)** | acende (6) |
| 9 dos bosses e 1 comum (o de cima) | não acende | acende (6) |
| 10 dos bosses e os 4 cantos de ar | acende (6) | acende |
| aceso, 1 bloco dos bosses quebrado | o portal some inteiro | idem |
| aceso, 1 bloco dos bosses trocado pela comum | o portal some | fica |

### 3.4 O piglin zumbi do portal

O `NetherPortalBlock.randomTick` (l. 50-65) põe um `ZOMBIFIED_PIGLIN` com o tipo natural e o doMobSpawning; o `ermo.json` é natural. É mob
comum: o `PortalSemPiglinZumbiMixin` cancela onde a regra vale.

## 4. O acender

O isqueiro do jogo pelo `BaseFireBlock.canBePlacedAt` e o `onPlace` (o `findEmptyPortalShape` com a `MOLDURA`); também pela face de dentro da
coluna (o `PortalPeloFogoMixin`). O `inPortalDimension` (l. 154-156) deixa o overworld (o mundo do Devils Den é a chave `Level.OVERWORLD`). Os
outros fogos (a carga de fogo, a lava, o fogo radioativo) acendem igual. Num quadro comum o isqueiro só põe um fogo comum.

## 5. Entrar: a vitória (PROPOSTA de mecânica; a pergunta 0)

### 5.1 A conta do tempo dentro do portal (`PortalDaVitoriaMixin` e `VitoriaDoDevilsDen.passo`)

| caso | devolve |
|---|---|
| dentro, jogador, não passageiro | `vence = tempo >= espera`; o tempo vira `espera` se venceu, senão `tempo + 1` |
| dentro, jogador passageiro | o tempo como está, sem vencer |
| dentro, não jogador | o tempo 0, nunca vence: **nada viaja** |
| fora | `max(0, tempo − 4)` |

Ao vencer, o `setPortalCooldown()` antes do `vencer` (como o jogo, l. 2018). Fora de um portal, o mixin lê só o `isInsidePortal` e o
`portalTime` e devolve ao jogo.

### 5.2 `VitoriaDoDevilsDen.vencer(ServerPlayer, ServerLevel, BlockPos entrada)`

1. **O portal é de verdade:** o `NETHER_PORTAL` em `entrada` e o `PortalShape(...).isComplete()` com a `MOLDURA`; senão, a linha
   `[portal] portal sem o quadro dos bosses em X Y Z: nada`.
2. **Já em vitória** (`wonGame`): nada.
3. **Registra** no `VitoriasDoMundo` (`devilsden_vitorias`, no overworld): o UUID, o nome, o `gameTime`, o dia, o portal, a ordem.
4. **O log:** `[portal] vitoria: NOME no dia D (o portal em X Y Z; a Na do mundo, a Ma dele); o Nether: C chunks carregados`.
5. **Sai do mundo, como no End, e invulnerável:** o `isChangingDimension` ligado (o acessor), o `clearFire`, o `unRide`, o
   `removePlayerImmediately(CHANGED_DIMENSION)`, o `wonGame = true`.
6. **A tela:** o pacote `devilsden_terra:vitoria` (o dia e a contagem dele, em varint) quando o cliente tem o canal; senão o `WIN_GAME` do jogo
   com 0 (o cliente pede o renascer na hora, sem tela).
7. **A volta:** o `PERFORM_RESPAWN` faz o `respawn(player, true)`: com tudo, no ponto de renascer.
8. **Nada do Nether:** a única leitura do nível do Nether é a contagem de chunks do log.

### 5.3 A tela (`TelaDaVitoria`; PROPOSTA inteira, à espera do texto do dono)

O fundo `(12, 8, 8)`, o título com escala 2 em `(236, 226, 220)`, as linhas em `(200, 188, 180)` (`CoresDaVitoria`; o contraste WCAG medido:
15,6:1 e 10,7:1, a régua ≥ 10:1). Os textos PROVISÓRIOS: "Vitória"; "Você atravessou o portal para o mundo real." (até a revisão, "acendeu": contradizia a decisão 0); "Dia %s no Devils Den.";
"Continuar" (e os do `en_us`). O botão depois de 60 tiques; o Esc só depois dele. O `onClose` manda o `PERFORM_RESPAWN`. `isPauseScreen` o
padrão (o servidor integrado pausa; o cliente também não fecha a tela pelo "dentro do portal" do `LocalPlayer`). Sem som (pergunta 15).

### 5.4 As outras entidades

O piglin, o hoglin, o ghast, o item, o carrinho no portal: nada. O jogador montado não vence até descer. O espectador: o jogo não o põe no portal.

## 6. A obsidiana comum

Continua (a lava com a água do balde, também as águas contaminada e radioativa, que estão na tag `water`). No Devils Den é bloco de
construção: não acende, nem misturada. Nenhuma tabela de loot do Devils Den a dá; o piglin não troca. Nenhuma dica no jogo (PROPOSTA).

## 7. Os bosses (para depois; só o mínimo aqui)

O bloco existe, e o `ObsidianaDosBossesNosDadosTest` confere que NENHUMA tabela de loot dos mods o dá, fora a do próprio bloco. O desenho da
tabela de cada boss (quantos blocos cada um dá, o `killed_by_player`, se o mesmo boss pode dar de novo), a tag `#devilsden_terra:bosses` e as
tags `wither_immune`/`dragon_immune` são PROPOSTAS para a etapa dos bosses (a pergunta 12).

## 8. As provas no código

### 8.1 Os testes de unidade

| teste | confere |
|---|---|
| `MolduraDoPortalTest` (terra) | o `serveDeMoldura` linha a linha; o quadro mínimo 10 |
| `VitoriaDoDevilsDenTest` (terra) | o `passo` (81 tiques com a espera 80; 2 no criativo; o passageiro; o não jogador; fora −4 até 0); o dia; o `VitoriasDoMundo` vai e volta do disco |
| `ObsidianaDosBossesNosDadosTest` (terra) | os arquivos do bloco; nenhuma tabela de loot fora a do bloco; os mixins (entram 6; sai o `NetherDesligadoMixin`) |
| `TelaDaVitoriaCoresTest` (terra) | o contraste ≥ 10:1 |
| `RoteiroTest.osPassosDaTela` (dev) | os passos `tela NOME` e `fechar_tela` |
| `lab/test_obsidiana_dos_bosses.py` (pytest) | a tabela da 2.3 |

### 8.2 Os GameTests (`GameTestsE5`, um lote por teste, a chave `PortalDosBosses.forcarNosTestes`)

Cada teste guarda os chunks carregados do Nether no começo e confere no fim; nenhum deixa uma entidade viajar. 1 `oComumNaoAcende`; 2
`osBossesAcendem`; 3 `oIsqueiroAcende` (sobrevivência; o isqueiro gasta 1); 3b `oIsqueiroPelaColuna`; 4 `oMistoNaoAcende`; 5
`osCantosNaoContam`; 6 `quebrarApagaECaiUm`; 7 `aComumNaoSegura`; 8 `naoSeMoveComPistao`; 9 `entrarDaAVitoria` (o jogador em sobrevivência
pelo `handleInsidePortal` e o `doTick` de verdade: vence no 81º tique, sai do mundo invulnerável, renasce com o inventário e sai da lista);
10 `oSetblockNaoVence`; 11 `oPiglinNaoViaja` (o vidro em volta; 200 tiques; o `portalTime` 0); 12 `semPiglinZumbiDoPortal` (o doMobSpawning
ligado, o DIFÍCIL, 4.000 `randomTick`: 0) e 12c `oControleDoPiglinZumbi` (sem a chave: > 0); 12b `foraDoMundoNaoApanha` (o fogo e o veneno,
100 `doTick`); 13 `oControleForaDoDevilsDen`.

### 8.3 A ferramenta nova (`ComandosPortal`, no dev; nunca entra no pack)

`/dd portal dar [N]`, `/dd portal quadro X Y Z EIXO TIPO [cantos]`, `/dd portal estado RAIO NOME` (o `saida/NOME/portal.json`: os portais, a
fogo (a tag `minecraft:fire` no raio), a regra, as vitórias, o jogador, os piglins zumbis e as obsidianas no chão, os piglins e hoglins no raio, o nível do Nether com os chunks, as
entidades e o TIQUE medido, e a pasta `DIM-1`) e `/dd portal forcar on|off`. O `lab/confere_portal.py SAVE [LOG]` (a pasta `DIM-1` no disco
depois do `sair`, os `portal.json` da rodada, a linha da vitória no log; o `--foto` e o `--prancha` com os números da luma embaixo de cada
recorte). Os passos novos do roteiro: `tela NOME` e `fechar_tela`.

## 9. As provas no jogo (`mods/dev/roteiros/topo-nether-e5-*.txt`, a semente 20261003)

| roteiro | passa se (PROPOSTA) |
|---|---|
| `topo-nether-e5-comum` | 0 blocos de portal no comum, no comum com os cantos e no misto, cada um com o `fogo` ≥ 1 (o isqueiro chegou ao servidor) |
| `topo-nether-e5-bosses` | 6 acesos; quebrado com a picareta de madeira, 0 e 1 item no chão; reposto pela mão e reaceso, 6; quebrado com a mão vazia, nada cai |
| `topo-nether-e5-vitoria` (e o `-shader`, com `-Pdevilsden.render=iris`) | a linha `tela ...: ...TelaDaVitoria`; o `[portal] vitoria ... o Nether: 0 chunks`; depois, o jogador vivo no overworld com as 3 pilhas e os 11 itens (o isqueiro, 7 gravetos e 3 carvões); o `confere_portal.py --nomes` PASSOU |
| `topo-nether-e5-mobs` | o piglin e o hoglin vivos a até 2 blocos do portal depois de 400 tiques; o Nether com 0 chunks (o "0 piglins zumbis" daqui não prova a regra: a prova é o GameTest com o controle, no trem) |
| `topo-nether-e5-antigo` | no save do tipo `minecraft:overworld`: o comum 0 com o `fogo` ≥ 1; o dos bosses 6, e 6 depois de 200 tiques |
| `topo-nether-e5-gametests` | os GameTests (menos os 2 controles, que só valem no Superplano do trem) verdes no cliente |

A régua do dono é a foto (o portal aceso, o apagado, a tela, com e sem o shader) com os números embaixo de cada recorte.

## 10. Os docs

O "como funciona" no `docs/arquitetura/06-o-chao-do-mundo.md` ("O portal dos bosses"); a nota histórica no `07-a-atmosfera.md`; o `05`
(o `/dd portal`, os passos e os roteiros); o `01` (o `lab/confere_portal.py` e o `lab/test_obsidiana_dos_bosses.py`); o `22-o-loot.md` (o bloco
sem loot); o `docs/modpack/devils-den.md`; o `00-pedido.md`; as memórias `nether-desligado` e `mudanca-de-rumo-topo-do-nether`.

## 11. Os riscos conhecidos

- A `DIM-1/data/raids.dat` existe em todo mundo (a trava). A prova é "nenhum chunk", não "nenhuma pasta".
- O Nether vazio é ticado a cada tique (a trava; o número no relatório).
- O `require = 5`: se outro mod mexer no `PortalShape`, o jogo não abre (o aviso que se quer).
- O renascer longe do portal (a cama ou a cidade do início); o portal fica aceso lá atrás.
- O jogo fechado com a tela aberta: o `wonGame` não vai ao disco; ao voltar, o jogador entra ao lado do portal, vivo (o mesmo do End).
- Sem picareta de diamante no jogo, a obsidiana "como a do jogo" seria inquebrável: por isso qualquer picareta.

## 12. O que fica fora desta etapa

Os bosses; o "mundo real" depois da vitória; tirar o Nether do tipo de mundo (pergunta 11); o portal com cara própria (pergunta 13); o som da
tela (pergunta 15); a dica no item da obsidiana comum; qualquer mudança no End.

## 13. As perguntas ao dono

0. A vitória vem quando o quadro ACENDE ou quando o jogador ENTRA no portal aceso? O padrão do agente: ao entrar (a sua frase "completar o
   portal é a vitória" e a lore "escapar acendendo" também podem querer dizer "ao acender").
1. Quantos blocos de obsidiana dos bosses o portal pede (e portanto quantos bosses)? O padrão é 10 (o mínimo do jogo SEM os 4 cantos); a
   alternativa é 14, COM os cantos.
2. O portal tem de ser o mínimo (2 × 3 por dentro) ou vale qualquer tamanho do jogo (até 21 × 21), sempre todo dos bosses? O padrão: qualquer.
3. A obsidiana dos bosses pode ser quebrada e recolocada? O padrão: sim, com QUALQUER picareta, lenta como a obsidiana, cai ela mesma; não se
   move com pistão; o item não queima na lava. As alternativas: inquebrável depois de posta, ou só com picareta de diamante.
4. O item no chão some em 5 minutos como todo item (o padrão) ou nunca some?
5. A obsidiana comum continua existindo (a lava com a água do balde)? O padrão: sim; ela só não acende, nem misturada.
6. O que aparece ao entrar? O padrão: uma tela NOSSA, escura, com "Vitória", "Você atravessou o portal para o mundo real." e "Dia N no Devils
   Den." (textos provisórios; o texto final é seu) e o botão "Continuar" depois de 3 s. As alternativas: os créditos do jogo com o poema do
   End (de outra história), ou só os créditos.
7. Depois da tela: no padrão o jogador RENASCE com tudo na cama ou no ponto de nascer do mundo, ou seja, VOLTA ao teto do Nether (de onde a
   lore diz que ele escapou), e o mundo continua. As alternativas: ele volta ao lado do portal; o mundo acaba (vira espectador); ou a vitória
   uma vez só, com o fim do mundo de sobrevivência.
8. No multijogador, a vitória é de cada jogador que entra (o padrão) ou do mundo inteiro?
9. Entrar de novo mostra a tela de novo? No padrão SIM: o jogador pode "vencer" quantas vezes quiser. A alternativa: só a primeira vez.
10. O nome do bloco: "Obsidiana dos Bosses" está bom?
11. A pasta DIM-1 e o Nether no tipo de mundo: hoje TODO mundo do Devils Den tem a `DIM-1/data/raids.dat` (o jogo cria ao abrir) e o nível do
    Nether, vazio, roda a cada tique (o tempo, o clima, os ticks dos blocos; o custo medido está no relatório). A leitura literal de "nada roda
    dentro do Nether real" é TIRAR o Nether do tipo de mundo (a pasta some e o nível não roda; risco: um mod que espere o Nether, e o comando
    de teste que rola o drop do piglin no Nether). O padrão de hoje (manter o Nether vazio) é o desvio que precisa do seu sim. Qual prefere?
12. Os bosses (para depois): o boss dá o bloco só quando é morto pelo jogador? São bosses diferentes, um por bloco, ou um boss pode voltar e
    dar outro bloco?
13. O portal aceso fica com a cara do portal do Nether do jogo (o roxo; o padrão) ou com cara nossa?
14. Os mundos criados antes da mudança de rota (a 0.2.4) também ganham o portal dos bosses (o padrão: sim)?
15. A tela da vitória tem som ou música? O padrão: silêncio.
