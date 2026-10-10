---
title: Estudo M4A2h — a destruição (a queda de avião dentro da metrópole)
atualizado: 10/10/2026
cobre: o que um avião comercial grande faz ao cair dentro de uma metrópole, virado modelo de blocos (a descida, a faixa de cada família, os prédios, as ruas, o fogo, o avião se partindo, o entulho, a idade, a vista de longe, a variedade e o que não pode acontecer); só leitura, tudo proposta do agente
---

# Estudo M4A2h: a destruição (10/10/2026)

O estudo foi só de leitura: não mexi no projeto, não rodei o jogo. O pedido do dono está em
[[../../01-capitulo-1-ambientacao]], "A queda de avião dentro das metrópoles" (e na memória [[queda-na-metropole]]): "quando a
cidade já está de pé, simular realmente o avião caindo, levando tudo com ele", "passar rasgado e quebrar tudo no caminho dele",
"destruindo prédios e ruas. Vai ser realmente uma catástrofe"; 1 em 20 metrópoles; o ermo fica como está. **Tudo o que o dono não
disse é proposta do agente**: os jeitos, os números, a ordem das peças, o fogo e as regras abaixo.

As referências usam a raiz `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`, com as abreviações:
- **AQ**: `mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Arquiteto.java`; **CO**: `…\cidade\Construcao.java`; **PM**:
  `…\cidade\PlantaDaMetropole.java`; **PdM**: `…\cidade\PrediosDaMetropole.java`; **PdA**: `…\cidade\PrediosDoAeroporto.java`;
  **PR**: `…\cidade\Predio.java`; **ES**: `…\estrada\Estrada.java`; **RO**: `…\estrada\Rodovias.java`; **PL**: `…\estrada\PostesDeLuz.java`;
  **SI**: `…\estrada\Sinalizacao.java`; **PI**: `…\estrada\Piso.java`; **BR**: `…\ruinas\BlocosRuinas.java`; **BA**: `…\ruinas\BlocosDoAeroporto.java`
- **CA**: `mods\carros\src\main\java\com\devilsden\carros\CenasDosAvioes.java`; **CQ**: `…\carros\CenasDasQuedas.java`; **QU**:
  `…\carros\Quedas.java`; **AV**: `…\carros\Avioes.java`; **PdV**: `…\carros\PinturasDeAviao.java`; **FR**: `…\carros\Frota.java`;
  **PO**: `…\carros\Postura.java`; **TC**: `…\carros\TipoDeCarro.java`; **CR**: `mods\carros\src\client\java\com\devilsden\carros\client\CarroRenderer.java`
- os docs: **doc 08** = `docs/arquitetura/08-cidades-e-estradas.md`, **doc 11** = o metrô, **doc 12** = os aeroportos, **doc 13** = os aviões.

Três tipos de número: o que tem fonte no código ou num doc (citado); as **medidas de avião e os casos reais** (conhecimento geral,
não medido aqui; 1 bloco = 1 m, como no doc 13); e o resto, **proposta do agente**, para calibrar no teste e julgar nas fotos.

---

## 0. A resposta curta

1. **O avião não cai num ponto: ele entra raspando, numa linha.** Toda metrópole já tem de 23 a 28 explosões esféricas da guerra
   (PM:267-273). O que separa a queda delas é a LINHA: os altos dos prédios cortados num mesmo plano que desce, a faixa aberta no chão,
   o sulco na rua e a fuligem que sobe de um lado só. Sem a linha, a queda vira "mais uma explosão".
2. **Três jeitos** (proposta): o **rasante pela avenida** (35%: "o piloto tentou a avenida"), o **rasante pela grade** (45%: atravessando
   os quarteirões na diagonal) e o **mergulho** (20%: a queda íngreme, curta, a cratera e o quarteirão arrasado).
3. **A faixa é a silhueta do avião arrastada pela linha** (a fuselagem, as asas com o diedro, os motores, a deriva), que encolhe à medida
   que as asas quebram. No miolo sai tudo; na casca sai o concreto e o aço fica: a mesma regra das explosões (AQ:788-813).
4. **Cada prédio cai numa de cinco classes** pela altura da linha nele: só o sopro, o alto cortado, o rasgo nos andares, o arrasado, só a
   asa. O alto cortado de vários prédios, alinhado, é o que se vê de longe.
5. **Nada solto:** o corte entra no Arquiteto **antes** do desabar (AQ:72-73), e por isso o que ficou sem ligação cai e vira entulho
   ([[../../../aprendizados/o-que-ficou-solto-desaba]]); mais uma regra nova, o **balanço** (a laje a mais de 4 blocos do apoio cai), para
   não sobrar meio prédio pendurado.
6. **Onde ele para sai da cidade, não de um número fixo:** o avião tem uma força (os blocos que ele consegue arrancar) e gasta nos prédios
   e no arrasto; bater de frente numa torre o para cedo, passar por cima de casas o deixa ir longe.
7. **O avião se parte na ordem da cidade:** as asas de fora nas primeiras fachadas, os motores jogados para a FRENTE, a cauda inteira
   ficando para trás (muitas vezes a maior peça), a fuselagem em 2 a 4 pedaços, o tonel da asa no centro do fogo, o nariz contra a última
   fachada. As cenas e as seções do mod Carros são reaproveitadas (o destroçado, o partido, o cravado, a cauda de pé).
8. **O fogo é estático e antigo:** o chão queimado, as plumas de fuligem que sobem das janelas, e um **bairro queimado** em volta; nenhum
   bloco de fogo, de fumaça ou de líquido.
9. **De longe** (o jogo desenha até ~192 blocos com 12 chunks): o skyline com o degrau em linha reta, a mancha preta e a cauda.
10. **A escala:** numa metrópole de raio 460 (~665.000 m², ~880 prédios: doc 08, "As metrópoles"), a faixa mais o bairro queimado de
    um jato largo típico (400 × 50 de faixa e o bairro de raio 85) cobrem ~6% do chão; os aviões menores, de 1 a 3%; e a queda toca de 1 a
    5% dos prédios. A cidade continua a mesma em volta, e a catástrofe é um lugar que o jogador acha.

---

## 1. O que o código já dá, e o que isso obriga

| # | Fato (com a fonte) | Consequência para a queda na metrópole |
|---|---|---|
| F1 | A metrópole tem raio de 380 a 520, quarteirões de 46 a 57, uma avenida a cada 3 linhas (PM:20-40, 64). A avenida tem 15 blocos de uma borda à outra (doc 08, "A avenida"); o lote começa a 9 do meio da avenida e a 6 do meio da rua (PM:55-56), com 12 a 22 de frente e até 20 de fundo (PM:65-67). | A asa de um jato largo (meia envergadura 23,7 a 30,2) passa da calçada e entra de 15 a 21 blocos nos lotes dos dois lados da avenida: a avenida é a "pista" em que a fuselagem cabe e as asas não. |
| F2 | O andar tem 4 blocos (PR:14). As torres dos quarteirões inteiros têm de 16 a 28 andares, 64 a 112 blocos (PM:635); as do centro, de 10 a 24; os edifícios, de 4 a 14; o desenho da torre vai até 14 acima do topo (PdM:51). | O primeiro toque fica de 12 a 70 blocos acima da rua; a torre de 112 não é atravessada: é cortada no alto ou para o avião. |
| F3 | As explosões: 8 + raio/25, de raio 8 a 22, até 72 acima do centro (PM:267-273); o estado da cidade de 0,25 a 0,65 (PM:242). | A cidade já está quebrada. A queda tem de ler como outra coisa: linha, direção e fuligem de um lado. |
| F4 | O Arquiteto desenha o prédio inteiro e depois estraga, nesta ordem: o alto que cai, as feridas, o desabamento de um lado, as explosões (miolo a 0,7 do raio: tudo; casca: o `cortar`, que tira o concreto e deixa a viga em 80% e a coluna de aço em 70%), os buracos; depois `desabar` (as seis faces até o chão; um terço do que cai vira entulho), o monte do lote e o entulho dentro (AQ:46-80, 724-842, 1325-1339, 1372-1432, 1434-1475). | O corte da queda é mais um estrago, aplicado no mesmo lugar, antes do `desabar`: nada flutua de graça, e o entulho dentro cai nos andares abertos pela queda. |
| F5 | O desabamento de um lado (6 andares ou mais: a fatia de 30 a 65% cai acima de um andar, a quebra inclinada, o aço na borda; AQ:873-895, 1047-1083) e o monte dele na rua: altura de 2 a 5, raio de 4 a 10, 70% entulho, 22% concreto rachado, 8% viga; só em chão firme, a até 3 do pé do prédio, nunca em outro lote (CO:146-196, 163, 489). | O colapso parcial do prédio rasgado e o monte que vai para a frente já têm a ferramenta: só mudam o lado (o de onde o avião entrou) e o rumo do monte (o do avião). |
| F6 | O desenho de cada prédio é feito uma vez e guardado (RO:500-504) e é lido por 7 lugares de produção: CO:103, AV:333, `Estacionar.java`:59 e 66, `Maquinas.java`:117 e 278, `Paleteiras.java`:145, `NasPistasDeTerra.java`:78. | O prédio cortado tem de ser o mesmo para todos (os carros das vagas, as peças do avião no piso): o corte mora no que a planta já entrega a eles, não num passo de bloco depois. |
| F7 | Já existe o queimado nos prédios: `PrediosDoAeroporto.queimar` (uma esfera: o vidro some, o concreto vira `Peca.QUEIMADO`, PdA:279-298), e o `QUEIMADO` vira o `concreto_queimado` (CO:364); o `chao_queimado` também existe (BA:42-43). | Há os blocos do fogo. Falta a regra: a esfera é a "mancha" que a lição reprova; o fogo sobe ([[../../../aprendizados/a-mancha-grande-vira-pele-de-onca]]). |
| F8 | O mobiliário tem os estados: o poste de luz INTEIRO, BATIDO, TOCO, CAIDO, SUMIDO (PL:39); o semáforo, a placa e o abrigo (SI:109-115). | A rua da queda só força estados que já existem: nenhum bloco novo para os postes e as placas. |
| F9 | Os carros têm as posturas de rodas, na diagonal, de lado, tombado e capotado (PO:21); a ferrugem dos carros vai até 3, e as camadas 4 e 5 (o destroço e o queimado) são só dos aviões (PdV:248-265). | O carro capotado e jogado já existe; o carro QUEIMADO não (é arte nova por tipo, ou a versão barata da seção 5.3). |
| F10 | As cenas do avião: o destroçado com o t de cada papel (os motores de 0,15 a 0,45, as asas de 0,35 a 0,7, a cauda de 0,6 a 0,85, a fuselagem de 0,7 a 1; CA:2780-2788), o lado em σ = 3 + 0,08·d (CA:2929), a cauda de pé em 60% (CA:87), de 12 a 30 peças e de 30 a 90 miúdos (CA:92-93), o fogo de 5 a 25 pela meia envergadura (CA:2909); o partido (CA:2247), o nariz cravado (CQ:60), o que caiu do céu (CQ:213); os montes em volta de 35% das soltas (QU:57). | O avião da cidade é montado com as mesmas cenas, com outra ordem (a da cidade) e outro chão. O contrato fica: o desenho encosta no chão firme, um dono por célula, nada se encosta, nenhuma listra (doc 13). |
| F11 | O mod Carros já lê o desenho dos prédios para pôr avião dentro deles (o piso do hangar: AV:333). | As peças podem ficar no piso de um andar rasgado ou na laje de um prédio cortado: a conta sabe onde é firme. |
| F12 | A ordem no chunk: a terraplenagem, os chãos, a rotatória, as ruas, os trilhos, os postes, os prédios, o mobiliário, o metrô e, por último, os ganchos do mod Carros (ES:127-163). | As marcas da rua (o sulco, os montes) vêm depois das ruas e dos prédios e antes do mobiliário; o carro e o avião, por último. |
| F13 | O metrô raso tem o teto do túnel 2 ou mais abaixo do asfalto (doc 11, "As faixas"); o afundamento já abre a pista num funil registrado nas reservas da Sinalização. | O sulco em cima do metrô fica com 1 de fundo; a cratera do mergulho nunca fica em cima dele. |
| F14 | O avião é desenhado até min(256, 16 × os chunks de alcance), ~192 blocos com 12 chunks (CR:56; doc 13, "O desenho"); a foto de cima tem de ficar abaixo das nuvens, Y 192 (doc 08, "As metrópoles"). | "Ver de longe" é ver de dentro da cidade (ela tem de 760 a 1.040 de lado a lado). |
| F15 | 1 em 20 metrópoles, ~98 metrópoles por mundo de teste de 98 × 98 km (o pedido; a memória [[queda-na-metropole]]). | ~5 quedas por mundo de teste, ~1 a cada ~1.900 km²; a chance de um mundo sem nenhuma é 0,95^98 ≈ 0,7%; quem visita 15 metrópoles acha uma com 1 − 0,95^15 ≈ 54%. Com 5 por mundo, cada uma pode ser diferente das outras. ⛑ 10/10/2026 (a crítica, 19): o "~98" estava errado; são ~122 metrópoles por mundo de teste (de 104 a 136) e ~6 quedas (medido na parte a: 31 em 609, 6,2 por mundo); a chance de um mundo sem nenhuma, 0,95^122 ≈ 0,2%. |

---

## 2. A descida

### 2.1 Os três jeitos (proposta)

| jeito | chance | ângulo da descida | rumo | o rasgo (do primeiro toque até parar) | a cena do mod Carros |
|---|---|---|---|---|---|
| **rasante pela avenida** ("o piloto tentou a avenida") | 35% | 5 a 10° | ao longo de uma avenida, torto de 4 a 12° | largo 200 a 520, médio 160 a 400, regional e turbo-hélice 110 a 300 | o PARTIDO (2 ou 3 grupos de barriga) no fim da avenida; as asas de fora nas fachadas dos dois lados |
| **rasante pela grade** (atravessa os quarteirões) | 45% | 7 a 14° | de 20 a 70° das linhas da grade | largo 180 a 480, médio 140 a 360, regional e turbo-hélice 100 a 260 | o DESTROÇADO com a ordem da cidade (7.1) |
| **mergulho** (a queda íngreme) | 20% | 25 a 50° | qualquer | o campo para a frente, 40 a 120 | o NARIZ CRAVADO na cratera (50%) ou a CAUDA DE PÉ no monte (50%: o "caiu do céu") |

Os dois rasantes são o "passar rasgado" do dono; o mergulho é a "catástrofe" concentrada, o quarteirão inteiro no chão. Os casos reais
(conhecimento geral) cobrem os três: o jato que desce sobre um bairro ainda voando, raspando o que é mais alto, e o que cai quase de bico.

### 2.2 A linha de descida

- **O toque no chão (P):** no chão aplainado da cidade, a 0,15 a 0,6 do raio a partir do centro, onde ficam as torres e os edifícios (as
  zonas até 0,55; doc 08, "As metrópoles") e onde o jogador passa (a rotatória, o metrô). Nunca na rotatória, salvo o fim da avenida da
  cruz (7.3).
- **O rumo:** no rasante pela avenida, o eixo de uma avenida que passa a até 0,6 do raio, torto de 4 a 12° (reto demais vira trilho de
  bonde: a fuselagem nunca fica exatamente no meio); no rasante pela grade, de 20 a 70° de qualquer linha; no mergulho, qualquer um. **Na
  metrópole com aeroporto** (~20% delas, doc 12), em 50% o rumo aponta para a cabeceira da pista, ±25° ("o pouso que não chegou"), e a
  família é a da classe do aeroporto (o regional sem o jato largo).
- **A rolagem:** de 0 a 20°, o lado sorteado. A asa de baixo bate primeiro: o corte fica mais baixo e mais fundo daquele lado, e a ponta
  dela risca o chão antes da fuselagem (5.1). No mergulho, não conta.
- **A linha:** de P para trás, subindo na tangente do ângulo: o fundo da faixa desce **1 bloco a cada 4** (14°) **a 11 blocos** (5°)
  andados. O **primeiro toque** é o primeiro prédio, vindo de fora, cujo alto alcança a faixa. A linha só serve se, nos rasantes, ela
  pega **2 prédios ou mais acima do térreo** antes de P e o primeiro toque fica de **12 a 70** acima da rua; senão, outro P e outro rumo
  (até 32 tentativas; o ermo usa 48, doc 12). A parte no ar (do primeiro toque a P) fica de 80 a 350.
- **A velocidade** (conhecimento geral: um jato comercial se aproxima a 240-300 km/h, 67 a 83 m/s) não aparece no jogo: ela vira o
  comprimento do rasgo e a distância das peças jogadas para a frente. A 75 m/s, 400 blocos passam em ~5 s: não há freio, o avião só para
  pelo que derruba.

### 2.3 Onde ele para: a força do avião (proposta)

Cada avião tem uma **força F** (os blocos sólidos que ele consegue arrancar), sorteada ±25% em volta do valor da família. Cada bloco
sólido no miolo da faixa custa 1, cada um da casca 0,5 (sai só o concreto), e cada bloco andado no chão custa o **atrito**. Ele para
quando F acaba. Cada asa tem a sua **resistência W**: quando os blocos que aquela asa arrancou passam dela, a asa quebra ali (3.2).

| | turbo-hélice | jato regional | jato médio | jato largo |
|---|---|---|---|---|
| força F | 2.000 a 3.000 | 2.500 a 3.500 | 4.500 a 6.500 | 8.000 a 12.000 |
| atrito no chão, por bloco | 10 | 12 | 18 | 28 |
| resistência de cada asa W | 120 | 120 | 200 | 350 |
| o alvo do rasgo inteiro | 100 a 300 | 100 a 300 | 140 a 400 | 180 a 520 |
| o alvo do arrasto no chão (de P ao fim) | 40 a 140 | 40 a 140 | 50 a 180 | 60 a 240 |

Os valores de F e do atrito são o ponto de partida; quem manda são os alvos, medidos num teste com as plantas de verdade (o chão de mentira
calibrado pelo jogo: [[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]). Daí sai, sem sorteio, a **parada na torre**: se o
que resta de F é menor que o miolo da faixa dentro do próximo prédio (uma torre de 16 a 28 andares tem milhares de blocos ali), o avião para
DENTRO dele: o nariz e a frente da fuselagem de 10 a 25 blocos para dentro do térreo e do primeiro andar, a fachada de cima desabada sobre
eles (o desabamento de um lado pelo lado da entrada, AQ:1047), a cauda e o resto do lado de fora. Esperado em 10 a 20% das quedas (medir).

---

## 3. A faixa: a silhueta de cada família

### 3.1 As medidas (do código e do doc 13; 1 px = 1/16 m)

| | turbo-hélice | jato regional | jato médio | jato largo |
|---|---|---|---|---|
| envergadura | 27,05 (doc 13, o intermunicipal) | ~25,5 sem a ponta curva (doc 13, o nacional) | ~34 a 36 (a referência: 35,8) | 47,4 (curto) ou 60,4 (médio e longo) (doc 13, o internacional) |
| fuselagem, Ø | ~2,9 (raio de 23 px) | 3,19 (51 px) | ~3,9 (raio de 31,5 px) | 5,63 (45 px), o eixo a 5,5 do chão |
| motores, do eixo | ±4,1 (66 px), na asa ALTA (`FamiliasIntermunicipais.java`:107) | ±4,0 (64 px) (`FamiliaJatoRegional.java`:30) | ±5,75 (92 px) (`FamiliaJatoMedio.java`:30); nacele 4,7 × 2,25 (TC:205) | ±9,34 (149,4 px) (`FamiliasInternacionais.java`:67); nacele 7,6 × 3,1 (TC:354) |
| altura com a deriva | 7,65 | ~9,7 | ~11,8 | ~16,8 (5,5 + 2,8 + a deriva 8,5 acima da coroa) |
| comprimento | 22,7 ou 27,2 | ~31,7 ou 36,2 | 3 comprimentos | 55,0, 61,5 ou 68,0 |

As famílias da queda na cidade (proposta; o dono falou dos "aviões grandes", e o gatilho foi o turbo-hélice e o jato largo que não achavam
lugar no ermo): **jato largo 40%, jato médio 30%, turbo-hélice 20%, jato regional 10%**; o teco-teco e o bimotor nunca (pequenos demais para
uma catástrofe; os deles ficam nas pistas de terra e no ermo). Num mundo de teste: ~2 largos, ~1,5 médio, ~1 turbo-hélice e ~0,5 regional.

### 3.2 A faixa em blocos (proposta)

A faixa é o corte que a silhueta faz ao andar pela linha, no plano de través (o lado `l` a partir do eixo, a altura a partir do eixo da
fuselagem), girada pela rolagem:
- **a fuselagem:** o círculo do Ø, mais 1 de casca;
- **a asa baixa** (os jatos): da barriga para cima, a fenda de **3 blocos de alto na raiz a 1 na ponta**, subindo com o diedro (~5°: a ponta
  de 1 a 2,6 acima da raiz); **a asa alta** (o turbo-hélice), em cima da coroa;
- **os motores:** um disco do Ø da nacele + 1 em cada posição, debaixo da asa baixa (no jato largo, a nacele desce abaixo da barriga: ela
  risca o chão antes da fuselagem) ou debaixo da asa alta;
- **a deriva:** |l| ≤ 1, da coroa até a altura total.

**O miolo** (a silhueta) tira TUDO, aço também: o avião corta a viga. **A casca** (1 bloco em volta) passa pelo `cortar` (AQ:1325): o
concreto cai e o aço fica, torto para fora da borda. É a regra das explosões (AQ:788-813) com outra forma.

**A faixa encolhe:** a asa quebra no lugar em que passa de W (2.3), nunca mais para dentro que o motor + 2; a parte de fora cai ali (7.1), e
daquele lado a faixa fica com a meia largura do ponto da quebra. No toque no chão (P), cada asa que sobrou quebra na raiz em 50%. O motor
sai no toque no chão ou quando bate num prédio na altura dele. Por isso a faixa é larga e completa só no começo, e o rasgo de cada lado
é diferente do outro: cada asa quebra no seu lugar.

---

## 4. O que acontece com cada prédio

### 4.1 As cinco classes (proposta)

Pela altura da linha em cada coluna do prédio (o fundo e o topo da faixa ali) contra o alto do prédio na mesma coluna:

| classe | quando | como fica | com o quê |
|---|---|---|---|
| **A. só o sopro** | a faixa passa de 1 a 6 acima, ou até 30 de lado | o vidro: vazio 50%, quebrado 40%, inteiro 10%; mais nada | o vidro do desenho |
| **B. o alto cortado** | o topo da faixa ≥ o alto > o fundo da faixa | acima do fundo da faixa (com ±1 de ruído em trechos de 2 a 4, a borda irregular), dentro da largura da faixa, AR; na casca, o aço para fora 1 a 4 acima; em 30% das colunas da borda, 1 a 3 blocos de viga deitada no rumo do avião ("o ferro puxado"); o corte de cada prédio fica na mesma linha do corte do vizinho | o miolo e a casca; `desabar`; o balanço (4.2) |
| **C. o rasgo nos andares** | o alto > o topo da faixa | o furo atravessa a fachada: até o outro lado se o prédio tem até ~20 de fundo e a força dá; numa torre, para de 8 a 25 para dentro. Os andares de cima ficam se o balanço deixa; senão, o colapso parcial: o desabamento de um lado (AQ:1047) com o lado da entrada, o andar do rasgo e a fração do fundo do rasgo + 0,1 (de 0,3 a 0,65) | o miolo, a casca, o desabamento de um lado |
| **D. o arrasado** | a faixa da fuselagem cruza o prédio com o fundo dela até 4 acima do piso (o térreo) | a parte do prédio na faixa da fuselagem + 3 a 6 de cada lado vai ao piso (a fundação fica, um degrau de concreto com o entulho em cima); o resto, pelo balanço; um monte de 2 a 6 no lote, que transborda de 3 a 12 para a frente | o miolo; o monte de `Desabamento.monte` (AQ:876) com o segmento atravessado ao rumo |
| **E. só a asa** | só a faixa da asa (a fuselagem passa ao lado) | a fenda horizontal de 1 a 3 de alto na fachada, tão funda quanto a asa alcança dentro do lote; às vezes a quina decepada; é aqui que a asa costuma quebrar (W) | o miolo e a casca |

**A silhueta na fachada:** no primeiro rasgo (classe C) da queda, a fachada guarda o desenho inteiro do avião: o furo da fuselagem, as
fendas das asas afinando para as pontas, os furos dos motores, a fenda da deriva. Depois a faixa encolhe e o desenho se perde. Só em ~50%
das quedas (quando o primeiro toque é um rasgo e não um alto cortado): a imagem é forte e não pode ser regra.

**No rasante pela avenida,** como a linha desce ao longo da avenida, os prédios dos dois lados perdem as fachadas cada vez mais baixo: os
andares de cima no começo, o térreo no fim. É um funil em V aberto nos dois lados da avenida, com o avião partido no fundo dele.

**No mergulho,** a forma é radial: a cratera (5.1), o arrasado em volta até 10 a 25 além dela, e numa coroa até 1,6 vez isso os rasgos e as
quinas decepadas pelos pedaços, mais do lado do rumo (um cone de ±25° para a frente).

### 4.2 Nada pendurado: o balanço e a fatia fina (regra nova, proposta)

O `desabar` derruba o que ficou sem ligação com o chão, mas "ligado não é firme" ([[../../../aprendizados/o-que-ficou-solto-desaba]], os
limites): um corte que deixa o alto de uma torre preso por uma faixa de 2 blocos passa no `desabar` e fica pendurado. Depois do `desabar`,
só nos prédios que a queda tocou (as outras cidades e os outros prédios ficam como o dono aprovou):
- **o balanço:** a peça de concreto (parede, laje, pilar) a mais de **4 blocos** na horizontal, no mesmo andar, de um **apoio** (uma coluna
  de blocos sólidos que desce reto até o chão, ou até uma laje que já está apoiada) cai; a viga e o vergalhão, até **6** (o "ferro torto que
  sobrou" da lição);
- **a fatia fina:** a parede de 1 bloco de espessura que fica de pé sozinha, mais alta que **12** (3 andares), sem laje nem viga que a ligue
  ao resto ao longo da altura, cai até **8** (2 andares);
- o que cai pelas duas vira entulho como no `desabar` (um terço, no primeiro firme embaixo).
- **Medir:** a maior distância de um bloco sólido ao apoio dele (≤ 4 no concreto, ≤ 6 no aço) e a parede sozinha mais alta (≤ 12), em
  todos os prédios tocados de 500 quedas sorteadas: zero fora disso.

### 4.3 Por dentro

- **Os andares abertos** pelo rasgo e pelo alto cortado mostram a planta do andar; o `entulhoDentro` vem depois (AQ:75) e enche os pisos
  abertos de montes, com a chance do estado. O prédio tocado tem o estado × 0,5 a 0,8 (mais destruído).
- **O avião dentro do prédio:** no piso de cada rasgo, de 2 a 8 fileiras de poltronas (a peça PECA_POLTRONAS), uma porta ou um painel e de
  5 a 20 miúdos (a mala, a chapa retorcida); na parada na torre, o nariz e a frente da fuselagem. A conta sabe o piso pelo desenho do
  prédio (F11).
- **O vidro** (o desenho escolhe por janela): na faixa e até 6 dela, vazio 70% e quebrado 30%; no raio do fogo, o mesmo; na "onda", até 20 a
  40 da linha, inteiro 10%, quebrado 40%, vazio 50%; além, o da cidade.
- **O alto cortado não leva o estrago dele:** no prédio que a faixa toca, o "alto cai", as feridas e o desabamento de um lado do sorteio do
  prédio (AQ:897) ficam desligados: quem decide o alto é a queda. Senão a torre perderia o alto pelo sorteio dela e a linha dos cortes
  falharia ali.

### 4.4 Quantos (o alvo, proposta, para medir)

| | turbo-hélice e regional | jato médio | jato largo |
|---|---|---|---|
| prédios tocados (B a E) | 7 a 20 | 12 a 32 | 18 a 45 |
| arrasados (D) | 1 a 5 | 3 a 8 | 4 a 12 |
| altos cortados (B), nos rasantes | 2 a 5 | 2 a 6 | 3 a 8 |
| rasgos nos andares (C) | 0 a 2 | 1 a 3 | 1 a 5 |

Uma metrópole de raio 460 tem ~880 prédios (doc 08, "As metrópoles", a contagem do PlantaDaMetropoleTest): a queda toca de 1 a 5% deles.

---

## 5. As ruas

### 5.1 O chão: o sulco, os riscos e a cratera (proposta)

| marca | onde | medida |
|---|---|---|
| **o sulco da fuselagem** | de P até 4 a 12 antes do nariz | a largura do Ø + 1 (turbo-hélice e regional 4, médio 5, largo 7); fundo de 1 a 2 (**1 em cima do metrô**, F13); o fundo de terra revirada (o aterro do bioma, `Piso.aterro`, PI:28-37), a beira irregular com o asfalto quebrado; a terra jogada nos dois lados em 70% das colunas da beira (a regra do sulco do acidente, doc 12, "A marca") |
| **a terra empurrada** | na frente do nariz | 1 a 2 de alto, em 70% das quedas |
| **os riscos dos motores** | os jatos de asa baixa, 60% | duas linhas de 2 de largura e 1 de fundo, no lado dos motores, de P até onde o motor saiu (20 a 60) |
| **o risco da ponta da asa** | a rolagem de 8° ou mais, 70% | 1 de largura e 1 de fundo, de 8 a 25 antes de P, do lado da asa de baixo |
| **o toque** (P) | os rasantes | uma bacia rasa de raio 3 a 6 e fundo 1 a 2 |
| **a cratera do mergulho** | o ponto do impacto, nunca a até 3 do metrô | raio 10 a 14 no largo, 6 a 10 nos outros; fundo de 3 a 6, na forma da cratera do aeroporto (H − fundo·(1 − (d/r)²): doc 12); a beira de terra e entulho jogados, 1 a 2 |
| **o asfalto** | toda a largura da faixa na rua | o `asfalto_rachado` forçado, a faixa pintada apagada, 15 a 30% em `laje_de_asfalto_rachado` (as placas arrancadas) e, na beira do sulco, 20% delas levantadas meio bloco, sempre em cima de chão firme |
| **a calçada e o canteiro** | no miolo da faixa | a laje de cima da calçada sai (fica na altura da rua), o canteiro da avenida esmagado, entulho |

### 5.2 Os montes na rua (proposta)

- **O alto que caiu para a frente:** cada prédio de alto cortado joga um monte no rumo do avião, a 0,3 a 1 vez a altura do corte além da
  fachada, de 2 a 5 de alto e raio de 4 a 10: a fórmula do `Desabamento.monte` (AQ:876) com o segmento atravessado ao rumo.
- **O arrasado:** o monte sobre o lote transborda de 3 a 12 para a frente.
- **A saída do rasgo:** o que o rasgo empurrou cai ao pé da fachada de saída, 1 a 3 de alto.
- Tudo só em chão firme, perto do nível do pé (a regra de CO:163) e **nunca num lote inteiro de fora da faixa** (CO:489); os lotes da faixa,
  já destruídos, recebem.

### 5.3 Os carros jogados e queimados (proposta; o mod Carros)

A Frota já pôs os carros nas ruas e nas avenidas (FR, ~1 a cada 60 na avenida). Na queda, a Frota lê o plano dela:
- **no miolo da faixa:** o carro sai do lugar dele e vai para um destes: **empurrado na frente do nariz** (de 0 a 4, encostados uns nos
  outros e no nariz, girados) ou **jogado de lado**, de 2 a 10 além da faixa da fuselagem, girado de 30 a 150°;
- **a pose:** capotado 35%, de lado 35%, na diagonal 15% (só com apoio: o monte ou a fachada, como a regra da diagonal de hoje, FR:922-925),
  de rodas 15%; os amassados pesados na frente, no lado ou no teto (as zonas de hoje);
- **queimado**, a até o raio do fogo: hoje os carros não têm a camada do queimado (F9). A versão barata, sem arte nova: a cor puxada para o
  pardo do calor como nos aviões (`PinturasDeAviao.queimada`, 75%: PdV:57-58, 271), a ferrugem 3, sem vidro, só o aro. A camada 5 dos
  carros (a fuligem por tipo) fica para o dono decidir (a arte custa);
- **o ônibus do ponto** na faixa, tombado; o sulco conta como "trecho destruído" para os carros de antes (nenhum fica dentro dele).

### 5.4 Os postes, os semáforos, as placas e as árvores (proposta)

| | no miolo da faixa | na faixa da asa, baixa (até 6 acima da rua) | no raio do fogo |
|---|---|---|---|
| poste de luz (PL:39) | sumido 50%, caído 50% (caído no rumo do avião, no eixo mais perto) | toco 40%, caído 40%, sumido 20% | no mínimo toco |
| semáforo (SI:109) | caído 50%, sumido 50% | estrutura 40%, caído 40%, sumido 20% | estrutura ou pior |
| placa (SI:112) | sumida 60%, caída 40% | toco 40%, caída 40%, sumida 20% | caída ou pior |
| abrigo do ponto (SI:115) | sumido 70%, destruído 30% | destruído 50%, estrutura 50% | estrutura ou pior |
| árvore morta (o canteiro, as praças) | sai inteira (70%) ou fica o toco de 1 (30%), nunca meia árvore ([[../../../aprendizados/quem-corta-o-terreno-derruba-a-arvore]]) | o toco ou nada | como está (já é morta) |

---

## 6. O fogo e a fuligem (estático)

Nenhuma animação: o fogo é o que ele deixou. **Nenhum bloco de fogo, de lava, de fogueira ou de fumaça** (o fogo do jogo é vivo: queima e
muda o mundo depois de gerado).

| | turbo-hélice e regional | jato médio | jato largo |
|---|---|---|---|
| com fogo | 80% das quedas | 80% | 80% |
| raio do fogo, em volta do tonel da asa | 10 a 18 | 16 a 26 | 22 a 35 (acima do teto de 25 de hoje: CA:2909) |
| o bairro queimado | 30 a 55 | 45 a 80 | 60 a 110 |

- **O chão:** dentro do raio do fogo, o `concreto_queimado` no pavimento, na calçada e no asfalto, e o `chao_queimado` na terra, com a beira
  de 0,7 a 1,25 do raio pelo ruído (a regra das quedas, doc 12).
- **O rastro:** o combustível das asas rasgadas queima ao longo do caminho: de 2 a 6 manchas de 6 a 20 de comprimento, de 30 a 60% do sulco,
  dentro da faixa.
- **As fachadas: o fogo sobe** ([[../../../aprendizados/a-mancha-grande-vira-pele-de-onca]]). Dentro do raio do fogo, de cada abertura (a
  janela, a porta, o rasgo) sobe uma **pluma**: os blocos de parede acima dela, de 2 a 6, abrindo 1 a cada 2 para cima, viram `QUEIMADO`
  (de 90% perto a 20% na beira); abaixo da abertura, nada além da primeira fileira. Na borda de cima de cada rasgo, de 2 a 4 queimados em
  70% dos rasgos (a bola de fogo do tanque da asa); no alto cortado, a coroa queimada em 40%. A esfera de `PrediosDoAeroporto.queimar`
  (PdA:279) não serve sozinha: é a mancha igual por todo lado.
- **O bairro queimado** (o fogo que passou para os vizinhos): os prédios a até o raio dele têm o estado × 0,6 a 0,8, o telhado de telha, de
  tábua e o toldo somem em 60 a 90%, as plumas em 30 a 60% das janelas, o piso perto das aberturas queimado em 20 a 40%, o vidro vazio em
  80%. É o "muito destruída" do dono sem cortar mais prédios.
- **Medir:** a parte queimada nos 3 blocos acima das aberturas contra os 3 abaixo (5 para 1 ou mais) e a maior mancha queimada ligada numa
  fachada (sem uma parede inteira preta).

---

## 7. O avião se partindo

### 7.1 A ordem da cidade (proposta)

O t vai de 0 (o primeiro toque) a 1 (o destroço principal); acima de 1, à frente dele. Os casos reais (conhecimento geral) mostram os
motores e o trem indo mais longe que o resto, a cauda inteira como a maior peça que sobra e o nariz amassado no fim. O t do destroçado do
ermo põe os motores no começo (CA:2782); a cidade usa a sua tabela:

| peça (papel) | quando sai | onde fica | de lado | a pose |
|---|---|---|---|---|
| a asa de fora e a ponta (ASA_EXT) | quando a asa passa de W, de cada lado | no prédio da quebra, t 0,05 a 0,5: ao pé da fachada ou no piso do rasgo | na beira da faixa | deitada (plana) |
| painéis, flapes, carenagens (PECA_PAINEL) | de 0 até o fim | t 0 a 0,7, ralos | σ do destroçado | peças |
| os motores (MOTOR) | no toque no chão (P) ou ao bater num prédio | **t 0,85 a 1,15: jogados para a frente** | 6 a 20 para fora | rolados; 25% dentro de um térreo aberto |
| o trem (PECA_PERNA, PECA_RODA) | em P | t 0,4 a 1,05 | perto do sulco | peças |
| **a cauda** (a cauda, a deriva e os profundores juntos) | quebra em P e fica para trás | t 0,55 a 0,8 | no eixo, ±σ | **de pé 45%**, deitada de lado 30%, **no prédio 25%** (7.2) |
| a fuselagem de trás | em P | t 0,6 a 0,8 | ±σ | seção solta ou grupo de barriga |
| o tonel da asa (o centro do fogo) | — | t 0,8 a 0,95 | no eixo | seção solta |
| o nariz e a frente | — | t 0,92 a 1,0, contra a última fachada; meio coberto pelo monte em 40% | no eixo | grupo de barriga ou seção solta |
| poltronas, contêineres, malas | em cada quebra | ±15 de cada quebra e nos pisos dos rasgos | ±σ | peças e miúdos |

- **Quantas quebras:** a fuselagem em 3 ou 4 pedaços no largo, em 2 ou 3 no médio, em 2 no regional e no turbo-hélice.
- **Quantas peças:** largo de 22 a 45 peças e de 60 a 160 miúdos; médio de 16 a 34 e de 40 a 120; regional e turbo-hélice de 10 a 24 e de
  30 a 80 (o destroçado de hoje: de 12 a 30 e de 30 a 90, CA:92-93).
- **O lado:** o σ = 3 + 0,08·d de hoje (CA:2929), cortado na meia largura da faixa ali: na cidade, as peças não voam para dentro dos
  quarteirões intactos.
- **As cenas que servem** (F10): o rasante pela grade, o `destrocado` com esta tabela e o caminho do primeiro toque ao fim; o rasante pela
  avenida, o `partido` no fim, com as asas de fora já soltas nas fachadas e os motores à frente; o mergulho, o `cravado` (CQ:60) ou o
  `caiuDoCeu` (CQ:213), com o campo radial (o "atingido" do destroçado, CA:2921-2926).
- **A pintura e o desgaste:** a pintura da companhia (a da classe da família; a do aeroporto, se o rumo é o dele), o destroço (a camada 4) em
  tudo e o queimado (a camada 5) a até o raio do fogo (`PinturasDeAviao.ferrugem`, PdV:229-241); o vidro vazio em 70% (o grau 2 ou mais).

### 7.2 A cauda no prédio (proposta)

A cauda que bate no último prédio de alto cortado antes de P e fica nele (o caso real que vem à mente é o do jato que caiu sobre um
alojamento e deixou a cauda presa no alto dele; conhecimento geral): o grupo da cauda deitado pelos 3 pontos de baixo na laje do andar
logo abaixo do corte (a laje que ficou, firme no desenho do prédio, F11), ou com a fuselagem de trás dentro do rasgo e a deriva para fora
acima do corte. 25% das quedas, só onde o prédio tem de 3 a 8 andares e a laje firme sob os 3 pontos. A deriva fica de 25 a 45 acima da
rua: é a peça que se vê de mais longe.

### 7.3 Onde termina (proposta)

O fim é o que a força dá (2.3): contra a fachada do último prédio (o mais comum), dentro de uma torre (a parada na torre, 10 a 20%) ou, no
rasante pela avenida da cruz, no anel da **rotatória**, o nariz contra a ilha (~10% desse jeito: o monumento fica como está, ou perde o
alto se a faixa o alcança). A rotatória não tem água: a fonte é seca ([[agua-nao-gerada]]).

---

## 8. O entulho: a paleta

Só blocos que já existem (BR:103-119, 188-189; BA:42-43; PI:28-37); nada da Mojang copiado (os blocos do jogo usados são os que a cidade já
usa, pelo id: [[arte-texturas-e-modelos]]).

| bloco | onde | quanto (proposta) |
|---|---|---|
| `entulho` | todo monte | 55 a 65% |
| `laje_de_entulho` | o topo dos montes (a meia altura) | onde sobra meio bloco |
| `concreto_rachado` | montes dos prédios de concreto | 15 a 22% |
| a parede do estilo (o `reboco_rachado`, o `tijolo_queimado`, as `tabuas_mortas`) | montes dos prédios daquele estilo: a casa de tijolo vira tijolo | 10 a 20% |
| `viga_de_metal` | montes dos prédios com armação; deitada no rumo do avião | 5 a 10% |
| `vergalhao` | a borda dos cortes | — |
| `chapa_enferrujada` | montes dos galpões e das coberturas | 0 a 10% |
| `concreto_queimado` | a superfície dos montes a até o raio do fogo | 20 a 45% dela |
| `chao_queimado` | a terra a até o raio do fogo | — |
| a terra revirada (o aterro do bioma: terra, lama, cascalho, areia queimada) | o sulco e a beira dele | — |
| `asfalto_rachado`, `laje_de_asfalto_rachado` | a rua na faixa | 5.1 |
| os miúdos do avião (a mala, a chapa retorcida) | por cima, por último, só na célula de cima do chão firme | 7.1 |

**Blocos novos:** nenhum é preciso para a primeira versão. Se a foto mostrar que o `concreto_queimado` lê errado na casa de reboco ou de
tijolo, um bloco de parede queimada, com a textura por código (`lab/gera_texturas.py`).

---

## 9. A idade: aconteceu há muito tempo

- **O avião:** o destroço e o queimado (a ferrugem pesada só no destroço: doc 13, "O desgaste"), sem vidro, as cores desbotadas.
- **A areia e o pó:** o sulco coberto pelo bioma (a `cobertura` do Piso, PI:28-37: a areia queimada no deserto, o cascalho, a lama, a terra
  grossa) em 20 a 40% do comprimento, em trechos; os montes em volta das peças (o MEIO_COBERTA de 35%, QU:57), na cidade em metade das vezes
  de entulho no lugar do chão do bioma; a areia amontoada **de um lado só** das peças e dos montes, o mesmo vento para a cidade inteira (um
  rumo sorteado por cidade); a areia por cima do queimado (a regra da duna do aeroporto, doc 13); nunca em cima das peças.
- **Nada fresco:** nenhum fogo, fumaça, luz, líquido, item solto ou entidade. As explosões da cidade com o centro dentro da faixa saem do
  plano dela (só na cidade da queda): elas borrariam a linha.
- **A lore** ([[../../../lore/00-canone]], só leitura) não diz quando os aviões caíram. Uma leitura possível, **sugestão para o dono e não
  canon**: o avião caiu no tempo da guerra, junto das explosões da cidade, e tudo envelheceu junto. Nada disso vai para `docs/lore/`.

---

## 10. Visto de longe

O jogo desenha os blocos até o alcance (12 chunks, ~192 blocos) e as seções do avião até min(256, 16 × chunks) (F14). A metrópole tem de
760 a 1.040 de lado a lado: a queda se vê **de dentro da cidade**. Por isso o toque fica a 0,15 a 0,6 do raio (2.2), onde o jogador vai, e o
rasgo de 100 a 520 de comprimento garante que quem cruza o meio da cidade passe a menos de ~190 de alguma parte dele.

| distância | o que se vê |
|---|---|
| 150 a 190 | **o skyline com o degrau em linha reta:** de 2 a 8 altos cortados no mesmo plano que desce (de lado, uma rampa de 5 a 14°; de frente, um entalhe em V); o preto da fuligem nas bordas dos cortes contra o concreto cinza; o vão aberto (uma faixa de 30 a 60 de largura sem prédio de pé, onde o avião arrastou) |
| 60 a 150 | **a cauda:** de pé, a deriva do largo a ~14 do chão; no prédio, de 25 a 45 (7.2); a silhueta na fachada; o bairro queimado |
| menos de 60 | o sulco, as peças, os carros jogados, as poltronas dentro dos andares |
| de cima (Y 150 a 180, abaixo das nuvens) | a faixa inteira, do primeiro toque ao nariz |

**As fotos que provam** (o roteiro, para a parte técnica): de cima; de lado, a 150, de través à linha (a rampa dos cortes); de frente, no
eixo (o V); da rua, no fim (o nariz, os carros); a cauda; dentro do andar rasgado; a silhueta na fachada.

---

## 11. Nada com cara de padrão

A lógica é a mesma para todas; o que o jogador vê não pode ser ([[nada-com-cara-de-padrao]],
[[../../../aprendizados/o-detalhe-de-todos-vira-padrao]]).

| o que varia, por queda | como |
|---|---|
| a família e o comprimento | 3.1 |
| o jeito | 2.1 |
| o ângulo, o rumo, o lado de entrada, a rolagem | 2.2 |
| onde toca, onde para | 2.2 e 2.3 (a parada sai da cidade, não de um sorteio) |
| onde cada asa quebra | 3.2 (cada lado o seu) |
| quantas quebras na fuselagem, onde fica cada peça | 7.1 |
| a cauda: de pé, deitada, no prédio | 7.1 e 7.2 |
| o fogo, o raio, o bairro, o rastro | 6 |
| a pintura; o vento da areia | 7.1; 9 |

**O que nunca vai em todas:** a cauda de pé (45%), a cauda no prédio (25%), a silhueta na fachada (~50%), a parada na torre (10 a 20%), o
fim na rotatória (~10% de um jeito), o fogo (80%), os riscos dos motores (60%).

**Medir** (500 quedas sorteadas nas plantas de verdade): a distribuição de cada linha acima; numa mesma caixa do roteiro, nenhuma queda com
o mesmo jeito, a mesma família e o mesmo destino da cauda que outra; e o corte dos altos na linha (no rasante, o alto cortado de cada prédio
a até 2 da linha de descida, senão ela não se lê).

---

## 12. O que não pode acontecer

| nunca | como se garante | como se mede |
|---|---|---|
| bloco voando | o corte antes do `desabar` (F4); o entulho de fora do lote só em chão firme (CO:163) | nenhum bloco sem ligação com o chão nos prédios tocados |
| meio prédio pendurado | o balanço e a fatia fina (4.2) | ≤ 4 no concreto, ≤ 6 no aço, parede sozinha ≤ 12 |
| avião dentro da parede ou do chão | as células de cada peça em AR no desenho já cortado; o contrato do doc 13 (o desenho encosta no firme, nada se encosta a menos de 0,3) | o teste das cenas, como no QuedasTest |
| água ou líquido | nenhum bloco de água nem dos 4 líquidos do ermo ([[agua-nao-gerada]], [[liquidos-do-ermo]]); a fonte seca; o combustível é só o chão queimado | 0 blocos de fluido na caixa da queda |
| mob ou entidade | nada nasce; o avião e os carros são blocos com BlockEntity, não entidades ([[sem-mobs-comuns]]) | 0 entidades na caixa da queda |
| fogo vivo | nenhum bloco de fogo, lava, fogueira ou magma | 0 desses blocos |
| furar o metrô | o sulco com 1 de fundo em cima das linhas; a cratera nunca a até 3 delas; a escada dos acessos fica passável | nenhuma coluna aberta para o túnel fora dos afundamentos registrados (a medida do doc 11) |
| sair da cidade | toda a faixa, as peças e os montes a até raio − 40 (o chão aplainado vale inteiro até raio − 24: PM:71) | a rodovia, o trilho e o terminal iguais aos de sem queda |
| entrar em lote alheio | o monte e a peça fora da faixa nunca num lote inteiro (CO:489) | nenhuma célula num lote intocado |
| depender da ordem dos chunks | o plano feito uma vez e guardado, como as quedas do ermo | o mesmo mundo em duas ordens de chunk, iguais |
| parecer mais uma explosão | a linha, a fuligem de um lado, o avião | o corte a até 2 da linha (11) e a foto |
| mudar as outras 19 cidades | a queda só existe na metrópole sorteada | o plano das outras igual ao de antes |

---

## 13. Onde a destruição entra no código (para o estudo técnico decidir)

- **O plano da queda** no nível 2, dentro da planta da metrópole, depois dos lotes (precisa das alturas dos prédios para achar o primeiro
  toque), no lugar das explosões (PM:266-273): ele tira as explosões da faixa e põe o corte.
- **O corte dos prédios** no Arquiteto, entre o `estragar` e o `desabar` (AQ:72-73), mais o balanço depois do `desabar`. Os 7 leitores do
  desenho (F6) têm de ver o mesmo prédio cortado: o mais barato é o corte morar no que a planta já passa a eles (a lista das explosões ou
  uma irmã dela), com uma forma nova que não é esfera; o guardado do Rodovias continua um por prédio.
- **As marcas da rua** (o sulco, os riscos, a cratera, os montes, o rastro de fogo) depois dos prédios e antes do mobiliário (ES:154-157), e
  o sulco antes do metrô (ES:160), com o limite de fundo; o mobiliário lê o plano para os estados forçados.
- **O mod Carros** (os ganchos, ES:161-163): a Frota lê o plano (os carros jogados e queimados); o avião, pelas cenas de hoje, com o chão
  da rua, do sulco e dos montes pela conta e o dos pisos e lajes pelo desenho do prédio.
- **Um mod novo?** Do lado da destruição: o corte precisa acontecer dentro do Arquiteto, antes do `desabar`, para nada flutuar; um mod de
  fora teria de refazer o prédio depois de pronto. Isso puxa a queda para dentro das Ruínas (e o avião para os Carros). Quem decide é o
  estudo técnico.

---

## 14. Para o dono (propostas a confirmar)

1. **Os três jeitos** (a avenida 35%, a grade 45%, o mergulho 20%).
2. **As famílias:** o jato largo 40%, o médio 30%, o turbo-hélice 20%, o regional 10%, e, na cidade com aeroporto, metade das quedas vindo
   na direção da pista, com a família do aeroporto.
3. **O bairro queimado** em volta (o "muito destruída" sem cortar mais prédios), ou a cidade da queda inteira um pouco mais destruída.
4. **A cauda presa no alto de um prédio** em 25% das quedas.
5. **O carro queimado:** a versão barata (a cor do calor, sem vidro, só o aro) ou uma camada nova de fuligem para cada tipo de carro.
6. **O fim na rotatória** (~10% do jeito pela avenida).
7. **As migalhas, opcional:** de 1 a 3 painéis caídos na linha, de 100 a 600 blocos antes da borda da cidade, no ermo, longe das rodovias:
   uma pista para quem chega de fora. O dono disse que o ermo fica como está; por isso só entra se ele quiser.
