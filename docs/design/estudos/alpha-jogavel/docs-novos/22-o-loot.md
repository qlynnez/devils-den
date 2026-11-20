---
title: O loot da Alpha — as tabelas, os ids, o vasculhar comum e o censo dos baús (a frente L0 da Alpha jogável)
atualizado: 20/11/2026
cobre: lab/gera_loot.py (as 68 tabelas, as respostas do dono em uma linha, a conta das faixas, os alvos do LootTest), mod Ruínas (o pacote loot — TabelasDoLoot, Vasculhar —, o anexo vasculhados registrado no DevilsDenRuinas, a tag devilsden_ruinas:vasculhaveis, as tabelas em data/devilsden_ruinas/loot_tables/), mod Terra (as receitas e os avanços do baú fora, o baú bônus no_op), dev (o ComandosLoot: o /dd loot sobre todas as tabelas, o censo, o vasculhar, o chunk e o conferir), os testes LootTest, VasculharTest e SemBauTest e o roteiro alpha-l0; desde 20/11/2026, os móveis da decoração que guardam (a L1, o pacote 2: os tamanhos, o vasculhar, as camas; o /dd loot moveis, o GameTestsL1 e o roteiro alpha-l1p2); a L1, pacote 1 (a decoração: o LootNosMoveis nos 4 pontos e na barricada, a troca pelo papel e pelo nível, a rede de segurança, o LootNosMoveisTest)
---

# O loot da Alpha (a frente L0, 19/11/2026)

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
- O aviso na barra: "Nada de útil." e "Já foi revirado." (o `vasculhar` sem o aviso devolve o `Resultado`).
- Os blocos que vasculham entram na tag `devilsden_ruinas:vasculhaveis` (o `Vasculhar.vasculhaveis()`, preguiçosa: a classe não toca registro nenhum ao carregar; cada mod no próprio
  `data/devilsden_ruinas/tags/blocks/`): o censo os conta, e o posto à mão nasce marcado. Na L0 a tag está vazia (a L1 e a L3 a enchem).
- **As tabelas da L0 moram só nas pastas dela** (`chests`, `vasculhar`, `veiculos`, `carga`: a `TabelasDoLoot.PASTAS` e o `PASTAS_DA_L0` do
  gerador). A `blocks/` (o drop dos blocos das Ruínas) é dos geradores de cada frente: ⛑ 20/11/2026, o 1º gerador da L0 apagava a
  `loot_tables` inteira e levou as 244 tabelas de drop (a L3 achou); o gerador confere agora que as pastas dos outros ficam iguais, e o
  `LootTest.asTabelasDosBlocosDasRuinasNaoSomem` trava a volta (todo bloco registrado nas Ruínas tem a tabela, salvo os 6 com o
  `noLootTable`).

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
  e sem: a etiqueta `LootTable` em qualquer profundidade da ficha, o contrato com a L2), os vasculháveis e os vasculhados; `censo.csv`, um
  chunk por linha.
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
- **O vazio do móvel inteiro** (a Q37): 0,20 + 0,15 × o estado do lugar (35% no inteiro, 20% no destruído); 15% nos saqueados (as cenas, a
  vendinha, o paiol arrombado, a partida às pressas); 60% no paiol lacrado; 25% no metrô; 20% na barricada; o cofre fechado 80%; o aberto,
  o tombado, o quebrado e a variante desenhada aberta ou arrombada, sempre vazios. No paiol, todo guardado é ARMA.
- **A troca:** os 14 de hoje que a `Construcao` grava viram o papel do móvel no mesmo nível (`TabelasDoLoot.nivel(ResourceLocation)`), com a
  mesma semente: as misturas dos 14 só ficam onde o móvel não tem ficha (nenhum, hoje).
- **A rede de segurança** (o fim do `Mobiliar` de cada chunk): o baú, o baú com armadilha e o barril que sobrarem viram o gaveteiro e o
  tambor, com a gravação inteira; o log diz onde e por quê.
- **Os sais:** `0xA1FA_1101` a `0xA1FA_1105` (a faixa do pacote 1: `0xA1FA_1100` a `117F`; o pacote 2, `1180` a `11FF`).
## Os móveis da decoração que guardam, vasculham e marcam o renascer (a L1, o pacote 2, 20/11/2026)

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
  tabela até a L2); 1 lugar vasculhado (o da prova). Uma vila em (-1760, -5472), raio 128 (256 chunks): **0 baús, 0 barris**; 254 guardados
  (59 com tabela); 46 veículos. A troca do `Mobiliar` de hoje não deixou baú nenhum nas duas amostras; a rede de segurança é da L1.

**20/11/2026, a L1, o pacote 1** (o ramo `alpha-l1p1`, com o merge do pacote 2):

- **O `LootNosMoveisTest`** (a amostra sem o jogo: 1.114 prédios de 24 tipos com a troca dos baús, 120 bases, 144 obras da indústria, o
  metrô de mentira): os 25 papel × nível com móvel com a tabela (os menores: o `cofre_fechado` 1, o `remedio_t3` 6, o `arma_t0` 6, o
  `comida_t2` 16); 12.474 guardados fechados e 6.120 vazios pelo desenho, nenhum vazio com tabela; a chance medida contra a conta: os
  prédios 27,2% (29,5%), a base 27,0% (27,5%), a indústria 28,7% (29,6%); a troca, 1.424 de 1.681 baús com a tabela (84,7%); o cofre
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
