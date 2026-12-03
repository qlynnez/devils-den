---
title: O loot da Alpha — as tabelas, os ids, o vasculhar comum e o censo dos baús (a frente L0 da Alpha jogável)
atualizado: 02/12/2026
cobre: lab/gera_loot.py (as 68 tabelas, as respostas do dono em uma linha, a conta das faixas, os alvos do LootTest), mod Ruínas (o pacote loot — TabelasDoLoot, Vasculhar —, o anexo vasculhados registrado no DevilsDenRuinas, a tag devilsden_ruinas:vasculhaveis, as tabelas em data/devilsden_ruinas/loot_tables/), mod Terra (as receitas e os avanços do baú fora, o baú bônus no_op), dev (o ComandosLoot: o /dd loot sobre todas as tabelas, o censo, o vasculhar, o chunk e o conferir), os testes LootTest, VasculharTest e SemBauTest e o roteiro alpha-l0; e a frente L3 (as Ruínas guardam: o pacote guardam das Ruínas — CandidatosDasRuinas, RuinasQueGuardam —, os 23 candidatos guarda ou não e por quê, o clique pelo UseBlockCallback, os grupos de vários blocos, o bloco posto pelo jogador marcado, a tag vasculhaveis das Ruínas, o /dd loot ruinas, o CandidatosDasRuinasTest, o GameTestsL3 e o roteiro alpha-l3)
---

# O loot da Alpha (a frente L0, 19/11/2026; as Ruínas guardam, a frente L3, 20/11/2026)

O pedido do dono está em [[../design/03-alpha-jogavel]]: "eu quero remover todo o baú de madeira padrão do Minecraft do jogo. Não existem
mais esses baús no mapa" e "A gente vai puramente trabalhar com espadas, armadura e comida". A L0 é o tronco: as tabelas, os ids, o
vasculhar comum, o fim das receitas e do baú bônus, o censo. Os móveis (a L1), os veículos (a L2) e os blocos das Ruínas (a L3) gravam os
ids desta página. A lista executável, com as faixas, é a `docs/design/estudos/alpha-jogavel/lista-l0.md`; o plano, a 2.2 do
`docs/design/estudos/alpha-jogavel/plano.md`. Tudo além das palavras do dono é **PROPOSTA do agente**.

## Como funciona

### As tabelas (`lab/gera_loot.py`)

- **Uma fonte só:** o `lab/gera_loot.py` escreve as 68 tabelas em `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/`
  (apaga a pasta e escreve de novo) e os alvos do teste em `mods/ruinas/src/test/resources/loot-alvos.json`. Ninguém edita o JSON à mão.
- **Os itens da Alpha:** a comida do jogo, as espadas de madeira, de pedra e de ferro, as armaduras de couro, de malha e de ferro e o escudo.
  O balde de água e as sementes, raros, só nas tabelas de comida (a única água do jogo: [[agua-nao-gerada]]). A carne podre e a batata
  venenosa, raras. O papel, o barbante, a lã, a vela, a tocha, a pederneira e as pepitas saíram.
- **As respostas do dono em uma linha cada:** o `RESPOSTAS` do gerador (Q10 o balde e as sementes, Q29 a espada de fogo, Q33 a miudeza, Q34
  o arco e a besta, Q35 o diamante). Cada uma está no padrão do plano; trocar é trocar a linha e rodar o gerador: as tabelas mudam e o
  `LootTest` lê a resposta nos alvos (o que cada "não" libera está no `LIBERADOS`).
- **Sempre gasto:** espada, armadura e escudo com o `set_damage` de 0,15 a 0,65 da durabilidade que sobra (~200 anos).
- **O encanto só com a lista:** o `set_enchantments` (Afiação, Proteção, Inquebrável de 1 a 2) em 10% das peças de ferro do T4 e do cofre;
  o Aspecto Flamejante I em 2% das espadas de ferro de T3, de T4 e do cofre fechado (os móveis e os veículos desses lugares). Nunca o
  `enchant_randomly`: sem a lista ele sorteia a Maldição do Vínculo e o Remendo (o `EnchantRandomlyFunction` do jogo, as linhas 47 a 67).
- **O couro de 200 anos:** cada peça de couro sorteia uma de 7 cores desbotadas (a natural e 6 pelo `set_nbt`).
- **O peso inteiro:** o JSON pede peso inteiro; o gerador multiplica o peso decimal por 100 (a fração do fogo e do encanto).

### Os ids (`TabelasDoLoot`, nas Ruínas)

| família | os ids (`devilsden_ruinas:`) | quem grava | menor |
|---|---|---|---|
| os 14 de hoje | `chests/<categoria>` (casa, obra, entulho, escritorio, mercado, posto, escola, shopping, igreja, galpao, farmacia, bombeiros, delegacia, presidio) | a `Construcao` (o mesmo id de antes) | 5 |
| o papel × o nível | `chests/<papel>_<nivel>`: COMIDA, ROUPA, ARMA, GERAL, REMEDIO × T0 a T4 | a L1 | 5 |
| o cofre fechado | `chests/cofre_fechado` | a L1 | 5 |
| o vasculhar | `vasculhar/<papel>`, `vasculhar/lixo`, `vasculhar/entulho` | quem chama o `Vasculhar` | 3 |
| os veículos | `veiculos/<nome>` (cabine, portamalas, cacamba, bagageiro, cozinha_de_bordo, viatura, carro_forte, ambulancia, bombeiro, militar, bauleto, entrega) | a L2 | 5 |
| a carga | `carga/mercadoria` (e as sub-tabelas `carga/so_*`) | a L2 e a L3 | 9 |

- **Os 14 de hoje viraram a mistura:** cada um é uma entrada `minecraft:loot_table` por papel do lugar (a casa: comida 40, geral 30, roupa
  22, remédio 5, arma 3), sempre no nível dele (`TabelasDoLoot.nivel`). Os guardados que a `Construcao` grava dão o loot da Alpha sozinhos;
  a L1 troca o id pelo do papel do móvel.
- **O menor** é o menor contêiner que recebe a tabela sem perder pilha: o jogo joga fora o que não cabe, com o aviso "Tried to over-fill a
  container" (o `LootTable.fill` do jogo, as linhas 141 a 145). Todo guardado e todo veículo dá no máximo 5 pilhas; o vasculhar, 3; a carga, 9.
- **O vazio do móvel inteiro é de quem põe** (a chance por móvel, por veículo, por bloco: a Q37). A tabela é o que se acha quando há algo.
- **A tabela que falta vira o vazio sem erro no jogo**: por isso ninguém escreve um id à mão, e o `LootTest` confere a lista contra os arquivos.

### O vasculhar comum (`Vasculhar`, nas Ruínas)

- O clique num bloco que guarda sem ser contêiner chama `Vasculhar.usar(level, pos, jogador, hit, tabela, chance, formaAberta)` no `use`.
- No servidor: se o lugar não foi vasculhado, decide pela `chance` se há algo, sorteia a tabela (a semente do mundo e da posição, com o
  `SAL_DO_VASCULHAR`; o "há algo" com o `SAL_DA_CHANCE_DO_VASCULHAR`), solta até 3 pilhas pela face clicada e marca: passa à `formaAberta`
  ou grava a posição no anexo do chunk `devilsden_ruinas:vasculhados` (a Fabric API de anexos, experimental na 0.92.12), **com o
  `setUnsaved(true)`**: o anexo sozinho não marca o chunk para salvar, e a marca sumiria.
- O anexo é registrado no `onInitialize` das Ruínas: o anexo de tipo desconhecido é jogado fora quando o chunk é lido do disco.
- **O posto à mão nasce "já revirado"** (a ressalva da L3, 20/11/2026): o `Vasculhar.registrar()` liga um `UseBlockCallback` que, quando o
  item na mão é de um bloco da tag `devilsden_ruinas:vasculhaveis`, marca no anexo o lugar onde o jogo vai pôr o bloco (o mesmo
  `BlockPlaceContext` do `BlockItem.place`), ANTES de pôr; o `vasculhar` olha a marca do anexo primeiro, para qualquer bloco, inclusive os
  que se vasculham pela forma. Sem isto, quebrar e pôr de novo daria o loot outra vez, sem fim. A marca sem sorteio é o
  `Vasculhar.marcarComoVasculhado`. A prova é o `GameTestsL0` (no trem).
- O aviso na barra, na língua do jogador: as chaves `Vasculhar.MENSAGEM_NADA` (`devilsden_ruinas.vasculhar.nada`: "Nada de útil." /
  "Nothing useful.") e `MENSAGEM_JA_REVIRADO` (`devilsden_ruinas.vasculhar.ja_revirado`: "Já foi revirado." / "Already searched."), no
  `pt_br.json` e no `en_us.json` das Ruínas, escritas pelo `lab/gera_loot.py` (o `MENSAGENS`; os textos são PROPOSTA). ⛑ 21/11/2026 (a
  revisão independente): eram fixas em português (o `Component.literal`); o `VasculharTest.asMensagensTemAChaveNasDuasLinguas` confere que
  o `Vasculhar` não tem texto fixo e que toda chave `devilsden_ruinas.*` do código existe nas duas línguas. A L3 usa as mesmas constantes no
  `RuinasQueGuardam`. O `vasculhar` sem o aviso devolve o `Resultado`.
- Os blocos que vasculham entram na tag `devilsden_ruinas:vasculhaveis` (o `Vasculhar.vasculhaveis()`, preguiçosa: a classe não toca registro nenhum ao carregar; cada mod no próprio
  `data/devilsden_ruinas/tags/blocks/`): o censo os conta, e o posto à mão nasce marcado. Na L0 a tag está vazia (a L1 e a L3 a enchem).
- **As tabelas da L0 moram só nas pastas dela** (`chests`, `vasculhar`, `veiculos`, `carga`: a `TabelasDoLoot.PASTAS` e o `PASTAS_DA_L0` do
  gerador). A `blocks/` (o drop dos blocos das Ruínas) é dos geradores de cada frente: ⛑ 20/11/2026, o 1º gerador da L0 apagava a
  `loot_tables` inteira e levou as 244 tabelas de drop (a L3 achou); o gerador confere agora que as pastas dos outros ficam iguais, e o
  `LootTest.asTabelasDosBlocosDasRuinasNaoSomem` trava a volta: todo bloco registrado nas Ruínas (o `registrar("id")`, o
  `registrarSemItem("id")` e, desde a revisão de 21/11/2026, o `Registry.register` direto com o id literal, como a `peca_da_cancela`) tem a
  tabela, salvo os 7 sem tabela de propósito (o `noLootTable` ou sem item; a `peca_da_cancela` é a 7ª: sem item, só o desenho da cancela a
  usa).

### Nenhum baú do jogo (a Terra)

- As receitas do baú, do barril e do baú com armadilha e os avanços do livro delas (`data/minecraft/recipes/` e
  `data/minecraft/advancements/recipes/`) com o `fabric:load_conditions` sempre falso (o `fabric:not` do `fabric:any_mod_loaded` de
  "minecraft"): a Fabric API tira o arquivo antes de o jogo ler, e o nosso esconde o do jogo. Sem receita nova no lugar.
- O baú bônus: `data/minecraft/worldgen/configured_feature/bonus_chest.json` é o `minecraft:no_op`. O roteiro cria o mundo com o baú bônus
  desligado: a prova é o `SemBauTest`, sobre o JSON.
- Os baús que a `Construcao` ainda põe como marcador viram móvel no `Mobiliar`; a rede de segurança para os que sobram é da L1.

### O censo e as medidas (o dev)

- `/dd loot TABELA VEZES NOME`: "todas" sorteia as 68; o loot.json traz, por tabela, os pontos de comida por guardado, a chance de arma, de
  armadura e de escudo, o máximo de pilhas contra o menor e o fogo nas espadas de ferro.
- `/dd loot censo RAIO NOME`: o MUNDO, chunk a chunk (gera o que faltar, até 40 ms por tique): os baús, os baús com armadilha e os barris do
  jogo (com o lugar e a tabela de cada um em `censo_baus.csv`), os guardados por tipo de ficha (com tabela e sem), os veículos (com tabela
  e sem: a etiqueta `LootTable` em qualquer profundidade da ficha, o contrato com a L2), os vasculháveis (os blocos da tag) e as POSIÇÕES vasculhadas (⛑ 21/11/2026, o N31: as marcas do anexo, não os lugares: um grupo
  vasculhado das Ruínas marca todas as posições dele, a banca de jornal 12, a caçamba 6, a porta do contêiner 4, o guichê 2; a coluna
  `posicoes_vasculhadas`; o `GameTestsL0.oCensoContaAsPosicoesVasculhadas` prova); `censo.csv`, um
  chunk por linha.
  ⛑ 21/11/2026 (a revisão independente): o censo de antes contava pelo `getBlockEntities()`, que só tem as fichas já criadas; a ficha que a
  geração deixa PENDENTE (o chunk carregado sem tique, fora da distância de visão + 1: ~295 dos 1.024 chunks da amostra de raio 256) não
  aparecia. Agora a `ContagemDoCenso` (o dev) acha os baús, os baús com armadilha e os barris pela VARREDURA das seções (o estado do bloco:
  até o baú sem ficha) e os guardados e os veículos por TODAS as fichas, criadas e pendentes (`getBlockEntitiesPos` com o `getBlockEntity`,
  que promove a pendente, como o salvar). A prova é o `GameTestsL0.oCensoVeAFichaPendenteEOBauSemFicha` (no trem). **Os "sem tabela" das
  medidas de antes desta data são um piso** (a ficha pendente sem tabela não entrava).
- `/dd loot vasculhar CHANCE TABELA`, `/dd loot chunk 1 X` e `/dd loot conferir 1 NOME`: o vasculhar do bloco que se olha, o chunk dele
  carregado ou não, e as receitas e o baú bônus no jogo rodando.
- Os quatro passam pelo registro de hoje do `/dd loot` (a palavra e o número dele): o registro do dev é da reserva.

## Os móveis fechados e a rede de segurança (a L1, o pacote 1, 20/11/2026)

A lista é a `docs/design/estudos/alpha-jogavel/lista-l1p1.md`; o como funciona, na decoração, é a seção "O loot nos guardados fechados e
a rede de segurança" do `docs/arquitetura/14-a-decoracao.md`. Tudo é PROPOSTA do agente, aceita pelo integrador em 20/11/2026.
- **Quem grava o papel × o nível e o cofre:** o `LootNosMoveis` da decoração, nos 4 pontos que põem móvel (o `Mobiliar.por` dos
  prédios, o `Mobiliar.industria`, o `InterioresDaBase.construir`, o `InterioresDoMetro.construir`) e na barricada da 3I. Os ids, só pela
  `TabelasDoLoot.doMovel` e a `TabelasDoLoot.COFRE_FECHADO`; o nível do prédio, pela `TabelasDoLoot.nivel(categoria)` (o tipo sem
  categoria, T1); a base T4; a indústria e o metrô T1; a barricada T0.
- **O vazio do móvel inteiro** (a Q37), para tudo o que o `LootNosMoveis` grava (os prédios, a base, a indústria, o metrô e a barricada):
  0,20 + 0,15 × o estado do lugar (35% no inteiro, 20% no destruído); 15% nos saqueados (as cenas, a vendinha, o paiol arrombado, a partida
  às pressas); 60% no paiol lacrado; 25% no metrô; 20% na barricada; o cofre fechado 80%; o aberto, o tombado, o quebrado e a variante
  desenhada aberta ou arrombada, sempre vazios. No paiol, todo guardado é ARMA.
- **A troca:** os 14 de hoje que a `Construcao` grava viram o papel do móvel no mesmo nível (`TabelasDoLoot.nivel(ResourceLocation)`), com a
  mesma semente: as misturas dos 14 só ficam onde o móvel não tem ficha (nenhum, hoje).
- ⚑ **A troca fica FORA da faixa da Q37** (a revisão independente da Alpha, 21/11/2026; os céticos confirmaram): o guardado que nasce no
  lugar do baú do desenho fica com a chance da `Construcao`, **~85%** (só os 15% do `Construcao.SAQUEADO`, nas Ruínas, nascem sem tabela),
  no prédio inteiro e no destruído, e também no cômodo saqueado: o `trocarTabela` só troca o id, e a linha da Q37
  (`LootNosMoveis.CHANCE_NO_*`) não o alcança. São **~47% dos guardados com loot de uma metrópole** (462 de 989 na metrópole medida, raio
  256). O prédio destruído tem menos só pela quantidade de baús (o `Arquiteto.guardar` mantém cada um com 0,45 + 0,55 × o estado), não por
  móvel. Pôr a troca na faixa (o `planejar` com o lugar do prédio na troca; a `Construcao` não muda) levaria os guardados com loot da
  metrópole de **989 para ~650 a 700** (os ~540 da troca passam de 85% para ~25 a 30%). Hoje o código fica como está: a pergunta é do dono
  (o integrador a leva), porque mexe no equilíbrio antes das noites dele.
- **A rede de segurança** (o fim do `Mobiliar` de cada chunk): o baú, o baú com armadilha e o barril que sobrarem viram o gaveteiro e o
  tambor, com a gravação inteira; o log diz onde e por quê.
- **Os sais:** `0xA1FA_1101` a `0xA1FA_1105` (a faixa do pacote 1: `0xA1FA_1100` a `117F`; o pacote 2, `1180` a `11FF`).
## Os móveis da decoração que guardam, vasculham e marcam o renascer (a L1, o pacote 2, 20/11/2026)

- ⛑ **21/11/2026, o de dois blocos posto à mão** (o conserto da revisão independente da Alpha): o gancho do "posto à mão" marca o lugar
  clicado, que no móvel de dois blocos é o dos PÉS, e o vasculhar da decoração sorteia e marca na CABECEIRA. O `BlocoMovelDuplo.setPlacedBy`
  marca agora também a cabeceira do vasculhável (a esteira de raio-x, o único de dois blocos que vasculha); o conserto fica na decoração,
  que conhece o de dois blocos (as Ruínas não). A prova: o `GameTestsL1.aEsteiraPostaAMaoNasceReviradaNaCabeceira`, que reprovava antes.
- **Quem guarda, e como** (a lista: `docs/design/estudos/alpha-jogavel/lista-l1p2.md`; o código: o `GuardaDaMobilia` da decoração; a
  arquitetura: a seção "Os móveis que guardam" do doc 14 da decoração): 23 GUARDADOS (a tela, com o tamanho pelo móvel: 5, 9, 18 ou 27; o
  loot `chests/<papel>_<nivel>` gravado pelo pacote 1), 75 VASCULHAM (`vasculhar/<papel>` ou `vasculhar/lixo`, pelo `Vasculhar.usar`, com
  25% por lugar: a Q37), 7 CAMAS (o renascer forçado ao lado; nunca dorme) e o resto NADA.
- **O vazio pelo desenho** (o aberto é o vazio): o aberto, o tombado, o quebrado e as variantes desenhadas vazias não têm loot, no
  vasculhar ("Já foi revirado.") e no guardado (o pacote 1 não grava a tabela): o `GuardaDaMobilia.vazioPeloDesenho`.
- **A conta por lugar revirado** (os alvos desta página × 0,25): a comida ~2,8 pontos; o remédio ~1,8; o geral ~0,9; a roupa ~0,3 e 11% de
  armadura; o lixo ~0,4. Os vasculháveis da decoração são numerosos (a gôndola, a carteira, a mesa de escritório): a medida no jogo diz.
- **As ferramentas:** `/dd loot moveis perto MOVEL RAIO`, `abrir [X Y Z]`, `usar`, `onde` e `contar RAIO NOME` (o devilsden_dev, a família
  dev-l1); o roteiro `alpha-l1p2`.

### Os veículos (a L2, o pacote 1: o clique e o contêiner; 20/11/2026)

O dono: "qualquer tipo de veículo pode ter loot dentro dele" (`docs/design/03-alpha-jogavel.md:74`). A lista executável, com a tabela
por tipo, os cortes e as razões de quem fica fora, é a `docs/design/estudos/alpha-jogavel/lista-l2.md`; o como funciona do Carros, a
seção "O loot nos veículos" do doc 09. Tudo além das palavras do dono é **PROPOSTA do agente**.

- **Quem grava:** as 4 linhas do `Estacionar` onde a ficha do veículo nasce, pelo `CarroBlockEntity.planejarLoot` (o `PlanoDoLoot` do
  Carros): por compartimento, um id da `TabelasDoLoot` e a semente, na chave `LootTable` e na `LootTableSeed` da etiqueta `loot` da ficha
  (o censo conta a ficha "com tabela" por elas), ou o vazio. O veículo de antes da L2 planeja na primeira abertura, pela mesma conta.
- **O vazio do compartimento é da L2** (a Q37): a chance de ter loot vai de 15 a 45% pelo tipo; a tampa já aberta na geração deixa o
  compartimento dela vazio ("o aberto é o vazio"), e só ele; uma porta aberta ou faltando (a 0 ou a 1) tira 30 pontos de todos (nunca
  abaixo de 1/5); o destroço sem as rodas fica com no máximo 7%. ⛑ 21/11/2026 (a revisão independente da Alpha): o código tirava os 30
  pontos também com a tampa aberta; agora segue a lista-l2.md. O título de cada tela vai traduzido: a chave
  `devilsden_carros.compartimento.<o título sem acento>` no `en_us.json` e no `pt_br.json` do Carros (o inglês é PROPOSTA).
- **A tabela por categoria (o pacote 1):**

  | categoria | por trás | pela frente e pelo lado |
  |---|---|---|
  | o carro (o hatch, o sedã, a van, a picape, a picape dupla) | `veiculos/portamalas` (9; a van, 18) ou `veiculos/cacamba` (9) | `veiculos/cabine` (5) |
  | os de serviço (a viatura, a ambulância, o bombeiro; o camburão) | `veiculos/viatura`, `veiculos/ambulancia`, `veiculos/bombeiro` (9) | `veiculos/cabine` (5) |
  | o ônibus | o salão de qualquer lado: `veiculos/bagageiro` (18) | — |
  | os caminhões | o baú e a carga dos caixotes: `carga/mercadoria` (27); a caçamba: `veiculos/cacamba` (9); o tanque, nada | `veiculos/cabine` (5) |
  | a moto | o bauleto (`veiculos/bauleto`) ou o baú de entrega (`veiculos/entrega`), 5 | o banco: `veiculos/cabine` (5) |
  | os militares | a lona, a rampa, o shelter: `veiculos/militar` (18); o jipe e o helicóptero, a cabine de qualquer lado (9) | `veiculos/militar` (5) |
  | fora | a bicicleta, o caça, o reboque (sem um dentro) | — |

- **O sorteio na abertura:** o `LootTable.fill` do jogo, com o contexto CHEST, a origem no ponto clicado e o jogador (a sorte, o
  `THIS_ENTITY`), uma vez só; depois, os itens na ficha. Nenhuma tabela passa da tela (o "menor": 5 nos veículos, 9 na carga).
- **Os comandos:** `/dd loot veiculos` (o `ComandosLootVeiculos` do dev: a vitrine, o provar, o abrir, a tela, o quebrar e o medir).
- **O pacote 2** (20/11/2026; a tabela por tipo, com a razão de cada um que fica fora, na lista-l2.md, a seção 3): **79 dos 142 tipos
  guardam**; os 63 fora não têm um dentro (as asas, a deriva, o profundor e o motor dos aviões, as 27 peças soltas, o tanque, a gôndola, a
  plataforma, a bicicleta, o caça, o reboque, a empilhadeira, o patinete, o gerador, a carroça e a bicicleta infantil).

  | categoria | os compartimentos | as tabelas (lugares) |
  |---|---|---|
  | o avião, por seção (os jatos pela altura do clique: o porão embaixo do piso) | o nariz: a cabine e o porão da frente; os tonéis: o bagageiro de mão e o porão; o tonel da asa: o bagageiro; a cauda: a cozinha de bordo e o porão de trás; o turbo-hélice sem porão; a cabine do teco-teco e a do bimotor | `veiculos/cabine` (5), `veiculos/bagageiro` (18; o porão 27, o da frente 18), `veiculos/cozinha_de_bordo` (9) |
  | os trens | a cabine da locomotiva; a carga do vagão fechado; o salão do vagão do metrô | `veiculos/cabine` (5), `carga/mercadoria` (27), `veiculos/bagageiro` (18) |
  | os contêineres de veículo | a carga, pela porta de trás (a tampa) | `carga/mercadoria` (27) |
  | as máquinas (27 das 32) | o cofre e a cabine do carro-forte; o compactador do caminhão de lixo; os armários dos bombeiros e da ambulância de caixa; o salão do articulado; a cabine das outras; o que o acessório põe (as malas, as caixas, o contêiner, o pallet, o bauleto, os alforjes, a caixa de entrega) | `veiculos/carro_forte` (9), `veiculos/viatura` (5), `vasculhar/lixo` (9), `veiculos/bombeiro` e `veiculos/ambulancia` (9), `veiculos/bagageiro`, `carga/mercadoria`, `veiculos/entrega`, `veiculos/cabine` |
  | as peças que guardam | o contêiner de porão solto, as duas metades do carro partido, o shelter apeado | `veiculos/bagageiro` (18), `veiculos/portamalas` (9), `veiculos/cabine` (5), `veiculos/militar` (18) |

- **O aberto é o vazio, também pelo acessório:** o compartimento que o acessório desenha aberto (as folhas abertas, o contêiner aberto, a
  caixa aberta, a lateral rasgada, a porta do xadrez e a do shelter abertas ou arrancadas) nasce com a chance 0; o carro-forte queimado é
  destroço (no máximo 7%).
- **Os miúdos do Carros vasculham** (o `Vasculhar` desta página, pelo `BlocoMiudo.use`): 12 dos 20 guardam (a mala e as malas novas e
  rachadas, a bolsa de viagem: `vasculhar/roupa`; o carrinho de bordo, o enterrado e a caixa de isopor: `vasculhar/comida`; o malote e o
  estojo de violão: `vasculhar/geral`; a bolsa de resgate: `vasculhar/remedio`), de 25 a 45% por lugar; o clique solta até 3 pilhas e passa
  à forma aberta (ou marca no anexo: a mala de bordo, o carrinho enterrado); a forma aberta, murcha ou estourada é o vazio pelo desenho. Os
  12 entram na tag `devilsden_ruinas:vasculhaveis` (o arquivo do Carros).
- **Os comandos do pacote 2:** `/dd loot veiculos vitrine2`, `provar2`, `aviao` e `miudos` (o `LootVeiculosPacote2` do dev).

## As provas

- O `LootTest` (as Ruínas): todo id da `TabelasDoLoot` tem o arquivo e nenhum arquivo sobra; as 14 categorias do `Arquiteto` com o mesmo id;
  as misturas chamam o nível do lugar; só os itens da Alpha (e o que as respostas liberam); sempre gasto; o encanto só com a lista; o fogo
  de 1 a 3% das espadas de ferro de T3, de T4 e do cofre, e 0 no resto; as pilhas contra o menor; os pontos de comida e as chances de arma
  e de armadura em ± 20% do alvo, pela conta exata dos pesos.
- O `VasculharTest`: a marca grava com o chunk e volta igual (o caminho do `ChunkSerializer` pela Fabric API); o sorteio é do lugar; a
  chance vale na média de 20.000 lugares.
- O `SemBauTest` (a Terra): o baú bônus é o `no_op`; as 3 receitas e os 3 avanços com a condição falsa.
- A L1, o pacote 2: o `GuardaDaMobiliaTest` (a decoração: a lista, os tamanhos com tela, o vazio, a forma aberta, a tag, as tabelas desta página) e o `GameTestsL1` (no trem: a tela de cada tamanho e os sons, o vasculhar, a cama e o renascer).
- A rodada `alpha-l0` (o mundo `teste_alpha_l0`, a semente 20261003): o conferir, as 68 tabelas sorteadas 2.000 vezes, o vasculhar que
  sobrevive ao chunk descarregar e voltar, e o censo de uma metrópole e de uma vila. Os números estão no fim desta página.

## O que foi medido

**19/11/2026, a rodada `alpha-l0`** (o mundo `teste_alpha_l0`, a semente 20261003, "criando o mundo" no log; o worktree da L0):

- **O conferir no jogo rodando:** as receitas do baú, do barril e do baú com armadilha fora; os 3 avanços fora; o baú bônus é o `no_op`.
- **As 68 tabelas sorteadas pelo jogo, 2.000 vezes cada** (o JSON da 1.20.1 carregou: nenhuma tabela vazia, nenhum "over-fill" no log): os
  pontos de comida, a chance de arma e a de armadura batem com a conta exata do gerador (o maior desvio da comida, 9%, no galpão, o ruído
  de 2.000 sorteios; as chances, até 2 pontos); nenhuma tabela passou do menor contêiner; o fogo em 114 das 4.815 espadas de ferro de T3, de
  T4 e do cofre (2,4%; a conta: 2%).
- **O vasculhar sobrevive ao chunk:** o 1º clique ACHOU, o 2º JA_VASCULHADO; a 5.000 blocos, o chunk ficou "descarregado"; de volta,
  "carregado" e JA_VASCULHADO, com a marca no anexo (1). O `VasculharTest` prova o mesmo caminho sem o jogo.
- **O censo do MUNDO:** o centro da metrópole em (-2720, -4573), raio 256 (1.024 chunks, 25 s): **0 baús do jogo, 0 com armadilha, 0
  barris**; 2.821 guardados da decoração (462 com tabela, 2.359 sem: os dos `Interiores` nascem vazios até a L1); 288 veículos (nenhum com
  tabela até a L2); 1 posição vasculhada (o lugar da prova). Uma vila em (-1760, -5472), raio 128 (256 chunks): **0 baús, 0 barris**; 254 guardados
  (59 com tabela); 46 veículos. A troca do `Mobiliar` de hoje não deixou baú nenhum nas duas amostras; a rede de segurança é da L1.
  ⛑ 21/11/2026: este censo é o de antes (as fichas criadas; os "sem tabela", um piso). O **"0 baús" tem duas provas**: o censo e o save (o
  `lab/conta_loot_moveis.py` da L1 lê as regiões, e o salvar promove toda ficha pendente: 0 baús nas 4 amostras da L1, abaixo).
- **0 baús no mundo Devils Den** (o preset `minecraft:normal`, que a Terra troca). **Os outros tipos de mundo da tela de criar mundo**
  (Superplano, Biomas grandes, Amplificado, Bioma único) **são o Minecraft comum**: o gerador e as estruturas do jogo, com os baús, os
  carrinhos com baú, a água, os minérios, os mobs e o Nether (o pack trata "outro mundo" como o jogo comum desde 03/10/2026, o
  `SemMobsComunsMixin`). Esconder esses tipos da tela é uma pergunta ao dono (a revisão independente de 21/11/2026); o código não muda.

**20/11/2026, a L1, o pacote 1** (o ramo `alpha-l1p1`, com o merge do pacote 2):

- **O `LootNosMoveisTest`** (a amostra sem o jogo: 1.114 prédios de 24 tipos com a troca dos baús, 120 bases, 144 obras da indústria, o
  metrô de mentira): os 25 papel × nível com móvel com a tabela (os menores: o `cofre_fechado` 1, o `remedio_t3` 6, o `arma_t0` 6, o
  `comida_t2` 16); 12.474 guardados fechados e 6.120 vazios pelo desenho, nenhum vazio com tabela; a chance medida contra a conta: os
  prédios 27,2% (29,5%), a base 27,0% (27,5%), a indústria 28,7% (29,6%); a troca, 1.424 de 1.681 baús com a tabela (84,7%: fora da faixa
  da Q37, acima); o cofre
  fechado, 79,9%; por casa, a média de 0,74 guardado com a tabela (o máximo 4; 76 de 160 casas sem nenhum); a comida esperada, ~15 pontos
  por prédio da amostra (a conta exata dos pesos, o `loot-alvos.json`).
- **A rodada `alpha-l1p1`** (o mundo `teste_alpha_l1p1`, a semente 20261003, "criando o mundo" no log; o censo da L0 e o
  `lab/conta_loot_moveis.py` no save): **0 baús do jogo** nas 4 amostras; nenhuma linha "a rede trocou" no log (a troca não deixou baú).
  A metrópole, raio 256 (1.024 chunks): 989 guardados com a tabela (a L0, antes da L1: 462); por tabela, `geral_t0` 325, `geral_t1` 225,
  `comida_t0` 194, `roupa_t1` 73, `comida_t1` 53, `roupa_t0` 48, `remedio_t0` 34, `remedio_t2` 21, os outros de 1 a 4; os blocos com ficha
  por chunk, a mediana 3, o p99 23, o máximo 29, nenhum acima de 128 (a L0, antes: 2, 21 e 29). A vila (256 chunks): 95 com a tabela, de
  270. Uma base pequena (400 chunks): 10 de 45 (`roupa_t4` 7, `remedio_t4` 1). A indústria (400 chunks): 23 de 107 (`geral_t1` 19,
  `arma_t1` 2).

**20/11/2026, as rodadas `alpha-l1p2` e `alpha-l1p2-b`** (a L1, o pacote 2, com o pacote 1 junto; os mundos `teste_alpha_l1p2` e
`teste_alpha_l1p2_b`, a semente 20261003, "criando o mundo" no log; o worktree da L1-p2):

- **A tela de cada tamanho e de cada papel:** o criado-mudo (5, o funil), o gaveteiro, o armário de remédios e o de cozinha (9, o ejetor),
  a geladeira, o guarda-roupa, o armário de armas e a estante nova (18), o guarda-volumes do terminal (27); dentro, o loot do pacote 1 (o
  pão, o mel e as sementes na geladeira; o capacete e as calças de couro no guarda-roupa; a espada de ferro e o capacete no armário de
  armas; a carne e as maçãs no armário de cozinha; o peito de couro e a maçã no guarda-volumes).
- **O vasculhar no mundo** (o `/dd loot moveis amostra`, 40 lugares que guardam de cada um, perto do centro da metrópole): a gôndola 11
  (28%: a maçã, o pão, a cenoura, o biscoito, a alga, a melancia, a batata, as sementes de trigo e de abóbora, uma batata venenosa); o fogão
  8 (20%); a mesa de baia 7 (18%: o lanche, uma carne podre); a arara de roupas 11 (28%: as botas, o capacete e as calças de couro); a
  prateleira de remédios 5 (13%: o mel); o saco de lixo 3 (8%: a carne podre, a batata venenosa). A conta (25% × o "há algo" da tabela):
  de ~6% (o lixo) a ~24% (a comida); a arara, acima (11 em 40 contra ~6, o ruído de 40).
- **A marca sobrevive ao chunk:** a prateleira de parede revirada seguiu "marcada no anexo" depois de 5.000 blocos e de volta, sem soltar.
- **A cama:** a de solteiro (quebrada) marcou o renascer forçado no bloco livre ao lado; depois do kill, o jogador renasceu ali.
- **O contar do centro da metrópole** (729 chunks carregados, 192 blocos): 3.194 guardados de 18 tipos (1.197 vazios pelo desenho, 743 com
  a tabela), 8.551 vasculháveis de 52 tipos (799 vazios pelo desenho), 636 camas de 7 tipos; as fichas por chunk: a mediana 3, o p99 25, o
  máximo 29, nenhum acima de 128. "Só nas formas vazias": o carro de limpeza, o forno de padaria e a lavadora industrial (1 de cada na
  amostra) e o cofre arrombado (11; o fechado é 1 em 10): amostras pequenas; o `GuardaDaMobiliaTest` garante a variante que guarda em todos.
- **O censo da L0** (raio 128, 256 chunks): 0 baús do jogo, 0 com armadilha, 0 barris; 304 guardados com a tabela, 1.022 sem; 3.823
  vasculháveis.

## As Ruínas guardam (a frente L3, 20/11/2026)

O pedido do dono: "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter loot espalhado ali
dentro" (`docs/design/03-alpha-jogavel.md:74-75`). Nas Ruínas nenhum bloco é contêiner; a L3 decide, um por um, os 23 que guardariam (o
levantamento, `levantamento-loot.md` 2.4): **guarda** se teoricamente guarda um item, **não guarda** só pela razão do desenho. A lista
executável, com o onde e o porquê de cada forma, é a `docs/design/estudos/alpha-jogavel/lista-l3.md`. Tudo além das palavras do dono é
**PROPOSTA do agente** (as chances, as formas, os grupos); o número medido no jogo vale.

### Os 23 candidatos

| id (`devilsden_ruinas:`) | guarda? | a forma que guarda: a tabela, a chance | depois |
|---|---|---|---|
| `conteiner` | sim | a PORTA (a fechada, 2 × 2 por contêiner): `carga/mercadoria`, 10% | as 4 à ABERTA, e a marca |
| `caixa_militar` | sim | a forma 0 (a fechada): `vasculhar/arma`, 35% | a 1 (aberta com a palha) |
| `cunhetes_vazios` | não | o nome e o desenho dizem vazias | — |
| `equipamento_de_soldado` | sim | a mochila (0, 1): arma, 20%; o saco de lona (2): roupa, 25%; o capacete (3 a 5) não | a marca |
| `galoes` | não | líquido | — |
| `gavetas_do_cofre` | sim | as portinhas fechadas da textura: geral, 8% por bloco | a marca |
| `porta_do_cofre` | não | é a porta (aberta a 90°); o de dentro são as gavetas | — |
| `caixa_eletronico` | não | o cofre vazio desenhado (aberto ou arrancado) | — |
| `porta_objetos` | sim | o fechado (0): geral, 25% | o 1 (aberto) |
| `gaiola_de_botijoes` | não | o conteúdo são os botijões desenhados | — |
| `lixeira_suspensa`, `lixeira_de_grade`, `lixeira_com_tampa` | sim | a CHEIA (a sacola dentro): `vasculhar/lixo`, 60% | CHEIA falsa (a sacola sai) |
| `cacamba_de_lixo` | sim | a inteira e a gasta: lixo, 60%; a tombada e a sem tampa não (o dentro escuro e vazio) | a marca |
| `cacamba_de_entulho` | sim | a cheia, a metade, a tombada e a furada: `vasculhar/entulho`, 50% por caçamba; a vazia não | a marca |
| `tambor`, `contentor_ibc`, `bombona`, `latao_de_leite` | não | líquido; o IBC, a bombona e o latão "vazios" no desenho | — |
| `banca_de_jornal` | sim | a fechada: geral, 40%; a queimada: geral, 10%; a aberta, a arrombada e a armação não | a fechada: as 12 à ABERTA, e a marca; a queimada: a marca |
| `banca_da_feira` | sim | a seca (30%) e a da balança (20%): comida; a podre (40%), a tombada e a do chão (30%): lixo; a vazia não | a seca à VAZIA; as outras, a marca |
| `maquina_de_bilhetes` | não | o bilhete e a moeda (fora do loot da Alpha); a arrombada mostra o cofre vazio | — |
| `guiche` | sim | o inteiro e o trincado (o de baixo): geral, 10%; sem o vidro não | a marca |

13 guardam, 10 não. A fonte, para o código, é a `CandidatosDasRuinas` (os dados: a propriedade do estado e os valores pelo nome
serializado, a tabela da `TabelasDoLoot`, a chance, o valor da forma aberta).

### Como funciona (o pacote `guardam` das Ruínas)

- **O clique** vem pelo `UseBlockCallback` da Fabric API, registrado no `onInitialize` das Ruínas (a linha ao lado do `Vasculhar.registrar()`),
  na `RuinasQueGuardam`: nenhum `Blocos*.java` muda (os auxiliares de som são da S0). O callback roda antes do `use` do bloco e antes da
  conferência do espectador: aqui ficam fora o espectador, a mão de trás e o agachado com item na mão (como o `use` do jogo).
- **O vasculhar** é o `Vasculhar` da L0, no bloco-chave do lugar: no bloco de um só com a forma aberta, o `Vasculhar` a põe; no grupo, a chave
  fica marcada no anexo e os blocos do grupo que ainda guardam passam à forma aberta.
- **Os grupos (um sorteio só, no bloco-chave):** a porta do contêiner (2 × 2; ⚑ desde a 4ª onda da revisão, 21/11/2026, pela VOTAÇÃO do
  próprio contêiner, o `PortaDoConteiner`; antes, na 3ª onda, por âncoras de uma fatia só do corpo, que o chão cavado, o bloco posto
  encostado e o corpo quebrado do vizinho deslocavam). Dos 4 quadrados 2 × 2 que contêm o bloco clicado, a porta é o único que é INTEIRO (os
  4 blocos a porta FECHADA, virada para o mesmo lado e da mesma cor) e que a votação confirma. Votam a fatia da porta e as do corpo atrás do
  quadrado, até 11 (o contêiner de 12): em cada uma, as 2 linhas votam no lado e as 2 colunas, na altura, pelo trecho seguido de blocos da
  MESMA classe (a mesma frente e a mesma cor, sem a marca do `Vasculhar`; na fatia da porta só a porta fechada, no corpo só o lado). O trecho
  de tamanho par vota a favor (o par do quadrado é um dos pares dele) ou contra; o ímpar não vota. O quadrado passa com 3 votos a mais a
  favor do que contra nas duas direções (a `VANTAGEM`, pela medida abaixo) e com ao menos uma fatia de corpo atrás; nenhum ou dois
  candidatos dão "já revirado". Esse "já revirado" não marca nada: a porta fica fechada e sem marca, e volta a sortear se o estrago em
  volta mudar; enquanto ele fica, os 4 blocos dela dão o mesmo (a votação do quadrado não depende do bloco clicado). Por que aguenta o
  jogador mexendo em volta: o chão cavado debaixo do corpo não conta (o trecho para no último contêiner; o ar não é contêiner); o bloco
  de contêiner posto pelo jogador nasce marcado e nem vota (a porta já revirada, marcada, também fica fora); o corpo quebrado do vizinho só
  mexe nas leituras das fatias onde está (cortado no comprimento inteiro, é o limite de um lado só, abaixo), e uma leitura só erra com os
  DOIS lados do mesmo trecho cortados no meio de um contêiner da mesma classe (no pátio, de 2 fileiras, o lado de uma porta intacta nunca
  erra; na pilha de 3 ou 4 da mesma cor, a atravessada pede 15 blocos ou mais num contêiner de 6, e 27 num de 12). **O limite**, que
  nenhuma regra sem um dado no próprio bloco fecha (e a geração não muda), tem duas formas. DOS DOIS LADOS: se o jogador destrói as colunas
  (ou as linhas) de fora dos vizinhos da mesma cor no comprimento inteiro, a porta inclusive, o que sobra é igual, bloco a bloco, a
  contêineres inteiros deslocados de 1 (o `PortaDoConteinerTest.oLimite...` prova que os dois mundos dão a mesma resposta), e os quadrados
  deslocados sorteiam. DE UM LADO SÓ, e sem precisar da porta (a 4ª reverificação, 21/11/2026): basta tirar a camada de fora do CORPO do
  contêiner da ponta do trecho, no comprimento do corpo (10 blocos no contêiner de 6, 22 no de 12: a camada de cima do corpo do contêiner
  do topo da pilha, ou a coluna de fora do corpo do último da fileira). Em cada fatia do corpo do contêiner da ponta o trecho fica ímpar e
  não vota, sobra a fatia da porta, +2, abaixo da VANTAGEM, e dá "já revirado" toda porta intacta da mesma classe nesse trecho cujo corpo
  fica TODO ao lado do corpo do da ponta, mesmo as que nem encostam no estrago: a pilha inteira da mesma cor (os níveis têm o mesmo
  comprimento e a porta no mesmo plano) e, de lado, o vizinho com a porta no mesmo plano e o comprimento igual ou menor, ou com a porta
  dentro do corpo do da ponta (o de 6 ao lado do de 12 cortado). O alcance é pelas fatias, não pelo comprimento: o vizinho cujo corpo passa
  do corpo do da ponta (a porta noutro plano, ou o mais comprido) segue sorteando, porque as fatias fora do corpo do da ponta votam por ele,
  e a geração começa cada fileira por si, com as portas dos dois lados muitas vezes em planos diferentes (a 5ª reverificação e a
  conferência da 6ª onda; cortado o de 12 ao lado do de 6, 22 blocos, os dois ficam sem sorteio). Sem marca e
  sem loot a mais, enquanto o estrago ficar: com a camada seguinte também tirada (o trecho volta a ser par), as outras voltam a sortear, e
  a da ponta perde o sorteio de vez (sem a camada de fora, o corpo dela nunca vota a favor). No jogo não há "bloco de volta": o bloco
  posto pelo jogador nasce marcado e não vota (só o `Mundo` do teste, que não conhece a marca, ou um `/setblock` o devolvem); com 9 dos 10
  blocos tirados, todas ainda sorteiam (`PortaDoConteinerTest.oLimiteDeUmLadoSo...`). A garantia "com o corpo do vizinho quebrado",
  acima, vale com essa ressalva. Os
  atravessados que sobram no estrago pesado da medida (com a vantagem de 3: 4 cliques com 15% em 2 fileiras, um quadrado de duas portas
  já quebradas; nenhum com 20%; de 12 a 20 com 30%) são o caso dos dois lados: o corpo dos vizinhos destruído no padrão do contêiner
  deslocado. Nunca sai loot a mais: cada
  sorteio gasta 4 portas fechadas sem marca, que o `revirar` marca e abre, e nunca há mais sorteios do que portas fechadas geradas. Só pela
  face da porta; a chave é a de baixo à esquerda); a banca de jornal (3 × 2 por 2 de
  alto; a chave é a parte 1 de baixo; o achado sai pela frente); a caçamba de entulho (3 × 2; o achado sai por cima); o guichê (2 de alto; a
  chave é o de baixo).
- **O bloco posto pelo jogador nasce marcado** pela marca central do `Vasculhar` (o gancho de colocação da tag, acima): a L3 achou o abuso
  (quebrar a caixa aberta e pô-la de novo, que o item põe na forma 0, a fechada, daria o loot outra vez) e o integrador o pôs no tronco
  para todos os mods. ⚑ 21/11/2026 (a revisão independente, confirmada pelo cético): nos grupos, a chave cai fora do lugar posto (a banca
  de jornal posta à mão nasce na parte 0 de cima, e a chave dela é embaixo, ao lado), e a marca do lugar posto sozinha deixava a banca e a
  caçamba de entulho soltarem sem fim; agora o `revirar` confere o grupo inteiro e, ao vasculhar, marca o grupo inteiro (fecha também o
  guichê posto sobre um gerado). O `GameTestsL3` prova pelo caminho do item (o clique com o item e o `BlockItem.place`) a banca
  de jornal, a caçamba de entulho e o guichê sobre um guichê; a caixa militar, só pelo clique com o item (o gancho da L0 marca o lugar)
  e o bloco posto em seguida pelo próprio teste (`oBlocoPostoPeloJogadorNasceMarcado`; a junção 18 corrigiu esta frase, que dizia que
  ela também ia pelo `BlockItem.place`); e a porta do contêiner, montada pelo `setBlock` e clicada pelo `alvo` e pelo `revirar`: a com um
  bloco quebrado não solta (`aPortaComUmBlocoQuebradoNaoSolta`); a de cima da pilha sorteia uma vez só com o de baixo aberto e o bloco mais
  baixo quebrado (`aPilhaComOBlocoMaisBaixoQuebradoSorteiaUmaVez`), com as duas colunas de baixo quebradas (o D16,
  `aPilhaComAsDuasColunasDeBaixoQuebradasSorteiaUmaVez`) e com o de baixo aberto e os dois blocos mais baixos quebrados (o D24,
  `aPilhaComOsDoisBlocosMaisBaixosQuebradosSorteiaUmaVez`); a de B, ao lado de A vasculhado e quebrado, uma vez só
  (`asPortasLadoALadoSorteiamUmaVez`); e a atravessada nunca sorteia (`aPortaAtravessadaNaoSorteia` e a espelhada). Desde a 4ª onda
  (21/11/2026), os contêineres que o teste monta pelo `conteiner()` (os 5 da 3ª onda e os 10 novos) têm 6, como os da geração; os 3
  montados à mão (o `aPortaDoConteinerAbreAs4`, o `aPortaComUmBlocoQuebradoNaoSolta` e o `aPilhaComOBlocoMaisBaixoQuebradoSorteiaUmaVez`)
  seguem com o corpo de 1 fatia, o mínimo que a votação aceita (4 votos em cada direção, contra a VANTAGEM de 3). E entram os cenários
  de borda da 3ª reverificação: o corpo de fora de A
  quebrado não mata B (`oCorpoDeForaDeAQuebradoNaoMataB`), nem o túnel na coluna de A (`oTunelNaColunaDeANaoMataB`), e o de B não mata A
  (`oCorpoDeForaDeBQuebradoNaoMataA`); 2 blocos postos encostados no corpo não matam a porta (`doisBlocosPostosEncostadosNaoMatamAPorta`),
  e 20, nas duas pontas de cada fatia, nem votam (`osBlocosPostosNaoVotam`: sem a marca, a porta daria "já revirado"); os dois corpos de
  fora quebrados na mesma altura e os 2 postos nas pontas nunca atravessam (`osDoisCorposDeForaNaMesmaAlturaNuncaAtravessam`,
  `osDoisPostosNasPontasNuncaAtravessam`); o chão cavado debaixo do corpo não muda nada (`oChaoCavadoDebaixoDoCorpoNaoMudaNada`), nem o corpo
  de baixo trocado por terra (`aPilhaComOCorpoDeBaixoTrocadoPorTerraNuncaAtravessa`); e o pátio inteiro da mesma cor, as 2 fileiras
  encostadas em pilhas de 2, nada quebrado, sorteia 4 vezes, uma por porta (`oPatioInteiroDaMesmaCorSorteiaUmaVezCadaPorta`, o pedido do
  integrador). O `PortaDoConteinerTest` prova a escolha da porta sem o jogo (26 casos: os mesmos cenários, o bloco posto sem a marca, a
  pilha de 3 com os vizinhos cortados, as duas formas do limite e o alcance do de um lado só), e o `VarreduraDaPortaTest` mede a regra (abaixo).
- **As mensagens** ao jogador pelas chaves de tradução da L0 (`devilsden_ruinas.vasculhar.nada` e `.ja_revirado`, nas duas línguas; a
  revisão independente de 21/11/2026: nada fixo em português).
- **O som** (provisório, até a S0): o som de bater do próprio bloco, mais baixo e mais grave, no bloco-chave (`RuinasQueGuardam.tocarSom`).
- **A tag** `devilsden_ruinas:vasculhaveis` das Ruínas tem os 13 que guardam (o censo da L0 conta os blocos dela em toda forma: o contêiner
  inteiro, com o lado; a conta por lugar é o `/dd loot ruinas contar`).
- **As digitais:** nenhuma geração muda (o clique só existe no jogo; as formas abertas já estavam desenhadas).

### O dev (`/dd loot ruinas`, a `ComandosLootRuinas`)

- `/dd loot ruinas`: os 23 no log. `/dd loot ruinas achar ID RAIO [VALOR]`: o lugar que guarda mais perto (o id ou o começo dele: "lixeira"
  acha as três), o jogador a 3 blocos da frente, olhando para a chave. `/dd loot ruinas revirar [CHANCE]`: vasculha o que se olha (ou o do
  último achar), como o clique. `/dd loot ruinas carregado`: o chunk do último revirar, a forma e a marca. `/dd loot ruinas contar RAIO
  NOME`: nos chunks carregados, os blocos, os lugares que guardam e os já revirados por id e por forma (`saida/NOME/ruinas_contagem.json`).

### As provas da L3

- O `CandidatosDasRuinasTest` (as Ruínas, sem o jogo): os 23, cada um com a decisão e a razão; cada forma com a tabela que existe e a chance
  entre 0 e 1; as propriedades e os valores de verdade (o blockstate de cada bloco); a tag é a lista dos que guardam; a lista-l3.md bate com a
  classe.
- O `PortaDoConteinerTest` (as Ruínas, sem o jogo): a escolha da porta do contêiner pela votação, 26 casos (o D16, o D24, a atravessada, os
  cenários de borda da 3ª reverificação, as duas formas do limite e o alcance do de um lado só). O `VarreduraDaPortaTest`: a medida da
  regra, as asserções até 20% de estrago no build e a varredura grande atrás da chave (o "O que foi medido", abaixo).
- O `GameTestsL3` (no trem): os 23 no registro, os 13 no índice do clique; a caixa militar solta uma vez e abre; as gavetas marcam no anexo
  (o 2º clique "já foi revirado", o chunk para salvar); a porta do contêiner abre as 4 com um sorteio só (a de baixo continua fechada); a
  banca de jornal abre as 12; a caixa posta pelo jogador não solta; os que não guardam não vasculham em nenhuma forma.
- A rodada `alpha-l3` (o mundo `teste_alpha_l3`, a semente 20261003): a caixa militar, a lixeira cheia, a banca da feira e a porta do
  contêiner, a foto antes e depois de perto; o contêiner que sobrevive ao chunk descarregar e voltar; o censo e a contagem numa metrópole.

### O que foi medido (a L3)

**20/11/2026, a rodada `alpha-l3`, a 1ª** (01:31 a 01:37; o mundo `teste_alpha_l3`, a semente 20261003, "criando o mundo" no log; o worktree da
L3 com a L0 do `86a3e79f`; os pontos que o jogo achou pelo `/dd loot ruinas achar`):

- **A caixa militar FECHADA** numa base, em (-3406, 75, -4611): o clique a 100% ACHOU (1 cota de malha); a forma passou de 0 a 1 (aberta com a
  palha); o 2º revirar não acha mais o lugar (a aberta não guarda).
- **A banca da feira SECA** em (-4595, 71, -4820): ACHOU (3 algas secas, 3 batatas); passou à VAZIA.
- **A porta de um contêiner** do pátio em (-3129, 69, -8125), virada para o leste: ACHOU (10 + 9 maçãs: a carga de um tipo só); as 4 da porta
  passaram à ABERTA; a chave marcada no anexo (1 marca no chunk). **O sair e voltar:** a 5.000 blocos, o chunk "descarregado"; de volta,
  "carregado", a porta ABERTA e "vasculhado true".
- **A contagem** no centro de uma metrópole (raio 160, 441 chunks carregados): 74 lugares que guardam, nenhum revirado: 69 blocos de gavetas
  do cofre; 3 caçambas de lixo (1 inteira, 2 gastas); 1 caçamba de entulho cheia (os 6 blocos dela); 1 lixeira cheia (de 2); 12 blocos de
  banca de jornal e 1 porta-objetos, nenhum fechado. **O censo da L0** (raio 128, 256 chunks, o mesmo centro): 0 baús do jogo, 0 barris; 91
  vasculháveis (os blocos da tag, em toda forma).
- A lixeira cheia não foi achada a 6 chunks do ponto de coleta; a foto da banca saiu tapada pela lona.

**20/11/2026, a 2ª rodada `alpha-l3`** (06:11 a 06:16, o mesmo mundo novo e a mesma semente; o `achar` agora procura nos chunks carregados
até 16 e põe a câmera com a visada livre):

- **A lixeira suspensa CHEIA** (caída, a ferrugem 2) numa calçada, em (-3053, 68, -4707): o clique a 100% deu NADA (o lixo tem 75% de vazio por
  dentro) e a sacola saiu (CHEIA falsa).
- **O mesmo achado no mesmo lugar:** a caixa militar, a banca da feira e a porta do contêiner deram, nos mesmos lugares, os mesmos itens da
  1ª rodada (a semente é a do mundo e da posição); o chunk do contêiner de novo "descarregado" e, de volta, "aberta, vasculhado true".
- **A prancha** (as 8 fotos de perto, antes e depois, com a visão noturna): `docs/design/fotos/alpha-l3/l3_ruinas_guardam.png`. Nenhum
  "Invalid rotation" nem "Failed to load model" no log.

**21/11/2026, a varredura da porta do contêiner** (a 4ª onda da revisão; a fonte é o `VarreduraDaPortaTest` das Ruínas, as linhas
`[medida]`, rodado pela reflexão no JDK 17; a semente de cada rodada é 20261121 + 1.000 × as fileiras + o estrago em % + 100 × os postos em
%). O `PortaDoConteiner` de verdade, sem o jogo, em 4.000 pátios por rodada: todos da MESMA cor (o pior caso; na geração a cor muda por
nível), de 2 ou 3 fileiras encostadas, cada fileira uma pilha de 1 a 4 contêineres, todos de 6 ou todos de 12, as portas fechadas. Um
contêiner alvo fica intacto; todo outro bloco de contêiner é quebrado com a chance do estrago; numa rodada, blocos do corpo da mesma classe
são postos em volta, SEM a marca (o pior caso: no jogo o posto nasce marcado e nem vota). **A porta intacta achada:** os cliques nos 4
blocos do alvo que acham a porta dele (o resto dá "já revirado", ou "outro quadrado"). **Os atravessados:** os cliques, em todos os blocos
de porta que sobram (cada quadrado conta até 4 vezes), que acham um quadrado inteiro que não é a porta de nenhum contêiner gerado; **com
meia porta inteira**, os que levam metade de uma porta de 4 blocos fechados, que perderia o sorteio. As três regras nos mesmos pátios, na
ordem maioria simples / vantagem de 2 / vantagem de 3 (a do jogo):

| a rodada (4.000 pátios, 16.000 cliques no alvo) | a porta intacta achada | os atravessados | com meia porta inteira |
|---|---|---|---|
| 2 fileiras, 5% quebrados | 100 / 100 / 100% | 0 / 0 / 0 em 77.068 cliques | 0 / 0 / 0 |
| 2 fileiras, 15% | 100 / 100 / 99,98% | 12 / 8 / 4 em 70.533 | 4 / 4 / 0 |
| 2 fileiras, 20% | 100 / 99,88 / 99,83% | 20 / 4 / 0 em 67.821 | 16 / 4 / 0 |
| 2 fileiras, 30% | 99,85 / 99,65 / 99,28% (outro quadrado: 10 / 2 / 0 cliques) | 108 / 36 / 12 em 60.581 | 68 / 20 / 8 |
| 3 fileiras, 5% | 100 / 100 / 100% | 0 / 0 / 0 em 114.400 | 0 / 0 / 0 |
| 3 fileiras, 15% | 100 / 100 / 100% | 0 / 0 / 0 em 103.509 | 0 / 0 / 0 |
| 3 fileiras, 20% | 100 / 99,95 / 99,78% | 20 / 4 / 0 em 98.815 | 16 / 4 / 0 |
| 3 fileiras, 30% | 99,88 / 99,55 / 98,95% (outro quadrado: 6 / 0 / 0) | 240 / 76 / 20 em 89.610 | 124 / 24 / 8 |
| 3 fileiras, 30% e 10% postos sem a marca | 99,78 / 99,28 / 97,93% (outro quadrado: 6 / 2 / 2) | 282 / 92 / 20 em 88.066 | 146 / 44 / 12 |

- **A escolha (o integrador, 21/11/2026):** a vantagem de 3 é a única que, até 20% de estrago, não deixa sair atravessado com meia porta
  inteira (as outras: 4, 16 e 16 cliques na maioria simples; 4, 4 e 4 na de 2), e a única sem atravessado nenhum com 20%; com 15% em 2
  fileiras ainda sai 1 quadrado (os 4 cliques da tabela) de duas portas já quebradas, o caso do limite dos dois lados (acima). A meta (c)
  põe o "já revirado" acima do quadrado atravessado. O preço é a porta intacta que não sorteia: com a de 3, os 4 blocos dela dão "já
  revirado" juntos (a votação é do quadrado), em 1 dos 4.000 alvos com 15% (2 fileiras: 0,03%), 7 e 9 com 20% (0,18 e 0,23%) e 29 e 42 com
  30% (0,73 e 1,05%), e em nenhum deles outro clique achou a porta. Ela nunca é roubada e não recebe marca: fica fechada e volta a sortear
  se o estrago em volta mudar (o jogador quebra o resto do vizinho, e o trecho volta a acabar na porta). Fora do acaso da medida, o limite
  de um lado só (acima) tem esse preço para as portas do trecho até o comprimento do contêiner da ponta, que voltam com a camada seguinte
  tirada; a da ponta perde o sorteio de vez.
- **Os atravessados que sobram com 15% (2 fileiras) e com 30%** vêm do corpo dos vizinhos destruído no padrão do contêiner deslocado: o
  mesmo caso do limite (acima). Juntam metades de portas já quebradas, ou de portas inteiras com o próprio corpo também quebrado; a porta do
  alvo, com o corpo inteiro, só achou outro quadrado com os blocos postos sem a marca, que no jogo nem votam.
- **No build** roda só a parte das asserções (`nenhumAtravessadoLevaMeiaPortaInteiraAte20PorCento`: a regra do jogo, 2 e 3 fileiras, 5, 15 e
  20%; a porta intacta achada em ao menos 99,5% dos cliques, nunca outro quadrado no lugar dela, nenhum atravessado com meia porta inteira):
  5,2 s pela reflexão, medidos em 21/11/2026, numa máquina parada. A varredura grande, a tabela inteira, roda em 17,8 s, só com
  `DEVILSDEN_VARREDURA=1` no ambiente: `set DEVILSDEN_VARREDURA=1` e depois `gradlew.bat :ruinas:test --tests *VarreduraDaPortaTest --rerun`
  (o `--rerun` para o Gradle não pular o teste como já feito: a variável de ambiente não é entrada da tarefa). O
  `-Ddevilsden.varredura=true` só vale numa execução direta pelo java, como a da reflexão: o gradlew não repassa o -D ao executor dos testes
  (o build.gradle das Ruínas não o põe no bloco test). As sementes são fixas: as taxas são determinísticas, e são elas que se afirmam
  (nenhuma asserção de tempo).

**20/11/2026, a rodada `alpha-l2` (a L2, o pacote 1: os veículos)** (o mundo `teste_alpha_l2`, a semente 20261003, "criando o mundo" no
log; o worktree da L2):

- **A vitrine cheia** (um de cada tipo do pacote 1 e as variações dos acessórios), aberta por trás e pela frente pelo caminho do clique:
  47 aberturas em 54 cliques, cada uma no compartimento e na tela da lista-l2.md; os 7 que não abrem são os da lista (a traseira dos
  tanques, a frente do blindado, a bicicleta e o reboque). As tabelas da L0 sorteadas na abertura: a carga do caminhão-baú, 45 itens em 6
  pilhas; nenhum aviso de tabela que falta nem de "over-fill" no log.
- **A tela do ônibus e a do caminhão-baú,** abertas por trás pelo jogador de verdade a 6,7 e a 6,0 blocos do bloco da ficha, seguiam
  abertas 10 s depois; o sinal (a tampa aberta) nas fotos de perto; quebrar o sedã derramou os 2 itens dele.
- **A chance no mundo:** no centro da metrópole, 138 veículos e 185 compartimentos do pacote 1: 51 com loot (27,6%) contra 25,6%
  esperados pelo tipo e pelo estado. ⛑ 21/11/2026 (a revisão independente): o esperado é de antes do conserto da tampa (o porta-luvas e
  a cabine dos veículos gerados com a tampa aberta, a porta 2, ~4% deles, tinham 30 pontos a menos; a `lista-l2.md`, §5); a conta de hoje
  dá um pouco mais nesses.

**20/11/2026, a rodada `alpha-l2p2`** (o pacote 2; o mundo `teste_alpha_l2p2`, a semente 20261003, "criando o mundo" no log; o worktree da
L2-p2; 0 "Invalid rotation" e 0 "Failed to load model"):

- **A vitrine2 cheia** (os 64 itens do pacote 2: as seções de avião, os trens, os contêineres, as máquinas, as peças, as variações dos
  acessórios e 10 dos fora; todos com a ficha; "cheia" põe a tabela em todo compartimento e ignora o estado), cada um por trás e pela
  frente, ou por baixo e por cima na seção de avião: **98 aberturas em 128 cliques**, todas na tela nossa (o funil 44, o 3 × 3 27, o baú de
  18 19, o de 27 8). Os 30 cliques que não abrem são exatamente os da lista: a barriga do tonel da asa, as 3 seções fora, a traseira da
  locomotiva, a frente dos 2 contêineres, o vagão-tanque e a gôndola, a traseira do auto de linha do metrô sem as caixas, a de trás das 4
  cabines da frente, a frente da pá carregadeira e os 5 fora (o trator sem cabine, a empilhadeira, o gerador, a carroça, as poltronas). No
  avião, o clique 16 px abaixo do eixo abriu o porão (18 no nariz, 27 no tonel e na cauda) e o de 8 px acima a cabine, o bagageiro ou a
  cozinha. O sinal: a porta dos 2 contêineres, o cofre do carro-forte, o compactador, a caçamba da picape de comando e o porta-malas dos 2
  sem teto passaram a ficha da porta aberta -1 a 2 (a foto do contêiner mostra a porta aberta e o vazio). 404 itens em 177 pilhas (a
  carga do contêiner de 40: 80 algas em 13 pilhas; a do vagão fechado, maçãs).
- **A tela não fecha sozinha:** a cabine da locomotiva aberta pela porta da frente, com o jogador a 9,49 blocos do bloco da ficha, e a
  porta do contêiner de 40 a 7,28; 10 s depois, a mesma tela, o `stillValid` verdadeiro (a 1,25 bloco do ponto clicado).
- **O jato médio inteiro** (as 8 cenas do `/dd aviao vitrine jato_medio`: 112 seções, cheio), 2.144 células clicadas pelo caminho do pedaço:
  **102 (4,8%) caíram na seção vizinha, a dona** (o `acharMestre`), e o compartimento foi o dela; as telas da cozinha (9), dos porões (27 e
  18), da cabine (5) e dos bagageiros (18) abriram. As asas, a deriva, o profundor e o motor não abriram nada.
- **Os miúdos** (40 de cada, na forma fechada): os 12 que guardam passaram à forma aberta (ou, a mala de bordo e o carrinho enterrado, 40
  de 40 marcados no anexo); **o 2º clique soltou 0 itens em todos**, e as formas vazias pelo desenho (60 cliques) também 0; os 8 fora não
  mudaram. Acharam algo 97 de 480 (20,2%) contra 22,4% pela conta (a chance do lugar × o "há algo" da tabela do vasculhar: a roupa 0,59, a
  comida 0,94, o geral 0,65, o remédio 0,69); o maior desvio, a bolsa de viagem (2 de 40 contra ~8).
- **A chance no mundo** (o pátio do aeroporto, 441 chunks carregados, 170 veículos): **57 de 233 compartimentos com loot (24,5%) contra
  25,2% esperados** pelo tipo e pelo estado de cada um (⛑ o esperado de antes do conserto da tampa de 21/11/2026, como o da rodada
  `alpha-l2` acima: a conta de hoje dá um pouco mais nos veículos com a tampa aberta). Do pacote 2: as seções do jato médio (5 de 16), a
  carreta de bagagem com as malas (1 de 1), a carreta de contêiner com o contêiner ABERTO (0 de 1: o estado 0, o aberto pelo acessório no
  mundo), o pallet (0 de 1), a escada de embarque (0 de 3), o trator com a cabine (1 de 2). **O pátio da ferrovia não foi medido:** o
  `/dd ferrovia ir trem` não achou um pátio a até 6.000 blocos do aeroporto (o 2º medir repetiu o 1º); os trens estão provados na vitrine2
  e no GameTest.
## O drop do piglin (o Topo do Nether, etapa 2, 02/12/2026)

O pedido do dono (02/12/2026, `docs/design/estudos/topo-do-nether/00-pedido.md`): o piglin nunca dropa obsidiana; dropa "diferentes tipos de
carne crua" (a principal fonte de comida), lampiões, carvão e gravetos. A tabela do jogo para o piglin é VAZIA; a obsidiana só vinha da troca,
que o `PiglinSemTrocaMixin` corta ([[21-as-criaturas]], seção 10).

- **O arquivo:** `mods/criaturas/src/main/resources/data/minecraft/loot_tables/entities/piglin.json`, escrito à mão como os `blocks/*.json`
  do mesmo mod. **Não** passa pelo `lab/gera_loot.py` (o `rmtree` dele já apagou 244 tabelas em 20/11/2026).
- **Os 3 pools** (PROPOSTA nos pesos e nas quantidades), cada um com a condição `minecraft:any_of` de `minecraft:location_check` nos 5
  biomas do Devils Den: no Nether real o piglin segue com a tabela vazia.

| pool | as entradas | a quantidade |
|---|---|---|
| 1, a carne crua | `porkchop` 30, `beef` 25, `mutton` 20, `chicken` 15, `rabbit` 10 | de 1 a 2, mais de 0 a 1 por nível de saque |
| 2, o carvão | `coal` | uniforme de -1 a 1 (a forma do wither skeleton: cerca de 1 em 3 dá 1) |
| 3, os gravetos | `stick` | de 0 a 2 |
| 4, o lampião (a etapa 3, 02/12/2026) | `devilsden_criaturas:lampiao` (aceso e cheio, sem etiqueta: a decisão 1 do agente) | 1, com a chance na ENTRADA: `random_chance_with_looting` 0,08 e mais 0,02 por nível de Saque |

- **Sem `killed_by_player`:** a carne cai também quando o piglin morre para o hoglin, o wither skeleton ou, na etapa 4, o pesadelo.
- **O corte é pelo BIOMA, não pelo tipo do ermo** (a revisão de 02/12/2026): os saves da 0.2.4 (o tipo `minecraft:overworld`) têm os
  mesmos 5 biomas, e lá o piglin posto por ovo ou `/summon` (o diretor não põe nenhum: [[21-as-criaturas]], 10.6, o mundo de antes) e
  morto antes de virar zombified_piglin (15 s) também solta a carne, o carvão e os gravetos. É a forma da seção 6 da especificação,
  aceita e anotada; o corte pelo tipo não cabe nas condições de loot do 1.20.1 (pediria uma `LootItemCondition` própria registrada no
  Terra), e fica para o dono pedir.
- **A carne de porco no chão é comida de piglin** (a revisão de 02/12/2026; vai ao dono): o `porkchop` (o peso 30, o maior) está na tag
  `minecraft:piglin_food`, e o piglin vizinho a pega e come (o `PiglinAi.pickUpItem` → `eat`; o `GameTestsE2.oPiglinPegaAComida` prova).
  As outras 4 carnes não estão na tag. A medida no jogo (o roteiro `topo-nether-e2-troca`, `e2_troca_carnes_*`) está em
  [[21-as-criaturas]], 10.6. A especificação manda a comida seguir como o jogo: trocar a porkchop do drop ou recusar a comida no
  `PiglinSemTrocaMixin` é decisão do dono.
- **Fora da tabela, como o jogo:** a arma e as peças de ouro (8,5% por peça, só morto pelo jogador), o inventário (o que ele pegou do chão);
  o hoglin dá de 2 a 4 porkchops e de 0 a 1 couro; o wither skeleton, o carvão, os ossos e o crânio; o ghast, a lágrima e a pólvora. Nada
  disso tem obsidiana.
- **O 4º pool, o lampião (o Topo do Nether, etapa 3, 02/12/2026; [[21-as-criaturas]], 4.16):** a chance fica na condição da ENTRADA (o
  pool segue só com o `any_of` dos biomas, como os outros 3); a `random_chance_with_looting` lê o Saque do `KILLER_ENTITY` (morto por outro
  mob, o Saque 0: 8%). Em média 1 lampião a cada 12,5 piglins; com o Saque III, 14%. O drop é o ACESO e cheio (a regra "nada gerado aceso"
  é da geração; o drop de um mob não é: a decisão 1 da `docs/design/estudos/topo-do-nether/03-etapa3-especificacao.md`); o apagado custa uma
  linha. O `LampiaoSoNoPiglinTest` varre os `data` de todos os mods: o lampião só no `piglin.json` e nas tabelas dele.
- **A tabela do bloco do lampião e a função `devilsden_criaturas:tempo_do_lampiao`** (gerada pelo `lab/gera_tochas.py`): o
  `blocks/lampiao.json` dá o item com a função (a `TempoDoLampiaoNoLoot`), que lê o relógio do anexo no lugar quebrado e grava na
  etiqueta `tempo_aceso` o tempo já aceso (sem relógio, o do `setBlock`, sai sem etiqueta: cheio); o `blocks/lampiao_apagado.json` dá o
  apagado. Os dois com o `survives_explosion`; sem a `luz_inteira` da J4: o lampião sempre volta inteiro.
- **A prova:** o `PiglinLootTest` (desde a etapa 3, os 4 pools, a chance do 4º na entrada e o modelo e a tabela de cada item nosso; os 3 pools, nenhuma `obsidian`, os 5 biomas em toda pool, os itens no código do 1.20.1, os pesos da
  carne somando 100) e, no jogo, o `/dd nether drops` e o `/dd nether mortes` do roteiro `topo-nether-e2-troca` (os números em
  [[21-as-criaturas]], 10.6).


Vizinhos: [[00-mapa]] · [[14-a-decoracao]] (os móveis que guardam, a L1) · [[09-os-carros]] (o loot nos veículos, a L2) ·
[[08-cidades-e-estradas]] (os baús das Ruínas e o vasculhar) · [[06-o-chao-do-mundo]] (o mod Terra; as receitas do baú fora estão aqui,
em "Nenhum baú do jogo") · [[05-ferramentas-de-teste]] (o mod dev; o censo está aqui, em "O censo e as medidas") · [[23-o-som]] (o som
do vasculhar das Ruínas, o `RuinasQueGuardam.tocarSom`, e os auxiliares de som da S0)   Origem: [[pedido-alpha-jogavel]] · [[loot-overhaul-futuro]] · [[agua-nao-gerada]]

## A obsidiana dos bosses sem loot (o Topo do Nether, etapa 5, 03/12/2026)

O bloco `devilsden_terra:obsidiana_dos_bosses` (o portal dos bosses, [[06-o-chao-do-mundo]]) só cai dele mesmo, quebrado (a tabela
`data/devilsden_terra/loot_tables/blocks/obsidiana_dos_bosses.json`, com o `survives_explosion`). NENHUMA outra tabela de loot dos mods o dá:
o `ObsidianaDosBossesNosDadosTest` da Terra varre os `src/main/resources/data/*/loot_tables` de todos os mods e acha só a do bloco. O piglin
segue sem obsidiana (o `PiglinLootTest`). A tabela de cada boss (quantos blocos, o `killed_by_player`, se o mesmo boss pode dar de novo) é da
etapa dos bosses (a pergunta 12 da `05-etapa5-especificacao`), não desta: quando ela chegar, o teste passa a aceitar a tabela do boss.
