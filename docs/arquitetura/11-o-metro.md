---
title: O metrô — o mod Ruínas (M4A1c): quem tem, a rede debaixo das avenidas, o perfil, as estações, a baldeação, os acessos, o estrago e os blocos
atualizado: 26/11/2026
cobre: mods/ruinas (cidade/PlantaDoMetro; estrada/Envelope, PlanoDoMetro, ObrasDoMetro; BlocosDoMetro; bloco/Azulejo, Aduela, LuminariaDeTeto; o metrô e as reservas da PlantaDaMetropole; a escada da estação da praça no canto da rotatória (Rotatoria.chaoParaOMetro e chaoDaPraca, PlantaDaMetropole.cabeDoAcesso, desde 07/10/2026; o afundamento longe do círculo dela, Rotatoria.encostaNaRoda); o passo do metrô no Estrada.place; o afundamento nas reservas da Sinalizacao.daMetropole), os testes PlantaDoMetroTest, EnvelopeTest, PlanoDoMetroTest e PreviaDoMetroTest, lab/gera_metro.py, "o metro" em lab/gera_texturas.py, os comandos metro ir e metro contar (IrNoMetro) e o metrô no mapa da planta (MapaPlanta) do devilsden_dev; os trens parados do mod Carros (VagoesDoMetro, o VAGAO_DO_METRO de lab/veiculos/vagao_do_metro.py, o gancho Estacionar) e os testes VagoesDoMetroTest e PreviaDosVagoesDoMetroTest; a via contínua de 07/10/2026 (o greide linear e as bordas da PlantaDoMetro.Linha, a via do PlanoDoMetro com o nível e a rampa, o aViaDoMetroNaoTemDegrau e o aColunaDeDentroDoTuboFicaAbaixoDaLaje do PlanoDoMetroTest; os truques inclinados dos vagões); o lastro contínuo de 08/10/2026 (o dono do arrancado só com o lastro no PlanoDoMetro e a variante do TRILHO com o estado em 2 bits, PlanoDoMetro.trilho e os leitores dela, no ObrasDoMetro, no VagoesDoMetro e nos testes; o so_lastro do metro ir); a beira da via de 08/10/2026 (o Material.LASTRO_INCLINADO e a variante PlanoDoMetro.inclinado, nivelDoInclinado e cantosDoInclinado; no ObrasDoMetro e no solido do VagoesDoMetro; o aBeiraDoMetroNaoTemDegrau e o aColunaDeDentroDoTuboFicaAbaixoDaLaje do PlanoDoMetroTest); a decoração parte 3 (a frente 1R, 18/10/2026): a parede da parte 3 (os materiais ANUNCIO, MAPA, NUMERO e ORELHAO do PlanoDoMetro, o parede3 e o itensDaParte3, o número da linha no túnel), a base 10 (o chaoEm, o paredesEm e o naLaje da PlantaDoMetro) e os testes PainelDeAnuncioTest e MapaDoMetroTest; desde 05/11/2026, o abrigo no metrô e o lixo da 3I (o Metro3I da decoração); desde 10/11/2026, a lixeira seletiva, a de aro e a de inox no metrô (o Rua4A da decoração, a frente 4A); desde 13/11/2026, o abrigo de mangueira no metrô (o Emergencia4S da decoração, a frente 4S)
---
# O metrô (mod Ruínas, M4A1c)

## O que é

O metrô subterrâneo das metrópoles grandes, a parte M4A1c da fase dos outros meios de transporte ([[transportes-m4a1]];
o texto fiel em [[../design/01-capitulo-1-ambientacao]], "O M4A1"). O dono, 06/10/2026: "Metrôs: exclusivos das maiores
cidades; nas cidades pequenas, não. Nas grandes cidades, os metrôs interligarão a cidade de forma subterrânea." E a
decisão D3, 07/10/2026 ([[respostas-do-ajuste-m4a]]): "Apenas as maiores metrópoles terão metrô e estação; as menores
ficarão sem." Vale também a D1 (a bitola): "Deixe o trilho com 3 blocos de largura, criando um bloco único para ele." O
metrô usa a mesma via da ferrovia ([[10-a-ferrovia]]): o bloco dono TRILHO, o LASTRO (desde a beira da via, 08/10/2026, o
lastro inclinado nas colunas de fora do dono) e o PARA_CHOQUE, na mesma bitola larga.

**O que existe hoje (07/10/2026): a conta, os blocos, a arte e a construção no chunk, visto no jogo** (as fotos em
`docs/design/fotos/m4a1c/`, mundo teste_m4i; o dono aprovou o corte em raio 465, o tamanho da rede e a escada atrás
da calçada em 07/10/2026, [[metro-e-aeroportos-aprovados]]). A metrópole de
raio 465 ou mais (38% delas) tem de 1 a 3 linhas debaixo das avenidas, com as estações, as baldeações, os acessos nos lotes
reservados e o estrago. As fotos são da rodada de integração, pelo integrador (`/dd metro ir` e `/dd metro contar`,
[[05-ferramentas-de-teste]]). **Os trens parados** (o "alguns trens parados" do pedido) estão no mod Carros desde
07/10/2026, feitos na conta e sem fotos ainda: o vagão do metrô e o lugar dos trens (a seção "Os trens parados"). A
"superfície" do estudo (o metrô saindo do túnel até um pátio fora da cidade) não foi feita: o dono não pediu.

Todo o "decay" do pedido ("Todas as estruturas devem apresentar efeitos de decadência e destruição"): o túnel cortado
pelo desabamento, o monte de entulho, o afundamento que abre a pista, o trilho arrancado, os cabos levados, as luminárias
que faltam ou pendem, o azulejo rachado, a ponta da estação que caiu, a escada entulhada e a areia nos degraus, a
cobertura do acesso sem teto, caída ou sumida, e o totem caído. Sem luz: não há energia. O resto é proposta do agente, com
os números medidos abaixo, para o dono julgar pelas fotos ([[nada-com-cara-de-padrao]]: cada detalhe com chance).

## A porta: a pergunta e onde está a resposta

| se a pergunta é… | vá para |
|---|---|
| esta metrópole tem metrô? quantas linhas, onde ficam as estações e os acessos? | PlantaDoMetro (a conta, feita dentro da planta da metrópole), e a seção "A rede" |
| a que altura passa o trilho? por que a estação é plana? | PlantaDoMetro (o perfil) e Envelope, na seção "O perfil" |
| o que vai em cada coluna do chunk (a vala, o tubo, a estação, a escada)? | PlanoDoMetro (a conta) e ObrasDoMetro (o mundo), na seção "As seções" |
| por que nenhum prédio fica em cima da escada do acesso? | as reservas da PlantaDaMetropole (o cabe dos lotes), na seção "Os acessos" |
| por que os carros não ficam em cima do buraco da pista? | o afundamento nas reservas da Sinalizacao.daMetropole |
| quais são os blocos novos e de onde vem a arte? | a tabela "Os blocos", `lab/gera_texturas.py` ("o metro") e `lab/gera_metro.py` |
| como fotografar e contar o metrô? | `/dd metro ir` e `/dd metro contar` ([[05-ferramentas-de-teste]]); o mapa do `/dd planta` |
| como ver os cortes sem abrir o jogo? | o PreviaDoMetroTest (os PNG na pasta da variável `DEVILSDEN_PREVIAS`) |
| onde ficam os trens parados, e como cabem no túnel e na estação? | VagoesDoMetro (o mod Carros), na seção "Os trens parados"; o vagão, em [[09-os-carros]] |
| como fotografar e contar os trens parados? | os tipos vagao e trem_* do `/dd metro ir`, e o `/dd metro contar` ([[05-ferramentas-de-teste]]) |

## Como funciona

### Quem tem metrô
- A metrópole de raio `RAIO_MINIMO` (465) ou mais. O raio é sorteado de 380 a 520, então ~37% das metrópoles (38,3%
  medido). As menores ficam sem metrô e sem estação (D3). As do aeroporto (os 20% maiores) ficam todas dentro.
- **Desde a J2 (26/11/2026: os povoados 30% maiores na área, [[08-cidades-e-estradas]]),** o corte e as chances de 2 e 3 linhas leem o
  raio SORTEADO (`Povoado.raioSorteado`, o de antes da escala; o `PlantaDoMetro.porteDoMetro`), e a fração fica a aprovada. A rede, as
  pontas e o 0,6 do raio da 3ª linha leem o disco (433 a 593 no jogo): as linhas são mais compridas e cabem mais. Pelo disco, sem isso,
  quase toda metrópole passaria do 465.
- O metrô é feito na planta da metrópole (`PlantaDoMetro.de(...)`, chamado pela PlantaDaMetropole) **depois dos quarteirões
  inteiros e antes dos lotes**: os lotes desviam dos acessos (as reservas). A planta guarda o metrô (`planta.metro()`, null
  na metrópole pequena) e as reservas (`reservas()`).
- O metrô não mede o chão cru nenhuma vez: a altura do asfalto de cada avenida sai da planta (`alturaNaLinha()`), e o chão
  dos lotes dos acessos, do chão aplainado (`chaoDaPlanta()`).

### A rede (as linhas)
- **Quantas:** 1 linha; 2 com a chance 0,3 + 0,7·(raio − 465)/40 (todas a partir de 505); 3 com metade disso entre 490 e
  520. Medido em 48 cidades de raio 465 a 520: 1 linha em 11, 2 em 33, 3 em 4.
- **Quais:** sempre debaixo de uma AVENIDA (a linha do centro e cada terceira linha da grade). A linha 1 fica debaixo da
  avenida do centro em 75% (passa debaixo da praça) e numa a 3 linhas dela no resto; a 2ª é a perpendicular, a do centro
  (a cruz) em 60%; a 3ª é paralela a uma das duas, a 3 ou 6 linhas, e cruza alguma perpendicular.
- **As pontas:** a do centro vai até raio − 48; as outras, até a ponta da avenida menos 24, dentro de raio − 32. Em 30% das
  pontas, a linha acaba antes, numa esquina entre 45% e 80% dela (depois dos cruzamentos).
- **A classe:** as linhas do eixo da linha 1 são RASAS (a vala de teto reto); as do outro eixo, FUNDAS (os dois tubos em
  arco). Linhas paralelas nunca se cruzam, e as perpendiculares sempre têm classes diferentes: a funda passa por baixo.
  Com 1 linha só, ela é funda em 30%.
- **A cor:** uma permutação de vermelho, azul, verde e amarelo (os PAINEL das fachadas): a faixa da parede e o totem.
- **Os dormentes:** de concreto em 80% das linhas, de madeira no resto.

### As estações
- **Onde:** a da praça (na linha do centro), uma em cada cruzamento (a baldeação), as do meio entre duas obrigatórias mais
  longe que 3 quarteirões, e para fora, a cada 2, 2,5 ou 3 quarteirões, enquanto a caixa e o rabicho cabem. Sempre numa
  esquina ou no meio da quadra; nunca a menos de 64 blocos de outra.
- **A caixa:** 49 blocos ao longo da linha (`MEIA_CAIXA` = 24 de cada lado) por 17 de largura (até a coluna 8 de cada lado,
  ainda debaixo da avenida: o lote começa na 9). A linha acaba 32 blocos depois da última caixa (o rabicho), no
  para-choque, com a parede de fundo.
- **Os tipos:** na rasa, as plataformas de lado; na funda, a ilha no meio e o mezanino em cima; na baldeação, a funda sem
  mezanino, com o teto encostado na laje de fundo da rasa.
- **Cada detalhe com a sua chance** (por estação): os pilares no meio (70%) ou as vigas no teto (30%); os bancos (60%); a
  bilheteria no mezanino (70%); a linha de catracas (50%); a faixa da cor (85%, com falhas); a ponta que caiu (12%, de 8 a
  14 blocos, menos na praça); o azulejo da cidade (branco, creme ou cinza: por cidade).
- **A estação sem acesso** é recusada (vira túnel), menos a baldeação (chega-se pela outra linha).

### O perfil (a cota do trilho)
- **A cota** é o topo do lastro (a regra da ferrovia). O alvo é 10 blocos abaixo do asfalto na rasa e 18 na funda (h = o bloco
  do asfalto da avenida ali). Desde a via contínua (07/10/2026, [[10-a-ferrovia]], "A via contínua"), a via usa as BORDAS entre as
  fileiras (`Linha.bordas`, px inteiros: a média das cotas das duas fileiras, arredondada; uma ida e uma volta deixam a diferença
  de uma borda à seguinte em até 2 px): o bloco dono de cada fileira fica na linha da borda mais baixa, com o nível (2 a 17 px) e
  a rampa (até 2 px por fileira: 1 em 8), e sobe de uma borda à outra; as vizinhas, em camadas, 1 ou 2 px abaixo (desde a beira
  da via, 08/10/2026, o lastro inclinado: os cantos de cada borda 2 px abaixo dela, sem o degrau de 2 px a cada fileira). A coluna de
  lastro fora da coroa fica como as vizinhas: a do meio da rasa e a de dentro do tubo da funda (|l| = 2, entre a parede do meio
  e a via), por onde a laje do dono passa 0,5 px (⛑ 07/10/2026, a revisão da via contínua: a de dentro da funda ficava no
  `topo` da fileira, até 2 px acima da laje no começo de cada fileira da rampa e no plano dela nos trechos planos; o
  `aColunaDeDentroDoTuboFicaAbaixoDaLaje` do PlanoDoMetroTest confere). O `topo` de cada fileira (o meio, de 2 em 2 px)
  continua servindo às cascas, às plataformas e às passarelas.
- **As faixas:** no túnel, de h − 22 a h − 9 na rasa (o teto em Y + 7 a 2 ou mais abaixo do asfalto) e de h − 30 a h − 17
  na funda; na estação, de h − 15 a h − 9 na rasa e de h − 23 a h − 18 na funda (o teto do mezanino em Y + 15, a 3 ou mais
  abaixo do asfalto).
- **A estação é plana**, de meio em meio bloco (o topo múltiplo de 8 px: a plataforma, 1,5 acima, fica no meio bloco ou no
  bloco inteiro); o **túnel sobe até 1 em 8** (`SUBIDA`; 2 px por bloco) e recupera o que a estação plana perdeu na avenida
  em rampa (as ruas sobem até 1 em 12).
- **O Envelope** (O(n), a conta do estudo): a envoltória aperta as faixas pela subida, numa ida e numa volta; o limitador
  acha o perfil mais perto do alvo dentro delas. **O greide linear** (`PlantaDoMetro.greideLinear`, a via contínua): a cota que
  segue a avenida (de degrau em degrau, com as lombadas de um bloco) vira o fio esticado (`FioEsticado`) no tubo, a até 2 blocos
  dela, com as curvas verticais de raio 400 que cabem no tubo; as 3 fileiras de cada ponta ficam planas num múltiplo de 2 px (o
  para-choque); a saída de cada trecho plano preso (a estação, a ponta) fica dentro da parábola de raio 64 fileiras (o greide sai
  do plano devagar) quando o tubo deixa (onde a avenida obriga a subir logo, a dobra fica: os truques inclinados seguem). As estações entram uma a uma como pinos (na funda, as baldeações primeiro,
  depois a da praça, depois as outras do centro para fora); a que não cabe tenta meio quarteirão para cada lado e, se não
  der, é recusada (a obrigatória, só recusada).
- **A funda debaixo da rasa:** nas fileiras a até 9 da esquina, o topo da funda (Y + 7) fica 3 ou mais abaixo da cota da
  rasa (a laje de fundo dela em Y − 2): `⌊cota da rasa⌋ − 10`. Na baldeação, a funda fica presa nesse valor na caixa
  inteira. A caixa funda com o mezanino nunca fica a menos de uma caixa de um cruzamento.

### As seções, bloco a bloco
l é a coluna a partir do eixo da avenida (o eixo passa no meio do bloco); Y é o bloco do topo do lastro.
- **A vala da rasa** (de −5 a 5): a laje de fundo em Y − 2; as duas vias com o eixo em ±2 (a coroa de 3 colunas: o lastro
  cheio em Y − 1, o TRILHO no dono, o lastro em camadas nas vizinhas, inclinado desde a beira da via; a coluna 0 também de
  lastro); a passarela em ±4, na
  altura do piso do vagão (a cota mais 1,5, de meio em meio bloco); as paredes em ±5; o ar de Y a Y + 5; o teto de Y + 6 a
  Y + 7 (rachado pelo ruído), com a mísula (a escada de concreto de cabeça para baixo) em ±4 e os cabos (o POSTE deitado ao
  longo da linha) em Y + 4. A luminária velha (a do poste) a cada 16 blocos, alternando o lado.
- **A estação da rasa** (de −8 a 8): as plataformas de 4 a 7, com a BORDA_DA_PLATAFORMA amarela em 4 e a calçada no resto;
  o vagão (de 0,55 a 3,45 do eixo, na bitola larga) passa a 0,05 da borda. A parede em ±8: o azulejo de Y + 2 a Y + 5, a
  faixa da cor em Y + 4 e a PLACA_DO_METRO a cada 12. As luminárias de teto em ±5, a cada 4. Os bancos encostados na parede.
  Na estação sem pilares, a viga de metal de través a cada 8: pendurada em Y + 5 por cima das plataformas e encaixada no
  teto (Y + 6) por cima das vias, para o vagão passar; a luminária de teto pula a fileira dela (⛑ 07/10/2026, a revisão: a
  viga inteira em Y + 5 batia no trem mais alto, e a luminária tomava o lugar de um pedaço dela). Nas fileiras das pontas
  da caixa, a parede do fim (só a vala continua).
- **O tubo da funda** (de −7 a 7): a ADUELA em volta; o arco de cada tubo (o ar até Y + 6 na coluna do trilho, ±4; até Y + 5
  em ±3 e ±5, com a mísula em Y + 6; até Y + 4 em ±2 e ±6, com a mísula em Y + 5); a parede do meio de concreto (de −1 a 1),
  com a passagem de emergência a cada 64 blocos; a passarela e os cabos em ±6.
- **A estação da funda** (de −8 a 8, até Y + 15): a ilha de −2 a 2 (a borda amarela em ±2), as vias em ±4, a prateleira em
  ±6 e o azulejo em ±7; o salão até Y + 7; o **mezanino** com a laje em Y + 8 e Y + 9 (o piso de calçada em cima), o vão de
  Y + 10 a Y + 13 e o teto em Y + 14 e Y + 15, as paredes de azulejo em ±8. As duas escadas do mezanino para a ilha (3 de
  largura, no meio da ilha) descem para o centro da caixa, de 6 a 14 blocos dele, furando a laje, com a grade em volta da
  abertura. No mezanino, as catracas (a grade com os vãos) a 17 do centro, a bilheteria (o balcão, o vidro sujo ou quebrado
  e o teto baixo) numa ponta, os bancos e a placa grande.
- **A baldeação** (a rasa em cima da funda, na esquina): da plataforma da rasa, pela parede dela (as colunas −1 a 1 da
  funda, na coluna 8 da rasa), duas escadas descem para fora, 10 ou 11 degraus, até a ilha da funda, de 9 a 19 blocos da
  esquina. O poço tem a casca de concreto em cima do teto da funda, e o vão da escada fura o teto dela.

### Os acessos
- **Onde:** num lote reservado logo depois da calçada da avenida (as colunas 9 a 13 a partir do eixo; a calçada da avenida
  tem só 2 blocos), com o patamar de baixo dentro da plataforma (ou do mezanino) e a escada subindo ao longo do lote.
- **O da estação da praça** (desde a rotatória do centro, 07/10/2026; [[08-cidades-e-estradas]], "A rotatória do centro"):
  a praça de calçada virou o anel e a ilha, e a escada de antes (as colunas 4 a 8, dentro da praça, descendo pelo teto da
  estação) saiu com ela. Agora é a mesma escada da avenida (as colunas 9 a 13, a passagem pelas paredes), com o patamar de
  baixo deslizando do centro para fora (de 3 a 20 blocos dele): ela passa COBERTA debaixo do anel e da calçada de fora e sobe
  no CANTO da praça. Primeiro a escada curta (sem os patamares do meio, o patamar de cima de 1 fileira, a da praça de antes),
  que cabe inteira no quadrado da praça; se não cabe, a comprida, que sobe no lote logo depois do quadrado (a parte de fora
  dele segue a regra dos lotes: `PlantaDaMetropole.cabeDoAcesso`). Por quê: os cantos são a parte da praça de pé (a
  rotatória não tem como ser atravessada a pé) e é ali que as entradas de metrô ficam nas praças de verdade. Debaixo do
  círculo, o chão de cada coluna da escada é um abaixo do asfalto (`Rotatoria.chaoParaOMetro`); no canto, o do calçamento
  dele, na altura do canto (`Rotatoria.chaoDaPraca`; ⛑ 07/10/2026, a revisão: antes, o chão aplainado, que perto das
  diagonais ficava até 2 blocos acima da calçada da rotatória). A escada só cabe se ali
  nada abrir (`PlantaDoMetro.coberta`: nenhum degrau aberto, nenhuma grade, nenhum patamar de cima, nenhum vão até a
  superfície; o PlanoDoMetroTest confere coluna a coluna). O mobiliário dos cantos foge do lote dela.
- **Quantos:** na estação do meio da quadra, 1 (30%) ou 2 (70%), um de cada lado, o lote deslizando ao longo da caixa até
  caber; na baldeação de fora da praça, 2 a 4 (os 4 cantos da esquina); na praça, 2 a 4 (um por canto). Medido (com a
  rotatória e o canto na altura dele, 07/10/2026): 14,4 acessos por cidade (1,64 por estação), 12% deles na praça (56%
  destes com a escada curta, inteira no canto). ⚠ A estação da praça cuja escada não cabe em canto nenhum é recusada (vira
  túnel): com a rotatória, ficaram 17 estações da praça nas 48 cidades de teste (18 com o canto no chão aplainado, antes da
  revisão), contra 22 com a praça de calçada (a escada que sobe depois do
  quadrado esbarra nos quarteirões inteiros das quatro quadras do centro, e a curta não cabe na estação funda demais).
- **A escada:** o patamar de baixo (3 fileiras), os degraus de concreto (um patamar de 2 a cada 6 degraus na avenida, rente
  ao topo do degrau de antes), 3 de pé-direito, o teto enquanto cabe debaixo do chão; depois, aberta para o céu, com a grade
  em cima das paredes e de través onde o teto acaba. Na avenida, a passagem atravessa a parede da estação (a coluna 8) e a
  do lote (a 9). O patamar de cima, calçado e plano na altura do último degrau. O último degrau fica no chão aplainado do
  lote, no meio dele: os degraus são `chão − ⌊piso⌋ + 1` (de 8 a 16, quase todos 8 a 11). O chão do lote varia de 1 de uma
  coluna para outra: onde ele fica abaixo do degrau, o concreto embaixo, e o céu só se abre em cima do degrau (⛑ 07/10/2026,
  a revisão: o patamar do meio ficava 1 bloco alto, o patamar de cima seguia o chão de cada coluna e a limpeza do céu
  apagava o degrau de cima onde o chão do lado era mais baixo; nos três, um ressalto de 1 bloco sem escada).
- **A cobertura** (o estilo, por cidade: as vigas de metal e a chapa enferrujada, ou o concreto e a laje): inteira 30%, sem
  teto (só os pilares) 25%, caída (o teto deitado no patamar de cima) 20%, sumida (os tocos) 25%. Vai do primeiro degrau
  aberto até uma fileira antes do totem: na escada comprida, as 2 primeiras do patamar de cima; na curta, até o último degrau
  (⛑ 07/10/2026, a revisão: na praça de antes, o pilar do canto e o totem caíam na mesma coluna).
- **O totem** (70%): o poste, o painel da cor (as duas cores na baldeação) e a placa do metrô com o símbolo, virada para a
  avenida; caído no chão em 25% deles. O caído, desde as juntas em toda parte (07/10/2026, [[08-cidades-e-estradas]]): arrancado
  e deitado no patamar de cima, para dentro do lote: o pé com a chapa da base (o PecaDoPoste caido_arrancado; a chapa encosta
  na coluna onde ele ficava), o cano no chão (o POSTE_CAIDO) e o painel; os materiais PECA_DO_POSTE e POSTE_CAIDO do plano.
  Antes, o POSTE deitado na meia altura (6 px no ar), com o pé no chão do lote, que fica até 1 bloco fora do patamar (o caído
  partia em dois degraus). O `oTotemCaidoDeitaNoChao` do PlanoDoMetroTest confere pela conferência das juntas (12 metrópoles: 123 de pé, 32 caídos, um deles com o chão do lote 1 bloco fora do patamar; nenhum defeito).
- **O estrago da escada:** entulhada até o teto na metade de baixo (20%: o acesso fechado), o entulho espalhado nos degraus
  (30%), a areia (ou o cascalho) do bioma nos 2 degraus de cima nos pisos de areia e de cascalho (60%).
- **A reserva:** o lote do acesso entra nas reservas da planta, e nenhum lote encosta nele (folga 1). O acesso só nasce onde
  o lote cabe pela regra dos lotes (o círculo, a praça, os prédios já postos, as ruas com a calçada e as rodovias), longe das
  outras reservas, e a 26 ou mais da borda do círculo (ali o chão aplainado é puro).

### O estrago
| o quê | regra (proposta do agente) |
|---|---|
| o desabamento | a cada 96 blocos de linha, a chance 0,12 + 0,3·(0,65 − estado da cidade); de 6 a 14 blocos; longe das caixas (8), das pontas e dos cruzamentos (o lugar escorrega pela janela até caber) |
| CORTADO | (rasa 35%, funda 55%) o entulho enche o vão até o teto, em cone nas pontas; o teto vira entulho e concreto rachado (a terra de cima continua apoiada); o vergalhão pendurado nas fileiras de fora |
| MONTE | (rasa 35%, funda 45%) o monte até Y + 3 (dá para passar), o teto rachado |
| AFUNDAMENTO | (só na rasa, 30%, no meio da quadra: 13 ou mais de toda rua que cruza) o funil do teto do túnel até o topo da pista, raio 1 embaixo e 2 em cima (mais largo em cima: a areia do aterro fica apoiada), a 3,5 do eixo, dentro das faixas de rolamento; o entulho em cone no túnel e no funil, até 3 ou 4 abaixo do asfalto. Nunca encostando no círculo da rotatória (`Rotatoria.encostaNaRoda`): vira MONTE (⛑ 07/10/2026, a revisão: na linha do centro sem a estação da praça, nenhuma caixa afasta o desabamento, e o meio da quadra do centro, a q/2, punha o buraco na boca dela) |
| o trilho arrancado | a cada 64 blocos, 12% de um pedaço de 6 a 20: sobram os dormentes (60%) ou só o lastro (desde o lastro contínuo, 08/10/2026, com o dono só com a laje: abaixo) |
| os cabos | levados onde o ruído é baixo (mais na cidade mais destruída) |
| as luminárias | faltam, pendem por uma ponta ou caíram no chão (só no piso inteiro), pelo dado de cada uma e o estado da cidade |
| o azulejo e o teto | rachados pelo dado de cada bloco |
| a ponta da estação | (12%) o entulho em rampa até o teto do salão (Y + 5 na rasa e na baldeação funda, Y + 7 na funda com o mezanino) contra a parede do fim, o teto rachado, o vergalhão |

- **O carro e o buraco:** a Sinalizacao da metrópole põe o afundamento nas reservas da avenida (`metro().afundamentos()`):
  a Frota desvia dele como desvia do mobiliário. Nada muda no mod Carros.
- **O arrancado só com o lastro guarda o dono** (o lastro contínuo, 08/10/2026; [[10-a-ferrovia]], "O lastro contínuo"): antes,
  o PlanoDoMetro punha na coluna do dono as camadas das vizinhas (1 ou 2 px abaixo da borda mais baixa, de 2 em 2 px), e a rampa
  do metrô sobe 2 px por fileira: um degrau a cada fileira do pedaço, com a divisa escura, ao lado da via lisa. Agora o dono fica
  (o TRILHO de estado so_lastro: só a laje da via contínua), no mesmo plano das fileiras vizinhas. A variante do TRILHO no plano
  ganhou um bit: a ALTURA | o estado << 7 (0 inteiro, 1 só os dormentes, 2 só o lastro: o ordinal do Trilho.Estado, 2 bits) |
  madeira << 9 | rumo z << 10 (antes, o estado em 1 bit, a madeira << 8 e o rumo << 9). ⚑ A conta mora em `PlanoDoMetro.trilho`
  e nos leitores dela (`alturaDoTrilho`, `estadoDoTrilho`, `madeiraDoTrilho`, `rumoZDoTrilho`, e `acimaDoLastro`: o trilho, o
  dormente ou nada acima do lastro); o ObrasDoMetro, o `solido` do VagoesDoMetro e os testes leem por ali. O descarrilado da
  funda continua com o truque da frente no pedaço arrancado (4 px abaixo do topo do trilho: agora 1 px dentro da laje; antes,
  até 3 px acima das camadas, na rampa).
- **Nada solto** ([[../aprendizados/o-que-ficou-solto-desaba]]): o entulho fica no piso ou apoiado; o desabamento nunca
  abre o teto debaixo da terra, menos o afundamento (o funil). Não há água nem lava debaixo da terra ([[agua-nao-gerada]]).

### A construção no chunk (PlanoDoMetro, ObrasDoMetro)
- **A ordem no chunk** (`Estrada.place`): Terraplenagem → as rodovias → os trilhos → os postes → Construcao → Mobiliario →
  **o metrô** (`ObrasDoMetro.construir(...)`) → DEPOIS (os carros). Chamado do Estrada, e não por um gancho DEPOIS: o Fabric
  não garante a ordem dos mods. O afundamento abre a pista pronta.
- **O plano do chunk** é conta pura (`PlanoDoMetro.doChunk(...)`): para cada coluna, as faixas (de y0 a y1, o material e a
  variante) em três camadas: as cascas, os vãos (o vão vence a casca: é assim que a escada fura a parede e a baldeação fura o
  teto) e as peças. Os elementos vêm sempre na mesma ordem: as linhas (a seção de cada fileira), as baldeações, os acessos,
  os desabamentos e as pontas caídas.
- **O mundo** só é lido na própria coluna: o bioma (o aterro, a areia) e o ar debaixo da laje de fundo (a caverna do
  gerador: o aterro do bioma até 12 blocos). O `LIMPAR_ACIMA` (a escada aberta, o funil) é o `Estrada.limparAcima(...)`.
- **Nenhum prédio é cavado:** a Construcao só enche do chão até o piso; o metrô fica debaixo da avenida e da rotatória (até a
  coluna 8; a plataforma do centro da ilha fica em cima da estação da praça, e nada a cava), e o que sobe à superfície fica no
  lote reservado (no canto da praça, para a estação da praça) ou nas faixas de rolamento (o afundamento). Debaixo do círculo
  da rotatória, nem a casca chega no bloco do asfalto.

### Os sorteios
Tudo sai da semente da metrópole misturada com o sal do metrô, nos canais 1200 a 1299 (o plano do M4A1, §3.1): 1200 a
1213 a rede, 1220 a 1228 os acessos, 1240 a 1249 as estações, 1260 a 1268 o estrago, 1280 a 1290 os ruídos e os dados de
coluna. A tabela `CANAIS` e o teste conferem que nenhum se repete nem sai da faixa.

### Os blocos e a arte
| id | classe | estados | o que é |
|---|---|---|---|
| `azulejo` | Azulejo | cor (branco, creme, cinza) × rachado | o ladrilho de metrô (7 × 3 px em fiada corrida), o rejunte, o brilho do esmalte, a sujeira; rachado: a peça caída mostra o reboco |
| `aduela` | Aduela | rachada | o segmento pré-moldado do tubo: as juntas desencontradas, os nichos dos parafusos, a infiltração |
| `laje_de_concreto` | SlabBlock | a laje (a dupla é o concreto); a mesma do cais do terminal (M4A1b): registrada uma vez só, nos `BlocosRuinas` (o `BlocosDoMetro.LAJE_DE_CONCRETO` aponta para ela), e escrita pelo `lab/gera_galpoes.py` | a passarela, o teto de concreto da cobertura |
| `borda_da_plataforma` | SlabBlock | a laje (a dupla, o bloco cheio) | o piso tátil amarelo de alerta, os botões (sem palavra) |
| `luminaria_de_teto` | LuminariaDeTeto | eixo (x, z) × estado (inteira, pendurada, caída) | a calha fluorescente apagada; sem colisão |
| `placa_do_metro` | Letreiro | facing | o símbolo nas duas faces: a frente de um trem (o contorno claro, a janela larga escura, os dois faróis) em fundo azul, sem letra |

- Registrados à parte, em BlocosDoMetro (iniciado depois dos BlocosRuinas), para a mudança ficar num lugar só.
- **As texturas** (`lab/gera_texturas.py`, "o metro", sementes 9701 a 9709; livres: 9705, 9706 e de 9710 em diante): conferidas
  na prévia 3×3 ampliada e a placa em 2×2 ([[../aprendizados/o-icone-pequeno-engana]]); duas correções da prévia: o azulejo
  rachado com duas peças caídas em fiadas vizinhas fazia uma "barra" diagonal repetida (agora uma peça), e a junta das
  aduelas inteira no meio fazia um quadriculado de ladrilho (agora desencontrada).
- **Os JSON** saem do `python lab/gera_metro.py`, com a conferência no fim (cada estado casa com uma chave só, os modelos, os
  ângulos, as texturas e os itens existem). A luminária pendurada gira 22,5° em volta de z na ponta colada no teto (a regra
  da mão direita do FaceBakery, conferida no código do 1.20.1).
- Os reaproveitados: o TRILHO, o LASTRO e o PARA_CHOQUE da ferrovia; o concreto, o rachado, o entulho e a laje dele, o
  vergalhão, a viga de metal, a chapa e a grade enferrujadas, o vidro sujo e o quebrado, os painéis das cores, a escada de
  concreto (os degraus, as mísulas, os bancos), a calçada e a laje dela, o poste (os cabos, o totem; o caído com as peças
  do poste, desde 07/10/2026) e a luminária velha. Os cabos (o POSTE deitado ao longo do túnel) e a luminária velha no teto
  do túnel não são postes de luz: ficaram como eram nas juntas em toda parte.

### A parede da parte 3: os anúncios, o mapa, os números e o orelhão (a decoração parte 3, a frente 1R, 18/10/2026)
O dono, na decoração parte 3: "posters nas paredes, coisas do gênero"; o mapa sem nenhuma letra (a resposta 11); os números pintados (a
resposta 1); a garrafa escura com a onda branca no fundo vermelho pode ficar, sem o nome (a resposta 12). ⚑ O resto é proposta do agente.

- **Os lugares na parede de azulejo da caixa** (a rasa em ±8, a funda e a baldeação em ±7, o mezanino em ±8; nada no túnel além do
  número): entre as placas do metrô (em ds ≡ 6, de 12 em 12), 8 lugares de anúncio de 3 colunas e, em cada módulo de 12, o meio de 2. O
  PAINEL DE ANÚNCIO de 3 × 2 (as 6 peças do `painel_de_anuncio`: a imagem, de 12, nunca a mesma do lugar vizinho; inteiro 40%, desbotado
  25%, rasgado com o cartaz de antes por baixo 15%, sem o cartaz 10%, o acrílico trincado 10%, pior na cidade mais destruída) em 70% dos
  lugares, de Y + 2 a Y + 3 (no mezanino, Y + 10 a Y + 11), só com imagem.
- **A FAIXA DO MAPA da linha** (o `mapa_do_metro`, um ladrilho por estação, em Y + 3, a altura dos olhos): numa parede de cada plataforma
  (90%) e do mezanino (50%), a longa de 8 (as duas vagas de anúncio do módulo e o meio) ou a curta de 3 (uma vaga). Feita da rede de verdade
  (`ladrilhoDaFaixa()`): as estações da linha em ordem, da esquerda para a direita de quem olha; a longa mostra a linha inteira (até 8; a
  mais comprida, as 8 em volta desta), a curta a de antes, esta e a de depois; a baldeação com o anel preto, o você está aqui com o
  alfinete vermelho, o começo e o fim nas pontas da linha; a cor da linha. Inteiro 50%, desbotado 25%, riscado 12%, trincado 8%, o ladrilho
  faltando 5%.
- **Os NÚMEROS pintados** (o `numero_na_parede`, branco ou amarelo com o contorno escuro): o número da estação na linha (de 1 a 9, na
  ordem do s) ao lado de cada placa do metrô, na plataforma; o da linha (de 1 a 3, amarelo) no túnel, a cada 128 fileiras, nas duas
  passarelas, de frente para a via. Inteiro 60%, desbotado 30%, meio apagado 10% (no túnel, 50, 35 e 15%).
- **O ORELHÃO do mezanino** (o `orelhao` de dois blocos, encostado na parede, em metade dos mezaninos, no meio da caixa, onde a faixa não
  está; o mesmo bloco da rua).
- **Nada furado:** o lugar com um acesso, a passagem da baldeação ou a ponta caída perto fica sem nada (o painel sai inteiro ou não sai:
  o PainelDeAnuncioTest confere peça a peça). Na casca, por cima do azulejo (o material `ANUNCIO` e o `MAPA` no fim do Material; o PAINEL
  do plano já era o painel da cor, a faixa); o número e o orelhão são peças na frente da parede (o `NUMERO` e o `ORELHAO`). O sal é o da
  rua da parte 3 (`SAL_DA_PARTE_3`, os canais 2180 a 2189).
- **A prova do limite** (o PainelDeAnuncioTest): na regra de antes (`RegraDaParte3.naRegraDeAntes`), o plano do metrô é o de hoje sem as
  peças novas, coluna a coluna.
- **Para os outros mods** (a BASE 10: o `chaoEm()` e o `paredesEm()` da PlantaDoMetro, a conta pura): o chão da plataforma da rasa, da
  ilha da funda, do mezanino, dos patamares dos acessos, da passagem pela parede e do lastro da caixa, sem as células ocupadas (os
  bancos, as escadas e as aberturas, as catracas, a bilheteria, a laje de entulho, a luminária que pode cair, a ponta caída, o orelhão,
  e no lastro os pilares do meio da rasa); o `naLaje()` diz o chão de meio bloco. O y é o bloco do piso; no lastro, o bloco do topo dele
  (o lastro inclinado da beira ou o dono dos trilhos: nenhum tem a face de cima cheia). Até o conserto do metrô (30/10/2026), o lastro dava o
  y do ar de cima dele (o Y do `PlanoDoMetro`) e as colunas dos pilares (`PlanoDoMetro.pilarDoMeio`); a decoração (a 1F) punha um miúdo ali,
  no ar, e o `Mobiliar` o recusava ([[05-ferramentas-de-teste]], "O metrô vazio nas fotos"). As paredes de azulejo livres (sem as peças da parte 3, sem os acessos e a baldeação), com o rumo
  de quem olha e a altura livre. O `ocupadaNaParte3()` e o `itensDaParte3()` do PlanoDoMetro dizem o que a parte 3 pôs (a mesma conta).
- **O /dd:** `/dd cidade ir painel|mapa|numero INDICE VISTA DIST ALT` (a até 6.000 blocos) e o `/dd cidade contar RAIO`. Desde o conserto
  da onda 1 (25/10/2026), as metrópoles da busca vêm pelas células em volta (`IrNaCidade.metropolesNoRaio`, só as de raio 465 ou mais), e não
  pelo `Rodovias.metropolesPerto`, que só vê as 9 células do meio da caixa; e os miúdos da decoração de fora do metrô (`/dd decoracao_fora ir
  metro`) vêm da cidade inteira, e não da caixa de 512 em volta de quem chama ([[05-ferramentas-de-teste]], "O conserto da onda 1").

### Os trens parados (o mod Carros: VagoesDoMetro e o VAGAO_DO_METRO; 07/10/2026)
O pedido do dono (06/10/2026, [[transportes-m4a1]]): "alguns trens parados"; para tudo, a decadência (a ferrugem "da mesma
forma que temos nos veículos", o vidro quebrado, [[nada-com-cara-de-padrao]]); nada de luz, de água nem de mob. O resto é
proposta do agente, com os números medidos abaixo. Conta pura no mod Carros: lê a planta do metrô (`planta.metro()`) e o plano
das colunas (`PlanoDoMetro.doChunk`, o mesmo que o ObrasDoMetro escreve); nada nas Ruínas lê o Carros.

- **O vagão** (o VAGAO_DO_METRO, o último do TipoDeCarro; o modelo e a arte em [[09-os-carros]], "O vagão do metrô"): 208 x 46
  x 60 px (13 x 2,875 x 3,75 m), 224 px de engate a engate. A meia largura é 1,4375 em todas as formas amassadas (o vão é
  ±1,45: a 0,0625 da borda da plataforma; o CarrosTest confere os cantos girados de todo elemento do modelo); na cota mais
  alta (o topo do trilho em Y + 1,06), o teto fica em Y + 4,81, 0,88 abaixo da luminária velha do túnel raso (o vinco do teto
  leve, um adesivo, passa 0,3 px dele); o piso a 20 px do trilho, 1 px abaixo da plataforma (que fica 1,5 acima do lastro).
- **Quantos:** por linha, nenhum trem (20%), um (60%) ou dois (20%); de 2 a 6 vagões engatados (o meio de dois sorteios: 4 é
  o mais comum). O da frente e o de trás com a cabine para fora (o de trás é a cabine virada, o rumo + 180), os do meio com a
  passagem nas duas pontas.
- **A via:** a da direita do sentido do trem (anda-se pela direita, como nas ruas), com o eixo a ±2 (a rasa) ou ±4 (a funda).
- **Onde (a cena):** PARADO NA_ESTACAO (50%): no meio da plataforma de uma estação, deslizando o que sobra dela; o trem maior
  que a plataforma (47 blocos) passa para o túnel dos dois lados. No túnel (50%): PARADO NO_TUNEL (30% deles: nos trilhos,
  inteiro fora das caixas das estações), DESCARRILADO (35%) e NO_DESABAMENTO (35%). A cena que não cabe vira outra (o
  descarrilado e o do desabamento viram o do túnel e depois o da estação); o trem que não cabe inteiro encurta (os vagões que
  ficaram, refeitos com a cabine no novo último: 2 ou mais).
- **No trilho:** os pivôs dos truques (a ±74 px do meio) no truque apoiado nos dois eixos dele (a ±13 px: a média do topo do
  trilho debaixo de cada um; o topo do trilho é o `Linha.topoDoLastro`, o plano que o bloco dono desenha, mais o TOPO_DO_TRILHO,
  3 px): o rumo é o da linha (as linhas são retas), a inclinação sai das duas alturas, e a conta refaz as fileiras dos pivôs com
  a distância deles no chão (2b·cos) até parar. Desde a via contínua (07/10/2026) os truques se inclinam com o trilho entre os
  eixos (o `Mecanismo`, [[09-os-carros]]): as rodas ficam no trilho também na ponta da estação, onde a rampa muda de uma vez.
- **O descarrilado:** na rasa, o vagão da frente (em 30%, os dois da frente) com os dois truques fora do trilho, escorregado
  para o meio da linha (o pivô da frente a 0,25 a 0,6 do eixo da via, o de trás a 0,4 disso: com o de trás no trilho, a ponta
  de trás ia para fora, na passarela), os dois 4 px abaixo do topo do trilho (nos dormentes), o truque da frente torto de 4 a
  12 graus; de preferência com o truque da frente num pedaço de trilho arrancado (a causa e o efeito), senão em qualquer lugar
  do túnel. Na funda o tubo não deixa o vagão sair de lado: só no pedaço arrancado, o truque da frente caído nos dormentes, no
  lugar, e o de trás num trilho inteiro.
- **Contra o entulho:** o trem parou contra um desabamento da linha (o cortado, o monte ou o entulho do afundamento), o engate
  da frente de 0,05 a 0,6 bloco da fileira de fora (a do vergalhão pendurado); o que ficava além dele acabou ali (o vagão
  esmagado fica debaixo do entulho: nenhum vagão entra num bloco do desabamento). O vagão da frente: sem o vidro (65%) ou
  trincado, um lado pesado (60%), o teto leve (50%), as portas mais caídas. Na rasa, em 40%, ele tombou de lado para o meio da
  linha (o espaço entre as passarelas: a outra via), deitado em cima dos trilhos, torto até 4 graus, e o engate partiu (um vão
  de 0,5 a 2 atrás dele); onde não cabe, fica de rodas.
- **As portas** (cada uma das seis é um acessório do modelo: a folha fechada, meio aberta ou caída no piso, ou o vão aberto),
  porta a porta: na estação, do lado da plataforma, abertas 48%, meio abertas 20%, fechadas 25% e caídas 7%; do outro lado e
  no túnel, fechadas 78%, meio abertas 7%, caídas 6% e abertas 9%; o da frente contra o entulho, fechadas 50%, meio 10%,
  caídas 20% e abertas 20%. As duas folhas da mesma porta nunca caem juntas (deitadas no piso, uma entraria na outra).
- **O resto da ficha:** a caixa de aço (o inox desbotado 60%, o branco 25%, o creme 10%, o cinza-azulado 5%) e a faixa na cor
  da linha, a do PAINEL da estação (`Pinturas.doMetro`); a ferrugem dos veículos (pouca 35%, média 40%, muita 25%:
  `Pinturas.ferrugemDoMetro`; debaixo da terra, sem a chuva, menos que a dos trens da ferrovia); o vidro (inteiro 10%,
  trincado 45%, sem 45%); os amassados (nada 70%; um lado leve ou raspado 18%; um lado e o teto leve 7%; um lado pesado 5%).
- **O vão** (a trava, o Vao do VagoesDoMetro): cada vagão é conferido contra o plano das colunas ponto a ponto do volume (as
  caixas da colisão na pose, com a `PELE` de 0,3 px em cima, a do vinco do teto leve; de 1/4 em 1/4 de bloco ao comprido e de
  lado, de 1/8 na altura, com as faces de fora), com a altura de verdade de cada bloco (o lastro em camadas, o trilho, as
  lajes, a luminária velha de 11 a 16 px, a de teto): nenhum ponto num bloco cheio nem fora do plano (a terra do mundo). Na
  via, a caixa pode entrar até 6 px (`AFUNDA_NO_TRILHO`) abaixo do topo da PILHA dela na coluna (o lastro cheio de baixo e, no
  bloco de cima, o trilho de qualquer nível ou o lastro em camadas; ⛑ 07/10/2026, a revisão: medido só até o topo do próprio
  bloco, o ponto no lastro debaixo do trilho de nível 0 ou 1 parecia raso, e o vagão posto meio bloco abaixo passava em cerca
  de metade dos casos): ela vai do topo do trilho para cima na largura toda, mas o vagão de verdade só desce até ali nas rodas;
  o quadro do truque fica a 2 px, as caixas de equipamento e o engate a 6, a saia a 12; na rampa e onde ela muda de −1/8 a
  +1/8, a beira do truque, a ponta e a lombada debaixo do meio ficam abaixo do topo da via ali (desde a via contínua, a altura do
  trilho na trava é a da borda mais alta da fileira). Fora
  do trilho, até 10 px. E as fileiras (`fileirasLivres`): a 2 ou mais do para-choque, fora do desabamento e da fileira de fora
  dele, fora da ponta da estação que caiu, e os truques de quem está no trilho fora do trilho arrancado. Nada se encosta (o
  retângulo, `Trens.Caixa`, e a altura: a rasa passa por cima da funda na baldeação), a 0,3.
- **Os sorteios:** os sais novos do Carros, 0xCA77_0010 (os trens de cada linha: quantos, a cena, a composição e o lugar) e
  0xCA77_0011 (a ficha de cada vagão), pela semente do metrô (a da metrópole com o sal do metrô). A conta é por cidade, guardada
  pela semente do metrô ("get, calcular fora, putIfAbsent").
- **Como entra no chunk:** pelo gancho DEPOIS do Carros (o Estacionar), depois do ObrasDoMetro no mesmo chunk (o Estrada.place
  chama o metrô antes dos ganchos): os vagões das metrópoles que encostam no chunk (`VagoesDoMetro.perto`, as plantas do
  ObrasDoMetro) cujo meio fica a até o ALCANCE dele. O bloco do meio vai na célula mais baixa livre da coluna do meio (o ar do
  túnel: o vão garante que há uma), os pedaços só no ar; nunca no trilho, na plataforma nem no concreto. Os carros da rua não
  descem ao metrô (a Frota só conhece as ruas), e o vagão do metrô só existe nele.

### Para as próximas rodadas
- **As consultas puras dos vagões** (desde 07/10/2026, o VagoesDoMetro as usa: "Os trens parados", acima): `planta.metro()`
  dá o metrô da metrópole (o `metropolesPerto()` do Rodovias acha as plantas de um retângulo); nele, as linhas (o eixo, a
  classe, a cor, de 'de' a 'ate', e `cotaEm()` e `pisoDoVagao()` de cada fileira, o piso do vagão pela regra dos trens da
  ferrovia) e as estações (o centro, o topo, a baldeação), os desabamentos (o cortado, onde o vagão bate no entulho) e o
  trilho arrancado (`arrancadoEm()`).
- **O vão do vagão** (conferido no código em 07/10/2026): a faixa do vagão é ±1,45 do eixo de cada via, de 0,55 a 3,45 do
  eixo da avenida na rasa (as vias em ±2) e de 2,55 a 5,45 na funda (as vias em ±4). Por cima dela, nada de bloco cheio
  abaixo de Y + 6,0: na rasa, o ar vai até Y + 5 (o teto em Y + 6), a viga das estações sem pilares fica encaixada no teto
  por cima das vias e a luminária velha do túnel (em ±3, a cada 16, alternando o lado) é só a caixa de Y + 5,69 a Y + 6; na
  funda, o ar vai até Y + 5 em ±3 e ±5 (a mísula em Y + 6) e até Y + 6 em ±4, com a luminária velha em Y + 6 a cada 32 de
  cada tubo (a caixa de Y + 6,69 a Y + 7); na estação funda com o mezanino, até Y + 7. O trem mais alto do M4A1b (a
  locomotiva, 68 px de corpo, [[09-os-carros]]) em cima do trilho de 3 px, na cota mais alta (Y + 7/8), chega a ~Y + 5,3:
  cabe. O vagão do metrô tem de caber em 4,8 blocos acima da cota (a luminária do túnel raso, na cota mais alta) e em ±1,45
  de largura (o de 48 px do M4A1b, ±1,5, encostaria na borda da plataforma, a 3,5 do eixo da avenida na rasa): o
  VAGAO_DO_METRO tem 3,94 acima da cota (o topo do trilho, 3 px, e 60 px de alto; 3,96 com o vinco do teto leve) e ±1,4375,
  em todas as formas (⛑ 07/10/2026, a revisão: a cornija do teto leve girava para fora, a ±1,5).
- **As reservas** (`reservas()`, os lotes dos acessos): o aeroporto (M4A1d) não lê o metrô (a cerca dele fica fora da
  metrópole), e o metrô não lê o aeroporto: a ordem de leitura do plano continua sem volta (os povoados → as ferrovias →
  as plantas, com o metrô dentro → os carros).
- **A superfície** (a opção B do estudo: uma ponta saindo do túnel até um pátio do metrô fora da cidade): só se o dono
  pedir.

### A 2R no metrô (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026; ◆)
O pedido do dono e a lista (`docs/design/estudos/decoracao3/lista.md`: a `catraca`, a `maquina_de_bilhetes`, o `portao_sanfonado`). Com a
`RegraDa2R` ligada, o `PlanoDoMetro` põe cinco materiais novos (no fim do `Material`: `CATRACA`, `PORTAO_DE_SERVICO`, `MAQUINA`, `GUICHE`,
`SANFONADO`; o sal da 2R, os canais 2280 a 2295), e o `ObrasDoMetro` os traduz nos blocos do `BlocosDaRua2R`:
- **a catraca** no lugar da GRADE de hoje, nas mesmas colunas da linha do mezanino (|ds| = 17): o pedestal e o braço; inteira (o braço
  travado) 35%, o braço caído (a passagem liberada) 25%, sem o braço 15%, a tampa aberta com o cofre vazio 15%, arrancada (a chapa com os
  parafusos) 7%, tombada 3%; o caminho nunca fecha (o braço não é sólido). **O portão de serviço** na ponta da linha (o lado sorteado,
  fora dos acessos): fechado 30%, aberto 60%, arrancado 10%;
- **a máquina de bilhetes** em 60% dos mezaninos, de 2 a 4 em fila, encostadas na parede do outro lado da bilheteria, por fora da linha
  (ds de 19 a 22): inteira 30%, a tela estilhaçada 30%, arrombada 25%, tombada de cara no chão 10%, sem a frente 5%; **o guichê** no vidro
  da bilheteria (o vidro inteiro 40%, trincado 35%, sem 25%);
- **o portão sanfonado** em 35% dos acessos, no patamar de baixo (a coluna da parede j = 0, u de 0 a 2): fechado com o cadeado, meio
  aberto, aberto (o feixe no canto), arrombado, caído, o cadeado cortado (20, 25, 30, 15, 5 e 5%); **nunca fecha a última entrada aberta da estação** (vira meio
  aberto); na rasa, as catracas em 40% dos acessos (na coluna j = −1) e a máquina em 30% (no patamar, j = 3).
A base 10 (o `chaoEm`, o `livreNoMezanino`) não dá as células das peças da 2R: a decoração não põe nada em cima delas. O `pecasDa2R(m)`
lista cada peça no mundo (o tipo, o bloco, o estado, a estação e a frente), para o `/dd rua2r` e as contas.

### O vagão por dentro (a decoração parte 3, a frente 3C, 31/10/2026)
O VAGAO_DO_METRO ganhou 4 acessórios por dentro (o Carros: `VagoesDoMetro3C`, no `Estacionar.construir`, depois do `VagoesDoMetro.perto`;
[[09-os-carros]], "A decoração parte 3, a frente 3C"): a FAIXA DO MAPA em cima de cada porta (o papel claro com a linha na cor da linha e as
estações, a arte do `mapa_do_metro` da 1R; a de uma porta arrancada, só as marcas), os ANÚNCIOS em cima das janelas (as 12 imagens do
`painel_de_anuncio` da 1R, uns inteiros, outros rasgados), as ALÇAS na barra do teto com os ASSENTOS PREFERENCIAIS perto das portas, e o LIXO
do piso; as variantes de dentro deles pelas peças que faltam da base 9 (as alças penduradas ou caídas; o lixo espalhado ou jogado na ponta
da frente pelo TRANCO do vagão contra o desabamento). Só 4 bits: nenhum acessório vai ao bit 24 ou acima (os da variante dos aviões). Num
sorteio à parte de cada vagão (o lugar, as portas, a cabine e os truques iguais). A câmera: `/dd veiculos3c ir vagao 0 frente 4 1` (dentro, no
corredor).

### O abrigo no metrô e o lixo da 3I (a decoração parte 3, a frente 3I, 05/11/2026)
O pedido do dono é o da decoração parte 3 (a lista, §3.8 e §3.11; as fichas RU 4, 9, 10 e 30). ⚑ Proposta do agente. O código fica na
decoração (`Metro3I`, chamado pelo `InterioresDoMetro.construir` depois do metrô da 1F; a chave `RegraDa3I`), pela base 10 (o
`PlantaDoMetro.chaoEm`), com o sorteio próprio e só nas células que a 1F deixou vazias:
- **O ABRIGO NO METRÔ** (a cena RU 30, uma estação só por metrô): na ponta de um lado da plataforma rasa de bloco inteiro (as 9 estações da
  ponta, as colunas 4 a 7) ou no mezanino da funda sem a baldeação (até a parede dele, a 15); de 6 a 12 colchões em fileira na parede (o
  largado e o dobrado), os catres, as caixas militares e de papelão e os galões no fundo, a mesa dobrável com as cadeiras de plástico, as
  latas e as garrafas no chão, o lixo acumulado na parede; ARRUMADO (as fileiras alinhadas, de costas para a parede) ou REVIRADO às pressas
  (40%: os colchões tortos, as caixas tombadas, o lixo espalhado). Os empréstimos das Ruínas (o catre, a caixa militar, os galões, a mesa
  dobrável) como eles são. Os metrôs só de rasa de meia-laje (~1 em 5) não têm onde pôr os colchões: o sorteio é 25% dos que têm a estação
  (`ABRIGO_ENTRE_OS_QUE_TEM`), ~20% de todos.
- **O LIXO ACUMULADO NO PÉ DA ESCADA** (RU 9): em metade dos acessos abertos (sem o entulho), no patamar de baixo, a célula da beira colada na
  parede do lado, de costas para ela: a areia que desceu (o baixo); só no patamar de bloco inteiro.
- **Os miúdos** (RU 4 e 10): o copo e o perdido (o guarda-chuva, o calçado) na plataforma e na ilha, a embalagem e o copo no mezanino, o
  perdido no patamar; só no piso de bloco inteiro (na meia-laje, a camada fina da 1F).
- **Medido** (o `Frente3ITest.oMetroDa3I`, 80 metrôs; 05/11/2026): o abrigo em 12 de 80 (15%; 65 com a estação de bloco inteiro, 81%; o
  sorteio entre eles 0,25), cada peça numa célula de chão inteiro da base 10, um bloco acima do piso, numa estação só; o pé da escada em
  223 de 1.052 acessos abertos (21%).

### A lixeira seletiva no metrô (a decoração parte 3, a frente 4A, 10/11/2026)
O código fica na decoração (`Rua4A.doMetro` e `construirNoMetro`, chamado pelo `InterioresDoMetro.construir` depois do metrô da 3I; a chave
`RegraDa4A`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4A"), pela base 10: a de aro (70%) e a seletiva de 4 cores no chão de
bloco inteiro da plataforma, da ilha e do mezanino que a 1F e a 3I deixaram vazio (0,4% das células), e a de inox na frente das paredes de
azulejo da plataforma e do mezanino (0,8% delas), de costas para a parede (no mundo, a face firme atrás dentro do chunk). Cada uma passa
pelo PLANO DO CHUNK (`InterioresDoMetro.assentaNoPlano`, a prova do conserto do metrô: o ar no bloco dela e o chão firme embaixo): a 1ª
versão não conferia o chão da de inox, e a parede de azulejo da estação de meia-laje tem o chão de meio bloco na frente; a conta a
contava e o mundo a recusava (a rodada `d3-4a_e`: a de inox mais perto da metrópole das rodadas não estava no ponto da conta). Medido (o
`Frente4ATest`, 20 metrôs; 10/11/2026), só as que assentam: 221 no chão (186 no mezanino, 35 na plataforma) e 26 na parede
(antes da prova, a conta dava 81 na plataforma e 72 na parede).

### O abrigo de mangueira no metrô (a decoração parte 3, a frente 4S, 13/11/2026)
O código fica na decoração (`Emergencia4S.doMetro` e `construirNoMetro`, chamado pelo `InterioresDoMetro.construir` depois do da 4A; a
chave `RegraDa4S`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4S"), pela base 10: o abrigo de mangueira (a caixa vermelha com o
vidro e o carretel; o de parede, no bloco de cima do piso) na frente das paredes de azulejo de 3 de alto ou mais da plataforma, da ilha e
do mezanino, em 1,5% delas, uma vez por célula, fora das células da 1F, da 3I e da 4A. Cada um passa pelo PLANO DO CHUNK
(`Emergencia4S.naParedeDoPlano`: o ar no bloco dele e o azulejo firme atrás, a lição a conta não é o mundo); no mundo, o
`Mobiliar.porNaParede` confere de novo o ar, o veículo e a parede firme. Medido (o `Frente4STest.oAbrigoNoMetro`, 20 metrôs;
13/11/2026): 145 abrigos, em 101 das 215 estações (47%; o teste pede de 20 a 60%: com 4% por parede eram 402, quase toda estação), as
variantes fechado 46, quebrado 23, aberto 15, sem a porta 16, meio fora 20, com o acionador 11, desbotado 14.

### O ambulante na saída do metrô (a decoração parte 3, a frente 4D, 13/11/2026)
O código fica na decoração (`Rua4D.ambulantes` e `construirNoMetro`, chamado pelo `InterioresDoMetro.construir` depois do da 4S; a chave
`RegraDa4D`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4D"), pela base 10 (a `chaoEm` e o `Chao.PATAMAR`): o carrinho ambulante
(o corte 6, a ficha RU 18) no patamar de cima do acesso da estação da praça, só no de 2 fileiras ou mais (a escada curta, de 1 fileira, a
da praça de antes, fica sem: o carrinho de uma célula fecharia a boca), na fileira da boca (a última), na coluna 1 ou na 3 (ao lado da
parede; a do meio fica para quem passa), virado para o meio; fora da laje, longe dos lugares do patinete da 4C (o `Pecas4C2.noAcesso`) e
com o bloco de cima livre no mundo (o carrinho passa do bloco). Medido (o `Frente4DTest.oAmbulanteNoMetro`, 40 metrôs; 13/11/2026): 86
acessos da praça, 36 com o patamar de cima de 2 fileiras ou mais (42%; os outros 50, de 1), e 16 ambulantes (19% dos acessos da praça; a
ficha pede 20%), nenhum na fileira da boca (na amostra, a coluna da beira dela nunca serviu), todos nas de trás dela.

## A via do metrô (a decoração parte 3, a frente 4R, 10/11/2026)
O `estrada/Metro4R`, chamado pelo `ObrasDoMetro.construir` com o MESMO plano do chunk (nada se conta duas vezes; o plano do metrô não muda:
as digitais dele ficam). O TERCEIRO TRILHO na coluna de fora de cada trilho (o lado longe do meio da linha), na altura do trilho, em cima
do lastro da beira (a faixa que vale em cada y é a última do plano que passa por ele: a casca vem antes do ar e do lastro), no lugar do ar ou
da camada inclinada: o estado por trecho de 16 (inteiro com a tábua 50%, sem a tábua 20%, a tábua caída no lastro 12%, torto 5%, arrancado
13%) e ARRANCADO nos trechos arrancados do metrô. A frente aponta para longe do trilho (o desenho cola na beira do sul). O SINAL DO TÚNEL
na parede de fora, na altura dos olhos (y + 2), na saída de cada estação (a 3 da caixa) e a cada 160 da linha: inteiro 55%, com uma lente
quebrada, torto pendurado, caído no chão ao pé da parede; de 3 lentes em 60%. O CONTRATO `Metro4R.autoDeLinha(metro)` (a 4C: o AUTO_DE_LINHA
parado no túnel): em 15% das metrópoles com metrô, a fileira sorteada a 40 ou mais das estações e das pontas, fora dos desabamentos e dos
arrancados, onde o plano tem o trilho. Medido (o Frente4RTest, 9 metrôs): o terceiro trilho em ~19.700 colunas (inteiro 9.083, sem a tábua
3.908, a tábua no lastro 2.032, arrancado 3.465, torto 1.174); o auto de linha em 2. Os números pintados ficaram de fora (o relatório).

**O nível do terceiro trilho (a autoauditoria final da decoração parte 3, 13/11/2026, o item B.5).** O desenho do terceiro trilho era um só
(os isoladores de 0 a 3 px, o trilho de 3 a 5, a tábua de 6 a 7) e batia com o lastro da via no nível 2; o lastro da via fica de 2 a 17 px no
bloco do TRILHO, pelo greide (o `GeometriaDoTrilho.nivelDaAltura`), e está no nível 16 em 1.012 das 1.651 peças da amostra (os mundos 11 e 22,
6 metrôs por mundo, os chunks do meio das linhas): o terceiro trilho ficava afundado na beira, de 12 a 14 px abaixo do trilho da via (o pedido
da autoauditoria dizia "2 px acima em 49 peças"; a medida achou 11 peças 2 px acima e quase todo o resto abaixo). Agora o bloco tem o NÍVEL
(`BlocosDa4R.NIVEL_16`, de 0 a 15 px: o lastro da via no meio do bloco, o da altura mais a meia rampa, menos 2; o `Metro4R.nivel`), o desenho
sobe esse tanto e o lastro (a textura do LASTRO) enche a coluna até o pé dos isoladores (o `lab/r4_transporte.py`: 80 modelos, 320 estados). O
lugar, a forma e o rumo de cada peça não mudam. Medido depois (o `AutoauditoriaCarrosTest` do Carros e o `ViaEFita4C2Test`): o trilho no topo
do da via, a tábua 2 px acima, o arrancado 2 px abaixo, em 1.560 das 1.651; 82 a 1 px e 9 a 2 px. O `AutoDeLinhaDoMetro.caixasDoTerceiro` (o
Carros) lê o nível. ⛑ A reverificação do integrador (14/11/2026): o dono grava o nível da borda MAIS BAIXA (o `GeometriaDoTrilho.dono`: a
entrada e a saída somam a rampa só do lado que sobe), e o `Metro4R.nivel` somava a meia rampa com o sinal: na rampa de descida (-2), o
terceiro trilho ficava 2 px baixo no meio do bloco (os 9 de 2 px e os 2 de 1 px, nas 11 peças dessa rampa; a explicação de antes, "a via sobe
dentro do bloco", estava errada: a medida é no meio do bloco, onde a rampa não soma nada). Agora a meia rampa sem o sinal: no meio do bloco,
1.400 peças no desenho, 236 a +0,5 px e 15 a -0,5 px (o arredondamento do nível ao px nas rampas ímpares); o teste trava em 0,5 px.

**O lugar do terceiro trilho na coluna (a volta do integrador, 13/11/2026).** O trilho de fora da via (o da bitola larga, que o bloco do
TRILHO desenha na coluna da beira) corre de 11 a 13 px do eixo dela, e o desenho de antes punha o terceiro trilho no mesmo lugar (de 11 a 14
px no desenho, o lado da via; o torto e a tábua caída, girados, iam até 16,5, já dentro da via: a peça mais perto a 7,5 px do eixo). Com o
nível do B.5, ele subia para cima do trilho de fora (a tábua por cima dele, nas fotos) e as rodas do auto de linha batiam nele (8 dos 19
autos de linha perdiam a marca). O desenho novo (o `lab/r4_transporte.py`, `terceiro`: 80 modelos refeitos) põe as peças do lado de fora do
trilho de fora, de 0 a 11 px no desenho: os isoladores de 6,5 a 9,5, o trilho de 7 a 9 (o torto girado em volta de 7, encostado em 11), a
tábua de 5 a 10 com os suportes nos isoladores, a tábua caída de 1,5 a 3,5. No mundo, a peça mais perto do eixo da via fica a 13,0 px (o
`AutoauditoriaCarrosTest`). O nível (o B.5) e o lugar novo ficam atrás da `RegraDaAutoauditoria` das RUÍNAS (o nível 0 na regra de antes) e
da do Carros (as caixas e o nível de antes no `AutoDeLinhaDoMetro.pecasDoTerceiro` e no `caixasDoTerceiro`: desde a reverificação, o Carros
lê a dele também, e o desenho novo só vale com as duas); os modelos são um só (o desenho de antes não volta pela regra: ela é só da conta).

**Os retoques do desenho (a reverificação do integrador, 14/11/2026).** A laje do lastro da via cobre a beira inteira (`MEIA_LAJE`, 24,5 px
do eixo) com o topo 2 px acima do pé do terceiro trilho, e os dormentes da via vão até 20 px do eixo: os isoladores de x 1 a 3 e 13 a 15
entravam nas pontas deles com o topo no mesmo plano (as manchas piscavam), e a tábua caída (a forma 2) ficava inteira dentro da laje (saía
igual à forma 1). E a tábua da forma 0, 2 px acima do topo do trilho, encostava na corda de baixo do truque dos vagões (de 14 a 16 px do eixo,
2 px acima do trilho) e, nas rampas, entrava até 1 px nela. Agora os isoladores vão até 3,5 px (o topo 0,5 px acima dos dormentes), a tábua
fica deitada no trilho (de 5 a 6: 1 px acima do topo dele) com os suportes de 3,5 a 5, e a tábua caída vai de 1 a 3 (o pé dentro da laje em
toda rampa, o topo 1 px acima dela); a UV dentro do quadro (0 modelos fora). O auto de linha confere o terceiro trilho pelo envelope de
cada cubo do desenho dele, e o do painel comprido do veículo inclinado (6 blocos na rampa de 4,9 graus) subia e descia 8 px: com o nível
certo, a conta achava o isolador dentro do painel, que passa 6 px acima dele. Com os consertos, o cubo vai em pedaços de até 4 px
(`AutoDeLinhaDoMetro.PEDACO`; na regra de antes do Carros, o envelope inteiro): os 19 autos de linha seguem na marca.

O Carros lê o contrato (a 2ª parte da 4C, 13/11/2026; [[09-os-carros]], "A decoração parte 3, a frente 4C, a 2ª parte"): o
`AUTO_DE_LINHA_DO_METRO` (o `AutoDeLinhaDoMetro`) parado na marca, com as rodas de trem no topo dos trilhos, longe do terceiro trilho e dos
vagões, e os cones (os da via no modelo, os da passarela em bloco); medido nas 19 marcas dos 90 metrôs dos mundos 11 e 22 (16 na marca, 3
andando 6 fileiras; com o terceiro trilho novo da autoauditoria final, os 19 na marca e 19 cones na passarela, antes 22, e os mesmos 38 na
via). E o PATINETE no
patamar de CIMA dos acessos (o `Pecas4C2`; o de baixo saiu: no jogo, a 3I põe o lixo acumulado no pé da escada).

## Medido

### A 2R no metrô (o MetroDa2RTest, 30/10/2026, na conta; as fotos no doc 05)
A prova do limite: de 127.204 colunas do plano das metrópoles do mundo 11, 707 mudaram, todas nas peças da 2R (o ar virou a catraca 87,
a máquina 90, o portão de serviço 34 e o sanfonado 413; a grade virou a catraca 340; a laje virou a soleira 119; o vidro virou o guichê
30); na regra de antes, o plano de antes, coluna a coluna. As catracas: 56 linhas, 392 catracas (inteira 128, o braço caído 113, sem o
braço 58, a tampa aberta 64, arrancada 18, tombada 11) e 46 portões de serviço (fechado 12, aberto 31, arrancado 3); a catraca e o
portão nunca fecham a passagem. O sanfonado em 55 de 162 acessos (34%: fechado 7, meio aberto 15, aberto 16, arrombado 13, caído 4),
nunca na última entrada aberta; as catracas da rasa em 26 de 82 acessos da rasa (32%), a máquina da rasa em 21 (26%); as máquinas em 30
de 58 mezaninos (52%). A base 10: 76.034 células de chão, nenhuma com uma peça da 2R em cima; 657 peças da 2R no piso inteiro.

### Na conta (PlantaDoMetroTest, EnvelopeTest, PlanoDoMetroTest e PreviaDoMetroTest, 07/10/2026)
Num relevo de mentira (o do PlantaDaMetropoleTest, ±9 blocos; uma em quatro cidades num mais acidentado, ±36). Os números
que valem saem do `/dd metro contar` num mundo novo.

| o quê | medida |
|---|---|
| quem tem | 1.219 de 3.179 metrópoles (38,3%) com raio 465 ou mais (80 × 80 quadrados de metrópole); todas as 48 cidades de teste (raio 465 a 520) saíram com metrô |
| as linhas | 1 em 11 cidades, 2 em 33, 3 em 4; 44 rasas e 45 fundas; 1.153 blocos de linha por cidade |
| as estações | 421 (8,8 por cidade): 324 comuns, 17 na praça e 80 de baldeação (40 cruzamentos com estação, de 41); com o canto da praça no chão aplainado (antes da revisão de 07/10/2026), 422, 18 na praça; com a praça de calçada (antes da rotatória, 07/10/2026), 426, 22 na praça |
| o perfil | o trilho de 9 a 24 blocos abaixo do asfalto (55.328 fileiras); nenhuma fileira com o teto encostando no asfalto, nenhuma subida maior que 2 px por bloco, toda estação plana e de meio em meio bloco |
| os acessos | 689 (14,4 por cidade, 1,64 por estação), 86 na praça (48 com a escada curta, inteira no canto da praça); degraus: 524 de 8 a 11, 158 de 12 a 15, 7 de 16 ou mais; nenhum prédio encosta num acesso, e nenhum acesso em outro; todo acesso sobe fora do círculo da rotatória (o PlantaDoMetroTest confere o patamar de cima) |
| os detalhes (07/10/2026, a rodada da revisão) | pilares 304 e vigas 117; bancos 244 de 421; bilheteria 278; catracas 228; ponta caída 42; a cobertura inteira 185, sem teto 173, caída 135, sumida 196; o totem de pé 378, caído 115, sem 196; entulhados 141 |
| o estrago | 112 desabamentos em 48 cidades (56 cortados, 49 montes, 7 afundamentos em 5 cidades); 108 pedaços de trilho arrancado |
| o envelope | 3.000 casos sorteados: a envoltória igual à força bruta em todos (471 viáveis), o limitador dentro das faixas e das subidas |
| a ordem dos chunks | 255 chunks embaralhados numa instância nova (a planta refeita): as 21.826 colunas iguais (o determinismo) |
| a divisa dos chunks | 5 cidades (966 chunks, com 65 acessos, 12 na praça, 8 baldeações, 6 pontas caídas, 6 cortados e 5 montes): as 81.641 colunas feitas chunk a chunk iguais às da cidade inteira feita de uma vez (`doRetangulo`), e nenhuma coluna da cidade fora dos chunks que o metrô diz tocar |
| as escadas | 137 acessos em 8 cidades, 6.081 fileiras de pé em pé (4.413 em degrau, 846 nos patamares do meio): nenhum ressalto de mais de meio bloco sem a escada, nenhum degrau para cima na descida, 2 de altura em todas |
| a superfície | em 6 cidades (1.434 chunks), nenhuma coluna aberta para o céu fora dos lotes dos acessos e dos afundamentos, nenhuma casca acima do chão fora deles, nenhuma coluna do metrô dentro de um prédio (a plataforma do centro da rotatória fica em cima, sem ser cavada) e, desde a rotatória (07/10/2026), debaixo do círculo dela nenhuma coluna aberta nem faixa no bloco do asfalto, mesmo dentro do lote do acesso (desligar a `PlantaDoMetro.coberta` faz este teste e o dos acessos reprovarem: conferido) |
| o afundamento e a rotatória (desde a revisão de 07/10/2026) | 303 cidades com metrô (as três que o código de antes errava, achadas numa busca de 6.000 metrópoles, e mais 300): 44 afundamentos, nenhum encostando no círculo; nas três, as 1.539 colunas do círculo sem faixa no bloco do asfalto. Com a regra desligada, o teste reprova: na de quadra 48 (raio 504, semente 2635) o funil abria 6 faixas na boca; nas de 49 e 51, só o retângulo encostava (conferido) |
| as passagens | 714 colunas de patamar e de passagem (na plataforma, na parede da estação, na do lote e na escada): todas com ar do piso até 2 acima |
| o custo | a planta de raio 500 com o metrô em ~8 ms contra ~5 ms a de raio 460 (o metrô sozinho, ~3 ms) no relevo de mentira: o metrô não mede o chão cru, e a primeira visita de verdade (5,4 s, a do M3c3) fica a mesma; o plano do chunk em ~0,05 ms; ~1.600 blocos escritos por chunk que o metrô toca (no máximo ~9.700, no chunk de uma estação funda) |

### A parede da parte 3 (o PainelDeAnuncioTest e o MapaDoMetroTest, 18/10/2026, na conta; sem rodada no jogo)
- **As peças** (12 metrópoles de raio 470 a 519, o mundo do PlanoDoMetroTest): 127 estações, 1.128 painéis de anúncio (8,9 por estação;
  inteiros 451, desbotados 266, rasgados 163, sem o cartaz 116, trincados 132), todos com as 6 peças e nenhum furado; 1.087 ladrilhos de
  mapa, 921 números, 26 orelhões no mezanino; 7 números ou orelhões debaixo do entulho da ponta caída ou do desabamento (somem, nunca
  voam).
- **O mapa** (10 metrópoles): 151 faixas, 74 longas; em todas, um só você está aqui, as estações da linha em ordem com a baldeação certa,
  o começo e o fim nas pontas.
- **A prova do limite** (6 metrópoles, as caixas das estações): 59.356 colunas, 2.884 com as peças novas; tirando-as, a coluna é a da
  regra de antes, faixa a faixa.
- **A base 10** (4 metrópoles, as caixas das estações): plataforma 6.657 células, ilha 2.291, mezanino 8.761, passagem 428, lastro
  13.711 (sem os pilares do meio, desde 30/10/2026: eram 13.819; os patamares de cima ficam fora da caixa); cada chão firme e com ar em cima
  no plano, a laje de meio bloco certa; o lastro no bloco do topo dele (9.459 no lastro inclinado, 4.252 no dono); 2.114 células de parede
  livres, com o azulejo atrás.

### As prévias (PreviaDoMetroTest)
Os cortes de través (a vala e a estação da rasa, o tubo e o mezanino da funda, a baldeação), os de ao longo (a plataforma,
o perfil das linhas, a escada da avenida e a da praça, a escada do mezanino, a baldeação) e cada desabamento, mais a cidade
vista de cima. Conferidos pelo agente em 07/10/2026: a passagem do acesso chega na plataforma, a baldeação desce da rasa até
a ilha, o funil do afundamento é mais largo em cima, o monte deixa 2 blocos livres. Na revisão (07/10/2026), mais quatro:
a escada com a cobertura inteira e o totem de pé, na praça e na avenida, no meio e na parede do totem (o patamar do meio
rente ao degrau de antes; o totem numa fileira só dele, depois do pilar do canto), a fileira da viga de uma estação rasa
sem pilares (pendurada nas plataformas, no teto por cima das vias) e a ponta caída de uma baldeação funda (a rampa até
Y + 5, o rachado no teto de verdade). É para o agente; quem aprova é a foto. Cada material do plano tem a sua cor
(`cadaMaterialDoPlanoTemCor`, desde 07/10/2026; o que faltar sai no magenta de alerta): na revisão das juntas em toda parte, o
PECA_DO_POSTE e o POSTE_CAIDO estavam sem cor, e o totem caído sumia dos cortes ao longo do acesso (a célula ficava com a cor
da anterior).

### Os trens parados (VagoesDoMetroTest e PreviaDosVagoesDoMetroTest, 07/10/2026)
Nas 48 cidades de teste do PlantaDoMetroTest (raio de 465 a 520; uma em quatro no relevo acidentado). O sólido de cada bloco e
a amostra do volume (de 2 em 2 px) são feitos de novo no teste, em px; a trava do VagoesDoMetro amostra o mesmo volume de 1/4 em
1/4 de bloco. Os dois medem a via até o topo da pilha dela, e o teste da trava confere que nenhum dos dois é cego a isso.

| o quê | medida |
|---|---|
| os trens | 89 linhas: nenhum trem em 19, um em 57, dois em 13; 83 trens pedidos e 83 postos (12 trocaram de cena, 12 encurtados); de 2 a 6 vagões: 13, 14, 32, 17 e 7 trens |
| as cenas | na estação 41, no túnel 27, descarrilados 4 (3 com o truque da frente no trilho arrancado; 5 vagões fora do trilho), contra o entulho 11 (3 vagões tombados de lado); o engate da frente do trem do desabamento: a caixa a 0,38 a 1,04 bloco da fileira de fora |
| os vagões | 323: 114 amassados; a ferrugem pouca 105, média 131, muita 87; o vidro inteiro 33, trincado 143, sem 147; as 1.938 portas: fechadas 1.220, meio abertas 206, caídas 125, abertas 387 |
| no trilho | 630 pivôs de truque: a maior diferença para o topo do trilho da fileira, 0,000 px; as rodas, até 2,18 px (o degrau de 2 px do trilho: a roda não o segue); a bitola, 0,0000. Desde a via contínua (07/10/2026): 632 pivôs a até 0,40 px do trilho (o truque apoiado nos eixos), as rodas a até 0,04 px (o truque inclinado) |
| a via contínua (07/10/2026) | 3 cidades do PlanoDoMetroTest: 11.414 emendas de fileira a fileira, o bloco dono de uma acabando na altura em que o da seguinte começa (290 na divisa dos blocos), 3.938 donos na rampa (remedido na revisão de 07/10/2026; o texto dizia 3.934), 32 pontas planas (o para-choque); toda estação plana nas bordas de dentro; a lombada mais curta do greide, 157 fileiras. A revisão (07/10/2026): a coluna de dentro do tubo da funda em 3.162 fileiras (1.750 na rampa), todas na altura das vizinhas, abaixo da laje. O lastro contínuo (08/10/2026): as emendas passam pelo arrancado só com o lastro (antes, 130 fileiras da via sem dono, que cortavam a conta); agora 11.554 emendas (296 na divisa dos blocos, 140 tocando o arrancado só com o lastro, 56 donos dele na rampa), 3.994 donos na rampa, 0 fileiras sem dono, 0 degraus |
| a beira da via (08/10/2026) | 3 cidades do PlanoDoMetroTest (`aBeiraDoMetroNaoTemDegrau`): 29.516 colunas de lastro inclinado (as vizinhas da coroa, a do meio da rasa e a de dentro do tubo da funda), 29.428 emendas de fileira a fileira (10.861 na rampa, 791 na divisa dos blocos), os cantos da borda dividida iguais: 0 degraus; com as camadas de antes (a conta de antes, GeometriaDoTrilho.topoDaVizinha da borda mais baixa), 6.279 degraus de 2 px. A coluna de dentro do tubo da funda (`aColunaDeDentroDoTuboFicaAbaixoDaLaje`), 3.162, com os cantos de cada borda 2 px abaixo dela. No plano das 6 cidades do teste de contagem, 40.128 blocos de lastro inclinado (e 55.854 de lastro, as camas cheias) |
| o vão | 26.046.720 pontos do volume dos 323 vagões (a caixa com a pele em cima) no plano do metrô: nenhum num bloco cheio nem fora do metrô; a caixa entra na via, até o topo da pilha dela, até 6,00 px no trilho (a lombada debaixo do meio do vagão, onde a rampa muda: o limite, as caixas de equipamento) e 7,19 px fora dele (5,62 antes da revisão, medido só até o topo do próprio bloco; o limite é 10); a menor folga do teto no meio do vagão, 1,13 bloco; o bloco do meio sempre com uma célula de ar na coluna dele |
| a trava não é cega | os 315 vagões no trilho: todos cabem; postos meio bloco abaixo (8 px dentro da via) e erguidos até o teto (a folga dele na coluna do meio, de 1,13 a 4,19 bloco, mais 4 px), todos recusados pela trava e pelo teste; medindo só até o topo do próprio bloco (o jeito de antes da revisão de 07/10/2026), 161 dos rebaixados passariam. Desde a via contínua o dono nunca fica no nível 0 ou 1 (2 a 17 px), e nenhum passaria mais (0 de 316): a pilha fica por garantia |
| o desenho | 1.658 elementos do modelo, de todas as formas e acessórios (o CarrosTest): até 23,00 px de lado, 104,00 na ponta e 60,30 de alto (o vinco do teto leve; a caixa: 23, 104 e 60) |
| na estação | 98 vagões com os dois truques na caixa: o piso a 1,00 px da plataforma, o vão até a borda dela 0,063 bloco; as portas abertas 43% do lado da plataforma e 11% do outro |
| nada se encosta | 1.222 pares de vagões da mesma cidade (a rasa por cima da funda contando), nenhum encostado |
| a ordem dos chunks | 6 cidades, 47 chunks embaralhados numa planta nova e sem nada guardado: os mesmos 37 vagões |
| a trava | os vagões recusados em todas as tentativas: 59 pelas fileiras (o fim, o desabamento, a ponta caída, o arrancado), 2 por outro vagão, 0 pelo vão (com as regras das fileiras, o vão quase nunca recusa: ele é a trava) |
| o custo | 14,4 ms por cidade (a conta dos trens e o plano das colunas que os vagões tocam), uma vez por cidade, guardada; a planta da cidade já é feita para o metrô |

As prévias (os PNG na pasta da variável `DEVILSDEN_PREVIAS`): para um trem de cada cena e classe (e o tombado), o corte ao
longo da via e o de través no meio do vagão da frente, com o volume dos vagões em vermelho por cima dos blocos do plano.
Conferidas pelo agente em 07/10/2026: o trem no trilho seguindo a rampa e a estação plana, o da estação ao lado da plataforma,
o descarrilado da rasa no meio da linha e o da funda no lugar, o tombado deitado entre as passarelas, o do desabamento parado
antes do entulho. É para o agente; quem aprova é a foto.

### No jogo
O metrô foi visto na rodada de integração (07/10/2026, as fotos em `docs/design/fotos/m4a1c/`, mundo teste_m4i; o
`/dd metro contar` diz o tempo das plantas e as medidas do chão; o `/dd metro ir` leva a câmera). Os trens parados, ainda
não: as fotos vêm com os tipos vagao e trem_* do `/dd metro ir`, num mundo novo (só nasce vagão em chunk novo).

## O que esta rodada decidiu e difere do estudo (proposta do agente; a trava de coerência)

- **A via é a da ferrovia** (a tarefa e a D1), e não o TRILHO_DE_METRO de 1 bloco do estudo: cada via é a coroa de 3 colunas
  (o dono no eixo, o lastro dos lados). As medidas do estudo já cabiam: o eixo em ±2 na rasa e ±4 na funda.
- **O piso da plataforma** fica 1,5 acima da cota (o piso do vagão da ferrovia, 1,44: o contrato vertical do plano §3.2), e não
  em Y + 2: a estação é plana de meio em meio bloco (o topo múltiplo de 8 px) para a plataforma caber na laje ou no bloco
  cheio. A laje de fundo fica em Y − 2 (o lastro cheio em Y − 1, como no leito da ferrovia).
- **Os canais** são 1200 a 1299 com o sal do metrô (plano §3.1), e não os 901 a 945 do estudo.
- **O afundamento não lê a Sinalização** (o estudo punha um passo separado, o EstragoDoMetro, depois dela): ele fica no meio
  da quadra (13 ou mais de toda rua que cruza: longe das faixas, dos semáforos e das placas), e é a Sinalização da metrópole
  que lê o metrô e põe o buraco nas reservas dos carros. Sem ciclo, e sem mudar o mod Carros.
- **Mais desabamentos que o estudo** (2,3 por cidade, contra a estimativa de 1,3): o lugar sorteado escorrega pela janela
  até ficar longe das caixas, e o afundamento é 30% dos da rasa (o estudo: 15%), senão ele quase não aparece (2 em 48 cidades
  na primeira medida).
- **A escada da praça** (desde a rotatória, 07/10/2026) é a da avenida, nas colunas 9 a 13, coberta debaixo do anel e aberta
  no canto da praça: a curta (sem patamar no meio e com uma fileira em cima, como a da praça de calçada de antes) quando cabe
  inteira no quadrado; senão, a comprida, com o patamar a cada 6, que sobe no lote logo depois dele. A estação da praça cuja
  escada não cabe tenta, por fim, a da avenida deslizando das pontas da caixa.
- **Os blocos novos** são 6: o azulejo, a aduela, a laje de concreto (desde a integração com o M4A1b, a mesma do terminal), a borda da plataforma, a luminária de teto e a placa;
  o estudo pedia também o TRILHO_DE_METRO (vale o da ferrovia) e o próprio para-choque (vale o da ferrovia).
- **O D3** fica como no plano: o corte em raio 465 (as maiores). A crítica recomendava metrô em toda metrópole; o dono
  decidiu "Apenas as maiores metrópoles". **Aprovado pelo dono em 07/10/2026**, junto com o tamanho da rede (1 a 3
  linhas, uma estação a cada 2 a 3 quarteirões) e a escada num lote logo depois da calçada
  ([[metro-e-aeroportos-aprovados]]).

## Onde quebra, e como se percebe

- **Uma linha sem estação, ou uma cidade grande sem metrô:** o perfil recusou a linha (a funda não coube debaixo da rasa) ou
  todas as estações (sem acesso). O `soAsMaioresTemMetro` reprova a cidade grande sem metrô nas 48 de teste.
- **O teto encostando no asfalto, ou um degrau no trilho:** uma faixa da Classe ou a subida mudou; o
  `oTetoFicaDebaixoDoAsfaltoEOPerfilRespeitaAEstacaoEASubida` pega.
- **A funda batendo na rasa:** a restrição do cruzamento (`CRUZAMENTO`, `DEBAIXO`) ou a ordem do perfil (as rasas primeiro);
  o `aFundaPassaDebaixoDaRasaEABaldeacaoEncosta` pega.
- **Um prédio em cima da escada, ou dois acessos colados:** a reserva não entrou no cabe dos lotes; o
  `osAcessosFicamNosLotesReservadosENenhumPredioEncosta` pega.
- **Um buraco na rua fora do afundamento, ou o metrô aparecendo no chão:** uma seção passou do teto; o
  `naSuperficieSoOsAcessosEOsAfundamentosENenhumPredioCavado` pega.
- **A escada que não chega na plataforma** (uma parede no meio): a ordem das camadas (o vão tem de vencer a casca) ou um
  enfeite no caminho (o banco, a bilheteria, a viga: o `noAcesso` os tira); o `aPassagemDoAcessoChegaNaPlataformaOuNoMezanino`
  pega.
- **Um degrau no túnel na divisa de dois chunks:** algo do plano passou a depender do canto do chunk (o corte na borda, a
  conta com o canto no lugar da coluna, um elemento pulado num chunk que ele toca); o `oPlanoNaoDependeDaDivisaDosChunks`
  pega (compara cada coluna com a da cidade inteira feita de uma vez). O `aOrdemDosChunksNaoMudaNada` pega só a planta que
  muda de uma instância para outra.
- **Um ressalto na escada do acesso** (o patamar fora da altura do degrau, um degrau apagado pela limpeza do céu): o
  `aEscadaDoAcessoSobeDegrauADegrau` pega (anda a escada inteira, de pé em pé, nas 3 colunas).
- **A areia do aterro caindo no afundamento:** o funil ficou mais estreito em cima que embaixo.
- **O céu aberto na boca da rotatória (o funil do afundamento):** o estrago deixou de recusar o afundamento que encosta no
  círculo (`Rotatoria.encostaNaRoda`); o `oAfundamentoNuncaAbreODaRotatoria` pega (as três cidades de antes e mais 300).
- **A escada do metrô abrindo no anel da rotatória, ou um bloco de concreto no asfalto dele:** o chão da escada debaixo do
  círculo deixou de ser um abaixo do asfalto (`Rotatoria.chaoParaOMetro`) ou a `PlantaDoMetro.coberta` deixou de recusar a
  escada aberta ali; o PlanoDoMetroTest (a superfície) e o PlantaDoMetroTest (o patamar de cima fora do círculo) pegam.
- **A estação da praça sumindo em muitas cidades:** a escada não acha canto (os quarteirões do centro tomaram o lote depois
  do quadrado, ou a escada curta não cabe nele); o PlantaDoMetroTest reprova abaixo de 10 acessos da praça nas 48 cidades.
- **O bloco roxo e preto:** o nome do modelo não bate (`python lab/gera_metro.py` reprova) ou a textura não foi gerada.
- **O carro em cima do buraco da pista:** a Sinalizacao.daMetropole deixou de pôr o afundamento nas reservas da avenida.
- **Um vagão do metrô dentro da parede, do teto, da luminária ou da plataforma:** a seção mudou (o Y + 5, a passarela, a
  plataforma 1,5 acima, a luminária) ou o vagão cresceu; a trava (o Vao do VagoesDoMetro) recusa o vagão e o
  `nenhumVagaoEntraNumBlocoDoMetro` reprova (o volume inteiro contra o plano). Muitos trens a menos ou encurtados: a trava
  recusando (o `asContagensDeCadaCidade` mostra por quê).
- **O trem do metrô flutuando ou afundado no trilho:** a regra do topo do trilho (o T da fileira mais 3 px) mudou num lado
  só; o `osPivosFicamNoTopoDoTrilho` pega.
- **Um vagão no entulho, na ponta caída ou com o truque no trilho arrancado:** as fileiras proibidas (`fileirasLivres`); o
  `nuncaNoDesabamentoNemNaPontaCaidaNemComOTruqueNoArrancado` pega.
- **O lastro em degraus no arrancado só com o lastro** (o lastro contínuo, 08/10/2026): a via voltou a pôr as camadas na coluna
  do dono; o `aViaDoMetroNaoTemDegrau` reprova as fileiras sem dono (eram 130 nas 3 cidades de teste). **O trilho de um rumo ou
  estado trocado** (o trilho em x numa linha norte-sul, os dormentes no lugar do lastro): alguém desmontou a variante do TRILHO à
  mão, com os bits de antes; a conta é a do `PlanoDoMetro.trilho`.
- **Uma marca escura a cada fileira na coluna do meio da rasa** (a beira da via, 08/10/2026: a foto `tr_metro_so_lastro.png`): a
  via voltou a pôr as camadas nas vizinhas; o `aBeiraDoMetroNaoTemDegrau` reprova (os cantos da borda que duas fileiras dividem).
  A variante do inclinado só pela `PlanoDoMetro.inclinado` e os leitores dela.
- **Os vagões mudam com a ordem dos chunks:** algo da conta deixou de ser só da planta do metrô (a semente); o
  `aOrdemDosChunksNaoMudaNada` pega.

## O que conferir antes de mexer

- **O metrô é feito dentro da planta da metrópole** (no computeIfAbsent dela): nada nele pode pedir outra planta, a
  Sinalização ou o Rodovias (o "Recursive update"). Ele só lê a planta e o Povoados.
- **A ordem na planta:** os quarteirões inteiros → o metrô → os lotes. Mexer nela muda quem fica com o lugar.
- **A ordem no chunk:** o metrô depois do Mobiliario e antes do DEPOIS; o afundamento abre a pista que a Estrada fez.
- **Um canal novo** entra na tabela `CANAIS`, dentro de 1200-1299; o teste reprova o repetido.
- **As medidas da seção** (as colunas, o Y + 5, a passarela, a plataforma 1,5 acima) andam junto com o vagão do metrô
  (±1,45 do eixo de cada via, o piso a 1,44 acima do lastro, nada cheio abaixo de Y + 6 por cima das vias: "O vão do vagão",
  acima): mexeu numa, rode o VagoesDoMetroTest (o volume dos vagões contra o plano) e olhe as prévias dos trens.
- **Os trens parados** (as chances, os tamanhos, as distâncias) são as constantes do topo do VagoesDoMetro (proposta do
  agente); a ordem dos sorteios (os trens de cada linha, depois a ficha de cada vagão) muda tudo o que vem depois: medir de
  novo e trocar a tabela de "Os trens parados" no Medido. Um material novo no PlanoDoMetro precisa da altura dele no
  `solido` do VagoesDoMetro (o que não está lá conta como cheio) e no do teste.
- **A variante do TRILHO** (desde o lastro contínuo, 08/10/2026, o estado em 2 bits): só pela `PlanoDoMetro.trilho` e pelos
  leitores dela; um estado novo da via entra também no `acimaDoLastro` (a altura da pilha no `solido` do VagoesDoMetro).
- **A textura e a UV andam juntas:** a da luminária de teto (as faixas do difusor, da chapa e das pontas) no
  `lab/gera_texturas.py` e no `lab/gera_metro.py`.
- **Os números** (o corte do raio, as chances, as profundidades) são proposta do agente: mudar um pede rodar os testes do
  metrô e trocar as tabelas de cima.

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[10-a-ferrovia]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[transportes-m4a1]] · [[respostas-do-ajuste-m4a]] · [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]]

> **A J2, a reverificação (28/11/2026):** no mapa do jogo, as 7 entradas a mais dos quarteirões inteiros entram antes do
> `PlantaDoMetro.de` e tiram do metrô 4 estações e 16 acessos em 150 metrópoles (a medida da reverificação; a 2ª passada depois do metrô
> não coube no custo). Contra o mapa de antes, o metrô do jogo ainda cresce com o disco: nas 12 metrópoles do `PlantasEscaladasTest`, as
> estações 46 → 56 e os acessos 78 → 94.
