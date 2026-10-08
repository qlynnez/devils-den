---
title: Os aviões — o mod Carros (M4A2a): a base (a seção, a montagem, o dono da célula, o desenho) e a fatia vertical (o jato_medio)
atualizado: 08/10/2026
cobre: mods/carros, as seções de avião (a Categoria.AVIAO do TipoDeCarro: as caixas explícitas, o raio, a escala, a variante da pintura 2; a Postura sem o assento; Pegada.celulasComRaios e raios), a família (FamiliaDeAviao, FamiliasDeAviao, FamiliaJatoMedio gerada), a montagem (Montagem: as partes, a pose do grupo, o dono de cada célula), PoseNosApoios, CaixaAlta, AmassadoDoAviao, PinturasDeAviao, FacesDoModelo, o Estacionar.Grupo e o colocar público, a CarroBlockEntity com o grupo, o ParteDoCarro com o dono, o client (CarroRenderer: a distância do avião, a guarda, a luz do grupo, as variantes; ModeloDoCarro: as faces nulas e os grupos que faltam; ModelosDosCarros: as variantes), a GuardaDoQuadro das Ruínas usada pelos aviões, os stubs da PlantaDoAeroporto (Acidente, acidentes, Onde.AVIACAO_GERAL), o lab (lab/veiculos/_aviao.py, lab/veiculos/aviao_jm_*.py, lab/amassados.py FORMAS_AVIAO, lab/tipos_java.py --familia, lab/previa_carros.py --montado), os testes AvioesBaseTest e VitrineDosAvioesTest, a vitrine /dd aviao (VitrineDosAvioes) e o roteiro m4a2a-fatia
---

# Os aviões (mod Carros, M4A2a)

## O que é

O M4A2 põe os aviões comerciais nos aeroportos ([[12-os-aeroportos]]): o pedido do dono, de 06/10/2026 ([[transportes-m4a1]] e
[[ajustes-antes-do-m4a2]]; o texto fiel em [[../design/01-capitulo-1-ambientacao]]), com a ferrugem, os amassados e a destruição
literal, sem nada com cara de padrão ([[nada-com-cara-de-padrao]]). O plano é o `docs/design/estudos/m4a2/plano.md` e a crítica
dele, o `docs/design/estudos/m4a2/critica.md` (onde os dois divergem, vale a crítica). O plano tem partes; **esta é a M4A2a**: a
BASE TÉCNICA (o que toda família usa) e a FATIA VERTICAL, uma família inteira, o jato_medio (o A320 de referência, sem marca nem
nome) nos 3 comprimentos. Ainda **não há avião nos aeroportos**: quem os põe lá é a parte e2; esta parte só deixa os pontos de
integração na planta do aeroporto e a vitrine do devilsden_dev para ver.

**Quase tudo é proposta do agente**, com os números medidos abaixo; o que o dono decide está em "O que o dono decide".

## Como funciona

### A seção de avião (Categoria.AVIAO)
O avião não é um veículo só: é um conjunto de **seções**, cada uma um `TipoDeCarro` da categoria `AVIAO` (o nariz, os tonéis, o
tonel da asa, a cauda, a deriva, o profundor, a asa de dentro, a de fora, o motor), um Carro com o bloco do meio, a ficha e os
pedaços, como os outros veículos. O que muda:
- **a origem é o meio da seção** (não o chão) e a pose é rígida em volta dela: a `Postura` não assenta a seção (o assento pela
  seção encostaria o avião pela ponta da asa);
- **a colisão são as caixas explícitas** da ficha (`TipoDeCarro.caixasDoAviao`; o perfil dos carros faria um bloco maciço), cada
  uma com 9 px (0,5625 m) ou mais em cada eixo (a crítica, 5: mais fina, a Pegada perde a célula em parte das colunas), as do
  acessório com o bit dele (o trem, a ponta curva); na fuselagem, nenhuma passa das pontas da seção;
- **todo canto de cubo e de caixa fica a no máximo 10 m da origem** (o `raio` da ficha): o `TipoDeCarro.ALCANCE` continua 11 e o
  `acharMestre` dos pedaços não muda;
- **as peças planas grandes** (as asas, o profundor, a deriva) têm o modelo em **meia escala** (`escala` 2: o `CarroRenderer`
  desenha x2; a textura cai a um quarto); as caixas e a planta ficam no tamanho de verdade;
- a **variante da pintura 2** vai nos bits 24 a 27 dos acessórios (`TipoDeCarro.variantePintura2`): o tipo tem os PNG
  `<tipo>_pintura2_<k>.png` (a faixa das janelas, a barriga, as caudas, a nacele) e cada avião escolhe um.

Os 31 tipos de antes não mudaram (o hash dos modelos e das texturas, sem as quebras de linha, é o mesmo: 761c82df…). As seções
vêm depois deles no enum, e os blocos de âncora das partes b, c, d e e2 ficam no fim (cada parte escreve só no dela: o plano, 8.2).

### A família e a montagem (FamiliaDeAviao, Montagem)
A `FamiliaDeAviao` diz, por comprimento (quantos tonéis), as seções e o meio de cada uma no **espaço do avião** (px: x para a
direita, y para cima com o chão em 0 no avião de rodas, a frente em -z, z 0 no meio do tonel da asa), os **apoios** (as rodas, o
radome, as barrigas, o fundo das naceles, as pontas das asas, o cone de cauda), a **porta 1E** (a da escada), o **meio** do avião e
a **planta** dos painéis de asa. A do jato_medio (`FamiliaJatoMedio`) é **gerada** pelo `python lab/tipos_java.py --familia
jato_medio`, de `lab/veiculos/_aviao.py`; as famílias ficam em `FamiliasDeAviao` (uma linha por família, no bloco de âncora da parte).

A `Montagem` faz o avião:
- `Montagem.partes`: a variante de cada tonel (a ou b, pela semente com o sal `SAL_FICHA`) e se ele vira 180 graus (`VIRADO`, 50%:
  a crítica, 12; as quatro caras saem 25% cada, e dois tonéis vizinhos iguais em ~25%), a **cinta** de cada junta (uma só, na
  seção da frente), o trem, a ponta curva e as carenagens do lado certo;
- `Montagem.carro`: a seção na pose do grupo, o meio em P + M·o (M a pose do grupo: Ry(180 - rumo)·Rx(inclinação)·Rz(-rolagem));
  a rolagem a mais da seção (o diedro, e o lado direito, que é o esquerdo girado 180 - diedro) só soma na rolagem; o tonel virado
  fica com o rumo + 180 e a inclinação e a rolagem com o sinal trocado. O meio fica em múltiplos de 1/4096 de bloco (`QUANTUM`):
  a ficha do bloco guarda o meio em float, e o Carro que o jogo refaz é exatamente o da montagem.
- **O espelho:** a asa direita é a esquerda girada 180 graus em volta do eixo do avião, e o que fica para cima nela é a face de
  BAIXO do modelo (a crítica, 11). Por isso a pele de baixo copia a arte da de cima (o `copia` do `_aviao.py`), as peças com as duas
  faces copiam a de cima na de baixo (`espelho_cb`), e o que não é simétrico vira dois acessórios, "_cima" e "_baixo" (a ponta curva,
  as carenagens dos trilhos do flap): a montagem liga o do lado. O **flap pendurado** do lado direito é a forma "avesso"
  (`AmassadoDoAviao.flapPendurado`): o da esquerda, girado, penderia para cima.

### O dono de cada célula (a crítica, 4)
Duas seções que se encostam numa coluna ganhariam, as duas, as mesmas células (a regra dos 3 em 16 raios da Pegada), e quebrar uma
apagaria um pedaço da outra. Cada célula do avião tem **um dono só**: o que tem mais raios na coluna; no empate, o da ordem menor
(a ordem da seção no avião). A mesma regra (`Montagem.ganha`) vale na geração (`Montagem.donos`) e no jogo: o `ParteDoCarro` acha o
bloco do meio do pedaço quebrado pela dona e o `desmontar` não apaga a célula que é de uma vizinha. O `Estacionar.colocar` público
recebe o `Estacionar.Grupo` (o meio do avião, a ordem e as células da seção) e só põe as dela; a `CarroBlockEntity` guarda o grupo
(a tag "grupo": o meio do avião relativo ao bloco e a ordem).

### A pose pelos 3 apoios (PoseNosApoios)
`PoseNosApoios.resolver` acha a inclinação e a rolagem que deixam o triângulo de 3 apoios paralelo ao chão debaixo deles e a altura
que encosta os três (umas voltas: a posição de cada apoio muda com o giro). Se outro apoio fica abaixo do chão, ele entra no lugar
de um dos três. Os **ausentes** (a perna quebrada, a metade de trás do avião partido) não entram no chão nem na troca: sem eles, o de
nariz no chão achava a roda do nariz dentro do chão e voltava para a pose de rodas (o AvioesBaseTest pegou). `resolverPontos` faz o
mesmo para um grupo rígido com 3 pontos dados (a metade do avião partido). As faixas: PARADO (a inclinação de -8 a 15, a rolagem
±12), CAPOTADO (a rolagem em volta de 180) e PILONADO (a inclinação de -90 a -40).

### O casco e a arte (lab/veiculos/_aviao.py)
- **O casco de placas giradas:** cada anel são 30 placas planas (a corda do círculo de raio 31,5 px, 2 px de espessura), cada uma
  girada no ângulo dela; a face de fora é a pintura ("casco") e a de dentro, um plano à parte com o interior (uma caixa de UV só
  para as iguais). O nariz e a cauda são cones de anéis subdivididos. O **tonel em degraus** (`AVIAO_JM_TONEL_DEGRAUS`, o casco de
  caixas em escada) é só a comparação do plano, 2.2: sai quando o dono escolher.
- **A arte por posição:** as janelas (o furo, a moldura e o vidro), as portas (a linha), o tom e a ferrugem (o ruído 3D, os
  escorridos abaixo das janelas), as máscaras das variantes da pintura 2 e a fuligem (só na camada 3 da ferrugem) saem da posição 3D
  de cada texel: a arte corre sem emenda de uma placa para a outra e de uma seção para a outra.
- **A face "nada"** sai com `"texture": null` no `.bbmodel`: o `ModeloDoCarro` monta só as faces desenhadas (o `Set<Direction>` do
  `addBox`, pelo `FacesDoModelo`: o X e o Y do modelo trocados, a "east" do gerador é o polígono WEST do Cube) e o empacotador só
  reserva a textura delas.
- **A cinta da junta** (a crítica, 13): uma tira por dentro da espessura das placas (de 30 a 31 px do eixo, a casca de 29,5 a 31,5):
  só aparece pela fresta de meio pixel de uma junta (com a pintura do casco), nunca por fora. A conta da profundidade: com o plano
  de perto de 0,05 bloco e a profundidade de 24 bits, a precisão a z metros é z² / (0,05 x 2^24) m, 0,03 m (meio px) a ~160 m; até
  aí a cinta nunca vence a placa de cima. De 160 a 256 m ela pode aparecer em pontos (a mesma cor do casco, sem a faixa nem a
  ferrugem): as fotos a 150 e a 250 m do roteiro medem.
- **A ponta curva** da asa (o acessório "ponta_curva", sem o nome de marca: a crítica, 22) e **as pinturas** (`PinturasDeAviao`: só
  cores e faixas, sem letra, número, matrícula, bandeira ou emblema; a companhia local, as nacionais, as internacionais e o
  arrendado; nenhum detalhe em todos os aviões, a crítica 18: a asa cinza em 80%, cada variante do casco e da deriva entre 5% e
  95%).

### Os amassados e a destruição (AmassadoDoAviao, FORMAS_AVIAO)
O mesmo Amassado de 3 bits por zona, com as formas pelo PAPEL da seção (`AmassadoDoAviao` e o `FORMAS_AVIAO` do
`lab/amassados.py`: o AvioesBaseTest lê a tabela do Python e trava as duas). As que preparam a destruição: a ruptura das pontas da
fuselagem (as placas encurtadas e dobradas, a caverna à mostra), a coroa queimada, a raiz rasgada, a ponta arrancada, o radome e o
cone de cauda arrancados. Cada forma tem um marcador (um cubo de tamanho zero) para o grupo dela existir mesmo quando ela tira tudo.

### O desenho (CarroRenderer)
- **A distância do avião:** a seção conta do meio do avião (o grupo da ficha), até 256 blocos (`DISTANCIA_DO_AVIAO`; os outros
  veículos, 128 do bloco): o avião aparece inteiro de uma vez.
- **A guarda do quadro** (a crítica, 17): só nos aviões, a seção cuja caixa (o bloco do meio ± o ALCANCE) está fora do quadro não
  é desenhada (a `GuardaDoQuadro` das Ruínas). A chave para medir sem ela: `-Ddevilsden.semGuardaNosAvioes=true`.
- **A luz do grupo:** só com `-Ddevilsden.luzDoGrupo=true`, a luz vem do meio do avião (para ver se o degrau de luz entre as seções
  incomoda; desligada, cada seção usa a do bloco dela).
- **De perto** (a menos de 48 m), as poltronas (o grupo "perto_poltronas") aparecem pelas janelas.
- O `ModeloDoCarro` tolera os grupos dos carros que faltam (as portas, as rodas) e as variantes da pintura 2 (o
  `ModelosDosCarros` conta os PNG).

### O aeroporto (os pontos de integração)
Nada de avião no aeroporto nesta parte. A `PlantaDoAeroporto` ganha o registro `Acidente` (o tipo, o primeiro toque, a direção, o
corredor, o fogo, o porte e a cratera), o `TipoDeAcidente`, o `acidentes()` vazio (quem planeja é a parte e1) e o `Onde.AVIACAO_GERAL`
no fim. O caminhão da escada continua o mesmo; a porta 1E do jato_medio fica a 3,4 m (54,4 px), a `NoAeroporto.ALTURA_DA_PLATAFORMA`,
e a lança é a `NoAeroporto.lancaPara` dela.

### A vitrine (VitrineDosAvioes; [[05-ferramentas-de-teste]])
`/dd aviao vitrine jato_medio` limpa um pátio de concreto a sudeste de quem chamou e põe 8 cenas: o curto sem a ponta curva, o
médio com o caminhão da escada na porta 1E (a porta aberta), o médio com o casco em degraus (a comparação), o longo, o de nariz no
chão, o partido em 2, o destroçado (as seções espalhadas) e o queimado. `/dd aviao ir N VISTA DIST ALT` leva a câmera. Cada seção
entra pelo `Estacionar.colocar` com o grupo, como entrará no aeroporto. O roteiro das fotos: `mods/dev/roteiros/m4a2a-fatia.txt`.

## Como acrescentar uma família (as partes b, c e d)

1. O gerador da família, como o `lab/veiculos/_aviao.py` (ou ele mesmo, com os números da família): as seções, os apoios, a porta,
   o meio e a planta; um `lab/veiculos/aviao_<sigla>_<papel>.py` por seção, com o `META` literal (o tipo, a categoria AVIAO, a família,
   o papel, a massa, as chances dos acessórios).
2. `python lab/gera_carros.py aviao_<sigla>_<papel> ...` escreve os modelos e as texturas; veja com `python lab/previa_carros.py
   --montado <familia>` (as seis vistas; `--casco`, `--toneis`, `--ponta`, `--ferrugem`, `--cor`).
3. `python lab/tipos_java.py aviao_<sigla>_...` imprime as fichas (cole no bloco de âncora da parte, no fim do enum do
   TipoDeCarro: nunca antes dos de outra parte) e `python lab/tipos_java.py --familia <familia>` escreve a classe da família
   (registre no bloco de âncora de `FamiliasDeAviao`).
4. Meça a textura (a soma dos PNG) contra o teto da parte (o plano, 7.1) antes de dar por pronta.
5. Rode o AvioesBaseTest (ele cobre toda seção de avião do enum) e o build; a vitrine aceita a família pelo id.

## Medido

### Na conta (AvioesBaseTest, 25 testes, 08/10/2026)
Cada teste confere os dados de verdade e, uma vez, um dado estragado de propósito (a prova de que ele sabe falhar).
- **As juntas da fuselagem:** 144 juntas (os 3 comprimentos, 4 sementes, 3 poses: a de inclinação -4 e rolagem 8, a reta e a
  torta), na conta do jogo (a rotação do ModelPart, S·R·S): o pior canto da casca a 0,0047 px do par (o teto, 0,01; o passo de
  1/4096 bloco é 0,0039 px).
- **O dono:** na pose reta do teste, o curto tem 905 células, 44 disputadas por duas seções; o médio 1.023 e 56; o longo 1.139 e
  76; cada uma com um dono só. Quebrar qualquer célula tira uma seção só, e só as células dela (sem o dono, a regra de antes,
  quebrar a junta tirava um pedaço da vizinha: a prova). A ficha do bloco refaz o meio exato (o passo de 1/4096).
- **O bloco do meio:** toda seção, nas poses geradas (12 rumos de rodas, o nariz no chão, de barriga nas naceles, o chão torto, e as
  seções soltas em 40 poses ao acaso), tem uma célula dela na coluna do meio; em 432 poses por tipo (24 rumos, 6 rolagens, 3
  inclinações), as células ficam no ALCANCE e a coluna do meio tem célula.
- **O espelho:** a planta da asa direita a menos de 0,01 px da esquerda espelhada; a ponta da asa de dentro na raiz da de fora; a
  raiz dentro da casca. A arte de cima e a de baixo das peças planas, igual pixel a pixel em todas as camadas.
- **As faces e as caixas das vizinhas:** nenhuma face pintada de duas seções vizinhas no mesmo plano (o teste achou a barra do bordo
  da asa de fora no plano da pele da asa de dentro: a barra passou a 1 px acima da pele), nenhuma caixa entrando na vizinha (achou a
  cauda de meio px dentro do tonel, o profundor dentro do cone da cauda e a asa de dentro dentro da nacele: corrigidos).
- **A pose pelos 3 apoios:** de rodas, reto na altura do chão; de nariz no chão, a barriga do nariz entra no lugar do radome e o
  nariz desce 7,8 graus (5,5 no longo); no chão torto, os três encostam (o vão abaixo de 0,01 bloco).

### Na conta (VitrineDosAvioesTest, 08/10/2026)
As 8 cenas cabem no quadro delas (60 x 72 blocos, até 30 de altura, nada mais de um bloco abaixo do chão), toda seção tem o bloco
do meio e o caminhão da escada não entra no avião. **A conta de um avião** (as partes, as seções e os donos): 2,0 a 2,5 ms (o curto
853 células, o médio 958, o longo 1.063), depois do aquecimento.

### Os números da fatia (08/10/2026)
- **Textura:** o jato_medio inteiro, 11,34 MB (RGBA, sem mipmap; o tonel em degraus, a comparação, mais 2,29 MB); o teto do plano
  para a parte, 12 MB. Por seção: o nariz e a cauda 1,84 MB, o tonel da asa 1,61, cada tonel 1,15, a deriva 1,18 (as 4 variantes),
  a asa de dentro 0,82, o motor 0,79, a asa de fora e o profundor 0,49. Os 31 de antes: 118,4 MB.
- **A extrapolação (o P1):** pela área da casca (o diâmetro x o comprimento das seções diferentes) e das peças planas, com a mesma
  técnica: o jato regional ~8 MB, o turbo-hélice ~6, o bimotor e o teco-teco ~2 a 3 cada (o piso de 512 de largura por PNG), o
  jato largo ~22 MB (acima dos 16 do plano: os cortes do 7.1 valem lá). A soma das 6 famílias, ~52 MB, mais os ~4 da e2: cabe nos
  60 MB que o plano pede ao dono.
- **Geometria** (a forma normal, sem o vidro trincado): o nariz 1.096 cubos e 1.098 faces, a cauda 1.461 e 1.465, o tonel 198, o
  tonel da asa 199, o motor 176, as peças planas 9 a 11; o médio montado, 3.580 cubos, 3.703 faces, 14.812 vértices por passada (o
  teto do plano: 35 mil), mais 1.840 das poltronas de perto; com as 4 passadas, 59.248.
- **O gerador:** as 11 seções em 45 s (o nariz e a cauda ~8 s cada).

## O que o dono decide
- **P1, o orçamento de textura:** medido 11,34 MB na fatia; a extrapolação acima.
- **O casco:** as placas giradas ou os degraus (a vitrine, a cena 1 e a 2, e as fotos do par); o que perder sai do código.
- As outras perguntas do plano (P2 a P5) são das partes seguintes.

## O que medir no jogo (nada foi medido no jogo nesta parte)
- O FPS e a seção "blockentities" do perfilador (F3), com e sem a guarda (`-Ddevilsden.semGuardaNosAvioes=true`), na vitrine e
  no engarrafamento da rodovia (a guarda é só dos aviões; os carros não mudam).
- O degrau de luz entre as seções (com e sem `-Ddevilsden.luzDoGrupo=true`).
- A junta a 150 e a 250 m (a cinta aparece pela placa?), de dia e no fim da tarde, e com o Iris (os shaders mudam o plano de perto
  e a profundidade: o risco maior).
- O caminhão da escada na porta (a plataforma na soleira) e a porta aberta.

## Onde quebra, e como se percebe
- **Uma fresta ou um degrau na junta de duas seções:** a seção da família não bate com o modelo (rode o `python lab/tipos_java.py
  --familia jato_medio`) ou o meio saiu do passo de 1/4096 (`Montagem.quantizar`); o `asJuntasDaFuselagemSeEncontramNaContaDoJogo`
  pega.
- **Quebrar uma seção apaga um pedaço da vizinha, ou o pedaço quebrado não acha o avião:** a regra do dono mudou de um lado só (o
  `Montagem.ganha` é o mesmo na geração e no `ParteDoCarro`) ou a ficha perdeu a ordem; o
  `cadaCelulaDoAviaoTemUmDonoSoEQuebrarUmaTiraUmaSecaoSo` pega.
- **Uma seção invisível com colisão:** a coluna do meio ficou toda de uma vizinha; o `todaSecaoDoAviaoGanhaOBlocoDoMeioEmTodaPoseGerada`
  e a mensagem da vitrine ("sem o bloco do meio") pegam.
- **A asa direita com a arte trocada, um flap pendurado para cima ou a ponta curva para baixo:** a arte de baixo não copia a de
  cima, a forma "avesso" não foi escolhida no lado direito, ou o acessório do lado errado; o `aArteDaPecaPlanaEAMesmaNasDuasFaces` e
  o `asFormasDoAviaoBatemComOModeloEComOPython` pegam o modelo, a montagem escolhe o lado.
- **Pontilhado (z-fighting) numa junta:** duas faces pintadas de seções vizinhas no mesmo plano; o
  `nenhumaFacePintadaDeSecoesVizinhasNoMesmoPlano` pega.
- **O avião some de longe de uma vez, ou aparece aos pedaços:** o grupo da ficha (o meio do avião) ou a guarda; desligue a guarda
  para ver se é ela.
- **A textura rosa e preta numa variante:** falta o `<tipo>_pintura2_<k>.png` daquela variante (o
  `asVariantesDaPintura2FicamNosBitsAltosEOsPngsExistem` confere as que a pintura usa).

## O que conferir antes de mexer
- **O modelo de uma seção e a ficha andam juntos:** mudou o `_aviao.py`, gere o tipo (`lab/gera_carros.py`), as fichas (`lab/tipos_java.py`)
  e a família (`--familia`), e rode o AvioesBaseTest.
- **A ordem do enum:** as seções novas entram só no bloco de âncora da parte; um tipo no meio dos de antes muda a Mistura e a ficha
  guardada (o TrensTest trava os 31 de antes).
- **A tabela das formas** mora em dois lugares (o `FORMAS_AVIAO` e o `AmassadoDoAviao`): o teste lê as duas.
- **Os sais:** o da ficha dos tonéis é `Montagem.SAL_FICHA` (0xCA77_0014); os 0xCA77_0013, 0015 e 0016 e os canais 1358 a 1365 das
  Ruínas ficam para as partes seguintes (o plano, 6.4).
- **A textura:** cada seção nova custa linhas; meça os PNG antes de dar por pronta (o plano, 7.1).

Vizinhos: [[00-mapa]] · [[09-os-carros]] · [[12-os-aeroportos]] · [[05-ferramentas-de-teste]]   Origem: [[transportes-m4a1]] · [[ajustes-antes-do-m4a2]] · [[nada-com-cara-de-padrao]] · [[arte-texturas-e-modelos]]
