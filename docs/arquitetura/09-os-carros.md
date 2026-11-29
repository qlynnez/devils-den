---
title: Os carros abandonados — o mod Carros (os veículos, onde ficam, a pose, os amassados, o desenho; os trens e o maquinário)
atualizado: 28/11/2026
cobre: mods/carros (DevilsDenCarros, BlocosCarros, TipoDeCarro, Carro, Mecanismo (a base 9 da frente 3C, a extensão e as 8 faltas da 4C), RegraDa4C2, Veiculos4C2, Pecas4C2, Busca4C2, Compartilhados4C2, OficinaDaMina4C2, CarrinhoEnterrado, Articulados, PatinetesEncostados, MalasDa4C2, CarroNaFita, AutoDeLinhaDoMetro, Helipontos4C2, Garagens4C2, LixaoDaVila4C2, RegraDa4C, Veiculos4C, Viaturas4C, Bombeiros4C, NaBase4C, Aeroporto4C, NaMineradora4C, Calcada4C, RegraDa3C, Veiculos3C, NaMineradora3C, Calcada3C, Taxis, CarrosFortes, VagoesDoMetro3C, Acrescimos3C, Frota, Mistura, Pinturas, Amassado, Postura, Vagas, NaFrente, NoPoste, NaCalcada, Bicicletarios, NoTrilho, NaRotatoria (desde 07/10/2026, o teste NaRotatoriaTest), Pegada, Estacionar, o pacote bloco (BlocoCarro, ParteDoCarro, CarroBlockEntity) e o client (DevilsDenCarrosClient, ModelosDosCarros, ModeloDoCarro, CarroRenderer); desde 20/11/2026 (a G0b da Alpha jogável), a ORDEM DAS PASSADAS com o Iris (OrdemDasPassadas e o OrdemDasPassadasTest; o roteiro alpha-g0b)), os trens e o maquinário no mundo do M4A1b (NaFerrovia, Composicoes, Sanfona, Maquinas, Trens; o teste ComposicoesTest), os modelos e as texturas (lab/gera_carros.py, lab/veiculos/, lab/amassados.py, lab/tipos_java.py, lab/previa_carros.py), o gancho Estrada.DEPOIS das Ruínas e os comandos carros e ir_carro do devilsden_dev (e os tipos dos trens do ferrovia ir, TrensNaFerrovia); o vagão do metrô do M4A1c (lab/veiculos/vagao_do_metro.py, Pinturas.doMetro; o lugar, VagoesDoMetro, está em 11-o-metro); a regra das rodas da via contínua de 07/10/2026 (o Trens.topoDoTrilho pelo ObrasDoTrilho.topoDoLastro, o truque apoiado nos eixos e inclinado: Trens.eixosDoTruque, alturaDoTruque, inclinaDoTruque, noTruque e giraNoTruque; a inclinação dos truques no Mecanismo, na CarroBlockEntity e no CarroRenderer; o mesmo no VagoesDoMetro; as rodas no ComposicoesTest e no VagoesDoMetroTest e o sinal no TrensTest); os veículos de serviço do ajuste do M4A1 (lab/veiculos/escada_de_embarque.py, trator_de_bagagem.py, carreta_de_bagagem.py, paleteira.py e _servico.py; Pinturas.daLogistica; NoAeroporto, Paleteiras; os testes NoAeroportoTest e PaleteirasTest; os comandos aeroporto ir e ferrovia ir com os tipos novos, IrNoAeroporto e LogisticaNaFerrovia); desde o M4A2a (08/10/2026), a Categoria.AVIAO no TipoDeCarro e os testes de antes que ficaram só para as outras categorias (o resto dos aviões em 13-os-avioes); desde o M4A2f e g (09/10/2026), os aviões fora dos aeroportos no Estacionar: os caídos das quedas (Quedas, CenasDasQuedas, ChaoDasQuedas; o QuedasTest) e os teco-tecos das pistas de terra (NasPistasDeTerra, ChaoDaPistaDeTerra; o NasPistasDeTerraTest), com o chão de fora do aeroporto (o construtor sem a planta do ChaoDosAvioes) e a mesa de fora do aeroporto (Avioes.Mesa); a conta deles está em 13-os-avioes; desde o M4A4 (15/10/2026), os VEÍCULOS MILITARES (a Categoria.MILITAR, os tipos JIPE, CAMINHAO_MILITAR, BLINDADO, HELICOPTERO e CACA, o Pinturas.militar, o Militares com o montar, o colocar e o transporte; lab/veiculos/_militar.py, jipe.py, caminhao_militar.py, blindado.py, helicoptero.py e caca.py; o número pintado do gera_carros.decalque; o teste MilitaresTest; a vitrine /dd militar do devilsden_dev, VitrineMilitar); desde 16/10/2026, a polícia e os presídios (M4A3: NoBloqueio, NoPresidio, Pinturas.presidio, o acessório grades do ônibus, o NaFrente.onibusNaDelegacia; o teste NoBloqueioTest); desde 16/10/2026, as PEÇAS SOLTAS junto dos carros (JuntoDosCarros e o ChaoDoMundo do Estacionar; os tipos PECA_RODA_DE_CARRO, PECA_PORTA_DE_CARRO, PECA_CAPO, PECA_PARA_CHOQUE, PECA_MIUDEZAS e PECA_PNEUS_EMPILHADOS; lab/veiculos/peca_*.py e _peca_carro.py; os testes JuntoDosCarrosTest e PreviaDasPecasSoltasTest; o /dd pecas do devilsden_dev, IrNasPecas); desde 16/10/2026, os carros da OFICINA mecânica (NaOficina, o carro do meio-fio da oficina no NaFrente; o teste NaOficinaTest); desde 17/10/2026, a ATUALIZAÇÃO DE VARIAÇÃO (a frente 1V): as peças reconhecíveis e as novas (PECA_FRENTE_DE_CARRO, PECA_MOTOR, PECA_RADIADOR, PECA_ENGRENAGENS; a arte comum do pneu; NaOficina.pecasNovas), a roda de avião deitada (CenasDosAvioes.pedido), as VARIAÇÕES RARAS (Variacoes; os acessórios da carga no teto, na caçamba e o baú de entrega, TipoDeCarro.ACESSORIOS_DA_VARIACAO e daVariacao; lab/veiculos/_carga_no_carro.py), a CARGA (Carga, o contrato com a decoração), o CAMINHÃO DE LIXO (CAMINHAO_DE_LIXO, NaColeta, Pinturas.daColeta; lab/veiculos/caminhao_de_lixo.py), o FILTRO DA COLETA e a carga no Estacionar (DeAntes.comVariacao); os testes VariacoesTest e NaColetaTest; o /dd pecas ir variacao e coleta; desde 18/10/2026, a DECORAÇÃO PARTE 3 (a frente 1C): a MOTO DA POLÍCIA (MOTO_DA_POLICIA, MotosDaPolicia, Pinturas.motoDaPolicia), o PATINETE (PATINETE, NaCalcada.daParte3, Pinturas.patinete), o CAMINHÃO FORA DE ESTRADA da mina com o número da frota (CAMINHAO_FORA_DE_ESTRADA, NaMineradora, Pinturas.foraDeEstrada), o CARRO PARTIDO AO MEIO (PECA_METADE_DIANTEIRA e PECA_METADE_TRASEIRA, CarroPartido, lab/veiculos/_metade.py), o CAMINHÃO DE LIXO NO ATERRO (NoAterroSanitario) e a carga da gôndola com o minério de ferro empobrecido (os materiais minerio_empobrecido e rachao do gera_carros); lab/veiculos/moto_da_policia.py, patinete.py, caminhao_fora_de_estrada.py e peca_metade_*.py; os testes MotoDaPoliciaTest, PatineteTest, NaMineradoraTest, NoAterroSanitarioTest e CarroPartidoTest; o /dd veiculos do devilsden_dev (IrNosVeiculos), o roteiro d3-veiculos.txt, a fonte veiculos3 do medidor (Veiculos3) e o caminhao_no_aterro da fonte integracao (Integracao); desde 30/10/2026 (a decoração parte 3, a frente 2B), o carro batido do bloqueio rompido e o helicóptero da queda no ermo (NaBase.daQueda) e o teste DigitalDosMilitaresTest; desde 30/10/2026 (a frente 2C), os veículos dos públicos e o atendimento de solo (RegraDa2C, Camburoes, NoPatioDaDelegacia, NoQuartel, Resgates, NoHospital, AtendimentoDeSolo, Destrocos2C, NaBase2C, Miudos2C, Veiculos2C; os 11 modelos novos, o xadrez da picape dupla e o caça em manutenção; os miúdos do lab/gera_miudos_2c.py), o teste Frente2CTest, o /dd veiculos2c (IrNosVeiculos2C), o Veiculos2CNasBuscasTest e o roteiro d3-2c.txt; desde 05/11/2026, o conserto das respostas do dono (o de dentro e os suportes do carro-forte, o material cofre e o decalque rasgo do gera_carros, o Frente3CTest.nenhumDecalqueNoArNoCarroForte; o caminhão na baia do NoQuartel e o Frente2CTest.aRespostaDoDonoSoMudaAsBaias; o roteiro d3-respostas.txt); desde 20/11/2026, O LOOT NOS VEÍCULOS (a L2 da Alpha jogável, os 2 pacotes: o pacote com.devilsden.carros.loot — Compartimento, CompartimentosDoVeiculo, PlanoDoLoot, LootDoVeiculo, ContainerDoVeiculo, AbrirVeiculo, MiudosQueGuardam —, o use e o derramar do BlocoCarro, o use do ParteDoCarro e do BlocoMiudo, a etiqueta loot e o getUpdateTag da CarroBlockEntity, o planejarLoot nas 4 linhas do Estacionar, a tag devilsden_ruinas:vasculhaveis do Carros; os testes CompartimentosDoVeiculoTest, PlanoDoLootTest, FichaSemLootTest e MiudosQueGuardamTest; o /dd loot veiculos do devilsden_dev, ComandosLootVeiculos e LootVeiculosPacote2; o GameTestsL2; os roteiros alpha-l2 e alpha-l2p2); desde 22/11/2026 (a B5 dos ajustes da Alpha), A TAMPA PRESA NA DOBRADIÇA (a moldura do vidro traseiro do hatch no lab/gera_carros.py, o sem teto sem a meia tampa, o TipoDeCarro.aberturaDaTampa e o TampaPresaNaDobradicaTest; o roteiro ajuste-b5); desde 28/11/2026 (a F6 da rota nova), AS VARIAÇÕES DO ARTICULADO E O ÔNIBUS DE 3 PARTES (a RegraDaF6; a Corrente, as variações, o montarCorrente e a vitrineMontada do Articulados; a caixa do meio ONIBUS_ARTICULADO_MEIO e a sanfona rasgada, lab/veiculos/_articulado.py e onibus_articulado_meio.py; o AlcanceDoEnumTest; a vitrine /dd articulados, VitrineDosArticulados; os roteiros rota-f6 e rota-f6-aba, o da revisão; desde a junção 35, o ArticuladosNoMapaDoJogoTest, as mesmas provas no mapa do jogo)
---

# Os carros abandonados (mod Carros)

## O que é

O mod `devilsden_carros` é o M4 do capítulo 1, os veículos abandonados. O pedido do dono, de
03/10/2026 ([[../design/01-capitulo-1-ambientacao]], "4. Carros abandonados"): carros enferrujados e
abandonados no meio da estrada; o botão direito abre o porta-malas ou as portas, com animação, para
procurar o loot; minerar o carro solta ferro, sucata de metal e outros itens. Por enquanto, decoração;
veículos que andam, no futuro. O plano em três passos é proposta do agente
([[../design/02-roteiro-capitulo-1]], "M4"). Hoje o mod tem o **M4a, os veículos no mundo**, com o ajuste
que o dono pediu em 06/10/2026 ([[veiculos-do-dono]]):
- **quinze tipos**, com modelos no formato do Blockbench (o `.bbmodel`, que o dono pode abrir e mexer):
  hatch, sedã, picape, van, picape cabine dupla, viatura de polícia, ambulância, ônibus, caminhões (baú,
  tanque, aberto e basculante), caminhão de bombeiro, moto e bicicleta;
- **onde ficam:** nas rodovias (sozinhos, na faixa ou meio no acostamento, e em engarrafamentos de 3 a
  8), nas ruas das vilas e das metrópoles (junto ao meio-fio), nas avenidas, nas vagas dos
  estacionamentos, junto das bombas dos postos, na frente do prédio de cada um (a viatura na delegacia, a
  ambulância no hospital), o ônibus parado em parte dos pontos, o carro batido no poste de luz e, nas
  cidades, motos e bicicletas nas calçadas (07/10/2026);
- **a pose:** de rodas, capotado, de lado ou na diagonal (no barranco, na areia), a moto no descanso ou
  deitada, a bicicleta deitada; na subida, o carro segue a rua;
- **os amassados:** cinco zonas (a frente, a traseira, o teto e os dois lados), cada uma numa forma, pela
  física da batida (o batido na beira, o atravessado, o engavetado da fila, o capotado);
- **nada com cara de padrão** ([[nada-com-cara-de-padrao]]): a cor em tons, a ferrugem (sempre, de
  pouca a muita), os vidros, as rodas (com pneu, só o aro ou sem roda), uma porta aberta ou faltando, os
  acessórios (o giroflex, a escada, o baú da moto) e duas tomadas das formas de amassado mais comuns;
- **o veículo ocupa os blocos dele:** dá para subir em cima, não dá para atravessar; quebrar um pedaço
  quebra o veículo todo (a sucata é o M4c; desde a L2 da Alpha jogável, 20/11/2026, o que ele guardava cai no chão);
- **o veículo guarda** (a L2 da Alpha jogável, 20/11/2026; o dono: "qualquer tipo de veículo pode ter loot dentro dele"): o clique
  por trás abre o porta-malas, a caçamba, o baú ou a rampa, e pela frente e pelo lado a cabine e o porta-luvas (a seção "O loot nos
  veículos").

E tem **os trens e o maquinário do M4A1b** (07/10/2026; o dono, 06/10/2026: trens e maquinário "esparsos, muitas vezes
descarrilados e enferrujados"): onze tipos novos, com modelo, textura, ficha e pintura (a seção "Os trens e o maquinário"): a
locomotiva, o vagão fechado, o vagão tanque, a gôndola, a plataforma, os dois contêineres, o truque solto, a empilhadeira, o
reach stacker e o auto de linha; e, desde a parte 2 do M4A1b, **o lugar deles no mundo** (a seção "Os trens e o maquinário
no mundo"): os trens parados no pátio, descarrilados na garganta, quebrados em sanfona ou parados na linha, e as máquinas nas
docas, nos pátios de contêineres e nas vias, na proporção do dono (2 trens e 2 maquinários a cada 10 galpões, por lugar).

E, desde 07/10/2026, **o vagão do metrô** (M4A1c; o dono, 06/10/2026: "alguns trens parados"): o carro de passageiros de caixa
reta que cabe no vão do metrô, com as portas de correr, a cabine nas pontas e a faixa da cor da linha (a seção "O vagão do
metrô"); os trens parados dele, nas estações e nos túneis das maiores metrópoles, estão em [[11-o-metro]] ("Os trens parados").

E, desde o ajuste do M4A1 (07/10/2026, antes do M4A2), **os veículos de serviço** (a seção "Os veículos de serviço"): o caminhão
da escada de embarque, o trator e a carreta de bagagem, em escala real, no pátio dos aeroportos (o dono: "a escada do carrinho
parece ridiculamente pequena"; antes eram blocos de 1 m das Ruínas), e a paleteira, nos terminais de carga e nos mercados, junto
dos pallets das Ruínas (o dono: "a paleteira pode ser considerada um veículo").

E, desde o M4A4 (15/10/2026), **os veículos militares** (o dono, 08/10/2026: "bases militares e os veículos associados: jeeps,
helicópteros, aviões militares e caminhões militares"; a seção "Os veículos militares"): o jipe, o caminhão de tropa com a lona, o
blindado leve, o helicóptero e o caça, numa categoria que nunca aparece no trânsito, e o avião de transporte (o turbo-hélice com a
pintura militar). Por enquanto só os tipos e a API para pô-los: a base militar e o bloqueio das rodovias são a etapa seguinte.

E, desde 16/10/2026, **as peças soltas junto dos carros** (o dono, 06/10/2026: "rodas, pneus e peças jogados perto, portas caídas"; a
seção "As peças soltas junto dos carros"): a roda largada do carro sem rodas, a porta caída do sem porta, o capô e o para-choque do
batido, os cacos, o retrovisor e a calota; e um ou outro pneu no acostamento das rodovias e as pilhas de pneus dos postos.

Depende do núcleo, da Terra e das Ruínas: os carros sabem onde ficam as estradas, os lotes e o
mobiliário das ruas pelas Ruínas, como as Ruínas sabem dos biomas pela Terra.

## Como funciona

### Onde ficam os carros da estrada (Frota)
Cada trecho (rodovia, rua ou avenida) sorteia os carros dele uma vez, pela semente do trecho, e
guarda. Os números são proposta do agente:
- **rodovia:** um veículo a cada ~150 blocos, na faixa da direita do sentido dele (anda-se pela
  direita) ou, em 25%, meio no acostamento; em 10% dos lugares, um **engarrafamento** de 3 a 8 em fila,
  na mesma faixa, de 1,2 a 3,7 blocos do fim de um ao começo do outro;
- **rua:** um a cada ~75, junto ao meio-fio (15% no meio da rua);
- **avenida:** um a cada ~60, numa das duas faixas de cada lado do canteiro;
- a moto e a bicicleta ocupam meia vaga (o número de veículos de quatro rodas não cai);
- o veículo largo (o ônibus, o caminhão) fica mais para dentro: não passa do acostamento, não sobe na
  calçada, não entra no canteiro;
- nunca nos trechos destruídos (Desgaste), nas pontas (os cruzamentos), na praça do centro, em cima do
  mobiliário das ruas (as reservas da Sinalizacao, [[08-cidades-e-estradas]]) nem onde a estrada sobe mais
  que uns 11,7 graus ao longo do veículo. Da rodovia que termina numa metrópole, só no pedaço de pé.
- **o ônibus no ponto:** 15% dos abrigos da metrópole e 5% das placas da vila têm um ônibus parado, na
  faixa do meio-fio do lado do ponto, com a porta da frente aberta em 40%; os carros do mesmo lado a
  menos de 8 blocos dele saem.
- **a bicicleta presa no bicicletário (Bicicletarios, 07/10/2026):** 45% dos bicicletários das vilas
  ([[08-cidades-e-estradas]], Sinalizacao.bicicletarios) têm uma bicicleta, ou duas no de 3 arcos (40%
  deles); proposta do agente. Quase em pé, ao longo da rua, na coluna do meio-fio ao lado do arco,
  inclinada de 6 a 10 graus para ele, o volume encostado no cano (a 0,02 bloco), em cima da calçada
  (Leito.topoDaCalcada); só ao lado de arco inteiro, e nunca com o bloco do meio num arco (o Estacionar
  sempre escreve o bloco do meio). Fica só na altura do arco: a calçada dela no pé dele ou meio bloco
  abaixo (o guidão encosta no cano). Fica sem se uma roda cai num degrau da laje, se a calçada dela fica
  mais de meio bloco abaixo do pé do arco, ou acima dele (o guidão passaria por cima do arco e ela
  encostaria no ar; ⛑ 07/10/2026, a revisão), ou se encostaria noutra peça ou num veículo. A reserva do
  próprio bicicletário não conta para ela; os outros veículos desviam dele pelas reservas. Num sorteio
  à parte (o sal 0xCA77_0009, pela estação do bicicletário).

### Na frente do prédio (NaFrente)
No meio-fio da rua da fachada, com uma chance por prédio (proposta do agente): a viatura na delegacia (45% desde o M4A3, 16/10/2026;
era 25%: só o limiar subiu, as de antes ficam onde estavam; a porta aberta em 40%; em 8% das delegacias, num sorteio próprio, também o
ÔNIBUS DE PRESOS, `NaFrente.onibusNaDelegacia`), a ambulância no hospital (30%, a porta de trás aberta em 35%), o caminhão de
bombeiro no quartel (10%), o escolar na escola (30%), o caminhão-baú no mercado (15%) e no galpão (20%) e a
moto na loja, na farmácia e na conveniência (12%); desde 16/10/2026, o carro desmontado na oficina mecânica (50%: o hatch, o sedã, a
picape ou a van, sem as rodas em 60% ou nos aros, o porta-malas aberto em 30%, pela semente do sorteio: nenhum sorteio de antes muda). O lugar é o meio da fachada ou, se ali encosta num carro
da rua ou no mobiliário (o ponto de ônibus), 6 ou 12 blocos adiante; se nada serve, fica sem.

### A polícia e os presídios (NoBloqueio, NoPresidio, Pinturas.presidio; M4A3, 16/10/2026)
O pedido do dono (08/10/2026): "incluir o ônibus dos presidiários e mais presença nas ruas da polícia, como viaturas fazendo bloqueios".
O resto é proposta do agente (o plano: `docs/design/estudos/expansao/m4a3-policia-presidios.md`; o presídio e o plano dos bloqueios estão
em [[08-cidades-e-estradas]]).
- **O ÔNIBUS DE PRESOS** é o ONIBUS de sempre com o acessório novo "grades" (o grupo `extra_grades` do `lab/veiculos/onibus.py`: duas
  barras e a travessa por fora de cada janela e a grade atrás do motorista; a chance da ficha é 0, como o braço de parada: só a pintura
  liga) e a pintura de presídio (`Pinturas.presidio`: o branco ou o cinza claro com a faixa na cor escura da farda da polícia da cidade,
  sem palavra). A textura continua de 512 x 512 (497 linhas usadas: com as barras a cada 5 px ela passava de 512 e dobrava).
- **O PÁTIO DO PRESÍDIO** (`NoPresidio`, o sal `0xCA77_0021L`): em duas fileiras ao comprido do pátio dos veículos, o ônibus de presos em
  60% dos presídios (1 ou 2) e as viaturas nos lugares que sobram (cada uma em 70%); só onde cabe no desenho (`Vagas.cabe`).
- **A ESPLANADA DO PRESÍDIO FORA DA CIDADE** (16/10/2026; o presídio em [[08-cidades-e-estradas]], "O presídio fora da cidade"): o
  `NoPresidio` também põe as VIATURAS DO BLOQUEIO da pista da esplanada (`PrediosDoPresidio.bloqueio`: o lugar e o giro do plano, a porta do
  motorista aberta, a batida com os amassados de frente; o sal `0xCA77_0022L`; antes era o bloqueio da rua da fachada, pelo `NoBloqueio`) e
  os CARROS LARGADOS no estacionamento dos visitantes (`PrediosDoPresidio.estacionados`: o hatch, o sedã, a picape, a van; o sal
  `0xCA77_0023L`). Todos só onde cabem no desenho (`Vagas.cabe`) e sem encostar num anterior do presídio (a Pegada). A farda é a da
  metrópole dona (o `NoPresidio.doPredio` recebe a planta: a `PlantaDoPresidio`); o `Estacionar` passa a planta do laço dos prédios.
  **Medido (`NoPresidioTest`, 80 presídios sintéticos):** o ônibus no pátio em 46 (57%), 414 viaturas no pátio, 145 das 160 viaturas do
  bloqueio postas (91%: as outras encostariam num poste de luz ou no entulho do estrago), 168 carros dos visitantes (35% das vagas);
  nenhum par na mesma coluna e, desde a revisão (16/10/2026), nenhuma célula de veículo em cima de uma peça do bloqueio (antes, 33 de 297
  viaturas cobriam um cavalete ou um cone, que ficava atravessado no carro; a peça debaixo da viatura saiu do plano, nas Ruínas:
  `PrediosDoPresidio.MEIA_VIATURA`). No mundo 11 do `ComposicoesTest`, 6 presídios conferidos fora da cidade, e a primeira viatura do bloqueio
  de cada um chega no chunk dela pelo `Estacionar.veiculosDoChunk`.
- **OS BLOQUEIOS** (`NoBloqueio`, o sal `0xCA77_0020L`): cada veículo do plano (`Bloqueios.Veiculo`) vira um carro na pista
  (`Frota.naPista`, com o giro do plano no lugar do sorteado): a viatura (POLICIA, a farda da cidade, a porta do motorista aberta em 55%;
  a batida com os amassados de frente) e os carros da fila (o hatch, o sedã, a picape, a van). O que encostaria num anterior ou não
  assenta fica sem. As reservas dos bloqueios entram na Frota da rua (`Rodovias.reservasDosBloqueios`, somadas às do mobiliário no
  `Frota.daEstrada` e no `NaFrente`): o carro sorteado ali é descartado, o sorteio não muda. No `Estacionar`, o `NoBloqueio.perto` e o
  `NoPresidio.doPredio` entram nas listas de antes (passam pelo filtro único da queda). Desde a revisão de 16/10/2026, o `Estacionar.livre`
  deixa o pedaço do carro tomar o lugar do cone, do cavalete e da barreira (o deslize da `Frota.naPista` tira o veículo um pouco do lugar
  do plano, e a peça ficava atravessando a lataria).

### A oficina mecânica (NaOficina; a ressalva 5 do dono, 16/10/2026)
O dono pediu as oficinas mecânicas nas cidades ([[08-cidades-e-estradas]], "O comércio": o desenho com o fosso, o elevador e os portões);
aqui, os carros desmontados de dentro e da frente delas. Proposta do agente, conta pura e guardada (o sal `0xCA77_0030L`, pela semente da
oficina), lendo o Volume do desenho:
- **onde:** EM CIMA DO FOSSO (70% das oficinas que têm o fosso; o carro ao comprido dele, no meio), ENTRE AS COLUNAS DO ELEVADOR (75%; ao
  comprido da vaga, atravessado ao par de colunas) e no PÁTIO DA FRENTE (55%, só no pátio de 3 de fundo ou mais: de lado para a fachada,
  no primeiro de até 6 lugares que cabe); e o do MEIO-FIO (o `NaFrente`, acima). Só onde cabe no desenho (`Vagas.cabe`) e sem encostar um
  no outro;
- **como:** o hatch, o sedã, a picape ou a van, com a cor e a ferrugem do sorteio dos carros; DESMONTADOS: sem as rodas (no fosso 35%, no
  elevador 65%, no pátio 50%) ou só nos aros (40% dos outros), o porta-malas aberto (35%), uma porta faltando (25%);
- **as peças** (`NaOficina.pecas`, os candidatos como os do `JuntoDosCarros`, postos pelo mesmo `noChunk`): as RODAS SEMPRE DEITADAS (a
  rolagem de 90 graus; a ressalva 4 do dono: "num cenário real, elas estariam caídas"), uma ou duas do lado de cada carro sem rodas; o
  CAPÔ caído junto de um carro (40%), na cor dele; de 1 a 2 PILHAS DE PNEUS encostadas nas paredes de dentro; de 0 a 2 pneus deitados no
  pátio. Os carros da oficina saem da lista das peças da ficha (`NaOficina.foraDasOficinas`: o carro dentro do lote de uma oficina), para
  nenhuma roda de pé do `JuntoDosCarros.doCarro` aparecer ali;
- **no mundo:** o `Estacionar.veiculosDoChunk` soma os carros da oficina aos de antes (como os do presídio: passam pelo filtro único da
  queda e entram no `veiculos` da decoração, que não põe móvel nas células deles); as peças, no `construir`, junto das outras.
- **medido (16/10/2026, na conta; sem rodada no jogo; `NaOficinaTest`):** 400 oficinas sintéticas, 641 carros (327 sem rodas): no
  fosso 265 de 389 com fosso, no elevador 277 de 377 com elevador, no pátio 106; 1.618 peças candidatas (870 rodas deitadas, 597
  pilhas de pneus, 151 capôs), 1.528 postas no chunk. Na primeira metrópole do mundo 11, 11 oficinas (7 com o carro no meio-fio) e
  a Frota das 661 ruas igual com e sem o comércio.
- **a revisão (16/10/2026, `NaOficinaEmTodosOsTamanhosTest`):** todos os tamanhos que a escolha dos lotes aceita (de 10 x 9 a 24 x 24,
  as quatro frentes, metade com uma explosão): 960 oficinas, 1.485 carros, todos cabendo no desenho e dentro do lote, 3.758 peças
  candidatas com as rodas deitadas, nenhuma exceção. O carro do MEIO-FIO da oficina (o NaFrente) levava as peças da ficha
  (`JuntoDosCarros.doCarro`), onde a roda podia sair de pé (o que a ressalva 4 do dono recusou): agora o `NaOficina.foraDasOficinas` o
  tira da ficha também e o `NaOficina.pecasDaFrente` põe as rodas dele DEITADAS, no chão da rua (um sorteio só delas; o alcance do
  meio-fio, `ALCANCE_DA_FRENTE`, nos dois). No mundo 11: 142 carros no meio-fio das oficinas, 110 rodas soltas, todas deitadas e vistas
  pelo chunk de cada lugar delas. O custo do que a oficina soma ao chunk (o `foraDasOficinas` e o `pecasPerto`): 0,084 ms por chunk em
  784 chunks da metrópole, ao lado de 0,081 ms do `veiculosDoChunk`.

### O batido no poste (NoPoste; o pedido do dono de 07/10/2026)
"Insira veículos batidos nos postes como detalhe adicional." Cada poste de luz batido (o estado novo do
PostesDeLuz das Ruínas: 1 em cada 10 inteiros, ~0,9 por km de rodovia, [[08-cidades-e-estradas]]) tem o
carro que bateu nele, sorteado à parte (sal 0xCA77_000A) e posto pela Frota.sortear. Proposta do agente:
- um de quatro rodas, sem os compridos: hatch, sedã, picape, van, picape dupla e, raras, a viatura e a
  ambulância (os pesos da Mistura do lugar);
- o meio da frente amassada na forma do poste (Amassado.POSTE, que até aqui ninguém sorteava) encosta no
  poste; o vidro trinca e a porta do lado pesado emperra (Amassado.coerente); às vezes, mais um amassado leve;
- torto, de 45 a 70 graus da rua, o nariz para o lado do poste; veio da faixa daquele lado (75%) ou
  atravessou a rua. ⛑ O pedido do plano era de 20 a 50 graus; medido no NoPosteTest, abaixo de ~45 a roda
  da frente de fora sai da calçada (o poste fica na beira dela) e fica por cima do quintal: quase nenhum
  carro cabia;
- de rodas: as da frente na calçada (ou no acostamento), as de trás na pista, as quatro dentro da via e
  encostadas (Frota.FOLGA_MAXIMA). Se o ângulo sorteado não serve, outros de 5 em 5 graus, e o outro sentido;
- os carros comuns que encostariam nele saem; se ele encostaria num da fila, num ônibus, no mobiliário ou
  noutro batido, se sai das margens (a praça, a rua que cruza), ou na ponte, fica só o poste dobrado;
- na cidade, o daEstrada ainda confere (NoPoste.conferir, com a planta da cidade) que a coluna do poste é
  da calçada da rua: perto de uma rodovia, ou na boca de uma rua que chega no meio desta, o poste não nasce.

### Na calçada (NaCalcada; o pedido do dono de 07/10/2026)
"Inclua motos e bicicletas nas calçadas também", o que tinha ficado para depois. Nas ruas e avenidas das
vilas e das metrópoles, sorteadas à parte (sal 0xCA77_000B) e postas pelo Frota.daEstrada (precisa da planta
da cidade: o bairro). Proposta do agente:
- um lugar a cada ~300 blocos de rua na metrópole e ~420 na vila, de cada lado (quantos, pelo comprimento da
  rua inteira), espalhados pela calçada entre as margens das esquinas; como parte não serve, ficam cerca de um
  terço dos veículos da rua (⛑ 07/10/2026: com 90, eram mais que os veículos da rua, 443 e 406 na metrópole,
  486 e 289 nas vilas, e o dono acha a quantidade de carros "ótima");
- mais motos na metrópole (65%), mais bicicletas na vila (65%); a moto no descanso ou deitada, a bicicleta
  deitada (Frota.duasRodas); a cor, a ferrugem (sempre), as rodas e o baú, como as da rua;
- paralela à rua (giro de até 15 graus), no meio da calçada, em cima dela (Leito.topoDaCalcada): todas as
  colunas da calçada da própria rua, com a placa de cima e na mesma altura; o bloco do meio (que o
  Estacionar põe sempre) fica acima da laje (a moto no descanso sobe 1 pixel, se precisar);
- nunca a menos de 1,5 bloco de um poste de luz do mesmo lado (nem do caído, deitado ao longo da rua), em
  cima do mobiliário (as reservas: as placas, os abrigos, os semáforos e os bicicletários) nem do piso dele
  (o do abrigo e a sapata, mais altos que a laje: o abrigo sumido deixa só o piso), na praça (a margem da
  Sinalizacao), a menos de 3 blocos da beira da rua que cruza ou que chega no meio desta, no monte de um
  prédio desabado, perto de uma explosão, na ponte, a menos de 20 blocos de uma rodovia (as da planta e da
  sinalização, Rodovias.rodoviasDaCidade: na metrópole com aeroporto, também o acesso, [[12-os-aeroportos]]), nem encostada em
  outro veículo; se o lugar não serve, 2 blocos para um lado ou o outro; senão, fica sem. ⛑ 07/10/2026, a
  revisão: com as margens da Sinalizacao nas esquinas (a outra rua e 12), só 27% da calçada da metrópole e
  11% da das vilas serviam, e as motos ficavam sempre no meio da quadra.

### Na rotatória do centro da metrópole (NaRotatoria; 07/10/2026)
A praça de calçada do centro da metrópole virou a rotatória (o pedido do dono de 07/10/2026; [[08-cidades-e-estradas]], "A
rotatória do centro"). Os carros das avenidas continuam longe dela (a margem do centro da Frota, PRACA·√2 + 4, com a praça
maior); os do ANEL são deste sorteio à parte, proposta do agente, conta pura, por rotatória (guardado pela semente dela, "get,
calcular fora, putIfAbsent"; o sal 0xCA77_0030):
- de 0 a 4 por rotatória (nenhum 25%, um 30%, dois 25%, três 15%, quatro 5%), na faixa de dentro ou na de fora do anel, no
  sentido dele (anti-horário visto de cima, a mão direita), com o giro de parado (±5°); 20% batidos (girados, com a batida de
  frente ou de lado: os amassados da Amassado); nenhum virado (o anel é plano e curto); a mistura e a pintura da avenida;
- em 30% das rotatórias, o que BATEU NA ILHA: saiu do anel de frente para o meio-fio, de 40 a 70 graus para dentro da
  tangente, a frente amassada (a parede) e recuado de 0,05 em 0,05 bloco até nenhuma célula dele entrar no meio-fio (fica
  quase encostado; o comprido e o de duas rodas não);
- o assento é a suspensão da Frota (`Frota.apoiarNasRodas` numa superfície qualquer: o topo do plano de cada coluna da
  rotatória, `Rotatoria.coluna`, com a meia laje, o buraco e a areia); a trava (NaRotatoria.cabe): as rodas no asfalto (nenhuma
  no ar mais que a folga tolerável da Frota, 0,2), toda célula do carro (Pegada) no anel ou numa boca, numa coluna sem entulho
  nem objeto, e nenhum carro a menos de 1 bloco de outro. O que não cabe anda pelo anel de meio em meio bloco (até 3 para cada
  lado) e, sem lugar, sai. Nunca na ilha.
- Entra no mundo pelo Estacionar, junto dos da Frota (`NaRotatoria.perto`).

### Que veículo, e de que cor (Mistura, Pinturas)
- **Mistura** (pesos em mil por lugar, proposta do agente): na rodovia, carros (o hatch e o sedã, 40%),
  picapes, caminhões (20%) e o ônibus rodoviário; no engarrafamento, mais caminhões; nas ruas e nas
  avenidas, mais motos (12 a 15%), bicicletas e o ônibus da cidade; nas vagas, carros e motos; na bomba
  do posto, carros e caminhões. A polícia, a ambulância e o bombeiro são raros (1,2%, 0,6%, 0,2%).
- **Pinturas:** a regra do dono (06/10/2026: branco, preto, prata e cinza quase sempre; vermelho e azul
  raros; verde, laranja, roxo e rosa "infinitamente menos frequentes") vale para toda pintura comum: o
  carro, a picape, a cabine do caminhão, a moto (vermelho e azul 2,5 vezes mais, ainda raros) e a
  bicicleta. Cada grupo tem 2 ou 3 tons desbotados, mais ±4 por canal e um pouco de poeira. A picape, a
  van e a cabine do caminhão são brancas 1,5 vez mais (de trabalho).
- **A segunda cor** (a 4ª passada do desenho): o baú do caminhão (alumínio, branco), o tanque (inox), a
  madeira do aberto, a caçamba (amarela, laranja), o baú da moto, a faixa da polícia, da ambulância e do
  bombeiro, e as colunas e o friso do ônibus.
- **Por cidade** (a cidade da rua é a planta que tem a rua: Frota.cidade): o ônibus tem a cor da cidade
  (uma de 10; 12% da "outra empresa", 8% de fretamento); nas ruas, 12% são o escolar (amarelo e preto,
  às vezes com o braço de parada, um octógono sem palavra); na rodovia, o rodoviário (branco ou prata
  com uma faixa viva). A polícia tem a farda da cidade (o par: branco e marinho, preto e branco, prata e
  marinho, marinho e branco; na vila, só o branco e marinho, 70%, e o prata e marinho, 30%); a ambulância, a
  faixa da cidade; o bombeiro, o vermelho (ou o verde-limão) da cidade.
- **Os acessórios**, cada um com a sua chance (o giroflex 80 a 85%, a escada do bombeiro 75%, o
  santo-antônio da picape 45%, o baú da moto 25%, a carga do caminhão...). O veículo de teto para baixo
  perdeu os do teto (o giroflex, o ar).

### O estado de cada veículo (Frota.sorteio, Sorteio.doTipo)
Sorteado antes do lugar (se o veículo não couber, a sequência dos outros não muda); a pintura, a pose e
os amassados saem de sorteios à parte, pela semente do veículo:

| o quê | como |
|---|---|
| a ferrugem | sempre: pouca 35%, média 40%, muita 25% (o pedido é de carros enferrujados); na moto e na bicicleta também, com os três graus bem diferentes (a ferrugem fina, 07/10/2026) |
| os vidros | inteiros 35%, trincados 40%, sem 25% |
| as rodas | com pneu 70%, só o aro 15% (desce 1,5 pixel), sem roda 15% (o carro desce 3 pixels, o caminhão 5, até o cubo do eixo); a moto nunca sem roda, a bicicleta sempre com |
| as portas | 4% a da esquerda aberta, 4% a da direita, 4% o porta-malas; 4% sem a da esquerda, 4% sem a da direita; só o que o tipo tem (a moto só abre o banco, a bicicleta nada) |
| o giro | ±5 graus; o batido, qualquer (o comprido, só ±25, ±35 na rodovia) |
| virou | o batido 25%; na rodovia, o sozinho 5% e o da fila 3%; na rua, 2%; o comprido vira 0,4 vez isso |

### A pose (Postura)
Uma conta só, que o desenho e a colisão fazem igual: o rumo, a inclinação da rua (positiva levanta a
frente), o assento (o ponto mais baixo da seção girada encosta no chão) e a **rolagem** (positiva desce o
lado direito: [[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]). Pelo valor da rolagem: de
rodas (< 15 graus), na diagonal (< 75), de lado (< 105), tombado (< 165) e capotado.
- **Quem virou:** o baixo (o hatch, o sedã) capota em 45%, deita de lado em 35% e fica na diagonal em
  20%; o alto (a van, o ônibus, o caminhão) capota em 20%, deita em 55% e fica na diagonal em 25%. A
  diagonal precisa de um apoio: a areia que cobre a pista (meio enterrado, "o sandstorm que o engoliu")
  ou o barranco da rodovia (deitado no aterro ou com as rodas no corte); sem apoio, fica de lado.
- **A moto e a bicicleta**, que ninguém segura em pé: a moto no descanso (-12 graus) em 60%, deitada em
  40%; a bicicleta sempre deitada. Os ângulos são os que o modelo mede parado sozinho (a moto deitada
  -88 ou +85; a bicicleta -87 ou +88). A seção delas é o contorno medido, não o retângulo. A exceção é a
  bicicleta presa no bicicletário, em pé, encostada no arco (o apoio BICICLETARIO).
- **Na subida:** a inclinação é a da rua ao longo do veículo, e o torto (o batido) rola o tanto da
  subida que fica de lado para ele; o **assentar** (Frota.assentar) sobe ou desce o veículo até a base
  encostar no asfalto de verdade (os degraus de meio bloco), no acostamento ou nos degraus do talude.

### Os amassados (Amassado, lab/amassados.py)
- **As zonas e as formas** (o índice é o do gerador e o do jogo; o CarrosTest trava os dois):
  - frente: leve, parede, quina esquerda, quina direita, poste, leve "b", parede torta;
  - traseira: leve, parede, as duas quinas, leve "b", parede torta;
  - teto: leve, afundado, torto para a esquerda, torto para a direita, leve "b";
  - lados: leve, pesado na frente, pesado atrás, raspado, leve "b", raspado "b".
  As "b" são a segunda tomada das mais comuns (outros sorteios, outros números): dois carros com a
  frente leve não ficam iguais.
- **A ficha:** um int, 3 bits por zona e o bit do encostado (o carro da fila que bateu no da frente).
  Vai no NBT ("amassado") e entra na Pegada: a ponta batida recua a caixa, o teto afundado a abaixa, e a
  frente reta batida ganha a caixa do que soltou (TipoDeCarro.avanco).
- **No modelo:** cada forma é um grupo `<pai>__<zona>_<forma>` (filho do grupo da peça: a porta amassada
  continua abrindo), escondido menos a normal; o jogo mostra uma forma por zona (ModeloDoCarro.amassar).
  As formas nascem sozinhas das peças da forma normal: o capô em tenda (a chapa de trás levanta na
  dobradiça, a da ponta recua e sobe até a crista), a ponta que recua 1 a 7 pixels por canto, o teto que
  desce ou entorta as colunas, a mossa do lado (a chapa afunda e as bordas entortam) e a tinta raspada.
  As marcas (o vinco, a mossa, o farol quebrado, o vidro estourado, o risco) vêm em adesivos, planos a
  0,3 pixel da face. A chapa dobrada é um cubo girado ([[../aprendizados/o-modelo-invertido-inverte-a-rotacao]]).
- **Quem amassa:** os carros, a picape dupla, a polícia e a ambulância, todas as formas; o ônibus, os
  caminhões e o bombeiro, a frente, os lados e o teto leve (a traseira não: no baú alto a batida não
  aparece, e cada forma custa textura); a moto e a bicicleta, nada (TipoDeCarro.formas).
- **A frente reta** (o ônibus, os caminhões e o bombeiro; o dono, 07/10/2026: "seria interessante
  acrescentar detalhes como o para-choque caído, o vidro estourado ou o motor/radiador expostos"): na frente
  chata, a linha da batida quase não aparece, então a ponta não recua (TipoDeCarro.recuo é 0) e as oito
  formas quebram o que se vê de longe (lab/amassados.py, frente_reta; os números são proposta do agente):
  - leve: o para-choque solto de um lado, pendurado com a ponta perto do chão (1,7 pixel acima: só com os
    aros, o veículo desce 1,5 e ela encosta), um farol quebrado e uma mossa; leve "b": o para-choque meio
    caído do outro lado, os dois faróis quebrados, o para-brisa trincado;
  - parede: o para-choque arrancado, deitado no chão na frente, um pouco atravessado, com as tampas das
    pontas; a grade arrancada e o radiador à mostra (no ônibus, que tem o motor atrás, a chapa de baixo
    rasgada, a estrutura à mostra e uma aba dobrada para fora); o para-brisa estourado; parede torta: o
    para-choque no chão com a outra ponta para a frente, a grade pendurada pela beira de cima (no ônibus,
    a chapa rasgada do outro lado);
  - quina: o para-choque pendurado do lado batido, o farol e o canto do para-brisa daquele lado;
  - poste: o para-choque e a grade dobrados em V no meio, o para-brisa trincado embaixo.
  O radiador (dos caminhões e do bombeiro) e a estrutura do ônibus ficam sempre atrás da grade e da chapa;
  o para-brisa desses seis é da zona da frente. O sorteio e as marcas da frente reta são só dela: a cara
  das outras zonas não mudou. O lado do para-choque sai uma vez por tipo, e a tomada "b" usa o outro.
  - **O chão.** O para-choque pendurado ou deitado depende do chão do modelo: só aparece no veículo de
    rodas no chão (com os pneus ou os aros). No virado e no sem rodas (que desce até o fundo do
    para-choque), a frente batida fica com a do poste, que não depende do chão (Amassado.frenteSemChao).
    Só com os aros, o para-choque deitado fica meio enterrado (1,5 pixel).
  - **A caixa.** O que se soltou para fora da ponta (o para-choque deitado, a até 11 pixels; o pendurado, a
    até 3; a grade pendurada) ganha uma caixa na frente, do fundo ao alto da peça (TipoDeCarro.avanco, tirado
    do modelo pelo lab/tipos_java.py e conferido pelo CarrosTest no .bbmodel): a Pegada, a fila e o
    mobiliário o enxergam. (⛑ 07/10/2026, a revisão: o para-choque deitado passava 21 pixels da frente do
    ônibus, fora da caixa; no capotado, a ponta pendurada apontava para o céu.)
- **A física** (proposta do agente; os números se ajustam pelas fotos):
  - parado: 82% inteiro, 13% uma zona leve, 3% duas, 2% uma pesada antiga; na vaga, 90,5% inteiro;
  - batido na beira: de frente para fora (20 a 60 graus), a quina do lado da beira, a parede ou o lado;
  - batido atravessado: o lado virado para quem vinha; de frente ou de ré: a frente ou a traseira;
  - capotado: o teto (leve, afundado ou torto), um lado raspado, às vezes a frente; de lado: o lado de
    baixo raspado ou pesado; na diagonal: o lado que encosta;
  - o engavetamento: na fila, cada par bate em 8% (35% depois de uma batida), a frente do de trás na
    traseira do da frente, e os dois ficam encostados (os volumes a 0,03 bloco);
  - as coerências: o lado pesado emperra a porta aberta daquele lado (às vezes arrancada; no ônibus, as
    duas portas são do lado direito: TipoDeCarro.ladoDaPorta), a traseira pesada fecha o porta-malas, o
    teto amassado e a ponta pesada trincam o vidro.

### Os trens e o maquinário (M4A1b, a arte; 07/10/2026)
O desenho veio do estudo dos trens (06/10/2026, os protótipos no scratchpad) e da crítica do M4A1
(`docs/design/estudos/m4a1/critica.md`, 2.7 e 2.8), ajustado à **bitola larga** que o dono escolheu em 07/10/2026 ("Deixe o
trilho com 3 blocos de largura"): os trilhos a 12 px do eixo (`GeometriaDoTrilho.MEIA_BITOLA`, das Ruínas, a constante única
da bitola; o `TipoDeCarro.MEIA_BITOLA` e o `lab/veiculos/_trem.py` leem dela). Tudo é proposta do agente; a palavra final é a
foto no jogo.

**O chão do modelo.** Nos de trilho (a locomotiva, os vagões, o auto de linha), y = 0 é o **topo do trilho** (que fica
`GeometriaDoTrilho.TOPO_DO_TRILHO`, 3 px, acima do lastro): as rodas de aço encostam nele, com o meio na bitola e a largura
do boleto (2 px). Os outros (os contêineres, o truque solto, a empilhadeira, o reach stacker) ficam no chão, como os carros.

| tipo | categoria | corpo (px) | passo | truques e rodas | abre | amassa |
|---|---|---|---|---|---|---|
| LOCOMOTIVA (a de manobra e linha, cabine numa ponta, nariz curto, capô comprido; dois tons) | TREM | 304 x 46 x 68 (19,0 x 2,9 x 4,25 m) | 320 | C-C, pivôs em ±104, roda de 8 px | as duas portas da cabine | lados, teto leve, frente leve e batida |
| VAGAO_FECHADO (a porta de correr no meio de cada lado) | TREM | 228 x 48 x 64 (os trilhos das portas e as trancas passam 1 px) | 244 | ±80, roda de 7 | as portas correm 36 px para trás | lados, teto leve |
| VAGAO_TANQUE (o tanque de 2,6 m, a casca em degraus) | TREM | 200 x 46 x 67 | 216 | ±68 | a tampa do domo | lados |
| GONDOLA (aberta; a carga: minério ou sucata, um ou outro; o minério com a cara do minério de ferro empobrecido desde 18/10/2026, a decoração parte 3) | TREM | 180 x 46 x 48 | 196 | ±58 | — | lados |
| PLATAFORMA (o piso a 1,25 m, as 8 travas dos contêineres) | TREM | 230 x 46 x 21 | 246 | ±82 | — | não |
| CONTEINER_20 e CONTEINER_40 (veículo só em cima da plataforma e na garra; a pilha do pátio é de blocos) | CARGA | 96 e 194 x 39 x 41 | — | — | uma folha da porta de trás | lados, teto leve |
| TRUQUE (o truque do vagão, arrancado e jogado ao lado) | PECA | 42 x 35 x 16 | — | — | — | não |
| EMPILHADEIRA (2,5 t; o garfo sobe) | MAQUINA | 64 x 22 x 36 | — | pneus maciços | — | não |
| REACH_STACKER (a lança e a garra são só desenho: a colisão é a do chassi) | MAQUINA | 176 x 66 x 66 | — | pneus de 1,6 m | a porta da cabine | não |
| AUTO_DE_LINHA (a draisina a motor da turma da via) | MAQUINA | 76 x 34 x 37 | 76 | dois rodeiros a ±20, roda de 5 | as duas portas | lados, teto leve |

- **A ficha** (`TipoDeCarro`, no fim do enum: a ordem dos 15 de antes não muda): as `Categoria` novas (TREM, CARGA, MAQUINA,
  PECA; `Categoria.daRua()` é falso nelas) e a `Ficha.trilho(passo, truque, raio)`: o passo de engate a engate (o corpo + 16:
  as cabeças dos engates de dois vagões se tocam a 8 px de cada cabeceira), a meia distância entre os pivôs dos truques e o
  raio da roda. Os engates ficam num grupo à parte ("engates"), fora do comprimento. A `Ficha.corre(px)`: a porta que corre.
- **A Mistura** devolve peso 0 para os tipos que não são da rua (`Mistura.peso`): eles não aparecem nas rodovias, nas ruas
  nem nos lotes, e a tabela dos pesos (uma linha por tipo da rua) não é lida pelo ordinal deles (o tipo novo no fim do enum
  dava ArrayIndexOutOfBounds).
- **As peças que se mexem** (`Mecanismo`, a tag "mecanismo" da ficha do bloco do meio; sem ela, o repouso): o giro de cada
  truque (graus, em volta do pivô; até 40) e os que faltam (o truque solto vira um TRUQUE jogado ao lado; sem as rodas, os
  dois somem), a corrida da porta que corre (de 0 a 1), a altura do garfo (até 24 px) e o quanto a lança sobe (até 45 graus;
  a garra gira o contrário e fica de nível). O `CarroRenderer` acha as partes pelo nome do grupo ("truque_0", "truque_1",
  "garfo_de_carga", "lanca", "spreader"; o "garfo" é o da roda da frente da moto e da bicicleta, que não se mexe) e parte
  sempre da pose do arquivo (`resetPose`: a parte é a mesma para todos os veículos do tipo). `CarroBlockEntity.guardar(carro,
  mecanismo)` é a entrada da rodada do lugar. **Os sentidos** moram num lugar só, o javadoc do `Mecanismo` (⛑ 07/10/2026, a
  revisão; [[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]): o giro positivo do truque leva a ponta da frente dele
  para a direita do veículo (+x, o horário visto de cima: numa curva para a direita, o da frente gira positivo e o de trás,
  negativo); a lança positiva sobe a garra; o garfo positivo sobe. O `TrensTest` faz a conta do jogo (S·R·S) nos cantos: a
  roda da frente do truque com o giro +20, a garra com a lança a 30 e a 45 graus (de nível), e cada eixo com uma roda em
  cada trilho.
- **As pinturas** (`Pinturas.daFerrovia`; o estudo, 2.3): a locomotiva tem dois tons, a "companhia" da linha (6 esquemas: ocre
  e preto, laranja e grafite, azul e amarelo, óxido e cinza, verde-escuro e amarelo, gelo e azul; `Pinturas.companhia`, pela
  semente da linha); os vagões, o marrom-óxido 35%, o cinza 20%, o preto 15%, o tijolo 10% e outras; o tanque, preto, branco,
  cinza ou prata; o contêiner, nove cores; as máquinas, o amarelo e o laranja. Tudo desbotado (o tom dos carros). A ferrugem
  dos trens (`Pinturas.ferrugemDaFerrovia`): pouca 15%, média 45%, muita 40%. O estrado, os truques e os engates são do aço
  preto que enferruja com o grau (a "cor:" do gerador).
- **Os amassados de trem** (o estudo, 3.3): só os lados (leve, pesada na frente, pesada atrás, raspada) e o teto leve; a frente
  só na locomotiva, leve e batida (`lab/veiculos/_trem.py`, frente_da_locomotiva: o nariz amassado 1 ou 4 px, o RECUO dos
  carros, a chapa do nariz em tenda, os faróis quebrados, o limpa-trilhos torto, o para-brisa trincado ou estourado).
- **O alcance** (`TipoDeCarro.ALCANCE`): sai do enum, a meia diagonal do maior tipo mais 1; era 7 (o ônibus), é 11 (a
  locomotiva): o da busca do bloco do meio (`ParteDoCarro.acharMestre`). A margem da `Frota.perto` e dos prédios com o
  veículo na frente (`Estacionar`) é o `ALCANCE_DA_RUA`, a mesma conta só nos tipos da rua (7, o ônibus): com o 11, a janela
  da Frota ia de 30 x 30 para 38 x 38 blocos à toa (⛑ 07/10/2026, a revisão; os trens vêm por outra lista).
- **Sem palavra, sem logotipo, sem número**: as faixas de alerta, as juntas das chapas, a onda do contêiner e as barras da
  tranca são desenho.

**A textura** (o orçamento: os tipos novos com no máximo uns 50 MB a mais na placa de vídeo; o dono, sobre os ~82 MB de
hoje: "pode deixar como está"). Medido nos PNG gerados em 07/10/2026, depois da revisão (RGBA, sem mipmap, em MB de 10^6
bytes): os 15 de antes, **81,6 MB** (não mudaram); os 11 novos, **28,9 MB** (locomotiva 6,3; gôndola 4,8; contêiner de 40
pés 3,9; vagão fechado 3,1; reach stacker 3,0; vagão tanque 2,3; contêiner de 20 pés 1,8; plataforma 1,6; auto de linha 1,5;
empilhadeira 0,3; truque 0,25; antes da revisão, 29,5); **110,5 MB** no total. Desde 07/10/2026, o vagão do metrô (M4A1c),
**5,2 MB** (5,5 antes da revisão dele: a cornija deixou de amassar): os tipos novos somam **34,1 MB** e o total, **115,8 MB**
(medido nos PNG). Os cortes, todos só nos tipos novos (as chaves do modelo; os 15 de antes saem byte a byte iguais):
- a chapa fina é um **plano**, não um cubo de 1 px (`_trem.painel` e `_trem.chapa`): a caixa de UV da chapa comprida tinha a
  faixa de cima quase vazia (comprimento x comprimento): a locomotiva usava 45% das 804 linhas; com os planos, 391. ⚠ O plano
  tem UMA face pintada (a outra é "nada"): o jogo desenha as duas faces do plano no mesmo lugar (sem cortar as de trás) e, com
  pinturas diferentes, a de cima é a da ordem do desenho, não a do lado de quem olha (⛑ 07/10/2026: a porta do vagão fechado
  mostrava, de fora, a face de dentro);
- a **altura da textura** é o múltiplo de 16 que couber, não a potência de 2 (`m.altura_livre`; o jogo aceita), e o
  empacotador experimenta quatro ordens e fica com a menor (`amassados.empacotar`);
- o tipo **sem vidro** tem um PNG de detalhes só (`m.detalhe_unico`; o `ModelosDosCarros` vê que não há o `_trincado` e usa o
  do vidro inteiro nos três): os vagões, os contêineres, o truque, a empilhadeira;
- as peças iguais **dividem a caixa de UV** (`uv_chave`, `amassados.compartilhar`): os dois truques, as rodas, os engates e os
  painéis dos dois lados (o plano pinta só a face "o", ou a "c" na chapa, que aparece dos dois lados porque o jogo não corta
  as faces de trás; os dois lados dividem a caixa de UV dessa face);
- a mossa do lado só corta as peças **perto dela** (`m.corte_local`, `amassados.lado`): cortadas nas alturas da mossa, as
  peças do lado inteiro pediam outra caixa a cada forma;
- só a locomotiva tem a pintura 2 (os vagões têm uma cor; o estrado é preto);
- as faces escondidas são "nada" (o pé do que fica num piso, o lado de dentro do montante na parede): não pedem caixa.

**As faces que não se cobrem** (⛑ 07/10/2026, a revisão do M4A1b; [[../aprendizados/duas-faces-no-mesmo-plano-piscam]]): duas
faces pintadas de peças diferentes no mesmo plano piscam no jogo (o z-fighting; a prévia, com o z estrito, não mostra). Eram 417
pares nos 11 tipos novos (o pneu da empilhadeira no lado do contrapeso, as trancas no plano da porta do vagão fechado, os degraus
no das longarinas, a parede do contêiner nos trilhos, os cantos das cabines, o pedestal do reach stacker dentro da casa do
motor); são 0. A peça encostada fica a `_trem.FOLGA` (0,3 px, a do ADESIVO) ou a face escondida é "nada", e a peça anda sem
mudar de tamanho (a caixa de UV do jogo segue o tamanho com a fração; o gerador arredonda). O
`TrensTest.asFacesPintadasDePecasDiferentesNaoDividemOMesmoPlano` procura os pares nos .bbmodel e nas texturas. Os 15 de antes
têm 277 pares pela mesma busca e ficaram como estão (não podiam mudar).

**As prévias** (`python lab/previa_carros.py TIPO --folha trem --trilho --hatch`): o lado, o 3/4 e de cima, o de trilho em cima
de um pedaço da via de 3 blocos (o lastro, os dormentes e os trilhos com as texturas das Ruínas) e o hatch do lado, para a
escala; `--truques`, `--soltos`, `--corrida`, `--garfo` e `--lanca` mostram as peças do Mecanismo.

**O lugar no mundo** é a seção seguinte (a parte 2 do M4A1b). Fica de fora o desenho dobrado do 1.20.1 (o estudo, 6.1: a
guarda do quadro das Ruínas, GuardaDoQuadro, ainda não é usada pelo CarroRenderer).

### Os trens e o maquinário no mundo (M4A1b, parte 2; 07/10/2026)
O pedido do dono (06/10/2026, [[transportes-m4a1]]): "Trens e maquinário: esparsos, muitas vezes descarrilados e enferrujados...
a cada 10 galpões de estoque, 2 trens e 2 maquinários; bem menos frequentes que os carros"; "Todas as estruturas devem apresentar
efeitos de decadência e destruição"; e a D4 de 07/10/2026 (os galpões só no pátio da borda da metrópole). O resto é proposta do
agente, do estudo dos trens (4 e 5, no scratchpad da sessão de 06/10/2026) e da crítica do M4A1 (2.2, 2.7), com os números
medidos abaixo. Conta pura, no nível 3 da ferrovia ([[10-a-ferrovia]], "Os três níveis"): lê a planta do terminal
(`PlantaDoTerminal`, o nível 2), o perfil e as obras dos trilhos; nada nas Ruínas lê o Carros.

- **Quantos, por lugar** (o lugar é a metrópole com terminal): as composições são as `trens()` da planta (⌊0,2·G + u⌋) e as
  máquinas, as `maquinasSoltas()` (os maquinários menos o pórtico, que já é blocos). Todas acham lugar: cada cena tem as outras de
  reserva, e o pátio aceita a composição encurtada (`Composicoes`).
- **Onde fica cada trem** (proposta do agente): no PÁTIO 35% (PARADO numa reta livre de via, `PlantaDoTerminal.ViaLivre`, a via
  de carga primeiro em 40% deles, junto do cais; sem locomotiva, os VAGOES_SOLTOS), DESCARRILADO na garganta 20% (na via principal,
  a cabeça na agulha virada para fora, os 1 a 3 primeiros com o truque da frente fora do trilho, cada vez menos, afundado no lastro;
  às vezes um sem o truque, que fica jogado ao lado), e na LINHA 45%, de 400 a 3.000 blocos da ponta dela no pátio (no máximo até o
  meio da linha menos 100: o outro lado é da outra metrópole): a SANFONA em 60% e parado NA_LINHA (nos trilhos) em 40%. A sanfona
  que não cabe descarrila na garganta. Na linha, só no LEITO, longe das pontes e dos túneis (16), das zonas de passagem (30 além de
  cada uma), de outro trilho, das rodovias, das reservas (as estações) e da areia; a sanfona também fora do corte (até 1 abaixo do
  natural do perfil) e do aterro alto (até 4,5), e primeiro logo depois de um pedaço arrancado (a causa e o efeito).
- **A composição** (`Composicoes.compor`): 1 locomotiva (65%), 2 (25%, a segunda de costas em metade) ou nenhuma (10%; no pátio,
  30%); de 4 a 14 vagões na linha, de 2 a 12 no pátio, de 2 a 7 na garganta; de um tipo só (55%) ou misto (o fechado 30, o tanque
  20, a gôndola 25, a plataforma 25). Cada veículo tem a ficha dele (`Composicoes.ficha`): a pintura e a carga da gôndola
  (`Pinturas.daFerrovia`, a companhia da locomotiva é a da linha), a ferrugem dos trens (`Pinturas.ferrugemDaFerrovia`), o vidro da
  locomotiva e das máquinas (inteiro 15%, trincado 45%, sem 40%), a porta (o fechado corrida em 30%, o contêiner aberto em 20%, a
  tampa do tanque em 10%, a cabine em 15%), os amassados de parado (e os da batida, abaixo) e a carga da plataforma: dois contêineres
  de 20 pés (35%), um de 40 (35%), um de 20 numa ponta (15%) ou vazia. O contêiner é um veículo à parte (CONTEINER_20 e _40, a
  crítica 2.7), com o fundo no piso da plataforma (20 px acima do topo do trilho), nas travas (a ±49 px do meio, ou no meio), a porta
  para um lado ou para o outro.
- **No trilho** (`Trens.naVia`): os pivôs dos truques nas estações s ± b (b, a meia distância entre eles: `TipoDeCarro.truque`); o
  rumo é a corda entre os dois, a inclinação sai das duas alturas (o seno é a diferença sobre 2b) e o chão é a média. **O topo do
  trilho é o da construção** (`Trens.topoDoTrilho`): desde a via contínua (07/10/2026, [[10-a-ferrovia]], "A via contínua"), o
  `ObrasDoTrilho.topoDoLastro` (o plano que o bloco dono desenha, de uma borda do passo à outra, em qualquer ponto) mais o
  `TOPO_DO_TRILHO` (3 px). **A regra das rodas** (a via contínua): o truque se apoia nos eixos dele (`Trens.eixosDoTruque`: ±13 px no
  vagão e no metrô, −30, 0 e 30 na locomotiva, o rodeiro do auto de linha no pivô; o TrensTest confere contra as rodas dos
  modelos): a altura do pivô é a média do topo do trilho debaixo dos eixos (`alturaDoTruque`), e o truque se INCLINA com o trilho
  entre os eixos de ponta, menos a inclinação do corpo (`inclinaDoTruque`; o Mecanismo, abaixo). O truque rígido deixava uma roda
  até 1,3 px dentro do trilho onde a rampa muda de uma vez (a ponta da estação do metrô); inclinado, as rodas ficam a até 0,3 px.
  **O giro dos truques** (o Mecanismo): o ângulo da tangente do trilho debaixo de cada pivô a partir da frente, positivo para a
  direita (`Trens.giro`). A curva é feita de cordas (o trilho é uma polilinha), então o truque só gira onde os dois pivôs ficam em
  pernas diferentes: na corda de 1/4, ±7 graus.
- **A inclinação do truque** (o Mecanismo, desde 07/10/2026): `inclinaTruque0` e `inclinaTruque1` (graus, até 20), positiva sobe a
  ponta da frente do truque (−z); guardada na ficha (as tags `inclina0` e `inclina1` do "mecanismo" da CarroBlockEntity) e
  desenhada pelo CarroRenderer com o xRot = −inclinação (o modelo tem o X e o Y trocados: lição o-modelo-invertido-inverte-a-rotacao),
  antes do giro (o ModelPart gira em Z, Y, X). O pivô do truque fica na altura do eixo (raioDaRoda acima do trilho: o grupo
  "truque_k" do lab/veiculos/_trem.py). `Trens.noTruque` e `giraNoTruque` fazem a mesma conta, para os testes; o TrensTest confere o
  sinal pela conta do jogo (as rodas da frente do truque inclinado sobem, e cada uma vai para onde a conta diz).
- **Fora do trilho** (`Trens.Chao`): o chão da construção, pelo trilho mais perto da coluna (a coroa na laje do dono, o topo do
  lastro contínuo; o resto da coroa e o ombro 4 px abaixo da vizinha, a berma 8 px, o talude da Estrada a 45° até o chão cru, o
  chão cru mais longe). O veículo deitado no chão é inclinado pelo plano dele
  (as 9 amostras da caixa, até 22 graus na frente e de lado; a plataforma só na frente, pelos contêineres) e apoiado no ponto mais
  alto pela base da colisão (`Pegada.cortar`); não serve se fica um vão de mais de 0,85 debaixo dele (a seção do trilho já dá ~0,6:
  o vagão deitado por cima da valeta da berma).
- **A sanfona** (`Sanfona`, o estudo dos trens 4.3): a cabeça correu de 5 a 25 blocos além do ponto e saiu de 2,5 a 7 para o lado de
  fora da curva (na reta, sorteado), o nariz de 8 a 30 graus para fora, de lado em 45%; de 2 a 7 atrás dela, cada um com a frente no
  engate de trás do anterior (35%: o engate quebrou, um vão de 1 a 5), o giro alternando de lado (de 20 a 65 graus, 12% menos a cada
  um), de lado em 30%, capotado em 3%; no aterro de 3 ou mais, metade dos que saíram rolou até o pé dele (tombado ou capotado). O
  encaixe: o retângulo de cada um (`Trens.Caixa`, o teste dos eixos separados com 0,3 de folga) contra tudo o que já está no lugar, os
  cantos a até 11 do eixo (16 no que rolou) e o chão sem vão; senão 0,7, 0,5, o outro lado, 0,5 recuado 3, e por fim reto no eixo,
  recuado até 30; sem lugar, a sanfona acaba ali. O resto fica nos trilhos atrás, desengatado de 1 a 4, o primeiro com o truque da
  frente fora; onde o trilho falta (o pedaço arrancado), no lastro ao longo do eixo. Os truques arrancados (25% dos vagões fora:
  sem os dois, o estrado no chão; deitado, sem um) ficam jogados ao lado (o TRUQUE, o pedido do dono de peças perto); a plataforma
  deitada derruba os contêineres ao lado.
- **Os amassados da batida:** a locomotiva da cabeça (na garganta e na sanfona) com a frente batida em 60% e leve em 25%; o lado de
  baixo do deitado (`Amassado.daPostura`) e o lado que bateu no vizinho (leve, pesado na frente ou atrás); `Amassado.coerente` por
  fim (a porta do lado amassado emperra).
- **As máquinas** (`Maquinas`; a crítica 2.7: uma lista só): a EMPILHADEIRA (40%) no deque de uma doca (`PlantaDoTerminal.Doca`,
  o topo em H + 1,5: o piso do vagão parado na via de carga), ao longo dele, o garfo numa altura qualquer, tombada em 10%; a
  REACH_STACKER (30%, só onde há pilha de contêineres) num corredor de um pátio de carga com pilhas, ao longo dele, a lança abaixada
  (50%), erguida com um CONTEINER_20 atravessado na garra (30%: a lança sobe, de 5 em 5 graus, até a garra e o contêiner passarem
  por cima das pilhas e do que o lote tem de pé) ou tombada de lado com um contêiner caído na frente (20%); o AUTO_DE_LINHA (30%)
  numa via do pátio (metade) ou na linha a 60 a 1.200 blocos do pátio, nos trilhos (70%) ou tombado ao lado deles. O que não cabe
  vira outra (a empilhadeira sempre tem doca: com maquinários ≥ 1 há galpão). A garra é a do modelo (`Maquinas.garra`: o pivô dela
  com a lança, a conta do jogo conferida no ComposicoesTest).
- **Nada se encosta:** os retângulos de todos os veículos do lugar a 0,3 uns dos outros (o contêiner em cima da plataforma, de
  propósito, fica de fora: `NaFerrovia.emCima`), fora dos lotes do terminal (menos as máquinas, que são deles e conferem o desenho
  do lote, o Volume, e as pilhas) e dos caminhões das docas (`Vagas`).
- **A ficha no mundo** (`NaFerrovia`): o Carro, o Mecanismo, a cena, o grupo (a composição ou a máquina), a via, a estação e o sentido
  (os de rodas nos trilhos) e se fica em cima de outro. O Carro e a ficha do bloco não mudaram: o Mecanismo vai na tag "mecanismo"
  (`CarroBlockEntity`), como na arte.
- **Os sorteios:** SplittableRandom com os sais próprios, novos no Carros: 0xCA77_000C (o lugar: a cena e a composição de cada
  trem), 0xCA77_000D (a ficha de cada veículo), 0xCA77_000E (a sanfona) e 0xCA77_000F (as máquinas), pela semente da metrópole
  (misturada; nunca a crua).
- **Como entra no chunk** (`Composicoes.perto`): os lugares com o terminal a até 240 do chunk e os das linhas que passam a até 28
  dele (as metrópoles das pontas, `Composicoes.donosDaLinha`, só se o chunk fica a até 3.600 blocos da ponta delas, ao longo da
  linha); cada lugar é calculado uma vez e guardado pela semente da metrópole ("get, calcular fora, putIfAbsent"). O Estacionar põe
  os veículos depois dos carros (a seção "Como entram no mundo").

### O vagão do metrô (M4A1c, a arte; 07/10/2026)
O pedido do dono (06/10/2026, [[transportes-m4a1]]): o metrô com "alguns trens parados"; o lugar deles está em [[11-o-metro]]
("Os trens parados"). O desenho é proposta do agente (`lab/veiculos/vagao_do_metro.py`), feito para caber no vão do metrô:
- **A caixa:** 208 x 46 x 60 px (13 x 2,875 x 3,75 m), 224 px de engate a engate (o passo: o corpo + 16); os dois truques do
  vagão de carga (os pivôs a ±74 px, a roda de 7 px), o piso a 20 px do trilho (1 px abaixo da plataforma da estação). A meia
  largura de 23 px deixa 0,0625 até a borda da plataforma; o alto deixa 0,88 de folga debaixo da luminária do túnel raso, na
  cota mais alta. O desenho não passa da caixa da colisão em NENHUMA forma (o CarrosTest confere os cantos girados de todo
  elemento): os lados ficam 0,3 px para dentro dos cantos e da cornija (a tinta raspada, um adesivo a 0,3 px da chapa, fica no
  plano dos cantos) e a cornija não amassa; só o vinco do teto leve (um adesivo) passa 0,3 px do alto, e a trava do lugar conta
  com ele (`VagoesDoMetro.PELE`). ⛑ 07/10/2026, a revisão: a cornija do teto leve girava para fora (24 px: ±1,5 bloco, encostando
  no plano da borda da plataforma) e a tinta raspada ficava a 23,3 px; a trava não via nenhum dos dois.
- **Os lados**, em planos de uma face pintada (o painel do _trem.py): a saia preta, a chapa de baixo canelada (as juntas a cada
  4 px: o inox), a FAIXA DA COR DA LINHA (de 24 a 27 px: a pintura 2, que o jogo tinge com a cor da linha) e a chapa de cima;
  cinco janelas de cada lado (o vidro do jogo: inteiro, trincado ou sem), os cantos e a cornija (0,3 px para fora dos lados); o
  teto em chapa com as juntas;
  por baixo, as caixas de equipamento, os reservatórios e os truques. Dentro (aparece pelas janelas quebradas e pelas portas
  abertas): o piso, os bancos ao longo dos lados e os balaústres amarelos.
- **As portas** (três de cada lado; a folha de 20 px com a janela, a faixa e a borracha das beiras): cada porta é um acessório,
  um de três estados, que o lugar sorteia: a folha fechada no vão (porta_e0 a porta_d2), meio aberta (corrida 10 px para dentro
  do bolso da parede: meia_e0 a meia_d2) ou caída, deitada no piso de través no vão (girada 84 graus em volta da beira de
  baixo: caida_e0 a caida_d2); sem nenhum, o vão aberto. As folhas fechadas e meio abertas amassam com o lado: as formas delas
  são filhas do acessório ("extra_porta_e0" e, dentro, as formas do lado esquerdo); o lab/tipos_java.py e o
  lab/previa_carros.py contam o acessório pelo nome de antes do "__" (⛑ 07/10/2026: a prévia escondia as formas, e a ficha
  listava cada forma como um acessório).
- **As pontas:** a de trás é sempre a passagem (a porta de intercomunicação escura, com a janelinha, e o fole de borracha); a da
  frente é um acessório de dois: a cabine ("cabine": o para-brisa largo, a caixa do letreiro apagada, sem letra, os faróis, as
  lanternas, o console, a poltrona e a divisória) ou a passagem ("testa", com o banco da ponta). O vagão da cauda é o da cabine,
  virado.
- **A pintura** (`Pinturas.doMetro`): a caixa de aço (o inox desbotado, o branco, o creme, o cinza-azulado) e a faixa na cor da
  linha, a do PAINEL das estações, clareada de 1/0,84 (o tom do painel do lugar); a ferrugem dos veículos
  (`Pinturas.ferrugemDoMetro`). Os amassados de trem: os lados (a caixa, as janelas e as folhas) e o teto leve (a chapa desce 1
  px no meio; a cornija fica). Sem número, sem letreiro, sem logotipo.
- **A textura:** 512 x 320, oito PNG (com o vidro e a pintura 2): **5,2 MB** na placa de vídeo (512 x 336 e 5,5 MB antes da
  revisão); as faces pintadas de peças
  diferentes no mesmo plano, 0 (o TrensTest).
- **A ficha** (`VAGAO_DO_METRO`, o último do enum: a ordem dos 26 de antes não muda): TREM, a ficha do trilho (224, 74, 7), as
  formas de trem, os 20 acessórios com a chance da prévia (as portas fechadas e a passagem); quem sorteia é o lugar
  (VagoesDoMetro). Nada abre pelo clique ainda (o M4b).
- **A prévia:** `python lab/previa_carros.py vagao_do_metro --folha trem --trilho --extras cabine,porta_e0,meia_e1,caida_e2`
  (os acessórios pelo nome; sem as portas pedidas, o vão fica aberto).

### Os veículos de serviço (o ajuste do M4A1, 07/10/2026)
Os pedidos do dono (07/10/2026, [[../design/01-capitulo-1-ambientacao]], "O M4A1 visto pelo dono, e os ajustes antes do M4A2"):
"a escada do carrinho parece ridiculamente pequena em relação ao restante da imagem" e "as paleteiras e os blocos de pallet [...]
a paleteira pode ser considerada um veículo nesse caso específico". Quatro tipos novos, no fim do enum (depois do vagão do metrô:
a ordem dos 27 de antes não muda), MAQUINA (fora da rua: Mistura peso 0), com o modelo por código (`lab/veiculos/`, a ajuda
`_servico.py`: as rodas com os aros do pneu furado), as regras dos tipos novos do M4A1b (as faces que não se cobrem: o TrensTest
procura os pares; as peças iguais dividem a caixa de UV) e a escala de **1 bloco = 1 m**. Tudo é proposta do agente:

| tipo | medidas (m) | o que tem | acessórios | amassa |
|---|---|---|---|---|
| ESCADA_DE_EMBARQUE | 7,5 x 2,5 (120 x 40 px), a cabine 1,9 | o chassi, a cabine baixa (a frente com a grade e os faróis, os vidros, o painel, o banco e o volante), a grade de piso, as camisas do cilindro, os macacos, o para-choque com as faixas de alerta; a ESCADA (o grupo "lanca": as longarinas, 12 degraus de grade, os montantes e os corrimãos, as hastes do cilindro) e a PLATAFORMA de cima ("spreader": o piso de grade, as grades dos lados, o batente de borracha) | o giroflex | os lados da cabine |
| TRATOR_DE_BAGAGEM | 2,75 x 1,4, o capô a 0,94 | o capô com a grade e os faróis, o piso do operador, o banco, o volante, a caixa das baterias, o engate com o pino | a cabine (os montantes, o teto, o para-brisa e o vidro de trás) | os lados |
| CARRETA_DE_BAGAGEM | 3,4 x 1,6 com a barra (o estrado de 2,5 a 0,6 do chão) | o estrado de chapa xadrez, as grades da frente e de trás, os cantos, a armação do toldo a 1,9, os corrimãos dos lados, a barra com o olhal, o gancho | a lona rasgada, as duas cortinas rasgadas, as malas (três montes: na frente, no meio, atrás) | não |
| PALETEIRA | 1,6 x 0,56; os garfos de 1,16 a 0,1 do chão; o timão de pé a 1,19 | os garfos com os roletes, o chassi, a caixa da bomba com o cilindro, as rodas de direção, o timão com a alça | o pallet nos garfos (1,2 x 0,8, as tábuas, os tocos e as travessas, os garfos pelos vãos), as caixas de papelão ou os sacos em cima dele | não |

- **A escada é a lança do Mecanismo** (a do reach stacker): no arquivo, abaixada (REPOUSO, 14 graus acima da horizontal; a
  plataforma a 2,51 m, por cima da cabine); o jogo a sobe pela `lanca` da ficha, e a plataforma (o "spreader", filho dela) gira o
  contrário e fica de nível. Com 8,26 graus, o topo do piso da plataforma fica a 3,4 m (a soleira da porta de um avião de
  corredor único: `NoAeroporto.ALTURA_DA_PLATAFORMA`); o lugar usa até 12 graus (3,79 m: `NoAeroporto.LANCA_DO_LUGAR`).
  A camisa do cilindro é do chassi (de pé, parada) e a haste é da escada (gira com ela): a haste fica de pé no meio do curso
  (girada 20 graus no arquivo, `HASTE_GIRO`), e de 0 a 12 graus o pé dela fica dentro da camisa (de 2,3 a 18 px abaixo da boca)
  e o eixo entra pela boca (o NoAeroportoTest confere pela conta do jogo; ⛑ 07/10/2026, a revisão do ajuste do M4A1: de pé no
  espaço da escada, a haste saía pela frente da camisa e, com a escada na porta, ficava 3 px à frente dela, com a ponta solta
  no ar a 1,1 m). Os degraus ficam de nível no meio do curso (girados 18 graus: 4 de cada lado). A escada e a plataforma são só desenho (META
  "foraDaCaixa", como a lança do reach stacker): a colisão é a do chassi e da cabine. A conta (`alturaDaPlataforma`, `lancaPara`,
  `frenteDaPlataforma`) e o modelo andam juntos: o NoAeroportoTest confere pela conta do jogo (S·R·S) no .bbmodel.
- **O timão da paleteira** é fino (1 px): sozinho, a Pegada não o vê (3 de 16 retas por coluna); o perfil (META "perfil") sobe a
  bomba e o timão juntos (0,375 x 0,56 m até 1,19 m).
- **As malas da carreta** são três montes (`malas_frente`, `malas_meio`, `malas_tras`) que o lugar sorteia à parte: a carreta com
  malas (25%) leva uma das sete combinações (⛑ 07/10/2026, a revisão do ajuste do M4A1: era um acessório só, a mesma arrumação em
  toda carreta, e duas vizinhas da fila ficavam iguais). Medido (NoAeroportoTest, 6.000 sorteios): as sete combinações, de 203 a
  246 cada; duas carretas com malas seguidas, a mesma arrumação em 15%.
- **O bloco do meio** (`NoAeroporto.comMeio`, também das paleteiras): o bloco que desenha só entra numa célula da coluna do meio
  (Pegada.temMeio, a seção "Os blocos que o veículo ocupa"). A seção tombada deixa a coluna do meio no vão (o caminhão da escada:
  o chassi de 9 px ao lado da cabine de 30; a paleteira: os garfos de 2 px ao lado da bomba de 19), e a paleteira no cais (o chão
  de meio bloco) tem os garfos abaixo da primeira célula. Sem célula ali, o lugar desliza o veículo até meio bloco (de quarto em
  quarto, o mais perto primeiro: `DESLIZES`) até a coluna do meio ter uma; a escada na porta e o veículo de pé na fila (o lugar
  exato) não deslizam: o lugar não serve. Medido (a sonda do NoAeroportoTest, 6.000 poses sorteadas, 07/10/2026): sem célula
  antes do deslize, 555 de 987 caminhões da escada tombados (56%), 483 de 1.004 paleteiras tombadas (48%), 62 de 247 paleteiras
  de pé no cais, 4 de 249 de pé no chão e 19 de 990 tratores tombados; o deslize achou todas (⛑ 07/10/2026, a revisão: antes,
  49 de 667 paleteiras e 5 de 438 veículos do pátio dos mundos de teste ficavam só com os pedaços invisíveis, pela medida da
  revisão nos mundos 11, 22 e 33 do ComposicoesTest).
- **A pintura** (`Pinturas.daLogistica`): o caminhão e o trator nas cores do pátio (o branco 30, o amarelo 25, o laranja 15, o azul
  15, o verde 8, o vermelho 7), a escada (a cor 2) no alumínio, no branco ou na cor da cabine (20%); a carreta no cinza-azulado, no
  azul, no verde, no amarelo, no vermelho ou no cinza; a paleteira no vermelho 35, no amarelo 25, no laranja 20, no azul 15, no
  preto 5. **A ferrugem** (`Pinturas.ferrugemDeServico`, "da mesma forma que temos nos veículos"): pouca 25%, média 40%, muita
  35%. Os materiais novos do gerador: a madeira do pallet, o papelão, o saco de ráfia e a lona rasgada (os furos transparentes).
- **A textura:** 2,65 MB na placa de vídeo (medido nos PNG em 07/10/2026): o caminhão 1,57, a carreta 0,49, o trator 0,46, a
  paleteira 0,12. O total dos 31 tipos: 118,5 MB.
- **O lugar:** o do aeroporto em [[12-os-aeroportos]] ("Os veículos do pátio": NoAeroporto, a escada na porta ou parada, a fila
  de bagagem, o solto); o da paleteira em [[10-a-ferrovia]] e [[08-cidades-e-estradas]] (Paleteiras, a seção seguinte).
- **As prévias:** `python lab/previa_carros.py escada_de_embarque --folha trem --hatch --lanca 8.26` (erguida), `trator_de_bagagem
  --extras cabine`, `carreta_de_bagagem --extras lona,cortina_e,malas_frente,malas_tras`, `paleteira --extras pallet,caixas`.

### As paleteiras no mundo (Paleteiras; o ajuste do M4A1, 07/10/2026)
Conta pura, no nível 3: lê o desenho dos lotes (o Volume, que já tem os pallets das Ruínas, `Logistica`), as pilhas de contêineres,
os trens e as máquinas do terminal (Composicoes) e os carros das vagas (Vagas). Proposta do agente:
- **quantas:** em cada armazém do terminal de carga, nenhuma (35%), uma (40%) ou duas (25%); em cada pátio de carga e pórtico, uma
  em 35%; em cada mercado, uma em 45% (duas em 15% desses), pelo sorteio do lote (o sal 0xCA77_0012);
- **onde:** em 80% das vezes, ao lado de um pallet do lote (de 1,6 a 2,2 blocos dele, os garfos virados para ele, um pouco torta:
  a carga que parou ali); senão, num lugar livre do lote. No cais, em cima do deque (o topo da laje, H + 1,5);
- **como:** o pallet nos garfos em 40% (e, nesses, as caixas ou os sacos em 50%), tombada de lado em 12% (e essa sem o pallet: o de
  1,2 x 0,8 m passa 1,9 px de cada lado da seção de 0,56 m, e a Postura assenta a seção; ⛑ 07/10/2026, a revisão do ajuste do
  M4A1: a beira dele entrava 0,12 m no chão), a pintura e a ferrugem dos veículos de serviço;
- **o bloco do meio:** a coluna do meio sempre com uma célula (`NoAeroporto.comMeio`: a tombada e a do cais deslizam até meio
  bloco; a seção anterior);
- **nada se encosta:** os blocos dela no lote, onde o desenho não tem nada de pé (nem pallet, nem parede, nem baú), em cima do chão
  inteiro (no cais, da laje), fora das pilhas; o retângulo (com o pallet dos garfos) a 0,3 dos trens, das máquinas, dos caminhões
  das docas, dos carros das vagas e das outras paleteiras. Tudo guardado pela semente do lugar.

### Os carros dos lotes (Vagas)
- **Nas vagas** (as faixas pintadas, Peca.VAGA, de 3 em 3): o estacionamento da metrópole e o da
  frente do mercado e do shopping. Cada lote tem a sua lotação, de 10% a 45% das vagas, pela semente
  do prédio (um quase vazio, outro cheio). O veículo fica no meio da vaga, ao comprido dela.
- **Nos postos:** 35% das bombas têm um veículo do lado, na pista entre as ilhas.
- **Na doca do terminal de carga** (M4A1b, 07/10/2026; [[10-a-ferrovia]]): as vagas pintadas do pátio de manobra do armazém e
  do pátio de carga (`Vagas.temCarros`, o lugar `Mistura.Lugar.DOCA`): caminhões ~70% (o baú 30%, o aberto 20%, o basculante
  12%, o tanque 8%) e picapes, vans e um ou outro carro. A lotação, a mesma das vagas. As vagas do pátio de carga têm o fundo das
  do armazém (as faixas de z = 2 a 10: o caminhão de 9,5 cabe) e o veículo nunca entra numa pilha de contêineres (blocos da
  Construcao, fora do Volume: o `Vagas.cabe` lê a `PlantaDoTerminal.pilhasDoLote`). Medido no ComposicoesTest (2.000 lotes
  sorteados, 07/10/2026): 69% de caminhões no armazém (3.892 veículos; 3.933 antes dos pallets do ajuste do M4A1, que tomam um
  pedaço da fileira junto da parede) e no pátio de carga (341); antes da revisão, com as faixas
  de 1 a 5 e as pilhas logo atrás, o pátio de carga tinha 1,4% de caminhões e 4,9% dos veículos dentro de uma pilha.
- O veículo só fica onde não há nada de pé no caminho, sobre o chão inteiro do lote e sem passar da
  cerca. 1% de virados; a moto no descanso ou deitada.

### Os blocos que o veículo ocupa (Pegada, BlocoCarro, ParteDoCarro)
- O volume são as caixas do **perfil** do tipo (o capô, a cabine, o porta-malas; o trecho de cada
  acessório entra se o veículo o tem), postas na pose. Em cada coluna de bloco, 16 retas verticais cortam
  o volume; a coluna entra com 3 ou mais acertos, uma célula por bloco, com a altura em oitavos.
- **A coluna do meio precisa de uma célula** (`Pegada.temMeio`): o bloco do meio entra numa célula dela (a coluna de
  ⌊x⌋, ⌊z⌋ do meio do modelo); sem nenhuma, o veículo vira só os pedaços invisíveis, a colisão sem o desenho. Quem põe os
  veículos de serviço confere e desliza o veículo até ter (`NoAeroporto.comMeio`, "Os veículos de serviço").
- **O bloco do meio** (BlocoCarro) guarda a ficha (CarroBlockEntity: o tipo, onde fica o meio, a pose,
  o estado, os amassados, a cor 2, os acessórios e, nos trens e nas máquinas, o Mecanismo) e é por ele que o cliente desenha
  o veículo inteiro. **Os pedaços** (ParteDoCarro) são invisíveis, só a colisão; cada um acha o bloco do meio entre os blocos
  com ficha dos chunks carregados até o alcance (11 blocos, a locomotiva), sem limite na altura (⛑ 07/10/2026: antes, o cubo
  de ±7 x ±4 x ±7 bloco a bloco; com o alcance da locomotiva seriam 4.761 leituras por pedaço quebrado).
- Quebrar qualquer pedaço quebra o veículo todo, sem soltar a sucata (o M4c). Desde a L2 da Alpha jogável (20/11/2026), o que ele
  guarda cai no chão antes de os pedaços saírem (a seção "O loot nos veículos").
- **A seção de avião** (desde o M4A2a, 08/10/2026; a Categoria.AVIAO, [[13-os-avioes]]): o volume são as **caixas explícitas** da
  ficha (`TipoDeCarro.caixasDoAviao`), não o perfil; a origem é o meio da seção e a Postura não assenta. Duas seções do mesmo avião
  que dividem uma coluna dividem as células: cada célula tem **um dono** (o de mais raios na coluna; no empate, a ordem menor), e o
  pedaço quebrado acha a dona e só as células dela saem (`Montagem.ganha`, no `ParteDoCarro` e na geração). Os carros não mudam
  (o primeiro bloco com ficha achado). O desmontar da seção pede à `Montagem.queSaem` as células que saem: cada vizinha entra uma
  vez só (a Pegada dela com os raios, só nas colunas da seção: `Pegada.celulasComRaios` com a janela), e só a que pode encostar
  (⛑ 08/10/2026, a revisão do M4A2a: refazia a Pegada de cada vizinha para cada célula, de 46 a 143 ms por seção quebrada; agora
  ~2,5 ms, o AvioesBaseTest mede).
- **Os aviões nos aeroportos** (desde o M4A2e2 e a integração do M4A2, 08/10/2026; [[13-os-avioes]]): as seções das seis famílias (o
  jato médio, o teco-teco, o bimotor, o turbo-hélice, o jato regional e o jato largo), as PEÇAS SOLTAS dos aviões (os 8 tipos `PECA_*`
  de avião: a roda, as pernas, as poltronas, o contêiner, o painel, a porta e o escombro, a categoria PECA, como o truque solto) e os
  BLOCOS MIÚDOS (`BlocoMiudo`: a mala e a chapa retorcida, sem item) entram pelo `Estacionar` como os outros veículos, na conta do
  `Avioes` (um dono por célula, nada encostado).
- **Os aviões fora dos aeroportos** (desde o M4A2f e g, 09/10/2026; [[13-os-avioes]]): os caídos das quedas na linha da pista e no
  ermo (`Quedas`, com as cenas de cada tipo de queda em `CenasDasQuedas` e os montes de areia em volta das peças meio cobertas) e os
  teco-tecos e bimotores das pistas de terra (`NasPistasDeTerra`), com as mesmas seções, peças e miúdos e o mesmo contrato. O chão
  deles é o das Ruínas (a queda e a pista de terra, [[12-os-aeroportos]]), lido pelo `ChaoDasQuedas` e pelo `ChaoDaPistaDeTerra`, os
  dois filhos do `ChaoDosAvioes` (o construtor sem a planta do aeroporto: o chão de fora dele).

### O som de cada bloco (a S0 da Alpha, 20/11/2026)
- **O veículo é um bloco só** (o do meio e os pedaços), de chapa: o `Material.CHAPA` do núcleo, o COPPER do jogo (o metal gravado; o METAL
  de antes era a pedra no tom 1,5). O abrir e o fechar do porta-malas (a L2) também são os da chapa (o alçapão de ferro).
- **Os miúdos pelo material** (o `BlocosCarros`, só o som): o `metal()` é a chapa (o carrinho de bordo, o enterrado, o cilindro de ar, a
  chapa retorcida); o desencarcerador, o aço pesado; a peça de bicicleta, o metal miúdo; as malas rígidas (as de bordo e as grandes,
  inteiras e rachadas), o luminoso de táxi e a caixa de isopor, o plástico; as cédulas, o papel; a mala de pano, as bolsas, o malote, o
  rolo de mangueira e o estojo de violão seguem no tecido; o calço de roda tem o material pela cor (o `SomDoEstado`: a madeira, o plástico
  amarelo, a borracha, o plástico laranja).
- **As tags** `devilsden_nucleo:som/<material>` do Carros (`data/devilsden_nucleo/tags/blocks/som/`) saem do
  `lab/materiais_da_decoracao.py --grava`; o teste do lab confere que o Java declara o material da tabela. O som de cada material está no
  doc 23 do som ([[23-o-som]]).

### Como entram no mundo (Estacionar, Estrada.DEPOIS)
As Ruínas chamam, no fim da construção de cada chunk (depois das estradas, dos prédios e do
mobiliário), os ganchos de `Estrada.DEPOIS`; o Carros põe o dele (Estacionar). Cada chunk põe só as
células dele. Assim o veículo sai inteiro, gere-se primeiro o chunk que for. Um pedaço só entra onde há
ar, planta ou entulho; o do meio entra sempre, menos num bloco da via do trem (o trilho, o da curva, o embutido
na pista, o para-choque: a trava do M4A1a; o NoTrilho já tirou esse carro antes). **Só nasce veículo em chunk novo.** Desde
07/10/2026, junto dos da Frota, os do anel da rotatória do centro da metrópole (`NaRotatoria.perto`).

Desde o M4A1b, depois dos carros, **os trens e as máquinas** (`Composicoes.perto`). O trem é a exceção que fica em cima da via (o
NoTrilho é dos carros): o chão dele é o topo do trilho, e a célula mais baixa da coluna do meio cai no bloco do trilho (desde a via
contínua, o dono fica de 2 a 17 px acima do pé do bloco dele, e o topo do trilho até 6 px dentro do bloco de cima). Por isso o bloco do meio do veículo da ferrovia vai na célula
**mais baixa livre** da coluna do meio (ar, planta, entulho ou um pedaço de outro veículo: o contêiner em cima da plataforma) ou,
sem nenhuma livre (o veículo baixo deitado no lastro), na camada do lastro ou do cascalho; nunca no trilho, no cais nem num carro.
A coluna do meio é de um chunk só, e o que já está nela foi posto antes, no mesmo chunk: a ordem dos chunks não muda nada. A ficha
guarda o meio em relação ao bloco (o desenho não muda) e o Mecanismo (`be.guardar(c, mecanismo)`); o pedaço quebrado acha o
bloco do meio pela Pegada, onde ele estiver.

Desde o M4A1c (07/10/2026), **os trens parados do metrô** (`VagoesDoMetro.perto`: os das metrópoles que encostam no
chunk), do mesmo jeito que os trens da ferrovia: debaixo da terra, depois do ObrasDoMetro do mesmo chunk (o Estrada.place chama o
metrô antes dos ganchos), o bloco do meio na célula mais baixa livre da coluna do meio (o ar do túnel) e os pedaços só no ar. A
conta (o lugar, o vão, a trava) está em [[11-o-metro]].

Desde o ajuste do M4A1 (07/10/2026), por fim, **os veículos do pátio dos aeroportos** (`NoAeroporto.perto`: o caminhão da escada,
com a escada na `lanca` do Mecanismo, o trator e as carretas) e **as paleteiras** (`Paleteiras.dosTerminaisPerto` e, no laço dos
prédios, `Paleteiras.doMercadoPerto`), do mesmo jeito: o bloco do meio na célula mais baixa livre da coluna do meio, os pedaços só
onde está livre.

Desde o M4A2f e g (09/10/2026), no laço dos aviões dos aeroportos, **os aviões caídos fora dos aeroportos** (`Quedas.perto`: as
seções, as peças e os miúdos das quedas que encostam no chunk; os montes de areia por último) e **os teco-tecos das pistas de terra**
(`NasPistasDeTerra.somar`). O chão já está escrito quando o gancho roda (o ChaoDaQueda e o ChaoDaPista, no `Estrada.place`), e a
conta lê o mesmo chão pela planta (o topo da queda, o `chaoDoAviao` da pista): nada flutua nem entra no chão. A queda nunca cai numa
pista de terra (a integração do M4A2f e g: a queda lê o sítio da pista, [[12-os-aeroportos]]).

### O trilho e a passagem de nível (NoTrilho; o M4A1a, 07/10/2026)
A ferrovia ([[10-a-ferrovia]]) cruza a rodovia na passagem de nível, com o trilho embutido no bloco do topo da pista
(o TRILHO_NA_PASSAGEM: no do asfalto, ou no da laje onde a pista tem meio bloco). Na rodovia (o `Frota.daEstrada`):
- **as reservas da cancela** (o mastro, a lança e as peças deitadas de cada mão, e a placa de aviso) vêm nas reservas da
  rodovia (a Sinalizacao: `PassagensDaRodovia.reservas`, só geometria), e os carros desviam delas como do mobiliário;
- **nenhum veículo em cima da via** (alguma coluna da Pegada a menos de 4 do eixo do trilho; os trilhos são os de
  `PassagensDaRodovia.trilhos`, a até 16 da rodovia), a não ser o de rodas no asfalto (de rodas, apoiado no chão, de
  quatro rodas) com a célula do meio acima do bloco do trilho embutido: a cena do carro parado entre as cancelas (plano
  §3.12). O enterrado na areia, o do barranco, o virado e a moto deitada saem: a célula do meio deles entra sempre e
  apagaria o trilho;
- **o batido num poste que não nasce** sai (o poste a menos de 6 do trilho ou em cima da cancela não nasce: Estrada.postes).
Nas ruas não muda nada: o trilho não entra nas cidades (o pátio fica fora delas).

### O desenho (CarroRenderer, ModeloDoCarro, ModelosDosCarros)
- O jogo lê os `.bbmodel` toda vez que carrega os recursos (F3+T relê): cada grupo vira uma parte, cada
  cubo uma caixa com a caixa de UV de entidade; o cubo girado vira uma sub-parte. O log diz "41 modelos
  de carro lidos" (os 15 carros, os 11 do M4A1b, o vagão do metrô do M4A1c, os 4 veículos de serviço do ajuste do M4A1 e, desde
  08/10/2026, as 10 seções do jato_medio do M4A2a; eram 11 com o tonel em degraus, que saiu quando o dono escolheu o casco de
  placas). Desde o M4A2a, a face com `"texture": null` não se monta (os aviões) e os grupos dos carros que faltam (as portas, as
  rodas) são tolerados.
- Até quatro passadas com a mesma geometria: a **pintura** (tingida com a cor), a **pintura 2** (tingida
  com a cor 2, se o tipo tem), os **detalhes** do vidro dele e a **ferrugem** do grau dele (nos aviões, desde 08/10/2026, a
  ferrugem 4, o destroço, e a 5, o queimado, são uma camada em tons de cinza tingida: [[13-os-avioes]], "O desgaste").
- **A ordem das passadas com o Iris** (⛑ a G0b da Alpha jogável, 20/11/2026; a lição
  [[../aprendizados/o-iris-inverte-as-passadas-do-block-entity]]): a camada de cima ganha da de baixo só por vir DEPOIS, na mesma
  profundidade. O Iris 1.7.6, com ou sem shader, troca a fila de desenho do jogo pela dele (o `FullyBufferedMultiBufferSource`) e a
  desenha no fim do quadro, um tipo de desenho de cada vez, na ordem de um grafo: a aresta "depois de" só nasce DENTRO de um grupo, e o
  Iris abre um grupo para cada entidade, nunca para os block entities; os tipos soltos saem da ordenação topológica na ordem INVERSA da 1ª
  vez no quadro. A pintura saía por último e cobria o resto: o carro sem a ferrugem e os faróis, o avião sem as linhas e a sujeira, a
  escada de embarque sem a pintura laranja (o achado G0.16 da G0). Agora o `desenhar` abre o grupo da fila do Iris antes da 1ª passada e o
  fecha no `finally` (a `OrdemDasPassadas`, pela reflexão no `Groupable` do Iris: nenhuma dependência no build; sem o Iris, nada muda; a
  fila da rachadura do bloco quebrando agrupa pela fila principal; um erro do Iris no grupo desliga a ordem e avisa uma vez). O log do
  Carros diz "a ordem das passadas no Iris: ..." ao carregar o desenhista; `-Ddevilsden.semOrdemNoIris=true` desliga (o desenho de antes).
  A prova (20 e 21/11/2026; o roteiro `alpha-g0b`, a vitrine da G0 no MESMO mundo, o `medida_alpha_g0_1` copiado da pasta de build da
  G0: os mesmos blocos e os mesmos veículos; 8 fotos por configuração, ao meio-dia e às 9h; o ANTES no mesmo build, com a chave): com o
  Iris sem shader, ANTES, o carro de perto, o avião e a escada de embarque, o avião de perto, a viatura e o ônibus escolar saem sem a
  ferrugem, as linhas e a sujeira (a foto difere 0,02 a 0,03, de 0 a 255, da do Iris da G0: o mesmo defeito); DEPOIS, com tudo: contra
  a foto do Sodium, a diferença média é de 0,01 a 0,04 nas 8 fotos, e só 0,02% a 0,05% da imagem passa de 30. O Sodium e o
  Iris DEPOIS diferem de "sem nada" na mesma medida (0,18 a 1,32: as nuvens de longe cobertas pela névoa, a diferença de vista da G0), e
  o "sem nada" de agora difere 0,03 do da G0 (sem o Iris, o conserto não toca no desenho). Com o Photon cru (a sombra dos BEs ligada), as
  camadas também voltam, e a sombra fica a da G0: a parte escura do chão passa de 27,79% para 27,82% da metade de baixo da foto (o carro
  ao meio-dia) e de 13,46% para 13,79% (o avião), com a sobreposição (IoU) de 0,95; o avião às 9h contra a foto da sombra da G0 (o
  mundo teste_ da mesma semente), 7,68% e 8,01%, IoU 0,86 (o escuro a mais são as camadas). A prancha:
  `docs/design/estudos/alpha-jogavel/g0b-camadas.jpg`; as fotos inteiras e os logs, fora do Git, em
  `C:\Users\pedro\.devilsden-build-alpha-g0b\resultados\<antes|depois>-<configuração>\`.
- O veículo gira para o rumo, inclina com a rua, assenta e rola. Cada zona mostra a forma dela; cada
  acessório aparece pelo bit dele (as peças dos trens e das máquinas, pelo Mecanismo). A porta aberta gira na dobradiça para fora; o porta-malas sobe,
  levanta ou desce (em X), e o da ambulância e o do baú abrem de lado (em Y). O quanto ele abre é o `TipoDeCarro.aberturaDaTampa` (desde
  22/11/2026: o teto pesado emperra a tampa do hatch; a seção "A tampa presa na dobradiça", abaixo). Deitado, a porta de baixo
  não abre e a de cima abre para o céu.
- **As portas do ônibus** (o escolar e o rodoviário são pinturas do mesmo modelo): as duas ficam do lado
  direito e cada uma tem duas folhas que dobram PARA DENTRO (o dono, 07/10/2026: "um ônibus normalmente
  abre para dentro, em duas partes"; antes, abriam como a de um carro). A porta não gira; as folhas, presas
  nas beiras do vão, giram 1,45 radiano cada uma para um lado (TipoDeCarro.portasDobraveis e giroDaFolha: o
  sinal mora ali, [[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]) e ficam de lado na beira do
  vão, dentro do ônibus. Deitado sobre o lado direito, as duas travam.
- É desenhado mesmo com o bloco do meio fora da tela e até 128 blocos. A seção de avião (M4A2a), até 256 blocos do meio do avião,
  com a guarda do quadro e as variantes da pintura 2: [[13-os-avioes]], "O desenho".
- **A distância vezes o fator do Desenho** (a R-A2 da Alpha jogável, 19/11/2026): as duas distâncias passam pelo `Desenho` do núcleo
  (o cliente; um fator por tipo: o `VEICULO` nos 128, o `AVIAO` nos 256), que a G3 escreve pelo degrau da qualidade gráfica; hoje os dois
  em 1,0, as distâncias de sempre. A exceção do raio (`TipoDeCarro.desenho`) não muda com o fator. O mesmo gancho está na cancela (o
  `CANCELA`, nos 96: [[10-a-ferrovia]]) e nos fios (o `FIOS`, nos 128 e 256: [[18-a-energia]]).

### Os modelos e as texturas (lab/)
- `python lab/gera_carros.py` escreve os 108 `.bbmodel` (desde 18/10/2026, a decoração parte 3: a moto da polícia, o patinete, o fora de estrada e as duas metades do carro partido; os 31 veículos; desde 08/10/2026, as 48 seções de avião das seis famílias e as 8 peças soltas dos aviões: [[13-os-avioes]]; desde 15/10/2026, os 5 militares; desde 16/10/2026, as 6 peças soltas dos carros; desde 17/10/2026, as 4 peças novas e o caminhão de lixo da atualização de variação) e as texturas, por código, com arte nossa
  ([[arte-texturas-e-modelos]]): os quatro carros do começo estão no próprio script; os outros, em
  `lab/veiculos/<tipo>.py`, cada um com o `modelo()` e o `META` (as medidas e as regras). As convenções (a
  frente em -Z, a caixa de UV, os grupos) estão no começo do script; o jogo depende delas.
- `lab/amassados.py` faz as formas dos amassados, o empacotador das caixas de UV (um mapa de ocupação
  que usa os cantos vazios da caixa) e a pintura: cada pedaço recorta a pintura da peça inteira (a grade
  e os faróis continuam um desenho só; o cubo comprido cortado em pedaços não tem emenda).
- **A ambulância** tem a cruz vermelha desbotada (o dono, 07/10/2026: "basta colocar a cruz vermelha"; antes,
  a linha do batimento): 12 pixels, os braços de 4, no painel de cada lado do baú, e 14 pixels no teto,
  atrás da caixa do ar; a ferrugem passa por cima.
- **A ferrugem fina** (a moto e a bicicleta, 07/10/2026; o dono pediu a ferrugem também nelas): os tubos
  de 1 pixel eram borda inteira (a borda enferruja antes) e a bicicleta já saía muito enferrujada no grau 1,
  com o 2 e o 3 quase iguais; o aço tinha a ferrugem fixa, igual nos três graus. Agora a face fina não tem
  o a mais da borda nem os escorridos, e as manchas do aço e do aro vão nas camadas da ferrugem, crescendo
  com o grau. A parte da pintura enferrujada nos graus 1, 2 e 3: a bicicleta 17%, 33% e 56% (antes 42%, 83%
  e 91%), a moto 14%, 34% e 57%; o aço da moto, 10%, 18% e 28% (antes 17% nos três). Os outros veículos não
  mudaram.
- `lab/tipos_java.py` tira do modelo as fichas do TipoDeCarro (o perfil com os acessórios, os do teto, o
  teto afundado, as formas); `lab/previa_carros.py TIPO` desenha o veículo de cinco lados, com a cor, as
  rodas, a porta aberta, os acessórios e os amassados pedidos (--amassado frente=2).
- As texturas, por tipo (256 ou 512 de largura, a altura que couber): `<tipo>_pintura.png`,
  `<tipo>_pintura2.png` (os de duas cores), `<tipo>_detalhes_<inteiro|trincado|sem>.png` e
  `<tipo>_ferrugem_<1|2|3>.png` (os aviões também têm o `<tipo>_ferrugem_4.png`, o destroço, em meia resolução, e o
  `<tipo>_ferrugem_5.png`, a fuligem do queimado, em um quarto: [[13-os-avioes]]). Os 15 carros somam 81,6 MB na placa de vídeo (medido em 07/10/2026; antes dos
  amassados e dos tipos novos, 7 MB); os 11 do M4A1b, 28,9 MB, e o vagão do metrô, 5,2 MB (a seção dos trens: o tipo sem vidro só tem o
  `_detalhes_inteiro.png`, e a altura da textura deles não é potência de 2).
- **Se o dono mexer nas medidas** de um modelo, o TipoDeCarro muda junto (lab/tipos_java.py imprime a
  ficha; o CarrosTest confere).

### A tampa presa na dobradiça (a B5 dos ajustes da Alpha, 22/11/2026)
- **O defeito** (o dono, 22/11/2026, depois de jogar a Alpha: "o porta-malas do carro fica literalmente levitando"; o print
  `docs/design/estudos/alpha-jogavel/ajustes-22-11/5-porta-malas-17.42.09.webp`): a tampa traseira do HATCH (o grupo `porta_malas`, a
  dobradiça no alto do teto, `(0, 22, 25)`) se ligava à dobradiça só pelo vidro, um plano de espessura 0. Sem o vidro (o "sem", 25% dos
  hatches; 50% no teto afundado), aberta, a chapa de baixo boiava a 9 px (0,56 bloco) atrás da beira do teto; com o vidro, o plano some de
  lado ([[../aprendizados/o-pendurado-preso-de-verdade]]). A L2 deixou comum: abrir o porta-malas passa a ficha à porta aberta 2 (o sinal).
- **A moldura** (`lab/gera_carros.py`, `hatch()`): as duas colunas (x ±11 a ±13, y 13 a 22) e a travessa de cima (x −11 a 11, y 20 a
  22), em z 24 a 25, no grupo `porta_malas`, na cor do carro (a face de dentro, o interior, como a da chapa), encostadas na dobradiça (a
  aresta y 22, z 25) e na chapa (y 13); o vidro encolheu para o vão (x −11 a 11, y 13 a 20). Tudo dentro de z ≤ 25 e y ≤ 22: o perfil
  manual do HATCH (`lab/tipos_java.py`), a ficha e a Pegada não mudaram. Os amassados a cortam como ao vidro (o `zonear` em y 18: embaixo
  sem zona, em cima no teto) e o teto pesado a apara no teto baixo, como às colunas da cabine (nada passa do teto afundado). O táxi hatch é o
  mesmo modelo. O hatch gerado de novo mudou o `.bbmodel` e os 7 PNG, mas a caixa de UV remontada só muda o lugar das faces no PNG: cada
  face antiga sai com os mesmos texels (a semente da pintura é o nome da peça e da face, `lab/amassados.py`, `pintar`); à vista,
  mudam só a moldura e o vidro traseiro menor (a revisão independente da junção 30, `wf_41b8eade-1a4`: as 4.890 faces com textura
  nas 7 camadas, 0 texel opaco diferente).
- **O hatch do teto cortado** (`lab/veiculos/_sem_teto.py`): a moldura sai junto com o vidro (o modelo e as texturas saíram iguais byte a
  byte) e a abertura é 0 (o META e o `TipoDeCarro`): a meia tampa, cuja dobradiça foi com o teto, não levanta; o porta-malas abre só pela
  tela (o sinal fica na ficha, sem desenho).
- **O teto pesado emperra a tampa do hatch** (PROPOSTA do agente): no afundado e no torto (as formas 2 a 4 do teto), a moldura e o vidro
  descem com o teto e a dobradiça fica no ar: aberta, a tampa ficaria de 1 a 3 px solta. Como a traseira pesada fecha o porta-malas
  (`Amassado.coerente`), o `TipoDeCarro.aberturaDaTampa(amassado)` dá 0 ao HATCH com o teto pesado, e a linha da abertura do `CarroRenderer`
  lê ele. Só o desenho: a ficha guarda a porta aberta 2 e nada do mundo muda. O caso é raro (o hatch de rodas com o teto pesado: a garagem
  desabada e o de baixo da pilha do lixão; o capotado e o deitado já não abrem a tampa).
- **O teste** `TampaPresaNaDobradicaTest` (o Carros): em todo tipo com o bit TAMPA e a abertura diferente de 0, em cada vidro e, nas zonas
  que o `porta_malas` tem, em toda combinação das formas que o tipo tem e que deixam a tampa aberta (a forma sem peça no `porta_malas`
  também: as peças da zona somem; a traseira até o grau 1; o resto pelo `aberturaDaTampa`), as peças sólidas (as 3 medidas ≥ 1 px) e visíveis (um texel opaco na pintura, na pintura 2 ou nos detalhes daquele
  vidro) encostam no eixo da dobradiça (≤ 0,05 px, a projeção dos cantos girados no plano do giro) e formam uma ilha só, presa nele (os eixos
  separadores, com a folga de 0,05 px); a tampa só de planos (a porta do contêiner) vale pela beira deles. A distância e o toque são os da
  tampa fechada: o giro é em volta do eixo. A TAMPA SOLTA CONHECIDA: a picape dupla com a traseira leve (as formas 1 e 5) fica 1 px solta (a
  tampa de pé desliza com a ponta batida, e o pivô fica na face de fora): fora da família da B5, vai ao integrador; o teste confere que
  continua de no máximo 1 px e pede para tirar a linha quando consertarem.

### Os veículos militares (M4A4, 15/10/2026)
O pedido do dono (08/10/2026, [[../design/01-capitulo-1-ambientacao]], "A ordem depois do M4A2"): "bases militares e os veículos
associados: jeeps, helicópteros, aviões militares e caminhões militares". O plano é `docs/design/estudos/expansao/militares.md` (a parte
dos veículos, 1.2); tudo aqui é proposta do agente. Cinco tipos no fim do enum (depois das peças dos aviões e, desde 16/10/2026, das
peças dos carros: a ordem dos de antes não muda) e a **Categoria.MILITAR** no fim das categorias: fora da rua (o `daRua` é por ordinal), então a Mistura nunca os sorteia e
nenhum aparece no trânsito comum. Só aparecem onde quem os põe (`Militares`) quiser: a base, o bloqueio e a queda militares das
etapas seguintes.

| tipo | medidas (m) | o que tem | acessórios (o lugar sorteia) | amassa |
|---|---|---|---|---|
| JIPE | 4,1 x 1,9; a borda a 1,06, o para-brisa a 1,6 | o capô reto com a grade de frisos, os para-lamas chatos, a caçamba aberta com as MEIAS-PORTAS (abrem), os bancos, o estepe na parede de trás, as rodas de terra (raio 6) | o para-brisa em pé ou dobrado no capô, o santo-antônio, a capota de lona (só com o para-brisa em pé), os galões, o número (nos lados, no para-choque ou no capô) | a frente e os lados (a traseira não: o estepe ficaria no ar) |
| CAMINHAO_MILITAR | 8,0 x 2,5 x 3,0 | a cabine avançada dos caminhões (`_caminhao.py`), o 6x6 de rodas simples, a carroceria de tropa (as guardas de aço, os dois bancos compridos, cinco arcos de tubo), a guarda de trás que cai | a lona inteira ou rasgada (sem as duas, os arcos), os espelhos, o quebra-sol, o número (nas guardas ou no para-choque) | como os caminhões (a frente reta, os lados, o teto leve) |
| BLINDADO | 7,0 x 2,6 x 2,2 (a torre a 2,7) | o casco de baixo entre as rodas e o de cima por cima delas, a frente em degraus com os faróis e as fendas de visão, as escotilhas, a RAMPA de trás (o porta_malas), seis rodas de raio 9 | a torre (o anel, a torre baixa, o cano da metralhadora pesada: nada atirando), a rede de camuflagem rasgada no teto ou as caixas de ferramenta, o número | só os lados |
| HELICOPTERO | 12,7 x 2,1 (o rotor de 14 m; o cubo a 3,6) | o nariz com o vidro grande do piloto, a cabine com as PORTAS DE CORRER (a ficha `corre`), a carenagem do motor, o mastro, os esquis de tubo | o rotor inteiro ou torto (sem os dois, arrancado), a cauda inteira (o cone, a deriva, o rotor de cauda) ou partida, o número (atrás da cabine ou no cone) | não (o estrago está nos acessórios) |
| CACA | 14,5 x 9,5 (a deriva a 5,4) | o nariz em degraus até o radar, as tomadas de ar, as asas enflechadas e os estabilizadores em fatias, a deriva, a tubeira; nenhuma arma | o trem de pouso (sem ele, de barriga), o canopi fechado ou aberto (sem os dois, a cabine aberta), o tanque subalar (só com o trem), o número (na deriva ou no nariz) | não |

- **O helicóptero e o caça têm a colisão nas CAIXAS explícitas** (`TipoDeCarro.deCaixas`, como as seções de avião: o perfil dos carros
  faria um bloco maciço da largura do rotor ou da asa), tiradas do modelo (`m.caixas`) pelo `lab/tipos_java.py` (a `ficha_aviao` com
  a saída `java_militar_de_caixas`), e cabem na **régua dos 10 m** (o `raio`: 141 e 142 px; o `ALCANCE` continua 11). Ao contrário
  da seção de avião, a origem fica **no chão** (os esquis e as rodas do trem em y = 0) e a Postura os **assenta** (o `aviao()`
  continua só a seção): o caça sem o trem desce de barriga, o helicóptero de lado deita na lateral da cabine. O rotor, os
  estabilizadores e o canopi aberto são só desenho (dá para passar debaixo das pás e da asa: a Pegada põe as células da asa na
  altura dela).
- **A pintura** (`Pinturas.militar`): as famílias de cor `Pinturas.MILITAR` (o verde-oliva, o areia, o cinza e o cinza-azulado das
  aeronaves), desbotadas pelo `tom`; a base (a semente dela) escolhe a família e a camuflagem, e 80% dos veículos dela seguem (os
  veículos da mesma base combinam). A **CAMUFLAGEM** é a pintura 2 em **variantes** (como a dos aviões: `<tipo>_pintura2_<k>.png`,
  o k nos bits 24 a 27 dos acessórios): k = 1 as manchas grandes, k = 2 as miúdas, k = 0 a lisa (sem a passada); cada variante tem
  as manchas claras (a cor 2) e as escuras (a cor 2 x 0,6, o terceiro tom), tiradas de um ruído no espaço do veículo
  (`lab/veiculos/_militar.py`, `camuflagem`: correm de uma face para a outra sem emenda), só onde a face é da pintura (a lona, o aço
  e o vidro ficam). Nada de insígnia, estrela nem palavra.
- **O NÚMERO PINTADO** (a única escrita que o dono deixou): um plano a 0,3 px da face, num acessório `numero_*` (dois ou três por
  tipo, cada um com os algarismos dele; no máximo um por veículo), pintado pelo decalque `numero` do `gera_carros.py` (algarismos
  de 3 x 5 px na maior escala que cabe, 7% lascados; o branco sujo ou o amarelo de estêncil). ⛑ 15/10/2026, medido na prévia com
  "47" sem lascas: a face de pé sai certa e a de cima sai girada 180 graus (o decalque desgira: `hv`).
- **As regras dos acessórios** (`Pinturas.coerenteMilitar`): um de cada par (o para-brisa em pé ou dobrado, a lona inteira ou
  rasgada, o rotor inteiro ou torto, a cauda inteira ou partida, o canopi fechado ou aberto, a rede ou as caixas), a capota só com o
  para-brisa em pé, o tanque só com o trem, o número do cone só com a cauda inteira, um número só.
- **A API** (`Militares`, para as etapas seguintes):
  - `Militares.montar(tipo, x, z, chao, rumo, grau, base, semente)`: o veículo pronto (conta pura; a mesma entrada dá o mesmo
    veículo), no chão plano `chao`; o `grau` 0 o PARADO (a ferrugem de serviço, os pneus murchos às vezes, o vidro trincado, 82% sem
    amassado), 1 o AVARIADO (sem as rodas em parte, a porta aberta ou faltando, os amassados da batida, o rotor torto, o canopi
    aberto ou sem, a lona rasgada) e 2 o DESTRUÍDO (sem rodas, os amassados pesados; os de terra virados em 35%, o helicóptero
    deitado de lado em 40% e sem o rotor, a cauda partida, o caça de barriga). O virado perde o do teto (`extrasDoTeto`). Sem fogo
    nem lava: o destruído é o desgaste, não a chama. O `montar(tipo, x, z, chao, rumo, semente)` sorteia o grau (60/30/10%);
  - `Militares.colocar(level, carro, x0, z0)`: as células do chunk de (x0, z0), pelo `Estacionar.colocar` (o pedaço só onde está
    livre; o bloco do meio com a ficha; a porta de correr pelo `Mecanismo.REPOUSO`): quem chama é o gancho `Estrada.DEPOIS` de cada
    chunk. Fora da geração (a vitrine), `colocarInteiro` (todos os chunks que o veículo toca: `chunks`);
  - `Militares.transporte(comprimento, x, z, chao, rumo, grau, base, semente)`: o AVIÃO DE TRANSPORTE, a família do turbo-hélice
    regional (`Intermunicipais.TURBOELICE`; o 1 curto, o 2 longo) montada pela `Montagem` e assentada nas três rodas pelo
    `PoseNosApoios`, com o acabamento do `Intermunicipais.acabamento` (o desgaste do grau 0 ou 1) e a pintura militar por cima (o
    corpo, a asa e a nacele numa cor só, sem a faixa da companhia: a variante 0). Devolve o `Transporte` (as seções, as ordens, o
    meio, as células de cada uma: `Montagem.donos`), com o `colocar(level, x0, z0)` de cada chunk e o `colocarInteiro`.
- **A textura:** 36,0 MB na placa de vídeo (os PNG medidos em 15/10/2026): o jipe 4,5, o caminhão 9,0, o blindado 9,0, o helicóptero
  4,5, o caça 9,0 (cada um com as duas variantes da camuflagem).
- **As prévias:** `python lab/previa_carros.py jipe --cor 56603A --cor2 3E3826 --camuflagem 1 --extras para_brisa,santo_antonio,capota --folha trem --hatch`
  (o `--camuflagem K` escolhe a variante da pintura 2 dos militares; 0, a lisa); e o mesmo com `caminhao_militar --extras lona,espelhos`,
  `blindado --extras torre,caixas`, `helicoptero --extras rotor,cauda` e `caca --extras trem,canopi`.
- **A vitrine:** `/dd militar vitrine [SEMENTE]` e `/dd militar ir N VISTA DIST ALT` ([[05-ferramentas-de-teste]]); o roteiro das
  fotos é o `mods/dev/roteiros/m4a4-militares.txt`.

### As peças soltas junto dos carros (JuntoDosCarros; 16/10/2026)
O pedido do dono (06/10/2026, [[props-junto-dos-veiculos]]): "na fase dos props: rodas, pneus e peças jogados perto, portas caídas".
O plano é a linha `C/JuntoDosCarros.java` de `docs/design/estudos/expansao/decoracao.md`: as peças são VEÍCULOS do mod (a categoria
PECA, como o truque solto e as peças dos aviões) e quem as põe é o `Estacionar`, lendo a ficha de cada carro. Tudo aqui é PROPOSTA do
agente (os modelos, as chances, as distâncias); a palavra final é a foto no jogo.

**Os tipos novos** (seis, `JuntoDosCarros.TIPOS`; os modelos em `lab/veiculos/peca_*.py` com a ajuda `_peca_carro.py`; a pintura deles
leva a FERRUGEM DOS CARROS, as manchas da lataria, e não a regra fina dos aviões; sem letra, sem logotipo):

| tipo | medidas (px) | o que é |
|---|---|---|
| PECA_RODA_DE_CARRO | 10 x 4 (de pé) | a roda de carro de 62 cm: o pneu cheio (rodas 0), o murcho (1) ou só o aro (2), com o disco pintado do `_peca.py`; sempre deitada (±90) desde 16/10/2026 (o modelo ainda serve de pé, rolagem 0) |
| PECA_PORTA_DE_CARRO | 16 x 20 x 2 | a porta caída de face para cima, na COR DO CARRO, com a moldura da janela vazia, a maçaneta, o friso e a ponta de trás torta |
| PECA_CAPO | 18 x 26 x 2 | o capô amassado na cor do carro, com o vinco atravessado e o canto torto |
| PECA_PARA_CHOQUE | 28 x 4 x 2 | o para-choque de plástico escuro dobrado no meio, as quinas viradas e os suportes de aço arrancados |
| PECA_MIUDEZAS | 16 x 16 x 1 | um quadrado de chão com lascas de vidro e, pelos acessórios, os CACOS (o vidro estourado), o RETROVISOR (deitado) e a CALOTA |
| PECA_PNEUS_EMPILHADOS | 10 x 11, de 8 a 20 de alto | de 2 a 5 pneus deitados sem o aro (o furo escuro), cada um meio fora do de baixo; o 3º, o 4º e o 5º são acessórios |

A roda grande do caminhão e do ônibus é a `PECA_RODA` dos aviões (o pneu de 1,13 m). Os seis entram no enum ANTES dos militares (a
ordem e os nomes dos de antes não mudam; a ficha guardada lê o tipo pelo nome; os militares andaram seis posições, e nada guarda o
ordinal deles).

**Onde ficam** (`JuntoDosCarros`; as chances são constantes no começo da classe):
- o carro SEM RODAS (rodas 2): em 75%, a roda largada (30% deles, duas, uma de cada lado), DEITADA no chão a até 1 bloco; o caminhão
  e o ônibus sem rodas, a roda grande em 50%. A roda solta sai cheia ou murcha. ⛑ 16/10/2026, a ressalva do dono ("vi uma roda de um
  carro perpendicular 90 graus em relação ao solo, o que foi bem estranho, já que num cenário real, elas estariam caídas"): a de pé
  encostada na lataria (35%) saiu; o dado dela continua sendo tirado (`RODA_DE_PE`), e a roda que já era deitada sai igual; a que era
  de pé deita no lugar da deitada, com o lado da rolagem pelo giro (o `JuntoDosCarrosTest.nenhumaRodaSoltaDePe`);
- o carro SEM UMA PORTA (portaFaltando): em 65%, a porta caída do lado dela (o virado de cabeça para baixo, do outro), na cor e na
  ferrugem dele;
- o BATIDO: o para-choque da ponta amassada (60% na pesada, 25% na leve; a frente antes da traseira), atravessado na ponta; o capô da
  frente pesada (35%), caído na frente; as MIUDEZAS: os cacos (o sem vidro batido ou virado, 50%; o trincado batido, 12%), o retrovisor
  do lado amassado (35%) e a calota do carro só com os aros (20%), juntos numa peça só, do lado;
- um PNEU SOLTO no ACOSTAMENTO da rodovia a cada 250 a 700 blocos (de um lado ou do outro, no meio do acostamento, deitado: desde
  16/10/2026 a metade de pé também deita; nunca no trecho destruído nem fora do pedaço de pé, como a Frota);
- as PILHAS DE PNEUS dos POSTOS: de 1 a 3 pilhas (de 2 a 5 pneus: 20, 35, 30 e 15%) e de 0 a 2 pneus soltos (deitados desde 16/10/2026),
  cada um numa célula a
  céu aberto (nada em cima até o alto do desenho: nunca debaixo da cobertura, da oficina nem da loja) com o chão do lote, encostada
  numa parede de 2 de altura, nos PNEUS ou nos TAMBORES do pátio (o Volume do posto). As pilhas de dentro da oficina são da
  decoração ([[14-a-decoracao]]).

**A conta** tem duas partes. Os CANDIDATOS (`doCarro`, `daRodovia`, `doPosto`, todos puros, cada peça com o sorteio dela: a semente do
carro, do trecho ou do posto misturada com o sal da peça) dão cada peça com os LUGARES dela, em ordem: o sorteado e os de reserva (o
outro lado do carro, mais perto, mais para a frente; a porta, sempre do lado dela). O `noChunk`, depois de todos os veículos do chunk
postos, escolhe de cada peça o primeiro lugar que serve:
- a sombra toda (o RETÂNGULO da peça no chão, com a folga de 0,08) dentro do chunk: o lugar que cai em dois chunks não serve em nenhum,
  e o que cai noutro chunk é decidido lá (a peça para aqui; as reservas depois dele também são de lá). Assim a peça sai uma vez só,
  gere-se primeiro o chunk que for;
- o CHÃO de um topo só em todas as colunas que a sombra toca (o `ChaoDoMundo` do Estacionar: o primeiro bloco de cima para baixo que
  não é ar, planta ou entulho, com a forma de colisão cheia no chão e a FACE DE CIMA inteira, desde a revisão de 16/10/2026: a escada, o caldeirão e o funil recusam; o de outro veículo recusa), de 1 abaixo a 0,5 acima do chão do
  carro: nada flutua nem entra no chão; o degrau, o meio-fio debaixo de uma parte, o barranco e a parede recusam;
- o bloco do meio (a coluna do meio com 3 ou mais das 16 retas da Pegada: a roda de pé, de 4 px, é empurrada de até 0,14 bloco pelo
  `comMeio`);
- todas as células livres (o ar, a planta, o entulho: o cone do bloqueio fica) e nenhum encosto, com a folga, no retângulo de um
  veículo da lista nem de outra peça já posta.

⚑ **Os carros não mudam**: as peças são acréscimo. Nenhum sorteio da Frota, das Vagas, da Mistura nem das Pinturas é tocado; a
impressão digital dos sorteios da rua (`MilitaresTest.osSorteiosDosCarrosDeHojeNaoMudam`) dá o mesmo número de antes, com as peças
de fora como os militares; o `JuntoDosCarrosTest` confere que a lista dos carros de cada trecho sai igual. No chunk sem nada, as peças
contam no "nada a pôr" do Estacionar; o filtro da queda na metrópole tira a peça que tem algum lugar (o sorteado ou um de reserva) que ela engole (desde a revisão de 16/10/2026; antes, só o primeiro). Os pneus do acostamento: o chunk só monta os lugares dos de perto (a caixa do `daRodovia`, com os mesmos sorteios; o `JuntoDosCarrosTest.aCaixaDoAcostamentoNaoMudaNenhumPneu` confere).

**As prévias:** `python lab/previa_carros.py peca_porta_de_carro --cor 8E3328 --ferrugem 2` (e `peca_roda_de_carro`, `peca_capo --cor
3F5C80`, `peca_para_choque`, `peca_miudezas --extras todos`, `peca_pneus_empilhados --extras todos`); a de cima, sem jogo, pelo
`PreviaDasPecasSoltasTest` (12 carros com as peças, o PNG em `DEVILSDEN_PREVIAS`). **No jogo:** `/dd pecas ir TIPO INDICE VISTA DIST
ALT` e `/dd pecas contar RAIO` ([[05-ferramentas-de-teste]]); o roteiro é o `mods/dev/roteiros/pecas-soltas.txt` (mundo NOVO).

### A atualização de variação: as peças reconhecíveis, as variações raras e o caminhão de lixo (17/10/2026, a frente 1V)
O pedido do dono (16/10/2026, [[../design/01-capitulo-1-ambientacao]], "A atualização de variação"): as peças "indistinguíveis — parecem
blocos pretos genéricos" (a porta caída, o carro cortado ao meio, o para-choque e o capô reconhecíveis; nas peças novas, motor, radiador e
engrenagens, "priorizar textura e reduzir o tamanho do objeto"), a roda do carro batido a 90 graus, o caminhão de lixo e as variações raras
("a moto com baú de entrega; a picape com moto na caçamba; a bagagem presa no teto; a carga espalhada no chão em volta do veículo; a
bicicleta atrelada na traseira ou em cima"), que devem "conversar com a variação de decoração/ambiente". O plano é o
`docs/design/estudos/variacao/plano.md`, §5.2 (o estudo, `estudo-veiculos.md`). Tudo aqui é PROPOSTA do agente (as chances, as formas, os
tamanhos); a palavra final é a foto no jogo (o roteiro `mods/dev/roteiros/variacao-veiculos.txt`, no mundo novo `teste_var_veiculos`).

**A roda.** A roda de AVIÃO (`PECA_RODA`, a mesma roda grande do caminhão e do ônibus sem rodas) e a PERNA do trem de pouso de um eixo, que
ficavam de pé em 35% e em 25% dos destroços (`CenasDosAvioes.pedido`), deitam para o lado que o dado de antes dava (o padrão da pergunta 3 do
plano: "deitada como a do carro; o trem de 4 rodas pode ficar de pé": a perna larga fica). Os dados são os mesmos; só a rolagem muda
([[13-os-avioes]]). A roda de carro já deitava desde 16/10/2026.

**As peças reconhecíveis** (contraste e altura antes de detalhe; os modelos em `lab/veiculos/peca_*.py`, a arte em `_peca_carro.py` e nos
materiais novos do `lab/gera_carros.py`: `banda`, `forro`, `esqueleto`, `lasca`, `grade_de_carro`, `colmeia` e o `tecido:RRGGBB`):

| tipo | medidas (px) | o que é (desde 17/10/2026) |
|---|---|---|
| PECA_PORTA_DE_CARRO | 16 x 19, 2 de chapa (a ponta torta a 3) | a chapa de 2 px: a face de fora pintada (a cor e a ferrugem do carro) com a maçaneta cromada e as duas dobradiças; a de dentro, o FORRO (o painel cinza-bege com o descanso de braço, a maçaneta de dentro, a manivela e o alto-falante); a moldura da janela vazia com as LASCAS do vidro presas na beira. Caída de cara no chão (o forro para cima) em 50% (`PORTA_DE_CARA`) |
| PECA_CAPO | 24 x 17, a crista a 5 | dobrado em TENDA: as duas águas pintadas (grupos girados em X) subindo até a crista atravessada; por baixo, o ESQUELETO de reforço (o primer com o X); o fecho na frente e as dobradiças atrás |
| PECA_FRENTE_DE_CARRO (nova) | 26 x 8 x 3 | a FRENTE ARRANCADA: a capa do para-choque NA COR DO CARRO, a faixa preta com a entrada de ar, a GRADE e os DOIS FARÓIS (um quebrado), as pontas dobradas; de costas (a cara para cima) ou de cara no chão em 40% (`FRENTE_DE_CARA`: as costas pretas com os três suportes de aço). Fica no lugar do para-choque da frente do batido PESADO (o leve e o de trás continuam o para-choque) |
| PECA_PARA_CHOQUE | 28 x 4 x 2 (as de antes) | o de trás e o da frente leve, com as duas LANTERNAS nas quinas; a barra é a pintura: na cor do carro em 60% (`PARA_CHOQUE_PINTADO`), ou o cinza do plástico de sol (`PLASTICO`, 0x6E6A64), nunca o preto do asfalto |
| PECA_MIUDEZAS | 12 x 12 (de 16 x 16) | menos lascas e maiores (1 a 1,5 px, com o pixel de brilho); o RETROVISOR com a capa na cor do carro e o espelho; a CALOTA cromada com os furos em volta |
| PECA_RODA_DE_CARRO, PECA_PNEUS_EMPILHADOS | as de antes | a ARTE COMUM DO PNEU (o plano §9.7): o flanco cinza de pó e sol (~(70,66,60)) com o anel do talão, a banda com os sulcos na diagonal, o ombro escuro (o vão entre os pneus da pilha), o pó por cima; nenhuma pseudo-letra; o aro claro com os 4 furos só na roda com aro, com o cubo cromado mais claro que ele (⛑ 17/10/2026, a revisão da 1V: o cubo escuro emendava com os furos de cima e de baixo, e o aro lia "Φ" na prévia de `--escala 10`) |
| PECA_MOTOR (nova) | 9 x 7 x 6 | o motor tirado: a MESMA ARTE do `MOTOR_NO_CAVALETE` da decoração (o bloco de ferro escuro, a tampa de válvulas, a correia com a polia cromada, o coletor, o cárter), sem o cavalete |
| PECA_RADIADOR (nova) | 14 x 10 x 2 | a COLMEIA de alumínio (as aletas claras com o vão escuro, umas amassadas e enferrujadas), as caixas de plástico preto, a tampa, os tocos das mangueiras |
| PECA_ENGRENAGENS (nova) | 7 x 6 x 2 | duas engrenagens deitadas (os DENTES desenhados na beira com as pontas claras, o furo do eixo) e o eixo de aço |

As peças novas entram no enum depois das de 16/10/2026 e antes do `JIPE` (a ficha guardada lê o tipo pelo nome); estão no
`JuntoDosCarros.TIPOS` (o `MilitaresTest` as deixa de fora da impressão digital, como as de antes). **Onde:** a frente arrancada no lugar
do para-choque da frente pesada; o RADIADOR do lado dela em 20% da batida na PAREDE (`RADIADOR`); as ENGRENAGENS junto do eixo de trás de 15%
dos caminhões sem rodas (o diferencial aberto, `ENGRENAGENS_DO_CAMINHAO`); o MOTOR (30% das oficinas) e as ENGRENAGENS (40%) no chão da
oficina mecânica, junto de um dos carros dela (`NaOficina.pecasNovas`). Os sorteios novos saem de um sorteio à parte (o sal
`JuntoDosCarros.SAL_DAS_PECAS_NOVAS`, 0xCA77_0045): os de antes de cada peça não andam (a prova no `RodoviasDeAntesTest`, abaixo).

**As variações raras** (`Variacoes`: o decorador, chamado no fim do `Estacionar.veiculosDoChunk` na Frota, na rotatória e nas vagas, depois
de elas saírem como antes; a frente dos prédios, a oficina, o presídio e os bloqueios não passam por ele). Conta pura pela semente do veículo
(o sal `Variacoes.SAL`, 0xCA77_0040): o mesmo veículo sai igual em qualquer chunk. Uma variação por veículo:

| variação (o rótulo) | tipos | a chance (fora / no engarrafamento) | a forma |
|---|---|---|---|
| bagagem_no_teto | HATCH, SEDA, VAN, PICAPE_DUPLA | 0,32% / 1,5% | o `teto_bagageiro` (os trilhos e as travessas de aço preto) com as malas (`teto_malas_a` na metade da frente, `teto_malas_b` na de trás) ou a lona (`teto_lona`) e as CINTAS de elástico numa cor viva: 5 combinações |
| bicicleta_em_cima | HATCH, SEDA, PICAPE_DUPLA | 0,225% / 0,675% (até 17/10/2026, 0,4% / 1,2%) | o suporte e a BICICLETA de pé ao comprido, de um lado do teto (`teto_bicicleta`, a vermelha; `teto_bicicleta_b`, a azul) |
| moto_na_cacamba | PICAPE | 1,6% (até 17/10/2026, 4%) | a MOTO de pé com as cintas (`cacamba_moto` e `cacamba_cintas`, 60%) ou tombada (`cacamba_moto_tombada`); a TAMPA ABERTA (a moto de 30 px não cabe nos 27 da caçamba: a roda de trás fica na tampa baixada) |
| bau_de_entrega | MOTO | 0,7% | o BAÚ DE ENTREGA (`entrega`): o cubo grande e LISO na cor 2, com a faixa refletiva cinza; sem marca nem palavra (a regra do projeto; o pedido dizia "estilo motoboy/iFood"); a moto perde o bauleto e fica com o banco fechado |
| carga_espalhada | o porta-malas aberto (6% dos 4% de porta-malas abertos); os caminhões aberto e baú VIRADOS com carga | — | a CARGA (abaixo) |

- O que fica PRESO (os acessórios) só no de rodas e na diagonal (|rolagem| abaixo de 75); de lado ou capotado, a mesma variação vira o que
  CAIU (a bicicleta ou a moto deitada do lado: `Variacoes.caidos`, posta pelo `JuntoDosCarros.noChunk` como as peças) e o que se ESPALHOU (as
  malas: a Carga). O teto amassado não leva carga em cima. O RÓTULO (`Variacoes.rotulo`: o medidor da onda 2) só conta a variação que
  APARECE (`Variacoes.aparece`: o preso, o caído ou a carga; ⛑ 17/10/2026, a revisão da 1V: o de rodas com o teto amassado sorteia a
  bagagem ou a bicicleta e fica sem nada em cima).
- **O bauleto** (o `bau` de hoje, 25% das motos, o mesmo sorteio): menor e arredondado (o padrão da pergunta 1 do plano); a ficha guarda o
  trecho de antes do perfil (a colisão não muda).
- **Os acessórios novos** têm a chance 0 na ficha, o nome depois dos de antes de cada tipo (o bit é a ordem alfabética: os de antes não andam;
  `TipoDeCarro.ACESSORIOS_DA_VARIACAO`) e NÃO gastam o sorteio da pintura (`TipoDeCarro.daVariacao`, no laço do `Pinturas.de`: a crítica do
  plano, ponto 3, porque o `NaIndustria.deServico` reusa o sorteio depois dele). A carga e a bicicleta e a moto embutidas são os MESMOS
  modelos dos tipos (o `lab/veiculos/_carga_no_carro.py`, `embutir`: os grupos com um prefixo, a pintura na cor fixa), cada uma numa cor fixa
  (o material `cor:` ou `tecido:`, na camada dos detalhes: a pintura 2 faria todo carro do tipo desenhar uma passada a mais). O perfil de cada
  um vem do próprio modelo (`m.perfil_extras`, o alto dos cubos não girados: a regra do `CarrosTest`). Os acessórios do teto estão no
  `extrasDoTeto` (o capotado os perde).

**A carga** (`Carga`: o contrato com a decoração, o plano §8.3). Por veículo com a variação (`Carga.doVeiculo`, conta pura, o sal
`Carga.SAL`, 0xCA77_0041): as PEÇAS (a MALA, o `BlocoMiudo` de hoje: deitada, de pé ou aberta em 40%, em 4 cores; o TAMBOR e o PALLET das
Ruínas), cada uma numa célula fora das colunas do veículo, no chão dele; e a MANCHA {x, z, raio, tipo, semente, as células ocupadas} que a
decoração enche (`Carga.manchasPerto`, ou `Carga.manchas` com a lista que ela já tem). O carro da bagagem de rodas: em 35% (`MALA_CAIDA`),
uma ou duas malas do lado; o virado, de 2 a 5 espalhadas em volta (a BAGAGEM). O porta-malas aberto: de 1 a 3 malas atrás (a BAGAGEM; a da
picape, a MUDANÇA). O caminhão aberto virado: os tambores ou os pallets; o baú virado: os pallets (a MERCADORIA). O caminhão de lixo de tampa
levantada: o LIXO atrás (só a mancha). O `Estacionar` põe as peças por último, no passo dos miúdos: só onde a célula está livre e o bloco de
baixo tem a face de cima firme (nada flutua).

**O caminhão de lixo** (`CAMINHAO_DE_LIXO`, MAQUINA: fora da Mistura e da rua; no fim do enum, depois do `CACA`). O modelo
(`lab/veiculos/caminhao_de_lixo.py`): o compactor de 15 m³ num caminhão toco, 136 x 40 x 52 px (8,5 x 2,5 x 3,25 m), a cabine avançada dos
caminhões, a CAIXA na cor 2 com as nervuras por fora, a faixa clara e o teto em dois degraus, a TAMPA de trás que levanta (o porta_malas)
com a boca de carga escura, a soleira com as faixas de alerta, os ESTRIBOS e as alças dos garis (todos no grupo da tampa, com o basculador e
os sacos da boca: sobem com ela; ⛑ 17/10/2026, a revisão da 1V: no grupo do caminhão, ficavam no ar atrás dele com a tampa levantada); os
acessórios `basculador`, `espelhos`, `giroflex` (âmbar, apagado), `quebra_sol` e `sacos` (na boca, só com a tampa abaixada); sem palavra nem brasão; amassa como os caminhões (a frente reta). A pintura
(`Pinturas.daColeta`): a caixa na COR DA COLETA DA CIDADE (pela semente dela: o branco, o laranja, o verde, o amarelo, o azul, o cinza; os de
uma cidade combinam), a cabine branca em 70%. **Onde** (`NaColeta`, conta pura guardada por cidade; o sal `NaColeta.SAL`, 0xCA77_0042): por
cidade, λ = metros de rua / 50 km (0,52 na metrópole de raio 460, crescendo com o raio ao quadrado; 0,10 na vila; até o conserto das
raras, 17/10/2026, 1 por 20 km: 1,3 e 0,25), no máximo 3, no MEIO-FIO
da rua da fachada de um prédio de COMÉRCIO (a loja, a farmácia, a conveniência, o mercado, o banco, a oficina, a feira), no meio da fachada
ou 6 e 12 blocos para um lado ou o outro, o caminhão inteiro longe das pontas do trecho (a margem do `Frota`: o cruzamento, a praça; ⛑
17/10/2026, a revisão da 1V: o passo para trás perto da esquina punha a traseira no cruzamento), sem encostar no mobiliário, nos carros da
rua, no veículo da frente do prédio nem no dos VIZINHOS (`NaColeta.daFrenteDosVizinhos`, as fachadas a até 48 blocos; ⛑ a revisão da 1V: só o
do próprio prédio era conferido, e o mundo 11 tinha um caminhão dentro do carro da frente do vizinho), noutro caminhão nem num ponto de coleta. As cenas: a tampa fechada 50% (15% com os sacos na boca), levantada 35% (a boca sobe vazia; os sacos caídos atrás são a
mancha do LIXO, que a decoração enche), batido (a frente na parede) ou virado de lado 15%. Os caminhões entram nos veículos de antes do chunk (passam pelos filtros) e têm as peças (a roda grande do sem rodas: o
`JuntoDosCarros.temPecas` o inclui). O `NoAterroSanitario` (1 a 3 no aterro) entrou na decoração parte 3 (a frente 1C, 18/10/2026: "A decoração parte 3", abaixo);
e o caminhão "junto de uma caçamba" do `PontosDeColeta` (o plano §5.2 D), feito na costura da integração da onda 1 (17/10/2026): os prédios de
comércio com uma caçamba a até 12 do meio da fachada (`NaColeta.JUNTO`) vêm primeiro, na mesma ordem sorteada; medido no mundo 11, 167 dos
215 caminhões com uma caçamba a até 16 (o `NaColetaTest` guarda a maioria).

**O filtro da coleta** (a crítica do plano, ponto 8): no `Estacionar.veiculosDoChunk`, junto do filtro da queda, todo veículo de antes cuja
pegada encosta (uma coluna) numa lixeira ou numa caçamba do `PontosDeColeta.perto` das Ruínas (a caçamba ocupa a coluna dela e a do lado para
onde olha: `NaColeta.colunas`) sai; as peças perdem os lugares que caem numa coluna da coleta, e a carga também. O `Frota.daEstrada` não muda
(o `RodoviasDeAntesTest` e o `FrotaSemAQuedaTest` leem ele). Até a frente do lixo (1L) entrar, o `PontosDeColeta` não tem pontos e nada sai.

**As prévias:** `python lab/previa_carros.py hatch --cor 8E3328 --extras teto_bagageiro,teto_malas_a,teto_malas_b` (e `seda --extras
teto_bicicleta`, `picape --extras cacamba_moto,cacamba_cintas --aberta malas`, `picape --extras cacamba_moto_tombada --aberta malas`, `moto
--cor2 C0703A --extras entrega`, `caminhao_de_lixo --cor2 4C7A4A --extras espelhos,giroflex,sacos,basculador`, as peças com `--folha trem
--hatch`). **No jogo:** `/dd pecas ir frente|radiador|motor|engrenagens|roda_de_aviao ...` (a roda de avião: a dos destroços das quedas do
ermo, a partir de onde a câmera está), `/dd pecas ir variacao NOME INDICE VISTA DIST ALT` e `/dd pecas
ir coleta INDICE VISTA DIST ALT` ([[05-ferramentas-de-teste]]).

### A decoração parte 3: a moto da polícia, o patinete, o fora de estrada, o carro partido e o caminhão no aterro (18/10/2026, a frente 1C)
O pedido do dono (17 e 18/10/2026, [[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3" e "Sem restrições
inventadas"): a moto de patrulha, "a trail alta, com os batedores", o patinete, o caminhão fora de estrada da mineradora com o NÚMERO DA
FROTA pintado (a resposta 1: os números valem em qualquer lugar), as duas pendências da variação (o carro cortado ao meio e o caminhão de lixo
no aterro) e a carga da gôndola com a cara do MINÉRIO DE FERRO EMPOBRECIDO (a resposta 6). O plano é o `docs/design/estudos/decoracao3/plano-onda1.md`
§4.3. Tudo aqui é PROPOSTA do agente (as chances, as formas, os lugares); a palavra final é a foto no jogo (o roteiro
`mods/dev/roteiros/d3-veiculos.txt`, no mundo novo `teste_d3_1c`).

⚑ **Nada de antes muda.** Os tipos novos ficam no fim do enum (a moto, o patinete e o fora de estrada, MAQUINA: a Mistura nunca os sorteia)
ou antes do `JIPE` (as metades, PECA; a ficha guardada lê o tipo pelo nome). Cada lugar é um SORTEIO À PARTE (os sais `0xCA77_0043` e `0x0044`
da variação, `0x0050` a `0x0052` da parte 3) que entra no `Estacionar.veiculosDoChunk` DEPOIS dos veículos de antes, conferindo os deles:
a `Frota.daEstrada`, as peças da ficha, o `NaFrente`, o `NoBloqueio`, o `NoPresidio` e o `NaColeta` saem iguais (as três digitais do
`RodoviasDeAntesTest` e a `DIGITAL_DA_RUA` do `MilitaresTest` iguais, sem prova de filtro: nada delas é tocado). A regra do enum dos dois
testes ("depois do `CACA`, só os da variação e os da parte 3, nesta ordem") é a única mudança deles; as metades ficam fora da impressão
digital como as peças. A PROVA DO LIMITE é o `CarroPartidoTest.aParte3SoAcrescentaOsDelaETrocaOsPartidos`: chunk a chunk, o
`veiculosDoChunk` de hoje é o da regra de antes da parte 3 (`Estacionar.semAParte3`) menos os sedãs partidos e mais os veículos novos, e
cada veículo novo sai INTEIRO (todo chunk com uma célula dele o lista) e sem encostar em outro. As peças soltas (`JuntoDosCarros.noChunk`)
desviam dos veículos novos como de qualquer veículo: perto de um deles, uma peça de antes pode ir para o lugar de reserva dela.

| tipo | medidas (px) | o que é |
|---|---|---|
| MOTO_DA_POLICIA | 34 x 14 x 21 (a antena a 27) | a TRAIL: as rodas de raio 5,5, o garfo longo a 26 graus, o para-lama alto preso na mesa, o protetor de motor e o de cárter, o banco comprido; a farda da cidade (a cor 1 no tanque e nos para-lamas, a cor 2 nas tampas, nos alforjes e nos protetores de mão); os acessórios: o para-brisa, o giroflex (as lentes apagadas), a sirene, os dois ALFORJES (um de cada lado: o arrancado é o que falta), o bauleto, a antena e o CAVALETE central |
| PATINETE | 20 x 9 x 20 | o elétrico: o deck com a lixa e o COMPARTIMENTO DA BATERIA embaixo (o acessório "bateria": sem ele, a caixa vazia), a haste inclinada, o guidão com o visor apagado, as rodas de 8 polegadas, o descanso |
| CAMINHAO_FORA_DE_ESTRADA | 140 x 64 x 62 | o rígido de 40 t: o para-choque alto, o nariz do radiador, o DECK com o guarda-corpo e a escada, a cabine à esquerda, a CAÇAMBA (a cor 2) com as nervuras e a canopla por cima da cabine, as rodas de 1,9 m (a dupla atrás); a CARGA de rachão e o NÚMERO DA FROTA (os grupos `frota_d0` a `frota_d9` e `frota_u0` a `frota_u9`, os algarismos de 3 x 5 do `gera_carros.numero`, na ordem de quem lê de fora em cada lado e no para-choque); não amassa nesta onda |
| PECA_METADE_DIANTEIRA, PECA_METADE_TRASEIRA | 41 x 28 e 31 x 28 | o SEDÃ cortado na coluna do meio (z 5) pela função `lab/veiculos/_metade.py`: cada cubo aparado no corte (a face dele vira o interior escuro), o ASSOALHO RASGADO dobrado até o chão (a ponta cortada apoia nele) e as lascas da lataria; sem os acessórios do sedã nem as caixas de roda; centradas no z 0 |

**Os lugares:**
- **A moto da polícia** (`MotosDaPolicia`, o sal `0xCA77_0050`): na CALÇADA da fachada de 30% das delegacias (de 3 a 8 blocos do meio dela,
  de um lado ou do outro; a dupla dos batedores em 25%), na calçada junto de 35% dos BLOQUEIOS policiais (de 6 a 12 blocos, os dois lados da
  rua e do bloqueio; a dupla em 60%), no PÁTIO dos veículos de 15% dos PRESÍDIOS (o primeiro lugar que cabe no desenho: `Vagas.cabe`) e, 1 em
  ~150 motos da calçada, na CALÇADA da metrópole (nunca na vila). A pose em que ela para sozinha (as rolagens medidas no modelo com o
  `_duas_rodas.assentos`): no descanso -13,7 graus (50%), deitada -87,2 ou +80,5 (25%), em pé no cavalete (0 grau, com o acessório; 25%). O
  pneu no aro em 15%. A da calçada (a da delegacia e a do bloqueio também) passa pelo `NaCalcada.naCalcadaDaParte3`: as travas da calçada de
  antes e a coluna do meio (`JuntoDosCarros.comMeio`).
- **O patinete** (`NaCalcada.daParte3`, o sal `0xCA77_0051`): nas calçadas da metrópole, uma tentativa a cada 2.500 blocos de rua de cada lado,
  pelas mesmas travas e sem encostar em nenhum veículo; nunca na vila. Deitado (65%: -87,9 ou +81,6 graus) ou no descanso (-9,5). A cor da
  FROTA da cidade em 70% (uma por cidade: o verde-limão, o laranja, o vermelho, o azul-petróleo, o roxo, o preto; nenhuma letra nem nome
  de marca), a comum no particular; a bateria arrancada em 25%.
- **O caminhão fora de estrada** (`NaMineradora`, o sal `0xCA77_0052`): cada LUGAR do contrato `MineradorasDoMundo.lugaresDoCaminhao` (a mina é
  da 1M) vira o caminhão: a cor da frota da mina (`Pinturas.foraDeEstrada`, pela semente da mina: o amarelo de mineração em 70%, o branco, o
  laranja; a caçamba cinza em 30% das minas, o cinza médio em que o número preto se lê), o número da frota (`NaMineradora.numero`: a unidade sempre, a dezena a partir de 10), a
  carga no CARREGADO, deitado no TOMBADO; o SEM_PNEU e o NA_OFICINA ficam parados nesta onda (o pneu gigante e os cavaletes pedem a base 9).
- **O carro partido** (`CarroPartido`, o sal `0xCA77_0044`): o SEDÃ da Frota de uma RODOVIA, de rodas, sozinho, com a frente batida pesada (a
  parede, uma quina, a parede torta), em 25% deles; no `Estacionar.veiculosDoChunk` ele sai e entram as METADES: a dianteira no lugar da
  frente dele (girada até 5 graus), a traseira arrancada de 0,6 a 1,6 bloco para trás (mais, até não dividir coluna com a dianteira) e girada
  de 12 a 40 graus; na cor, na ferrugem e nas rodas dele, o vidro estourado, assentadas na pista. A Frota não muda; as peças soltas do carro
  saem com ele.
- **O caminhão de lixo no aterro** (`NoAterroSanitario`, o sal `0xCA77_0043`): os lugares da planta do aterro
  (`PlantaDoAterroSanitario.lugaresDoCaminhao`): na PLATAFORMA da frente de trabalho, a tampa levantada em 60% (o despejo: a mancha do lixo
  atrás é da Carga), e o TOMBADO do aterro gasto, deitado de lado; o da RAMPA fica para a onda 3 (o corpo inclinado pede a base 9). Na cor da
  coleta da cidade dona do aterro (`Pinturas.daColeta`). Conta no medidor como o caminhão de lixo das ruas (os `veiculos_raros`); na fonte
  `integracao` ele é o `caminhao_no_aterro` (o ambiente dele: fora das contas da rua, o "fora da rua" de limite 0 e o "sem caçamba").
- **A gôndola**: o acessório "minerio" (a mesma chance de antes: minério 40%, sucata 15%, vazia 45%) pinta com o material `minerio_empobrecido`
  do `gera_carros.py`, com a paleta do bloco da 1M (o `minerio()` do `lab/gera_mineradora.py`, desde a costura da integração da onda 1,
  18/10/2026): o cinza da pedra comum com o grão, ~5% dos pixels mais escuros e ~2% de pintas de ferro de 1 a 2 px nas três cores do bloco
  (o ocre, a ferrugem e o bege); a geometria e a ficha não mudam. O rachão
  do fora de estrada é o material `rachao`.

**As prévias:** `python lab/previa_carros.py moto_da_policia --cor D8D6CE --cor2 2A3A5C --extras
para_brisa,giroflex,sirene,alforje_e,alforje_d,bauleto,antena`, `patinete --cor 7CA644 --extras bateria`, `caminhao_fora_de_estrada --cor C8A23A
--cor2 C8A23A --extras carga,frota_d4,frota_u7` (o "47" lido certo nos dois lados e no para-choque), `peca_metade_dianteira --cor 8E3328` e
`peca_metade_traseira`. **No jogo:** `/dd veiculos ir moto_da_policia|moto_na_delegacia|moto_no_bloqueio|moto_no_presidio|moto_na_calcada|
patinete|fora_de_estrada|metade|lixo_no_aterro|gondola INDICE VISTA DIST ALT` e `/dd veiculos contar RAIO` (`IrNosVeiculos`; a
`moto_da_policia` acha todas, e cada lugar também à parte, para o roteiro fotografar cada um; o "ir" procura a até 900 blocos na cidade, 1.500
a gôndola, 2.500 a mina, o aterro e o bloqueio, 4.000 o carro partido (desde o conserto da onda 1, 25/10/2026, e se não acha, 8.000 e 16.000:
na semente 20261003, o mais perto da metrópole das rodadas fica a 7.071; [[05-ferramentas-de-teste]], "O conserto da onda 1") e 6.000 a moto
da delegacia, a do presídio e a da calçada, as raras). Os caminhões da mina seguem o arranjo dela (desde 25/10/2026, [[20-a-mineradora]]):
o `NaMineradora` lê os lugares já no mundo.
**O medidor:** a fonte `veiculos3` (`variedade.fontes.Veiculos3`, no chunk do mestre): as famílias `moto_da_policia`, `patinete`,
`fora_de_estrada`, `carro_partido` (a metade da frente) e `caminhao_no_aterro`, o rótulo com a pose; os tipos novos são MAQUINA e PECA, e a
família `veiculo` do medidor (só os da rua e os militares) não os vê. **Ficam para depois** (o corte do plano-onda1): as pinturas de resgate e de trânsito da moto, o alforje aberto e o guidão
torto; a pilha de patinetes, o encostado (na parede, no poste) e o patinete no patamar do metrô (a base 10 é da 1R: o contrato
`PlantaDoMetro.chaoEm`); o fora de estrada sem pneu, na oficina e amassado; o carro encostado no hidrante (o contrato `Sinalizacao.hidrantesPerto`
da 1R, na costura da integração); o caminhão da rampa do aterro.

### A decoração parte 3, a frente 2B: o bloqueio rompido e a queda do helicóptero (30/10/2026)

O mínimo do Carros para as duas linhas "(+2C)" da 2B ([[16-as-bases-militares]]); os veículos novos da 2C ficam com ela. Tudo é proposta
do agente.

- **O bloqueio rompido** (o `NaBase`, que lê o `Bloqueio.rompido` e o `Veiculo.batido` das Ruínas; a lista o chama "pelo NoBloqueio", mas o
  bloqueio militar é do `NaBase`; o `NoBloqueio` é o da polícia): o primeiro carro civil da fila, o BATIDO, sai com a porta do motorista aberta
  (a `aberta` 0) e o amassado da frente somado ao dele (`Amassado.sortear(DE_FRENTE)` juntado pelo `Frota.juntar` e o `Amassado.coerente`), o
  sal próprio `SAL_DO_ROMPIDO`; o caminhão girado e a fila do outro lado vêm do desenho das Ruínas (o rumo e o lugar de cada veículo).
- **A queda do helicóptero** (`NaBase.daQueda`, chamada pelo `NaBase.perto` para cada `QuedasDeHelicoptero.Queda` da caixa; o sal
  `SAL_DA_QUEDA`): o helicóptero do `Militares.montar` no grau 2, sem o rotor (ou com o rotor torto), a cauda partida em 80%, a pintura da
  base, e o jeito pelos ângulos: o CAPOTADO de cabeça para baixo, o DE NARIZ inclinado para a frente (−28°, com um pouco de lado), o de lado
  e o com a rede deitados de lado (±90°).
- **As provas** (`DigitalDosMilitaresTest`): na regra de antes, as 4 digitais dos veículos militares (as bases e os bloqueios dos mundos 11 e
  22) saem exatas; com a frente, os veículos das bases iguais e só os dos rompidos mudam (11 e 13 bloqueios), o carro batido com o amassado
  da frente e a porta do motorista aberta, e o helicóptero de cada queda (2 no mundo 11) dentro da caixa dela; o `MilitaresSemSobreposicaoTest` (2.388
  veículos, nenhuma sobreposição) e o `RodoviasDeAntesTest` (a Frota igual) passam.

### A decoração parte 3, a frente 2C: os veículos dos públicos, as malas novas e o atendimento de solo (30/10/2026)
O pedido do dono (17/10/2026, [[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a lista executável
(`docs/design/estudos/decoracao3/lista.md`) pôs na 2C as 17 linhas do B dos veículos dos públicos: o camburão, o pátio de apreensão, o
desencarcerador, o carro do teto cortado, o caminhão na baia, o caça em manutenção, os pertences largados, a ambulância de caixa, o socorro
na marquise, o gerador de solo, o rebocador, a esteira de porão, o motor no berço, a mala rígida, a bolsa de viagem, o carrinho de bordo e a
cena do atendimento parado. Tudo aqui é PROPOSTA do agente (as chances, as formas, os lugares); a palavra final é a foto no jogo (o roteiro
`mods/dev/roteiros/d3-2c.txt`, no mundo novo `teste_d3_2c`).

⚑ **A chave é a `RegraDa2C`** (Carros): na regra de antes (o ThreadLocal das provas), na regra de antes da parte 3 (`Estacionar.semAParte3`)
e no mundo sem a parte 3 (`RegraDaParte3.antes`, das Ruínas), nada da 2C nasce e cada lista de antes sai exata. Com ela, cada coisa nova sai
de um SORTEIO À PARTE (os sais `0xCA77_0060` a `0x006B`) e entra DEPOIS dos veículos de antes (nenhum sorteio de antes anda); as trocas (o
camburão no lugar da viatura, a ambulância de caixa e a da marquise no lugar da ambulância, o carro do teto cortado no lugar do batido de
frente) só acontecem se o novo cabe sem encostar em ninguém, senão o de antes fica.

| tipo | medidas (px) | o que é |
|---|---|---|
| AMBULANCIA_DE_CAIXA | 100 x 36 x 46 (o giroflex a 49) | a cabine baixa de caminhão leve e o MÓDULO quadrado, mais largo e mais alto que ela; a faixa da cidade (a cor 2) embaixo e no alto, a cruz vermelha num quadrado branco nos lados e no teto; os acessórios: as duas folhas de trás (fechadas ou abertas), a porta de correr (fechada ou corrida), 3 armários de fora abertos, o giroflex, a maca (o socorro a tira); a do RESGATE dos bombeiros é o vermelho com a faixa branca (`Pinturas.ambulanciaDeCaixa`) |
| GERADOR_DE_SOLO | 42 x 29 x 22 | a caixa de chapa com as venezianas, o painel dos mostradores sem número, o carretel; as portas de inspeção fechadas ou ABERTAS com o miolo vazio; o cabo esticado até o nariz, enrolado ou cortado (o cobre levado) |
| REBOCADOR_DE_AVIOES | 108 x 45 x 18 (a cabine a 34) | o corpo chato de lastro, as 4 rodas encaixadas, a cabine baixa no canto; a BARRA DE REBOQUE amarela de 4,5 m engatada na frente ou atrás (a solta é a PECA_BARRA_DE_REBOQUE, 80 x 7); o giroflex âmbar |
| ESTEIRA_DE_PORAO | 120 x 32 (a cabine a 33) | o chassi, a cabine aberta do operador, a ESTEIRA na "lanca" do Mecanismo (a ponta sobe até a soleira do porão), a lona inteira ou rasgada, 1 a 3 malas paradas na subida |
| HATCH_SEM_TETO, SEDA_SEM_TETO | 58 e 68 x 28 | o hatch e o sedã cortados pela função `lab/veiculos/_sem_teto.py`: sem o teto, as colunas no toco de 2 px, sem as portas, o para-brisa dobrado no capô; amassa a frente como o carro (o resgate é o batido de frente). A meia tampa do hatch cortado não levanta (a abertura 0 desde 22/11/2026, a B5: a dobradiça foi com o teto) |
| PECA_TETO_DE_CARRO | 30 x 26 x 4 | o teto cortado com os tocos das colunas, na cor do carro; virado (a rolagem 180) em 60% |
| PECA_MOTOR_DE_AVIAO | 64 x 28 (até 34) | o berço amarelo de transporte; o TURBOFAN deitado, um cilindro em degraus de octógono (o lábio em anel com o fan e as pás no disco de dentro, a carcaça do fan, o núcleo com os anéis, o bocal e o cone de saída), com a carenagem (a nacele branca, o mesmo cilindro maior) ou a lona rasgada por cima; a TURBINA FINA do caça (o cilindro fino e comprido, a boca com o fan, a tubeira de pétalas); sem nenhum, o berço vazio. ⛑ 30/10/2026 (a revisão do integrador: "uma caixa, ou uma torradeira"): o cilindro |
| PECA_CANOPI, PECA_TANQUE_SUBALAR | 50 x 14, 52 x 13 | o canopi solto do caça nos calços de madeira (o vidro do sorteio); o tanque subalar no carrinho |

Os de antes que ganham acessórios (a chance 0 na ficha; o nome depois dos de antes; `TipoDeCarro.ACESSORIOS_DA_2C`, que o `Pinturas.de` e o
`Pinturas.militar` não sorteiam, `semSorteio`): a PICAPE_DUPLA com o XADREZ do camburão (a caixa gradeada na caçamba com a faixa da farda e a
estrela, a porta fechada ou pendurada, as frestas, o giroflex comprido, o farol de busca: `Pinturas.camburao`) e o CACA em manutenção (os
calços, os macacos tripé, a tubeira aberta, as vedações vermelhas com as fitas, a lona do canopi, a escada encostada). Os MIÚDOS novos
(`BlocoMiudo`, `lab/gera_miudos_2c.py`; `Miudos2C`; ⛑ 30/10/2026, a revisão do integrador: a mala com o casco duro, as quinas, as rodinhas,
a alça e o puxador telescópico; a bolsa mole com as alças em arco e a sacola no xadrez grande; o desencarcerador com o expansor de garras em
V, o cortador de lâminas curvas e a bomba na armação de tubo com as mangueiras, nas cores de equipamento de resgate): a mala de bordo, a mala
grande, a bolsa de viagem (com a sacola xadrez), o carrinho de
bordo, o desencarcerador e a bolsa de resgate (3 formas x 4 cores cada), postos por último no chunk como a mala de hoje.

**Os lugares:**
- **O camburão** (`Camburoes`): troca a viatura da frente da delegacia (30%), 1 em 4 viaturas dos bloqueios, 25% das do presídio e 10% dos
  pátios de apreensão; na pose da viatura, só se a pegada maior não encosta nos veículos do lugar, nos vizinhos (a Frota da rua, as motos da
  polícia) e cabe na rua ou no desenho (`Vagas.cabe`). Na rua, valem só as reservas NOVAS (o mobiliário, os bloqueios): as que a viatura de
  hoje no lugar dele não pega (⛑ 30/10/2026: a viatura do bloqueio fica dentro da reserva do próprio bloqueio, e a regra de "nenhuma reserva"
  nunca deixava trocar: no mundo da semente 20261003, as 19 viaturas de 10 bloqueios, nenhum camburão;
  [[../aprendizados/a-troca-no-lugar-confere-so-o-que-e-novo]]).
- **O pátio de apreensão** (`NoPatioDaDelegacia`): no pátio de trás da delegacia (a base 11), em 20% das delegacias da metrópole e 8% das da
  vila: só motos (6 a 14), motos e carros, o monte (algumas de rodas para o alto), a fileira certinha, o meio vazio (3 motos); a viatura velha
  sem rodas (10%), o camburão (10%), a moto da polícia (20%: o pátio de trás que a 1C deixou para a base 11), o carro do teto cortado (5%), a
  bicicleta jogada (40%); a moto sem roda só aqui.
- **O quartel** (`NoQuartel`): em 40% dos quartéis, cada baia da base 11 sorteia o CAMINHÃO dentro (40%; um por quartel; o bombeiro se a baia
  tem o fundo dele, senão a ambulância de caixa do resgate), a VAZIA COM A MANCHA (40%) e a VAZIA (20%): o contrato `NoQuartel.baias` com a
  decoração; e o CARRO DE TREINO em 30% dos pátios de trás (o cortado sem rodas em cima de 4 pilhas de pneus, o teto ao lado, uma porta, o
  desencarcerador em metade).
- **O resgate na rodovia** (`Resgates`): o hatch ou o sedã de rodas, sozinho, com a frente batida pesada (os mesmos do `CarroPartido`, nunca
  um que parte), em 6% deles, vira o do teto cortado com o teto jogado na frente dele, na faixa (⛑ 30/10/2026, a 4ª rodada de fotos: no acostamento, na altura da pista, ele sumia no chão), uma ou duas portas, o desencarcerador do lado, 3 a 5
  cones e, em metade, o caminhão de bombeiro ou a ambulância de caixa do resgate parado atrás.
- **O hospital** (`NoHospital`): a ambulância do `NaFrente` vai para debaixo da MARQUISE em 40% (ao comprido da fachada: de ré, a van de 5,5
  blocos não cabe nos 4 de fundo do lote), vira a de CAIXA em 35% (10% na vila) e tem o SOCORRO em 8% (a porta de trás aberta, a bolsa de
  resgate no chão, a mancha `SOCORRO`: o gancho da 2S).
- **O pátio do aeroporto, os hangares e os destroços** (`AtendimentoDeSolo`, `Destrocos2C`): [[12-os-aeroportos]].
- **As bases** (`NaBase2C`: o caça em manutenção, as peças do hangar do caça, os pertences no bloqueio): [[16-as-bases-militares]].

**No mundo:** o `Estacionar.veiculosDoChunk` soma os da cidade e da rodovia aos de antes (antes do filtro da queda e da coleta); o `construir`
põe os do pátio do aeroporto com o Mecanismo (a esteira), os motores dos hangares e, por último, os miúdos da 2C (`porMiudos2C`: a célula livre,
a face de cima firme embaixo, a até 2 do y da conta, a mais perto primeiro: ⛑ 30/10/2026, a 3ª rodada de fotos, os pertences de um bloqueio
na encosta tinham 3 das 9 malas no chão); o `NaBase` põe os da base e as malas dos pertences. A câmera: `/dd veiculos2c ir COISA INDICE VISTA DIST ALT` e
`/dd veiculos2c contar RAIO` ([[05-ferramentas-de-teste]]).

### A decoração parte 3, a frente 3C: a base 9, as máquinas da mina, a carroça, a bicicleta, o táxi, o vagão por dentro e o carro-forte (31/10/2026)
O pedido do dono (17/10/2026, [[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a lista executável
(`docs/design/estudos/decoracao3/lista.md`) pôs na 3C as 8 linhas do Carros da onda 3: a base 9 (o Mecanismo novo), a escavadeira e a pá
carregadeira da mina (⚑), a carroça de catador, a bicicleta nos estados novos, o táxi (com o ponto da 3R), o vagão do metrô por dentro e o
carro-forte; e os acréscimos +3C (os contratos da 3R e da 3O). Tudo aqui é PROPOSTA do agente (as chances, as formas, os lugares); a palavra
final é a foto no jogo (o roteiro `mods/dev/roteiros/d3-3c.txt`, no mundo novo `teste_d3_3c`).

⚑ **A chave é a `RegraDa3C`** (Carros): na regra de antes (o ThreadLocal das provas), na regra de antes da parte 3 (`Estacionar.semAParte3`) e
no mundo sem a parte 3 (`RegraDaParte3.antes`), nada da 3C nasce e cada lista de antes sai exata. Com ela, cada coisa nova sai de um SORTEIO À
PARTE (os sais `0xCA77_0070` a `0x0079`) e entra DEPOIS dos veículos de antes e dos da 2C, por um ponto só, o `Veiculos3C.noChunk` (no
`Estacionar.veiculosDoChunk`); as TROCAS NO LUGAR (o táxi, as bicicletas, o sem pneu, o caminhão que vira o carro-forte) mantêm o lugar, o
chão e a semente de antes. As provas de antes (o `CarroPartidoTest` da 1C) rodam também na regra de antes da 3C.

**A BASE 9** (`Mecanismo.Base9`; o julgamento-1, "O Mecanismo novo dos veículos"): a POSE PARADA das máquinas (nada se mexe), cada número numa
parte do modelo achada pelo nome, por cima da rotação do arquivo: o GIRO DA CASA (`casa`) e a ARTICULAÇÃO (`articulada`) em yRot, como o
truque; as três JUNTAS (`junta_lanca`, `junta_braco`, `junta_cacamba`, cada uma filha da de antes), a TORRE (`torre`, de 0 a 90: a perfuratriz
da 4C) e a CAÇAMBA BASCULADA (`basculante`) em xRot, como a lança de hoje; AS PEÇAS QUE FALTAM (`falta_0` a `falta_3`: o bit k esconde a parte).
A tag `base9` do CarroBlockEntity só existe quando há (as fichas de antes saem com a tag de antes); o `extra_<nome>__b9` é a parte do acessório
que sobe com a base 9 (os números da frota nos lados da caçamba basculada). O CORPO INTEIRO INCLINADO (o tombador da 4R, o caminhão de lixo
na rampa) é a inclinação do próprio Carro; a EXCEÇÃO DO RAIO (a escada da 4C) é o `TipoDeCarro.desenho` (a parte só de desenho passa dos 10 m;
a colisão e o ALCANCE não mudam). A conta pura das juntas (`NaMineradora3C.Escavadeira` e `.Pa`: os pivôs e a pose do arquivo, a cinemática e a
inversa de dois elos) é a mesma do CarroRenderer: o `Frente3CTest.aBase9DaContaEADoJogo` confere com o .bbmodel, na conta do ModelPart. O Mecanismo
de hoje (a lança de 0 a 45, o repouso) não muda. A prévia: `python lab/previa_carros.py TIPO --casa G --juntas L,B,C --articulacao A --torre T
--basculada B --faltas 0,1`. ⚑ A regra dos bits: nenhum acessório vai ao bit 24 ou acima (os bits da variante dos aviões: o
`AvioesBaseTest`): o vagão, que já tinha 20, ganhou só 4, e as variantes de dentro deles vêm das peças que faltam.

| tipo | medidas (px) | o que é |
|---|---|---|
| ESCAVADEIRA_HIDRAULICA | 74 x 56 x 48 (a lança, o braço e a caçamba: ~9 m, só desenho) | as ESTEIRAS (as sapatas com as garras: o material `esteira`), a CASA giratória (a cabine à esquerda da lança, o capô com a grade, o CONTRAPESO com o número da frota), a LANÇA, o BRAÇO e a CAÇAMBA com os dentes (no `falta_0`: sem a caçamba, os pinos), os cilindros; o acessório `lanca_partida` (os tocos dos cilindros arrancados) |
| PA_CARREGADEIRA | 100 x 48 x 56 (com a caçamba, 8,5 m) | o corpo de trás com a cabine no meio, o motor e o contrapeso (o número atrás); a FRENTE ARTICULADA com os dois BRAÇOS e a CAÇAMBA larga de lâmina reta (no `falta_1`), a carga de brita; a roda da frente esquerda no `falta_0` e o CALÇO (`pneu_calco`) |
| CAMINHAO_FORA_DE_ESTRADA (de antes) | 140 x 64 x 62 | a caçamba e a canopla no `basculante` (presa atrás); os algarismos dos lados no `extra_frota_*__b9`; o pneu da frente esquerda no `falta_0`; o acessório novo `pneu_calco` (os cubos de antes na mesma ordem: a pintura igual) |
| CARROCA_DE_CATADOR | 36 x 25 | a caixa de tábuas pintada à mão (a cor 1: o azul, o verde, o vermelho, num tom), os VARAIS com a pega, as duas RODAS DE CARRO (a arte comum do pneu); a caixa, os varais e a carga na `junta_lanca` (descansando nos varais); a carga: o BAG de ráfia com as PET e as latinhas na boca, o PAPELÃO em camadas, o SACO DE LATINHAS, a CADEIRA virada, a SUCATA, as GARRAFAS; o CAIXOTE da nivelada; a roda esquerda no `falta_0` |
| BICICLETA_DEPENADA | 28 x 10 (a bicicleta de hoje) | a de peças: as rodas, o selim e o guidão nos `falta_0` a `falta_3`; o CADEADO EM U, o CABO, a CORRENTE CAÍDA, a RODA EMPENADA em S, a CAIXA TÉRMICA de entrega (fechada ou aberta, a cor 2 com a faixa refletiva) |
| CARRO_FORTE | 106 x 42 x 52 | a cabine do caminhão baú, o BAÚ BLINDADO com os rebites, a FAIXA escura (a cor 2), as JANELINHAS grossas, as SETEIRAS, a PORTA PESADA de trás (no `falta_0`: o arrombado); os FUROS DE BALA, a LATERAL RASGADA, o QUEIMADO estático, os MALOTES; não amassa; sem logo nem letra |
| PECA_PORTA_DO_CARRO_FORTE | 34 x 36 x 3 | a porta arrancada deitada, com a fuligem e a borda torta |

Os de antes que ganham acessórios (a chance 0 na ficha, o nome depois dos de antes, `TipoDeCarro.ACESSORIOS_DA_3C`, fora do sorteio da pintura):
o HATCH e o SEDÃ (o luminoso do táxi `xadrez_luminoso`, a caixinha com a faixa xadrez, sem palavra; a faixa xadrez na lataria de trás
`xadrez_portas`), a MOTO (o colete do mototáxi `mototaxi` e o número nas costas `mototaxi_n0` a `n9`) e o VAGAO_DO_METRO (`vagao_mapa`,
`vagao_anuncios`, `vagao_alcas`, `vagao_lixo`). Os MIÚDOS novos (`lab/gera_miudos_3c.py`; `Miudos2C.Coisa`): as CÉDULAS (⚑ a NOTA DE DINHEIRO,
`nota_de_dinheiro()`: uma arte só, sem letra nem número de série, nas 4 cores das notas; o desenho compartilhado da lista §4, que a 3D usa nas
`cedulas_espalhadas`), o MALOTE, o LUMINOSO DE TÁXI caído e a PEÇA DE BICICLETA (a roda solta, a empenada, o selim).

**Os lugares:**
- **A mina** (`NaMineradora3C`; a mina é da 1M, a 3O pôs as peças dela; daqui só se lê a planta): a ESCAVADEIRA no pé da pilha de desmonte, no
  fundo da cava (76% das minas), no DESCANSO (a caçamba de chapa no chão), CAVANDO (os dentes na pilha), SEM A CAÇAMBA (os pinos à vista; a
  caçamba solta é da 4R) ou com a LANÇA PARTIDA (deitada até o chão); a segunda, CARREGANDO o caminhão do fundo da cava (a casa girada para ele,
  a caçamba no alto sobre a dele). A PÁ CARREGADEIRA na frente de uma pilha de brita do pátio (72%; a segunda em 45% das grandes): ENFIADA NA
  PILHA COMIDA, NO CHÃO (cheia em 25%), LEVANTADA, SEM A CAÇAMBA, SEM UMA RODA (o calço e o pneu gigante deitado ao lado); a junta virada em 60%.
  O FORA DE ESTRADA de antes: o PARADO com a caçamba BASCULADA (15%, de 35 a 52 graus) e o SEM PNEU (o calço; o pneu gigante da 3O deitado ao
  lado, o contrato `BlocosDaMineradora.PNEU_GIGANTE`). A REGRA DO CHÃO DA OBRA (a da 3O): cada coluna da pegada (e o círculo do giro da casa) do
  chão pedido (a CAVA ou o pátio), com o topo da planta no chão do veículo, sem obra, correia, cavalete, leira, matacão, mato, pilha nem outro
  veículo; a pose que fura o chão é recusada (o ponto mais baixo da lança, do braço e da caçamba acima do chão da coluna dele, menos a caçamba
  que cava). Os números da frota, um por máquina, sem repetir os dos caminhões.
- **A calçada** (`Calcada3C`, pelo `NaCalcada.naCalcadaDaParte3` de hoje e o `NaCalcada.aoPoste` novo): a CARROÇA nas ruas da vila e da metrópole,
  junto de 30% das caçambas e solta (uma a cada ~4,5 km de calçada), DESCANSANDO nos varais, NIVELADA no caixote, TOMBADA (a mancha do lixo de
  verdade: `Carga.manchasPerto`, a decoração enche) ou SEM UMA RODA; a BICICLETA no POSTE DE LUZ inteiro (4,5% deles na metrópole, 3% na vila),
  com a roda da frente encostada nele: a PRESA (o cadeado em U ou o cabo; 70% depenadas, a frente no chão sem a roda; a roda e o selim que
  sobraram no chão do lado) e a ENCOSTADA (inteira).
- **As bicicletas de antes, trocadas no lugar** (`Veiculos3C.bicicletaTrocada`): 35% das presas do BICICLETÁRIO da vila viram a depenada (com a
  trava), 2% das soltas a DE ENTREGA (a caixa na garupa), 3,5% a EMPENADA.
- **O táxi** (`Taxis`): 2,5% dos hatches e dos sedãs de rodas da RUA DA METRÓPOLE viram táxi (a troca no lugar: a cor dos táxis da cidade num
  tom, o luminoso em 80%, a faixa em 65%; sem o luminoso, o caído no chão em metade); a FILA nos PONTOS DE TÁXI da 3R (`Rua3R.pontosDeTaxi`: vazio
  25%, um 35%, de 2 a 3 o resto; um com a porta aberta), pela pista de verdade (`Frota.naPista`); o MOTOTÁXI na praça da vila: as motos nas
  vagas, no descanso, com o colete e o número de 1 a 9.
- **O carro-forte** (`CarrosFortes`): na frente de 20% dos BANCOS (o meio-fio da fachada, como a viatura na delegacia), parado ou com a porta de
  trás aberta e os malotes; o ARROMBADO DA RODOVIA no lugar de 1 em 140 caminhões sozinhos de rodas da rodovia (λ medido ~0,1 por 10 km): a
  porta de trás arrancada (a peça solta deitada atrás: o `JuntoDosCarros`, no chão que o mundo tem), os furos, o queimado em 60%, a lateral
  rasgada em metade, as cédulas e os malotes no chão de topo inteiro atrás (`Resgates.chaoInteiro`: a pista sobe em meia laje), a viatura batida
  atrás em 40%, capotado em 15%.
- **O vagão por dentro** (`VagoesDoMetro3C`, no `construir`, depois do `VagoesDoMetro.perto`): a FAIXA DO MAPA (85%), os ANÚNCIOS (70%: uns
  inteiros, outros rasgados), as ALÇAS (60%, com os preferenciais na cor da linha; caídas em 15%), o LIXO (70%); no vagão contra o desabamento,
  o TRANCO (as alças caídas e o lixo jogados na ponta da frente).
- **Os acréscimos** (`Acrescimos3C`): os CARROS DA BARRICADA dos moradores (o papel `CARRO_DA_BARRICADA` da 3R: atravessados, capotados ou de
  lado), a PICAPE DA INTERDIÇÃO (`Rua3R.interdicoes`: a picape de comando vermelha com a porta aberta) e o CARRO BATIDO NA DEFENSA AMASSADA
  (`Defensas.amassadas`, em metade delas; o lado entra no sorteio, e a defensa amassada dos dois lados da ponte na mesma estação dá dois
  carros diferentes).

O TOM DA COR (`Veiculos3C.tom`: ±10 em cada canal, ~9 mil tons de cada cor): a carroça (as duas cores), as bicicletas (a do poste e as
trocadas), o táxi (a cor da cidade), as motos do mototáxi, o carro-forte, os carros da barricada e da defensa e o branco da picape da
interdição (o vermelho fica exato: a busca do `/dd` o reconhece por ele). Sem ele, o medidor da variedade (`VariedadeTest.aRepeticaoEm10Km`)
achava a ficha idêntica numa caminhada; a que ficou até o fim era o carro da defensa dos dois lados da ponte, com a mesma semente.

A câmera: `/dd veiculos3c ir COISA INDICE VISTA DIST ALT`, `/dd veiculos3c contar RAIO` e a vitrine `/dd veiculos3c vitrine`
([[05-ferramentas-de-teste]]).

### O conserto das respostas do dono: a traseira do carro-forte e o caminhão na baia (05/11/2026)
As respostas do dono de 01/11/2026 ao resumo das ondas 2 e 3 (`docs/design/estudos/decoracao3/LEIA.md`), as duas do Carros:

**A TRASEIRA "INVISÍVEL" DO CARRO-FORTE ARROMBADO** ("isso precisa ser corrigido"). O diagnóstico: o baú TINHA as faces de dentro (o material
"interior"), mas os FUROS e a FULIGEM de trás eram planos soltos no lugar da porta (`furos_tras`, `queimado_tras`), e o arrombado está SEMPRE
sem ela (a `falta_0`): os furos e a fuligem ficavam no ar, e pelo resto do plano, transparente, se via o vazio do baú. O conserto
(`lab/veiculos/carro_forte.py`; o material `cofre` e o decalque `rasgo` no `lab/gera_carros.py`):
- o DE DENTRO do baú é o `cofre` (a chapa de aço escura que não tinge com a cor do carro, com as juntas e os rebites; o piso de chapa xadrez):
  as paredes, o piso, o teto, a frente e o lado de dentro da porta;
- os SUPORTES DOS MALOTES: duas prateleiras de aço de cada lado, com a aba e três montantes do piso ao teto; os malotes também em cima delas
  (o acessório `malotes`: no banco com a porta aberta, em metade dos arrombados);
- o BATENTE fecha a fresta de 1 px ao lado da porta (por ela se via o de dentro com a porta fechada);
- NENHUM DECALQUE NO AR: a fuligem do queimado fica na moldura, no batente, na soleira e nos cantos de trás dos lados, por fora (0,7 px) e por
  dentro (0,3 px das chapas), e no teto em volta da boca; os furos de trás vão na PORTA ARRANCADA (a `PECA_PORTA_DO_CARRO_FORTE`, com os
  rebites, os furos e a fuligem na face de cima e o `cofre` na de baixo); o RASGO da lateral é um buraco opaco e escuro com a chapa rasgada em
  volta (0,3 px fora dos furos: nada de dois decalques no mesmo plano);
- o CAPOTADO não leva os malotes no baú (de cabeça para baixo, ficavam colados no piso, que vira o teto); os dele ficam no chão, com as
  cédulas (`CarrosFortes.cena`; o dado é tirado do mesmo jeito: as outras sortes do arrombado ficam as mesmas).
A ficha (`TipoDeCarro`) não muda (o perfil, os acessórios e as medidas iguais: `lab/tipos_java.py`). A prova é o
`Frente3CTest.nenhumDecalqueNoArNoCarroForte`: lê o .bbmodel e as texturas que o jogo lê e procura o plano de face em parte opaca e em parte
transparente sem a chapa opaca atrás a até 1 px, numa parte que aparece sempre junto com ele (a cadeia dos grupos); no modelo de antes, acha
o `furos_tras` (3.128 de 3.128 pontos) e o `queimado_tras` (4.408 de 5.600); no de agora, nenhum; e confere as 13 faces de dentro do baú e as
4 prateleiras. A mesma conta, nos outros veículos, procura o decalque preso só numa porta ou numa peça que falta (o defeito do carro-forte):
nenhum.

**O CAMINHÃO DE BOMBEIRO NA BAIA** ("pode subir para 15 a cada 25 cenas"; eram 5 de 25). A sonda: o caminhão só cabe nas baias fundas (o de
bombeiro pede 8,4 blocos de fundo, a ambulância de caixa 6,65), e a baia acaba no primeiro obstáculo (a escada, o poste de descida, a parede
do escritório, o entulho): das 142 baias do mundo 11, 21 cabem o bombeiro e 6 só a ambulância; só ~36% dos quartéis têm uma (22 de 61).
Nenhum sorteio dentro da cena passa de ~40%. O conserto (`NoQuartel.sortear`, a chave `RegraDasRespostas` das Ruínas): a cena vai a 68% dos
quartéis onde o caminhão cabe em alguma baia (`NA_BAIA_COM_LUGAR`) e a 26% dos outros (`NA_BAIA_SEM_LUGAR`): o total fica perto dos 40% de
antes; e a cena com lugar e sem o caminhão do sorteio o recebe na primeira baia onde cabe (a mancha ou a vazia dela some). O sorteio de antes
(o dado da cena, o treino, as sementes das baias) é tirado na mesma ordem: o carro de treino e os miúdos ficam os mesmos.

### A decoração parte 3, a frente 4C: a viatura carregada, os bombeiros, os militares novos, o aeroporto, a perfuratriz e a bicicleta infantil (06/11/2026)
O pedido do dono (17/10/2026, [[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a lista executável
(`docs/design/estudos/decoracao3/lista.md`) pôs na 4C, a onda 4 do Carros, as linhas do C (o terceiro grau) das áreas: a polícia (§3.1), os
bombeiros (§3.2), os militares (§3.3), o aeroporto (§3.5), a mineradora (§3.7) e a mobilidade (§3.10), e os cortes das frentes de antes. Esta é
a 1ª parte (as linhas que não dependem da 4R); a 2ª (a fita de pregos, o heliponto, a via do metrô, a garagem e o lixão) vem depois da 4R no
main. Tudo aqui é PROPOSTA do agente (as chances, as formas, os lugares); a palavra final é a foto no jogo (o roteiro
`mods/dev/roteiros/d3-4c.txt`, no mundo novo `teste_d3_4c`).

⚑ **A chave é a `RegraDa4C`** (Carros), o molde da `RegraDa3C`: na regra de antes (o ThreadLocal das provas), na regra de antes da parte 3
(`Estacionar.semAParte3`) e no mundo sem a parte 3 (`RegraDaParte3.antes`), nada da 4C nasce e cada lista de antes sai exata. Com ela, cada
coisa nova sai de um SORTEIO À PARTE (os sais `0xCA77_0080` a `0x0089`: ⛑ 06/11/2026, o julgamento achou a 1ª versão nos da 3C,
`0x0070` a `0x0079`, que a `NaMineradora3C`, a `Calcada3C`, os `CarrosFortes`, os `Taxis`, o `VagoesDoMetro3C` e os `Acrescimos3C` já usam: o
sorteio de um ficava preso ao do outro na mesma semente) e entra DEPOIS dos veículos de antes, dos da 2C e dos da 3C, por um ponto só, o
`Veiculos4C.noChunk` (no `Estacionar.veiculosDoChunk`), mais o `NaBase4C` (no `NaBase.perto`) e o `Aeroporto4C` (no `Estacionar.construir`,
o pátio); as TROCAS NO LUGAR (a viatura, o caminhão de bombeiro com as persianas, o do resgate que vira o auto-resgate, os militares
carregados, o helicóptero, a carreta de bagagem que vira a de contêiner) mantêm o lugar, o chão e a semente de antes.

**A BASE 9 GANHOU A EXTENSÃO** (`Mecanismo.Base9.extensao`, o 9º campo; o NBT só grava se diferente de zero: as fichas de antes saem com a tag
de antes): os lances `lance_1` a `lance_3` (cada um filho do de antes) correm em -z um terço dela cada; e as PEÇAS QUE FALTAM vão a 8
(`falta_0` a `falta_7`: as persianas). O CarroRenderer e o ModeloDoCarro leem as duas. A EXCEÇÃO DO RAIO (`TipoDeCarro.desenho`): a parte só
de desenho do auto-escada (560 px), do CCI (o canhão do teto: 112), do caminhão-tanque militar (a mangueira puxada: 140), do reboque (a
torre de luz de pé: 120) e da perfuratriz (a torre: 210) passa dos 10 m sem mudar a colisão nem o ALCANCE.

| tipo | medidas (px) | o que é |
|---|---|---|
| AUTO_ESCADA | 168 x 40 (a escada só desenho) | a cabine dupla do bombeiro (a chama nas portas, a faixa na cor 2), 3 eixos, o corpo de armários de persiana fechados, as caixas das sapatas; a MESA GIRATÓRIA (a casa) com as orelhas, a ESCADA de 4 lances de aço (o de baixo na `junta_lanca`; os três que correm, a extensão; o último na `junta_braco`: a torta) inteira na `falta_0`; o CESTO de nível (`junta_cacamba`, o acessório `cesto`), recolhido na frente da ponta do lance de baixo, por cima da cabine; as `sapatas_baixadas` (as vigas, as pernas, as patas no chão); o giroflex |
| AUTO_RESGATE | 145 x 40 | a cabine dos caminhões (`_caminhao.py`) no vermelho da cidade com a chama, o corpo de 4 compartimentos de cada lado com as PERSIANAS (a `falta_k`; o de dentro de alumínio, a prateleira, a caixa do rolo: `lab/veiculos/_persianas.py`) e a carga (`persianas_carga`: os rolos de lona, os cilindros do ar, as ferramentas, as caixas); o giroflex, o mastro de luz (`holofote`), os espelhos |
| PICAPE_DE_COMANDO | 80 x 30 | o desenho da picape dupla (sem o camburão, o teto e a capota), a chama nas portas da frente, a faixa na cor 2 (fora dos arcos das rodas); o `giroflex` e a `caixa` (o baú de alumínio, os rolos e o cone na caçamba) |
| CARRETA_DE_CONTEINER | 54 x 26 (a caixa da carreta de bagagem) | a mesa de roletes, os batentes amarelos, as rodinhas; o `conteiner` (o LD3 da PECA_CONTEINER com a cortina de lona) ou o `conteiner_aberto` (a cortina enrolada, as malas dentro), o `pallet` (a chapa, as caixas de papelão, a rede) |
| CCI_DO_AEROPORTO | 178 x 48 (o canhão só desenho) | o carro contra incêndio de 3 eixos de raio 9: a cabine larga do motorista no meio, o para-brisa de três vidros, as persianas fechadas, a faixa refletiva (fora dos arcos), a escada de trás; o CANHÃO DO TETO na casa (para a frente ou de lado), o do para-choque (`canhao_baixo`: sem ele, o arrancado) |
| CAMINHAO_TANQUE_MILITAR | 128 x 40 | a cabine e o chassi do caminhão militar (`caminhao_tanque_militar.base_6x6`), o TANQUE elíptico nos berços, o passadiço, as bocas de visita (as `tampas`, as `tampas_abertas`), a placa laranja com os números de risco, o armário da bomba, o carretel com a mangueira (a `mangueira_puxada` corre 3,5 blocos no chão: só desenho); a camuflagem |
| CAMINHAO_COM_SHELTER | 128 x 40 | o mesmo chassi com a plataforma e os 4 travadores; o `shelter` (a caixa de chapa 1 px acima da plataforma, nos cantos de aço; o de dentro claro), a `shelter_cruz` (a ambulância), as `shelter_macas`, o `shelter_mastro` (as comunicações: o mastro deitado e as antenas), os `shelter_racks`, a porta fechada, aberta ou no chão |
| PECA_SHELTER | 97 x 45 | o shelter apeado nos quatro macacos de canto (a `cruz`, o `mastro`) |
| REBOQUE_MILITAR | 67 x 41 (com a lança e os para-lamas) | o reboque de um eixo: o estrado, a lança em A, o pé de apoio, os para-lamas; os corpos: a `carga` (com a `carga_lona`), o `tanque`, o `gerador`, a `cozinha` de campanha, a `torre_de_luz` (deitada) e a `torre_de_luz_de_pe`, o painel de seta (`seta_e`, `seta_d`) |
| PECA_PA_DO_ROTOR | 112 x 25 | a pá solta: `inteira`, `torta`, `partida` (em duas) ou nos `cavaletes` |
| PERFURATRIZ | 120 x 43 (a torre só desenho) | as esteiras, o carro com a casa do compressor, a cabine e o corrimão, a escada de subir; a TORRE de treliça na base 9 (a casa e a torre: em pé, deitada a 90 com a extensão, torta), a cabeça rotativa, o carrossel (`hastes`), as `hastes_no_chao`, a `malha` de furos, o `numero` |
| BICICLETA_INFANTIL | 19 x 11 (aro 16, com as rodinhas) | o quadro baixo, as rodas pequenas, a `rodinha_e` e a `rodinha_d` (a única bicicleta que fica de pé sozinha), a `cestinha`; as 5 cores no tom |

Os de antes que ganham acessórios (a chance 0 na ficha, os nomes depois dos de antes, `TipoDeCarro.ACESSORIOS_DA_4C`, fora do sorteio da
pintura): a POLICIA (`viatura_antena`, `_torta`, `_partida`, `viatura_farol_frente` e `_lado`, `viatura_giroflex_torto` e `_pendurado`,
`viatura_microfone`, `viatura_colete_capo` e `_teto`), o BOMBEIRO (as persianas na base 9 e a `persianas_carga`), o CAMINHAO_TANQUE (o pipa:
`rega_barra`, `_torta`, `_caida`, `rega_canhao`, `_lado`, `rega_pivo`, `rega_mangueira`, `rega_po`; o auto-tanque: `socorro_chama_e` e `_d`,
`socorro_faixa_branca` e `_amarela`, `socorro_giroflex`, `socorro_carretel`), o HELICOPTERO (`socorro_cruz`, `socorro_macas`,
`socorro_guincho`, `travas_rotor`, `travas_capas`, `travas_escora`, `tropa_bancos`), o JIPE (`sapa_ferramentas`, `socorro_macas`,
`transmissao_antena`), o CAMINHAO_MILITAR (`tropa_mochilas`, `tropa_lona_enrolada`, `tropa_carga_caida`) e o BLINDADO (`tropa_escotilha`,
`tropa_interior`). Os MIÚDOS novos (`lab/gera_miudos_4c.py`; `Miudos2C.Coisa`): a CAIXA DE ISOPOR (fechada com a fita, aberta, quebrada; 4
cores), o CALÇO DE RODA (o par amarrado, o par solto, um só; a madeira, o amarelo, a borracha, o laranja), o ROLO DE MANGUEIRA e o CILINDRO
DE AR (o que cai da persiana aberta).

**Os lugares:**
- **A viatura** (`Viaturas4C`, a troca no lugar de toda viatura de rodas no chão: a frente da delegacia, os bloqueios, o pátio, o presídio):
  a ANTENA (55%: a reta, a torta, o toco), o FAROL DE BUSCA (30%: para a frente ou de lado), o GIROFLEX TORTO (10% dos que têm) ou PENDURADO
  pela beira direita (6%, nunca com a porta da direita aberta), o MICROFONE pendurado pelo fio (55% das de porta do motorista aberta), o
  COLETE no capô ou no teto (10%); com o teto amassado, nada do teto; com a frente amassada, nada no capô.
- **Os bombeiros** (`Bombeiros4C`): as PERSIANAS ABERTAS do caminhão de bombeiro e do auto-resgate (35% deles: uma 45%, de 2 a 4 de um lado
  35%, todas 20%; cheio 60%; do cheio, o que CAIU no chão do lado em 45%: o rolo, o cilindro, o cone); a FROTA nas BAIAS VAZIAS dos quartéis
  (55%: o auto-resgate, o auto-tanque, a picape de comando; o que não cabe vira a picape) e no meio-fio da fachada dos quartéis sem o
  caminhão de antes ali (30%); o AUTO-RESGATE no lugar do caminhão de bombeiro do RESGATE NA RODOVIA (50%, recuado o que ele é mais
  comprido); a pintura da cidade (`Pinturas.bombeiros`: o verde-limão de 10% das cidades). O AUTO-ESCADA no meio-fio da fachada de 25% dos
  quartéis da METRÓPOLE: recolhida (55%; as sapatas em 30%), erguida (20%), ERGUIDA ATÉ A JANELA (10%: a casa virada para a fachada, a lança
  e a extensão que levam o cesto a meio bloco de uma janela de um andar sorteado) e erguida e TORTA (15%).
- **As bases** (`NaBase4C`; [[16-as-bases-militares]]): as VIATURAS CARREGADAS (35% dos jipes, caminhões e blindados de rodas no chão), o
  HELICÓPTERO amarrado (30%), de resgate (20%) e escorado; a PÁ DO ROTOR junto do sem rotor (85%); o CAMINHÃO-TANQUE MILITAR (numa vaga vazia
  do pátio, ao lado dos tanques, na linha de voo com a mangueira até o caça), o do SHELTER (as comunicações nas antenas, a ambulância na
  barraca hospital, o apeado) e o REBOQUE (no pátio, engatado no jipe, no acampamento), cada um no chão livre do desenho (o piso sem obra).
- **O aeroporto** (`Aeroporto4C`; [[12-os-aeroportos]]): a CARRETA DE CONTÊINER no lugar da carreta de bagagem das filas (40% das do
  internacional, 15% das outras), o CCI na frente do quartel (70%) e perto do avião destruído (45%, atolado fora do pavimento), os CALÇOS na
  roda do nariz (40% dos aviões parados), a CAIXA DE ISOPOR junto da carreta aberta ou do pallet (50%).
- **A mina** (`NaMineradora4C`; [[20-a-mineradora]]): a PERFURATRIZ na bancada da cava (85% das minas; a segunda em metade das grandes), na
  regra do chão da obra da 3C; o CAMINHÃO-PIPA (70% das minas: o caminhão-tanque com os `rega_*`) no pátio, na estrada ou na pista.
- **A calçada** (`Calcada4C`, pelo `NaCalcada.naCalcadaDaParte3`): a BICICLETA INFANTIL nas ruas da VILA (uma a cada ~1.200 blocos de rua)
  e na frente de 35% das ESCOLAS (da vila e da metrópole): de pé nas rodinhas (55%), apoiada numa rodinha (20%) ou tombada sem a rodinha de
  baixo (25%); a cestinha em 30%. A praça da vila ficou de fora (o lote PRACA fica entre as rodovias que chegam no centro, sem calçada de rua).

A câmera: `/dd veiculos4c ir COISA INDICE VISTA DIST ALT`, `/dd veiculos4c contar RAIO` e a vitrine `/dd veiculos4c vitrine`
([[05-ferramentas-de-teste]]).

### A decoração parte 3, a frente 4C, a 2ª parte: os cortes das frentes de antes (10/11/2026)
O dono mandou para a onda 4 os cortes do Carros das frentes de antes (01/11/2026: "Deixe tudo para a onda 4"); a 2ª parte da 4C os fez um a
um, sob a chave `RegraDa4C2` (o molde da `RegraDa4C`: `ativa()` só com a 4C ativa e fora do `naRegraDeAntes`; as provas das frentes de antes
leem a regra de antes dela). Cada um num sorteio à parte, pela semente do lugar (os de antes não andam nem somem; a prova é o
`Frente4C2Test.aRegraDeAntesSaiExataEA2aParteSoMudaOsDela`), nos ganchos do `Estacionar` (o `Veiculos4C2.noChunk` e o `Pecas4C2.noChunk`
depois do `Veiculos4C.noChunk`; as peças soltas do `Pecas4C2.pecasSoltas` no `construir`; os do pátio do aeroporto depois do
`Aeroporto4C`). Tudo é PROPOSTA do agente (as chances, os lugares); a palavra final é a foto no jogo (os roteiros `d3-4c2_a` e `_b`):
- **A ambulância de caixa na rua** (o corte da 2C; a SA 40): a van AMBULANCIA da Frota da rua e da rodovia vira a AMBULANCIA_DE_CAIXA no
  lugar, pela semente dela, em 30% (`CAIXA_NA_RUA`), só se a de caixa (mais comprida) cabe sem encostar em ninguém do trecho nem no mobiliário.
- **A van com o armário aberto** (o corte da 2C; a SA 37): a van do socorro interrompido do hospital (a porta de trás aberta) ganha o
  acessório `van_armario_aberto` em 40% (`Pecas4C2.ARMARIO_ABERTO`). A "van sem maca" ficou de fora: a maca é cubo fixo do modelo da
  ambulância (tirá-la mudaria todas as vans).
- **Os tambores debaixo do carro de treino** (o corte da 2C): em 45% dos carros de treino do quartel (`TREINO_NOS_TAMBORES`), as 4 pilhas de
  pneus saem, entram 4 TAMBOR das Ruínas (o miúdo `Miudos2C.Coisa.TAMBOR`, 15 px) e o carro sobe para cima deles (`ALTURA_DO_TAMBOR`).
- **A porta do xadrez arrancada no chão** (o corte da 2C; a EM 2): o camburão com a porta de trás arrancada deixa a folha
  (PECA_PORTA_DO_XADREZ) deitada a 1 a 3 blocos atrás dele, pelo caminho das peças soltas (o `JuntoDosCarros`: o mundo escolhe o lugar).
- **A carreta, a mesa e a cadeira do atendimento de solo** (o corte da 2C; a AE 39): na cena largada (a cena do `AtendimentoDeSolo` só ANOTA a
  `Largada`: o referencial do avião, às pressas, uma semente), DEPOIS de todos (`AtendimentoDeSolo.extrasDa4C2`: o pátio da 2C, os da 4C da
  1ª parte, os aviões e os miúdos deles não mudam; nada em cima de um miúdo de antes): a CARRETA_DE_CONTEINER vazia tombada perto da porta do
  porão na largada às pressas, e a MESA_DOBRAVEL (de pé; tombada de lado em 1 de 4 das às pressas) com a CADEIRA_DE_PLASTICO virada para ela
  (tombada de costas em 1 de 3; branca ou verde) perto da asa esquerda. Os dois são miúdos novos do `Miudos2C` (os blocos das Ruínas, pela
  FACING e a FORMA deles; no FIM da enum: a decoração guarda o miúdo pelo ordinal).
- **O caminhão de lixo na rampa do aterro** (o corte da 1C e da 3C, que pedia a base 9): em 50% dos aterros (`NA_RAMPA`), o caminhão da
  PLATAFORMA (a mesma semente, a mesma pintura, a tampa fechada) vai para o lugar RAMPA que o aterro publica, assentado nas rodas pelo chão
  da rampa (`Frota.apoiarNasRodas`: o corpo inteiro inclinado). Ele MUDA de lugar em vez de somar um terceiro: a catraca do medidor (o
  caminhão de lixo, 0,55 por caminhada, medido 0,53) não deixa outro.
- **A moto da polícia de trânsito e a de resgate** (o corte da 1C): 25% das motos da polícia da calçada (`TRANSITO`) na pintura de trânsito
  (o branco e o limão, a mesma moto no lugar); e, em 20% dos quartéis (`RESGATE_NO_QUARTEL`), a moto de resgate na calçada da frente (o
  `MotosDaPolicia.naCalcada`), na cor dos bombeiros da cidade com o branco (`BRANCO_DO_RESGATE`), os decalques `socorro_chama` e
  `socorro_cruz` e os alforjes.
- **A pilha de patinetes** (o corte da 1C; a RU 14): a PECA_PILHA_DE_PATINETES (2 a 4 da frota da cidade, sem as baterias) na calçada da
  metrópole, onde saem os patinetes, rara (`Pecas4C2.PILHAS_POR_BLOCO`), sem encostar nos veículos da calçada.
- **O patinete no patamar do metrô** (o corte da 1C; a RU 14: "1 a 4 em 30% dos acessos"): o PATINETE de hoje no patamar de CIMA do acesso (a
  boca), pelo caminho das peças soltas; o de baixo, no pé da escada, saiu depois das rodadas (nenhum em 6 pontos do jogo: ali a 3I põe o
  lixo acumulado, que o Carros não vê).
- **O carro no hidrante** (o corte da 1C; o contrato `Sinalizacao.hidrantesPerto`): em 15% dos hidrantes tortos (`NO_HIDRANTE`; 25% dava 0,71
  por 10 km de rua, acima do teto da cena), a conta do batido no poste (o `NoPoste`, com o poste de mentira no lugar do hidrante e o sal
  dele): a frente amassada na forma do poste, de 45 a 70 graus da rua; nenhum na metrópole com a queda de avião (a queda mexe
  no mobiliário dela: o `QuedasNaMetropoleTest` do build inteiro achou 8 batidos num poste que não nasce).
- **A picape do saque do cobre** (o corte da 3C; a §3.7 da 3O): a PICAPE com o ROLO DE CABO na caçamba (`cacamba_rolo`, chance 0) no marco
  `picape_do_saque` que a 3O publica (o rombo da cerca), a porta do motorista aberta em 40%.
- **A viatura atrás do carro-forte arrombado** (o corte da 3C; "0 em 2" na amostra dela): a amostra larga deu 6 de 10 cenas não capotadas
  já com a viatura; a 2ª parte tenta de novo a 7,5 a 11 blocos atrás (`CarrosFortes.VIATURA_ATRAS`, 40%), sem encostar em ninguém.
- **A rede do caminhoneiro** (o corte da 3D): em 6% dos baús sozinhos e de rodas da rodovia (`REDE`), a rede armada debaixo da carroceria
  (o acessório `rede_de_dormir` do CAMINHAO_BAU, chance 0: o pano listrado e as cordas presas no chassi).
- **A bicicleta infantil na praça da vila** (o corte da 1ª parte; a RU 16: "20% das praças"): no lote PRACA da vila, num chão livre do
  desenho (o `Vagas.cabe`, com o coreto e os bancos), longe das motos do mototáxi.

Os acessórios novos (`TipoDeCarro.ACESSORIOS_DA_4C2`: `socorro_chama`, `socorro_cruz`, `cacamba_rolo`, `rede_de_dormir`, `van_armario_aberto`)
ficam fora do sorteio da pintura e DEPOIS dos de antes na ordem alfabética do tipo (os bits de antes não andam); o nome não pode repetir o de
outro tipo (o `rede` do BLINDADO, a rede de camuflagem, derrubou o 1º nome). Os tipos novos (PECA_PORTA_DO_XADREZ, PECA_PILHA_DE_PATINETES)
no fim do enum. A busca no jogo é o `Busca4C2` (as mesmas funções do mundo, as cidades célula a célula), pelo `/dd veiculos4c ir|perto|onde
COISA` ([[05-ferramentas-de-teste]]).

Na retomada (12/11/2026), mais quatro, cada um numa classe própria e no mesmo jeito (a RegraDa4C2, o sorteio à parte, a prova):
- **A bicicleta da frota na doca e os patinetes da zona** (o corte da 3C; a RU 15; `Compartilhados4C2`, o 1º leitor do contrato
  `Sinalizacao.estacoes(trecho)` da 2R): a BICICLETA com a cesta, na cor da frota da estação (a da faixa da trava e do totem), presa pela
  roda da frente na GARRA das travas inteiras (a garra fica do lado da rua do poste: a bicicleta na sarjeta, de frente para a calçada,
  perpendicular ao meio-fio); só onde o chão deixa (no mesmo nível, reta; com a trava meio bloco acima, a frente erguida; com a sapata de um
  bloco, a trava fica vazia); a DEPENADA (o tipo BICICLETA_DEPENADA: sem o selim, sem a roda de trás, sem os dois); os PATINETES da zona
  (de pé no descanso ou deitados, dentro dela e a 1 a 3 blocos das pontas) e a LARGADA (deitada na calçada, a 4 a 10 blocos da estação).
- **O fora de estrada na oficina da mina** (o corte da 1C; `OficinaDaMina4C2`): no lugar `NA_OFICINA` que a mina grande publica, em 55%,
  o caminhão de lá (a mesma semente, a pintura, o número, o chão) SEM OS PNEUS DE TRÁS (a falta_1 da base 9: a dupla de trás e as caixas de
  roda) e NOS CAVALETES (o acessório `tras_nos_cavaletes`: dois cavaletes sob o eixo, o cubo à mostra), com 1 ou 2 PNEU_GIGANTE da 3O de pé
  contra a parede de dentro. Os amassados ficam de fora: o tipo não amassa desde a 1C (ligar mudaria o tombado de antes).
- **O carrinho de bordo meio enterrado** (o corte da 2C; `CarrinhoEnterrado`): o carrinho dos destroços (`Destrocos2C`) que cai em AREIA
  (o bloco de baixo, lido na hora de pôr: a tag `minecraft:sand`, a areia queimada) vira, em 50%, o bloco novo
  `carrinho_de_bordo_enterrado` na mesma célula (de pé afundado, inclinado e afundado, ou tombado com a gavetinha e os copinhos; o montinho
  de areia queimada em volta; nada passa da célula). A conta não sabe o bioma: a frequência no mundo é a das fotos.
- **O ônibus articulado** (o pedido da 4C desde a 1ª parte; a RU 19; `Articulados`): DOIS TIPOS ligados como os vagões
  (`ONIBUS_ARTICULADO`, a caixa da frente, e `ONIBUS_ARTICULADO_TRAS`, a de trás com a SANFONA de borracha preta canelada no grupo `casa`
  da base 9, girada no meio do ângulo entre as caixas), cada caixa com a colisão no próprio rumo; quatro portas de duas folhas. No lugar de
  20% dos ônibus aptos da Frota das ruas e avenidas da metrópole (de rodas, fora da fila, alinhados, não escolares), só onde cabe (as duas
  caixas nas rodas, o pivô junto, na pista, sem encostar em ninguém dos chunks que ocupa, longe de outro articulado): reto ou dobrado (a
  ponta de trás para o meio da rua, 6 a 20 graus na avenida, 4 a 10 na rua). Cabe em ~9% dos aptos: 0,49 por 10 km de rua de metrópole.

Depois, mais dois cortes (13/11/2026):
- **O patinete encostado** (o corte da 1C; a RU 14; `PatinetesEncostados`): parte dos patinetes da calçada da metrópole que ficam junto do
  POSTE de luz ou da LIXEIRA da frente da casa vira, no lugar (a mesma semente), o patinete de pé sem o descanso, inclinado de lado de 6 a 10
  graus até a manopla encostar na coisa (o molde do `Bicicletarios`). O arco do bicicletário (só nas vilas, sem patinete) e a parede do
  prédio (o lote começa a 1 bloco da calçada) ficam de fora; nenhum na metrópole da queda de avião.
- **A mala rachada e o estojo de violão** (o corte da 2C; a AE 22 e 23; `MalasDa4C2`): as Coisas novas no FIM da enum do `Miudos2C`
  (`MALA_DE_BORDO_RACHADA`, `MALA_GRANDE_RACHADA`, `ESTOJO_DE_VIOLAO`; os blocos do `lab/gera_miudos_4c2.py`: a rachada de pé, deitada ou
  estourada; o estojo fechado, aberto vazio ou com o violão), por uma troca à parte das malas novas da 2C onde o Carros as põe (os destroços
  dos aviões e das quedas, a carga, a cena do atendimento, os pertences dos bloqueios): a rígida vira a rachada da mesma cor e jeito em 15%,
  a bolsa vira o estojo em 10%. O sorteio das malas de hoje não anda; o terminal da decoração (que empresta pelo `Miudos2C.mala`) não troca.

E as 5 linhas que dependiam da 4R (13/11/2026, depois da junção com o main da 4A, da 4R e da 4S; os contratos dela, a `RegraDa4R`: na regra
de antes da 4R o contrato vem vazio e a coisa some junto):
- **A fita de pregos** [EM 4] (`CarroNaFita`, pelo `Rua4R.fitasDePregos` e o `NoBloqueio`): todo carro da fila do bloqueio que passou as
  rodas da frente pela fita fica no lugar dele com os PNEUS NO ARO (o jeito de hoje põe as quatro rodas no aro: só a frente pediria mexer no
  desenho de todos os carros); e, nas fitas sem a fila do lado, em 35%, um carro novo com o eixo da frente no meio da fita.
- **A via do metrô** [RU 27] (`AutoDeLinhaDoMetro`, o tipo novo `AUTO_DE_LINHA_DO_METRO` no fim do enum, pelo `Metro4R.autoDeLinha`): o
  veículo de manutenção da via (a cabine amarela, a plataforma de carga com os trilhos e os dormentes, a bobina de cabo ou vazia, o guindaste
  dobrado, o giroflex), parado no túnel com as rodas de trem no topo dos trilhos, longe do terceiro trilho e dos vagões; os cones da via são
  parte do modelo (o bloco de cone não para no lastro) e os da passarela são blocos.
- **O heliponto completo** [SA 38] (`Helipontos4C2`, pelo `Obras4R.heliponto`): o HELICOPTERO de resgate (a cruz, as macas, o guincho em
  metade, o branco liso) pousado com os esquis no H da laje do hospital, de frente para o vento da biruta quando cabe; o rotor inteiro,
  amarrado (as cordas nas argolas da laje) ou torto; nada passa da beira nem atravessa a mureta, a biruta ou as luzes.
- **A garagem da casa** [CO 40] (`Garagens4C2`, pelo `Obras4R.garagem` e `garagemNoVolume`): o carro de passeio da frota da cidade que cabe
  no cômodo, de frente para o portão ou de ré, e a bicicleta encostada na parede (6 a 10 graus); na garagem DESABADA, o carro amassado de
  cima (o teto afundado ou torto, os vidros trincados), tomando as células do entulho em que fica. Contrato para a 4D: o `Garagens4C2.daCasa`
  com o `Pegada.celulas` dá as células que a tralha da garagem não pode tomar. A 4D (13/11/2026) usou a conta pura: o `sorteouCarro` (com o
  carro, nenhuma tralha: o carro enche a garagem de 3 de largo) e o `paredeDaBicicleta` (público desde ela), fora da faixa do carro.
- **O lixão da vila** [LA 14] e a **carroça sem roda** (o corte da 3C) (`LixaoDaVila4C2`, pelo `Lixao4R.lixao`): de 1 a 3 CARCAÇAS (o
  hatch, o sedã e a picape sem rodas, sem porta, sem vidro, a ferrugem 3, desbotadas; de rodas, capotada ou de lado; uma em cima da outra só
  apoiada nas duas beiras do teto afundado) e as peças soltas em volta; e a carroça de catador TOMBADA NO EIXO sem uma roda (a roda caída ao
  lado ou sumida), a pose tirada do `.bbmodel` (os três apoios no chão). Cada coisa tem o chunk dono e só entra lendo o chão do mundo (o
  terreno do lixão é o natural: as crateras, as árvores mortas, os espinhos de rocha), como as peças soltas.

Ficaram de fora (o relatório da 2ª parte diz o porquê de cada um): o triciclo de carga do comércio ambulante (falta o contrato entre a
decoração e o Carros), a van sem maca (a maca é cubo fixo do modelo), a empilhadeira do dominó e o vagão ao lado do abrigo (os dois da 3I:
falta uma conta pura nas Ruínas que os dois leiam); do articulado, o canivete, a sanfona rasgada, a caixa desengatada e o tombado (feitos
pela F6 da rota nova, 28/11/2026: a seção abaixo); os amassados do fora de estrada (o tipo não amassa desde a 1C).

### A frente F6 da rota nova: as variações do articulado e o ônibus de 3 partes (28/11/2026)

O C5 da decoração 3 (a lista aprovada, a linha `onibus_articulado`: "o canivete (as caixas a 20 a 60 graus, a avenida fechada); a sanfona
rasgada; a caixa de trás desengatada; tombado (só a de trás)") e o pedido 3.22 do dono ("ônibus de 3 partes (o articulado atual tem 2)").
O pedido está no `docs/design/estudos/rota-nova/plano.md` (a F6) e a lista da frente em `docs/design/estudos/rota-nova/lista-f6.md`. Os pesos e
as medidas são proposta do agente.

- **A regra** (`RegraDaF6`, no molde da `RegraDa4C2`): na regra de antes, o articulado sai como no main de antes (reto ou dobrado, a sanfona
  inteira). O valor de partida (`DE_PARTIDA`, false) só a rodada de fotos de ANTES troca, e desfaz (o `ValorDePartidaDasRegrasTest`, na
  decoração, confere); a `naRegraDeHoje` liga a F6 numa conta (a busca das variações).
- **Os 8,7% ficam** (a divergência da 4C2; o dono, 14/11/2026: "manter como estão"): as variações saem só entre os articulados que já
  cabem, por um sorteio à parte (`SAL_DA_VARIACAO`, `0xA1FA_7600`, pela chave do ônibus), e a que não cabe volta à pose de antes. O ônibus
  que vira articulado é o mesmo com e sem a F6.
- **As variações**, entre os que cabem: o canivete 14%, a sanfona rasgada 16%, a desengatada 10% e a tombada 8%; o resto fica reto ou
  dobrado.
  - O **CANIVETE**: o ângulo entre as caixas sorteado de 20 a 27 graus ATÉ O DONO DECIDIR (`CANIVETE_ATE`; a lista pede de 20 a 60, a pista
    deixa ~33, e a junta fecha bem só até ~27: a parede de fora da sanfona inteira sai do anel a 27,2 graus, as faixas da rasgada a 28,4; a
    reverificação de 28/11/2026) e tentado para baixo, de 5 em 5, até 20; as duas pontas para o meio da rua, o pivô do lado do ônibus, a
    caixa da frente com 30 a 70% do ângulo (e, se não couber, a parte justa, `FRACAO_JUSTA`, 45%) e a junta inteira (o pivô das duas junto);
    o V escorrega de lado até caber na pista (`desvioParaCaber`: o menor desvio). As 8 quinas de cada caixa na pista e, na avenida, fora do canteiro e do lado
    do ônibus (`naPistaToda`); as rodas no asfalto (as da frente pelo assento; as duas de trás, uma a uma, pela folga de cada até 0,2 em
    valor absoluto, `rodasDeTrasNoChao`: a de trás é pendurada no pivô pelo meio do eixo, e girada em relação à rua pisa com cada roda numa
    estação; o degrau de meio bloco entre elas, na rua em rampa, recusa o ângulo, o motivo `canivete/rodas_de_tras`; a revisão de
    28/11/2026) e a LATARIA dela fora do degrau (até os 3 px que não se veem, a conta do apoiarNasRodas, `Frota.latariaNoDegrau`, o motivo
    `canivete/lataria`: com o degrau de cima logo atrás do eixo, o balanço de trás entrava nele até 7,7 px; a reverificação); nada do
    mobiliário, a queda e a coleta (as contas do articulado de antes, na `Lugar`). A
    COLISÃO DA FROTA (o plano: "o canivete que fecha a avenida não pode pôr outro carro dentro dele"): o carro solto da Frota que ficaria
    dentro dele sai com ele (`Corrente.tirados`, o `noChunk` o tira da lista do chunk; a margem do `perto` cobre o chunk dele); o veículo que
    outra conta pôs ou trocou (o carro decorado, a viatura da 4C, o carro da frente do prédio, o carro da fita, a ambulância de caixa, o trem,
    a coleta) o recusa (`soltoDaFrota`). A pista decide o ângulo: o V cabe até ~37 graus na rua (5 blocos de pista) e
    até ~22 na pista da avenida (4, entre o canteiro e o meio-fio). A sanfona rasgada em 65% deles (o limite dela é o `GIRO_MAXIMO`, 20), e
    sempre que a de trás fica com outra arfagem que a da frente (pendurada no degrau: a inteira só gira no giro e abria no alto da ponta da
    frente, `ARFAGEM_DA_INTEIRA`).
    As quinas de dentro das caixas (o pivô a 4 px da ponta, 40 px de largura) se encostam a 22,6 graus e entram uma na outra acima disso
    (~3,5 px a 32,9 graus): a batida. Na cunha delas os dois tetos ficariam no mesmo plano na rua plana (até ~12 px² a 33 graus, visível só
    de cima): ali a caixa da FRENTE sobe 1/8 de px (`SEPARACAO_DOS_TETOS`, acima de `QUINAS_SE_CRUZAM`), só se as células dela ficam as
    mesmas (nenhum bloco do mundo muda); com 1/8 de px, nenhuma face de cima ou de baixo das duas, a casa inclusa, fica no plano da outra.
    A descida de 1/4 de px da de trás (o a1742a83) saiu: ela punha o bloco do meio na laje do asfalto e a chapa do anel giratório no plano
    do piso da frente. Acima de ~28 graus, do lado de fora, as faixas da rasgada deixariam de encostar nas caixas: acima de 27 graus as duas
    tiras ficam (`TIRAS_PRESAS`, uma guarda para quando o dono decidir o ângulo).
  - A **SANFONA RASGADA**: na pose de antes, a inteira some (o bit 0 das peças que faltam da base 9: o grupo `falta_0`, filho da `casa`) e
    entram os restos (o acessório novo `sanfona_rasgada` das caixas de trás e do meio: o grupo `extra_sanfona_rasgada__b9`, filho da
    `casa`): as faixas de cima e de baixo das paredes, a frente do teto e 5 pedaços que podem faltar (os bits 1 a 5, cada um em 40%: a tira
    da frente da parede esquerda, a aba descolada da DIREITA aberta 22,5 graus para DENTRO, a tira do meio da direita, o pedaço de trás do teto
    e o toco de uma dobra no alto da direita; o toco por um sorteio à parte, `SAL_DO_TOCO`, `0xA1FA_7601`, para o das variações seguir o
    mesmo). A aba fica no lado de fora das dobras do mundo (o giro do mundo é positivo; na esquerda, ela atravessava a caixa de trás a
    partir de ~1 grau: 19% a 14 graus, 47% a 33) e abre para dentro (aberta para fora, ela passava do meio-fio até 0,37 bloco, sobre a
    calçada e o banco do ponto; a reverificação): pela conta S·R·S do modelo, 0% dela dentro das caixas de -1,2 a 60 graus (1% a -2, 10% a
    -14) e ela fica dentro da largura da caixa (x até ~19,1 px); ela falta com o giro abaixo de -1 grau e na tombada (`pedacosNaPose`, que a
    vitrine também usa). Os planos dela são de quarto de
    px, fora dos da inteira e dos das caixas.
  - A **DESENGATADA**: a junta quebrou; a de trás recua no rumo dela (de 0,6 a 2,5 blocos, e mais, de 0,25 em 0,25, até sair da da frente:
    `atras`) e gira até 12 graus em volta da ponta da frente; escorrega de lado até 1 bloco até caber na pista; o nariz no chão (`narizNoChao`: a arfagem que leva a soleira, 3 px acima do
    chão de rodas, até o chão, com as rodas de trás no lugar; até 2 px do chão debaixo dele, senão volta à pose de antes); a sanfona
    rasgada.
  - A **TOMBADA**: a de trás de lado (a rolagem de 90 graus; o lado sorteado e, se não couber, o outro), recuada até sair da da frente,
    girada até 15 graus e deslocada ~1,2 bloco para o lado da queda (`deLado`; e de volta, até caber na pista); a sanfona rasgada; a da
    frente de pé. NOS DEGRAUS como corpo rígido (`deLadoNosDegraus`; a reverificação de 28/11/2026: ela herdava a arfagem do ônibus e só
    descia até o ponto mais alto encostar, e na rua em rampa até 76% da face de baixo ficava a meio bloco do asfalto): a arfagem pelos dois
    apoios mais altos ao longo dela (a aresta do fecho de cima dos apoios que passa sobre o meio dela, até 10 graus: a tábua na escada, com
    a cunha de cada degrau), e depois o assento de todo carro virado; onde ela fica equilibrada numa quina (uma das pontas sobre um degrau
    mais baixo que o apoio mais perto dela), ela não sai ali (o motivo `tombada/ponta`) e tenta o recuo seguinte, e a que não cabe volta à
    pose de antes (os 8,7% ficam). O mobiliário confere as 8 quinas
    de cada caixa (`encostaNoCorpo`: na de lado, as 4 de baixo caem numa borda só). A desengatada e a tombada tiram os carros soltos da Frota
    como o canivete. O salão abre nela e na
    desengatada como nas outras (a zona TODAS; o clique volta ao modelo pela pose inteira).
- **A corrente** (`Articulados.Corrente`, o `Par` de antes: as caixas, a pose de cada uma, os giros, a cena, a chave e a variação) e a conta
  de 2 para N caixas (`montarCorrente`): cada caixa com o pivô da frente no pivô de trás da de antes, no chão plano e sem o assento (a
  vitrine; a 8.18b vai pedir o assento), a semente de cada uma pela chave da frente (a semente e o lugar). O de 2 caixas do mundo sai do
  `montar` de antes e das contas de cada variação. O `noChunk` põe a pose de cada caixa depois da 1ª.
- **A caixa do meio** (`ONIBUS_ARTICULADO_MEIO`, MAQUINA, no fim do enum; `lab/veiculos/onibus_articulado_meio.py`): a frente da caixa de
  trás (o anel, a sanfona na `casa`, o pivô da frente em -69, a porta logo depois do anel) e a traseira da da frente (o eixo de rodas
  duplas em +45, 20 px antes da ponta; o anel de trás; o pivô de trás em +69, a 4 px da ponta); 143 px de ficha. O de 3 partes tem 426 px
  (~26,6 m; os reais, de 24 a 28 m). O salão no loot, como as outras. No mundo, só na megalópole (a 8.18b); até lá, só na vitrine.
- **A margem do `perto`** (`MARGEM_DO_PERTO`) passou do alcance da rua + 12 para + 22 (29): o chunk tem de enxergar todo ônibus cuja
  variação põe uma caixa na lista dele ou tira dela um carro. A conta, por eixo, o pior caso parcela por parcela (a rua da metrópole segue
  os eixos; o `AlcanceDoEnumTest` a refaz com as constantes): a quina mais longe ao longo da rua, a da de trás solta recuada e girada, de
  lado com a arfagem dos degraus, ou pendurada no pivô, 13,26 blocos; de lado, a pista, 5,2; a coluna em comum, 1; e o carro tirado, do
  meio à quina mais longe em qualquer pose da Frota (o ônibus batido na diagonal, virado, capotado), 6,07: 20,33, e o alcance da rua dá
  27,33. Cobre só o de 2 partes: o de 3 partes com carro tirado (a 8.18b) pede
  a conta dele (~33 ou mais). Ela só decide quais ônibus o chunk confere.
- **A busca das variações pula a região dos vulcões** (`noVulcao`): a metrópole nasce fora dela (o `proibido` do `Povoados` é o centro),
  mas o corpo dela pode encostar, e o mundo não tem a rua ali (a 1ª rodada de fotos achou o canivete e a desengatada em (-15473, -6881) e
  (-15387, -7127), no chão vulcânico). A busca `onibus_articulado` de antes não muda.
- **A busca** (`/dd veiculos4c ir articulado_canivete`, `_rasgado`, `_desengatado`, `_tombado`; `Articulados.NA_BUSCA`): a variação
  sorteada com a F6 ligada, o alvo na caixa da frente de antes: a câmera vai ao mesmo lugar na rodada de ANTES e na de DEPOIS.
- **A vitrine dos articulados** (`/dd articulados vitrine` e `ver K VISTA DIST ALT`; a `VitrineDosArticulados` do devilsden_dev, pela
  `Articulados.vitrineMontada`): o de 2 e o de 3 partes montados, 14 itens no y 150, 60 blocos ao sul da vitrine da 4C (o reto, o
  dobrado, o canivete de 25 graus com a inteira e o de 27 com a rasgada, a rasgada reta e a dobrada de 14 graus, as duas com a aba à vista,
  a desengatada e a tombada; no de 3 partes, o reto, o dobrado, o canivete de 27 graus na 2ª junta, a 1ª junta rasgada, a de trás
  desengatada da do meio e a tombada). A pose é a do mundo: as peças da rasgada (`pedacosNaPose`) e a separação dos tetos acima de 22,6
  graus.
- **O save velho** (a regra 14 do plano, um efeito conhecido): a F6 vale em todo mundo. Num save da 0.2.x atualizado, um articulado com
  caixas num chunk gerado antes e noutro gerado depois sai errado na emenda. O veículo é desenhado inteiro pelo bloco mestre (o BlocoCarro);
  as outras células são `ParteDoCarro` invisíveis. Na emenda sai uma destas: a caixa INTEIRA duas vezes (a reta do chunk velho atravessada
  pela girada do novo), nenhuma caixa, ou uma só com paredes invisíveis onde estava a outra pose; o carro tirado aparece inteiro dentro do
  canivete (o mestre no chunk velho) ou some e deixa a colisão invisível (o mestre no novo). Fere o "nada atravessando". A rasgada não
  corta na emenda (só troca o modelo do mestre) e poderia valer nos saves velhos. Os outros cortes do fecho têm o mesmo efeito; quando a
  chave da rota nova existir (a 8.1a), o `RegraDaF6.ativa()` pode pedir a chave ligada (o integrador decide).
- **O teste do alcance** (`AlcanceDoEnumTest`, a regra 13 do plano da rota nova): o `ALCANCE_DA_RUA` em 7, o `ALCANCE` em 11, a `Mistura`
  sem estourar em nenhum tipo e os tipos do articulado fora das categorias da rua.

## Medido

### Na conta (CarrosTest, 16 testes, 06/10/2026)
- **Rodovias:** em 135 km, 1.150 veículos (8,5 por km), 393 em engarrafamentos e 23 capotados. Tipos:
  hatch 216, sedã 238, picape 114, van 78, picape dupla 122, polícia 13, ambulância 9, ônibus 46,
  caminhões 246 (baú 125, tanque 33, aberto 70, basculante 18), bombeiro 2, moto 59, bicicleta 7.
- **Ruas:** em 24 km, 368 veículos, 260 junto ao meio-fio.
- **Lotes:** em 240 lotes com vagas, 2.268 vagas e 478 veículos (21%); em 80 postos, 317 bombas e 111.
- **Amassados:** 22% dos veículos de estrada, 10% pesados; 8% nos lotes; nenhuma forma passa de 30%
  dos amassados, todo capotado tem o teto amassado. 49 pares engavetados em 80 rodovias, nenhum
  sobreposto. Com a frente reta (07/10/2026, 18 testes): 760 de 2.999 veículos de estrada amassados (25%),
  341 pesados (11%); dos 656 compridos da conta, 105 com a frente batida, 25 delas a do poste (os virados e
  os sem rodas). O lugar dos veículos é o da medida de 07/10/2026 de antes da frente reta: 1.125 nas
  rodovias (8,3 por km) e 54 pares encostados (os 1.150 e 49 de cima são de 06/10/2026; a diferença veio
  antes da frente reta).
- **Na subida:** os quatro cantos de baixo do batido de lado para a rua ficam a menos de 0,05 bloco do
  plano dela.
- **A metrópole de raio 460:** 394 veículos nas ruas, 86 pontos de ônibus, 11 ônibus parados no ponto;
  nenhum veículo em cima do mobiliário.
- **As cores:** em 100 mil, neutras 92,0%, vermelho e azul 6,4%, as outras 1,6%.
- **As bicicletas presas (BicicletariosTest, 07/10/2026):** nas 13 vilas do SinalizacaoTest e em mais
  150, 254 bicicletários, 197 sem bicicleta e 13 com duas: 70 bicicletas presas, todas a 0,02 bloco do cano,
  com o bloco do meio fora dos arcos e sem encostar em nenhum veículo; 24 no chão do pé do arco e 46 meio
  bloco abaixo dele, nenhuma acima (antes da revisão, a sonda dela achou 10 de 119 acima); as 245 soltas,
  deitadas.

### Na conta (a categoria AVIAO, 08/10/2026, M4A2a; a crítica do M4A2, 1)
- Os testes que valiam para todo tipo ficaram **só para as outras categorias**: no CarrosTest, o
  `oCarroOcupaOsBlocosDeleComACabineMaisAlta`, o `asMedidasBatemComOsModelosDoBlockbench` e o `asFormasDosAmassadosBatemComOModelo`
  (a seção de avião tem a origem no meio, as placas giradas, a meia escala e as formas pelo papel); no TrensTest, o
  `osAmassadosDeTremSaoOsDoEstudo` e o `oQueNaoTemVidroTemUmDetalheSo` (a seção de avião tem um PNG de detalhes só, com o vidro em
  dois grupos). O equivalente de cada um está no AvioesBaseTest ([[13-os-avioes]], "Medido").
- O `osDeAntesFicamNoLugarEOsNovosVemDepois` agora trava os 31 de antes, na ordem (os 15 e os 16 do M4A1), e depois deles só
  avião ou peça (a parte e2); o ALCANCE continua 11 e o da rua, 7.
- O `asFacesPintadasDePecasDiferentesNaoDividemOMesmoPlano` não conta a face com a textura nula (o jogo não a monta), trata o
  vidro inteiro e o trincado como dois acessórios (nunca aparecem juntos) e lê as variantes `<tipo>_pintura2_<k>.png`; a deriva,
  de poucas placas grandes, pede 8 faces pintadas (os outros, 50).

### Na conta (MilitaresTest, 15/10/2026, M4A4: os veículos militares)
- A categoria: os 5 tipos são os únicos MILITAR, no fim do enum, fora da rua (o peso 0 em todo lugar da Mistura; 2.001 sorteios de
  cada lugar sem nenhum militar); o `ALCANCE` continua 11 e o da rua, 7.
- ⛑ 16/10/2026 (a revisão do M4A4): os MUNDOS DE HOJE geram igual. O `osSorteiosDosCarrosDeHojeNaoMudam` tira uma impressão
  digital dos sorteios da rua (os nomes e a ordem dos tipos de antes, 5.000 sorteios da Mistura e do NoPoste em cada lugar, 20
  pinturas do `Pinturas.de` de cada tipo da rua em cada lugar) e compara com o número medido no código de ANTES dos militares (o
  commit 916a433, num teste temporário): deu o mesmo, -6243016872178202943. O `Pinturas.de` com um militar devolve a pintura
  militar (antes caía na cor de vagão do `daFerrovia`); nenhum sorteio de hoje passa por ali.
- O helicóptero e o caça: todo canto de cubo e de caixa dentro do raio da ficha (141 e 142 px, abaixo dos 160 da régua), toda
  caixa com 9 px ou mais em cada eixo, a largura e o comprimento da geometria normal iguais aos da ficha, o pé mais baixo em y = 0.
  Os de perfil (o jipe, o caminhão, o blindado): as medidas, as formas dos amassados e o bloco mais alto pelo CarrosTest (o
  `deCaixas` fica com o MilitaresTest); as faces pintadas que dividiam o mesmo plano, pelo TrensTest (os cinco).
- A pintura, em 3.000 sorteios de cada tipo (300 bases): as três variantes da camuflagem com 733 a 1.171 cada (a lisa ~36%, as
  manchas grandes ~38%, as miúdas ~25%); toda cor 1 a até 26 por canal de uma cor militar; nenhum par proibido junto, nenhum
  veículo com dois números. A mesma família de cor no jipe e no caminhão da mesma base: 173 de 200.
- O `montar`, em 240 de cada tipo (80 por grau, o rumo ao acaso): a mesma conta dá o mesmo veículo; todos com o bloco do meio, a
  célula mais baixa no bloco do chão e o ponto mais baixo das caixas a 0 do chão (nem afundado nem no ar), também o virado; só o
  destruído vira (dos 80 destruídos: o jipe 34, o caminhão 31, o blindado 20, o helicóptero deitado 29, sempre sem o rotor); os de terra amassados em 71 (o blindado, só nos lados) a 161 (o caminhão) de 240, o jipe 153; o caça nunca vira e fica sem o trem no destruído; o caça e o helicóptero não amassam.
- O transporte (o curto e o longo, 6 de cada): todas as seções do turbo-hélice, na mesma cor militar, sem a faixa (a variante 0),
  cada uma com a coluna do meio entre as células dela; as rodas no bloco do chão.

### Na conta (JuntoDosCarrosTest e PreviaDasPecasSoltasTest, 16/10/2026: as peças soltas)
- Nas 10 rodovias longas (32,4 km) e nas 538 ruas da metrópole sintética (o terreno do CarrosTest, o chão pelo `Frota.apoioDaRoda`),
  681 carros: 347 peças candidatas, 137 postas (39%): 66 rodas de carro, 7 rodas grandes, 7 portas, 11 capôs, 17 para-choques, 29
  miudezas; 23 pneus no acostamento (0,7 por km). Dos 95 carros sem rodas, 44 com a roda perto; dos 35 sem porta, 7 com ela no chão
  (a porta, de 1 x 1,25 bloco e fina, só cabe no chão de um topo só e de bloco inteiro: a rua da metrópole sintética tem o meio-fio e
  os degraus de meio bloco). ⛑ 16/10/2026 (toda roda deitada): 135 postas (64 rodas de carro, 7 grandes, 7 portas, 11 capôs, 18
  para-choques, 28 miudezas), 21 pneus no acostamento (0,6 por km), 44 dos 95 sem rodas com a roda perto; o `nenhumaRodaSoltaDePe`
  confere todos os lugares de todas as rodas (80 junto dos carros, 8 grandes; 68 no acostamento; 123 nos postos), nenhuma de pé.
  A prova de que o resto saiu igual (a revisão, 16/10/2026, o `RodoviasDeAntesTest`): no mundo 11 do `ComposicoesTest`, as 252
  rodovias perto das 115 metrópoles, a Frota inteira (5.046 carros), as peças soltas de cada carro (a roda só pelo sorteio dela: o
  lugar da que era de pé mudou de propósito) e os pneus do acostamento (sem o rumo e a rolagem; o `comMeio` empurra o x e o z de uns
  centésimos pela forma) saem iguais ao main de antes (f19eb59), trecho a trecho. Fica de fora, para o dono decidir: a roda do trem de
  pouso nos destroços dos aviões (`CenasDosAvioes`, a `PECA_RODA` de pé em 35%) não é roda de carro e não mudou ([[13-os-avioes]]). ⛑ 17/10/2026
  (a atualização de variação, a 1V; o padrão da pergunta 3 do plano): ela também deita (a seção abaixo).
- Toda peça posta: o bloco do meio, o topo de todas as colunas debaixo dela igual ao chão dela (nada flutua, nada enterrado), a célula
  mais baixa no chão, nenhuma célula nem encosto (a folga de 0,08) com os carros e as outras peças, num chunk só, uma vez só; a mesma
  conta dá as mesmas peças; a lista e o sorteio dos carros saem iguais.
- Num chão plano com paredes (6% das colunas, 1 bloco acima), buracos (3%) e células ocupadas (3%), 400 carros sem rodas, sem uma
  porta e batidos: 1.100 candidatas, 494 postas, nenhuma em cima de parede nem numa célula ocupada.
- Em 120 postos (o desenho do Arquiteto e os carros das bombas do Vagas): 118 com pilha, 226 pilhas (de 2 a 5 pneus: 48, 82, 68, 28)
  e 109 pneus soltos, todos no chão do lote, a céu aberto, encostados.
- Os seis tipos são PECA, fora da rua (o peso 0 em todo lugar da Mistura), antes dos militares, e todos têm o bloco do meio no meio de
  um bloco (a roda de pé, pelo `comMeio`). As medidas, o bloco mais alto e as faces pintadas, pelo CarrosTest e pelo TrensTest (todos
  os tipos; o `oCarroOcupaOsBlocosDeleComACabineMaisAlta` põe as peças pelo `comMeio`, e o das faces pede delas 20 faces pintadas, e
  não 50). ⛑ 16/10/2026: a roda de carro feita com o `_peca.roda` (o de raio 9 do avião) tinha, no raio 5, a beira de uma coluna do
  murcho no plano da do aro e da do cheio (o TrensTest achou 8 pares): a `_peca_carro.roda` escolhe outras frações das colunas e põe
  o murcho em quartos de pixel.
- ⛑ O custo (a revisão de 16/10/2026, `oCustoPorChunk`): em 784 chunks de uma metrópole do mundo 11 (o Rodovias de verdade), os
  candidatos e o `noChunk` no chão todo plano e livre (o pior caso) custam 0,23 ms por chunk (o pior, 1,1 ms), ao lado de 0,29 ms do
  `veiculosDoChunk`; o teste reprova acima de 2 ms. A caixa do `daRodovia` (só os pneus de perto do chunk) não muda nenhum pneu (235
  conferidos).

### Na conta (a atualização de variação, 17/10/2026: VariacoesTest, NaColetaTest e as provas da frente 1V)
- **As frequências** (5.000 carros sintéticos de cada tipo, metade no engarrafamento): a bagagem no teto no hatch 49, no sedã 43, na van 52,
  na picape dupla 37; a bicicleta em cima 30, 34 e 41 (a van não leva); a moto na caçamba 196 das picapes; o baú de entrega 39 das motos;
  a polícia, a ambulância, o ônibus, os caminhões de rodas e a bicicleta, nenhuma. **O λ por 10 km** (o que aparece: o preso no veículo, o
  caído, a carga), nas 252 rodovias do mundo 11 (567 km): a bagagem 0,39, a moto na caçamba 0,37, a bicicleta 0,23, a carga espalhada 0,21, o
  baú de entrega 0,02 (a moto é da rua); todas 1,22; as cenas de carga 0,35. Nas ruas de 10 metrópoles (231 km): a bagagem 0,48, o baú de
  entrega 0,43, a bicicleta 0,30, a carga 0,30, a moto na caçamba 0,26; todas 1,77; as cenas de carga 0,48. O teto de cada uma é 0,5 (a
  mesma duas vezes em até 9% das caminhadas: o plano, §5.2) e o de todas, 3. ⛑ A primeira medida (a bagagem a 0,4% e
  a carga do porta-malas a 8%) deu 0,56 e 0,52 nas ruas: as chances desceram para 0,32% e 6%; a bicicleta subiu de 0,25% para 0,4% (dava
  0,11 na rodovia, abaixo do alvo de 0,25).
- ⛑ **O conserto das raras** (17/10/2026; a autoauditoria 2A, `docs/design/estudos/variacao/auditoria.md`): pela CAMINHADA de 10 km (o
  `VariedadeTest` cheio: o que o jogador vê a até 64 blocos, com as cidades cortadas), a bicicleta em cima dava 0,62, a moto na caçamba
  0,67 (teto 0,5) e o caminhão de lixo 1,08 (teto 0,8). As chances desceram (a bicicleta 0,225% e 0,675% na fila, a moto 1,6%, o
  caminhão 1 por 50 km de rua): a caminhada dá 0,32, 0,30 e 0,53. Pelo trecho, a bicicleta e a moto ficam abaixo do alvo de 0,25 (o λ
  esperado na rodovia 0,16 e ~0,15, na rua 0,22 e ~0,16); a medida que vale é a da caminhada. O `NaColetaTest`: 82 caminhões (eram
  215), a média 0,48 por metrópole e 0,08 por vila. A regra de antes (`Variacoes.naRegraDeAntes`) dá os decorados do main; a prova do
  limite está no `VariacoesTest`.
- ⛑ **O λ ESPERADO** (17/10/2026, a revisão da 1V): as contas acima são poucas (de 1 a 22 por variação), e o λ medido erra por ~30%: a
  soma das CHANCES de cada veículo (o tipo, a fila, a rolagem, o teto amassado, o porta-malas aberto; `VariacoesTest.esperar`) dá, na rodovia,
  a bagagem 0,35, a moto na caçamba 0,39, a bicicleta 0,29, a carga 0,21, o baú 0,03 (todas 1,27); nas ruas, a bagagem 0,34, o baú 0,37, a
  bicicleta 0,39, a carga 0,32, a moto na caçamba 0,40 (todas 1,81): o 0,48 medido da bagagem era 0,35. O baú de entrega dava 0,43 esperado
  nas ruas: a chance desceu de 0,8% para 0,7%. O teste reprova pelo ESPERADO acima do teto (0,5 cada, 3 todas); as contas medidas, só acima do
  teto com a folga de 3 desvios de Poisson (o sorteio de um mundo só: a mudança que anda os carros, como o merge da 1E, não reprova pela sorte).
- **As regras** (40.000 carros de cada tipo com variação, de rodas e virados): o decorado tem a mesma variação do de antes; os acessórios de
  antes não mudam (menos o bauleto da moto de entrega); o sem variação sai igual; o preso só no de rodas; a picape com a moto, a tampa aberta e
  uma moto só; a moto de entrega sem o bauleto e com o banco fechado; o teto amassado sem carga; o virado com a bicicleta ou a moto dá o caído.
- **As provas de que o resto não mudou:** os carros dos distritos do mundo 11 (141 veículos, 114 dos tipos com acessório novo: o
  `NaIndustria.montar`, o sorteio da pintura que a crítica, ponto 3, temia) e os veículos de antes dos chunks de 2 metrópoles e das rodovias
  em volta (7.645 carros: a projeção sem os acessórios e a porta aberta dos tipos com variação, sem o caminhão de lixo e sem o filtro da coleta)
  saem iguais aos do commit de reserva (bbb0562), tirados com a mesma conta num teste temporário; nenhum veículo fora da lista das variações
  tem um acessório novo (52 dos 7.645 com a variação; 6 caminhões de lixo). O custo do `veiculosDoChunk` com o decorador, a carga e os caídos:
  ~0,17 ms por chunk (só impresso); o das peças, 0,15 ms (o `JuntoDosCarrosTest`), e o da oficina, 0,09 ms (o `NaOficinaEmTodosOsTamanhosTest`).
  Os guardados dos veículos são esquecidos antes (`DevilsDenCarros.esquecerOMundo`): no build inteiro, outra classe de teste guardava os de um
  mundo com as mesmas sementes, e a projeção saía outra (a conta de antes rodou numa JVM nova).
- **A carga** nas 252 rodovias: 20 veículos com carga, 51 peças (as malas, os tambores, os pallets), as manchas 16 da bagagem e 4 da
  mercadoria; toda peça fora das colunas do veículo, uma por coluna, coberta pela mancha dela, a mesma pelo veículo de antes.
- **As digitais** (o plano §10): o `MilitaresTest.DIGITAL_DA_RUA` igual (o caminhão de lixo fora do laço, como os militares e as peças); a
  Frota, os pneus e o `FrotaSemAQuedaTest` iguais; a `DIGITAL_DAS_PECAS` mudou de propósito (0x78098DD2303BE189L para 0xBDC5F6060FFA9C10L), e a
  prova do limite (`DIGITAL_DAS_PECAS_PELO_SORTEIO`: as mesmas peças só pelo sorteio de cada uma) é a do commit de reserva, 0x6BC7280C4BFE9A8FL;
  os aviões: os aeroportos sintéticos 0x37CBD0E5BFE0CD68L e o mundo 11 0xABCD47B2CF4414B8L (as pistas de terra iguais) e as 940 quedas do
  ermo 0xCD6E377C69857F99L, só pela roda e pela perna deitadas: com a rolagem de antes, os quatro números de antes ([[13-os-avioes]]).
  ⛑ Na integração da onda 1 (17/10/2026), com a rede da 1E e a costura: a `DIGITAL_DAS_PECAS` do `RodoviasDeAntesTest` é 0xFB6E897A144C08D0L
  e a Frota 0xD1CB6FC5DF054B5FL (as provas: na regra de antes dos postes, a Frota de antes, as peças 0xBDC5F6060FFA9C10L desta frente e o
  sorteio do commit de reserva; [[18-a-energia]]); o `VariacoesTest` tira a digital dos chunks nas duas regras (na de antes dos postes,
  0x7B086732BFCA3CB0L, a do commit de reserva; com a rede, 0x799D61DFB0E1FE6EL); a dos distritos igual.
- **As peças** (o `JuntoDosCarrosTest`, as 10 rodovias longas e as ruas da metrópole sintética): 681 carros, 351 candidatas, 140 postas: 64
  rodas de carro, 7 grandes, 7 portas, 11 capôs, 12 frentes arrancadas, 6 para-choques, 33 miudezas; **na cor do carro, 39 de 140 (28%;
  antes 13%)**: a meta do plano era 35%, e metade das postas são as rodas do carro sem rodas (o teste guarda os 25%). ⛑ Na integração da
  onda 1 (17/10/2026), com a rede da rodovia da 1E (o batido segue os postes do regime): 664 carros, 323 candidatas, 124 postas, na cor do carro
  29 de 124 (23%: o capô 11 → 5, a frente arrancada 12 → 9, menos batidos no poste); na regra de antes dos postes, os números da 1V. O teste
  guarda os 25% na regra de antes e os 20% com a rede. **A luz média** do que
  se vê de cada peça (o PNG dos detalhes e o da pintura num cinza médio de carro): a pilha de pneus 59 (antes 27), a roda 90 (62), a frente
  77, o radiador 71, as engrenagens 78, o motor 80, o capô 100, o para-choque 107, a porta 118, as miudezas 149; nenhuma abaixo de 55 (o
  teste reprova).
- **O caminhão de lixo** (o `NaColetaTest`, o mundo 11): nas 115 metrópoles, 33 sem, 40 com um, 27 com dois e 15 com três (a média 1,21;
  ~24 km de rua por metrópole: λ 0,51 por 10 km de rua, o teto 0,8); nas 352 vilas, 280 sem, 66 com um, 6 com dois (a média 0,22); 217
  caminhões: a tampa fechada 105, levantada 66 (com a mancha do lixo; sem os sacos na boca, que sobe com a tampa), batido 32 e virado 14 (o
  batido conta também o amassado de parado); todos no meio-fio de uma rua, longe das pontas do trecho, sem encostar no mobiliário, nos
  carros dela nem no veículo da frente de nenhum prédio perto; os de uma cidade na mesma cor da coleta. (Antes da margem das pontas, da revisão de 17/10/2026: as vilas 276, 67 e 9, 224
  caminhões.)
- **As faces que piscam** (o `TrensTest`, desde 17/10/2026 também nos carros da rua com os acessórios novos, nas brigas com uma face deles):
  nenhuma. Achadas e consertadas: as malas lado a lado com a cinta no mesmo plano, a roda de trás da moto da caçamba no plano da tampa, o
  bagageiro do baú de entrega no plano do banco, o teto da caixa do caminhão de lixo no plano dos painéis, e o alto dos degraus e da caixa de
  roda da cabine no plano do assoalho (a cabine comum dos caminhões: os de antes, da rua, não são conferidos). As brigas DENTRO da cópia
  embutida (a moto, a bicicleta) são as do modelo original, que o teste não confere (é da rua).

### Na conta (a decoração parte 3, 18/10/2026: MotoDaPoliciaTest, PatineteTest, NaMineradoraTest, NoAterroSanitarioTest, CarroPartidoTest)
No mundo 11 (`ComposicoesTest.mundo`), com os tipos e os lugares da seção "A decoração parte 3":
- **as motos da polícia:** em 115 metrópoles, 260 (2,26 por metrópole): a frente da delegacia em 29 de 88 (33%, 4 duplas), os bloqueios em 127
  de 394 (32%), os presídios em 7 de 51 (14%), a calçada 62 (1 em 138 das 8.538 motos da calçada de antes); nenhuma encosta num veículo de antes
  nem noutra, todas com a coluna do meio. A meta da linha da lista era "~4 por metrópole", mas as chances dela dão ~2,5 no mundo 11 (0,77
  delegacia e 3,4 bloqueios por metrópole): ficaram as chances. O molde (4.000): o para-brisa 69%, o giroflex 74%, o alforje da esquerda 57%,
  no cavalete 25%, no descanso 50%.
- **os patinetes:** em 115 metrópoles (2.594 km de rua), 1.195 (10,4 por metrópole, 1 a cada 2,2 km de rua); sem a bateria 25%, deitados 59%;
  nas vilas, nenhum veículo da parte 3.
- **o fora de estrada:** os 99 números da frota conferidos (um algarismo por casa, nenhum par igual), as 5 cenas (a carga só no carregado, o
  tombado de lado); o contrato vazio da mina (sem a 1M) não dá nada e não quebra. Desde a revisão (18/10/2026): em toda cena, em todo rumo
  (de 15 em 15 graus) e em três frações do meio, cada célula a até o `NaMineradora.ALCANCE` (6) do meio: o chunk com um pedaço dele o lista.
- **o caminhão no aterro:** 66 aterros, 95 caminhões (1,44 por aterro), a tampa levantada em 48, tombados 29 (os mesmos da planta); o chunk do
  meio de cada um o vê; e (a revisão) de rodas e tombado, em todo rumo, cada célula a até o `NaColeta.ALCANCE` (6) do meio.
- **o carro partido:** nas 252 rodovias do RodoviasDeAntesTest (567 km), 8 de 33 sedãs sozinhos de frente batida pesada: λ = 0,141 por
  caminhada de 10 km (a meta 0,15, o teto 0,3); as metades sem dividir coluna, na cor do carro, a até 3,5 blocos dele; no chunk do carro
  (sem os filtros da queda e da coleta), o carro sai e as duas metades entram (6 conferidos).
- **a prova do limite** (`CarroPartidoTest.aParte3SoAcrescentaOsDelaETrocaOsPartidos`; desde a revisão, 18/10/2026, também os 3 x 3 chunks em
  volta dos 8 carros partidos e dos caminhões de 3 aterros com o tombado: antes, a amostra não tinha nenhum sedã trocado nem caminhão do
  aterro): em 16.507 chunks, a lista de hoje é a da regra de antes menos os sedãs partidos (18 trocas) e mais os veículos da parte 3 (172
  listagens, 20 delas de caminhões do aterro); dos 50 veículos novos, nenhum encosta em outro veículo do chunk, e os 49 com todos os chunks na
  amostra saem inteiros (todo chunk com uma célula dele o lista).
- **o resto:** o `CarrosTest` (as medidas dos 5 modelos novos contra as fichas), o `TrensTest` (nenhuma face pintada no mesmo plano nos 5, um
  detalhe por vidro) e as digitais de antes (o `RodoviasDeAntesTest`, a `DIGITAL_DA_RUA`), iguais.
- **no medidor** (a revisão, 18/10/2026: o `VariedadeTest` na amostra cheia, as 60 caminhadas de 10 km dos mundos 11 e 22, com a fonte
  `veiculos3`): o carro partido 0,18 por caminhada (em 11 das 60), a moto da polícia 0,53 (em 26; no máximo 3 numa caminhada), o patinete
  0,58 (em 16; no máximo 8, os de uma metrópole); nenhum repetido idêntico; o fora de estrada 0 (sem a 1M) e nenhum caminhão do aterro à vista
  das caminhadas. As 76 checagens passam: o caminhão de lixo 0,533 por caminhada (a catraca 0,55) e nenhum fora da rua.

### Na conta (a decoração parte 3, a frente 2C, 30/10/2026: Frente2CTest e as provas de antes)
No mundo 11 (`ComposicoesTest.mundo`; as bases também no 22), com os lugares da seção "A decoração parte 3, a frente 2C", e cada linha
com o mínimo exigido no `Frente2CTest` ([[../aprendizados/um-zero-na-medida-e-defeito]]):
- **o camburão:** na frente de 6 das 38 delegacias com a viatura (de 88; o sorteio é 30%, e a pegada maior não cabe em metade delas), em 190
  das 817 viaturas dos bloqueios das cidades (23%) e em 95 das 353 viaturas de 51 presídios (27%).
- **o pátio de apreensão:** em 20 das 88 delegacias (23%; todas têm o pátio de trás da base 11): só motos 10, motos e carros 5, o monte 4, a
  fileira 1, o meio vazio 0; 182 veículos (9,1 por pátio), cada um no desenho do lote (`Vagas.cabe`), nenhum dividindo coluna com outro.
- **o quartel:** 61 quartéis, 59 com as baias da base 11; a cena em 25 (42%): o caminhão em 5 baias (o bombeiro ou a ambulância de caixa do
  resgate: um por quartel e só onde cabe), a vazia com a mancha em 43, a vazia em 10; o carro de treino em 14 dos 61 pátios de trás (23%).
- **o hospital:** 97 hospitais, a ambulância na frente de 36: a de caixa em 10 (28%), debaixo da marquise em 5 (14%: a laje e os pilares de
  pé, a van no desenho), o socorro em 2 (6%).
- **o resgate na rodovia:** 9 cenas em 1.847 km de rodovia, λ = 0,049 por caminhada de 10 km (o teto do teste, 0,2); 4 com o caminhão ou a
  ambulância de caixa atrás; 36 miúdos (o desencarcerador e os cones); nenhum veículo da cena encosta num carro da rodovia.
- **os miúdos do resgate no chão que a obra faz** (`osMiudosDoResgateCaemNumaCelulaQueOMundoAceita`, a 2ª revisão do integrador): nos mundos 11
  e 22, 20 cenas e 82 miúdos, todos na célula de cima de um topo INTEIRO (`Resgates.chaoInteiro`, pelo `Frota.apoio`: a pista em meia laje tem
  o topo em y + 0,5, e o miúdo não nasce nela), o desencarcerador em todas (nos lugares em volta do carro, ou na coluna de topo inteiro mais
  perto do lado do motorista); 477 colunas de meia laje em volta dos carros (o caso do jogo). Antes do conserto, o teste falhava: um
  desencarcerador planejado em cima de um topo de 65,5.
- **o aeroporto e as bases:** [[12-os-aeroportos]] e [[16-as-bases-militares]].
- **as malas novas:** das 2.666 malas da amostra de 4.000 miúdos dos destroços, 1.035 viram uma das novas (39%: a metade, menos a de hoje
  sorteada); das 1.334 chapas, 137 viram o carrinho de bordo (10%); na mesma célula; na regra de antes, a de hoje.
- **a prova do limite** (`aRegraDeAntesSaiExataEA2CSoAcrescentaOsDela`): em 10.022 chunks (2 metrópoles e os 3 x 3 em volta de 20
  resgates), a lista de hoje é a da regra de antes (exata) com 38 trocas (o camburão, a ambulância, o carro do resgate) e mais os 115 veículos
  da 2C; os 33 com todos os chunks na amostra saem inteiros (todo chunk com uma célula dele o lista); nenhum de antes some.
- **o chão que a obra faz** (`asPecasDoResgateTemOBlocoDoMeioNoChaoQueAObraFaz`, a revisão do integrador): os 66 veículos das cenas de
  resgate, no chão da conta e na meia laje (o y + 0,5 da pista que sobe), 40 deles peças; 29 sem a célula da coluna do meio (todos peças
  baixas na meia laje), todos com o bloco do meio pela regra do mundo (`Estacionar.celulaDoMeio`), colado no desenho.
- **o resto:** o `CarrosTest` (as medidas e as formas dos amassados dos 11 modelos novos contra as fichas), o `TrensTest` (⛑ as faces
  pintadas no mesmo plano: a 1ª passada achou 22 brigas na ambulância de caixa, 14 na esteira, 5 no gerador, 2 no rebocador, 1 no motor e 2 na
  escada do caça, consertadas no desenho; o carro do teto cortado responde só pelas brigas que o corte criou, as do HATCH e do SEDA de origem
  são deles), o `MilitaresTest` (o caça: o pé no chão sem os cubos girados e as 9 pernas dos 3 macacos tripé com a ponta girada em y = 0) e as
  digitais de antes (a `DIGITAL_DA_RUA`, a do carro partido na regra de antes da 2C), iguais.

### Na conta (a decoração parte 3, a frente 3C, 31/10/2026: Frente3CTest e as provas de antes)
O `Frente3CTest` (os mundos 11 e 22 do `ComposicoesTest.mundo`): a BASE 9 da conta e a do jogo (os pivôs e a pose do arquivo iguais aos do
.bbmodel; o ponto da caçamba pela conta do ModelPart em 5 poses da escavadeira e 3 da pá, a menos de 0,01 px); AS MÁQUINAS em 105 minas: a
escavadeira em 82 (78%) e a pá em 71 (68%), todas as cenas presentes (a escavadeira no descanso, cavando, carregando, sem a caçamba e com a
lança partida; a pá enfiada, no chão, levantada e sem a caçamba), as casas em 12 giros de 30 graus, 20 dos 120 caminhões parados basculados,
29 sem pneu com o calço e um pneu gigante ao lado de cada sem pneu e de cada pá sem roda; cada coluna da pegada no topo da planta e sem outro
veículo, nenhuma pose furando o chão. A RUA em volta de 8 metrópoles (194 km de rua; 227 km de rodovia a até 6.000 de 4 delas): 44
carroças (uma a cada ~4,4 km: 25 descansando, 9 niveladas e 10 tombadas, cada tombada com a mancha; o lugar se acha com a carroça de pé, e
a sem roda, que não cabe nele, fica descansando; antes, cada cena procurava o lugar com a pose dela e a tombada, mais estreita, saía em
40%: o teste agora barra acima de 30%), 87 bicicletas no poste (52 depenadas, 19 presas, 16 encostadas; sem a roda da frente
30, sem o selim 25, sem o guidão 6; 24 peças no chão), 13 depenadas em 32 presas dos bicicletários das vilas (40%), 4 de entrega e 13 empenadas
em 473 soltas; o táxi em 30 de 1.115 hatches e sedãs da metrópole (2,7%), 29 nos 29 pontos de táxi e 105 motos de mototáxi nos 35 pontos; o
carro-forte em 13 de 53 bancos (25%; 3 com a porta aberta) e 2 arrombados em 227 km de rodovia (λ ~0,09 por 10 km; ≤ 0,5); nos 24 vagões, a
faixa do mapa em 21, os anúncios em 18, as alças em 16 (caídas em 5), o lixo em 16 (o tranco em 2); nenhuma defensa amassada na amostra
(o carro da defensa se viu no jogo: [[05-ferramentas-de-teste]]). A PROVA DO LIMITE em 6.373 chunks (a 1ª metrópole do mundo 11 e 5
minas): na regra de antes da 3C, as listas de antes; com ela, os 2.831 veículos de antes iguais, nenhum some, os trocados no lugar (16
táxis, 16 bicicletas, 8 sem pneu; o caminhão do carro-forte) saem no mesmo lugar e com a mesma semente, e o que entra é só da 3C (38
carroças, 29 escavadeiras, 21 pás, 42 bicicletas de peças e 10 de hoje no poste, 4 carros-fortes, 6 hatches e 4 sedãs dos pontos de táxi e dos acréscimos). As provas de
antes tiveram a regra do enum (o `MilitaresTest.DA_3C_NO_FIM`), a contagem dos acessórios do fora de estrada (o calço) e a prova da 1C na regra
de antes da 3C; o `TrensTest` desconta as brigas da cabine do caminhão baú no carro-forte e as da bicicleta de hoje na de peças.

### Na conta (o conserto das respostas do dono, 05/11/2026: Frente2CTest, Frente3CTest)
- **O caminhão na baia:** 61 quartéis (59 com as baias); a cena em 23 (39%), o caminhão em 15 delas (65%; a faixa do teste, de 45 a 75%; a
  cena, de 30 a 55% dos quartéis com as baias), as baias {CAMINHAO 15, VAZIA_COM_MANCHA 37, VAZIA 9}. O LIMITE
  (`Frente2CTest.aRespostaDoDonoSoMudaAsBaias`, a conta de cada quartel na `RegraDasRespostas` de antes e com ela): 44 dos 61 quartéis iguais;
  o treino e os miúdos iguais em todos; o caminhão de antes fica, na mesma baia e igual; as cenas 25 -> 23 (5 entraram, 7 saíram), os caminhões
  5 -> 15. A prova do limite da 2C (os 10.022 chunks) não muda: 107 veículos da 2C e 38 trocados.
- **O carro-forte:** nenhum decalque no ar no carro-forte nem na porta arrancada; as 13 faces de dentro do baú opacas e as 4 prateleiras
  (`nenhumDecalqueNoArNoCarroForte`); a posição de todos os carros-fortes é a de antes (só o modelo e o acessório do capotado mudam).

### Na conta (a decoração parte 3, a frente 4C, 06/11/2026: Frente4CTest e as provas de antes)
O `Frente4CTest` (os mundos 11 e 22 do `ComposicoesTest.mundo`), cada linha com o mínimo do que define cada variante (um zero na medida é
defeito), as frequências contra a lista e a regra do lugar de verdade:
- **A cidade** (as metrópoles dos dois mundos: 136 quartéis, 5,5 milhões de blocos de rua): 87 viaturas, a antena em 49 (56%: a reta 33, a
  torta 10, a partida 6), o farol em 35, o microfone em 25, o giroflex torto em 4 e o pendurado em 5, o colete em 8; 44 caminhões de bombeiro,
  as persianas abertas em 15 (34%: uma 8, de um lado 6, todas 1; cheio 9, vazio 6; o que caiu no chão em 5); a frota em 35 quartéis (26%:
  o auto-resgate 14, 7 com as persianas abertas, o auto-tanque 9, a picape de comando 12, 6 com a caixa); o auto-escada em 25 quartéis
  (recolhido 10, erguido 5, até a janela 7, torto 3; a janela é 10% pela conta, aqui por acaso mais: na semente das rodadas não há
  nenhuma a até 48.000 blocos): o erguido a 0,027 por caminhada de 10 km (o teto da lista, 0,5), nenhum quartel com dois.
- **As bases** ([[16-as-bases-militares]]): os números do `nasBasesAsViaturasCarregadasOHelicopteroEOsNovos`.
- **Os aeroportos** ([[12-os-aeroportos]]): 44 aeroportos, 48 das 167 carretas das filas trocadas, 24 CCIs no quartel e 12 no destroço, 53
  calços, 11 caixas de isopor.
- **A mina** ([[20-a-mineradora]]): 105 minas, a perfuratriz em 88 (em pé 55, deitada 21, torta 26), o pipa em 81.
- **A calçada:** 241.884 blocos de rua das vilas (as 60 primeiras de cada mundo) e 96 escolas: 104 bicicletas na calçada da vila (4,3 por
  caminhada de 10 km), 23 na frente da escola (19 da vila, 4 da metrópole: 24%); de pé 65, apoiada 29, tombada 33 (sempre sem a rodinha de
  baixo); nenhuma na calçada da rua da metrópole.
- **A prova do limite** (os 6.013 chunks das metrópoles do mundo 11 e em volta): na regra de antes da 4C, as listas de antes; com ela, os
  2.942 veículos de antes iguais (o lugar, o chão, a semente), as trocas no lugar só das viaturas (57: os acessórios novos) e o que entra é só
  da 4C (os 18 pipas, as 16 perfuratrizes).
Os de antes tiveram a regra do enum (o `MilitaresTest.DA_4C_NO_FIM`). O `TrensTest` confere as faces no mesmo plano de todos os tipos novos:
a réplica dele em Python achou de uma vez as que ele, parando no 1º, escondia, e o modelo acertou (o miolo de baixo da cabine 0,5 px para
dentro da lataria do lado, onde o aro da roda encostava; a borda de cima dos lados embaixo do teto; as quinas atrás da chapa da frente; a
mesa giratória em cruz; os cantos do shelter 0,5 px para fora da caixa; o passadiço do tanque interrompido nas bocas; a faixa da picape fora
dos arcos das rodas, onde ficava no ar); a bicicleta infantil herda as do aro da bicicleta de hoje (o `CORTADOS`). O `CarrosTest` mede a
altura do que não é só desenho: a tampa aberta do tanque militar é o cubo de pé (sem giro); o mastro em pé da torre de luz do reboque mora
na "casa" (o perfil do acessório, o da caixa do gerador, no META `perfilExtras`); as hastes da perfuratriz sobem com a torre (sem perfil).

### Na conta (a 2ª parte da frente 4C, 10 a 13/11/2026: Frente4C2Test, Frente4C2PecasTest, Compartilhados4C2Test, OficinaECarrinho4C2Test, ArticuladosTest, Busca4C2Test)
Nos mundos 11 e 22 do `ComposicoesTest.mundo` (as metrópoles e 60 vilas de cada), cada corte com o mínimo do que o define (um zero é defeito)
e o teto do raro:
- a ambulância de caixa na rua em 176 das 701 vans da Frota (25%); o treino nos tambores em 13 de 36 carros de treino (36%); a bicicleta na
  praça em 27 das 120 praças da vila (23%: de pé 11, apoiada 10, tombada 6); o carro no hidrante em 246 dos 5.395 hidrantes tortos (nenhum na metrópole com a queda de avião); a viatura
  atrás em 7 dos 10 carros-fortes arrombados de rodas (6 já tinham); a moto de trânsito em 29 das 119 motos da calçada (24%); a moto de
  resgate em 28 dos 146 quartéis (19%); a rede do caminhoneiro em 65 dos 2.047 baús da rodovia (0,28 por 10 km); o caminhão na rampa em 66
  dos 128 aterros (52%); a picape do saque no 1 marco dos 9 distritos (a amostra pequena: o marco é raro na 3O); na cena largada do
  atendimento de solo (11 cenas, 5 às pressas), a carreta tombada em 4 das 5 às pressas, a mesa em 5 das 11 (45%: saía em todas antes do
  julgamento; `MESA_NA_LARGADA`) e a cadeira em 2;
- as peças: a porta do xadrez no chão plano em 48 dos 66 camburões sem a porta (de 645); a pilha de patinetes 399 vezes (de 2 a 4: 93, 190 e
  116) contra 2.512 patinetes, 0,72 por 10 km de rua da metrópole; o patinete do patamar de cima em 231 lugares dos 383 acessos sorteados
  (de 1.308), todos de pé (na fileira de 1 bloco só o de pé cabe), e com os carros da rua lá em cima, os mesmos 231; a van do armário em 1
  das 3 vans do socorro;
- as estações dos compartilhados (1.744, 11.919 travas inteiras): a bicicleta presa em 471 (27%; 681 bicicletas: 137 retas, 39 a 11,2°, 505
  com a frente erguida a 26,4° até a trava meio bloco acima da sarjeta), as depenadas 145 (sem o selim 106, sem a roda 26, sem os dois 13),
  a largada em 390 (22%), os patinetes 1.702 na zona e 304 fora;
- a oficina da mina: o fora de estrada nos cavaletes em 12 das 31 oficinas (39%), todas com os pneus gigantes encostados; o carrinho de
  bordo enterrado em 92 dos 206 carrinhos das quedas que caem em areia (45%);
- o articulado: 270 entre os 4.951 ônibus da Frota da metrópole (3.115 aptos, 617 sorteados), 0,49 por 10 km de rua da metrópole; o maior giro 18,5 graus;
- o patinete encostado: 29 (27 no poste, 2 na lixeira) dos 111 que têm a coisa ao lado, de 2.512 patinetes, inclinados de 6 a 9 graus; a
  mala rachada em 99 das 749 rígidas (13%; 63 das 163 cenas com rígida) e o estojo de violão em 39 das 445 bolsas (9%; 33 das 135 cenas);
- a fita de pregos: 146 cenas nas 309 fitas (47%: 59 com a fita debaixo do carro, 23 com ela já atrás, 64 carros novos), 0,25 por 10 km de
  rua; o auto de linha nas 19 marcas da 4R dos 90 metrôs (as rodas no topo do trilho, até 4,9 graus de rampa; 3 andando 6 fileiras: com o
  terceiro trilho novo da autoauditoria final, os 19 na marca); o helicóptero em 16 dos 65
  helipontos (25%: o rotor inteiro 12, amarrado 2, torto 2); o carro na garagem em 46 das 154 fechadas, meio abertas ou sem porta (30%) e o
  amassado em 23 das 37 desabadas (62%); a bicicleta em 47 das 191 (25%); as carcaças em 71% dos 119 lixões (85 com 1 a 3; 15 pilhas) e a
  carroça sem roda em 29% (na conta: no jogo o chão do lixão recusa parte);
- a PROVA DO LIMITE (o `aRegraDeAntesSaiExataEA2aParteSoMudaOsDela`, 9.912 chunks de 1 metrópole e 12 vilas do mundo 11): 5.106 veículos
  iguais; os novos só os da 2ª parte (as bicicletas da frota, a da praça, o carro do hidrante, a moto de resgate, o articulado, os
  patinetes da zona, as pilhas) e as trocas só as dela (a moto de trânsito, o ônibus pelo articulado).

### Na conta (a F6 da rota nova, 28/11/2026: ArticuladosTest, ArticuladosNoMapaDoJogoTest, AlcanceDoEnumTest, CompartimentosDoVeiculoTest e TrensTest; o CarrosTest no fim)
Nos mundos 11 e 22 do `ComposicoesTest.mundo`:
- o articulado de antes da F6 (a regra de antes): 267 entre os 4.908 ônibus da Frota da metrópole (3.085 aptos, 2.127 na avenida e 958 na
  rua; 609 sorteados), 0,48 por 10 km de rua; o maior giro 18,5 graus; o maior desencontro do pivô 1,45 px. É o main número a número: a
  digital da projeção do `Par` (as duas caixas, o giro, a pose, a cena e a chave dos 267, na ordem) sai `0xF20E6955D274C4CBL` na regra de
  antes e no 9f36fc1f (a sonda compilada contra as fontes dele; a revisão de 28/11/2026). Com a F6, a digital das Correntes inteiras (as
  variações e os carros tirados) é `0xB01AC63CC933D988L` (era `0xA1CC591089F0A5CAL` antes da reverificação: o canivete até 27 graus, a
  rasgada na de trás pendurada, a lataria, a separação dos tetos e a tombada nos degraus). COMO REFAZER A DO MAIN (só do main sem a F6,
  nunca do ramo): `git archive <o main> mods/carros/src` numa pasta à parte; o `javac` 17 do carros dele (main e test) contra o classpath do
  build (as classes das Ruínas, do núcleo, da terra e da decoração, os jars do Minecraft com os mapeamentos e os remapeados do Loom, e o
  JUnit), com uma sonda no pacote `com.devilsden.carros` que roda o mesmo laço do `asVariacoesSaemSoEntreOsQueJaCabem` (os mundos 11 e 22, as
  metrópoles, as ruas sem repetir, os ônibus) e soma, no FNV-1a de 64 bits do teste, a linha `p.frente() + "|" + p.tras() + "|" +
  Float.floatToIntBits(p.giro()) + "|" + p.pose() + "|" + p.cena() + "|" + p.chave()` de cada `var p = Articulados.doOnibus(r, t, c)` que
  não sai null (serve ao Par e à Corrente);
- AS VARIAÇÕES (depois da reverificação de 28/11/2026): dos 267 articulados, os mesmos de antes (os 8,7% ficam), nenhuma 170, o canivete
  33 (de 20,0 a 26,6 graus; 15 na avenida e 18 na rua; 25 com a sanfona rasgada; os 10 acima de 22,6 graus com os tetos separados), a
  sanfona rasgada 36, a desengatada 15 (o pivô dela a 0,79 a 2,41 blocos do da frente; o nariz até 1,7 px do chão), a tombada 13 (10 caídas
  para a esquerda, 3 para a direita; 2 em rua em rampa; a face de baixo com o maior vão de 7,9 px, a cunha de um degrau, e até 24% dela a
  6 px ou mais); as rodas de trás do canivete a 0 px do asfalto e a lataria até 2,4 px dentro do degrau (até 3 não se vê); das 89 rasgadas,
  49 com a aba e 40 sem, 46 com o toco e 43 sem; 5 carros soltos da Frota tirados (distintos: 3 por canivetes, 1 por uma desengatada, 1 por
  uma tombada). As tentativas que não couberam (`Articulados.MOTIVOS`): o canivete pela largura 264 (cada sorteado tenta
  até 9 ângulos e 2 partes) e pelo mobiliário 2; a desengatada pela largura 9, pelo nariz 2 e pelas rodas 1; a tombada pela largura 26 e
  pela pista 2 (antes da reverificação; depois dela: o canivete pela largura 60 e pela lataria 6; a tombada pela largura 28, pela pista 2 e
  pela ponta 30, tentativas que andam para o recuo seguinte);
- a prova do limite: em 10.912 chunks (1 metrópole e 12 vilas do mundo 11, e em volta de 40 variações), a F6 ligada contra a regra de antes
  dela (a prova contra o main é a digital do Par, acima): 163 chunks com as caixas mudadas, 2 entradas de lista tiradas (1 carro em 2
  listas: os tirados de todas as variações do mundo 11, não os do `perto` do chunk), e as outras 6.314 entradas de veículos, as poses, as
  paleteiras, os pneus e os miúdos iguais;
- o carro tirado fora de toda lista e a caixa em toda lista, sem passar pelo `perto`: nas 97 variações dos mundos 11 e 22, nenhum dos 5
  carros tirados na lista de um chunk a até 48 blocos do ônibus, e cada caixa na lista de todo chunk com uma célula dela (366 pares em 485
  chunks); o carro tirado mais longe a 11,4 blocos do ônibus por eixo (18,4 com o alcance). A trava é a conta das constantes no
  `AlcanceDoEnumTest`, o pior caso parcela por parcela: 13,26 ao longo da rua, 5,2 de lado, 1 da coluna, 6,07 do carro, 27,33 com o
  alcance; a margem é 29;
- NO MAPA DO JOGO (a junção 35 com a J2: o `ArticuladosNoMapaDoJogoTest`, os mesmos sais 11 e 22 no `Povoados.doJogo`, os povoados 30%
  maiores na área; as mesmas provas do `ArticuladosTest`, no mapa de antes os números acima): 345 articulados (267 no de antes), nenhuma
  210 (170), o canivete 40 (33; de 20,0 a 26,6 graus, 12 com os tetos separados), a sanfona rasgada 50 (36), a desengatada 27 (15), a
  tombada 18 (13; 4 em rampa, contra 2; a face de baixo com o maior vão de 8,0 px numa cunha de degrau, até 24% dela a 6 px ou mais); 6
  carros soltos da Frota tirados (5: 4 por canivetes, 1 por uma desengatada, 1 por uma tombada); a lataria de trás do canivete até 2,4 px.
  A prova do limite em 13.400 chunks do mundo 11 (10.912 no de antes): 164 com as caixas mudadas (163), 4 entradas tiradas (1 carro
  distinto da amostra, dos 2 do mundo; no de antes, 2 entradas e 1 carro), as outras 7.983 entradas iguais (6.314). O carro tirado fora de
  toda lista e a caixa em toda lista: 135 variações (97), 6 carros tirados, 502 pares em 626 chunks; o mais longe a 11,4 blocos por eixo. As
  digitais do mapa do jogo (impressas, sem trava: a do main é a do mapa de antes): o de antes da F6 `0xD1ECCF53EFB86279L`, com a F6
  `0xA345AB25BDFFC74EL`;
- o canivete forçado (os 12 sorteios das sondas em 3 ônibus em rampa: 2 em que ele deixava uma roda de trás 8 px fora do asfalto no
  1320a5c9, e 1 em que o balanço de trás entrava 7,7 px no degrau): nenhum canivete sai, 102 tentativas recusadas pelas rodas de trás e 51
  pela lataria;
- o "não" do `soltoDaFrota`: o carro da Frota sim; o decorado, o mudado de lugar, a viatura trocada pela 4C e o carro da frente do
  prédio, não; as provas da 2ª parte da 4C (o `Frente4C2Test`, o `PatinetesEncostadosTest`, o `HelipontoEGaragem4C2Test`, o
  `OficinaECarrinho4C2Test`) comparam o hoje com a F6 na regra de antes;
- a busca das variações: o canivete, a desengatada e a tombada a até 12.000 blocos da metrópole do meio do mundo 11, a rasgada a até
  24.000 (7); na rodada de ANTES, o mesmo alvo;
- o `AlcanceDoEnumTest`: o `ALCANCE_DA_RUA` 7, o `ALCANCE` 11, a `Mistura` sem estourar; o `CompartimentosDoVeiculoTest`: 63 tipos sem um
  dentro de 143 (as 5 máquinas de antes), o salão da caixa do meio e o clique na de trás de lado e de nariz no chão;
- a decoração da rua: o `LixoNasRuasTest` segue com a digital das colunas de antes (`0x3FC0B7DE6B481FB4L`, 8.142 montes), mas ela é a conta
  pura dos trechos e não lê os veículos; no mundo, a decoração desvia das caixas novas e ocupa o lugar dos carros tirados (pela lista do
  Estacionar, `Mobiliar.veiculos`), em volta das variações, e nenhuma das 84 digitais cobre isso.

### No jogo (a F6 da rota nova: o roteiro rota-f6, o mundo teste_rn_f6, a semente 20261003, 28/11/2026)
- a vitrine dos articulados (`/dd articulados vitrine`): os 14 montados sem erro de modelo (nenhum "Invalid rotation" nem "Failed to load
  model");
- no mundo, as variações que a busca achou (a busca é um quadrado em volta do jogador, no ponto de partida do roteiro, (-2720, -4573); os
  24.000 blocos são o meio lado dele): a tombada a ~3.337 blocos desse ponto (~8.247 da origem do mundo), em (-2388.7, -7893.2) (o
  articulado mais perto do ponto de partida:
  a busca de hoje acha o mesmo ônibus), a rasgada em (-15836.3, -7104.3) e a desengatada em (-19111.3, 3223.2); o canivete, nenhum a até
  24.000 blocos (o articulado é raro perto do ponto de partida; os motivos do jogo, pelo `/dd articulados motivos`: `{canivete/largura=14,
  tombada/largura=3}`, um só canivete sorteado, numa pista estreita demais): a prova dele fica na vitrine e no `ArticuladosTest`;
- as pranchas ANTES e DEPOIS (`docs/design/estudos/rota-nova/f6-*.jpg`): a rasgada e a desengatada, a tombada, e a vitrine do de 2 e do de
  3 partes (o ANTES dela é a vitrine da 4C, com as duas caixas soltas).
- a revisão (28/11/2026, 10:46 a 10:52; o roteiro rota-f6-aba, só a vitrine, num mundo novo): a aba na direita, à vista na rasgada dobrada
  de +14 graus, na reta, no canivete de 33 graus e na desengatada, e escondida na tombada; nenhum "Invalid rotation" nem "Failed to load
  model". As pranchas: `f6-vitrine-aba.jpg` (ANTES, o 1320a5c9 com a aba na esquerda, e DEPOIS) e as da vitrine refeitas
  (`f6-vitrine-2-partes.jpg` e `f6-vitrine-3-partes.jpg`). Refeitas de novo na reverificação (13:47 a 13:51, o mesmo roteiro, 27 fotos,
  nenhum "Invalid rotation" nem "Failed to load model"): a aba aberta para dentro, o canivete de 27 graus e a caixa da frente 1/8 de px
  acima onde as quinas se cruzam (a pose do mundo).

### No jogo (a 2ª parte da frente 4C: os roteiros d3-4c2_a a _i, os mundos teste_d3_4c2_a a _i, a semente 20261003, 10 a 13/11/2026)
A `_a` (23:04 a 23:18 de Brasília): a vitrine dos modelos novos (os itens 39 a 51) e a passada do `onde` das 16 coisas, todas achadas no
JOGO (de 17 a 37.298 blocos do ponto de partida). A `_b` (23:39 a 23:54): as 16 fotos do mundo nos pontos do `onde` e as refeitas da vitrine;
certas: a moto de trânsito, a pilha de patinetes, a ambulância de caixa na rua, o carro no hidrante, a bicicleta na praça, a moto de resgate,
o treino nos tambores, a van do armário (o armário mal se vê de trás), a rede do caminhoneiro, a viatura atrás do carro-forte, a carreta
tombada e a mesa com a cadeira no aeroporto. ERRADAS e consertadas: a PICAPE DO SAQUE enterrada até o teto (o marco de altura 0 é o PISO do
sítio: o chão do carro é o de cima dele, `NaIndustria.picapeDoSaque`) e o ROLO DE CABO que lia como moldura (agora três voltas em octógono);
a foto do caminhão na rampa preta (a câmera de lado dentro do maciço). A `_c` (00:38 a 00:46 de 11/11): a picape em cima do piso, o caminhão
na rampa de cima e na diagonal. NÃO CONFIRMADOS no jogo: a PORTA DO XADREZ e o PATINETE DO PATAMAR não apareceram no ponto que a busca achou
(a busca dá o candidato da peça solta; o mundo só a põe onde o chão e as células deixam, o `JuntoDosCarros` com o `ChaoDoMundo`: atrás do
camburão havia o cavalete; no patamar, um bloco de entulho). As fotos `d4c2_*` em `run/screenshots/`; as inválidas em
`run/screenshots/invalidas_4c/`; as legendas em `legendas_4c2.json` da pasta de build.
Na retomada (12/11/2026): a `_d` (21:34 a 22:11): a vitrine dos itens 52 a 61 e, no mundo, o articulado reto no ponto da metrópole, a
bicicleta da frota presa na garra (a frente erguida até o meio-fio), o patinete da zona, a largada e o carrinho meio enterrado na areia da
queda; a PORTA DO XADREZ CONFIRMADA (no 3º candidato: deitada atrás do camburão, a grade à mostra; nos outros, o lugar ocupado); a busca do
fora de estrada (48.000 blocos) esgotou o tempo. A `_e` (22:27 a 22:31): o fora de estrada no ponto da `_d`, mas de fora (só as paredes da
oficina), e o patamar de BAIXO de novo sem o patinete (o lixo acumulado da 3I no pé da escada: em 6 pontos, nenhum; a conta, com os carros
da rua lá em cima, punha 292 de 292: não era a sombra deles). O de baixo SAIU (só o de cima). A `_f` (22:32 a 22:37): o fora de estrada por
dentro da oficina, sem os pneus de trás, nos cavaletes; o patinete no patamar de CIMA visto em dois acessos.
Depois da junção com a 4A, a 4R e a 4S e do build final (13/11/2026): a `_g` (08:46 a 09:04: a vitrine do 62 ao 81, as refeitas do rolo
de cabo, do caminhão na rampa mais perto e da picape do saque, e o `onde` das 12 coisas novas, todas achadas no jogo), a `_h` (09:06 a
09:20: no mundo, o carro em cima da fita, a porta do xadrez de lado e de perto, o helicóptero no heliponto, o patinete encostado no poste,
as carcaças, a pilha e a carroça sem roda no lixão, a mala rachada e o estojo na queda, a van do armário pela porta de trás) e a `_i`
(09:21 a 09:27, com a visão noturna: o auto de linha no túnel, o carro dentro da garagem, a desabada de cima). Sem foto do mundo: a
bicicleta da garagem (as garagens achadas eram fechadas e escuras; a foto é a da vitrine). As legendas no `legendas_4c2.json` (12
pranchas, 109 fotos; as inválidas em `run/screenshots/invalidas_4c/`).

### No jogo (a frente 4C: os roteiros d3-4c a d3-4c_g, os mundos teste_d3_4c a _g, a semente 20261003, 06/11/2026)
As fotos (`d4c_*`; os lugares, as passadas e as rodadas em [[05-ferramentas-de-teste]], "A frente 4C"): na VITRINE, a viatura com a antena,
o farol de busca, a porta aberta com o microfone pendurado pelo fio na fresta e o colete (a torta, a partida, o giroflex torto e o
pendurado), o caminhão de bombeiro com uma, três e todas as persianas abertas (cheio e vazio), o auto-resgate aberto, o auto-tanque, a
picape de comando, o auto-escada recolhido, erguido, até a janela e torto (o erguido e o da janela de longe, inteiros no quadro), o CCI com
o canhão do teto de lado e o dos pneus no aro, o caminhão-tanque militar com a mangueira puxada, os dois shelters e o apeado nos macacos, o
reboque com a torre de luz em pé e com a cozinha, a perfuratriz torta e deitada, o pipa, e os 15 da 2ª vitrine: os helicópteros amarrado, de
resgate e escorado, a pá do rotor inteira, partida e nos cavaletes, o jipe e o caminhão militar carregados (três cada), a carreta de
contêiner fechado, aberto e com o pallet, e as caixas de isopor e os calços no chão; NO MUNDO, nos pontos que o jogo achou: a viatura com a
antena e com a antena torta na frente da delegacia (e a do microfone, o fio na fresta da porta aberta), a picape de comando e o auto-tanque
na frente do quartel, a bicicleta infantil na frente da escola e tombada na calçada da vila, o blindado com a rampa baixada e o shelter
ambulância na base perto, o shelter das comunicações no pátio, o jipe com a pá e a picareta e o reboque engatado nele (a 13,9 km), o
helicóptero amarrado no heliponto (a 25,7 km), a perfuratriz em pé na bancada e o pipa na mina. As persianas no mundo não saíram: o caminhão
fica na baia, entre as paredes (de lado, a câmera fica dentro delas; de frente e por trás, não se veem).

O que as rodadas ensinaram:
- ⚑ o ponto do teste não é o do jogo no que depende do chão (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]], que já
  dizia isso: o roteiro devia ter ido aos pontos do jogo desde o começo): o `perto` a partir do ponto do teste não achou o jipe carregado,
  os helicópteros, a pá nem o reboque engatado a até 12.000 blocos, nem a picape de comando a 3.000; a passada do `/dd veiculos4c onde` achou
  no jogo a picape a 11.206 (no teste, 4.676), o jipe carregado a 13.858 e o helicóptero amarrado a 25.712 (no teste, ~4.400), a viatura
  com a antena a 4.474 (no teste, 8.242); a cidade longe e a mina batem (o auto-tanque a 9.863 nos dois; o blindado e o shelter da base perto
  a ~700 nos dois). As frequências da conta (o Frente4CTest) são por lugar; quantos lugares há perto é do chão do jogo;
- a busca longa roda na linha do servidor e segura o jogo: a do helicóptero amarrado levou 877 s e o jogo ficou aberto 10 min depois do
  TEMPO ESGOTADO, até ela acabar;
- o build inteiro na mesma pasta durante a rodada (a trava apagada à mão com a rodada viva, o build enfileirado entrou) dividiu a máquina:
  o jogo levou 5,5 min para abrir e o mundo 7 min para nascer;
- as mochilas debaixo da lona fechada do caminhão quase não se veem (só pela boca de trás, no escuro): a foto delas é a do caminhão com a
  lona enrolada;
- a vitrine cresce no FIM (os itens de antes não andam: as fotos de antes continuam valendo), e o miúdo (o bloco) entra nela pelo
  `Miudos2C.estado`, no chão do lado da câmera.

### No jogo (a frente 3C: os roteiros d3-3c a d3-3c_d, os mundos teste_d3_3c a _d, a semente 20261003, 31/10/2026)
As fotos (`d3c3_*`, `d3c3b_*`, `d3c3c_*` e `d3c3d_*`; os lugares e as rodadas em [[05-ferramentas-de-teste]]): na mina, a escavadeira cavando
ao lado da pilha, a escavadeira carregando o fora de estrada (a lança sobre a caçamba dele), a pá no chão e a pá enfiada na pilha, o fora de
estrada sem pneu no calço com os pneus gigantes ao lado; na vitrine, cada pose da base 9 de lado (a escavadeira no descanso, cavando,
carregando com a casa girada, sem a caçamba e com a lança partida; a pá cheia com a junta virada, levantada, sem a caçamba e sem a roda; o
basculado a 45 graus); na rua, o táxi (o luminoso e a faixa xadrez), os táxis no ponto, as motos do mototáxi com o colete e o número, a
carroça descansando, nivelada e tombada (a carga espalhada), as bicicletas no poste (a depenada, a encostada), a de entrega e a empenada; o
carro-forte no banco e o arrombado na rodovia (a porta e os malotes no chão); o vagão por dentro (com a visão noturna); os acréscimos: o carro
capotado na barricada dos moradores, a picape vermelha da interdição com a porta aberta junto da fita zebrada e o sedã batido na defensa
amassada.

O que as rodadas ensinaram:
- a busca da mina a 32.000 sem a conta guardada travou o servidor 5,7 min e a 1ª rodada parou na 19ª foto: a conta de cada mina agora fica
  guardada (`NaMineradora3C.daMina`) e a 2ª busca é a 16.000;
- a variante que a busca não acha deixa a câmera no alvo anterior e a foto repete a de antes (a carroça tombada a 6%, na 1ª; a 15% desde a 2ª);
- o vagão do metrô por dentro sai preto sem a visão noturna (o roteiro dá o efeito antes e o tira depois);
- a vitrine da 2ª rodada pedia o K e o índice da câmera do `/dd` e a câmera não saiu do lugar (as 17 fotos iguais, descartadas): o K é o índice;
- um teste parcial de um módulo rodado DURANTE o build inteiro na mesma pasta de build apaga os resultados dele (`NoSuchFileException` do
  `in-progress-results-generic.bin`) e mistura os recursos: o build das 19:47 caiu em 3 casos do `QuedasNaMetropoleTest` que, sozinhos, passam.

### No jogo (a frente 2C: os roteiros d3-2c a d3-2c-e, os mundos teste_d3_2c a _e, a semente 20261003, 30/10/2026)
As fotos (`d3c_*` a `d3c_e_*`; os lugares que o jogo achou e os roteiros em [[05-ferramentas-de-teste]]): o camburão do bloqueio (o xadrez
na caçamba, a farda branca da cidade), o do presídio (de cima, no pátio fechado), o pátio de apreensão (as motos e os carros, de cima), o
caminhão de bombeiro dentro da baia (no espectador), o carro de treino (o cortado nas pilhas de pneus, o teto e a porta do lado), o resgate (o
cortado com o caminhão de bombeiro atrás; num outro, a ambulância de caixa do resgate, vermelha), a ambulância debaixo da marquise e o socorro
(a porta de trás aberta, a bolsa de resgate no chão), o gerador com o cabo esticado até o nariz e as portas abertas, a barra solta, o motor no
berço no hangar, as malas novas e o carrinho de bordo nos destroços, os 3 caças da linha de voo (os calços, as vedações vermelhas; no hangar, o
caça no macaco e a turbina no berço), as peças do hangar (a turbina, a escada encostada), a cena do atendimento parado (o rebocador
engatado, o gerador, a esteira, os cones) e os pertences (as malas na encosta).

O que as rodadas ensinaram:
- o roteiro tem 20 min (`Roteiro.TEMPO_MAXIMO_MS`): a 1ª parou no gerador; as seguintes procuram cada lugar longe uma vez e as coisas do mesmo
  aeroporto e da mesma base a partir de onde a câmera está;
- dentro da baia e do hangar, só o espectador com a visão noturna mostra; o presídio esconde o camburão atrás do muro (de cima, sim);
- o y da conta não é o do chão do jogo fora da pista: os miúdos da 2C procuram o chão a até 2 dele (os pertences na encosta: de 3 para 8
  malas no chão), o teto do resgate foi para a frente do carro, na faixa (no acostamento, ele sumia), e a câmera dos miúdos fica mais alta;
- ⛑ o miúdo não nasce na MEIA LAJE da pista (a regra de todos os miúdos, a de hoje também: a face de cima do bloco de baixo firme, nada
  flutua): o desencarcerador do resgate sumia (a 9ª rodada); desde a 2ª revisão do integrador, a cena só planeja o miúdo numa coluna de topo
  inteiro (`Resgates.chaoInteiro`), e a 13ª rodada (`d3-2c-m`) o mostra em três cenas;
- ⛑ o teto e as portas do RESGATE NA RODOVIA não nasciam no jogo (a 1ª e a 6ª rodada; o save `teste_d3_2c_f` sem nenhum bloco carro na
  frente do carro cortado). A CAUSA: a pista do jogo sobe em MEIA LAJE (o asfalto de baixo em y, a laje até y + 0,5); a peça baixa
  assentada nela (o teto de 4 px, a porta deitada) vai de y + 0,5 a y + 0,75 e não chega à metade de célula nenhuma (`Pegada.varrer`: a
  célula conta da metade de baixo para cima), então ficava sem a célula da coluna do meio, e o `construir` só põe o veículo com o bloco do
  meio. O chão dos testes é inteiro: a conta tinha as peças. O CONSERTO (a revisão do integrador): `Estacionar.celulaDoMeio`, a peça da 2C
  sem a célula do meio ganha o bloco do meio na célula de cima, a do ar (o `Pegada.mestreY`), com a altura 1, e o desenho fica na altura dela
  (o dy do `CarroBlockEntity`); a prova é o `Frente2CTest.asPecasDoResgateTemOBlocoDoMeioNoChaoQueAObraFaz` (cada veículo da cena também na
  meia laje: 29 de 66 sem a célula do meio, todos peças baixas, e todos com o bloco do meio pela regra nova).

### Na conta (TrensTest, 07/10/2026, M4A1b)
- 10 testes (desde a revisão do M4A1b; o M4A1c só ajustou a contagem dos tipos e dos de trilho): os 15 de antes no mesmo lugar
  do enum e os 11 novos depois (12, com o vagão do metrô no fim; os de trilho, 7); o alcance 11; os novos com peso 0 na Mistura (o
  sorteio de cada lugar nunca os dá); em todo tipo de trilho, as rodas com o pé no topo do trilho, o meio na MEIA_BITOLA das
  Ruínas, a largura do boleto e o raio da ficha, os truques nos pivôs da ficha, os engates no passo (o corpo + 16) e o fundo
  sem os truques igual ao semRodas; as formas dos amassados de trem; o PNG de detalhes só nos sem vidro; todo pedaço de todo
  tipo, em 24 rumos e 3 rolagens, dentro do alcance; as pinturas (a companhia da linha, a carga da gôndola: minério 40%, sucata
  15%, nunca as duas; a ferrugem dos trens); os limites do Mecanismo. As medidas, as formas e o recuo da frente batida da
  locomotiva, o CarrosTest confere com os outros (19 testes, todos os tipos; o 19º, desde a revisão do M4A1c, só o vagão do
  metrô: nenhuma forma passa da caixa da colisão).

### Na conta (ComposicoesTest, 07/10/2026, M4A1b parte 2: os trens e o maquinário no mundo)
Em 5 mundos de 98 × 98 km (os sais do PlantaDoTerminalTest; o Rodovias de verdade, com os vulcões, num chão ondulado de
mentira; o último com valas de 5 de fundo a cada 640 blocos, para os aterros; os pesos dos estilos direto, desde a revisão da
terraplenagem de 07/10/2026: a planta do terminal lê o nó E da planta da metrópole, e esta lê os estilos; as contagens não
mudaram), 11 testes (os números depois da terraplenagem do
terminal, 07/10/2026: a fila de galpões só para nos limites de verdade, e o chão ondulado destes testes ganhou 62 galpões; antes,
633 galpões, 128 trens e 80 máquinas soltas):
- **as contagens:** 145 lugares, 695 galpões, **138 trens (0,199 por galpão) e 88 máquinas soltas, exatamente as da planta de
  cada lugar**; 1.508 veículos (~3,1 por 100 km², uns cem vezes menos que os carros só das rodovias);
- **as cenas:** parado 36, vagões soltos 9, descarrilado na garganta 41, sanfona 31, na linha 21 (**72 de 138 descarrilados,
  52%**); empilhadeira 45, reach stacker 21, auto de linha 22. De 2 a 14 veículos de trilho por trem (a maior parte de 4 a 11); 26
  trocas de cena (a cabeça da sanfona que não coube, 11; a sanfona sem lugar, 1; a garganta, 3) e 19 composições encurtadas;
- **os tipos:** locomotiva 149, fechado 262, tanque 187, gôndola 250, plataforma 240, contêiner de 20 pés 202 e de 40 pés 75,
  truque solto 55;
- **as rodas:** 1.718 pivôs de truque nos trilhos, todos no topo do trilho que a construção põe (o PlanoDaFerrovia, o dono da
  coluna): a maior diferença, 0,00 px; o maior afastamento do eixo, 0,003; todos em cima de trilho inteiro;
- **o giro na curva** (uma linha que vira para a direita, com o meio no vértice da corda de 1/4): o truque da frente +7,0 graus, o
  de trás −7,0 (ao contrário na volta); a roda do eixo da frente a 0,006 do eixo da via (sem o giro, 0,235);
- **nada encosta:** 7.593 pares de veículos do mesmo lugar, nenhum a menos de 0, nenhum nos lotes (menos as máquinas), e os 2.926 (2.946 antes dos pallets do ajuste do M4A1)
  carros das docas fora de todos e das pilhas de contêineres;
- **os carros das docas** (2.000 lotes sorteados, o armazém e o pátio de carga, nas quatro frentes): 69% de caminhões nos dois, 122
  pátios de carga com as vagas e as pilhas, nenhum veículo dentro de uma pilha;
- **a sanfona:** 31, com 165 veículos fora do trilho (50 de lado, 6 tombados ou capotados no pé do aterro) e 55 truques soltos; o
  canto mais longe a 14,6 do eixo; os 751 veículos da linha só no leito, fora das pontes, dos túneis e das zonas de passagem (20 além
  de cada uma); nenhuma das 224.144 colunas deles numa rodovia ou numa rua do terminal;
- **o bloco do meio:** os 1.508 com uma célula da coluna do meio acima do trilho e do cais (1.323 em cima da coroa de um trilho);
- **os contêineres:** 265 em cima das plataformas, com o fundo no piso delas (a menos de 1 px) e dentro delas;
- **a ordem dos chunks:** 208 chunks embaralhados num mundo novo dão os mesmos 291 veículos;
- **o custo de um lugar** (depois da planta do terminal e do perfil das linhas, que o chunk já paga): 48 medidas do chão cru (a
  maior, 196: no jogo, ~0,1 s) e de 1,7 a 3,1 ms de conta, uma vez.
Os chãos são de mentira: os números que valem saem do `/dd ferrovia carga` num mundo novo (os "postos" de cada lugar) e das fotos
(`/dd ferrovia ir` com os tipos dos trens, [[05-ferramentas-de-teste]]).

### Na conta (a via contínua, 07/10/2026)
- **Os trens na ferrovia** (ComposicoesTest): 1.758 pivôs de truque a até 0,41 px do topo do trilho que o modelo desenha (o truque
  apoiado nos eixos: o pivô na média deles), 7.258 rodas (os eixos de cada truque, nos dois trilhos, com o giro e a inclinação do
  truque) a até 0,29 px.
- **No metrô** (VagoesDoMetroTest): 632 pivôs a até 0,40 px, as rodas a até 0,04 px (antes, 2,18 px: a roda não seguia o degrau
  de 2 px; com a via contínua e o truque rígido, 1,34 px na ponta da estação).

### Na conta (VagoesDoMetroTest, 07/10/2026, M4A1c: os trens parados do metrô)
Nas 48 cidades de teste do metrô: 83 trens e 323 vagões, todos com o volume no ar do plano do metrô, os pivôs dos truques no
topo do trilho (0,000 px), nenhum encostado noutro; a tabela inteira está em [[11-o-metro]] ("Medido", "Os trens parados"). O
vagão em si (as medidas, as formas, as rodas na bitola, as faces no mesmo plano), o CarrosTest e o TrensTest, com os outros; e o
CarrosTest confere que nenhuma forma dele passa da caixa da colisão (de lado, 23,00 px; em cima, o vinco do teto leve a 60,30).

### Na conta (NoAeroportoTest e PaleteirasTest, 07/10/2026: os veículos de serviço do ajuste do M4A1)
- **Os modelos (1 bloco = 1 m), medidos no .bbmodel:** o caminhão da escada 7,50 x 2,50 m, a cabine 1,88 m; o trator 2,75 x 1,38
  m; a carreta 3,38 x 1,63 m, o estrado a 0,59 m; a paleteira 1,63 x 0,56 m, os garfos de 1,16 m, o timão de 1,19 m. A escada,
  pela conta do jogo: a plataforma a 2,51 m abaixada, 3,40 m com a lança a 8,26 graus e 3,79 m a 12; a frente dela a 3,95 m do
  meio do caminhão, erguida; o piso de nível. As faces pintadas no mesmo plano: 0 nos quatro (o TrensTest).
- **O pátio dos aeroportos** (24 aeroportos): 135 veículos (81 carretas, 35 caminhões da escada, 19 tratores) em 59 de 129
  posições; a tabela em [[12-os-aeroportos]] ("Medido").
- **As paleteiras** (40 terminais e 60 mercados de 2 mundos): 271 nos terminais (204 nos armazéns, 63 nos pátios de carga, 4 nos
  pórticos; 112 com o pallet nos garfos) e 28 em 26 dos 60 mercados; 197 ao lado de um pallet. Nenhuma dentro de algo do desenho,
  numa pilha ou encostada num trem, numa máquina, num caminhão, num carro ou noutra paleteira; a ordem dos chunks não muda nada.
- Os tipos do enum: os 15 da rua e 16 depois (os 11 do M4A1b, o vagão do metrô e os 4 de serviço, no fim): o TrensTest.

### Na conta (NoPosteTest e NaCalcadaTest, 07/10/2026)
- **O batido no poste:** nas 40 rodovias (135 km), 116 postes batidos e 44 com o carro (0,33 por km); na
  metrópole de raio 460 (26 km de rua), 43 e 22; nas 13 vilas (29 km), 43 e 17. Os outros ficam só com o
  poste dobrado. Ângulo médio 61 graus; hatch 32, sedã 19, picape dupla 14, picape 8, van 8, viatura 1,
  ambulância 1. Todos encostam no poste, com as rodas no chão, sem encostar em nada.
- **Na calçada:** na metrópole de raio 460 (51,3 km de calçada inteira), 305 motos e 138 bicicletas, uma a
  cada 116 blocos; nas 13 vilas (58,4 km), 162 motos e 324 bicicletas, uma a cada 120. Entre as margens das
  esquinas ficam 63% da calçada da metrópole e 58% da das vilas. No meio da quadra (os 30% do meio da
  calçada entre as ruas que cruzam), 41% e 49% (espalhadas por igual na quadra inteira, seriam 30%: as
  pontas junto da rua que cruza ficam de fora). Nenhuma no piso do mobiliário (sem essa conta, uma moto da
  metrópole caía no piso de um abrigo). Poses: moto no descanso 300, deitada 167; bicicleta deitada 462.
  (Essas medidas são da revisão, com um lugar a cada 90 blocos; o número de agora está no NaCalcadaTest, e a
  foto diz se é "de vez em quando".) ⛑ Antes da revisão (07/10/2026), o teste dividia só pela calçada entre as margens e dava uma a
  cada 105 e 144 blocos; contadas na calçada inteira, eram uma a cada ~390 e ~1.360 (132 e 43).
- No CarrosTest, 793 dos 3.124 veículos de estrada estão amassados (25%); 129 deles são os batidos no
  poste (a frente na forma do poste). Sem eles, 664 de 2.995 (22%).

### No jogo (rodada m4a-carros, mundos teste_m4a e teste_m4b, semente 20261003, 06/10/2026, antes do ajuste)
- Em volta da metrópole de (-2720, -4573), a até 600 blocos: 434 carros (250 nas ruas, 171 nas
  avenidas). As fotos estão em `docs/design/fotos/m4a/`.

### No jogo (rodada m4a-ajuste, mundo teste_m4d, e os retoques no teste_m4e, semente 20261003, 06/10/2026)
- Em volta da metrópole, a até 700 blocos: 455 veículos (258 nas ruas, 182 nas avenidas): hatch 126, sedã
  112, van 32, picape dupla 30, ônibus 29, picape 22, caminhões 20, moto 60, bicicleta 14, polícia 4,
  ambulância 4, bombeiro 2. Amassados 97 (21%), 35 pesados; 4 capotados; 2 engavetados.
- Em volta da vila de (-1625, -5331), a até 1.500 blocos: 365 veículos; 75 amassados (21%).
- As fotos estão em `docs/design/fotos/m4a-ajuste/`.

### O que as rodadas ensinaram
- **As portas abriam para dentro da cabine e sumiam:** no modelo, o X é invertido, e o sinal da
  rotação também ([[../aprendizados/o-modelo-invertido-inverte-a-rotacao]]).
- **Um carro da avenida ficou na praça do centro da metrópole:** a ponta da rua que chega no centro
  ganhou a margem da praça.
- **A ferrugem em manchas iguais pela lataria toda parecia pele de onça:** passou a começar embaixo e
  nas bordas, com escorridos ([[../aprendizados/a-mancha-grande-vira-pele-de-onca]]; o mesmo erro voltou nos
  aviões em 08/10/2026: [[13-os-avioes]], "O desgaste").
- **O vidro trincado parecia camuflagem:** ficaram 1 ou 2 impactos por vidro.
- **A lateral cobria a roda inteira:** entraram os arcos das rodas.
- **Na subida, o carro parecia "invertido, levitando"** (o dono, 06/10/2026): a inclinação estava com o
  sinal trocado, e o assentar passou a encostar o carro no asfalto de verdade. Depois, a revisão achou o
  sinal da rolagem do torto também trocado (uma roda no ar), que veio de uma fórmula de outra convenção
  ([[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]).
- **A revisão da conta** (06/10/2026) achou ainda: um terço dos batidos da avenida com o meio no
  canteiro; na fila, o veículo comprido depois do curto se sobrepunha (a folga não contava o comprimento
  do próximo). Os três estão corrigidos e testados.
- **Os testes dos amassados pegaram:** a chapa da ponta do capô que não recuava na batida leve; o
  para-choque da picape dupla (com a ponta de aço) e a placa, que viravam a ponta do carro.
- **A revisão dos modelos** (06/10/2026): o encosto do banco no plano do teto manchava o teto (agora acaba 1
  pixel abaixo); a mossa do lado nos painéis do baú levava a textura dele a 512 x 1024 (o baú não amassa dos
  lados, só a cabine); frestas de 1 pixel e peças de 0,25 pixel (a caixa de UV é calculada com a medida
  exata: a peça fina sai com uma lasca transparente).
- **O que o dono viu nas pranchas do ajuste** (07/10/2026): a porta do ônibus abria como a de um carro (agora
  dobra para dentro, em duas folhas); a frente dos compridos não mostrava a batida (agora quebra); a cruz
  vermelha no lugar do batimento; e a ferrugem da moto e da bicicleta, com os três graus.
- **Na rodada de fotos:** o filtro "frente=2" do `/dd ir_carro` não passava (o argumento é uma palavra: virou
  "frente.2"); os filtros de pose pegavam a bicicleta deitada (agora só os de quatro rodas); a viatura da
  delegacia nunca cabia na frente dela por causa do ponto de ônibus (agora tenta mais adiante).

### Na conta (NaRotatoriaTest, 07/10/2026: a rotatória do centro da metrópole)
| o quê | medida |
|---|---|
| 60 rotatórias (as metrópoles de raio 380 a 520 do teste; uma em quatro no relevo acidentado) | 89 carros no anel; rotatórias com 0, 1, 2, 3 e 4 carros: 13, 19, 16, 10 e 2; 8 bateram na ilha (a frente a até 0,85 bloco do meio-fio) |
| as rodas | a mais alta a 0,19 bloco do asfalto do anel; nenhuma dentro dele |
| a trava | nenhuma célula de carro na ilha, no meio-fio, na calçada ou em cima de entulho; nenhum par na mesma coluna; a mesma rotatória dá os mesmos carros |

### Na conta (NaBaseTest, 16/10/2026: as bases militares e os bloqueios militares)
- O `NaBase` (o gancho `Estrada.DEPOIS`) põe os veículos das bases e dos bloqueios militares das rodovias pela API `Militares` (a conta e
  os números em [[16-as-bases-militares]]): no mundo 11 do `ComposicoesTest`, 179 de 179 veículos das 26 bases montados, nenhum par na
  mesma coluna; nos 85 bloqueios das entradas, 200 militares e 426 civis da fila postos de 685 pedidos (395 antes da revisão de 16/10/2026, que troca pelo hatch o carro da fila que encostaria no da frente); a `Frota.daEstrada` da rodovia
  descarta o carro sorteado em cima da reserva do bloqueio militar (`BasesDoMundo.reservas`): 1.685 carros conferidos, nenhum em cima.

### Na conta (NoBloqueioTest, 16/10/2026, o M4A3)
- **Os bloqueios** (16 metrópoles sintéticas): 164 de 179 veículos planejados no mundo (92%; 40 da fila), nenhum par na mesma coluna,
  todos com a folga das rodas até 0,2; nenhum carro da Frota da rua encosta neles. Desde a revisão (16/10/2026): nenhum veículo com uma
  coluna no canteiro da avenida nem passando do meio-fio (0 de 164); 6 de 778 peças (cone, cavalete, barreira) caem numa coluna de um
  veículo do próprio bloqueio (a trava: até 2%), e no mundo o pedaço do carro fica no lugar delas (`Estacionar.livre`).
- **O pátio do presídio** (24 metrópoles, 9 presídios): o ônibus de presos em 7 (com as grades sempre), 38 viaturas, todos dentro do
  pátio. A pintura comum nunca liga as grades; a de presídio, sempre (500 sorteios).

### Na conta (NoTrilhoTest, 07/10/2026, o M4A1a)
- **O trilho:** em 400 rodovias de mentira cruzando uma linha reta (de 25 a 90°, num chão que sobe devagar, com a laje),
  42 veículos ficariam na via: 35 ficaram (de rodas no asfalto, com a célula do meio acima do trilho embutido) e 7
  saíram (virados, enterrados, de barranco ou baixos demais). Nenhum batido num poste que não nasce; as reservas da
  cancela entram nas da rodovia (mais de 400).


### A autoauditoria final da decoração parte 3 (13/11/2026): os consertos do Carros

Os itens da parte B da autoauditoria que são do Carros, cada um com a medida e a prova no `AutoauditoriaCarrosTest`:
- **O carro-forte arrombado só no pedaço de pé (B.2).** O `CarrosFortes.daRodovia` passa as cenas do plano (`doPlano`) pelo pedaço de pé da
  rodovia (`dePe`: a `Rodovias.faixaConstruida` pelo chunk do meio do carro-forte, a mesma conta do `Frota.perto`, do `Resgates.perto` e do
  `Busca4C2`). Antes, a cena nascia no pedaço da rodovia que entra na metrópole e não é construído (no lote, na calçada da beira) em 5 das
  37 cenas dos mundos 33, 88, 121 e 132 (13,5%; a medida da 2ª parte da 4C). A prova, nos mundos 33 e 88: 19 cenas no plano, saem as 3 de
  fora, e as 16 de pé são os mesmos objetos. A conta independente (a volta do integrador: o esperado usava o mesmo `dePe`): nenhum
  carro-forte que fica cai no lote de um prédio (2 das 3 que saem caíam); e o resto da cena, que o corte não olha, fica no pedaço de pé (a
  viatura de 0 das 2 e a porta arrancada de 0 das 16 fora dele: medido, sem trava).
- **A carroça descansando com a pega no chão (B.3).** A junta da caixa vai a `Calcada3C.JUNTA_DESCANSANDO` (-18,14°: a conta do .bbmodel no
  espaço do jogo acha -18,148, com as duas rodas no chão); antes, de -13 a -16°, a pega ficava de 0,9 a 2,2 px no ar. O dado de antes segue
  tirado (a cor, a madeira e a carga do molde não andam). Nas 221 descansando de 400 moldes, a pega a até 0,004 px do chão. ⛑ A volta do
  integrador (13/11/2026): a tombada e a sem roda que não cabem no lugar da de pé ficam DESCANSANDO NA RESERVA, e ali a junta era -14 fixa
  (a pega 1,8 px no ar); agora o `Calcada3C.descansandoNaReserva` (a mesma junta; na regra de antes, a de -14), e a vitrine da 3C (o
  `VitrineDa3C`) também. O `Calcada3C.naReserva` acha as da reserva pela mesma conta (as provas e a busca `/dd veiculos3c ir
  carroca_na_reserva`). A prova pelo mundo (as ruas das metrópoles e das 60 primeiras vilas dos mundos 11 e 22): 811 descansando, 99 delas
  da reserva (12%), todas na junta, a pega a até 0,004 px do chão; na regra de antes, as 99 em -14 (a pega 1,79 px no ar). No mundo da
  semente 20261003, nenhuma tombada, sem roda ou da reserva a até 24.000 da metrópole das rodadas (a busca): a foto é a da vitrine, a mesma
  pose (de pé, as duas rodas, a junta).
- **O sem rodas sem o para-choque no chão (B.4).** O `Amassado.frenteSemChao`, no sem rodas de rodas para baixo dos tipos de
  `PARA_CHOQUE_QUE_BAIXA` (o hatch, o sedã, a picape, a van, a picape dupla, a viatura e a ambulância), troca a leve (e a "b") pela nada e as
  quinas pela parede, na frente e na traseira: a leve baixava o para-choque 2 px e as quinas 1,5 px abaixo do fundo do sem rodas, onde o
  carro assenta (o desenho na conta do `LixaoDaVila4C2Test.maisBaixoDesenhado`; o pedido falava do hatch, do sedã e da picape, e da
  frente: a medida achou os 7 tipos e as duas pontas). Depois, nenhum desenho abaixo do fundo; a prova do limite: 56 combinações trocadas
  (o tipo, a ponta e a forma), 50.728 iguais (os outros tipos, as rodas, os aros, o virado, as outras formas e zonas). ⛑ A volta do
  integrador (13/11/2026): o `frenteSemChao` só rodava dentro do `Amassado.coerente`, e dois caminhos passavam por fora: o carro APREENDIDO
  do pátio da delegacia (o hatch, o sedã e a viatura velha, sempre sem rodas: o amassado do sorteio direto) e o carro BATIDO NA DEFENSA (a
  frente em parede ou em quina, posta depois do coerente). Agora os dois passam por ele (o `NoPatioDaDelegacia.semRodasNoChao` e o
  `Acrescimos3C.sortearRodovia`, sem sorteio; o camburão do pátio, de rodas, não). Sem sorteio não garante o pátio igual: a leve que vira
  a nada alonga a caixa do apreendido em 1 px, e o `Lugares.tentar` pode recusar um posto que antes aceitava e andar os de depois (a
  reverificação do integrador, 14/11/2026). Medido nos 50 pátios das cidades da amostra dos mundos 11 e 22: 49 iguais, 1 só com o amassado
  do apreendido mudado, nenhum andou (o `AutoauditoriaCarrosTest.oPatioDeApreensaoNoMesmoLugar` trava o 0). A prova pelo mundo, pelo
  `Estacionar.veiculosDoChunk`: nos mundos 11 e 22, os chunks dos pátios das cidades da amostra e uma grade de 128 em 128 das metrópoles
  (14.007 chunks: 83 sem rodas dos pátios e 976 dos outros lugares), nenhum desenho abaixo do fundo, também nos de duas rodas sem rodas
  (nenhum na amostra; a exceção deles saiu na reverificação) (na regra de antes, 2 apreendidos e 104 dos outros); o batido na defensa só sai no mundo de relevo (o chão de mentira dos testes não tem defensa): na semente
  20261003, a até 16.000 da metrópole das rodadas, 58 batidos, 7 sem rodas, todos na lista do chunk deles e nenhum abaixo do fundo (na
  regra de antes, 4 dos 7; o `Veiculos3CNasBuscasTest` do dev, que trava os dois: nenhum fora da lista do chunk, e o defeito na regra de
  antes). A busca `/dd veiculos3c ir carro_na_defensa_sem_rodas` acha os do jogo,
  com a forma da frente no texto: o mundo da conta do dev (o `VariedadeTest.mundo`) não bate com o do jogo aqui (o sedã batido que a conta
  põe perto de 6159, -9594 não está no jogo, e o pátio do hatch apreendido fica noutra altura; as fotos de 13/11/2026).
- **A célula do meio em cima da fita de pregos (B.6).** No `construir`, quando a célula do meio do carro está na `FITA_DE_PREGOS` da 4R, o
  bloco do meio sobe para a célula de cima da coluna do meio (`Estacionar.acimaDaFita`; o carro baixo, sem célula de cima, a do ar com a
  altura 1, o jeito da peça baixa da 2C), e a fita fica inteira debaixo dele; antes, o bloco do meio apagava a célula da fita (os 18 carros
  da fila com o meio numa célula dela, o `ViaEFita4C2Test`; o defeito era de antes da 4C: o laço central põe o bloco do meio sempre).
  ⛑ A volta do integrador (13/11/2026): a decisão do laço saiu para a conta pura `Estacionar.celulasDoCarro` (cada célula do carro no chunk:
  o bloco do meio ou uma parte; o `construir` usa ela), e o carro baixo com a célula de cima ocupada volta ao de antes (o bloco do meio na
  célula da fita): nenhum carro fica sem o bloco do meio (o desenho). A prova, nos 18 (11 altos e 7 baixos): com a célula de cima livre, a
  fita fica e o bloco do meio é um só, em cima; com ela ocupada, os 7 baixos no de antes e os altos em cima (a célula é deles); na regra de
  antes, na célula da fita. O `ViaEFita4C2Test` afirma os 18. Desde a reverificação (14/11/2026), a prova trava os dois ramos (o alto e o
  baixo, e o baixo com a de cima ocupada), a célula de cima é a primeira acima do meio (`mestreY + 1`), e a trava de antes do trilho é
  exercida: com o trilho na célula de cima, o alto fica sem o bloco do meio e o baixo volta à célula da fita; na regra de antes, com o
  trilho na célula da fita, nenhum.
- **O texto do `/dd veiculos2c ir mala_rigida` (B.7)** diz a mala como o mundo a põe, depois da troca da 2ª parte da 4C (`MalasDa4C2.trocar`:
  a rachada, a estourada, o estojo de violão). A prova (a volta do integrador): em cada mala nova dos destroços dos aeroportos dos mundos 11 e
  22, o texto da busca diz a coisa que o `Estacionar.miudos` põe no mesmo lugar, e "a troca" só quando a 2ª parte da 4C trocou.
- **O terceiro trilho (B.5)** sobe o nível do bloco nas caixas do `AutoDeLinhaDoMetro.caixasDoTerceiro` ([[11-o-metro]]). ⛑ A volta do
  integrador (13/11/2026): o desenho de antes punha o terceiro trilho no lugar do trilho de fora da via (de 11 a 13 px do eixo), e com o
  nível ele subia para cima do trilho e segurava as rodas do auto de linha (14 das 19 marcas, 92 recusas, os cones da passarela de 22 a 8).
  O desenho novo vai do lado de fora do trilho (o `AutoDeLinhaDoMetro.pecasDoTerceiroNaBeira`, as mesmas caixas do modelo: a peça mais
  perto a 13,0 px do eixo; antes, a 7,5), e o auto de linha fica nas 19 marcas, TODAS no deslize 0 (no main, 3 andavam 6 fileiras por causa
  do terceiro trilho de antes): 19 cones na passarela (eram 22: os 3 que voltaram à marca têm menos lugar firme em volta) e 38 na via (os
  mesmos). O B.5 fica atrás da `RegraDaAutoauditoria` das Ruínas (o nível 0) e da do Carros (as caixas e o nível de antes: desde a
  reverificação de 14/11/2026, o `pecasDoTerceiro` e o `caixasDoTerceiro` leem as duas, e o Carros sai como no main na regra dele); na regra
  das duas, a lista do main sai igual, auto por auto (o `AutoauditoriaCarrosTest`, a `AUTOS_DO_MAIN`). ⛑ A reverificação: o nível na rampa
  de descida ficava 2 px baixo (agora o `Metro4R.nivel` soma a meia rampa sem o sinal), e o desenho ganhou os retoques ([[11-o-metro]]); com o nível
  certo, o envelope do painel comprido do auto de linha inclinado (a 1ª marca, a 4,9 graus) pegava o isolador, e o `cubosNoMundo` passou a
  pôr o cubo em pedaços de até 4 px (`PEDACO`; na regra de antes do Carros, o envelope inteiro): os 19 seguem na marca, com os mesmos cones.
- **A memória dos testes (B.8).** O Carros guarda contas de mundo em mapas estáticos pela semente (a frota da cidade, o bairro, as cenas das
  frentes, os planos dos aviões, das quedas e das pistas de terra), que seguram as plantas e os volumes do mundo da classe de teste que os
  encheu; o `DevilsDenCarros.esquecerOMundo` solta a maioria, e muitas classes não o chamam, e os planos dos aviões, das quedas e das pistas
  de terra (`Avioes`, `Quedas`, `NasPistasDeTerra`) ninguém soltava. A `EsquecerDepoisDaClasse` (uma extensão do JUnit registrada sozinha:
  o `junit-platform.properties` e o `META-INF/services` dos testes) solta tudo depois de cada classe. A memória do executor (6.144 MB) e o
  `forkEvery` de 40 ficaram como estavam até a B1 da rota nova (28/11/2026), que achou quem prendia o mundo das Ruínas (o
  `IndustriasDoMundo.POR_MUNDO`) e baixou o executor para 3.072 MB, um só para as 68 classes ([[05-ferramentas-de-teste]], "A memória dos
  testes e os guardados por bytes"). Desde a revisão da B1 (29/11/2026), o `Frota.cidade` e o `NaCalcada.bairro` acham a rua na planta
  pela SEMENTE (o `Frota.temARua`): a planta que sai do guardado por bytes volta refeita com ruas novas, e quem guarda uma rua de planta (o
  `Bloqueio.t`, o `Barricada.t`) a compara com a nova; nenhuma conta nova compara ruas de planta pela referência.
- **A regra de antes (`RegraDaAutoauditoria` do Carros).** O B.2, o B.3, o B.4 e o B.6 ficam atrás dela, no molde das regras das frentes,
  e o B.5 atrás dela e da `RegraDaAutoauditoria` das Ruínas: as provas de antes do Carros (as digitais dos militares, as frotas sem a queda,
  as rodovias de antes, as variações, o auto de linha e a fita) rodam nas duas, pela `NaRegraDeAntesDaAutoauditoria` (uma extensão do JUnit
  registrada sozinha, do `BeforeAll` ao `AfterAll` de cada classe); o `AutoauditoriaCarrosTest`, a prova dos consertos, roda com eles (e
  começa e termina com as contas guardadas esquecidas). O 1º build inteiro, sem a regra, reprovou 10 casos dessas quatro classes: o sem
  rodas da fila civil dos bloqueios e das frotas mudou de forma (o B.4). ⛑ A volta do integrador (13/11/2026): os recursos de teste do Carros
  (o `junit-platform.properties` e o `META-INF/services`) vão também para o classpath de teste do dev (o `dev/build.gradle` põe a saída de
  teste do Carros nele), e a extensão punha o medidor e as buscas do dev na regra de antes do Carros (o B.4 cego no limite duro dos
  veículos de ficha idêntica). Agora ela só vale nas classes do pacote `com.devilsden.carros`, e o `VariedadeTest` confere, antes de cada
  medida, que as três regras (o Carros, as Ruínas e a decoração) estão com os consertos.

## O loot nos veículos (a L2 da Alpha jogável, 20/11/2026)

O dono: "carros, motos, caminhões, aviões, etc. Ou seja, qualquer tipo de veículo pode ter loot dentro dele"
(`docs/design/03-alpha-jogavel.md:68-74`). O pacote 1 da L2 fez o clique e o contêiner dos carros, dos de serviço, do ônibus, dos
caminhões, da moto e dos militares; o pacote 2 (20/11/2026), o avião por seção, os trens, os contêineres de veículo, as máquinas, as peças
que guardam e os miúdos que vasculham: **79 dos 142 tipos guardam**, e os 63 fora não têm um dentro. A
tabela por tipo (os compartimentos, os cortes, as chances, a razão de cada um que fica fora) está na lista da frente,
`docs/design/estudos/alpha-jogavel/lista-l2.md`; as tabelas do loot, no doc do loot da Alpha (o 22,
[[22-o-loot]]). Tudo além das palavras do dono é **proposta do agente**.

### Como funciona (o pacote `com.devilsden.carros.loot`)
- **O clique** (`AbrirVeiculo`): o `use` do bloco do meio e o dos pedaços (o pedaço acha o meio pelo `acharMestre`: só os chunks
  carregados) levam o ponto clicado ao `CompartimentosDoVeiculo.doClique`. O ponto vai ao espaço do modelo pela pose da ficha
  (`Postura.matriz`: o rumo, a inclinação, a rolagem; a conta da `Pegada`), e o z dele, em pixels do meio, contra o **corte** do tipo diz
  **por trás** (o porta-malas, a caçamba, o baú, a rampa) ou **pela frente e pelo lado** (a cabine, o porta-luvas, o banco). O corte é o
  começo do trecho de trás do perfil, com pelo menos meio bloco de traseira (o hatch em 21, o sedã em 18, a picape em 6); nos de caixa
  inteira, a metade de trás (0); no caminhão-tanque, o fim da cabine (atrás é o líquido). O tipo de um compartimento só abre de qualquer
  lado (o salão do ônibus, a cabine do jipe e do helicóptero). Sem compartimento, o clique passa e a mão faz o de sempre; o cliente faz a
  mesma conta pela ficha que tem, e o braço mexe só quando há o que abrir.
- **Os acessórios mudam o compartimento:** a picape dupla com a capota (o porta-malas) ou com o xadrez (o camburão: a tabela da
  viatura); o caminhão aberto com os caixotes ou a lona (a carga); a moto com o baú (o bauleto) ou o baú de entrega; o caminhão militar
  com o shelter.
- **O plano** (`PlanoDoLoot`): nas 4 linhas do `Estacionar` onde a ficha nasce (o laço dos carros do chunk, a peça baixa da 2C e as duas
  do `colocar`), o `planejarLoot` (a semente do mundo) grava, por compartimento, a tabela da `TabelasDoLoot` (as Ruínas, a L0) e a semente,
  ou o vazio: a chance do tipo (de 15 a 45%) com o estado da ficha (a tampa já aberta na geração: aquele compartimento vazio, e só ele;
  uma porta aberta ou faltando, a 0 ou a 1: 30 pontos a menos em todos, nunca abaixo de 1/5; o destroço sem as rodas: no máximo 7%). ⛑
  21/11/2026 (a revisão independente da Alpha): o código tirava os 30 pontos também com a tampa aberta; agora segue a lista. A semente é a do mundo e a da
  posição do bloco da ficha, com os sais da faixa da L2 (`0xA1FA_1201`, `_1202`, `_1203`): **nenhum sorteio da geração anda, e
  nenhuma digital muda**. O veículo de antes da L2 (a ficha sem a etiqueta) planeja na primeira abertura, pela mesma conta. O lugar (a
  viatura na delegacia, o militar na base) não chega às 4 linhas: a lista, seção 6.
- **A ficha** (`CarroBlockEntity`): o loot (`LootDoVeiculo`) fica na etiqueta `loot`, um compartimento por chave, com a tabela na chave
  `LootTable` e a semente na `LootTableSeed`, como o jogo (o censo da L0 conta a ficha "com tabela" por elas), ou, depois de aberto, os
  `Items`. **A etiqueta vai ao disco e nunca ao cliente:** o `getUpdateTag` (o que o jogo manda no pacote do chunk,
  o `ClientboundLevelChunkPacketData`, e na atualização, o `ClientboundBlockEntityDataPacket`) escreve só a ficha do desenho. ⚑ Antes da L2 ele era o `saveWithoutMetadata`, a ficha inteira.
- **A tela** (`ContainerDoVeiculo`): um contêiner nosso por jogador que abre, com os itens do compartimento (dois jogadores no mesmo
  porta-malas veem a mesma lista). Vale até **8 blocos do ponto clicado**, guardado ao abrir, e não do bloco da ficha: o
  `Container.stillValidBlockEntity` do jogo mede até o bloco, e o `ContainerOpenersCounter` procura o jogador numa caixa de 5 blocos em
  volta dele (o código do jogo, pelo `lab/fonte_mc.py`); na traseira do ônibus e do caminhão-baú, a tela abriria e
  fecharia no tique seguinte. Os sons de abrir e de fechar (o `SonsDosMateriais` do núcleo com o material `CHAPA`; hoje o do barril, até a
  S0) e os eventos `CONTAINER_OPEN` e `CONTAINER_CLOSE` (a escuta da criatura) saem do ponto. A tela do jogo pelos lugares: 5 o funil, 9 o
  3 × 3, 18 e 27 o baú de 2 e de 3 fileiras. O título da tela é traduzido (desde 21/11/2026, a revisão independente: antes ia fixo em
  português): a chave do título no `en_us.json` e no `pt_br.json` do Carros. Na abertura, o sorteio: o `LootTable.fill` com o contexto CHEST, a origem no ponto e o
  jogador (a sorte), uma vez só.
- **O sinal do "já vasculhado":** abrir o compartimento atrás da tampa (o porta-malas, a caçamba, o baú, a lona, a rampa; na moto, o
  banco) passa a ficha à porta aberta 2: o desenho que já existia mostra a tampa aberta, sem animação, e a colisão não muda (a `Pegada`
  não lê a porta). Só se nenhuma porta estava aberta (a cena da geração fica) e a traseira não está amassada pesada (a regra do
  `Amassado.coerente`). O desenho é o do `aberturaDaTampa` (desde 22/11/2026, a B5): o hatch do teto cortado não levanta a meia tampa,
  e o hatch com o teto pesado fica com a tampa fechada.
- **Quebrar derrama** (`BlocoCarro.onRemove`): o compartimento fechado sorteia antes, sem o jogador, como o baú do jogo, e tudo cai no
  chão antes de os pedaços saírem. O `/setblock` no bloco do meio, no modo replace (o padrão), esvazia sem derramar (a ficha é
  `Clearable`; desde 21/11/2026, o veículo de antes da L2 também: a ficha sem plano fica com o loot vazio); o `/setblock ... destroy`
  quebra o bloco (o `destroyBlock`) e derrama, como o baú do jogo. Num pedaço, e no `/fill` sobre o veículo, o comando derruba o
  veículo inteiro (o pedaço trocado derruba o bloco do meio) e ele derrama; para limpar sem derramar, esvaziar antes as fichas (o
  `clearContent`), como faz a vitrine do dev. ⛑ 21/11/2026 (a revisão independente da Alpha): o doc dizia que o `/setblock` e o `/fill`
  nunca derramavam.
- **O dev** (`ComandosLootVeiculos`, `/dd loot veiculos`): `vitrine X Y Z [cheia]` (um de cada tipo do pacote 1 e as variações dos
  acessórios), `provar X Y Z NOME` (cada um por trás e pela frente, como o clique), `abrir POS tras|frente NOME` (o abrir da estação),
  `tela NOME`, `fechar`, `ver POS tras|frente DIST` (a câmera do sinal), `quebrar POS NOME` e `medir RAIO NOME` (a chance nos veículos
  dos chunks carregados). Os GameTests em `GameTestsL2`.

### O pacote 2: o avião por seção, os trens, os contêineres, as máquinas, as peças e os miúdos (20/11/2026)
- **Tudo no `CompartimentosDoVeiculo.de`** (o clique, o plano, a etiqueta, a tela, o sinal e o derramar do pacote 1 servem a qualquer tipo):
  a regra é a mesma, entra todo tipo que tem um dentro. A cabine desenhada fechada conta, com ou sem o bit de porta (a da escada de
  embarque, do rebocador, da escavadeira, da pá carregadeira, do fora de estrada); a carga fechada que o acessório põe também (as malas da
  carreta e da esteira, as caixas da paleteira e do auto de linha do metrô, o contêiner de porão e o pallet da carreta, o bauleto e os
  alforjes da moto da polícia, a caixa de entrega da bicicleta depenada).
- **O avião por seção e pela altura:** cada seção é uma ficha, e o clique num pedaço cai na seção DONA da célula (o `acharMestre` com a
  `Montagem.ganha`, a mesma regra da geração): o compartimento é o dela. Nos jatos (o médio, o regional e o largo), o y do clique no modelo
  (do eixo da fuselagem: a seção de avião não tem o assento) contra o **piso** da cabine (o `CompartimentosDoVeiculo.piso`: −8, −9 e −10 px,
  os `SOLEIRA` dos modelos) escolhe a zona `BAIXO` (o porão: 18 lugares no nariz, 27 nos tonéis e na cauda) ou `CIMA` (a cabine no nariz, o
  bagageiro de mão nos tonéis, a cozinha de bordo na cauda). O tonel da asa só tem o de cima (embaixo, a caixa da asa e o trem); o
  turbo-hélice não tem porão sob o piso (um compartimento por seção, de qualquer lado); o teco-teco e o bimotor, a cabine. As asas, a
  deriva, o profundor, o motor e a cauda do teco-teco e do bimotor ficam fora. O destroço e o queimado (a ferrugem 4 e 5) ficam com no
  máximo 7%, como no pacote 1.
- **Os trens e os contêineres:** a cabine da locomotiva pela frente (o corte −92, o fim da cabine; atrás, a casa de máquinas); a carga do
  vagão fechado e o salão do vagão do metrô de qualquer lado; o contêiner de 20 e o de 40 pela porta de trás (o último bloco e meio), com o
  sinal da tampa (a porta passa à aberta). O vagão-tanque, a gôndola e a plataforma ficam fora.
- **O aberto pelo acessório** (o `Compartimento.aberto`; a regra do dono, o aberto é o vazio): o compartimento que o acessório desenha
  aberto nasce vazio: as folhas abertas e a porta de correr aberta da ambulância de caixa, o `conteiner_aberto`, a `caixa_aberta`, a
  `lateral_rasgada` do carro-forte e, no pacote 1, o `van_armario_aberto` da ambulância e a porta do xadrez e a do shelter abertas, no chão
  ou ARRANCADAS (o veículo sem nenhum dos bits da porta: o `semPorta` liga o próprio acessório na máscara). O carro-forte `queimado` é
  destroço. A conta é do `PlanoDoLoot.chance`; nada da geração muda.
- **Os miúdos que vasculham** (`MiudosQueGuardam`, o `BlocoMiudo.use`): 12 dos 20 miúdos guardam (as malas, as bolsas, os carrinhos de
  bordo, a caixa de isopor, o malote, o estojo de violão), cada um com a tabela do vasculhar do papel (`vasculhar/roupa`, `comida`, `geral`,
  `remedio`) e a chance de 25 a 45%; o clique chama o `Vasculhar.usar` das Ruínas: solta até 3 pilhas e passa à forma aberta do desenho, ou
  marca no anexo do chunk (a mala de bordo e o carrinho enterrado não têm forma aberta). A forma que já é aberta, murcha, estourada ou
  espalhada é o vazio pelo desenho: a marca primeiro, e o clique dá "Já foi revirado." sem sortear (o mesmo jeito do `UsoDaMobilia` da
  decoração). A regra sai do nome do registro (lida na primeira vez: no construtor o bloco ainda não tem nome). Os 12 entram na tag
  `devilsden_ruinas:vasculhaveis` (o `data/devilsden_ruinas/tags/blocks/vasculhaveis.json` do Carros): o censo da L0 os conta.
- **O dev** (o `LootVeiculosPacote2`, registrado no `ComandosLootVeiculos`): `vitrine2 X Y Z [cheia]` e `provar2 X Y Z NOME` (os 64 itens do
  pacote 2 em grade: 8 colunas de 16 blocos, linhas de 28; a seção de avião com o fundo das caixas no chão; cada um por trás e pela frente,
  ou por baixo e por cima), `aviao RAIO NOME [cheio]` (as seções dos aviões do mundo, até 16 células de cada uma clicadas pelo caminho do
  pedaço: a dona e o compartimento dela) e `miudos X Y Z NOME` (40 de cada miúdo: o 1º e o 2º clique e as formas vazias).

### Na conta e no jogo (a L2, o pacote 1)
- `CompartimentosDoVeiculoTest`: os 23 tipos do pacote 1 em 5 rumos (os 4 e o torto de 37°), de rodas e capotados: o clique atrás da
  traseira abre o de trás, o do lado da frente abre o da frente; o rumo gira o lado (o rumo 0, a frente para o sul); os acessórios; os
  fora (a bicicleta, o caça, o reboque) e os do pacote 2 não abrem.
- `PlanoDoLootTest`: toda tabela é um id da `TabelasDoLoot` e cabe na tela; a chance de 15 a 45%, e a média de 20.000 lugares bate
  com ela; o estado esvazia; a semente é do lugar; os sais são da faixa.
- `FichaSemLootTest`: a ficha do disco tem o loot com a `LootTable`; a do cliente (o `getUpdateTag`) não, e o resto é igual; o
  `clearContent` do veículo de antes da L2 deixa o loot vazio (nada a derramar).
- `TitulosDosCompartimentosTest` (21/11/2026): o título de toda tela é a chave `devilsden_carros.compartimento.<o título sem acento>`
  (o `Compartimento.chave`), e todos os 27 títulos dos dois pacotes estão no `pt_br.json` (o título do código) e no `en_us.json` (a
  proposta em inglês); nenhuma chave sobra, e nenhum `Component.literal` volta ao pacote do loot.
- `GameTestsL2` (no trem): a traseira do ônibus e a do caminhão-baú abertas com o jogador a mais de 5 blocos do bloco da ficha ficam
  abertas 10 s, e longe do ponto a tela fecha; o pacote sem o loot; quebrar derrama.
- A rodada `alpha-l2` (o mundo `teste_alpha_l2`): a seção "O que foi medido" do doc 22.

### Na conta e no jogo (a L2, o pacote 2)
- `CompartimentosDoVeiculoTest` (4 testes novos): os fora são só os sem um dentro (63 de 142: 25 seções de avião, 27 peças, 5 máquinas, o
  tanque, a gôndola, a plataforma, a bicicleta, o caça e o reboque); o avião pela altura (2.070 cliques: as 23 seções que guardam, 5 rumos,
  3 inclinações, 3 pontos ao longo; a seção de cabeça para baixo abre o porão por cima); os trens, os contêineres, as máquinas e as peças
  por trás e pela frente, com e sem o acessório; e 1.420 cliques do pacote 2 em 5 rumos, de rodas e capotados.
- `PlanoDoLootTest.oAbertoPeloAcessorioEsvazia`: o acessório aberto (e a porta arrancada) dá a chance 0 e nunca sorteia a tabela; a
  porta fechada, a do tipo; o carro-forte queimado, 7%. A tabela de todo compartimento é da `TabelasDoLoot` e cabe na tela (642
  compartimentos com os acessórios).
- `MiudosQueGuardamTest`: os 20 miúdos do `BlocosCarros` estão numa das listas (12 guardam, 8 fora); a tabela é uma do vasculhar (até 3
  pilhas); a forma que ele vira é uma das vazias; a tag tem os 12.
- `GameTestsL2` (no trem): a cabine da locomotiva, a porta do contêiner de 40 e a carreta de contêiner abertas com o jogador a mais de 5
  blocos da ficha ficam abertas 10 s; o tonel do jato médio abre o porão (27) por um pedaço de baixo e o bagageiro de mão (18) por um de
  cima; os miúdos vasculham uma vez.
- A rodada `alpha-l2p2` (o mundo `teste_alpha_l2p2`, o roteiro `mods/dev/roteiros/alpha-l2p2.txt`, 20/11/2026): a vitrine2, as telas de
  10 s, o jato médio clicado por célula, os miúdos e a chance no pátio do aeroporto, na seção "O que foi medido" do doc 22.

### Na conta e no jogo (a B5 dos ajustes da Alpha, 22/11/2026)
- **A medida do .bbmodel e dos PNG** (a mesma conta do `TampaPresaNaDobradicaTest`, num script de rascunho): no main, o HATCH ficava a 9 px
  da dobradiça nos 3 vidros (o vidro é um plano e não conta como sólido) e o HATCH_SEM_TETO a 9 px sempre; os outros 23 tipos com a tampa
  que abre encostavam (0 px) na forma normal. Com a moldura, o HATCH encosta (0 px, a chapa e a moldura numa ilha só) nas formas da
  traseira 0, 1 e 5 e do teto 0, 1 e 5; no teto pesado ficaria a 3 px (afundado) e a 1 px (torto): a linha do `aberturaDaTampa`. A
  conta em todas as formas achou a picape dupla com a traseira leve a 1 px (a tampa solta conhecida) e a picape a 0,02 px (dentro da folga).
- **O hatch do teto cortado** sai do gerador igual byte a byte (o `.bbmodel` e os 7 PNG); só a abertura 0 muda.
- **No jogo** (o roteiro `mods/dev/roteiros/ajuste-b5.txt`, um mundo novo `teste_ajuste_b5`, a semente 20261003): a vitrine do pacote 1
  do `/dd loot veiculos`, três fichas trocadas pelo `/data merge` (o hatch sem vidro, o do teto cortado e o fechado), o `provar` e o
  `abrir` (o sinal da tampa pelo caminho do clique) e as fotos no modo espectador. O ANTES (o main, num worktree à parte no commit de antes
  da mudança) mostra a chapa solta atrás do teto (de cima, o vão escuro entre o teto e a chapa; de lado, só o plano do vidro a liga) e a
  meia tampa do sem teto no ar; o DEPOIS, a moldura ligando o teto à chapa e o sem teto com a meia tampa no lugar. As pranchas (o contraste
  puxado): `docs/design/estudos/alpha-jogavel/ajustes-22-11/b5-hatch-aberto.jpg`, `b5-de-perto.jpg` e `b5-sem-teto-e-fechado.jpg`.

## Onde quebra, e como se percebe

- **Um carro na ilha da rotatória, no meio-fio, na calçada de fora ou com uma roda no ar no anel:** a regra das zonas da
  Rotatoria mudou de um lado só (o plano das colunas e a trava do NaRotatoria leem a mesma `Rotatoria.coluna`) ou a suspensão
  da Frota mudou. O NaRotatoriaTest pega (as células e as folgas das rodas de 60 rotatórias).
- **Um carro em cima do trilho fora da passagem de nível, ou apagando o trilho embutido:** o NoTrilho não viu o trilho
  (ele olha os de PassagensDaRodovia, a até 16 da rodovia) ou a célula do meio desceu (a Pegada). O NoTrilhoTest pega; o
  Estacionar não põe a célula do meio num bloco da via (a trava: o carro fica sem o bloco do meio, invisível).

- **Nenhum veículo:** o mundo já existia antes do mod (só nasce veículo em chunk novo).
- **Veículo invisível, mas com colisão:** o modelo não carregou. O log diz quantos foram lidos (15) e
  o erro do que não abriu.
- **Veículo cortado na divisa de dois chunks:** algo na Pegada ou na Frota passou a depender da ordem em
  que os chunks nascem. Só a conta pode decidir.
- **Veículo flutuando ou enterrado:** o chão deixou de seguir a regra do meio bloco da Estrada, ou a
  seção do tipo (a moto, o teto afundado) não bate com o modelo. Na pista coberta de areia, o carro meio
  enterrado é de propósito.
- **Uma roda no ar no batido da subida:** o sinal da rolagem (Frota.carroCom; o teste da subida pega).
- **A forma amassada não aparece:** a ficha pede uma forma que o modelo não tem (o TipoDeCarro.formas e o
  amassados.PERMITIDAS andam juntos) ou o gerador não rodou. O CarrosTest confere as formas e os recuos (e,
  na frente reta, que toda forma tira o para-choque do lugar e que a caixa da frente chega até ele).
- **O para-choque solto atravessa o veículo da frente ou o mobiliário:** o TipoDeCarro.avanco não é o do
  modelo (rode `python lab/tipos_java.py TIPO`; o CarrosTest confere pelo .bbmodel). Apontando para o céu
  ou enterrado: o Amassado.frenteSemChao (o virado e o sem rodas ficam com a frente do poste).
- **A folha da porta do ônibus abre para fora ou some no batente:** o sinal do TipoDeCarro.giroDaFolha ou a
  dobradiça da folha no modelo (o CarrosTest confere com a conta do jogo).
- **A faixa (o baú) sumiu e aparece o buraco:** falta a 4ª passada ou a `<tipo>_pintura2.png`.
- **O trem flutua ou afunda na via:** o chão dele não é o topo do trilho (o lugar soma o `TOPO_DO_TRILHO` ao lastro) ou a
  bitola mudou nas Ruínas sem gerar os modelos de novo (o TrensTest pega a roda fora do trilho). Desde a via contínua o topo do
  trilho é o `ObrasDoTrilho.topoDoLastro`, a mesma conta do modelo: o ComposicoesTest compara os pivôs e as rodas (com o truque
  inclinado) com o topo da laje do modelo de cada dono.
- **Uma roda dentro do trilho onde a rampa muda:** o truque sem a inclinação (a ficha sem as tags `inclina0`/`inclina1`, o
  CarroRenderer sem o xRot, ou os eixos do `Trens.eixosDoTruque` diferentes dos do modelo: o TrensTest pega).
- **Um trem ou uma máquina a mais ou a menos num lugar:** uma cena sem reserva (o `asContagensDeCadaLugarSaoAsDoTerminal` compara
  com a planta do terminal); o `/dd ferrovia carga` diz se os postos conferem.
- **Um veículo da ferrovia invisível, mas com colisão:** o bloco do meio não achou célula (a coluna do meio só no trilho ou no
  cais); o `oBlocoDoMeioTemLugarAcimaDoQueOApoia` confere a conta, e o Estacionar só usa a camada do lastro como última saída.
- **Um vagão encostado noutro, num lote ou num caminhão da doca:** o teste dos eixos separados (`Trens.Caixa`) não viu algo (o
  `nadaEncostaNemNosLotesNemNosCaminhoes`).
- **O vagão da sanfona flutuando ou enterrado:** o chão de verdade não é o cru (a cratera, a ravina, que o `Trens.Chao` não vê) ou a
  regra do talude da Estrada mudou.
- **O truque reto na curva, ou girado para o lado errado:** o sinal mora no Mecanismo e no `Trens.giro`; o
  `oGiroDosTruquesSegueOTrilhoNaCurva` pega pela roda.
- **A chapa mostra, de fora, a pintura de dentro (ou as duas brigam):** um plano com as duas faces pintadas (o plano dos trens
  pinta uma face só: `_trem.painel` e `_trem.chapa`).
- **O truque torto ou a porta do vagão não volta:** a parte não partiu da pose do arquivo (`resetPose` no `CarroRenderer`); as
  partes são as mesmas para todos os veículos do tipo.
- **A plataforma da escada fora da porta, ou a escada flutuando sobre o caminhão:** a conta do `NoAeroporto` (o pivô, o
  comprimento, o repouso) deixou de ser a do modelo; o `aContaDaEscadaEADoModelo` pega pela conta do jogo.
- **Uma paleteira dentro de um pallet ou de uma parede:** o desenho mudou depois da conta guardada (os volumes e as paleteiras
  são guardados pela semente; reabra o mundo) ou o `Paleteiras.cabe` deixou de olhar o térreo; o PaleteirasTest confere.
- **O vagão sem os detalhes (a textura rosa e preta):** o tipo sem vidro perdeu o `_detalhes_inteiro.png`, ou ganhou um
  `_detalhes_trincado.png` velho (o jogo então procura os três).
- **Textura trocada no veículo (o vidro no capô):** o gerador mudou a caixa de UV e o jogo leu o
  `.bbmodel` antigo, ou o contrário. Rode o script de novo e reabra o jogo.

- **A tampa aberta boia atrás do veículo (o porta-malas levitando):** a parte sólida da tampa não chega à dobradiça (o pivô do
  `porta_malas`): só um plano a liga (o vidro), ou um amassado a tirou do eixo (a ponta batida, o teto pesado). O
  `TampaPresaNaDobradicaTest` pega, por tipo, vidro e forma; a conta de antes da B5 media só a forma normal.
- **A tela do porta-malas ou do baú abre e fecha sozinha (a traseira do ônibus, do caminhão):** o contêiner voltou a medir até o bloco
  da ficha, ou alguém trocou o `ContainerDoVeiculo` por um contêiner do jogo com o `ContainerOpenersCounter`. O `GameTestsL2` pega (os 10 s).
- **Os itens e as tabelas dos veículos aparecem no cliente (o pacote do chunk maior, o F3):** o `getUpdateTag` voltou a ser o
  `saveWithoutMetadata`. O `FichaSemLootTest` pega.
- **O clique no porta-malas abre a cabine (ou o contrário):** o corte do tipo, ou o sinal do rumo na `Postura`. O
  `CompartimentosDoVeiculoTest` pega (os 5 rumos e o rumo 0 com a frente para o sul).
- **O clique na barriga do avião abre o bagageiro de mão (ou o porão abre por cima):** o piso da seção (o `PISO` do
  `CompartimentosDoVeiculo` deixou de ser o `SOLEIRA` do modelo) ou a origem da seção saiu do eixo da fuselagem. O
  `CompartimentosDoVeiculoTest.oAviaoPelaAltura` pega; no jogo, o `/dd loot veiculos aviao` diz a dona e o compartimento de cada célula.
- **Um miúdo aberto dá loot de novo, ou a mala fechada responde "Já foi revirado.":** as formas vazias do `MiudosQueGuardam` deixaram de
  ser as do desenho (os geradores `lab/gera_miudos_*.py` e o `lab/gera_destrocos.py` mudaram a ordem das formas). O `MiudosQueGuardamTest` e
  o `GameTestsL2.osMiudosVasculhamUmaVez` pegam.

## O que conferir antes de mexer

- **Quantos e onde:** as constantes de Frota (o espaço por via, as chances, a margem da praça), a
  Mistura (os pesos por lugar), Vagas (a lotação), NoPoste (os ângulos; a chance do poste batido é do
  PostesDeLuz das Ruínas) e NaCalcada (o espaço, a margem da esquina, a moto ou a bicicleta). Confira pelo
  `/dd carros` e pelas fotos (`/dd ir_carro`, com os filtros por tipo, pose e amassado; no_poste e
  na_calcada).
- **As medidas de um tipo:** o modelo (lab/veiculos/ ou o gera_carros.py) e o TipoDeCarro andam juntos:
  rode `python lab/tipos_java.py TIPO` e o CarrosTest (nos trens, também o TrensTest).
- **A bitola:** mora no `GeometriaDoTrilho.MEIA_BITOLA` das Ruínas; mudou, gere os trens de novo (`lab/veiculos/_trem.py` lê
  de lá) e rode o TrensTest.
- **A textura dos trens:** cada peça nova custa linhas; meça (o tamanho dos PNG) antes de dar por terminado: o orçamento dos
  tipos novos é de uns 50 MB.
- **Uma forma de amassado:** o FORMAS do amassados.py e o Amassado.java (os índices e o RECUO) andam
  juntos; a frente reta, o FRENTE_RETA do amassados.py e o TipoDeCarro.frenteReta (com o avanço de cada
  forma, que o lab/tipos_java.py imprime). Cada forma nova custa
  textura: o ônibus usa 485 das 512 linhas (07/10/2026), e passar de 512 dobra a memória dele.
- **O que abre:** a dobradiça é o "origin" do grupo; o quanto abre, o TipoDeCarro.abertura e o
  tampaDeLado.
- **O M4b (abrir e procurar o loot) e o M4c (a sucata)** entram no bloco do meio (o clique e o
  quebrar) e na ficha (o que já foi aberto).
- **O trilho (M4A1a):** o NoTrilho e a PassagensDaRodovia são só geometria e o greide da rodovia (plano §3.11): nunca
  pedir o perfil do trilho daqui (o custo da rodovia inteira). Os trens do M4A1b ficam fora do NoTrilho (são da via): vêm do
  `Composicoes`, que pede o perfil só das linhas do lugar.
- **Os veículos de serviço (o ajuste do M4A1):** a escada do caminhão e a conta dela (o pivô, o comprimento, o repouso, o fundo
  da plataforma: as constantes do topo de `NoAeroporto`) andam juntas com o `lab/veiculos/escada_de_embarque.py`: mudou um, rode
  o NoAeroportoTest (a conta do jogo no .bbmodel). As chances e as distâncias do lugar são as constantes do topo de `NoAeroporto` e
  de `Paleteiras` (proposta do agente); a paleteira lê os pallets do desenho (`Logistica`, das Ruínas): um lugar novo de pallet
  entra lá, e ela o acha sozinha.
- **O vagão do metrô (M4A1c):** a largura e o alto moram no vão do metrô ([[11-o-metro]], "O vão do vagão"): mudou o modelo,
  rode o `python lab/tipos_java.py vagao_do_metro`, o CarrosTest (nenhuma forma fora da caixa: a trava só vê a caixa), o
  TrensTest e o VagoesDoMetroTest (o volume contra o plano). As portas e as
  pontas são acessórios: um acessório novo muda os bits dos que vêm depois na ordem alfabética (a ficha guardada nos blocos
  muda de sentido).
- **Os trens no mundo (M4A1b):** as chances e as distâncias são as constantes do topo de `Composicoes`, `Sanfona` e `Maquinas`
  (proposta do agente); a contagem é da planta do terminal (nunca sortear trem aqui). O topo do trilho é o da construção
  (`Trens.topoDoTrilho`, pelo `ObrasDoTrilho.topoDoLastro`), nunca o `Frota.degrau`. Um truque novo nos modelos (os eixos) muda o
  `Trens.eixosDoTruque` junto (o TrensTest confere). Um tipo de trilho novo precisa da ficha do trilho (o passo, os pivôs) e entra na
  `Composicoes.compor`. A ordem do sorteio (a cena e a composição de cada trem, depois as máquinas) muda tudo o que vem depois:
  medir de novo (o ComposicoesTest) e trocar os números do Medido.

- **Os militares (M4A4):** o modelo (`lab/veiculos/`) e a ficha andam juntos (`python lab/tipos_java.py jipe caminhao_militar blindado
  helicoptero caca`; o MilitaresTest, o CarrosTest e o TrensTest). Uma camuflagem nova é mais uma entrada no `VARIANTES` do
  `_militar.py` e o `Pinturas.CAMUFLAGENS` junto (o MilitaresTest confere os PNG). Um acessório novo muda os bits dos que vêm depois
  na ordem alfabética (a ficha guardada nos blocos muda de sentido). O helicóptero e o caça não passam da régua dos 10 m (o raio).

- **As variações e a carga (a atualização de variação, 17/10/2026):** as chances são as constantes do topo de `Variacoes`, de `Carga` e de
  `NaColeta` (proposta do agente; o λ medido no `VariacoesTest` e no `NaColetaTest`, com o teto de cada uma). Um acessório novo de um tipo da
  rua vem DEPOIS dos de antes na ordem alfabética, com a chance 0 na ficha e o nome no `TipoDeCarro.ACESSORIOS_DA_VARIACAO` (o laço do
  `Pinturas.de` não tira o dado dele: a prova é a digital dos distritos do `VariacoesTest`); o modelo embutido mora debaixo do grupo do
  acessório, e a pergunta "é acessório?" é pela cadeia de grupos ([[../aprendizados/o-acessorio-e-a-cadeia-de-grupos]]). O decorador só vê a
  Frota, a rotatória e as vagas (o `Estacionar.decorar`): a frente dos prédios, a oficina, o presídio e os bloqueios ficam como estão. Se a
  digital da Frota, dos pneus ou do `FrotaSemAQuedaTest` mudar, a variação vazou para a Frota: parar e achar onde.

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[10-a-ferrovia]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]] · [[21-as-criaturas]] (a biblioteca de peças da criatura, lida no recarregar como os modelos dos carros) · [[24-os-graficos]] (as passadas com o Iris, a G0)   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[veiculos-do-dono]]
