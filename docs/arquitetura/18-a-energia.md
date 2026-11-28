---
title: A energia — a rede elétrica morta do mundo de antes (a frente 1E da atualização de variação)
atualizado: 28/11/2026
cobre: a frente 1E da atualização de variação (mod Ruínas, mod Carros e devilsden_dev) — os postes das rodovias por regime (estrada/RedeDaRodovia, PostesDeLuz) e os fios desenhados (estrada/FichaDosFios, bloco/FiosBlockEntity, client/FiosRenderer), o poste de madeira, a cruzeta e o isolador (bloco/PosteDeMadeira, bloco/Cruzeta, bloco/IsoladorDoPoste, BlocosDaEnergia, client/CamadasDaEnergia, lab/gera_energia.py), as subestações das cidades e as linhas de alta tensão (o pacote energia: SubestacoesDasCidades, SubestacoesDoMundo, LinhasDeTransmissao, LinhasDoMundo, TorresDaLinha, DesenhosDaEnergia, ObrasDaEnergia), a subestação de cada planta industrial (industria/Desenhos), o carro no poste de madeira (Carros, NoPoste), os testes RedeDaRodoviaTest, SubestacoesTest, LinhasTest, PreviaDaEnergiaTest, PostesDeLuzTest, PlantaDaIndustriaTest, NoPosteTest e RodoviasDeAntesTest, o comando /dd energia (IrNaEnergia), as peças 25 a 32 do /dd postes e o roteiro variacao-energia.txt; desde 30/10/2026 (a decoração parte 3, a frente 2B), a base 7 dos fios: o estilo do fio (o material, o desbotado, o enfeite), as pontas fora dos postes, os enfeites no vão, as quedas curtas, o nó dos fios e a âncora do estai (BlocosDaEnergia), e a vitrine /dd fios vitrine (VitrineDosFios)
---

# A energia (a frente 1E da atualização de variação, 17/10/2026)

## O que é

O pedido do dono está em [[../design/01-capitulo-1-ambientacao]], "A atualização de variação (pedido do dono, 16/10/2026)", o item 3:
"postes de iluminação nas rodovias, de metal nas grandes cidades e de madeira nas pequenas, com fiação visível, e desgaste (caídos, tortos,
quebrados, fios no chão, alguns sem fiação); torres de alta tensão e subestações em cada cidade (algumas podem não ter); uma subestação
própria dentro de cada planta industrial". A rede é a do mundo de antes, morta (nada aceso, nada liga): a energia como moeda da lore
combina com o furto de cabo. Tudo o que não está entre aspas é proposta do agente; as frequências são as do plano da variação
(`docs/design/estudos/variacao/plano.md`, a seção 5.4), medidas nos testes.

| parte | o que tem |
|---|---|
| a rede da rodovia | os postes por REGIME de pedaço (o metal com o isolador perto das metrópoles, a madeira com a cruzeta perto das vilas, a madeira sem fio, o vazio), de um lado só, com os estados novos (o torto, o inclinado, o sem cruzeta) e a sequência derrubada |
| os fios | desenhados no cliente (não são bloco: nenhum chunk os corta), os meios-vãos de cada poste de pé, o fio ao chão, o partido pendurado, os fios no chão da sequência derrubada |
| as subestações das cidades | 85% das metrópoles (a grande, do desenho da indústria, em variações) e 60% das vilas (as 3 formas da subestação da planta × o porte × o lado: 6 formas), na franja, na beira da rodovia da linha |
| as linhas de alta tensão | ao longo da rodovia entre duas cidades com subestação, de um lado só, terminando na subestação da franja; as torres a cada 180 a 260 |
| a subestação de cada planta | a cabine, o pátio de alambrado ou o H de dois postes, num lugar vazio de cada lote de metalúrgica, química e silos ([[15-a-industria]]) |
| o carro no poste de madeira | o batido de madeira também tem o carro (o NoPoste do Carros, com o sorteio próprio) |

## Como funciona

> **Desde a J2 (26/11/2026):** o "raio" das folgas desta página é o do DISCO do povoado, 30% maior na área no jogo (a metrópole
> de 433 a 593, a vila de 103 a 171, a ruína de 16 a 39; [[08-cidades-e-estradas]]): as zonas das linhas e as subestações partem da borda do disco maior; o resto é o de antes.

### A rede da rodovia (RedeDaRodovia, PostesDeLuz)

- **Os pedaços** (`RedeDaRodovia.pedacos`, conta pura pelo trecho; o Desgaste.dado com a semente do trecho, os canais 2000 a 2013): a
  zona de cada ponta (a metrópole: do centro até o raio + 500 a 1.400, ILUMINADA; a vila: até o raio + 200 a 700, MADEIRA) e o meio em
  pedaços de 400 a 1.200 (o último engole o resto curto): MADEIRA 45%, MADEIRA_SEM_FIO 15%, VAZIA 40%. As zonas que se encontram viram um
  pedaço só (o mesmo regime) ou dividem na proporção. Cada pedaço com o seu LADO (um lado só: o fio visível pede os postes seguidos do mesmo
  lado; o padrão da pergunta 8) e os seus fios (2 no metal; 3 ou 4 na madeira com fio: o neutro em 50%). ⛑ A zona da vila foi calibrada
  pela cobertura (o plano dizia raio + 300 a 900; com ela, 89,8% da rodovia com poste, acima do alvo de 85 a 88%).
- **Os postes** (`PostesDeLuz.daEstacao`): as estações de hoje (a cada 36, no meio do espaço; nunca a menos de 80 das pontas nem no
  trecho destruído); a madeira só nas estações pares (o passo de 72); nenhum no pedaço vazio; o lado é o do pedaço; o DADO 31 de cada poste
  fica, e o regime só muda os cortes: o metal, batido 3,5 / inteiro 58 / torto 6 / toco 12 / caído 12 / sumido 8,5; a madeira com fio,
  batido 2,5 / inteiro 63,5 / inclinado 8 / toco 8 / caído 10 / sumido 4 / sem cruzeta 4; a madeira sem fio, batido 2 / inteiro 48 /
  inclinado 8 / toco 14 / caído 14 / sumido 10 / sem cruzeta 4 (o torto e o inclinado no teto de 10% dos postes). O `Poste` ganhou o
  FEITIO (o SIMPLES de antes, o METAL da rede, a MADEIRA); os estados novos ficam no fim do `PostesDeLuz.Estado` (o código de antes não muda).
  A madeira de pé tem 7 ou 8 de altura; o inclinado, o toco de 4 a 6 e o alto dobrado (meia, ou forte em 25%); o batido, o toco de 1 ou 2 e
  o alto dobrado para fora da pista.
- **A sequência derrubada:** em 1 de cada 12 pedaços de madeira com fio, de 3 a 7 postes seguidos caídos, com os fios na pista.
- **As peças** (`PostesDeLuz.pecas` e `daMadeira`, as partes de antes: o POSTE é o tronco, o DEITADO o caído, o TORTO o alto dobrado e o
  BRACO a cruzeta, de 3 blocos de través da pista: o meio com o alto do tronco e as duas pontas; o bloco de cada uma sai do feitio na
  `Estrada.estadoDaPeca`). O isolador do metal fica no alto do cotovelo; a Estrada o põe depois das peças, só no poste que ficou inteiro.
- **Os leitores dos postes** (o `perto`, o `daEstacao`, o `entre` e o `doTrecho` mudam juntos): as placas da rodovia (a Sinalizacao desvia
  do poste), o carro do poste (o NoPoste), a passagem de nível e a Estrada. A cidade não lê poste de rodovia.
- **No mundo** (`Estrada.postes`): o poste da conta que o mundo não tem não nasce (`RedeDaRodovia.apagaNoMundo`: a pegada encosta num
  bloqueio militar, na caixa dele, ou no alcance de um sítio: o distrito, a base, o presídio, o aterro sanitário, a subestação); o poste de
  madeira, o alto torto, a cruzeta e o isolador contam no `daEstrada` (o vizinho gerado depois não limpa o caído do acostamento).
- **A regra de antes** (`RedeDaRodovia.naRegraDeAntes`, um ThreadLocal, só nas provas): o trecho num pedaço só (ANTIGA), e a conta é a de
  antes, poste a poste (o lado alternado, o passo de 36, os cortes de antes, o metal sem o isolador, nenhum apagado).

### Os fios (FichaDosFios, FiosBlockEntity, FiosRenderer)

- **A ficha** (conta pura): cada poste de pé que segura fio (o INTEIRO do metal e da madeira) desenha os DOIS MEIOS-VÃOS dele (do alto
  até o meio do vão, para os dois vizinhos do mesmo pedaço: o fio não some inteiro quando um chunk descarrega); para o vizinho caído,
  quebrado, torto, inclinado ou sem cruzeta, o vão inteiro com o fio ao chão (a 40% do vão ele encosta no chão e segue até o pé do vizinho);
  para o vizinho que sumiu (ou a estrada que sumiu), os fios partidos pendurados; o vizinho de fora do pedaço, o apagado e o de dentro da
  metrópole (o pedaço que virou rua) são a ponta da linha: nada. O vão (a semente do trecho e o k menor: o mesmo dado dos dois lados):
  ESTICADO (o metal 74%, a madeira 76%), SEM_FIO (até 92%) ou um fio PARTIDO pendurado; na madeira sem fio, nenhum. A flecha, de 1,5 a 2,5%
  do vão. O toco de cada poste da sequência derrubada guarda os fios no chão até o próximo, puxados para a pista no meio do vão.
- **A curva** (`Fio.em`): a parábola y(t) = (1 − t)·yA + t·yB − 4·f·t·(1 − t); a ponta de cá corrigida do degrau do poste que a Estrada pôs
  um acima ou abaixo da conta (a correção some até o meio: os dois meios-vãos se encontram na conta). As pontas: no metal, os 2 isoladores
  do alto (a 0,25 de cada lado, de través da pista); na madeira, os 3 isoladores da cruzeta e o neutro, 1 abaixo.
- **O BE** (`FiosBlockEntity`, o block entity `fios`): guarda os pedaços relativos ao bloco (os float pelos bits num vetor de inteiros), no
  isolador, no meio da cruzeta, no toco de madeira e na ponta da torre; vai ao cliente com o chunk (o molde do `CancelaBlockEntity`).
- **O desenho** (`FiosRenderer`): cada pedaço é uma fita de 24 pedaços como a guia do jogo (o `RenderType.leash()` do 1.20.1: a cor por
  vértice e a luz, a tira que vai e volta), cinza-escuro, de 1/16 de bloco (os cabos da linha, 1/10; o para-raios, 0,065), com a luz de cada
  ponta. A ponta que faltou: o meio-vão cujo poste da outra ponta está num chunk carregado e não tem o bloco do alto da rede (a um bloco
  para cima ou para baixo) vira o pendurado. `shouldRenderOffScreen` verdadeiro, a `GuardaDoQuadro` com a caixa dos fios, até 128 blocos nos
  postes e 256 nas torres (desde a R-A2 da Alpha, 19/11/2026, vezes o fator `FIOS` do `Desenho` do núcleo, que a G3 escreve; hoje 1,0).
- **O aviso no log** (a investigação da L3, 21/11/2026): o 1º carregamento de um chunk recém-gerado avisa "Tried to load a block entity ... but failed" no poste RETO e na cruzeta PONTA (1.331 avisos nos logs de 21/11, todos nesses dois estados). É só ruído. Os dois blocos são `EntityBlock` em todos os estados; a geração do jogo grava um marcador DUMMY para todo estado de um `EntityBlock` (`WorldGenRegion.setBlock`, l. 294-309); no carregamento (`LevelChunk.postProcessGeneration`, l. 521-525, e o `promotePendingBlockEntity`, l. 530-548), o RETO e a PONTA não criam o BE, de propósito (ali não há fio), o aviso sai uma vez e o marcador se descarta. Nada se grava, e nenhum fio some: os fios moram no TOCO, no MEIO e no isolador, cujos BEs a geração cria e enche antes. Fica assim: os consertos (o BE vazio em todo estado, milhares a mais no chunk e no desenho; tirar o marcador na geração; separar os blocos, que muda as digitais; um mixin só para calar o aviso) custam mais do que o ruído.

### A base 7 dos fios (a decoração parte 3, a frente 2B, 30/10/2026)

A base comum que a lista da decoração 3 pediu (`docs/design/estudos/decoracao3/lista.md`, 3.3, a base 7, os enfeites nos fios: um segundo
material, a fita zebrada; as pontas fora dos postes da rede; o enfeite no vão; as quedas curtas); quem usa: a `fita_zebrada`, o
`preso_no_fio`, os estais das `antenas_da_base` ([[16-as-bases-militares]]) e o `transformador_de_poste`. Tudo é proposta do agente.

- **O estilo** (`Fio.estilo`, um inteiro guardado junto do bit do confere: o vetor do BE de antes lê igual, o estilo 0 é o cabo de antes):
  o MATERIAL (o `CABO`, o `ESTAI` de aço cinza-claro e mais fino, a `FITA_VERMELHA` e a `FITA_AMARELA` da fita zebrada, de listras de 2
  pixels e mais larga, e a `LINHA` fina e clara da pipa), o DESBOTADO (a cor mais clara, a fita ao sol), o ENFEITE e o ponto t dele no
  vão, o EXATO (a ponta sem a correção do degrau do poste) e a variante.
- **As pontas fora dos postes** (`FichaDosFios.pontaEm`): o CONE, o CAVALETE, o POSTE de luz, o batente da PORTA, a ÂNCORA e o MASTRO;
  o cliente confere o bloco da ponta pelo `BlocosDaEnergia.seguraFio` (o que não confere vira a ponta pendurada: a fita caída do cone que
  falta).
- **O enfeite no vão** (`FichaDosFios.comEnfeite`): a PIPA presa no fio com a linha até o chão, a ARMAÇÃO de pipa sem o papel, o TÊNIS
  pendurado pelos cadarços e a SACOLA, desenhados pelo `FiosRenderer` como quadros e varetas no ponto t do vão (a caixa de desenho desce
  1,3 para o enfeite não sumir). Desde a F1 da rota nova (27/11/2026), pela coerência com o tênis do poste da vila: cada pé do TÊNIS é uma
  caixinha 3D de 4,5 × 2 × 2 px de bico para baixo (o cabedal de 1,5 px e a sola de 0,5 px do lado de fora, os 6 lados com o tom de cada
  um, a `caixa`), e o cadarço tem 1 px, a grossura do cabo (a `grossa`, a fita em X), nas cores do tênis do poste (desde a revisão da F1: o
  cabedal azul desbotado, a sola clara amarelada e o cadarço no cinza do cabo); antes, um quadro chapado de 4 × 4 px (3 de lona e 1 de sola,
  não "4 × 2" como dizia o comentário) que sumia de lado.
- **As quedas curtas** (`FichaDosFios.queda`: a ponta solta de 0,4 a 1 bloco até o chão; `FichaDosFios.noChao`: o cabo deitado por vários
  pontos no chão, o do gerador até a lona; o estai do mastro caído também deita).
- **Os blocos que seguram** (`BlocosDaEnergia`): o NÓ DOS FIOS (`no_dos_fios`, invisível, sem colisão, substituível, sem item: guarda os
  fios onde não há bloco de ponta, a fita entre os cones e o cabo no chão) e a ÂNCORA DO ESTAI (`ancora_do_estai`, o bloco baixo de
  concreto com o olhal: guarda os estais). A obra leva os fios nas coordenadas dela (`Obra.FioNaObra`), e o chunk os grava no BE de quem
  segura (`ObrasDaBase.prenderFios`).
- **As provas:** a ida e volta do vetor (o `CampanhaTest`: o fio de cada material, enfeite e ponta sai igual), os 3.096 estais das bases
  presos numa âncora que a obra entrega; a vitrine `/dd fios vitrine` (o `VitrineDosFios` do devilsden_dev, as fotos do roteiro
  `d3-2b.txt`, [[05-ferramentas-de-teste]]).

### As subestações das cidades (SubestacoesDasCidades, SubestacoesDoMundo, DesenhosDaEnergia)

- **Quem tem:** 85% das metrópoles e 60% das vilas (o dado da cidade com o `SAL_SUBESTACAO`, os canais 1960 a 1963; o padrão da pergunta 5).
- **O lugar:** na FRANJA, na beira da rodovia: primeiro a rodovia da cidade que tem a linha (do lado dela), depois as outras (dos dois
  lados; a subestação fica sem a linha); a raio + 30, 50, 80, 120, 170, 240 ou 320 do centro; de frente para a rodovia, a 16 a 28 do eixo
  (nenhum canto a menos de 14); o chão na altura da pista na estação (o chão cru a até 6 dela, 8 na metrópole), o acesso de cascalho do
  portão até o acostamento, na mesma altura (a Estrada faz o talude por cima: na altura da pista, nada muda). Longe de tudo
  (`SubestacoesDasCidades.livre`: as outras vias, o trilho a mais de 30 do eixo e as reservas dos terminais e das estações
  (`CorredorDoTrilho`, desde a revisão), as cidades, os prédios das plantas, os sítios, os bloqueios militares, as pistas, as quedas, os
  aeroportos, os vulcões); os motivos dos candidatos contados (`SubestacoesDasCidades.motivos`, no `/dd energia contar`).
- **O desenho:** a da METRÓPOLE é a do lote SUBESTACAO da indústria em variações (de 34 a 42 de frente e 28 a 34 de fundo; 2 a 4
  transformadores na frente, a casa de comando de um lado ou do outro, 1 ou 2 pórticos, 1 ou 2 torres de chegada no fundo: a primeira
  recebe a linha; o alto dela com a tampa, como a da linha); a da VILA, as 3 formas da subestação da planta (a cabine, o pátio, o H de
  dois postes) × o porte × o lado (6 formas pela forma e o porte). Na cabine pequena, o transformador fica 1 mais para a frente e o mastro de
  chegada vai na cerca do fundo (na grande, atrás do transformador).
- **No chunk** (`ObrasDaEnergia`, depois do aterro sanitário e antes das ruas): o chão da cerca e do acesso no nível, a mistura de 6
  voltando ao natural, as árvores derrubadas; a obra girada pela frente.

### As linhas de alta tensão (LinhasDeTransmissao, LinhasDoMundo, TorresDaLinha)

- **Quem tem:** a rodovia entre duas cidades com a subestação sorteada, com a chance de 0,8 se uma ponta é metrópole e 0,5 entre vilas
  (`SAL_LINHA`, os canais 1980 a 1988), de UM lado só, a 44 a 70 do eixo (e mais longe que o fundo das subestações das pontas + 14).
- **As pontas:** a subestação da franja da cidade (quando ela fica nesta rodovia e deste lado): a torre da ponta desenha o vão inteiro até a
  chegada dela (a torre de chegada da metrópole, o pórtico, o mastro da cabine ou os postes do H); sem ela, uma torre de ancoragem a 70 da
  beira da cidade. A linha nunca atravessa a cidade ([[../aprendizados/a-ligacao-termina-na-primeira-rua]]).
- **As torres** a cada 180 a 260, deslizando ±8, 16 ou 24 ao longo da rodovia para fugir do que houver (o mesmo `livre`, com o pé a mais
  de 24 do eixo); sem lugar, a torre não nasce, e um vão de mais de 520 parte a linha. A torre é a da indústria (`Desenhos.corpoDaTorre` e
  `bracosDaTorre`: a mesma função no lote SUBESTACAO, nas subestações e na linha), de 28 a 36, os braços de través da linha (ao longo de x,
  de z, ou nas diagonais com a VIGA_DIAGONAL de canto a canto, que deixa a perna inteira onde a cruza), a TAMPA no alto do corpo
  (`Desenhos.tampaDaTorre`: o anel de cima e o meio, que ligam o mastro às pernas) e a PONTA_DA_TORRE no alto do mastro com os cabos. Os
  braços entram depois do `Obra.suporte` (as vigas da diagonal só se tocam pelos cantos). Os estados: inteira 85%,
  sem um braço 8%, partida 4% (o corpo até 45 a 60% e o monte de vigas ao lado; os cabos dos dois vãos no chão), só as pernas 3%; os vãos:
  os 4 condutores e o para-raios 85%, sem cabo 10%, um condutor partido pendurado 5%; a flecha de 3 a 4,2% do vão.
- **No chunk** (`ObrasDaEnergia`): o mato e as árvores do pé saem, cada sapata desce em concreto até o chão do mundo, a obra no lugar (o
  monte de vigas da torre partida deita no chão de cada coluna, não no do meio da torre); a ponta guarda os cabos dos dois meios-vãos.

### Os blocos (BlocosDaEnergia, lab/gera_energia.py)

`poste_de_madeira` (o tronco de 6 px em pé, o toco com as lascas, o deitado no chão), `poste_de_madeira_torto` (o alto dobrado, meia e
forte, no molde do poste torto de metal), `cruzeta` (o meio e a ponta, com os isoladores de porcelana encardida), `isolador_do_poste` (a
mão-francesa com os 2 isoladores), `viga_diagonal` (a viga de metal de canto a canto), `ponta_da_torre` (o mastro do para-raios) e o block
entity `fios`. As texturas por código (o eucalipto cinza do sol com as rachaduras, os anéis do topo, a madeira de dentro das lascas, a
travessa escura com o escorrido dos parafusos, a porcelana, o aço galvanizado com os pontos de ferrugem; a viga e a ponta usam a textura da
viga de metal de hoje). Sem fogo: a madeira não pega da lava. Sem palavra, sem pictograma. Os nomes da reserva que ficaram para depois:
`braco_da_luminaria` e `placa_da_torre` (a placa com o número); o `transformador_de_poste` entrou na 3O (abaixo).

### O carro no poste de madeira (Carros, NoPoste)

O batido de madeira tem o carro como o de metal: o mesmo tipo (`NoPoste.tipo`, intacto: o `MilitaresTest` fica igual), o mesmo amassado
(o `Amassado.POSTE`), com o sorteio próprio (`NoPoste.SAL_DA_MADEIRA`, 0xCA77_0048, da reserva do plano: o carro do poste de metal fica o
mesmo) e o tronco mais grosso (3 px de raio). O batido cujo poste a rede apaga no mundo (`RedeDaRodovia.apagaNoMundo`) sai pelo
`NoPoste.semPosteNoMundo` (a revisão: 11 dos 199 batidos do mundo 11 ficavam batidos no nada), que o `Frota.daEstrada` chama depois do
`NoTrilho.conferir` (desde a costura da integração da onda 1, 17/10/2026; com os aterros sanitários da 1L e as caixas dos acampamentos da 1C,
14 dos 199). Só nas provas, o `NoPoste.semConferirOMundo` desliga a linha (a Frota de antes da costura).

### O transformador de poste e a seccionadora (a decoração parte 3, a frente 3O, 31/10/2026)

⚑ Proposta do agente, para o dono julgar nas fotos; a chave é a `RegraDa3O` (na regra de antes, nada disto).

- **O TRANSFORMADOR DE POSTE** (a ficha LA 8): a conta é a `RedeDaRodovia.transformador` (os canais 2014 a 2016, a chance 0,13), só nos
  postes de madeira inteiros das zonas das vilas (onde a rede dá luz às casas), nunca em dois postes seguidos. O estado: NO POSTE (2 abaixo
  da cruzeta, com as QUEDAS CURTAS das três buchas até os isoladores: os fios guardados no block entity do próprio transformador),
  ESTOURADO (o queimado estático: a tampa aberta, a bucha partida sem fio; nada aceso), CAÍDO amassado no chão do acostamento junto do pé,
  SAQUEADO (caído e aberto: o cobre levado) e PENDURADO (no poste inclinado, junto do alto do toco). No mundo: `estrada/TransformadorDePoste`
  (o gancho na `Estrada`, depois dos fios: só onde o mundo tem ar; o pé do caído, em chão firme). O bloco `transformador_de_poste` (uma
  `PecaComFios`: a FACING para longe do poste, a forma, a cor). **Medido** (o `Frente3OTest`): 221 de 1.943 postes de madeira das zonas
  das vilas (11,4%: 1 a cada ~9), {NO_POSTE 187, ESTOURADO 34, CAIDO 26, SAQUEADO 21, PENDURADO 19}, 629 quedas de bucha.
  ⚑ **A resposta do dono (01/11/2026: "reforçar a fuligem; é barato e resolve o problema"; o conserto de 05/11/2026):** o estourado quase
  não se distinguia do inteiro de longe. A forma e a conta ficam; mudam as texturas do `lab/obras_3o.py`: a `transformador_estourado` (os
  lados e as aletas) é a FULIGEM ESCORRIDA preta e grossa (a faixa de cima toda queimada, os escorridos largos de 2 a 4 colunas até perto do
  pé, a ponta de cada um na tinta queimada marrom, só umas tiras da tinta de antes); as tampas na `transformador_topo_estourado` (o disco
  preto com a borda queimada); e no modelo do estourado (`transformador_de_poste_1_*`) o FUNDO QUEIMADO pela tampa aberta (o disco
  `transformador_dentro_estourado` 1 px abaixo da boca: antes se via o vazio, o cilindro só tem as faces de fora) e a QUEBRA PRETA da bucha
  partida (a fuligem em volta do toco). Nada aceso. As digitais de posição não mudam (só o modelo e a textura). A prova é o
  `TransformadorEstouradoTest` (o mínimo do ponto): a luminância média do lado do estourado (as linhas 3 a 14, as que o tanque mostra) é 33,7,
  contra 108 a 109 do inteiro (o teste pede no máximo a metade), quase preta em 73% (pede 50%) e no alto em 99% (pede 80%); a de antes era
  85,9, sem nenhum quase preto. E o modelo do estourado com as tampas e o fundo queimados. No jogo (as rodadas `d3-respostas`), o estourado
  e o inteiro a 10 blocos no poste e lado a lado na vitrine: o preto se lê de longe.
- **A CHAVE SECCIONADORA** (a ficha IN 17; o bloco `chave_seccionadora`, uma `PecaComVariante`: aberta, fechada, desencontrada, sem lâmina,
  com o isolador quebrado, a lâmina caída e o comando de manivela): no lote SUBESTACAO e nas subestações das plantas ([[15-a-industria]]) e
  nas das cidades (o `DesenhosDaEnergia` chama o `Obras3O.naSubestacaoDaCidade` depois do suporte, na semente do desenho com o sal): na da
  METRÓPOLE, a fileira de 3 na frente de cada transformador (v = 12, entre os tanques e o pórtico; 70% das subestações, 85% dos
  transformadores), o carretel (40%) e a placa do raio no alambrado (60%); na da VILA, a subestação pequena (no pórtico do pátio, 40%; a
  placa, 50%). A subestação da cidade não é mobiliada pela decoração (a máscara da 3O vale só nos lotes da indústria). **Medido:** a
  seccionadora em 138 de 194 subestações da metrópole (71%) e em 219 de 1.671 das vilas (13%); a prova do limite: 986 células mudadas,
  todas da 3O.

## As medidas e as provas (17/10/2026)

| o quê | o alvo e o teto (o plano §5.4) | medido |
|---|---|---|
| a rodovia com poste | 85 a 88% | 86,1% (uma região de 24 × 24 km do mundo 11, 113 rodovias, 204 km de pé; `RedeDaRodoviaTest.aCoberturaDaRegiao`); com fio, 79,4% |
| os vãos entre dois postes de pé com fio esticado | 60 a 80%, teto 85% | 74,6% (2.697 vãos, as 252 rodovias perto das metrópoles) |
| fio esticado para um poste que falta | nunca | nenhum (o `RedeDaRodoviaTest` confere cada meio-vão) |
| o poste torto (o torto e o inclinado) | teto 10% | 6,5% |
| a sequência derrubada | ~1 a cada 15 km | 5,9 por 100 km |
| a subestação das cidades | 85% das metrópoles, 60% das vilas; nunca 100% | 95 de 115 metrópoles (83%; 97 sorteadas), 45 de 86 vilas (52%; 46 sorteadas, o sorteio desta amostra) |
| a forma da subestação da vila | ≥ 6 formas, nenhuma acima de 25% | 6 formas, a mais comum 24% |
| a rodovia com linha ao lado | 15 a 35% dos km, teto 45%; nunca as duas margens | 24,8% (348 rodovias, 755 km; 124 linhas); um lado por linha |
| a torre caída (a partida e a só com as pernas) / o vão sem cabo | teto 15% / 30% | 5,0% / 10,2% |
| a subestação da planta | 100% dos lotes; 3 formas; a mais comum ≤ 50% | 100% de 600 lotes; a cabine 40%, o H 35%, o pátio 25% |

- **As digitais** (o plano §10): o `RodoviasDeAntesTest` muda de propósito a da FROTA (0xA0C92AE02A809713 → 0x1C3737F8AA497EB6; 5.046
  carros → 4.974) e a das PEÇAS (0x78098DD2303BE189 → 0x912765FAFBC4698A); a dos PNEUS fica (0x08CA2B613D93D4E8). A PROVA DO LIMITE:
  `naRegraDeAntesDosPostesAsDigitaisSaoAsDeAntes` (a mesma conta na regra de antes dos postes dá as três de antes, uma a uma). O
  `PostesDeLuzTest` prova as ruas e as avenidas iguais e as rodovias, na regra de antes, poste a poste. O `PlantaDaIndustriaTest` prova
  que a subestação da planta só muda o canto dela (o lote sem ela dá as mesmas colunas fora do retângulo e os mesmos veículos).
- **O resto igual** (o build inteiro de 17/10/2026, 49 min, os 134 testes das Ruínas, do Carros, do dev e da decoração): o `HashDeAntes`
  (o `QuedaNaMetropoleTest`: a planta e a sinalização das cidades não leem o poste de rodovia), o `MilitaresTest` (o `NoPoste.tipo` intacto),
  o `FrotaSemAQuedaTest` (só as ruas), os sítios de antes (as pistas, as quedas, os distritos, as bases, os presídios: ninguém de antes lê a
  rede) e os 13 testes de tempo.
- **O custo** (só impresso; nenhum teste afirma tempo): as 252 rodovias da rede em ~26 s (os fios de todos os postes: 27.466 pedaços); as
  subestações de 201 cidades em ~29 s; as linhas de 348 rodovias em ~29 s.
- **As prévias** (`PreviaDaEnergiaTest`): as subestações (3 da metrópole, as 6 formas da vila, as 3 da planta), as torres (a reta e a
  diagonal, nos 4 estados) e os fios de lado (um pedaço ILUMINADA, um MADEIRA e uma sequência derrubada).

## O preso no fio (a decoração parte 3, a frente 4R, 10/11/2026)
O enfeite da base 7 (a `FichaDosFios.Enfeite`, que o FiosRenderer já desenhava) entra na rede de madeira perto das vilas: a
`FichaDosFios.doPoste` pergunta ao `Rua4R.fioEnfeitado` no vão esticado do poste de k menor (um só por vão; nada na regra de antes): a
chance é o vão em blocos sobre 760 (um a cada ~1.600 a 2.000 blocos de rede, a ficha pedia de 1.500 a 3.000), só se uma ponta do trecho é
vila e o poste fica a até o raio dela mais 600. O enfeite (a pipa 40%, a armação 25%, o tênis 25%, a sacola 10%) no ponto de 0,55 a 0,95 do
meio-vão; a pipa com a LINHA pendurada até o chão em 45% (a queda de material LINHA). Medido (o Frente4RTest): 61 enfeites em 97 km de rede
de madeira perto das vilas (a pipa 32, a armação 13, o tênis 10, a sacola 6; a linha 17). A pipa, a armação, o tênis e a sacola também no alto
de 2,7% dos postes das ruas das vilas (o bloco `pipa_presa`, a Rua4R) e a pipa na árvore morta da praça (o Obras4R).

## O comando e o roteiro

`/dd energia ir subestacao|torre|vao|poste|linha INDICE VISTA DIST ALT` (as centenas do INDICE escolhem a família: na subestação, 100 a da
metrópole e 200 a da vila; na torre, 100 a que não está inteira; no poste, 100 o metal com fio, 200 a madeira com fio, 300 a madeira sem fio,
400 o da sequência derrubada, 500 o caído com o fio ao chão e 600 o de pé com um fio partido pendurado; o poste só sai se o mundo o tem) e
`/dd energia contar RAIO` (no log); os estados do poste pelo `/dd ir_rua` (poste_torto, poste_inclinado,
poste_sem_cruzeta, poste_caido, poste_batido); as peças 25 a 32 do `/dd postes` (VitrineDosPostes). O roteiro:
`mods/dev/roteiros/variacao-energia.txt`, no mundo novo `teste_var_energia` (a semente 20261003); a foto só prova se o log diz
`[roteiro] criando o mundo` ([[../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).

## A revisão da frente (17/10/2026)

A rodada de revisão do plano (§2.4) achou e consertou, no mesmo ramo:

- **A torre da linha sem a ponta e sem os cabos:** o mastro ficava a um bloco do braço de cima, solto, e o `Obra.suporte` o tirava com a
  `PONTA_DA_TORRE` (o BE dos cabos): no jogo, nenhuma torre teria cabo. Agora a tampa (`Desenhos.tampaDaTorre`) liga o mastro às pernas, na
  torre da linha e na de chegada da subestação da metrópole (o lote SUBESTACAO de antes não a chama: fica igual).
- **A torre da diagonal sem os braços:** as vigas da diagonal só se tocam pelos cantos, e o suporte (pelas 6 vizinhas) as tirava; agora os
  braços entram depois do suporte, e a viga diagonal não corta a perna onde a cruza (`porSeVazio`). O `LinhasTest.osCabosPrendemNaObra`
  confere, nos 4 giros, a ponta e uma corrente em cada ponta de cabo; o `SubestacoesTest.aChegadaDaLinhaPrendeNaObra`, cada chegada.
- **O mastro da cabine pequena atravessava o tanque** do transformador (e o tanque comia a cerca do fundo): consertado (acima).
- **O monte da torre partida no ar** (no morro, 17 de 110 células até 3 blocos acima do chão): deita no chão de cada coluna.
- **As pontas da cruzeta sem o meio** (o meio não coube, as pontas ficavam no ar): só com o meio.
- **O trilho:** o `livre` das subestações e das torres não olhava o trilho (no mundo 11, nenhuma caiu nele; uma torre a menos de 30): agora o
  corredor do trilho + 8 (`CorredorDoTrilho`).
- **O roteiro:** o caído com o fio ao chão e o fio partido pela família 500 e 600 do `/dd energia ir poste` (o `/dd ir_rua poste_caido` pegava
  o mais perto, até o da rua, sem fio), e o poste só sai se o mundo o tem.
- **A costura da integração da onda 1 (17/10/2026):** o `Frota.daEstrada` chama o `NoPoste.semPosteNoMundo` depois do `NoTrilho.conferir`.
  As digitais do `RodoviasDeAntesTest` no código juntado: a FROTA 0xD1CB6FC5DF054B5F (4.974 carros → 4.960: saíram os 14 batidos em postes
  que o mundo apaga, em 13 dos 252 trechos, e nada mais), as PEÇAS 0xFB6E897A144C08D0 (com as peças da 1V; no merge, antes da linha,
  0x659A0367FA85CCA8), os PNEUS iguais. As provas: `naRegraDeAntesDosPostesAsDigitaisSaoAsDeAntes` (na regra de antes dos postes, a Frota e
  os pneus do commit de reserva e as peças da 1V, com o sorteio delas o do commit de reserva; trecho a trecho, as peças só mudam onde a
  Frota mudou) e `soSaemOsBatidosDosPostesQueOMundoApagou` (sem a linha, a Frota da 1E e as peças do merge; com ela, a Frota de antes
  menos os batidos, o resto na mesma ordem). Com os aterros reais da 1L, o `LinhasTest` dá 965 torres (968 no ramo da 1E: os sítios dos
  aterros) e o resto igual; o `RedeDaRodoviaTest` e o `SubestacoesTest` (as 352 achadas) iguais.
- **O build inteiro da revisão** (17/10/2026, 46 min, pela vaga): os 134 testes (Ruínas 83, Carros 35, dev 8, decoração 8) passaram, com os
  13 de tempo; as digitais iguais às da frente; as medidas da linha e das subestações iguais (o trilho não mudou nenhuma no mundo 11).

## O que ficou de fora (para a revisão do dono)

- **Fora pelo plano:** os alimentadores (os postes do portão da subestação até a cidade), o estai e a travessia da pista na troca de regime.
- **"Se sobrar" que não entrou:** a linha do distrito (do lote SUBESTACAO até a linha mais perto), o braço da luminária no poste de madeira
  perto da vila, o transformador de poste, a torre estaiada, a placa com o número da torre. O poste inclinado entrou na forma barata (o
  toco alto e o alto dobrado, no molde do poste torto), não o poste inteiro pendido pelo renderizador.
- **A sequência derrubada só na madeira** (o toco de madeira guarda os fios no chão; o toco de metal é a peça das juntas de hoje, sem o BE).
- **A medir no jogo** (a palavra final é a foto): a ponta que faltou (o poste que a Estrada não pôs), a luz do fio, os cabos da linha sobre
  o morro (a flecha não lê o relevo entre as torres), o pé da torre no morro (a obra fica no chão cru do meio).

Vizinhos: [[08-cidades-e-estradas]] · [[15-a-industria]] · [[09-os-carros]] · [[17-o-lixo-e-o-aterro]] · [[00-mapa]]

> **A J2 (28/11/2026), a revisão:** no mundo 11, mapa de antes → do jogo: as subestações das metrópoles 95 → 96 (de 97 sorteadas), as das
> vilas 859 → 859 (de 864), as linhas de transmissão 397 → 396 (de 402) (o `SitiosNoMundoEscaladoTest`).
