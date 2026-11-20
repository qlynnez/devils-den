---
title: O loot da Alpha — as tabelas, os ids, o vasculhar comum e o censo dos baús (a frente L0 da Alpha jogável)
atualizado: 19/11/2026
cobre: lab/gera_loot.py (as 68 tabelas, as respostas do dono em uma linha, a conta das faixas, os alvos do LootTest), mod Ruínas (o pacote loot — TabelasDoLoot, Vasculhar —, o anexo vasculhados registrado no DevilsDenRuinas, a tag devilsden_ruinas:vasculhaveis, as tabelas em data/devilsden_ruinas/loot_tables/), mod Terra (as receitas e os avanços do baú fora, o baú bônus no_op), dev (o ComandosLoot: o /dd loot sobre todas as tabelas, o censo, o vasculhar, o chunk e o conferir), os testes LootTest, VasculharTest e SemBauTest e o roteiro alpha-l0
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
- Os blocos que vasculham entram na tag `devilsden_ruinas:vasculhaveis` (o `Vasculhar.VASCULHAVEIS`; cada mod no próprio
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

### Os veículos (a L2, o pacote 1: o clique e o contêiner; 20/11/2026)

O dono: "qualquer tipo de veículo pode ter loot dentro dele" (`docs/design/03-alpha-jogavel.md:74`). A lista executável, com a tabela
por tipo, os cortes e as razões de quem fica fora, é a `docs/design/estudos/alpha-jogavel/lista-l2.md`; o como funciona do Carros, a
seção "O loot nos veículos" do doc 09. Tudo além das palavras do dono é **PROPOSTA do agente**.

- **Quem grava:** as 4 linhas do `Estacionar` onde a ficha do veículo nasce, pelo `CarroBlockEntity.planejarLoot` (o `PlanoDoLoot` do
  Carros): por compartimento, um id da `TabelasDoLoot` e a semente, na chave `LootTable` e na `LootTableSeed` da etiqueta `loot` da ficha
  (o censo conta a ficha "com tabela" por elas), ou o vazio. O veículo de antes da L2 planeja na primeira abertura, pela mesma conta.
- **O vazio do compartimento é da L2** (a Q37): a chance de ter loot vai de 15 a 45% pelo tipo; a tampa já aberta na geração deixa o
  compartimento dela vazio ("o aberto é o vazio"); uma porta aberta ou faltando tira 30 pontos (nunca abaixo de 1/5); o destroço sem as
  rodas fica com no máximo 7%.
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
- **O pacote 2** (a costura): o avião por seção, os trens, os contêineres de veículo, as máquinas e os miúdos entram no
  `CompartimentosDoVeiculo.de` (o Carros) sem mexer no resto; a proposta deles está na lista-l2.md, seção 3.

## As provas

- O `LootTest` (as Ruínas): todo id da `TabelasDoLoot` tem o arquivo e nenhum arquivo sobra; as 14 categorias do `Arquiteto` com o mesmo id;
  as misturas chamam o nível do lugar; só os itens da Alpha (e o que as respostas liberam); sempre gasto; o encanto só com a lista; o fogo
  de 1 a 3% das espadas de ferro de T3, de T4 e do cofre, e 0 no resto; as pilhas contra o menor; os pontos de comida e as chances de arma
  e de armadura em ± 20% do alvo, pela conta exata dos pesos.
- O `VasculharTest`: a marca grava com o chunk e volta igual (o caminho do `ChunkSerializer` pela Fabric API); o sorteio é do lugar; a
  chance vale na média de 20.000 lugares.
- O `SemBauTest` (a Terra): o baú bônus é o `no_op`; as 3 receitas e os 3 avanços com a condição falsa.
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

**20/11/2026, a rodada `alpha-l2` (a L2, o pacote 1: os veículos)** (o mundo `teste_alpha_l2`, a semente 20261003, "criando o mundo" no
log; o worktree da L2):

- **A vitrine cheia** (um de cada tipo do pacote 1 e as variações dos acessórios), aberta por trás e pela frente pelo caminho do clique:
  47 aberturas em 54 cliques, cada uma no compartimento e na tela da lista-l2.md; os 7 que não abrem são os da lista (a traseira dos
  tanques, a frente do blindado, a bicicleta e o reboque). As tabelas da L0 sorteadas na abertura: a carga do caminhão-baú, 45 itens em 6
  pilhas; nenhum aviso de tabela que falta nem de "over-fill" no log.
- **A tela do ônibus e a do caminhão-baú,** abertas por trás pelo jogador de verdade a 6,7 e a 6,0 blocos do bloco da ficha, seguiam
  abertas 10 s depois; o sinal (a tampa aberta) nas fotos de perto; quebrar o sedã derramou os 2 itens dele.
- **A chance no mundo:** no centro da metrópole, 138 veículos e 185 compartimentos do pacote 1: 51 com loot (27,6%) contra 25,6%
  esperados pelo tipo e pelo estado.
