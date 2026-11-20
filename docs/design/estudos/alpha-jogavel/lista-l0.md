# A lista da L0: os ids das tabelas do loot da Alpha

atualizado: 19/11/2026
cobre: a 1ª tarefa da frente L0 (o tronco do loot): os ids das tabelas (os 14 de hoje, mantidos, e os novos que a L1, a L2 e a L3 gravam), o menor contêiner de cada uma, as faixas (os pontos de comida por guardado e a chance de arma e de armadura) e o que o `LootTest` confere; o contrato do `Vasculhar` e o do censo

> O que está aqui é **PROPOSTA do agente** (os números, os nomes, os pesos), salvo as palavras do dono citadas no pedido
> (`docs/design/03-alpha-jogavel.md:58-60`, `:77-79`). A fonte das tabelas é o `lab/gera_loot.py`; a dos ids, para o código, é a classe
> `com.devilsden.ruinas.loot.TabelasDoLoot` (as Ruínas). Nenhuma frente escreve um id à mão: chama a `TabelasDoLoot`.

## 1. A regra que vale para todas

- **Os itens da Alpha:** a comida do jogo; as espadas de madeira, de pedra e de ferro; as armaduras de couro, de malha e de ferro; o escudo.
  O balde de água e as sementes (trigo, beterraba, abóbora, melancia), raros, só nas tabelas de COMIDA (Q10). A carne podre e a batata
  venenosa, raras (a comida de 200 anos). Fora: o papel, o barbante, a lã, a vela, a tocha, a pederneira, as pepitas (Q33); o arco, a besta, o
  machado (Q34); o diamante e o ouro (Q35, escolha do agente). As cinco respostas são uma linha cada no `gera_loot.py` (`RESPOSTAS`).
- **Sempre gasto:** toda espada, armadura e escudo com o `set_damage` de 0,15 a 0,65 da durabilidade que sobra (~200 anos).
- **O encantado só com a lista:** Afiação, Proteção e Inquebrável I e II (o `set_enchantments`, nível 1 a 2), e o Aspecto Flamejante I em
  **2% das espadas de ferro de T3, de T4 e do cofre fechado** (os móveis e os veículos desses lugares) (Q29). Nunca o `enchant_randomly`.
- **O couro com a cor gasta:** cada peça de couro sorteia uma de 7 cores desbotadas (a natural e 6 pelo `set_nbt`): nada com cara de padrão.
- **Nenhuma tabela dá mais pilhas que o menor contêiner que a usa** (a coluna "menor" abaixo; o over-fill do jogo, `LootTable.java:141-145`).
- **O vazio do móvel inteiro é de quem põe** (a L1, a L2 e a L3: a chance por móvel, por veículo e por bloco, Q37). A tabela é "o que se acha
  quando há algo": ela tem pouco vazio por dentro (as faixas abaixo são por guardado COM a tabela). A média por móvel = a faixa × a chance
  de quem põe × (1 − 15% saqueados).
- O formato da 1.20.1: `functions`, `conditions`, `rolls`, a pasta `loot_tables` (plural).

## 2. Os ids

Todos no espaço `devilsden_ruinas`. "Menor" = o menor contêiner que pode receber a tabela sem perder pilha (o teste confere o máximo de
pilhas da tabela contra ele). "Quem grava" = a frente que escreve o id no mundo.

### 2.1 Os 14 de hoje, com os MESMOS ids (a `Construcao` grava; o `Mobiliar` copia)

| id | os tipos de prédio (`Arquiteto.categoriaDoLoot`) | o nível | menor | a mistura (a tabela sorteia um papel do lugar) |
|---|---|---|---|---|
| `chests/casa` | CASA, SOBRADO, EDIFICIO | T0 | 5 | comida 40, geral 30, roupa 22, remédio 5, arma 3 |
| `chests/obra` | ESQUELETO | T0 | 5 | geral 55, roupa 25, comida 15, arma 5 |
| `chests/entulho` | MURO | T0 | 5 | geral 60, roupa 20, comida 20 |
| `chests/escritorio` | TORRE, ESTACAO, BANCO, TORRE_DE_CONTROLE | T1 | 5 | geral 60, roupa 20, comida 10, remédio 5, arma 5 |
| `chests/mercado` | MERCADO, CONVENIENCIA | T1 | 5 | comida 85, geral 10, remédio 5 |
| `chests/posto` | POSTO | T1 | 5 | comida 45, geral 40, roupa 10, arma 5 |
| `chests/escola` | ESCOLA | T1 | 5 | geral 60, comida 25, roupa 10, remédio 5 |
| `chests/shopping` | SHOPPING, LOJA, TERMINAL | T1 | 5 | roupa 50, geral 25, comida 20, arma 5 |
| `chests/igreja` | IGREJA | T1 | 5 | geral 60, comida 30, roupa 10 |
| `chests/galpao` | GALPAO, ESTACIONAMENTO, HANGAR, BORRACHARIA, ARMAZEM, PATIO_DE_CARGA, OFICINA | T1 | 5 | geral 60, roupa 15, comida 15, arma 10 |
| `chests/farmacia` | FARMACIA, HOSPITAL, POSTO_DE_SAUDE | T2 | 5 | remédio 60, comida 15, geral 15, roupa 10 |
| `chests/bombeiros` | BOMBEIROS | T2 | 5 | roupa 45, geral 20, comida 20, arma 10, remédio 5 |
| `chests/delegacia` | DELEGACIA | T3 | 5 | arma 35, roupa 25, geral 20, comida 15, remédio 5 |
| `chests/presidio` | PRESIDIO | T3 | 5 | comida 35, geral 30, roupa 20, arma 10, remédio 5 |

A mistura é uma entrada `minecraft:loot_table` para a tabela do papel × nível (2.2): os 14 passam a dar o loot da Alpha sozinhos, e a L1
troca o id pelo do papel do móvel quando souber o móvel.

### 2.2 Os novos dos móveis: o papel × o nível (só a L1 grava)

`chests/<papel>_<nivel>`, os 25: `comida_t0` … `remedio_t4`. Menor 5.

- **O papel:** COMIDA (geladeira, armário de cozinha, freezer, expositor), ROUPA (guarda-roupa, armário de aço, baú de pé de cama, mala,
  arara), ARMA (armário de armas FECHADO, de provas, o paiol), GERAL (gaveteiro, criado-mudo, arquivo, bancada, baú de brinquedos), REMÉDIO
  (armário de remédios, carrinho de emergência, geladeira de vacinas).
- **O nível do lugar:** T0 a casa (e o muro, a obra); T1 o comércio e o serviço; T2 a saúde e o resgate; T3 a delegacia, o presídio e a
  polícia; T4 a base e os militares. A `TabelasDoLoot.nivel(categoria)` dá o nível de cada um dos 14 (a L1 lê o id que o baú trouxe); a T4
  é de quem sabe que está na base (os `Interiores` da base).
- `chests/cofre_fechado`: o cofre FECHADO (1 em 10 cofres, `Escritorio4D.java:58-62`); menor 5; o raro: a espada de ferro (com a de fogo),
  a armadura de ferro, a maçã dourada. **A L1 grava.**

### 2.3 Os do vasculhar (a L1, a L2 e a L3 passam ao `Vasculhar`)

`vasculhar/<papel>` (os 5 papéis, sem nível: o bloco sem ficha não sabe o nível no clique), mais `vasculhar/lixo` (as lixeiras CHEIAS e a
caçamba de lixo: a comida estragada, rara) e `vasculhar/entulho` (a caçamba de entulho: quase sempre nada). Menor **3** (o `Vasculhar`
solta no máximo 3 pilhas). O vasculhar da carga (a porta do contêiner da L3) usa `carga/mercadoria` (o `Vasculhar` corta em 3).

### 2.4 Os dos veículos (a L2 grava; o compartimento × o tipo)

`veiculos/<nome>`; menor 5 em todos (o porta-luvas e a moto).

| id | onde (a proposta da `pesquisa-loot.md` §5.5) |
|---|---|
| `veiculos/cabine` | o porta-luvas, o banco e a cabine de todo veículo civil; a cabine dos caminhões, das máquinas, da locomotiva; o nariz do avião |
| `veiculos/portamalas` | o porta-malas do hatch, do sedã, do táxi, da picape dupla; a carga da van |
| `veiculos/cacamba` | a caçamba da picape, do basculante e do caminhão aberto (exposta: quase sempre vazia) |
| `veiculos/bagageiro` | o salão do ônibus e do articulado; os bagageiros dos tonéis do avião |
| `veiculos/cozinha_de_bordo` | a cozinha de bordo na cauda do avião |
| `veiculos/viatura` | o porta-malas da viatura, da moto da polícia e do camburão (T3) |
| `veiculos/carro_forte` | o cofre de dentro do carro-forte (T3) |
| `veiculos/ambulancia` | o armário de trás da ambulância |
| `veiculos/bombeiro` | os armários dos caminhões de bombeiro |
| `veiculos/militar` | a rampa, a lona, a porta do shelter, a cabine do jipe e do helicóptero (T4) |
| `veiculos/bauleto` | o bauleto da moto (com o acessório) |
| `veiculos/entrega` | o baú de entrega da moto (0,7%) |

### 2.5 A carga (a L2 e a L3)

`carga/mercadoria`: o caminhão-baú, o contêiner (o de veículo e a porta fechada do `conteiner` das Ruínas), o vagão fechado. **Menor 9.**
A carga é de um tipo só (o achado raro): uma entrada `minecraft:loot_table` sorteia uma das 8 sub-tabelas `carga/so_<coisa>` (pão, batata,
cenoura, maçã, alga, biscoito, couro, podre), que só a `mercadoria` usa.

## 3. As faixas (por guardado COM a tabela; o teste confere ± 20%)

Os números finais saem do `python lab/gera_loot.py --lista` (a seção 5 deste arquivo); a meta de partida, da `pesquisa-loot.md` §4.7 e §5.5,
dividida pelo vazio que agora é de quem põe:

| tabela | comida (pontos = fome + saturação) | arma | armadura |
|---|---|---|---|
| comida_t0 / t1 / t2 / t3 / t4 | ~15 / ~26 / ~15 / ~15 / ~22 | — | — |
| geral_t0 / t1 | ~4 / ~5 | 5% / 8% (pedra) | 8% / 5% (couro) |
| roupa_t0 / t1 / t2 | ~1 | — | 50% / 65% / 60% (o couro; o capacete de ferro no T2) |
| roupa_t3 / t4 | ~1 | 15% / 20% | 55% / 62% (malha e ferro) |
| arma_t3 / t4 | ~1 | 55% / 62% (+ escudo 10% / 15%) | 55% / 62% |
| remedio_t0 a t4 | ~4 a ~10 (mel, maçã; a maçã dourada rara) | — | — |
| cofre_fechado | ~5 | ~25% | ~25% |
| os 14 de hoje | a mistura (2.1) | a mistura | a mistura |
| vasculhar/comida, /lixo, /entulho | ~11, ~1,5, ~0,3 | — | — |

## 4. O que o `LootTest` confere (e o `SemBauTest` da Terra)

1. **Os ids:** todo id da `TabelasDoLoot` tem o arquivo; todo arquivo em `loot_tables/` é um id da `TabelasDoLoot` (nenhum órfão); as 14
   categorias do `Arquiteto` estão entre eles; os alvos do gerador (`src/test/resources/loot-alvos.json`) têm os mesmos ids.
2. **Só os itens da Alpha** (a base fixa no teste + o que as respostas do dono liberam, lidas dos alvos).
3. **Sempre gasto:** toda espada, armadura e escudo com o `set_damage` entre 0,15 e 0,65.
4. **O encantado só com a lista** (nenhum `enchant_randomly`; o `set_enchantments` só com Afiação, Proteção e Inquebrável de 1 a 2 e o
   Aspecto Flamejante 1 na espada de ferro); a de fogo entre 1 e 3% das espadas de ferro de T3, de T4 e do cofre, e 0 no resto.
5. **As pilhas:** o máximo de pilhas de cada tabela (pelas entradas e pelas sub-tabelas) ≤ o menor contêiner dela; nenhuma pilha acima do
   máximo do item (o mel 16; a sopa, o balde, as armas 1).
6. **As faixas:** os pontos de comida e as chances de arma e de armadura de cada tabela em ± 20% do alvo (a conta exata, pelos pesos).
7. **O balde e as sementes** só nas tabelas de comida (e nas misturas que as chamam).
8. O `SemBauTest` (a Terra): o `bonus_chest.json` é `minecraft:no_op`; as 3 receitas e os 3 avanços com o `fabric:load_conditions` falso.

## 5. Os números do gerador

(preenchido pelo `--lista`, abaixo, na passagem)

## 6. O contrato do `Vasculhar` (as Ruínas, `com.devilsden.ruinas.loot.Vasculhar`)

- `Vasculhar.usar(state, level, pos, player, hit, tabela, chance, formaAberta)` no `use` do bloco: no servidor, se o lugar ainda não foi
  vasculhado, decide pela `chance` (o sorteio da posição, com o sal próprio `SAL_DO_VASCULHAR`) se há algo, sorteia a tabela (a semente da
  posição e do mundo), solta até 3 pilhas pela face clicada e marca: passa à `formaAberta` (se não for nula) ou grava a posição no anexo do
  chunk (`devilsden_ruinas:vasculhados`) com o `chunk.setUnsaved(true)`. Devolve o `InteractionResult`; o aviso na barra ("Nada de útil.",
  "Já foi revirado.").
- `Vasculhar.vasculhar(...)` faz o mesmo e devolve o `Resultado` (ACHOU, NADA, JA_VASCULHADO), para quem quiser o próprio aviso ou som.
- `Vasculhar.jaVasculhado(level, pos)` e `Vasculhar.marcas(chunk)` para o censo e os testes.
- **A chance é de quem chama** (a da lista de cada frente); a tabela, da `TabelasDoLoot`.
- Os blocos que vasculham entram na tag `devilsden_ruinas:vasculhaveis` (cada mod no próprio `data/devilsden_ruinas/tags/blocks/`): o censo
  os conta.

## 7. O censo

`/dd loot censo RAIO NOME` (o dev; pelo `/dd loot` de hoje, sem mudar o registro): conta no MUNDO, chunk a chunk (gerando o que faltar, até
40 ms por tique), os baús, os baús com armadilha e os barris do jogo (a meta é 0, com o lugar e a tabela de cada um), os guardados por tipo
(com tabela e sem), os veículos (com tabela e sem: a etiqueta `LootTable` em qualquer profundidade da ficha), os vasculháveis (pela tag) e os
lugares já vasculhados (o anexo); escreve `saida/NOME/censo.csv` (um chunk por linha), `censo_baus.csv`, `censo.json` e o `PRONTO`.
**O contrato com a L2:** a tabela de um compartimento grava com a chave `LootTable` (e a semente com `LootTableSeed`), como o jogo.
