---
title: Os aviões — o mod Carros (M4A2): a base (a seção, a montagem, o dono da célula, o desenho), a fatia vertical (o jato_medio), as outras cinco famílias, os aviões nos aeroportos e a integração; os aviões caídos fora dos aeroportos (M4A2f) e os teco-tecos das pistas de terra (M4A2g)
atualizado: 13/11/2026
cobre: mods/carros, as seções de avião (a Categoria.AVIAO do TipoDeCarro: as caixas explícitas, o raio, a escala, a variante da pintura 2; a Postura sem o assento; Pegada.celulasComRaios e raios), a família (FamiliaDeAviao, FamiliasDeAviao, FamiliaJatoMedio gerada), a montagem (Montagem: as partes, a pose do grupo, o dono de cada célula, o queSaem do desmontar), PoseNosApoios (as guardas, o centro de massa, o tombo), DesenhoDoModelo, CaixaAlta, AmassadoDoAviao, PinturasDeAviao, FacesDoModelo, o Estacionar.Grupo e o colocar público, a CarroBlockEntity com o grupo, o ParteDoCarro com o dono, o client (CarroRenderer: a distância do avião, a guarda, a luz do grupo, as variantes; ModeloDoCarro: as faces nulas e os grupos que faltam; ModelosDosCarros: as variantes), a GuardaDoQuadro das Ruínas usada pelos aviões, os stubs da PlantaDoAeroporto (Acidente, acidentes, Onde.AVIACAO_GERAL), o lab (lab/veiculos/_aviao.py, lab/veiculos/aviao_jm_*.py, lab/amassados.py FORMAS_AVIAO, lab/tipos_java.py --familia, lab/previa_carros.py --montado), os testes AvioesBaseTest e VitrineDosAvioesTest, a vitrine /dd aviao (VitrineDosAvioes) e os roteiros m4a2a-fatia e m4a2a-ferrugem; desde 08/10/2026, o DESGASTE refeito (o dono: "Mais fina e menos": lab/veiculos/_aviao.py, desgaste, GRAUS, RegraDoDesgaste; a camada 4, o <tipo>_ferrugem_4.png em meia resolução; PinturasDeAviao.DESTROCO, QUEIMADO, tinta, camada e queimada; o CarroRenderer tingindo as camadas 4 e 5), a fuligem do queimado com a regra dela (a revisão: a camada 5, o <tipo>_ferrugem_5.png em um quarto da resolução; lab/veiculos/_aviao.py, fuligem, plumas, camada_do_queimado, reduzir) e o tonel em degraus fora do código (o dono escolheu as placas); desde a integração do M4A2 (08/10/2026), as seis famílias juntas: os apoios das rodas de toda família (FamiliaDeAviao.RODAS, apoiosDeRodas, deBequilha) e o contrato da pose (PoseNosApoios), o D1 de cada família, o intermunicipal nas cenas (a pintura particular, as variações, o coerente), o capotado e as peças dos pequenos, a escada embutida nas cenas (Avioes.SAL_ESCADA), a caixa livre do escorregador e da escada (CenasDosAvioes.semCaixa, caixasDasPosicoes), as tentativas da taxiway (Avioes.tentativas), a memória dos testes do mod Carros (o @AfterAll das classes e o maxHeapSize do mods/carros/build.gradle), as leituras sem o CRLF e o roteiro m4a2-integracao; desde 09/10/2026, os aviões caídos fora dos aeroportos do M4A2f (Quedas, CenasDasQuedas, ChaoDasQuedas; o construtor sem a planta do ChaoDosAvioes e a Mesa de fora do aeroporto; o Quedas.perto no Estacionar; o QuedasTest; o IrNaQueda do devilsden_dev e o roteiro m4a2f-quedas) e os teco-tecos das pistas de terra do M4A2g (NasPistasDeTerra, ChaoDaPistaDeTerra; o NasPistasDeTerra.somar no Estacionar; o NasPistasDeTerraTest; o IrNaPista do devilsden_dev e o roteiro m4a2g-pistas); a integração das duas (09/10/2026: o sal das pistas, NasPistasDeTerra.SAL_PISTAS 0xCA77_0022, e o osSaisDosAvioesNaoSeRepetem; as câmeras novas, a queimada do aviao ir e o amarrado, o nariz_no_chao, o capotado e a vazia do pista ir; o roteiro m4a2-fg); a regra dos assentos das quedas (09/10/2026: o QuedasTest no chão de relevo, o RelevoDeMentira das Ruínas pelo testImplementation do carros/build.gradle; o roteiro m4a2-fg refeito); o teto do campo das quedas das Ruínas (09/10/2026: o QuedasTest também no relevo serrilhado, com as medidas do chão cru que o plano pede; o roteiro m4a2-fg no teste_m4u); as seções soltas deitadas e o contorno irregular do assento das Ruínas (09/10/2026, as fotos do jogo no teste_m4u: CenasDosAvioes.FormaDaSolta, forma, inclinacao, INCLINACAO_MAXIMA, ASA_INTEIRA e o giroDaSolta pela forma da seção; o asSecoesSoltasFicamDeitadas do QuedasTest); a revisão do mesmo dia (a deriva em T e a roliça com hastes, pelo desenho da seção: FormaDaSolta.EM_T e COM_HASTES, as constantes EM_T e COM_HASTES, desenhoDeitado, medidas e o giroDaSolta com o acabamento; no QuedasTest, a altura de lado contra a deitada, ALTURA_DE_LADO, FOLGA_DE_LADO, alturaDoDesenho, alturaDeitada, rolado e provaDeLado, e o PIOR_CHUNK_COM_O_PLANO de 950); a segunda revisão do mesmo dia (a seção solta acomodada: CenasDosAvioes.acomodada, centroDeMassa, ENCOSTA, TOMBOS, casca, maisPerto, area, apoiadaNoChao, APOIO_NO_CHAO, a secaoSolta com o acomodar e o solto sem ele, a metade de uma seção do partido sem apoio como seção solta, o vidro e a chave do desenho guardado, chave e o centro de massa guardado; Carro.comGiro; no QuedasTest, o apoio num chão plano, apoio, foraDoApoio, centroDeMassa, cascaDoApoio, foraDaCasca, pose, APOIO, FORA_DO_APOIO, provaDoApoio, estragada e foraNoChaoDeVerdade (desde a terceira revisão, apoioNoChao), a deriva em T tombada, e o PIOR_CHUNK_COM_O_PLANO de volta a 800); a terceira revisão do mesmo dia (a seção solta apoiada no chão de verdade: CenasDosAvioes.acomodadaNoChao, eixoDoTombo, primeiroToque, noChaoDoLugar, acomodadaDeitada, cabeSolta, rotacao e comRotacao, a secaoSolta com o tombo no degrau e os lugares do vão, as recusas secao_solta_no_degrau, secao_solta_no_vao e secao_solta_inclinada; no QuedasTest, o apoio no chão de verdade, apoioNoChao, area, soltasNoChao, assentada, pairado, a estragada posta no chão e provaDoDegrau)
---

# Os aviões (mod Carros, M4A2a)

## O que é

O M4A2 põe os aviões comerciais nos aeroportos ([[12-os-aeroportos]]): o pedido do dono, de 06/10/2026 ([[transportes-m4a1]] e
[[ajustes-antes-do-m4a2]]; o texto fiel em [[../design/01-capitulo-1-ambientacao]]), com a ferrugem, os amassados e a destruição
literal, sem nada com cara de padrão ([[nada-com-cara-de-padrao]]). O plano é o `docs/design/estudos/m4a2/plano.md` e a crítica
dele, o `docs/design/estudos/m4a2/critica.md` (onde os dois divergem, vale a crítica). O plano tem partes; **esta é a M4A2a**: a
BASE TÉCNICA (o que toda família usa) e a FATIA VERTICAL, uma família inteira, o jato_medio (o A320 de referência, sem marca nem
nome) nos 3 comprimentos. Ainda **não há avião nos aeroportos**: quem os põe lá é a parte e2; esta parte só deixa os pontos de
integração na planta do aeroporto e a vitrine do devilsden_dev para ver. As outras partes estão nas seções seguintes (o intermunicipal,
o nacional, o internacional e os aviões nos aeroportos, a e2), e a junção delas em "A integração do M4A2", no fim; os aviões caídos fora
dos aeroportos (a parte f) e os teco-tecos das pistas de terra (a parte g) têm seções próprias, juntadas em "A integração do M4A2f e g".

**Quase tudo é proposta do agente**, com os números medidos abaixo; o que o dono decide está em "O que o dono decide".

Desde o M4A4 (15/10/2026), o **avião de transporte militar** é a família do turbo-hélice regional (o curto e o longo) com a pintura
militar, sem tipo novo (`Militares.transporte`, em [[09-os-carros]], "Os veículos militares"); o helicóptero e o caça militares são
tipos de uma peça só com as caixas explícitas, mas não são seções de avião (a Categoria.MILITAR, a origem no chão).

Desde a frente 4C da decoração parte 3 (06/11/2026, o mod Carros), em volta dos aviões e do helicóptero: o HELICÓPTERO ganhou acessórios de
chance 0 que o lugar liga (`NaBase4C.trocado`: o AMARRADO, com o rotor tirado e as pás presas nas meias e nas cordas até as estacas e as
capas em metade; o DE RESGATE, com a cruz, as macas, o guincho e a porta aberta; o de cauda partida ESCORADO; o de porta aberta com os
bancos da tropa; a cabine ficou oca para o de dentro) e a PÁ DO ROTOR SOLTA (`PECA_PA_DO_ROTOR`) junto do que está sem rotor
([[16-as-bases-militares]], "A frente 4C nas bases"); o CAMINHÃO-TANQUE MILITAR para na linha de voo com a mangueira puxada até o caça; nos
aeroportos, os CALÇOS na roda do nariz dos aviões parados nas posições e o CCI perto do avião destruído ([[12-os-aeroportos]], "A carreta de
contêiner, o CCI, os calços e a caixa de isopor"). Nenhum desses mexe na seção de avião: a Montagem, a pose e o desmontar são os de antes.

⛑ 08/10/2026, o dono viu as primeiras fotos (`docs/design/fotos/m4a2a/`) e respondeu as duas perguntas
([[../design/01-capitulo-1-ambientacao]], "Os ajustes vistos pelo dono, e o pedido do M4A2"): a ferrugem saía em manchas laranja
grandes, a "pele de onça" dos carros, e ele escolheu "Mais fina e menos" (o DESGASTE refeito, abaixo); o casco fica o de placas
("Placas, mais lisas"), e o tonel em degraus saiu do código, do gerador, da vitrine e da prévia.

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
- **todo canto de cubo e de caixa fica a no máximo 10 m da origem** (o `raio` da ficha): o `TipoDeCarro.ALCANCE` continua 11, e o
  `acharMestre` dos pedaços procura até ele, como antes; do avião, ele escolhe a dona da célula pelos raios e pela ordem (não o
  primeiro bloco com ficha: "O dono de cada célula", abaixo);
- **as peças planas grandes** (as asas, o profundor, a deriva) têm o modelo em **meia escala** (`escala` 2: o `CarroRenderer`
  desenha x2; a textura cai a um quarto); as caixas e a planta ficam no tamanho de verdade;
- a **variante da pintura 2** vai nos bits 24 a 27 dos acessórios (`TipoDeCarro.variantePintura2`): o tipo tem os PNG
  `<tipo>_pintura2_<k>.png` (a faixa das janelas, a barriga, as caudas, a nacele) e cada avião escolhe um.

Os 31 tipos de antes não mudaram (o hash dos modelos e das texturas, sem as quebras de linha, é o mesmo: 761c82df…). ⛑ 08/10/2026,
o desgaste refeito: os 31, gerados de novo por este gerador numa pasta à parte, saem byte a byte iguais aos do mod (240 arquivos: os 31
`.bbmodel` sem o `\r`, os 209 PNG e a partícula; o hash, na ordem dos nomes, 010bf200…1925, antes e depois). Na revisão do
desgaste (a camada 5), de novo: os 31 gerados numa pasta à parte, os 241 arquivos (os 31 `.bbmodel` sem o `\r`, os 209 PNG e a
partícula) byte a byte iguais aos do mod, nenhum diferente (o hash na ordem das pastas e dos nomes, 852dc558…351e). As seções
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

O `desmontar` da seção quebrada (`ParteDoCarro`) pede à `Montagem.queSaem` as células que saem: as da seção menos as que uma vizinha
tem e ganha. Cada vizinha entra uma vez só (a Pegada dela com os raios, só nas colunas da seção), e só a que pode encostar (o meio
dela ± o `raio` da ficha toca as colunas da seção); a `Pegada.celulasComRaios` conta os raios na mesma varredura das células. ⛑
08/10/2026, a revisão do M4A2a: antes, o `deOutra` refazia a Pegada inteira de cada vizinha para cada célula da seção (de 1.500 a
2.200 Pegadas, de 46 a 143 ms por seção quebrada, na linha do servidor); agora, ~2,5 ms (o "Medido").

### A pose pelos 3 apoios (PoseNosApoios)
`PoseNosApoios.resolver` acha a inclinação e a rolagem que deixam o triângulo de 3 apoios paralelo ao chão debaixo deles e a altura
que encosta os três (umas voltas: a posição de cada apoio muda com o giro). Depois, até nada mudar (no máximo 12 vezes):
- **a troca:** se outro ponto entra no chão mais que `FOLGA` (0,02 bloco), o mais fundo entra no lugar de um dos três: a troca cujo
  triângulo segura o **centro de massa** (`centroDeMassa`: o meio das seções pesado pela massa da ficha; fica à frente do trem
  principal nos 3 comprimentos, e o meio do avião, entre a ponta do nariz e o fim da cauda, não: fica atrás dele no médio e no
  longo), depois a que fica na faixa, depois a que deixa o resto mais alto;
- **o tombo:** se nada entra, mas o centro de massa fica fora do triângulo, o grupo tomba sobre a aresta do lado dele até o próximo
  ponto encostar (o de menor razão entre a altura e a distância à aresta).

**As guardas** (`PoseNosApoios.guardas`; ⛑ 08/10/2026, a revisão do M4A2a): os pontos da família são poucos (a nacele entrava como
um ponto só, o fundo do meio dela), e o desenho entrava no chão (no de nariz no chão, a boca das naceles 0,31 m e as rodas do trem
quebrado 0,42 m). Agora quem põe o avião passa também os cantos das **caixas da colisão** de todas as seções do grupo, com os
acessórios do acabamento (o trem quebrado tem caixa, abaixo), e a troca usa esses cantos do mesmo jeito. As caixas seguem o
desenho a ~0,5 px (as das peças planas são mais grossas: o avião fica até 1,5 px acima, nunca abaixo). Com as guardas e o centro
de massa, de nariz no chão o avião desce 5,3 graus no curto e no médio (encosta no trem do nariz quebrado e nas rodas principais,
a boca das naceles rente ao chão) e 3,6 no longo; de barriga, o curto e o longo ficam quase retos sobre as naceles, e o médio
tomba para trás até a barriga de trás (o nariz 6,2 graus para cima: o centro de massa dele fica atrás das naceles); com a perna
esquerda quebrada, a asa esquerda desce 3,3 graus. Os **ausentes** (a perna quebrada, a metade de trás do avião partido) não entram
no chão nem na troca: sem eles, o de nariz no chão achava a roda do nariz dentro do chão e voltava para a pose de rodas.
`resolverPontos` faz o mesmo para um grupo rígido com 3 pontos dados e as guardas dele (a metade do avião partido). As faixas:
PARADO (a inclinação de -8 a 15, a rolagem ±12), CAPOTADO (a rolagem em volta de 180) e PILONADO (a inclinação de -90 a -40: as
famílias pequenas, o teco-teco capotado ou de nariz no chão; a faixa só escolhe entre duas trocas).

### O desenho do modelo (DesenhoDoModelo)
A leitura dos `.bbmodel` na conta do jogo (os grupos e os cubos, a rotação do ModelPart: S·R·S), o que o `CarroRenderer` desenha de
um Carro (a forma de cada zona, os acessórios pelos bits, as rodas e os aros, o vidro, as portas que faltam; os `perto_*` ficam de
fora) e os **pontos do desenho** no mundo: em cada face desenhada, os cantos do contorno convexo dos texels opacos da pintura ou
dos detalhes (a peça plana recortada pela planta, o fan redondo e o furo da janela não contam o que é transparente). Mais as caixas
da colisão no mundo (as caixas orientadas e o teste dos eixos separados). Conta pura, sem o cliente: lê os assets pelo carregador
de classes (no jogo, no mod dev e nos testes). Quem usa: a vitrine (a seção solta do destroçado apoiada no ponto mais baixo do
desenho), o AvioesBaseTest e o VitrineDosAvioesTest (nada do desenho no chão).

### O casco e a arte (lab/veiculos/_aviao.py)
- **O casco de placas giradas:** cada anel são 30 placas planas (a corda do círculo de raio 31,5 px, 2 px de espessura), cada uma
  girada no ângulo dela; a face de fora é a pintura ("casco") e a de dentro, um plano à parte com o interior (uma caixa de UV só
  para as iguais). O nariz e a cauda são cones de anéis subdivididos. ⛑ 08/10/2026: o dono escolheu as placas ("Placas, mais
  lisas"); o tonel em degraus (o `AVIAO_JM_TONEL_DEGRAUS`, o casco de caixas em escada do vagão tanque, a comparação do plano, 2.2)
  saiu do enum, do gerador (`tonel_degraus`, `vidros_degraus`, o `aviao_jm_tonel_degraus.py`), dos assets, da prévia (`--casco
  degraus`) e da vitrine (a cena 2).
- **A arte por posição:** as janelas (o furo, a moldura e o vidro), as portas (a linha), o tom, o desgaste (abaixo), as máscaras das
  variantes da pintura 2 e a fuligem (só na camada 3 da ferrugem) saem da posição 3D de cada texel: a arte corre sem emenda de uma
  placa para a outra e de uma seção para a outra.
- **A face "nada"** sai com `"texture": null` no `.bbmodel`: o `ModeloDoCarro` monta só as faces desenhadas (o `Set<Direction>` do
  `addBox`, pelo `FacesDoModelo`: o X e o Y do modelo trocados, a "east" do gerador é o polígono WEST do Cube) e o empacotador só
  reserva a textura delas.
- **A cinta da junta** (a crítica, 13): uma tira por dentro da espessura das placas (a casca vai de 29,5 a 31,5 px do eixo), a face
  de fora dela **1,5 px abaixo da pele** (30 px do eixo; a de dentro, que não se desenha, a 29): só aparece pela fresta de uma junta
  (até 0,004 px), nunca por fora, e de dentro da cabine a parede a esconde. A conta da profundidade: com o plano de perto de 0,05
  bloco e 24 bits, a precisão a z blocos é z² / (0,05 x 2^24): 0,02 m (0,31 px) a 128, 0,05 m (0,70 px) a 192 (o alcance padrão
  de 12 chunks) e 0,078 m (1,25 px) a 256 (o máximo do desenho). Com 1,5 px de fundo, a pele vence a cinta até ~280 blocos: ela
  nunca pisca por cima da pele. ⛑ 08/10/2026, a revisão do M4A2a: a face de fora ficava 0,5 px abaixo da pele, e de ~160 blocos em
  diante a cinta podia vencer a placa (e ela não tem a pintura 2: as placas dela dividem uma caixa de UV). O AvioesBaseTest confere
  a face de fora a 1,3 px ou mais abaixo da pele.
- **A ponta curva** da asa (o acessório "ponta_curva", sem o nome de marca: a crítica, 22) e **as pinturas** (`PinturasDeAviao`: só
  cores e faixas, sem letra, número, matrícula, bandeira ou emblema; a companhia local, as nacionais, as internacionais e o
  arrendado; nenhum detalhe em todos os aviões, a crítica 18: a asa cinza em 80%, cada variante do casco e da deriva entre 5% e
  95%).
- **A barriga suja** (a crítica, 18): o escuro da parte de baixo da fuselagem e da nacele não fica na pintura (a base, que todo avião
  desenha), e sim em pontos de sujeira nas camadas 2 e 3 da ferrugem (`BARRIGA_SUJA`, no `desgaste_do_parado`: até 22% e 40% dos
  texels de baixo, a cor (104, 98, 90)); sai nos aviões com a ferrugem 2 ou 3, 80% dos D0 e D1. ⛑ 08/10/2026, a revisão do M4A2a: o
  termo estava no tom da base, e a barriga escura saía em 100% dos aviões (e na metade de baixo da deriva).

### O desgaste: o parado, o destroço e o queimado (⛑ 08/10/2026, o dono: "Mais fina e menos")
A primeira foto do jato médio saiu com a ferrugem em manchas laranja grandes pela fuselagem e pelas asas (a regra das manchas dos
carros: o ruído 3D acima de um limiar; na camada 3, de 43 a 57% da textura laranja e a maior mancha ligada até 7.662 texels), a
"pele de onça" que o dono reprovou nos carros no M4a ([[../aprendizados/a-mancha-grande-vira-pele-de-onca]]). A escolha dele: "Mais
fina e menos": o avião parado fica com a pintura desbotada e suja, e a ferrugem em pontos pequenos; a pesada, só nos destroços.

**A REGRA, para toda família** (as partes b, c e d usam as mesmas funções do `lab/veiculos/_aviao.py`, seção "o desgaste"; proposta
do agente, os números no `GRAUS`):
- **O parado (D0 e D1; a ferrugem 1, 2 e 3: pouca, média e muita)** é a pintura DESBOTADA e SUJA. O desbote fica na pintura: o
  `tom_da_pintura` (o cinza que o jogo tinge: as manchas largas do ruído de 11 px e o sol, `SOL`, 0,07 a mais no que olha para cima;
  a cor já vem desbotada do `Pinturas.tom`). A sujeira e a ferrugem são PONTO, LINHA e ESCORRIDO nos lugares de onde vêm, por
  classe de face (`classe_do_desgaste`):
  - o **casco** (a fuselagem e a nacele): a sujeira na linha das **emendas** das chapas (em volta, a cada 32 px do z da seção; ao
    longo, no meio de uma placa a cada 5 da volta: a coroa, a quilha e as linhas de cima e de baixo das janelas), a ferrugem nos
    **rebites** delas; a ferrugem na **volta das janelas e das portas**; o **escorrido de sujeira** debaixo de cada janela (de cada
    lado, uma chance por janela) e o **escorrido de ferrugem** (a cabeça e o fio de 3 a 9 px, as fontes sorteadas pela seção); os
    **pontos** soltos; o **pó** no que olha para cima; a **barriga suja** (na 2 e na 3) e a **fuligem** atrás do motor (na 3);
  - a **pele** (as asas, o profundor, a deriva, as carenagens, a ponta curva): o alumínio com o **óxido** (o giz claro, de pouco
    contraste, em manchinhas pontilhadas de 2 a 8 px: o ruído de 3 px acima do limiar; a deriva pintada, menos), a ferrugem na
    **linha das dobradiças** (o flap, o aileron, os lemes: a 1,5 px da linha, no plano da peça) e poucos pontos;
  - o **aço** (a perna, o eixo e o toco do trem; o pilone): mais pontos de ferrugem, juntos em grupinhos, e o **óleo**;
  - a **lona** (o escorregador) não enferruja; o metal à mostra fora do trem (os bordos de ataque, as cavernas, o radar) só leva o
    destroço; as marcas dos amassados (os adesivos) levam pontos (`FERRUGEM_NA_MARCA`: 5, 12 e 25% da marca; o vinco dos carros
    virava uma linha laranja).
  Cada camada tem as marcas da de baixo (o mesmo acaso, a chance maior). O alumínio não cria mancha laranja: mesmo a "muita" é ponto e
  escorrido. O acaso e o ruído de cada texel saem da posição dele no espaço (`acaso3d`, `ruido3d`): o mesmo ponto dá o mesmo valor
  em todo pedaço da placa e na forma amassada.
- **O destroço (D2 e D3; a ferrugem 4, `PinturasDeAviao.DESTROCO`)**: a corrosão pesada em manchas (a regra de antes: o ruído 3D,
  mais embaixo e no que olha para cima, com os escorridos debaixo das janelas; o aço e o metal à mostra comem mais), numa **camada
  própria**, o `<tipo>_ferrugem_4.png` (`camada_do_destroco` e `meia_resolucao`): em **tons de cinza** (o L, de 0,3 a 1) e em **meia
  resolução** (a metade da largura e da altura: o `LayerDefinition` guarda o tamanho da textura do `.bbmodel`, e o u e o v vão de 0 a
  1 no `ModelPart.Polygon`, então cada texel cobre 2 x 2 da pintura: um quarto da memória, 0,43 MB na família). O texel da meia
  resolução só é opaco onde os 4 da pintura (ou dos detalhes) são visíveis e 2 ou mais têm a marca: nada aparece no furo da janela
  nem fora da planta da asa. O `CarroRenderer` a tinge com a ferrugem (`TINTA_DO_DESTROCO`, 0x9C5424: do laranja ao marrom).
- **O queimado (a ferrugem 5, `QUEIMADO`; ⛑ 08/10/2026, a revisão do desgaste)**: a FULIGEM com a **regra dela**, numa **camada
  própria**, o `<tipo>_ferrugem_5.png` (`fuligem`, `plumas`, `camada_do_queimado` e `reduzir`), por cima da pintura desbotada pelo
  calor (`PinturasDeAviao.queimada`: a cor e a cor 2 puxadas 75% para o pardo escuro 0x5C564E; a cor 2 viva apaga), que é o tom que
  domina. **O fogo sobe:** a fuligem fica na coroa (o quadrado da altura, em manchas largas), nas **plumas** que saem de cada janela
  (de cada lado) e de cada porta e contorno e sobem abrindo (de 10 a 26 px de altura, todas da seção inclinadas pelo mesmo vento, uma
  abertura em quatro sem a pluma), na volta das aberturas, na borda rasgada da ruptura e nas cavernas à mostra (a coroa queimada), no
  escape, na coroa e no pilone do motor, e na asa perto da raiz (a distância de verdade da fuselagem: a asa de fora começa onde a de
  dentro acaba) e no que olha para cima; mais nas seções perto do centro do fogo, o tonel da asa (`PESO_DA_FULIGEM`: a fuselagem, a
  asa de dentro e o motor 1; o nariz e a cauda 0,75; a asa de fora 0,6; o profundor e a deriva 0,5). **Nada de "baixo" e nenhum
  escorrido para baixo.** O L sai da densidade lisa (de 0,92, a fuligem rala da borda, a 0,34, a grossa), e o jogo tinge com a
  `TINTA_DO_QUEIMADO` (0x56524E: a borda clara fica perto da cor queimada, sem o degrau escuro da 0x3E3C3A de antes). Em **um quarto
  da resolução** (`FULIGEM_FATOR`: cada texel cobre 4 x 4 da pintura; 0,11 MB na família; em meia resolução, 0,43 MB, a família
  passaria do teto de 12 MB), opaco onde os 16 são visíveis e 12 têm a fuligem (com a metade, a fuligem de uma placa vazava até 2 px
  na vizinha do PNG, e as placas de baixo ficavam com 3 a 7% de fuligem; com os 16, a borda de cada placa abria uma fresta clara).
  Antes, o queimado foi a pintura na cor da fuligem com a ferrugem 3 (manchas laranja por cima do preto) e, no desgaste refeito, a
  camada 4 do destroço tingida de preto: as manchas iguais pela seção inteira, mais densas embaixo e com os escorridos que descem das
  janelas, uma camuflagem cinza na prévia (a revisão; [[../aprendizados/a-mancha-grande-vira-pele-de-onca]]).
- **Quem escolhe** (`PinturasDeAviao.ferrugem`): o D0 e o D1, pouca 20%, média 40%, muita 40%; o D2, muita 30% e destroço 70%; o
  D3, sempre o destroço; com o fogo, o queimado. O sorteio gasta o mesmo número de antes (o vidro e o resto que vêm depois não
  mudam). As tintas e o desbote do calor moram em dois lugares (o `_aviao.py`, para a prévia, e o `PinturasDeAviao`): o
  AvioesBaseTest lê o Python e confere. **Que camada o jogo desenha** (`PinturasDeAviao.camada`): a ficha de 1 a 3, o
  `<tipo>_ferrugem_<k>.png`; a 4, a camada do destroço; a 5, a do queimado. A que o tipo não tem cai na de baixo: o queimado sem a 5
  desenha a 4 tingida com a fuligem (sem laranja, mas com as manchas do destroço), e a 4 sem a camada 4 (ou a 5 sem nenhuma das
  duas) desenha a 3, a muita do parado.

A prévia dos cinco (o avião montado do `lab/previa_carros.py --montado jato_medio --ferrugem 1..5`, não a foto do jogo; o queimado
refeito na revisão, de 3/4 da frente e de 3/4 de trás): `docs/design/fotos/m4a2a/previa-m4a2a-desgaste.png`. **Antes de a parte
e2 usar o queimado** (o fogo das cenas), o dono vê a prévia ou as fotos do roteiro `m4a2a-ferrugem` (o queimado de perto, a 40 m e
de cima).

**A família nova** usa o `desgaste` como está (o `pos_pintura` chama em toda face) e, se a geometria for outra, põe a dela em
`m.desgaste = RegraDoDesgaste(raio=..., lado=..., cada_placa=..., passo_z=..., fontes_y=..., raio_da_nacele=...,
alcance_da_fuligem=...)` e a altura das janelas na `Arte.y_janela`; as classes saem do material e do papel (o `casco`, as peças
planas, o `aluminio` do trem, o `pilone`). Para a fuligem do queimado, cada peça plana diz onde fica a raiz dela (`m.s_da_raiz`,
px da raiz da asa: a asa de fora começa na quebra) e a deriva tem a `m.planta_deriva`; as plumas saem das `Arte.janelas`, das
`Arte.portas` e dos `Arte.contornos`, e o motor usa a `Arte.fuligem` (a lona não pega fuligem). Confira a prévia `--ferrugem 5`
da família nova.

### Os amassados e a destruição (AmassadoDoAviao, FORMAS_AVIAO)
O mesmo Amassado de 3 bits por zona, com as formas pelo PAPEL da seção (`AmassadoDoAviao` e o `FORMAS_AVIAO` do
`lab/amassados.py`: o AvioesBaseTest lê a tabela do Python e trava as duas). As que preparam a destruição: a ruptura das pontas da
fuselagem (as placas encurtadas e dobradas, a caverna à mostra), a coroa queimada, a raiz rasgada, a ponta arrancada, o radome e o
cone de cauda arrancados. Cada forma tem um marcador (um cubo de tamanho zero) para o grupo dela existir mesmo quando ela tira tudo.

**O trem quebrado** (⛑ 08/10/2026, a revisão do M4A2a): o do nariz (a perna deitada para trás e as rodas tortas debaixo do nariz)
e o principal (o toco e a perna dobrada 55 graus para trás, pendurada nele: a ponta a ~0,9 m do chão do D0, acima do fundo da
nacele) têm caixa da colisão (`caixa_do_grupo` do `_aviao.py`: os cantos do desenho, para fora; a do principal cortada 2 px abaixo
da caixa da asa). Antes, sem caixa, a pose não o via; e a perna principal ficava deitada no chão do D0: o avião que desce sobre a
nacele a enterrava, e a seção solta e girada a deixava no ar. O escorregador (o acessório que desce até o chão do D0) continua sem
caixa: serve só ao avião de rodas.

### O desenho (CarroRenderer)
- **A distância do avião:** a seção conta do meio do avião (o grupo da ficha), até 256 blocos (`DISTANCIA_DO_AVIAO`; os outros
  veículos, 128 do bloco). A distância de verdade é **min(256, 16 x os chunks de alcance)** (a crítica, 9): o bloco com a ficha só
  existe no cliente com o chunk carregado; com o alcance padrão de 12 chunks, ~192 blocos, e na borda do alcance o avião (4 a 5
  chunks) aparece seção por seção, à medida que os chunks carregam. Dentro do alcance, as seções do mesmo avião somem e aparecem
  juntas (contam todas do mesmo meio).
- **A guarda do quadro** (a crítica, 17): só nos aviões, a seção cuja caixa (o bloco do meio ± o ALCANCE) está fora do quadro não
  é desenhada (a `GuardaDoQuadro` das Ruínas). A chave para medir sem ela: `-Ddevilsden.semGuardaNosAvioes=true`.
- **A luz do grupo:** só com `-Ddevilsden.luzDoGrupo=true`, a luz vem do meio do avião (para ver se o degrau de luz entre as seções
  incomoda; desligada, cada seção usa a do bloco dela).
- **De perto** (a menos de 48 m), as poltronas (o grupo "perto_poltronas") aparecem pelas janelas.
- O `ModeloDoCarro` tolera os grupos dos carros que faltam (as portas, as rodas) e as variantes da pintura 2 (o
  `ModelosDosCarros` conta os PNG).
- **A ferrugem 4 e a 5** (o destroço e o queimado; ⛑ 08/10/2026): o `ModelosDosCarros` acha o `<tipo>_ferrugem_4.png` (o
  `ModeloDoCarro.destroco`) e o `<tipo>_ferrugem_5.png` (o `ModeloDoCarro.queimado`, desde a revisão; os dois null nos outros
  veículos), e o `CarroRenderer` desenha a quarta passada com a camada que a `PinturasDeAviao.camada` escolhe, tingida pela
  `PinturasDeAviao.tinta` da ferrugem da ficha; as fichas de 1 a 3 continuam com o `<tipo>_ferrugem_<k>.png`.

### O aeroporto (os pontos de integração)
Nada de avião no aeroporto nesta parte. A `PlantaDoAeroporto` ganha o registro `Acidente` (o tipo, o primeiro toque, a direção, o
corredor, o fogo, o porte e a cratera), o `TipoDeAcidente`, o `acidentes()` vazio (quem planeja é a parte e1: desde ela,
preenchido, na seção seguinte) e o `Onde.AVIACAO_GERAL`
no fim. O caminhão da escada continua o mesmo; a porta 1E do jato_medio fica a 3,4 m (54,4 px), a `NoAeroporto.ALTURA_DA_PLATAFORMA`,
e a lança é a `NoAeroporto.lancaPara` dela.

### A planta do aeroporto para os aviões (M4A2e1, 08/10/2026; mod Ruínas)
A parte e1 é só a planta (a `PlantaDoAeroporto`, no mod Ruínas; o mod Carros não mudou): ela diz onde ficam os aviões e prepara
o chão, e a parte e2 (no mod Carros) põe os aviões e os destroços lendo daqui. O detalhe, com as regras e as medidas, está em
[[12-os-aeroportos]] ("O acidente de avião e a aviação geral"); o que a e2 lê:
- **O acidente** (`acidentes()`, nenhum ou um por aeroporto: 30% dos regionais, 40% dos internacionais): o `Acidente` com o tipo
  (a saída pelo fim da pista 35%, a queda antes dela 25%, na pista 40%), o primeiro toque e a direção (no mundo), o comprimento do
  caminho (o **campo de destroços inteiro**, do primeiro toque ao fim: o t de 0 a 1 do estudo da destruição, 5.2), a meia largura
  do corredor (o avião inteiro cabe no caminho alargado dela, a ponta redonda incluída: 8 a 36 pelo porte), o centro e o raio do
  fogo (sem fogo, raio 0; o centro é, com fogo ou sem, o meio do **destroço principal: o tonel da asa vai nele**, e o nariz mais à
  frente; na saída, o fim do caminho; na queda e na pista, de 75 a 95% dele; no acidente na pista, na terra fora de todo
  pavimento, menos no caminho reto, raro, quando nenhum lado serve; uma definição só desde a revisão de 08/10/2026), o porte (o id da família: teco_teco, turboelice_regional, jato_regional, jato_medio ou
  jato_largo; hoje só o jato_medio existe no mod Carros: o que pôr nos outros portes, até as partes b, c e d, é da parte e2) e a
  cratera da fileira de onde o
  acidente na pista começa. O corredor (`noCorredor`) fica fora dos lotes, das ruas e da taxiway, e fora da cerca só além das
  pontas, a no máximo 60 dela (a crítica, 7: a queda com o toque mais longe fica para a parte f).
- **O fogo do acidente é da planta** (a crítica, 8): o chão queimado do acidente (o `concreto_queimado` no pavimento, o
  `chao_queimado` na terra) sai da `marca` e do ChaoDoAeroporto. **O mod Carros queima o chão das cenas dele** (o avião da
  posição, o de fora da pista, o esmagado no hangar, o fogo que ele sorteia): os mesmos dois blocos (`BlocosDoAeroporto`), no
  gancho dele, só nas colunas do chunk e só no chão que a conta conhece.
- **O chão dos destroços** (a crítica, 2 e 6): `chaoDoDestroco(x, z)` dá {o topo mais baixo, o mais alto} da coluna nas duas
  hipóteses de bioma (a planta não sabe o bioma: o buraco do asfalto e o monte da duna mudam com ele), com o miolo da cratera, o
  sulco (o fundo e a terra jogada), a laje e o pedaço arremessado da cratera; fora da cerca, só o núcleo do corredor (aplainado
  em H); null onde a conta não sabe. `firmeParaDestroco(x, z)`: os dois iguais e fora da linha da cerca. Os apoios e as peças
  vão só no firme, ou "meio enterrados" no mais alto.
- **A aviação geral** (`Onde.AVIACAO_GERAL`, no fim da lista): um lugar na frente de cada hangarzinho, com as 5 x 5 colunas em
  volta do meio no chão livre, o nariz para o hangarzinho ou para a taxiway; o tamanho (12) é só uma dica.
- **Onde para o nariz** do avião da posição (`paradaDoNariz`, a crítica, 21): a conta do `NoAeroporto.nariz` passou para a
  planta, e o mod Carros (o Avioes) nunca lê o NoAeroporto; a integração troca o `NoAeroporto.nariz` por ela.
- **Os lugares do caminho:** o lugar da pista, o da taxiway e o de fora da pista que encostam no corredor saem da lista.
- Os canais novos das Ruínas: 1358 a 1365 (`Aeroportos.CANAIS`); os sorteios de antes não mudam, só as luzes e a cerca do caminho
  (o AcidenteDoAeroportoTest compara com a mesma planta sem o acidente).

### A vitrine (VitrineDosAvioes; [[05-ferramentas-de-teste]])
`/dd aviao vitrine jato_medio` limpa um pátio de concreto a sudeste de quem chamou e põe 8 cenas: o curto sem a ponta curva com a
ferrugem pouca, o médio com o caminhão da escada na porta 1E (a porta aberta) com a média, o mesmo médio com a muita (⛑ 08/10/2026:
era o casco em degraus; a comparação dos graus é "ir 1 par"), o longo (a ferrugem do sorteio), o de nariz no chão, o partido em 2
(o destroço), o destroçado (as seções espalhadas; o destroço) e o queimado (a pintura desbotada pelo calor e a fuligem); a ferrugem
de cada cena está no `VitrineDosAvioes.FERRUGEM_DAS_CENAS`. As poses de nariz no chão, do partido e do queimado são as
dos 3 apoios com as guardas e o centro de massa. No destroçado, cada seção solta (sem o trem, nem o quebrado) fica apoiada no ponto
mais baixo do DESENHO dela (`DesenhoDoModelo`; `VitrineDosAvioes.ENTERRADA`, 0,02 bloco abaixo do chão), e a que encosta numa já
posta (a `CaixaAlta`, a menos de 0,4 bloco) ou sai do quadro sorteia o lugar de novo, cada vez mais longe (⛑ 08/10/2026, a revisão
do M4A2a: as seções se atravessavam, a deriva no profundor 0,93 m, e o trem quebrado da seção girada ficava no ar ou no chão).
`/dd aviao ir N VISTA DIST ALT` leva a câmera. Cada seção entra pelo `Estacionar.colocar` com o grupo, como entrará no aeroporto.
Os roteiros das fotos: `mods/dev/roteiros/m4a2a-fatia.txt` (a fatia, fotografada em 08/10/2026 com o desgaste de antes e a cena 2
em degraus; agora a cena 2 é a muita) e
`mods/dev/roteiros/m4a2a-ferrugem.txt` (o desgaste refeito: os três graus de perto e lado a lado, o destroço e o queimado).

## Os aviões nos aeroportos: as cenas e as peças soltas (M4A2e2, 08/10/2026)

Desde a parte e2 **há aviões nos aeroportos**. Quem põe é o mod Carros, numa conta pura por aeroporto (o `Avioes`, com as cenas
de cada grau no `CenasDosAvioes` e o chão no `ChaoDosAvioes`), lendo a planta da parte e1 (a seção anterior); o `Estacionar` põe
cada chunk. O plano é o `docs/design/estudos/m4a2/plano.md` (5, 6 e 8.3), com as correções da crítica (2, 4, 5, 6, 8, 14, 16 e 21).
**Os números e as regras desta parte são proposta do agente**; a palavra final é a foto no jogo e o dono.

### Como funciona
- **O plano do aeroporto** (`Avioes.doAeroporto`: calculado uma vez e guardado, "get, calcular fora, putIfAbsent"): as fases, nesta
  ordem, cada uma vendo o que as de antes puseram: as POSIÇÕES do pátio, o ACIDENTE da planta, a PISTA, a TAXIWAY, FORA DA PISTA,
  os HANGARES grandes (pelo desenho deles: o `Volume` do Rodovias) e a AVIAÇÃO GERAL. Os sais: 0xCA77_0013 (as cenas; cada lugar o
  dele, pela semente do aeroporto misturada), 0xCA77_0014 (a ficha e a pintura: o `Montagem.SAL_FICHA`), 0xCA77_0015 (os destroços)
  e 0xCA77_0016 (a aviação geral). Cada lugar sorteia tudo antes de conferir: a sequência não muda se algo não couber. Cada chunk
  pega do plano só o que tem célula nele (`Avioes.perto`): a ordem dos chunks não muda nada.
- **As chances** (as tabelas no começo do `Avioes`): a lotação das posições sorteada uma vez por aeroporto (20 a 85% no regional,
  30 a 95% no internacional); as famílias da posição pela classe (o internacional com o jato_largo em 45%); o comprimento (curto,
  médio, longo); a ponta curva; o grau de cada lugar (o D2 e o D3 vezes 1,5 menos o estado do aeroporto); o fogo; a taxiway em 40%
  (com um segundo na fila em 25%), a pista em 30%, fora dela em 20%, o hangar grande em 50%, a aviação geral em 55%.
- **A família que ainda não existe cai no jato_medio** (`Avioes.familia`; as partes b, c e d registram as outras e as cenas já
  pedem pelo id). As pequenas (o teco-teco e o bimotor) não caem: sem elas, a aviação geral e o grupo de teco-tecos do hangar
  regional ficam vazios (o jato não cabe ali). Os testes rodam para toda família registrada. ⛑ 08/10/2026, a integração: as seis
  famílias estão registradas, e o que cada uma pede nas cenas está em "A integração do M4A2" (abaixo).
- **Os graus** (`CenasDosAvioes`): D0 parado (de rodas, pelos 3 apoios com as guardas; na posição, a porta 1E aberta em 30%, a porta
  caída ao pé dela em 8% (a porta da família: a da soleira, `parteDaPorta`; ⛑ 09/10/2026, a revisão da integração), o caminhão-tanque
  na asa em 8%: debaixo dela onde cabe, senão ao lado da ponta); D1 avariado (o nariz no
  chão, uma perna quebrada, sentado na cauda de 5 a 15 graus ou o motor caído ao lado, e de 1 a 3 peças perto); D2 partido (a
  fuselagem partida numa junta, em 30% em duas, cada metade de barriga, girada e afastada; às vezes um motor ou a asa de fora soltos;
  de 2 a 6 peças e de 2 a 6 miúdos); D3 destroçado (o campo de destroços ao longo do caminho pelo t de cada papel, a cauda de pé em
  60%, de 12 a 30 peças e de 30 a 90 miúdos; o "atingido" em volta da cratera da fileira da pista). No HANGAR desabado (uma explosão
  no lote dele), o "esmagado": D1 ou D2, o teto da fuselagem afundado, a deriva partida e de 2 a 4 escombros do teto em cima e em
  volta (o jeito ganha o prefixo "esmagado_").
- **O acidente da planta:** o porte é o id da família (a que não existe cai no jato_medio); a saída pelo fim da pista, D1 ou D2; a
  queda antes dela, D3; na pista, D2 ou D3. **O fogo é o da planta** (o chão queimado também), e **o tonel da asa vai no centro dele**
  (o destroço principal: a crítica, 8).
- **Tudo encosta no chão pelo DESENHO** (o que o jogador vê: `DesenhoDoModelo`): o `ChaoDosAvioes` dá a altura de cada coluna (a de
  cima das duas hipóteses de bioma da planta: nada entra no chão em nenhuma; **no lote de um prédio, o piso dele**: o Construcao põe o
  piso e limpa o que fica acima, e a duna que passa pelo hangar não conta; ⛑ 08/10/2026, a revisão: o hangar pegava a altura do
  monte da duna, H + 2, em 37 dos 205 hangares sintéticos, e um avião sentado na cauda ficava com o cone a 1,05 bloco do piso) e o
  firme (as duas iguais, fora da linha da cerca e da mobília). A seção solta e cada peça ficam no ponto mais baixo do desenho de cada
  coluna (`CenasDosAvioes.peloDesenho`); o grupo
  rígido posto pelos apoios (o avião de rodas, a metade do partido, a cauda de pé) desce ou sobe até o desenho encostar
  (`CenasDosAvioes.descida`: a caixa da colisão é mais grossa que o desenho em alguns pontos; ⛑ 08/10/2026, o teste mediu o nariz
  deitado a 0,23 bloco do chão e o pneu murcho a 0,094 antes disso). Quem encosta fica no firme; debaixo da face de baixo, o vão até
  0,85 bloco. O avião de rodas que precisaria subir (o desenho abaixo dos apoios) não serve.
- **Um dono por célula e nada se encosta** (a crítica, 4 e 5): cada seção leva as células que são dela (`Montagem.donos`), a peça a
  `Pegada` inteira, ambas menos as que ficam dentro do chão (o bloco do chão fica: a coluna do meio precisa de uma célula de verdade
  para o bloco que desenha); nenhuma célula é de dois objetos; a caixa com a altura (`CaixaAlta`) fica a 0,3 bloco das outras e a 0,05
  da mobília alta e da **cerca** (o poste e o alambrado, até o alto deles: `ChaoDosAvioes.mobilia`; só o escombro deitado em cima do
  esmagado encosta nele). Nada em lote (menos o hangar do avião, e lá fora do desenho dele), na rua, no chão que a conta não sabe e,
  fora das posições, no pátio (o dos veículos do pátio).
- **Nenhuma LISTRA** (a crítica, 5; ⛑ 08/10/2026, a revisão): toda coluna que a colisão de um objeto corta (3 dos 16 raios, a regra da
  `Pegada`) tem uma célula dele ou, na seção, de alguma seção do grupo rígido dela (`Avioes.listra`). A peça fina na metade de cima de
  um bloco não dá célula, e o jogador atravessaria o desenho ali: nas poses de antes, 37 colunas em 503 grupos (a asa de fora, o
  profundor, a asa de dentro, até no D0 inteiro). A pose com listra é recusada, e o avião de rodas, a metade do partido e a cauda de pé
  deslizam um quarto de bloco (`CenasDosAvioes.DESLIZES`, `deslizarGrupo`); engrossar a colisão da asa e do profundor é da parte a
  (fica para a integração: o jato_medio não muda nesta parte). A família nova (as partes b, c e d) passa pela mesma regra: a seção
  dela com a colisão fina na beira perde poses, e o teste das famílias mostra se ela ainda cabe nos quatro graus.
- **O que não cabe tenta outra vez:** a posição tenta sem a ponta curva e depois o jato_medio; fora da posição, o avião anda ao longo
  do eixo do lugar (0, ±12, ±24 blocos); o do acidente, um pouco ao longo do caminho (0, ±4, ±8); o destroçado tenta o campo 3 vezes e
  a cauda de pé 6 lugares; o grupo que não acha a célula do meio ou tem listra desliza um quarto de bloco; o resto fica de fora, com o
  motivo na contagem.
- **As peças soltas** (os 8 tipos PECA, comuns a todas as famílias: o bloco de âncora da e2 no `TipoDeCarro`; o gerador em
  `lab/veiculos/peca_*.py` e o desgaste em `lab/veiculos/_peca.py`, o do avião: a ferrugem fina, a camada 4 do destroço e a 5 do
  queimado): a roda (18 x 9 x 18 px), a perna do trem do corredor único (47 x 23), o truque de 4 rodas do widebody (44 x 25), a
  fileira de 3 poltronas (24 x 12), o contêiner de porão (24 x 32), o painel do casco (40 x 44), a porta com o escorregador (30 x 14)
  e o escombro do teto do hangar (64 x 40). A colisão do escombro tem 9 px no mínimo (0,55 m: a crítica, 5; o desenho tem de 1,5 a 11);
  a porta, de 6 px, fica sempre deitada no chão de bloco inteiro (a célula sai em toda coluna: o teste confere). ⛑ 17/10/2026 (a
  atualização de variação, a frente 1V; o padrão da pergunta 3 do plano da variação: "deitada como a do carro; o trem de 4 rodas pode ficar
  de pé"; a ressalva do dono de 16/10/2026, a roda a 90 graus do chão): a RODA e a PERNA de um eixo, que ficavam de pé em 35% e em 25% das
  peças (`CenasDosAvioes.pedido`), DEITAM para o lado que o dado de antes dava (os mesmos dados: nada mais anda); o truque de 4 rodas fica.
  Mudaram de propósito o `AvioesDeAntesTest` (os aeroportos sintéticos e o mundo 11; as pistas de terra não, os teco-tecos não têm peças) e o
  `QuedasTest.HASH_DOS_PLANOS_DE_ANTES` (as 940 quedas do ermo pedem as peças ao mesmo `pedido`); a prova do limite
  (`AvioesDeAntesTest.aRodaDePeDaOsNumerosDeAntes`) liga a rolagem de antes (`CenasDosAvioes.rodaDePeDeAntes`) e reproduz os quatro números de
  antes ([[09-os-carros]], "A atualização de variação"). A câmera de perto da roda: `/dd pecas ir roda_de_aviao INDICE VISTA DIST ALT` (as
  rodas dos destroços das quedas do ermo a até 2.000 blocos de onde a câmera está: vá antes à queda com o `/dd aviao ir`).
- **Os blocos miúdos** (`BlocoMiudo`: a mala e a chapa retorcida, sem item, quebram à mão e à picareta; o gerador
  `lab/gera_destrocos.py`): 3 formas e 4 cores cada, na célula de cima do chão firme, depois de tudo.
- **O chão queimado das cenas com fogo** (a crítica, 8): o círculo de 5 a 25 blocos em volta do tonel da asa, com a beira irregular;
  o `Estacionar` troca o bloco de cima pelo concreto queimado (o pavimento) ou pelo chão queimado (a terra), os blocos do aeroporto,
  só no chão firme que a conta conhece, fora dos lotes, das ruas, da fuligem da planta e da **duna** (a coluna que a areia ou a
  cobertura cobre em qualquer das duas hipóteses de bioma: `PlantaDoAeroporto.cobertaPelaDuna`, um método novo e só de leitura na
  planta, a mesma conta do `chaoDoDestroco`; a regra da e1 é a duna por cima do queimado; ⛑ 08/10/2026, a revisão: 909 das 12.925
  colunas queimadas eram de duna, e o concreto queimado saía no meio da areia); o esmagado queima o piso do hangar.
- **O NoAeroporto lê os aviões** (a crítica, 21; os aviões nunca leem os veículos do pátio): só a fase das posições
  (`Avioes.dasPosicoes`: a mesma conta e os mesmos sorteios, as cores com o mundo 0). A escada na porta vai na **porta 1E de verdade**
  (a soleira e o lado de fora pela família; a plataforma a 0,1 do casco, erguida na altura da soleira), só na **porta fechada** (o
  `Avioes.Aviao.portaAberta`: a folha aberta gira ~0,8 m para fora e o escorregador desce até o chão, nenhum dos dois com caixa da
  colisão; ⛑ 08/10/2026, a revisão: 12 das 33 escadas na porta de 150 aeroportos sintéticos ficavam numa porta aberta, a plataforma
  dentro da folha), só onde a soleira cabe na faixa da plataforma (`NoAeroporto.lancaDaPorta`: de 2,51 a 3,79 m) e o avião não tem a
  escada embutida (`COM_ESCADA_EMBUTIDA`: o turbo-hélice e o jato regional); o widebody (a soleira de ~4,6 a 5,4 m), a porta aberta e
  a posição vazia ficam com a escada parada. Nenhum veículo encosta num avião nem fica numa célula dele. Onde o nariz para é a conta
  da planta (`paradaDoNariz`).
- **O hangar regional:** só os teco-tecos vêm em grupo (de 2 a 4); o bimotor, um (⛑ 08/10/2026, a revisão: o bimotor também viria em
  grupo assim que a parte b o registrasse).
- **Fora da pista**, o D2 e o D3 deitados pelos pontos de baixo. O "nariz enterrado na terra, de −4 a −6 graus" do plano (5) **não foi
  feito** (proposta do agente que mudou, 08/10/2026): o contrato desta parte é que nada entra no chão (o desenho encosta nele nas duas
  hipóteses de bioma), e o nariz enterrado pede uma exceção a ele; fica para a foto e o dono (abaixo).
- **A câmera e a contagem** (`IrNoAviao`, do devilsden_dev): `/dd aviao ir CENA INDICE VISTA DIST ALT` (CENA: posicao, hangar,
  aviacao_geral, taxiway, pista, fora, acidente, atingido, esmagado, fogo; VISTA pelo rumo do avião: lado, outro_lado, frente, tras,
  diagonal, diagonal_tras, cima) e `/dd aviao contar RAIO NOME` (saida/NOME/avioes_contagem.json: por aeroporto e no total, as cenas, os
  graus, os jeitos, as famílias, as seções, as peças, os miúdos, os fogos, os lugares que sortearam um avião, as recusas, o custo e o
  vão medido no mundo debaixo dos apoios, nos chunks carregados). O roteiro das fotos: `mods/dev/roteiros/m4a2e-cenas.txt` (o mundo
  novo teste_m4a2e).

### Medido (na conta, 08/10/2026; refeito na revisão, no build inteiro)
O `AvioesTest` (15 testes: 14 de conferência e o `exportar`, a prévia, que só roda com a variável dele) em 60 aeroportos sintéticos
(32 regionais e 28 internacionais, com e sem acidente, o mundo vazio de chão plano) e num mundo de teste (o do ComposicoesTest); o
`NoAeroportoTest` com os aviões. As conferências do contrato têm a prova de que sabem falhar (o `asProvas` e o fim do teste da cauda
de pé, da variedade, da ordem dos chunks e do chão do hangar); o teste das famílias usa as mesmas conferências, e o do custo e o das
chances medem contra um teto. ⛑ 08/10/2026, a revisão: antes, a frase dizia "cada um com a prova", e quatro não tinham (o fogo do
acidente, a cauda de pé, a ordem dos chunks e os 35%); a conta das listras, da cerca, do chão do hangar e da duna é do teste (não a
mesma do código).
- **Os aviões:** 239 nos 60: na posição 162, no hangar 19, na taxiway 16, fora da pista 17, na pista 15, no acidente 10; D0 126 (6
  com fogo), D1 65 (5), D2 32 (6), D3 16 (6). Por aeroporto: o regional 2,9 aviões, 47 blocos-mestre (as seções e as peças; 8 peças)
  e 11 miúdos; o internacional 5,3 aviões, 85 blocos-mestre (12 peças) e 12 miúdos (a crítica, 16, estimou ~60 e ~120 com todas as
  famílias; hoje é só o jato_medio, e a aviação geral está vazia). As peças: 162 rodas, 135 painéis, 97 poltronas, 87 portas, 49
  contêineres, 33 pernas, 27 escombros e 9 caminhões-tanque; 21 fogos, 11.989 colunas queimadas (571 por fogo) e 726 colunas de duna
  no raio dos fogos, sem queimar.
- **As chances** (a ±3σ: a crítica, 14): os lugares que sortearam um avião batem com a chance de cada lugar (as posições 170 contra
  179 ± 33; o acidente, todo). Couberam: a posição 162 de 170, a pista 15 de 15, fora dela 17 de 17, a taxiway 13 de 21 (era 14: a
  metade do partido de uma delas tem listra em todo giro e deslize), o acidente 10 de 12, o hangar 19 de 61 (o jato_medio no lugar
  das famílias menores não cabe no hangar: 450 recusas pelo desenho dele), a aviação geral 0 de 45 (sem as famílias pequenas). As
  recusas da revisão: 208 pela listra (cada deslize conta) e 71 pela mobília com a cerca. A conta do grau segue os pesos e o fator do
  estado (100 mil sorteios).
- **O contrato:** 3.902 objetos, um dono por célula, o bloco do meio em todos, nenhuma listra (as peças e as seções, pelo grupo
  rígido); nenhum par encostado, nada na mobília nem na cerca, em lote, na rua ou dentro do chão; o ponto mais baixo do desenho de cada
  grupo e de cada peça (1.080) de -0,020 a 0,000 bloco do chão (o de verdade: no lote, o piso), sempre no firme; os 582 apoios de rodas
  de -0,25 a +0,05 (o avião desce até o desenho encostar); o fogo só no chão firme, fora dos lotes, das ruas e da duna; o tonel da asa
  a até 12 blocos do centro do fogo do acidente. **O chão do hangar:** os 205 hangares (271.120 colunas) no piso + 1; a conta de antes
  erraria 1.261 colunas (37 hangares com a duna).
- **Toda família registrada pelos 4 graus** (hoje o jato_medio, nos 3 comprimentos: 12 cenas). **A cauda de pé:** 180 de 320
  destroçados (56,3%; a chance 60% ± 8,2). **A variedade:** 55 cenas (onde, grau, fogo, família, comprimento), a maior com 22,2% (a
  posição D0 do médio); **a pintura e o estado** (o esquema, o grau e o jeito) repetidos no mesmo aeroporto: 9 pares contra 15,3 ±
  12,0 esperados pelas chances (o plano, 8.3); nenhum avião igual a outro no mesmo aeroporto.
- **O mundo de teste:** 3 aeroportos, 25 aviões; os 798 chunks em volta pedidos numa ordem embaralhada dão os mesmos 160 objetos, 25
  miúdos e 1.339 colunas queimadas, chunk a chunk; a conta duas vezes dá o mesmo; as posições que o NoAeroporto lê são as do plano
  inteiro. **O pátio:** 24 aeroportos, 5 escadas na porta (4 erguidas, na soleira a menos de 0,001), nenhuma na porta aberta, nenhum
  veículo encostado nas 1.853 seções e peças de avião; nos 150 aeroportos sintéticos, 20 escadas na porta e nenhuma das 114 portas
  abertas das posições com escada (antes da revisão: 12 das 33).
- **O custo:** a conta inteira de um aeroporto, quente, 52,0 ms em média com o teste sozinho (a mediana 42, o pior 146); no build
  inteiro, com os testes dos outros mods rodando junto, 66,0 (a mediana 48,7, o pior 177); a revisão (a listra e os deslizes) somou
  ~10 ms. O teste reprova acima de 300 ms em média (o teto do plano, 7.3, é 150 ms; ⛑ 08/10/2026, era 1.500). ⛑
  08/10/2026: o desenho guardado tinha a pintura e o vidro na chave (~600 estados em 60 aeroportos, o guardado de 96 esvaziava e cada
  desenho custava ~10 ms: 193 ms por aeroporto); agora a chave é só o que muda a forma, até 1.024 desenhos em float.
- **A textura:** as 8 peças, 2,39 MB (a roda 0,17, a perna 0,26, o truque 0,26, as poltronas 0,09, o contêiner 0,44, o painel 0,70,
  a porta 0,13, o escombro 0,35); os blocos miúdos, 7 PNG de 16 x 16 (7 KB). O teto da parte, 4 MB.

### O que o dono decide
- **O queimado, ainda não visto pelo dono** (a trava de coerência; ⛑ 08/10/2026, a revisão): a parte a diz (o desgaste, acima, e o
  roteiro do capítulo 1) que o queimado é proposta do agente e que **o dono vê a prévia ou as fotos do `m4a2a-ferrugem` antes de a
  parte e2 usar o fogo**. Esta parte já liga o fogo nas cenas (21 fogos nos 60 aeroportos sintéticos: a pintura desbotada pelo calor e
  a camada 5 da fuligem nas seções e nas peças perto, e o chão queimado em volta). Fica para a integração levar isso ao dono **antes do
  merge**: se ele recusar o queimado, as cenas com fogo ficam sem ele (o `fogo` da ficha falso) até o queimado ser refeito (proposta
  do agente).
- **P1, o orçamento de textura:** a e2 mediu 2,39 MB (abaixo dos 4 do plano); o orçamento do dono continua pendente.
- **P2, o widebody de 60 m na posição de 48:** a posição tenta sem a ponta e depois o jato_medio (a vaga do lado fica vazia ou com um
  avião menor); o jato_largo ainda não existe (a parte d), e o teste vale para toda família registrada.
- **O nariz enterrado fora da pista** (o plano, 5) não foi feito: pede uma exceção à regra "nada entra no chão" (proposta que mudou).
- **A listra** (a coluna cortada pela colisão sem célula) recusa a pose: custa poucos aviões (na conta, 1 taxiway dos 60 aeroportos;
  a contagem das recusas `listra` no Medido). Engrossar a colisão da asa, do profundor e da ponta do nariz é da parte a, na integração.
- **As chances e as cenas** (as tabelas do `Avioes` e do `CenasDosAvioes`) são proposta do agente: a foto no jogo decide.
- **O caminhão-tanque** não passa debaixo da asa do corredor único (a caixa dele bate na asa): ele fica ao lado da ponta (proposta).
- **A rua não queima** e as peças não caem nela (a regra da e2: a rua é das Ruínas).

### O que medir no jogo (nada foi medido no jogo nesta parte)
- O roteiro `m4a2e-cenas`: cada cena de perto e de longe; as peças e os miúdos (o tamanho, a cor, a ferrugem); o chão queimado; o
  vão no mundo debaixo dos apoios (a contagem do fim, com os chunks carregados).
- O custo no jogo (a primeira vez que um chunk pede o aeroporto: a conta inteira mais a das posições do NoAeroporto) e o FPS com os
  destroços.

### Onde quebra, e como se percebe
- **Um avião ou uma peça flutuando, ou dentro do chão:** o desenho mudou e a guarda dele não (o `CenasDosAvioes.modelo` guarda o
  desenho pelo estado), ou a pose não passou pela descida; o `nadaFlutuaNemEntraNoChaoEOApoioFicaNoFirme` pega.
- **Uma seção invisível com colisão, ou um pedaço de dois aviões:** a célula do meio ficou dentro do chão ou de outro objeto; o
  `cadaCelulaTemUmDonoSoEOBlocoDoMeio` pega.
- **O caminhão da escada fora da porta, ou dentro da porta aberta:** a família mudou a porta (o `FamiliaDeAviao.porta`), a planta
  mudou a parada do nariz, ou o resumo do avião deixou de dizer a porta aberta (o `portaAberta` do `CenasDosAvioes.resumo`); o
  `aEscadaNaPortaEAFilaQueEngata` e o `osAeroportosSinteticos` do NoAeroportoTest pegam (a porta aberta conferida no modelo, na seção
  do nariz).
- **Um avião flutuando ou enterrado no hangar:** o chão do lote voltou a vir da planta (a duna); o `oChaoDoHangarEOPisoDele` pega (a
  conta de antes erraria 1.261 colunas).
- **Uma faixa do avião que o jogador atravessa (a listra):** uma seção nova mais fina que 9 px, ou uma pose nova sem a conferência do
  `Avioes.confere`; o `cadaCelulaTemUmDonoSoEOBlocoDoMeio` pega (em toda seção, pelo grupo rígido).
- **Um destroço dentro da cerca, ou concreto queimado no meio da duna:** a cerca saiu da mobília, ou o fogo deixou de perguntar a
  duna (`ChaoDosAvioes.naDuna`); o `nadaSeEncostaNemNaMobiliaNemNaCerca` e o teste do fogo pegam (as duas contas são do teste, não do
  código).
- **Um avião diferente noutra ordem de chunks:** alguém sorteou dentro de uma conferência (o que não cabe muda a sequência); o
  `aOrdemDosChunksNaoMudaNadaEAsPosicoesSaoAsDoNoAeroporto` pega.
- **A conta lenta:** o guardado dos desenhos esvaziando (a chave com o que não muda a forma); o `asContagensEOCusto` mede.
- **Os testes do mod Carros sem memória** (OutOfMemoryError no meio de outra classe): o plano guardado do `Avioes` segura a planta do
  aeroporto, e ela o mundo dela; quem calcula aviões nos testes chama o `Avioes.esquecer` no fim da classe (⛑ 08/10/2026: com as
  posições do NoAeroporto guardadas também e sem o esquecer, o build caiu sem memória depois do NoTrilhoTest; sem guardar as posições
  e com o esquecer no fim do AvioesTest e do NoAeroportoTest, as 14 classes de teste do mod passaram).

## Os aviões caídos fora dos aeroportos (M4A2f, 09/10/2026; Quedas, CenasDasQuedas, ChaoDasQuedas)

O pedido do dono do M4A2: as partes "espalhadas pelo ambiente"; em 08/10/2026, "Sim, dentro e fora" (a P3 do plano: os destroços na
linha de aproximação e as quedas raras no ermo, longe de tudo; o texto fiel em [[../design/01-capitulo-1-ambientacao]]). Onde caiu, o
tipo, o porte, o fogo e o chão são das Ruínas ([[12-os-aeroportos]], "As quedas de avião fora do aeroporto": a QuedasDoMundo, o nível 2, e
o ChaoDaQueda, no Estrada.place); esta parte põe o avião. ⚑ Proposta do agente; a palavra final é a foto no jogo e o dono.

### Como funciona
- **O plano de cada queda** (`Quedas.daQueda`: calculado uma vez e guardado, "get, calcular fora, putIfAbsent"): a família pelo porte
  da queda, o comprimento e a ponta pelo sal da cena, a ficha das cenas dos aeroportos (`CenasDosAvioes.ficha`: a pintura pela classe da
  queda, a do aeroporto na H1 e a do jato largo no ermo, e a cor da cidade do aeroporto, ou uma pela semente da queda; o desgaste do
  destroço; o queimado com o fogo da queda) e a cena do tipo, na mesa da queda (`Avioes.Mesa` com o chão dela):
  - a **queda inteira**: o destroçado (D3) ao longo do caminho, o tonel da asa no destroço principal, a cauda de pé em 60% (o
    `CenasDosAvioes.destrocado`, até 3 vezes);
  - a **barriga**: o partido (D2) no fim do sulco, em 2 ou 3 grupos de barriga, os pequenos capotados em metade (o
    `CenasDosAvioes.partido`, andando 0, ±4 e ±8 ao longo do caminho);
  - o **nariz cravado** (`CenasDasQuedas.cravado`): a seção do nariz (a cabine nos pequenos) rasgada atrás, inclinada na inclinação da
    queda (± 3 e ± 6), a frente dela de 0,4 a 3 blocos atrás da parede do buraco das Ruínas, e a ponta ao menos 1 bloco abaixo da
    superfície (senão ela ficou em cima do buraco); o resto do avião em seções soltas espalhadas atrás, ao longo do caminho, mais as
    peças (de 6 a 14) e os miúdos (de 15 a 40);
  - a **cauda de pé** (`CenasDasQuedas.caiuDoCeu`, "o que caiu do céu"): a cauda, a deriva e os profundores juntos, de pé no destroço
    principal (pelos 3 pontos de baixo, como a cauda de pé do destroçado); em cada craterinha, um pedaço sozinho (um motor, depois a asa
    de fora, um tonel); umas peças (de 2 a 5) e uns miúdos (de 6 a 20). O resto do avião não está na cena: caiu longe.
- **A saída** (⛑ 09/10/2026, a revisão do M4A2f): quando a cena do tipo não cabe, o chão das Ruínas já tem a marca (o ChaoDaQueda cavou
  o sulco, o buraco do nariz e as craterinhas e queimou o fogo), e sem nada ficaria a cicatriz vazia: um sulco de até 200 blocos com o
  fogo e sem avião no fim, ou um buraco sem nariz (a primeira versão deixava; no QuedasTest, 1 barriga de 105 quedas). O `Quedas` tenta
  então o **destroçado de saída** (a ficha D3, a mesma pintura; o `CenasDosAvioes.destrocado` ao longo do mesmo caminho, até 3 vezes; a
  queda inteira já o tentou) e, se nem ele cabe, **só as peças e os miúdos** ao longo do caminho (`CenasDasQuedas.soAsPecas`: as
  quantidades do nariz cravado). O jeito do avião diz qual foi ("destrocado_de_saida", "so_as_pecas": a contagem e a câmera); se nada
  coube, a recusa "queda_sem_saida".
- **O chão** (`ChaoDasQuedas`: a regra do chão de verdade do lugar, como o `ChaoDosAvioes` no aeroporto): o topo de cada coluna do
  núcleo é o da conta das Ruínas (o `topo` da queda: a superfície planejada e a marca), o mesmo que o ChaoDaQueda escreve; fora do
  núcleo, a coluna é proibida. Desde 09/10/2026 (a regra dos assentos das Ruínas, [[12-os-aeroportos]], "O chão"), a superfície segue o
  chão no caminho e só o **assento** do destroço principal é plano (o tonel da asa, o avião partido, o buraco do nariz, a cauda de pé;
  desde as fotos do jogo de 09/10/2026, com o **contorno irregular**: a beira e a largura da volta mudam com o ângulo, a beira de 1 a
  1,45 vezes o raio de antes, nunca menor, em lobos, alongada para trás na queda inteira, na barriga e no nariz, e com um lobo de lado
  no nariz e na cauda; desde a segunda revisão do mesmo dia, o perfil da volta: os degraus dela não paralelos à beira, a volta de 12 a
  ~27; [[12-os-aeroportos]], "O chão");
  desde a segunda medida do jogo (09/10/2026), o **campo** fica a até 3 do chão cru em cada coluna (o teto do campo das Ruínas: a conta
  mede o chão cru do gerador sob demanda, os cantos das células e as colunas que eles não certificam, e guarda na queda; o plano das
  cenas pede ~100 medidas por queda no relevo dos testes desde a junção das quantidades do dono com os retoques, 10/10/2026 (~105 com
  as quantidades e o assento redondo, ~128 com a chance do estudo), ~0,2 s no jogo, e até ~724 num jato largo, de uma vez, na primeira vez que
  um chunk pede a queda: esse chunk paga até ~744 com as dele, ~1,5 s, uma vez por queda (a revisão de 09/10/2026, o
  `oChunkQueMontaOPlanoPagaAsMedidasDele`; [[12-os-aeroportos]], "Onde quebra, e como se percebe"), e o resto do chão
  é o `ChaoDaQueda` que pede, chunk a chunk; nenhum chunk precisa existir, e a ordem deles não muda nada). As cenas daqui não mudaram: a seção solta acha o lugar plano dela em volta do ponto pedido (a busca de 10; desde a terceira revisão de 09/10/2026, apoiada no chão de verdade, e, sem lugar plano em volta, deitada sobre um degrau: "As seções soltas ficam deitadas"), e o grupo deitado (a
  metade do partido, a cauda de pé) tomba pelos 3 apoios na encosta (desde a segunda revisão de 09/10/2026, a metade de uma seção só
  que os 3 apoios deixam sem apoio pelo desenho vira a seção solta acomodada: "As seções soltas ficam deitadas"). Sem lote, rua, cerca, duna nem mobília (a queda fica longe de tudo). O mesmo contrato das cenas dos
  aeroportos: o desenho encosta no chão, um dono por célula, o bloco do meio, nenhuma listra, nada se encosta.
- **O fogo é o da queda:** a cena é a ACIDENTE, e o mod Carros não queima o chão dela (o chão queimado é das Ruínas, como o do acidente do
  aeroporto); as seções e as peças perto dele ficam queimadas.
- **As seções soltas ficam deitadas** (⛑ 09/10/2026, as fotos do jogo no teste_m4u; ⚑ proposta do agente): na queda inteira do
  teco-teco de 2 tonéis em (28.982, −22.227), uma seção comprida e fina ficou **de pé, ~11 blocos, como um poste**: era a ASA INTEIRA
  do teco-teco (o papel TONEL_ASA dos pequenos, as duas metades numa seção só), e o giro das seções soltas (`CenasDosAvioes.giroDaSolta`)
  ia pelo papel: "da fuselagem", ela rolava de lado em 30% das vezes, como um tubo. Agora o giro vai pela FORMA da seção
  (`CenasDosAvioes.FormaDaSolta`): a **roliça** (o nariz, a cabine, os tonéis, o tonel da asa dos jatos e do turbo-hélice, a cauda, o
  motor: deitada de rodas, de lado ou virada, a rolagem livre, o eixo quase na horizontal), a **plana** (a asa de dentro e a de fora, o
  profundor e a asa inteira dos pequenos, a seção do tonel da asa larga 2,5 vezes o comprimento ou mais: o teco-teco 6,3, o bimotor 5,1;
  deitada ou de costas) e a **deriva** (deitada de lado). ⛑ A revisão do mesmo dia, pelo DESENHO de cada seção solta (o que ela
  perdeu rasgada conta: `CenasDosAvioes.desenhoDeitado`), mais duas formas: a **deriva em T** (`EM_T`: a do turbo-hélice com o
  profundor, o desenho largo ao menos 0,8 vez a altura; deitada de lado, o profundor ficava DE PÉ, ~7,3 blocos, e a deriva em balanço no
  meio dele, a ~3,6 do chão: 23 de 23 assim), agora de cabeça para baixo, o T invertido (⊥) sobre o profundor, a deriva para cima (de
  3,7 a ~5,6 blocos: uma placa larga de base, não um poste); e a **roliça com hastes** (`COM_HASTES`: o desenho largo mais de 1,5 vez a
  altura; a cabine do teco-teco, com as hastes diagonais até 2,4 blocos do eixo, e a cauda do teco-teco e a do bimotor, com os
  profundores; de lado, ela ficava na ponta da haste ou do profundor de baixo, a fuselagem até ~1,8 bloco acima do chão e a outra ponta
  subindo, até 5,8 blocos), agora só de rodas (70%) ou virada (30%). As roliças lisas ficam até ~1,2 vez (o tonel da asa do
  turbo-hélice); o motor rola livre. O limite de cada uma deitada no chão (`CenasDosAvioes.INCLINACAO_MAXIMA`): a roliça e a roliça com
  hastes, o eixo até **20 graus** da horizontal; a plana, a deriva e a deriva em T, o plano até **20 graus** do chão (deitada, de
  costas, encostada no amassado ou na ponta do flape; a deriva em T, de cabeça para baixo); e, sem olhar a forma, **de lado nenhuma
  seção solta fica mais alta que 1,2 vez a altura dela deitada (o mesmo giro, rolado de volta a 90 graus) mais meio bloco** (o
  QuedasTest; o motor fica de fora); o giro fica em até ~15 (a inclinação de ±7, a rolagem de ±8 a ±15 e o diedro da seção). Ficam de
  fora, de pé ou inclinados de propósito: a **cauda de pé** (a cauda, a deriva e os profundores juntos, um grupo) e o **nariz cravado**
  (a inclinação da queda, de 20 a 41 graus, no buraco). O mesmo giro serve ao destroçado das cenas dos aeroportos (o acidente).
  ⛑ **A segunda revisão do mesmo dia: a seção solta ACOMODADA** (`CenasDosAvioes.acomodada`; ⚑ proposta do agente). Quem conferiu
  mediu, num chão plano, o centro de massa de cada seção solta contra o que encosta, e ainda havia seções equilibradas numa ponta:
  a cabine do teco-teco virada, com o ruído da rolagem, na PONTA DE UMA HASTE (o centro de massa 2,45 blocos fora do apoio); as caudas
  do teco-teco e do bimotor viradas EM PÉ SOBRE A DERIVA, e de rodas só na bequilha (31 de 31, mesmo na pose exata); a deriva em T de
  cabeça para baixo numa ponta do profundor; a asa inteira dos pequenos numa ponta, a outra ~1,5 no ar. Na pose exata (de rodas, 180) às
  vezes era estável: quem derrubava era o ruído. Agora o giro sorteado é só o COMEÇO da queda: a seção cai num chão plano e TOMBA até
  o centro de massa ficar em cima do polígono do que encosta (os pontos do desenho a até 0,01 do mais baixo: `ENCOSTA`), girando cada
  vez em volta da reta do chão pelo ponto do polígono mais perto do centro de massa, até o próximo ponto encostar (o tombo pelos 3
  apoios do grupo, `PoseNosApoios`, pela seção inteira; até `TOMBOS` vezes); o giro do fim volta ao rumo, à inclinação e à rolagem
  do Carro (`Carro.comGiro`), e a `secaoSolta` a põe no chão pelo ponto mais baixo do desenho, como antes. O **centro de massa**
  (`CenasDosAvioes.centroDeMassa`) é o meio de cada cubo desenhado pesado pelo volume, cada medida ao menos 1 px (o avião é uma casca de
  chapa; o que a seção perdeu rasgada não pesa: pelas caixas da colisão, a deriva em T sem o profundor ainda pesava o profundor e a
  acomodação a deixava de pé, ~3,7 blocos). Acomodadas, a cauda virada deita de lado sobre um profundor e a deriva, a cabine virada no
  teto e numa haste, a de rodas na bequilha e na beira da frente, a deriva em T nas duas metades do profundor (com o leme caído, ela
  tomba de frente ou de trás sobre a ponta da deriva, o plano do profundor a ~56 graus, e fica mais baixa que de cabeça para baixo: 3,4
  blocos contra 5,1), e a asa inteira deita no chão. A família de uma seção só (o capotado e o pilonado do `solto`) não é acomodada:
  a pose dela é de propósito. **A metade de uma seção só do partido** (o nariz, a cabine ou a cauda sozinhos), deitada pelos 3 apoios
  das caixas da colisão com o meio da seção por centro de massa, às vezes ficava sem apoio pelo desenho (a cabine do bimotor com o
  nariz no ar, só na ponta de trás, a 1,9 bloco); agora, se o desenho dela não fica apoiado no chão de verdade (`apoiadaNoChao`), ela vira
  a seção solta acomodada no mesmo lugar (a recusa "partido_metade_sem_apoio"). O DESENHO GUARDADO de cada estado tem o vidro de novo
  (`CenasDosAvioes.modelo`: debaixo da janela sem casca, a vidraça é o ponto mais baixo da coluna; um tonel do turbo-hélice quase virado
  na encosta entrava 0,38 no chão pela vidraça que a conta não via), e o centro de massa de cada estado fica guardado.
  ⛑ **A terceira revisão do mesmo dia: a seção solta APOIADA NO CHÃO DE VERDADE** (`CenasDosAvioes.acomodadaNoChao`; ⚑ proposta do
  agente). A acomodação era num chão plano, e a `secaoSolta` punha a seção no lugar pelo ponto mais baixo do desenho sem conferir o
  apoio ali: num DEGRAU, ela ficava encostada só na beira do de cima, o centro de massa sobre o de baixo e o resto no ar, de 0,35 a
  0,85 bloco (o `VAO_DA_PECA` deixava passar). Quem conferiu mediu, no QuedasTest, 59 de 2.057 soltas assim (2,9%), mas **em ~1 de cada
  6 quedas com soltas** (no relevo, 20 de 112; no serrilhado, 18 de 110), o centro de massa até 6,7 blocos fora do apoio: a asa
  inteira do teco-teco ~0,75 acima do terraço, encostada só no canto do degrau. O teste só imprimia, e este doc chamava isso de limite
  conhecido de 2,9% das soltas (a trava de coerência: por queda, não era pouco). Agora, posta no lugar, a seção que não fica apoiada no
  chão de verdade (`apoiadaNoChao`: o centro de massa em cima dos pontos do desenho a até 0,15 do chão debaixo de cada um) TOMBA NO
  CHÃO DO LUGAR: como a acomodada no plano, cada tombo gira a seção em volta da aresta do polígono do que encosta (os pontos do desenho
  a até 0,01 do chão da coluna deles) mais perto do centro de massa, a reta pelos dois pontos, inclinada quando eles ficam em degraus
  diferentes (`eixoDoTombo`), ou, na ponta, da reta horizontal por ela, até o primeiro ponto de fora encostar no chão da coluna dele
  (`primeiroToque`); o meio da seção anda com o giro (o pivô fica no lugar), e ela é posta de novo pelo desenho (o chão firme, o vão da
  face de baixo até 0,85). O tombo que passa da inclinação da forma (20 graus; a deriva em T com o leme caído, até a dela), que não para
  em `TOMBOS` ou que continua sem apoio é recusado, e a seção tenta o próximo lugar (`noChaoDoLugar`). E, SEM LUGAR PLANO em volta (a
  pose do plano não coube pelo vão em nenhum dos lugares tentados), ela tomba no chão de um desses lugares, na ordem em que foram
  tentados, sem sortear de novo (o chão deles já foi medido): deitada sobre o degrau, em vez de não ir. Deitadas sobre um degrau ficam
  ~10% das soltas (535 de 5.103, em 255 de 893 quedas com soltas, desde a junção com as quantidades do dono de 10/10/2026; na terceira
  revisão, com a chance do estudo, ~12%: 272 de 2.313, em 128 de 368); as outras continuam no lugar plano delas. A acomodada no plano que
  passa da inclinação da forma vai pela pose reta, sem inclinação e com a rolagem no múltiplo de 90 mais perto (`acomodadaDeitada`): a
  asa de fora do jato médio rasgada, com a ponta torta, tombava do giro de ±7 graus até ~48, apoiada na ponta e na beira, e com o tombo
  no chão do lugar ela passou a achar lugar (a deriva em T fica como tombou). A alternativa medida e recusada: tombar no chão do PRIMEIRO
  lugar (sem procurar o plano antes), ~31% das soltas deitadas sobre degraus, o chunk que monta o plano até 611 e o nariz cravado em 68
  de 76; mudava o jeito de quase toda cena no chão áspero.
- **Meio cobertos** (o estudo da destruição, 6.2: "o monte de areia em volta... posto pelo Estacionar, calculado na conta"): em volta de
  35% das seções soltas e das peças (`Quedas.MEIO_COBERTA`), nas colunas vizinhas da pegada delas, o MONTE (o chão do bioma, pelo
  `Estrada.chaoDoBioma`: a areia queimada no deserto, o cascalho, a lama seca, a terra grossa; ou o `CHAO_QUEIMADO` no chão queimado da
  queda) na célula de cima do chão, em 70% delas: só na célula livre, no núcleo, longe (0,05) de todo outro objeto. Nada entra no chão da
  conta; o monte cobre a beirada de baixo da peça.
- **No chunk** (o Estacionar, 3 linhas): o `Quedas.perto` junta as seções, as peças e os miúdos das quedas aos dos aeroportos (o mesmo
  laço), e os montes vão por último. A ordem dos chunks não muda nada.
- **Os sais** (o mod Carros): 0xCA77_0020 (a cena: a família, o comprimento, a ponta e a ficha) e 0xCA77_0021 (os montes), pela semente
  da queda; a pintura pelo `Montagem.SAL_FICHA`. De 0x0018 a 0x001F ficam livres (as outras partes do M4A2); o 0x0022 é o das pistas de
  terra (⛑ 09/10/2026, a integração: a parte g, em paralelo, também tinha pegado o 0x0020).
- **A câmera e a contagem** (`IrNaQueda`, do devilsden_dev): o "ir" das cenas queda (a H1), ermo (a H2), campo, barriga, cravado,
  cauda_de_pe, desde a integração queimada (a queda com fogo), desde a regra dos assentos jato (o jato regional, o médio e o largo) e,
  desde a revisão de 09/10/2026, jato_ermo (o jato do ermo, a H2) do `/dd aviao` (a até 8.000 blocos e, sem achar, 32.000), pelo rumo
  da queda; a câmera fica abaixo das nuvens (y 188), mas nunca a menos de 3 do alvo por causa delas (o chão do destroço em y 186 ou mais:
  ela fica acima das nuvens, e o chat diz). O `/dd aviao contar` diz também as quedas (a parte "quedas_fora_dos_aeroportos" do
  avioes_contagem.json: cada queda, o avião e o jeito dele, as seções, as peças, os miúdos, os montes, as recusas, os motivos dos
  lugares recusados, o "corte_aterro" de cada uma, desde a revisão pelos cantos das células de 4 do gerador, o piso e o teto de
  |planejado − cru| no chão da queda, desde o teto do campo de cada pedaço, o assento, a volta e o campo, e, nos chunks carregados, o "chao_no_mundo": as colunas do núcleo com o topo do mundo diferente do da
  conta, que só confere a escrita e não mede o corte; [[12-os-aeroportos]]). A câmera de um tipo acha a queda pelo tipo: na que caiu na
  saída, o chat diz o jeito ("destrocado_de_saida"). O roteiro das fotos: `mods/dev/roteiros/m4a2f-quedas.txt` (o mundo novo
  teste_m4a2f); o das quedas e das pistas de terra juntas, `mods/dev/roteiros/m4a2-fg.txt` (o mundo novo teste_m4v desde a junção das quantidades do dono com os retoques, 10/10/2026; era o
  teste_m4u desde o teto do campo das Ruínas; o A é o jato do
  ermo mais perto e o B a H1 mais perto dali: nunca a mesma queda).

### Medido (na conta, QuedasTest, 09/10/2026)
As 19 quedas do mundo de teste (o do ComposicoesTest, sal 11) e 86 de um mundo vazio (o ermo de 25 × 25 células), com as seis famílias.
Refeito na integração do M4A2f e g (09/10/2026: a queda foge da pista de terra): os mesmos números, nenhuma destas quedas mudou de lugar.

| o quê | medida |
|---|---|
| couberam na cena do tipo | 103 de 105 quedas: a queda inteira 55 de 55, a cauda 11 de 11, o nariz 20 de 21, a barriga 17 de 18 (13 partidas e 4 capotadas, os pequenos) |
| na saída | as 2 que sobraram, no destroçado de saída (1 barriga e 1 nariz): nenhuma cicatriz vazia (a primeira versão, com a grade de 32 das Ruínas, deixava 1 barriga de 105 sem nada) |
| a saída forçada (as duas saídas de até 6 quedas de cada tipo: 48 planos) | todos com algo posto e no contrato; o destroçado de saída coube em 23 de 24 (a cauda que não coube foi para só as peças), só as peças em todas |
| as famílias | o teco-teco 30, o turbo-hélice 19, o bimotor 19, o jato regional 14, o médio 13, o largo 10 |
| o que foi posto | 780 seções, 720 peças, 4.100 miúdos e 6.659 células de monte (63 por queda); 503 de 1.271 seções soltas e peças com um monte em volta (40%; a chance, 35%: a conta do teste pega também a vizinha encostada no monte de outra) |
| o contrato (1.500 seções e peças) | um dono por célula, o bloco do meio em todas, nenhuma listra, nenhuma célula fora do núcleo nem dentro do chão; nada encostado; o ponto mais baixo do desenho de cada grupo e peça a até 0,03 do chão da conta das Ruínas; nenhum monte numa célula ocupada nem encostado noutro objeto; nenhum chão queimado do mod Carros |
| o nariz e a cauda | 20 narizes cravados com a ponta ao menos 1 abaixo da superfície e a inclinação da queda (± 6); 11 caudas de pé com a deriva ao menos 3 acima do chão |
| a ordem dos chunks | 885 chunks iguais, 483 coisas postas (o mundo de novo, outra instância, os chunks embaralhados) |
| o custo | 19,9 ms por queda com o teste sozinho, 19,0 no build inteiro (a conta das cenas; o teto do teste, 300) |
| as recusas que mais pesaram | o campo que encosta no que já foi posto (4.330 tentativas: o destroçado tenta cada peça em volta), a metade do partido que entra no chão (75), o desenho no chão mole (29 e 36 do partido), o apoio fora do chão firme (31), a seção solta sem lugar (27), o nariz no chão mole (25) |

Os números mudaram com a regra do chão das Ruínas (a grade de 16 do estudo, em vez da de 32: a superfície debaixo dos destroços é
outra; [[12-os-aeroportos]], "O que o dono decide").

⛑ 09/10/2026, medido nesta parte: com o buraco do nariz em rampa (o fundo subindo na inclinação do nariz), só 8 a 11 de 21 narizes
cabiam: a barriga da seção do nariz sobe mais devagar que o eixo dela (de 0,2 a 0,4 por bloco), e a ponta de trás encostava no fim da
rampa com o nariz no ar; o buraco ficou de fundo plano e do comprimento da seção (as Ruínas). Os testes falham de verdade (as provas no
código): o chão um quarto de bloco acima ("entra no chão"), uma célula repetida, um monte numa célula ocupada, a ponta do nariz exigida 4
abaixo da superfície, o plano sem o avião (a cicatriz vazia) e o mesmo chunk com as quedas de outro mundo. E pelo código de produção, à
mão (09/10/2026): com o ChaoDasQuedas 1 bloco acima da conta das Ruínas, o contrato reprova (23.303 problemas: as peças e os miúdos fora
da célula de cima do chão).

### Medido no relevo (na conta, QuedasTest, 09/10/2026: a regra dos assentos das Ruínas)
O mundo vazio do teste passou para o **chão de relevo** (o `RelevoDeMentira` das Ruínas, calibrado pelo jogo: o build do mod Carros lê
as classes de teste das Ruínas), com as quedas da aproximação de 300 aeroportos sintéticos (os jatos grandes); o chão suave de antes (o
do ComposicoesTest) ficou ao lado, e o mundo de teste (o do ComposicoesTest, sal 11) também. Refeito na revisão da regra dos assentos
(09/10/2026: o assento e a volta conferidos em cada coluna, 48 lugares, a faixa da H1 até 7.000 no cone): as quedas mudaram de lugar
(umas poucas), e as cenas cabem do mesmo jeito.

| o quê | medida |
|---|---|
| as quedas | 270: as 19 do mundo de teste, 122 do mundo vazio no relevo e 129 no suave; 14,2 ms por queda (a conta das cenas) |
| couberam na cena do tipo | **265 de 270**: no relevo, 120 de 122 (a barriga 24 de 24, a cauda 10 de 10, o nariz 22 de 24, a queda inteira 64 de 64; o teco-teco 29 de 29, o bimotor 12 de 12, o turbo-hélice 23 de 23, o jato regional 18 de 18, o médio 21 de 21, o largo 17 de 19); no suave, 126 de 129 (o nariz 22 de 25: 2 do jato largo e 1 do médio); no mundo de teste, 19 de 19. Antes da revisão: 121 de 123 no relevo, 125 de 127 no suave |
| na saída | as 5 que sobraram, narizes (2 no relevo, 3 no suave), no destroçado de saída ("nariz_sem_o_resto": o resto do avião, espalhado atrás, não coube na metade); nenhuma cicatriz vazia |
| o contrato (4.540 seções e peças) | um dono por célula, o bloco do meio em todas, nenhuma listra, nenhuma célula fora do núcleo nem dentro do chão; nada encostado; o ponto mais baixo do desenho de cada grupo e peça a até 0,03 do chão da conta das Ruínas, no relevo também; nenhum monte numa célula ocupada nem encostado noutro objeto |
| o nariz e a cauda | 49 narizes cravados com a ponta ao menos 1 abaixo da superfície e a inclinação da queda; 22 caudas de pé com a deriva ao menos 3 acima do chão |
| o que foi posto | 2.321 seções, 2.219 peças, 9.772 miúdos, 21.030 células de monte; meio cobertas 1.601 de 3.794 soltas (42%) |
| as recusas que mais pesaram | o campo que encosta no que já foi posto (17.722 tentativas), a seção solta sem lugar (260), a metade do partido que entra no chão (75), o apoio fora do chão firme (47) |
| a ordem dos chunks | 885 chunks iguais, 469 coisas postas |
| com o teto do campo das Ruínas (09/10/2026, a segunda medida do jogo; o mesmo teste, mais o mundo vazio no **relevo serrilhado**, os dentes das serras, mais áspero que o relevo e NÃO calibrado pelo jogo) | 390 quedas: as 19 do mundo de teste, 122 no relevo, 129 no suave e 120 no serrilhado; **couberam na cena do tipo 383 de 390** (o relevo 120 de 122 e o suave 126 de 129, os mesmos de antes; o serrilhado 118 de 120, o nariz 21 de 23); as 7 que sobraram, narizes, no destroçado de saída; o contrato inteiro em 6.607 seções e peças (nada flutua nem entra no chão: a até 0,03 do chão da conta, no serrilhado também); 70 narizes cravados e 31 caudas de pé; a ordem dos chunks, 885 iguais. As medidas do chão cru que o plano das cenas pede (o teto do campo, sob demanda): ~128 por queda no relevo, ~116 no suave e ~131 no serrilhado (~0,25 s no jogo); a conta das cenas, ~11 a 14 ms por queda |
| o chunk que monta o plano (a revisão de 09/10/2026, o `oChunkQueMontaOPlanoPagaAsMedidasDele`: as 122 quedas do relevo e as 120 do serrilhado, cada uma em duas cópias, uma com o plano e uma com o chão inteiro chunk a chunk) | o plano pede ~128 medidas por queda no relevo, **até 677** (um jato largo, de uma vez); o pior chunk do chão sem o plano, 30; o chunk que monta o plano paga até o plano mais o pior chunk: **~146 em média (~0,3 s) e até 695 (~1,4 s)**; por porte, a média e o maior: teco-teco 41 e 89, bimotor 47 e 87, turbo-hélice 112 e 309, jato regional 150 e 408, jato médio 225 e 489, jato largo 320 e 695. No serrilhado, o plano até 733 e o chunk até 905 (~1,8 s). O plano só mede o chão da queda (depois do chão inteiro, ele não mede mais nada): as medidas dele entram nas do chão inteiro (~1.270 por queda no relevo dos testes desde a junção de 10/10/2026, as quantidades do dono com o contorno irregular do assento; ~1.390 com as quantidades do dono e o assento redondo; eram ~1.540 quando esta linha foi medida, com a chance do estudo: [[12-os-aeroportos]]). O teto do teste, 800 no relevo (a prova: com 350, o primeiro palpite, ele falhou com 695) |

### Medido com o dobro das quedas no ermo (na conta, QuedasTest, 09/10/2026: a decisão do dono)
As tabelas de cima foram medidas com a chance do ermo de 13%. Com 26% (o dobro, [[12-os-aeroportos]], "O que o dono decide"), o
mesmo teste tem mais quedas (as células de 13% a 26%; as de antes continuam, com os mesmos sorteios) e as cenas cabem do mesmo jeito:

| o quê | medida |
|---|---|
| as quedas | 646 (eram 390): 38 do mundo de teste (eram 19), 199 no relevo, 212 no suave e 197 no serrilhado (eram 122, 129 e 120); 10,3 ms por queda (a conta das cenas) |
| couberam na cena do tipo | **639 de 646** (99%): no relevo, 197 de 199 (o nariz 47 de 49, os 2 do jato largo); no suave, 209 de 212 (o nariz 50 de 53); no serrilhado, 195 de 197 (o nariz 46 de 48); no mundo de teste, 38 de 38. As 7 que sobraram, narizes, no destroçado de saída ("nariz_sem_o_resto"); nenhuma cicatriz vazia |
| o contrato | 9.679 seções e peças: um dono por célula, o bloco do meio, nenhuma listra, nada encostado, nada flutua nem entra no chão; 150 narizes cravados e 56 caudas de pé |
| o que foi posto | 5.039 seções, 4.640 peças, 22.524 miúdos e 44.798 células de monte; as famílias: o teco-teco 164, o turbo-hélice 131, o bimotor 109, o jato médio 92, o largo 78, o regional 72 |
| o chunk que monta o plano (199 quedas no relevo e 197 no serrilhado) | o plano ~109 medidas por queda no relevo (o maior 677), o chunk que monta o plano ~127 em média e **até 695 (~1,4 s)**, o mesmo jato largo de antes; no serrilhado, até 905 (~1,8 s); o teto do teste, 800, passa |
| a ordem dos chunks | 885 chunks iguais, 469 coisas postas |

### Medido com ~1 queda a cada 170 km² no ermo (na conta, QuedasTest, 09/10/2026: a decisão do dono)
No mesmo dia, à trava de coerência, o dono respondeu "~1 a cada 170 km²" (vale o número, na média): a chance do ermo foi a **41%**
([[12-os-aeroportos]], "Medido com ~1 queda a cada 170 km² no ermo"). O mesmo teste tem mais quedas (as células de 26% a 41%; as de
antes continuam, com os mesmos sorteios), e as cenas cabem do mesmo jeito:

| o quê | medida |
|---|---|
| as quedas | 950 (eram 646 com o dobro e 390 antes): 57 do mundo de teste, 294 no relevo, 307 no suave e 292 no serrilhado (eram 38, 199, 212 e 197); 8,3 ms por queda (a conta das cenas) |
| couberam na cena do tipo | **940 de 950** (99%): no relevo, 291 de 294 (o nariz 66 de 69, os 3 do jato largo); no suave, 304 de 307 (o nariz 70 de 73); no serrilhado, 288 de 292 (o nariz 65 de 68 e a barriga 53 de 54); no mundo de teste, 57 de 57. As 10 que sobraram, 9 narizes ("nariz_sem_o_resto") e 1 barriga, no destroçado de saída; nenhuma cicatriz vazia |
| o contrato | 14.030 seções e peças: um dono por célula, o bloco do meio, nenhuma listra, nada encostado, nada flutua nem entra no chão; 209 narizes cravados e 97 caudas de pé |
| o que foi posto | 7.281 seções, 6.749 peças, 33.397 miúdos e 64.602 células de monte; as famílias: o teco-teco 230, o bimotor 184, o turbo-hélice 175, o jato médio 140, o regional 124, o largo 97 |
| o chunk que monta o plano (294 quedas no relevo e 292 no serrilhado) | o plano ~105 medidas por queda no relevo (o maior 677), o pior chunk sem o plano 65, o chunk que monta o plano ~123 em média e **até 695 (~1,4 s)**, o mesmo jato largo de antes; no serrilhado, o pior chunk sem o plano 172 e o que monta o plano até 905 (~1,8 s); o teto do teste, 800, passa |
| a ordem dos chunks | 885 chunks iguais, 457 coisas postas |

### Medido (na conta, QuedasTest, 09/10/2026: as fotos do teste_m4u, o contorno do assento e as seções soltas deitadas; refeito na revisão do mesmo dia)
O mesmo teste (as 19 quedas do mundo de teste e as do mundo vazio no relevo, no suave e no serrilhado), com o contorno irregular do
assento das Ruínas ([[12-os-aeroportos]], "O chão") e, depois, o giro das seções soltas pela forma. As quedas mudaram de lugar
(umas poucas: o assento maior recusa outros lugares), e as cenas cabem do mesmo jeito. ⛑ A revisão do mesmo dia (a trava de
coerência): a primeira versão disse "0 de 2.222" e "ficam de pé só a cauda de pé e o nariz cravado", e não era verdade: o "7,4 blocos"
da deriva, impresso pelo teste, era a deriva em T de lado com o profundor de pé (o teste olhava só o plano da deriva), e a cabine do
teco-teco de lado ficava na ponta de uma haste (o limite da roliça olha só o eixo). A medida de agora tem também a altura de lado
contra a deitada, que não depende da forma.

| o quê | medida |
|---|---|
| as seções soltas acima do limite (o `asSecoesSoltasFicamDeitadas`: cada seção que é um grupo só dela, menos o nariz cravado; a inclinação de cada forma até 20 graus, e de lado a altura até 1,2 vez a deitada mais meio bloco) | **com o giro da primeira versão (as mesmas quedas; o teste novo rodado à mão com ele reprova com 110 problemas): 87 de 2.204**: as 23 derivas em T soltas (todas de lado, o profundor de pé, até 7,4 blocos e 95,7 graus) e 64 de 171 roliças com hastes (de lado, na ponta da haste ou do profundor, até 5,8 blocos, 3,5 vezes a altura deitada); por cena, a queda inteira 69 de 1.642 e o resto do nariz cravado 18 de 381 (a cauda de pé 0 de 38, a saída 0 de 52, o partido 0 de 91); por porte, o teco-teco 55 de 214, o turbo-hélice 23 de 434 e o bimotor 9 de 167 (os jatos, 0). **Agora: 0 de 2.207**; por forma, a maior inclinação, a maior altura do desenho e a maior razão de lado contra deitada: a roliça 8,1 graus, 7,5 blocos e 1,15 (1.267 soltas, 232 de lado), a com hastes 8,5 graus e 2,5 blocos (171, nenhuma de lado), a plana 15,3 graus e 5,3 blocos (687), a deriva 8,1 graus e 2,0 blocos (59, todas de lado: 0,32 da altura de pé), a deriva em T 8,6 graus e 5,6 blocos (23, de cabeça para baixo). Antes da primeira versão (o giro pelo papel): 36 de 2.222, a asa inteira dos pequenos de pé, até 11,5 blocos. As provas no teste: a asa inteira de um pequeno, a deriva em T e a cabine do teco-teco roladas de lado são pegas, as duas últimas pela altura de lado (a deriva em T: 7,3 blocos contra o limite de 6,8) |
| couberam na cena do tipo, com o contorno do assento | **380 de 386 quedas** (a primeira versão do contorno, 382 de 388; antes dele, 383 de 390): a barriga 74 de 74, a cauda 31 de 31, a queda inteira 205 de 205, o nariz 70 de 76 (as 6 que sobraram, narizes, no destroçado de saída); no relevo, cada porte e cada tipo como antes (o jato largo 17 de 19, os narizes); o contrato inteiro em 6.565 seções e peças; 70 narizes cravados e 31 caudas de pé; a conta das cenas, ~16 ms por queda |
| o chunk que monta o plano (o `oChunkQueMontaOPlanoPagaAsMedidasDele`) | o plano ~124 medidas por queda no relevo (a primeira versão, ~119; antes, ~128), até 873; o chunk que monta o plano ~141 em média e **até 891 (~1,8 s)**: uma queda inteira de jato largo da aproximação que o assento maior mandou para outro lugar, num chão mais áspero (o destroçado tentado de novo, 15 seções soltas sem lugar); por porte, a média e o maior: teco-teco 33 e 71, bimotor 42 e 87, turbo-hélice 104 e 276, jato regional 149 e 384, jato médio 218 e 466, jato largo 326 e 891. No serrilhado, ~142 e até 672 (a primeira versão, 687; antes, 905). O teto do teste passou de 800 a 950 (⚑ proposta do agente: ~1,9 s, uma vez por queda) |
| o contorno que encolhia (medido e recusado nesta revisão: a beira de 0,85 a 1,25 do raio de base e a volta de 7,2 a 16,8) | as cenas cabiam pior: o destroçado sem lugar 9 vezes (antes, 3), a cauda de pé sem apoio 49 (36); o plano do mesmo jato largo, no mesmo lugar (a queda inteira em (80.700, 137.573) do relevo), **991 medidas em vez de 538** (o destroçado tentado de novo), e o chunk até 1.011 (~2 s): o teste reprovou (o teto, 800). Daí a beira que só cresce e a volta que só alarga |

### Medido (na conta, QuedasTest e AvioesTest, 09/10/2026: a segunda revisão, a seção solta acomodada e o perfil da volta das Ruínas)
O mesmo teste, com a seção solta acomodada, o centro de massa pelo desenho, a metade de uma seção do partido sem apoio como seção
solta, o vidro no desenho guardado e o perfil da volta das Ruínas ([[12-os-aeroportos]], "O chão"). ⛑ A trava de coerência: a
tabela acima dizia "0 de 2.207" e o doc chamava o ⊥ da deriva em T de "a pose estável dela", e quem conferiu mediu o contrário num
chão plano (o centro de massa fora do que encosta, pelo ruído do giro). A medida nova é o **apoio** (`QuedasTest.apoio`: num chão
plano, o centro de massa da seção, contado no teste pelos cubos desenhados, fica a até 0,05 da casca dos pontos do desenho a até
0,15 do mais baixo), junto da inclinação e da altura de lado de antes.

| o quê | medida |
|---|---|
| as seções soltas (o `asSecoesSoltasFicamDeitadas`, 386 quedas) | **0 de 2.057 acima de um limite**; o maior fora do apoio num chão plano, **0,000 em toda forma e toda pose**; por forma e pela rolagem, as soltas e a menor área do apoio: a roliça de rodas 587 (0,72 bloco²), de lado 422 (1,63), virada 214 (0,59); a com hastes de rodas 123 (2,15), virada 46 (1,37); a plana de rodas 321 (0,80), de costas 268 (7,57); a deriva de lado 55 (8,04); a deriva em T de cabeça para baixo 21 (4,88). A maior inclinação: a roliça 18,2 graus (a cauda do turbo-hélice na bequilha), a com hastes 18,1 (a cabine do teco-teco virada), a plana 13,7, a deriva 7,8; a deriva em T 56,3 nas duas com o leme caído (tombadas sobre a ponta da deriva, 3,4 blocos, mais baixas que o ⊥ de 5,1: o teste aceita). A maior altura: a roliça 7,0 blocos (as seções do jato largo), a deriva em T 5,1, a plana 3,5, a com hastes 2,1, a deriva 1,2. Por cena: a queda inteira 1.535, o resto do nariz cravado 351, o partido 83, a saída 54, a cauda de pé 34 |
| as provas do apoio (os giros de antes da acomodação nas soltas das quedas; acomodadas, todas apoiadas) | a cabine do teco-teco virada a −172 graus: 32 de 60 fora do apoio (até 2,46); a cauda do teco-teco virada a 172: 62 de 62 (até 0,71); a do bimotor: 31 de 31 (até 0,93); a cauda do teco-teco de rodas na pose exata: 62 de 62 (até 1,29); a deriva em T a −175: 21 de 21 (até 2,55); a asa inteira do teco-teco a 8 graus: 78 de 78 (até 4,99). A primeira de cada uma pega pelo teste no plano dela; acomodadas, 0 fora do apoio |
| no chão DE VERDADE da queda (só a medida: a acomodação é num chão plano, e a seção vai para o lugar pelo ponto mais baixo do desenho) | o centro de massa fora dos pontos a até 0,15 do chão debaixo deles em **59 de 2.057 soltas (2,9%)**, até 6,7 blocos: a seção atravessada numa encosta, uma ponta no chão de cima e a outra no ar (o vão debaixo do meio bloco mais baixo continua até 0,85: `VAO_DA_PECA`). Proposta para depois: acomodar no chão de verdade do lugar. ⛑ A terceira revisão do mesmo dia (a trava de coerência): por queda, não era pouco: em **~1 de cada 6 quedas com soltas** (no relevo, 20 de 112; no serrilhado, 18 de 110); corrigido (a tabela abaixo) |
| couberam na cena do tipo | **379 de 386** (a revisão, 380): a barriga 74 de 74, a cauda 31 de 31, a queda inteira 205 de 205, o nariz 69 de 76 (as 7 que sobraram no destroçado de saída; "nariz_sem_o_resto" 7); o contrato inteiro em 6.537 seções e peças; 69 narizes cravados e 31 caudas de pé; a metade do partido sem apoio virou seção solta 13 vezes; a conta das cenas, ~13 ms por queda (o centro de massa de cada estado guardado; sem guardar, ~22) |
| o chunk que monta o plano | o plano ~129 medidas por queda no relevo, até 750; o chunk que monta o plano ~146 em média e **até 768 (~1,5 s)**, um jato largo da queda inteira; por porte, a média e o maior: teco-teco 31 e 69, bimotor 39 e 86, turbo-hélice 113 e 321, jato regional 145 e 374, jato médio 247 e 587, jato largo 324 e 768. No serrilhado, ~148 e até 744. **O teto do teste voltou a 800** |
| os aeroportos (o AvioesTest) | o acidente 11 de 12 e a taxiway 15 de 21, como antes (com a metade de uma seção do partido SEMPRE como seção solta, o acidente caía para 8 de 12: daí só a sem apoio) |
| a ordem dos chunks | 885 chunks iguais, 401 coisas postas |

### Medido (na conta, QuedasTest e AvioesTest, 09/10/2026: a terceira revisão, a seção solta apoiada no chão de verdade)
O mesmo teste, com a seção solta apoiada no chão de verdade (o tombo no chão do lugar, os lugares do vão e a acomodada deitada). O
`asSecoesSoltasFicamDeitadas` passou a conferir o apoio NO CHÃO DE VERDADE (o `QuedasTest.apoioNoChao`: o centro de massa, contado no
teste pelos cubos desenhados, a até 0,05 da casca dos pontos do desenho a até 0,15 do chão debaixo de cada um, o topo da conta das
Ruínas), no lugar do chão plano (a deitada sobre um degrau não para num chão plano); as provas dele põem a seção estragada no chão de
verdade pelo ponto mais baixo (`assentada`), como a `secaoSolta`.

| o quê | medida |
|---|---|
| as seções soltas (o `asSecoesSoltasFicamDeitadas`, 386 quedas) | **0 de 2.313 acima de um limite**, o apoio agora no chão de verdade (o maior fora do apoio, 0,000 em toda forma e toda pose; a segunda revisão, no mesmo chão, deixava 59 de 2.057 a mais de 0,05). Por forma e pela rolagem, as soltas, as deitadas sobre um degrau e a menor área do apoio: a roliça de rodas 622, 38 (0,72 bloco²), de lado 466, 40 (1,68), virada 222, 13 (0,59); a com hastes de rodas 123, 0 (2,25), virada 46, 0 (1,51); a plana de rodas 396, 80 (0,80), de costas 348, 89 (7,20); a deriva de lado 69, 12 (5,06); a deriva em T de cabeça para baixo 21, 0 (4,88). A maior inclinação: a roliça 19,7 graus, a com hastes 18,1, a plana 19,9, a deriva 17,7 (deitadas sobre um degrau, até o limite de 20); a deriva em T 56,3 (as do leme caído, como antes). A maior altura: a roliça 7,8 blocos (era 7,0: o tonel do jato largo deitado sobre um degrau), a plana 5,5 (3,5), a deriva em T 5,1, a deriva 3,0 (1,2), a com hastes 2,1. Por cena: a queda inteira 1.739, o resto do nariz cravado 394, o partido 92, a saída 48, a cauda de pé 40; por porte: o teco-teco 216, o bimotor 160, o turbo-hélice 439, o jato regional 348, o médio 618, o largo 532 |
| por queda, no chão de verdade | as quedas com soltas, as com uma fora do apoio e as com uma deitada sobre um degrau: no relevo 114, **0** e 52; no serrilhado 112, **0** e 51; no suave 124, 0 e 23; no mundo de teste 18, 0 e 2 (a segunda revisão, com uma fora do apoio: no relevo 20 de 112, ~1 de cada 6; no serrilhado 18 de 110; no suave 14 de 124; no mundo de teste 1 de 17) |
| a prova do degrau (as deitadas sobre um degrau com a pose de antes: acomodada num chão plano e posta no mesmo lugar pelo ponto mais baixo) | 272 soltas em 128 quedas: com a pose de antes, 264 fora do apoio no chão de verdade (até 7,28 blocos; em 125 quedas), 231 pairando (mais da metade das colunas da face de baixo a mais de 0,35 do chão); a primeira pega pelo teste no plano dela |
| as provas do apoio (os giros de antes da acomodação, postos no chão de verdade pelo ponto mais baixo) | as mesmas da segunda revisão, todas pegas, agora pelo apoio no chão de verdade: a cabine do teco-teco virada a −172 graus, 32 de 60 fora do apoio num chão plano (até 2,46); a cauda do teco-teco virada, 62 de 62; a do bimotor, 31 de 31; a cauda do teco-teco de rodas, 62 de 62; a deriva em T a −175, 21 de 21; a asa inteira do teco-teco a 8 graus, 78 de 78 (até 4,99). Acomodadas num chão plano, todas apoiadas nele |
| couberam na cena do tipo | **381 de 386** (a segunda revisão, 379): a barriga 74 de 74, a cauda 31 de 31, a queda inteira 205 de 205, o nariz 71 de 76 (os 5 que sobraram no destroçado de saída; "nariz_sem_o_resto" 5; antes, 7). No relevo, por tipo: a barriga 23 de 23, a cauda 10 de 10, o nariz 22 de 23, a queda inteira 64 de 64; por porte: o teco-teco 29 de 29, o bimotor 12 de 12, o turbo-hélice 23 de 23, o jato regional 17 de 17, o médio 20 de 20, o largo 18 de 19. No serrilhado, o nariz 22 de 23 e o largo 18 de 19 (o resto, tudo); no suave, o nariz 22 de 25, o médio 22 de 23 e o largo 17 de 19. O contrato inteiro em 6.779 seções e peças; 71 narizes cravados e 31 caudas de pé; 3.427 seções (3.185), 3.352 peças, 14.209 miúdos. A seção solta sem lugar 225 vezes (533), o destroçado sem lugar 1 (6); as recusas novas: a pose do plano sem apoio num degrau 90 vezes (3 tombos recusados), a pose do plano que não coube pelo vão tombada no chão do lugar 3.198 vezes (1.849 tombos recusados). A conta das cenas, ~20 ms por queda (~14: o tombo no chão do lugar) |
| o chunk que monta o plano | o plano ~128 medidas por queda no relevo, até 724; o chunk que monta o plano ~145 em média e **até 744 (~1,5 s)**, um jato largo da queda inteira; por porte, a média e o maior: teco-teco 31 e 69, bimotor 39 e 86, turbo-hélice 113 e 320, jato regional 146 e 374, jato médio 246 e 580, jato largo 318 e 744. No serrilhado, ~149 e até 744. O teto do teste continua 800. O jato largo da aproximação que pedia 750 (o destroçado tentado de novo, 15 seções sem lugar) pede 580: as seções sem lugar plano deitam sobre o degrau, e o destroçado coube da primeira vez. Com a primeira saída de quem conferiu (recusar o lugar sem apoio e tentar o próximo), na conta dele uma queda inteira de jato largo do relevo ficou só com as peças (378 de 386) e o chunk chegou a 1.027; com o tombo só no degrau (sem os lugares do vão), este mesmo jato largo não cabia nas 3 vezes do destroçado (960 medidas, só as peças) |
| os aeroportos (o AvioesTest) | o acidente 11 de 12 e a taxiway 15 de 21, como antes; nos 60 aeroportos, a pose do plano sem apoio num degrau 1 vez, a pose do plano que não coube pelo vão tombada no chão do lugar 283 vezes (260 tombos recusados), a seção solta sem lugar 43 vezes. O custo de um aeroporto, quente, 171,9 ms em média no build inteiro (a mediana 118,6, o pior 586; o teto do teste, 300): o mesmo da segunda revisão, no build de quem conferiu (169,3): a mudança daqui não pesa nos aeroportos |
| a ordem dos chunks | 885 chunks iguais, 401 coisas postas |

Pelo código de produção, à mão (09/10/2026): com a `secaoSolta` sem o tombo no degrau e sem os lugares do vão (a da segunda
revisão), o `asSecoesSoltasFicamDeitadas` reprova com **59 problemas** (as mesmas 59 de 2.057 de quem conferiu, o centro de massa fora
do apoio no chão de verdade), e o teste imprime as quedas com uma solta fora do apoio: no relevo 20 de 112, no serrilhado 18 de 110,
no suave 14 de 124 e no mundo de teste 1 de 17.

### Medido (a junção das quantidades do dono com os retoques, 10/10/2026)
As tabelas de cima foram medidas com uma das duas linhas do mesmo dia 09/10/2026: a de ~1 queda a cada 170 km² no ermo com as cenas de
antes das fotos e o assento redondo das Ruínas, e as três de depois das fotos (o giro pela forma, a seção solta acomodada e apoiada no
chão de verdade, o contorno irregular e o perfil da volta das Ruínas) com a chance do estudo, 13%. A junção (10/10/2026) juntou o código
sem conflito; esta é a medida do estado juntado: as quedas da decisão do dono (41% das células do ermo) com tudo de depois das fotos.
**O build inteiro passou como juntou** (nenhum teste falhou, nenhum limite mudou; o teto do chunk que monta o plano, 800, passa com 744).
As Ruínas: [[12-os-aeroportos]], "Medido", a junção.

| o quê | medida |
|---|---|
| as quedas | 940 (com o assento redondo e as cenas de antes, 950): as 57 do mundo de teste (sal 11) e 883 do mundo vazio, 289 no relevo, 307 no suave e 287 no serrilhado; 21,2 ms por queda (a conta das cenas, com o tombo no chão do lugar; eram 8,3) |
| couberam na cena do tipo | **935 de 940** (99,5%): no relevo, 288 de 289 (o nariz 65 de 66; o jato largo 30 de 31); no serrilhado, 286 de 287 (o nariz 65 de 66, o largo 30 de 31); no suave, 304 de 307 (o nariz 70 de 73; o largo 29 de 31, o médio 45 de 46); no mundo de teste, 57 de 57; os outros portes e tipos, todos. As 5 que sobraram, narizes ("nariz_sem_o_resto"), no destroçado de saída; nenhuma cicatriz vazia (com o assento redondo e as cenas de antes, 940 de 950: 9 narizes e 1 barriga). A saída forçada: 48 planos, todos com algo posto e no contrato |
| o contrato | 14.185 seções e peças: um dono por célula, o bloco do meio, nenhuma listra, nada encostado, nada flutua nem entra no chão (a até 0,03 do chão da conta, no serrilhado também); 208 narizes cravados e 97 caudas de pé |
| o que foi posto | 7.485 seções, 6.700 peças, 33.285 miúdos e 67.324 células de monte; meio cobertas 4.969 de 12.011 soltas (41%; a chance, 35%, e a conta do teste pega também a vizinha); as famílias: o teco-teco 228, o bimotor 182, o turbo-hélice 175, o jato médio 136, o regional 122, o largo 97 |
| as seções soltas (o `asSecoesSoltasFicamDeitadas`) | **0 de 5.103 acima de um limite** (a inclinação da forma, a altura de lado e o apoio no chão de verdade; o maior fora do apoio, 0,000 em toda forma e toda pose). Por forma, as soltas, a maior inclinação e a maior altura: a roliça 2.901 (436 de lado, até 1,12 vez a deitada), 20,0 graus e 7,8 blocos; a plana 1.559, 19,9 graus e 6,4 blocos; a com hastes 472 (nenhuma de lado), 18,6 graus e 2,6 blocos; a deriva 131 (todas de lado), 17,7 graus e 3,2 blocos; a deriva em T 40 (de cabeça para baixo), 5,1 blocos (56,3 graus nas do leme caído, tombadas sobre a ponta da deriva, como antes). Por cena: a queda inteira 3.694, o resto do nariz cravado 1.033, o partido 192, a cauda de pé 136, a saída 48; por porte: o teco-teco 511, o bimotor 704, o turbo-hélice 1.026, o jato regional 855, o médio 1.168, o largo 839 |
| por queda, no chão de verdade | as quedas com soltas, as com uma fora do apoio e as com uma deitada sobre um degrau: no relevo 273, **0** e 103; no serrilhado 273, **0** e 102; no suave 293, 0 e 43; no mundo de teste 54, 0 e 7. Deitadas sobre um degrau, 535 das 5.103 soltas (~10%; na terceira revisão, com a chance do estudo, ~12%) |
| as provas | todas pegas, como antes: de lado, a asa inteira do teco-teco (11,0 blocos), a deriva em T (7,3 blocos contra o limite de 6,7) e a cabine do teco-teco (5,8 contra 2,4); os giros de antes da acomodação, a cabine do teco-teco virada a −172 graus (77 de 134 fora do apoio, até 2,46), a cauda do teco-teco virada (147 de 147), a do bimotor (148 de 148), a cauda do teco-teco de rodas (147 de 147), a deriva em T a −175 (40 de 40) e a asa inteira a 8 graus (187 de 187), todas apoiadas quando acomodadas; a prova do degrau, 535 soltas tombadas no chão do lugar (em 255 quedas), com a pose de antes 524 fora do apoio (até 7,29 blocos), 461 pairando |
| o chunk que monta o plano (289 quedas no relevo e 287 no serrilhado) | o plano ~100 medidas por queda no relevo (o maior 724), o pior chunk sem o plano 29, o chunk que monta o plano ~117 em média e **até 744 (~1,5 s)**, um jato largo da queda inteira; por porte, a média e o maior: teco-teco 28 e 69, bimotor 36 e 94, turbo-hélice 102 e 348, jato regional 143 e 409, jato médio 250 e 610, jato largo 278 e 744. No serrilhado, ~101 por queda, o pior chunk sem o plano 139 e o que monta o plano ~120 em média e até 744. **O teto do teste, 800, passa** (com o assento redondo e as cenas de antes, até 695; com os retoques e a chance do estudo, 744) |
| as recusas que mais pesaram | o campo que encosta no que já foi posto (47.430 tentativas), a pose do plano que não coube pelo vão tombada no chão do lugar (5.508 vezes; 3.373 tombos recusados), a seção solta sem lugar (348), a metade do partido que entra no chão (201), a pose do plano sem apoio num degrau (185; 14 tombos recusados), o apoio fora do chão firme (166), a metade do partido sem apoio virada seção solta (55) |
| os aeroportos (o AvioesTest) | o acidente 11 de 12 e a taxiway 15 de 21, como antes (a junção não mexe nos aeroportos) |
| a ordem dos chunks | 885 chunks iguais, 362 coisas postas |

### O que o dono decide
- **Quantas no ermo: decidido pelo dono em 09/10/2026** ("Mais comuns" e, à trava de coerência, "~1 a cada 170 km²": vale o número, na
  média; [[../design/01-capitulo-1-ambientacao]], "As pistas de terra e as quedas vistas pelo dono"): 41% das células do ermo (o dobro,
  26%, aplicado antes da resposta, ficou só nas tabelas datadas); a taxa e as contas do jogo estão em [[12-os-aeroportos]] ("O que o
  dono decide" das quedas). Daqui, nada mudou: só há mais quedas, e as cenas cabem nelas (na junção com os retoques de depois das
  fotos, 10/10/2026, 935 de 940 na cena do tipo e 0 de 5.103 soltas acima de um limite: "Medido", a junção).
- As cenas, as chances e os montes de areia (meio cobertos): proposta do agente; a foto decide.
- O chão das quedas é a regra dos assentos das Ruínas desde 09/10/2026 (proposta do agente, a trava de coerência:
  [[12-os-aeroportos]], "O que o dono decide"), e desde a segunda medida do jogo do mesmo dia o campo tem teto (3 em cada coluna,
  proposta do agente); as cenas daqui cabem nas duas regras e com o teto do campo, no relevo e no serrilhado.
- O nariz cravado fica no buraco (nada entra no chão); o nariz enterrado de fora da pista, no aeroporto, continua esperando o dono.
- A saída: na conta, ~0,5% das quedas (5 de 940 na junção de 10/10/2026, todas narizes; ~2%, 2 de 105, na primeira medida) não cabem na cena do tipo e ficam com o destroçado ao longo do caminho (proposta do
  agente; a alternativa seria deixar só a marca no chão, a cicatriz vazia).
- **As seções soltas deitadas** (09/10/2026, as fotos do jogo; ⚑ proposta do agente): o limite da inclinação de cada forma (a roliça e
  a roliça com hastes, o eixo até 20 graus da horizontal; a plana, a deriva e a deriva em T, o plano até 20 graus do chão), o de lado
  (até 1,2 vez a altura deitada mais meio bloco, fora o motor), a asa inteira dos pequenos tratada como peça plana (deitada ou de
  costas, nunca de lado), a deriva em T de cabeça para baixo sobre o profundor e a roliça com hastes só de rodas ou virada (a revisão
  do mesmo dia). De pé, de propósito, só a cauda de pé e o nariz cravado; a deriva em T de cabeça para baixo deixa a placa da deriva
  para cima (até ~5,1 blocos, sobre a base de 7,3 do profundor; ⛑ a segunda revisão: este doc dizia "a pose estável dela", e com o
  ruído da rolagem ela ficava numa ponta do profundor; acomodada, fica nas duas metades dele, e com o leme caído tomba sobre a ponta da
  deriva). As alternativas: a asa inteira ou a deriva em T
  encostadas em algo (num tonel, numa duna) com uma inclinação maior (as cenas não empilham uma peça na outra hoje); a deriva em T
  deitada com a ponta do profundor e a raiz da deriva no chão (~5,5 blocos de altura, a outra ponta do profundor para cima).
- **A seção solta acomodada** (a segunda revisão de 09/10/2026; ⚑ proposta do agente): o giro sorteado é o começo da queda e a seção
  tomba num chão plano até o centro de massa ficar em cima do que encosta (nenhuma numa ponta); o centro de massa pelos cubos
  desenhados, cada um pelo volume com ao menos 1 px (uma casca de chapa); a metade de uma seção do partido sem apoio vira seção solta.
  As escolhas: o peso pelo volume, as caudas viradas deitadas de lado sobre um profundor (em vez de nunca viradas, a outra saída de
  quem conferiu) e a deriva em T com o leme caído tombada. ⛑ A segunda revisão escolheu o chão plano ("2,9% das soltas ficam
  atravessadas numa encosta"), e eram ~1 de cada 6 quedas com soltas: desde a terceira revisão, **o chão do lugar** (a seção apoiada no
  chão de verdade, deitada sobre um degrau até 20 graus quando não para no plano) e **o lugar plano primeiro** (a deitada sobre o degrau
  só sem lugar plano em volta: ~10% das soltas desde a junção de 10/10/2026, ~12% com a chance do estudo). As alternativas: recusar o lugar sem apoio e tentar o próximo (a primeira saída de quem
  conferiu: menos seções postas, e o jato largo mais caro só com as peças); tombar no primeiro lugar (~31% das soltas sobre degraus,
  mais barato, mas muda o jeito de quase toda cena no chão áspero).
- **O contorno irregular do assento** (das Ruínas; ⚑ proposta do agente): [[12-os-aeroportos]], "O que o dono decide".

### Onde quebra, e como se percebe
- **Uma seção de pé como um poste, ou na ponta de uma haste** (fora a cauda de pé e o nariz cravado): o giro da seção solta voltou a ir
  pelo papel, ou uma família nova tem uma peça plana com o papel de fuselagem que a FormaDaSolta não reconhece (uma asa inteira mais
  estreita que 2,5 vezes o comprimento: o `ASA_INTEIRA`), uma deriva em T mais estreita que 0,8 vez a altura (o `EM_T`), ou uma
  roliça com hastes mais curtas que 1,5 vez a altura (o `COM_HASTES`); o `asSecoesSoltasFicamDeitadas` do QuedasTest pega (a inclinação
  de cada forma e, sem olhar a forma, a altura de lado contra a deitada; por cena, por porte e por forma, a maior inclinação, a maior
  altura do desenho e a maior razão de lado contra deitada; a asa de pé dava 11,5 blocos, a deriva em T de lado 7,3, a cabine do
  teco-teco de lado 5,8).
- **Uma seção equilibrada numa ponta** (a cabine na ponta de uma haste, a cauda em pé sobre a deriva, a asa numa ponta, a outra no
  ar; a segunda revisão de 09/10/2026): a `secaoSolta` deixou de acomodar (`acomodada`), ou o centro de massa voltou às caixas da
  colisão (o que a seção perdeu rasgada pesando), ou uma metade de uma seção do partido escapou do `apoiadaNoChao`; o mesmo teste pega
  pelo apoio no chão de verdade (o centro de massa contra o que encosta: por forma e pela rolagem, o maior fora do apoio e a menor
  área; por queda, as com uma solta fora do apoio), e as provas dele pegam os giros de antes. **Encostada só na beira de um DEGRAU**, o
  resto no ar sobre o de baixo (a terceira revisão de 09/10/2026): a `secaoSolta` deixou de conferir o `apoiadaNoChao` ou de tombar no
  chão do lugar (`acomodadaNoChao`); o mesmo teste pega pelo apoio no chão de verdade, e a prova do degrau pega a pose de antes (a
  acomodada num chão plano, posta pelo ponto mais baixo). **Muitas seções deitadas sobre degraus** (o "secao_solta_no_vao" da contagem
  das recusas cresce, e o teste imprime as deitadas por forma e por queda): o lugar plano deixou de vir primeiro.
- **Uma vidraça dentro do chão** (a seção quase virada numa encosta): o desenho guardado (`CenasDosAvioes.modelo`) perdeu o vidro da
  chave; o `oContratoDasCenasNoChaoDaQueda` pega ("entra no chão").
- **Um destroço flutuando ou dentro do chão da queda:** o ChaoDaQueda e a conta (a marca, o topo) se desencontraram; o "chao_no_mundo" do
  `/dd aviao contar` mostra (o esperado: 0), e o `oContratoDasCenasNoChaoDaQueda` pega a conta.
- **Um sulco, um buraco ou um fogo sem avião (a cicatriz vazia):** nem a cena do tipo nem a saída couberam (a recusa "queda_sem_saida"
  na contagem); o `quaseTodaQuedaCabeEOFogoEDaQueda` e o `aSaidaCabeQuandoACenaDoTipoNaoCabe` pegam na conta.
- **Muitas quedas no destroçado de saída** (o "destrocado_de_saida" na contagem): a cena do tipo deixou de caber (o chão das Ruínas
  mudou, ou o buraco do nariz); a contagem por tipo do QuedasTest ("couberam na cena do tipo") mostra.
- **Um monte de areia atravessando outra peça, ou dentro de uma seção:** o `Quedas.montes` deixou de olhar as caixas dos outros
  objetos ou as células ocupadas; o mesmo teste pega.
- **O nariz em cima do buraco, ou inclinado de outro jeito:** o buraco das Ruínas mudou (o comprimento, a largura, a fundura) e a seção
  não cabe mais nele; o `oNarizCravadoFicaNoBuracoEACaudaDePe` pega, e a contagem mostra "nariz_no_chao_mole".
- **Uma família nova:** as quedas pedem pelo porte (o id): a que não está registrada cai no jato_medio; a cauda de pé pede a deriva à
  parte (sem ela, a QuedasDoMundo já não sorteia a cauda para os pequenos).

## O internacional: o jato_largo (M4A2d, 08/10/2026)
A parte d do plano: a família `jato_largo`, o widebody bimotor (o 767 e o A330 de referência, sem marca nem nome), o avião dos voos
internacionais do pedido do dono. Proposta do agente, com os números medidos abaixo; a palavra final é a foto no jogo.
- **Onde mora:** o gerador da família é o `lab/veiculos/_jato_largo.py` (os números e as peças que mudam; a base, o casco de placas,
  o desgaste e as formas são as do `_aviao.py`), e as 12 seções são os `lab/veiculos/aviao_jl_*.py` (os tipos `AVIAO_JL_*`, no bloco
  de âncora d do `TipoDeCarro`). A família é o `FamiliasInternacionais` (gerado: `python lab/veiculos/_jato_largo.py --familia`, e não
  o `--familia` do `tipos_java.py`, que é só do jato_medio), registrado no bloco d de `FamiliasDeAviao`. As ferramentas:
  `python lab/veiculos/_jato_largo.py --previa` (o avião montado em seis vistas: `--toneis 3|4|5`, `--ponta`, `--ferrugem 0..5`,
  `--faixa`, `--cauda`, `--cor`, `--cor2`) e `--medir` (a textura dos PNG do mod, por tipo e por camada).
- **O modelo:** a fuselagem de Ø 5,63 m (45 px; o A330 tem 5,64), em 36 placas; o eixo a 5,5 m do chão e a soleira das portas a 4,88 m
  (fora do alcance da lança do caminhão da escada, de 2,51 a 3,79 m: o widebody só tem a escada parada, o plano 6.4). O nariz (11 m,
  a cabine, as portas 1E e 1D que abrem, o trem do nariz de duas rodas), os tonéis "a" e "b" de 6,5 m (as janelas cegas, a porta do
  porão e a antena só na "b", e o giro de 180 graus da montagem: a crítica, 12), o tonel da asa (11 m: a carenagem da barriga, a porta
  2, o **trem principal de truque de 4 rodas** de cada lado, a bitola de 10,5 m, e o quebrado), a cauda (13,5 m: a porta 4 e o cone
  que sobe), a deriva (8,5 m acima da coroa), o profundor (18,9 m de envergadura na planta, a ponta a 151,2 px do eixo; 18,99 m
  medidos no desenho, com a grossura; o 767 tem 18,6 e o A330, 19,4; ⛑ 08/10/2026, a revisão: o texto dizia 19,4), os 3 painéis da
  asa de cada lado e o motor (a nacele de Ø 3 m). Os **comprimentos**: 3, 4 e 5 tonéis, 55,0, 61,5 e 68,0 m (17, 18 e 19 seções;
  medidos no desenho, 55,05, 61,55 e 68,05). O de 4 põe o tonel a mais à frente da asa (`TONEIS`): com 2 e 2, o centro de massa ficava
  em cima das rodas da frente do truque, e o avião de nariz no chão ficava reto, de pé nelas.
- **A asa vai com o comprimento** (a crítica, 20: a asa de 47,6 m numa fuselagem de 68 m fica fora de proporção). O curto (3 tonéis,
  o 767-300 de 54,9 x 47,6) leva a **asa curta**; o médio e o longo (o A330-200 e o -300, de 60,3 m) levam a **asa longa**, com a
  aleta (o acessório "ponta_curva_cima"/"_baixo", o mesmo nome do jato_medio: a `Montagem` liga o do lado). A asa tem 3 painéis de cada
  lado: o de dentro (`AVIAO_JL_ASA_INT`) e o do meio (`AVIAO_JL_ASA_MEIO`, com o papel ASA_INT: as formas e as carenagens) são os
  mesmos nas duas, e o de fora é um tipo para cada envergadura (`AVIAO_JL_ASA_EXT_CURTA` e `AVIAO_JL_ASA_EXT_LONGA`, com a textura
  própria). A aleta abre 12 graus para fora do plano da asa (perpendicular a ele, o diedro a deitava para dentro).
- **As envergaduras** (medidas no desenho, o InternacionalTest): a curta **47,40 m** (-0,41% de 47,6); a longa **60,42 m** com a
  aleta (+0,20% de 60,3) e 59,85 m sem ela (-0,75%). O dado que a parte e2 lê para a regra da vizinha:
  `FamiliasInternacionais.envergadura(...)` (m, pelos tonéis e com a aleta ou sem) e `FamiliasInternacionais.cabeComAVizinha(...)` (pela
  largura da posição e a folga).
- **A regra da vizinha** (o dono, P2: "Vizinha fica vazia"): nas posições de 48 m do pátio internacional, dois curtos lado a lado não
  se encostam (a `CaixaAlta` com a FOLGA de 0,3 do pátio: as pontas a 0,6 m); o médio e o longo encostam em qualquer vizinho na
  posição do lado e não encostam com ela vazia. As caixas da colisão vão até a ponta do desenho (as da aleta, em degrau, passam até
  0,16 m dela).
- **A textura** (a crítica, 3: a estimativa era de 22 a 34 MB para o teto de 16): **15,77 MB** medidos depois da revisão (99 PNG; RGBA,
  sem mipmap; 08/10/2026, `python lab/veiculos/_jato_largo.py --medir` e o InternacionalTest). Por tipo: o tonel da asa 2,63, o nariz
  2,62, a cauda 2,29, cada tonel 1,31, a asa de dentro 1,04, a deriva 1,00, a do meio e a de fora longa 0,87, o profundor 0,70, o motor
  0,62, a de fora curta 0,52. Os cortes, na ordem do ganho: a **pintura 2 em meia resolução** na fuselagem e na deriva (a faixa e a
  barriga são manchas grandes; o jogo lê a textura pelo u e o v de 0 a 1, como as camadas 4 e 5: sem ela, 18,87 MB); a **meia escala**
  nas peças planas e no **motor** (a nacele lisa, sem janela); o vidro de cada placa cortado no retângulo dos furos; a carenagem da
  barriga só onde a asa não a esconde; a divisória em 4 pedaços e as faixas de cima e de baixo da antepara dividindo a caixa de UV
  (como as rodas, as pernas, o piso, as poltronas e as cintas); a **largura** da textura de cada seção com a pintura 2 em meia, a de
  menor textura com as caixas pares (`LARGURA`, medida de 256 a 1024: o nariz 640, os tonéis 704, o tonel da asa 416, a cauda 512, a
  deriva 352); a **metade das marcas dos amassados** (`MARCAS`: a seção do widebody tem o dobro das peças da do jato médio; as marcas
  eram 26% da textura do nariz). As variantes da pintura 2 ficam as mínimas que os esquemas pedem: 2 no casco, 4 na deriva e 1 na
  nacele (o plano pedia 3 e 6; com menos, a pintura de alguns esquemas cairia na variante que falta).
- **A pintura 2 em meia, refeita** (⛑ 08/10/2026, a revisão): o texel da meia cobre 2 x 2 da pintura e o jogo lê pelo texel mais perto
  (o mesmo a 10 e a 40 m). Antes, as caixas de UV ficavam em qualquer coordenada e o bloco 2 x 2 juntava texels de duas caixas: a cor 2
  de uma placa vazava na vizinha (riscos azuis no branco e brancos no azul nos cones do nariz e da cauda; na faixa da cauda, 1.203
  texels a mais e 479 a menos de 6.168) e a beira da caixa ímpar ficava sem a cor (a emenda na deriva, 576 buracos de 5.908). Agora:
  as seções com a pintura 2 em meia passam pelo `realinhar` (o empacotar numa grade de meia resolução: cada caixa em coordenada par,
  num bloco só dela; a de medida ímpar paga a coluna de folga) e a redução olha só os texels de face do bloco; na seção com janela, o
  bloco com um buraco (o furo, o rasgo) fica sem a cor 2 (a moldura de 1 px dos detalhes cobre a beira da janela); na deriva, o
  recorte da planta debaixo da barra do bordo de ataque e por cima do leme não conta (`p2_escondido`: com a regra da janela, a
  dobradiça do leme saía num tracejado claro na cor da cauda; com todo recorte valendo, a cor 2 passava em dentes na frente da barra).
  Medido (o InternacionalTest contra a variante cheia, que o gerador escreve em `mods/carros/src/test/resources/pintura2_cheia/`):
  nenhum bloco com duas caixas, **0 texel errado fora da borda** em todas as 14 variantes; o erro que sobra fica no bloco em que a
  cheia muda (a borda da faixa anda até 1 px: na faixa das janelas do tonel, 240 de 2.111) ou com um buraco (debaixo da moldura). A
  foto: `docs/design/fotos/m4a2d/pintura2-cheia-e-meia.png` (o cone da cauda, a cheia em cima e a meia embaixo): nos cones, a borda
  da faixa sai em degraus de 1 px (6 cm) por placa. ⚠ P1 para o dono: a pintura 2 cheia só no nariz e na cauda (os cones, onde os
  degraus aparecem) custa 1,27 MB, e a família passaria do teto (17,04 MB); fica a meia até ele escolher.
- **O desgaste** é a regra do `_aviao.py` sem mudança (a `RegraDoDesgaste` com a casca de 45 px): o parado em pontos e escorridos (a pele
  laranja na muita de 0,84 a 3,34%, a maior mancha de 11 texels), a camada 4 do destroço e a 5 do queimado, que sobe (acima das
  janelas, de y 14 a 37,1, os 26 px do jato médio na proporção da casca, de 21,7 a 61,3% com a fuligem; abaixo delas, até 0,9%;
  embaixo, 0). A maior mancha grossa da fuligem é a da coroa do tonel da asa, **486 texels**: o teto do jato médio (400) na proporção
  do RAIO, **571** (`AvioesBaseTest.tetoDaMancha`: a coroa alarga com o raio e a densidade de texel é a mesma; pela área, como estava,
  seriam 816, duas vezes mais frouxo). Proposta do agente; a foto: `docs/design/fotos/m4a2d/previa-m4a2d-queimado.png`.
- **As pinturas** (as internacionais, IN1 a IN12; a crítica, 22: o próprio critério nas pinturas): o IN3 (branco com a barriga e a
  cauda inteira azul-marinho) lembrava de cara uma companhia real, e o IN12 (branco com a barriga, a cauda e a nacele marrons) a
  transportadora de encomendas: o IN3 passou a marfim com a faixa das janelas e a cauda diagonal azul-marinho e a nacele de metal, e o
  IN12 a branco com a faixa das janelas e a ponta da cauda marrons. ⚠ O NA7 das nacionais (marfim com a barriga e a cauda inteira
  marrons) tem o mesmo problema do IN12; é da parte c (o nacional).
- **A vitrine:** `/dd aviao vitrine internacional` (a classe `VitrineInternacional`: a `VitrineDosAvioes` não serve, os quadros de 60 x
  72 não cabem a asa de 60 m e o partido dela usa o raio do jato médio) põe 8 cenas de 100 x 84 blocos: 0 dois curtos lado a lado nas
  posições de 48 m, 1 o médio com a porta 1E aberta, 2 o longo sem a aleta e com a ferrugem muita, 3 os 12 esquemas internacionais (a
  deriva de pé e um tonel no chão de cada), 4 o médio de nariz no chão, 5 o longo partido em 2, 6 o curto destroçado, 7 o médio
  queimado; `/dd aviao ir internacional N VISTA DIST ALT` leva a câmera. O roteiro das fotos: `mods/dev/roteiros/m4a2d-internacional.txt`.
  As prévias (o avião montado, não a foto do jogo): `docs/design/fotos/m4a2d/`.
- **Medido** (o InternacionalTest e o VitrineInternacionalTest, 08/10/2026): as 162 juntas da fuselagem, o pior canto a 0,0048 px do
  par; as 8 rodas dos truques e as 2 do nariz a menos de 0,05 bloco do chão; a pose pelos 3 apoios com as guardas: de nariz no chão o
  nariz desce 3,7 graus no curto e 3,0 no médio e no longo (encosta no trem do nariz quebrado), de barriga nas naceles reto, com a perna
  esquerda quebrada a asa esquerda desce 2,8 graus, nada do desenho a mais de 0,03 bloco dentro do chão (sem as guardas, 0,96); as
  caixas e as faces das seções vizinhas sem se cruzar, cada célula com um dono só e toda seção com o bloco do meio em 20 poses por
  comprimento; as 8 cenas da vitrine no quadro delas, sem nada no chão, solto ou cruzado (os acessórios até 0,44 bloco fora das
  caixas: as carenagens dos trilhos debaixo da asa), a conta de cada uma de 5 a 115 ms (a primeira, com o aquecimento, 0,7 s).
  O interior dentro da casca: nenhum canto de peça do interior (fora da casca, dos acessórios e das formas) além do raio de fora do
  perfil no z dele (⛑ 08/10/2026, a revisão: a antepara da cauda, um quadrado de 80 x 80, saía até 14 px, 0,8 m, nas 4 diagonais, à
  vista de todo lado; agora é um disco em degraus, faixas de 8 px de alto, `antepara`; e o piso do nariz, de 80 px de largo, saía até
  2,8 px do cone de d = 56 a d = 71; agora cada faixa cabe na ponta mais estreita dela). O profundor: 18,99 m (+0,49% do desenho,
  18,9; a ±3%).
  Os 31 tipos de antes e os 10 do jato_medio, gerados de novo por este gerador numa pasta à parte (de novo na revisão, 08/10/2026),
  saem iguais aos do mod: os 294 PNG byte a byte e os 41 `.bbmodel` no JSON e nos pixels da prévia embutida (o `source`, o PNG da
  prévia do Blockbench, sai com outros bytes de compressão).
- **Onde quebra:** a barra do bordo de cada painel tem a grossura dele + 2 px e não pode cair no plano da pele do painel de dentro (as
  grossuras de 14, 10 e 6 px: a de dentro diferente da de fora + 2); a peça plana em meia escala precisa das medidas pares (o painel de
  fora curto, de 81 px, espichava a peça do meio 0,5 px por cima da vizinha, no mesmo plano: o TrensTest); a coroa da cauda tem de
  descer sempre um pouco (reta, as placas de cima de dois anéis vizinhos ficavam no mesmo plano); com o motor 1 px mais alto, a caixa
  dele entra na da asa de dentro; a caixa de UV em coordenada ímpar faz o bloco da pintura 2 em meia juntar duas caixas (o
  `realinhar`); a peça do interior maior que o círculo de dentro da casca sai por ela. O InternacionalTest pega todos.
- **Fora dos arquivos da parte** (para a integração): o `AvioesBaseTest` acha o papel de um tipo em toda família registrada (era só no
  jato_medio, e as seções das outras partes davam erro; as partes b e c precisam da mesma mudança no `papel()`: a integração junta uma
  vez só) e, desde a revisão, confere a cinta (uma por junta, em toda família) e as faixas de altura e a mancha da fuligem de TODA
  família na casca dela, medida no tonel (`casca`: o raio de fora das placas; o jato_medio dá os 31,5 de antes e sai igual); antes a
  parte as tinha restringido ao jato_medio, e toda família nova perdia as conferências em silêncio. O InternacionalTest só guarda as
  provas na casca de 45 px. O `TrensTest` deixa de fora da tabela das faces pintadas a variante da pintura 2 em meia resolução (ela só
  pinta dentro da pintura); o `PinturasDeAviao` ganhou o `internacionais()` (a vitrine lê) e o IN3 e o IN12 novos; o `DevilsDenDev`
  registra a vitrine nova numa linha no mesmo ponto em que as das outras partes entram (a integração faz um bloco de âncora por
  parte). Falta à integração: a linha do roteiro no 05 (as ferramentas de teste) e o resto dos docs (o mapa, o 09, o 12, o roteiro e
  a memória), e a resposta do dono à P1 da pintura 2 (acima).

## Como acrescentar uma família (as partes b, c e d)

1. O gerador da família, como o `lab/veiculos/_aviao.py` (ou ele mesmo, com os números da família): as seções, os apoios, a porta,
   o meio e a planta; um `lab/veiculos/aviao_<sigla>_<papel>.py` por seção, com o `META` literal (o tipo, a categoria AVIAO, a família,
   o papel, a massa, as chances dos acessórios).
2. `python lab/gera_carros.py aviao_<sigla>_<papel> ...` escreve os modelos e as texturas (com a camada 4 do destroço e a 5 do
   queimado); veja com `python lab/previa_carros.py --montado <familia>` (as seis vistas; `--toneis`, `--ponta`, `--ferrugem 1..5`, `--cor`). O desgaste
   é o do `_aviao.py` ("O desgaste", acima): a família só põe a geometria dela (`RegraDoDesgaste`, `Arte.y_janela`); nada de
   ferrugem própria em manchas no parado.
3. `python lab/tipos_java.py aviao_<sigla>_...` imprime as fichas (cole no bloco de âncora da parte, no fim do enum do
   TipoDeCarro: nunca antes dos de outra parte) e `python lab/tipos_java.py --familia <familia>` escreve a classe da família
   (registre no bloco de âncora de `FamiliasDeAviao`).
4. Meça a textura (a soma dos PNG) contra o teto da parte (o plano, 7.1) antes de dar por pronta.
5. Rode o AvioesBaseTest (ele cobre toda seção de avião do enum: o desgaste também, a pele laranja de cada grau abaixo do teto e
   nenhuma mancha laranja grande, a camada 4 cinza e em meia resolução, a 5 cinza, em um quarto, sem laranja, subindo e longe da
   mancha do destroço) e o build; a vitrine aceita a família pelo id.

## O intermunicipal (M4A2b, 08/10/2026: o teco-teco, o bimotor e o turbo-hélice regional)

O pedido do dono ([[../design/01-capitulo-1-ambientacao]], "Os ajustes vistos pelo dono, e o pedido do M4A2"): o intermunicipal,
os voos de até uma hora, os aviões "teco-teco", com as cores e os modelos variados por tipo, a ferrugem, os amassados e a destruição
literal. A parte b do plano faz as três famílias desse voo, no mod Carros, em cima da base do M4A2a (acima): o `teco_teco`, o
`bimotor` e o `turboelice_regional`. Ainda **não há avião nos aeroportos** (quem põe é a parte e2); a vitrine mostra. **Tudo é
proposta do agente.**

### As famílias e as seções
| família | referência (sem marca nem nome) | "comprimento" | seções (tipos) | o que varia |
|---|---|---|---|---|
| `teco_teco` | o Cessna 172 (8,28 x 11,0 x 2,72 m) e o 180 | 1 o triciclo, 2 a bequilha (parada de nariz ~9,4 graus para cima) | a ASA inteira (TONEL_ASA), a CABINE (NARIZ), a CAUDA: 3 seções, 5 tipos (a cabine e a cauda de cada modelo) | a hélice de 2 pás (o triciclo) ou de 3 (a bequilha); a polaina das rodas; a porta aberta; a lona rasgada |
| `bimotor` | o Baron 58 (9,09 x 11,53 x 2,97 m) | 1 | os dois MOTORES, a ASA inteira com o trem principal (TONEL_ASA), a CABINE (NARIZ), a CAUDA: 5 seções, 4 tipos | os tanques das pontas; a hélice de cada motor; a porta de trás aberta |
| `turboelice_regional` | o ATR 42 e o 72 (22,67 e 27,17 m de comprimento, 27,05 de envergadura, 7,65 de altura) | 1 e 2 tonéis | o NARIZ, os TONÉIS (a e b), o TONEL DA ASA (a carenagem da asa em cima, os sponsons dos trens embaixo), a CAUDA (a porta de trás com a escada embutida), a DERIVA com o profundor em T (meia escala), as ASAS (uma por lado: ASA_EXT), os MOTORES: 9 e 10 seções, 8 tipos | os 2 comprimentos; a hélice de 6 pás de cada motor; a escada; as pinturas das companhias |

A ficha das três é o `FamiliasIntermunicipais` (GERADO por `python lab/veiculos/_intermunicipal.py --familia`; registrado no bloco
de âncora da parte b do `FamiliasDeAviao`); as fichas dos 17 tipos ficam no bloco de âncora da parte b do `TipoDeCarro` (do
`lab/tipos_java.py`), e cada tipo tem o seu `lab/veiculos/aviao_<tt|bm|tr>_<seção>.py` (o `META` literal). O "comprimento" do
teco-teco é o MODELO (a Montagem só escolhe variante no papel TONEL, e o teco-teco não tem tonel). O ATR 42 usa a asa do 72 (uma asa
só: a envergadura confere com a do 72).

### Como funciona
- **O casco dos pequenos:** os anéis de placas giradas do jato, mas com a seção em SUPERELIPSE (a meia largura, o y de baixo, o de
  cima e o expoente: o "caixote arredondado" dos pequenos; `anel_poligonal` no `lab/veiculos/_intermunicipal.py`), 12 placas na
  volta. O turbo-hélice usa o anel redondo do jato (30 placas, raio de 23 px) e a cinta das juntas.
- **A ORDEM das seções na família** é o desempate do dono da célula disputada (`Montagem.donos`, acima: no empate de raios, a ordem
  menor ganha). Nos pequenos, a asa inteira passa por cima da cabine (o teco-teco) ou por baixo (o bimotor), na mesma coluna: ela
  vem antes da cabine na lista, e os motores do bimotor antes da asa (a ponta da asa encosta na coluna do meio do motor). Com a cabine
  primeiro, a asa perdia a única célula da coluna do meio dela (no capotado, no de nariz no chão e no rumo de 90 graus). A casca (a
  cabine e a cauda) segue da frente para trás.
- **A asa inteira dos pequenos** (as duas metades numa seção só, no papel TONEL_ASA): as formas são as da fuselagem, com o desenho
  da asa: o teto "sem_coroa" é a LONA RASGADA (a pele de cima em farrapos, as nervuras e a longarina à mostra), o "afundado" é a pele
  afundada, a frente e a traseira "ruptura" são os bordos rasgados, os lados (a pele de baixo de cada metade) a mossa e o raspado.
  Por quê: a tabela das formas é por PAPEL (o `AmassadoDoAviao` e o `FORMAS_AVIAO`), e uma forma nova na asa do jato mudaria o
  modelo do jato (os 31 de antes e o jato médio ficam byte a byte iguais). A asa inteira fica em meia escala (as medidas pares: a
  ímpar cresce 1 px e encostava na vizinha). O desgaste dela é o da pele, e a fuligem conta da raiz pelo |x| (o remendo
  `_remendar_fuligem`: só para a asa inteira). O "papel" do `META` dela é ASA_INTEIRA (não é casca: o `lab/tipos_java.py` não corta
  as caixas nas pontas da seção, o que em meia escala cortava a corda pela metade).
- **A HÉLICE** (a crítica do M4A2, 10, e o pedido: "inteira, torta ou sem"): a hélice e o spinner são o ACESSÓRIO "helice" (o grupo
  `extra_helice`), e as caixas do disco têm o bit dele: a hélice que falta desliga o desenho e a colisão juntos. Quem liga é o
  `Intermunicipais.acabamento` (a inteira e a torta); **a Montagem sozinha monta o avião sem hélice**. A torta é a forma
  "bocal_amassado" da frente dos MOTORES e a "radome_rachado" da cabine do teco-teco (as pás dobradas para trás na raiz, uma delas
  mais); no teco-teco, a que falta é ainda a "radome_arrancado" (o capô arrancado, o motor de 4 cilindros à mostra). ⛑ 08/10/2026, a
  revisão do M4A2b: nos motores, a hélice morava no grupo `porta_direita` e a que falta era a "porta que falta" da ficha; o desenho
  sumia, mas as caixas do disco (3,4 x 3,9 m no turbo-hélice) ficavam, uma parede invisível na frente da nacele, com as células da
  Pegada e a `CaixaAlta` (a hélice falta em 8% dos motores do D0 e em 50% do D3).
- **O trem do teco-teco** fica todo na cabine: o "trem" (que a Montagem liga) tem o do nariz e as molas do principal; o "trem_quebrado"
  é o trem inteiro com a perna que quebrou: no triciclo, a perna do nariz deitada para trás, rente à barriga e sem a roda (o capô
  encosta); na bequilha, a mola esquerda dobrada e a roda caída de lado, o fundo dela a 5,5 px do chão (o cavalo-de-pau: a asa
  esquerda desce). A BEQUILHA (a roda da cauda) é da cauda da bequilha (fica com a cauda no destroço), e o apoio "roda_nariz" da
  bequilha é ela: a pose "de rodas" das contas que não sabem do modelo (`Intermunicipais.apoiosDeRodas`) sai certa, de nariz para cima.
- **O trem quebrado de todas as famílias desce o avião** (⛑ 08/10/2026, a revisão do M4A2b): o desenho de cada perna quebrada fica
  acima do chão do trem inteiro (o nariz do turbo-hélice recolhido no poço, o fundo das rodas na linha da barriga, 7 px acima do chão;
  a perna caída do principal do turbo-hélice e do bimotor dobrada para trás, a ponta a 7 e a ~6 px), e a caixa dele tem o FUNDO no
  do desenho (`caixa_pelo_fundo` do `_intermunicipal.py`: a caixa baixa cresce para cima, para dentro da seção; o `lab/tipos_java.py`
  cresceria para os dois lados, e o fundo, abaixo do desenho, viraria o apoio da pose). Antes, as rodas tortas do nariz do turbo-hélice
  desciam 2 px abaixo do chão do trem inteiro (de nariz no chão, o nariz SUBIA 0,7 grau), a roda torta do triciclo ficava 1 px acima da
  inteira (-1,7 grau), a mola quebrada da bequilha chegava ao chão (o avião ficava reto) e as caixas das pernas caídas do bimotor e do
  turbo-hélice iam até 0,5 px do chão (ou 1 px abaixo). As medidas, no "Medido".
- **O centro de massa do teco-teco** (a massa da ficha das cabines, 1,2 no triciclo e 1,25 na bequilha: o motor e a cabine; eram 0,6
  e 0,65): 0,39 m à frente das rodas principais no triciclo (o Cessna 172, ~0,3 a 0,6 m) e 0,72 m atrás delas na bequilha (a roda da
  cauda leva ~12% do peso). Com 0,6, o centro de massa ficava 0,15 m à frente das rodas, dentro da caixa do trem principal (9 px de
  comprido, 4,5 px à frente do eixo), e o triciclo de nariz no chão ficava reto em cima dela.
- **As escoras da asa do teco-teco** têm caixas (⛑ 08/10/2026, a revisão do M4A2b: a escora de 2,5 m era desenhada sem colisão): 3
  caixas de cada lado ao longo do |x| (de 8 a 18, 18 a 28 e 28 a 38 px), 9 px ou mais em cada eixo, o topo no fundo da caixa da asa (y
  30 do avião: as caixas de seções vizinhas não se cruzam); a ponta de cima da escora fica dentro da caixa da asa.
- **A escada embutida do turbo-hélice:** a porta de trás da esquerda (a de embarque, com a soleira a 1,19 m: a escada do pátio não vai
  nela, só a parada; o plano, 6.4) e o acessório "escada" (a porta deitada da soleira até o chão, os 5 degraus e o corrimão). A ficha
  com a escada tira a porta (a "porta que falta" da esquerda). A escada desce só no avião parado de rodas, o D0 (⛑ 08/10/2026, a
  revisão do M4A2b: era o D0 e o D1, e no de nariz no chão a cauda sobe e a escada ficava no ar).
- **As pinturas:** o teco-teco e o bimotor têm as 12 PARTICULARES (`Intermunicipais.PARTICULARES`: o branco com a faixa 55%, o
  colorido 30%, o amarelo-teco só na bequilha 10%, o metal 5%; o plano, 3.3), com os padrões da pintura 2 (a FAIXA dupla do lado, a
  BARRIGA das duas cores, o CAPÔ, a DERIVA; as PONTAS das asas e do profundor), só cores e faixas. O turbo-hélice tem as das companhias
  (`PinturasDeAviao`, a classe REGIONAL: a local da cidade, as nacionais, o arrendado). Quem escolhe tudo o que varia é o
  `Intermunicipais.acabamento` (a pintura, a ferrugem e o vidro pelo grau, as rodas, a hélice de cada motor, a porta, a polaina, os
  tanques, a lona rasgada e a escada), sempre por chance.
- **O acabamento coerente** (`Intermunicipais.coerente`, e o `Intermunicipais.comCena`, que soma a cena por cima do acabamento e
  passa o coerente no fim; ⛑ 08/10/2026, a revisão do M4A2b): o que a cena mexe não deixa um acessório sem a peça de que ele depende.
  A POLAINA (a carenagem das rodas, um grupo irmão do trem, com a caixa dela) sai sem o "trem" ou com o "trem_quebrado" (antes, quem
  tirava o trem deixava a polaina e a caixa dela no ar, onde estavam as rodas, ou meio enterradas); a HÉLICE do teco-teco sai com a
  forma "radome_arrancado". Proposta do agente: a polaina sai também das pernas que ficaram no trem quebrado (uma regra só).
- **O desgaste** é o do `_aviao.py` ("O desgaste", acima), com a geometria de cada família (a `RegraDoDesgaste` de cada seção); as
  fontes dos escorridos da cauda dos pequenos ficam abaixo do profundor (no plano dele, o fio virava uma linha de ponta a ponta).
- **A pose pelos 3 apoios** (`PoseNosApoios`), com os apoios do avião virado na família (o topo das asas, da deriva e do capô; os
  sponsons e as hélices do turbo-hélice): o CAPOTADO do teco-teco (de rodas para cima, no topo das asas e da deriva; o centro de
  massa decide se o capô encosta) e o PILONADO do triciclo (o nariz enterrado: o pilonado só para de pé com o nariz preso na terra
  mole; o buraco de 2 blocos começa logo à frente das rodas principais, e a pose fica de nariz bem para baixo, nas rodas principais e
  na hélice). A crítica do M4A2, 10. E o D1 avariado de cada família, com as guardas: o nariz no chão (o trem do nariz quebrado) e a
  perna principal esquerda quebrada (no teco-teco, a da bequilha: o cavalo-de-pau); os ângulos, no "Medido".

### A vitrine (VitrineIntermunicipal; [[05-ferramentas-de-teste]])
`/dd aviao vitrine intermunicipal` limpa um pátio de 384 x 128 blocos a sudeste de quem chamou e põe as 20 cenas: o teco-teco
triciclo (a pintura P1, a polaina, a porta aberta), o de bequilha (o amarelo-teco), o de nariz no chão, o cavalo-de-pau, o
capotado, o pilonado (no buraco), o partido (a cauda arrancada), o destroçado (as três seções espalhadas, a lona rasgada) e o
queimado; o bimotor com os tanques, com a perna quebrada, de barriga, destroçado e queimado; o turbo-hélice curto com a escada, o
longo (a hélice direita que falta), o de nariz no chão, o partido, o destroçado e o queimado. `/dd aviao intermunicipal N VISTA DIST
ALT` leva a câmera. O roteiro das fotos: `mods/dev/roteiros/m4a2b-intermunicipal.txt` (num mundo novo, teste_m4r).

### Para a parte e2 e a integração
- Os aviões destas famílias se montam com o `Intermunicipais.acabamento` e a cena por cima pelo `Intermunicipais.comCena(acabamento,
  cena)` (a cena soma as formas, com o `Intermunicipais.com`, e troca os acessórios: o trem pelo "trem_quebrado", o de barriga sem o
  trem); o `comCena` passa o `Intermunicipais.coerente` no fim (quem montar o acabamento à mão passa o coerente depois da última
  mudança). A regra: **a polaina sai com o trem inteiro** (sem o "trem", ou com o "trem_quebrado") e **a hélice do teco-teco sai com o
  capô arrancado** (a forma "radome_arrancado"). Sem o acabamento, a Montagem monta o avião **sem hélice**, sem polaina, sem tanque e
  sem escada (a hélice é o acessório que o acabamento liga).
- A escada embutida do turbo-hélice só no D0 (o acabamento já faz); a cena que tira o trem tira a escada também.
- O porte "teco_teco" do acidente (a planta, [[12-os-aeroportos]]) já tem família; a AVIACAO_GERAL usa o teco-teco (o triciclo ou a
  bequilha) e o bimotor; o D2 dela (o virado pelo vento, o capotado de nariz) usa o capotado e o pilonado acima (o pilonado, só no
  triciclo, pede o chão mole: o buraco à frente das rodas principais, ou o nariz "meio enterrado").
- O partido da vitrine põe a traseira de barriga com os cantos DESENHADOS da seção rasgada como guardas também (as chapas da
  ruptura saem das caixas para baixo); a e2 faz o mesmo (`DesenhoDoModelo.cantosDesenhados`).
- Fora dos arquivos da parte, esta parte mexeu em: o `AvioesBaseTest`, uma linha no `DevilsDenDev` (o registro da vitrine) e os
  blocos de âncora da parte b. No `AvioesBaseTest` (⛑ 08/10/2026, a revisão do M4A2b): o `papel()` procura o tipo em todas as
  famílias registradas (antes, dava erro fora do jato médio); a cinta e a fuligem pela altura usam a CASCA de cada família (o
  `CASCAS`: o raio, a espessura das placas e o meio das janelas; o teco-teco e o bimotor, `NENHUMA`: sem casca redonda nem cinta), e a
  família que não está no `CASCAS` FALHA as duas conferências (não somem caladas); a maior mancha do destroço é a menor entre os 200
  texels e 3% dos texels visíveis da camada (a regra vale para toda família). **Para a integração:** as partes c e d também mexem no
  `papel()` (a mesma versão, por família registrada), põem a linha delas no `CASCAS` (o jato regional e o largo, com a casca redonda e a
  cinta) e uma linha no `DevilsDenDev`: na junção de b, c e d, fica uma versão só de cada (o conflito é de linhas vizinhas). Se a
  integração quiser que a Montagem sozinha ponha a hélice, é uma linha no `Montagem.partes` (`extras |= tipo.bit("helice")` em todo
  papel; nos tipos sem o acessório, o bit é 0). Ficam ainda para a integração: a tabela das ferramentas do `01-ambiente.md` (o
  `_intermunicipal.py`, com o `--familia` e o `--previa FAMILIA --n N`, e o `--extras` e o `--sem` dos acessórios), o 00-mapa e a
  memória.

### Medido (08/10/2026)
Na conta (o IntermunicipalTest, 18 testes, cada um com a prova de que sabe falhar; o AvioesBaseTest, que passa por todas as famílias
registradas; o VitrineIntermunicipalTest), sem o jogo:
- **As medidas** (o desenho do avião de rodas, de fora a fora; a referência entre parênteses, a tolerância 3%): o teco-teco 8,31 x
  11,00 x 2,75 m (8,28 x 11,0 x 2,72) nos dois modelos (a bequilha, 2,59 m de altura, de nariz para cima); o bimotor 9,25 x 11,48 x
  3,02 m (9,09 x 11,53 x 2,97); o turbo-hélice curto 22,86 x 27,00 x 7,75 m (22,67 x 27,05 x 7,65: a fuselagem de 22,0 m, e o
  profundor em T passa 0,75 m do fim do cone) e o longo 27,36 x 27,00 x 7,75 m (27,17).
- **Os 3 apoios de rodas** (`Intermunicipais.apoiosDeRodas`) a menos de 0,05 bloco do chão, no chão plano e no torto: o triciclo, o
  bimotor e os dois turbo-hélices retos (0,00 grau); a bequilha de nariz 9,37 graus para cima (o plano: de 9 a 12).
- **O capotado** (o topo das asas e da deriva): o triciclo de rolagem 180, inclinação -4,65, o desenho 0,12 bloco acima do chão; a
  bequilha, 180 e -1,49, a 0,06. **O pilonado** do triciclo (o buraco de 2 blocos à frente das rodas principais): o nariz 56,9
  graus para baixo, no canto da caixa da hélice e nas duas rodas principais, o desenho a 0,12 bloco. A bequilha, com a massa nova da
  cabine, no mesmo buraco: volta para as rodas (9,37 graus de nariz para cima).
- **O D1 avariado** (⛑ 08/10/2026, a revisão do M4A2b; os 3 apoios com as guardas e o centro de massa; a rolagem negativa desce a
  esquerda): **de nariz no chão**, o teco-teco triciclo -15,12 graus (no capô, a cauda para o alto; o desenho a 0,016 bloco do chão),
  o bimotor -4,67 (na roda torta do trem quebrado) e o turbo-hélice -2,29 nos dois comprimentos (na barriga do nariz, o trem
  recolhido); **com a perna principal esquerda quebrada**, a bequilha no cavalo-de-pau de rolagem -6,81 (e os 7,73 de nariz para cima
  dela), o bimotor -7,20 e o turbo-hélice -6,29. Antes da revisão: o turbo-hélice de nariz no chão +0,7 (o nariz SUBIA), o triciclo
  -1,7, a bequilha com a rolagem +0,9 (o lado direito descia) e o bimotor -3,5. As faixas do teste (proposta do agente, pelo desenho
  de cada família): o nariz no chão de -18 a -8 no triciclo, de -6 a -4 no bimotor e de -6 a -2 no turbo-hélice; a perna quebrada,
  de -10 a -5.
- **A hélice que falta:** sem o acessório, as caixas do disco saem: o motor do turbo-hélice tem 47 células com a hélice e 33 sem (antes
  da revisão, 47 nas duas); o do bimotor, 10 e 5; a cabine do teco-teco, 24 e 22 (o triciclo) e 26 e 22 (a bequilha). As caixas de
  cada acessório com o desenho dele, pelo acabamento coerente: 5.760 seções conferidas (as 3 famílias, os comprimentos, 12 sementes, os
  4 graus e 4 cenas: nenhuma, o trem do nariz quebrado, de barriga, o capô arrancado), nenhuma caixa de acessório sem o desenho.
- **As escoras do teco-teco:** os cantos desenhados das duas escoras, nos dois modelos, dentro das caixas da cabine ou da asa (a 0,6
  px), e nenhuma caixa cruza as da asa (o `asCaixasDeSecoesVizinhasNaoSeCruzam`).
- **A textura:** 12,78 MB (o teco-teco 3,33, o bimotor 2,05, o turbo-hélice 7,40), abaixo do teto da parte (15 MB; o plano, 7.1). Por
  família, contra a tabela 3.1 do plano: o teco-teco cabe (3,33 de 4 MB) e o bimotor (2,05 de 4), mas o **turbo-hélice passa 0,40 MB
  do teto dele (7,40 de 7 MB)**. Dele, as variantes da pintura 2 são 2,00 MB (os 8 tipos: o nariz, os tonéis e a cauda com 2 cada, a
  deriva com 4, o motor com 1), a pintura, os detalhes e as camadas 1 a 3 de 1,02 MB cada, a 4 0,25 e a 5 0,06; o PNG único de detalhes
  (o corte 1 da lista 7.1) já está em todos (só o "inteiro").
- **As juntas da fuselagem:** 90 juntas conferidas na conta do jogo, o pior canto a 0,0044 px do par.
- **A casca do turbo-hélice no AvioesBaseTest** (o `CASCAS`: o raio 23, a espessura 2, as janelas a 8 do eixo): a cinta dos 5 tipos de
  fuselagem dentro da espessura das placas; a fuligem do queimado sobe (acima das janelas de 37 a 93%, abaixo de 0 a 1,4%, embaixo de 0
  a 1,4%). Os números do jato médio não mudaram (a mesma saída do teste, linha a linha).
- **O acabamento** (9.000 aviões): a lona rasgada em 35% dos teco-tecos, a hélice torta em 33% e a que falta em 26%, a polaina em 44%,
  a porta aberta em 10%; os tanques em 29% dos bimotores; a escada em 11% dos turbo-hélices (só no D0, 45% deles); as 12 particulares
  de 153 a 343 vezes em 3.000 (nenhuma acima de 20%).
- **A vitrine:** as 20 cenas, 111 seções, cada uma com o bloco do meio; o desenho de 0,02 bloco dentro do chão (o destroçado,
  ENTERRADA) a 0,12 no ar; nenhum par de seções com as caixas cruzadas.
- **Os 31 tipos de antes e o jato médio** saem byte a byte iguais do gerador: o `lab/gera_carros.py` inteiro, rodado de novo numa
  pasta à parte com o `_intermunicipal.py` carregado (o remendo da fuligem junto), deu os 513 arquivos iguais aos do mod, e os 336
  de antes da parte não mudaram (o sha256 de cada um). Na revisão do M4A2b, de novo (o gerador inteiro numa pasta à parte, o
  `_intermunicipal.py` carregado): os 512 arquivos que ele escreve (os 58 `.bbmodel` sem o `\r` e os 454 PNG) iguais aos do mod; os
  335 dos 31 de antes e do jato médio, com o sha256 na ordem das pastas e dos nomes 376b46ff…a4d6, e nenhum deles mudou no git (só os
  17 tipos do intermunicipal foram gerados de novo).

### O que o dono decide
- **P1, o orçamento de textura:** o intermunicipal mede 12,78 MB de textura, abaixo do teto da parte (15 MB); a soma com o jato médio e
  as partes c e d é a conta do P1. Mas **o turbo-hélice passa 0,40 MB do teto da família** na tabela 3.1 do plano (7,40 de 7 MB; o
  teco-teco e o bimotor cabem, com 2,62 MB de sobra entre os dois). O corte da lista 7.1 que resolve é o 5, menos variantes da pintura
  2 nos tonéis (proposta do agente): sem a variante 2 (a barriga) dos dois tonéis e do tonel da asa, saem 0,46 MB e o turbo-hélice fica
  em 6,94 MB; o esquema de barriga das companhias ficaria com a barriga só no nariz e na cauda (ou passa para a pintura 1). O outro
  caminho é aceitar o teto da família em 7,4 MB dentro do teto da parte. O dono escolhe.
- **O nariz no chão (o D1) por família:** o plano (4.3) pede o nariz de -4 a -6 graus; pelo desenho de cada família (a medida acima), o
  bimotor fica nisso (-4,67), o teco-teco desce muito mais (-15,1: o entre-eixos curto e o capô alto, como o Cessna de verdade) e o
  turbo-hélice só -2,3 (a barriga do ATR fica a 0,44 m do chão, a mais de 10 m das rodas principais: atan(0,44 / 10,5) é o máximo sem
  baixar o avião). Os números do plano são os do jato; a divergência fica para o dono (a trava de coerência): os ângulos por família
  ficam (proposta do agente), ou o turbo-hélice ganha a barriga mais alta.
- Os modelos (o triciclo e a bequilha do teco-teco, o bimotor, o turbo-hélice em 2 comprimentos), as 12 pinturas particulares, a lona
  rasgada, o capotado e o pilonado: tudo proposta do agente, à espera das fotos do roteiro m4a2b.

### O que medir no jogo (nada foi medido no jogo nesta parte)
- O roteiro `m4a2b-intermunicipal.txt`: as pinturas particulares de perto (as duas cores sem letra), a hélice de 2, 3 e 6 pás (a
  torta e a que falta), a lona rasgada de cima, a escada do turbo-hélice, o capotado e o pilonado apoiados (nada no ar nem dentro do
  chão), o casco de 12 placas dos pequenos a 10 m (se a superelipse lê como a fuselagem do Cessna ou como um caixote) e o FPS da
  vitrine (20 aviões, 111 seções). Da revisão: o D1 de nariz no chão e o de perna quebrada (o capô e a barriga encostando, nada
  flutuando), andar até a frente do motor sem hélice (cena 15: nenhuma parede invisível) e esbarrar nas escoras do teco-teco.

### Onde quebra, e como se percebe
- **A hélice some, ou fica uma parede invisível na frente da nacele:** o avião montado sem o `Intermunicipais.acabamento` (a hélice é
  o acessório que ele liga: a Montagem sozinha não põe), ou as caixas do disco perderam o bit do acessório "helice"; o
  `IntermunicipalTest.aHeliceInteiraTortaOuSem` (as células da Pegada sem a hélice) e o `asCaixasDosAcessoriosTemODesenhoDeles` pegam.
- **A polaina no ar (ou meio enterrada) onde estavam as rodas, a caixa da hélice sem o capô:** a cena mexeu nos acessórios depois do
  `Intermunicipais.coerente` (ou não passou por ele: use o `Intermunicipais.comCena`); o `asCaixasDosAcessoriosTemODesenhoDeles` pega.
- **O avião de trem quebrado não desce (o nariz reto ou subindo, a asa da perna quebrada reta):** a perna quebrada voltou para baixo
  do chão do trem inteiro, ou a caixa dela cresceu para baixo do desenho (a caixa do trem quebrado é a `caixa_pelo_fundo`, não a do
  grupo cortada no topo), ou o centro de massa do teco-teco voltou para dentro da caixa do trem principal (a massa das cabines); o
  `IntermunicipalTest.oD1AvariadoDesceONarizOuAAsa` pega (a prova: o trem inteiro no lugar do quebrado).
- **A escora atravessável:** as caixas das escoras saíram (ou mudaram de altura e cruzam a asa); o
  `asEscorasDoTecoTecoFicamDentroDasCaixas` e o `asCaixasDeSecoesVizinhasNaoSeCruzam` pegam.
- **A bequilha de nariz reto, ou o teco-teco de pé na cauda:** a "roda_nariz" da bequilha deixou de ser a bequilha; o
  `IntermunicipalTest.osTresApoiosDeRodasEncostamEABequilhaFicaDeNarizParaCima` pega (de 9 a 12 graus).
- **O pilonado cai para trás ou fica no ar:** o buraco não está no chão da conta, ou começa atrás das rodas principais (elas caem
  dentro); a prova do `oTecoTecoCapotadoEPilonadoPelosTresApoios` é o pilonado sem o buraco. O pilonado é do TRICICLO: a bequilha
  (o centro de massa 0,72 m atrás das rodas principais e 1,39 m acima delas: só passa para a frente com o nariz 27 graus para baixo,
  e as pás de baixo da hélice encostam antes) volta para as rodas, mesmo com o buraco (medido, a revisão do M4A2b); ela capota
  (proposta do agente: a e2 usa o capotado para a bequilha).
- **Uma seção do avião sem o desenho (só a colisão):** a coluna do meio dela ficou com a vizinha; a ordem das seções na família
  (a asa antes da cabine, os motores antes da asa) mudou, ou as caixas da cabine voltaram para a altura da asa (no teco-teco, o topo
  delas em 27 px: no capotado, a primeira célula da cabine fica em cima da da asa); o `todaSecaoGanhaOBlocoDoMeioEmTodaPose` e o
  `asFamiliasEstaoInteiras` pegam.
- **As caixas de duas seções se cruzam** (a célula da junta com dois donos): a caixa fina cresce para 9 px e entra na vizinha (as
  faixas iguais da asa do bimotor e da do turbo-hélice; a falta da asa no motor do bimotor é a meia largura do bloco do meio, 8), ou
  a caixa do trem do bimotor volta para meio px abaixo das rodas (o avião de rodas de nariz 0,6 grau para baixo); o
  `asCaixasDeSecoesVizinhasNaoSeCruzam` pega.
- **Pontilhado entre a asa e a cabine do teco-teco:** a placa do alto da cabine voltou debaixo da asa; o
  `nenhumaFacePintadaDeSecoesVizinhasNoMesmoPlano` pega.
- **A asa dos pequenos com listras que brigam:** um trecho de medida ímpar na meia escala; o TrensTest (as faces pintadas no mesmo
  plano) pega.
- **Mudou o `_intermunicipal.py`:** gere os 17 tipos (`python lab/gera_carros.py aviao_tt_cabine ...`), as fichas (`python
  lab/tipos_java.py ...`, no bloco b) e a família (`--familia`), e rode o IntermunicipalTest e o AvioesBaseTest.

## Medido

### Na conta (AvioesBaseTest, 33 testes, 08/10/2026; os 5 do desgaste no fim)
Cada teste confere os dados de verdade e, uma vez, um dado estragado de propósito (a prova de que ele sabe falhar). ⛑ 08/10/2026, a
revisão do M4A2a: 6 testes não tinham a prova (as medidas e os grupos, as células das caixas, o vidro e os detalhes, as variantes
da pintura 2, a caixa com a altura e a família inteira); agora têm (a ficha 1 px mais larga, as caixas 2 blocos mais altas, um vidro
sem o par, o PNG da variante 2 faltando, a carreta na altura da asa, a família sem os apoios).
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
- **A pose pelos 3 apoios:** de rodas, reto na altura do chão; de nariz no chão só com os pontos da família, o radome sai dos
  apoios e o nariz desce (4 graus ou mais); no chão torto, os três encostam (o vão abaixo de 0,01 bloco).
- **A pose com as guardas** (a revisão do M4A2a): de nariz no chão, de barriga, com a perna esquerda quebrada e de rodas, nos 3
  comprimentos, no chão plano e no torto, nenhum ponto do desenho (o `DesenhoDoModelo`) entra no chão mais que 0,06 bloco: o pior,
  0,022 (o fim da nacele com a perna esquerda quebrada, no longo); a boca das naceles de nariz no chão, 0,014. A prova: sem as
  guardas, a roda do trem quebrado do nariz entra 0,304.
- **O desmontar** (a revisão do M4A2a): a `Montagem.queSaem` tira exatamente as células da seção (as do `Montagem.donos`, e as mesmas
  do desmontar de antes); a pior mediana por seção, 2,5 ms (a cauda, com as vizinhas), e o pior mínimo 2,3 ms, contra 323 a 569 ms
  do de antes medidos no mesmo teste (a máquina dividida com os testes dos outros mods: o revisor mediu 46 a 143 ms). O teto: o
  mínimo abaixo de 5 ms e a mediana 20 vezes abaixo da de antes.
- **A barriga suja:** na pintura, o cinza de baixo e o do lado a no máximo 2,2 tons (de 212,5 a 217,1); os pontos sujos só nas
  camadas 2 e 3 (de 133 a 414 por tipo nas placas de baixo; 0 na camada 1).
- **O desgaste do parado** (o desgaste refeito; `aFerrugemDoAviaoParadoEFinaEMenos`): na pele de cada tipo (os texels opacos da
  pintura nas peças normais, sem as formas dos amassados, os acessórios e o vidro), a parte laranja na pouca, na média e na muita: o
  nariz 0,30 / 0,88 / 1,95%, o tonel a 0,35 / 0,96 / 2,25%, o b 0,32 / 0,99 / 2,09%, o tonel da asa 0,26 / 0,76 / 1,80%, a cauda
  0,28 / 0,82 / 1,75%, a deriva 0,53 / 1,17 / 2,05%, o profundor 1,19 / 1,94 / 3,45%, a asa de dentro 0,53 / 0,91 / 1,71%, a de fora
  0,69 / 1,26 / 2,18%, o motor 0,77 / 1,60 / 3,20% (os tetos, 1,5 / 3 / 6%); a pele com alguma marca (a sujeira junto) de 1,5 a 6% na
  pouca, de 4,5 a 12% na média e de 10 a 21% na muita; a maior mancha laranja ligada (4 vizinhos, em todo o PNG, as marcas dos
  amassados junto) de 1 a 10 texels (o teto, 24). Antes, medido nos mesmos PNG (a textura toda): na camada 3, de 43 a 57% laranja e
  a maior mancha até 7.662 texels (o tonel da asa); na 1, já de 2 a 9%. As provas: a mancha de 12 x 12 posta de propósito na camada 3
  do tonel, os números de antes e os graus iguais.
- **O destroço e o queimado** (`oDestrocoEPesadoEOQueimadoNaoTemLaranja`): a camada 4 de todo tipo com a metade da pintura (256 de
  largura), só cinza e nada fora do que se vê; ela cobre de 43 a 65% da seção (a fuselagem, de 55 a 65%, com a maior mancha de 500 a
  3.006 texels: o teto de baixo, 35% e 200); tingida com a ferrugem, 100% laranja; com a fuligem (o queimado que caísse nela), 0
  texel laranja. Nenhuma cor de esquema (as do corpo, as cor 2, o alumínio, as cores das cidades) sai laranja depois do calor. As
  provas: um texel colorido, um fora do que se vê e a cor 2 laranja do NA2 sem o calor.
- **A fuligem do queimado** (`aFuligemDoQueimadoSobeENaoEAManchaDoDestroco`, a revisão): a camada 5 de todo tipo com um quarto da
  pintura (128 de largura), só cinza, nada fora do que se vê, 0 texel laranja com a tinta. Nas placas do casco da fuselagem (o meio da
  face): acima das janelas (y de 14 a 26) de 31 a 85% com a fuligem, abaixo delas (y de -6 a 6) de 0 a 2,4%, embaixo (y abaixo de
  -15) de 0,9 a 1,6% (os tetos: embaixo 5%; acima, o dobro de abaixo mais 10%); a casca toda, de 18 a 33% (a cor queimada domina). Em
  comum com a mancha do destroço (a interseção sobre a união), de 0 a 0,43 (o teto, 0,5). A maior mancha ligada da fuligem grossa (o L
  até 0,5), de 0 a 221 texels (a coroa do tonel b; o teto, 400). As provas: a máscara do destroço no lugar da fuligem (acima das
  janelas 49,6%, abaixo 45,3%, embaixo 74,9%: não sobe; toda em comum), a seção toda preta (passa do teto da mancha), um texel fora do
  que se vê e um colorido.
- **A camada que o jogo desenha** (`aCamadaQueOJogoDesenhaPelaFerrugem`): a `PinturasDeAviao.camada` de cada ferrugem, com e sem as
  camadas 4 e 5 (o queimado sem a 5 cai na 4; a 4 sem a 4, e a 5 sem as duas, caem na 3), e todo avião com as duas. A prova: a
  regra de antes da revisão (o queimado na camada 4).
- **Quem escolhe a ferrugem** (`aFerrugemPeloGrauDeDestruicao`, 20 mil de cada): o D0 e o D1, 20 / 40 / 40% na pouca, na média e na
  muita, nenhum pesado; o D2, a muita 30% e o destroço 70%; o D3, o destroço; com o fogo, o queimado. A prova: a regra de antes (o fogo
  e o D3 na 3).

### Na conta (VitrineDosAvioesTest, 08/10/2026)
A ferrugem de cada cena (`aFerrugemDeCadaCena`, o desgaste refeito): a pouca, a média e a muita nas cenas 0, 1 e 2, o destroço no
partido e no destroçado, o queimado sem cor laranja, os outros parados (de 1 a 3). As 8 cenas cabem no quadro delas (60 x 72 blocos, até 30 de altura, as células até um bloco abaixo do chão), toda seção tem o
bloco do meio e o caminhão da escada não entra no avião. E o desenho (a revisão do M4A2a): nenhum ponto do desenho entra no chão
mais que 0,06 bloco (o pior, 0,031, no partido; o destroçado, 0,020, a ENTERRADA), nenhum acessório sai das caixas da seção mais
que 0,5 bloco (o pior, 0,13) e nenhum par de seções se cruza (0 em
todas as cenas; antes, no destroçado, até 0,93 m). As provas: o nariz no chão 0,3 bloco mais baixo, o escorregador ligado (sem
caixa) e duas seções no mesmo lugar. **A conta de um avião** (as partes, as seções e os donos): 1,3 a 1,5 ms (o curto 853 células,
o médio 958, o longo 1.063), depois do aquecimento; até 3,7 ms com os testes dos outros mods rodando junto.

### Os números da fatia (08/10/2026)
- **Textura:** o jato_medio inteiro, 11,87 MB (RGBA, sem mipmap; medido de novo em 08/10/2026, com o desgaste refeito: eram 11,34
  MB, e a camada 4 do destroço, em meia resolução, custa 0,43 MB; em resolução cheia custaria 1,70 MB e passaria do teto; o tonel em
  degraus, 2,29 MB, saiu; na revisão, a camada 5 da fuligem, em um quarto, 0,11 MB: eram 11,76); o teto do plano para a parte, 12
  MB. Por seção (sem a camada 5, que soma de 0,006 a 0,016 MB por tipo): o nariz e a cauda 1,90 MB, o tonel da asa 1,66, cada tonel
  1,19, a deriva 1,21 (as 4 variantes), a asa de dentro 0,86, o motor 0,82, a asa de fora e o profundor 0,52. Os 31 de antes: 118,4 MB.
- **A extrapolação (o P1):** pela área da casca (o diâmetro x o comprimento das seções diferentes) e das peças planas, com a mesma
  técnica: o jato regional ~8 MB, o turbo-hélice ~6, o bimotor e o teco-teco ~2 a 3 cada (o piso de 512 de largura por PNG), o
  jato largo ~22 MB (acima dos 16 do plano: os cortes do 7.1 valem lá). A soma das 6 famílias, ~52 MB, mais os ~4 da e2: cabe nos
  60 MB que o plano pede ao dono. A camada 4 do desgaste soma ~4% a cada família (um quarto de uma camada) e a 5 ~1% (um
  dezesseis avos; ~55 MB nas 6).
- **Geometria** (a forma normal, sem o vidro trincado): o nariz 1.096 cubos e 1.098 faces, a cauda 1.461 e 1.465, o tonel 198, o
  tonel da asa 199, o motor 176, as peças planas 9 a 11; o médio montado, 3.580 cubos, 3.703 faces, 14.812 vértices por passada (o
  teto do plano: 35 mil), mais 1.840 das poltronas de perto; com as 4 passadas, 59.248.
- **O gerador:** as 11 seções em 45 s (o nariz e a cauda ~8 s cada); com o desgaste refeito, as 10 seções em 27 s.

## O que o dono decide
- **P1, o orçamento de textura:** medido 11,87 MB na fatia (08/10/2026, com as camadas 4 e 5); a extrapolação acima.
- **O casco:** decidido em 08/10/2026, as placas ("Placas, mais lisas"); o tonel em degraus saiu do código.
- **A ferrugem:** decidido em 08/10/2026, "Mais fina e menos"; os graus do parado, o destroço e o queimado refeitos ("O desgaste") esperam
  as fotos no jogo (o roteiro m4a2a-ferrugem). O queimado com a regra própria da fuligem (a revisão) é proposta do agente: o dono vê a
  prévia ou as fotos antes de a parte e2 usar o fogo.
- As outras perguntas do plano (P2 a P5) são das partes seguintes.

## O que medir no jogo (nada foi medido no jogo nesta parte)
- O FPS e a seção "blockentities" do perfilador (F3), com e sem a guarda (`-Ddevilsden.semGuardaNosAvioes=true`), na vitrine e
  no engarrafamento da rodovia (a guarda é só dos aviões; os carros não mudam).
- O degrau de luz entre as seções (com e sem `-Ddevilsden.luzDoGrupo=true`).
- A junta a 150 e a 250 m (a cinta, agora 1,5 px abaixo da pele, não pode aparecer pela placa até ~280 m na conta), de dia e no fim
  da tarde, e com o Iris (os shaders mudam o plano de perto e a profundidade: o risco maior).
- A distância em que o avião aparece com o alcance de 12 chunks (~192 blocos: as seções da borda chegam com os chunks).
- O destroçado e o queimado na vitrine (as poses novas: a seção solta no ponto mais baixo do desenho; o médio queimado tombado para
  trás) e a barriga suja de perto (os pontos da camada 2 e 3).
- **O desgaste refeito** (o roteiro `m4a2a-ferrugem.txt`; nada medido no jogo ainda): os três graus do parado lado a lado a 10, 40 e
  120 m (a 40 m, a pouca não pode parecer nova, nem a muita camuflagem), as linhas das emendas de longe (se viram uma grade), o óxido
  da asa de cima, o destroço (a camada 4 em meia resolução: os blocos de 2 x 2 de perto) e o queimado (a fuligem da camada 5 por
  cima da pintura desbotada, sem laranja: se os blocos de 4 x 4 incomodam de perto, se as plumas das janelas leem como fumaça e se a
  coroa preta de cima não vira uma faixa igual em todo avião queimado).
- O caminhão da escada na porta (a plataforma na soleira) e a porta aberta.

## Onde quebra, e como se percebe
- **Uma fresta ou um degrau na junta de duas seções:** a seção da família não bate com o modelo (rode o `python lab/tipos_java.py
  --familia jato_medio`) ou o meio saiu do passo de 1/4096 (`Montagem.quantizar`); o `asJuntasDaFuselagemSeEncontramNaContaDoJogo`
  pega.
- **Quebrar uma seção apaga um pedaço da vizinha, ou o pedaço quebrado não acha o avião:** a regra do dono mudou de um lado só (o
  `Montagem.ganha` é o mesmo na geração e no `ParteDoCarro`) ou a ficha perdeu a ordem; o
  `cadaCelulaDoAviaoTemUmDonoSoEQuebrarUmaTiraUmaSecaoSo` pega.
- **O desenho dentro do chão (a nacele, o trem quebrado) ou o avião de pé numa quina:** quem pôs o avião não passou as guardas
  (`PoseNosApoios.guardas` das partes, com o acabamento) ou o acessório novo não tem caixa; o `aPoseComAsGuardasNaoEnterraODesenho`
  e o `nadaDoDesenhoEntraNoChaoNemFicaSoltoEAsSecoesNaoSeCruzam` pegam.
- **Quebrar uma seção trava o servidor:** o desmontar voltou a contar a Pegada das vizinhas por célula; o
  `oDesmontarDeUmaSecaoTiraSoAsDelaEERapido` mede.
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
- **A ferrugem voltou a parecer camuflagem no avião parado:** alguém pôs manchas (o ruído com limiar) nas camadas 1 a 3, ou subiu as
  chances do `GRAUS`; o `aFerrugemDoAviaoParadoEFinaEMenos` pega pela parte laranja da pele e pela maior mancha ligada.
- **O destroçado com pontos finos em vez da corrosão pesada, e o queimado com pontos laranja:** a ficha com a ferrugem 4 num tipo
  sem o `<tipo>_ferrugem_4.png`, ou com a 5 num tipo sem o `_ferrugem_4.png` e sem o `_ferrugem_5.png` (a `PinturasDeAviao.camada`
  cai na 3, a muita do parado); **o queimado com as manchas do destroço:** o tipo sem o `<tipo>_ferrugem_5.png` (cai na 4 tingida
  com a fuligem: sem laranja); **o queimado laranja:** a tinta trocada. O
  `oDestrocoEPesadoEOQueimadoNaoTemLaranja`, o `aFuligemDoQueimadoSobeENaoEAManchaDoDestroco` e o
  `aCamadaQueOJogoDesenhaPelaFerrugem` conferem os PNG de todo tipo de avião, as tintas e a escolha.
- **O queimado voltou a parecer camuflagem cinza:** alguém pôs a máscara do destroço (ou outro ruído com limiar igual pela seção) na
  fuligem, com o "baixo" ou com os escorridos para baixo; o `aFuligemDoQueimadoSobeENaoEAManchaDoDestroco` pega pela altura (acima e
  abaixo das janelas, embaixo) e pela parte em comum com o destroço.
- **Pontinhos de ferrugem no furo da janela ou fora da asa, no destroço ou no queimado:** a camada 4 (ou a 5) com um texel opaco
  onde o bloco 2 x 2 (4 x 4) da pintura não é todo visível (o `reduzir` mudou); os mesmos testes pegam.

## O que conferir antes de mexer
- **O modelo de uma seção e a ficha andam juntos:** mudou o `_aviao.py`, gere o tipo (`lab/gera_carros.py`), as fichas (`lab/tipos_java.py`)
  e a família (`--familia`), e rode o AvioesBaseTest.
- **A ordem do enum:** as seções novas entram só no bloco de âncora da parte; um tipo no meio dos de antes muda a Mistura e a ficha
  guardada (o TrensTest trava os 31 de antes).
- **A tabela das formas** mora em dois lugares (o `FORMAS_AVIAO` e o `AmassadoDoAviao`): o teste lê as duas.
- **As tintas das camadas 4 e 5, o desbote do calor e a redução da fuligem** moram em dois lugares (o `TINTA_DO_DESTROCO`, o
  `TINTA_DO_QUEIMADO`, o `CALOR`, o `QUEIMA` e o `FULIGEM_FATOR` do `_aviao.py`, para a prévia e o gerador, e os do
  `PinturasDeAviao` e do AvioesBaseTest): o teste lê o Python. A ferrugem 4 e a 5 são só dos aviões: os outros veículos nunca recebem
  mais que 3 (a `PinturasDeAviao.camada` cai na 3 se o tipo não tem a camada 4).
- **Os sais:** o da ficha e da pintura de cada seção é `Montagem.SAL_FICHA` (0xCA77_0014): os tonéis (a variante e o giro) e a
  escolha das nacionais e das internacionais do mundo (`PinturasDeAviao.salDoMundo`: o 0xCA77_0014 com o índice da lista, 1 ou 2,
  nos 32 bits de cima; ⛑ 08/10/2026, a revisão do M4A2a: eram os sais 0x0A_C1 e 0x0A_C2, fora da faixa e desta lista). Os
  0xCA77_0013, 0015 e 0016 ficam para as partes seguintes (o plano, 6.4; desde a e2, as cenas, os destroços e a aviação geral), e o
  0xCA77_0017 é o da escada embutida do jato regional nas cenas (a integração: `Avioes.SAL_ESCADA`); os canais 1358 a 1365 das Ruínas
  são da parte e1 (a planta do aeroporto, acima).
- **A textura:** cada seção nova custa linhas; meça os PNG antes de dar por pronta (o plano, 7.1).

## A família nacional (M4A2c, 08/10/2026: o jato regional)

O voo NACIONAL do pedido do dono ([[../design/01-capitulo-1-ambientacao]], "Os ajustes vistos pelo dono, e o pedido do M4A2") tem
duas famílias: o jato_medio (a parte a, acima) e o **jato_regional**, desta parte: a classe E175/E190 (sem marca, nome, letra ou
matrícula), asa baixa, os 2 jatos debaixo da asa e à frente dela, a cauda convencional, 2 comprimentos e a **escada embutida** na
porta 1E. Tudo aqui é proposta do agente; a palavra final é a foto no jogo.

### Como funciona
- **As medidas** vêm do manual de planejamento de aeroporto do E190 (APM 1901, rev. 21, seção 02: o plano manda conferir no manual
  do fabricante antes de modelar; o do E175 não abriu) e da referência do plano (o E175, 31,7 x 26,0 x 9,7 m). A fuselagem é um
  círculo de 51 px (3,19 m; a de verdade é a "bolha dupla" de 3,01 x 3,35), o eixo a 50 px do chão, o piso 9 px abaixo do eixo.
- **As seções** (`lab/veiculos/_jato_regional.py`, as mesmas regras do jato_medio): o nariz (9,6 m: o radome, a cabine, as portas 1E e
  1D, as primeiras janelas, o trem do nariz, o escorregador e a escada embutida), os **tonéis curtos** (2,25 m, 3 janelas; as variantes
  a e b, e o giro de 180 graus da montagem), o tonel da asa (5,25 m: a carenagem da barriga em duas metades, as saídas sobre a asa, o
  trem principal de rodas duplas), a cauda (12,4 m: as portas de trás e a do porão só na linha), a deriva, os 2 profundores, as 2
  **asas de uma peça só** (da raiz à ponta; o papel `ASA_EXT`, a ponta arrancada ou torta na ponta e a ruptura na raiz) e os 2
  motores. O **curto** (2 tonéis, 1 na frente e 1 atrás da asa: a classe E175) tem 12 seções; o **longo** (4 tonéis: a E190), 14. Os
  9 tipos, `aviao_jr_nariz`, `aviao_jr_tonel_a`, `aviao_jr_tonel_b`, `aviao_jr_tonel_asa`, `aviao_jr_cauda`, `aviao_jr_deriva`,
  `aviao_jr_profundor`, `aviao_jr_asa` e `aviao_jr_motor`, ficam no bloco de âncora da parte c do TipoDeCarro; a família é a
  `FamiliaJatoRegional` (gerada) e entra no bloco c do `FamiliasDeAviao`.
- **As janelas a cada 12 px no espaço do avião** (o z múltiplo de 12): o tonel da asa tem 84 px para o tonel de trás ficar a 120 do
  da frente, e as juntas do nariz e da cauda caem no z = 6, módulo 12; assim as janelas correm sem salto de uma seção para a outra.
- **O que vem do `_aviao.py`:** a regra técnica toda (as placas, o anel, a cinta, o vidro nos grupos, a meia escala das peças planas)
  e o DESGASTE do dono ("Mais fina e menos": as mesmas funções e as chances do `GRAUS`); esta família só põe a geometria dela (a
  `RegraDoDesgaste` com o raio 25,5, as fontes dos escorridos de -4 a 14 px do eixo e o limiar do destroço em 0,51). As funções do
  `_aviao.py` que leem as medidas do jato_medio direto têm a versão daqui; as formas dos amassados (`forma_propria`: as cavernas no
  raio R - T, a carenagem aberta no R_NACELE) rodam com o raio desta família (o `_geometria` troca e devolve as quatro constantes).
  **As tampas das formas** (⛑ 08/10/2026, a revisão do M4A2c): o fundo do cone arrancado e o prato do radar arrancado do `_aviao.py`
  têm as medidas do jato_medio (o quadrado de 20 px de y 4 a 24, o prato de 22). No cone desta família, o fundo saía ~5 px para fora do
  casco (uma aba escura em volta da cauda arrancada) e o prato, ~0,8 px para fora do radome. Agora o `tampas_no_perfil` os refaz no
  perfil daqui, no mesmo z: o canto 1 px por dentro do raio de fora e o meio no centro do eixo (o fundo, 14 px; o prato, 20; a antena,
  10 x 8). E o `sem_orfaos` tira os planos de dentro que a forma deixou sem a placa: o corte do cone arrancado (pelo z do começo de
  cada peça) tirava as placas do anel `cone15` e deixava 13 planos de dentro dele, escuros, pendurados 7 px atrás do corte (no
  jato_medio, nenhum). Nenhum arquivo do jato_medio mudou: os 31 tipos de antes e os 10 do jato_medio continuam byte a byte (o git não
  vê diferença nos modelos, nas texturas e na partícula).
- **A ESCADA EMBUTIDA** (o acessório `escada_embutida` do nariz): as longarinas da soleira ao chão a 48 graus, 9 degraus de borracha e
  os corrimãos só na metade de fora (a porta aberta gira 1,1 rad na dobradiça da frente e fica na metade de dentro). Sem caixa, como o
  escorregador. Quem liga é `FamiliasNacionais.comEscada(parte, acabamento, tonéis, pose, chão, sorteio)`, em 50% das vezes (o plano,
  3.1: "50% das abertas"), quando: a porta 1E está aberta e inteira; o trem do nariz está de pé; o escorregador não está ligado; e **o pé
  dela fica no chão da pose** (`peForaDoChao` a menos de `PE_NO_CHAO`, 0,05 bloco). O sorteio gasta um número sempre. ⛑ 08/10/2026 (a
  revisão): o trem do nariz de pé não bastava. Com uma perna principal quebrada (a rolagem dos 3 apoios) o pé entrava 0,24 m no chão
  ou ficava 0,28 m no ar, e sentado na cauda (10,5 graus), 2,1 m no ar. **A escada e o escorregador nunca juntos** (descem da mesma
  soleira, no mesmo vão): o escorregador já ligado manda, e a escada ligada põe o escorregador nos acessórios a menos, para um sorteio
  dele que venha depois não pôr os dois; quem chama sorteia o escorregador antes (o plano, 4.1). O pé dela no chão, para quem põe
  veículos na porta não entrar nela: `FamiliasNacionais.peDaEscada` (o x de -61,3 a -24,4 px, o vão da porta em z). Nas portas abertas
  sem a escada embutida, a escada do pátio espera a decisão do dono (abaixo, "O que o dono decide").
- **As pinturas:** os 8 esquemas nacionais (NA1 a NA8) são os do `PinturasDeAviao` (a parte a); o jato regional tem as variantes que
  eles pedem (o casco 1 e 2, a deriva de 1 a 4, a nacele 1: o NacionalTest confere). A asa e o profundor ficam na cor da asa.
- **A vitrine** (`VitrineNacional`, no devilsden_dev; [[05-ferramentas-de-teste]]): `/dd aviao vitrine nacional` põe 8 cenas, cada
  uma com um esquema nacional (a cena k, o NA(k+1)): 0 o curto inteiro sem a ponta curva (a ferrugem pouca), 1 o longo com a porta
  aberta e a escada embutida (a média), 2 o longo com a porta aberta sem a escada e o escorregador (a muita), 3 o curto amassado (o
  radome rachado, a mossa e o raspado, o flap pendurado do lado direito, a carenagem aberta), 4 o curto de nariz no chão, 5 o longo
  partido em 2, 6 o curto destroçado e 7 o longo queimado. A câmera: `/dd aviao vitrine nacional ir N VISTA DIST ALT` (o literal
  "nacional" vence o argumento FAMILIA da vitrine dos aviões). O roteiro das fotos: `mods/dev/roteiros/m4a2c-nacional.txt`.
- **O AvioesBaseTest com mais de uma família** (⛑ 08/10/2026, M4A2c): o papel de cada tipo saía só do jato_medio, e a casca da cinta e
  das faixas da fuligem era o raio dele (31,5 px). Agora o papel vem de toda família registrada e a casca é a do primeiro tonel da
  família do tipo (as faixas da fuligem na proporção dela; no jato_medio nada muda). As partes b e d vão precisar do mesmo.
  **Para a integração** (⛑ 08/10/2026, a revisão do M4A2c): o `AvioesBaseTest.java` é da parte a, e esta parte mudou o `papel()`, o
  `casca()` com o `CASCAS`, o `cintas()` e o `fuligemPelaAltura()`. As partes b e d trocam o mesmo trecho, e o merge desse arquivo dá
  conflito em três versões: fique com uma versão só do `papel()` e do `casca()` (esta já serve a qualquer família) e tire as cópias
  que vierem de b e d. A linha da vitrine no `DevilsDenDev` fica colada nas que b e d acrescentam (só juntar as três). O plano (8.2)
  ainda não diz que o AvioesBaseTest com várias famílias é da parte a: quem registra é a integração (esta parte só escreve a sua
  seção do doc 13).

A prévia (o avião montado do lab, não a foto do jogo; o curto no NA1, o longo no NA6 com a escada embutida, e a porta 1E de perto):
`docs/design/fotos/m4a2c/previa-m4a2c-nacional.png`. Nada foi visto no jogo ainda (o roteiro acima).

Para gerar: `python lab/gera_carros.py aviao_jr_nariz ...` (os 9), `python lab/tipos_java.py aviao_jr_nariz ...` (as fichas, coladas
no bloco c), `python lab/veiculos/_jato_regional.py --familia` (a FamiliaJatoRegional), `--montado` (a prévia do avião montado, com
`--toneis 2|4`, `--escada 1`, `--ponta`, `--ferrugem 1..5`, `--cauda`, `--faixa`), `--textura` (a soma dos PNG) e `--medidas`.

### Medido (08/10/2026)
- **As medidas** (`asMedidasBatemComAReferencia`, o desenho dos .bbmodel no D0): o curto 31,73 x 26,36 x 9,80 m (o E175, 31,68 x 26,00
  x 9,73: +0,2%, +1,4%, +0,7%), sem a ponta curva 25,51 m de envergadura (-1,9%); o longo 36,23 m (o E190, 36,24: 0,0%). O teto, 3%.
- **A textura** (`aTexturaDaFamiliaCabeNoTetoDaParte`): **8,84 MB** (o teto da parte, 9 MB; o plano, 7.1): o nariz 1,92, a cauda
  1,68, o tonel da asa 1,44, a deriva 0,92 (as 4 variantes), cada tonel 0,72, a asa 0,70, o motor 0,41, o profundor 0,35. Para caber:
  o núcleo do motor com 32 px (a textura dele ia a 48 linhas), a carenagem da barriga em duas metades (a caixa de UV inteira pedia 86
  linhas) e o profundor com a corda de 3,1 m (com 3,4, 48 linhas). Com o jato_medio (11,87) e os 31 de antes (118,4): ~139,1 MB.
- **A escada embutida:** o pé no chão e o topo na soleira (2,5625 m), do lado de fora do casco, no vão da porta, nos 2 comprimentos.
  A regra (`aEscadaEmbutidaVaiDaSoleiraAoChaoEmMetadeDasPortasAbertas`, o 50% escrito no teste, o do plano): em 49,3% de 20 mil portas
  abertas. Nunca com a porta fechada, faltando, sem o trem do nariz, fora do nariz, com o escorregador ou junto dele sorteado depois,
  com uma perna principal quebrada ou sentado na cauda. O pé fora do chão (o curto): de rodas 0,000 bloco (no chão plano e no
  torto); com a perna esquerda quebrada -0,239, com a direita +0,282; sentado na cauda (10,5 graus, o cone encostado) +2,114. As
  provas: a regra que liga sempre, a que esquece o escorregador, a que esquece a pose e a de 30% (reprova só na frequência).
- **As tampas das formas** (`asTampasDasFormasFicamDentroDoCasco`): o fundo do cone, o prato e a antena do radar com o canto pior a
  1,41, 1,53 e 7,52 px por dentro do raio de fora do perfil (antes da revisão, o fundo a 4,99 px e o prato a 0,81 px POR FORA), e
  nenhum plano de dentro sem a placa nas formas dos 9 tipos. O perfil do teste confere com os modelos (o meio da face de fora das
  placas dos cones a até 0,001 px). As provas: o fundo com o quadrado do jato_medio, e uma placa tirada.
- **As juntas:** 120 juntas da fuselagem (2 comprimentos, 4 sementes, 3 poses) com cada canto da casca a menos de 0,01 px do par.
- **As caixas e o dono:** nenhuma caixa de duas seções se cruzando e cada célula de uma seção só, com o bloco do meio, em 12 rumos de
  rodas, de nariz no chão, de barriga, com a perna esquerda ou a direita quebrada e nas 3 poses tortas.
- **A pose pelos 3 apoios** (com as guardas): nenhum ponto do desenho a mais de 0,06 bloco dentro do chão, no plano e no torto; de nariz
  no chão o nariz desce 4,5 graus (o curto) e 3,7 (o longo); de barriga, sobe 5,0 e 4,7; com a perna esquerda quebrada, rola 3,8 (o
  longo, 3,7), e com a direita, o mesmo para o outro lado.
- **O desgaste** (os testes do AvioesBaseTest, os tetos do dono): a pele laranja do parado de 0,27 a 1,11% na pouca, de 0,92 a 2,21% na
  média e de 2,03 a 3,72% na muita, a maior mancha laranja até 19 texels (o teto, 24); a camada 4 cobre de 61 a 76% da fuselagem, a maior
  mancha de 263 a 2.587 texels; a fuligem sobe (acima das janelas de 46 a 83%, abaixo de 0 a 1%).

### O que o dono decide
- **P1, o orçamento de textura:** a família nacional mediu 8,84 MB (o teto do plano, 9; a crítica estimou ~13).
- **A soleira e a escada do pátio** (⛑ a trava de coerência, 08/10/2026): o estudo dos tipos (`docs/design/estudos/m4a2/estudo-tipos.md`,
  linhas 18 e 77) dá a soleira do E-Jet em ~2,0 a 2,3 m, abaixo da escada do pátio (2,51 a 3,79 m), e o plano (6.4) deixa o jato
  regional só com a escada parada; o manual do E190 (a tabela 2.2) dá 2,59 m. Vale o manual; a soleira daqui é 2,5625 m, dentro da faixa
  da escada do pátio. Fica para o dono (e para a parte e2): o caminhão da escada na porta 1E do jato regional nas portas abertas sem a
  escada embutida, ou só a escada parada, como o plano diz. Até ele decidir, nada no código põe a escada do pátio nessas portas (o
  `comEscada` deixa a porta aberta sem escada).
- **Quem manda na porta 1E:** proposta do agente, o escorregador já sorteado fica e a escada não liga (a evacuação); a outra leitura
  seria a escada mandar e o escorregador sair.
- **A asa e a deriva do E190:** os dois comprimentos usam a asa (26 m) e a deriva (9,75 m) da classe E175, como o jato_medio usa uma asa
  só nos 3 comprimentos; o E190 de verdade tem 28,7 m de envergadura e 10,6 m de altura. Uma asa longa seria um tipo a mais (~0,7 MB).
- **O segundo motor do jato_medio** (o plano, 3.1 e 8.3: opcional na parte c): não feito; pede um jeito de a montagem trocar o tipo do
  motor (hoje a FamiliaJatoMedio põe um só) e ~0,8 MB, e o jato_medio já está a 11,87 do teto de 12.
- **Os esquemas nacionais:** nenhum tem letra ou emblema; se algum lembrar de cara uma companhia de verdade nas fotos (o dono olha as 8
  cenas da vitrine), troca-se no `PinturasDeAviao` (da parte a).

### Onde quebra, e como se percebe
- **A escada no ar, dentro do chão ou dentro da porta:** a soleira, o eixo ou o ângulo da escada mudaram no `_jato_regional.py` sem
  gerar de novo o nariz e a `FamiliaJatoRegional`; o `aEscadaEmbutidaVaiDaSoleiraAoChaoEmMetadeDasPortasAbertas` pega. No jogo, com o
  avião avariado: quem chamou o `comEscada` passou a pose de rodas no lugar da pose de verdade (o pé é conferido na pose que chega).
- **A escada atravessada pela lona amarela:** o escorregador ligado depois por um caminho que não usa o `comExtras` (o extrasMenos
  da escada o tira); o `regraDaEscada` pega o sorteio de depois.
- **Uma aba escura na cauda arrancada ou o prato do radar fora do radome:** a forma nova do `_aviao.forma_propria` (ou uma mudada) com
  as medidas do jato_medio, ou o perfil daqui mudado sem gerar de novo o nariz e a cauda; o `asTampasDasFormasFicamDentroDoCasco` pega
  (o canto fora do raio, o plano de dentro sem a placa). Mudou o `PERFIL_NARIZ` ou o `PERFIL_CAUDA`: copie no NacionalTest (o teste
  confere que o perfil dele é o dos modelos).
- **A textura passou do teto:** uma peça nova passou de uma linha de 16 no empacotador (o `--textura` do `_jato_regional.py` diz
  qual tipo cresceu); o `aTexturaDaFamiliaCabeNoTetoDaParte` pega.
- **O AvioesBaseTest diz "sem papel em nenhuma família":** um tipo de avião no enum sem a família registrada no `FamiliasDeAviao`.
- **A cinta "fora da casca" num tipo da família nova:** a família sem tonel (a casca vem do primeiro tonel dela) ou um tonel com outra
  peça mais longe do eixo que as placas.

## As pistas de terra: os teco-tecos (M4A2g, 09/10/2026: NasPistasDeTerra, ChaoDaPistaDeTerra)

O pedido do dono, de 08/10/2026 ([[../design/01-capitulo-1-ambientacao]], "Os ajustes vistos pelo dono, e o pedido do M4A2"): "Sim,
pistas de terra", perto de algumas cidades sem aeroporto, "com 1 a 3 teco-tecos e um hangarzinho". A pista (o sítio, a planta, o chão,
o hangarzinho e a mobília) é do mod Ruínas ([[12-os-aeroportos]], "As pistas de terra"); aqui, os aviões dela. ⚑ Tudo é proposta do
agente; nada foi visto no jogo nesta parte.

### Como funciona
- **As cenas são as dos aeroportos** (`CenasDosAvioes`), numa mesa nova sem a planta do aeroporto (o construtor de fora do aeroporto do
  `Avioes.Mesa`: o chão dado, a semente com o sal de quem pede, o estado da pista, a cidade): o avião do PÁTIO é o da aviação geral
  (Cena.AVIACAO_GERAL: D0 amarrado, D1 de nariz no chão, de perna quebrada, sentado na cauda ou com o motor caído, D2 o capotado pelo
  vento ou o partido), o do HANGARZINHO (Cena.HANGAR, pelo desenho dele; no desabado, o esmagado com os escombros do teto) e o da PISTA
  (Cena.PISTA: o que se acidentou no pouso, D1 a D3). Só o teco-teco (o triciclo 45%, o de bequilha, de nariz para cima, 55%) e o bimotor
  (30% dos aviões).
- **Quantos** (`NasPistasDeTerra.QUANTOS`): nenhum (a pista vazia) 25%, 1 35%, 2 25%, 3 15%; os lugares escolhidos sem repetir pelo peso
  (o do pátio 1, o hangarzinho 0,6, a pista 0,5). Os graus: o pátio D0 55, D1 30, D2 15; o hangarzinho D0 70, D1 30; a pista D1 30, D2 45,
  D3 25 (o D2 e o D3 vezes 1,5 menos o estado da pista); o fogo no D2 e no D3 do pátio (10%), da pista (20%) e no esmagado (30%). O avião
  do hangarzinho que não cabe nele (o desenho tem os tambores, os pneus e o entulho) vai para o primeiro lugar do pátio que não sorteou
  avião ("hangar_para_o_patio" na contagem).
- **Os lugares** são os da planta da pista: o hangarzinho onde o arranjo do sítio o pôs (num canto sorteado do pátio ou do outro lado
  da pista: aqui nada muda) e os do pátio em pontos sorteados, longe do hangar e uns dos outros (nenhuma fileira de gabarito: "nada com
  cara de padrão", [[12-os-aeroportos]], "A planta").
- **O chão** (`ChaoDaPistaDeTerra`, filho do `ChaoDosAvioes`: o construtor sem a planta do aeroporto, e a classe deixou de ser final): a
  coluna pela conta da planta da pista (`PlantaDaPista.chaoDoAviao`, as duas hipóteses de bioma; no lote, o piso do hangarzinho), o firme
  sem objeto, o proibido (o que a conta não sabe e o lote, menos o hangar do avião), a mobília com a altura (a biruta e a manga, os
  postes, os pneus, os tambores e o estrado). Onde a conta não sabe (a mistura, a trilha, o mundo em volta), a altura é uma PAREDE de 48
  acima de H: nenhum pedaço do desenho fica por cima do chão que a conta não sabe (o destroço da pista que passava da beira da faixa
  ficava no ar sobre a mistura; o aeroporto não precisa: a cerca é mobília e fecha o chão dele).
- **O fogo** queima o chão firme do núcleo fora do lote e da duna (o chão queimado na terra; no esmagado, o concreto queimado no piso
  do hangarzinho).
- **No mundo:** o `Estacionar` soma os aviões das pistas aos dos aeroportos (`NasPistasDeTerra.somar`, uma linha), e põe tudo no mesmo
  laço (as seções pelo grupo, as peças, o chão queimado e os miúdos por último).
- **Os sorteios:** o sal **0xCA77_0022** (`NasPistasDeTerra.SAL_PISTAS`: quantos, quais lugares e cada lugar o dele, pela semente da pista
  misturada); a ficha e os destroços pelos sais de sempre. ⛑ 09/10/2026, a integração: era o 0xCA77_0020, o mesmo da cena das quedas
  (`Quedas.SAL_CENA`: as duas partes pegaram o primeiro livre em paralelo; as sementes são outras, mas a regra é um sal por sorteio); as
  quedas ficaram com o 0020 e o 0021, e o `NasPistasDeTerraTest.osSaisDosAvioesNaoSeRepetem` confere os sais dos aviões. Livres no
  Carros: de 0xCA77_0018 a 001F e de 0023 a 002F. Tudo é calculado uma vez por pista e guardado (o mapa recomeça inteiro ao passar de 256 pistas, como o dos
  aeroportos; "get, calcular fora, putIfAbsent"); cada chunk põe só o que tem célula nele.
- **A câmera e a contagem:** `/dd pista ir aviao INDICE VISTA DIST ALT` e `/dd pista contar RAIO NOME` (o `IrNaPista`, com o vão no mundo
  debaixo dos apoios); desde a integração, as câmeras por jeito (`amarrado`: o D0 do pátio; `nariz_no_chao`; `capotado`) e a pista
  `vazia`; o roteiro `mods/dev/roteiros/m4a2g-pistas.txt`, e o das quedas e das pistas juntas, `mods/dev/roteiros/m4a2-fg.txt`.

### Medido (na conta, 09/10/2026: o NasPistasDeTerraTest)
Em 80 pistas sintéticas (o `Pistas.montar`, num mundo vazio, o chão plano: os eixos, os tamanhos, os lados, os hangares e o arranjo
sorteados: o hangarzinho do outro lado da pista em 20%, os recuos no pátio; a mobília e os lugares da planta, com a chance de cada peça)
e nas pistas do mundo de teste do ComposicoesTest (o Rodovias de verdade). Medido de novo em 09/10/2026, depois da revisão (a mobília
como chance por pista, o hangar e os lugares do pátio sorteados), e de novo na integração do M4A2f e g (09/10/2026: o sal das pistas
passou a 0xCA77_0022, e os sorteios dos aviões de cada pista são outros; a planta da pista não mudou):
- **Os aviões:** 84 sorteados, 79 postos (94%); 29 pistas vazias (36%; a chance 25%: a 2,3 desvios padrão, dentro dos 3 do teste; com
  o sal de antes, 20, 25%); por pista, 0: 29, 1: 31, 2: 12, 3: 8; o teco-teco triciclo 21, o de bequilha 38, o bimotor 20. As cenas: o
  pátio D0 25, D1 15, D2 9; o hangarzinho 9 (3 com fogo, 7 esmagados); a pista D1 3, D2 8, D3 10 (7 com fogo). Os jeitos: inteiro 25,
  perna quebrada 14, destroçado 10, partido 9, capotado 8, esmagado 7, nariz no chão 5, motor caído 1. Dos 19 aviões sorteados para o
  hangarzinho, 9 couberam nele; dos 10 que não couberam ("hangar_cheio": os tambores, os pneus e o entulho do desenho), 5 foram para o
  pátio e 5 ficaram de fora (nenhum lugar do pátio livre: todos com avião, ou a planta sem eles). Antes da integração (o sal de antes):
  98 sorteados, 92 postos; dos 25 do hangarzinho, 9 couberam, 10 foram para o pátio e 6 ficaram de fora.
- **O contrato** (as conferências do AvioesTest, com a altura de verdade da pista): 287 objetos (350 com o sal de antes), um dono por
  célula, o bloco do meio em todos, nenhuma listra; nada encostado, nem na mobília da pista; nada no lote (menos o avião do hangarzinho,
  fora do desenho dele), fora do núcleo nem dentro do chão; o ponto mais baixo do desenho de cada grupo e de cada peça encosta no chão
  firme; os apoios no chão; 10 fogos com 645 colunas queimadas, todas no chão firme do núcleo.
- **A ordem dos chunks:** no mundo de teste (3 pistas, 3 aviões, 920 chunks, 14 coisas postas, desde a metade das pistas do dono,
  09/10/2026: as 3 primeiras pistas do mundo são outras; antes, 3 pistas, 5 aviões, 1.068 chunks e 23 coisas), as pistas pedidas
  chunk a chunk numa ordem embaralhada (numa instância nova, o guardado esquecido) põem o mesmo em cada chunk; a conta dá o mesmo duas
  vezes.
- **O custo:** de 13 a 43 ms por pista (12,7 no build inteiro, 42,9 com as classes de teste do f e do g sozinhas, a JVM fria; antes da
  integração, 14 e 52) (o teto do teste, 300).
- **Os sais dos aviões** (o `osSaisDosAvioesNaoSeRepetem`, desde a integração): os 8 do M4A2 (as cenas, a ficha, os destroços, a
  aviação geral, a escada embutida, a cena e os montes das quedas, as pistas), nenhum repetido; com o sal de antes das pistas, 1.

Os testes falham de verdade (a prova no código): o chão de verdade meio bloco abaixo (tudo flutua), a caixa de um avião na mobília (encosta),
uma seção repetida (dois donos), o que um chunk põe trocado com o do seguinte (a ordem). Antes da PAREDE, o teste do contrato pegou o
destroço da pista por cima da mistura ("em cima do chão que a conta não sabe").

### O que o dono decide
- **Quantas pistas: decidido pelo dono em 09/10/2026** ("Menos pistas", a metade: ~1 em cada 20 cidades sem aeroporto, ~80 por mundo;
  [[../design/01-capitulo-1-ambientacao]], "As pistas de terra e as quedas vistas pelo dono"; as chances e a medida em
  [[12-os-aeroportos]], "As pistas de terra"). Daqui, nada mudou: as pistas que ficaram são as de antes (o dado abaixo da chance nova), e
  os aviões de cada uma, os mesmos (as 80 pistas sintéticas do teste dão o mesmo).
- Quantos aviões por pista e a pista vazia (25%), o teco-teco de bequilha mais que o triciclo, e as cenas (o amarrado, o capotado pelo
  vento, o acidente no pouso): proposta do agente, a foto decide.

### Onde quebra, e como se percebe
- **Um avião sobre a mistura ou a trilha, no ar ou dentro do chão:** a PAREDE do `ChaoDaPistaDeTerra` saiu, ou o `chaoDoAviao` da planta
  passou a responder fora do núcleo; o `NasPistasDeTerraTest.oContratoDosAvioesNaPista` pega.
- **Um avião dentro de um tambor, da biruta ou de um poste:** a mobília do `ChaoDaPistaDeTerra` deixou de ver um objeto (o estrado, a manga
  da biruta); o mesmo teste pega (os encostos).
- **Um teco-teco a mais no pátio, em cima de outro:** o avião do hangarzinho que não coube tomou um lugar que já tinha avião (o `tomado`
  e o `livreNoPatio`); o contrato pega (as células de dois donos).
- **A parte f e esta mexendo no mesmo lugar:** as duas abrem o `ChaoDosAvioes` e o `Avioes.Mesa` para o chão de fora do aeroporto.
  Resolvido na junção (09/10/2026): um jeito só para o chão, o construtor sem a planta do `ChaoDosAvioes` (`ChaoDosAvioes(int h)`), de
  que o `ChaoDasQuedas` e o `ChaoDaPistaDeTerra` são filhos; a `Avioes.Mesa` tem dois construtores de fora do aeroporto, um de cada
  (a queda: a classe da pintura e a cor dadas, sem desenhos; a pista: o estado, a cidade e os desenhos do hangarzinho). Um terceiro
  chão de fora do aeroporto herda do mesmo jeito.
- **Dois sorteios com o mesmo sal** (a parte f e esta pegaram o 0xCA77_0020 em paralelo; a integração deu o 0x0022 às pistas): o
  `osSaisDosAvioesNaoSeRepetem` reprova o sal repetido entre os do M4A2; um sal novo entra na lista dele.

## A integração do M4A2 (08/10/2026: as partes b, c, d e e2 juntas)

As quatro partes correram em paralelo em cima da M4A2a, e cada uma passou no build sozinha; juntas, o build caía: as cenas da e2
foram feitas quando só o jato_medio existia (a família que faltava caía nele), e com as famílias de verdade os pequenos pediam o que
o jato não tem. **O que mudou na integração** (proposta do agente, como o resto; a palavra final é a foto no jogo):
- **Os 3 apoios das rodas de toda família** (`FamiliaDeAviao.RODAS` e `apoiosDeRodas`: a "roda_nariz" e as principais, que toda
  família declara; o erro sai com o nome se faltar um): as cenas pegavam os apoios com o y no chão do D0 (y < 0,5), e a bequilha do
  teco-teco (a roda da cauda a 16,4 px) ficava com 2; a pose pelos 3 apoios lia o terceiro fora da lista (o AvioesTest caía no
  @BeforeAll, "Index 2 out of bounds for length 2"). **O contrato da pose** (`PoseNosApoios.resolver` e `resolverPontos`): 3 apoios
  diferentes, nenhum entre os ausentes; fora disso, o erro diz o que veio. `FamiliaDeAviao.deBequilha`: a "roda_nariz" atrás das
  principais.
- **O D1 de cada família** (`CenasDosAvioes.noJeito`): o NARIZ NO CHÃO pede o trem do nariz na frente (a bequilha não tem); a PERNA
  QUEBRADA é a do tonel da asa (o jato, o turbo-hélice, o bimotor) ou, na bequilha, o "trem_quebrado" da cabine, só a esquerda (o
  cavalo-de-pau: `Intermunicipais.quebraAPernaEsquerdaNaCabine`); o triciclo não tem; SENTADO NA CAUDA pede o trem do nariz na frente;
  o MOTOR CAÍDO, um motor do lado.
- **O intermunicipal nas cenas** (`CenasDosAvioes.ficha` e `acabamento`): o teco-teco e o bimotor com as pinturas PARTICULARES
  (`Intermunicipais.escolherParticular`, `cores` e `varianteDaParte`: a mesma conta do acabamento da parte b; o nome da pintura no
  resumo é P1 a P12), o turbo-hélice com as das companhias; as VARIAÇÕES do intermunicipal por cima (`Intermunicipais.acabamento`: a
  HÉLICE inteira, torta ou que falta, de cada motor e da cabine do teco-teco, a polaina, os tanques, a porta do pequeno, a lona rasgada,
  a escada do turbo-hélice no D0); as formas dele mandam na zona delas. Sem isso, a Montagem monta o avião sem hélice (a hélice é o
  acessório que o acabamento liga), e todo pequeno do aeroporto saía sem ela. **O acabamento coerente em toda cena**
  (`CenasDosAvioes.coerente`, o `Intermunicipais.coerente` depois da última mudança, no avião de rodas, nos grupos do partido e na seção
  solta): a polaina sai com o trem inteiro, a hélice do teco-teco com o capô arrancado; a seção solta guarda a hélice e os tanques (a
  que faltava continua faltando: antes, todo motor solto saía sem a hélice). A cena que tira o trem tira a escada (a do turbo-hélice e
  a embutida).
- **Os pequenos** (as `Avioes.PEQUENAS`): o D2 é o **CAPOTADO** em metade das vezes (`CenasDosAvioes.capotado`, `CAPOTADO` 50%: o
  avião inteiro de rodas para cima no topo das asas e da deriva, a faixa CAPOTADO, o teto da cabine afundado e a hélice torta; o
  pilonado não, ele pede o chão mole), antes do partido; a fuselagem do partido vai da frente para trás pelo z (nos pequenos, a asa
  inteira vem antes da cabine na lista da família); e **sem as peças soltas** (`semPecas`: a roda de 1,1 m, a porta com o escorregador,
  as poltronas de 3 e o contêiner são de avião de linha; os pequenos ficam com os miúdos e as seções deles).
- **A escada embutida do jato regional nas cenas** (`CenasDosAvioes.escadaEmbutida`, o `FamiliasNacionais.comEscada` da parte c na
  pose final do avião de rodas; o sal 0xCA77_0017, `Avioes.SAL_ESCADA`): em metade das portas 1E abertas, com o trem do nariz de pé,
  sem o escorregador e com o pé no chão; liga só se o desenho do avião continua encostado como estava. Antes, as cenas nunca a ligavam.
- **O que desce ao chão sem a caixa da colisão** (o escorregador e a escada embutida: `CenasDosAvioes.semCaixa`, a CAIXA LIVRE dos
  cubos desenhados deles): nada se põe ali (as peças e os outros aviões, pelo `Avioes.encostaNaCaixa` e pela mesa; os veículos do
  pátio, pela `Avioes.Plano.caixasDasPosicoes`, que o NoAeroporto lê); e, desde a revisão (abaixo), ela mesma não desce sobre o que
  já está na mesa. Antes, a fila de bagagem podia parar dentro da lona e da escada. A escada do pátio continua fora das famílias de
  escada embutida e da porta aberta (o `NoAeroporto.lancaDaPorta`).
- **A taxiway tenta como a posição** (`Avioes.tentativas`: a família sorteada, sem a ponta, e a reserva): o jato_largo de 60 m não
  cabe na maioria das taxiways (a asa no pátio ou num lote); com o jato_medio só, cabiam 13 de 21, e com as famílias de verdade, sem
  as tentativas, 11.
- **Os testes que leem os arquivos do repositório** (o `_aviao.py`, o `_jato_largo.py`, o código do cliente da via, as tabelas de loot
  e os blockstates das placas) trocam o CRLF por LF: no checkout principal o git escreve CRLF (`core.autocrlf`), e o
  `InternacionalTest.oInteriorFicaDentroDaCasca` procurava "))\n". Os que leem JSON pelo `JsonParser` não dependem da quebra.
- **A memória dos testes do mod Carros** (o "Gradle Test Executor ... OutOfMemoryError" no meio do NoAeroportoTest): o executor dos
  testes tinha o padrão do Gradle, 512 MB, e as classes seguravam o que leram até o fim (a classe fica carregada até o último teste do
  mod). Agora soltam no `@AfterAll` (como as das Ruínas): o ComposicoesTest os 5 mundos e os vistos (e o `Composicoes.esquecer`), o
  PaleteirasTest os mundos, os terminais e os mercados (e o `Paleteiras.esquecer`), o VagoesDoMetroTest as cidades (e o
  `VagoesDoMetro.esquecer`), o NoAeroportoTest também os desenhos (`CenasDosAvioes.soltar` e `DesenhoDoModelo.soltar`), o
  IntermunicipalTest os acessórios; e o `mods/carros/build.gradle` dá ao executor 1.536 MB (o porquê e a medida estão lá: "Medido", abaixo).
  Desde a integração da onda 1 da decoração parte 3 (18/10/2026), 2.560 MB: com as 5 frentes juntas, o executor de 1.536 MB caiu sem
  memória nas 3 últimas das 42 classes (o TrensTest, o VagoesDoMetroTest e o VariacoesTest, que sozinhas passam); quem segura memória
  entre as classes fica para investigar.
- **O AvioesBaseTest com as seis famílias**: o `papel()` de uma versão só (por família registrada), o `CASCAS` com a casca de cada uma
  (o jato médio, o turbo-hélice, o jato regional e o largo; o teco-teco e o bimotor `NENHUMA`), e toda família registrada tem a linha
  dela (a nova que esquecer reprova pelo nome).

### A revisão da integração (09/10/2026)
A revisão achou quatro defeitos que os testes deixavam passar; cada um tem agora o teste que cai sem a correção (medido: tirada a
correção, o teste cai). Proposta do agente, como o resto:
- **O pneu murcho e o que desce até o chão** (`CenasDosAvioes.desceAbaixoDoAro`, na `ficha`): o murcho sobe o apoio da roda `MURCHO`
  (1,5 px; o avião desce isso, e as guardas abaixo dele saem), e o que a ficha liga abaixo do aro entrava no chão: o `deRodas` recusava
  o avião em todo deslize ("desenho_abaixo_dos_apoios"). Na pista de 10 aeroportos sintéticos, o turbo-hélice com a escada e o murcho
  coube 0 de 30 vezes, a bequilha com a polaina e o murcho 0 de 22 (com o pneu cheio, todos); na posição e na taxiway, as tentativas
  punham o jato_medio no lugar sem avisar (~17% dos turbo-hélices da posição), e no hangar e na aviação geral o lugar ficava vazio.
  Agora o pneu fica **cheio** quando algo do que a ficha liga além da montagem (as variações do intermunicipal; o escorregador e a
  escada embutida da porta aberta) fica abaixo do aro na pose de rodas da família no chão plano (a da bequilha, de nariz para cima).
  O ponto mais baixo de cada acessório, nos modelos: a escada do turbo-hélice 0,06 px, a escada embutida do jato regional 0,20, o
  escorregador dele 0,74, a polaina 1,50 (no triciclo, de nível, encosta; na bequilha desce abaixo), o escorregador do jato médio 2,01
  e o do largo 2,67; a hélice e os tanques ficam bem acima. Com isso, o jato regional de porta aberta fica de pneu cheio, e a escada
  embutida liga em metade dessas portas (antes, o murcho tirava o pé dela do chão em 55% delas). O
  `AvioesTest.oPneuMurchoNaoDeixaNenhumaFamiliaDeFora` mede o D0 de cada família e comprimento na pista (o piso, `PISO_DO_D0`, 90%;
  medido: 37 ou 38 de 38 em todas, e o murcho sai em todas) e prova com o murcho forçado; sem a regra, o turbo-hélice cabe 27 de 38 e
  a bequilha 31 de 38.
- **A porta da cena é a da família** (`CenasDosAvioes.parteDaPorta`, `ladoDaPorta` e `portaDaCena`): a porta aberta, o escorregador e
  a porta caída das cenas eram sempre os do nariz; no turbo-hélice a soleira (`FamiliaDeAviao.porta`) é a porta de trás, na cauda, e a
  peça da porta caía ao pé dela com a porta da frente (a de carga) faltando, às vezes com o escorregador, que ele não tem; o resumo
  dizia a porta aberta pela do nariz. Agora a porta da cena é a da parte que passa pela soleira (a de portas, se mais de uma: a asa
  alta do teco-teco também passa ali), no lado dela; só a que o tipo abre (`TipoDeCarro.portas`, a regra da Frota: a de trás do
  turbo-hélice tem 0, ela desce como a escada) e fora das famílias do intermunicipal (a porta delas é das variações). As partes da
  porta: o nariz nos jatos, a cabine no teco-teco e no bimotor, a cauda no turbo-hélice; no turbo-hélice a cena não abre nem derruba
  porta nenhuma (a de trás é a escada das variações, no D0). A peça da porta caída leva o escorregador só na família que o tem, e o
  resumo lê a porta da família (`portaAberta`). O `AvioesTest.aPortaDaCenaEADaFamilia` confere a parte de cada família (a soleira nela
  e o grupo da porta no desenho), toda porta aberta ou faltando dos 60 aeroportos (80, todas na parte da porta), 300 fichas do
  turbo-hélice sem a porta da cena e 75 portas caídas dos jatos ao pé da soleira; as provas: o nariz do turbo-hélice não passa pela
  soleira, e a porta faltando nele reprova.
- **A caixa livre nos dois sentidos** (`Avioes.livreEncosta` e `livresDoLote`, no `caber` do avião e no `por`): só o que vinha depois
  via a caixa livre do escorregador e da escada embutida, e o escorregador podia descer sobre a peça ou a seção de um avião já posto
  (nos 60 aeroportos não aconteceu: são 2 escorregadores). Agora ela não desce sobre nada da mesa (a FOLGA) nem da mobília alta (a
  0,05, a regra do `confere`): o escorregador recusa o avião ("escorregador_encosta", "escorregador_na_mobilia"), e a escada embutida
  fica recolhida (`escadaEmbutida`).
- **As provas pelo código de produção** (`AvioesTest.aCaixaLivreRecusaAPecaOVeiculoEOQueJaEstaNaMesa`): as de antes só mostravam que
  o detector do teste funciona (tirada a caixa livre do lote e das `caixasDasPosicoes`, o AvioesTest e o NoAeroportoTest passavam
  igual). Agora o jato médio com o escorregador e o jato regional com a escada embutida, numa posição: a peça pedida
  (`CenasDosAvioes.peca`) no pé deles é recusada, e o veículo do pátio ali encosta (`NoAeroporto.encostaNosAvioes`, a conta do pátio,
  nas `caixasDasPosicoes`); sem a caixa livre, a peça cabe e o veículo não encosta; com uma caixa já na mesa no pé deles, o avião do
  escorregador fica de fora e a escada fica recolhida. Medido: tirado o `l.semCaixa.add`, o `c.add(livre)` das `caixasDasPosicoes`
  ou o `livresDoLote`, o teste cai, cada um na sua conferência.

### Medido (na conta, 08/10/2026; refeito na revisão, 09/10/2026; o build inteiro)
O build inteiro (os 6 mods, todos os testes) passa. O AvioesTest (21 testes: os 15 de antes, os 3 da integração e os 3 da revisão)
nos 60 aeroportos sintéticos, com as seis famílias (entre parênteses, o que a revisão mudou: o pneu cheio do que desce até o chão
devolveu aos aeroportos os turbo-hélices e as bequilhas que nunca cabiam):
- **Os aviões:** 306 nos 60 (eram 239 com o jato_medio só; 302 antes da revisão): o jato médio 99 (103), o jato largo 55, o jato
  regional 47, o teco-teco 45 (42), o turbo-hélice 43 (38) e o bimotor 17; na posição 166 (165), na aviação geral 44 (41; era 0 sem as
  famílias pequenas), no hangar 35 (era 19), na taxiway 18, fora da pista 17, na pista 15, no acidente 11. Por grau: D0 156 (6 com
  fogo), D1 88 (5), D2 46 (8), D3 16 (6). Os jeitos novos: a aviação geral com 23 parados (20), 13 de perna quebrada (o cavalo-de-pau
  da bequilha entre eles), 3 de nariz no chão, 3 partidos e 2 capotados; o hangar com 1 esmagado capotado.
- **As chances:** couberam a posição 166 de 170 (165), o acidente 11 de 12, a aviação geral 44 de 45 (41), a pista 15 de 15, fora
  dela 17 de 17, a taxiway 15 de 21 (11 sem as tentativas da posição) e o hangar 31 de 61 (era 19); as recusas
  "desenho_abaixo_dos_apoios" 21.
- **O contrato:** 4.181 objetos, um dono por célula, o bloco do meio em todos, nenhuma listra; nada encostado, nada na mobília nem na
  cerca; os 1.145 grupos e peças com o ponto mais baixo do desenho de -0,020 a 0,000 do chão; os 753 apoios de rodas no chão.
- **A variedade:** 106 cenas, a maior com 9,8% (a posição D0 do jato médio de 2 tonéis); a pintura e o estado repetidos no mesmo
  aeroporto, 9 pares contra 20,4 ± 14,0; as particulares (P1 a P12) de 3 a 8 aviões cada.
- **O intermunicipal:** nenhum pequeno com a pintura de companhia nem o contrário; as seções com a hélice 127 (114), sem ela 35 (a que
  falta e o capô arrancado); nenhuma polaina sem o trem inteiro, nenhuma hélice com o capô arrancado.
- **O D0 de cada família na pista** (o piso 90%): 37 ou 38 de 38 em toda família e comprimento, com o pneu murcho em todas (de 12 de
  38 no turbo-hélice a 22 de 38 no jato médio). **A porta da família:** 80 portas abertas ou faltando nos 60 aeroportos, todas na parte da
  porta; 75 portas caídas dos jatos (forçadas) ao pé da soleira.
- **A escada embutida:** nos 200 jatos regionais de rodas com a porta 1E aberta da conferência, 187 couberam e 91 com a escada (48,7%;
  a chance 50%), todos com o contrato inteiro; nos 60 aeroportos, 2 escorregadores e nenhuma escada (a porta aberta é 30% do parado, e
  as poses avariadas tiram o pé do chão), nada dentro deles; pelo código de produção, a peça e o veículo no pé do escorregador e da
  escada são recusados, e a caixa já na mesa segura os dois. No pátio (o NoAeroportoTest): 1.957 seções e peças, nenhum veículo
  encostado, numa célula, no escorregador ou na escada; 1 escada na porta nos 24 aeroportos (eram 5: as posições têm agora o jato
  regional e o turbo-hélice, de escada embutida, e o jato largo, de soleira alta) e 11 nos 150 sintéticos (eram 20), nenhuma das 92
  portas abertas (eram 118: o turbo-hélice não abre mais a porta da frente).
- **A cauda de pé:** 181 de 320 destroçados das famílias com a deriva à parte (56,6%; a chance 60% ± 8,2).
- **O custo:** a conta de um aeroporto, quente, 62,6 ms em média no build inteiro (a mediana 40,7, o pior 376; o teto do teste, 300
  de média); 71,7 com o teste sozinho antes da revisão, 52,0 com o jato_medio só.
- **A memória dos testes:** o maior conjunto vivo, pelo log do coletor (o que sobra depois das coletas mistas do G1), ~520 MB no
  AvioesTest, ~500 no NoAeroportoTest e ~490 no AvioesBaseTest; com o padrão de 512 MB o executor caía; com 768 MB as 17 classes do mod
  passam (2,4 s de pausas do coletor); o `mods/carros/build.gradle` põe 1.536 MB.
- **Os 31 tipos de antes e o jato médio:** nenhum arquivo deles mudou nas quatro partes nem na integração (o git, do commit antes da
  parte b até aqui); o sha256 dos 31 (os 31 `.bbmodel` sem o `\r` e os 209 PNG, na ordem das pastas e dos nomes) b461c363…e93d, o
  mesmo no checkout principal. Nenhum id de registro repetido (os blocos do mod Carros: o carro, a parte, a mala e a chapa retorcida).

### O roteiro das fotos
`mods/dev/roteiros/m4a2-integracao.txt` (num mundo NOVO, teste_m4r, a semente 20261003): as quatro vitrines lado a lado (o jato médio
em (-1200, -4600), o intermunicipal em (-1200, -4420), o nacional em (-1200, -4260) e o internacional em (-1200, -4080)) e as cenas nos
aeroportos (`/dd aviao ir CENA`), com a contagem antes e no fim. As câmeras que podem não achar nada perto do começo (o esmagado, o
hangar 1, a aviação geral 1, a pista, fora da pista e o acidente 1) estão no começo do roteiro; o "ir" que não acha diz "só há N
aviões" e a câmera fica onde estava.

### O que o dono decide (o que as partes deixaram, juntado)
- **O queimado** (a parte a: o dono vê a prévia ou as fotos antes de a e2 usar o fogo): as cenas já ligam o fogo; o roteiro da
  integração fotografa o fogo das cenas.
- **P1, a textura:** as partes mediram 11,87 (o jato médio) + 12,78 (o intermunicipal) + 8,84 (o nacional) + 15,77 (o internacional) +
  2,39 (as peças) = ~51,7 MB, contra os 60 que o plano pede ao dono; o turbo-hélice passa 0,40 MB do teto da família dele (a parte b).
- **A escada do pátio na porta aberta do jato regional** (a parte c) e **o nariz enterrado fora da pista** (a parte e2) continuam
  esperando o dono; o capotado e o fim das peças soltas nos pequenos são proposta da integração.

### Onde quebra, e como se percebe
- **"Index 2 out of bounds" ou "a pose pelos 3 apoios pede 3 apoios"**: uma cena pediu os apoios de outro jeito (a lista pelo y das
  rodas, uma família sem a "roda_nariz" ou as principais); use o `FamiliaDeAviao.apoiosDeRodas`. O
  `AvioesTest.osApoiosDasRodasDeTodaFamiliaEOContratoDaPose` pega (a prova: a regra de antes dá 2 na bequilha).
- **Um pequeno sem hélice no aeroporto (ou com a hélice e o capô arrancado), pintado como companhia:** a cena montou sem as variações
  do intermunicipal ou sem o coerente; o `AvioesTest.oIntermunicipalNasCenasTemAPinturaParticularEAHelice` pega (a prova: o plano
  sem a hélice).
- **Uma peça, um avião ou um veículo do pátio dentro do escorregador ou da escada embutida:** a caixa livre saiu do lote, das
  `caixasDasPosicoes` ou do `livresDoLote`; o `AvioesTest.aCaixaLivreRecusaAPecaOVeiculoEOQueJaEstaNaMesa` pega pelo código de
  produção, e o `AvioesTest.oEscorregadorEAEscadaEmbutidaFicamLivres` e o `NoAeroportoTest` (os veículos contra os aviões), pelos
  pontos do desenho.
- **O turbo-hélice ou a bequilha somem das cenas (o jato_medio no lugar deles), ou "desenho_abaixo_dos_apoios" cresce na contagem:**
  algo que a ficha liga desce abaixo do aro com o pneu murcho (um acessório novo que o `desceAbaixoDoAro` não conhece: ele olha as
  variações, o escorregador e a escada embutida); o `AvioesTest.oPneuMurchoNaoDeixaNenhumaFamiliaDeFora` pega (o piso de cada família).
- **A porta caída longe da porta, ou a porta aberta na seção errada:** a família nova com a soleira numa parte sem a porta no desenho;
  o `AvioesTest.aPortaDaCenaEADaFamilia` pega (a soleira na parte e o grupo da porta no lado dela).
- **A escada embutida nunca liga, ou liga no ar:** a cena perdeu o `escadaEmbutida`, ou o pé passou do chão; o mesmo teste mede (a
  escada em metade das portas abertas, a ±3σ, e o plano com todas as conferências).
- **"Gradle Test Executor ... OutOfMemoryError":** uma classe de teste nova segura o que leu (o mundo, as plantas, os desenhos) sem o
  `@AfterAll`, ou o executor voltou ao padrão de 512 MB, ou o que as classes de antes deixam vivo somou (a integração da onda 1 da
  decoração parte 3: as 3 últimas classes passam sozinhas; o executor foi a 2.560 MB).
- **Um teste que lê um arquivo do repositório falha só no checkout principal:** a quebra de linha (o CRLF do git); troque o "\r\n"
  por "\n" na leitura.

## A integração do M4A2f e g (09/10/2026: os aviões caídos fora dos aeroportos e as pistas de terra juntos)

As duas partes correram em paralelo em cima da integração do M4A2, e cada uma passou no build sozinha; a junção (o merge) só juntou
acréscimos vizinhos (os dois construtores de fora do aeroporto da `Avioes.Mesa`, o construtor sem a planta do `ChaoDosAvioes`, o
`Estacionar`, o `Rodovias` e o `DevilsDenDev`). **O que mudou na integração** (proposta do agente, como o resto):
- **A queda foge da pista de terra** (nas Ruínas: [[12-os-aeroportos]], "As quedas de avião fora do aeroporto", "Longe de quê"): a
  `QuedasDoMundo` lê o `Pistas.sitio` (o nível 1,5; a pista nunca lê as quedas) e fica a 64 (H1) ou 200 (H2) do chão da pista e das
  trilhas dela. Nos mundos de teste das Ruínas, 1 de 62 quedas caía numa pista (a 21,0 do chão dela); agora ela vai para o lugar
  seguinte. As cenas daqui não mudam (o QuedasTest dá o mesmo).
- **O sal das pistas:** 0xCA77_0022 (era o 0x0020, o da cena das quedas); os aviões de cada pista são outros sorteios (a medida da parte g,
  refeita: "As pistas de terra: os teco-tecos", "Medido").
- **As câmeras das fotos** (`IrNaQueda` e `IrNaPista`, [[05-ferramentas-de-teste]]): a `queimada` (a queda com fogo) do `/dd aviao ir`; o
  `amarrado` (o D0 do pátio), o `nariz_no_chao`, o `capotado` e a pista `vazia` do `/dd pista ir`.
- **O roteiro das fotos:** `mods/dev/roteiros/m4a2-fg.txt` (num mundo NOVO, teste_m4s, a semente 20261003): as contagens no começo e no
  fim (o `/dd aviao contar`, com as quedas, e o `/dd pista contar`); as quedas (a H1 na linha da pista; a H2 no ermo; o campo de
  destroços, a barriga, o nariz cravado e a cauda de pé, de cima e de lado; uma queimada) e as pistas de terra (a pista de cima e de
  lado, o hangarzinho, a biruta, o amarrado, o de nariz no chão, o capotado e uma pista vazia). As câmeras que podem não achar nada
  perto do começo estão no começo do roteiro (a H1, a cauda de pé, o capotado e o de nariz no chão das pistas).
- **Nada foi visto no jogo** nas duas partes: as fotos são o passo seguinte, e o dono decide pelo que estiver nelas ("O que o dono
  decide" de cada parte, aqui e em [[12-os-aeroportos]]).
- **A medida do jogo e a regra dos assentos** (09/10/2026; ⚑ proposta do agente): o integrador rodou o roteiro no mundo teste_m4s e
  a regra do chão das Ruínas deixou 5 de 8 quedas sem lugar, e as achadas eram todas de teco-teco (os jatos quase nunca achavam o
  corredor plano). A regra virou a dos assentos ([[12-os-aeroportos]], "O chão" e "Medido no jogo"): o campo segue o chão e só o
  assento do destroço principal é plano; no relevo dos testes, ~96% das quedas do ermo e ~87% das da aproximação acham lugar, de todo
  porte e todo tipo, e as cenas daqui cabem nelas (o "Medido no relevo" acima). O roteiro `m4a2-fg.txt` foi refeito: a medida primeiro
  (o `/dd aviao quedas 32000`, sem visitar), e as fotos em dois lugares só (a queda de jato mais perto e a da aproximação mais perto
  dali), num mundo novo (teste_m4t); as fotos das pistas de terra ficam no `m4a2g-pistas.txt`.
- **A segunda medida do jogo e o teto do campo** (09/10/2026; ⚑ proposta do agente): no teste_m4t, o `/dd aviao quedas 32000 ... corte`
  achou 12 de 15 quedas, e o campo de uma queda de teco-teco cortou 14 (a vala de paredes de pedra das fotos do teste_m4s). Nas Ruínas, o
  campo ganhou o teto de 3 em cada coluna ([[12-os-aeroportos]], "O chão" e "Medido no jogo"); daqui, nada mudou nas cenas (o topo vem
  da mesma conta), e elas cabem do mesmo jeito no relevo serrilhado (o "Medido no relevo" acima). O roteiro passou para o teste_m4u.
- **A junção das quantidades do dono com os retoques** (10/10/2026): as quantidades do dono (~1 queda a cada 170 km² no ermo, a metade
  das pistas de terra) e os retoques de depois das fotos do teste_m4u (o contorno irregular do assento e o perfil da volta nas Ruínas,
  a seção solta acomodada e apoiada no chão de verdade daqui) correram em paralelo e juntaram sem conflito no código; o build inteiro
  passou como juntou, e a medida do estado juntado está nos "Medido", a junção, daqui e de [[12-os-aeroportos]] (no ermo, ~1 queda
  a cada 173 km² no mundo vazio dos testes; as cenas, 935 de 940; o chunk que monta o plano até 744). O roteiro passou para o mundo
  novo teste_m4v (a mesma semente): a caixa dele deve mostrar 28 quedas sorteadas, a conta exata do sorteio
  (o `aCaixaDoRoteiroPelaSementeDoJogo` das Ruínas, [[12-os-aeroportos]], "Medido", a junção).

## O avião e os carros da queda na metrópole (M4A2h-d, 10/10/2026: QuedasNaMetropole, ChaoDaMetropole)

O plano da queda é do mod Ruínas ([[08-cidades-e-estradas]], "A queda de avião dentro da metrópole (M4A2h)": a cidade sorteada, o
caminho, a faixa, os prédios cortados, o núcleo, os montes, o mobiliário forçado); aqui, o AVIÃO que ficou na cidade e os CARROS que a
queda tirou da rua (o plano do M4A2h, 5.5, com a crítica). ⚑ Tudo é proposta do agente; nada foi visto no jogo. As partes b (os prédios
cortados) e c (as obras da queda: o núcleo, os montes, o mobiliário) correram em paralelo com esta: os testes daqui rodaram com o
desenho dos prédios de antes (sem o corte) e sem as obras ("O que rodar de novo depois das partes b e c", abaixo).

### Como funciona
- **O plano do avião** (`QuedasNaMetropole.calcular`, uma vez por cidade com a queda e guardado, o mapa recomeça ao passar de 256): a
  mesa de fora do aeroporto no chão da metrópole (`ChaoDaMetropole`), a ficha da família, dos tonéis e da ponta da VARIANTE das Ruínas
  (`QuedaNaMetropole.Plano.variante`: a faixa é o avião), D3, e a do fogo para o que fica dentro dele (`noFogo`: o queimado, a cor
  desbotada, sem vidro). A cena pelo jeito do plano: os RASANTES (pela grade, pela avenida e a parada no prédio) e o MERGULHO (o nariz
  cravado; quando a cauda do plano é a de pé, "o que caiu do céu", a cauda para cima: `CenasDasQuedas.cravado` e `caiuDoCeu`, que
  passaram a ler um `CenasDasQuedas.Lugar`: o do ermo, `doErmo`, e o da cidade, `lugarDoMergulho`, com os pontos de impacto das
  Ruínas; a cauda de pé tenta à frente da cratera, depois em D, o destroço principal planejado, e na meia cratera,
  `PRINCIPAIS_DA_CAUDA`); o que não cabe vai para a SAÍDA (o destroçado na ordem da cidade; no mergulho do nariz cravado, o NARIZ
  CRAVADO SEM A FRAÇÃO DO RESTO, `cravadoSemOResto`, o jeito `cravado_sem_o_resto`; e senão só as peças e os miúdos). ⛑ 10/10/2026, a
  segunda revisão: o mergulho caía em só as peças em 16 de 21 quedas, sem nenhuma seção do avião; o nariz cravava em 11 de 13, mas a
  cena saía por "nariz_sem_o_resto" (de 0 a 5 seções do resto no campo à frente, cujos lotes arrasados ainda são telhado sem a parte b),
  e a cauda de pé só à frente da cratera achava os 3 apoios em 1 de 8 (o "chão mole" do nariz é a face de baixo dele contra a cratera
  em degraus de 1 bloco: no ermo, o ChaoDaQueda cava um buraco de fundo plano para o nariz; aqui, 2 de 13 narizes não acham lugar).
- **A ordem da cidade** (a crítica, 7; `QuedasNaMetropole.ordem`, na escala u: 0 em T, 1 em S): o nariz de 0,92 a 1, contra a última
  fachada, NADA DELE ALÉM DE S (o pedaço do nariz que não cabe inteiro vai seção a seção pelo MEIO dele, só com passos para trás,
  `PASSOS_DO_NARIZ`); o pedaço do tonel da asa de 0,8 a 0,95, com as asas que ficaram presas até S, e, COM FOGO, a seção TONEL_ASA NO
  CENTRO DO FOGO das Ruínas (o plano, 3.9: o nariz vai primeiro, com lugar para o tonel atrás dele até S; o tonel logo depois, no centro
  ou logo atrás do nariz posto, tentando em volta, `TENTATIVAS_DO_TONEL`; os pedaços de entre os dois no vão, ou atrás do tonel); os
  pedaços de trás de 0,6 a 0,8, CADA UM ATRÁS DO DE ANTES (`VAO_DOS_PEDACOS`: na escala u, os pedaços de um deslize curto se encostavam),
  pelo U POSTO de cada um (o `grupo` devolve onde o pedaço ficou, também a seção sozinha acomodada pela `secaoSolta`); a cauda de 0,55 a
  0,8 e ATRÁS DO ÚLTIMO PEDAÇO (no deslize curto, a fuselagem passa da faixa dela: a prévia de cima mostrou a cauda no meio dos pedaços),
  de pé, deitada (com mais passos para trás, `PASSOS_DA_CAUDA`), ou presa no prédio de alto cortado; os motores JOGADOS PARA A FRENTE, de
  0,85 a 1,15, de 6 a 20 do lado deles. ⛑ 10/10/2026, a revisão: a seção sozinha posta pela `secaoSolta` não atualizava o u posto, e
  os pedaços de trás e a cauda iam para T (até 190 blocos de S, nada no meio do sulco, em 17 de 90 rasantes); o nariz que ia seção a
  seção usava a frente como o meio e passava até 14 blocos de S; o tonel da asa sorteava o u à parte do fogo e ficava fora do raio em 6
  de 21 quedas com fogo. As seções soltas deitam com
  o comprido AO LONGO DA RUA ali (`giroNaRua`: o rumo da rua, a mais larga que comprida de través, e o sorteio do rumo em `GIRO_NA_RUA`
  do do ermo; sem isso, a asa de fora ficava atravessada na rua e quase nunca cabia). As peças do AR só por um
  acontecimento do plano (os `Destroco`: a asa de fora e a asa inteira na coluna livre ao pé da fachada onde quebraram; o motor que
  ficou no prédio, no alto dele); os painéis que caem dos cortes (na rua, ou no corte), o RASTRO no piso de cada rasgo e de cada alto
  cortado SÓ ONDE O CORTE ABRE (`noCorte`: do chão do andar para cima, só ar do desenho até uma célula do prédio que o corte abre, o
  `QuedaNaMetropole.Plano.em` fora do NADA; o quintal do lote, o ar debaixo da faixa sem o prédio em cima, não conta; ⛑ a revisão: o lado
  de ±6 caía nos cômodos de pé ao lado do rasgo, que só se veem pela janela), as peças e os miúdos ao longo da linha. A fuselagem em 2 a 4
  pedaços (`PEDACOS`, por família); pela avenida, o partido em S (de 0,75 a 0,95,
  girados de 3 a 10 graus). O destroçado ganhou a ordem como parâmetro (`CenasDosAvioes.destrocado` com a ordem; a de sempre,
  `ORDEM_DE_SEMPRE`, no aeroporto e no ermo).
- **A ordem do chão posta** (⛑ 10/10/2026, a segunda revisão; `CenaDaCidade.cabeNaOrdem`, nos dois jeitos, a grade e o partido): toda
  seção da cauda do chão (a cauda, a deriva, os profundores) fica ATRÁS DO MEIO DE TODA SEÇÃO DA FUSELAGEM POSTA (o nariz e os tonéis;
  pela avenida, a cauda saía do sorteio cru de 0,75 a 0,9, sem saber onde os pedaços ficaram, e caía na frente de uma seção deles em 8
  de 43 rasantes, uma na frente do nariz); e nenhum tonel (TONEL e TONEL_ASA) com o meio na frente do meio do nariz posto além de
  `FOLGA_DO_NARIZ` (meio bloco, o deslize do grupo): as seções de trás do pedaço do nariz posto seção a seção SEGUEM O RECUO DO NARIZ, o
  fim de cada pedaço sai das seções que ficaram, e o lugar que deixaria um tonel na frente do nariz ou a cauda na frente da fuselagem é
  recusado ("metropole_fora_da_ordem"; antes, o nariz recuava sozinho nos `PASSOS_DO_NARIZ` e um tonel ficava até 9 blocos na frente
  dele, em 3 de 70).
- **A cauda:** a do plano (as chances das Ruínas, 45/30/25). A de pé e a presa tentam `CAUDA_TENTATIVAS` lugares (a primeira com os
  profundores; as outras sem eles, soltos ao lado: o grupo inteiro é largo demais para o sulco e o lote), girada até `GIRO_DA_CAUDA` do
  rumo; a presa pelos 3 pontos de baixo na laje que ficou (o andar do prédio, no contexto), no fundo do leito do plano (desde a
  integração), com o vão das 3 guardas da pose até a laje a até 0,05 (`PoseNosApoios`; o `apoiosNaLaje` do desenho fica para a cauda de
  pé do chão). A que não cabe fica deitada (as seções soltas, com os `PASSOS_DA_CAUDA` para trás); ⛑ desde a revisão da integração
  (11/10/2026), a presa que não cabe deita as seções soltas no fundo do leito (`deitadaNoLeito`), SEÇÃO A SEÇÃO: cada uma no primeiro
  lugar plano do leito e, sem ele, no tombo no meio do leito; só a que não achou lugar nele vai ao chão do sulco, pela deitada de sempre
  (⛑ a revisão da revisão, 11/10/2026, a `Regra.SOBRA_DO_LEITO`: uma seção no leito bastava, e as outras sumiam do avião, a deriva
  também).
- **A face de baixo** (`faceNoChao`, só na cidade): todo objeto que a cena põe (a peça, a seção solta, o grupo deitado, a cauda, o jogado)
  fica com a face de baixo (o desenho a até meio bloco do ponto mais baixo, coluna a coluna) só sobre colunas que a conta conhece; o que
  pende sobre o monte, o lote de pé ou o que a conta não sabe sai do lote (⛑ a revisão: o `peloDesenho` mede o vão contra a altura do
  obstáculo, e a peça com a beirada sobre o monte ficava a um bloco da rua de verdade). As cenas do aeroporto e do ermo ficam como estão.
- **As regras da prova** (`QuedasNaMetropole.Regra`, o molde do `QuedaNaMetropole.Regras`: só os testes as desligam): `NARIZ_ATE_S`,
  `TONEL_NO_FOGO` e `RASTRO_NO_CORTE` (a primeira revisão); `JOGADOS_VARRIDOS`, `CAUDA_ATRAS`, `NARIZ_NA_FRENTE` e
  `MERGULHO_NA_CIDADE` (a segunda); `CAUDA_NO_LEITO`, `LAJE_NA_BEIRA` e `BURACOS_DO_NARIZ` (a integração); `DEITADA_NO_LEITO` e
  `PRESA` (a revisão da integração); `SOBRA_DO_LEITO` (a revisão da revisão); desligada, a conta de antes da revisão dela.
- **O chão** (`ChaoDaMetropole`, filho do `ChaoDosAvioes`; a crítica, 2 e 8): UMA ALTURA POR COLUNA, só onde a conta a sabe:
  - no NÚCLEO, o topo da conta (`QuedaNaMetropole.Plano.topo`: a parte c escreve o mesmo);
  - no lote do ARRASADO (a máscara das peças, `naMascara`), o bloco firme mais alto do desenho do prédio (o `Rodovias.volume`, o mesmo da
    Construcao) a até `ALTO_DO_PISO` acima do piso (o térreo e o entulho; o telhado de pé não é chão);
  - na RUA, a regra da Estrada pelo Leito (a pista com a laje de meio bloco no greide de meio bloco, sem ela na cobertura, no buraco e na
    borda esfarelada; a calçada e o canteiro, as do Leito), em meios blocos;
  - a coluna PROIBIDA tem a altura do que está nela (o OBSTÁCULO): o lote de pé (o desenho; fora da máscara, o teto dele, `tetoDoLote`),
    o monte (o de baixo mais o `monte` das Ruínas), a árvore morta do canteiro (a regra da Estrada, no estado que a queda deixa), a rua
    que a conta não dá (o monte da cobertura, a mobília no piso, o trecho destruído, o empate, a explosão: 3 acima do greide); o que a
    conta não sabe, `ALTO` acima do meio da cidade. Nenhuma célula vai nela, e o desenho que passa por cima não entra no que ela tem.
  - a MOBÍLIA ALTA (o que nada pode encostar): os blocos da Sinalizacao que nascem (cada um no y dele), as peças dos postes no estado
    que a queda deixa (`estadoDoPoste`, cada peça no y dela) e o tronco das árvores mortas do canteiro.
- **Os andares** (a crítica, 8; `Avioes.Contexto` com os `Avioes.Andar`: o prédio, o desenho e o nível): a cena que se apoia num prédio
  pede o chão no contexto dela (`ChaoDosAvioes.em`): o lote do prédio fica aberto, e o chão de cada coluna é o bloco firme mais alto do
  desenho até o nível (a cauda presa e o alto cortado, o alto do que ficou; a parada, o térreo; o rasgo, o fundo dele). O `Avioes.confere`
  confere as células contra o desenho do andar (`livreNoPredio`: ao contrário do hangar esmagado, o entulho conta).
- **O fogo:** a cena é a do ACIDENTE, e o mod Carros não queima o chão (o chão queimado da cidade é da parte c, com o raio das Ruínas:
  o teto de 25 das quedas do ermo não vale aqui); o que fica dentro do fogo sai queimado.
- **O filtro único** (`Estacionar.veiculosDoChunk`, a crítica, 11: a conta pura que o `construir` e o teste chamam): das listas de antes
  (a Frota, a rotatória, as vagas, a frente dos prédios, as paleteiras) sai todo veículo com o meio ou uma célula no núcleo, num monte,
  no voo baixo ou na asa baixa, ou encostado (a FOLGA) no avião ou num jogado (`QuedasNaMetropole.engole`). O `NoPoste` só deixa o carro
  batido no poste que a queda deixa batido, e o `NaCalcada` não estaciona moto nem bicicleta na calçada que a queda engole.
- **Os jogados** (o plano, 4.8): dos carros que a queda tirou da Frota, só os que o AVIÃO VARREU (`varrido`: o meio ou uma célula no
  núcleo, no voo baixo ou na asa baixa; o que está só num monte, o do alto cortado no voo ou o do arrasado, some debaixo do entulho), e
  deles o sorteio manda 60% voltarem (o sal `0xCA77_0019`); voltam os que acham lugar (a rua da cidade ao lado do sulco é estreita:
  "Medido"): o que estava a até 12 da PONTA DO NARIZ POSTO (ao longo da linha), empurrado na frente dele (de 0 a 4 da ponta, no rumo do
  deslize; sem o nariz no chão, de S); os outros, JOGADOS DE LADO AO LADO DE ONDE ESTAVAM (um pouco adiante, ao longo da linha:
  `Linha.naLinha` e `pontoNaLinha`, antes de T pela reta do voo), do lado deles, de 2 a 10 além da faixa da fuselagem ou, o de debaixo
  da asa (já fora dela), além de onde estava (a crítica, 11: "empurrado para fora"), girados de 30 a 150 graus. ⛑ 10/10/2026, a segunda
  revisão: o jogado de lado ia pelo u da linha travado em T, e o carro tirado antes de T (119 de 387, quase todos dos montes dos altos
  cortados no voo) voltava ao lado de T: 10 dos 112 jogados a mais de 30 blocos do lugar do carro, até 172. Capotados 35%, de lado 35%
  e na diagonal 15% (de
  lado, sem o apoio), de rodas 15%, com os amassados pesados; o ônibus tombado. Dentro do fogo, o QUEIMADO BARATO (sem arte nova: a cor
  desbotada pelo calor, a ferrugem 3, sem vidro, sem pneu), decidido pelo lugar onde ele fica. Cada um tenta os lugares da faixa dele
  (`LUGARES_NA_FRENTE`, `LUGARES_DE_LADO`) e 6 passos em volta de cada; nunca no núcleo nem num monte; o que não cabe some debaixo do
  entulho (no mergulho sem deslize, todos). ⛑ 10/10/2026, a revisão: o empurrado era contado de S mais a faixa da fuselagem, longe do
  nariz posto (que fica até ~20 blocos atrás de S no jato largo).
- **Os montes de meio cobrir** (como os do ermo): em volta das seções soltas, das peças e do nariz meio coberto (40%), na célula de cima
  do núcleo; de entulho em metade das quedas, do chão do bioma na outra, o chão queimado no núcleo queimado (o sal `0xCA77_001A`).
- **No mundo:** o `Estacionar` pede o chunk (`QuedasNaMetropole.perto`), tira os de antes, soma o avião aos aviões (o mesmo laço), põe os
  jogados depois das paleteiras e os montes por último. Sem a queda perto, nada muda (os hashes de antes).
- **Os sais:** `0xCA77_0018` (a cena), `0xCA77_0019` (os jogados) e `0xCA77_001A` (os montes), dos livres do Carros.
- **A chave e o que fica guardado:** a chave da queda é do arquivo do mundo, não da semente, e a Frota e o bairro guardados passaram a ler
  a queda (o `NoPoste` e o `NaCalcada`), e o desenho dos prédios que a queda corta muda as vagas, a frente dos prédios e as paleteiras:
  o `DevilsDenCarros` esquece os carros guardados pela semente (a Frota, o bairro, a rotatória, as vagas, a frente dos prédios, as
  paleteiras) e os planos do avião da cidade a cada mundo aberto (`esquecerOMundo`, no LOAD); sem isso, o mundo antigo e o novo da mesma
  semente, abertos na mesma sessão, trocavam os carros guardados. O QuedasNaMetropoleTest esquece o mesmo antes e depois (o mundo 11 sem
  a chave das outras classes).
- **O ermo:** o `Quedas.calcular` ganhou a ordem do destroçado como parâmetro (a de sempre no jogo; a prova do teste 8 passa a da
  cidade).
- **O que esta parte acrescentou na API da parte a** (`QuedaNaMetropole.Plano`, o menor possível): `naMascara` (a máscara das peças sem
  a faixa) e `campoDoMergulho` (o campo do mergulho para a cena).
- **O custo** (o plano, 4.9: 150 ms por queda): ⛑ 10/10/2026, a primeira medida deu ~900 ms na mediana, e o perfil (o JFR) achou: o tombo
  das seções soltas sobre o degrau em todo lugar sem chão plano (agora um por seção e até `TOMBOS_DA_CENA` por queda, e o teto da mesa,
  `TOMBOS_NO_LUGAR`, que o aeroporto e o ermo não têm), as faces e os nomes dos grupos lidos no JSON a cada desenho (o `DesenhoDoModelo`
  guarda os dois: a mesma resposta), a Frota de toda rua da extensão (agora só a das ruas perto de um chunk que engole) e o desenho de
  todo lote em volta (o teto do lote fora da máscara). O teste confere o AVIÃO SOZINHO contra o teto (a conta de novo, com a Frota, os
  desenhos e a sinalização já feitos) e trava a PRIMEIRA CONTA (a fria, a que o jogo paga no chunk que monta o plano) no dobro dele;
  a fria fica no teto, e qual das duas o teto mede é pendência ("O que o dono decide").

### Medido (na conta, 10/10/2026: o QuedasNaMetropoleTest, o mundo 11 das Ruínas com a chave, sem as partes b e c)
No mundo 11 do relevo de mentira das Ruínas (o do HashDeAntes: os povoados com os vulcões, o Rodovias de verdade) com a CHAVE (toda
metrópole com a queda: 115 quedas, de todos os jeitos e famílias). Os números de antes da parte b (o desenho dos prédios sem o corte) e da
c (sem as obras); os da segunda revisão do mesmo dia (o build inteiro dela), e entre parênteses os de antes, quando mudaram.
- **Os jeitos:** 89 rasantes postos pela cena (pela grade 41, pela avenida 40, a parada no prédio 8); o mergulho, 21: pela cena do plano
  14 (o nariz cravado 2, o nariz cravado sem a fração do resto 8, a cauda de pé 4), o destroçado 1, só as peças 6 (o caiu do céu sem os 3
  apoios em 4, o nariz sem lugar na cratera em 2); antes da segunda revisão, 3 pela cena e 16 em só as peças. As seções do avião em
  cada uma (com as peças do ar): o nariz cravado 3 e 7, sem a fração do resto de 1 a 3, a cauda de pé de 3 a 5, só as peças 0. A prova
  (a `Regra.MERGULHO_NA_CIDADE` desligada): 3 de 21 pela cena.
- **As seções:** nos 89 rasantes, 552 postas de 1.264 pedidas (na primeira revisão, 543; antes dela, 491 de 1.272); por papel (e em
  quantas quedas): o nariz 70 (70), os tonéis 178 (83), o tonel da asa 36 (36), os motores 137 (81), a cauda 54 (54; na primeira revisão,
  43; antes dela, 17), a deriva 20 (20), os profundores 44 (37), a asa de fora 8 (7), a de dentro 5 (5). ⚠ As asas quase nunca cabem: sem
  a parte b, a faixa delas (os lotes arrasados) ainda tem os telhados, que não são chão.
- **O contrato:** 104 quedas com seções (antes da segunda revisão, 94: os mergulhos), 2.316 objetos (as seções, as peças e os jogados):
  um dono por célula, o bloco do meio, nenhuma listra, nada encostado, o ponto mais baixo de cada grupo a até 0,03 do chão de verdade (o
  tirado no teste, sem o ChaoDaMetropole) e a face de baixo a até 0,85, só sobre colunas que a conta sabe; nenhuma célula dentro de bloco
  sólido de prédio de pé (410 objetos com o meio num lote).
- **A ordem da cidade** (pelo meio de onde cada seção ficou): nenhuma seção do chão antes de T; o nariz em 79 rasantes, o meio mais à
  frente do pedaço dele a 8 blocos ATRÁS de S no máximo (a mediana, 14; antes, até 14 além de S); cada pedaço na faixa dele, ou empurrado
  pelo da frente (188 pedaços); 130 motores do chão de 0,85 a 1,15; 17 caudas do chão pela grade na faixa ou atrás do último pedaço; 15
  peças do ar, cada uma a até a busca (5) do ponto onde o acontecimento dela a deixa cair; nos dois jeitos, nenhuma seção da cauda na
  frente do meio de uma seção da fuselagem posta e nenhum tonel na frente do nariz (a ordem do chão posta). As provas: a ordem do
  destroçado de sempre (as 15 primeiras quedas) reprova; o último pedaço e a cauda levados para T reprovam; sem a `Regra.NARIZ_ATE_S`, 6
  seções do nariz além de S em 80 quedas refeitas; com o sorteio cru da cauda do partido (`CAUDA_ATRAS` desligada), 23 seções da cauda
  na frente da fuselagem em 40 quedas pela avenida; sem a `NARIZ_NA_FRENTE`, 3 tonéis na frente do nariz em 80 quedas; e, conferido à
  mão, o u posto velho de volta no código dá 21 problemas (os pedaços e a cauda em T, vãos de 50 a 124 blocos até o da frente).
- **O tonel da asa no fogo:** 31 rasantes com fogo e o tonel no chão; 16 a até meio raio do centro, 29 dentro do fogo (antes da primeira
  revisão, 21, com 6 fora do raio e 16 além de meio raio); os 15 além de meio raio, todos pela ordem (o nariz até S, ou onde ele coube,
  na frente do tonel: "O que o dono decide"); a distância sobre o raio, mediana 0,44. A prova (o sorteio de antes, `TONEL_NO_FOGO`
  desligada): 5 de 31 longe.
- **O rastro dos rasgos** (a crítica, 13): 125 rasgos nos rasantes postos, 101 (81%) com o rastro visto pelo furo (a busca pelo ar e pelo
  que o corte abre, debaixo do furo); dos 584 objetos dentro dos prédios deles, 572 (98%) vistos. As provas: sem a máscara do corte, 213
  de 297 vistos (72%); sem o rastro, nenhum rasgo com ele.
- **A cauda** (a do plano → a posta): a deitada, 27 deitadas e 20 sem lugar; a de pé, 11 de pé, 25 deitadas e 13 sem lugar; a presa, 0
  presas, 15 deitadas e 4 sem lugar (sem a laje cortada da parte b: a pendência `PRESA_ESPERA_A_PARTE_B`). Nos rasantes, a seção da cauda
  em 54 de 89 (61%; na primeira revisão, 43; antes dela, 17 de 90), a de pé posta em 7 das 38 que o plano pede de pé ("O que o dono
  decide"); a de pé do mergulho (o caiu do céu), 4. A prova dos 3 apoios: 35 caudas no chão seguram pelos 3 apoios, e nenhuma com a laje
  0,25 abaixo.
- **Os jogados:** dos 387 carros tirados, 269 varridos pelo avião (os 118 só nos montes somem debaixo do entulho); 110 dos varridos
  voltam (41%; na primeira revisão, 112 dos 387 tirados, com os do monte; antes dela, 57; o sorteio pede 60%, e o resto não acha lugar:
  2.939 recusas "jogado_sem_chao", o lote de pé, e 1.333 "jogado_sem_apoio"); 5 empurrados na frente do nariz posto, a até 0 a 4 da
  ponta, e 105 de lado, cada um a até 13 blocos do carro tirado ao longo da linha (o maior, a 16,5 dele; antes, 10 a mais de 30, até
  172); capotados 33, de lado 55 (com a diagonal), de rodas 22 (as chances do plano, a 3 desvios); 4 queimados, todos dentro do fogo. A
  prova (a `Regra.JOGADOS_VARRIDOS` desligada, em 42 quedas com um carro do monte a mais de 30 blocos antes de T): 27 problemas, 9 deles
  o jogado longe do carro tirado.
- **O filtro único** (o `Estacionar.veiculosDoChunk`, a mesma conta do `construir`): em 10 quedas (8.713 chunks), 8.386 veículos de
  antes; 181 no caminho sem o filtro (48 debaixo da asa baixa), 185 tirados pelo filtro (os do caminho e os que encostam num jogado).
- **O resto do mundo igual:** 3 metrópoles sem a queda (771 chunks) sem plano nem filtro; o `FrotaSemAQuedaTest` e o `AvioesDeAntesTest`
  com os hashes de antes; o ermo com o hash de antes (0xC8EF658C126AC1E1) e 935 de 940 na cena do tipo, e com a ordem da cidade, 20 de 20
  destroçados mudam (a prova do `oErmoNaoMudaComAOrdemDaCidade`).
- **A ordem dos chunks:** 3.181 chunks iguais (634 coisas postas) numa instância nova do mundo, com os chunks embaralhados; a conta dá o
  mesmo duas vezes (o `oCusto` confere).
- **A faixa é o avião:** os 115 aviões com a família, os tonéis e a ponta da variante das Ruínas; a tabela da `FaixaDoAviao` contra o
  desenho (±0,5) bate, menos a deriva do jato_medio ("O que o dono decide").
- **O custo** (o teto do plano, 4.9: 150 ms por queda; a máquina dividida com as outras partes, o tempo de CPU do Windows em passos de
  15,6 ms): a PRIMEIRA CONTA (a fria, a que o jogo paga), de 125 a 156 ms de CPU na mediana nas sete rodadas da primeira revisão e de
  109 a 125 nas três da segunda (a do último build, 109; p90 266; o relógio, 108), NO TETO ("O que o dono decide"); o AVIÃO SOZINHO (a
  conta de novo, com a Frota, os desenhos e a sinalização já feitos), de 62 a 94 (a do último build, 62; p90 141); por fase, a mediana no
  relógio: a cena ~80 a 107 (a cauda ~12 a 30, a fuselagem ~31 a 36, as peças ~8 a 9), os jogados ~16 a 24, o chão ~7 a 9. Cada chunk
  depois do plano, ~0,005 ms; o chunk que monta o plano, ~150 a 210 ms (uma vez por cidade com a queda). ⚠ O maior da primeira conta
  nas rodadas da segunda revisão, de 0,73 a 1,9 s de CPU (antes, 0,6), com as partes b e c compilando ao lado; refeita a conta quente
  com as regras novas e com as de antes, nenhuma queda passou de 350 ms nem dobrou (o mergulho mais caro, 344 e 328): a medir de novo na
  integração, com a máquina livre.

### O que rodar de novo depois das partes b e c (⛑ rodado na integração, 10/10/2026: abaixo, "A integração do M4A2h")
- **Com a parte b (os prédios cortados):** o `QuedasNaMetropoleTest` inteiro. O chão do arrasado passa a ser o do térreo de verdade (hoje,
  quase sempre o telhado de pé, que a regra do `ALTO_DO_PISO` recusa), e o mergulho ganha os lotes arrasados em volta da cratera (o
  resto do nariz cravado e a cauda de pé do caiu do céu: hoje, telhado; o `oMergulho` trava 60% pela cena, e o nariz cravado sem a
  fração do resto deve ceder lugar ao com o resto), a cauda presa passa a achar a laje cortada (hoje, nenhuma presa),
  a parada acha o térreo aberto (hoje, o nariz fica na frente da fachada: "metropole_nariz_fora_do_terreo") e o rastro do rasgo, o piso
  dele. O contrato, a "nenhuma célula dentro de prédio de pé" (que hoje pula o núcleo: vazio no desenho cortado), a cauda (as presas
  devem passar de 0: o `aCauda` reprova até a marca `PRESA_ESPERA_A_PARTE_B` sair), o rastro (o `noCorte` e o `vistasPeloFuro` contam
  a célula que o corte abre fora do NADA: a parte b deve deixá-la AR, o de dentro do prédio; se a deixar NADA, o rastro some e o
  `oRastroDosRasgos` pega) e o custo.
- **Com a parte c (as obras):** a mobília do `ChaoDaMetropole` (o objeto caído e a estrutura do queimado da Sinalizacao: hoje, as caixas
  do objeto de pé; o toco da árvore, a caixa da inteira) e os montes (a altura que a parte c põe); o `NoPoste` e o `NaCalcada` com o
  mobiliário dela; e, no jogo, o roteiro da parte e. (⛑ Na integração: a mobília do `ChaoDaMetropole` já é a da Sinalizacao da cidade com
  a queda, a mesma que o Mobiliario escreve, com os blocos no estado forçado, o caído deitado no chão, e os postes no `estadoDoPoste`; o
  toco da árvore segue na caixa da inteira, de sobra. Os montes e o núcleo, no `oChaoDaParteC`; o `NoPoste` e o `NaCalcada`, no
  `oMobiliarioDaParteC`: abaixo.)

### O que o dono decide
- Os números da cena (a ordem da cidade, quantos pedaços, os jogados: quantos voltam, as poses, o queimado) são os do plano do M4A2h
  (4.7 e 4.8, propostas do agente); a foto decide.
- **⚠ As diferenças do plano que ficam (10/10/2026, a revisão; para o dono e a integração; os testes travam o medido, não o alvo):**
  - a CAUDA: a seção dela fica em ~6 de cada 10 rasantes (o plano pede toda queda com ela), e a de pé em ~2 de cada 10 das quedas que o
    plano pede de pé (45% delas); a presa espera a parte b (`PRESA_ESPERA_A_PARTE_B`). O fundo do sulco em degraus e o grupo largo da
    cauda são o que falta; o corte vem com mais lugar para ela, ou com a cauda de pé menor. (⛑ A presa, na integração: abaixo, "A
    integração do M4A2h".)
  - os JOGADOS: voltam ~4 de cada 10 que o avião varreu (o sorteio pede 6), e nenhum dos que estavam só num monte (o do alto cortado no
    voo, o do arrasado: somem debaixo do entulho desde a segunda revisão; antes, voltavam ao lado de T, longe de onde estavam): o resto
    não acha lugar na rua estreita ao lado do sulco (a maior parte das recusas é "jogado_sem_chao", o lote de pé). Pode
    ficar (os outros somem debaixo do entulho, o que o plano já previa) ou pedir mais lugar (os jogados no lote arrasado, na parte b). O
    de debaixo da asa vai além de onde estava (a crítica, 11: "empurrado para fora"), não para 2 a 10 da faixa da fuselagem, como o de
    dentro dela: proposta do agente.
  - o MERGULHO (a segunda revisão): o plano (3.9) pede o nariz cravado na cratera ou "o que caiu do céu"; sem a parte b, 14 de 21
    mergulhos ficam pela cena, 8 deles com o nariz cravado SEM A FRAÇÃO DO RESTO (o nariz na cratera e de 0 a 2 outras seções, onde os
    lotes arrasados do campo ainda são telhado; antes, a saída punha só as peças, sem nenhuma seção do avião), e a cauda de pé do caiu do céu
    tenta à frente da cratera, depois em D e na meia cratera (antes, só à frente: 1 de 8). Pode ficar assim, ou o nariz sozinho na
    cratera vira outra cena; e 2 de 13 narizes não cabem na cratera em degraus de 1 bloco (no ermo, o buraco do nariz tem o fundo plano:
    a parte a ou c pode cavar o mesmo aqui). (⛑ Decidido na integração: os buracos de perto no mod Carros; abaixo.)
  - o TONEL DA ASA NO FOGO: as Ruínas sorteiam o centro do fogo de 0,8 a 0,95 de T a S sem saber do avião, e com o nariz até S o tonel
    nem sempre chega ao centro (a ponta do nariz até o tonel passa do que sobra de S ao centro, ou o nariz coube mais atrás): ~metade
    dos toneis fica a até meio raio, quase todos dentro do fogo. A parte a pode pôr o centro do fogo onde o tonel cabe (o avião da
    faixa sabe a ponta até o tonel), ou fica assim. (⛑ Decidido na integração: a parte a põe; abaixo.)
  - o CUSTO: o teto do plano (4.9, 150 ms por queda) foi medido no ermo, onde a conta é só o avião; na cidade, a PRIMEIRA CONTA (a fria,
    com a Frota das ruas, os desenhos dos prédios e a sinalização que o mundo faz de todo jeito) fica no teto, e o avião sozinho, abaixo
    dele. O teste confere o avião sozinho e trava a fria no dobro; qual vale é do dono (cortar a cauda e a fuselagem, que são as fases
    caras, ou dar o teto à fria).
- **A trava de coerência** (10/10/2026, o teste 4: a tabela da `FaixaDoAviao` contra os modelos das famílias): o topo da deriva do
  jato_medio é 7,93 na tabela (a altura nominal de 11,8 m menos o eixo) e 7,33 no desenho (11,2 m); a deriva do jato_largo passa 3,25 m do
  fim do cone (o comprimento da tabela, 55, 61,5 e 68, é o da fuselagem; com a deriva, 58,3, 64,8 e 71,3). As duas são da tabela da
  parte a (as Ruínas); o teste aceita só a primeira, reportada, e reprova quando ela sumir. O dono (ou a integração) decide qual vale.
  (⛑ Decidido na integração, 10/10/2026: vale o desenho, nas duas; abaixo.)

### Onde quebra, e como se percebe
- **Um pedaço do avião dentro da laje da calçada, de um monte ou de um prédio de pé:** a coluna proibida perdeu o OBSTÁCULO (a altura
  do que está nela); o contrato do `QuedasNaMetropoleTest` pega ("entra no chão", com a coluna e o chão dela).
- **Uma célula do avião dentro do entulho do térreo:** o `livreNoPredio` do `Avioes.confere` voltou a deixar o entulho livre; o contrato
  pega.
- **Um carro de antes debaixo da asa ou dentro do sulco:** o filtro único saiu do `Estacionar.veiculosDoChunk` (a conta que o
  `construir` e o teste chamam) ou a zona mudou nas Ruínas; o `nenhumCarroDeAntesNaFaixa` pega (a prova: a mesma conta sem nenhuma
  queda, `NoChunk.NADA`, acha os carros).
- **O motor atrás da cauda:** a ordem da cidade voltou a ser a do destroçado de sempre (o `tDoPapel`); o `aOrdemDaCidade` pega (a prova
  é essa troca).
- **A cauda na frente da fuselagem ou do nariz, um tonel na frente do nariz:** a cauda voltou a sair do sorteio cru (pela avenida, sem
  saber onde os pedaços ficaram) ou o nariz voltou a recuar sozinho; o `aOrdemDaCidade` pega nos dois jeitos (a ordem do chão posta,
  `ordemPosta`: a cauda atrás do meio de toda seção da fuselagem, nenhum tonel na frente do meio do nariz além de meio bloco; as provas
  desligam a `Regra.CAUDA_ATRAS` e a `NARIZ_NA_FRENTE`). ⛑ 10/10/2026, a segunda revisão: até ela, o teste só conferia a faixa de 0,75
  a 0,9 da cauda do partido, e esta linha dizia que ele pegava a cauda na frente do nariz, o que só valia para a troca do `tDoPapel`.
- **Um pedaço da fuselagem ou a cauda sozinhos em T, nada no meio do sulco:** o u posto de um pedaço voltou a ficar velho (o achado
  da revisão); o `aOrdemDaCidade` pega (cada pedaço abaixo da faixa só empurrado pelo da frente; a prova leva o último pedaço e a cauda
  para T; ⛑ 10/10/2026, com o u posto velho de volta no código, 21 problemas, vãos de 50 a 124 blocos).
- **O nariz além de S:** o pedaço do nariz seção a seção voltou a usar a frente como o meio; o `aOrdemDaCidade` pega (a prova desliga
  a `Regra.NARIZ_ATE_S`).
- **O tonel da asa longe do fogo:** o `oTonelDaAsaNoFogo` pega (a meio raio do centro, contado do mais perto que a ordem deixa; a prova
  desliga a `Regra.TONEL_NO_FOGO`).
- **O rastro do rasgo nos cômodos de pé, ou nenhum:** o `oRastroDosRasgos` pega (a prova desliga a `Regra.RASTRO_NO_CORTE`, e tira o
  rastro do plano).
- **O empurrado longe do nariz:** o `osJogados` pega (a prova o leva 12 blocos para a frente da ponta).
- **O jogado longe de onde o carro estava, ou o carro do monte de volta:** o jogado de lado voltou a ir pelo u da linha travado em T, ou
  o filtro do varrido saiu; o `osJogados` pega (cada jogado de um carro varrido; o de lado a até 13 blocos do carro tirado ao longo da
  linha, e a até 10 além da faixa da fuselagem, ou de onde estava, de lado; a prova desliga a `Regra.JOGADOS_VARRIDOS`).
- **O mergulho em só as peças:** a cauda de pé voltou a tentar só à frente da cratera, ou o nariz cravado sem a fração do resto saiu da
  saída; o `oMergulho` pega (a trava, 60% pela cena; a prova desliga a `Regra.MERGULHO_NA_CIDADE`: 3 de 21).
- **O ermo ou uma cidade sem a queda mudou:** o `QuedasTest.oErmoNaoMudaComAOrdemDaCidade` e o `osPlanosDoErmoSaoOsDeAntes` (o hash de
  antes), o `FrotaSemAQuedaTest` e o `asCidadesSemAQuedaNaoMudam` pegam.
- **O plano ficou caro:** o `oCusto` (a CPU) pega o avião sozinho acima do teto de 150 ms e a primeira conta acima da trava de 300. A
  CPU anda em TIQUES de 15,6 ms (a trava cai entre o 19º e o 20º) e a primeira conta sobe com a carga do build inteiro (os quatro
  módulos testando juntos): medida em 13/11/2026 (a frente 4R), sozinha 203,1 e 265,6 ms, no build 312,5 (com a 4R), 281,3 e 250,0 (os
  builds da 4A e da 4S, sem a 4R). Antes de culpar a frente, rode o teste sozinho pela vaga (`:carros:test --tests`) e compare com e sem
  a regra dela no mesmo JVM, alternando depois de aquecer: a 4R deu 156,3 / 156,3 ms na mediana (sem / com). A Frota que lia a 4R da
  cidade inteira (o `Rua4R.reservas` de antes) somava ~95 ms de verdade: 421,9 no build.
- **A cauda presa nunca aparece:** o leito do plano sumiu (a parte a não acha o corpo do prédio com a laje de todo andar debaixo do grupo
  da cauda), a parte b deixou de descer o corte até a laje nele (o `CorteDaQuedaTest.oLeitoDaCaudaPresa`), ou a cena voltou a sortear o
  lugar pela passagem da linha; o `aCaudaPresaNoLeito` pega (a prova desliga a `Regra.CAUDA_NO_LEITO`).
- **O leito da cauda presa vazio, uma vala no prédio sem nada dentro:** a presa que não coube voltou a ir deitada para o chão do sulco;
  o `aCaudaPresaNoLeito` pega (toda queda com a presa e o leito tem uma seção do avião no leito; a prova desliga a
  `Regra.DEITADA_NO_LEITO` com a `Regra.PRESA`).
- **A deriva ou um profundor sumido da cauda deitada no leito:** a seção sem lugar no leito voltou a sumir (a cena dava o leito por
  feito com uma seção); o `aCaudaPresaNoLeito` pega (o grupo da cauda posto nunca menor que pela conta de antes, deitado no chão do
  sulco; a prova desliga a `Regra.SOBRA_DO_LEITO`).
- **A cauda presa de lado, prestes a tombar:** a pose posta saiu dos 3 apoios (um deslize sem os apoios de novo); o `aCauda` e o
  `aCaudaPresaNoLeito` medem os apoios da pose posta por conta própria (`apoiosDaPose`: o centro de massa dentro do fecho dos contatos
  das caixas com a laje), e a prova gira o chão 10° em volta do eixo do grupo.
- **Um pedaço meio bloco dentro da laje solta da beira do núcleo:** o chão do Carros deixou de contar o `lajeSolta` do plano; o
  `oContratoDoAviaoNaCidade` pega (a prova desliga a `Regra.LAJE_NA_BEIRA`) e o `oChaoDaParteC` confere o chão contra a obra da parte c.
- **O carro batido num poste caído, no toco ou sumido na cidade da queda:** o `NoPoste.conferir` deixou de receber o desgaste (a Frota
  voltou à regra de antes, sem perguntar à queda); o `oMobiliarioDaParteC` pega.

## A integração do M4A2h (10/10/2026: as partes a, b, c e d juntas)

As partes b, c e d correram em paralelo sobre a parte a e foram juntadas sem o build inteiro; a integração rodou o build com tudo junto,
achou a causa de cada teste que caiu entre as partes, refez as medidas da parte d com os prédios cortados da parte b e o chão da parte c,
e decidiu as pendências que cruzavam as partes, cada uma pela medida (⚑ as escolhas que o dono vê nas fotos ficam como proposta do
agente). As do plano, dos prédios e do chão estão no [[08-cidades-e-estradas]], "A integração (M4A2h)"; aqui, as do avião.

### O que caiu juntando, e a causa
- **A ordem da cidade** (`aOrdemDaCidade`, 1 problema): numa parada no prédio (uma loja de 1 andar, o jato largo), o nariz não coube no
  térreo e ficou na frente da fachada, e o pedaço do tonel da asa foi posto seção a seção, só a de trás: o teste media o vão do fim do
  nariz até a frente das seções POSTAS (18 blocos) e contava o lugar das que não couberam como pulo. O teste passou a descontar o
  comprimento das seções que faltam no pedaço posto em parte, como já descontava o pedaço inteiro que não coube (o pedaço em T da prova
  segue pego: as seções levadas para T seguem postas).
- **O tonel da asa no fogo** (depois do centro do fogo atrás do nariz, abaixo): no pedaço do nariz posto seção a seção, o tonel da asa
  recua com a busca do nariz (os `PASSOS_DO_NARIZ`, até 10, e o anel de 6), e o teste pedia a busca do pedaço inteiro (7): a busca de
  quem o pôs (`buscaDoTonel`).

### As decisões que cruzavam as partes (a medida de cada uma)
- **A tabela da `FaixaDoAviao` pelo desenho** (a trava de coerência da parte d): o topo da deriva do jato médio, 7,33 (o desenho; era
  7,93, a altura nominal menos o eixo); o comprimento de toda variante, o de tudo no desenho (o do jato largo era o da fuselagem até o fim
  do cone, 55, 61,5 e 68: agora 58,3, 64,8 e 71,3); e, por variante, onde a asa, o motor, a deriva e o tonel da asa ficam atrás da ponta
  do nariz e o grupo da cauda (o comprimento e a meia largura), no lugar das frações 0,45, 0,40 e 0,88 de toda família (a asa e o motor
  do jato largo de 4 e 5 tonéis ficavam ~7 a 9 blocos na frente dos do desenho). O `aFaixaEOAviao` confere cada número contra o avião
  montado (±0,5), sem nenhuma divergência reportada.
- **O centro do fogo atrás do nariz** (o plano, `Regra.FOGO_ATRAS_DO_NARIZ`): as Ruínas põem o centro nunca mais perto de S que a ponta
  do nariz até o tonel da asa da variante. O tonel da asa a até meio raio do centro: 25 de 37 rasantes com fogo (antes, 17 de 38; na revisão da integração, 11/10/2026, 26 de 38, 37 dentro do fogo), 36
  dentro do fogo; a distância sobre o raio, na mediana, 0,26 (antes, 0,52).
- **O nariz na cratera** (a pendência dos 2 de 13): a cratera da cidade é a tigela em degraus de 1 bloco das Ruínas, e o buraco do nariz
  do ermo tem o fundo plano. ⚑ Em vez de cavar o fundo plano na cratera (a parte c, para todos os mergulhos), o nariz cravado tenta os
  buracos de perto (`BURACOS_DO_NARIZ`: mais para dentro, para fora e de lado) quando o de sempre não serve: o nariz posto em 12 dos 13
  mergulhos do nariz cravado do mundo 11 (a prova, só o de sempre: 10).
- **A cauda presa no leito** (`PRESA_ESPERA_A_PARTE_B` saiu): com o corte da parte b, nenhuma presa ainda aparecia (0 de 19): o topo do
  alto cortado é de paredes, de aço para fora e de lajes de andares diferentes (a linha desce pelo prédio), e em 7 dos 19 prédios o eixo
  do voo nem cruza o lote. Agora o plano escolhe o prédio da presa com o LEITO (`QuedaNaMetropole.Cauda.noLeito`: o eixo do voo atravessa
  o corpo do prédio, com a laje de todo andar, num trecho que cabe o grupo da cauda da variante e a folga), a parte b desce o corte até a
  laje do andar de baixo nele (o entulho que cai nele sai no fim; desde a revisão da integração, com a beira quebrada em volta: o
  [[08-cidades-e-estradas]]), e a cena deita a cauda no leito, em até 5 lugares (`PASSOS_NO_LEITO`). A cena aceita a presa com o vão das
  3 guardas da pose até a laje a até 0,05 (o `PoseNosApoios`, antes do encostar e dos deslizes): o desenho da cauda de barriga encosta
  numa linha, e a conta pelo desenho (o `apoiosNaLaje`, que segue para a cauda de pé do chão) não achava área em nenhuma tentativa.
  ⛑ A revisão da integração (11/10/2026): o teste lia esse mesmo vão da produção (o `apoiosDaCauda`), que só sai até 0,05, e a
  conferência não reprovava nunca; agora o teste mede os 3 APOIOS DA POSE POSTA por conta própria (`apoiosDaPose`: os cantos das caixas
  da colisão de cada seção posta contra a laje do desenho cortado, e o centro de massa do grupo dentro do fecho dos contatos), e a prova
  gira o chão 10° em volta do eixo do grupo (a pose deslocada, baixada até encostar). Medido: nos mundos 11, 22, 33 e 55 (o 55 desde a
  revisão da revisão, 11/10/2026), 4 quedas pedem a presa com o leito e 2 ficam presas, com 29 e 24 contatos e o centro de massa a 0,17
  e 1,14 dentro do fecho (a pose deslocada, sem fecho nenhum: os contatos numa linha); a prova (sem o leito), 0. A presa que não coube
  deita as seções soltas NO LEITO (`deitadaNoLeito`; ⛑ a revisão: ia deitada no chão do sulco, e o leito ficava uma vala vazia): toda
  queda com a presa e o leito tem uma seção do avião no leito; a prova, sem a presa (a `Regra.PRESA`), a cauda deitada no leito em 4 de
  4, e com a regra de antes (`DEITADA_NO_LEITO` desligada também) o leito vazio em 4. ⛑ A revisão da revisão (11/10/2026): o leito com
  uma seção bastava, e as outras sumiam do avião (a sonda de quem revisou: na queda da avenida do mundo 11, só a cauda, sem a deriva, 7
  de 10 seções; pela conta de antes, a cauda e a deriva no chão, 8); agora cada seção sem lugar plano no leito tenta o tombo no meio dele
  e, sem ele, vai ao chão do sulco pela deitada de sempre (`Regra.SOBRA_DO_LEITO`). As seções do grupo da cauda postas (no jogo, sem a
  presa e pela conta de antes): 2/2/2, 2/2/0, 2/1/0 e 2/2/2, nunca menos que pela conta de antes; a prova (a sobra desligada), a queda
  da avenida do mundo 55 fica com 1 (só a cauda no leito), contra 2 pela conta de antes (a da avenida do mundo 11 deixou de servir de
  prova: com a margem plana da beira nova, a deriva cabe deitada no leito). ⚠ A presa fica rara (o plano pede 25% das quedas, e o leito
  cabe em ~0,7% delas, só no turbo-hélice): "O que o dono decide", abaixo.
- **A laje solta da beira** (a pendência da parte c): o plano diz onde (`lajeSolta`, 15 a 30% das colunas da beira com o topo no asfalto
  rachado: a pista, sem a marca queimada; ⛑ a revisão da integração, 11/10/2026: antes, toda beira da rua, e 63% das lajes ficavam na
  calçada esmagada, no concreto queimado ou no chão), a parte c a escreve em cima do topo, e o chão do Carros (`ChaoDaMetropole`) a conta
  como a laje da rua, meio bloco acima: a peça deita nela, e o miúdo não vai nela. Medido: 7 objetos deitados nela, em 6 quedas (eram 20
  em 18 com a laje em toda beira da rua). A prova PELO CONTRATO (⛑ a revisão da revisão, 11/10/2026: a prova de antes comparava a face
  dos 7 com o chão da produção sem a laje, meio bloco abaixo por construção, e dava sempre o mesmo número que o contrato acabara de
  passar; e no mundo 11 a cena sem a regra não deixava nenhum objeto na laje): a cena refeita com a `Regra.LAJE_NA_BEIRA` desligada nas
  quedas do mundo 22, até 3 com algum objeto DENTRO DA LAJE pelo chão do contrato (o ponto do desenho mais de 0,03 abaixo dele numa
  coluna da laje, o que o `noChao` acusa como "entra no chão"): 3 objetos em 3 das 55 quedas refeitas; nas mesmas com a regra,
  nenhum. A sonda da revisão da revisão, nos mundos 22 e 33 inteiros (236 quedas): sem a regra, 12 objetos entram no chão; com ela, 16
  deitados na laje e nenhum entra. ⚠ A mesma sonda achou, com a regra, 3 peças soltas (2 rodas e 1 perna do trem, em 3 quedas dos
  mundos 22 e 33, duas delas mergulhos) com a face de baixo sobre uma coluna que o chão do contrato não sabe: o contrato só roda no
  mundo 11, e isso fica para conferir (não é da laje).

### Medido (na conta, 10/10/2026: o QuedasNaMetropoleTest com as partes b e c juntadas, o mundo 11 das Ruínas com a chave; refeito na revisão da integração e na revisão dela, 11/10/2026, no build inteiro)
- **O contrato** com os prédios cortados e o chão da parte c: 115 quedas (111 com seções), 2.540 objetos (na integração, 2.532; na
  revisão dela, 2.530; a beira nova do leito, na revisão da revisão, mudou o desenho do prédio da presa): nada flutua nem entra no chão
  (a 0,03 do chão da conta: o topo do núcleo com a laje solta, o desenho cortado no lote, a rua), nenhuma célula dentro de prédio de pé
  (645 objetos com o meio num lote: o arrasado, a cauda presa, a parada, o rastro do rasgo); a laje solta debaixo de 7 objetos, em 6
  quedas (a revisão: só na pista; a prova pelo contrato, no mundo 22, acima).
- **O chão da parte c debaixo do avião** (`oChaoDaParteC`, novo): nas colunas que o `ObrasDaQueda.doChunk` escreve nas 30 primeiras
  quedas, as 30.525 do núcleo na mesma altura do chão do Carros (o topo, e a laje solta meio bloco acima), e nas 20.461 de monte o
  obstáculo do Carros nunca abaixo do monte da obra (igual em 3.029; acima no resto, de sobra: a coluna do monte é proibida). As provas:
  o chão sem a laje solta (a `Regra.LAJE_NA_BEIRA` desligada), 101 colunas do núcleo diferentes da obra (342 com a laje em toda beira
  da rua, antes da revisão); 18.343 montes acima da rua debaixo deles.
- **Os postes e o mobiliário da parte c** (`oMobiliarioDaParteC`, novo): os 4.240 veículos que o Estacionar põe nos chunks de 20 quedas,
  nenhum numa peça de baixo de um poste no estado da queda (o pé, o toco, o caído deitado, o virado para fora do núcleo), também sem o
  filtro único; os 163 batidos no poste, todos num poste que a queda deixa batido (o `NoPoste.batidoDePe`). A prova: a regra de antes do
  batido (o `NoPoste.conferir` sem perguntar à queda) com o filtro deixa 13 batidos num poste que a queda derruba, apaga ou deixa no toco
  (40 quedas).
- **Os jeitos:** 93 rasantes postos (pela grade 44, pela avenida 40, a parada 9); o mergulho, 17 de 21 pela cena (o nariz cravado 5, sem a
  fração do resto 7, a cauda de pé 5; antes da integração, 14). A parada no prédio: o nariz no térreo aberto em 3 das 9 (antes da parte b,
  nenhuma); nas outras, o entulho do desabamento da entrada (a parte b) e o aço do furo ficam no caminho do nariz, e ele fica na frente da
  fachada.
- **As seções** nos rasantes: 592 postas de 1.310 pedidas (591 antes da revisão da revisão: a deriva da cauda deitada no leito); as
  asas de fora em 12 quedas (antes, 7: os lotes arrasados já não são telhado), a de dentro em 3; a cauda em 56 de 93 rasantes, a deriva
  em 21. A cauda (a do plano para a posta): a presa do plano no mundo 11, 1 presa e 1 deitada no leito; nos mundos 11, 22, 33 e 55, 2
  presas de 4, com os 3 apoios da pose posta (29 e 24 contatos das caixas na laje, o centro de massa a 0,17 e 1,14 dentro do fecho; a
  prova, o chão girado 10°, sem fecho nenhum), e as outras deitadas no leito; sem a presa, a cauda deitada no leito em 4 de 4 (a prova,
  a regra de antes: o leito vazio em 4); o grupo da cauda nunca menor que pela conta de antes (a prova, a sobra do leito desligada: 1).
- **O tonel da asa no fogo:** a até meio raio do centro em 26 de 38 rasantes com fogo e o tonel no chão, 37 dentro do fogo; o nariz na
  cratera, 12 de 13 (a prova, só o buraco de sempre, 10).
- **Os jogados:** dos 388 tirados, 268 varridos, 107 voltam (39,9%), 2 empurrados na frente do nariz e 105 de lado; 6 queimados.
- **O custo:** a primeira conta 156 ms de CPU na mediana (p90 281; a trava, 300; na integração, 172), o avião sozinho 78 (p90 141; o
  teto, 150).
- **O resto do mundo igual:** o ermo, a Frota e os aviões dos aeroportos e das pistas com os hashes de antes; as cidades sem a queda sem
  plano nem filtro.

### O que o dono decide (a integração)
- **A cauda presa rara, e só no turbo-hélice:** o leito pede o eixo do voo atravessando o corpo de um prédio de 3 a 8 andares, antes de
  T, com a laje de todo andar debaixo do grupo da cauda inteiro; isso acontece em 4 das 609 quedas dos 5 mundos, e as 4 são do
  turboelice_regional (4 dos 118 rasantes dele; o jato largo, o médio e o regional, 0 de 377: o leito deles, mais largo, nunca cabe com a
  laje de todo andar; o `QuedaNaMetropoleTest.oLeitoEALajeDoPlano`, revisão da integração, 11/10/2026). E uma das 4, o hospital de 6
  andares, fica NO TELHADO INTEIRO (o corte só tirou o que estava acima da laje do teto: a cauda deitada no telhado, não presa no
  prédio); as outras ficam de 3 a 4 andares abaixo do teto (o edifício de 8, duas vezes, e o sobrado de 4, até o térreo). Pode ficar (a
  presa vira um achado raro do turbo-hélice; as outras ficam deitadas, e a presa que não coube deita no leito), ou a presa aceita o leito
  em mais prédios (sem a laje de todo andar: o vão da escada no meio dele) com menos chance de caber, ou pede o leito ao menos 1 andar
  abaixo do teto (sai o do telhado: 3 de 609).
- **A beira quebrada do leito** (⚑ proposta do agente, a revisão da integração, refeita na revisão dela: a margem plana de 1 bloco em
  volta do leito, os degraus que sobem para fora até a altura do corte em até 6 blocos, a rampa de entulho do andar esmagado em todo
  degrau, o contorno pelo ruído e o aço para fora em volta; o [[08-cidades-e-estradas]], "A integração"), ou o leito à faca de antes (o
  retângulo de paredes retas). A beira come mais do prédio em volta do leito: no sobrado de 4, quase todo o resto dele.
- **O nariz nos buracos de perto** (⚑ proposta do agente): ou o fundo plano na cratera, como o do ermo (muda a cratera de todo mergulho).
- **A parada no prédio com o nariz fora do térreo** (6 das 9): o entulho do desabamento da entrada e o aço do furo, da parte b, ficam no
  caminho do nariz. Pode ficar (o nariz na frente da fachada desabada), ou a parte b deixa o térreo da parada sem o entulho no rumo do
  avião.
- **A silhueta legível** (a escolha do plano, no [[08-cidades-e-estradas]], "A integração"): a nota prefere o rasgo de frente e com a
  deriva debaixo do telhado, sem exigir (como regra dura, a silhueta se perderia nas 54 quedas em que nenhum rasgo elegível é de frente);
  ⚑ proposta do agente, as fotos decidem.
- **A laje solta só na pista** (⚑ proposta do agente, a revisão da integração): o asfalto rachado solto só em cima do asfalto rachado,
  e nunca no queimado (não há laje queimada: bloco novo, pergunta ao dono); 17,5% das beiras na pista.

## A primeira rodada no jogo da queda na metrópole (11/10/2026: o que o no_mundo achou no avião)
A rodada m4a2h (os mundos teste_m4a2h e teste_m4a2h_todas, a semente 20261003; o roteiro e as outras anomalias, no
[[08-cidades-e-estradas]], "A primeira rodada no jogo") achou no "no_mundo" do `/dd metropole queda contar`, em cada queda, 1 ou 2 peças
com o vão de 1 bloco debaixo delas, 1 ou 2 colunas da face de baixo penduradas (o vão de 2) e, no mergulho, a cauda que a câmera não
achava ("a cena pôs null"). A causa de cada uma, lida no mundo salvo (um leitor de Anvil em Python) e no código, e o que mudou (cada
regra desligada só na prova: `QuedasNaMetropole.Regra`):
- **A peça com o vão de 1 bloco** (a cidade A, a peça de 3 × 4 em (-17.236, 8.201): as células a 60, o asfalto a 58, o 59 vazio): a
  rua de greide de meio bloco tem a laje (ou a faixa de pedestre de meio bloco) até uma estação e o asfalto inteiro depois dela; a peça
  encostou pela BEIRA do desenho na faixa de pedestre a 59,5, numa coluna onde ela não tem célula (a célula só fica onde a caixa da
  colisão tem meio bloco ou mais: a `Pegada`), e o resto ficou 0,5 acima do asfalto, dentro do contrato das cenas (o vão debaixo da face
  até 0,85: `CenasDosAvioes.VAO_DA_PECA`); as células todas no bloco de cima, e o no_mundo, que contava pelas células, achou o vão de 1
  em todas as colunas. Agora a PEÇA APOIADA (`Regra.PECA_APOIADA`, `Mesa.pecaApoiada`, só na queda na metrópole: o aeroporto, o ermo e a
  pista de terra ficam como estão): a peça solta só fica com o centro de massa em cima do que encosta no chão (o `apoiadaNoChao`, a
  regra da seção solta); senão tenta o lugar ao lado. O carro jogado fica como está (com a regra, a volta dos varridos caía de ~40% para
  ~29%, abaixo da trava; o vão de 1 bloco do jogo era só das peças). E o no_mundo conta os apoios pelo DESENHO (o ponto mais baixo de
  cada coluna contra a superfície do mundo, a laje contando meio), com as células à parte ([[05-ferramentas-de-teste]]).
- **As colunas penduradas da face de baixo**: na cidade A, o carro jogado em (-17.221, 8.253) com duas colunas sobre um BURACO DA PISTA
  (o `Estrada.pista` põe no buraco o `piso.buraco`: o AR em todo bioma menos o arenoso, a areia; o chão do mod Carros contava o asfalto
  inteiro, e o carro, apoiado na laje da calçada ao lado, ficou 2 acima do fundo do buraco). Agora o BURACO ABERTO
  (`Regra.BURACO_ABERTO`, o `ChaoDaMetropole`): o buraco é o obstáculo com o alto no fundo dele (nenhuma célula nele, e a face de baixo
  que passa por cima fica 1 acima do fundo, além do VAO_DA_PECA). As outras (pela avenida, a peça na beira do sulco; no mergulho, a seção
  na tigela em degraus) eram da conta pelas células (a coluna da célula de baixo com o desenho mais de meio bloco acima do ponto mais
  baixo dele): pelo desenho, no contrato.
- **A cauda do mergulho** ("a cena pôs null"): o mergulho (o nariz cravado, o que caiu do céu) e a saída (o destroçado) põem o avião
  pelas cenas do ermo (o `CenasDasQuedas`, o `CenasDosAvioes`), que não anotam onde ficou cada seção; o mergulho da rodada pôs 6 seções e
  nenhuma Posta, e a medida da cauda ficou vazia. Agora as POSTAS DO MERGULHO (`Regra.POSTAS_DO_MERGULHO`, `CenaDaCidade.postasDaMesa`):
  as seções que entram na mesa pela cena do ermo são anotadas pelo papel (o da ficha, pela ordem da seção: o nariz, o tonel da asa, a
  fuselagem, a cauda, a asa, o motor), e a cauda que ficou é a de pé no caiu do céu e a deitada no cravado e no destroçado (eles não dizem a
  pose).

### Medido (na conta, 11/10/2026: o QuedasNaMetropoleTest, o mundo 11 das Ruínas com a chave, 115 quedas)
- **A peça apoiada** (`aPecaApoiada`, novo): 0 de 1.549 peças soltas sem o centro de massa em cima do que encosta no chão do
  contrato (os jogados, a medida: 53 sem). A prova (a regra desligada, 10 quedas refeitas): 52 de 191.
- **O buraco da pista** (`oBuracoDaPista`, novo; e o contrato, com o fundo do buraco como o chão): 0 colunas de células do avião e
  dos jogados num buraco fora do núcleo e dos montes, nas 115 quedas. A prova (o chão de antes, 10 quedas refeitas): 19.
- **As seções anotadas** (`oMergulhoAnotaAsSecoes`, novo): 644 seções nas 115 quedas (21 mergulhos, 17 com seções), nenhuma sem a
  Posta; 61 quedas com a seção da cauda, nenhuma sem a cauda nas medidas. A prova (a regra desligada, 5 mergulhos refeitos): 20 seções
  sem a Posta.
- **Os jogados** (`osJogados`): dos 388 tirados, 268 varridos, 105 voltam (39,2%; a trava, 35%: com a peça apoiada também nos
  jogados, a primeira versão desta rodada, 77, 28,7%, e 249 recusas "jogado_sem_apoio_no_chao").
- **O contrato** (`oContratoDoAviaoNaCidade`): 115 quedas (110 com seções), 2.298 objetos, nenhum problema, com o fundo do buraco da
  pista como o chão dele (a primeira versão, com o buraco como a coluna que a conta não sabe, achou 4 faces de peças do mergulho sobre um
  buraco: o buraco é agora o obstáculo no fundo dele); o custo, a primeira conta 141 ms de CPU na mediana (p90 250; a trava, 300).

Vizinhos: [[00-mapa]] · [[09-os-carros]] · [[12-os-aeroportos]] · [[05-ferramentas-de-teste]] · [[../aprendizados/a-mancha-grande-vira-pele-de-onca]]   Origem: [[transportes-m4a1]] · [[ajustes-antes-do-m4a2]] · [[nada-com-cara-de-padrao]] · [[arte-texturas-e-modelos]]
