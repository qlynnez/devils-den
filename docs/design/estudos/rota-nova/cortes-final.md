# A F0 da rota nova: os cortes conferidos no código de hoje (28/11/2026)

atualizado: 28/11/2026
cobre: a saída da F0 do fecho da decoração ([[plano]], seção 3.1): os 35 cortes da decoração 3 conferidos no código de hoje (o estado, a prova, a frente e o custo); os achados novos que o verificador confirmou e os que ele refutou; os cortes mais antigos da P26, com o custo; as divergências que nenhuma frente pode refazer; as premissas que a Alpha mudou em cada frente; a soma do custo do fecho por frente, em M eq e em pontos da semanal; o que vai ao dono. A lista executável está em [[lista-do-fecho]]

O workflow `wf_002ea593-e24` (27 e 28/11/2026), só de leitura: 4 leitores (o Carros, a decoração, as Ruínas e um que cruza os mods), um
verificador que conferiu de novo cada achado no código e este consolidador. Nenhum build, nenhum jogo, nenhum commit. O código é o de hoje:
o main `a1cfbcca` (27/11/2026; depois do `395f3a23` só entraram docs), com a Alpha 0.2.1 dentro. O [[levantamento-cortes]] e a tabela
3.1.1 do [[plano]] são de 14/11/2026 (o main `a6ca9ee6`), de antes da Alpha.

**Tudo o que não cita o código nem o dono é proposta do agente.** Os caminhos de código são relativos a
`mods/<mod>/src/main/java/com/devilsden/<mod>/`; o "lista.md" é o `docs/design/estudos/decoracao3/lista.md`. Os custos vêm do
[[levantamento-cortes]] (§4), salvo quando a linha diz "leitor", "verificador" ou "consolidador": esses são estimativas novas, não medidas.

## 1. A conta

- **Os 35 cortes seguem em aberto.** Nenhum foi feito pela Alpha (19 a 26/11/2026) nem pelos 5 consertos de 22/11/2026, e nenhum
  caducou. A frente de cada um na tabela 3.1.1 segue certa.
  - O Carros: os 11 faltam (C1 a C11).
  - A decoração: 14 faltam como estavam e 1 encolheu, o D8. A geladeira de vacinas já é um guardado com o loot; falta só o baú da
    farmácia virar ela.
  - As Ruínas: os 9 faltam. O leitor marcou o R9 como parcial porque o sinal de mastro já existe na chegada das estações da vila. Mas o
    corte é a garganta do pátio, e lá não há nenhum.
- **Os achados novos.** O verificador conferiu 30 itens dos leitores: 12 confirmados, 12 parciais (confirmados com uma correção) e 6
  refutados. Deles saem:
  - 4 grupos de coisas a fazer, com 13 linhas na [[lista-do-fecho]] (seção 3.1):
    - o painel de anúncio fora do metrô (⚑);
    - o fardo de reciclável no aterro e no pátio de sucata;
    - os 9 lugares sem dono das Ruínas;
    - os 2 lugares sem dono do posto de saúde.
  - as premissas da seção 6, que mudam a prova ou o custo de uma frente;
  - 2 defeitos da lista que o plano já citava: o corrimão e a faixa-guia no "corredor do posto".

  O consolidador conferiu mais 2 achados que o verificador não recebeu e 1 defeito de lista (seção 3.2).
- **Os itens da lista conferidos:** 184 das 315 linhas, por amostra (o Carros 49, a decoração 45, as Ruínas 90). 153 chegam ao lugar do
  "Onde" e 31 não. Dos 31:
  - 14 são os próprios cortes: 5 da decoração e 9 das Ruínas;
  - 17 são novos: 11 nas Ruínas, 4 no posto de saúde e 2 no Carros.
- **O custo do fecho (seção 7).**
  - O plano dava, de F1 a F8 mais a FA, alvo 485 e teto 615 M eq.
  - Com os achados, fica em alvo 522,5 e teto 684,5 M eq: de ~58 a 76 pontos da semanal na régua nova (~9 M eq por ponto, medida em
    22/11/2026 no plano Ultra).
  - Com a 8.20c, a R0 e a F0, vai a alvo 578,5 e teto 756,5 M eq (~64 a 84 pontos).
  - Quem mais cresce é a F4: de 65/80 para 91/126 M eq.
- **O que vai ao dono:** a seção 8 traz 5 perguntas e 3 textos que contradizem o código.

## 2. Os 35 cortes no código de hoje

"Por que ficou" é a coluna da tabela 3.1.1 do [[plano]], para a mensagem ao dono. O custo é o do corte, sem o custo fixo da frente.

| corte | o que é | por que ficou | o estado hoje, com a prova | frente | M eq |
|---|---|---|---|---|---|
| C1 | o triciclo de carga do ambulante (picolé, churros, gás) | o Carros não lê a decoração, e o lugar do ambulante é sorteado nela | falta: nenhum triciclo de carga no `TipoDeCarro` (o TRICICLO de `carros/Intermunicipais.java:33` é outra coisa, o trem do teco-teco); `decoracao/Praca3D.java:26` ainda diz "para a onda 4" | F5 | 12-18 |
| C2 | a van (a ambulância) sem maca | a maca é um cubo fixo do modelo; tirá-la mudaria todas as vans | falta: a AMBULANCIA só tem os extras ar, giroflex e armário aberto (`carros/TipoDeCarro.java:78`); a maca é cubo fixo do `ambulancia.bbmodel` | F5 | 3-5 |
| C3 | a empilhadeira do dominó da porta-pallet | o dominó é sorteado dentro do cômodo pela decoração, e o Carros não vê | falta: o dominó sai no galpão sem ler o Carros (`decoracao/Industria3I.java:62`, 171-172, 537); a EMPILHADEIRA só nas docas (`carros/Maquinas.java:25`, 100) | F7 | 8-12 |
| C4 | o vagão parado ao lado do abrigo no metrô | faltava uma conta pura nas Ruínas que os dois mods lessem | falta: a conta segue na decoração (`decoracao/Metro3I.java:176-190`); nada no `VagoesDoMetro` | F7 | 6-10 |
| C5 | as variações do articulado (o canivete, a sanfona rasgada, a desengatada, a tombada) | a 4C2 fez só o reto e o dobrado | falta: só RETO e DOBRADO (`carros/Articulados.java:38-40`, 57-58, 237-240) | F6 | 10-15 |
| C6 | os amassados do caminhão fora de estrada | o "amassa" do modelo é falso desde a 1C; ligá-lo mudaria o tombado de antes | falta: uma forma só por zona (`carros/TipoDeCarro.java:634-640`; `carros/OficinaDaMina4C2.java:45-47`) | F5 | 5-8 |
| C7 | o alforje aberto e o guidão torto da moto da polícia | a 4C2 fez só as pinturas | falta: os extras da moto sem "aberto" nem "guidão torto" (`carros/TipoDeCarro.java:621`); o javadoc de `carros/MotosDaPolicia.java:34` ficou velho (seção 8) | F5 | 2-4 |
| C8 | o patinete encostado na parede | o chão da coluna do talude é desconhecido para o Carros | falta: a parede e o arco ficam de fora, o poste e a lixeira entram (`carros/PatinetesEncostados.java:50-53`) | F5 | 3-5 |
| C9 | a bicicleta infantil encostada no muro | ficou de fora na 4C1 | falta: "A encostada no muro ficou de fora" (`carros/Calcada4C.java:29`) | F5 | 2-4 |
| C10 | a mesa e as cadeiras de campanha na revista do bloqueio | a 4R pôs a cadeira só no acampamento e no ninho | falta: os pertences sem mesa nem cadeira (`carros/NaBase2C.java:27`, 242); a cadeira só em `ruinas/militar/Militar4R.java:91` | F7 | 3-5 |
| C11 | o caminhão-pipa raro no aterro | ficou de fora na 4C1 | falta: só o caminhão de lixo no aterro (`carros/NoAterroSanitario.java:15-34`; `20-a-mineradora.md:157`) | F5 | 2-4 |
| D1 | o monitor de voo de pedestal e o de parede | pediam variantes novas de um bloco da 2A e um lugar novo no saguão | falta: só o pendurado no teto e o caído (`decoracao/InterioresDoAeroporto.java:1066-1080`); o MONITOR_DE_VOO só no teto (`decoracao/Mobilia.java:120`) | F8 | 4-7 |
| D2 | a mina por dentro e o laboratório da mina | a decoração não recebe os prédios da mina | falta: nenhuma menção à mineradora na decoração; o escritório segue `Obra.Pronta` vazia (`ruinas/mineradora/DesenhosDaMineradora.java:263`) | F7 | 12-18 |
| D3 | o varal e a lona do abrigo no metrô | pediam dois apoios, uma base nova | falta: no metrô só o abrigo da 3I e o de mangueira (`decoracao/InterioresDoMetro.java:245-249`); o `FichaDosFios.Fio` existe | F8 | 6-10 |
| D4 | o guarda-chuva a mais nas cidades da chuva ácida | o bioma da chuva é da Atmosfera, que a decoração não lê | falta: nada lê a chuva fora da Atmosfera; o `EstilosEm` sem `chuvaAcidaEm` (`ruinas/estrada/Rodovias.java:158`); o peso fixo (`decoracao/LixoNasRuas.java:564`, 692) | F8 | 3-6 |
| D5 | a sacola enrolada no cano do poste, da placa e do bicicletário | a decoração não sabe dos canos | falta: no poste só a folha presa (`decoracao/Rua3I.java:860-880`); a sacola só na grade, no tronco e na concertina | F8 | 3-5 |
| D6 | a curva e o T da faixa-guia | a curva entra na porta, que a 2S deixa sem faixa; o dono disse "seguir como está" em 10/11 | falta: só a reta e a ponta (`decoracao/InterioresDaSaude.java:683-725`) | F8 | 3-5 |
| D7 | a mangueira na rua | a decoração de dentro não decora a rua, e faltava o lugar do caminhão de bombeiro | falta: o `Bombeiros4C` só publica os sais (`carros/Bombeiros4C.java:43-46`); a mangueira estendida só por dentro | F8 (o contrato na F5) | 4-7 |
| D8 | a geladeira de vacinas como o guardado da farmácia | mudaria o loot | **encolheu**: a geladeira já é guardado (`decoracao/Mobilia.java:754`, desde a 4S), e a Alpha deu a ela o papel REMEDIO, os 9 lugares e o loot (`decoracao/GuardaDaMobilia.java:111`, 118). Falta só o baú da FARMACIA virar ela: hoje vira sempre o armário de remédios (`decoracao/Guardados.java:139`) | F8 | 0,5-1,5 (era 2-4) |
| D9 | a embalagem de comida na cela | o corte 1 da 4D não pôs a cela | falta: só na lanchonete, na quitinete e na escola (`decoracao/Cortes4D.java:38`) | F8 | 1-3 |
| D10 | o painel de botões do forno de padaria (só o modelo) | o forno tem 16 px de largura e as portas, 14 | falta: os 12 modelos `forno_de_padaria*` sem o painel | F8 | 1-3 |
| D11 | o letreiro nos carrinhos ambulantes | não foi feito; o dono disse "fica sem fazer" em 10/11 | falta: nenhum letreiro na decoração | F8 | 2-4 |
| D12 | as bandeirinhas na rua da vila | as ruas da vila não andam no eixo, e o cordão na diagonal pedia um desenho novo | falta: só na quadra (`decoracao/Praca3D.java:38`, 66) | F8 (a parte 2) | 6-10 |
| D13 | as armas largadas da partida às pressas | a 2S cortou: o desenho das armas era do armário aberto da 1F (pedido do dono, 18/10/2026) | falta: a partida às pressas sem arma (`decoracao/InterioresDaBase.java:85`); nenhum bloco de arma no chão | F8 | 4-7 |
| D14 | a vitrine dos blocos da 2R (o dev) | não existe no dev | falta: nenhuma `VitrineDa2R` em `mods/dev` | F8 | 2-4 |
| D15 | os empréstimos no metrô (o assento, o monitor, a placa) | nenhum dos três entrou | falta: "entram quando existirem" (`decoracao/InterioresDoMetro.java:31`); só o abrigo de mangueira entrou (:249) | F8 (a parte 2) | 4-7 |
| R1 | o portão sanfonado nas lojas e nas farmácias ◆ | "por tempo e cota" | falta: o PORTAO_SANFONADO só no metrô (`ruinas/estrada/ObrasDoMetro.java:190`) | F4 | 8-14 |
| R2 | a banca tombada e a banca na praça seca das torres | a banca tem 5 estados, sem o tombado, e só fica na praça da vila e na rotatória | falta: os estados 0 a 4 (`ruinas/BlocosDaRua2R.java:78`); a banca só na praça da vila e na rotatória (`ruinas/estrada/Sinalizacao.java:1531-1556`); a praça seca sem banca (`ruinas/cidade/PrediosDaMetropole.java:36`) | F4 | 5-8 |
| R3 | o degrau entre os lotes ◆ | a altura da calçada é lida pela conta pelos 3 mods | falta: "Fica de fora o degrau entre os lotes" (`ruinas/estrada/CalcadaDosLotes.java:39-41`) | 8.20c (a P25 respondida: o de verdade) | 15-25 |
| R4 | a correia nos silos e no alto-forno ◆ | mudaria a digital ("o dono decide pelas fotos") | falta: a `esteira()` ainda põe a chapa (`ruinas/industria/Desenhos.java:454-478`, chamada em :445 e :792) | F4 | 8-14 |
| R5 | a porta do paiol no chão ou torta ◆ | o desenho do bunker é das Ruínas e a porta ficava fechada | falta: a porta é o portão fechado (`ruinas/militar/DesenhosDaBase.java:969-1001`); a conta `paiolDe` segue na decoração (`decoracao/InterioresDaBase.java:395-398`), e o loot da Alpha a lê (:965-967) | F7 | 6-10 |
| R6 | a cabine da polícia tombada, arrancada da base | o dono disse "seguir como está" em 10/11 | falta: a cabine fechada, aberta ou arrancada, sem a tombada (`ruinas/cidade/Obras4R.java:784-860`) | F4 | 3-6 |
| R7 | a quadra no parque, para a tabela de basquete ◆ | o dono disse "o parque segue sem quadra" em 10/11 | falta: o parque só com a pista de skate e a cabine (`ruinas/cidade/Obras4R.java:975-1010`) | F4 | 6-10 |
| R8 | o barraco do catador e a cerca caída do lixão | ficaram de fora na 4R | falta: o lixão grande só com os fardos (`ruinas/estrada/Lixao4R.java:300-304`) | F4 | 4-7 |
| R9 | o sinal de mastro na garganta do pátio | ficou de fora na 4R | falta: o sinal só na chegada das estações da vila (`ruinas/estrada/Rua4R.java:1050-1100`); nenhum na garganta (`ruinas/povoado/Ferrovias.java:36-46`) | F4 | 2-4 |

O "seguir como está" de 10/11/2026 (D6, D7, D8, D11, R6, R7) já foi decidido: o plano adotou "entram todos", a palavra mais nova do
dono ([[plano]], seção 1.1, o item 38).

## 3. Os achados novos

### 3.1 Os que viram linha da lista (confirmados pelo verificador)

| # | o achado | a prova no código de hoje | frente | M eq |
|---|---|---|---|---|
| A1 | **o painel de anúncio fora do metrô** (⚑ na lista, lista.md:1169-1174): o mupi no abrigo; o outdoor nos telhados das avenidas, na entrada da cidade e nos lotes vazios | só o metrô o põe (`ruinas/estrada/ObrasDoMetro.java:152-168`); "O PAINEL (a ponta do abrigo, o mupi) fica reservado: o corte da onda 1 o tirou" (`ruinas/estrada/Sinalizacao.java:121`); nenhum outdoor nem mupi no código | F4 (o outdoor: pergunta ao dono, seção 8) | 6-12 (leitor) |
| A2 | **o fardo de reciclável no aterro e no pátio de sucata da indústria** (lista.md:1549-1553) | o `Material.FARDO` ainda vira entulho e nenhum desenho o usa (`ruinas/industria/ObrasDaIndustria.java:274-278`); o fardo só no lixão (`ruinas/estrada/Lixao4R.java:300-304`) e no armazém | F4 (a oficina da mina vai com o D2) | 4-7 (leitor) |
| A3 | **os 9 lugares sem dono das Ruínas:** o bloco existe e não chega a um lugar do "Onde" | ver a tabela abaixo | F4 | 15-25, 1 a 4 cada (leitor) |
| A4 | **os 2 lugares sem dono do posto de saúde:** o carro de limpeza (lista.md:525-527) e a bancada de laboratório (lista.md:537-540) | o carro só no corredor do hospital e na recepção (`decoracao/InterioresDaSaude.java:79`); a bancada só no laboratório e na farmácia interna (:83). Cabem nas salas do posto (a espera, a farmácia básica, a vacina) | F8 | 1-2 (verificador) |

Os 9 lugares sem dono (o A3):

| item (a linha da lista) | o lugar que falta | onde ele está hoje |
|---|---|---|
| os estados do cone e do cavalete (lista.md:239-242) | o quartel, o pátio, o porta-malas; a pilha emprestada à garagem | só nos bloqueios (`ruinas/estrada/Rua4R.java:54-56`); no quartel, um cone solto do Carros, sem os estados (`carros/Bombeiros4C.java:27`) |
| a teresa (lista.md:262-264) | na janela da cela do presídio | o muro da delegacia e a muralha (`ruinas/cidade/Obras4R.java:388`, 449-470) |
| a maca de lona (lista.md:407-409) | a garagem e a enfermaria da base | só a barraca hospital (`ruinas/militar/DesenhosDaBase.java:1088-1091`) |
| o extintor sobre rodas (lista.md:413-415) | a linha de voo e o hangar | o heliponto e os tanques (`ruinas/militar/Militar4R.java:23`) |
| a cadeira de campanha (lista.md:419-421) | a guarita | o acampamento, o ninho e a barraca de comando (`ruinas/militar/DesenhosDaBase.java:1093-1100`) |
| o carretel de cabo (lista.md:832-834) | a obra e a feira (emprestado) | os lotes, as subestações e a mina (`ruinas/industria/Obras3O.java:466`) |
| a placa de segurança (lista.md:836-838) | as torres e o aterro | a indústria, as subestações e a mina (`ruinas/mineradora/PlantaDaMineradora.java:1551-1559`) |
| o cartaz colado (lista.md:1088-1091) | as escadas do metrô; o vidro do abrigo | as fachadas, os postes e os tapumes (`ruinas/cidade/Obras3R.java:30`) |
| o pilarete (lista.md:1098-1100) | os acessos do metrô | a frente dos prédios grandes, as esquinas, a praça (`ruinas/estrada/Rua4R.java:57-58`) |

O verificador conferiu os 9 e nenhum entra pela decoração nem pelo Carros (grep). Três pontas talvez não sejam das Ruínas: o porta-malas
(se for o da viatura do Carros, vai à F5), a pilha de cones na garagem e o carretel na obra e na feira (se forem empréstimos da
decoração, vão à F8). A frente confere quem põe antes de pôr.

### 3.2 Os conferidos só pelo consolidador (o verificador não os recebeu)

| # | o achado | a prova | frente | M eq |
|---|---|---|---|---|
| A5 | **a bicicleta encostada fora do poste.** A lista pede "encostada na parede, no muro, na árvore, na lixeira, no poste" (lista.md:1138-1141) | só no poste de luz (`carros/Calcada3C.java:15-28`) e no cano do bicicletário (`carros/Bicicletarios.java:18`); o patinete já encosta na lixeira (o `PatinetesEncostados`) | F5, com o C8 e o C9 (a mesma pose; a parede e o muro têm a barreira do talude do C8) | 2-4 (consolidador) |
| A6 | **o atendimento de solo por tipo de avião.** A lista pede "a do jato médio (a escada na porta); a do jato largo (a ponte e as carretas); [...] a abandonada às pressas (a escada tombada, as malas espalhadas)" (lista.md:770-774) | a cena é a mesma para todo avião (`carros/AtendimentoDeSolo.java:18-40`), e a abandonada tomba a esteira; não há escada nem ponte no arquivo. A 4C2 pôs na largada a carreta tombada, a mesa e a cadeira (:339-350). O caminhão da escada existe (`carros/TipoDeCarro.java:186`), e a ponte de embarque também (`ruinas/cidade/PrediosDoAeroporto.java:240`) | F5 (a escada tombada entra junto da esteira de hoje, sem tirá-la) | 3-6 (leitor) |
| — | **a cabine na avenida (defeito da lista).** A lista põe a cabine "na praça, no parque, na avenida", e a mesma linha diz "a peça no desenho da PRACA e do PARQUE" (lista.md:179-182) | a cabine só na praça (20%) e no parque (35%) (`ruinas/cidade/Obras4R.java:56`) | pergunta ao dono (seção 8) | 0 se a lista for emendada |

### 3.3 Os confirmados que não viram linha nova

- **O corrimão e a faixa-guia no "corredor do posto"** (lista.md:553-555 e 604-607). São defeitos da lista: o posto que as Ruínas
  desenham não tem corredor (`ruinas/cidade/PostosDeSaude.java:42`; `decoracao/Saude4S.java:48-49`). O plano já citava os dois. Vão ao
  dono (seção 8).
- **A tabela de basquete no parque** é o próprio R7.
- **O transformador de poste** (o ANT-3) já existe (`ruinas/estrada/TransformadorDePoste.java`): não é corte. Só o doc 18 se contradiz
  (seção 8).
- **As premissas** confirmadas estão na seção 6: as duas camadas da regra de antes, a tabela das caixas reais, o que o passe não cobre e
  o hatch da B5.
- **Os 8,7% do articulado** são a divergência da seção 5.

### 3.4 Os refutados

- **Os tipos do Carros sem loot** (a empilhadeira, a carroça, o reboque, o gerador). É decisão da L2 da Alpha, travada em teste
  (`carros/loot/CompartimentosDoVeiculo.java:259-262`; o `soOsSemUmDentroFicamFora`).
- **O D8 sairia da F8.** Não sai: o baú da farmácia ainda vira só o armário de remédios (`decoracao/Guardados.java:139`).
- **O "seguir como está" de 10/11 contra o "todos" de 14/11, como divergência nova.** O plano já adotou "entram todos", e os casos são 6,
  não 4.
- **A F2 e a F3 contra o "vazio pelo desenho" do loot.** A mistura é pelo cliente, sem variante nova no servidor, e o `GuardaDaMobilia` lê
  a variante do servidor.
- **A B2 (o declive por prédio) mudando a altura de entrada das lojas, a calçada e o paiol.** Ela só mexeu na ruína solta (a
  `PlantaDaRuina`). A medição prévia na F4 e na 8.20c não é preciso.
- **As criaturas e o abrigo no metrô ou na mina.** O abrigo da V4 é o que o jogador constrói. Nada nas criaturas lê o metrô ou a mina; o
  único elo é o som do bloco, que já está na premissa do som.

Dois parciais viraram nota numa frente e não ganharam linha própria:
- **O javadoc velho da moto** é o próprio C7: a F5 acerta o texto (seção 8).
- **O armário aéreo v5,** que pode zerar na amostra, é decisão da B4 já no main. Vira uma linha na medição da FA, sem custo.

## 4. Os cortes mais antigos (a P26)

A P26 pergunta se os cortes de antes da decoração 3 também entram. O padrão do plano é "sim, na F4, se a F0 confirmar que custam pouco".
As estimativas são do leitor que cruza os mods, nenhuma medida. O consolidador conferiu o ANT-1, o ANT-2, o ANT-10 e o ANT-12; o
verificador, o ANT-3.

| # | o corte antigo | o estado (a prova) | onde entraria | M eq | a proposta |
|---|---|---|---|---|---|
| ANT-1 | o braço da luminária no poste de madeira perto da vila | falta: nenhum `braco_da_luminaria` no código (`18-a-energia.md:148`, 270-271) | F4 | 6-10 | ao dono (P26) |
| ANT-2 | a placa com o número da torre | falta: nenhuma `placa_da_torre`; as letras e os números valem desde 01/11/2026 | F4 | 6-10 | ao dono (P26) |
| ANT-3 | o transformador de poste | **já feito** na 3O | — | 0 | sai da lista |
| ANT-4 | a linha do distrito (da subestação até a linha mais perto) | falta; é traçado de rede e muda as digitais da rede | frente nova | 15-25 | fora do fecho |
| ANT-5 | os alimentadores (do portão da subestação até a cidade) | falta; cortados pelo próprio plano da 1E | frente nova | 20-35 | fora do fecho |
| ANT-6 | a torre estaiada e o estai do poste | parcial: a âncora do estai existe na campanha; na rede, não | frente nova | 8-15 | fora do fecho |
| ANT-7 | a socadora e o caminhão-guindaste da ferrovia | falta (`10-a-ferrovia.md:1721-1722`) | o Carros, cada um um tipo novo | 12-20 cada | fora do fecho |
| ANT-8 | o desvio de cruzamento da ferrovia | falta; muda o traçado dos trilhos | frente nova | 25-40 | não recomendado |
| ANT-9 | o nariz enterrado do avião caído fora da pista | parcial: a cena enterrada existe na metrópole; fora da pista pede a exceção a "nada entra no chão" | depende do dono | 8-15 | fora do fecho |
| ANT-10 | o caminhão da escada na porta 1E do jato regional | pendente do dono desde o M4A2. O doc 13 confere com o código: a escada embutida em metade das portas, nenhuma escada do pátio nas outras | — | 0-5 | segue com o dono |
| ANT-11 | a montadora, a termelétrica e a fábrica solta das vilas | falta (`15-a-industria.md:33-35`) | plantas novas | 40-70 cada | fora do fecho |
| ANT-12 | a trincheira, o muro de concreto do batalhão e o bloqueio na cabeceira das pontes | falta. O ouriço, da mesma lista, já existe (`ruinas/militar/Campanha.java:63-64`) | F7, se o dono quiser | 10-20 cada | fora do fecho |
| ANT-13 | o fardo no aterro sanitário | é o achado A2 | F4 | (no A2) | entra pelo A2 |

**O veredito para a P26.** O braço da luminária e a placa da torre custam o mesmo que um corte médio da F4, como o R7: juntos, de 12 a 20
M eq (~1,3 a 2,2 pontos). Não são baratos o bastante para entrarem calados. Pelo padrão da P26 ("se custarem pouco"), a F0 os deixa fora
até a palavra do dono, e eles não entram na soma da seção 7. Os outros (ANT-4 a ANT-12) mexem na rede, nos trilhos ou em plantas inteiras:
a proposta é deixá-los fora do fecho.

## 5. As divergências: nenhuma frente refaz uma

O dono, em 14/11/2026: "Divergências levantadas: manter como estão" ([[levantamento-cortes]], §5). Os casos em que uma frente chega perto:

| a divergência (a escolha de antes) | quem chega perto | a trava |
|---|---|---|
| a banca na rotatória em 40% (2R) | F4, R2 | O 6º estado não mexe nos 40%: a presença sai de um dado (`ruinas/estrada/Sinalizacao.java:1552`) e o estado de outro (:1615-1616). O risco é o lugar novo: "Uma banca por cidade, no máximo: nunca duas à vista" (:1529). A banca da praça seca só onde a rotatória não sorteou banca, por um dado novo. O 6º estado também usa um dado próprio, e a mistura dos 5 de hoje fica |
| o articulado em 8,7% (4C2) | F6 | Escrever na `RegraDaF6` que o canivete, a tombada e a desengatada só saem entre os articulados que já cabem, sem tirar do mesmo sorteio. A margem do `Articulados.perto` (`carros/Articulados.java:141-150`) decide só os pares que um chunk enxerga |
| a pedra portuguesa em 30%, os pesos da calçada e as tampas (2R) | 8.20c, R3 | O degrau muda a altura entre os lotes, não o sorteio do material: os pesos e os 30% ficam (a regra de antes é a calçada de antes) |
| as catracas do caminhão de lixo (0,567 por caminhada, 0,500 longe da caçamba) | F5, C11 | O pipa entra com sal próprio, num lugar livre do aterro, sem tirar caminhão de lixo |
| o abrigo de mangueira em 47% das estações (4S) | F8, D15 e D3 | Os empréstimos, o varal e a lona entram com sorteio próprio; o abrigo de mangueira (`decoracao/InterioresDoMetro.java:249`) sai igual |
| a prova dos tetos no posto (item 27) | F8, A4 | O carro de limpeza e a bancada entram com sorteio próprio, dentro dos tetos da prova do posto |
| a cabine com a cara BASE_COMUNITARIA, não o PLANTAO | F4, R6 | A tombada pula a cara (`decoracao/Praca4D.java:117-122`), e as outras ficam com ela |
| a perfuratriz em 84% (4C1) | F5, C6 | Os amassados não mudam a presença; se o molde for compartilhado, a perfuratriz sai igual na regra de antes |
| o auto de linha do metrô como tipo novo (4C2) | F7, C4 | O vagão do abrigo se acrescenta depois de todos; o auto de linha não muda |
| a cor da doca; a rede do caminhoneiro sem a do posto; o EPI em 60%; os pares fora do `MESMA_COISA`; o mundo do dev; o teto das cenas; a balança só na estação; o baú no pé da cama; a varanda larga; as bicicletas da doca a 26°; a chance de 78% | nenhuma | — |
| as raridades "anotadas como medidas" (o dono, 01/11/2026: o medido vale) | todas | a regra de antes exata em cada frente |

Os dois casos de verdade são o R2 (com a razão corrigida pelo verificador) e a F6. Os outros são cuidados, para a frente não mexer sem
querer. O "seguir como está" de 10/11 não é divergência: o plano já o resolveu (seção 2).

## 6. As premissas que a Alpha mudou, por frente

O plano mede tudo contra o main de 14/11. A Alpha (19 a 26/11/2026) trouxe o loot nos móveis e nos veículos, o som dos materiais, as
criaturas, os shaders e os 5 consertos de 22/11. Também trouxe o passe "nada dentro de nada": a `CaixasDaMobilia`, a
`RegraDaSobreposicao` e o `Interiores.nadaDentroDeNada`.

- **R0 (vale para todas as frentes).**
  - A "regra de antes" agora tem duas camadas: o passe final roda atrás da `RegraDaSobreposicao` (`decoracao/RegraDaSobreposicao.java:5-35`;
    `decoracao/Interiores.java:1866-1867`). Cada `RegraDaF*` se empilha sobre ela.
  - As digitais de partida são as da 0.2.1: as 79 iguais à base e as 5 novas do 32º expresso (o B1 a B5, `e5262ca5`), não só as da B4.
  - A âncora de hoje: 1.670 casos e 184 GameTests (o `0840f56f`). O plano não usava os casos como piso.
  - O main de partida é o `a1cfbcca`. Custo: +1 a 2 M eq.
- **F1.** O pedido dela já traz a caixa real dos relógios novos e o relógio que não guarda nada (`pedidos/F1.md`). Nada a somar.
- **F2 e F3.**
  - A tabela das caixas reais vale para todo modelo novo nos blockstates da decoração: o `aTabelaDasCaixasEstaEmDia` reprova sem o
    `python lab/caixas_reais.py`. É o mesmo passo da F1: gerar de novo e conferir que o volume não cresce. Cabe no custo.
  - O loot ("vazio pelo desenho") e a tabela do som não se aplicam: a mistura pelo cliente não cria variante no servidor.
  - A P3 respondida tira a caixa murcha, e com ela a única exceção.
- **F4.**
  - O bloco novo de verdade (a cerca caída, se for bloco) precisa da tabela de drop (o `LootTest` reprova bloco sem tabela) e da tag
    `som/*`. A tag só serve ao Sound Physics: a criatura ouve pelo `SoundType` do registro. O estado novo da banca usa a tabela da banca.
  - Na banca, a guarda é por valor (`ruinas/guardam/CandidatosDasRuinas.java:112-114`: só o "0" e o "3" guardam). A tombada nasce sem
    guarda, sem regra nova.
  - A prova do limite roda com a decoração de hoje, com o passe ativo.
  - A B2 não mexeu nas cidades (seção 3.4). Custo: +0,5 a 1 (a tabela e o som).
- **F5.**
  - O C1 cria tipo novo. Ele precisa do caso no `CompartimentosDoVeiculo` e da decisão do que guarda (a proposta: a mercadoria do
    ambulante, numa tabela própria). Sem o caso, o default é vazio (`carros/loot/CompartimentosDoVeiculo.java:262`), e o teste de contagem
    da categoria reprova: a falha não passa calada.
  - O C2 não mexe no loot: a maca vira um grupo escondido por um bit, e o armário da ambulância fica igual.
  - A prova "os outros tipos saem byte a byte iguais" parte do main de hoje. A B5 gerou de novo só o hatch (`c75ee62e`); o sem teto saiu
    igual.
  - Custo: +1 a 2 (o loot do triciclo).
- **F6.**
  - O articulado já tem loot (`carros/loot/CompartimentosDoVeiculo.java:214`, o salão).
  - A caixa do meio do de 3 partes é tipo novo na MAQUINA: o caso e a contagem do teste.
  - A tombada e a desengatada mantêm o compartimento coerente com a pose.
  - A regra dos 8,7% (seção 5). Custo: +1.
- **F7.**
  - O C3 (o dominó, na indústria) e o D2 (a mina, "como a indústria") ficam fora do passe "nada dentro de nada": a indústria não passa
    por ele (`decoracao/InterioresDaIndustria.java:213`, 221). Os dois pedem a prova própria de não sobreposição, e a empilhadeira
    dentro do galpão se reserva antes dos móveis. Estender o passe à indústria é decisão pendente do dono (a lista do depois da B4).
  - O R5 move uma conta que o loot da Alpha lê: a chance nos saqueados e no lacrado sai do `mob.paiol()`
    (`decoracao/InterioresDaBase.java:965-967`). Mover com o mesmo sal prova as digitais da 2S e as chances do loot iguais.
  - As criaturas não leem o abrigo do metrô nem a mina (seção 3.4).
  - Custo: +1,5 a 4.
- **F8.**
  - Todo móvel novo ou de modelo mudado entra na tabela das caixas reais (o `aTabelaDasCaixasEstaEmDia`, que reprova sem o lab): o D1, o
    D5, o D6, o D10 e o D13.
  - Toda variante nova ganha a linha do material no `lab/materiais_da_decoracao.tsv`: o D1, e o D13 se for móvel (o
    `MateriaisDaMobiliaTest` reprova sem a linha).
  - O D3, o D4, o D7, o D12 e o D15 ficam fora do passe (o metrô, a rua e os fios não passam por ele) e pedem a prova própria de nada
    dentro e nada no ar. O D13 fica na base, também fora do passe, mas precisa da caixa real.
  - O D8 encolheu (seção 2).
  - Custo: +2 a +3,5 (as caixas reais +2 a 3; o material +0,5 a 1; o posto +1 a 2; o D8 −1,5 a −2,5).
- **FA.**
  - Medir o armário aéreo v5, o único que pode zerar (o `NadaDentroDeNadaTest`).
  - O medidor confere "só nos lugares dele", não "em todos": as ~16 linhas novas desta F0 entram na medição "em todos os lugares".
  - A âncora nova. Custo: +1 a 3.
- **8.20c.** Nada mudou: a B2 não tocou a calçada (seção 3.4).

## 7. O custo do fecho por frente

O alvo novo soma ao alvo do plano o mínimo dos achados; o teto novo soma ao teto o máximo. Os pontos são da semanal, na régua nova de ~9
M eq por ponto (o plano contava ~5). O que é opcional (a P26, o corredor do posto) fica fora da soma.

| frente | o plano (alvo / teto) | os achados e as premissas (mín / máx) | o fecho (alvo / teto) | pontos (a ~9 M eq) |
|---|---|---|---|---|
| R0 | 5 / 10 | +1 / +2 (as duas camadas da regra de antes, a âncora) | 6 / 12 | 0,7 / 1,3 |
| F0 | 15 / 20 | — (esta varredura) | 15 / 20 | 1,7 / 2,2 |
| F1 | 30 / 40 | 0 | 30 / 40 | 3,3 / 4,4 |
| F2 | 65 / 80 | 0 | 65 / 80 | 7,2 / 8,9 |
| F3 | 45 / 60 | 0 | 45 / 60 | 5,0 / 6,7 |
| F4 | 65 / 80 | +26 / +46 (A1 6-12; A2 4-7; A3 15-25; o dado da praça seca 0,5-1; a tabela e o som 0,5-1) | 91 / 126 | 10,1 / 14,0 |
| F5 | 60 / 75 | +6 / +12 (o loot do triciclo 1-2; A5 2-4; A6 3-6) | 66 / 87 | 7,3 / 9,7 |
| F6 | 50 / 60 | +1 / +1 (o caso da caixa do meio) | 51 / 61 | 5,7 / 6,8 |
| F7 | 65 / 80 | +1,5 / +4 (a prova própria do C3 e do D2, 1-3; o loot do paiol, 0,5-1) | 66,5 / 84 | 7,4 / 9,3 |
| F8 | 70 / 90 | +2 / +3,5 (as caixas reais; o material; A4; o D8 menor) | 72 / 93,5 | 8,0 / 10,4 |
| FA | 35 / 50 | +1 / +3 (as linhas novas no medidor) | 36 / 53 | 4,0 / 5,9 |
| **F1 a F8 e a FA** | **485 / 615** | **+37,5 / +69,5** | **522,5 / 684,5** | **58,1 / 76,1** |
| 8.20c | 35 / 40 | 0 | 35 / 40 | 3,9 / 4,4 |
| **o fecho inteiro (com a 8.20c, a R0 e a F0)** | **540 / 685** | **+38,5 / +71,5** | **578,5 / 756,5** | **64,3 / 84,1** |
| opcional: a P26 (o ANT-1 e o ANT-2, na F4) | — | +12 / +20 | — | +1,3 / +2,2 |
| opcional: um corredor no posto (as Ruínas) | — | +4 / +8 | — | +0,4 / +0,9 |

- **A F4 passa do tamanho de uma frente.** Com 91 a 126 M eq, passa a maior da decoração 3 (a autoauditoria, 92,8). A PROPOSTA é
  dividir:
  - a F4 fica com os 7 cortes, o dado da praça seca e a tabela e o som do bloco novo: 66/82;
  - a F4b leva os achados A1 a A3 (25 a 44 M eq) e paga o próprio custo fixo de uma frente (~15 a 25): alvo ~40, teto ~69.

  Dividir custa um custo fixo a mais: juntas, a F4 e a F4b dão 106/151, contra 91/126 numa frente só. A outra saída é o dono escolher
  quais achados entram. Dos 9 lugares sem dono, 6 são de prioridade C e 3 de B; o painel é A (⚑). A F4b
  roda depois da F4, porque mexe nos mesmos arquivos (a `Sinalizacao`, o `Militar4R`, o `Rua4R`).
- **A ordem pelo custo** (o pedido do dono de 27/11/2026, com as dependências do plano; PROPOSTA):
  1. a F1 (30), que já começou;
  2. a F3 (45) e a F6 (51);
  3. a F2 (65);
  4. a F5 (66);
  5. a F4 (65 ou 91) e a F4b;
  6. a F7 (66,5), que vem depois da F4 e da F5;
  7. a F8 (72), que lê o Carros da F5;
  8. a FA (36), sempre no fim.

  A F1, a F2 e a F3 dividem a família L-decoracao e não rodam juntas. A 8.20c fica dentro do M8.
- **Os cortes mais baratos**, para a ordem dentro de cada frente: o D8 (0,5-1,5), o D9 e o D10 (1-3), o C7, o C9, o C11, o R9 e o D14
  (2-4).

## 8. O que vai ao dono

**As perguntas** (cada uma com a proposta, que vale como padrão):
1. **A P26: os cortes antigos.** O braço da luminária e a placa da torre custam 6 a 10 M eq cada (seção 4). Entram na F4? Padrão: não,
   porque não custam pouco.
2. **O outdoor.** Ele é parte do painel de anúncio (⚑), e a lista aprovada o põe nas cidades de hoje (a ?12 respondida). O plano, porém,
   o trata como proposta opcional da megalópole ([[plano]], 8.25, e a P15: "a lei real os tirou em 2007"). Padrão: o mupi e o outdoor na
   F4, como a lista pede, e a 8.25 só estende à megalópole. É uma palavra só, para não contar duas vezes.
3. **O corredor do posto.** A lista põe o corrimão e a faixa-guia no "corredor do posto", e o posto não tem corredor. Emendar a lista
   para "só o corredor do hospital" (0 M eq), ou as Ruínas desenharem um corredor no posto (+4 a 8 M eq, e as digitais do posto mudam)?
   Padrão: emendar a lista.
4. **A cabine na avenida.** A lista a põe na avenida, e a mesma linha a desenha só na praça e no parque. Padrão: emendar a lista, porque a
   avenida nunca foi desenhada.
5. **A F4 dividida em F4 e F4b** (seção 7). Padrão: dividir.

**A trava de coerência.** Nada foi corrigido; cada caso cita as duas versões.
- **O doc 18 se contradiz.**
  - Ele diz que "o `transformador_de_poste` entrou na 3O" (`docs/arquitetura/18-a-energia.md:148`).
  - Na seção "O que ficou de fora" (`18-a-energia.md:270-271`), põe o mesmo transformador entre os que "não entraram".
  - O código o tem (`ruinas/estrada/TransformadorDePoste.java`).
  - Proposta: vale o código; quem escrever o doc 18 (a F4) acerta o texto.
- **A moto da polícia.**
  - O javadoc (`carros/MotosDaPolicia.java:34`) e o doc 09 (`docs/arquitetura/09-os-carros.md:1157`) dizem que as pinturas de resgate e
    de trânsito "ficam para depois".
  - O código as faz (`carros/Veiculos4C2.java:39-40`, 176-178, 449).
  - Proposta: vale o código; a F5 acerta os dois textos junto do C7. O alforje aberto e o guidão torto, da mesma frase, seguem faltando.
- **O doc 16.**
  - Ele põe entre os "fora desta rodada" o ouriço e o loot do paiol (`docs/arquitetura/16-as-bases-militares.md:564-565`).
  - Hoje os dois existem (`ruinas/militar/Campanha.java:63-64`; `decoracao/InterioresDaBase.java:965-967`).
  - É o registro daquela rodada. Proposta: a F7 anota o que veio depois quando escrever o doc 16.

O leitor deu o ANT-10 como divergência, mas não é: o doc 13 confere com o código (seção 4).

## 9. Os limites desta varredura

- **A lista foi conferida por amostra.** Foram 184 das 315 linhas. Na decoração, a conferência foi pela existência do móvel num gerador
  (os 282 do enum aparecem em algum) e por ~45 linhas à mão. Na lista inteira, o "em todos os lugares" fica para o medidor da FA.
- **Nada foi medido no jogo nem no build.** Os custos novos são estimativas dos leitores, do verificador ou do consolidador.
- **Três pedaços não passaram pelo verificador.**
  - Os 2 achados do Carros (A5 e A6) e a cabine na avenida: o consolidador os conferiu.
  - Os cortes antigos ANT-4 a ANT-9 e ANT-11 seguem só com a leitura do leitor.
- **Algumas linhas de código estavam erradas.**
  - Nos leitores: o D8 apontava a `Guardados.java:187` (as salas do posto), e o certo é a :139.
  - No levantamento de 14/11: a frase velha do doc 09 andou da linha 1082 para a 1157.
  - Este arquivo traz as linhas certas.
- **A porta da pasta não foi tocada.** Este arquivo e a [[lista-do-fecho]] entram na tabela do [[LEIA]] pelo integrador.
