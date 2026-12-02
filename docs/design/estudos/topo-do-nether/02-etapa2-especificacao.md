---
title: Topo do Nether, etapa 2 — a especificação (os mobs do Nether, o início, a comida)
atualizado: 02/12/2026
cobre: a especificação da etapa 2 da mudança de rota (os piglins nas cidades, os hoglins fora delas, os wither skeletons nos vulcões, os ghasts nos desertos, o piglin sempre hostil e sem troca, o drop de comida, os 100 blocos e a espada na criação), escrita só com leitura; o pedido é o 00-pedido.md; parte do ramo topo-e1
---

> **As decisões de 02/12/2026 (o agente, com o padrão de cada pergunta; o dono pode mudar qualquer uma; as perguntas foram a ele):**
> 1. **O nascer** fica pela dificuldade (a metrópole no Pacífico, no Fácil e no Normal; a vila no Difícil; o ermo no Hardcore).
> 2. **Os tamanhos:** a ruína conta como cidade pequena (PROPOSTA: até 2 piglins vivos perto do jogador), a vila metade da metrópole
>    (6), a metrópole 12. Os números finais saem da medida.
> 3. **A bolha de 100 blocos** vale só para os mobs do Nether e acaba quando o primeiro jogador sai dela ou no primeiro amanhecer, o
>    que vier antes. Os pesadelos da 1ª noite seguem as regras deles (o ensino N1 assusta e não mata).
> 4. **Todo piglin nasce adulto e armado:** o setBaby(false) ANTES do finalizeSpawn (a correção do crítico); o hoglin também adulto.
> 5. **A espada:** cada jogador, na primeira entrada num mundo novo, junto do kit (o texto do kit muda); os mundos de antes não.
> 6. **O ghast sem fogo:** no tipo do ermo, a bola de fogo não põe fogo nem quebra blocos (a lore: "sem fogo"; a decoração aprovada);
>    o dano nas entidades fica.
>
> **As correções dos críticos que ENTRAM (valem sobre o texto abaixo):**
> - **Os pesadelos não seguem o barulho dos mobs do Nether** (o OuvidoDaCriatura ignora a tag `#devilsden_terra:do_nether`): sem isso
>   a caçada ao jogador se perde nas cidades. Entra nesta etapa.
> - **A cidade se vê infestada do ponto de nascer:** o anel do diretor vai até 128 blocos; com a bolha, os piglins ficam visíveis
>   entre 100 e 128 blocos. Medir quantos aparecem no primeiro minuto.
> - **A população conta até 128 blocos** (o despawn do jogo), com o teto global num contador (ENTITY_LOAD/UNLOAD), sem varrer o mundo.
> - **Os GameTests** num lote próprio (@BeforeBatch / @AfterBatch), o controle em outro lote; o piglin dos testes com
>   setImmuneToZombification(true); a espada por um booleano calculado no aoEntrar, testável.
> - **O hoglin:** o "a céu aberto" e a folga de 16 são PROPOSTA; a preferência pelas grandes estradas entra por um caminho barato
>   (sem refazer planta), ou fica anotada se não houver um.
> - **A jogabilidade:** um roteiro do jogador com o kit na metrópole por 2 a 5 minutos (a vida, as mortes) antes de fixar o ritmo.
> - **O wither skeleton** com setCanPickUpLoot(false); as linhas citadas corrigidas pela fonte.

# Topo do Nether, etapa 2: os mobs do Nether

> Especificação para o implementador. Escrita em 02/12/2026 só com leitura: nada foi editado, compilado nem aberto no jogo.
> O pedido está em `docs/design/estudos/topo-do-nether/00-pedido.md` e na memória [[mudanca-de-rumo-topo-do-nether]]. A lore está em `docs/lore/03-o-teto-do-nether.md`.
> Os alvos foram conferidos com `python lab/fonte_mc.py` (1.20.1, Mojmap). As linhas citadas são as do jar descompilado. **Quem decide é o `gradlew.bat build`.**
> **Base:** o ramo `topo-e1`, porque esta etapa precisa do `DevilsDenTerra.ehTipoDoErmo(Level)` e do tipo `devilsden_terra:ermo`. Se a etapa 1 entrar antes no main, a base é o main.
> Todo número que o dono não deu vem marcado **PROPOSTA**. Os tetos só se fixam depois da medida da seção 7.3, porque o número medido vale.

## 0. As três escolhas de desenho (e por quê)

1. **Um diretor próprio, e não as listas dos biomas.** Os 5 biomas continuam com os `spawners` vazios, como o `lab/gera_terra.py` (`SEM_MOBS`) já os escreve. Quem põe os 4 mobs no mundo é um diretor no molde do `DiretorDaNoite`. As razões, todas medidas na fonte:
   - **A cidade não é bioma.** O `NaturalSpawner` não sabe de cidade, de estrada nem de "arredores".
   - **A luz.** Pela regra do jogo, o piglin, que é um `Monster`, só nasce com a luz bruta ≤ 12 (`PathfinderMob.checkSpawnRules`: `getWalkTargetValue` = `-(lightMagic - 0,5)` ≥ 0, com o `ambient_light` 0). Na etapa 1 o dia dá luz 13 a 15, então não nasceria piglin de dia na rua aberta. O wither skeleton, pelo `Monster.checkMonsterSpawnRules`, só nasceria no escuro.
   - **O teto de 70 MONSTER** do jogo seria dividido com as `CriaturaDoVirus`, que também são MONSTER.
   - **"Quanto maior a cidade, mais piglins"** e **os 100 blocos** pedem uma conta que o jogo não tem.
   - **A regra sem-mobs-comuns fica inteira.** Nenhum mob do jogo entra pelo nascer natural. Muda só o texto dela: os 4 do Nether entram pelo nosso diretor.
2. **A zumbificação some sem código.** No 1.20.1, o `piglinSafe()` só é lido em `AbstractPiglin.isConverting()` (linhas 91-107) e em `Hoglin.isConverting()` (linhas 156-170, 319-321). Basta `"piglin_safe": true` no `ermo.json`.
3. **Tudo só no tipo `devilsden_terra:ermo`.** O diretor, o mixin do piglin, a proteção do início e a espada agem só com `DevilsDenTerra.ehTipoDoErmo(level)`, isto é, nos mundos criados desde a etapa 1. Os saves da 0.2.4 (o tipo `minecraft:overworld`, com `piglin_safe` false) não ganham mob do Nether, porque lá o piglin viraria zumbi em 15 s. O Nether real e os mundos comuns seguem como o jogo.

## 1. Os arquivos e o que muda

### 1.1 Terra (`mods/terra`)

| arquivo | muda |
|---|---|
| `lab/gera_terra.py` (`tipo_de_dimensao()`, linha 549 no topo-e1; o dicionário de reserva, linha 542) | `piglin_safe` passa a `True`, depois da cópia do overworld e no dicionário de reserva. Atualizar a docstring ("a etapa dos mobs liga"). Rodar e conferir no `git diff` que **só** a linha do `piglin_safe` do `ermo.json` mudou |
| `src/main/resources/data/devilsden_terra/dimension_type/ermo.json` | gerado: `"piglin_safe": true` |
| `src/main/java/com/devilsden/terra/mixin/PiglinSemTrocaMixin.java` (**novo**) | seção 2 |
| `src/main/resources/devilsden_terra.mixins.json` | `"PiglinSemTrocaMixin"` na lista `mixins` |
| `src/main/java/com/devilsden/terra/ProtecaoDoInicio.java` (**novo**) | seção 5.1 |
| `src/main/java/com/devilsden/terra/mixin/NascerPelaDificuldadeMixin.java` | uma linha: `ProtecaoDoInicio.marcar(level)` logo depois do `if (depuracao \|\| !ehMundoDevilsDen) return;`, antes da escolha. Assim a marca vale nos dois ramos: o ponto escolhido e o caminho do jogo. O `setInitialSpawn` só roda no mundo novo, e o `ci.cancel()` impede um `TAIL` |
| `src/main/java/com/devilsden/terra/DevilsDenTerra.java` | no `onInitialize`, `ProtecaoDoInicio.iniciar()` (a vigia uma vez por segundo, seção 5.1) |
| `src/main/resources/data/devilsden_terra/tags/entity_types/do_nether.json` (**novo**) | `minecraft:piglin`, `minecraft:hoglin`, `minecraft:wither_skeleton`, `minecraft:ghast`. É o gancho da etapa 4 (seção 8) |
| `src/main/java/com/devilsden/terra/mixin/SemMobsComunsMixin.java` | **só o javadoc**: "nenhum mob comum; os 4 do Nether entram pelo DiretorDoNether (02/12/2026)" |

### 1.2 Ruínas (`mods/ruinas`), onde mora o diretor

O diretor mora nas Ruínas porque precisa do `Povoados`, e o mod criaturas não depende das ruínas. Pacote novo: `com.devilsden.ruinas.nether`.

| arquivo | faz |
|---|---|
| `nether/ParametrosDoNether.java` (**novo**) | todos os números da seção 3, num lugar só |
| `nether/PopulacaoDoNether.java` (**novo**, conta pura, sem `Level`) | os alvos por jogador (seção 3), testável no JUnit |
| `nether/LugarDoNether.java` (**novo**) | acha a coluna e a altura por tipo de mob (seção 4.2) |
| `nether/DiretorDoNether.java` (**novo**) | o tique (seção 4.1) |
| `DevilsDenRuinas.java` (`onInitialize`, linha 43) | `DiretorDoNether.iniciar()` |
| `estrada/Rodovias.java` e `povoado/Povoados.java` | **nada muda**. O diretor usa só `Rodovias.de(level).povoados().nosPerto(x, z, 1)` e `Povoado.distancia/raio/tipo`, sem plantas. **Proibido** chamar `trechosPerto`, `metropolesPerto` ou `plantasPerto`: refazer uma planta custa de 295 a 752 ms (medido em 26/11/2026) |

### 1.3 Criaturas (`mods/criaturas`)

| arquivo | muda |
|---|---|
| `src/main/resources/data/minecraft/loot_tables/entities/piglin.json` (**novo**, escrito à mão como os `blocks/*.json` do mesmo mod) | seção 6. **Não** passar pelo `lab/gera_loot.py`: o `rmtree` dele já apagou 244 tabelas em 20/11/2026 |
| `noite/KitDaPrimeiraNoite.java` (`darSeFalta`) | mais `new ItemStack(Items.WOODEN_SWORD, ParametrosDaNoite.KIT_ESPADAS)`, só quando `DevilsDenTerra.ehTipoDoErmo(jogador.serverLevel())` (seção 5.2) |
| `noite/ParametrosDaNoite.java` (perto da linha 308) | `KIT_ESPADAS = 1` |
| `noite/LugarDeNascer.java` (linhas 197 e 287) | `\|\| ProtecaoDoInicio.bloqueia(level, pes)` ao lado do `closerToCenterThan(..., LONGE_DO_PONTO_DE_NASCER)` (seção 5.1) |

### 1.4 Dev (`mods/dev`, nunca entra no pack)

| arquivo | faz |
|---|---|
| `ComandosNether.java` (**novo**), registrado no `DevilsDenDev` | `/dd nether contagem RAIO NOME`, `/dd nether encher TIPO N`, `/dd nether limpar`, `/dd nether drops N NOME`, `/dd nether pausar on\|off` (seção 7.2) |
| o passo de roteiro `medir_tique SEGUNDOS NOME` (no `Roteiro` e no `ExecutorRoteiro`) | lê `MinecraftServer.tickTimes` (`long[100]`, linha 215; preenchido na linha 831) uma vez por tique. Grava `saida/NOME/tiques.csv` (o tique e os ms) e `resumo.csv` (a média, a mediana, o p95, o p99 e o pior) |
| `gametest/GameTestsE2.java` (**novo**) | seção 7.1 |
| `roteiros/topo-nether-e2-*.txt` (**novos**) | seção 7.2 |

## 2. O piglin sempre hostil e sem troca: `PiglinSemTrocaMixin`

`@Mixin(PiglinAi.class)`. São 4 injeções `@At("HEAD")`, `cancellable`, e cada uma só age com `RegrasDoNether.ativo(piglin.level())`. Esse método é `DevilsDenTerra.ehTipoDoErmo(level)` ou a chave estática dos GameTests (seção 7.1). Ele pode morar no próprio `DevilsDenTerra`.

| alvo (conferido em `PiglinAi.java`) | assinatura | o que faz |
|---|---|---|
| `isWearingGold` (linha 634) | `public static boolean isWearingGold(LivingEntity)` | devolve `false`. É chamado só no `PiglinSpecificSensor` (linhas 84 e 110). Assim o `NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD` sempre se preenche, e o `findNearestValidAttackTarget` (linhas 495-520) mira o jogador com ou sem ouro |
| `canAdmire` (linha 546) | `protected static boolean canAdmire(Piglin, ItemStack)` | devolve `false`. O `mobInteract` (linha 533) cai no PASS: dar o lingote não faz nada |
| `wantsToPickup` (linha 450) | `protected static boolean wantsToPickup(Piglin, ItemStack)` | devolve `false` quando o item é `Items.GOLD_INGOT` ou está na tag `minecraft:piglin_loved`. A comida e as armas seguem como o jogo. Sem pegar o ouro do chão, o `ADMIRE_ITEM`, que vem antes do `FIGHT` no `updateActivity`, não acontece |
| `getBarterResponseItems` (linha 439) | `private static List<ItemStack> getBarterResponseItems(Piglin)` | devolve a lista vazia. É a rede de segurança: a obsidiana (40 de 459 na `gameplay/piglin_bartering`) e a obsidiana chorona nunca saem |

- Esvaziar a tag `piglin_loved` ou a tabela de troca por datapack **não basta**: o lingote e o `ArmorMaterials.GOLD` estão fixos no código. Além disso, isso valeria em todo mundo do save.
- **O piglin bruto** já é sempre hostil, mas só nasce por estrutura. **Fica fora** (o dono não pediu).
- **O piglin bebê** (20% no `Piglin.finalizeSpawn`, linhas 211-213) nunca ataca, porque o `StartAttacking` pede `isAdult`. Padrão adotado: o diretor dá `setBaby(false)` depois do `finalizeSpawn`, e todo piglin nasce adulto com a arma (pergunta 4).

## 3. Os números (todos PROPOSTA até a medida da seção 7.3)

### 3.1 O raio de presença e o anel de nascer

| nome | valor | por quê |
|---|---|---|
| `RAIO_DE_PRESENCA` | 64 blocos | **PROPOSTA**: o mesmo `NASCER_LONGE` da noite (`ParametrosDaNoite`, linha 160) |
| `NASCER_PERTO` e `NASCER_LONGE` | 24 e 64 | **PROPOSTA**: o anel da noite; fora da vista de todos os jogadores |
| `LUGARES_POR_TIQUE` | 6 colunas | **PROPOSTA**: o `LUGARES_POR_TIQUE` da noite |
| um evento de nascer | no máximo 1 por segundo, por jogador e por tipo | **PROPOSTA**: a cidade enche aos poucos, sem "aparecer" de uma vez |

### 3.2 Os piglins por cidade ("quanto maior a cidade, mais piglins")

O alvo de piglins vivos perto de um jogador:

`alvo = round( Σ_tipo fração(tipo) × CHEIO(tipo) )`, limitado ao `TETO_PIGLINS`.

A `fração(tipo)` é a parte de 64 amostras fixas do círculo de presença que cai dentro de um disco desse tipo. Os discos vêm do `nosPerto(x, z, 1)` (9 células cacheadas no `cacheDeVilas`), com `distancia < raio`. É uma conta pura no `PopulacaoDoNether`.

| tipo do código | `CHEIO` (o círculo de 64 todo dentro do disco) | disco no jogo |
|---|---|---|
| METROPOLE | **12** (PROPOSTA) | 433 a 593 |
| VILA | **6** (PROPOSTA) | 103 a 171 |
| RUINA | **0** (PROPOSTA: a ruína não é cidade) | 16 a 39 |
| fora dos discos | 0 | — |

- "Maior, mais piglins" vale duas vezes. No que o jogador vê, a metrópole é duas vezes mais densa. No total, ela tem de 6 a 33 vezes a área da vila.
- `TETO_PIGLINS` = 12 por jogador (**PROPOSTA**).
- A contagem é feita uma vez por segundo com `level.getEntities(EntityTypeTest, AABB do raio de presença, e -> e.getTags().contains("devilsden_nether"))`. Os do mesmo tipo dentro da caixa contam, então dois jogadores juntos dividem o alvo e não somam dois.

### 3.3 Os outros três

| mob | onde (o dono / a proposta) | alvo por jogador | grupo |
|---|---|---|---|
| hoglin | o dono: "fora das cidades, nas grandes estradas e nos descampados, em todos os 5 biomas". A proposta: fora dos discos de vila e metrópole mais uma folga de **16** blocos, a céu aberto (`canSeeSky` na cabeça). A rodovia e o descampado são os dois "a céu aberto fora da cidade" | **4** | **2 a 3** |
| wither skeleton | o dono: "nos vulcões e arredores". A proposta: o bioma `devilsden_terra:terras_vulcanicas`, ou até **32** blocos da borda dele, por 4 amostras de bioma (N, S, L, O) a 32 blocos da coluna | **4** no bioma, **2** nos arredores | 1 |
| ghast | o dono: "principalmente nos desertos". A proposta: **3** no `devilsden_terra:deserto_queimado` e **1** nos outros 4 biomas (cidades incluídas, porque o dono não as tirou) | 3 / 1 | 1 (`getMaxSpawnClusterSize` = 1) |

- `TETO_GLOBAL` de todos os 4 juntos: **60** (**PROPOSTA**).
- Os tetos não passam pelo teto de 70 MONSTER do jogo: o nascer natural segue sem lista, e o diretor põe com `addFreshEntity`. O diretor da noite tem os tetos dele (`CACADORAS_TETO` = 3). Não há disputa de vaga.
- **A hora e a luz.** O diretor põe a qualquer hora e com qualquer luz. O dono não deu regra de luz, e a do jogo esvaziaria a rua de dia e o vulcão de dia. A noite é a etapa 4 (o gancho está na seção 8).
- **A dificuldade.** No Pacífico, o jogo apaga o ghast e o wither skeleton, que são `Monster` com `shouldDespawnInPeaceful` true (`Mob.checkDespawn`, linha 677). O diretor não os põe no Pacífico. O piglin (`shouldDespawnInPeaceful` false, `Piglin.java:226`) e o hoglin (Animal, padrão false) ficam no Pacífico, mas não ferem: o `Player.hurt` zera o dano no Pacífico (linha 843). Assim a metrópole fica "infestada" também no Pacífico, que é como o jogo já trata esses dois.

## 4. O diretor

### 4.1 `DiretorDoNether.tique(ServerLevel)`, no `ServerTickEvents.END_WORLD_TICK`

1. **A saída rápida:** `level.dimension() != Level.OVERWORLD || !DevilsDenTerra.ehTipoDoErmo(level)` → nada. Também nada com o `doMobSpawning` desligado ou com o `/dd nether pausar`.
2. **Uma vez por segundo, por jogador** (o jogador escalonado pelo tique, como a noite):
   - pula o espectador;
   - calcula os alvos (seção 3) e conta os vivos com a marca `devilsden_nether`;
   - para cada tipo abaixo do alvo, e se o `TETO_GLOBAL` deixar, agenda 1 evento.
3. **A cada tique, no máximo 6 colunas** (`LUGARES_POR_TIQUE`) entre os eventos agendados, cada uma pelo `LugarDoNether`. Com o lugar achado:
   - `EntityType.create(level)` e `moveTo(x + 0,5, y, z + 0,5, yaw sorteado, 0)`;
   - `mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null)`. É o equipamento do jogo: a besta ou a espada de ouro do piglin, a espada de pedra do wither skeleton, e o `initMemories`;
   - no piglin, `setBaby(false)` (pergunta 4);
   - `mob.addTag("devilsden_nether")`;
   - `level.addFreshEntityWithPassengers(mob)`.
4. **Nunca** `setPersistenceRequired()`. O despawn é o do jogo (`Mob.checkDespawn`): a mais de 128 blocos sai na hora, e depois de 32 blocos com 600 tiques parados sai ao acaso (1 em 800). Com isso a população segue o jogador e não pesa longe.
5. **A proteção do início:** antes do `addFreshEntity`, `ProtecaoDoInicio.bloqueia(level, pos)` recusa.
6. **O gancho da noite** (seção 8): `RegraDaHora.podeNascer(level, tipo)`, que hoje devolve sempre `true`.
7. **O relógio:** o diretor mede o próprio custo (`System.nanoTime` em volta do tique) e escreve no log, a cada 60 s, a média e o pior, para a prova da seção 7.3.

### 4.2 `LugarDoNether`: a coluna e a altura

Para cada tentativa:

- **A coluna:** um ponto ao acaso no anel de 24 a 64 blocos.
- **Antes de ler bloco:** `level.isPositionEntityTicking(pos)` (a regra da noite).
- **Fora da vista de todos:** a mesma ideia do `LugarDeNascer.foraDaVistaDeTodos`. As Ruínas não enxergam o criaturas, então é uma cópia pequena: o ângulo com o olhar maior que o campo de visão, ou o `clip` bloqueado.

A altura por tipo:

- **Piglin**: dentro do disco de vila ou metrópole. Desce do `Heightmap MOTION_BLOCKING_NO_LEAVES` até 48 blocos abaixo e junta os lugares válidos: `NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, level, pos, type)` (linha 345, público) e `level.noCollision(type.getAABB(x, y, z))`. Sorteia um deles por igual: o telhado, um andar ou a rua (**PROPOSTA**; a contagem por altura da seção 7.2 confere). Recusa embaixo o `nether_wart_block`, a mesma regra do `Piglin.checkPiglinSpawnRules`.
- **Hoglin**: fora dos discos mais a folga, no topo da coluna, a céu aberto, com a mesma checagem ON_GROUND e de colisão.
- **Wither skeleton**: o bioma ou os arredores do vulcão, no topo, com ON_GROUND e colisão. Recusa o líquido.
- **Ghast**: o topo da coluna, com a caixa 4,0 × 4,0 livre (`noCollision` com a AABB do tipo; `EntityType.java:287`).
- **Nenhum** nasce a menos de 24 blocos do ponto de nascer do mundo (a regra do jogo e da noite).

### 4.3 O custo esperado (sem medida ainda)

- **O diretor:** por segundo e por jogador, 9 consultas cacheadas, 64 contas de distância, 1 a 4 `getEntities` numa caixa de 128 e no máximo 6 colunas por tique, com até 48 leituras de bloco cada. Espera-se menos de 0,1 ms por tique (**PROPOSTA de régua**: média ≤ 0,2 ms).
- **O peso de verdade é a IA dos mobs.** O `Brain.tick` do piglin roda todo tique: 7 atividades, cerca de 40 memórias e 5 sensores a cada 20 tiques. O `NEAREST_ITEMS` olha uma caixa de 65 × 33 × 65 com ordenação; o `PIGLIN_SPECIFIC` lê 2.601 blocos procurando o repelente. O hoglin é parecido, mas mais leve. O ghast e o wither skeleton usam o `GoalSelector`, que é mais barato.
- Por isso os tetos da seção 3 só se fixam pela medida da seção 7.3.

## 5. O início

### 5.1 Os 100 blocos sem inimigo, "só ao criar o mundo": `ProtecaoDoInicio` (terra)

- **O que guarda:** um `SavedData` `devilsden_inicio` no `overworld().getDataStorage()`, só com `ativa` (boolean). O ponto é o `level.getSharedSpawnPos()`: com o `spawnRadius` em 0, ele é o lugar exato do primeiro nascer.
- **`marcar(level)`:** chamado no `NascerPelaDificuldadeMixin`, que só roda no mundo novo. Grava `ativa = true` só se `ehTipoDoErmo(level)`. Um save existente nunca passa por ali.
- **`bloqueia(level, pos)`:** devolve `ativa && pos a menos de RAIO_DO_INICIO = 100` (o dono) do ponto, numa distância ao quadrado. Vale para o diretor do Nether e para o `LugarDeNascer` dos pesadelos (os pesadelos contam como "inimigo"; pergunta 3).
- **`iniciar()`:** a vigia, uma vez por segundo. Se `ativa` e algum jogador (fora o espectador) estiver a mais de 100 blocos do ponto, faz `ativa = false` e `setDirty`. Daí em diante, renascer não protege mais. É o padrão adotado para "só ao criar" (pergunta 3).
- **Na criação o mundo já está limpo de inimigos:** o jogo não gera monstro no worldgen (`spawnMobsForChunkGeneration` só gera a categoria CREATURE), os biomas não têm lista, e as criaturas da noite não se salvam no disco. Não é preciso varrer nada.
- **Fica fora:** o mob que nasce fora dos 100 blocos e anda para dentro (o piglin persegue). Repelir ou apagar na borda tem custo e o dono não pediu.

### 5.2 A espada de madeira

- Vai no `KitDaPrimeiraNoite.darSeFalta`, com a marca que já existe (`EstadoDaNoite.Jogador.kit`): uma vez por jogador por mundo, nunca de novo, nem depois de morrer. Recebe 1 `wooden_sword`, nova, só se `ehTipoDoErmo`.
- Os mundos da 0.2.4 não ganham a espada: lá o kit já foi dado e o tipo é outro.
- No multijogador, o amigo que entra depois também ganha a espada, como já ganha o kit (pergunta 5).

### 5.3 O conflito do nascer (não decidido; pergunta 1)

O pedido diz "o jogador nasce dentro de uma cidade, infestada de piglins". Hoje o `NascerPelaDificuldadeMixin` / `OndeONascer.alvo` faz assim:

- o Pacífico, o Fácil e o Normal nascem na **metrópole**;
- o Difícil nasce na **vila**, a até 1/3 do raio do centro, num disco de 103 a 171. A bolha de 100 blocos cobre quase a vila inteira, então o jogador não vê a infestação;
- o Hardcore nasce no **ermo**, a pelo menos 1.000 blocos da borda de qualquer cidade.

**Padrão adotado:** o nascer não muda nesta etapa, e só a metrópole cumpre as duas regras.

## 6. O drop do piglin: `entities/piglin.json`

A tabela do jogo é **vazia** (`VanillaEntityLoot`, linhas 1025-1049). A obsidiana só vinha da troca, que a seção 2 corta. A tabela nova tem 3 pools, e **cada pool** leva a condição `minecraft:location_check` com `predicate.biome`, num `minecraft:any_of` dos 5 biomas: `devilsden_terra:floresta_morta`, `leito_seco`, `deserto_queimado`, `ermo_de_pedra` e `terras_vulcanicas`. No Nether real, o piglin segue com a tabela vazia.

| pool | entradas e pesos (**PROPOSTA**: o dono disse "diferentes tipos de carne crua", "carvão" e "gravetos") | quantidade |
|---|---|---|
| 1, a carne crua | `porkchop` 30, `beef` 25, `mutton` 20, `chicken` 15, `rabbit` 10 | 1 a 2, mais 0 a 1 por nível de saque (`looting_enchant`) |
| 2, o carvão | `coal` | uniforme de -1 a 1 (a forma do wither skeleton: cerca de 1 em 3 dá 1) |
| 3, os gravetos | `stick` | 0 a 2 |

- **Sem `killed_by_player`** (**PROPOSTA**): a carne também cai quando o piglin morre para o hoglin, o wither skeleton ou, na etapa 4, o pesadelo. O dono a quer como a principal comida.
- **Fora da tabela, e como o jogo faz:**
  - o equipamento: a arma de ouro e as peças de ouro, 8,5% por peça e só morto pelo jogador;
  - o inventário de 8 espaços, com o que o piglin pegou do chão;
  - o hoglin dá de 2 a 4 porkchops e de 0 a 1 couro;
  - o wither skeleton dá carvão, ossos e o crânio;
  - o ghast dá a lágrima e a pólvora.

  Nada disso tem obsidiana.
- A carne crua rende 3 de fome e 0,3 de saturação (o frango, 2, com 30% de chance de Fome). A fornalha é a do jogo.

## 7. As provas (seguindo `docs/arquitetura/05-ferramentas-de-teste.md`)

### 7.1 Os testes de unidade (JUnit, sem o jogo)

| teste | onde | confere |
|---|---|---|
| `PopulacaoDoNetherTest` | `mods/ruinas/src/test/.../nether/` | com o `Povoados.doJogo` numa semente fixa (o molde do `OndeONascerTest`): no miolo da metrópole o alvo é 12; no miolo da vila, 6; na ruína e fora, 0; na borda, um valor entre os dois; nunca passa do teto; o alvo da metrópole é maior que o da vila em 100% das 200 amostras |
| `LugarDoNetherTest` | o mesmo | o predicado da zona (sem `Level`): o hoglin é recusado dentro do disco mais 16 e aceito fora; os "arredores" do vulcão pelas 4 amostras, com um bioma falso |
| `ProtecaoDoInicioTest` | `mods/terra/src/test/...` | a conta pura: bloqueia a 99,9 blocos, libera a 100; inativa não bloqueia; desliga quando o jogador passa de 100 |
| `PiglinLootTest` | `mods/criaturas/src/test/...` | lê o JSON: 3 pools; nenhuma `obsidian` nem `crying_obsidian`; os 5 ids de bioma em toda pool; todo item existe no registro do 1.20.1; os pesos somam 100 |
| `ErmoTest` (ou uma linha no teste do tipo da etapa 1) | `mods/terra/src/test/...` | o `ermo.json` tem `piglin_safe` true e o resto igual ao overworld |

**Os GameTests** ficam em `mods/dev/.../gametest/GameTestsE2.java`. A estrutura de teste não é do tipo ermo, então o mixin lê uma chave estática, `RegrasDoNether.forcarNosTestes`, que só os GameTests ligam (o mod dev nunca entra no pack). Cada teste desliga a chave no fim.

1. O jogador falso com o peitoral de ouro e um piglin adulto a 6 blocos: em até 100 tiques, o `ATTACK_TARGET` do piglin é o jogador.
2. Um `gold_ingot` largado a 2 blocos do piglin: em 200 tiques ele não pega (o item segue no chão) e não ganha o `ADMIRING_ITEM`.
3. O `mobInteract` com o lingote na mão devolve PASS e não tira item da mão.
4. Um porkchop no chão: o piglin pega, porque a comida segue como o jogo.
5. Com a chave desligada, o piglin do jogo volta a não atacar quem usa ouro (o controle).
6. O `KitDaPrimeiraNoite.darSeFalta` num mundo do tipo ermo dá 1 espada de madeira; no outro tipo, não dá.

### 7.2 As provas no jogo (roteiros novos em `mods/dev/roteiros/`)

`/dd nether contagem RAIO NOME` grava `saida/NOME/nether.json` com:

- a contagem por tipo;
- a contagem por bioma da posição;
- a contagem por povoado (o tipo, o centro e o raio) e "fora";
- a contagem por altura relativa ao chão: a rua, um andar ou o telhado;
- os persistentes, os bebês, os `zombified_piglin` e os `zoglin`;
- os inimigos a menos de 100 blocos do ponto, e o estado da `ProtecaoDoInicio`.

| roteiro | passos | passa se |
|---|---|---|
| `topo-nether-e2-criacao.txt` | `mundo teste_e2_criacao 20261003 normal`, `sobrevivencia`, `esperar 1200` parado, `dd nether contagem 128 criacao_0`; depois `dd ir` a 150 blocos, `esperar 200`, a contagem; volta ao ponto, `esperar 2400`, a contagem | no 1º minuto, **0** inimigos (os do Nether e os pesadelos) a menos de 100 blocos, e a proteção "ativa"; o inventário tem a `wooden_sword` (linha no log); depois de sair, a proteção fica "desligada" e os piglins voltam a nascer perto do ponto |
| `topo-nether-e2-criacao-dificil.txt` | o mesmo no `dificil` (a vila) | a mesma regra. Registra quantos piglins a vila tem fora da bolha (o número vai ao dono, pergunta 1) |
| `topo-nether-e2-cidades.txt` | `dd metropole ir rotatoria 0 cima 0 6`, `esperar 1200`, contagem; o mesmo numa vila, numa ruína e no ermo a mais de 300 da borda; ao meio-dia e à meia-noite | metrópole > vila > ruína = 0; no ermo, 0 piglin; a média de piglins vivos na metrópole a ± 2 do alvo (12); a rua tem piglins de dia; **0** zombified_piglin e **0** zoglin depois de 1.200 tiques; os persistentes contados (seção 9) |
| `topo-nether-e2-biomas.txt` | `dd ir_bioma` nos 5 biomas, longe de cidade, `esperar 1200` e contagem em cada um, mais a borda do vulcão | hoglins > 0 nos 5 biomas e 0 dentro dos discos; ghasts no deserto ≥ 2 × a média dos outros biomas; wither skeleton só no vulcão e a até 32 blocos dele; nenhum outro mob do jogo (fora os 4) na contagem |
| `topo-nether-e2-troca.txt` | `sobrevivencia`, a armadura de ouro inteira (`item replace`), `dd nether encher piglin 1` a 8 blocos, `esperar 200`; depois `give gold_ingot` e jogar no chão | o piglin ataca (a vida do jogador cai; o `jogador.csv` com `dd teste jogador parado`); o lingote segue no chão |
| `topo-nether-e2-drops.txt` | `/dd nether drops 2000 drops` (rola a tabela 2.000 vezes com o contexto de morte num bioma DD e uma vez no Nether real) | 0 obsidiana; a carne em 100% das rolagens no DD; as proporções de carne a ± 3 pontos dos pesos; no Nether real, a tabela vazia |
| `topo-nether-e2-antigo.txt` | um mundo do tipo `minecraft:overworld` (o molde do `topo-nether-e1-antigo`) | 0 mob do Nether depois de 1.200 tiques; o piglin com ouro neutro (o mixin não age) |

### 7.3 O desempenho (a medida que fixa os tetos)

O `topo-nether-e2-desempenho.txt` roda no centro de uma metrópole, à distância 12, com `dd nether pausar on`. Para cada N de 0, 12, 24 e 48 piglins: `dd nether limpar`, `dd nether encher piglin N`, `esperar 200` e `medir_tique 60 piglins_N`. Depois o mesmo com 4 hoglins, 4 wither skeletons e 3 ghasts. Por fim, `pausar off` e `medir_tique 120 diretor_cheio`, mais o `medir_fps 60` da E1 na mesma cena.

**A régua (PROPOSTA):** o teto adotado é o maior N em que a média do tique fica ≤ a base + 3 ms e o p99 < 50 ms; o diretor, com média ≤ 0,2 ms pelo log; o FPS a ≤ 5% da base. Se 12 piglins passarem da régua, é a trava de coerência: os números vão ao dono, sem baixar o alvo em silêncio.

### 7.4 Antes de dar por terminado

- `gradlew.bat build` no terra, no ruinas, no criaturas e no dev, **um build inteiro por vez**.
- `python lab/t_docs.py`.
- Os docs:
  - `21-as-criaturas.md`: o diretor do Nether e o kit;
  - `22-o-loot.md`: o drop do piglin;
  - `06-o-chao-do-mundo.md`: a proteção do início;
  - `05-ferramentas-de-teste.md`: o `medir_tique`, o `/dd nether` e os roteiros;
  - `01-ambiente.md`, se entrar script;
  - a situação em `docs/design/estudos/topo-do-nether/`.
- A memória `sem-mobs-comuns.md` reescrita **antes** do código (os 4 do Nether entram pelo diretor), e o `python lab/backup_memoria.py`.

## 8. Os ganchos

**A etapa 3, o lampião no drop:**
- a tabela ganha um 4º pool quando o item existir (uma tabela que cita item inexistente falha ao carregar);
- o `PiglinLootTest` lista os pools esperados; a etapa 3 acrescenta o 4º e o peso;
- a seção 6 deste documento fica como o lugar do número.

**A etapa 4, a noite:**
- **`RegraDaHora`**: a interface do `DiretorDoNether` (`podeNascer(ServerLevel, EntityType<?>)`), que hoje sempre devolve `true`. A noite troca por "não nasce à noite".
- **A marca `devilsden_nether`** em todo mob do diretor: a fuga para os abrigos e o despawn fora da vista à noite agem só nos marcados. Os abrigos leem o `Povoado` (o centro e o disco), sem planta.
- **A tag de entidade `#devilsden_terra:do_nether`**: o pesadelo mira por ela, sem o criaturas depender das ruínas.
- **Nada persistente**, salvo o piglin que pegou equipamento (o `Mob.setItemSlotAndDropWhenKilled`, linha 571, liga o `persistenceRequired`). O despawn da noite tem de cobrir esses também. A contagem da seção 7.2 mostra quantos são.

## 9. Os riscos conhecidos

- **O piglin guarda o que pega.** Ele pega comida e armas do chão, guarda no inventário e solta ao morrer, e fica persistente se equipar algo. Medir quantos ficam persistentes numa hora de metrópole (seção 7.2).
- **As brigas entre os mobs.** Piglin e wither skeleton brigam (o nemesis), e o piglin caça o hoglin adulto (`HUNTED_RECENTLY` de 30 a 120 s): morrem mobs sem o jogador, perto das bordas e do vulcão.
- **O ghast.**
  - Não tem teto (`has_ceiling` false): voa ±16 blocos por meta e só mira o jogador com |Δy| ≤ 4 (`Ghast.java:51`). Pode subir e ficar alto, sem atacar e barulhento (volume 5,0). A contagem por altura mostra.
  - A bola de fogo, com o `mobGriefing` ligado, quebra blocos e põe fogo (pergunta 6).
- **O mobGriefing.** Desligá-lo também tira do piglin a coleta de itens (`Piglin.java:423-425`).

## 10. O que fica fora desta etapa

- O piglin bruto.
- As texturas novas e os piglins em bando.
- O lampião (etapa 3).
- A fuga noturna, o despawn noturno e o ataque dos pesadelos aos mobs do Nether (etapa 4).
- O portal e os bosses.
- O frio.
- Mudar o nascer pela dificuldade (pergunta 1).
- A preferência do hoglin pela rodovia: faltaria um `Rodovias.rodoviaPerto`, e o `daRegiao` é privado. A céu aberto fora da cidade já cobre a estrada e o descampado.
- Repelir os mobs da bolha de 100.
- As tabelas de loot dos móveis e dos carros, que ficam como estão.
