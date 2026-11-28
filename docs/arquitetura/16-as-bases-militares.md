---
title: As bases militares e os bloqueios militares das rodovias (a 1ª e a 2ª rodada e as correções do chão): o sítio, a planta, os desenhos, o aeródromo, o acampamento, as obras no chunk, os bloqueios e os veículos
atualizado: 28/11/2026
cobre: o pacote militar do mod Ruínas (Bases, BasesDoMundo, PlantaDaBase, DesenhosDaBase, BloqueiosMilitares, ObrasDaBase e, desde 16/10/2026, o Acampamento), os blocos BlocosMilitares (os sacos de areia e, desde 16/10/2026, o acampamento: a Lona, a Vara, o catre, a mesa dobrável, os galões, a caixa militar, o varal e o lixo; lab/gera_militar.py), os testes da 2ª rodada (PreviaDoAcampamentoTest, PreviaIso e os casos novos do BasesTest, do BloqueiosMilitaresTest e do MilitaresSemSobreposicaoTest), os materiais novos do pacote industria (Material), os ganchos no Estrada.place, no DevilsDenRuinas (o terreno reservado) e no Rodovias (o vulcoes), o NaBase e a reserva da Frota no mod Carros, o IrNaBase do devilsden_dev, os testes BasesTest, BloqueiosMilitaresTest, PlantaDaBaseTest, PreviaDaBaseTest, NaBaseTest e MilitaresSemSobreposicaoTest, e o roteiro militares-bases.txt; desde 17/10/2026 (a atualização de variação, frente 1C), as correções do chão: o acampamento no nível do terreno com o anel do talude e a rampa, os sacos dos ninhos num nível só, a barraca longe do ninho, o conserto do double da junção do acesso das bases e dos distritos (IndustriasDoMundo), a arte do bloco pneus das Ruínas (lab/gera_texturas.py), os testes novos do BloqueiosMilitaresTest, do BasesTest e do IndustriasTest, a prévia oAcampamentoNoChaoAntesEDepois, o filtro do chão no /dd bloqueio_militar acampamento e o roteiro variacao-correcoes.txt; desde 30/10/2026 (a decoração parte 3, a frente 2B), a Campanha, as Antenas, a BarracaGrande, as QuedasDeHelicoptero, a PecaComForma e os blocos novos (lab/militar_2b.py, lab/calcado.py e lab/mochila.py), o rompido e o NaBase.daQueda no Carros, a sala_de_radio na decoração, o /dd campanha (ir, contar e vitrine) do devilsden_dev, os testes CampanhaTest, DigitaisMilitaresTest, DigitalDosMilitaresTest, DigitalDosInterioresDaBaseTest e CampanhaNasBuscasTest, e o roteiro d3-2b.txt; desde 30/10/2026 (a frente 2C, no mod Carros), o caça em manutenção, as peças do hangar do caça e os pertences no bloqueio da entrada (NaBase2C); desde 31/10/2026 (a frente 2S, na decoração), as bases por dentro: a roupa de cama e o despencado dos beliches, o baú de pé de cama, a partida às pressas, o paiol arrombado, lacrado e enterrado, os blocos militares da 2B emprestados (InterioresDaBase, Frente2STest, DigitaisDa2STest); desde 10/11/2026 (a frente 4A, na decoração), o caldeirão, a plataforma, o macaco, o console, a central militar, o armário do soldado, o baú de madeira crua e os miúdos de verdade (Base4A, Frente4ATest); desde 28/11/2026 (a J2, os povoados 30% maiores), a regra da J2 dos bloqueios (BasesDoMundo.nasce, PlantaDaBase.semOBloqueio, BloqueiosMilitares.semOs) e o RegraDaJ2DosBloqueiosTest
---

# As bases militares e os bloqueios militares (a 1ª rodada, 16/10/2026; a 2ª, 16/10/2026; as correções do chão, 17/10/2026)

## A regra da J2: no máximo 2 bloqueios à vista (28/11/2026)

Com os povoados 30% maiores na área ([[08-cidades-e-estradas]], "Os povoados 30% maiores, na área"), as entradas ficaram mais longe do
centro e o medidor viu **3 bloqueios a até 512** numa caminhada (o duro aceita 2): as três entradas da mesma metrópole do mundo 22, duas no
caminho (a ~890 uma da outra) e a 3ª a ~300 dele. A decisão do integrador (28/11/2026): "no máximo 2 a até 512 blocos, como hoje. O
bloqueio que faria o 3º não nasce. No acesso da base, a base fica sem o bloqueio dela".

- **A regra** (`BasesDoMundo.nasce`): a vista é a do medidor, a caixa do bloqueio a até 512 da estrada (`VISTA_DA_REGRA`). Em **duas
  rodovias seguidas** (as que saem do mesmo nó: a passagem de uma caminhada por uma cidade; ou uma só), no máximo 2 bloqueios à vista
  (`NA_VISTA`); o que faria o 3º não nasce. "A até 512 um do outro" não bastava: as três entradas do caso medido não cabem num círculo
  de 512 (a sonda: nenhum bloqueio tirado e a pior caminhada seguia com 3).
- **Quem fica:** a ordem fixa de cada bloqueio, que não depende da ordem dos chunks: o com acampamento antes (**proposta da J2-duros**),
  depois o dado da semente (a metrópole e a rodovia, ou a base; o sal `0xA1FA_6110`). O de antes na ordem só conta se ele mesmo nasce:
  a conta desce pela ordem e fica guardada. Ela lê só os bloqueios **crus** (as entradas e as plantas de antes da regra) e as rodovias.
- **Todos os leitores juntos:** o que não nasce some do `bloqueios` (as recusas ganham "a regra da J2"), da `planta` (a base fica com
  o acesso, a obra e os veículos, sem o bloqueio e sem o marco dele: `PlantaDaBase.semOBloqueio`), do `perto`, do `bloqueiosPerto` e do
  `reservas` (as obras do chunk, os veículos do Carros, a Frota, o terreno reservado, as quedas de helicóptero e o dev leem por eles).
- **Só no mapa do jogo** (a escala da área da metrópole maior que 1). No mapa de antes ela tiraria 3 dos 164 bloqueios dos mundos 11 e
  22 (fora das caminhadas medidas), e as digitais de antes mudariam: lá, nada muda.
- **Medido** (`RegraDaJ2DosBloqueiosTest`, os mundos 11 e 22 inteiros, 98 × 98 km, no mapa do jogo): não nascem 3 das 136 entradas e 2
  das 35 bases (2 bases sem o bloqueio); 13.704 vistas de duas rodovias seguidas, a maior com 2; a conta local e guardada igual à
  especificação global (o guloso pela ordem sobre todas as vistas); a mesma resposta num mundo novo perguntado de trás para a frente. As
  digitais de antes iguais (nas Ruínas, o `BloqueiosMilitaresTest`, o `DigitaisMilitaresTest`, o `BasesTest` e o `PlantaDaBaseTest`; no
  Carros, o `DigitalDosMilitaresTest`, o `RodoviasDeAntesTest`, o `VariacoesTest`, o `MilitaresSemSobreposicaoTest` e o `NaBaseTest`).
- **O medidor no mapa do jogo** (28/11/2026): a pequena, as 25 checagens verdes (os bloqueios a até 512 na pior caminhada, 2); a cheia, a
  pior caminhada 2 (antes da regra, 3), a média 0,317 por 10 km (a faixa 0,224 a 0,336) e 0,649 por círculo de 5 km (0,47 a 0,87).
- **O acampamento** (a correção "bloqueios militares com acampamento", 0,8 a 1): a regra NÃO a devolve à faixa (a cheia: 0,778, 14 dos
  18 bloqueios perto do caminho). Os 4 perto sem acampamento estão em caminhadas com 1 ou 2 bloqueios, e a falta vem do chão (a última
  recusa de cada um é "acampamento no chão torto"), não da vizinhança. No mundo inteiro (os mundos 11 e 22), o acampamento sai em 88% das
  entradas e 83% das bases no mapa de antes, e em 80% e 71% no do jogo: a decisão é do integrador.

## A decoração parte 3, a frente 2B: as bases por fora (30/10/2026)

O pedido do dono é o da decoração parte 3 (`docs/design/estudos/decoracao3/LEIA.md`; a lista em `docs/design/estudos/decoracao3/lista.md`, 3.3;
as fichas MI 4, 6, 11, 13 a 18, 29 a 33 e 40 em `docs/design/estudos/decoracao3/ideias-militar.md`). Tudo daqui é **proposta do agente**; a
palavra final é a foto no jogo. O sorteio da frente é PRÓPRIO (o `Campanha.SAL`, os canais 2200 a 2249; nas obras, a semente pela posição,
`Campanha.sorteio`) e vem DEPOIS de tudo: os sorteios de antes não andam.

- **O acampamento** (o `Acampamento.desenhar` chama a `Campanha.noAcampamento` no fim; o dos bloqueios e o das bases): o ACAMPAMENTO
  DESMONTADO (a cena rara, 12%: a primeira barraca só nas varas, a cumeeira deitada e a lona dobrada no chão; a outra arriada ou de pé, nunca
  as duas iguais; os catres dobrados de pé ou sem a lona; a mesa fechada ou tombada; as caixas empilhadas para embarcar e os galões em fila);
  a BARRACA ARRIADA fora da cena (a lona caída por cima dos catres e do chão: 6% mais 10% do estrago); nas barracas de pé, os COTURNOS e o
  EQUIPAMENTO (1 em 3 cada); as CAIXAS abertas, com a tampa no chão, arrombadas e desmanchadas (na base, a aberta a mais comum; no bloqueio,
  a fechada); o GERADOR de campanha (40% na base, 20% no bloqueio; o saqueado em metade, o amarelo de obra em 30%; o sem cabo com o CABO NO
  CHÃO até a barraca: o nó dos fios, a base 7); no NINHO, a REDE DE CAMUFLAGEM no teto (30%: duas varas no fundo aberto, a rede deitada nos
  sacos, às vezes rasgada), os sacos da fiada de cima baixos, rasgados ou murchos, o saco solto, os CUNHETES, o RÁDIO ou o telefone e o
  capacete. **Medido** (`CampanhaTest`, 2.000 acampamentos): o desmontado em 12,5% (λ ≈ 0,06 por caminhada de 10 km), a arriada fora da
  cena em 10,8%, a rede em 38% dos ninhos, o gerador em 30% (134 cabos no chão); as caixas na base {fechada 828, aberta 988, a tampa no chão
  123, arrombada 367, desmanchada 122}, no bloqueio {1.891, 827, 176, 227, 102}.
- **A base** (o `DesenhosDaBase.frente2B`, no fim, antes do suporte; cada parte nova no FIM da lista das partes e longe do retângulo das de
  antes): as **ANTENAS** (`Antenas`, ◆): o MASTRO de treliça de 16 a 21 de alto (a ficha pedia 18 a 26; a obra da base tem 24 de altura)
  com o dipolo no alto e os 3 ESTAIS em dois níveis até as ÂNCORAS de concreto (a 8; na base apertada, a 6 ou a 5; os estais são fios da base
  7, guardados na âncora), a CASINHA da sala de rádio ao pé (8 × 6, a parede do fundo cega, com o MAPA DE OPERAÇÕES em 60% e às vezes o
  gerador debaixo da janela; a parte `sala_de_radio`, que a decoração mobília como a SALA_DE_RADIO), o PARTIDO (a metade de cima deitada ao
  lado, os estais de baixo frouxos e os de cima no chão) e o CAÍDO (deitado, os estais no chão); a PARABÓLICA no batalhão e na base aérea (o
  prato de chapa redondo de 5 × 5 sem os cantos, de um bloco de grosso, côncavo, deitado para trás, na coluna de concreto, o braço do
  alimentador saindo do miolo; a rachada sem o gomo de um canto, o pedaço no chão); o RADAR na base
  aérea (a grade curva no pedestal em cima da casinha de concreto; o tombado no chão). A **BARRACA GRANDE** (`BarracaGrande`, ◆): 6 × 8 a
  10, as paredes de lona de 2, o teto até a cumeeira a 4 do chão (o jogador anda de pé dentro), as varas a cada 3, a aba enrolada em cima da
  entrada; o HOSPITAL (a cruz vermelha no quadrado branco nas duas águas, os catres em duas fileiras), o COMANDO (as mesas emendadas, o
  rádio, o mapa no cavalete, o gerador do lado de fora com o cabo até a porta) e o DORMITÓRIO (os catres, os coturnos, as mochilas); a
  arriada (as pontas de pé, o meio caído) e a rasgada. As CASAMATAS levam o mesmo do ninho; os sacos das GUARITAS e da chicana, a forma nova
  (só o extra: a decoração lê o material); os OURIÇOS na frente da portaria, fora da cerca (40%); a REDE sobre 1 ou 2 vagas vazias do pátio
  (30%). **Medido** (240 desenhos de cada porte): o mastro em 61% dos postos, 52% dos batalhões e 66% das bases aéreas (a base cheia às
  vezes não tem o lugar; 3.096 estais em 429 mastros, todos presos numa âncora que a obra entrega); a parabólica em 47% dos batalhões e 48%
  das aéreas; o radar em 79% das aéreas; a barraca grande em 13% dos postos, 36% dos batalhões e 38% das aéreas (cada vocação ~1/3); nos
  720 desenhos, 369 mastros inteiros, 33 partidos e 27 caídos. **No mundo** (a semente 20261003, as 34 bases a até 64.000 da metrópole das
  rodadas, o `CampanhaNasBuscasTest`, 30/10/2026): o mastro em 23 (68%: 22 inteiros, 1 caído, nenhum partido), a sala de rádio em 13, a
  parabólica em 8 (1 rachada), o radar em 11 (2 tombados), a barraca grande em 7 (comando 4, dormitório 2, hospital 1; 1 arriada, 2
  rasgadas), o acampamento desmontado em 4, os ouriços da portaria em 12 (35%), a rede no pátio em 8 (24%). A carta do mapa emendada é de 2
  pedaços (a de 3 punha no meio o mapa da borda dos 4 lados: a emenda aparecia; o sorteio ficou, a sequência não muda), um desenho só de
  32 × 16 cortado no meio, com a ponta ESQUERDA no u maior (o mapa olha para −v: quem olha para ele tem o +u à esquerda; a 1ª rodada de
  fotos mostrou as pontas trocadas e o mesmo desenho duas vezes). Na barraca ARRIADA, o que ficava de pé dentro (a mesa, o rádio, o mapa no
  cavalete, a caixa, os cunhetes) fica debaixo da lona, como o catre (a arriada sobre; a foto mostrou as mesas de pé em cima da lona).
- **A revisão do integrador** (30/10/2026, as fotos da rodada teste_d3_2b_c; o roteiro curto `d3-2b-conserto.txt`, a rodada
  teste_d3_2b_d): a ROCHA do de nariz era uma coluna lisa de 2 × 2 (um pilar de concreto): agora é o afloramento natural na frente do nariz
  (`QuedasDeHelicoptero.rocha`), a face de cá a ~5,8 do meio do assento, a base em elipse torta de 4 a 6 de diâmetro com a borda comida,
  afinando até 4 a 6 de alto com o topo fora do meio (os degraus tortos), cada coluna no chão dela, a pedra misturada (a pedra, o
  pedregulho, o andesito, o cascalho no pé, a pedra do chão do lugar, se o chão é de pedra), tudo pela semente da queda; a busca do chunk
  ganhou a folga de 4 (a rocha passa da caixa do sítio). A PARABÓLICA eram 3 degraus de chapa (uma escada): agora o prato redondo e
  côncavo de um bloco de grosso, com só os enchimentos de trás que o prendem pela face (`Antenas.parabolica`; o sorteio igual ao de antes).
  A REDE da queda com a rede estava posta (o save lido: as 4 trouxas a ~4 do helicóptero), mas baixa e da cor do chão: agora é o pano
  estendido de través do helicóptero, de 3 a 5 do eixo e 3 para cada lado ao longo dele, a borda comida, uma ou outra trouxa. Os ouriços
  do bloqueio, de perto e de baixo.
- **No jogo** (as rodadas de 30/10/2026, [[05-ferramentas-de-teste]]): as bases do jogo não são as da conta (o sítio e o porte medem o
  chão de verdade; o teste mede o chão de relevo). A até 16.000 da metrópole das rodadas, no jogo, só postos: 3 mastros (1 caído), as redes
  nos ninhos, nas casamatas e nos bloqueios, os ouriços; a base aérea mais perto com a sala de rádio e a parabólica fica a ~25.600, e a
  barraca grande inteira mais perto, a ~57.800 (as duas mais perto eram arriadas). A barraca hospital, o mastro partido e as quedas de lado e
  capotada não estão a até 64.000 no jogo (raros: na conta, 1 hospital, 0 partido, 0 de lado e 1 capotada no círculo).
- **O bloqueio** (a `Campanha.noBloqueio`, depois do acampamento: o lugar dele não muda; cada coisa com o sorteio dela): os OURIÇOS e os
  dentes de concreto em fila torta entre a concertina e as barreiras (de pé, tombado, enterrado, o dente, o dente partido), a forma dos
  sacos da fiada de cima, a REDE em cima da parede de um ninho (só no saco que é a única peça da coluna: o holofote não segura a rede), os
  CUNHETES, o RÁDIO e o capacete atrás da parede, o GERADOR na ponta. Toda peça nova fica dentro da CAIXA de antes (a das peças e dos
  veículos; a caixa lida pelos presídios, pela rede da rodovia, pelas subestações, pelos aterros e pelas minas não muda) e fora da rampa e do
  acampamento. O **BLOQUEIO ROMPIDO** (a `Campanha.romper`; no máximo um por metrópole, nas entradas): a concertina cortada e os rolos
  achatados nos acostamentos (a `concertina_cortada`), uma barreira TOMBADA no meio da pista (a `barreira_tombada`) e outra girada fora da
  chicana, os ouriços arrastados para o acostamento, o primeiro carro da fila BATIDO na barreira (o Carros: o amassado da frente e a porta
  aberta), o caminhão militar na DIAGONAL e a FILA DO OUTRO LADO (1 ou 2 carros depois dos militares, só onde a caixa de antes os cobre; as
  reservas da Frota iguais). **Medido** (os mundos 11 e 22): os ouriços em 64% dos 164 bloqueios (470), a rede em ~28% dos ninhos, 18
  rompidos em 129 bloqueios das entradas (14%; λ ≈ 0,03 por caminhada), o carro batido em todos e a fila do outro lado em 11. **No mundo**
  (a semente 20261003, os 110 bloqueios militares a até 64.000): os ouriços em 64 (58%), a rede em 57 (52%: o ninho com a rede, 30% de
  cada), o gerador em 18 (16%), o acampamento desmontado em 14 (13%), 20 rompidos (18%).
- **A QUEDA DO HELICÓPTERO** (`QuedasDeHelicoptero`, o NÍVEL 8 da ordem de leitura: lê todos os sítios de antes e nenhum de antes a lê;
  guardada no `Rodovias.sitioDaVariacao`): 1 em ~6 bases (a semente da base), no ermo a 180 a 360 do núcleo, a 40 ou mais de toda rodovia e
  a até 160 de uma, longe das cidades, dos trilhos, dos núcleos e dos acessos das bases e de todo sítio; o ASSENTO aplainado (a mediana do
  chão cru, a volta em smoothstep), o SULCO de 10 a 18 atrás (o fundo revirado, a terra jogada), o chão queimado (estático), o JEITO (de
  lado, capotado, de nariz contra a ROCHA que o sítio põe, e, perto do bloqueio da base, com a REDE caída ao lado) e o rádio
  largado em 30%. O helicóptero é o `NaBase.daQueda` (o Militares.montar no grau 2, sem o rotor, a cauda partida). O terreno reservado não
  deixa a cratera e o espinho da Terra no sítio. **Medido:** 2 quedas nas 35 bases dos mundos 11 e 22; no mundo da semente 20261003, 3
  quedas nas 34 bases a até 64.000 (9%: de nariz, capotada e com a rede; nenhuma de lado): 4 bases sorteadas, 3 acharam o sítio (os
  candidatos recusados, o `QuedasDeHelicoptero.MOTIVOS`: 6 perto de um sítio ou bloqueio, 5 longe demais da rodovia, 2 em cima dela, 2
  perto de um sítio de depois, 1 no chão torto); λ ≈ 0,001 por caminhada de 10 km: a raríssima da ficha. A mais perto da metrópole das rodadas está a ~27.100, no [[05-ferramentas-de-teste]] (o
  `CampanhaNasBuscasTest`).
- **As formas e os blocos** (`BlocosMilitares`; o desenho no `lab/militar_2b.py`, chamado pelo `lab/gera_militar.py`): a `PecaComForma` (a
  FACING e a FORMA de 0 a 7; a 0 é a de antes) na caixa militar, nos sacos, no catre e na mesa; as formas novas da `Lona` no fim do enum (a
  cruz, a dobrada, a arriada, a arriada sobre o catre); os blocos novos `ourico`, `rede_de_camuflagem` (verde e areia), `mapa_de_operacoes`
  (sem letra nem número: a parede, a carta emendada, o rasgado, o arrancado, o cavalete, o caído, a planta da cava), `gerador_de_campanha`,
  `coturnos` (o 1º do módulo do calçado, `lab/calcado.py`), `equipamento_de_soldado` (a mochila de campanha é o 1º desenho da mochila,
  `lab/mochila.py`), `radio_de_campanha`, `cunhetes_vazios`, `concertina_cortada`, `barreira_tombada`, `mastro_de_trelica` e, nos blocos da
  energia, a `ancora_do_estai` e o `no_dos_fios` (a base 7, [[18-a-energia]]). Os materiais novos no fim do `Material` (o extra é a forma);
  os fios da obra (`Obra.FioNaObra`, gravados no BE pelo `ObrasDaBase.prenderFios`). Os miúdos ficam prontos para a decoração emprestar por
  dentro (a 2S: o alojamento, o paiol, a guarita). Todas as formas, lado a lado, na vitrine `/dd campanha vitrine` (o
  `VitrineDaCampanha` do devilsden_dev; as fotos do roteiro `d3-2b.txt`, [[05-ferramentas-de-teste]]).
- **As provas** (as digitais de antes tiradas no main, 15810e67, antes de mexer): na REGRA DE ANTES (`Campanha.naRegraDeAntes`, um
  ThreadLocal, num mundo novo), os desenhos das bases (`0xF5DF4DB569C1C83AL`), os acampamentos dos bloqueios (`0xCCC76E41A9A4360BL`), os sacos
  (`0x7D9FFDD38492E18DL`), os bloqueios sem o acampamento (`0xA5082F9B4550BC59L`), os veículos das bases e dos bloqueios no Carros e os
  interiores das bases na decoração saem EXATOS (`DigitaisMilitaresTest`, `DigitalDosMilitaresTest`, `DigitalDosInterioresDaBaseTest`). Com a
  frente: os desenhos `0x52C360851207243DL`, os acampamentos `0xEE5214D62E345597L`, os sacos `0x63C76F2A6E8AC4A8L`, os bloqueios
  `0x41788F012BC87DA5L` (a `DIGITAL_DOS_BLOQUEIOS` do `BloqueiosMilitaresTest`). O LIMITE: nos 180 desenhos, 19.237 colunas mudaram, todas nas
  partes que a frente põe ou mexe (as partes de antes iguais e na mesma ordem, os veículos iguais); nos 164 bloqueios, a caixa, as reservas e o
  lugar e o nível do acampamento iguais em todos, e o que não rompeu tem as peças e os veículos de antes; no Carros, os veículos das bases
  iguais e só os dos 24 rompidos mudam (o `RodoviasDeAntesTest`, a Frota, igual); na decoração, os cômodos e os móveis de antes iguais, um a
  um, e 34 salas de rádio novas (300 móveis).

## A decoração parte 3, a frente 2S: as bases por dentro (31/10/2026)

A lista (`docs/design/estudos/decoracao3/lista.md`, 3.3: `bau_de_pe_de_cama`, `beliche_do_quartel`, `partida_as_pressas`, `paiol_arrombado`;
as fichas MI 2, 5, 7 e 19). Tudo **proposta do agente**. Os interiores das bases são da decoração ([[14-a-decoracao]], o `InterioresDaBase` da
1F); a 2S acrescenta, no ALOJAMENTO e no PAIOL de cada parte com nome, um passe com o sorteio PRÓPRIO (`InterioresDaBase.SAL_DA_2S`, pela
semente da base, da parte e do cômodo: o sorteio de antes não anda), na `RegraDa2S` (a regra de antes dá as bases de antes exatas):
- **O alojamento:** a ROUPA DE CAMA de cada beliche (a variante: o arrumado com o cobertor oliva 35%, o colchão enrolado no estrado nu de
  molas 25%, o desfeito com o cobertor pendurado 30%, o de antes, o da cela, 10%), o DESPENCADO (o estrado de cima em diagonal sobre o colchão
  de baixo amassado: 8%, 25% no prédio bombardeado, nunca dois vizinhos) e o BAÚ DE PÉ DE CAMA na célula da frente do beliche (no corredor,
  onde a densidade e o caminho deixam; fechado com a argola, aberto em 25%, arrombado em 15%, às vezes tombado). Não há baú do jogo nas obras
  da base: o baú nasce só da receita, vazio.
- **A PARTIDA ÀS PRESSAS** (a cena rara: 1 em 4 bases, o primeiro alojamento; só o térreo ou os dois andares): os beliches desfeitos (70%), os
  armários de aço abertos (80%) e os de armas abertos (as armas à mostra: o desenho da 1F), os baús abertos, a cadeira tombada, as folhas em
  20 a 40% do chão livre, os coturnos e o equipamento largados no corredor, às vezes os capacetes em fila perto da porta e o colchão
  arrastado até ela.
- **O PAIOL** (`InterioresDaBase.Paiol`, pela semente da base): o ARROMBADO (75%: as caixas de papelão e os engradados tombados, as caixas
  militares abertas, arrombadas e desmanchadas e os cunhetes abertos espalhados), o LACRADO (15%: tudo em ordem, nada tombado, os armários
  de armas fechados, as caixas militares fechadas em fila na parede e os cunhetes empilhados) e o MEIO ENTERRADO (10%: o entulho e o lixo da
  terra que entrou até 1/3 do chão, a partir da porta; a caixa desmanchada). ⚑ O cômodo da base não marca a entrada (o `distancias()`
  do Arranjo sai todo -1): a terra entra por um lado sorteado (as fotos de 31/10/2026, d3-2s-b e d3-2s-d, mostraram o paiol "meio
  enterrado" sem nada). Pela revisão do integrador (31/10/2026: o entulho miúdo sozinho lia como paiol bagunçado), a RAMPA de terra: a
  areia queimada do ermo (`BlocosTerra.AREIA_QUEIMADA`) alta na beira (2 blocos) e descendo em meios blocos (a laje de entulho das Ruínas
  na meia) até ~1/3 do fundo do chão, só nas células livres de móvel; depois dela, o pé da rampa com o entulho solto e o lixo. A coluna é
  um emprestado (`Militar.TERRA`, a forma é a altura em meios blocos) e o `construir` a ergue de baixo para cima, cada bloco só no ar. ⚑ A porta: o portão de aço do paiol é do desenho das Ruínas
  (`DesenhosDaBase.paiol`) e fica fechado em todos (a folha deitada no chão e a torta são o "+2B" da linha: ficaram fora); o arrombado se lê
  por dentro.
- **Os blocos militares emprestados** (os da 2B, das Ruínas: os coturnos, o equipamento do soldado, os cunhetes, a caixa militar; a forma do
  `PecaComForma`): o `InterioresDaBase.Emprestado` na `Mobiliada.militares`, girado com a colocada (o `noMundo`) e posto pelo `construir` só
  onde o mundo tem ar e a face firme embaixo, fora dos veículos da base, numa célula livre de móvel (o teste confere).
- **Medido** (`Frente2STest.aBaseDaSaude`, as 120 bases do `InterioresDaBaseTest`): 13.624 beliches (o de antes 9%, o arrumado 30%, o
  enrolado 22%, o desfeito 30%, o despencado 8,6%, nenhum par vizinho), 3.523 baús (26% dos beliches), a partida em 31 de 120 bases, o
  paiol arrombado em 83, lacrado em 23 e enterrado em 14 (a rampa: 153 colunas, 10,9 por base, 1,25 bloco de altura em média, todas as 14
  com 3 colunas ou mais e a mais alta com 1,5 bloco ou mais; o pé da rampa com 12,6 entulhos e lixos por base, contra 4,6 nas bases dos
  outros paióis), 1.090 blocos militares emprestados (com as colunas de terra). A prova (`DigitaisDa2STest`): na regra de antes da 2S, a
  digital de antes das 120 bases exata (`0x3165D4F87550BA00`); com a 2S (`0x0B58947BEF0A2D38`), fora do alojamento e do paiol, todo móvel
  igual (7.462), e neles os de antes no
  lugar (20.988). A prova da 2B (`DigitalDosInterioresDaBaseTest`) roda na regra de antes da 2S.

## A decoração parte 3, a frente 4R: a pista de obstáculos, a maca, o extintor e a cadeira (10/11/2026)
O `militar/Militar4R` e o `frente4R` do `DesenhosDaBase` (depois da frente 2B, antes do suporte; o sorteio próprio pela posição da obra, o
SAL e os canais 2650 a 2669; nada na regra de antes). A PISTA DE OBSTÁCULOS (◆; 60% dos batalhões e 40% das bases aéreas; no posto falta
lugar): o retângulo livre de 28 × 9 (ou 22 × 9, 18 × 8) longe das partes, o chão de cascalho, a raia de 4 no meio e de 3 a 5 dos 6
obstáculos em ordem sorteada (o muro de tábuas de 2 de alto com a tábua podre caída ao lado, o pórtico de viga com as duas correntes ou
CAÍDO (25%: a viga deitada e as correntes amontoadas), as barras, a trave de equilíbrio, o arame baixo de rastejar, a escada horizontal);
sem boneco nem alvo. As MACAS DE LONA na barraca grande HOSPITAL de pé (de 2 a 6 no corredor: no chão, nos cavaletes, dobrada, só a
armação; uma de pé encostada no fundo em 40%). O EXTINTOR SOBRE RODAS num canto da beira de 70% dos helipontos e junto de 40% dos tanques
deitados. A CADEIRA DE CAMPANHA (o Acampamento chama o `Militar4R.noAcampamento` depois da Campanha): 1 ou 2 na frente da mesa dobrável de 60%
dos acampamentos (viradas para ela), 1 atrás dos sacos de 30% dos ninhos, 1 ou 2 na mesa da barraca de comando. Os materiais novos no fim
do `Material` (OBSTACULO, MACA, CADEIRA_DE_CAMPANHA, EXTINTOR). Medido (o Militar4RTest: os 3 portes × 60 sementes): a pista em 30 dos 60
batalhões e 20 das 60 bases aéreas (o pórtico caído em 5); as macas em 9 barracas hospital (43 macas); o extintor em 156 helipontos e 51
tanques; 95 cadeiras (abertas 57, tombadas 12, dobradas no chão 17, sem a lona 9). O limite: com a 4R, só mudam as células do retângulo da
pista e as dos materiais da 4R (onde era NADA); na regra de antes, nada da 4R.

## As correções do chão (a atualização de variação, frente 1C, 17/10/2026)

O pedido do dono ([[../design/01-capitulo-1-ambientacao]], "A atualização de variação", item 1): os sacos de areia e as barracas, "mais
inteligência na geração para evitar resultados bizarros/antinaturais"; na foto do bloqueio, "a tenda aparece literalmente enfincada
dentro dos blocos de areia". As fotos (`docs/design/fotos/ressalvas-16-10/bloqueio_acampamento_frente.png` e `_diagonal.png`) mostram o
acampamento num buraco de paredes retas de ~3 blocos: a rodovia corria num corte, e o chão do acampamento era o nível do ASFALTO. O plano
em `docs/design/estudos/variacao/plano.md`, 5.1. Tudo o que vem abaixo é proposta do agente.

- **O chão do acampamento** (`BloqueiosMilitares.acampamento`): o nível é o do TERRENO, a mediana do chão da conta no desenho (na
  rodovia, o chão cru com o talude dela: `chaoDepoisDaRodovia`, a conta do `Estrada.talude`; no acesso da base, o chão da planta), a até
  `DESNIVEL_DO_ACAMPAMENTO` (5) do asfalto; o lugar só serve se o chão do desenho varia até `VARIACAO_DO_ACAMPAMENTO` (1) desse nível. Os
  lados e o fundo levam o ANEL DO TALUDE (`TALUDE_DO_ACAMPAMENTO`, 3 colunas, sem célula na obra): no chunk, a coluna a d do desenho fica
  a até d do nível (1 para 1), e a coluna de depois do anel tem de ficar a até 4 dele (o barranco que o talude não vence fica fora). A
  frente é o talude da própria via: as duas fileiras da frente a até 1 e 2 do nível. O anel fica a 7 da via ou mais (`ANEL_LONGE_DA_VIA`:
  os sacos vão até 6,5 com o arredondamento) e em coluna nenhuma de peça. A ordem dos lugares: o tamanho de duas barracas, depois o de
  uma; em cada um, os dois lados a cada distância (de 8,5 a +5) no meio do bloqueio, depois deslocado 6 para o lado de quem sai e 6 para
  o de quem chega (`DESLOCADOS`).
- **A rampa** (`BloqueiosMilitares.rampa`): o acampamento mais alto que o asfalto ganha o caminho da pista até ele, duas colunas na ponta de
  quem sai (a de quem chega tem o ninho; sem o segundo ninho, a ponta é a entrada), do acostamento até a frente: o chão do terreno
  alisado para os degraus de 1, a até 1 do chão de cada coluna, sem abrir parede de lado; a terra batida por cima (`ObrasDaBase.rampa`).
  A rampa é reservada no terreno (`BasesDoMundo.reservado`) e entra na caixa do bloqueio.
- **Os sacos dos ninhos dos acostamentos** (`BloqueiosMilitares.nivelarOsNinhos`): cada saco ficava no chão da própria coluna, já no
  talude da via, e a parede saía em escada. Agora a parede tem um NÍVEL SÓ, o do acostamento no meio do bloqueio (o `Peca.nivel`), e o
  topo de todos os sacos é igual (as duas pontas também de 2, `PILHA_DO_NINHO`); a parede fica em `meia + 2` (a `meia + 1` cai na faixa
  do poste, a sugestão 23 da crítica), e no chunk (`ObrasDaBase.peca`) o talude que sobe leva o NICHO cortado e o que desce, o CALÇO. O
  saco cujo chão da conta fica a mais de 2 do nível não cabe e não sai, e o que sobra sozinho também não. As outras peças (a concertina,
  as barreiras, o holofote) continuam no chão firme da coluna (`NO_CHAO`).
- **Dentro do acampamento** (`Acampamento.desenhar`): a barraca começa uma fileira depois do ninho (o vão de 1 entre a lona e o saco) e o
  varal vai para a última fileira; nenhuma célula de lona, vara, catre ou mesa no ninho, em cima dele nem encostada nele (o mesmo
  desenho nas bases e no bloqueio do acesso).
- **A junção do acesso das bases e dos distritos** (`BasesDoMundo.trechoDaJuncao` e `IndustriasDoMundo.trechoDaJuncao`; a lição
  [[../aprendizados/a-semente-no-double-perde-os-bits]]): a semente do trecho comparada como double, só nas rodovias (o conserto do
  presídio). Antes o trecho nunca era achado e a ponta do acesso ficava na altura do chão cru; agora fica na do asfalto da rodovia.
- **A arte do pneu** (o bloco `pneus` das Ruínas, `lab/gera_texturas.py`, o `pneus_lado` e o `pneus_topo`; a arte comum do plano, 9.7): a
  banda com os sulcos na diagonal, a borracha cinza de pó e sol, o vão escuro entre os pneus, o pó em cima; o flanco do topo ~(69, 66, 60)
  com o anel do talão e o buraco escuro. A luminância média da face de lado visível passou de 33 a 76 (a meta, 70 ou mais).
- **Medido** (os mundos 11 e 22 do `BloqueiosMilitaresTest`, do `BasesTest` e do `IndustriasTest`):
  - o acampamento em 113 de 129 bloqueios das entradas (88%; antes 111, 86%; 39 com duas barracas; 64 acima do asfalto, 26 abaixo) e em
    29 de 35 nos acessos das bases (antes 23); as recusas, todas o chão que varia mais de 1 (16);
  - o custo (`BloqueiosMilitaresTest.oCustoDosBloqueiosDeUmaMetropole`, só impresso): os bloqueios de uma metrópole com o mundo quente, a
    mediana 2,3 ms, p90 16,6, o maior 24,9 (o terreno guarda o que já leu, `BloqueiosMilitares.lembrando`: os lugares vizinhos repetem as
    colunas); a conta fria, com o greide, a sinalização e os sítios, a mediana 10,7 ms. No JOGO o que pesa é o chão cru (cada medida, um
    `Greide.chaoEm`, ~2 ms; no teste o relevo de mentira é de graça), contado na revisão de 17/10/2026 (o mesmo teste, a leitura `Contando`):
    nas 247 metrópoles dos mundos 11 e 22, **61.255 medidas** (475 por bloqueio; nas metrópoles com bloqueio a mediana 497, p90 829, a maior
    1.161: ~1 s no jogo na mediana e ~2,3 s no pior, uma vez por metrópole), contra **16.094** da regra de antes (`509614a`: 125 por
    bloqueio; a mediana 94, a maior 347, ~0,2 e ~0,7 s). O preço do chão medido coluna a coluna no desenho, no anel e na frente (a regra
    de antes media de 2 em 2 um lugar só por lado); baixar sem mudar o resultado pede o teto pelos cantos da célula
    ([[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]): fica para depois;
  - a beira de 142 acampamentos sem parede de 2 ou mais (a prova: a regra de antes, no mesmo lugar, deixa 3.308 paredes em 103 deles, a
    maior de 5);
  - a rampa em 54 dos 76 acampamentos acima da via (no resto, a ponta de quem sai cai na parede dos sacos ou o chão não se alisa: a
    frente a até 1 e 2 do nível é o caminho);
  - os sacos: 2.609 (antes 2.870), todos no nível da parede; o chão da conta menos o nível, de −2 a +2: 86, 419, 864, 930 e 310 (o calço
    e o nicho); a prova: a regra de antes deixa o topo dos sacos em 3 alturas ou mais em 71 dos 164 bloqueios;
  - a junção: o trecho achado em todos os 35 acessos das bases e os 82 dos distritos (a regra de antes: em nenhum); a altura mudou em 25
    e em 59 (o maior degrau que ficava na ponta: 4); só as colunas do acesso e do talude dele mudaram (42.122 e 38.260).
- **As provas de que o resto não muda:** a digital dos bloqueios militares sem o acampamento e sem os sacos dos ninhos
  (`BloqueiosMilitaresTest.DIGITAL_DOS_BLOQUEIOS`, tirada no main em `bbb0562`) e a dos presídios (`DIGITAL_DOS_PRESIDIOS`: o presídio desvia
  da caixa dos bloqueios, que tem o acampamento) iguais; a planta da base e a do distrito refeitas com a regra de antes da junção: o mesmo
  acesso, a mesma obra, os mesmos veículos, o mesmo alcance e o mesmo bloqueio (menos o acampamento e a altura), e só o acesso muda de
  altura (`BasesTest.aJuncaoDoAcessoFicaNaAlturaDoAsfalto`, `IndustriasTest.aJuncaoDoAcessoFicaNaAlturaDoAsfalto`); no Carros, o
  `RodoviasDeAntesTest` com as três digitais iguais (a reserva da Frota nos sacos fica), o `NaBaseTest` e o `MilitaresSemSobreposicaoTest`
  passando (nenhum veículo numa peça, no acampamento ou na obra).
- **A revisão (17/10/2026):** a conta do chão depois da rodovia (`chaoDepoisDaRodovia`) repete também o caso da PONTE do `Estrada.talude`
  (o chão cru mais de 5 abaixo do asfalto, `Leito.ponte`: o chunk não aterra; a conta via um talude que não existe, e o saco e a frente do
  acampamento ficavam num chão de mentira; nos mundos 11 e 22 o caso não aparece e os números acima ficam os mesmos); a câmera do
  `/dd bloqueio_militar acampamento` mira o meio do desenho (não o da obra com o anel, 1,5 para trás); no roteiro, a câmera dos sacos de
  perto a 4 acima do asfalto (com 2, no corte, ela ficava dentro do barranco); as medidas do chão cru contadas (acima).
- **As prévias:** `PreviaDoAcampamentoTest.oAcampamentoNoChaoAntesEDepois` (o acampamento com o terreno em volta, num corte, num aterro e no
  plano, antes e depois); o pneu, pelo script do agente (a face de lado, o topo e o bloco, a 10 vezes).
- **O roteiro:** `mods/dev/roteiros/variacao-correcoes.txt`, no mundo novo `teste_var_correcoes`: os três acampamentos pelo chão (o
  `/dd bloqueio_militar acampamento INDICE VISTA DIST ALT CHAO`, com CHAO corte, aterro ou plano), os sacos de perto, o acampamento de uma
  base, a junção do acesso de uma base e de um distrito de lado, a pilha de pneus de um posto. Ainda não rodado.

## A 2ª rodada: as ressalvas do dono (16/10/2026)

O dono viu as pranchas da corrida ([[../design/01-capitulo-1-ambientacao]], "As ressalvas do dono depois da corrida"): "Aviões
militares: pelas pranchas de fotos, acabei não sendo capaz de ver nenhum avião/aeronave do pelotão militar. Elas existem no jogo? Pois
seria legal ter uma base militar das forças aéreas, onde a presença de tais veículos seria mais marcante" e "Bloqueios militares em
rodovias: senti a falta da adição de algumas tendas improvisadas dos soldados, onde apenas colocar um veículo blindado estacionado deu a
impressão de ser muito superficial". O que entrou (tudo **proposta do agente**; a palavra final é a foto no jogo):

- **A BASE AÉREA MAIS COMUM** (`Bases`): a metrópole sorteada TENTA a base aérea primeiro (`TENTA_A_BASE_AEREA`, 90%; o canal novo
  `C_AEREA`, 1759), em qualquer metrópole (o `RAIO_DA_BASE_AEREA` de 465 saiu); sem lugar para ela, a busca de novo com o porte
  sorteado, o posto (60%) ou o batalhão (40%) (`PESOS_DO_PORTE` {60, 40, 0}). **Medido (`BasesTest`, os mundos 11 e 22, o relevo
  calibrado pelo jogo):** 35 de 247 metrópoles com base (14,2%; eram 34), 11 bases aéreas (31%; eram 3 de 34), 18 postos e 6 batalhões.
  A base aérea, a maior, acha lugar em ~1 de cada 5 tentativas; num chão plano (o mundo do `ComposicoesTest`) quase toda base vira aérea
  (20 transportes em 27 bases no `NaBaseTest`).
- **A BASE AÉREA MAIS MARCANTE** (`DesenhosDaBase.aerodromo`): o núcleo cresceu de 196 × 128 para **236 × 184**. Do lado +u da rua da
  portaria, de través: a **pista** de placas de concreto de 22 × 212 (a borda e as faixas brancas da cabeceira, o eixo tracejado, as
  placas rachadas pelo estado), o acostamento de cascalho, a **pista de taxiamento** de 8 (a faixa amarela; ligada à pista nas pontas e
  no meio), a **linha de voo** de 26 com as vagas pintadas, os **caças em fila** (o nariz para a pista, de 13 em 13; 15% das vagas
  vazias; o destruído, de barriga, em ~1 de cada 4, com o chão queimado debaixo) e, na frente dela, os **helicópteros no pátio** (o círculo
  amarelo e o H; 85% cada), a fileira dos **hangares dos caças** (até 3, de 18 × 16, as paredes e o **teto de chapa em arco**, abertos para a
  linha de voo, o caça dentro em 85%, os tambores no canto), a **torre de controle** pequena (o fuste de concreto de 5 × 5 com as janelas
  estreitas, a cabine de vidro quebrado em y 12 a 14, o teto de chapa, a antena e a escada de mão) e o **pátio do transporte** (o avião
  de frente para a pista, os tambores e os pallets da carga); o **caça na cabeceira** em 60%. Do lado −u, o resto da base (o pátio das
  viaturas, a garagem, os helipontos com o helicóptero, os alojamentos, o refeitório, os tanques, o paiol, as casamatas, as torres de
  vigia). **Medido (`PlantaDaBaseTest`, 60 desenhos de cada porte):** nada voando; as partes sem se sobrepor; em cada base aérea a pista,
  a pista de taxiamento, a linha de voo, 3 hangares de caça, a torre de controle e o pátio do transporte; 554 caças e 311 helicópteros
  pedidos nos 180 desenhos (eram 32 e 205), todos no chão livre.
- **O ACAMPAMENTO DOS SOLDADOS** (`Acampamento`, novo): as **barracas** de lona de duas águas (verde-oliva em 60%, areia; 4 de largura,
  5 ou 6 de fundo, a cumeeira a 2 do chão; as rampas de 45 graus, as rasgadas e os vãos no teto pelo estado, o remendo da outra cor; as
  duas **varas** de pé na entrada, virada para a via, às vezes uma aba fechada; o fundo fechado pela parede de lona; dentro, os **catres** ao
  comprido, uma caixa, os galões, o lixo), o **ninho de metralhadora vazio** (o U de sacos de areia de 2 de altura, a frente para quem
  chega, a caixa de munição vazia e o lixo: nenhuma arma) na ponta de quem chega (em 40%, um segundo na outra ponta, virado para quem
  sai), a **mesa dobrável** com as **caixas** e os **galões** na
  frente, o **varal** com os panos entre duas varas no fundo e o **lixo** espalhado. Sem fogueira (sem fogo), sem palavra, sem estêncil.
  - **No bloqueio** (`BloqueiosMilitares.acampamento`, nas entradas e nos acessos das bases): a obra própria (18 × 12 com duas barracas,
    12 × 12 com uma), alinhada ao mundo pelo rumo da via, de frente para ela, no meio do bloqueio, ATRÁS DOS SACOS: a beira a 8,5 do eixo
    ou mais (até +5; os sacos vão até 6,5 e a reserva da Frota até 7,6); um lado sorteado primeiro, depois o outro; o de duas barracas
    só na via reta (a até 20 graus do eixo do mundo, em 75%), senão o de uma. O lado serve com o chão da conta a até 3 do nível (o asfalto
    do bloqueio; no acesso da base, o chão da planta), longe de outra rodovia (o talude dela), dos postos, das cidades (raio + 30), dos
    trilhos e do que o bloqueio evita; no acesso, fora do núcleo. No chunk (`ObrasDaBase.acampamento`): o chão de cada coluna vai para o
    nível (aterrado com o bloco do chão ou cortado, até `APLAINA`, 4; mais longe, a coluna fica sem), o mato e a árvore saem
    (`Estrada.limparAcima`) e as células da obra vão no lugar. **Medido (`BloqueiosMilitaresTest`):** 111 de 129 bloqueios das entradas
    com o acampamento (39 com duas barracas) e 23 de 35 nos acessos das bases; a única recusa é o chão torto (18). Os veículos e os
    pedidos de antes não mudam (a razão com a polícia: 1 para 8,5; eram 8,7).
  - **Na base** (`DesenhosDaBase`, depois de tudo: os sorteios de antes não mudam): 1 no posto, 1 ou 2 no batalhão, 2 na base aérea, num
    lugar livre, de frente para a portaria (sem lugar para o de duas barracas, o de uma). **Medido:** 57 em 60 postos, 63 em 60 batalhões
    (dos ~90 pedidos), 120 em 60 bases aéreas.
- **Os blocos novos** (`BlocosMilitares`, `lab/gera_militar.py`, texturas 16 × 16 por código): a `lona_verde` e a `lona_areia` (a
  `Lona`: a FORMA rampa, rasgada ou parede, e a facing; a rampa sobe para a frente; a lona da feira das vilas é outro bloco, a
  `lona_da_feira` do comércio, em [[08-cidades-e-estradas]]), a `vara` (a `Vara`, pelo eixo), o `catre`, a
  `mesa_dobravel`, os `galoes`, a `caixa_militar`, o `varal` e o `lixo_de_acampamento` (as `PecaVirada`). Os materiais novos no fim do
  `Material` (`LONA`, com a cor e a forma no extra; `VARA`, `CATRE`, `MESA_DOBRAVEL`, `GALOES`, `CAIXA_MILITAR`, `VARAL`,
  `LIXO_DE_ACAMPAMENTO`): o código das obras de antes não muda.
- **A roda solta deitada** (a ressalva 4) é do mod Carros: [[09-os-carros]], "As peças soltas".
- **A revisão da 2ª rodada (16/10/2026)**, os defeitos achados e consertados:
  - o acampamento do bloqueio do ACESSO DA BASE vai a até ~26 do eixo da estrada da base, e o alcance da planta só a 11 dele: o chunk de
    fora do alcance não achava a planta, e a parte de lá do acampamento não nascia (a barraca cortada na divisa do chunk; 10 chunks em
    399 nos mundos 11 e 22). O `BasesDoMundo.bloqueiosPerto` busca as plantas até `ALEM_DO_ALCANCE` (32) mais longe e a caixa do bloqueio
    decide (o teste `BloqueiosMilitaresTest.todoChunkDoAcampamentoAchaOBloqueio`: todo chunk com uma coluna de acampamento acha o
    bloqueio dele);
  - o TERRENO RESERVADO (`BasesDoMundo.reservado`) cobre também os acampamentos dos bloqueios: a cratera e o espinho da Terra não
    nascem neles (a cratera debaixo deixava as colunas fundas sem a parte delas, a lona no ar; o espinho atravessava a barraca);
  - o acampamento fica fora do talude da ferrovia (`LONGE_DO_TRILHO`, o `PlanoDaFerrovia.TALUDE` + 1; com 12, podia aplainar o pé do
    aterro ou do corte dela);
  - o teste novo `BloqueiosMilitaresTest.oAcampamentoNaoEncostaEmPredio` (nenhum acampamento encosta num prédio do mundo: as ruínas
    soltas, as vilas, os postos e os prédios da beira das rodovias, com 1 de folga; 0 nos mundos 11 e 22) e o retrato do
    `oMesmoPlanoEmQualquerOrdem` com o acampamento;
  - **a prova de que o resto gera igual** (`RodoviasDeAntesTest`, do mod Carros): no mundo 11 do `ComposicoesTest`, as 252 rodovias
    perto das 115 metrópoles (5.046 carros, 85 rodovias com bloqueio militar): a Frota inteira, as peças soltas de cada carro (a roda
    só pelo sorteio dela) e os pneus do acostamento (sem o rumo e a rolagem) saem iguais ao main de antes da 2ª rodada (f19eb59, medido
    num worktree temporário com a mesma conta), trecho a trecho; em 3 rodovias as reservas dos bloqueios militares mudaram com as bases
    novas, e mesmo assim a Frota saiu igual. O resto do mundo não lê as bases nem os bloqueios (o `BasesTest.oRestoSaiIgualComOuSemAsBases`).
  - o custo, medido contra o main (o mundo 11 do relevo): o desenho da base aérea de 75 para 125 ms (o núcleo maior), o do batalhão de
    38 para 57 ms (o acampamento), o do posto igual (27 ms); as plantas das 17 bases e os bloqueios das 115 metrópoles no mesmo tempo
    (8,1 e 1,7 s; eram 8,3 e 2,4 s): uma vez por metrópole, guardados.

## O que é

O pedido do dono (08/10/2026, [[../design/01-capitulo-1-ambientacao]]): "Bases militares e os veículos associados: jeeps,
helicópteros, aviões militares e caminhões militares. Essas aparições de bloqueios militares devem ser bem menos frequentes que as da
polícia nas cidades e as vamos incluir nas rodovias em pontos específicos." Em 15/10/2026 ele autorizou fazer em sequência, como base
para revisar, a velocidade acima da perfeição. Os veículos já existiam ([[09-os-carros]], "Os veículos militares": a API `Militares`);
esta rodada fez as BASES e os BLOQUEIOS. O plano é o `docs/design/estudos/expansao/militares.md`; os números e as formas daqui são
**proposta do agente**.

## Onde fica a base (Bases, a conta pura)

> **Desde a J2 (26/11/2026):** o "raio" das folgas desta página é o do DISCO do povoado, 30% maior na área no jogo (a metrópole
> de 433 a 593, a vila de 103 a 171, a ruína de 16 a 39; [[08-cidades-e-estradas]]): a base sai mais longe do centro, o sorteio é o de antes e o lugar foi medido de novo
> (o `SitiosNoMundoEscaladoTest`).

- QUEM TEM: a **metrópole**, pelo dado da semente dela com o sal próprio (`Bases.CHANCE`, 30%); uma parte não acha lugar. O PORTE (na 1ª
  rodada; a 2ª está acima): o **posto** (50%), o **batalhão** (35%) e a **base aérea** (15%, só nas metrópoles de raio 465 ou mais; nas
  outras, o batalhão). Os núcleos: o posto 76 × 80, o batalhão 120 × 96, a base aérea 196 × 128 (236 × 184 desde 16/10/2026; o comprimento
  da portaria para o fundo, a largura de través).
  **Medido (16/10/2026, `BasesTest`, os mundos de teste 11 e 22 da indústria, com o `Rodovias` inteiro):** 34 de 247 metrópoles com base
  (13,8%; o plano pedia ~15%), 20 postos, 11 batalhões e 3 bases aéreas.
- ONDE: a raio + folga do centro (as folgas 150, 230, 330 e 450 a partir da sorteada), num dos 16 rumos a partir do giro, o núcleo
  alinhado ao mundo e a PORTARIA na ponta de perto da cidade. O primeiro candidato que passa: longe dos vulcões (640), das outras
  cidades (raio + 140; o Voronoi com 20), das rodovias (48), dos trilhos (80) e das reservas da ferrovia (64), das ruínas (raio + 36), dos
  aeroportos (160 do alcance, 64 do acesso), das pistas de terra (64), das quedas (56), dos **distritos industriais** (48 do alcance) e
  dos postos das rodovias (32), com o ACESSO livre (a reta da portaria até a beira da rodovia mais perto, de 56 a 260 blocos, longe dos
  trilhos, das outras rodovias, das cidades e das ruínas, fora dos aeroportos, das pistas, das quedas e dos distritos) e o chão cru com
  no máximo 16 de desnível na grade de 24 (H é a mediana). **Medido:** o acesso escolhido de 188 blocos em média; o que mais recusa é o
  acesso (1.310 de 2.241 candidatos nos dois mundos).
- A ORDEM DE LEITURA (o nível 3): o sítio lê os povoados, a ferrovia, os aeroportos, as caixas das pistas de terra, das quedas, dos
  distritos industriais e dos postos, e o chão cru. **Ninguém lê as bases** (só as obras do chunk, os veículos, o terreno reservado, os
  bloqueios das entradas e o dev). Os sorteios: o sal `SAL_BASE`, os canais 1750 a 1763 (`Bases.CANAIS`).
- Desde 16/10/2026, os PRESÍDIOS fora das cidades (o nível 4) leem as bases e os bloqueios militares: o núcleo do presídio fica a 48 do
  alcance de uma base, e a junção do acesso dele, a 16 da caixa de um bloqueio militar ([[08-cidades-e-estradas]], "O presídio fora da
  cidade"). As bases não leem os presídios: nada daqui muda.
- O `BasesDoMundo.trechoDaJuncao` achava o trecho da junção pelo `(long)` da semente guardada no `double[]` do acesso, que perde os bits
  de baixo ([[../aprendizados/a-semente-no-double-perde-os-bits]]): o trecho nunca era achado, e a junção caía no plano B, o chão cru.
  Consertado em 17/10/2026 (a frente 1C, "As correções do chão"): compara como double, e a junção fica no greide da rodovia.
  O mesmo no `IndustriasDoMundo` ([[15-a-industria]]).

## A planta e os desenhos (PlantaDaBase, DesenhosDaBase)

- `PlantaDaBase` (uma por base, guardada no `BasesDoMundo`): a OBRA do núcleo inteiro (a `Obra` e a `Colocada` do pacote industria,
  com a frente para a portaria), o acesso escolhido (o primeiro candidato que não passa num posto nem na mistura de outra base), a
  altura da junção, o estado (de 0,3 a 0,9), os veículos e os marcos no mundo, o BLOQUEIO do acesso e o que cada coluna é
  (`PlantaDaBase.Chao`: o núcleo em H, o acesso de 7 de asfalto, o talude dele de 6, a mistura de 16).
- `DesenhosDaBase` desenha o núcleo inteiro (u de través, v da portaria para o fundo, a rua da portaria no meio):
  - em toda base: a **cerca dupla** (dois alambrados nos mourões, a 1 e a 4 da borda, a CONCERTINA em cima e rolos dela no chão entre os
    dois; os rasgos pelo estado), a **portaria** (a cancela de tubo, caída às vezes; o portão de uma folha só; as duas guaritas com o
    holofote apagado; os sacos de areia na frente delas e em chicana na rua; o mastro sem bandeira), a **rua** da portaria, as **torres
    de vigia** nos cantos (1 no posto, 2 no batalhão, 2 a 3 na base aérea; a viga, a treliça, o piso de grade, a cabine de tábuas, o
    teto de chapa, a escada de mão e o holofote; às vezes caída, deitada no chão), o **pátio das viaturas** (o asfalto com as vagas
    pintadas; os jipes, os caminhões e os blindados atravessados para a rua, 25% das vagas vazias, o chão queimado debaixo do
    destruído), os **alojamentos** de 2 andares (1 a 2, 2 a 4, 3 a 5), o **paiol** (o bunker de concreto com a porta de aço, o entulho
    em rampa nos lados, os sacos de areia na frente) e as **casamatas** de sacos de areia (2, 3 ou 4);
  - no batalhão e na base aérea: o **hangar** (o galpão de frente aberta, o pátio de asfalto na frente, um veículo dentro e às vezes um
    jipe na porta), o **heliponto** de 17 × 17 (a borda amarela e o H branco, o anel de cascalho do rotor; o helicóptero em 75%), o
    **refeitório** e os **tanques** de combustível deitados nos berços (vazios);
  - na base aérea: a **pista** de placas de concreto (18 de largura, as faixas brancas da cabeceira, o eixo tracejado) e o **pátio das
    aeronaves** com o avião de **transporte** (o curto ou o longo) e o **caça** na cabeceira em 60%.
  - O ESTRAGO: um prédio **bombardeado** (a cratera no alojamento ou no refeitório, o entulho em volta, fora da rua, o chão queimado;
    em 30% a 60% das bases, mais no estado ruim), a torre caída, os rasgos da cerca. Depois, o suporte da `Obra` (nada voando).
  - Os materiais novos (no fim do `Material` da indústria: o código das obras de antes não muda): `SACOS_DE_AREIA`, `CONCERTINA`,
    `HOLOFOTE`, `BARREIRA`, `PINTURA_BRANCA`, `PLACA_DE_CONCRETO`, `CHAO_QUEIMADO`. Sem água, sem fogo, sem palavra, sem insígnia: a
    letra do heliponto é a única (como a do hospital).
- **Medido (`PlantaDaBaseTest`, 60 desenhos de cada porte):** nada voando nos 180; as partes nunca se sobrepõem e cabem na cerca de
  dentro; o pátio em 60 de 60, o heliponto e o hangar sempre no batalhão e na base aérea, a pista só na base aérea; a rua da portaria
  sempre passa (2 colunas livres no mínimo); 1.884 veículos pedidos (728 jipes, 636 caminhões, 223 blindados, 205 helicópteros, 60
  transportes, 32 caças), todos no chão livre.

## Os bloqueios militares (BloqueiosMilitares)

- **Os pontos específicos:** (1) na **entrada das metrópoles**: na rodovia que chega, de 80 a 220 blocos antes da borda, em
  `CHANCE_NA_ENTRADA` (42%) das pontas sorteadas (o sorteio próprio, o sal `BloqueiosMilitares.SAL`, os canais 1790 a 1792); (2) no
  **acesso de cada base**, sempre, na estrada dela, a ~26 da junção com a rodovia. O bloqueio na cabeceira das pontes ficou no corte.
- **O que tem:** a linha de CONCERTINA atravessada antes, as BARREIRAS de concreto em chicana (uma de cada lado, desencontradas), o
  CAMINHÃO militar atravessado, o JIPE de lado (85%) e o BLINDADO (40%), os ninhos de SACOS DE AREIA nos dois acostamentos (2 de altura,
  as pontas dobradas, o holofote apagado num deles) e a FILA de carros civis parados antes, na mão de quem chegava (de 3 a 8 na rodovia,
  0 ou 1 no acesso da base).
- **Onde não:** num trecho destruído (só o miolo: o carro da fila que cair num pedaço destruído fica sem), na ponte ou no corte fundo (o
  greide a mais de 3 do chão cru), a menos de 30 de outra rodovia (a junção), a 36 de um trilho, a 24 de um posto, numa reserva da
  sinalização da rodovia, a menos de raio + 40 de uma cidade, nem a 16 do alcance das pistas de terra, das quedas, dos distritos, das
  bases e dos aeroportos, nem do acesso de um aeroporto (os acessos deles chegam na rodovia ou correm ao lado dela; o do aeroporto entrou
  na revisão de 16/10/2026).
- **"Bem menos frequentes" (medido, `BloqueiosMilitaresTest`, os mundos 11 e 22):** 128 nas entradas (de 229 pedidos) e 34 nos acessos
  das bases = 162; a polícia esperada nos dois mundos pela regra dela (1 + raio / 150 por metrópole e o do presídio, com os 94% medidos
  no `BloqueiosTest`, e 17,5% das vilas) é ~1.402: **1 militar para cada 8,7 policiais** (a meta do plano, ~1 para 8). As recusas: a ponte
  ou o corte 450, o destruído 264, o acesso de outro 101, o posto 68, a sinalização 10.
- **No mundo:** as peças são escritas no fim do `Estrada.place` (`ObrasDaBase.pecas`, depois do mobiliário: a rodovia já está
  pronta), cada uma no chão firme da própria coluna (descendo pelas folhas e troncos de uma árvore da beira); desde 17/10/2026, os sacos
  dos ninhos no nível da parede, com o nicho e o calço ("As correções do chão"). As reservas ({estação de, até, lado de, até}) vão para a Frota da rodovia
  (`BasesDoMundo.reservas`, somadas às dos bloqueios policiais no `Frota.daEstrada`): o carro sorteado ali é descartado (o sorteio não
  muda); a reserva vai de través até a meia pista + 4,1, cobrindo os ninhos de sacos de areia dos acostamentos (a revisão de 16/10/2026:
  o Estacionar não apaga os sacos, e o carro largado na beira ficaria atravessado neles). Os veículos são do mod Carros (`NaBase`).

## Os veículos (NaBase, no mod Carros)

Os da base pela `Militares.montar` (a pintura pela semente da base: os da mesma base combinam), o transporte pela `Militares.transporte`;
os do bloqueio na rodovia pela pose da Frota (`Frota.naPista`: o chão e a inclinação da pista) e, se militar, refeitos por cima com o
estado dele; os da fila, os carros comuns (o hatch, o sedã, a picape, a van, o caminhão baú); no acesso da base, o civil pelo
`NaIndustria.deServico`. Um veículo que encostaria num anterior do mesmo lugar (a Pegada) fica sem; o carro da fila que encostaria no da
frente (o caminhão baú tem 9,5 blocos e a fila anda de 7 em 7) vira um hatch no mesmo lugar (a revisão de 16/10/2026: antes, ~13% dos
veículos dos bloqueios se perdiam assim). Posto pelo gancho `Estrada.DEPOIS`,
depois dos de antes, só onde está livre. **Medido (`NaBaseTest`, o mundo 11 do `ComposicoesTest`):** 179 de 179 veículos das 26 bases
montados (nenhuma base aérea nesse mundo), nenhum par na mesma coluna; nos 85 bloqueios das entradas, 200 militares e 395 civis postos de
685 pedidos (87%) na 1ª rodada, 200 militares e 426 civis (91%) depois da revisão; 1.685 carros da Frota nas rodovias deles e nenhum em cima de um bloqueio.
**Medido (`MilitaresSemSobreposicaoTest`, a revisão de 16/10/2026, os mundos 11 e 22 do `ComposicoesTest`):** nas 54 bases e nos 213
bloqueios, nenhum veículo com a lataria num bloco sólido da obra ou numa peça do bloqueio (fora a barreira, que o Estacionar troca);
nenhum par de bloqueios encostado; nenhuma peça no alcance ou no acesso de um aeroporto; e o transporte de 4 bases aéreas (40 seções),
procurado mais longe, sem seção em cima de algo nem fora do núcleo.

### A frente 2C nas bases (a decoração parte 3, a onda 2, 30/10/2026; o `NaBase2C`, no mod Carros)
Um passo depois do `NaBase` (o `NaBase.perto` pede o `NaBase2C.daBase` e o `NaBase2C.doBloqueio` em cima da lista de antes; na
`RegraDa2C.naRegraDeAntes`, a lista de antes, exata). Tudo é proposta do agente:
- **O CAÇA EM MANUTENÇÃO** (`caca_em_manutencao`, MI 24): o caça de cada parte "hangar_do_caca" do desenho (o retângulo no mundo pela
  `Colocada`) ganha, em 70% deles, de 1 a 3 acessórios de solo (os calços amarelos nas três rodas, os três macacos tripé debaixo do nariz e
  das asas, a tubeira aberta com as tampas do motor levantadas, as vedações vermelhas das tomadas e da tubeira com as fitas, a lona do canopi,
  a escada de embarque encostada); o da "linha_de_voo", a escada em 15%, os calços em 30%, as vedações em 20%. Os calços, a escada e os
  macacos só com o trem; a lona do canopi só com o canopi fechado; nada no destruído. No chão do hangar, a TURBINA FINA no berço (35%), o
  CANOPI SOLTO (20%) e o TANQUE no carrinho (25%), cada um no primeiro lugar livre de dentro do hangar. O calço e o macaco tripé são os
  desenhos compartilhados do `lab/veiculos/_patio.py` (a 4C e a 4A usam).
- **OS PERTENCES LARGADOS NA REVISTA** (`pertences_largados`, MI 34): em 20% dos bloqueios das "entrada" (nunca no rompido), no acostamento
  do lado de quem chegava, entre a barreira e o primeiro carro da fila: o monte de 6 a 14 malas (as novas e a de hoje, metade abertas), a
  bicicleta deitada em 40%, o porta-malas do primeiro carro da fila aberto em 50% e a mancha `REVISTA` da `Carga` para a decoração. A mesa e a
  cadeira de campanha ficam para a onda 4.

**Medido** (o `Frente2CTest.oCacaEmManutencaoEOsPertencesNasBases`, nos mundos 11 e 22, 30/10/2026): 56 bases, 377 caças, 127 com os
acessórios de solo (34%), 11 no macaco; 73 peças no hangar do caça, nenhuma dividindo coluna com um veículo da base; a 2C só acrescenta as
peças (a lista de antes fica). 138 bloqueios das entradas (sem os rompidos): os pertences em 33 (24%), 326 malas (9,9 por cena). O
`MilitaresTest` confere o caça novo: o raio, as medidas, o pé no chão (sem os cubos girados) e a ponta de cada uma das 9 pernas dos 3 macacos
tripé, girada, em y = 0.

### A frente 4C nas bases (a decoração parte 3, a onda 4, 06/11/2026; o `NaBase4C`, no mod Carros)
Um passo depois do `NaBase2C` (o `NaBase.perto` pede o `NaBase4C.daBase` e o `NaBase4C.doBloqueio` em cima da lista da 2C; na
`RegraDa4C.naRegraDeAntes`, a lista de antes, exata; os sais `0xCA77_0085` e `0x0086`). Tudo é proposta do agente ([[09-os-carros]], "A
decoração parte 3, a frente 4C"):
- **AS VIATURAS CARREGADAS** (`viaturas_carregadas`, MI 39: "quebra o trio que se repete"), a troca no lugar de 35% dos jipes, caminhões e
  blindados de rodas no chão: o JIPE com a antena de chicote, com a pá e a picareta, ou o jipe ambulância (as macas e a cruz); o CAMINHÃO com as
  mochilas, com a lona enrolada ou com a carga escorregada pela guarda de trás aberta (o chão de trás livre); o BLINDADO com a escotilha ou a
  rampa abertas (o de dentro à mostra).
- **O HELICÓPTERO** (`helicoptero_amarrado_e_de_resgate`, MI 27): o AMARRADO (30%: as pás nas meias, as cordas, as capas em metade), o DE
  RESGATE (20%: a cruz, as macas, o guincho em metade, a porta da direita aberta), o de cauda partida ESCORADO e o de porta aberta com os
  bancos da tropa; e A PÁ DO ROTOR SOLTA (`pa_do_rotor`, MI 23) junto de 85% dos helicópteros sem rotor (deitada, torta, partida em duas ou
  nos cavaletes no hangar), no chão livre do desenho a 2 a 6 blocos dele.
- **OS VEÍCULOS NOVOS**, cada um no chão livre de uma parte do desenho (o piso sem obra em cima: o `PlantaDaBase` e o `Obra.Pronta.em` com o
  `Material.NADA`), sem encostar em ninguém: o CAMINHÃO-TANQUE MILITAR (MI 36) numa vaga vazia do pátio (35% delas, até 2 por base), ao lado dos tanques de
  combustível (55%) e na LINHA DE VOO, ao lado de um caça a 9 a 11 blocos, com a mangueira puxada até ele (30%); o CAMINHÃO COM O SHELTER
  (MI 37), o das comunicações junto das antenas (40%, o mastro deitado e os racks), a AMBULÂNCIA junto da barraca hospital (50%, a cruz, as
  macas, a porta aberta ou no chão) e o SHELTER APEADO nos macacos (a PECA_SHELTER: 40% das antenas, rente a elas ou a 4 a 12 blocos, e um
  quarto das vagas vazias do pátio); o REBOQUE DE UM EIXO (MI 38) no pátio,
  solto ou ENGATADO no jipe (20%: o olhal no gancho de trás dele, a menos de meio bloco), e no acampamento (55%: a cozinha de campanha, o
  gerador, o tanque d'água, a carga com e sem a lona, a torre de luz). O grau de cada veículo novo: o parado (70%), o avariado (22%), o
  destruído (8%, o queimado de hoje), pelo `Militares.montar` (a pintura da base).

**Medido** (o `Frente4CTest.nasBasesAsViaturasCarregadasOHelicopteroEOsNovos`, nos mundos 11 e 22, 06/11/2026): 55 bases, 243 jipes, 179 helicópteros. As
carregadas: o jipe com a antena 39, com a pá e a picareta 32, o ambulância 12; o caminhão com as mochilas 38, com a lona enrolada 19, com a
carga caída 2; o blindado com a escotilha 13 e com o de dentro 7. O helicóptero com o rotor amarrado 40 (as capas 20), o de resgate 62 (o
guincho 36), o escorado 6, a tropa 6; a pá do rotor 49 (inteira 27, partida 10, torta 8, nos cavaletes 4). Os novos: o caminhão-tanque
militar 40 (a mangueira puxada até o caça 31, as bocas abertas 1), o do shelter 15 (as comunicações 12, a ambulância 3; a porta aberta 4,
no chão 2), o shelter apeado 10 (18% das bases), o reboque 55 (engatado no jipe 45; a carga 17, com a lona 11, o tanque 13, o gerador 9, a
torre de luz 16). Cada um no chão livre do desenho, nenhum encostado noutro veículo da base.

### A base por dentro da 4A (a decoração parte 3, a onda 4, 10/11/2026; o `Base4A`, na decoração)
Um pós-passe com o sorteio próprio em cada cômodo da base, depois do da 2S (o `InterioresDaBase.local`; a chave `RegraDa4A`; ⚑ proposta do
agente; [[14-a-decoracao]], "a frente 4A"): só ACRESCENTA e TROCA NO LUGAR a variante.
- **O rancho**: o CALDEIRÃO BASCULANTE na parede da cozinha (50%, ao lado do fogão industrial; o par emendado em 30%).
- **O hangar do caça e a garagem**: a PLATAFORMA DE MANUTENÇÃO na beira do meio reservado (o lugar do caça e do caminhão: "ao lado do nariz
  ou da asa"), senão encostada (60% e 40%, a tombada de frente em 10%); o MACACO DE AVIÃO perto do caça (30%).
- **A torre e a sala de rádio**: o CONSOLE DE RADAR (80% das cabines da torre, 25% das salas) e a CENTRAL DE RÁDIO MILITAR (as variantes 3 e 4
  da 2A, oliva com a chave de Morse e a saqueada: 50% das salas de rádio; o corte da 2A).
- **O alojamento, a sala de rádio e a garagem**: o ARMÁRIO DO SOLDADO (a variante oliva do armário de aço de hoje: a base 6 num guardado),
  fechado com o porta-cadeado, aberto e revirado (o aberto da partida às pressas da 2S vira o oliva aberto) ou arrombado, em 85% dos
  armários do alojamento e 50% dos outros; o BAÚ DE MADEIRA CRUA (12% dos baús fechados; o corte da 2S); os MIÚDOS DE VERDADE (a latinha, a
  PET, o jornal: 25% dos cômodos; o corte da 1F).
- **Medido** (o `Frente4ATest`, as 3 × 40 bases do `InterioresDaBaseTest`; 10/11/2026): 33.131 móveis de antes no lugar, 3.440 trocados no
  lugar (o armário do soldado e o baú), os novos: o caldeirão 37, a plataforma 122, o console 70, o macaco 26, a central militar 46, os
  miúdos 384; nenhum móvel de antes saiu, e nenhum da 4A na célula de um militar da 2S (os coturnos, o equipamento e as caixas, o bloco das Ruínas no chão, contam como ocupados: a rodada do módulo inteiro achou um móvel da 4A na célula dos coturnos).

## A prova de que o resto fica igual

- `BasesTest.oRestoSaiIgualComOuSemAsBases`: os aeroportos, as pistas de terra, as quedas, os distritos industriais, os postos das
  rodovias e os bloqueios policiais de 6 metrópoles de um mundo saem iguais (328 linhas do retrato desde a revisão de 16/10/2026; eram 172)
  com as bases e os bloqueios militares calculados antes e sem eles: ninguém lê as bases.
- `BasesTest.oChaoSoMexeNoAlcanceLongeDasCidades`: fora do alcance, o chão é o natural (o `alvo` devolve o natural); dentro, nenhuma
  coluna mexida a menos de raio + 10 de uma cidade (72.935 colunas conferidas, de 2 em 2).
- `NaBaseTest`: as rodovias sem bloqueio militar não recebem reserva nenhuma (190 no mundo 11): a Frota delas é a de antes; e o
  `FrotaSemAQuedaTest` (os hashes de antes e do M4A3) continua passando.
- O que mudou de propósito fora das bases: a Frota das rodovias com bloqueio (os carros em cima da reserva saem) e o terreno reservado (a
  cratera e o espinho da Terra não nascem no alcance de uma base).

## Os ganchos

As linhas nos arquivos centrais: o `Estrada.place` (o chão e a obra das bases depois dos distritos; as peças dos bloqueios depois do
mobiliário), o `DevilsDenRuinas` (o bloco e o terreno reservado), o `Rodovias` (o acessor `vulcoes` e o `bases`: o `BasesDoMundo` fica guardado no
próprio Rodovias, e não num mapa estático que o prenderia na memória), a `Frota.daEstrada` (a reserva), o `DevilsDenCarros` (o `NaBase`) e o `DevilsDenDev` (o `IrNaBase`). O pacote industria
ganhou os materiais novos e tornou públicos uns ajudantes (o `Desenhos.predioSimples`, o `galpaoSimples`, o `Industrias.pesado`...),
sem mudar o que eles fazem.

## Os blocos novos

Os **sacos de areia** (`BlocosMilitares.SACOS_DE_AREIA`, a `PecaVirada`: a parede de três fiadas desencontradas ao longo de x quando a
frente é o norte), a textura da lona e o modelo saem do `lab/gera_militar.py`. Desde 16/10/2026, o mesmo script faz os do acampamento
(a 2ª rodada, acima): a lona verde e a areia (a rampa de 45 graus é o pano de 1 px girado de canto a canto, com a bainha de cima; a
colisão é a escada de quatro degraus finos por baixo dele), a vara, o catre, a mesa dobrável, os galões, a caixa militar, o varal e o
lixo. A lona e o varal são recortados (`DevilsDenRuinasClient`: a rasgada tem os furos, o pano do varal a barra desfiada); o varal e o
lixo não têm colisão.

## Os testes, as prévias e o roteiro

- `BasesTest`, `BloqueiosMilitaresTest`, `PlantaDaBaseTest` (Ruínas), `NaBaseTest` e `MilitaresSemSobreposicaoTest` (Carros): os
  números acima. Desde 16/10/2026: o `BasesTest` confere ~1/3 de bases aéreas (de 25% a 45%); o
  `BloqueiosMilitaresTest.oAcampamentoFicaAtrasDosSacosForaDaPista`, o acampamento longe da pista, fora das cidades, dos postos e do
  núcleo, no chão a até 1 do nível (desde 17/10/2026; o nível a até 5 do asfalto, e em 80% ou mais dos bloqueios das entradas), sem
  nada voando, só com os materiais dele, com a barraca e o ninho; o `MilitaresSemSobreposicaoTest`,
  nenhum veículo dos bloqueios numa coluna do acampamento (os mundos 11 e 22 do `ComposicoesTest`: 55 bases, 214 bloqueios, 214
  acampamentos, 2.373 veículos, nenhum dentro da obra, de uma peça ou do acampamento; o transporte de 4 bases aéreas, 38 seções, nenhuma em
  cima de algo); o `NaBaseTest` (o mundo 11 do `ComposicoesTest`, plano): 507 de 507 veículos das 27 bases montados, 20 transportes, 181
  caças e 88 helicópteros.
- `PreviaDaBaseTest`: as prévias de cima sem o jogo (uma base de cada porte, o bloqueio do acesso de cada uma e dois das entradas, com o
  acampamento), na pasta da variável DEVILSDEN_PREVIAS. Algumas, em `docs/design/fotos/militares/` (16/10/2026).
- `PreviaDoAcampamentoTest` (16/10/2026), com a perspectiva isométrica do `PreviaIso` (a lona em rampa é a cunha, os veículos são
  caixas): o acampamento sozinho (duas barracas novo, duas estragado, uma), os de três bloqueios das entradas e o do acesso de uma base
  (de cima e em perspectiva), o de dentro de uma base aérea, e a base aérea desenhada inteira de cima, o pedaço dos hangares e a torre de
  controle em perspectiva. Sete delas em `docs/design/fotos/militares/` (os `previa_2a_*.png`, 16/10/2026).
- `/dd base ir CENA INDICE VISTA DIST ALT`, `/dd base contar RAIO NOME`, `/dd bloqueio_militar ir INDICE VISTA DIST ALT` e
  `/dd bloqueio_militar contar RAIO NOME` (o `IrNaBase`, em [[05-ferramentas-de-teste]]). Desde 16/10/2026: `/dd base_aerea ir CENA
  INDICE VISTA DIST ALT` (o mesmo, só nas bases aéreas), as cenas `linha_de_voo`, `hangar_do_caca` (a vista `outro_lado` olha a boca do
  hangar), `torre_de_controle`, `helicopteros` e `acampamento`, e `/dd bloqueio_militar acampamento INDICE VISTA DIST ALT` (o acampamento
  do INDICE-ésimo bloqueio mais perto que tem um; a `frente` é a via); o contar dos bloqueios diz os acampamentos. Desde 17/10/2026, o
  `acampamento` aceita no fim o CHAO (corte, aterro ou plano: só os acampamentos 2 ou mais acima do asfalto, 2 ou mais abaixo, ou a até 1
  dele), e a mensagem diz o nível, o asfalto, o chão e as colunas da rampa.
- O roteiro `mods/dev/roteiros/militares-bases.txt`, num mundo NOVO (teste_militares_aerea, 16/10/2026: a base aérea mais perto inteira,
  a pista, a linha de voo, um hangar aberto, a torre, os helicópteros, o transporte, o acampamento de dentro; o acampamento de um bloqueio
  de frente, de 3/4 e de cima, e o bloqueio inteiro com ele): ainda não rodado (nada fotografado no jogo).

## O que ficou fraco (para a revisão do dono)

- Visto só nas prévias da conta: nenhuma foto no jogo ainda (nem da 1ª rodada, nem da 2ª).
- A proporção das bases aéreas depende do relevo: ~1/3 no relevo calibrado pelo jogo dos testes; num chão plano, quase todas (a base
  aérea, a maior, é a que mais acha lugar quando tudo é plano).
- A arrumação das partes é a primeira que cabe (com o começo sorteado): a base não tem ruas internas além da da portaria e às vezes fica
  com pátio vazio demais (o lado de dentro da base aérea, sobretudo); o refeitório não coube em ~30% dos batalhões; o acampamento de
  duas barracas não cabe em parte dos batalhões (fica o de uma).
- O hangar dos caças é de chapa em degraus (o arco feito de blocos inteiros); a garagem das viaturas ainda é o galpão da indústria (o
  telhado de telha).
- A lona em rampa é o pano girado a 45 graus no modelo: no jogo, a luz e a colisão (os degraus finos) podem ler diferente da prévia.
  A barraca é baixa (a cumeeira a 2 do chão): o jogador não fica de pé dentro dela, só agachado (a revisão, 16/10/2026).
- A escada de mão da torre de controle termina debaixo da laje da cabine (não há alçapão): é de olhar, não de subir (a revisão).
- O acampamento fica sem lugar em ~1 de cada 8 bloqueios das entradas e em ~1/6 dos acessos das bases (o chão que varia mais de 1, ou
  longe do nível da via); no chunk, a coluna do desenho a mais de 4 do nível fica sem a parte dela. A rampa falta em ~1/3 dos
  acampamentos acima da via. O acampamento fica alinhado ao mundo (na via torta, só com uma barraca).
- Os sacos de areia ficam num nível só desde 17/10/2026 (a escada saiu); na rodovia diagonal, a parede ainda anda coluna a coluna (os
  dentes da diagonal), e ~9% dos sacos (os que caem a mais de 2 do nível) não saem.
- Fora desta rodada (o plano, "6. O tamanho e o corte"): o loot "militar" do paiol e das caixas, o ouriço, a trincheira, o bloqueio na
  cabeceira das pontes e o muro de concreto do batalhão (todos com a cerca dupla de alambrado).

Vizinhos: [[08-cidades-e-estradas]] · [[09-os-carros]] · [[15-a-industria]] · [[00-mapa]]

> **A J2 (28/11/2026), a revisão:** a regra dos bloqueios cobre DUAS RODOVIAS SEGUIDAS (a passagem de uma caminhada por um nó), não a
> caminhada inteira de 10 km. A vista é filtrada pela polilinha antes de montar (o mesmo resultado: os 207 bloqueios à vista das 3.663
> consultas); os bloqueios crus montados caem de 623 para 559 (metrópoles) e de 70 para 53 (bases). O custo cai na geração do mundo, não no
> tique. No save velho, as bases e os bloqueios também andam com o disco, e os que a regra tira somem só nos chunks novos.
