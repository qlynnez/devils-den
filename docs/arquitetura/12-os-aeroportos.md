---
title: Os aeroportos — o mod Ruínas (M4A1d): quem tem, o sítio fora da cidade, o chão em H, a pista e as pinturas, os prédios, o acesso, a cerca, a mobília e o estrago
atualizado: 08/10/2026
cobre: mods/ruinas, pacote povoado (Aeroportos, a sobrecarga Povoados.curva), pacote cidade (PlantaDoAeroporto, PrediosDoAeroporto; os tipos TERMINAL, HANGAR, TORRE_DE_CONTROLE e TANQUES do Predio, a peça QUEIMADO da Peca e os casos deles no Arquiteto e na Construcao; o PlantaDaRodovia sem posto no acesso), pacote estrada (AeroportosDoMundo, ChaoDoAeroporto; os dois passos novos do Estrada.place; o campo aeroportos do Rodovias e o acesso na lista de trechos, na planta da ruína e na lista de rodovias de cada cidade (Rodovias.rodoviasDaCidade: a planta da metrópole, a sinalização dela e o NaCalcada do mod dos carros); o construtor do Rodovias com os estilos direto (EstilosEm, o dos testes); as ruínas que caem no aeroporto não nascem), os blocos (BlocosDoAeroporto; bloco/PlacaDeConcreto, LuzDePista, Biruta; o client CamadasDoAeroporto), os veículos do pátio (desde o ajuste do M4A1: NoAeroporto, do mod Carros, e os métodos patio, chaoLivre e objetoNa da PlantaDoAeroporto; o teste NoAeroportoTest), os testes AeroportosTest, PlantaDoAeroportoTest, PrediosDoAeroportoTest e PreviaDoAeroportoTest, lab/gera_aeroporto.py, "o aeroporto" em lab/gera_texturas.py, e os comandos aeroporto ir e aeroporto contar (IrNoAeroporto) e os aeroportos no mapa do povoados (AeroportosNoMapa) do devilsden_dev; as juntas em toda parte de 07/10/2026 (PlantaDoAeroporto.pecas, firmeEmH, o jeito do Objeto e as lascas da Cerca; os canais C_COROA e C_LASCAS; os postes do ChaoDoAeroporto pelas peças; o osPostesDoAeroportoSaemComAsJuntasDosPostesDaRua do PlantaDoAeroportoTest)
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
  terminal bombardeado e queimado, as pontes de embarque caídas.

## A porta: a pergunta e onde está a resposta

| se a pergunta é… | vá para |
|---|---|
| que metrópole tem aeroporto? de que classe? | `Aeroportos.tem(...)` e `Aeroportos.classe(...)`; a seção "Quem tem" |
| onde fica o aeroporto? por que ali? | `Aeroportos` (o sítio); a seção "O sítio" |
| as medidas da pista, da taxiway, do pátio, do terminal | `Aeroportos.Medidas` |
| o que vai no topo de cada coluna? (a pista, a pintura, o número, o estrago) | a `superficie(...)` da PlantaDoAeroporto |
| onde ficam os prédios, as ruas, as crateras, a mobília? | `PlantaDoAeroporto` |
| como são o terminal, o hangar, a torre, os tanques? | `PrediosDoAeroporto` |
| quem escreve no mundo, e em que ordem? | `ChaoDoAeroporto` (o chão e a mobília) e a `Construcao` (os prédios), no `Estrada.place` |
| quem guarda as plantas, e o que o resto pergunta por retângulo? | `AeroportosDoMundo` (o campo aeroportos do `Rodovias`) |
| os blocos, as texturas, os JSON | `BlocosDoAeroporto`, "o aeroporto" do `lab/gera_texturas.py` e o `lab/gera_aeroporto.py` |
| como fotografar e contar? | `/dd aeroporto ir` e `/dd aeroporto contar` ([[05-ferramentas-de-teste]]); o mapa do `/dd povoados` |

## Como funciona

### Quem tem (Aeroportos)
- **A metrópole de raio 492 ou mais** (`RAIO_MINIMO`), só pela ficha dela: local e determinístico. O raio é sorteado de 380
  a 520, então a conta dá (520,5 − 492)/140 = 20,4% das metrópoles, as maiores primeiro. Uma constante só, porque o M4A2
  revê a taxa (506 dá 10,4%; 499, 15,4%; 485, 25,4%).
- **A classe:** REGIONAL de 492 a 505 e INTERNACIONAL de 506 a 520 (`RAIO_INTERNACIONAL`), ~metade cada.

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

### Os lugares de avião (para o M4A2)
`lugaresDeAviao()`: cada posição do pátio (o nariz para o terminal), cada hangar grande, um na pista, um na taxiway e um
fora da pista; o rumo na convenção do `Carro.rumo` (0 sul, 90 oeste). O M4A2 só lê a lista.

Desde o M4A2a (08/10/2026), os pontos de integração dos aviões (o plano do M4A2, 6.4; os aviões em [[13-os-avioes]]): o
`Onde.AVIACAO_GERAL` no fim do enum (o lugar na frente do hangarzinho: quem o põe na lista é a parte e1), o registro `Acidente`
(o tipo, o primeiro toque, a direção, o comprimento, a meia largura do corredor, o fogo, o porte e a cratera) com o
`TipoDeAcidente` (a saída pelo fim da pista, a queda antes dela, o acidente na pista) e o `acidentes()`, vazio até a parte e1
planejar. Nenhum avião no aeroporto ainda: o pátio e o PlantaDoAeroportoTest não mudaram.

### Os blocos (BlocosDoAeroporto)
| id | o que é | estados | solta |
|---|---|---|---|
| `placa_de_concreto` | a placa da pista e do pátio | junta (nenhuma, x, z, xz) | ela mesma |
| `pintura_branca`, `pintura_amarela` | o bloco inteiro pintado (o topo; os lados de placa) | — | a placa |
| `faixa_amarela` | a placa com a faixa fina do eixo da taxiway | axis (x, z) | a placa |
| `concreto_queimado` | o concreto preto de fuligem | — | ele mesmo |
| `luz_de_pista` | a luz de borda (e a de aproximação, no mastro), apagada | estado (inteira, quebrada) | ela mesma |
| `biruta` | o pino, o aro e a manga listrada (20 px, ~1,25 bloco: sai 1 bloco inteiro do dela, o máximo do modelo), sem colisão | facing × estado (inteira, rasgada, sem_pano) | ela mesma |

- As texturas, sementes 9901 a 9915 ("o aeroporto" do `lab/gera_texturas.py`; as 9916 a 9920 eram dos equipamentos de 1 m e
  ficam sem uso): a placa e as três juntas, as duas pinturas, a
  faixa amarela, o concreto queimado, o corpo e as duas lentes da luz, os panos da biruta (o laranja, o branco e os dois
  rasgados, com os furos). Nenhuma letra: os números são desenhados bloco a bloco pela planta. A biruta e a luz são
  recortadas (cutout).
- Os JSON saem do `python lab/gera_aeroporto.py` (com a conferência no fim).
- Os ids em português, sem acento ([[ids-em-portugues]]); os nomes nas duas línguas e a tag da picareta.

### Os sorteios
Toda decisão do aeroporto usa a semente da metrópole com o sal próprio (`Aeroportos.semente(...)`, nunca a semente crua do
povoado), nos canais 1300 a 1357 (desde as juntas em toda parte, 07/10/2026: a coroa do mastro, C_COROA, e as lascas dos
tocos, C_LASCAS); os ruídos de coluna (o dado nas coordenadas, sem sal), 1340 a 1347. A tabela
`Aeroportos.CANAIS` e o teste conferem os pares (sal, canal) e que nenhum canal é da ferrovia.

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
| 14 aeroportos do mundo 11 | 6 a 15 prédios, 1 a 9 crateras e 54 a 101 objetos cada (59 a 112 antes do ajuste do M4A1, com a carreta e a escada de 1 bloco); 121 lotes, nenhum fora da cerca, colado em outro, na rua, na pista ou na taxiway |
| os números | as duas pontas diferem 18 e se leem do pouso (o teste relê os dígitos no mundo pelo lado do piloto) em todos; o piano com 8 faixas (regional) e 12 (internacional) |
| o acesso | chega na porta em H exato; nos 14, a rua do encontro na cidade ficou presa na altura dele, nenhuma já presa por uma rodovia da rede; o perfil é o mesmo pedido em outra ordem (outra instância, a planta da metrópole antes) |
| o acesso pedido primeiro pelo Rodovias | numa instância nova, o `trechosPerto` do chunk da porta antes de tudo: o asfalto na porta em H nos 4 primeiros aeroportos; o controle (o perfil do acesso do sítio pedido antes da planta) sai fora de H nos 4 |
| 8 threads na metrópole com aeroporto | a planta, a sinalização, a lista de rodovias, a planta do aeroporto e os trechos da porta e do centro, cada thread numa ordem: sem "Recursive update" nem trava, a mesma planta em todas, a porta em H, 0,5 s |
| o caído | 33 em 14 aeroportos (os mastros e as birutas): 25 deitados inteiros, 8 cortados pela conta, 416 colunas deitadas, todas firmes e livres pela conta e nenhuma em cima de outro objeto |
| a ordem dos chunks | 385 e 396 chunks embaralhados, numa instância nova: 98.560 e 101.376 colunas iguais (a superfície, a cerca, o alvo, a duna, a cratera, os objetos) |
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

### O custo da primeira visita (na conta, contando as medidas do chão cru; ~2,1 ms cada no jogo)
| o quê | medida |
|---|---|
| H do internacional | 119 a 133 medidas (**~0,25 a 0,28 s**) e ~2 ms de conta |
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
- **Para o M4A2:** os lugares de avião (`lugaresDeAviao()`), a taxa (`RAIO_MINIMO`) e a plataforma da escada
  (`NoAeroporto.ALTURA_DA_PLATAFORMA`, `lancaPara`, `frenteDaPlataforma`); os aviões são veículos do mod dos carros, e entram na
  posição antes das cenas do pátio (NoAeroporto).
- **Os veículos do pátio** (NoAeroporto): as chances e as distâncias são as constantes do topo dela (proposta do agente); a conta
  da escada (o pivô, o comprimento, o repouso) anda junto com o `lab/veiculos/escada_de_embarque.py`, e o NoAeroportoTest confere
  pelo .bbmodel (a conta do jogo). Uma mobília nova no pátio entra no `objetoNa` (os veículos fogem dela).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[10-a-ferrovia]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[transportes-m4a1]] · [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[respostas-do-ajuste-m4a]]
