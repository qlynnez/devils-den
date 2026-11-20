# Pesquisa do som da Alpha: o eco pronto, o vento sem repetição, o som de cada material e as fontes legais

atualizado: 19/11/2026
cobre: o pedido 3 da Alpha jogável (o eco nos lugares fechados, o vento que não se repete, o som de cada material): o Sound Physics Remastered e as alternativas, o AmbientSounds e o Presence Footsteps, o motor de vento próprio no 1.20.1, as fontes de som legais para um pack que pode virar comercial e o SoundType do 1.20.1

> **Como ler.** **FATO** = lido no código (caminho:linha), medido por script nesta sessão ou citado da web (URL, lida em
> 19/11/2026). **PROPOSTA** = ideia do agente, para o dono decidir. **"não confirmado"** = procurado e não achado. Nada foi
> ouvido nem testado no jogo: esta frota é só leitura. O pedido do dono está em `docs/design/03-alpha-jogavel.md` (o item 3).

## 0. O veredito

1. **O eco sai pronto** com o **Sound Physics Remastered** (SPR): Fabric 1.20.1, GPL-3.0, CurseForge 535489. Ele dá a
   reverberação, a oclusão com abafado e a absorção do ar a todo som que tem posição (os passos, a criatura, os blocos), sem
   nenhum código nosso. PROPOSTA: entra no pack pelo manifest, com um preset nosso.
2. **Ele tem três pegadinhas no nosso caso.** (a) Ignora todo som cujo id comece por `ambient.`. (b) Processa as nossas
   rajadas e o tremor, que tocam na posição do jogador: dentro de casa, a rajada ganha o eco da sala, como se o vento
   soprasse lá dentro. (c) A refletividade é por SoundType, e um SoundType nosso cai no valor padrão (0,5), a menos que o
   arquivo de configuração cite a nossa tag.
3. **O vento repete porque é um arquivo só.** É um laço de 12 s, e no laço automático o jogo nunca sorteia outro arquivo
   (FATO). A saída é um motor nosso no cliente, com camadas e segmentos sorteados com cruzamento. O tom e o volume mudam a cada
   tique, guiados por ruído. As rajadas soltas vêm da direção do vento, e há versões abafadas para dentro de casa.
4. **Hoje cada móvel soa só madeira ou metal** (85 e 197 de 282 móveis, FATO). O "metal" do jogo é o passo de pedra tocado
   1,5 vez mais agudo (FATO no sounds.json). Os 103 SoundTypes do 1.20.1 já trazem metal gravado de verdade (COPPER,
   NETHERITE_BLOCK, CHAIN, LANTERN), cerâmica (DECORATED_POT) e tecido (WOOL). PROPOSTA: um campo de material por móvel, e
   SoundType nosso só onde o jogo não tem som (o plástico, o papel, a borracha).
5. **O AmbientSounds** (CreativeMD) tem versão Fabric 1.20.1 e aceita um motor próprio em JSON. Mas o motor padrão traz
   pássaros e insetos (contra a lore "sem animais"), o jar pesa 53 MB, pede o CreativeCore e a licença aparece diferente em
   cada site. PROPOSTA: fica fora da Alpha, e o vento é feito por nós.
6. **O Presence Footsteps** enriquece os passos e lê os blocos dos mods por um blockmap. Por padrão, ele troca o passo de
   **toda** entidade, inclusive o da criatura. PROPOSTA: é opcional e entra depois do SPR.
7. **As fontes legais** são quatro. A síntese por numpy serve para o que é ruído. O CC0 vem do freesound com o filtro e do
   OpenGameArt, conferido asset a asset. O pacote Sonniss GDC permite jogo comercial sem crédito, mas proíbe distribuir os
   sons "como efeitos" ou em asset packs, e isso é um risco médio num jar que abre como zip. O ElevenLabs só serve com plano
   pago: os termos de 09/10/2026 dizem que o gratuito é só para uso não comercial.
8. **A música do jogo toca no ermo.** Nenhum bioma nosso define música, e o jogo cai na trilha calma do Minecraft (FATO).
   Isso é uma pergunta ao dono.

## 1. O que o projeto tem hoje (FATOS)

### 1.1 O vento, as rajadas e o tremor
- `mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds.json:2-24`: três eventos. `ambiente.vento` tem 1 arquivo
  (`vento`, com `stream`); `tempestade.rajada` tem 3; `terremoto.tremor` tem 2.
- `lab/gera_sons.py:66-77`: o vento é gerado com 14 s, e os 2 s do fim se fundem aos do começo, dando um laço de 12 s com pico de −9 dB.
  Medido nesta sessão (no cabeçalho do OGG): `vento.ogg` é mono, 44,1 kHz, 12,00 s e 40.142 bytes (3,3 KB/s); as rajadas têm 3,20 s
  e de 14,7 a 17,7 KB; os tremores têm 3,00 s.
- `mods/atmosfera/src/main/java/com/devilsden/atmosfera/BiomasAtmosfera.java:27-28`: o vento entra pelo `setAmbientSound`, como
  laço de fundo dos biomas da tag `vento`.
- O jogo toca esse laço com `looping=true`, `delay=0` e `relative=true` (`BiomeAmbientSoundsHandler.java:116-126`). O arquivo é
  sorteado uma vez (`AbstractSoundInstance.java:54`) e o OpenAL o repete sem fim (`SoundEngine.java:385`). **O mesmo desenho
  volta a cada 12 s, 5 vezes por minuto.**
- `mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/Ceu.java:174-185`: as rajadas tocam com chance de 1/60 por
  tique (≈ uma a cada 3 s) quando a tempestade passa de 0,2. Tocam na posição do jogador, na categoria WEATHER, com volume
  (0,6 + 0,6·tempestade) × (1 ao ar livre ou 0,4 debaixo de teto) e tom de 0,85 a 1,15. O tremor toca com chance de 1/40 por
  tique.
- A métrica de dentro e fora já existe:
  - "ao ar livre" é o `canSeeSky` na altura dos olhos (`Ceu.java:93`);
  - a menor distância até um ponto que vê o céu é procurada em 16 direções (`Ceu.java:136-145`);
  - o alcance dessa procura é de 24 blocos (`Ceu.java:49`).

### 1.2 Os biomas: o humor de caverna, o laço do vulcão e a música
- Os 5 biomas da Terra têm o `mood_sound` = `minecraft:ambient.cave` (19 arquivos no jogo), com `tick_delay` 6000, extensão 8
  e offset 2,0 (ex.: `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/ermo_de_pedra.json:10-14`). O jogo toca
  esse som quando o ponto sorteado não tem luz do céu e a luz de bloco é baixa (`BiomeAmbientSoundsHandler.java:73-111`). **Nas
  salas escuras das ruínas tocam os sons de caverna do jogo.**
- As Terras Vulcânicas usam o laço do jogo `minecraft:ambient.basalt_deltas.loop` (`terras_vulcanicas.json:22`): estéreo, 48 kHz,
  43,2 s, 1,76 MB (medido).
- Nenhum bioma define `music` nem `additions_sound`. Sem música no bioma, o jogo toca `Musics.GAME` (`Minecraft.java:2447`):
  **a música calma do Minecraft toca no ermo, durante a noite de terror.**

### 1.3 O som dos materiais
- `mods/decoracao/src/main/java/com/devilsden/decoracao/BlocosDaDecoracao.java:38-40`: cada móvel é `SoundType.WOOD`, se
  `madeira()`, ou `SoundType.METAL`, sem terceira opção. A mesma linha amarra a dureza (1,5 ou 2,0). O comentário das linhas
  30-31 amarra a ferramenta: o machado para a madeira, a picareta para o resto. `Mobilia.java:410-414` junta os 10 conjuntos
  `DE_MADEIRA*`.
- Contado por script nesta sessão, no enum sem comentários: **282 móveis, 85 com som de madeira e 197 com som de metal.**
- Pelo nome, ao menos 36 dos de "madeira" são tecido, papel, plástico ou lixo. Exemplos: SOFA, POLTRONA, CAMA_DE_CASAL,
  COLCHAO_NO_CHAO, TAPETE_SUJO, SACO_DE_LIXO, SACOLA_RASGADA, JORNAL_NO_CHAO, PAPEIS_ESPALHADOS, CORTINA_RASGADA,
  ROUPAS_NO_CHAO e CAIXA_DE_PAPELAO.
- Pelo nome, ao menos ~30 dos de "metal" são vidro, cerâmica, plástico, borracha, entulho ou eletrônico. Exemplos: PRIVADA,
  PIA_DE_BANHEIRO, BOX_DE_BANHEIRO, BALCAO_DE_VIDRO, CACOS_DE_LOUCA, GARRAFAS_DE_VIDRO, GARRAFA_PET, CADEIRA_DE_PLASTICO,
  PNEU_SOLTO, PILHA_DE_PNEUS, ENTULHO_SOLTO, TV_DE_TUBO, MONITOR_HOSPITALAR, MANEQUIM e VASO_DECORATIVO.
- Os carros usam METAL na carroceria (`mods/carros/src/main/java/com/devilsden/carros/BlocosCarros.java:119,125`) e WOOL nos
  miúdos (`:32,114`).
- No código todo, as ocorrências de cada SoundType são: METAL 38, WOOL 21, WOOD 20, GRAVEL 6, GLASS 6, STONE 4, CHAIN 3,
  SAND 2, LANTERN 2, NETHERITE_BLOCK 1, GRASS 1 e BASALT 1.

### 1.4 Abrir e fechar os guardados
- `mods/decoracao/src/main/java/com/devilsden/decoracao/bloco/GuardadoBlockEntity.java:30-39`: todo móvel que guarda (o
  armário, a geladeira, a mala) abre com `BARREL_OPEN` (2 arquivos no jogo) e fecha com `BARREL_CLOSE` (1 arquivo), sempre com
  volume 0,5 e tom de 0,9 a 1,0 (`:118-124`). **A frente do loot vai mexer nesse arquivo:** coordenar.

### 1.5 O pacote
- `lab/monta_modpack.py:30`: o manifest só tem o Fabric API, e nenhum mod de som de terceiros.
- O artigo da CurseForge, modificado em 03/02/2026, diz que um mod hospedado lá entra pelo `manifest.json` e as configurações
  entram em `overrides/`. Um mod em `overrides/mods` precisa estar na lista aprovada, com licença MIT/GPL ou equivalente
  ([support.curseforge.com/…/9000197908](https://support.curseforge.com/support/solutions/articles/9000197908)).

## 2. O motor de som do 1.20.1: as alavancas (FATOS do código do jogo, `python lab/fonte_mc.py`)

| alavanca | o que o código faz | onde |
|---|---|---|
| sounds.json, por evento | as chaves `replace`, `subtitle` e `sounds` | `SoundEventRegistrationSerializer.java:25-28` |
| sounds.json, por arquivo | as chaves `name`; `type`, que vale `file` ou `event` (um evento dentro de outro); `volume`; `pitch`; `weight`; `preload`; `stream`; e `attenuation_distance`, que vale 16 por padrão | `:50-63` (o arquivo escrito só com o nome recebe os padrões: `:40`) |
| volume e tom no JSON | **são constantes** (`ConstantFloat.of`): o JSON não sorteia o tom | `:62` |
| o sorteio do arquivo | é feito por peso, **uma vez**, quando a instância é resolvida | `WeighedSoundEvents.java:34-50`; `AbstractSoundInstance.java:44-58` |
| o laço automático | com `looping` e `delay == 0`, o OpenAL repete **o mesmo** arquivo | `SoundEngine.java:306-308, 385, 395` |
| o laço manual | com `looping` e `delay > 0`, o som volta à fila quando acaba, e o `play` resolve de novo: **sorteia outro arquivo** | `SoundEngine.java:262-263, 284-295, 323` |
| o tique | uma instância "tickable" tem o volume, o tom e a posição atualizados a cada tique (20 por segundo) | `SoundEngine.java:226-246` |
| os limites | o tom vai de 0,5 a 2,0 e o volume de 0 a 1; acima de 1, o volume só aumenta o alcance (max(volume,1)·attenuation_distance) | `SoundEngine.java:338, 422-432` |
| começar mudo | um som com volume 0 não começa, a não ser que `canStartSilent()` seja verdadeiro | `SoundEngine.java:344`; `SoundInstance.java:45`; exemplo: `MinecartSoundInstance.java:37` |
| os canais | o total é o número de fontes mono do OpenAL (30, se o OpenAL não informar); o streaming fica com a raiz quadrada, **de 2 a 8**; o estático com o resto, de 8 a 255 | `Library.java:33, 88-92, 120-149` |
| o streaming | usa 4 buffers de 1 s por canal | `Channel.java:19-21` |
| canal esgotado | o som simplesmente não toca, e o aviso só sai no ambiente de desenvolvimento | `SoundEngine.java:367-370` |
| começar no meio do arquivo | **não existe** no jogo, e nenhuma chamada faz isso | ver a 5.3 |
| o bioma | o laço (com cruzamento de 40 tiques entre biomas), as "adições" (chance por tique, sem posição) e o humor (com posição, no escuro) | `BiomeAmbientSoundsHandler.java:24, 49-111` |
| a adição e o laço | tocam em `AMBIENT`, sem atenuação, na origem (0,0,0) e relativos | `SimpleSoundInstance.java:45-53`; `BiomeAmbientSoundsHandler.java:120-126` |
| no Fabric | `setAmbientSound`, `setMoodSound`, `setAdditionsSound` e `setMusic` na modificação de bioma | `BiomeModificationContext.java:205-277` (fabric-api) |
| o alcance do evento | `createVariableRangeEvent` (16 blocos, ou 16·volume) e `createFixedRangeEvent(id, alcance)` | `SoundEvent.java:29-35, 47-53` |
| o silêncio de propósito | `SoundEvents.EMPTY` = `minecraft:intentionally_empty`, que o gerenciador reconhece e não toca | `SoundEvents.java:858`; `SoundManager.java:47-50`; `AbstractSoundInstance.java:45-47` |
| as categorias | MASTER, MUSIC, RECORDS, WEATHER, BLOCKS, HOSTILE, NEUTRAL, PLAYERS, AMBIENT e VOICE | `SoundSource.java:3-13` |

- Medido no índice de recursos do jogo, nesta sessão: o `1.20.1-5.json` do cache do Loom tem **1.471 eventos e 3.416 arquivos
  .ogg**.
- O próprio jogo faz um "pool" ponderado: `ambient.basalt_deltas.additions` tem 29 entradas, com pesos de 10 a 40 e volumes de
  0,01 a 0,77.
- O jogo usa estéreo nos fundos sem posição (o laço do basalto, o vento das adições do vale das almas, a música) e mono no que
  tem posição (o disco `cat`, os passos). Medido nos cabeçalhos dos OGG.
- Com o OpenAL Soft, o total costuma ser 255 fontes, o que daria 8 de streaming e 247 estáticas. **Não medido nesta máquina:**
  a tela F3 mostra os dois números.

## 3. (a) O eco pronto: o Sound Physics Remastered

### 3.1 A ficha
| item | valor | fonte |
|---|---|---|
| o mod | Sound Physics Remastered, de henkelmax: um fork do Sound Physics Fabric (vlad2305m), que por sua vez é fork do Sound Physics de Sonic Ether | [Modrinth](https://api.modrinth.com/v2/project/sound-physics-remastered), [GitHub](https://github.com/henkelmax/sound-physics-remastered) |
| o mais novo para Fabric 1.20.1 | `fabric-1.20.1-1.5.1`, de 25/09/2025, marcado alpha ("direção imprecisa em longa distância", corrigido) | [versões 1.20.1 Fabric](https://api.modrinth.com/v2/project/sound-physics-remastered/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D), [1.5.1](https://api.modrinth.com/v2/project/sound-physics-remastered/version/fabric-1.20.1-1.5.1) |
| o 1.5.0 | de 19/09/2025: trocou o `allowed_sounds` pelo `sound_rates`, melhorou o abafado debaixo d'água e tirou o travamento ao entrar num mundo com muitos sons | [1.5.0](https://api.modrinth.com/v2/project/sound-physics-remastered/version/fabric-1.20.1-1.5.0) |
| o último marcado beta | o 1.4.10, de 26/03/2025 | idem |
| na CurseForge | o projeto **535489**; o arquivo Fabric 1.20.1 do 1.5.1 é o 7032237, e o do 1.4.10 é o 6352921 (pelo espelho files.xmdhs.com; o 1.4.8 = 5991555 bate com a página da CurseForge) | [espelho](https://files.xmdhs.com/curseforge/history?id=535489&ver=1.20.1), [CurseForge 1.4.8](https://www.curseforge.com/minecraft/mc-mods/sound-physics-remastered/files/5991555) |
| a licença | GPL-3.0 ("GPL-3.0-only" no Modrinth; GPLv3 na CurseForge) | idem |
| o lado | cliente obrigatório; no servidor é opcional (só pesa no `sound_distance_allowance` e no `attenuation_factor`) | config |
| as dependências | nenhuma obrigatória; opcionais: o Cloth Config (LGPL-3.0), o Mod Menu (MIT) e o Simple Voice Chat | [IDs](https://api.modrinth.com/v2/projects?ids=%5B%229eGKb6K1%22,%229s6osm5g%22,%22mOgUt4GM%22%5D) |
| o tamanho e o uso | o jar 1.5.1 tem 205.569 bytes; o projeto tem 57,4 milhões de downloads no Modrinth | Modrinth |

### 3.2 O que ele faz (FATO, lido no código do ramo `1.20.1`)
- **O eco:** a cada som que começa, ele lança raios: 32 raios com 4 rebatidas, por padrão. No OpenAL (a extensão EFX), monta
  4 reverbs EAX ("aux effect slots"), 5 filtros passa-baixa (1 direto e 4 de envio) e a absorção do ar
  (`AL_AIR_ABSORPTION_FACTOR`) ([SoundPhysics.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/SoundPhysics.java)).
- **O abafado:** o som atrás de um bloco perde volume e agudos; até 16 raios medem essa oclusão.
- **A leitura do mundo:** é feita numa cópia de 4 chunks de raio, guardada por até 20 tiques ou 16 blocos de distância, e a
  thread do som lê essa cópia. A opção `unsafe_level_access` desliga a cópia (instável). A leitura fora da thread principal é
  a origem da briga com o Create ([issue #172](https://github.com/henkelmax/sound-physics-remastered/issues/172)).

### 3.3 O arquivo de configuração
- Ficam 4 arquivos em `config/sound_physics_remastered/`: `soundphysics.properties`, `reflectivity.properties`,
  `occlusion.properties` e `sound_rates.properties`. O antigo `allowed_sounds.properties` é renomeado
  ([SoundPhysicsMod.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/SoundPhysicsMod.java)).
- O `soundphysics.properties` tem 37 chaves, iguais no ramo 1.20.1 e no master
  ([SoundPhysicsConfig.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/SoundPhysicsConfig.java)).
  As que importam:

| chave | padrão | faixa | o que faz |
|---|---|---|---|
| `enabled` | true | — | liga ou desliga tudo |
| `reverb_gain` | 1,0 | 0,1–2 | **a força do eco** (o volume da reverberação) |
| `reverb_brightness` | 1,0 | 0,1–2 | acima de 1, o eco fica mais agudo; abaixo de 1, mais abafado |
| `reverb_distance` | 1,5 | 0,1–16 | a distância do reverb em relação à do som |
| `reverb_attenuation_distance` | 0 | 0–512 | a distância do raio em que o reverb começa a cair; 0 desliga |
| `attenuation_factor` | 1,0 | 0,1–1 | quão rápido o som cai com a distância (1 = o físico); só vale num jogo de um jogador ou com o mod no servidor |
| `block_absorption` | 1,0 | 0,1–4 | quanto o bloco engole o som que o atravessa |
| `occlusion_variation` | 0,35 | 0–16 | ignora obstáculos pequenos |
| `default_block_reflectivity` | 0,5 | 0,1–4 | a refletividade de quem não tem linha própria |
| `default_block_occlusion_factor` | 1,0 | 0–10 | a oclusão de quem não tem linha própria |
| `non_full_block_occlusion_factor` | 0,25 | 0–1 | o bloco que não é cheio oclui menos (os nossos móveis são `noOcclusion`) |
| `air_absorption` | 1,0 | 0–5 | o ar engole os agudos com a distância |
| `underwater_filter` | 0,9 | 0–1 | o abafado debaixo d'água |
| `sound_distance_allowance` | 4,0 | 1–6 | multiplica o alcance com que o servidor manda os sons |
| `evaluate_ambient_sounds` | false | — | processa, ou não, os sons `ambient.*` |
| `environment_evaluation_ray_count` | 32 | 8–64 | os raios por som (mais = mais estável e mais caro) |
| `environment_evaluation_ray_bounces` | 4 | 2–64 | as rebatidas por raio (mais = mais eco e mais caro) |
| `max_occlusion_rays` / `max_occlusion` / `strict_occlusion` | 16 / 64 / false | — | o custo e o rigor da oclusão |
| `sound_direction_evaluation` / `redirect_non_occluded_sounds` | true / true | — | a direção do som pelos reflexos |
| `update_moving_sounds` / `sound_update_interval` | false / 5 | — | reavalia os sons longos ou que andam (os discos) |
| `max_sound_processing_distance` | 512 | — | a distância máxima processada |
| `level_clone_range` / `_max_retain_ticks` / `_max_retain_block_distance` | 4 / 20 / 16 | — | a cópia do mundo |
| `performance_logging`, `render_sound_bounces`, `render_occlusion` | false | — | as ferramentas de medida e o desenho dos raios |

### 3.4 A refletividade e a oclusão por material
- **As chaves aceitas** ([BlockSoundConfigBase.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/blocksound/BlockSoundConfigBase.java)):
  - o nome do SoundType: `WOOD=1.0`;
  - a tag, com escape: `\#minecraft\:logs=1.0`;
  - o id do bloco: `minecraft\:oak_log=1.0`.
  A procura vai nesta ordem: o id, a tag, o SoundType e por fim o padrão.
- **A refletividade padrão** ([ReflectivityConfig.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/ReflectivityConfig.java)):

  | valor | SoundTypes |
  |---|---|
  | 1,5 | STONE, NETHERITE_BLOCK, TUFF, AMETHYST, BASALT, CALCITE, BONE_BLOCK, a família DEEPSLATE e NETHER_BRICKS |
  | 1,25 | METAL e COPPER |
  | 1,1 | NETHERRACK e os minérios do Nether |
  | 0,75 | GLASS |
  | 0,4 | WOOD e STEM |
  | 0,3 | GRAVEL e GRASS |
  | 0,2 | SAND, SOUL_SAND, SOUL_SOIL e CORAL |
  | 0,15 | SNOW |
  | 0,1 | WOOL, MOSS e HONEY |
  | 0,5 | o resto |
- **A oclusão padrão** ([OcclusionConfig.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/OcclusionConfig.java)):

  | valor | o quê |
  |---|---|
  | 1,5 | WOOL |
  | 0,75 | MOSS e a lava |
  | 0,5 | HONEY |
  | 0,25 | a água |
  | 0,1 | GLASS, SNOW e BAMBOO |
  | 0 | WEEPING_VINES, SCAFFOLDING, LADDER, CHAIN e o jukebox |
  | 1,0 | o resto |
- **O SoundType nosso cai no padrão.** O mapa de nomes dos SoundTypes é escrito à mão e só tem os do jogo, "por causa do
  remapeamento" ([SoundTypes.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/SoundTypes.java)).
  Um SoundType criado por nós não tem nome e fica com 0,5 e 1,0. Para os materiais novos, a linha vai **por tag**.
- **Efeito de graça:** trocar os SoundTypes dos móveis (seção 7) muda também o eco da sala. Um quarto cheio de sofás e
  colchões em WOOL ecoa menos, como na vida real.

### 3.5 O que ele não processa, e o efeito no nosso som
- **Ele pula** ([SoundPhysics.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/SoundPhysics.java)):
  - o som na origem exata (0,0,0);
  - o som mais longe que `max_sound_processing_distance`;
  - os discos (RECORDS), se `update_moving_sounds` estiver desligado;
  - o som que passa do limite do `sound_rates`;
  - com `evaluate_ambient_sounds=false`, todo id que case `^[a-zA-Z0-9_\-\.]+:ambient\..*$` (é o id do evento, pela forma
    com ponto; inferido).

  Não há filtro por categoria nem por som "relativo".
- **O vento de fundo fica de fora.** O laço do bioma e as "adições" tocam relativos, na origem (`BiomeAmbientSoundsHandler.java:116-126`;
  `SimpleSoundInstance.java:45-53`), e o SPR os ignora.
- **As rajadas e o tremor entram.** Eles tocam na posição do jogador (`Ceu.java:179,183`), e os ids `tempestade.rajada` e
  `terremoto.tremor` não começam por `ambient.`, então o SPR os processa. **Dentro de casa, a rajada ganharia o eco da sala.**
  PROPOSTA:
  - tocar a rajada no ponto da abertura (a janela achada por `distanciaAteOCeu`), e o SPR faz a oclusão e o eco certos;
  - ou, mais simples, pôr `devilsden_atmosfera\:tempestade.rajada=0` no `sound_rates.properties`;
  - o tremor pode ficar como está, porque o ronco ecoando dentro da sala faz sentido.
- **A chuva e o trovão do jogo já vêm desligados.** O próprio SPR põe WEATHER_RAIN, WEATHER_RAIN_ABOVE e LIGHTNING_BOLT_THUNDER
  em 0 ([SoundRateConfig.java](https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/SoundRateConfig.java)).
  A nossa chuva ácida usa o som de chuva do jogo e fica sem eco.

### 3.6 O desempenho (o que se sabe)
- **O custo é pago quando o som começa:** 32 raios × 4 rebatidas, mais até 16 raios de oclusão. Os sons longos não são
  reavaliados, por padrão.
- **O que está publicado:**
  - o README diz "~10× mais rápido" que o Sound Physics Fabric;
  - a [issue #85](https://github.com/henkelmax/sound-physics-remastered/issues/85), de 16/12/2022 (versão 1.0.17 no 1.19.3),
    mediu a queda de ~230 para ~50 FPS com ~25 mobs, e foi fechada como corrigida em 20/12/2022;
  - nenhum número mais novo foi publicado.
- **Não medido:** a cópia do mundo (4 chunks, refeita a cada 20 tiques enquanto houver som) nas nossas metrópoles densas.
- **PROPOSTA de medida**, na instância própria (a pasta via `DEVILSDEN_BUILD`):
  - ligar `performance_logging=true`;
  - fazer a mesma rota na metrópole e no metrô, com e sem o mod, 5 min de cada;
  - anotar o FPS médio e o mínimo da F3 e o tempo por som que sai no log;
  - aprovar se a perda média ficar abaixo de 10%. Se reprovar, baixar para 24 raios e 3 rebatidas.

### 3.7 Os conflitos conhecidos (as issues lidas em 19/11/2026)
- **Sodium:** a [issue #285](https://github.com/henkelmax/sound-physics-remastered/issues/285) ("Crash with Sodium", 1.20.1, SPR
  1.4.12) foi fechada como duplicata da [#143](https://github.com/henkelmax/sound-physics-remastered/issues/143). O que cai é o
  JVM (SIGFPE), **só no Linux**, pelo backend JACK do OpenAL. O autor não reproduz e marcou "wontfix". O contorno é
  `ALSOFT_DRIVERS=pulse`. Não há relato no Windows, e o autor diz que sempre usa o SPR com o Sodium (#172).
- **Iris:** nenhuma issue achada, nem na [busca por "sodium"](https://github.com/henkelmax/sound-physics-remastered/issues?q=sodium)
  nem na busca geral. Não confirmado por teste.
- **Create** (não está no pack): o Create no Fabric se marca como incompatível por causa da leitura fora da thread
  ([#172](https://github.com/henkelmax/sound-physics-remastered/issues/172),
  [#208](https://github.com/henkelmax/sound-physics-remastered/issues/208),
  [#245](https://github.com/henkelmax/sound-physics-remastered/issues/245)).
- **Dynamic Surroundings Fabric:** no 1.20.4, os dois redirecionavam o mesmo método de áudio e o jogo não abria. O DS passou a
  ceder o processamento ao SPR na versão 1.20.4-0.0.8, de 24/12/2023
  ([issue #39 do DS](https://github.com/OreCruncher/DynamicSurroundingsFabric/issues/39)). Na linha 1.20.1 do DS (0.3.3), não
  confirmado.
- **Outros:**
  - Flashback: os passos somem da gravação ([#297](https://github.com/henkelmax/sound-physics-remastered/issues/297));
  - Etched: a música não toca ([issue #127 do Etched](https://github.com/jacksonhardaway/etched/issues/127));
  - "Sounds" com "Make Bubbles Pop": [#232](https://github.com/henkelmax/sound-physics-remastered/issues/232).
- **AmbientSounds e Presence Footsteps:** nenhum conflito achado. Não confirmado.

### 3.8 As alternativas
| mod | tem Fabric 1.20.1? | licença | nota |
|---|---|---|---|
| Sound Physics Perfected (RedLifedev) | sim: 1.17.5, de 01/08/2026 | MIT | ~600 mil downloads; os raios saem do jogador; pede o YACL (LGPL-3.0); não é fork; o autor diz que é "mais preciso", sem medida ([projeto](https://api.modrinth.com/v2/project/sound-physics-perfected), [versões](https://api.modrinth.com/v2/project/sound-physics-perfected/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D)) |
| Dynamic Surroundings: Fabric Edition (OreCruncher) | sim: 0.3.3, de 17/02/2024; CurseForge 535715 | MIT | traz ambiência de natureza; parado no 1.20.1 ([versões](https://api.modrinth.com/v2/project/dynamicsurroundingsfabric/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dynamic-surroundings-fabric-edition/files/5061094)) |
| Dynamic Sound Filters | **não** (tem 1.19.3/4 e 1.20.2 em diante) | Apache-2.0 | [projeto](https://api.modrinth.com/v2/project/dynamic-sound-filters) |
| Sound Filters / Sound Filters Continued | **não** (só Forge 1.12 a 1.14) | ARR | [Continued](https://www.curseforge.com/minecraft/mc-mods/sound-filters-continued/files/5244675) |
| Sound Physics (thedocruby) | **não** (1.17 a 1.18.1) | LGPL-2.1 | [busca](https://api.modrinth.com/v2/search?query=sound%20physics&facets=%5B%5B%22project_type:mod%22%5D%5D&limit=15) |
| ECHO Sound Engine | aparece na busca do 1.20.1 | ARR | 116 downloads e pede o mod no servidor: imaturo |

PROPOSTA: o SPR, por ser o mais usado e por termos lido o código dele. O Perfected fica como plano B, se a medida da 3.6 reprovar.

### 3.9 PROPOSTA: o preset do Devils Den (para o dono ouvir)
- **Três presets**, ouvidos pelo dono na mesma sala da metrópole, no metrô e no galpão:

  | preset | `reverb_gain` | `reverb_brightness` |
  |---|---|---|
  | "sutil" | 0,7 | 0,9 |
  | "padrão" | 1,0 | 1,0 |
  | "catedral" | 1,4 | 0,8 |
- **Linhas por tag** para os materiais que o jogo não tem (os nomes das tags são PROPOSTA; ver a 7.5):

  | tag | refletividade | oclusão |
  |---|---|---|
  | `\#devilsden_nucleo\:som/estofado` | 0,1 | 1,5 |
  | `\#devilsden_nucleo\:som/plastico` | 0,4 | 0,5 |
  | `\#devilsden_nucleo\:som/papel` | 0,2 | 0,3 |
  | `\#devilsden_nucleo\:som/borracha` | 0,15 | 0,8 |
  | `\#devilsden_nucleo\:som/ceramica` | 1,0 | 1,0 |

  As tags ficam em `data/devilsden_nucleo/tags/blocks/som/`. No 1.20.1 a pasta é `blocks`, no plural, como as nossas de hoje.
- **No `sound_rates.properties`:** as rajadas em 0, enquanto não forem tocadas na abertura.
- **Os ids dos fundos novos** levam o prefixo `ambient.` (ex.: `devilsden_atmosfera:ambient.vento.cama`). Assim o SPR os deixa
  em paz mesmo se um dia ganharem posição.
- **No pacote:** os 4 arquivos vão em `overrides/config/sound_physics_remastered/` do zip, como o artigo da CurseForge manda. O
  SPR regrava os arquivos ao carregar, em ordem alfabética (SoundRateConfig), e isso não estraga o preset.

## 4. (b) A ambiência e os passos prontos

### 4.1 O AmbientSounds (CreativeMD)
| item | valor | fonte |
|---|---|---|
| Fabric 1.20.1 | sim: o 6.3.11, de 19/10/2026, "release"; são 34 versões para o 1.20.1 desde 06/2023 | [versões](https://api.modrinth.com/v2/project/ambientsounds/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D) |
| na CurseForge | o projeto 254284; o arquivo Fabric 6.3.11 é o 9254820 (pelo espelho) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ambientsounds), [espelho](https://files.xmdhs.com/curseforge/history?id=254284&ver=1.20.1) |
| depende de | o **CreativeCore** (CurseForge 257814; Fabric 1.20.1 2.12.42, de 10/11/2026, arquivo 9542662 pelo espelho) e o Fabric API | [IDs](https://api.modrinth.com/v2/projects?ids=%5B%22OsZiaDHq%22,%22P7dR8mSH%22%5D), [CreativeCore](https://www.curseforge.com/minecraft/mc-mods/creativecore), [espelho](https://files.xmdhs.com/curseforge/history?id=257814&ver=1.20.1) |
| a licença | **diverge:** LGPL-3.0-only no Modrinth e no GitHub; LGPLv2.1 na página da CurseForge (no AmbientSounds e no CreativeCore) | [Modrinth](https://api.modrinth.com/v2/project/ambientsounds), [GitHub](https://github.com/CreativeMD/AmbientSounds) |
| o tamanho | o jar do 6.3.11 tem 53.436.017 bytes, porque os sons vêm dentro | versões |
| o lado | só o cliente | Modrinth |

- **O motor** ([AmbientEngine.java](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/src/main/java/team/creative/ambientsounds/engine/AmbientEngine.java)):
  - o `ambientsounds:config.json` diz qual é o `default-engine` e lista os `engines`;
  - cada motor é uma pasta `assets/ambientsounds/<nome>/`, com o `engine.json` e as pastas `dimensions`, `regions`,
    `sound_collections`, `sound_categories`, `blockgroups` e `features`;
  - tudo é lido pelo ResourceManager e empilhado: o tipo `overwrite` troca o arquivo, e os outros mesclam campo a campo;
  - portanto, um mod nosso ou um pacote de recursos pode trazer um motor "devilsden".
- **As condições** que aparecem no motor "basic"
  ([engine.json](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/src/main/resources/assets/ambientsounds/basic/engine.json),
  [desert](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/src/main/resources/assets/ambientsounds/basic/regions/desert.json),
  [surface](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/src/main/resources/assets/ambientsounds/basic/regions/surface.json),
  [wind](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/src/main/resources/assets/ambientsounds/basic/sound_collections/wind.json)):
  - as regiões: `biomes`, `bad-biomes`, `bad-regions`, `variants` por `features` e `relative-height` (min, max e fade);
  - os sons: `files`, `time` (dia ou noite), `air` (o quanto o lugar é aberto: o motor mede bolsões de ar e céu, com
    `air-distance` 60 e `sky-distance` 20), `length` e `pause` (min e max), `transition`;
  - a versão 6.3.0 juntou `blockLight` e `sky`
    ([changelog](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/changelog.txt)).
- **O motor padrão toca bichos:** pássaros, cigarras, grilos, sapos, coruja e lobo
  ([engine.md](https://raw.githubusercontent.com/CreativeMD/AmbientSounds/1.21/engine.md), as regiões). Isso contraria a
  decisão do dono de "nenhum mob, nem animal" (a memória sem-mobs-comuns), e para usar o mod seria preciso trocar o motor
  inteiro.
- **A resposta ao pedido:** sim, dá para escrever em JSON uma paisagem sonora pós-apocalíptica própria, com regiões por bioma,
  altura, ar e hora. **Não confirmado:** se as regiões aceitam os nossos ids `devilsden_terra:*` do jeito esperado, e qual é a
  licença dos .ogg que vêm no jar.
- **PROPOSTA:** fica fora da Alpha. O nosso motor de vento (seção 5) faz o mesmo sem os 53 MB, sem a dependência, sem a
  dúvida de licença, e já tem a métrica de dentro e fora (o `Ceu`).

### 4.2 O Presence Footsteps (Sollace)
| item | valor | fonte |
|---|---|---|
| Fabric 1.20.1 | o 1.10.1+1.20.1, de 21/11/2024, "release" | [versões](https://api.modrinth.com/v2/project/presence-footsteps/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D) |
| na CurseForge | o projeto 334259 (a página diz "MIT"); o arquivo do 1.20.1 não foi confirmado (o espelho falhou) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/presence-footsteps) |
| a licença | **diverge:** PolyForm Shield 1.0.0 no Modrinth e no README do GitHub; MIT na página da CurseForge | [Modrinth](https://api.modrinth.com/v2/project/presence-footsteps), [GitHub](https://github.com/Sollace/Presence-Footsteps), [texto](https://polyformproject.org/licenses/shield/1.0.0) |
| depende de | o Fabric API; embute o Kirin (MIT); o Mine Little Pony é opcional | [IDs](https://api.modrinth.com/v2/projects?ids=%5B%229aNz8Zqn%22,%22JBjInUXM%22%5D) |

- **Como ele acha o som de um bloco de mod:**
  1. procura no `blockmap.json`, onde a chave pode ser o id, o id com estado `[k=v]`, o id com um sufixo de substrato
     (`.carpet`, `.bigger`) ou uma `#tag`;
  2. se não acha, usa a "primitiva": o evento de passo do SoundType mais o volume e o tom (ex.:
     `minecraft:block.metal.step@1.00_1.50`), procurada no `primitives.json`;
  3. se nada serve (`UNASSIGNED`), toca o som do jogo.

  O valor `NOT_EMITTER` deixa o bloco mudo
  ([Blockmap](https://github.com/Sollace/Presence-Footsteps/wiki/Resourcepacks:-Blockmap.json),
  [Primitives](https://github.com/Sollace/Presence-Footsteps/wiki/Resourcepacks:-Primitives.json)).
- **Os arquivos** ficam em `assets/presencefootsteps/config/`: `acoustics`, `blockmap`, `golemmap`, `locomotionmap`,
  `primitives`, `variator` e `sounds` (.json). A wiki diz que, para os blocos de um mod, "em geral basta o blockmap"
  ([wiki](https://github.com/Sollace/Presence-Footsteps/wiki/Information-for-Resourcepack-Creators)).
- **Ele troca o passo de TODA entidade** por padrão (`targetEntities = ALL`, em
  [PFConfig.java](https://raw.githubusercontent.com/Sollace/Presence-Footsteps/1.20.1/src/main/java/eu/ha3/presencefootsteps/PFConfig.java)),
  e a criatura do vírus perderia o passo próprio. No `locomotionmap.json`, a postura `NONE` faz o mod "não processar" aquela
  entidade ([Locomotionmap](https://github.com/Sollace/Presence-Footsteps/wiki/Resourcepacks:-Locomotionmap.json)). **Não
  confirmado:** se, assim, o passo da criatura volta a tocar.
- **Não confirmado:** se um blockmap vindo de um mod se mescla com o do Presence Footsteps ou o substitui.
- **PROPOSTA:** é opcional e entra depois do SPR. Se entrar, o jar do núcleo traz um `blockmap.json` por tag de material e um
  `locomotionmap.json` com a criatura em `NONE`, e tudo isso é testado no jogo.

### 4.3 Outros, rápido
- **Charmonium** (svenhjol, MIT, último em 14/06/2024) e **Euphonium** (fork dele, LGPL-3.0-or-later): ambiência "no estilo
  do jogo", de biomas e natureza, contra a lore. **Cool Rain** (ARR): o som da chuva batendo nos blocos. **Tense Ambience**
  (ARR): ambiência tensa para os biomas do jogo, pensada para packs de terror
  ([busca](https://api.modrinth.com/v2/search?query=ambient%20sounds&facets=%5B%5B%22versions:1.20.1%22%5D,%5B%22categories:fabric%22%5D,%5B%22project_type:mod%22%5D%5D&limit=25)).
- **Distant Thunders** (MIT, tem 1.20.1): atrasa o trovão pela velocidade do som e baixa o volume com a distância. Combinaria
  com os raios secos, mas não foi testado
  ([busca](https://api.modrinth.com/v2/search?query=sound%20physics&facets=%5B%5B%22project_type:mod%22%5D%5D&limit=15)).

## 5. (c) O vento e a ambiência sem repetição no nosso mod (PROPOSTA sobre os FATOS da seção 2)

### 5.1 Por que repete (FATO)
O fundo é um arquivo de 12 s tocado pelo laço automático do bioma. O arquivo é sorteado uma vez e o OpenAL o repete sem fim
(seção 1.1). As rajadas são só 3 arquivos, e o tremor só 2. Os guardados abrem com 2 arquivos e fecham com 1.

### 5.2 O desenho em camadas (PROPOSTA)
Um "motor do vento" no cliente da Atmosfera, rodando em `ClientTickEvents.END_CLIENT_TICK`. A linha
`setAmbientSound(VENTO)` sai de `BiomasAtmosfera.java:27-28`.

| camada | o que é | os arquivos | como toca | os canais |
|---|---|---|---|---|
| A. a cama | o ar grave e médio, contínuo | 16 a 24 segmentos de 20 a 40 s, estéreo, `stream: true`, com entrada e saída suaves (~25%) | um tocador; o próximo segmento entra ~4 s antes do fim do anterior, pelo **nosso** relógio e não pelo laço do jogo; o segmento é sorteado por peso, sem repetir os últimos 4 | 1, e 2 só durante o cruzamento |
| A'. a cama de dentro | a mesma cama, abafada | 2 a 4 laços longos, pré-filtrados (passa-baixa) | volume pela "exposição" (5.4) | 1 |
| B. o assobio | o tom do vento nas frestas | 3 a 4 laços com durações em segundos primos (ex.: 31, 37 e 43 s) | uma instância "tickable" com o tom e o volume mexidos a cada tique por um ruído suave no tempo do jogo: tom de 0,8 a 1,3 e volume de 0 a 0,4 | 1 |
| C. as rajadas | o sopro forte | 24 a 48 arquivos curtos, mono, estáticos | sorteio de Poisson, com a taxa pela intensidade; tom de 0,85 a 1,15 e volume de 0,4 a 1,0; **com posição**, a 8–20 blocos na direção do vento, e dentro de casa na abertura | estáticos |
| D. os detalhes do mundo | a chapa solta batendo, a corrente, a placa balançando, o vidro tilintando, o saco voando, a areia chiando | 6 a 12 por tipo | com posição, presos a blocos de verdade por perto (pela tag), raros e com espera por tipo | estáticos |

- **O princípio da cigarra:** camadas com durações em números primos só voltam a se alinhar no mínimo múltiplo comum
  (31·37·43 s ≈ 13,7 h). Com o tom e o volume mexidos por ruído, elas não se alinham nunca na prática. A técnica vem de Alex
  Walker (2011), citado por [Lea Verou](https://lea.verou.me/blog/2020/07/the-cicada-principle-revisited-with-css-variables/).
- **O pico de streaming fica em 4 canais** (A em cruzamento, A' e B), mais 1 da música, dentro do teto de 8 (seção 2).

### 5.3 Os sorteios
- **O arquivo:** é sorteado por peso no sounds.json. Um evento pode conter outro (`"type": "event"`), o que permite montar
  famílias. Exemplo: `vento.rajada` = 70% `media`, 20% `forte` e 10% `com_detrito`.
- **O tom e o volume:** o JSON só aceita constantes (seção 2). Há dois jeitos de variar:
  1. o código sorteia o tom e o volume no `playSound` ou na instância;
  2. o mesmo arquivo entra três vezes no JSON, com `pitch` 0,92, 1,0 e 1,08. O jogo faz assim: `block.packed_mud.step` tem
     `pitch` 0,95 e `volume` 0,3 fixos.
- **O começo:** o jogo não começa no meio do arquivo. Há três jeitos de contornar:
  1. **segmentos curtos sorteados**, como na camada A;
  2. **o laço manual** (`looping` com `delay ≥ 1`), que sorteia outro arquivo a cada volta (`SoundEngine.java:262-263`). Serve
     para a camada D, mas deixa um buraco de pelo menos um tique entre as voltas e vai saindo do tempo;
  3. **não recomendado:** um mixin no `Channel` (a fonte `source` é privada, `Channel.java:21`) para chamar `AL_SEC_OFFSET`.
- **O intervalo:** é sorteado em tiques (distribuição exponencial), nunca fixo.
- **A posição:** a rajada vem de um ponto sorteado do lado do vento. Com o SPR, a direção, a oclusão e o eco saem de graça.

### 5.4 Dentro e fora
- **A "exposição"** é um número de 0 a 1, suavizado em ~1 s:
  - vale 1 ao ar livre (`canSeeSky` nos olhos, `Ceu.java:93`);
  - dentro de casa, cai com a distância até a abertura (`Ceu.java:136-145`) e com o número de direções, das 16, que acham céu;
  - vale 0 além de 24 blocos (`Ceu.java:49`).
- **O abafado sai do gerador.** A camada A' é pré-filtrada no gerador (passa-baixa de ~500 a 800 Hz, mais grave). O motor
  troca A por A' pelo volume, seguindo a exposição: fora fica 100/0, na porta ~50/50, numa sala funda 0/30.
- **As rajadas tocam na abertura** quando o jogador está dentro, e o SPR faz o abafado e o eco certos.
- **Por que não filtrar em tempo real:** o OpenAL EFX existe (o SPR usa), mas filtrar a nossa fonte pediria um mixin no
  `Channel` e brigaria com os filtros do próprio SPR. Fica como plano B.

### 5.5 A altura, o bioma, a hora e a tempestade
- **A altura:** a intensidade é multiplicada por (1 + 0,5·altura acima do chão/32), com um teto; no alto de um prédio da
  metrópole há mais vento. Abaixo do chão, sem céu em 24 blocos, o vento some e entra o humor (5.9).
- **O bioma**, pela tag `vento` (os 4 não vulcânicos): uma paleta por bioma.

  | bioma | a paleta |
  |---|---|
  | deserto | areia chiando |
  | ermo | pedra e assobio |
  | floresta morta | galhos secos (rangido: é orgânico, ver a 5.8) |
  | leito seco | poeira |
  | vulcânico | mantém o laço do basalto |
- **A tempestade** (a areia e a poeira do `Ceu`): sobe a intensidade e a taxa das rajadas. As rajadas de hoje viram uma
  família da camada C.
- **A noite** (pergunta ao dono): o vento mais grave e mais "vazio". O vento **cai** de 6 a 10 dB em ~2 s quando a criatura
  chega perto, para o silêncio antes do susto. O sinal vem do mod da criatura, que é outra frente.

### 5.6 Um sounds.json de exemplo (PROPOSTA)
```json
{
  "ambient.vento.cama": {"sounds": [
    {"name": "devilsden_atmosfera:vento/cama_01", "stream": true, "weight": 3},
    {"name": "devilsden_atmosfera:vento/cama_02", "stream": true, "weight": 3},
    {"name": "devilsden_atmosfera:vento/cama_03", "stream": true, "weight": 2, "volume": 0.8}
  ]},
  "vento.rajada": {"subtitle": "subtitles.devilsden_atmosfera.rajada", "sounds": [
    {"name": "devilsden_atmosfera:vento/rajada_01", "weight": 4},
    {"name": "devilsden_atmosfera:vento/rajada_01", "weight": 2, "pitch": 0.9},
    {"name": "devilsden_atmosfera:vento/rajada_02", "weight": 4, "attenuation_distance": 32},
    {"name": "devilsden_atmosfera:vento.rajada.forte", "type": "event", "weight": 1}
  ]}
}
```
- A cama leva o prefixo `ambient.`, para o SPR ignorá-la. A rajada não leva, porque toca com posição e deve ganhar o abafado e
  o eco do SPR.
- O arquivo `vento/rajada_01` fica em `assets/devilsden_atmosfera/sounds/vento/rajada_01.ogg`.

### 5.7 O orçamento
- **Os canais:** o streaming tem no máximo 8 (`Library.java:89`). A música usa 1, e o motor usa 3 a 4 no pico. Se faltar
  canal, o som não toca e só há aviso no ambiente de desenvolvimento.
- **O espaço**, a 3,3 KB/s (o nosso vento mono, q4, medido), com o estéreo estimado em ~2×:

  | o quê | a conta | o tamanho |
  |---|---|---|
  | 24 segmentos de 30 s, estéreo | 24 × 30 × 6,6 KB | ≈ 4,8 MB |
  | 48 rajadas de 3 s, mono | | ≈ 0,7 MB |
  | tudo da Alpha | | < 10 MB |

  Para comparar: o mod dos carros sozinho tem 31,7 MB (`docs/curseforge/01-o-pacote.md`).
- **A memória:** o som estático é decodificado inteiro e fica guardado. Por isso, o arquivo longo vai sempre em streaming.
- **A CPU:** são poucas contas por tique. A varredura de blocos da camada D roda uma vez por segundo, limitada (ex.: 256
  posições sorteadas), como o AmbientSounds faz a cada 40 tiques.

### 5.8 A síntese (numpy) e o limite dela
- **O que já existe:** o `lab/gera_sons.py` faz o vento, a rajada e o tremor por ruído filtrado: ruído marrom, faixas, curvas
  lentas, mono, com o ffmpeg em libvorbis q4 e semente fixa (`lab/gera_sons.py:39-108, 137-138`). O vento por código foi
  aprovado no Reel 01.
- **Para variar:**
  - a mesma receita, com sementes diferentes;
  - as gêmeas "de dentro" com passa-baixa;
  - o estéreo, com dois ruídos sob a mesma envoltória;
  - as durações em números primos;
  - o volume igualado pela loudness (LUFS) em vez do pico, para os segmentos não pularem de volume.
- **O limite** (a lição `docs/aprendizados/o-som-organico-nao-sai-do-codigo.md`, FORTE): o rangido, a dobradiça, a voz, a
  respiração e o metal que range soam falsos quando saem de código. A parte "orgânica" da camada D (a chapa rangendo, a placa
  balançando) e o abrir e fechar dos móveis vêm de gravação CC0 ou do ElevenLabs, no plano pago (seção 6).

### 5.9 O humor das ruínas e a música
- **O humor:** hoje, no escuro das salas, toca o `ambient.cave` do jogo. PROPOSTA: um humor nosso de ruína, com estalos da
  estrutura, entulho caindo longe, gotas e vento distante pela fresta. Usa a mesma mecânica do jogo (`setMoodSound`, sem
  código).
- **A música:** hoje é a do jogo (`Minecraft.java:2447`). Pergunta ao dono: silêncio (uma `Music` com `SoundEvents.EMPTY`),
  música própria de terror, ou manter a do jogo.

## 6. (d) As fontes legais para um pack que pode virar comercial
| fonte | licença | uso comercial | crédito | risco | onde ler |
|---|---|---|---|---|---|
| síntese nossa (numpy) | nossa | sim | não | nenhum | `lab/gera_sons.py` |
| freesound, filtro CC0 | CC0 1.0 | sim ("pode fazer quase tudo"; só não pode dizer que é o autor) | não | baixo: conferir a licença de cada som e guardar a página | [FAQ](https://freesound.org/help/faq/), [filtro CC0](https://freesound.org/search/?q=wind&f=license%3A%22Creative+Commons+0%22) (10.549 sons para "wind" em 19/11/2026), [CC0](https://creativecommons.org/publicdomain/zero/1.0/) |
| freesound CC BY 4.0 | atribuição | sim | **sim**, por som (título, autor, link e licença) | médio: a lista de créditos tem de viajar com o pack | [FAQ](https://freesound.org/help/faq/) |
| freesound CC BY-NC e Sampling+ (legado) | não comercial | **não** | — | proibido para nós | idem |
| OpenGameArt | por asset (CC0, CC-BY, CC-BY-SA, GPL, OGA-BY) | CC0 sim; CC-BY-SA e GPL pedem abrir o projeto | CC0 não | médio: conferir asset a asset; o FAQ não abriu (HTTP 403) | [discussão do FAQ](https://lpc.opengameart.org/node/51649) |
| Sonniss #GameAudioGDC, licença v2.0 (vale desde 27/08/2026) | própria, "worldwide, non-exclusive, royalty-free" | sim, até vender o projeto, em projetos sem limite de número | não | **médio** (ver abaixo) | [licença](https://sonniss.com/gdc-bundle-license/), [arquivo](https://sonniss.com/gameaudiogdc/), [GDC 2026](https://gdc.sonniss.com/) |
| ElevenLabs, plano pago | os termos atualizados em 09/10/2026 | sim (§1(c)); "você retém os direitos" sobre o que gera (§4(c)(ii)) | não | baixo | [termos](https://elevenlabs.io/terms-of-use) |
| ElevenLabs, plano gratuito | os mesmos termos | **não**: "only for non-commercial purposes" (§1(c)) | — | alto | idem; a [página de efeitos](https://elevenlabs.io/sound-effects/commercial) fala em "royalty free" com crédito para o gratuito, e conflita com os termos |
| BBC Sound Effects | RemArc | **não** (só uso pessoal, educacional e de pesquisa) | — | proibido | [TechRadar](https://www.techradar.com/news/the-bbc-is-letting-you-download-more-than-16000-free-sound-effect-samples) (fonte secundária) |
| os sons do jogo | Mojang | só por referência (o id do evento) | — | copiar o .ogg do jogo é proibido (a regra do projeto) | `lab/gera_sons.py:2-6`; a memória arte-texturas-e-modelos |

- **O Sonniss em detalhe.** A licença proíbe distribuir os sons "como efeitos sonoros", modificados ou não, inclusive em
  "asset packs", "project templates" e "SDKs", e proíbe treinar IA. Ela não fala de arquivos que se extraem de um jogo, e o
  .ogg sai do jar com qualquer descompactador. PROPOSTA: usar só material retrabalhado e misturado (a cama, as rajadas
  compostas), nunca o arquivo cru, e anotar a procedência.
- **O ElevenLabs em detalhe.** A memória narracao-pelo-elevenlabs registra que o dono usa o plano gratuito, sem licença
  comercial (conferido em 18/10/2026). Os termos de hoje confirmam isso. Tudo o que for para dentro do jar precisa ser gerado
  com o plano pago. A página da central de ajuda que fala do conteúdo gerado no período pago recusou a leitura (HTTP 403), e a
  regra "o que foi gerado no pago continua comercial depois de cancelar" ficou **não confirmada** no texto oficial.
- **PROPOSTA de procedência:** um arquivo de créditos dos sons junto do mod. Cada .ogg tem uma linha com a origem (a síntese,
  o freesound, o Sonniss, o ElevenLabs), o autor, a URL, a licença, a data e o que foi feito com ele. O CC-BY só entra com a
  linha de crédito.

## 7. (e) O SoundType no 1.20.1

### 7.1 A lista completa (FATO: `python lab/fonte_mc.py SoundType`, 103 constantes em `SoundType.java:7-635`)
- **Os do pedido**, com a linha: WOOD 8, GRAVEL 11, STONE 26, **METAL 29 (tom 1,5)**, GLASS 32, WOOL 35, SAND 38,
  **ANVIL 56 (volume 0,3)**, LANTERN 125, NETHERITE_BLOCK 206, CHAIN 227, COPPER 320, DEEPSLATE 455, MUD 509, PACKED_MUD 515,
  BAMBOO_WOOD 545, NETHER_WOOD 554, CHERRY_WOOD 563, DECORATED_POT 626 e DECORATED_POT_CRACKED 635.
- **Os outros:**
  - da natureza e das plantas: EMPTY 7, GRASS 14, LILY_PAD 17, SNOW 41, POWDER_SNOW 44, WET_GRASS 77, CORAL_BLOCK 80,
    BAMBOO 89, BAMBOO_SAPLING 92, SWEET_BERRY_BUSH 110, CROP 113, HARD_CROP 116, VINE 119;
  - dos objetos: LADDER 53, SLIME_BLOCK 59, HONEY_BLOCK 68, SCAFFOLDING 101, CANDLE 248, HANGING_SIGN 518,
    NETHER_WOOD_HANGING_SIGN 527, BAMBOO_WOOD_HANGING_SIGN 536, CHERRY_WOOD_HANGING_SIGN 590, CHISELED_BOOKSHELF 599;
  - do Nether: NETHER_WART 122, STEM 128, NYLIUM 131, FUNGUS 134, ROOTS 137, SHROOMLIGHT 140, WEEPING_VINES 149,
    **TWISTING_VINES 158 (tom 0,5)**, SOUL_SAND 167, SOUL_SOIL 170, BASALT 173, WART_BLOCK 176, NETHERRACK 179,
    NETHER_BRICKS 182, NETHER_SPROUTS 191, NETHER_ORE 200, BONE_BLOCK 203, ANCIENT_DEBRIS 215, LODESTONE 224,
    NETHER_GOLD_ORE 230, GILDED_BLACKSTONE 239;
  - das cavernas: AMETHYST 251, AMETHYST_CLUSTER 260, SMALL_AMETHYST_BUD 269, MEDIUM_AMETHYST_BUD 278,
    LARGE_AMETHYST_BUD 287, TUFF 296, CALCITE 299, DRIPSTONE_BLOCK 302, POINTED_DRIPSTONE 311, CAVE_VINES 323,
    SPORE_BLOSSOM 326, AZALEA 335, FLOWERING_AZALEA 338, MOSS_CARPET 347, PINK_PETALS 356, MOSS 365, BIG_DRIPLEAF 368,
    SMALL_DRIPLEAF 377, ROOTED_DIRT 386, HANGING_ROOTS 395, AZALEA_LEAVES 404, SCULK_SENSOR 413, SCULK_CATALYST 422,
    SCULK 431, SCULK_VEIN 440, SCULK_SHRIEKER 443, GLOW_LICHEN 452, DEEPSLATE_BRICKS 458, DEEPSLATE_TILES 467,
    POLISHED_DEEPSLATE 476;
  - dos pântanos: FROGLIGHT 485, FROGSPAWN 488, MANGROVE_ROOTS 491, MUDDY_MANGROVE_ROOTS 500, MUD_BRICKS 512;
  - da cerejeira e da arqueologia: CHERRY_SAPLING 572, CHERRY_LEAVES 581, SUSPICIOUS_SAND 608, SUSPICIOUS_GRAVEL 617.
- **Só três fogem do volume 1,0 e do tom 1,0:** METAL (tom 1,5), ANVIL (volume 0,3) e TWISTING_VINES (tom 0,5).
- O que não está na lista não existe no 1.20.1.
- O MCP mcmodding confirma, para o 1.20.1, o construtor `(volume, pitch, breakSound, stepSound, placeSound, hitSound,
  fallSound)` (`SoundType.java:652-660`).

### 7.2 Como o jogo usa o SoundType (FATO)
| o momento | o volume | o tom | onde |
|---|---|---|---|
| o passo | v·0,15 | p | `Entity.java:1042-1045` |
| o passo abafado (tapete ou neve por cima; tags `inside_step_sound_blocks` e `combination_step_sound_blocks`) | v·0,05 | p·0,8 | `Entity.java:1025-1040` |
| quebrar | (v+1)/2 | p·0,8 | `LevelRenderer.java:2893` |
| pôr | (v+1)/2 | p·0,8 | `BlockItem.java:93` |
| bater (minerando) | (v+1)/8 | p·0,5 | `MultiPlayerGameMode.java:231-232` |

- O SoundType não sorteia o tom. A variedade vem dos arquivos de cada evento: 6 no passo de pedra e no de madeira, 4 no de
  lã, e assim por diante.
- **O som pode mudar por estado.** `Block.getSoundType(BlockState)` pode ser sobrescrito (`Block.java:461-463`), e o jogo faz
  isso no vaso decorado: o vaso rachado soa DECORATED_POT_CRACKED (`DecoratedPotBlock.java:121-124`). Isso serve para os
  nossos móveis com variante (`BlocoMovelComVariante`): a variante de vidro soa vidro.

### 7.3 O "metal" do jogo é a pedra aguda (FATO, medido no sounds.json do 1.20.1)
| evento | os arquivos |
|---|---|
| `block.metal.step` e `block.metal.hit` | os 6 de `step/stone`, **os mesmos do STONE** |
| `block.metal.break` e `block.metal.place` | os 4 de `dig/stone` |
| `block.glass.step` e `block.anvil.step` | os 6 de `step/stone` (a quebra do vidro tem 3 arquivos de `random/glass`) |
| `block.copper.step` | 6 arquivos próprios, de metal |
| `block.netherite_block.step` | 6 arquivos próprios, de metal (a quebra tem 8) |
| `block.chain.step` | 6 arquivos próprios |
| `block.lantern.step` | 6 arquivos (os da quebra da lanterna) |
| `block.wood.step` / `wool` / `gravel` / `sand` | 6 / 4 / 4 / 5 |
| `deepslate` / `bamboo_wood` / `cherry_wood` / `nether_wood` / `decorated_pot` | 6 / 6 / 6 / 5 / 5 |
| `mud` / `packed_mud` | 6, com volume 0,5 / 6, com tom 0,95 e volume 0,3 |

O METAL (`SoundType.java:29-30`) é a pedra tocada com tom 1,5, e é por isso que o "metal" da decoração não soa metal. O metal
gravado de verdade está no COPPER, no NETHERITE_BLOCK, no CHAIN e no LANTERN.

### 7.4 Um SoundType nosso (PROPOSTA de código)
```java
// No núcleo, de quem todos os mods dependem: primeiro os eventos, depois os tipos.
public final class SonsDosMateriais {
	private static SoundEvent ev(String nome) {
		ResourceLocation id = DevilsDenNucleo.id(nome);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static final SoundType PLASTICO = new SoundType(1.0F, 1.0F,
			ev("material.plastico.quebrar"), ev("material.plastico.passo"), ev("material.plastico.por"),
			ev("material.plastico.bater"), ev("material.plastico.cair"));

	/** Chamado no início do núcleo: carrega a classe (os registros), como o SonsAtmosfera.iniciar(). */
	public static void iniciar() {
	}
}
```
- O sounds.json do núcleo liga cada evento aos arquivos, com várias variantes por evento (6 ou mais no passo).
- Os eventos se registram antes dos blocos, que guardam a referência no `Properties.sound(...)`.
- **Sem arquivo novo:** um SoundType com os eventos do jogo e outro tom ou volume. Exemplo: a chapa grossa com os eventos do
  NETHERITE_BLOCK e tom 0,9.
- **Mais barato ainda:** o abrir e fechar por material com eventos do jogo que já existem no 1.20.1 (FATO, `SoundEvents.java`
  e as contagens no sounds.json):

  | móvel | evento | variantes |
  |---|---|---|
  | metal | `IRON_DOOR_OPEN` (672) e `IRON_TRAPDOOR_OPEN` (680) | 4 cada |
  | madeira | `WOODEN_TRAPDOOR_OPEN` (1435) | 5 |
  | bolsa, mala, mochila | `BUNDLE_INSERT` (201) e `BUNDLE_REMOVE_ONE` (202) | 9 cada |
  | bolsa de tecido | `ARMOR_EQUIP_LEATHER` (71) | 6 |
  | estante | `CHISELED_BOOKSHELF_INSERT` (289) e `_PICKUP` (292) | 12 e 9 |
  | móvel trancado | `CHEST_LOCKED` (279) | 2 |

### 7.5 A tabela PROPOSTA de material e som
A decisão é do dono. O gerador `lab/gera_decoracao.py` ganharia um campo `material` no lugar do sim/não de madeira, e esse
campo **não** deve mexer na ferramenta nem na dureza, que hoje vêm amarradas à madeira (`BlocosDaDecoracao.java:30-31, 39-40`).

| material | exemplos nossos | agora (som do jogo) | depois (som nosso) | refletividade no SPR |
|---|---|---|---|---|
| aço pesado | armário de aço, armário de armas, fogão industrial, cofre | NETHERITE_BLOCK | — | 1,5 (o padrão) |
| chapa e lata | carroceria, lixeira de poste, gôndola, latinha | COPPER | a chapa amassada nossa | 1,25 |
| grade e corrente | grade e porta de cela | CHAIN | — | oclusão 0 |
| metal miúdo | castiçal, suporte de soro, capacetes no gancho | LANTERN | — | 0,5 |
| madeira | mesas, cadeiras, armários, bancos | WOOD | — | 0,4 |
| madeira leve | caixotes, engradados, compensado | BAMBOO_WOOD | — | 0,5 |
| madeira velha e oca | banco de igreja, assoalho | NETHER_WOOD | — | 0,5 |
| tecido e estofado | sofá, poltrona, camas, colchão, cortina, roupas | WOOL | — | 0,1 |
| cerâmica e louça | privada, pia, vaso, cacos de louça | DECORATED_POT / DECORATED_POT_CRACKED | — | 0,5 → a tag 1,0 |
| vidro | box, balcão de vidro, garrafas, espelho | GLASS | — | 0,75 |
| plástico | cadeira de plástico, garrafa PET, manequim, carcaça de TV | (nada no jogo; não ouvido: BAMBOO_WOOD com tom 1,2) | o PLASTICO nosso | a tag 0,4 |
| papel e papelão | papelada, jornal, livros, caixa de papelão | (nada no jogo) | o PAPEL nosso (é ruído: talvez saia de código; não confirmado) | a tag 0,2 |
| borracha | pneus | (nada no jogo) | a BORRACHA nossa | a tag 0,15 |
| entulho e concreto | entulho solto, concreto, tijolo | GRAVEL / STONE / TUFF | — | 0,3 / 1,5 / 1,5 |
| saco e sacola plástica | sacos de lixo, sacolas | WOOL, por enquanto | o SACO nosso (orgânico: ElevenLabs ou CC0) | a tag 0,1 |

- **Efeito colateral bom:** o SPR (3.4) e o Presence Footsteps (4.2) leem o SoundType. Com o som certo, o eco e os passos ricos
  melhoram sozinhos.
- **Efeito colateral a vigiar:** a contagem dos testes da decoração (o `BlocosDaDecoracaoTest` confere os arquivos de cada
  móvel). Um teste novo PROPOSTO: todo móvel tem material, e nenhum "metal" tem nome de vidro, louça, plástico ou pneu.

## 8. PROPOSTA: a ordem do trabalho
| # | o quê | tamanho | depende de |
|---|---|---|---|
| S1 | O SPR no manifest, com o preset em `overrides/config/` (3.9); a medida de FPS (3.6); o dono ouve os 3 presets | P | a instância própria; nada mais |
| S2 | Os materiais: o campo `material` no gerador da decoração; os SoundTypes do jogo (tabela 7.5); o `getSoundType(BlockState)` por variante; os carros e as ruínas; as tags `devilsden_nucleo:som/*`; as linhas por tag no SPR; os testes | M | S1, para ouvir o eco junto |
| S3 | O motor do vento: o gerador numpy (as camadas A, A', B e C, as durações primas, as gêmeas de dentro), o cliente (`ClientTickEvents`), a exposição (o `Ceu`), a altura, o bioma e a tempestade; sai o `setAmbientSound`; testes JUnit da parte pura (o sorteio sem repetir, a exposição, o Poisson); o dono ouve no jogo | M a G | nada; o sinal "criatura perto" vem da frente da criatura |
| S4 | O abrir e fechar por material: já com os eventos do jogo (7.4); depois os orgânicos novos (rangido, geladeira, zíper) pelo ElevenLabs pago ou CC0 | P + M | a frente do loot (o `GuardadoBlockEntity`) |
| S5 | O humor das ruínas (`setMoodSound`) e a música | P | a resposta do dono |
| S6 | Opcional: o Presence Footsteps (o blockmap por tag, a criatura em `NONE`) | P | S2; o teste com a criatura |

## 9. Perguntas ao dono
1. **A música:** hoje toca a música calma do Minecraft no ermo. Fica o silêncio, entra uma música própria de terror, ou fica
   como está?
2. **A força do eco:** qual dos três presets, "sutil", "padrão" ou "catedral", depois de ouvir no jogo?
3. **O plano do ElevenLabs:** pode assinar um plano pago (o mais barato) para os sons orgânicos (os rangidos, o abrir dos
   móveis, a criatura)? Pelos termos, o que se gera no gratuito não pode ir para uma versão comercial.
4. **O AmbientSounds e o Presence Footsteps:** aceita deixar o primeiro fora (traria pássaros, 53 MB e uma licença confusa) e
   o segundo como opcional, depois de testado com a criatura?
5. **O vento e o terror:** o vento cai até o silêncio quando a criatura chega perto? E muda de cara à noite?
6. **O material dos móveis:** o sofá, as camas e as cortinas passam a soar tecido; a privada e a pia, louça; os pneus,
   borracha. Concorda com a tabela 7.5, ou quer ajustar algum?

## 10. Riscos
- **O SPR mais novo para o 1.20.1 (1.5.1) é marcado "alpha".** O último "beta" é o 1.4.10. O teste no jogo decide qual entra.
- **No Linux com JACK, o JVM cai com o SPR** (#143, "wontfix"). O contorno é `ALSOFT_DRIVERS=pulse`: avisar na página da
  CurseForge.
- **Sem ajuste, as rajadas ganham o eco da sala dentro de casa** (3.5).
- **O custo do SPR nas metrópoles densas não foi medido** (3.6).
- **O Presence Footsteps troca o passo da criatura por padrão.** A saída por `NONE` não foi testada.
- **O AmbientSounds traz pássaros no motor padrão.** Se ele entrar por engano, quebra a lore.
- **As licenças divergem** entre os sites: o AmbientSounds e o CreativeCore (LGPL-3.0 ou LGPLv2.1) e o Presence Footsteps
  (PolyForm Shield ou MIT). Ler o arquivo LICENSE do jar antes de publicar.
- **O streaming tem um teto de 8 canais.** A música, os nossos fundos e qualquer mod de ambiência dividem esse teto, e o canal
  que falta só deixa o som mudo.
- **O Sonniss proíbe distribuir os sons "como efeitos" ou em asset packs, e o jar abre como zip.** Usar só material retrabalhado
  e anotar a procedência.
- **O ElevenLabs no plano gratuito não tem uso comercial** (os termos de 09/10/2026).
- **Mudar o material sem querer pode mudar a ferramenta e a dureza,** que hoje estão amarradas à madeira (7.5).
- **O canal esgotado e o som que falta não dão erro no jogo publicado:** a medida se faz pela F3 e pelo log de desenvolvimento.
- **Achado de passagem, fora desta frente:** o artigo da CurseForge (03/02/2026) pede que os mods em `overrides/mods` tenham
  licença MIT/GPL ou equivalente e estejam na lista aprovada. Os nossos 6 mods vão hoje em `overrides`, como ARR. O
  `docs/curseforge/01-o-pacote.md` já registra o risco de a moderação pedir projetos à parte.

## 11. As fontes
- **O código** (o 1.20.1 e o Fabric API 0.92.12, por `python lab/fonte_mc.py`): `SoundType`, `Block`, `DecoratedPotBlock`,
  `Entity`, `LevelRenderer`, `BlockItem`, `MultiPlayerGameMode`, `SoundEventRegistrationSerializer`, `WeighedSoundEvents`,
  `AbstractSoundInstance`, `AbstractTickableSoundInstance`, `SimpleSoundInstance`, `SoundInstance`, `SoundEngine`, `Library`,
  `Channel`, `BiomeAmbientSoundsHandler`, `SoundEvent`, `SoundEvents`, `SoundManager`, `SoundSource`, `Minecraft` e
  `BiomeModificationContext`. O MCP mcmodding confirmou o construtor do `SoundType` para o 1.20.1.
- **As medidas desta sessão:**
  - o sounds.json e o índice `1.20.1-5.json` do cache do Loom, em `C:\Users\pedro\.gradle\caches\fabric-loom\assets`;
  - os cabeçalhos dos OGG (os nossos e os do jogo);
  - a contagem dos 282 móveis no enum `Mobilia`.
- **O projeto:**
  - os mods: `mods/atmosfera` (sounds.json, `SonsAtmosfera`, `BiomasAtmosfera`, `Ceu`), `mods/decoracao`
    (`BlocosDaDecoracao`, `Mobilia`, `GuardadoBlockEntity`), `mods/carros` (`BlocosCarros`) e os biomas de `mods/terra`;
  - os scripts: `lab/gera_sons.py` e `lab/monta_modpack.py`;
  - os documentos: `docs/arquitetura/07-a-atmosfera.md`, `docs/curseforge/01-o-pacote.md` e
    `docs/aprendizados/o-som-organico-nao-sai-do-codigo.md`;
  - as memórias: narracao-pelo-elevenlabs, arte-texturas-e-modelos e sem-mobs-comuns.
- **A web:** as URLs citadas em cada seção, lidas em 19/11/2026.
