---
title: Arquitetura — a porta de entrada
atualizado: 13/11/2026
cobre: como o ambiente de desenvolvimento e os mods do Devils Den funcionam HOJE; também é a porta para os outros acervos
---

# Mapa da arquitetura

Comece aqui:
- "o que está instalado e onde?" → [[01-ambiente]];
- "como um mod é montado?" → [[02-anatomia-de-um-mod]];
- "como compilo os mods do pack?" → [[04-os-mods-do-pack]];
- "como vejo o mundo gerado?" → [[05-ferramentas-de-teste]];
- "como o mundo do Devils Den é gerado?" → [[06-o-chao-do-mundo]];
- "como funcionam a neblina, a chuva ácida e os eventos do clima?" → [[07-a-atmosfera]];
- "onde ficam as cidades, como as estradas e as vilas são construídas?" → [[08-cidades-e-estradas]];
- "como é a rotatória do centro da metrópole (a fonte, o monumento, as bocas)?" → [[08-cidades-e-estradas]], "A rotatória do centro";
- "onde ficam os carros abandonados, e como são desenhados?" → [[09-os-carros]] (e os veículos de serviço do ajuste do M4A1: o
  caminhão da escada, o trator e a carreta de bagagem do aeroporto, a paleteira; os pallets estão em [[10-a-ferrovia]]);
- "por onde passa a ferrovia, onde ficam os pátios, como a altura do trilho é calculada, como é o trilho em blocos, e a passagem de nível com a cancela?" → [[10-a-ferrovia]];
- "que metrópoles têm metrô, por onde passam as linhas, como são as estações, os acessos e o estrago?" → [[11-o-metro]].
- "que metrópole tem aeroporto, onde ele fica, como são a pista, os prédios e o estrago?" → [[12-os-aeroportos]].
- "que cidade sem aeroporto tem pista de terra, onde ela fica e como é? onde caiu um avião fora do aeroporto, e longe de quê (a
  queda pode cair numa pista de terra)?" → [[12-os-aeroportos]] ("As pistas de terra" e "As quedas de avião fora do aeroporto"); os
  teco-tecos das pistas e os destroços das quedas → [[13-os-avioes]].
- "como é feito um avião (as seções, a montagem, o dono de cada célula, o desenho), como acrescento uma família, como vejo cada
  família (o jato médio, o intermunicipal, o nacional, o internacional), e como os aviões ficam nos aeroportos, nas quedas fora deles e
  nas pistas de terra?" → [[13-os-avioes]].
- "a cidade tem a queda de avião?" (1 em cada 20 metrópoles, pelo dado da semente dela; a chave "todas" do mundo de teste; o
  `/dd metropole quedas`) → [[08-cidades-e-estradas]], "A queda de avião dentro da metrópole (M4A2h)";
- "por que o avião parou ali?" (o caminho, a força gasta só no chão, S; os prédios cortados por classe; e, no mod Carros, a ordem da
  cidade: o nariz até S, cada pedaço atrás do de antes, a cauda atrás da fuselagem) → [[08-cidades-e-estradas]], "O plano da queda", e
  [[13-os-avioes]], "O avião e os carros da queda na metrópole".
- "onde ficam os galpões de carga e as estações de passageiros, e quantos trens e maquinários cada lugar tem?" → [[10-a-ferrovia]].
- "onde ficam os trens e as máquinas, e como ficam no trilho (ou descarrilados)?" → [[09-os-carros]] e [[10-a-ferrovia]].
- "onde ficam os trens parados do metrô, e como cabem no túnel?" → [[11-o-metro]] (o vagão: [[09-os-carros]]).
- "que móveis tem dentro dos prédios (o escritório, a vendinha, o mercado, a farmácia, o hospital, a praça), como os cômodos são achados
  e como os móveis desviam da porta, da escada e dos carros?" → [[14-a-decoracao]].
- "que metrópole tem distrito industrial, onde ele fica, que plantas tem (a metalúrgica, a química, os silos, a subestação) e como são as
  estruturas, o estrago e os veículos parados?" → [[15-a-industria]].
- "que metrópole tem base militar, onde ela fica, o que tem dentro (a cerca dupla, a portaria, o pátio, o heliponto, a pista) e onde
  ficam os bloqueios militares das rodovias?" → [[16-as-bases-militares]].
- "que metrópole tem presídio, onde ele fica (fora da cidade, na franja dela, desde 16/10/2026), longe de quê, como é o acesso, a cerca de
  fora, a faixa de segurança, a esplanada com o bloqueio policial e o presídio murado?" → [[08-cidades-e-estradas]], "O presídio fora da
  cidade"; os veículos dele (o ônibus de presos, as viaturas, os carros dos visitantes) → [[09-os-carros]].

| documento | responde |
|---|---|
| [[01-ambiente]] | o que está instalado na máquina, onde, em que versão, e para que serve: os dois Javas, o MCP, o Minecraft, o CurseForge, o cofre e as ferramentas do `lab/` |
| [[02-anatomia-de-um-mod]] | o molde `lab/mod-teste`: arquivos, versões, como compilar, como abrir o jogo de teste, e onde quebra |
| [[03-fontes-para-1-20-1]] | onde procurar como algo funciona **no 1.20.1**: o código do jogo gerado localmente, o MCP, a documentação online, em ordem de confiança |
| [[04-os-mods-do-pack]] | o build com vários mods em `mods/`: versões, dependências entre os nossos mods, onde ficam os jars (fora do OneDrive) |
| [[05-ferramentas-de-teste]] | o `devilsden_dev`: roteiro automático, mapa visto de cima, contagem e fotos, ou seja, como o agente "vê" o mundo; desde 30/10/2026, o `/dd rua2r` e os roteiros `d3-2r` a `d3-2r-e` (a frente 2R); desde 30/10/2026, o `/dd veiculos2c` e os roteiros `d3-2c` a `d3-2c-n` (a frente 2C); desde 31/10/2026, o `/dd saude2s` e os roteiros `d3-2s` a `d3-2s-f` (a frente 2S); desde 31/10/2026, o `/dd publicos2a` e os roteiros `d3-2a` a `d3-2a-c` (a frente 2A); desde 31/10/2026, o `/dd obras3o` e os roteiros `d3-3o` a `d3-3o_e` (a frente 3O); desde 31/10/2026, o `/dd rua3r` e os roteiros `d3-3r` a `d3-3r_h` (a frente 3R); desde 31/10/2026, o `/dd veiculos3c` (a busca e a vitrine) e os roteiros `d3-3c` a `d3-3c_e` (a frente 3C); desde 05/11/2026, os roteiros `d3-respostas` e `d3-respostas_b` e os itens 17 e 18 da vitrine da 3C (o conserto das respostas do dono); desde 05/11/2026, o `/dd decoracao3i`, a vitrine da 3I, o `Decoracao3INasBuscasTest` e os roteiros `d3-3i` a `d3-3i_h` (a frente 3I); desde 06/11/2026, o `/dd decoracao3d` (a vitrine; o ir que procura o rumo mais livre), o `Decoracao3DNasBuscasTest` e os roteiros `d3-3d` a `d3-3d_h` (a frente 3D); desde 06/11/2026, o `/dd veiculos4c` (a busca cidade por cidade, até 48.000), a vitrine da 4C, o `Veiculos4CNasBuscasTest` e os roteiros `d3-4c` a `d3-4c_g` (a 1ª parte da frente 4C); desde 10/11/2026, o `/dd decoracao4a` (as buscas até 48.000 na base e no macaco debaixo da asa; a origem fixa), a vitrine da 4A, o `Decoracao4ANasBuscasTest` e os roteiros `d3-4a` a `d3-4a_j` (a frente 4A); desde 13/11/2026, o `/dd decoracao4r` (o `IrNa4R` e a `VitrineDa4R`: uma fileira a cada 16, o corredor limpo), o `Frente4RNasBuscasTest` e os roteiros `d3-4r` a `d3-4r_h` (a frente 4R) |
| [[06-o-chao-do-mundo]] | o mod Terra: o tipo de mundo, por que não há água nem minério, o relevo, os 5 biomas, o vulcão, os blocos e líquidos novos, as árvores mortas, o "nenhum mob comum" e o Nether desligado |
| [[07-a-atmosfera]] | o mod Atmosfera: a neblina da manhã, as cinzas e os sons, a chuva ácida, os eventos (tempestades, raios secos, terremoto, grande erupção) e o comando /clima |
| [[08-cidades-e-estradas]] | o mod Ruínas: onde ficam as ruínas, as vilas e as metrópoles; as rodovias entre elas (o greide, o asfalto de cada bioma, o estrago, as pontes e os postes); as vilas (ruas com calçada, prédios destruídos, explosões), as ruínas soltas, os estabelecimentos (posto, mercado, hospital, escola…) e as metrópoles (torres, avenidas, o chão aplainado e, desde 07/10/2026, a rotatória do centro com a fonte seca ou o monumento); desde 30/10/2026, a frente 2R: a banca, a sirene, os abrigos (vila e rodovia), as tampas e os poços, a calçada de cada lote, a estação dos compartilhados, o quartel e a delegacia (a base 11); desde 31/10/2026, quem lê a base 11 (a garagem da 2A); desde 31/10/2026, a cerca e a porteira da rodovia (a `CercaDaRodovia`, a 3O); desde 31/10/2026, a rua, a obra, a praça e a rodovia da 3R (a fita, o cartaz, a barricada, o andaime e o tapume, o coreto, o táxi e o mototáxi, a borracharia, a defensa, a cruz); desde 05/11/2026, a `RegraDasRespostas` (a caçamba em ~20% dos esqueletos); desde 06/11/2026, a varanda larga da casa da 3D (o `Varandas3D` do `cidade/`, chamado pelo `Arquiteto`; o `Varandas3DTest`); desde 13/11/2026, a frente 4R: a `RegraDa4R`, o `Obras4R` (a garagem, a porta giratória, a gaiola, a teresa, a torre de treino, o heliponto, a tabela, a cabine, a pista de skate), os `PostosDeSaude` (o `POSTO_DE_SAUDE` nos `lotesVazios()` das plantas; as `salas()` e o `caraEm`), a `Rua4R` (a fita de pregos, os cones e os cavaletes, o pilarete e o frade, a obra parada e as reservas, a pipa no poste) e o `Lixao4R` |
| [[09-os-carros]] | o mod Carros: os carros abandonados nas rodovias, nas ruas, nas avenidas, nas vagas dos estacionamentos e junto das bombas dos postos; os blocos que ocupam (a colisão), o desenho a partir dos modelos do Blockbench e as texturas por código; desde 30/10/2026, a frente 2C: o camburão, o pátio de apreensão, o resgate, a baia, a ambulância de caixa, o socorro, as malas novas e o carrinho de bordo; desde 31/10/2026, a frente 3C: a base 9, a escavadeira e a pá da mina, a carroça, a bicicleta de peças, o táxi e o mototáxi, o carro-forte e o vagão por dentro; desde 05/11/2026, o carro-forte arrombado por dentro (o cofre, as prateleiras, nenhum decalque no ar) e o caminhão de bombeiro na baia em ~65% das cenas; desde 06/11/2026, a 1ª parte da frente 4C: a viatura carregada, os bombeiros (as persianas, a frota, o auto-escada), os militares novos, o aeroporto (a carreta de contêiner, o CCI, os calços, o isopor), a perfuratriz e o pipa, a bicicleta infantil; a extensão e as 8 faltas da base 9; a `RegraDa4C`; desde 13/11/2026, o `Malha4R` (a malha de furos na bancada da cava, um DEPOIS) e as reservas baratas da vala que a Frota lê (o `Rua4R.reservas`; a prova `FrotaSemAQuedaTest.comA4RSoMudamAsRuasDasValas`) |
| [[10-a-ferrovia]] | a ferrovia (M4A1a, no mod Ruínas): quem tem trem e quem liga com quem, os pátios terminais fora das metrópoles, o traçado octilinear com o arco em cordas, os ramais para as vilas, os donos das colunas, o perfil do trilho e os tipos das passagens de nível; o trilho de bitola larga em blocos (o bloco dono que desenha a via inteira, as 76 formas de reta, corda e dobra, a altura de 2 em 2 px), os modelos feitos em código, as texturas, o para-choque, a treliça e a vitrine; a sinalização da passagem de nível (o mastro com a cancela, a lança desenhada em qualquer ângulo, o sinal, a cruz e a placa de aviso); desde o M4A1b, o terminal de carga de cada metrópole com pátio (os armazéns com o cais, os pátios de carga com os contêineres, o pórtico, a proporção do dono por lugar) e as estações das vilas (a de testa e a parada ao lado); os números medidos; desde 13/11/2026, os sinais de mastro de aviso antes das estações (a 4R, o `Rua4R.sinaisDaEstacao`) |
| [[11-o-metro]] | o metrô (M4A1c, no mod Ruínas): só as metrópoles de raio 465 ou mais; as linhas rasas e fundas debaixo das avenidas, o perfil (a estação plana, o túnel até 1 em 8, a funda debaixo da rasa), as estações (as plataformas, a ilha e o mezanino, a baldeação), os acessos nos lotes reservados (a escada, a cobertura, o totem com o símbolo), o estrago (o desabamento, o afundamento da pista, o trilho arrancado), os blocos novos e a arte; o plano de cada chunk e os números medidos; os trens parados (o lugar dos vagões do mod Carros e o vão); desde 30/10/2026, a frente 2R: a catraca, o portão de serviço, a máquina de bilhetes, o guichê e o portão sanfonado; desde 31/10/2026, o vagão por dentro da 3C (o mapa, os anúncios, as alças, o lixo); desde 05/11/2026, o abrigo no metrô e o lixo da 3I (o pé da escada, a plataforma); desde 10/11/2026, a lixeira seletiva no metrô (a 4A, cada uma provada no plano do chunk); desde 13/11/2026, o `Metro4R` (a 4R: o terceiro trilho, o sinal do túnel e o auto de linha pelo contrato `autoDeLinha`) |
| [[13-os-avioes]] | os aviões (M4A2, no mod Carros): a seção de avião (a Categoria.AVIAO: as caixas explícitas, o raio de 10 m, a meia escala, as variantes da pintura 2), a família e a montagem (a pose do grupo, o espelho, o tonel virado), o dono de cada célula, a pose pelos 3 apoios, o casco de placas giradas e a arte por posição, o desgaste (o parado em pontos e escorridos, o destroço e o queimado), os amassados da destruição, o desenho (a distância do avião, a guarda, a luz do grupo), as seis famílias (o jato médio; o teco-teco, o bimotor e o turbo-hélice; o jato regional; o jato largo), os aviões nos aeroportos (as cenas de cada grau, as peças soltas, os miúdos, o fogo), os aviões caídos fora dos aeroportos (as cenas de cada tipo de queda, a saída, os montes de areia) e os teco-tecos das pistas de terra, a integração das partes, as vitrines, como acrescentar uma família e os números medidos; desde 13/11/2026, o custo da 1ª conta da queda com a 4R (312,5 ms sob a carga do build inteiro, 265,6 e 203,1 sozinho; igual com e sem a 4R: a regra da lista §7.1) |
| [[14-a-decoracao]] | a decoração (a 1ª e a 2ª leva, 15/10/2026, a 3ª e a 4ª, 16/10/2026, a parte 2 da atualização de variação, 17/10/2026, o mod devilsden_decoracao): os 132 móveis, a parte 2 (as variantes, os de parede, o chefe, os emprestados e a sala saqueada), os guardados com o loot do baú, a delegacia, os bombeiros e os interiores da indústria e os três estados (inteiro, gasto, tombado), os modelos e as texturas por código, os cômodos do Volume pronto (a porta, as entradas, a escada), os ambientes por tipo de prédio, as receitas e as regras (o caminho aberto, a densidade), o gancho que mobilia sem mudar os prédios e desvia dos veículos, o lixo nas calçadas, as prévias e os roteiros; desde 30/10/2026, as manchas `SOCORRO` e `REVISTA` que a 2C deixa na `Carga`; desde 31/10/2026, a frente 2S: os setores do hospital, a base 1 do teto, as peças e as cenas da saúde; desde 31/10/2026, a frente 2A: os cômodos da emergência, o aeroporto por dentro, o saguão a céu aberto, as bases 2 e 6; desde 05/11/2026, nada flutuando: os pendurados da base 1 presos de verdade (o `PenduradosPresosTest`); desde 05/11/2026, a frente 3I: o `Industria3I`, o `Rua3I` (as bases 3, 4 e 8, a beira do lote), o `Metro3I`, a `RegraDa3I`, o `Frente3ITest`, o `Presos3ITest` e o `GiroDosModelosTest`; desde 06/11/2026, a frente 3D: o `Interiores3D` (os ganchos), o `Comercio3D`, a `Casa3D`, a `Obra3D` e a `Praca3D`, a `RegraDa3D`, o `Comodos.pedacosAoAr` (o quintal, a varanda, a laje, a base 5, o coreto, o cofre), o `Frente3DTest` e o `Presos3DTest`; desde 10/11/2026, a frente 4A: o `Interiores4A` (os ganchos), o `Aeroporto4A` (o corte das alas do terminal, `Comodo.antesDoCorte`; o macaco debaixo da asa na conta do mundo), o `Base4A`, o `Industria4A` e o `Rua4A`, a `RegraDa4A`, os ambientes IMIGRACAO, FREE_SHOP, REVISTARIA e VESTIARIO, o `Frente4ATest` e o `Presos4ATest`; desde 13/11/2026, o gancho da 4R na decoração (o `Comodos4R` e as caras do posto de saúde no fim do `Ambiente`, que a 4S mobília) |
| [[12-os-aeroportos]] | os aeroportos (M4A1d, no mod Ruínas): quem tem (as maiores metrópoles, ~20%), o sítio fora da cidade (a ordem de leitura: lê os povoados e a ferrovia), o chão num nível só, a pista com as pinturas e os números, a taxiway, o pátio, o terminal, a torre, os hangares, o acesso até a primeira rua, a cerca, a mobília, as crateras e o estrago; os blocos e as texturas; os números medidos; desde 09/10/2026, as pistas de terra perto das cidades sem aeroporto (o sítio, a planta, o chão, o hangarzinho e a mobília) e as quedas de avião fora dos aeroportos (na linha da pista e no ermo: onde, longe de quê, também da pista de terra, e o chão da queda); desde 30/10/2026, o atendimento de solo (o gerador, o rebocador, a esteira de porão, a cena parada) e o motor no berço (a 2C, no Carros); desde 31/10/2026, o saguão sem teto mobiliado e o aeroporto por dentro da 2A; desde 05/11/2026, o painel suspenso e a placa do saguão presos no teto pelo perfil; desde 06/11/2026, a 4C: o CCI, a carreta de contêiner, os calços e o isopor (o `Aeroporto4C`); desde 10/11/2026, o aeroporto por dentro da 4A (a imigração, o free shop e a revistaria cortados da ala de cima; a passarela, a máquina de embalar, o guarda-volumes, o medidor nos portões, o macaco e a plataforma do hangar, o console da torre); desde 13/11/2026, os miúdos do pátio (a 4R, o `ChaoDoAeroporto.miudosDoPatio`) |
| [[15-a-industria]] | os distritos industriais (M4A5, a 1ª rodada, 16/10/2026, no mod Ruínas): quem tem (~1/3 das metrópoles), o sítio do lado de uma rodovia de saída (longe das pistas de terra e das quedas), a espinha, a portaria, a entrada, os lotes de cada tipo (a metalúrgica com o dente de serra, a chaminé e o alto-forno; a química com os tanques, as torres, a tubovia e o flare; os silos com o elevador e o forno; a subestação com os transformadores, os pórticos e a torre), o armazém, o estrago, nada voando, as obras no chunk, os veículos parados do mod Carros, as prévias e o roteiro; desde 31/10/2026, a indústria por fora da 3O (o `Obras3O`, a máscara da decoração, o saque do cobre); desde 05/11/2026, a indústria por dentro da 3I (a prensa, o posto de solda, a esteira, os EPIs, o andar caído e o dominó, o relógio de ponto, o turno interrompido); desde 10/11/2026, a indústria por dentro da 4A (o vestiário, o laboratório, o reator, a ensacadeira, o banco de baterias na casa de comando, o pé dos silos, o extintor e o relógio); desde 13/11/2026, o `Industria4R` (a 4R: o tombador só a céu aberto, o barrilete, os fardos do armazém; os materiais novos no fim do `Material`) |
| [[16-as-bases-militares]] | as bases militares e os bloqueios militares das rodovias (a 1ª rodada, 16/10/2026, no mod Ruínas e no Carros): quem tem (~15% das metrópoles; o posto, o batalhão e a base aérea), o sítio fora da cidade (longe dos aeroportos, das pistas, das quedas, dos distritos industriais e das rodovias), a cerca dupla com a concertina, a portaria, as torres, o pátio das viaturas, o heliponto, o hangar, a pista, o paiol, o estrago; os bloqueios nas entradas das metrópoles e nos acessos das bases (~1 para cada 8 da polícia) com a fila civil; os sacos de areia; os veículos; a prova de que o resto fica igual; as prévias e o roteiro; desde 30/10/2026, a frente 2B: as antenas, a barraca grande, a campanha (o acampamento desmontado, a rede, os ouriços), o bloqueio rompido e a queda do helicóptero; desde 30/10/2026, o caça em manutenção e os pertences no bloqueio (a 2C, `NaBase2C`); desde 31/10/2026, os interiores da base da 2S (a roupa de cama e o despencado, o baú no pé, a partida às pressas, os três paióis); desde 06/11/2026, os veículos da 4C nas bases (o `NaBase4C`); desde 10/11/2026, a base por dentro da 4A (o caldeirão, a plataforma, o console, a central militar, o armário do soldado, o baú de madeira crua, os miúdos); desde 13/11/2026, o `Militar4R` (a 4R: a pista de obstáculos, as macas, o extintor sobre rodas e a cadeira de campanha pelo `Acampamento`) |
| [[17-o-lixo-e-o-aterro]] | o lixo (a frente 1L da atualização de variação, **entregue** e integrada em 17/10/2026; mods Ruínas e Decoração): as lixeiras de metal na frente das casas, as caçambas verdes do comércio (o PontosDeColeta), o lixo novo das calçadas com os focos e a cota, as manchas da carga dos veículos e o aterro sanitário regional; as fotos no jogo ainda não rodadas; desde 31/10/2026, a caçamba de entulho (o `PontosDeColeta.Tipo.ENTULHO`, a 3R); desde 05/11/2026, a caçamba de entulho em ~20% dos esqueletos; desde 05/11/2026, o lixo de verdade da rua da 3I (os miúdos, o vento, o enganchado, a cota, os perdidos); desde 13/11/2026, o lixão da vila e os fardos de reciclável (a 4R, o `Lixao4R` e o contrato `lixao`) |
| [[18-a-energia]] | a energia (a frente 1E da atualização de variação, **entregue** e integrada em 17/10/2026; mods Ruínas e Carros): os postes com fio nas rodovias por regime (de metal perto das metrópoles, de madeira perto das vilas), as subestações das cidades, as linhas de alta tensão, a subestação de cada planta industrial e o carro no poste de madeira; as fotos no jogo ainda não rodadas; a base 7 dos fios (a fita zebrada, as pontas fora dos postes, os enfeites, o estai; 30/10/2026); desde 31/10/2026, o transformador de poste e a seccionadora (a 3O); desde 05/11/2026, o transformador estourado preto de fuligem (o `TransformadorEstouradoTest`); desde 13/11/2026, o preso no fio (a 4R: a pipa, o tênis e a sacola, pela `FichaDosFios.doPoste` e o `Rua4R.fioEnfeitado`) |
| [[19-o-vidro]] | o vidro (a frente 2G da atualização de variação, **entregue** e integrada em 17/10/2026, no ramo da integração da onda 2; mod Ruínas): a vidraça que trinca, fura, parte ao meio ou estilhaça no ponto do golpe, as fachadas com o vidro quebrado nessas formas, a indústria, o metrô, o abrigo, as bases, o aterro sanitário e a energia pela posição; as fotos no jogo ainda não rodadas |
| [[20-a-mineradora]] | a mineradora (a frente 1M da decoração parte 3, 18/10/2026; mod Ruínas): a pedreira de brita parada na franja de ~31% das metrópoles (a chance do aterro, o pedido do dono), a cava em bancadas com a rampa, o britador com os volantes, as correias inclinadas, as pilhas e o minério de ferro empobrecido do dono nas faces e na pilha; as fotos no jogo ainda não rodadas; desde 31/10/2026, a 3O na mina (a peneira, o pneu gigante, a drenagem); desde 31/10/2026, a 3C na mina (a escavadeira, a pá, o basculado e o sem pneu); desde 06/11/2026, a perfuratriz e o caminhão-pipa da 4C (o `NaMineradora4C`); desde 13/11/2026, a caçamba solta na oficina e a malha de furos (a 4R, o `DesenhosDaMineradora.cacambaNaOficina` e o `Malha4R`) |

## Estado em 06/10/2026

- **M0 (fundação) concluído:** `mods/` com núcleo, terra e as ferramentas de teste. Ver
  [[04-os-mods-do-pack]] e [[05-ferramentas-de-teste]].
- **M1 (o chão do mundo) aprovado**, com os refinamentos M1d, M1g e M1h (o vulcão): ver
  [[06-o-chao-do-mundo]].
- **M2 (atmosfera e clima) feito, com os ajustes do dono:** ver [[07-a-atmosfera]].
- **M3a (povoados e estradas) aprovado pelo dono:** ver [[08-cidades-e-estradas]].
- **M3b (vilas e ruínas) aprovado pelo dono.**
- **M3c1 (prédios completos e variados) APROVADO em 06/10/2026:** ver [[08-cidades-e-estradas]].
- **M3c2 (os estabelecimentos) APROVADO em 06/10/2026:** ver [[08-cidades-e-estradas]].
- **M3c3 (as metrópoles) APROVADO em 06/10/2026, com o ajuste do estrago das torres** (o aço em
  qualquer andar, não em todas, e os prédios desabados de um lado). Ver [[08-cidades-e-estradas]].
- **M3d (o loot) APROVADO em 06/10/2026:** baús e barris dentro dos prédios, com itens do jogo por
  tipo de prédio, provisórios até o overhaul (móveis e itens próprios). Ver [[08-cidades-e-estradas]].
- **M4 (carros abandonados) em andamento:** o M4a (os carros no mundo: nas rodovias, nas ruas, nas
  avenidas, nos estacionamentos e nos postos) feito em 06/10/2026, esperando o dono. Ver
  [[09-os-carros]].
- **M4A1a (a ferrovia) feito e visto no jogo em 07/10/2026**, com as decisões do dono do mesmo dia (fotos em
  `docs/design/fotos/m4a1a/`). Os modelos dos trens e do maquinário (a arte do M4A1b) estão no mod Carros; os
  galpões, as estações e os trens no mundo estão em andamento. Ver [[10-a-ferrovia]].
- **M4A1c (o metrô) feito e visto no jogo em 07/10/2026** (fotos em `docs/design/fotos/m4a1c/`); os trens parados (o vagão
  do metrô, no mod Carros) feitos na conta no mesmo dia, sem fotos. Ver [[11-o-metro]].
- **M4A1d (os aeroportos) feito e visto no jogo em 07/10/2026** (fotos em `docs/design/fotos/m4a1d/`): o sítio nas maiores metrópoles, o chão,
  a pista, os prédios, o acesso, a cerca, a mobília e o estrago. Ver [[12-os-aeroportos]].
- **M4A2a (a base dos aviões e a fatia vertical, o jato_medio) feito e fotografado em 08/10/2026** (fotos em
  `docs/design/fotos/m4a2a/`); o dono escolheu o casco de placas e a ferrugem "Mais fina e menos": o desgaste refeito na conta no
  mesmo dia (o parado em pontos e escorridos, o destroço numa camada própria e, na revisão, a fuligem do queimado em outra, com a
  regra dela: o fogo sobe), sem fotos (o roteiro
  `mods/dev/roteiros/m4a2a-ferrugem.txt`). Ver [[13-os-avioes]].
- **M4A2b, c, d e e2 (as outras cinco famílias e os aviões nos aeroportos) feitos na conta em 08/10/2026 e juntados na integração**
  (o build inteiro passa): há aviões nos aeroportos, vistos no jogo em 09/10/2026 (o roteiro da integração,
  `mods/dev/roteiros/m4a2-integracao.txt`; as pranchas em `docs/design/fotos/m4a2/`). Ver [[13-os-avioes]], "A integração do M4A2".
- **M4A2f e g (as quedas de avião fora dos aeroportos e as pistas de terra) feitos na conta em 09/10/2026 e juntados na integração do
  mesmo dia** (o build inteiro passa; a queda foge da pista de terra; pelas duas medidas do jogo do mesmo dia, o chão das quedas é a
  regra dos assentos com o teto do campo): vistos no jogo em 09/10/2026 (o roteiro das duas, `mods/dev/roteiros/m4a2-fg.txt`, no
  teste_m4u: 12 de 15 quedas sorteadas acharam lugar, cada pedaço do chão no teto dele); dois defeitos das fotos corrigidos na conta
  no mesmo dia, o assento redondo com os anéis da volta e a asa inteira do teco-teco de pé como um poste (o contorno irregular do
  assento e as seções soltas deitadas; refeitos na revisão do mesmo dia: o assento da primeira correção ainda era um círculo
  deslocado, e a deriva em T e a cabine do teco-teco ainda ficavam de lado; e na segunda revisão: os degraus da volta ainda eram
  anéis paralelos à beira, e as seções soltas ainda ficavam numa ponta, agora o perfil da volta e a seção solta acomodada; e na
  terceira: as soltas ainda pairavam encostadas na beira de um degrau, agora apoiadas no chão de verdade); juntados em 10/10/2026 com
  as quantidades do dono (~1 queda a cada ~170 km² no ermo, a metade das pistas de terra; o build inteiro passa e a junção foi medida),
  esperando as fotos de novo, no mundo novo teste_m4v. Ver [[12-os-aeroportos]] e
  [[13-os-avioes]], "A integração do M4A2f e g".
- **M4A2h (a queda de avião dentro das metrópoles, 1 em 20) feito na conta em 10/10/2026, nas partes a (o plano), b (os prédios
  cortados), c (o chão, os postes e o mobiliário) e d (o avião e os carros), e juntado na integração do mesmo dia** (o build inteiro
  passa; as decisões que cruzavam as partes, medidas: a silhueta legível, o centro do fogo atrás do nariz, o leito da cauda presa, a laje
  solta da beira, a tabela da faixa pelo desenho; revistas em 11/10/2026: a beira quebrada do leito, a cauda deitada no leito, a laje só
  na pista, os 3 apoios medidos na pose posta; e de novo no mesmo dia: a beira que sobe pelo alto do corte, o grupo da cauda
  inteiro, a prova da laje pelo contrato): sem rodada no jogo. Ver [[08-cidades-e-estradas]], "A queda de avião dentro da
  metrópole (M4A2h)", e [[13-os-avioes]], "O avião e os carros da queda na metrópole".
- **M4A5 (os distritos industriais, a 1ª rodada) feito na conta em 16/10/2026** (o build inteiro passa): ~1/3 das metrópoles com
  distrito, as quatro plantas (a metalúrgica, a química, os silos, a subestação) e o armazém, o estrago, os veículos parados; vistos só
  nas prévias da conta, sem rodada no jogo (o roteiro `industriais.txt`). Ver [[15-a-industria]].
- **As bases militares e os bloqueios militares das rodovias (a 1ª rodada) feitos na conta em 16/10/2026**: ~15% das metrópoles com
  base (o posto, o batalhão e a base aérea), os bloqueios nas entradas das metrópoles e nos acessos das bases (1 para cada ~8,7 da
  polícia), os sacos de areia; vistos só nas prévias da conta, sem rodada no jogo (o roteiro `militares-bases.txt`). Ver
  [[16-as-bases-militares]]. **A 2ª rodada (16/10/2026, as ressalvas do dono):** a base aérea em ~1/3 das bases, com a pista maior, os
  caças em fila, os hangares com o caça, a torre de controle e os helicópteros; o acampamento dos soldados (as barracas de lona, o ninho
  de metralhadora vazio, a mesa, as caixas, os galões, o varal) nos bloqueios e nas bases; a roda solta sempre deitada ([[09-os-carros]]).
- **O presídio fora da cidade (a ressalva 1 do dono de 16/10/2026) feito na conta em 16/10/2026**: o presídio saiu do quarteirão da
  metrópole (a planta dela voltou à de antes do M4A3) e fica na franja da cidade, com a cerca de fora, a faixa de segurança, a esplanada
  com o bloqueio policial e o acesso próprio até a rodovia; vistos só nas prévias da conta, sem rodada no jogo (o roteiro `m4a3.txt`, num
  mundo novo). Ver [[08-cidades-e-estradas]], "O presídio fora da cidade".
- **O pack está vazio**: ver [[../modpack/00-catalogo]].
- Plataforma fechada: Fabric + Minecraft 1.20.1 ([[fabric-1-20-1]]).

## Os outros acervos

| acervo | responde | porta |
|---|---|---|
| aprendizados | "essa ideia já tem resposta?" | [[../aprendizados/00-indice]] |
| modpack | "esse mod conflita? o que muda se adicionar X?" | [[../modpack/00-catalogo]] |
| lore | "o que é o mundo do Devils Den?" (somente leitura) | [[../lore/00-canone]] |
| design | "o que o dono pediu? o que falta? em que ordem?" | [[../design/00-capitulos]] |
| video | "que vídeos já fizemos? onde está o vídeo final? como começo um vídeo novo?" (desde 17/10/2026) | [[../video/00-videos]] |
| memória | "o que foi decidido, e por quê?" | `MEMORY.md` em `C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`, fora do projeto. Link como [[fabric-1-20-1]], sem pasta, é memória |
