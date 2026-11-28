# A lista da frente F6 da rota nova: o articulado e o ônibus de 3 partes

atualizado: 28/11/2026
cobre: a 1ª tarefa da frente F6 (o invólucro em `pedidos/F6.md`; o pedido na seção "F6" do `plano.md`; o C5 no `cortes-final.md`): o que muda, onde (o arquivo:linha do main `9f36fc1f`) e a prova de cada linha; as contas que decidem o desenho; o que fica de fora, com a razão; as divergências achadas

> O pedido: o C5 (a lista aprovada, `lista.md:1131-1135`, a linha `onibus_articulado`: "o canivete (as caixas a 20 a 60 graus, a
> avenida fechada); a sanfona rasgada; a caixa de trás desengatada; tombado (só a de trás)") e a 3.22 do dono ("ônibus de 3 partes (o
> articulado atual tem 2)"). As regras do plano (seção 3.0) e a da F0 (os 8,7% do articulado ficam). O resto é **PROPOSTA do agente**;
> o medido no jogo vale sobre o número daqui. Os caminhos de código são relativos a `mods/carros/src/main/java/com/devilsden/carros/`,
> salvo quando a linha diz outro.

## As contas que decidem o desenho (conferidas no código de hoje)

- **Os 8,7% não mudam.** As variações saem só entre os articulados que já cabem (o `Par` de hoje, `Articulados.java:217-248`), por um
  sorteio à parte (sal novo), e a variação que não cabe volta à pose de hoje. O conjunto dos ônibus que viram articulado é o mesmo, com e
  sem a `RegraDaF6`.
- **A largura da pista limita o canivete.** O V das duas caixas (o vértice num lado, as pontas no outro) cabe até ~37° na rua da metrópole
  (5 blocos de pista, `Povoados.java:49`) e até ~22° na pista da avenida (4 blocos entre o canteiro e o meio-fio, `Povoados.java:51-54`,
  `Estrada.CANTEIRO` 1,5). O sorteio vai de 20 a 60° (a lista); a conta tenta o ângulo sorteado e desce de 5 em 5 até 20, e a pista decide.
  Os 40-60° pedem sair da pista (a calçada e o canteiro ficam meio bloco acima: `Leito.java:33-45`), e o plano diz "nada fora da pista".
- **A junta.** O pivô fica a 4 px da ponta de cada caixa e a caixa tem 40 px de largura (`_articulado.py:41-48`): as quinas de dentro se
  encostam a 22,6° e entram ~2,6 px a 30° e ~5 px a 37°. O canivete é batida: a quina amassada é o que se vê. A foto decide.
- **A colisão.** O articulado de hoje só entra onde não encosta em nenhum veículo dos chunks que as caixas ocupam (`Articulados.java:330-367`).
  As variações usam a mesma conta, menos uma coisa (a "colisão da Frota" do plano; a mudança está na situação, abaixo): o carro solto da
  Frota que ficaria dentro delas sai com elas, e nenhum carro fica dentro do canivete. O `Frota.java` não muda: quem tira é o
  `Articulados.noChunk`.

## As linhas

| # | o que muda | onde | a prova |
|---|---|---|---|
| 1 | **A `RegraDaF6`**: o ThreadLocal com o `naRegraDeAntes` (o molde `RegraDa4C2.java:11-32`); "no jogo, nunca". O javadoc escreve a regra dos 8,7% da F0: o canivete, a sanfona rasgada, a desengatada e a tombada só saem entre os articulados que já cabem, sem tirar do mesmo sorteio; a margem do `Articulados.perto` decide só os pares que um chunk enxerga | `RegraDaF6.java` (novo) | o `ValorDePartidaDasRegrasTest` (linha 16) |
| 2 | **A corrente de N caixas**: o `Par` vira a `Corrente` (as caixas, as poses da base 9 de cada uma depois da 1ª, os giros de cada pivô, a cena, a chave e a variação); o articulado de 2 caixas do mundo sai do `montar` de antes (igual ao do main, linha a linha) e das contas próprias de cada variação; a conta de 2 para N (`montarCorrente`) põe cada caixa com o pivô da frente dela no pivô de trás da de antes, no chão plano e sem o assento: só serve à vitrine até a 8.18b, que vai pedir a conta com o assento | `Articulados.java:74-76` (o `Par`), `:117-139` (o `noChunk`: a pose de cada caixa depois da 1ª), `:251-370` (o `montar`) | o `ArticuladosTest`: a digital da projeção do `Par` (as caixas, o giro, a pose, a cena e a chave de todos os articulados dos mundos 11 e 22, na ordem) na regra de antes é a do main (`0xF20E6955D274C4CBL`, tirada do 9f36fc1f por uma sonda compilada contra as fontes dele), número a número; a da F6 ligada tem a constante dela (desde a revisão de 28/11/2026) |
| 3 | **O sorteio das variações** (PROPOSTA dos pesos): entre os que cabem, o canivete 14%, a sanfona rasgada 16%, a desengatada 10% e a tombada 8%; o resto (52%) fica reto ou dobrado. A que não cabe fica na pose de hoje. O sal na faixa `0xA1FA_76NN` | `Articulados.java:217-248` (o `calcular`) | o `ArticuladosTest`: os mesmos articulados com e sem a F6; cada variação mais de 0 (um zero é defeito) |
| 4 | **O canivete** (a avenida fechada): o ângulo entre as caixas de 20 a 60° (a lista), as duas pontas para o meio da rua, o vértice no lado do ônibus; a caixa da frente gira junto (o V se divide entre as duas). Tenta o ângulo sorteado e desce de 5 em 5 até 20; as quatro quinas de baixo de cada caixa dentro da pista e fora do canteiro, as rodas no asfalto (as da frente pelo assento; as duas de trás conferidas uma a uma, a folga de cada até 0,2 em valor absoluto: a revisão de 28/11/2026), nada do mobiliário, nenhum veículo encostado. A sanfona rasgada em 65% deles (PROPOSTA: passou do limite de 20° da sanfona de hoje, `Articulados.java:65`) | `Articulados.java` (a conta nova) | o `ArticuladosTest`: o ângulo de 20 a 60, as caixas na pista e fora do canteiro, o pivô junto, as duas rodas de trás no asfalto (e o canivete forçado nas rampas da sonda do revisor, que no 1320a5c9 deixava a roda 8 px fora), nenhum veículo dentro; a foto |
| 5 | **A sanfona rasgada**: na pose de hoje, a sanfona inteira some (o `falta_0`, filho da `casa`) e entram os restos rasgados (o acessório novo `sanfona_rasgada` da caixa de trás, o grupo `extra_sanfona_rasgada__b9` filho da `casa`): as faixas de cima e de baixo das paredes, tiras penduradas e um pedaço do teto; 5 pedaços opcionais (`falta_1` a `falta_5`; o 5º, o toco da dobra, veio na revisão de 28/11/2026: a regra 6 do dono) sorteados, para nenhuma rasgada ser igual à outra; a aba na direita, o lado de fora das dobras do mundo, e só onde cabe | `lab/veiculos/_articulado.py:161-182` (a sanfona), `onibus_articulado_tras.py:84-124`; `TipoDeCarro.java:905-913` (o acessório na ficha) | o `CarrosTest` (a ficha e o modelo batem); o `TrensTest` (nenhuma face no mesmo plano); a vitrine |
| 6 | **A caixa de trás desengatada**: a junta quebrou; a de trás recua de 0,6 a 2,5 blocos no próprio eixo e gira até ±12° em volta da ponta da frente; a ponta da frente no chão (a arfagem que leva a soleira, 3 px acima do chão, até ele, com as rodas de trás no asfalto); a sanfona rasgada | `Articulados.java` (a conta nova) | o `ArticuladosTest`: a folga entre as caixas, o nariz no chão (até 2 px), as rodas de trás no asfalto, nada encostado; a foto |
| 7 | **A de trás tombada**: a junta quebrou e a de trás deitou de lado (a rolagem ±90, o lado sorteado e, se não couber, o outro), recuada até sair da da frente e deslocada para o lado da queda; a da frente de pé; a sanfona rasgada | `Articulados.java` (a conta nova) | o `ArticuladosTest`: a de lado no chão (o assento de todo carro virado não a move; a quina mais baixa no asfalto debaixo dela, até o meio bloco de um degrau), fora da da frente, na pista; a foto |
| 8 | **O compartimento coerente com a pose**: o salão segue nas duas caixas (a zona TODAS); o clique na de trás tombada e na desengatada abre o salão (a conta do clique usa a pose inteira, `loot/CompartimentosDoVeiculo.java:270-300`) | `loot/CompartimentosDoVeiculo.java:214-215` | o `CompartimentosDoVeiculoTest`: o clique na de lado e na de nariz no chão |
| 9 | **A caixa do meio** do de 3 partes: o tipo novo `ONIBUS_ARTICULADO_MEIO` no fim do enum, MAQUINA (fora da `Mistura` e do `ALCANCE_DA_RUA`, como o articulado), 143 px (de -78 a +65): a frente da de trás (o anel, a sanfona na `casa`, a porta logo depois do anel) e a traseira da da frente (o eixo de rodas duplas 20 px antes da ponta, o anel de trás, o pivô de trás a 4 px dela, +69); o ar-condicionado e a sanfona rasgada como na de trás. O de 3 partes tem ~27 m (150 + 143 + 143 px); os reais, de 24 a 28 m | `lab/veiculos/onibus_articulado_meio.py` (novo); `TipoDeCarro.java:930` (o tipo no fim); `lab/tipos_java.py` (a ficha) | o `CarrosTest`; o `TrensTest`; o `ArticuladosTest` (as medidas da junta das 3 caixas) |
| 10 | **O compartimento da caixa do meio**: o salão, como nas outras duas (sem o caso, o padrão é vazio e o teste reprova) | `loot/CompartimentosDoVeiculo.java:214` | o `CompartimentosDoVeiculoTest` (as 5 máquinas sem um dentro seguem 5; o salão da do meio) |
| 11 | **A margem do `Articulados.perto`** cresce para caber o canivete, a desengatada, a tombada, a caixa do meio e os chunks dos carros que as variações tiram (a conta: o meio da caixa mais longe do meio do ônibus, mais o carro encostado, mais o alcance). Ela só decide quais ônibus o chunk confere: os pares saem os mesmos | `Articulados.java:141-150` | o `AlcanceDoEnumTest` (a conta com as constantes e os escorregões: precisa de 27,0, a margem é 29) e o `ArticuladosTest` (sem passar pelo `perto`: o carro tirado fora de toda lista a até 48 blocos do ônibus e cada caixa na lista de todo chunk com uma célula dela). Cobre o de 2 partes; o de 3 partes com carro tirado (a 8.18b) pede a conta dele |
| 12 | **O teste do alcance** (a regra 13 do plano, da R0): trava o `ALCANCE_DA_RUA` em 7 e o `ALCANCE` em 11, confere que a `Mistura` lê o peso de todo tipo sem estourar e que os tipos do articulado ficam fora das categorias da rua | `mods/carros/src/test/java/com/devilsden/carros/AlcanceDoEnumTest.java` (novo) | na vaga leve |
| 13 | **O fim do enum** no `MilitaresTest` (a ordem dos tipos depois do CACA) e nas listas do dev que contam os tipos novos | `mods/carros/src/test/java/com/devilsden/carros/MilitaresTest.java:127-139`; `mods/dev/src/main/java/com/devilsden/dev/LootVeiculosPacote2.java:100-104` | o `MilitaresTest` e o `TrensTest` |
| 14 | **A prova do limite** (o molde `Frente4C2Test.java:319-479`): nos chunks de uma metrópole e das vilas do mundo 11 e em volta de 40 variações, na regra de antes da F6 os veículos, as poses e os miúdos saem iguais aos de hoje; com a F6, só mudam as caixas e as poses do articulado e saem os carros soltos que as variações tiram | `mods/carros/src/test/java/com/devilsden/carros/ArticuladosTest.java` | na vaga leve |
| 15 | **A busca das variações** (a foto no mundo): `/dd veiculos4c ir articulado_canivete` (e `_rasgado`, `_desengatado`, `_tombado`), pela mesma conta do mundo | `Articulados.java:459-484` (o `achados` com a cena); `Busca4C2.java:53` e `:144` (os nomes) | o `Busca4C2Test` segue verde; as fotos |
| 16 | **A vitrine dos articulados**: `/dd articulados vitrine` monta, num chão de pedra no ar, o articulado de 2 partes e o de 3 partes montados, em cada pose (o reto, o dobrado, o canivete, a sanfona rasgada, a desengatada, a tombada); `/dd articulados vitrine ver K VISTA DIST ALT`. A vitrine da 4C (`VitrineDa4C.java:250-253`) não anda | `mods/dev/src/main/java/com/devilsden/dev/VitrineDosArticulados.java` (nova); `DevilsDenDev.java:102` (o registro) | as fotos |
| 17 | **As digitais.** Na regra de antes da F6, as 84 da 0.2.1 saem exatas. Com a F6, a decoração da rua desvia das caixas novas e ocupa o lugar dos carros tirados, pela lista do Estacionar (`decoracao/Mobiliar.java:964-985`): muda em volta das variações, e nenhuma das 84 digitais lê os veículos (a do `LixoNasRuasTest` é a conta pura dos trechos; o `VariacoesTest` roda sem a parte 3). A prova do articulado é a digital dele (linha 2) | nenhum arquivo, ou a constante com a prova | o trem |
| 18 | **As fotos**, no mundo novo `teste_rn_f6` (a semente 20261003), o MESMO roteiro nas duas rodadas: no mundo, cada variação que a busca acha (a busca das variações sorteia a variação de cada ônibus mesmo sem a F6, e a câmera vai à caixa da frente de hoje: o mesmo lugar nas duas), a 3 blocos e de longe, com as nuvens desligadas; na vitrine, o de 2 e o de 3 partes em cada pose. O ANTES roda com o valor de partida da `RegraDaF6` trocado para a regra de antes (o mundo sai como o do main; a troca se desfaz depois, e o `ValorDePartidaDasRegrasTest` reprova se faltar); a vitrine nova só tem o DEPOIS, e o ANTES dela é a da 4C (as duas caixas soltas) | `mods/dev/roteiros/rota-f6.txt` (novo) | as pranchas ANTES e DEPOIS em `docs/design/estudos/rota-nova/f6-*.jpg`; nenhum "Invalid rotation" nem "Failed to load model" |
| 19 | **Os docs**: o 09 (o articulado com as variações, a corrente e a caixa do meio, os números medidos) | `docs/arquitetura/09-os-carros.md:1510-1515`, `:1551-1554`, `:1851` | o `python lab/t_docs.py` (só as 2 falhas conhecidas do sparse) |

## Fora das famílias da F6 (pedem a trava antes)

- O `ValorDePartidaDasRegrasTest` (`mods/decoracao/src/test/...`): a regra 5 do plano manda a regra nova entrar nele. Uma linha; a trava
  `De-valor-partida`.
- O `Busca4C2.java` (os nomes da busca) e o `DevilsDenDev.java` (o registro da vitrine): uma linha cada, sem família dona hoje. O
  `Busca4C2Test` confere cada nome da busca (o `default` lança "a coisa sem conferência"): os 4 nomes novos ganham o caso deles.

## O que fica de fora (com a razão)

- **O de 3 partes no mundo**: é da megalópole, na 8.18b. Aqui, só na vitrine (o plano).
- **A colisão da Frota**: não muda (as contas, acima).

## A situação no fim da frente (28/11/2026)

- **Feitas: as 19 linhas.** As provas na vaga leve: o `ArticuladosTest` (6 testes: o de antes da F6 igual ao main; as variações só entre os
  que já cabem, cada uma com a prova dela e mais de 0; a prova do limite em 10.912 chunks; a busca; a junta das 3 caixas; a vitrine), o
  `AlcanceDoEnumTest`, o `CompartimentosDoVeiculoTest`, o `MilitaresTest`, o `TrensTest`, o `CarrosTest`, o `Busca4C2Test`, o
  `Frente4C2Test`, o `PatinetesEncostadosTest`, o `HelipontoEGaragem4C2Test`, o `OficinaECarrinho4C2Test` (os quatro da 4C2, agora com a F6 na
  regra de antes do hoje), o `LixoNasRuasTest` (a digital das colunas igual), o `ValorDePartidaDasRegrasTest` e o `SaisTest`. Os números
  estão no doc 09 ("Na conta (a F6 da rota nova...)"): o canivete 34, a rasgada 36, a desengatada 15 e a tombada 15 dos 267 articulados.
- **As fotos:** o ANTES (07:53 a 08:18, o `RegraDaF6.DE_PARTIDA` trocado e desfeito) e o DEPOIS (07:26 a 07:51), o mesmo roteiro e os
  mesmos pontos, no mundo novo nas duas; nenhum "Invalid rotation" nem "Failed to load model". As pranchas: `f6-mundo-rasgada-desengatada.jpg`,
  `f6-mundo-tombada.jpg`, `f6-vitrine-2-partes.jpg` e `f6-vitrine-3-partes.jpg`, nesta pasta.
- **O que não deu (com o porquê; vai ao dono):**
  - **o canivete no mundo das fotos:** nenhum a até 24.000 blocos da origem da semente 20261003 (o articulado é raro ali: o mais perto é a
    própria tombada, a ~3.300; um só canivete sorteado, numa pista estreita demais). A prova dele é a vitrine (25 e 35 graus) e o
    `ArticuladosTest` (34 nos mundos de teste, 15 na avenida). A regra das fotos aceita a vitrine quando o lugar não se acha a até 32.000
    blocos; a busca do `/dd` vai até 24.000;
  - **os 40 a 60 graus do canivete:** a lista diz "as caixas a 20 a 60 graus"; a pista decide, e o medido vai de 20,0 a 32,9 (a rua tem 5
    blocos de pista e a mão da avenida, 4). Os 40 a 60 pedem as caixas por cima da calçada ou do canteiro (meio bloco acima, com as árvores
    mortas), o que o plano não deixa ("nada fora da pista"): a decisão é do dono;
  - **as quinas de dentro do canivete:** com o pivô a 4 px da ponta de cada caixa, elas se encostam a 22,6 graus e entram uma na outra
    acima disso (~3,5 px a 32,9 graus, a conta da revisão): é a batida que se vê na vitrine. Na cunha delas os dois tetos ficariam no
    mesmo plano (até ~12 px² a 33 graus, visível só de cima): a de trás desce 1/4 de px no canivete. A proposta é deixar a batida assim; a
    outra saída seria mudar a ponta das duas caixas, o que muda o articulado de antes.

- **As mudanças do desenho no caminho (o código vale, e se anota):**
  - **A colisão da Frota.** A 1ª rodada DEPOIS (02:44 a 03:01) achou 1 canivete e nenhuma tombada a até 24.000 blocos: a recusa por
    qualquer carro encostado barrava quase todas. O plano pedia o contrário ("muda a colisão da Frota"; "o canivete que fecha a avenida não
    pode pôr outro carro dentro dele"): agora o carro SOLTO da Frota (igual ao que ela sorteou) que ficaria dentro da variação sai com ela
    (`Corrente.tirados`; o `noChunk` o tira); o veículo que outra conta pôs ou trocou ainda a recusa. A margem do `perto` foi a 29 (o chunk
    do carro tirado). O `Frota.java` segue sem mudança.
  - **O escorregar de lado** (`desvioParaCaber`): o canivete e a tombada escorregam até caber na pista. Com ele, a tombada saiu a ~3.300
    blocos da origem (a 3ª rodada, 05:05 a 05:27).
  - **A de trás do canivete pendurada no anel giratório** (`penduradaNoPivo`): o assento separado de cada caixa separava o pivô nos degraus
    da rua.
  - **A parte justa do ângulo** (`FRACAO_JUSTA`, 0,45): na avenida, a pista de uma mão tem 4 blocos e o V de 20 graus pede ~4,2; com a parte
    sorteada (de 30 a 70%) ele quase nunca cabia.
  - **A busca das variações pula a região dos vulcões** (`noVulcao`): o canivete e a desengatada da 1ª rodada ficavam na parte de uma
    metrópole que a região vulcânica cobre, e o mundo não tem a rua ali (o chão de basalto nas fotos).
- **Um achado para o integrador:** o `Busca4C2` (a câmera) acha veículos da conta onde o mundo não tem a cidade (a parte da metrópole que
  encosta na região de um vulcão: o `proibido` do `Povoados` só olha o centro). Vale para as buscas de antes também; só as da F6 pulam.
- **Uma lição candidata:** matar o daemon do Gradle no meio deixa a trava do Loom do projeto em "disowned"; o build seguinte refaz o cache
  do Loom, que no Windows falha com o `mappings.jar` aberto por outra sessão (o "Failed to remap 55 mods" e o "Failed to setup mappings").
  O conserto: apagar a trava (`~/.gradle/caches/fabric-loom/.<hash>.lock`) e o `loom-cache` da pasta de build do projeto.

## A revisão independente (28/11/2026, o wf_df245269-692, sobre o 1320a5c9)

Os 4 achados médios e os baixos, consertados no mesmo ramo (o texto inteiro ficou com o integrador):

- **As rodas de trás do canivete** (a linha 4): o `penduradaNoPivo` assentava só o meio do eixo de trás, e a sonda do revisor achou 4
  ônibus, em ruas em rampa, em que o canivete sorteado à mão deixava uma roda 8 px no ar ou 8 px dentro do degrau. Agora as duas são
  conferidas uma a uma depois do 2º escorregão (`rodasDeTrasNoChao`: a folga de cada até 0,2 em valor absoluto; o motivo
  `canivete/rodas_de_tras`). O caso forçado (2 dos 4 ônibus, os 12 sorteios da sonda) entra no `ArticuladosTest`: nenhum canivete sai, 127
  tentativas recusadas. Nos mundos de teste, os 34 canivetes saem os mesmos; as rodas de trás até 0,25 px do asfalto (a descida abaixo).
- **A margem do `perto`** (a linha 11): a prova do limite tirava os esperados do mesmo `perto` que devia provar. Agora a conta das
  constantes, com os escorregões, fica no `AlcanceDoEnumTest` (precisa de 27,0; a margem é 29) e o `ArticuladosTest` confere, sem o
  `perto`, o carro tirado fora de toda lista a até 48 blocos e cada caixa na lista de todo chunk com uma célula dela. O de 3 partes com
  carro tirado (a 8.18b) pede a conta dele.
- **A aba da rasgada** (a linha 5): na esquerda, o lado de dentro de toda dobra do mundo, ela atravessava a caixa de trás a partir de ~1
  grau (19% a 14 graus). Ela passou para a DIREITA, o lado de fora: pela conta S·R·S do modelo, 0% dentro das caixas de -1,2 a 60 graus;
  ela falta com o giro abaixo de -1 grau e na tombada (`pedacosNaPose`). A vitrine ganhou a rasgada dobrada de +14 graus e o canivete de
  33 com a aba à vista; a rodada só da vitrine (o roteiro `rota-f6-aba`, 10:46 a 10:52) refez as pranchas `f6-vitrine-2-partes.jpg` e
  `f6-vitrine-3-partes.jpg` e trouxe a `f6-vitrine-aba.jpg` (ANTES, a aba na esquerda do 1320a5c9, e DEPOIS).
- **A regra de antes contra o main** (a linha 2): a digital da projeção do `Par` dos 267 articulados dos mundos 11 e 22 é a do 9f36fc1f
  (`0xF20E6955D274C4CBL`), número a número, na regra de antes; a da F6 ligada é `0xA1CC591089F0A5CAL`. As duas no [medida] do
  `asVariacoesSaemSoEntreOsQueJaCabem`, para o trem.
- **Os baixos:** o caso negativo do `soltoDaFrota` (o decorado, o mudado de lugar, a viatura da 4C e o carro da frente do prédio
  recusam); o toco da dobra virou o 5º pedaço que pode faltar (o bit 5, por um sorteio à parte: o das variações segue o mesmo); no canivete
  acima de 27 graus as duas tiras ficam (a faixa de baixo do lado de fora presa) e a caixa de trás desce 1/4 de px (os tetos fora do mesmo
  plano); a semente das caixas do `montarCorrente` leva o lugar (a chave da frente); os carros tirados contados como carros distintos (as
  4 entradas da prova do limite são 2 carros em 2 listas cada; as 6.322 são entradas); o mobiliário da tombada pelas 8 quinas de cada
  caixa (`encostaNoCorpo`: nenhuma variação dos mundos de teste muda); os textos da decoração (linha 17) e da linha 2.
- **Um efeito conhecido, o save velho** (a regra 14 do plano): a F6 vale em todo mundo. Num save da 0.2.x atualizado, um articulado com
  caixas num chunk gerado antes e noutro gerado depois sai cortado na emenda (meia caixa reta e meia girada, ou o carro tirado de um chunk
  e posto no outro). Os outros cortes do fecho têm o mesmo efeito; quando a chave da rota nova existir (a 8.1a), o `RegraDaF6.ativa()`
  pode pedir a chave ligada. O integrador decide.
- **Fica com o integrador:** a prova da F6 no mapa do jogo com a J2 (o `Povoados.doJogo`), na junção 35.
