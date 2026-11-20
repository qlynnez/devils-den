# O loot de hoje e tudo o que o pedido 2 toca: os baús, os guardados, os móveis e os veículos

atualizado: 19/11/2026
cobre: o levantamento (só leitura) do loot como roda hoje no código (o Arquiteto, a Construcao, as 14 tabelas do lab/gera_loot.py, os Guardados, o Mobiliar, o GuardadoBlockEntity), o grep dos contêineres do jogo em todos os mods, os blocos que "teoricamente guardam" na decoração, nas Ruínas e no Carros, como os veículos são feitos e onde guardariam loot (o M4b), os saqueados, o baú bônus e as outras fontes de baú do jogo, e o que tirar a receita do baú implica; FATO separado de PROPOSTA

> O pedido 2 do dono (19/11/2026, `docs/design/03-alpha-jogavel.md`): "remover todo o baú de madeira padrão do Minecraft do jogo. Não
> existem mais esses baús no mapa"; o loot nos gaveteiros, estantes, gavetas, bolsas, malas, mochilas e em "qualquer tipo de veículo";
> na Alpha, "puramente com espadas, armadura e comida", sem armas de fogo.

**Como ler.** FATO = lido no código, medido num doc ou citado do jogo 1.20.1 (`python lab/fonte_mc.py`). PROPOSTA = ideia deste agente
para o plano; nada aqui foi mudado no projeto. Os caminhos curtos estão na legenda do fim (seção 11).

---

## 0. O essencial

1. **FATO.** Só um lugar no código põe contêiner do jogo no mundo: a `Construcao`, nos prédios (`Blocks.CHEST` e `Blocks.BARREL`,
   Construcao.java:433-441), com a tabela `devilsden_ruinas:chests/<categoria>` (Construcao.java:350). Nenhum mod usa baú com armadilha,
   funil, dispensador, estante cinzelada, pote, shulker nem baú do Ender (o grep de todos os `Blocks.*`, seção 1.5).
2. **FATO.** Desde a 3ª leva da decoração (16/10/2026), no MESMO passo da geração do chunk, o `Mobiliar` troca cada um desses baús e
   barris pelo móvel guardado do cômodo, com a MESMA tabela e a MESMA semente (Estrada.java:181 e :205; Mobiliar.java:248-280). Num mundo
   novo com os 6 mods, pelo código, o jogador não acha baú de madeira nos prédios: acha o guarda-roupa, a geladeira, o arquivo...
   **Isso diverge do que o dono descreveu** ("alguns baús espalhados pelo mapa"): seção 7, a trava de coerência.
3. **FATO.** O loot existe só em 30 dos 37 tipos de prédio das Ruínas, em no máximo 12 guardados por prédio (Arquiteto.java:2489-2521).
   Bases militares, indústrias, mineradoras, aterros, subestações, metrô e quedas de avião têm ZERO loot (o único `setLootTable` do
   projeto é o da Construcao).
4. **FATO.** Os 19 móveis que são contêiner (`Mobilia.guardado`) só têm loot quando nasceram de um baú; os que a decoração põe nos
   cômodos (de 5 a 8 numa casa comum) nascem vazios (Mobiliar.java:603, InterioresDaBase.java:986, InterioresDoMetro.java:235).
5. **FATO.** Nenhum veículo guarda nada: o bloco do meio (`BlocoCarro`) não tem `use`, a ficha (`CarroBlockEntity`) não é contêiner, e
   quebrar um pedaço quebra o veículo "sem soltar nada". As malas, as bolsas e a caixa de isopor do Carros são blocos sem item e sem
   inventário.
6. **FATO.** As 14 tabelas de hoje são "itens comuns do jogo": a espada só sai na delegacia (13,5% dos guardados, no sorteio raro) e no
   presídio (2,5%); a armadura, no shopping e nos bombeiros (couro gasta) e no raro da casa, da delegacia e do presídio; a comida domina só o
   mercado (86% do sorteio comum) e a casa (48%).
7. **FATO.** O baú de madeira ainda é **craftável**: a receita do jogo pede 8 `#minecraft:planks`, e a tábua morta está nessa tag
   (terra/.../tags/items/planks.json). O barril não é (pede `#minecraft:wooden_slabs`, e não existe laje de tábua morta).
8. **FATO.** O **baú bônus** do jogo (a opção do mundo, desligada por padrão) não é tratado por nenhum mod: ligado, põe um baú de madeira
   no spawn com machado, picareta, maçã, pão, salmão e MADEIRA DO JOGO (que destrava o barril e os barcos com baú).
9. **PROPOSTA (o caminho mais curto):** (a) as tabelas da Alpha em `lab/gera_loot.py` (comida, espada, armadura); (b) o loot também nos
   móveis guardados que nascem fechados; (c) o M4b sem animação (o clique no veículo abre o compartimento); (d) a receita do baú (e do
   barril e do baú com armadilha) tirada por JSON com `fabric:load_conditions`, sem Java; (e) o baú bônus trocado por `minecraft:no_op`, sem
   Java; (f) a rede de segurança e a medida "0 baús do jogo" num mundo novo.

---

## 1. O loot de hoje, do desenho ao jogador (FATO)

### 1.1 O desenho: onde e quantos (Arquiteto)

- **Quando:** o `guardar` roda no fim do estrago de cada prédio, depois do desabar, dos montes, do entulho e das bombas
  (Arquiteto.java:114; só na prova do teste 7, antes do corte: :88). Sorteio próprio do prédio (sal `0x10_07`), que não mexe no resto do
  desenho (Arquiteto.java:2542).
- **Quem guarda:** `categoriaDoLoot` (Arquiteto.java:2451-2483) liga cada tipo a uma das 14 categorias. Não guardam (null): a praça, o
  parque, os tanques, o pórtico, a plataforma, a rotatória e a feira (Arquiteto.java:2481). Ficam 30 tipos com loot.
- **Quantos** (`quantosGuardados`, Arquiteto.java:2489-2521), antes do estrago, no máximo 12:

| tipo | a conta (u sorteado de 0 a 1) | tipo | a conta |
|---|---|---|---|
| casa | 1 em 55%; +1 se 2 andares e u < 0,12 | sobrado | andares × (0,25 a 0,75) |
| edifício | andares × (0,15 a 0,45) | torre | andares × (0,12 a 0,37) |
| esqueleto | 1 em 25% | muro | 1 em 20% |
| loja | 1 ou 2 (35%) | farmácia, conveniência | 1 a 3 |
| posto, igreja | 1 ou 2 | mercado | 3 a 6 |
| hospital | 2 + andares × (0,3 a 0,7) | delegacia, bombeiros | 2 a 4 |
| presídio | 3 a 7 | escola, galpão | 2 a 5 |
| shopping | 4 a 10 | estacionamento | 1 em 30% |
| terminal | 4 a 12 | hangar | 2 a 6 |
| borracharia | 1 em 50% | posto de saúde, torre de controle, estação, oficina | 1 a 3 |
| armazém | 3 a 7 | pátio de carga | 1 em 30% |
| banco | 1 ou 2, +1 se 2 andares | praça, parque, tanques, pórtico, plataforma, rotatória, feira | 0 |

- **O estrago come parte:** cada um fica com a chance 0,45 + 0,55 × estado (Arquiteto.java:2545).
- **Onde:** em cima do piso ou da laje, com o vão livre em cima, debaixo de um teto até 3 andares acima (menos no muro,
  Arquiteto.java:2553), longe da escada, encostado numa parede de verdade, de costas para ela; um por andar sorteado, depois repete; nunca
  dois colados, porque viram o baú duplo do jogo (Arquiteto.java:2606-2647).
- **Baú ou barril:** o mercado, a conveniência, o posto, o galpão, o estacionamento, os bombeiros, o hangar, o armazém, o pátio de carga,
  o presídio e a oficina guardam também em barril: 60% barril (um em cada 3,3 deitado), o resto baú (Arquiteto.java:2525-2530, :2589-2593).

### 1.2 O mundo: o bloco do jogo e a tabela (Construcao)

- A peça BAU vira `Blocks.CHEST` virado para o rumo; BARRIL e BARRIL_DEITADO viram `Blocks.BARREL` (Construcao.java:433-441).
- Logo depois de pôr o bloco, o `encher` grava a tabela `devilsden_ruinas:chests/<categoria>` com a semente do lugar
  (Construcao.java:320-321, :345-352). O jogo sorteia os itens só na primeira vez que alguém abre (ou que algo lê o conteúdo: o
  `getItem`, o `isEmpty`, o quebrar): `unpackLootTable`, que chama o `LootTable.fill` com o conjunto de parâmetros CHEST
  (RandomizableContainerBlockEntity.java:37, :67, :80 do jogo 1.20.1). Mudar as tabelas não muda o mundo gerado.
- **Os saqueados:** `SAQUEADO = 0.15` (Construcao.java:65). O lugar sorteado como saqueado não recebe tabela: fica vazio
  (Construcao.java:347, :355-357). A semente do lugar é `Povoados.mistura(semente do prédio ^ posição)` e é privada
  (Construcao.java:359-361); o `saqueado` é público.

### 1.3 A troca pelo móvel (a 3ª leva da decoração: Guardados, Mobiliar, GuardadoBlockEntity)

- **A ordem é garantida no mesmo chunk:** o `Estrada.place` chama a `Construcao.construir` (Estrada.java:181) e, no fim, os ganchos
  `DEPOIS` (Estrada.java:205-207), onde a decoração inscreveu o `Mobiliar` (DevilsDenDecoracao.java:25) e o Carros o `Estacionar`
  (DevilsDenCarros.java:26).
- **O que vira o quê (conta pura, `Guardados.doPredio`, Guardados.java:47-117):** cada peça BAU, BARRIL e BARRIL_DEITADO do Volume vira
  o móvel guardado do cômodo da frente (depois dos outros lados), virado como o baú, INTEIRO ou GASTO, nunca tombado (Guardados.java:105).
  O móvel sai do ambiente (`Guardados.movel`, Guardados.java:127-203); os principais:

| ambiente | o baú vira | o barril vira |
|---|---|---|
| escritório, diretoria | arquivo de aço 60%, armário de aço | idem |
| quarto (e o de criança) | guarda-roupa 50%, gaveteiro 35%, criado-mudo 15% | idem |
| cozinha | geladeira 50%, armário de cozinha | idem |
| quitinete | guarda-roupa 50%, geladeira | idem |
| mercado, depósito | geladeira de bebidas | idem |
| vendinha | geladeira de bebidas 50%, armário de aço | idem |
| bar, restaurante, lanchonete, praça de alimentação, refeitório | geladeira de bebidas 50%, armário de cozinha | idem |
| farmácia, recepção, salas do posto de saúde | armário de remédios | idem |
| enfermaria e setores do hospital | carrinho de emergência 30%, armário de remédios | idem |
| delegacia, interrogatório, sala de provas | armário de armas 50%, arquivo de aço | idem |
| cela, escola, loja de eletrônicos, shopping, saguão e alas do terminal | armário de aço | idem |
| bombeiros | armário de bombeiro | idem |
| igreja, sala, banheiro, cabeleireiro | gaveteiro | idem |
| agência / caixas do banco | arquivo 60%, gaveteiro / gaveteiro 70%, arquivo | idem |
| galpão, oficina, mecânica, garagem, feira, usinagem | bancada de ferramentas | tambor |
| hangar, armazém, plataforma, tipo sem ambiente | bancada 60%, armário de aço | tambor |
| esqueleto, muro, obra, restos | gaveteiro | tambor |

  Duas exceções com dado próprio: no quarto de criança, metade dos baús vira o **baú de brinquedos** (Guardados.java:102; Casa3D.java:53);
  no saguão e na restituição do terminal, 60% vira o **guarda-volumes** na cor do terminal (Guardados.java:108; Aeroporto4A.java:66).
- **No mundo (`Mobiliar.trocarGuardado`, Mobiliar.java:248-280):** só troca onde ainda está o `ChestBlock` ou o `BarrelBlock`
  (Mobiliar.java:254); lê a gravação INTEIRA do baú (`LootTable` e `LootTableSeed`, ou os itens, e o nome: `paraOGuardado`,
  Mobiliar.java:286-303); tira a ficha do baú (Mobiliar.java:260); põe o móvel (Mobiliar.java:271); e carrega a gravação pelo `load`,
  nunca pelo `getItem`, que sortearia o loot sem o mundo (Mobiliar.java:277). O guardado alto debaixo de algo vira o gaveteiro, com o
  mesmo loot. O "já saqueado" (o baú sem tabela) vira o móvel vazio.
- **O inventário (`GuardadoBlockEntity`):** 27 lugares (GuardadoBlockEntity.java:29), o molde do barril do jogo sem o estado OPEN, a
  tabela e a semente gravadas como o jogo grava (:58, :67), a tela de 3 fileiras do baú (`ChestMenu.threeRows`, :94: no cliente é a
  `ContainerScreen` com a textura `generic_54`, a mesma do baú; MenuScreens.java:85 do jogo) e o som do barril para todos os móveis, de
  madeira ou de metal (:33, :38).
- **O bloco (`BlocoGuardado`):** abre com o botão direito em qualquer estado (BlocoGuardado.java:40-48); o item renomeado dá o nome
  (:52); quebrado, solta o que tem dentro, como o barril (:60-68) — e, se a tabela ainda não foi sorteada, o `dropContents` a sorteia
  na hora (o `getItem` do jogo chama o `unpackLootTable`).
- **O registro:** a classe do bloco sai do `Mobilia.guardado()`: guardado vira `BlocoGuardado` (ou `BlocoGuardadoComVariante`),
  e um tipo de BlockEntity só (`TIPO_GUARDADO`) serve a todos (BlocosDaDecoracao.java:43-44, :54).

### 1.4 As tabelas (lab/gera_loot.py) e o quanto delas já é "Alpha"

- 14 tabelas em `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/`: casa, escritorio, mercado, farmacia, posto,
  delegacia, presidio, escola, shopping, igreja, bombeiros, galpao, obra, entulho (gera_loot.py:42). Cada uma: o COMUM (de 1 a 6
  sorteios) e o RARO (1 sorteio, quase sempre o "nada"). O desgaste das armas e da roupa: de 15% a 65% da durabilidade (gera_loot.py:33).
- **Proibidos** (gera_loot.py:171, e o LootTest confere as tabelas geradas): diamante, esmeralda, barra de ouro, netherite, lápis,
  minério, cru, detrito antigo, redstone, ametista, quartzo. A regra vem da memória [[sem-minerios-por-enquanto]].
- **Medido aqui (19/11/2026, pela conta dos pesos do gera_loot.py; FATO):**

| tabela | sorteios | comida no comum | armadura no comum | espada no raro | armadura no raro | itens do comum fora de "comida, espada, armadura" |
|---|---|---|---|---|---|---|
| casa | 2 a 4 | 48% | 0 | 0 | 6,0% (couro) | 12 |
| escritorio | 2 a 4 | 22% | 0 | 0 | 0 | 9 |
| mercado | 3 a 6 | 86% | 0 | 0 | 0 | 3 |
| farmacia | 2 a 5 | 15% | 0 | 0 | 0 | 7 |
| posto | 2 a 4 | 29% | 0 | 0 | 0 | 8 |
| delegacia | 2 a 4 | 16% | 0 | 13,5% (ferro, pedra) | 10,1% (malha, escudo) | 7 |
| presidio | 1 a 3 | 12% | 0 | 2,5% | 5,1% | 9 |
| escola | 2 a 4 | 20% | 0 | 0 | 0 | 9 |
| shopping | 2 a 5 | 15% | 22% (couro gasto) | 0 | 0 | 10 |
| igreja | 1 a 3 | 12% | 0 | 0 | 0 | 7 |
| bombeiros | 2 a 4 | 15% | 23% (couro gasto) | 0 | 0 | 6 |
| galpao | 2 a 5 | 0 | 0 | 0 | 0 | 8 |
| obra | 1 a 3 | 0 | 0 | 0 | 0 | 6 |
| entulho | 1 a 2 | 0 | 0 | 0 | 2,0% | 8 |

  (Contei como comida também o mel, o leite, a cenoura e a maçã douradas; o escudo, como armadura. Fora disso: papel, barbante, vela,
  gravetos, sementes, garrafa, tigela, pepita, corrente, carvão vegetal, tocha, balde, ferramentas gastas, discos, poções de água...)
- **Medido nos docs (FATO):** sorteadas 2.000 vezes cada no jogo, de 1,7 pilhas por guardado (entulho) a 4,8 (mercado); o pão sai em 33%
  dos guardados da casa, a flecha em 54% dos da delegacia (08-cidades-e-estradas.md:1980).

### 1.5 O grep: quem põe contêiner do jogo e quem fala de tabela de loot (FATO)

Todos os `Blocks.*` usados no `src/main` dos 7 mods (19/11/2026): AIR, GRAVEL, COARSE_DIRT, SMOOTH_STONE, WHITE/GRAY/BLACK_CONCRETE,
PACKED_MUD, DEAD_BUSH, COBBLESTONE, DIRT, WATER, STONE, LAVA, GLASS_PANE, MAGMA_BLOCK, CHAIN, BLACKSTONE, **BARREL (2×)**, ANDESITE, TUFF,
STONE_BRICK_WALL/SLAB, STONE_BRICKS, LADDER, IRON_TRAPDOOR, IRON_DOOR, CRACKED_STONE_BRICKS, **CHEST (1×)**, BASALT. Nenhum arquivo de
estrutura pronta (`.nbt`) em nenhum mod.

| o quê | onde | o que faz |
|---|---|---|
| `Blocks.CHEST` | Construcao.java:433 | o baú do guardado (peça BAU) |
| `Blocks.BARREL` | Construcao.java:434, :436 | o barril em pé e o deitado |
| `TRAPPED_CHEST`, funil, dispensador, shulker, baú do Ender, pote, estante cinzelada | nenhum lugar | — |
| `setLootTable` | Construcao.java:350 (o único) | grava `devilsden_ruinas:chests/<categoria>` |
| `RandomizableContainerBlockEntity` | Construcao.java:350; GuardadoBlockEntity.java:28 (extends); Mobiliar.java:274-277, :291-320 | o baú, o móvel, a passagem da tabela |
| `ChestBlock` / `BarrelBlock` | Mobiliar.java:254 | a troca só onde o baú ou o barril está |
| o id da tabela | Construcao.java:351; ComandosLoot.java:91 (o `/dd loot`) | `devilsden_ruinas:chests/` + a categoria |
| os JSON das tabelas | ruinas/.../loot_tables/chests/*.json (14) | o `"type": "minecraft:chest"` é o tipo da tabela, não o bloco |
| o drop de cada bloco | decoracao/.../loot_tables/blocks (282), ruinas/.../loot_tables/blocks (244), terra (5) | cada bloco solta ele mesmo; o Carros não tem nenhuma: o carro e os miúdos não soltam nada |
| `GuardadosTest` | decoracao/src/test/.../GuardadosTest.java:108-128 | a tabela e a semente passam do baú para o móvel |
| `LootTest` | ruinas/src/test/.../LootTest.java:33, :134-157 | as categorias do Arquiteto = os arquivos; nenhum proibido |

### 1.6 As medidas que existem (FATO)

- 720 prédios quase inteiros de 18 tipos (LootTest), por prédio, em média: casa 0,5 (de 0 a 2), sobrado 1,5, edifício 2,5, torre 3,1,
  mercado 3,5, hospital 4,0, shopping 6,4, muro 0,3 (08-cidades-e-estradas.md:1978).
- A metrópole do mundo de teste (`/dd baus 700`): 979 prédios, 604 com guardado, 967 guardados (30 barris), 158 saqueados (16%)
  (08-cidades-e-estradas.md:1981). Em volta da vila de teste (`/dd baus 1500`): 55 prédios, 22 com guardado, 32 guardados, 5 saqueados.
- O prédio destruído guarda quase metade do inteiro: 80 edifícios de 10 andares, 232 guardados no estado 0,95 contra 124 no 0,15.
- **Não existe** medida, no mundo gerado, de quantos baús ou barris do jogo sobram depois do Mobiliar: o `/dd baus` conta as peças do
  desenho, não os blocos do mundo (ComandosLoot.java:138-198).

---

## 2. Os blocos que "teoricamente conseguem guardar um item"

### 2.1 Os 19 que já são contêiner hoje (a decoração, `Mobilia.guardado`)

FATO: os conjuntos estão em Mobilia.java:379-381 (os 14 da 3ª leva), :520 (2S), :637 (3D), :684 (4A), :740 (4S), :796 (4D); o
`guardado()` em :384-389. Todos têm FACING, o ESTADO (inteiro, gasto, tombado, aberto, quebrado; Mobilia.java:857) e, os com mais de
uma variante, a VARIANTE. "Abre" = tem o estado ABERTO desenhado (o vazio; Mobilia.java:474, :484). "Madeira" = som de madeira e
machado; os outros soam metal e pedem picareta. Os números de "onde nasce" são das receitas do `Interiores` (o código; não há medida
por prédio desses móveis vazios).

| id (devilsden_decoracao:) | abre | tomba | variantes | som | onde nasce com loot (vindo do baú) | onde nasce VAZIO (a receita do cômodo) |
|---|---|---|---|---|---|---|
| arquivo_de_aco | sim | sim | 1 | metal | escritório, delegacia, banco, indústria | escritório: 1 no canto em 50% + 1 a 3 (Interiores.java:476-481); delegacia: 2 + 2 a 4 (:1048, :1057); agência 1 a 2, caixas 1 a 2, escritório da indústria 1 a 3 |
| armario_de_aco | sim | sim | 4 | metal | cela, escola, shopping, terminal, galpão (40%) | escola: 1 a 3 (:904); a sacristia da igreja: 1 (:916); bombeiros: 1 a 2 em 50% (:1108); galpão 1 a 2 (:1151); indústria, oficina, mecânica; o armário do soldado das bases |
| armario_de_remedios | sim | sim | 1 | metal | farmácia, hospital, posto de saúde | enfermaria: 1 + 1 a 3 (:682, :687) |
| carrinho_de_emergencia | não | sim | 3 | metal | hospital (30%) | enfermaria: no canto em 50%, mais um solto (:680, :691) |
| geladeira_de_bebidas | sim | sim | 1 | metal | mercado, vendinha, bar, restaurante | vendinha 1 a 3 (:523); mercado: 4 a 9 no fundo + 2 a 4 (:568, :570); bar 1 a 2, restaurante 1, lanchonete 1 a 2 |
| geladeira | sim | sim | 1 | metal | cozinha, quitinete | cozinha: 1 ao lado da pia (:1006); quitinete 1; refeitório 1 (:1125) |
| guarda_roupa | sim | sim | 1 | madeira | quarto, quitinete, loja de roupa | quarto: 1 a 2 (:993) |
| gaveteiro | sim | sim | 1 | madeira | quarto, sala, igreja, banheiro, esqueleto, muro; o substituto do alto | caixas do banco: 1 a 3 (:1375) |
| criado_mudo | sim | sim | 1 | madeira | quarto (15%) | quarto: 1 ao lado da cama (:991) |
| armario_de_cozinha | sim | sim | 1 | madeira | cozinha, bar, restaurante | casa da 3D (o armário na cozinha em 50%) |
| armario_de_armas | sim | sim | 1 | metal | delegacia (50%), paiol | delegacia: 1 a 2 (:1056); o paiol das bases (aberto em 30 a 50%) |
| armario_de_bombeiro | sim | sim | 5 | metal | bombeiros | bombeiros: 2 ou 3 a 6 (:1093, :1097) |
| bancada_de_ferramentas | não | não | 1 | madeira | galpão, oficina, hangar, armazém | galpão 1 a 3 (:1150); mecânica 2+; oficina 1 a 3; indústria 1 a 2 |
| tambor | não | sim | 1 | metal | o barril do galpão, da oficina, do hangar, do esqueleto | galpão, oficina e mecânica: no canto ou solto |
| bau_de_pe_de_cama | sim | sim | 2 | madeira | — | alojamento das bases: sorteado em 65% dos beliches, sai em 30 a 50% deles pela densidade (InterioresDaBase.java:91, :435); aberto 25%, arrombado 15% |
| bau_de_brinquedos | não | sim | 12 | madeira | metade dos baús do quarto de criança | quarto de criança da 3D (60%) |
| guarda_volumes | não | não | 12 | metal | 60% dos baús do saguão e da restituição | terminal (4A): fechado 30%, meio arrombado 35%, todo arrombado 35% |
| geladeira_de_vacinas | não | sim | 2 | metal | — | a sala de vacina do posto de saúde (a que define o cômodo) e a farmácia básica (25%) (14-a-decoracao.md:1026-1030) |
| cofre_arrombado | não | não | 5 | metal | — | um por prédio no máximo: na diretoria 15%, na agência 20%, na vendinha 8%, no estoque 10%; **o fechado ("o guardado intacto, para o loot overhaul") em 1 de 10 cofres** (Escritorio4D.java:58-62) |

### 2.2 Os da decoração que guardariam, mas NÃO são contêiner (BlocoMovel)

FATO (o estado e a variante, pelo Mobilia.java; o lugar, pelas receitas). Todos soltam o próprio item quando quebrados
(decoracao/.../loot_tables/blocks/<id>.json).

| grupo | ids (devilsden_decoracao:) e o que o dono citou |
|---|---|
| **estantes e prateleiras** ("estantes") | estante_de_livros (sala 1 a 2, escola 2), prateleira_de_parede (3 var.), prateleira_de_remedios (4), gondola (6), prateleira_porta_pallet, expositor_de_paes (3), expositor_de_revistas (6), expositor_giratorio (5), torre_de_perfumes (6: cheia 30%, saqueada 45%), balcao_refrigerado (16), buffet, freezer_horizontal |
| **gavetas** ("gavetas", "gaveteiros") | mesa_de_escritorio (11 var.), mesa_de_baia, mesa_do_professor, carteira, balcao (8), balcao_com_caixa (4), bancada_de_inox (5), bancada_de_laboratorio (6), camara_fria_de_gavetas (7), caixas_de_arquivo (5), arquivo_revirado, gaveta_no_chao (5: a gaveta tirada, na frente do móvel aberto em 55% dos quartos da 4D) |
| **bolsas, mochilas** ("bolsas", "mochilas") | mochila (12: a escolar de pé nas 4 cores 0 a 3, deitada 4 e 5, aberta com as coisas saindo 6 e 7, a cargueira de pé 8 e 9, tombada 10 e 11; no saguão, na espera, na restituição, na imigração, na escola, no quarto e no quarto de criança: Aeroporto4A.java:54-55), objeto_perdido (11) |
| **armários sem porta-contêiner** | armario_aereo (7, na parede), armario_de_provas (4), epi_de_prontidao (6), banco_de_vestiario (7), quadro_eletrico, porta_prontuarios (4) |
| **carrinhos** | carrinho_de_compras (7), cesta, carrinho_de_ferramentas, carro_de_medicacao (3), carrinho_de_curativo (3), carro_de_anestesia (3), carro_de_limpeza (4), carrinho_de_bagagem (6), carrinho_de_assadeiras (8), carrinho_ambulante (11), carrinho_de_bebe (6), carrinho_de_mao (7) |
| **caixas e eletrodomésticos** | caixa_de_papelao (6), engradados, maquina_de_lavar, cesto_de_roupa, fogao, fogao_industrial, forno_de_padaria (6), copiadora |
| **lixo** | lixeira_de_poste, lixeira_de_pedal (5), lixeira_de_coleta_seletiva (11), saco_de_lixo, sacos_de_lixo |

### 2.3 Os miúdos do Carros (as malas e as bolsas)

FATO: são `BlocoMiudo` (BlocoMiudo.java:26-28): FACING, FORMA de 0 a 2 e COR de 0 a 3; sem item, sem BlockEntity, sem tabela de drop
(saem com a mão e não soltam nada). Registro em BlocosCarros.java:31-106.

| id (devilsden_carros:) | linha | a forma 0 / 1 / 2 | onde nasce |
|---|---|---|---|
| mala | BlocosCarros.java:31 | deitada / de pé / aberta | em volta do avião partido e do destroçado; a Carga dos carros (1 ou 2 do lado em 35% dos de bagagem; 2 a 5 em volta do virado; 1 a 3 atrás do porta-malas aberto; aberta em 40%: 09-os-carros.md:971); emprestada pela decoração em 32% dos quartos, quitinetes, saguões, esperas e restituições (Interiores.java:2469) |
| mala_de_bordo, mala_grande, bolsa_de_viagem | :44, :46, :48 | (as 2C) | o atendimento de solo, debaixo da porta do porão (abertas na cena saqueada, 30%); a fila do último voo no saguão; os pertences das bases |
| mala_de_bordo_rachada, mala_grande_rachada | :99, :102 | de pé / deitada / estourada | a seção F da 2ª parte da 4C (MalasDa4C2) |
| bolsa_de_resgate | :54 | — | o socorro interrompido (Resgates) |
| malote, cedulas | :64, :62 | — | o carro-forte (no banco e o arrombado na rodovia, 1 em ~140 caminhões sozinhos) |
| caixa_de_isopor | :76 | — | os miúdos da 4C |
| carrinho_de_bordo, carrinho_de_bordo_enterrado | :50, :90 | — | os destroços de avião; meio enterrado na areia |
| estojo_de_violao | :105 | fechado / aberto vazio / aberto com o violão | a seção F da 4C |

### 2.4 As Ruínas

FATO: nas Ruínas, só a cancela e os fios têm BlockEntity; nenhum bloco é contêiner. Os que guardariam:

| id (devilsden_ruinas:) | o estado | onde nasce |
|---|---|---|
| conteiner | COR (6), PARTE (lado, porta fechada, porta aberta), FACING | as pilhas do pátio de carga (45%) e do pórtico (sempre), até 4 de alto (escritas pela Construcao) |
| caixa_militar | FORMA: fechada, aberta com a palha, tampa no chão, arrombada, desmanchada | as bases militares |
| cunhetes_vazios, equipamento_de_soldado, galoes | formas | as bases, os bloqueios |
| gavetas_do_cofre, porta_do_cofre, caixa_eletronico (aberto ou arrancado: "o cofre vazio") | — | o banco |
| porta_objetos, gaiola_de_botijoes | ESTADO | o banco (porta giratória), o posto (4R) |
| lixeira_suspensa, lixeira_de_grade, lixeira_com_tampa | ESTADO, FERRUGEM, CHEIA (a sacola dentro) | a calçada das casas |
| cacamba_de_lixo, cacamba_de_entulho | ESTADO | o comércio, a obra |
| tambor (de óleo), contentor_ibc, bombona, latao_de_leite | FORMA (o IBC e a bombona "vazios") | postos, galpões, indústria, porteira |
| banca_de_jornal, banca_da_feira (caixotes), maquina_de_bilhetes, guiche | PARTE, ESTADO | a rua, a feira, o metrô |

### 2.5 A regra dos que nascem vazios (FATO)

- "Os que o Interiores põe nascem vazios (já revirados); só os que eram baú levam a tabela" (14-a-decoracao.md:66-70; o mesmo no javadoc
  do conjunto `GUARDADOS`, Mobilia.java:379).
  O código confirma: o `por` do Mobiliar só faz o `setBlock` (Mobiliar.java:603); a indústria (Mobiliar.java:357), as bases
  (InterioresDaBase.java:986) e o metrô (InterioresDoMetro.java:235) põem os móveis cada um pelo seu `setBlock`; nenhum grava tabela.
- O guardado com loot fica sempre fechado (INTEIRO ou GASTO, Guardados.java:105): "não é móvel do cômodo". O ABERTO é o vazio dentro, em
  25% (o prédio inteiro) a 40% (o destruído) dos que abrem fora do tombado; medido 30% (14-a-decoracao.md:395-397).
- "Não há baú do jogo nas obras da base: o baú nasce só da receita, vazio" (16-as-bases-militares.md:121).
- Consequência: hoje o jogador abre dezenas de móveis vazios para cada um com loot. Uma casa comum (2 quartos e a cozinha) tem de 5 a 8
  guardados vazios pela receita (2 criados-mudos, 2 a 4 guarda-roupas, a geladeira, às vezes o armário de cozinha) contra 0,5 com loot.

---

## 3. Os veículos

### 3.1 Como são feitos (FATO)

- **142 tipos** (`TipoDeCarro`, Categoria em TipoDeCarro.java:937-955): CARRO 5 (hatch, sedã, picape, van, picape dupla), SERVICO 3
  (viatura, ambulância, bombeiro), ONIBUS 1, CAMINHAO 4 (baú, tanque, aberto, basculante), MOTO 1, BICICLETA 1, TREM 6 (locomotiva, vagão
  fechado, tanque, gôndola, plataforma, vagão do metrô), CARGA 2 (contêiner de 20 e de 40), MAQUINA 32 (do carro-forte ao ônibus
  articulado), MILITAR 8 (jipe, caminhão de tropa, blindado, helicóptero, caça, tanque militar, shelter, reboque), AVIAO 48 (as seções das
  6 famílias) e PECA 31 (as peças soltas).
- **Não são entidades:** o veículo é um bloco do meio (`BlocoCarro`, BlocoCarro.java:20, `BaseEntityBlock`) com a ficha
  (`CarroBlockEntity extends BlockEntity`, CarroBlockEntity.java:25) e pedaços invisíveis só de colisão (`ParteDoCarro`,
  ParteDoCarro.java:30). O cliente desenha o veículo inteiro pela ficha (`CarroRenderer`, os `.bbmodel`).
- **O que a ficha guarda:** o tipo, o meio em relação ao bloco, o rumo, a inclinação, a cor, a ferrugem, os vidros, as rodas, a porta
  aberta (-1 nenhuma, 0 a esquerda, 1 a direita, 2 o porta-malas; o construtor em Carro.java:31), a porta faltando, a pose, os amassados, a
  cor 2, os acessórios, o Mecanismo e, no avião, o grupo (CarroBlockEntity.java:96-156). **Não guarda a semente:** o `carro()` refeito
  devolve a semente 0 (CarroBlockEntity.java:214-217).
- **A ficha vai inteira para o cliente:** `getUpdateTag` devolve o `saveWithoutMetadata` (CarroBlockEntity.java:206-207).
- **Ninguém abre:** nem o `BlocoCarro` nem o `ParteDoCarro` sobrescrevem o `use`. O pedaço acha o bloco do meio entre os blocos com
  ficha dos chunks carregados, até 11 blocos (`acharMestre`, ParteDoCarro.java:84); quebrar um pedaço quebra o veículo todo, sem soltar
  nada (ParteDoCarro.java:64-72; 09-os-carros.md:662).
- **Onde a ficha nasce:** só no `Estacionar`, em quatro linhas: o laço dos carros do chunk (Estacionar.java:414; e :424, a peça baixa sem
  célula na coluna do meio) e o `colocar` público (Estacionar.java:738-794, a ficha em :787 e :789), que os trens, o avião, a indústria
  (NaIndustria), as bases e os militares (NaBase, Militares), o lixão da vila e os patinetes usam. O bloco do meio só entra onde está livre
  (ar, planta, entulho) ou num pedaço. Só nasce veículo em chunk novo.
- **O que abre no desenho** (os bits `PORTA_ESQUERDA`, `PORTA_DIREITA`, `TAMPA`, TipoDeCarro.java:978-980; `abertura`, :990): o padrão é
  as duas portas e a tampa. A tampa do hatch e a porta da van sobem, a do sedã levanta, a da caçamba desce, a da ambulância, a do baú, a do
  contêiner e a do carro-forte abrem de lado. A moto só abre o banco (tampa); a bicicleta, a gôndola, a plataforma, o vagão do metrô, a
  empilhadeira, o caça e o reboque, nada; a locomotiva, o vagão fechado (a porta que corre), o jipe, o helicóptero e os autos dos bombeiros,
  as duas portas sem tampa; o blindado, só a rampa de trás (a tampa).
- **As portas no mundo** (09-os-carros.md:257): 4% com a esquerda aberta, 4% a direita, 4% o porta-malas; 4% sem a esquerda, 4% sem a
  direita. Na oficina e na garagem, o porta-malas aberto em 30 a 35%.
- **Quantos:** na rodovia, um a cada ~150 blocos (10% em engarrafamentos de 3 a 8); na rua, um a cada ~75; na avenida, um a cada ~60
  (09-os-carros.md:69-73); a metrópole de raio 460 tinha **394 veículos nas ruas** (09-os-carros.md:1498), contra os 967 guardados da
  metrópole de teste da seção 1.6. Mais os das vagas, dos postos, dos pátios, das bases, dos aeroportos e das quedas.

### 3.2 O avião, o trem e o resto (FATO)

- **O avião** é um conjunto de seções, cada uma um veículo com o bloco do meio e a ficha (o nariz, os tonéis, o tonel da asa, a cauda, a
  deriva, o profundor, as asas, o motor; 13-os-avioes.md:42-48); a colisão são caixas explícitas (não se entra no avião); de perto, as
  poltronas aparecem pelas janelas. Em volta: as peças soltas (a fileira de poltronas, o contêiner de porão, a porta com o escorregador) e
  os miúdos (a mala, a chapa retorcida).
- **O trem:** a locomotiva e os vagões no trilho, os trens parados do metrô; os contêineres de veículo (CARGA) na plataforma e na garra;
  as pilhas do pátio são outra coisa, blocos das Ruínas (2.4).
- **A carreta de bagagem** leva as malas como partes do modelo (os montes `malas_frente`, `malas_meio`, `malas_tras`, em 25% delas).

### 3.3 Onde um porta-malas, um porta-luvas, uma caçamba ou um bagageiro guardaria (PROPOSTA)

O plano do M4b na memória [[plano-antigo-em-espera]]: "o botão direito abre o porta-malas (por trás) ou a porta (pelo lado) e mostra o que
tem dentro; uns já saqueados, vazios; o loot é o provisório do jogo, como o do M3d"; a animação de abrir foi para o fim
([[ordem-depois-do-m4a2]]). Na Alpha, sem animação:

| categoria | por trás (o clique na traseira) | pelo lado (o clique na porta) | a tabela (PROPOSTA) |
|---|---|---|---|
| carro de passeio (hatch, sedã, van, picape dupla) | o porta-malas | o porta-luvas e o banco | comida de viagem, às vezes a roupa de couro |
| picape, caminhão aberto, basculante, jipe | a caçamba (o que sobrou da carga) | a cabine | comida, ferramenta gasta (se o dono quiser) |
| viatura, camburão, moto da polícia | o porta-malas | o banco | espada, escudo, cota de malha |
| ambulância, auto-resgate, ambulância de caixa | a porta de trás (o armário: o acessório `van_armario_aberto` existe) | a cabine | comida, mel, leite |
| caminhão-baú, contêiner, vagão fechado | o baú, a porta do contêiner, a porta que corre | a cabine | a mercadoria: muita comida, raramente armadura |
| ônibus | o bagageiro (o rodoviário é proposta da rota nova) | o salão (as bolsas dos passageiros) | comida, roupa de couro |
| moto | o bauleto (25%) ou o baú de entrega (0,7%) | o banco | comida |
| militares (blindado, caminhão de tropa, shelter) | a rampa, a lona, a porta do shelter | a cabine | espadas e armaduras (malha, ferro) |
| avião | o porão nos tonéis | o bagageiro de mão nos tonéis; a cozinha de bordo na cauda; a cabine no nariz | malas com roupa (couro); a cozinha com comida |
| bicicleta, patinete, peças, gôndola, plataforma, máquinas de pátio | nada | nada | — |

---

## 4. Os saqueados (FATO, e a leitura para a Alpha)

| onde | a regra | fonte |
|---|---|---|
| o guardado do prédio | 15% sem tabela (vazio); medido 16% na metrópole | Construcao.java:65, :355; 08-cidades-e-estradas.md:1981 |
| o prédio destruído | perde guardados: chance 0,45 + 0,55 × estado | Arquiteto.java:2545 |
| o móvel da receita | sempre vazio; o ABERTO em 25 a 40% (medido 30%) é o "revirado" | Mobiliar.java:603; 14-a-decoracao.md:395-397 |
| as cenas | a sala saqueada (0,25% dos cômodos de 16+), a farmácia saqueada (5% das farmácias de 12+ do térreo), o mercado saqueado (3% dos salões), a vendinha saqueada (o tombado em 50%), a fileira saqueada do check-in (30% dos saguões), a partida às pressas (1 em 4 bases) | 14-a-decoracao.md:378, :450, :567-573; 16-as-bases-militares.md |
| os arrombados | a caixa militar (forma 3), o cofre, o caixa eletrônico, o guarda-volumes (meio 35%, todo 35%), a torre de perfumes (saqueada 45%), o expositor (revirado 50%), o carro-forte na rodovia (1 em ~140), a bicicleta depenada (35%) | Aeroporto4A.java; CarrosFortes.java; Veiculos3C.java |
| os veículos | o porta-malas aberto 4% (rua) ou 30 a 35% (oficina, garagem), a porta faltando 4% + 4%, a mala aberta 40%, o atendimento de solo saqueado 30% | 09-os-carros.md:257, :971 |

**PROPOSTA (a regra única para a Alpha):** o que está FECHADO pode ter loot; o que está aberto, arrombado, revirado, tombado ou
quebrado está vazio. É a regra que o código já segue no guardado do baú (Guardados.java:105) e no ABERTO; estendida aos móveis da receita e
aos veículos (o porta-malas aberto e o capotado nascem vazios), ela deixa o mundo legível: o jogador aprende que vale abrir o fechado.

---

## 5. O baú bônus e as outras fontes de baú do jogo (FATO)

| fonte | hoje | fonte do fato |
|---|---|---|
| **o baú bônus** (a opção "Baú bônus" na criação do mundo) | desligado por padrão (o codec `orElse(false)`); ligado, o servidor põe a feature `minecraft:bonus_chest` no spawn: um `Blocks.CHEST` com a tabela `chests/spawn_bonus_chest` e até quatro tochas em volta. A tabela dá machado e picareta de madeira ou pedra, maçã, pão, salmão, gravetos, **tábuas e toras de carvalho, abeto, bétula, selva, acácia, carvalho escuro e mangue**. Nenhum mod trata (o grep de "bonus" no projeto: nada) | WorldOptions.java:16; MinecraftServer.java:446-456; BonusChestFeature.java:38-39; `data/minecraft/loot_tables/chests/spawn_bonus_chest.json` do jar |
| o baú do prédio (Construcao) | posto e trocado no mesmo passo; sobra só nos caminhos de falha: a exceção no Mobiliar (avisa e segue, Mobiliar.java:145-147), a região que não deixa escrever (:250), o `setBlock` que falha depois de tirar a ficha (:260, :271: sobra o baú VAZIO), o chunk gerado antes de 16/10/2026 (14-a-decoracao.md:1276) ou um jogo sem o mod decoração | seção 1.3 |
| a receita do baú | **craftável** com 8 tábuas mortas (a tag `#minecraft:planks` tem `devilsden_terra:tabuas_mortas`; 1 tronco morto dá 4 tábuas) | `data/minecraft/recipes/chest.json` do jar; terra/.../tags/items/planks.json; terra/.../recipes/tabuas_mortas.json |
| o baú com armadilha, o carrinho com baú, o funil | craftáveis se houver baú (o gancho de armadilha pede barra de ferro e tábua; o carrinho, 5 barras; o funil, 5 barras + o baú); a barra sai de 9 pepitas, que o loot dá | `trapped_chest.json`, `chest_minecart.json`, `hopper.json` do jar |
| o barril | **não craftável hoje**: pede `#minecraft:wooden_slabs`, e não há laje de tábua morta (as lajes das Ruínas são de asfalto, entulho, calçada, telha, concreto); só com a madeira do jogo do baú bônus | `barrel.json` do jar; ruinas/.../tags/items/slabs.json |
| o barco e a jangada com baú | não: o barco pede a tábua de cada madeira do jogo (só pelo baú bônus) | `oak_chest_boat.json` do jar |
| o baú do Ender, a caixa de shulker | não: o olho do Ender pede o pó de blaze (Nether desligado) e a pérola (sem mobs); a concha só no End | [[nether-desligado]], [[sem-mobs-comuns]] |
| as estruturas do jogo (vilas, masmorras, minas, pirâmides, naufrágios, fortalezas) | nenhuma: o mundo só tem os 5 biomas `devilsden_terra`, que não estão nas tags `has_structure` (nenhum mod mexe nas tags de bioma do jogo); a masmorra (`monster_room`) saiu das features; as features do jogo que ficaram são o líquen, os lagos e a fonte de lava e o arbusto morto | terra/.../world_preset/normal.json; a lista fechada das features de cada bioma em gera_terra.py:258-268 (a masmorra fica de fora de propósito, pelo comentário logo acima); os 5 biomas em terra/.../worldgen/biome |
| o End e o Nether | o Nether não acende; sem fortaleza, não há como chegar ao End (as cidades do End teriam baús) | 01-capitulo-1-ambientacao.md:947 |
| os mobs que carregam baú (burro, lhama), o mercador, as trocas | não existem | SemMobsComunsMixin.java |
| o criativo e o `/give` | o baú está na aba do jogo; só com trapaça | — |

---

## 6. A receita do baú: o que tirar implica

**FATO (a receita e o mecanismo):**
- A receita: `{"type":"minecraft:crafting_shaped", "key":{"#":{"tag":"minecraft:planks"}}, "pattern":["###","# #","###"]}`; o livro de
  receitas a destrava quando o inventário tem 10 itens ou mais (`data/minecraft/advancements/recipes/decorations/chest.json`).
- **Tirar sem Java:** um arquivo `data/minecraft/recipes/chest.json` num dos nossos mods, com a chave `fabric:load_conditions` que dá falso.
  A Fabric API 0.92 (a do pack) tira do mapa todo JSON cuja condição falha (JsonDataLoaderMixin.java:58-63, sobre o
  `SimpleJsonResourceReloadListener`), e o jogo só lê o arquivo de cima de cada caminho (SimpleJsonResourceReloadListener.java:37): o
  nosso esconde o do jogo e some. As condições que existem na 0.92: `fabric:not`, `fabric:and`, `fabric:or`, `fabric:all_mods_loaded`,
  `fabric:any_mod_loaded`, as de tag, `fabric:features_enabled` e `fabric:registry_contains` (DefaultResourceConditions.java:43-53; não
  há `fabric:true`). Um falso seguro: `{"condition": "fabric:not", "value": {"condition": "fabric:any_mod_loaded", "values": ["minecraft"]}}`.
- O prêmio do livro que aponta para a receita que sumiu é ignorado em silêncio (`awardRecipesByKey` só junta as que existem,
  ServerPlayer.java:1091-1098): nada quebra.

**O que muda para o jogador (FATO, deduzido das receitas do jar):**
1. Sem baú, também somem na prática o baú com armadilha, o funil, o carrinho com baú, o barco com baú e a caixa de shulker (todos pedem o
   baú como ingrediente). O funil é o único que ainda seria feito hoje (ferro de pepitas); sem ele, não há automação de itens. Para a Alpha
   ("sobreviver às noites"), nenhum desses faz falta.
2. O jogador continua tendo onde guardar: **todo móvel da decoração solta o próprio item** quando quebrado (as 282 tabelas
   `loot_tables/blocks`), e os 19 guardados, postos à mão, viram o baú dele (27 lugares, abre, guarda o nome; BlocoGuardado.java:40-56).
   Quebrar com coisa dentro derrama o conteúdo, como o barril (BlocoGuardado.java:60-68). Hoje isso já vale.
3. O barril: hoje já não é craftável (seção 5), mas tirar a receita também fecha a porta do baú bônus. O baú com armadilha: tirar junto,
   para não sobrar receita que nunca se completa.
4. Os mundos antigos e o criativo: quem já tem baú fica com ele; o item `minecraft:chest` continua registrado (não se tira bloco do jogo
   do registro sem quebrar o próprio jogo). Tirar da aba do criativo é opcional (o evento de aba da Fabric API).
5. O avanço de receita do baú pode ser escondido com a mesma condição (o `ServerAdvancementManager` também é um
   `SimpleJsonResourceReloadListener`), para o livro não mostrar nada.
6. Nada no nosso código depende da receita (os testes nunca a usam).

**PROPOSTA:** pôr os overrides no mod `terra` (que já reescreve dados do jogo: o `world_preset/normal.json` e as tags), junto do baú bônus
(seção 8, P8). E perguntar ao dono se ele quer uma receita NOSSA no lugar (por exemplo, o gaveteiro ou um caixote de tábua morta), para o
jogador ter um guardado sem precisar quebrar um móvel do mapa.

---

## 7. A trava de coerência (as divergências, para o dono decidir)

1. **"Baús de madeira espalhados pelo mapa" × o código.** O dono: "dentro de alguns baús espalhados pelo mapa, você colocou alguns
   itens [...] Não existem mais esses baús no mapa". O código: desde 16/10/2026, todo baú e todo barril do prédio vira o móvel guardado na
   geração do chunk (seção 1.3), com a tela de 3 fileiras igual à do baú e o som do barril. As explicações possíveis: (a) ele viu o móvel e
   chamou de baú pela tela; (b) ele jogou num mundo de antes de 16/10/2026, ou viu as fotos do M3d (`docs/design/fotos/m3d/`); (c) há um
   caminho de falha que deixa o baú (nunca medido no mundo, seção 1.6). **Pergunta ao dono.** Se for (c), é defeito a caçar com a medida da
   P10.
2. **"Puramente espadas, armadura e comida" × as tabelas de hoje** (seção 1.4): de 6 a 12 itens de cada tabela estão fora disso
   (papel, tocha, balde, ferramenta, poção...). Tirar tudo ou só dar o foco é escolha dele.
3. **"Gaveteiros, estantes, gavetas, bolsas, malas, mochilas" × o que é contêiner:** só o gaveteiro é contêiner hoje; estantes, gavetas,
   mochilas, malas e bolsas não guardam nada (seções 2.2 e 2.3).
4. **O doc × o código, no barril (menor; não é pergunta ao dono, é conserto de doc).** O doc diz "o mercado, a conveniência, o posto, o
   galpão, o estacionamento e os bombeiros guardam também em barris (60%, um em cada 5 deitado)" (08-cidades-e-estradas.md:613-614). O
   código: também o hangar, o armazém, o pátio de carga, o presídio e a oficina (Arquiteto.java:2525-2530), e o deitado é 0,18 de 0,6, ou
   seja, **30% dos barris** (Arquiteto.java:2589-2590). Vale o que roda; o doc se corrige quando a frente do loot mexer no Arquiteto. Na
   Alpha isso pesa pouco: o barril vira o tambor ou o móvel do cômodo.

---

## 8. PROPOSTAS para o plano (nada disto foi feito)

- **P1. As tabelas da Alpha (`lab/gera_loot.py`).** Cada categoria com três sorteios: COMIDA (o grosso), ARMADURA (incomum) e ESPADA
  (rara), com o sabor do lugar: o mercado, a cozinha e o restaurante dão comida; a delegacia, o presídio, o quartel e a base dão espada e
  armadura; o shopping e a casa, a roupa de couro; a farmácia, o mel e as maçãs. Espadas de madeira, pedra e ferro; armaduras de couro,
  malha e ferro, gastas (o `set_damage` que já existe). Manter os proibidos (diamante, ouro, netherite). As categorias novas (por
  ambiente e por veículo) saem do mesmo gerador; o LootTest segue conferindo categoria = arquivo. Mudar as tabelas não mexe em nenhuma
  digital do mundo: o loot é sorteado ao abrir.
- **P2. O loot nos móveis que nascem fechados.** Um ajudante só, chamado nos quatro pontos que põem móvel (Mobiliar.java:603 e :357,
  InterioresDaBase.java:986, InterioresDoMetro.java:235): se o móvel é guardado e está INTEIRO ou GASTO, grava a tabela do ambiente
  com a semente do lugar (o molde do `Construcao.semente`) e os 15% de saqueado; o ABERTO, o TOMBADO e o QUEBRADO ficam vazios. Com chance
  por móvel, para o volume não explodir (seção 9, R1). Isso dá loot às bases, à indústria e ao metrô, que hoje não têm nenhum (o paiol e o
  armário de armas da base: espadas e armaduras). O cofre FECHADO da 4D (1 em 10 cofres, guardado "para o loot overhaul",
  Escritorio4D.java:62) é o lugar pronto do loot raro.
- **P3. Os que o dono citou e não guardam.** Dois caminhos: (a) os móveis grandes (estante de livros, prateleiras, gôndola, freezer,
  balcão, mesa de escritório, armário de provas, câmara fria de gavetas) entram no `GUARDADOS` da Mobilia e viram `BlocoGuardado` (a
  classe sai do `guardado()`, BlocosDaDecoracao.java:43-44); (b) os miúdos (a mala, as bolsas, a caixa de isopor, o estojo, a mochila, o
  objeto perdido, a caixa de papelão) ganham o "vasculhar": o clique solta de 1 a 3 itens no chão uma vez e troca o estado para o aberto
  que já está desenhado (a FORMA 2 da mala e das bolsas; as variantes 6 e 7 da mochila), sem inventário e sem BlockEntity — o aberto é o
  vazio, a mesma regra do resto.
- **P4. O M4b sem animação (os veículos).** O `use` no `BlocoCarro` e no `ParteDoCarro` (o pedaço acha o meio pelo `acharMestre`); o lado
  do clique, no sistema do veículo (o rumo da ficha), escolhe o compartimento (trás: o porta-malas, a caçamba, o baú, a rampa; lado: a
  porta, o porta-luvas); o inventário na `CarroBlockEntity` (ou numa ficha de loot à parte), **fora do `getUpdateTag`** (hoje ele manda a
  gravação inteira, CarroBlockEntity.java:206-207); a tabela e a semente gravadas nas quatro linhas onde a ficha nasce (Estacionar.java:414,
  :424, :787, :789), onde a semente do Carro ainda existe; o veículo de porta-malas aberto ou capotado nasce saqueado; ao abrir o porta-malas, a ficha
  passa a porta aberta 2 e o desenho mostra a tampa aberta (o sinal de "já vasculhado", sem animação; a colisão não depende da porta
  aberta: a `Pegada` não a lê); quebrar o veículo derrama o que tem.
- **P5. O avião por seção:** o porão e o bagageiro nos tonéis (malas: couro, comida), a cozinha de bordo na cauda (comida), a cabine no
  nariz; o carrinho de bordo (o miúdo) com comida pelo "vasculhar".
- **P6. Os trens e os contêineres:** o vagão fechado e o contêiner de veículo pela P4; as pilhas de contêineres das Ruínas ficam fora da
  Alpha (são blocos sem BlockEntity) ou ganham o "vasculhar" na PARTE "porta fechada".
- **P7. A receita:** os overrides `chest.json`, `barrel.json` e `trapped_chest.json` (e o avanço do livro) com a condição falsa, no mod
  terra (seção 6). Opcional: a receita de um guardado nosso no lugar.
- **P8. O baú bônus:** o override `data/minecraft/worldgen/configured_feature/bonus_chest.json` = `{"type": "minecraft:no_op", "config":
  {}}` (a feature vazia existe: Feature.java:58 do jogo), sem Java; vale para qualquer mundo com o mod. A alternativa com Java: o mixin no
  `MinecraftServer` só no mundo Devils Den (o molde do SemMobsComunsMixin, com `DevilsDenTerra.ehMundoDevilsDen`).
- **P9. O baú da Construcao.** Manter o baú como o "marcador" que a decoração lê (é o contrato de hoje e o mais seguro) e pôr a rede de
  segurança no fim do `Mobiliar.construir`: todo `ChestBlock` ou `BarrelBlock` que ainda estiver numa célula de guardado do chunk vira o
  gaveteiro (ou o tambor) com o conteúdo. A alternativa (a Construcao pôr o móvel direto) muda o contrato entre as Ruínas e a decoração e
  pede tornar pública a `Construcao.semente`.
- **P10. A medida antes de entregar.** Um comando do dev (o molde do `/dd baus`) que gera N chunks de metrópole, vila, base e aeroporto e
  conta NO MUNDO: os `ChestBlock` e `BarrelBlock` (meta: 0), os guardados com tabela, os vazios, os veículos com loot; e o `/dd loot` das
  tabelas novas (a comida por guardado). Sem essa contagem, "nenhum baú no mapa" fica sem prova.
- **P11. As interfaces com as outras frentes.** O som: o móvel de metal soa como o barril (GuardadoBlockEntity.java:33, :38) — é da frente
  do som. As criaturas: o fogo e a luz são a fraqueza delas; a tocha (graveto + carvão vegetal do tronco morto), a fogueira (gravetos +
  carvão + 3 troncos) e o forno (rocha destruída) saem da madeira e da pedra do mundo, sem loot (as tags `logs`, `logs_that_burn` e
  `stone_crafting_materials` da terra); a lanterna pede pepitas de ferro, que hoje vêm do loot — se o dono tirar as pepitas das tabelas, a
  lanterna some.

---

## 9. Riscos

- **R1. O volume do loot.** Dar loot a todo móvel fechado e a todo veículo multiplica o loot: numa casa, de 0,5 guardado para até 5 a 8
  móveis; numa metrópole, aos 967 guardados somam-se ~394 veículos de rua e as centenas de móveis. Comida demais apaga o medo da noite;
  de menos, a fome mata antes da criatura (não há animais nem água gerada: a comida é o loot). Pede a chance por móvel e a meta medida.
- **R2. O baú que sobra.** A troca nunca foi medida no mundo; os caminhos de falha deixam o baú (até vazio, se o `setBlock` falha depois
  de tirar a ficha: Mobiliar.java:260, :271). Sem a P10, a promessa "nenhum baú" é de papel.
- **R3. O inventário do veículo.** A ficha vai inteira ao cliente (CarroBlockEntity.java:206-207): os itens iriam junto em todo chunk;
  quebrar um pedaço destrói o veículo "sem soltar nada" (o loot sumiria); a ficha não tem a semente (CarroBlockEntity.java:217); o
  `acharMestre` lê até 9 chunks por clique; o avião tem a célula com dono por seção (o clique pode cair na vizinha).
- **R4. Só os chunks novos.** Nada disso muda o mundo que já existe (móveis, loot, veículos): as fotos e o teste pedem mundo novo.
- **R5. A leitura visual.** Dar loot ao ABERTO, ao arrombado ou ao tombado quebra a regra "o aberto é o vazio" que o dono aprovou nas
  fotos da decoração; trocar a classe de um móvel (P3a) muda o bloco, não o desenho (as digitais das receitas não mudam).
- **R6. A tela que parece baú.** O móvel abre na mesma tela do baú (ChestMenu.threeRows; generic_54). Se o dono enxerga isso como "baú",
  a tela própria é trabalho de cliente a mais.
- **R7. As regras antigas que encostam.** A regra dos minérios (sem diamante, ouro, netherite no loot, pela leitura do agente);
  [[agua-nao-gerada]] (o balde de água raro funciona); [[sem-fogo-nem-lava]] é das cenas geradas, não do loot (o isqueiro e o balde de lava
  do posto não a tocam).
- **R8. Os testes.** O LootTest (categorias = arquivos, proibidos), o GuardadosTest (a passagem do baú) e o BlocosDaDecoracaoTest (os
  arquivos de cada bloco) precisam acompanhar; mudar a Construcao (P9, a alternativa) mexe no contrato entre dois mods.
- **R9. O baú bônus em qualquer mundo.** O override da P8 vale também para um mundo comum com o mod instalado (no pack isso não importa).

---

## 10. Perguntas ao dono (cada uma com o padrão que este agente seguiria)

1. Onde ele viu os baús de madeira: num mundo novo de agora, num mundo antigo ou nas fotos do M3d? (Padrão: tratar como o mundo antigo e
   provar com a P10.)
2. "Puramente espadas, armadura e comida": o resto das tabelas (papel, tocha, balde, ferramenta, pepita, poção) sai de vez ou fica raro?
   (Padrão: sai, menos as pepitas, que fazem a lanterna e a barra de ferro.)
3. Escudo, arco, besta e flechas contam como "armas de defesa"? (Padrão: o escudo sim; arco, besta e flecha não, por "espadas".)
4. Até onde vão as espadas e as armaduras: madeira, pedra, ferro, malha, couro; o diamante e o ouro seguem proibidos? (Padrão: até o ferro,
   sempre gastas.)
5. Os móveis que hoje nascem vazios passam a ter loot? Com que chance, e o prédio destruído com menos? (Padrão: os fechados, 20 a 35%.)
6. As malas, as bolsas e as mochilas: abrir na tela (inventário) ou "vasculhar" (cai o que tem e ela fica aberta)? (Padrão: vasculhar.)
7. Todo veículo tem loot ou uma parte? E o avião por seção (o porão, a cozinha de bordo)? (Padrão: de 30 a 50% dos fechados.)
8. Tirar só o baú ou também o barril e o baú com armadilha? Pôr uma receita nossa no lugar (um gaveteiro de tábua morta)? (Padrão: tirar
   os três, sem receita nova.)
9. As bases militares, a indústria e o metrô (hoje sem loot nenhum) entram na Alpha? (Padrão: sim, pela P2.)
10. O baú bônus: desligar de vez? (Padrão: desligar pelo `no_op`.)

---

## 11. Legenda dos caminhos e fontes

| curto | caminho |
|---|---|
| Arquiteto.java, Construcao.java, Peca.java, Predio.java | `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/` |
| Estrada.java | `mods/ruinas/src/main/java/com/devilsden/ruinas/estrada/Estrada.java` |
| Guardados.java, Mobiliar.java, Mobilia.java, BlocosDaDecoracao.java, Interiores.java, InterioresDaBase.java, InterioresDoMetro.java, Casa3D.java, Aeroporto4A.java, Escritorio4D.java, Ambiente.java, DevilsDenDecoracao.java | `mods/decoracao/src/main/java/com/devilsden/decoracao/` |
| GuardadoBlockEntity.java, BlocoGuardado.java | `mods/decoracao/src/main/java/com/devilsden/decoracao/bloco/` |
| BlocosCarros.java, TipoDeCarro.java, Estacionar.java, Carro.java, DevilsDenCarros.java, CarrosFortes.java, Veiculos3C.java | `mods/carros/src/main/java/com/devilsden/carros/` |
| BlocoCarro.java, CarroBlockEntity.java, ParteDoCarro.java, BlocoMiudo.java | `mods/carros/src/main/java/com/devilsden/carros/bloco/` |
| SemMobsComunsMixin.java | `mods/terra/src/main/java/com/devilsden/terra/mixin/` |
| ComandosLoot.java | `mods/dev/src/main/java/com/devilsden/dev/` (o dev nunca entra no pack) |
| gera_loot.py, gera_terra.py | `lab/` |
| as tabelas | `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/` |
| terra/.../tags, recipes, world_preset | `mods/terra/src/main/resources/data/` (`minecraft/tags/items/planks.json`, `devilsden_terra/recipes/tabuas_mortas.json`, `minecraft/worldgen/world_preset/normal.json`) |
| o jogo 1.20.1 (RandomizableContainerBlockEntity, MinecraftServer, BonusChestFeature, WorldOptions, ServerPlayer, SimpleJsonResourceReloadListener, ChestMenu, MenuScreens, Feature) e a Fabric API 0.92 (JsonDataLoaderMixin, DefaultResourceConditions) | `python lab/fonte_mc.py <Classe>` |
| os JSON do jogo (as receitas, a tabela do baú bônus, a feature `bonus_chest`, o avanço do livro) | o jar comum em `lab/mod-teste/.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-common-*/` |
| os docs | `docs/arquitetura/08-cidades-e-estradas.md` (o loot, as medidas), `09-os-carros.md`, `13-os-avioes.md`, `14-a-decoracao.md`, `16-as-bases-militares.md`; `docs/design/01-capitulo-1-ambientacao.md`, `02-roteiro-capitulo-1.md` (o M3d e o M4b) |
| a memória | [[loot-overhaul-futuro]], [[plano-antigo-em-espera]], [[pedido-alpha-jogavel]], [[sem-minerios-por-enquanto]], [[sem-mobs-comuns]], [[nether-desligado]], [[agua-nao-gerada]] |

Nenhuma página da web foi usada: toda fonte é o código do projeto, o código e os dados do jogo 1.20.1 e da Fabric API 0.92.12 no cache
do Loom, os docs e a memória.
