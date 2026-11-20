# Pesquisa: o mob hostil próprio no Fabric 1.20.1, com variação procedural por indivíduo

atualizado: 19/11/2026
cobre: a criatura do vírus noturno como entidade do Fabric 1.20.1 (Mojmap): o registro, a IA (escalar, portas, cavar e emergir, o sol, o fogo e a luz, o atordoado no lugar da morte), a sincronia com o cliente, o spawn natural contra o próprio, o desenho (ModelPart com KeyframeAnimations, GeckoLib 4, o caminho do Blockbench), a variação por indivíduo (o super-modelo, a árvore por indivíduo, as texturas e a DynamicTexture), o custo de desenho, exemplos de mods, os riscos e as perguntas ao dono

## 0. Em uma tela

1. **Tudo o que o pedido precisa existe no jogo 1.20.1 e na Fabric API 0.92.12, com os nomes conferidos na fonte.** São eles:
   `Monster`, `WallClimberNavigation`, `BreakDoorGoal`, as poses `DIGGING` e `EMERGING` do Warden, `AnimationState` com
   `KeyframeAnimations`, `HierarchicalModel`, `Mob#isSunBurnTick`, `SynchedEntityData`, `FabricEntityTypeBuilder.createMob()`,
   `EntityRendererRegistry` e `ServerTickEvents`. Só a física de andar no teto não existe.
2. **"Não morre, só atordoa" cabe em três métodos sobrescritos.** São o `setHealth` (o piso), o `actuallyHurt` (inicia o atordoado)
   e o `isImmobile` (desliga a IA). O `/kill` continua matando: o dano `generic_kill` fura a invulnerabilidade.
3. **O spawn deve ser próprio** (PROPOSTA): um "diretor da noite" no molde do `PhantomSpawner`. O spawn natural dos biomas daria até
   ~70 criaturas por jogador e não controla "quantos encontros por noite". Também deixaria criaturas nascerem de dia nos interiores
   escuros.
4. **O desenho deve ser o do próprio jogo** (PROPOSTA): `ModelPart` com o leitor de `.bbmodel` que o mod Carros já tem, sem GeckoLib na
   Alpha. A GeckoLib (4.8.4, licença MIT, CurseForge 388172) faria o mesmo esconde-e-escala por osso, mas é uma dependência a mais. O
   custo dela não está medido em lugar nenhum.
5. **A variação** (PROPOSTA): cada criatura monta **a própria árvore de partes** a partir de uma biblioteca de peças. A semente sai
   do UUID e mora num `long` sincronizado. Os genes de silhueta são muitos e independentes; a conta de repetição mostra por quê
   (seção 7.4).
6. **A textura pesa pouco na variação.** O corpo é quase preto e aparece de noite: o que o jogador distingue é o contorno e o
   movimento. Bastam poucas texturas em tons de cinza, tingidas. A `DynamicTexture` por indivíduo é possível, mas só com um conjunto
   fixo de vagas, porque cada textura nova deixa um `RenderType` guardado para sempre.
7. **O custo de desenho nunca foi medido.** A criatura do Trailer 3 tem 129 a 147 caixas, contadas em 19/11/2026: ~3.100 a 3.500
   vértices por passada, ~20 vezes um zumbi e 1/6 de um hatch. Com shaders, a entidade é desenhada de novo no passe de sombra. Por
   isso a proposta traz o nível de detalhe por distância e uma vitrine de medida antes de fechar o número de partes.
8. **O mundo gerado não tem bloco de porta**: a porta das casas é um vão de ar. "Quebrar portas" só vale para as portas que o
   jogador puser.

## 1. Como ler

- **FATO**: o que foi lido na fonte do 1.20.1 (`python lab/fonte_mc.py`), no código do projeto, medido aqui em 19/11/2026 ou citado
  da web com URL. **PROPOSTA**: o que o agente sugere.
- **As citações do jogo**: `Arquivo.java:linha` é a linha do arquivo decompilado que o `lab/fonte_mc.py` mostra. Por exemplo,
  `Mob.java:1390` se confere com `python lab/fonte_mc.py Mob --linhas 1385-1405`. Os nomes são Mojmap, os mesmos dos nossos mods: o
  `mods/build.gradle` usa `officialMojangMappings`.
- **O MCP `mcmodding`**: confirmou `WallClimberNavigation`, a obfuscada `bpk`, e `HierarchicalModel.getAnyDescendantWithName` no
  1.20.1. Para `isSunBurnTick` no 1.20.1, a busca voltou vazia, embora o método exista (`Mob.java:1390`). A fonte do jogo manda
  ([[mcp-mcmodding]]).
- **A web**: o texto foi parafraseado, sem trechos copiados. Toda afirmação traz a URL; o que não deu para confirmar está escrito
  "não confirmado".

## 2. O que o projeto já tem e serve (FATO)

| o quê | onde | por que serve |
|---|---|---|
| Um **leitor de `.bbmodel` em tempo de execução**. Cada grupo vira um `ModelPart` com o pivô no `origin`, cada cubo vira uma caixa com a UV de caixa (`uv_offset`) e o cubo girado vira uma sub-parte "_r". O jogo relê tudo no F3+T. | `mods/carros/src/client/java/com/devilsden/carros/client/ModeloDoCarro.java:258-331` (o `LayerDefinition.create(...).bakeRoot()` em :275; o `addBox` com o conjunto de faces em :305-306); `ModelosDosCarros.java:21-66`; o registro em `DevilsDenCarrosClient.java:14-15` | é o mesmo leitor para a biblioteca de peças da criatura |
| **Um modelo só, e cada instância mostra a sua forma.** As formas de cada zona ligam e desligam o `visible`. | `ModeloDoCarro.java:223-239`; `CarroRenderer.java:126-133` | é o "super-modelo com partes opcionais" já em produção |
| **Passadas tingidas** (a pintura, a pintura 2, os detalhes, a ferrugem), todas com `RenderType.entityCutoutNoCull` | `CarroRenderer.java:199-205` | são as camadas da pele |
| Os grupos **`perto_*`**, que somem de longe | `CarroRenderer.java:148-153` | é o nível de detalhe por distância |
| **A criatura do Trailer 3**, feita em blocos no Blender. A proposta aprovada: toda preta, fosca e úmida; ~2,4 m de pé, mas quase sempre rastejando em seis apoios; 5 braços compridos com juntas demais, e o 6º cresce; o tronco quebrado, a cabeça girada, sem olhos; o volume muda nas formas A, B e C. | `lab/video/criatura.py:6-8` (a proposta), `:24` (os eixos), `:46` (OSSOS), `:62` (BRACOS), `:98` (`_blocos`), `:156` (`_massas`), `:192` (os caroços sorteados com a semente fixa 23), `:613-621` (POSES e ACOES) | é o corpo de partida. **Medido em 19/11/2026:** 129 caixas na forma A, 146 na B e 147 na C; 50 ossos (com os alvos de IK); 6 braços; 6 ações (rastejar, andar no teto, girar a cabeça, sair da terra, bote, recuar da luz) |
| **O mundo sem mobs**: os biomas com `"monster": []`, e os 5 geradores de fora dos biomas desligados só no mundo Devils Den | `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/ermo_de_pedra.json:23-32`; `mods/terra/src/main/java/com/devilsden/terra/mixin/SemMobsComunsMixin.java:25-30` (o `DevilsDenTerra.ehMundoDevilsDen`) | a criatura não disputa com nada, e o portão "é o mundo Devils Den?" já existe ([[sem-mobs-comuns]]) |
| **A porta da frente das casas é um vão de ar** | `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Arquiteto.java:632-639` (o `Peca.AR`) | quebrar porta só importa nas portas que o jogador põe |
| **O fogo e a luz estão ao alcance do jogador**: o tronco morto entra em "logs" (carvão vegetal), as tábuas mortas em "planks", há cascalho e, no Ermo de Pedra, lagos de lava | `docs/arquitetura/06-o-chao-do-mundo.md:71-72` e `:171-172` | a fraqueza ao fogo e à luz é jogável; as receitas se conferem no jogo |
| **O pacote da CurseForge** leva só os 6 mods próprios e a Fabric API, sem nenhum mod de desempenho | `lab/monta_modpack.py:18` e `:30`; `docs/design/estudos/rota-nova/levantamento-povoados-e-escala.md:298` | uma dependência nova (GeckoLib) entraria no manifesto; o desenho de entidade é o do jogo puro |
| **O FPS com muitos modelos nunca foi medido** | `docs/arquitetura/13-os-avioes.md:1327-1329` | o custo da criatura também não tem base medida |

## 3. O esqueleto da entidade no 1.20.1

### 3.1 O registro (FATO)

- **`FabricEntityTypeBuilder.createMob()`** (`FabricEntityTypeBuilder.java:124`, na Fabric API local) dá os métodos que a criatura usa:
  - `.spawnGroup(MobCategory.MONSTER)`;
  - `.dimensions(EntityDimensions.scalable(l, a))` (:186-190);
  - `.trackRangeChunks(n)` e `.trackedUpdateRate(n)` (:218, :234);
  - `.defaultAttributes(...)` (:398), que no `build()` registra no `FabricDefaultAttributeRegistry` (:405-409);
  - `.spawnRestriction(SpawnPlacements.Type, Heightmap.Types, predicado)` (:535-540), que no `build()` chama
    `SpawnPlacements.register` (:543-551).
- Só os `trackable(...)` estão `@Deprecated` (:195, :203): o construtor em si **não** está obsoleto no 0.92.12.
- **O registro em si** segue o mesmo jeito que os mods já usam para os blocos com entidade:
  `Registry.register(BuiltInRegistries.ENTITY_TYPE, id, tipo)`. Compare `mods/carros/src/main/java/com/devilsden/carros/BlocosCarros.java:24-25`.
- **`SpawnPlacements.register`** é público no 1.20.1 (`SpawnPlacements.java:45-52`) e lança erro se o mesmo tipo for registrado duas
  vezes (:48-51). Sem registro, o `checkSpawnRules` aceita qualquer lugar (:64-69).
- **Os atributos** também podem ir à mão: `FabricDefaultAttributeRegistry.register(EntityType, AttributeSupplier.Builder)`
  (`FabricDefaultAttributeRegistry.java:56-58`).

### 3.2 A classe (FATO, e a escolha é PROPOSTA)

- **`Monster`** estende `PathfinderMob` e implementa `Enemy` (`Monster.java:29`). A IA pode seguir dois caminhos:
  - **os `Goal`s** (`goalSelector` e `targetSelector` no `registerGoals`), como a aranha (`Spider.java:54-64`) e o zumbi
    (`Zombie.java:105-112`);
  - **o `Brain`**, como o Warden (`Warden.java:274-290` e `WardenAi`), mais poderoso e com muito mais código.
- **PROPOSTA:** `Goal`s. São menos código, testáveis, e a criatura não precisa da memória de longo prazo do `Brain`.

### 3.3 Os atributos e o tamanho (FATO)

- `Monster.createMonsterAttributes()` é o `Mob` mais `ATTACK_DAMAGE` (`Monster.java:120-122`).
- **Não há atributo de escala no 1.20.1**: a lista vai de `MAX_HEALTH` a `JUMP_STRENGTH`, sem `SCALE` (`Attributes.java:7-35`).
  - O tamanho por indivíduo segue o jeito do slime: um valor sincronizado, `getDimensions(pose).scale(...)` e `refreshDimensions()`
    quando o valor muda (`Slime.java:46`, `:159-170`, `:350-351`).
  - O desenho acompanha pelo `LivingEntityRenderer.scale(...)` (`LivingEntityRenderer.java:225-226`).
- **O pathfinder** visita até `FOLLOW_RANGE × 16` nós por busca (`PathNavigation.java:59`). Com o alcance de 48, são 768 nós.
- **A referência de um mob "quase imortal" do jogo** é o Warden: 500 de vida, `KNOCKBACK_RESISTANCE` 1,0 e 30 de dano
  (`Warden.java:173-180`).

### 3.4 O cliente (FATO)

- **O desenhista**: `EntityRendererRegistry.register(tipo, provedor)` (`EntityRendererRegistry.java:39-41`). A base é
  `MobRenderer` (`MobRenderer.java:21-26`), e o modelo é um `HierarchicalModel` (`HierarchicalModel.java:19-63`).
- **`EntityModelLayerRegistry.registerModelLayer`** (`EntityModelLayerRegistry.java:35-44`) só é preciso para um
  `LayerDefinition` fixo em código, assado por `context.bakeLayer` (`EntityRendererProvider.java:76`). O leitor de `.bbmodel` dos
  carros dispensa isso: lê no recarregar dos recursos.
- **No 1.20.1, o modelo recebe a própria entidade.** O método é `EntityModel.setupAnim(T entidade, ...)` (`EntityModel.java:24`), e
  o desenhista chama o `setupAnim` antes de desenhar (`LivingEntityRenderer.java:115-126`). Assim, o genoma de cada criatura chega
  direto ao modelo.

### 3.5 A armadilha da documentação (FATO)

- A página oficial "Creating Your First Entity" do Fabric é da versão **26.1.2** e usa o `EntityRenderState`
  (https://docs.fabricmc.net/26.1.2/develop/entities/first-entity, achada pelo MCP).
- A classe `EntityRenderState` tem **0 ocorrências** no 1.20.1 (`fonte_mc.py --busca`, 19/11/2026).
- Copiar daquela página não compila aqui ([[../../../aprendizados/o-que-veio-depois-do-1-20-1]]).

## 4. Os comportamentos pedidos

### 4.1 Escalar paredes

**Como o jogo faz (FATO).** A aranha:
- troca a navegação pela `WallClimberNavigation` (`Spider.java:71-74`);
- a cada tick do servidor, marca `setClimbing(horizontalCollision)` (`Spider.java:82-88`), um bit no byte sincronizado
  `DATA_FLAGS_ID` (`Spider.java:46`, `:76-80`, `:136-149`);
- responde `onClimbable()` com esse bit (`Spider.java:114-117`).

A física faz o resto. Encostada na parede, a entidade sobe 0,2 bloco por tick, ou 4 blocos por segundo
(`LivingEntity.java:2161-2163`). A velocidade lateral fica limitada a ±0,15 e a queda é contida (`LivingEntity.java:2184-2199`).

**Os limites (FATO).**
- A `WallClimberNavigation` é uma `GroundPathNavigation` (`WallClimberNavigation.java:10`). O caminho é de chão e, quando acaba, ela
  empurra a criatura reto para o alvo (`:43-60`). **O pathfinder não planeja a subida**: ela "acontece" quando a criatura bate na
  parede indo para o alvo.
- Andar no teto, como no plano 33 do Trailer 3, não existe na física do jogo.

**PROPOSTA.**
- Escalar fica como gene: nem todas escalam, a velocidade é sorteada, e "nada com cara de padrão" vale aqui
  ([[nada-com-cara-de-padrao]]).
- O "teto" da Alpha seria uma **emboscada**: a criatura presa sob um bloco de teto, sem gravidade, na pose `p_teto` de
  `lab/video/criatura.py:518`. Ela cai quando o jogador passa embaixo. Andar de verdade no teto pede movimento e colisão próprios e
  fica fora da Alpha.

### 4.2 Abrir e quebrar portas

**FATO.**
- O `DoorInteractGoal` exige uma `GroundPathNavigation` (`DoorInteractGoal.java:20-25`; `GoalUtils.java:12-14`). A
  `WallClimberNavigation` serve.
- Ele só age se:
  - a criatura bateu de lado num obstáculo;
  - há um caminho e a navegação pode abrir portas;
  - a porta é **de madeira**, ou seja, um `DoorBlock` cujo tipo abre com a mão (`DoorInteractGoal.java:51-80`;
    `DoorBlock.java:259-265`). A porta de ferro fica de fora.
- O **`BreakDoorGoal`**:
  - pede a regra `mobGriefing` ligada e a dificuldade aceita pelo predicado (`BreakDoorGoal.java:31-39`);
  - leva no mínimo 240 ticks, ou 12 s (`BreakDoorGoal.java:10`, `:26-28`);
  - mostra a rachadura e toca o som enquanto bate (`:61-83`).
- O zumbi só quebra no difícil (`Zombie.java:82-83`). Ele liga `setCanOpenDoors(true)` na navegação (`Zombie.java:140-146`;
  `GroundPathNavigation.java:124-126`).
- O **`OpenDoorGoal`** abre a porta e a fecha ao parar (`OpenDoorGoal.java:21-29`).
- O mundo não gera portas (`Arquiteto.java:632-639`).

**PROPOSTA.**
- Um goal "abrir devagar": abre a porta de madeira e a **deixa aberta**. É a "mão na porta" do Trailer 3 e o susto de achar a porta
  aberta.
- O `BreakDoorGoal` em toda dificuldade, se o dono quiser (pergunta 5).
- Um goal "arrombar" para porta de ferro, alçapão, portão e blocos que o jogador pôs. Ele quebra o bloco de dureza ≤ X que tranca o
  caminho até o alvo perto, respeitando o `mobGriefing`.

### 4.3 Cavar e emergir (as poses do Warden)

**FATO.**
- **As poses**: `Pose.EMERGING` e `Pose.DIGGING` (`Pose.java:17-18`) viajam no `DATA_POSE`. Toda troca de pose chama
  `refreshDimensions()` (`Entity.java:2674-2678`).
- **O que o Warden faz durante elas**:
  - a caixa de colisão desce a 1,0 de altura (`Warden.java:526-529`);
  - ele fica invulnerável, menos ao dano que fura tudo (`:150-152`);
  - ignora explosões (`:356-358`) e não pode ser empurrado (`:532-534`).
- **O pacote de nascer leva o dado 1 quando ele está emergindo** (`Warden.java:127-137`): o cliente já começa na pose certa.
- **No cliente**, ele solta partículas do bloco de baixo durante 4,5 s (`Warden.java:319-332`, chamadas no `tick` em `:263-269`) e
  liga a `AnimationState` certa a cada troca de pose (`:335-353`).
- **As durações**: emergir leva `ceil(133,6)`, ou 134 ticks (~6,7 s); cavar leva 100 ticks, 5 s (`WardenAi.java:49-50`).
- **Os comportamentos**:
  - o `Digging` toca o som de cavar, põe `Pose.DIGGING` e, ao terminar, **remove o Warden do mundo** (`Digging.java:26-40`);
  - o `Emerging` volta a `STANDING` no fim (`Emerging.java:31-40`);
  - nascer com `MobSpawnType.TRIGGERED` já começa emergindo (`Warden.java:493-497`).
- **A animação de emergir** começa com o corpo 63 px abaixo do chão (`WardenAnimation.java:12-56`; o `posVec` troca o sinal do Y em
  `KeyframeAnimations.java:46-48`). Sair da terra é só isto: o corpo deslocado, as partículas e a caixa baixa.

**PROPOSTA.**
- A mesma técnica, com as ações "sair da terra" e "cavar" da criatura (`lab/video/criatura.py:554` para a de sair da terra).
- Emergir só em chão mole: terra, cascalho, areia queimada, cinza.
- Na cidade, a criatura sai de dentro dos prédios escuros, sem cavar, porque a lore diz que elas "ficam escondidas em estruturas"
  (`docs/lore/02-o-virus-noturno.md:31`).

### 4.4 Queimar no sol

**FATO.**
- **`Mob#isSunBurnTick`** é `protected` (`Mob.java:1390-1401`). Só responde "sim" quando:
  - roda no servidor e o mundo está de dia (`isDay()`);
  - a luz nos olhos passa de 0,5;
  - a criatura não está na água, na chuva nem na neve fofa;
  - ela vê o céu dos olhos;
  - e passa num sorteio de `(f − 0,4) × 2 / 30` por tick: a 4% por tick com a luz cheia, ~1,25 s em média.
- **Quem usa**:
  - o zumbi, no `aiStep`: o capacete absorve; sem ele, `setSecondsOnFire(8)` (`Zombie.java:224-248`, com o `isSunSensitive` em
    `:270-272`);
  - o esqueleto (`AbstractSkeleton.java:101`) e o phantom (`Phantom.java:149`).
- **O dia e a noite**: `Level.isDay()` é `skyDarken < 4` (`Level.java:359-361`), e `isNight()` é o contrário (`:363-365`).
- **A duração da noite, calculada em 19/11/2026** pela fórmula do jogo (`Level.java:582-587` e `DimensionType.java:139-143`):

| condição | `isNight()` vai do tick | ao tick | duração |
|---|---|---|---|
| sem chuva | 12.541 | 23.459 | 10.919 ticks ≈ **9,1 min**, de um dia de 20 min |
| com a chuva cheia | 12.009 | 23.991 | ≈ 10,0 min |

- **O `FleeSunGoal`** procura sombra a até ±10 blocos quando a criatura está pegando fogo e vê o céu (`FleeSunGoal.java:27-77`).

**PROPOSTA.**
- Não depender do sorteio do `isSunBurnTick`. Por volta do tick ~22.800 (o pré-amanhecer), o diretor manda todas cavarem: é a
  saída teatral.
- A que ainda estiver ao sol com o céu à vista pega fogo e foge para a sombra, ou cava.
- A chuva não protege: a checagem é nossa, sem a exceção do jogo.
- Se o sol destrói ou só expulsa fica para o dono (pergunta 3).

### 4.5 O fogo, o calor e a luz

**FATO.**
- **O fogo**:
  - `DamageTypeTags.IS_FIRE` reúne fogo, queimando, lava, chão quente e bolas de fogo (`DamageTypeTagsProvider.java:45-46`);
  - a imunidade só vale com `fireImmune()` (`Entity.java:2394-2399`);
  - `setSecondsOnFire` está em `Entity.java:524`.
- **O calor**: o caminho tem custo por tipo de bloco, `setPathfindingMalus(BlockPathTypes...)`. O Warden zera o custo do fogo
  (`Warden.java:120-123`); a criatura faria o contrário.
- **A luz no mundo**:
  - a do bloco se lê com `getBrightness(LightLayer.BLOCK, pos)` (`BlockAndTintGetter.java:14`);
  - os monstros já preferem o escuro ao passear, porque `getWalkTargetValue` é o custo da luz com o sinal trocado
    (`Monster.java:85-87`);
  - a regra de "escuro o bastante" está em `Monster.java:89-104`.
- **A luz na mão**: no jogo puro, a tocha na mão **não acende o mundo**. O servidor pode ler o item: `Block.byItem(item)`
  (`Block.java:124`) e depois `getLightEmission()` (`BlockBehaviour.java:513`).

**PROPOSTA.**
- O dano de fogo vale ×3 a ×5, e o fogo **a mantém no chão**: cada golpe que "mataria" estende o atordoado (seção 4.6).
- Com a luz de bloco ≥ 8, ela recua e evita o lugar.
- Se o jogador tem um item que ilumina e olha para ela a até ~8 blocos, ela faz a ação "recuar da luz" (`lab/video/criatura.py:597`;
  "a luz protege, o escuro caça", [[virus-noturno-e-dia-z]]).
- Fogueira, lava e fogo ganham um custo alto no caminho.

### 4.6 O atordoado no lugar da morte

**O caminho do dano no jogo (FATO).**
1. O `hurt` confere, nesta ordem (`LivingEntity.java:1057-1113`):
   - a invulnerabilidade;
   - se roda no cliente;
   - se já está morrendo;
   - o escudo e o tempo de invulnerabilidade.

   Depois, chama o `actuallyHurt`.
2. O `actuallyHurt` desconta a armadura, a magia e a absorção e chama `setHealth(getHealth() − f)` (`LivingEntity.java:1601-1620`).
3. O `setHealth` é público e prende o valor entre 0 e o máximo (`:1048-1050`).
4. Depois do dano, o `hurt` confere `isDeadOrDying()`, ou seja, vida ≤ 0 (`:1052-1054`). Se morreu, confere o totem e chama o `die`
   (`:1165-1173`).
5. O `checkTotemDeathProtection` é `private` (`:1206`): não dá para reaproveitar.

**Os outros caminhos até a morte (FATO).**
- **Qualquer** caminho que zere a vida mata. O `baseTick` chama o `tickDeath()` sempre que a vida chega a 0 (`:415-416`), e o
  `tickDeath` remove a entidade em 20 ticks (`:562-568`). Ou seja, não basta mexer no `hurt`.
- O `die` marca a morte, solta o loot e põe `Pose.DYING` (`:1290-1320`).
- O `kill()` é `hurt(genericKill, MAX)` (`:261-264`). O cair no vazio é `fellOutOfWorld` de 4 (`:1782-1783`).
- Os dois furam a invulnerabilidade: `BYPASSES_INVULNERABILITY` = `fell_out_of_world` e `generic_kill`
  (`DamageTypeTagsProvider.java:41`).

**Os ganchos para o atordoado (FATO).**
- **`isImmobile()`** é `protected`; por padrão, vale `isDeadOrDying()` (`LivingEntity.java:1924-1926`).
  - Com ele verdadeiro, o `aiStep` pula o `serverAiStep` e zera o movimento (`:2505-2513`).
  - O `serverAiStep` é `final` no `Mob` (`Mob.java:703`): o `isImmobile` é o gancho.
- **A alternativa da Fabric** é `ServerLivingEntityEvents.ALLOW_DEATH` (`ServerLivingEntityEvents.java:44-57`). O javadoc avisa: quem
  cancela a morte tem de devolver a vida, ou ela morre no tick seguinte.
- **O que ajuda no desenho**:
  - `isShaking`, o tremor (`LivingEntityRenderer.java:173-180`);
  - `setupRotations`, que deita o corpo quando `deathTime > 0` (`:177-207`).

**PROPOSTA (código não compilado; a forma, não o texto final):**

```java
// o piso: nenhuma conta zera a vida, só o dano que fura tudo (o /kill, o vazio)
@Override public void setHealth(float v) {
    if (v <= 0.0F && !this.morteLiberada) { v = PISO; this.pediuAtordoado = true; }   // o tick confere o pedido que vier de fora do dano
    super.setHealth(v);
}
@Override protected void actuallyHurt(DamageSource fonte, float dano) {
    this.morteLiberada = fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    super.actuallyHurt(fonte, fonte.is(DamageTypeTags.IS_FIRE) ? dano * MULT_FOGO : dano);
    this.morteLiberada = false;
    if (this.pediuAtordoado) {
        this.pediuAtordoado = false;
        this.atordoar(fonte.is(DamageTypeTags.IS_FIRE) ? LONGO : CURTO);
    }
}
@Override protected boolean isImmobile() { return super.isImmobile() || this.atordoada(); }
```

O resto da proposta:
- **O atordoado** é um bit no byte sincronizado mais um temporizador salvo no NBT. Dura 10 a 25 s, e o fogo estende.
- **No fim**, a vida volta (cheia ou pela metade) e ela retoma o último alvo.
- **O desenho** a mostra caída e convulsionando (`setupRotations` e `isShaking`).
- **O que fica igual**: o `/kill` e o vazio continuam matando, o que serve para os testes; ela não solta nem XP nem loot.

### 4.7 A sincronia com o cliente

**FATO.**
- **No 1.20.1, os dados se definem no `defineSynchedData()`** com `entityData.define(...)` (`Spider.java:76-80`). O construtor de
  dados veio em versões depois.
- **Os serializadores**: `BYTE`, `INT`, **`LONG`**, `FLOAT`, `BOOLEAN` e `POSE` (`EntityDataSerializers.java:33`, `:36`, `:37`, `:38`,
  `:72`, `:143`).
- **As reações no cliente**:
  - `onSyncedDataUpdated`, para quando um dado muda (`Warden.java:335-353`);
  - `level.broadcastEntityEvent(e, byte)` → `handleEntityEvent(byte)`, para os eventos de uma vez só (`Warden.java:293-304`).
- **O UUID chega com o pacote de nascer** (`Entity.java:3229-3240`). Ele é sorteado com 122 bits livres (`Mth.java:281-285`, a
  partir de `Entity.java:190` e `:226`) e salvo no NBT (`Entity.java:1570`, `:1665-1666`).
- **A `AnimationState`** (`AnimationState.java:11-55`):
  - `start`, `startIfStopped`, `animateWhen` e `stop` ligam e desligam a animação;
  - o `updateTime` soma só a diferença desde a chamada anterior (`:40-46`). Chamada duas vezes no mesmo quadro (o passe de sombra dos
    shaders), ela **não anda o dobro**.
- **O camelo sorteia a espera da animação parada** (`Camel.java:196-202`): é variação de graça por indivíduo.
- **O `animate`** liga a `AnimationState` ao `KeyframeAnimations` (`HierarchicalModel.java:53-58`).

**PROPOSTA (o que sincronizar):**

| dado | serializador | por quê |
|---|---|---|
| a semente do genoma | `LONG` | Nasce do UUID (`splitmix64(msb ^ lsb)`), mas o diretor e os comandos podem trocá-la (a foto de uma semente, a memória dos já vistos). Nunca em `double` ([[../../../aprendizados/a-semente-no-double-perde-os-bits]]). |
| a fase da mutação | `INT` | Se a mesma criatura voltar noutras noites crescendo, como as formas A → B → C do trailer (pergunta 1). |
| as marcas | `BYTE` | o bit 0 escalando, o 1 atordoada, o 2 recuando da luz, o 3 no teto |
| a pose | `DATA_POSE`, o do próprio jogo | cavar e emergir (já ajusta a caixa) |
| o bote, o grito, o giro da cabeça | evento de entidade (`byte`) | ligam a `AnimationState` no cliente |

### 4.8 Sem dormir (fora do foco; só a direção, FATO)

A Fabric API 0.92.12 tem o evento `EntitySleepEvents.ALLOW_SLEEPING` (`EntitySleepEvents.java:64`): devolver um problema de cama
recusa o sono. No jogo puro, um monstro perto já impede o descanso (`Monster.java:134-136`), mas só numa caixa de ±8 blocos na
horizontal e ±5 na vertical da cama (`ServerPlayer.java:887-893`). O "nunca dormir" do pedido é o evento.

## 5. O spawn: o natural contra o próprio

| | o natural (o dos biomas) | o próprio ("o diretor da noite") |
|---|---|---|
| **como (FATO)** | Pela lista `spawners.monster` do bioma (`ermo_de_pedra.json:23-32`), ou por `BiomeModifications.addSpawn(seletor, MONSTER, tipo, peso, mín, máx)` (`BiomeModifications.java:68-82`; recusa a `MISC`). Mais o predicado do `SpawnPlacements`. | No molde do `PhantomSpawner` (`PhantomSpawner.java:24-81`): um temporizador e as condições; escolhe o lugar e depois faz `EntityType.create` → `moveTo` → `finalizeSpawn` → `addFreshEntityWithPassengers`. Roda no `ServerTickEvents.END_WORLD_TICK` (`ServerTickEvents.java:60`), atrás do portão `ehMundoDevilsDen` (`SemMobsComunsMixin.java:29`). |
| **a regra de luz (FATO)** | `Monster.checkMonsterSpawnRules` (`Monster.java:106-112`) pede três coisas: não estar no pacífico; "escuro o bastante" (`:89-104`), que sorteia contra a luz do céu, exige luz de bloco ≤ 0 no Overworld e luz bruta ≤ um sorteio de 0 a 7 (`DimensionTypes.java:29`); e as regras do `Mob`. | Nossa, e medida: luz de bloco 0, fora da vista do jogador, de 24 a 48 blocos. |
| **a quantidade (FATO)** | O teto dos monstros é 70 (`MobCategory.java:7`), na escala dos chunks em volta dos jogadores sobre 289 (`NaturalSpawner.java:55`). Como único monstro, ela poderia chegar às **dezenas por jogador**. A frequência só se controla pelo sorteio do predicado. | Um orçamento por jogador e por noite, o intervalo entre encontros, a escalada perto da madrugada e o teto de ativas. |
| **onde nasce (FATO)** | A mais de 24 blocos do jogador (`NaturalSpawner.java:52`, `:209-220`), em chunks a até 8 de distância (`:53`). **Os interiores escuros passam na regra de luz de dia também**: a criatura nasceria de dia no metrô e nos porões, a não ser que o predicado exija a noite. | Atrás do jogador, fora da vista; no chão mole, emergindo; ou de dentro de um prédio escuro. |
| **some como (FATO)** | Na hora, além de 128 blocos; por sorteio, além de 32, depois de 600 ticks parada (`MobCategory.java:7`, `:21`; `Mob.java:676-700`). | Cava no pré-amanhecer; o `removeWhenFarAway` só volta a valer sem alvo. |
| **teste** | difícil de medir | É lógica pura (a hora, as posições, a luz, um gerador com semente): dá teste JUnit, como os do projeto, com a distribuição de encontros por noite. |

**PROPOSTA: o próprio.**
- O dono pediu "não tão rara, mas não tão comum" e "a gente sabe medir isso" ([[pedido-alpha-jogavel]]). Só o diretor tem os
  números como parâmetro.
- O `SpawnPlacements` fica registrado, com chão, `MOTION_BLOCKING_NO_LEAVES` e "monstro e noite", para o `/summon`, o ovo de teste e
  os outros mods. Os biomas continuam vazios.
- O diretor respeita a regra `doMobSpawning` e a dificuldade pacífica, porque roda fora do gerador do jogo.
- Um ponto de partida para o dono avaliar: 2 a 5 encontros numa noite de ~9 min; o 1º depois de 60 a 120 s de escuro; 90 a 150 s
  entre um e outro; no máximo 2 ou 3 ativas por jogador (pergunta 6).

## 6. O desenho: (a) o do jogo, (b) a GeckoLib 4, (c) o Blockbench

| | (a) `ModelPart` + `KeyframeAnimations` (o do jogo) | (b) GeckoLib 4 | (c) o Blockbench |
|---|---|---|---|
| **o que é (FATO)** | O modelo em árvore de `ModelPart`. `KeyframeAnimations.animate` acha cada osso pelo nome e aplica posição, rotação e escala com interpolação `LINEAR` ou `CATMULLROM` (`KeyframeAnimations.java:15-39`; `AnimationChannel.java:17-35`, `:43-47`). É o sistema do Warden, do camelo e do sniffer (`WardenModel.java:98-111`). | Uma biblioteca de animação: geometria e animação no formato Bedrock (geo.json e animation.json), feitas com o plugin "GeckoLib Models & Animations" do Blockbench, v4.2.5, para o Blockbench 5.0 a 6.0 (https://github.com/JannisX11/blockbench-plugins/blob/master/plugins.json). | O editor que o dono já tem. Há dois caminhos: o formato "Modded Entity", que exporta `.java`, e o `.bbmodel` que **o jogo lê** (o nosso caminho dos carros). |
| **versão e licença (FATO)** | Vem com o jogo, sem dependência. | Para o Fabric 1.20.1, a mais nova é a **4.8.4**: arquivo 8285786, 20/06/2026, 946,3 KB, cliente e servidor (https://www.curseforge.com/minecraft/mc-mods/geckolib/files/8285786). Antes dela, a 4.8.3 (arquivo 7553256, 31/01/2026: https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7553256) e a 4.8.2 (7025126, 23/09/2025: https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7025126). O projeto na CurseForge é o **388172**, e a **licença é MIT** na CurseForge e no Modrinth (https://modrinth.com/mod/geckolib/version/PdrSPr53). A lista do 1.20.1 está em https://files.xmdhs.com/curseforge/history?id=388172&ver=1.20.1. | O dono já tem o Blockbench instalado (`docs/design/01-capitulo-1-ambientacao.md:936`). O "Modded Entity" tem modelos de exportação para Mojmaps 1.17+ e animação "Mojmaps" (https://github.com/JannisX11/blockbench/blob/master/js/formats/java/modded_entity.ts). |
| **variar por indivíduo (FATO)** | Os campos do `ModelPart` são públicos: `visible`, `skipDraw`, `xScale`, `yScale`, `zScale` e as rotações (`ModelPart.java:23-33`). O `resetPose()` repõe posição, rotação e escala, **mas não o `visible`** (`:55-69`): cada desenho tem de ligar e desligar tudo, como o `amassar` dos carros. O construtor do `ModelPart` e o do `Cube` são públicos (`:38`, `:207`), ou seja, **dá para montar uma árvore por indivíduo**. O `HierarchicalModel.root()` é abstrato (`HierarchicalModel.java:35`) e pode devolver a árvore da criatura da vez. | O `GeoModel.getTextureResource(T animatable)` recebe a instância (https://raw.githubusercontent.com/bernie-g/geckolib/1.20.1/Fabric/src/main/java/software/bernie/geckolib/model/GeoModel.java). O `GeoBone` tem `setHidden`, `setChildrenHidden`, `setScaleX/Y/Z`, `setRotX/Y/Z` e `setPosX/Y/Z` (https://raw.githubusercontent.com/bernie-g/geckolib/1.20.1/Fabric/src/main/java/software/bernie/geckolib/cache/object/GeoBone.java). Há camadas prontas para esconder ossos (`FastBoneFilterGeoLayer`) e textura por osso (`DynamicGeoEntityRenderer`) (https://github.com/bernie-g/geckolib/wiki/Geckolib-4-Changes). O modelo assado também é **um só, compartilhado**; o cache guarda só o último (o `GeoModel` acima). | O "Modded Entity" exporta um modelo fixo; a variação ficaria no código. Pelo `.bbmodel` lido em tempo de execução, a biblioteca de peças fica num arquivo que o dono abre. |
| **animação (FATO)** | Em Java (`AnimationDefinition.Builder`, `AnimationDefinition.java:11-39`) ou em código procedural no `setupAnim`. Os ossos que faltam são pulados em silêncio (`KeyframeAnimations.java:19-21`): uma animação serve a corpos diferentes. | Controladores, transições, easings, e quadros-chave de som e de partícula. | O Blockbench exporta a animação em Java "Mojmaps". Emite `AnimationDefinition.Builder.withLength`, `AnimationChannel`, `Keyframe` e `KeyframeAnimations.degreeVec/posVec/scaleVec`; a curva bezier vira linear; o "step" vira um quadro-chave extra; **só UV de caixa** (`box_uv`) (o `modded_entity.ts` acima). Esses nomes existem no 1.20.1 (a fonte). Um relato de 15/10/2026 testou o Blockbench 5.2.2 contra a versão 26.2: o som e a partícula não saem (https://github.com/IoaNNUwU/runeruin/issues/106). O plugin antigo "Animation to Java Converter" está obsoleto, porque a função entrou no Blockbench (o plugins.json). **Não confirmado**: a classe exportada compilar sem ajuste no 1.20.1. O compilador decide. |
| **shaders (FATO)** | O `updateTime` não anda o dobro com o passe de sombra (seção 4.7). | Existiu um mod só para consertar as animações da GeckoLib com shaders que fazem sombra de entidade (https://modrinth.com/mod/geckoanimfix). A 4.4.8 consertou a GeckoLib quebrando o PBR do Iris (https://modrinth.com/mod/geckolib/version/4.4.8). A 4.8.3 declarou aquele mod incompatível; o autor diz que ele quebra a GeckoLib (o changelog do arquivo 7553256). **Não confirmado** com o Iris do pack. | — |
| **custo (FATO e não medido)** | O jogo monta os vértices na CPU a cada quadro (seção 8). | Nenhuma medida independente achada. Há mods de terceiros que prometem ~25% mais rápido no desenho das entidades da GeckoLib (só Forge e NeoForge), um indício de custo extra: **não confirmado** (https://www.curseforge.com/minecraft/mc-mods/geckolibbetterfps). | igual ao (a): o Blockbench é só a autoria |
| **dependência** | nenhuma | um jar a mais nos dois lados e mais uma linha no `manifest.json` (`lab/monta_modpack.py:30`) | nenhuma |

**O veredito (PROPOSTA): (a) mais o nosso caminho do (c).**
- O projeto já lê `.bbmodel` em tempo de execução, monta `ModelPart`, liga partes por instância e desenha camadas tingidas (seção
  2): é a mesma coisa que a criatura precisa.
- A GeckoLib traria a autoria de animação com pré-visualização ao vivo. O preço: uma dependência, um segundo formato de modelo e um
  custo desconhecido. A variação dela é igual: esconder e escalar ossos de um modelo compartilhado.
- Ela volta à mesa se o dono quiser animar ele mesmo, no Blockbench, muitas animações longas.

## 7. A variação por indivíduo (o foco)

### 7.1 O que o jogador consegue ver (PROPOSTA, com base FATO)

- A criatura aprovada é preta, com o albedo de 0,01 a 0,02 (`lab/video/criatura.py:6`), e aparece de noite. Quem varia na tela é
  **a silhueta, o porte, o jeito de andar e o som**, não a textura.
- O dinheiro da variação vai para:
  - a forma: quantos braços, o comprimento, as juntas, os caroços, a postura, a cabeça;
  - o movimento: o ritmo, a velocidade, o tremor, o giro da cabeça.
- A textura entra como acabamento.

### 7.2 Três níveis de variação

| nível | como (FATO da API) | prós | contras |
|---|---|---|---|
| **1. O super-modelo com partes opcionais** | Um modelo só, compartilhado, com todas as partes possíveis. A cada desenho, o genoma liga `visible`, escala e gira (`ModelPart.java:23-33`). É o `amassar` dos carros (`ModeloDoCarro.java:223-239`). | É o que o projeto já faz; um `.bbmodel` só, que o dono abre e vê inteiro. | A variedade é o produto das partes que existem: o que não está no arquivo não aparece. Uma árvore grande também custa percorrer: `getAllParts()` é um stream recursivo (`ModelPart.java:193-195`). |
| **2. A árvore por indivíduo** (o recomendado) | Na 1ª vez que o cliente desenha a criatura, ele monta a árvore dela com uma `MeshDefinition` e `LayerDefinition.create(...).bakeRoot()`, como em `ModeloDoCarro.java:268-275`, ou com `new ModelPart(cubos, filhos)` (`ModelPart.java:38`). As peças vêm de uma **biblioteca** (o `.bbmodel` com cabeças, segmentos de braço, mãos, caroços, espinhas), postas pelo genoma: quantas, onde, de que tamanho, tortas. O `root()` devolve a árvore da criatura da vez (`HierarchicalModel.java:35`), e o `setupAnim` recebe a entidade (`EntityModel.java:24`). | A variação contínua: número de braços e de juntas, assimetria, caroços em qualquer lugar. Desenha só o que existe, sem partes escondidas. | ~150 cubos são ~300 KB por árvore, uma **estimativa** pelos objetos de cada `Cube` (`ModelPart.java:198-292`): ~6 MB para 20 criaturas. A árvore precisa ser guardada e solta com a entidade, e refeita no F3+T. |
| **3. A textura por indivíduo** | Poucas texturas em cinza mais a tinta por passada, o jeito do peixe tropical: 2 corpos × 6 padrões × 16 × 16 cores = **3.072 variantes** num `INT` (`TropicalFish.java:37`, `:72`; `TropicalFishPatternLayer.java:19-58`). Ou uma `DynamicTexture` gerada em código (7.5). | Barata com tinta; a `DynamicTexture` dá manchas únicas. | O ganho é pequeno num corpo quase preto, de noite. |

**PROPOSTA.**
- **O nível 2**, com o nível 3 por tinta: 4 a 8 texturas de pele em cinza feitas por `lab/` (arte nossa por código,
  [[arte-texturas-e-modelos]]), cada uma com uma tinta quase preta sorteada, e uma camada "úmida".
- **Os nomes dos ossos ficam fixos.** Os da criatura do trailer (`raiz`, `quadril`, `tronco_a`, `tronco_b`, `pescoco_a`, `pescoco_b`,
  `cabeca`, `mandibula`, `braco_<id>_<n>`, `mao_<id>`, `broto_1`, `broto_2`) existem em todo indivíduo que tem a peça. Assim as
  animações valem para todos.
- **A conversão dos eixos do Blender** (x para a esquerda, y para trás, z para cima: `lab/video/criatura.py:24`) para o modelo do
  jogo segue as convenções do `gera_carros.py` (a frente em −Z) e a lição [[../../../aprendizados/o-modelo-invertido-inverte-a-rotacao]].
  Confere-se numa foto.

### 7.3 O genoma (PROPOSTA)

- **A semente**: `splitmix64(uuid.msb ^ uuid.lsb)`, guardada como `long`. O gerador já existe no projeto (o `Povoados.mistura`,
  [[../../../aprendizados/a-semente-no-double-perde-os-bits]]).
- **Os genes são lógica pura**, no lado comum: o servidor usa a caixa e os atributos; o cliente, o desenho. Dá teste JUnit.
- **Os genes de silhueta, cada um independente**:
  - a postura: os seis apoios, quatro, de pé e quebrada, rasteira de aranha, ou cobra de braços;
  - o porte: 0,8 a 1,35;
  - o tronco: a forma, o ângulo da quebra (−35° a +35°) e a torção;
  - o pescoço: 1 a 3 segmentos;
  - a cabeça: a forma, o giro de 0° a 180° e a mandíbula pendurada;
  - **cada braço por si**: de 2 a 7 braços, com o ombro, o lado, 2 a 5 juntas, o comprimento, a espessura e 2 a 7 dedos;
  - as pernas: 0 a 2;
  - os caroços: 0 a 30, em âncoras sorteadas;
  - a espinha saltada, e os brotos de braço novo.
- **Os genes de acabamento e de jeito**: a textura de 0 a 7, a tinta, a umidade, o ritmo de andar, a velocidade, se escala ou não, e
  a voz (para a frente do som).
- **"Nada com cara de padrão"** ([[nada-com-cara-de-padrao]], [[../../../aprendizados/o-detalhe-de-todos-vira-padrao]]):
  - **nenhum traço** em 100% dos indivíduos: nem "seis braços", nem "cabeça girada", nem "tronco quebrado";
  - cada traço é uma chance;
  - um teste sorteia ~10.000 genomas e mede quantos têm cada traço e a distância mínima entre pares.
- **A caixa de colisão não segue o desenho.** A largura fica ≤ 0,95 para passar por um vão de 1 bloco, mesmo quando o desenho é maior.
  A altura fica ~1,1 rastejando.

### 7.4 "Nunca a mesma criatura duas vezes": a conta (FATO matemático, PROPOSTA de uso)

A chance de o jogador ver **alguma** repetição entre K criaturas, num espaço de N classes que ele distingue, é ≈ 1 − e^(−K(K−1)/2N).
Calculado em 19/11/2026:

| K criaturas vistas | N = 10^5 | N = 10^6 | N = 10^9 | N = 10^12 |
|---|---|---|---|---|
| 300 | 36% | 4,4% | 0,0045% | ~0 |
| 1.000 | 99% | 39% | 0,05% | ~0 |
| 3.000 | 100% | 99% | 0,45% | ~0 |

- **Uma silhueta grossa repete.** O exemplo: 5 posturas × 6 números de braço × 3⁴ comprimentos × 4 portes × 8 cabeças × 6 costas
  = **466.560 classes**. Com 1.000 criaturas vistas, ~66% de chance de repetir.
- **O genoma inteiro não repete.** Com cada braço independente (135 combinações por braço) e 2²⁰ padrões de caroço, passa de
  **10²⁶**.
- **Conclusão (PROPOSTA)**: a variedade tem de estar nos genes **que se veem de longe, e independentes**. Se o dono quiser a garantia,
  o diretor guarda a "assinatura de silhueta" das já nascidas no mundo e sorteia de novo a semente que repetir: é a memória dos já
  vistos.

### 7.5 As texturas, as camadas e a `DynamicTexture`

**As camadas (FATO).**
- O desenho padrão pinta o modelo com a cor branca (1, 1, 1) (`LivingEntityRenderer.java:125`).
- Sem passada base: o `getRenderType` pode devolver `null` (`:138-148`, e o `if` em `:121-126`).
- As camadas tingidas usam `RenderLayer.renderColoredCutoutModel` (`RenderLayer.java:50-63`).
- Desenhar só algumas partes numa camada é com `skipDraw`, como a camada brilhante do Warden (`WardenEmissiveLayer.java:36-54`).

**A `DynamicTexture` (FATO).**
- Recebe uma `NativeImage`. Fora da linha de desenho, agenda o envio para ela (`DynamicTexture.java:22-33`).
- `upload()` envia; `setPixels` troca a imagem e fecha a antiga (`:45-65`).
- `TextureManager.register(ResourceLocation, AbstractTexture)` registra e fecha a antiga do mesmo nome (`TextureManager.java:64-76`).
  `release` a solta (`:160-165`).
- A `register(String, DynamicTexture)` cria nomes `dynamic/<nome>_<n>` com um contador que só cresce (`:125-137`).
- A `NativeImage` só aceita `setPixelRGBA` no formato RGBA (`NativeImage.java:206-216`). O inteiro vem na ordem **ABGR**:
  `FastColor.ABGR32` (`FastColor.java:4-35`).

**As duas armadilhas (FATO).**
- Cada `ResourceLocation` diferente cria um `RenderType` novo, que o jogo **guarda para sempre**: o `Util.memoize`
  (`RenderType.java:121-123`, `:826-828`) é um `ConcurrentHashMap` que nunca esvazia (`Util.java:687-699`).
- Cada textura diferente fecha o lote anterior: **é uma chamada de desenho a mais** (`MultiBufferSource.java:40-59`, a troca em
  `:43-49`).

**PROPOSTA.**
- Se houver `DynamicTexture`, ela usa **um conjunto fixo de vagas** (por exemplo, 32 nomes `devilsden_criaturas:pele/0` a `/31`),
  reaproveitadas com `setPixels` e `upload`. Nunca `register(String, ...)`.
- Gerar 128 × 128 dá 64 KB por imagem (1 MB por 16 vagas) e custa milissegundos no cliente; é uma **estimativa**.
- O PBR dos shaders (a pele úmida pelo mapa especular) só funciona com textura em arquivo, nunca com textura gerada: **não
  confirmado**. É uma pergunta para a frente dos shaders.

## 8. O custo de desenho

**FATO, pelo código.**
- Um cubo tem até 6 faces de 4 vértices: **24 vértices** (`ModelPart.java:248-269`).
- O jogo monta tudo **na CPU a cada quadro**, cada vértice multiplicado pela matriz (`ModelPart.java:273-291`). O desenho de entidade
  não fica guardado na placa.

**FATO, contado em 19/11/2026.**

| modelo | caixas | vértices por passada |
|---|---|---|
| zumbi e humanoides (`HumanoidModel`) | 7 | 168 |
| Warden (o `createBodyLayer`) | ~10 | ~240 |
| **a criatura do Trailer 3** (formas A, B e C) | **129 a 147** | **3.096 a 3.528** |
| `.bbmodel` dos veículos, mediana de 142 arquivos | 176,5 | — |
| hatch (desenhado em 3 a 4 passadas) | 819 elementos, com as formas amassadas escondidas | — |
| ônibus | 1.503 elementos | — |

**O que pesa a mais.**
- **O Sodium 0.5 (o do 1.20.1)** troca o desenho recursivo do `ModelPart` por um caminho próprio
  (https://github.com/CaffeineMC/sodium/issues/2365). Ele respeita o `visible`, o "esconder" e o conjunto de faces de cada cubo, e
  calcula os 8 cantos por cubo, não os 24 vértices
  (https://github.com/CaffeineMC/sodium/blob/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/client/render/immediate/model/EntityRenderer.java).
  Hoje o pack não leva o Sodium (seção 2); a frente dos shaders decide.
- **Com shaders**, a sombra de entidade vem ligada por padrão (`shadowEntities`), e a entidade é desenhada de novo no passe de sombra
  (https://github.com/IrisShaders/ShaderDoc/blob/master/iris-features.md).

**A conta de vértices por quadro (PROPOSTA de orçamento, não medido).**

| cena | vértices por quadro |
|---|---|
| 5 criaturas × 140 cubos × 24 × 2 passadas | ~33.600 |
| a mesma, com a sombra dos shaders | ~67.000 |
| 10 criaturas, 3 passadas, com sombra | ~200.000 |

A ordem de grandeza pede quatro cuidados:
1. **o nível de detalhe**: os dedos e os caroços abaixo de ~1,5 px somem além de 12 a 16 blocos (o `perto_*` dos carros,
   `CarroRenderer.java:148-153`). Além de 32 blocos, só a silhueta, com ~40 cubos;
2. **as faces de dentro cortadas**: o conjunto de faces por cubo, como o `FacesDoModelo` dos aviões (`ModeloDoCarro.java:337-348`);
3. **no máximo 2 passadas**;
4. **o `getAnyDescendantWithName` com cache**. Hoje ele percorre a árvore inteira para cada osso de cada animação, a cada quadro
   (`HierarchicalModel.java:37-41`; o `KeyframeAnimations.java:18-21`). Ele é público e pode ser sobrescrito com um `HashMap`.

**A medida (PROPOSTA).**
- Um comando de vitrine no `devilsden_dev` que põe N criaturas paradas (sem IA) numa grade, de noite.
- Medir o FPS e o tempo do quadro com N = 5, 10 e 20, com e sem shaders, com a máquina sozinha (a regra da rota nova).
- Fechar o orçamento de cubos pelo número **medido** ([[medido-no-jogo-vale]]).

## 9. Exemplos de mods com mobs modulares ou procedurais

| exemplo | o que mostra | loader e versão | fonte |
|---|---|---|---|
| **O peixe tropical do próprio jogo** | variação combinatória com 2 modelos, padrões em cinza e duas tintas: 3.072 variantes num `INT` | o jogo | `TropicalFish.java:37`, `:72`; `TropicalFishPatternLayer.java:19-58` (FATO) |
| **Os veículos do Devils Den** | um modelo por tipo, formas por zona ligadas por instância, acessórios por bit, passadas tingidas, detalhe de perto | o nosso | `ModeloDoCarro.java:223-239`; `CarroRenderer.java:126-133`, `:199-205` (FATO) |
| **Genetic Animals** | a aparência (tamanho, pelagem, pele, textura) vem dos genes, herdados dos pais e variando pelo bioma | só Forge, até o 1.20.1 | https://www.curseforge.com/minecraft/mc-mods/genetic-animals (o como desenha: não confirmado) |
| **[EMF] Entity Model Features e [ETF] Entity Texture Features** | modelos (EMF) e texturas (ETF, inclusive as aleatórias do formato do OptiFine) lidos de pacotes de recursos em tempo de execução | Fabric e Forge; EMF com builds do 1.20.1; licença LGPLv3 na CurseForge (outra página diz GPL-3.0: conferir no repositório) | https://www.curseforge.com/minecraft/mc-mods/entity-model-features/files/5696901 · https://curseforge.com/minecraft/mc-mods/entity-texture-features-fabric (a escolha pela UUID: não confirmado) |
| **Mob Amputation (Reborn)** | partes do corpo como unidades separadas (os membros que caem), não geração | Fabric, NeoForge e Forge; o 1.20.1 não confirmado | https://www.curseforge.com/minecraft/mc-mods/mob-amputation-reborn |
| **Fungal Infection: Spore** | o tema (a infecção que gera mutantes), com tipos fixos, não procedurais | Forge no 1.20.1, sem Fabric | https://www.curseforge.com/minecraft/mc-mods/fungal-infection-spore/files/7373995 |

A busca de 19/11/2026 **não achou** mod de Fabric 1.20.1 com criaturas montadas por indivíduo como a proposta. O mais perto são o
peixe tropical e os nossos veículos. Não ter um modelo pronto é risco de prazo, não de API: as peças existem (seções 3 e 6).

## 10. PROPOSTA de arquitetura e de ordem

**Um mod novo, `devilsden_criaturas`**: entra no `settings.gradle`, no `dev` e no `monta_modpack.py`, e depende do núcleo e da terra
([[../../../arquitetura/04-os-mods-do-pack]]).

| peça | lado | o que faz |
|---|---|---|
| `Genoma` (record) e `Genomas` (o sorteio) | comum, lógica pura | a semente → os genes; a caixa, os atributos e a assinatura de silhueta; teste JUnit da variedade |
| `CriaturaDoVirus extends Monster` | comum | a navegação de escalar, os goals, o atordoado (4.6), o sol e o fogo (4.4 e 4.5), as poses de cavar e emergir (4.3), os dados sincronizados e o NBT (4.7) |
| os goals | comum | caçar, rondar fora da vista, bote, abrir devagar e arrombar (4.2), recuar da luz, cavar no pré-amanhecer, emboscada no teto |
| `DiretorDaNoite` | comum | o orçamento por jogador e por noite, os lugares, a escalada; roda no `END_WORLD_TICK`; teste JUnit da distribuição de encontros |
| `BibliotecaDePecas` | cliente | lê o `.bbmodel` da biblioteca no recarregar (a mesma leitura do `ModeloDoCarro`) |
| `ModeloDaCriatura extends HierarchicalModel` | cliente | monta e guarda a árvore de cada indivíduo; o `root()` da vez; a locomoção procedural; os quadros-chave dos ossos fixos; o nome dos ossos com cache |
| `DesenhistaDaCriatura extends MobRenderer` | cliente | a escala, as rotações (caída, tremendo), as camadas tingidas, o detalhe por distância, a sombra do chão pequena ou nenhuma |
| `lab/gera_criatura.py` | lab | escreve a biblioteca `.bbmodel` e as texturas em cinza, a partir de `lab/video/criatura.py` (os OSSOS, os BRACOS, os blocos) |
| a vitrine e as fotos no `devilsden_dev` | dev | N sementes lado a lado (de dia, com uma marca para não queimar); a prancha para o dono; a medida do FPS (8) |

**A ordem.**
1. A entidade com um corpo fixo (a forma A do trailer), a IA, o atordoado e o diretor. Isso já dá para jogar.
2. O genoma e a árvore por indivíduo, com o teste de variedade.
3. As animações: a locomoção procedural mais os quadros-chave de emergir, cavar, atordoado, bote e recuar.
4. A medida de FPS e o orçamento de cubos.
5. As fotos e a autoauditoria, no método aprovado da decoração ([[decoracao-aprovada-replicar]]).

**A animação com corpos diferentes.**
- O andar é procedural: cada apoio com a fase dele, tirada do passo do jogo (`setupAnim(entidade, passo, velocidade, ...)`,
  `LivingEntityRenderer.java:103-116`).
- Os quadros-chave ficam nos ossos fixos e somam por cima: `offsetPos`, `offsetRotation` e `offsetScale` (`ModelPart.java:175-191`).

## 11. Riscos

- **O FPS**: nunca medido no projeto. Sem o Sodium, o desenho é o do jogo puro; com shaders, dobra. As árvores de ~150 cubos podem
  pesar nas máquinas fracas. Mitigam: a vitrine de medida, o nível de detalhe e as faces cortadas (8).
- **O `RenderType` que nunca esvazia e a chamada de desenho por textura** (7.5): só a textura de vagas fixas é segura.
- **A morte por outro caminho**: outro mod que chame `setHealth(0)`, e o `tickDeath` em `LivingEntity.java:415-416`. Por isso o piso
  fica no `setHealth`, não só no `hurt`. O atordoado sem fim, mantido pelo fogo contínuo, é escolha de jogo.
- **Escalar sem planejar**: a criatura bate na parede e sobe, mas o caminho não sabe disso (4.1). Pode parecer burra num prédio alto.
  O teto de verdade fica fora.
- **As portas**: só as de madeira no jogo puro; ferro e barricadas pedem o goal "arrombar". A regra `mobGriefing` desligada desliga
  tudo (4.2).
- **A caixa maior que o vão de 1 bloco** prenderia a criatura nas portas (7.3).
- **A "cara de padrão"**: um traço em todos, como os "seis braços", vira padrão. Pede o teste de variedade e as fotos (7.3).
- **A exportação do Blockbench 5.2.2**: o alvo do relato era a versão 26.2; no 1.20.1, o compilador confere (6).
- **A GeckoLib**, se escolhida: a dependência, os shaders e o custo, todos não medidos (6).
- **O corpo quase preto, de noite**, pode ser invisível demais e frustrar. O som e o contorno contra o céu e a luz carregam a leitura.
- **Duas sessões com o jogo aberto** (a de vídeo): as fotos da vitrine seguem as regras de
  [[instancia-do-jogo-separada]].

## 12. Perguntas ao dono

1. A mesma criatura volta nas noites seguintes (enterrada de dia, a mesma, talvez crescendo como as formas A → B → C do trailer), ou
   cada noite traz criaturas novas? A memória dos já vistos (7.4) só faz sentido no 2º caso.
2. De dia, elas ficam escondidas nos interiores escuros (o metrô, os porões) e atacam quem entra? A lore diz que elas se escondem nas
   estruturas; o pedido diz que não aparecem de dia.
3. O fogo e o sol só atordoam e expulsam, ou podem destruir uma criatura de vez? O pedido diz que "não tem um jeito definitivo de
   matá-la".
4. A luz das tochas e lanternas, inclusive na mão do jogador, assusta e fere, como no Trailer 3?
5. Elas arrombam qualquer barreira (porta de ferro, blocos postos) ou só portas de madeira? Em todas as dificuldades?
6. Quantos encontros por noite de ~9 min são "não tão rara, mas não tão comum"? O ponto de partida proposto: 2 a 5, com no máximo 2
   ou 3 ao mesmo tempo.
7. A emboscada no teto basta na Alpha, ou andar no teto é obrigatório?
8. O corpo fica sempre quase preto e sem olhos, como no trailer? Ou algumas podem ter um tom (vermelho escuro, verde-musgo) que quebre
   o preto?

## 13. Fontes

**O código (FATO)**
- A fonte do 1.20.1 e da Fabric API 0.92.12 com `lab/fonte_mc.py`. Classes lidas: `Mob`, `Monster`, `LivingEntity`, `Entity`, `Spider`,
  `Zombie`, `Warden`, `WardenAi`, `Digging`, `Emerging`, `WardenModel`, `WardenAnimation`, `WardenEmissiveLayer`, `Pose`,
  `AnimationState`, `KeyframeAnimations`, `AnimationDefinition`, `AnimationChannel`, `HierarchicalModel`, `ModelPart`, `EntityModel`,
  `LivingEntityRenderer`, `MobRenderer`, `RenderLayer`, `RenderType`, `MultiBufferSource`, `DynamicTexture`, `TextureManager`,
  `NativeImage`, `FastColor`, `Util`, `WallClimberNavigation`, `GroundPathNavigation`, `PathNavigation`, `DoorInteractGoal`,
  `BreakDoorGoal`, `OpenDoorGoal`, `GoalUtils`, `DoorBlock`, `FleeSunGoal`, `Slime`, `TropicalFish`, `TropicalFishPatternLayer`,
  `Camel`, `SpawnPlacements`, `NaturalSpawner`, `MobCategory`, `DimensionTypes`, `DimensionType`, `Level`, `PhantomSpawner`,
  `DamageTypeTagsProvider`, `Attributes`, `EntityDataSerializers`, `Mth`, `BlockAndTintGetter`, `Block`, `BlockBehaviour`,
  `FabricEntityTypeBuilder`, `FabricDefaultAttributeRegistry`, `EntityRendererRegistry`, `EntityModelLayerRegistry`,
  `BiomeModifications`, `ServerTickEvents`, `ServerLivingEntityEvents`, `EntitySleepEvents` e `ServerPlayer`.
- O projeto: `ModeloDoCarro.java`, `ModelosDosCarros.java`, `CarroRenderer.java`, `DevilsDenCarrosClient.java`, `BlocosCarros.java`,
  `Arquiteto.java`, `SemMobsComunsMixin.java`, `ermo_de_pedra.json`, `lab/video/criatura.py` (contada em 19/11/2026),
  `lab/monta_modpack.py` e os `.bbmodel` dos veículos (contados em 19/11/2026).
- O MCP `mcmodding`, 1.20.1: `search_mappings` e `get_class_details`.

**A web (consultada em 19/11/2026)**
- GeckoLib:
  - https://www.curseforge.com/minecraft/mc-mods/geckolib/files/8285786 · https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7553256 ·
    https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7025126 · https://modrinth.com/mod/geckolib/version/PdrSPr53 ·
    https://modrinth.com/mod/geckolib/version/4.4.8 · https://files.xmdhs.com/curseforge/history?id=388172&ver=1.20.1
  - https://github.com/bernie-g/geckolib/wiki/Geckolib-4-Changes · https://github.com/bernie-g/geckolib/wiki/Geo-Models-(Geckolib4)
  - https://raw.githubusercontent.com/bernie-g/geckolib/1.20.1/Fabric/src/main/java/software/bernie/geckolib/cache/object/GeoBone.java ·
    https://raw.githubusercontent.com/bernie-g/geckolib/1.20.1/Fabric/src/main/java/software/bernie/geckolib/model/GeoModel.java
  - https://modrinth.com/mod/geckoanimfix · https://www.curseforge.com/minecraft/mc-mods/geckolibbetterfps
- Blockbench:
  - https://blockbench.net/wiki/blockbench/formats/ · https://www.blockbench.net/wiki/docs/bbmodel. Este último diz que não há
    especificação completa do JSON e que a versão 5.0 mudou o sentido dos valores de posição e rotação dos quadros-chave: um leitor
    nosso de animação teria de olhar a versão do arquivo.
  - https://github.com/JannisX11/blockbench/blob/master/js/formats/java/modded_entity.ts ·
    https://github.com/JannisX11/blockbench-plugins/blob/master/plugins.json · https://github.com/IoaNNUwU/runeruin/issues/106
- Sodium e Iris: https://github.com/CaffeineMC/sodium/issues/2365 ·
  https://github.com/CaffeineMC/sodium/blob/1.20.1/stable-0.5/src/main/java/me/jellysquid/mods/sodium/client/render/immediate/model/EntityRenderer.java ·
  https://github.com/IrisShaders/ShaderDoc/blob/master/iris-features.md
- Os exemplos de mods: https://www.curseforge.com/minecraft/mc-mods/genetic-animals ·
  https://www.curseforge.com/minecraft/mc-mods/entity-model-features/files/5696901 ·
  https://curseforge.com/minecraft/mc-mods/entity-texture-features-fabric · https://www.curseforge.com/minecraft/mc-mods/mob-amputation-reborn ·
  https://www.curseforge.com/minecraft/mc-mods/fungal-infection-spore/files/7373995
- A documentação do Fabric (26.1.2, só como contraexemplo): https://docs.fabricmc.net/26.1.2/develop/entities/first-entity
