---
title: Os carros abandonados — o mod Carros (os veículos, onde ficam, a pose, os amassados, o desenho)
atualizado: 07/10/2026
cobre: mods/carros (DevilsDenCarros, BlocosCarros, TipoDeCarro, Carro, Frota, Mistura, Pinturas, Amassado, Postura, Vagas, NaFrente, NoPoste, NaCalcada, Bicicletarios, NoTrilho, Pegada, Estacionar, o pacote bloco (BlocoCarro, ParteDoCarro, CarroBlockEntity) e o client (DevilsDenCarrosClient, ModelosDosCarros, ModeloDoCarro, CarroRenderer)), os modelos e as texturas (lab/gera_carros.py, lab/veiculos/, lab/amassados.py, lab/tipos_java.py, lab/previa_carros.py), o gancho Estrada.DEPOIS das Ruínas e os comandos carros e ir_carro do devilsden_dev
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
  quebra o veículo todo (por enquanto não solta nada: a sucata é o M4c).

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
No meio-fio da rua da fachada, com uma chance por prédio (proposta do agente): a viatura na delegacia (25%,
a porta aberta em 40%), a ambulância no hospital (30%, a porta de trás aberta em 35%), o caminhão de
bombeiro no quartel (10%), o escolar na escola (30%), o caminhão-baú no mercado (15%) e no galpão (20%) e a
moto na loja, na farmácia e na conveniência (12%). O lugar é o meio da fachada ou, se ali encosta num carro
da rua ou no mobiliário (o ponto de ônibus), 6 ou 12 blocos adiante; se nada serve, fica sem.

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

### Os carros dos lotes (Vagas)
- **Nas vagas** (as faixas pintadas, Peca.VAGA, de 3 em 3): o estacionamento da metrópole e o da
  frente do mercado e do shopping. Cada lote tem a sua lotação, de 10% a 45% das vagas, pela semente
  do prédio (um quase vazio, outro cheio). O veículo fica no meio da vaga, ao comprido dela.
- **Nos postos:** 35% das bombas têm um veículo do lado, na pista entre as ilhas.
- O veículo só fica onde não há nada de pé no caminho, sobre o chão inteiro do lote e sem passar da
  cerca. 1% de virados; a moto no descanso ou deitada.

### Os blocos que o veículo ocupa (Pegada, BlocoCarro, ParteDoCarro)
- O volume são as caixas do **perfil** do tipo (o capô, a cabine, o porta-malas; o trecho de cada
  acessório entra se o veículo o tem), postas na pose. Em cada coluna de bloco, 16 retas verticais cortam
  o volume; a coluna entra com 3 ou mais acertos, uma célula por bloco, com a altura em oitavos.
- **O bloco do meio** (BlocoCarro) guarda a ficha (CarroBlockEntity: o tipo, onde fica o meio, a pose,
  o estado, os amassados, a cor 2 e os acessórios) e é por ele que o cliente desenha o veículo inteiro.
  **Os pedaços** (ParteDoCarro) são invisíveis, só a colisão; cada um acha o bloco do meio a até 7
  blocos (o ônibus) e 4 camadas.
- Quebrar qualquer pedaço quebra o veículo todo, sem soltar nada.

### Como entram no mundo (Estacionar, Estrada.DEPOIS)
As Ruínas chamam, no fim da construção de cada chunk (depois das estradas, dos prédios e do
mobiliário), os ganchos de `Estrada.DEPOIS`; o Carros põe o dele (Estacionar). Cada chunk põe só as
células dele. Assim o veículo sai inteiro, gere-se primeiro o chunk que for. Um pedaço só entra onde há
ar, planta ou entulho; o do meio entra sempre, menos num bloco da via do trem (o trilho, o da curva, o embutido
na pista, o para-choque: a trava do M4A1a; o NoTrilho já tirou esse carro antes). **Só nasce veículo em chunk novo.**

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
  cubo uma caixa com a caixa de UV de entidade; o cubo girado vira uma sub-parte. O log diz "15 modelos
  de carro lidos".
- Até quatro passadas com a mesma geometria: a **pintura** (tingida com a cor), a **pintura 2** (tingida
  com a cor 2, se o tipo tem), os **detalhes** do vidro dele e a **ferrugem** do grau dele.
- O veículo gira para o rumo, inclina com a rua, assenta e rola. Cada zona mostra a forma dela; cada
  acessório aparece pelo bit dele. A porta aberta gira na dobradiça para fora; o porta-malas sobe,
  levanta ou desce (em X), e o da ambulância e o do baú abrem de lado (em Y). Deitado, a porta de baixo
  não abre e a de cima abre para o céu.
- **As portas do ônibus** (o escolar e o rodoviário são pinturas do mesmo modelo): as duas ficam do lado
  direito e cada uma tem duas folhas que dobram PARA DENTRO (o dono, 07/10/2026: "um ônibus normalmente
  abre para dentro, em duas partes"; antes, abriam como a de um carro). A porta não gira; as folhas, presas
  nas beiras do vão, giram 1,45 radiano cada uma para um lado (TipoDeCarro.portasDobraveis e giroDaFolha: o
  sinal mora ali, [[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]) e ficam de lado na beira do
  vão, dentro do ônibus. Deitado sobre o lado direito, as duas travam.
- É desenhado mesmo com o bloco do meio fora da tela e até 128 blocos.

### Os modelos e as texturas (lab/)
- `python lab/gera_carros.py` escreve os quinze `.bbmodel` e as texturas, por código, com arte nossa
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
  `<tipo>_ferrugem_<1|2|3>.png`. Somam 86 MB na placa de vídeo (06/10/2026; antes dos amassados e dos
  tipos novos, 7 MB).
- **Se o dono mexer nas medidas** de um modelo, o TipoDeCarro muda junto (lab/tipos_java.py imprime a
  ficha; o CarrosTest confere).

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
  nas bordas, com escorridos.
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

### Na conta (NoTrilhoTest, 07/10/2026, o M4A1a)
- **O trilho:** em 400 rodovias de mentira cruzando uma linha reta (de 25 a 90°, num chão que sobe devagar, com a laje),
  42 veículos ficariam na via: 35 ficaram (de rodas no asfalto, com a célula do meio acima do trilho embutido) e 7
  saíram (virados, enterrados, de barranco ou baixos demais). Nenhum batido num poste que não nasce; as reservas da
  cancela entram nas da rodovia (mais de 400).

## Onde quebra, e como se percebe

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
- **Textura trocada no veículo (o vidro no capô):** o gerador mudou a caixa de UV e o jogo leu o
  `.bbmodel` antigo, ou o contrário. Rode o script de novo e reabra o jogo.

## O que conferir antes de mexer

- **Quantos e onde:** as constantes de Frota (o espaço por via, as chances, a margem da praça), a
  Mistura (os pesos por lugar), Vagas (a lotação), NoPoste (os ângulos; a chance do poste batido é do
  PostesDeLuz das Ruínas) e NaCalcada (o espaço, a margem da esquina, a moto ou a bicicleta). Confira pelo
  `/dd carros` e pelas fotos (`/dd ir_carro`, com os filtros por tipo, pose e amassado; no_poste e
  na_calcada).
- **As medidas de um tipo:** o modelo (lab/veiculos/ ou o gera_carros.py) e o TipoDeCarro andam juntos:
  rode `python lab/tipos_java.py TIPO` e o CarrosTest.
- **Uma forma de amassado:** o FORMAS do amassados.py e o Amassado.java (os índices e o RECUO) andam
  juntos; a frente reta, o FRENTE_RETA do amassados.py e o TipoDeCarro.frenteReta (com o avanço de cada
  forma, que o lab/tipos_java.py imprime). Cada forma nova custa
  textura: o ônibus usa 485 das 512 linhas (07/10/2026), e passar de 512 dobra a memória dele.
- **O que abre:** a dobradiça é o "origin" do grupo; o quanto abre, o TipoDeCarro.abertura e o
  tampaDeLado.
- **O M4b (abrir e procurar o loot) e o M4c (a sucata)** entram no bloco do meio (o clique e o
  quebrar) e na ficha (o que já foi aberto).
- **O trilho (M4A1a):** o NoTrilho e a PassagensDaRodovia são só geometria e o greide da rodovia (plano §3.11): nunca
  pedir o perfil do trilho daqui (o custo da rodovia inteira). Os trens do M4A1b, quando entrarem, ficam fora do
  NoTrilho (são da via).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[10-a-ferrovia]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[veiculos-do-dono]]
