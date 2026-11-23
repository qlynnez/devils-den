# A lista da L2: os veículos guardam (a tabela por categoria e por tipo)

atualizado: 22/11/2026
cobre: a 1ª tarefa da frente L2 (o pacote 1, o clique e o contêiner; o pacote 2, o resto: a seção 3): a regra do lado do clique e do corte, os compartimentos de cada tipo (por trás e pela frente e pelo lado), a tabela da L0, os lugares da tela, a chance de ter loot (a Q37), o estado que esvazia, o sinal da tampa, a semente, o que fica fora com a razão; os tipos do pacote 2 com a proposta; as provas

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
    de 1/5 dela). ⛑ 21/11/2026 (a revisão independente da Alpha): o código tirava os 30 pontos também com a tampa aberta (a 2), além desta linha; agora segue a
    lista: a tampa só esvazia o compartimento dela, e os outros ficam com a chance do tipo (o `PlanoDoLootTest`: o porta-luvas do sedã
    com o porta-malas aberto, 30%);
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
  ⛑ 22/11/2026 (a B5 dos ajustes da Alpha; o dono: "o porta-malas do carro fica literalmente levitando"): a tampa do hatch aberta boiava
  (presa à dobradiça só pelo vidro); agora tem a moldura. O desenho do sinal é o do `TipoDeCarro.aberturaDaTampa`: o hatch do teto cortado
  não levanta a meia tampa (a abertura 0: a dobradiça foi com o teto), e o hatch com o teto pesado fica com a tampa fechada (proposta da
  B5). A ficha passa à porta aberta 2 do mesmo jeito (`docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-b5.md`).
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
  "Baú de entrega", "Banco", "Cabine", "Lona", "Rampa", "Shelter", "Xadrez". ⛑ 21/11/2026 (a revisão independente da Alpha): o título vai traduzido (o
  `Component.translatable` da chave `devilsden_carros.compartimento.<o título sem acento>`, por exemplo `porta_malas`), com os 27 títulos
  dos dois pacotes no `pt_br.json` e no `en_us.json` do Carros; o inglês é PROPOSTA, como o português ("Trunk", "Glove Box", "Truck
  Bed", "Cargo", "Passenger Area", "Cabin"...). O `TitulosDosCompartimentosTest` confere as duas línguas.
- **A tampa (o sinal 2):** o compartimento de trás dos que têm o bit `TAMPA` (o porta-malas, a caçamba, a carga da van, o armário da
  ambulância, o baú, a lona, a rampa) e o banco da moto (a tampa da moto é o banco). O bauleto, o baú de entrega e o shelter não mudam o
  desenho.

## 3. Os tipos do pacote 2 (a decisão do pacote 2, 20/11/2026)

A regra é a mesma da seção 1: entra todo tipo que tem um dentro. **Um dentro** é a cabine fechada (com ou sem o bit de porta: a cabine da
escada de embarque, do rebocador, da escavadeira, da pá carregadeira e do fora de estrada é desenhada fechada, com os vidros), o
compartimento desenhado (o salão, o porão, a cozinha de bordo, o cofre, os armários) ou a carga fechada que o acessório põe (as malas,
as caixas, o contêiner de porão, o baú). Fica fora o que não tem nada fechado, com a razão. Tudo é PROPOSTA do agente, salvo as
palavras do dono.

**O avião por seção, e o lado pela altura.** Cada seção é uma ficha; o clique num pedaço cai na seção DONA da célula (`acharMestre` com
a `Montagem.ganha`), e o compartimento é o dela. Nos tonéis, no nariz e na cauda dos jatos (o médio, o regional e o largo), a altura do
clique no modelo, contra o **piso da cabine** (do eixo da fuselagem: o médio −8 px, o regional −9, o largo −10; os `SOLEIRA` do
`lab/veiculos/_aviao.py`, `_jato_regional.py` e `_jato_largo.py`), diz **o porão** (abaixo: as zonas `BAIXO`) ou **a cabine de
passageiros** (acima: `CIMA`). O turbo-hélice não tem porão sob o piso (o piso a 0,7 m do fundo), e o tonel da asa dos jatos também
não (embaixo é a caixa da asa e o trem): só o de cima.

| tipo | o compartimento (a zona) | tabela, lugares, chance |
|---|---|---|
| os narizes dos jatos (JM, JR, JL) | a cabine (CIMA) e o porão da frente (BAIXO) | `veiculos/cabine` 5, 30%; `veiculos/bagageiro` 18, 35% |
| os tonéis A e B dos jatos | o bagageiro de mão (CIMA) e o porão (BAIXO) | `veiculos/bagageiro` 18, 40%; `veiculos/bagageiro` 27, 35% |
| o tonel da asa dos jatos | o bagageiro de mão (CIMA); embaixo, nada (a caixa da asa) | `veiculos/bagageiro` 18, 40% |
| as caudas dos jatos | a cozinha de bordo (CIMA) e o porão de trás (BAIXO) | `veiculos/cozinha_de_bordo` 9, 40%; `veiculos/bagageiro` 27, 35% |
| o turbo-hélice (TR): o nariz, os tonéis, a cauda | a cabine; o bagageiro; a cozinha de bordo (TODAS: sem porão) | `veiculos/cabine` 5, 30%; `veiculos/bagageiro` 18, 40%; `veiculos/cozinha_de_bordo` 9, 40% |
| a cabine do teco-teco (as duas) e a do bimotor | a cabine (TODAS: os bancos e as malas atrás deles) | `veiculos/cabine` 5, 35% |
| **fora** (25 seções): as asas, a deriva, o profundor e o motor de todas as famílias; a cauda do teco-teco e a do bimotor | as asas e a deriva são o combustível e a chapa; o motor é a máquina; o cone da cauda do monomotor e do bimotor é vazio | — |
| LOCOMOTIVA | a cabine (FRENTE, z < −92: o fim da cabine); atrás é a casa de máquinas | `veiculos/cabine` 5, 35% |
| VAGAO_FECHADO | a carga (TODAS: a porta que corre) | `carga/mercadoria` 27, 25% |
| VAGAO_DO_METRO | o salão (TODAS: o vagão por dentro da 3C) | `veiculos/bagageiro` 18, 30% |
| **fora**: o vagão-tanque, a gôndola, a plataforma | o tanque é líquido (a tampa de cima é a do enchimento); a gôndola e a plataforma são abertas (o minério e a sucata são desenho; o contêiner em cima é outro veículo) | — |
| CONTEINER_20 e CONTEINER_40 | a carga, pela porta de trás (TRAS: o último bloco e meio, z ≥ 24 e ≥ 73); a tampa | `carga/mercadoria` 27, 30% |
| CARRO_FORTE | o cofre (TRAS, ≥ −24; a tampa) e a cabine dos vigilantes (FRENTE); a lateral rasgada abre o cofre; o queimado é destroço | `veiculos/carro_forte` 9, 40%; `veiculos/viatura` 5, 30% |
| CAMINHAO_DE_LIXO | o compactador (TRAS, ≥ −40; a tampa: a boca de trás) e a cabine | `vasculhar/lixo` 9, 35%; `veiculos/cabine` 5, 25% |
| AMBULANCIA_DE_CAIXA | o armário do módulo (TRAS, ≥ −22; as folhas abertas e a porta de correr aberta deixam vazio) e a cabine | `veiculos/ambulancia` 9, 40%; `veiculos/cabine` 5, 30% |
| AUTO_ESCADA, AUTO_RESGATE, CCI_DO_AEROPORTO | os armários (TRAS: ≥ −48, ≥ −40, ≥ −52) e a cabine | `veiculos/bombeiro` 9, 35%, 40%, 35%; `veiculos/cabine` 5, 30% |
| PICAPE_DE_COMANDO | a caçamba (TRAS, ≥ 13; a tampa) ou, com a `caixa`, a caixa de ferramentas; a cabine | `veiculos/cacamba` 9, 20%; `veiculos/bombeiro` 9, 35%; `veiculos/cabine` 5, 30% |
| HATCH_SEM_TETO e SEDA_SEM_TETO | o porta-malas (TRAS, ≥ 21 e ≥ 18; a tampa: no hatch, desde 22/11/2026, só pela tela, a meia tampa não levanta) e o porta-luvas | `veiculos/portamalas` 9, 30% e 35%; `veiculos/cabine` 5, 20% |
| ONIBUS_ARTICULADO e a traseira dele | o salão (TODAS) | `veiculos/bagageiro` 18, 40% |
| AUTO_DE_LINHA_DO_METRO | a cabine (FRENTE, < −19) e, com as `caixas`, as caixas da plataforma | `veiculos/cabine` 5, 30%; `carga/mercadoria` 9, 25% |
| AUTO_DE_LINHA, REACH_STACKER, ESCAVADEIRA_HIDRAULICA | a cabine (TODAS: o corpo é a cabine; a do reach stacker e a da escavadeira ficam no meio) | `veiculos/cabine` 5, 30%, 25%, 20% |
| ESCADA_DE_EMBARQUE, REBOCADOR_DE_AVIOES, CAMINHAO_FORA_DE_ESTRADA, PERFURATRIZ | a cabine (FRENTE: < −34, < −30, < −38, < −14) | `veiculos/cabine` 5, 20% |
| PA_CARREGADEIRA | a cabine (TRAS, ≥ −6: a frente é a caçamba) | `veiculos/cabine` 5, 20% |
| TRATOR_DE_BAGAGEM | com a `cabine`, a cabine (TODAS); sem ela, fora (o banco aberto) | `veiculos/cabine` 5, 20% |
| CARRETA_DE_BAGAGEM, ESTEIRA_DE_PORAO | com as malas (`malas_*`), as malas (TODAS); sem elas, fora (vazia e aberta) | `veiculos/bagageiro` 9, 40% e 35% |
| CARRETA_DE_CONTEINER | com o `conteiner` (ou o `conteiner_aberto`: vazio), o contêiner de porão; com o `pallet`, o pallet (as caixas debaixo da rede); sem eles, fora | `veiculos/bagageiro` 18, 40%; `carga/mercadoria` 9, 25% |
| PALETEIRA | com as `caixas` ou os `sacos`, a carga do pallet (TODAS); sem eles, fora | `carga/mercadoria` 9, 20% |
| MOTO_DA_POLICIA | com o `bauleto`, o bauleto; sem ele, com um `alforje`, os alforjes (TODAS); sem os dois, fora (o banco não abre: os bits 0) | `veiculos/viatura` 5, 40% e 30% |
| BICICLETA_DEPENADA | com a `caixa` (ou a `caixa_aberta`: vazia), a caixa de entrega; sem ela, fora | `veiculos/entrega` 5, 40% |
| **fora** (as máquinas): a empilhadeira, o patinete, o gerador de solo, a carroça de catador, a bicicleta infantil | o banco aberto da empilhadeira; o patinete e a bicicleta (a cestinha é aberta) não têm um dentro; o gerador só tem o motor (as portas são do motor); a carroça é aberta, e o de dentro é o desenho (o papelão, as latinhas, a sucata) | — |
| PECA_CONTEINER (o contêiner de porão solto) | o contêiner (TODAS): a TELA, como o mesmo contêiner na carreta (ele é uma ficha de veículo, não um bloco miúdo) | `veiculos/bagageiro` 18, 40% |
| PECA_METADE_TRASEIRA e PECA_METADE_DIANTEIRA (o carro partido) | o porta-malas; o porta-luvas (TODAS) | `veiculos/portamalas` 9, 30%; `veiculos/cabine` 5, 20% |
| PECA_SHELTER (o shelter apeado) | o shelter (TODAS) | `veiculos/militar` 18, 45% |
| **fora** (27 peças): as rodas, as pernas, o truque, as portas, o capô, o para-choque, a frente, o teto, o painel, as poltronas, o escombro, as miudezas, os pneus, o motor, o radiador, as engrenagens, a barra, o motor de avião, o canopi, o tanque subalar, a pá do rotor, a pilha de patinetes | peça solta, sem nada fechado | — |

**O aberto é o vazio, também pelo acessório** (a regra do dono, o `plano.md` 3.0 item 8): o compartimento cujo desenho o acessório deixa
aberto nasce vazio (a chance 0): as folhas abertas e a porta de correr aberta da ambulância de caixa, o `conteiner_aberto`, a
`caixa_aberta`, a `lateral_rasgada` do carro-forte e, no pacote 1, o `van_armario_aberto` da ambulância, o `xadrez_porta_aberta` do
camburão e o `shelter_porta_aberta` e o `shelter_porta_no_chao` do shelter (o pacote 1 só via a tampa). **O destroço:** também o
carro-forte `queimado` (no máximo 7%).

**Os miúdos do Carros** (os `BlocoMiudo`; o `use` chama o `Vasculhar.usar` da L0: o clique solta até 3 pilhas e passa à forma aberta, ou
marca no anexo do chunk quando o desenho não tem forma aberta; a forma que já é aberta responde "Já foi revirado." sem sortear):

| miúdo | as formas (0, 1, 2) | a tabela, a chance | vira | já vazias |
|---|---|---|---|---|
| `mala` (a dos destroços de avião) | deitada, de pé, aberta | `vasculhar/roupa`, 30% | 2 | 2 |
| `mala_de_bordo` | de pé com o puxador, de pé, deitada | `vasculhar/roupa`, 30% | o anexo | — |
| `mala_grande` | de pé, deitada, aberta como concha | `vasculhar/roupa`, 35% | 2 | 2 |
| `mala_de_bordo_rachada`, `mala_grande_rachada` | de pé, deitada, estourada | `vasculhar/roupa`, 25% | 2 | 2 |
| `bolsa_de_viagem` | cheia, murcha, aberta com a roupa | `vasculhar/roupa`, 35% | 2 | 1 e 2 |
| `bolsa_de_resgate` | fechada, aberta com os bolsos, tombada | `vasculhar/remedio`, 30% | 1 | 1 |
| `carrinho_de_bordo` | fechado, com a porta aberta, tombado e espalhado | `vasculhar/comida`, 40% | 1 | 1 e 2 |
| `carrinho_de_bordo_enterrado` | de pé, inclinado, tombado (meio na areia) | `vasculhar/comida`, 25% | o anexo | — |
| `caixa_de_isopor` | fechada com a fita, aberta, quebrada | `vasculhar/comida`, 45% | 1 | 1 e 2 |
| `malote` | fechado, aberto e vazio, rasgado | `vasculhar/geral`, 35% | 1 | 1 e 2 |
| `estojo_de_violao` | fechado, aberto vazio, aberto com o violão | `vasculhar/geral`, 25% | 2 | 1 e 2 |
| **fora**: a chapa retorcida, o desencarcerador, as cédulas, o luminoso de táxi, a peça de bicicleta, o calço de roda, o rolo de mangueira, o cilindro de ar | não guardam nada (a ferramenta, a chapa, a nota solta, a peça) | — | — | — |

Os 12 que guardam entram na tag `devilsden_ruinas:vasculhaveis` (o `data/devilsden_ruinas/tags/blocks/vasculhaveis.json` do Carros): o
censo da L0 os conta.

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
- **O pacote 2, na conta** (a vaga leve, 20/11/2026: 20 casos verdes nas 4 classes): o `CompartimentosDoVeiculoTest` (os fora são só os
  63 sem um dentro; o avião pela altura em 2.070 cliques, com a seção de cabeça para baixo; os trens, os contêineres, as máquinas e as
  peças por trás e pela frente, com e sem o acessório; 1.420 cliques do pacote 2 em 5 rumos, de rodas e capotados), o
  `PlanoDoLootTest.oAbertoPeloAcessorioEsvazia` (o aberto pelo acessório e a porta arrancada, a chance 0 e nenhuma tabela em 500 lugares;
  o queimado, 7%; 642 compartimentos com as tabelas da L0 e a tela que cabe) e o `MiudosQueGuardamTest` (os 20 miúdos classificados; as
  tabelas do vasculhar; a forma aberta é uma das vazias; a tag).
- **O pacote 2, no trem** (o `GameTestsL2`): a cabine da locomotiva, a porta do contêiner de 40 e a carreta de contêiner ficam abertas 10 s
  com o jogador a mais de 5 blocos da ficha; o tonel do jato médio abre o porão (27) por um pedaço de baixo e o bagageiro (18) por um de
  cima; os miúdos vasculham uma vez (a forma aberta, a marca no anexo, a forma vazia, a chapa que não guarda).
- **O pacote 2, no jogo** (a rodada `alpha-l2p2`, o mundo `teste_alpha_l2p2`, 20/11/2026 10:58 a 11:04; os números na seção 5): a vitrine2 cheia por trás e pela frente (e por baixo e por
  cima); a locomotiva e o contêiner abertos 10 s pelo jogador de verdade; o sinal da porta do contêiner, do cofre e do compactador; os
  miúdos (40 de cada); o jato médio inteiro clicado por célula (a seção dona); a chance no pátio do aeroporto e no da ferrovia.

## 5. Os números

> ⛑ 21/11/2026 (a revisão independente da Alpha): a medida de 20/11 abaixo é de antes do conserto da tampa (o porta-luvas e a cabine dos veículos gerados
> com a tampa aberta, ~4% deles, tinham 30 pontos a menos); a conta do "esperado" do `/dd loot veiculos medir` segue o código.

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
  25,2% esperados** pelo tipo e pelo estado de cada um. Do pacote 2: as seções do jato médio (5 de 16), a carreta de bagagem com as malas
  (1 de 1), a carreta de contêiner com o contêiner ABERTO (0 de 1: o estado 0, o aberto pelo acessório no mundo), o pallet (0 de 1), a
  escada de embarque (0 de 3), o trator com a cabine (1 de 2). **O pátio da ferrovia não foi medido:** o `/dd ferrovia ir trem` não achou um
  pátio a até 6.000 blocos do aeroporto (o 2º medir repetiu o 1º); os trens estão provados na vitrine2 e no GameTest.

## 6. As propostas ao integrador

- **O lugar** ("o veículo de serviço na base dele, cheio do tipo"): passar o lugar ao `Estacionar.colocar` (um parâmetro a mais, com o de
  hoje como padrão) e marcar no `DeAntes` os da frente dos prédios (a delegacia, o hospital, o quartel); os arquivos `NaFrente`, `NaBase` e
  o `DeAntes` ficam fora da família C-g. A L2 enche a chance (45%) quando o lugar chegar.
- **O sinal da cabine:** abrir a cabine pelo lado poderia passar a ficha à porta aberta daquele lado (0 ou 1), como a tampa; o pedido só
  pede a tampa, e a ficha guarda uma porta aberta só (a última ganharia).
