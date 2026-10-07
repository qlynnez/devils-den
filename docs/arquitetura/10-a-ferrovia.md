---
title: A ferrovia — o mod Ruínas (o trilho em blocos: o bloco dono, as formas, os modelos feitos em código, as texturas e a vitrine)
atualizado: 07/10/2026
cobre: mods/ruinas (estrada/FormasDoTrilho, GeometriaDoTrilho, ModelosDoTrilho, VitrineDoTrilho; bloco/Camadas, Trilho, TrilhoNaCurva, TrilhoNaPassagem, ParaChoque, TrilhoSolto, Trelica; client/ModelosDosTrilhos), os testes CamadasTest, FormasDoTrilhoTest, GeometriaDoTrilhoTest e PreviaDoTrilhoTest, lab/gera_ferrovia.py, "a ferrovia" em lab/gera_texturas.py e o /dd ferrovia vitrine do devilsden_dev
---

# A ferrovia (mod Ruínas)

## O que é

O M4A1a do capítulo 1, a malha ferroviária ([[../design/01-capitulo-1-ambientacao]], "O M4A1: os outros meios de
transporte", pedido de 06/10/2026; [[transportes-m4a1]]). Este documento cobre, por enquanto, **os blocos e a arte**
(a rodada 1b do plano do M4A1a): o trilho, as curvas, a passagem de nível, o para-choque, o trilho solto, a treliça,
o lastro e o cascalho, os modelos feitos em código e as texturas. A rede (as linhas entre as metrópoles, o roteador,
o perfil, o desenho dos donos) é a rodada 1a; a construção no chunk junta as duas na rodada 2. Ainda **não há trilho
no mundo gerado**: só a vitrine do devilsden_dev põe estes blocos.

A decisão do dono que manda aqui (D1, 07/10/2026): "Deixe o trilho com 3 blocos de largura, criando um bloco único
para ele." Vale a **bitola larga** (24 px entre os eixos dos trilhos, 1,5 m) e o **bloco dono**: em cada passo do eixo,
uma coluna recebe o bloco do trilho, e o modelo dele desenha a via inteira (os dois trilhos, os dormentes e o lastro de
cima) sobre 3 colunas (5 na diagonal); as vizinhas só têm lastro. O plano técnico, com as cinco decisões e o contrato
para os implementadores, está em `docs/design/estudos/m4a1/plano-m4a1a.md`; o estudo, em `docs/design/estudos/m4a1/`.

## A porta: a pergunta e onde está a resposta

| se a pergunta é… | vá para |
|---|---|
| que forma tem o dono desta coluna? (o número que fica salvo no chunk) | FormasDoTrilho, e a seção "As formas" |
| o que o modelo de um bloco desenha? (as caixas, a bitola, os dormentes) | GeometriaDoTrilho |
| como o jogo acha o modelo? (o nome, as variantes, as texturas) | ModelosDoTrilho (a conta) e ModelosDosTrilhos (o cliente) |
| quais são os blocos, os estados, a colisão? | a tabela "Os blocos" |
| de onde vêm as texturas e os JSON? | `lab/gera_texturas.py` ("a ferrovia") e `lab/gera_ferrovia.py` |
| como ver tudo sem gerar mundo? | o /dd ferrovia vitrine (no jogo) e o PreviaDoTrilhoTest (a vista de cima, sem jogo) |
| como a rede escolhe a forma de cada dono? | a junção: `FormasDoTrilho.indice(...)` com o lado de `FormasDoTrilho.ladoDaDobra(...)`, na seção "As formas" |

## Como funciona

### O bloco dono e a bitola (GeometriaDoTrilho)
- **As medidas** (px; a constante única da bitola é `MEIA_BITOLA`, lida pela passagem, pelo para-choque e, no
  M4A1b, pelos truques dos trens):

  | peça | medida |
  |---|---|
  | os trilhos | o eixo a ±12 do eixo da via (24 entre eles), 2 × 2, em cima dos dormentes |
  | os dormentes | 40 de comprimento (±20 do eixo), 4 de largura, 1 acima do lastro |
  | o topo do trilho | 3 px acima do topo do lastro (`TOPO_DO_TRILHO`) |
  | o lastro do dono | a caixa de 16 × 2n × 16 no nível n > 0 |

- **O alcance:** o desenho passa até 1,31 bloco para as colunas vizinhas (medido; o teto do teste é 1,4). É só
  desenho: nenhum bloco é escrito fora da coluna do dono, e a luz é a do dono.
- **A altura de 2 em 2 px:** o topo do lastro T (px absolutos) dá o bloco do trilho (`blocoDoTopo`, floorDiv(T, 16)) e o
  nível (`nivelDoTopo`, de 0 a 7). Com nível 0, o modelo é só dormentes e trilhos, sobre o bloco cheio de baixo. Na rampa
  de 1 em 40, o topo sobe 2 px a cada 5 blocos (a laje daria 8 px a cada 20).
- **O sinal do giro** mora em `anguloDoJogo` e só lá ([[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]): a
  caixa nasce ao longo de +x e o jogo gira em volta de +y levando +x para (cos a, −sen a); o ângulo que leva +x para
  (ux, uz) é −atan2(uz, ux). O teste confere a diagonal (1, 1) pelos cantos, com a conta do FaceBakery e com o joml.

### As formas (FormasDoTrilho)
- **As 16 direções** (módulo 180°): os passos primitivos (1, 0), (4, 1), (2, 1), (4, 3), (1, 1)… até (−4, 1), em ordem de
  ângulo do leste para o sul. As retas são as direções 0 (x), 4 (a diagonal noroeste-sudeste), 8 (z) e 12 (a
  nordeste-sudoeste).
- **As 76 formas**, numa tabela de ordem fixa:

  | índices | o quê | quantas | bloco |
  |---|---|---|---|
  | 0 a 3 | a reta (x, noroeste, z, nordeste) | 4 | TRILHO (o rumo) |
  | 4 a 43 | a corda: as 12 direções inclinadas × o desvio do dono (−8, −4, 0, 4 px nas de período 4; −8 e 0 nas de período 2) | 40 | TRILHO_NA_CURVA (forma − 4) |
  | 44 a 75 | a dobra: o vértice entre duas direções vizinhas, no meio do bloco (16 pares × 2 lados) | 32 | TRILHO_NA_CURVA (forma − 4) |

  ⚑ **A ordem é contrato:** o número da forma fica salvo no chunk. Só se acrescenta no fim; o FormasDoTrilhoTest prende
  a lista de referência.
- **O desvio** é o da conta inteira do desenho (trilho.md 13): no passo t de uma perna de passo (q, b), a coluna é
  v = floorDiv(2·b·t + q, 2·q) e o desvio 16·(b·t − q·v)/q, no eixo menor do mundo. O teste confere que todo desvio das
  16 direções, nos dois sentidos, tem forma.
- **O lado da dobra:** com u = o vetor da menor direção do par (de 0° a 180°; o par 15 vai até 180°), o lado 0 tem o
  centro da curva em +giro90(u) = (−u.z, u.x); o lado 1 é o espelho. Para quem anda para o leste e vira para o sul, é o
  par 0, lado 0. A dobra não depende do sentido de quem anda (o teste confere as 64 viradas nos dois sentidos).
- **⚠ O lado da dobra NÃO é a direita ou a esquerda de quem anda.** A mesma curva andada nos dois sentidos vira para a
  direita num e para a esquerda no outro, e tem um lado só: (1, 0) → (4, 1) vira à direita, (−4, −1) → (−1, 0) vira à
  esquerda, e as duas são o par 0, lado 0. Das 32 viradas para a direita, só 16 caem no lado 0: mandar o lado
  "natural" espelharia metade das dobras (os braços para o lado errado, os trilhos sem emendar). O lado sai de
  `FormasDoTrilho.ladoDaDobra(...)`, com o passo de quem chega e o de quem sai; o FormasDoTrilhoTest confere as 64 viradas pela
  geometria (os braços da forma apontam para de onde se vem e para onde se vai). (⛑ 07/10/2026, a revisão da rodada 1b.)
- **⚑ A junção com a rede** (rodada 2): o Dono do desenho da rede dá a direção, o desvio, a dobra (a outra direção do
  vértice, ou −1) e o lado, **calculado por `FormasDoTrilho.ladoDaDobra(...)`**; `FormasDoTrilho.indice(...)` devolve a
  forma, e `Trilho.estado(...)` o bloco (a reta no TRILHO, o resto no TRILHO_NA_CURVA). Quem tem os passos de quem
  chega e de quem sai pode chamar direto `FormasDoTrilho.dobra(...)`, que acha o par e o lado sozinho. Na curva não há
  trilho arrancado: `Trilho.estado(...)` de uma curva sem trilhos lança erro, e quem chama põe só o lastro.

### Os dormentes e os trilhos no dono
- **Os dormentes:** o padrão de cada passo inteiro, (j + 0,5)/n do passo, contínuo de dono a dono: 2 por passo (a cada
  8 px na reta, 8,25 a 10 nas cordas), 3 na diagonal (a cada 7,54).
- **Na dobra**, cada meio leva os seus. O dormente que cairia no vértice (o da diagonal) entra no **meio do vão** entre o
  último de um lado e o primeiro do outro, de través ao pedaço onde cai: entre a corda de 3/4 e a diagonal, no vértice
  ele ficaria a 5 px do vizinho (um dormente dobrado), e sem ele sobraria um vão de 12,5 px; no meio, os dois vãos ficam
  de 6,3 px. (O estudo punha o dormente no vértice; é a correção do implementador, medida no teste.)
- **Os trilhos** são caixas contínuas de dono a dono (a ponta de um é o começo do outro, a menos de 1e-6 px, em toda
  corda, desvio e dobra e nas viradas de R = 160 a 384). Na dobra, os dois pedaços se encontram em meia-esquadria: a
  ponta anda até 1,48 px além do ponto reto (12·tan(δ/2), δ ≤ 14,04°).
- **As formas de curva ficam 0,05 px abaixo:** na agulha, onde o dormente do desvio cruza o da linha, não brigam.
- **As variantes do TRILHO** (sorteadas pelo jogo pela posição do bloco, com peso; proposta do agente, do estudo): o
  dormente podre (no concreto, trincado), o dormente que falta, a junta (as talas dos dois lados de cada trilho, no
  começo do passo) e o trilho flambado (o meio desviado 1,5 px). Madeira 62/18/10/7/3, concreto 80/8/5/5/2; sem os
  trilhos, só as três primeiras. A curva fica com a normal.

### Os blocos
| id | classe | estados | colisão e forma | item; solta |
|---|---|---|---|---|
| `lastro`, `cascalho` | Camadas | camadas 1 a 8 (8 = cheio, o padrão) | a camada inteira (2n px; a neve tira uma); firme como chão (forceSolidOn) | sim, pá; uma camada por camada |
| `trilho` | Trilho | rumo (x, noroeste, z, nordeste) × nivel 0-7 × estado (inteiro, so_dormentes) × dormente (madeira, concreto): 128 | a caixa do lastro (nenhuma no nível 0); o contorno até o topo do trilho | sim, picareta (o rumo pelo olhar); nada |
| `trilho_na_curva` | TrilhoNaCurva | forma 0-71 × nivel × dormente: 1.152 | como o trilho | sem item; nada |
| `trilho_na_passagem` | TrilhoNaPassagem | forma 0-75 × metade × piso (asfalto, rachado, arenoso, empoeirado, painel): 760 | o bloco cheio, ou a laje | sem item; nada |
| `passagem`, `laje_de_passagem` | Block, SlabBlock | 1 e 6 (a laje: type × waterlogged) | cheio, laje | sim, picareta; ele mesmo |
| `para_choque` | ParaChoque | rumo 0-7 (de 45 em 45° a partir de +x; para onde o trem pararia) × nivel × dormente: 128 | o lastro, os postes e a viga (passam para as colunas dos lados, os postes até 6 px e a viga até 12, como a cerca passa para cima; na diagonal, a viga é uma caixa no meio) | sim, picareta; nada |
| `trilho_solto` | TrilhoSolto | rumo 0-15 (de 22,5 em 22,5° na volta inteira: o erguido levanta a ponta para o rumo) × pose (deitado, erguido): 32 | 2 px deitado, 10 erguido | sim, picareta; nada |
| `trelica` | Trelica | axis (x, z) × peca (sobe, desce, cruz): 6 | o painel de 2 px | sim, picareta; ela mesma |

- **A treliça, pelo mundo:** a SOBE sobe para +x no eixo x e para +z no eixo z (o blockstate gira y = 90, que leva +x
  para +z); vista de +z (eixo x) ou de −x (eixo z), sobe para a direita. A Warren põe a SOBE onde a altura cresce com a
  coordenada da parede.
- **O trilho solto** tinha 8 rumos em meia volta: o erguido não é simétrico, e todo trilho encostado apontava para o sul
  (⛑ 07/10/2026, a revisão da rodada 1b; [[nada-com-cara-de-padrao]]). Agora são 16 (`RUMOS_DO_TRILHO_SOLTO`).

- O trilho, a curva, a passagem, o para-choque e o trilho solto **não soltam nada por enquanto**: a sucata é o M4c, como a
  do carro. A oclusão do trilho e do para-choque é só a caixa do lastro (no nível 0, o bloco de baixo continua visível).
- **O piso da passagem** sai do bloco lido na coluna da pista (o PisoDaPassagem.de): o asfalto e a laje de cada
  bioma, a faixa amarela conta como o rachado, o painel é a PASSAGEM; o buraco dá null (quem chama usa o do bioma).
- O registro é em BlocosRuinas (o grupo "a ferrovia"); a curva e a passagem usam o `registrarSemItem(...)`.
- Os ids em português, sem acento ([[ids-em-portugues]]).

### Os modelos feitos em código (ModelosDosTrilhos, ModelosDoTrilho)
- **Por que em código:** o leitor do JSON só aceita os giros de −45, −22,5, 0, 22,5 e 45 graus e coordenadas de −16 a 32
  (o Deserializer do BlockElement); o construtor do BlockElement e o FaceBakery aceitam qualquer ângulo e qualquer
  posição. Sai um modelo de bloco comum, o mesmo caminho do JSON: nada de FabricBakedModel, nada de Indium.
- **A API** (conferida no jar fonte da Fabric API 0.92.12, fabric-model-loading-api-v1 1.0.4): o ModelLoadingPlugin
  registrado no `onInitializeClient()` das Ruínas; um ModelResolver responde pelos ids "devilsden_ruinas:block/ferrovia/…"
  (não há arquivo; o nome diz o que desenhar: `trilho_f0_n0_inteiro_madeira_normal`, "passagem_f12_meia_painel",
  "para_choque_r3_n7_concreto", "trilho_solto_erguido"); um BlockStateResolver por bloco põe em cada estado um
  MultiVariant (o jogo assa cada id uma vez só). O TRILHO sorteia as variantes com peso; o TRILHO_SOLTO gira o modelo
  inteiro pelo rumo (o giro do Variant, com o sinal de `anguloDoJogo`) e inclina o erguido em volta de z.
- **Os cuidados:** a UV é explícita em toda face (a automática de uma caixa fora do bloco leria fora do desenho, no
  atlas); o pai é minecraft:block/block (as posições de item); a oclusão de ambiente fica desligada (calculada no dono,
  ficaria errada sobre a coluna vizinha); as faces de baixo do que está apoiado não são desenhadas; as faces do lastro e
  do piso no contorno do bloco somem quando o vizinho as cobre.
- **Os itens** (`lab/gera_ferrovia.py`): o do trilho, o do para-choque e o do trilho solto apontam para os modelos
  "block/ferrovia/…", menores que um bloco (o desenho passa da coluna).

### As texturas (lab/gera_texturas.py, "a ferrovia", sementes 9501 a 9509)
| textura | como é (e as faixas de UV, as de `GeometriaDoTrilho.uv(...)`) |
|---|---|
| `lastro` | brita cinza angulosa, a sombra embaixo de cada pedra, uns pontos de ferrugem |
| `cascalho` | mais fino e mais marrom, com terra |
| `dormente_madeira` | linhas 0-3 o topo (o veio, duas rachaduras, as placas de apoio escuras em u 2-3 e 12-13, onde passam os trilhos), 4 o lado; 6-9 o topo podre, 10 o lado podre |
| `dormente_concreto` | o mesmo arranjo: cinza claro, os grampos enferrujados, a cintura mais escura; 6-10 o trincado |
| `trilho` | linhas 0-1 o boleto (a ferrugem mais clara), 2-3 a alma escura (o sulco da passagem usa a 2), 4-5 a ponta (o perfil em I) |
| `passagem` | o painel de borracha estriada em placas de 8, as juntas escuras e as travas |
| `trelica`, `trelica_cruz` | a barra de aço de canto a canto (recorte), com rebites; emenda na diagonal do bloco vizinho |
| `para_choque` | a frente da viga listrada de vermelho e branco desbotados (12 × 6), o topo dela, o lado e o topo do poste |

### A vitrine e a prévia
- **No jogo:** o /dd ferrovia vitrine (ComandosFerrovia, devilsden_dev) põe tudo numa grade a leste e ao sul de quem
  chamou, sobre um chão de cascalho: as 76 formas nos níveis 0, 3 e 7, de madeira e de concreto (seis painéis de 10 × 8;
  a forma i na coluna i % 10 e na linha i / 10, a cada 4 blocos); a passagem nas 76 formas e nos 5 pisos; os para-choques
  nos 8 rumos e os trilhos soltos nos 16; as paredes de treliça; e, a partir de x + 160, os trechos (as retas, as diagonais, a
  virada de R = 48, a agulha e a rampa de 2 em 2 px). A conta de onde vai cada peça é a `VitrineDoTrilho.lugares()`.
- **Sem jogo:** o PreviaDoTrilhoTest desenha a vista de cima com as texturas de verdade (a face de cima de cada caixa)
  e salva os PNG na pasta da variável DEVILSDEN_PREVIAS (ou no temporário do Java): as retas e as diagonais com o
  para-choque e os trilhos soltos, a virada de R = 300 (inteira e de perto nas dobras), a agulha, as 76 formas e a
  passagem. É para o agente conferir a geometria; quem aprova é a foto no jogo.
- ⚠ `VitrineDoTrilho.pernas(...)` faz os donos de uma polilinha com a mesma conta do desenho, mas **não é** o Desenho da
  rede: serve à vitrine e à prévia.

## Medido

### Na conta (07/10/2026: CamadasTest 3, FormasDoTrilhoTest 6, GeometriaDoTrilhoTest 11, PreviaDoTrilhoTest 1)
- **Os modelos assados:** 2.584 (o trilho e a curva 1.664, a passagem 760, o para-choque 128, o trilho solto 32, um por
  rumo e pose), 63.072 quads (24,4 por modelo). **Memória estimada: 11,6 MB** (176 bytes por quad, 400 por modelo). É
  estimativa: a medida no jogo (o F3 antes e depois) fica para a rodada de fotos. Se pesar, o dormente vira tingimento
  (a mesma geometria assada uma vez) e cai perto da metade.
- **O alcance:** 1,31 bloco; **a meia-esquadria:** até 1,48 px; **o passo dos dormentes** nos trechos de prova: de 6,26 a
  10,00 px.
- **A emenda:** os trilhos emendam de dono a dono em todas as retas e cordas nos dois sentidos, nas 64 viradas de uma
  direção para a vizinha e nas viradas de R = 160, 224, 300 e 384 (e nas espelhadas e de volta).

### No jogo
- Ainda não: o jogo não foi aberto nesta rodada. As fotos (a vitrine) vêm com a rodada de integração.

## Onde quebra, e como se percebe

- **O bloco do trilho aparece roxo e preto:** o nome do modelo não bate com o que o ModelResolver lê (o
  `ModelosDoTrilho.ler(...)`), ou a textura não existe. O GeometriaDoTrilhoTest confere que todo nome volta à chave.
- **O trilho de um trecho já gerado mudou de desenho:** alguém mudou a ordem das formas (o FormasDoTrilhoTest reprova).
- **Os trilhos não emendam, ou ficam espelhados na diagonal:** o sinal do giro (`anguloDoJogo`) ou a regra do desvio; o
  teste pega pelos cantos e pelas pontas.
- **O desenho que passa para a vizinha some de um ângulo:** o jogo corta o que fica fora da seção de 16 × 16 × 16 do
  dono quando a seção dele sai da tela. É raro (o desenho passa no máximo 1,31 bloco).
- **Com o Sodium** (o pack ainda não tem): não verificado. Ele desenha o modelo de bloco comum, mas conferir o desenho
  fora do bloco quando ele entrar ([[../modpack/00-catalogo]]).
- **Um dormente dobrado ou um vão na curva:** a regra do vértice (`VAO_NO_VERTICE`); o teste do passo dos dormentes pega.
- **Metade das dobras sai espelhada (os braços para o lado errado):** o lado da dobra foi mandado como a direita ou a
  esquerda de quem anda; tem de sair de `FormasDoTrilho.ladoDaDobra(...)`.
- **Uma piscada (briga de faces) atrás do para-choque:** a ponta do trilho no mesmo plano da face de trás do poste; o
  trilho acaba no meio do poste, e o GeometriaDoTrilhoTest confere.

## O que conferir antes de mexer

- **⚑ A ordem das formas** (FormasDoTrilho) é contrato salvo no chunk: só acrescentar no fim, e no teste também.
- **A bitola** é a `MEIA_BITOLA`, uma só; quem desenhar a passagem, o para-choque, a cancela e os trens lê daqui.
- **O sinal do giro** é o de `anguloDoJogo`; o giro do Variant do trilho solto usa o mesmo.
- **A textura e a UV andam juntas:** a faixa de cada peça (GeometriaDoTrilho.uv) e o desenho em `lab/gera_texturas.py`.
- **Os JSON** do lastro, do cascalho, da passagem, da treliça e dos itens saem do `python lab/gera_ferrovia.py` (com a
  conferência no fim); o trilho e os outros feitos em código não têm blockstate em JSON.
- **A rodada 2** usa: `FormasDoTrilho.indice(...)` (o Dono da rede, com o lado de `ladoDaDobra(...)`), `Trilho.estado(...)` (o bloco do dono; a curva arrancada é só lastro),
  `GeometriaDoTrilho.blocoDoTopo(...)` e `nivelDoTopo(...)` (o Y e o nível de cada coluna), `Camadas.CAMADAS` (as
  vizinhas) e o PisoDaPassagem.de (a passagem de nível).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[09-os-carros]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[transportes-m4a1]] · [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]]
