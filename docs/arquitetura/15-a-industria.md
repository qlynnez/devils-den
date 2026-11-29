---
title: A indústria — os distritos industriais (M4A5, a 1ª rodada): o sítio, a planta, os desenhos de cada tipo, as obras no chunk e os veículos
atualizado: 26/11/2026
cobre: o pacote industria do mod Ruínas (Industrias, IndustriasDoMundo, PlantaDaIndustria, Desenhos, Obra, Material, ObrasDaIndustria), os ganchos no Estrada.place e no DevilsDenRuinas (o terreno reservado), o NaIndustria do mod Carros, o IrNaIndustria do devilsden_dev, os testes IndustriasTest, IndustriasNoRodoviasTest, PlantaDaIndustriaTest, PreviaDaIndustriaTest e NaIndustriaTest, e o roteiro industriais.txt; desde 05/11/2026, a indústria por dentro da 3I (o Industria3I da decoração: a prensa, o posto de solda, a esteira, os EPIs, a porta-pallet desabada, o relógio de ponto, a placa por dentro, o turno interrompido); desde 10/11/2026, a indústria por dentro da 4A (o Industria4A da decoração: o vestiário e o laboratório, o reator, a ensacadeira, o banco de baterias, o caldeirão, o carrinho de mão, os miúdos, o pé dos silos, o extintor e o relógio de parede); desde 13/11/2026, o abrigo de mangueira nos galpões (o Emergencia4S da decoração, a frente 4S)
---

# A indústria (M4A5, a 1ª rodada, 16/10/2026)

## O que é

O pedido do dono (08/10/2026, [[../design/01-capitulo-1-ambientacao]]): "ainda faltam as plantas industriais: um local no mapa com
fábricas e estruturas tipicamente industriais. Precisamos mapear essas plantas e seus componentes." Em 15/10/2026 ele autorizou fazer
em sequência, como base para revisar, a velocidade acima da perfeição. O mapa das plantas e dos componentes é o plano
(`docs/design/estudos/expansao/industriais.md`); o nome M4A5 e tudo o que segue (os números, as formas) são **proposta do agente**.

A 1ª rodada fez o **distrito industrial** fora das metrópoles, com quatro tipos de planta e o armazém comum:

| lote | o que identifica de longe |
|---|---|
| metalúrgica | o galpão de **dente de serra** (a escada de telha descendo para o fundo, o vidro inclinado virado para a rua, a ponte rolante com a corrente), a **chaminé** de tijolo (às vezes partida, o pedaço deitado no pátio), o **alto-forno** frio (o casco afinando, os três regeneradores com a cúpula, o coletor de pó, as tubulações e a **esteira** inclinada do carregamento) ou o pátio de sucata |
| química | os **tanques** de pé na bacia de contenção **seca** (amassados às vezes), os deitados nos berços, as **torres** de processo (as plataformas de grade, a escada de mão), a **tubovia** (o pórtico de tubos), o mastro do **flare apagado**, a cobertura do carregamento com o caminhão-tanque |
| silos | a bateria de **silos** (de chapa com o cone, os de grãos; de concreto com a galeria, os de cimento; um rachado às vezes), a **torre do elevador**, a **moega** e a esteira até o alto; no cimento, o **forno deitado** nos pilares, a torre do pré-aquecedor e o pó cinza (o cascalho) no chão |
| subestação | o cascalho, o alambrado, os **transformadores** (as aletas, os isoladores), os dois **pórticos** com as correntes e os barramentos, a **torre de transmissão** treliçada (às vezes sem um braço) e a casa de comando |
| armazém | o lote que sobra do lado mais curto da espinha (não é uma das plantas): o galpão de duas águas, a doca, os contêineres |

Em todo distrito: a **cerca** (o muro de concreto em ~35% ou o alambrado nos mourões, com os buracos), a **portaria** (a guarita e a
cancela de tubo, caída às vezes), o **escritório** (2 a 3 andares, as janelas em fita, o canto de cima desabado às vezes), o
**refeitório**, a **caixa d'água elevada** (vazia), o **estacionamento** com as vagas pintadas e os carros, a rua principal (a
**espinha**) e às vezes a de través (a **cruz**), o **acesso** asfaltado até a rodovia mais perto. Em todo lote (menos a subestação):
o PREENCHIMENTO do que sobra (galpões simples, filas de contêineres, sucata, pallets e tambores), a doca e as **listras amarelas e
pretas** no chão (listra, nunca palavra).

Fora desta rodada (o plano, "7. O tamanho e o corte"): a montadora, a termelétrica, a fábrica solta das vilas, os blocos novos
(o tubo com as curvas, a grade de piso, o isolador, o transformador, a faixa de segurança), o loot "industria", as paleteiras da doca
(o laço do `Paleteiras`), e a usina nuclear, a mina e a siderúrgica com minério (fora de propósito: a lore e a regra "sem minérios").

## Onde fica (Industrias, a conta pura)

> **Desde a J2 (26/11/2026):** o "raio" das folgas desta página é o do DISCO do povoado, 30% maior na área no jogo (a metrópole
> de 433 a 593, a vila de 103 a 171, a ruína de 16 a 39; [[08-cidades-e-estradas]]): o distrito sai mais longe do centro, o sorteio é o de antes e o lugar foi medido de
> novo (o `SitiosNoMundoEscaladoTest`).

- QUEM TEM: a **metrópole**, pelo dado da semente dela com o sal próprio (`Industrias.CHANCE`, 60%); uma parte não acha lugar.
  **Medido (16/10/2026, `IndustriasTest`, os mundos de teste 11 e 22, 98 × 98 km cada, no chão de relevo):** 83 de 247 metrópoles com
  distrito (33,6%; o plano pedia ~35%): 40 e 43 por mundo (o plano: ~40).
- O DESENHO (sorteado antes da busca, `Industrias.desenho`): de 2 a 5 plantas (os pesos 25, 35, 25 e 15), o lado +1 da espinha com a
  metade arredondada para cima; os tipos pelos pesos 32, 30, 24 e 14 (metalúrgica, química, silos, subestação), nenhum vizinho do mesmo
  lado igual, os dois de um distrito de 2 diferentes, uma subestação no máximo; o lote de 64 a 100 de largura ao longo da espinha (a
  subestação de 44 a 56) e de 64 a 92 de fundo (um por lado); com 2 lotes ou mais dos dois lados, a cruz em 50% (depois do primeiro); o
  lado mais curto ganha o armazém no que sobra (de 44 a 100). A espinha tem 9 de asfalto; a entrada, 44 ao longo dela; a margem, 6 (a
  cerca a 2 da borda). **Medido:** 22, 29, 21 e 11 distritos de 2, 3, 4 e 5 plantas; 93 metalúrgicas, 68 químicas, 75 silos, 34
  subestações e 37 armazéns; a cruz em 21 de 83.
- ONDE: do lado de uma **rodovia de saída** da cidade (a espinha no eixo do mundo mais perto da normal dela, a portaria de frente para
  ela, o núcleo a 44 dela e começando na altura do ponto a raio + folga do centro, para fora); as folgas 60, 110, 170, 240 e 320 a partir
  da sorteada; os dois lados; depois, os 16 rumos (o distrito sem rodovia de saída ao lado). O primeiro candidato que passa: longe dos
  vulcões (640), das outras cidades (raio + 120; o Voronoi com 20), das rodovias (40), dos trilhos (80) e das reservas da ferrovia (64),
  das ruínas (raio + 30), dos aeroportos (150 do alcance, 64 do acesso), das **pistas de terra** (60 do alcance), das **quedas de avião**
  (48 da caixa do chão) e, desde a revisão de 16/10/2026, dos **prédios da beira das rodovias** (os postos, 28 do núcleo: o posto vai até
  ~50 do meio da pista e o núcleo só ficava a 40 dela; o posto, construído depois, caía na cerca ou no chão misturado), com o **acesso** livre (a reta da portaria até a beira da rodovia mais perto, até 200, longe dos trilhos, das
  outras rodovias, das cidades e das ruínas, fora dos aeroportos, das pistas e das quedas, sem cruzar a rodovia da junção) e o chão cru
  com no máximo 20 de desnível na grade de 24 (H é a mediana). **Medido:** o acesso preferido de 40 a 179 blocos (a mediana 72); os
  motivos dos dois mundos: candidatos 7.597, vulcão 690, povoado 32, Voronoi 1.246, rodovia 607, trilho 119, ruína 528, aeroporto 145,
  pista 34, queda 2, acesso 3.105, chão 1.006.
- A ORDEM DE LEITURA (o nível 2,5): o sítio lê os povoados, a ferrovia, os sítios dos aeroportos, as caixas das pistas de terra e das
  quedas e as dos postos das rodovias (por fora: `Industrias.Caixas`; os postos pela `PlantaDaRodovia`) e o chão cru. **Ninguém lê os distritos** (só as obras do chunk, os veículos, o terreno reservado
  e o dev): o mundo fora deles fica igual ao de antes. Os sorteios: o sal `SAL_INDUSTRIA`, os canais 1800 a 1819 (`Industrias.CANAIS`).

## A planta e os desenhos

- `PlantaDaIndustria` (uma por distrito, guardada no `IndustriasDoMundo`): os lotes no mundo (cada um girado com a frente para a
  espinha: a regra do `Volume.girado`, a `Colocada`), a entrada, o acesso escolhido (o primeiro candidato que não passa num posto da
  beira da rodovia nem no núcleo com a mistura de outro distrito), a altura da junção (o greide da rodovia na estação dela; ⚠ achado na
  revisão do presídio, 16/10/2026, não consertado aqui: o `IndustriasDoMundo.trechoDaJuncao` acha o trecho pelo `(long)` da semente
  guardada no `double[]`, que perde os bits, e a junção cai no plano B, o chão cru: [[../aprendizados/a-semente-no-double-perde-os-bits]]), a cerca, o estado de cada lote (de 0,25 a 0,9: o que
  sobrou), os veículos e os marcos (para a câmera do dev). E o que cada coluna é (`PlantaDaIndustria.Chao`): a rua, o lote, a entrada, o
  pátio de dentro da cerca, a cerca, a beira de fora, a mistura (16, a volta ao natural), o acesso (7 de asfalto) e o talude dele (6).
- `Desenhos` desenha cada lote numa `Obra` (u ao longo da frente, v o fundo, y = 0 a camada do chão, y ≥ 1 o que fica de pé; até 60 de
  altura), com o `Material` da indústria (nenhum de água nem de fogo). Depois de desenhada, o **suporte** (`Obra.suporte`: tira toda
  célula que não chega ao chão por uma cadeia de células encostadas; o estrago nunca deixa nada voando) e a compactação (só as células
  cheias, por coluna). As formas que mudam de raio (a chaminé que afina, o casco do alto-forno, as pernas da torre de transmissão) levam
  o "ombro" (o anel de baixo fecha até o de cima), senão o de cima ficaria solto.
- O ESTRAGO pelo estado do lote: as telhas e os vidros que faltam em manchas, a chapa arrancada, o fundo do galpão de serra desabado
  (abaixo de 0,45), a chaminé partida (35% + metade do que falta), o silo rachado, o tanque amassado, os gomos da tubovia, o braço da
  torre, o canto de cima do escritório.

## A subestação de cada planta (a atualização de variação, 17/10/2026)

O pedido do dono (o item 3 da atualização de variação): "uma subestação própria dentro de cada planta industrial". Cada lote de
**metalúrgica, química e silos** ganha a dele (`Desenhos.subestacaoDaPlanta`; o lote SUBESTACAO de antes fica a do distrito): a última peça
do desenho, num sorteio PRÓPRIO (a semente do lote com o `SAL_DA_SUBESTACAO_DA_PLANTA`, os canais 1820 a 1829 da indústria, que estavam
livres: o `r` do lote não anda, e o resto do lote sai igual), num lugar VAZIO (de y 1 a 8, com 1 de folga): os quatro cantos numa ordem
sorteada, a beira do lote, e por último qualquer vão de dentro. As 3 formas (`Desenhos.subestacaoPequena`, as mesmas das vilas:
[[18-a-energia]]): a **cabine** de concreto com a veneziana de grade e o transformador cercado atrás (45%), o **pátio** de alambrado com 1 ou 2
transformadores e o pórtico (40%) e o transformador no **H de dois postes** com a plataforma de grade (15%); se a sorteada não cabe em lugar
nenhum, a outra que couber. Os veículos do lote em cima dela saem. O marco `subestacao_da_planta_<forma>` vai para o `/dd industria`.

- **Medido** (`PlantaDaIndustriaTest.aSubestacaoDaPlantaSoMudaOCanto`, 17/10/2026, 600 lotes): 100% dos lotes com a subestação; as formas
  cabine 242, H 210, pátio 148 (a mais comum 40%: o teto era 50%; o H passa dos 15% porque a cabine e o pátio não cabem em todo lote cheio);
  0 veículos saíram.
- **A prova do limite:** o mesmo lote desenhado sem ela (`Desenhos.planta(..., false)`, só a prova) dá as mesmas colunas fora do retângulo
  dela (com 3 de folga: o suporte) e os mesmos veículos, um a um.

## No chunk (ObrasDaIndustria) e os ganchos

- Um passo do `Estrada.place`, depois das pistas de terra e antes das ruas (o acesso termina na beira da rodovia, e a Estrada faz o talude
  dela por cima): o chão (o aterro com o bloco que já era o do chão, o corte com o "derrubar" das árvores, o topo pelo que a coluna é: o
  asfalto, o concreto, o cascalho), a cerca e as obras (cada célula pelo material, girada pela frente da colocada; a camada y = 0 troca o
  topo do chão). Fora do alcance de um distrito, devolve false sem tocar no mundo.
- O terreno reservado (`TerrenoReservado`, no `DevilsDenRuinas`): a cratera e o espinho da Terra que encostariam no alcance de um sítio
  não nascem (pela conta dos sítios, a mesma em qualquer ordem dos chunks). O alcance do sítio leva o acesso com a mesma folga do da
  planta (`PlantaDaIndustria.FOLGA_DO_ACESSO`, 11: o asfalto, o talude e 1); até a revisão de 16/10/2026 era 6, e o talude da ponta do
  acesso ficava fora da reserva (41 colunas em 43 distritos do mundo 22).
- Os ganchos nos arquivos centrais são três linhas (o `Estrada.place`, o `DevilsDenRuinas` e o `DevilsDenCarros`) e a do comando
  (`DevilsDenDev`): o `Rodovias`, o `Predio`, a `Construcao` e a `PlantaDaMetropole` não mudaram (o `IndustriasDoMundo` guarda um por
  Rodovias, de fora; desde a B1 da rota nova, 28/11/2026, dentro do próprio Rodovias, pelo `sitioDaVariacao`: o mapa fraco de fora segurava
  todo mundo de teste até o fim da JVM, o doc 05, "A memória dos testes e os guardados por bytes").

## Os veículos (NaIndustria, no mod Carros)

O que os desenhos pedem, pela API de hoje (os tipos de hoje, sem modelo novo): a empilhadeira e o caminhão (baú ou aberto) na doca da
metalúrgica e do armazém, o caminhão-tanque na cobertura da química, o basculante (cimento) ou o caminhão aberto (grãos) na moega dos
silos, a picape da subestação e os carros no estacionamento (35% das vagas: o hatch, o sedã, a picape). A pintura da doca (a da vaga no
carro), a ferrugem de serviço, os amassados de parado, o bloco do meio que desliza até a coluna livre; posto pelo gancho `Estrada.DEPOIS`
depois do `Estacionar`, só onde está livre. **Medido:** 941 veículos pedidos nos 40 distritos do mundo 11; no `NaIndustriaTest`, 400 de
400 montados.

## Os testes, as prévias e o roteiro

- `IndustriasTest`: só a metrópole sorteia, perto da chance; ~1/3 das metrópoles com distrito; as folgas medidas contra os pontos de
  verdade (com a prova: 200 a mais da rodovia reprova); o acesso livre e curto; o desenho (2 a 5 plantas, nenhum vizinho igual, os lotes
  sem se sobrepor e dentro da espinha); a ordem dos pedidos não muda nada; os canais; **a prova de que o resto não muda**: as pistas de
  terra e as quedas de um mundo saem iguais com os distritos calculados antes e sem eles, e o chão do distrito só mexe no alcance dele,
  fora das cidades (o círculo + 30).
- `IndustriasNoRodoviasTest` (a revisão de 16/10/2026): o mundo 22 com o `Rodovias` de verdade (com os postos). O núcleo longe dos
  postos (a prova: sem a regra, 1 de 43 distritos com um posto a menos de 28); o terreno reservado cobre toda coluna do acesso (a prova:
  41 colunas fora do alcance de antes); o acesso não corta outro distrito; os postos perto dos distritos saem iguais num `Rodovias` sem
  distrito nenhum; o custo. **Medido:** o `perto` 0,001 ms por chunk, o chão e as obras (a conta) 0,08 ms por chunk com distrito, a
  reserva 0,006 ms por pergunta; os 132 sítios do mundo em 7,8 s (uma vez por metrópole).
- `PlantaDaIndustriaTest`: nada voando em 200 desenhos de cada tipo e 50 entradas (a conferência independente, com a prova); nenhum
  material de água nem de fogo; a chaminé partida com o pedaço no chão e a inteira com o anel de concreto no alto; o silo oco; a tubovia
  nos pórticos; a girada ida e volta; nos distritos do mundo 11, as obras no núcleo, os lotes de frente para a rua, a portaria na espinha
  e os veículos no chão do distrito.
- `PreviaDaIndustriaTest`: as prévias sem o jogo, de cima e em isométrica (três distritos do mundo 11, um lote de cada tipo nos estados
  0,85 e 0,3, a entrada), na pasta da variável DEVILSDEN_PREVIAS. Algumas, em `docs/design/fotos/m4a5/` (16/10/2026).
- `/dd industria ir CENA INDICE VISTA DIST ALT` e `/dd industria contar RAIO NOME` (o `IrNaIndustria`, em [[05-ferramentas-de-teste]]).
- O roteiro `mods/dev/roteiros/industriais.txt`, num mundo NOVO (teste_m4a5): ainda não rodado (nada fotografado no jogo).

## A indústria por fora (a decoração parte 3, a frente 3O, 31/10/2026)

O pedido do dono ([[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a lista executável
(`docs/design/estudos/decoracao3/lista.md`, a §3.6) pôs na 3O a bobina de aço, a bomba centrífuga, o contentor IBC e a bombona, a chave
seccionadora, o carretel de cabo, a placa de segurança (só o pictograma) e a cena do saque do cobre. ⚑ Os números são proposta do agente,
para o dono julgar nas fotos. A chave é a `RegraDa3O` (industria): na regra de antes (o ThreadLocal dos testes, e sempre que a regra de
antes da parte 3 vale, como no mundo semParte3), nada da 3O nasce, e cada digital volta à de antes, exata.

- **Onde entra.** O `Obras3O.noLote`, no fim do `Desenhos.planta` (depois do suporte), num sorteio PRÓPRIO (a semente do lote com o
  `Obras3O.SAL`, 0x3D300B5AC0B42250: o r do desenho não anda, e o resto do lote sai igual); um segundo suporte só tira o que é da 3O. Cada
  peça só onde a coluna está vazia de y 1 até o alto da obra (ao ar), com o chão de y 0, longe dos veículos pedidos pelo desenho (6 do meio
  de cada um) e fora do que a decoração mobilia (abaixo). Os marcos novos, no fim da lista, levam a câmera do `/dd obras3o`.
- **Por lote.** A METALÚRGICA: as filas de 2 a 5 BOBINAS de lado (a nova, a enferrujada, a amassada, a de chapa desenrolada, a tombada; 50%
  dos lotes, de 3 a 8) e, no dente de serra, o MOITÃO na corrente da ponte rolante (40% dos ganchos) com a BOBINA PENDURADA nele (8%: as
  células cheias são as de antes, e a decoração do galpão não perde lugar). A QUÍMICA: a fila de 2 a 6 BOMBAS perto dos tanques (60%; a sem
  o motor, às vezes com ele solto na frente) e a fila de 4 a 10 CONTENTORES e BOMBONAS com um tombado (60%). Os SILOS e o ARMAZÉM: os
  recipientes (30%, de 2 a 4); o armazém, as bobinas (20%). Todo lote de planta: de 1 a 3 CARRETÉIS (25%; em 15% dos grupos, o último
  deitado como MESA com 1 ou 2 CADEIRAS de plástico). As PLACAS nas paredes de fora (60% dos lotes; o lote da subestação tem as dele): perto
  de cada porta (40%), a fileira de 1 a 3 EPIs (o capacete, a bota, a luva, o protetor); a SETA (25%) e a MÃO com a barra (20%) num lugar
  sorteado; nenhuma a menos de 5 de outra; 10% caídas no chão.
- **A subestação.** O lote SUBESTACAO: a fileira de 3 SECCIONADORAS (as fases, cada uma na base de viga de 2) na frente de 85% dos
  transformadores, em 70% dos lotes (abertas 60%, fechadas 25%, desencontradas 10%, uma lâmina caída 5%; o isolador quebrado em 8%; o
  comando de manivela no pé em metade das fileiras); os carretéis (40%); a placa do RAIO (ou a da alta tensão) no alambrado (50%) e numa
  parede da casa de comando (40%). A subestação pequena de cada planta: as seccionadoras em cima da travessa do pórtico (40% dos pátios) e
  a placa (50%: no alambrado, na parede da cabine, no poste do H). As da cidade em [[18-a-energia]].
- **O SAQUE DO COBRE** (a cena IN 20; no máximo uma por distrito): o distrito tira a cena com a `CHANCE_DO_SAQUE` (0,5) e escolhe o lote
  (`PlantaDaIndustria.loteDoSaque`, o canal 1830): a CANALETA aberta pelo caminho (do fundo da casa de comando à frente dos pórticos; na
  pequena, atrás do pórtico ou ao lado da cabine), com os TOCOS de cabo no fundo e as TAMPAS arrancadas na beira (de pé, tortas,
  quebradas); em 40%, o PÁTIO INTEIRO (as lâminas das seccionadoras levadas, as aletas dos transformadores encostadas no alambrado, os
  carretéis vazios); em 50%, o ROMBO no alambrado do fundo; em 10%, o lugar da PICAPE dos ladrões (o marco `picape_do_saque`: a picape com o
  cabo na caçamba é do Carros, a frente 3C).
- **⚑ O que a decoração mobilia (`Obras3O.daDecoracao`).** A decoração mobilia os cômodos da obra pela conta dela (o `Comodos`): a célula
  com o chão em y 0, o ar em y 1 e 2 e um teto de y 3 a 13, e a do BURACO NO TETO (sem teto, mas que acha a de teto andando pelo chão a até
  16 nos dois rumos de um eixo). O buraco pega faixas do pátio entre as portas e as coberturas, ao ar: com a 3O nelas, os cômodos mudavam de
  forma, e os móveis com eles (o `InterioresDaIndustriaTest` reprovou nos SILOS; o diagnóstico achou também o armazém, a química, a
  metalúrgica e a subestação). A máscara faz a mesma conta na obra de antes da 3O e proíbe as células de dentro, as encostadas nelas e as do
  caminho de um buraco (a de teto a até 16 de um lado e a até 32 do outro); o saque só abre a coluna que não vira cômodo (o `podeAbrir`), e
  a vala põe o toco só no fundo de cascalho (nunca um chão novo). As frequências quase não mudaram (o pátio é grande).
- **Os blocos** (`BlocosDaIndustria`; a arte em `lab/obras_3o.py`, chamado pelo `lab/gera_energia.py`): `bobina_de_aco`, `moitao`,
  `bomba_centrifuga`, `contentor_ibc`, `bombona`, `carretel_de_cabo`, `cadeira_de_plastico`, `placa_de_seguranca` (a `PlacaDeSeguranca`: o
  pictograma, o estado e o SUPORTE: a parede, o alambrado, caída), `tampa_da_canaleta` e `toco_de_cabo`, sobre a `PecaComVariante` (a
  FACING, a FORMA de 0 a 7, a VARIANTE de 0 a 3). Sem letra nem marca: só o pictograma; as texturas 16 × 16 por código. O `Material` ganhou,
  no fim, as entradas da 3O (o extra: a forma nos bits 0 a 2 e o bit baixo da variante no 3, `Material.extra3O`; o terminado em `_2` soma 2
  à variante).
- **Medido** (o `Frente3OTest`, 31/10/2026; os 82 distritos da amostra): a metalúrgica (91 lotes) com a bobina em 54%, o moitão 46%, o
  carretel 26% e a placa 71%; a química (66) com a bomba em 68%, os recipientes 70% e a placa 53%; os silos (75) com os recipientes em 43% e
  a placa 61%; o armazém (37) com a bobina em 22%, os recipientes 14% e a placa 57%; o lote da subestação (34) com a seccionadora em 79%, a
  placa 68% e o carretel 56%. Nenhuma linha passa de 80% dos lotes de um tipo (o teste cobra). O saque em 22 de 82 distritos (27%), nunca
  dois; o λ 0,033 por caminhada de 10 km (o teto da ficha, 0,5). A prova do limite: 300 lotes, 4.237 células mudadas, todas da 3O; na regra
  de antes, as obras de antes; as seis digitais da decoração da indústria (o `InterioresDaIndustriaTest`) exatas com a 3O.

## A indústria por dentro (a decoração parte 3, a frente 3I, 05/11/2026)

O pedido do dono é o da decoração parte 3 (a lista executável, `docs/design/estudos/decoracao3/lista.md`, a §3.6: a prensa excêntrica, o
posto de solda, a esteira de roletes, o relógio de ponto, a porta-pallet desabada, os EPIs largados e a cena do turno interrompido; o
"+3I" da 3O: a placa de segurança também por dentro). ⚑ Tudo é proposta do agente, para o dono julgar nas fotos. A chave é a `RegraDa3I`
(decoração): na regra de antes e no mundo sem a parte 3, nada da 3I nasce. O código fica na decoração (o `Industria3I`; o como funciona em
[[14-a-decoracao]]); aqui, o que a indústria ganhou por dentro:
- **O pós-passe** (`Industria3I.posPasse`, chamado pelo `InterioresDaIndustria.local` depois das receitas de hoje, com o sorteio próprio):
  os móveis de antes ficam no lugar e na ordem (a prova do limite: só a variante da porta-pallet troca no lugar), e o que entra vai no fim
  da lista. A PRENSA EXCÊNTRICA (8 variantes: o corpo em C ou as duas colunas, as 3 cores, sem a correia, sem o volante, a grade aberta e a
  caída) em 35% das usinagens, encostada, a frente livre; o POSTO DE SOLDA (13: a cortina inteira, rasgada e caída, a máquina com os cabos,
  a aberta, o carrinho de oxicorte) em 40% das usinagens, a corrida de 4 células com a bancada; a ESTEIRA DE ROLETES (10: a carga, a curva, a
  ponta, o rolete faltando, o trecho caído, a caixa do lado, o trecho solto) em 50% dos galpões de planta (fora da subestação); os EPIs (13:
  as botinas, o capacete emborcado com a carneira, as luvas, o abafador) ao lado da bancada, do torno, da prensa, do armário e da
  porta-pallet, em 35% dos galpões (fora do armazém); o ANDAR CAÍDO da porta-pallet (5 variantes: o de baixo com as caixas ou os sacos, o de
  cima, a longarina caída inteira, o de cima vazio) em 16% das porta-pallets de frente livre, nunca duas vizinhas (a frente fica reservada:
  o estrado e as caixas no corredor); o DOMINÓ em 4% dos galpões de 120 células ou mais: a fileira de 3 a 6 tomba em cadeia, cada uma de
  pé só na beira de baixo do lado da queda, o pé escorregado e o canto de cima apoiado na seguinte, a última de pé (a célula de trás da
  primeira livre); o tapete de caixas e engradados no corredor.
- **O relógio de ponto** (12 variantes: na parede, bege ou cinza, os cartões cheio, pela metade ou vazio, sem o vidro, ARRANCADO com os
  furos na parede; no chão, o porta-cartões caído e os cartões espalhados) na entrada do distrito em 60% (a parede de verdade atrás, no bloco
  de cima do piso); a PLACA DE SEGURANÇA da 3O por dentro (o bloco dela, na forma de parede: os EPIs e a seta perto das portas, o raio e a
  alta tensão perto do quadro elétrico).
- **O TURNO INTERROMPIDO** (a cena IN 26, a única sem saque; `Industria3I.loteDoTurno`): num galpão de planta de pé (a metalúrgica, a
  química, os silos, no estado 0,45 ou mais) de 18% dos distritos que o têm (~1 em 8 de todos): nada tombado, a carga em todo trecho reto
  da esteira, a peça presa em todo torno, nenhuma porta-pallet caída, os EPIs largados ao lado das bancadas (no fim da lista; no mundo, o
  retoque da 3I põe esses acrescentados, que o Mobiliar.industria não conhece: a 2ª rodada de fotos achou o chão vazio antes do conserto).
- **Medido** (o `Frente3ITest`, 90 obras de cada tipo; 05/11/2026): a prensa em 33% das 82 usinagens e o posto em 30%; a esteira em 47%
  dos 382 galpões de planta e os EPIs em 37%; o andar caído em 3.880 de 33.373 porta-pallets (11,6%); 22 dominós; o relógio em 41 de 90
  entradas (46%); 557 placas em 719 galpões; o turno em 9 de 71 distritos (12,7%). A prova do limite (o `InterioresDaIndustriaTest.aProvaDoLimiteDa3I`): os
  móveis de antes iguais e na mesma ordem, os trocados só a porta-pallet, os novos só da lista da 3I; as digitais de antes exatas na regra
  de antes e as da 3I travadas (`DIGITAIS_DA_3I`).
- Fica de fora: a empilhadeira do dominó (a 3C não publicou o contrato); a mina por dentro (a decoração não mobilia a oficina nem o
  escritório da mina).

### A indústria por dentro da 4A (a decoração parte 3, a onda 4, a frente 4A, 10/11/2026)
O código fica na decoração (`Industria4A`; a chave `RegraDa4A`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4A"). Tudo sai pelas
listas que a 3I já leva ao mundo: o `InterioresDaIndustria.local` passa o CONTEXTO da 4A ao `Industria3I.posPasse` (na regra de antes, null);
nenhum gancho novo no mundo.
- **O vestiário e o laboratório** (o refazer, antes do pós-passe da 3I): a entrada tem o refeitório num prédio de uma sala (6 × 10) e o
  escritório de 2 ou 3 andares sem divisão (cada andar uma sala de ~100: o `Desenhos.entrada` e o `predioSimples`); o VESTIÁRIO fica no 2º
  andar do escritório em 55% das entradas (os armários de veneziana na cor de fábrica, cinza ou bege, 35% abertos e vazios; as fileiras de
  bancos com o cabideiro, o macacão e a toalha; o canto do banho, o box, a pia e às vezes a privada, em 60%; os EPIs no chão) e o LABORATÓRIO (a receita do laboratório da
  saúde) num andar de cima que sobra, em 25%. As receitas leem os ambientes de antes (o sorteio do distrito não anda); só os promovidos são
  refeitos, com o sorteio da 4A.
- **No pós-passe da 3I** (depois dos itens dela e ANTES do turno, para o retoque no mundo ler a conta com e sem o turno alinhadas): o
  REATOR COM AGITADOR na fileira de 1 a 3 no galpão do envase (a química, 35%), a ENSACADEIRA na cabeça da esteira de roletes do ensacamento
  (os silos, 50%; o pó cinza no lote de cimento, o bege no de grãos) com o saco empedrado no pé, o BANCO DE BATERIAS na casa de comando da
  subestação (60%, a fila de 2 a 4, o saqueado nunca igual ao vizinho) e na sala de controle (20%), o CALDEIRÃO no refeitório (30%), o
  CARRINHO DE MÃO no galpão (15%) e os MIÚDOS DE VERDADE (a latinha, a PET, o jornal: 30% dos cômodos).
- **O pé dos silos** (os sacos empedrados e as canecas do elevador, no chão ao ar colado na casca do silo e da torre do elevador; 55% dos
  lotes dos silos, de 1 a 3 focos; o de grãos só com as canecas): o gancho mínimo, pela obra (a busca do ar de fora a partir da beira do
  lote, o chão firme, a casca alta ao lado), sem contrato novo das Ruínas.
- **Os de parede** (o corte da 1F, no fim do `Industria3I.daParede`): o extintor perto de uma porta em 45% dos galpões e dos cômodos da
  entrada, o relógio de parede em 35% do refeitório, do escritório e do vestiário, fora das paredes da 3I.
- **Medido** (o `Frente4ATest`, 10/11/2026, as 480 obras de 80 distritos): o vestiário em 48 das 80 entradas (o box e a pia em 67% deles, a
  privada em 27%, os EPIs no chão em 63%; 355 bancos e 353 armários de veneziana), o laboratório em 16 das 80 (20%); o reator em 38% dos
  galpões da química, a ensacadeira em 53% dos dos silos (o saco empedrado no pé dela e os miúdos em 63%), o banco de baterias em 25% das salas da
  entrada (34 de 136) e em 48 das 80 casas de comando da subestação (60%; a medida da casa de comando de verdade desde o julgamento de
  12/11/2026: o "12% das salas da subestação" de antes, 48 de 415, contava também os 335 vãos fechados da subestação que o `Comodos` lê
  como cômodos e o ambiente dá como escritório, sem nenhuma parede livre: o banco nunca cabe neles), o caldeirão em 28% dos refeitórios, 105 miúdos no pé dos silos ao ar, 446 extintores e 106 relógios
  nas paredes. O limite: 44.875 móveis de antes no lugar, 1.567 nos cômodos refeitos (o vestiário e o laboratório), 180 obras com o turno
  conferidas (a conta com e sem o turno alinhadas); os novos fora dos refeitos: 378 miúdos de verdade, 79 carrinhos de mão, 20 caldeirões,
  94 reatores, 52 ensacadeiras, 87 bancos de baterias e 141 miúdos dos silos. Todos os da 4A pela regra do mundo (172 de 172 aceitos).

### O abrigo de mangueira nos galpões (a decoração parte 3, a onda 4, a frente 4S, 13/11/2026)
O código fica na decoração (`Emergencia4S.naParedeDaIndustria`, chamado no fim do `Industria3I.daParede`, depois dos de parede da 3I e da
4A; a chave `RegraDa4S`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4S"): um abrigo de mangueira por galpão (o GALPAO e a
USINAGEM de 12 células ou mais) em 35% deles, na parede mais perto de uma entrada do galpão (a até 3; senão qualquer uma), com a parede de
verdade atrás no bloco de cima, sem móvel alto embaixo, fora das células dos outros de parede; vai ao mundo pela lista que a 3I já leva
(nenhum gancho novo no mundo). Os móveis do chão não andam e os de parede de antes ficam no lugar e na ordem (o
`Frente4STest.oAbrigoNaIndustria`, a prova do limite). Medido (as 240 obras de 40 distritos da amostra do `Frente4ATest`; 13/11/2026):
129 abrigos em 330 galpões (39%), as variantes fechado 49, quebrado 21, aberto 9, sem a porta 16, meio fora 6, com o acionador 17,
desbotado 11.

## As peças da 4R nos lotes (a decoração parte 3, a frente 4R, 10/11/2026)
O `industria/Industria4R` (o Desenhos.planta o chama depois da 3O, sem o suporte depois: a plataforma erguida sobe em degraus; o sorteio
próprio, o SAL e os canais 2670 a 2689; nada na regra de antes). O TOMBADOR DE CAMINHÃO (◆) em 45% dos lotes de silos de GRÃOS (o de cimento
nunca): ao lado da moega (a conta do Desenhos.silos dá o lugar dela; os lugares em volta, do mais perto para o mais longe, nos dois
sentidos), A CÉU ABERTO (a coluna inteira vazia até o alto da obra: desde 11/11/2026, quando a foto achou a deitada dentro do galpão do
lote, entre as estantes da 3I), a plataforma de chapa xadrez de 4 × 16, o fosso de 2 na ponta do pivô (a grelha ou, na erguida e na torta, o fosso aberto em
30%) e a mureta listrada do lado; DEITADO (55%: a placa no nível do chão), ERGUIDO (35%: a 22,5 graus para sempre, os dois cilindros
esticados; sem o alto livre, a deitada) ou TORTO (10%: a placa torcida, um cilindro). O CONTRATO `Industria4R.tombador(lote)` (o marco
"tombador_*" no pivô: o canto, o sentido, o estado, os graus; a 4C põe o caminhão em cima da erguida). O BARRILETE DE VÁLVULAS ao pé de 50%
dos tanques da química (achados pela escada de mão e a parede de chapa): de 3 a 5 válvulas no cano ao longo de v, as pontas em tubo ou a de
canto; fechada, aberta, sem o volante (o volante caído no chão do lado), a crosta branca; a cor pelo lote. Os FARDOS de 25% dos armazéns,
junto do portão (longe da empilhadeira). Medido (o Industria4RTest, 12/11/2026, a céu aberto): o tombador em 64 dos 178 lotes de grãos (36%:
deitado 38, erguido 22, torto 4; o fosso com a grelha 16, aberto 10; sem lugar 14: as 7 deitadas de dentro do galpão ficaram sem lugar), 263 barriletes na química, os fardos em 23 armazéns; e o limite: com
a 4R, só mudam o retângulo do tombador e as células dos materiais da 4R (e o tubo das pontas do barrilete); os veículos do lote, iguais.

## O que ficou fraco (para a revisão do dono)

- Visto só nas prévias da conta: nenhuma foto no jogo ainda.
- As estruturas usam os blocos de hoje (a chapa, a viga, o poste deitado como tubo, o alçapão de ferro como grade de piso, a escada de
  mão do jogo): o tubo de verdade, a curva e o isolador ficam para os blocos novos.
- Muito pátio vazio em alguns lotes grandes (o preenchimento é por retângulos livres e às vezes deixa o vazio de propósito).
- O presídio do M4A3 (em andamento ao mesmo tempo) ainda não é lido pelo sítio: um distrito pode cair perto de um presídio fora da cidade.

Vizinhos: [[08-cidades-e-estradas]] · [[09-os-carros]] · [[12-os-aeroportos]] · [[00-mapa]]
