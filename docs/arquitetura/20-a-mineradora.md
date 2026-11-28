---
title: A mineradora — a pedreira de brita parada na franja das metrópoles, com o minério de ferro empobrecido do dono (a frente 1M da decoração parte 3)
atualizado: 26/11/2026
cobre: mod Ruínas (o pacote mineradora — Mineradoras, MineradorasDoMundo, PlantaDaMineradora, DesenhosDaMineradora, ObrasDaMineradora, TrechoDeCorreia, PedraDaMina, PoDePedra, RegraDoArranjo —, BlocosDaMineradora, o bloco da 1M do Material e da ObrasDaIndustria.estado, client/CamadasDaMineradora), dev (IrNaMineradora, a fonte variedade/fontes/Mineradora no Fontes.TODAS), lab/gera_mineradora.py, os testes MineradorasTest, PlantaDaMineradoraTest e PreviaDaMineradoraTest e o roteiro d3-mineradora; desde 25/10/2026, o ARRANJO que varia de uma mina para outra (o pedido do dono) com a digital da mina, e a busca do /dd mineradora ir a 32.000 (o roteiro d3-conserto)
---

# A mineradora (a frente 1M da decoração parte 3, 18/10/2026)

O pedido do dono está em [[../design/01-capitulo-1-ambientacao]]: em "Os cortes da variação e a decoração parte 3" (17/10/2026), as
**mineradoras** no mapa, com os veículos próprios e "a chance de aparição igual à dos terrenos sanitários"; em "Sem restrições inventadas"
(18/10/2026), a resposta 6: "o bloco novo do minério de ferro empobrecido", a pedra com pouca pinta de ferro, na mineradora e na carga da
gôndola, nunca solto no subsolo ([[sem-minerios-por-enquanto]]). As linhas executáveis são as da 1M na lista da decoração 3 e o plano é o
`docs/design/estudos/decoracao3/plano-onda1.md` (4.1). **Tudo aqui é proposta do agente**, salvo o que está entre aspas; os números medidos
têm a data.

## Como funciona

> **Desde a J2 (26/11/2026):** o "raio" das folgas desta página é o do DISCO do povoado, 30% maior na área no jogo (a metrópole
> de 433 a 593, a vila de 103 a 171, a ruína de 16 a 39; [[08-cidades-e-estradas]]): a mina sai mais longe do centro, o sorteio é o de antes e o lugar foi medido de novo
> (o `SitiosNoMundoEscaladoTest`).

### O sítio (Ruínas: `Mineradoras`, no molde do aterro sanitário)
- **Quem tem:** só a metrópole, pelo dado com o `SAL_MINERADORA` (o canal 2100) abaixo da `CHANCE` (72%); uma parte das sorteadas não
  acha lugar. A chance foi calibrada no `MineradorasTest` para a mesma FRAÇÃO de metrópoles do aterro sanitário (31%, a medida da
  variação), e não para o mesmo número de código: a mina lê o aterro e perde lugares. 40% das sorteadas são a **grande** (`CHANCE_GRANDE`);
  a grande acha lugar menos vezes: 17 das 76 achadas nos mundos de teste (22%).
- **O lugar:** a busca do aterro ([[17-o-lixo-e-o-aterro]]): as folgas de raio + 300 a 720, os 16 rumos, o acesso de asfalto da portaria
  até a beira da rodovia mais perto (até 400), o chão cru com até 28 de desnível nos pontos medidos. Duas diferenças: o **nível 7** (a mina
  fica a 64 do aterro, a 48 da subestação e a 24 do pé da torre de alta tensão, e o acesso desvia deles) e a **ordem dos rumos**: o
  primeiro é o do lado de fora da metrópole vizinha mais perto, com o desvio sorteado de meio rumo, e depois os vizinhos dele, alternando.
  Assim a mina de duas cidades vizinhas não fica no corredor entre elas, por onde a rodovia passa (sem isso, uma caminhada de 10 km via
  duas minas: o `MineradorasTest` mediu).
- **A rocha:** perto do distrito industrial com os silos (o `Industrias.TipoDePlanta.SILOS`), o calcário em 60%; senão o granito 55%, o
  basalto 35% e o calcário 10%. O estado de 0,25 a 0,9. O **morro** (o chão cru da metade de trás acima de H) diz se a cava é de encosta.
- **A ordem de leitura (o nível 7):** lê os povoados, a ferrovia, os aeroportos, as pistas, as quedas, os distritos, as bases e os
  bloqueios militares, os presídios, os postos, os aterros, as subestações e as torres; ninguém de antes lê as minas (a prova: o
  `MineradorasTest.oRestoSaiIgualComOuSemAsMinas`). Os canais 2100 a 2114 (o sítio) e 2115 a 2149 (a planta), do plano-onda1.

### O arranjo: a planta varia de uma mina para outra (o pedido do dono, 25/10/2026)
O dono, em [[../design/01-capitulo-1-ambientacao]] ("A volta ao Max e as decisões da onda 1 da decoração 3"): "a planta da mineradora
varia de uma mina para outra (espelhar e girar a cava, trocar o lugar do britador e das pilhas)". Até ali toda mina saía com o mesmo
arranjo. Agora, pela semente da mina (o canal 2129, `C_ARRANJO`, um sorteio para cada um, em metade das minas: proposta do agente):
- **o ESPELHO:** a planta inteira espelhada no eixo da portaria (o meio da frente, por onde o acesso chega): o estacionamento, a oficina, a
  britagem e a cava trocam de lado. Só a conta de local para o mundo sabe dele (`mundoDaColuna`, `local`, `mundo`, `yaw` e `rumo`); as obras
  ficam no lugar espelhado e de pé como sempre (a Colocada só gira);
- **a TROCA da britagem:** o britador (com o deck e a rampa dele), as correias, as pilhas (a de pó de pedra e a de brita trocam de lado), o
  silo de expedição e as pilhas soltas da grande vão para o outro lado da pista, espelhados ali; o estacionamento e a oficina ficam;
- **o GIRO da cava:** a rampa desce ao longo da parede da FRENTE da cava (do canto da boca para o outro lado), e não da do lado; a boca fica
  no mesmo canto e a estrada de mina chega nela como antes; as bancadas que cabem contam o comprimento ao longo da rampa (a grande girada
  pode ficar com 3 em vez de 4); o desabado foge da parede da frente, e o marco do minério na face da rampa fica depois do fim dela.
- **As obras espelham com a planta** (a revisão do arranjo, 30/10/2026): a `Colocada` só gira, e na espelhada a guarita e a oficina iam
  para o lugar espelhado com o desenho de antes (a porta da guarita e o portão da oficina davam para a cerca; o mourão da cancela, do lado
  oposto ao da guarita). A guarita, a cancela e a oficina saem espelhadas (`DesenhosDaMineradora`, com o `espelhada`): a porta para a pista,
  o mourão do lado da guarita, o portão para o pátio (o `PlantaDaMineradoraTest.aPortaDaGuaritaEOPortaoDaOficinaDaoParaDentro`, no
  mundo, nas 76 guaritas e 17 oficinas). O britador, o silo e o escritório ficam como são (o que não é simétrico neles é só a cara).
- Com o lado da rampa de antes (`C_RAMPA`), são 16 arranjos; nas 76 minas dos mundos de teste saem 15 (espelhadas 33, trocadas 46, giradas
  42). O `/dd mineradora ir` e o `contar` dizem o arranjo (`PlantaDaMineradora.arranjo()`), e a assinatura da `Mina` (o medidor) também.
- **Quem lê as posições:** os caminhões (o `NaMineradora` do mod Carros) vêm do `lugaresDoCaminhao`, que já sai no mundo: seguem o arranjo
  sem mudar nada lá (o `NaMineradoraTest` passa); a carga da gôndola é só a arte do bloco (não lê a mina).
- **A digital e a prova do limite** (o `PlantaDaMineradoraTest`): a digital das minas do mundo 11 (coluna a coluna do núcleo, as obras, as
  correias, os cavaletes, os caminhões e os marcos) era `0x3AE1D0BAD56F236D` em 38 minas e 937.632 colunas (o código de 18/10/2026) e passou a
  `0xEE6A0C9F8C5FB70C`, de propósito, e a `0x8BD07C2EB8FDD62D` com as obras espelhadas (30/10/2026); na regra de antes
  (`RegraDoArranjo.naRegraDeAntes`), as plantas feitas de novo dão a de antes, exata (só o arranjo mudou). O sítio não muda (o
  `MineradorasTest` passa igual), e as outras digitais do build ficam iguais. Dentro da regra de antes, o `MineradorasDoMundo` não lê nem
  guarda a planta (a de antes guardada valia para o teste que viesse depois).

### A planta (`PlantaDaMineradora`, numa caixa local u ao longo da frente e v para dentro, girada para o mundo)
- **O tamanho:** a pequena de 120 a 132 × 164 a 176; a grande de 168 a 188 × 236 a 264.
- **A faixa da entrada** (v &lt; 16): a portaria (a guarita e a cancela de tubo do `DesenhosDaMineradora`), a pista, a **linha de
  estacionamento** dos caminhões fora de estrada de frente para a leira e, na grande, o escritório.
- **A praça de britagem:** o **britador** primário (`DesenhosDaMineradora.britador`, 13 × 16): a praça de concreto, a correia de saída no
  chão, o corpo de aço nos pés de concreto com os dois **volantes** de 2 × 2 dos lados (um faltando em 15%) e o motor, o **muro** de arrimo
  de 6 com a boca da calha, o **deck** em H + 6 com as paredes de arrimo, a **moega** de chapa (o rachão velho em 50%, o **matacão** preso
  na boca em 40%), o **batente** listrado de amarelo e preto e o **rompedor** no pedestal (de pé 55%, abaixado sobre uma pedra 35%, caído
  10%); a cabine de comando em 50% dos britadores (a pequena também, desde a revisão de 18/10/2026, como a lista pede). A rampa do deck
  desce de 1 em 4 para o lado da cava.
- **As correias:** do ponto Q na frente do britador saem duas linhas a 22,5 graus (o `trecho_de_correia` inclinado: 6,6 px por bloco, o
  nível de 1 px pelo meio da linha), de 22 a 30 blocos na pequena e 24 a 34 na grande, nos **cavaletes** de viga a cada 6; o estado da linha:
  o esqueleto em ~25% (mais na mina estragada), a correia caída no chão em 8%; na inteira, um bloco em 8 rasgado e um em 4 com a brita.
- **As pilhas:** no fim de cada correia, o cone de 1 em 1,5 (o pó de pedra e a brita; a de brita vira a de **minério** em 60% das minas
  com o minério nas faces), as camadas de 2 px por cima (o `po_de_pedra` e o cascalho das Ruínas: o cone sem degrau); o pó e o rachão na **cor da rocha** da mina
  ("as 3 cores de rocha" da lista; a brita é sempre o cascalho das Ruínas); a **comida pela pá** em
  30% (a parede de pé, nunca do lado da correia) e a **desmoronada** em 20% (baixa e larga); na grande, mais 2 ou 3 pilhas soltas (o rachão,
  a brita, o pó). O **silo de expedição** em 25% das minas (`DesenhosDaMineradora.silo`: a tremonha de chapa de 5 × 5 nas 4 pernas de
  viga, o fundo a 6 do chão, a comporta e o guarda-corpo; o caminhão passava por baixo), ao lado da rampa do deck. E a **oficina** da
  grande (12 × 20, o portão de 6 aberto, a ponte rolante com o moitão, o telhado com os buracos pelo estrago).
- **A cava:** a cava em poço que desce de H: 1 bancada de 6 a 9 na pequena, 3 ou 4 de 6 na grande (as que cabem); a **face** de cada
  degrau em 2 colunas (quase de pé), a **berma** de 4 a 6 com a **leira** de segurança na beira, o fundo; a **rampa** reta de 7 de
  largura na diagonal de uma parede (de 1 em 5 a 1 em 9, cortada de um lado e aterrada do outro), que entra na cava junto com as bancadas;
  o **talude desabado** em 30% das cavas (6 a 15 colunas de rachão e entulho caídas na berma de baixo, nunca do lado da rampa), a **pilha
  de desmonte** de rachão no pé da face de trás, os **matacões** soltos (poucos, nunca debaixo de um caminhão), a **bacia seca** de lodo
  seco no fundo em 60% (nunca água) e o mato seco nas bermas da mina estragada. Na **encosta** (o chão cru sobe atrás e dos lados), as
  bancadas de cima são cortadas no morro (`PlantaDaMineradora.acima`), a cerca acompanha o degrau e a mistura de fora sobe dele, e não de
  H (sem a vala junto da cerca: o maior degrau da borda para a mistura é 1).
- **O minério de ferro empobrecido:** em ~30% das faces (cada bancada e cada lado), em veios pelo ruído na face exposta; e na pilha de
  minério. Nunca gerado solto no subsolo: só nas estruturas.
- **Os caminhões** (o contrato do `NaMineradora` do mod Carros, a 1C): a linha de estacionamento (2 na pequena, 2 ou 3 na grande; parado
  55%, carregado 30%, sem um pneu 15%), o do fundo da cava (carregado: na grande sempre, na pequena em 35%), na grande o da oficina (nos
  cavaletes), e o tombado na beira da cava em 3% das minas: de 2 a 6 por mina (a lista); o número da frota de 1 a 99, sem repetir na mina.
  O lugar é chão plano e livre (o `PlantaDaMineradoraTest`).

### No chunk (`ObrasDaMineradora.construir`, o gancho do `Estrada.place` depois da energia)
- O chão de cada coluna pelo alvo da planta (o que estava em cima sai); a **face exposta** de cada degrau (os blocos da coluna acima da
  vizinha mais baixa) vira a rocha da mina com as meias-canas e, nas faces do minério, o minério em veios; o líquido que o corte achasse
  vira rocha. Depois as leiras, os matacões, o mato, o alambrado, as obras (a Colocada da indústria) e as correias e os cavaletes, só onde o
  mundo tem ar. O terreno reservado (`MineradorasDoMundo.reservado`, inscrito no `DevilsDenRuinas`) cobre o alcance.

### Os blocos (`BlocosDaMineradora`; o `lab/gera_mineradora.py`, os de material com o prefixo `mina_`)
- `cava_granito`, `cava_basalto`, `cava_calcario` (o lado com as meias-canas e o escorrido, o topo liso; o `cube_column`), `po_de_pedra`
  (as camadas da classe `Camadas` do cascalho, na `PoDePedra`) e `rachao` (a `PedraDaMina`), os dois com a propriedade `rocha` (0 o
  granito, 1 o basalto, 2 o calcário: as texturas `po_de_pedra_basalto`, `rachao_calcario`...), `minerio_de_ferro_empobrecido` (a pedra comum com 5 manchinhas de ferro de 1 a 2
  px: a 1C copia a textura para a carga da gôndola), `volante_do_britador` (a `PortaDoCofre` das Ruínas, as 4 partes; o disco com o aro, o
  cubo e 6 raios) e `trecho_de_correia` (`TrechoDeCorreia`: a FACING diz para onde a linha sobe, o NIVEL 0 é a plana e 1 a 16 a inclinada,
  o ESTADO inteira, esqueleto, rasgada, com a brita ou no chão). O cliente põe a correia e o volante no recorte (`CamadasDaMineradora`).
- O `Material` ganhou, no fim, `MINA_ROCHA`, `MINA_RACHAO`, `MINA_PO_DE_PEDRA`, `MINA_MINERIO`, `MINA_VOLANTE` e `MINA_CORREIA` (o código das
  células de antes não muda).

### A 3O na mina: a peneira, o pneu gigante, a drenagem e as placas (a decoração parte 3, a frente 3O, 31/10/2026)
⚑ Proposta do agente, para o dono julgar nas fotos. O `PlantaDaMineradora.obras3O` (no fim do construtor; o sorteio próprio, a semente do
sítio com o `SAL_3O`, 0x3D300B5AC0B42251) põe as obras novas no FIM da lista: as de antes, os marcos de antes, as correias e os caminhões
ficam iguais e na mesma ordem, e o chão de cada coluna não muda. Cada peça só em pátio (ou no fundo da cava) plano e livre, longe das
obras, das correias, dos cavaletes e dos caminhões; girada e espelhada com a planta (o `dirNaObra`). Na `RegraDa3O` de antes, nada.
- A BOMBA DE DRENAGEM a diesel nos patins, no fundo da cava, com a mangueira chata até a bacia seca (50% das cavas).
- A TORRE DE PENEIRAMENTO na grande (60%): a viga, os pisos de grade, as PENEIRAS VIBRATÓRIAS e o britador cônico; um andar desabado às
  vezes. Na oficina da grande: a PENEIRA DE RESERVA de lado no pátio (40%), as TELAS encostadas na parede (50%), o PNEU GIGANTE de pé na
  parede de fora (70%) e a fileira dos EPIs ao norte do portão (60%).
- Os PNEUS GIGANTES do pátio (65% das minas: 1 ou 2 deitados perto da oficina ou do estacionamento, raro dois empilhados, o cortado às
  vezes) e o MEIO PNEU DE MARCO na beira da estrada de mina, a cada 30 a 60 blocos (até 3).
- Os CARRETÉIS (70% das minas, de 2 a 4, quase todos vazios) e a placa do capacete na guarita.
- Os blocos `peneira_vibratoria` e `pneu_gigante` (no `BlocosDaMineradora`, sobre a `PecaComVariante`; o pneu de 2 × 2 em 4 partes, de pé
  ou deitado; a arte em `lab/obras_3o.py`); o carretel, a bomba e a placa são os da indústria ([[15-a-industria]]).
- **Medido** (o `Frente3OTest`, 76 minas, 17 grandes): a drenagem em 33 (43%), a torre em 10 das 17 grandes, a peneira de reserva em 8, as
  telas em 11, o pneu de pé em 13; o pneu gigante em 44 das 76 (58%: 32, 7, 4, 19, 8 e 6 minas com 0 a 5), 67 meios pneus de marco; o
  carretel em 49 (64%); a placa da guarita em 48 (63%). Nenhum detalhe em todas as minas (o teste cobra o teto de 80%). A digital das minas
  do mundo 11 passa a 0xF5A82D4ED8FCEABB; na `RegraDa3O` de antes, a de 30/10/2026 (0x8BD07C2EB8FDD62D), exata.

### O contrato (`MineradorasDoMundo`, o plano-onda1 §3, 1)
`de(Rodovias)`, `ocupa`, `reservado`, `lugaresDoCaminhao` (o `LugarDoCaminhao` com a cena e a frota), `minas` (a `Mina` com a forma e o
tamanho: o dev e o medidor), e para o dev `perto` e `planta`. A fonte `mineradora` do medidor (`dev/variedade/fontes/Mineradora`): as
minas pelo meio, o rótulo é a forma.

### As máquinas da mina (a decoração parte 3, a frente 3C, 31/10/2026)
O Carros põe, a partir da planta (só leitura: `NaMineradora3C`; [[09-os-carros]], "A decoração parte 3, a frente 3C"), a ESCAVADEIRA HIDRÁULICA
no pé da pilha de desmonte, no fundo da cava, e a segunda carregando o caminhão do fundo (a casa girada, a caçamba sobre a dele); a PÁ
CARREGADEIRA na frente de uma pilha de brita do pátio (a da pilha comida, enfiada na parede cortada); o caminhão parado com a caçamba
BASCULADA (15%) e o SEM PNEU com o calço e o PNEU GIGANTE da 3O deitado ao lado. As poses são a base 9 (o Mecanismo). A regra do chão é a da
3O: cada coluna do chão pedido (a `CAVA` ou o pátio) com o topo da planta (`alvo`) no chão da máquina, sem obra, correia, cavalete, leira,
matacão, mato, pilha (`topoDaPilha`, `monteNaCava`) nem outro veículo. A escavadeira em 76% das minas e a pá em 72% (o teto de 80%: a
máquina diz "mina", mas não está em todas). Medido no `Frente3CTest` (105 minas dos mundos 11 e 22). A câmera: `/dd veiculos3c ir
escavadeira|pa|fora_de_estrada_basculado|fora_de_estrada_sem_pneu ...` ([[05-ferramentas-de-teste]]).

### A perfuratriz e o caminhão-pipa (a decoração parte 3, a frente 4C, 06/11/2026)
O Carros põe, a partir da planta (só leitura: `NaMineradora4C`, o sal `0xCA77_0088`; [[09-os-carros]], "A decoração parte 3, a frente 4C"),
depois dos caminhões de antes e das máquinas da 3C (as pegadas deles ocupadas), na mesma REGRA DO CHÃO DA OBRA da 3C: a PERFURATRIZ (⚑ o
objeto que o dono pediu, IN 39: "1 por mina") na BANCADA DA CAVA (o degrau plano da cava, fora da rampa; as colunas da frente, onde o pé da
torre e a malha de furos ficam, no mesmo degrau), em 85% das minas (a segunda em metade das grandes): a torre EM PÉ na malha de furos (55%: as
hastes no carrossel), DEITADA ao longo do carro (o transporte: 25%; as hastes no chão do lado em metade) ou TORTA, caída para um lado (20%: a
casa de lado e a torre a 15 a 30 graus). A torre é a base 9 (a casa e a torre; deitada, a extensão a leva ao descanso) e só desenho (o
`TipoDeCarro.desenho`). O CAMINHÃO-PIPA (IN 40: o caminhão-tanque com os acessórios `rega_*`) em 70% das minas, no pátio, na estrada ou na
pista: a barra de borrifo inteira, torta ou caída, o canhão para a frente, de lado ou o pivô vazio, a mangueira de enchimento caída em 30%, o
pó de pedra; o amarelo ou o branco. Vazio e seco: nada de água. O pipa raro no aterro ficou de fora (o relatório da 4C). Medido no
`Frente4CTest.naMinaAPerfuratrizEOPipaNoChaoDaObra` (105 minas dos mundos 11 e 22: a perfuratriz em 88, a torre em pé em 55,
deitada em 21 e torta em 26; o pipa em 81, 77%). A câmera: `/dd veiculos4c ir perfuratriz|perfuratriz_em_pe|
perfuratriz_deitada|perfuratriz_torta|pipa ...` ([[05-ferramentas-de-teste]]).

## As medidas (18/10/2026, nos testes, mundos 11 e 22; os caminhões e as câmeras depois da revisão)

| o quê | medido | o alvo |
|---|---|---|
| as metrópoles com mina | 76 de 247 (30,8%; o aterro nos mesmos mundos: 77, 31,2%); 170 sorteadas, 45% acharam lugar; 17 grandes | a do aterro, 31% ± 5 pontos |
| de longe | λ 0,117 por caminhada de 10 km (60 caminhadas, nenhuma com duas); 0,330 por círculo de 5 km | λ ≤ 0,12 (o teto do aterro), até 1 por caminhada |
| o resto igual | 1.055 linhas do retrato (os aeroportos, as pistas, as quedas, os distritos, as bases, os presídios, os aterros, as subestações, as torres, as plantas das cidades) iguais com e sem as minas | o nível 7 |
| a planta | nas 76 minas: o talude desabado em 26,3% das cavas, o matacão na moega em 44,7%, o minério em 131 de 440 faces (29,8%) e 39 pilhas de minério, o silo de expedição em 19,7%; 222 caminhões (2,92 por mina; de 2 a 4 na pequena, de 4 a 6 na grande; a revisão de 18/10/2026: eram 166, com 1 só em metade das pequenas), 2 tombados | o desabado ~30%, o matacão ~40%, o minério em 20 a 40% das faces, o fora de estrada 2 a 6 por mina, o tombado 3% |
| o caminho e as correias | da boca da rampa se chega andando ao fundo em 38 de 38 cavas; 152 linhas de correia sem emenda (±1 px), nenhum bloco enterrado; 102 lugares de caminhão no chão plano e livre (o mundo 11) | — |
| o arranjo (25/10/2026) | nas 76 minas: espelhadas 33, trocadas 46, giradas 42; 15 dos 16 arranjos; o caminho a pé da boca ao fundo em 38 de 38 cavas, as 1.422 câmeras no ar, os caminhões no chão plano e livre, as correias sem emenda, com o arranjo | cada um em 30 a 70% das minas; 12 arranjos ou mais |
| as câmeras do roteiro | as 1.422 (cada câmera do `d3-mineradora` em todo marco do nome dela, nas 76 minas) no ar; com os marcos do commit `74ddf50b`, 169 de 1.312 ficavam dentro da rocha ou do chão (entre elas, as do minério nas faces e as do desmonte) | nenhuma enterrada |

## A caçamba solta e a malha de furos (a decoração parte 3, a frente 4R, 10/11/2026)
A CAÇAMBA DE ESCAVADEIRA SOLTA (2 × 2, os 4 pedaços do bloco `cacamba_de_escavadeira`) no fundo da oficina da mina (o
`DesenhosDaMineradora.cacambaNaOficina`, antes do telhado; 70% das oficinas): de boca para cima 50%, para baixo 35%, de lado 15%; com os 5
dentes, com alguns, sem nenhum; e os DENTES SOLTOS junto do portão, por dentro (50%: no monte, na caixa, espalhados). Só as minas grandes
têm a oficina (a ficha pedia 70% das minas: o relatório). A MALHA DE FUROS (o Carros, `Malha4R`, um DEPOIS das Ruínas, porque se alinha à
perfuratriz da 4C): PELA METADE em 32% das perfuratrizes EM PÉ (no quadro dela: a fileira da torre feita só de um lado, as duas da frente
inteiras, a 3 em 3; os seis furos desenhados no modelo da 4C ficam no meio) e COMPLETA (de 3 a 5 fileiras por 6 a 10 colunas, nos eixos do
mundo) em 12% das minas sem a perfuratriz em pé, a 7 ou mais de toda máquina e caminhão; cada furo na bancada da cava, no mesmo degrau, só no
ar com o chão firme embaixo (o furo com o montinho de pó 60%, com a tampinha 20%, o levado 20%). Medido (10/11/2026): a caçamba em 135 das
200 oficinas do Mina4RTest (68%), os dentes em 113; a malha em 22 das 105 minas do Malha4RTest (21%: pela metade 16, completa 6; 440 furos).

## Onde quebra, e como se percebe
- **A mina rara demais ou comum demais:** a `CHANCE` ou as folgas (a maioria dos candidatos cai no acesso e no Voronoi: os "motivos" do
  `/dd mineradora contar`); o `MineradorasTest` mede de novo. O λ está perto do teto (0,117 de 0,12): mais mina que isso pede outro lugar
  para elas, não só a chance.
- **A correia com emenda ou enterrada:** o nível do bloco vem do meio da linha (`PlantaDaMineradora.correias`); o modelo gira 22,5 graus
  com o rescale (o `lab/gera_mineradora.py`); a prévia do lab não faz o rescale (a emenda de 1 px na prévia não existe no jogo).
- **O cubo roxo:** um estado sem modelo (rodar o `lab/gera_mineradora.py`, que confere os blockstates, os modelos e as texturas).
- **A cava sem saída:** o `PlantaDaMineradoraTest.daBocaDaRampaSeChegaAndandoAoFundo` anda da boca da rampa até o meio do fundo.
- **A foto de dentro da rocha:** a câmera do dev fica do lado da FRENTE do marco (`PlantaDaMineradora.Marco`: o lado aberto; o pátio
  para o lado da cidade, as paredes da cava para dentro dela). O `PlantaDaMineradoraTest.asCamerasDoRoteiroFicamNoAr` põe cada câmera do
  roteiro em todo marco do nome dela e confere o pé acima do chão, das obras, das correias e dos cavaletes (a revisão de 18/10/2026: a
  câmera do minério ficava atrás da face e a da correia olhava ao longo da linha).

## O que conferir antes de mexer
- Os testes: `MineradorasTest` (a fração, o λ, a franja, as folgas, a ordem, o resto igual, a reserva e o contrato, os canais),
  `PlantaDaMineradoraTest` (o acesso, o caminho a pé, as correias, as obras livres, os caminhões no plano, a cerca sem vala, as
  frequências, os materiais, as câmeras do roteiro no ar; desde 25/10/2026, a digital das minas com a prova do limite e o arranjo variando) e
  `PreviaDaMineradoraTest` (`mina_cima_pequena.png`, `mina_3_4_pequena.png` e os da grande; desde 25/10/2026, também os da primeira pequena e
  da primeira grande de cava girada, com o `_girada` no nome, na pasta da DEVILSDEN_PREVIAS ou em
  `java.io.tmpdir/devilsden-previas-mina`).
- A prévia dos blocos: `python lab/gera_mineradora.py` (gera, confere e desenha `mina_blocos_3_4.png`).
- A semente do jogo (o `ConsertoDaOnda1Test` do dev, 25/10/2026): na caixa de 32.000 da metrópole (-2720, -4573), 16 minas e 3 grandes; a
  grande mais perto, a da metrópole (-14288, 16397), a 24.245 blocos (a busca de 16.000 não a achava: a foto da grande falhou em 18/10/2026).
- No jogo: `/dd mineradora ir CENA INDICE VISTA DIST ALT` (a busca a 4.000, 16.000 e 32.000 blocos, desde 25/10/2026; a de 32.000 é lenta no
  jogo, que mede o chão de verdade: o roteiro vai antes para perto da mina) (a cena inteiro, pequena, grande, portaria, cava, rampa, britador, moega,
  pilhas, correia, minerio, caminhao, desabado, desmonte, estacionamento, silo ou oficina; o INDICE conta só as minas que TÊM a cena, da
  mais perto para a mais longe: a foto do desabado, do silo e do minério sempre prova), `/dd mineradora contar RAIO`; o roteiro
  `mods/dev/roteiros/d3-mineradora.txt` (o mundo novo `teste_d3_1m`).
- Os números (as chances, os tamanhos, as folgas) são proposta do agente, para o dono revisar pelas fotos.

Vizinhos: [[17-o-lixo-e-o-aterro]] (o molde do sítio) · [[18-a-energia]] (o nível 6) · [[15-a-industria]] (o Material e a Colocada) ·
[[09-os-carros]] (o NaMineradora, a 1C) · [[00-mapa]]   Origem: [[sem-minerios-por-enquanto]] · [[sem-restricoes-inventadas]] ·
[[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] · [[arte-texturas-e-modelos]]
