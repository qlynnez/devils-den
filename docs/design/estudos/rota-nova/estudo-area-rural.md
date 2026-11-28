# A AR0 da rota nova: o estudo da área rural (28/11/2026)

atualizado: 28/11/2026
cobre: o estudo da área rural do [[plano]] (seção 3.8): o pedido do dono item a item e onde cada coisa entra; o que o código de hoje já tem e se reaproveita, com o arquivo:linha; o que a pesquisa achou das fazendas e das máquinas do Brasil, em metros e em blocos; a proposta (a fazenda no mundo, a planta, as construções, as plantações mortas, os veículos, o por dentro e o loot); os riscos; as perguntas P38 a P47; o custo firme das frentes AR1 a AR4 (8 frentes pela regra 12, e a AR0b, a medida da oferta), pelo bruto do escritor e pela régua medida, e do que vai à 9.1 e à 9.10; o que a crítica de 28/11/2026 mudou. A lista executável está em [[lista-area-rural]]

O workflow da AR0 (28/11/2026), só de leitura: 3 leitores do código (o chão e os sítios; as construções e o por dentro; os veículos), 2
pesquisadores na web (as fazendas; as máquinas) e este escritor, que conferiu de novo no código os fatos de que a proposta depende. Nenhum
build, nenhum jogo, nenhum commit. O código é o do main `a8eab6fd` (28/11/2026). Depois, 2 críticos (a fidelidade ao dono e a viabilidade)
e o corretor, que conferiu as provas deles e corrigiu este estudo e a lista (a última seção, "O que a crítica mudou").

**Tudo o que não cita o código nem o dono é PROPOSTA do agente.** Os caminhos de código são relativos a
`mods/<mod>/src/main/java/com/devilsden/<mod>/`; "doc NN" é o `docs/arquitetura/NN-*.md`. Os custos são do escritor, sem medida, na régua
nova (~9 M eq por ponto da semanal, medida em 22/11/2026 no plano Ultra).

## 1. Em uma página

- **A proposta.** A fazenda é um sítio novo do M9, só no mundo novo e só na Floresta Morta: um núcleo num patamar (a sede, o terreiro, a
  colônia, os galpões, os silos) e as lavouras mortas em fileiras de blocos próprios, que crescem dentro da mancha; três portes (o sítio,
  a média e a grande), que a mancha confirma ou rebaixa, e cada item com a chance dele no porte; os veículos rurais parados, tombados,
  desmontados ou atolados; o loot nos móveis e nos veículos, todos.
- **As frentes.** As 4 do plano viram 8, porque nenhuma frente passa de 90 M eq no topo (a regra 12 da seção 3.0 do [[plano]]), e a
  medida da oferta vira uma frente pequena, antes de todas:
  - a AR0b, a medida da oferta da Floresta (só lê o mundo e o lab), antes das perguntas P38 a P40;
  - a AR1a, o sítio; a AR1b, as plantações mortas;
  - a AR2a, o núcleo de morar; a AR2b, as construções de máquina e de grão;
  - a AR3a, o trator, a carroça e os leves; a AR3b, as colheitadeiras e o pulverizador; a AR3c, o graneleiro, o articulado e o atolado;
  - a AR4, o por dentro.

  Duas linhas pequenas vão para a 9.1 (o leitor do bioma e a porteira no acesso), e a autoauditoria rural, para a 9.10.
- **A lista:** 55 linhas em [[lista-area-rural]] (25 A, 22 B e 8 C).
- **O custo (seção 8):**
  - o bruto do escritor: as 8 frentes, alvo 391 e teto 582 M eq (de ~43 a ~65 pontos); com a AR0b, a 9.1, a 9.10 e a própria AR0, de
    ~418 a ~633 M eq (de ~46 a ~70 pontos);
  - a régua medida (as frentes feitas: por tipo novo do Carros, por bloco, por linha): as 8 frentes de ~220 a ~260 M eq; com a razão
    medido/alvo da B4 e da F1 no plano Ultra (de ~37 a ~82%), de ~80 a ~210;
  - o plano dava de 40 a 90 pontos na régua antiga (~5 M eq por ponto), de ~200 a ~450 M eq. Pelo bruto, o teto passa dele em ~41%; pela
    régua medida, a área rural cabe nele. **A conclusão é provisória** até a AR0b e a AR1a medirem.
- **A ordem.** A AR0b quando a cota deixar. O resto depois da B4, da chave (a 8.1a), da 8.1b, das rodovias (8.6a a 8.8) e da 9.1, que
  ainda não existem no código; a AR3 depois da F6 (um dono do enum por vez).
- **O que vai ao dono:** as perguntas P38 a P47 (seção 7), cada uma com o padrão; as P38 a P40 depois da medida da AR0b.

## 2. O pedido do dono, item a item

As palavras do dono (`docs/design/01-capitulo-1-ambientacao.md`, "Sem restrições inventadas, as 13 respostas e a área rural"; e a P31 do
[[plano]], seção 7):
- 18/10/2026: "criar um trator, pois implica que podemos adicionar uma área rural ao jogo, com fazendas, plantações, armazéns de grãos e
  casas simples. A plantação estará morta, mas seria legal inserir fazendas no bioma de floresta morta, que já é rara (cerca de 15 % de
  chance de aparecer). Assim, a ocorrência de fazendas seria ainda mais rara"; "com todo o equipamento rural: coleta de grãos, casas de
  ferramentas, depósitos e decoração relacionada".
- 14/11/2026 (a P31): "As fazendas, os silos e que deveria tomar parte nas florestas mortas, com as grandes plantações, tratores,
  carroças, enfim, veículos rurais, colheitadeiras, por aí vai"; "eu também gostaria de adicionar essa questão das fazendas dentro do
  jogo".

**A rastreabilidade.** O que o dono nomeou leva A. O que ele nomeou só pelo gênero ("veículos rurais", "todo o equipamento rural") leva B
nas instâncias que o agente propõe. A infraestrutura sem a qual um item A não existe leva o A dele.

| o que o dono nomeou | a palavra dele | onde entra ([[lista-area-rural]]) | a letra |
|---|---|---|---|
| a área rural, as fazendas | "uma área rural ao jogo, com fazendas" (18/10); "As fazendas" (14/11) | AR1a: o sítio e o porte; AR2a: o núcleo | A |
| só na Floresta Morta | "inserir fazendas no bioma de floresta morta" (18/10); "tomar parte nas florestas mortas" (14/11) | AR1a: o centro na Floresta e os talhões na mancha; 9.1: o leitor do bioma | A |
| ainda mais rara | "a ocorrência de fazendas seria ainda mais rara" (18/10) | AR1a: a medida da oferta e a frequência (P39) | A |
| as plantações, mortas | "plantações"; "A plantação estará morta" (18/10) | AR1b: os blocos da lavoura seca e as fileiras | A |
| as grandes plantações | "com as grandes plantações" (14/11) | AR1a: os talhões; AR1b: as fileiras (P38, P41) | A |
| os armazéns de grãos | "armazéns de grãos" (18/10) | AR2b: o armazém, na grande (a reserva da P40, se o dono escolher o critério do disco, o leva também à média); AR4: por dentro (a tulha é B) | A |
| as casas simples | "casas simples" (18/10) | AR2a: a colônia e a casa do sítio; AR4: por dentro | A |
| os silos | "os silos" (14/11) | AR2b: a bateria de silos (P43) | A |
| a coleta de grãos | "coleta de grãos" (18/10) | AR3b: a colheitadeira (A) e a pequena (B); AR3a e AR3c: a carreta e o graneleiro (B); AR2b: a moega dos silos e do armazém | A |
| as casas de ferramentas | "casas de ferramentas" (18/10) | AR2b: a casa; AR4: por dentro | A |
| os depósitos | "depósitos" (18/10) | AR2b: o depósito; AR4: por dentro | A |
| a decoração relacionada | "e decoração relacionada" (18/10) | A: o por dentro do que o dono nomeou (AR4: a sede e as casas, a casa de ferramentas, o depósito, o armazém; a tulha, quando entra), os móveis novos que ele usa e o loot nos móveis (a regra do dono, 19/11/2026). B e C, as instâncias do gênero: o galpão de máquinas por dentro, a selaria, o fogão a lenha e a moenda (AR4); o fardo e o espantalho (AR1b); a placa (AR1a); o latão e a banca (AR2a) | A; o resto, B e C |
| o trator | "criar um trator" (18/10); "tratores" (14/11) | AR3a: o TRATOR (o pequeno é C); AR3c: o TRATOR_ARTICULADO (C) | A |
| as carroças | "carroças" (14/11) | AR3a: a CARROCA_DA_FAZENDA | A |
| as colheitadeiras | "colheitadeiras" (14/11) | AR3b: a COLHEITADEIRA (A) e a COLHEITADEIRA_PEQUENA (B) | A |
| os veículos rurais | "enfim, veículos rurais, colheitadeiras, por aí vai" (14/11) | AR3a, AR3b e AR3c: a carreta, a plantadeira, o pulverizador, o graneleiro; o atolado (do plano, 3.8, PROPOSTA) | B |
| todo o equipamento rural | "com todo o equipamento rural" (18/10) | AR2a e AR2b: o curral, a cerca, a caixa d'água, a tulha, o galpão, o secador; AR1b: o pivô, o açude | B |

**As regras do dono e onde elas mordem** (a regra 6 da seção 3.0 do [[plano]]):
- água nenhuma (o balde funciona): o açude, o cocho, a caixa d'água e o bebedouro secos. As poças contaminada e radioativa da Terra não são
  a água comum: o dono as pediu "apenas na floresta morta" (03/10/2026); tirá-las do terreno dos sítios é a regra da 9.1 (PROPOSTA do
  plano, para as construções), e onde elas ficam na fazenda é a P38;
- nenhum mob: o curral vazio; a carroça descansa nos varais, sem animal; a selaria sem cavalo;
- nenhum baú: o loot nos móveis e nos veículos ("qualquer tipo de veículo pode ter loot dentro dele", e os blocos que "teoricamente,
  conseguem guardar um item": o dono, 19/11/2026, `docs/design/03-alpha-jogavel.md:74-75`);
- nada aceso, nada de fogo nem de lava: o secador com a fornalha apagada, o fogão a lenha apagado; só o queimado e a ferrugem;
- nada flutuando: o colmo empilhado sobre o chão, a fileira sobre o relevo, o lance do pivô caído no chão, os veículos pela `Postura`;
- nada com cara de padrão: o porte, o lugar de cada construção e cada detalhe por dado; nenhuma fazenda igual à outra;
- ~200 anos: a palha, o telhado caído, a ferrugem, o capim, as árvores mortas na lavoura;
- nenhuma restrição inventada: o que não é palavra do dono está marcado PROPOSTA, e as escolhas de projeto vão ao dono com o padrão.

## 3. O que já existe e se reaproveita (o código de hoje)

### 3.1 O chão: a Floresta Morta

- **Onde ela nasce.** Só do clima, por caixas que não se sobrepõem (`lab/gera_terra.py:445`): na terra (a continentalidade acima de
  -0,046), com a temperatura até 0,115 e a umidade acima de 0,041 (`lab/gera_terra.py:65-67`). A frequência dos ruídos do clima é ×3 (o
  `FATOR_BIOMAS`, :82).
- **Quanto e de que tamanho.** 14,3% do mapa medido, com o alvo de 15% (doc 06:155). É a mancha MENOR do mapa: atravessá-la leva 160
  blocos na mediana (doc 06:204), contra 224 da troca de bioma (doc 06:195). Não há a medida do tamanho das manchas, só a mediana por
  linha reta (a AR0b a mediu depois, em 28/11/2026: a seção 5.1).
- **O que a cobre.** A terra grossa, a terra com raízes e o cascalho; as árvores mortas, de 2 a 6 por chunk (`lab/gera_terra.py:370`), um
  quarto delas um toco de 1 a 2 (`terra/ArvoreMorta.java:33-34`); os lagos contaminado (1 em 100 chunks) e radioativo (1 em 200)
  (`lab/gera_terra.py:380-381`); nenhum mob.
- **A chuva.** O JSON do bioma não tem chuva (`has_precipitation: false`, no
  `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/floresta_morta.json`), mas a Atmosfera a liga nos biomas da tag
  `chuva_acida`, a Floresta e o Leito Seco (`atmosfera/BiomasAtmosfera.java:38`). A chuva ácida mata a plantação que estiver sobre a terra
  arada (`atmosfera/chuva/ChuvaAcida.java:88-91`).
- **O bioma por (x, z), nas Ruínas.** O `Rodovias.de` amostra o bioma a Y 64 e o vira um `Piso` (`ruinas/estrada/Rodovias.java:252-253`),
  mas o construtor guarda só os `estilos` dele (:255). A Floresta é o único bioma da tag `piso_de_terra`, e o `Piso.DE_TERRA` a reconhece
  sem o id (`ruinas/estrada/Piso.java:35-36`). Falta um acessor público (a linha da 9.1).

### 3.2 Os sítios fora das cidades e a 9.1

- **O molde do sítio.** Uma conta pura por sítio, guardada no `Rodovias` pelo `sitioDaVariacao` (`ruinas/estrada/Rodovias.java:365`), com a
  folga da borda da cidade (a da mina: 300, 420, 560 e 720, `ruinas/mineradora/Mineradoras.java:71`), as recusas e o desnível do chão cru
  (o `chaoEm`, `ruinas/estrada/Greide.java:444`). Os povoados não olham o bioma ([[levantamento-terreno-e-aguas]], a linha 209), e os
  leitores não acharam sítio que olhe: a fazenda seria o primeiro.
- **O terreno reservado.** Cada sítio se inscreve no `TerrenoReservado` (`ruinas/DevilsDenRuinas.java:90-106`), que só a Cratera e o Espinho
  leem (`terra/Cratera.java:39`, `terra/EspinhoDeRocha.java:37`). O passo das Ruínas roda no TOP_LAYER_MODIFICATION
  (`ruinas/DevilsDenRuinas.java:81-82`), depois das árvores e do mato.
- **O molde da raridade.** A queda H2 do ermo: a grade de 8.192, a chance de 41% e 48 tentativas
  (`ruinas/estrada/QuedasDoMundo.java:542-554`), com a conta das achadas contra as sorteadas no javadoc (:529-541). O censo dos motivos
  das recusas: o `Pistas.motivos()` (`ruinas/povoado/Pistas.java:597`).
- **A densidade de hoje,** por 100 km² ([[levantamento-sitios-fora-e-energia]], §1.4): o aeroporto 0,29; a mina e o aterro 0,40; a base
  0,18; a pista de terra 0,86; a queda H2, ~0,59.
- **A 9.1** ([[plano]], seção 3.4) dá a grade de 10 km com o sal, o leitor dos obstáculos, a chave, o acesso privado pelo `Greide`, os lagos
  fora e os ganchos (o `plantasDeForaPerto`, o `/dd ir|contar`, o `Relatorio`). Nada disso existe hoje, e a 9.1 não fala de bioma. A
  `RESERVAS_DA_ROTA_NOVA`, o filtro dos lagos, é da B4 (`docs/design/estudos/rota-nova/pedidos/B4.md`, as famílias): o grep não a acha
  porque a B4 não rodou.
- **A estrada de terra.** Não há rede de estrada de terra. Há a da porteira da cerca (3 de largo, de 20 a 80, cada vez mais rala:
  `ruinas/estrada/CercaDaRodovia.java:252`, :605) e a trilha da pista de terra (até 260: doc 12:635). O acesso da mina, do distrito, da
  base e do presídio é de asfalto (a leitura do leitor).

### 3.3 As construções

- **Os silos de grãos da indústria:** a bateria de 2 a 5 por 2 ou 3 silos de 7 de diâmetro e de 20 a 30 de altura, de chapa com o cone ou
  de concreto (`ruinas/industria/Desenhos.java:741-760`). O `silo` (:838), a `torreDoElevador` (:872), a `moega` (:487) e a `esteira`
  (:454) são do pacote; o `galpaoSimples` é público (:1324).
- **O galpão** das cidades: o `Tipo.GALPAO` (`ruinas/cidade/Estabelecimentos.java:1633`).
- **A casa:** o `Tipo.CASA` de 1 ou 2 andares (`ruinas/cidade/Arquiteto.java:196`), nos estilos REBOCO, TIJOLO, CONCRETO e MADEIRA
  (`ruinas/cidade/Predio.java:94`); a MADEIRA é a tábua morta com o tronco morto (`ruinas/cidade/Construcao.java:86`). A caixa d'água de
  laje (`ruinas/cidade/Arquiteto.java:785`). Os prédios soltos, sem rua, da ruína (`ruinas/cidade/PlantaDaRuina.java:127-128`).
- **A cerca:** o MOURAO, a PORTEIRA de fazenda (4 blocos de tábua com a diagonal) e o LATAO_DE_LEITE (`ruinas/BlocosDaCerca.java:35`, :43,
  :46); os fios desenhados no cliente (`ruinas/estrada/FichaDosFios.java:33`; a `fita`, :158; o `noChao`, :189). O cálculo dos fios da
  rodovia é amarrado ao trecho (`ruinas/estrada/CercaDaRodovia.java:316`).
- **A feira:** a banca de caixotes e a lona (`ruinas/bloco/BancaDaFeira.java`, `ruinas/bloco/LonaDaFeira.java`).
- **O tipo novo de prédio** vai no fim do `Predio.Tipo` (`ruinas/cidade/Predio.java:16`) e pede o switch do `Arquiteto`
  (`ruinas/cidade/Arquiteto.java:168`), a categoria do loot (`categoriaDoLoot`, :2451) e o `Ambiente.doTipo` da decoração. O
  `p.tipo() ==`, que o compilador não cobra, dá 47 linhas no grep das Ruínas de hoje.
- **Não existem:** nenhuma planta de fazenda; o silo pequeno, o secador e o armazém de grãos (o `armazem` da indústria é de contêineres e
  pallets: `ruinas/industria/Desenhos.java:1302`); a tulha, o curral, o cocho, o pivô, o açude seco e a caixa d'água alta.

### 3.4 O por dentro e o loot

- **Os ambientes que servem:** o GALPAO, a OFICINA, o DEPOSITO, a MECANICA, o QUINTAL, a GARAGEM e o ARMAZEM (`decoracao/Ambiente.java:67`,
  :72, :78, :91, :180, :214, :255; o ARMAZEM é o último do enum); a receita do galpão (`decoracao/Interiores.java:1136`); o tipo do prédio
  dá o ambiente de base pelo `Ambiente.doTipo` (`decoracao/Ambiente.java:286`).
- **Os móveis que servem:** os ENGRADADOS (`decoracao/Mobilia.java:22`), o BEBEDOURO_SECO (:32), o FOGAO (:46), a BANCADA_DE_FERRAMENTAS e
  o TAMBOR (:54), a PRATELEIRA_PORTA_PALLET (:60), a PILHA_DE_PNEUS e o CARRINHO_DE_FERRAMENTAS (:67), o CARRINHO_DE_MAO (:137), a
  LENHA_EMPILHADA (:138), a MOENDA_DE_CANA (:171; hoje só na feira: `decoracao/Comercio4D.java:54`) e a BALANCA_DECIMAL (:174), a balança
  de sacas.
- **O loot nos móveis:** as 14 categorias (doc 22:38; `ruinas/loot/TabelasDoLoot.java:66`); a 'casa' no nível 0 e o 'galpao' no 1
  (`lab/gera_loot.py:356`, :365); as sementes do jogo já estão nas tabelas (:81). O loot é de itens do jogo até o overhaul que o dono
  pediu (a memória `loot-overhaul-futuro`, 06/10/2026).
- **Não existem:** o saco de grão, as ferramentas de roça, a peça de trator, o galão de óleo, o rolo de arame, a lata de semente, a selaria
  e o fogão a lenha.

### 3.5 Os veículos

- **O enum:** 142 tipos (as `new Ficha` do `carros/TipoDeCarro.java`); o tipo novo vai no fim. O rural tem de ser MAQUINA: a `Mistura` lê
  os pesos pelo ordinal só dos tipos de rua (`carros/Mistura.java:46-49`), e um tipo de rua no fim estoura o índice (a regra 13 do plano).
- **Os alcances:** o ALCANCE é 11 e o ALCANCE_DA_RUA é 7 (`carros/TipoDeCarro.java:969`, :976), a meia diagonal do maior tipo mais 1
  (:1098-1107), travados em 3 testes do `mods/carros/src/test/java/com/devilsden/carros/` (`TrensTest.java:158-159`,
  `MilitaresTest.java:71-72`, `AvioesBaseTest.java:299`). O tipo MAQUINA não mexe no da rua. O mais comprido é a locomotiva, 304 × 46 px,
  19 m (`carros/TipoDeCarro.java:133`): um corpo rígido de até ~19,8 m cabe no 11. A parte só de desenho (o `.desenho(px)`, como o da
  escada: :767) fica fora da conta.
- **Os moldes:** a carroça de catador, MAQUINA de 36 × 25 px, 2,25 × 1,56 m (`carros/TipoDeCarro.java:719`; doc 09:1276); a pá carregadeira
  (:710), o fora de estrada (:634), o caminhão de lixo (MAQUINA, :601), o caminhão aberto (:99), a perfuratriz (:851) e o articulado
  (:895, :905); o engate do reboque por coincidência de posição (`carros/Veiculos4C.java:356`); as juntas e as peças que faltam
  (`carros/Mecanismo.java:115`, :118); as cores por tipo (`carros/Pinturas.java:260`, a da logística).
- **O trator de bagagem não serve** de trator de fazenda (o [[plano]] já dizia): 44 × 22 px, 2,75 × 1,4 m, as rodas pequenas e iguais, a
  caixa das baterias e o pino do reboque (`carros/TipoDeCarro.java:191`; doc 09:578). Serve de molde da ficha e do acessório da cabine.
- **O loot do veículo:** a cabine de máquina guarda (`carros/loot/CompartimentosDoVeiculo.java:219-225`; a do trator de bagagem, só com a
  cabine: :225); a carga que o acessório põe também (os sacos e as caixas da paleteira: :235-237; as malas da carreta de bagagem: :226), e a
  caçamba (a picape: :126; o basculante: :152). O tipo fora do switch fica sem loot (:262), e o teste conta 5 máquinas sem um dentro
  (`mods/carros/src/test/java/com/devilsden/carros/loot/CompartimentosDoVeiculoTest.java:146`). A L2, que pôs a carroça de catador fora,
  é PROPOSTA (`docs/design/estudos/alpha-jogavel/lista-l2.md:6-7`).
- **As poses:** o parado e o tombado, pela rolagem da `Postura`, em qualquer tipo; o desmontado, pelas peças que faltam e pelas PECA_*
  soltas. O único enterrado é o apoio AREIA (`carros/Postura.java:44-45`). Não há o atolado.
- **O dono do enum:** a F6 toma o `TipoDeCarro` quando roda, e é "um dono do enum por vez" (`docs/design/estudos/rota-nova/pedidos/F6.md:36`).

### 3.6 Por que a terra arada e o trigo do jogo não servem

- A terra arada volta a terra quando não há água perto, não chove em cima e não há plantação nela (o `FarmBlock.randomTick` do 1.20.1, lido
  pelo `lab/fonte_mc.py FarmBlock`). Na Floresta chove (a Atmosfera, acima), e aí ela se molha.
- A plantação do jogo cresce viva com a luz, e a chuva ácida a mata e a apaga (`atmosfera/chuva/ChuvaAcida.java:88-91`).
- Nenhum mod usa hoje a terra arada, o feno nem o trigo (o grep em `mods/*/src/main`).

A lavoura morta é, então, um bloco próprio, sem tick e fora da tag `minecraft:crops` (seção 5.4). É fato do código, não regra inventada.

## 4. O que a pesquisa achou

Os dois pesquisadores buscaram na web só o assunto. A fonte fica junto de cada número; o que é estimativa ou conhecimento geral está
marcado.

### 4.1 A fazenda brasileira: a planta

- **A disposição (fonte).** Na fazenda de café paulista, o terreiro de secagem é o centro; a sede fica em destaque, de frente para ele; a
  tulha, a casa de máquinas, o engenho, a serraria e a oficina se agrupam em volta; a colônia dos imigrantes é uma fileira de casas
  iguais, perto da sede (numa fazenda de Ribeirão Preto, ~20 casas, pelo resumo da busca). Fontes: https://revistapesquisa.fapesp.br/moradas-do-preterito/
  e https://www.iau.usp.br/sspa/arquivos/pdfs/papers/01510.pdf (o PDF não foi lido inteiro).
- **Dois modelos.** A do café (séc. XIX: o terreiro, a tulha, a colônia, o casarão) e a de grãos do Centro-Oeste (a sede pequena, o galpão
  de máquinas grande, os silos metálicos, o armazém, o pivô, poucos moradores). O dono pediu peças dos dois.
- **Nenhuma fonte deu as distâncias** entre as construções. Todas as distâncias da seção 5 são de projeto.

### 4.2 As medidas da lavoura e do terreno (1 bloco = 1 m)

| o quê | a medida real | no jogo (PROPOSTA) | a fonte |
|---|---|---|---|
| a entrelinha da soja e do milho | de 0,40 a 0,50 m | uma linha a cada 2 blocos | https://aegro.com.br/blog/espacamento-entre-plantas-como-definir-distancia/ ; https://repositorio.ufu.br/bitstream/123456789/23447/3/ArranjosEspaciaisPopulacionais.pdf |
| a altura da soja e do milho | sem fonte (conhecimento geral: ~0,8 a 1 m; ~2 a 2,5 m) | 1 e 2 blocos | — |
| a cana | a entrelinha de 0,9 a 1,8 m; a altura de 2,56 m (cana-planta) a 3,23 m (2ª soqueira) | a cada 2; 3 de altura | https://periodicosonline.uems.br/agrineo/article/download/9954/6952/43562 ; https://agencia.fapesp.br/34198 |
| o café | o antigo, 3,5 a 4 × 3 a 3,5 m; o adensado, 2 a 3,5 × 0,5 a 1 m; a altura sem fonte | a cada 3; 2 de altura | https://repositorio.ufu.br/bitstream/123456789/42695/1/2009_2_11.pdf ; https://www.infoteca.cnptia.embrapa.br/infoteca/bitstream/doc/1148365/1/Sistemas-de-Producao-1-Cafe.pdf |
| o silo de fazenda | 4,55 m de diâmetro × ~6,4 m (~41 t); 2,6 × 10,5 m (50 m³) | 5 a 7 de diâmetro, 9 a 14 de altura | https://www.grainsystems.com/content/dam/public/grain-and-protein/grain-systems/brochures/pt_sa/complete-brochures/Silos-Armazenadores-pt.pdf ; https://www.mfrural.com.br/detalhe/199037/silo-metalico |
| o pivô central | o raio de 200 a 800 m (o comum, 400 a 600); um de 400 m cobre ~50 ha | o raio de 40 a 96 (um talhão redondo), de 5 a 12 torres | https://edisciplinas.usp.br/mod/resource/view.php?id=4770768 |
| o terreiro híbrido de café | ~70 m², até 15 m | o terreiro de 20 a 30 de lado | https://www.infoteca.cnptia.embrapa.br/infoteca/bitstream/doc/963150/1/Construcaoeutilizacao.pdf |
| a cerca de 4 fios | o mourão a cada 2,5 m, enterrado 0,5 m; os vãos de 0,40 e 0,30 m | o mourão a cada 3 (o de hoje) | https://www.gov.br/dnit/pt-br/assuntos/planejamento-e-pesquisa/ipr/coletanea-de-normas/coletanea-de-normas/especificacao-de-servico-es/dnit099_2009_es.pdf |

### 4.3 As máquinas

| a máquina | a medida real (comprimento × largura × altura) | em blocos | a fonte |
|---|---|---|---|
| o trator pequeno (15 a 25 cv) | o comprimento sem fonte (~2,8 a 3,2) × 1,46 × 1,22 m | ~3 × 1,5 × 1,2 | https://revistacultivar.com.br/trator/agrale/4100 |
| o trator médio (115 a 145 cv, 4x4) | 4,758 × 2,10 × 2,777 m; o pneu de trás 18.4-34 | ~4,8 × 2,1 × 2,8 | o folheto do Valtra A4 (https://www.valtra.com.br/, pelo resumo da busca) |
| o trator articulado (400 a 600 cv) | 7,6 × 3,05 × 3,96 m | ~7,6 × 3 × 4 | agregadores (ritchiespecs, tractordata), a confirmar |
| a colheitadeira grande | 12,08 × 5,43 m (com os pneus); o tanque de 14.100 L; o tubo de 7,9 m; a plataforma de 40 a 45 pés (12,2 a 13,7 m); a altura sem fonte | ~11 × 3,5 × 4; a plataforma de 12 a 14, só desenho (a P43; a reduzida, de 7 a 9) | https://revistacultivar.com.br/colhedora/john-deere/s780 |
| a colheitadeira pequena | 5,29 × 2,51 × 2,78 m; a plataforma de 2,29 m | ~5,3 × 2,5 × 2,8 | o folheto da Yanmar (https://www.yanmar.com/) |
| a plantadeira | 3,2 m no transporte; de 11 a 27 linhas a 0,45 a 0,50 m (de 7,2 a 13 m de barra) | 3,2 × 3,2 dobrada | https://revistacultivar.com.br/artigos/ficha-tecnica-baldan-donna-de-11-13-e-15-linhas-pantograficas |
| o pulverizador autopropelido | 8,85 × 3,2 m fechado; a barra de 28 m (até 36); o vão livre de 1,6 a 1,75 m | ~8,9 × 3,2 × 3,8; as barras abertas de 24 a 36, só desenho (a P43; as reduzidas, até ~20) | https://revistacultivar.com.br/pulverizador/pvt/rhino-3004-canavieiro |
| a carreta agrícola | a de 12 t em tandem: 14 m³, 3,6 t vazia (a caixa sem fonte) | ~6,5 × 2,5 × 2,5 | https://www.agriexpo.online/pt/prod/romsan-tarim-san-ve-dis-ticas/product-181678-133472.html |
| o caminhão graneleiro | a lei: 2,60 de largura e 4,40 de altura; 14 m o rígido, 18,6 o cavalo com o semirreboque, 19,8 o bitrem de 7 eixos (57 t), até 30 m com a AET (o rodotrem de 9 eixos, 74 t) | o rígido de ~9,5 × 2,6 × 3,8 | https://www.normasbrasil.com.br/norma/resolucao-882-2021_425133.html |
| a carroça | leve, de 2 rodas, 2 varais e 1 animal; as medidas sem fonte | ~3,5 × 1,8 × 1,5 com os varais | https://rbg.ibge.gov.br/index.php/rbg/article/view/3433/2740 |

### 4.4 A fazenda abandonada e os 200 anos

- **O que as buscas acharam:** sedes abandonadas tomadas pelo mato e pela pichação (a Fazenda Jambeiro, em Campinas: o Atlas Obscura deu 403,
  só o resumo); o casarão de 1883 da Grão Mogol, que se desfaz no meio dos canaviais (Rio Claro); a São Marcos (Roraima), em estado
  precário. Nenhuma foto junta o telhado caído, o curral podre e a máquina enferrujada numa fazenda só.
- **O que 200 anos fazem** (a síntese do pesquisador, a validar por fotos antes do modelo): a telha de barro cai primeiro e deixa as ripas
  e os caibros; o adobe se desfaz; a alvenaria rebocada fica de pé, com o reboco caído; a madeira do curral some; a chapa dos silos
  enferruja e fura; o terreiro racha e vira canteiro de mato; os pneus secam, racham e murcham; o vidro some; a plataforma da colheitadeira
  arria; as barras do pulverizador caem.
- **O que NÃO é do rural brasileiro** (a mesma síntese): o celeiro vermelho de telhado gambrel, o silo americano de torre de concreto, o
  portal de troncos do rancho.

### 4.5 A raridade por porte

- O Censo Agropecuário 2017 contou 5.073.324 estabelecimentos e 1.229.907 tratores (~0,24 trator por estabelecimento, conta do pesquisador);
  a agricultura familiar é ~77% dos estabelecimentos e 23% da área
  (https://agenciadenoticias.ibge.gov.br/agencia-noticias/2012-agencia-de-noticias/noticias/25791-com-aumento-da-mecanizacao-agropecuaria-perde-1-5-milhao-de-trabalhadores).
- Daí a escada da seção 5.1: o sítio é a maioria; a colheitadeira, o pulverizador e o armazém só nas grandes.

### 4.6 Os limites da pesquisa

- Nenhuma planta com cotas: os PDFs do IAU-USP e o livro da Unicamp não foram lidos.
- A altura da soja, do milho, do café e da colheitadeira, o comprimento do trator pequeno e da carroça e as cores das marcas são
  conhecimento geral, não fonte.
- Alguns números vieram de resumos de busca de PDFs ou de agregadores (o Valtra A4, o trator articulado, a largura da colheitadeira).
- O pesquisador das máquinas escreveu que "o tipo mais comprido do código tem 152 px"; não é (seção 9).

## 5. A proposta (PROPOSTA do agente)

### 5.1 A fazenda no mundo: onde, quantas, de que porte

- **Onde.** Só no mundo novo (a chave) e só na Floresta Morta: o centro do núcleo num ponto de Floresta, e cada talhão aceito só com 80% ou
  mais das amostras na Floresta (a P38). A lavoura cresce dentro da mancha, e a mancha decide quanto cabe.
- **Como.** Uma conta pura de nível 9 no molde da 9.1: a grade de 10 km (100 km² por célula) com o sal da fazenda; até 48 tentativas por
  célula, no molde da queda H2; o núcleo com o desnível do chão cru até 16 numa grade de 24 (o da base militar:
  `ruinas/militar/Bases.java:111-112`; o presídio usa a grade de 16: `ruinas/presidio/Presidios.java:113-114`); as recusas da 9.1 (os
  obstáculos, a rodovia, o trilho, as ruínas, o vulcão); o acesso até a rodovia mais perto, até ~400.
- **Quantas (a P39).** O padrão é ~0,3 fazenda achada por 100 km² (a faixa de 0,25 a 0,40), uma a cada ~330 km²: ~29 num mundo de 98 × 98
  km e ~3 num de 33 × 33. Fica no degrau do aeroporto (0,29), abaixo da mina e do aterro (0,40) e da queda do ermo (~0,59). Sobre a
  Floresta, dá uma fazenda a cada ~48 km² de Floresta. A conta é a da queda H2: as achadas = (uma por célula) × a chance × a fração das
  sorteadas que acham lugar. A chance sai DEPOIS da medida da oferta.
- **A medida da oferta (a AR0b, antes das P38 a P40; MEDIDA em 28/11/2026).** O `/dd biomas` em 2 sementes e o `lab/analisa_biomas.py` com
  a transformada de distância sobre a máscara da Floresta: a fração da Floresta com o raio inscrito de 25, 50, 80, 150 e 250 ou mais (80,
  150 e 250 são as meias pegadas do sítio, da média e da grande), as manchas por 100 km² em cada faixa e quantas grandes cabem num mundo
  de 98 × 98 km. Ela só lê o mundo e o lab, não depende da B4 nem da 9.1, e roda antes de as perguntas irem ao dono. A tabela e a prancha
  estão no doc 06 ("A oferta da Floresta Morta para as fazendas"): 32,8 × 32,8 km a cada 8 blocos, na semente das rodadas (20261003) e
  na do dono (−977011983113982915). Dois critérios dizem onde um porte cabe (o 2º veio da conferência de 28/11/2026):
  - **o disco** de raio igual à meia pegada, todo na Floresta: o do pedido, o mais duro (na grande, 100% de Floresta num círculo de
    0,196 km²);
  - **a cobertura da pegada:** o quadrado da pegada, com o centro na Floresta e 80% ou mais de Floresta dentro dele, como cada talhão
    da P38.

  As manchas onde o porte cabe, por 100 km² (a semente das rodadas e a do dono; a densidade das inteiras, com a correção da borda):

| o porte | pelo disco todo na Floresta | pela pegada com 80% (a P38) | com 90% | com 100% |
|---|---|---|---|---|
| o sítio (a pegada de 168) | 54,3 e 56,5 | 68,6 e 74,3 | 59,6 e 61,5 | 41,8 e 42,1 |
| a média (312) | 13,5 e 11,4 | 27,7 e 27,1 | 18,8 e 16,0 | 5,2 e 3,1 |
| a grande (504) | 0,22 e 0: ~10 por mundo de 98 × 98 km (de ~1,3 a ~38) | 5,50 e 3,74: ~440 por mundo | 1,64 e 0,62: ~110 | 0,22 e 0 |

  - O sítio cabe quase sempre, e a média cabe bem: o lugar não falta para a P39.
  - A grande depende do critério. Pelo disco, ela quase não cabe: 3 manchas em 2.147 km², de 0,7 a 2,4 km² cada, e nenhuma nos 1.074 km²
    medidos da semente do dono (o maior raio, 243, a 7 blocos dos 250). Esse zero não fala do mundo todo: com a densidade da outra
    semente, ver 0 nessa área tem ~10% de chance. Pela pegada com 80%, ela cabe em centenas de lugares por mundo (528 e 359), e a célula
    de 10 km tem lugar para ela com a chance de 0,98 a 1,0.
  - Os números por mundo contam as manchas onde a grande CABE, não as fazendas grandes.
- **A grande é rara por projeto.** Ela fica mais rara pelo tamanho que esta proposta lhe dá e pela regra dos 80% (a P38, a P40, a P43), não
  por um fato do chão, e com ela ficam raros o armazém de grãos e a colheitadeira grande, que o dono nomeou. Por isso a AR0b mede antes, e
  a P40 traz a reserva: se a medida der menos de ~1 grande por mundo de 98 × 98 km, os dois descem também para a média.
- **A consequência da medida (a P40; vai ao dono como a escolha do critério, com o padrão).** A reserva da P40 conta as grandes que CABEM
  por mundo de 98 × 98 km, e a medida cai dos dois lados de ~1 conforme o critério:
  - pela pegada com 80% de Floresta, a regra da P38 e a que a AR1a vai usar (o padrão): ~440 por mundo, e a reserva não dispara;
  - pelo disco de 250 todo na Floresta: ~10 por mundo com as 2 sementes juntas (de ~1,3 a ~38), nenhuma nos 1.074 km² medidos da
    semente do dono, e as grandes ACHADAS com os padrões da P39 e da P40 abaixo de 1 por mundo (de 0 a ~0,56): aí a reserva valeria, e o
    armazém de grãos e a colheitadeira desceriam também para a média.

  As achadas dependem também do jeito da busca, que é da AR1a: com a pegada de 80%, de ~0,5 a ~0,8 por mundo se o ponto da fazenda cai
  ao acaso na Floresta, e ~2,9 (quase todas as sorteadas) se a AR1a procura o lugar na célula de 10 km (a conta do agente, no doc 06). A
  pergunta vai ao dono na P40 (a seção 7).
- **O porte (a P40),** sorteado e depois conferido na mancha:

| o porte | a parte (o padrão) | o núcleo | os talhões | a pegada |
|---|---|---|---|---|
| o sítio | ~60% | ~50 × 50 | 1 a 2, de 48 a 96 de lado | até ~160 × 160 |
| a média | ~30% | ~90 × 90 | 2 a 4, de 64 a 128 | até ~300 × 300 |
| a grande | ~10% | ~140 × 140 | 4 a 8, de 96 a 192, com a soma até ~180 mil m² e o pivô dentro dela | até ~500 × 500 (~0,25 km²) |

  Se a mancha não tem o mínimo do porte, ele desce um; se nem o sítio cabe, a célula fica sem fazenda (o motivo "mancha pequena"). O
  censo mede a escada achada. A maior fica abaixo do aeroporto internacional (~0,48 km²: [[levantamento-sitios-fora-e-energia]], §5.1).

- **O que cada porte tem, com a chance** (PROPOSTA). O medidor confere a faixa da regra 7 do [[plano]]: de 20 a 60% dos lugares dele, até
  80% o que define o lugar; nenhum item em todas. A lavoura é o próprio sítio: toda fazenda tem pelo menos um talhão.

| o item | o sítio | a média | a grande |
|---|---|---|---|
| a sede: a casa simples no sítio, o casarão nas outras (o que define; nas outras 20%, o alicerce e o entulho) | 80% | 80% | 80% |
| a colônia (as casas simples) | — | 60% (3 a 5 casas) | 60% (6 a 10) |
| o terreiro | — | 60% | 60% |
| a casa de ferramentas | 60% | 50% | 50% |
| o depósito | 40% | 50% | 60% |
| a caixa d'água | 40% | 40% | 40% |
| o curral | 25% (o pequeno) | 50% | 50% |
| a tulha | — | 50% | 50% |
| o galpão de máquinas | — | 60% | 60% |
| os silos, com a moega | — | 40% (1) | 60% (2 a 4) |
| o armazém de grãos | — | — (a reserva da P40) | 60% |
| o secador (com os silos) | — | — | 40% |
| o pivô | — | — | 30% |
| o açude seco | — | 25% | 40% |
| o trator (no sítio, ele ou o pequeno) | 50% | 60% | 60% |
| a carroça | 50% | 40% | 30% |
| a carreta | — | 40% | 50% |
| a plantadeira | — | 30% | 40% |
| a colheitadeira pequena | 20% | 40% | — |
| a colheitadeira | — | — (a reserva da P40) | 60% |
| o pulverizador | — | — | 40% |
| o trator articulado | — | — | 30% |
| o graneleiro | — | 25% | 50% |

### 5.2 A planta: o núcleo, os talhões, o acesso

- **O núcleo** (a disposição do café, que a pesquisa achou): o terreiro no meio; a sede de frente para ele, a 15 a 25 do terreiro; a tulha
  encostada num lado do terreiro e o galpão de máquinas no outro; a colônia em fileira, a 40 a 70 da sede, com a rua de terra de 4 na
  frente; o curral a 60 a 100 da sede, do outro lado da colônia; os silos e o armazém perto do acesso (o caminhão chega sem cruzar o
  terreiro). As distâncias são de projeto. Tudo espelhado e girado, e o lugar de cada um por dado.
- **O chão.** O núcleo num patamar. A lavoura e os carreadores seguem o relevo coluna a coluna, como a cava da mina: nada de aplainar 200
  de lado, e nada no ar.
- **Os talhões:** retângulos de 48 a 192 de lado, no rumo da fazenda, com os carreadores de terra batida de 6 de largo entre eles (o real
  vai de 6 a 8 m). A soma dos talhões cabe na pegada do porte: na grande, até ~180 mil m² (8 de 192 × 192 dariam ~295 mil, mais que os
  250 mil da pegada), com o pivô dentro dela, um talhão redondo de raio 40 a 96. Nada da lavoura no núcleo nem no acesso.
- **O acesso (a P42):** a estrada de terra batida de 4 a 6 de largo até a rodovia, até ~400, com as duas trilhas das rodas e a terra grossa
  cada vez mais rala, no molde da estrada da porteira; a porteira na cerca da rodovia; a placa da fazenda e o mata-burro, por chance.
- **A cerca:** o mesmo mourão, o mesmo arame e a mesma porteira da rodovia, num planejador novo para o perímetro, o pasto e o curral.
- **A vegetação:** sai do núcleo, dos carreadores e do acesso. Na lavoura fica um resto, por chance: o capim, os tocos e de 0 a 1 árvore
  morta por chunk, contra 2 a 6 na mata.

### 5.3 As construções

- **A sede:** a casa simples no sítio; o casarão na média e na grande (um tipo novo: 1 ou 2 andares, até ~15 × 25, a varanda corrida em 2
  ou 3 lados, o telhado de telha de 4 águas, o reboco caído com o tijolo à mostra, as janelas de madeira).
- **A colônia** (as "casas simples"): a casa de 1 andar, de ~5 × 8, de tábua ou de reboco, em fileira de 3 a 10. O `Tipo.CASA` de hoje não
  sai assim: o desenho de toda casa chama o `muroDoLote` (`ruinas/cidade/Arquiteto.java:265`), que põe o muro ou a grade em metade delas
  (:803-809), e o ar-condicionado por chance (:246-247, :262-263). A saída: a variante da colônia no desenho da casa, sem o lote e sem o
  ar-condicionado, atrás da `RegraDaAR2a` e da chave, com as digitais das cidades exatas; ou o tipo COLONIA no fim do enum, com a linha no
  `Ambiente.POR_NOME`.
- **O terreiro:** a laje de tijolo ou de cimento de 20 a 30, rachada, com o capim nas juntas.
- **A tulha:** a alvenaria de piso alto e telhado de duas águas, com a moega.
- **O galpão de máquinas:** o aberto (os pilares e o telhado) ou o fechado, com o portão de 5 a 6 de vão e de pé-direito, por onde o corpo
  da colheitadeira (~11 × 3,5 × 4) entra sem a plataforma; o vão livre (o portão e o piso) sai publicado numa conta pura, que a AR3a e a
  AR3b leem.
- **A casa de ferramentas:** o galpãozinho de tábua de 6 × 8 a 8 × 12. **O depósito:** o galpão de alvenaria ou de chapa.
- **O armazém de grãos:** o galpão longo de chapa (~15 × 40, 8 de altura), com a esteira por cima e a moega no fim.
- **Os silos:** os da indústria em escala de fazenda (a P43): de 1 a 4, de 5 a 7 de diâmetro e de 9 a 14 de altura, com a torre do elevador
  baixa (para a fazenda não parecer um distrito industrial) e a moega.
- **O secador:** a torre com o duto e a fornalha, apagada, ao lado dos silos.
- **O curral** vazio: o cercado de tábua e mourão, o tronco, a porteira e o cocho seco. **A caixa d'água** seca, na torre de 4 a 6.
- **Os tipos novos de prédio**, no fim do `Predio.Tipo`: a sede, a tulha, o galpão de máquinas, a casa de ferramentas, o depósito e o
  armazém de grãos (6), cada um com a categoria do loot de hoje (a P45) e a linha no `Ambiente.POR_NOME` da decoração no mesmo commit
  (NENHUM até a AR4, que dá o ambiente; o risco 9).

### 5.4 As plantações mortas

- **Os blocos novos** (nas Ruínas, os ids sem acento): `lavoura_seca` (o chão do talhão: o sulco e o camalhão nos 2 rumos, o torrão
  rachado), `palhada`, `soja_seca`, `colmo_seco` (o milho e a cana: empilhável até 3, inteiro, partido ou tombado), `cafe_morto` (o
  arbusto de galho cinza), `capim_seco` (de 1 e de 2 de altura) e `fardo_de_palha` (o redondo e o quadrado: inteiro, podre, desmanchado).
  Sem tick, sem umidade, sem crescer, fora da tag `minecraft:crops`; as texturas por código (`lab/gera_texturas.py`).
- **As fileiras (a P41):** a soja a cada 2 (1 de altura), o milho a cada 2 (2), a cana a cada 2 (3), o café a cada 3 (2); de 1 a 3 culturas
  por fazenda; as falhas e as frestas (para o jogador ver e passar), os tombados, o capim nas entrelinhas e na borda.
- **O pivô** (só na grande): um talhão redondo de raio 40 a 96, contado na soma dos talhões; a torre do centro e os lances em treliça sobre
  5 a 12 torres de rodas; algumas torres tombadas e um lance caído; o círculo de terra rachada.
- **O açude seco** (a média e a grande, por chance): a bacia rasa de 15 a 30, a barragem de terra, o sangradouro e o fundo de barro rachado,
  sem líquido nenhum.
- **O espantalho:** a cruz de pau, a roupa podre e o chapéu, de pé, torto ou caído, em ~1 de cada 3 fazendas.

### 5.5 Os veículos rurais

Todos MAQUINA, no fim do enum, depois dos tipos da F6; todos com a meia diagonal abaixo de 10 m, e o ALCANCE segue 11. Todos guardam (a
P45), porque "qualquer tipo de veículo pode ter loot dentro dele" (o dono, 19/11/2026).

| o tipo | a ficha (px) | a medida (m) | onde (a chance: §5.1) | as poses | o loot |
|---|---|---|---|---|---|
| TRATOR | ~77 × 34 | ~4,8 × 2,1 × 2,8 | todo porte | parado, tombado, desmontado, atolado | a cabine; o de arco, a caixa de ferramentas |
| TRATOR_PEQUENO (C) | ~48 × 24 | ~3 × 1,5 × 1,2 | o sítio | parado, tombado, desmontado | a caixa de ferramentas |
| CARROCA_DA_FAZENDA | ~56 × 29 | ~3,5 × 1,8 × 1,5 | todo porte | nos varais, nivelada, tombada, sem uma roda | a carga, quando leva os sacos ou os latões (como a paleteira) |
| CARRETA_AGRICOLA | ~104 × 40 | ~6,5 × 2,5 × 2,5 | a média e a grande | engatada, solta num pé, basculada, tombada, atolada | a caçamba (como o basculante) |
| PLANTADEIRA | ~51 × 51 | 3,2 × 3,2 dobrada | a média e a grande | engatada, largada na lavoura, tombada | as caixas de semente |
| COLHEITADEIRA | ~176 × 56; a plataforma só desenho | ~11 × 3,5 × 4; a plataforma de 12 a 14 (a P43) | a grande | parada, tombada, desmontada (a plataforma no chão), atolada; no galpão, sem a plataforma | a cabine |
| COLHEITADEIRA_PEQUENA (B) | ~85 × 40 | ~5,3 × 2,5 × 2,8; a plataforma de 2,3 | o sítio e a média | parada, tombada, desmontada | a cabine |
| PULVERIZADOR | ~142 × 51 | ~8,9 × 3,2 × 3,8; as barras abertas de 24 a 36, só desenho (a P43) | a grande | as barras dobradas ou abertas (tortas, caídas), tombado, atolado | a cabine |
| TRATOR_ARTICULADO (C) | ~122 × 49 | ~7,6 × 3 × 4 | a grande | parado, tombado, desmontado, atolado | a cabine |
| CAMINHAO_GRANELEIRO | ~152 × 42 | ~9,5 × 2,6 × 3,8 | a média e a grande | parado, tombado, desmontado, atolado | a cabine; a carga de um tipo só (a P45) |

- **As poses.** O parado e o tombado (a rolagem da `Postura`) e o desmontado (as peças que faltam e as PECA_* de hoje) já servem. O atolado,
  que veio do plano (3.8, PROPOSTA), é a pose nova (a P46): um apoio novo na `Postura`, só no chão de lavoura, com a rolagem de 10 a 25°, a
  inclinação de 5 a 15°, as rodas de um lado enterradas (o veículo desce o `semRodas` e mais um bloco) e o acessório de barro seco.
- **A plataforma solta** no chão é uma PECA nova (~14 × 1,5; a meia diagonal ~7 m): as peças soltas passam de 27 para 28 no teste
  (`mods/carros/src/test/java/com/devilsden/carros/loot/CompartimentosDoVeiculoTest.java:147`).
- **As cores (a P47):** as reais de máquina agrícola, desbotadas e sem marca (o vermelho, o verde com o amarelo, o azul, o laranja), com o
  chassi e as rodas num tom diferente; o graneleiro segue a regra dos carros do dono (o branco, o preto e o prata os mais comuns: a
  memória `veiculos-do-dono`, 06/10/2026).
- **Os que ficavam fora.** A colheitadeira pequena e o trator articulado ficavam fora "só com o sim do dono", sem pergunta; entram (a
  crítica): são instâncias de "colheitadeiras" e de "tratores", e nenhuma regra do dono os tira (a memória `sem-restricoes-inventadas`).
  Dividem o gerador com a COLHEITADEIRA e com o TRATOR. Com a pergunta e o padrão, só o bitrem e o rodotrem (a P44).
- **A textura:** ~45 a 60 MB a mais na placa de vídeo para os 10 tipos e a peça (o leitor estimou ~35 a 45 MB para 8, pelos vizinhos; o
  escritor somou os 2 tipos e o desenho real da plataforma e das barras); o doc 09:398-401 traz o orçamento de ~50 MB dos tipos do M4A1b.
  Mede-se nos PNG; se passar, vai ao dono.

### 5.6 O por dentro e o loot

- **A sede, a colônia e a casa do sítio:** a receita da casa de hoje (a sala, a cozinha com o fogão e a lenha, os quartos), mais a varanda.
- **A casa de ferramentas:** um ambiente novo, do molde da oficina: a bancada, o carrinho de ferramentas, as ferramentas de roça na parede,
  o rolo de arame, a lata de semente e o galão.
- **O depósito:** o de hoje, com os engradados, os tambores, a porta-pallet, os sacos de grão e o galão de óleo.
- **O armazém e a tulha:** o ARMAZEM de hoje, com a balança de sacas e as pilhas de sacos; a tulha, um ambiente novo, com os sacos, a balança
  e o rodo de madeira; a moenda de cana quando a lavoura tem cana.
- **O galpão de máquinas:** um ambiente novo, com a receita de parede e o meio livre (o molde da garagem da base,
  `decoracao/InterioresDaBase.java:863`, e do hangar, `decoracao/InterioresDoAeroporto.java:620`): as bancadas, os pneus, a peça de trator,
  o galão e o fardo nas paredes. A receita do GALPAO de hoje não serve: a partir de 150 células, ela enche o piso de fileiras de
  porta-pallet com o corredor da empilhadeira (`decoracao/Interiores.java:1147-1148`), onde o trator e a colheitadeira ficariam. O
  contrato: a AR3a publica a conta pura dos veículos do galpão, com as células do `Pegada` de cada um, e a AR4 a lê (o molde: o
  `Garagens4C2.daCasa`, `carros/Garagens4C2.java:42-43`, lido pela `decoracao/Casa4D.java`).
- **Os móveis novos,** no fim do `Mobilia`: a pilha de sacos de grão, as ferramentas de roça, a peça de trator, o galão de óleo, o rolo de
  arame e a lata de semente (A: as linhas A do por dentro os usam); a selaria e o fogão a lenha (C).
- **O loot (a P45).** Todo veículo rural guarda (a tabela da §5.5): a cabine, a caixa de ferramentas, a carga, a caçamba ou as caixas de
  semente; a carroceria do graneleiro guarda a carga de um tipo só (as tabelas `carga/so_*` de hoje), com chance baixa. Nos móveis, todo o
  que "teoricamente" guarda um item (o dono, 19/11/2026) ganha o jeito e o papel na `GuardaDaMobilia` da decoração: a pilha de sacos de
  grão vasculha a comida, como os ENGRADADOS e os PRODUTOS_NO_CHAO (`decoracao/GuardaDaMobilia.java:129-130`); a lata de semente vasculha
  o geral; o fogão a lenha vasculha a comida, como o FOGAO (:129); a selaria, desenhada com o alforje, vasculha o geral. A bancada e o
  carrinho de ferramentas já guardam (:118, :124). O galão (de líquido, de boca estreita), as ferramentas de roça, a peça de trator e o
  rolo de arame não guardam nada (PROPOSTA). As categorias do prédio são as de hoje: a 'casa' (nível 0) na sede e nas casas; o 'galpao'
  (nível 1) nos galpões, no depósito, na casa de ferramentas, na tulha e no armazém. As 14 categorias não mudam, e os itens são os de
  hoje, até o overhaul do dono.

### 5.7 A variação (nada com cara de padrão)

- O porte, o gosto (o café antigo ou os grãos), as culturas, o lugar de cada construção, o estado, o espelho e o giro: tudo por dado.
- Nenhum detalhe em todas: o espantalho em ~1/3; a placa, o mata-burro, o latão, a banca de beira de estrada, o pivô, o açude e a selaria,
  por chance.
- O medidor conta cada item nos lugares dele e acusa o que aparece em todas (a lição `docs/aprendizados/o-detalhe-de-todos-vira-padrao.md`).

## 6. Os riscos

1. **A mancha pequena.** A Floresta é a menor mancha do mapa (a travessia de 160: doc 06:204), e o tamanho das manchas nunca foi medido
   (medido depois pela AR0b, 28/11/2026, a seção 5.1: o sítio e a média cabem; a grande cabe pela pegada com 80% e quase não pelo disco
   todo na Floresta). A contenção: a medida da AR0b antes das perguntas e da chance, o porte que desce e a reserva da P40.
2. **A base não existe.** A 9.1 (a grade, os obstáculos, o acesso, o `plantasDeForaPerto`) e a B4 (a `RESERVAS_DA_ROTA_NOVA`) não estão no
   código hoje, nem a chave da rota nova (a 8.1a) e as rodovias que vêm antes do M9 (as 8.6a a 8.8). A AR1a não começa antes delas; só a
   AR0b roda já.
3. **O filtro de bioma.** Nenhum existe. Ler a Floresta pelo `Piso.DE_TERRA` é barato, mas depende de a tag `piso_de_terra` seguir só com a
   Floresta (um teste da AR1a trava isso). A amostra é a Y 64 (`ruinas/estrada/Rodovias.java:252`), e o chão vai de Y 48 a 79: a borda do
   talhão pode cair no bioma vizinho, e os 80% cobrem.
4. **Os lagos e as árvores.** Até a B4, os lagos contaminado e radioativo caem dentro de qualquer sítio (numa lavoura de 200 × 200, ~1,6
   contaminado e ~0,8 radioativo na média: a conta do leitor). Eles são as poças que o dono pediu só na Floresta: a 9.1 os tira do terreno
   dos sítios, e a P38 decide se ficam nas lavouras da fazenda. A árvore morta não lê o `TerrenoReservado`, e o galho da árvore do chunk
   vizinho pode cair no chão de antes (a lição `docs/aprendizados/a-feature-do-vizinho-escreve-no-chao-de-antes.md`). A prova: nenhum galho
   dentro das construções.
5. **A chuva ácida.** Um bloco da lavoura na tag `minecraft:crops` some na primeira chuva (`atmosfera/chuva/ChuvaAcida.java:89-91`).
6. **O relevo.** Uma lavoura de 200 de lado passa de longe a grade de 24 das minas: seguir o chão é a saída, com a regra de nada no ar, coluna
   a coluna.
7. **O tamanho em memória.** De ~2,3 mil colunas de lavoura (o sítio, 1 talhão de 48 × 48) a ~180 mil (a grande, pela soma limitada dos
   talhões, o pivô dentro): a função por coluna, preguiçosa por pedaço, e não a `Obra` cheia (8 bits, no máximo 256 materiais, hoje 114:
   [[levantamento-sitios-fora-e-energia]], §5.1).
8. **O pacote da indústria.** O `silo`, a `torreDoElevador` e a `moega` são do pacote (`ruinas/industria/Desenhos.java:838`, :872, :487).
   Abri-los toca um pacote com digitais e provas (o `IndustriasTest`, o `PlantaDaIndustriaTest`), que têm de sair exatas.
9. **Os tipos novos de prédio.** São 6 no fim do `Predio.Tipo`, cada um com o switch do `Arquiteto`, a categoria do loot e o
   `p.tipo() ==` (47 linhas no grep). O `InterioresTest` reprova todo tipo sem a linha no `Ambiente.POR_NOME`
   (`mods/decoracao/src/test/java/com/devilsden/decoracao/InterioresTest.java:519-521`; `decoracao/Ambiente.java:285`): sem ela, o build
   quebra. A AR2a e a AR2b põem a linha no mesmo commit do tipo, com NENHUM até a AR4, no molde do PRESIDIO, cuja linha entrou antes do tipo
   (`decoracao/Ambiente.java:272`); a decoração entra nas famílias das duas, e as linhas levam o ◆.
10. **O enum do Carros.** A F6 é a dona dele quando roda. Todo tipo rural é MAQUINA (a `Mistura`); cada um precisa do caso no
    `CompartimentosDoVeiculo` (todos guardam: a contagem das máquinas sem um dentro fica em 5, e as peças soltas vão de 27 a 28 com a
    plataforma) e das linhas do dev; as contagens dos docs mudam (os 142 tipos).
11. **A plataforma e as barras.** A parte só de desenho fica fora da colisão e do ALCANCE (`carros/TipoDeCarro.java:1049-1052`) e já vai a
    560 px (35 m) no auto-escada (:767): o código cabe o tamanho real. A colisão de uma parte LARGA só de desenho nunca foi provada (só a
    escada e a lança, compridas): nada impede a barra de atravessar uma parede ou outro veículo, a não ser a conferência do vão livre da
    `NaFazenda` (a projeção do desenho no chão, livre de bloco e de pegada), que é a prova. A margem da `NaFazenda` é a dela, no molde do
    `ALCANCE` do `NaMineradora3C` (11: `carros/NaMineradora3C.java:46`) e do `NaMineradora4C` (12: `carros/NaMineradora4C.java:38`): a meia
    diagonal do maior veículo rural mais 1, ~7 (~9 com a plataforma solta). A linha `carros/Estacionar.java:288` é a margem dos pontos de
    coleta, não a dos veículos.
12. **O atolado** é o único código novo de pose e depende do chão de lavoura que a planta da AR1a publica: o contrato vai ao integrador
    antes (a regra 11).
13. **A placa de vídeo:** ~45 a 60 MB estimados para os 10 tipos e a peça.
14. **A pesquisa.** As distâncias, as alturas e as cores são de projeto ou de conhecimento geral; a síntese do "rural brasileiro" se valida
    por fotos antes do modelo.
15. **O custo.** O escopo cresceu: 8 frentes e a AR0b, 10 veículos e a peça, 7 blocos de lavoura, 6 tipos de prédio e 8 móveis. É o maior
    risco para o pedido de 27/11/2026 ("o mais longe possível"); a seção 8 traz a régua medida, a junção e a mínima, só com as linhas A.
16. **O galpão de máquinas.** O Carros põe os veículos e a decoração põe os móveis no mesmo galpão: sem o contrato (a conta pura dos
    veículos do galpão, que a AR3a publica e a AR4 lê), um toma a célula do outro. O contrato vai ao integrador antes de a AR3a começar (a
    regra 11).

## 7. As perguntas ao dono (P38 a P47)

Cada uma com o padrão, que vale até ele responder. As P1 a P37 estão no [[plano]], seção 7.

- **P38. A lavoura e a mancha.** A lavoura cresce só dentro da mancha de Floresta Morta (cada talhão com 80% ou mais de Floresta, e a mancha
  decide o porte), ou pode passar da borda para o bioma vizinho? O tamanho e a proporção dos biomas, que o dono aprovou, ficam como estão?
  E as poças contaminada e radioativa, que o dono pediu "apenas na floresta morta" (03/10/2026): a 9.1 as tira do terreno dos sítios (a
  regra do plano, para as construções); na fazenda, elas saem só do núcleo, dos carreadores e do acesso, e ficam nas lavouras (a fileira
  para na borda)? *Padrão: só dentro da mancha; os biomas como estão; as poças ficam nas lavouras.*
- **P39. A frequência.** "Ainda mais rara" quer dizer ~0,3 fazenda por 100 km² (uma a cada ~330 km², ~29 num mundo de 98 × 98 km, como o
  aeroporto), ou ~0,6 (uma a cada ~170 km², como a queda do ermo, que o dono pediu "mais comuns" em 09/10/2026)? *Padrão: ~0,3, ajustada
  pela medida da oferta da Floresta.*
- **P40. O porte, o molde e o critério do "cabe".** Três portes, o sítio (~60%), a média (~30%) e a grande (~10%), com as máquinas grandes,
  o armazém, os silos e o pivô só nas de cima; e um molde só, que mistura a fazenda antiga do café (o terreiro, a tulha, a colônia, o
  casarão) e a de grãos (os silos, o armazém, o galpão de máquinas, o pivô)? E qual critério diz que a grande cabe na mancha: a pegada de
  ~500 × 500 com 80% ou mais de Floresta, como cada talhão da P38, ou o disco de 250 todo na Floresta? A AR0b mediu (28/11/2026, a seção
  5.1): pela pegada com 80%, a grande cabe em ~440 manchas por mundo de 98 × 98 km; pelo disco, em ~10 (de ~1,3 a ~38), em nenhuma nos
  1.074 km² medidos da semente do dono (o acaso explica ~1 vez em 10), e as grandes achadas pelos padrões ficam abaixo de 1 por mundo. Com
  o disco, a reserva vale: o armazém de grãos e a colheitadeira grande, que o dono nomeou, descem também para a média (ou a grande passa
  os talhões da borda da mancha, a P38). *Padrão: sim e sim; o critério da P38 (a pegada com 80% de Floresta), o que a AR1a vai usar:
  com ele, a reserva não dispara, e o armazém de grãos e a colheitadeira ficam na grande.*
- **P41. As culturas.** A soja (1 bloco de altura), o milho (2), a cana (3) e o café (2, o galho cinza), secos, partidos e com frestas; de 1
  a 3 por fazenda; e, 200 anos depois, o capim seco nas entrelinhas e algumas árvores mortas da Floresta dentro da lavoura (menos que na
  mata)? *Padrão: sim.*
- **P42. O acesso.** A estrada de terra batida até a rodovia (4 a 6 de largo, até ~400), com a porteira na cerca da rodovia, em vez do
  asfalto da mina e da indústria? *Padrão: a terra batida, com a porteira.*
- **P43. As escalas.** Em metros reais (1 bloco = 1 m) onde cabe, e reduzido onde a lavoura não cabe: o talhão de 48 a 192 de lado (o real
  passa de 500 m); o pivô de 40 a 96 de raio, um talhão redondo (o real, de 200 a 800 m); os silos de 5 a 7 de diâmetro e de 9 a 14 de
  altura (os da indústria têm 7 e de 20 a 30). A plataforma da colheitadeira e as barras do pulverizador cabem no tamanho real: são só
  desenho, fora da colisão e do ALCANCE (`carros/TipoDeCarro.java:1049-1052`), e o desenho já vai a 35 m no auto-escada (:767). Elas vão na
  medida real (a plataforma de 12 a 14, as barras abertas de 24 a 36, só na lavoura aberta) ou reduzidas (de 7 a 9; até ~20)? A redução não
  vem do código: só a colisão de uma parte larga só de desenho nunca foi provada (o risco 11), e o teste do vão livre da `NaFazenda` a
  prova. *Padrão: os metros reais onde cabe; a plataforma e as barras na medida real, só na lavoura aberta, com o teste do vão livre.*
- **P44. O caminhão graneleiro.** Só o rígido de ~9,5 m (um tipo), ou também o bitrem (19,8 m) e o rodotrem (até 30 m), o cavalo com as
  carretas ligadas como o articulado (mais ~25 a 35 M eq, depois da F6)? *Padrão: o rígido agora; o bitrem e o rodotrem só com o sim do
  dono, depois.*
- **P45. O loot.** Todo veículo rural guarda ("qualquer tipo de veículo pode ter loot dentro dele", 19/11/2026): a cabine (o trator de
  cabine, as colheitadeiras, o pulverizador, o articulado, o caminhão); a caixa de ferramentas (o trator de arco e o pequeno); a carga,
  quando a carroça leva os sacos ou os latões (como a paleteira); a caçamba da carreta (como o basculante); as caixas de semente da
  plantadeira; e a carroceria do graneleiro guarda a carga de um tipo só, com chance baixa. Nos móveis, os que guardam um item (a pilha de
  sacos, a lata de semente, o fogão a lenha, a selaria com o alforje; a bancada e o carrinho de ferramentas de hoje) vasculham ou guardam
  nas categorias de hoje ('casa' e 'galpao'), com os itens de hoje, até o overhaul do loot. *Padrão: sim.*
- **P46. O atolado.** Ele veio do plano (3.8, PROPOSTA), não do dono: uma pose nova (inclinado de leve, as rodas de um lado enterradas no
  chão da lavoura, o barro seco), ou bastam o tombado e o sem roda? *Padrão: a pose nova, só na lavoura (8 a 12 M eq).*
- **P47. As cores das máquinas.** As cores reais de máquina agrícola (o vermelho, o verde com o amarelo, o azul, o laranja), desbotadas e
  sem marca, com o graneleiro na regra dos carros (o branco, o preto e o prata os mais comuns)? *Padrão: sim.*

## 8. O custo firme por frente

As linhas vêm da [[lista-area-rural]]. Duas contas, as duas do escritor, sem medida desta área:
- **o bruto:** a soma das linhas mais o custo fixo de cada frente (o pedido, o worktree, o build pela vaga, as rodadas de fotos e os docs:
  15 no alvo e 20 no teto; na AR0b, sem worktree de mod nem build, 5 e 8). É o teto de parada do pedido e o que a regra 12 confere;
- **a régua medida:** o custo das frentes feitas, por unidade (abaixo). É o esperado, provisório até a AR0b e a AR1a medirem.

Os pontos são da semanal, na régua nova de ~9 M eq por ponto.

| frente | o que faz | as linhas (mín / máx) | o bruto: alvo / teto (M eq) | pontos (a ~9 M eq) | a régua medida (M eq) | depende de |
|---|---|---|---|---|---|---|
| AR0b | a medida da oferta: o `/dd biomas` e o lab | 4 / 8 | 9 / 16 | 1,0 / 1,8 | — | nada (só lê o mundo do main) |
| AR1a | o sítio: a conta, o porte, os talhões, o chão, o acesso | 36 / 55 | 51 / 75 | 5,7 / 8,3 | ~20 a ~32 | a AR0b, a B4, a 9.1 (e o que vem antes dela) |
| AR1b | as plantações mortas: os blocos, as fileiras, o fardo, o pivô, o açude | 38 / 57 | 53 / 77 | 5,9 / 8,6 | ~24 a ~27 | a AR1a |
| AR2a | o núcleo de morar: a planta, as casas simples, o casarão, o terreiro, o curral, a cerca, a caixa d'água | 38 / 62 | 53 / 82 * | 5,9 / 9,1 | ~22 a ~29 | a AR1a, a AR1b (o fardo no curral) |
| AR2b | as construções de máquina e de grão: os silos, o armazém, a casa de ferramentas, o depósito, a tulha, o galpão, o secador | 28 / 45 | 43 / 65 | 4,8 / 7,2 | ~19 a ~25 | a AR2a |
| AR3a | o lugar, o trator, a carroça, a carreta, a plantadeira, o loot e as cores | 44 / 67 | 59 / 87 * | 6,6 / 9,7 | ~47 a ~50 | a AR2b, a F6 |
| AR3b | as colheitadeiras (a grande e a pequena), a plataforma solta, o pulverizador | 28 / 41 | 43 / 61 | 4,8 / 6,8 | ~31 | a AR3a |
| AR3c | o graneleiro, o articulado, o atolado | 20 / 30 | 35 / 50 | 3,9 / 5,6 | ~20 a ~24 | a AR3b (o atolado vale para todos) |
| AR4 | o por dentro: os ambientes, os móveis novos, o loot dos móveis | 39 / 65 | 54 / 85 * | 6,0 / 9,4 | ~35 a ~41 | a AR1b, a AR2b, a AR3a (o contrato do galpão), a 9.1 |
| **as 8 frentes (sem a AR0b)** | | **271 / 422** | **391 / 582** | **43,4 / 64,7** | **~220 a ~260** | |
| a 9.1 | o leitor do bioma; a porteira no acesso | 3 / 5 | +3 / +5 | +0,3 / +0,6 | | |
| a 9.10 | a autoauditoria da área rural | 5 / 10 | +5 / +10 | +0,6 / +1,1 | | |
| a AR0 | este estudo (o plano: de 2 a 4 pontos antigos; a medida é do integrador) | — | 10 / 20 | 1,1 / 2,2 | | |
| **a área rural inteira** | | | **418 / 633** | **46,4 / 70,3** | | |

\* O teto entre 80 e 90 leva a parte 2 declarada (a regra 12): na AR2a, o latão e a banca (2 a 3); na AR3a, o trator pequeno (5 a 8); na
AR4, a selaria, o fogão a lenha e a moenda (5 a 8). Com as linhas desta lista, a 9.1 vai de 80 a 85 no teto e leva a porteira como parte 2
(2 a 3); a 9.10 vai de 75 a 85, mais ~5 da revisão, e leva as linhas rurais (5 a 10).

- **A régua medida** (a crítica): o custo inteiro das frentes feitas, pela transcrição, dividido pelo que elas fizeram (as memórias de cada
  frente):
  - o tipo novo do Carros, ~7,8 M eq: a 4C, 1ª parte, ~93,4 em 17 linhas, com 12 tipos novos (`carros/TipoDeCarro.java:754-757`);
  - o bloco ou o móvel novo, ~2,0: a 4S, ~53,1 em 30 linhas, com 27 blocos;
  - a linha de construção ou de por dentro, de ~2,7 a ~3,6: a 3R, ~26,7 em 10 linhas, uma delas o tipo novo da borracharia; a 3C, ~28,5
    em 8 linhas;
  - a frente de estrutura nova (◇), de +25 a 50% (o [[plano]]): a AR1a.

  As 8 frentes dão de ~220 a ~260 M eq, contra 391 a 582 do bruto, e cada uma fica abaixo do bruto dela. Essa régua é a da decoração 3. No
  plano Ultra, as frentes mediram menos que o alvo: a F1 ~24,6 contra 30 (~82%) e a B4 ~14,6 contra 40 (~37%; a B4 inteira, com o build e
  a rodada do mapa, custou menos que o custo fixo do bruto), pelas medidas que o integrador deu à crítica (28/11/2026; ainda não estão nos
  docs); na Alpha, a L0 ~8 contra 45 e a V0 ~17,2 contra 58 (a memória `andamento-da-alpha`). Com a razão da B4 e da F1, as 8 frentes
  ficam de ~80 a ~210 M eq (de ~9 a ~24 pontos).
- **Contra o plano.** O plano dava de 40 a 90 pontos dos agentes na régua antiga (~5 M eq por ponto), de ~200 a ~450 M eq, com a AR1 a AR4
  de ~8 a 22 pontos cada (de 40 a 110 M eq). No bruto, cada frente fica nessa faixa (de 35 a 59 no alvo, de 50 a 87 no teto), mas são 8, e
  não 4, mais a AR0b; a soma vai a ~418 a ~633 M eq (de ~84 a ~127 pontos na régua antiga, de ~46 a ~70 na nova): o alvo fica abaixo do
  topo do plano, e o teto passa dele em ~41%. O porquê: 10 veículos novos e a peça (os 7 do plano, o trator pequeno, a colheitadeira
  pequena e o articulado), 7 blocos de lavoura, 6 tipos de prédio, 8 móveis, a pose nova e os 5 custos fixos a mais (as 4 partes e a
  AR0b). **Pela régua medida, a conta não muda:** a área rural cabe no plano. A conclusão é provisória até a AR0b e a AR1a medirem.
- **Com a folga e o integrador** (a conta da seção 0 do [[plano]]: × 1,10 a 1,15 de folga e × 1,10 a 1,20 do integrador), no bruto: de ~506
  a ~874 M eq, de ~56 a ~97 pontos, de ~0,7 a ~1,3 semana a 75 pontos por semana (o teto dos 75%). O plano dava de ~50 a 115 pontos
  antigos (de ~250 a ~575 M eq).
- **A junção** (PROPOSTA, depois da medida da AR1a): se a AR1a medir até ~60% do bruto dela, o integrador refaz os tetos pela razão medida e
  junta os pares da mesma família cujo teto novo fique abaixo de 90 (a regra 12): a AR2a com a AR2b (a régua medida dá de ~41 a ~54) e a
  AR3b com a AR3c (de ~51 a ~55). Poupa 2 custos fixos e 2 builds (de 30 a 40 M eq no bruto). A AR3a fica só (a F6 vem antes dela).
- **A mínima** (se o dono quiser menos; o padrão é a lista inteira): só as linhas A, em 6 frentes (a AR0b, a AR1a, a AR1b, a AR2, a AR3 e a
  AR4, cada uma com o custo fixo; a AR3, a 81 no teto, com a carroça como parte 2) e a linha da 9.1: de ~235 a ~348 M eq no bruto (de ~26 a
  ~39 pontos). As linhas A já trazem os móveis novos e o loot nos móveis: as linhas A do por dentro os usam, e a regra do dono pede o loot.
  Saem as 22 linhas B e as 8 C:
  - B: a estrada de terra; o fardo, o pivô e o açude; o casarão, o terreiro, o curral, a cerca e a caixa d'água; a tulha, o galpão de
    máquinas e o secador; a carreta, a plantadeira e as pinturas; a colheitadeira pequena e o pulverizador; o graneleiro e o atolado; o
    galpão de máquinas por dentro; a porteira no acesso; a autoauditoria rural da 9.10;
  - C: a placa e o mata-burro, o espantalho, o latão e a banca, o trator pequeno, o articulado, a selaria, o fogão a lenha e a moenda.

  **O dono escolhe sabendo o que sai com elas:** a decoração que não é infraestrutura (o galpão de máquinas por dentro, o fardo, o
  espantalho, a placa, o latão, a banca, a selaria, o fogão a lenha e a moenda), a tulha e o por dentro dela, e o loot dos veículos que
  saem. Na mínima, a sede da média e da grande é a casa simples (sem o casarão), a colheitadeira para no terreiro (sem o galpão) e as
  máquinas saem na cor do modelo (sem as pinturas). Só as linhas C somam de 20 a 31 M eq.
- **A ordem** (PROPOSTA): a AR0b quando a cota deixar (ela só lê o mundo; vai antes de as P38 a P40 irem ao dono). Depois, a cadeia
  inteira: a B4; a 8.1a, que cria a chave da rota nova (`plano.md:1014`); a 8.1b e as rodovias 8.6a a 8.8, que vêm antes do M9
  (`plano.md:232`); a 9.1; e só então a AR1a, a AR1b, a AR2a, a AR2b, a AR3a (depois da F6), a AR3b, a AR3c e a AR4; a autoauditoria na
  9.10. A regra do mais barato não sobe a área rural para o começo: ela depende da chave e da 9.1. A AR1b pode começar os blocos (a
  vitrine) antes de a AR1a acabar, se as famílias deixarem; a AR3a e a AR4 leem a planta da AR2, e a AR4 lê o contrato do galpão da AR3a.

## 9. A trava de coerência (o que diverge)

Nada foi corrigido; cada caso cita as duas versões.
- **As linhas do plano andaram.** O [[plano]] (3.8) cita a Floresta em "doc 06:72", a carroça em "doc 09:1170" e o trator em "doc 09:575".
  Hoje a Floresta está no doc 06:155, a carroça no doc 09:1276 e o trator no doc 09:578. Os números são os mesmos; só a linha andou.
- **A chuva na Floresta.** O JSON do bioma diz `has_precipitation: false`; a Atmosfera liga a chuva nos biomas da tag `chuva_acida`
  (`atmosfera/BiomasAtmosfera.java:38`). Um leitor tirou do JSON que a terra arada secaria por falta de chuva. No jogo chove e ela se
  molha; a conclusão (o bloco próprio) não muda, e a razão é a do código: a chuva ácida mata a plantação de cima.
- **O tipo mais comprido.** Um pesquisador escreveu que nada no código passa de 152 px (9,5 m); a locomotiva tem 304 px, 19 m
  (`carros/TipoDeCarro.java:133`). A colheitadeira e o graneleiro rígido cabem num tipo só.
- **A `RESERVAS_DA_ROTA_NOVA`.** O plano (9.1) diz que o filtro dos lagos é "feito na B4"; o código não o tem porque a B4 ainda não rodou
  (o pedido da B4 o cria). Não é contradição: é a ordem.
- **O gerador da carroça de catador.** O `META` do `lab/veiculos/carroca_de_catador.py` dá 42 × 26 (:32-33), e a ficha Java dá 36 × 25
  (`carros/TipoDeCarro.java:719`; doc 09:1276). A ficha sai do modelo pelo `lab/tipos_java.py`, então vale o Java; quem copiar o gerador
  para a carroça da fazenda confere.

## 10. Os limites deste estudo

- Nada foi medido no jogo nem no build. O bruto e a régua medida são estimativas do escritor (a régua, pelas frentes feitas); o custo real
  da AR0 é do integrador.
- A oferta da Floresta não foi medida (o repositório não tem o CSV do `/dd biomas`): a AR0b a mediu depois, em 28/11/2026 (a seção 5.1).
- A pesquisa não abriu os PDFs nem as fotos; as distâncias da planta e as chances de cada item são de projeto.
- O `FarmBlock` foi lido pelo `lab/fonte_mc.py`, no código do jogo, e não num arquivo do repositório.
- A porta da pasta não foi tocada: este estudo e a [[lista-area-rural]] entram na tabela do [[LEIA]] pelo integrador.

## O que a crítica mudou

Dois críticos (a fidelidade ao dono e a viabilidade, 28/11/2026) acharam 18 problemas: 1 alto, 8 médios e 9 baixos. O corretor conferiu
cada prova no código e nos docs de hoje; as 18 estavam certas, e todas viraram correção.
- **O loot (o alto).** A P45 deixava 4 veículos sem loot em nome de "a regra da L2", que é PROPOSTA
  (`docs/design/estudos/alpha-jogavel/lista-l2.md:6-7`), contra o dono ("qualquer tipo de veículo pode ter loot dentro dele":
  `docs/design/03-alpha-jogavel.md:74`). Agora todo veículo rural guarda, como a carga da paleteira e a caçamba do basculante de hoje
  (`carros/loot/CompartimentosDoVeiculo.java:235-237`, :152). Nos móveis, guarda todo o que "teoricamente" guarda um item; o armário que
  não existia saiu (a bancada e o carrinho de hoje já guardam: `decoracao/GuardaDaMobilia.java:118`, :124).
- **As letras.** Os móveis novos e o loot nos móveis passaram a A; a mínima lista as 30 linhas que saem e diz ao dono o que sai com elas.
- **Os veículos fora sem pergunta.** A colheitadeira pequena e o trator articulado entram, numa AR3c nova (a AR3b passaria de 90 no teto).
- **A ordem.** A medida da oferta virou a AR0b, que roda antes das P38 a P40; a P40 tem a reserva; a AR2b não depende mais da AR3a, a AR4
  depende da AR1b e da AR3a, e a ordem escreve a chave (8.1a) e as rodovias (8.6a a 8.8).
- **O código.** O tipo de prédio sem a linha no `Ambiente.POR_NOME` quebra o build (o `InterioresTest`), e a linha vai no commit do tipo;
  o galpão de máquinas ganhou a receita de parede e o contrato das células dos veículos; a casa da colônia, a variante sem o `muroDoLote`;
  a `NaFazenda`, a margem própria (a do `Estacionar.java:288` é a dos pontos de coleta); a grade de 24 é a da base (o presídio usa 16).
- **As escalas.** A P43 oferece a plataforma e as barras na medida real (só desenho, como os 35 m do auto-escada), com o teste do vão
  livre; a soma dos talhões da grande cabe na pegada, e o pivô é um talhão redondo de raio até 96.
- **Os rótulos.** As aspas do plano saíram da lista; as poças da Floresta saíram das regras do dono e foram à P38; o "não por escolha" da
  grande virou "por projeto"; a tabela dos portes bate com a lista e dá a chance de cada item.
- **O custo.** O bruto subiu (o alvo das frentes, de 365 para 391), e a seção 8 ganhou a régua medida: por ela a área rural cabe no plano, e
  a conclusão ficou provisória. A 9.1 e a 9.10 declaram a parte 2 (os tetos vão a 85).
- **Fora desta correção:** a carroça de catador, que a L2 pôs fora (`carros/loot/CompartimentosDoVeiculo.java:259-262`), cai na mesma
  regra do dono; é da L2, e vai ao integrador. As medidas da F1 e da B4 (~24,6 e ~14,6 M eq) são as que o integrador deu à crítica: não
  estão nos docs.
