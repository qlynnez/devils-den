# As ideias da equipe indústria e mineração (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 ideias novas da equipe industria_mineracao para a decoração parte 3: o maquinário de cada planta do distrito industrial (a metalúrgica, a química, os silos, a subestação, o armazém), as esteiras e as máquinas de processamento, os cômodos que faltam na indústria (o laboratório, o vestiário) e a MINERADORA nova (o lugar, a cava, a britagem, as pilhas, a oficina, o escritório e os 5 veículos pedidos), cada uma com as variações, a raridade, o porquê, a novidade conferida contra o inventário e a dependência. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, [[01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a parte 3 é "focada em
expansão" ("explore mais recursos e conceitos que não apareceram nas duas primeiras versões"); nas áreas dele, "as indústrias: o
maquinário específico, as esteiras e as máquinas de processamento" e, além da decoração, "as mineradoras no mapa, com veículos próprios"
e "a chance de aparição igual à dos terrenos sanitários". **Tudo o que segue é proposta do agente** (os nomes, as formas, os números),
para o juiz e o dono revisarem. A base é o [[inventario]] desta pasta (o que já existe em 17/10/2026).

## Como ler

- As siglas dos estados são as do inventário (1.2 e 1.4): **IGT** inteiro, gasto e tombado; **IG** inteiro e gasto; **D** dois blocos;
  **A** alto (até ~29 px, a colisão de 2 blocos); **P** passável; **SC** sem colisão; **PA** na parede; **CIMA**, **TETO**, **VAR** e
  **EMP** as capacidades da parte 2.
- **Onde mora o bloco:** o que fica AO AR nos pátios e nas obras (a bobina, o carretel, a válvula, o pneu gigante) é bloco das Ruínas, posto
  pelo desenho da obra (o `Material` e o `Desenhos`); o que fica dentro é da decoração; o mesmo objeto nos dois mora nas Ruínas e a
  decoração o empresta (o EMP): um desenho por objeto real (inventário 5.1).
- **A regra do raro** (inventário 5.1): cada item em 20 a 60% dos cômodos do ambiente dele (um pouco mais o que define a sala), a cena com
  λ ≤ 0,5 por caminhada de 10 km e no máximo uma por prédio. O distrito industrial está em ~1/3 das metrópoles e a mineradora estaria em
  31% (a do aterro): as cenas daqui ficam muito abaixo do teto.
- **As regras firmes valem em tudo:** nenhuma palavra, letra nem logo (só as listras, os pictogramas e os números pintados); arte 16 × 16
  por código; sem água, líquido, fogo nem lava (o seco, o vazio, o queimado estático); nada aceso; sem bicho; **sem minério nenhum** (a
  mineradora é de rocha: a pedra, a brita, o pó de pedra, o rachão); armas fora; a lore intocável; nada com cara de padrão (cada detalhe é
  uma chance por objeto, com a forma e o lugar sorteados).

**As contas:** 40 ideias (1 capacidade, 23 blocos, 2 objetos pequenos, 2 variantes, 3 cenas, 5 estruturas, 4 veículos), que somam **45
blocos novos** (contando as peças de cada ideia: o posto de solda são 3, a cava são 3...), 4 tipos novos de veículo, 2 conjuntos de extras
de veículo de hoje (a haste da picape, a aspersão do caminhão-tanque), 1 estado novo (a porta-pallet), 1 cor nova (o armário de
veneziana) e **6 ambientes novos** (a usinagem, o envase, o ensacamento, o laboratório, o vestiário, a oficina da mina).

## A lista

| # | id | o quê | tipo | onde | raridade |
|---|---|---|---|---|---|
| 1 | galpao_pela_planta | o galpão pela planta (a indústria por dentro) | capacidade | os galpões dos lotes de metalúrgica, química e silos | todo galpão de planta |
| 2 | torno_mecanico | o torno parado e o cavaco no chão | bloco | usinagem; oficina da mina; mecânicas grandes | comum na usinagem, raríssimo fora |
| 3 | prensa_excentrica | a prensa de estampar com o volante | bloco | usinagem | ocasional (35%) |
| 4 | posto_de_solda | a cortina, a máquina de solda e o carrinho de oxicorte | bloco | usinagem; oficina da mina; mecânicas | ocasional (40%) |
| 5 | bobina_de_aco | a bobina de aço e a pendurada no gancho da ponte rolante | bloco | pátios e galpões da metalúrgica; armazém | comum no pátio; a pendurada rara |
| 6 | fardo_de_sucata | o cubo de sucata prensada com as cores dos carros | bloco | pátio de sucata; oficina da mina | ocasional (40%) |
| 7 | esteira_de_roletes | a esteira de roletes (a linha no chão) | bloco | usinagem, envase, ensacamento, armazém | comum nas salas de planta |
| 8 | trecho_de_correia | o trecho de correia (as esteiras longas) | bloco | mineradora; silos; alto-forno | comum na mina e nos silos |
| 9 | bomba_centrifuga | a bomba com o motor | bloco | química (envase, casa de bombas); fundo da cava | comum na química |
| 10 | valvula_de_volante | a válvula de volante (o barrilete) | bloco | química; caixa d'água; casa de bombas | comum na química |
| 11 | contentor_e_bombona | o contentor IBC e a bombona | bloco | envase; doca; pátio | comum no envase |
| 12 | reator_de_agitacao | o reator com o agitador | bloco | envase | ocasional (35%) |
| 13 | bancada_de_laboratorio | o laboratório: a bancada e a capela | bloco | laboratório novo (distrito e mina) | sala rara (30 a 40%) |
| 14 | ensacadeira | a ensacadeira de bica | bloco | ensacamento | ocasional (50%) |
| 15 | miudos_dos_silos | o saco de cimento empedrado e a caneca caída | objeto_pequeno | pé dos silos; ensacamento | comum nos silos, nunca fora |
| 16 | tombador_de_caminhao | o tombador parado no alto | estrutura | lote de silos de grãos | ocasional; com o caminhão, raro |
| 17 | chave_seccionadora | a seccionadora de lâminas abertas | bloco | pátio das subestações | comum nas grandes |
| 18 | banco_de_baterias | o banco de baterias | bloco | casa de comando; sala de controle | ocasional (60%) |
| 19 | carretel_de_cabo | o carretel de cabo | bloco | pátios das subestações e dos lotes; mina | ocasional (25 a 40%) |
| 20 | saque_do_cobre | o saque do cobre | cena | subestações do distrito | rara (~1 em 3 distritos) |
| 21 | porta_pallet_desabado | a porta-pallet com o andar caído e o dominó | variante | galpões; estoque do mercado | ocasional; o dominó raro |
| 22 | relogio_de_ponto | o relógio de ponto e o porta-cartões | bloco | entrada do distrito; escritório da mina | ocasional (um por obra) |
| 23 | placa_de_seguranca | as placas só com o pictograma | bloco | indústria, mina, subestações, aterro | comum na indústria |
| 24 | epis_largados | as botas, o capacete, as luvas, o protetor | objeto_pequeno | vestiário; galpões; mina ao ar | comum no vestiário, raro ao ar |
| 25 | banco_de_vestiario | o vestiário: o banco com o cabideiro | bloco | vestiário novo (distrito e mina) | sala em 40 a 55% |
| 26 | turno_interrompido | o turno interrompido | cena | galpões de planta; sala de controle; oficina da mina | rara (~1 em 8 distritos) |
| 27 | mineradora | a mineradora (o lugar novo) | estrutura | a franja das metrópoles | a do aterro: 31% das metrópoles |
| 28 | cava_em_bancadas | a cava em bancadas, a leira e os blocos de rocha | estrutura | mineradora | uma por mina |
| 29 | britador_primario | o britador de mandíbulas e o rompedor | estrutura | mineradora | um por mina |
| 30 | peneira_vibratoria | a peneira vibratória e a torre de peneiramento | bloco | mineradora | 1 a 3 por mina grande |
| 31 | pilhas_de_brita | as pilhas cônicas e o silo de expedição | estrutura | mineradora | comum na mina, nunca fora |
| 32 | pneu_gigante | o pneu gigante (e o meio pneu de marco) | bloco | oficina e estradas da mina | ocasional (2 a 5 por mina) |
| 33 | cacamba_solta_e_dentes | a caçamba de escavadeira solta e os dentes | bloco | oficina e cava | ocasional (70% das minas) |
| 34 | mapa_da_cava | o mapa topográfico na parede | bloco | escritório da mina | um por mina (60%) |
| 35 | malha_de_furos | a malha de furos que nunca foi detonada | cena | topo de uma bancada | rara (25% das minas) |
| 36 | caminhao_fora_de_estrada | o caminhão fora de estrada | veiculo | mineradora | 2 a 6 por mina |
| 37 | escavadeira_hidraulica | a escavadeira de esteiras | veiculo | mineradora | 1 a 3 por mina |
| 38 | pa_carregadeira | a pá carregadeira de rodas | veiculo | mineradora | 1 a 2 por mina |
| 39 | perfuratriz | a perfuratriz de bancada | veiculo | mineradora | 1 por mina |
| 40 | caminhao_pipa | o caminhão-pipa VAZIO | variante | mineradora; raro no aterro | 1 por mina (70%) |

## As fichas

### A indústria por dentro

**1. galpao_pela_planta — o galpão pela planta (capacidade)**
- **Onde:** os galpões dos lotes do distrito industrial (metalúrgica, química, silos); o armazém continua o galpão de hoje.
- **Descrição:** ensinar o `InterioresDaIndustria` a usar o tipo do lote que ele já recebe (o `deQue(TipoDePlanta)` junta tudo em LOTE, e o
  `ambientes` dá GALPAO a todo cômodo de 12+ retangular) e dar a cada planta o seu ambiente: a METALÚRGICA vira a **USINAGEM** (o torno, a
  prensa, o posto de solda, as bancadas, a esteira de roletes entre as máquinas, o cavaco), a QUÍMICA vira o **ENVASE** (as bombas, os
  reatores, os contentores e as bombonas, as válvulas na parede, a esteira com as bombonas), os SILOS viram o **ENSACAMENTO** (a
  ensacadeira, a esteira até a doca, os pallets de sacaria de hoje, os sacos empedrados); o ARMAZÉM fica o GALPÃO. Em cada ambiente novo, o
  "fundo" do galpão de hoje (a porta-pallet na parede, os tambores, os engradados, o quadro elétrico, os capacetes) entra com ~30% da
  receita, para a sala não ser só máquina. Junto, as duas capacidades que a indústria não tem e que vários itens desta lista pedem: (a) o
  **pós-passe da parte 2** no `InterioresDaIndustria` (o CIMA, o TETO, a VAR e o EMP; hoje nenhum extintor, relógio, luminária nem variante
  na indústria; conferir se a parede de CHAPA do galpão conta como "a parede de verdade" do CIMA); (b) o **móvel de dois blocos na obra
  girada** (hoje "nada de dois blocos": o comentário do código diz que o Arranjo não sabe a divisa de chunk da obra girada).
- **Variações:** a usinagem; o envase; o ensacamento (o pó bege ou cinza pela cara do lote); o fundo do galpão de hoje em ~30% de cada
  receita; o lote destruído (estado abaixo de 0,45): menos máquinas, mais gastas, o tombado nas que tombam; o armazém sem mudança.
- **Raridade:** não é objeto: todo galpão de planta passa a ter o ambiente dela; os itens dentro seguem a regra do raro.
- **Por quê:** hoje o galpão da metalúrgica, o da química e o dos silos são a mesma sala (a porta-pallet, a bancada, os tambores): de
  dentro, nenhuma planta se distingue. É a capacidade que faz aparecer o "maquinário específico", planta por planta.
- **Por que é novo:** inventário 1.3 (o GALPÃO, uma receita para "os lotes da indústria [...] e o armazém do distrito"), 1.4 ("Fora: a
  indústria inteira (o InterioresDaIndustria não tem o pós-passe...)"), 6.1 ("nenhuma máquina de chão como móvel [...]; a química, os
  silos e a subestação sem interior"); conferido no código (`InterioresDaIndustria.ambientes`, o `case LOTE`).
- **Depende de:** só a decoração (o `InterioresDaIndustria`, o `Ambiente` no fim do enum, as receitas, o `Interiores.ONDE`); o
  `InterioresDaIndustriaTest` com a prova de que o armazém sai igual.

**2. torno_mecanico — o torno parado e o cavaco no chão (bloco)**
- **Onde:** a USINAGEM (em fileira de 2 a 5 com o corredor); 1 na oficina da mineradora; 15% das MECÂNICAS grandes da cidade.
- **Descrição:** o torno paralelo de 2 blocos de comprido (D, como a mesa de sinuca) e 1 de alto: o barramento de ferro fundido de 28 × 6
  px a 12 px do chão sobre os dois pés (o gabinete das engrenagens debaixo do cabeçote, o pé da contraponta na outra ponta); o cabeçote de 8
  × 8 × 5 px com a placa de 3 castanhas (o disco de 6 px) virada para o meio; o carro com os dois volantinhos de 2 px e a torre do
  porta-ferramenta; a contraponta; a bandeja de cavaco embaixo. O verde-máquina (o verde-acinzentado) ou o cinza-azulado, a tinta lascada
  nas quinas, o ferro nu ruivo no barramento, a graxa velha preta em volta do carro. Junto, um miúdo novo: o **cavaco no chão** (SC, P, de
  1 a 2 px: os cachos e as espirais de aço cinza com a ferrugem, em 1 a 3 células do lado do operador).
- **Variações:** inteiro; gasto (a ferrugem, sem a manivela, a bandeja cheia de cavaco ruivo); desmontado (a placa caída no chão ao lado, a
  tampa das engrenagens aberta); a peça presa entre a placa e a contraponta (25%); verde-máquina (65%) ou cinza-azulado (35%); o cavaco
  nenhum, pouco ou muito, em 2 arranjos pela posição.
- **Raridade:** comum na usinagem (em ~60% delas, de 2 a 5: a fileira define a sala); raríssimo fora (1 oficina de mina em 3; 15% das
  mecânicas grandes).
- **Por quê:** é a máquina que se reconhece de longe numa fábrica; a fileira de tornos parados debaixo do dente de serra é a "fábrica que
  parou", e o cavaco é o rastro do trabalho no chão.
- **Por que é novo:** proposto no plano da decoração (`docs/design/estudos/expansao/decoracao.md`, "o torno parado") e nunca feito
  (inventário 5.5); o 6.1 dá "o torno" como exemplo do que falta; o cavaco não está entre os 138 móveis nem os 6 miúdos da 1L.
- **Depende de:** galpao_pela_planta (a usinagem e o duplo na obra girada); o modelo e as texturas por código.

**3. prensa_excentrica — a prensa de estampar com o volante (bloco)**
- **Onde:** a USINAGEM (a estamparia), de 1 a 3, na parede ou num pilar.
- **Descrição:** a prensa de corpo em C, alta (A, 28 px) em 1 bloco de base: o corpo de chapa grossa de 12 × 12 px, a garganta aberta na
  frente (o vão de 6 px) com a mesa e o martelo parado a meio curso; o **volante** de 12 px de diâmetro de pé no lado (o aro com 4 raios), a
  correia até o motor nas costas; o pedal; a grade de proteção da frente (a tela de 1 px); o cinza-esverdeado, o laranja de segurança
  desbotado ou o azul-petróleo, a borda do martelo com a listra amarela e preta, a mancha escura do óleo velho seco no pé.
- **Variações:** o corpo em C (70%) ou a de duas colunas (a hidráulica, com o cilindro em cima, 30%); o volante com a correia, sem a correia
  (caída, 40%), sem o volante (o eixo nu, 15%); a grade no lugar, aberta ou arrancada no chão; a chapa esquecida debaixo do martelo (20%);
  3 cores; inteira ou gasta (não tomba: IG).
- **Raridade:** ocasional (em 35% das usinagens): grande, marca a estamparia sem encher a sala.
- **Por quê:** o volante grande de lado é a silhueta da fábrica antiga; a chapa debaixo do martelo conta o turno que parou; e quebra a
  fileira baixa dos tornos com uma forma alta.
- **Por que é novo:** o 6.1 cita "a prensa" no que falta; nenhuma prensa nos móveis nem nas Ruínas (seção 2).
- **Depende de:** galpao_pela_planta (a usinagem).

**4. posto_de_solda — a cortina, a máquina de solda e o carrinho de oxicorte (bloco)**
- **Onde:** um canto da USINAGEM (o quadrado de 2 × 2), a oficina da mineradora, 20% das MECÂNICAS da cidade.
- **Descrição:** três blocos que a receita põe juntos: a **cortina de solda** (o quadro de cano de 1 px de 16 × 26 px, A, nos pés em T com
  as rodinhas, as tiras de PVC vermelho-escuro translúcido de 3 px, desbotadas para o âmbar, rasgadas), a **máquina de solda** (a caixa de
  chapa de 10 × 8 × 9 px nas rodinhas, as venezianas, os dois cabos pretos enrolados em cima com a garra, azul ou laranja de máquina, sem
  marca) e o **carrinho de oxicorte** (o carrinho de 2 rodas com os dois cilindros de pé, o preto e o vinho, as mangueiras verde e vermelha
  no gancho: a arte do cilindro da enfermaria, só o carrinho é novo). A cortina fecha 2 lados do posto, com a bancada de ferramentas de
  hoje dentro.
- **Variações:** a cortina inteira, rasgada (as tiras faltando: dá para ver através) ou caída (o quadro deitado); vermelho-escuro (60%),
  âmbar (25%), verde-escuro (15%); a máquina com os cabos, sem os cabos (o cobre levado) ou aberta (o transformador de dentro à mostra); o
  carrinho em 30% dos postos, com um cilindro faltando ou tombado.
- **Raridade:** ocasional (40% das usinagens; um por galpão).
- **Por quê:** a cortina translúcida e rasgada é das imagens mais reconhecíveis de oficina pesada, põe um vermelho no meio do cinza e corta
  a linha de visão do galpão.
- **Por que é novo:** nada de solda no inventário (1.2, 2.12, 4.2); o biombo da 1ª leva é o branco do hospital; o cilindro é o da
  enfermaria e o carrinho reusa a arte dele.
- **Depende de:** galpao_pela_planta; o saque_do_cobre usa a máquina sem os cabos.

**5. bobina_de_aco — a bobina de aço e a pendurada no gancho da ponte rolante (bloco)**
- **Onde:** o pátio de sucata e o pátio da doca da metalúrgica (ao ar), a USINAGEM e o galpão do armazém (perto do portão).
- **Descrição:** a bobina de chapa enrolada, 1 bloco: o cilindro de 14 px de diâmetro e 12 de largura, o **olho** de 5 px, as espiras na
  face (os anéis de 1 px), as 2 cintas de aço; a ferrugem do laranja ao marrom, mais forte nas bordas, o cinza só no olho; deitada sobre os
  dois calços de madeira morta (o olho na horizontal) ou de pé (o olho para cima). A RARA: pendurada no **gancho da ponte rolante** (o
  moitão novo: o bloco de polias de 8 × 6 × 10 px, amarelo com as listras pretas, o gancho de 6 px) na ponta da corrente do jogo que o dente
  de serra já tem, presa pelo olho a meio caminho do chão: a carga que ficou no ar.
- **Variações:** deitada no berço (60%), de pé (25%), rolada para fora (15%); as cintas inteiras, partidas ou nenhuma (a espira de fora
  desenrolada, a língua de chapa de 6 px no chão); a ferrugem 1 a 3; a fila de 2 a 5; a pendurada (8% dos galpões de serra com a ponte); o
  moitão sozinho na corrente (40% das pontes).
- **Raridade:** comum no pátio da metalúrgica (de 3 a 8 em 50% delas), ocasional no armazém (20%), a pendurada rara (~1 em 12 metalúrgicas).
- **Por quê:** dá ao pátio a matéria-prima de verdade (hoje só montes de chapa, viga, vergalhão e entulho); a bobina pendurada é a imagem
  do "parou de repente", vista do portão.
- **Por que é novo:** o plano da indústria (`docs/design/estudos/expansao/industriais.md`, 1.1) previu "o pátio de sucata e de bobinas" e o
  desenho só fez a sucata (`Desenhos.sucata`, conferido); o inventário 2.15 tem a ponte rolante e "a corrente do jogo", sem gancho nem
  carga.
- **Depende de:** o Material novo nas Ruínas (a bobina e o moitão, postos pelo `Desenhos`; a corrente encosta, então o `Obra.suporte` os
  aceita) e o empréstimo na decoração.

**6. fardo_de_sucata — o cubo de sucata prensada (bloco)**
- **Onde:** o pátio de sucata da metalúrgica (empilhado de 1 a 3), a sucata do preenchimento dos lotes, o fundo do pátio da oficina da mina.
- **Descrição:** o cubo de 14 × 14 × 14 px de cantos amassados: as chapas de carro esmagadas em camadas tortas com as manchas das cores
  reais dos carros (o branco, o prata, o preto, o vermelho, o azul: a lista de cores dos veículos de hoje copiada no gerador da textura,
  sem as Ruínas dependerem do Carros), um caco de vidro, um pedaço de aro, a ponta de um para-choque, a ferrugem nas dobras, a cinta de
  arame partida.
- **Variações:** 4 misturas de cor pela posição (nunca a mesma em vizinhos); inteiro ou desmanchado (as chapas escorregadas, 20%); a pilha
  de 2 ou 3 com a de cima torta; o tombado no pé da pilha.
- **Raridade:** ocasional (em 40% das metalúrgicas, de 4 a 12): os montes de hoje continuam o principal.
- **Por quê:** põe cor num pátio que é só ferrugem e conversa com os veículos (o carro que virou cubo), como pediu o item 7 da atualização
  de variação.
- **Por que é novo:** o pátio de hoje são "os montes de chapa, de viga, de vergalhão e de entulho" (`Desenhos.sucata`); o FARDO do aterro é
  "hoje o entulho" (inventário 2.12) e o de reciclável está nos cortes da 1L (5.5).
- **Depende de:** o Material novo nas Ruínas e o `Desenhos.sucata` (trocar uma parte dos montes).

**7. esteira_de_roletes — a esteira de roletes, a linha no chão (bloco)**
- **Onde:** a USINAGEM (entre as máquinas), o ENSACAMENTO (da ensacadeira à doca), o ENVASE (as bombonas em fila), o galpão do armazém (da
  doca para dentro).
- **Descrição:** o transportador de roletes, 1 bloco por trecho: os dois perfis laterais de chapa dobrada (2 px) a 10 px do chão, os 7
  roletes de 2 px de diâmetro de través (o cinza galvanizado), nos pés de cantoneira; os trechos vizinhos **emendam** (a lógica da cadeira
  em longarina); as pontas: o batente e a curva de 90 graus (os roletes em leque). Em cima, às vezes, a carga parada desenhada no bloco: a
  caixa de papelão, o saco de papel, a bombona.
- **Variações:** o reto, a curva, a ponta; inteiro, gasto (2 a 4 roletes faltando), caído (um pé dobrado, o trecho inclinado até o chão); a
  carga: a caixa (30%), o saco (20%), nada (50%), a caixa caída do lado (15%); o trecho solto largado de lado no chão.
- **Raridade:** comum nas salas de planta (uma linha de 4 a 12 trechos em 50% delas); nunca nos ambientes da cidade.
- **Por quê:** é a esteira que o dono pediu, no chão e na escala do jogador: o caminho da peça de máquina em máquina, com a caixa parada no
  meio da linha.
- **Por que é novo:** as esteiras de hoje são de construção (inventário 6.1; o `Desenhos.esteira` é CHAPA, GRADE e VIGA, conferido) e
  "nenhuma esteira de chão como objeto" (6.1); a esteira de bagagem do terminal é o anel de CHAPA (2.15).
- **Depende de:** galpao_pela_planta (os ambientes e a VAR da carga); a emenda das vizinhas da longarina (a frente 2D).

**8. trecho_de_correia — o trecho de correia, as esteiras longas (bloco)**
- **Onde:** as esteiras longas da mineradora (do britador à torre de peneiras e às pilhas), a esteira inclinada dos silos e a do alto-forno
  (no lugar da chapa de hoje), a curta do ENSACAMENTO.
- **Descrição:** 1 bloco por passo, no eixo da esteira: as duas longarinas de cantoneira (2 px), os **roletes em calha** (o do meio deitado
  e os dois dos lados a 30 graus, 3 px de diâmetro, desenhando o V), a **correia** de borracha preta gasta (1 px, cinza-escura rachada, a
  lona aparecendo nos rasgos) no V, o rolete de retorno embaixo; a passarela de grade de um lado com o guarda-corpo (a GRADE de hoje). Nas
  pontas: a CABEÇA (o tambor de 10 px com o motor e o redutor verde ou azul) e o PÉ (a chapa de transferência). As longas sobem na treliça
  de hoje (o bloco da ponte da ferrovia) nos cavaletes de viga a cada 6 a 10.
- **Variações:** com a correia (55%), sem a correia (o esqueleto dos roletes, 25%), a correia rasgada pendurada no vão (a tira pendendo 2 a 5
  blocos, 12%), a correia caída no chão ao longo da linha (8%); roletes faltando; a brita velha no V (na mina) ou o pó de cimento (nos
  silos); o trecho caído (o cavalete partido, a ponta da treliça no chão: só nas longas, raro).
- **Raridade:** comum na mineradora (3 a 6 esteiras longas por mina) e nos silos; como é a peça que mais se repete, o estado é sorteado por
  trecho.
- **Por quê:** as linhas inclinadas cruzando o céu até os cones de brita são a silhueta da mineradora; a correia pendendo é o abandono visto
  de longe.
- **Por que é novo:** a esteira de hoje é o caminho de CHAPA com o guarda-corpo de GRADE e os pés de VIGA (`Desenhos.esteira`, conferido):
  nenhum rolete, correia nem tambor (inventário 2.15 e 6.1).
- **Depende de:** o bloco novo nas Ruínas (o eixo, como o poste, e o estado); o `Desenhos.esteira` trocando a chapa pelo trecho nos mesmos
  lugares; a mineradora para as longas.

**9. bomba_centrifuga — a bomba com o motor (bloco)**
- **Onde:** o ENVASE (em fileira na parede), a casa de bombas ao pé da bacia dos tanques e a cobertura do carregamento (ao ar), o pé da
  caixa d'água elevada, o fundo da cava (a de drenagem).
- **Descrição:** a bomba no skid de perfil U de 16 × 8 px, 10 px de alto: o **motor** elétrico deitado (o cilindro de 7 px com as aletas de
  1 px e a caixa de ligação, azul-acinzentado ou verde) acoplado à **voluta** (o caracol de ferro fundido de 8 px, vermelho-óxido ou
  verde), a boca de sucção na frente e o recalque para cima com os flanges e os parafusos; o protetor do acoplamento (a chapa laranja
  desbotada). Em fileira de 2 a 4 com o TUBO de hoje chegando.
- **Variações:** inteira; gasta; sem o motor (o skid com a voluta e os 4 furos, 25%); o motor desacoplado no chão ao lado (10%); azul,
  verde, cinza; o par no mesmo skid; a de drenagem da cava (a maior, a diesel, nos patins, com a mangueira chata).
- **Raridade:** comum na química (de 2 a 6 por lote em 60%), ocasional na caixa d'água e na cava (50% das minas).
- **Por quê:** os canos da química chegam hoje a lugar nenhum; a fileira de bombas, umas sem motor, é a química depois do saque.
- **Por que é novo:** nenhuma bomba no inventário (1.2; 2.12: a química é "os tanques, os deitados, as torres, a tubovia, o flare"); a bomba
  de combustível do posto (2.2) é outro objeto.
- **Depende de:** o bloco nas Ruínas (a casa de bombas é desenho) e o empréstimo no envase.

**10. valvula_de_volante — a válvula de volante, o barrilete (bloco)**
- **Onde:** a química (o barrilete ao pé dos tanques, a tubovia no chão, a cobertura do carregamento), a parede do ENVASE, o pé da caixa
  d'água, a casa de bombas.
- **Descrição:** a válvula gaveta no TUBO de hoje: o corpo de ferro fundido de 6 × 6 px entre os flanges, a haste subindo 6 px e o
  **volante** de 8 px (o aro com 3 raios) em cima, vermelho, amarelo ou o ferro nu; às vezes a corrente com o cadeado de bloqueio aberto
  pendurado. Vem em **barrilete**: de 3 a 6 em fila no cano coletor na altura do peito.
- **Variações:** vermelho (45%), amarelo (25%), o ferro nu (30%); sem o volante (a haste com o quadrado, 20%); o volante caído no chão
  (10%); fechada (a haste baixa) ou aberta (a haste 4 px mais alta); a de canto (o cano que sobe do chão e vira); a crosta branca seca no
  flange.
- **Raridade:** comum na química (um barrilete por tanque em 50%).
- **Por quê:** o volante vermelho em fila diz "química" de perto, e a aberta e a fechada são um detalhe que se descobre.
- **Por que é novo:** o TUBO é "o poste deitado ou de pé" (inventário 2.12) e "o tubo com as curvas" está nos cortes (5.5); nenhuma válvula.
- **Depende de:** o bloco nas Ruínas no eixo do tubo (como a `peca_do_poste`, que já sabe o eixo); o desenho da química e o empréstimo.

**11. contentor_e_bombona — o contentor IBC e a bombona (bloco)**
- **Onde:** o ENVASE (as filas na parede), a cobertura do carregamento, a doca do armazém, o pátio do preenchimento (com os tambores), a
  oficina da mina.
- **Descrição:** dois blocos, VAZIOS: o **contentor IBC** (o tanque de plástico branco translúcido amarelado de 14 × 14 × 13 px dentro da
  gaiola de tubo galvanizado de 1 px em grade de 4, no pallet; a tampa de rosca em cima, a válvula borboleta embaixo na frente) e a
  **bombona** (o barril plástico de 200 L: 9 px de diâmetro, 14 de alto, as duas tampinhas e o anel de pega; azul, branco amarelado ou
  preto). O plástico mostra só a faixa seca mais escura onde o produto ficou.
- **Variações:** o contentor inteiro, gasto (rachado, a gaiola torta), a gaiola só (o tanque levado, 20%), tombado, empilhado de 2; a
  bombona azul (55%), branca (30%), preta (15%), de pé, deitada, amassada; a fila de 3 a 6 com uma tombada.
- **Raridade:** comum no envase (de 4 a 10 em 60%), ocasional na doca e no pátio (2 a 4 em 30%).
- **Por quê:** dá à química o volume e a cor que o tambor de aço não dá: um recipiente com cara de indústria, não de posto.
- **Por que é novo:** o recipiente da indústria hoje é o tambor (inventário 2.2 e 1.2; já com 2 desenhos, 1.7: este não é um terceiro
  tambor, é outro objeto); a caçamba plástica de 1.000 L é a do lixo (2.5).
- **Depende de:** os blocos nas Ruínas (os pátios) e o empréstimo na decoração.

**12. reator_de_agitacao — o reator com o agitador (bloco)**
- **Onde:** o ENVASE (o meio do galpão da química, em fileira de 2 a 4).
- **Descrição:** o reator de inox, alto (A, 28 px) em 1 bloco: o casco cilíndrico de 14 px com o fundo abaulado nos 3 pés de cantoneira; a
  **camisa** de isolamento (a chapa de alumínio corrugado de 1 px) com os rasgos mostrando a **lã amarela**; o tampo com a **boca de
  visita** (a tampa redonda de 6 px aberta na dobradiça) e o **motorredutor** de pé (o motor azul de 5 × 8 px); os bocais e os flanges; o
  inox fosco com o escorrido seco; a escadinha desenhada no lado.
- **Variações:** inteiro; gasto (a camisa meio arrancada, a lã em manchas largas); sem o motor (o tampo com os 4 furos, 25%); a boca fechada
  (30%) ou aberta (70%); com ou sem a escadinha; não tomba (IG).
- **Raridade:** ocasional (em 35% dos envases, de 1 a 3).
- **Por quê:** é a máquina de processamento da química, e o rasgo com a lã amarela é um detalhe de abandono que nenhum outro objeto tem.
- **Por que é novo:** os tanques de hoje são estruturas grandes na bacia (inventário 2.15); nada com agitador ou boca de visita; os móveis
  altos da indústria são só a porta-pallet e o armário (1.2).
- **Depende de:** galpao_pela_planta (o envase).

**13. bancada_de_laboratorio — o laboratório: a bancada e a capela (bloco)**
- **Onde:** o **LABORATÓRIO** (ambiente novo): um cômodo de 12 a 30 do escritório da entrada do distrito que tem a química ou os silos
  (40%); o escritório da mineradora (30%: o de agregados).
- **Descrição:** a bancada de 1 bloco, em fileira ou em ilha: o tampo preto de 2 px sobre os armarinhos brancos amarelados, a prateleira de
  cima; as VARIANTES desenhadas no tampo pela cara do lugar: a **vidraria** (o erlenmeyer, o béquer, a estante de tubos: o vidro claro
  amarelado, uns quebrados, vazios, a borra seca branca no fundo) na química; os **corpos de prova** (os cilindros de concreto de 3 × 6 px
  em fila) nos silos de cimento; as **peneiras de ensaio** (a coluna de 3 a 5 peneiras redondas de latão de 8 px) na mina; a balança de
  precisão (a caixinha de vidro) em todos. E a **capela de exaustão** (A, 28 px: o gabinete com a janela de guilhotina de vidro trincado
  meio aberta, o duto subindo ao teto), uma por laboratório.
- **Variações:** 5 variantes do tampo (a vidraria, os corpos de prova, as peneiras, a balança, a vazia); inteira, gasta, revirada (a vidraria
  quebrada no chão: os cacos de vidro de hoje); a capela em 60% (a janela fechada, meio aberta, estilhaçada); os corpos de prova também no
  chão (a fila de 6 a 9 na parede).
- **Raridade:** raro como sala (40% dos distritos com química ou silos, 30% das minas, um por obra); dentro, a bancada define a sala.
- **Por quê:** um conceito novo (a sala de controle de qualidade), com objetos que só existem ali e mudam com a planta.
- **Por que é novo:** inventário 6.1 ("nada do vestiário, do almoxarifado, do laboratório..."); nenhum laboratório entre os 37 ambientes
  (1.3); a vidraria não existe (os cacos de hoje são o vidro de janela e o de garrafa).
- **Depende de:** o ambiente novo, a regra do cômodo e a VAR na indústria (galpao_pela_planta); na mina, o interior das obras dela.

**14. ensacadeira — a ensacadeira de bica (bloco)**
- **Onde:** o ENSACAMENTO (o galpão dos silos): de 1 a 2, com a esteira de roletes saindo dela até a doca.
- **Descrição:** alta (A, 28 px) em 1 bloco: o funil de chapa no alto (14 px de boca), a bica descendo com o **bico** e a garra do saco, a
  plataforma da balança embaixo (12 × 12 px a 3 do chão) com o mostrador redondo de 4 px sem número; um **saco vazio** de papel kraft (o
  pardo, 10 × 12 px) ainda preso no bico, murcho e rasgado; o pó seco no pé, cinza (o cimento) ou bege (o grão); o cinza de máquina ou o
  verde-claro desbotado.
- **Variações:** com o saco no bico (55%), sem o saco, o saco caído no pé; o pó cinza ou bege pela cara do lote; gasta (o funil
  enferrujado, a balança torta); o funil caído no chão ao lado (10%).
- **Raridade:** ocasional (em 50% dos ensacamentos, 1 a 2).
- **Por quê:** é a máquina de processamento dos silos; o saco murcho no bico é a última embalagem que não saiu.
- **Por que é novo:** os silos são só estrutura (inventário 2.15) e "a química, os silos e a subestação sem interior" (6.1).
- **Depende de:** galpao_pela_planta e um galpão no lote dos silos (o do preenchimento de hoje; uma casa de ensaque colada na bateria seria
  obra nova das Ruínas, opcional).

**15. miudos_dos_silos — o saco empedrado e a caneca caída (objeto pequeno)**
- **Onde:** o pé dos silos e do elevador de canecas (ao ar), o ENSACAMENTO, a moega, o pátio do cimento; os sacos também no armazém.
- **Descrição:** dois miúdos sem colisão (SC, P): o **saco empedrado** (o saco de cimento que endureceu com a umidade de décadas: a forma de
  12 × 8 × 5 px, a pedra cinza aparecendo onde o papel kraft descascou, as lascas de papel em volta; de 1 a 3, tortos um sobre o outro) e as
  **canecas do elevador** (as canequinhas de chapa de 5 × 4 × 4 px, enferrujadas, que caíram quando a correia apodreceu: de 1 a 4 no pé da
  torre, uma de boca para cima, outra emborcada).
- **Variações:** o saco com o papel quase todo, meio descascado ou só a pedra; 1, 2 ou 3 sacos; as canecas de 1 a 4, a ferrugem 1 a 3; 2
  arranjos pela posição (o espelhado), como os miúdos da 1L.
- **Raridade:** comum no pé dos silos (1 a 3 focos por bateria em 55%) e no ensacamento; nunca fora dos silos.
- **Por quê:** o dono pediu objetos pequenos e distinguíveis no chão; estes contam o tempo (o cimento que virou pedra, a correia que
  apodreceu) e só existem ali.
- **Por que é novo:** os miúdos da 1L são lixo de rua (inventário 1.2); o pallet tem o estado "sacos" (2.8), mas inteiros; hoje a única
  marca do cimento é "o pó cinza (o cascalho) no chão" ([[15-a-industria]]).
- **Depende de:** o bloco da decoração (dentro, pelo galpao_pela_planta; ao ar, no pé dos silos, por um contrato de pontos das Ruínas, como
  o foco da frente de trabalho do aterro); a cota da 1L (nada igual encostado).

**16. tombador_de_caminhao — o tombador parado no alto (estrutura)**
- **Onde:** o lote dos silos de GRÃOS (não o de cimento), no lugar da moega ou ao lado dela.
- **Descrição:** a plataforma de tombar caminhão da recepção de grãos: chapa e viga, 4 × 16 blocos, articulada na ponta do fosso de
  concreto com a grelha (3 de fundo, seco), que erguia o caminhão inteiro de frente para despejar; **parada no alto**, inclinada de 20 a 35
  graus para sempre, com os dois cilindros de viga esticados embaixo e a mureta de lado, ou deitada. Raro: o caminhão ainda em cima, de
  frente para o céu, a tampa traseira aberta.
- **Variações:** deitada (55%), parada no alto (35%), caída torta (um cilindro partido, a plataforma torcida, 10%); com o caminhão (o aberto
  ou o basculante de hoje) em 15% das erguidas; a grelha inteira ou arrancada (o fosso aberto).
- **Raridade:** ocasional (45% dos lotes de grãos); o caminhão em cima raro (~1 em 25 lotes de grãos).
- **Por quê:** uma silhueta que ninguém espera (um caminhão empinado no ar), própria da recepção de grãos, e a descarga interrompida
  conversa com os veículos.
- **Por que é novo:** os silos têm "a moega e a esteira até o alto" ([[15-a-industria]]; o `Desenhos.moega` é o funil de 4 × 4, conferido);
  nenhum tombador nem fosso.
- **Depende de:** o desenho dos silos nas Ruínas (o Material de hoje); o caminhão inclinado pede o Carros pôr o corpo inteiro inclinado (o
  Mecanismo inclina só os truques, até 20 graus; o caminhão na rampa do aterro, aprovado para a próxima rodada, pede o mesmo); sem isso,
  sai sem o caminhão.

**17. chave_seccionadora — a seccionadora de lâminas abertas (bloco)**
- **Onde:** o pátio das subestações (o lote SUBESTACAO, o pátio de alambrado da subestação da planta, a da metrópole), entre o pórtico e o
  transformador, em fileira de 3 (as fases).
- **Descrição:** na base de viga a 2 blocos do chão, os dois **isoladores** de pé (o pilar de discos de 4 px de diâmetro e 12 de alto, o
  marrom vidrado: a arte do isolador da cruzeta de hoje, empilhada) e a **lâmina** de cobre de 2 px entre eles: fechada (deitada) ou
  **aberta** (de pé a 90 graus, apontando o céu: o circuito desligado). A lâmina oxidada do verde-azinhavre ao marrom; o comando de
  manivela no pé (a caixinha cinza com a alavanca).
- **Variações:** as 3 abertas (60%: a última manobra foi desligar), fechadas (25%), desencontradas (10%), uma lâmina caída no cascalho (5%);
  um isolador quebrado (o toco e os cacos marrons); sem as lâminas (o cobre levado).
- **Raridade:** comum nas subestações grandes (uma fileira por pórtico), ocasional no pátio de alambrado (40%); nunca na cabine nem no H.
- **Por quê:** a lâmina aberta apontando o céu é a imagem da rede desligada (a energia, moeda da lore, cortada na mão).
- **Por que é novo:** o pátio tem "os transformadores, os pórticos com as correntes e os barramentos, a torre" ([[15-a-industria]];
  inventário 2.4 e 2.15); o isolador como bloco está nos cortes (5.5); nenhuma chave.
- **Depende de:** o bloco nas Ruínas (a lâmina como estado) e os desenhos das subestações ([[18-a-energia]]).

**18. banco_de_baterias — o banco de baterias (bloco)**
- **Onde:** a casa de comando das subestações (hoje a sala de controle dela), o canto da sala de controle do distrito, a casa de força da
  mineradora.
- **Descrição:** a estante de baterias estacionárias de 1 bloco: o rack de 2 andares de cantoneira com 6 **elementos** por andar (as caixas
  de plástico translúcido amarelado de 4 × 5 px, as placas de chumbo cinza dentro, os bornes ligados pelas barrinhas de cobre), os cabos
  pretos para a parede; a **crosta branca e verde** do sulfato nos bornes, o plástico rachado, a linha escura onde o eletrólito secou;
  nada aceso, nada líquido.
- **Variações:** inteiro; gasto (a crosta grande, 2 elementos rachados); **saqueado** (de 4 a 10 dos 12 elementos levados, os vãos pela
  posição, nunca o mesmo desenho em dois racks seguidos; as barrinhas arrancadas); 1 ou 2 elementos caídos na frente; em fila de 2 a 4.
- **Raridade:** ocasional (60% das casas de comando, 2 a 4 racks; 1 na sala de controle do distrito em 20%).
- **Por quê:** é a energia guardada que morreu, no lugar da lore: o rack saqueado diz que alguém veio buscar o que valia.
- **Por que é novo:** as BATERIAS do estudo da parte 2 (G7, "empilhadas") são as de carro e nunca foram feitas (inventário 5.5); a casa de
  comando tem só os painéis, os quadros, as bancadas e os arquivos (1.3).
- **Depende de:** a linha nova na receita da sala de controle da subestação; na mina, o interior das obras dela.

**19. carretel_de_cabo — o carretel de cabo (bloco)**
- **Onde:** o pátio das subestações (perto da casa de comando), o pátio do preenchimento dos lotes, a doca do armazém, o pátio da oficina da
  mineradora.
- **Descrição:** 1 bloco: os dois discos de tábua de 16 px (as tábuas de 2 px com os parafusos) e o miolo de 6 px; **de pé** sobre a borda
  ou **deitado**; a madeira morta cinza (o tom das tábuas mortas da Terra), rachada; o resto de cabo preto enrolado no miolo, a ponta cortada
  mostrando o cobre (o ponto laranja).
- **Variações:** de pé (55%), deitado (35%), quebrado (um disco partido, as tábuas no chão, 10%); com cabo (40%), pouco, vazio; o grande (16
  px) ou o pequeno (12 px); de 1 a 3 juntos, um deitado.
- **Raridade:** ocasional (40% dos pátios de subestação, 25% dos lotes, 2 a 4 por mina); nunca na cidade.
- **Por quê:** um objeto grande e redondo que quebra a ortogonalidade dos pátios; vazio, conta o saque do cobre.
- **Por que é novo:** não existe (inventário 2.4 e 2.12; os objetos redondos de hoje são os pneus e o tambor).
- **Depende de:** o bloco nas Ruínas e o empréstimo na decoração.

**20. saque_do_cobre — o saque do cobre (cena)**
- **Onde:** as subestações do distrito (o lote SUBESTACAO e as das plantas: o pátio e a casa de comando).
- **Descrição:** a cena rara do furto de cabo, que o [[18-a-energia]] já liga à lore ("a energia como moeda da lore combina com o furto de
  cabo"), contada só por objetos: as **canaletas** de cabo do pátio (a vala de concreto de 1 de largo e 1 de fundo, nova) com as tampas de
  concreto arrancadas e encostadas de pé, vazias, só os **tocos** de cabo cortados nas paredes (o miúdo novo: os pontinhos pretos com o
  cobre laranja); o transformador com a tampa de inspeção aberta e as aletas do radiador encostadas no alambrado; as lâminas das
  seccionadoras levadas; o banco de baterias saqueado; os quadros elétricos de hoje abertos e vazios; de 1 a 3 carretéis vazios; a máquina
  de solda sem os cabos, se houver.
- **Variações:** só a canaleta aberta (60% das cenas) ou o pátio inteiro (40%); o rombo no alambrado (a tela cortada e dobrada para fora,
  50%); a picape dos ladrões abandonada no acesso com a caçamba cheia de cabo enrolado (um extra novo da picape, 10%).
- **Raridade:** rara: 12% das subestações de distrito e de planta, no máximo uma por distrito (~1 em 3 distritos); λ muito abaixo de 0,5.
- **Por quê:** amarra a indústria à lore (a energia é a moeda: o cobre é o que se rouba primeiro), sem nenhuma palavra.
- **Por que é novo:** a única cena rara de hoje é a sala saqueada (inventário 1.4) e as 9 do estudo B5 são da cidade (5.5); o "sem cabo" de
  hoje é só o vão da linha ([[18-a-energia]]).
- **Depende de:** chave_seccionadora, banco_de_baterias, carretel_de_cabo; os blocos da tampa da canaleta e do toco nas Ruínas; a picape com
  o cabo (opcional).

**21. porta_pallet_desabado — a porta-pallet com o andar caído e o dominó (variante)**
- **Onde:** o galpão do armazém e dos lotes (as porta-pallets de hoje), o estoque do mercado.
- **Descrição:** um **estado novo** da `prateleira_porta_pallet` (hoje só inteira e gasta): o **andar caído** — a longarina laranja de um
  nível solta de um lado e inclinada, o pallet que estava nela escorregado e caído de frente no chão, com 1 a 3 caixas de papelão ou
  engradados de hoje espalhados na frente; a estante continua de pé. E a cena rara do **dominó**: de 3 a 6 porta-pallets seguidas da fileira
  do galpão grande inclinadas umas sobre as outras (a primeira torta, as do meio de 30 a 50 graus apoiadas na seguinte), os pallets e as
  caixas num tapete no corredor, e a **empilhadeira** de hoje batida no pé da primeira, de garfo alto: a causa.
- **Variações:** o andar de baixo, o do meio ou o de cima; a longarina inclinada ou caída inteira; o pallet com as caixas, com os sacos ou
  vazio; o dominó de 3 a 6; sem a empilhadeira (40% dos dominós).
- **Raridade:** o andar caído ocasional (10 a 15% das porta-pallets, nunca duas seguidas); o dominó raro (4% dos galpões de 120+ com a
  fileira, no máximo um por distrito).
- **Por quê:** é o pedido do dono das prateleiras "com algum andar caído" e "espalhadas no chão", no lugar onde ele é mais forte; o dominó é
  uma cena com causa, que o jogador lê de trás para a frente.
- **Por que é novo:** a porta-pallet é IG, A (inventário 1.2): não tomba nem perde andar; o 6.1 diz que "a prateleira com um andar caído"
  não existe (a gôndola do mercado é outro objeto, de outra frente).
- **Depende de:** o estado novo e o arranjo das caixas na frente; o dominó pede o tombado inclinado em sequência (novo no Arranjo) e o Carros
  pôr a empilhadeira dentro do galpão (como os carros desmontados da mecânica).

**22. relogio_de_ponto — o relógio de ponto e o porta-cartões (bloco)**
- **Onde:** a entrada do distrito (a parede do corredor ou do refeitório, perto da porta que dá para os lotes), a portaria, o escritório e a
  oficina da mineradora.
- **Descrição:** na parede (CIMA, SC): a caixa bege ou cinza de 10 × 12 × 4 px, o mostrador redondo de 6 px (só os traços: o mostrador do
  relógio de parede de hoje, não um terceiro desenho de relógio), a fenda do cartão e a alavanca; ao lado, o **porta-cartões** (a grade de
  2 colunas de 8 bolsos, 12 × 16 px, PA) com uns **cartões** bege sem nada escrito (2 × 4 px), uns nos bolsos, outros caídos no chão.
- **Variações:** o relógio inteiro, sem o vidro, arrancado (os 4 furos na parede e o relógio no chão, 10%); o porta-cartões cheio, pela
  metade, vazio; de 0 a 6 cartões no chão; bege (60%) ou cinza (40%).
- **Raridade:** ocasional (um por distrito em 60%; um por mina em 50%).
- **Por quê:** "bater o ponto" é um ícone da fábrica brasileira; os cartões no chão dizem que os trabalhadores não voltaram.
- **Por que é novo:** os relógios de hoje são o de parede e o da estação (inventário 1.7 ponto 4, a mesma arte): este é outro objeto e
  reusa o mostrador; a indústria não tem nada na parede (1.4).
- **Depende de:** o CIMA na indústria (galpao_pela_planta); na mina, o interior das obras dela.

**23. placa_de_seguranca — as placas só com o pictograma (bloco)**
- **Onde:** toda a indústria (a porta do galpão, a parede do quadro elétrico, a cerca da subestação, a casa de bombas), a mineradora (a
  oficina, a portaria, o britador), a cerca do aterro.
- **Descrição:** a placa de chapa de 10 × 10 px na parede (CIMA, SC) ou no alambrado, **só com o pictograma** (nenhuma faixa de texto): o
  triângulo amarelo com o **raio** preto (o perigo elétrico); o círculo azul com o **capacete**, a **bota**, a **luva** ou o **protetor
  auricular** (o EPI obrigatório); o quadrado verde com a **seta** (a saída); o círculo vermelho com a barra sobre a **mão** (não tocar). O
  desbotado (o amarelo para o creme, o azul para o cinza, o vermelho para o rosa), a ferrugem nos parafusos, um canto dobrado.
- **Variações:** 7 pictogramas pela cara do lugar (o raio perto do que é elétrico, o EPI na porta, a seta na saída); inteira, desbotada,
  torta (presa por um parafuso), furada de bala (a arte da placa de rua), caída no chão (10%); de 1 a 3 juntas (a fileira dos EPIs).
- **Raridade:** comum na indústria e na mina (1 a 3 por porta de galpão em 50%; a do raio em 60% das subestações); nunca na cidade.
- **Por quê:** é o que mais faz um lugar parecer indústria à primeira vista, feita só de forma e cor, e vale de uma vez para a indústria, a
  mina e as subestações.
- **Por que é novo:** as placas de hoje são as de rua, no poste (inventário 2.3); nenhuma placa de parede nem de EPI; a sinalização da
  indústria é só a listra ([[15-a-industria]]).
- **Depende de:** o CIMA na indústria; o bloco nas Ruínas para o alambrado e as obras de fora, emprestado dentro.

**24. epis_largados — os EPIs largados no chão (objeto pequeno)**
- **Onde:** o VESTIÁRIO (na frente dos armários), a USINAGEM, o ENVASE, o ENSACAMENTO, a sala de controle, a oficina da mina; ao ar, a frente
  de carga da cava e o pé do britador (raro).
- **Descrição:** os miúdos sem colisão (SC, P) de 2 a 7 px: o **par de botas** de segurança (as botinas pretas de 4 × 6 × 5 px, uma em pé
  e outra deitada, o bico de aço aparecendo no couro gasto), o **capacete emborcado** (a casca de 7 × 7 × 4 px com a aba e a carneira à
  mostra, desbotado e riscado, sem nada escrito), as **luvas de raspa** (o par cinza-amarelado encolhido) e o **protetor auricular** de
  concha (laranja ou verde). Cada bloco leva de 1 a 3 desses, pela posição.
- **Variações:** as 4 formas e as combinações; o capacete branco (30%), amarelo (30%), azul (20%), verde (10%), vermelho (10%); 2 arranjos
  pela posição; o gasto (a bota rachada, o capacete sem a carneira).
- **Raridade:** comum no vestiário (2 a 4 por sala em 60%), ocasional nos galpões de planta (1 a 2 em 30%), raro ao ar (1 a cada ~3 frentes
  de carga).
- **Por quê:** objetos pequenos e distinguíveis, como o dono pediu; o capacete emborcado e as botas dizem "alguém trabalhava aqui" sem
  rosto nem corpo.
- **Por que é novo:** os capacetes de hoje estão no gancho (`capacetes_no_gancho`, inventário 1.2); o capacete solto, as botas, as luvas e o
  protetor não existem.
- **Depende de:** o bloco da decoração no molde dos miúdos da 1L; galpao_pela_planta e banco_de_vestiario; ao ar, a mineradora (pelo
  contrato de pontos, como o foco da frente de trabalho do aterro).

**25. banco_de_vestiario — o vestiário: o banco com o cabideiro (bloco)**
- **Onde:** o **VESTIÁRIO** (ambiente novo): o cômodo de 8 a 30 do térreo da entrada do distrito que encosta no refeitório, em 55% dos
  distritos; o da oficina da mineradora (40%).
- **Descrição:** o banco de 1 bloco (os vizinhos emendam, como a longarina): o assento de 3 ripas de madeira de 2 px (escurecida) nos pés
  de cano e, em parte deles, o **cabideiro** de cano subindo do meio (A, 26 px) com os ganchos duplos, de onde pende às vezes um **macacão**
  azul-marinho ou cinza desbotado ou uma toalha. O ambiente: os bancos em fileira no meio; nas paredes, os armários de veneziana de hoje (o
  `armario_de_bombeiro`, numa cor nova: o cinza e o bege de fábrica; os guardados); o box, a pia e a privada de hoje num canto; o espelho;
  os EPIs no chão; a lixeira.
- **Variações:** com o cabideiro (60%) ou só o banco; o macacão (30%), a toalha (15%), nada; quebrado (uma ripa partida, o assento caído de
  um lado); os armários abertos e vazios ou fechados; cinza ou bege (o vermelho e o verde ficam para os bombeiros).
- **Raridade:** o vestiário em 55% dos distritos e 40% das minas (um por obra); de 2 a 6 bancos por sala.
- **Por quê:** um ambiente novo e íntimo dentro da fábrica, feito quase só do que já existe, com o banco e o macacão como novidade.
- **Por que é novo:** inventário 6.1 ("nada do vestiário"); nenhum VESTIÁRIO entre os 37 ambientes (1.3); o armário de veneziana entra
  emprestado em outra cor (um desenho por objeto real, 5.1).
- **Depende de:** o ambiente novo e a regra do cômodo (galpao_pela_planta); a cor nova do armário.

**26. turno_interrompido — o turno interrompido (cena)**
- **Onde:** a USINAGEM, o ENVASE, o ENSACAMENTO, a sala de controle do distrito; a oficina da mineradora.
- **Descrição:** a cena rara do turno que parou de repente, o contrário da sala saqueada (ninguém saqueou: as pessoas só saíram): a esteira
  de roletes com a carga parada em **todos** os trechos, a peça presa no torno e a chapa debaixo do martelo da prensa, o saco no bico da
  ensacadeira, a cortina de solda aberta com a máquina no meio do posto; em cada bancada os EPIs (as luvas em cima, o capacete do lado); na
  sala de controle, a cadeira afastada e virada e a mesa com os papéis (a variante de hoje); **nada** tombado nem revirado.
- **Variações:** a usinagem (as peças no torno e na prensa); o envase (as bombonas em fila, uma tampa ao lado); o ensacamento (os sacos na
  esteira, um caído no fim); a oficina da mina (o pneu gigante a meio de trocar, ao lado do caminhão nos cavaletes); só no prédio inteiro
  ou gasto.
- **Raridade:** rara: 8% dos galpões de planta com a linha, no máximo uma por distrito (~1 em 8 distritos).
- **Por quê:** a primeira cena da indústria e a única do jogo sem o caos do saque: o "parou de repente" do mundo de antes, contado só pela
  arrumação.
- **Por que é novo:** a única cena de hoje é a sala saqueada (inventário 1.4); a indústria não tem cena; o "jantar interrompido" do estudo
  B5 (5.5) é a mesma ideia na casa, nunca feito.
- **Depende de:** galpao_pela_planta, torno_mecanico, prensa_excentrica, posto_de_solda, esteira_de_roletes, ensacadeira, epis_largados; a
  regra da cena de hoje (a chance por cômodo, no máximo uma por prédio).

### A mineradora

**27. mineradora — a mineradora, o lugar novo do mapa (estrutura)**
- **Onde:** fora das metrópoles, na franja, como o aterro sanitário: um sítio por metrópole sorteada.
- **Descrição:** a **mineradora de rocha** (a pedreira de brita: sem minério nenhum, só a pedra e a brita), com "a chance de aparição igual
  à dos terrenos sanitários": só a metrópole sorteia, com o sal próprio e a CHANCE calibrada no teste para dar a **mesma fração medida do
  aterro** (31% das metrópoles; ~0,05 por caminhada de 10 km), não o mesmo número de código, porque a mina lê o aterro e perde uns
  lugares. O sítio no molde do `AterrosSanitarios` ([[17-o-lixo-e-o-aterro]]: as folgas de raio + 300 a 720, os 16 rumos; longe das cidades,
  das rodovias, dos trilhos, dos distritos, das bases, dos presídios, dos postos e do aterro; o acesso de asfalto até a rodovia), com uma
  diferença: **prefere o relevo** (o chão com 20 ou mais de desnível: a cava de ENCOSTA, cortada no morro) e, sem morro, faz a cava em POÇO.
  A planta: a portaria com a guarita e a cancela de tubo de hoje; a **balança** rodoviária com a cabine (a obra do aterro, a mesma); o
  **escritório** (6 × 10, 1 andar); a **oficina** de equipamento pesado (o galpão alto de 12 × 20 × 9, o portão de 6 de alto, a ponte
  rolante, a fossa); o posto de abastecimento (o tanque deitado no berço e a bomba de hoje); o estacionamento; a britagem, as pilhas, as
  esteiras longas, a cava e as **estradas de mina** de cascalho de 9 a 12 de largura com as leiras. A frota de apoio de hoje com a marca do
  lugar: a **picape de mina** com a haste da bandeira (a vara de fibra de 4 m com a bandeirola laranja desbotada e o giroflex apagado na
  ponta: um extra novo da picape, em 70% das picapes daqui) e o ônibus rodoviário da firma. Por dentro, a decoração lê as obras como lê as
  da indústria (um InterioresDaMineradora): o escritório (a sala de controle de hoje, o mapa da cava, o relógio de ponto), o vestiário, o
  laboratório de agregados e a **OFICINA_DA_MINA** (o ambiente novo: o pneu gigante, a caçamba solta e os dentes, as telas de peneira, as
  bancadas, o torno, o posto de solda, o compressor, os tambores, a porta-pallet).
- **Variações:** a cava de encosta ou de poço; a rocha pela semente do sítio (o granito cinza-claro com as pintas, o basalto cinza-escuro,
  o calcário bege: este perto do distrito com os silos de cimento, 60%, a pedreira que alimentava o forno); a pequena (1 bancada, só o
  britador e 2 pilhas) ou a grande (3 a 5 bancadas, a planta inteira); o estado de 0,25 a 0,9 (a esteira partida, a oficina sem o telhado,
  o talude desabado); a picape com a haste inteira, a bandeirola rasgada ou só a vara.
- **Raridade:** a do aterro, medida: 31% das metrópoles, ~0,05 por caminhada de 10 km. Rara de propósito: um lugar que se descobre.
- **Por quê:** o lugar pedido pelo dono, ancorado na "mineração extremamente agressiva" da lore sem completá-la: a ferida aberta no chão
  perto da cidade grande, com as máquinas gigantes paradas.
- **Por que é novo:** inventário 6.1 e 6.6 (a mineradora, "nada"; "Só a mineradora foi pedida") e 4.4 (nenhum veículo de mineradora); a
  única mina de hoje é o "minério" desenhado na gôndola (1.7, ponto 3).
- **Depende de:** um pacote novo nas Ruínas no molde do `residuos` (o sítio, a planta, os desenhos, as obras no chunk, o terreno reservado, o
  contrato para os outros mods); o NaMineradora do Carros (os veículos e a picape com a haste); o InterioresDaMineradora da decoração (as
  peças de 4 partes, o pneu gigante e a caçamba, postas pelo desenho da oficina nas Ruínas, porque a obra girada não aceita o duplo na
  decoração);
  o dev (`/dd mineradora ir` e `contar`). A carga "minério" da gôndola é pergunta para o dono (abaixo).

**28. cava_em_bancadas — a cava em bancadas, a leira e os blocos de rocha (estrutura)**
- **Onde:** a mineradora (o coração dela).
- **Descrição:** os degraus de 6 a 10 de alto (a **face** quase de pé, 1 de recuo a cada 3 ou 4) e as **bermas** de 4 a 6 entre eles, de 2
  a 5 bancadas; a **rampa** de 1 em 8 a 1 em 10 descendo em volta, de 9 a 12 de largura, com a **leira de segurança** na beira de fora (o
  cordão contínuo de brita e de rachão de 1 a 2 de alto, com os buracos de erosão). A face com o bloco novo **face de bancada** (a pedra do
  lugar com as **meia-canas** dos furos de desmonte: os sulcos verticais de 2 px de cima a baixo a cada 4 a 6 px, a pedra mais clara entre
  eles, as manchas escuras de escorrido). No pé de cada face, a **pilha de desmonte** (o monte de rachão e de matacões onde a última
  detonação parou, 3 a 6 de alto). No fundo, a bacia seca (o lodo seco rachado do aterro: nunca água) com a bomba de drenagem a diesel e a
  mangueira chata serpenteando rampa acima. Os **blocos de rocha** soltos: o **matacão** (1 bloco, a pedra lascada de 10 a 16 px) e o
  **miúdo de rocha** (3 a 8 px, SC), caídos na rampa, nas bermas e no acesso, como as pedras que caíram da caçamba.
- **Variações:** de 2 a 5 bancadas; a encosta (a frente aberta para o vale) ou o poço (a rampa em espiral); o **talude desabado** (6 a 15
  colunas caídas na berma de baixo, a rampa interrompida: 30% das cavas, 1 trecho); o mato seco nas bermas velhas; a pilha de desmonte
  grande, pequena ou comida pela pá; a bomba no fundo (50%); de 0 a 6 matacões por bancada; a face nas 3 rochas.
- **Raridade:** uma por mineradora; os estados por trecho.
- **Por quê:** os degraus cortados na pedra com as marcas dos furos na face são algo que nenhum outro lugar do mapa tem.
- **Por que é novo:** nenhuma escavação no mapa: as crateras e os espinhos da Terra são naturais (inventário 2.14); o lodo seco é do aterro
  (2.5); nenhum bloco de face, de matacão nem de miúdo de rocha.
- **Depende de:** a mineradora; os 3 blocos novos nas Ruínas; a bomba de drenagem (a variante da bomba_centrifuga); o corte do chão que a
  indústria já faz (o "derrubar" das árvores do `ObrasDaIndustria`), mais fundo.

**29. britador_primario — o britador de mandíbulas e o rompedor (estrutura)**
- **Onde:** a mineradora, na beira ou no pé da cava (a praça de britagem).
- **Descrição:** o **muro** de arrimo de 4 a 6 de alto onde o caminhão encostava de ré para despejar (o batente de concreto listrado de
  amarelo e preto, a rampa de cascalho subindo até ele); a **moega** de chapa grossa (8 × 6, a borda gasta pelas pedras); o alimentador (a
  calha inclinada); o britador: o corpo de aço de 4 × 4 × 4 com os **dois volantes** de 2 × 2 blocos dos lados (o bloco novo VOLANTE: o
  disco de ferro com os raios, nas 4 partes, como a porta do cofre do banco), o motor com a correia em V caída; o **rompedor** hidráulico (o
  braço de viga num pedestal de concreto, dobrado sobre a moega, com o martelo pontudo na ponta, o amarelo descascado); os matacões grandes
  demais esperando o rompedor; a esteira de saída por baixo.
- **Variações:** o matacão preso na boca da moega (40%); o rompedor de pé, abaixado sobre uma pedra (35%), caído (o braço partido no chão,
  10%); um volante faltando (15%); a moega vazia ou com o rachão velho; a cabine de comando no alto do muro (a casinha de chapa de 3 × 3, a
  janela quebrada, o painel de controle de hoje dentro: 50%).
- **Raridade:** um por mineradora; a mina pequena tem só ele.
- **Por quê:** a máquina que transformava a montanha em brita e a peça mais monumental depois da cava: os volantes e o rompedor se leem de
  longe.
- **Por que é novo:** nada de britagem no inventário (6.1); a moega de hoje é o funil dos silos (`Desenhos.moega`, conferido); o único disco
  grande é a porta do cofre (2.7), que dá o jeito das 4 partes.
- **Depende de:** a mineradora, o trecho_de_correia; o bloco VOLANTE nas Ruínas (no molde da `porta_do_cofre`); o painel de controle de
  hoje na cabine.

**30. peneira_vibratoria — a peneira vibratória e a torre de peneiramento (bloco)**
- **Onde:** a **torre de peneiramento** da mineradora (viga e grade, 3 a 4 andares, 8 × 8 × 14, aonde as esteiras chegam e de onde saem); a
  peneira de reserva e as telas no pátio da oficina.
- **Descrição:** 2 blocos de comprido (as 2 partes, 28 × 14 px, inclinada a 15 graus): a **caixa** de chapa com as laterais amarelas ou
  verdes desbotadas e as nervuras, os **decks** de tela (a malha quadrada de 1 px, 2 a 3 andares visíveis pela boca de saída), as 4 **molas**
  helicoidais nos cantos (a espiral de 2 px de diâmetro e 4 de alto: o detalhe que a identifica), o motor vibrador do lado e as calhas de
  saída em leque, uma por deck. Na torre, de 1 a 3 peneiras em andares com os **britadores cônicos** (o cilindro atarracado com o cone em
  cima, 2 × 2 × 2 de chapa) no andar de baixo, a escada de mão e a grade de piso de hoje. E as **telas** soltas (os painéis de malha de 14
  × 14 px, de aço ou de borracha laranja, de 2 a 5 encostados na parede da oficina).
- **Variações:** a torre inteira; uma mola partida (a caixa caída de um canto, 15%); o deck de cima rasgado (30%); a peneira de reserva no
  chão do pátio, de lado (40% das oficinas); as telas de aço ou de borracha (50% das oficinas); a torre com um andar desabado.
- **Raridade:** de 1 a 3 por mina grande (a torre em 60% das minas).
- **Por quê:** a segunda máquina da britagem que o dono nomeou; as molas e as telas em degrau dão o desenho próprio da planta.
- **Por que é novo:** inventário 6.1; nenhuma peneira, mola ou tela no mod; a grade de piso e a escada de mão entram como estão (2.12).
- **Depende de:** a mineradora, o trecho_de_correia; o bloco de 2 partes nas Ruínas.

**31. pilhas_de_brita — as pilhas cônicas e o silo de expedição (estrutura)**
- **Onde:** a mineradora: no fim das esteiras longas e na expedição.
- **Descrição:** os **cones** no fim de cada esteira, de 6 a 18 de alto (o talude de 1 em 1,5: o cascalho inclinado de hoje), um por
  granulometria, cada um com o seu grão e a sua cor: o **pó de pedra** (o bloco novo, fino, bege-acinzentado, liso), o pedrisco e a brita (o
  cascalho de hoje), o **rachão** (o bloco novo, as pedras de 5 a 8 px com as sombras entre elas); o cone gasto pelo tempo (o pé
  espraiado, os sulcos, o mato seco nas velhas). E o **silo de expedição** (a tremonha quadrada de chapa em 4 pernas de viga, a 5 do chão,
  com a comporta embaixo, por onde o caminhão passava para encher).
- **Variações:** o cone inteiro; o **comido pela pá** (a parede de corte vertical num lado, 30%, com a pá carregadeira na frente em 30%
  delas); o desmoronado (baixo e largo, 20%); as 3 cores de rocha; de 2 a 6 pilhas; o silo de expedição com o basculante de hoje debaixo da
  comporta (25%).
- **Raridade:** comum dentro da mina, nunca fora dela: os cones de cores diferentes são a assinatura do lugar.
- **Por quê:** os cones são o que se vê da rodovia ("tem uma pedreira ali"); a pilha comida pela pá conta o dia em que pararam.
- **Por que é novo:** os montes de hoje são o entulho e a areia das quedas (inventário 2.15); o cascalho existe "em camadas e inclinados"
  (2.1) e entra como está; o pó de pedra e o rachão são novos; nenhuma tremonha de expedição.
- **Depende de:** a mineradora, o trecho_de_correia; os 2 blocos novos nas Ruínas (com as camadas e o inclinado do cascalho); a
  pa_carregadeira e o basculante de hoje no NaMineradora.

**32. pneu_gigante — o pneu gigante e o meio pneu de marco (bloco)**
- **Onde:** a oficina da mineradora (de pé na parede, deitado no pátio), as estradas de mina (o meio pneu na curva), a linha de
  estacionamento dos caminhões, ao lado do caminhão fora de estrada sem uma roda.
- **Descrição:** o pneu de 2 m: **de pé**, 2 × 2 blocos (32 px de diâmetro e 14 de largura, as 4 partes), a banda com os **gomos em V**
  fundos (os blocos de 4 px), o flanco cinza de pó (a arte comum do pneu de hoje, a da 1L, em escala: não um quarto desenho de pneu de
  carro), o aro amarelo ou cinza quando montado; **deitado**, o anel de 2 × 2 no chão, 1 de alto (dá para entrar no meio); o **meio pneu**
  (cortado ao meio e enterrado de pé na beira da estrada, com as faixas brancas desbotadas: o marco de curva das minas).
- **Variações:** de pé (40%), deitado (35%), o meio pneu de marco (25%, só nas estradas); com o aro (30%) ou só a borracha; gasto (a banda
  careca, os rasgos com a lona de aço), cortado; 2 deitados empilhados (raro).
- **Raridade:** ocasional (2 a 5 por mina; o marco a cada 30 a 60 blocos das curvas); nunca fora da mina.
- **Por quê:** é a escala: o jogador ao lado de um pneu maior que ele entende o tamanho das máquinas.
- **Por que é novo:** os pneus de hoje são de carro (inventário 1.7 ponto 4, já 3 desenhos); este é outro objeto e reusa a arte comum em
  escala.
- **Depende de:** o bloco de 4 partes nas Ruínas (no molde da `porta_do_cofre`); a mineradora; o caminhao_fora_de_estrada para a peça ao
  lado.

**33. cacamba_solta_e_dentes — a caçamba de escavadeira solta e os dentes (bloco)**
- **Onde:** o pátio da oficina da mineradora, a frente de carga da cava, o pé da pilha de desmonte, ao lado da escavadeira sem a caçamba.
- **Descrição:** a **caçamba** de escavadeira no chão, 2 × 2 blocos (as 4 partes): a concha de chapa grossa amarela descascada até o ferro
  ruivo, as orelhas com os furos dos pinos, a lâmina de corte com os 5 **dentes** (as pontas de aço de 4 × 6 px); de boca para cima (às
  vezes com a brita velha dentro) ou para baixo. E os **dentes soltos** (o miúdo de 4 × 4 × 7 px, cinza-escuro gasto), de 3 a 8 num monte
  ou numa caixa de madeira morta na porta da oficina.
- **Variações:** de boca para cima (50%), para baixo (35%), de lado (15%); com os 5 dentes, com 2 a 4, sem dentes; a da pá carregadeira
  (mais larga e rasa, a lâmina reta sem dentes, 30%); os dentes no monte, na caixa ou de 1 a 3 espalhados.
- **Raridade:** ocasional (1 a 2 por mina em 70%; os dentes em 50% das oficinas); ao lado da escavadeira sem a caçamba, sempre.
- **Por quê:** a peça que diz "máquina gigante" sem a máquina, e as peças jogadas perto dos veículos, como o dono pediu.
- **Por que é novo:** as peças soltas de hoje são de carro, de trem e de avião (inventário 4.1, as 19 PECA).
- **Depende de:** o bloco de 4 partes nas Ruínas; a escavadeira_hidraulica e a pa_carregadeira.

**34. mapa_da_cava — o mapa topográfico na parede (bloco)**
- **Onde:** o escritório da mineradora (atrás da mesa), a cabine de comando do britador; um por mina.
- **Descrição:** só desenho (nenhuma letra nem número): o quadro de 2 × 1 blocos (32 × 16 px, PA) com a moldura de alumínio; as **curvas
  de nível** marrom-claras concêntricas e irregulares (as bancadas como anéis fechados), as estradas de mina em tracejado vermelho, as
  pilhas como os círculos cinza; o papel creme amarelado e manchado, um canto descolado, as 4 tachinhas. Ou a **foto aérea** (as manchas
  verde, cinza e marrom).
- **Variações:** o mapa (70%) ou a foto (30%); inteiro, manchado, rasgado (pendurado por uma tachinha, de viés), caído no chão (o papel
  enrolado, 10%); 3 desenhos de curvas pela posição.
- **Raridade:** um por mina em 60%.
- **Por quê:** é o "pôster" da indústria (o dono pediu pôsteres no metrô; aqui o mesmo conceito, com sentido): um mapa feito só de linhas.
- **Por que é novo:** o `quadro_na_parede` é "manchas de cor sem desenho que se reconheça" (inventário 1.2); nenhum mapa nem desenho técnico.
- **Depende de:** o CIMA no interior das obras da mina; o largo de 2 blocos na parede é novo (senão, 1 bloco de 16 × 16).

**35. malha_de_furos — a malha de furos que nunca foi detonada (cena)**
- **Onde:** o topo de uma bancada da cava.
- **Descrição:** a **malha de furos** de desmonte (os furos de 2 px de boca em grade de 3 × 3 a 4 × 4 blocos, de 3 a 6 linhas por 6 a 15
  colunas), cada um com o **montinho** de pó de perfuração em volta (o anel de 6 px de pó de pedra, na camada) e alguns com a tampinha de
  plástico laranja desbotada; a **perfuratriz** parada no fim da última linha, de torre em pé; as hastes de perfuração soltas no chão (o
  miúdo: as barras de 1 × 16 px). Nenhum explosivo nem fio: a malha está só furada.
- **Variações:** a malha completa sem a perfuratriz (40%) ou pela metade, com ela no meio da linha (60%); o número de linhas e de colunas;
  os montinhos inteiros ou levados pelo vento.
- **Raridade:** rara: 25% das mineradoras, uma por mina (~0,013 por caminhada de 10 km).
- **Por quê:** conta o último dia da mina com uma grade de furinhos (o trabalho de amanhã que não veio) e ensina como a pedreira funcionava.
- **Por que é novo:** nenhuma cena fora dos interiores (inventário 1.4); a mineradora não existe (6.1).
- **Depende de:** a cava_em_bancadas, a perfuratriz, o pó de pedra das pilhas_de_brita; os miúdos novos do furo e das hastes (Ruínas).

**36. caminhao_fora_de_estrada — o caminhão fora de estrada (veículo)**
- **Onde:** a mineradora (o NaMineradora): a linha de estacionamento (em fila, de frente para a leira), a rampa e as estradas de mina, a
  frente de carga, o muro do britador (de ré para a moega), a oficina (nos cavaletes); nunca na rodovia.
- **Descrição:** o rígido de 40 a 60 t (o porte da pedreira: ~160 × 85 px e 4,5 m de alto, dentro do RAIO de 10 m das fichas de hoje), um
  tipo novo no fim do `TipoDeCarro` (MAQUINA): a **cabine** pequena no canto esquerdo do deck alto, a grade enorme do radiador, a **escada
  diagonal** subindo pela frente até o deck (o detalhe que o identifica), a **caçamba em V** com a **pala** que avança por cima da cabine,
  os 6 pneus gigantes (a arte do pneu_gigante), o escapamento na pala; o amarelo de mina sem marca (60%), o branco (20%), o laranja (15%),
  o vermelho (5%), desbotados, a ferrugem nas dobras, o pó de pedra grudado embaixo; o **número da frota** pintado grande no lado e na
  frente (dois dígitos: a regra dos números pintados, a confirmar abaixo).
- **Variações:** de rodas, parado (45%); a caçamba **basculada** (presa no alto, 15%); a caçamba com o rachão (30% dos parados); sem um pneu
  (o eixo no calço e o pneu ao lado, 15%); na oficina, sem os pneus de trás, nos cavaletes (60% das oficinas); **tombado** de lado na leira
  (3%, no máximo um por mina); a ferrugem 1 a 3; os amassados nas 5 zonas de hoje.
- **Raridade:** de 2 a 6 por mina (a pequena 1 a 2); nunca fora dela; o tombado raríssimo.
- **Por quê:** o veículo próprio que o dono pediu e o maior "carro" do jogo depois do avião: a escala da mina.
- **Por que é novo:** inventário 4.4 (nenhum veículo de mineradora); o basculante de hoje é o de rua (136 × 40 px, conferido no
  `TipoDeCarro`).
- **Depende de:** o modelo e a textura por código, a ficha no fim do enum, o NaMineradora, a lança do Mecanismo para a caçamba basculada (hoje
  só a do reach stacker, até 45 graus); a mineradora; o pneu_gigante.

**37. escavadeira_hidraulica — a escavadeira de esteiras (veículo)**
- **Onde:** a frente de carga da cava (no pé da pilha de desmonte), a beira das bancadas, a oficina.
- **Descrição:** a de 30 a 50 t, tipo novo: o material rodante de 4,5 × 3,3 m (as **esteiras** com as sapatas desenhadas, os roletes, a roda
  motriz), a **casa** giratória de 3 m de alto (a cabine à esquerda da lança, o capô com a grade, o contrapeso), a **lança**, o **braço** e
  a **caçamba** com os dentes (alcançando de 7 a 9 m: dentro do RAIO de 10 m), os cilindros de cromo enferrujado; o amarelo de mina ou o
  laranja desbotado; o número da frota no contrapeso.
- **Variações:** o descanso (a caçamba no chão, 45%); cavando (a caçamba na pilha de desmonte, 25%); **carregando** (a caçamba no alto sobre
  a caçamba de um caminhão fora de estrada parado ao lado: o último carregamento, 10%); a casa girada de 0 a 180 graus; sem a caçamba (os
  pinos vazios e a caçamba no chão ao lado, 15%); a lança partida no chão (5%); a cabine sem os vidros.
- **Raridade:** de 1 a 3 por mina.
- **Por quê:** a máquina que o jogador associa a "mina"; a pose de carregar congela o último ciclo.
- **Por que é novo:** inventário 4.4; as máquinas de hoje são de pátio, de via e de aeroporto (4.1).
- **Depende de:** o Mecanismo com o GIRO da casa e TRÊS juntas (a lança, o braço e a caçamba; hoje uma lança de 0 a 45 graus com a garra de
  nível); o modelo; o NaMineradora; a cacamba_solta_e_dentes.

**38. pa_carregadeira — a pá carregadeira de rodas (veículo)**
- **Onde:** a frente das pilhas de brita, o silo de expedição, a frente de carga da cava, a oficina.
- **Descrição:** 8,5 × 3 m com a caçamba e 3,5 m de alto, tipo novo: o chassi **articulado** no meio (a junta à vista, a frente virada de 0
  a 35 graus), os 4 pneus de 1,6 m (o pneu gigante em escala menor), a cabine no meio, o motor e o contrapeso atrás com a grade, os dois
  **braços** com a **caçamba** larga e rasa de lâmina reta; o amarelo de mina desbotado; o número da frota atrás.
- **Variações:** a caçamba no chão (50%), levantada no alto (20%), enfiada na pilha comida (20%); cheia de brita (25% das abaixadas); a junta
  virada; sem uma roda (o calço e o pneu ao lado, 10%); sem a caçamba (5%).
- **Raridade:** de 1 a 2 por mina; a das pilhas com a pilha comida (30% delas).
- **Por quê:** fecha o ciclo da mina (a pilha e a expedição), e a articulação dá uma pose torta natural.
- **Por que é novo:** inventário 4.4 ("a pá carregadeira" não existe).
- **Depende de:** o Mecanismo com os braços e a caçamba (a lança de hoje com a garra de nível é quase isso) e a articulação (o giro do truque
  de hoje, no corpo); o modelo; o NaMineradora; as pilhas_de_brita.

**39. perfuratriz — a perfuratriz de bancada (veículo)**
- **Onde:** o topo das bancadas (a malha de furos), a oficina, a linha de estacionamento.
- **Descrição:** o carro de esteiras de 9 × 2,5 m, tipo novo: as esteiras estreitas, a cabine de um lado, o compressor e o coletor de pó (a
  caixa com o funil) atrás, e a **torre** na frente (o mastro de 7 a 8 m: a viga treliçada com o martelo e o carrossel das **hastes**),
  presa no braço; o amarelo ou o vermelho desbotado.
- **Variações:** a torre em pé (na malha de furos, 50%), deitada ao longo do carro (o transporte, 40%), torta (dobrada, caída para um lado,
  10%); as hastes no carrossel ou no chão.
- **Raridade:** uma por mina (a grande, 2).
- **Por quê:** a silhueta mais alta da mina (o mastro em pé no alto da bancada, visto de longe como uma antena).
- **Por que é novo:** inventário 4.4 ("a perfuratriz" não existe).
- **Depende de:** o Mecanismo com a torre de 0 a 90 graus (a lança de hoje vai a 45); o modelo; o NaMineradora; a malha_de_furos.

**40. caminhao_pipa — o caminhão-pipa VAZIO (variante)**
- **Onde:** as estradas de mina e a rampa, a linha de estacionamento, o posto de abastecimento da mina; raro na frente de trabalho do aterro.
- **Descrição:** o `CAMINHAO_TANQUE` de hoje (152 × 40 px) com os extras novos da aspersão: a **barra de aspersão** atrás do tanque (o cano
  de 1 px de través com os 6 bicos em leque, torto), o **canhão de aspersão** em cima da cabine (o bocal no pivô, parado), a escada de
  subida e a passarela; o tanque na cor da frota da mina (amarelo ou branco), o pó de pedra grudado; **vazio e seco** (a ferrugem escorrida
  dos bicos, nenhum líquido).
- **Variações:** a barra inteira, torta, caída (pendurada de um lado); o canhão para a frente, para o lado, ou o pivô vazio; amarelo (60%)
  ou branco (40%); a mangueira de enchimento caída do lado.
- **Raridade:** um por mina em 70%; fora dela, raro (5% dos aterros).
- **Por quê:** fecha a lista de veículos que o dono pediu com uma peça que diz "a poeira da mina" sem água nenhuma.
- **Por que é novo:** inventário 4.4; o caminhão-tanque de hoje (4.1) só tem os espelhos e o quebra-sol de extras (conferido no
  `TipoDeCarro`).
- **Depende de:** os extras novos do `CAMINHAO_TANQUE` (os extras são por tipo, `Ficha.extras`), a cor de frota sorteada pelo lugar (como o
  NoAeroporto sorteia), a mineradora.

## A reserva (fora das 40, se o juiz precisar de mais)

O trator de esteira (a lâmina e o escarificador: também na frente de trabalho do aterro, que hoje não tem máquina); a motoniveladora (a
lâmina no meio, nas estradas de mina); a torre de iluminação móvel (o reboque com o mastro e os 4 holofotes apagados); a furadeira de
coluna; o chuveiro de emergência seco da química; o almoxarifado (a estante de peças do plano da decoração, a grade e o balcão); o quadro de
chaves da guarita; a doca de verdade (o nivelador, os batentes de borracha, a cortina rasgada da doca); o pallet envolto no filme rasgado (a
variante do pallet das Ruínas); o cubículo de média tensão com o disjuntor extraído; o secador de grãos; a esteira de trator caída (as
sapatas); a pilha de chapas de aço.

## As perguntas para o dono (a trava de coerência: nada disto muda sem ele)

1. **A carga "minério" do vagão gôndola** (inventário 1.7, ponto 3): com a mineradora, ela vira o rachão da mina ou fica como está?
2. **A mineradora de rocha:** a pedreira (o granito, o basalto, o calcário; a brita, o pó de pedra, o rachão) é o que o dono imaginou por
   "mineradora" sem minério? O calcário conta como minério para ele?
3. **O número da frota** pintado nos veículos da mina (dois dígitos): cabe na regra dos números pintados (07/10/2026: a pista, as posições
   do pátio, os veículos militares)?

Vizinhos: [[inventario]] · [[15-a-industria]] · [[17-o-lixo-e-o-aterro]] · [[18-a-energia]] · [[14-a-decoracao]] · [[09-os-carros]]
Origem: [[sem-minerios-por-enquanto]] · [[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] ·
[[arte-texturas-e-modelos]] · [[props-junto-dos-veiculos]]
