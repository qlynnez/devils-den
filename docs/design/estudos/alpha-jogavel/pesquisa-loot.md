# O loot da Alpha: os guardados, a busca, o equilíbrio e os veículos

atualizado: 19/11/2026
cobre: o pedido 2 da Alpha jogável (nenhum baú do jogo no mapa; comida, espadas e armaduras do jogo nos móveis que guardam e nos veículos): o que o projeto já tem, os contêineres e as tabelas de loot da 1.20.1 lidos na fonte do jogo, quantos blocos com ficha cabem, o Lootr, a busca nos jogos e a proposta para o Minecraft, a fome e as faixas de comida, espada e armadura pelo lugar, e o loot nos veículos de vários blocos

> Relatório da frota de planejamento de 19/11/2026, **só leitura** (nada do projeto mudou). O pedido do dono está em
> [[../../03-alpha-jogavel]]. **FATO** = lido no código do projeto (caminho:linha), na fonte do Minecraft 1.20.1 + Fabric API 0.92.12
> pelo `python lab/fonte_mc.py` (marcado **[jogo]**, nomes Mojmap, caminho relativo ao jar), nos documentos ou na web (com a URL).
> **PROPOSTA** = do agente; nada aqui é decisão do dono. "Não confirmado" = procurei e não achei fonte que feche.

## 0. Em uma página

**Os fatos que mudam o plano**
1. **O loot já funciona e tem a lógica que o dono aprovou** (M3d, 06/10/2026): o Arquiteto põe baús e barris do jogo no desenho do
   prédio, a Construcao grava a tabela e a semente, e a decoração troca cada um pelo **móvel guardado** do cômodo com o mesmo loot. Na
   metrópole de teste: 967 guardados em 979 prédios, 16% vazios (saqueados). O loot é sorteado na **primeira abertura**, como no jogo.
2. **Só 19 móveis têm inventário**, e os que a decoração põe por conta própria **nascem vazios**: a base militar inteira (o paiol, o
   alojamento) não tem loot nenhum hoje. Estantes, prateleiras, gôndolas, mochilas, malas e bolsas não guardam nada.
3. **Os veículos não abrem**: nenhum bloco do Carros tem `use`; quebrar o veículo "não solta nada"; e a ficha do veículo vai **inteira**
   para o cliente (o inventário, se entrar na ficha, iria junto).
4. **O baú do jogo ainda pode sobrar** quando a troca falha (a região que não deixa escrever, o prédio cuja conta falha): nenhum teste
   conta "zero baús do jogo".
5. **A 1.20.1 usa `functions`, `conditions` e a pasta `loot_tables`**; a página do wiki hoje mostra o formato da 26.x (`modifier`,
   `condition`, `loot_table`). O JSON errado não quebra o build: só falha ao carregar os dados.
6. **`enchant_randomly` sem lista sorteia entre quase todos os encantamentos**, inclusive a Maldição do Vínculo e o Remendo.
7. **A tabela que dá mais pilhas que lugares perde o resto** ("Tried to over-fill a container"): importa para a mochila e o porta-luvas.
8. **Guardado parado não custa tique**: nenhum guardado nem veículo tem ticker; o custo é disco, carga do chunk e (nos veículos) o
   desenho por BER, que já existe.
9. **A fome:** andar não gasta; correr, pular, bater e, sobretudo, **curar** (6 de exaustão por ponto de vida) gastam. Um dia típico de
   20 min com luta gasta **~50 pontos** (fome + saturação) = ~4,5 pães (conta do agente).
10. **Segurar o botão direito repete o clique a cada 4 tiques** sem código no cliente: dá para fazer a busca cronometrada só no servidor.
11. **A Fabric API 0.92.12 do 1.20.1 já tem a API de anexos** (experimental, no chunk e no bloco com ficha): dá o "já revirado" sem bloco
    com ficha e o loot por jogador sem o Lootr.

**As propostas centrais** (detalhe nas seções 3 a 6)
- A tabela sai do **papel do móvel** (comida, roupa, arma, geral, remédio) × o **nível do lugar** (T0 casa → T4 militar), e não só do tipo
  de prédio: a geladeira tem comida, o guarda-roupa tem roupa (a armadura de couro), o armário de armas tem a espada.
- **Dois jeitos de guardar:** o *guardado* (inventário de verdade: armários, geladeiras, malas, compartimentos dos veículos) e o
  *revirável* (sem inventário: estantes, gôndolas, lixeiras; a busca solta os itens e o lugar fica marcado no chunk).
- **A busca segurando o botão direito**, de 1 a 4 s pelo tamanho, com o som de revirar e o **barulho que a criatura ouve**; depois de
  revirado, abre na hora e o móvel fica ABERTO (o sinal de já revirado, que a decoração já desenhou).
- **Os veículos guardam na ficha** (o porta-malas atrás, a cabine e o porta-luvas na frente), escolhidos pelo lugar do clique; os pedaços
  repassam o clique ao bloco do meio, que já sabem achar.
- **As faixas** com a meta "um dia de busca numa área nova acha ~1,5× o que se gasta"; a **fartura configurável** (escassa, padrão,
  farta), como o Project Zomboid.

## 1. O que o projeto já tem (FATO)

### 1.1 O caminho do loot, do desenho ao móvel
| passo | onde | o que faz |
|---|---|---|
| quantos e onde | `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Arquiteto.java:2538` (`guardar`), `:2489` (`quantosGuardados`), `:2525` (`usaBarril`) | põe as peças BAU, BARRIL e BARRIL_DEITADO no Volume: no piso, encostadas numa parede, com teto até 3 andares acima, longe da escada, nunca duas coladas; quantas pelo tipo e pelo tamanho (no máximo 12); o prédio destruído perde parte (chance 0,45 + 0,55 × estado); barril em 11 tipos |
| qual tabela | `Arquiteto.java:2451` (`categoriaDoLoot`) | 14 categorias por tipo de prédio; praça, parque, tanques, pórtico, plataforma, rotatória e feira não guardam |
| o bloco e a tabela | `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Construcao.java:433-436` e `:345-361` (`encher`, `saqueado`, `semente`) | põe o baú e o barril **do jogo**, grava `devilsden_ruinas:chests/<categoria>` com a semente do prédio e da posição; 15% sem tabela (o saqueado: `SAQUEADO = 0.15`, `:65`) |
| o móvel | `mods/decoracao/src/main/java/com/devilsden/decoracao/Mobiliar.java:248-280` (`trocarGuardado`), `:286-305` (`paraOGuardado`) | onde o mundo ainda tem o baú ou o barril, troca pelo móvel guardado do cômodo com a mesma tabela e semente (pelo `load`, nunca pelo `getItem`: `:276-277`); o alto sem espaço vira gaveteiro (`:263`) |
| as tabelas | `lab/gera_loot.py` (`GASTO :33`, `TABELAS :42`, `PROIBIDOS :171`, `entrada :175`, `tabela :192`) | escreve 14 JSON em `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/`: um sorteio comum (1 a 6) e um raro (quase sempre vazio); a ferramenta e a roupa achadas com 15 a 65% da durabilidade |

O único lugar dos mods que põe baú ou barril do jogo é a Construcao (busca por `Blocks.CHEST|BARREL|TRAPPED_CHEST` nos mods: só
`Construcao.java:433-436`), e o mundo não tem estruturas do jogo (`docs/design/01-capitulo-1-ambientacao.md:947`): nenhum baú vem de vila,
mina ou fortaleza.

### 1.2 Os guardados de hoje
- **19 móveis com inventário** (`Mobilia.java:379-381` e os conjuntos das frentes `:520`, `:637`, `:684`, `:740`, `:796`): o arquivo de aço,
  o armário de remédios, o carrinho de emergência, a geladeira de bebidas, o armário de aço, o criado-mudo, o guarda-roupa, a geladeira,
  o gaveteiro, o armário de cozinha, o armário de armas, o armário de bombeiro, a bancada de ferramentas, o tambor; o baú de pé de cama, o
  baú de brinquedos, o guarda-volumes, a geladeira de vacinas e o cofre arrombado. Dos 282 móveis do enum, só esses.
- O inventário é o `GuardadoBlockEntity` (`mods/decoracao/src/main/java/com/devilsden/decoracao/bloco/GuardadoBlockEntity.java:28`): 27
  lugares fixos (`:29`, `:73-75`), o molde do barril do jogo, a tela de baú de 3 fileiras (`:93-95`) e **o som do barril em todos**, de madeira
  ou de metal (`:33`, `:38`) — liga com o pedido 3 (o som de cada material).
- `BlocoGuardado.use` abre a tela (`bloco/BlocoGuardado.java:40-47`); quebrar solta o que tem (`:60-63`).
- "Os que o Interiores põe nascem vazios (já revirados); só os que eram baú levam a tabela" (`docs/arquitetura/14-a-decoracao.md:70`).
- **O estado ABERTO desenhado é o vazio** (`Mobilia.java:470`; 12 móveis abrem: `:474-475`). O cofre fechado "é o raríssimo, para o loot
  overhaul: o inventário dele nasce vazio" (`Mobilia.java:787-788`), 1 em cada 10 cofres (`14-a-decoracao.md:1105`). O armário de armas
  aberto mostra as armas (a resposta 2 do dono, 18/10/2026: "aberto ou fechado, com as armas visíveis"; `InterioresDaBase.java:46`,
  `PAIOL_ABERTO = 0.40`, `ARMARIO_ABERTO = 0.25`: `:57`, `:59`).
- A mochila (4A) não tem colisão mas continua clicável: a forma de contorno fica, só a de colisão é vazia (`bloco/BlocoMovel.java:112-119`).

### 1.3 As tabelas de hoje e o que foi medido
Medido (M3d, `docs/arquitetura/08-cidades-e-estradas.md:1978-1981`): por prédio quase inteiro, a casa tem 0,5 guardado, o sobrado 1,5, o
edifício 2,5, a torre 3,1, o mercado 3,5, o hospital 4,0, o shopping 6,4; cada guardado traz de 1,7 a 4,8 pilhas; na metrópole de teste,
979 prédios, 967 guardados, 158 saqueados (16%). Uma metrópole de teste tinha 231 casas, 181 sobrados, 238 edifícios, 64 torres, 74 lojas,
20 farmácias, 11 conveniências, 2 mercados, **1 delegacia**, 1 bombeiros (`08-cidades-e-estradas.md:1946`); no mundo 11, **0,77 delegacia e
3,4 bloqueios policiais por metrópole** (`docs/arquitetura/09-os-carros.md:1640-1643`); a base militar fica em **~15% das metrópoles**
(`docs/arquitetura/00-mapa.md:64`).

A comida de cada guardado com as tabelas de hoje (**conta do agente** sobre o `lab/gera_loot.py`, com a fome e a saturação do
`Foods.java` [jogo]; "pontos" = fome + saturação; sem descontar os 15% saqueados):

| categoria | sorteios do comum | pontos de comida por guardado | itens de comida por guardado |
|---|---|---|---|
| mercado | 3 a 6 | 50,0 | 10,3 |
| casa | 2 a 4 | 16,7 | 2,8 |
| farmácia | 2 a 5 | 6,9 | 0,8 |
| posto | 2 a 4 | 6,5 | 2,2 |
| escritório | 2 a 4 | 5,5 | 1,6 |
| escola | 2 a 4 | 5,3 | 1,1 |
| delegacia, igreja | 2 a 4, 1 a 3 | 4,1 | 0,7, 0,4 |
| bombeiros, shopping, presídio | — | 3,7, 3,3, 2,8 | < 1 |
| galpão, obra, entulho | — | 0 a 0,8 | 0 |

Hoje um dia típico (~50 pontos, seção 4.2) se paga com **3 guardados de casa ou 1 de mercado**.

### 1.4 O que ainda falta para o pedido 2 (as lacunas)
1. **Baú do jogo que sobra:** o chunk gerado antes da 3ª leva, o baú fora do Volume (`14-a-decoracao.md:1276-1277`), a região que não deixa
   escrever (`Mobiliar.java:250`: aí o baú fica, para não perder o conteúdo) e o prédio cuja conta falha (fica sem móveis). Nenhuma prova
   conta "zero baús e barris do jogo" num mundo gerado.
2. **Móveis que guardam e não têm inventário:** a estante de livros, as prateleiras (de parede, de remédios, porta-pallet), a gôndola, o
   freezer, os balcões e expositores, os carrinhos (de ferramentas, de medicação, de curativo, de anestesia, de limpeza, de compras, de
   bagagem, ambulante), as mesas com gaveta, as caixas de arquivo, a **gaveta no chão**, o cesto de roupa, a caixa de papelão, a **mochila**
   (`Mobilia.java`, 4A) e as **malas e bolsas** do Carros (os miúdos da 2C e da 4C: 749 malas rígidas e 445 bolsas nos dois mundos de
   teste, `mods/carros/src/main/java/com/devilsden/carros/MalasDa4C2.java:53`, `:60`).
3. **Os guardados do Interiores nascem vazios** (`14-a-decoracao.md:70`): a **base militar** (o paiol, o alojamento, a sala de rádio), o
   cofre fechado, o guarda-roupa e a geladeira que não vieram de um baú. O nível mais alto (T4) hoje não tem loot.
4. **Os veículos:** nenhum `use` nos blocos do Carros (`mods/carros/src/main/java/com/devilsden/carros/bloco/`: nenhum `InteractionResult`);
   "quebrar qualquer pedaço quebra o veículo todo, sem soltar nada" (`docs/arquitetura/09-os-carros.md:662`); a ficha vai inteira para o
   cliente (`bloco/CarroBlockEntity.java:201-207`: `getUpdateTag` devolve `saveWithoutMetadata`). O plano antigo do M4b (porta-malas por
   trás, porta pelo lado, uns já saqueados) está em `docs/design/02-roteiro-capitulo-1.md:783-786`.
5. **As tabelas têm o que o dono não pediu para a Alpha:** papel, barbante, vela, garrafa, livro, discos, pepita de ferro, sementes,
   baldes, bússola (`lab/gera_loot.py:42-168`). Algumas sustentam a sobrevivência (as sementes, o balde de água, as pepitas: seção 1.5).
6. **`PROIBIDOS` barra todo item com "diamond"** (`lab/gera_loot.py:171`): é regra do agente ligada aos minérios, não do dono
   ([[sem-restricoes-inventadas]]); a espada e a armadura de diamante ficam como pergunta (seção 8).
7. **Coerência a registrar** (não é contradição): a memória [[loot-overhaul-futuro]] (06/10/2026) diz "o loot será de itens exclusivos do
   modpack"; o pedido de 19/11/2026 diz, **para a Alpha**, comida, espadas e armaduras "padrão do jogo". Vale o de 19/11 para a Alpha; os
   itens próprios (a sucata do M4c) seguem para depois.

### 1.5 O mundo do Devils Den muda a conta
- **Sem animais** (`01-capitulo-1-ambientacao.md:943`; [[sem-mobs-comuns]]): nada de carne nem de couro fora do loot; a comida vem do loot e
  das plantas.
- **Sem água gerada, mas o balde funciona** ([[agua-nao-gerada]]); a regra `waterSourceConversion` vem ligada (`GameRules.java:163-164`,
  `WaterFluid.java:79-80` [jogo]): **dois baldes de água fazem uma fonte infinita**. O balde de água do loot é a chave da plantação irrigada.
- **A plantação seca cresce mais devagar:** a terra arada vale 1 seca e 3 molhada (`CropBlock.java:105-147` [jogo]); num canteiro 3 × 3 a
  chance de crescer por tique aleatório sai 1 em 7 (seca) contra 1 em 3 (molhada) — conta do agente; e só com luz ≥ 9 (`:80`). A batata e
  a cenoura do loot também são semente.
- **Sem minério** ([[sem-minerios-por-enquanto]]): o ferro só vem do loot. A espada de ferro pede 2 barras (18 pepitas), o peitoral 8 barras.
  Madeira e pedra existem: as espadas de madeira e de pedra se fazem no 1º dia; **a malha (cota de malha) não se fabrica** no jogo.
- **Sem dormir** (o pedido): cada dia é o ciclo inteiro, 24.000 tiques = 20 min (`Level.java:82` [jogo]).

## 2. Os contêineres na 1.20.1 (FATO, pela fonte do jogo)

### 2.1 O sorteio na primeira abertura
- `RandomizableContainerBlockEntity` (`net/minecraft/world/level/block/entity/RandomizableContainerBlockEntity.java` [jogo]) guarda
  `LootTable` e `LootTableSeed` (`:27-31`). O `setLootTable(BlockGetter, RandomSource, BlockPos, ResourceLocation)` estático só grava o id e
  uma semente (`:37-41`): **nada é sorteado na geração do mundo**.
- `unpackLootTable(Player)` (`:67-82`) pega a tabela em `level.getServer().getLootData()` (na 1.20.5+ os textos falam de
  `reloadableRegistries()`: não existe aqui, [[../../../aprendizados/o-que-veio-depois-do-1-20-1]]), apaga o `lootTable` (roda uma vez só),
  monta o contexto CHEST com a ORIGIN e, se houver jogador, a sorte dele e o THIS_ENTITY, e chama `LootTable.fill`.
- **Quem dispara o sorteio:** abrir a tela (`createMenu`, `:148-157`) e também `isEmpty`, `getItem`, `removeItem` e `setItem`
  (`:89-127`). Portanto **quebrar o móvel** (o `Containers.dropContents` de `BlocoGuardado.java:63`), um funil ou um comparador também
  sorteiam, sem jogador (sorte 0). O espectador não abre o que não foi sorteado (`canOpen`, `:143-146`).
- **A semente decide:** a semente diferente de zero cria um `RandomSource` próprio (`LootContext.java:100-104` [jogo]); com a semente do
  prédio e da posição (`Construcao.java:359-361`), **o mesmo mundo dá o mesmo loot no mesmo móvel**.
- `LootTable.fill` (`LootTable.java:134-153` [jogo]) sorteia as pilhas, embaralha os lugares vazios e espalha as pilhas grandes em pedaços
  (`shuffleAndSplitItems`, `:155-188`); **se sobrarem pilhas sem lugar, registra "Tried to over-fill a container" e o resto some**
  (`:141-145`).
- O wiki confirma o comportamento: "the loot table generates its content when it is opened" (https://minecraft.wiki/w/Loot_table).

### 2.2 O formato da tabela na 1.20.1
| nível | chaves na 1.20.1 | fonte [jogo] |
|---|---|---|
| tabela | `type` (ex.: `minecraft:chest`), `pools`, `functions`, `random_sequence` (opcional, desde a 1.20) | `LootTable.java:248-267` |
| sorteio (pool) | `rolls` (obrigatório), `bonus_rolls` (padrão 0), `entries`, `conditions`, `functions`; sorteios = rolls + ⌊bonus_rolls × sorte⌋ | `LootPool.java:181-191`, `:95` |
| entrada | `type` (`minecraft:item`, `empty`, `tag`, `loot_table`, `group`, `alternatives`, `sequence`, `dynamic`), `name`, `weight` (padrão 1), `quality` (padrão 0; peso = ⌊weight + quality × sorte⌋), `functions`, `conditions` | `LootPoolEntries.java:10-17`, `LootPoolSingletonContainer.java:116-117`, `:142-143` |
| a chave do tipo | entradas e números: `type`; funções: `function`; condições: `condition` | `LootPoolEntries.java:24`, `NumberProviders.java:20`, `LootItemFunctions.java:46`, `LootItemConditions.java:37` |
| números | um número solto é constante; objeto sem `type` é `uniform`; `uniform` sorteia inteiro com as duas pontas; há `binomial` | `NumberProviders.java:21-22`, `UniformGenerator.java:32-33` |
| pasta | `data/<ns>/loot_tables/` (plural): a do projeto funciona desde o M3d | o wiki: virou `loot_table` em 24w21a (1.21) |

⚠ **A armadilha:** a página do wiki hoje descreve o formato da 26.x (`modifier`, `condition` no singular, a pasta `loot_table`)
(https://minecraft.wiki/w/Loot_table). Na 1.20.1 valem `functions` e `conditions`. O compilador não pega: o JSON errado só falha quando
o jogo carrega os dados (o mesmo caso da lição [[../../../aprendizados/mcp-devolve-a-versao-mais-nova]]).

Exemplo no formato da 1.20.1 (**PROPOSTA** de forma; os números são os da seção 4.7):

```json
{
  "type": "minecraft:chest",
  "pools": [
    {
      "rolls": 1,
      "bonus_rolls": 0,
      "entries": [
        {"type": "minecraft:item", "name": "minecraft:iron_sword", "weight": 50,
         "functions": [
           {"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.15, "max": 0.65}},
           {"function": "minecraft:enchant_randomly", "enchantments": ["minecraft:sharpness", "minecraft:unbreaking"],
            "conditions": [{"condition": "minecraft:random_chance", "chance": 0.1}]}
         ]},
        {"type": "minecraft:item", "name": "minecraft:stone_sword", "weight": 50,
         "functions": [{"function": "minecraft:set_damage", "damage": {"min": 0.15, "max": 0.65}}]}
      ]
    }
  ]
}
```
O "vazio" do móvel inteiro não cabe numa tabela de vários sorteios independentes: ele se decide **ao pôr** (o móvel sem tabela), como o
saqueado de hoje (`Construcao.java:355-357`).

### 2.3 As funções que servem à Alpha
| função | JSON 1.20.1 | para quê | fonte [jogo] e nota |
|---|---|---|---|
| `set_count` | `"count"`, `"add"` | a quantidade | `SetItemCountFunction.java:36-39`, `:58-59`: corta no máximo da pilha |
| `set_damage` | `"damage"` (0 a 1), `"add"` | o gasto de 200 anos | `SetItemDamageFunction.java:39-49`: o número é a fração da durabilidade que **sobra**; o `GASTO = (0.15, 0.65)` de hoje é isso |
| `enchant_randomly` | `"enchantments": [ids]` | um encantamento ao acaso, nível ao acaso | `EnchantRandomlyFunction.java:47-67`: **sem a lista, sorteia entre todos os "descobríveis" que cabem no item**; só a Rapidez da Alma e o Furtivo ficam de fora (`Enchantment.java:135`, `SoulSpeedEnchantment.java:31`, `SwiftSneakEnchantment.java:31`): entram a **Maldição do Vínculo**, a do Desaparecimento e o Remendo |
| `enchant_with_levels` | `"levels"`, `"treasure"` | como a mesa de encantamento | `EnchantWithLevelsFunction.java:37-39`, `:79-80`; com `treasure` falso, sem maldições nem remendo (`EnchantmentHelper.java:386`) |
| `set_enchantments` | `"enchantments": {"id": nível}`, `"add"` | o encantamento exato | `SetEnchantmentsFunction.java:126-145` |
| `set_nbt` | `"tag"` (SNBT) | a cor do couro (`display.color`), o nome | `DyeableLeatherItem.java:7-8`; a 1.20.1 ainda é NBT, não os componentes da 1.20.5 |
| `set_name`, `set_lore`, `limit_count`, `set_potion` | — | o nome, o teto, a poção | `LootItemFunctions.java:14-39` (a lista inteira da 1.20.1) |
| condição `random_chance` | `"chance"` | a peça encantada em X% | `LootItemRandomChanceCondition.java:35`; as condições da 1.20.1 em `LootItemConditions.java:11-30` |

### 2.4 O tamanho do contêiner e as telas prontas (FATO + PROPOSTA)
As telas do jogo já existem no cliente, sem código nosso: a de baú com 1 a 6 fileiras (o construtor público
`ChestMenu(MenuType, int, Inventory, Container, int)`, `ChestMenu.java:50`; os atalhos `threeRows` e `sixRows` com contêiner, `:42-48`), a do
**funil, 5 lugares** (`HopperMenu.java:10`, `:17-20`) e a do **ejetor, 9 (3 × 3)** (`DispenserMenu.java:10`, `:21-23`). O guardado de hoje é
fixo em 27.

**PROPOSTA:** o tamanho pelo móvel, como o porta-luvas pequeno e o porta-malas grande do Project Zomboid (lá a capacidade é em peso: o
porta-malas de 20 a 160, seção 5.1): 5 (a gaveta, o
criado-mudo, a mochila, a bolsa, o porta-luvas, a caixa registradora), 9 (o gaveteiro, o armário de cozinha, a mala, o porta-malas do
carro), 18 (o guarda-roupa, a geladeira, o armário de aço, o porta-malas da van), 27 (o caminhão baú, o contêiner, o vagão). A regra que
o teste confere: **nenhuma tabela dá mais pilhas que os lugares do menor contêiner que a usa** (o over-fill da seção 2.1).

### 2.5 Quantos blocos com ficha cabem por região antes de pesar
**FATO:**
- **Nenhum guardado nem veículo tica:** nem `BlocoGuardado` nem `BlocoCarro` têm `getTicker` (busca nos dois pacotes `bloco`); o guardado
  aberto usa só o tique agendado a cada 5 tiques enquanto alguém olha (`ContainerOpenersCounter.java:13`, `:24-30` [jogo]).
- **Na rede**, todo bloco com ficha vai no pacote do chunk com o tipo e o `getUpdateTag` (`ClientboundLevelChunkPacketData.java:42`,
  `:144-147` [jogo]); o do guardado é vazio (o padrão do `BlockEntity.java:160-162`), o do veículo é a ficha inteira
  (`CarroBlockEntity.java:206-207`). O buffer de um chunk vai até 2 MiB (`ClientboundLevelChunkPacketData.java:23`, `:53`). Os itens de um
  guardado **nunca** vão no pacote do chunk: não há como "banir" um chunk de guardados cheios.
- **No desenho**, o guardado é modelo de bloco cozido no chunk; só o veículo, os fios e a cancela usam BER
  (`DevilsDenCarrosClient.java:14`, `CamadasDaEnergia.java:28`, `DevilsDenRuinasClient.java:23`). O peso do baú do jogo vem justamente do
  desenho por BER (o Enhanced Block Entities troca o BER do baú por modelo cozido: https://modrinth.com/mod/ebe — pelo resumo da busca) — e
  o pedido tira os baús do jogo.
- Hoje: ~1 guardado por prédio (967 em 979), uma metrópole de raio ~460 ocupa ~2,5 regiões de 512 × 512 (conta do agente: π × 460² ≈
  665 mil m²) → **algumas centenas de guardados por região**, menos de 1 por chunk em média.
- Referência de ordem de grandeza, **não medida**: um plugin de servidor (1.21, Paper) traz no exemplo de configuração o teto de 1.000
  blocos com ficha e 100 baús por chunk (https://modrinth.com/mod/blockentitylimiter).

**PROPOSTA:** se todos os móveis que guardam virarem guardados, a conta passa a 4 a 15 por prédio (o mercado com dezenas de gôndolas) —
ainda leve para quem não tica, mas **medir antes de converter**: o `/dd decoracao contar RAIO NOME` (`14-a-decoracao.md:1344-1345`) conta
cada móvel candidato; depois, no mundo novo, os blocos com ficha por chunk (a mediana, o p99, o máximo), o tamanho do arquivo da região e
o tempo de carregar. A trava do teste (não um limite do jogo): alarme acima de ~128 por chunk. E o caminho barato para os numerosos: o
**revirável** sem ficha (seção 3.5).

### 2.6 O Lootr (o loot por jogador) importa?
**FATO:** o Lootr (licença MIT; Fabric 1.20–1.20.1 até a 0.7.35.85: https://modrinth.com/mod/lootr/version/0.7.35.85) dá a cada jogador
o próprio inventário de cada contêiner com tabela, muda a cor do já aberto, tem a opção de "decay" e de "refresh", precisa estar no
servidor e no cliente e cobre os baús, baús-armadilha, barris, shulkers e carrinhos do jogo; converte os contêineres do jogo também em
mundos já gerados (https://modrinth.com/mod/lootr). O Lootr Container Compat (Fabric 1.20.1, MIT) leva o Lootr a contêineres de outros
mods com 9, 18, 27, 36, 45 ou 54 lugares e tabela recuperável, mantendo o bloco com ficha original
(https://www.curseforge.com/minecraft/mc-mods/lootr-container-compat).

**Para nós:** (1) o pedido tira os baús do jogo do mapa: o Lootr sozinho não teria o que converter; (2) o guardado (27 lugares, com a
`LootTable`) **talvez** entre pelo Compat — não confirmado, precisa de teste; (3) o veículo **não** entra (o inventário será nosso, dentro
da ficha); (4) no singleplayer não muda nada; (5) seria a primeira dependência de terceiros do pack (hoje só os 6 mods próprios e a Fabric
API: `docs/curseforge/01-o-pacote.md:16-18`).

**PROPOSTA:** não usar o Lootr. Se a Alpha for para servidor cooperativo (pergunta 8), fazer o "por jogador" no nosso guardado e no
compartimento do veículo: o inventário por UUID, sorteado com a semente do lugar misturada ao UUID, guardado no próprio bloco com ficha ou
num anexo da Fabric (`AttachmentRegistry.createPersistent`, `fabric-api` `AttachmentRegistry.java:83`; os alvos são a entidade, o bloco com
ficha, o nível e o chunk, `AttachmentTarget.java:31-65`, `@ApiStatus.Experimental`). Num passo depois do loot básico.

## 3. A busca: a tela na hora contra a busca cronometrada

### 3.1 O que os jogos e os mods fazem (FATO, web)
| jogo ou mod | como se abre | o tempo | o que se vê, onde está | reposição |
|---|---|---|---|---|
| Minecraft (o jogo) | na hora | 0 | a tela do baú; o loot sorteado ao abrir | não |
| Project Zomboid | o painel do loot mostra os contêineres por perto; passar cada item leva tempo (a fórmula pelo peso: não confirmada) | a transferência | listas por cômodo e contêiner; **a raridade por categoria** (comida, armas, roupas e contêineres...) em 7 níveis, de "None" a "Abundant" (https://nodecraft.com/support/games/project-zomboid/how-to-change-the-loot-rarity-on-a-project-zomboid-server); os veículos à parte (`VehiclesDistributions.lua`: https://github.com/FWolfe/Zomboid-Modding-Guide/blob/master/api/README.md) | opcional, configurável |
| DayZ | sem contêiner: o item nasce no chão, nos pontos dos prédios | — | a "Central Economy": `nominal`, `min`, `lifetime`, `restock` no `types.xml` (guias de terceiros: https://xgamingserver.com/docs/dayz/central-economy, https://www.gameserverkings.com/knowledge-base/dayz/how-to-increase-loot/) | sim, pelo CE |
| SCUM | o melhor loot fica trancado, com o minijogo da gazua (https://xgamingserver.com/blog/scum-loot-locations-guide/) | o minijogo | arsenais e armários trancados nas bases militares e nos bunkers — guia de terceiros, não oficial; o loot dos veículos do SCUM: não confirmado | — |
| 7 Days to Die | **a busca cronometrada** na primeira vez de cada contêiner; o perk Lucky Looter a deixa até 80% mais rápida no nível 5 (wiki da versão 2.0: https://7daystodie.wiki.gg/wiki/Lucky_Looter) | segundos (o valor base: não confirmado) | o "loot stage" pelo bioma, pelo POI e pelo contêiner (https://7daystodie.wiki.gg/wiki/Looting); `LootAbundance` 100% por padrão, 25 a 200 (https://xgamingserver.com/docs/7-days-to-die/loot-settings) | 30 dias pelo wiki, 7 pelo guia de servidor: as fontes divergem |
| SearchCarefully (Forge 1.20.1, GPL-3.0) | abre e revela item por item, o raro demora mais (estilo Tarkov) | por raridade | precisa do RarityCore (https://modrinth.com/project/DDYhh6hI) | — |
| Container Searching (Forge 1.20.1, todos os direitos reservados) | "adds a searching period to freshly generated storage blocks"; vale para contêineres de mod que estendem o randomizável e para o Lootr (https://www.curseforge.com/minecraft/mc-mods/container-searching) | configurável | — | — |
| Fabric 1.20.1 | não achei mod de busca cronometrada para Fabric 1.20.1 (só barras de pesquisa de itens): não confirmado que não exista | — | — | — |

O que se tira disso: **o tempo só na primeira vez** (7DTD), **o lugar e o móvel dizem o que se acha** (PZ e o loot stage), **o melhor
fica fechado e custa mais** (SCUM), **a fartura configurável por categoria** (PZ, 7DTD).

### 3.2 O que fica bom no Minecraft (PROPOSTA)
**Segurar o botão direito para revirar**, só na primeira vez de cada guardado ou compartimento:
- **o tempo pelo tamanho:** pequeno 1,0 s (a gaveta, o criado-mudo, o porta-luvas, a mochila); médio 2,0 s (o gaveteiro, o armário, a
  geladeira, a mala); grande 3,0 s (o guarda-roupa, o porta-malas, o armário de aço); trancado 3,5 a 4 s (o armário de armas, o cofre, o
  armário de provas); o caminhão baú, o contêiner e o vagão 5 s; o veículo capotado × 1,5;
- **a mão balança sozinha** a cada 4 tiques enquanto o botão está apertado (seção 3.3) e a **barra** aparece na linha de ação
  ("Revirando ▮▮▮▯▯");
- **o som de revirar** pelo material, a cada ~0,5 s, e **o barulho que a criatura ouve** (o raio e o que ela faz: do estudo da criatura);
  à noite, revirar é arriscar;
- **soltar o botão, andar ~2 blocos, levar dano ou olhar para outro lugar cancela**;
- **depois de revirado abre na hora**, e o móvel que tem o ABERTO desenhado passa a ABERTO (o sinal de já revirado, como a cor do Lootr e
  o "aberto é o vazio" da 1D, `Mobilia.java:470`);
- **o vazio também pede a busca**: senão a busca na hora entregaria que está vazio. Uma marca "revirado" no bloco com ficha, à parte da
  tabela;
- opcional: agachado revira 1,5 × mais devagar e com metade do barulho — só de mão vazia: agachado com um item na mão, o jogo não chama o
  `use` do bloco (`ServerPlayerGameMode.java:320-323` [jogo]).

Por que serve: não precisa de código no cliente, mantém o sorteio do jogo na primeira abertura e põe o terror da noite dentro da busca.
A tela de Tarkov (revelar item por item) pede menu e tela próprios: fica para depois, se o dono quiser.

### 3.3 As peças que já existem para isso (FATO)
- **O clique que se repete:** `startUseItem` põe `rightClickDelay = 4` (`net/minecraft/client/Minecraft.java:1628-1630` [jogo, cliente]) e,
  com o botão apertado e o atraso em 0, chama de novo (`:1940-1942`). O servidor recebe o clique no bloco a cada 4 tiques: "ainda
  segurando" é "o último clique faz menos de ~6 tiques". O `use` que devolve SUCCESS no cliente balança a mão (`Minecraft.java:1664-1677`;
  o `BlocoGuardado` já devolve, `BlocoGuardado.java:40-43`).
- **O relógio do servidor:** `ServerTickEvents.END_SERVER_TICK` (`fabric-api` `ServerTickEvents.java:40`).
- **A barra:** `ServerPlayer.displayClientMessage(Component, true)` escreve na linha de ação (`ServerPlayer.java:1129` [jogo]). As
  rachaduras de quebrar (`ServerLevel.destroyBlockProgress`, `:900`) também serviriam, mas leem como "quebrando".
- **O barulho:** abrir já emite o evento de vibração `CONTAINER_OPEN` (`ContainerOpenersCounter.java:28` [jogo]); a busca pode emitir o
  mesmo, ou um "barulho" nosso que a IA da criatura leia.
- **Os sons do jogo que lembram revirar:** o pincel (`BRUSH_GENERIC`), a trouxa (`BUNDLE_INSERT`, `BUNDLE_REMOVE_ONE`), a página
  (`BOOK_PAGE_TURN`), o couro (`ARMOR_EQUIP_LEATHER`), o barril, o alçapão de ferro (`SoundEvents.java:71`, `:125`, `:171`, `:178`,
  `:201-202`, `:680` [jogo]). O rangido da porta do armário e do porta-malas não sai do código
  ([[../../../aprendizados/o-som-organico-nao-sai-do-codigo]]): vem do ElevenLabs ou de um som do jogo — fica com o estudo do som.

### 3.4 Os atalhos que furam a busca (FATO + PROPOSTA)
- **Quebrar o móvel não revirado** sorteia e solta tudo (`BlocoGuardado.java:60-63` → `getItem` → `unpackLootTable`,
  `RandomizableContainerBlockEntity.java:95-99`): um machado rápido vence a busca. **PROPOSTA:** o guardado nunca revirado, quebrado, solta
  só o próprio móvel e metade das pilhas (o resto "se perdeu"), ou a dureza sobe.
- **O funil e o comparador** também sorteiam (`getItem`; `BlocoGuardado.getAnalogOutputSignal`): baixa prioridade.

### 3.5 Os dois jeitos de guardar (PROPOSTA)
| jeito | móveis | como funciona | custo |
|---|---|---|---|
| **guardado** (inventário) | armários, geladeiras, gaveteiros, guarda-roupas, cofres, malas, mochilas, bolsas, os compartimentos dos veículos | a busca, depois a tela; o jogador pode **guardar de volta** (o esconderijo dele) | um bloco com ficha cada |
| **revirável** (sem inventário) | estantes, prateleiras, gôndolas, expositores, freezers e balcões de loja, lixeiras, caixas de papelão, a gaveta no chão, os carrinhos | a busca solta os itens aos pés (ou direto no inventário); o lugar fica marcado num anexo do **chunk** (`AttachmentRegistry.createPersistent`, `fabric-api` `AttachmentRegistry.java:83`; o chunk é alvo: `AttachmentTarget.java:34`); a tabela sorteada na hora por `LootTable.getRandomItems(LootParams, semente)` (`LootTable.java:106` [jogo]) com a semente da posição | ~8 bytes por lugar revirado; nenhum bloco com ficha a mais |

O revirável é o "revirar o lixo" do Project Zomboid e do DayZ, e resolve o mercado com dezenas de gôndolas sem dezenas de blocos com ficha.
A API de anexos é experimental, mas o pack fica preso na Fabric API 0.92.12 (`docs/curseforge/01-o-pacote.md:16`).

## 4. O equilíbrio de "sobreviver às noites"

### 4.1 A fome na 1.20.1 (FATO)
- Comer soma a fome (até 20) e a saturação = fome × modificador × 2, com a saturação até o nível da fome (`FoodData.java:21-24` [jogo]).
- A cada 4 de exaustão sai 1 de saturação ou, sem ela, 1 de fome; a exaustão vai até 40 (`FoodData.java:36-43`, `:103-105`).
- **A cura gasta comida:** com a fome em 20 e saturação, cura até 1 ponto de vida a cada 10 tiques gastando 6 de exaustão por ponto; com a
  fome ≥ 18, 1 ponto a cada 80 tiques, também 6 (`FoodData.java:46-59`). Com a fome em 0, perde 1 de vida a cada 80 tiques (até 1 de vida no
  normal, até a morte no difícil: `:61-69`).
- O que gasta (`Player.java` [jogo]): **andar e agachar: 0** (`:1504-1510`); correr 0,1 por metro (`:1501-1503`); pular 0,05, pular correndo
  0,2 (`:1416-1424`); cada golpe 0,1 (`:1247`); o dano recebido, o do tipo de dano (`:931`; ~0,1 nos golpes comuns, não conferido tipo a
  tipo); quebrar um bloco 0,005 (`Block.java:363`); o efeito Fome 0,005 × nível por tique (`MobEffect.java:63`). O wiki diz o mesmo
  (https://minecraft.wiki/w/Tutorial:Hunger_management).

### 4.2 Quanto se gasta por dia (o modelo; PROPOSTA)
Um dia = 20 min sem poder dormir. Três perfis (os números de atividade são **suposição do agente**; a conta é a da seção 4.1):

| perfil | correr | pulos (correndo) | golpes | golpes levados | vida curada | exaustão | pontos/dia | em pães | em carne cozida |
|---|---|---|---|---|---|---|---|---|---|
| calmo | 200 m | 200 (50) | 30 | 3 | 6 | 79,5 | ~20 | 1,8 | 1,0 |
| **típico** | 600 m | 300 (150) | 80 | 15 | 14 | 199 | **~50** | 4,5 | 2,4 |
| intenso | 1.200 m | 400 (300) | 200 | 30 | 30 | 404 | ~100 | 9,2 | 4,9 |

**A cura é o maior gasto:** no perfil típico, 84 dos 199 de exaustão vêm de curar 14 pontos de vida. Quanto mais a criatura bate, mais
comida a noite custa — **a comida é o remédio**. A armadura (seção 4.5) economiza comida.

### 4.3 Quanto vale cada comida do jogo (FATO, `Foods.java` [jogo]; "total" = fome + saturação, conta do agente)
| comida | fome | saturação | total | nota |
|---|---|---|---|---|
| ensopado de coelho | 10 | 12,0 | 22,0 | `:68` (sem coelho no mundo) |
| carne cozida (bife, porco) | 8 | 12,8 | 20,8 | `:22`, `:26` |
| cenoura dourada | 6 | 14,4 | 20,4 | `:47`; a maior saturação |
| maçã dourada | 4 | 9,6 | 13,6 | `:40-46`; regeneração II 5 s e absorção 2 min |
| frango cozido, sopa de cogumelo/beterraba | 6 | 7,2 | 13,2 | `:23`, `stew` `:86-88` |
| torta de abóbora | 8 | 4,8 | 12,8 | `:66` |
| **pão, batata assada** | 5 | 6,0 | **11,0** | `:12`, `:8` (a batata crua assa na fornalha) |
| mel | 6 | 1,2 | 7,2 | `:48`; tira o veneno |
| cenoura | 3 | 3,6 | 6,6 | `:13`; também semente |
| maçã | 4 | 2,4 | 6,4 | `:7` |
| carne podre | 4 | 0,8 | 4,8 | `:69-74`; 80% de Fome por 30 s |
| batata venenosa | 2 | 1,2 | 3,2 | `:52-56`; 60% de Veneno por 5 s |
| fatia de melancia | 2 | 1,2 | 3,2 | |
| biscoito, frutas doces | 2 | 0,4 | 2,4 | `:29` |
| beterraba | 1 | 1,2 | 2,2 | |
| batata crua, alga seca | 1 | 0,6 | 1,6 | `:58`, `:30`; também semente (a batata) |

### 4.4 As espadas (FATO)
O dano = 3 da espada + o bônus do material (`SwordItem.java:24`; `Items.java:828-853`; `Tiers.java:9-14`) + 1 do jogador
(`Player.java:208-214`); a velocidade = 4,0 do jogador − 2,4 (`Attributes.java:24-26`).

| espada | dano | golpes por s | dano por s (golpe cheio) | durabilidade | como se consegue no Devils Den |
|---|---|---|---|---|---|
| madeira | 4 | 1,6 | 6,4 | 59 | fabrica no 1º dia |
| ouro | 4 | 1,6 | 6,4 | 32 | só no loot (sem ouro em barra) |
| pedra | 5 | 1,6 | 8,0 | 131 | fabrica no 1º dia |
| **ferro** | 6 | 1,6 | 9,6 | 250 | loot, ou 18 pepitas achadas |
| diamante | 7 | 1,6 | 11,2 | 1.561 | só no loot (hoje proibido pelo gerador) |
| netherite | 8 | 1,6 | 12,8 | 2.031 | fora (sem Nether) |

Para comparar, os machados batem 7 a 10 mais devagar (0,8 a 1,0 golpe por s; `Items.java:831-860`). O golpe crítico é × 1,5. O estudo da
criatura decide quantos golpes a atordoam: com 40 de vida (hipótese), madeira 10 golpes (~6,3 s), ferro 7 (~4,4 s), diamante 6.

### 4.5 As armaduras e quanto seguram (FATO + conta)
Pontos de armadura por peça (botas, calça, peito, capacete) e durabilidade = base do tipo × multiplicador (botas 13, calça 15, peito 16,
capacete 11) (`ArmorMaterials.java:13-54`, `:57-62`, `:84-86` [jogo]):

| material | botas/calça/peito/capacete | total | firmeza | durabilidade do peito | como se consegue |
|---|---|---|---|---|---|
| couro | 1 / 2 / 3 / 1 | 7 | 0 | 80 | só loot (sem animais) |
| ouro | 1 / 3 / 5 / 2 | 11 | 0 | 112 | só loot |
| **malha** | 1 / 4 / 5 / 2 | 12 | 0 | 240 | só loot (não se fabrica) |
| **ferro** | 2 / 5 / 6 / 2 | 15 | 0 | 240 | loot, ou 24 barras (216 pepitas) o conjunto |
| diamante | 3 / 6 / 8 / 3 | 20 | 8 | 528 | só loot (pergunta 3) |

O dano depois da armadura = dano × (1 − min(20, max(armadura − dano ÷ (2 + firmeza ÷ 4), 0,2 × armadura)) ÷ 25) (`CombatRules.java:12-16`).
Conta do agente para golpes de 4, 6, 8 e 12:

| conjunto inteiro | 4 | 6 | 8 | 12 |
|---|---|---|---|---|
| nenhum | 4,0 | 6,0 | 8,0 | 12,0 |
| couro | 3,2 | 5,0 | 7,0 | 11,3 |
| malha | 2,4 | 3,8 | 5,4 | 9,1 |
| ferro | 1,9 | 3,1 | 4,5 | 7,7 |
| diamante | 1,0 | 1,6 | 2,2 | 3,8 |

Leitura: **o couro quase não segura golpe forte**; a malha tira ~35%; o ferro tira ~45%; o diamante, 3/4. Se a criatura bater 6 a 8, o
ferro inteiro corta à metade a comida gasta em cura (seção 4.2).

### 4.6 Os níveis do lugar e os papéis dos móveis (PROPOSTA)
**O nível do lugar** (um a mais do que a categoria de hoje: `Arquiteto.categoriaDoLoot` vira papel × nível):

| nível | lugares (os tipos do `Predio.Tipo` e os de fora) | a ideia |
|---|---|---|
| T0 casa | CASA, SOBRADO, EDIFICIO; o MURO e o ESQUELETO (o entulho) | a comida de casa; a roupa de couro gasta; quase nenhuma arma |
| T1 comércio e serviço | MERCADO, CONVENIENCIA, LOJA, SHOPPING, TORRE, ESCOLA, IGREJA, POSTO, TERMINAL, ESTACAO, BANCO, OFICINA, GALPAO, ARMAZEM, HANGAR, BORRACHARIA | a comida forte no mercado; o couro inteiro na loja; nenhuma arma de ferro |
| T2 saúde e resgate | HOSPITAL, FARMACIA, POSTO_DE_SAUDE, BOMBEIROS | o mel, a maçã dourada rara; o capacete e as botas |
| T3 força | DELEGACIA, PRESIDIO; os bloqueios policiais; a viatura, a moto da polícia, o camburão, o carro-forte | a malha, a espada de ferro gasta, o escudo |
| T4 militar | a base militar (alojamento, paiol, refeitório, sala de rádio, garagem); o bloqueio militar; os veículos militares; a queda do helicóptero | o ferro, o encantado raro, o diamante raríssimo (se o dono deixar) |
| (T5, futuro) | as crateras do M5 ("o melhor loot", [[plano-antigo-em-espera]]) | — |

**O papel do móvel** (o que ele guarda):

| papel | guardados de hoje | candidatos novos (lista para o dono aprovar, pergunta 5) |
|---|---|---|
| COMIDA | geladeira, armário de cozinha, geladeira de bebidas | freezer horizontal, balcão refrigerado, expositor de pães, buffet, gôndola, banca de caixotes, engradados, carrinho ambulante, fogão e forno |
| ROUPA (a armadura leve) | guarda-roupa, armário de aço (vestiário), armário de bombeiro, baú de pé de cama, guarda-volumes | arara de roupas, cesto de roupa, mochila, malas, bolsa de viagem |
| ARMA | armário de armas, cofre arrombado (o fechado) | armário de provas, as caixas do paiol |
| GERAL (miudeza e lanche) | gaveteiro, criado-mudo, arquivo de aço, baú de brinquedos, bancada de ferramentas, tambor | mesas com gaveta (escritório, professor), gaveta no chão, caixas de arquivo, balcão com caixa, carrinho de ferramentas, caixa de papelão, lixeiras |
| REMÉDIO | armário de remédios, carrinho de emergência, geladeira de vacinas | prateleira de remédios, carro de medicação, carrinho de curativo, carro de anestesia |

A tabela vira `devilsden_ruinas:chests/<papel>_<nível>` (ex.: `comida_t0`, `arma_t3`). O `Mobiliar.trocarGuardado` já sabe o móvel (`qual`) e a
categoria de antes (o id da tabela do baú): troca o id. **A semente do loot de um guardado posto pelo Interiores sai de um sorteio à parte**
(um SAL próprio pela posição), para nenhuma digital da decoração mudar ([[../../../aprendizados/o-sorteio-do-predio-e-um-so]]).

### 4.7 As faixas (PROPOSTA; o "vazio" se decide ao pôr, os pontos médios contam o vazio)
**Comida** (pontos médios por móvel; meta conferida pelo gerador, ± 20%):

| papel e nível | vazio | pilhas | o que | pontos médios |
|---|---|---|---|---|
| COMIDA T0 (a cozinha da casa) | 35% | 1 a 2 | pão, batata, cenoura, maçã, batata assada, biscoito, alga seca; mel e torta raros | ~10 |
| GERAL e ROUPA T0 (o resto da casa) | 70% | 0 a 1 | um lanche (biscoito, maçã) | ~1,5 |
| COMIDA T1 (mercado, conveniência) | 30% | 2 a 4 | pão, batata assada, cenoura, maçã, biscoito, torta, mel; carne cozida rara | ~22 |
| COMIDA T1 (restaurante, lanchonete, padaria) | 35% | 1 a 3 | pão, batata assada, carne cozida, sopa | ~14 |
| GERAL T1 (escritório, escola, igreja, loja) | 65% | 0 a 1 | lanche | ~2 |
| REMÉDIO T2 | 60% | 0 a 2 | mel, maçã; maçã dourada 3% | ~4 |
| T3 (delegacia, presídio) | 55% | 0 a 2 | pão, biscoito | ~4 |
| COMIDA T4 (refeitório, alojamento) | 40% | 1 a 3 | pão, batata assada; carne cozida e cenoura dourada raras | ~12 |

A meta: **um dia de busca (~20 móveis) numa área nova acha ~1,5 × o gasto típico (~75 pontos)** — numa casa com a cozinha e 4 a 6 outros
guardados, a média sai ~4 pontos por móvel. A pressão vem do tempo da busca, da distância e da noite, não da falta absoluta: com milhares
de móveis por metrópole, a cidade inteira alimenta por meses (ordem de grandeza com as tabelas de hoje: ~800 guardados com loot × ~16,7
pontos, a média da casa, ≈ 13 mil pontos ≈ 260 dias típicos).

**Espadas e armaduras** (a chance por móvel; a durabilidade que sobra entre parênteses):

| papel e nível | vazio | arma | armadura | detalhe |
|---|---|---|---|---|
| ROUPA T0 (guarda-roupa, baú, mala) | 60% | — | 20% (15-65%) | 1 peça de couro (botas e capacete mais que o peito); a cor variada pelo `set_nbt` |
| ROUPA T1 (loja, shopping, vestiário) | 45% | — | 35% (40-90%) | 1 a 2 peças de couro |
| ROUPA T2 (bombeiros) | 50% | — | 30% (15-65%) | capacete e botas de couro; o capacete de ferro em 15% das peças |
| GERAL T0 e T1 (bancada, oficina, galpão) | 80% | 6% (15-65%) | — | espada de pedra ("o facão") |
| ARMA e ROUPA T3 (armário de armas, de provas, vestiário da delegacia) | 45% | 30% (15-65%) | 30% (15-65%) | ferro e pedra meio a meio; malha 75%, ferro 25%; escudo 10% (pergunta 2) |
| ARMA e ROUPA T4 (paiol, armário do soldado) | 35% | 40% (30-80%) | 40% (30-80%) | ferro 90%; malha 30% das peças; 10% das de ferro com Afiação, Proteção ou Inquebrável I-II (pela lista: nunca o `enchant_randomly` sem lista); diamante 2-3% (pergunta 3); Aspecto Flamejante I em 1% das espadas (pergunta 4) |
| o armário de armas ABERTO com as armas à mostra | 0% | 100% | — | "o que se vê é o que tem" |
| o cofre FECHADO (1 em 10 cofres) | 0% | 25% (70-100%) | 25% (70-100%) | maçã dourada 30%; o diamante, se o dono deixar |

**A comida duvidosa** (pergunta 10): a carne podre e a batata venenosa como a comida de 200 anos, que mata a fome com risco.

### 4.8 A fartura configurável (PROPOSTA)
Três níveis por categoria (comida, armas, armaduras), como o Project Zomboid: **escassa** (× 0,5: mais vazio, menos sorteios), **padrão**
e **farta** (× 2). Uma regra do mundo (`GameRuleRegistry`, `fabric-api` `GameRuleRegistry.java:32`, `:46`) lida no **sorteio** (uma
condição nossa nas tabelas), não na geração: muda no meio do jogo e vale para o que ainda não foi revirado. Sem reposição na Alpha (o mundo
é infinito: a próxima cidade é o loot novo).

### 4.9 Como medir (FATO das ferramentas; PROPOSTA das metas)
- `/dd loot CATEGORIA VEZES NOME` sorteia a tabela no jogo e conta cada item; `/dd baus RAIO NOME` conta os guardados dos prédios pelo
  desenho; `/dd ir_bau` e `/dd abrir_bau` levam a câmera e abrem (`mods/dev/src/main/java/com/devilsden/dev/ComandosLoot.java:50-61`).
- **As metas para o teste:** (1) zero baú e zero barril do jogo num censo de região inteira (a lição
  [[../../../aprendizados/a-caminhada-nao-ve-o-lugar-raro]]: o lugar raro, como a base, só aparece no censo); (2) todo papel × nível com ao
  menos um guardado com tabela no mundo de amostra ([[../../../aprendizados/um-zero-na-medida-e-defeito]]); (3) os pontos médios de comida por
  tabela dentro de ± 20% da faixa; (4) espadas e armaduras por metrópole (por tipo e material) e por base; (5) nenhuma tabela com mais
  pilhas que o menor contêiner; (6) o que a regra de pôr recusou em silêncio ([[../../../aprendizados/a-conta-nao-e-o-mundo]]).
- O `lab/gera_loot.py --lista` passa a imprimir os pontos de comida por guardado (a conta da seção 1.3).

## 5. O loot nos veículos

### 5.1 O que os jogos fazem (FATO, web)
- **Project Zomboid** (dados do servidor da Build 42.22): cada veículo tem porta-luvas, porta-malas e bancos; o porta-malas vai de 20 (o
  carro de corrida) a 160 (a van de entrega); cada tipo tira de uma lista própria — a de luxo (vinho, pasta, troféu), a do táxi (mala,
  bolsa), a da ambulância (analgésico, atadura), a da polícia, dos bombeiros — mais o "lixo de porta-malas" comum a todos; viaturas, ambulâncias
  e caminhões de bombeiro nascem nas próprias bases; nos engarrafamentos, 80% são carcaças queimadas (https://pindrop.gg/project-zomboid/vehicles).
  As listas ficam num arquivo à parte, `server/Vehicles/VehiclesDistributions.lua`
  (https://github.com/FWolfe/Zomboid-Modding-Guide/blob/master/api/README.md).
- **7 Days to Die:** o carro abandonado é um contêiner que se revira e se desmonta com a chave; o sedã tem 28 lugares e uma tabela própria
  (couro, ferro, farol, peças mecânicas e elétricas raras; dados da Alpha 19) (https://7daystodie.wiki.gg/wiki/Sedan).
- **DayZ:** os destroços de veículos dão sobretudo comida e peças; os eventos (a viatura, a queda de helicóptero) põem o loot do tipo
  (policial, militar) — pelo resumo da busca; a página https://dayz.gamepedia.com/Vehicle_Wrecks não abriu (redirecionamento pago):
  **não confirmado** na fonte.

### 5.2 Como os mods guardam em coisas de vários blocos (FATO)
- **O mestre e os enchimentos:** no Vintage Story, "the filler blocks forward events (such as right mouse clicks) back to the controller
  block" (https://wiki.vintagestory.at/index.php/Json_block_behaviors_Multiblock); é o padrão dos blocos de vários blocos em geral.
- **O próprio jogo junta inventários de dois blocos:** o baú duplo monta um `CompoundContainer` dos dois blocos com ficha e sorteia o loot
  dos dois antes de abrir a tela de 6 fileiras (`ChestBlock.java:81-95` [jogo]).
- **O veículo-entidade** (Immersive Vehicles) usa peças de inventário com número variável de lugares (as notas da 1.12.2, pelo resumo da
  busca): não é o nosso caso, porque o nosso veículo é feito de blocos.

### 5.3 O nosso veículo hoje (FATO)
- **O bloco do meio** (`BlocoCarro`) tem a ficha (`CarroBlockEntity`: o tipo, o meio do veículo em relação ao bloco, o rumo, a pose, os
  amassados, os acessórios) e é desenhado por BER (`bloco/BlocoCarro.java:46`); **os pedaços** (`ParteDoCarro`) são invisíveis, só a colisão
  (`docs/arquitetura/09-os-carros.md:650-662`).
- **O pedaço já sabe achar o dono:** `ParteDoCarro.acharMestre` (`bloco/ParteDoCarro.java:84`) procura os blocos com ficha dos chunks
  carregados até o alcance do maior veículo e, no avião, a seção dona da célula (`Montagem.ganha`).
- **Onde fica o porta-malas:** o perfil do tipo dá os trechos ao longo do comprimento, em pixels do meio; **a frente é o z menor, a traseira
  o z maior** (`TipoDeCarro.java:1471-1490`). No hatch: o capô de −29 a −9, a cabine de −9 a 25, a traseira de 25 a 29 (`:48`); no sedã, a
  traseira de 18 a 34; na picape, a caçamba de 6 a 37.
- **Sem abrir, sem soltar, ficha inteira no cliente** (seção 1.4, lacuna 4). O `capotado()` existe na ficha (`CarroBlockEntity.java:318`).
- **Quantos:** 8,5 por km de rodovia (1.150 em 135 km), 394 nas ruas da metrópole de raio 460, 478 em 240 lotes
  (`09-os-carros.md:1484`, `:1488`, `:1498`): **a mesma ordem de grandeza dos guardados** (394 só nas ruas, fora os lotes, os postos e as
  rodovias de volta, contra 967 guardados na metrópole de teste). Se cada um guardar o mesmo que um móvel, o loot da cidade quase dobra.

### 5.4 A proposta para os veículos (PROPOSTA)
1. **Os compartimentos na ficha:** a `CarroBlockEntity` ganha 1 ou 2 compartimentos (o **porta-malas** atrás e a **cabine/porta-luvas** na
   frente), cada um com a tabela, a semente e a marca "revirado", ou os itens depois de aberto; gravados numa etiqueta própria que o
   `getUpdateTag` **não** manda ao cliente (hoje manda a ficha inteira, `CarroBlockEntity.java:206-207`). Sem bloco com ficha a mais.
2. **O clique em qualquer pedaço:** `use` no `BlocoCarro` e no `ParteDoCarro`; o pedaço acha o mestre (`acharMestre`) e escolhe o
   compartimento **pelo lugar do clique**: o ponto acertado, trazido para o eixo do veículo (a mesma conta do rumo da `Pegada`), cai no
   último trecho do perfil → porta-malas; senão → cabine. Na van e no caminhão baú, a metade de trás é a carga.
3. **A tela:** a de 5 (o porta-luvas, a moto), 9 (o porta-malas), 18 (a van, o ônibus) ou 27 (a carga), todas já no cliente (seção 2.4); o
   sorteio na abertura como o baú (`unpackLootTable` copiado para o compartimento: o contexto CHEST, a ORIGIN, o jogador).
4. **Quebrar solta:** hoje quebrar não solta nada (`09-os-carros.md:662`); com o inventário, o mestre solta o que tem (ou metade do não
   revirado, como o móvel: seção 3.4) antes de desmontar.
5. **A ficha recebe o loot na geração:** quem põe o veículo (`Estacionar` e os outros) sabe o tipo, o lugar (a rodovia, a rua, a delegacia,
   a base) e o estado (o destroço, o queimado, o capotado): a tabela e a semente saem daí, pela posição.

### 5.5 O loot por tipo de veículo (PROPOSTA)
| veículo | compartimentos (lugares) | vazio | o que tem |
|---|---|---|---|
| hatch, sedã, picape dupla, táxi | porta-luvas (5), porta-malas (9) | 65%, 55% | lanche no porta-luvas; no porta-malas comida de viagem (pão, maçã, batata), couro gasto 8%, espada de pedra 2% |
| van | porta-luvas (5), carga (18) | 65%, 55% | o mesmo, mais pilhas |
| picape | porta-luvas (5), caçamba (9) | 65%, 80% | a caçamba exposta quase sempre vazia |
| ônibus, articulado | bagageiro (18) | 50% | bagagem: couro, lanche |
| caminhão baú, contêiner, vagão fechado | a carga (27) | 85% | **a carga de um tipo só** (pão 8-24, batata 16-48, cenoura 16-48, maçã 8-24): o achado raro |
| caminhão tanque, basculante, aberto, de lixo, fora de estrada, máquinas | cabine (5) | 75% | lanche |
| viatura, moto da polícia, camburão | porta-luvas (5), porta-malas (9) | 60% | T3 reduzido: espada de ferro 8%, malha 10%, escudo 5% |
| ambulância (as duas) | o baú (9) | 60% | mel, maçã; maçã dourada 3% |
| caminhões de bombeiro | os armários laterais (9) | 60% | capacete e botas de couro 25%; capacete de ferro 5% |
| carro-forte | o cofre de dentro (9) | 70% | T3, mais a maçã dourada rara |
| jipe, caminhão militar, blindado, helicóptero | 9 a 18 | 50% | T4 reduzido; a ração (pão, batata assada) |
| avião: os tonéis | bagageiros (18) | 70% | malas (couro, lanche); o carrinho de bordo (biscoito, pão, mel) |
| avião: o nariz | cabine (5) | 70% | lanche |
| moto | o baú da moto, só com o acessório (5) | 60% | lanche |
| bicicleta, patinete, peças soltas, asas, motores, caudas | nada | — | — |

### 5.6 A pose e o estrago contam a história (PROPOSTA)
- **A porta aberta ou faltando** (`portaAberta`, `portaFaltando` da ficha) → **+30 pontos percentuais de vazio**: o jogador aprende que o
  carro fechado é a aposta melhor ([[nada-com-cara-de-padrao]]: é uma chance, não uma regra de todos).
- **O capotado** → o mesmo loot, a busca × 1,5. **O destroço e o queimado** (os aviões caídos, as carcaças) → 90 a 95% vazios.
- **O engarrafamento da rodovia** (a fuga) → +10 pontos de vazio; o veículo de serviço **na base dele** (a viatura na delegacia, a
  ambulância no hospital) → o loot cheio do tipo.

## 6. O passo a passo sugerido (PROPOSTA)
Na ordem que entrega o loot jogável mais cedo; cada passo com a prova.

| # | passo | onde | a prova |
|---|---|---|---|
| 1 | as tabelas novas: papel × nível, os veículos, a carga; só os itens da Alpha; o encantamento só com lista; nenhuma com mais pilhas que o menor contêiner; os pontos de comida no `--lista` | `lab/gera_loot.py`, `data/devilsden_ruinas/loot_tables/chests/` | o `LootTest` confere as regras; `/dd loot` em 2.000 sorteios por tabela |
| 2 | a troca escolhe a tabela pelo papel do móvel e pelo nível do lugar; a rede de segurança: todo baú e barril do jogo que sobrar vira o gaveteiro (ou o móvel do papel) | `Mobiliar.trocarGuardado`, `Arquiteto` (o nível) | o censo de uma região: **zero** baús do jogo; nenhuma digital da decoração muda |
| 3 | os guardados do Interiores ganham tabela (com o vazio), com o sorteio à parte; **a base militar ganha o T4** | os `Interiores*`, o `Mobiliar` | todo papel × nível com ao menos um no mundo de amostra |
| 4 | os veículos: os compartimentos, o `use` nos pedaços, o `getUpdateTag` sem o inventário, o quebrar que solta, a tabela na geração | `mods/carros/.../bloco/`, `Estacionar` | o teste abre o porta-malas e a cabine pelos dois lados; o pacote do chunk não leva itens |
| 5 | a busca segurando o botão, com a barra, o som e o barulho; a marca "revirado"; o ABERTO depois | um `Revirar` no **ruínas** (o mod de baixo que o Carros e a decoração usam: `docs/arquitetura/04-os-mods-do-pack.md:18-25`) | o teste do tempo, do cancelar e da segunda abertura na hora |
| 6 | os móveis novos que guardam (a lista que o dono aprovar): guardado ou revirável | decoração, Carros (as malas) | o `/dd decoracao contar` antes; os blocos com ficha por chunk depois |
| 7 | a fartura configurável | ruínas | as três regras dão × 0,5, × 1 e × 2 nos pontos medidos |
| 8 | as medidas e as fotos (a prancha do loot: os papéis, os níveis, os veículos) | `mods/dev` | as metas da seção 4.9 |

## 7. Os riscos
1. **O over-fill:** a tabela com mais pilhas que lugares perde itens em silêncio, só com o aviso no log (`LootTable.java:141-145` [jogo]);
   pior no contêiner de 5.
2. **A maldição no loot:** `enchant_randomly` sem lista pode dar a Maldição do Vínculo numa armadura (não sai do corpo) ou o Remendo
   (`EnchantRandomlyFunction.java:50-56`).
3. **O inventário do veículo no pacote do chunk:** o `getUpdateTag` da ficha manda tudo (`CarroBlockEntity.java:206-207`); entrar o
   inventário ali engorda a rede e entrega o loot ao cliente.
4. **A busca furada** por quebrar o móvel, pelo funil ou pelo comparador (seção 3.4).
5. **O baú que sobra** quando a troca falha em silêncio (seção 1.4); e a ordem dos ganchos do Fabric não é garantida
   (`14-a-decoracao.md`, "No mundo (Mobiliar)").
6. **A digital da decoração:** sortear o loot do Interiores no sorteio do cômodo anda os móveis de depois
   ([[../../../aprendizados/o-sorteio-do-predio-e-um-so]]).
7. **A comida farta demais ou escassa demais:** o modelo da seção 4.2 é suposição; medir com jogador de verdade e ajustar pela fartura.
8. **Os itens contra a criatura:** a pederneira (o posto e os bombeiros) e o balde de lava (o posto) já estão nas tabelas
   (`lab/gera_loot.py:88`, `:142`); com a fraqueza ao fogo e ao calor, viram armas — decidir junto com o estudo da criatura.
9. **O mundo velho:** os chunks já gerados guardam o loot de antes (os guardados vazios, os baús): a Alpha pede mundo novo.
10. **O servidor com vários jogadores:** o loot dividido gera disputa; o "por jogador" é outro passo (seção 2.6).
11. **A API de anexos é experimental** (`AttachmentTarget.java:63`): segura enquanto o pack ficar na Fabric API 0.92.12.
12. **Mais blocos com ficha:** disco e carga do chunk crescem com a conversão; medir (seção 2.5).

## 8. As perguntas ao dono
1. Na Alpha, **só comida, espadas e armaduras**? As miudezas de hoje (papel, barbante, vela, garrafa, livro, discos) saem? E as que
   sustentam a sobrevivência — as **sementes**, o **balde de água** (dois fazem uma fonte infinita) e as **pepitas de ferro** (fazem espada e
   armadura) — ficam?
2. O **escudo** entra como defesa? E o **machado** (a arma do bombeiro)?
3. **Diamante** (espada e armadura) no loot raríssimo da base militar e do cofre fechado: pode? Hoje o gerador proíbe "diamond" por conta
   da regra dos minérios, uma restrição do agente.
4. Os itens que ferem a criatura pelo **fogo e pelo calor** (a pederneira, o balde de lava, a espada com Aspecto Flamejante) e a **luz**
   (tochas, lanternas) entram no loot? (Decidir com o estudo da criatura.)
5. Quais móveis passam a guardar? A lista de candidatos da seção 4.6 (estantes, prateleiras, gôndolas, mochilas, malas, bolsas, gavetas no
   chão, carrinhos, lixeiras) — todos, ou uma parte?
6. A **busca com tempo** (segurar o botão direito, 1 a 4 s, com barulho que a criatura ouve) ou a tela abrindo na hora, como hoje?
7. A **fartura**: comida escassa, padrão ou farta por padrão? E deixar o jogador escolher ao criar o mundo?
8. A Alpha vai para **servidor com vários jogadores**? (Decide o loot dividido ou por jogador.)
9. O **baú de madeira continua fabricável** pelo jogador, para guardar as coisas dele? O pedido diz "no mapa".
10. A **comida de 200 anos** (a carne podre e a batata venenosa, que matam a fome com risco) pode entrar?

## 9. As fontes
**O projeto:** `lab/gera_loot.py`; `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Arquiteto.java`, `Construcao.java`;
`mods/decoracao/src/main/java/com/devilsden/decoracao/Mobiliar.java`, `Mobilia.java`, `InterioresDaBase.java`, `bloco/GuardadoBlockEntity.java`,
`bloco/BlocoGuardado.java`, `bloco/BlocoMovel.java`; `mods/carros/src/main/java/com/devilsden/carros/bloco/CarroBlockEntity.java`,
`BlocoCarro.java`, `ParteDoCarro.java`, `TipoDeCarro.java`, `MalasDa4C2.java`; `mods/dev/src/main/java/com/devilsden/dev/ComandosLoot.java`;
`docs/arquitetura/08-cidades-e-estradas.md`, `09-os-carros.md`, `14-a-decoracao.md`, `00-mapa.md`, `04-os-mods-do-pack.md`;
`docs/design/01-capitulo-1-ambientacao.md`, `02-roteiro-capitulo-1.md`, `03-alpha-jogavel.md`; `docs/curseforge/01-o-pacote.md`; as memórias
[[loot-overhaul-futuro]], [[plano-antigo-em-espera]], [[sem-mobs-comuns]], [[agua-nao-gerada]], [[sem-minerios-por-enquanto]],
[[sem-restricoes-inventadas]], [[nada-com-cara-de-padrao]].

**O jogo 1.20.1 + Fabric API 0.92.12** (`python lab/fonte_mc.py`): `RandomizableContainerBlockEntity`, `LootTable`, `LootPool`,
`LootPoolEntries`, `LootPoolSingletonContainer`, `LootItemFunctions`, `LootItemConditions`, `NumberProviders`, `UniformGenerator`,
`LootContext`, `SetItemCountFunction`, `SetItemDamageFunction`, `EnchantRandomlyFunction`, `EnchantWithLevelsFunction`,
`SetEnchantmentsFunction`, `LootItemRandomChanceCondition`, `Enchantment`, `EnchantmentHelper`, `DyeableLeatherItem`, `Foods`, `FoodData`,
`Player`, `Block`, `MobEffect`, `Tiers`, `Items`, `SwordItem`, `DiggerItem`, `Attributes`, `ArmorMaterials`, `CombatRules`, `Level`,
`GameRules`, `WaterFluid`, `CropBlock`, `ChestMenu`, `HopperMenu`, `DispenserMenu`, `ChestBlock`, `CompoundContainer`,
`ContainerOpenersCounter`, `BaseContainerBlockEntity`, `BlockEntity`, `ClientboundLevelChunkPacketData`, `Minecraft` (cliente),
`ServerPlayer`, `ServerLevel`, `SoundEvents`; `fabric-api`: `ServerTickEvents`, `AttachmentTarget`, `AttachmentRegistry`,
`GameRuleRegistry`.

**A web:**
- https://minecraft.wiki/w/Loot_table
- https://minecraft.wiki/w/Tutorial:Hunger_management
- https://modrinth.com/mod/lootr
- https://modrinth.com/mod/lootr/version/0.7.35.85
- https://www.curseforge.com/minecraft/mc-mods/lootr-container-compat
- https://www.curseforge.com/minecraft/mc-mods/container-searching
- https://modrinth.com/project/DDYhh6hI
- https://modrinth.com/mod/blockentitylimiter
- https://modrinth.com/mod/ebe
- https://7daystodie.wiki.gg/wiki/Looting
- https://7daystodie.wiki.gg/wiki/Lucky_Looter
- https://7daystodie.wiki.gg/wiki/Sedan
- https://xgamingserver.com/docs/7-days-to-die/loot-settings
- https://pindrop.gg/project-zomboid/vehicles
- https://github.com/FWolfe/Zomboid-Modding-Guide/blob/master/api/README.md
- https://nodecraft.com/support/games/project-zomboid/how-to-change-the-loot-rarity-on-a-project-zomboid-server
- https://xgamingserver.com/docs/dayz/central-economy
- https://www.gameserverkings.com/knowledge-base/dayz/how-to-increase-loot/
- https://dayz.gamepedia.com/Vehicle_Wrecks (não abriu: o conteúdo veio do resumo da busca)
- https://xgamingserver.com/blog/scum-loot-locations-guide/
- https://wiki.vintagestory.at/index.php/Json_block_behaviors_Multiblock

Vizinhos: [[../../03-alpha-jogavel]] · [[../../../arquitetura/14-a-decoracao]] · [[../../../arquitetura/09-os-carros]] ·
[[../../../arquitetura/08-cidades-e-estradas]]   Origem: [[loot-overhaul-futuro]] · [[plano-antigo-em-espera]]
