---
title: Os aeroportos — o mod Ruínas (M4A1d): quem tem, o sítio fora da cidade, o chão em H, a pista e as pinturas, os prédios, o acesso, a cerca, a mobília e o estrago; as pistas de terra (M4A2g) e as quedas de avião fora dos aeroportos (M4A2f)
atualizado: 26/11/2026
cobre: mods/ruinas, pacote povoado (Aeroportos, a sobrecarga Povoados.curva), pacote cidade (PlantaDoAeroporto, PrediosDoAeroporto; os tipos TERMINAL, HANGAR, TORRE_DE_CONTROLE e TANQUES do Predio, a peça QUEIMADO da Peca e os casos deles no Arquiteto e na Construcao; o PlantaDaRodovia sem posto no acesso), pacote estrada (AeroportosDoMundo, ChaoDoAeroporto; os dois passos novos do Estrada.place; o campo aeroportos do Rodovias e o acesso na lista de trechos, na planta da ruína e na lista de rodovias de cada cidade (Rodovias.rodoviasDaCidade: a planta da metrópole, a sinalização dela e o NaCalcada do mod dos carros); o construtor do Rodovias com os estilos direto (EstilosEm, o dos testes); as ruínas que caem no aeroporto não nascem), os blocos (BlocosDoAeroporto; bloco/PlacaDeConcreto, LuzDePista, Biruta; o client CamadasDoAeroporto), os veículos do pátio (desde o ajuste do M4A1: NoAeroporto, do mod Carros, e os métodos patio, chaoLivre e objetoNa da PlantaDoAeroporto; o teste NoAeroportoTest), os testes AeroportosTest, PlantaDoAeroportoTest, PrediosDoAeroportoTest e PreviaDoAeroportoTest, lab/gera_aeroporto.py, "o aeroporto" em lab/gera_texturas.py, e os comandos aeroporto ir e aeroporto contar (IrNoAeroporto) e os aeroportos no mapa do povoados (AeroportosNoMapa) do devilsden_dev; as juntas em toda parte de 07/10/2026 (PlantaDoAeroporto.pecas, firmeEmH, o jeito do Objeto e as lascas da Cerca; os canais C_COROA e C_LASCAS; os postes do ChaoDoAeroporto pelas peças; o osPostesDoAeroportoSaemComAsJuntasDosPostesDaRua do PlantaDoAeroportoTest); os aviões, a planta (M4A2e1, 08/10/2026: o acidente de avião, planejarAcidente, acidentes, o corredor, a marca, o chão aplainado fora da cerca, o rombo, as luzes do caminho, o chão dos destroços chaoDoDestroco e firmeParaDestroco, a aviação geral, paradaDoNariz; desde o M4A2e2, a duna por cima, cobertaPelaDuna; o bloco chao_queimado; os canais 1358 a 1365; o sulco e o chão queimado do ChaoDoAeroporto; o acidente e a aviação geral no IrNoAeroporto; o teste AcidenteDoAeroportoTest); desde 09/10/2026, as pistas de terra do M4A2g (pacote povoado: Pistas, o sítio, nível 1,5; pacote cidade: PlantaDaPista; pacote estrada: PistasDoMundo, ChaoDaPista e o passo dele no Estrada.place, o campo pistas do Rodovias e o hangarzinho no Rodovias.plantasPerto; os testes PistasTest e PlantaDaPistaTest; o IrNaPista do devilsden_dev: pista ir, com as cenas amarrado, nariz_no_chao, capotado e vazia da integração, e pista contar), as quedas de avião fora dos aeroportos do M4A2f (pacote estrada: QuedasDoMundo, ChaoDaQueda e o passo dele no Estrada.place, o campo quedas do Rodovias; o QuedasDoMundoTest; o IrNaQueda do devilsden_dev: as cenas das quedas no aviao ir, com a queimada da integração, e as quedas no aviao contar) e a integração das duas (09/10/2026: a queda lê o Pistas.sitio e foge da pista de terra, QuedasDoMundo.PISTA_H1, PISTA_H2 e pertoDaPista; o motivo "pista"; o teste aQuedaFogeDasPistasDeTerra; o roteiro m4a2-fg); e a regra dos assentos das quedas (09/10/2026: a medida do jogo; a decoração parte 3 (a frente 1R, 18/10/2026): a esteira de restituição (a peça ESTEIRA_DE_RESTITUICAO, o bloco no BlocosDaRua), a fileira do check-in e os números pintados (o parte3 do PrediosDoAeroporto no fim do projetar, as marcas e os números do Volume, a Construcao), os contratos fileiraDoCheckIn e aneisDaRestituicao, a prova no PrediosDoAeroportoTest; desde 30/10/2026 (a decoração parte 3, a frente 2C, no mod Carros), o atendimento de solo do pátio (AtendimentoDeSolo: o gerador, o rebocador, a esteira, a barra, a cena) e o motor no berço dos hangares e as malas novas dos destroços (Destrocos2C); desde 10/11/2026 (a decoração parte 3, a frente 4A, na decoração), o aeroporto por dentro: o corte das alas de cima do terminal (a imigração, o free shop, a revistaria), a passarela, a máquina de embalar, o guarda-volumes, o medidor, as caixas despachadas, a mochila, o macaco e a plataforma do hangar, o console da torre (Aeroporto4A)
desmentiu a regra do estudo; QuedasDoMundo.Regra, Assento, Sorteada, sorteadasNaCaixa, segmentoDoAssento, medirComAssento e
degrauComOsVizinhos, os motivos chao_assento, chao_volta, chao_degrau e chao_variacao; o chão de relevo no QuedasDoMundoTest, com o
oChaoDasQuedasEDoJogo, o aRegraDosAssentosAchaLugarParaTodoPorte, o asSorteadasDaCaixaEOCusto e o oDegrauDoCaminhoEConferidoNosQuatroLados;
o aviao quedas e a cena jato do IrNaQueda); a revisão da regra dos assentos (09/10/2026: QuedasDoMundo.CELULA_DO_GERADOR, Superficie,
celulas, cantosEmOrdem, corteNasCelulas, lateralNoCone, o TETO_DA_VOLTA e o CONE; o oCorteDeCadaColunaTemTeto e o RelevoDeMentira.nasCelulas;
a cena jato_ermo e a câmera do IrNaQueda; o roteiro m4a2-fg); e o teto do campo das quedas (09/10/2026, a segunda medida do jogo:
QuedasDoMundo.TETO_DO_CAMPO, Cru, ChaoCru, Superficie.campo, Regra.ASSENTOS_SEM_TETO, CorteDoChao, pedaco e o corteNasCelulas por pedaço;
o ChaoDaQueda; o RelevoDeMentira.serrilhado; o oCampoDeitaNoChaoDeVerdadeNaCrista e o oTetoDoCampoEOCusto; o corte por pedaço do IrNaQueda);
e o contorno irregular do assento das quedas (09/10/2026, as fotos do jogo no teste_m4u: QuedasDoMundo.Contorno, contorno, soma, naFaixa,
C_ASSENTO, IRREGULAR_DO_ASSENTO, IRREGULAR_DA_VOLTA, ALONGADO_ATRAS, Regra.ASSENTOS_REDONDOS; Assento.alem, voltaEm,
raioDaBeira, faixas e centro; o celulas e o pedaco pelo contorno; o oAssentoNaoERedondoNemAVoltaFazAneis; a beira e a volta no IrNaQueda;
desde a revisão do mesmo dia, os harmônicos de 2 a 6 sem o peso dividido por k, o ruído ao quadrado, o lobo de lado e o alongado do
nariz: PRIMEIRO_HARMONICO, HARMONICO_MAIOR, EXPOENTE_DO_ASSENTO, LOBO_DO_ASSENTO, SORTEIOS_DO_CONTORNO, harmonico, fase e faixa; no teste, a
distância à forma regular mais perto, desvioDaFormaRegular, curvasDoAssento, nelderMead, DESVIO_MINIMO, DESVIO_DOS_DEGRAUS e
contornoDeAntes; desde a segunda revisão do mesmo dia, o perfil da volta: Assento.mistura, Contorno.perfil, viesEm e o fatorDaVolta
com o maisIngreme, ruidoDaVolta, valorDoNo, VIES_DA_VOLTA, RUIDO_DA_VOLTA, PASSO_DO_RUIDO e a tabela INGREME; o alvoLiso pela mistura; no
teste, paralelismo, subida, semPerfil e PARALELISMO_MINIMO); e a caixa do roteiro pela semente do jogo (10/10/2026: o
aCaixaDoRoteiroPelaSementeDoJogo, salDoJogo e normalNoise do QuedasDoMundoTest; no mod Terra, Vulcoes.Ruido e Vulcoes.salDoRuido)
---
# Os aeroportos (mod Ruínas, M4A1d)

## O que é

Os aeroportos do capítulo 1, sem aviões (os aviões são o M4A2). O pedido do dono, de 06/10/2026 ([[transportes-m4a1]], o
texto fiel em [[../design/01-capitulo-1-ambientacao]], "O M4A1"): "Aeroportos: só nas maiores megalópoles, uma taxa baixa,
cerca de 20% (uma em cada cinco cidades)", porque "nem toda cidade tem aeroporto"; o M4A2 revê a taxa. E, para o M4A1
inteiro, "todas as estruturas devem apresentar efeitos de decadência e destruição".

O desenho é o do estudo de 06/10/2026 (o aeroporto.md do M4A1, no scratchpad da sessão; a crítica em
`docs/design/estudos/m4a1/critica.md`, itens 2.6, 3.2, 3.3 e 3.8), com o contrato técnico do plano
(`docs/design/estudos/m4a1/plano-m4a1a.md`, §3: o sal próprio, a faixa de canais 1300-1399, a ordem de leitura sem volta, a
altura do nó presa só na planta que o dono, nada de computeIfAbsent recursivo). **Quase tudo é proposta do agente** (o dono aprovou o corte em
raio 492, as duas classes e os números pintados em 07/10/2026, [[metro-e-aeroportos-aprovados]]), com os
números medidos abaixo; as decisões que o estudo deixou para o dono estão em "O que esta rodada decidiu".

**O que existe hoje (07/10/2026): o aeroporto inteiro, construído no chunk, visto no jogo** (as fotos em
`docs/design/fotos/m4a1d/`, mundo teste_m4i). A conta (o sítio, a planta,
o estrago) tem os testes; o mundo (o chão, a mobília, os prédios) é do `Estrada.place`. As fotos são da rodada de
integração (`/dd aeroporto ir` e `/dd aeroporto contar`, [[05-ferramentas-de-teste]]).

Num aeroporto:
- a **pista** de concreto em placas (60%) ou de asfalto do bioma, com o acostamento, as pinturas brancas (a borda, o
  "piano" da cabeceira, os dois dígitos do rumo, o eixo tracejado, o ponto de mira) e as áreas de parada com os chevrons
  amarelos;
- a **taxiway** paralela (inteira ou só na frente do pátio), as saídas com a marca de espera, o **pátio** com as posições
  numeradas, a linha de entrada e a barra de parada, e os pátios dos hangares;
- o **terminal** (o saguão, a fachada de vidro, a marquise, as pontes de embarque, partes queimadas), a **torre de
  controle**, os **hangares** (de teto em arco ou plano; os hangarzinhos no regional), a **carga**, os **bombeiros**, os
  **tanques** de combustível e os **estacionamentos** (com os carros da Vagas);
- as **ruas** de dentro (a entrada, o meio-fio, a rua de serviço) e o **acesso**, a rodovia da porta da cerca até a
  primeira rua da cidade;
- a **cerca** de alambrado com os rombos, os **mastros** de luz do pátio, as **luzes** de borda, as **birutas**, as luzes
  de **aproximação** e os **tambores** do pátio;
- os **veículos do pátio** (desde o ajuste do M4A1, 07/10/2026, no mod Carros, em escala real): o caminhão da **escada de
  embarque**, o **trator de bagagem** e as **carretas de bagagem** em fila (a seção "Os veículos do pátio");
- o **estrago**: a fileira de crateras do bombardeio na pista, as crateras avulsas e a grande, o pavimento rachado, a tinta
  apagada, os buracos, as dunas de areia atravessando a pista, o hangar desabado, a torre partida, a cabine estourada, o
  terminal bombardeado e queimado, as pontes de embarque caídas;
- desde o M4A2e1 (08/10/2026), o lugar do **acidente de avião** (em 30% dos regionais e 40% dos internacionais: o sulco na terra,
  o risco e a fuligem na pista, o chão queimado, o rombo na cerca, as luzes do caminho quebradas ou caídas, o corredor aplainado
  além da cerca) e os lugares da **aviação geral** na frente dos hangarzinhos; os aviões em si são da parte e2, no mod Carros
  ([[13-os-avioes]]).

Fora dos aeroportos, desde 09/10/2026: as **pistas de terra** perto das cidades sem aeroporto (o M4A2g, a seção "As pistas de terra")
e as **quedas de avião** na linha da pista e no ermo (o M4A2f, a seção "As quedas de avião fora do aeroporto"); desde a integração das
duas (09/10/2026), a queda foge da pista de terra.

## A porta: a pergunta e onde está a resposta

| se a pergunta é… | vá para |
|---|---|
| que metrópole tem aeroporto? de que classe? | `Aeroportos.tem(...)` e `Aeroportos.classe(...)`; a seção "Quem tem" |
| onde fica o aeroporto? por que ali? | `Aeroportos` (o sítio); a seção "O sítio" |
| as medidas da pista, da taxiway, do pátio, do terminal | `Aeroportos.Medidas` |
| o que vai no topo de cada coluna? (a pista, a pintura, o número, o estrago) | a `superficie(...)` da PlantaDoAeroporto |
| onde ficam os prédios, as ruas, as crateras, a mobília? | `PlantaDoAeroporto` |
| onde foi o acidente de avião? o que ele fez no chão? onde fica a aviação geral? | a seção "O acidente de avião e a aviação geral" (M4A2e1) |
| que cidade sem aeroporto tem pista de terra? onde ela fica, como é o chão, a mobília e o hangarzinho? | a seção "As pistas de terra" (M4A2g: `Pistas`, `PlantaDaPista`, `ChaoDaPista`; os teco-tecos em [[13-os-avioes]]) |
| onde caiu um avião fora do aeroporto (na linha da pista, no ermo)? longe de quê? o que a queda faz no chão? | a seção "As quedas de avião fora do aeroporto" (M4A2f: `QuedasDoMundo`, `ChaoDaQueda`; os destroços em [[13-os-avioes]]) |
| a queda pode cair numa pista de terra? | não, desde a integração (09/10/2026): a queda lê o sítio da pista e fica a 64 (H1) ou 200 (H2) dela; "As quedas de avião fora do aeroporto", "Longe de quê" |
| a queda pede o chão plano? por que um jato ficou sem lugar? quantas de cada porte acham lugar? | desde 09/10/2026, só o ASSENTO do destroço principal é plano (a regra dos assentos: "As quedas de avião fora do aeroporto", "O chão"); no jogo, o `/dd aviao quedas` (as sorteadas por porte e por tipo, com os motivos); na conta, o "Medido" dela |
| quanto a queda corta ou aterra o chão? por que não sai uma vala do lado do avião? | o assento até 4, a volta até 6 e, desde a segunda medida do jogo (09/10/2026), o campo até 3 em cada coluna (o teto do campo, medido sob demanda pelos cantos das células): "As quedas de avião fora do aeroporto", "O chão" e "Medido no jogo"; no jogo, o `/dd aviao quedas ... corte` (cada pedaço contra o teto dele) |
| como são o terminal, o hangar, a torre, os tanques? | `PrediosDoAeroporto` |
| quem escreve no mundo, e em que ordem? | `ChaoDoAeroporto` (o chão e a mobília) e a `Construcao` (os prédios), no `Estrada.place` |
| quem guarda as plantas, e o que o resto pergunta por retângulo? | `AeroportosDoMundo` (o campo aeroportos do `Rodovias`) |
| os blocos, as texturas, os JSON | `BlocosDoAeroporto`, "o aeroporto" do `lab/gera_texturas.py` e o `lab/gera_aeroporto.py` |
| como fotografar e contar? | `/dd aeroporto ir` e `/dd aeroporto contar` ([[05-ferramentas-de-teste]]); o mapa do `/dd povoados`; as pistas de terra, `/dd pista ir` e `/dd pista contar`; as quedas, as cenas delas no `/dd aviao ir`, o `/dd aviao contar` e, desde 09/10/2026, o `/dd aviao quedas` (as sorteadas de uma caixa grande por porte e por tipo, sem visitar; o roteiro das duas juntas, `mods/dev/roteiros/m4a2-fg.txt`) |

## Como funciona

### Quem tem (Aeroportos)
- **A metrópole de raio 492 ou mais** (`RAIO_MINIMO`), só pela ficha dela: local e determinístico. O raio é sorteado de 380
  a 520, então a conta dá (520,5 − 492)/140 = 20,4% das metrópoles, as maiores primeiro. Uma constante só, porque o M4A2
  revê a taxa (506 dá 10,4%; 499, 15,4%; 485, 25,4%).
- **A classe:** REGIONAL de 492 a 505 e INTERNACIONAL de 506 a 520 (`RAIO_INTERNACIONAL`), ~metade cada.
- **Desde a J2 (26/11/2026: os povoados 30% maiores na área, [[08-cidades-e-estradas]]),** o `tem` e a `classe` leem o raio SORTEADO
  (`Povoado.raioSorteado`, o de antes da escala), e os ~20% e a metade internacional ficam os aprovados. O sítio fica a raio + folga do
  DISCO, o maior (433 a 593 no jogo): a cerca sai mais longe do centro, e a franja tem menos lugar (o `SitiosNoMundoEscaladoTest`).

### O sítio (Aeroportos.sitio)
- **Os candidatos, em ordem fixa:** a folga da borda da cidade até a cerca (160, 240, 320, 400, 480 ou 560: a preferida
  sorteada, depois as vizinhas dela), os 16 rumos de 22,5° a partir de um giro sorteado, e a orientação da pista: de
  lado para a cidade (leste-oeste se a cidade fica ao norte ou ao sul do aeroporto); nos rumos diagonais, as duas, na
  ordem sorteada. O centro é empurrado da cidade até o ponto da cerca mais perto dela ficar a raio + folga (busca binária
  de 40 passos), arredondado para o inteiro.
- **As coordenadas da planta:** u ao longo da pista, v de través, positivo para a cidade; com a pista em X, x = cx + u e
  z = cz + sv·v; em Z, z = cz + u e x = cx + sv·v (Sitio.x, Sitio.u e Sitio.noMundo).
- **O terminal** fica onde o centro da cidade se projeta na pista, deslocado até 25% de meiaU (sorteado) e longe das
  pontas; a **porta** da cerca, na frente dela, a um quarto do pátio para um lado ou para o outro.
- **Os testes** (vale o primeiro candidato que passa em todos):

  | teste | regra |
  |---|---|
  | vulcão | a cerca a 640 ou mais do centro de cada vulcão (a região vai até 577) |
  | povoado | a cerca a raio + 148 ou mais do centro de cada outra metrópole e de cada vila (100 de folga e a mistura) |
  | Voronoi | cada canto da cerca + 48 fica 200 mais perto da própria metrópole que de qualquer outra: dois aeroportos nunca dependem um do outro, e o acesso fica do lado certo |
  | rodovia | nenhum ponto de rodovia da rede a menos de 112 da cerca (a mistura, o talude da rodovia e o posto), pela caixa |
  | trilho | nenhum ponto de trilho (as linhas, os pátios com o tronco, os ramais) a menos de 80 + a meia largura dele |
  | acesso | fora do proibido (o vulcão), a raio + 64 ou mais de cada vila, a 16 ou mais da cerca depois dos primeiros 64 blocos, sem cruzar trilho nem passar a menos de 30 dele, e, fora do círculo da cidade (raio + 8), sem cruzar rodovia da rede nem passar a menos de 64 dela; na borda do círculo, a 20° ou mais de cada rodovia que chega na cidade (o encontro não prende a mesma rua) |

- Se nenhum candidato passa, o internacional tenta as medidas do regional; depois, a metrópole fica sem aeroporto (nos
  mundos medidos, nunca aconteceu).
- **A ordem de leitura** (plano §3.4, crítica 2.6): `Povoados` → `Ferrovias` (o nível 1: as linhas, os pátios e os ramais)
  → o sítio → as plantas. O sítio lê os povoados, as rodovias da rede (`Povoados.trechosPerto`) e os trilhos
  (`Ferrovias.trilhosPerto`) e, desde a integração do M4A1b (07/10/2026), as reservas do terminal de carga e das estações
  (`Ferrovias.reservasPerto`: a cerca fica a `LONGE_DA_RESERVA` = MISTURA + 16 delas, o acesso a 30, e as luzes de
  aproximação a 16; o `asFolgasNuncaSaoVioladas` e o `oAcessoSaiLimpoDaCidade` conferem, com 11 reservas a até 600 de
  uma cerca nos mundos de teste); a ferrovia não sabe do aeroporto, e por isso o acesso nunca cruza um trilho (o teste). O
  metrô (M4A1c, em paralelo) é subterrâneo e fica dentro da cidade: a cerca fica a raio + 160 ou mais; se um dia o metrô
  tiver superfície fora da cidade, ela entra no sítio antes do aeroporto (o gancho da integração).
- **O guardado:** um LRU de 256 sítios (guardando o "sem lugar"), "get, calcular fora, putIfAbsent". O sítio é só
  geometria: não mede o chão (o `/dd povoados` o desenha sem gerar nada).

### As medidas (Aeroportos.Medidas)
| peça | REGIONAL | INTERNACIONAL |
|---|---|---|
| a pista (o comprimento sorteado de 32 em 32) × a largura | 576 a 704 × 31 | 832 a 992 × 45 |
| o acostamento / a área de parada (chevrons) / a terra até a cerca, em cada ponta | 4 / 32 / 32 | 6 / 48 / 48 |
| a cerca (u × v) | 704 a 832 × 304 (v de −59 a 244) | 1.024 a 1.184 × 407 (v de −76 a 330) |
| a taxiway: o eixo / a largura / o acostamento | v = 72 / 15 / 3 | v = 104 / 21 / 4 |
| as posições de avião × a largura de cada uma | 3 a 5 × 36 | 5 a 8 × 48 |
| o terminal (o corpo, de v a v) / a rua do meio-fio / os estacionamentos | 154 a 182 / 188 / 194 a 234 | 222 a 258 / 264 / 270 a 318 |
| as luzes de aproximação, além da ponta | até 150 | até 300 |

O comprimento fica perto de 1:3 da vida real; a largura é a real, para caber o avião 1:1 do M4A2.

### O chão (PlantaDoAeroporto.alvo, ChaoDoAeroporto.aplainar)
- **H** é a mediana do chão cru (o do gerador, `Greide.chaoEm`) numa grade de 64 dentro da cerca: de 60 a 133 medidas, uma
  vez por aeroporto. É o y do topo do pavimento em toda a cerca: o chão num nível só.
- **Fora da cerca,** o chão volta ao natural em 48 blocos (`Aeroportos.MISTURA`, smoothstep, como o chão aplainado da
  metrópole); depois, o natural.
- **Por coluna** (o passo novo logo depois da Terraplenagem, antes das ruas e do acesso, só nas colunas do chunk): o chão
  real (`Estrada.chao`, que vê as crateras e as ravinas do gerador), o aterro do bioma até o alvo, o corte com o
  "derrubar" das árvores (`Estrada.limparAcima`), e o topo: fora da cerca, o bloco que já era o do chão; dentro, a
  superfície da planta, com a sub-base de cascalho debaixo do pavimento (aparece na parede da cratera).

### A superfície (PlantaDoAeroporto.superficie)
Vale a primeira faixa que contém a coluna: a pista, o acostamento, a área de parada, as saídas, o alargamento de manobra
(sem a taxiway inteira), a taxiway, o pátio do terminal, os pátios dos prédios, o acostamento da taxiway; o resto é
**terra** (o chão do bioma, com arbusto morto em 1,5% no bioma de terra).

| pintura | onde (a = a distância até a cabeceira mais perto) | bloco |
|---|---|---|
| a borda | \|v\| = meia | `pintura_branca` |
| o piano | a de 6 a 36; \|v\| de 2 a meia − 3, faixas de 2 com vão de 1: 4 + 4 na pista de 31, 6 + 6 na de 45 | branca |
| o número | a de 48 a 56 (internacional: 48 a 61, e cada dígito com 8 de largura), a fonte 5 × 9, o pé do dígito para o lado da cabeceira, a primeira cifra à esquerda de quem pousa | branca |
| o eixo | v = 0, a ≥ 69, traço de 30 e vão de 20 | branca |
| o ponto de mira | a de 150 a 180, \|v\| de 4 a 7 (internacional: 6 a 10) | branca |
| os chevrons | na área de parada, onde (b − \|v\|) mod 15 < 2: o V aponta para a pista | `pintura_amarela` no asfalto |
| o eixo da taxiway e das saídas | a faixa fina amarela ao longo dela | `faixa_amarela` (no concreto) ou `asfalto_com_faixa` |
| a marca de espera | na saída, a meia + acostamento + 12 do eixo da pista: tracejadas em vH e vH + 2, contínuas em vH + 4 e vH + 6 (as contínuas do lado de quem espera) | amarela |
| o pátio | a linha de rolagem ao longo de u, a linha de entrada de cada posição ao longo de v, a barra de parada (7 de largura) e o número da posição (3 × 5, à esquerda de quem entra); a faixa de serviço: duas linhas brancas tracejadas junto do terminal | amarela e branca |

- **A numeração:** quem pousa para +u na ponta −u: com a pista em X, rumo 09 (leste); em Z, 18 (sul); mais a declinação
  (−1, 0 ou +1: 25/50/25%), de 1 a 36. A outra ponta difere 18. O lado esquerdo do piloto que anda para +u é o sinal −sv
  (pista em X) ou +sv (em Z) do v; na outra ponta, o contrário. O teste relê os dígitos pelo lado do piloto, no mundo.
- **As juntas:** a placa de concreto tem a junta (a linha de selante) a cada 5 blocos nos dois sentidos da pista,
  traduzida para os eixos do mundo (a junta X é a linha ao longo de X, na borda norte do bloco; a Z, na borda oeste).
- **O estrago por coluna** (os ruídos de coluna, o dado nas coordenadas, nos canais 1340 a 1347, com os da cratera): o rachado (0,08 + 0,22 ×
  (1 − estado)), a tinta apagada (0,15 + 0,2 × (1 − estado): volta o pavimento), os buracos (~2%, o buraco do bioma); e
  **as dunas**: por faixa de 64 blocos ao longo da pista, 50% no deserto e 20% nos outros biomas, com a cobertura de 0,2 a
  0,8 no meio da faixa (o chão do bioma por cima do pavimento e o monte onde ela é grossa): a duna atravessa a pista, o
  efeito da "areia que engoliu" que o dono aprovou no M4a.
- **O material:** a pista de placas em 60% (o resto de asfalto do bioma); a taxiway do mesmo material em 70%; o pátio
  sempre de placas; o acostamento e a área de parada, sempre de asfalto.

### Os prédios (PlantaDoAeroporto, PrediosDoAeroporto, a Construcao de sempre)
- **O piso é H** (o pavimento), em todos: o chão já está em H, a Construcao não aterra nada, e debaixo das células vazias
  do desenho (a faixa das pontes de embarque sobre o pátio) o pavimento fica intacto, com as pinturas.
- **A disposição:** o terminal no meio do pátio (do lado da cidade), os dois estacionamentos dos lados da entrada, de
  frente para o meio-fio; nas duas alas (dos lados do pátio, até a cerca), em ordem a partir do terminal: a torre (no
  fundo da ala), os hangares, a carga e os bombeiros de frente para a taxiway, com o pátio de cada um até ela; os
  hangarzinhos (no regional, 40%) e os tanques (no fundo da ala, junto da rua de serviço). As alas: as duas, alternando
  (50%), ou só a maior.

| prédio | o que tem | quantos (proposta do agente, do estudo) |
|---|---|---|
| TERMINAL | o corpo comprido de 2 andares (o internacional, o saguão de 3 e as alas de 2), o saguão de pé-direito duplo no meio, a fachada do pátio toda de vidro (fumê ou sujo) entre pilares a cada 6, a frente com as portas e a marquise sobre pilares, os balcões e a esteira de bagagem, a escada até a laje, o ar-condicionado em cima; as pontes de embarque (o corredor de chapa e vidro no nível do andar de cima, com os dois pilares perto da ponta: inteira 50%, caída 30%, arrancada 20%); as partes queimadas (35% + 40% × (1 − estado) dos terminais, 1 ou 2 manchas) | 1; pontes no internacional sempre (de 1 a 4) e no regional em 40% (1) |
| TORRE_DE_CONTROLE | a base de 1 andar, o fuste de 6 × 6 com as janelinhas e a escada (em zigue-zague) até a cabine, a cabine de 10 × 10 toda de vidro com os consoles, a laje com o beiral e a antena; a cabine estourada (30%: o vidro quebrado ou sumido, o teto furado, queimada) | no internacional sempre (lote de 16, a cabine a 24 a 36); no regional, 75% (lote de 14, a cabine a 16 a 24) |
| HANGAR | a estrutura de aço (as colunas a cada 6), a parede baixa e a chapa, o teto em arco (60%: a meia elipse de chapa com as costelas) ou plano (com as treliças), o portão de aço em toda a frente (fechado, entreaberto ou caído; no arco, sobe pela empena), a porta pequena do fundo, a oficina num canto (de 2 andares onde a parede deixa), os tambores e os pneus | regional: 1 ou 2 de 40 × 32; internacional: 2 a 4 de 48 a 64 × 40 a 48; os hangarzinhos de 12 × 12 |
| GALPAO (a carga) | o galpão dos estabelecimentos, de 48 × 32 | internacional 70%, regional 20% |
| BOMBEIROS | o dos estabelecimentos, de frente para a taxiway | 80% |
| TANQUES | 1 a 3 cilindros de chapa (raio 4 ou 5, quantos cabem no lote de 28 a 44 × 14) dentro do dique baixo, os canos, a escada de marinheiro, os tambores; o aberto perdeu o teto | 60% |
| ESTACIONAMENTO | o dos estabelecimentos (as vagas, a cerca, a guarita): os carros entram sozinhos pela Vagas | 1 ou 2 |

- **O estado:** o do aeroporto, de 0,2 a 0,7; cada prédio ± 0,3. O hangar, a torre e os tanques têm 1 andar na ficha (o
  Arquiteto não corta o alto deles; perdem pedaços do teto e da chapa, mais quanto pior o estado), e o estrago próprio de
  cada um é o do desenho e o das explosões da planta.
- **As explosões da planta** (`explosoes()`, o Arquiteto faz o resto, e o desabar derruba o que ficou solto): o terminal
  bombardeado (1 a 3 de raio 6 a 12), o hangar desabado (30% dos hangares grandes: no meio do teto, de raio 0,6 × o vão), a
  torre partida (12%: no fuste, de 40 a 70% da altura até a cabine mais baixa, de raio 4: o topo cai e vira entulho). A
  Construcao espalha o entulho em volta de cada uma, no chão firme de fora dos lotes.
- **O loot** (provisório, como o resto: [[loot-overhaul-futuro]]): o terminal como o shopping (4 a 12), o hangar como o
  galpão (2 a 6, com barris), a torre como o escritório (1 a 3); os tanques, nada. A peça nova `QUEIMADO` é o
  `concreto_queimado`.

### A esteira de restituição, a fileira do check-in e os números (a decoração parte 3, a frente 1R, 18/10/2026)
O pedido do dono na decoração parte 3 (a `esteira_de_restituicao`, AE 3: "o carrossel de bagagem de verdade"; os números pintados, a
resposta 1: o portão da sala de embarque e a ilha de cada esteira). ⚑ O resto é proposta do agente.

- **No fim do projetar** (o Arquiteto chama o `parte3()` do PrediosDoAeroporto só no TERMINAL, depois de todo o sorteio do prédio: nada
  antes muda, só estas células): a BASE da fileira do check-in vira ar (os balcões são da decoração, a 1D, pelo contrato), a CHAPA do anel
  da restituição vira a ESTEIRA (a peça nova no fim da Peca, com o rumo para onde ela corre, no sentido do relógio visto de cima), e entram
  os números pintados.
- **As marcas do desenho** (o Volume guarda as marcas sem mudar nenhuma célula, e elas giram com o prédio): a fileira do check-in, o anel,
  o centro dele e o portão de cada ponte. Os contratos da decoração saem delas: o `fileiraDoCheckIn()` ({x, z, o rumo do lado do
  passageiro}, no quadro do Volume) e o `aneisDaRestituicao()` ({x0, z0, x1, z1}); a decoração confere a célula no Volume pronto (a
  fileira do fogo ficou de concreto queimado). A classe ficou pública: a decoração está noutro mod.
- **A esteira no mundo** (a Construcao): a CURVA onde os vizinhos do anel fazem a quina, a reta no rumo dela; o estado pela posição e
  pela semente do prédio: inteira 70%, uma placa levantada 12%, o vão com a corrente e os roletes 10%, a mala esquecida em cima 8%. O
  bloco: a saia de inox, as placas de aço sobrepostas (a reta e a curva de raio de 8 px), meio bloco de alto.
- **Os números** (o `numero_na_parede`, a placa fina de tinta): no centro do anel, o poste da ilha (a chapa de 2 de alto, onde o lugar
  está vazio e o anel ficou com 12 placas ou mais) com o número da esteira (de 1 a 6, amarelo) nos dois lados compridos; e o número de
  cada portão de ponte (de 1 a 4, branco), por dentro, na parede do fundo, em cima da porta, só onde a parede de trás ficou de pé.
  Inteiro 60%, desbotado 30%, meio apagado 10%.
- **A prova do limite** (o PrediosDoAeroportoTest): na regra de antes (`RegraDaParte3.naRegraDeAntes`), o desenho pronto de 40 terminais
  sorteados é o de hoje, célula a célula, menos a fileira, o anel e o poste da ilha. O terminal fica fora da metrópole: o hash dos 300
  desenhos não o vê.
- **O /dd:** `/dd cidade ir esteira INDICE VISTA DIST ALT` (a até 24.000 blocos, pelos aeroportos da caixa: o conserto da onda 1, 25/10/2026;
  antes ia pelas metrópoles do `Rodovias.metropolesPerto`, que só vê as 9 células do meio da caixa, e a rodada de 18/10/2026 não achou
  nenhuma: [[05-ferramentas-de-teste]], "O conserto da onda 1"). A esteira nasce em todo terminal (1 anel em cada um dos 14 a até 32.000 da
  metrópole das rodadas, na semente 20261003).
- **O saguão sem teto (achado em 25/10/2026; mobiliado desde 31/10/2026, a frente 2A, a resposta do dono: "Sim, mobilia o saguão a céu
  aberto na onda 2"):** o saguão de 3 andares do internacional perde o teto em boa parte dos terminais (o alto cortado pelo estrago de
  sempre do Arquiteto; 5 dos 8 internacionais a até 32.000 da metrópole das rodadas) e fica a céu aberto. Até a 2A a decoração não o
  mobiliava (o cômodo pedia teto) e o check-in não aparecia; desde ela, o `Comodos.aCeuAberto` faz dele um cômodo (as células do térreo
  sem teto ligadas à fileira do check-in), mobiliado como o saguão de sempre, com os móveis gastos pelo tempo e nada pendurado
  ([[14-a-decoracao]], "A parte 3, a frente 2A"). O desenho do terminal não mudou (a Construcao é a mesma).
- **O aeroporto por dentro da 2A** (a decoração, 31/10/2026; o desenho do terminal não muda): a esteira de bagagem atrás do check-in, a
  serpentina, os carrinhos, os monitores e as placas pendurados no telhado do saguão, o painel de palhetas, a revista com o raio-x e o
  pórtico, o balcão do portão ao lado da porta de cada ponte (a marca PORTAO da 1R) e a fila do último voo ([[14-a-decoracao]]). ⚑ Desde
  05/11/2026 (as respostas do dono: nada flutuando), o painel suspenso e a placa ficam ENCOSTADOS no telhado pelo perfil de fixação (antes,
  pendurados por cabos de 0,3 e 0,4 px que somem de longe), a placa pendurada presa por uma ponta e o monitor torto por um cabo de 1 px
  ([[14-a-decoracao]], "A BASE 1"; o `PenduradosPresosTest`).

### As ruas e o acesso
- **As ruas de dentro** são RUAs entre nós CRUZAMENTO com a altura presa em H (`Greide.fixarAltura`), como as da vila: a
  entrada (da porta G até o meio-fio), o meio-fio do terminal e a rua de serviço pelas alas, até perto das pontas da cerca.
  A Estrada as constrói (o asfalto, a calçada, os postes a cada 20); a Frota põe os carros (a rua sem cidade: os da vila).
- **O acesso** é uma rodovia (`Via.RODOVIA`) da porta até o centro da metrópole: a curva suave de semente própria
  (`Povoados.curva(...)`, com 2% de arco e 1% de "S"; a rede usa 6% e 3%). Termina na primeira rua da cidade, como as
  rodovias ([[../aprendizados/a-ligacao-termina-na-primeira-rua]]): entra **por último** na lista de rodovias da planta da
  metrópole, que acha o encontro e prende as duas esquinas da rua na altura do acesso ali.
- **A altura da porta** (crítica 3.2): o nó da porta (o mesmo das ruas de dentro) fica preso em H pela planta do aeroporto
  **antes** de o trecho sair dela; o acesso só sai da planta (o `acesso()` do Sitio é público, mas só a planta o chama), e
  por isso ninguém pede o perfil dele antes. O greide prende a ponta da porta em H e a outra na altura da metrópole.
- **Sem recursão** (crítica 3.3): a planta da metrópole (um computeIfAbsent) pede o acesso ao `AeroportosDoMundo`, que guarda
  as plantas num mapa próprio ("get, calcular fora, putIfAbsent"); a planta do aeroporto nunca pede uma planta de
  metrópole.
- **O que o acesso ganha de graça:** os carros (a cada 150, os engarrafamentos), os postes a cada 36, o estrago da rodovia
  (o destruído, o coberto, os buracos), o aterro, o corte e a ponte; a placa de atenção na entrada da cidade e a PARE no
  fim (a sinalização da metrópole). **Sem posto:** o `PlantaDaRodovia` não põe posto em trecho com ponta CRUZAMENTO.
- **Na lista de trechos:** o `Rodovias` soma os acessos perto de cada região de 256 (com o alcance da Estrada) e, no
  `trechosPerto(...)`, as ruas de dentro dos aeroportos perto.
- **Na lista de rodovias da cidade** (`Rodovias.rodoviasDaCidade(...)`: as da rede até raio + 32 do centro e, na metrópole
  com aeroporto, o acesso por último): a mesma lista para a planta da metrópole, a sinalização dela e as duas rodas da
  calçada (o `NaCalcada` dos carros; a moto e o batido no poste ficam a 20 e a 8 blocos do acesso, como de qualquer
  rodovia). ⛑ 07/10/2026, a revisão: o `NaCalcada` montava a lista dele sem o acesso, e onde o acesso encontra a primeira
  rua a moto ficava na altura da calçada, meio bloco acima do asfalto do acesso; as três listas agora saem do mesmo método.

### A cerca e a mobília (PlantaDoAeroporto, ChaoDoAeroporto.mobiliar)
- **A cerca** no contorno: o poste a cada 4 (2 ou 3 de painel, por aeroporto, mais 1) e o alambrado ligado ao longo dela;
  por trecho de 8, 10% só com os tocos e 15% sem painéis; 1 a 3 rombos de 12 a 30 blocos sem nada; a porta: sem cerca a
  menos de 7 do meio dela, com os dois postes do portão.
- **Os mastros de luz do pátio** (14 a 18 blocos, com a coroa das luminárias apagadas no alto): entre as posições, antes da
  faixa das pontes, e nas duas pontas do pátio a cada 24. Os estados do poste da Estrada: inteiro 35%, toco 25%, caído 20%
  (deitado no pátio, com a luminária caída na ponta quando cabe inteiro), sumido 20%. As peças, desde as juntas em toda parte
  (abaixo).
- **As luzes de borda** da pista, na beira do acostamento a cada 20 (25% sumidas, 30% quebradas; nenhuma na boca das
  saídas). **As birutas:** 1 ou 2, perto das cabeceiras, no lado de fora da pista, viradas para o "vento" (inteira 45%,
  rasgada 30%, sem o pano 15%, caída 10%).
- **As luzes de aproximação** em 0, 1 ou 2 cabeceiras (25/45/30%): os mastros no prolongamento do eixo a cada 30 (até 150 ou
  300 além da ponta) e a barra de 5 a 150; fora da cerca, no chão natural, o topo em max(chão + 3, H + 3); o mastro que cairia
  a menos de 16 de uma rodovia, de um trilho ou do acesso, ou numa vila ou metrópole (+16), não nasce. A quebrada (25%: o
  cano de 1 ou 2, sem a luz) tem o toco com as lascas no alto (o rumo do objeto, sorteado desde as juntas em toda parte).
- **Os tambores** no pátio, em metade das posições sorteadas (60%), perto do meio delas; 15% virados. Até o ajuste do M4A1
  (07/10/2026) também a carreta de bagagem e a escada de embarque eram blocos daqui (de 1 m: "ridiculamente pequena"); agora são
  veículos do mod Carros (a seção seguinte).
- Cada peça só nasce em cima de chão firme e no lugar livre, e só nas colunas do chunk. O passo da mobília vem depois das
  ruas, dos trilhos e dos postes, e antes dos prédios.
- **O caído** (o mastro de luz e o poste da biruta) deita o comprimento que a planta decidiu (`deitar()`, o campo `deitado`
  do `Objeto`): ela anda as colunas a partir do toco e para na primeira que não seria chão firme e livre em H pela conta
  (`deitavel(...)`: fora da cerca, na cerca, perto de rua ou de lote, a cratera com o miolo, a borda com a laje ou o pedaço
  arremessado, o buraco do asfalto, o monte da duna em qualquer bioma, outro objeto ou o caminho de outro caído). No
  mundo, a coluna que ainda assim não é firme só fica sem a peça. ⛑ 07/10/2026, a revisão: antes, o mundo decidia, e cada
  chunk parava na primeira falha que via; o vizinho não sabia, e a ponta com a luminária ficava solta, longe do toco (16 de
  210 mastros caídos, 7,6%, na medida da revisão em 131 aeroportos).

### As juntas dos postes (as juntas em toda parte, o pedido do dono de 07/10/2026; PlantaDoAeroporto.pecas)
O dono: "O bloco de poste horizontal não se liga ao vertical, assim como o bloco do semáforo não se conecta ao poste
horizontal... deveriam se unir de forma semelhante aos trilhos, o que é crucial" ([[08-cidades-e-estradas]], "As juntas do
poste" e "As juntas em toda parte"). O `ChaoDoAeroporto` escrevia o POSTE e a luminária direto: as luminárias do teto ficavam
soltas em volta do alto do mastro (10 px longe do cano; a do lado do chunk vizinho nem nascia), o caído era o POSTE deitado
na meia altura (6 px no ar) com a luminária do teto na ponta (11 px no ar), e o toco, a biruta e a luz de aproximação
quebradas acabavam cortados retos. Agora a planta dá as peças de cada poste (`PlantaDoAeroporto.pecas`, pura: as peças e a
regra dos postes da rua, `PostesDeLuz.Peca` e `JuntasDoPoste`), e o `ChaoDoAeroporto` as escreve com o `Estrada.estadoDaPeca`
(⚑ os números são proposta do agente):

| poste | as peças |
|---|---|
| o mastro inteiro | o cano e a COROA: no alto, a cruz (o cano com os dois tocos até as faces) no eixo do rumo do objeto, a ponta do braço dos dois lados e a luminária pendurada em cada ponta pelo pescoço (presa no braço); em 55% (`CHANCE_DUAS_BARRAS`), a segunda barra logo abaixo, no outro eixo (4 luminárias); cada luminária caiu em 25% (`CHANCE_LUMINARIA_CAIDA`): a abraçadeira fica vazia. O sorteio fica no `jeito` do `Objeto` (o canal C_COROA). Antes: 3 luminárias, uma sempre faltando |
| o mastro toco | o cano de 1 a 3 com o toco (as lascas para o rumo) no alto |
| o mastro caído e a biruta caída | o toco no pé (as lascas para o lado da queda), o pé partido encostado nele e o cano no chão, no comprimento que a planta decidiu (`deitar()`); na ponta do mastro deitado inteiro, a luminária caída no chão (a caixa tombada de lado, presa no chão) |
| a biruta de pé e a luz de aproximação inteira | o cano reto; a biruta (o pino) e a luz de pista sentam no alto dele |
| a luz de aproximação quebrada | o cano com o toco no alto |
| o poste da cerca no trecho só com os tocos | o toco com as lascas (o rumo sorteado no canal C_LASCAS, guardado na `Cerca`); o poste inteiro da cerca fica reto |

- **A coroa passa 1 bloco para cada lado:** o `objetosEm` estica o alcance do mastro inteiro em 1, e o chunk vizinho põe a
  parte dele (o braço e a luminária) sem ver o pé. Por isso o mastro inteiro só fica de pé onde a conta diz que o chão do pé é
  firme e livre em H (`firmeEmH`: dentro da cerca, fora da linha dela, sem a cratera, o buraco e o monte da duna em qualquer
  bioma; a mesma conta do `deitavel`, sem a rua e o lote), nos dois chunks; no chunk do pé, também o mundo (a coluna firme, e
  a coroa só se o cano chegou inteiro). Nos 14 aeroportos de teste, 2 de 38 mastros inteiros não nascem por isso (36 ficam de pé).
- **O teste** (`osPostesDoAeroportoSaemComAsJuntasDosPostesDaRua` do PlantaDoAeroportoTest): por aeroporto, numa grade só, a
  conferência das juntas (a `ConferenciaDasJuntas` dos testes, [[08-cidades-e-estradas]]) com o chão firme da conta;
  nenhuma peça em cima da de outro objeto; o chunk de cada peça vê o objeto; e a peça que cada estado pede (a cruz no alto do
  inteiro, o toco no partido e no pé do caído, a luminária caída só na ponta do deitado inteiro). Os números, em "Medido".
- **As fotos:** `/dd aeroporto ir` com mastro, mastro_inteiro, mastro_toco, mastro_caido, biruta_caida, aproximacao_quebrada e
  cerca_toco; a vitrine `/dd postes 16` a `22` ([[05-ferramentas-de-teste]]); sem o jogo, `python lab/previa_blocos.py
  aeroporto`.

### As crateras (PlantaDoAeroporto)
| tipo | chance | como é |
|---|---|---|
| a fileira do bombardeio | 70% dos aeroportos | 3 a 8 crateras numa reta a 20-70° do eixo, o meio a \|u\| < Lp/3, a cada 18 a 30 blocos; raio de 3,5 a 7, fundura de 2 a 4 |
| as avulsas | sempre (de 0 a 3) | na taxiway, no pátio ou na terra; raio de 3 a 5 |
| a grande | 20% | raio de 10 a 16, fundura de 5 a 8, do lado das pistas |

A cratera que encosta num lote (+3), numa rua (+6) ou na cerca (+8) não nasce. No chão: no miolo, o fundo em H − fundura ×
(1 − (d/r)²), de rocha destruída ou cascalho, com o ar até H (a parede mostra a placa, a sub-base e o aterro) e às vezes a
laje de entulho; de r a r + 2, o pavimento rachado e a laje de entulho em 40%; até 2,5 r, um bloco de concreto rachado
arremessado em 6%.

### Os veículos do pátio (o ajuste do M4A1, 07/10/2026; NoAeroporto, do mod Carros)
O dono, 07/10/2026: "a escada do carrinho parece ridiculamente pequena em relação ao restante da imagem; na foto ela parece
minúscula. Gostaria de entender melhor para ajustar isso". **Por que parecia minúscula:** a escada de embarque e a carreta de
bagagem eram blocos de 1 bloco (1 m) com o modelo em JSON (a escada subia até 1,75 m), ao lado de uma pista de 31 ou 45 m de
largura e de um terminal de 2 a 3 andares; no jogo, 1 bloco é 1 metro, e o caminhão da escada de verdade tem 7 a 8 m. Agora os
equipamentos de solo são veículos do mod Carros (as fichas e os modelos em [[09-os-carros]], "Os veículos de serviço"), na
escala de 1 bloco = 1 m:

| veículo | medidas | o que tem |
|---|---|---|
| ESCADA_DE_EMBARQUE (o caminhão da escada) | 7,5 x 2,5 m; a cabine baixa de 1,9 m | a escada inclinada sobre o chassi, presa atrás, com os corrimãos; a plataforma de cima de nível, de 2,5 m (abaixada) a 3,8 m (o máximo do lugar); a 3,4 m, a soleira da porta de um avião de corredor único |
| TRATOR_DE_BAGAGEM | 2,75 x 1,4 m | aberto, ou com a cabine (os montantes, o teto e os vidros) |
| CARRETA_DE_BAGAGEM | 3,4 x 1,6 m com a barra (o estrado de 2,5 m a 0,6 m do chão) | a armação do toldo a 1,9 m, a lona e as cortinas rasgadas, as malas largadas (três montes, sete combinações) |

**Onde (NoAeroporto, proposta do agente):** em cada posição de avião do pátio (os `lugaresDeAviao()` da posição: o meio, o
rumo do nariz e a largura), em 65% delas (nem toda posição: [[nada-com-cara-de-padrao]]):
- a **escada** (55%): **na porta** (55% delas: de frente para o eixo, do lado esquerdo do avião, a frente da plataforma a 2,1 m
  do eixo, na porta da frente de um avião de corredor único parado na barra de parada; onde o lote do terminal avança sobre o
  pátio, a faixa das pontes de embarque, o nariz para 4 blocos antes dela, a posição remota; a escada erguida até 3,4 m em
  70%) ou **parada** na beira da posição, ao longo do eixo, quase sempre abaixada; tombada de lado em 6%;
- a **fila de bagagem** (60%): o trator na frente (sem ele em 30%) e de 2 a 4 carretas, cada olhal a 0,45 bloco do engate da
  da frente, ao longo do eixo do lado direito do avião (os porões) ou de través na faixa de serviço junto do terminal; a fila
  que não cabe encurta; carreta tombada em 10%, trator em 5%, caídos 0,9 bloco para o lado da fila (de través ao rumo dela;
  ⛑ 07/10/2026, a revisão: na fila de través, o 0,9 andava ao longo da própria fila, e a tombada encostava na da frente e
  cortava a fila); a carreta com malas leva um dos sete jeitos de arrumá-las (três montes: na frente, no meio, atrás);
- sem nenhuma das duas, às vezes (45%) uma carreta ou um trator **solto**, torto.

Nada se encosta: o retângulo de cada um (o do caminhão da escada alargado até a frente da plataforma, que é só desenho) a 0,3
dos outros, e todas as colunas debaixo dele no pátio e no chão livre (`patio` e `chaoLivre` da PlantaDoAeroporto: fora dos
lotes, das ruas, das crateras, dos buracos, das dunas e da mobília, os mastros de pé e deitados e os tambores, `objetoNa`). O
estado de cada um: a pintura (o branco e o amarelo do pátio, o laranja, o azul...), a ferrugem (sempre), o vidro, o pneu furado
(só os aros) ou sem as rodas, os amassados de parado e os acessórios. Os sorteios: os sais 0xCA77_0010 e 0xCA77_0011, pela
semente do aeroporto; tudo guardado por ela. O Estacionar põe os veículos no gancho DEPOIS, como os trens ([[09-os-carros]],
"Como entram no mundo").

**O bloco do meio:** o bloco que desenha o veículo só entra numa célula da coluna do meio (`Pegada.temMeio`); o caminhão da
escada tombado deixa essa coluna, muitas vezes, no vão entre o chassi de 9 px e a cabine de 30. O lugar desliza o veículo até
meio bloco até ela ter uma célula (`NoAeroporto.comMeio`; a escada na porta e o de pé na fila, de lugar exato, não deslizam). ⛑
07/10/2026, a revisão do ajuste do M4A1: antes, pela medida da revisão, 5 de 438 veículos dos mundos de teste (caminhões da escada tombados) ficavam só
com os pedaços invisíveis (a colisão sem o desenho). A conta em [[09-os-carros]] ("Os veículos de serviço").

**Para o M4A2:** `NoAeroporto.ALTURA_DA_PLATAFORMA` (3,4 m), `alturaDaPlataforma(lanca)`, `lancaPara(altura)` e
`frenteDaPlataforma(lanca)` dizem onde a plataforma fica para cada altura de porta (a escada é a "lanca" do Mecanismo); quando os
aviões vierem, eles entram primeiro na posição e as cenas daqui passam a ler a porta de verdade.

**Os blocos de 1 m saíram** do registro (a classe Equipamento, os JSON, as texturas 9916 a 9920, os nomes, a tag): nada foi
publicado ([[nada-publicado-ainda]]), e um mundo de teste antigo só perde os blocos (o jogo troca o bloco que não existe mais
por ar). Manter o registro deixaria na aba de construção o brinquedo de 1 m que o dono reprovou. As fotos (para o integrador): `/dd aeroporto ir`
com os tipos escada, escada_na_porta, fila, trator e carreta ([[05-ferramentas-de-teste]]); o roteiro proposto,
`mods/dev/roteiros/ajuste-m4a1-logistica.txt`.

### O atendimento de solo, o motor no berço e os destroços (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; o mod Carros)
Um passo depois do `NoAeroporto` (os veículos de hoje e os aviões não mudam; os novos desviam deles pela mesma regra: a caixa longe das de
hoje, as colunas no pátio e no chão livre, a caixa com a altura longe das dos aviões, nenhuma célula numa célula de avião), o
`AtendimentoDeSolo` põe, em volta do avião de cada POSIÇÃO (as famílias de jato e o turbo-hélice; as medidas de cada família: a roda do nariz,
o porão, a meia fuselagem, a soleira, a envergadura, os motores, `AtendimentoDeSolo.FAMILIAS`, proposta do agente):
- o GERADOR DE SOLO (25% das posições): à direita e à frente da roda do nariz, de frente para ela, o cabo esticado até debaixo do nariz (ou
  enrolado, ou cortado), as portas de inspeção abertas e o miolo vazio em 80%; e 1 ou 2 soltos por aeroporto;
- o REBOCADOR (25% das posições com jato, no máximo 2 por aeroporto): de frente para o avião, a barra engatada na roda do nariz (60%), ou
  solto com a barra atrás, ou sem ela; sem lugar na frente do nariz, SOLTO AO LADO do avião, do lado esquerdo, paralelo à fuselagem, a barra
  atrás em 40% (⛑ 30/10/2026, a 1ª medida: nenhum rebocador em 8 aeroportos; o engatado pede ~10 blocos na frente do nariz, e a barra de
  parada fica a 12 do terminal, menos onde um lote chega perto: as 24 tentativas caíram fora do pátio); e a BARRA SOLTA no chão junto de 1 a 3
  posições;
- a ESTEIRA DE PORÃO (35% das posições): de través do lado direito, a ponta na fuselagem na altura do porão (a lança do Mecanismo sobe a
  esteira até a soleira da família), 1 a 3 malas paradas na subida em 30%, a lona inteira, rasgada ou sem; tombada em 5%;
- a CENA DO ATENDIMENTO PARADO (25% dos aeroportos, uma posição): tudo junto, os cones das Ruínas nas pontas das asas e na frente dos
  motores e as malas novas caídas debaixo do porão (a abandonada às pressas espalha as malas; a saqueada as abre).
O `Destrocos2C` põe o MOTOR NO BERÇO em 40% dos hangares (de 24 de lado ou mais: o lote do HANGAR, `Vagas.cabe` no desenho dele, longe do avião
do hangar), o berço vazio em 25% deles; e troca, na mesma célula, metade das malas dos destroços por uma das novas e 12% das chapas
retorcidas pelo CARRINHO DE BORDO (as chapas só saem em volta do partido e do destroçado). A câmera: o `/dd veiculos2c ir gerador|rebocador|
esteira|barra|cena_atendimento|motor_no_berco|malas_novas|carrinho_de_bordo` ([[05-ferramentas-de-teste]]).

**Medido** (o `Frente2CTest.oAtendimentoDeSoloNosAeroportos`, nos 24 aeroportos do mundo 11, 30/10/2026; desde a 2ª revisão do integrador,
a amostra inteira e o mínimo de cada linha, "um zero na medida é defeito"): 120 posições, 33 geradores (os das posições e os soltos), 10
rebocadores (2 engatados pela barra na roda do nariz: só onde a frente do nariz tem lugar), 23 esteiras (16 erguidas na porta do porão), 10
barras soltas, a cena em 4 aeroportos (19 miúdos: os cones e as malas) e 17 motores no berço nos hangares; nenhum veículo novo encosta num de
hoje do pátio, todos com a coluna do meio. As malas novas e o carrinho de bordo dos destroços: [[09-os-carros]].

### A carreta de contêiner, o CCI, os calços e a caixa de isopor (a decoração parte 3, a onda 4, a frente 4C, 06/11/2026; o mod Carros)
Um passo depois do `NoAeroporto` e do `AtendimentoDeSolo` (o `Aeroporto4C`, no `Estacionar.construir`; os veículos de hoje e os aviões não
mudam, a não ser a carreta trocada no lugar; o sal `0xCA77_0087`; proposta do agente, [[09-os-carros]], "A decoração parte 3, a frente 4C"):
- a CARRETA DE CONTÊINER (`carreta_de_conteiner`, AE 34) no lugar da carreta de bagagem de pé das FILAS (a mesma caixa, 54 x 26 px, o mesmo
  engate: nenhum vizinho anda), em 40% das filas das posições largas (o jato largo) e 15% das outras: com o contêiner fechado (45%), aberto com
  as malas (25%), o pallet com a rede (20%) ou vazia (10%); a tombada fica vazia;
- o CCI (`cci_do_aeroporto`, EM 38) na FRENTE DO QUARTEL do aeroporto (o prédio BOMBEIROS da planta, de frente para o pátio: 70%) e PERTO DO
  AVIÃO DESTRUÍDO (o grau 3 ou o do fogo: 45%), de frente para ele, a 3 a 7 blocos da asa; o canhão do teto para a frente ou de lado, as
  portas abertas, o canhão do para-choque arrancado, os pneus no aro, ATOLADO fora do pavimento (meio pneu na areia); a cor do aeroporto (o
  amarelo-limão ou o vermelho). Sem fogo: só o queimado de hoje;
- os CALÇOS (`calco_de_roda`, AE 29) na RODA DO NARIZ de 40% dos aviões parados nas posições (um na frente e um atrás da roda 60%, o par
  amarrado 25%, o par solto 15%, ao lado); a cor do aeroporto (a madeira, o amarelo, a borracha, o laranja);
- a CAIXA DE ISOPOR (`caixa_de_isopor`, AE 27) junto de 50% das carretas de contêiner aberto e de pallet, de 1 a 2 no chão (fechada com a
  fita, aberta, quebrada com os farelos). A da restituição do terminal é da decoração (o bloco do Carros, `devilsden_carros:caixa_de_isopor`).

**Medido** (o `Frente4CTest.nosAeroportosACarretaOCciOsCalcosEOIsopor`, nos mundos 11 e 22, 06/11/2026): 44 aeroportos, 167 carretas de bagagem nas filas; 48 trocadas pela de
contêiner (29%: 19 com o contêiner fechado, 13 aberto, 4 com o pallet, o resto vazia), 24 CCIs na frente do quartel e 12 perto do avião
destruído, 53 calços nas rodas do nariz e 11 caixas de isopor; nenhum veículo novo encosta num de hoje do pátio, todos com a coluna do meio.

Por último, a 2ª parte da 4C (10/11/2026, a `RegraDa4C2`; [[09-os-carros]], "A decoração parte 3, a frente 4C, a 2ª parte"): na CENA
LARGADA do `AtendimentoDeSolo` (a cena só anota a `Largada`: o avião, às pressas, uma semente), DEPOIS de todos os de cima
(`AtendimentoDeSolo.extrasDa4C2`: nenhum deles anda nem some; nada em cima de um miúdo de antes), a CARRETA DE CONTÊINER vazia tombada perto
da porta do porão na largada às pressas, e a MESA DOBRÁVEL com a CADEIRA DE PLÁSTICO da equipe perto da asa esquerda (às vezes tombadas).

### O aeroporto por dentro da 4A (a decoração parte 3, a onda 4, 10/11/2026; o `Aeroporto4A`, na decoração)
O terminal, o hangar e a torre por dentro (a chave `RegraDa4A`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4A"):
- **O corte das alas de cima do terminal** (o terminal não tinha loja: o piso de cima é a espera e a praça de alimentação): a IMIGRAÇÃO (a
  faixa da beira da ala, nos internacionais: a fila de cabines de vidro no meio, o organizador de fita e os papéis), o FREE SHOP (60%: as
  torres de perfumes, as de parede, o caixa) e a REVISTARIA (35%: os expositores em degraus, o de ilha, o caixa) viram pedaços da ala, no
  fim da lista de cômodos; a ala fica menor no lugar dela, e as receitas de sempre a leem inteira (nada delas anda).
- **No terminal**: a PASSARELA ROLANTE parada na espera do internacional (de 6 a 14 trechos, as pontas com o pente ou o fosso), a MÁQUINA
  DE EMBALAR MALAS no saguão (55%: o filme rasgado, o rolo sumido, a mala embrulhada no prato, tombada; a mala e a caixa embrulhadas
  soltas), o GUARDA-VOLUMES na parede do saguão (50%, na cor do terminal; e no loot: o baú do saguão e da restituição vira o guarda-volumes
  FECHADO em 60%, com o mesmo loot), o MEDIDOR DE BAGAGEM em 40% dos portões (ao lado do balcão do portão ou da porta da ponte, na cor
  da companhia; até 3 por terminal), as CAIXAS DESPACHADAS (a corda azul, o barbante, a fita com a etiqueta, o filme verde) na restituição
  e na fila, a MOCHILA e o CARRINHO DE BEBÊ na fila do último voo (o carrinho só no terminal que ainda não tem nenhum: o da 1D é no máximo
  um por terminal).
- **No hangar**: o MACACO DE AVIÃO amarelo (o desenho do macaco tripé da 2C; 60% dos hangares grandes, de 1 a 4; dobrado na parede, aberto
  e erguido perto da beira do meio; o macaco é o único móvel do hangar fora da parede: a regra do meio livre é a dos móveis da oficina) e a
  PLATAFORMA DE MANUTENÇÃO (30%); o ERGUIDO DEBAIXO DA ASA (a sapata no alto) é a conta do MUNDO: em 60% dos hangares com o avião, 1 ou 2
  nas células do chão com o avião a 2 blocos e o ar até ele (`Aeroporto4A.debaixoDasAsas`, pelo plano dos aviões, `Avioes.doAeroporto`; o
  gancho no `Mobiliar`). **Na torre**: o CONSOLE DE RADAR apagado nas salas de controle (40%).
- **As regras de sempre**: a ala cortada tira da beira nova com o pedaço os móveis das receitas (a passagem); o que a 4A põe no cômodo
  respeita a densidade do mundo (os fechados no máximo o alvo + 1: `Interiores4A.cabe`).
- **Medido** (o `Frente4ATest`, 10/11/2026: 160 terminais, 69 internacionais, e mais 240 para as frequências por cômodo; 160 hangares e 120
  torres): a imigração em 64 dos 160 terminais (93% dos internacionais) e o free shop em 29; nos 400, 157 imigrações (a cabine em 99%), 84
  free shops e 124 revistarias (a torre e o expositor em todos); a passarela em 5,6% das esperas (as grandes do internacional), a máquina
  em 30% dos saguões, o guarda-volumes em 25%, o medidor em 7,8% das esperas (40% dos portões: as esperas sem portão são a maioria), as
  caixas despachadas em 39% das restituições e 11% dos saguões, a mochila em 20% das esperas e 17% dos saguões e das restituições; o
  carrinho de bebê colado na serpentina em 12 das 32 filas do último voo; o macaco em 39% dos hangares, a plataforma em 20%; o console em
  79 salas das 120 torres. Todos os da 4A passam pela regra do mundo (os aceitos são os postos). O macaco debaixo da asa (a conta do mundo,
  o `oMacacoDebaixoDaAsaNoMundo`): nos 9 aeroportos do mundo de teste, 27 hangares, 3 com o avião, 1 com 2 macacos; no jogo, debaixo da barriga do avião do hangar destruído a 13.076 blocos da metrópole
  das rodadas (as fotos `d34_macaco_asa_*`).

### Os lugares de avião (para o M4A2)
`lugaresDeAviao()`: cada posição do pátio (o nariz para o terminal), cada hangar grande, um na pista, um na taxiway e um
fora da pista e, desde o M4A2e1, um na frente de cada hangarzinho (a aviação geral, abaixo); o rumo na convenção do
`Carro.rumo` (0 sul, 90 oeste). O M4A2 só lê a lista. O lugar da pista, o da taxiway e o de fora da pista que encostam no
corredor do acidente (a meia largura dele mais a metade do vão do lugar, ao menos 20) saem da lista; os sorteios ficam.

Desde o M4A2a (08/10/2026), os pontos de integração dos aviões (o plano do M4A2, 6.4; os aviões em [[13-os-avioes]]): o
`Onde.AVIACAO_GERAL` no fim do enum, o registro `Acidente` (o tipo, o primeiro toque, a direção, o comprimento, a meia
largura do corredor, o fogo, o porte e a cratera) com o `TipoDeAcidente` (a saída pelo fim da pista, a queda antes dela, o
acidente na pista) e o `acidentes()`. Desde o M4A2e1 (08/10/2026), a planta os preenche (a seção seguinte). Desde o M4A2e2
(08/10/2026), os aviões estão no aeroporto: quem os põe é o mod Carros (o `Avioes`, [[13-os-avioes]]), lendo daqui; desde a
integração do M4A2 (08/10/2026), com as seis famílias (o jato médio, o teco-teco, o bimotor, o turbo-hélice, o jato regional e o
jato largo).

**Onde para o nariz** do avião da posição (`paradaDoNariz`, a crítica do M4A2, 21): a conta passou para a planta, para o avião
(o mod Carros) nunca ler o NoAeroporto. É a mesma conta do `NoAeroporto.nariz`: a distância, ao longo do rumo do lugar, do meio
dele até o nariz, na barra de parada (`BARRA_DE_PARADA`, 12 antes do terminal: a mesma constante da pintura) ou, onde o lote do
terminal (a faixa das pontes de embarque) avança sobre o pátio a até 4 da posição, 4 blocos antes dele (a posição remota, a da
escada); NaN nos outros lugares. Desde o M4A2e2 (08/10/2026), o `NoAeroporto.nariz` lê ela.

### O acidente de avião e a aviação geral (M4A2e1, 08/10/2026; o plano do M4A2, 5 e 8.3, com a crítica, 6, 7, 8, 14 e 21)
O pedido do dono do M4A2 (o texto fiel em [[../design/01-capitulo-1-ambientacao]]): os aviões com a "literal destruição deles,
onde as partes ficarão espalhadas pelo ambiente". Esta parte é só a planta: ela diz onde foi o acidente e prepara o chão; quem
põe o avião e os destroços é a parte e2 ([[13-os-avioes]]). ⚑ Os números são proposta do agente.

**O acidente** (`planejarAcidente`, entre as crateras e a mobília; nenhum ou um por aeroporto):

| o quê | regra |
|---|---|
| quem tem | 30% dos regionais e 40% dos internacionais |
| o tipo | a saída pelo fim da pista 35%, a queda antes da pista 25%, o acidente na pista 40% (numa ponta sorteada) |
| o porte (o id da família no mod Carros) | regional: teco_teco 15% (a crítica, 10), turboelice_regional 34%, jato_regional 25%, jato_medio 26%; internacional: jato_medio e jato_largo, meio a meio |
| a meia largura do corredor | a maior das metades da envergadura e do comprimento, mais 2: 8, 16, 20, 24 e 36 |
| a saída pelo fim da pista | o avião deixa a pista de 40 a 120 antes da ponta (até 8 graus torto), passa a área de parada e a terra, rompe a cerca e o meio dele para de 0 a 45 − a meia largura além dela; o sulco na terra do caminho todo, o risco e a fuligem do freio no pavimento |
| a queda antes da pista | o primeiro toque fica de 0 a 45 − a meia largura além da cerca (a crítica, 7: o corredor, com a borda, nunca passa de 60 dela; o toque mais longe, como o estudo pedia, fica para a parte f, se o dono quiser), e o caminho corre para a pista pela cerca rompida (até 6 graus torto): 30 a 70 blocos no teco-teco, 100 a 300 nos outros (pelo porte); o sulco só no começo (20 a 45% do caminho) |
| o acidente na pista | o caminho do porte ao longo dela (até 30 graus torto), e o destroço principal e o fim saem da pista para a terra, do lado da taxiway (nunca nela) ou do lado de fora (nunca na cerca do fundo); o destroço principal e as colunas a 3 dele, em cruz, fora de todo pavimento (as saídas da pista também); se nenhum lado serve, o caminho fica reto, com o destroço principal na pista (nenhum dos 59 sintéticos; 1 dos 2 do mundo 11, o jato largo que começa numa cratera); em metade dos aeroportos com a fileira de crateras, começa numa delas (`cratera` no registro) |
| o caminho e o destroço principal | o `comprimento` é o campo de destroços inteiro, do primeiro toque ao fim (o t de 0 a 1 do estudo da destruição, 5.2); o **destroço principal** fica no centro do fogo, com fogo ou sem (o tonel da asa vai nele, e o nariz mais à frente): o fim do caminho na saída, de 75 a 95% dele na queda e na pista. Uma definição só desde a revisão de 08/10/2026 (antes, o registro dizia também que o caminho parava no meio do destroço principal) |
| o fogo | a saída 15%, a queda 60%, na pista 35%; o centro no destroço principal (sem fogo, o centro marca o mesmo lugar), o raio de meia a uma meia largura, entre 5 e 25 |

Todos os sorteios saem antes de conferir o lugar (a sequência não muda se algo não couber). O corredor confere (`serve`):
o núcleo fica de vFundo + 1 até antes do acostamento da taxiway paralela, fora dos lotes e das ruas; fora da cerca, só além das
pontas, a no máximo 60 dela (`ALEM_DA_CERCA`, com a borda), a 16 ou mais das rodovias, do acesso, dos trilhos, das reservas da
ferrovia e dos povoados (como as luzes de aproximação), e com o chão cru na ponta de fora a até 10 de H (até 3 medidas do chão
cru por tentativa que sai da cerca, que entram no custo da planta: a saída e a queda conferem até duas assim, de 0 a 6 medidas
no todo). Se não serve, o caminho fica reto; depois, dentro da cerca (o avião para antes dela, ou o toque fica dentro); depois,
nenhum acidente. Nos 400 sítios sintéticos, nenhum ficou sem lugar.

**O que o acidente faz no aeroporto** (a planta, na conta; o mundo, pelo ChaoDoAeroporto):
- **O corredor** (`noCorredor`): o caminho alargado da meia largura, a ponta redonda incluída; tudo do avião cabe nele.
- **Fora da cerca, o chão aplainado** (`alvo`, `noChao`): no núcleo do corredor, além da ponta da cerca, o chão fica em H (o
  aterro ou o corte, as árvores derrubadas, o que o gerador cavou tapado); na borda dele (`BORDA_DO_CORREDOR`, 12), a volta ao
  chão de antes (smoothstep); tudo a no máximo 60 da cerca. A terraplenagem do terminal de carga pula essas colunas (o
  `noChao`).
- **O rombo na cerca:** onde o núcleo do corredor cruza a linha da cerca de uma ponta (a `travessia`, guardada na planta), mais
  2 a 6 blocos de cada lado, ao longo dela, nenhum poste nem painel. O caminho que para antes da cerca, ou o toque dentro dela
  (o chão alto além da ponta), não abre rombo (a revisão de 08/10/2026: antes, a meia largura mais o rasgo bastava, e o avião
  que parava 2 antes da cerca a rompia mesmo assim).
- **As luzes do caminho** (na `mobilia`, depois dos sorteios de sempre): a luz de borda some (40%) ou quebra; a de aproximação
  some (35%), quebra (35%) ou cai (30%, só dentro da cerca: o toco no pé e o cano no chão, pelas mesmas peças da biruta caída,
  `pecas` e `deitar`); a biruta no caminho cai.
- **A marca** (`marca`; `Marca`): só no núcleo do corredor. O **sulco** na terra (o fundo de 1 ou 2, de 3 a 9 de largura pelo
  porte, mais fino no primeiro toque e no fim, a beira irregular, e a terra jogada dos lados em 70% das colunas da beira; nunca
  na cratera); o **risco** no pavimento (o rachado forçado, a tinta apagada) e a **fuligem** do arrasto, mais no começo; o
  **chão queimado** no círculo do fogo (a beira de 0,7 a 1,25 do raio, pelo ruído). Na superfície, a fuligem é o `fuligem` da
  `Superficie` (sem tinta nem buraco): o `concreto_queimado` no pavimento e o `chao_queimado` na terra. A coluna do sulco não é
  firme em H (`firmeEmH`): o mastro, a biruta caída e os veículos do pátio fogem dela. A duna não cobre o sulco.
- **O chão dos destroços** (a crítica, 2 e 6): `chaoDoDestroco` dá o topo do chão de cada coluna pela conta, {o mais baixo, o mais
  alto} nas duas hipóteses de bioma (a planta não sabe o bioma: no deserto, o buraco do asfalto é de areia e o monte da duna é
  de areia; fora dele, o buraco é ar e o monte é de pedregulho, um arbusto ou nada): H, o fundo do miolo da cratera, o sulco, o
  buraco (H − 1), o monte da duna, a laje e o pedaço arremessado da cratera (o alto a H + 1); fora da cerca, só o núcleo do
  corredor (H, com o sulco), e null no resto. `firmeParaDestroco`: a conta sabe o topo, ele é o mesmo nas duas hipóteses e não é
  a linha da cerca. A parte e2 põe o apoio e a peça só no firme, ou "meio enterrada" no mais alto.
- **A duna por cima** (`cobertaPelaDuna`, M4A2e2, 08/10/2026, só de leitura; proposta do agente): a coluna que a areia ou a
  cobertura cobre em alguma das duas hipóteses de bioma (fora do miolo da cratera e do sulco, onde o ChaoDoAeroporto não põe a duna;
  a mesma conta do `chaoDoDestroco`). A regra é a desta parte (a duna por cima do queimado): o mod Carros não queima o chão das cenas
  dele numa coluna coberta (a coberta sem o monte dá o mesmo topo nas duas hipóteses e passava como firme: o concreto queimado saía
  no meio da areia; [[13-os-avioes]]).
- **O fogo do acidente é da planta** (a crítica, 8): a fuligem e o chão queimado dele saem daqui. O fogo das cenas do mod Carros
  (o avião da posição, o de fora da pista, o esmagado no hangar) é decidido lá, e o mod Carros queima o chão das cenas dele com os
  mesmos blocos (`BlocosDoAeroporto.CHAO_QUEIMADO` e `CONCRETO_QUEIMADO`), no gancho dele e só nas colunas do chunk.

**A aviação geral** (`Onde.AVIACAO_GERAL`): um lugar na frente de cada hangarzinho (o regional, em 40% deles, tem de 4 a 8; por
dentro, só 10 x 10: o teco-teco não cabe), no pátio dele, entre a taxiway e a fachada: o ponto mais perto do meio do pátio com as
5 x 5 colunas em volta em chão firme e livre (`chaoLivre`: fora das crateras, dos buracos, das dunas e da mobília; sem nenhum, o
hangarzinho fica sem o lugar), o nariz para o hangarzinho ou para a taxiway (meio a meio), até 12 graus torto. O tamanho (12, a
largura do pátio) é só uma dica: quem põe o avião confere o chão dele. Fica no fim da lista (o NoAeroporto só lê a POSICAO).

**As fotos:** `/dd aeroporto ir acidente` (o meio do caminho: dali se vê o corredor inteiro; diz o tipo, o porte, o caminho, o
corredor e o fogo) e `/dd aeroporto ir aviacao_geral`; o `/dd aeroporto contar` diz o acidente de cada aeroporto e os lugares de
avião por tipo ([[05-ferramentas-de-teste]]); o roteiro proposto, `mods/dev/roteiros/m4a2e1-planta.txt` (num mundo novo: nada
foi visto no jogo nesta parte). Sem o jogo, o PreviaDoAeroportoTest desenha um aeroporto de cada tipo de acidente (a beira do
corredor, o sulco, a fuligem, o centro do fogo, os lugares da aviação geral).

### Os blocos (BlocosDoAeroporto)
| id | o que é | estados | solta |
|---|---|---|---|
| `placa_de_concreto` | a placa da pista e do pátio | junta (nenhuma, x, z, xz) | ela mesma |
| `pintura_branca`, `pintura_amarela` | o bloco inteiro pintado (o topo; os lados de placa) | — | a placa |
| `faixa_amarela` | a placa com a faixa fina do eixo da taxiway | axis (x, z) | a placa |
| `concreto_queimado` | o concreto preto de fuligem | — | ele mesmo |
| `chao_queimado` | a terra torrada onde o avião pegou fogo (M4A2e1): o marrom quase preto, a cinza e o carvão; de pá | — | ele mesmo |
| `luz_de_pista` | a luz de borda (e a de aproximação, no mastro), apagada | estado (inteira, quebrada) | ela mesma |
| `biruta` | o pino, o aro e a manga listrada (20 px, ~1,25 bloco: sai 1 bloco inteiro do dela, o máximo do modelo), sem colisão | facing × estado (inteira, rasgada, sem_pano) | ela mesma |

- As texturas, sementes 9901 a 9915 ("o aeroporto" do `lab/gera_texturas.py`; as 9916 a 9920 eram dos equipamentos de 1 m e
  ficam sem uso; a 9921, desde o M4A2e1, é o chão queimado): a placa e as três juntas, as duas pinturas, a
  faixa amarela, o concreto queimado, o chão queimado, o corpo e as duas lentes da luz, os panos da biruta (o laranja, o branco
  e os dois rasgados, com os furos). Nenhuma letra: os números são desenhados bloco a bloco pela planta. A biruta e a luz são
  recortadas (cutout).
- Os JSON saem do `python lab/gera_aeroporto.py` (com a conferência no fim).
- Os ids em português, sem acento ([[ids-em-portugues]]); os nomes nas duas línguas e a tag da picareta (o chão queimado, a da
  pá).

### Os sorteios
Toda decisão do aeroporto usa a semente da metrópole com o sal próprio (`Aeroportos.semente(...)`, nunca a semente crua do
povoado), nos canais 1300 a 1365 (desde as juntas em toda parte, 07/10/2026: a coroa do mastro, C_COROA, e as lascas dos
tocos, C_LASCAS; desde o M4A2e1, 08/10/2026: o acidente, C_ACIDENTE, o toque, C_TOQUE, o caminho, C_CAMINHO, o fogo, C_FOGO, as
luzes do caminho, C_LUZES_DO_ACIDENTE, e a aviação geral, C_AVIACAO_GERAL, de 1358 a 1363); os ruídos de coluna (o dado nas
coordenadas, sem sal), 1340 a 1347, e o sulco e a fuligem do acidente, R_SULCO e R_FULIGEM (1364 e 1365). A tabela
`Aeroportos.CANAIS` e o teste conferem os pares (sal, canal) e que nenhum canal é da ferrovia. Os sorteios de antes não mudam
com o acidente: só o estado das luzes do caminho e a cerca do rombo (o AcidenteDoAeroportoTest compara com a mesma planta sem
ele).

## As pistas de terra (M4A2g, 09/10/2026: Pistas, PlantaDaPista, PistasDoMundo, ChaoDaPista)

O pedido do dono, de 08/10/2026 (as perguntas do plano do M4A2; o texto fiel em [[../design/01-capitulo-1-ambientacao]], "Os ajustes
vistos pelo dono, e o pedido do M4A2"): "Sim, pistas de terra": perto de algumas cidades sem aeroporto, com 1 a 3 teco-tecos e um
hangarzinho, para o voo intermunicipal chegar a elas. Esta parte é a pista (o sítio, a planta e o chão, no mod Ruínas); os aviões são do
mod Carros ([[13-os-avioes]], "As pistas de terra: os teco-tecos"). ⚑ Tudo é proposta do agente (o plano do M4A2, 5 e 8.3, a parte g);
nada foi visto no jogo nesta parte.

Numa pista de terra: a **pista** de terra batida (de 320 a 480 × 15, 17 ou 19), com as duas **trilhas das rodas** gastas, os
**buracos**, as **dunas** de areia atravessando (mais no deserto) e o **mato** morto; a **faixa** aplainada em volta (o acostamento de 4
de cada lado e a cabeceira de 8 em cada ponta, com o chão de antes); o **pátio** de terra de um lado (o da estrada); o **hangarzinho**
(a chapa e o teto plano do hangar do aeroporto, a porta para a pista; desabado em 35%, sem o portão quando o desenho o deixa caído ou
aberto), num canto sorteado do pátio ou do outro lado da pista; e a **trilha** de terra da porta do pátio (no fundo ou na lateral) até
a beira da rodovia mais perto. O resto é uma chance por pista, com o lugar sorteado ("nada com cara de padrão", a revisão de 09/10/2026;
[[../aprendizados/o-detalhe-de-todos-vira-padrao]]): os **tambores** de combustível (no estrado de tábua ou no chão), a **biruta**, os
**postes** da cerca (só os postes) e os **pneus** marcando a beira da pista.

### Quem tem e onde (Pistas, o sítio: nível 1,5)
| o quê | regra (proposta do agente) |
|---|---|
| quem tem (⚑ o dono, 09/10/2026: "Menos pistas") | a vila em 8% (`CHANCE_NA_VILA`) e a metrópole sem aeroporto em 15% (sem o raio dele, ou com o raio e sem o sítio), pelo dado da ficha da cidade: a metade da proposta do agente (16% e 30%, ~1 em cada 10 cidades); como uns 35% das sorteadas não acham lugar, fica ~1 em cada 20 cidades sem aeroporto (o "Medido") |
| as medidas | a pista de 320 a 480 (de 32 em 32; abaixo da regional, de 576 a 704), a meia largura 7, 8 ou 9; o pátio de 52 a 68 ao longo da pista × 30 a 38 de fundo; o lote do hangarzinho de 14 × 12 a 18 × 14 (por dentro, de 12 × 10 a 16 × 12: o teco-teco tem 11 m de envergadura) |
| a busca | as folgas de 40, 80, 130, 190 e 260 além do raio (a preferida sorteada, depois as vizinhas), com mais 48 para caber o pátio do lado da cidade; os 16 rumos (a partir de um giro sorteado); os eixos apontando para a cidade, de lado para ela e nas duas diagonais (`EIXOS`, mais o desvio sorteado de até ±15°): as rodovias saem da cidade para fora, e a pista de lado as corta |
| o pátio | do lado da rodovia mais perto da faixa (a até 260 + o fundo), no u mais perto dela |
| o hangar e a porta (o ARRANJO, `Pistas.Arranjo`, sorteado por cidade no canal 1421) | o hangarzinho do outro lado da pista em 20% (a caixa dele a 1 da beira da faixa: a margem do lote encosta nela; ao longo da pista, a até a meia largura do pátio + 30 do meio dele); senão, num canto do fundo do pátio, o de longe da rodovia em 70% e o do lado dela em 30%, a 3 a 16 da lateral e a 3 do fundo até a frente dele ficar a 5 da faixa (sorteados); a frente na direção cardeal mais perto da pista. A porta da trilha, do outro lado do hangar: na lateral do pátio em 35% (de 8 da faixa a 3 do fundo), senão num ponto do fundo (de 6 do canto a 6 do hangar); se a trilha dela não serve, a do canto do fundo (a porta de antes) |
| longe de | o vulcão 640 (o centro; e nada no proibido), as outras cidades raio + 100, a própria raio + 40, o Voronoi das cidades (cada canto 60 mais perto da própria), as rodovias da rede 64 (a mistura, o talude e o posto da beira), os trilhos 80 + a meia largura, as reservas da ferrovia 64, as ruínas raio + 40, os aeroportos 150 (o alcance) e o acesso deles 64 |
| a trilha | a reta da porta até a beira da rodovia (a 4,5 do eixo, do lado da porta), na estação mais perto e nas vizinhas (±24, ±48, ±72): no máximo 260, sem passar no núcleo, a 30 dos trilhos e das reservas, a 16 das outras rodovias, fora das cidades (raio + 24), das ruínas (raio + 12), dos aeroportos (o alcance + 16) e do acesso deles (32), sem cruzar a rodovia da junção; o sítio guarda as que servem, na ordem |
| o chão | o chão cru (o do gerador) na faixa a cada 32 ao longo do eixo, no meio e nas duas beiras, no pátio e no lote: H é a mediana, e o candidato só serve se a maior e a menor medida diferem até 14 (`DESNIVEL`); no máximo 60 candidatos medem o chão (cada medida custa ~2 ms no jogo), depois a cidade fica sem pista |

O núcleo (a faixa, o pátio e o lote com 2 de margem) fica em H; o chão volta ao natural em 16 (`Pistas.MISTURA`, smoothstep). O sítio
é guardado (LRU de 256, guardando o "sem lugar"; "get, calcular fora, putIfAbsent"); o `Pistas.motivos()` soma os motivos das recusas no
jogo todo.

### A planta (PlantaDaPista: nível 2)
- **O leito** (`leito()`): a PISTA de terra batida; as RODA (as duas trilhas das rodas, de |v| 1,5 a 3,5, com falhas pelo ruído); o
  ACOSTAMENTO (o chão de antes, só aplainado); o PATIO; o LOTE; a TRILHA (3 de largura, fora do núcleo). Os **buracos** (`buraco()`: ~1,5%
  das colunas da pista e do pátio, em manchas; o topo em H − 1), as **dunas** (`duna()`, a conta da do aeroporto: por faixa de 48 ao
  longo da pista, 45% no deserto e 12% fora dele; a cobertura em H e, no deserto, o monte em H + 1 onde é grossa) e o mato (só o mundo).
- **O hangarzinho** (o HANGAR do aeroporto, num lote pequeno: o `PrediosDoAeroporto` faz o desenho, o Arquiteto o estrago, a Construcao
  o põe pelo `Rodovias.plantasPerto`): o piso em H, o estado o da pista ± 0,3, a porta para a pista; desabado em 35% (a explosão no meio do
  teto, de 0,45 a 0,7 do vão: o Arquiteto derruba o resto, a Construcao espalha o entulho).
- **A mobília** (`objetos()`): cada peça é uma CHANCE POR PISTA, com o lugar sorteado (nenhuma em todas, nenhuma sempre no mesmo lugar
  em relação à pista e ao pátio; o canal 1422), e cada uma só no núcleo, em H nas duas hipóteses de bioma, fora dos buracos, das dunas,
  do lote com 1 de folga e de outro objeto. Os **tambores** em 60% (o estrado de 2 ou 3 tábuas, ao longo da pista ou de través, em 60%,
  com 1 a 3 em cima; de 2 a 6 no chão em volta, alguns pneus; nunca na pista), num dos quatro lugares por igual (`PlantaDaPista.Tambores`:
  ao lado do hangar, perto da porta da trilha, no meio do fundo do pátio ou na beira da faixa). A **biruta** em 70% (numa das duas beiras
  da faixa, em qualquer ponto ao longo da pista até 8 das pontas; o poste de 4 ou 5, inteira 45%, rasgada 30%, sem o pano 15%, caída 10%:
  as peças e os estados da biruta do aeroporto; a caída deita o que a planta decide, `deitar`). Os **pneus** da beira da pista em 40%
  (dos dois lados em 60%, senão de um; a cada 30 a 50, a partir de um começo sorteado; 35% sumidos). Os **postes** da cerca em 50% (dos
  dois lados em metade, senão de um; cada lado num trecho de 35% a 100% da faixa, num começo sorteado; a cada 5, nunca na frente do pátio
  nem na frente do hangar do outro lado da pista; 30% sumidos, 15% o toco com as lascas, o resto de 1 ou 2 blocos). O hangarzinho fica
  em todas (o pedido do dono: "um hangarzinho").
- **A trilha** (`trilha()`): a primeira das candidatas do sítio que fica a 3 (mais a meia largura) de todo lote a evitar: os postos das
  rodovias perto dela (a planta da rodovia: o `PistasDoMundo` os lê e passa). Sem nenhuma, a pista fica sem trilha.
- **Os lugares de avião** (`lugaresDeAviao()`, os mesmos `Lugar` e `Onde` do aeroporto): o HANGAR (o meio do lote, o nariz para a porta),
  de 2 a 3 do pátio (Onde.AVIACAO_GERAL: cada um no primeiro de 16 pontos sorteados do pátio, a 9 da faixa e das outras beiras, com as
  5 × 5 colunas do meio firmes e livres, a 8 do lote e a 16 dos outros lugares, sem fileira de gabarito; o nariz para a pista em 65%, ao
  longo dela no resto, girado até ±20°) e um na PISTA (até 1/3 do comprimento do meio, o nariz ao longo dela).
- **O chão dos aviões** (`chaoDoAviao()`, `firme()`, `cobertaPelaDuna()`): {o topo mais baixo, o mais alto} de cada coluna do núcleo nas
  duas hipóteses de bioma (o buraco H − 1 se a duna não o cobre, o monte H + 1 só no deserto; no lote, H); null fora do núcleo (a
  mistura e a trilha a conta não sabe). O `topo()` é a mesma conta que o ChaoDaPista escreve.

### No chunk (ChaoDaPista: um passo do Estrada.place)
Logo depois da rotatória e antes das ruas (a trilha termina na beira da rodovia, e a Estrada faz o talude por cima dela), só nas colunas
do chunk: o chão real (`Estrada.chao`), o aterro do bioma até o alvo ou o corte com o "derrubar" das árvores, e o topo: no núcleo, o leito
(a pista e o pátio com o chão do acostamento do bioma: a terra grossa, a lama seca, o cascalho, a areia; manchas do aterro do bioma; as
trilhas das rodas de terra, terra grossa ou cascalho; o buraco, a duna e o monte; o arbusto morto onde o bloco de baixo o segura: 1,5% da
pista, 3% do pátio, 6% do acostamento), na mistura o bloco que já era o do chão, na trilha a terra gasta das rodas. Depois, a mobília
(cada peça só em chão firme e no lugar livre; a biruta pelas peças, PlantaDoAeroporto.pecas, e a manga em cima do cano inteiro). Nada
de água, nenhuma letra.

### A ordem de leitura
| nível | quem | lê | quem lê |
|---|---|---|---|
| 1,5 | `Pistas.sitio` | os povoados (as cidades, as rodovias da rede, as ruínas, o proibido), a ferrovia (os trilhos e as reservas), os sítios dos aeroportos (o alcance e o acesso), o chão cru | a planta da pista; as quedas do M4A2f (desde a integração, 09/10/2026: a queda foge do chão da pista e das trilhas) |
| 2 | `PlantaDaPista` | o sítio e os lotes a evitar (os postos: a planta da rodovia, que nunca lê as pistas) | o ChaoDaPista, a Construcao (`Rodovias.plantasPerto`), o mod Carros |
| 3 | `NasPistasDeTerra` (mod Carros) | a planta da pista e o Volume do hangarzinho | o Estacionar |

O aeroporto nunca lê as pistas (a pista lê o sítio dele). Desde a integração do M4A2f e g (09/10/2026), as quedas (`QuedasDoMundo`, o
nível 2) leem o `Pistas.sitio` (o mesmo `Pistas` do `PistasDoMundo`, no `Rodovias`) e fogem do chão da pista e das trilhas candidatas
(a seção das quedas, "Longe de quê"); a pista nunca lê as quedas: sem ciclo. Antes (as duas partes em paralelo), a queda perto de uma
cidade podia cair numa pista: nos mundos de teste, 1 de 62 (o "Medido" das quedas).

### Os sorteios
A semente da cidade com o sal próprio (`Pistas.SAL_PISTA`, nunca a semente crua), nos canais **1400 a 1422** (a faixa das pistas vai até
1449; a tabela `Pistas.CANAIS`): o sítio (1400 a 1407: se tem, o comprimento, a largura, a folga, o giro, o desvio do eixo, o pátio e o
hangar; e 1421, `C_ARRANJO`: onde ficam o hangar e a porta da trilha), a planta (1408 a 1414: o estado, a biruta, os tambores, a cerca,
os pneus, os lugares e as dunas; e 1422, `C_MOBILIA`: o que cada pista tem e onde) e os ruídos de coluna (1415 a 1420, o sal 0: o leito,
as rodas, os buracos, a duna, o monte e o mato). O `PistasTest.osCanaisNaoSeRepetem` confere a faixa e que nenhum
canal é do aeroporto nem da ferrovia.

### As fotos e a contagem
`/dd pista ir CENA INDICE VISTA DIST ALT` (CENA: pista, hangar, aviao, biruta, tambores, trilha; desde a integração, os aviões por jeito,
amarrado, nariz_no_chao e capotado, e a pista vazia) e `/dd pista contar RAIO NOME`
(`IrNaPista`, do devilsden_dev: saida/NOME/pistas_contagem.json, com as cidades, as sorteadas, as que acharam lugar, os motivos, cada
pista e os aviões, quantas pistas têm cada peça, onde ficaram os tambores, os hangares do outro lado da pista, e o vão no mundo debaixo
dos apoios nos chunks carregados). O roteiro proposto: `mods/dev/roteiros/m4a2g-pistas.txt`
(num mundo NOVO, teste_m4a2g); o das pistas e das quedas juntas, o da integração: `mods/dev/roteiros/m4a2-fg.txt` (num mundo NOVO,
teste_m4s; desde a regra dos assentos das quedas, 09/10/2026, refeito no teste_m4t, desde o teto do campo das quedas, no teste_m4u, e
desde a junção das quantidades do dono com os retoques das quedas, 10/10/2026, no teste_m4v:
a contagem das pistas continua nele, e as fotos das pistas ficam no m4a2g-pistas.txt).

### Os miúdos do pátio (a decoração parte 3, a frente 4R, 10/11/2026)
O `ChaoDoAeroporto.miudosDoPatio(p, x0, z0, x1, z1)` (a conta pura) e a `mobiliar` (no chão firme e livre): de 1 a 3 em volta de 30% dos
tambores das posições (a 2 a 4 blocos), só no chão de placa ou de asfalto sem tinta (longe das faixas da pista e da taxiway): o colete, o
abafador, os bastões, as etiquetas, a luva e a cinta, o monte misturado; os 2 arranjos espelhados. Medido (o Frente4RTest, 48 aeroportos):
45 miúdos (o colete 3, o abafador 14, os bastões 6, as etiquetas 12, a luva e a cinta 6, o monte 4).

## Medido (na conta, 09/10/2026: o PistasTest e o PlantaDaPistaTest; o chão cru é o RelevoDeMentira, calibrado pelo jogo)
| o quê | medida |
|---|---|
| quem tem (6 mundos de 98 × 98 km, só a chance) | 1.328 de 8.652 vilas (15,3%; a chance 16%), 194 de 587 metrópoles sem o raio do aeroporto (33,0%; 30%); 152 metrópoles com o raio ficam de fora |
| o sítio (os mundos 11 e 22, com a ferrovia e os aeroportos) | 331 de 513 cidades sorteadas e elegíveis acharam lugar (65%: 292 vilas e 39 metrópoles), ~10,7% das cidades dos dois mundos (159 e 172 pistas; de 4 a 6 s por mundo, todos os sítios); 12 metrópoles com aeroporto sorteadas ficam de fora. Com o arranjo sorteado, as mesmas 331 (a porta do canto segura a trilha quando a sorteada não serve) |
| por que os candidatos foram recusados | a maioria sem rodovia ao alcance da trilha (~42%) ou perto de uma rodovia (~32%); o chão (~14%), o Voronoi (~5,5%), o vulcão (~3,4%), a ruína (~1,5%); a trilha (206), o trilho, o povoado e o aeroporto, quase nada; 81 buscas pararam nos 60 candidatos que mediram o chão |
| as folgas e os comprimentos | 40: 60, 80: 76, 130: 69, 190: 54, 260: 72; 320: 67, 352: 64, 384: 58, 416: 56, 448: 46, 480: 40 |
| o custo | as medidas do chão cru por pista p50 56, p90 190, a maior 588 (~0,1, 0,4 e 1,2 s no jogo, uma vez por pista); os candidatos recusados antes p50 16, p90 132; a primeira trilha p10 83, p50 140, p90 214 blocos |
| as folgas, de verdade | as 331 pistas (com o hangar do outro lado da pista também), pelas colunas do núcleo (a cada 2 e a borda inteira) contra os pontos das rodovias, dos trilhos, das reservas, das cidades, das ruínas, dos vulcões e dos aeroportos, e as trilhas ponto a ponto: nenhuma violada |
| o chão | nas medidas da busca, a maior diferença 14; no núcleo inteiro (a cada 4), o chão cru a 2,4 de H em média, p90 5, o maior 13 (o corte ou o aterro); na mistura, o maior degrau além do do chão natural, 2 |
| a planta (as 159 do mundo 11, ~6 s com os sítios) | 56 hangarzinhos desabados (35%); a mobília: 105 birutas (47 inteiras, 34 rasgadas, 11 sem o pano, 13 caídas, 43 colunas deitadas), 3.023 postes, 680 pneus, 383 tambores, 153 tábuas de estrado; os lugares: 159 de hangar, 236 do pátio, 159 na pista |
| a variedade ("nada com cara de padrão", o `nenhumaPecaEmTodasNemSempreNoMesmoLugar`) | as pistas com cada peça: a biruta 105 (66%; 112 sortearam, 7 sem coluna livre na beira), os tambores 98 (62%), os pneus da beira 64 (40%), a cerca 62 (39%: o dado deste mundo; as 62 que sortearam têm postes, conferido numa sonda); nenhuma em todas. Os lugares (pelo que saiu, na conta local): o hangar do outro lado da pista 31, no pátio no fundo de lado 44, no fundo no meio 35, na frente de lado 31, na frente no meio 18; a porta da trilha na lateral 40, no fundo entre o canto e o meio 62, no meio 29, no canto (a de antes) 28; os tambores no meio do fundo 46, na frente de lado 18, no fundo de lado 16, na frente no meio 10, na faixa 8; a biruta do lado do pátio 56 e do de fora 49, nas pontas 62 e no terço do meio 43; a cerca dos dois lados 36 e de um 26, num trecho 54 e inteira 8; os lugares do pátio na frente 124 e no fundo 112. Antes (a revisão de 09/10/2026, no Rodovias de verdade, 194 pistas): os postes e os pneus em todas, os tambores em 191 e a biruta em 173, cada peça sempre no mesmo lugar |
| o chão dos aviões | 1.947.525 colunas de núcleo: 1,5% com buraco, a duna cobre 5,4% no deserto e 1,4% fora dele, as trilhas das rodas 11,4% |
| a trilha | um "posto" de 12 × 12 no meio da primeira trilha, nas 158 pistas com mais de uma: a planta escolhe outra (a segunda em 66), sempre longe dele |
| a ordem | as 159 pistas do mundo 11 iguais numa instância nova, com as cidades pedidas noutra ordem; a mesma planta pedida de novo, igual |

Os testes falham de verdade (cada um tem a prova no código): a pista empurrada 150 para o centro da cidade dela (as folgas), o mesmo sítio
montado com H 20 acima das medidas (o chão: a mesma conferência, `chaoNasMedidas`, no sítio estragado; até 09/10/2026 a prova só afirmava
uma desigualdade sempre verdadeira, e não reprovava nada), o lado do pátio trocado (a assinatura da ordem), a chance 5 pontos acima (quem
tem), o hangar de frente para o outro lado (a porta), o hangar do pátio empurrado para fora dele e o do outro lado da pista afastado da
faixa (o lugar do hangar), um pneu em cima de um poste e outro fora do núcleo (a mobília), a cerca em todas as pistas e os tambores sempre
no meio do fundo (a variedade), o lugar do pátio no meio do lote (os lugares), o chão sem a mistura (o degrau), o firme que diz sim em
toda parte (o chão dos aviões) e a primeira trilha passando no posto (a trilha).

### Medido com as chances do dono (na conta, 09/10/2026: "Menos pistas"; o PistasTest e o PlantaDaPistaTest, o mesmo RelevoDeMentira)
A tabela de cima foi medida com as chances de antes (16% e 30%). Com a metade (8% e 15%, a decisão do dono), o sítio de cada cidade
é o mesmo (ele não lê as outras pistas): as pistas de agora são as de antes com o dado abaixo da chance nova, e a outra metade sumiu.

| o quê | medida |
|---|---|
| quem tem (6 mundos, só a chance) | 675 de 8.652 vilas (7,8%; a chance 8%), 101 de 587 metrópoles sem o raio do aeroporto (17,2%; 15%); as chances de antes (o dobro) reprovam as duas contagens |
| uma em cada vinte (o `umaEmCadaVinteCidadesSemAeroporto`, os mundos 11 e 22) | **165 pistas em 3.064 cidades sem aeroporto: 5,4%, 1 em cada 18,6** (de todas as 3.108 cidades, 5,3%); 85 e 80 pistas, **~83 por mundo de 98 × 98 km** (eram 159 e 172, 10,8% das cidades sem aeroporto); a faixa do teste, de 3,5% a 7,5% das cidades sem aeroporto; a prova do teste, pelo sorteio do código (⛑ a revisão de 09/10/2026: era o dobro das pistas de agora, só aritmética, que só reprovaria de 3,5% a 3,75%): as 513 cidades elegíveis com o dado abaixo das chances de antes, vezes os 64,7% das sorteadas de agora que acham lugar, ~332 pistas, 10,8% (fora da faixa; a prova exata, à mão, abaixo: 331). No jogo, a mesma fração: num `/dd pista contar`, cada sorteada e cada pista de antes fica com a chance de 1/2 |
| o sítio | 165 de 255 sorteadas e elegíveis acharam lugar (65%, como antes; 152 vilas e 13 metrópoles), 5 metrópoles com aeroporto sorteadas ficam de fora; as folgas 40: 34, 80: 37, 130: 35, 190: 27, 260: 32; os comprimentos 320: 34, 352: 32, 384: 30, 416: 29, 448: 22, 480: 18 |
| o custo | as medidas do chão cru por pista p50 62, p90 189, a maior 531; os sítios dos dois mundos, 2,0 e 3,2 s (eram 3,8 e 5,1 s) |
| as folgas, o chão e a ordem | as 165 pistas: nenhuma folga violada; o chão nas medidas até 14, no núcleo a 2,4 de H em média, p90 5, o maior 12; as 85 do mundo 11 iguais noutra ordem |
| a planta (as 85 do mundo 11) | 29 hangarzinhos desabados (34%; 35%); a mobília: 61 birutas, 1.928 postes, 363 pneus, 205 tambores, 84 tábuas de estrado; as pistas com cada peça: a biruta 61 (72%), os tambores 50 (59%), a cerca 37 (44%), os pneus 34 (40%), nenhuma em todas; o hangar do outro lado da pista 15; os lugares de avião 85 de hangar, 121 do pátio e 85 na pista; 84 pistas trocam de trilha com um posto no meio da primeira; o chão dos aviões, 1.043.261 colunas de núcleo, 1,5% com buraco |
| as quedas | nos mundos de relevo, 1 lugar de queda recusado por pista (eram 2: a pista do mundo 11 que a queda evitava sumiu, e a queda voltou ao lugar dela); a do mundo 22 ficou (a prova do `aQuedaFogeDasPistasDeTerra`) |

A prova pelo código de produção, à mão (09/10/2026): com as chances de antes no `Pistas` (16% e 30%), o
`umaEmCadaVinteCidadesSemAeroporto` reprova (331 pistas, 10,8% das cidades sem aeroporto: as 159 e 172 de antes, iguais).

### O que o dono decide
- **Quantas: decidido pelo dono em 09/10/2026** ("Menos pistas", vendo a prancha das pistas; [[../design/01-capitulo-1-ambientacao]],
  "As pistas de terra e as quedas vistas pelo dono"): a metade da proposta do agente (a vila 16% e a metrópole sem aeroporto 30%, ~1 em
  cada 10 cidades sem aeroporto, ~160 pistas por mundo de 98 × 98 km, contra ~28 aeroportos), agora a vila **8%** e a metrópole **15%**:
  ~1 em cada 20, ~80 por mundo (o "Medido com as chances do dono", acima). Continuam proposta do agente **o tamanho** (de 320 a 480 de
  comprimento; o roteiro do agente sugeria 400 a 700: ficou abaixo da pista regional, para caber no chão plano perto das cidades) e o
  chão plano o bastante (até 14 de diferença nas medidas).
- O **leito** de cada bioma (a terra grossa com as trilhas de terra, a lama seca, o cascalho, a areia com as trilhas de cascalho), os
  **postes da cerca** (só os postes; o alambrado não, porque a pista corre em qualquer eixo e o alambrado só liga em X e Z) e os
  **pneus** como o marco da beira: a foto decide.
- **A variedade** ("nada com cara de padrão"): cada peça numa parte das pistas (a biruta em 70%, os tambores em 60%, a cerca em 50%, os
  pneus da beira em 40%), o hangarzinho do outro lado da pista em 20% e a porta da trilha na lateral em 35%; se alguma ficou "tão rara
  a ponto de nunca ver" ou frequente demais, a foto decide.

### Onde quebra, e como se percebe
- **Uma pista em cima de uma rodovia, de um trilho ou dentro de uma cidade:** uma folga deixou de ser conferida no `Pistas` (o
  `motivo`); o `PistasTest.asFolgasNuncaSaoVioladas` pega pelas colunas (não pela conta do código).
- **A trilha cortando um posto, ou chegando no meio da rodovia:** os lotes a evitar não chegaram na planta (o `PistasDoMundo`), ou a
  junção deixou de ficar na beira (a 4,5 do eixo); o `PlantaDaPistaTest.aTrilhaFogeDosLotesAEvitar` e o `PistasTest` pegam.
- **Um degrau na beira da pista, ou o chão diferente de um chunk para o outro:** o `alvo` deixou de ser só da conta (a mistura); o
  `oChaoVoltaAoNaturalSemDegrau` pega o degrau.
- **Um tambor ou um poste flutuando, num buraco ou debaixo da areia:** a mobília deixou de passar pelo `livre` da planta; o
  `aMobiliaFicaNoChaoFirmeELivre` pega.
- **Todas as pistas com a mesma mobília, no mesmo lugar** (a cerca e os pneus em todas, os tambores sempre no meio do fundo, o hangar
  sempre no mesmo canto): uma chance da `PlantaDaPista` voltou a 1, ou um lugar deixou de ser sorteado; o
  `PlantaDaPistaTest.nenhumaPecaEmTodasNemSempreNoMesmoLugar` pega (nenhuma peça em todas nem em menos de 15%; nenhum lugar com mais de
  60% das vezes).
- **O hangar do outro lado da pista ilhado** (uma faixa de chão de antes entre ele e a pista): a caixa dele deixou de ficar a 1 da faixa
  (o `Pistas.montar`); o `oHangarFicaNoNucleoComAPortaParaAPista` pega (a margem do lote tem de encostar na faixa).
- **O avião dentro do chão ou no ar na pista:** o `ChaoDaPista` passou a escrever outro topo que o `PlantaDaPista.topo` (o buraco, a duna,
  o monte); mudou um, mude o outro (o mesmo cuidado do aeroporto).
- **A busca lenta (muitas medidas do chão):** o chão do bioma ficou mais acidentado, ou o `DESNIVEL` ficou menor; o "custo" do `PistasTest`
  mostra as medidas por pista, e o `/dd pista contar`, o custo do chão antes e depois.

### O que conferir antes de mexer
- **As constantes** do topo do `Pistas` (quem tem, as medidas, o arranjo do hangar e da porta, as folgas, a trilha, o chão) e da
  `PlantaDaPista` (o desabado, os buracos, as dunas, a mobília e a chance de cada peça, os lugares): proposta do agente. O `ALCANCE`
  do `Pistas` (1.700) cobre o raio, a folga, a faixa, o pátio, a mistura e a trilha; mudou uma medida, refaça a conta do comentário dele.
- **Um canal novo:** dentro de 1400 a 1449, na tabela `Pistas.CANAIS`.
- **A ordem de leitura:** o sítio lê só o nível 0, o 1 e os sítios dos aeroportos; a planta só o sítio e os postos. O aeroporto, a
  ferrovia e as cidades nunca leem as pistas; as quedas (nível 2) leem o sítio, e o sítio nunca lê as quedas (a integração, 09/10/2026).
- **O leito e o chão dos aviões andam juntos:** o `topo()` da planta e o `ChaoDaPista` (o buraco no ar, a cobertura da duna, o monte só no
  deserto).

## Medido

### Na conta (AeroportosTest, 07/10/2026: os mundos do FerroviasTest, com os vulcões e a malha ferroviária)
| o quê | medida |
|---|---|
| quem tem (8 mundos de 98 × 98 km, só a regra) | 1.009 metrópoles, 226 com aeroporto (**22,4%**; a conta: 20,4%; o desvio é ruído da amostra), 115 internacionais (51%) |
| o sítio (3 mundos, 351 metrópoles) | 67 candidatas, **67 com aeroporto (100%)**; 2,2 candidatos recusados por aeroporto; nenhum internacional virou regional |
| a folga até a cidade (160, 240, 320, 400, 480, 560) | 11, 18, 13, 9, 10 e 6 aeroportos |
| por que os candidatos foram recusados (212 candidatos) | rodovia 81, vulcão 45, trilho 14, povoado 3, acesso no vulcão 2, Voronoi 0, o resto do acesso 0 |
| o acesso fora da cidade | p10 215, mediana 400, p90 600, o maior 695 blocos |
| o menor ângulo do acesso até uma rodovia, na borda da cidade | 20,4° (a trava: 20°) |
| os dois aeroportos mais perto | 1.882 blocos entre os centros; nenhum alcance encosta em outro (719 pares) |
| o custo | ~1,1 a 1,3 s por mundo de 98 × 98 km (todos os sítios, com a malha ferroviária que eles leem) |

### Na conta (PlantaDoAeroportoTest e PrediosDoAeroportoTest, 07/10/2026; o chão é de mentira, ondulado)
| o quê | medida |
|---|---|
| 14 aeroportos do mundo 11 | 6 a 15 prédios, 1 a 9 crateras e 49 a 101 objetos cada (59 a 112 antes do ajuste do M4A1, com a carreta e a escada de 1 bloco; 54 a 101 antes do acidente de avião do M4A2e1: o de 49 é o regional com a saída de pista, as luzes do caminho sumidas); 121 lotes, nenhum fora da cerca, colado em outro, na rua, na pista ou na taxiway; 3 com o acidente de avião (08/10/2026) |
| os números | as duas pontas diferem 18 e se leem do pouso (o teste relê os dígitos no mundo pelo lado do piloto) em todos; o piano com 8 faixas (regional) e 12 (internacional) |
| o acesso | chega na porta em H exato; nos 14, a rua do encontro na cidade ficou presa na altura dele, nenhuma já presa por uma rodovia da rede; o perfil é o mesmo pedido em outra ordem (outra instância, a planta da metrópole antes) |
| o acesso pedido primeiro pelo Rodovias | numa instância nova, o `trechosPerto` do chunk da porta antes de tudo: o asfalto na porta em H nos 4 primeiros aeroportos; o controle (o perfil do acesso do sítio pedido antes da planta) sai fora de H nos 4 |
| 8 threads na metrópole com aeroporto | a planta, a sinalização, a lista de rodovias, a planta do aeroporto e os trechos da porta e do centro, cada thread numa ordem: sem "Recursive update" nem trava, a mesma planta em todas, a porta em H, 0,5 s |
| o caído | 33 em 14 aeroportos (os mastros e as birutas): 25 deitados inteiros, 8 cortados pela conta, 416 colunas deitadas, todas firmes e livres pela conta e nenhuma em cima de outro objeto |
| a ordem dos chunks | 385 e 396 chunks embaralhados, numa instância nova: 98.560 e 101.376 colunas iguais (a superfície, a cerca, o alvo, a duna, a cratera, os objetos; desde o M4A2e1, também a marca do acidente, o chão do aeroporto e o dos destroços, o acidente e os lugares de avião) |
| 400 aeroportos sintéticos | a fileira de crateras em 66% (a chance: 70%), a grande em 18% (20%), 4,8 crateras por aeroporto; 296 de 930 hangares grandes desabados (32%; 30%), 42 de 350 torres partidas (12%; 12%); dunas em 30% das faixas fora do deserto e 65% no deserto (a faixa vizinha também conta) |
| os prédios (240 sorteados, com e sem explosão) | nenhuma peça solta (o pátio debaixo das células vazias segura o entulho da ponte caída); a escada da torre chega na cabine em 80 de 80; 100 terminais, hangares e torres do mesmo tamanho: 100 desenhos diferentes de cada (os tanques, 99); 60 terminais internacionais: 43 com uma ponte de pé, 25 com partes queimadas |

### Na conta (PlantaDoAeroportoTest, as juntas em toda parte, 07/10/2026: os postes dos 14 aeroportos do mundo 11)
| o quê | medida |
|---|---|
| os mastros (38 inteiros no plano, 38 tocos, 31 caídos) | 2 inteiros sem o chão firme pela conta (não nascem): 36 de pé, 36 coroas, 13 de uma barra e 23 de duas: 59 cruzes, 118 pontas, 85 luminárias penduradas e 33 abraçadeiras vazias (a luminária caiu); nenhuma luminária no teto |
| os caídos (31 mastros e 2 birutas) | o toco no pé com as lascas para a queda; 32 pés partidos (um caído não coube deitado: só o toco) e 361 canos no chão firme da conta; 23 com a luminária caída na ponta (os deitados inteiros), 10 sem ela |
| os outros postes | 20 birutas de pé (o cano reto com a biruta em cima) e 2 caídas; 96 luzes de aproximação inteiras e 26 quebradas (o toco no alto); ao todo, 97 tocos com as lascas e nenhum cano cortado reto |
| a cerca | 659 postes partidos com as lascas (o trecho só com os tocos) e 5.861 inteiros |
| o chunk de cada peça | vê o objeto (o alcance da coroa); nenhuma peça em cima da de outro objeto |

O teste falha de verdade (provado em 07/10/2026): com a luminária da coroa no teto, "a luminária solta" em todos os mastros
inteiros.

### Na conta (NoAeroportoTest, 07/10/2026: os veículos do pátio, nos mundos do ComposicoesTest)
| o quê | medida |
|---|---|
| os modelos (1 bloco = 1 m) | o caminhão da escada 7,50 x 2,50 m, a cabine 1,88 m; o trator 2,75 x 1,38 m; a carreta 3,38 x 1,63 m, o estrado a 0,59 m |
| a escada (a conta do jogo pelo .bbmodel) | a plataforma a 2,51 m abaixada, 3,40 m com a lança a 8,26 graus (a porta), 3,79 m no máximo do lugar (12 graus); a frente dela a 3,95 m do meio do caminhão, erguida; o piso de nível em todas |
| 24 aeroportos (1,9 a 2,8 s) | 129 posições, 59 com veículos (46%; sorteadas 65%: o resto não coube); 131 veículos: 77 carretas, 35 caminhões da escada, 19 tratores; as cenas: a escada na porta 16 (13 erguidas a 3,4 m), parada 19, 29 filas (88 veículos, 50 engates conferidos), 8 soltos; 10 tombados, 46 com o pneu furado, 18 sem as rodas (medido de novo depois da revisão do ajuste do M4A1, 07/10/2026: o deslize do bloco do meio, a tombada da fila de través e o sorteio dos montes de malas mudam os sorteios seguintes; antes, 135 veículos e 515 pares) |
| nada se encosta | 481 pares conferidos, nenhum a menos de 0,3; nenhum pedaço fora do pátio, num lote, na mobília ou abaixo do pavimento; todos com uma célula na coluna do meio (o bloco que desenha) |
| a haste do cilindro (a conta do jogo pelo .bbmodel) | 50 poses de 0 a 12 graus (as duas hastes): o pé ao menos 2,27 px dentro da camisa, o eixo pela boca dela, a folga de lado de 0,22 px |
| as filas | 29 filas, 50 engates; os meios no passo do engate ao longo da fila, também com uma tombada (8 pares) |
| 150 aeroportos sintéticos (o chão plano, o sítio do PlantaDoAeroportoTest; 0,6 s) | 1.092 veículos, 93 tombados, 239 filas; carretas tombadas no meio da fila: 32 ao longo do eixo e 7 de través (com o código de antes da revisão, o teste reprova: a tombada da fila de través ficava 0,9 fora do passo); nada encostado, tudo no pátio livre, todos com uma célula na coluna do meio |
| as malas (6.000 sorteios) | 25% das carretas; as sete combinações dos três montes (de 203 a 246 cada); duas seguidas com malas, a mesma arrumação em 15% |
| a ordem dos chunks | outro mundo, o pátio pedido chunk a chunk numa ordem embaralhada: os mesmos veículos |

### Na conta (AcidenteDoAeroportoTest, 08/10/2026: o acidente de avião e a aviação geral, M4A2e1)
Os 400 sítios sintéticos do PlantaDoAeroportoTest (num mundo vazio, o chão plano; Random(23)) e os 14 aeroportos do mundo 11
(com as rodovias e a ferrovia). As tolerâncias das proporções são de 3 desvios padrão (a crítica do M4A2, 14: com ~200 sítios por
classe, ±3 pontos reprovaria ao mudar qualquer sorteio).

| o quê | medida |
|---|---|
| quem tem | regional 61 de 205 (29,8%; a chance, 30%), internacional 90 de 195 (46,2%; 40%, a 1,8 desvio padrão); nenhum acidente sorteado sem lugar |
| os tipos | a saída 50, a queda 42, na pista 59 (33, 28 e 39%; o plano, 35, 25 e 40) |
| o fogo | a saída 7 de 50, a queda 27 de 42, na pista 19 de 59 |
| os portes | regional: teco-teco 11, turbo-hélice 23, jato regional 15, jato médio 12; internacional: jato largo 47, jato médio 43 |
| na pista, com a fileira de crateras | 26 de 47 começam numa cratera |
| o caminho | 184 blocos em média |
| o corredor | nenhuma coluna do núcleo em lote, rua, taxiway ou cerca do fundo; saem da cerca as 50 saídas e as 42 quedas (e 1 saída do mundo 11), nenhum na pista; a mais longe a 55,5 da cerca (o teto, 60); com o natural a 8 de H, degrau de no máximo 2 na borda; do lado da cerca, o chão é a mistura de sempre |
| o destroço principal (o centro do fogo; desde a revisão de 08/10/2026) | no caminho em todos: o fim na saída, de 75 a 95% dele na queda e na pista; na pista, 60 de 61 na terra, fora de todo pavimento (com o código de antes, a revisão mediu 69 de 425 no pavimento, em 3.000 sítios sintéticos), e 1 no caminho reto, na pista (o jato largo do mundo 11 que começa numa cratera) |
| o que o acidente muda (contra a mesma planta sem ele) | no caminho, 497 luzes de borda quebradas e 329 sumidas; de aproximação, 52 quebradas, 26 caídas e 40 sumidas; 12 birutas caídas; 4.284 colunas de cerca a menos (o rombo, em todas as 92 que atravessam a cerca, a até o rasgo da travessia); 30 lugares da pista e 7 de fora da pista tirados; fora do corredor, nada mais muda (os prédios, as crateras, a mobília, a superfície, a cerca, os lugares) |
| sem atravessar a cerca (o chão cru 26 acima de H além das pontas; desde a revisão de 08/10/2026) | 60 saídas e quedas, todas do lado de dentro (a ponta de fora reprova), nenhum rombo novo e a cerca igual; a regra de antes (a meia largura mais o rasgo) abriria o rombo em 43 delas |
| a marca (as colunas, nos 151 acidentes e os 3 do mundo 11) | 81.852 de risco e 72.730 de fuligem no pavimento, 26.018 de chão queimado na terra; o sulco: 27.414 de fundo 1, 24.135 de fundo 2 e 19.677 de terra jogada (o acidente na pista mais na terra desde a revisão) |
| o chão dos destroços (40 sintéticos, numa grade de 3) | 1.425.121 colunas firmes; 6.773 com o monte da duna possível (nenhuma firme), 3.735 delas só na hipótese do deserto (olhar um bioma só erraria) |
| a aviação geral | 86 de 205 regionais com hangarzinhos (42%; a chance, 40%), 529 hangarzinhos, 517 lugares (98%: os outros, sem 5 x 5 de chão livre no pátio); o nariz para o hangarzinho 259, para a taxiway 258 |
| o nariz da posição (100 sintéticos e o mundo 11) | 200 na barra de parada, 395 remotas (4 antes da faixa das pontes de embarque) |
| a ordem dos chunks | 211.996 colunas iguais em 6 aeroportos com o acidente, numa instância pedida em ordem e noutra chunk a chunk embaralhada (a marca, a superfície, a cerca, o alvo, o chão do aeroporto, o dos destroços); a prova, o mesmo sítio com outra semente: 5.207 colunas diferentes |
| o custo (o menor de 3 rodadas, média de 40 plantas) | a planta com o acidente de 0,3 a 1,2 ms, sem ele de 0,06 a 0,2 ms (o acidente, ~1 ms a mais; o teto do teste, 3 ms); antes da revisão de 08/10/2026, de 3 a 7 ms e de 0,8 a 1,8 ms: o `pertoDeRua` media a curva inteira de cada rua em cada ponto do corredor (agora pula a rua cuja caixa não pega a coluna: a mesma resposta). Mais de 0 a 6 medidas do chão cru (até 3 por tentativa que sai da cerca; ~2 ms cada no jogo) |
| o mundo 11 | 3 de 14 aeroportos com o acidente: na pista (jato largo, a partir da cratera), na pista (jato médio, com fogo) e a saída (jato regional) |

Os testes falham de verdade (provado em 08/10/2026): sem o estado forçado das luzes, "a luz de borda inteira no caminho"; sem o
rombo, "a cerca no caminho do acidente"; sem o sulco no `firmeEmH`, "o sulco firme em H"; e na primeira rodada, a borda do
corredor que saía pelo lado da cerca do fundo e a aviação geral que pedia o pátio inteiro livre (só 48% dos hangarzinhos com o
lugar). Na revisão (08/10/2026), com o código de antes: com o v do fim só na faixa (sem olhar o destroço principal), "o destroço
principal no pavimento (ASFALTO)"; com o rombo de antes, "um rombo sem o corredor atravessar a cerca"; com o `pertoDeRua` de antes,
"o acidente custa demais: 5,0 ms a mais por planta". Cada teste tem também a prova dele, no código (a contagem contra a chance 15
pontos acima, uma coluna de lote, uma luz inteira, o lugar 15 blocos para a taxiway, o primeiro toque visto no pavimento, a regra
de antes do rombo, outra semente na ordem dos chunks), menos o do custo, provado só à mão (acima).

### Na conta (PrediosDoAeroportoTest, 18/10/2026: a parte 3 do terminal, a frente 1R)
40 terminais sorteados: 913 células de esteira (149 quinas curvas), 956 células da fileira do check-in que viraram ar, 107 números pintados
(cada um no ar, colado numa parede firme); na regra de antes, o mesmo desenho célula a célula, menos a fileira, o anel e o poste da ilha.

### O custo da primeira visita (na conta, contando as medidas do chão cru; ~2,1 ms cada no jogo)
| o quê | medida |
|---|---|
| H do internacional | 119 a 133 medidas (**~0,25 a 0,28 s**) e ~1 ms de conta (~2 ms antes da revisão do M4A2e1, 08/10/2026: o `pertoDeRua`) |
| H do regional | 65 a 70 medidas (**~0,14 a 0,15 s**) |
| o perfil do acesso (o greide) | 52 a 86 medidas (**~0,11 a 0,18 s**) |
| a primeira visita a uma metrópole com aeroporto | +0,25 a 0,46 s sobre os 5,4 s da planta dela (o acesso entra na planta, e a planta do aeroporto vem junto), mais o sítio (a malha ferroviária perto, que a ferrovia já calcularia) |

A medida do jogo sai do `/dd aeroporto contar` (o custo antes e depois, e o tempo), rodado logo depois de criar o mundo.

### No jogo
Ainda não: as fotos e o desvio do chão cru até H no relevo de verdade (o `desvio_do_chao` do `/dd aeroporto contar`;
o estudo estimou 5,5 blocos em média no mapa m1g) vêm na rodada de integração.
Sem jogo, o PreviaDoAeroportoTest desenha um regional e um internacional vistos de cima (um pixel por bloco: o
pavimento, as pinturas, os lotes, as ruas, o acesso, as crateras e a mobília) na pasta da variável DEVILSDEN_PREVIAS:
é para o agente conferir a planta; quem aprova é a foto no jogo. O roteiro proposto para a rodada (o mundo novo, o mapa, a contagem e 21 fotos): `mods/dev/roteiros/m4a1d-aeroporto.txt`.

## As quedas de avião fora do aeroporto (M4A2f, 09/10/2026; QuedasDoMundo e ChaoDaQueda)

O pedido do dono do M4A2 (o texto fiel em [[../design/01-capitulo-1-ambientacao]]): os aviões com a "literal destruição deles, onde as
partes ficarão espalhadas pelo ambiente". Em 08/10/2026, a pergunta P3 do plano do M4A2: "Sim, dentro e fora": os destroços na linha de
aproximação (em ~15% dos aeroportos) e quedas raras no ermo, longe de tudo. O plano é o `docs/design/estudos/m4a2/plano.md` (5 e 8.3,
"M4A2f"), com a crítica (7 e 19) e o estudo da destruição (`docs/design/estudos/m4a2/estudo-destruicao.md`, 4.2: H1 e H2; 6.1 a 6.5; 7).
Esta parte das Ruínas diz onde caiu e prepara o chão; quem põe o avião e os destroços é o mod Carros ([[13-os-avioes]], "Os aviões
caídos fora dos aeroportos"). ⚑ Os números são proposta do agente.

### Como funciona
- **Onde** (`QuedasDoMundo`, no pacote estrada, guardado no `Rodovias`: o campo quedas):

  | | H1, a aproximação | H2, o ermo |
  |---|---|---|
  | quem tem | 15% dos aeroportos | uma grade própria de 8.192 × 8.192 com **41%** (~1 queda achada a cada **170 km²** na média; ⚑ o dono, 09/10/2026: "Mais comuns" e, à trava de coerência, "~1 a cada 170 km²"; desde a junção com o contorno irregular do assento, 10/10/2026, medido ~1 a cada 173 km² no ermo vazio dos testes e 181 nos três mundos de relevo, "Medido", a junção; o estudo, 13%, ~1 sorteada a cada 516 km²; o dobro, 26%, aplicado antes da resposta, ~1 achada a cada ~270 km²) |
  | o destroço principal | no prolongamento do eixo da pista, de 400 a 3.000 da cabeceira (o quadrado do sorteio: mais perto mais vezes), a até ±150 do eixo, nas 8 primeiras tentativas; nas seguintes (desde 09/10/2026), a faixa abre aos poucos, até 7.000 da cabeceira na última e, de lado, num **cone**: a lateral até 0,15 da distância, entre ±150 e ±600 (no morro, a linha inteira fica no mesmo relevo). Nenhum lugar fica mais torto que o canto da faixa do estudo (150 de lado a 400: 20,6 graus do eixo), e depois de 1.000 da cabeceira, a até 8,5 graus (⛑ a revisão de 09/10/2026: a primeira versão abria ±600 em qualquer distância, até 56 graus do eixo, o campo correndo ao lado do aeroporto; e ia só até 5.000) | dentro da célula, a 800 da borda dela (duas quedas de células vizinhas nunca se encostam) |
  | a direção | pousando (para a pista, 65%) ou decolando (para fora), até 25 graus torta | qualquer uma |
  | a família (o porte) | a do acidente da planta do aeroporto: o regional, o teco-teco 15%, o turbo-hélice 34%, o jato regional 25%, o médio 26%; o internacional, o médio e o largo, meio a meio | qualquer uma, os jatos grandes mais raros: o teco-teco 25%, o bimotor 20%, o turbo-hélice 20%, o jato regional 15%, o médio 13%, o largo 7% |
  | as tentativas | 48 lugares (eram 8 até 09/10/2026: a ponta, a distância, o lado, o rumo; 32 na primeira versão da regra dos assentos), cada um com os sorteios dele | 48 lugares na célula (eram 8; depois 32) |

- **Os tipos** (os quatro do estudo; acumulados na H1 50/75/90 e na H2 45/65/80): a **queda inteira** (o campo de destroços ao longo do
  caminho, por porte de 40 a 90 no teco-teco a 250 a 450 no jato largo, mais 50 no ermo para os jatos médio e largo; o destroço
  principal de 75 a 95% dele; o sulco só no começo, de 20 a 45%), a **barriga** (o pouso de barriga: o sulco de 30 a 200 pelo porte, o
  avião partido no fim dele), o **nariz** cravado (o buraco do nariz no destroço principal; o resto espalhado atrás, num caminho de 20 a
  50) e a **cauda** de pé (o que caiu do céu: a cauda no meio de um caminho de 20 a 60, e de 1 a 2 craterinhas, uma atrás e às vezes
  uma à frente). Os pequenos (o teco-teco e o bimotor) não têm a deriva à parte: a cauda deles vira o nariz cravado. O fogo: a queda
  inteira 60%, a barriga 35%, o nariz 50%, a cauda 25%; o raio, de 5 a 25 pelo porte na queda e na barriga, de 5 a 10 nos outros.
- **O núcleo** (a forma: o caminho com os discos de raio w0 no começo e w1 no fim e tudo entre eles; a distância a ele é exata): tudo o
  que o mod Carros põe fica nele. A meia largura cresce com o espalhamento do campo de destroços (a queda inteira: de 24 + um quarto da
  meia envergadura no começo a isso mais 0,2 do caminho no fim); a barriga, a meia envergadura + 14 a + 16; o nariz e a cauda, 26 + um
  quarto da meia envergadura. Em volta, a **borda** de 12 (a volta ao chão de antes).
- **Longe de quê** (o estudo, 6.4; da beira da borda até a coisa):

  | | rodovia e acesso | trilho | reserva | vila ou metrópole | ruína | aeroporto | vulcão | outra queda | pista de terra (desde a integração) |
  |---|---|---|---|---|---|---|---|---|---|
  | H1 | 64 | 40 + a folga dele | 30 | raio + 200 | raio + 60 | o próprio: o alcance + 16; os outros: + 300 | 640 | 64 (a H1 de semente menor) | 64 |
  | H2 | 200 | 150 + a folga | 64 | raio + 200 | raio + 60 | o alcance + 300 | 640 | 300 (toda H1 perto) | 200 |

  O posto de gasolina (a até ~50 do meio da rodovia), as placas e os carros da rodovia ficam fora pela distância dela; os acessos do
  metrô, as estações e a rotatória, pela da cidade. A queda do teco-teco "perto de uma vila" do estudo (10% da H2) não entrou: o dono
  pediu as quedas do ermo "longe de tudo", e os teco-tecos perto das cidades são da pista de terra (a parte g).
- **A pista de terra** (a integração do M4A2f e g, 09/10/2026; ⚑ proposta do agente): da beira do chão da queda até o chão da pista
  (o núcleo: a faixa, o pátio e o lote do hangarzinho, mais a mistura de 16) e até cada trilha candidata dela (a reta da porta do pátio
  até a beira da rodovia), 64 na H1 e 200 na H2, como a rodovia: a pista tem os teco-tecos, o hangarzinho e a trilha. A conta
  (`pertoDaPista`): o caminho da queda a cada 2 blocos, com a meia largura do núcleo ali, contra a distância exata até o núcleo da pista
  (`Pistas.Sitio.distanciaAoNucleo`) e até cada trilha, mais 2. É a última conferência do `motivo` (o motivo "pista" na contagem): o
  sítio de uma pista que ninguém pediu ainda mede o chão cru, uma vez por pista (o `Pistas` é o do `PistasDoMundo`: guardado uma vez só).
- **As luzes de aproximação** ficam todas dentro do alcance da planta (até 150 ou 300 além da cabeceira, + 2, + a mistura de 48), e a
  H1 inteira (o núcleo e a borda) fica 16 além dele: nenhuma luz cai, e o chão da planta (a mistura, o corredor do acidente) não muda.
  Os acidentes da própria planta continuam no corredor dela, a até 60 da cerca (a crítica, 7).
- **O chão** (`ChaoDaQueda`, o passo do `Estrada.place` logo depois do `ChaoDoAeroporto.aplainar`, só nas colunas do chunk): no núcleo,
  a **superfície planejada**, o chão cru suavizado (a interpolação bilinear dos nós de uma grade de 16 medidos uma vez: o `alvoLiso`):
  o campo de destroços SEGUE O CHÃO. Desde 09/10/2026, a **regra dos assentos** (`QuedasDoMundo.Regra.ASSENTOS`; ⚑ proposta do agente,
  a trava de coerência: a medida do jogo desmentiu a regra do estudo, "O que o dono decide"): só o **assento** do destroço principal fica
  plano (`segmentoDoAssento`): o disco do tonel da asa na queda inteira (de raio 12 no teco-teco a 20 no jato largo), o avião partido da
  barriga (a meia envergadura mais 2 de raio, e ao longo do avião o meio comprimento mais 10), o buraco do nariz e a seção que sai dele
  (de 10 a 14) e o disco da cauda de pé (de 12 a 19). Desde as fotos do jogo de 09/10/2026 (o mundo teste_m4u; ⚑ proposta do agente),
  essa é a forma de BASE, e o **contorno é irregular** (`QuedasDoMundo.Contorno`): as fotos mostravam o assento um disco perfeito e os
  degraus da volta em anéis concêntricos, uma plataforma redonda de obra vista de cima (a cauda de pé do jato regional em (−22.972,
  2.322) e a do jato médio em (1.620, −1.620)). Agora, em volta do centro do assento (o meio do segmento) e a partir do rumo da queda, o
  raio da beira é o de base vezes um ruído BAIXO do ângulo: os harmônicos de **2 a 6** (`PRIMEIRO_HARMONICO` e `HARMONICO_MAIOR`), cada
  um com o peso de meio a 1 e a fase pela semente da queda (o canal 1618), a soma levada de 0 a 1 e elevada ao **quadrado** (os altos
  viram lobos, e o resto fica perto da base), o raio de base vezes de 1 a **1,45** (`IRREGULAR_DO_ASSENTO`, nunca menor); alongado
  para trás ao longo do caminho nos tipos que deslizam (a queda inteira até 1,3, a barriga até 1,2 e o nariz até 1,15, por onde o
  avião veio); e um **lobo de lado** no nariz (de 8 a 16%) e na cauda (de 12 a 25%), a terra que a seção empurrou caindo
  (`LOBO_DO_ASSENTO`). O harmônico 1 ficou de fora: r = R + a·cos(θ + φ) é o mesmo círculo com o centro deslocado (⛑ a revisão de
  09/10/2026: a primeira versão, os harmônicos de 1 a 4 com o peso dividido por k e a amplitude de 0,25, deixava a cauda e o nariz num
  círculo deslocado, a 0,2 a 0,5 bloco da forma regular mais perto; "Medido", o contorno). A largura da volta também muda com o ângulo
  (outros harmônicos de 2 a 6: de 12 a 16,8 sem o perfil, abaixo). As fases ficam longe de 0 e 180 graus: a beira nunca é simétrica
  em volta do rumo (o espelho do disco, da cápsula, da elipse). A beira só cresce porque, em volta do raio de base (de 0,85 a 1,25
  dele, com a volta de 7,2 a 16,8), as cenas do mod Carros cabiam pior ("Medido", o contorno). **O perfil da volta** (⛑ a segunda
  revisão de 09/10/2026, a trava de coerência: este doc dizia "a distância entre um degrau e o outro varia em volta", e a medida
  desmentiu; ⚑ proposta do agente): com o smoothstep do mesmo k = d / largura em todo ângulo, o degrau j de um chão plano 5 acima
  ficava na beira mais k_j vezes a largura, a beira empurrada para fora por uma fração quase constante, e os 5 degraus ficavam
  aninhados e quase paralelos (o espaçamento entre vizinhos variando só de 7% a 10% em volta: uma plataforma em degraus com o contorno
  de um blob). Agora o k de cada coluna passa pelo **viés do ângulo** (`Contorno.perfil` e `viesEm`: o viés de Schlick de 0,25 a 0,75,
  outros harmônicos de 2 a 6; num ângulo a subida fica perto da beira, noutro perto do campo; `VIES_DA_VOLTA`, 0,25) e pelo **ruído da
  coluna** (`ruidoDaVolta`: o ruído de valor nos nós de 32 blocos, pela semente da queda, vezes 0,2 × k(1 − k): pela coluna, não pelo
  ângulo; `RUIDO_DA_VOLTA` e `PASSO_DO_RUIDO`), e a volta **alarga onde o viés junta os degraus** (`maisIngreme`: até ~1,6 vez, a volta
  de 12 a ~27), para o viés não deixar a subida mais íngreme que o smoothstep na largura sem ele. A mistura (`Assento.mistura`) sobe
  sempre ao longo do raio, fica entre o nível e o campo e vale 0 na beira e 1 no fim; o ruído deixa a subida até ~15% mais íngreme em
  poucos pontos ("Medido", o contorno). É a mesma conta para o `ChaoDaQueda` e para o mod Carros (o `alvoLiso`). O chão cru do 1.20.1
  sai da densidade interpolada em **células de 4 × 4
  colunas** (`QuedasDoMundo.CELULA_DO_GERADOR`), e o de cada coluna nunca fica acima do canto mais alto da célula dela
  ([[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]): o nível do assento é o meio entre o mais alto e o mais baixo do chão cru
  nos cantos de cada célula com uma coluna no assento, e a queda só serve se nenhum canto fica a mais de **4** do nível (o corte e o
  aterro de **cada coluna** do assento até 4: a regra do estudo, a grade "variar ≤ 8", agora só debaixo do destroço principal), nenhum
  nó da **volta** (os 12 blocos além do assento, a mistura smoothstep até o chão suavizado; desde o contorno, de 12 a ~27 pelo ângulo,
  e a mistura pelo perfil da volta) a mais de **6** do nível, nenhuma coluna da
  volta, no chão da queda, a mais de **6** dos cantos da célula dela (o corte e o aterro de cada coluna da volta até 6), e dois nós
  vizinhos do caminho, um deles a até 16 do núcleo e não os dois no assento, diferem até **8** (o campo desce ou sobe a encosta, mas
  não um penhasco). ⛑ 09/10/2026, a revisão: a primeira versão media o assento numa grade de 8 e a volta só nos nós de 16, e o par de
  um nó do assento com um de fora não entrava no degrau; o limite valia só nos pontos medidos, e no relevo dos testes uma coluna do
  assento chegava a 6 (286 colunas acima de 4). O assento é medido primeiro (os cantos da grade de 16 e de 8 antes dos de 4) e cada nó
  é conferido assim que é medido (o que reprova cedo mede pouco); os motivos "chao_assento", "chao_volta" e "chao_degrau" dizem qual
  pedaço recusou. A **regra do estudo** (`Regra.ESTUDO`: os nós do núcleo inteiro variando até 8 e o degrau de 6, com 8 lugares), a do
  jogo até 09/10/2026, ficou só para a medida da calibração ([[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]). **O limite do
  corte e do aterro, por coluna:** no assento, **4**; na volta, **6** (os dois pelos cantos das células, conferidos no lugar: um teto de
  verdade, a menos de uma caverna que abre na superfície, um buraco a tapar como as ravinas); desde a segunda medida do jogo (09/10/2026;
  ⚑ proposta do agente), no **campo** (o resto do núcleo e a borda), **3** (`QuedasDoMundo.TETO_DO_CAMPO`): a superfície é o chão
  suavizado dos nós de 16 onde ele fica a até 3 do chão cru da coluna, e o chão cru da coluna mais ou menos 3 onde não fica (o campo
  deita no chão de verdade: sobe a crista que os nós de 16 não veem; a volta vai do nível do assento a esse campo). Quem diz sem medir a
  coluna são os cantos da célula dela ([[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]): se o suavizado fica a até 3 do canto
  mais alto e do mais baixo, a coluna serve; senão, ela é medida (`Superficie.campo`). Os cantos e as colunas são medidos **sob
  demanda** e guardados na queda (o `ChaoCru`: a primeira vez que o `ChaoDaQueda` ou o mod Carros pedem a coluna; é o chão cru do
  gerador, sem depender do mundo nem da ordem dos chunks). A boca de uma caverna (a coluna abaixo do canto mais baixo da célula) é
  buraco a tapar, como as ravinas: o teto conta do canto, e o campo não desce para dentro dela. Antes (a regra dos assentos sem o teto
  do campo, `Regra.ASSENTOS_SEM_TETO`, agora só a medida), o campo era a interpolação dos nós de 16, sem teto por coluna: no jogo, um
  campo cortou 14 ("Medido no jogo", a regra dos assentos). Por que 3 e não 2: a célula só dispensa a medida da coluna se os cantos
  variam até 6 (com o 2, até 4: numa encosta de meio bloco por bloco, quase toda coluna seria medida; o "Medido"). O sulco e as
  craterinhas vão por cima (até 2 abaixo da superfície), e o buraco do nariz (2 ou 3) fica no assento. O `/dd aviao quedas ... corte` e
  o `/dd aviao contar` medem, de cada queda, o piso e o teto de cada pedaço, o assento, a volta e o campo (o `corteNasCelulas`). O
  aterro do bioma até a superfície, o corte com o "derrubar" das árvores, o que o gerador cavou tapado; na borda, a volta ao chão de
  antes (smoothstep, da superfície com o teto), sem as árvores. Por cima, a
  **marca**: o sulco (o fundo
  de 1 ou 2 de terra revirada, a terra jogada dos lados em 70% da beira: a regra do sulco do acidente da planta), o **buraco do nariz** (o fundo plano de 2, ou 3 no nariz mais inclinado que 27,5 graus, do comprimento
  da seção do nariz, de 6 no teco-teco a 12 no jato largo, mais até 2, e a meia largura de 3,5 a 5; a terra jogada em volta em 75%), as
  craterinhas da cauda (a tigela de raio 2,5 a 4 e fundura 1 ou 2; a terra jogada na beira em 60%) e o `CHAO_QUEIMADO` no círculo do
  fogo (a beira de 0,7 a 1,25 do raio, pelo ruído). O mod Carros lê o topo de cada coluna do núcleo pela mesma conta (o `topo` da
  queda); o bioma não muda a altura, só o bloco.
- **A ordem de leitura** (o estudo, 7): o nível 2, ao lado da planta do aeroporto, e nunca uma planta. Lê os povoados (as vilas, as
  metrópoles, as ruínas, as rodovias), a ferrovia (os trilhos e as reservas), os sítios dos aeroportos (`Aeroportos`: a geometria, o
  alcance e o acesso; nunca o perfil do acesso), desde a integração os sítios das pistas de terra (`Pistas.sitio`, o nível 1,5; a pista
  nunca lê as quedas) e os vulcões; a H1 de um aeroporto lê as H1 dos aeroportos de semente menor, e a H2 lê as H1 perto (a H1 nunca
  lê a H2). Quem a lê: o `ChaoDaQueda` e o mod Carros. Guardado ("get, calcular fora, putIfAbsent"), e as
  quedas perto de cada região de 256, como os aeroportos.
- **Os sorteios:** os sais próprios (`SAL_APROXIMACAO`, pela semente do aeroporto; `SAL_ERMO`, pela célula), nos canais 1600 a 1618 (o
  1618, `C_ASSENTO`, desde o contorno irregular: os pesos e as fases da queda e, desde a revisão, o lado e o tamanho do lobo; desde a
  segunda revisão, depois deles, os do viés do perfil da volta e a semente do ruído da coluna: 49 índices no mesmo canal, os 33 de antes
  sem mudar; o rumo é o do lugar),
  e os ruídos de coluna 1640 a 1642 (o sulco, a fuligem, a terra revirada), na tabela `QuedasDoMundo.CANAIS`: a faixa 1600-1649 estava
  livre (os aeroportos usam 1300-1399, a rotatória 1500-1549); o teste confere os pares e que nenhum canal é de outra tabela das Ruínas.
  O que é da queda (o tipo, o porte, o caminho, o fogo, o sulco, o nariz, as craterinhas) sai antes dos lugares, e cada lugar tem os
  sorteios dele: a sequência não muda se um lugar não serve.
- **As fotos:** o "ir" das cenas queda, ermo, campo, barriga, cravado, cauda_de_pe, desde a integração queimada (a queda com fogo),
  desde a regra dos assentos jato (o jato regional, o médio e o largo) e, desde a revisão, jato_ermo (o jato do ermo: no roteiro
  m4a2-fg, o lugar A, do ermo, nunca é a H1 do lugar B) do `/dd aviao`; o `/dd aviao contar`, que diz também as quedas (desde
  09/10/2026, com as sorteadas da caixa por porte e por tipo); e o **`/dd aviao quedas RAIO NOME [corte]`** (09/10/2026: as quedas
  SORTEADAS a até 64.000 blocos sem visitar nada, só o chão cru, por porte, por tipo e por lugar, com os motivos de cada lugar recusado;
  no relevo dos testes, a caixa de raio 32.000 pede ~10.800 medidas do chão cru das quedas e ~600 das pistas de terra, ~23 s, e o
  "corte" mais ~14.500, ~29 s, desde a junção das quantidades do dono com o contorno irregular do assento, 10/10/2026; na caixa do
  roteiro, a do mundo da semente 20261003, ~15.400, ~1.000, ~33 s e ~23.500, ~47 s; com ~1 queda a cada 170 km² no ermo e o assento
  redondo, ~10.200, ~600, ~21 s e ~18.200, ~36 s; com o dobro das quedas no ermo
  e a metade das pistas, ~7.100, ~300, ~15 s e ~12.100, ~24 s; antes das quantidades do dono, ~4.500, ~800, ~11 s e ~8.200, ~16 s)
  ([[05-ferramentas-de-teste]]; o roteiro `mods/dev/roteiros/m4a2f-quedas.txt`, num mundo novo; o das
  quedas e das pistas de terra juntas, `mods/dev/roteiros/m4a2-fg.txt`). Duas medidas do chão de cada queda, diferentes: o
  **"corte_aterro"** (em toda queda, pela conta: `QuedasDoMundo.corteNasCelulas`, desde a revisão de 09/10/2026: o chão cru nos cantos
  das células de 4 com uma coluna no chão da queda e as colunas que eles não certificam, ~2 ms cada: o chão inteiro, ~1.270 medidas
  por queda no relevo dos testes (desde a junção de 10/10/2026: o assento maior e a volta mais larga já foram medidos na conferência
  do lugar e ficam guardados; com ~1 queda a cada 170 km² e o assento redondo, ~1.390; com o dobro, ~1.420, e com a
  chance do estudo, ~1.540: a mistura do teste ganha quedas do ermo, de aviões menores), 1 a cada ~19,3 colunas, ~2,5 s, do teco-teco
  ~420 ao jato largo ~2.970, ~6 s, na thread do servidor;
  o que o jogo já mediu da queda, guardado, não conta de novo; o
  "maior_nos_cantos", um PISO do maior de cada coluna, e o "teto_por_coluna", o TETO, o maior que uma coluna pode ter; desde a segunda
  medida do jogo, 09/10/2026, os dois de cada PEDAÇO, o "assento", a "volta" e o "campo", cada um com o "teto_da_regra", 4, 6 e 3, e o
  chão inteiro, o núcleo e a borda; antes, só o núcleo, os pedaços juntos; antes da revisão, a cada 4 e a cada 8 fora dos cantos, só um
  piso) é o tamanho da terraplenagem; o **"chao_no_mundo"** (só nos chunks carregados) só confere que o mundo bate com a conta (o que o
  ChaoDaQueda escreveu é o que o mod Carros lê), e não mede o corte nem o aterro.

### Medido no jogo (09/10/2026, a regra do estudo; o mundo teste_m4s, a semente 20261003; o integrador rodou o roteiro m4a2-fg)
- O `/dd aviao contar 16000` na origem (as quedas da área explorada): 8 sorteadas, **3 achadas, 5 sem lugar (63%)**; 60 lugares
  tentados, recusados pelo chão 34 (de longe o maior), a rodovia 8, o vulcão 5, a ruína 5, o povoado 4, a pista 1. As achadas: no ermo,
  a queda inteira de teco-teco (o caminho de 41 e de 52); o corte ou aterro, a média 0,41 e o maior 14 (uma coluna).
- As buscas do `/dd aviao ir` (a até 32.000 blocos): da origem, só 4 H2, todas de teco-teco (2 quedas inteiras, 2 narizes), nenhuma
  barriga, nenhuma cauda, nenhuma H1; de (64.000, 0), (0, 64.000) e (−64.000, 0), nenhuma barriga, nenhuma cauda de pé e nenhuma H1. O
  esperado pela conta do chão suave: ~6 H2 em volta da origem e ~18 em volta dos pontos longe, ~4 barrigas, ~2 caudas e ~3 H1.
- A leitura: no relevo de verdade, o corredor de 100 a 450 blocos dos aviões maiores quase nunca passa na regra do estudo (o cru da
  grade de 16 do corredor variando até 8, e o degrau de 6), e as quedas fora dos aeroportos seriam quase só de teco-teco; o pedido do
  dono (08/10/2026) é a destruição dos aviões de todos os tipos, as partes espalhadas pelo ambiente. Os números do "Medido" de antes
  vinham do chão de mentira suave, que achava lugar para todas (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]).
- As fotos dessa rodada: a queda inteira de teco-teco em (2.260, 6.866), a do "corte_aterro" maior 14, vista de lado, é uma **vala
  estreita de paredes de pedra em degrau** ao lado do avião: parece uma obra, e não uma queda (o dono: nada com cara de padrão; o campo
  de uma queda fica no chão de verdade).

### Medido no jogo (09/10/2026, a regra dos assentos, antes do teto do campo; o mundo teste_m4t, a semente 20261003; o roteiro m4a2-fg)
- O `/dd aviao quedas 32000 m4a2fg_quedas corte`: **15 sorteadas, 12 achadas**; no ermo, 12 de 14; por porte, o teco-teco 8 de 8, o
  bimotor 2 de 2, o jato médio 1 de 1, o jato regional 1 de 2 (a sem lugar é a H1, a única sorteada na caixa: 18 lugares recusados
  pela ruína) e o turbo-hélice 0 de 2.
- O corte e o aterro (o `corteNasCelulas`, o núcleo, os pedaços juntos): **uma queda inteira de teco-teco**, o destroço principal em
  (28.982, −22.227) (o assento de raio 12, o nível 69), com o **"maior_nos_cantos" 14 e o "teto_por_coluna" 15** (a média 0,74); todas
  as outras até 6 nos cantos (até 8 por coluna). O assento fica até 4 e a volta até 6 pela conferência do lugar: o 14 é do CAMPO, o
  resto do núcleo, que seguia a interpolação dos nós de 16 sem teto por coluna (o relevo do gerador entre os nós, uma crista ou um vale
  estreito, entrava inteiro: a vala das fotos do teste_m4s).
- A correção: o teto do campo (3 em cada coluna, "Como funciona", "O chão"). O que o `/dd aviao quedas 32000 NOME corte` deve dizer
  agora (no teste_m4t mesmo: a conta só lê o chão cru, sem gerar chunk): as mesmas 12 de 15 achadas (a conferência do lugar só mudou na
  volta, e no relevo dos testes nenhum lugar mudou) e, no "corte_aterro" da caixa e de cada achada, o **"assento" até 4 e 4, a "volta"
  até 6 e 6 e o "campo" até 3 e 3** (o "maior_nos_cantos" e o "teto_por_coluna" de cada pedaço; o "teto_da_regra" ao lado), o teco-teco
  de (28.982, −22.227) também. As fotos pedem um mundo novo (as quedas só nascem em chunk novo; o roteiro m4a2-fg passou para o teste_m4u).

### Medido no jogo (09/10/2026, o teto do campo; o mundo teste_m4u, a semente 20261003; o roteiro m4a2-fg)
- O `/dd aviao quedas 32000 ... corte`: **12 de 15 sorteadas achadas**, e cada pedaço do chão de cada achada no teto dele (o assento
  até 4, a volta até 6, o campo até 3).
- As fotos (`m4a2fg5_*`, na pasta das capturas do jogo) mostraram dois defeitos, corrigidos na conta no mesmo dia (⚑ proposta do
  agente; as fotos de novo decidem):
  - **o assento redondo**: o assento do destroço principal, um disco perfeito, e os degraus da volta smoothstep em anéis
    concêntricos, uma plataforma redonda de obra, sobretudo vista de cima (a cauda de pé do jato regional em (−22.972, 2.322), um
    círculo com anéis em volta da cauda; a do jato médio em (1.620, −1.620)). A correção: o contorno irregular ("Como funciona", "O
    chão"; "Medido", o contorno);
  - **uma seção de pé como um poste**: na queda inteira do teco-teco de 2 tonéis em (28.982, −22.227), a asa inteira do teco-teco de pé,
    ~15 blocos na foto (na conta, a asa de pé dá 11,5: a envergadura dela, 11). É das cenas do mod Carros ([[13-os-avioes]], "As seções soltas ficam deitadas").
- ⛑ A revisão do mesmo dia (a trava de coerência: a medida desmentiu o que a primeira correção afirmava): o assento da primeira versão
  do contorno ainda era um círculo, só que deslocado (o harmônico 1 só translada), e na conta mais seções soltas ficavam de pé ou na
  ponta de uma haste (a deriva em T do turbo-hélice de lado, com o profundor de pé, ~7,3 blocos; a cabine e a cauda dos pequenos de
  lado). As duas correções foram refeitas ("Medido", o contorno; [[13-os-avioes]], "Medido", as seções soltas); as fotos de novo decidem.
- ⛑ A segunda revisão do mesmo dia (a trava de coerência de novo: o que a revisão afirmava, a medida desmentiu): os degraus da volta
  continuavam ANÉIS, só que com a forma de um blob (o mesmo k em todo ângulo: aninhados e quase paralelos, o espaçamento variando de
  7% a 10% em volta; o contorno dizia "um anel não repete o outro"), e as seções soltas deitadas ainda ficavam equilibradas numa ponta
  pelo ruído do giro (a cabine do teco-teco virada na ponta de uma haste, as caudas viradas em pé sobre a deriva). As correções: o
  perfil da volta ("Como funciona", "O chão"; "Medido", o contorno) e a seção solta acomodada ([[13-os-avioes]], "As seções soltas
  ficam deitadas"); as fotos de novo decidem.
- ⛑ A terceira revisão do mesmo dia (a trava de coerência: o doc 13 chamava de limite conhecido de 2,9% das soltas, e era ~1 de cada 6
  quedas com soltas): a seção solta acomodada num chão plano e posta no lugar pelo ponto mais baixo ficava, num degrau, encostada só na
  beira do de cima, o resto no ar sobre o de baixo (a asa inteira do teco-teco ~0,75 acima do terraço). A correção é do mod Carros: a
  seção apoiada no chão de verdade, deitada sobre o degrau quando não para no plano ([[13-os-avioes]], "As seções soltas ficam
  deitadas"); o chão das Ruínas não mudou.

### Medido (na conta, QuedasDoMundoTest, 09/10/2026: a regra dos assentos depois da revisão, e o teto do campo; o chão é o de RELEVO, calibrado pelo jogo, e o suave de antes ao lado)
Os mundos do FerroviasTest (11, 22 e 33: 98,3 × 98,3 km cada, 9.664 km², com os vulcões, a malha ferroviária, os aeroportos e as
pistas de terra) e um mundo vazio (sem povoados nem vulcões: as chances), desde 09/10/2026 no **chão de relevo** (o `RelevoDeMentira`,
o mesmo do terminal e das pistas de terra); o chão suave de antes (o do FerroviasTest) só na comparação, dito em cada linha. Refeito na
revisão de 09/10/2026 (o assento e a volta conferidos em cada coluna, nas células do gerador; o degrau com o par do assento; 48 lugares;
a faixa da H1 até 7.000, no cone de 0,15).

| o quê | medida |
|---|---|
| a calibração (o `oChaoDasQuedasEDoJogo`: a regra do estudo, a do jogo até a medida, com os 8 lugares dela) | nos três mundos de relevo, 63 sorteadas e 24 achadas: **39 sem lugar (62%; no jogo, 5 de 8, 63%)**, e o chão recusou **181 de 356 lugares (51%; no jogo, 34 de 57, 60%)**, conferido numa faixa de 3 desvios do jogo (de 40% a 79%); no mundo vazio de relevo (40 × 40 células e 600 aeroportos), 154 de 298 sem lugar (52%), o teco-teco achando lugar em 76% e os jatos médio e largo em 33%. No **chão suave**, a mesma regra acha lugar para as 298 (0 sem lugar), e no mundo 11 suave o chão recusa 0 de 16 lugares: o teste falha se o chão dos testes ficar suave de novo. ⛑ A revisão de 09/10/2026: a parte do chão era conferida no mundo vazio, onde só o chão e a planta recusam (1.404 de 1.466, 96%, em qualquer chão que reprove algo): quase não falhava; agora é nos mundos com os povoados |
| a regra dos assentos no relevo, o ermo (o mundo vazio, 60 × 60 células) | 472 sorteadas, **456 achadas (96,6%)**; por porte: o teco-teco 123 de 129 (95%), o bimotor 75 de 78 (96%), o turbo-hélice 87 de 90 (97%), o jato regional 77 de 78 (99%), o médio 55 de 58 (95%), o largo 39 de 39; por tipo: a queda inteira 213 de 224 (95%), a barriga 86 de 89 (97%), o nariz 108 de 110 (98%), a cauda 49 de 49; a fração de cada porte nas achadas a até 0,4 ponto da fração nas sorteadas. Com o teto do campo (a segunda medida do jogo), os mesmos números: nenhum lugar mudou |
| a regra dos assentos no relevo, a aproximação (3.000 aeroportos sintéticos) | 428 sorteadas, **390 achadas (91,1%)**; por porte: o jato largo 102 de 112 (91%), o médio 144 de 163 (88%), o regional 62 de 67 (93%), o teco-teco 21 de 22 (95%), o turbo-hélice 61 de 64 (95%); por tipo: a queda inteira 194 de 214 (91%), a barriga 104 de 117 (89%), o nariz 56 de 59 (95%), a cauda 36 de 38 (95%); a fração nas achadas a até 1,2 ponto da nas sorteadas; com o teto do campo, os mesmos. A linha da pista fica num relevo só: com o assento em cada coluna, 32 lugares e a faixa até 5.000, 86,2% (a barriga 81%, o jato largo 83%); com 48 e até 5.000, 87,6% (a barriga 84%); com 64 e até 5.000, 88,6% (o médio 85%); o cone de 0,2 em vez de 0,15 dá o mesmo (390). A primeira versão (o assento na grade de 8, 32 lugares, ±600): 374 (87,4%) |
| a regra do estudo no relevo (os mesmos sorteios) | o ermo 256 de 472 (54%: o jato largo 31%, o médio 33%, o regional 40%, o teco-teco 78%; a queda inteira 38%); a aproximação 127 de 428 (30%: o jato largo 21%; a queda inteira 10%) |
| o chão suave (as duas regras) | todas acham lugar: 472 e 428 |
| os mundos de relevo (a regra dos assentos) | 63 sorteadas e 60 achadas (95%): 7 na aproximação (de 67 aeroportos: 10,4%) e 53 no ermo (1 a cada 547 km²); os lugares recusados: o chão 197 (o assento 168, a volta 3, o degrau 26), a ruína 43, o vulcão 41, a rodovia 39, o povoado 33, o aeroporto 9, o trilho 7, a pista de terra 2 |
| os mundos no chão suave (a regra dos assentos; o `osMundosNoChaoSuave`) | 63 sorteadas e 63 achadas: 8 na aproximação (11,9% de 67 aeroportos) e 55 no ermo (1 a cada 527 km²; com a regra do estudo, 54: a do mundo 22 que ficava sem lugar acha com os lugares a mais); o corte ou aterro até 1; 24.246 medidas do chão cru nos três (eram 11.830: os cantos das células); longe de tudo, nenhuma abaixo do exigido, a menor sobra: a ruína 6,6, a rodovia 64,7, o povoado 112,3, o vulcão 114,5, o chão da pista de terra 128,9, o trilho 169,3, a trilha da pista 236,3, a própria planta 264,5 |
| os chãos de mentira (o ermo de 20 × 20 células, 50 sorteadas; o `quantasAchamLugarEmChaosMaisAsperos`) | a regra dos assentos: o suave 50, o ondulado 50, os morrotes 50, os morros 50 (107 lugares recusados pelo chão) e o relevo 49; o corte ou aterro (numa grade de 2) até 1, 3, 4, 5 e 4 (a média 0,02 a 0,82; a primeira versão, até 1, 3, 4, 7 e 6). A regra do estudo: 50, 46, 50, 1 e 27, até 1, 1, 3, 2 e 2. No chão áspero (morros de 25 a cada ~190), nenhuma nas duas |
| a superfície, coluna a coluna (250 quedas no relevo: 150 do ermo, 40 da aproximação e as dos mundos; desde o teto do campo, o chão inteiro, o núcleo e a borda) | **no assento, o maior 4** (a média 1,04; 228.639 colunas, nenhuma acima de 4), **na volta, o maior 4** (a média 0,76; 423.567 colunas, nenhuma acima de 6), **no campo, o maior 3** (a média 0,26; 6.118.557 colunas, nenhuma acima de 3; antes do teto, só o núcleo: o maior 3, a média 0,25, 4.452.483 colunas); a primeira versão (o assento na grade de 8), no assento 6 (286 colunas acima de 4) e na volta 6. Pela conta daqui (o `regraDosAssentos`), os cantos das células do assento a até 4 do nível, os nós da volta a até 6, cada coluna da volta a até 6 dos cantos da célula dela, o degrau do caminho até 8 (com o par do assento) e a superfície a até 1 dos nós de 16 fora do assento; 39.503 colunas marcadas, numa grade de 2 |
| o teto de cada coluna (o `oCorteDeCadaColunaTemTeto`: o chão nas células do gerador, o `RelevoDeMentira.nasCelulas`; o ermo de 30 × 30 células e 300 aeroportos sintéticos, 167 quedas) | coluna a coluna, no chão inteiro: no assento, o maior 4 (o teto 4); na volta, 5 (o teto 6); no campo, 3 (o teto 3); o maior de verdade de cada pedaço de cada queda entre o piso e o teto do `corteNasCelulas`. A regra de antes (o campo sem teto, as mesmas 167 quedas) dá no campo também 3: o relevo dos testes é liso abaixo da oitava de 32 e **não mostra o 14 do jogo** (a trava de coerência: o relevo foi calibrado pelas contagens de lugar, não pelo relevo entre os nós de 16); no **relevo serrilhado** (o `RelevoDeMentira.serrilhado`, os dentes das serras de 48 e 16 blocos, nas células; NÃO calibrado pelo jogo, só mais áspero), 165 quedas, a do jogo no campo 3 e a de antes **6** (505 colunas acima de 3; o assento e a volta iguais nas duas) |
| o caso do jogo (o `oCampoDeitaNoChaoDeVerdadeNaCrista`: no relevo nas células, uma crista de 14 nos cantos da linha x = 16k + 8, entre os nós de 16, no campo de 8 quedas inteiras do ermo, longe do assento e da volta) | o lugar e o assento iguais nas duas regras; a regra de antes, **a vala de 15** em todas (o piso do campo no `corteNasCelulas`, 15); a do jogo, **o campo a até 3 em cada coluna** (o teto do corte, 3): ele sobe a crista. A boca de caverna de 20 ao lado da crista (as duas colunas de fora dos cantos): o campo a até 3 do canto mais baixo, e o corte do campo até 3 |
| a escolha de recusar o lugar (impressa no `oCorteDeCadaColunaTemTeto`, a regra de antes) | no relevo nas células, 9 de 167 quedas com uma coluna do campo que os cantos não garantem até 3 (0 com um canto além de 3); no serrilhado, 15 e 5 de 165 |
| o custo do teto do campo (o `oTetoDoCampoEOCusto`: as 167 quedas do relevo e as 165 do serrilhado, chunk a chunk) | a conferência do lugar, **524 medidas por queda sorteada** (a regra de antes, 518: +1%, as colunas da volta que os cantos não certificam); o chão inteiro de cada queda achada, **~1.540 medidas** (1 a cada 17,6 colunas; **~3 s no jogo**, espalhados pelos chunks dela), do teco-teco ~530 ao jato largo ~3.160; o pior chunk **41 medidas (~80 ms)**; no serrilhado, 516 e 510, ~1.570 e o pior chunk 126 (~250 ms). Com o teto 2 (medido para comparar): a conferência 554 (+7%), o chão inteiro ~1.570, o pior chunk 140 (~280 ms); no serrilhado, ~1.660 e 192 (~380 ms). O plano das cenas do mod Carros pede ~130 por queda (do mesmo chão cru guardado: entram nas do chão inteiro), até ~680 num jato largo, de uma vez: o chunk que monta o plano paga ~146 em média e **até ~695 (~1,4 s)**, no serrilhado até ~905 (~1,8 s) (a revisão de 09/10/2026, o `oChunkQueMontaOPlanoPagaAsMedidasDele` do QuedasTest) |
| longe de tudo (60 quedas dos mundos de relevo; a conta do teste, da beira do chão da queda, contra o mundo inteiro) | nenhuma abaixo do exigido; a menor sobra: a ruína 6,6, a rodovia 68,4, o vulcão 81,2, o povoado 112,3, a trilha da pista 160,0, o chão da pista de terra 313,6, a própria planta 670,5, o trilho 719,1, a reserva 933,2, o acesso 1.147,3, outro aeroporto 1.496,5 |
| a pista de terra (o `aQuedaFogeDasPistasDeTerra`) | sem as pistas (a regra de antes da integração), 2 quedas dos mundos de relevo cairiam perto de uma (no mundo 11, a 11,0 do chão dela; no 22, em cima: 0,0); com as pistas, as duas vão para o lugar seguinte. A conta `pertoDaPista` contra a distância de verdade: 658 formas perto, todas pegas, e 231 longe, nenhuma; com a folga 20 menor, 111 escapam |
| a H1 e a planta (67: as 7 dos mundos e 60 sintéticas, com a planta inteira) | a menor distância ao alcance da planta 29,5 (o exigido 16); nenhuma luz de aproximação a menos de 16; pousando 51, decolando 25; 9 de 76 além da faixa do estudo, todas no cone; **a mais torta a 12,4 graus do eixo** (o canto da faixa do estudo, 20,6; a primeira versão, ±600 em qualquer distância, deixava 12 de 74 além da faixa e até 56 graus) |
| as chances (o mundo vazio de relevo) | o ermo: 472 sorteadas de 3.600 células (13,1%); os tipos das achadas 213/86/108/49 (o esperado 45/20/24/11%), o fogo em 226 (o esperado 224,1); a aproximação: 85 de 600 (14,2%). No suave, as 472 acham lugar, e os tipos e o fogo são os de antes (224/89/110/49, o fogo em 238: o sorteio sai antes do lugar) |
| a ordem dos chunks | 969 chunks iguais (6 quedas do mundo 11), numa instância nova com os chunks embaralhados |
| o custo | por queda sorteada, no relevo: **~490 medidas do chão cru no ermo e ~710 na aproximação** (~1,0 e ~1,4 s no jogo, a ~2 ms cada; a primeira versão, ~200 e ~330; a regra do estudo, ~150 e ~170; no suave, a dos assentos ~340 e ~480); mais ~1.540 do chão inteiro de cada queda achada (o teto do campo, sob demanda: a linha acima); nos mundos de relevo, 8.229 a 11.982 medidas por mundo na conferência (~16 a 24 s espalhados pela exploração) e mais 1.118 a 2.664 dos sítios das pistas de terra perto; a conta, ~0,5 s por mundo |
| o `/dd aviao quedas 32000` (o `asSorteadasDaCaixaEOCusto`: a caixa de 64 × 64 km no meio do mundo 11, numa instância nova) | 9 sorteadas, 9 achadas; 4.486 medidas do chão cru das quedas e 790 dos sítios das pistas de terra (**~11 s no jogo**; antes do teto do campo, 4.405); a conta, 0,12 s. Com o "corte" (o `corteNasCelulas` das 9, desde o teto do campo no chão inteiro): 8.241 medidas (**~16 s**; antes, só o núcleo, 7.528), o piso 4 e o teto 5; **por pedaço, o assento 4 e 4 (a regra, 4), a volta 4 e 5 (6), o campo 2 e 3 (3)**; a amostra a cada 8 da primeira versão, 1.646 medidas (~3 s), o maior 4. A caixa do mundo inteiro dá as mesmas achadas que a conta do mundo |

Os testes falham de verdade (as provas no código): a regra do estudo no chão suave não dá a ordem do jogo (a calibração), e no mundo 11
suave a parte do chão sai da faixa do jogo; a regra do estudo no relevo reprova o "todo porte acha lugar"; um morro de 12 debaixo do
assento e um degrau de 12 no caminho reprovam a regra dos assentos pela conta daqui; um morrote de 9 num canto da grade de 4 que a de 8
não vê tira a queda do lugar (o "chao_assento"), e uma coluna 20 acima no meio de uma célula do assento passa do teto; o lugar a 400 da
cabeceira e 600 de lado fica fora do cone; o degrau de 8 + 1 em cada um dos quatro vizinhos do nó reprova, o de 8 não, o par com um nó
no assento e o outro fora conta, os dois no assento não;
a caixa de metade do mundo dá menos sorteadas; e as de antes: a contagem do ermo contra a chance 15 pontos acima, a queda de mentira no
meio de uma rodovia, de um trilho, de uma reserva, de um acesso, de um aeroporto, de uma pista de terra e da trilha dela, a conta da
pista com a folga 20 menor, a queda na cabeceira de um aeroporto, o chão cru 5 acima (a terraplenagem, também pelo `corteEAterro`), o
fogo conferido contra outro raio, o degrau nos quatro lados do nó da regra do estudo e a tabela de canais com um par repetido. E pelo
código de produção, à mão (09/10/2026): sem a conferência do degrau no `medirComAssento`, a conta daqui (`regraDosAssentos`) reprova
635 pares (o degrau de 9 e 10 no caminho); com o assento aceitando 6 a mais, reprova 16 pontos (o assento a 5 do chão cru). E na
revisão: com o assento medido de novo só na grade de 8 e sem a volta coluna a coluna (a primeira versão), a conta daqui reprova 72
(os cantos do assento a 5 do nível) e o `oCorteDeCadaColunaTemTeto` acha 49 colunas do assento cortadas ou aterradas 5. E no teto
do campo (09/10/2026, a segunda medida do jogo): a regra de antes (`Regra.ASSENTOS_SEM_TETO`, o campo sem teto) na crista de 14 entre
os nós de 16 cava a vala de 15 nas 8 quedas e o `corteNasCelulas` dela vê 15 no campo; no relevo serrilhado, ela passa do teto do
campo em 505 colunas (até 6); e, à mão, o campo sem o `Math.max` do canto mais baixo desce na boca de caverna (72, o canto mais baixo
78: o `oCampoDeitaNoChaoDeVerdadeNaCrista` reprova).

### Medido com o dobro das quedas no ermo (na conta, QuedasDoMundoTest, 09/10/2026: a decisão do dono; o chão de RELEVO, calibrado pelo jogo)
A tabela de cima foi medida com a chance de 13%. Com 26% (o dobro, a decisão do dono; ⛑ no mesmo dia, a resposta dele à trava de
coerência levou a 41%: a seção seguinte), as sorteadas de antes continuam sorteadas, com
os mesmos sorteios (o dado da célula abaixo de 13%), e as novas são as células de 13% a 26%; a H1, as regras do chão e as distâncias
não mudaram. Com a metade das pistas de terra (a mesma decisão), a queda que fugia de uma pista que sumiu volta ao lugar dela.

| o quê | medida |
|---|---|
| os mundos de relevo (o `oDobroDasQuedasNoErmo`: os 3 mundos, 432 células, 28.991 km²) | **115 sorteadas no ermo (26,6%; a chance 26%) e 109 achadas (94,8%): 1 a cada 266 km²**; as de antes (o dado abaixo de 13%): 55 sorteadas e 53 achadas, 1 a cada 547 km², as mesmas da tabela de cima; por porte, as achadas de cada sorteada: o teco-teco 27 de 29, o bimotor 20 de 20, o turbo-hélice 21 de 22, o jato regional 21 de 22, o médio 11 de 13, o largo 9 de 9. A aproximação não mudou (7 de 67 aeroportos). A faixa do teste, de 200 a 360 km² por achada, não segue a constante (as de antes, 547, reprovam) |
| **o que o jogo deve mostrar** por 4.096 km² (a caixa do `/dd aviao quedas 32000`: 61 células do ermo) | **~15,9 sorteadas no ermo e ~15 achadas, 1 a cada ~270 km²** (eram ~7,9 e ~7,6); nos mundos de relevo, 15,4 achadas por 4.096 km². No teste_m4t (o jogo mediu 14 sorteadas e 12 achadas no ermo da caixa, mais que as ~8 da chance de antes), as 14 continuam e entram ~7,5 novas (as 50 células sem queda, cada uma com a chance de 0,13 / 0,87): **~21 a 22 sorteadas e ~19 achadas, 1 a cada ~220 km²**. Os ~170 km² da opção do dono, na média, pediriam ~42% das células |
| o mundo vazio de relevo (60 × 60 células) | 941 sorteadas (26,1%) e 910 achadas (96,7%; eram 472 e 456); por porte, de 95% a 99% (o jato largo 80 de 81, o médio 115 de 120, o teco-teco 236 de 242); por tipo, de 96% a 98% (a barriga 179 de 183, a queda inteira 409 de 428); os tipos e o fogo nas chances (o fogo em 446, o esperado 445,8) |
| longe de tudo (116 quedas dos mundos de relevo) | nenhuma abaixo do exigido; a menor sobra: o povoado 5,4, a ruína 6,6, a rodovia 9,5, o vulcão 9,6, o trilho 156,1, a trilha da pista 160,0, o chão da pista de terra 313,6 |
| a superfície e o teto de cada coluna (306 quedas; o `oCorteDeCadaColunaTemTeto`, 286 no relevo e 284 no serrilhado) | o assento até 4, a volta até 5, o campo até 3: nenhuma coluna além do teto; no serrilhado, a regra de antes (o campo sem teto) até 7 (1.389 colunas além de 3) |
| a calibração (a regra do estudo nos mundos de relevo) | o chão recusou 369 de 687 lugares (54%; no jogo, 60%: dentro da faixa de 40% a 79%) |
| o custo | a conferência do lugar, ~490 medidas por queda sorteada; o chão inteiro de cada queda achada, ~1.420 (o pior chunk 41); nos mundos de relevo, de 15.197 a 24.389 medidas por mundo na conferência (eram 8.229 a 11.982: ~30 a 49 s espalhados pela exploração de 98 × 98 km) e de 734 a 3.225 dos sítios das pistas de terra; a conta, ~1 s por mundo |
| o `/dd aviao quedas 32000` (o mundo 11) | 17 sorteadas e 16 achadas (eram 9 e 9); 7.090 medidas das quedas e 312 dos sítios das pistas (**~15 s**; eram 4.486 e 790, ~11 s); com o "corte", mais 12.106 (**~24 s**; eram 8.241, ~16 s); por pedaço, o assento 4, a volta 5 e o campo 3, como antes |
| a ordem dos chunks | 952 chunks iguais (6 quedas do mundo 11) |

A prova pelo código de produção, à mão (09/10/2026): com a chance de antes (13%), o `oDobroDasQuedasNoErmo` reprova (55 sorteadas e 53
achadas, 1 a cada 547 km²: as de antes, iguais; por 4.096 km², ~7,9 sorteadas e ~7,6 achadas).

### Medido com ~1 queda a cada 170 km² no ermo (na conta, QuedasDoMundoTest, 09/10/2026: a decisão do dono; o chão de RELEVO, calibrado pelo jogo)
As tabelas de cima foram medidas com a chance do estudo (13%) e com o dobro (26%). À trava de coerência, o dono respondeu "~1 a cada
170 km²" (vale o número, na média; [[../design/01-capitulo-1-ambientacao]], "As pistas de terra e as quedas vistas pelo dono"). A
chance que dá ~170 km² por queda ACHADA, na média: a célula tem 67,1 km², e no relevo dos testes ~96,5% das sorteadas acham lugar
(a curva abaixo), 67,1 / (170 × 0,965) = **0,41**. Os ~42% da pergunta usavam os 94,8% dos mundos de relevo com o dobro, uma amostra
pequena (as células de 13% a 26% deles acharam lugar menos: 56 de 60). A célula de 8.192, a margem de 800 (uma queda por célula), as
distâncias, a H1 (15%), os portes, os tipos e os sais não mudaram: as sorteadas de antes continuam, com os mesmos sorteios, e as novas
são as células de 26% a 41%. Uma queda por célula não impede os 170 km² (o teto, todas as células sorteadas, seria ~1 achada a cada
~70 km²), e a margem segura o espaçamento: o chão de uma queda vai a até ~520 do destroço principal (a queda inteira de um jato médio
ou largo no ermo: 95% de um caminho de 500 atrás dele, mais a meia largura de 33 e a borda), e duas quedas de células vizinhas ficam a
pelo menos ~560 uma da outra (o exigido entre elas, 300: o `entreElas` confere).

| o quê | medida |
|---|---|
| os mundos de relevo (o `umaQuedaACada170Km2NoErmo`, que era o `oDobroDasQuedasNoErmo`: os 3 mundos, 432 células, 28.991 km²) | **171 sorteadas no ermo (39,6%; a chance 41%) e 165 achadas (96,5%): 1 a cada 176 km²** (os três mundos sortearam 0,6 desvio abaixo da chance; o mundo vazio, abaixo, dá 170); por mundo, 55, 54 e 56 achadas (1 a cada 176, 179 e 173 km²); as de antes continuam: o dado abaixo de 13%, 55 sorteadas e 53 achadas (547 km²), e abaixo de 26%, 115 e 109 (266 km²), as das tabelas de cima; as novas (de 26% a 41%), 56 sorteadas e 56 achadas; por porte, as achadas de cada sorteada: o teco-teco 43 de 45, o bimotor 33 de 33, o turbo-hélice 30 de 31, o jato regional 29 de 30, o médio 17 de 19, o largo 13 de 13. A aproximação não mudou (7 de 67 aeroportos). A faixa do teste, **de 145 a 200 km² por achada**, não segue a constante (as de antes, 547 e 266, reprovam) |
| **o que o jogo deve mostrar** por 4.096 km² (a caixa do `/dd aviao quedas 32000`: 61 células do ermo) | **~25 sorteadas no ermo e ~24 achadas, 1 a cada ~170 km²** (eram ~15,9 e ~15 com o dobro, ~7,9 e ~7,6 com a chance do estudo); nos mundos de relevo, 23,3 achadas por 4.096 km². O sorteio varia de uma caixa a outra: o desvio, ~4 (a 2 desvios, de ~17 a ~33 achadas). No **teste_m4u** (a semente 20261003, a do teste_m4t: o jogo mediu ali 14 sorteadas e 12 achadas no ermo da caixa com 13%, mais que as ~8 da chance; a caixa pega as 64 células com o meio nela), as 14 continuam e entram ~16 novas (as 50 células sem queda, cada uma com a chance de 0,28 / 0,87 = 0,32; o desvio, 3,3): **~30 ± 3 sorteadas no ermo (a 2 desvios, de 24 a 37)**; as achadas dependem do chão do jogo: com os 86% do ermo do teste_m4t (12 de 14 acharam lugar), **~26**, e com os 96,5% do relevo dos testes, ~27,5 (1 a cada ~150 a 160 km²); a 2 desvios, **de ~20 a ~34 achadas** (a conta à mão, 09/10/2026: a binomial das 50 células). Um resultado dentro dessas faixas é o sorteio, não a trava de coerência; com a H1 da caixa (sorteada e sem lugar no teste_m4t), uma sorteada a mais, ~31 |
| a curva (à mão, 09/10/2026: a chance em 60% uma vez, e cada célula com o dado dela; a H2 não lê outra H2, e a H1 nunca lê a H2, então o lugar de cada célula não depende da chance) | 1 achada a cada, nos mundos de relevo e no mundo vazio: com 38%, 189 e 185 km²; 40%, 180 e 175; **41%, 176 e 170**; 42%, 173 e 166; 43%, 169 e 162; 44%, 163 e 158; 50%, 145 e 142. A fração que acha lugar, de 96% a 97% em toda faixa do dado (até 60%: 246 de 254 nos mundos de relevo e 2.040 de 2.118 no vazio) |
| o mundo vazio de relevo (60 × 60 células) | 1.464 sorteadas (40,7%) e 1.417 achadas (96,8%): **1 a cada 170 km²** (eram 941 e 910 com o dobro, 472 e 456 antes); por porte, de 95% a 98% (o teco-teco 361 de 368, o bimotor 292 de 299, o turbo-hélice 260 de 270, o jato regional 212 de 222, o médio 181 de 190, o largo 111 de 115); por tipo, de 96% a 98% (a queda inteira 648 de 676, a barriga 276 de 283, o nariz 344 de 353, a cauda 149 de 152); os tipos e o fogo nas chances (o fogo em 697, o esperado 694,7) |
| longe de tudo (172 quedas dos mundos de relevo) | nenhuma abaixo do exigido, nem entre elas; a menor sobra, a mesma de antes: o povoado 5,4, a ruína 6,6, a rodovia 9,5, o vulcão 9,6, o trilho 156,1, a trilha da pista 160,0, o chão da pista de terra 313,6 |
| a superfície e o teto de cada coluna (362 quedas; o `oCorteDeCadaColunaTemTeto`, 413 no relevo e 411 no serrilhado) | o assento até 4, a volta até 5, o campo até 3: nenhuma coluna além do teto; no serrilhado, a regra de antes (o campo sem teto) até 7 (1.480 colunas além de 3) |
| a calibração (a regra do estudo nos mundos de relevo) | o chão recusou 531 de 1.009 lugares (53%; no jogo, 60%: dentro da faixa de 40% a 79%) |
| o custo | a conferência do lugar, ~480 medidas por queda sorteada (476 no ermo vazio); o chão inteiro de cada queda achada, **~1.390** (1.386 nas 413 do relevo, 1 a cada 17,7 colunas, ~2,8 s; o teco-teco ~510, o jato largo ~3.140; o pior chunk 65, ~130 ms; no serrilhado, 1.407 e 139, ~280 ms): por 4.096 km² explorados, ~24 quedas, **~33.000 medidas (~67 s espalhados pelos chunks delas**; com o dobro, ~21.000, ~43 s; com a chance do estudo, ~11.700, ~23 s); nos mundos de relevo, **de 22.825 a 34.461 medidas por mundo na conferência** (eram 15.197 a 24.389 com o dobro e 8.224 a 11.982 com a chance do estudo: **~46 a 69 s** espalhados pela exploração de 98 × 98 km) e de 1.273 a 4.727 dos sítios das pistas de terra (eram 734 a 3.225); a conta, ~1,5 s por mundo |
| o `/dd aviao quedas 32000` (o mundo 11, o `asSorteadasDaCaixaEOCusto`) | 24 sorteadas e 23 achadas (eram 17 e 16 com o dobro, 9 e 9 antes); 10.168 medidas das quedas e 574 dos sítios das pistas (**~21 s**; eram 7.090 e 312, ~15 s); com o "corte", mais 18.235 (**~36 s**; eram 12.106, ~24 s); por pedaço, o assento 4 e 4, a volta 4 e 5 e o campo 2 e 3, como antes; a conta, 0,13 s |
| a ordem dos chunks | 978 chunks iguais (6 quedas do mundo 11) |

A prova pelo código de produção, à mão (09/10/2026): com a chance do estudo (13%) e com o dobro (26%) no `QuedasDoMundo.CHANCE_ERMO`,
o `umaQuedaACada170Km2NoErmo` reprova na faixa do dono: 1 achada a cada 547 km² (55 sorteadas e 53 achadas) e a cada 266 km² (115 e
109), fora da faixa de 145 a 200 (a conta das sorteadas, que segue a constante, passa nas duas: a falha é a faixa).

### Medido (na conta, QuedasDoMundoTest, 09/10/2026: o contorno irregular do assento, depois das fotos do teste_m4u; refeito na revisão do mesmo dia)
O mesmo teste, com o contorno ("Como funciona", "O chão"); o assento redondo de antes ficou na `Regra.ASSENTOS_REDONDOS`, só a medida.
Os números de antes do contorno são os da tabela acima. ⛑ A revisão de 09/10/2026 (a trava de coerência): a primeira versão deste
contorno (os harmônicos de 1 a 4, o peso dividido por k, a beira de 1 a 1,25 vezes o raio de base) e o teste dela (o espelho em volta
do rumo e o maior raio sobre o menor, os dois medidos a partir do centro do segmento) diziam "nem disco nem anéis concêntricos", e a
medida desmentiu: o harmônico 1, o mais pesado, só desloca o disco, e a beira da cauda ficava a 0,2 a 0,4 bloco da forma regular mais
perto (um círculo deslocado de lado passava no teste). A medida de agora é a distância à FORMA REGULAR MAIS PERTO (o círculo, a elipse
e a cápsula de centro, eixo e medidas livres; o rms em 72 raios: `desvioDaFormaRegular`), na beira e nos 5 degraus da volta num chão
plano 5 acima do nível (o caso das fotos).

| o quê | medida |
|---|---|
| o contorno (o `oAssentoNaoERedondoNemAVoltaFazAneis`: o ermo de 30 × 30 células e 300 aeroportos sintéticos, 167 quedas) | a beira à forma regular mais perto: **a cauda de 1,08 a 2,08 blocos (a mediana 1,52, 9,4% do raio de base)**, a queda inteira de 1,02 a 2,38 (1,49; 10,2%), o nariz de 0,96 a 2,02 (1,41; 12,7%), a barriga de 0,92 a 4,78 (2,31; 12,1%); ao círculo mais perto (a medida da revisão), a cauda de 1,41 a 2,82 (a mediana 1,83: ~12% numa cauda de raio 15). O degrau mais regular da volta: a cauda de 1,06 a 2,13 da forma regular (de 1,40 a 2,89 do círculo), a queda inteira de 0,83 a 2,38, o nariz de 0,99 a 2,03, a barriga de 0,94 a 4,74. O limite do teste (⚑ proposta do agente): a beira ao menos o maior de 0,75 bloco e 5% do raio de base, cada degrau ao menos o maior de 0,75 e 3% (a largura da volta, sorteada à parte, às vezes desfaz um pouco a beira nos degraus de fora), a mediana de cada tipo ao menos 8%. O espelho em volta do rumo: a beira de 0,081 a 0,194, a volta de 0,068 a 0,159 (o limite, 0,015). A beira de 1 a 1,77 vezes o raio de base na cauda, 1,88 na queda inteira, 2,87 no nariz e 2,33 na barriga (o alongado e o lobo); a volta de 12 a 16,8. **As provas: o assento redondo de antes, 0 em todas (o teste reprova as 167); um círculo perfeito deslocado 1,5 bloco de lado, 0; a primeira versão do contorno nas mesmas 167 quedas (refeita no teste, `contornoDeAntes`), a beira de 0,18 a 1,49 bloco da forma regular (a mediana 0,42): reprova as 167, as 19 caudas também** |
| quantas acham lugar (o `aRegraDosAssentosAchaLugarParaTodoPorte`) | o ermo **453 de 472 (96,0%; a primeira versão do contorno, 96,2%; antes do contorno, 96,6%)**: o teco-teco 95%, o bimotor 95%, o turbo-hélice 97%, o jato regional 99%, o médio 93%, o largo 100%; a queda inteira 95%, a barriga 97%, o nariz 96%, a cauda 100%. A aproximação **385 de 428 (90,0%; 90,2%; 91,1%)**: o jato largo 90%, o médio 88%, o regional 91%, o teco-teco 91%, o turbo-hélice 92%; a queda inteira 91%, a barriga 86% (87%; 89%), o nariz 93%, a cauda 92%. O "chao_assento" recusa 2.149 de 2.796 lugares no ermo (a primeira versão, 1.947 de 2.624; antes, 1.554 de 2.299). Nos chãos de mentira, os morros (±6 a cada ~100) acham 46 de 50 (a primeira versão, 48; antes, 50) |
| o teto de cada coluna (o `oCorteDeCadaColunaTemTeto` e a superfície de 247 quedas) | o assento até 4 (o teto 4), a volta até 5 (o teto 6), o campo até 3 (o teto 3), no relevo e no serrilhado; nenhuma coluna além do teto |
| o custo | a conferência do lugar **~555 medidas do chão cru por queda sorteada no ermo e ~734 na aproximação** (a primeira versão, ~549 e ~738; antes do contorno, ~494 e ~711; ~1,1 e ~1,5 s no jogo, uma vez por queda); o chão inteiro de cada queda ~1.456 (antes, ~1.539), o pior chunk do `ChaoDaQueda` 37 (~75 ms); o `/dd aviao quedas 32000`: 8 de 9 achadas, 4.069 medidas das quedas e 790 das pistas de terra (~10 s; a primeira versão, 9 de 9 e 5.096) e, com o "corte", mais 6.126 (~12 s; a primeira versão, 7.500); o chunk que monta o plano das cenas até 891 (~1,8 s: um jato largo num chão mais áspero; [[13-os-avioes]]) |
| a ordem dos chunks | 918 chunks iguais |

A primeira versão do contorno (medida e trocada no mesmo dia): o ruído EM VOLTA do raio de base (de 0,85 a 1,25 dele) e a volta de 7,2
a 16,8 achavam lugar do mesmo jeito (o ermo 96,4%, a aproximação 91,1%), mas o assento menor que o de antes em parte dos ângulos e a
volta mais íngreme faziam as cenas do mod Carros caberem pior e o plano de um jato largo pedir 991 medidas em vez de 538
([[13-os-avioes]], "Medido", o contorno): a beira passou a só crescer, e a volta, a só alargar.

### Medido (na conta, QuedasDoMundoTest, 09/10/2026: a segunda revisão do contorno, o perfil da volta)
O mesmo teste e as mesmas 167 quedas (o perfil não muda a beira: os sorteios dele vêm depois dos de antes no canal 1618). ⛑ A trava
de coerência: a tabela acima e o `Contorno` diziam que os degraus da volta "não ficam paralelos à beira, e um anel não repete o
outro", e a revisão de quem conferiu mediu o contrário (o espaçamento entre degraus vizinhos de um chão plano 5 acima variando só
de 7% a 10% em volta: degraus aninhados e quase paralelos, a beira empurrada para fora). A medida nova é o **paralelismo**
(`paralelismo`: a variação em volta, o desvio padrão sobre a média em 72 raios, do espaçamento entre cada par de degraus vizinhos, da
beira ao 5º, a média dos 5 pares), com a prova da mesma volta sem o perfil (`semPerfil`).

| o quê | medida |
|---|---|
| os degraus da volta (o `oAssentoNaoERedondoNemAVoltaFazAneis`, 167 quedas) | **a variação do espaçamento em volta, a média dos 5 pares, de 0,210 a 0,316 (a mediana 0,26)**: a cauda de 0,224 a 0,301, a queda inteira de 0,210 a 0,313, o nariz de 0,219 a 0,313, a barriga de 0,230 a 0,316; o par mais paralelo (o do meio: o viés de Schlick move o meio da subida, e os dois degraus do meio andam juntos) de 0,074 a 0,146. O limite do teste (⚑ proposta do agente): a média ao menos 0,2 em toda queda. **A prova: a mesma volta sem o perfil (o mesmo k em todo ângulo, a da revisão), de 0,063 a 0,101 (a mediana 0,081): reprova as 167.** A volta sobe sempre ao longo do raio (o maior que ela desce, 0,000, em 72 raios de 0,05 em 0,05 bloco); a maior inclinação dela vezes a largura sem o perfil, de 1,54 a 1,73 (a mediana 1,62; o smoothstep de antes, 1,5: o ruído da coluna deixa até ~15% mais íngreme em poucos pontos). A volta de 12 a ~27,1 (a largura alarga onde o viés junta os degraus). A beira e os degraus longe da forma regular mais perto: a beira como antes (a cauda de 1,08 a 2,08 blocos); o degrau mais regular, a cauda de 1,25 a 3,11, a queda inteira de 0,98 a 3,13, o nariz de 1,40 a 3,03, a barriga de 1,29 a 5,16 (mais longe que antes: cada degrau tem a forma dele). O espelho da volta de 0,076 a 0,306 |
| quantas acham lugar (o `aRegraDosAssentosAchaLugarParaTodoPorte`) | o ermo **452 de 472 (95,8%; a revisão, 96,0%)**: o teco-teco 95%, o bimotor 94%, o turbo-hélice 97%, o jato regional 99%, o médio 93%, o largo 100%; a queda inteira 94%, a barriga 97%, o nariz 96%, a cauda 100%. A aproximação **384 de 428 (89,7%; 90,0%)**: o jato largo 90%, o médio 88%, o regional 91%, o teco-teco 86%, o turbo-hélice 92%; a queda inteira 90%, a barriga 86%, o nariz 93%, a cauda 92%. O "chao_assento" recusa 2.222 de 2.892 lugares no ermo e o "chao_volta", 118. Os morros, 46 de 50 (como antes) |
| o teto de cada coluna (o `oCorteDeCadaColunaTemTeto` e a superfície de 247 quedas) | o assento até 4 (o teto 4), a volta até 5 (o teto 6), o campo até 3 (o teto 3), no relevo e no serrilhado; nenhuma coluna além do teto |
| o custo | a conferência do lugar **~588 medidas do chão cru por queda sorteada no ermo e ~779 na aproximação** (a revisão, ~555 e ~734: a volta mais larga onde o viés junta os degraus); o chão inteiro de cada queda ~1.422 (a revisão, ~1.456), o pior chunk do `ChaoDaQueda` 37 (~75 ms; no serrilhado, 126); o `/dd aviao quedas 32000`: 8 de 9 achadas, 4.387 medidas das quedas e 790 das pistas de terra (~10 s) e, com o "corte", mais 5.847 (~12 s); o chunk que monta o plano das cenas até 768 (~1,5 s; [[13-os-avioes]]) |
| a ordem dos chunks e o determinismo | 918 chunks iguais; o ruído da coluna é só de somas, produtos e do embaralhar dos inteiros, e a tabela do `maisIngreme` é contada uma vez com somas e produtos (a mesma conta em toda máquina) |

### Medido (a junção das quantidades do dono com os retoques, 10/10/2026)
As duas linhas do mesmo dia 09/10/2026 correram em paralelo: as quantidades do dono (41% das células do ermo, ~1 queda a cada 170 km²;
o "Medido com ~1 queda a cada 170 km² no ermo", acima, medido com o assento REDONDO) e os retoques depois das fotos do teste_m4u (o
contorno irregular do assento e o perfil da volta, acima, medidos com a chance do ESTUDO, 13%; no mod Carros, as seções soltas
acomodadas e apoiadas no chão de verdade: [[13-os-avioes]]). O código juntou sem conflito, e nenhuma das duas medidas valia para as duas
juntas: esta é a do estado juntado. **O build inteiro passou como juntou**, sem mudar nenhum número nem nenhum limite (nenhum teste
falhou: a faixa do dono, 145 a 200 km², o teto do chunk que monta o plano, 800, e as contagens cabem). O chão é o de relevo (o
`RelevoDeMentira`, calibrado pelo jogo) e, ao lado, o serrilhado (mais áspero, NÃO calibrado pelo jogo; o que diz "à mão" foi medido por
um teste temporário, fora do repositório, com as mesmas contas dos testes).

| o quê | medida |
|---|---|
| o ermo nos mundos de relevo (o `umaQuedaACada170Km2NoErmo`: os 3 mundos, 432 células, 28.991 km²) | 171 sorteadas (39,6%; a chance 41%) e **160 achadas (93,6%): 1 a cada 181 km²**, na faixa do dono (com o assento redondo, 165 achadas, 96,5%, 1 a cada 176); por mundo, 53, 52 e 55; por porte, as achadas de cada sorteada: o teco-teco 42 de 45, o bimotor 31 de 33, o turbo-hélice 30 de 31, o jato regional 28 de 30, o médio 17 de 19, o largo 12 de 13. As de antes: o dado abaixo de 13%, 55 sorteadas e 51 achadas (568 km²); abaixo de 26%, 115 e 105 (276 km²). A aproximação nos mundos: 6 achadas de 67 aeroportos (9,0%; eram 7). No serrilhado (à mão), 157 de 171 (91,8%), 1 a cada 185 km², e a H1, 6 |
| o ermo no mundo vazio (60 × 60 células: só o chão recusa) | 1.464 sorteadas (40,7%) e **1.397 achadas (95,4%): 1 a cada 173 km²** (com o assento redondo, 1.417, 96,8%, 1 a cada 170); por porte, o teco-teco 359 de 368 (98%), o bimotor 288 de 299 (96%), o turbo-hélice 256 de 270 (95%), o jato regional 208 de 222 (94%), o médio 177 de 190 (93%), o largo 109 de 115 (95%), a fração de cada porte nas achadas a até 0,6 ponto da nas sorteadas; por tipo, a queda inteira 639 de 676 (95%), a barriga 274 de 283 (97%), o nariz 336 de 353 (95%), a cauda 148 de 152 (97%); os tipos e o fogo nas chances (o fogo em 683, o esperado 684,3). O "chao_assento" recusa 6.410 de 8.405 lugares, o "chao_volta" 316 e o "chao_degrau" 282. No serrilhado (à mão), 1.385 achadas (94,6%), 1 a cada 174 km²; por porte, de 91% (o jato médio) a 97% (o teco-teco); por tipo, de 94% a 97% |
| a curva (à mão, 10/10/2026: a chance em 60% uma vez, cada célula com o dado dela; o lugar de uma célula não depende da chance) | 1 achada a cada, nos mundos de relevo e no mundo vazio: com 38%, 196 e 187 km²; 40%, 186 e 177; **41%, 181 e 173**; 42%, 178 e 169; 43%, 174 e 165; 44%, 168 e 160; 45%, 167 e 158; 50%, 149 e 144 (com o assento redondo, 41% dava 176 e 170). A fração que acha lugar, de 93% a 95% nos mundos e 95% no vazio em toda a faixa do dado (até 60%: 241 de 254 e 2.009 de 2.118) |
| a aproximação (3.000 aeroportos sintéticos) e a H1 com a planta | 428 sorteadas e **384 achadas (89,7%)**, como nos retoques (com o assento redondo, 91,1%): o jato largo 90%, o médio 88%, o regional 91%, o teco-teco 86%, o turbo-hélice 92%; a barriga 86%, a queda inteira 90%, o nariz 93%, a cauda 92%. No serrilhado (à mão), 373 (87,1%; de 82% a 91% por porte). Com a planta inteira (66: as 6 dos mundos e 60 sintéticas), a menor distância ao alcance da planta 17,5 (o exigido 16), nenhuma luz de aproximação a menos de 16; pousando 48, decolando 26; 12 de 74 além da faixa do estudo, todas no cone; **a mais torta a 18,6 graus do eixo**, a 409 da cabeceira e 137 de lado, dentro do canto da faixa do estudo (20,6; com o assento redondo, 12,4: a mudança é do contorno irregular de 09/10/2026, que nenhuma linha tinha medido; a H1 nunca lê a H2, e a chance do ermo não a muda) |
| o contorno do assento e o perfil da volta (o `oAssentoNaoERedondoNemAVoltaFazAneis`: o ermo de 30 × 30 células e 300 aeroportos sintéticos, 409 quedas; eram 167 com 13%) | a beira à forma regular mais perto: **a cauda de 1,05 a 2,28 blocos (a mediana 1,58, 10,1% do raio de base)**, a queda inteira de 0,93 a 2,38 (1,49; 10,2%), o nariz de 0,80 a 2,02 (1,31; 12,6%), a barriga de 0,90 a 4,78 (1,89; 11,2%); o degrau mais regular, de 0,91 (um nariz) a 5,16 blocos (uma barriga). Os degraus não paralelos: a variação do espaçamento em volta, a média dos 5 pares, **de 0,205 a 0,316** (a mediana ~0,26; o limite 0,2); o par mais paralelo de 0,063 a 0,157. A volta sobe sempre (o maior que ela desce, 0,000), a maior inclinação vezes a largura sem o perfil de 1,52 a 1,73, a volta de 12 a 27,1; o espelho da beira de 0,059 a 0,208 e o da volta de 0,076 a 0,306 (o limite, 0,015). As provas: o assento redondo, 0 em todas (reprova as 413 dele); o círculo deslocado 1,5 bloco, 0; o contorno da primeira versão, 407 de 409 reprovadas (as 45 caudas também); a volta sem o perfil, de 0,063 a 0,101, reprova as 409 |
| o teto de cada coluna (o `oCorteDeCadaColunaTemTeto`: 409 quedas no relevo nas células e 402 no serrilhado; a superfície, 356 quedas) | o assento até 4 (o teto 4), a volta até 5 (o teto 6), o campo até 3 (o teto 3), no relevo e no serrilhado: nenhuma coluna além do teto. Na superfície (o relevo sem as células), o assento até 4 (a média 1,12; 457.192 colunas), a volta até 6 (0,79; 1.010.403 colunas, nenhuma acima de 6) e o campo até 3 (0,25; 7.428.092 colunas). No serrilhado, a regra de antes (o campo sem teto) até 6 (1.041 colunas além de 3); recusar o lugar tiraria, no relevo, 24 quedas pelo teto de cada coluna do campo e 0 só pelos cantos, e no serrilhado 38 e 9. A crista de 14 do caso do jogo, nas 8 quedas: a vala de 15 na regra de antes, o campo até 3 na do jogo |
| o custo | a conferência do lugar **~565 medidas do chão cru por queda sorteada** (as 409 quedas do `oTetoDoCampoEOCusto`; no serrilhado, 570; no ermo do mundo vazio ~570 e na aproximação ~779, o `aRegraDosAssentosAchaLugarParaTodoPorte`; com o assento redondo, ~480; com os retoques e a chance do estudo, ~588 e ~779), ~1,1 s no jogo, uma vez por queda; o chão inteiro de cada queda achada **~1.270** (1 a cada 19,3 colunas, ~2,5 s espalhados pelos chunks dela; o teco-teco ~420, o bimotor ~520, o turbo-hélice ~1.120, o jato regional ~1.500, o médio ~2.440, o largo ~2.970; com o assento redondo, ~1.390): o assento maior e a volta mais larga são medidos na conferência do lugar e ficam guardados no `ChaoCru`, e a conferência mede mais e o chão inteiro, menos; o pior chunk do `ChaoDaQueda` **37 (~75 ms)**, no serrilhado 139 (~280 ms). Por 4.096 km² explorados, ~23 quedas achadas no ermo: **~30.000 medidas do chão inteiro (~60 s espalhados pelos chunks delas**; com o assento redondo, ~33.000, ~67 s) e ~14.000 da conferência das ~25 sorteadas (~28 s). Nos mundos de relevo, **de 27.878 a 37.944 medidas por mundo na conferência** (com o assento redondo, de 22.825 a 34.461: ~56 a 76 s espalhados pela exploração de 98 × 98 km) e de 1.515 a 4.819 dos sítios das pistas de terra; a conta, ~1,6 s por mundo. O chunk que monta o plano das cenas do mod Carros: até 744 (~1,5 s), um jato largo ([[13-os-avioes]], "Medido", a junção) |
| o `/dd aviao quedas 32000` (o mundo 11, o `asSorteadasDaCaixaEOCusto`) | 24 sorteadas e 22 achadas (com o assento redondo, 23); 10.841 medidas das quedas e 574 dos sítios das pistas (**~23 s**; eram 10.168 e 574, ~21 s); com o "corte", mais 14.464 (**~29 s**; eram 18.235, ~36 s: o chão inteiro mede menos, a linha de cima); por pedaço, o assento 4 e 4, a volta 4 e 5, o campo 2 e 3; a amostra a cada 8, 3.208 (~6 s), o maior 4; a conta, 0,2 s |
| **a caixa do roteiro** (a do `/dd aviao quedas 32000` na origem do mundo da semente 20261003: a do teste_m4t, do teste_m4u e do mundo novo do roteiro m4a2-fg; o `aCaixaDoRoteiroPelaSementeDoJogo`, desde a revisão de 10/10/2026, que era uma conta à mão fora do repositório: o sal dos vulcões refeito da semente como o jogo o tira, o Xoroshiro do noise_settings ermo.json, o ruído devilsden_terra:vulcao do vulcao.json pelos dois PerlinNoise do NormalNoise do 1.20.1 e as três amostras do `Vulcoes.salDoRuido`, a conta do `SalDosVulcoes` ([[06-o-chao-do-mundo]]), e os povoados, os vulcões e as quedas pelas contas do `Rodovias.de`, no chão de relevo) | **o sorteio é exato** (só depende da semente): com 13%, 14 sorteadas no ermo, o teco-teco 8, o bimotor 2, o turbo-hélice 2, o jato regional 1 e o médio 1, **as mesmas 14 que o jogo mediu no teste_m4t** (a prova de que a conta do sal é a do jogo, com a caldeira do vulcão da semente em (−967, 934), a medida do jogo de 03/10/2026), e a cauda de pé do jato regional e a do jato médio das fotos do teste_m4u nas células (−3, 0) e (0, −1) (o teste confere tudo isso); com 41%, **27 sorteadas no ermo** das 64 células da caixa (o teco-teco 13, o jato médio 4, o bimotor 3, o jato regional 3, o turbo-hélice 2, o largo 2; a queda inteira 12, o nariz 10, a cauda 3, a barriga 2; as 13 novas, com o dado de 13% a 41%) e a H1 de antes (o jato regional): **28 sorteadas**, o número que o teste prende (a estimativa de antes, ~30 ± 3 no ermo, era a binomial das 50 células). As achadas dependem do chão do jogo: na conta do relevo, 26 de 27 no ermo (o jato largo da célula (−3, 1) sem lugar) e a H1; no serrilhado (à mão), 25. No jogo, com os 86% do ermo do teste_m4t (12 de 14, o assento redondo), **~23 achadas no ermo**, e com os 93,6% dos mundos de relevo, ~25; a 2 desvios (a binomial das 27), **de ~20 a 27**, 1 achada a cada ~170 a ~190 km² (as 64 células, 4.295 km²). A H1 ficou sem lugar no teste_m4t (18 lugares recusados pela ruína). Os jatos do ermo: 9 sorteados (o médio 4, o regional 3, o largo 2). O custo da caixa na conta do relevo: ~15.400 medidas das quedas (as H1 dos aeroportos perto também: as H2 as leem) e ~1.000 dos sítios das pistas (**~33 s**) e, com o "corte", mais ~23.500 (**~47 s**); no serrilhado (à mão), ~15.100 e ~1.300 (~33 s) e mais ~18.300 (~37 s) |
| longe de tudo (166 quedas dos mundos de relevo) | nenhuma abaixo do exigido, nem entre elas; a menor sobra: a ruína 6,6, o vulcão 6,6, a rodovia 9,5, o povoado 27,5, o trilho 154,7, a trilha da pista 160,0, o chão da pista de terra 313,6. A conta `pertoDaPista`: 653 formas perto, todas pegas, e 234 longe; com a folga 20 menor, 114 escapam |
| a calibração e os chãos de mentira | a regra do estudo nos mundos de relevo: o chão recusou 531 de 1.009 lugares (53%; no jogo, 60%: na faixa de 40% a 79%), como antes. O ermo de 20 × 20 células (165 sorteadas): a regra dos assentos acha 165 no suave, no ondulado e nos morrotes, 149 nos morros e 159 no relevo (o corte ou aterro, numa grade de 2, até 1, 4, 4, 6 e 5); a do estudo, 165, 154, 165, 16 e 102 |
| a ordem dos chunks | 895 chunks iguais (6 quedas do mundo 11) |

A trava de coerência (só para o dono saber; "O que o dono decide"): o código (a `CHANCE_ERMO`) e este doc diziam ~96,5% das sorteadas
achando lugar e ~170 km² por achada no ermo vazio; com o contorno irregular, 95,4% e ~173 (os três mundos, 181): ainda na faixa do
dono, e a chance ficou 41%. O que o jogo deve mostrar no mundo novo do roteiro (o teste_m4v, a mesma semente): **28 sorteadas na caixa,
nem mais nem menos** (a conta: o `aCaixaDoRoteiroPelaSementeDoJogo`; outro número é a trava de coerência: a conta do sorteio
deixou de ser a do jogo), e ~23 a ~25 achadas no ermo (de ~20 a 27 é o chão do jogo, não a trava).

### O que o dono decide
- **A taxa do ermo: decidida pelo dono em 09/10/2026** ([[../design/01-capitulo-1-ambientacao]], "As pistas de terra e as quedas vistas
  pelo dono"): vendo a prancha provisória das quedas, "Mais comuns" (a opção: o dobro, ~1 a cada 170 km²), aplicado primeiro como o
  dobro da chance (26%; o "Medido com o dobro das quedas no ermo", acima); à trava de coerência (a opção dizia "~1 a cada 170 km²", o
  dobro da contagem de um mundo só, o teste_m4t, ~1 a cada 340, que ficou acima da média da chance; o dobro aplicado dava ~1 a cada ~270
  km² na média), o dono respondeu no mesmo dia **"~1 a cada 170 km²"**: vale o número, na média. Aplicado: **41%** das células de 8.192
  (eram 13%, a do estudo; o "Medido com ~1 queda a cada 170 km² no ermo", acima). A taxa da H1 (15% dos aeroportos) ficou (a pergunta
  foi só das quedas no ermo), e as distâncias da tabela, os tipos e as chances deles, a família pelo lugar e o fogo continuam proposta
  do agente. ⚑ **Para o dono (a junção de 10/10/2026; a trava de coerência, só para ele saber):** os 41% foram medidos com o assento
  redondo (no ermo vazio dos testes, 96,8% das sorteadas achavam lugar: ~1 a cada 170 km²); com o contorno irregular do assento, o
  assento maior recusa mais lugar (95,4%), e a mesma chance dá **~1 a cada 173 km²** no ermo vazio e 181 nos três mundos de relevo
  (eram 176): ainda "~170" e na faixa do teste (de 145 a 200), e a chance ficou 41%. Para o 170 de novo, 42% dá ~169 e ~178 (a curva,
  "Medido", a junção); a escolha é do dono.
- **A regra do chão** (a trava de coerência, 09/10/2026; ⚑ a troca é proposta do agente, para o dono julgar pelas fotos): este
  documento dizia "a do estudo só muda com o dono". As duas versões:
  - a **regra do estudo** (6.1: "o lugar só serve se o cru numa grade de 16 dentro do corredor variar ≤ 8", mais o degrau de 6 entre
    vizinhos, 8 lugares): a do jogo até a medida; no jogo (09/10/2026, acima), 5 de 8 quedas sem lugar e só teco-tecos; no relevo dos
    testes, 46% sem lugar no ermo e 70% na aproximação, os jatos achando lugar em 21% a 40%;
  - a **regra dos assentos** (desde 09/10/2026, o padrão do jogo; refeita na revisão do mesmo dia): o caminho segue o chão, só o
    assento do destroço principal é plano, com o corte e o aterro **até 4 em cada coluna do assento e até 6 em cada coluna da volta**
    (pelos cantos das células de 4 do gerador; a primeira versão dizia 4 e 6 "nos pontos medidos", e uma coluna do assento chegava a 6),
    o degrau do caminho até 8, 48 lugares; no relevo, 97% no ermo e 91% na aproximação, todo porte e todo tipo a 88% ou mais. O preço
    da garantia por coluna: ~490 medidas do chão cru por queda sorteada no ermo e ~710 na aproximação (~1 a 1,4 s no jogo, uma vez por
    queda; eram ~200 e ~330).
  - **O teto do campo** (09/10/2026, a segunda medida do jogo; ⚑ proposta do agente, para o dono julgar pelas fotos): sem ele, o campo
    de destroços seguia os nós de 16 sem teto por coluna, e no jogo (o teste_m4t) o campo de um teco-teco cortou 14, a vala de paredes
    de pedra das fotos do teste_m4s. Agora o campo (o resto do núcleo e a borda) fica a até **3** do chão cru em cada coluna (o assento
    continua até 4 e a volta até 6). As outras escolhas, medidas no relevo dos testes: o **2** (mais rente ao chão; a conferência do
    lugar 7% mais cara e o pior chunk do `ChaoDaQueda` ~280 ms, contra 1% e ~80 ms do 3; numa encosta, quase toda coluna do campo seria medida); a **volta
    até 5** em vez de 6 (1 queda a menos em 472 no ermo e 1 em 428 na aproximação; mudaria o lugar dessas no jogo); **recusar o lugar**
    quando o campo passa do teto (mediria os cantos do campo inteiro em cada lugar tentado, ~1.500 medidas a cada um, e tiraria do lugar,
    no relevo nas células, 9 de 167 quedas pelo teto de cada coluna, 0 só pelos cantos; no serrilhado, 15 e 5 de 165: elas iriam para
    outro lugar ou ficariam sem lugar; na junção de 10/10/2026, 409 e 402 quedas: 24 e 0 no relevo, 38 e 9 no serrilhado). O preço do
    teto: ~1.270 medidas do chão cru por queda achada (desde a junção das quantidades do dono com o contorno irregular, 10/10/2026; com o
    assento redondo, ~1.390 com as quantidades do dono,
    ~1.540 com a chance do estudo e ~1.420 com o dobro; ~2,5 s no jogo, espalhados pelos chunks dela; uma
    queda a cada ~170 km² na média desde a decisão do dono, ~180 na caixa do roteiro, a do mundo da semente 20261003; eram ~340 a 550),
    das quais as do plano das cenas vão de uma vez no chunk que o monta: ~0,23 s em média e até ~1,5 s
    num jato largo (a revisão de 09/10/2026 e a junção; "Onde quebra, e como se percebe", um chunk lento). O `/dd aviao quedas 32000 NOME corte` diz, de cada queda e da caixa, o maior de cada pedaço (o
    "assento", a "volta" e o "campo") contra o teto da regra dele.
  - **A geometria da H1 mudou** (proposta do agente): nas 8 primeiras tentativas, a faixa do estudo (400 a 3.000 da cabeceira, ±150);
    nas seguintes, até 7.000 da cabeceira e, de lado, num cone de 0,15 da distância (até ±600). O ângulo máximo do destroço principal
    com o eixo da pista, visto da cabeceira, é o do canto da faixa do estudo, **20,6 graus** (150 de lado a 400), e depois de 1.000, **8,5
    graus**; a primeira versão (±600 em qualquer distância, até 5.000) chegava a 56 graus. Medido: a mais torta a 12,4 graus com o
    assento redondo; desde o contorno irregular do assento (09/10/2026, os outros lugares que ele recusa; medido só na junção de
    10/10/2026: a H1 nunca lê a H2, então não depende da chance do ermo), a 18,6 graus, a 409 da cabeceira e 137 de lado: dentro do
    canto da faixa do estudo (20,6), não na faixa aberta.
  - **O contorno irregular do assento** (09/10/2026, as fotos do jogo no teste_m4u; ⚑ proposta do agente, para o dono julgar pelas
    fotos de novo): o assento redondo e os anéis da volta pareciam uma plataforma de obra (o dono: nada com cara de padrão). Agora a
    beira vai de 1 a 1,45 vezes o raio de base pelo ângulo (os harmônicos de 2 a 6, o ruído ao quadrado: lobos; as fases longe da
    simetria), alongada para trás na queda inteira (até 1,3), na barriga (até 1,2) e no nariz (até 1,15), com um lobo de lado no nariz
    e na cauda, e a volta vai de 12 a 16,8 ("Como funciona", "O chão"): a beira fica, no rms, a ~1,5 bloco da forma regular mais perto
    (o círculo, a elipse, a cápsula) numa cauda de raio 15, e cada degrau da volta também. A lógica é a mesma em toda queda; a forma de
    cada uma, não. As escolhas: a amplitude (0,45), o quadrado, os harmônicos, o alongado, o lobo, a volta, e o limite do teste (a beira
    ao menos 0,75 bloco e 5% do raio de base da forma regular mais perto; os degraus, 0,75 e 3%; a mediana de cada tipo, 8%). As
    alternativas medidas e recusadas: o ruído EM VOLTA do raio de base (de 0,85 a 1,25, a volta de 7,2 a 16,8: o assento menor que o de
    antes em parte dos ângulos), porque as cenas do mod Carros cabiam pior e o chunk que monta o plano de um jato largo chegava a ~2 s
    ([[13-os-avioes]], "Medido", o contorno); a primeira versão (os harmônicos de 1 a 4 com o peso dividido por k, até 1,25), porque o
    assento ainda era um círculo, só que deslocado (a revisão de 09/10/2026); e o ruído direto, sem o quadrado, com a mesma distância da
    forma regular, pedia ~1,6 vez a área de base em vez de ~1,4 (uma simulação da conta, fora do código). O preço: o assento maior recusa
    mais lugares (no relevo, o ermo de 96,6% para 96,0% e a aproximação de 91,1% para 90,0%; todo porte e todo tipo a 86% ou mais) e a
    conferência do lugar mede mais (~555 medidas do chão cru por queda sorteada no ermo e ~734 na aproximação; eram ~494 e ~711).
    Voltar ao redondo é uma linha (o contorno null no `medirComAssento`: a `Regra.ASSENTOS_REDONDOS`, que ficou para a medida).
  - **O perfil da volta** (a segunda revisão de 09/10/2026; ⚑ proposta do agente, para o dono julgar pelas fotos de novo): os degraus
    da volta saíam como anéis paralelos à beira, só que com a forma de um blob. Agora a subida fica perto da beira num ângulo e perto do
    campo noutro (o viés de 0,25 a 0,75, os harmônicos de 2 a 6), com um ruído lento pela coluna (±0,2, nos nós de 32), e a volta alarga
    onde o viés junta os degraus (de 12 a ~27): o espaçamento entre degraus vizinhos varia ~26% em volta (era ~8%). As escolhas: o viés
    (0,25), o ruído (0,2 e 32), o alargar pelo viés e o limite do teste (0,2). As alternativas medidas e recusadas: o viés de 0,15 sem
    alargar (a variação ~0,16, perto da de antes num desenho de cima) e o de 0,25 sem alargar (~0,22, mas a subida até 2 vezes mais
    íngreme que o smoothstep de antes); o ruído de 0,3 (a subida ~24% mais íngreme em poucos pontos, sem ganhar variação). O preço: a
    volta mais larga num lado recusa um pouco mais de lugar (o ermo de 96,0% para 95,8%, a aproximação de 90,0% para 89,7%) e a
    conferência do lugar mede ~6% mais (~588 e ~779 por queda sorteada); o ruído deixa a subida até ~15% mais íngreme em poucos pontos.
    Com as quantidades do dono (a junção de 10/10/2026, 41% das células), o ermo do mundo vazio acha lugar em 95,4% (com o assento
    redondo, 96,8%), e a conferência mede ~570 por sorteada no ermo e ~779 na aproximação ("Medido", a junção).
    Voltar à volta sem o perfil é o viés e o ruído 0 (o `VIES_DA_VOLTA` e o `RUIDO_DA_VOLTA`; o `semPerfil` do teste).
  Voltar à do estudo é uma linha (o `Regra.ASSENTOS` do construtor público da QuedasDoMundo); a do estudo e a dos assentos sem o teto do
  campo continuam no código, para a medida. O jogo mediu a regra dos assentos em 09/10/2026 (o teste_m4t: 12 de 15 achadas, "Medido no
  jogo"), antes do teto do campo; as fotos dizem se o assento e o campo deitado no chão ficam naturais (o roteiro m4a2-fg: no
  teste_m4u, as fotos do assento redondo; desde a junção de 10/10/2026, no mundo novo teste_m4v, o contorno irregular com as quantidades
  do dono).
- O nariz cravado não entra no chão: ele fica no buraco que o `ChaoDaQueda` cavou (o fundo plano), e a seção sai dele inclinada. O
  "nariz enterrado" de fora da pista, no aeroporto, continua esperando o dono ([[13-os-avioes]]).
- A queda do teco-teco perto das vilas (do estudo) ficou de fora (o dono: "longe de tudo"); os teco-tecos perto das cidades são da parte g.
- A distância da pista de terra (a integração, 09/10/2026): 64 na H1 e 200 na H2, como a rodovia; proposta do agente.

### Onde quebra, e como se percebe
- **Um destroço numa rodovia, num trilho ou perto de uma cidade:** a tabela de distâncias mudou, ou uma coisa nova do mundo (um posto,
  uma base militar) não entrou no `motivo` da QuedasDoMundo; o `longeDeTudoPelaContaDaqui` pega as de hoje.
- **Uma queda em cima de uma pista de terra ou da trilha dela:** a queda deixou de ler o `Pistas.sitio` (o `motivo` perdeu a
  conferência, ou o `Rodovias` passou outro `Pistas`), ou o `pertoDaPista` deixou de somar a mistura; o `longeDeTudoPelaContaDaqui`
  pega pela conta daqui (a "pista" e a "trilha_da_pista", de todas as pistas do mundo), e o `aQuedaFogeDasPistasDeTerra`, a conta
  contra a distância de verdade (a prova: com a folga 20 menor, as formas perto passam).
- **Uma luz de aproximação derrubada, ou o chão da planta mexido:** a H1 chegou perto do alcance da planta (a `LONGE_DA_PROPRIA_PLANTA`,
  ou o alcance mudou); o `aAproximacaoFicaAlemDaPlantaEDasLuzes` pega.
- **Poucas quedas de jato no jogo (as sem lugar voltando):** o relevo do jogo é mais áspero que o dos testes, ou a regra apertou (o
  `CORTE_DO_ASSENTO`, o raio do assento, o `DEGRAU_DO_CAMINHO`, as `TENTATIVAS`); o `/dd aviao quedas` diz, por porte e por tipo, as
  sem lugar e qual pedaço recusou ("chao_assento", "chao_volta", "chao_degrau"); na conta, o `aRegraDosAssentosAchaLugarParaTodoPorte`.
- **Um degrau, um paredão, uma vala ou um morro cortado debaixo dos destroços:** no assento e na volta, a conferência deixou de olhar os
  cantos de toda célula (a grade ficou mais rala que a célula de 4 do gerador, ou o `noise_settings` mudou a célula: o `getCellWidth`);
  no campo, o teto deixou de valer (o `Superficie.campo` perdeu o chão cru, a queda foi montada sem o `ChaoCru`, ou a certificação pelos
  cantos passou a aceitar a célula que varia mais que 2 × TETO_DO_CAMPO); ou o gerador cavou uma ravina funda ali (tapada: o aterro fica à
  mostra). O "corte_aterro" do `/dd aviao contar` e do `/dd aviao quedas ... corte` mostra o piso e o teto de cada pedaço (o "assento",
  a "volta", o "campo") de cada queda (a ravina não: o chão cru não a tem), e a foto o resto; o `regraDosAssentos`, o
  `oCorteDeCadaColunaTemTeto` e o `oCampoDeitaNoChaoDeVerdadeNaCrista` do teste pegam a regra. O "chao_no_mundo" não serve para isto: ele
  só confere que o mundo bate com a conta.
- **Uma plataforma redonda em volta do destroço principal (o disco plano, os degraus da volta em anéis):** o contorno deixou de valer (o
  assento sem o `Contorno`: a `Regra.ASSENTOS_REDONDOS` no jogo, ou a conta voltou à distância ao segmento em vez do `Assento.alem` e do
  `Assento.voltaEm`), ou as fases dos harmônicos ficaram simétricas, ou o harmônico 1 voltou (só desloca o círculo), ou a amplitude
  caiu; o `oAssentoNaoERedondoNemAVoltaFazAneis` pega (a distância da beira e de cada degrau da volta à forma regular mais perto, o
  círculo, a elipse e a cápsula de centro livre; e o espelho em volta do rumo), e o "assento" do `/dd aviao quedas` diz a beira e a
  volta de cada queda (a menor e a maior: no disco redondo de antes, iguais). **Os degraus da volta em cascas paralelas à beira** (a
  segunda revisão de 09/10/2026): o perfil da volta deixou de valer (o `alvoLiso` voltou ao smoothstep do mesmo k, sem o
  `Assento.mistura`, ou o `VIES_DA_VOLTA` e o `RUIDO_DA_VOLTA` foram a 0); o mesmo teste pega pelo paralelismo (o espaçamento entre
  degraus vizinhos variando menos de 0,2 em volta), e um poço ou um calombo na volta (o ruído rápido demais, o `PASSO_DO_RUIDO` pequeno)
  pela subida.
- **Um chunk lento perto de uma queda:** o teto do campo mede o chão cru sob demanda (os cantos das células do chunk e as colunas que
  eles não certificam, ~2 ms cada, na geração do chunk); no relevo dos testes, o `ChaoDaQueda` pede no pior chunk ~40 medidas (~75
  ms) e, no serrilhado, ~140 (~280 ms) (o `oTetoDoCampoEOCusto`, desde a junção de 10/10/2026 as 409 quedas do relevo, o pior 37, e as
  402 do serrilhado, 139; com as 413 da decisão do dono e o assento redondo, 65 e 139; com 167, 41 e 126). Mas o chunk que MONTA O PLANO das cenas (o primeiro que chega a 2 blocos da queda: o
  `Quedas.perto` do Estacionar do mod Carros) paga, de uma vez, também as medidas do plano (a revisão de 09/10/2026, o
  `oChunkQueMontaOPlanoPagaAsMedidasDele` do QuedasTest; desde a junção de 10/10/2026, as 289 quedas do relevo e as 287 do serrilhado):
  no relevo, ~117 em média (~0,23 s), do teco-teco ~28 (até 69) ao jato largo ~278, e **até ~744 num jato largo (~1,5 s)**; no
  serrilhado, também até ~744 (antes da junção, com as 122 e as 120 quedas da chance do estudo e o assento redondo, ~146 em média e até
  ~695, ~1,4 s; no serrilhado, ~905, ~1,8 s). É
  uma vez por queda (uma a cada ~170 km² na média desde a decisão do dono de 09/10/2026), num chunk só, e as medidas do plano entram nas do chão inteiro (o plano só mede o chão
  da queda: o teste confere). Se o jogo mostrar mais, o relevo do lugar varia mais que 6 numa célula em muitas colunas (a encosta
  íngreme, os dentes das serras): as "medidas_do_chao_cru_do_campo" de cada queda do `/dd aviao contar` dizem quantas ela já tinha
  pedido no jogo antes do comando (lidas antes de o comando montar o plano e medir o corte), e as "medidas_do_chao_cru_do_plano_agora",
  as do plano que o comando montou (0: o jogo já o tinha pedido).
- **Um sulco, um buraco ou um fogo sem avião nenhum:** a cena do tipo e a saída do mod Carros não couberam ([[13-os-avioes]], "A
  saída"); a contagem mostra a recusa "queda_sem_saida".
- **Um destroço flutuando ou dentro do chão:** o `ChaoDaQueda` passou a escrever outra coisa que a marca e o topo da conta (o mod Carros
  lê a conta); o "chao_no_mundo" do `/dd aviao contar` mostra as colunas diferentes, e o QuedasTest do mod Carros pega a conta.
- **A mesma queda diferente noutra ordem de chunks:** alguém sorteou dentro de uma conferência; o `aOrdemDosChunksNaoMudaNada` pega.
- **Os testes das quedas passando num chão suave de novo:** o `oChaoDasQuedasEDoJogo` falha (a regra do estudo deixa de dar a ordem do
  jogo).

### O que conferir antes de mexer
- Uma coisa nova fora das cidades (os bloqueios das rodovias, as plantas industriais): ela entra no `motivo` da QuedasDoMundo (ou a
  queda lê a coisa: a ordem de leitura, sem ciclo), e o teste do longe de tudo ganha a linha dela. A pista de terra é o modelo (a
  integração, 09/10/2026): a queda lê o sítio dela, a conferência é a última do `motivo`, e o `coisas` do teste lê as pistas do mundo
  inteiro, não pelo pré-filtro da QuedasDoMundo.
- Um canal novo: dentro de 1600-1649, na tabela `CANAIS`. Os lugares a mais (de 9 a 32) usam os mesmos canais com outro índice: a
  sequência dos 8 primeiros não mudou.
- A conta da marca e o `ChaoDaQueda` andam juntos: o fundo, a terra jogada e o queimado (o mod Carros lê o topo).
- A regra do chão (o assento, a volta, o degrau do caminho, as tentativas): rodar o `aRegraDosAssentosAchaLugarParaTodoPorte` e o
  `quantasAchamLugarEmChaosMaisAsperos` no relevo e comparar com a tabela (quantas acham lugar por porte e por tipo, o corte ou aterro e
  as medidas por queda), o `oCorteDeCadaColunaTemTeto` (o teto de cada coluna) e o QuedasTest do mod Carros (as cenas no relevo); o chão
  dos testes é o relevo (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]), e o `oChaoDasQuedasEDoJogo` fica. Um
  limite novo de corte ou aterro se confere nos cantos das células de 4, senão é só um piso
  ([[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]).
- Um raio novo de assento (uma família nova, um tipo novo): o `segmentoDoAssento` cobre a cena que precisa de chão plano no mod Carros
  ([[13-os-avioes]]); o resto do campo segue o chão. O contorno só faz crescer a forma de base (o assento menor que ela fez as cenas
  caberem pior: "Medido", o contorno); um tipo novo que desliza ganha o alongado dele (`ALONGADO_ATRAS`), o que cai do céu, o lobo
  (`LOBO_DO_ASSENTO`), e o `oAssentoNaoERedondoNemAVoltaFazAneis` confere a forma (a distância à forma regular mais perto) e os degraus
  da volta (o paralelismo e a subida). Um perfil novo da volta (outro viés, outro ruído) sobe sempre ao longo do raio só se o termo do
  ruído fica abaixo da subida mais lenta do viés na volta mais larga (a conta do `VIES_DA_VOLTA`); a mistura fica entre o nível e o
  campo, e o teto de cada coluna da volta continua conferido no lugar.

## O que esta rodada decidiu e difere do estudo (proposta do agente; a trava de coerência)

As decisões que o estudo deixou para o dono ficaram com o padrão recomendado (proposta do agente, para o dono julgar
pelas fotos):
1. **"Só as maiores":** o corte seco em raio 492 (20,4%), e não uma chance crescendo com o raio. **Aprovado pelo dono
   em 07/10/2026**; o M4A2 revê os 20% junto com os aviões.
2. **Duas classes** pelo tamanho da metrópole (regional e internacional). **Aprovado pelo dono em 07/10/2026.**
3. **O tamanho:** a pista de 576 a 704 e de 832 a 992, com 31 e 45 de largura (~1:3 no comprimento, 1:1 na largura).
4. **A distância:** a cerca a 160 a 560 da borda da cidade, sorteada.
5. **Os números pintados:** os dois dígitos na cabeceira e o número de cada posição do pátio (só números, nenhuma letra).
   **Aprovado pelo dono em 07/10/2026**: número vale, letra não.
6. **O chão da cerca inteiro num nível só** (a alternativa, só o pavimento aplainado, ficou de fora).
7. **O bombardeio:** a fileira de crateras na pista em 70% dos aeroportos; dunas mais no deserto.
8. **As ruínas** que cairiam no aeroporto (o círculo + 45 na cerca + 48) não nascem.
9. **O acesso sem posto de gasolina.**
10. **A ordem:** o aeroporto lê a ferrovia (o M4A1a já existe).

E as diferenças do desenho, do implementador:
- **O piso dos prédios é H**, e não H + 1 (o degrau da vila): com H + 1, a célula vazia do desenho no nível 0 deixava o
  entulho da ponte de embarque caída voando um bloco acima do pátio. Em H, o pavimento é o chão do prédio.
- **A torre sempre ao lado do terminal** (no fundo da ala), nunca em cima dele; e a torre no regional em 75% (o estudo: 60%
  sozinha, o resto em cima do terminal).
- **As alturas** do hangar (da largura do lote) e da torre (do tamanho do lote) saem do desenho, e não dos andares da ficha:
  com mais de 1 andar, o estrago genérico do Arquiteto cortaria o alto de quase toda torre (o estado fica quase sempre abaixo
  de 0,6), o mesmo padrão em todas ([[nada-com-cara-de-padrao]]).
- **O pátio encosta na taxiway** (do fim do pavimento dela até o terminal), e não começa 8 blocos depois: a faixa de
  terra entre os dois sobrava sem uso.
- **Os mastros do pátio** ficam entre as posições e nas pontas do pátio, e não na faixa de serviço junto do terminal: ali
  ficam as pontes de embarque.
- **A cancela no portão** do estudo não entrou: o portão tem os dois postes e o vão (a cancela com a ficha da lança fica
  para a rodada de integração, se o dono quiser).
- **As crateras e as dunas** são do passo do chão (o `aplainar`). O equipamento de solo era de blocos com o modelo em JSON (a
  carreta e a escada, de 1 m); desde o ajuste do M4A1 (07/10/2026), são veículos em escala real (a seção "Os veículos do pátio").
- **O concreto queimado** é um bloco novo (o terminal e a torre "queimados" pedem a fuligem; o estudo não tinha o bloco).

## Onde quebra, e como se percebe

- **Uma metrópole grande sem aeroporto:** nenhum candidato passou (o `/dd aeroporto contar` e o `motivos()` dizem por
  quê). Nos mundos medidos, nunca; se aparecer, o motivo mais comum é a rodovia (a caixa de 112).
- **Um degrau na porta da cerca:** a altura do nó da porta saiu do chão, e não de H: alguém pediu o perfil do acesso antes
  da planta do aeroporto, ou criou o acesso fora dela (o `acesso()` do Sitio, direto). O
  `oAcessoPedidoPeloRodoviasAntesDaPlantaJaSaiEmH` pega pelo caminho do jogo (o `trechosPerto` do chunk da porta numa
  instância nova do `Rodovias`, com o controle do perfil pedido antes da planta). O
  `oAcessoChegaNaPortaEmHEPrendeARuaDoEncontro` e o `oPerfilDoAcessoNaoDependeDaOrdem` só conferem o acesso que saiu da
  planta (nos dois, a planta vem antes de qualquer perfil): não pegam este caso.
- **"Recursive update" ao gerar perto de uma metrópole:** a planta do aeroporto passou a pedir algo do `Rodovias` que pede a
  planta da metrópole (o `trechosPerto`, o `faixaConstruida`). Ela só pode ler os povoados, a ferrovia e o greide. O
  `oitoThreadsPedemAPlantaDaMetropoleComAeroporto` pega.
- **Um mastro caído com a ponta solta, longe do toco:** o comprimento voltou a sair do mundo (o chunk parando na primeira
  falha que vê); o `oCaidoTemOComprimentoDaPlantaENaoDoChunk` confere a conta.
- **A luminária solta do mastro, ou um braço da coroa sem o mastro:** a luminária saiu sem o braço (o `pecas` deixou de
  passar pela regra das juntas), ou o chunk vizinho pôs a parte dele da coroa e o pé não nasceu (a conta disse firme e o
  mundo não: o `firmeEmH` deixou de ver alguma coisa do chão). O `osPostesDoAeroportoSaemComAsJuntasDosPostesDaRua` pega a
  primeira; a segunda, só a foto.
- **Uma moto ou uma bicicleta meio bloco acima do asfalto do acesso, onde ele encontra a primeira rua:** a lista de
  rodovias do `NaCalcada` deixou de ser a `Rodovias.rodoviasDaCidade`.
- **O acesso atravessando a rua errada, ou duas rodovias presas na mesma rua:** o teste do ângulo (20°) deixou de valer; o
  `oAcessoChegaNaPortaEmHEPrendeARuaDoEncontro` reprova.
- **O número da cabeceira espelhado ou trocado:** o sinal da esquerda do piloto (`esquerdaDeMaisU()`) ou a numeração; o
  `osNumerosDasCabeceirasSeLeemDoPousoEDiferem18` relê pelo mundo.
- **Um degrau ou uma diferença na divisa de dois chunks:** algo do chão passou a depender do mundo fora da coluna; o
  `aOrdemDosChunksNaoMudaNada` confere a conta (no jogo, a foto da pista de cima).
- **Um prédio voando ou pela metade:** o desabar do Arquiteto deixou passar algo, ou o piso deixou de ser H (o entulho da
  ponte caída fica no ar). O `nenhumPredioDoAeroportoFicaVoando` pega.
- **A cerca fechando a porta, ou a estrada cortando a cerca:** o vão da porta (7 de cada lado) ficou menor que a pista do
  acesso.
- **Uma ruína dentro da cerca:** o `plantasPerto(...)` deixou de pular a ruína que encosta na cerca + 48.
- **Um posto de gasolina no acesso:** o `PlantaDaRodovia` deixou de olhar a ponta CRUZAMENTO.
- **A biruta ou a luz roxas e pretas:** o modelo cita uma textura que não existe (o
  `lab/gera_aeroporto.py` reprova na conferência).
- **O acidente de avião (M4A2e1): uma luz inteira, um poste da cerca ou a biruta de pé no caminho:** a mobília ou a cerca deixou
  de ler o corredor (`noCorredor`); o `soAsLuzesEACercaDoCaminhoMudam` pega (provado em 08/10/2026: sem o estado forçado, "a luz de
  borda inteira no caminho"; sem o rombo, "a cerca no caminho do acidente").
- **Um destroço voando ou enterrado no sulco, ou o mastro de pé num buraco do sulco:** o `firmeEmH` ou o `chaoDoDestroco`
  deixou de ver o sulco, ou o ChaoDoAeroporto passou a escrever outra coisa que a conta (a terra jogada, o fundo); o
  `oSulcoAFuligemEOChaoDosDestrocos` pega a conta (provado: sem o sulco no `firmeEmH`, "o sulco firme em H"); o mundo, só a foto.
- **Um degrau, um paredão ou um corte além da cerca, ou o corredor do lado dela:** o `alvo` do corredor (o núcleo em H, a borda)
  ou o `noChao` mudou; o `oCorredorFicaForaDosLotesEDasRuasEAte60DaCerca` pega (pegou em 08/10/2026 a borda que saía pelo lado
  da cerca do fundo no acidente na pista).
- **Um acidente que sai da cerca perto de uma rodovia, de um trilho ou de uma reserva:** o `serve` deixou de olhar o que fica
  fora (`pertoDoQueFicaFora`); só os mundos com a ferrovia mostram (os 14 do mundo 11 no AcidenteDoAeroportoTest).
- **Um rombo na cerca de uma ponta sem o avião ter passado por ela:** o rombo deixou de sair da `travessia` (o núcleo do corredor
  na linha da cerca); o `semAtravessarACercaNenhumRombo` pega (provado em 08/10/2026: com a regra de antes, "um rombo sem o
  corredor atravessar a cerca").
- **O avião do acidente na pista parado em cima da pista ou de uma saída dela:** o v do fim deixou de pôr o destroço principal (o
  centro do fogo) na faixa de terra, ou o `naTerra` deixou de olhar a superfície; o `oDestrocoPrincipalNaPistaFicaNaTerra` pega
  (provado em 08/10/2026: "o destroço principal no pavimento (ASFALTO)"). O caminho reto (nenhum lado serve) fica na pista de
  propósito, e é raro.
- **A primeira visita ao aeroporto mais lenta de repente:** a conta da planta voltou a medir a curva inteira de uma rua (ou do
  acesso) em cada ponto; o `oAcidenteCustaPouco` pega o acidente (provado em 08/10/2026: com o `pertoDeRua` de antes, "o acidente
  custa demais").

## O que conferir antes de mexer

- **A taxa:** só a `RAIO_MINIMO` (o M4A2 revê); o `soAsMaioresTemAeroportoPertoDe20PorCento` confere a fração.
- **As folgas do sítio** (as constantes do topo do `Aeroportos`): o `ALCANCE` (2.700) tem de cobrir a cerca mais longe, as
  luzes de aproximação e a mistura; mudou uma medida, refaça a conta do comentário dele. O `asFolgasNuncaSaoVioladas` e o
  `oAcessoSaiLimpoDaCidade` conferem as regras de outro jeito (a distância de verdade, e não a caixa).
- **A ordem de leitura:** o sítio só lê os povoados e a ferrovia; um subsistema novo que o aeroporto precise evitar (a
  superfície do metrô) entra no sítio, e o aeroporto continua sem ser lido por eles. As reservas do M4A1b já entram (as das
  estações pedem a rota das linhas: se a rota um dia ler o aeroporto, o sítio passa a ler só as `reservasDosTerminais`).
- **Um canal novo:** dentro de 1300-1399, na tabela `CANAIS`; o `osCanaisNaoSeRepetem` reprova o par repetido ou o canal da
  ferrovia.
- **Um poste novo na mobília:** as peças no `PlantaDoAeroporto.pecas` (a regra das juntas), o alcance no `objetosEm` se ele
  passa da coluna dele, e o objeto na grade do `osPostesDoAeroportoSaemComAsJuntasDosPostesDaRua`.
- **As medidas** (`Aeroportos.Medidas`): a planta (as faixas, os lotes, as ruas) e o desenho do terminal (o fundo do corpo,
  `CORPO_REGIONAL` e `CORPO_INTERNACIONAL`) andam juntos.
- **A ordem no chunk** (o `Estrada.place`): Terraplenagem → o chão do aeroporto → as rodovias e as ruas (com o acesso) → os
  trilhos → os postes → a mobília do aeroporto → a Construcao → o Mobiliario → DEPOIS (os carros). A mobília depois das
  ruas (o limparAcima delas não a apaga); o chão antes (a Estrada vê o chão já em H).
- **O enum `Predio.Tipo`:** os tipos novos ficam no fim (contam como estabelecimento); os `switch` do Arquiteto (o desenho, o
  loot, os guardados) param de compilar se faltar um caso.
- **As texturas e os JSON:** a seção "o aeroporto" do `lab/gera_texturas.py` (sementes 9901 a 9915) e o
  `lab/gera_aeroporto.py`; a junta X da textura é a linha 0 (a borda norte do topo) e a Z a coluna 0 (a oeste): a
  `superficie(...)` da PlantaDoAeroporto traduz as juntas da planta para esses eixos.
- **Para o M4A2:** os lugares de avião (`lugaresDeAviao()`), o acidente (`acidentes()`), o nariz da posição (`paradaDoNariz`), o
  chão dos destroços (`chaoDoDestroco`, `firmeParaDestroco`), a taxa (`RAIO_MINIMO`) e a plataforma da escada
  (`NoAeroporto.ALTURA_DA_PLATAFORMA`, `lancaPara`, `frenteDaPlataforma`); os aviões são veículos do mod dos carros, e entram na
  posição antes das cenas do pátio (NoAeroporto). A planta nunca lê o mod Carros (o porte do acidente é só o nome da família).
- **O acidente de avião (M4A2e1):** as chances, os portes, as meias larguras, os caminhos e os limites do corredor são as
  constantes da PlantaDoAeroporto (proposta do agente). O que a planta conta e o que o ChaoDoAeroporto escreve andam juntos:
  a `marca` (o sulco, a fuligem, o risco) e o `chaoDoDestroco` contam o mesmo chão que o `aplainar` faz (o fundo do sulco, a terra
  jogada, a duna que não cobre o sulco, o buraco e o monte por bioma); mudou um, mude o outro. O sorteio novo do acidente vai num
  canal novo (a sequência dos outros não muda), e as mudanças no resto da planta se limitam ao corredor (o
  `soAsLuzesEACercaDoCaminhoMudam` compara com a mesma planta sem o acidente, o `de` com `comAcidente` falso, só dos testes).
- **Os veículos do pátio** (NoAeroporto): as chances e as distâncias são as constantes do topo dela (proposta do agente); a conta
  da escada (o pivô, o comprimento, o repouso) anda junto com o `lab/veiculos/escada_de_embarque.py`, e o NoAeroportoTest confere
  pelo .bbmodel (a conta do jogo). Uma mobília nova no pátio entra no `objetoNa` (os veículos fogem dela).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[10-a-ferrovia]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[transportes-m4a1]] · [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[respostas-do-ajuste-m4a]]
