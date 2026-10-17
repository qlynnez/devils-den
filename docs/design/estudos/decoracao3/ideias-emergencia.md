# As ideias da equipe de emergência: os bombeiros e a polícia (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 ideias novas da equipe "emergência" para a decoração parte 3 (o pedido do dono de 17/10/2026): a moto da polícia e as viaturas, os bloqueios, a delegacia por dentro (o balcão, as celas, o arquivo, o interrogatório, as provas, o rádio), o quartel dos bombeiros por dentro e por fora (a garagem, o vestiário, o equipamento de resgate, as mangueiras, as escadas, os cilindros, a torre de treino), os veículos dos bombeiros, o hidrante, o abrigo de mangueira e a sirene; cada uma com o onde, a forma, as variações, a raridade, o porquê, a prova de que não existe (o inventário) e a dependência. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, `docs/design/01-capitulo-1-ambientacao.md`, "Os cortes da variação e a decoração parte 3"): a parte 3
é "focada em expansão": "explore mais recursos e conceitos que não apareceram nas duas primeiras versões", pelo menos 100 decorações
novas, com as variações que criam decorações novas (os estados quebrados, caídos, espalhados, saqueados). Entre as áreas, ele nomeou
"os bombeiros, a polícia" e a moto da polícia ("ainda não vi nenhuma moto de polícia").

**O foco desta equipe:** o quartel dos bombeiros por dentro e por fora; a delegacia; as viaturas e os acessórios delas; os bloqueios; a
moto da polícia com as variações.

**De onde veio:** o inventário da etapa 1 (`docs/design/estudos/decoracao3/inventario.md`, citado como "inventário N.N"); o
desenho da delegacia e o dos bombeiros (`Estabelecimentos.delegacia` e `Estabelecimentos.bombeiros`, nas Ruínas); as receitas
(`Interiores.delegacia`, `cela`, `bombeiros`); os modelos `lab/veiculos/policia.py`, `bombeiro.py` e `moto.py`; o cone e o cavalete
(`lab/gera_policia.py`); os móveis de hoje (`lab/gera_decoracao.py`); o plano do M4A3 (`docs/design/estudos/expansao/m4a3-policia-presidios.md`);
o estudo da parte 2 (`docs/design/estudos/variacao/estudo-vidro-e-decoracao.md`). Os lugares de cada ideia batem com o desenho de
hoje: a garagem do quartel tem 2 ou 3 baias de 4 de largo, 9 a 11 de fundo e 3 de pé-direito (o caminhão de 8 × 2,5 × 2,9 cabe); a
sala do lado é o escritório; o andar de cima é o alojamento, um cômodo só; a torre de treino é um poço de 1 × 1 com 3 a 7 de alto e as
janelas abertas; a delegacia tem 1 ou 2 andares, as celas de 3 × 3 no fundo do térreo, o andar de cima sem parede de dentro e o pátio
murado de trás só com os tambores e os pneus.

## Como ler

- **Todos os números são proposta do agente** (17/10/2026), para o dono revisar; nenhum foi medido. Seguem a regra "o raro fica
  raro": cada peça em 20 a 60% dos cômodos dela (até 80% só a que define o cômodo), a cena rara com λ ≤ 0,5 por caminhada de 10 km e no
  máximo uma por prédio.
- **Os tipos:** bloco (o móvel ou a peça nova), variante (um estado, uma pintura ou um acessório novo de algo que existe: diz o que
  muda), objeto pequeno, cena (o arranjo raro de peças), estrutura, veículo (um tipo novo do Carros) e capacidade (o que o mod precisa
  saber fazer para pôr as peças).
- **As regras firmes valem em todas:** nenhuma palavra, letra nem logo (a estrela da delegacia e a chama dos bombeiros já são do jogo; a
  cruz vermelha vale); arte 16 × 16 por código; nada com água nem líquido (o hidrante, a mangueira e o abrigo são secos); nada aceso,
  nenhum fogo (no máximo a fuligem, o queimado estático de hoje); nenhuma gente, bicho ou rosto (as roupas penduradas são vazias, as
  fotos são manchas); nenhuma arma (o que fala é a falta); nada que se mexa; "nada com cara de padrão" (cada detalhe é uma chance).

## A lista

| # | id | o que é | tipo | onde | raridade |
|---|---|---|---|---|---|
| 1 | `moto_da_policia` | a moto de patrulha (a trail alta), com os batedores | veículo | delegacia, bloqueios, pátios, calçada, o comboio | ocasional |
| 2 | `camburao` | a picape da polícia com o xadrez na caçamba | variante | delegacia, bloqueios, presídio | ocasional |
| 3 | `acessorios_da_viatura` | a antena, o farol de busca, o giroflex arrancado, o microfone, o colete | variante | as viaturas | comum a rara |
| 4 | `fita_de_pregos` | o tapete de pregos na faixa, com os pneus furados da fila | bloco | bloqueios | ocasional |
| 5 | `fita_zebrada` | a fita de isolamento esticada; a interdição do desabamento | bloco | bloqueios, a porta da delegacia, o prédio caído | ocasional a rara |
| 6 | `estados_do_cone_e_do_cavalete` | os cones empilhados, o cavalete com o pisca, o partido, o cone esmagado | variante | bloqueios, quartel, pátio, porta-malas | ocasional |
| 7 | `reboque_de_sinalizacao` | o reboque da seta apagada e a torre de luz | veículo | bloqueios de avenida, a interdição | rara |
| 8 | `base_comunitaria` | a cabine da polícia na praça | estrutura | praça, parque, avenida | rara |
| 9 | `armario_de_provas` | o armário-gaiola de tela, com os sacos de provas | bloco | delegacia | ocasional |
| 10 | `mesa_de_interrogatorio` | a mesa chumbada com a argola e as algemas | bloco | delegacia | ocasional |
| 11 | `espelho_falso` | o vidro espelhado escuro do interrogatório | bloco | delegacia | ocasional |
| 12 | `central_de_radio` | o rádio de base na mesa e a estante dos rádios de mão | bloco | delegacia, quartel, cabine, sala de controle | ocasional |
| 13 | `quadro_de_investigacao` | o mapa da cidade, os alfinetes, as fotos e o barbante | bloco | delegacia, quartel | ocasional |
| 14 | `maquina_de_escrever` | a máquina do escrivão (variante da mesa) | variante | delegacia | ocasional |
| 15 | `fichario` | o fichário de gavetinhas, com as fichas espalhadas | bloco | delegacia | ocasional |
| 16 | `canto_da_identificacao` | a régua de altura e a câmera no tripé | bloco | delegacia | ocasional |
| 17 | `riscos_na_parede` | os riscos de contagem na parede da cela | bloco | cela | ocasional |
| 18 | `bandeja_da_cela` | a bandeja de inox e a caneca no chão da cela | objeto pequeno | cela | ocasional |
| 19 | `grade_arrombada` | as barras entortadas, a serrada, a porta arrancada | variante | as celas de grade | ocasional |
| 20 | `armarios_arrombados` | os armários abertos e arrombados | variante | quartel, delegacia, escola, galpão | ocasional |
| 21 | `patio_de_apreensao` | as motos e os carros apreendidos no pátio de trás | cena | delegacia | ocasional |
| 22 | `teresa` | os lençóis amarrados da fuga, pendurados no muro | cena | delegacia, presídio | raríssima |
| 23 | `epi_de_prontidao` | o cabideiro aberto e as botas com a calça arriada | bloco | quartel (a garagem) | ocasional |
| 24 | `suporte_de_epr` | os cilindros e as máscaras de respiração | bloco | quartel | ocasional |
| 25 | `roupa_de_protecao_quimica` | a roupa de produtos perigosos e o contador de radiação | bloco | quartel | rara |
| 26 | `desencarcerador` | as ferramentas hidráulicas de resgate | bloco | quartel, o resgate na rodovia | rara |
| 27 | `escada_prolongavel` | a escada de bombeiro no suporte, encostada ou caída | bloco | quartel (dentro e a torre) | ocasional |
| 28 | `poste_de_descida` | o cano de latão, o furo na laje e o tapete | bloco | quartel | ocasional |
| 29 | `mangueira_estendida` | a mangueira desenrolada no chão | variante | quartel, o caminhão, a rua | ocasional a rara |
| 30 | `caminhao_na_baia` | o caminhão dentro da garagem; a baia vazia com a mancha | cena | quartel | ocasional |
| 31 | `mangueiras_e_corda_da_torre` | as mangueiras penduradas no poço e a corda de rapel | bloco | a torre de treino | comum na torre |
| 32 | `sirene_de_alerta` | a sirene da defesa civil no poste | estrutura | a torre do quartel, a praça, a rotatória | rara |
| 33 | `hidrante_de_coluna` | o hidrante de calçada | bloco | as calçadas | comum na avenida |
| 34 | `abrigo_de_mangueira` | a caixa de incêndio de parede | bloco | os prédios comerciais e públicos | ocasional |
| 35 | `frota_dos_bombeiros` | o auto-tanque, o auto-resgate e a picape de comando | variante | quartel, a interdição, o resgate | ocasional |
| 36 | `auto_escada` | o caminhão da escada mecânica e o resgate na janela | veículo | quartel da metrópole, a rua | rara a raríssima |
| 37 | `persianas_abertas` | os compartimentos abertos do caminhão de bombeiro | variante | o caminhão de bombeiro | ocasional |
| 38 | `cci_do_aeroporto` | o carro contra incêndio do aeroporto | veículo | o aeroporto | rara |
| 39 | `carro_do_teto_cortado` | o carro de treino e o resgate interrompido | variante | quartel, rodovia, pátio de apreensão | rara a raríssima |
| 40 | `comodos_do_quartel_e_da_delegacia` | a garagem, o plantão, o alojamento; o interrogatório, as provas, o cartório | capacidade | quartel, delegacia | — |

## As fichas

### A. A moto da polícia e as viaturas

#### 1. A moto da polícia, a moto de patrulha (`moto_da_policia`)
- **Tipo:** veículo.
- **Onde:** na frente da delegacia (30% das delegacias, 1 ou 2 no meio-fio, ao lado da viatura ou sozinhas); nos bloqueios policiais
  (35% deles: 1 ou 2 paradas atrás das viaturas, ou a dupla dos batedores na frente); no pátio murado de trás da delegacia (1 a 3 em
  fila no muro, 20%); no pátio dos veículos do presídio (15%); na calçada e no meio-fio da metrópole, por um sorteio próprio (1 a cada
  ~150 motos da calçada; nunca na vila); e no comboio da rodovia (o corte do M4A3, que volta com os 2 batedores deitados na frente do
  ônibus de presos).
- **O que é:** a moto de patrulha das polícias brasileiras, uma trail alta de ~650 cc, bem diferente da 150 de rua de hoje. ~35 × 14 ×
  20 px sem os acessórios (2,2 × 0,9 × 1,25 m; 16 de largo com os alforjes, 23 de alto com o para-brisa alto), os eixos em z −12 e +12,
  as rodas raiadas de raio 6 (a da frente com o para-lama alto e o garfo longo). O tanque largo e as carenagens laterais na cor 1 da
  **farda da cidade** (os pares da viatura: o branco e o marinho, o preto e o branco, o prata e o marinho, o marinho e o branco), a faixa
  na cor 2 ao longo da carenagem e do tanque, a **estrela** dourada C9A440 (o adesivo da viatura) dos dois lados do tanque; o protetor
  de motor e de pernas de tubo preto de 1 px, os protetores de mão, o banco inteiriço, o escape alto. Os acessórios, cada um com a sua
  chance: os **alforjes** rígidos (as caixas de 4 × 7 × 6 px, brancas ou na cor 2, 80%), o **bauleto** de trás (o desenho do bauleto da
  moto comum, na cor 1, 40%), o **para-brisa** alto fumê (55%), o **giroflex** (85%: as duas lentes de 1,5 px, a vermelha e a azul, no
  protetor da frente, ou a barrinha de 6 px no mastro curto atrás do banco, pela cidade), a **sirene** (a cornetinha cromada no
  protetor, 50%) e a **antena** (a vareta de 1 px e 10 de alto no bagageiro, 60%). Desgaste: a ferrugem fina da moto de hoje (os três
  graus), a farda desbotada, o para-brisa trincado ou só a moldura. Tudo apagado, a placa lisa.
- **Variações:** a pose no descanso lateral (55%), deitada de um lado (30%) ou no **cavalete central**, reta, a roda de trás 1 px acima
  do chão (15%: uma pose que a moto de rua não tem); a farda da cidade (na vila, só o branco e marinho e o prata e marinho); os
  acessórios em separado (a antena reta, torta em 30% ou partida); o estrago: o alforje aberto com a tampa caída ao lado, o alforje
  arrancado no chão, o guidão torto (o garfo girado 15 graus: a moto batida), sem o para-brisa, o pneu no aro; a dupla dos batedores
  (duas motos no mesmo ângulo, a 1,5 bloco); as outras pinturas do mesmo modelo: a **moto de resgate dos bombeiros** (vermelha, a faixa
  branca, a chama do caminhão no tanque, os alforjes brancos com a cruz vermelha; só na frente do quartel, 20%) e a **do trânsito**
  (branca com a faixa amarelo-limão, sem estrela; 25% das da calçada).
- **Raridade:** ocasional. O dono pediu para ver. Pela conta, ~4 por metrópole (0,45 na frente da delegacia, ~1,8 nos 3 ou 4 bloqueios,
  ~0,4 no pátio, ~2 na calçada) e ~0,4 por vila, com a viatura ainda bem mais comum: o jogador acha em toda metrópole, sem virar
  paisagem. A da calçada sai de um sorteio próprio, sem mexer na Mistura (que mudaria os carros de todas as ruas: a lição do M4A3).
- **Por quê:** atende o pedido direto do dono; a polícia ganha uma segunda silhueta na rua (hoje é só o sedã); o cavalete central e a
  dupla dos batedores são impressões que nenhum veículo de hoje dá; o mesmo modelo faz a moto de resgate e a do trânsito.
- **Por que não existe:** inventário 4.4 ("a moto não tem pintura de polícia; a viatura é só o sedã") e 6.1. A moto de hoje
  (`lab/veiculos/moto.py`) é a 150 de rua de 30 × 12 × 18 px, com o bauleto, a carenagem e o baú de entrega.
- **Depende de:** o Carros: o tipo novo no fim do `TipoDeCarro`, com as regras das duas rodas (a meia vaga, nunca sem roda, a ferrugem
  fina); o modelo `lab/veiculos/moto_policia.py` sobre o `_duas_rodas.py`; a pintura da polícia por cidade (o par da viatura); a pose
  nova do cavalete central (a Postura); os lugares: o NaFrente, o NoBloqueio, o NoPresidio e o NaCalcada (o sorteio próprio); o pátio
  da delegacia pede que as Ruínas publiquem o retângulo dele (como o `PrediosDoPresidio.patioDosVeiculos`); o comboio volta do corte
  do plano do M4A3 (1.2).

#### 2. O camburão, a picape da polícia com o xadrez (`camburao`)
- **Tipo:** variante (a pintura e um acessório novos sobre a PICAPE_DUPLA).
- **Onde:** na frente da delegacia (troca a viatura em 30% das delegacias que a sorteiam); nos bloqueios (1 a cada 4 troca uma
  viatura por ele); no pátio dos veículos do presídio (25% das vagas de viatura); no pátio da delegacia (10%).
- **O que é:** a picape de cabine dupla de hoje com a farda da polícia (a lataria e a faixa da cidade, a estrela dourada nas portas da
  frente, como a viatura) e, na caçamba, o **xadrez**: a caixa de chapa de aço do tamanho da caçamba (o comprimento dela, a largura de
  dentro, o topo 1 px acima do teto da cabine), na cor 1, com 2 janelinhas gradeadas de cada lado (4 × 3 px, as barras de 1 px, o
  escuro atrás), a porta de trás com a grade e o ferrolho, o estribo; o giroflex comprido da cabine (o de hoje) e, em 40%, o
  santo-antônio com o farol de busca. Desgaste: a ferrugem nas quinas e nas dobradiças da caixa, a faixa descascada, os amassados da
  picape dupla.
- **Variações:** a porta do xadrez fechada (60%), aberta pendurada (30%) ou arrancada no chão atrás (10%: a peça solta); o xadrez de
  chapa lisa ou com as frestas de ventilação no alto; com e sem o santo-antônio e o farol; as 4 fardas da cidade; capotado e de lado
  como a picape dupla (a caixa fica presa).
- **Raridade:** ocasional: só onde a viatura já está, trocando uma em cada 3 ou 4. Não aumenta o número de veículos da polícia.
- **Por quê:** a polícia brasileira roda de picape com o "xadrez"; o bloqueio deixa de repetir o mesmo sedã; a caixa gradeada conversa
  com o ônibus de presos e com as celas.
- **Por que não existe:** inventário 4.1 e 4.2: a viatura é só o sedã (POLICIA, com o giroflex e o impulsor); a picape dupla tem a
  capota, o santo-antônio e os do teto, nenhuma pintura de polícia nem caixa de presos.
- **Depende de:** o Carros: o acessório "xadrez" no modelo da picape dupla (a chance 0 na ficha, como as grades do ônibus: só a
  pintura liga); a pintura de camburão; o NaFrente, o NoBloqueio e o NoPresidio sorteando a troca pela semente própria (as viaturas de
  antes ficam onde estão).

#### 3. Os acessórios novos da viatura (`acessorios_da_viatura`)
- **Tipo:** variante (cinco acessórios novos no sedã da polícia).
- **Onde:** as viaturas de todo lugar (a frente da delegacia, os bloqueios, o pátio do presídio, a rua); o colete só nos bloqueios.
- **O que é:** cinco grupos novos em `lab/veiculos/policia.py`, cada um com a sua chance: (a) a **antena** do rádio na tampa do
  porta-malas (a vareta de 1 px e 14 de alto com a mola na base; 55%); (b) o **farol de busca** na coluna do motorista (o holofote
  redondo de 3 px, cromado, no braço junto do retrovisor, apagado; 25%); (c) o **giroflex arrancado** (5%: a barra de luz de hoje caída
  de lado na beira do teto, ou no chão ao lado do carro como peça solta); (d) o **microfone** pendurado pelo fio espiral pela porta do
  motorista aberta (o fio preto de 1 px, o microfone de 2 × 3 px a meio caminho do chão; 35% das portas abertas); (e) o **colete**
  largado no capô ou no teto (o preto ou o marinho, 10 × 8 × 1 px, liso; 8% das viaturas do bloqueio).
- **Variações:** a antena reta, torta (30%) ou partida (10%); o farol de busca virado para a frente ou para o lado; o giroflex torto no
  teto, pendurado pela beira ou no chão; o microfone só com a porta aberta; o colete no capô, no teto ou no chão junto da porta; cada
  acessório sozinho ou junto dos outros e dos de hoje.
- **Raridade:** a antena comum; ocasionais o farol e o microfone; raros o giroflex arrancado e o colete (a história de quem saiu às
  pressas fica rara para não virar padrão).
- **Por quê:** cada viatura do bloqueio vira uma cena diferente; o microfone pendurado e o colete no capô contam que alguém largou o
  rádio e saiu correndo, sem gente nem palavra.
- **Por que não existe:** inventário 4.2: a viatura só tem o giroflex (85%) e o impulsor (70%).
- **Depende de:** o Carros: os grupos `extra_` novos (as chances na ficha; o microfone ligado à porta do motorista aberta; o colete só
  pelo NoBloqueio); o giroflex no chão como peça solta nova do JuntoDosCarros; conferir na prévia (quando a máquina estiver livre) se a
  textura de 256 da viatura ainda cabe.

### B. Os bloqueios e a rua

#### 4. A fita de pregos (`fita_de_pregos`)
- **Tipo:** bloco (Ruínas).
- **Onde:** os bloqueios policiais (35% deles), atravessada na faixa de quem chega, 3 a 6 blocos antes dos cones; o bloqueio da
  esplanada do presídio (25%); o comboio da rodovia.
- **O que é:** a fita de pregos sanfonada da polícia: os gomos de plástico de 3 px de largo, alternando o amarelo e o preto desbotados,
  em zigue-zague, 2 px de alto, com as pontas de aço de 1 px para cima; um bloco por coluna de pista ao longo da faixa (3 ou 4
  seguidos), deitada no asfalto, passável e sem colisão; na ponta, o cabo de puxar enrolado.
- **Variações:** esticada atravessando a faixa; meio recolhida (sanfonada num monte de 1 bloco, a outra metade esticada); arrastada
  torta, a ponta na diagonal; partida em dois pedaços; desbotada (o amarelo quase branco); e a **integração**: o carro da fila que parou
  em cima dela fica com os pneus da frente no aro (os pneus furados).
- **Raridade:** ocasional: 35% dos bloqueios, ~1 por metrópole; nunca fora de um bloqueio.
- **Por quê:** mais uma peça no chão que diz "polícia" sem palavra; a integração com os pneus furados é o que o dono pediu em
  16/10/2026 (a variação dos veículos conversando com a decoração).
- **Por que não existe:** inventário 2.6 e 3.2: o bloqueio tem o cone, o cavalete, a barreira, as viaturas e a fila; nada mais no
  asfalto.
- **Depende de:** as Ruínas: o bloco novo em `BlocosDaPolicia` (a peça deitada; as formas pela ligação com o vizinho), a textura por
  código (`lab/gera_texturas_policia.py`); a coisa nova no plano `Bloqueios` (a reserva na faixa); o Carros: o NoBloqueio pôr o carro
  da fila com as rodas no aro quando a fita está na faixa dele (o sorteio de antes não muda).

#### 5. A fita zebrada e a interdição do desabamento (`fita_zebrada`)
- **Tipo:** bloco (Ruínas), com a cena rara da interdição.
- **Onde:** os bloqueios (40%: entre os cavaletes, os cones, os postes de luz e o retrovisor das viaturas); a porta da delegacia
  lacrada (o X no vão, 10% das delegacias); em volta do carro do resgate (item 39); e a **interdição**: na frente de 1 em cada ~8
  prédios destruídos da metrópole, a calçada e a faixa isoladas.
- **O que é:** a fita plástica de isolamento: listras diagonais de 2 px (o vermelho e o branco, ou o amarelo e o preto), 1 px de largo
  e quase sem espessura, esticada entre dois pontos a ~1 bloco do chão, desenhada como os fios da energia (o block entity `fios`): a
  curva quase reta, porque a fita é leve; nas pontas, o nó. Na interdição: a fita dos dois lados do prédio caído, 2 a 4 cavaletes, 2 a 4
  cones e a picape de comando dos bombeiros (item 35) parada com a porta aberta.
- **Variações:** esticada; frouxa (a barriga); partida, pendurada de um lado com a ponta no chão; caída inteira no asfalto; enrolada no
  poste; desbotada (o vermelho rosa, o amarelo palha); o X de duas fitas na porta da delegacia; a interdição com a picape, só com os
  cavaletes, ou só a fita caída (a mais velha).
- **Raridade:** ocasional nos bloqueios; rara na porta; a interdição rara (λ abaixo de 0,3 por caminhada de 10 km na metrópole, no
  máximo uma por quarteirão).
- **Por quê:** a fita é o sinal universal de "aconteceu alguma coisa aqui", sem palavra; o prédio destruído, que hoje é só entulho,
  vira cena, e os bombeiros vão para a rua.
- **Por que não existe:** inventário 2.4 (os fios só entre os postes e as torres da energia) e 2.6 (o bloqueio sem nada esticado).
- **Depende de:** as Ruínas: o `fios` (a frente 1E) aceitar um segundo material (a fita) e pontas fora dos postes da rede (o cavalete,
  o cone, o poste de luz, a porta); o plano `Bloqueios` escolher os pares; a interdição só lê os prédios destruídos que o estrago já
  sorteia.

#### 6. Os estados novos do cone e do cavalete (`estados_do_cone_e_do_cavalete`)
- **Tipo:** variante (do cone e do cavalete das Ruínas).
- **Onde:** a garagem dos bombeiros (a pilha num canto, 40%); o pátio da delegacia (30%); o porta-malas aberto da viatura (8% delas, a
  pilha deitada dentro); o "bloqueio pela metade" (20% dos bloqueios: os cones ainda empilhados junto da viatura e o leque com menos
  cones); a oficina mecânica e o galpão (10%).
- **O que é:** o cone de hoje (12 px, o laranja desbotado, a faixa encardida, a base de borracha) **empilhado**: 2, 3 ou 4 encaixados
  (cada um a mais sobe 2 px: a pilha de 4 vai a 18 px), em pé ou tombada de lado (2 blocos, a boca do de baixo à mostra). O cavalete de
  hoje com o **pisca** (a lanterna âmbar redonda de 3 px, apagada, na ponta da tábua de cima); o cavalete **partido** (a tábua de cima
  quebrada, uma metade pendurada); o cone **esmagado** (achatado por um carro: o disco laranja de 3 px de alto).
- **Variações:** a pilha de 2, 3 ou 4 (a de cima sempre a mais clara); a pilha tombada; a pilha com um cone caído ao lado; o cavalete
  com o pisca inteiro, com a lente quebrada ou sem ela; o cavalete partido; o cone esmagado (no bloqueio da viatura batida).
- **Raridade:** ocasional (as pilhas em 20 a 40% dos lugares delas); o esmagado e o partido raros (no máximo 1 por bloqueio).
- **Por quê:** o bloqueio que nunca terminou de ser montado; o cone ganha uso fora da pista; os estados quebrados que criam decoração
  nova.
- **Por que não existe:** inventário 2.6: o cone e o cavalete só existem em pé ou caídos (`lab/gera_policia.py`: `cone`, `cone_caido`,
  `cavalete`, `cavalete_caido`).
- **Depende de:** as Ruínas: as formas novas em `BlocosDaPolicia` e os modelos no `lab/gera_policia.py`; o plano `Bloqueios` (o pela
  metade); o desenho da delegacia (o pátio, como o espalhar dos tambores); a decoração empresta a pilha para a garagem (o EMP); o Carros:
  a pilha no porta-malas como carga.

#### 7. O reboque da seta e a torre de luz (`reboque_de_sinalizacao`)
- **Tipo:** veículo (Carros).
- **Onde:** os bloqueios das avenidas (20%: atrás da barreira, a seta virada para quem chega); o bloqueio da esplanada do presídio
  (15%); a interdição do desabamento (a torre de luz, 30%); a torre também serve ao bloqueio militar, se a equipe dos militares quiser.
- **O que é:** o reboque de um eixo (a lança com o engate, as duas rodas de raio 4, os pés de apoio baixados), 2,5 × 1,5 blocos, com
  uma de duas cargas: a **seta** (o painel preto de 32 × 18 px no mastro, a seta desenhada por 23 lâmpadas âmbar opacas e apagadas, os
  círculos de 2 px: o pictograma; a caixa elétrica na lança) ou a **torre de luz** (o mastro telescópico, 2 blocos recolhido, 6 a 8
  estendido, os 4 refletores apagados no alto, o gerador na caixa). A pintura: o amarelo de obra, o laranja ou a farda da polícia.
  Desgaste: as lâmpadas quebradas (os buracos pretos), o mastro torto, a ferrugem.
- **Variações:** a seta para a esquerda ou a direita; o painel erguido ou deitado sobre o reboque; a torre recolhida ou estendida, um
  refletor caído; o reboque solto com a lança no chão; tombado de lado (10%); sem as rodas.
- **Raridade:** rara: só nos bloqueios de avenida, ~1 a cada 2 metrópoles.
- **Por quê:** uma peça alta que se vê de longe; a torre de luz apagada é a imagem do mundo sem energia (a energia é a moeda da lore).
- **Por que não existe:** inventário 4.1 (nenhum reboque nem torre de luz entre os 103 tipos) e 2.6.
- **Depende de:** o Carros: o tipo novo na categoria MAQUINA com os acessórios exclusivos "seta" e "torre" (como o basculador do
  caminhão de lixo), o modelo em `lab/veiculos/`; o NoBloqueio (a reserva no plano `Bloqueios`).

#### 8. A base comunitária, a cabine da polícia na praça (`base_comunitaria`)
- **Tipo:** estrutura (Ruínas).
- **Onde:** a praça da vila (PRACA, 20% delas) e o parque da metrópole (PARQUE, 35%); a calçada larga de uma avenida perto da
  rotatória (1 a cada 2 metrópoles). No máximo uma por vila, duas por metrópole.
- **O que é:** a cabine pré-moldada de 3 × 4 blocos e 3 de alto: as paredes de chapa branca ou cinza-claro, a faixa da farda da cidade
  em volta, a estrela da delegacia sobre a porta (o letreiro de hoje), as janelas pequenas com grade (a vidraça de hoje, trincada ou
  estilhaçada), a porta de aço, o ar-condicionado de hoje na lateral, a antena parabólica pequena e o giroflex apagado no teto; dentro,
  o balcão e a cadeira, e a central de rádio do item 12 (50%). Desgaste: a chapa amassada, a faixa desbotada.
- **Variações:** a cabine de chapa (60%) ou a de contêiner (o contêiner de 20 pés das Ruínas pintado com a farda, 40%); a porta
  fechada, aberta ou arrancada (25%); o giroflex inteiro, sem a lente ou caído; as grades das janelas arrombadas; a cabine tombada de
  lado, arrancada da base (5%).
- **Raridade:** rara: ~1 por metrópole, 1 a cada 5 vilas.
- **Por quê:** a base comunitária da praça é uma das imagens mais comuns da polícia nas cidades brasileiras; a praça é um dos ambientes
  mais pobres (8 móveis, o parquinho sempre o mesmo trio); é "mais presença nas ruas da polícia" (o pedido de 08/10/2026).
- **Por que não existe:** inventário 6.6 (nenhum posto da polícia; o "posto policial da rodovia" está na lista do que não existe:
  este é a cabine da praça, não o posto) e 6.4.
- **Depende de:** as Ruínas: a cabine como peça do desenho da PRACA e do PARQUE (os blocos de hoje); a decoração reconhecer o cômodo
  coberto dentro da praça (o PLANTAO do item 40).

### C. A delegacia

#### 9. O armário de provas, a gaiola (`armario_de_provas`)
- **Tipo:** bloco (decoração).
- **Onde:** delegacia (a sala de provas do item 40 ou a parede da sala grande): 35% das delegacias, 1 por prédio.
- **O que é:** o armário-gaiola de aço cinza, 16 × 26 × 13 px (alto), as duas portas de **tela** (a malha de 2 px, que deixa ver
  dentro), o cadeado de latão; nas 3 prateleiras, as caixas de papelão pardas sem etiqueta, os sacos plásticos transparentes com volumes
  escuros indistintos e os envelopes pardos. Nenhuma arma, nada reconhecível, nenhuma palavra.
- **Variações:** cheio e fechado; **arrombado** (a tela de uma porta rasgada e dobrada para fora, a outra aberta, as prateleiras meio
  vazias, os **sacos de provas** espalhados no chão em volta: a camada passável de 1 a 3 sacos); vazio; tombado de frente, o conteúdo
  no chão (só na sala saqueada).
- **Raridade:** ocasional (35%); o arrombado em 40% deles.
- **Por quê:** o coração do cartório, que o pedido nomeou; a tela deixa ver o conteúdo; o arrombado é o "saqueado e espalhado".
- **Por que não existe:** inventário 1.2: a delegacia tem o armário de armas (fechado e vazio), o arquivo de aço e o arquivo revirado;
  nenhum móvel com tela nem conteúdo à vista.
- **Depende de:** a decoração: o móvel novo no fim de `Mobilia` (inteiro, gasto, tombado; alto; pode ser o guardado da delegacia em
  parte das vezes); os modelos em `lab/gera_decoracao.py`, a tela e os sacos em `lab/gera_texturas_decoracao.py`; a receita da
  delegacia e a sala saqueada.

#### 10. A mesa de interrogatório, chumbada, com a argola (`mesa_de_interrogatorio`)
- **Tipo:** bloco (decoração).
- **Onde:** a sala de interrogatório (item 40) ou, na delegacia de um andar, o canto da sala grande (troca a ilha de hoje em 60%): 1 por
  delegacia.
- **O que é:** a mesa de aço chumbada: o tampo cinza de 16 × 14 px a 12 px de alto, os pés soldados nas sapatas com os 4 parafusos, a
  **argola** de ferro escuro soldada no meio do tampo; dos dois lados, a cadeira fixa de hoje ou a de madeira; às vezes, o copinho de
  plástico amassado e a pasta parda fechada. A luz é a luminária de teto emprestada de hoje (a calha apagada).
- **Variações:** só a argola; as **algemas** abertas presas na argola (os dois aros de 3 px, o cromado escuro, a corrente de 2 elos;
  30%); a pasta e o copinho; a cadeira do lado de lá tombada; gasta (a ferrugem nas sapatas, o tampo riscado).
- **Raridade:** ocasional (60% das delegacias; as algemas em 30% delas).
- **Por quê:** a mesa chumbada com a argola diz "interrogatório" sem palavra; as algemas abertas são a história sem gente.
- **Por que não existe:** inventário 1.2 e 1.3: o interrogatório de hoje é a mesa_de_escritorio (a ilha com as cadeiras de madeira, no
  `Interiores.delegacia`). A "mesa de interrogatório própria" foi proposta no plano da decoração (inventário 5.5;
  `docs/design/estudos/expansao/decoracao.md`, seção 2) e nunca feita: entra citando a origem. A argola, as algemas, o copinho e a
  pasta são novos.
- **Depende de:** a decoração: o móvel novo (inteiro e gasto: chumbada, não tomba) com as variantes desenhadas; a troca da ilha ou a
  receita do INTERROGATORIO (item 40).

#### 11. O espelho falso do interrogatório (`espelho_falso`)
- **Tipo:** bloco (decoração, na parede).
- **Onde:** a sala de interrogatório (80% delas); na delegacia de um andar, a parede junto da mesa chumbada (40%).
- **O que é:** o vidro espelhado escuro, no bloco de cima do piso (o lugar do relógio e do extintor): o painel de 16 × 12 px por bloco,
  o cinza-escuro esverdeado com o reflexo pálido numa faixa diagonal, a moldura de alumínio de 1 px; 2 ou 3 vizinhos emendam num espelho
  só (a moldura só nas pontas, como a barra da cadeira em longarina). Sem colisão.
- **Variações:** inteiro; trincado (a estrela de rachaduras da vidraça da frente 2G); estilhaçado (só a moldura e os cacos pretos nas
  quinas, a parede escura de trás à mostra); a moldura torta pendurada por uma ponta; de 1, 2 ou 3 blocos.
- **Raridade:** ocasional: só na delegacia, junto do interrogatório.
- **Por quê:** é o objeto que identifica a sala na hora; o estilhaçado conversa com o vidro que o jogador quebra.
- **Por que não existe:** inventário 1.2 (o único espelho é o espelho_de_banheiro, com o armarinho) e 2.11 (o vidro só nas janelas).
- **Depende de:** a decoração: o móvel novo na parede (o CIMA, sem colisão) com a emenda dos vizinhos (a lógica da longarina); a arte
  da rachadura da vidraça; a receita do INTERROGATORIO.

#### 12. A central de rádio, o rádio de base e os rádios de mão (`central_de_radio`)
- **Tipo:** bloco (decoração), mais uma variante da mesa de escritório.
- **Onde:** delegacia (o plantão: 70%, 1); bombeiros (o plantão, a sala do lado da garagem: 70%, 1); a cabine da praça (item 8, 50%); a
  sala de controle da subestação e da indústria (20%); a variante na mesa: delegacia, bombeiros, sala de controle.
- **O que é:** (a) o **rádio de base**, a variante nova da mesa: a caixa preta de 8 × 4 × 6 px com os botões e o mostrador verde
  apagado, o microfone de mesa no pedestal (ou o de mão no gancho), a caixinha do alto-falante, o fio da antena subindo pela parede; (b)
  a **central**, o móvel próprio: a estante baixa de aço de 16 × 20 × 10 px com 2 ou 3 rádios empilhados nos nichos e, em cima, o
  **carregador** dos rádios de mão (6 rádios pretos de pé, de 2 × 6 px, com a antena de borracha; 2 a 4 faltando: os buracos), os
  cabos pendurados atrás. Tudo mudo e apagado.
- **Variações:** a variante na mesa; a central cheia; a central com os nichos vazios (levaram os rádios, ficaram os buracos e os cabos
  soltos); o microfone pendurado pelo fio até o chão; a central tombada de frente, os rádios no chão; gasta (o painel rachado).
- **Raridade:** ocasional: 1 por delegacia e por quartel.
- **Por quê:** o rádio ligava a polícia e os bombeiros ao mundo; mudo, é o retrato do mundo sem energia. O pedido nomeou o "rádio".
- **Por que não existe:** inventário 1.2: a mesa tem 6 desenhos (o monitor, o notebook, os papéis, a impressora, o telefone, a vazia),
  nenhum rádio. O estudo da parte 2 propôs "o telefone e o rádio de base" como variante (inventário 5.5; `estudo-vidro-e-decoracao.md`,
  B3): o telefone entrou, o rádio não; entra citando a origem. A central e o carregador são novos.
- **Depende de:** a decoração: a variante 7 da mesa_de_escritorio e o móvel novo da central (inteiro, gasto, tombado); a receita do
  PLANTAO (item 40) e a da sala de controle.

#### 13. O mapa da cidade e o quadro da investigação (`quadro_de_investigacao`)
- **Tipo:** bloco (decoração, na parede).
- **Onde:** delegacia (a sala grande ou a dos investigadores: 40%, 1 ou 2); o plantão dos bombeiros (só o mapa, 40%); a sala de
  controle (o mapa, 15%).
- **O que é:** o painel de cortiça no bloco de cima do piso (16 × 12 px): o **mapa** da cidade (a grade das ruas em linhas brancas de
  1 px sobre o bege, os quarteirões em manchas de cor, nenhum rio, nenhuma palavra), os **alfinetes** de cabeça colorida, as **fotos**
  (os retângulos cinza e sépia de 3 × 4 px com uma mancha escura indistinta: nenhum rosto) e o **barbante** vermelho de 1 px ligando os
  alfinetes.
- **Variações:** o mapa só; com os alfinetes; o quadro da investigação (as fotos e o barbante); meio despencado, preso por um canto; o
  mapa rasgado; as fotos caídas no chão embaixo (a camada passável); 2 ou 3 quadros emendados (a parede inteira: raríssimo).
- **Raridade:** ocasional (40% das delegacias); o de 3 emendados em 3% delas.
- **Por quê:** a parede da investigação conta que alguém procurava alguém, só com formas e linhas.
- **Por que não existe:** inventário 1.2 (o quadro_na_parede é de manchas sem desenho; o quadro branco está vazio); o mural de avisos
  (a cortiça com papéis sem escrita) foi proposto e nunca feito (5.5): o mapa, os alfinetes, as fotos e o barbante são novos.
- **Depende de:** a decoração: o móvel novo na parede com as variantes desenhadas e a emenda dos vizinhos; a arte por código (as
  grades de ruas sorteadas, o barbante).

#### 14. A máquina de escrever do escrivão (`maquina_de_escrever`)
- **Tipo:** variante (a 8ª da mesa de escritório).
- **Onde:** delegacia (as mesas do cartório: 25% das mesas); rara no escritório (2%) e na sala de controle (5%).
- **O que é:** a máquina de ferro (o verde-acinzentado ou o preto), 9 × 4 × 6 px, o rolo com a folha branca de pé (lisa, sem letra), as
  teclas redondas de 1 px em degraus; ao lado, a pilha de folhas e o papel-carbono.
- **Variações:** com a folha no rolo; sem a folha; coberta pela capa de plástico encardida; com ou sem a pilha de folhas.
- **Raridade:** ocasional na delegacia; rara fora dela.
- **Por quê:** a delegacia antiga, o escrivão batendo a ocorrência; quebra o monitor apagado repetido em toda mesa.
- **Por que não existe:** inventário 1.2: a mesa tem o monitor, o notebook, os papéis, a impressora, o telefone e a vazia; nem as
  variantes B da 5.5 têm a máquina.
- **Depende de:** a decoração: a variante 8 da mesa_de_escritorio (depois do rádio do item 12); a troca no tampo da delegacia.

#### 15. O fichário de gavetinhas (`fichario`)
- **Tipo:** bloco (decoração).
- **Onde:** delegacia (o cartório ou a sala grande: 40%); raro no escritório (5%).
- **O que é:** o fichário antigo de madeira escura (ou de aço cinza), 16 × 20 × 14 px: 3 colunas de 5 gavetinhas de 3 × 3 px, cada uma
  com o puxador de latão e o porta-etiqueta vazio.
- **Variações:** fechado; com 2 a 5 gavetinhas puxadas; uma gavetinha caída no chão e as **fichas** espalhadas em leque (os cartões
  brancos de 2 × 1 px, a camada passável); o revirado (todas puxadas, as fichas em volta: na sala saqueada); tombado.
- **Raridade:** ocasional: 40% das delegacias, 1.
- **Por quê:** é o "arquivo" da delegacia antiga, que o pedido nomeou; as fichas espalhadas são menores e diferentes dos papéis.
- **Por que não existe:** inventário 1.2 (o arquivo_de_aco de gavetas grandes, o arquivo_revirado, os papeis_espalhados, a papelada) e
  5.5 (as caixas de arquivo, propostas); nenhum fichário nem as fichas.
- **Depende de:** a decoração: o móvel novo (inteiro, gasto, tombado; pode ser guardado), o revirado na sala saqueada, as fichas como
  camada passável nova.

#### 16. O canto da identificação, a régua de altura e a câmera no tripé (`canto_da_identificacao`)
- **Tipo:** bloco (decoração: dois móveis e o arranjo).
- **Onde:** delegacia (a sala da identificação ou um canto da sala grande: 25%); a revista do presídio (30%, se a equipe do presídio
  não pedir).
- **O que é:** (a) a **régua de altura** no bloco de cima do piso: o painel cinza-claro de 16 × 16 px com as linhas pretas
  horizontais, a fina a cada 1 px e a grossa a cada 4 (nenhum número); (b) a **câmera no tripé**: as 3 pernas de alumínio de 1 px, 22
  px de alto, a câmera preta de 6 × 5 × 4 px com a lente, virada para a régua; o banquinho de hoje entre as duas.
- **Variações:** só a régua; a régua com a câmera a 2 blocos, de frente; o tripé tombado, a câmera no chão; o tripé sem a câmera
  (levaram); a régua descascada.
- **Raridade:** ocasional: 25% das delegacias.
- **Por quê:** a foto de fichamento é a imagem da delegacia no cinema e na TV; sem número, só as linhas.
- **Por que não existe:** inventário 1.2: nenhum desses objetos; nenhuma câmera nem tripé na decoração.
- **Depende de:** a decoração: a régua (na parede, sem colisão) e a câmera (alta; inteira, gasta, tombada); o arranjo do canto.

#### 17. Os riscos de contagem na parede da cela (`riscos_na_parede`)
- **Tipo:** bloco (decoração, na parede).
- **Onde:** cela (da delegacia e do presídio): 35% das celas, 1 por cela.
- **O que é:** os riscos arranhados no reboco: os grupos de 4 traços com o quinto atravessado (o traço de 1 px, cinza-claro sobre o
  reboco mais escuro), numa camada rente à parede, no bloco de cima do piso. Não é número nem letra: é risco.
- **Variações:** poucos (2 a 4 grupos num canto); a parede cheia (12 a 20 grupos em fileiras); com o desenho riscado (o sol de raios,
  a casinha de telhado em V); a contagem riscada por cima (o X).
- **Raridade:** ocasional: 35% das celas.
- **Por quê:** conta o tempo de quem ficou preso; o detalhe mais barato e mais forte da cela, o ambiente mais pobre da decoração.
- **Por que não existe:** inventário 6.4: a cela tem 6 móveis e nada na parede.
- **Depende de:** a decoração: o móvel novo na parede (sem colisão) com 3 desenhos; a receita da cela.

#### 18. A bandeja e a caneca da cela (`bandeja_da_cela`)
- **Tipo:** objeto pequeno (decoração).
- **Onde:** cela (30%); o refeitório do presídio (no chão, 10%).
- **O que é:** a bandeja de inox com as divisórias (8 × 1 × 6 px), a caneca de alumínio amassada (2 × 3 px) e a colher de plástico, no
  chão ou em cima do beliche de baixo; sem comida (no máximo a mancha escura seca).
- **Variações:** de pé encostada no beliche; virada de boca para baixo; só a caneca caída de lado; 2 ou 3 bandejas empilhadas; a
  sacola plástica transparente de roupas dobradas ao lado (15%).
- **Raridade:** ocasional: 30% das celas.
- **Por quê:** a cela ganha o que se usava nela; é o objeto pequeno e distinguível ("não meros pixels") dentro do prédio.
- **Por que não existe:** inventário 6.4; as bandejas foram propostas como variante das mesas da lanchonete e do refeitório (5.5) e
  nunca feitas: a bandeja no chão da cela é nova.
- **Depende de:** a decoração: o móvel pequeno (passável, sem colisão, 2 arranjos pela posição, como os miúdos); a receita da cela.

#### 19. A grade arrombada e a porta arrancada da cela (`grade_arrombada`)
- **Tipo:** variante (da grade_de_cela e da porta_de_cela).
- **Onde:** as celas de grade da delegacia (o canto da sala grande) e as da sala grande do presídio: 25% delas.
- **O que é:** os estados novos das barras de ferro escuro de hoje: (a) as duas barras do meio entortadas para os lados (o vão de 4
  px); (b) a barra serrada (o toco de cima e o de baixo, o pedaço do meio no chão); (c) a porta **arrancada**, deitada no chão da cela
  (passável); (d) a porta pendurada por uma dobradiça, torta, a quina no chão.
- **Variações:** as quatro acima; a ferrugem mais forte nos pontos da força.
- **Raridade:** ocasional: 25% das celas de grade.
- **Por quê:** estados quebrados que criam decoração nova; a delegacia ganha a história da fuga, que hoje só o presídio conta.
- **Por que não existe:** inventário 1.2 (a grade é inteira e gasta, a porta só aberta) e 2.15 (o arrombado do presídio é do desenho
  das Ruínas).
- **Depende de:** a decoração: o estado novo nos dois móveis (o arrombado; a porta caída como o tombado); o sorteio em `Arranjo.cela`.

#### 20. Os armários abertos e arrombados (`armarios_arrombados`)
- **Tipo:** variante (do armario_de_bombeiro, do armario_de_armas e do armario_de_aco).
- **Onde:** bombeiros (o vestiário), delegacia (o armário de armas), escola, galpão, oficina e mecânica (o armário de aço): só os que a
  receita põe (nascem vazios), nunca o guardado com o loot.
- **O que é:** o estado **aberto**: (a) o de bombeiro, uma ou duas das 3 portas estreitas escancaradas, dentro a farda pendurada no
  gancho ou o vazio com a prateleira e o capacete; (b) o de armas, as duas portas abertas, o cadeado cortado no chão, dentro o **suporte
  vazio** (a régua de encaixes, nenhuma arma: o que fala é a falta); (c) o de aço, a porta entortada para fora, as prateleiras vazias,
  as coisas caídas na frente.
- **Variações:** 1 porta aberta ou todas; a porta arrancada no chão; a porta torta pendurada; o de bombeiro com a farda ou vazio; o de
  armas aberto e vazio.
- **Raridade:** ocasional: 25% dos armários da receita; o de armas aberto em 20% das delegacias, sempre vazio.
- **Por quê:** os estados "saqueado" e "quebrado" nos móveis que mais pedem por isso; o vestiário deixa de ser uma fila de portas
  iguais.
- **Por que não existe:** inventário 1.2: o armário de armas é "fechado e vazio"; o de bombeiro e o de aço têm o inteiro, o gasto e o
  tombado; nenhum aberto.
- **Depende de:** a decoração: o estado novo nos 3 móveis; o sorteio na receita (o guardado nunca sai aberto). **Para o dono:** o
  armário de armas aberto e vazio vale, ou ele fica sempre fechado (a regra 5.1)?

#### 21. O pátio de apreensão, as motos amontoadas (`patio_de_apreensao`)
- **Tipo:** cena (Carros, no pátio das Ruínas).
- **Onde:** o pátio murado atrás da delegacia: 20% das delegacias da metrópole, 8% das da vila.
- **O que é:** o pátio de trás (o muro com o alambrado e o portão de aço, hoje só com os tambores e os pneus) cheio dos veículos
  apreendidos: 6 a 14 **motos** de rua (as de hoje) em fileiras no muro, no descanso, deitadas umas sobre as outras, algumas sem roda
  (apoiadas no cárter); 1 a 3 **carros** (o hatch, o sedã) sem rodas e sem portas, na ferrugem mais forte; a bicicleta jogada; os pneus
  soltos.
- **Variações:** só motos (o "cemitério de motos"); motos e carros; o monte (as motos deitadas em 2 alturas num canto, as rodas para o
  alto); a fileira certinha; o pátio meio vazio (3 motos e a mancha de óleo); a viatura velha sem rodas no meio (10%).
- **Raridade:** ocasional: ~1 pátio a cada 5 metrópoles; um por prédio.
- **Por quê:** o pátio de apreensão com as motos apodrecendo ao sol é muito brasileiro e muito pós-apocalíptico; dá uso ao pátio.
- **Por que não existe:** inventário 4.1: os veículos da delegacia são só a viatura e o ônibus de presos na frente (NaFrente); o pátio
  de trás só tem tambores e pneus.
- **Depende de:** as Ruínas: publicar o retângulo do pátio (como o `PrediosDoPresidio.patioDosVeiculos`); o Carros: um lugar novo
  como o NoPresidio, com as motos e os carros de hoje (a moto sem roda, que o modelo manda nunca sortear, vale só aqui), a Pegada e o
  `Vagas.cabe`.

#### 22. A teresa, os lençóis amarrados da fuga (`teresa`)
- **Tipo:** cena (Ruínas).
- **Onde:** o muro do pátio da delegacia (5% das delegacias); a muralha do presídio junto do rombo da fuga ou a janelinha de um
  pavilhão (20% dos presídios com rombo, se a equipe do presídio não a pedir).
- **O que é:** os lençóis e os cobertores amarrados em corda: a faixa de pano de 3 px de largo com o nó de 4 px a cada bloco, pendendo
  do alto do muro (ou da grade da janela) até o chão do lado de fora, 4 a 8 blocos; as cores alternando (o branco encardido, o azul
  desbotado, o listrado do colchão do beliche); em cima, amarrada na barra ou no alambrado.
- **Variações:** inteira até o chão; curta (acaba a 2 blocos do chão: não chegou); partida (o pedaço de cima pendurado, o resto
  amontoado no pé do muro); na janela da cela; duas lado a lado.
- **Raridade:** raríssima: a cena da fuga; no máximo uma por prédio; ~1 a cada 20 metrópoles na delegacia.
- **Por quê:** conta a fuga sem gente; é o símbolo de fuga de cadeia mais conhecido do Brasil; o rombo do presídio ganha o "como".
- **Por que não existe:** inventário 2.15 (o rombo é o pedaço da muralha no chão; nada pende de muro nem de janela); nenhum lençol no
  jogo (só o colchão listrado).
- **Depende de:** as Ruínas: um bloco novo de pendurar (o meio, a ponta de cima amarrada, a de baixo, o monte; sem colisão), a peça no
  desenho da delegacia (o muro) e do presídio; a textura do pano por código.

### D. O quartel dos bombeiros por dentro

#### 23. O EPI de prontidão, o cabideiro aberto e as botas com a calça (`epi_de_prontidao`)
- **Tipo:** bloco (decoração: dois móveis).
- **Onde:** bombeiros: a garagem, ao lado das baias (60% dos quartéis); o vestiário (40%); o quartel do aeroporto.
- **O que é:** (a) o **cabideiro de prontidão**: a estante aberta de tubo de aço vermelho, 16 × 28 × 12 px (alto), com 2 ou 3 ganchos:
  os **casacos** de combate pendurados (o caqui ou o preto, as 2 faixas refletivas de 1 px, o cinza-limão desbotado, no tronco e nas
  mangas), o capacete na prateleira de cima (o amarelo, o vermelho ou o branco do chefe), as botas embaixo; (b) o **kit de saída
  rápida**: no chão, junto da baia, o par de botas de borracha preta com a calça de combate arriada em volta (a sanfona da calça sobre o
  cano, os suspensórios por cima), 8 × 10 × 6 px, pronto para calçar. A farda é vazia: não é manequim.
- **Variações:** o cabideiro cheio (3 casacos), meio vazio (1 casaco, os ganchos nus), vazio (só os ganchos e um capacete), tombado de
  frente (os casacos e as botas no chão em volta); o kit inteiro, com uma bota tombada, com o casaco jogado em cima; a fileira de 2 a 4
  kits ao longo da baia (a prontidão inteira que nunca saiu).
- **Raridade:** ocasional: o cabideiro em 60% das garagens (é o que define a garagem do quartel); os kits em 40%.
- **Por quê:** o uniforme pronto para vestir, esperando um alarme que nunca veio: a história do quartel sem uma pessoa.
- **Por que não existe:** inventário 1.2 e 6.1: os bombeiros têm o armário de veneziana fechado, os capacetes no gancho, a mangueira
  enrolada, o banco, a mesa; nenhuma roupa, nenhuma bota; a garagem usa a receita de todo cômodo.
- **Depende de:** a decoração: o cabideiro (inteiro, gasto, tombado, alto) e o kit (inteiro, gasto, tombado, passável); a receita da
  GARAGEM (item 40): o kit do lado da baia, nunca dentro dela.

#### 24. O suporte dos equipamentos de respiração (`suporte_de_epr`)
- **Tipo:** bloco (decoração).
- **Onde:** bombeiros: a garagem (50%) ou a sala dos equipamentos; o quartel do aeroporto.
- **O que é:** a estante baixa de aço de 16 × 18 × 10 px com 3 lugares; em cada um, o conjunto de respiração autônoma: o **cilindro**
  curto (4 × 11 px; o amarelo, o preto fosco de carbono ou o cinza com a ponta verde) na placa de costas preta, as alças pendentes, a
  **máscara** facial vazia (o visor oval de plástico transparente amarelado, a borracha preta) pendurada pela tira.
- **Variações:** cheio (3); com 1 ou 2 lugares vazios; um conjunto caído no chão na frente (o cilindro deitado, a máscara virada); o
  visor trincado; o cilindro solto rolado no chão da garagem (o pequeno, sozinho; 20%).
- **Raridade:** ocasional: 50% das garagens, 1 por quartel.
- **Por quê:** o equipamento de respiração é o objeto mais "bombeiro" depois do capacete; a máscara vazia, no mundo da radiação, pesa.
- **Por que não existe:** inventário 1.2: o único cilindro é o cilindro_de_oxigenio da enfermaria (o verde, de pé); nenhum EPR nem
  máscara.
- **Depende de:** a decoração: o móvel novo (inteiro, gasto, tombado) e o cilindro solto; a receita da GARAGEM.

#### 25. A roupa de produtos perigosos e o contador de radiação (`roupa_de_protecao_quimica`)
- **Tipo:** bloco (decoração).
- **Onde:** bombeiros (a sala dos equipamentos ou a garagem: 30% dos quartéis; o do aeroporto, 30%); a sala de controle da planta
  química (10%).
- **O que é:** a roupa encapsulada, vazia, no cabide de parede: o macacão inteiro de borracha amarela (ou laranja), 14 × 28 × 5 px
  (alto), o capuz com o **visor** largo de plástico amarelado (atrás dele, a parede: nenhum rosto), as luvas e as botas pretas presas,
  o zíper de 1 px. Ao lado, às vezes, o **contador de radiação** na prateleira: a caixa amarela de 6 × 4 × 4 px com a sonda no cabo
  espiral e o mostrador de agulha só com os traços, apagado.
- **Variações:** pendurada inteira; caída amontoada no chão (o macacão murcho, o visor para cima); rasgada; duas lado a lado; o cabide
  vazio com o contador sozinho; a laranja.
- **Raridade:** rara: 30% dos quartéis, 1.
- **Por quê:** depois do holocausto nuclear, a roupa que ninguém vestiu e o contador mudo falam da lore sem mudá-la.
- **Por que não existe:** inventário 1.2: nenhuma roupa de proteção nem detector; o manequim é da loja de roupa.
- **Depende de:** a decoração: o móvel novo (inteiro, gasto, tombado, alto), o contador como variante; a receita da GARAGEM.

#### 26. O desencarcerador, as ferramentas hidráulicas de resgate (`desencarcerador`)
- **Tipo:** bloco (decoração).
- **Onde:** bombeiros (a garagem: 35%, no chão junto da baia ou na bancada); o resgate na rodovia (item 39: sempre).
- **O que é:** o **alargador** (a pinça expansora amarela ou laranja de 12 × 5 × 4 px, as duas garras de aço cinza), o **cortador** (o
  tesourão de lâminas curvas), a **motobomba** (a caixa de 10 × 8 × 8 px na armação de tubo, o tanque laranja) e as mangueiras
  hidráulicas enroladas (a preta e a laranja, de 1 px).
- **Variações:** o alargador sozinho; o cortador sozinho; o conjunto (a motobomba ligada às duas ferramentas: 2 blocos); desbotado; na
  bancada de ferramentas da garagem.
- **Raridade:** rara: 35% dos quartéis, 1.
- **Por quê:** o equipamento de resgate que o pedido nomeou; junto do carro do teto cortado, conta o resgate que parou no meio.
- **Por que não existe:** inventário 1.2 (nenhuma ferramenta de resgate; a bancada tem a morsa e o painel vazio) e 4.1.
- **Depende de:** a decoração: o móvel novo (inteiro e gasto; o conjunto de 2 blocos); no resgate da rodovia, o Carros escreve o mesmo
  bloco (um desenho por objeto real), como a decoração empresta a mala do Carros.

#### 27. A escada de bombeiro, a prolongável (`escada_prolongavel`)
- **Tipo:** bloco (Ruínas, emprestado pela decoração).
- **Onde:** bombeiros: a garagem (no suporte de parede ou encostada: 50%); por fora, encostada na torre de treino no telhado (30%).
- **O que é:** a escada de 2 lances: os trilhos de alumínio (ou de madeira com as pontas pintadas de vermelho), os degraus redondos a
  cada 4 px, o gancho na ponta (a mesma arte da escada do teto do caminhão). Três formas: no **suporte** de parede (deitada em 2
  ganchos, 2 blocos de comprido, a 20 px do chão); **encostada** (inclinada, ~29 px de alto, os pés a 6 px da parede); **caída** no chão
  (2 blocos, passável).
- **Variações:** 1 ou 2 escadas no suporte; a de alumínio ou a de madeira; caída; com um degrau quebrado; dobrada (o lance de cima
  torto).
- **Raridade:** ocasional: 50% das garagens; a da torre em 30% dos quartéis.
- **Por quê:** a escada é o símbolo do bombeiro junto com a mangueira; a da torre dá vida ao lado de fora do quartel.
- **Por que não existe:** inventário 4.2 (a escada só deitada no teto do caminhão, 75%), 2.12 (a escada de mão do jogo é do Material
  das obras) e 5.5 (a escada de abrir, a de loja, proposta e nunca feita: a de bombeiro é outra).
- **Depende de:** as Ruínas: o bloco novo com as 3 formas (a de fora da torre é do desenho dos bombeiros: a decoração não põe ao ar
  livre); a decoração empresta o bloco para a garagem.

#### 28. O poste de descida, o cano dos bombeiros (`poste_de_descida`)
- **Tipo:** bloco (Ruínas, com o furo no desenho).
- **Onde:** bombeiros (o quartel da cidade e o do aeroporto: 50%), no fundo da garagem, junto da escada.
- **O que é:** o cano de latão de 2 px (escurecido, as manchas verdes de azinhavre) do chão da garagem até o teto do alojamento,
  passando pelo **furo** na laje (o vão de 1 bloco com o guarda-corpo de tubo vermelho em volta, no andar de cima, e a portinhola);
  embaixo, o **tapete** redondo de borracha preta (12 px de diâmetro, 1 de alto, passável).
- **Variações:** inteiro; **arrancado** (o cano deitado no chão da garagem, 2 a 3 blocos, e o furo aberto lá em cima: o buraco no chão
  do alojamento, onde o jogador pode cair); o furo tapado com as tábuas mortas; só o tapete; o guarda-corpo torto.
- **Raridade:** ocasional: 50% dos quartéis, um por quartel.
- **Por quê:** é o objeto mais icônico do quartel; o furo aberto é uma boa armadilha de exploração.
- **Por que não existe:** proposto no estudo da parte 2 (`estudo-vidro-e-decoracao.md`, B3: o poste de descida, prioridade C) e nunca
  feito (inventário 5.5): entra citando a origem; o furo, o guarda-corpo, o tapete e o arrancado são novos.
- **Depende de:** as Ruínas: o desenho dos bombeiros abrir o vão na laje e pôr o guarda-corpo e o cano (a decoração não muda o prédio;
  o poste de rua de 4 px é grosso demais); o desenho muda (o HashDeAntes: o dono decide); o tapete pela decoração.

#### 29. A mangueira desenrolada no chão (`mangueira_estendida`)
- **Tipo:** variante (a mangueira_enrolada de hoje, desenrolada).
- **Onde:** bombeiros (a garagem: do rolo até a porta da baia, 30%); a traseira do caminhão com a persiana aberta (20%: a mangueira sai
  do carretel e corre pelo asfalto); a cena rara da rua: do caminhão até o hidrante (item 33), no máximo 1 por metrópole.
- **O que é:** a fita chata de 4 px de largo e 1 de alto (a mesma lona e a mesma trama da enrolada), murcha, correndo pelo chão em
  pedaços de um bloco: a reta, a curva de 90 graus, a curva aberta e a ponta com o **engate** de latão e o **esguicho**. Passável, sem
  colisão.
- **Variações:** a reta, a curva, o S; a ponta com o esguicho; o engate de duas mangueiras; meio enrolada (o rolo do começo pela
  metade); achatada e rasgada; suja de terra (na rua).
- **Raridade:** ocasional no quartel; rara na rua.
- **Por quê:** a variação que cria decoração nova (a enrolada que se desenrola); o caminho da mangueira guia o olhar até a história.
- **Por que não existe:** inventário 1.2 (a mangueira_enrolada, só o rolo de pé) e 4.2 (os carretéis ficam dentro da traseira).
- **Depende de:** a decoração: o móvel de camada novo com as formas pela ligação com o vizinho (como a passagem); na rua, o passo da
  calçada da decoração (o LixoNasRuas já põe na calçada e na pista); o Carros: o caminhão com a persiana aberta (item 37).

#### 30. O caminhão na baia e a baia vazia (`caminhao_na_baia`)
- **Tipo:** cena (Carros e decoração, nas baias das Ruínas).
- **Onde:** as baias da garagem dos bombeiros (o quartel da cidade e o do aeroporto).
- **O que é:** o veículo **dentro** da garagem, de frente para o portão: o caminhão de bombeiro de hoje (8 × 2,5 blocos, 2,9 de alto:
  cabe na baia de 4 de largo, 9 a 11 de fundo e 3 de pé-direito) ou um da frota do item 35, com a porta de aço da baia fechada (só quem
  entra acha), meio aberta (o para-choque aparecendo) ou sem porta (a sorte de hoje do desenho). E a **baia vazia**: a mancha de óleo
  escura no lugar do motor, os 2 calços amarelos de roda, o kit de prontidão ao lado (item 23): o caminhão saiu e não voltou.
- **Variações:** o caminhão na baia (40% das baias); a baia vazia com a mancha e os calços (40%); a baia vazia sem nada (20%); o
  caminhão com as persianas abertas e os equipamentos no chão em volta (20%); o caminhão sem as rodas, no eixo; a porta da baia fechada,
  meio aberta ou sem porta.
- **Raridade:** ocasional: 40% dos quartéis, no máximo 1 caminhão por quartel.
- **Por quê:** a garagem é o maior cômodo do quartel e hoje tem só a receita genérica; achar o caminhão atrás da porta fechada é a
  surpresa da exploração.
- **Por que não existe:** inventário 4.1 (o caminhão só na frente do quartel, 10%), 6.1 ("nada na garagem") e 6.5. A mancha de óleo foi
  proposta (5.5, a lista B) e nunca feita: entra citando a origem.
- **Depende de:** as Ruínas: o desenho dos bombeiros publicar as baias (como o `PrediosDoPresidio.patioDosVeiculos`); o Carros: um
  lugar novo como o NoPresidio (a Pegada, o `Vagas.cabe`); a decoração: a baia ocupada livre, a mancha e os calços na vazia (a GARAGEM,
  item 40).

### E. O quartel por fora e os bombeiros na cidade

#### 31. O que pende da torre de treino: as mangueiras e a corda de rapel (`mangueiras_e_corda_da_torre`)
- **Tipo:** bloco (Ruínas: dois blocos de pendurar).
- **Onde:** a torre de treino dos bombeiros (o quartel da cidade e o do aeroporto).
- **O que é:** (a) as **mangueiras penduradas** para secar dentro do poço da torre (o uso de verdade dela): 1 a 3 fitas de lona de 4
  px de largo, do teto da torre até 1 bloco do chão dela, retas, com o engate de latão embaixo; vistas pelas janelas abertas; (b) a
  **corda de rapel** por fora: a corda de 2 px (o laranja, o azul ou o verde desbotados, a trama de 1 px), presa na janela de cima com o
  mosquetão, descendo pela face de fora até o telhado ou, na face que é a parede de fora do prédio (a torre fica no canto do fundo), até
  o chão (12 a 16 blocos).
- **Variações:** 1, 2 ou 3 mangueiras; uma caída amontoada no pé da torre; a corda inteira até o chão; partida, pendurada pela metade;
  enrolada no chão (o monte); duas cordas; nada (a torre vazia de hoje, 30%).
- **Raridade:** comum na torre: 70% das torres têm uma das duas (é o que define a torre).
- **Por quê:** a torre hoje é um poço vazio; o que pende dela se vê de longe e diz "quartel" antes do letreiro.
- **Por que não existe:** inventário 2.15 (a torre é só desenho) e 6.1 ("nada na garagem nem na torre de treino").
- **Depende de:** as Ruínas: os 2 blocos (o meio, a ponta de cima, a de baixo, o monte; sem colisão; a corda escalável como a escada do
  jogo, se o dono quiser) e as peças no desenho da torre (`Estabelecimentos.bombeiros`); a arte da mangueira igual à da enrolada.

#### 32. A sirene de alerta da defesa civil (`sirene_de_alerta`)
- **Tipo:** estrutura (Ruínas).
- **Onde:** no alto da torre de treino (40% dos quartéis); no poste da praça da vila (10% das vilas); no parque ou numa praça de
  avenida da metrópole e na beira da rotatória (1 por metrópole em 50% delas).
- **O que é:** o poste de 8 a 10 blocos (o poste de hoje, o cano de 4 px) com, no alto, a **cabeça**: as 4 cornetas cinza (os cones
  quadrados de 6 × 6 × 8 px virados para os 4 lados, a boca escura) ou o "cogumelo" antigo (o rotor cilíndrico de 8 px com o chapéu e as
  fendas); a caixa de comando de chapa no pé do poste (a porta com o cadeado), o cabo preso por abraçadeiras. Mudo, apagado,
  enferrujado.
- **Variações:** as 4 cornetas; 3 (uma caída no pé do poste); o cogumelo; o poste torto; o poste caído, a cabeça no chão; a caixa de
  comando aberta, os fios cortados.
- **Raridade:** rara: ~1 por metrópole, 1 a cada 10 vilas; na torre, 40% dos quartéis.
- **Por quê:** no mundo do holocausto nuclear, a sirene é o último aviso que alguém ouviu; ancora a ambientação na lore sem tocá-la e se
  vê de longe no horizonte.
- **Por que não existe:** inventário 2.3 e 2.4 (nenhuma sirene na rua nem na energia) e 6.6.
- **Depende de:** as Ruínas: o bloco da cabeça (inteira, sem uma, caída) e a caixa de comando; o `peca_do_poste` de hoje; o lugar na
  Sinalizacao (a reserva como a do semáforo) e no desenho da torre.

#### 33. O hidrante de coluna (`hidrante_de_coluna`)
- **Tipo:** bloco (Ruínas, peça de rua).
- **Onde:** na frente do quartel (60%), do hospital, do shopping, da escola, do mercado e das plantas industriais (25% cada); nas
  avenidas da metrópole, 1 a cada ~120 blocos de calçada (40% das quadras de avenida); na vila, só na rua da cruz (1 ou 2 por vila, 50%).
- **O que é:** o corpo de ferro fundido de 4 px de diâmetro e 13 de alto (o vermelho; o amarelo raro), a cabeça abaulada com a porca de
  cima, as 2 saídas laterais de 2 px com as **tampas** cromadas presas por corrente, a base com o flange; no chão junto, a tampa de
  ferro do registro (6 × 6 px, vermelha). Seco.
- **Variações:** inteiro; desbotado; sem as tampas (a corrente pendurada); **torto**, batido por um carro (inclinado 20 graus: 1 em
  cada 4 tortos tem o carro encostado, a cena do carro batido no poste); **arrancado**, deitado na calçada com o toco no chão; pintado de
  branco ou prata (5%); a ferrugem 1 a 3.
- **Raridade:** comum na avenida da metrópole (bem mais espaçado que o poste de luz); ocasional na vila.
- **Por quê:** é o objeto de rua mais "bombeiro" que existe e não está no jogo; quebra a calçada vazia; o batido conta a história.
- **Por que não existe:** inventário 6.6: conferido que não existe nenhum bloco nem desenho de hidrante.
- **Depende de:** as Ruínas: o bloco novo (em pé, torto, caído, como o cone; a ferrugem como a placa) e a coisa nova na Sinalizacao (a
  reserva na calçada); o Carros: o NoPoste aceitar o hidrante como alvo do carro batido.

#### 34. O abrigo de mangueira, a caixa de incêndio de parede (`abrigo_de_mangueira`)
- **Tipo:** bloco (decoração, na parede).
- **Onde:** os corredores e as salas grandes (30+) da TORRE, do SHOPPING e do TERMINAL, do HOSPITAL, da ESCOLA, do hall do EDIFICIO, do
  MERCADO, da DELEGACIA, dos BOMBEIROS e da indústria (se ela ganhar a parte 2); 1 por cômodo, em 25 a 40% deles, perto da escada ou da
  porta.
- **O que é:** a caixa de chapa vermelha de 16 × 12 × 4 px no bloco de cima do piso: a porta com o **visor** de vidro (10 × 7 px) e o
  trinco; dentro, a mangueira dobrada em zigue-zague (a lona bege) e o esguicho de latão; ao lado, às vezes, o **acionador** do alarme
  (a caixinha vermelha de 3 × 4 px com o botão) e a campainha redonda.
- **Variações:** fechado (o vidro inteiro e sujo); o vidro quebrado (os cacos no fundo da caixa); aberto e vazio (levaram a mangueira);
  a porta arrancada no chão embaixo; a mangueira meio para fora, pendurada até o chão; com o acionador e a campainha; desbotado.
- **Raridade:** ocasional: 25 a 40% dos cômodos grandes, 1 por cômodo.
- **Por quê:** existe em todo prédio comercial de verdade (o extintor já está); o vazio e o arrombado contam o saque.
- **Por que não existe:** inventário 1.2 (o extintor é o único equipamento de incêndio) e 6.6.
- **Depende de:** a decoração: o móvel na parede (o CIMA, sem colisão, como o extintor), a arte da mangueira; a indústria só se o
  `InterioresDaIndustria` ganhar o pós-passe (hoje não tem).

### F. Os veículos dos bombeiros

#### 35. A frota dos bombeiros: o auto-tanque, o auto-resgate e a picape de comando (`frota_dos_bombeiros`)
- **Tipo:** variante (as pinturas e os acessórios novos sobre o CAMINHAO_TANQUE, o CAMINHAO_BAU e a PICAPE_DUPLA).
- **Onde:** na frente do quartel (o sorteio de hoje, 10%: em metade das vezes um destes no lugar do caminhão); nas baias (item 30); na
  interdição do desabamento (a picape, item 5); no resgate da rodovia (o auto-resgate, item 39); no aeroporto (o auto-tanque).
- **O que é:** no vermelho da cidade (o A0342A, o 8E2E28 ou o verde-limão desbotado B8B848 do caminhão de hoje), com a faixa na cor 2 e
  a **chama** das portas do caminhão: (a) o **auto-tanque**: o caminhão-tanque de hoje, o giroflex na cabine, o carretel de mangueira
  atrás; (b) o **auto-resgate**: o caminhão-baú de hoje, as persianas de alumínio nos lados do baú, o giroflex e o holofote do teto; (c)
  a **picape de comando**: a picape dupla, o giroflex em barra, a caixa de ferramentas na caçamba, a escada curta no rack.
- **Variações:** as 3 pinturas; com e sem o giroflex; a caçamba vazia ou com a caixa; a persiana do resgate aberta; o verde-limão (10%
  das cidades); a ferrugem e os amassados de cada modelo.
- **Raridade:** ocasional: troca metade dos caminhões da frente e enche as baias; o número de veículos dos bombeiros quase não sobe.
- **Por quê:** o quartel de verdade tem frota; o mesmo caminhão em todo quartel é a "cara de padrão"; custa pouco (pintura e acessório
  sobre o modelo pronto).
- **Por que não existe:** inventário 4.1: o SERVICO tem só a viatura, a ambulância e o caminhão de bombeiro; o tanque, o baú e a picape
  dupla não têm a pintura dos bombeiros.
- **Depende de:** o Carros: a pintura dos bombeiros por cidade (a chama do `lab/veiculos/bombeiro.py` vai para o gerador, como pede a
  nota dele) e os acessórios (a chance 0 na ficha, a pintura liga); o NaFrente e o lugar das baias (item 30).

#### 36. O auto-escada e o resgate na janela (`auto_escada`)
- **Tipo:** veículo (Carros), com a cena raríssima do resgate.
- **Onde:** na frente do quartel da metrópole (25% deles, no lugar do caminhão) ou na baia; e o **resgate interrompido**: na rua de
  frente para um EDIFICIO ou uma TORRE, a escada erguida até uma janela do 4º ao 8º andar.
- **O que é:** o caminhão da escada mecânica: o chassi de 3 eixos de 10,5 × 2,5 blocos e 3,3 de alto, a cabine dupla vermelha (a frente
  do caminhão de bombeiro, a faixa e a chama da cidade), a **mesa giratória** atrás, a **escada** de 4 lances de aço recolhida deitada
  sobre o caminhão, o cesto na ponta (50%), as 4 **sapatas** laterais recolhidas ou baixadas no asfalto. Na cena: o grupo da escada
  girado (55 a 70 graus) e estendido até a janela, a ponta no peitoril (a vidraça estilhaçada, a fuligem em cima: o queimado estático,
  nada aceso), sem ninguém.
- **Variações:** a escada recolhida; as sapatas baixadas com a escada deitada; a **escada erguida** até a janela (raríssimo); erguida e
  torta, um lance dobrado pendurado; partida, os lances caídos na rua ao lado; com e sem o cesto.
- **Raridade:** rara (25% dos quartéis da metrópole); a escada erguida raríssima (no máximo 1 a cada ~10 metrópoles).
- **Por quê:** o resgate que parou no meio, com a escada encostada na janela de um prédio alto, é a imagem mais forte dos bombeiros; a
  escada inclinada se vê de muito longe e quebra a linha reta dos prédios.
- **Por que não existe:** inventário 4.1: o único veículo dos bombeiros é o auto bomba tanque (com a escada deitada no teto em 75%);
  nenhum veículo com uma peça erguida.
- **Depende de:** o Carros: o tipo novo na categoria SERVICO, o modelo em `lab/veiculos/` com o grupo da escada girado e estendido (o
  jogo já lê a rotação dos grupos); a escada erguida sem colisão (só a caixa do caminhão tem) ou a peça fora da caixa como capacidade
  nova (o dono decide); a cena: a planta da metrópole escolher o prédio alto de frente para a rua e a janela; a fuligem pelas Ruínas (o
  concreto queimado de hoje).

#### 37. As persianas abertas do caminhão de bombeiro (`persianas_abertas`)
- **Tipo:** variante (do caminhão de bombeiro de hoje).
- **Onde:** o caminhão de bombeiro de todo lugar (a frente do quartel, a baia, a rua).
- **O que é:** uma ou mais das 8 **persianas** de alumínio dos compartimentos (4 de cada lado) levantadas, enroladas no alto (a faixa de
  3 px), mostrando o compartimento: as prateleiras de alumínio com os rolos de mangueira (a lona bege), os cilindros do EPR, as
  ferramentas amarelas, as caixas, ou o vazio (saqueado). A persiana de trás (o porta-malas de hoje) já levanta.
- **Variações:** 1 aberta; 2 a 4 de um lado; todas; cheio; vazio; o que caiu no chão do lado (o rolo de mangueira, o cilindro, o
  cone); a persiana arrancada, a placa no chão como a porta caída do carro.
- **Raridade:** ocasional: 35% dos caminhões.
- **Por quê:** o caminhão ganha o "dentro" que o jogador quer ver; o vazio conta o saque, o cheio conta que ninguém voltou.
- **Por que não existe:** inventário 4.1 e 4.2: só a persiana de trás abre; as 8 dos lados são textura fechada.
- **Depende de:** o Carros: os grupos novos no `lab/veiculos/bombeiro.py` (cada persiana como uma porta que levanta, o compartimento com
  as prateleiras e a carga), o espaço na textura de 512 (conferir quando a máquina estiver livre); o sorteio pelo NaFrente, pelas baias e
  pela Frota (os de antes não mudam); as peças no chão pelo JuntoDosCarros.

#### 38. O carro contra incêndio do aeroporto, o CCI (`cci_do_aeroporto`)
- **Tipo:** veículo (Carros).
- **Onde:** o quartel dos bombeiros do aeroporto (80% dos aeroportos têm: 1 ou 2, na frente ou nas baias); perto de um avião destruído
  (25% das cenas de avião destruído do aeroporto: o CCI parado a 15 a 25 blocos, o canhão virado para o avião).
- **O que é:** o caminhão baixo e largo de 3 eixos (6 × 6): 11 × 3 × 3,4 blocos, a cabine larga avançada com o para-brisa grande, a
  carroceria lisa de cantos arredondados, o **canhão** grande no teto (o monitor de 8 px) e o pequeno no para-choque, as rodas grandes de
  terreno (raio 9), as persianas baixas. O amarelo-limão desbotado (60%) ou o vermelho (40%), a faixa refletiva.
- **Variações:** o canhão do teto para a frente ou de lado; as portas da cabine abertas; atolado na areia da pista (meio enterrado); o
  canhão do para-choque arrancado; amassado na frente; os pneus no aro.
- **Raridade:** rara: só nos aeroportos (~20% das metrópoles de raio 492+).
- **Por quê:** o dono nomeou os bombeiros e os aeroportos; os do aeroporto hoje usam o caminhão da cidade; o CCI ao lado do avião
  destruído conta que tentaram.
- **Por que não existe:** inventário 4.1 (nenhum veículo de bombeiro de aeroporto) e 6.1 (os bombeiros do aeroporto, "idem").
- **Depende de:** o Carros: o tipo novo na categoria SERVICO; o NoAeroporto pôr na frente do quartel (a
  `PlantaDoAeroporto.CHANCE_BOMBEIROS`) e perto das CenasDosAvioes (a Pegada); sem fogo: só o queimado de hoje em volta do avião.

#### 39. O carro do teto cortado: o carro de treino e o resgate interrompido (`carro_do_teto_cortado`)
- **Tipo:** variante (do hatch e do sedã), com uma peça solta nova e a cena da rodovia.
- **Onde:** (a) o pátio de trás do quartel (o **carro de treino**: 30% dos quartéis); (b) a rodovia e a rua (o **resgate
  interrompido**: raríssimo); (c) o pátio de apreensão (5%).
- **O que é:** o hatch ou o sedã de hoje com o **teto cortado**: as colunas A, B e C cortadas rente (os tocos de 2 px), o teto inteiro
  jogado virado ao lado (a peça solta nova, 2,5 × 1,5 blocos), as portas tiradas e encostadas, o para-brisa dobrado para a frente. O de
  treino: sem rodas, sobre 4 pneus empilhados ou sobre tambores, a pintura gasta. O resgate: o carro batido de frente (os amassados de
  hoje), o desencarcerador no chão do lado (item 26), 3 a 5 cones, a fita zebrada (item 5) e, em 50%, o caminhão ou o auto-resgate
  parado atrás, as persianas abertas.
- **Variações:** o teto ao lado, virado, ou jogado no acostamento; só as portas tiradas; o de treino sobre os pneus ou sobre os
  tambores; o resgate com ou sem o caminhão; de lado (o capotado).
- **Raridade:** rara no pátio do quartel; raríssima na rodovia (λ ≤ 0,1 por 10 km).
- **Por quê:** o teto cortado se reconhece de longe; junta o carro, o desencarcerador, os cones e o caminhão (a integração pedida em
  16/10/2026); a rodovia, que não tem cena nenhuma além dos carros, ganha uma.
- **Por que não existe:** inventário 4.1 e 4.3: nenhum carro com o teto cortado, nenhuma peça solta do teto; 5.4: o carro partido ao
  meio (aprovado) é outra coisa.
- **Depende de:** o Carros: a variação nova em `Variacoes` (o grupo do teto some, as colunas cortadas no hatch e no sedã), a peça nova
  do teto no JuntoDosCarros, a cena da rodovia na Frota (o sorteio próprio, como o engarrafamento); o carro de treino pede que o desenho
  dos bombeiros publique o pátio de trás (como o item 21); o desencarcerador emprestado da decoração.

### G. A capacidade

#### 40. Os cômodos do quartel e da delegacia (`comodos_do_quartel_e_da_delegacia`)
- **Tipo:** capacidade (decoração; as Ruínas na delegacia).
- **Onde:** os prédios BOMBEIROS (o da cidade e o do aeroporto) e DELEGACIA.
- **O que é:** hoje todo cômodo dos bombeiros recebe a mesma receita, e a delegacia tem só a sala grande e as celas (toda sala de 4 a 20
  vira cela). A capacidade separa os cômodos pelo que eles são no desenho. Nos **bombeiros**, sem mudar o desenho: a **GARAGEM** (o
  cômodo do térreo das portas de aço: as baias livres, os kits, o cabideiro, os EPRs, o desencarcerador, as escadas, os cones
  empilhados, a mangueira estendida, o poste de descida, e a maca já aprovada), o **PLANTÃO** (a sala do lado, o escritório do desenho:
  a central de rádio, o mapa, a mesa) e o **ALOJAMENTO** (o andar de cima: o beliche de ferro de hoje, os armários de bombeiro, a mesa de
  jantar, o sofá com a TV de tubo, a roupa de proteção). Na **delegacia**, com o desenho: o andar de cima em 2 ou 3 salas (o
  **INTERROGATÓRIO** de 9 a 16 células: a mesa chumbada, as 2 cadeiras, o espelho falso; a sala de **PROVAS** de 6 a 12: o armário de
  provas, o fichário; o **CARTÓRIO**: as mesas com a máquina de escrever), o **PLANTÃO** na frente do térreo (o balcão, a central) e o
  canto da identificação.
- **Variações:** a delegacia de 1 andar (o interrogatório vira o canto da sala grande, a troca da ilha de hoje); a de 2 andares, com as
  salas; o quartel de 2 ou de 3 baias; o do aeroporto.
- **Raridade:** — (é a casa das peças novas: cada peça tem a chance dela).
- **Por quê:** sem isso, as peças novas caem todas na mesma sala; com isso, cada porta mostra outro cômodo ("nada com cara de padrão"
  dentro do mesmo prédio).
- **Por que não existe:** inventário 6.5 ("a garagem e o alojamento dos bombeiros são a receita dos bombeiros"; "toda sala de 4 a 20
  células da delegacia vira cela"), 6.1 e 5.5 (o alojamento do quartel, ambiente reservado, nunca feito).
- **Depende de:** a decoração: os ambientes novos no fim de `Ambiente` (GARAGEM_DOS_BOMBEIROS, PLANTAO, ALOJAMENTO, INTERROGATORIO,
  SALA_DE_PROVAS, CARTORIO) e a escolha pelo cômodo (o andar, a porta de aço, o tamanho) no `Interiores`; as Ruínas: as paredes de
  dentro do andar de cima da delegacia (`Estabelecimentos.delegacia`: o HashDeAntes muda, o dono decide); o InterioresTest e as plantas
  baixas do `PreviaDosInterioresTest`, quando a máquina estiver livre.

## Para o juiz e para o dono

**O que pode repetir outra equipe** (o juiz decide qual fica): o CCI (item 38) com a equipe dos aeroportos; a roupa de proteção (25) e a
torre de luz (7) com a dos militares; o hidrante (33) e o abrigo de mangueira (34) com a da rua e do lixo; a teresa (22), os riscos (17),
a bandeja (18), a grade arrombada (19) e o canto da identificação (16) com a do presídio, se houver.

**Propostos antes, que entram citando a origem** (inventário 5.5): a mesa de interrogatório (10), o rádio de base (12), o poste de
descida (28) e a mancha de óleo (30). O resto é novo.

**Pontos para o dono decidir:**
1. O armário de armas aberto e vazio (20) vale, ou ele fica sempre fechado (a regra "armas não são decoração")?
2. O furo aberto do poste de descida (28) é uma armadilha (o jogador cai no térreo): pode?
3. A corda de rapel (31) e a teresa (22) podem ser escaláveis, como a escada do jogo, ou são só decoração?
4. A delegacia (40) e o quartel (28) mudam de desenho (as paredes de dentro, o furo na laje): o HashDeAntes dos dois muda.
5. A escada erguida do auto-escada (36) passa fora da caixa do caminhão: fica sem colisão, ou o Carros ganha a peça fora da caixa?
6. A fuligem na janela do resgate (36) é o queimado estático de hoje; nada aceso. Vale?
7. A moto sem roda só no pátio de apreensão (21): o modelo de hoje manda nunca sortear a moto sem roda.

**O que não foi feito:** nada foi rodado (nem o gradle, nem os testes, nem o jogo, nem as prévias, nem o `lab/t_docs.py`); nenhum outro
documento foi mudado. Nenhuma divergência nova entre os docs e o código apareceu nesta leitura (as duas do inventário, 1.7, continuam).

Vizinhos: `docs/design/estudos/decoracao3/inventario.md` · [[14-a-decoracao]] · [[08-cidades-e-estradas]] · [[09-os-carros]] ·
`docs/design/estudos/expansao/m4a3-policia-presidios.md`   Origem: o pedido de 17/10/2026 em `docs/design/01-capitulo-1-ambientacao.md` ·
[[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] · [[sem-mobs-comuns]] · [[lore-intocavel]]
