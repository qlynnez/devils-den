# A lista do fecho da rota nova (os cortes e os achados)

atualizado: 28/11/2026
cobre: a lista executável do fecho da decoração (a R0 a pede no [[plano]], seção 3.1; a F0 a completou em 28/11/2026): os 35 cortes da decoração 3 que faltam e os achados novos confirmados, uma linha por coisa a fazer, agrupadas pela frente (F4 a F8 e a 8.20c), cada uma com o onde, a prova pedida e o custo; as obrigações que a Alpha trouxe a cada frente; as linhas que esperam o dono

**De onde vem.** O molde é a lista da decoração 3 (`docs/design/estudos/decoracao3/lista.md`, aqui "lista.md"). O estado de cada linha no
código de hoje, a prova e o porquê estão em [[cortes-final]]; o porquê de cada corte, também na tabela 3.1.1 do [[plano]].

**O que fica fora daqui.** As ressalvas da F1 à F3 (os presos do poste, os relógios, o papel, as caixas) e o ônibus de 3 partes da F6
têm o pedido inteiro no [[plano]]: esta lista traz só os cortes e os achados. Tudo é proposta do agente, salvo o que está entre aspas (o
dono) e o que a lista aprovada já diz.

**Como ler uma linha.** `- [ ] **B** o item · **F4** · [R1; lista.md:1188-1191]`:
- **A letra** é a prioridade da linha da lista.md de onde o item vem. Nos que não vêm de lá (o D11, o D14, a P26), é proposta.
- **A frente** é a que faz.
- **Entre colchetes:** o id do corte (C, D, R) ou do achado (A1 a A6, ANT) e a fonte.

Embaixo vêm três campos:
- **Onde:** o lugar que tem de receber o item;
- **Prova:** o que a foto ou o teste tem de mostrar para riscar a linha;
- **Custo:** em M eq, sem o custo fixo da frente. A régua é de ~9 M eq por ponto da semanal.

Os sinais:
- ⚑ o objeto que o dono pediu;
- ◆ muda um desenho que outros mods leem;
- **?dono** depende de uma pergunta ao dono ([[cortes-final]], seção 8).

Os caminhos de código são relativos a `mods/<mod>/src/main/java/com/devilsden/<mod>/`.

**A prova comum a toda linha** (não se repete embaixo):
- a `RegraDaF<n>` da frente, com a regra de antes exata, empilhada sobre a `RegraDaSobreposicao` (as duas camadas);
- as digitais de partida da 0.2.1: as 79 iguais à base e as 5 novas;
- a prova do limite: só o lugar da linha muda;
- o mínimo por linha (um zero é defeito) e o teto do raro;
- o build verde, contra a âncora de 1.670 casos e 184 GameTests;
- a foto de perto no mundo `teste_rn_f<n>` da frente, ou na vitrine quando o lugar não se acha a até 32.000 blocos;
- o medidor da FA confere o item em TODOS os lugares do "Onde", não só que ele está só nos dele.

## F4 — Os cortes das Ruínas

### Os 7 cortes

- [ ] **B** o portão sanfonado nas fachadas das lojas e das farmácias ◆ · **F4** · [R1; lista.md:1188-1191]
  Onde: a fachada da loja e da farmácia, com a Peca nova na fachada (hoje só nos acessos do metrô, `ruinas/estrada/ObrasDoMetro.java:190`).
  As variações da lista: fechado com o cadeado; meio aberto; aberto, o feixe no canto; arrombado (as barras do meio a 22,5°); caído; o
  cadeado cortado com a corrente pendurada.
  Prova: a foto de uma loja e de uma farmácia com o portão, o fechado e o arrombado. A regra de antes exata nos que leem a fachada: os
  cômodos e a porta da decoração, o lixo da fachada da 3I, o térreo aberto da 4D e o passe "nada dentro de nada". Custo: 8-14.
- [ ] **B** a banca tombada (o 6º estado) e a banca na praça seca das torres · **F4** · [R2; lista.md:1062-1066]
  Onde: o 6º estado onde a banca já nasce (a praça da vila e o canto da rotatória). A banca nova vai na praça seca das torres
  (`ruinas/cidade/PrediosDaMetropole.java:36`), só nas cidades em que a rotatória não sorteou banca, por um dado novo.
  Prova:
  - a foto da tombada e da banca na praça seca;
  - o teste de que a banca na rotatória segue em 40% e de que nenhuma cidade tem duas ("Uma banca por cidade, no máximo",
    `ruinas/estrada/Sinalizacao.java:1529`);
  - a mistura dos 5 estados de hoje igual (o 6º num dado próprio);
  - os jornais da 3I na prova do limite.

  Custo: 5-8, mais 0,5-1 o dado da praça seca.
- [ ] **A** a correia no lugar da chapa, nos silos e no alto-forno ⚑ ◆ · **F4** · [R4; lista.md:800-804]
  Onde: a `esteira()` da indústria (`ruinas/industria/Desenhos.java:454-478`), nos silos (:792) e no carregamento do alto-forno (:445). Antes
  de contar o custo, conferir se o trecho de correia aceita a rampa da esteira.
  Prova: a foto dos silos e do alto-forno com a correia (com, sem, rasgada). As 6 digitais do `InterioresDaIndustriaTest` e a máscara da 3O
  ficam exatas na regra de antes. "O dono decide pelas fotos". Custo: 8-14.
- [ ] **C** a cabine da polícia tombada, arrancada da base (5%) · **F4** · [R6; lista.md:179-182]
  Onde: a praça e o parque, onde a cabine já nasce (`ruinas/cidade/Obras4R.java:56`). A avenida, que a lista também põe: ?dono.
  Prova: a foto da tombada; ~5% das cabines. A cara BASE_COMUNITARIA da 4D pula a tombada (`decoracao/Praca4D.java:117-122`), e as outras
  cabines saem iguais. Custo: 3-6.
- [ ] **C** a quadra no parque, para a tabela de basquete ◆ · **F4** · [R7; lista.md:1487-1490]
  Onde: o parque (`ruinas/cidade/Obras4R.java:975-1010`), com a tabela no fim do desenho da quadra, como na escola e no presídio.
  Prova: a foto da quadra no parque com a tabela. Os que leem a quadra (a base 5, a mesa de pingue-pongue da 4D) ficam na regra de antes. Só
  os parques mudam. Custo: 6-10.
- [ ] **C** o barraco do catador e a cerca caída do lixão grande · **F4** · [R8; lista.md:1527-1530]
  Onde: o lixão grande (`ruinas/estrada/Lixao4R.java`), longe do ponto da carcaça que a 4C2 lê; o barraco no molde da `Borracharias`.
  Prova: a foto do lixão grande com o barraco e a cerca caída; a carcaça da 4C2 no mesmo lugar. Se a cerca for bloco novo: a tabela de
  drop e a tag de som. Custo: 4-7.
- [ ] **C** o sinal de mastro na garganta do pátio · **F4** · [R9; lista.md:1545-1548]
  Onde: a garganta do pátio do terminal e as pontas da via de carga (o doc 10, 824-825), escrito pelo `ObrasDoTrilho` depois do trilho, como
  a cancela. O molde é o sinal das estações da vila (`ruinas/estrada/Rua4R.java:1050-1100`).
  Prova: a foto do sinal na garganta (o de 3 lentes, o de braço, o caído no lastro); os sinais das estações da vila iguais. Custo: 2-4.

### Os achados da F0 (a F4b, se o dono dividir a frente)

- [ ] **A** o mupi no abrigo e o outdoor (o painel de anúncio fora do metrô) ⚑ · **F4** · [A1; lista.md:1169-1174] ?dono (o outdoor)
  Onde:
  - o mupi na ponta do abrigo de ônibus: o PAINEL que a `Sinalizacao` deixou reservado (`ruinas/estrada/Sinalizacao.java:121`);
  - o outdoor nos telhados das avenidas, na entrada da cidade e nos lotes vazios, pelo desenho do edifício.

  As imagens são as 12 do painel do metrô, sem letra.
  Prova: a foto do mupi num abrigo e de um outdoor (inteiro, rasgado, sem as placas, tombado); o painel do metrô igual; nenhuma letra nem
  marca. Custo: 6-12.
- [ ] **C** o fardo de reciclável no aterro e no pátio de sucata da indústria · **F4** · [A2 e ANT-13; lista.md:1549-1553]
  Onde: o aterro sanitário (comum) e o pátio de sucata da indústria (a sucata de carro nas cores reais). O `Material.FARDO` passa a apontar
  para o fardo, e o desenho ganha o lugar: hoje nenhum desenho usa o `FARDO`. A oficina da mina vai com o D2 (F7).
  Prova: a foto do aterro e do pátio de sucata com os fardos (as quatro matérias, empilhado, tombado). As digitais do aterro e da indústria
  ficam na regra de antes, e o pipa do C11 (F5) desvia. Custo: 4-7.
- [ ] **C** os estados do cone e do cavalete no quartel, no pátio e no porta-malas · **F4** · [A3; lista.md:239-242]
  Onde: o quartel dos bombeiros e o pátio da delegacia; hoje os estados só nascem nos bloqueios (`ruinas/estrada/Rua4R.java:54-56`). Duas
  pontas talvez não sejam das Ruínas:
  - o porta-malas: se for o da viatura do Carros, vai à F5;
  - a pilha emprestada à garagem: é da decoração, e a F8 a põe.

  Prova: a foto da pilha, do cavalete com o pisca e do cone partido no quartel e no pátio. Custo: 1-4 (do A3).
- [ ] **C** a teresa na janela da cela do presídio · **F4** · [A3; lista.md:262-264]
  Onde: a janela da cela do presídio (hoje só o muro da delegacia e a muralha, `ruinas/cidade/Obras4R.java:449-470`).
  Prova: a foto da teresa pendurada da janela de uma cela; raríssima, como a lista pede. Custo: 1-4.
- [ ] **C** a maca de lona na garagem e na enfermaria da base · **F4** · [A3; lista.md:407-409]
  Onde: a garagem e a enfermaria da base militar (hoje só a barraca hospital, `ruinas/militar/DesenhosDaBase.java:1088-1091`). Se a
  enfermaria for cômodo da decoração, a maca entra pelo empréstimo, na F8.
  Prova: a foto da maca no chão, nos cavaletes ou de pé, encostada. Custo: 1-4.
- [ ] **C** o extintor sobre rodas na linha de voo e no hangar · **F4** · [A3; lista.md:413-415]
  Onde: a linha de voo e o hangar da base (hoje o heliponto e os tanques, `ruinas/militar/Militar4R.java:23`).
  Prova: a foto do extintor (de pé, tombado, sem uma roda) no hangar. Custo: 1-4.
- [ ] **C** a cadeira de campanha na guarita · **F4** · [A3; lista.md:419-421]
  Onde: a guarita da base (hoje o acampamento, o ninho e a barraca de comando). A mesma cadeira serve o C10 (F7).
  Prova: a foto da cadeira na guarita. Custo: 1-4.
- [ ] **B** o carretel de cabo na obra e na feira · **F4** · [A3; lista.md:832-834]
  Onde: a obra e a feira, emprestado (hoje os lotes, as subestações e a mina, `ruinas/industria/Obras3O.java:466`). Se o lugar for da
  decoração, vai à F8.
  Prova: a foto do carretel deitado como mesa, com as cadeiras de plástico, numa obra. Custo: 1-4.
- [ ] **B** a placa de segurança nas torres e no aterro · **F4** · [A3; lista.md:836-838]
  Onde: a base das torres de energia e o portão do aterro (hoje a indústria, a mina e as subestações). O pictograma vem pela cara do lugar
  (o raio nas torres).
  Prova: a foto da placa numa torre e no aterro. A placa entra como acréscimo depois de todos, e as digitais da rede ficam iguais. Custo: 1-4.
- [ ] **B** o cartaz colado nas escadas do metrô e no vidro do abrigo · **F4** · [A3; lista.md:1088-1091]
  Onde: as paredes das escadas do metrô e o vidro do abrigo de ônibus (hoje os muros, as fachadas cegas, os postes e os tapumes).
  Prova: a foto do grupo de cartazes numa escada do metrô e num abrigo, com o mesmo jogo de imagens do painel. Custo: 1-4.
- [ ] **C** o pilarete nos acessos do metrô · **F4** · [A3; lista.md:1098-1100]
  Onde: a calçada dos acessos do metrô (hoje a frente dos prédios grandes, as esquinas e as praças, `ruinas/estrada/Rua4R.java:57-58`).
  Prova: a foto da fila de pilaretes num acesso (inteiro, torto, arrancado), com a passagem do acesso livre. Custo: 1-4.

### Se o dono quiser (a P26: padrão "não", porque não custam pouco)

- [ ] **C** o braço da luminária no poste de madeira perto da vila · **F4** · [ANT-1; `docs/arquitetura/18-a-energia.md`] ?dono
  Onde: o poste de madeira perto da vila. É bloco novo: o modelo no lab, a tabela de drop e a tag de som.
  Prova: a foto do braço no poste; a digital do poste de madeira na regra de antes. Custo: 6-10.
- [ ] **C** a placa com o número da torre · **F4** · [ANT-2; `docs/arquitetura/18-a-energia.md`] ?dono
  Onde: a base das torres de energia, como acréscimo depois de todos (a geometria da torre não muda).
  Prova: a foto da placa com o número; as digitais da rede iguais. Custo: 6-10.

### As obrigações da F4 (o que a Alpha mudou)

- **O bloco novo de verdade** (a cerca caída, se for bloco; o braço e a placa da P26) precisa da tabela de drop (o `LootTest` reprova bloco
  sem tabela) e da tag `som/*`. A tag serve ao Sound Physics; a criatura ouve pelo `SoundType` do registro.
- **O 6º estado da banca** usa a tabela da banca e nasce sem guarda: a guarda é por valor (`ruinas/guardam/CandidatosDasRuinas.java:112`).
- **A prova do limite** roda com a decoração de hoje, com o passe "nada dentro de nada" ativo.
- **Os docs:** os 08, 10 e 15. Se a frente escrever o doc 18, acerta o transformador de poste, que o próprio doc dá como feito e como não
  feito.

## F5 — Os cortes do Carros e o contrato do caminhão de bombeiro

### Os 7 cortes e o contrato

- [ ] **B** o triciclo de carga do ambulante (o do picolé, o dos churros, o do gás) · **F5** · [C1; lista.md:1093-1097]
  Onde: a praça, a frente da escola e a saída do metrô, pela planta das Ruínas, com sal próprio. O contrato é invertido: o Carros decide, e
  a decoração desvia o carrinho, como no corte 6 da 4D. É um tipo novo no fim do `TipoDeCarro`, com o modelo em `lab/veiculos/`.
  Prova:
  - a foto dos três (fechado, aberto, tombado);
  - o caso no `CompartimentosDoVeiculo` com o que ele guarda (proposta: a mercadoria do ambulante, numa tabela própria) e a contagem da
    categoria no `CompartimentosDoVeiculoTest`;
  - o desvio da decoração na regra de antes;
  - o teste do alcance (a regra 13).

  Custo: 12-18, mais 1-2 o loot.
- [ ] **B** a ambulância sem a maca, no socorro interrompido · **F5** · [C2; lista.md:619-622]
  Onde: a van do socorro na marquise do hospital, com a maca de pé ou tombada fora dela. A maca vira um grupo do modelo, visível por padrão
  e escondido por um bit novo; o molde é o "falta" da base 9 (`carros/OficinaDaMina4C2.java:55-56`).
  Prova: a foto da van de porta aberta, sem a maca dentro e com ela fora. As vans de antes saem byte a byte iguais, a partir do main de
  hoje, e o armário da ambulância no loot não muda. Custo: 3-5.
- [ ] **A** os amassados do caminhão fora de estrada ⚑ · **F5** · [C6; lista.md:922-925]
  Onde: a mineradora. As formas novas vão no `lab/amassados.py` (hoje uma forma só por zona, `carros/TipoDeCarro.java:634-640`), atrás da
  regra.
  Prova: a foto de caminhões amassados. O tombado de antes fica exato na regra de antes, e as máquinas do mesmo molde (a perfuratriz)
  saem iguais. Custo: 5-8.
- [ ] **A** o alforje aberto e o guidão torto da moto da polícia ⚑ · **F5** · [C7; lista.md:186-190]
  Onde: as motos da polícia de hoje (a delegacia, os bloqueios, o presídio, a calçada), com dois extras novos do modelo e a chance.
  Prova: a foto de uma moto com o alforje aberto e de uma com o guidão torto. A frase velha sobre as pinturas sai do javadoc
  (`carros/MotosDaPolicia.java:34`) e do doc 09 (linha 1157). Custo: 2-4.
- [ ] **A** o patinete encostado na parede ⚑ · **F5** · [C8; lista.md:1122-1125]
  Onde: a parede do prédio, na calçada da metrópole (`carros/PatinetesEncostados.java:50-53`). O chão da coluna do talude vem da conta das
  Ruínas, ou o patinete encosta só onde o lote não tem talude. Nunca na metrópole da queda de avião.

  O arco do bicicletário fica de fora pela razão do código: só as vilas têm bicicletário, e o patinete é da metrópole.
  Prova: a foto do patinete encostado numa parede, sem flutuar nem afundar. Custo: 3-5.
- [ ] **C** a bicicleta infantil encostada no muro · **F5** · [C9; lista.md:1128-1130]
  Onde: as calçadas da vila, as praças e a frente da escola, no muro do lote (`carros/Calcada4C.java:29`). A pose é a do patinete
  encostado.
  Prova: a foto da bicicleta encostada no muro, com as rodinhas no chão. Custo: 2-4.
- [ ] **C** o caminhão-pipa raro no aterro · **F5** · [C11; lista.md:953-955]
  Onde: um lugar livre do aterro sanitário (`carros/NoAterroSanitario.java`), com a catraca da fonte `veiculos_raros` e sal próprio. O molde
  é a conta das minas.
  Prova:
  - a foto do pipa no aterro, ou na vitrine;
  - o raro dentro do teto;
  - o caminhão de lixo e as catracas dele (0,567 e 0,500) iguais;
  - nada encostado no fardo do A2.

  Custo: 2-4.
- [ ] **C** o contrato do caminhão de bombeiro da rua, para o D7 · **F5** · [D7; o plano, F5]
  Onde: o Carros publica, por conta pura, a posição do caminhão de bombeiro da rua, no máximo 1 por metrópole. Hoje o `Bombeiros4C` só
  publica os sais (`carros/Bombeiros4C.java:43-46`).
  Prova: o teste de que a conta pura dá a mesma posição do caminhão posto no mundo; nenhum caminhão de antes muda. Custo: dentro dos 4-7
  do D7.

### Os achados da F0 (conferidos pelo consolidador)

- [ ] **B** a bicicleta encostada na parede, no muro, na árvore e na lixeira · **F5** · [A5; lista.md:1138-1141]
  Onde: as calçadas da metrópole e da vila. Hoje ela só encosta no poste de luz (`carros/Calcada3C.java:15-28`) e no cano do bicicletário.
  A lixeira segue o molde do patinete encostado; a parede e o muro têm a barreira do talude do C8.
  Prova: a foto da bicicleta encostada em cada um dos quatro, com a roda no chão e nada dentro da coisa. Custo: 2-4.
- [ ] **B** o atendimento de solo por tipo de avião · **F5** · [A6; lista.md:770-774]
  Onde: a cena do atendimento parado (`carros/AtendimentoDeSolo.java`), em 25% dos aeroportos.
  - O jato médio: o caminhão da escada na porta (o `ESCADA_DE_EMBARQUE`, `carros/TipoDeCarro.java:186`).
  - O jato largo: a ponte e as carretas. A ponte de embarque é das Ruínas (`ruinas/cidade/PrediosDoAeroporto.java:240`); o Carros lê a
    planta, como já lê as posições.
  - A abandonada às pressas: a escada tombada, junto da esteira tombada de hoje, sem tirá-la.

  Não é o ANT-10, a porta 1E do jato regional, que segue com o dono.
  Prova: a foto de uma cena de cada tipo. A cena de hoje (o gerador, o rebocador, a esteira, os cones, as malas, a carreta, a mesa e a
  cadeira da 4C2) fica igual na regra de antes, e nada se encosta. Custo: 3-6.

### As obrigações da F5 (o que a Alpha mudou)

- **O caso do triciclo** no `CompartimentosDoVeiculo`. O default é vazio (`carros/loot/CompartimentosDoVeiculo.java:262`), e o teste de
  contagem da categoria reprova sem o caso.
- **A prova byte a byte** dos outros tipos parte do main de hoje: a B5 gerou de novo só o hatch.
- **O build:** a memória do executor do Carros (6.144 MB, o `forkEvery` 40) e o sal novo no `SaisTest`.
- **Os docs:** o doc 09, com a frase das pinturas da moto acertada.

## F6 — O articulado e o ônibus de 3 partes

- [ ] **C** as variações do articulado: o canivete, a sanfona rasgada, a caixa de trás desengatada, a de trás tombada · **F6** · [C5; lista.md:1131-1135]
  Onde: as linhas de ônibus das avenidas da metrópole (`carros/Articulados.java`, hoje só o reto e o dobrado). O canivete põe as caixas a
  20-60° e fecha a avenida, o que muda a colisão da Frota.
  Prova:
  - a foto de cada uma das 4;
  - os 8,7% do articulado (a 4C2) iguais: as variantes só saem entre os articulados que já cabem, sem tirar do mesmo sorteio, e isso fica
    escrito na `RegraDaF6`;
  - nenhum carro dentro do canivete; as caixas no chão, nada fora da pista;
  - o compartimento do salão coerente com a pose (a tombada e a desengatada).

  Custo: 10-15.

### As obrigações da F6 (o que a Alpha mudou)

- **A caixa do meio** do ônibus de 3 partes é tipo novo na MAQUINA. Precisa do caso no `CompartimentosDoVeiculo` (proposta: repete o
  salão) e da contagem no teste: +1 M eq.
- **O ônibus de 3 partes** está no pedido da F6, no [[plano]]. Não é corte.
- **A prova byte a byte** parte do main de hoje.

## F7 — Os cortes de contrato

A ordem dentro da frente: as Ruínas, depois o Carros, depois a decoração.

- [ ] **B** a porta do paiol no chão ou torta ◆ · **F7** · [R5; lista.md:468-471]
  Onde: o paiol de toda base. A conta `paiolDe` (hoje `decoracao/InterioresDaBase.java:395-398`) vai para as Ruínas com o mesmo sal, e o
  `DesenhosDaBase.paiol` deita ou entorta a porta do arrombado.
  Prova: a foto de um paiol com a porta no chão e de um com a porta torta. As digitais da 2S e as chances do loot no paiol ficam iguais: o
  loot lê o `mob.paiol()` (`decoracao/InterioresDaBase.java:966`). Custo: 6-10, mais 0,5-1 o loot.
- [ ] **B** o vagão parado ao lado do abrigo no metrô, com as portas abertas · **F7** · [C4; lista.md:1208-1212]
  Onde: a estação do abrigo, uma por metrópole. A conta `estacaoDoAbrigo` (hoje `decoracao/Metro3I.java:176-190`) vai para as Ruínas com o
  mesmo sal e a mesma fórmula, e o `VagoesDoMetro` lê e acrescenta o vagão depois de todos.
  Prova: a foto do abrigo com o vagão de portas abertas ao lado. As digitais da 3I saem exatas, e o auto de linha do metrô não muda. Custo:
  6-10.
- [ ] **B** a empilhadeira do dominó da porta-pallet (60% dos dominós) · **F7** · [C3; lista.md:861-864]
  Onde: os galpões grandes. O Carros põe a empilhadeira pela conta dele (o tipo existe, hoje só nas docas), e o dominó da decoração começa
  junto dela; a `Industria3I` já lê os veículos do chunk.
  Prova:
  - a foto do dominó com a empilhadeira e de um sem ela (os 40%);
  - a prova própria de não sobreposição, porque a indústria fica fora do passe "nada dentro de nada": a empilhadeira se reserva antes dos
    móveis;
  - o dominó da 3I atrás da regra.

  Custo: 8-12.
- [ ] **B** a mina por dentro: o escritório, a oficina e o laboratório · **F7** · [D2; lista.md:537-540, 809, 816, 883]
  Onde: o escritório (10 × 6) e a oficina (12 × 20) da mina grande. As Ruínas os publicam como `Obra.Pronta` colocada; hoje o escritório
  está vazio (`ruinas/mineradora/DesenhosDaMineradora.java:263`). As receitas existem: o posto de solda, o turno interrompido, o relógio de
  ponto, a bancada e o torno.

  O laboratório entra como sala dentro do escritório (PROPOSTA: a mina não tem prédio de laboratório). O fardo de sucata vai na oficina, e o
  caminhão nos cavaletes da 4C2 desvia.
  Prova: a foto do escritório, da oficina e do laboratório da mina grande; a prova própria de não sobreposição (fora do passe, como a
  indústria); as digitais da mina na regra de antes. Custo: 12-18.
- [ ] **B** a mesa e as cadeiras de campanha nos pertences largados da revista · **F7** · [C10; lista.md:479-482]
  Onde: os bloqueios das entradas. As Ruínas publicam o ponto da mesa (os blocos da 4R, a cadeira de campanha) e a põem; o Carros lê o ponto
  e põe as malas em volta (`carros/NaBase2C.java`).
  Prova: a foto da mesa com as cadeiras e as malas em volta; os pertences de antes iguais. Custo: 3-5.

### As obrigações da F7 (o que a Alpha mudou)

- **A regra de antes em cada mod** (a `RegraDaF7`) e a regra do Carros que vaza pelo classpath (a lição).
- **O passe "nada dentro de nada"** não cobre a indústria nem a mina. Estendê-lo é decisão pendente do dono (a lista do depois da B4); até
  lá, vale a prova própria.
- **Os docs:** os 09, 11, 14, 16 e 20. O doc 16 anota o ouriço e o loot do paiol, que vieram depois da rodada dele.

## F8 — Os cortes da decoração

- [ ] **B** o monitor de voo de pedestal (de pé e tombado com a tela no chão) e o de parede ⚑ · **F8** · [D1; lista.md:698-701]
  Onde: o pedestal no chão do saguão, do portão e da restituição; o de parede pela base 2. Hoje só existem o pendurado no teto e o caído
  (`decoracao/InterioresDoAeroporto.java:1066-1080`).
  Prova:
  - a foto dos dois no saguão;
  - as variantes novas na tabela das caixas reais (`python lab/caixas_reais.py`, com o `aTabelaDasCaixasEstaEmDia` verde) e no
    `lab/materiais_da_decoracao.tsv`;
  - os `Presos*Test` do de parede.

  Custo: 4-7, mais ~0,5.
- [ ] **B** o varal e a lona do abrigo no metrô · **F8** · [D3; lista.md:1208-1212]
  Onde: a estação do abrigo, com fios novos da base 7 (o `FichaDosFios.Fio` com a flecha e a grossura, e o `FiosRenderer`).
  Prova:
  - a foto do varal e da lona no abrigo;
  - os `Presos*Test` (o varal, a lona);
  - a prova própria de nada no ar e nada dentro, porque o metrô fica fora do passe;
  - o abrigo de mangueira igual, em 47% das estações.

  Custo: 6-10.
- [ ] **B** o guarda-chuva a mais nas cidades da chuva ácida · **F8** · [D4; lista.md:1041-1045]
  Onde: a calçada, a faixa, o ponto e o metrô das cidades nos biomas da chuva ácida. As Ruínas publicam o `Rodovias.chuvaAcidaEm(x, z)`,
  que lê a tag `devilsden_atmosfera:chuva_acida` pelo id, sem depender do mod; nos testes, um falso, como o `EstilosEm`. O `LixoNasRuas` lê
  por ele.
  Prova: a medida do guarda-chuva acima da das outras cidades; a digital do lixo das ruas igual fora delas. Custo: 3-6.
- [ ] **B** a sacola enrolada no cano do poste, da placa e do bicicletário · **F8** · [D5; lista.md:1037-1040]
  Onde: os postes (o molde de leitura já está em `decoracao/Rua3I.java:860-880`), as placas e os bicicletários da `Sinalizacao`. Conferir
  se o bicicletário dá gancho.
  Prova: a foto da sacola enrolada num poste e numa placa; a forma nova na tabela das caixas reais. Custo: 3-5, mais ~0,5.
- [ ] **B** a curva e o T da faixa-guia · **F8** · [D6; lista.md:604-607]
  Onde: o corredor do hospital, só onde dois corredores se cruzam, nunca na porta. Hoje só existem a reta e a ponta
  (`decoracao/InterioresDaSaude.java:683-725`).
  Prova: a foto de um cruzamento de corredores com a curva e o T; as variantes na tabela das caixas reais. Custo: 3-5, mais ~0,5.
- [ ] **C** a mangueira na rua, do hidrante ao caminhão de bombeiro · **F8** · [D7; lista.md:329-331]
  Onde: a rua da metrópole, no máximo 1 por metrópole: do hidrante (o `Sinalizacao.hidrantesPerto`) ao caminhão do contrato da F5, na
  forma "suja de terra".
  Prova: a foto da mangueira esticada do hidrante ao caminhão; a prova própria de nada no ar, porque a rua fica fora do passe; no máximo 1
  por metrópole. Custo: 4-7.
- [ ] **C** a geladeira de vacinas como o guardado da farmácia · **F8** · [D8; lista.md:547-549]
  Onde: o baú da FARMACIA. Hoje ele vira sempre o armário de remédios (`decoracao/Guardados.java:139`); passa a virar a geladeira ou o
  armário, por um dado próprio. A geladeira já guarda, com o papel REMEDIO. A farmácia básica do posto (:187) só entra se o dono quiser.
  Prova: a foto da geladeira no lugar do baú numa farmácia. Só o baú da farmácia muda, e o loot é o de remédio ("o mesmo loot"). Custo:
  0,5-1,5.
- [ ] **B** a embalagem de comida na cela · **F8** · [D9; lista.md:1033-1035]
  Onde: a cela, com sorteio próprio. Hoje a embalagem só vai à lanchonete, à quitinete e à escola (`decoracao/Cortes4D.java:38`); pôr a cela
  no mapa da 4D mudaria a digital dela.
  Prova: a foto da embalagem numa cela; a digital da 4D igual; a convivência com a bandeja da cela, no passe. Custo: 1-3.
- [ ] **B** o painel de botões do forno de padaria (só o modelo) · **F8** · [D10; lista.md:1231-1234]
  Onde: os 12 modelos `forno_de_padaria*`, sem mudar a largura (o forno tem 16 px e as portas, 14).
  Prova: a foto de perto do forno com o painel; a tabela das caixas reais de novo, porque a caixa do forno muda; nenhuma digital muda.
  Custo: 1-3, mais ~0,5.
- [ ] **B** o letreiro nos carrinhos ambulantes · **F8** · [D11; `docs/design/estudos/decoracao3/LEIA.md`, a 3D]
  Onde: os carrinhos ambulantes, com texto livre e sem marca. As letras valem desde 01/11/2026.
  Prova: a foto de carrinhos com o letreiro, sem nenhuma marca real. Custo: 2-4.
- [ ] **B** as bandeirinhas na rua da vila (a parte 2) · **F8** · [D12; lista.md:1510-1513]
  Onde: a rua da vila, com 3 a 6 cordões de poste a poste, em qualquer direção, pela base 7 (o `FichaDosFios.Fio` e o `Enfeite`). A
  megalópole muda as faixas das vilas: melhor junto dela ou depois.
  Prova: a foto da cena da rua; a prova de nada no ar e da altura sobre a pista; os `Presos*Test` do cordão. Custo: 6-10.
- [ ] **B** as armas largadas da partida às pressas ⚑ · **F8** · [D13; lista.md:465-467]
  Onde: o alojamento da partida às pressas, em 1 de cada 4 bases (`decoracao/InterioresDaBase.java:85`). É um bloco novo que reaproveita o
  desenho das armas do armário aberto da 1F, deitado no chão, de 22,5° em 22,5°.
  Prova: a foto das armas no chão do alojamento. O bloco entra na tabela das caixas reais (a base fica fora do passe, mas a caixa é
  exigida), na tabela de drop e na linha do material. Custo: 4-7, mais ~0,5.
- [ ] **C** a vitrine dos blocos da 2R (o dev) · **F8** · [D14; `docs/design/estudos/decoracao3/LEIA.md`, a 2R]
  Onde: `mods/dev`, no molde das vitrines da 3C à 4S. Não entra no jogo.
  Prova: a foto da vitrine com os blocos da 2R e os estados deles. Custo: 2-4.
- [ ] **A** os empréstimos no metrô: o assento de embarque, o monitor pendurado e a placa de pictograma (a parte 2) · **F8** · [D15; lista.md:1155-1160]
  Onde: a plataforma e o mezanino. Hoje só o abrigo de mangueira entrou (`decoracao/InterioresDoMetro.java:249`); os três móveis existem.
  Prova: a foto da plataforma com os três; a prova no plano do chunk, porque o metrô fica fora do passe; o abrigo de mangueira igual. Custo:
  4-7.

### Os achados da F0

- [ ] **B** o carro de limpeza no posto de saúde · **F8** · [A4; lista.md:525-527]
  Onde: a espera do posto, com sorteio próprio. Hoje o carro só vai ao corredor do hospital e à recepção
  (`decoracao/InterioresDaSaude.java:79`).
  Prova: a foto do carrinho na espera de um posto; a digital da 2S igual; os tetos da prova do posto. Custo: 1-2 com a bancada.
- [ ] **B** a bancada de laboratório no posto de saúde · **F8** · [A4; lista.md:537-540]
  Onde: a farmácia básica ou a sala de vacina do posto. Hoje a bancada só vai ao laboratório e à farmácia interna
  (`decoracao/InterioresDaSaude.java:83`); a da indústria já existe, e a da mina é o D2.
  Prova: a foto da bancada no posto; a digital da 2S igual; os tetos da prova do posto. Custo: no A4, acima.

### Esperam o dono

- [ ] **C** o corrimão de parede no corredor do posto · **F8** · [lista.md:553-555] ?dono
  O posto não tem corredor (`ruinas/cidade/PostosDeSaude.java:42`). Padrão: emendar a lista para "só o corredor do hospital" (0 M eq). A
  outra saída é as Ruínas desenharem um corredor no posto (+4 a 8, e as digitais do posto mudam).
- [ ] **B** a faixa-guia no corredor do posto · **F8** · [lista.md:604-607] ?dono
  O mesmo caso do corrimão; a curva e o T são o D6.

### As obrigações da F8 (o que a Alpha mudou)

- **A tabela das caixas reais** para todo modelo novo ou mudado (o D1, o D5, o D6, o D10, o D13): rodar `python lab/caixas_reais.py`, com
  o `aTabelaDasCaixasEstaEmDia` verde e as exceções do lab iguais às do Java.
- **A linha do material** no `lab/materiais_da_decoracao.tsv` para toda variante nova (o `MateriaisDaMobiliaTest`).
- **A prova própria** de nada dentro e nada no ar para o D3, o D4, o D7, o D12 e o D15, que ficam fora do passe.
- **O armário aéreo v5** é o único que pode sumir da amostra (a B4).
- **A pilha de cones emprestada à garagem**, da linha do A3 na F4: é da decoração e entra aqui.
- **Os docs:** os 14 e 18.

## 8.20c — O degrau entre os lotes

- [ ] **B** o degrau entre os lotes, de verdade ◆ · **8.20c** · [R3; lista.md:1083-1087]
  É a P25, respondida em 14/11/2026: "o degrau de verdade, na 8.20c".
  Onde: as calçadas do mundo novo (a vila, a cidade grande, a megalópole). A altura da calçada de cada lote vira uma conta publicada
  (`ruinas/estrada/CalcadaDosLotes.java:39-41`), lida pela `Sinalizacao`, pelo `LixoNasRuas` e pelo `NaCalcada`.
  Prova: a foto de perto do degrau; nada flutua nem afunda nele; com a chave desligada, a calçada de antes, bloco a bloco; os pesos da
  calçada e a pedra portuguesa em 30% iguais. Custo: 15-25 (a frente: alvo 35, teto 40).

## A conta da lista

São 55 linhas:

| frente | os cortes | os achados | o resto | as linhas |
|---|---|---|---|---|
| F4 | 7 | 11 (A1, A2 e os 9 do A3) | 2 da P26, opcionais | 20 |
| F5 | 7 | 2 (A5 e A6) | o contrato do D7 | 10 |
| F6 | 1 | — | — | 1 |
| F7 | 5 | — | — | 5 |
| F8 | 14 | 2 (o A4) | 2 que esperam o dono | 18 |
| 8.20c | 1 | — | — | 1 |
| **o total** | **35** | **15** | **5** | **55** |

Dos 15 achados, 13 foram confirmados pelo verificador; os 2 do Carros, só pelo consolidador. A soma do custo por frente está em
[[cortes-final]], seção 7.
