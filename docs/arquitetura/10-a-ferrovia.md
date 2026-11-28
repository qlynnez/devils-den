---
title: A ferrovia — o mod Ruínas (M4A1a e M4A1b): a malha, o traçado, os donos das colunas, o perfil, o trilho em blocos, a passagem de nível, o terminal de carga e as estações
atualizado: 26/11/2026
cobre: mods/ruinas, pacote povoado (Ferrovias, Roteador, Desenho) e pacote estrada (PerfilDoTrilho); a Via.FERROVIA do Povoados; os campos ferrovias e perfilDoTrilho do Rodovias; os testes FerroviasTest, DesenhoTest e PerfilDoTrilhoTest; o comando ferrovia perfil (ComandosFerrovia) e a malha no mapa do povoados (MalhaFerroviaria) do devilsden_dev; mods/ruinas (estrada/FormasDoTrilho, GeometriaDoTrilho, ModelosDoTrilho, VitrineDoTrilho; bloco/Camadas, Trilho, TrilhoNaCurva, TrilhoNaPassagem, ParaChoque, TrilhoSolto, Trelica; client/ModelosDosTrilhos), os testes CamadasTest, FormasDoTrilhoTest, GeometriaDoTrilhoTest e PreviaDoTrilhoTest, lab/gera_ferrovia.py, "a ferrovia" em lab/gera_texturas.py e o /dd ferrovia vitrine do devilsden_dev; a sinalização da passagem de nível do M4A1a no mod Ruínas (estrada/CruzamentoDeNivel, SinalizacaoDaPassagem, FichaDaCancela, PoseDaCancela, EscritorDaPassagem; bloco/Cancela, CancelaBlockEntity, EtiquetasDaCancela, NoMastro, SinalDaFerrovia, CruzDaFerrovia, PecaDaCancela; o client CancelaRenderer e GuardaDoQuadro), o lab/gera_cancela.py, a parte da passagem no lab/gera_texturas.py e no lab/gera_mobiliario.py, e o comando cancela vitrine do devilsden_dev; a construção no chunk da rodada 2 (estrada/Trilhos, PlanoDaFerrovia, ObrasDoTrilho, PassagensDaRodovia, FerroviaNoChao, FormaDoDono, CorredorDoTrilho; o passo dos trilhos no Estrada.place; o carros/NoTrilho), os testes FormaDoDonoTest, PlanoDaFerroviaTest, ObrasDoTrilhoTest, FerroviaNoMundoTest e NoTrilhoTest, e os comandos ferrovia ir e ferrovia contar (IrNaFerrovia) do devilsden_dev; o terminal de carga e as estações do M4A1b (povoado/Terminais, Estacoes; as vias de carga do Ferrovias.Patio, a parada no PerfilDoTrilho; cidade/PlantaDoTerminal, PlantaDaEstacao, PrediosDaFerrovia; bloco/Conteiner, Relogio; o terminal e as estações no Rodovias e as reservas no CorredorDoTrilho), os testes PlantaDoTerminalTest e EstacoesTest, o lab/gera_galpoes.py, "o terminal de carga e a estação" no lab/gera_texturas.py e os comandos ferrovia ir (galpao, terminal, conteineres, portico, estacao, parada) e ferrovia carga (CargaNaFerrovia) do devilsden_dev; os trens e as máquinas no lugar do M4A1b, a parte 2 (o mod Carros: Composicoes, Sanfona, Maquinas, Trens, NaFerrovia; o ComposicoesTest; os tipos dos trens do ferrovia ir e os postos do ferrovia carga, TrensNaFerrovia), resumidos aqui e explicados em 09-os-carros; a terraplenagem do terminal de 07/10/2026 (estrada/TerraplenagemDoTerminal, ChaoDoTerminal; o passo dela no Estrada.place; o núcleo, o nível e os fins das filas da PlantaDoTerminal), os testes TerraplenagemDoTerminalTest e o chão de relevo dos testes (RelevoDeMentira, MundoDaFerrovia.relevo) e os fins das filas no ferrovia carga; a revisão dela no mesmo dia (o talude que morre nas divisas, o teto perto do pátio, a frente e o recuo da PlantaDoTerminal, o nó E da cidade na planta; o degrau criado no TerraplenagemDoTerminalTest; a frente e os inícios das filas no ferrovia carga); a via contínua do ajuste do dono de 07/10/2026 (estrada/FioEsticado; o greide linear do PerfilDoTrilho; a altura da via, as bordas, o topo do lastro contínuo e a rampa da passagem no ObrasDoTrilho; o Desenho.passo; a laje, o plano e o deformar do GeometriaDoTrilho; o nível e a rampa nos estados do Trilho, do TrilhoNaCurva e do ParaChoque; as vizinhas, a linha da via e a rampa da Coluna do PlanoDaFerrovia; a ViaContinua do ModelosDosTrilhos; o ViaContinuaTest e as partes novas do GeometriaDoTrilhoTest, PlanoDaFerroviaTest e PreviaDoTrilhoTest; os tipos rampa, rampa_curva, divisa e crista do /dd ferrovia ir e as rampas da vitrine; a revisão dela no mesmo dia: a oclusão cortada em 15 px, o giro e o espelho com a rampa no FormasDoTrilho.retaTransformada e o FormasDoTrilhoTest, o cache sem trava da ViaContinua); a cota do trilho na passagem de nível, do mesmo ajuste (estrada/Greide: o greide base e o final, as cotas, ligarCotas, alcanca; o PerfilDoTrilho: a faixa de cotas do NÍVEL, a segunda passada, planoNoTrilho, planoNaRodovia e as cotas da rodovia; o trilhosPerto das PassagensDaRodovia; o aCotaDaPassagemDeNivel do GreideTest, as partes novas do PerfilDoTrilhoTest, do ViaContinuaTest, do PlanoDaFerroviaTest e do FerroviaNoMundoTest); a revisão dela de 08/10/2026 (o Greide.Montagem e o trecho fixo da Cota; a vista, as exigências, os cortes da rodovia, larguraNaRodovia e alcanceNaRodovia do PerfilDoTrilho, e o corredor do linearizar com a altura do trecho plano; o oFixoSeguraARodovia do GreideTest, o doisTrilhosNaMesmaRodoviaPerto do PerfilDoTrilhoTest e o noChaoAsperoTambem do ViaContinuaTest); a luz da via das fotos da divisa de 07/10/2026 (o GeometriaDoTrilho.inclinarParaALuz, a INCLINACAO_DA_LUZ e o topoDoContorno, o assar do ModelosDosTrilhos, a luz do céu no Trilho e no TrilhoNaCurva, o LuzDaViaTest; a revisão dela de 08/10/2026: a inclinação para dentro, os dormentes escuros que eram o dormente podre); o lastro contínuo do trecho sem os trilhos, das fotos finais de 08/10/2026 (o Trilho.Estado.SO_LASTRO e o dormente nenhum do TrilhoNaCurva, o GeometriaDoTrilho.soOLastro e o topoDoContornoDoLastro, a Chave.soLastro e o ModelosDoTrilho.doDono, o dono do só o lastro no PlanoDaFerrovia (o naCortadaDeTrilho) e no Trilhos, o so_lastro do PlanoDoMetro, os painéis do só o lastro e as rampas arrancadas da vitrine, os tipos so_lastro e so_lastro_curva do /dd ferrovia ir; o LastroContinuoTest e as partes novas do GeometriaDoTrilhoTest, do LuzDaViaTest, do PlanoDaFerroviaTest e do PlanoDoMetroTest; a revisão dele no mesmo dia: a beira da rodovia na passagem cortada, o PlanoDaFerrovia.lajeNaRodovia, o GeometriaDoTrilho.colunasDaLaje, o ObrasDoTrilho.outraVia e o tipo cortada_beira do /dd ferrovia ir); a beira da via, o pendente das fotos finais do teste_m4n (08/10/2026: o bloco CamadaInclinada, o lastro_inclinado e o cascalho_inclinado do BlocosRuinas, o estrada/CantosDoLastro; os cantos, o inclinada(), o cantosNoMundo() e o topoEm() da Coluna, o canto, a VIZINHA_ABAIXO, a OUTRA_VIA, o SUAVE, a QUEDA e o noCanto do PlanoDaFerrovia; o inclinado no Trilhos e no trilho solto; o LastroInclinado do ModelosDosTrilhos; a tabela de loot do lab/gera_ferrovia.py; o LASTRO_INCLINADO do PlanoDoMetro, do ObrasDoMetro e do VagoesDoMetro; o inclinado no Estacionar; a beira das rampas do VitrineDoTrilho e da VitrineDaFerrovia; o tipo rampa_diagonal do /dd ferrovia ir; o BeiraDaViaTest, o PreviaDaBeiraTest e as partes novas do PlanoDaFerroviaTest, do PlanoDoMetroTest e do LastroContinuoTest; a revisão dela no mesmo dia: o tabuleiroNaPonte da Coluna, o naPilha e o deitaNoInclinado do Trilhos, a tag mineable/shovel, a coroa na ponte e o trilho solto no BeiraDaViaTest)
---
# A ferrovia (mod Ruínas, M4A1a)

## O que é

A malha ferroviária do capítulo 1. O pedido do dono, de 06/10/2026 ([[transportes-m4a1]],
[[../design/01-capitulo-1-ambientacao]]): ferrovias ligando as grandes cidades, com desvios que levam às cidades
menores. As decisões dele de 07/10/2026 ([[respostas-do-ajuste-m4a]]; o plano está em
`docs/design/estudos/m4a1/plano-m4a1a.md`, e o estudo em `docs/design/estudos/m4a1/`):
- **D1, a bitola:** "Deixe o trilho com 3 blocos de largura, criando um bloco único para ele." É a via larga do
  estudo (o "bloco dono" desenha a via inteira). Aqui entra só a conta das colunas donas (Desenho); o bloco e o
  modelo são da rodada 1b;
- **D2, o trem nas metrópoles:** "A linha deve terminar em um pátio fora da cidade. Não é preciso que entre mais nas
  cidades; mantenha cerca de 3 pátios a cada 10 metrópoles." Só pátios terminais, fora do círculo, e ~30% das
  metrópoles com pátio (leitura do agente: só essas entram na malha). **Na rodada 2 (07/10/2026), um pátio só por
  metrópole:** na rodada 1 cada linha tinha o seu pátio em cada ponta, e a metrópole com trem ficava com 1,55 pátios
  (29,6% das metrópoles com pátio, mas 4,6 pátios a cada 10). Agora todas as linhas da metrópole saem do mesmo pátio,
  e as duas leituras do pedido dão o mesmo número: ~3 pátios a cada 10 metrópoles e ~30% delas com pátio.

**O que existe hoje (rodada 2, 07/10/2026): a ferrovia é construída no mundo.** A rodada 1 fez a conta (a rede, o
traçado, os donos das colunas, o perfil, os tipos das passagens) e os blocos com a arte; a rodada 2 junta as duas no
chunk: o `Trilhos` põe a via, as obras, o estrago e a passagem de nível com a cancela, no passo dos trilhos do
`Estrada.place`, e os vizinhos (os postes, os postos e as ruínas, as placas da rodovia, os carros) desviam do trilho. A
seção "A construção no chunk (rodada 2)" diz como. Ainda não foi visto no jogo: as fotos são da rodada 3, pelo
integrador (`/dd ferrovia ir` e `/dd ferrovia contar`, [[05-ferramentas-de-teste]]).
Na rodada 2 a rede também passou a ter **um pátio só por metrópole**, com o tronco e as chaves de onde as linhas
saem (abaixo). Para ver a malha: o mapa do `/dd povoados` e o `/dd ferrovia perfil`.

Tudo é proposta do agente, com os números medidos abaixo, para o dono julgar pelo mapa e pelas fotos.

**Desde o M4A1b (07/10/2026, a parte 1: o Ruínas):** o terminal de carga na borda de cada metrópole com pátio (os
armazéns com o cais no trilho, os pátios de carga com as pilhas de contêineres, às vezes o pórtico, a testa, a rua de carga e a
rua da cidade), as estações de passageiros das vilas (a de testa no fim de cada ramal e a parada ao lado da linha) e a
proporção do dono por lugar (2 trens e 2 maquinários a cada 10 galpões). A seção "Os galpões e as estações (M4A1b)" diz como.
**Desde a parte 2 (07/10/2026, o mod Carros):** os trens e as máquinas no lugar, na conta exata da planta de cada lugar: parados
no pátio, descarrilados na garganta, quebrados em sanfona ou parados na linha, e a empilhadeira, o reach stacker e o auto de
linha (a seção "Os trens e as máquinas no lugar"; o como, em [[09-os-carros]]).
**Desde a via contínua (07/10/2026, o ajuste do dono antes do M4A2):** o greide é o fio esticado (retas longas de subida constante,
com as curvas verticais, sem lombada curta) e o trilho não tem mais degrau: cada bloco dono sobe da borda de entrada à de saída do
passo, em px inteiros que o vizinho divide, com a laje do lastro na largura da coroa; os trens seguem o mesmo plano, com os truques
inclinados. A seção "A via contínua" diz como.
**Desde a cota do trilho (07/10/2026, o mesmo ajuste):** a via contínua deixou 105 lombadas curtas, todas presas entre passagens de
nível (o trilho preso no asfalto da rodovia, que segue o chão de perto). Agora, na passagem de nível, quem manda é o trilho (a
infraestrutura mais rígida): o perfil dele escolhe a cota (o topo do asfalto, inteiro) e fica plano nela, e a rodovia vai até a
cota, plana e sem laje, com uma rampa de no máximo 1 em 4. Nenhuma lombada curta sobra. A seção "A cota do trilho" diz como.
Na revisão de 08/10/2026, com dois trilhos na mesma rodovia, perto: a rodovia fica fixa debaixo do viaduto e em cima do trilho
que passa por baixo (a rampa da cota de outro trilho apertava o vão), e cada trilho escolhe a cota na rodovia como os de mais
prioridade a deixam; e o corredor do greide linear contém a altura do trecho plano perto dele (no chão áspero sobrava 1 lombada
de 1 px).
**Desde o lastro contínuo (08/10/2026, o mesmo ajuste):** as fotos finais da via contínua mostraram o último degrau: onde a via
ficou só com o lastro (o pedaço arrancado sem os dormentes, a curva arrancada, o lastro antes da passagem cortada), a coluna ficava
sem o dono, com o lastro em camadas de 2 em 2 px, e na rampa sobravam o degrau e a divisa escura a cada borda de camada. Agora o
dono fica também ali, só com a laje da via contínua (o estado so_lastro na reta, o dormente nenhum na curva), e o lastro não tem
degrau de coluna a coluna; o metrô também. Na revisão do mesmo dia, a beira da rodovia na passagem cortada: o dono cuja laje
passaria por cima da faixa ou do talude da rodovia fica com as camadas, como antes. A seção "O lastro contínuo" diz como.
**Desde a beira da via (08/10/2026, o pendente das mesmas fotos):** o trilho e a laje subiam lisos, mas a beira do lastro (as
vizinhas da coroa fora da laje, o ombro e a berma) continuava nas camadas de 2 em 2 px, e na rampa cada degrau aparecia como uma
marca escura atravessando a beira, a intervalos. Agora a beira é o lastro e o cascalho INCLINADOS: o topo de cada coluna passa
pelos 4 cantos dela, na altura do lastro contínuo em cada canto, e o vizinho divide o canto; o metrô também. A seção "A beira da
via" diz como.
**Desde a terraplenagem do terminal (07/10/2026):** a contagem no jogo (o `/dd ferrovia carga` do mundo teste_m4j) mostrou que a fila
de galpões parava no primeiro lote que não cabia no chão cru (±4 do piso) e 12 de 19 terminais ficavam sem galpão, e sem galpão a
proporção do dono não dava trem nem máquina. Agora o terminal corta e aterra o chão (o núcleo em H − 1 e o talude de 45° de volta ao
chão cru), e a fila só para nos limites de verdade: a seção "A terraplenagem do terminal" diz como. Na revisão do mesmo dia, o
talude passou a morrer nas divisas (antes, onde ele pulava uma coluna, sobrava um paredão de até 27 blocos), e a frente do terminal
(a testa e a rua J→K) só existe com a rua da cidade e fora do pontilhão do pátio; sem ela, as filas recuam.

O M4A1a do capítulo 1, a malha ferroviária ([[../design/01-capitulo-1-ambientacao]], "O M4A1: os outros meios de
transporte", pedido de 06/10/2026; [[transportes-m4a1]]). Este documento cobre, por enquanto, **os blocos e a arte**
(a rodada 1b do plano do M4A1a): o trilho, as curvas, a passagem de nível, o para-choque, o trilho solto, a treliça,
o lastro e o cascalho, os modelos feitos em código e as texturas. A rede (as linhas entre as metrópoles, o roteador,
o perfil, o desenho dos donos) é a rodada 1a; a construção no chunk junta as duas na rodada 2 (a seção "A construção no
chunk"): desde ela, os blocos entram no mundo gerado.

A decisão do dono que manda aqui (D1, 07/10/2026): "Deixe o trilho com 3 blocos de largura, criando um bloco único
para ele." Vale a **bitola larga** (24 px entre os eixos dos trilhos, 1,5 m) e o **bloco dono**: em cada passo do eixo,
uma coluna recebe o bloco do trilho, e o modelo dele desenha a via inteira (os dois trilhos, os dormentes e o lastro de
cima) sobre 3 colunas (5 na diagonal); as vizinhas só têm lastro. O plano técnico, com as cinco decisões e o contrato
para os implementadores, está em `docs/design/estudos/m4a1/plano-m4a1a.md`; o estudo, em `docs/design/estudos/m4a1/`.

O M4A1 é a fase dos outros meios de transporte, pedida pelo dono em 06/10/2026 ([[transportes-m4a1]]; o texto
fiel em [[../design/01-capitulo-1-ambientacao]], "O M4A1"): ferrovias com pátios, galpões e trens, o metrô e os
aeroportos. O M4A1a é a ferrovia. O plano, com as cinco decisões do dono de 07/10/2026, está em
`docs/design/estudos/m4a1/plano-m4a1a.md` (onde o plano e o estudo divergem, vale o plano).

Este documento cobre, por enquanto, **a sinalização da passagem de nível** (a rodada 1b do plano): onde a linha
cruza a rodovia no mesmo nível, "a clássica cancela para o trem passar". A malha das linhas, o trilho e o painel da
pista são das outras partes da rodada 1 e entram aqui quando forem juntadas. A decisão do dono que manda aqui é a D5:
"A lança pode ser desenhada em qualquer ângulo, pois fica mais bonita assim".

Em cada passagem de nível há um conjunto por mão, à direita de quem chega, no acostamento, antes do trilho:
- de baixo para cima: o **pé da cancela** (com a caixa do mecanismo, o contrapeso e a **lança** listrada de vermelho e
  branco, desenhados em qualquer ângulo em volta dele), 1 ou 2 **postes**, o **sinal** das duas luzes vermelhas
  (sempre apagadas: não há energia) e a **cruz da ferrovia** (o X de tábuas, sem palavra), virados para quem chega;
- a lança fecha a faixa de quem chega: do acostamento até perto do meio da pista, pela normal da rodovia, ±4°;
- a **placa de aviso**, o losango amarelo com a silhueta da cancela (sem palavra), de 40 a 70 blocos antes, em 45% das
  mãos.

Nada com cara de padrão ([[nada-com-cara-de-padrao]]): a cena da passagem, o estado de cada lança, do mastro, do sinal
e da cruz, a altura do mastro, a cruz torta e a placa de aviso variam por passagem e por mão.

## A porta: a pergunta e onde está a resposta

| se a pergunta é… | vá para |
|---|---|
| que forma tem o dono desta coluna? (o número que fica salvo no chunk) | FormasDoTrilho, e a seção "As formas" |
| o que o modelo de um bloco desenha? (as caixas, a bitola, os dormentes) | GeometriaDoTrilho |
| como o jogo acha o modelo? (o nome, as variantes, as texturas) | ModelosDoTrilho (a conta) e ModelosDosTrilhos (o cliente) |
| quais são os blocos, os estados, a colisão? | a tabela "Os blocos" |
| de onde vêm as texturas e os JSON? | `lab/gera_texturas.py` ("a ferrovia") e `lab/gera_ferrovia.py` |
| como ver tudo sem gerar mundo? | o /dd ferrovia vitrine (no jogo) e o PreviaDoTrilhoTest (a vista de cima, sem jogo) |
| como a rede escolhe a forma de cada dono? | a junção: `FormaDoDono.forma(...)` (o lado de `FormasDoTrilho.dobra(...)` pelos passos), na seção "As formas" |
| o que vai em cada coluna do chunk? (a seção, a altura, a obra, a rodovia) | PlanoDaFerrovia (a conta) e Trilhos (o mundo), na seção "A construção no chunk" |
| onde ficam as pontes, os túneis, o estrago? | ObrasDoTrilho |
| o que a rodovia sabe do trilho? (os postes, as placas, os carros, a cancela) | PassagensDaRodovia |
| como fotografar e contar a ferrovia construída? | `/dd ferrovia ir` e `/dd ferrovia contar` ([[05-ferramentas-de-teste]]) |
| onde ficam os galpões, as estações e quantos trens e maquinários cada lugar tem? | a seção "Os galpões e as estações (M4A1b)"; `/dd ferrovia carga` |
| o que os trens (o mod Carros) e o aeroporto leem do terminal? | "O que os trens leem" e "O que o aeroporto lê", na mesma seção |
| onde ficam os trens e as máquinas, e como ficam no trilho? | "Os trens e as máquinas no lugar", na mesma seção, e [[09-os-carros]] |
| por que a fila de galpões parou, e como o chão do terminal é aplainado? | "A terraplenagem do terminal", na mesma seção; os `fins_das_filas` do `/dd ferrovia carga` |
| por que um terminal não tem a testa nem a rua da cidade, e a fila começa mais longe? | "A frente e o recuo", em "A terraplenagem do terminal"; a `frente` e os `inicios_das_filas` do `/dd ferrovia carga` |
| por que o trilho sobe sem degrau de um bloco ao outro? o que o estado do trilho guarda? | "A via contínua": as bordas (`ObrasDoTrilho.topoNaBorda`), o nível e a rampa, a laje |
| como o greide fica reto, sem lombada curta? | "O greide linear" (`PerfilDoTrilho.linearizar`, `FioEsticado`) |
| qual é a altura do trilho num ponto qualquer (para os trens)? | `ObrasDoTrilho.topoDoLastro` mais o `TOPO_DO_TRILHO` |
| por que uma face da via saiu preta ou escura? de onde o jogo tira a luz do modelo? por que um dormente sai quase preto? | "A luz da via" (`GeometriaDoTrilho.inclinarParaALuz`, o LuzDaViaTest) |
| quem decide a altura da passagem de nível? por que a rodovia sobe ou desce ali? | "A cota do trilho": a cota sai do `PerfilDoTrilho` (o `Passagem.asfalto`), a rodovia lê pelas `PerfilDoTrilho.exigencias` (o greide final do `Greide`) |
| por que um cruzamento não é de nível? | "A cota do trilho", a regra: a rodovia não alcança o trilho (o ajuste, a rampa, a ponte, o fixo de outro trilho) ou a cota não cabe com as outras restrições do trilho |
| dois trilhos cruzam a mesma rodovia perto: quem manda, e o vão do viaduto? | "Dois trilhos na mesma rodovia" (a revisão de 08/10/2026): o de mais prioridade; o outro vê a rodovia como ele a deixa (`PerfilDoTrilho.vista`), e o POR_CIMA e o POR_BAIXO viram trechos fixos |
| por que o trecho arrancado (só com o lastro) não tem degrau? o que desenham o estado so_lastro e o dormente nenhum? | "O lastro contínuo" (08/10/2026): o dono fica, só com a laje (`GeometriaDoTrilho.soOLastro`); as exceções são o cruzamento com outro trilho (`PlanoDaFerrovia.naCortadaDeTrilho`) e a beira da rodovia na passagem cortada (`PlanoDaFerrovia.lajeNaRodovia`) |
| por que o ombro e a berma sobem sem degrau? o que é o lastro inclinado? por que a beira não fica mais escura que a laje? | "A beira da via" (08/10/2026): os cantos de cada coluna (`CantosDoLastro`, `PlanoDaFerrovia.canto`), a luz da via no bloco novo |

## Como funciona

> **Desde a J2 (26/11/2026):** o "raio" das folgas desta página é o do DISCO do povoado, 30% maior na área no jogo (a metrópole
> de 433 a 593, a vila de 103 a 171, a ruína de 16 a 39; [[08-cidades-e-estradas]]): o pátio, as linhas e as estações saem a raio + folga do disco maior, e o resto (as
> células, os sorteios) é o de antes.

### Quem tem trem e quem liga com quem (Ferrovias)
- **Quem tem trem:** a metrópole cujo dado (com o sal do trem) fica abaixo de `FRACAO_COM_TREM` = 0,31. Só elas
  entram na malha.
- **Quem liga com quem**, entre as com trem: o par é uma linha se a distância fica até `LIGACAO_MAXIMA` = 16.384, se
  nenhuma outra metrópole com trem fica mais perto das duas que elas entre si (o grafo de vizinhança relativa, RNG), e
  se uma é a vizinha com trem mais perto da outra, ou com 50% (o dado do par). A conta é simétrica: pedida de qualquer
  ponta, dá o mesmo.
- **A metrópole com trem cujas linhas todas falharam** (o pátio não coube, a rota não saiu, as alturas das pontas não
  cabem na subida) fica sem pátio.

### O pátio (só terminal, um por metrópole)
- **Um só por metrópole** (rodada 2): reto e radial, de raio + 48 (a porta, com o para-choque) até raio + 368 (a
  garganta); na diagonal, 226 passos. Todas as linhas da metrópole saem dele.
- **O rumo**, decidido uma vez para a metrópole: os 8 rumos na ordem do custo, a soma (pelas ligações) do quadrado do
  ângulo entre o rumo e a direção da outra metrópole, mais 30° de penalidade na diagonal (as pontas da cruz de avenidas
  são N, L, S e O). O quadrado puxa para a direção média das ligações; com duas ligações opostas, escolhe o rumo de
  través (as duas viram 90°) em vez de uma de frente e a outra dando a volta na cidade. Com uma ligação só, é o rumo
  mais perto dela, como na rodada 1. Vale o primeiro rumo que passa nos testes e em que nenhuma chave tem o caminho
  fechado (abaixo); sem nenhum assim, o que fecha menos chaves.
- **Os testes:** o pátio, o tronco e mais linha reta depois (256 blocos, ou 128 depois do tronco comprido) longe de
  vulcão (640), de vila (raio + 64) e de outra metrópole (raio + 100); nenhum ponto de rodovia a menos de 24 mais a meia
  largura; a 15° ou mais das saídas das rodovias da metrópole.
- **O caminho obrigado de cada chave** (`livre`): o que o A* não escolhe, da agulha até 2 nós da grade depois da curva
  (antes disso ele não vira) ou até os 400 blocos da reta final de quem chega, longe de vulcão, vila e metrópole (mais
  0,75 da grade) e fora do proibido. Sem esta conta, 10,4% das ligações ficavam sem linha (em 14 das 21 rotas que não
  saíam havia um vulcão ou uma vila nesse caminho).

### O tronco e as chaves (de onde as linhas saem)
- **O tronco:** com 2 ligações ou mais, a principal continua reta para fora da garganta (`Patio.tronco`, um `Trilho`
  de papel PATIO, ordem 0, plano em H). Com uma ligação só, não há tronco: a linha sai reta da garganta.
- **As chaves** (`Chave`, uma por ligação, proposta do agente): a ligação mais de frente (até 67,5° do rumo, vista da
  garganta) segue **reta** pela ponta do tronco; as outras saem **pelo lado** do ângulo delas, numa curva de 45° de raio
  300, as mais de trás mais perto da garganta (assim as do mesmo lado não se cruzam ao sair). As de um lado ficam a 64,
  192 e 320 blocos da garganta, as do outro a 128, 256 e 384 (duas agulhas na mesma coluna ficariam confusas); a reta
  começa 64 depois da última. As do mesmo lado correm paralelas a 128·sen 45° = 90 blocos, nunca a 4 ou 8. Mais de 3
  num lado ficam sem chave (e sem linha): nos mundos medidos, nenhuma metrópole passou de 4 ligações.
- **A linha não divide trilho com outra.** Ela começa um passo antes da agulha, em cima do tronco: o passo reto e a
  corda dão a dobra na coluna da agulha. Na coluna disputada a linha ganha do tronco (LINHA > PATIO), e quem perde as
  primeiras colunas depois da agulha (2 na reta, 3 na diagonal) é o tronco que segue: é a regra da agulha do trilho.md,
  com a linha passando inteira. A altura na chave é H dos dois lados: o tronco é plano, e a linha fica plana em H nos
  16 blocos de cada ponta (`PONTA_PLANA`), enquanto os dormentes dela tocam os do tronco (a corda de 14° só os separa
  com ~11 blocos). Por isso as linhas não dependem do perfil umas das outras.
- **O tronco aparado:** o pátio de verdade (`patio(m)`) tem o tronco até a chave mais longe que tem linha, sem toco de
  trilho morto depois dela. As rotas e as travas leem o pátio **planejado** (o tronco inteiro), que não depende das
  linhas: sem ciclo. A semente do tronco leva o comprimento (o aparado e o inteiro nunca têm a mesma).
- **As vias:** a principal, da garganta ao para-choque, e de 1 a 4 laterais (o dado do pátio), em escada: cada uma
  sai da anterior por uma corda (4 × (4, 1) no eixo, 6 × (4, 3) na diagonal), seguida da reta paralela, a 4 blocos
  (ou 4,24 na diagonal), até a linha do para-choque; entre as pernas dela, a única dobra é a de 14°, no fim da corda. A primeira sai a
  24 passos da garganta, e cada via seguinte sai da anterior 16 passos depois do fim da corda dela (as agulhas do
  mesmo lado ficam a 32 passos no eixo, 37 na diagonal); as do lado esquerdo começam 8 depois.
- **A altura H:** plana no pátio inteiro, a mediana do chão cru em 9 pontos do eixo, mais 1: o topo do lastro fica no
  topo do chão.
- O registro é o do plano: `Patio` com a principal, as vias (cada uma um `Trilho` de papel PATIO), as meias larguras
  de cada lado do eixo e H, mais a metrópole, o rumo e o tronco (ou null). `Ferrovias.patio(m)` dá o pátio (ou null);
  `patios(m)`, a lista de 0 ou 1. A `Linha` ficou só com a semente, as pontas e o trilho (os pátios saem do `patio(m)`).

### O traçado (Roteador)
- **A rota:** um A* numa grade de 128 blocos (64 no ramal), ancorada no meio de um bloco. O estado é o nó, o rumo
  (de 0 a 7) e os passos retos desde a última curva; entre duas curvas há pelo menos 2 passos (3 no ramal), e os rumos
  a mais de 90° da direção geral ficam proibidos (sem laço). O custo é o comprimento, mais 250 por curva (× 0,9 a 1,1
  por linha), mais a penalidade perto das rodovias.
- **As pontas** (rodada 2): o A* sai depois da curva da chave de uma ponta (ou da ponta do tronco, ou da garganta, na
  reta) e chega no vértice da curva da chave da outra, com a reta final de 400 blocos na diagonal da chave (ou no eixo
  do tronco, na reta). O desenho põe o passo reto em cima do tronco e as curvas de raio 300 das chaves (o raio fixo do
  `desenhar`), e a linha vai de um passo antes de uma agulha até um passo depois da outra.
- **Os obstáculos:** discos em volta das vilas (raio + 64), das metrópoles de fora (raio + 100), das duas pontas
  (raio + 30), dos pátios planejados das outras metrópoles (o corpo e o tronco: meio comprimento + 40), do corpo do
  pátio das pontas (meio comprimento − 8: a linha sai dali) e dos vulcões (640). Um nó a menos do disco mais 0,75 da
  grade fica fechado.
- **A busca dos nós** (e com eles os pátios planejados, que viram obstáculo e trava) cobre o desvio da rota (2.000 na
  linha; 1.500 no ramal, mais 224 da agulha ao começo do A*) mais o `ALCANCE_DO_PATIO`: 520 (o raio maior) + 48 + 320
  + 448 (o tronco mais comprido), mais a trava do tronco (11), o disco (40) e a folga do nó (96), 1.483 blocos.
- **Perto da rodovia** (plano §3.9): a cada 16 blocos do caminho, se uma rodovia passa a menos de 48 e o ângulo entre
  as duas é menor que 45°, a rota paga 4 por bloco. Cruzar a 45° ou mais não paga.
- **O fechamento:** a menos de 4.000 (octil) do começo da reta final, a busca tenta fechar com 1 a 3 pernas
  octilineares, só com curvas de 45°, cada perna com espaço para os arcos de raio mínimo, sem obstáculo. A linha
  chega reta na chave (400 blocos). O ramal pode deslizar a porta até 32 de lado, para chegar reto sem um "S".
- **O arco em cordas** (trilho.md seção 4): cada vértice de 45° vira retas de inclinação 1/4, 1/2 e 3/4, com os
  vértices nos meios dos blocos; a dobra é de no máximo 14°, e o fim do arco cai num meio de bloco da perna seguinte.
  O raio é sorteado entre 224 e 384 (192 a 300 no ramal) e encolhe de 8 em 8 até 160 se a perna for curta; entre dois
  arcos sobra pelo menos um passo reto.
- **As travas:** a linha não existe se algum ponto passar a mais de 2.000 do segmento entre as pontas dela (é o que
  segura a localidade), se passar a menos de raio + 48 de uma vila ou raio + 40 de uma metrópole que não é ponta, se
  cair na região vulcânica, se passar em cima de um pátio (o corpo e o tronco, pelo eixo; nos do próprio pátio, a
  linha encosta no corpo só nos 48 blocos das pontas e no tronco só nos 240, a curva da chave), ou se for mais de 1,5
  vez a reta entre as pontas.
- O resultado é a lista de pernas (`Perna`: passos iguais de uma das 32 direções, saindo do meio de um bloco) e o
  `Trecho` com `Via.FERROVIA` (os vértices e um ponto a cada 4 blocos).

### O ramal e o "ao lado"
- 30% das vilas (o dado do ramal) cuja linha mais perto passa entre raio + 700 e 2.500 do centro ganham um ramal: o
  "desvio que leva a uma cidade menor".
- **A agulha:** na estação da linha mais perto do centro da vila, recuada min(1.200; 0,7 × (d − raio − 48)), numa
  perna reta da linha (32 blocos retos de cada lado) e a 520 ou mais das pontas. O ramal sai pela corda (a de 1/4 da
  linha reta, a de 3/4 da diagonal): a curva da agulha tem raio 224 e começa no ponto da agulha.
- **A porta:** cardeal, a mais perto da direção da agulha e a 15° ou mais das saídas das rodovias da vila, a raio +
  48 do centro (deslizada até 32 de lado). Os últimos 160 blocos são retos e planos: a plataforma da estação do M4A1b.
- **As travas:** tudo a até 4.000 da vila; longe das outras vilas, das metrópoles e dos pátios; sem cruzar linha
  nenhuma (a mãe, só depois da agulha) nem o ramal de semente menor de outra vila; a plataforma a 16 ou mais das
  rodovias; nos últimos 400, só cruzamento com rodovia a 45° ou mais; e no máximo 2 vezes a reta da agulha à porta.
- **"Ao lado":** a vila com uma linha a menos de raio + 400 do centro. É só um dado (`aoLado`: a linha, a estação e
  a distância), para a parada do M4A1b.

### Os donos das colunas (Desenho)
- Em cada passo do eixo dominante de cada perna, UMA coluna é dona: a do eixo menor `floorDiv(2·b·t + q, 2q)`, com o
  meio arredondado para cima (+x ou +z do mundo). O desvio do eixo para o meio da coluna sai em px, de −8 a 7, exato
  porque o passo da corda é de 1, 2 ou 4. A conta é inteira e não depende do sentido da perna. ⚠ Nunca pelo
  `Povoados.posicao`: nas inclinações 1/2 e 1/4 o eixo passa entre duas colunas, e o ponto flutuante daria dois donos
  ou nenhum.
- O `Dono` diz a coluna, a direção (de 0 a 15, as 16 direções mod 180°), o desvio, a dobra (no vértice: a direção que
  sai e o lado da meia via que sai, para a forma do vértice não ficar ambígua), a estação, o papel e a semente do
  trilho. Que bloco e que estado isso vira é da rodada 2 (a tabela de formas é da rodada 1b).
- **A coluna disputada:** LINHA antes de PATIO antes de RAMAL, depois o tronco (ordem 0) antes da via principal e a
  principal antes das laterais, depois a semente menor (`Desenho.PRIORIDADE`). A via que sai de outra perde as 2
  primeiras colunas na reta e as 3 primeiras na diagonal: "a agulha foi arrancada". Na chave do tronco é ao contrário:
  a linha que sai é LINHA e ganha, e quem perde as colunas é o tronco que segue (o FerroviasTest confere a dobra na
  coluna da agulha e o tronco de volta antes da 5ª coluna).
- A conta é pedida por retângulo (o chunk mais a folga): os donos de um chunk são os mesmos da linha inteira recortada.

### O perfil (PerfilDoTrilho)
- **A altura é o topo do lastro**, em blocos com fração (a superfície; o chão cru y tem a superfície em y + 1). Em
  px, de 2 em 2: `topoDoTrilho(...)` = 2·round(8·altura), que hoje só serve às medidas do perfil. ⚠ Desde a via contínua
  (07/10/2026) a altura do trilho construído é a `ObrasDoTrilho.topoDoLastro` (as bordas de cada passo em px inteiros, a rampa
  da passagem), e o greide passa pelo fio esticado (a seção "A via contínua").
- **O natural:** o chão cru (mais 1) a cada 32 blocos, com o espelho nas pontas, a mediana das 7 em volta e a média
  com peso no meio em ±4 estações (±128).
- **As pontas:** a linha fica plana no H do pátio nos 16 blocos de cada ponta (`Ferrovias.PONTA_PLANA`: na chave de
  lado, os dormentes dela ainda tocam os do tronco), com a diferença somada até 160 blocos depois
  ([[emendar-somando-a-diferenca]]); o ramal, na altura da linha mãe na agulha e 16 blocos depois (os dormentes ainda
  se tocam), e plano na plataforma.
- **As restrições** (um intervalo de estações com mínimo e máximo): as pontas, os pinos das passagens. Cada uma só
  entra se couber com todas as já aceitas, pelo teste aos pares (exato para a subida com faixas por intervalo); a que
  não cabe vira CORTADA. Depois, a soma da diferença em cada pino (some em max(64; 1,5 × diferença / subida)) e o
  envelope: as bordas mínima e máxima de cada estação, e uma ida e uma volta de "no máximo a subida desde o vizinho".
  A subida máxima, 1 em 40 na linha e 1 em 30 no ramal, vale entre toda estação, com as inseridas.
- **As obras**, pelo chão cru das estações regulares: TÚNEL onde o corte passa de 16 em 2 estações seguidas ou mais
  (as bocas onde o corte vale 16); VIADUTO onde o aterro passa de 10 (mais uma estação de cada lado se ali passar de
  6) e na zona do POR_CIMA; LEITO no resto e na zona do NIVEL. O pátio é todo PATIO.

### As passagens (os cruzamentos com as rodovias)
- **Onde:** só geometria. O trilho em pedaços de 1.024 blocos, as rodovias perto de cada pedaço (as da rede, nunca
  rua), e as polilinhas cruzadas em caixas de 32 pontos (`Ferrovias.cortes`). Sai a estação no trilho, a rodovia, a
  estação nela e o ângulo θ.
- **O tipo** (a regra da cancela, critica 2.4), com Δ = natural − topo do asfalto:
  - POR_BAIXO, só debaixo de uma ponte que a rodovia já tem (nos 3 pontos que o lastro cobre): o topo do lastro em
    ⌊asfalto mínimo⌋ − 6 ou menos (5 blocos livres debaixo do tabuleiro);
  - NIVEL (desde a cota do trilho, 07/10/2026), sem ponte, com θ ≥ 25° e a rodovia que alcança o trilho: as cotas (os
    topos inteiros do asfalto) que ela alcança, com o trilho a −10 ≤ Δ ≤ 8 delas; o trilho escolhe a cota e fica plano
    nela, e a rodovia vai até ela (a seção "A cota do trilho"). Antes: a rampa ≤ 1 bloco (quanto o trilho subiria
    atravessando a pista, seguindo o asfalto) e o topo do lastro PRESO no topo do asfalto (a regra da laje);
  - POR_CIMA, com θ ≥ 15° e até 10 de ajuste: o topo do lastro no topo do asfalto máximo + 6 na zona do tabuleiro;
  - CORTADA: o resto, e toda restrição que não cabe (as passagens vão em ordem de ajuste crescente).
- **Trilho contra trilho:** o de menos prioridade fica CORTADA ali, e o outro não ganha passagem nenhuma; o ramal
  que cruza a própria mãe a menos de 80 blocos da agulha não conta. Na malha medida não houve nenhum: o caminho é
  conferido com duas linhas de mentira (`oTrilhoContraTrilhoFicaCortadoSoNoDeMenosPrioridade`).
- O trilho lê o greide BASE da rodovia (`Greide.alturaBase`, o nível 0): ele é o mesmo antes e depois de o trilho
  perguntar. Desde a revisão de 08/10/2026, cada cruzamento vê a rodovia com as exigências dos trilhos de mais prioridade perto
  (a vista: o perfil deles), e o tipo sai dela. O greide FINAL (com as cotas das passagens de nível e os trechos fixos do POR_CIMA
  e do POR_BAIXO) é de todo o resto, e também sai igual em qualquer ordem.

### A localidade e os caches
- **A rede:** o centro de uma metrópole fica a 764 ou mais da borda do quadrado dela, então ±3 quadrados de
  metrópole (49 sorteios) em volta de m e de o acham tudo o que a regra precisa: 3 × 6.144 + 1.528 = 19.960 >
  16.384.
- **Os trilhos de um retângulo:** tudo de um par fica a até 3.368 do segmento entre os centros (o desvio de 2.000,
  mais a ponta da linha no tronco a até 520 + 48 + 320 + 448 do centro), então basta varrer os quadrados de metrópole
  do retângulo alargado de 16.384/2 + 3.368 = 11.560 (na região de 256, ±2 quadrados), e as vilas do retângulo alargado
  de 4.000 (o alcance do ramal). O ramal lê as linhas, e os ramais de semente menor a até 8.000; as linhas nunca leem
  os ramais.
- **O pátio e as linhas:** o pátio de m (com o tronco aparado) depende das linhas de m; as linhas leem só os pátios
  planejados (o rumo, o tronco inteiro e as chaves, que saem de `ligadas`, das rodovias, dos povoados, dos vulcões e do
  chão). Ninguém lê quem vem depois.
- **As regiões de 256** guardam os trilhos que passam a até 64 delas (as linhas sozinhas num mapa, todos noutro); o
  retângulo pequeno junta as regiões e o grande faz a conta direto, e os dois dão a mesma lista.
- Os caches seguem "get, calcular fora, putIfAbsent" (o perfil do ramal pede o da mãe no mesmo mapa), e os pares
  são guardados pela semente, nunca pela identidade do `Trecho`.

### Os sorteios
Todo dado usa uma semente com sal próprio, nunca a semente crua do povoado (plano §3.1), nos canais 1000 a 1099:
1000 quem tem trem; 1001 a ligação; 1002 o custo da curva; 1003 o raio dos arcos; 1004 as vias do pátio; 1005 o lado
delas; 1006 o ramal; 1007 o sentido da agulha; 1008 e 1009 o raio e a curva do ramal. A tabela `CANAIS` e o teste
conferem os pares (sal, canal). Desde a rodada 2, as vias do pátio são sorteadas pela metrópole (a semente dela com o
`SAL_PATIO`), e não mais pela ligação; o `SAL_TRONCO` só faz a semente do tronco (nenhum dado o usa).

### As ferramentas
- `/dd povoados RAIO PASSO NOME` desenha também a malha (as linhas em vinho, os ramais em ocre tracejado, os pátios
  com o tronco em lilás) e põe a contagem no JSON (km de linha, de ramal e de pátio; pátios, contados pela via
  principal, e agora iguais às metrópoles com pátio; vilas com ramal e ao lado). O desenho não mudou na rodada 2: o
  tronco é mais um trilho de papel PATIO.
- `/dd ferrovia perfil RAIO NOME`: o perfil das linhas e dos ramais perto, pela conta, com a parte de cada obra, os
  túneis por km, as passagens por tipo e o custo ([[05-ferramentas-de-teste]]).

### O bloco dono e a bitola (GeometriaDoTrilho)
- **As medidas** (px; a constante única da bitola é `MEIA_BITOLA`, lida pela passagem, pelo para-choque e, no
  M4A1b, pelos truques dos trens):

  | peça | medida |
  |---|---|
  | os trilhos | o eixo a ±12 do eixo da via (24 entre eles), 2 × 2, em cima dos dormentes |
  | os dormentes | 40 de comprimento (±20 do eixo), 4 de largura, 1 acima do lastro |
  | o topo do trilho | 3 px acima do topo do lastro (`TOPO_DO_TRILHO`) |
  | a laje do lastro do dono (desde a via contínua) | ±24,5 de lado (a coroa), em faixas de até 17, do plano da via ao pé do bloco |

- **O alcance:** o desenho passa até 1,62 bloco para as colunas vizinhas (medido desde a laje da via contínua; antes, 1,31; o
  teto do teste é 1,7). É só desenho: nenhum bloco é escrito fora da coluna do dono, e a luz é a do dono.
- **A altura:** desde a via contínua, o dono guarda o nível (de 2 a 17 px) e a rampa (a seção "A via contínua"); as colunas de
  camadas continuam de 2 em 2 px: o topo T (px absolutos) dá o bloco (`blocoDoTopo`, floorDiv(T, 16)) e as camadas
  (`nivelDoTopo`, de 0 a 7).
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
  o trilho arrancado com os dormentes: `Trilho.estado(...)` de uma curva SO_DORMENTES lança erro, e a curva arrancada é só o
  lastro (desde o lastro contínuo, 08/10/2026, o TRILHO_NA_CURVA de dormente nenhum: o dono só com a laje).
- **Na rodada 2**, a junção é o `FormaDoDono.forma(...)`: na dobra, os passos de quem chega e de quem sai
  (`Dono.rumoQueChega` e `rumoQueSai`, o rumo32) vão para `FormasDoTrilho.dobra(...)`. O `ladoDaDobra` do Dono (+1 ou −1)
  é outra coisa: diz só qual sentido da direção 'dobra' sai do vértice. O FormaDoDonoTest confere as 64 viradas, nos dois
  sentidos, pelos braços da forma.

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
  trilhos, só as três primeiras. A curva fica com a normal. O só o lastro (08/10/2026) não tem variante: é a laje só.

### Os blocos
| id | classe | estados | colisão e forma | item; solta |
|---|---|---|---|---|
| `lastro`, `cascalho` | Camadas | camadas 1 a 8 (8 = cheio, o padrão) | a camada inteira (2n px; a neve tira uma); firme como chão (forceSolidOn) | sim, pá; uma camada por camada |
| `lastro_inclinado`, `cascalho_inclinado` (a beira da via, 08/10/2026) | CamadaInclinada | nivel 1 a 16 (o canto mais baixo, px acima do pé) × cantos 0 a 64 (o padrão dos outros, até 2 px acima: CantosDoLastro): 1.040 cada | a colisão e o apoio até o nível; o contorno até o canto mais alto; a oclusão cortada em 15 px; firme como chão | sem item, pá (desde a revisão de 08/10/2026); as camadas do bloco base, uma a cada 2 px do nível |
| `trilho` | Trilho | rumo (x, noroeste, z, nordeste) × altura 0-79 (o nível de 2 a 17 px × a rampa de −2 a 2) × estado (inteiro, so_dormentes, so_lastro) × dormente (madeira, concreto): 1.920 (antes do lastro contínuo, 1.280) | a caixa do lastro até o nível; o contorno até o topo do trilho na borda mais alta (no so_lastro, até a borda mais alta do lastro) | sim, picareta (o rumo pelo olhar); nada |
| `trilho_na_curva` | TrilhoNaCurva | forma 0-71 × altura 0-47 (a rampa de −1 a 1) × dormente (madeira, concreto, nenhum: o só o lastro): 10.368 (antes, 6.912) | como o trilho | sem item; nada |
| `trilho_na_passagem` | TrilhoNaPassagem | forma 0-75 × metade × piso (asfalto, rachado, arenoso, empoeirado, painel): 760 | o bloco cheio, ou a laje | sem item; nada |
| `passagem`, `laje_de_passagem` | Block, SlabBlock | 1 e 6 (a laje: type × waterlogged) | cheio, laje | sim, picareta; ele mesmo |
| `para_choque` | ParaChoque | rumo 0-7 (de 45 em 45° a partir de +x; para onde o trem pararia) × altura 0-7 (o topo em 2 + 2a px, plano) × dormente: 128 | o lastro, os postes e a viga (passam para as colunas dos lados, os postes até 6 px e a viga até 12, como a cerca passa para cima; na diagonal, a viga é uma caixa no meio) | sim, picareta; nada |
| `trilho_solto` | TrilhoSolto | rumo 0-15 (de 22,5 em 22,5° na volta inteira: o erguido levanta a ponta para o rumo) × pose (deitado, erguido): 32 | 2 px deitado, 10 erguido | sim, picareta; nada |
| `trelica` | Trelica | axis (x, z) × peca (sobe, desce, cruz): 6 | o painel de 2 px | sim, picareta; ela mesma |

- **A treliça, pelo mundo:** a SOBE sobe para +x no eixo x e para +z no eixo z (o blockstate gira y = 90, que leva +x
  para +z); vista de +z (eixo x) ou de −x (eixo z), sobe para a direita. A Warren põe a SOBE onde a altura cresce com a
  coordenada da parede.
- **O trilho solto** tinha 8 rumos em meia volta: o erguido não é simétrico, e todo trilho encostado apontava para o sul
  (⛑ 07/10/2026, a revisão da rodada 1b; [[nada-com-cara-de-padrao]]). Agora são 16 (`RUMOS_DO_TRILHO_SOLTO`).

- O trilho, a curva, a passagem, o para-choque e o trilho solto **não soltam nada por enquanto**: a sucata é o M4c, como a
  do carro. A oclusão do trilho, da curva e do para-choque é a caixa do lastro cortada em 15 px
  (`GeometriaDoTrilho.TOPO_DA_OCLUSAO`, `Trilho.oclusao`): nunca o bloco cheio, ou o jogo trataria o dono como opaco (ver "A
  via contínua", "O modelo"). A colisão e o apoio vão até o nível. O trilho e a curva deixam a luz do céu descer sempre
  (`propagatesSkylightDown`; ver "A luz da via"), também quando o contorno é o bloco cheio.
- **O giro e o espelho da estrutura** (`Trilho.rotate` e `mirror`, o bloco de estrutura e os schematics; a geração não os
  usa): o rumo vira o da reta girada e a rampa troca de sinal quando o +u girado aponta para o −u da reta nova
  (`FormasDoTrilho.retaTransformada`, com as matrizes do StructureTemplate.transform do 1.20.1): sempre na meia volta, em
  metade das retas no giro de 90°, em 3 retas no espelho LEFT_RIGHT e em 1 no FRONT_BACK. O lado alto da via fica onde estava
  (⛑ 07/10/2026, a revisão da via contínua: antes o estado ficava igual e o trecho girado descia onde subia). A curva e o
  para-choque não giram com a estrutura.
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
  (não há arquivo; o nome diz o que desenhar: `trilho_f0_n2_r0_inteiro_madeira_normal`, "passagem_f12_meia_painel",
  "para_choque_r3_a7_concreto", "trilho_solto_erguido"); um BlockStateResolver por bloco põe em cada estado um
  MultiVariant (o jogo assa cada id uma vez só). O TRILHO sorteia as variantes com peso; o TRILHO_SOLTO gira o modelo
  inteiro pelo rumo (o giro do Variant, com o sinal de `anguloDoJogo`) e inclina o erguido em volta de z.
- **Os cuidados:** a UV é explícita em toda face (a automática de uma caixa fora do bloco leria fora do desenho, no
  atlas); o pai é minecraft:block/block (as posições de item); a oclusão de ambiente fica desligada (calculada no dono,
  ficaria errada sobre a coluna vizinha); as faces de baixo do que está apoiado não são desenhadas; as faces do lastro e
  do piso no contorno do bloco somem quando o vizinho as cobre.
- **Os itens** (`lab/gera_ferrovia.py`): o do trilho, o do para-choque e o do trilho solto apontam para os modelos
  "block/ferrovia/…" (`trilho_f0_n2_r0_inteiro_madeira_normal`, `para_choque_r0_a0_madeira`), menores que um bloco (o desenho
  passa da coluna).
- **A via contínua** (07/10/2026): o TRILHO e o TRILHO_NA_CURVA não usam mais um MultiVariant por estado; o modelo de cada um é a
  `ViaContinua`, que monta e guarda os quads de cada estado quando ele aparece (a seção "A via contínua", "O modelo"). O só o
  lastro (08/10/2026) é a chave "trilho_f<forma>_n<nível>_r<rampa>_lastro", a laje só (a seção "O lastro contínuo").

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
  virada de R = 48, a agulha) e, a partir de z + 70, as rampas da via contínua (a reta subindo 1 px por bloco, a do metrô 2 px, a
  diagonal e a virada de R = 48 subindo 1 px por passo; `rampas()` do VitrineDoTrilho). As formas ficam nos níveis 2, 8 e 16 px; as
  vizinhas, 1 ou 2 px abaixo do dono mais baixo em volta. A conta de onde vai cada peça é a `VitrineDoTrilho.lugares()`. Desde o
  lastro contínuo (08/10/2026), o só o lastro: as 76 formas só com o lastro nos níveis 2, 8 e 16 (três painéis a partir de z +
  128, `LASTRO_Z`) e as mesmas quatro rampas com o meio arrancado (`rampasArrancadas()`, a partir de x + 160, z + 108: a reta e a
  do metrô com um quarto inteiro, um só com os dormentes, um só com o lastro e um inteiro de novo; a diagonal também; na virada, as
  cordas e as dobras só com o lastro), para a foto do lastro sem degrau ao lado da via inteira.
- **Sem jogo:** o PreviaDoTrilhoTest desenha a vista de cima com as texturas de verdade (a face de cima de cada caixa)
  e salva os PNG na pasta da variável DEVILSDEN_PREVIAS (ou no temporário do Java): as retas e as diagonais com o
  para-choque e os trilhos soltos, a virada de R = 300 (inteira e de perto nas dobras), a agulha, as 76 formas e a
  passagem; desde a via contínua, também a rampa vista de lado (`previa_rampa_de_lado.png`: em cima o jeito de antes, embaixo o
  de agora). É para o agente conferir a geometria; quem aprova é a foto no jogo.
- ⚠ `VitrineDoTrilho.pernas(...)` faz os donos de uma polilinha com a mesma conta do desenho, mas **não é** o Desenho da
  rede: serve à vitrine e à prévia.

### A entrada: o cruzamento (CruzamentoDeNivel)
Um record puro: a rodovia, a estação do cruzamento nela, o trilho (a polilinha da linha, como um Trecho), a estação no
trilho e o ângulo entre os dois. Quem acha os cruzamentos e decide que este é de NÍVEL é a malha da ferrovia (a outra
parte); a sinalização só lê o resultado. Os trechos são comparados pela semente, nunca pela identidade (o cache dos
trechos recria o record).

### O plano (SinalizacaoDaPassagem)
Conta pura: devolve os blocos de cada mão (o pé, os postes, o sinal e a cruz, com o estado e o giro), a ficha da
cancela de cada pé, as placas de aviso e as **reservas** na rodovia. Quem escreve no mundo é o EscritorDaPassagem.
- **A semente:** a do trilho, a da rodovia e a do ponto, misturadas com o sal próprio (`SAL_PASSAGEM`); os sorteios
  são o dado do Povoados sobre ela, nos canais de 1100 a 1119 (a faixa 1100-1149 da passagem, plano 3.1; `C_CENA = 1100`).
- **O lugar do mastro:** o primeiro acostamento antes do cruzamento (de 2 a 40 blocos), do lado do trilho de onde vem
  quem chega, a 4,5 ou mais do eixo do trilho, com a ponta da lança abaixada (a de verdade: o pivô atrás do mastro e o
  desvio de ±4°) a 3 ou mais dele (o vagão passa); com o chão debaixo da lança abaixada no máximo na laje, meio bloco
  acima do pé (no degrau do greide a pista do lado sobe um bloco, e no monte de areia também: procura adiante); fora de
  outra rodovia, do trecho destruído e da ponte. O pé fica em cima do acostamento (o greide da coluna + 1).
- **A cena** (por passagem) e **os estados** (por mão), proposta do agente tirada do estudo (cancela.md, 6.3):

| cena | chance | as lanças |
|---|---|---|
| FECHADA | 30% | abaixadas (a da mão B, 25%: quebrada) |
| ABERTA | 20% | levantadas (a da mão B, 30%: sem lança) |
| ABANDONADA | 33% | cada uma por si: abaixada 20, levantada 20, quebrada 25, no chão 20, sem lança 15 |
| ARRASADA | 10% | no chão ou sem lança; o mastro derrubado (60%) ou sem o topo (40%) |
| SEM CANCELA | 7% | nenhuma: o pé é um poste comum (a passagem que nunca teve cancela) |

  Fora da arrasada, o mastro fica inteiro (85%), sem o topo (10%: o sinal e a cruz deitados no chão) ou ausente (5%:
  só o pé). Sem o topo, o alto do mastro é o toco partido (o PecaDoPoste, com as lascas para o lado em que o topo deitou;
  sem a peça deitada, para longe do trilho): o POSTE de estado 1 do plano, o rumo de 4 no giro. Desde as juntas em toda
  parte (07/10/2026, [[08-cidades-e-estradas]]); antes, o cano cortado reto. O `oMastroSemOTopoAcabaNoTocoComAsLascas` do
  SinalizacaoDaPassagemTest confere (pela conferência das juntas: nenhum cano em pé cortado reto). O sinal: apagado 55, quebrado 30, falta uma luz 15. A cruz: inteira 45, desbotada 35, meia 20, e torta
  (girada um passo de 22,5°) em 20%. Dois postes em 40%; a lança desbotada em 35%.
- **A lança:** abaixada, erguida de 0 a 3°; levantada, de 72 a 88°; quebrada, o toco de 0,6 a 1,8 bloco pende de 5 a
  25°, só até a ponta encostar no chão mais alto debaixo dele (a laje da pista), e o resto fica no asfalto debaixo da
  quebra, girado até ±35°. O comprimento é a distância do pivô ao meio da pista menos 0,3.
- **As peças deitadas** (o pedaço da lança, a lança inteira no chão, o mastro caído) são desenho, não bloco: só entram
  onde o chão debaixo do corpo delas (todas as colunas a até 0,1 do eixo da lança e a até 0,15 do cano do mastro) é
  plano pela conta (a mesma regra da Estrada: a laje no meio bloco, o buraco, a areia, a borda esfarelada, o trecho
  destruído), longe do trilho e sem encostar uma na outra. As abas do mastro deitado (o sinal e a cruz, de frente para
  cima, até 0,69 do eixo) não caem em chão mais alto nem fora da faixa: no corte, o talude fica um bloco acima. Por
  isso o mastro deitado quase nunca cabe no acostamento de 1 bloco e fica atravessado na pista. Procuram primeiro o
  acostamento, para longe do trilho; depois atravessadas na pista, saindo do pé; depois o acostamento para o lado do
  trilho; por fim atravessadas na pista já no asfalto (no trecho com a laje). Sem lugar, a lança no chão vira "sem
  lança" e o mastro caído vira "ausente".
- **As reservas:** um retângulo {estação de, estação até, lado de, lado até} por mão (o pé, a caixa, a lança e as peças
  deitadas, com 0,6 de folga) e por placa, o mesmo formato das reservas da Sinalizacao, para os carros e os postes
  desviarem. Só geometria e o greide da rodovia: as reservas não leem o perfil do trilho. ⚠ Desde a cota do trilho (07/10/2026),
  o greide da rodovia que elas leem é o FINAL, que pede as exigências ao `PerfilDoTrilho` (as cotas e os fixos) e, por elas, o
  perfil dos trilhos que a cruzam: a altura depende do perfil, a posição não (a seção "A cota do trilho" e a trava de
  coerência do plano §3.11, em "Da cota do trilho").
- **A placa de aviso:** a Placa do mobiliário, do tipo passagem (o bloco `placa_passagem`), no acostamento da direita,
  virada para quem chega, fora do trecho destruído, da ponte, de outra rodovia e dos postes de luz; inteira 45, torta
  22, caída 15 (atrás do pé, se o chão for o mesmo), toco 12, sumida 6; furada 30%.

### A lança em qualquer ângulo (FichaDaCancela, PoseDaCancela, CancelaRenderer)
- **A ficha** (FichaDaCancela) diz tudo o que o desenho põe em volta do pé: a lança (o estado, o rumo, a erguida, o
  comprimento, a desbotada), o pedaço no chão e o mastro deitado (a posição, o rumo, a inclinação, os postes, o sinal e
  a cruz). Fica guardada no pé (CancelaBlockEntity, pelas EtiquetasDaCancela) e vai para o cliente com o chunk, como a
  do carro.
- **A pose** (PoseDaCancela) é a lista de giros e peças, uma conta só para o desenho (o PoseStack) e para a conta (a
  Matriz daqui, que faz o que o PoseStack faz). É o lugar da convenção do sinal
  ([[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]]): o rumo é o do Carro.rumo (0 sul, 90 oeste, vetor
  (-sen, cos)); o +X da peça vira o rumo com `girarY(-rumo - 90)`; a erguida é o giro em Z. As peças são modelos de
  bloco (não ModelPart): os giros não invertem ([[../aprendizados/o-modelo-invertido-inverte-a-rotacao]] vale só para
  o modelo de entidade).
- **O pivô fica atrás do mastro** (o +Z da caixa, do lado do trilho; `PIVO_Z` = 13,75 px), e a frente da caixa (o -Z,
  `frenteDaCaixa` = o rumo da lança - 90) é o lado de quem chega, para onde o sinal e a cruz olham. ⛑ 07/10/2026 (a
  revisão): com o pivô na frente, do lado das luzes, a lança levantada se inclina para a pista e atravessava a caixa
  de luz do lado da pista em 1.014 de 1.315 levantadas nos mastros inteiros; atrás, onde o sinal e a cruz não têm
  nada, nenhuma. A vitrine escondia: punha todos os sinais olhando para o norte e as lanças em rumos soltos.
- **As peças** são os estados do bloco `peca_da_cancela` (sem item, nunca posto no mundo): a caixa, o contrapeso e os
  gomos da lança (a listrada, a ponta com o refletor e a ponta partida, e as desbotadas). A lança é feita de gomos de
  1 bloco (a listra branca de 8 px emenda de um para o outro) e o último esticado de 0,5 a 1,5. O mastro deitado usa
  os próprios blocos (o poste, o sinal e a cruz), deitados com a frente para cima.
- **O renderizador** (CancelaRenderer) desenha com o renderSingleBlock, a luz do lugar de cada grupo e até 96 blocos (desde a R-A2 da
  Alpha, 19/11/2026, vezes o fator `CANCELA` do `Desenho` do núcleo, que a G3 escreve; hoje 1,0).
  Ele pede para ser desenhado fora da tela do pé (a lança passa do bloco); por isso passa pela **guarda do quadro**.

### A guarda do quadro (GuardaDoQuadro)
Conferido no código do 1.20.1 (07/10/2026): o BE que pede para ser desenhado fora da tela entra nas duas listas do
chunk (a da seção e a global) e é desenhado duas vezes por quadro numa seção visível; a lista global não passa pelo
frustum. A guarda (no client das Ruínas, para os carros e os trens usarem também) deixa desenhar uma vez por quadro e
só se a caixa do desenho estiver no campo de visão, pelos eventos START e AFTER_SETUP do Fabric.

### Os blocos e a arte
| bloco | o que é | estados |
|---|---|---|
| `cancela` | o pé (o cano de 4 px com a base de concreto), com a ficha | inteira, toco |
| `sinal_da_ferrovia` | a travessa com as duas caixas de luz, as viseiras e os fundos pretos | apagado, quebrado, falta_uma; rotation 0 a 15 |
| `cruz_da_ferrovia` | o X de 20 px na frente do mastro, recortado (cutout) | inteira, desbotada, meia; rotation 0 a 15 |
| `placa_passagem` | a placa de aviso (a Placa do mobiliário) | os da Placa (inteira, torta, caida, toco; furada) |
| `peca_da_cancela` | as peças do desenho (sem item) | caixa, contrapeso, lanca, ponta, partida e as desbotadas |

- **Os 16 giros** do sinal e da cruz seguem o letreiro em pé do jogo: a frente olha para o rumo r × 22,5. O blockstate
  só gira de 90 em 90; o resto é o giro dos elementos (-45, -22,5, 22,5), e o pedaço do mastro não gira. O
  `lab/gera_cancela.py` confere, para cada giro, que a frente olha para o rumo certo (o elemento gira pela mão direita
  em +Y, o contrário do y do blockstate: conferido no FaceBakery e no BlockModelRotation do 1.20.1).
- **As texturas** (`lab/gera_texturas.py`, sementes 9601 a 9614): `lanca` e `lanca_desbotada` (o vermelho no meio, o
  branco nas pontas), `caixa_da_cancela` (a chapa ocre com os parafusos), `sinal_fundo`, `sinal_lente`,
  `sinal_lente_quebrada`, `cruz_da_ferrovia`, `cruz_desbotada`, `cruz_meia`, `cruz_verso` e `cruz_meia_verso` (com o
  recorte), e a placa de aviso (`placa_passagem`, a furada e os versos). A silhueta da placa foi ajustada pela prévia
  ampliada ([[../aprendizados/o-icone-pequeno-engana]]): colada na borda preta do losango, lia como uma faixa.

### Como entra no mundo (EscritorDaPassagem)
O escritor põe o que cai no chunk: de baixo para cima em cada coluna, parando no primeiro bloco que não cabe (cabe:
ar, planta sem água, entulho); o pé recebe a ficha. Desde a rodada 2, o Trilhos escreve com ele, no passo dos trilhos
(a seção "A construção no chunk"): o plano de cada cruzamento sai das PassagensDaRodovia, e só os de NÍVEL de verdade
(o perfil) são escritos. O daEstrada da Estrada conta a cancela, o sinal e a cruz (o chão e o corte não os tratam como
chão); os postes de luz, as placas da rodovia e a Frota leem as reservas. A vitrine (`/dd cancela vitrine`,
[[05-ferramentas-de-teste]]) também usa o escritor.

## A via contínua (o ajuste do dono de 07/10/2026, antes do M4A2)

### O pedido e o defeito
O dono, vendo as fotos do M4A1 ([[../design/01-capitulo-1-ambientacao]], "O M4A1 visto pelo dono, e os ajustes antes do M4A2",
o item 2): "o trilho do bloco superior não se conecta ao do bloco inferior, o que fica estranho. É essencial que a transição entre
blocos em níveis diferentes seja fluida. Por exemplo, se um trilho está no nível 63, o próximo no nível 64 e o seguinte volta ao
nível 63, há um bloco isolado. Ao ajustar os trilhos, poderíamos tornar a linha mais linear para evitar esse aspecto estranho."
Medido nas fotos (`docs/design/fotos/m4a1a/reta.png`, `docs/design/fotos/m4a1b/m4a1b_f_na_linha.png`): cada bloco dono era plano,
o topo do lastro subia de 2 em 2 px de um bloco ao outro, e na rampa o trilho de um acabava e o do seguinte começava 2 px acima (o
degrau, e a cada 16 px o bloco de baixo virava o de cima); o greide seguia o chão de perto e fazia lombadas curtas (a mais curta
medida, 18 blocos entre duas viradas). Os dois consertos, propostas do agente:

### O greide linear (PerfilDoTrilho.linearizar, FioEsticado)
- **O corredor:** o greide que o perfil já fazia (o natural, as pontas, as passagens, a soma da diferença, o envelope) vira o meio
  de um corredor de `FOLGA_DO_GREIDE` = 2 blocos para cima e para baixo, apertado pelas restrições aceitas (as pontas planas, a
  plataforma, o pino do NÍVEL, o vão do POR_CIMA e do POR_BAIXO, a agulha do ramal).
- **O fio esticado** (`FioEsticado.esticar`, o "taut string"): o caminho mais curto de uma ponta à outra dentro do corredor. Retas
  longas de subida constante, que só dobram encostadas numa borda. A subida máxima continua valendo (o greide de antes cabe no
  corredor, e o fio é o de menor subida máxima: a prova está na classe), e não sai lombada curta: entre uma dobra no teto e a
  seguinte no piso o chão de referência anda pelo menos a largura do corredor, então a distância entre duas viradas soltas passa de
  2 × FOLGA / subida (160 blocos na linha, 120 no ramal); com um pino, de FOLGA / subida (80 e 60).
- **As curvas verticais** (`FioEsticado.curvas`): cada dobra vira a parábola tangente às duas retas, de `RAIO_VERTICAL` × |Δg|
  blocos (1.600 na linha, 1.000 no ramal; Δg de 1 em 40 dá 40 blocos), no máximo a metade de cada reta vizinha e o que afasta
  `DESVIO_DA_CURVA` = 0,5 bloco da dobra; encurtada à metade até caber nas restrições duras (num pino, a dobra fica seca).
- **A ida e a volta do envelope** de novo, por garantia, e as obras (o túnel, o viaduto) pelo greide novo.
- **A plataforma do ramal** termina num múltiplo de 2 px (`noPar`): o para-choque só tem as alturas de 2 em 2 px.
- O metrô usa o mesmo fio no tubo dele (PlantaDoMetro.greideLinear, [[11-o-metro]]).

### A altura da via, as bordas e o dono (ObrasDoTrilho, Desenho.passo)
- **⚑ A altura da via** (`ObrasDoTrilho.alturaDaVia`, blocos, contínua): o perfil e, perto de uma passagem de NÍVEL, a rampa até a
  pista. Uma conta só, da estação: o dono, as vizinhas, a berma e os trens leem daqui.
- **O passo do dono** (`Desenho.passo`): o pedaço do eixo que o modelo do dono desenha (de meio passo antes a meio
  depois do dono; no vértice, meio passo de cada perna), pela conta inteira das pernas, sem procurar colunas. Os passos ladrilham o
  trilho: a ponta de um é o começo do seguinte.
- **⚑ A borda** (`topoNaBorda`): o topo do lastro na borda de um passo, arredondado ao px inteiro. É o número que os dois donos
  vizinhos dividem: o de trás acaba nele e o da frente começa nele. Daí a continuidade: nenhum degrau, em reta, diagonal, corda,
  dobra, agulha, pátio e na divisa vertical dos blocos.
- **O dono** (`bordasDoDono`): as duas bordas na orientação da forma (a ENTRADA é a ponta −u dela; o trilho pode andar
  contra o u, `paraFrente`). O bloco fica na linha da borda mais baixa (`GeometriaDoTrilho.linhaDoDono` = ⌊(S − 2)/16⌋: o nível de 2
  a 17 px, nunca 0 ou 1, onde a cama cheia de baixo e as vizinhas ficariam no plano da laje) e o estado guarda o NÍVEL (a borda mais
  baixa, px acima do pé do bloco) e a RAMPA (saída − entrada, px).
- **⚑ O topo do lastro contínuo** (`topoDoLastro`, px com fração): em linha reta entre as duas bordas do passo que contém s, o
  mesmo plano que o modelo desenha. O topo do trilho é este mais o `TOPO_DO_TRILHO`: é A função da altura do trilho dos trens e das
  máquinas (o `PerfilDoTrilho.topoDoTrilho`, de 2 em 2 px, fica só para as medidas do perfil).
- **A rampa da passagem de NÍVEL** (ex-coluna a coluna, agora pela estação): a diferença até o topo do acostamento menos
  `EMBUTIDO` (o topo do trilho de lastro encontra o do trilho embutido: 2,9 px abaixo do acostamento) inteira na pista e sumindo
  (Greide.suave) ao longo de max(talude, `RAMPA_DO_NIVEL` × |diferença|) blocos depois da borda dela (96 por bloco de diferença: a
  rampa sobe até 0,25 px por bloco e cabe, com a subida do greide, no px por passo que a curva guarda). As rampas de duas passagens
  perto se somam. Medido: entre donos de lastro, 0 px; do último de lastro para o embutido, 0,1 px (o `ACIMA_DO_PISO` e o
  arredondamento); na pista, o degrau da própria pista (a laje contra o acostamento, 8 px). ⚑ Desde a cota do trilho (abaixo),
  a diferença é zero (a rodovia plana na cota, o trilho em cota − EMBUTIDO) e a pista não tem mais laje: a rampa fica para a cota
  que a rodovia recusar (nenhuma nos mundos medidos).

### O modelo (GeometriaDoTrilho, ModelosDosTrilhos)
- **O plano da via:** cada caixa leva o gradiente (gx, gz: px de subida por px andado); y0 é a base no meio dela. O topo do lastro
  sobe em linha reta da borda de entrada à de saída, ao longo do eixo (`Plano`); na dobra, cada meio passo tem o seu plano, com a
  mesma subida por px de eixo (no vértice os dois se encontram na altura do vértice; na meia-esquadria dos trilhos, dentro do
  bloco, sobram até 0,2 px entre os dois meios; nas bordas, nunca).
- **A laje do lastro** (a peça LAJE, nova): a cama da via na largura da coroa, `MEIA_LAJE` = 24,5 px de cada lado do eixo (a
  coroa e meio px: a face de lado fica na frente da da vizinha, que no mesmo plano brigaria), em faixas de até 17 px (a textura
  não estica), com o topo no plano e a base até o pé do bloco (cobre a cama de baixo e as vizinhas). Na dobra, os cantos da ponta
  de cada meio que ficam no vértice vão para a meia-esquadria (`deformar`: as duas lajes se encontram sem fresta nem sobra). A laje
  das formas de curva fica `ABAIXO_DA_LAJE_NA_CURVA` = 0,2 px abaixo (na agulha a laje do desvio passa por cima da da linha por uns
  10 blocos, no mesmo plano; 0,05 px ainda piscaria de longe); o trilho não desce na curva (emenda exato com o da reta); os
  dormentes da curva continuam 0,05 px abaixo.
- **As vizinhas da coroa** (as camadas): 1 ou 2 px abaixo da borda mais baixa dos donos que encostam nelas
  (`GeometriaDoTrilho.topoDaVizinha`), nunca no plano da laje (as faces de cima brigariam) nem acima (furariam a laje); o ombro 4 px
  abaixo delas; a berma 8 px abaixo da referência da estação (`ObrasDoTrilho.topo`, a vizinha da borda ali). O antigo "maior T dos
  donos que encostam" saiu: os dormentes ficam em cima da laje do próprio dono. ⛑ Desde a beira da via (08/10/2026), o lastro e
  o cascalho inclinados, pelos cantos (de 1 a 2 px abaixo do lastro contínuo em cada canto; o ombro 4 e a berma 8 abaixo deles):
  a seção "A beira da via".
- **⚑ `GeometriaDoTrilho.deformar`** é o vértice como o jogo o desenha: a caixa plana (o FaceBakery já girou), a
  subida pelo plano e a meia-esquadria da laje. O cliente e os testes usam esta conta, e só ela.
- **O cliente** (`ModelosDosTrilhos.ViaContinua`): o TRILHO e o TRILHO_NA_CURVA têm um modelo só por bloco (um UnbakedModel comum,
  sem FabricBakedModel), que monta os quads de cada estado na primeira vez que ele aparece e guarda (um ConcurrentHashMap que as
  threads da montagem dos chunks dividem: get, montar fora, putIfAbsent, para nenhuma esperar a montagem da outra). Cada face de
  cada caixa é assada pelo FaceBakery do jogo (a mesma UV e o mesmo giro dos elementos), e cada vértice vai por `deformar`; a
  direção da face é a do quad inclinado (FaceBakery.calculateFacing), sem esconder face nenhuma pelo vizinho. O TRILHO sorteia as
  variantes pela posição com a conta do WeightedBakedModel do jogo. Assar tudo de uma vez seriam 12.032 modelos (~102 MB, a
  conta do GeometriaDoTrilhoTest.aContaDosModelos, 07/10/2026); assim, ~8,7 KB por estado que aparece. Os nomes
  "block/ferrovia/trilho_f<forma>_n<nível>_r<rampa>_..." continuam (o item e os testes); o caminho do JSON sai plano.
- **⚠ A luz: o dono nunca é opaco.** O modelo não usa a oclusão de ambiente, e o jogo acende cada face pela luz flat: a face que
  ele chama de rente pela luz do vizinho daquele lado, e todas as outras pela luz da posição do próprio dono
  (ModelBlockRenderer.renderModelFaceFlat, conferido no código do 1.20.1; o Indigo da Fabric API faz a mesma conta). Quais faces o
  jogo chama de rentes (mais do que este texto dizia: ⛑ 07/10/2026, as fotos da divisa) e por que nenhuma face da via que não olha
  para cima é rente desde então: "A luz da via", logo abaixo. Com o nível 16 ou 17, a caixa do lastro é o bloco cheio; se
  fosse também a oclusão, o jogo chamaria o dono de opaco (isSolidRender: a luz guardada ali é 0) e essas faces sairiam escuras:
  a divisa de toda rampa, o pátio inteiro (nível 16) e o para-choque de altura 7. Por isso a oclusão é cortada em 15 px
  (`GeometriaDoTrilho.TOPO_DA_OCLUSAO`; o `nenhumDonoEOpaco` do GeometriaDoTrilhoTest confere as 136 alturas pela conta do
  Block.isShapeFullBlock). Abaixo de 16 px ela é o próprio nível, como antes (esconde o topo do bloco de baixo); a colisão
  continua até o nível. ⛑ 07/10/2026, a revisão da via contínua: antes o nível ia só até 14 px, e nunca acontecia. A conferir
  no jogo: `/dd ferrovia ir divisa`, `rampa_curva`, `patio`, `para_choque` e a vitrine.
- **Os estados:** o TRILHO tem a ALTURA 0 a 79 (o nível de 2 a 17 × a rampa de −2 a 2: o metrô sobe 2 px por fileira), o
  TRILHO_NA_CURVA 0 a 47 (a rampa de −1 a 1: a linha e o ramal sobem até 1 px por passo), o PARA_CHOQUE a altura 0 a 7 (o topo em 2
  + 2a px, plano). 1.280 estados de reta e 6.912 de curva (antes, 128 e 1.152); a FORMA (o contrato salvo no chunk) não mudou. ⚠ A
  propriedade `nivel` (0 a 7) saiu dos três blocos: um mundo de teste antigo perde a altura dos trilhos (nada foi publicado,
  [[nada-publicado-ainda]]). A memória das tabelas de estado do jogo (o ArrayTable de vizinhos de cada estado, conferido no código
  do 1.20.1), estimada em ~4 KB por estado: ~32 MB (antes, ~5 MB). Se pesar, a curva com a borda de 2 em 2 px cai para 3.456
  estados (e a rampa vira de 2 em 2 px, menos lisa). ⚑ Desde o lastro contínuo (08/10/2026): 1.920 de reta (o ESTADO so_lastro) e
  10.368 de curva (o DORMENTE nenhum), ~48 MB (a seção "O lastro contínuo"). Desde a beira da via (08/10/2026), mais 2.080 do
  lastro e do cascalho inclinados: 14.368, ~56 MB (a seção "A beira da via").

### A luz da via (as fotos da divisa, 07/10/2026)
- **O defeito** (as primeiras fotos da via contínua no jogo, o mundo teste_m4l, a divisa em x −19761, z −4037, y 73:
  `docs/design/fotos/ajustes-m4a2/conferencia/conf_divisa.png`, `zoom_divisa.png` e `conf_divisa_ao_longo.png`): um retângulo
  preto no lado da laje, uns 3 a 4 blocos de comprido e 4 a 5 px de alto, logo abaixo das pontas dos dormentes onde o dono troca
  de bloco; as pontas dos dormentes e um fio nos lados dos trilhos, pretos, ali. Com o brilho da foto multiplicado por 6, o
  retângulo mostra a textura do lastro: é uma face acesa com a luz 0, não um buraco (o cliente não esconde face da via, e o teste
  confere). **Só a divisa tem luz 0** (medido pixel a pixel na revisão de 08/10/2026): no `zoom_divisa.png`, os 5.404 pixels de luz
  ~0 (a soma das cores abaixo de 24) ficam todos na parte esquerda (x < 192), na divisa; `conf_rampa.png` tem 2, e
  `conf_crista.png` e `conf_rampa_curva.png`, nenhum.
- **⚠ A trava de coerência: os dormentes escuros não são luz.** A primeira versão desta nota dizia que os "dormentes com o lado
  preto ao lado de dormentes normais" (os 4 ou 5 à direita do zoom) e os pontos escuros de `conf_rampa.png`, `conf_crista.png` e
  `conf_rampa_curva.png` eram o mesmo defeito. A medida diz outra coisa: são o **dormente podre** (a variante `PODRE` do TRILHO, o
  primeiro dormente do dono, peso 18 em 100 na madeira), aceso com a luz normal. O lado dele sai (17,13,11), que é a linha 10 da
  `dormente_madeira.png`, (30,24,20), vezes 0,567; o lado do dormente normal sai (39,31,25), a linha 4, (69,55,44), vezes a mesma
  sombra. O topo dele, (76,66,56) e (54,47,40), é o topo podre (as linhas 6 a 9). Os 2.234 pixels do zoom com a cor do lado podre
  ficam todos fora da divisa. A linha 10 sai das cores quase pretas #1E1814, #29211B e #332A22 do `lab/gera_texturas.py`. O
  conserto da luz não muda esses dormentes, e a luz não foi mexida por causa deles.
- **O lado podre clareado (08/10/2026, proposta do agente):** o dormente podre é proposta do agente (as variantes do TRILHO, do
  estudo), não pedido do dono; quem leu o lado quase preto como defeito foi a conferência das fotos, não o dono. Por isso a
  decisão ficou no projeto, sem pergunta: a linha 10 da `dormente_madeira` passou de #1E1814/#29211B/#332A22 para
  #2E241C/#382C22/#43352A (ainda mais escura que o lado bom, #3A2E25 a #504033, mas madeira e não um buraco); o peso 18 e o topo
  podre ficaram.
- **A conta do jogo** (ModelBlockRenderer.calculateShape e renderModelFaceFlat, conferidos no código do 1.20.1 com
  `lab/fonte_mc.py`; o Indigo da Fabric API faz a mesma em AbstractBlockRenderContext.flatBrightness; o Sodium não está no pack e
  não foi conferido): sem a oclusão de ambiente, cada face é acesa com a luz de UMA posição, a do dono, ou a do vizinho para onde
  a face olha quando ela é "rente". Rente é a face paralela ao lado do bloco (as 4 coordenadas daquele eixo iguais) que fica **no
  lado do bloco ou além dele**, e, quando a colisão do bloco é o cubo cheio, **toda face paralela, onde estiver**. Os vértices não
  escolhem mais nada (sem a oclusão de ambiente não há luz por vértice): um vértice abaixo do pé do bloco não lê a luz do chão, e
  nenhuma face da via olha para baixo. A regra, para qualquer modelo que passe do bloco:
  [[../aprendizados/a-face-paralela-pega-a-luz-do-vizinho]].
- **⚠ A trava de coerência: o texto de antes estava incompleto.** A nota "A luz: o dono nunca é opaco" (a revisão da via contínua,
  07/10/2026) dizia que só a face rente a uma face do bloco lia o vizinho e que os lados dos trilhos e dos dormentes liam o dono.
  O código do jogo e as fotos dizem outra coisa em dois casos: (1) a face paralela além do lado do bloco (o lado da laje, a
  24,5 px do eixo; as pontas dos dormentes, a 20 px; o lado de fora dos trilhos) lê a coluna vizinha, em todo nível; (2) o dono
  de nível 16 e 17 tem a colisão cheia (anda-se no topo do bloco), e então toda face paralela, também os lados de dentro dos
  trilhos e dos dormentes, lê o vizinho daquele lado. A nota foi corrigida; vale o código do jogo.
- **Por que só na divisa:** a vizinha da coroa fica 1 ou 2 px abaixo da laje (`topoDaVizinha`), e só no nível 17, o último antes
  de a via passar para o bloco de cima, ela é a camada cheia de 16 px: o bloco cheio, opaco, com a luz 0 guardada nele. Ao longo da
  via, o vizinho do último dono de nível 17 é a cama cheia debaixo do dono seguinte, já no bloco de cima. Daí o retângulo (o lado
  da laje dos donos de nível 17), o fio nos lados dos trilhos e as pontas pretas dos dormentes ali. Em todo outro nível a vizinha
  ao lado do dono é camada parcial ou ar, e a face lida por ela sai acesa (o `aVizinhaDaDivisaEOpaca` confere de topo em topo).
- **⚑ O conserto** (`GeometriaDoTrilho.inclinarParaALuz`, que o cliente chama em todo quad da via contínua, depois do `deformar`):
  a face que não olha para cima e é paralela ao eixo dela (com folga: menos de 1/256 px de espessura naquele eixo) tem a aresta
  dos vértices 0 e 1 levada `INCLINACAO_DA_LUZ` = 1/128 px (1/2048 de bloco) **para dentro** da caixa, ao longo do eixo. A face
  gira em volta da aresta oposta, continua plana e com a mesma direção (a sombra de lado do jogo não muda), deixa de ser paralela,
  e o jogo a acende pela posição do dono: ela nunca é opaca (a oclusão cortada em 15 px) e guarda a luz do ar da via (o dono deixa
  a luz do céu descer, como o ar: o item abaixo). As faces de cima ficam exatamente como estavam (o topo da laje, dos dormentes e
  dos trilhos: a continuidade não muda), acesas pelo dono ou pelo bloco de cima, o ar sobre a via. Vale para toda forma da via
  contínua: a reta, a diagonal, a corda, a dobra, a agulha (donos de forma comum que se cruzam), o pátio (nível 16), o metrô e as
  partes que passam para as colunas vizinhas. 1/128 px passa folgado do 1e-5 de bloco com que o Indigo chama duas coordenadas de
  iguais (o jogo compara exato).
- **⛑ Para dentro, nunca para fora** (a revisão de 08/10/2026). A primeira versão levava a aresta para fora. Os vértices 0 e 1
  de toda face de lado são uma aresta vertical (FaceInfo do 1.20.1: a NORTH em x máximo e z mínimo, a EAST em x e z máximos, a
  SOUTH em x mínimo e z máximo, a WEST em x e z mínimos), e cada aresta vertical da caixa é a 0-1 de uma face só: a outra face da
  aresta fica parada ali. Para fora, a face movida se afastava da vizinha: uma fresta de δ/√2 (δ = 1/2048 de bloco), vista de onde
  as duas faces aparecem, e uma cunha de 0 a δ junto do topo. O raio passava por ela para dentro do dormente e do trilho (as faces
  de trás são cortadas, e eles não têm a de baixo) e mostrava o lastro: pontos que piscam nas arestas de perto (~0,38 px a 1 bloco,
  em 1080p com FOV 70), nas 80.128 faces inclinadas. Para dentro, a aresta movida afunda atrás da face vizinha e debaixo do topo, e
  não abre fresta. Na rampa, o canto movido fica no máximo 0,001 px acima do topo (a inclinação do topo, até 1 em 8 no metrô, vezes
  1/128 px): não se vê. Conta, não foto: a fresta não foi vista no jogo.
- **A luz do céu no dono** (o TRILHO e o TRILHO_NA_CURVA, `propagatesSkylightDown` sempre verdadeiro; achado do agente na
  mesma revisão): o jogo segura a luz do céu no bloco cujo contorno é o bloco cheio (Block.propagatesSkylightDown), e o contorno
  do dono (`GeometriaDoTrilho.topoDoContorno`: o lastro até o topo do trilho na borda mais alta) dá 16 px em 8 estados, o nível
  13 plano, o 12 com 1 px de rampa e o 11 com 2 (os dois primeiros na curva). Ali a posição do dono ficava com a luz 14 a céu
  aberto (a fonte do céu para no bloco de cima, ChunkSkyLightSources, e desce 1), e as faces acesas por ela, as de cima
  inclinadas desde a via contínua e as de lado desde a inclinação, saíam um tom mais escuras (~11% na luz do dia): um bloco
  mais escuro a cada 16 px de rampa. Agora os dois blocos deixam a luz descer sempre, como já deixavam nos outros estados. O
  `oContornoCheioSeguraALuzDoCeu` mede os 8 estados (a razão), e o `oDonoDeixaALuzDoCeuDescer` reprova se a sobrescrita sair do
  Trilho ou do TrilhoNaCurva (por reflexão, sem carregar o jogo); o efeito na luz só se vê no jogo (a foto da rampa de perto).
- **O que ficou como estava, de propósito:** a colisão do dono (cheia no 16 e no 17: anda-se no topo do bloco; cortá-la mexeria
  no jogo e não resolveria a face além do lado); o para-choque, a passagem e o trilho solto (o caminho do JSON, sem a
  inclinação): o para-choque não tem a colisão cheia (os postes passam do bloco) e a vizinha dele fica no máximo em 14 px (o topo
  dele é par, e o `topoDaVizinha` tira 2); a passagem só desenha o piso (com a face de corte, como um bloco comum) e o topo dos
  boletos; a ponta do trilho solto que passa do bloco fica dentro do vizinho quando ele é opaco.
- **Medido** (LuzDaViaTest, 07/10/2026: os quads montados como o cliente monta, o FaceBakery do jogo em float conta por conta, o
  `deformar` e a inclinação, contra a regra do jogo portada): as 12.032 chaves da via contínua, 581.120 quads, 464.896 que não
  olham para cima, 80.128 inclinados. Sem a inclinação, 57.952 liam a luz de um vizinho (54.784 por ficarem no lado do bloco ou
  além dele, os outros pela colisão cheia; 5.008 no nível 17, 1.248 deles o lado da laje; 11.808 de dormente, 11.456 de trilho);
  com ela, 0, mesmo supondo a colisão cheia em toda chave. O vértice anda 0,0078 px, para dentro, e a face não torce; o giro de
  90° e de 180° do FaceBakery sai exato em float (nenhuma face quase paralela). Com a inclinação desligada, o teste reprova
  (conferido). A vedação (o `aInclinacaoNaoAbreFresta`, 08/10/2026): nas 116.224 caixas, os 160.256 vértices movidos ficam todos
  dentro da caixa, e cada canto é movido por uma face só; a caixa inclinada mais fina tem 0,50 px no eixo da face. Reprova com a
  aresta para fora e com a aresta de baixo movida no lugar da vertical (o canto de baixo abre), conferido nas duas.
- **O cliente não esconde face da via** (a garantia é estrutural): o jogo só esconde pelo vizinho os quads das listas de lado
  (ModelBlockRenderer.tesselateWithoutAO pergunta o Block.shouldRenderFace só para elas), a `ViaAssada.getQuads` devolve a lista
  vazia para todo lado não nulo, e o FaceBakery nem lê a face de corte do BlockElementFace do `assar`. O
  `oClienteNaoEscondeFaceDaVia` lê o código do cliente (os testes não carregam o conjunto client) e reprova se a getQuads deixar de
  começar assim. O `nenhumaCaixaDaViaEColadaNemOlhaParaBaixo` confere só a geometria: nenhuma caixa da via é colada (a face que o
  caminho do JSON mandaria para a lista de lado) e nenhuma tem a face de baixo.
- **A conferir no jogo** (o integrador): `/dd ferrovia ir divisa`, de lado e ao longo da via, como as fotos `conf_divisa.png` e
  `zoom_divisa.png` (o lado da laje, o lado dos trilhos e as pontas dos dormentes onde o dono troca de bloco); `/dd ferrovia ir
  rampa`, `crista` e `rampa_curva` de perto, a menos de 2 blocos (os lados dos trilhos, as pontas dos dormentes e as arestas deles:
  nenhum ponto piscando); `/dd ferrovia ir patio` (o nível 16, a colisão cheia); a rampa do metrô (`/dd metro ir tubo`); e a
  `/dd ferrovia vitrine`. O esperado: nenhuma face com a luz 0; o lado da laje com a luz do topo da via, mais escuro só pela sombra
  de lado do jogo (0,8 nas faces norte e sul, 0,6 nas leste e oeste). **O dormente podre continua mais escuro** (o lado, desde 08/10/2026, um marrom
  escuro; o topo cinza-escuro; o primeiro dormente de ~18% dos donos de madeira): é a textura, e não reprova a foto. Para separar: com o
  brilho da foto ×6, o lado podre vira marrom, (17,13,11) → (102,78,66), e a face de luz 0 mostra a textura ainda escura, (4,3,2) →
  (24,18,12). De noite, perto de uma tocha, uma face de lado pode ficar um tom diferente da coluna vizinha (a luz flat é uma por
  face, e agora vem do dono).

### Os trens (o mod Carros; o como, em [[09-os-carros]])
- O topo do trilho é o `ObrasDoTrilho.topoDoLastro` mais o TOPO_DO_TRILHO (`Trens.topoDoTrilho`), em qualquer ponto do passo.
- O truque se apoia nos eixos dele (`Trens.eixosDoTruque`: ±13 px no vagão, −30, 0 e 30 na locomotiva, o rodeiro no auto de
  linha): a altura do pivô é a média do trilho debaixo dos eixos, e o truque se inclina com o trilho entre eles
  (`Mecanismo.inclinaTruque0` e `1`, desenhados pelo CarroRenderer, conferidos na conta do jogo pelo TrensTest). Assim as rodas
  ficam no trilho também onde a rampa muda de uma vez (a ponta da estação do metrô, o pino do NÍVEL).

### A balança decimal na estação e no terminal (a decoração parte 3, a frente 4D, 13/11/2026)
O código fica na decoração (`Praca4D`; ⚑ proposta do agente; [[14-a-decoracao]], "a frente 4D"): a balança decimal de ferro (LA 10) no
ESCRITORIO da estação da vila (60%; o nome do cômodo da estação no `Ambiente.POR_NOME`), e só ela, no refazer da 4D, na PLATAFORMA da
estação (a cara nova PLATAFORMA_DA_ESTACAO, ao ar, 30%) e no ARMAZEM do terminal (a cara nova ARMAZEM, 30%); com o saco, sem os pesos,
tombada, a coluna partida. Os desenhos da ferrovia não mudam.

### O sinal de mastro (a decoração parte 3, a frente 4R, 10/11/2026)
O `Rua4R.sinaisDaEstacao` (a conta pura, guardada pela vila): 4 sinais por estação de vila, um de cada lado da linha a 150 a 300 dela (o de
entrada) e outro a 450 a 650 (o de aviso), no ombro de fora (o lado longe da vila, a 3,2 do eixo), a cabeça virada para quem chega. A
`Rua4R.construir` (chamada pela Estrada depois da Rua3R; olha as vilas a até raio + 1000 do chunk: com raio + 420, até 12/11/2026, o de
aviso não nascia no mundo, e a foto e o save provaram) o põe só no lastro ou no cascalho do ombro, com 7 de céu livre (no túnel, no
viaduto e na ponte, nada): o pé, os três lances com a escada de marinheiro, o alto com a plataformazinha e a cabeça (de 3 lentes, de 2, o
braço na horizontal, o braço a 45 graus; a lente quebrada); TORTO (12%: o mastro dobrado logo acima do pé, a cabeça partida) e CAÍDO (20%:
deitado no lastro ao longo da linha, a cabeça no chão). Medido (o Frente4RTest, 28 estações do mundo de amostra): 32 sinais, de 3 lentes 9,
de 2 8, o braço 6 e 3, caído 3, torto 3, de lente quebrada 11. A garganta do pátio do terminal e as pontas da via de carga ficaram de fora
(o relatório da 4R).

## Medido (na conta, 07/10/2026)
- **A via contínua peça a peça** (GeometriaDoTrilhoTest): os trechos de prova (as retas e as cordas nos dois sentidos, as 64
  viradas, as viradas de R = 160 a 384), subindo e descendo, 1 px por passo na curva e 2 na reta: 5.500 emendas (366 na divisa dos
  blocos), 11.000 pontas de trilho e 71.500 pontos da laje, o maior degrau 1e-14 px. A laje das 32 dobras: 576 cantos na
  meia-esquadria, todos com o par.
- **Na malha** (ViaContinuaTest, a malha do FerroviaNoMundoTest, 40 × 40 km): 51.971 emendas de dono a dono (linha 38.311, pátio
  6.305, ramal 7.355), 738 na divisa dos blocos, 103.942 pontas de trilho, o maior degrau 0 px; a função dos trens contra o topo da
  laje do modelo em 259.944 pontos, 6e-12 px; os 30 para-choques na altura da via; nenhum dono com a rampa maior que o bloco guarda.
- **As lombadas** (ViaContinuaTest, essa malha e 3 do PerfilDoTrilhoTest, 79 linhas e ramais, o topo do lastro de borda a borda em
  px): antes, 137 trechos monótonos mais curtos que `LOMBADA_MINIMA` = 64 blocos, 22 soltos (o mais curto, 18 blocos); agora 105,
  todos presos a menos de 120 blocos de uma passagem, de uma parada ou de uma ponta (a rampa do NÍVEL desce os 2,9 px até o trilho
  embutido e volta: é a passagem), nenhum solto. ⚑ Com a cota do trilho (abaixo), 0 (de 511 viradas para 337; desde a revisão de
  08/10/2026, 333).
- **O perfil num chão de mentira** (PerfilDoTrilhoTest, `osTiposNaMalhaDeTeste`): leito 99,6%, viaduto 0,3% (antes, 99,7% e 0,3%);
  a subida bloco a bloco nunca passa do limite.
- **O metrô** (PlanoDoMetroTest): 3 cidades, 11.414 emendas de fileira a fileira (290 na divisa), 3.938 donos na rampa (remedido na revisão de 07/10/2026; o texto dizia 3.934), 32 pontas
  planas; a lombada mais curta do greide, 157 fileiras.
- **As rodas** (ComposicoesTest): 1.758 pivôs a até 0,41 px do trilho do modelo, 7.258 rodas a até 0,29 px; (VagoesDoMetroTest)
  632 pivôs a até 0,40 px, as rodas a até 0,04 px (antes, 2,18 px: a roda não seguia o degrau).
- **O alcance do desenho:** a laje passa até 25,9 px (1,62 bloco) para fora do dono (antes, 1,31): o corte da seção quando ela sai
  da tela fica um pouco mais provável (ver "Onde quebra").
- **Os modelos:** 920 assados de uma vez (a passagem, o para-choque, o trilho solto), 3,2 MB; as 12.032 chaves de trilho e curva,
  48,3 quads cada, montadas só quando aparecem.
- No jogo: ainda não. As fotos (a rampa, a divisa, a crista, as rampas da vitrine) são do integrador: `/dd ferrovia ir rampa`,
  `rampa_curva`, `divisa`, `crista` e o `/dd ferrovia vitrine` ([[05-ferramentas-de-teste]]). A prévia de lado (sem jogo) é o
  `previa_rampa_de_lado.png` do PreviaDoTrilhoTest (em cima o jeito de antes, embaixo o de agora).

### O lastro contínuo (o trecho sem os trilhos; as fotos finais, 08/10/2026)
- **O defeito** (as fotos finais da via contínua, do integrador: `aj_divisa_ao_longo.png`, `aj_rampa.png` e `aj_divisa.png`, o
  mundo teste_m4m perto de x −3512, z −8150, y 62): a via inteira já subia lisa, mas onde ela ficou só com o lastro (o pedaço
  arrancado que não ficou com os dormentes, toda curva arrancada, os 4 blocos antes da passagem cortada e a zona cortada por outro
  trilho: o `PlanoDaFerrovia.Estado.SO_LASTRO`) o plano não punha o bloco dono (o `Coluna.desenha()` recusava o SO_LASTRO, e o
  `Trilhos.topo` não punha nada), e a coluna ficava com o LASTRO em camadas na altura das vizinhas (`topoDaVizinha`, de 2 em 2 px,
  o bloco ⌊T/16⌋). Na rampa, o degrau de 2 px e a divisa escura a cada borda de camada, logo ao lado da via lisa; e, nas pontas do
  trecho, o degrau de 1 a 3 px da laje do dono vizinho para as camadas. O mesmo pedido do dono ("É essencial que a transição entre
  blocos em níveis diferentes seja fluida").
- **O conserto** (proposta do agente): o trecho só com o lastro guarda o dono, só com a laje. O mesmo plano da via contínua (as
  bordas do passo, `ObrasDoTrilho.bordasDoDono`; o nível, a rampa e a linha do dono como os da via inteira), sem os dormentes nem os
  trilhos: `GeometriaDoTrilho.soOLastro`, a laje do dono inteiro caixa por caixa. O dono vizinho, inteiro, só com os dormentes ou
  só com o lastro, começa onde este acaba; as vizinhas da coroa, o ombro e a berma ficam como na via inteira (1 ou 2 px abaixo da
  laje; 4 e 8 px abaixo; desde a beira da via, o lastro e o cascalho inclinados: abaixo). Na reta, o terceiro estado do TRILHO, `Trilho.Estado.SO_LASTRO` (o ESTADO só cresce no fim: o nome fica
  salvo no chunk); na curva, o DORMENTE `nenhum` do TRILHO_NA_CURVA (`TrilhoNaCurva.DORMENTE`, de três valores; o `Trilho.DORMENTE`
  do TRILHO e do PARA_CHOQUE continua só madeira e concreto). Por que um valor a mais do dormente na curva, e não o ESTADO: o
  ESTADO dobraria os 6.912 estados da curva (13.824, ~27 MB a mais de tabelas de estado), e o nenhum soma metade (3.456, ~13,5 MB);
  na reta o ESTADO custa só 640. A colisão e o apoio são a caixa do lastro até o nível, como no dono inteiro; o contorno vai só até
  a borda mais alta do lastro (`topoDoContornoDoLastro`, sem os 3 px do trilho); a oclusão cortada em 15 px e a luz do céu, como no
  dono inteiro. A junção é o `Trilho.estado(forma, nível, rampa, Trilho.Estado, madeira)`: o SO_DORMENTES na curva continua lançando
  erro; o `Trilhos.topo` e o metrô pedem o SO_LASTRO.
- **O cliente:** a `ViaContinua` monta as chaves pela conta pura `ModelosDoTrilho.doDono(forma, nível, rampa, trilhos, dormentes,
  madeira)` (a mesma que o teste confere): sem os dormentes, uma chave só (`Chave.soLastro`, o nome
  "block/ferrovia/trilho_f<forma>_n<nível>_r<rampa>_lastro"), sem sorteio e sem variante (o podre, a junta e o flambado são dos
  dormentes e dos trilhos). Os quads passam pelo mesmo `assar`: o FaceBakery, o `deformar` e a luz da via (`inclinarParaALuz`).
- **A exceção: o cruzamento com outro trilho** (a CORTADA de trilho, `PlanoDaFerrovia.naCortadaDeTrilho`): ali o de menos
  prioridade continua sem o dono, com as camadas, como antes. A laje passa até 1,6 bloco para os lados e cobriria o trilho do outro,
  que cruza em outra altura (o perfil de cada um é o dele). Nenhum cruzamento de trilho com trilho nos mundos medidos (o
  LastroContinuoTest reprova se a malha de teste passar a ter um: é a hora de medir a exceção).
- **A outra exceção: a beira da rodovia na passagem cortada** (⛑ 08/10/2026, a revisão do lastro contínuo;
  `PlanoDaFerrovia.lajeNaRodovia`). A laje do dono passa até 1,6 bloco para os lados e meio passo para a frente, e na zona cortada
  o dono cuja coluna fica fora da faixa e do talude da rodovia (a coluna que o plano anula é só a de dentro) podia ter a laje por
  cima deles, onde a cortada não põe nada; quanto mais oblíquo o cruzamento, mais donos (e a CORTADA quase só aparece abaixo dos
  25° do NÍVEL). Com o primeiro conserto, no cenário do `naPassagemCortadaNumaRampa`, a laje de 29, 19, 14, 11 e 8 donos ficava
  sobre 43, 28, 21, 17 e 12 colunas da rodovia (a 8°, 12°, 16°, 20° e 24°); a revisão mediu, a 12°, até 1,95 bloco talude
  adentro, com o topo da laje de 0,93 a 1,26 bloco acima do asfalto: uma laje de lastro de um bloco de altura sobre o talude.
  Agora o dono do só o lastro cuja laje cobriria uma coluna da faixa ou do talude (|lado| < borda + 16) da rodovia da zona fica
  sem o bloco, com as camadas, como antes do lastro contínuo. As colunas da laje são as que ela cobre com área
  (`GeometriaDoTrilho.colunasDaLaje`: os eixos separadores das caixas da LAJE, com a meia-esquadria da dobra; 9,4 em média, até
  11, contadas uma vez por forma); a coluna da rodovia, pela `Povoados.posicao` (a conta das colunas da Estrada), na rodovia da
  própria zona (`ObrasDoTrilho.outraVia`). **Sobra o degrau na beira:** nos 8 a 29 donos por cruzamento (os dois lados juntos)
  que ficam com as camadas, o degrau de 2 px de camada a camada e o de 1 a 3 px da laje do último dono para elas (medido: até
  3 px, de 3 a 7 emendas com degrau por cruzamento). É o lastro de antes, só ali, colado no talude da rodovia; os trens nunca
  param perto da zona da passagem (o Composicoes, `LONGE_DAS_ZONAS` além dela), e ali as camadas ficam de 1 a 3 px abaixo da
  `ObrasDoTrilho.topoDoLastro`. ⛑ Desde a beira da via (08/10/2026), o dono da beira continua sem o bloco, mas com o lastro
  inclinado da coroa (os cantos 1 a 2 px abaixo do lastro contínuo, como as vizinhas): entre eles, nenhum degrau; sobra só a
  frente da laje do último dono que desenha, até 2 px acima do inclinado, uma vez de cada lado da passagem.
- **O que fica igual:** a semântica da CORTADA da rodovia (nada na faixa nem no talude dela, nem a laje de um dono por cima deles:
  a beira; o só o lastro até 4 blocos além da zona e o só os dormentes até 8, na reta), os trilhos soltos na berma (iguais, coluna
  a coluna), o SO_DORMENTES, o para-choque e a passagem de nível. **Os trens nunca param no só o lastro:** o Composicoes só põe os truques no trilho inteiro
  (`Composicoes.inteiro`: sem o pedaço arrancado nem a areia, e longe das zonas de passagem; o ComposicoesTest confere o INTEIRA
  debaixo de cada pivô), e o VagoesDoMetro só fora do arrancado (`fileirasLivres`), menos o truque da frente do descarrilado, de
  propósito. O descarrilado e a sanfona da linha leem a `ObrasDoTrilho.topoDoLastro`, que agora é o lastro que se vê (antes ficava
  1 a 3 px acima das camadas).
- **O metrô** tinha o mesmo defeito no arrancado só com o lastro (as camadas das vizinhas na coluna do dono, com a rampa de 2 px
  por fileira: um degrau a cada fileira). Agora o dono fica, com o estado so_lastro, e a variante do TRILHO no plano tem o estado em
  2 bits ([[11-o-metro]], "O estrago").
- **Os estados e a memória:** o TRILHO, 1.920 estados (4 rumos × 80 alturas × 3 estados × 2 dormentes; antes, 1.280); o
  TRILHO_NA_CURVA, 10.368 (72 formas × 48 alturas × 3 dormentes; antes, 6.912). 12.288 ao todo (antes, 8.192): ~48 MB de tabelas de
  estado do jogo a ~4 KB cada (antes, ~32). As chaves da via contínua: 15.808 (as 12.032 de antes e 3.776 só com o lastro: as 76
  formas, as rampas de cada uma e os 16 níveis); assar todas de uma vez seriam ~120 MB (antes, ~102), e o jogo não assa: a
  `ViaContinua` monta só as que aparecem e guarda (o cache de antes, get, montar fora, putIfAbsent), ~8,7 KB a chave do dono com os
  dormentes e ~4,9 KB a só com o lastro (26,3 quads: a laje só); em média, nas 15.808, 43,0 quads e 7,8 KB (a conta do
  `GeometriaDoTrilhoTest.aContaDosModelos`).
- **Para fotografar:** `/dd ferrovia ir so_lastro` (o meio de um pedaço arrancado só com o lastro numa reta ou diagonal, com o
  lastro subindo 2 px ou mais de uma ponta à outra: onde as camadas de antes faziam o degrau), `so_lastro_curva` (o mesmo numa
  corda), `cortada` e `cortada_beira` (de cada lado da passagem cortada, o primeiro dono da beira: a laje do só o lastro acaba e
  ficam as camadas); `/dd metro ir so_lastro`; e, na `/dd ferrovia vitrine`, os painéis do só o lastro (z + 128) e as rampas
  arrancadas (x + 160, z + 108) ([[05-ferramentas-de-teste]]).
- **Medido (na conta, 08/10/2026):**
  - **Na malha** (LastroContinuoTest, `naMalhaOLastroSemOsTrilhosNaoTemDegrau`; a malha do FerroviaNoMundoTest, 40 × 40 km): 13
    trilhos com trecho sem os trilhos, 111 trechos (os pedaços arrancados com as pontas inteiras em volta; nenhuma zona cortada
    nessa malha), 3.419 emendas de dono a dono, 1.008 tocando o só o lastro (300 na curva, 9 na divisa dos blocos). O topo do lastro
    que se vê dos dois lados de cada emenda (o plano da laje do dono que a coluna desenha, ou o topo das camadas da coluna sem
    dono): agora 0 degraus, o maior 0 px (963 donos só com o lastro, 1.528 só com os dormentes, 94 trilhos soltos iguais aos de
    antes); o plano de antes (o mesmo, com o só o lastro sem o dono: `PlanoDaFerrovia.doChunk` com `lastroContinuo` falso, só para
    a medida), 201 degraus, o maior 3 px (2 px de camada a camada, 1 a 3 da laje para as camadas). O teste reprova se o de antes não
    tiver degrau (não separaria nada).
  - **Na passagem cortada numa rampa** (LastroContinuoTest, `naPassagemCortadaNumaRampa`; um cenário montado: a rodovia a 8°,
    12°, 16°, 20° e 24°, o chão subindo 1 bloco a cada 40 ao longo do trilho; a revisão, 08/10/2026): a 12°, 624 emendas, 62
    tocando o só o lastro, 41 donos só com o lastro e 394 só com os dormentes. Fora da beira, agora 0 degraus em todo ângulo; o
    plano de antes do lastro contínuo, de 13 a 15, o maior 2 ou 3 px. Na beira, 29, 19, 14, 11 e 8 donos com as camadas (de 8° a
    24°), e nas emendas deles 7, 5, 5, 3 e 4 degraus, o maior 2 ou 3 px (o de antes; ⛑ desde a beira da via, 08/10/2026, com o
    lastro inclinado nos donos da beira: 2 degraus por cruzamento em todo ângulo, a frente da laje do último dono que desenha,
    de cada lado, o maior 2 px; entre os donos da beira, nenhum). Nos chunks medidos (de 14.658 a 15.622
    colunas), nenhuma coluna na faixa nem no talude da rodovia e nenhuma debaixo da laje de um dono que desenha (a pegada das
    caixas da LAJE, de 0,5 em 0,5 px, a conta do teste, à parte da do plano). E a beira é só a que precisa: todo dono do só o
    lastro desenha, menos os da beira (o teste confere os dois sentidos).
  - **As colunas da laje** (LastroContinuoTest, `asColunasDaLajeSaoAsDaPegada`): nas 76 formas, as do
    `GeometriaDoTrilho.colunasDaLaje` são as da pegada do teste, 716 colunas (9,4 em média, até 11).
  - **O metrô** (PlanoDoMetroTest, `aViaDoMetroNaoTemDegrau`, as 3 cidades): 11.554 emendas de fileira a fileira (antes, 11.414:
    as 130 fileiras do arrancado só com o lastro ficavam sem dono e cortavam a conta), 140 tocando o só o lastro (56 donos dele na
    rampa), 0 fileiras sem dono, 0 degraus.
  - **O estado novo não desenha trilho nem dormente** (GeometriaDoTrilhoTest, `oSoOLastroSoTemALaje`): os 7.552 estados (as 76
    formas, os 16 níveis, as rampas e os dois dormentes), 39.744 caixas, todas da LAJE e iguais às da laje do dono inteiro.
  - **A luz** (LuzDaViaTest; as chaves do só o lastro entram no `ModelosDoTrilho.todas()`, e o teste as conta à parte): as 15.808
    chaves, 680.480 quads (antes, 12.032 e 581.120), nenhuma face que não olha para cima lê a luz de um vizinho, mesmo com a colisão
    cheia em toda chave; o só o lastro, 99.360 quads, 79.488 de lado, e sem a inclinação 336 deles, no nível 17, leriam o vizinho
    (o mesmo retângulo preto da divisa: o teste reprova se o estado novo não passar pela conta). A vedação: 136.096 caixas, 171.008
    vértices movidos, todos para dentro, cada canto por uma face só.
  - **A prova de que os testes pegam** (cada uma uma vez, à mão, e desfeita): com o metrô de volta às camadas no arrancado, o
    `aViaDoMetroNaoTemDegrau` reprova (130 fileiras sem dono); com o `ModelosDoTrilho.doDono` ignorando os dormentes, o
    `oSoOLastroSoTemALaje` reprova (3 variantes, com os dormentes e os trilhos, no lugar da laje só); o da malha e o da cortada
    medem o jeito de antes no próprio teste. A beira (a revisão): com o plano do primeiro conserto (o dono do só o lastro em toda
    a cortada), o `naPassagemCortadaNumaRampa` novo reprova em todo ângulo (a laje sobre 43, 28, 21, 17 e 12 colunas da rodovia);
    o de antes só olhava as colunas do plano, que a cortada sempre anulou, e passava.
- **A conferir no jogo** (o integrador): `/dd ferrovia ir so_lastro 0 ao_longo 6 2` e `lado` (o trecho arrancado numa rampa: o
  lastro num plano só, continuando o da via inteira, sem os degraus nem as divisas escuras das fotos), `so_lastro_curva` (a curva
  arrancada), `cortada` e `cortada_beira` (o só o lastro antes da rodovia, liso até a beira; na beira, as camadas, e nenhuma laje
  por cima do talude da rodovia), `/dd metro ir so_lastro` e as rampas arrancadas da
  `/dd ferrovia vitrine`. O esperado: o lado da laje aceso como o resto da via (a luz da via vale para o estado novo).

### A beira da via (o ombro e a berma; o pendente das fotos finais, 08/10/2026)
- **O defeito** (as fotos finais do teste_m4n, `docs/design/fotos/ajustes-m4a2/tr_so_lastro.png`, `tr_rampa.png` e
  `tr_divisa_ao_longo.png`; a nota "⚠ Pendente" de "Onde quebra"): o trilho, os dormentes e a laje do dono subiam lisos, mas as
  colunas de fora do dono (as vizinhas da coroa onde a laje não as cobre, o ombro e a berma) continuavam nas camadas de 2 em 2 px,
  cada uma plana (pelo dono mais baixo que encosta, ou pela estação). Na rampa, a cada 2 px de subida, a face de lado da camada
  de cima atravessava a beira: as marcas escuras a intervalos (na reta de 1 em 40, a cada 5 blocos), dos dois lados da via lisa.
  Na `tr_so_lastro.png` ampliada 4 vezes, as marcas ficam no ombro e na berma, uma por degrau, e a laje não tem
  nenhuma. No metrô, a coluna do meio da rasa (`tr_metro_so_lastro.png`), a cada fileira da rampa (2 px por fileira).
- **A cor da beira** (a pergunta da conferência: a beira mais escura que a laje é de propósito?): não é a textura. O ombro e a laje
  usam a mesma `lastro.png` (a média (98, 92, 85)); a berma, a `cascalho.png` ((90, 80, 69), mais marrom de propósito: a tabela das
  texturas). Medido na `tr_so_lastro.png`: a laje (94, 88, 81), quase a textura inteira; o ombro de (64, 58, 49) a (77, 70, 62),
  de 65% a 80% dela. A laje é desenhada sem a oclusão de ambiente (a luz flat da via), e as camadas pelo modelo do jogo, com ela:
  a diferença é da luz, e não estava em pedido nenhum. Agora a beira tem a luz da laje (abaixo), e o que separa a coroa do ombro
  é a face de lado da laje (os 4 a 6 px do degrau da seção, com a sombra de lado do jogo). Medida da foto de antes, não foto nova:
  a conferir no jogo.
- **O conserto** (proposta do agente): o LASTRO INCLINADO e o CASCALHO INCLINADO (`CamadaInclinada`, os ids `lastro_inclinado` e
  `cascalho_inclinado`, sem item), no lugar das camadas em toda coluna de fora do dono que leva lastro ou cascalho: as vizinhas da
  coroa, o ombro e a berma no leito e no pátio; a coroa e o ombro no túnel e debaixo da ponte da rodovia; a coroa no viaduto e na
  treliça (a pilha: o topo no bloco do plano, e o tabuleiro um bloco abaixo debaixo da vizinha rente a ele, desde a revisão,
  abaixo); e o dono sem o bloco (a beira da rodovia na passagem cortada, o cruzamento com outro trilho). O topo passa
  pelos 4 CANTOS da coluna (`CantosDoLastro`): cada canto na altura que o plano dá ao PONTO dele, `PlanoDaFerrovia.canto(faixa,
  H)`, com H o topo do lastro contínuo do trilho da coluna ali (`ObrasDoTrilho.topoDoLastro` na estação do ponto: a mesma função
  da laje e dos trens). A vizinha da coroa fica em ⌈H⌉ − 2 (`VIZINHA_ABAIXO`: de 1 a 2 px abaixo da laje, como as camadas, e nunca
  abaixo do pé do bloco do dono, que fica 2 px ou mais abaixo da borda mais baixa), o ombro 4 px abaixo dela e a berma 8 (os
  `OMBRO_ABAIXO` e `BERMA_ABAIXO` de antes). Duas colunas vizinhas dividem o canto e a aresta: a beira emenda sem degrau ao longo
  da via, em reta, diagonal, corda e dobra, na divisa dos blocos e na divisa dos chunks (o canto é uma conta do ponto, e os dois
  chunks veem os mesmos trilhos perto dele). De través fica o degrau da seção (a coroa, o ombro, a berma), com a face de lado de
  cada coluna. Na coluna, `topo` é o canto mais baixo e `cantos` o padrão (−1 nas camadas, no dono e no talude).
- **O estado** (`CamadaInclinada`): o NÍVEL, o canto mais baixo, de 1 a 16 px acima do pé do bloco (o bloco tem sempre lastro: o
  canto em 0 fica no bloco de baixo, com 16), e os CANTOS, o padrão dos outros três, até 2 px acima (`CantosDoLastro.SUBIDA`: a
  linha sobe até 0,8 px por bloco, 1,1 por canto na diagonal; o metrô 2 px por fileira, exatos). 65 padrões (⚑ a ordem é contrato,
  salva no chunk), 1.040 estados por bloco, 2.080 nos dois; com os do trilho (1.920) e da curva (10.368), 14.368, e a ~4 KB por
  estado (a conta da via), ~8 MB a mais, ~56 MB ao todo. Um canto que passasse de 2 px acima do mais baixo desceria até lá
  (`CantosDoLastro.aparados`) e deixaria um degrau no vizinho: o teste conta (nenhum na malha nem no metrô).
- **O desenho** (`CantosDoLastro.faces`; o cliente em `ModelosDosTrilhos.LastroInclinado`, um modelo por bloco que monta os quads
  de cada estado quando ele aparece e guarda): o topo, um quadrilátero só pelos 4 cantos, que o jogo parte em dois triângulos pela
  diagonal do canto (x0, z0) ao (x1, z1) (o FaceInfo.UP do 1.20.1 e o índice 0-1-2, 2-3-0 dos quads; o `CantosDoLastro.altura` é
  essa conta, e a aresta com o vizinho só depende dos dois cantos dela); os 4 lados, do pé do bloco à aresta de cima (o trapézio,
  a UV pela altura, como as camadas); sem a face de baixo (a cama cheia). Sem a oclusão de ambiente, como a via, e com a luz da
  via: os lados inclinados 1/128 px para dentro (`GeometriaDoTrilho.inclinarParaALuz`), acesos pela posição do próprio bloco, que
  nunca é opaco (a oclusão cortada em 15 px) e deixa a luz do céu descer (`propagatesSkylightDown`); nada nas listas de lado (o
  jogo não esconde face nenhuma pelo vizinho). A colisão e o apoio vão até o nível (como no dono, o pé de quem anda fica até 2 px
  abaixo do topo), o contorno até o canto mais alto. Quebrado, solta as camadas do bloco base, uma a cada 2 px do nível (a tabela
  de loot do `lab/gera_ferrovia.py`) e quebra com a pá, como as camadas. O trilho solto da berma fica no lugar do cascalho
  inclinado abaixo de 16 px, deitado na cama de baixo (até 15 px abaixo do topo dela; as camadas, até 14); no de 16, que tem a
  colisão cheia, por cima, como na cama cheia (desde a revisão, abaixo); o carro deitado no lastro (o mestre do `Estacionar`)
  aceita o inclinado como as camadas.
- **Perto de outro trilho** (a agulha, a saída do pátio): na primeira medida da malha, a 2 colunas do eixo da linha, a beira do
  ramal ficava até 1 px ACIMA da laje da linha, que ali corria 1 a 3 px mais baixa (as camadas de antes ficavam debaixo do dono
  mais baixo que encosta, de qualquer trilho). Agora o canto a até `OUTRA_VIA` = 2 blocos do eixo de outro trilho (a laje dele e
  meio bloco) fica também abaixo dele, se ele for mais baixo, até `QUEDA` = 4 px abaixo do próprio; e todo canto fica no máximo
  2 px por coluna acima do mais baixo dos pontos a até `SUAVE` = 4 colunas (o suave: a beira desce até o outro sem saltar dentro
  de uma coluna, o que o estado não guarda). A queda limitada é o que deixa o suave sem salto na borda da janela
  (2·SUAVE + 2 − 1,13·(SUAVE + 1) = 4,35 px); longe de outro trilho, o suave é o próprio canto (a via sobe menos de 2 px por
  coluna). Tudo continua pelo ponto. Sem o suave e com o raio de 2,5 blocos, a malha teve 21 pares com degrau de até 6 px numa
  saída de ramal (o ramal 15 px acima da linha, a 7 a 9 blocos dela: o canto aparado); sem a queda limitada, 15, na borda da
  janela.
- **O metrô** ([[11-o-metro]]): as vizinhas da coroa, a coluna do meio da rasa e a de dentro do tubo da funda levam o lastro
  inclinado (o `Material.LASTRO_INCLINADO`, a variante `PlanoDoMetro.inclinado`: o nível − 1 | o padrão << 4), com os cantos de
  cada borda da fileira no `PlanoDaFerrovia.canto` da coroa (2 px abaixo dela): a fileira vizinha divide a borda. O vagão parado (o `solido`
  do VagoesDoMetro) lê o inclinado até o canto mais alto.
- **A vitrine e a câmera:** no `/dd ferrovia vitrine`, as oito rampas ganham a beira inteira (`VitrineDoTrilho.beira`: cada coluna
  do trecho mais perto, a faixa pela distância ao passo do dono, os cantos pelo plano dele; a mesma conta do plano, sem a
  meia-esquadria da dobra); no `/dd ferrovia ir`, o `rampa_diagonal` (a rampa numa perna diagonal: a coroa de fora do dono aparece
  além da laje, e o ombro e a berma correm em zigue-zague) ([[05-ferramentas-de-teste]]).
- **O que fica igual:** o dono e a laje (os modelos da via, a FORMA, a ALTURA), a função das rodas dos trens (o `topoDoLastro`
  mais o `TOPO_DO_TRILHO`), o talude (os blocos da Estrada a 45° a partir do topo da berma, de bloco em bloco: não tem o degrau de
  2 px), a `ObrasDoTrilho.topo` (a referência do talude e do `Trens.Chao` do mod Carros, a conta aproximada do chão perto da via,
  que continua dando o topo das camadas de antes: até 1 px acima do inclinado). As Camadas continuam (o item, a cama cheia
  debaixo de toda coluna, a vitrine das formas) e são a beira do plano de antes (o `doChunk` com `beiraLisa` falso, só para a
  medida).
- **Medido (na conta, 08/10/2026; BeiraDaViaTest):**
  - **Na malha** (a do FerroviaNoMundoTest, 40 × 40 km: 34 trilhos, os 6.507 chunks ao longo deles, toda coluna da beira):
    326.183 colunas da beira, todas inclinadas; 405.591 pares de colunas do mesmo trilho e da mesma faixa que dividem um canto
    (coroa 211.394, ombro 99.177, berma 95.020; reta 181.334, diagonal 179.245, curva 44.499; na divisa dos blocos 5.258, na
    divisa dos chunks 34.027, no pátio 33.088, no só o lastro 6.191, na ponte 2.484): 0 degraus, 0 seções invertidas. A beira de
    antes, nos mesmos pares: 41.808 degraus, o maior 4 px. Debaixo da laje de algum dono, 3.567.349 pontos: a menor folga 0,83 px
    (antes, 0,80), nenhum a menos de 0,5 px; fresta (a beira abaixo da base da laje: a face de lado dela ficaria pendurada) só perto
    de outro trilho, 54 pontos, a maior 2,8 px (antes, 14 pontos, a maior 1,8 px); longe, nenhuma.
  - **Em rampa** (o chão subindo 1 em 45 na diagonal do mundo): a reta, 2.496 pares (antes, 444 com degrau, de 2 px); a diagonal,
    4.133 (antes, 898); a curva, 7.630 (antes, 1.611): 0 degraus; a menor folga debaixo da laje, 2, 1,5 e 0,83 px.
  - **Na passagem cortada numa rampa** (a 12° e a 20°): 625 e 573 pares (no só o lastro, 343 e 219), 0 degraus (antes, 119 e 109).
  - **O metrô** (PlanoDoMetroTest, `aBeiraDoMetroNaoTemDegrau`, as 3 cidades): 29.516 colunas de lastro inclinado, 29.428 emendas
    de fileira a fileira (10.861 na rampa, 791 na divisa dos blocos), 0 degraus; com as camadas de antes, 6.279, de 2 px.
  - **O bloco:** os 1.040 estados (`oEstadoGuardaOsCantos`); a aresta com o vizinho e os triângulos do jogo, 152.240 pontos
    (`aSuperficieEmendaComOVizinho`); a luz (`aLuzDaBeiraVemDoProprioBloco`): 5.200 faces, nenhuma olhando para baixo, nenhum
    dos 4.160 lados rente, nem com a colisão cheia (sem a inclinação, os 4.160 seriam: o teste separa); a vitrine
    (`aBeiraDaVitrineNaoTemDegrau`): 1.921 colunas (coroa 708, ombro 634, berma 579; 1.627 na rampa), 2.366 pares, 0 degraus.
  - **A prova de que os testes pegam** (uma vez, à mão, e desfeita): com o canto pela estação da coluna (os 4 cantos iguais), o
    `naRetaNaDiagonalENaCurvaEmRampa` reprova (degraus de 1 px na berma da reta); com os cantos do metrô pela borda mais baixa da
    fileira, o `aBeiraDoMetroNaoTemDegrau` reprova. O da malha, o da rampa e o da cortada medem a beira de antes no próprio teste.
- **⛑ A revisão do mesmo dia** (08/10/2026; o plano estava certo, o mundo não: o teste só media o plano, `cantosNoMundo`, e não
  onde o `Trilhos` põe o bloco):
  - **A coroa na ponte:** no viaduto e na treliça, o `Trilhos.pilha` punha o topo em max(linha da via, y), a regra das camadas (a
    vizinha nunca ficava abaixo da linha). Com o inclinado, perto da divisa da linha o canto mais baixo da vizinha da coroa fica
    rente ao tabuleiro (o lastro contínuo ali já desceu até a linha de baixo), e o bloco dele é o do tabuleiro, no nível 16: a
    pilha o subia um bloco, um bloco cheio de lastro até 14 px acima da laje, encostado no trilho e cobrindo os dormentes, em
    trechos de 3 colunas (75 das 1.748 vizinhas da coroa na ponte da malha: 69 no viaduto, 6 na treliça; antes do inclinado,
    nenhuma). Agora o topo fica sempre no bloco do plano (`Trilhos.naPilha`), e debaixo dele o tabuleiro desce um bloco
    (`Coluna.tabuleiroNaPonte`: o concreto do viaduto, a chapa da treliça), rente ao da coluna vizinha da linha de baixo. Por que
    o tabuleiro desce: o inclinado não tem a face de baixo, e no lugar do tabuleiro deixaria um furo na ponte vista de baixo. A
    outra saída (no plano, o canto da coroa na ponte nunca abaixo do tabuleiro + 1 px) deixaria o degrau com a coluna da linha
    de baixo, que divide o canto: a regra de altura da beira é do ponto, nunca de uma coluna sozinha.
  - **O trilho solto:** o `Trilhos.solto` o punha no lugar de todo inclinado, também o de 16 px (a colisão cheia, o topo no alto
    do bloco): o trilho ficava 16 px abaixo da berma, num buraco (10 dos 104 soltos da malha). Agora só abaixo de 16 px
    (`Trilhos.deitaNoInclinado`); no de 16, por cima, como na cama cheia.
  - **A pá:** o `lastro_inclinado` e o `cascalho_inclinado` entraram na tag `minecraft:mineable/shovel`, com o `lastro` e o
    `cascalho` (a beira inteira é desses blocos, e o mesmo material quebrava em velocidades diferentes da cama de baixo).
  - **Medido** (BeiraDaViaTest, na malha, a mesma conta das colunas: o `naPilha` e o `deitaNoInclinado`): 1.748 vizinhas da
    coroa na ponte (192 na treliça), 0 fora do lugar do plano (com a pilha de antes, 75; 6 na treliça), 75 com o tabuleiro um
    bloco abaixo, nenhuma mais que isso, nenhuma com o topo encostado no tabuleiro; 104 trilhos soltos no cascalho inclinado (10
    no de 16 px), nenhum afundado um bloco (o mais fundo, 15 px; com a regra de antes, 10). **A prova** (uma vez, à mão, e
    desfeita): com a pilha de antes no `naPilha`, o `naMalhaABeiraNaoTemDegrau` reprova (a coroa na ponte fora do lugar, a
    treliça em 2251,5255: o topo em 79 em vez de 78); com o solto sempre no lugar do inclinado, reprova (10 afundados).
- **As prévias** (sem jogo, PreviaDaBeiraTest, na pasta do DEVILSDEN_PREVIAS): `previa_beira_de_cima.png` (a reta em rampa de 1 em
  40 vista de cima, com as texturas e um relevo de luz rasante, e uma linha escura onde o topo salta 1 px ou mais: antes, as
  linhas atravessando a beira a cada 5 blocos; agora, só as de través, a borda da laje, o ombro para a berma e a berma para o
  talude), `previa_beira_diagonal_de_cima.png` (o mesmo na diagonal: o zigue-zague das faixas fica) e `previa_beira_de_lado.png`
  (o perfil do topo de cada faixa ao longo de 40 blocos da reta, a altura exagerada 6 vezes: antes o serrilhado de 2 px, agora a
  subida em rampas de 1 px por coluna, sem face de lado).
- **A conferir no jogo** (o integrador; o roteiro `mods/dev/roteiros/beira-da-via.txt`, num mundo novo, o teste_m4o, com a semente
  e o lugar do teste_m4n): `/dd ferrovia ir so_lastro 0 ao_longo 6 2`, `rampa 0 ao_longo 6 2`, `rampa_diagonal 0
  diagonal 6 3` e `divisa` (o ombro e a berma lisos, sem as marcas escuras; a beira acesa como a laje), `cortada_beira` (o dono da
  beira com o lastro inclinado), `ramal` (a agulha: a beira descendo até a outra laje, sem passar por cima dela), `/dd metro ir
  so_lastro` (a coluna do meio da rasa) e a `/dd ferrovia vitrine` (as rampas a partir de x + 160, z + 70 e z + 104). Os lados do
  inclinado acesos como o lado da laje (a luz da via).

## A cota do trilho na passagem de nível (o mesmo ajuste do dono, 07/10/2026)

### O pedido e o defeito
O mesmo pedido da via contínua ("se um trilho está no nível 63, o próximo no nível 64 e o seguinte volta ao nível 63, há um bloco
isolado. Ao ajustar os trilhos, poderíamos tornar a linha mais linear"). A via contínua deixou 105 lombadas curtas (trechos
monótonos de menos de 64 blocos), todas presas entre passagens de nível: o trilho ficava PRESO no topo do asfalto de cada rodovia
que cruzava, e a rodovia segue o chão de perto (a média em ±32 blocos, contra ±128 do trilho), com o topo do asfalto de meio em meio
bloco; e a rampa do NÍVEL descia os 2,9 px até o trilho embutido e voltava. O conserto, proposta do agente: a infraestrutura mais
rígida manda. O trilho (1 em 40, retas longas) escolhe a altura da passagem, e a rodovia (1 em 3) vai até ela.

### Quem manda: o trilho escolhe a cota, a rodovia vai até ela
- **A faixa de cotas** (`PerfilDoTrilho.cotasPossiveis`): as cotas A (os topos inteiros do asfalto) que a rodovia alcança. No
  trecho plano dela o greide (o base, ou o que os trilhos de mais prioridade deixaram ali: a vista, em "Dois trilhos na mesma
  rodovia") fica a até `Greide.AJUSTE_NA_PASSAGEM` = 3 blocos do greide da cota (A − 1 + `NO_BLOCO`, 0,25: o bloco inteiro do
  asfalto, sem laje, longe do arredondamento); dos dois lados a rampa acaba a até `ALCANCE_DA_RAMPA` = 48 blocos; a região da
  cota não encosta num trecho fixo nem sai do cone de outra cota (`Greide.Montagem.cabe`); e a Estrada não faz ponte ali
  (⌊greide⌋ − chão − 1 ≤ 4). Vale a faixa contínua que tem a cota mais perto do natural do trilho.
- **A regra do NÍVEL:** sem a ponte da rodovia, θ ≥ 25°, alguma cota alcançável e o natural do trilho a −10 ≤ Δ ≤ 8 da faixa (os
  números de antes). Senão, POR_CIMA, POR_BAIXO ou CORTADA, pelas regras de sempre. A regra de antes (a rampa ≤ 1 bloco e o trilho
  preso no asfalto) só existe para a medida (`PerfilDoTrilho.trilhoManda` falso, nos testes).
- **A primeira passada:** o TRECHO PLANO do trilho, a meia extensão `planoNoTrilho` = (borda + 1)/sen θ + 3,5·|cot θ| (a pista e
  o acostamento mais 1 bloco, na largura da seção), fica dentro da faixa [A_min − EMBUTIDO, A_max − EMBUTIDO]; o natural só é
  puxado (a soma da diferença) se estiver fora dela. Depois, o greide de sempre: a soma, o envelope e o fio esticado.
- **A segunda passada** (`PerfilDoTrilho.planos`): cada passagem, na ordem em que entrou, escolhe a cota mais perto do greide da
  primeira, e o trecho plano fica em cota − EMBUTIDO (o topo do trilho de lastro no do trilho embutido), se couber com as outras
  restrições (o teste aos pares); senão, a seguinte mais perto. Então o greide de novo. Se nenhuma couber, fica a faixa (o trilho
  não fica plano ali, a cota é a mais perto dele e a rampa do ObrasDoTrilho emenda): nenhuma nos mundos medidos. A cota vai no
  `Passagem.asfalto` (inteira).
- **A rodovia** (o greide final do `Greide`): a cota é um trecho plano, a meia extensão `planoNaRodovia` = 4,5/sen θ + (borda +
  1)·|cot θ| (por onde a seção do trilho mais 1 bloco atravessa a rodovia de borda a borda mais 1: cobre o trecho plano do
  trilho), no greide da cota; fora dele, cada ponto fica a até `RAMPA_DA_PASSAGEM` · d da cota (o cone de 1 em 4; d, a distância
  até o trecho plano), de bloco em bloco, e a rampa acaba onde o greide entra no cone. A subida máxima (1 em 3) continua
  valendo, e longe da rampa a rodovia é o greide base. Duas cotas cujas regiões (o trecho plano e as rampas) se encostam cabem
  juntas no cone (|Δ| ≤ 1/4 da distância entre os trechos planos); longe uma da outra, não se tocam (desde a revisão de
  08/10/2026; antes, a conta do cone valia a qualquer distância).

### Dois trilhos na mesma rodovia (a revisão de 08/10/2026)
- **O defeito** (a revisão do dbc2abc, medido num cenário montado): o POR_CIMA e o POR_BAIXO mediam o vão no greide BASE, e a
  rodovia que a Estrada constrói é a FINAL. Com a cota de outro trilho a 20 ou 30 blocos na mesma rodovia, a rampa dela mudava a
  rodovia debaixo do viaduto (o vão de 6 para 4: 2 blocos livres em vez de 4) ou em cima do trilho que passa por baixo (o vão de 6
  para 4, e as colunas da faixa dele viravam aterro em vez de ponte). E o trilho de menos prioridade escolhia a cota sem ver a do
  outro: a rodovia a recusava e voltava a rampa de antes (o trilho até ~4 blocos fora ao longo de até ~380). Nos mundos medidos,
  nenhum caso: precisa de dois trilhos cortando a mesma rodovia a menos de ~50 blocos um do outro, o mais provável perto das cidades.
- **O TRECHO FIXO** (proposta do agente): cada POR_CIMA e POR_BAIXO vira um trecho fixo da rodovia, sR ± `larguraNaRodovia` =
  3,5/sen θ + (borda + 1)·|cot θ| (por onde a seção do trilho passa sobre ou sob a pista e o acostamento mais 1: onde ele mede o
  vão). Ali o greide fica como o trilho o viu, e nenhuma cota que entra depois encosta nele (a região dela a até 1 bloco,
  `Greide.ENCOSTA`).
- **A ORDEM do greide final** (`PerfilDoTrilho.exigencias`): trilho a trilho pela prioridade (`Desenho.PRIORIDADE`, a mesma da
  CORTADA entre trilhos), os fixos e depois as cotas de cada um. A conta é a `Greide.Montagem`: o fixo entra sempre; a cota entra
  se o trecho plano fica a até 3 blocos do greide de agora, se a rampa acaba, se a região não encosta em fixo nenhum e se cabe no
  cone das cotas cuja região encosta na dela.
- **A VISTA** (`PerfilDoTrilho.vista`): cada cruzamento com rodovia vê a rodovia como os trilhos de MAIS prioridade a deixam: a
  Montagem com as exigências deles perto (o fecho: os cortes cuja região possível, `alcanceNaRodovia` = o maior entre o trecho
  plano mais os 48 da rampa e o fixo, mais 1, encosta na deste ou na de um que já entrou). Nela o trilho escolhe a faixa de cotas
  (`Montagem.cabe`), mede a ponte e o vão do POR_CIMA e do POR_BAIXO (o maior e o menor greide debaixo da seção, exatos:
  `Montagem.extremos`; antes, de 2 em 2 blocos). O que ele escolhe cabe na mesma ordem no greide final, e as regiões longe não se
  tocam: a rodovia final ali é a que ele viu. O de menos prioridade não entra na vista: é ele que vê este.
- **Quem manda:** o de mais prioridade. O de menos escolhe a cota no cone da cota do outro (as paralelas) e longe do fixo dele;
  o viaduto dele sobe sobre a rampa da cota do outro (no cenário, 2 blocos). Se nenhuma cota cabe, POR_CIMA, POR_BAIXO ou CORTADA
  pelas regras de sempre (no cenário montado, a vala a 12 blocos do trilho que passa por baixo vira POR_CIMA).
- **Sem ciclo:** o perfil só lê o dos trilhos de mais prioridade (a mãe do ramal é uma linha, de mais prioridade), que só leem o
  de mais ainda; ninguém lê o greide final. O custo: um perfil a mais, só quando dois trilhos cortam a mesma rodovia perto.
- **O que sobra para a rampa de antes** (a do ObrasDoTrilho): só o trilho que corta a MESMA rodovia duas vezes perto (a cota
  dele encostando no próprio fixo ou na outra cota dele, que a vista não vê): nenhum nos mundos medidos.

### A ordem e o dono (sem ciclo; crítica 3.2)
- O perfil do trilho lê o greide BASE das rodovias (`Greide.alturaBase` e `Greide.montagem`, do pacote: o chão e os povoados, o
  nível 0) e, pela vista (desde a revisão de 08/10/2026), o perfil dos trilhos de MAIS prioridade que cortam a mesma rodovia perto.
  Nunca o greide final.
- As exigências saem num lugar só, o perfil do trilho (a cota no `Passagem.asfalto`, o fixo pelo tipo), e a rodovia as lê pelas
  `PerfilDoTrilho.exigencias(rodovia)`: os trilhos a até 16 dela (`PassagensDaRodovia.trilhosPerto`, só geometria; os cortes
  ficam guardados pela semente da rodovia), o perfil de todo trilho que a corta (desde a revisão, de qualquer θ: o POR_BAIXO não
  tem ângulo mínimo) e as passagens com a semente dela, trilho a trilho pela prioridade, os fixos e depois as cotas.
- O greide FINAL de cada rodovia é montado de uma vez, com as exigências, e guardado ("get, calcular fora, putIfAbsent"). O dono se
  liga ao nascer: o construtor do mundo do `PerfilDoTrilho` chama o `Greide.ligarCotas`, que recusa ligar depois de alguém ter lido
  um greide final, e recusa um segundo dono. Ninguém vê a rodovia sem as exigências.
- A ordem: o greide base e a malha (Ferrovias, nível 1) → o perfil de cada trilho, pela prioridade (lendo os de mais) → as
  exigências → o greide final → a Estrada, as placas, os postes, a cancela, os carros e as plantas. As reservas da passagem
  continuam só geometria (plano §3.11), mas a altura da rodovia agora depende do perfil dos trilhos que a cruzam (o custo, abaixo).

### O que fica igual
O pátio plano em H, as paradas e a plataforma do ramal planas, as pontes e os túneis (as obras pelo greide novo), o POR_CIMA e o
POR_BAIXO (as regras de sempre; desde a revisão de 08/10/2026, medidos na vista e fixos no greide final: o vão é contra a rodovia
que a Estrada constrói), a cancela e o trilho embutido (leem o greide final: ficam na cota) e a função dos trens
(`ObrasDoTrilho.topoDoLastro`, a mesma: no trecho plano, o topo do trilho de lastro é o do embutido).

### Medido (na conta, 07/10/2026)
- **As lombadas** (ViaContinuaTest; a malha do FerroviaNoMundoTest e os 3 mundos do PerfilDoTrilhoTest da via contínua, 79 linhas e
  ramais): antes, 105 curtas (todas presas entre passagens), 511 viradas; agora, 0 curtas, 337 viradas. Nos 6 mundos (a malha e os 5
  do PerfilDoTrilhoTest, 121 trilhos): antes 176, agora 0 (807 e 529 viradas). Desde a revisão de 08/10/2026 (o corredor do fio
  com a altura do trecho plano, que vale também para a passagem de antes da medida): antes 107 e 178, agora 0 e 0 (333 e 521
  viradas).
- **No chão áspero** (ViaContinuaTest, `noChaoAsperoTambem`; 8 mundos de 49 × 49 km, os sais 1011 a 1088, o chão suave mais um
  ondulado de ±7 e ±5 em 47 a 71 blocos, 167 trilhos; a revisão de 08/10/2026): a cota do trilho deixava 1 lombada curta, de 1 px
  em 53 blocos, logo depois do trecho plano de uma passagem de nível (a linha 7300316993223260022, s = 9197 a 9250): o natural
  subia até 62,9 depois do trecho plano (60,819), a borda de baixo do corredor do fio (o greide de cima menos 2) passava 0,08 bloco
  acima dele, e o fio subia até ela e voltava. Não era limite de verdade, era o corredor: perto de um trecho plano (a até
  2·FOLGA_DO_GREIDE/subida, 160 blocos na linha) o corredor agora contém a altura dele. Agora 0 curtas (921 viradas para 883).
  Nenhuma lombada curta sobra nos 14 mundos medidos.
- **Os tipos** (PerfilDoTrilhoTest, os 5 mundos de 49 × 49 km, 654 km, 135 cruzamentos): antes, NIVEL 130, POR_CIMA 4, POR_BAIXO 0
  e CORTADA 1; agora, NIVEL 135. Mudaram de tipo 5, todos para NIVEL (POR_CIMA → NIVEL 4, CORTADA → NIVEL 1): a rodovia alcança o
  trilho onde antes o trilho não alcançava a rodovia. A revisão de 08/10/2026 não mudou nenhum.
- **Na passagem** (ViaContinuaTest, os 6 mundos, 146 passagens de nível): todas com a rodovia na cota e o trilho plano nela; a
  rampa de antes, no máximo 5,7e-15 blocos; em volta (a rampa e mais 16 blocos), 0 degraus de mais de meio bloco no topo do
  asfalto, a maior subida da rodovia 0,25 por bloco (a do cone; o limite é 0,333), o ajuste da rodovia em média 1,67 e no máximo
  2,91 blocos. ⚠ Nesses mundos não há POR_CIMA nem POR_BAIXO: o teste confere 0 vãos contra a rodovia final (o cenário de dois
  trilhos perto, abaixo, é o que confere).
- **Dois trilhos na mesma rodovia** (PerfilDoTrilhoTest, `doisTrilhosNaMesmaRodoviaPerto`, 10 cenários montados: o POR_CIMA a 20,
  30 e 40 blocos de uma cota que sobe a rodovia 2,25 blocos; o POR_BAIXO com a vala do outro trilho a 12, 14, 16 e 18 blocos; as
  paralelas a 9, 12 e 16 blocos, o natural de uma 4 acima do da outra; a revisão de 08/10/2026): 8 vãos conferidos contra a
  rodovia final, de 1/4 em 1/4 de bloco (4 por cima, 4 por baixo), 0 apertados (o viaduto do POR_CIMA sobe 2 blocos onde a rampa
  da cota passa debaixo dele); 32 colunas da ponte em cima do trilho, nenhuma virou aterro; 12 de NÍVEL, todos com a rodovia na
  cota e sem a rampa de antes (as paralelas ficam nas cotas 63 e 63, 63 e 63, 63 e 64). A vala a 12 blocos vira POR_CIMA (nenhuma
  cota cabe sem encostar no fixo nem virar ponte). Antes (o commit dbc2abc, a medida da revisão): o vão de 6 caía para 4 (5,5 a
  40 blocos); com a vala a 12 blocos, 7 colunas da ponte viravam aterro, 3 delas na faixa do trilho de baixo; e as paralelas
  ficavam com a rampa de antes.
- **A varredura da revisão** (16 mundos de 49 × 49 km, 8 suaves e 8 ásperos; a medida não fica no repositório): 383 de NÍVEL, 9
  POR_CIMA, 4 CORTADA; 0 vãos apertados contra a rodovia final, 0 pontes viradas aterro, 0 passagens sem a rodovia na cota, 0 com
  a rampa de antes.
- **A pista** (PlanoDaFerroviaTest, a rodovia num aterro de 2 blocos): do lastro para o embutido, 0,10 px; dentro da pista, 0 px
  (antes, 8 px: a laje contra o acostamento).
- **A ordem:** o greide final é o mesmo pedido antes ou depois do trilho e em 8 threads (PerfilDoTrilhoTest), e nos 300 chunks
  embaralhados em instâncias novas do FerroviaNoMundoTest (as alturas das colunas das rodovias também).
- **O custo** (FerroviaNoMundoTest, `aPrimeiraPerguntaAUmaRodoviaComPassagem`, 6 rodovias com passagem de nível, cada uma num
  mundo novo): a primeira pergunta à altura delas mede o chão cru 176 vezes para o greide base (~0,4 s no jogo, a ~2 ms cada) e
  mais 809 para as cotas (~1,6 s: o perfil dos trilhos que a cruzam, com o greide base das rodovias que eles cruzam), uma vez por
  rodovia e por mundo. Antes da cota, esse perfil só era pedido perto do trilho. A primeira visita à garganta do pátio: 611
  medidas (antes, 605). A vista (a revisão de 08/10/2026) só pede outro perfil quando dois trilhos cortam a mesma rodovia perto: a
  primeira pergunta ao perfil de cada trilho, num mundo novo, mede o chão 811 vezes em média (a maior, 1.395; os 112 trilhos dos 5
  mundos do PerfilDoTrilhoTest) e 782 na malha do FerroviaNoMundoTest, com e sem a vista; os 809 das cotas também não mudaram.
- **A prova de que os testes pegam:** com as cotas desligadas (a rodovia sem a cota, o trilho na cota), 6 testes reprovam: os 146
  de NÍVEL sem a rodovia na cota e com a rampa de antes (até 3 blocos), 17 lombadas curtas de volta nos 4 mundos, o degrau de 8 px
  na pista, e a rodovia fora da cota nos três do PerfilDoTrilhoTest. Da revisão de 08/10/2026: sem a vista (`PerfilDoTrilho.vista`
  falso, o jeito do dbc2abc), o `doisTrilhosNaMesmaRodoviaPerto` mede 3 vãos apertados e 7 de NÍVEL sem a rodovia na cota (o
  próprio teste confere que separa); sem o fixo (provado uma vez, à mão), ele reprova com 4 vãos apertados e 4 colunas da ponte
  viradas aterro, e o `oFixoSeguraARodovia` (GreideTest) também; sem o corredor com a altura do trecho plano, o
  `noChaoAsperoTambem` reprova com 1 lombada curta.
- No jogo: ainda não. As fotos são do integrador: `/dd ferrovia ir nivel` (a passagem de nível, de lado: a rodovia sobe ou desce
  até o trilho, plana e sem laje na pista) e `/dd ferrovia perfil` (os tipos das passagens no chão de verdade)
  ([[05-ferramentas-de-teste]]).

## A construção no chunk (rodada 2)

### A ordem no chunk (Estrada.place, plano §3.5)
Terraplenagem → (o chão do aeroporto, M4A1d; o chão do terminal, 07/10/2026) → as rodovias (as colunas da Estrada) → **os
trilhos** (`Trilhos.construir`: a via, as obras, o estrago, a passagem de nível e o mastro da cancela) → os postes de luz (pulam
o trilho e a cancela) → Construcao → Mobiliario → DEPOIS (os carros). O trilho vem depois das rodovias porque a passagem de nível
lê o bloco da pista e embute o trilho nele; os postes vêm depois do trilho para não sobrar braço solto em cima da via. As
colunas das rodovias (a conta pura) saem antes de tudo, desde 07/10/2026: o chão do terminal desvia delas.

### O plano e o mundo (PlanoDaFerrovia, Trilhos)
O plano do chunk é conta pura (`PlanoDaFerrovia.doChunk`): os trilhos perto (`Ferrovias.trilhosPerto`, folga de 21,5),
os donos das colunas com 3 de margem (`Desenho.donos`; os de fora do chunk só entram na altura), as obras de cada trilho
(`ObrasDoTrilho`, guardadas pela semente em `FerroviaNoChao`, que o Rodovias tem uma por mundo) e as colunas das rodovias
que a Estrada já construiu no chunk. O `Trilhos` lê o mundo só na própria coluna: o chão de verdade (`Estrada.chao`, com
as crateras e as ravinas), o bioma e o bloco da pista na passagem de nível.

### A seção (trilho.md 1 e 2)
| faixa | \|lado\| | topo (px) | o que vai |
|---|---|---|---|
| coroa | até 1,5 | o dono: as bordas do passo; a vizinha: 1 ou 2 px abaixo da borda mais baixa dos donos que encostam | o bloco dono (o TRILHO, o TRILHO_NA_CURVA, o PARA_CHOQUE; também o só com o lastro, desde 08/10/2026) na linha da borda mais baixa, com o nível e a rampa, ou o LASTRO inclinado (desde 08/10/2026; antes, em camadas); o LASTRO cheio embaixo |
| ombro | até 2,5 | a vizinha − 4 | o LASTRO inclinado (antes, em camadas) |
| berma | até 3,5 | a referência da estação − 8 | o CASCALHO inclinado (antes, em camadas) |
| talude | até 3,5 + 16 | a rampa de 45° a partir da berma | `Estrada.talude` (o aterro e o talude do bioma, os mesmos da rodovia) |

- **A altura** (desde a via contínua, 07/10/2026): o dono leva as duas bordas do passo dele (`ObrasDoTrilho.bordasDoDono`), e a
  laje dele cobre a coroa; nas vizinhas da coroa e do ombro, o topo do lastro da via (`topoDaVia`) é o MENOR entre as bordas dos
  donos cujo passo encosta nelas (|s_dono − s_coluna| < passo/2 + 0,5·(|ux| + |uz|)), e as camadas ficam 1 ou 2 px abaixo
  (`GeometriaDoTrilho.topoDaVizinha`). A LINHA DA VIA, `PlanoDaFerrovia.linhaDaVia`, é o bloco do dono: o tabuleiro do
  viaduto e da treliça fica nela − 1 (debaixo da vizinha da coroa com o topo rente a ele, um bloco abaixo:
  `Coluna.tabuleiroNaPonte`, "A beira da via") e o teto do túnel conta dela (antes do ajuste, era o "maior T dos donos que
  encostam", de 2 em 2 px).
- **A coluna disputada** fica com o dono dela; as outras, com o trilho de menor |lado| (no empate, o de mais prioridade).
- **O dono e o bloco:** `FormaDoDono.forma(...)` dá a forma global (a reta, a corda, a dobra pelos passos de quem chega
  e de quem sai) e `Trilho.estado(...)` o bloco. A última coluna das vias do pátio e do ramal (a ponta B) é o
  PARA_CHOQUE, virado para onde a via anda.

### As obras (ObrasDoTrilho, trilho.md 7)
- **LEITO e PÁTIO:** o aterro do bioma do chão até Y − 2 (até 10), o corte (até 16, o perfil já tirou o resto), a cama
  em Y − 1 e o topo em Y; acima, `Estrada.limparAcima` (a árvore cortada cai). Num vão de verdade maior que 10 (a
  cratera, a ravina: o chão real, que o perfil não vê), o **pontilhão**: o tabuleiro de concreto em Y − 1 e um pilar a
  cada 16 blocos (|lado| ≤ 1,6), sem berma. O pátio é plano em H.
- **VIADUTO** (cada trecho VIADUTO do perfil): o tabuleiro de concreto em Y − 1 até 3,5 do eixo, o lastro só na coroa,
  o guarda-corpo na berma (o concreto com falhas pelo ruído 1060, ou a grade em 35% das pontes); um pilar a cada 16 a 24
  blocos (sorteado por ponte), 60% em martelo (o fuste até 1,6 e o capitel até 2,6 nos 2 blocos de cima) e o resto
  duplo (a ±1,5); o encontro (a parede de concreto do chão ao tabuleiro) na primeira e na última fileira. O chão do
  pilar e do encontro é lido **antes** de pôr o tabuleiro na coluna (na geração, o heightmap anda a cada bloco posto).
- **TRELIÇA:** em 40% das pontes de até 96 blocos numa perna reta de 0° ou 90° e fora da rodovia: a chapa enferrujada
  em Y − 1, as paredes na berma (a viga em Y − 1 e em Y + 5, os painéis da Warren de Y a Y + 4: a SOBE onde
  u = v, a DESCE onde u = 9 − v, com u contado na coordenada do mundo a partir do começo da ponte), o pórtico
  atravessado em Y + 5 nas pontas e a cada 8 blocos; sem pilar até 48 blocos, e um no meio se for mais comprida.
- **TÚNEL:** o piso como o leito (onde a ravina passa por baixo, o aterro até 10 ou o tabuleiro); o ar até Y + 5 na coroa
  e Y + 4 no ombro, limpo só entre o piso e o teto (`Trilhos.limparEntre`, nunca até o céu); o teto e a parede (na
  berma) de revestimento: concreto com manchas de concreto rachado (o ruído 1061), ou tijolo queimado em 50% dos túneis
  das linhas de dormente de madeira; um nicho de 1 × 2 na parede a cada 24 a 30 blocos, alternando o lado; a boca de
  concreto de 2,5 a 6,5 do eixo, do piso até Y + 8 (ou até o chão, onde ele é mais baixo), e a verga em cima da
  abertura. Sem luz (não há energia). A rocha de fora não é tocada.

### A rodovia (cancela.md 3 a 5)
O trilho **nunca** mexe na faixa de uma rodovia (|lado da rodovia| < borda), nem põe o talude dele no talude dela. As
exceções são as da passagem daquela rodovia, na zona dela (em estações do trilho, a do perfil):
- **NÍVEL:** só o dono, embutido no bloco do topo da pista (o TRILHO_NA_PASSAGEM: no bloco do asfalto, ou no da laje,
  com METADE, onde a pista tem meio bloco), com o piso lido no próprio bloco; o buraco, a borda e o acostamento (o chão
  do bioma, sem laje) viram o asfalto do bioma; debaixo da areia que cobre a pista, nada (o trilho fica enterrado). Fora
  da faixa, no talude da rodovia, a **rampa**:
  T = o perfil mais a diferença até o topo do acostamento, sumindo (Greide.suave) nos 8 blocos do talude. O perfil já
  prende o trilho no topo do asfalto no cruzamento. ⚑ Desde a cota do trilho (07/10/2026), a rodovia fica plana na cota (sem
  laje) e o trilho chega plano em cota − EMBUTIDO: a diferença é zero, e a rampa fica para a cota que a rodovia recusar.
- **POR_CIMA:** o tabuleiro do viaduto passa por cima, sem pilar nem encontro a menos de borda + 1 da rodovia
  (SEM_PILAR), sem limpar embaixo.
- **POR_BAIXO** (debaixo da ponte que a rodovia já tem): na faixa (mais 1), só a coroa e o ombro (|lado| ≤ 2,5),
  limpando só até ⌊asfalto⌋ − 2 (o tabuleiro da rodovia fica; o pilar dela que cai na via sai). Vale para o leito
  (num vão de verdade maior que 10, o pontilhão sem pilar), para o viaduto (o tabuleiro sem pilar: a ravina que as
  duas atravessam) e para o túnel, que ali se abre e vira o leito (o tabuleiro da rodovia é o teto). A ponte do
  trilho que toca a zona POR_BAIXO nunca é treliça (o banzo de cima, em Y + 5, bateria no tabuleiro da rodovia) nem
  tem vão caído.
- **CORTADA:** nada na faixa nem no talude da rodovia; o trilho para antes: só o lastro até 4 blocos além da zona, só os
  dormentes até 8 (na reta). O cruzamento com outro trilho de mais prioridade: só o lastro na zona. Desde o lastro contínuo
  (08/10/2026), o só o lastro antes da rodovia guarda o dono e a laje, sem degrau, até a beira da rodovia: o dono cuja laje
  passaria por cima da faixa ou do talude dela fica com as camadas (`lajeNaRodovia`, a revisão do mesmo dia); no cruzamento com
  outro trilho, também as camadas (a seção "O lastro contínuo", as exceções).

### A sinalização da passagem de nível no chunk
`PassagensDaRodovia` (uma por rodovia, guardada) acha os trilhos a até 16 da rodovia (pedaço a pedaço de 1.024, pelas
regiões guardadas da Ferrovias), os cortes com ela (`Ferrovias.cortes`, a mesma conta do perfil) e, em todo cruzamento
de θ ≥ 25°, o plano da sinalização (`SinalizacaoDaPassagem.planejar`). ⚑ **Só geometria** (plano §3.11): sem o perfil do
trilho, todo cruzamento de θ ≥ 25° conta como se fosse de NÍVEL nas reservas (o que o perfil fez POR_CIMA perde um poste ou
um carro à toa). O plano do chunk escreve (EscritorDaPassagem.noChunk) só os de NÍVEL de verdade: os da zona de NÍVEL do
perfil no mesmo ponto.

### O estrago (ObrasDoTrilho, trilho.md 10; proposta do agente)
| canal (sal) | estrago | regra |
|---|---|---|
| 1040, 1041 a 1043 (estrago) | o pedaço arrancado | a cada 120 blocos, 25% vezes o multiplicador da linha (0,5 a 1,5) de um pedaço de 8 a 40 |
| 1044 | o que sobra | 60% os dormentes (o TRILHO sem os trilhos, só na reta); senão, e sempre na curva, só o lastro (desde 08/10/2026, o dono só com a laje: o TRILHO so_lastro, o TRILHO_NA_CURVA de dormente nenhum) |
| 1045 a 1048 | os trilhos soltos | em 30% dos pedaços, 2 a 6 TRILHO_SOLTO em fila na berma, em chão firme (25% erguidos) |
| 1050 a 1052 | coberto | a cada 64 blocos, 25% (vezes 1,6 no arenoso e 0,6 no de terra) de areia ou poeira: a cobertura do bioma no lugar do topo, o monte onde é grossa |
| 1025 (obras) | o vão caído | 20% de cada vão entre dois apoios (fora das pontes sobre a rodovia e debaixo da ponte dela): sai o tabuleiro, o lastro e o trilho; embaixo, em chão firme, entulho, concreto rachado e trilho solto (na treliça, a viga e a chapa); a fileira do pilar do lado do vão caído fica com o concreto rachado e o vergalhão para cima. O vão vizinho fica nos seus apoios |
| 1028, 1029 | a boca entulhada | 15% de cada boca: entulho de 6 a 12 blocos para dentro, cheio até o teto na boca (na coroa e no ombro, contado a partir do bloco do topo de cada faixa) e a 45° depois |
| 1030 a 1033 | o desabamento | a cada 200 blocos de túnel, 20% de um monte de 6 a 14 blocos (2 a 4 de altura) e o buraco no teto no meio; nenhum nos 80 blocos das pontas |
| 1020 | os dormentes | de madeira em 60% dos trilhos (cada via do pátio é um trilho) |

Fica **inteiro** nos 80 blocos das pontas de cada trilho e nas zonas de NÍVEL. Os ruídos de coluna (o dado nas
coordenadas, como os da Estrada) usam os canais 1060 a 1064. A tabela `ObrasDoTrilho.CANAIS` e o teste conferem os
pares (sal, canal), também contra os da Ferrovias.

### Os vizinhos do trilho
- **Os postes de luz** (`Estrada.postes`): o poste a menos de meia largura + 2,5 (6) do eixo de um trilho, ou em cima de
  uma reserva da cancela, não nasce (`PassagensDaRodovia.apagaPoste`; no caído, todas as colunas dele deitado).
- **Os postos e as ruínas** (`PlantaDaRodovia`, `PlantaDaRuina`): o lote que encosta no corredor de um trilho (até
  `Trilho.folga()`, 22 na linha: `CorredorDoTrilho`) fica fora. As vilas e as metrópoles não mudam: o pátio fica fora da
  cidade (D2).
- **As placas da rodovia** (`Sinalizacao.daRodovia`): nenhuma a menos de 16 de uma passagem (a faixa do trilho na rodovia)
  nem das reservas da cancela; as reservas da cancela entram nas reservas da rodovia.
- **Os carros** (`Frota`, mod dos carros): as reservas da cancela vêm nas da rodovia; o `NoTrilho` tira o carro que fica
  em cima da via (a menos de 4 do eixo), a não ser o de rodas no asfalto, com a célula do meio acima do bloco do trilho
  embutido; e o batido num poste que não nasce ([[09-os-carros]]).

## Os galpões e as estações (M4A1b, 07/10/2026)

### O pedido e as decisões
Os pedidos do dono de 06/10/2026 ([[transportes-m4a1]]): "Galpões junto às ferrovias, como destino final da mercadoria
transportada pelos trens"; "estações de passageiros na superfície, raras, só nas cidades menores (nas megalópoles, o metrô
faz esse papel)"; "a cada 10 galpões de estoque, 2 trens e 2 maquinários; bem menos frequentes que os carros"; "Todas as
estruturas devem apresentar efeitos de decadência e destruição". A decisão D4 de 07/10/2026: "Coloque o pátio [dos galpões]
na borda das metrópoles, próximo ao trem, não ao longo da linha": os galpões ficam só no pátio de cada metrópole com trem
(um por metrópole, D2), e nenhum na estação nem ao longo da linha. O resto é proposta do agente, do estudo dos pátios
(`patios.md` §3 a §6, no scratchpad da sessão de 06/10/2026) e da crítica (`docs/design/estudos/m4a1/critica.md`, 1.6, 2.3,
2.6 e 2.7), com os números medidos abaixo. Esta é a parte 1 do M4A1b (o Ruínas: os lugares); os trens e as máquinas no
lugar são a parte 2 (o mod Carros), que lê os dados daqui (feita em 07/10/2026: "Os trens e as máquinas no lugar", abaixo).

### Os três níveis (sem ciclo)
| nível | o quê | lê | quem lê |
|---|---|---|---|
| 1, `Terminais` e `Estacoes` (povoado) | o lado de carga do pátio e a via de carga, a cota, as reservas; as estações candidatas | o pátio PLANEJADO, as rodovias, os povoados, os vulcões, as linhas (só a geometria) | o PerfilDoTrilho (as paradas), as plantas, o corredor das ruínas e dos postos, o aeroporto |
| 1,5, `PerfilDoTrilho` | o trecho plano da parada ao lado (depois das passagens de nível); a altura do fim do ramal (a ponta B que a subida alcança) | o nível 1 | a planta da estação (a parada e a testa) |
| 2, `PlantaDoTerminal` e `PlantaDaEstacao` (cidade) | os lotes, as ruas (os nós fixados), G, os trens e os maquinários, as docas, as pilhas | o nível 1, o chão cru, a ponta da cruz da cidade | `Construcao`, `Rodovias.trechosPerto` e `plantasPerto`, o mod Carros |
| 3, o mod Carros (a parte 2: `Composicoes`) | as composições e as máquinas, o lugar e a pose | o nível 2, o perfil e as obras dos trilhos | o `Estacionar` (Estrada.DEPOIS) |

O lado de carga sai do `Ferrovias.plano` (o pátio planejado, que não lê as linhas), e as reservas DO TERMINAL também: quem
pede só elas (`Ferrovias.reservasDosTerminais`) não dispara a rota das linhas. As das estações, não: a estação candidata de
cada vila perto pede o ramal dela (a rota do ramal e as linhas perto) ou, sem ramal, as linhas perto (a parada); a
`Ferrovias.reservasPerto` (e a `reservado`) junta as duas e PEDE A ROTA. As linhas nunca leem o terminal nem as estações; o que
a rota das linhas lê (um desvio, um obstáculo do roteador) só pode pedir as `reservasDosTerminais`.

### O terminal de carga (Terminais, nível 1)
- **Só no pátio cardinal.** O prédio é um retângulo do mundo e só gira de 90 em 90 graus: ao lado de um pátio diagonal a fila
  viraria escada. Medido: **19,9% dos pátios são diagonais** (36 de 181) e ficam sem galpão, sem trem e sem maquinário (a
  decisão está com o dono, abaixo).
- **O sistema do pátio:** s anda do para-choque P (raio + PORTA, s = 0) para fora até a garganta (s = 320); t é o desvio de
  lado, positivo no lado +1 do `Povoados.posicao` da via principal (de G para P); a coluna (s, t) é P + s·u + t·v, com
  v = (u.z, −u.x) (`Terminal.bloco`, `local`, `retangulo`).
- **O lado de carga** (σ = +1 ou −1), a partir do eixo: a **via de carga** em |t| = 4·(laterais do lado + 1), mais uma via do
  pátio em escada (sai da última lateral do lado, ou da principal, 16 depois do fim da corda dela, com o para-choque na linha
  dos outros; `Patio.cargas`, papel PATIO, a ordem depois de todas as laterais: as sementes das laterais não mudaram); o
  **cais** em |t| = via + 2 (a 1,5 do eixo dela: o vagão de meia largura até 1,5 passa, a coluna dele é o ombro); a **fila**
  de lotes de |t| = cais até cais + fundura − 1 (fundura de 24 a 32); a **rua de carga** (Via.RUA) no eixo |t| = cais +
  fundura + 5. A fila vai de s = −18 até no máximo o fim da reta da via de carga (sFim = 320 − a agulha dela − 16): todo
  armazém tem o cais no trilho.
- **A testa** (s de −18 a −2, de um lado do pátio ao outro, na frente dos para-choques) e a **rua J→K** em s = −24 (J no eixo,
  K no eixo da rua de carga de cada lado); a **rua da cidade E→J** vem da ponta da avenida da cruz (E, em s = −48: o raio). A
  planta só faz essa frente com a rua da cidade e fora do pontilhão ("A frente e o recuo", abaixo).
- **A cota** (o porte, `Terminais.cota`, canal 1150): pequeno 20% (1 a 2 galpões), médio 50% (3 a 5), grande 30% (6 a 9). Os
  lados abrem na ordem (o primeiro pelo dado, 1151) enquanto a capacidade estimada ((sFim + 18)/62 galpões por lado) não cobre a
  cota, e só se a faixa do lado (da via de carga até a rua, de s = −30 até sFim + 2) fica a 14 ou mais das rodovias, a raio + 24
  das vilas, a raio + 40 das outras metrópoles, longe dos vulcões e fora do proibido.
- **As reservas** (`Terminais.Reserva`, retângulos do mundo): a faixa de cada lado, a frente do pátio (a testa e a rua J→K) e
  o corredor da rua da cidade. `Ferrovias.reservasDosTerminais(x0, z0, x1, z1, folga)` dá as dos terminais PLANEJADOS (sem
  rota); `Ferrovias.reservasPerto(...)` e `reservado(...)` dão essas e as das estações candidatas (com a rota: acima).

### A planta do terminal (PlantaDoTerminal, nível 2)
- **A fila** de cada lado, CONTÍNUA (o lote seguinte começa onde o anterior acaba): ARMAZEM de 28 a 60 ao longo e
  PATIO_DE_CARGA de 8 a 20 (25% o grande, de 24 a 36); o primeiro sorteado (55% o armazém), dois armazéns seguidos em 25%,
  nunca dois pátios; para na cota (COTA), no fim da reta (RETA) ou no **primeiro lote cujo chão cru passa de 24 do chão do
  terminal** (H − 1) numa das medidas que o cercam (DESNIVEL; desde 07/10/2026, a terraplenagem: abaixo). O último lote nunca é
  um pátio de menos de 12; depois da cota, 50% mais um pátio. O porquê de cada fila parar fica na planta (o `Fim`, que o
  `/dd ferrovia carga` imprime; PONTILHAO, sem a frente, quando o cais não sai do pontilhão em toda a reta). Até 07/10/2026 a
  regra era a do posto (os quatro cantos e o meio a até 4 do bloco debaixo do piso, `DESNIVEL`), que a estação ainda usa. Sem a
  frente, a fila começa no recuo (`inicio(i)`), e não em s = −18.
- **O piso** dos lotes é H (o topo do lastro do pátio): o chão do armazém em H + 1, o **deque do cais em H + 1,5** (o bloco de
  concreto e a laje: o piso do vagão fica 1,44 acima do topo do lastro, a crítica 2.2). A frente olha para a rua de carga; o
  fundo, para o trilho. O estado de 0,3 a 0,9 (10% de 0,9 a 0,97); o armazém de concreto (70%) ou de tijolo.
- **A testa:** o ESTACIONAMENTO (60%; o desenho da metrópole, com as vagas) ou um PATIO_DE_CARGA, e em 40% o escritório (o
  SOBRADO de 2 ou 3 andares) numa ponta.
- **As ruas** J→K e K→L (até 2 depois do último lote) com os nós FIXADOS em H − 1 (o asfalto no topo do lastro) dentro da
  planta, antes de qualquer rua sair dela (critica 3.2). A rua da cidade (`Rodovias.acessoDoTerminal`) pede a planta da
  metrópole (a altura de E) e só existe se a diferença cabe em 1 em 3 nos 24 blocos (8). Desde a revisão de 07/10/2026 a planta do
  terminal lê o mesmo nó E (o `Rodovias.plantaDoTerminal` passa a esquina da planta da metrópole, como a estação lê a da vila; a
  planta da metrópole não lê o terminal: não há ciclo) e, sem a rua da cidade, não faz a frente: só a rua de carga K→L de cada
  lado, com K 6 antes do primeiro lote, e o terminal fica atrás do barranco sem uma rua J→K que não leva a nada.
- **As explosões:** de 0 a 2, de raio 6 a 12, nos lotes.

### A terraplenagem do terminal (TerraplenagemDoTerminal, ChaoDoTerminal; 07/10/2026, proposta do agente)
**O porquê, medido no jogo** (o `/dd ferrovia carga` do mundo teste_m4j, semente 20261003, 7 centros de 16 km de raio, 07/10/2026;
os JSON em `saida/m4a1b_carga/` e `saida/m4a1b_procura_*/`): **19 terminais diferentes** (o pedido da tarefa dizia 18 e 11 sem
galpão; contados pela metrópole, dois aparecem em duas procuras e sobram 19), **12 sem galpão**, 19 galpões (1,0 por terminal; por
centro: 8, 0 | 0, 2, 0 | 0, 0 | 0, 0, 2, 2 | 0, 3, 0, 0, 0 | 0, 0, 1 | 0, 1) contra a cota média de 4,2; os trens por lugar seguem a
regra do dono (⌊0,2·G + u⌋), então quase não havia trem nem máquina no mundo (5 trens e 6 maquinários nos 19 lugares, nenhuma
sanfona, nenhum trem na linha). A fila parava no primeiro lote cujo chão cru
passava de 4 do piso; o teste (um chão ondulado de ±3) media 4,67 galpões por terminal e 2 de 145 vazios, e enganou. **A contagem do
jogo é a referência**; o chão dos testes do terminal foi recalibrado por ela (abaixo, "Medido";
[[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]).

**Como** (a conta pura na `TerraplenagemDoTerminal`; o mundo no `ChaoDoTerminal`), como o chão aplainado da metrópole e o chão do
aeroporto:
- **O núcleo** (`PlantaDoTerminal.nucleo`, retângulos do mundo: o terminal é cardinal): a frente, de s = −33 até −1, de um lado do
  pátio ao outro (a testa, a rua J→K, a ponta dela em J); e, em cada lado com fila, os lotes (do cais ao fim do lote; com a frente,
  desde s = −33: a rua J→K passa na frente do primeiro lote) e a faixa da rua de carga (do fim do lote até 9 além do eixo dela, de 9
  antes de K até 9 depois de L, 2 depois do último lote). A borda de 9 além do eixo das ruas do terminal (`BORDA_DA_RUA`, 4,5 da
  meia largura e 4 da rampa) cobre a faixa em que a rampa da Estrada não aterra o chão a mais de 5 abaixo do asfalto (a ponte): ali
  a rampa nunca acorda num pedaço e dorme no vizinho. Depois do último lote (e antes do primeiro, no recuo), o núcleo é só a faixa
  da rua de carga: a faixa da via de carga ali fica com o talude. Fica **no nível H − 1** (o y do topo do chão): o piso dos lotes, em
  H, fica em cima dele, e o asfalto das ruas do terminal, fixado em H − 1 na planta, no lugar dele. O topo do núcleo é o chão do
  bioma (o do acostamento: o pátio de terra batida entre os lotes e as ruas).
- **O talude:** fora do núcleo, a coluna a uma distância d dele fica a até ⌊d⌋ do nível (45°, a rampa da rodovia e do trilho): o
  aterro do bioma por baixo e o talude do bioma no topo, o corte com o "derrubar" das árvores. Onde o chão já cabe nisso, nada muda.
  Vai até 48 blocos (`MISTURA`); o desnível de um lote vai até 24, e com 32 sobravam degraus de até 12 na borda.
- **Quem fica de fora** (a obra deles vem depois ou já veio): a **seção de todo trilho** (a coroa, o ombro e a berma: o pátio, a via
  de carga, as linhas; nunca se cava debaixo do lastro, e o cais e a coluna seguinte, o ombro e a berma da via de carga, ficam com o
  trilho e com o lote); no talude, **a faixa das rodovias e das ruas de fora** (a pista, a calçada; a rua da cidade E→J também), o
  **miolo dos povoados** (até raio + 8: a cidade e o chão aplainado dela), o **chão dos aeroportos** (a cerca e a mistura) e o **corpo
  do pátio e o lado sem carga** (do lado do pátio, s ≥ 0, o talude só existe do cais para fora de um lado com fila).
- **O talude morre nas divisas** (a revisão de 07/10/2026, abaixo: antes ele só olhava a distância ao núcleo, e onde ele pulava uma
  coluna sobrava um paredão; a regra geral: [[../aprendizados/a-obra-nova-nao-acorda-o-limiar-pela-metade]]). Nenhuma divisa ganha
  mais que 1 de degrau sobre o que o chão já tinha:
  - a **divisa de chão cru** (o chão ali fica como está): o miolo dos povoados (o círculo raio + 8), o chão dos aeroportos e o lado
    do pátio sem fila além do talude do trilho de fora (s ≥ 0 e a 17 ou mais além da berma da via de fora: até 16 é o talude do
    trilho, que se assenta em cima do do terminal com a mesma rampa de 45° do mesmo nível). A coluna a uma distância e da divisa
    fica a até ⌊e⌋ do próprio chão: na divisa, a obra encontra o chão que fica. Quando as duas rampas de 45° não se encontram (o
    desnível passa de ⌊d⌋ + ⌊e⌋), a **reta** do nível, no núcleo, ao chão, na divisa: natural + (nível − natural)·e/(d + e), mais
    íngreme que 45° e nunca mais que 2 por bloco (`DESNIVEL_DA_DIVISA`: a planta não faz a frente que pediria mais, perto da cidade);
  - a **rodovia ou rua de fora**: a coluna a d_r da borda fica no cone de 45° do asfalto (a até d_r dele), ou onde já estava, se o
    chão já passava disso (o barranco da rua fica como era); se o cone do núcleo e o dela não se encontram além da rampa da Estrada
    (8 da borda), a reta do nível à beira da rampa. No talude dela o do terminal vem antes e a rampa se assenta em cima; o corte ali
    nunca desce mais que 5 abaixo do asfalto (mais fundo, a Estrada veria um vão de ponte e não faria a rampa) e, onde o chão já está
    a mais de 5 abaixo (a ponte: a Estrada não faz a rampa), o aterro não passa de 6 abaixo do asfalto até 4 da borda, subindo a 45°
    depois (o aterro que acordasse a rampa numa coluna e não na vizinha deixaria um degrau de até 5);
  - o **teto perto do pátio** (`tetoPertoDoPatio`, até 48 além da berma de uma via do pátio, fora da frente de um terminal com a
    frente): o trilho só faz a rampa (e a berma) no chão a até 11 abaixo do nível (`Trilhos.leito`: o pontilhão), e então sobe a
    coluna inteira até nível − d. O chão fundo fica fundo (até 12 abaixo do nível na faixa de 10 além da berma, e a até ⌊|lado| −
    3,5⌋ do próprio chão: a berma do pontilhão fica aberta no chão fundo, e a vizinha encontra esse chão); o quase fundo sobe 2 por
    bloco de chão acima do fundo (o degrau entre os dois fica em até 2); fora da faixa, o teto sobe a 45° até o nível.
- **A frente e o recuo** (`frente()` da PlantaDoTerminal, a revisão de 07/10/2026): a frente (a testa, J e a rua J→K, que recebem a rua
  da cidade) só existe se (1) **a rua da cidade chega**: a planta lê o nó E da planta da metrópole (a ponta da avenida da cruz, como
  a estação lê o da vila) e a subida de E a J cabe em 1 em 3 nos 24 blocos (8), a mesma conta do `Rodovias.acessoDoTerminal`; (2) o
  pátio **não está no pontilhão** nos para-choques (o chão cru a 12 ou mais abaixo do nível nas pontas das vias, s = −1 e −3, e, do
  lado sem via de carga, nas pontas da frente: lá o trilho não aterra a berma, e a frente aterrada encostaria em buracos); (3) a rua
  da cidade **não sai da frente numa ponte** (o chão cru a mais de 5 abaixo do nível, logo fora do núcleo, no eixo e a 6 dele); e (4)
  o chão logo fora do miolo da cidade, em toda a largura do núcleo, fica a até 2 por bloco do nível na distância da borda da frente
  ao miolo. Sem a frente, cada fila **recua**: começa no primeiro s (de 16 em 16 depois de −18) com o cais fora do pontilhão de 37
  antes dele (`ANTES_DO_INICIO`: o começo do núcleo e a faixa do teto perto do pátio) até a linha de depois, com a rua de carga de K
  (6 antes do primeiro lote) a L, sem testa, sem J e sem a rua da cidade (o terminal atrás do barranco); se não há esse s na reta, a
  fila nem começa (`Fim.PONTILHAO`). Os lotes ao lado de um pontilhão da via de carga ficam: a fundação deles enche do chão ao piso
  (o muro de arrimo da Construcao).
- **A ordem no chunk:** Terraplenagem (a metrópole) → ChaoDoAeroporto → **ChaoDoTerminal** → as rodovias e as ruas → os trilhos → os
  postes → Construcao. As colunas das rodovias saem antes (conta pura). Cada coluna só lê o chão dela e a conta: a ordem dos chunks
  não muda nada, e nada é escrito fora do chunk (o "derrubar" das árvores, como na estrada, alcança os chunks vizinhos).
- **A planta mede** o chão cru numa grade: uma linha de s a cada 16 a partir da rua da testa, em três t (o cais, o meio do lote, o
  eixo da rua de carga); cada lote confere as linhas que o cercam (de antes do começo a depois do fim), e as medidas são guardadas
  (os lotes vizinhos dividem as linhas). O lote não cabe se alguma passar de **24** do nível (`DESNIVEL_MAXIMO`: um morro ou um vale
  que a obra não cobre); a testa confere os cantos e o meio com o mesmo limite. A frente mede mais: as pontas das vias e do lado
  sem via de carga, a saída da rua da cidade e a borda do miolo (de 8 em 8 em t); o recuo, o cais nas linhas da grade. As alturas
  continuam só na planta (a crítica 3.2): a terraplenagem não muda nenhuma rua.
- **Os limites de verdade**, onde a fila para: a cota, o fim da reta da via de carga e o desnível; sem a frente, o pontilhão do cais
  em toda a reta. O vulcão, o proibido, as rodovias, as vilas e as outras metrópoles já ficam fora da faixa de cada lado no nível 1
  (o lado que encosta neles nem abre).
- **O que fica** (a medida: abaixo): o degrau das outras obras nas regras delas (o barranco de uma rua que já existia, o lado do
  pontilhão), e as fundações dos lotes à mostra. O chão de verdade (as crateras e as ravinas, que o Greide da planta não vê) pode
  ainda pôr um pontilhão onde a planta não o previu: a conferir nas fotos do jogo.

### A proporção do dono, por lugar
"A cada 10 galpões de estoque, 2 trens e 2 maquinários" (`PlantaDoTerminal.quantos`): o lugar é a metrópole (G = os ARMAZEM
do terminal dela); **trens = ⌊0,2·G + u⌋** e **maquinários = ⌊0,2·G + u'⌋**, com u e u' do sal da proporção (canais 1170 e
1171). Como ⌊a + U⌋ = ⌊a⌋ + [U ≥ 1 − frac a], a esperança é exatamente 0,2 por galpão, e o número de um lugar nunca erra por 1
ou mais. A estação não tem galpão (D4): G = 0, nenhum trem nem maquinário. Só os ARMAZEM do terminal contam (os GALPAO das
cidades não).
- **O PÓRTICO conta como um maquinário** (a regra escrita): só com maquinários ≥ 1, com 60%, o primeiro PATIO_DE_CARGA grande
  (24 ou mais) da fila vira PORTICO (depois de contar G: não muda G); os outros (`maquinasSoltas()` = maquinários − 1) são do mod
  Carros: a EMPILHADEIRA nas docas, a REACH_STACKER junto das pilhas (só onde há contêiner) e o AUTO_DE_LINHA numa via do pátio
  ou na linha perto dele.

### As estações (Estacoes, nível 1; PlantaDaEstacao, nível 2)
- **A de TESTA**, no fim de cada ramal: P é o para-choque, u o rumo da vila para fora. A plataforma (o deque 1 acima do topo
  do lastro, de 4 a 7 de largura, de 40 a 100 de comprimento) ao lado do trilho, do para-choque para fora; em 30%, outra do
  outro lado. Na frente do para-choque, o lote da ESTACAO (de 20 a 30 de largura), ou o largo do APEADEIRO (a PRACA, 20%). A
  rua de acesso continua a rua da cruz da vila (E, a ponta dela) até a frente do lote, de 12 a 29 blocos, o bastante para não
  subir mais que 1 em 3; se a porta do ramal deslizou (até 32), um pedaço de lado (F→G). O piso é a altura do PERFIL no fim
  do ramal (`perfil.perfil(ramal).altura(comprimento)`: o topo do lastro de verdade, plano nos últimos 160 blocos), e não o
  `alturaB` do ramal (a altura desejada: o perfil a traz para dentro do que a subida de 1 em 30 alcança da agulha, e no morro o
  trilho fica blocos acima ou abaixo dela). Se o perfil ali não é um bloco inteiro, não há estação (⛑ 07/10/2026, a revisão:
  com o `alturaB`, 3 de 21 estações de testa num chão de ±40 ficavam de 3 a 14 blocos fora do trilho).
- **A PARADA ao lado da linha:** numa perna reta e cardeal de uma linha que cruza o prolongamento de um braço da cruz de uma
  vila "ao lado", a d − raio de 48 a 400 do centro, a 150 + Lp/2 + 30 ou mais das pontas da perna e a 600 das pontas da linha,
  com 60%. O `PerfilDoTrilho` recebe o trecho plano (Lp/2 + 30 de cada lado do ponto C, na altura do natural arredondada),
  DEPOIS das passagens de nível e longe de qualquer cruzamento; se não couber, não há parada (`Perfil.parada(s)` dá NaN). A
  plataforma do lado da vila, o lote da estação atrás dela (o largo e o prédio, de frente para a vila) e a rua de acesso pelo
  braço, em nós a cada no máximo 32 com a altura do chão combinada (subida de até 1 em 3, E e F presos). Só onde o perfil é
  LEITO na plataforma.
- **As duas** ficam fora se a envelope encosta numa rodovia (13), noutro trilho, noutra vila ou metrópole, ou no proibido. Sem o
  desvio de cruzamento do estudo (fica para depois).

### Os prédios e os blocos novos
Os tipos no fim do `Predio.Tipo`: ARMAZEM, PATIO_DE_CARGA, PORTICO, ESTACAO e PLATAFORMA; os desenhos no `PrediosDaFerrovia`
([[08-cidades-e-estradas]], "Os prédios da ferrovia"), girados e estragados pelo Arquiteto. Os blocos (BlocosRuinas, "o
terminal e a estação"; os JSON do `lab/gera_galpoes.py`, as texturas do `lab/gera_texturas.py`, sementes 9801 a 9835, na
faixa 9801-9849 do M4A1b; a 9901-9920 é do aeroporto, M4A1d):

| id | o que é | estados |
|---|---|---|
| `laje_de_concreto` | o deque do cais (a laje com a textura do concreto) | type |
| `conteiner` | a chapa ondulada enferrujada das pilhas (6 cores; a ponta da porta, fechada ou aberta, simétrica) | cor × parte (lado, porta, aberta) × facing: 72 |
| `letreiro_estacao` | a locomotiva de frente, sem palavra (como os letreiros do M3c2) | facing |
| `relogio` | o relógio parado, os traços das horas sem número, os ponteiros em 4 horas | facing × hora: 16 |

As **pilhas de contêineres** são blocos (a crítica 2.7: o contêiner é veículo só no vagão e na garra), escritas pela
`Construcao` a partir da `PlantaDoTerminal.Pilha` (cada contêiner de 6 ou 12 por 2 por 2, de 1 a 4 de altura, as cores de
cada um, a porta aberta em 18%, 2% caídos no corredor), em cima do piso do pátio de carga (45% deles) e do pórtico (sempre).
O desenho do lote deixa o lugar delas livre (o mesmo sorteio próprio, `PrediosDaFerrovia.pilhas`). No pátio de carga com as
vagas de caminhão (40%, `PrediosDaFerrovia.temVagas`, outro sorteio próprio que o desenho e as pilhas leem), as faixas vão de
z = 2 a 10 (o pátio de manobra do armazém de 12: o caminhão de 9,5 cabe) e as pilhas só começam em z = 13, sem o caído no
corredor da frente; a sucata e os tambores ficam fora das vagas. Quem põe algo no lote lê as pilhas pela
`PlantaDoTerminal.pilhasDoLote(lote, corredores)` (o Vagas e as máquinas): elas são blocos da Construcao, fora do Volume.

### Como entra no mundo
- O **chão do terminal** (`ChaoDoTerminal.aplainar`, desde 07/10/2026), no Estrada.place depois do chão aplainado da metrópole e
  do chão do aeroporto e antes das ruas, dos trilhos e dos prédios: o núcleo em H − 1 e o talude (a seção "A terraplenagem do
  terminal"). Os terminais do chunk saem do `Rodovias.terminaisPerto` com a folga da MISTURA.
- `Rodovias.trechosPerto` devolve as ruas do terminal e das estações (só das plantas, com os nós fixados) e a rua da cidade
  (só para o chunk perto dela: pede a planta da metrópole); `plantasPerto` devolve as plantas (a Construcao constrói os lotes,
  as pilhas e o entulho das explosões). As ruas não têm mobiliário (não são de nenhuma cidade); a Frota põe nelas os carros de
  rua de vila.
- A via de carga entra no `Patio.trilhos()`: o `trilhosPerto`, o PlanoDaFerrovia e o Trilhos a constroem como as laterais.
- As ruínas e os postos (`CorredorDoTrilho.longe`) recusam o lote a menos de 8 de uma reserva (`FonteDeTrilhos.reservado`, que a
  fonte do Rodovias responde pela `Ferrovias.reservado`).
- O mod Carros: a `Mistura.Lugar.DOCA` (caminhões ~70%, picapes) nas vagas pintadas do pátio de manobra do armazém e do pátio de
  carga (`Vagas.temCarros`), fora das pilhas de contêineres (`PlantaDoTerminal.pilhasDoLote`), [[09-os-carros]].

### O que os trens leem (a parte 2, o mod Carros)
Tudo conta pura, pelo `Rodovias` do mundo:
- `rodovias.terminaisPerto(x0, z0, x1, z1, folga)` (as plantas) e `rodovias.plantaDoTerminal(m)`; `ferrovias.terminal(m)` (o
  nível 1: o pátio final, os lados com a via de carga de cada um, `bloco`, `local`, `retangulo`);
- da `PlantaDoTerminal`: `galpoes()`, `trens()`, `maquinas()`, `portico()` e `maquinasSoltas()`; `docas()` (o armazém, o lado, o
  deque {x0, z0, x1, z1} com o topo em H + 1,5, o pátio de manobra com o topo em H + 1 e o rumo do deque para o trilho);
  `pilhas()` (o retângulo, a base, o eixo, a porta, as cores, as abertas, o caído); `corredores()` (os retângulos livres dos
  pátios de carga, onde a máquina anda); `vias()` (cada via do pátio com a reta livre, em estações do trilho: a principal depois
  da primeira agulha, as laterais e as de carga depois da corda, até 2 antes do para-choque); `fila(i)` e `piso()`;
- a altura do trilho é a do `PerfilDoTrilho.topoDoTrilho(trilho, s)` (o pátio é plano em H); as linhas do pátio, pelo
  `ferrovias.ligadas(m)` e `linha(m, o)`.

### Os trens e as máquinas no lugar (a parte 2, o mod Carros, 07/10/2026)
O como está em [[09-os-carros]] ("Os trens e o maquinário no mundo"); aqui, o que a ferrovia precisa saber:
- **A contagem é a da planta** (`PlantaDoTerminal`): `trens()` composições e `maquinasSoltas()` máquinas por lugar, exatas (o
  ComposicoesTest compara lugar a lugar: 138 trens e 88 máquinas soltas em 145 lugares, 0,199 trem por galpão, depois da
  terraplenagem; antes, 128 e 80). O pórtico continua
  sendo os blocos do Ruínas.
- **Onde:** nas retas livres das vias do pátio (`vias()`; a via de carga primeiro em 40% dos parados, junto do cais), na garganta
  (a via principal, a cabeça na agulha), na linha de cada metrópole de 400 a 3.000 blocos da ponta dela (só no LEITO, longe das
  pontes, dos túneis, das zonas de passagem, de outro trilho, das rodovias e das estações), nas docas (`docas()`, o deque) e nos
  corredores com pilhas (`corredores()`, `pilhas()`). 53% dos trens descarrilados (a garganta e a sanfona).
- **No trilho, o topo do trilho é o da construção:** desde a via contínua, o `ObrasDoTrilho.topoDoLastro` (o plano que o bloco
  dono desenha) mais o `TOPO_DO_TRILHO` (`Trens.topoDoTrilho`); o truque se apoia nos eixos dele e se inclina com o trilho (o
  `Mecanismo`). Medido: 1.758 pivôs a até 0,41 px e 7.258 rodas a até 0,29 px do trilho do modelo.
- **Fora do trilho:** a seção do trilho (a coroa, o ombro, a berma) e o talude da Estrada até o chão cru; a sanfona fica a até 11
  blocos do eixo (16 o que rolou do aterro), dentro do corredor do trilho (22).
- **O bloco do meio** do veículo da ferrovia vai na célula mais baixa livre da coluna do meio (o Estacionar): o trilho, o
  para-choque e o cais nunca saem. O trem é a exceção que fica em cima da via.
- **O chunk** pede os lugares com o terminal a até 240 dele e os das linhas que passam perto (só a metrópole da ponta a até 3.600
  blocos, ao longo da linha). Cada lugar custa uma vez ~48 medidas do chão cru (~0,1 s) e o perfil das linhas da metrópole.

### Os pallets e as paleteiras (o ajuste do M4A1, 07/10/2026)
O dono, 07/10/2026: "gostaria de inserir nas áreas de terminais de trem – e, em menor escala, nos mercados das cidades – as
paleteiras e os blocos de pallet, já que ambos estão ligados à logística" (os interiores mais a fundo ficam para a atualização dos
props). Proposta do agente, com os números medidos abaixo:
- **O bloco PALLET** (`BlocosDaLogistica`, `bloco/Pallet`): o pallet de madeira de 1 x 0,75 m e 0,16 m de alto (as tábuas de
  baixo, os nove tocos, as três travessas e as cinco tábuas de cima), o comprido para a facing; onze formas: o vazio, o quebrado
  (as tábuas que faltam, o toco partido, a tábua solta atravessada), a pilha de 2 a 6 (cada um um pouco fora do de baixo), as
  caixas de papelão, os sacos de ráfia, o fardo embrulhado no filme com a cinta e as caixas caídas; com `laje=true`, a meia laje
  de concreto embaixo e o pallet em cima (o do cais, no lugar da laje). Sem palavra, sem marca. Pede machado. Os JSON saem do
  `lab/gera_galpoes.py`; as texturas, de "a logística" do `lab/gera_texturas.py` (sementes 9971 a 9976: a madeira, o toco, o
  papelão, o saco, o filme e a cinta).
- **Onde, no desenho** (`Logistica`, no fim do desenho de cada lote, com o sorteio próprio: a sequência do desenho não muda): no
  ARMAZEM, no cais (as duas fileiras de dentro do deque, no lugar da laje: a de fora fica junto do vagão), dentro do galpão do lado
  das portas do cais e da frente (nunca na frente do vão), em fileiras de estoque ao longo das paredes dos lados e no pátio de
  manobra, na fileira junto da parede, do lado das portas (fora das vagas); no PATIO_DE_CARGA e no PORTICO, na beira dos
  corredores (a fileira junto das pilhas), nunca numa pilha nem nas vagas; sem pilhas, onde houver lugar; no cais, como no
  armazém. Em grupos de 1 a 4 (ou 2 x 2), com as peças do lugar (o vazio, a pilha, o carregado) e a forma pela posição
  (`Logistica.forma`, que a Construcao usa).
- **Os veículos fogem deles sozinhos:** os pallets estão no desenho do lote (o Volume), que os caminhões das docas (Vagas), as
  máquinas (Maquinas: a empilhadeira só na laje do deque) e as paleteiras leem; os trens ficam no trilho, fora do lote.
- **As paleteiras** (o veículo PALETEIRA do mod Carros, `Paleteiras`): de 0 a 2 por armazém, uma em 35% dos pátios de carga e dos
  pórticos, quase sempre ao lado de um pallet (os garfos virados para ele), às vezes com um pallet nos garfos (a tombada, nunca);
  no cais, em cima da laje, deslizada até meio bloco se os garfos de 2 px ficam sem célula na coluna do meio (o bloco que
  desenha; ⛑ 07/10/2026, a revisão do ajuste do M4A1). O como está em [[09-os-carros]] ("As paleteiras no mundo").
- **As fotos:** `/dd ferrovia ir` com os tipos paleteira, pallet, mercado_paleteira e mercado_pallet ([[05-ferramentas-de-teste]]);
  o roteiro proposto, `mods/dev/roteiros/ajuste-m4a1-logistica.txt`.
- **Medido** (LogisticaTest, 07/10/2026, 300 desenhos de cada): 300 armazéns, 17,4 pallets por armazém (todos com algum), 6,5 no
  cais; 300 pátios de carga e pórticos (164 com pilhas), 7,2 por pátio (294 com algum); 300 mercados, 2,1 por mercado (244 com
  algum: menos que no terminal, como o dono pediu); a forma em 40 mil posições nas proporções da conta (o cais carregado 50%,
  quebrado 10%). Nos terminais do PaleteirasTest (40 terminais de 2 mundos): 4.542 pallets em 400
  lotes (3.665 nos armazéns, 830 nos pátios de carga, 47 nos pórticos), 1.670 no cais, nenhum numa pilha, debaixo de um veículo ou
  na fileira do cais junto do trilho; 271 paleteiras (204 nos armazéns, 63 nos pátios de carga, 4 nos pórticos), 196 delas (com
  as dos mercados) ao lado de um pallet (197 antes da revisão do ajuste do M4A1, que desliza as paleteiras sem célula na coluna do meio), todas com uma
  célula na coluna do meio (antes, pela medida da revisão de 07/10/2026, 49 de 667 nos mundos 11, 22 e 33 ficavam só com os pedaços invisíveis).

### O que o aeroporto lê (a reserva do nível 1)
`ferrovias.reservasPerto(x0, z0, x1, z1, folga)` (List<Terminais.Reserva>, com o `dono`) ou `ferrovias.reservado(...)`: as
faixas dos terminais planejados e as envelopes das estações candidatas. Nenhuma pede o chão; as das estações PEDEM A ROTA (o
ramal de cada vila perto, as linhas perto). Ligado na integração de 07/10/2026 ([[12-os-aeroportos]]): a cerca fica a
`Aeroportos.LONGE_DA_RESERVA` (64) delas, o acesso a 30 e as luzes de aproximação a 16. O sítio do aeroporto (e a rua dele) fica a uma folga delas, e o aeroporto fica
assim no nível 1,5 ou acima: se a rota das linhas um dia desviar do aeroporto, o sítio dele só pode ler as
`ferrovias.reservasDosTerminais(...)` (sem rota), senão vira ciclo. Os trens e as máquinas da parte 2 não pedem reserva nova: ficam dentro das
reservas do terminal (as máquinas), nas vias do pátio e na garganta, e a até 16 blocos do eixo das linhas (a sanfona), dentro do
corredor de que o aeroporto já fica longe (os trilhos, a 30 ou mais).

### Os sorteios (os canais 1150 a 1199)
O terminal no nível 1 com o `SAL_TERMINAL` (1150 o porte, 1151 o primeiro lado, 1152 a fundura); a planta do terminal com o
`SAL_LOTES` (1160 a 1169) e o `SAL_PROPORCAO` (1170 os trens, 1171 os maquinários); as estações com o `SAL_ESTACAO` (1180 a
1187) e a planta delas com o `SAL_PLANTA` (1190 a 1193). As tabelas `CANAIS` das quatro classes; o PlantaDoTerminalTest confere
que nenhum par (sal, canal) se repete, também contra os da Ferrovias e das ObrasDoTrilho, e que todos ficam em 1150-1199. O
desenho e a planta leem os mesmos sorteios de fora do desenho (`PrediosDaFerrovia.SAL_ARMAZEM` e `SAL_PILHAS`).

### Medido (PlantaDoTerminalTest no chão de relevo e EstacoesTest no ondulado, 5 mundos de 98 × 98 km, 07/10/2026)
Desde a terraplenagem (07/10/2026) os números do terminal são os do **chão de relevo** (`MundoDaFerrovia.relevo`, o
RelevoDeMentira), calibrado pelo jogo; os de antes, no chão ondulado (±3), mediam 677 galpões, 4,67 por terminal e 2 de 145 sem
galpão, e enganaram (no jogo, a mesma regra deu 12 de 19 sem galpão). As estações continuam no ondulado. Os números abaixo são os
depois da revisão da terraplenagem (a frente e o recuo, o talude que morre nas divisas; a mesma data); os de antes dela, entre
parênteses.

| o quê | medida |
|---|---|
| a calibração do chão (o `oChaoDeRelevoEDoJogo`) | 400 cercas do tamanho das dos aeroportos (1.100 × 407): a média do desvio do chão cru até H, p10 3,5, p25 4,6, p50 7,2, p75 12,9, p90 18,3; o p90 7, 10, 15, 27, 37; o maior 12, 16, 26, 49, 64 (no jogo: médias 3,8 e 10,7, p90 8 e 23, maiores 17 e 67). A regra antiga (±4) nos mesmos mundos: **99 de 145 sem galpão (68%), 0,88 por terminal** (no jogo: 12 de 19, 1,0) |
| metrópoles | 609; 181 com pátio, **36 diagonais (19,9%, sem terminal)**; 145 com terminal (80,1% das com pátio); 1,55 lados por terminal |
| cotas | 1: 15, 2: 16, 3: 16, 4: 24, 5: 23, 6: 10, 7: 7, 8: 15, 9: 19 (a média, 4,87) |
| galpões por terminal | 0: 4, 1: 14, 2: 19, 3: 20, 4: 22, 5: 23, 6: 9, 7: 11, 8: 13, 9: 10; **117 de 145 na cota inteira**; 28 abaixo dela (10 pelo desnível, 18 pela reta: os lados cheios até o fim) |
| sem galpão | **4 de 145 (2,8%)**, todos parados no desnível (o morro de verdade, mais de 24 do nível) (antes da revisão, 9: o pontilhão da frente não recuava) |
| a frente e o recuo | **67 de 145 terminais sem a frente** (63 deles com galpão): sem a rua da cidade, com o pátio no pontilhão nos para-choques, com a rua da cidade saindo numa ponte ou longe demais do chão da cidade; no primeiro mundo, 14 com a frente (todos com a rua da cidade), 5 sem ela por falta da rua e 3 com a subida cabendo |
| os fins das filas | cota 117, reta 86 (o lado cheio até o fim e o outro continua), desnível 13, o lado nem aberto 9, pontilhão 0 |
| galpões | 640: **1,32 por 100 km², 4,41 por terminal (91% da cota)** (antes da revisão, 636 e 4,39) |
| a proporção | **0,198 trem e 0,194 maquinário por galpão** (127 e 124); a regra pura, 0,1999 em 200.000 lugares; nenhum lugar erra por 1 |
| pórticos | 43 |
| lotes | 1.199 (49 de testa, 8 escritórios: a testa só com a frente; antes, 86 e 15); 640 docas; 1.441 pilhas com 3.037 contêineres (18% com a porta aberta, 27 caídos; as pilhas atrás das vagas de caminhão desde a revisão de 07/10/2026) |
| a fila | começa no armazém em 53%, acaba no pátio de carga em 35%; 129 pares de armazéns seguidos; 32% de tijolo; 33 comprimentos |
| as ruas | 329; pedindo a altura dos nós antes da planta, 101 de 108 com o chão cru fora de H − 1; 952 alturas conferidas em H − 1 depois dela; a frente (J e a rua J→K) só com a rua da cidade (o `aFrenteSoExisteComARuaDaCidade`) |
| estações | 181 em 7.206 vilas (**2,51% das vilas, 0,37 por 100 km²**): 168 de testa (40 apeadeiros), 13 paradas (de 15 candidatas: o perfil recusou o trecho plano de 1, e 1 não coube na planta: o chão, a obra ou a rua); 241 plataformas (60 estações com duas); todas com a rua de acesso |
| reservas | 515 de terminal: a linha ou o ramal mais perto, a 38 blocos; 422 de estação: nenhum outro trilho a menos de 64 |
| perto dos terminais (um mundo) | 2 postos e 38 prédios de ruína, nenhum nas reservas (sem as reservas, nenhum entraria nelas: as faixas já ficam longe das rodovias); a fiação: 80 lotes dentro de reservas recusados pelo corredor, e com tudo reservado nenhum dos 40 postos e prédios de ruína nasce |
| a estação de testa | 185 no topo do lastro do perfil (os 5 mundos e o das serras); nas serras, 26 candidatas de testa, 4 com a ponta do ramal a 4 a 28 blocos da altura desejada: nenhuma delas com estação (o lote não fica plano na altura do perfil) |
| os carros das docas (ComposicoesTest, 2.000 lotes sorteados) | armazém 3.892 veículos (3.933 antes dos pallets do ajuste do M4A1), 69% caminhões; pátio de carga 341, 69% caminhões (antes da revisão, 1,4%); 122 pátios com vagas e pilhas, nenhum carro nelas |
| custo | não medido no jogo. Desde a terraplenagem, a planta mede o chão cru numa grade guardada (as linhas de 16 em s, três t) e, desde a revisão, as pontas da frente, a saída da rua da cidade, a borda do miolo e o cais do recuo: **76 medidas por terminal na mediana, 142 no maior** (antes da revisão, 59 e 113; no jogo, ~2 ms cada, a conta do Greide: ~0,15 a 0,3 s, uma vez), e pede a planta da metrópole (o nó E; a cidade já a pede para o chão dela); a estação, uns 3 lotes e a rua. O chão do terminal no chunk não mede nada (lê a própria coluna); o plano do chunk agora acha as ruas de fora a até 56 da borda e as vias do pátio a até 48 da berma (a conta pura; os 2 mundos do TerraplenagemDoTerminalTest em ~10 s, como antes) |

### Medido: a terraplenagem (TerraplenagemDoTerminalTest, 2 mundos de 98 × 98 km, 53 terminais, chão de relevo, 07/10/2026)
O "mundo" é o chão cru (o topo de cada coluna depois da obra é o alvo da conta); o chão final simula, na ordem do Estrada.place, a
cidade, o terminal, a rodovia (a pista e a rampa de 8, sem o aterro ao lado da ponte: o chão a mais de 5 abaixo do asfalto) e o
trilho do pátio (a cama em H − 1; na berma, nada no pontilhão, o chão a mais de 11 abaixo do nível; a rampa de 16, sem aterro no
chão a mais de 11 abaixo), **com e sem a obra**: o DEGRAU CRIADO é o degrau com a obra menos o de antes dela (contado como pelo menos
1). Os números depois da revisão (07/10/2026); os de antes dela, no mesmo simulador, entre parênteses.

| o quê | medida |
|---|---|
| os planos dos chunks | todos os chunks em volta dos 53 terminais (o núcleo e a MISTURA) em 10,0 s (a conta pura; no jogo, cada chunk perto de um terminal paga a dele) |
| os lotes no nível | 374.928 colunas de lote em H − 1 (mais 27.085 na seção da via de carga: o cais e a coluna seguinte, com o trilho); **52% cortadas (até 25) e 37% aterradas (até 22)**; 158.364 colunas de rua do terminal no nível |
| o talude | 1.321.702 colunas, 106.046 mexidas (a distância até o núcleo: 54% a até 4, 78% a até 8, 99,9% a até 32); corte até 24, aterro até 26; **nenhum degrau de mais de 1 entre colunas da obra no talude de 45° onde o chão tinha até 1** (3,9 milhões de pares); 2.231 colunas na reta do nível ao chão de uma divisa (4.635 pares, até 2 além do degrau do chão); 1.949 pares com o alvo preso por uma rua de fora; na borda da MISTURA, 34.199 vizinhas, 22 com degrau de 2 |
| contra a divisa de chão cru (antes das outras obras) | o miolo: 8.018 vizinhas, 12 com degrau criado, todos de 1; o pátio cru: 523 vizinhas, nenhum |
| fora das outras obras | nenhuma coluna na seção de um trilho; 63.336 no talude das ruas do próprio terminal, 5.743 no talude de uma rua de fora (com o limite do corte); nenhuma na faixa de uma rua de fora, no miolo de um povoado, no chão de um aeroporto ou no corpo do pátio |
| **o chão final, o degrau criado pela obra em cada divisa** | **dentro da obra, 464 de 2,82 milhões de pares (0,02%), até 2** (antes: 201, até 15); **com o miolo da cidade, 11 de 6.974, até 1** (antes: 459, até 17); **com o pátio, nenhum em 560** (antes: 12, até 14); com a rua onde há a rua da cidade, 1 de 636, de 1; **com a rua onde ela não existe, nenhum em 424** (antes: 158, até 17); **com o talude do trilho, 5 de 4.172, até 1** (antes: 98, até 28); **com o trilho (a cama, ou a berma aberta do pontilhão), nenhum em 5.447** (antes: 136, até 27); com o chão de fora, nenhum em 32.354. O degrau que fica (até 12) é o das outras obras: o lado do pontilhão, o barranco de uma rua |
| a ordem dos chunks | 221.791 colunas da obra em 1.500 chunks, noutra instância e noutra ordem: as mesmas (o nível, o núcleo, as distâncias, o limite do corte, a divisa, o pátio e os cones das ruas) |

O paredão da revisão, na conta do revisor (uma cópia do HEAD, 3 mundos, 77 terminais): na linha dos para-choques, 80 pares com
degrau de 8 ou mais criado pela obra, em 7 terminais, até 27 (74 ao lado de um pátio em pontilhão); o exemplo, o terminal da
metrópole (15143, 26895), nível 82, a coluna (14656, 26903) aterrada de 62 para 81 ao lado da (14655, 26903) em 62. Esse terminal
agora fica sem a frente (o pátio no pontilhão nos para-choques: o chão cru 22 abaixo do nível) e recua: a fila começa em s = 62 e
enche a cota (2 galpões).

Os chãos são de mentira: **a contagem que vale é a do jogo**, o `/dd ferrovia carga` num mundo novo (a rodada de fotos; os
`fins_das_filas` dizem por que cada fila parou), e as fotos dos cortes e dos aterros.

### O que difere do estudo (proposta do agente; a trava de coerência)
- **O pátio único** (a rodada 2 do M4A1a): o estudo pensava em pátios cardeais e de passagem por linha; aqui o terminal fica
  no pátio único da metrópole, nos lados dele, e não há travessia de pátio em nível nem armazém na estação (D4).
- **O pátio diagonal fica sem terminal** (19,9% dos pátios). O estudo pedia mais peso ao cardinal na escolha do rumo (a
  penalidade de 30°, que o M4A1a já usa). **Decisão para o dono:** (a) aceitar (essas metrópoles não têm galpão nem trem); (b)
  subir a penalidade da diagonal (muda a malha); (c) um terminal cardinal ao lado da porta, com uma via de carga em curva.
- **O cais em H + 1,5** (o bloco e a laje), e não em H + 1: a crítica 2.2 (o piso do vagão a 1,44).
- **A via de carga começa no fim das laterais do lado** (a escada do M4A1a), e não em s = 4; a fila só vai até o fim da reta.
- **A fila** começa sorteada, aceita dois armazéns seguidos e acaba às vezes num pátio (a crítica 1.6); o "pátio curto" que não
  fica no fim é o de menos de 12 (o estudo: o de menos de 24).
- **A parada** usa o natural arredondado e fica longe de qualquer cruzamento (20 além da zona); sem o desvio de cruzamento.
- **As máquinas** do estudo (o caminhão-guindaste, a pá-carregadeira, a socadora) ficam de fora: a lista é a da crítica 2.7
  (empilhadeira, reach stacker, auto de linha, e o pórtico contando como um).
- **A terraplenagem** (07/10/2026): o estudo assentava os lotes no chão cru (o critério do posto, ±4), e no jogo isso deixou 12 de 19
  terminais sem galpão. Aqui o terminal corta e aterra até 24 do nível (H − 1) e faz o talude de 45° até 48 blocos; os números (o
  24, o 48, a grade de 16) são proposta do agente, medidos no chão de relevo. Na revisão (o mesmo dia), o talude morre nas divisas
  e a frente (a testa, a rua J→K) só existe com a rua da cidade e fora do pontilhão; sem ela, a fila recua (no chão de relevo, 67 de
  145 terminais sem a frente, 63 deles com galpão): o estudo punha a testa em todo terminal. **A conferir no jogo** (o integrador):
  o `/dd ferrovia carga` de novo nos 7 centros (os `fins_das_filas`, a `frente` e os `inicios_das_filas`) e as fotos dos cortes, dos
  aterros e das divisas (a borda da cidade, o pátio nos para-choques, a rua da cidade).

### Onde quebra, e como se percebe
- **Um lote em cima do trilho ou dentro da cidade:** o `nenhumLoteNumTrilhoNemNaCidade` (a coroa de todo trilho perto, as
  linhas e os ramais a mais de 7,5, e raio + 16 da metrópole).
- **Um vão na fila, ou o cais longe do trilho:** o `aFilaEContinuaComOCaisNoTrilho` (o cais a 2 colunas do eixo da via de
  carga).
- **A rua de carga num degrau de um chunk para o outro:** os nós fixados fora da planta; o `asRuasLigamEAsAlturasFicamNaPlanta`
  pede a altura dos nós num greide novo ANTES da planta (o Greide guarda o chão cru, fora de H − 1 em 98 de 124 nós) e confere
  que, depois dela, a rua está em H − 1 (falha se o `fixarAltura` não sobrescreve o guardado).
- **A proporção errada:** o `aProporcaoDoDono` (a regra pura e os mundos).
- **Uma linha que passou a cortar o terminal** (a rota mudou): o `asReservasFicamLongeDasOutrasViasEAchamOTerminal`.
- **A pilha flutuando ou cortada:** o desenho pôs algo no lugar dela (o `osDesenhosDaFerroviaNaoTemPecaSoltaETemACaraDoQueEram`
  confere que o lugar fica livre); no jogo, a Construcao para no primeiro bloco que não cabe (o entulho do desabar ela troca).
- **Uma estação em cima de outro trilho:** o `nenhumLoteNumTrilho` do EstacoesTest.
- **A estação de testa fora do trilho** (o piso numa altura que o perfil não alcançou): o `aEstacaoDeTestaFicaNoTopoDoTrilho`,
  com o mundo das serras (`MundoDaFerrovia.morros`, ±40: 4 das 26 pontas de ramal longe da altura desejada).
- **Uma ruína ou um posto numa reserva:** o `osPostosEAsRuinasFicamLongeDasReservas` (nos mundos, nenhum lote chega perto; a
  fiação, o `CorredorDoTrilho.longe` com uma reserva de verdade e as duas plantas com uma fonte que reserva tudo).
- **O caminhão que não cabe na vaga, ou o carro dentro de uma pilha:** o `osCarrosDasDocasSaoCaminhoesEFicamForaDasPilhas` do
  ComposicoesTest (a fração de caminhões por tipo de lote) e o `osDesenhosDaFerroviaNaoTemPecaSoltaETemACaraDoQueEram`.
- **A plataforma da parada num degrau do trilho:** o perfil aceitou o trecho e outra restrição o mexeu; o
  `aParadaFicaNumaRetaCardinalComOTrilhoPlano` pega.
- **De novo terminais sem galpão** (a terraplenagem desligada, o limite baixo demais, o chão dos testes suave de novo, o recuo
  que não acha o começo): o `aMedidaDoTerminal` (no máximo 8% sem galpão, todos parados no desnível ou no pontilhão, e a fila em
  85% ou mais da cota) e o
  `oChaoDeRelevoEDoJogo` (a regra antiga no chão de relevo tem de deixar 45% ou mais sem galpão, como no jogo; com o chão ondulado
  de antes ela deixava 2 de 145). No jogo, os `fins_das_filas` do `/dd ferrovia carga`: "desnivel" é o morro de verdade.
- **Um lote no ar ou enterrado, a rua do terminal em ponte:** a coluna do lote ou da rua fora do núcleo (o núcleo menor que a
  fila, ou a rua J→K fora da frente); o `osLotesEAsRuasFicamNoNivel` confere toda coluna de lote e de rua do terminal no nível,
  menos a seção do trilho.
- **Um paredão de terra:** o talude passou de 45° (o alvo sem prender pela distância), a MISTURA ficou curta para o desnível, ou o
  talude deixou de morrer numa divisa; o `oTaludeNuncaPassaDe45GrausEOQueSobraNaBorda` (nenhum degrau de mais de 1 entre colunas
  da obra no talude de 45° onde o chão tinha até 1; na reta do nível ao chão, até 2 além do do chão; na borda da MISTURA, no
  máximo 1% com degrau; contra a divisa de chão cru, o miolo e o pátio cru, até 1 de degrau criado) e o
  `oChaoFinalEmVoltaDoTerminal` (o chão final com e sem a obra, na ordem do Estrada.place, com a ponte da rua e o pontilhão do
  pátio: em cada divisa, a cidade, o pátio, o trilho, o talude dele, a rua com e sem a rua da cidade, o degrau criado até 1 e em
  no máximo 0,5% dos pares; dentro da obra, até 2 e em 0,05%; e cada divisa com mais de 100 pares, para a conferência pegar algo).
  Fica o degrau das outras obras (o lado do pontilhão, o barranco de uma rua): o degrau de antes é impresso.
- **A frente onde não devia** (sem a rua da cidade, no pontilhão): o `aFrenteSoExisteComARuaDaCidade` (toda frente com a rua da
  cidade, numa planta da metrópole nova) e o `asRuasLigamEAsAlturasFicamNaPlanta` (sem a frente, nem J nem a rua J→K, e K 6 antes
  do primeiro lote).
- **A terraplenagem cavando debaixo do trilho, da rua ou da cidade:** o `oTaludeFicaForaDosTrilhosDasRuasDosPovoadosEDoPatio`
  (nenhuma coluna na seção de um trilho; no talude, nenhuma na faixa de uma rua de fora, no miolo de um povoado, no chão de um
  aeroporto nem no corpo do pátio; o limite do corte no talude de uma rua de fora).
- **Um degrau de um chunk para o outro:** o `aOrdemDosChunksNaoImporta` (uma instância nova, outra ordem, as mesmas colunas).

### O que conferir antes de mexer
- **A ordem dos níveis:** as linhas nunca leem o terminal nem as estações; o terminal lê o pátio PLANEJADO; as reservas dos
  terminais (`reservasDosTerminais`) não pedem a rota, as das estações pedem (`reservasPerto`). Um consumidor novo das reservas
  (o aeroporto) fica no nível 1,5 ou acima; o que a rota lê só pede as dos terminais.
- **As constantes do pátio** (`PRIMEIRA_AGULHA`, `ENTRE_AGULHAS`, `ESQUERDA_DEPOIS`) fazem o fim da reta da via de carga
  (`Terminais.esboco`) e a via de verdade (`Ferrovias.patio`): as duas contas andam juntas.
- **Os tipos novos do `Predio.Tipo`** ficam no fim do enum (o metrô e o aeroporto também acrescentam); os `switch` exaustivos
  (`Arquiteto.categoriaDoLoot`, `quantosGuardados`, `projetar`) param de compilar sem o caso.
- **As alturas dos nós** das ruas do terminal e das estações só se fixam dentro da planta; nunca entregar um Trecho dessas ruas
  sem passar pela planta.
- **Um canal novo** do M4A1b fica em 1150-1199 e entra na tabela `CANAIS` da classe.
- **A terraplenagem do terminal:** o nível do núcleo é H − 1, o mesmo das ruas do terminal (fixadas na planta) e da cama do
  pátio: mudar um pede mudar os outros. O `DESNIVEL_MAXIMO` (24) e a `MISTURA` (48) andam juntos (o talude de 45° cobre o desnível
  na largura da mistura). O ChaoDoTerminal fica antes das ruas e dos trilhos no Estrada.place (eles se assentam no chão dele), e as
  colunas das rodovias saem antes dele. A folga do `terminaisPerto` cobre a MISTURA e o fim do núcleo além da reserva. O que sai da
  seção do trilho ou da faixa de uma rua é escolha: lá a obra deles manda. **As regras de limiar das outras obras** andam com a
  terraplenagem: o teto perto do pátio lê o `ATERRO_MAXIMO` do trilho (a berma e a rampa só no chão a até 11 abaixo do nível, o
  `Trilhos.leito`), e a rua de fora e a borda do núcleo (`BORDA_DA_RUA`) leem o `Estrada.VAO_DA_PONTE` (a rampa só no chão a até 5
  abaixo do asfalto): mudar uma dessas regras pede mudar a conta. A planta do terminal lê o nó E da planta da metrópole: a planta
  da metrópole nunca pode ler a do terminal (seria um ciclo).
- **Os testes do terminal rodam no chão de relevo** (`MundoDaFerrovia.relevo`): ele foi calibrado pelo jogo (o desvio dos
  aeroportos e a regra antiga nos terminais). Trocar o chão pede conferir a calibração (o `oChaoDeRelevoEDoJogo`).

## Medido

### Na conta (FerroviasTest, 5 mundos de 98 × 98 km com os vulcões, 07/10/2026, rodada 2: um pátio por metrópole)
| o quê | medida (rodada 2) | rodada 1 (um pátio por linha) |
|---|---|---|
| metrópoles | 609; 30,7% com trem; **29,7% com pátio** (o pedido: ~3 a cada 10) | 29,6% com pátio |
| pátios | **1 por metrópole com pátio (0,30 por metrópole)** | 1,55 (0,46 por metrópole) |
| ligações sem linha | 3,5% (rota, pátio ou altura das pontas) | 3,5% |
| linhas | 157; 1,54 por metrópole com pátio (com 1 linha: 100 metrópoles; 2: 65; 3: 15; 4: 1) | 157 |
| a malha em pedaços | 54 pedaços com todas as ligações, 56 com as linhas que saíram (as metrópoles da área) | — |
| pontas de linha | 310: 130 saem por chave de lado, 180 retas (pela ponta do tronco ou pela garganta) | — |
| km por 100 km² | 2,83 de linha, 0,39 de pátio (com o tronco) e 0,72 de ramal (3,9 no total); desde o M4A1b, 0,50 de pátio com as vias de carga | 2,55, 0,55 e 0,72 (3,8) |
| vilas | 7.206; 2,3% com ramal, 2,1% "ao lado" | 2,4% e 1,8% |
| traçado | 10,5% do comprimento em corda; o maior afastamento da reta, 1.934 blocos | 9,3%; 1.891 |
| sinuosidade | linha: média 1,12, p95 1,26, a maior 1,49; ramal: média 1,13, p95 1,39 | linha 1,08 e 1,16 |
| vias lado a lado | nenhuma corre a 3-12 blocos de outra, paralela, por mais de 28 blocos (a trava do teste: 48) | — |
| perto da rodovia | 0,01% do trilho a menos de 30 de uma rodovia, fora dos cruzamentos | 0,00% |
| trilho contra trilho | 0 cruzamentos em 1.714 km de linha e ramal | 0 em 1.581 |
| pátio de outra metrópole | nenhuma linha nem ramal a menos de 11 do eixo de um trilho de pátio que não é o seu; o ponto mais perto, a 491 blocos | — |
| pátios na rede | os trilhos de pátio que o `trilhosPerto` entrega para cada metrópole são os do `patio(m)`, e só eles: 1 via principal e no máximo 1 tronco | — |
| custo | ~1,4 a 1,9 s por mundo de 98 × 98 km (a rede, sem o perfil) | ~1,5 s |

A linha fica mais sinuosa (1,08 → 1,12): com um pátio só, a ligação que fica do lado de trás do pátio dá a volta na
cidade. As linhas que não saem (medidas uma vez, com uma sonda fora do código, nos 5 mundos: 6 rotas e 1 trava de
sinuosidade) são ligações em que o pátio de uma ponta aponta para longe da outra metrópole (de 57° a 180°), e a curva
ou a volta na cidade não cabe no corredor de 2.000 blocos com os outros obstáculos (com o corredor de 4.000, 2 das 6
sairiam; sem obstáculo nenhum, todas).

### O perfil num chão de mentira (PerfilDoTrilhoTest, 07/10/2026)
- Num chão suave (ondas de ±12, ±8, ±4 e ±2; `osTiposNaMalhaDeTeste`), com o pátio único: 654 km de trilho, 0,21
  cruzamento por km, NIVEL 96%, POR_CIMA 3%, CORTADA 1%, sem POR_BAIXO; leito 99,7%, viaduto 0,3% (na rodada 1, 614 km
  e 0,17 por km: 99 NIVEL, 3 POR_CIMA e 5 CORTADA em 107). Desde a cota do trilho (07/10/2026): os 135 de NÍVEL (os 4 POR_CIMA
  e a CORTADA viraram NÍVEL); leito 99,7%, viaduto 0,3%.
- **Na chave** (`aLinhaFicaEmHNaChave`, o mesmo chão): das 84 pontas de linha da área (30 por chave de lado), nenhuma
  sai de H enquanto os dormentes dela tocam os do trilho do pátio (a menos de 2,5 do eixo dele). Antes da revisão de
  07/10/2026, com a linha presa em H só no ponto da ponta, 35 ficavam fora de H, até 4 px.
- Numa rodada só (07/10/2026, antes das travas do ramal), num chão acidentado de propósito (ondas de ±25 e ±12 em 200
  e 50 blocos, mais íngreme que o do jogo): NIVEL 56%, POR_CIMA 23%, CORTADA 22%; túnel 17,5% e viaduto 27,6% do
  comprimento. Mostra o risco de ficar sem o caixão (abaixo).
- ⚠ São chãos de mentira: os números que valem saem do `/dd ferrovia perfil` num mundo novo (a rodada 2), com o chão
  cru do gerador.

### A simulação da topologia (antes do Java)
A simulação do juiz, adaptada (fora do projeto, no scratchpad da sessão de 07/10/2026, `ferro_m4a1a/topo_trem.py`;
5 sais, 1.130 metrópoles), mediu a fração das metrópoles com linha antes das falhas de rota e de pátio:

| fração com trem | 12.288 | 16.384 | 20.480 | 24.576 |
|---|---|---|---|---|
| 0,30 | 27,1% | 31,0% | 31,6% | 31,9% |
| 0,35 | 32,7% | 36,6% | 37,3% | 37,3% |
| 0,40 | 38,3% | 41,4% | 41,8% | 41,8% |

A ligação de 16.384 é o joelho (de 12.288 para 16.384 a fração sobe 4 pontos; dali para 20.480, 0,6). No Java, com
0,34, saíram 33,3% com pátio; com 0,31, 29,6% (29,7% com o pátio único da rodada 2).

### Na conta (07/10/2026: CamadasTest 3, FormasDoTrilhoTest 6, GeometriaDoTrilhoTest 11, PreviaDoTrilhoTest 1)
(Antes da via contínua; os números de agora estão em "A via contínua", "Medido".)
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

### Na conta (SinalizacaoDaPassagemTest, PoseDaCancelaTest e EtiquetasDaCancelaTest, 25 testes, 07/10/2026)
3.000 cruzamentos sintéticos (uma rodovia reta e um trilho reto, de 25 a 90 graus, em todos os rumos, num chão
ondulado de ±9 blocos), depois das correções da revisão (o pivô atrás do mastro, o toco e o chão debaixo da lança, as
abas do mastro deitado):
- **toda mão achou lugar** (6.000 de 6.000); o maior recuo antes do cruzamento foi de 35,9 blocos (33,6 antes de
  conferir o chão debaixo da lança);
- **as cenas:** fechada 29,4%, aberta 21,5%, abandonada 32,8%, arrasada 9,4%, sem cancela 6,8%;
- **as lanças** (6.000 mãos): abaixada 1.931, levantada 1.550, quebrada 699, no chão 492, sem lança 1.328. A lança
  abaixada saiu com 3,18 a 4,22 blocos. A lança no chão que as cenas pedem (pela chance, ~680) coube em ~72%; no
  resto, o chão debaixo não era plano (o degrau do morro) e ela virou "sem lança";
- **os mastros:** inteiro 4.652, sem o topo 503, derrubado 234, ausente 611 (com as abas conferidas, o mastro caído
  que as cenas pedem, ~1.100, coube em 737; antes, sem conferir as abas, 957 cabiam, alguns com a aba enterrada; o
  resto vira "ausente"); de pé, o sinal apagado 54%,
  quebrado 31%, falta uma 15%; a cruz inteira 45%, desbotada 36%, meia 19%, torta 19,5%; dois postes 41,8%;
- **a lança presa e o mastro:** nenhuma das 3.522 lanças presas em mastros inteiros (1.315 levantadas) atravessa o
  sinal, a cruz ou o cano, no giro que o plano deu a eles (antes, com o pivô na frente: 1.014 levantadas);
- **acima do asfalto:** a face de baixo da lança abaixada e do toco fica acima do chão mais alto de cada coluna
  debaixo dela em todos os 789.921 pontos (a menor folga, 0,001: o toco encostado); antes, 142 dos 699 tocos e 79
  lanças abaixadas (no degrau do greide) entravam no asfalto;
- **as peças deitadas:** 1.011 pedaços de lança e 737 mastros deitados, o corpo no chão plano e as abas (50.862
  pontos) nunca fora da faixa nem em chão mais alto;
- **as placas de aviso:** 41,8% das mãos (a chance é 45%; o resto não achou lugar); forçadas nas duas mãos, 184 de 200;
- **as reservas** cobriram todos os 30.510 pontos das peças (o pé, a raiz e a ponta da lança, os pedaços e os mastros
  deitados) e todas as placas;
- **a convenção:** a ponta da lança aponta para o rumo da ficha em todos os rumos e erguidas testados (também pendendo);
  a frente da caixa é o frenteDaCaixa e o pivô fica do outro lado, em todos os rumos; o mastro deitado fica com a
  frente para cima em todos os 16 rumos; o fim do último gomo desenhado é a ponta da conta;
- **a ordem dos chunks:** o mesmo cruzamento, com o Trecho recriado (arrays novos), o greide e o povoados novos, dá o
  mesmo plano (300 cruzamentos);
- **o custo:** os 3.000 planos, com o greide de mentira, em ~0,7 s (~0,25 ms cada); no jogo, cada mão mede o chão cru
  uma ou duas vezes (a ponte), ~2 ms cada (as correções não mediram o chão cru de novo: o talude fica de fora).

### No jogo
Ainda não: as fotos (a vitrine e as passagens de verdade) vêm na rodada 3, pelo integrador.

### A construção no chunk (rodada 2, na conta, 07/10/2026)
FormaDoDonoTest 3, PlanoDaFerroviaTest 4, ObrasDoTrilhoTest 7, FerroviaNoMundoTest 4 (mod Ruínas) e NoTrilhoTest 1 (mod
dos carros). Os chãos são de mentira: os números que valem saem do `/dd ferrovia contar` no mundo novo, na rodada 3.
- **A junção:** as 64 viradas, nos dois sentidos (128), dão a dobra com os braços para de onde se vem e para onde se vai;
  em toda reta e corda das 32 direções, o eixo passa no desvio que a forma desenha.
- **A regra do maior T:** nenhuma coluna da coroa ou do ombro abaixo de um dono que encosta nela (o dormente voando), na
  reta (2.160 colunas, nenhum empate), na diagonal (2.228, 1.272 com dois donos encostando) e na curva (4.678, 2.358).
- **A rodovia:** o trilho só mexe na faixa dela na zona da passagem: no NÍVEL, só os donos (8 na pista a 90°, 13 a 45°,
  18 a 30°); no POR_CIMA, o tabuleiro sem pilar (56 colunas); no POR_BAIXO, a coroa e o ombro limpando até debaixo do
  tabuleiro (50), também em viaduto sobre a ravina das duas (o fosso de 120 × 24 no fundo 44: 50 colunas, sem buraco,
  sem pilar; antes da revisão de 07/10/2026 essas 50 não saíam); na CORTADA, nada (e o dono a até 4 da zona só com o
  lastro). A sinalização só sai no NÍVEL. O maior
  degrau entre donos vizinhos ao longo da rampa é de 8 px: é a laje da própria pista contra o acostamento de bloco inteiro
  (desde a cota do trilho, 0 px: a pista fica sem laje na cota).
- **O estrago** (400 linhas de 6 km): 25,5% das células de 120 com pedaço arrancado (59,7% com os dormentes, 29,7% com
  trilhos soltos), 24,8% das células de 64 cobertas (antes do bioma), 59,8% das linhas de madeira; nada nas pontas nem
  nas zonas de NÍVEL (60 passagens).
- **As pontes** (um vale de 80 blocos, 300 linhas): 112 de 300 de treliça (37%; a chance é 40%); 154 de 829 vãos caídos
  (19%); sobre a rodovia e debaixo da ponte dela (60 pontes no fosso), nenhuma treliça nem vão caído; o vão caído nunca
  deixa tabuleiro nem trilho dentro dele, e a borda partida só no pilar ao lado dele. **Os túneis** (200, 163 km): 18%
  das bocas entulhadas, 0,21 desabamento a cada 200 blocos; com o morro na ponta da linha (300 túneis começando a menos
  de 80 dela), nenhuma boca entulhada nem desabamento nos 80 blocos da ponta (29 desabamentos na primeira célula, todos
  depois deles; antes da revisão, caíam também dentro). **A boca entulhada** fecha até o teto: 635 colunas da coroa e
  do ombro em 40 bocas, 76 delas do ombro com o bloco do topo um abaixo (T mod 16 < 4), onde antes sobravam 2 blocos de
  ar.
- **A ordem dos chunks:** 300 chunks (2 linhas, as vias dos pátios e os ramais de um mundo de 40 × 40 km, sal 11)
  embaralhados numa instância nova dão o mesmo plano: 76.609 colunas iguais, os mesmos soltos e as mesmas sinalizações.
- **Os vizinhos** (o mesmo mundo): 12 cruzamentos; 8 de 630 postes pulados (o trilho e a cancela) e nenhum a menos de 6
  do eixo; 21 placas da rodovia, nenhuma a menos de 16 das passagens; 8 postos nas rodovias perto dos trilhos (11 sem o
  corredor) e 6 prédios de 4 ruínas, nenhum no corredor.
- **Os carros** (400 rodovias cruzando uma linha, de 25 a 90°, no chão com a laje): 42 carros na via, 35 ficaram (de rodas
  no asfalto, com a célula do meio acima do trilho embutido) e 7 saíram (virados, enterrados, de barranco ou baixos
  demais).
- **O custo da primeira visita** (um mundo novo, 12 × 12 chunks): em volta da porta do pátio, 81 medidas do chão cru
  (~0,2 s no jogo, a ~2 ms cada) e 129 ms de conta; em volta da garganta, onde a linha chega (o perfil dela e o greide das
  rodovias que ela cruza), 761 medidas (~1,5 s no jogo) e 169 ms. Fora isso, a planta da metrópole (5,4 s, a do M3c3), que
  não depende da ferrovia.

## O que esta rodada decidiu e difere do estudo (proposta do agente; a trava de coerência)

- **POR_BAIXO só sob a ponte que já existe**, como pedia a tarefa: o caixão debaixo da rodovia (a cancela, seção 2)
  não entrou. Sem ele, o que não é NIVEL nem POR_CIMA vira CORTADA (5% no chão suave, 22% no acidentado; a cancela
  mediu 0,4% com o caixão). Medir no chão de verdade antes de decidir.
- **A ponte da rodovia** é a conta da `Estrada.construir`: ⌊asfalto⌋ − chão cru − 1 > 4. A cancela.md (seção 2) dava
  a conta sem o ⌊ ⌋ (asfalto − chão − 1 > 4): com o asfalto em 70,6 sobre o chão 65, o perfil via ponte (4,6) onde a
  Estrada faz aterro (70 − 65 − 1 = 4), recusava o NIVEL e podia pôr o POR_BAIXO numa vala debaixo do aterro maciço
  (corrigido na revisão de 07/10/2026; o `aPonteEAMesmaDaEstrada` confere).
- **A função da altura** (plano §3.2, `Trilhos.topoDoTrilho`) mora no `PerfilDoTrilho`:
  `PerfilDoTrilho.topoDoTrilho(Trilho, s)`, e `PerfilDoTrilho.topo(altura)` como a regra dos px. O `Trilhos` da
  rodada 2 vai ter blocos no registro, e o teste que tocasse nele morreria sem o Minecraft. A rodada 2 e o M4A1b só
  chamam esta (ou repassam para ela), sem refazer a conta. **Na integração:** corrigir o §3.2 do plano-m4a1a.md
  para esse nome, para que os agentes que seguem o plano não criem um segundo `Trilhos.topoDoTrilho`.
- **H** é a mediana do chão cru mais 1 (o topo do lastro no topo do chão), e não a mediana crua.
- **O ramal** começa em raio + 700 (e não raio + 400, o juiz): entre os dois a vila não fica "ao lado" nem ganha
  ramal. O ramal que cruzaria outro de semente menor não existe (o juiz o deixava CORTADA). A porta da vila desliza
  até 32 de lado.
- **As travas de sinuosidade** (1,5 na linha, 2 no ramal) são novas: no mapa de teste, duas metrópoles a 1,1 km uma da
  outra davam uma linha em "S" com 2,5 vezes a reta, e um ramal dava uma volta inteira.
- O `Patio` tem, além dos 5 campos do plano, a metrópole, o rumo e o tronco.
- **Um pátio por metrópole (rodada 2, 07/10/2026).** O dono: "A linha deve terminar em um pátio fora da cidade. Não é
  preciso que entre mais nas cidades; mantenha cerca de 3 pátios a cada 10 metrópoles." Na rodada 1 eram 4,6 pátios a
  cada 10 metrópoles (um por linha, em cada ponta); agora são 3,0, e 29,7% das metrópoles têm pátio: as duas leituras
  do pedido batem. A `FRACAO_COM_TREM` ficou em 0,31.
- **O tronco e as chaves** são proposta do agente. A tarefa sugeria as linhas dividindo a primeira perna reta e se
  separando depois, com a prioridade das colunas resolvendo a coluna dividida. Não foi assim por dois motivos: (1) duas
  linhas no mesmo trilho teriam dois perfis nas mesmas colunas, e na separação a altura de uma não bateria com a da
  outra (o perfil de cada linha é calculado sozinho, preso só nas pontas); (2) com o A* ancorado na ponta de onde a
  linha sai, a que chega viraria em qualquer ponto do eixo, e duas linhas do mesmo lado correriam paralelas a 10 ou 20
  blocos (e, virando no mesmo vértice com raios diferentes, se separariam e se juntariam de novo). Com o tronco, a
  linha nunca divide trilho, a altura na chave é sempre H, e as do mesmo lado ficam a 90 blocos.
- **Na chave, quem perde as colunas é o tronco** (LINHA > PATIO), e não a linha que sai, como manda a regra da agulha:
  a forma é a mesma (a dobra inteira de um lado, a via que segue começando 2 ou 3 colunas depois, do outro), e a ordem
  da prioridade (`Desenho.PRIORIDADE`) não mudou.
- O caminho obrigado das chaves (a curva e os 2 nós da grade, ou a reta final de quem chega) entra na escolha do rumo:
  sem ele, 10,4% das ligações ficavam sem linha.
- ⛑ 07/10/2026, a revisão do pátio único: (1) a linha estava presa em H só no ponto da ponta e já subia ou descia a 1
  em 40 em cima do tronco, com um degrau de 2 ou 4 px na junção (35 de 84 pontas no chão suave). Agora fica plana nos 16
  blocos de cada ponta (`PONTA_PLANA`, o mesmo motivo do `SEGUE_A_MAE` do ramal), e a trava da altura das pontas desconta
  os dois trechos planos. (2) A busca dos nós de cada rota não tinha crescido com o tronco: um tronco de outra metrópole
  podia ficar a até 47 blocos fora dela na linha (747 no ramal) e escapar do obstáculo e da trava. Agora cobre o desvio
  mais o `ALCANCE_DO_PATIO`. Nada mudou na malha medida (as mesmas 157 linhas e os mesmos números). (3) Os testes do
  pátio único contam os pátios na saída da rede (o `trilhosPerto`), e não no `patios(m)`, que nunca dá mais de um.

**Da via contínua (o ajuste do dono de 07/10/2026; tudo proposta do agente):**
- **O greide** é o fio esticado num corredor de ±2 blocos em volta do de antes, com as curvas verticais; o "corredor" e o raio são
  propostas (a lombada mais curta solta passa de 160 blocos na linha). A tarefa falava em "1 em 30 na linha": o código tem 1 em 40
  na linha e 1 em 30 no ramal (`Ferrovias.SUBIDA_LINHA` e `SUBIDA_RAMAL`), e continuou assim (a trava de coerência: o dono decide
  se muda).
- **A borda em px inteiros** (e não 2 px): a rampa de 1 em 40 sobe 0,4 px por bloco, e com 2 px cada bloco plano tinha um bloco
  de 7° a cada 5; com 1 px, 3,6° a cada 2 ou 3. Custa os estados (1.280 e 6.912).
- **A laje do lastro** na largura da coroa: sem ela, os dormentes ficariam voando ou enterrados nas vizinhas de camadas (de 2 em 2
  px). As vizinhas ficam 1 ou 2 px abaixo da laje (nunca no plano).
- **O dono nunca no nível 0 ou 1:** o bloco fica na linha ⌊(S − 2)/16⌋, e o nível vai de 2 a 17 px (o modelo passa até 6 px para o
  bloco de cima, onde só há ar).
- **A passagem de nível:** o trilho de lastro chega com o topo do trilho no do trilho embutido (antes, o lastro chegava no topo
  do acostamento e o trilho ficava 2,9 px acima da pista); a rampa é pela estação (antes, pela coluna) e mais longa quando a
  diferença é grande.
- **O metrô** usa o mesmo fio, com as pontas planas de 2 em 2 px (o para-choque) e a parábola na saída das estações quando o tubo
  deixa ([[11-o-metro]]).
- **Os truques inclinam** (o Mecanismo ganhou a inclinação): o truque rígido, apoiado nos dois eixos, deixava uma roda até 1,3 px
  dentro do trilho na ponta da estação do metrô (a rampa de 1 em 8 muda de uma vez ali, presa pela estação plana).

**Da cota do trilho (o mesmo ajuste, 07/10/2026; tudo proposta do agente):**
- **Quem manda é o trilho:** a cancela.md e a rodada 2 prendiam o trilho no asfalto da rodovia, que não mudava ("o perfil nunca
  escreve no greide da rodovia"). Agora o perfil do trilho escreve, num lugar só, a cota de cada passagem de nível, e o greide final
  da rodovia a lê. Os números (o ajuste de 3 blocos, o cone de 1 em 4, o alcance de 48, o trecho plano) são propostas.
- **O trecho plano no trilho:** a pista é plana de lado a lado (sem superelevação), e na passagem a 90° o trilho só fica sem degrau
  na pista se for plano ali. O plano custa duas dobras secas de até 1 em 40 nas pontas dele (a curva vertical não entra no pino),
  nenhuma virada.
- **A cota inteira, sem laje:** o trilho embutido fica no bloco do asfalto; com a cota de meio bloco, metade da pista ficaria na laje
  e a outra no bloco inteiro do acostamento (o degrau de 8 px de antes).
- **A regra do NÍVEL trocou a rampa ≤ 1 bloco** (o trilho seguindo o asfalto na pista) pela rodovia que alcança a cota: a rodovia
  achata a pista na passagem. Os mesmos −10 ≤ Δ ≤ 8 do trilho, agora contra a faixa de cotas. 5 dos 135 cruzamentos de teste mudaram
  de tipo, todos para NÍVEL.
- **⚠ O custo (a trava de coerência: o plano §3.11):** as reservas da passagem continuam só geometria, mas a altura de uma rodovia
  com passagem de nível agora pede o perfil dos trilhos que a cruzam (o chão deles e o greide base das rodovias que eles cruzam). A
  Frota, os postes e as placas pedem a altura da rodovia: o plano §3.11 dizia "sem chamar o perfil do trilho pela Frota nem pelos
  postes". É o que o pedido exige (a rodovia não sabe a altura da passagem sem o trilho); o custo medido está acima. Para o dono e
  o integrador julgarem no jogo.

**Da revisão da cota do trilho (08/10/2026; tudo proposta do agente):**
- **A rodovia fica fixa debaixo do viaduto e em cima do trilho que passa por baixo** (o trecho fixo), e não o contrário: o vão
  medido tem de ser o construído. A outra saída da revisão (dimensionar o vão pelo pior caso de uma rampa perto) subiria todo
  viaduto perto de uma passagem e não salvaria a ponte em cima do POR_BAIXO.
- **Entre dois trilhos, manda o de mais prioridade** (a mesma ordem da CORTADA entre trilhos): o de menos lê o perfil do de mais
  (a vista), nunca o contrário, e por isso não há ciclo. Ler o de menos daria a recursão.
- **A conta do cone ficou de perto:** duas cotas só se comparam se as regiões delas se encostam. Assim a vista, que só tem os
  trilhos perto, dá a mesma rodovia que o greide final.
- **O POR_CIMA e o POR_BAIXO medem o greide exato debaixo da seção** (nas pontas e onde a linha dobra), e não de 2 em 2 blocos: a
  rampa da cota dobra de bloco em bloco.
- **O corredor do fio contém a altura do trecho plano a até 2·FOLGA_DO_GREIDE/subida dele:** perto da passagem o trilho pode cortar
  ou aterrar até ~4 blocos (em vez de 2) para seguir reto, em vez de subir uma fração de bloco e voltar.

**Da rodada 2 (a construção no chunk, 07/10/2026):**
- **Os canais do estrago e das obras** são 1020 a 1052 (com os sais próprios das obras e do estrago) e 1060 a 1064 (os
  ruídos de coluna), e não os 921 a 945 do estudo (trilho.md 10): a faixa da ferrovia é 1000-1099 (plano §3.1).
- **O pontilhão** é decidido no Trilhos, pelo chão de verdade (a cratera e a ravina que o perfil não vê), coluna a
  coluna. O vale mais estreito que duas estações do perfil (64 blocos) não vira viaduto: vira o pontilhão.
- **O para-choque** fica no último dono da via (a ponta B), e não no passo seguinte: assim nenhum bloco sai da linha dos
  donos.
- **As reservas da cancela** valem para todo cruzamento de θ ≥ 25°, de NÍVEL ou não (só geometria, plano §3.11): o
  POR_CIMA perde à toa um poste ou um carro perto dele.
- **A rampa do NÍVEL** é a diferença até o topo do ACOSTAMENTO (o bloco inteiro: a Estrada não põe laje nele), somada ao
  perfil e sumindo nos 8 blocos do talude da rodovia; dentro da faixa, o dono embutido segue o bloco de cada coluna (desde a
  cota do trilho, 07/10/2026, a diferença é zero: a rodovia fica plana na cota).
- **Na areia que cobre a pista**, o dono da passagem não é posto (o trilho enterrado); no buraco, na borda esfarelada e
  no acostamento (no deserto, o chão dele é a mesma areia: o plano diz qual coluna é acostamento), o piso é o asfalto do
  bioma.
- **No viaduto, o lastro só na coroa;** no ombro, o tabuleiro nu. A treliça conta a Warren na coordenada do mundo (a
  SOBE sobe para +x e +z, a convenção do bloco), e não na estação da linha.
- **A cobertura** sorteia a célula na conta e multiplica pela chance do bioma no Trilhos (o bioma é do mundo).
- **A CORTADA** deixa só o lastro até 4 blocos além da zona e só os dormentes até 8 (cancela.md 5), e não mexe no talude
  da rodovia.
- **O carro na passagem de nível** fica se for de rodas no asfalto e a célula do meio dele ficar acima do bloco do trilho
  embutido (o da laje, onde a pista tem meio bloco); o Estacionar ainda se recusa a pôr a célula do meio num bloco da
  via (a trava; o NoTrilho já tirou esse carro).
- **Debaixo da ponte da rodovia** (a revisão de 07/10/2026): o túnel do perfil que passa ali se abre e vira o leito (o
  tabuleiro da rodovia é o teto); a ponte do trilho que toca a zona POR_BAIXO fica de concreto e inteira (sem treliça e
  sem vão caído); no fosso fundo, o leito vira o pontilhão sem pilar. A cancela.md e o estudo não tratavam o POR_BAIXO
  fora do leito.

## Onde quebra, e como se percebe

- **⛑ Resolvido (08/10/2026, a beira da via; a nota era "⚠ Pendente", das fotos finais do teste_m4n,
  `docs/design/fotos/ajustes-m4a2/tr_*.png`):** o trilho, o dormente e o lastro do dono emendavam sem degrau, e o trecho só com o
  lastro também; mas nas beiradas do lastro (as colunas do ombro e da berma, fora do dono) ainda apareciam pequenas marcas
  escuras, a intervalos, na rampa (`tr_so_lastro.png`, `tr_rampa.png`). A suspeita era: as colunas de fora do dono nas camadas de
  2 px, ou uma fresta na borda da laje. Conferido com a foto ampliada e o plano: as camadas (o degrau de 2 px de coluna a coluna,
  a face de lado escura); a borda da laje, sem fresta (ela passa 0,5 px por cima do ombro, com a face de lado da vizinha atrás).
  O conserto e as medidas: "A beira da via". **Visto no jogo em 08/10/2026** (mundo teste_m4o, roteiro `beira-da-via.txt`; as
  fotos em `docs/design/fotos/ajustes-m4a2/beira/`): o ombro e a berma lisos na rampa, no trecho só com o lastro e no metrô.
- **Uma marca escura atravessando a beira na rampa de novo** (o ombro, a berma, a coroa de fora da laje): o `naMalhaABeiraNaoTemDegrau`
  e o `naRetaNaDiagonalENaCurvaEmRampa` do BeiraDaViaTest (0 px em todo canto dividido) e o `aBeiraDoMetroNaoTemDegrau`. Se só
  perto de uma agulha: o canto aparado (a beira descendo até a outra laje mais que o estado guarda: a `QUEDA` e o `SUAVE`).
- **A beira por cima da laje de outro trilho** (a agulha, a saída do pátio): a `OUTRA_VIA` (o raio em que o outro trilho baixa o
  canto) ou a `QUEDA` (o quanto baixa); o BeiraDaViaTest mede a folga debaixo de toda laje.
- **Um bloco cheio de lastro em cima da laje, na ponte** (perto da divisa da linha, encostado no trilho), ou **um furo no
  tabuleiro visto de baixo:** o `Trilhos.naPilha` não pôs o topo no bloco do plano, ou o tabuleiro não desceu debaixo dele
  (`Coluna.tabuleiroNaPonte`); o `naMalhaABeiraNaoTemDegrau` confere as 1.748 vizinhas da coroa na ponte.
- **O trilho solto num buraco da berma** (um bloco abaixo dela): o `Trilhos.deitaNoInclinado` (só abaixo de 16 px); o mesmo teste
  mede o pé de cada solto.
- **O lastro inclinado roxo e preto, ou com a cor das camadas de antes:** o `ModelosDosTrilhos` não registrou o modelo dele
  (o BlockStateResolver do `LASTRO_INCLINADO` e do `CASCALHO_INCLINADO`), ou a textura do bloco base mudou de nome.
- **Uma linha que some ao mudar uma constante:** a rede, o pátio e a rota dependem uns dos outros só para frente
  (rede, portas, linha, ramal). Mudar a `LIGACAO_MAXIMA` muda a `BUSCA` sozinha; o `aBuscaCobreALigacaoMaisLonga`
  confere a conta.
- **Duas instâncias que discordam** (a ordem dos chunks): o `aOrdemDasRegioesNaoImporta` pede 300 regiões em ordem
  embaralhada em instâncias novas; o `oRetanguloGrandeEAsRegioesDaoOMesmo` compara os dois caminhos do
  `trilhosPerto(...)`.
- **Um degrau no trilho:** o `PerfilDoTrilhoTest` confere a subida estação a estação e bloco a bloco, e o pino do
  NIVEL até 1e-9.
- **Uma ponte que o perfil vê e a Estrada não constrói** (o POR_BAIXO numa vala debaixo de um aterro): o
  `aPonteEAMesmaDaEstrada` põe o asfalto em x,75 a 5,75 do chão cru, onde só a conta com a fração via ponte.
- **A conta das colunas fora do chunk:** o `osChunksRecortadosDaoODaLinhaInteira` compara a linha inteira com os
  chunks de 16 mais 2 de folga.
- **Dois pátios numa metrópole, ou uma linha que não sai do pátio da ponta:** o `osPatiosFicamForaDaCidade...` (os
  trilhos de pátio que a rede entrega para m são os do `patio(m)`, e só eles; o tronco na garganta, no rumo, plano em
  H), o `aDensidadeDaMalha` (no máximo uma via principal e um tronco por metrópole na saída da rede, e tantos pátios
  quanto metrópoles com pátio) e o `cadaLinhaSaiDoTroncoDoPatioDaPonta` (cada ponta de linha em cima do tronco, e o
  tronco sem toco depois da última chave).
- **Um degrau na junção da linha com o tronco:** o `aLinhaFicaEmHNaChave` (PerfilDoTrilhoTest), no máximo 2 px de H
  enquanto os dormentes se tocam.
- **Uma linha ou um ramal em cima do pátio de outra metrópole** (sem passagem nenhuma: o perfil ignora o PATIO): o
  `nenhumaViaPassaEmCimaDeOutroPatio`. Se aparecer, a busca dos nós deixou de cobrir o `ALCANCE_DO_PATIO`.
- **A chave sem a dobra, ou o tronco sem voltar depois da agulha:** o `aChaveDeLadoEUmaAgulha`.
- **Duas vias correndo lado a lado a 3-12 blocos** (leria como erro): o `duasViasNuncaCorremColadas` (no máximo 48
  blocos seguidos, perto das chaves).
- **Muitas ligações sem linha de repente** (o `aDensidadeDaMalha` reprova acima de 6%): o caminho obrigado das chaves
  (`livre`) deixou de ser conferido na escolha do rumo, ou uma constante das chaves mudou.

- **O bloco do trilho aparece roxo e preto:** o nome do modelo não bate com o que o ModelResolver lê (o
  `ModelosDoTrilho.ler(...)`), ou a textura não existe. O GeometriaDoTrilhoTest confere que todo nome volta à chave.
- **O trilho de um trecho já gerado mudou de desenho:** alguém mudou a ordem das formas (o FormasDoTrilhoTest reprova).
- **Os trilhos não emendam, ou ficam espelhados na diagonal:** o sinal do giro (`anguloDoJogo`) ou a regra do desvio; o
  teste pega pelos cantos e pelas pontas.
- **O desenho que passa para a vizinha some de um ângulo:** o jogo corta o que fica fora da seção de 16 × 16 × 16 do
  dono quando a seção dele sai da tela. É raro (o desenho passa no máximo 1,31 bloco).
- **Com o Sodium** (o pack ainda não tem): não verificado. Ele desenha o modelo de bloco comum, mas conferir o desenho
  fora do bloco quando ele entrar ([[../modpack/00-catalogo]]), e a luz das faces de lado da via (a regra da face rente dele:
  "A luz da via").
- **Um dormente dobrado ou um vão na curva:** a regra do vértice (`VAO_NO_VERTICE`); o teste do passo dos dormentes pega.
- **Metade das dobras sai espelhada (os braços para o lado errado):** o lado da dobra foi mandado como a direita ou a
  esquerda de quem anda; tem de sair de `FormasDoTrilho.ladoDaDobra(...)`.
- **Uma piscada (briga de faces) atrás do para-choque:** a ponta do trilho no mesmo plano da face de trás do poste; o
  trilho acaba no meio do poste, e o GeometriaDoTrilhoTest confere.

- **A lança não aparece, mas o pé sim:** o renderizador não está registrado, ou a ficha não chegou ao cliente (o pacote
  de atualização do BE). Posta com a mão, a lança aparece abaixada à direita de quem pôs.
- **A lança aponta para o lado errado (ou espelhada):** alguém mexeu na convenção fora da PoseDaCancela. O
  PoseDaCancelaTest pega pela ponta, em rumos quebrados.
- **A lança levantada atravessa a luz do sinal:** o pivô voltou para a frente do mastro (o lado do sinal), ou o sinal
  deixou de olhar para a frente da caixa. O SinalizacaoDaPassagemTest pega no giro planejado; a vitrine mostra (os
  sinais dela olham para a frente da caixa de cada lança).
- **A cruz ou o sinal olham para o lado errado num giro quebrado:** o sinal do giro do elemento no
  `lab/gera_cancela.py` (a conferência do fim reprova).
- **A cancela pisca ou some atrás da câmera de perto:** a guarda do quadro não foi iniciada, ou a caixa do desenho
  (o alcance da ficha) ficou menor que o desenho.
- **Peça deitada flutuando ou enterrada:** o chão mudou depois da geração (o jogador cavou) ou a regra da pista da
  Estrada mudou e o topo da conta (SinalizacaoDaPassagem) ficou para trás: os dois têm de andar juntos.
- **O mastro saiu cortado:** o escritor parou num bloco que não cabe (o pé numa mureta, numa árvore): é de propósito,
  nada fica voando.

- **Um degrau no trilho na divisa de dois chunks:** a altura saiu de algo que depende do chunk (um dono fora da margem
  de 3, uma leitura do mundo fora da coluna). O `aOrdemDosChunksNaoMudaNada` e o `nenhumDormenteVoaNaRetaNaDiagonalENaCurva`
  pegam pela conta; no jogo, a foto da reta (`/dd ferrovia ir reta`).
- **O trilho apagou a pista da rodovia, ou o talude dela:** uma regra da faixa da rodovia no PlanoDaFerrovia; o
  `aPassagemSoMexeNaPistaDentroDaZona` pega.
- **O trilho embutido some na pista:** a areia da cobertura da rodovia (de propósito) ou o piso lido não é asfalto nem a
  laje dele (o PisoDaPassagem.de devolve null e entra o do bioma).
- **Um carro em cima do trilho fora da passagem, ou apagando o trilho embutido:** o NoTrilho não viu o trilho (ele só
  olha os da PassagensDaRodovia, a até 16 da rodovia) ou a célula do meio desceu (a Pegada); o NoTrilhoTest pega.
- **Um poste de luz em cima da via ou da cancela:** a Estrada.postes não pergunta à PassagensDaRodovia; o
  `nenhumPosteNoTrilhoNemNaCancela` confere a conta.
- **Um posto ou uma ruína no trilho:** a planta foi feita sem a fonte de trilhos (o `de(...)` sem o último argumento);
  o `nenhumLoteNoCorredorDoTrilho` pega.
- **O túnel aberto até o céu:** alguém trocou o `limparEntre` por `limparAcima` no túnel ou debaixo da ponte.
- **O viaduto sem pilar (a laje flutuando sobre o vale, só o capitel pendurado):** o chão do pilar foi lido DEPOIS de
  pôr o tabuleiro na coluna. Na geração, o heightmap WORLD_SURFACE anda a cada bloco posto (o ProtoChunk em CARVERS
  atualiza os POST_FEATURES), e o `Estrada.chao` acha o próprio tabuleiro. O `Trilhos.chaoDosApoios` lê antes; toda
  leitura nova do chão no `Trilhos` vai antes do primeiro bloco da coluna. Nenhum teste pega (é o mundo): a foto do
  `/dd ferrovia ir viaduto` e a do vão caído.
- **Um buraco na via debaixo da ponte da rodovia:** a regra do POR_BAIXO no PlanoDaFerrovia deixou uma obra de fora (o
  viaduto, o túnel); o cenário "por baixo, em viaduto" do `aPassagemSoMexeNaPistaDentroDaZona` confere coluna a coluna.
- **A boca entulhada com fresta em cima** (o jogador passa pelo ombro): o monte do plano não foi contado do bloco do topo
  de cada faixa até o teto dela (`PlanoDaFerrovia.tetoDoTunel`); o `aBocaEntulhadaFechaAteOTeto` pega.
- **A treliça com as diagonais desencontradas:** a Warren contada na estação (que anda ao contrário numa perna para −x)
  em vez da coordenada do mundo.
- **A primeira visita perto da linha demora:** o perfil da linha e o greide de cada rodovia que ela cruza (o
  `aPrimeiraVisitaPertoDeUmPatio` mede as medidas do chão); as PassagensDaRodovia não pedem o perfil.

- **Um degrau no trilho de um bloco ao outro** (a via contínua): alguém calculou a altura de um dono sem as bordas do passo (o
  `ObrasDoTrilho.bordasDoDono`), ou mudou o `Desenho.passo` sem mudar o desenho dos donos. O `aViaDaMalhaNaoTemDegrau` (a malha) e
  o `aViaContinuaNaoTemDegrauDeDonoADono` (os trechos de prova) pegam pelo modelo.
- **O trilho sobe ao contrário numa curva** (a rampa com o sinal trocado): a orientação da forma (`ObrasDoTrilho.paraFrente`: a
  entrada é a ponta −u) contra o rumo da perna; os dois testes acima pegam.
- **"rampa maior que o bloco"** (o `aViaDaMalhaNaoTemDegrau`): a subida por passo passou do que o estado guarda (2 px na reta, 1 na
  curva): a rampa da passagem de nível ficou curta demais (`RAMPA_DO_NIVEL`) ou a subida máxima mudou. O PlanoDaFerrovia corta a
  rampa e sobra um degrau.
- **A laje pisca com a vizinha de camadas:** a vizinha ficou no plano da laje (a regra `topoDaVizinha` mudou) ou a laje ficou
  rente à coluna (a `MEIA_LAJE`); o `nenhumDormenteVoaNaRetaNaDiagonalENaCurva` confere "1 ou 2 px abaixo".
- **A laje pisca na agulha:** duas formas no mesmo plano (a `ABAIXO_DA_LAJE_NA_CURVA` mudou).
- **O trilho some ou fica roxo e preto:** a `ViaContinua` não achou a textura (os quatro nomes do `bake`) ou o FaceBakery recebeu a
  face sem UV. É só no cliente: nenhum teste roda o cliente; a foto da vitrine mostra.
- **Uma face da via preta ou muito escura** (o lado da laje, o lado de um dormente, o fio ao lado do trilho), quase sempre na divisa
  (o nível 17): a face voltou a ser paralela, e o jogo a acende pelo vizinho opaco ("A luz da via"). Ou o `assar` deixou de chamar
  o `inclinarParaALuz`, ou uma peça nova entrou por outro caminho (o do JSON não inclina). O LuzDaViaTest pega pela conta; no jogo,
  a foto do `/dd ferrovia ir divisa`. Se a face preta mostra a textura com o brilho da foto aumentado, é luz; se mostra o céu ou o
  que está atrás, é um buraco (uma face escondida pelo vizinho: a face de corte; a `ViaAssada.getQuads` passou a devolver quads
  num lado, e o `oClienteNaoEscondeFaceDaVia` pega).
- **Um dormente de madeira com o lado quase preto e o topo cinza-escuro, entre dormentes normais, em qualquer lugar da via:** é o
  dormente podre (a textura: a linha 10 e as linhas 6 a 9 da `dormente_madeira.png`), não a luz. Com o brilho da foto ×6 ele fica
  marrom; a face de luz 0 continua escura. A pergunta ao dono sobre clarear ou rarear o podre está em "A luz da via".
- **Pontos que piscam nas arestas dos dormentes e dos trilhos, de perto:** uma fresta na malha. A inclinação da luz voltou a levar a
  aresta para fora, ou mexeu em outros vértices que não o 0 e o 1 ("Para dentro, nunca para fora", em "A luz da via"); o
  `aInclinacaoNaoAbreFresta` pega.
- **Uma face de lado da via com a luz diferente da do lado** (um tom mais clara ou mais escura que a coluna vizinha, de noite perto
  de uma tocha): esperado. A luz flat é uma por face, e a da via vem da posição do dono.
- **O vagão com uma roda dentro do trilho:** o truque sem a inclinação (o `Mecanismo` sem a tag `inclina0` e `inclina1`, ou o
  CarroRenderer sem o xRot); o ComposicoesTest e o VagoesDoMetroTest medem as rodas com a inclinação do truque.
- **O lastro em degraus, com a divisa escura, no trecho arrancado** (o lastro contínuo, 08/10/2026): o dono do só o lastro sumiu
  (o `Coluna.desenha()` voltou a recusar o SO_LASTRO, ou o `Trilhos.topo` não põe o bloco dele) ou o metrô voltou às camadas no
  arrancado. O LastroContinuoTest (a malha e a passagem cortada) e o `aViaDoMetroNaoTemDegrau` (as fileiras sem dono) pegam; no
  jogo, `/dd ferrovia ir so_lastro` e `/dd metro ir so_lastro`. Num cruzamento de trilho com trilho (`naCortadaDeTrilho`) e na
  beira da rodovia da passagem cortada (`lajeNaRodovia`) o degrau é a exceção.
- **Uma laje de lastro por cima do talude da rodovia, na passagem cortada** (a revisão do lastro contínuo, 08/10/2026): o dono do
  só o lastro ficou na beira (o `lajeNaRodovia` não achou a rodovia da zona, ou as `colunasDaLaje` perderam uma coluna). O
  `naPassagemCortadaNumaRampa` (a pegada da laje contra as colunas da rodovia) e o `asColunasDaLajeSaoAsDaPegada` pegam; no jogo,
  `/dd ferrovia ir cortada_beira`.
- **Trilhos ou dormentes no trecho arrancado só com o lastro:** o cliente montou as variantes do dono inteiro no estado so_lastro
  (a conta é a `ModelosDoTrilho.doDono`, que o `oSoOLastroSoTemALaje` confere) ou a curva perdeu o dormente nenhum.
- **"Cannot set property ... dormente" ao construir uma curva:** alguém pôs o `Trilho.DORMENTE` (só madeira e concreto) num
  TRILHO_NA_CURVA, que usa o `TrilhoNaCurva.DORMENTE` (com o nenhum); a junção é o `Trilho.estado(...)`.

- **A lombada curta voltou perto de uma passagem de nível** (a cota do trilho): o trecho plano não ficou na cota (a segunda passada
  não coube), a rodovia recusou a cota (a vista não viu o que o greide final viu: um trilho que corta a mesma rodovia duas vezes
  perto, ou uma exigência fora do fecho) e a rampa de antes voltou, ou o corredor do fio perdeu a altura do trecho plano. O
  `aRodoviaVaiAteOTrilhoNaPassagem` (ViaContinuaTest) conta as duas primeiras; o `oGreideLinearNaoTemLombadaCurta` e o
  `noChaoAsperoTambem`, as lombadas.
- **O viaduto baixo demais, ou a ponte da rodovia virando aterro em cima do trilho, perto de uma passagem de nível:** a cota de
  outro trilho entrou no trecho fixo (o `Greide.Montagem` sem o fixo, ou a ordem das exigências trocada) ou o POR_CIMA mediu a
  rodovia sem a vista. O `doisTrilhosNaMesmaRodoviaPerto` (PerfilDoTrilhoTest) e o `oFixoSeguraARodovia` (GreideTest) pegam.
- **"o greide final de uma rodovia já saiu sem as cotas"** (o `IllegalStateException` do `Greide.ligarCotas`): alguém leu a altura de
  uma rodovia antes de o perfil do trilho nascer (um greide novo usado antes do `new PerfilDoTrilho(greide, povoados, ferrovias)`).
  É a trava da crítica 3.2: ligar depois daria uma rodovia diferente conforme a ordem dos chunks. Num teste, ler o `alturaBase`.
- **Um degrau ou um calombo na rodovia perto da passagem:** a rampa da cota (o cone de `RAMPA_DA_PASSAGEM`) ou o `ALCANCE_DA_RAMPA`
  mudaram fora da `Greide.Montagem` (a mesma conta para o trilho perguntar e para a rodovia fazer); o `aCotaDaPassagemDeNivel`
  (GreideTest) e o `aRodoviaVaiAteOTrilhoNaPassagem` conferem a subida e o degrau.
- **A cancela flutuando ou enterrada na passagem:** a sinalização leu o greide base (o `alturaBase` é só do perfil do trilho);
  tudo o que fica na rodovia lê o `altura`.
- **Uma recursão ou uma trava na primeira visita:** o perfil do trilho leu o greide final de alguma rodovia (o `altura` em vez do
  `alturaBase`), ou a vista pediu o perfil de um trilho de MENOS prioridade: o final pede as exigências, que pedem o perfil, e o
  perfil só pode pedir o de mais prioridade. O `oitoThreadsSemRecursaoEOMesmoValor` pede os dois ao mesmo tempo.

## O que conferir antes de mexer

- A rede e o pátio leem o chão só para H; a rota nunca lê o perfil. O perfil lê só o greide BASE da rodovia
  (`Greide.alturaBase`, `Greide.montagem`) e o perfil dos trilhos de mais prioridade (a vista, desde 08/10/2026), e escreve nela
  num lugar só: as exigências (`PerfilDoTrilho.exigencias`: a cota das passagens de nível desde 07/10/2026, e os fixos do POR_CIMA
  e do POR_BAIXO desde 08/10/2026). Quem constrói ou põe algo na rodovia lê o greide final (`Greide.altura`).
- A ordem do enum `Papel` é a prioridade na coluna; a `Via.FERROVIA` é sempre a última do enum.
- Todo sorteio novo da ferrovia entra na tabela `CANAIS` (canais 1000 a 1099; a passagem e a cancela ficam com 1100 a
  1149, os pátios e as estações do M4A1b com 1150 a 1199).
- Os números (a fração, a ligação, as folgas, as travas) são proposta do agente: mudar um pede rodar o
  `FerroviasTest` e trocar a tabela de cima.
- **As constantes das chaves** (`PRIMEIRA_CHAVE`, `ENTRE_CHAVES`, `DEPOIS_DA_ULTIMA`, `CHAVES_POR_LADO`) fazem o
  `TRONCO_MAXIMO`, que entra no `ALCANCE_DO_PAR` (a prova da localidade) e no `ALCANCE_DO_PATIO` (a busca dos nós da
  rota): mudou uma, os alcances andam juntos sozinhos.
- **A rodada 2 (a construção)** acha o dono de cada coluna pelo `trilhosPerto` (o tronco vem junto com o pátio) e a
  altura pelo perfil: o tronco é PATIO e plano em H, e a linha fica plana em H nos 16 blocos da ponta, em cima do
  tronco e na saída da chave. A linha não
  tem `mae`: a chave é o lugar em que a ponta dela cai no tronco (um passo antes da agulha). Nada de para-choque na
  ponta do tronco: ali sempre começa uma linha.

- **⚑ A ordem das formas** (FormasDoTrilho) é contrato salvo no chunk: só acrescentar no fim, e no teste também.
- **A bitola** é a `MEIA_BITOLA`, uma só; quem desenhar a passagem, o para-choque, a cancela e os trens lê daqui.
- **O sinal do giro** é o de `anguloDoJogo`; o giro do Variant do trilho solto usa o mesmo.
- **A textura e a UV andam juntas:** a faixa de cada peça (GeometriaDoTrilho.uv) e o desenho em `lab/gera_texturas.py`.
- **Os JSON** do lastro, do cascalho, da passagem, da treliça e dos itens saem do `python lab/gera_ferrovia.py` (com a
  conferência no fim); o trilho e os outros feitos em código não têm blockstate em JSON.
- **A rodada 2** usa: `FormaDoDono.forma(...)` (o Dono da rede, o lado pelos passos), `Trilho.estado(...)` (o bloco do
  dono, desde a via contínua com o nível e a rampa; a curva arrancada é só lastro, desde 08/10/2026 com o dono só com a laje), o `Coluna.y()` e o `Coluna.nivel()` de cada
  coluna (no dono, a linha da borda mais baixa e o nível de 2 a 17 px: `GeometriaDoTrilho.linhaDoDono`; nas camadas, ⌊T/16⌋ e
  (T mod 16)/2: `blocoDoTopo` e `nivelDoTopo`; no inclinado, desde a beira da via, o bloco do canto mais baixo e o nível dele, de 1
  a 16 px: `CantosDoLastro.linha` e `nivel`), a `CamadaInclinada.estado(nível, cantos)` (a beira, desde 08/10/2026; as
  `Camadas.CAMADAS` só na medida da beira de antes) e o PisoDaPassagem.de (a passagem de nível).
- **O plano do chunk é conta pura** (PlanoDaFerrovia): tudo o que decide o que vai em cada coluna fica lá, testável; o
  Trilhos só lê o mundo na própria coluna. Uma regra nova de coluna entra no plano, com o teste, e não no Trilhos.
- **O chão de uma coluna** (`Estrada.chao`, pelo heightmap) se lê no `Trilhos` antes do primeiro bloco posto nela: o
  heightmap da geração anda a cada bloco.
- **O trilho nunca mexe na faixa de uma rodovia** fora da zona da passagem dela: o `aPassagemSoMexeNaPistaDentroDaZona`
  confere os sete cenários (nível a 90°, 45° e 30°, por cima, por baixo, por baixo em viaduto, cortada).
- **As reservas e os postes só por geometria** (PassagensDaRodovia): nunca pedir o perfil do trilho da Frota, dos postes
  ou da Sinalizacao (o custo da rodovia inteira, critica 3.8). ⚠ Desde a cota do trilho, a altura da rodovia com passagem de
  nível já traz o perfil dos trilhos que a cruzam (pelas exigências, uma vez por rodovia): o custo está em "A cota do trilho".
- **A cota da passagem de nível** é contrato entre o trilho e a rodovia: o `PerfilDoTrilho.planoNoTrilho` e o `planoNaRodovia`
  andam juntos (o trecho plano da rodovia cobre o do trilho), e o `greideNaCota` fica no bloco inteiro, sem laje. Os números do
  `Greide` (`AJUSTE_NA_PASSAGEM`, `RAMPA_DA_PASSAGEM`, `ALCANCE_DA_RAMPA`, `ENCOSTA`) valem para o trilho perguntar e para a rodovia
  fazer (a mesma `Greide.Montagem`): mudar um é rodar o ViaContinuaTest e o PerfilDoTrilhoTest de novo (os tipos mudam). O
  `PerfilDoTrilho.alcanceNaRodovia` (o fecho da vista) anda com eles e com o `larguraNaRodovia` (o fixo).
- **Um greide, um dono das exigências:** só o construtor do mundo do PerfilDoTrilho liga; um teste com um perfil de mentira liga à
  mão (`greide.ligarCotas(perfil::exigencias)`) e usa um greide novo para cada perfil.
- **A ordem das exigências** (trilho a trilho pela prioridade, os fixos e depois as cotas) é a mesma no greide final
  (`exigencias`) e na vista (`vista`, pelo `exigenciasDe`): trocar uma sem a outra faz a vista mentir.
- **Um canal novo da construção:** na tabela `ObrasDoTrilho.CANAIS` (1020 a 1059) ou um ruído de coluna (1060 a 1069); o
  ObrasDoTrilhoTest reprova o par repetido.
- **⚑ A altura do trilho** (a via contínua) é a `ObrasDoTrilho.alturaDaVia` e as bordas `topoNaBorda`: o dono, as vizinhas, a
  berma, o túnel, o viaduto e os trens leem daqui. Uma regra nova de altura entra lá (com o teste da malha), nunca numa coluna.
- **O estado do trilho** (a ALTURA: o nível e a rampa) e a `GeometriaDoTrilho.altura(...)` andam juntos; a FORMA continua sendo o
  contrato salvo no chunk. Mais rampa no bloco multiplica os estados (cada estado custa ~4 KB nas tabelas do jogo).
- **A linha do dono** (`GeometriaDoTrilho.linhaDoDono`, o nível de 2 a 17) e a da vizinha (`topoDaVizinha`) andam juntas: o pé do
  bloco do dono fica sempre abaixo da vizinha e da laje.
- **O cliente** monta os quads da via contínua pelo FaceBakery do jogo e pelo `GeometriaDoTrilho.deformar`: mexer na geometria é
  mexer só no GeometriaDoTrilho (os testes conferem a emenda pela mesma conta).
- **⚑ A luz da via:** todo quad da via contínua passa pelo `GeometriaDoTrilho.inclinarParaALuz` depois do `deformar` (a aresta
  para dentro, nunca para fora), e o LuzDaViaTest monta os quads do mesmo jeito (o FaceBakery copiado conta por conta): mexeu no
  `assar` do cliente, mexa no teste. A `ViaAssada.getQuads` só devolve quads na lista sem lado: o teste lê essa linha.
  Antes de mexer na luz por causa de uma peça escura numa foto, meça a cor contra a textura (o dormente podre é escuro de
  propósito).
  Uma peça nova com face de lado paralela, uma colisão nova, a oclusão de ambiente ligada ou outro modelo em código que passe do
  bloco (os props, os veículos em bloco): a regra da face rente do jogo vale para todos ("A luz da via").
- **⚑ Os nomes salvos no chunk** (o lastro contínuo, 08/10/2026): o `Trilho.Estado` (inteiro, so_dormentes, so_lastro) e o
  `Trilho.Dormente` (madeira, concreto, nenhum) só crescem no fim. O nenhum é só do TRILHO_NA_CURVA (`TrilhoNaCurva.DORMENTE`); o
  TRILHO e o PARA_CHOQUE usam o `Trilho.DORMENTE`, de dois valores. Um estado novo da via passa pelo `Trilho.estado(...)` (a
  junção), pelo `ModelosDoTrilho.doDono` (o que o cliente monta) e pelo LuzDaViaTest (as chaves dele entram no `todas()`).
- **O só o lastro é o mesmo plano da via:** o `GeometriaDoTrilho.soOLastro` é a laje do dono inteiro, caixa por caixa (o
  `oSoOLastroSoTemALaje` confere); mexer na laje é mexer nos dois juntos. O dono do só o lastro fica em toda coluna dona do
  SO_LASTRO, menos na zona cortada por outro trilho (`PlanoDaFerrovia.naCortadaDeTrilho`) e na beira da rodovia da passagem
  cortada (`PlanoDaFerrovia.lajeNaRodovia`); quem mudar essas exceções mede no LastroContinuoTest (ele reprova se a malha de
  teste passar a ter um cruzamento de trilho com trilho, e mede a beira em cinco ângulos). Mexer na largura da laje (MEIA_LAJE)
  ou no passo muda as `colunasDaLaje` e a beira junto.
- **⚑ A beira da via** (08/10/2026): o padrão dos cantos (`CantosDoLastro`, a tabela dos 65) é contrato salvo no chunk, como a
  FORMA: só cresce mudando a `SUBIDA`, e então a tabela muda de ordem (um mundo de teste antigo perde a beira; nada publicado). O
  canto é uma conta do PONTO (`PlanoDaFerrovia.canto` e o `noCanto` do plano: o lastro contínuo do trilho da coluna ali, o outro
  trilho a até `OUTRA_VIA`, a `QUEDA` e o `SUAVE`): uma regra nova de altura da beira entra ali, nunca numa coluna sozinha (o
  vizinho que divide o canto ficaria com o degrau). Mexer na `VIZINHA_ABAIXO`, na `OUTRA_VIA`, no `SUAVE` ou na `QUEDA` é rodar o
  BeiraDaViaTest (a folga e a fresta debaixo da laje, os degraus). O `Trilhos` põe o topo sempre no bloco do plano (`y()`, e na
  ponte o `naPilha`): quem acomoda é a obra em volta (o tabuleiro desce), nunca o canto. O cliente monta os quads do inclinado pela
  `CantosDoLastro.faces` (a mesma conta que o teste confere: a luz, os triângulos); o metrô passa pela `PlanoDoMetro.inclinado` e
  pelos leitores dela.

- **As chances e os números:** as constantes do topo da SinalizacaoDaPassagem (proposta do agente); o teste imprime as
  medidas.
- **Um canal novo:** dentro de 1100-1149; o teste dos canais reprova o que sair da faixa ou repetir.
- **A geometria da caixa e da lança:** o pivô (PoseDaCancela) e os modelos das peças (`lab/gera_cancela.py`) andam
  juntos; as caixas do sinal e a chapa da cruz estão copiadas no SinalizacaoDaPassagemTest (a lança não atravessa o
  mastro): mexeu no modelo do sinal ou da cruz, mexa lá também.
- **Um estado novo do sinal ou da cruz:** o enum da ficha e o do bloco têm os mesmos nomes (o teste confere).
- **A ferrugem das placas:** a placa de aviso é uma Placa: quando as placas ganharem a ferrugem, ela entra junto (a
  textura e o modelo de cada grau).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[09-os-carros]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]] · [[24-os-graficos]] (a guarda do quadro com a sombra do Iris, a G0)   Origem: [[transportes-m4a1]] · [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[respostas-do-ajuste-m4a]]

> **A J2 (28/11/2026), a revisão:** o `Ferrovias.ALCANCE_DO_PAR` vai de 3.368 para 3.441 (o alcance da linha, de 11.560 para 11.633), pela
> constante do maior disco (`Povoados.MAIOR_DISCO`, 593), só nas buscas: o mapa de antes e as digitais ficam iguais. No mundo 11, o mapa do
> jogo tem os ramais 30 → 25 (−17%) e as estações das vilas 19 → 15 (−21%), contra o mapa de antes: o disco maior tira lugar, como no aterro.
