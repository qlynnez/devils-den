---
title: Estudo de variação (fase 0) — os veículos, as peças soltas, as variações raras e o caminhão de lixo
atualizado: 16/10/2026
cobre: os itens 1 (a roda, as peças que parecem "blocos pretos", o carro cortado ao meio e as peças novas), 6 (as variações raras de veículos) e 7 (a integração com a decoração e o lixo) da atualização de variação, e o caminhão de lixo do item 2; como funcionam hoje as peças (JuntoDosCarros, NaOficina, lab/veiculos/peca_*.py), os acessórios (TipoDeCarro, Pinturas, o limite de 512, o lab), os sorteios (Mistura, Frota, Estacionar) e as impressões digitais dos testes; o desenho e os tamanhos propostos; a forma, os tipos e a frequência de cada variação; de quem é cada bloco; os arquivos, os nomes reservados, o tamanho e o corte. Só leitura; tudo proposta do agente
---

# Estudo de variação: os veículos (fase 0, 16/10/2026)

Só leitura: nada mudou em `mods/` nem em `lab/`. Rodei `python lab/previa_carros.py` (as seis peças, de cima e de 3/4 ao lado do hatch;
a moto com o baú) e `python lab/previa_blocos.py decoracao_lixo|decoracao_oficina --mod decoracao`, com `PYTHONDONTWRITEBYTECODE=1` e a
saída no scratchpad; olhei as fotos de 16/10/2026 (`docs/design/fotos/ressalvas-16-10/`, com zoom) e medi as cores dos PNG. O pedido é o
do dono ([[../../01-capitulo-1-ambientacao]], "A atualização de variação"); **o resto é proposta do agente**. Os números: com fonte
(citada), conta minha (mostrada) ou "a medir".

Abreviações. Carros (`mods/carros/src/main/java/com/devilsden/carros/`): **JC** `JuntoDosCarros.java`, **NO** `NaOficina.java`, **TC**
`TipoDeCarro.java`, **PI** `Pinturas.java`, **FR** `Frota.java`, **MI** `Mistura.java`, **EST** `Estacionar.java`, **CDA**
`CenasDosAvioes.java`, **BC** `BlocosCarros.java`, **CR** `client/.../CarroRenderer.java`. Testes (`mods/carros/src/test/.../carros/`):
**MT** `MilitaresTest.java`, **RAT** `RodoviasDeAntesTest.java`, **FSQ** `FrotaSemAQuedaTest.java`, **TT** `TrensTest.java`. Decoração
(`mods/decoracao/src/main/java/com/devilsden/decoracao/`): **MOB** `Mobilia.java`, **INT** `Interiores.java`, **LNR** `LixoNasRuas.java`.
lab: **GC** `gera_carros.py`, **GD** `gera_decoracao.py`, **TJ** `tipos_java.py`. **D09** e **D14**: `docs/arquitetura/09-os-carros.md` e
`14-a-decoracao.md`.

---

## 0. A resposta curta

1. **Toda roda de CARRO solta já sai deitada** (rolagem ±90) nos cinco lugares que a põem (JC:208, JC:377, JC:446, NO:279, NO:305). **Ainda
   sai de pé:** a roda de avião `PECA_RODA` em 35% dos destroços (CDA:1131), que é **o mesmo modelo** da roda grande do caminhão e do
   ônibus (JC:193); as pernas do trem de pouso (CDA:1132-1133); e a PILHA_DE_PNEUS tombada da decoração (quatro pneus de pé em fila).
2. **Por que "blocos pretos" (medido):** a roda (62,61,59), o para-choque (53,50,47) e a pilha (27,27,28) têm a cor do asfalto
   (60,61,64): somem na pista e viram mancha preta na calçada (141,138,131). A porta e o capô são chapas de 1 px deitadas. Das 135 peças
   postas na conta, 89 (66%) são escuras e só 18 (13%) têm a cor do carro.
3. **A maior parte do preto nem é do carro:** no zoom da foto `pecas_para_choque_0.png`, os objetos pretos são o PNEU_SOLTO QUADRADO e o
   SACO_DE_LIXO da decoração; o para-choque nem aparece. Pela conta, ~670 montes pretos de lixo por 10 km de rua contra ~20 peças escuras
   de carro. Na oficina mecânica, o pneu tem **cinco desenhos** de três mods.
4. **O desenho proposto:** contraste antes de detalhe (a cor do carro no que o carro mostra, o aro claro, o pó na borracha), silhueta com
   altura (o capô em tenda, a porta de 2 px com o forro), a FRENTE ARRANCADA (o para-choque com a grade e os faróis) e um desenho só de pneu
   nos três mods. Peças novas pequenas e texturizadas: motor 9x7x6, radiador 14x10x2, engrenagens 7x6x2; e o carro partido em duas metades.
5. **As variações raras:** o que está PRESO ao veículo é acessório no modelo (bits; cabe nas texturas de hoje sem crescer); o que CAIU é
   veículo ou bloco posto ao lado pelo caminho das peças (`JuntoDosCarros.noChunk`) e dos miúdos. Um decorador só (`Variacoes`) no fim do
   `Estacionar.veiculosDoChunk`: a Frota e as três impressões digitais ficam iguais.
6. **Raridade:** cada variação com λ ≤ 0,5 por 10 km (a chance de ver a mesma duas vezes em 10 km fica ≤ 9%); ~1,5 cena rara por 10 km de
   rodovia e ~2,5 por 10 km de rua, cada uma de um tipo e com sub-variantes.
7. **O baú de entrega já existe**, em 25% das motos (`lab/veiculos/moto.py:149-153`, TC:93): não é raro. Pergunta ao dono (seção 7).
8. **O caminhão de lixo:** tipo novo `CAMINHAO_DE_LIXO` (MAQUINA, fora da Mistura, como os de serviço do aeroporto), posto por um lugar
   próprio (`NaColeta`: ~1,3 por metrópole, 25% das vilas; `NoAterro`: 1 a 3, quando o aterro existir).
9. **Integração:** um dono por bloco, pela ordem das dependências (Ruínas ← Carros ← Decoração); o Carros publica a "carga" de cada
   veículo e a Decoração põe o papel, as sacolas e as caixas dela.
10. **Tamanho: grande.** O corte está na seção 8.

---

## 1. A roda (item 1): onde ainda pode sair de pé

| quem põe | onde | a peça | a rolagem | código |
|---|---|---|---|---|
| `JuntoDosCarros.doCarro` | do lado do carro sem rodas (75%; o caminhão e o ônibus 50%) | PECA_RODA_DE_CARRO; a grande é a PECA_RODA do avião | ±90 sempre; o dado `eraDePe` continua tirado | JC:54-62, 193, 201-208 |
| `JuntoDosCarros.daRodovia` | acostamento, 1 a cada 250 a 700 blocos | PECA_RODA_DE_CARRO | ±90 | JC:353, 377 |
| `JuntoDosCarros.doPosto` | pátio do posto, 0 a 2 | PECA_RODA_DE_CARRO | 90 | JC:446 |
| `NaOficina.pecas` e `pecasDaFrente` | pátio, do lado do desmontado, meio-fio | PECA_RODA_DE_CARRO | 90 | NO:279, 290-326 |
| `CenasDosAvioes.pedido` (aeroporto CDA:1270 e 2925; quedas `CenasDasQuedas.java`:245; metrópole `QuedasNaMetropole.java`:2174) | destroços de avião | PECA_RODA (⌀ 18 px, a roda grande do caminhão) | **0 (de pé) em 35%** | CDA:1131 |
| idem | idem | PECA_PERNA, PECA_PERNA_LARGA (a perna com as rodas) | de pé em 25% e em 60% | CDA:1132-1133 |
| decoração (oficina do posto e mecânica) | cantos e paredes | PILHA_DE_PNEUS **tombada** (5% a 35%: INT:1461) | `tombar` gira as caixas 90° em x (GD:90): os 4 pneus de pé em fila | MOB:66; INT:1110, 1284-1286 |
| decoração (lixo da calçada, oficinas) | calçada; chão da oficina | PNEU_SOLTO | deitado, mas **quadrado** (4 caixas em anel, 14 px) | MOB:48; GD:708; LNR:31-34; INT:1041, 1120, 1303 |

Propostas: deitar a roda de avião (±90) ou deixá-la "encostada" (70 a 80°) num destroço, como o dono decidir (D09:977-978 já a deixou "para
o dono"); a perna de um eixo deitada, o truque de 4 rodas de pé (é estável); a PILHA_DE_PNEUS com `tomba=false` ou o tombado como 2 ou 3
pneus escorregados, deitados. O javadoc de NO:31 ainda diz "com a roda que pode ficar de pé" (velho). A foto de prova sai de um mundo com
nome nunca usado, conferindo `[roteiro] criando o mundo` no log ([[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).

---

## 2. As peças (item 1)

### 2.1 O que medi

| peça (ficha) | medidas hoje (px) | a cor que se vê (média do PNG visível) | espessura | postas na conta (D09:971-973) |
|---|---|---|---|---|
| PECA_RODA_DE_CARRO (TC:390) | ⌀10 x 4 | (62,61,59): borracha (36,35,34), aro (146,146,142) de raio 3 | 4 | 64 (+7 grandes) |
| PECA_PORTA_DE_CARRO (TC:393) | 16 x 20 | a cor do carro (92% neutras, D09:926) + o forro (57,49,44) | 1 (a ponta 1,5) | 7 (de 35 carros sem porta, D09:969) |
| PECA_CAPO (TC:396) | 26 x 18 | a cor do carro + o chassi (25,23,21) | 1 (o vinco 2) | 11 |
| PECA_PARA_CHOQUE (TC:399) | 28 x 4 | (53,50,47): plástico escuro, cor 0 na ficha (JC:275) | 1 (os suportes 2) | 18 |
| PECA_MIUDEZAS (TC:402) | 16 x 16 | vidro (114,120,119) em lascas de 0,5 px; retrovisor preto | 0,5 a 2 | 28 |
| PECA_PNEUS_EMPILHADOS (TC:406) | 10 x 11 x 8 a 20 | (27,27,28) | — | 226 pilhas em 120 postos |

O chão (as texturas das Ruínas): asfalto (60,61,64), empoeirado (84,84,82), calçada (141,138,131), concreto (145,145,141). O lixo da decoração:
`saco.png` (34,34,35), `pneu.png` (33,33,32), `borracha.png` (34,34,34).

### 2.2 Por que não se reconhecem

1. **Contraste zero.** A roda e o para-choque têm a luminância do asfalto (~60): na pista somem; na calçada viram mancha preta. A pilha é
   quase preta pura.
2. **Sem silhueta.** Dos olhos (1,62 m), a chapa de 1 px deitada a 6 blocos ocupa uns 2 px de tela: de lado, a porta e o capô são uma linha.
   O que se reconhece de longe é altura e contorno; a moldura da janela da porta só aparece de cima (a prévia de cima).
3. **Nenhum traço próprio.** A porta é um retângulo da cor do carro com a moldura vazia; o capô, um retângulo com outro em cima (o "vinco"
   de 2 px não lê como amassado); o para-choque, uma vara preta. O para-choque do carro é a faixa preta de 3 px (GC:279); a grade e os faróis
   estão na textura "frente" da lataria, não nele: a peça solta não leva "a cara" do carro.
4. **Pouca cor.** Porta e capô são 13% das peças postas, e a porta só cabe no chão de um topo só e de bloco inteiro (D09:969-970).
5. **O lixo da decoração no mesmo lugar e da mesma cor.** Na calçada, 4% das colunas têm um monte (LNR:20), e 42% deles são pretos (os
   sacos 30% e o pneu 12%: LNR:31-34). Conta minha: 4 colunas de calçada (RUA e AVENIDA têm 2 de cada lado) × 10.000 × 4% × 42% ≈ 670 por
   10 km de rua; as peças escuras de carro, ~153 carros por 10 km × 135/681 peças por carro × 66% ≈ 20. Na foto do "para-choque", o que se vê
   são dois PNEU_SOLTO quadrados e um SACO_DE_LIXO; o para-choque some no asfalto.
6. **Não é luz.** O CR acende o veículo inteiro com a luz do bloco do meio (CR:79-95), e o bloco é `noOcclusion` (BC); a lição
   [[../../../aprendizados/a-face-paralela-pega-a-luz-do-vizinho]] é dos modelos de bloco. É a arte.

### 2.3 O desenho proposto, peça a peça

As regras: (a) a massa de cor primeiro: a pintura do carro (a `pintura` tingida, com a ferrugem dele, como a porta e o capô já fazem) em tudo
o que o carro mostra pintado; (b) pontos claros: o cromo, o vidro com o pixel de brilho, o aro, os faróis; (c) 3 px ou mais de altura para
dar contorno; (d) a borracha velha é cinza de sol e pó, não preta; (e) nada de pseudo-letra no pneu, e conferir na prévia com `--escala 10`
([[../../../aprendizados/o-icone-pequeno-engana]]).

| peça | o que muda | hoje → proposto (px) |
|---|---|---|
| RODA | o aro maior e claro (o aço prata ou o preto com os 4 parafusos e a calotinha), o flanco cinza de pó (~(70,66,60)) com o anel do talão, a banda com os sulcos na diagonal; sempre deitada | ⌀10 x 4 → igual (é a roda de 62 cm) |
| PORTA | 2 px, com a beira de dentro; em 50% caída de cara no chão, mostrando o FORRO (o painel cinza ou bege, o descanso de braço, a maçaneta de dentro, a manivela, o alto-falante redondo); a moldura com lascas do VIDRO do carro; as duas dobradiças cromadas na frente e a fechadura atrás; a maçaneta de fora cromada; a ponta torta | 16 x 20 x 1 → 16 x 19 x 2 (até 4 na ponta) |
| CAPÔ | a TENDA (a mesma do amassado do carro: a crista atravessada de 4 a 5 px, as duas águas), o esqueleto de reforço (o X e as bordas em primer escuro) à mostra do lado que levantou, as dobradiças atrás, o fecho na frente, o brilho na crista | 26 x 18 x 2 → 24 x 17, a crista 5 |
| PARA-CHOQUE → **FRENTE ARRANCADA** (tipo novo; o para-choque fica o de trás, com as lanternas) | o para-choque de 6 px de alto NA COR DO CARRO, a faixa preta de baixo com a entrada de ar, a grade e os DOIS FARÓIS (o material `farol`; um quebrado), as pontas dobradas; de costas 60% (a cara para cima), de cara no chão 40% (as costas pretas com os suportes) | 28 x 4 x 1 → 26 x 8 x 3 |
| MIUDEZAS | menos lascas e maiores (1 a 1,5 px, com o brilho), o retrovisor com a capa na cor do carro e o espelho, a calota cromada com os furos radiais | 16 x 16 → 12 x 12 |
| PNEUS EMPILHADOS | o vão escuro entre os pneus (o ombro redondo: a pilha "frisada"), a banda com sulcos, o pó em cima, um pneu escorregado; e o MESMO desenho no PNEUS das Ruínas e na PILHA_DE_PNEUS e no PNEU_SOLTO da decoração (seção 6) | igual |

Custo: as peças têm textura de 64 x 16 a 128 x 32 (0,02 a 0,08 MB cada, medido); dobrar o detalhe não pesa.

### 2.4 As peças novas ("priorizar textura e reduzir o tamanho do objeto")

| tipo novo | o desenho | tamanho (px; m) |
|---|---|---|
| PECA_MOTOR | o bloco de ferro (o material `motor` do GC), a tampa de válvulas pintada, a polia com a correia, o alternador, o coletor enferrujado; a mesma arte do MOTOR_NO_CAVALETE da decoração (GD:1035): é o mesmo motor | 9 x 7 x 6 (0,56 x 0,44 x 0,38) |
| PECA_RADIADOR | a colmeia (o material `radiador` do GC), as caixas laterais de plástico preto, a tampa, as mangueiras cortadas; dobrado em V no meio | 14 x 10 x 2 |
| PECA_ENGRENAGENS | 2 ou 3 engrenagens (⌀ 6, 4 e 3; os dentes desenhados na beira) e um eixo; o aço escuro de óleo, as pontas dos dentes claras | 7 x 6 x 2 |
| PECA_METADE_DIANTEIRA e PECA_METADE_TRASEIRA (o "carro cortado ao meio") | o sedã (GC:298) cortado na coluna do meio por uma função do lab: os cubos de um lado, os que cruzam aparados, a beira rasgada (chapa clara riscada e ferrugem), os bancos cortados, o assoalho, os fios; a cor, a ferrugem, o vidro e as rodas da ficha do carro de onde saiu | ~36 x 28 x 23 e ~32 x 28 x 23 |

Onde (proposta; o λ "a medir" no teste): a FRENTE ARRANCADA no lugar do para-choque da frente do batido (60% na pesada, JC:261-282); o RADIADOR
junto dela em 20% da frente "parede"; o MOTOR no chão da oficina, junto do carro do elevador ou do fosso (30% das oficinas); as ENGRENAGENS na
oficina (40%) e junto do caminhão sem rodas (o diferencial aberto, 15%); o CARRO PARTIDO no batido de frente da rodovia (FR:619-631), 2% (alvo
λ ≈ 0,15 por 10 km), a dianteira no lugar do carro e a traseira posta pelo `noChunk` de 3 a 8 blocos atrás (sem lugar, fica só a dianteira:
"a outra metade sumiu"); depois, nos jogados da queda na metrópole.

---

## 3. O que existe hoje e o que a variação tem de respeitar

- **Os acessórios são bits** (`extras`): o nome em ordem alfabética dá o bit (TJ:108); o acessório acima do teto entra sozinho em
  `extrasDoTeto` (TJ:125-126) e some no capotado (FR:646-648). A chance da ficha é sorteada no `Pinturas.de`, um `nextDouble()` por acessório
  na ordem dos bits, **mesmo com a chance 0** (PI:193-198), num sorteio só da pintura (`qp`, FR:461) que não é usado depois. Logo: o acessório
  novo com o nome DEPOIS dos de hoje e a chance 0 na ficha não muda nenhum sorteio. Antes deles troca os dados: na PICAPE_DUPLA ("capota",
  "santo_antonio") os nomes novos começam por `teto_`/`traseira_`; na MOTO ("bau", "carenagem"), `entrega`. HATCH, SEDA, PICAPE e VAN não
  têm acessório nenhum (TC:44-51).
- **Quem liga a variação** é um sorteio próprio, como as "grades" do ônibus de presos e o "braco_parada" (a chance 0 na ficha: PI:179, 422).
- **A textura**: a última linha com tinta (conta minha nos PNG): hatch 270 de 512, sedã 276, picape 331, van 391, picape dupla 334; moto 42
  de 64; ônibus 498 de 512 (sem espaço: nada no ônibus); caminhão baú 380. O acessório cabe sem crescer o PNG, então **a memória da placa
  não muda**. Evitar a pintura 2 nos carros: com o PNG dela, TODO carro do tipo desenha uma passada a mais (CR:203-212); as cores das
  variações saem fixas, em 2 variantes de grupo.
- **As impressões digitais**: MT:78-123 (nomes, categorias e ordens dos tipos; 5.000 sorteios da Mistura e do NoPoste por lugar; 20
  `Pinturas.de` por tipo da rua e lugar: o número de MT:75); RAT:33 (a Frota, as peças e os pneus de 252 rodovias do mundo 11); FSQ:28 e 33
  (a Frota das ruas de uma metrópole). Um decorador DEPOIS do `Frota.daEstrada` não toca nenhum dos três: eles viram a prova.
- **A Mistura lê pelo ordinal** (MI:45-49) e o TT:121-148 proíbe tipo da rua depois dos 15 primeiros: um tipo novo da rua no fim do enum dá
  ArrayIndexOutOfBounds. O caminhão de lixo vai como MAQUINA (o precedente: a ESCADA_DE_EMBARQUE, D09:567-570).
- **O teste das faces que piscam** (TT:586-595) só olha os tipos fora da rua (`novos()`, TT:110-117): os acessórios novos dos carros da
  rua ficam sem a conferência ([[../../../aprendizados/duas-faces-no-mesmo-plano-piscam]]); estender o teste aos grupos novos.
- **Os sais já têm donos repetidos** (o erro da "Lona", com números): 0xCA77_0020L (Quedas e NoBloqueio), 0x0021L (Quedas e NoPresidio),
  0x0022L (NasPistasDeTerra, NaFrente, NoPresidio) e 0x0030L (NaRotatoria e NaOficina). Misturados com sementes diferentes, não quebra; mas o
  plano tem de reservar. Livres: de 0x0031 a 0x0A54.
- **A semente**: o decorador trabalha com o `Carro` (o record), nunca com a semente num `double[]`
  ([[../../../aprendizados/a-semente-no-double-perde-os-bits]]).

---

## 4. As variações raras (item 6)

### 4.1 A conta da raridade

λ = p × N (N: os elegíveis por 10 km); a chance de ver a mesma variação duas vezes em 10 km é 1 − e^(−λ)(1 + λ): **9% com λ = 0,5; 4% com
0,3**. Os elegíveis por 10 km (conta minha): **rodovia**, 83 veículos (1.125 em 135 km, D09:910-921), pelos tipos de D09:911-912: hatch,
sedã, van e picape dupla 47; picape 8,2; motos 4,3; caminhões aberto e baú 14; 34% em engarrafamento. **Rua de metrópole**, 153 veículos
(368 em 24 km, D09:913) mais ~50 na calçada (D09:189-192), pela Mistura da RUA_METROPOLE (MI): hatch, sedã, van e dupla ~103; picape ~9;
motos ~54 (21 na rua, 33 na calçada).

### 4.2 Cada variação

A = acessório no modelo do veículo (bits, chance 0 na ficha, ligado pelo decorador). B = posto ao lado (o tipo de hoje ou um bloco), pelo
`JuntoDosCarros.noChunk` (o chão de um topo só, as células livres, um chunk só) ou pelo passo dos miúdos (EST:243-259).

| variação | forma | tipos | sub-variantes | p (proposta) | λ rodovia | λ rua |
|---|---|---|---|---|---|---|
| **bagagem no teto** (rack com ganchos) | A: `teto_bagageiro` (os trilhos e as travessas, aço preto), `teto_malas_a`, `teto_malas_b`, `teto_lona` (o volume com a lona) e as cintas de elástico com os ganchos, numa cor viva, presas no bagageiro | HATCH, SEDA, VAN, PICAPE_DUPLA | 7 combinações (como as malas da carreta, D09:592-595) | 0,4%; 1,5% no engarrafamento (o êxodo) | ~0,37 | ~0,41 |
| **bicicleta no carro** | A: `teto_bicicleta` (o suporte e a bicicleta de pé ao comprido) ou `traseira_engate` + `traseira_bicicleta` (a bicicleta atravessada nos braços atrás) | HATCH, SEDA, PICAPE_DUPLA; a VAN só no engate | 2 lugares × 2 cores fixas (`_b`) | 0,25%; 0,8% no engarrafamento | ~0,21 | ~0,26 |
| **moto na caçamba** | A: `cacamba_moto` (de pé, com as cintas) e `cacamba_moto_tombada`; a tampa ABERTA (a moto de 30 px não cabe nos 27 da caçamba, GC:336-337: a roda de trás fica na tampa baixada) | PICAPE | de pé 60%, tombada 40%; 2 cores | 4% | ~0,33 | ~0,37 |
| **baú de entrega** | A: `entrega` (o cubo de 8 px na cor 2 de hoje, `BAU_DA_MOTO` PI:61; a faixa refletiva cinza; o bagageiro) | MOTO | a cor 2 (6 cores) | 0,8% | ~0,03 | ~0,43 |
| **carga espalhada** | B: as MALAS (o BlocoMiudo de hoje: deitada, de pé, aberta com a roupa e o pano; 4 cores; BC:31), os TAMBORES e os PALLETS (das Ruínas) e a "mancha" para a decoração (seção 6) | o carro da bagagem (35% dele com mala caída; o virado, toda); o porta-malas aberto (8% dos 4%: FR:497-498); o caminhão aberto e o baú virados com carga | 1 a 5 malas, 40% abertas | — | ~0,45 | ~0,5 |
| **o que caiu** | B: a MOTO e a BICICLETA deitadas (os tipos de hoje, com a cor e a ferrugem deles), do dono virado | os de cima | — | (dentro das de cima) | — | — |
| **carro partido** | B (seção 2.4) | batido de frente na rodovia | — | 2% dos batidos | ~0,15 | — |

**Total:** ~1,5 cena rara por 10 km de rodovia e ~2,5 por 10 km de rua (com o caminhão de lixo, seção 5), cada uma de um tipo. Opcional na
mesma família da caçamba (a decidir): `cacamba_mudanca` (o colchão em pé, as caixas, as malas) e `cacamba_bicicleta`, 2% cada.

Texturas (conta minha, a medir no gerador): o bagageiro, as malas, a lona e as cintas ~40 linhas no 256 de largura; cada bicicleta embutida
~12 a 25 (a bicicleta usa 49 linhas de 64 de largura); a moto embutida ~26 por cor. Hatch 270 → ~360; sedã → ~370; van 391 → ~460 (sem a
bicicleta no teto); dupla 334 → ~425; picape 331 → ~420; moto 42 → ~55 de 64. Tudo cabe em 512.

### 4.3 A porta única: o decorador `Variacoes`

`Variacoes.aplicar(List<Carro>)` no fim do `EST.veiculosDoChunk` (EST:72-122, antes do filtro da queda), conta pura pela semente de cada carro
com o sal novo; devolve os carros com os bits ligados e, à parte, os caídos (para o `JuntoDosCarros.candidatos`) e a carga (para os miúdos).
As regras:
- o preso só no de rodas e na diagonal (|rolagem| < 75); virado ou de lado, a mesma variação vira o caído e o espalhado;
- uma variação por veículo; nunca na polícia, na ambulância, nos da oficina (`NO.foraDasOficinas`), do presídio e dos bloqueios;
- a moto com `entrega` perde o `bau` e fica com o banco fechado (o FR:465 só faz isso pelo `bau`); a picape com a moto, a tampa aberta; o
  hatch com a bicicleta no engate, o porta-malas fechado; o engate só se nenhum carro da lista fica a menos de 1 bloco atrás;
- o `Carro` não sabe se está na rodovia ou na rua: a chance usa o tipo e o engarrafamento (`Carro.fila`), não o lugar;
- quem lê a Frota direto também chama o decorador: o `IrNasPecas` do devilsden_dev (as fotos) e o teste novo;
- o custo é O(1) por carro: medir junto do `oCustoPorChunk` (o teto de 2 ms por chunk, D09:992-995).

**A prova (o `VariacoesTest`, novo):** as frequências por tipo (5.000 carros sorteados) e o λ por 10 km nas 252 rodovias do mundo 11 e numa
metrópole; a coerência das regras; e o RAT, o FSQ e o MT com os MESMOS números (se mudarem, a variação vazou para a Frota).

---

## 5. O caminhão de lixo (item 2, "esquecido até agora")

- **O tipo:** `CAMINHAO_DE_LIXO`, Categoria.MAQUINA (fora da Mistura: MI:45-49; e do TT:121-148), no fim do enum. Ajustes nos testes: o MT:83
  e o TT:135-148 o deixam de fora como fazem com as peças; o `JC.temPecas` (JC:138-143) passa a incluí-lo (sem isso, o sem rodas fica sem a
  roda grande ao lado). Medidas: o compactador de 15 m³ num caminhão toco, **136 x 40 x 52 px (8,5 x 2,5 x 3,25 m)**, 2 eixos (o de trás de
  rodas duplas).
- **O modelo** (`lab/veiculos/caminhao_de_lixo.py`, com a cabine do `_caminhao.cabine`): a caixa compactadora na cor 2, com as nervuras dos
  lados e o teto em dois degraus; atrás, a TAMPA traseira (o `porta_malas`, presa no alto: levanta) com a boca de carga escura, os estribos
  dos garis e as alças; acessórios `basculador` (os braços do contêiner), `espelhos`, `giroflex` (âmbar), `quebra_sol`, `sacos` (na boca).
  Amassa como os caminhões (a frente reta). Sem palavra e sem brasão: as cores e uma faixa.
- **A pintura** (`Pinturas.daColeta`): a cabine branca (70%) ou na cor da coleta; a caixa na COR DA COLETA DA CIDADE (pela semente dela,
  como o ônibus: branco, laranja, verde, amarelo, azul): os caminhões de uma cidade combinam, de cidade para cidade mudam.
- **A textura:** 512 x ~400 (o baú usa 380 linhas), ~8,4 MB na placa.
- **Onde** (`NaColeta`, conta pura, guardada pela semente da cidade): por cidade, λ = metros de rua / 20 km (a metrópole de raio 460 tem ~26
  km de ruas, conta minha de D09:913 e 924: 1,3; a vila de ~5 km: 0,25), no máximo 3; no meio-fio de uma rua com comércio (os lotes do
  `PrediosDoComercio`) ou junto de um ponto de coleta (a caçamba da frente do lixo), pelo jeito do NaFrente: o lugar que não encosta em
  nenhum carro da Frota da rua, andando 6 e 12 blocos; senão fica sem (a Frota não muda). As cenas: tampa fechada 50%; tampa levantada com
  os sacos caídos atrás 35% (a mancha LIXO para a decoração); batido ou virado 15%. **~0,5 por 10 km de rua de metrópole.**
- **`NoAterro`:** 1 a 3 no aterro (na rampa, na plataforma, um tombado), quando o aterro da frente do lixo existir.
- **Depende da frente do lixo:** se a caçamba for mobiliário das Ruínas (com a reserva, como o bicicletário), o Carros a lê; se for da
  decoração, não lê (a decoração lê o Carros, não o contrário: D14:39). Pedido: os pontos de coleta como uma conta pura das Ruínas.

---

## 6. A integração (item 7): de quem é cada bloco e quem põe o quê

**Sim, os mesmos objetos.** Hoje o mesmo objeto real tem desenhos diferentes, e é isso que o dono vê como "blocos pretos". O pneu, só na
oficina mecânica: o PNEUS das Ruínas (`PrediosDoComercio.java`:406 e 412; uma caixa de 12 x 15 x 12 px com a textura de pilha), a
PILHA_DE_PNEUS e o PNEU_SOLTO quadrado da decoração (INT:1284-1286, 1303) e a PECA_PNEUS_EMPILHADOS e a PECA_RODA_DE_CARRO redonda do Carros
(NO:255-282): cinco desenhos. No posto, a pilha do Carros encosta na pilha das Ruínas (JC:464-473).

**A regra:** um dono por bloco, o mod mais baixo que precisa pô-lo (Ruínas ← Carros ← Decoração; a decoração lê os dois, ninguém lê a
decoração: D14:39); e um desenho só por objeto real, mesmo com dois donos.

| objeto | bloco ou tipo (dono) | junto do veículo, quem põe | na rua e no prédio, quem põe |
|---|---|---|---|
| roda, pneu solto | PECA_RODA_DE_CARRO (Carros) | Carros | decoração, com o PNEU_SOLTO redesenhado redondo, com a mesma arte |
| pilha de pneus | três hoje (Ruínas, Carros, decoração) | Carros | Ruínas (pátio) e decoração (dentro): a mesma arte; um dono por lugar |
| porta, capô, frente, para-choque, motor, radiador, engrenagens, metades | PECA_* (Carros) | Carros | — (o motor no cavalete da decoração com a mesma arte) |
| mala: fechada, de pé, aberta com a roupa | MALA, `BlocoMiudo` (Carros, BC:31) | Carros (o passo dos miúdos) | a decoração pode usar (lê o Carros) |
| tambor, pallet | TAMBOR, PALLET (Ruínas) | Carros (a carga do caminhão) | Ruínas e decoração |
| caixa de papelão, saco, sacola, papel, jornal, garrafa, lata | `Mobilia` (decoração; a frente do lixo) | **decoração**, pela mancha que o Carros publica | decoração (`LixoNasRuas`) |
| caçamba, lixeira de casa | proposta: Ruínas (mobiliário com reserva) | — | Ruínas; o caminhão lê |

**A API:** `Carga.doVeiculo(Carro)` (conta pura): as malas, os tambores e os pallets (que o Estacionar põe no passo dos miúdos) e as
**manchas** {x, z, raio, tipo: BAGAGEM, MUDANCA, MERCADORIA, LIXO}, que o `Mobiliar` da decoração enche com os objetos dela, também no
asfalto (hoje só na calçada), fora das células dos veículos e das malas, pela mesma conta (sem depender da ordem dos ganchos, que o Fabric não
garante: D14:255-256). Assim a mala aberta ao lado do carro, a sacola e o papel da calçada e a folha da mesa são os mesmos objetos.

**Pedidos às outras frentes** (não são desta): o PNEU_SOLTO redondo e a PILHA_DE_PNEUS sem o tombado de pé (decoração); mais cor e menos saco
preto no lixo da calçada (hoje 42% dos montes são pretos); a caçamba nas Ruínas; e, à frente elétrica: o carro batido no poste (`NoPoste`) lê
o `PostesDeLuz` das Ruínas, então mexer nos postes das rodovias muda a Frota (o RAT avisa).

---

## 7. Perguntas ao dono (a trava de coerência)

1. **O baú de entrega já existe** em 25% das motos (o cubo na cor 2 no bagageiro: `moto.py:149-153`, TC:93; a prévia mostra o "estilo
   entregador"), e o pedido o quer raro. Proposta: o baú de hoje vira o BAULETO comum (menor e arredondado; o sorteio fica o mesmo) e o de
   entrega entra raro (0,8%). Ou fica como está?
2. **"O carro cortado ao meio" não existe no código** (busca em `mods/` e `docs/`). Pode ser o painel branco da van na foto "A van e a porta
   caída" (a câmera colada no teto) ou um carro cortado na divisa de chunks do save reaberto. Proposta: fazer as duas metades (2.4). Confirma?
3. **A roda de avião de pé** (35% dos destroços, o mesmo modelo da roda grande do caminhão): deitar como a do carro?
4. **A régua da raridade:** λ ≤ 0,5 por 10 km por variação está bom?

---

## 8. Arquivos, nomes reservados, tamanho e corte

**Arquivos que esta frente tocaria.**
- Carros, Java: TC (os tipos e os acessórios, gerados pelo TJ), JC (as peças novas, os caídos, a lista `TIPOS`, o `temPecas`), NO (o motor e
  as engrenagens; o javadoc da linha 31), EST (o decorador; a carga no passo dos miúdos; o `NaColeta`), PI (`daColeta`), CDA:1131-1133 (só
  se o dono deitar a roda de avião), `DevilsDenCarros.java` (o `esquecer` dos guardados); novos: `Variacoes.java`, `Carga.java`,
  `NaColeta.java`, `NoAterro.java`.
- Testes: MT:83 e TT:135-148 (os tipos novos de fora), TT:586-595 (os grupos novos dos carros da rua), `JuntoDosCarrosTest`, `CarrosTest`;
  novos `VariacoesTest` e `NaColetaTest`; o RAT, o FSQ e o MT rodam com os mesmos números.
- lab: GC (o hatch, o sedã, a picape e a van: os acessórios), `lab/veiculos/moto.py`, `picape_dupla.py`, `_peca_carro.py` e os seis
  `peca_*.py` dos carros (o redesenho); novos `peca_frente_de_carro.py`, `peca_motor.py`, `peca_radiador.py`, `peca_engrenagens.py`,
  `peca_metade_dianteira.py`, `peca_metade_traseira.py`, `caminhao_de_lixo.py` e `_carga_no_carro.py` (o bagageiro, as malas, as cintas, a
  bicicleta e a moto embutidas).
- dev: `IrNasPecas.java` (o decorador, as peças novas), um filtro de variação no `/dd pecas`; o roteiro `mods/dev/roteiros/variacao-veiculos.txt`
  num mundo NOVO.
- docs: D09, `13-os-avioes.md` (se a roda de avião mudar) e o registro dos pedidos em D14.

**Nomes reservados (esta frente é a dona).**
- Tipos: PECA_FRENTE_DE_CARRO, PECA_MOTOR, PECA_RADIADOR, PECA_ENGRENAGENS, PECA_METADE_DIANTEIRA, PECA_METADE_TRASEIRA (junto das peças dos
  carros, antes dos militares, na `JuntoDosCarros.TIPOS`); CAMINHAO_DE_LIXO (no fim do enum).
- Acessórios: `teto_bagageiro`, `teto_malas_a`, `teto_malas_b`, `teto_lona`, `teto_bicicleta`, `teto_bicicleta_b`, `traseira_engate`,
  `traseira_bicicleta`, `traseira_bicicleta_b` (HATCH, SEDA, VAN, PICAPE_DUPLA); `cacamba_moto`, `cacamba_moto_tombada`, `cacamba_cintas`
  (PICAPE); `entrega` (MOTO); `basculador`, `espelhos`, `giroflex`, `quebra_sol`, `sacos` (CAMINHAO_DE_LIXO).
- Classes: `Variacoes`, `Carga`, `NaColeta`, `NoAterro` (Carros). Sais: 0xCA77_0040L (Variacoes), 0x0041L (Carga), 0x0042L (NaColeta),
  0x0043L (NoAterro), 0x0044L (o carro partido), 0x0045L (as peças novas); 0x0046L e 0x0047L de reserva.
- Blocos: **nenhum novo** (a mala é o BlocoMiudo de hoje; o tambor e o pallet, das Ruínas). Nenhum arquivo da decoração nem das Ruínas: o que
  é delas vai como pedido.

**Tamanho.**

| parte | tamanho |
|---|---|
| a roda (a de avião, a pilha da decoração por pedido, o javadoc, a foto) | pequeno |
| as seis peças redesenhadas e a frente arrancada | médio |
| o motor, o radiador e as engrenagens | médio |
| o carro partido (as duas metades, o corte no lab, o lugar) | médio |
| as variações (o decorador, os acessórios de 6 tipos, os caídos, a carga, o teste) | grande |
| o caminhão de lixo (o tipo, a pintura, o `NaColeta`; o `NoAterro` espera o aterro) | médio |
| a integração (a API `Carga`; o lado da decoração é de outra frente) | pequeno |
| **total** | **grande** |

**O corte possível.** Fica: a roda de avião deitada, as seis peças redesenhadas com a frente arrancada, a bagagem no teto, o baú de entrega,
a moto na caçamba, a carga espalhada só com as malas e os tambores, o caminhão de lixo nas ruas. Sai para depois: o carro partido, as
engrenagens, a bicicleta no engate (fica a do teto), o `NoAterro` e as manchas da decoração.

**Riscos.** Mexer no modelo do hatch, do sedã, da picape, da van e da moto regera o PNG e o `.bbmodel` juntos (o empacotador pode mover as
caixas de UV: rodar o gerador inteiro; o jogo com um e não o outro troca a textura: D09:1204-1205). Os testes de tempo
(`QuedasNaMetropoleTest.oCusto`, `QuedaNaMetropoleTest.oCusto`, `AvioesBaseTest`) falham com a máquina carregada: rodá-los sozinhos. Se o
RAT, o FSQ ou o MT mudarem, a variação vazou para a Frota: parar e achar onde.

Vizinhos: [[../../01-capitulo-1-ambientacao]] · [[../../../arquitetura/09-os-carros]] · [[../../../arquitetura/14-a-decoracao]]   Origem:
[[nada-com-cara-de-padrao]] · [[props-junto-dos-veiculos]] · [[veiculos-do-dono]] · [[arte-texturas-e-modelos]] · [[sem-fogo-nem-lava]]
