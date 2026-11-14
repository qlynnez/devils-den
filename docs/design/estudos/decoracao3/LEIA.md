# A decoração parte 3: a porta da pasta (17/10/2026)

atualizado: 14/11/2026
cobre: a porta de `docs/design/estudos/decoracao3/`: o pedido do dono, o estado (a onda 1 feita e integrada em 18/10/2026: os merges, a costura, as digitais, o build, o que ficou para depois e as fotos que faltam), a ordem de leitura, o que é cada arquivo e os números; com o link para cada documento da pasta

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3 (pedido do dono, 17/10/2026)".
As palavras dele valem mais que qualquer resumo desta pasta: a parte 3 é "focada em expansão" ("explore mais recursos e conceitos que não
apareceram nas duas primeiras versões"), com "pelo menos 100 decorações novas", e a lista "é justamente o que vai ser seguido, riscado e
executado no próximo passo". **Tudo nesta pasta é proposta do agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main
em `f3cf1083`, que envelhece).

## O estado

**A onda 1 feita e integrada (18/10/2026), para o dono revisar; o conserto das 5 fotos que falharam feito, integrado no main
(`e445d00c`, 30/10/2026) e fotografado num mundo novo (as pranchas em `docs/design/fotos/decoracao3-conserto/`). A onda 2 começou
em 30/10/2026: uma frente por vez (2B → 2R → 2C → 2S → 2A), cada uma com um agente só do começo ao fim, e a cota semanal
conferida antes de cada frente (a regra do dono, [[cota-semanal-ate-75]]); a 2B, a 2R, a 2C, a 2S e a 2A feitas e integradas (`70d63fb8`, `415293a0` e `acbad7d1`, 30/10/2026, e `6f47274e` e `39b386fd`, 31/10/2026; as
pranchas em `docs/design/fotos/decoracao3-2b/`, `decoracao3-2r/`, `decoracao3-2c/`, `decoracao3-2s/` e `decoracao3-2a/`): a onda 2 fechada. A onda 3 roda do mesmo jeito, uma frente por vez (3O → 3R → 3C → 3I → 3D); a 3O, a 3R e a 3C feitas e integradas (`c6051037`, `9cfba486` e `d745c307`, 31/10/2026; as pranchas em `decoracao3-3o/`, `decoracao3-3r/` e `decoracao3-3c/`); o conserto das respostas do dono de 01/11/2026 feito e integrado (`6e566215`, 05/11/2026; as pranchas em `decoracao3-respostas/`); a 3I feita e integrada (`f393c491`, 05/11/2026; as pranchas em `decoracao3-3i/`); a 3D feita e integrada (`105118e9`, 06/11/2026; as pranchas em `decoracao3-3d/`): a onda 3 fechada. A onda 4, a última, roda em duas linhas paralelas (o dono, 05/11/2026: a prioridade é concluir a fase de decorações): a 1ª parte da 4C (o Carros) feita e integrada (`6831480a`, 06/11/2026, depois do build inteiro da junção com a 3D; as pranchas em `decoracao3-4c/`); a 4A (a decoração do aeroporto, da base e da indústria por dentro) feita e integrada (`0a988659`, 12/11/2026; as pranchas em `decoracao3-4a/`); a 4R (as Ruínas: os prédios, a rua e as obras do mundo da onda 4, e o posto de saúde novo) feita e integrada (`2478ac8c`, 13/11/2026; as pranchas em `decoracao3-4r/`); a 4S (a saúde, a polícia, os bombeiros e o presídio por dentro, e o posto de saúde por dentro) feita e integrada (`01248b90`, 13/11/2026; as pranchas em `decoracao3-4s/`); a 2ª parte da 4C (o articulado, os cortes de antes e as 5 linhas da 4R) feita e integrada (`0024c3b3`, 13/11/2026; as pranchas em `decoracao3-4c2/`), depois das retomadas do dono (10/11/2026 e 12/11/2026; [[retomada-de-10-11]]); a 4D (o comércio, o escritório, a casa, a praça, a igreja e a estação por dentro) feita e integrada (`0b0ca606`, 13/11/2026; as pranchas em `decoracao3-4d/`): a onda 4 fechada, e com ela a lista inteira (as 314 linhas); a autoauditoria final feita e integrada (`712d2afc` e a última passada `9149e545`, 14/11/2026; as pranchas em `decoracao3-autoauditoria/`): a DECORAÇÃO PARTE 3 FECHADA, para o dono revisar pelas pranchas. Desde 06/11/2026, um build inteiro por vez na máquina ([[vaga-um-build-por-vez]]).** O dono respondeu às 13 perguntas e tirou as restrições
que o agente tinha inventado ([[sem-restricoes-inventadas]]): a lista as tem na seção 5, com os acréscimos na 1.1. A fase 0 enxuta (o
registro, os contratos e as 5 frentes) é o [[plano-onda1]]; as 47 linhas da onda estão riscadas na [[lista]], e as 16 da 2B, as 11 da 2R, as 17 da 2C, as 16 da 2S, as 19 da 2A, as 11 da 3O, as 9 da 3R, as 8 da 3C, as 20 da 3I, as 21 da 3D, as 17 da 1ª parte da 4C, as 20 da 4A, as 29 da 4R, as 30 da 4S, o articulado da 2ª parte da 4C e as 22 da 4D (314 ao todo: a lista inteira; e o saguão a céu aberto, o acréscimo de 25/10/2026).

- **A integração da onda 1** (o ramo `d3/integracao-onda1`, que sai da reserva; o merge no `main` é do integrador, depois que a sessão de
  vídeo commitar os arquivos dela): os merges na ordem da lista §7.1, compilando depois de cada um: a 1M (a mineradora e o minério de ferro
  empobrecido, [[../../../arquitetura/20-a-mineradora]]), a 1R (o hidrante, o orelhão, o painel, o mapa, os números, a esteira, a base 10 e
  a vocação da vila), a 1C (a moto da polícia, o patinete, o fora de estrada, o carro partido, o caminhão no aterro, a carga da gôndola), a
  1F (as bases por dentro, a usinagem, o metrô, os miúdos de verdade, os jornais na porta, o carrinho de bebê) e a 1D (o aeroporto por
  dentro, o mercado, o aberto e o quebrado, as pendências da parte 2, o berço). Os conflitos foram só de junção: o `Fontes.TODAS` (as 5
  fontes), os nomes e a tag das Ruínas e os blockstates e a tag da decoração (a versão juntada e o gerador da frente que entra de novo) e o
  cabeçalho do doc 14.
- **A costura:** o check-in do terminal pelo contrato da 1R (sem ele, o balcão sumia: a 1R tira a BASE e a 1D a procurava); o armário de
  armas aberto no mundo (o estado da 1D com o desenho da 1F); a carga da gôndola com a paleta do bloco da 1M; o metrô de verdade pela base 10
  (um teste novo); a cela do presídio no doc 14 como o código faz (a resposta 7); as linhas dos roteiros no doc 05.
- **As digitais que duas frentes mudaram:** só a do aeroporto por dentro (a 1D e o terminal da 1R): `0x109D2EE627656C63` em 4.851 móveis.
  As provas: na regra de antes da 1R, a da 1D, exata (`0x1899542EC5E40996` em 5.058, e a da beira dos anéis, `0xCDA4956B30300483` em
  4.883); o terminal da 1R muda só as células do saguão e do miolo do anel (539 cômodos iguais; o hangar e a torre iguais,
  `0xC3F6C245395D4071` em 844 móveis). As outras digitais (as de antes e as que cada frente mudou com a prova dela) passaram no build juntado sem mudar.
- **O build inteiro** pelo script de vaga (18/10/2026): os 7 mods compilam e passam os 1.011 casos de 162 classes (o de descoberta, das 16:32 às 17:13, e o final, das 17:23 às 17:38, que refez o Carros, a decoração e o dev). O de descoberta achou um defeito de junção: o executor dos testes do Carros (1.536 MB) caiu sem memória nas 3 últimas das 42 classes, que sozinhas passam; foi a 2.560 MB (o `mods/carros/build.gradle` e o [[../../../arquitetura/13-os-avioes]]). Os testes de tempo passaram com a máquina carregada. `python lab/t_docs.py` passa.
- **O medidor de repetição na amostra cheia** (60 caminhadas de 10 km, o código juntado, 18/10/2026; desde 25/10/2026, os três tetos no
  medido, pela decisão do dono, e as 76 passam): 73 das 76 checagens passavam; furavam as mesmas três que a 1R mediu sozinha, as catracas que a vocação da vila mexe (a silhueta da escola 0,182 com o teto 0,18, a do mercado 0,125 com o teto 0,12, os caminhões de lixo longe da caçamba 0,455 com o teto 0,43); o kit da vila 0,47 por caminhada; o caminhão de lixo 0,550 (o teto 0,55). A amostra do build (20 caminhadas) passa. A junção não acrescentou nenhuma.
- **Ficou para depois** (o corte de cada frente, no [[plano-onda1]] §4): a correia nos silos e no alto-forno (1M: muda os desenhos da
  indústria); as pinturas de resgate e de trânsito da moto, a pilha de patinetes, o encostado e o patinete no patamar do metrô, o fora de
  estrada sem pneu, na oficina e amassado, o caminhão da rampa do aterro (a base 9, onda 3) e o carro encostado no hidrante (1C; o contrato
  `Sinalizacao.hidrantesPerto` já existe); os miúdos dentro dos cômodos, o torno na mecânica grande, o extintor e o relógio na indústria e a
  lata de conserva (1F).
- **Decidido pelo dono (25/10/2026,** [[../../01-capitulo-1-ambientacao]]**, "A volta ao Max"):** o kit da vila fica em 0,467 (a meta era
  ≤ 0,4; era 1,133); os três limites do medidor que a vocação passou sobem para o valor medido; a planta da mina passa a variar de uma mina
  para outra; o conserto das 5 fotos que falharam vem antes da onda 2.
- **O conserto da onda 1 (25/10/2026, feito; as fotos são do integrador):** as 5 falhas eram das BUSCAS do `/dd` (o alvo existia e a câmera
  não o achava), e não da geração: o terminal mais perto da metrópole das rodadas fica a 12.952 blocos (a busca ia a 8.000: agora só nos
  terminais, a até 32.000); a esteira ia pelo `Rodovias.metropolesPerto`, que só vê as 9 células do meio da caixa (agora pelos aeroportos, a
  até 24.000); o carro partido mais perto fica a 7.071 (a busca ia a 4.000: agora 4.000, 8.000 e 16.000); a mina grande mais perto, a 24.245
  (ia a 16.000: agora até 32.000); o metrô procurava os miúdos a até 512 de quem chamava (agora a cidade inteira). Medido e provado no
  `ConsertoDaOnda1Test` do dev, na semente 20261003 ([[../../../arquitetura/05-ferramentas-de-teste]], "O conserto da onda 1"). Junto, as
  decisões do dono: a PLANTA DA MINA VARIA (o espelho, a troca da britagem e o giro da cava, cada um em metade das minas; 15 dos 16 arranjos
  nas 76 minas dos testes; a digital das minas `0x3AE1D0BAD56F236D` → `0xEE6A0C9F8C5FB70C`, com a prova: na regra de antes, a de antes
  exata; [[../../../arquitetura/20-a-mineradora]]) e os TRÊS TETOS do medidor no medido (a escola 0,182, o mercado 0,125, os caminhões
  longe da caçamba 0,455: [[../../../arquitetura/08-cidades-e-estradas]]). ⚠ Achado para o dono decidir: o saguão do internacional perde o
  teto em 5 dos 8 internacionais a até 32.000 (o alto cortado pelo estrago de sempre) e fica sem o check-in (a decoração só mobília o cômodo
  com teto); o roteiro do conserto vai ao terminal regional que tem tudo. O dono decidiu mobiliá-lo (a §1.2 da [[lista]]):
  feito na 2A (31/10/2026).
- **As fotos do conserto (25/10/2026, do integrador) e o conserto do metrô (30/10/2026, feito):** o aeroporto por dentro, a esteira, o carro
  partido e as minas variando apareceram; o metrô saiu VAZIO nas fotos de 3 blocos. O save confirmou: nenhum miúdo de chão no metrô, só os
  relógios de parede. A plataforma de 37 das 42 estações é a laje de baixo (meia-laje), e o miúdo pedia a face firme; a via dava o y do ar.
  Agora a meia-laje leva a camada fina (a regra da calçada) e a via, nada; provado no plano de cada chunk
  ([[../../../arquitetura/05-ferramentas-de-teste]], "O metrô vazio nas fotos"). Na revisão do arranjo da mina, a porta da guarita e o
  portão da oficina da mina espelhada davam para a cerca: consertado (a digital das minas → `0x8BD07C2EB8FDD62D`). ⚑ As fotos do metrô
  pedem o save teste_d3_conserto apagado (os chunks velhos não mudam). ⚠ Para o dono: na meia-laje, o miúdo é a camada fina (o lixo, a
  papelada, a caixa); a latinha, a PET, os jornais e as revistas de verdade só no mezanino e nas plataformas de piso inteiro, até os
  `_NA_LAJE` deles.
- **As fotos do conserto, de novo (30/10/2026, o main `e445d00c`, o mundo `teste_d3_conserto` apagado e criado de novo, as nuvens
  desligadas):** as 21 saíram, sem nenhum "só há 0": o metrô com a camada fina de lixo na plataforma nas 3 estações; o aeroporto
  por dentro (o saguão, o check-in, os assentos, o carrinho de bebê, a espera, a TV de tubo, a restituição e a esteira); o carro
  partido; a mina grande de cima (a 160, agora sem a neblina) e a oficina com o portão para o pátio; as três minas pequenas com
  arranjos diferentes. As pranchas: `docs/design/fotos/decoracao3-conserto/prancha-conserto-aeroporto-e-metro.png` e
  `prancha-conserto-carro-partido-e-minas.png`. A lição que ficou: [[../../../aprendizados/a-conta-nao-e-o-mundo]].
- **A onda 2 (desde 30/10/2026), uma frente por vez:** sem a reserva da onda 1 (com uma frente só, ela registra os próprios nomes);
  cada frente sai do main, faz, prova, roda as próprias fotos e se julga; o integrador faz o merge e as pranchas. A ordem: a 2B (as
  bases por fora e a base 7), a 2R, a 2C, a 2S e a 2A (com o saguão a céu aberto, a 1.2 da [[lista]]).
- **A onda 2, a frente 2B (30/10/2026, feita no ramo `worktree-agent-a60c0a7cea20d7f20`, os commits `675cfcd5` e o conserto `9d32704b`;
  o merge `70d63fb8` e as pranchas são do integrador):** as 16 linhas da 2B (a base 7 dos fios; as antenas ◆ e a barraca grande ◆ com a
  prova do limite; o acampamento desmontado, a rede, o gerador, os ouriços, as caixas, os sacos, os coturnos, o equipamento, o rádio, os
  cunhetes, o mapa; o bloqueio rompido e a queda do helicóptero, com o mínimo do Carros). As digitais de antes saem exatas na regra de
  antes; com a frente, os desenhos `0x52C360851207243D`, os acampamentos `0xEE5214D62E345597`, os sacos `0x63C76F2A6E8AC4A8` e os
  bloqueios `0x41788F012BC87DA5`. O build inteiro passou (1.037 casos em 168 classes). Três rodadas de fotos (`teste_d3_2b`, `_b`, `_c`);
  a 1ª pediu os consertos das vitrines, da fita da porta, da carta do mapa e da lona arriada. Na revisão das fotos, o integrador devolveu
  4 pontos ao mesmo agente: a rocha da queda de nariz (uma coluna lisa, com cara de pilar) virou um afloramento natural de pedra
  misturada; a parabólica (com cara de escada) virou um prato redondo e côncavo, com o braço e a coluna; a rede da queda (4 trouxas da
  cor do chão, que sumiam) virou um pano estendido ao lado do helicóptero; os ouriços do bloqueio, fotografados de perto. A rodada
  curta do conserto: `teste_d3_2b_d` (o roteiro `d3-2b-conserto`); o `d3-2b` inteiro já tem as câmeras novas e o mundo `teste_d3_2b_e`,
  ainda não rodado. As pranchas: `docs/design/fotos/decoracao3-2b/` (6 pranchas; as cópias das fotos reduzidas a 960 de largura).
  ⚠ No jogo, as bases não são as da conta: o roteiro vai pelos pontos que o jogo achou
  ([[../../../arquitetura/05-ferramentas-de-teste]]; a lição [[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]). A barraca
  hospital, o mastro partido e as quedas de lado e capotada não estão a até 64.000 no jogo. O dono decidiu (30/10/2026): as barracas
  grandes ficam como estão (~40% saem estragadas, a arriada e a rasgada), e a antena dobrada do rádio, que parece um "7", também.
- **A onda 2, a frente 2R (30/10/2026, feita no ramo `worktree-agent-a788f60c4a1035c05`: o WIP `144968c5`, o fechamento `99066f83` e as
  fotos da revisão `2fd52ffe`; pausada às 12:30 a pedido do dono, que reiniciou o Claude Code, e retomada às 13:21 com o mesmo agente; o
  merge `415293a0` e as pranchas são do integrador):** as 11 linhas da 2R: a sirene, o poste de descida ◆, a banca, o abrigo de alvenaria
  (vila e rodovia), a tampa de bueiro (só onde a Estrada põe o asfalto), a calçada de cada lote ◆, a estação dos compartilhados (o
  contrato `estacoes(trecho)` para a 3C), a catraca ◆, a máquina de bilhetes e o guichê, o portão sanfonado ◆ (só no metrô) e a base 11
  (as paredes de cima da delegacia ◆). A chave é a `RegraDa2R`: na regra de antes e nos mundos sem a parte 3, as digitais de antes saem
  exatas; com a frente, os desenhos `0x34716787CA8750F1`, as receitas `0x242CE44FF1F3CE23` e a Frota `0x11E46DBAC4C3BB73` (6 de 661 ruas,
  as do poço). A queda e o medidor leem o desenho sem a 2R ([[../../../aprendizados/o-desenho-cru-tem-leitores]]); o custo da rua caiu
  de 330,7 para 15,6 ms com o índice das ruas por célula ([[../../../aprendizados/o-leito-de-todas-as-ruas-estoura-o-custo]]). O build:
  1.060 casos em 173 classes, nenhuma falha. As rodadas: `teste_d3_2r`, `_b` e `_c`, e as da revisão, `_d` e `_e` (a sirene de perto, as
  máquinas inteiras, o poço da regra nova). As pranchas: `docs/design/fotos/decoracao3-2r/` (5 pranchas; 38 fotos reduzidas a 960 de
  largura). Os cortes: o sanfonado nas lojas e farmácias, a banca tombada e a da praça seca das torres, o degrau entre os lotes, a
  vitrine dos blocos. ⚠ Para o dono: a banca na rotatória (40%), o sanfonado nas lojas, a pedra portuguesa em 30% das praças, os pesos
  dos materiais da calçada e a frequência das tampas (uma a cada ~110 blocos de rua).
- **A onda 2, a frente 2C (30/10/2026, feita no ramo `worktree-agent-a09a2c52ac38b0774`: os WIP `0e94c113`, `3b75cb78` e `f79f5108`, o
  fechamento `ce01fd12` e as duas revisões do integrador, `5f7e46fd` e `aaceabab`; o merge `acbad7d1` e as pranchas são do integrador):**
  as 17 linhas da 2C no Carros: o camburão (na frente da delegacia, nos bloqueios, nos presídios e nos pátios), o pátio de apreensão, o
  desencarcerador, o carro do teto cortado (o treino no quartel e o resgate na rodovia), o caminhão na baia, o caça em manutenção, os
  pertences largados, a ambulância de caixa, o socorro na marquise, o gerador, o rebocador, a esteira de porão, o motor no berço, a mala
  rígida, a bolsa de viagem, o carrinho de bordo e a cena do atendimento parado. A chave é a `RegraDa2C`: na regra de antes, as listas de
  antes saem exatas; com ela, só os veículos da 2C entram, e trocam só as viaturas, as ambulâncias e os carros do resgate (a prova do
  limite em 10.022 chunks: 115 veículos da 2C e 38 trocas). A medida achou dois zeros, consertados: o rebocador (0 em 8 aeroportos; agora
  7, solto ao lado do avião quando o nariz não deixa lugar) e o camburão do bloqueio (0 de 817 viaturas; agora 190;
  [[../../../aprendizados/a-troca-no-lugar-confere-so-o-que-e-novo]] e [[../../../aprendizados/um-zero-na-medida-e-defeito]]). A revisão
  das fotos devolveu duas vezes ao mesmo agente: na 1ª, o teto e as portas do resgate, que sumiam na meia laje da pista (a peça baixa sem
  a célula do meio), e as formas do motor no berço, da mala rígida, da bolsa de viagem e do desencarcerador; na 2ª, o desencarcerador do
  resgate, que a regra dos miúdos nunca punha na pista (agora só numa coluna de topo inteiro, fora da meia laje, como os cones: o
  `Resgates.chaoInteiro`; nas 20 cenas da amostra, os 82 miúdos em topo inteiro e o desencarcerador em todas), o build inteiro no código
  final e os mínimos no `Frente2CTest` ([[../../../aprendizados/a-conta-nao-e-o-mundo]]). O build: 1.069 casos em 175 classes, nenhuma
  falha (pela vaga, das 22:47 às 23:09, no código final). As rodadas: `teste_d3_2c` e `_b` a `_n`. As pranchas:
  `docs/design/fotos/decoracao3-2c/` (6 pranchas; as fotos reduzidas a 960 de largura). Os cortes: a van sem maca ou com o armário aberto,
  a porta do xadrez arrancada no chão, as formas rachada e de estojo de violão das malas, o carrinho meio enterrado, as persianas abertas
  (para a 4C), a ambulância de caixa na rua, os tambores no carro de treino, a mesa, a cadeira, a carreta e o calço do atendimento (para a
  onda 4). ⚠ Para o dono: o socorro ao comprido debaixo da marquise (o "de ré" não cabe nos 4 blocos de fundo do lote); o rebocador
  engatado só onde há lugar na frente do nariz (ou afastar a barra de parada nas Ruínas); o caminhão na baia em só 5 de 25 cenas; perto da
  metrópole das rodadas nenhuma delegacia tem viatura na frente (17 a até 16.000), e o camburão de frente não aparece ali.
- **A onda 2, a frente 2S (31/10/2026, feita no ramo `worktree-agent-aebcb5ae1175ed60d`: os WIP `1433e5ef` e `0fd0aad7`, o fechamento
  `1fed9280` e a revisão do integrador, `67f19229`; o merge `6f47274e` e as pranchas são do integrador):** as 16 linhas da 2S. A saúde: os
  7 setores do hospital no pós-passe ◆ (a triagem, o consultório, o laboratório, a farmácia interna, o corredor de cima, o centro
  cirúrgico e a UTI), a base 1 (o TETO), a régua de gases, a cortina de trilho, a maca de exame com a escadinha, a bancada de laboratório
  com a capela, a mesa cirúrgica com o foco, o carro de limpeza com a placa de piso molhado, os remédios espalhados, a faixa-guia no piso,
  a farmácia saqueada, o corredor lotado e o socorro da 2C com a maca e o cilindro. Os interiores da base: o beliche do quartel (a roupa
  de cama e o despencado), o baú de pé de cama, a partida às pressas e os três paióis (o arrombado, o lacrado e o meio enterrado). A chave
  é a `RegraDa2S`: na regra de antes e nos mundos sem a parte 3, as digitais de antes saem exatas (os 20 tipos; as bases
  `0x3165D4F87550BA00`; os interiores das bases `0x455A4F7BADE81B8B`, em 28.149 móveis); com ela, o HOSPITAL `0x483AA9260FADA879` e a
  FARMÁCIA `0x47518A955C7A941A` (a prova do limite: 13.396 móveis de antes iguais, 1.748 novos, todos da lista da 2S, e 767 cômodos
  refeitos) e as bases `0x0B58947BEF0A2D38`, com a rampa da revisão (fora do alojamento e do paiol, os 7.462 móveis iguais). A base 1 fica
  publicada para a 2A: 1.927 pendurados, todos com o ar livre embaixo e o teto firme. O `Frente2STest` exige o mínimo de cada linha. O
  build: 1.081 casos em 178 classes, nenhuma falha (o build inteiro pela vaga, das 01:28 às 02:16, no código de `1fed9280`; a decoração e
  o dev refeitos no código final, das 02:36 às 02:41). As rodadas: `teste_d3_2s` e `_b` a `_f`. As pranchas:
  `docs/design/fotos/decoracao3-2s/` (7 pranchas; as fotos reduzidas a 960 de largura). As fotos devolveram ao próprio agente a escadinha
  tombada (parecia um ralo no chão; agora fica deitada de lado) e o paiol meio enterrado sem a terra (o cômodo da base não marca a
  entrada, e a receita a procurava; agora a terra entra por um lado sorteado); a revisão do integrador devolveu o paiol meio enterrado,
  cuja terra ainda não se lia (agora a rampa da ficha: a areia queimada do ermo com 2 blocos na beira, descendo em meios blocos com a laje
  de entulho até ~1/3 do chão; 153 colunas nas 14 bases da amostra), a cortina caída, que se lia pendurada (agora o trilho torto e o pano
  amontoado no chão), e a foto clara do beliche despencado ([[../../../aprendizados/um-zero-na-medida-e-defeito]]). As buscas do `/dd`
  travaram o servidor por mais de 6 min na 1ª rodada; agora o hospital vai a até 16.000, as cenas raras a até 32.000 e a base a até 64.000
  ([[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]). Os cortes: a porta do paiol no chão ou torta (o desenho do bunker é
  das Ruínas e a porta fica fechada; o arrombado se lê por dentro), o laboratório da indústria e da mina e o posto, o baú de madeira crua
  (o bloco guardado não tem variantes) e a curva e o T da faixa-guia (ficaram a reta e a seta); RAIO_X, LAVANDERIA e NECROTÉRIO ficam para
  a onda 4. ⚠ Para o dono: os cortes; a capela em 24% dos laboratórios (a bancada ocupa as paredes antes); as cenas raras (o corredor
  lotado com λ ≈ 0,04 e a farmácia saqueada com λ ≈ 0,32); o despencado em 8,6% dos beliches e o baú no pé em 26% (a ficha pedia 30 a 50%;
  o salão cheio e o corredor livre recusam metade); as cores das cortinas (verde-água, azul, xadrez bege) e das faixas (azul, amarela,
  verde), sem letras. ⚑ No jogo, os prédios não ficam onde a conta diz: o hospital da metrópole das rodadas sai ~35 blocos deslocado e com
  outros setores, e o roteiro vai aos pontos que o jogo achou.
- **A onda 2, a frente 2A (31/10/2026, feita no ramo `worktree-agent-a8387eba9d70559f3`: os WIP `59a970a5`, `4ade4303` e `42276eb9`, o
  julgamento `d7b3c794` e o fechamento `7ae08057`; o merge `39b386fd` e as pranchas são do integrador):** as 19 linhas da 2A e o saguão a
  céu aberto (a §1.2). A emergência ◆: a garagem dos bombeiros pelas baias da base 11, o plantão e o alojamento; o interrogatório e os
  investigadores no andar de cima da delegacia; a administração, a revista, a enfermaria e a oficina do presídio (a resposta 7). Os
  móveis: a mesa chumbada, a central de rádio e o rádio na mesa, o quadro da investigação, os riscos e as marcas de altura, o EPI de
  prontidão, a roupa de produtos perigosos e a mancha da baia. O aeroporto por dentro: a esteira de bagagem, o raio-x de dois blocos com
  as bandejas, o pórtico, o balcão do portão, o painel de palhetas (no pilar ou suspenso), o monitor, a placa de pictograma, o carrinho, o
  organizador com a serpentina e a fila do último voo; o saguão a céu aberto (o `Comodos.aCeuAberto`: nos 12 internacionais com o alto
  cortado, o check-in em 84% dos lugares). Publicadas: a base 2 (a parede no alto) e a base 6 (a variante até 15); o desenho da esteira
  (para a 3I) e o monitor (para o metrô). A chave é a `RegraDa2A`: na regra de antes, as digitais de antes saem exatas; com ela, mudam só
  a delegacia `0xE91E7A20A953CBD6`, o quartel `0xB37B1591E2A0142C` e o sobrado `0x55DDAEBE3C140036` (as marcas de altura) entre os 20
  tipos, o terminal `0x4F0270E583A158F7`, o presídio `0xDBD109E6EB459A9A` e o aeroporto por dentro `0xCE9EBFB02D7592CD` (o limite: 12.464
  móveis de antes iguais, 57 trocados no lugar, 899 novos e 250 cômodos refeitos; no saguão a céu aberto, 6.841 iguais). O build: 1.088
  casos em 180 classes, nenhuma falha (pela vaga, das 05:09 às 05:58, no código de `7ae08057`). As rodadas: `teste_d3_2a` e `_b` a `_d`.
  As pranchas: `docs/design/fotos/decoracao3-2a/` (8 pranchas; as fotos reduzidas a 960 de largura). As fotos devolveram ao próprio agente
  o interrogatório sem a mesa, os riscos que viravam borrão, o balcão do portão com cara de lixeira, o painel na parede (um zero: o saguão
  não tem parede no alto; agora no pilar; [[../../../aprendizados/um-zero-na-medida-e-defeito]]) e as câmeras (a origem da busca fixa, a
  câmera dentro do cômodo, a espera de 25 s na chegada; [[../../../aprendizados/comando-do-roteiro-so-envia]]). Os cortes: o monitor de
  pedestal e o de parede, a central militar (as variantes 3 e 4 desenhadas; a sala de rádio é das bases), a SALA_DE_PROVAS e o CARTORIO
  (para a onda 4) e o carrinho de bebê na fila do último voo. No jogo, nenhum painel suspenso nem palheta no chão a até 32.000 da
  metrópole das rodadas (na amostra, 25 e 8). ⚠ Para o dono: o painel de 1 bloco no pilar (a proposta do agente; a alternativa é só o
  suspenso); a placa na parede foi para o alto (a base 2), e não logo acima do piso como a lista dizia; a faixa do balcão do portão de uma
  cor só (poderia variar por terminal); o tom escuro dos riscos; as chances propostas (o painel em 60% dos regionais e 25% dos
  internacionais, a fila do último voo em 25% dos saguões, o balcão em 85% dos portões); a central militar na sala de rádio das bases.
- **A onda 3, a frente 3O (31/10/2026, feita no ramo `worktree-agent-a9258f3f4d525c2ea`: os WIP `82da3087`, `82afd0ad` e `8595b6e7` e o
  fechamento `6ecf9fe1`; o merge `c6051037` e as pranchas são do integrador):** a onda 3 roda como a 2, uma frente por vez (3O → 3R → 3C →
  3I → 3D). As 11 linhas da indústria e da energia por fora (a bobina de aço e o moitão, a bomba centrífuga, o contentor e a bombona, a
  chave seccionadora, o carretel de cabo, a placa de segurança só com o pictograma, o transformador de poste e o saque do cobre), da mina
  (a peneira vibratória e a torre, o pneu gigante e o meio pneu de marco, a bomba de drenagem no fundo da cava) e da rodovia (a cerca de
  arame farpado e a porteira, uma obra linear nova). A chave é a `RegraDa3O`: na regra de antes, as digitais de antes saem exatas (as
  minas `0x8BD07C2EB8FDD62D` e, na regra do arranjo, `0x3AE1D0BAD56F236D`); com ela, mudam só as minas (`0xF5A82D4ED8FCEABB`) e as células
  da 3O (4.237 em 300 lotes da indústria; 986 nas subestações das cidades). ⚑ A máscara `Obras3O.daDecoracao`: a decoração trata como
  cômodo as faixas do pátio a céu aberto entre as células com teto, e uma peça da 3O ali mudava o cômodo e, pelo sorteio, todos os móveis
  da obra; agora a 3O foge dessas faixas, e as seis digitais do `InterioresDaIndustriaTest` saem exatas
  ([[../../../aprendizados/ao-ar-nao-e-fora-do-comodo]]). O teto de 80%: nenhum detalhe em todos os lugares dele (o carretel e o pneu
  saíam em todas as minas). O build: 1.096 casos em 182 classes, nenhuma falha (pela vaga, das 10:29 às 11:26, no código de `6ecf9fe1`).
  As rodadas: `teste_d3_3o` e `_b` a `_e`. As pranchas: `docs/design/fotos/decoracao3-3o/` (7 pranchas; as fotos reduzidas a 960 de
  largura). O integrador não devolveu nada; tirou das pranchas a seta e as telas, que não aparecem nas fotos. No jogo, a até 32.000, não
  apareceram a peneira de reserva, a placa de EPIs da oficina, a torre desabada e o marco da picape do saque (a mina do jogo tem outra
  forma). ⚠ Para o dono: o transformador em 1 de cada ~9 postes de madeira das vilas; o estourado, que de longe quase não se distingue do
  inteiro (reforçar a fuligem?); a cerca em 37% do meio das rodovias e a porteira com λ 0,75 (a ficha pedia ~30% e ~1); o pneu gigante e o
  carretel fora de todas as minas (58% e 64%, contra "2 a 5 por mina" na ficha: o teto de 80% venceu); parar de a decoração mobiliar as
  faixas do pátio a céu aberto (trabalho da decoração); uma fonte "cerca" no medidor.
- **A onda 3, a frente 3R (31/10/2026, feita no ramo `worktree-agent-a97e69556bae6fe08`: os WIP `acbc1a3d`, `d189c5be`, `17d3eba7`,
  `bfaeb7ba` e `2a53b1da` e o fechamento `cb0a3c57`; o merge `9cfba486` e as pranchas são do integrador):** as 9 linhas da rua, da obra,
  da praça e da rodovia (a fita zebrada nos bloqueios, na interdição do prédio caído e no X da porta da delegacia; o cartaz colado nos
  muros, nas fachadas, no tapume e no anel do poste; a barricada dos moradores; o andaime com a tela e o tapume de obra ◆; a caçamba de
  entulho, o tipo novo `PontosDeColeta.Tipo.ENTULHO`; o coreto da praça e do parque; a borracharia de estrada, um lugar novo da
  `PlantaDaRodovia`; a defensa metálica nas pontes e nos aterros altos; a cruz de beira de estrada com a capelinha) e o ponto de táxi e de
  mototáxi (+3R: as vagas pintadas, a guarita e o contrato `Rua3R.pontosDeTaxi` para a 3C). A chave é a `RegraDa3R`: na regra de antes, as
  digitais de antes saem exatas (a da 2R, os hashes da queda, as da `PlantaDaVila` e da `PlantaDaRodovia`, as receitas); com ela, mudam só
  os esqueletos, os muros, a praça e o parque (os desenhos `0x304AD94AE1E4A9B1`, as receitas `0xBD8BFA62484D1A60`; nas 5 cidades do hash,
  64 esqueletos, 71 muros, uma praça e um parque, e 2.757 prédios iguais). As peças entram no desenho depois do estrago (o
  `Obras3R.depoisDoEstrago`; [[../../../aprendizados/o-desenho-cru-tem-leitores]]). Os contratos para a 3C: os carros da barricada
  (`CARRO_DA_BARRICADA`), a picape da interdição (`Rua3R.interdicoes`), as defensas amassadas (`Defensas.amassadas`) e os pontos de táxi;
  para a 3I, os móveis da barricada (`moveis()`). O build: 1.104 casos em 184 classes, nenhuma falha (pela vaga, das 17:00 às 18:01, no
  código de `2a53b1da`; o `cb0a3c57` só muda o doc 05). As rodadas: `teste_d3_3r` e `_b` a `_h`. As pranchas:
  `docs/design/fotos/decoracao3-3r/` (7 pranchas; as fotos reduzidas a 960 de largura). As fotos acharam três coisas que a conta não via:
  a laje de baixo da rua de meio bloco recusava a peça (agora vira laje dupla), a cruz caía na coluna da defensa, e a cruz e a defensa
  amassada da conta caíam dentro das cidades das pontas ([[../../../aprendizados/a-conta-nao-e-o-mundo]]); dois builds caíram antes do
  final, um pelas provas de antes que liam o coreto e outro sem memória no executor das Ruínas
  ([[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]]). Não apareceram no jogo: o táxi da estação (o jogo não achou
  nenhum a até 32.000), a cruz dupla (só na vitrine) e a defensa amassada de perto. ⚠ Para o dono: a caçamba em 18% dos esqueletos e 7%
  dos muros (a lista diz "ocasional": subir?); a defensa em 67% dos pedaços que a pedem (vale como o que define a ponte?); a borracharia
  com λ 0,43 (a ficha pedia ~0,8); a cruz com λ 0,35; a barricada em 4% das vilas; as 12 imagens do cartaz são as do painel de anúncio; as
  cores da tela do andaime e da caçamba.
- **A onda 3, a frente 3C (31/10/2026, feita no ramo `worktree-agent-a14b6d5fd1de06890`: os WIP `e6874f3b` e `67cbcf5e` e o fechamento
  `d1bf8f8e`; o merge `d745c307` e as pranchas são do integrador):** as 8 linhas dos veículos: a base 9 do Mecanismo (o giro da casa, as
  três juntas, a articulação, a torre, a basculante, as peças que faltam, o corpo inteiro inclinado e a exceção do raio; a conta bate com
  o jogo a menos de 0,01 px); a escavadeira (em 78% das minas) e a pá carregadeira (68%), com as cenas; a carroça de catador; as
  bicicletas presa, depenada, encostada, empenada e de entrega; o táxi na cor da cidade (nos pontos da 3R) e o mototáxi; o vagão do metrô
  por dentro; o carro-forte e o arrombado da estrada. Os acréscimos nos contratos da 3R e da 3O: os carros da barricada, a picape da
  interdição, o carro batido na defensa amassada, o pneu gigante ao lado e a caçamba basculada do fora de estrada. A chave é a
  `RegraDa3C`: na regra de antes, as listas de antes saem exatas, e nenhuma digital mudou (a prova do limite em 6.373 chunks: os 2.831
  veículos de antes iguais; os trocados no lugar, com a mesma semente). A nota de dinheiro é da 3C, e a 3D vai usá-la. O build: 1.109
  casos em 186 classes, nenhuma falha (pela vaga, das 22:02 às 22:30; as Ruínas, a Terra e a Atmosfera, sem mudança desde o build das
  19:47, vieram prontas dele). As rodadas: `teste_d3_3c` e `_b` a `_e`. As pranchas: `docs/design/fotos/decoracao3-3c/` (7 pranchas; as
  fotos reduzidas a 960 de largura). Saíram dela duas lições novas, a ficha idêntica que derruba o medidor
  ([[../../../aprendizados/a-ficha-identica-derruba-o-medidor]]) e a variante que procura o lugar e muda a chance
  ([[../../../aprendizados/a-variante-que-procura-o-lugar-muda-a-chance]]), e um caso na do build inteiro, que não divide a pasta com os
  testes parciais ([[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]]). Ficaram de fora: a picape do saque, a bicicleta
  da frota, o caminhão de lixo na rampa e o triciclo de carga (para a 3D), a carroça sem roda (nunca cabe na calçada) e a viatura atrás do
  arrombado (0 em 2 na amostra). Nas fotos, a carroça tombada no mundo é de antes do conserto (a vitrine mostra a de agora), e o vagão
  mostra os bancos, as barras e o lixo, mas o mapa, os anúncios e as alças não se leem. ⚠ Para o dono: o carro-forte em 20% dos bancos no
  sorteio (medido 25%; a ficha dizia 5%); a lança partida em ~13% das escavadeiras; a carroça tombada em 15% no sorteio; as 6 cores de
  táxi por cidade; as alças preferenciais na cor da linha; só 4 acessórios no vagão (o limite do bit 24); a arte da nota de dinheiro; a
  picape de comando vermelha; o arrombado com λ ~0,09.
- **O conserto das respostas do dono (05/11/2026, feito no ramo `worktree-agent-a2e2c33adc71a53d3`: os WIP `e179d892`, `411d9cda` e
  `63c56e83`; o merge `6e566215` e as pranchas são do integrador):** os cinco pontos das respostas de 01/11/2026 ([[respostas-dos-75]]),
  feitos antes da renovação da semanal pela liberação do dono ("sem se importar com o gasto de tokens dessa vez"). A TRASEIRA DO
  CARRO-FORTE ARROMBADO: os furos e a fuligem de trás eram decalques no lugar da porta, que o arrombado nunca tem, e ficavam no ar; agora
  o baú por dentro é de aço escuro (o `cofre`, com as juntas e o piso de chapa xadrez), com o batente, duas prateleiras de cada lado com
  os montantes e os malotes, a fuligem só nas chapas que aparecem junto, os furos de trás na porta arrancada e o rasgo opaco; o capotado
  sem malotes no baú (o `Frente3CTest.nenhumDecalqueNoArNoCarroForte`; nenhum outro veículo tem o defeito). A CAÇAMBA DE ENTULHO em 20,1%
  dos esqueletos (317 de 1.579; antes 18,4%), numa 2ª passada depois das de antes; o muro igual. O TRANSFORMADOR ESTOURADO preto de
  fuligem escorrida, com o fundo queimado pela tampa aberta e a quebra preta na bucha (a luminância do lado 33,7 contra 108 do inteiro; o
  `TransformadorEstouradoTest`). O CAMINHÃO DE BOMBEIRO NA BAIA em 15 de 23 cenas (65%; antes 5 de 25): a cena se sorteia sabendo se o
  caminhão cabe (só 22 dos 61 quartéis têm a baia funda) e ele vai para a primeira baia onde cabe. NADA FLUTUANDO: o painel suspenso e a
  placa de pictograma encostados no teto pelo perfil, a placa pendurada por uma ponta e o monitor torto por um cabo de 1 px (o
  `PenduradosPresosTest`: 38 modelos e 2.289 pendurados da amostra presos; nos modelos de antes, 16 soltos). A chave é a
  `RegraDasRespostas` das Ruínas: nenhuma digital mudou, e os limites novos provam que só as caçambas dos esqueletos e as baias mudam. O
  build: 1.116 casos em 188 classes (pela vaga, das 13:11 às 14:25), com uma falha de tempo, o `QuedasNaMetropoleTest.oCusto` (312,5 ms
  com os módulos ao lado), que passou com o Carros sozinho na ordem normal (250,0 ms); a sonda A/B mostrou o mesmo custo com e sem o
  conserto. As rodadas: `teste_d3_respostas` e `_b`. As pranchas: `docs/design/fotos/decoracao3-respostas/` (5 pranchas, 25 fotos
  reduzidas a 960 de largura; a foto de lado do caminhão na baia saiu perto demais e ficou de fora). Saíram duas lições novas
  ([[../../../aprendizados/o-decalque-no-ar]] e [[../../../aprendizados/o-pendurado-preso-de-verdade]]) e um caso novo em
  [[../../../aprendizados/a-variante-que-procura-o-lugar-muda-a-chance]] e outro em
  [[../../../aprendizados/duas-faces-no-mesmo-plano-piscam]]. ⚠ Para o dono: o painel suspenso não aparece no mundo a até 32.000 blocos
  da metrópole das rodadas (as fotos dele são da vitrine, onde o bloco branco faz o teto); a cena da baia caiu de 25 para 23 quartéis, mas
  o caminhão está em 65% delas; as fotos do carro-forte são de antes de um ajuste de 1 px nos montantes, que não se vê.
- **A onda 3, a frente 3I (05/11/2026, feita no ramo `worktree-agent-a46e25caa87cae692`: os WIP 1 a 9, de `86967861` a `e9c4b79e`, e o
  fechamento `82b66d29`; o merge `f393c491` e as pranchas são do integrador):** as 20 linhas da indústria por dentro, do lixo de verdade
  da rua e do metrô. A INDÚSTRIA (o `Industria3I`): a prensa excêntrica (33% das usinagens), o posto de solda (30%), a esteira de roletes
  (47% dos galpões), o relógio de ponto (46% das entradas: pede a parede de verdade atrás), a porta-pallet com o andar caído (11,6% de
  todas) e o dominó (22 na amostra, a 22,5 graus), os EPIs largados (37%) e a cena do turno interrompido (9 de 71 distritos); a placa de
  segurança da 3O por dentro (557 em 719 galpões). A RUA (o `Rua3I` e o `LixoNasRuas`): as bases 3 (a calçada da frente: 46.826 células
  nas 7 cidades), 4 (o enganchado) e 8 (o vento: um rumo por cidade); o lixo acumulado (na fachada, na grade, no abrigo e no pé da escada
  do metrô, em 21% dos acessos), o casco de garrafa, o saco de lixo rasgado (30% dos sacos), o copo descartável, a embalagem de comida, a
  sacola enganchada (na grade, no tronco, na concertina de 8 de 16 presídios), os objetos perdidos (0,4% da calçada, dentro da cota) e a
  cena bota-fora (λ 0,33 por 10 km); os móveis da barricada da 3R pela base 3, os jornais da banca aberta da 2R (10 de 11) e a folha de
  jornal presa no poste, no alambrado e no vidro do abrigo. O METRÔ E O BAR: o abrigo no metrô (12 de 80 metrôs; só nas estações de bloco
  inteiro) e as mesas na calçada com o guarda-sol (20% dos bares e lanchonetes). 15 blocos novos (`d3i_`) e as variantes novas da
  porta-pallet, do colchão em pé e do tapete enrolado. A chave é a `RegraDa3I`: na regra de antes, as 6 digitais da indústria saem exatas;
  com ela, mudam só as cinco obras (o armazém, a entrada, a metalúrgica, a química e os silos; a prova do limite em 240 obras: 27.832
  móveis de antes iguais e 1.785 trocados no lugar, só na variante da porta-pallet), e a subestação, as colunas do lixo e os 1.419 focos
  de antes ficam iguais. Nada flutuando: o `Presos3ITest` prova 124 modelos encostados no que os segura; o `GiroDosModelosTest` barra o
  giro fora de 0, 22,5 e 45 graus (o de 12 virava o cubo roxo). O medidor: os perdidos da calçada são a família `perdido` da fonte `lixo`
  (o build das 19:23 furou a complementaridade com eles no `foco_solto`). O build: 1.131 casos em 192 classes, nenhuma falha (pela vaga,
  das 19:23 às 20:15 e, na decoração e no dev, das 20:22 às 20:32). As rodadas: `teste_d3_3i` e `_b` a `_h`; a revisão do integrador
  devolveu ao mesmo agente as fotos da vitrine (da 1ª rodada, com o cubo roxo ao fundo de 32 delas e a câmera longe) e as da rua em que o
  objeto quase não aparecia: refeitas nas rodadas `_i` (a vitrine inteira no código final, a câmera a 2,4 a 3,6 blocos) e `_j` (o mundo
  de perto), sem nenhum "Invalid rotation" nem "Failed to load model" nos logs (a volta `776f08b5`, o merge `ea1aff55`). As pranchas:
  `docs/design/fotos/decoracao3-3i/` (15 pranchas, 131 fotos reduzidas a 960 de largura; as grandes divididas em partes de até 10). Saíram três lições novas ([[../../../aprendizados/o-giro-do-modelo-so-tem-cinco-angulos]],
  [[../../../aprendizados/o-tombado-gira-na-beira-do-lado-da-queda]] e [[../../../aprendizados/o-nada-do-volume-tambem-e-ar]]) e casos
  em quatro ([[../../../aprendizados/a-faixa-que-sobra-mostra-o-morro]], [[../../../aprendizados/a-variante-que-procura-o-lugar-muda-a-chance]],
  [[../../../aprendizados/o-escritor-e-quem-chama]] e [[../../../aprendizados/o-desenho-cru-tem-leitores]]). Os cortes: os itens dentro
  dos cômodos, o estoque do mercado e o lixo no térreo aberto (para a 3D), a mina por dentro (a decoração não mobília a oficina nem o
  escritório da mina), a empilhadeira do dominó (a 3C não publicou o contrato), o varal e a lona do abrigo (pedem dois apoios), o vagão
  ao lado do abrigo (do Carros), o bota-fora do terreno baldio, o guarda-chuva a mais na chuva ácida e a sacola enrolada no cano. ⚠ Para o
  dono: as raridades propostas (a prensa em 35% das usinagens, o posto em 40%, a esteira em 50%, os EPIs em 35%, o andar caído em 16% e o
  dominó em 4% dos galpões grandes, o relógio em 60%, o turno em ~1 de cada 8 distritos; as mesas em 25% e o guarda-sol em metade delas,
  o casco e o copo em 30%, a embalagem em 20%, o bota-fora em 0,4%, os perdidos em 0,4% da calçada, os ganchos em metade dos prédios, o
  abrigo em ~20% dos metrôs); o abrigo só nas estações de bloco inteiro; a beira do lote só na metrópole; a sacola cheia na grade de fora
  (as casas não têm portão); o dominó a 22,5 graus, sem a de 45 e sem a empilhadeira; os cortes. Só na vitrine (nenhum a até 32.000 da
  origem das rodadas): a cortina rasgada, o relógio arrancado e o gargalo partido.
- **A onda 3, a frente 3D (05 e 06/11/2026, feita no ramo `worktree-agent-afac2e19893daf072`: os WIP 1 a 8, de `009bd5f9` a `5db952cb`,
  e o fechamento `607532cd`; o merge `105118e9` e as pranchas são do integrador), que FECHA A ONDA 3:** as 21 linhas da decoração de
  dentro do comércio, da casa, da obra, da praça e da escola, e os 2 acréscimos. O COMÉRCIO (o `Comercio3D`): o comércio ambulante (11
  variantes dos carrinhos de pipoca, de cachorro-quente e de picolé: 16% das praças, 23% dos parques, 25% da calçada da frente da
  escola), as caras novas ◆ (a padaria, o açougue e o material de construção: 11,9% das lojas), o balcão refrigerado (72% dos açougues,
  33% das padarias, 37% dos mercados), o forno de lastro com o visor (73% das padarias), o manequim desmontado (26% das lojas de roupa),
  as cédulas (24% dos cofres, 17% dos caixas). A CASA (a `Casa3D` e os pedaços ao ar do `Comodos`): o quintal, a varanda e a laje ◆ (a
  varanda larga em 17% das casas, o único gancho nas Ruínas, o `Varandas3D`; o quintal vazio em 45% das casas), o armário aéreo (49% das
  cozinhas), a cadeira de fio, a rede (de 2 a 13%), a churrasqueira fria, o baú e os brinquedos, o quarto de criança ◆ (25% das casas de
  dois quartos; o berço em 28,6%). A OBRA (a `Obra3D`): os restos no muro ◆, a betoneira ◆ (30% dos esqueletos), o carrinho de mão (69%)
  e o material de obra (56%; o saco empedrado publicado). A PRAÇA E A ESCOLA (a `Praca3D`): a base 5 (a quadra e o pátio ao ar), o
  parquinho quebrado, a cena das bandeirinhas (4,2% das escolas, λ ≈ 0,08 por 10 km); as estantes de partitura do coreto (44%) e o
  rastro do mercado saqueado (85% das cenas). 18 blocos novos e as variantes novas da cama de solteiro, do balanço, do escorregador e da
  gangorra. A chave é a `RegraDa3D`: na regra de antes, as digitais de antes saem exatas; com ela, mudam os tipos que a 3D refaz (a
  prova do limite: 49.625 móveis de antes no lugar, só 60 geladeiras e o parquinho trocados); nas Ruínas, a varanda muda só a fileira
  da fachada das casas e pula a coluna do cartaz colado da 3R (as provas que comparam os desenhos rodam na regra de antes dela). Nada
  flutuando: o `Presos3DTest` prova 366 modelos encostados no que os segura. O build: 1.146 casos em 196 classes, nenhuma falha (o 1º,
  pela vaga às 03:26 de 06/11, dividiu a máquina com a 4C e morreu com a queda da internet às 07:46; o 2º, sozinho, das 09:05 às 10:09:
  [[vaga-um-build-por-vez]]). As rodadas: `teste_d3_3d` e `_b` a `_d` (121 fotos); a revisão do integrador devolveu ao mesmo agente as
  fotos do mundo em que a peça saía pequena, longe ou de cima, e as 9 linhas sem foto: refeitas de perto nas rodadas `_e` a `_h` (o
  ir a 3 blocos e um passo à frente na linha do olhar; 8 das 9 voltaram, e a 9ª, o quintal 3, é a churrasqueira de outra foto; o
  cordão das bandeirinhas contra o céu não saiu), sem nenhum "Invalid rotation" nem "Failed to load model" (a volta `7cdaeff5`, o
  merge `eba809a6`). As pranchas: `docs/design/fotos/decoracao3-3d/` (16 pranchas, 128 fotos reduzidas a 960 de largura; as grandes
  divididas em partes de até 10). Nenhuma lição nova; casos
  em seis ([[../../../aprendizados/um-zero-na-medida-e-defeito]], [[../../../aprendizados/a-parede-do-piso-nao-e-a-de-cima]],
  [[../../../aprendizados/dentro-de-casa-e-nao-ver-o-ceu]], [[../../../aprendizados/o-icone-pequeno-engana]],
  [[../../../aprendizados/a-variante-que-procura-o-lugar-muda-a-chance]] e [[../../../aprendizados/comando-do-roteiro-so-envia]]). Os cortes
  (para a onda 4): o triciclo de carga (da 4C), o ambulante na saída do metrô, a cena da rua das bandeirinhas, a cadeira de fio nas
  mesas da calçada e o carrinho de mão no galpão (para a 4A), a rede do caminhoneiro, o carrinho de mão na garagem, o material na
  calçada da reforma e o painel de botões do forno (não há espaço no modelo). ⚠ Para o dono: a varanda larga é proposta do agente (o
  sorteio de 30%, sai em 17% das casas); o balcão refrigerado em 72% dos açougues (a lista dizia todo açougue; o teto de 80%); as
  raridades (as caras novas em 12%, o quarto de criança em 25%, o quintal vazio em 51% dos pedaços e 45% das casas, as bandeirinhas em
  4% das escolas, as redes de 2 a 13%); o letreiro nos carrinhos (as letras valem) não foi feito.
- **A onda 4, a frente 4C, a 1ª parte (05 e 06/11/2026, feita no ramo `worktree-agent-ac177d8df3ae58e99`: os WIP 1 a 6, de `c6da6736`
  a `eff334b7`, os docs `cf74559c`, as provas de antes `42fea36a`, `ac27e539` e `b51a7b9e`, e o executor `1536d4b9`; a junção com a 3D,
  o build dela e as pranchas são do integrador):** as 17 linhas do Carros que não dependem da 4R. A VIATURA com os acessórios (a antena
  reta, torta ou partida, o farol de busca, o giroflex torto ou pendurado, o microfone pendurado na porta aberta, o colete). OS
  BOMBEIROS: as persianas abertas na base 9, com o de dentro e o que caiu; a frota (o auto-resgate de persianas, o auto-tanque e a
  picape de comando, nas baias vazias, na frente do quartel e no resgate da rodovia); o AUTO-ESCADA no quartel da metrópole, recolhido,
  erguido, até a janela e torto (a base 9 ganhou a extensão e 8 faltas). OS MILITARES: as viaturas carregadas, o helicóptero amarrado,
  de resgate e escorado, a pá do rotor solta, o caminhão-tanque militar com a mangueira até o caça, o do shelter das comunicações e da
  ambulância e o shelter apeado nos macacos, o reboque de um eixo com os corpos e engatado no jipe. O AEROPORTO: a carreta de contêiner
  nas filas, o CCI no quartel e no destroço, os calços na roda do nariz, a caixa de isopor. A MINA: a perfuratriz ⚑ na bancada da cava
  (em pé, deitada ou torta) e o caminhão-pipa vazio. E a bicicleta infantil, na calçada da vila e na frente da escola. Tudo atrás da
  `RegraDa4C`: nenhuma digital mudou (os tipos novos ficam fora da impressão); a prova do limite em 6.013 chunks, com os 2.942 veículos
  de antes iguais e só 57 viaturas trocadas no lugar; os sais `0xCA77_0080` a `0x0089` (a 1ª versão colidia com os da 3C); as provas da
  2C, da 3C, do `CarroPartidoTest` e do `NoPresidioTest` na regra de antes da 4C; o executor dos testes do Carros com 3.584 MB. Ficaram
  para a 2ª parte o ÔNIBUS ARTICULADO (os dois corpos ligados e o canivete pedem o engate na rua: não coube com qualidade), a bicicleta
  da praça (0 lugares em 123 praças) e os 20 cortes das frentes de antes (a 3C, a 2C, a 1C e a 3I; o que cada um pede está no
  `cortes_4c.md` da pasta de build da 4C). As fotos: sete rodadas (`d3-4c` a `d3-4c_g`), a VITRINE no ar (39 itens) e, no mundo, os
  pontos que o JOGO achou (o `/dd veiculos4c onde`: no que depende do chão, o ponto do teste não é o do jogo). O build do ramo (11:15 a
  12:23): 1.138 casos, 1 falha de tempo das Ruínas (300,6 ms contra 300; sozinha, 280,1 ms). A JUNÇÃO: a 4C saiu do `2abd32d7`, antes da
  3D, e as duas nunca tinham compilado juntas; o integrador fez o merge num ramo de integração e o build inteiro dele (12:33 a 13:39):
  1.153 casos em 198 classes, nenhuma falha, e o main avançou para o `6831480a`. As pranchas: `docs/design/fotos/decoracao3-4c/` (8
  pranchas, 54 fotos). Saíram duas lições novas ([[../../../aprendizados/a-busca-larga-ve-so-o-meio]] e
  [[../../../aprendizados/o-sal-novo-se-le-no-codigo]]) e casos em seis ([[../../../aprendizados/duas-faces-no-mesmo-plano-piscam]],
  [[../../../aprendizados/o-decalque-no-ar]], [[../../../aprendizados/quem-le-o-desenho-muda-junto]],
  [[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]], [[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]] e
  [[../../../aprendizados/o-desenho-cru-tem-leitores]]). ⚠ Para o dono: a perfuratriz em 84% das minas (a lista diz 1 por mina; o
  teto é 80%: mantém ou baixa?); as mochilas debaixo da lona fechada quase não aparecem (mantém, ou a lona vem enrolada quando há
  mochilas?); o articulado, a bicicleta da praça e os cortes numa frente futura?
- **A onda 4, a frente 4A (06, 10 e 12/11/2026, feita no ramo `worktree-agent-aea121fc8887ff852`: os WIP 1 a 14, de `06b61e4b` a
  `7a4113a7`, com a junção do main `0d12eb5a` em `b94f37e4`; pausada de 06/11 a 10/11 a pedido do dono e de 11/11 ~01:12 a 12/11 ~19:45,
  quando o PC desligou; o merge e as pranchas são do integrador):** as 20 linhas do aeroporto por dentro, da base, da indústria por
  dentro e da lixeira seletiva, e 8 dos 14 cortes que o dono mandou para a onda 4. O AEROPORTO (o `Aeroporto4A`): o corte das alas de
  cima do terminal (`Aeroporto4A.cortar`, `Comodo.antesDoCorte`): a IMIGRAÇÃO ◆ (93% dos internacionais; a cabine em 99% delas), o FREE
  SHOP ◆ (84 em 400 terminais) e a REVISTARIA ◆ (124 em 400) viram pedaços da ala, e as receitas de sempre leem a ala inteira; a
  passarela rolante parada (5,6% das esperas, as grandes do internacional), a máquina de embalar malas (30% dos saguões), o
  guarda-volumes (25% dos saguões, e o baú do saguão e da restituição vira o guarda-volumes fechado em 60%, com o mesmo loot), o medidor
  de bagagem (40% dos portões; 7,8% das esperas), as caixas despachadas (39% das restituições), a mochila (de 17 a 29% dos cômodos do
  terminal, 8% das salas de aula, 10% dos quartos, 26% dos quartos de criança), o carrinho de bebê na fila do último voo (12 de 32 filas;
  o corte da 2A), o macaco de avião amarelo (39% dos hangares; o ERGUIDO DEBAIXO DA ASA é a conta do MUNDO, pelo plano dos aviões: 60%
  dos hangares com o avião), a plataforma (20% dos hangares) e o console de radar (79 salas de 120 torres). A BASE (o `Base4A`): o
  caldeirão basculante no rancho (37 nas 120 bases), a plataforma (122) e o macaco (26) nos hangares e garagens, o console (70) e a
  central de rádio militar (46, o corte da 2A), o armário do soldado e o baú de madeira crua trocados no lugar (3.440; o corte da 2S), os
  miúdos de verdade (384; o corte da 1F). A INDÚSTRIA (o `Industria4A`, pelas listas da 3I): o VESTIÁRIO ◆ (48 das 80 entradas) e o
  LABORATÓRIO (16 das 80; o corte da 2S), o reator com agitador (38% da química), a ensacadeira (53% dos silos), o banco de baterias (48
  das 80 casas de comando, 60%, e 25% das salas de controle da entrada), o caldeirão (28% dos refeitórios), os miúdos dos silos (105 no
  pé dos silos, ao ar), o carrinho de mão no galpão (79; o corte da 3D), o extintor (446), o relógio (106) e os miúdos de verdade (378;
  os cortes da 1F). A RUA (o `Rua4A`): a lixeira seletiva na praça (28%), no pátio da escola (22%), no shopping (56%), na calçada de 3
  dos 37 mercados, no metrô (221 no chão e 26 na parede, cada uma provada no plano do chunk) e de lado do banco em 27 pontos da avenida;
  a cadeira de fio nas mesas da calçada da 3I (1 de 14 mesas; o corte da 3D). 18 blocos novos e as variantes novas do armário de aço, da
  caixa de papelão, do baú de pé de cama e do armário de bombeiro (`lab/decoracao3_4a.py`). A chave é a `RegraDa4A`: na regra de antes,
  as digitais do main de antes saem exatas (os 20 tipos, o terminal `0x4BB180509D4E6259`, o presídio `0xDBD109E6EB459A9A`); com ela,
  mudam só os lugares dela (a loja, o parque, a praça, o shopping, a escola, a casa, o sobrado, o edifício, o terminal e o presídio; os
  outros 12 tipos iguais), com a prova do limite (nos prédios, 43.624 móveis de antes no lugar, 1.140 nos pedaços refeitos e 441 novos;
  nas bases, 33.131 no lugar e 3.440 trocados no lugar; na indústria, 44.875 no lugar, 1.567 nos refeitos e as 180 obras com o turno
  alinhadas). As regras do mundo das frentes de antes valem na conta da 4A (a rodada do módulo inteiro achou 4 quebras, consertadas: a
  beira nova do corte, a densidade contada no cômodo de verdade, o carrinho de bebê único, os militares da 2S como ocupados). Nada
  flutuando: o `Presos4ATest` prova 322 modelos. O build do ramo: 1.164 casos em 201 classes, nenhuma falha (21:25–22:40 de 12/11/2026; o
  1º, em 11/11, caiu sem memória no executor da decoração, 512 MB: agora 2.560 MB). O ramo já tinha o main e o main não andou: o merge
  `0a988659` não pediu outro build. As rodadas: `d3-4a` e `_b` a `_j` (116 fotos, 6 pranchas), sem nenhum "Invalid rotation" nem "Failed
  to load model"; o julgamento devolveu o macaco vermelho (amarelo, o desenho da 2C), o medidor que a busca não achava (nos portões), a
  base e o macaco debaixo da asa que a busca do jogo não alcançava (até 48.000), as fotos de dentro escuras (a visão noturna), a lixeira
  do metrô e a do ponto que o mundo recusava (o plano do chunk; a plataforma do ponto) e, por último, o console de radar sem a tela
  redonda (a moldura clara e a mesa própria) e o leque cinza do expositor tombado (a UV de fora do bloco). A revisão do integrador
  aprovou as 116 e devolveu à mesma agente as fotos pequenas e os cortes sem foto no mundo: as rodadas `d3-4a_k` e `_l` (pelo `tp` aos
  pontos que os saves das rodadas de antes mostraram, sem código; o merge `869a2f1a`) refizeram de perto os sacos no pé dos silos, a
  mochila no quarto e o carrinho de mão, e mostraram no mundo o relógio da indústria, os miúdos de verdade na base e na indústria e a
  cadeira de fio na mesa da calçada; o carrinho de bebê na fila não saiu: todas as filas a até 48.000 estão em terminais que já têm o
  carrinho da 1D (a 4A só põe o dela no terminal sem nenhum; o primeiro, a 52.607). As pranchas: `docs/design/fotos/decoracao3-4a/` (15
  pranchas, 121 fotos). Saíram quatro lições novas ([[../../../aprendizados/a-copia-do-arranjo-nao-conta-o-comodo]],
  [[../../../aprendizados/o-corte-do-comodo-limpa-a-beira]], [[../../../aprendizados/a-foto-de-dentro-pede-a-visao-noturna]] e
  [[../../../aprendizados/o-lugar-da-ficha-e-o-denominador]]) e casos em cinco ([[../../../aprendizados/a-conta-nao-e-o-mundo]],
  [[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]], [[../../../aprendizados/o-icone-pequeno-engana]],
  [[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]] e [[../../../aprendizados/um-zero-na-medida-e-defeito]]). Ficaram
  de fora 6 cortes: o monitor de pedestal e o de parede (da 2A: pedem variantes novas de um bloco da 2A e um lugar novo no saguão), a
  mina por dentro e o laboratório da mina (a decoração não recebe os prédios da mina: pede um contrato das Ruínas), o varal e a lona do
  abrigo no metrô (pedem dois apoios, uma base nova), o guarda-chuva a mais na chuva ácida (o bioma da chuva é do Atmosfera, que a
  decoração não lê) e a sacola enrolada no cano (a decoração não sabe dos canos). As raridades abaixo da lista ficam como medidas (o
  dono, 01/11/2026: o medido vale): a máquina de embalar (30% dos saguões; a lista, 35 a 55%), o guarda-volumes (25%; a lista, 50%), o
  macaco (39% dos hangares; a lista, 60%), a passarela, a mochila por cômodo, a cadeira de fio (1 de 14 mesas) e a lixeira no mercado (3
  de 37). Para o dono ver nas pranchas: o macaco amarelo, a cabine sem país, o console apagado com a moldura e as caras novas (a
  imigração, o free shop, a revistaria e o vestiário).
- **A onda 4, a frente 4R (06, 10 a 13/11/2026, feita no ramo `worktree-agent-af778d3b4f2a7fd28`: os WIP 1 a 10, de `b9cfa09e` a
  `d04985af`, os consertos até `748e0251`, o do build final, e os docs e o roteiro até `55c022a8`; as junções do main `9fc7343e` (a 1ª
  parte da 4C) e `0652eda7` (a 4A); pausada de 06/11 a 10/11 a pedido do dono e de 11/11 ~01:12 a 12/11 ~19:39, quando o PC desligou; o
  merge e as pranchas são do integrador):** as 29 linhas das Ruínas da onda 4. OS PRÉDIOS (o `Obras4R` e os `PostosDeSaude`): a garagem
  embutida da casa ◆ (1.233 das 5.930 casas largas, 20,8%; e a desabada), a porta giratória do banco ◆ (129 dos 213 bancos; o
  porta-objetos em 71), a gaiola de botijões (44 dos 146 postos e 5 dos 118 mercados), a teresa (2 das 49 delegacias; lugar em 6 dos 7
  presídios), a torre de treino (9 dos 21 quartéis: as mangueiras, a corda de rapel, a escada prolongável), o heliponto completo (26 dos
  36 hospitais: a biruta, as luzes de borda), a tabela de basquete ◆ (71 das 107 escolas e 5 dos 7 presídios), a cabine da polícia (19
  praças e 7 parques), a pista de skate (11 dos 27 parques) e o POSTO DE SAÚDE novo (o tipo `POSTO_DE_SAUDE` nos lotes vazios, no muro ou
  na casa térrea da cruz: 55 das 109 vilas sem hospital e de 2 a 4 por metrópole, 122 postos; a fachada varia, porque o medidor pegou
  dois iguais na mesma caminhada; as salas nascem vazias, para a 4S). A RUA (a `Rua4R` e o `Lixao4R`): a fita de pregos (34 dos 106
  bloqueios), os cones empilhados e os cavaletes (o bloqueio pela metade 27, o pisca 62, o partido 16, o cone esmagado 17), o pilarete
  (na frente de 40% dos prédios grandes e em ~11% das pontas de avenida) e o frade de concreto, a obra parada (140 valas em 806 km, 1,74
  por 10 km; o tapume em 35 dos 290 lotes vazios do meio), a pipa, o tênis e a sacola presos no poste (2,7% dos postes) e no fio (um a
  cada ~1.600 a 2.000 blocos de rede), os sinais de mastro antes das estações (32 em 28) e o lixão da vila (10 das 122 vilas). AS OBRAS
  DO MUNDO: a pista de obstáculos ◆ (30 dos 60 batalhões e 20 das 60 bases aéreas), as macas (9 barracas), o extintor sobre rodas (156
  helipontos e 51 tanques), a cadeira de campanha (95), o tombador de caminhão ◆ só a céu aberto (64 dos 178 lotes de grãos), o barrilete
  (263), os fardos de reciclável (23 armazéns e o lixão), a caçamba solta (135 das 200 oficinas, só nas minas grandes) e a malha de furos
  (22 das 105 minas), os miúdos do pátio (45 em 48 aeroportos), o terceiro trilho (~19.700 colunas), o sinal do túnel e o auto de linha
  (2 de 9 metrôs). 33 blocos novos (o `BlocosDa4R`, o `lab/gera_4r.py` e os `lab/r4_*.py`). Os contratos para a 4C, a 4S e a 4D:
  `Rua4R.fitasDePregos`, `obrasParadas` e `reservas` (agora a versão barata), `Lixao4R.lixao`, `Obras4R.garagem`, `garagemNoVolume`,
  `heliponto`, `cabine` e `pistaDeSkate`, `PostosDeSaude.salas` e `caraEm`, os `lotesVazios()` das plantas, `Industria4R.tombador`,
  `Metro4R.autoDeLinha` e `Malha4R.daMina`. A chave é a `RegraDa4R`: na regra de antes, as digitais de antes saem exatas (as provas de
  antes das Ruínas, da decoração e do Carros e as duas de digitais do `Frente4ATest` embrulhadas na regra de antes); com ela, as provas
  do limite (`Frente4RTest`, `Militar4RTest`, `Industria4RTest`: 1.847 células mudaram, todas da 4R; `Mina4RTest`;
  `FrotaSemAQuedaTest.comA4RSoMudamAsRuasDasValas`); o plano do metrô não muda. O build da junção com a 4A achou 4 falhas, consertadas (o
  limite da 3D com a lixeira da 4A no parque, 2 digitais do `VariacoesTest`, o custo). O build final (`748e0251`, 02:44–03:15 de
  13/11/2026): 1.183 casos em 207 classes e 1 falha de tempo, o `QuedasNaMetropoleTest.oCusto` (312,5 ms sob a carga do build inteiro,
  contra a trava de 300; antes das reservas baratas, 421,9), que passa sozinho com a máquina livre (265,6 e 203,1 ms), com a 1ª conta
  igual com e sem a 4R (a soma de 115 quedas, 19.781 contra 19.500 ms): vale a regra da lista §7.1 (o teste de tempo que cai carregado
  roda sozinho), e a trava fica em 300. O merge `2478ac8c` não pediu outro build: o main só andou em docs e nos roteiros `d3-4a_k` e
  `_l`, e a junção de ensaio não teve conflito. As rodadas: `d3-4r` a `d3-4r_h` (nove, cada uma com "criando o mundo", nenhum erro de
  modelo). O julgamento achou e consertou a UV fora do quadro (o roxo e preto nas folhas da porta giratória: 152 modelos com a UV
  explícita, e o gerador recusa a de fora), a pilha de cones tombada e o frade rolado enterrados no modelo, o sinal de aviso que não
  nascia (a construção a até raio + 1000), o tombador dentro do galpão e a Frota que pagava a 4R da cidade inteira. A revisão do
  integrador devolveu à mesma agente a vitrine, que saiu de longe (as 26 fotos das fileiras inteiras, minúsculas; refeita de perto: 124
  fotos a 3 blocos, na altura dos olhos), a pipa na árvore, que não aparecia (agora do lado dela), e o terceiro trilho (a legenda sem a
  tábua amarela que a foto não mostra). Sem foto no mundo, só na vitrine: a pista de obstáculos, o pórtico caído, as macas, o extintor
  dos tanques, o tombador erguido e o torto, a caçamba, o auto de linha e o sinal caído (não achados a até 32.000 blocos de duas origens:
  as bases e as minas dependem do terreno), e o tapume do lote (o enquadramento falhou). As pranchas: `docs/design/fotos/decoracao3-4r/`
  (19 pranchas, 163 fotos). Saíram duas lições novas ([[../../../aprendizados/a-uv-fora-do-quadro-le-o-vizinho]] e
  [[../../../aprendizados/a-peca-no-save-e-nada-na-foto]]) e casos em sete ([[../../../aprendizados/comando-do-roteiro-so-envia]],
  [[../../../aprendizados/um-zero-na-medida-e-defeito]], [[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]],
  [[../../../aprendizados/quem-le-o-desenho-muda-junto]], [[../../../aprendizados/o-detalhe-de-todos-vira-padrao]],
  [[../../../aprendizados/o-nada-do-volume-tambem-e-ar]] e [[../../../aprendizados/a-conta-nao-e-o-mundo]]). Ficaram de fora, por tempo e
  cota, 5 cortes: o portão sanfonado nas lojas e farmácias, a banca tombada e a da praça seca das torres, o degrau entre os lotes, a
  correia nos silos e no alto-forno e a porta do paiol. Fora da 4R, para a autoauditoria: 106 modelos de outras frentes com a mesma UV
  fora do quadro (a banca de jornal 36, a caçamba de entulho 30, a correia ~21, a defensa metálica 8, a máquina de bilhetes 4), que podem
  mostrar roxo e preto. Anotado, não perguntado (o dono, 01/11/2026: o medido vale): o limite de lixões na pior caminhada foi de 1 para 2
  (o medido), e o tombador está em 36% dos lotes de grãos (a lista, 40%). Já respondidas com "seguir como está": o posto no lote vazio,
  no muro ou na casa térrea da cruz (a metrópole com a queda fica sem posto), o consultório do posto é o da 2S, a cabine tombada fica de
  fora, o parque segue sem quadra. Para o dono ver nas pranchas: o posto de saúde com o letreiro e a cruz, a porta giratória, a garagem e
  a desabada, a vala e o lixão.
- **A onda 4, a frente 4S (12 e 13/11/2026, feita no ramo `worktree-agent-a0e230bbeed24baa4`, do main `a5e4e3a6`: os WIP 1 a 6, de
  `4f9213b3` a `7269f003`; as junções do main `d653734d` (o `f49e4e07`), `86a3ce6e` (a 4R, o `2478ac8c`) e `ef783322` (o `bb66af6f`); o
  merge e as pranchas são do integrador):** a saúde, a polícia, os bombeiros e o presídio por dentro, e o posto de saúde por dentro. As
  30 linhas da §3.1, da §3.2 e da §3.4 (27 blocos novos e as variantes novas da grade e da porta da cela, da mesa com a máquina de
  escrever, da cadeira de rodas dobrada, do leito de UTI, do soro com as bombas e do carrinho com o desfibrilador), medidas na amostra de
  1.290 prédios: o armário de provas (a SALA_DE_PROVAS em 65% das delegacias de 2 andares, o armário em 87% delas), o espelho falso (59%
  dos interrogatórios), o canto da identificação (35% das delegacias), a máquina de costura (a OFICINA_DE_COSTURA em 45% das oficinas), a
  grade e a porta da cela arrombadas trocadas no lugar, a máquina de escrever (o CARTORIO em 60%), a bandeja da cela (29%), o suporte de
  EPR (24% das garagens do quartel), o abrigo de mangueira (de 12 a 32% dos públicos e do comércio, 47% das estações do metrô, 39% dos
  galpões da indústria), a mangueira estendida (37% das garagens) e as 20 linhas da saúde (o aparelho de raio-x em 75% das salas, a
  lavadora em 71% das lavanderias, a câmara fria em 62% dos necrotérios, o leito de UTI em 78% das UTIs, o corrimão em 60% dos
  corredores). Os cortes da 2S e da 2A viraram cômodos: o RAIO_X, a LAVANDERIA_HOSPITALAR e o NECROTERIO no hospital, a SALA_DE_PROVAS e
  o CARTORIO na delegacia de 2 andares, a OFICINA_DE_COSTURA e a LAVANDERIA_DO_PRESIDIO no presídio. Depois que a 4R entrou, o POSTO DE
  SAÚDE POR DENTRO (o `Saude4S.posto`): as salas que a 4R desenha vazias, refeitas com o sorteio da 4S (a espera com a recepção de hoje,
  o porta-prontuários e a TV; a sala de vacina com a geladeira; a de curativo com o carrinho, a maca e o soro; a odontologia com a
  cadeira de dentista e as 6 variantes dela; a farmácia básica com as prateleiras; a lixeira de pedal em todas; em 160 postos, a peça que
  define está em 62 a 75% das salas, e 1.406 móveis de antes ficam no lugar), e o consultório com a receita da 2S (a decisão da 4S,
  aceita pelo integrador). A chave é a `RegraDa4S`: na regra de antes, as digitais do main saem exatas (os 20 tipos, o terminal
  `0xAA68689FFE563B60L`, o presídio `0xA2167B67C016EB61L`); com ela, mudam só os lugares dela, com a prova do limite (33.279 móveis de
  antes no lugar e 142 trocados no lugar). As provas das frentes de antes ganharam a regra de antes da 4S junto com o embrulho da 4R (a
  regra de antes desliga as duas), e as provas de digitais da 4S rodam também na regra de antes da 4R. Nada flutuando: o `Presos4STest`
  prova 393 modelos. A passada de juiz refez a mangueira meio enrolada (o rolo vermelho de outra textura virou a espiral da lona), as
  radiografias (as costelas que liam como escada, a mão e o joelho como letras: agora com a carne em volta), a balança que fazia uma
  cruz, as fotos de cima que saíam como o chão visto do teto (agora de 3/4), o leito de UTI em 84% (agora a UTI sorteia antes: 78%) e o
  abrigo em quase toda estação (agora por estação: 47%). O build final do ramo (`ef783322`, com o main `bb66af6f`, das 05:59 às 07:07 de
  13/11/2026; ele sobreviveu à queda da sessão das ~06:00): 1.195 casos em 210 classes, nenhuma falha (o `oCusto` passou sob a carga); o
  executor do dev em 2.560 MB. O merge `01248b90` não pediu outro build. As rodadas: `d3-4s` (a vitrine) e `_b` a `_g`, com 148 fotos e,
  depois do posto, 18 novas: as salas do posto, a cadeira de dentista no mundo, o abrigo com o acionador inteiro e a lavanderia do
  presídio de perto, as duas que a revisão do integrador tinha pedido de novo. As pranchas: `docs/design/fotos/decoracao3-4s/` (20
  pranchas, 164 fotos; a foto repetida da cadeira com o refletor saiu). Nenhuma lição nova (seguem 68) e casos em quatro
  ([[../../../aprendizados/a-foto-de-dentro-pede-a-visao-noturna]], [[../../../aprendizados/o-lugar-da-ficha-e-o-denominador]],
  [[../../../aprendizados/o-icone-pequeno-engana]] e [[../../../aprendizados/a-busca-larga-ve-so-o-meio]]). Ficaram de fora a curva e o T
  da faixa-guia (a curva entra na porta, que a 2S deixa sem faixa de propósito), a mangueira "na rua" (a decoração não decora a rua) e a
  geladeira de vacinas como o guardado da farmácia (mudaria o loot); sem foto no mundo, só na vitrine: o saco aberto com o esqueleto, o
  conjunto de EPR caído e a prancha solta. Os pontos fracos: a bandeja de pé lê como uma placa cinza, a foto dos lavabos emendados mostra
  uma pia só, o filme do joelho ainda lê como um H de longe e, na espera do posto, o entulho esconde as cadeiras. Para o dono (todas
  "seguir como está"): a chance de 78% do que define o cômodo (com poucas salas na amostra, de 57 a 92%), a faixa-guia na porta, a
  mangueira na rua, a geladeira de vacinas como loot e o abrigo em 47% das estações.
- **A onda 4, a frente 4C, a 2ª parte (10 a 13/11/2026, no mesmo ramo `worktree-agent-ac177d8df3ae58e99` e com o mesmo agente da 1ª
  parte: os WIP 1 a 6, de `258d34a7` a `664723e3`; as junções do main `bb66af6f` (a 4A e a 4R) e `40ff79cd` (a 4S, o main `5d41acfa`);
  parada quando o PC desligou, de 11/11 ~01:12 a 12/11 ~19:45, e interrompida pela queda da sessão das ~06:00 de 13/11; o merge e as
  pranchas são do integrador):** o articulado, os cortes das frentes de antes e as 5 linhas que dependem da 4R, atrás da `RegraDa4C2`
  (ativa só com a `RegraDa4C`; a prova da regra de antes em 9.912 chunks: nada de antes muda além das trocas da 2ª parte). O ÔNIBUS
  ARTICULADO (as duas caixas e a sanfona; 0,49 por 10 km de rua, em 8,7% dos ônibus aptos: abaixo da regra do raro, porque subir passaria
  do teto de 0,5 por 10 km), a bicicleta da praça (23% das praças) e a rede do caminhoneiro debaixo do caminhão-baú (0,28 por 10 km). 17
  dos 20 cortes: a picape do saque no rombo da cerca da indústria (com o rolo de cabo de três voltas), a bicicleta da frota presa na doca
  da estação (27% das estações), as depenadas, os patinetes da zona e a largada, o caminhão de lixo na rampa do aterro (52% dos aterros),
  a viatura atrás do carro-forte arrombado (7 de 10), a van do socorro com o armário aberto (1 de 3; a van sem maca não, porque a maca é
  um cubo fixo do modelo), a porta do xadrez arrancada no chão, o carrinho de bordo meio enterrado (45% dos que caem na areia), a
  ambulância de caixa na rua (25%), os tambores no carro de treino (36%), a carreta tombada, a mesa e a cadeira do atendimento largado (a
  mesa em 5 de 11 cenas), as motos de resgate e de trânsito (19% e 24%), a pilha de patinetes, o patinete no patamar de CIMA do acesso do
  metrô (o de baixo saiu: a 3I põe o lixo lá), o fora de estrada nos cavaletes da oficina da mina (39% das oficinas) e o carro batido no
  hidrante (246 carros; nenhum na metrópole com a queda); e, na última rodada, o patinete encostado no poste ou na lixeira (29 dos 111
  que têm a coisa ao lado), a mala rachada (13% das rígidas) e o estojo de violão (9% das bolsas). AS 5 LINHAS DA 4R: o carro da fila em
  cima da fita de pregos (146 cenas nas 309 fitas, 0,25 por 10 km; todo carro em cima da fita fica com as quatro rodas no aro), o auto de
  linha parado no túnel do metrô (um tipo novo, o `AUTO_DE_LINHA_DO_METRO`, nas 19 marcas da 4R), o helicóptero de resgate no heliponto
  (25%), o carro e a bicicleta na garagem da casa (30% e 25%; o carro amassado em 62% das garagens desabadas, acima do teto de 60% do
  raro: anotado como medido) e as carcaças do lixão da vila (71%, o que define o lixão; a carroça de catador sem roda em 29%). O
  `Lixao4R.SAL` ficou público nas Ruínas: o Carros tinha uma cópia do número, e o `SaisTest` acusava o sal repetido. O build final
  (07:50–08:45 de 13/11/2026, a junção com a 4A, a 4R e a 4S): 1.233 casos em 221 classes, nenhuma falha; o executor do Carros a 6.144 MB
  com o `forkEvery` de 40 (caía sem memória com 3.584 e 4.608). O merge `0024c3b3` não pediu outro build: o ramo tinha o main de agora.
  As rodadas `d3-4c2_a` a `_i` (109 fotos em 12 pranchas; 58 inválidas fora). A revisão do integrador devolveu a porta do xadrez (de cima
  não aparecia), o caminhão na rampa (longe), a van com o armário (escura por dentro: ficou assim) e o rolo de cabo (as fotos eram de
  antes do conserto); sem foto no mundo, a bicicleta da garagem (as garagens achadas eram fechadas e escuras). As pranchas:
  `docs/design/fotos/decoracao3-4c2/` (12 pranchas, 109 fotos). Saíram três lições novas
  ([[../../../aprendizados/a-decoracao-que-o-carros-nao-ve]], [[../../../aprendizados/o-marco-de-altura-zero-e-o-piso]] e
  [[../../../aprendizados/o-acrescimo-vem-depois-de-todos]]: 71) e um caso em
  [[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]]. Ficaram de fora o triciclo do ambulante (falta um contrato entre
  a decoração e o Carros), a van sem maca, a empilhadeira do dominó e o vagão ao lado do abrigo (da 3I: faltam contas puras nas Ruínas),
  as variações do articulado e os amassados do fora de estrada (mudariam o tombado de antes). A medida que o integrador pediu: o
  carro-forte arrombado da 3C nasce em 5 das 37 cenas no pedaço da rodovia que não é construído (13,5%; o mundo os põe), um defeito da 3C
  para a autoauditoria. Também para a autoauditoria, achados fora da 4C: o terceiro trilho da 4R 2 px acima do trilho de fora em 49 das
  1.651 peças; o buraco debaixo de 18 carros da fita (o laço central do `Estacionar`, de antes); o para-choque 1,5 a 2 px dentro do chão
  sem as rodas (o `frenteSemChao` só trata a frente reta); a carroça "descansando" da 3C 0,9 a 2,2 px acima do chão; o texto do `/dd
  veiculos2c ir mala_rigida`. Para o dono: a cor da doca (o doc da 2R diz que a estação tem a cor dos patinetes da cidade, mas o código
  usa paletas diferentes; a frota da doca ficou na cor da estação), as bicicletas da doca com a frente erguida a 26° até a trava (74%
  delas), o articulado em 8,7% e o auto de linha do metrô como tipo novo (e não o da ferrovia).
- **A onda 4, a frente 4D (13/11/2026, feita no ramo `worktree-agent-a1b77bda63568e9ec`, do main `4064f4c2`, com a onda 4 inteira menos
  ela: os commits de `93a7888c` a `5bc8252a`; o pedido montado por um workflow com o crítico; o merge e as pranchas são do integrador):**
  a última frente da decoração parte 3. O comércio, o escritório e o banco, a casa e a garagem, a praça, a escola, a igreja e a estação
  por dentro: as 22 linhas e 23 blocos novos (`lab/decoracao3_4d.py`), com as variantes novas do carrinho de compras, do balcão e da
  latinha; a classe `Interiores4D` (os ganchos), o `Comercio4D`, o `Escritorio4D`, a `Casa4D`, a `Praca4D`, a `Rua4D` e os `Cortes4D`,
  atrás da `RegraDa4D`. Medido no `Frente4DTest` em 2.570 prédios (o cômodo da ficha como denominador; entre colchetes, a lista): a fila
  de carrinhos encaixados em 44% dos mercados [45%], o trilho de ganchos em 74% dos açougues [70%], o expositor de pães em 72% das
  padarias [78%], o carrinho de assadeiras em 43% das padarias [60%], as latas de tinta em 74% das lojas de material [75%], a bancada de
  inox, a coifa (presa na parede: 130 de 164 fogões têm em cima um telhado que não segura o pendurado), a garapeira em 47% das feiras
  [50%], a chopeira em 32% dos bares [35%], a máquina de café, as roupas no chão, a persiana (7% dos escritórios), as caixas de arquivo,
  o cofre (um por prédio: 61 em 800), o forro caído e o pendurado, o computador no chão, a gaveta arrancada, os cacos de louça, a mesa de
  pingue-pongue (27% das praças e 31% das quadras), o confessionário (18% das igrejas [40%]), o velário com a fuligem (27% [55%]), os
  pneus pintados enterrados e a balança decimal na estação (22% das plataformas). As partes da 4D nas linhas divididas: a garagem da casa
  mobiliada sem o carro (90 garagens, 26 com o carro da 4C; a tralha só nasce sem ele), os miúdos da obra parada (7 valas e 3 tapumes; os
  sacos de cimento junto de 8 caçambas) e o skate largado na pista (11) e no quarto (4%). Os cortes 1 a 6 e 8 a 11: os miúdos dentro dos
  cômodos, a lata de conserva, a porta-pallet desabada, o torno na mecânica, o lixo no térreo aberto das torres e dos shoppings, o
  ambulante no patamar de cima dos acessos do metrô da praça (19% [20%], pela base 10 da 1R), o carrinho de mão na garagem, o bota-fora
  grande nos lotes vazios e a cabine da polícia por dentro (a cara nova BASE_COMUNITARIA; a central de rádio em 32% [50%]). A chave é a
  `RegraDa4D`: na regra de antes, as digitais do main saem exatas; com ela, mudam só 24 tipos, com a prova do limite (72.521 móveis de
  antes no lugar, 89 trocados só na variante, 115 trocados por outro bloco, nenhum cômodo de antes refeito). Nada flutuando: o
  `Presos4DTest` prova 341 modelos. O build final do ramo (15:39–15:57 de 13/11/2026; o 1º, das 13:01 às 14:01, também passou): 1.251
  casos em 224 classes, nenhuma falha. O ramo tinha o main de agora: o merge `0b0ca606` não pediu outro build. As rodadas `d3-4d` a
  `d3-4d_i` (241 fotos, 175 legendas: 67 da vitrine e 108 do mundo). A passada de juiz refez o cabide (lia como pistola), o gabinete do
  computador, a máquina de café (lia como micro-ondas), a balança (a haste comprida lia como forca), o confessionário de costas na
  vitrine e a câmera do `/dd decoracao4d`, que agora anda no piso. A revisão do integrador aprovou as fotos (nenhum cubo roxo, nada
  flutuando; a cortina roxa do confessionário é a textura); fracas: o expositor tombado de frente, o velário e o expositor tombados no
  mundo, os ganchos no chão pequenos, a balança tombada da plataforma com o beiral do telhado no quadro, e um quadrado lilás perto da
  câmera em duas fotos (não vem dos modelos; para a autoauditoria). A garapeira tombada só na vitrine (não se achou no jogo a até 32.000
  blocos). As pranchas: `docs/design/fotos/decoracao3-4d/` (19 pranchas, 175 fotos). As duas lições que a 4D propôs viraram casos de lições que já existem
  ([[../../../aprendizados/a-uv-fora-do-quadro-le-o-vizinho]], com o limite corrigido: o elemento DENTRO do bloco também recorta a
  textura; e [[../../../aprendizados/o-icone-pequeno-engana]], o que deita no chão se lê pela silhueta), mais um caso em
  [[../../../aprendizados/a-foto-de-dentro-pede-a-visao-noturna]]. Ficaram para depois: o corte 7 (as bandeirinhas na rua da vila, que
  pedem um cordão na diagonal, um desenho novo) e os extras 12 e 13. Abaixo da lista, anotados como medidos: a persiana, o forro
  pendurado, a fuligem (8% [40%]), o cofre no depósito e na vendinha, o confessionário, o velário e a central de rádio na cabine. Para o
  dono (as duas versões, "seguir como está"): a rede do caminhoneiro (o doc 14 e a ficha CO 38 a querem no restaurante do posto
  CAMINHONEIRO, que hoje sai como vendinha; a 4C a pôs debaixo do caminhão-baú, em 6%), a cabine (a lista diz PLANTAO, que no código é o
  plantão do quartel; ficou a cara BASE_COMUNITARIA), a balança só no ESCRITORIO da estação (a ficha LA 10 pede também o depósito do
  mercado e a feira) e o que só a ficha pedia (os cantos do mercado, a gaveta da registradora, o skate na calçada).
- **A autoauditoria final da decoração parte 3 (13 e 14/11/2026, feita no ramo `worktree-agent-a83742982c4150738`, do main `1932658c`,
  com a lista inteira: os commits de `ed533dde` a `cf124fc9` e, depois da volta do integrador, de `6c06a98e` a `270c07fd` e, na última
  passada, de `65944b4c` a `6e662a5f`; o merge, a revisão independente, as pranchas e a memória são do integrador):** o medidor cheio, os
  11 consertos que as frentes mandaram e a lista para o dono. O MEDIDOR: a `decoracao3_dentro` cobre a parte 3 inteira em todo prédio que
  o mundo mobília, e seis fontes novas (`decoracao3_base`, `_metro`, `_rua`, `_industria`, `ruinas3`, `veiculos3_ondas`); como a base, a
  indústria e o metrô ficam longe das rodovias (nenhum a até 64 blocos nas 60 caminhadas), o `CensoDaParte3` os conta no mundo inteiro
  dos dois sais (35 bases, 82 distritos, 90 metrôs), cômodo a cômodo. O `Relatorio.parte3` e o `censoDaParte3` conferem os tetos da §7.1
  (até 60%; até 80% o que define o cômodo, a lista `DEFINEM`; a folga da amostra, nos ambientes com 20 cômodos ou mais), o λ das cenas
  (0,5 com a folga de 3 desvios, 0,774 nas 60 caminhadas, e o bota-fora na catraca do medido, 0,40), a complementaridade e as repetições.
  A medida final, com os consertos ligados no dev: 124 checagens, todas passam (a ficha idêntica 0; o gêmeo 0,122; o bota-fora 0,383; a
  obra parada, 20 distintas de 26, repetição 0). OS TETOS, atrás da `RegraDaAutoauditoria` (a prova no `AutoauditoriaDecoracaoTest`: em
  3.080 prédios e 27.355 cômodos só mudam os cômodos dos tetos e os da mesa do delegado; na indústria, só o vestiário e o laboratório da
  entrada): a maca em 79% dos consultórios (era 89%), a mesa cirúrgica em 70% dos centros cirúrgicos (98%), a régua de gases em 42% das
  UTIs (79%), as bancadas em 80% dos laboratórios (todos), a mesa chumbada em 79% dos interrogatórios (todos; sem ela, as cadeiras
  soltas), a maca em 57% das salas de curativo (79%), as estantes em 59% dos coretos (67%), o tanque em 0,78 das áreas de serviço (0,85),
  o EPI de prontidão em 58% das garagens dos bombeiros (76%: o cabideiro e os kits eram dois sorteios do mesmo bloco), os bancos em 76%
  dos vestiários da indústria (todos) e o bota-fora grande da 4D de 0,01 a 0,004 por lote (com o da calçada da 3I, a mesma cena, dava
  0,70 por caminhada; agora 0,38). A COMPLEMENTARIDADE: a mesa do delegado só no cômodo que ainda é da delegacia, a cadeira do chefe só
  no que ainda é escritório, o forro caído fora do cômodo do teto caído. As catracas do caminhão de lixo subiram ao medido (0,567 por
  caminhada, 0,500 longe da caçamba; a bisseção achou a 2R e a 3R, um caminhão cada). OS 11 DA PARTE B: a UV dentro do quadro (B.1: os
  106 modelos com mais de 1 px fora e os 240 com algum pedaço fora foram a 0; só a `uv` de 2.046 faces mudou, e os geradores das Ruínas
  recusam a de fora), o carro-forte arrombado só no pedaço de pé da rodovia (B.2: 3 das 19 cenas saem; nenhuma das 16 que ficam num
  lote), a pega da carroça descansando no chão (B.3: a junta a -18,14°, também a da reserva, 99 das 811 do mundo de teste, e a da
  vitrine), o para-choque do sem rodas (B.4: a leve vira a nada e a quina a parede nos 7 tipos, também no apreendido do pátio da
  delegacia e no batido na defensa; pelo mundo, nenhum desenho abaixo do fundo), o terceiro trilho no nível da via e do lado de FORA do
  trilho dela (B.5: estava afundado 12 a 14 px em 1.012 das 1.651 peças; no nível, a tábua subia para cima do trilho de fora e travava o
  auto de linha em 5 das 19 marcas; do lado de fora, a 13 px do eixo, os 19 ficam na marca, todos no deslize 0; atrás das regras de antes
  das Ruínas e do Carros), a fita inteira debaixo do carro (B.6: a conta pura `Estacionar.celulasDoCarro`; o carro baixo com a célula de
  cima ocupada fica com o bloco do meio de antes, nenhum sem o desenho), o texto da mala rígida (B.7), a memória dos testes do Carros
  (B.8: a `EsquecerDepoisDaClasse` solta os mapas estáticos, mas o vazamento principal são os objetos do mundo das Ruínas; os 6.144 MB e
  o `forkEvery` ficam, e achar quem segura pede um heap dump), a tabela do lab (B.9), o quadrado lilás das fotos da 4D (B.10: a cinza
  `WHITE_ASH` do Atmosfera, nenhuma textura falta) e o λ do bota-fora (B.11). AS DIGITAIS: nenhuma constante de antes mudou; as provas de
  antes rodam na regra de antes da autoauditoria (a decoração pelo `@BeforeEach`; o Carros por uma extensão que agora só vale no pacote
  dele). A REVISÃO INDEPENDENTE do integrador (só leitura, um cético por achado) confirmou 9 problemas na 1ª versão (`cf124fc9`), e todos
  voltaram à mesma agente: o mais grave, a extensão da regra de antes do Carros vazava pelo classpath para os testes do dev, e o medidor
  media o Carros sem os consertos com o build verde; os outros: a B.6 que deixava o carro baixo sem o bloco do meio, o mínimo do
  bota-fora fora da taxa do jogo, a B.5 sem regra de antes e com o auto de linha fora de 5 marcas, a B.3 e a B.4 sem os caminhos de
  reserva, o EPI em 93%, a folga do λ sem catraca e a assinatura da obra parada afinada sem declarar. A reverificação (só leitura)
  conferiu os 9 consertos e achou miudezas para uma última passada da mesma agente: uma exceção do `AutoauditoriaDecoracaoTest` mais
  larga que a declarada, travas de sensibilidade que faltam, quatro textos dos docs 05, 09 e 11 que não batem com o código ou com os
  logs, e quatro detalhes visuais no terceiro trilho (o meio do bloco na rampa de descida 2 px baixo, os isoladores que piscam com os
  dormentes, a tábua caída escondida no lastro, a tábua encostada no truque do vagão). A ÚLTIMA PASSADA (14/11/2026, de ~01:50 a ~05:35,
  a mesma agente, no mesmo ramo com o main) consertou todas: a exceção do sorteio do prédio ficou estreita (só o cômodo da receita de
  sempre, com a receita de base mudada, depois de um cômodo de base do mesmo ambiente sem a peça; o teste afirma a contagem: os
  consultórios dos postos de saúde, 10 com a maca e 1 sem ela antes e depois), e o cômodo do mesmo dado sem a peça antes e depois sai
  igual; as travas de sensibilidade (a defensa, a B.6 com o alto, o baixo e o trilho, a indústria) e a do valor de partida das três
  regras (o `ValorDePartidaDasRegrasTest`, fora do alcance da extensão); o Carros lê a regra dele também no terceiro trilho; o
  `Metro4R.nivel` com a meia rampa sem o sinal (no meio do bloco, 1.400 das 1.651 peças no desenho e as outras a 0,5 px, o
  arredondamento; o teste trava em 0,5); os isoladores 0,5 px acima dos dormentes, a tábua deitada no trilho (1 px abaixo da corda do
  truque no plano) e a tábua caída fora da laje (80 modelos, a UV dentro do quadro), e o auto de linha conferindo o cubo em pedaços de
  até 4 px (com o nível certo, o envelope do painel inclinado achava o isolador; os 19 seguem na marca); a medida do pátio de apreensão
  (50 pátios: nenhum andou) e a do EPI nas garagens do medidor (212: 126 com o bloco; na regra de antes, 155); os textos dos docs 05, 09,
  11 e 14. A medida cheia de novo (o mundo mudou) deu as mesmas 124 checagens, linha a linha. O build final pela vaga (00:03–01:08 de
  14/11/2026): 1.266 casos em 226 classes, nenhuma falha (o 1º, da 1ª versão, deu 10 falhas no Carros, consertadas). Depois da última
  passada, o build inteiro pela vaga (03:05–04:21 de 14/11/2026): 1.269 casos em 228 classes e 1 falha de tempo, o
  `QuedasNaMetropoleTest.oCusto` (312,5 ms sob a carga do build, contra a trava de 300), que passa sozinho (250,0 ms; a regra §7.1); o
  Carros de novo pela vaga, com os outros módulos em dia (04:29–05:29): nenhuma falha (no total, 1.269 casos em 228 classes, 0 falhas). O
  ramo tinha o main de agora: o merge `712d2afc` não pediu outro build, nem o da última passada, `9149e545`. As rodadas `d3-aa-antes` a
  `_f` e `d3-aa-depois` a `_c`; as pranchas: `docs/design/fotos/decoracao3-autoauditoria/` (14 pranchas, 95 fotos, de antes e depois).
  Saíram três lições novas ([[../../../aprendizados/a-caminhada-nao-ve-o-lugar-raro]],
  [[../../../aprendizados/o-recurso-de-teste-vaza-pelo-classpath]] e [[../../../aprendizados/o-sorteio-do-predio-e-um-so]]; e, na última
  passada, [[../../../aprendizados/o-envelope-do-cubo-inclinado-e-maior-que-o-cubo]]: 75) e casos em quatro
  ([[../../../aprendizados/o-lugar-da-ficha-e-o-denominador]], [[../../../aprendizados/a-uv-fora-do-quadro-le-o-vizinho]],
  [[../../../aprendizados/um-zero-na-medida-e-defeito]] e [[../../../aprendizados/a-peca-no-save-e-nada-na-foto]]; e, na última passada,
  [[../../../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]], [[../../../aprendizados/duas-faces-no-mesmo-plano-piscam]],
  [[../../../aprendizados/quem-le-o-desenho-muda-junto]] e [[../../../aprendizados/o-sorteio-do-predio-e-um-so]]). PARA O DONO, sem
  consertar (a lista inteira, com o custo de cada um, na memória `autoauditoria-final-feita`): os cortes que pedem contratos entre os
  mods (o triciclo do ambulante, a empilhadeira do dominó, o vagão ao lado do abrigo, a van sem maca, a mina por dentro e o laboratório
  da mina), as variações do articulado e os amassados do fora de estrada, o varal e a lona do abrigo no metrô, o guarda-chuva na chuva
  ácida e a sacola no cano, o monitor de pedestal e o de parede, os 5 cortes da 4R, as bandeirinhas da 4D, a faixa-guia, a mangueira na
  rua e a geladeira como loot; as divergências (a cor da doca, a rede do caminhoneiro, a cabine, o EPI pela ficha ou pela lista, os pares
  do `MESMA_COISA`, o mundo da conta do dev contra o do jogo); o teto das cenas (0,5 estrito ou com a folga) e as catracas do caminhão de
  lixo.
- **As fotos (do integrador, uma rodada por vez, com a máquina livre):** desde 25/10/2026, o `d3-conserto` (`teste_d3_conserto`: o metrô,
  o aeroporto por dentro, a esteira, o carro partido, a mina grande e as quatro minas de arranjos diferentes, de cima) refaz as 5 que
  falharam; os 5 roteiros da onda, cada um no seu mundo novo, a semente 20261003:
  `d3-mineradora` (`teste_d3_1m`), `d3-cidade` (`teste_d3_1r`), `d3-veiculos` (`teste_d3_1c`), `d3-fora` (`teste_d3_1f`) e `d3-dentro`
  (`teste_d3_1d`); a foto só prova com "[roteiro] criando o mundo" no log; a rodada repetida usa o sufixo (`_b`, `_c`). O `d3-onda1` que o plano reservou não foi escrito: a costura aparece nos 5 (o check-in e a esteira no `d3-dentro`, o armário aberto no `d3-fora`, a gôndola e o fora de estrada na mina no `d3-veiculos`, que só acha o caminhão com a mina da 1M).

- **Feito (17/10/2026):** a etapa 1 (o inventário), a etapa 2 (as ideias de 8 equipes, 320 candidatos), a etapa 3 (o julgamento da rodada 1:
  289 aceitos) e a etapa 4 (a lista executável e a auditoria). A meta de 100 saiu da rodada 1 (279 decorações aceitas fora as capacidades);
  não houve rodada 2.
- **Antes de executar** (na próxima janela da máquina):
  1. o dono aprova o custo, onda a onda: até a onda 1 com a fase 0, ~7,8 M de tokens e ~12 a 15 h; tudo, ~28 M e ~45 a 55 h (a [[lista]] §6);
  2. o dono responde às 13 perguntas (a [[lista]] §5): cada uma tem um padrão, menos a 7 (a cela do presídio), que espera a resposta;
  3. a fase 0: o plano no código (o registro dos nomes, dos sais, dos canais, dos comandos e dos mundos; os contratos; as digitais e as provas;
     os ganchos da reserva) e a crítica;
  4. a reserva da onda 1, com o hash anotado aqui.
- **A base da onda 1** (o hash da reserva): **`97ee1c7b`** (o ramo `d3/reserva`, 18/10/2026): os ids, os ambientes, os ganchos e os
  contratos vazios ([[plano-onda1]] §5); o build inteiro pelo script de vaga compilou os 7 mods e passou 577 dos 578 testes com as digitais
  de antes iguais; o 578º, o `QuedaNaMetropoleTest.oCusto` (um dos que afirmam tempo), falhou com a máquina carregada e passou sozinho. O
  worktree de cada frente sai deste commit.

## A ordem de leitura

1. **Este arquivo.**
2. **[[plano-onda1]]: a onda 1.** Para o agente de uma frente dela: as seções 1 a 3 e a da frente (a 4).
3. **[[lista]]: o que fazer.** Para o agente de uma frente, o mínimo: o "Como ler" do começo; as linhas da sua frente (procure o código dela
   em negrito, por exemplo **2S**) nas áreas da seção 3, e as bases que elas pedem; a seção 4 (os desenhos compartilhados); a 5 (as perguntas
   que tocam os seus itens); a 7 (as regras, as famílias de arquivo, a sua onda e os arquivos quentes).
4. **A ficha de cada item** na equipe dela (o `[EM 1]` da linha leva ao arquivo e ao número): a forma, as medidas e as dependências que a
   lista resume.
5. **[[julgamento-1]]:** o porquê de cada veredito; o que o juiz conferiu no código; as capacidades que vários itens pedem; os desenhos de
   hoje que mudam; os nomes de ambiente que colidem; as perguntas; as lacunas que ficaram.
6. **[[inventario]]:** o que já existe (a régua do "novo") e as regras firmes.
7. **[[auditoria]]:** como se chegou ao número e o que ele quer dizer.

## Os arquivos

| arquivo | o quê | estado em 17/10/2026 |
|---|---|---|
| [[LEIA]] | esta porta | feito |
| [[plano-onda1]] | a fase 0 enxuta da onda 1: as regras, o registro único, os contratos, as 5 frentes, o que a reserva pôs no código e o que divergiu | feito (18/10/2026) |
| [[lista]] | a lista executável (com as respostas do dono de 18/10/2026): as 10 pendências da variação e os 4 acréscimos do dono, os 289 aceitos por área e por tipo, as 11 bases, os desenhos compartilhados, as perguntas com o padrão, a estimativa e a execução em 4 ondas com os donos dos arquivos | **pronta**; a onda 1 riscada (18/10/2026), a 2B, a 2R e a 2C (30/10/2026), a 2S e a 2A (31/10/2026: a onda 2 inteira), a 3O, a 3R e a 3C (31/10/2026) |
| [[auditoria]] | o sistema de auditoria e o resultado da rodada 1 (os números, os motivos, se secou, a meta) | feito |
| [[julgamento-1]] | o veredito do juiz para os 320 candidatos | feito |
| [[inventario]] | tudo o que já existe no jogo em 17/10/2026, as regras e as lacunas | feito |
| [[ideias-emergencia]] | 40 ideias: os bombeiros e a polícia | feito |
| [[ideias-militar]] | 40 ideias: os militares e as bases | feito |
| [[ideias-saude]] | 40 ideias: a farmácia, o hospital e o posto de saúde | feito |
| [[ideias-aeroporto]] | 40 ideias: o terminal, o pátio e o hangar | feito |
| [[ideias-industria_mineracao]] | 40 ideias: a indústria por dentro e a mineradora | feito |
| [[ideias-rua_mobilidade]] | 40 ideias: o lixo de verdade, a mobilidade, o ponto, o metrô, as calçadas e as praças | feito |
| [[ideias-comercio_casa]] | 40 ideias: o mercado e o saque, o açougue e a padaria, as lojas, o bar, o escritório e a casa | feito |
| [[ideias-lacunas]] | 40 ideias: o que as outras equipes não cobriam (a obra parada, a energia, a ferrovia, o aterro, a rodovia, o banco, a feira, a escola, a igreja, o presídio) | feito |

## Os números

320 candidatos (8 equipes × 40) → **289 aceitos** (279 decorações e 10 capacidades), 24 fundidos num aceito, 7 rejeitados por pouco valor;
nenhum por já existir, por alucinação ou por quebrar regra. A lista: **314 linhas a riscar** (195 riscadas: a onda 1, 18/10/2026, a 2B, a 2R e a 2C, 30/10/2026, a 2S, a 2A, a 3O, a 3R e a 3C, 31/10/2026, a 3I, 05/11/2026, a 3D e a 1ª parte da 4C, 06/11/2026; e o saguão a céu aberto, o acréscimo de 25/10/2026) (os 289, as 10 pendências da variação, as 11 bases e os 4 acréscimos das respostas do dono); A 32, B 137, C 120; 4 ondas de 5 frentes, cada onda com as pranchas para o dono no fim.

Vizinhos: [[plano-onda1]] · [[../../01-capitulo-1-ambientacao]] · [[../../02-roteiro-capitulo-1]] · [[../variacao/LEIA]] · [[../expansao/LEIA]]   Origem:
[[estimar-custo-antes]] · [[nada-com-cara-de-padrao]] · [[sem-minerios-por-enquanto]]
