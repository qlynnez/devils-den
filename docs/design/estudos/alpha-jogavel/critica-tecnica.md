# Crítica técnica do plano da Alpha jogável (Fabric 1.20.1, Mojmap)

atualizado: 19/11/2026
cobre: a crítica independente da técnica do `plano-rascunho.md` da Alpha no Fabric 1.20.1 com Mojmap: as classes, os métodos e os mecanismos que o plano cita, conferidos no código do jogo e da Fabric API 0.92.12 (o `lab/fonte_mc.py`), no MCP `mcmodding` e na fonte do Iris 1.7.6 e do Sodium 0.5.13; o que se confirma, o que não compila, o que briga com o código de hoje e o risco de desempenho, com a gravidade, o lugar no plano e a correção de cada problema

19/11/2026 · o crítico técnico da frota de planejamento (só leitura; o único arquivo escrito é este). Lidos: o pedido inteiro
(`docs/design/03-alpha-jogavel.md`), o plano inteiro (`plano-rascunho.md`, 1.768 linhas) e os trechos dos relatórios que ele cita
(`pesquisa-mob-fabric.md` §0 a §4.7, `pesquisa-shaders.md` §5 e §6, `pesquisa-loot.md` §2.5 a §3.5, `pesquisa-som.md` §2,
`levantamento-criatura.md` §5 e §6, `levantamento-entidades.md` §5, `levantamento-loot.md` §7 e §8).

## 0. Em uma tela

- **O plano está bem fundado na API.** Conferi ~70 afirmações de classe, método, evento e arquivo de dados: **nenhuma cita o que não
  existe** na 1.20.1, na Fabric API 0.92.12, no Iris 1.7.6 ou no Sodium 0.5.13 (a seção 2). As duas que mais pareciam frágeis se
  confirmam: a cama marca o ponto de renascer antes do `ALLOW_SLEEPING`, e o conserto de uma linha da `GuardaDoQuadro` vale também no
  passe de sombra do Iris.
- **Os problemas estão no desenho, não nos nomes: 1 alta, 12 médias, 7 baixas** (a seção 3).
  - **Alta (A1):** a criatura persistente é gravada no chunk que descarrega e volta de dia; a prova do plano (a contagem viva ao
    meio-dia) não enxerga o chunk descarregado. A correção é uma linha: `disableSaving()` no tipo.
  - **Não compilam como estão (M2, M12):** as ações assadas quadro a quadro como Java gerado passam do limite de 64 KB por método; as
    pontes do `devilsden_graficos` não acham o Iris e o Sodium com as dependências "atrás da chave" e o build `--offline`.
  - **Brigam com o código de hoje (M7, M8, M9):** as 14 tabelas que a `Construcao` grava no baú; o `GuardadoBlockEntity` fixo em 27
    lugares e no `ChestMenu`; a tela do contêiner que fecha a mais de 8 blocos do bloco da ficha (o veículo comprido).
  - **A IA e o diretor (M1, M3 a M6):** o vulto que o cliente não desenha a mais de ~65 blocos; o calor a 4 a 6 blocos e a luz que o
    custo do caminho não enxerga; o "atravessar o chão mole" sem apoio no jogo; o diretor que pode ler chunk não carregado; a
    calibração com o jogador imune, que zera a entrada principal da intensidade.
  - **O loot e os gráficos (M10, M11):** o vasculhar sem ficha não sabe o nível do lugar e a marca dele não grava sem o `setUnsaved`;
    o shader "copiado se faltar" nunca se atualiza.
- **O desempenho:** a criatura não é o gargalo (~14 mil vértices com shader, contra centenas de veículos numa metrópole); os riscos
  reais são o caminho com o avaliador novo (M3) e a busca do diretor fora dos chunks que tiquetam (M5) (a seção 4).

## 1. Como ler

- **FATO**: lido no código do jogo pelo `python lab/fonte_mc.py` (as linhas são as do arquivo decompilado que ele mostra), no código
  do projeto, no MCP `mcmodding` (com `minecraft_version` 1.20.1) ou na fonte do Iris e do Sodium (com a URL). **PROPOSTA**: o que o
  crítico sugere.
- `:NNN` sozinho é a linha do `plano-rascunho.md`. Os ids dos problemas: **A** alta, **M** média, **B** baixa.
- O que não conferi está na seção 5.

## 2. O que se confirma (FATO)

| a afirmação do plano | o que o código diz | a fonte |
|---|---|---|
| a cama marca o ponto antes de recusar (Q19, `:379-382`) | o `ALLOW_SLEEPING` entra na cabeça do `Player.startSleepInBed`, que o `ServerPlayer` só chama pelo `super` depois do `setRespawnPosition` | Fabric `PlayerEntityMixin.java:35-42`; `ServerPlayer.java:877`, `:897` |
| o conserto da guarda: limpar também no `AFTER_SETUP` (`:548-553`) | o `AFTER_SETUP` é um `@Inject` no RETURN do próprio `setupRender`; o Iris chama o `setupRender` no passe de sombra, com o frustum da sombra → o evento roda nos dois passes | Fabric `WorldRendererMixin.java:69-73`; Iris `ShadowRenderer.java` (`levelRenderer.invokeSetupRender(...)`), https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/shadows/ShadowRenderer.java |
| a rede de segurança lê os blocos com ficha do chunk (`:422-424`) | na geração, o baú vira uma ficha pendente "DUMMY", que o `getBlockEntitiesPos()` inclui | `WorldGenRegion.java:294-310`; `ChunkAccess.java:153-157` |
| o `graphicsMode().set` não chama o `allChanged()` (`:597`) | o "ao mudar" da opção é vazio; o `allChanged` só está no botão | `Options.java:182-195`; `OptionInstance.java:142-155` |
| o `/kill` e o vazio continuam removendo (`:352-355`) | os dois passam pelo `hurt` (`genericKill` e `fellOutOfWorld`); o piso condicional da pesquisa (a `morteLiberada` no `actuallyHurt`) é o certo, e o `isImmobile` desliga o `serverAiStep`, que é `final` no `Mob` | `LivingEntity.java:262-264`, `:1782-1784`, `:1601-1620`, `:1924-1926`, `:2505-2513`; `Mob.java:703`; `pesquisa-mob-fabric.md:284-300` |
| a semente num `LONG` sincronizado; o registro pelo `createMob()`; o rastreio padrão de 5 chunks | existem | `EntityDataSerializers.java:37`; `FabricEntityTypeBuilder.java:124`, `:50` |
| o `canRide` falso (o molde do Warden); a imunidade à chuva ácida | o Warden devolve falso; a chuva só fere o jogador e o `Mob` que não é `Enemy` | `Warden.java:158-161`; `ChuvaAcida.java:60-62` |
| os mobs do jogo continuam cortados sem barrar a criatura | o `SemMobsComunsMixin` só zera os 5 geradores de fora dos biomas | `SemMobsComunsMixin.java:25-31` |
| o modelo montado em tempo de jogo | os construtores de `ModelPart` e `Cube` são públicos; a rotação é ZYX; o `getAnyDescendantWithName` é público (dá para pôr o cache); o osso que falta é pulado; `animate`, `animateWalk`, `applyStatic` existem; o `AnimationState` não anda o dobro na sombra | `ModelPart.java:38`, `:153`, `:207`; `HierarchicalModel.java:37-62`; `KeyframeAnimations.java:19-21`; `AnimationState.java:40-46` |
| as receitas e os avanços fora por `fabric:load_conditions`; o baú bônus por `no_op` | a chave e as condições `fabric:not` e `fabric:any_mod_loaded` existem; o filtro age em todo `SimpleJsonResourceReloadListener` (receitas e avanços); o `data/minecraft/worldgen/configured_feature/bonus_chest.json` está no jar do jogo | `ResourceConditions.java:85`; `DefaultResourceConditions.java:43-47`; `JsonDataLoaderMixin.java:37-63`; o jar comum do 1.20.1 no cache do `lab/mod-teste` |
| o anexo do chunk existe na 0.92.12 | `AttachmentRegistry.createPersistent`; o `LevelChunk` e o `ProtoChunk` são alvos (o módulo 1.0.2) | `AttachmentRegistry.java:83`; `WorldChunkMixin.java`, `WrapperProtoChunkMixin.java` (a ressalva está na M10) |
| os eventos e ajudas da Fabric | `ScreenEvents.AFTER_INIT`, `Screens.getButtons`, `GameRuleRegistry.register`, `ServerLivingEntityEvents.ALLOW_DAMAGE` e `ALLOW_DEATH`, `ServerTickEvents.END_WORLD_TICK` | `ScreenEvents.java:97`; `Screens.java:41`; `GameRuleRegistry.java:46`; `ServerLivingEntityEvents.java:34`, `:57`; `ServerTickEvents.java:60` |
| os SoundTypes e os eventos da S0 (`:1225-1237`) | os 12 (`NETHERITE_BLOCK`, `COPPER`, `CHAIN`, `LANTERN`, `WOOL`, `DECORATED_POT`, `DECORATED_POT_CRACKED`, `GLASS`, `BAMBOO_WOOD`, `NETHER_WOOD`, `DEEPSLATE`, `TUFF`) e os 6 de abrir são `public static final`; o construtor é público; a tag `combination_step_sound_blocks` está no jar; o `SoundEvents.EMPTY` existe; o streaming vai de 2 a 8 canais | `SoundType.java:652`; `Block.java:461`; `SoundEvents.java:858`; `Library.java:88-92` |
| o teste da decoração não quebra quando o som mudar | o `BlocosDaDecoracaoTest` amarra a madeira do Java à tag do machado, não ao som | `BlocosDaDecoracaoTest.java:52-53`; `BlocosDaDecoracao.java:38-40` |
| as pontes do Sodium e do Iris | o Sodium 0.5.13 tem `SodiumOptionsGUI.createScreen(Screen)` (o construtor é privado) e `SodiumGameOptions.writeToDisk(SodiumGameOptions) throws IOException`; o `setShadersEnabledAndApply` do Iris grava e chama o `Iris.reload()` sempre, mude ou não o liga e desliga → a troca de perfil pelo `.zip.txt` funciona | https://raw.githubusercontent.com/CaffeineMC/sodium/mc1.20.1-0.5.13/src/main/java/me/jellysquid/mods/sodium/client/gui/SodiumOptionsGUI.java ; `.../gui/SodiumGameOptions.java` (mesma tag); https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/apiimpl/IrisApiV0ConfigImpl.java |
| o Indium fica fora (`:545`) | nenhum mod nosso usa a Fabric Rendering API: os trilhos saem do `ModelLoadingPlugin` como modelo de bloco comum | `ModelosDosTrilhos.java:61-66`; grep de `FabricBakedModel`/`QuadEmitter` nos mods: só esse uso |
| o fogo verde conta como fogo no caminho | o `fogo_radioativo` já está em `#minecraft:fire`; o caminho chama de `DAMAGE_FIRE` o que tem essa tag | `mods/terra/src/main/resources/data/minecraft/tags/blocks/fire.json`; `WalkNodeEvaluator.java:544-545`, `:580` |
| as medidas da E1 | `Minecraft.getFps()` e `getFrameTimer()` existem | `Minecraft.java:1264`, `:2516` |
| os menus de 5 e 9 lugares | `HopperMenu(int, Inventory, Container)` e `DispenserMenu(int, Inventory, Container)` são públicos | `HopperMenu.java:17`; `DispenserMenu.java:21` |

O MCP `mcmodding` (1.20.1) confirmou os nomes `Entity.shouldRenderAtSqrDistance`, `Container.stillValidBlockEntity` (as duas
assinaturas) e `ServerLevel.isPositionEntityTicking`, usados nas correções abaixo.

## 3. Os problemas

| id | gravidade | frentes | onde no plano | o problema |
|---|---|---|---|---|
| A1 | alta | V0, V5 | 2.1 "Não some longe" e "O sumiço ao amanhecer" (`:286-288`, `:373-374`); V0.5; V5.4; a prova (`:1054`) | a criatura persistente é gravada no chunk que descarrega e volta de dia; a prova não vê |
| M1 | média | V1, V5, G3 | 2.1 a caixa (`:283-285`); os vultos a 24-64 (`:393`); Q49 (`:225`, `:586`) | o cliente não desenha a criatura a mais de ~65 blocos rastejando, e o alcance muda com o degrau |
| M2 | média | V3 | 2.1 As animações (`:322-324`); V3.2 (`:959-961`) | as ações assadas quadro a quadro em Java gerado passam de 64 KB por método: não compila |
| M3 | média | V4 | 2.1 As fraquezas (`:364-371`); V4.4 (`:997-999`) | o calor a 4-6 blocos e a luz não entram no custo do caminho: o vai-e-vem na borda |
| M4 | média | V4 | V4.5 o buraco fechado (`:1001-1002`) | "atravessar o chão mole" não tem apoio no jogo |
| M5 | média | V0, V5 | 2.1 O diretor (`:340-348`); V0.8; V5.2; a janela (`:390`) | o diretor tem de ler e nascer só em chunk que tica, e recolher por faixa de relógio |
| M6 | média | E1, V5, L0 | E1.2 (`:798-799`); V5.1 e V5.10 (`:1028-1030`, `:1045-1047`); o gasto (`:485`) | a calibração com o jogador imune zera a entrada principal da intensidade e a fome da cura |
| M7 | média | L0, L1 | L0.1 (`:1108-1112`); As tabelas (`:468-470`); L1.2 (`:1146`) | trocar os ids das 14 tabelas que a `Construcao` grava deixa todo guardado vazio em silêncio |
| M8 | média | L1 | 2.2 o tamanho pelo móvel (`:445-447`); L1.4 (`:1151-1153`) | os guardados de 5, 9 e 18 lugares brigam com o `GuardadoBlockEntity` de hoje |
| M9 | média | L2 | 2.2 Os veículos (`:461-465`); L2.1 a L2.4 (`:1181-1188`) | a tela do compartimento fecha sozinha a mais de 8 blocos do meio do veículo |
| M10 | média | L1, L2 | 2.2 o vasculhar (`:447-449`); L1.4; As tabelas | o vasculhar sem ficha não sabe o nível do lugar, e a marca no anexo não grava sem o `setUnsaved` |
| M11 | média | G3, P1 | 2.4 A entrega (`:602-604`); G3.5 (`:1401-1402`) | o shader "copiado se faltar" nunca se atualiza, e o Iris segura o zip aberto |
| M12 | média | R-A, G0, G3 | R-A.2 (`:747-749`); 3.0 regra 5 (`:684`); G3.2 (`:1395-1397`) | as pontes do `devilsden_graficos` não compilam com o Iris e o Sodium "atrás da chave" e o `--offline` |
| B1 | baixa | V0, V2, V4, V5 | 2.1 O genoma (`:314-316`); V0.2; V4.1 (`:989`); V5.5 (`:1037`) | o genoma chega depois do construtor; a semente do UUID contra a escolha do diretor |
| B2 | baixa | V1, V2 | 2.1 O modelo (`:298-302`); V1.3 | o filho de mesmo nome some da árvore; o cache do osso tem de morar com a árvore |
| B3 | baixa | V4 | V4.5 (`:1002`); Q15 (`:1629`) | a caixa de 1,25 não entra no túnel de 1 de altura; o "vidro do mundo" tem critério simples |
| B4 | baixa | V0, V4 | V0.11 e os riscos (`:859-860`, `:870-871`) | o GameTest precisa de um jogador em sobrevivência dentro do mundo |
| B5 | baixa | V0 | 2.1 O dormir (`:379-382`); V0.7 | de dia e com a criatura perto, a mensagem do jogo vem antes da nossa |
| B6 | baixa | S2 | S2.2 (`:1287-1291`) | o relógio do motor do vento anda com o jogo pausado |
| B7 | baixa | G3, E1, V0 | G3.2; E1.2 e E1.4; V0.1 (`:837-838`) | miudezas: o "só leitura" do Sodium, o gamma acima de 1, o WAV do OpenAL, o `SpawnPlacements` sem uso |

### A1 (alta) — A criatura persistente é gravada no chunk que descarrega e volta de dia

- **Onde:** 2.1 "Não some longe ... o `removeWhenFarAway` falso e a persistência; quem a recolhe é o diretor" (`:286-288`); "Nada fica no
  save: a contagem viva ao meio-dia depois de 3 noites é 0" (`:373-374`); V0.5 (`:846-847`); V5.4 e as provas (`:1036`, `:1054`); o
  risco "a criatura no save" (`:1733`).
- **FATO:**
  - com a persistência, o `checkDespawn` nunca a apaga (`Mob.java:676-700`);
  - toda entidade cujo tipo serializa vai para o disco com o chunk: o `saveAsPassenger` só recusa quando o `getEncodeId()` é nulo, e ele
    é nulo só se o tipo não serializa (`Entity.java:1534-1547`, `:1723-1728`; `EntityType.canSerialize`, `EntityType.java:717`); o padrão
    do construtor da Fabric é salvar (`FabricEntityTypeBuilder.java:48`);
  - o diretor e o "todas cavam de 23.000 a 23.459" só alcançam a entidade carregada; o `levantamento-processo.md:429` já anotava "a
    criatura fica no save".
- **O problema:** o caso comum — o jogador corre, morre e renasce longe, ou sai do jogo no meio da noite — deixa o chunk descarregar com a
  criatura dentro. Quando ele volta de dia, ela está lá, contra "essas criaturas não aparecem durante o dia" (`03-alpha-jogavel.md:41-42`). A
  prova do plano conta só o que está carregado: o zero não prova nada (a lição um-zero-na-medida-e-defeito).
- **A correção (PROPOSTA):**
  1. `FabricEntityTypeBuilder.createMob()...disableSaving()` (`FabricEntityTypeBuilder.java:154-157`): a criatura nunca entra no disco, e
     "nada no save" vale por construção. A persistência (contra o sumiço a 32 e a 128 blocos) continua.
  2. "Ela volta a MESMA, na mesma noite" (Q8) passa a morar no estado do diretor (`EstadoDaNoite`: a semente, o último alvo, o
     atordoado, a crosta), que a recria se o jogador voltar de noite; ao carregar o mundo, o diretor zera a lista das "ativas".
  3. A prova: JUnit `!TIPO.canSerialize()`; no jogo, a caçada, o `/tp` a 2.000 blocos, o `/time set noon`, a volta, o `contar` = 0;
     e a leitura do `entities/*.mca` pelo `ler_save.py` (0 ids `devilsden_criaturas:*`).

### M1 (média) — O vulto não se desenha a mais de ~65 blocos, e o alcance muda com o degrau

- **Onde:** 2.1 a caixa (`:283-285`); a tabela dos números, "os vultos ... a 24 a 64 blocos" (`:393`); Q49 e a "distância das
  entidades fixa" (`:225`, `:586`).
- **FATO:**
  - o cliente só desenha a entidade a menos de `média_dos_lados_da_caixa × 64 × viewScale` (`Entity.java:1524-1532`; o `getSize` é a
    média dos três lados, `AABB.java:255-260`);
  - o `viewScale` é `clamp(distância_de_renderização / 8; 1,0; 2,5) × "Distância das entidades"` (`LevelRenderer.java:961`), e a
    opção vai de 50% a 500% (`Options.java:109-116`);
  - o recorte pelo campo de visão usa a caixa inflada em 0,5 (`EntityRenderer.java:46-61`).
- **A conta:** rastejando (0,9 × 1,25 × 0,9), a média é 1,02 → **~65 blocos** no Mínimo e no Baixo (6 e 8 chunks: o fator fica em 1,0);
  ~81 no Médio, ~98 no Alto, ~130 no Ultra; com a "Distância das entidades" em 50% (o jogador muda na tela de vídeo do jogo e na do
  Sodium; o nosso menu só não mexe), ~33 no Mínimo. O corpo rastejando ocupa 1,97 × 2,55 m (`levantamento-criatura.md`, 5.2), maior que a
  caixa inflada (1,9 m): a cabeça e os braços somem na borda da tela.
- **O problema:** o vulto a 50-64 blocos é decidido e "visto" pelo servidor e não aparece na tela; a memória "viu" (V2, V5) grava o que o
  jogador nunca viu; e o terror passa a depender do degrau — o contrário do que a Q49 quer.
- **A correção (PROPOSTA):** na `CriaturaDoVirus`, `shouldRenderAtSqrDistance` com uma distância própria e fixa (por exemplo 96 blocos,
  sem o `viewScale`, dentro do rastreio de 8 a 10 chunks) e `getBoundingBoxForCulling` = a caixa inflada pelo alcance do genoma (o
  molde do farejador, `Sniffer.java:441-443`); o "viu" do servidor usa a mesma distância. A prova: a vitrine a 40, 64 e 96 blocos no
  Mínimo e no Ultra, com as entidades em 50% e 100%; a criatura com a caixa fora da tela e o braço dentro.

### M2 (média; não compila) — As ações assadas quadro a quadro em Java gerado passam de 64 KB por método

- **Onde:** 2.1 As animações (`:322-324`); V3.2 "escritos como `AnimationDefinition` (Java gerado)" (`:959-961`).
- **FATO:**
  - a conversão assa "por osso e por quadro" (`levantamento-criatura.md:269`); as ações somam 152 quadros a 24 qps (girar 32, sair da
    terra 60, bote 24, recuar 36; `:226-236`), mais o atordoado em laço, sobre os 43 ossos que deformam: **~6.500 a 7.500 quadros-chave
    só de rotação**, mais as posições e as escalas das formas;
  - um método Java tem no máximo 65.535 bytes de código (JVMS §4.7.3,
    https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-4.html#jvms-4.7.3), e todos os `static final` de uma classe dividem um só
    `<clinit>`.
- **A conta (PROPOSTA, estimativa):** cada `new Keyframe(t, degreeVec(x, y, z), LINEAR)` num vetor custa ~30 bytes de bytecode → ~2.200
  quadros-chave por método. Só o "sair da terra" (60 × 43 ≈ 2.600) já passa: "code too large". E cada ajuste pediria um build (65 a
  76 min no inteiro), sem o F3+T.
- **A correção (PROPOSTA):** as ações como dado: um JSON por ação em `assets/devilsden_criaturas/acoes/`, lido no recarregar dos recursos
  e montado com o `AnimationDefinition.Builder` público — o mesmo caminho do `.bbmodel`, que o Carros já lê em tempo de jogo
  (`ModeloDoCarro.java:258-331`) — mais o corte dos quadros redundantes (o quadro fica só onde a interpolação erra mais de ~0,5°,
  com CATMULLROM). Se ficar em Java: uma classe por ação e um método por osso.

### M3 (média) — O calor a 4-6 blocos e a luz não entram no custo do caminho

- **Onde:** 2.1 As fraquezas: "ganham custo alto no caminho (`setPathfindingMalus`) e a fazem recuar num raio de 4 a 6 blocos"
  (`:364-366`); "a luz de bloco ≥ 8 ... a faz evitar o lugar" (`:368`); V4.4 (`:997-999`).
- **FATO:** o `setPathfindingMalus` é por tipo de nó (`BlockPathTypes`), e o jogo só marca o perigo de fogo no bloco vizinho (raio 1:
  `WalkNodeEvaluator.checkNeighbourBlocks`, `WalkNodeEvaluator.java:477-495`); a luz não entra no tipo do nó; o avaliador lê uma região
  de blocos sem luz (`PathNavigationRegion`).
- **O problema:** o caminho passa a 2 blocos da fogueira, a meta de recuo dispara, o caminho é refeito pelo mesmo lugar: o vai-e-vem na
  borda do raio, que lê como criatura boba (e vira "macete").
- **A correção (PROPOSTA):** um avaliador próprio (`WalkNodeEvaluator` estendido, entregue por um `createPathFinder` sobrescrito numa
  navegação nossa, que estende a `WallClimberNavigation` quando o gene escala): os nós a ≤ 4-6 blocos de uma fonte de calor e os de luz
  de bloco ≥ 8 ganham custo alto; as fontes perto da criatura numa lista refeita a cada ~10 tiques (a varredura de 13 × 13 × 13 são
  ~2.200 leituras); a luz lida do `Level` no fio do servidor, não da região. A prova: o GameTest da fogueira num corredor com desvio (ela
  contorna sem parar na borda) e o tempo de cada busca medido (o teto de 768 nós, `FOLLOW_RANGE × 16`, `PathNavigation.java:59`).

### M4 (média) — "Atravessar o chão mole" não tem apoio no jogo

- **Onde:** V4.5 "o buraco fechado (atravessa o chão mole a 1 a 2 blocos/s, com o som de terra; o bloco duro não)" (`:1001-1002`).
- **FATO:** nenhuma entidade viva atravessa bloco sólido no 1.20.1 fora do `noPhysics`; o caminho não planeja através de bloco; o `Mob`
  não é empurrado para fora do bloco ao sair do `noPhysics`.
- **O problema:** o recurso pede movimento e colisão próprios (o `noPhysics`, a gravidade desligada, a parada dentro do bloco), sem
  caminho, sem teste no plano e sem a linha de risco — é o mesmo tipo de custo do "andar no teto", que o plano deixou fora.
- **A correção (PROPOSTA):** a mesma saída das "flechas do alto" (`:1003`): ela cava (a ação de enterrar, invulnerável, como o Warden,
  `Warden.java:150-156`), some, e o diretor a faz emergir na célula livre mais perto do jogador dentro do buraco (ou no chão mole a ≤ 2
  blocos), com o som de terra antes. A prova: o GameTest do jogador num buraco 1 × 1 × 2 tampado.

### M5 (média) — O diretor tem de ler e nascer só em chunk que tica, e recolher por faixa

- **Onde:** 2.1 O diretor (`:340-348`); V0.8 (`:852-854`); V5.2 (`:1031-1033`); a janela "todas cavam de 23.000 a 23.459" (`:390`);
  a justificativa da Q49 (`:225`).
- **FATO:** `ServerLevel.isPositionEntityTicking(BlockPos)` (`ServerLevel.java:1535-1537`; o MCP confirma) diz se a entidade ali anda;
  no servidor, ler o bloco de um chunk não carregado carrega (ou gera) o chunk na hora, no fio principal. A busca do lugar (24 a 64
  blocos, fora da vista, na luz 0, no chão mole ou no escuro de uma estrutura) faz centenas de leituras.
- **O problema:** sem o teste, a busca trava o servidor nas bordas e pode pôr a criatura num chunk que não tica (ela fica parada no
  escuro). E a saída "de 23.000 a 23.459" é um instante: um `/time set day` ou outro mod pula a janela, e ninguém cava.
- **A correção (PROPOSTA):** toda leitura e todo nascimento só depois do `isPositionEntityTicking`; a busca espalhada por vários tiques.
  A distância de simulação mínima do jogo (5 chunks, 80 blocos) já cobre os 64: o terror igual para todos depende desse teste, não da
  Q49. A janela por faixa: qualquer relógio fora de 13.000-23.459, por qualquer caminho, recolhe na hora; o 23.000-23.459 é só a saída
  teatral. A prova: JUnit da janela com saltos de relógio; no jogo, a distância de renderização em 2 e o `/time set day` no meio da caçada.

### M6 (média) — A calibração com o jogador imune falseia o diretor e a fome

- **Onde:** E1.2, o `sobrevivencia` "com a resistência no máximo" (`:798-799`); V5.1, a intensidade "+2 por ponto de vida perdido ...
  +15 num quase-golpe" (`:1028-1030`); V5.10, "o jogador em sobrevivência e imune" (`:1045-1047`); 2.2 "o gasto real por noite se mede
  nas noites medidas (a fome no CSV)" (`:484-485`).
- **FATO:** com a Resistência no máximo, o dano vai a 0 e a vida não cai; a cura gasta 6 de exaustão por ponto de vida
  (`FoodData.java:46-59`, citado em `pesquisa-loot.md`).
- **O problema:** a maior entrada da intensidade fica em 0: o pico e o bastidor quase não disparam e as caçadas medidas saem mais longas
  que as reais — o arquivo de parâmetros se calibra no caso errado. A fome sai menor (a cura nunca roda), e o equilíbrio do loot (a
  meta de ~1,5 × o gasto) se mede torto.
- **A correção (PROPOSTA):** o "dano virtual" no modo de medida: o `ServerLivingEntityEvents.ALLOW_DAMAGE`
  (`ServerLivingEntityEvents.java:34`) registra no diretor e no CSV o dano que seria, já com a armadura, e devolve falso; para a fome, o
  dano real com a morte cancelada pelo `ALLOW_DEATH` (`:57`) e a vida devolvida, contando a "morte" no CSV.

### M7 (média) — Trocar os ids das 14 tabelas deixa todo guardado vazio em silêncio

- **Onde:** L0.1 "o papel × o nível ... em `devilsden_ruinas:chests/<papel>_<nivel>`" (`:1108-1112`; `:468-470`); L1.2 "o id trocado"
  (`:1146`).
- **FATO:** a `Construcao` grava em cada baú `devilsden_ruinas:chests/<categoria>` (`Construcao.java:345-351`; os 14 arquivos em
  `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/`); o `Mobiliar` copia esse id para o guardado
  (`Mobiliar.java:248-280`, o `paraOGuardado` em `:286`); a tabela que falta vira o vazio, sem erro (`LootDataResolver.java:25-26`).
- **O problema:** se a L0 entrar no main com as tabelas de papel × nível no lugar das 14, todo guardado nasce vazio até a L1 entrar, e
  os chunks gerados nesse meio-tempo ficam vazios para sempre. O `LootTest` de hoje ("as categorias = os arquivos") só pega isso se a L0
  não mudar o teste junto.
- **A correção (PROPOSTA):** as 14 tabelas ficam com o mesmo id, reescritas só com os itens da Alpha (a L0 entrega o jogável sozinha); as
  de papel × nível são ids novos, que só a L1 grava; um teste confere que todo id que a `Construcao`, o `Mobiliar`, os `Interiores*` e o
  `Estacionar` podem gravar tem arquivo.

### M8 (média) — Os guardados de 5, 9 e 18 lugares brigam com o `GuardadoBlockEntity`

- **Onde:** 2.2 "o tamanho pelo móvel: 5 (`HopperMenu`), 9 (`DispenserMenu`), 18 ou 27 (`ChestMenu`), todos já no cliente" (`:445-447`);
  L1.4 (`:1151-1153`).
- **FATO:**
  - hoje são 27 lugares fixos (`GuardadoBlockEntity.java:29`, `:73-75`), o menu é o `ChestMenu.threeRows` (`:93-94`) e o contador de
    quem abriu só reconhece o `ChestMenu` (`isOwnContainer`, `:46-49`), reconferido por tique agendado (`BlocoGuardado.java:72-74`;
    `ContainerOpenersCounter.java:45-75`);
  - o `HopperMenu` e o `DispenserMenu` guardam o contêiner em campo privado, sem acesso (`HopperMenu.java:11`, `DispenserMenu.java:15`);
  - o `ChestMenu` só tem a fábrica com contêiner para 3 e 6 fileiras (`ChestMenu.java:42-49`).
- **O problema:** no móvel de 5 ou de 9, a reconferência (5 tiques depois) conta 0 jogadores e toca o som de fechar com a tela aberta,
  e emite o `CONTAINER_CLOSE` (`ContainerOpenersCounter.java:63-66`) — que a criatura poderá ouvir.
- **A correção (PROPOSTA):** o tamanho pelo bloco (o `GuardaDaMobilia`) no `getContainerSize` e no `load`; o menu pelo tamanho (o de 18
  pelo construtor `new ChestMenu(MenuType.GENERIC_9x2, id, inv, this, 2)`, `ChestMenu.java:50`); o `isOwnContainer` pela vaga:
  `!menu.slots.isEmpty() && menu.slots.get(0).container == this` (`Slot.container` é público, `Slot.java:13`). A prova: o GameTest que
  abre e fecha cada tamanho e conta os sons.

### M9 (média) — A tela do compartimento fecha sozinha longe do meio do veículo

- **Onde:** 2.2 Os veículos (`:461-465`); L2.1 a L2.4 (`:1181-1188`).
- **FATO:** a tela de contêiner do jogo vale até 8 blocos do bloco da ficha (`Container.stillValidBlockEntity`, `Container.java:78-91`; o
  MCP confirma as duas assinaturas); o pedaço fica até 11 blocos do meio (`ParteDoCarro.java:76-79`; `TipoDeCarro.ALCANCE`,
  `TipoDeCarro.java:969`); o contador de quem abriu procura o jogador numa caixa de 5 blocos em volta do bloco
  (`ContainerOpenersCounter.java:45-51`).
- **O problema:** no ônibus, no caminhão, na carreta e no vagão, a porta de trás fica a 6-11 blocos do meio: a tela abre e fecha no
  tique seguinte (e o som de fechar toca). O avião não sofre: cada seção é uma ficha própria (`docs/arquitetura/13-os-avioes.md:67-80`).
- **A correção (PROPOSTA):** o compartimento é um contêiner nosso cujo `stillValid` mede até o ponto clicado (guardado ao abrir) ou até o
  pedaço mais perto, com 8 blocos; os sons de abrir e fechar no ponto clicado. A prova: abrir o porta-malas do ônibus e a porta da
  carreta por trás e ficar 10 s com a tela aberta.

### M10 (média) — O vasculhar sem ficha: o nível do lugar e a marca que não grava

- **Onde:** 2.2 "senão, a marca fica num anexo do chunk (`AttachmentRegistry.createPersistent`, experimental ...)" (`:447-449`); L1.4;
  as tabelas por papel × nível (`:468-470`).
- **FATO (a marca):** o javadoc do alvo manda avisar o chunk com `ChunkAccess.setUnsaved(true)` depois de mexer no anexo, senão a
  mudança não grava (`AttachmentTarget.java`, o aviso dos alvos `BlockEntity` e `ChunkAccess`; a API é `@ApiStatus.Experimental`). Sem
  a forma aberta, o clique não muda bloco nenhum: nada mais marca o chunk como sujo.
- **FATO (o nível):** o bloco sem ficha só tem o estado; o nível T0-T4 é do prédio, conhecido só na geração.
- **O problema:** a marca some quando o chunk descarrega, e o mesmo móvel solta loot de novo — a fonte infinita; e a tabela "papel ×
  nível" não tem o nível no clique.
- **A correção (PROPOSTA):** (1) `setAttached` seguido de `chunk.setUnsaved(true)`, com a prova de sair e voltar ao chunk; (2) o nível:
  ou o vasculhável sorteia só pelo papel (uma tabela por papel, sem nível: o mais curto), ou a geração grava o nível no mesmo anexo do
  chunk (o `ProtoChunk` é alvo e passa ao `LevelChunk`, o `WorldChunkMixin` do módulo).

### M11 (média) — O shader "copiado se faltar" nunca se atualiza, e o Iris segura o zip aberto

- **Onde:** 2.4 A entrega (`:602-604`); G3.5 (`:1401-1402`); os riscos da P1 (`:1462`).
- **FATO:** o Iris carrega o pacote no `onRenderSystemInit()` e mantém o zip aberto num `FileSystem` guardado no campo `zipFileSystem`
  até o próximo reload (`Iris.java` do ramo 1.20.1, o `loadExternalZipShaderpack`:
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/Iris.java); no Windows, um arquivo aberto
  não se regrava.
- **O problema:** com o nome fixo e o "se faltar", a versão nova do pack nunca troca o shader de quem já tem o antigo; e uma regravação
  depois que o Iris abriu o zip falha.
- **A correção (PROPOSTA):** a cópia no ponto de entrada `preLaunch` da Fabric (antes do jogo e do Iris; o YOSBR usa o mesmo); regravar
  quando o hash (ou um `versao.txt` dentro do zip) do zip do jar for diferente do da pasta; nunca tocar o `DevilsDenShaders.zip.txt` (as
  opções do jogador). A prova: a instalação limpa da P1 com uma versão e a troca para outra de teste.

### M12 (média; não compila) — As pontes do `devilsden_graficos` não acham o Iris e o Sodium

- **Onde:** R-A.2 "as dependências de fora no `runClient` atrás de chaves ... sem resolver enquanto a chave estiver desligada"
  (`:747-749`); 3.0 regra 5 "o build é `--offline`" (`:684`); G3.2 (`:1395-1397`); a ponte alternativa da G0 (`:1324`).
- **FATO:** a G3 chama em código o `SodiumClientMod.options()`, o `SodiumGameOptions.writeToDisk`, o `SodiumOptionsGUI.createScreen` e
  o `IrisApi`; a `pesquisa-shaders.md:330-333` pede o `modCompileOnly` deles.
- **O problema:** com a chave desligada (o padrão, o trem), a classe-ponte não acha os tipos: o `devilsden_graficos` não compila; e a
  ponte da G0 nas Ruínas poria o Iris como dependência de um mod que hoje não tem nenhuma.
- **A correção (PROPOSTA):** no `mods/graficos/build.gradle`, `modCompileOnly "maven.modrinth:iris:1.7.6+1.20.1"` e
  `"maven.modrinth:sodium:mc1.20.1-0.5.13-fabric"` sempre (só compilação), baixados uma vez com o sim do dono (Q60) e servidos do cache
  do Gradle no `--offline`; só o `modLocalRuntime` do `runClient` fica atrás da chave. A ponte da G0, se precisar, mora no
  `devilsden_graficos`. A prova: o build com a chave desligada e o trem.

### B1 (baixa) — O genoma chega depois do construtor

- **Onde:** 2.1 O genoma, "a semente é `splitmix64(uuid.msb ^ uuid.lsb)`" (`:314-316`); V0.2 (`:839-841`); V4.1 "a navegação da aranha
  como gene" (`:989`); V5.5 "no nascer, N candidatos, o mais distante" (`:1037`).
- **FATO:** o `Mob` cria a navegação e registra as metas no construtor (`Mob.java:119-134`); o campo `navigation` não é `final` (`:95`);
  o cliente monta a entidade antes de receber o UUID e os dados sincronizados.
- **O problema:** se a semente sai do UUID no construtor, o diretor não escolhe entre candidatos (a contradição entre `:314` e `:1037`), e
  a navegação, o tamanho e as metas ficam com o genoma errado.
- **A correção (PROPOSTA):** o diretor sorteia N sementes, escolhe e grava no `LONG` antes do `addFreshEntity`; um `aplicarGenoma()`
  (no `setSemente`, no `readAdditionalSaveData` e, no cliente, no `onSyncedDataUpdated`) troca a navegação (`this.navigation = ...`), o
  tamanho (`refreshDimensions`, o molde do slime) e os modificadores; as metas que dependem de gene conferem o gene no `canUse`. O UUID
  fica só como a semente padrão do `/summon`. É contrato da V0: decidir antes da V2 e da V5.

### B2 (baixa) — A árvore por indivíduo: o nome repetido e o cache do osso

- **FATO:** o `PartDefinition.addOrReplaceChild` troca em silêncio o filho de mesmo nome, ficando só com os netos do antigo
  (`PartDefinition.java:26-30`); o `getAnyDescendantWithName` percorre a árvore inteira a cada osso e quadro (`HierarchicalModel.java:37-41`).
- **A correção (PROPOSTA):** nomes únicos por osso (`caroco_1..12`, `braco_<encaixe>_<n>`), com o teste "toda peça montada aparece na
  árvore"; o cache do osso mora com a árvore (por semente), não no modelo único, que troca de árvore a cada criatura.

### B3 (baixa) — As trapaças: o túnel de 1 de altura e o vidro do mundo

- **FATO:** a caixa rastejando tem 1,25 de altura (`:283`): não entra no buraco de 1 bloco de altura, a trapaça clássica; "o vão de 1
  bloco (rasteja)" (`:1002`) vale para a largura. O mundo gerado não usa vidro nem porta do jogo (o grep de `Blocks.GLASS`,
  `GLASS_PANE` e `DoorBlock` nos mods: só as vitrines do dev).
- **A correção (PROPOSTA):** se o dono quiser que ela siga no rastejo baixo, uma pose espremida com menos de 1,0 de altura, trocada só com
  o teste de espaço livre (`level.noCollision`); senão, a saída da M4 (enterra e reaparece). E "nunca o que o mundo gerou" (Q15) vira
  "quebra só o vidro do jogo" (o `minecraft:glass`, os coloridos e os painéis), sem lista de blocos postos pelo jogador.

### B4 (baixa) — O GameTest precisa de um jogador em sobrevivência dentro do mundo

- **FATO:** o `makeMockSurvivalPlayer` fica fora do mundo e o `makeMockServerPlayerInLevel` entra criativo, e o criativo não é alvo
  (`GameTestHelper.java:189-201`, `:227-241`).
- **A correção (PROPOSTA):** copiar o `makeMockServerPlayerInLevel` com `isCreative()` falso (o `placeNewPlayer` com a conexão falsa,
  `:239`): o alvo real da caçada. O GameTest da cama usa o `makeMockServerPlayerInLevel` mesmo (o criativo só pula o teste dos monstros,
  `ServerPlayer.java:882`).

### B5 (baixa) — De dia e com a criatura perto, a mensagem do jogo vem antes da nossa

- **FATO:** de dia o jogo responde "só à noite" (`ServerPlayer.java:878-880`); de noite com a criatura a menos de 8 blocos, "há monstros
  por perto" (`:882-895`; ela é `Monster`); só no resto aparece a nossa (o `ALLOW_SLEEPING` no `super`, `:897`). O ponto de renascer é
  marcado nos três casos (`:877`).
- **A correção (PROPOSTA):** se o dono quiser a nossa mensagem sempre, o `ALLOW_SLEEP_TIME` e o `ALLOW_NEARBY_MONSTERS` devolvem `SUCCESS`
  (`ServerPlayerEntityMixin.java:113-130` da Fabric), e o fluxo chega sempre ao `ALLOW_SLEEPING`. Senão, fica como está (é PROPOSTA de
  texto, não defeito).

### B6 (baixa) — O relógio do motor do vento anda com o jogo pausado

- **Onde:** S2.2, o motor no `ClientTickEvents.END_CLIENT_TICK` com o cruzamento pelo nosso relógio (`:1287-1291`).
- **O problema:** o tique do cliente roda com o jogo pausado (o mundo não tica, o som fica parado); o motor troca segmentos e sai do
  compasso, e o som começado na pausa toca por cima do pausado.
- **A correção (PROPOSTA):** o relógio do motor para quando `Minecraft.isPaused()`; nenhum `play` com o jogo pausado.

### B7 (baixa) — Miudezas

- **O "só leitura" do Sodium:** o `writeToDisk` lança `IllegalStateException` quando a configuração está marcada só leitura (`isReadOnly`;
  a fonte do `SodiumGameOptions` na tag `mc1.20.1-0.5.13`): a ponte da G3 captura e avisa.
- **O `brilho V` da E1:** o `OptionInstance.set` recusa o valor fora da faixa e volta ao inicial, com erro no log
  (`OptionInstance.java:142-146`): o gamma vai de 0 a 1.
- **O som gravado da E1.4 ("a conferir"):** PROPOSTA o escritor "wave" do OpenAL Soft que o LWJGL traz (`ALSOFT_DRIVERS=wave` e um
  `alsoft.ini` com `[wave] file=...`, apontado pelo `ALSOFT_CONF`): o mix exato do jogo, sem placa e sem captura do Windows. Não
  conferido nesta máquina.
- **O `SpawnPlacements` da V0.1 (`:837-838`):** nem o `/summon` nem o ovo consultam (os dois põem a entidade direto); só o nascer natural,
  que o plano não usa. Pode sair (registrar o mesmo tipo duas vezes lança erro, `pesquisa-mob-fabric.md:74-75`).

## 4. O desempenho

| onde | a conta | o risco | a contenção |
|---|---|---|---|
| a criatura no quadro | ~3.100-3.500 vértices por passada (FATO, a pesquisa), 2 passadas tingidas e o passe de sombra: **~14 mil vértices por criatura** com shader; 1 a 3 ativas | baixo: um hatch tem ~6 vezes uma criatura, e uma metrópole tem ~394 veículos nas ruas | o nível de detalhe da V1; a vitrine de 5, 10 e 20 no `medir_fps` |
| a árvore por indivíduo | ~300 KB por árvore (estimativa da pesquisa); 2 por semente com o nível de detalhe | baixo, com o teto do cache | o teto e o descarte do mais velho; o cache do osso com a árvore (B2) |
| o caminho | 768 nós por busca (`PathNavigation.java:59` com o alcance 48); o avaliador da M3 lê luz e calor por nó | médio com vários jogadores | a lista das fontes refeita a cada ~10 tiques; o tempo do tique com 5 criaturas (V5.10) |
| o diretor | centenas de leituras por busca de lugar | alto sem o teste da M5 (o chunk carregado na hora) | só em chunk que tica; a busca em lotes |
| os guardados | o guardado não tem desenho nem tique; o `getUpdateTag` dele é o padrão, vazio (não é sobrescrito) | baixo no quadro; o peso fica no disco e no carregar do chunk | o alarme de ~128 por chunk que o plano já tem (`:1163`) |
| os veículos | hoje o `getUpdateTag` manda a ficha inteira (`CarroBlockEntity.java:205-208`) | o inventário vazando ao cliente | a etiqueta fora do `getUpdateTag` (L2.2) deixa o pacote menor que hoje |
| o eco e o shader | o Sound Physics lança raios a cada som; o Photon na 680M | medido pelo plano | a S1.3 (< 10% de perda) e a G0/G1/G3 |

## 5. O que não conferi

- Nada compilou e o jogo não abriu (regra da frota). O tempo do caminho, o FPS e o custo do Sound Physics não foram medidos.
- Não li o código do Photon `b7a37418`, do Sound Physics Remastered nem do YOSBR; o que o plano diz deles vem das pesquisas.
- O `include` do Loom entre subprojetos para o jar único (P0): o plano já deixa ao compilador.
- A ordem exata entre o ponto de entrada de cliente da Fabric e o `onRenderSystemInit()` do Iris: por isso a M11 pede o `preLaunch`, que
  vem antes de tudo.
- A estimativa de bytes por quadro-chave da M2 é conta, não medida; o limite de 64 KB é da especificação.

## 6. As fontes

- **O pedido e o plano:** `docs/design/03-alpha-jogavel.md`; `docs/design/estudos/alpha-jogavel/plano-rascunho.md` (inteiro); os
  relatórios desta pasta nos trechos citados acima.
- **O jogo 1.20.1 e a Fabric API 0.92.12** (`python lab/fonte_mc.py`): `ServerPlayer`, `Player` e os mixins `PlayerEntityMixin` e
  `ServerPlayerEntityMixin` da Fabric; `Mob`, `LivingEntity`, `Entity`, `EntityType`, `AABB`, `EntityRenderer`, `LevelRenderer`, `Options`,
  `OptionInstance`; `FabricEntityTypeBuilder`; `EntityDataSerializers`; `ModelPart`, `PartDefinition`, `HierarchicalModel`,
  `KeyframeAnimations`, `AnimationState`; `GameTestHelper`; `PathNavigation`, `WalkNodeEvaluator`; `ServerLevel`; `Container`, `Slot`,
  `ContainerOpenersCounter`, `ChestMenu`, `HopperMenu`, `DispenserMenu`, `RandomizableContainerBlockEntity`, `LootDataResolver`;
  `WorldGenRegion`, `ChunkAccess`; `SoundType`, `SoundEvents`, `Library`; o `WorldRendererMixin`, o `JsonDataLoaderMixin`, o
  `DefaultResourceConditions`, o `ServerLivingEntityEvents`, o `AttachmentRegistry`, o `AttachmentTarget` e os mixins do módulo de anexos.
  E o jar comum do jogo (o `bonus_chest.json`, o `recipes/chest.json`, a tag `combination_step_sound_blocks`).
- **O MCP `mcmodding`** (1.20.1): `Entity.shouldRenderAtSqrDistance`, `Container.stillValidBlockEntity`, `ServerLevel.isPositionEntityTicking`.
- **O código do projeto:** `GuardaDoQuadro.java`; `SemMobsComunsMixin.java`; `DevilsDenTerra.java:63-65`; `Mobiliar.java:128-300`;
  `Construcao.java:340-360`, `:425-440`; `GuardadoBlockEntity.java`; `BlocoGuardado.java:72-74`; `BlocosDaDecoracao.java:30-56`;
  `BlocosDaDecoracaoTest.java:40-56`; `GuardadosTest.java:100-142`; `ParteDoCarro.java:30-120`; `CarroBlockEntity.java:195-225`;
  `CarroRenderer.java:45-75`; `ChuvaAcida.java:55-70`; `ModeloDoCarro.java:268-310`; `ModelosDosTrilhos.java:55-70`; a tag
  `mods/terra/src/main/resources/data/minecraft/tags/blocks/fire.json`; as features dos biomas da Terra (nenhum `monster_room`).
- **A web:** a fonte do Sodium na tag `mc1.20.1-0.5.13` (`SodiumOptionsGUI.java`, `SodiumGameOptions.java`); a do Iris no ramo `1.20.1`
  (`IrisApiConfig.java`, `IrisApiV0ConfigImpl.java`, `Iris.java`, `shadows/ShadowRenderer.java`), em
  https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/ ; a JVMS §4.7.3.
- **O que não foi feito:** nenhum arquivo do projeto mudou além deste; nada foi baixado; a pasta `_Produtor de Conteúdo LinkedIn/` não
  foi lida.

Vizinhos: [[plano-rascunho]] · [[../../03-alpha-jogavel]] · [[pesquisa-mob-fabric]] · [[pesquisa-shaders]] · [[pesquisa-loot]]
