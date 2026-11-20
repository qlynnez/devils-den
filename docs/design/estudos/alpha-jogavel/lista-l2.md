# A lista da L2: os veículos guardam (a tabela por categoria e por tipo)

atualizado: 20/11/2026
cobre: a 1ª tarefa da frente L2 (o pacote 1, o clique e o contêiner): a regra do lado do clique e do corte, os compartimentos de cada tipo (por trás e pela frente e pelo lado), a tabela da L0, os lugares da tela, a chance de ter loot (a Q37), o estado que esvazia, o sinal da tampa, a semente, o que fica fora com a razão; os tipos do pacote 2 com a proposta; as provas

> O que está aqui é **PROPOSTA do agente** (os compartimentos, os cortes, as chances, os lugares), salvo as palavras do dono:
> "qualquer tipo de veículo pode ter loot dentro dele" (`docs/design/03-alpha-jogavel.md:74`) e o loot "espadas, armadura e comida"
> (`:79`). Os ids das tabelas vêm da `TabelasDoLoot` da L0 (as Ruínas); nenhum id escrito à mão. Os fatos dos tipos (a categoria, os bits
> de porta, os acessórios, o perfil) são do `TipoDeCarro.java` do ramo `alpha-l0` (`2de36d7d`).

## 1. A regra

- **Quem entra:** todo tipo que tem um dentro (os bits `PORTA_ESQUERDA`, `PORTA_DIREITA`, `TAMPA`, ou o compartimento desenhado: o salão
  do ônibus, a lona do caminhão de tropa, o shelter). O que não tem um dentro fica fora, com a razão na tabela.
- **O lado do clique:** o ponto clicado, trazido ao espaço do modelo pela pose da ficha (`Postura.matriz`: o rumo, a inclinação, a
  rolagem; a mesma conta da `Pegada`), dá o `z` ao longo do comprimento (a frente no `z` menor). **Por trás** = o `z` do clique ≥ o
  **corte** do tipo (em pixels do meio); **pela frente e pelo lado** = abaixo do corte. O corte é o começo do trecho de trás do perfil (o
  porta-malas do sedã em 18, a caçamba da picape em 6), com pelo menos meio bloco de traseira (o hatch: 21, não 25); nos veículos de
  caixa inteira (a van, o caminhão-baú, a ambulância, o bombeiro, a moto, o blindado), **a metade de trás** (o corte 0). No caminhão-tanque
  (o civil e o militar), o corte é o fim da cabine: atrás é o tanque, sem compartimento (o clique ali não abre nada).
- **TODAS:** o tipo de um compartimento só, aberto de qualquer lado (o ônibus: o salão; o jipe e o helicóptero: a cabine).
- **A tela:** 5 lugares (o funil: `HopperMenu`), 9 (o 3 × 3: `DispenserMenu`), 18 (`ChestMenu` 9 × 2) ou 27 (`ChestMenu` 9 × 3). Nenhuma
  tabela dá mais pilhas que os lugares (o "menor" da L0: 5 nos veículos, 9 na carga).
- **O contêiner é nosso:** a tela vale enquanto o jogador está a até **8 blocos do ponto clicado** (guardado ao abrir), e não do bloco da
  ficha; os sons de abrir e de fechar e os eventos de jogo (`CONTAINER_OPEN`, `CONTAINER_CLOSE`, a escuta da criatura) saem do ponto
  clicado. O som pelo material: `SonsDosMateriais.abrir(Material.CHAPA)` e o `fechar` (a S0 enche; hoje, o do barril para todos).
- **O vazio do compartimento inteiro é da L2** (a chance de ter loot, de 15 a 45% pelo tipo; a Q37). Sem loot, o compartimento abre
  vazio (e guarda o que o jogador puser).
- **O estado esvazia** (a proposta da `pesquisa-loot.md` §5.6):
  - **o porta-malas aberto** na geração (a porta aberta 2): o compartimento atrás da tampa nasce vazio ("o aberto é o vazio");
  - **uma porta aberta ou faltando** (a 0 ou a 1): todos os compartimentos com 30 pontos de vazio a mais (a chance cai 0,30; nunca abaixo
    de 1/5 dela);
  - **o destroço** (sem as rodas: a carcaça do lixão; no pacote 2, a ferrugem 4 e 5 do avião, o carro-forte queimado): a chance no
    máximo 7% (93% vazio).
- **O lugar** (a viatura na delegacia, a ambulância no hospital): **não chega às 4 linhas do `Estacionar`** (o `veiculosDoChunk` junta a
  rua, as vagas e a frente dos prédios numa lista só; o `colocar` não sabe quem o chama). Hoje a tabela do tipo vale em todo lugar, e o
  militar sai sempre cheio do tipo (a tabela militar, a chance 45%). O "cheio na base" fica como proposta ao integrador (seção 6).
- **A semente:** a do mundo e a do bloco da ficha, com os sais da L2 (`0xA1FA_1201L` o lugar, `0xA1FA_1202L` o "tem algo",
  `0xA1FA_1203L` a semente da tabela). Nenhum sorteio da geração anda: a conta só lê a ficha (o tipo, os acessórios, as portas, as rodas)
  e a posição. O mesmo mundo dá o mesmo plano no mesmo veículo, gravado na geração ou na primeira abertura (o veículo de antes da L2).
- **O sorteio na abertura:** a tabela e a semente gravadas na ficha (a chave `LootTable` e a `LootTableSeed`, como o jogo); ao abrir, o
  `LootTable.fill` com o contexto CHEST, a origem no ponto clicado e o jogador (a sorte, o `THIS_ENTITY`). Depois, os itens.
- **O sinal:** abrir o compartimento atrás da tampa passa a ficha à porta aberta 2 (o desenho mostra a tampa aberta; a colisão não muda),
  se nenhuma porta estava aberta e a traseira não está amassada pesada (a regra do `Amassado.coerente`: a traseira pesada fecha a tampa).
- **Quebrar derrama:** o que o veículo tem cai no chão (o compartimento ainda fechado sorteia antes, como o baú do jogo).

## 2. Os tipos do pacote 1 (23)

Lugares: os da tela. Chance: a de ter loot (o vazio é o resto). "—": não há esse lado.

| tipo | por trás (corte em px) | tabela, lugares, chance | pela frente e pelo lado | tabela, lugares, chance |
|---|---|---|---|---|
| HATCH | o porta-malas (≥ 21) | `veiculos/portamalas`, 9, 40% | o porta-luvas e o banco | `veiculos/cabine`, 5, 30% |
| SEDA | o porta-malas (≥ 18) | `veiculos/portamalas`, 9, 45% | o porta-luvas e o banco | `veiculos/cabine`, 5, 30% |
| PICAPE | a caçamba (≥ 6) | `veiculos/cacamba`, 9, 20% | a cabine | `veiculos/cabine`, 5, 30% |
| VAN | a carga, a metade de trás (≥ 0) | `veiculos/portamalas`, 18, 45% | a cabine | `veiculos/cabine`, 5, 30% |
| PICAPE_DUPLA | a caçamba (≥ 13); com a `capota`, o porta-malas; com o `xadrez` (o camburão), o xadrez | `veiculos/cacamba` 9, 20%; `veiculos/portamalas` 9, 40%; `veiculos/viatura` 9, 40% | a cabine | `veiculos/cabine`, 5, 30% |
| POLICIA (a viatura) | o porta-malas (≥ 18) | `veiculos/viatura`, 9, 40% | a cabine | `veiculos/cabine`, 5, 30% |
| AMBULANCIA | o armário de trás (≥ 0) | `veiculos/ambulancia`, 9, 40% | a cabine | `veiculos/cabine`, 5, 30% |
| BOMBEIRO | os armários (≥ 0) | `veiculos/bombeiro`, 9, 40% | a cabine | `veiculos/cabine`, 5, 30% |
| ONIBUS | — | — | o salão, de qualquer lado (TODAS) | `veiculos/bagageiro`, 18, 45% |
| CAMINHAO_BAU | o baú, a metade de trás (≥ 0) | `carga/mercadoria`, 27, 15% | a cabine | `veiculos/cabine`, 5, 25% |
| CAMINHAO_TANQUE | fora: o tanque é líquido (≥ −48) | — | a cabine (< −48) | `veiculos/cabine`, 5, 25% |
| CAMINHAO_ABERTO | a caçamba (≥ −33); com os `caixotes` ou a `lona`, a carga | `veiculos/cacamba` 9, 20%; `carga/mercadoria` 27, 25% | a cabine | `veiculos/cabine`, 5, 25% |
| BASCULANTE | a caçamba (≥ −36) | `veiculos/cacamba`, 9, 15% | a cabine | `veiculos/cabine`, 5, 25% |
| MOTO | com o `bau`, o bauleto; com a `entrega`, o baú de entrega (≥ 0) | `veiculos/bauleto` 5, 40%; `veiculos/entrega` 5, 45% | o banco (a tampa; de qualquer lado sem o baú) | `veiculos/cabine`, 5, 25% |
| BICICLETA | fora: nada abre (os bits 0); a cesta é aberta | — | — | — |
| JIPE | — | — | a cabine, de qualquer lado (TODAS) | `veiculos/militar`, 9, 45% |
| CAMINHAO_MILITAR | a carroceria com a lona (≥ −34) | `veiculos/militar`, 18, 45% | a cabine | `veiculos/militar`, 5, 35% |
| BLINDADO | a rampa, a metade de trás (≥ 0) | `veiculos/militar`, 18, 45% | fora: só a rampa abre (a tampa) | — |
| HELICOPTERO | — | — | a cabine, de qualquer lado (TODAS) | `veiculos/militar`, 9, 45% |
| CACA | fora: os bits 0; o canopi de um lugar, sem um dentro | — | — | — |
| CAMINHAO_TANQUE_MILITAR | fora: o tanque (≥ −36) | — | a cabine (< −36) | `veiculos/militar`, 5, 35% |
| CAMINHAO_COM_SHELTER | com o `shelter`, a porta do shelter (≥ −34); sem ele, nada (a carroceria vazia) | `veiculos/militar`, 18, 45% | a cabine | `veiculos/militar`, 5, 35% |
| REBOQUE_MILITAR | fora: os bits 0 (o reboque é a plataforma; o plano, 2.2: "o caça e o reboque não") | — | — | — |

- **As telas por compartimento:** "Porta-malas", "Porta-luvas", "Caçamba", "Carga", "Salão", "Armário", "Armários", "Baú", "Bauleto",
  "Baú de entrega", "Banco", "Cabine", "Lona", "Rampa", "Shelter", "Xadrez".
- **A tampa (o sinal 2):** o compartimento de trás dos que têm o bit `TAMPA` (o porta-malas, a caçamba, a carga da van, o armário da
  ambulância, o baú, a lona, a rampa) e o banco da moto (a tampa da moto é o banco). O bauleto, o baú de entrega e o shelter não mudam o
  desenho.

## 3. Os tipos do pacote 2 (a proposta para a costura; o pacote 2 decide e mede)

| categoria | os fatos (os bits do `TipoDeCarro`) | a proposta |
|---|---|---|
| AVIAO (48 seções) | só o nariz e a cabine têm portas (3); os tonéis, a cauda, as asas, a deriva, o profundor e o motor, 0 | o porão e o bagageiro de mão nos tonéis (`veiculos/bagageiro`, 18), a cozinha de bordo na cauda (`veiculos/cozinha_de_bordo`, 9), a cabine no nariz (`veiculos/cabine`, 5); as asas, a deriva, o profundor e o motor fora; o destroço e o queimado (a ferrugem 4 e 5) no máximo 7% |
| TREM | a locomotiva 3; o vagão fechado 3 (a porta que corre, 36 px); o tanque 4 (a tampa de cima); a gôndola, a plataforma e o vagão do metrô 0 | a cabine da locomotiva; a carga do vagão fechado (`carga/mercadoria`, 27); o tanque, a gôndola e a plataforma fora (líquido e aberto); o vagão do metrô, se o desenho tiver o salão |
| CARGA (contêiner de 20 e de 40) | 4 (a porta de lado) | a carga (`carga/mercadoria`, 27) pela porta |
| MAQUINA (32) | com bits (15): o reach stacker 1 e a perfuratriz 1 (a porta da cabine), o auto de linha 3, o caminhão de lixo 7, a ambulância de caixa 3, o hatch e o sedã sem teto 4, o carro-forte 7, o auto-escada 3, o auto-resgate 3, a picape de comando 7, o CCI 3, o articulado 3 e a traseira dele 7, o auto de linha do metrô 3; os outros 17, 0 (a empilhadeira, a escada de embarque, o trator e a carreta de bagagem, a paleteira, a moto da polícia, o patinete, o fora de estrada, o gerador de solo, o rebocador, a esteira de porão, a escavadeira, a pá carregadeira, a carroça, a bicicleta depenada, a carreta de contêiner, a bicicleta infantil) | uma por uma, pelos bits: o carro-forte (`veiculos/carro_forte`, o malote), o articulado (o salão), os de bombeiro e de resgate, a ambulância de caixa, a picape de comando como a viatura; a moto da polícia (os bits 0, mas o baú da polícia: a viatura, se o desenho tiver); as de pátio sem um dentro, fora |
| PECA (31) | todas 0 | fora; o contêiner de porão vasculha (o `Vasculhar`); a metade traseira do carro partido e o shelter solto, candidatos (o dono decide) |
| os miúdos do Carros | a mala, as bolsas, a caixa de isopor, o carrinho de bordo, o estojo, o malote (`BlocoMiudo`, a FORMA 2 é a aberta) | vasculham pelo `Vasculhar` da L0 (o clique solta de 1 a 3 itens e passa à FORMA aberta) |

## 4. O que o teste confere (e o jogo mede)

- **O lado do clique** (`CompartimentosDoVeiculoTest`, conta pura): cada tipo do pacote 1, os 4 rumos e um rumo torto (37°): o clique na
  traseira dá o compartimento de trás (ou o TODAS, ou nada), o da frente e do lado dá o da frente; o caminhão-tanque não abre atrás; o
  blindado não abre na frente; a moto sem baú abre o banco de qualquer lado; os fora não abrem nada.
- **O plano** (`PlanoDoLootTest`): toda tabela é um id da `TabelasDoLoot` e os lugares ≥ o menor dela; a chance de 15 a 45% em todo
  compartimento; a média de 20.000 lugares bate a chance (± 0,015); o estado esvazia (a tampa aberta, a porta, o destroço); a semente é do
  lugar (o mesmo mundo e a mesma posição, o mesmo plano); os sais são da faixa da L2 e diferentes.
- **O pacote do chunk sem os itens** (`FichaSemLootTest`): a ficha do disco tem a etiqueta `loot`; o `getUpdateTag` (o que vai ao cliente
  no pacote do chunk e na atualização) não.
- **O GameTest** (`GameTestsL2`, no trem): abrir a traseira do ônibus e a do caminhão-baú por trás, com o jogador a mais de 5 blocos do
  bloco da ficha, e a tela fica aberta 10 s; longe do ponto, ela fecha; o `getUpdateTag` sem a etiqueta com o compartimento aberto.
- **No jogo** (a rodada `alpha-l2`, o mundo `teste_alpha_l2`, a semente 20261003): abrir o porta-malas e o porta-luvas de um de cada
  categoria do pacote 1 (a vitrine), a moto (o banco e o bauleto), a tela que não fecha a 10 s, o sinal da tampa, o quebrar que derrama, e
  a chance medida nos veículos de uma metrópole contra a desta lista.

## 5. Os números

**20/11/2026, a rodada `alpha-l2`** (o mundo `teste_alpha_l2`, a semente 20261003, "criando o mundo" no log; o worktree da L2, o ramo
`alpha-l2`; 0 "Invalid rotation" e 0 "Failed to load model"):

- **A vitrine cheia** (um de cada tipo do pacote 1 e as variações; todo compartimento com a tabela), cada um aberto por trás e pela frente
  pelo mesmo caminho do clique: **47 aberturas em 54 cliques**, cada uma no compartimento da seção 2 e na tela dos lugares dela (o funil
  de 5, o 3 × 3 de 9, o baú de 18 e de 27). Os 7 cliques que não abrem são os da lista: a traseira do caminhão-tanque e a do tanque
  militar, a frente do blindado, a bicicleta e o reboque (por trás e pela frente). O sinal: todo compartimento atrás da tampa passou a
  ficha da porta aberta -1 a 2 (o bauleto, o baú de entrega, o shelter, o salão e as cabines de qualquer lado não mexem na porta). A carga
  do caminhão-baú deu 45 itens em 6 pilhas; a dos caixotes, 26 em 9; as caçambas, nada (a tabela da L0 é quase sempre vazia).
- **A tela não fecha sozinha:** o jogador de verdade abriu a traseira do ônibus a 6,7 blocos do bloco da ficha e a do caminhão-baú a
  6,0 blocos (os dois além da caixa de 5 do `ContainerOpenersCounter`), e 10 s depois a tela era a mesma, com o `stillValid` verdadeiro
  (a 1,25 bloco do ponto clicado).
- **Quebrar derrama:** o sedã com 2 itens no porta-malas, quebrado, deixou cair 2; a ficha saiu.
- **A chance no mundo:** o centro da metrópole em (-2720, -4573), 441 chunks carregados: 138 veículos, 185 compartimentos do pacote 1,
  **51 com loot (27,6%) contra 25,6% esperados** pelo tipo e pelo estado de cada um (a conta do `PlanoDoLoot.chance`). Os maiores: o hatch
  (31: o porta-malas 13, o porta-luvas 6), a moto (37: o banco 13; o bauleto em 10 delas, 3 com loot) e o sedã (17: 6 e 3).
- **Na conta** (a vaga leve, 20/11/2026): o `CompartimentosDoVeiculoTest` (460 cliques: os 23 tipos, 5 rumos, de rodas e capotados), o
  `PlanoDoLootTest` (a chance de 20.000 lugares a até 0,006 da lista; 196 compartimentos com os acessórios) e o `FichaSemLootTest` (a
  ficha do disco com 18 chaves, a do cliente com 17: o loot fica no disco), verdes; o `SaisTest` do dev verde (209 sais, nenhum repetido
  novo).

## 6. As propostas ao integrador

- **O lugar** ("o veículo de serviço na base dele, cheio do tipo"): passar o lugar ao `Estacionar.colocar` (um parâmetro a mais, com o de
  hoje como padrão) e marcar no `DeAntes` os da frente dos prédios (a delegacia, o hospital, o quartel); os arquivos `NaFrente`, `NaBase` e
  o `DeAntes` ficam fora da família C-g. A L2 enche a chance (45%) quando o lugar chegar.
- **O sinal da cabine:** abrir a cabine pelo lado poderia passar a ficha à porta aberta daquele lado (0 ou 1), como a tampa; o pedido só
  pede a tampa, e a ficha guarda uma porta aberta só (a última ganharia).
