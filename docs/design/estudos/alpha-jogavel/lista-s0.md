# A lista da S0: o material de cada bloco e o som de cada material

atualizado: 20/11/2026
cobre: a 1ª tarefa da frente S0 (o som de cada material), escrita pelo pacote 1 e fechada pelo pacote 2: os 16 materiais do núcleo com o SoundType gravado no SonsDosMateriais, o tom e o volume, os blocos de cada um (a decoração, as Ruínas e o Carro, contados na tabela gerada), o que os testes conferem, as camadas finas na tag do passo e as dúvidas para o dono (a Q39)

> O que está aqui é **PROPOSTA do agente**, salvo as palavras do dono: "blocos metálicos [...] barulhos metálicos. Blocos e decorações de
> madeira vão fazer barulho de madeira" (`docs/design/03-alpha-jogavel.md:87-89`). A fonte das contagens é a tabela gerada
> `lab/materiais_da_decoracao.tsv` (o `lab/materiais_da_decoracao.py`, 20/11/2026, no main `055ac8d3` mais o ramo `alpha-s0p1`); o
> SoundType de cada material é o do pedido (`pedidos/S0.md`, a seção 4, o pacote 2, item 1), gravado pelo pacote 2 no `SonsDosMateriais`
> (20/11/2026); os nossos, o vidro, o plástico e a borracha mudaram do ponto de partida pela medida do `lab/som_dos_materiais.py` (o doc 23,
> a seção "O som medido").

## 1. Os materiais

"Móveis" = os 282 móveis da decoração, pelo material da variante 0; "variantes" = as 1.184 variantes desenhadas (o material pode mudar com
a variante em 39 móveis). As Ruínas (251 blocos) e o Carro (22) contam o bloco uma vez (o de material no estado, pelo 1º valor).

| material | o SoundType (gravado) | o volume e o tom | móveis (variantes) | Ruínas | Carro | exemplos |
|---|---|---|---|---|---|---|
| `ACO_PESADO` | NETHERITE_BLOCK | os do jogo (1 e 1) | 13 (59) | 22 | 1 | o fogão industrial, o armário de armas, o cofre, o torno, o trilho, a viga, o desencarcerador |
| `CHAPA` | COPPER | os do jogo | 79 (374) | 86 | 6 | o arquivo e o armário de aço, a geladeira, o fogão, a gôndola, as placas, o poste, o carro |
| `GRADE` | CHAIN | os do jogo | 3 (15) | 7 | 0 | a grade e a porta de cela, o carrinho de compras, o alambrado, a concertina |
| `METAL_MIUDO` | LANTERN | os do jogo | 11 (52) | 6 | 1 | o castiçal, o suporte de soro, a cadeira de rodas, o tripé, o vergalhão, a peça de bicicleta |
| `MADEIRA` | WOOD | os do jogo | 36 (109) | 16 | 1 | a mesa de escritório, o guarda-roupa, as camas, o poste de madeira, a porteira |
| `MADEIRA_LEVE` | BAMBOO_WOOD | os do jogo | 4 (11) | 3 | 0 | a banca de caixotes, o cesto de vime, o quadro de cortiça, o pallet, o tapume de compensado |
| `MADEIRA_VELHA` | NETHER_WOOD | os do jogo | 4 (10) | 0 | 0 | o banco de igreja, o altar, o ambão, o confessionário |
| `TECIDO` | WOOL | os do jogo | 26 (125) | 20 | 6 | o sofá, a poltrona, a cortina, a mochila, o toldo, a lona, a bolsa de viagem |
| `CERAMICA` | DECORATED_POT (o rachado não entrou: um material por bloco) | os do jogo | 4 (8) | 5 | 0 | a privada, a pia, o vaso, os cacos de louça, a telha, o azulejo, o isolador |
| `VIDRO` | nosso: o GLASS com o passo do GLASS_BREAK (o do jogo pisa a pedra) | 0,4 e 1 (a ouvir) | 8 (34) | 7 | 0 | o balcão de vidro, o box, o espelho, as garrafas, a vidraça |
| `PLASTICO` | nosso: os do SCAFFOLDING (a pesquisa partia do BAMBOO_WOOD no tom 1,2) | 0,9 e 1,1 (a ouvir) | 48 (185) | 9 | 6 | a cadeira de plástico, as malas rígidas, o cone, a bombona, a TV, o orelhão |
| `PAPEL` | nosso: o `BOOK_PAGE_TURN` no passo e no quebrar, o `BOOK_PUT` no pôr e no cair, o `UI_CARTOGRAPHY_TABLE_TAKE_RESULT` no bater | 1 e 1 (a ouvir) | 20 (82) | 3 | 1 | a papelada, os jornais, a caixa de papelão, o cartaz colado, as cédulas |
| `BORRACHA` | nosso: os do MUD_BRICKS (o passo do PACKED_MUD mede -58 dBA e sumiria) | 1 e 0,85 (a ouvir) | 5 (24) | 5 | 0 | os pneus, o pneu pintado, o toco de cabo, a correia da mineradora |
| `ENTULHO` | STONE; o "fica" segue no de antes (GRAVEL, SAND) | os do jogo | 14 (62) | 62 | 0 | o entulho, o asfalto, o concreto, o reboco, a calçada, o lastro, a pia batismal |
| `SACO` | nosso: o passo, o bater e o cair da lã; o quebrar `BUNDLE_DROP_CONTENTS`, o pôr `BUNDLE_INSERT` | 1 e 1,1 (a ouvir) | 7 (34) | 0 | 0 | os sacos de lixo, a sacola rasgada, o filme da caixa embalada |
| `METAL_AGUDO` | METAL (o de antes) | 1 e 1,5 | 0 | 0 | 0 | nenhum: fica só na regra de antes (`MateriaisDaMobilia.deHoje`) |

- **Os eventos citados existem no 1.20.1** (`python lab/fonte_mc.py --busca`, 20/11/2026): `BOOK_PAGE_TURN` e `BOOK_PUT` (`SoundEvents.java:171-172`),
  `UI_CARTOGRAPHY_TABLE_TAKE_RESULT` (`SoundEvents.java:1328`), `BUNDLE_INSERT` (`SoundEvents.java:201`), os `SCAFFOLDING_*`
  (`SoundEvents.java:1104-1108`), os `MUD_BRICKS_*` (`SoundEvents.java:773-777`). **Nenhum foi ouvido no jogo:** o pacote 2 mediu a fonte
  (o `lab/som_dos_materiais.py`: o centroide e o nível ponderado A de cada passo, todos na faixa dos passos do jogo, nenhum igual a outro);
  a rodada de som (o `andar` da E1, o WAV) e o ouvido do dono decidem.
- **O "fica" das Ruínas e do Carro:** 116 blocos já soam o material deles (a pedra do asfalto, o cascalho do lastro, a lã do toldo, o
  vidro da vidraça): o pacote 2 não troca o `.sound(...)`, só põe o bloco na tag do material. O `ENTULHO` é o único material com mais de
  um SoundType: o asfalto segue STONE, o lastro segue GRAVEL, o furo da malha segue SAND.
- **O material no estado** (o `getSoundType(BlockState)` do pacote 2): o tapume (o compensado, o zinco), a escada prolongável (o alumínio,
  a madeira), a tabela de basquete (o compensado, o acrílico, a chapa), o fardo de reciclável (o papelão, o PET, a lata, o filme, a
  sucata), o pilarete (o aço; o frade de concreto nas formas 5 a 9), a tampa de bueiro (o ferro fundido, a grelha, o concreto) e o calço de
  roda (a madeira, o plástico, a borracha).
- **A troca de família** (o que "soa errado" hoje, o levantamento §2.3 estimou 154): **137 dos 282 móveis** saem da família do som de
  hoje (o METAL que não é metal, a WOOD que não é madeira); os outros mudam só dentro da família (o metal de hoje, a pedra no tom 1,5, vira
  a chapa, o aço pesado, a grade ou o metal miúdo).

## 2. O que o teste confere (o `lab/test_materiais_da_decoracao.py`, 26 casos)

| a prova | o mínimo e o teto |
|---|---|
| todo móvel, em toda variante (de 0 a n, sem buraco, até 16), tem um dos 16 materiais, nunca o `METAL_AGUDO` | 282 móveis na ordem do enum |
| a conta sem certeza (a nota do 1º abaixo de 0,5, ou a margem para o 2º abaixo de 0,15) tem o ajuste do agente ou a dúvida do dono | 0 sem decisão |
| toda textura dos modelos tem classe de material | 0 "indefinido" |
| nenhum metal com nome de vidro, louça, cerâmica, plástico, pneu, garrafa, espelho, papel, sofá, colchão ou saco | 0 |
| todo material (menos o `METAL_AGUDO`) tem pelo menos um bloco | **um zero é defeito** |
| os 16 de referência (a mesa de escritório é madeira, a geladeira é chapa, o sofá é tecido...) | 16 de 16 |
| os ajustes, as dúvidas e a tabela de fora apontam para o que existe | — |
| as Ruínas (≥ 251) e o Carro (≥ 22) cobertos; o carro é chapa; o `plastico()` das Ruínas soa plástico | — |
| o material no estado cobre todos os valores da propriedade | — |
| o `.tsv` em dia; o bloco Java gravado e lido de volta igual, o resto do arquivo intacto | — |

## 3. As camadas finas (a tag do passo, o pacote 2)

O modelo de até 2 px de altura (a variante 0; `--camadas`): a papelada, as garrafas quebradas, o tapete sujo, o lixo espalhado, o lixo e a
papelada na laje, o jornal no chão, os cacos de vidro, os papéis espalhados, os livros caídos, o colchão no chão, as prateleiras caídas, as
revistas, os remédios espalhados, a faixa-guia no piso, a embalagem de comida, o objeto perdido, as cédulas espalhadas, a mangueira
estendida, as roupas no chão, o forro caído e os cacos de louça (22). **O pacote 2 pôs as 22 na tag `minecraft:combination_step_sound_blocks`**
(a camada soa junto com o piso, que soa abafado; nenhuma é de entulho, a regra que deixa de fora o próprio piso), com o som delas certo: os
cacos e as garrafas estalam (o vidro nosso). E 4 das Ruínas, de 1 a 2 px no chão: a manta de PEAD do aterro, o lixo do acampamento, a rede
de camuflagem e os miúdos do pátio. A tinta no chão (a pintura, a vaga, a faixa) fica de fora.

## 4. As dúvidas para o dono (a Q39)

Só o que a conta e o agente não decidem. Cada uma tem o padrão, que já vale até a resposta; trocar é mudar uma linha no script e rodá-lo de
novo.

| | a pergunta | o padrão | os blocos |
|---|---|---|---|
| Q39.1 | As camas (a de casal, a de solteiro, a hospitalar, o beliche), as macas e a mesa cirúrgica: soam a armação (a madeira ou o metal, como a cama do Minecraft soa madeira) ou o colchão (o pano)? | a armação | 7 móveis |
| Q39.2 | A mesa de escritório e a mesa de baia: soam o tampo de madeira, não o pé de aço nem o pano da divisória? | o tampo (madeira) | 2 móveis |
| Q39.3 | O couro e o estofado (o sofá, a poltrona, as cadeiras do diretor, do cabeleireiro e do dentista, a mala de couro dos destroços e os coturnos): soam pano (o som da lã do jogo), já que o jogo não tem som de couro? | pano | 5 móveis e 2 blocos |
| Q39.4 | A TV de tubo: soa o plástico da carcaça ou a madeira do móvel dela? | o plástico | 1 móvel |
| Q39.5 | A telha dos telhados e o azulejo do metrô: soam cerâmica (o som do vaso do jogo), não pedra como hoje? | cerâmica | 4 blocos |

## 5. O que os testes do pacote 2 conferem

| a prova | o teste |
|---|---|
| o Java das Ruínas e do Carro declara o material da tabela (o `.sound(...)` e o `SomDoEstado`, valor a valor) | `lab/test_materiais_da_decoracao.py` (o `--conferir`) |
| nenhum bloco nosso soa o METAL de antes (nenhum `SoundType.METAL` no Java da decoração, das Ruínas e do Carros) | idem |
| as tags `som/*` e a do passo em dia; todo bloco na tag do material dele; toda tag com bloco | idem |
| toda variante de todo móvel com o material da tabela, nenhuma no `METAL_AGUDO` | `MateriaisDaMobiliaTest` (a decoração) |
| todo material com o SoundType, o abrir e o fechar; o metal no metal gravado do jogo, a madeira na madeira; os nossos em `static final`; os 15 SoundTypes diferentes | `lab/test_som_dos_materiais.py` |
| o passo de cada material diferente dos outros e na faixa dos passos do jogo (medido na fonte) | idem |
| o material no estado: um por valor da propriedade, de 0 ao máximo | `SomDoEstadoTest` (o núcleo) |
