# Onde a criatura da noite se encaixa: os spawns cortados, a noite, o dormir, os registros, os testes e as fotos

atualizado: 19/11/2026
cobre: a infraestrutura do servidor e do mundo onde as criaturas do vírus noturno vão entrar: como os mobs do jogo são cortados e a prova de zero entidades; o dia, a noite, a luz do mundo gerado e a Atmosfera; o dormir e o renascimento; os registros (entidade, desenhista, pontos de entrada) e o grafo dos mods; os testes; as ferramentas do mod dev para foto e vídeo de noite; onde mora o mod novo; onde as criaturas se escondem e onde o jogador nasce

> Relatório da frota de planejamento da Alpha jogável (19/11/2026), só leitura. O pedido: `docs/design/03-alpha-jogavel.md`.
> **FATO** = lido no código, medido ou citado; **PROPOSTA** = do agente, para o plano e o dono decidirem.
> O código do jogo foi lido no 1.20.1 pelo `python lab/fonte_mc.py` (as citações `net/minecraft/...` são dele; as `net/fabricmc/...`,
> da Fabric API 0.92.12 do mesmo cache, já em Mojmap). Os nomes conferidos pelo MCP mcmodding com `minecraft_version` 1.20.1. As contas
> de horário e de distância são minhas (scripts no rascunho da sessão), refeitas da fórmula do jogo; estão marcadas como conta.

## 0. O essencial

1. **Nenhum mod registra entidade hoje** (nenhum `EntityType`, `FabricEntityTypeBuilder` ou registro em `Registries.ENTITY_TYPE`). A
   criatura será a primeira entidade do projeto. O que existe de desenho fora dos blocos são 3 desenhistas de bloco-entidade (o carro, a
   cancela, os fios).
2. **Os mobs do jogo estão cortados em dois lugares**: as listas de spawn dos 5 biomas vazias (o JSON gerado pelo `lab/gera_terra.py`) e
   o `SemMobsComunsMixin`, que cancela os 5 geradores de fora do bioma (phantom, patrulha, gato, cerco, mercador). O motor de nascer do
   jogo continua ligado e acharia a criatura no minuto em que ela entrasse numa lista de bioma.
3. **A prova de zero entidades não é teste automático**: é a contagem `mobs_na_area` do `/dd mapa` (zero nas rodadas de 03 e 04/10/2026)
   e o `no_mundo` da queda na metrópole (zero em 15/10/2026). Ninguém mediu entidades num mundo com a decoração inteira.
4. **Nenhum mod mexe no tempo**: o dia tem 24.000 ticks (20 min). Pela fórmula do jogo, com tempo limpo, a noite (`isDay()` falso) vai de
   ≈12.541 a ≈23.459: **≈9 min 6 s** por ciclo; o escuro cheio (luz do céu 4), de ≈13.670 a ≈22.330. A primeira noite de um mundo novo
   chega **≈10 min 27 s** depois de nascer.
5. **A trovoada do jogo deixa `isDay()` falso o dia inteiro, no mundo inteiro** (a chuva e o trovão são do mundo, não do bioma). Uma
   criatura que use o `isNight()` do jogo sairia ao meio-dia no Deserto Queimado ensolarado, durante uma trovoada que só chove na Floresta
   Morta e no Leito Seco.
6. **As cidades, as vilas, as rodovias e o metrô não têm nenhuma luz de bloco**: as luminárias, o holofote, a luz de pista e a luminária
   do metrô são apagadas por regra ("não há energia"). A luz do mundo gerado é do vulcânico, dos lagos de lava e de magma raros do Ermo, das
   poças radioativas da Floresta Morta e, debaixo da terra, da lava e do líquen. À noite, a cidade fica só com a luz do céu (4); o metrô, sem
   nada.
7. **Nenhuma cama do jogo é gerada**, e as camas da decoração são só blocos (sem `use`). Mas o jogador consegue FAZER a cama do jogo
   (a linha e a lã do loot, as tábuas mortas) e hoje dormiria e pularia a noite. E a cama marca o ponto de renascimento **antes** de olhar a
   hora: bloquear só o sono não bloqueia o ponto.
8. **Os testes do projeto não carregam o jogo** (lógica pura, sem `Bootstrap`). O GameTest da Fabric API existe no 0.92.12 (servidor sem
   janela) e nunca foi usado. A IA de verdade só se prova no GameTest ou na rodada do jogo.
9. **O mod dev não grava vídeo**: só fotos paradas (no máximo ~3 por segundo). Foto de noite já foi feita (o fogo verde, 03/10/2026); a de
   dentro pede a visão noturna, que "clareia tudo por igual". A câmera é o jogador, e no criativo ou no espectador ele nunca é alvo.
10. **O lugar do mod novo**: `mods/criaturas` (`devilsden_criaturas`, PROPOSTA), dependendo só do núcleo e da Terra. Entrar no pack mexe
    em 9 lugares (seção 7), dois deles listas fixas no código, que o Gradle não avisa (o `SaisTest.MODS` e o `lab/monta_modpack.py`).
11. **Os esconderijos já existem**: o metrô sem luz (38,3% das metrópoles), os miolos escuros dos prédios (o hangar, o galpão, o cômodo
    sem janela), as cavernas do ruído e dos cavadores em todos os biomas e as ravinas 5× do Leito Seco. A Floresta Morta não dá sombra (as
    árvores não têm folha).
12. **A criatura do Trailer 3** (`lab/video/criatura.py`) já é "em blocos", na escala de pixel do jogador, com os ossos medidos e as ações
    que o jogo vai pedir: rastejar, andar no teto, sair da terra, o bote e recuar da luz.

## 1. Como os mobs do jogo são cortados hoje

### 1.1 FATO: os canais por onde um mob nasce no 1.20.1, e o estado de cada um

| canal do jogo | como está no Devils Den | onde (código) | a criatura nova cruzaria? |
|---|---|---|---|
| o nascer natural pela lista do bioma (`ServerChunkCache.tickChunks` → `NaturalSpawner.spawnForChunk`, `net/minecraft/server/level/ServerChunkCache.java:383-390`) | as 8 categorias vazias e o `spawn_costs` vazio nos 5 biomas; o motor roda (o `doMobSpawning` do jogo é ligado por padrão, `net/minecraft/world/level/GameRules.java:41-42`) e acha a lista vazia | `lab/gera_terra.py:244-245` (o `SEM_MOBS`) e `:266`; o JSON gerado: `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/leito_seco.json:17-27` (e os outros 4) | sim, se alguém a puser na lista: `BiomeModifications.addSpawn` (`net/fabricmc/fabric/api/biome/v1/BiomeModifications.java:68`) acrescenta sem mexer no JSON |
| os animais da geração do chunk | `disable_mob_generation` falso, mas a categoria `creature` vazia: nada | `mods/terra/src/main/resources/data/devilsden_terra/worldgen/noise_settings/ermo.json:9` | não |
| as estruturas do jogo (o spawner da masmorra, as aldeias, as minas) | o `monster_room*` ficou fora das features; nenhum dos 5 biomas está numa tag `has_structure/*` (nenhum mod nosso escreve `data/minecraft/tags/worldgen/biome/`) | `lab/gera_terra.py:241-242` | não |
| os 5 geradores de fora do bioma (`MinecraftServer.java:341-343`: phantom, patrulha, gato, cerco à vila, mercador ambulante) | o `tick` de todos devolve 0 quando o mundo é do Devils Den | `mods/terra/src/main/java/com/devilsden/terra/mixin/SemMobsComunsMixin.java:25-31`; o teste do mundo é o gerador de ruído com o terreno `devilsden_terra:ermo` (`mods/terra/src/main/java/com/devilsden/terra/DevilsDenTerra.java:63-65`) | não: o mixin só toca nessas 5 classes |
| o Nether e o End | o Nether desligado (nenhum portal acende); o End é o do jogo, sem fortaleza, sem caminho até ele | `docs/arquitetura/06-o-chao-do-mundo.md:21-25` | não |
| o raio natural na trovoada (`ServerLevel.tickChunk`, `net/minecraft/server/level/ServerLevel.java:444-458`: 1 raio em 100.000 por chunk por tique; com o `doMobSpawning` e o sorteio da dificuldade, o cavalo-esqueleto ARMADILHA, que vira 4 esqueletos montados com o jogador a 10 blocos) | ⚑ ACRESCENTADO em 21/11/2026 (a revisão independente da Alpha achou o canal que esta tabela não tinha): chove na Floresta Morta e no Leito Seco (a tag chuva_acida), e o `doMobSpawning` fica ligado (o diretor da noite precisa dele); desde o conserto, a leitura do `doMobSpawning` desse ponto dá falso no mundo Devils Den, e o raio cai sem armadilha | `mods/terra/src/main/java/com/devilsden/terra/mixin/SemArmadilhaDoRaioMixin.java`; a prova: o roteiro `alpha-aa-v0` (o `/dd criatura trovoada`) | não |
| os outros canais de mob do jogo, conferidos em 21/11/2026 | sem caminho no mundo Devils Den: o silverfish das pedras infestadas e as colmeias (nenhuma feature `ore_infested` nem árvore do jogo nos 5 biomas, só lava, líquen, cavernas e arbusto seco); o Warden (sem sculk); as invasões (sem saqueador); os ovos, as pérolas (o endermite), os ovos de mob e os baldes com bicho (nenhum em tabela de loot); os golens e o Wither de quem constrói: o de neve e o Wither não têm material aqui (sem neve, e a areia das almas é do Nether desligado); o de ferro só por construção deliberada (a abóbora das sementes do loot, entalhada com tesoura, e 36 lingotes das pepitas de fundir o equipamento do loot): é ação do jogador, como o `/summon`, e fica | o grep dos JSON de `mods/*/src/main/resources` e dos `.java` (21/11/2026) | não |

- **FATO:** num mundo que não é o do Devils Den (o plano do GameTest, um mundo comum), o mixin não age e os mobs do jogo voltam: o
  `ehMundoDevilsDen` é a chave de tudo (`DevilsDenTerra.java:63-65`).
- **FATO:** o sono sem cama não traz o phantom de volta: o `PhantomSpawner` (o da insônia) é um dos 5 cancelados.

### 1.2 FATO: o que prova o zero hoje

- **Nenhum teste JUnit confere entidade.** O grep em todos os `src/test` não acha `mobs`, `spawners` nem `entidades`.
- **A contagem do mapa:** o `/dd mapa` junta as entidades da área sem os jogadores (`mods/dev/src/main/java/com/devilsden/dev/mapa/TarefaMapa.java:185-195`)
  e grava `mobs_na_area` no `contagem.json` (`TarefaMapa.java:234`). Os arquivos guardados em `C:\Users\pedro\.devilsden-build\run\saida\`:

| rodada (data do arquivo) | área | `mobs_na_area` |
|---|---|---|
| `m0` (mundo comum, 03/10/2026 13:07) | 512 blocos | 15 zumbis, 27 esqueletos, 17 creepers, 7 aranhas, 2 endermen, 2 bruxas e mais 14 tipos (morcegos, peixes, afogados, animais, carrinhos, itens) |
| `m1a`, `m1b`, `m1c` (03/10/2026) | 1.024 | só `falling_block` (12, 5, 5: a areia caindo, não é mob) |
| `m1d`, `m1e`, `m1g` (03/10/2026) | 1.024 | `{}` |
| `m1h_vulcao` (03/10/2026 16:23) | 1.200 | `{}` |
| `m3a_mapa_deserto`, `m3b_mapa_vila` (04/10/2026 19:26, a última) | 256 e 320 | `{}` |

- **A caixa da queda na metrópole:** o `/dd metropole queda contar` soma as entidades na caixa (`mods/dev/src/main/java/com/devilsden/dev/IrNaQuedaDaMetropole.java:1579-1585`),
  e uma entidade ali é o mundo "não bater com a conta" (`docs/arquitetura/05-ferramentas-de-teste.md:1926-1930`). As 5 contagens de
  15/10/2026 (`m4a2h_contagem_a`, `_b`, `m4a2h_v_avenida`, `_grade`, `_mergulho`): `entidades: 0`.
- **Desde 15/10/2026, nenhuma contagem de entidades** num mundo com a decoração inteira (as rodadas da decoração 3 não rodam o `/dd mapa`).
- ⚠ **Divergência (a trava de coerência, sem escolher):** o doc diz que o `m0` tinha "25 zumbis e 26 esqueletos"
  (`docs/arquitetura/05-ferramentas-de-teste.md:1578`); o `run/saida/m0/contagem.json` guardado (03/10/2026 13:07) diz 15 zumbis e 27
  esqueletos. Pode ser outra rodada do mesmo dia. Só a linha de base do mundo comum; não muda nada da criatura.

### 1.3 PROPOSTA: por onde a criatura deve nascer

| caminho | como | a favor | contra |
|---|---|---|---|
| A. a lista do bioma (`BiomeModifications.addSpawn` + `FabricEntityTypeBuilder.Mob#spawnRestriction`, `net/fabricmc/fabric/api/object/builder/v1/entity/FabricEntityTypeBuilder.java:535-540`) | o motor do jogo, com uma regra de nascer nossa | pouco código; o teto de mobs, a distância de 24 a 128 blocos e o sumiço longe vêm prontos | o jogo só pergunta "está escuro?" (`net/minecraft/world/entity/monster/Monster.java:89-104`): sem a nossa regra do relógio, nasce de DIA no metrô, nos cômodos escuros e nas cavernas; o teto da categoria `MONSTER` é 70 por área (`net/minecraft/world/entity/MobCategory.java:7`), feito para multidão, não para "nem tão rara nem tão comum"; a frequência só se ajusta por peso e sorte |
| B. **um diretor da noite nosso** (recomendado) | `ServerTickEvents.END_WORLD_TICK`, o molde da `ChuvaAcida` e dos `Eventos` da Atmosfera: a cada segundo, por jogador, decide se, quando e onde uma criatura sai | o ritmo do medo controlado (a frequência medida, o intervalo, a pausa depois do susto); o lugar escolhido pela lore (sair do escuro, da terra, de dentro do prédio); a decisão é conta pura e entra no JUnit; nada a ver com a categoria do jogo | mais código; tem de copiar as chaves do jogo (abaixo) |

- **As chaves do jogo que o diretor copia** (os geradores do jogo só rodam com elas): o `doMobSpawning` (`ServerChunkCache.java:380` e
  `:398-401`); o Pacífico (`Monster.java:109`); nunca a menos de 24 blocos do ponto de nascer do mundo (`net/minecraft/world/level/NaturalSpawner.java:212-216`);
  só no mundo do Devils Den (`ehMundoDevilsDen`), com uma porta para o mundo plano do GameTest.
- **O tipo:** `MobCategory.MONSTER`, estendendo `Monster`. Ganha de graça: o "há monstros por perto" da cama (`ServerPlayer.java:882-895`, inútil se o
  sono sair), a imunidade à chuva ácida (`mods/atmosfera/src/main/java/com/devilsden/atmosfera/chuva/ChuvaAcida.java:62` só fere o mob que
  NÃO é `Enemy`) e o sumiço no Pacífico. Tem de trocar: o sumiço longe do jogador (`net/minecraft/world/entity/Mob.java:676-700`: some
  na hora a mais de 128 blocos e ao acaso a mais de 32), que mataria a "volta a te perseguir"; a morte (a criatura só atordoa).
- **A prova nova:** "nenhum mob do jogo; só `devilsden_criaturas:*`, e só de noite". O `mobs_na_area` filtrado pelo namespace, numa
  rodada que passa por uma noite inteira, e o `no_mundo` da queda contando só o que não é criatura (ou rodando de dia, como hoje).

## 2. O dia e a noite

### 2.1 FATO: o relógio

- **Nenhum mod mexe no tempo.** O grep de `setDayTime`, `doDaylightCycle`, `isNight`, `isDay` e afins nos 6 mods do pack só acha o
  `Ceu` lendo a hora para a neblina (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/Ceu.java:105`). O ciclo é o do jogo:
  24.000 ticks. O mundo novo começa no tempo 0, 6h (`net/minecraft/world/level/storage/PrimaryLevelData.java:152-165`).
- **O "dia" do jogo é o escuro do céu no servidor:** `isDay()` = `skyDarken < 4` (`net/minecraft/world/level/Level.java:359-365`); o
  `skyDarken` sai da hora, da chuva e da trovoada (`Level.java:582-587`, com a curva da hora em
  `net/minecraft/world/level/dimension/DimensionType.java:139-143`).
- **A conta (minha, refeita da fórmula; ±1 tick pela vírgula do Java):**

| tempo | a noite do jogo (`isDay()` falso) | dura |
|---|---|---|
| limpo | ≈12.541 a ≈23.459 | 10.919 ticks, **≈9 min 6 s** de cada 20 min |
| chuva | ≈12.009 a ≈23.991 | ≈11.983 ticks, ≈9 min 59 s |
| trovoada (só existe com chuva) | **o dia inteiro** | 24.000 |

  - A luz do céu ao ar livre cai de 15 até 4: 11 em ≈12.541, 8 em ≈13.027, **4 de ≈13.670 a ≈22.330** (≈7 min 13 s), volta a 11 em
    ≈23.297 e a 15 em ≈23.960.
  - A primeira noite de um mundo novo: ≈12.541 ticks depois de nascer, **≈10 min 27 s**.
- **A chuva e a trovoada do jogo estão ligadas** (`doWeatherCycle`, padrão ligado: `GameRules.java:93-94`; a Atmosfera liga a chuva nos
  2 biomas pela tag: `mods/atmosfera/src/main/java/com/devilsden/atmosfera/BiomasAtmosfera.java:25-26`) e o estado delas é do **mundo
  inteiro**: chove na tela só na Floresta Morta e no Leito Seco, mas o `skyDarken` e o `isDay()` mudam em todo bioma.
- **O céu fechado dos raios secos é só do cliente** (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/mixin/CeuNubladoMixin.java:44-50`,
  um mixin no `ClientLevel`): escurece a tela, não o `isDay()` do servidor nem o nascer.

### 2.2 FATO: a Atmosfera à noite

- **A neblina da manhã** (`mods/atmosfera/src/main/java/com/devilsden/atmosfera/NeblinaDaManha.java:16-19`): forma-se das 21.500 (3h30)
  às 23.000 (5h), cheia até 1.000 (7h), some até 6.000; cheia, vê-se até 40 blocos (`Ceu.java:44`). Ou seja: os últimos ~800 ticks do
  escuro cheio já têm neblina subindo, e o nascer do sol (~23.460) cai na neblina cheia.
- **Os eventos não olham a hora** (`docs/arquitetura/07-a-atmosfera.md:72-79`): o raio seco cai a cada ~4 s perto do jogador e põe fogo
  no chão (`07-a-atmosfera.md:76` e `:136`; o raio é o `EntityType.LIGHTNING_BOLT` do jogo, `mods/atmosfera/src/main/java/com/devilsden/atmosfera/evento/Eventos.java:218`);
  o terremoto derruba blocos sem apoio; a tempestade de areia tira a visão a 9 blocos.
- **A chuva ácida** fere o jogador e o mob que não é inimigo (`ChuvaAcida.java:62`): a criatura `Enemy` passaria ilesa.

### 2.3 FATO: as fontes de luz do mundo gerado

| fonte | luz | onde | citação |
|---|---|---|---|
| fogo radioativo (o fogo verde) | 12 | Terras Vulcânicas: os focos e a caldeira | `mods/terra/src/main/java/com/devilsden/terra/vulcao/BlocosVulcao.java:26` |
| bomba de lava | 15 | só voando na erupção | `BlocosVulcao.java:41` |
| escória radioativa, respiradouro | 3 | vulcânico | `BlocosVulcao.java:32`, `:37` |
| magma radioativo, lava passageira | 15 (cópia da lava do jogo) | vulcânico 1 a cada 7 chunks, Ermo 1 a cada 700; as erupções | `mods/terra/src/main/java/com/devilsden/terra/fluido/FluidosTerra.java:78`, `:83` |
| água radioativa | 6 | poças da Floresta Morta, 1 a cada 200 chunks | `FluidosTerra.java:72` |
| lava do jogo | 15 | vulcânico 1/30, Ermo 1/200 (o lago na superfície); os lagos e as nascentes subterrâneas em todos os biomas | os passos 1 e 8 das `features` dos biomas |
| líquen brilhante | 7 | cavernas, todos os biomas | o passo 9 das `features` |
| bloco de magma | 3 | a regra de superfície do vulcânico | `mods/terra/src/main/resources/data/devilsden_terra/worldgen/noise_settings/ermo.json:532` |
| a luminária do poste, a de teto do metrô, a luz de pista, o holofote, o semáforo | **0: apagados por regra** ("não há energia") | as cidades, o metrô, o aeroporto, o presídio | `mods/ruinas/src/main/java/com/devilsden/ruinas/bloco/Luminaria.java:19`, `BlocosRuinas.java:190-191` (sem luz), `bloco/LuminariaDeTeto.java:21`, `bloco/LuzDePista.java:15-16`, `BlocosDaPolicia.java:26` |
| tocha, vela | — (só item: no loot do M3d) | os guardados | `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/casa.json:259` (tocha), `bombeiros.json:144`, `posto.json:79`; as velas em 5 tabelas |

- **FATO (a consequência):** fora do vulcânico e das cavernas com lava ou líquen, a noite das cidades, das vilas, das rodovias e do metrô
  não tem nenhuma luz de bloco. No metrô, nem a do céu: "Sem luz: não há energia" (`docs/arquitetura/11-o-metro.md:30`).
- **Como fica a noite na tela:** a única foto de noite do projeto é a do vulcânico à meia-noite (`docs/design/fotos/m1h/fogo_verde_noite.png`:
  o céu preto, as cinzas como pontos, a lava e o fogo verde acesos). As outras rodadas congelam o meio-dia (219 `time set noon` e 216
  `doDaylightCycle false` nos 217 roteiros). O jogo de teste usa o brilho padrão (`gamma:0.5` em `C:\Users\pedro\.devilsden-build\run\options.txt`;
  o padrão do jogo em `net/minecraft/client/Options.java:637-646`). A noite do Alpha 1.0 dos vídeos foi feita na pós, porque o jogo foi
  gravado de dia (`docs/video/demo-alpha-1-0.md:28`).
- **FATO (o arsenal de fogo e luz do jogador hoje):** a tocha no loot de 3 tabelas, a vela em 5, o isqueiro em 2 (`bombeiros.json:219`,
  `posto.json:159`), o carvão vegetal em 2 (`galpao.json:74`, `posto.json:14`), o balde de lava no posto (`posto.json:154`), o balde em 6.
  E dá para fazer: o tronco morto é `logs` e `logs_that_burn` (carvão vegetal na fornalha), as tábuas mortas são `planks`, a rocha destruída
  serve de pedregulho (`mods/terra/src/main/resources/data/minecraft/tags/items/logs_that_burn.json`, `planks.json`, `stone_crafting_materials.json`):
  a tocha e a fogueira saem da Floresta Morta. A tocha na mão não ilumina nada no jogo (o jogo não tem luz que anda com o jogador).

### 2.4 PROPOSTA

- **A noite da criatura pelo relógio, não pelo `isNight()`:** uma conta pura (`JanelaDaNoite`, no molde da `NeblinaDaManha`, testada) com
  `getDayTime() % 24000` entre ~12.541 e ~23.459. Com o `isNight()`, toda trovoada soltaria criatura ao meio-dia em qualquer bioma. Se o dono
  quiser que a tempestade conte como noite, é uma linha (pergunta 3).
- **A retirada no amanhecer na neblina cheia** (23.000 a 1.000): a criatura some na névoa; o sol de verdade só fere depois (≈23.460).
- **O medo da luz lê a luz do bloco** (`LightLayer.BLOCK`) e o céu à vista; "a lanterna" da lore precisa de regra nossa (a tocha na mão
  do jogador espanta, pela lógica do servidor, sem luz na tela) ou de luz que anda (gráficos): pergunta 5.
- **O escuro da noite na tela** (mais escuro que o do jogo, para o terror) é da frente dos gráficos: o `gamma`, o mapa de luz, os shaders.

## 3. O dormir e o renascimento

### 3.1 FATO

- **Nenhuma cama do jogo é gerada**: nenhum `*_BED` ou `BedBlock` no código das Ruínas, do Carros e da decoração (grep).
- **As camas da decoração são só blocos:** a `CAMA_DE_CASAL`, a `CAMA_DE_SOLTEIRO`, a `CAMA_HOSPITALAR` (`mods/decoracao/src/main/java/com/devilsden/decoracao/Mobilia.java:28`, `:45`)
  são duplas (`Mobilia.java:192-194`), um `BlocoMovelDuplo` que estende o `BlocoMovel extends HorizontalDirectionalBlock`
  (`mods/decoracao/src/main/java/com/devilsden/decoracao/bloco/BlocoMovel.java:30`), sem `use`: o clique não faz nada. O único `use` da
  decoração é o do guardado (`bloco/BlocoGuardado.java:40`).
- **Mas o jogador faz a cama do jogo:** a linha está em 12 tabelas do loot, a lã branca na escola e na farmácia
  (`loot_tables/chests/escola.json:99`, `farmacia.json:59`), e as tábuas mortas contam como tábua. Hoje ele dormiria e pularia a noite:
  `playersSleepingPercentage` 100 (`GameRules.java:148-149`), 1 de 1 no jogo sozinho.
- **O caminho do dormir no servidor** (`net/minecraft/server/level/ServerPlayer.java:859-907`), nesta ordem: a cama longe ou tapada; **marca
  o ponto de renascimento** (`:877`); só então "é dia?" (`:878-880`); os monstros a 8 × 5 blocos que impedem o descanso (`:882-895`); por
  fim o dormir do `Player` (`:897`).
- **Os ganchos da Fabric API 0.92.12** (`EntitySleepEvents`):
  - o `ALLOW_SLEEPING` roda no começo do `Player.startSleepInBed` (`net/fabricmc/fabric/mixin/entity/event/PlayerEntityMixin.java:35-42`),
    ou seja, **depois** das checagens do `ServerPlayer` e com o ponto já marcado;
  - o `ALLOW_SETTING_SPAWN` decide a marcação (`net/fabricmc/fabric/mixin/entity/event/ServerPlayerEntityMixin.java:106-111`);
  - o `ALLOW_RESETTING_TIME` decide se o sono pula a noite (`PlayerEntityMixin.java:60-65`);
  - os motivos do jogo (`net/minecraft/world/entity/player/Player.java:2127-2133`): o `NOT_POSSIBLE_HERE` e o `OTHER_PROBLEM` não têm
    mensagem, e a cama só mostra a que existe (`net/minecraft/world/level/block/BedBlock.java:104-108`).
- **O ponto de renascimento sem cama:** o ponto do mundo (`net/minecraft/server/MinecraftServer.java:408-413`, achado pelo clima:
  `net/minecraft/world/level/biome/Climate.java:73` e `:475-476`, com o `spawn_target` do `ermo.json:356`) e o raio de 10 blocos
  (`spawnRadius`, `GameRules.java:84-85`).
- **No jogo de teste:** o mundo nasce no criativo (`mods/dev/src/client/java/com/devilsden/dev/client/ExecutorRoteiro.java:203`), e o
  criativo nunca é alvo de mob: `Player.canBeSeenAsEnemy` (`Player.java:868-869`) e `TargetingConditions.java:74` (que também tira o Pacífico).

### 3.2 PROPOSTA

- **Tirar o sono no servidor, pela Fabric API**, num de dois jeitos (a escolha é a pergunta 1):
  - **(A) a cama não faz nada**: o `UseBlockCallback` cancela o uso de toda cama (`BlockTags.BEDS`) com a nossa mensagem; nem dorme nem
    marca o ponto;
  - **(B) a cama marca o ponto, mas não dorme**: o `ALLOW_SLEEPING` devolve `OTHER_PROBLEM` e o mod manda a nossa mensagem (o jogo não tem
    texto para esse motivo).
  - **Não** o `playersSleepingPercentage` acima de 100: o jogador deita e só não pula a noite; não é "não ser capaz de dormir".
- **A mensagem** na voz da lore (o vírus não deixa fechar os olhos), em `pt_br` e `en_us`: o texto é do dono.
- **O renascimento na noite:** o diretor guarda os 24 blocos em volta do ponto do mundo, como o jogo, e não põe criatura em cima de
  quem acabou de renascer (pergunta 2).

## 4. Os registros: entidade, desenhista, pontos de entrada

### 4.1 FATO: o que está registrado

- **`EntityType`: nenhum.** O grep de `EntityType`, `FabricEntityTypeBuilder` e `Registries.ENTITY_TYPE` só acha usos: o raio
  (`Eventos.java:218`) e a leitura do id no mod dev (`TarefaMapa.java:193`, `IrNaQuedaDaMetropole.java:1584`).
- **`BlockEntityType`: 4**, e 3 desenhistas, todos pelo `BlockEntityRenderers.register` do jogo:

| tipo | registro | desenhista no cliente |
|---|---|---|
| `devilsden_carros:carro` | `mods/carros/src/main/java/com/devilsden/carros/BlocosCarros.java:24-25` | `CarroRenderer` (`mods/carros/src/client/java/com/devilsden/carros/client/DevilsDenCarrosClient.java:14`) e os `.bbmodel` relidos a cada recarga de recursos (`ModelosDosCarros`, `:15`) |
| `devilsden_ruinas:cancela` | `mods/ruinas/src/main/java/com/devilsden/ruinas/BlocosRuinas.java:203-204` | `CancelaRenderer` (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/DevilsDenRuinasClient.java:23`) |
| `devilsden_ruinas:fios` | `mods/ruinas/src/main/java/com/devilsden/ruinas/BlocosDaEnergia.java:84-85` | `FiosRenderer` (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/CamadasDaEnergia.java:28`) |
| `devilsden_decoracao:guardado` | `mods/decoracao/src/main/java/com/devilsden/decoracao/BlocosDaDecoracao.java:54-55` | nenhum (o modelo do bloco) |

- Ninguém usa `EntityRendererRegistry`, `EntityModelLayerRegistry` nem `ModelLayerLocation`.

### 4.2 FATO: os pontos de entrada e o grafo (dos `fabric.mod.json` e dos `build.gradle`)

| mod | `main` | `client` | mixins | depende de |
|---|---|---|---|---|
| núcleo | `DevilsDenNucleo` (só escreve no log) | — | — | Fabric API |
| terra | `DevilsDenTerra` | `DevilsDenTerraClient` (os líquidos, o fogo verde em recorte) | 5 do servidor (`MundoEstavel`, `SemMobsComuns`, `GarrafaNaoPotavel`, `NetherDesligado`, `ServidorSemNether`) | núcleo |
| atmosfera | `DevilsDenAtmosfera` | `DevilsDenAtmosferaClient` (as partículas, o pacote do clima, o `Ceu` a cada tick) | 1 do servidor (`ChuvaNoChao`) e 3 do cliente (`Neblina`, `Tremor`, `CeuNublado`) | núcleo, terra |
| ruínas | `DevilsDenRuinas` | `DevilsDenRuinasClient` (as camadas, a cancela, os trilhos feitos em código) | — | núcleo, terra |
| carros | `DevilsDenCarros` | `DevilsDenCarrosClient` (o desenhista e os `.bbmodel`) | — | núcleo, terra, ruínas |
| decoração | `DevilsDenDecoracao` | `DevilsDenDecoracaoClient` (o recorte dos móveis) | — | núcleo, terra, ruínas, carros |
| dev (fora do pack) | `DevilsDenDev` (os `/dd`, a chave, o mapa) | `DevilsDenDevClient` (o `ExecutorRoteiro`) | — | todos no `build.gradle`; o `fabric.mod.json` não lista a atmosfera (`mods/dev/src/main/resources/fabric.mod.json:25-29`) |

```
núcleo ─┬─ terra ─┬─ atmosfera
        │         └─ ruínas ── carros ── decoração
        └─ (dev lê todos; nunca entra no pack)
```

- **Os moldes que a criatura pode copiar** (FATO, todos na Atmosfera):
  - o som: `Registry.registerForHolder` no `SOUND_EVENT` (`mods/atmosfera/src/main/java/com/devilsden/atmosfera/SonsAtmosfera.java:24`)
    com o `sounds.json` e o OGG do `lab/gera_sons.py`;
  - a partícula: o `ParticleFactoryRegistry` (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/DevilsDenAtmosferaClient.java:18-21`);
  - o pacote do servidor ao cliente: `ServerPlayNetworking.send` (`Eventos.java:309`) e o `registerGlobalReceiver` (`DevilsDenAtmosferaClient.java:23`);
  - o estado salvo com o mundo: `EstadoDoClima extends SavedData`, `devilsden_clima.dat` (`mods/atmosfera/src/main/java/com/devilsden/atmosfera/evento/EstadoDoClima.java:11`, `:21`);
  - o relógio do servidor: o `ServerTickEvents.END_WORLD_TICK` (a `ChuvaAcida` e os `Eventos`).
- **O que a Fabric API 0.92.12 tem para entidade** (conferido no código): `FabricEntityTypeBuilder` e o `Mob#spawnRestriction`
  (`FabricEntityTypeBuilder.java:535-540`; o alcance de rastreio padrão é 5 chunks, `:50`, e o zumbi do jogo usa 8,
  `net/minecraft/world/entity/EntityType.java:519`); `FabricDefaultAttributeRegistry`; `EntityRendererRegistry` e `EntityModelLayerRegistry`
  (`net/fabricmc/fabric/api/client/rendering/v1/`); `BiomeModifications.addSpawn`; `GameRuleRegistry` (`net/fabricmc/fabric/api/gamerule/v1/`);
  `EntitySleepEvents`.
- **A criatura do Trailer 3** (`lab/video/criatura.py`, 22 e 23/10/2026, da sessão "Conteúdo e Divulgação"): "toda preta, fosca e
  úmida", ~2,4 m de pé, quase sempre rastejando em seis apoios, 5 braços (o 6º nas formas B e C), sem olhos. O corpo já é em blocos, na
  escala de pixel do jogador (`PX = 0.9375 / 16.0`, `criatura.py:41`), com os ossos em pixels (`OSSOS` e `BRACOS`, `:46-69`), as poses de
  pé, rastejar e no teto (`:613`) e as ações rastejar, andar no teto, girar a cabeça, sair da terra, o bote e recuar da luz (`:614-622`).
  É Blender (IK e chaves de forma): não entra no jogo como está; a tabela dos ossos é a medida de partida do modelo do jogo.

### 4.3 PROPOSTA

- **O tipo no mod novo**, `MobCategory.MONSTER`, estendendo `Monster`; os atributos pelo `FabricDefaultAttributeRegistry`; o desenhista
  pelo `EntityRendererRegistry` no `client` do mod novo; o alcance de rastreio de 8 chunks (o do zumbi) ou mais, para a silhueta ao longe.
- **"Nunca a mesma":** a semente da criatura no `SynchedEntityData` e no NBT (o jogo salva e manda ao cliente); o corpo montado pela
  semente no cliente. O jeito do Carros (as peças dos `.bbmodel` lidas no cliente, a tinta e as variantes por código) é a base que já existe;
  a animação feita em código, sem o GeckoLib (seria o primeiro mod de terceiros do pack: o catálogo diz zero,
  `docs/modpack/00-catalogo.md:18-23`, e o zip só leva a Fabric API, `lab/monta_modpack.py:30`).

## 5. Os testes

### 5.1 FATO

- **JUnit 5.14.4 por mod, lógica pura** (o bloco `subprojects` de `mods/build.gradle`; `mods/gradle.properties`). Os testes importam do
  jogo só o que não pede o jogo carregado: `BlockPos` (12 arquivos), `CompoundTag` (3), `BlockState` e `BlockGetter` (2), `PerlinNoise`,
  `WorldgenRandom`, `RandomSource`, `ResourceLocation`, `Direction` (1 cada). Nenhum `Bootstrap.bootStrap`, nenhum `SharedConstants`,
  nenhum `fabric-loader-junit`, nenhum GameTest.
- **O "mundo" dos testes é a conta:** o chão de relevo de mentira, calibrado pelo jogo
  (`mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/RelevoDeMentira.java`), emprestado ao Carros e ao dev pelo
  `testImplementation ... sourceSets.test.output`. O medidor (`VariedadeTest`, dois mundos de 98 × 98 km) anda as caminhadas e conta o que
  a geração põe; "não vê" a luz, a textura, o modelo, o que o chunk recusa e o save reaberto (`docs/arquitetura/05-ferramentas-de-teste.md:807`).
  Entidade não entra em nada disso.
- **O tamanho e a memória:** 1.269 casos em 228 classes (14/11/2026); os executores de teste: Ruínas 2.560 MB (`mods/ruinas/build.gradle:31`),
  Carros 6.144 MB com `forkEvery 40` (`mods/carros/build.gradle:45-46`), decoração e dev 2.560 MB; um build inteiro por vez na máquina
  (~1 h sozinho).
- **O GameTest da Fabric API** está no 0.92.12 (o módulo `fabric-gametest-api-v1` 1.2.15 no cache do `lab/mod-teste`): um servidor
  dedicado sem janela, ligado por `-Dfabric-api.gametest`, com o relatório em XML (`net/fabricmc/fabric/api/gametest/v1/package-info.java:59-79`).
  O mundo dele: **plano**, criativo, dificuldade normal, sem nascer natural e sem tempo (`net/minecraft/gametest/framework/GameTestServer.java:57-61`,
  `:80`, `:93-96`). As ajudas: `setNight()` põe 13.000 (`net/minecraft/gametest/framework/GameTestHelper.java:280-282`); `spawn(...)`
  (`:96-123`); o `makeMockSurvivalPlayer()` é um `Player` em sobrevivência fora do nível (`:189-201`); o `makeMockServerPlayerInLevel()`
  entra no nível, mas criativo (`:227-241`), e o criativo não é alvo.
- **A execução de servidor do dev existe e nunca rodou** (`mods/dev/build.gradle:74-75`, a pasta `run-servidor` não existe).
- **No mundo plano, `ehMundoDevilsDen` é falso** (`DevilsDenTerra.java:63-65`): nada do nosso mundo é gerado lá.

### 5.2 PROPOSTA: três camadas

1. **A conta pura, no `src/test` do mod novo** (no build, segundos): a janela da noite; o diretor (quantas por noite, quando, a que
   distância, a pausa depois do susto); o genoma e a medida da variedade, no molde das `Assinaturas` do medidor (idêntico, gêmeo,
   parecido: por exemplo, em 1.000 noites de 20 criaturas, quantos pares iguais e a que distância no tempo); a máquina de estados (caça,
   atordoada, volta, recua da luz, enterra no amanhecer); o dano do fogo, do calor e do sol.
2. **O GameTest** (a entidade de verdade, sem janela, sem roubar a tela do dono): nasce, não morre (atordoa e volta), queima ao sol, foge da
   tocha, acha o caminho num corredor com os blocos da decoração e dos carros. O alvo: um jogador simulado em sobrevivência ou um alvo de
   depuração (a medir se o `makeMockSurvivalPlayer` serve). Uma execução `gametest` no `mods/dev/build.gradle`, ao lado da `server`; a
   porta do `ehMundoDevilsDen` para o mundo plano.
3. **A rodada no jogo** (fotos, vídeo curto, o custo do tick com N criaturas numa metrópole de noite, com a trava de tempo como a do
   `oCusto`), pela vaga.

## 6. As ferramentas do mod dev para conferir no jogo

### 6.1 FATO

- **O roteiro:** os passos `mundo`, `esperar`, `comando`, `aguardar_arquivo`, `foto`, `sincronizar`, `distancia`, `chave`, `sair` e
  `entregar` (`mods/dev/src/main/java/com/devilsden/dev/roteiro/Roteiro.java:38-48`), com o limite de 20 min (`Roteiro.java:51`). O mundo
  novo nasce no criativo, dificuldade normal, comandos ligados e regras padrão (`ExecutorRoteiro.java:203-206`). A foto esconde a
  interface e espera 5 ticks (`ExecutorRoteiro.java:242-257`); as fotos saem com 854 × 480. O `comando` só envia: o `sincronizar` é a
  barreira (`:263-285`). A pausa por foco fica desligada (`:84-85`). Os `/dd` pedem a permissão 2 (`ComandosDev.java:83`).
- **Os comandos que servem à criatura:**

| comando | serve para | fonte |
|---|---|---|
| `/dd ir X Z ALT YAW PITCH`, `/dd ir_bioma`, `/dd ir_povoado TIPO` | a câmera num ponto, num bioma, numa vila ou metrópole | `ComandosDev.java:88-91`, `:109-111`, `:160-162` |
| `/dd ir_predio TIPO INDICE VISTA DIST ALT PITCH` | a câmera num prédio do tipo (de `CASA` a `POSTO_DE_SAUDE`) | `ComandosDev.java:138-145`; `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Predio.java:16` |
| `/dd metro ir TIPO INDICE VISTA DIST ALT` | a estação, o túnel, o tubo, a escada, o vagão parado | `mods/dev/src/main/java/com/devilsden/dev/IrNoMetro.java:75` |
| `/dd decoracao ir AMBIENTE INDICE` e os `ir` das frentes (`decoracao3d`, `4a`, `4s`, `4d`) | o cômodo (o quarto, o refeitório, o hangar) | `05-ferramentas-de-teste.md` |
| `/dd ir_bloco BLOCO RAIO ALT YAW PITCH` | o fogo verde, o respiradouro: a luz no escuro | `ComandosDev.java:112-115` |
| `/dd vida` | a vida e a velocidade de quem chama (o dano da criatura) | `ComandosDev.java:126-127`; `05-ferramentas-de-teste.md:748-751` |
| `/dd mapa RAIO NOME` | o `mobs_na_area` (quantas criaturas na área) | `TarefaMapa.java:185-195` |
| `/clima evento raios_secos` | o raio e o fogo no chão (a fraqueza ao fogo) | `docs/arquitetura/07-a-atmosfera.md:109-113` |
| `/summon`, `/kill`, `/effect`, `/gamemode`, `/time`, `/gamerule` do jogo | pôr a criatura, a hora, o modo | — |

- **37 classes `Ir*` e 18 `Vitrine*`** no dev; **217 roteiros**. O molde da vitrine: o tablado de concreto, uma fileira a cada 16 em x e
  o corredor da câmera limpo (`mods/dev/src/main/java/com/devilsden/dev/VitrineDa4R.java:37-39`).
- **As rodadas** (`C:\Users\pedro\.devilsden-build\integrador\`):
  - `rodada_em.sh <worktree> <DEVILSDEN_BUILD> <roteiro...>`: para se a `vagas/cliente-video` existe (o jogo da sessão de vídeo);
    toma a `vagas/cliente-modpack` com exclusividade (abandonada aos 90 min); apaga os saves `teste_*` do roteiro (a foto só prova em
    mundo novo); roda o `:dev:runClient --offline`;
  - `vaga_de_build.sh`: um build inteiro por vez (a `vaga1`), nunca com uma rodada aberta; a vaga só é largada com o PID morto ou 6 h;
  - as pranchas: `prancha_fotos.py` (2 colunas, as legendas num JSON).
- **Foto de noite, o que já se sabe:**
  - o precedente: `mods/dev/roteiros/m1h-vulcao.txt:50-53` (`time set midnight`, espera 60 ticks, a foto, volta ao meio-dia);
  - a lição: a foto de dentro pede a visão noturna, e ela "clareia tudo por igual: a foto não mostra a luz do lugar"
    (`docs/aprendizados/a-foto-de-dentro-pede-a-visao-noturna.md:10` e `:34`);
  - o modo sobrevivência já foi usado numa rodada (`mods/dev/roteiros/m2-atmosfera.txt:69-74`, para medir o dano da chuva);
  - a câmera é o jogador: no criativo e no espectador, nenhum mob o persegue (`Player.java:868-869`);
  - só 2 roteiros entram na janela da noite: `m1h-vulcao.txt:50` (a meia-noite) e `variacao-energia.txt:33` (12.600, o fim da tarde).
- **Vídeo: não existe no jogo.** O executor só tira foto parada (`Screenshot.grab`, `ExecutorRoteiro.java:252`), uma por passo, com 5
  ticks de preparo: ~3 por segundo no máximo. Os vídeos da frente de conteúdo saem do Blender (`lab/video/`) ou da gravação de tela do
  dono (8 min 29 s, 1918 × 1198, 30 quadros/s: `docs/video/demo-alpha-1-0.md:24`). Na máquina há o ffmpeg 9.0.1 (WinGet) e, no cliente, o
  `Screenshot.takeScreenshot(RenderTarget)` (`net/minecraft/client/Screenshot.java:76`).

### 6.2 PROPOSTA

- **`/dd criatura`** (no mod dev, como as frentes da decoração):
  - `vitrine [N] [SEMENTE]`: o tablado com N criaturas sem IA (`NoAI`), cada uma com a sua semente, e o `vitrine ver K` para a câmera:
    a prancha da variedade;
  - `invocar SEMENTE ESTADO DIST`: uma na frente da câmera (rastejando, de pé, no teto, atordoada, saindo da terra);
  - `contar RAIO`: as criaturas por estado e por semente; `diretor`: o que o diretor decidiu e por quê (o log);
  - `desligar` e `ligar`: as rodadas antigas sem criatura.
- **Dois passos novos no roteiro** (mexem no `Roteiro`, no `ExecutorRoteiro` e no `RoteiroTest`):
  - `brilho V`: o `gamma` do cliente, para a foto de noite sem a visão noturna;
  - `gravar SEGUNDOS NOME`: o `takeScreenshot` a cada quadro, gravado no `ioPool`, e o ffmpeg junta (a medir o custo; o outro caminho, o
    `gdigrab` do ffmpeg na janela, a medir: janela OpenGL pode sair preta).
- **A foto de noite em dois jeitos:** com a visão noturna (a prova da forma) e sem ela, no brilho padrão (a prova do medo).
- **A cena de perseguição:** `gamemode survival`, `effect give @s minecraft:resistance 999999 255 true` (a Resistência V anula o dano),
  `gamerule doDaylightCycle false`, `time set 18000`; a criatura invocada a 20 blocos.
- **Jogar à mão de noite:** um `jogar-a-noite.txt` no molde do `mods/dev/roteiros/jogar-a-mao.txt`, em sobrevivência, com o tempo correndo.

## 7. Onde mora o mod novo

### 7.1 FATO

- **O build multi-projeto** (`mods/settings.gradle:16-22`); a dependência entre os nossos pela `namedElements` e a saída `client`,
  nunca `modImplementation` (`docs/arquitetura/04-os-mods-do-pack.md:40-48`). O molde do mod sozinho é o `lab/mod-teste/`
  (`docs/arquitetura/02-anatomia-de-um-mod.md:84-94`).
- **A regra de conversa** (`docs/design/02-roteiro-capitulo-1.md:32-41`): pelo núcleo e pelas tags, para um mod sair do pack sem
  quebrar os outros. O núcleo hoje está vazio (só o log). O Carros e a decoração leem as Ruínas direto.
- **Os 9 lugares que um mod novo toca:**
  1. o `include` em `mods/settings.gradle:16-22`;
  2. a pasta com o `build.gradle` (as dependências e o `loom.mods`) e o `fabric.mod.json` (o `depends`);
  3. o `mods/dev/build.gradle`: a dependência (como a da decoração, `:14`) e o grupo no `loom.mods` (o bloco das linhas `:38-66`, como o
     `"devilsden_decoracao"` em `:59`);
  4. o `depends` do dev (`mods/dev/src/main/resources/fabric.mod.json:25-29`);
  5. a lista do `SaisTest` (`mods/dev/src/test/java/com/devilsden/dev/SaisTest.java:35`), que lê o código de cada mod atrás dos sais;
  6. a lista do pacote (`lab/monta_modpack.py:18`);
  7. o comando de build do pacote (`docs/curseforge/01-o-pacote.md:21`);
  8. a tabela do `docs/arquitetura/04-os-mods-do-pack.md` e o `00-mapa.md`, com o documento novo da arquitetura;
  9. o catálogo do pack, que está velho: diz "O pack ainda não tem nenhum mod" (`docs/modpack/00-catalogo.md:18`), contra os 6 mods e a
     Fabric API do zip de 30/10/2026 (`lab/monta_modpack.py:18-31`).

### 7.2 PROPOSTA

- **`mods/criaturas`, `devilsden_criaturas` ("Devils Den: Criaturas")**, dependendo do **núcleo e da Terra** (o `ehMundoDevilsDen`, os
  biomas pelas tags). Sem as Ruínas, o Carros e a decoração: os esconderijos saem da leitura do mundo em jogo (a luz do bloco e do céu, o
  teto, o chão macio), que acha o prédio, o metrô e a caverna sozinha. Assim o mod sai do pack sem quebrar nada, e nada do worldgen muda
  (nenhuma digital). Se um dia precisar da planta das cidades, pelo núcleo (o registro de zonas que o roteiro prevê).
- **O som da criatura** (o rosnado, o grito, os passos) mora no mod dela, com o `sounds.json` próprio; o eco e a reverberação são da frente
  do som.
- **O documento:** `docs/arquitetura/21-as-criaturas.md`, a linha no `00-mapa.md` e no `04-os-mods-do-pack.md`.

## 8. Onde as criaturas se escondem, e onde o jogador nasce

### 8.1 FATO: os esconderijos que o mundo já tem

| lugar | escuro de dia? | quanto | fonte |
|---|---|---|---|
| o metrô (as estações, os túneis, os tubos fundos, os vagões parados) | sim, sem luz nenhuma; o trilho de 9 a 24 blocos abaixo do asfalto | 38,3% das metrópoles (raio de 465 ou mais); 8,8 estações e 14,4 acessos por cidade | `docs/arquitetura/11-o-metro.md:30`, `:544`, `:546-548` |
| o miolo dos prédios (o hangar, o galpão, o cômodo sem janela, a torre) | sim: sem a visão noturna, saíram escuros de dia (10/11/2026) | metrópole: 50% das células de 6.144 blocos; vila: 75% das de 2.048; ruína: 45% das de 640; e os estabelecimentos soltos | `docs/aprendizados/a-foto-de-dentro-pede-a-visao-noturna.md:18`; `docs/arquitetura/08-cidades-e-estradas.md:55-57` |
| as cavernas | sim | todos os biomas: os cavadores (`cave`, `cave_extra_underground`, `canyon`) e as do ruído (`cave_cheese`, `spaghetti`, `noodle`, as entradas) | os `carvers` dos 5 biomas; `ermo.json` |
| as ravinas do Leito Seco | em parte | 5 vezes as do jogo | `docs/arquitetura/06-o-chao-do-mundo.md:208` |
| a Floresta Morta | **não**: as árvores não têm folha | 14,3% da área, 2 a 6 árvores por chunk; chuva ácida; poças radioativas acesas (6) | `06-o-chao-do-mundo.md:72`, `:230-232` |
| o vulcão | **não**: o lugar mais aceso do mapa | 5,1% da área, um a cada 4.096 × 4.096 | a lore: os vulcões, "as áreas mais seguras contra o vírus", ficam "para outro momento" (`docs/lore/02-o-virus-noturno.md`) |
| os veículos | não: não têm interior | — | `docs/video/demo-alpha-1-0.md:59` |

- **O chão para se enterrar** (`06-o-chao-do-mundo.md:69-73`): o Leito Seco é lama seca, cascalho e areia (41,6% do mapa); o Deserto,
  areia queimada sobre arenito; a Floresta, terra grossa, terra com raízes e cascalho; o Ermo, pedra 47% e rocha destruída 32%; o vulcânico,
  basalto e pedra-negra. A cidade é asfalto, calçada e concreto.
- **A lore** (`docs/lore/02-o-virus-noturno.md`): "Elas se enterram, ficam escondidas em estruturas e só saem de noite"; o vírus é sensível
  "à exposição solar, à de lanternas e a qualquer fonte de luz".

### 8.2 FATO: onde o jogador nasce

- O ponto do mundo é o do jogo: perto da origem, onde o clima bate com o `spawn_target` (`ermo.json:356`; `MinecraftServer.java:408-413`),
  e o jogador nasce num raio de 10 blocos dele. O `spawn_target` pede temperatura entre -1 e 1, o que afasta o vulcão: na semente 20261003,
  o vulcânico mais perto ficou a 710 blocos (`docs/aprendizados/bioma-por-geometria-pela-temperatura.md:26-28`). Nenhum código nosso mexe no
  ponto, e cada mundo novo nasce num lugar diferente (`05-ferramentas-de-teste.md:65-67`).
- Nenhuma medida da distância do nascer ao povoado mais perto.
- **A conta (minha, das grades do `08-cidades-e-estradas.md:55-57`, sem as exclusões entre os povoados; não medida no jogo):** de um ponto
  qualquer, a ruína mais perto fica a ~415 blocos (90% a menos de ~730), a vila a ~1.000 (90% a menos de ~1.700), a metrópole a ~3.800 (90% a
  menos de ~6.700). Andando (~4,3 blocos/s), a vila mediana está a ~4 min, e a primeira noite chega em ~10 min 27 s.

### 8.3 PROPOSTA

- **O diretor escolhe onde a criatura sai, no anel de 24 a ~64 blocos do jogador, fora da vista dele:** o ponto mais escuro e coberto
  (o miolo do prédio, a boca do metrô, a caverna) ou, em chão macio a céu aberto, "sair da terra" (a ação do trailer). Na pedra do Ermo e
  no basalto, só das rachaduras e das cavernas.
- **No amanhecer**, a que está a céu aberto se enterra ou foge para o escuro; a que já está no escuro fica (é a pergunta 4: ela existe de
  dia, escondida?).
- **O nascer do jogador** fica como é, com a medida da distância ao abrigo em 20 sementes; se o dono quiser, o ponto vai para a beira de
  uma ruína ou vila (pergunta 6).

## 9. Riscos

1. **Nascer pelo motor do jogo põe criatura de dia** no metrô, nos cômodos escuros e nas cavernas: o jogo só olha o escuro.
2. **A trovoada do jogo é "noite" o dia inteiro** para o `isNight()`; o deserto ensolarado ganharia criatura ao meio-dia.
3. **A cama continua marcando o ponto** se só o sono for bloqueado (o ponto é marcado antes, `ServerPlayer.java:877`).
4. **O sumiço do jogo apaga a criatura** a mais de 128 blocos (e ao acaso a mais de 32), e o Pacífico apaga todo `Monster`: a "volta a
   perseguir" e o atordoado precisam de regra própria.
5. **A IA não tem teste hoje:** o JUnit do projeto não carrega o jogo; sem o GameTest, a prova é só a rodada no jogo, na tela do dono e
   pela vaga.
6. **As provas de zero entidade das rodadas velhas** (o `mobs_na_area`, o `no_mundo` da queda) falham se uma criatura passar por ali: só 2
   roteiros entram na noite hoje (`m1h-vulcao`, `variacao-energia`), mas as rodadas novas precisam do `desligar`.
7. **A foto de noite com a visão noturna** mostra a forma e mata o medo; sem ela, sai quase preta no brilho padrão.
8. **O loot da Alpha** ("puramente com espadas, armadura e comida") tiraria a tocha, a vela, o isqueiro, o carvão e o balde de lava do
   loot: a fraqueza ao fogo e à luz ficaria só com a tocha e a fogueira feitas da Floresta Morta. Choca com a frente do loot.
9. **O desenho da criatura com os shaders:** o Carros já avisa que um mod de sombras que desenhe o mundo duas vezes por quadro pula a
   guarda dele; um desenhista de entidade com tipo de desenho próprio pode sumir ou piscar no Iris. Choca com a frente dos gráficos.
10. **O custo do tick:** o caminho da IA nas metrópoles cheias de blocos parciais (os carros, os móveis, as escadas) é caro; nada foi medido.
11. **O alcance de rastreio padrão** do Fabric (5 chunks, 80 blocos) esconde a silhueta ao longe.
12. **Os docs velhos:** o catálogo do pack (03/10/2026) diz zero mods; o `04-os-mods-do-pack.md` é de 06/10/2026; o dev não lista a
    atmosfera no `fabric.mod.json`. Nada quebra, mas a porta mente.

## 10. Perguntas ao dono

1. **A cama:** o jogador não dorme. Ela ainda marca o lugar onde ele renasce (como hoje no jogo), ou não faz nada? E as camas da
   decoração continuam só decoração?
2. **Morrer de noite:** quem morre renasce no ponto do mundo, longe de tudo. As criaturas ficam longe de quem acabou de renascer (uma
   trégua curta), ou o terror não dá trégua?
3. **A tempestade:** na trovoada do jogo o céu escurece. Ela conta como noite (as criaturas saem de dia na tempestade), ou só a noite do
   relógio vale?
4. **De dia, escondidas:** a lore diz que elas se enterram e se escondem nas estruturas. De dia, o jogador pode achar uma criatura
   escondida no metrô escuro ou numa caverna (parada, dormindo), ou elas não existem de dia?
5. **A luz:** a lore fala em lanternas e "qualquer fonte de luz"; o pedido fala em fogo, calor e sol. A tocha na mão do jogador espanta a
   criatura, ou só a tocha posta no chão e a fogueira? E a noite fica mais escura que a do jogo?
6. **O nascer do jogador:** ele nasce no ermo, em lugar qualquer (pela conta, a vila mais perto fica a ~1 km, e a primeira noite chega em
   ~10 min). Fica assim, ou ele nasce perto de uma ruína ou vila, para ter abrigo na primeira noite?
7. **O fogo no loot:** a Alpha fica com "espadas, armadura e comida". A tocha, o isqueiro e o carvão saem do loot (o jogador faz a tocha
   e a fogueira da madeira morta), ou ficam, por serem a arma contra a criatura?
8. **O Pacífico:** no modo Pacífico, as criaturas somem (como os monstros do jogo)?

## 11. As fontes

- O pedido e as decisões: `docs/design/03-alpha-jogavel.md`; a memória `pedido-alpha-jogavel`, `sem-mobs-comuns`, `virus-noturno-e-dia-z`,
  `duas-instancias-do-minecraft`, `vaga-um-build-por-vez`, `decoracao-aprovada-replicar`; a lore `docs/lore/02-o-virus-noturno.md` (só leitura).
- A arquitetura: `docs/arquitetura/00-mapa.md`, `02-anatomia-de-um-mod.md`, `03-fontes-para-1-20-1.md`, `04-os-mods-do-pack.md`,
  `05-ferramentas-de-teste.md`, `06-o-chao-do-mundo.md`, `07-a-atmosfera.md`, `08-cidades-e-estradas.md`, `11-o-metro.md`, `14-a-decoracao.md`;
  `docs/design/02-roteiro-capitulo-1.md`; `docs/modpack/00-catalogo.md`; `docs/curseforge/01-o-pacote.md`.
- As lições: `docs/aprendizados/a-foto-de-dentro-pede-a-visao-noturna.md`, `foto-de-mudanca-so-em-mundo-novo.md`,
  `a-noite-de-mentira-pede-profundidade.md`, `bioma-por-geometria-pela-temperatura.md`.
- O código nosso: `mods/settings.gradle`, `mods/build.gradle`, os `build.gradle` e `fabric.mod.json` dos 7 subprojetos;
  `mods/terra` (`DevilsDenTerra`, `SemMobsComunsMixin`, `BlocosVulcao`, `FluidosTerra`, os 5 biomas, `ermo.json`, `normal.json`, as tags);
  `mods/atmosfera` (`BiomasAtmosfera`, `ChuvaAcida`, `NeblinaDaManha`, `Eventos`, `EstadoDoClima`, `SonsAtmosfera`, `Ceu`, `CeuNubladoMixin`,
  o cliente); `mods/ruinas` (`BlocosRuinas`, `BlocosDaEnergia`, `BlocosDaPolicia`, `Luminaria`, `LuminariaDeTeto`, `LuzDePista`, `Predio`,
  `Rodovias`, `Estrada`, o cliente, as tabelas de loot); `mods/carros` (`BlocosCarros`, o cliente, `ModelosDosCarros`, `CarroRenderer`);
  `mods/decoracao` (`Mobilia`, `BlocoMovel`, `BlocoGuardado`, `BlocosDaDecoracao`, o cliente); `mods/dev` (`DevilsDenDev`, `ComandosDev`,
  `TarefaMapa`, `IrNaQuedaDaMetropole`, `IrNoMetro`, `VitrineDa4R`, `Roteiro`, `ExecutorRoteiro`, `SaisTest`, os roteiros);
  `lab/gera_terra.py`, `lab/fonte_mc.py`, `lab/monta_modpack.py`, `lab/video/criatura.py`, `lab/video/demo.py`.
- O código do jogo 1.20.1 e da Fabric API 0.92.12 (pelo `lab/fonte_mc.py`): `ServerChunkCache`, `NaturalSpawner`, `MinecraftServer`,
  `ServerLevel`, `Level`, `DimensionType`, `PrimaryLevelData`, `Monster`, `Mob`, `MobCategory`, `EntityType`, `GameRules`, `ServerPlayer`,
  `Player`, `BedBlock`, `TargetingConditions`, `Options`, `Screenshot`, `GameTestServer`, `GameTestHelper`, `SpawnPlacements`; da Fabric API:
  `EntitySleepEvents` e os mixins `PlayerEntityMixin` e `ServerPlayerEntityMixin` (`mixin/entity/event`), `FabricEntityTypeBuilder`,
  `BiomeModifications`, `EntityRendererRegistry`, `EntityModelLayerRegistry`, `FabricDefaultAttributeRegistry`, `GameRuleRegistry`,
  o pacote `gametest/v1`. O MCP mcmodding confirmou `Monster.isDarkEnoughToSpawn` no 1.20.1.
- As medidas guardadas: `C:\Users\pedro\.devilsden-build\run\saida\*\contagem.json` (o `mobs_na_area`, 03 e 04/10/2026),
  `run\saida\m4a2h_*\queda_na_metropole.json` (15/10/2026), `run\options.txt`, `run\screenshots\` (854 × 480); os scripts
  `C:\Users\pedro\.devilsden-build\integrador\rodada_em.sh`, `vaga_de_build.sh`, `prancha_fotos.py`.
