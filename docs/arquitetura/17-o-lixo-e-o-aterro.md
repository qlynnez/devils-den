---
title: O lixo e o aterro sanitário — as lixeiras de metal das casas, as caçambas verdes do comércio, o lixo novo das calçadas e o aterro sanitário regional (a frente 1L da atualização de variação)
atualizado: 26/11/2026
cobre: mod Ruínas (cidade/PontosDeColeta, estrada/ColetaNoChunk, BlocosDaColeta, bloco/Lixeira, bloco/Cacamba, o pacote residuos — AterrosSanitarios, AterrosSanitariosDoMundo, PlantaDoAterroSanitario, DesenhosDoAterroSanitario, ObrasDoAterroSanitario —, BlocosDoAterroSanitario, o bloco da 1L do Material e da ObrasDaIndustria, client/CamadasDoLixo), mod Decoração (LixoNasRuas, Mobiliar, os miúdos novos da Mobilia), dev (IrNaColeta, IrNoAterroSanitario, o foco do IrNaDecoracao), lab/gera_coleta.py, lab/gera_aterro_sanitario.py, as partes novas de lab/gera_decoracao.py e lab/gera_texturas_decoracao.py, a cena coleta do lab/previa_blocos.py, os testes PontosDeColetaTest, AterrosSanitariosTest, PlantaDoAterroSanitarioTest, PreviaDoAterroSanitarioTest e LixoNasRuasTest, e o roteiro variacao-lixo; desde 05/11/2026, o lixo de verdade da rua da 3I (o Rua3I da decoração: o vento, a calçada da frente, o enganchado, a beira do lote, os miúdos novos; os objetos perdidos e o foco da caçamba na cota do LixoNasRuas)
---

# O lixo e o aterro sanitário (a frente 1L da atualização de variação, 17/10/2026)

O pedido do dono está em [[../design/01-capitulo-1-ambientacao]], "A atualização de variação (pedido do dono, 16/10/2026)", item 2:
"lixeiras nas casas, como as do Brasil mesmo, que são estruturas metálicas na frente das casas"; "pequenas caçambas verdes na calçada e no
meio da rua onde há comércio"; "o aterro sanitário, raro, com a chance calibrada por dados reais (proporção de aterros por número de
cidades)"; "o lixo espalhado como sacola rasgada: sacolas plásticas, jornais, papel, vidro quebrado, garrafas, latas, visível mas sem
poluir visualmente o cenário". O caminhão de lixo é da frente dos veículos (1V). O plano, os nomes, os sais e os contratos estão em
`docs/design/estudos/variacao/plano.md` (§5.3, §8 a §10). **Tudo aqui é proposta do agente**, salvo o que está entre aspas; os números
medidos têm a data.

## Como funciona

> **Desde a J2 (26/11/2026):** o "raio" das folgas desta página é o do DISCO do povoado, 30% maior na área no jogo (a metrópole
> de 433 a 593, a vila de 103 a 171, a ruína de 16 a 39; [[08-cidades-e-estradas]]): o aterro sai mais longe do centro, o sorteio é o de antes e o lugar foi medido de novo
> (o `SitiosNoMundoEscaladoTest`).

### As lixeiras e as caçambas (Ruínas: o plano é conta pura)
- **O plano da cidade** (`PontosDeColeta.plano`, feito uma vez por vila ou metrópole e guardado num cache próprio do Rodovias, pelo
  `Rodovias.sitioDaVariacao`, com teto de 48 cidades): lê a planta (os lotes, as ruas), a Sinalizacao (as peças e os pontos de ônibus) e os
  postes de luz, **sem mudá-los** (o `HashDeAntes` das cidades fica igual). `PontosDeColeta.perto` entrega os pontos de um retângulo (o
  contrato §8.1: o `NaColeta` e o filtro da coleta do `Estacionar` do mod Carros, a decoração e o dev).
- **A lixeira** na casa e no sobrado (`CHANCE_LIXEIRA_VILA` 50% nas vilas, `CHANCE_LIXEIRA_METROPOLE` 44% nas metrópoles, antes das perdas)
  e no muro da casa derrubada (`CHANCE_LIXEIRA_MURO`, 12%, sempre caída): na calçada da fachada (a rua paralela mais perto do meio dela, a
  conta do bicicletário), na coluna do meio-fio (55%) ou na de dentro; ao longo da frente, só no **quarto de fora** do lote (a porta e o
  portão ficam no meio), a 1 da divisa, a 3 ou mais de outro ponto, nunca a menos de 1 de uma peça do mobiliário, de um poste de luz (de pé
  ou caído) nem de um ponto de ônibus. Os lotes de cada lado de rua andam na ordem da estação: **nunca 4 lixeiras seguidas**. Os modelos (a
  suspensa 45%, a de grade 35%, a com tampa 20%), a forma (inteira 55, torta 15, caída 12, só o poste 12, sumida 6), a ferrugem (1 a 3: 35,
  40 e 25%), a sacola dentro (35%). Na cidade da queda de avião, nada no núcleo nem nos montes; perto dela, a inteira vira caída.
- **A caçamba** no comércio (`PontosDeColeta.chanceDaCacamba`: o mercado, o shopping, a feira, a oficina, o hospital, a conveniência, a
  escola, a loja, o banco, a farmácia), ao lado da entrada (3 a 5 do meio da fachada): na calçada (50%), na pista encostada no meio-fio (35%)
  ou **rolada no meio da rua** (15%: de 1 a 4 colunas de pista, girada, metade tombada); no máximo **uma por lado de quarteirão** (o lado de
  cada trecho de rua). Na pista só onde o asfalto não é meio bloco. O estado: inteira 30, gasta 45, tombada 20 (só na pista), sem a tampa 5.
- **O estado no Ponto** (o contrato tem um int só): a lixeira guarda a forma, a ferrugem e a sacola (`PontosDeColeta.forma`, `ferrugem`,
  `cheia`); a caçamba, 0 a 3.
- **No chunk** (`ColetaNoChunk.construir`, o gancho do `Estrada.place` depois do Mobiliario): o bloco só onde o mundo tem ar, o bloco de
  cima livre (os modelos passam de 16 px) e o chão firme; na calçada de laje de meio bloco, a laje vira a sapata de calçada inteira (o jeito
  dos postes e dos bicicletários). O entulho do prédio desabado ganha: o ponto fica sem bloco.
- **Os blocos** (`BlocosDaColeta`; as texturas e os JSON do `lab/gera_coleta.py`, os arquivos de material com o prefixo `coleta_`): as três
  `Lixeira` (`lixeira_suspensa`, `lixeira_de_grade`, `lixeira_com_tampa`: a facing para a rua, o estado, a ferrugem e a sacola: 96 estados
  cada) e a `Cacamba` (`cacamba_de_lixo`: a plástica de 1.000 L, as rodinhas, a tampa; 16 estados). Sem palavra nem marca. O cliente põe as
  lixeiras no recorte (`CamadasDoLixo`). A lixeira de muro e a caçamba metálica ficam reservadas (o corte).

### A caçamba de entulho (a decoração parte 3, a onda 3, a frente 3R, 31/10/2026)
Um tipo novo de ponto no mesmo plano e no mesmo contrato `perto` (o `PontosDeColeta.Tipo.ENTULHO`; [[08-cidades-e-estradas]], "A rua, a
obra, a praça e a rodovia da 3R"): a caçamba estacionária de aço de 3 × 2 na frente do esqueleto e do muro, planejada DEPOIS de todos os
pontos de antes (eles ficam os de antes), com o sal próprio (`SAL_DA_CACAMBA_DE_ENTULHO`, os canais 2450 a 2459). O ponto é a célula da parte
0 (a da frente, à esquerda de quem olha a frente); as 6 partes (e o entulho espalhado da tombada) pelo `PontosDeColeta.celulas(ponto)`; o
modelo do ponto é a cor (0 a 4) e o estado o da caçamba (cheia, pela metade, vazia, tombada, furada). Quem põe é o `ColetaNoChunk` (as partes
que caem no chunk; o ponto pode estar no vizinho). Os leitores: o `NaColeta.colunas` (o Carros) põe as 6 células nas que o carro evita (o
gancho mínimo da 3R); o `LixoNasRuas.foco` (a decoração) não faz o foco dela (o foco em volta é da 3I); o `IrNaColeta` e o medidor a contam
como mais um ponto. Medido no `Frente3RTest`: em 18% dos esqueletos e 7% dos muros do mundo 11 (a tentativa em 55% e 18%; a de 3 × 2 cabe em
~40%), 198 na pista e 216 na calçada.

⚑ **A resposta do dono (01/11/2026; o conserto de 05/11/2026): a caçamba sobe de 18% para ~20% dos esqueletos; o muro fica como está.** As
novas numa 2ª PASSADA, depois de todas as de antes (o `planejar`): só os esqueletos do dado entre a tentativa de antes (0,55) e a de agora
(`ENTULHO_NO_ESQUELETO_COM_A_RESPOSTA`, 0,62) tentam, no lado de quarteirão sem caçamba e nas células livres; as de antes, a do muro e os
outros pontos ficam onde estavam. A chave é a `RegraDasRespostas` das Ruínas (a regra de antes do conserto, só para as provas). Medido no
`Frente3RTest` (a faixa nova: de 19 a 22% dos esqueletos): 317 de 1.579 esqueletos (20,1%; antes 291), o muro 142 de 1.999 (um muro perto
de uma caçamba nova; as do muro, iguais), 206 na pista e 234 na calçada. O limite (`aRespostaDoDonoSoAcrescentaCacambasNosEsqueletos`, nas 70
primeiras cidades da amostra): 12 caçambas novas, cada uma na frente de um esqueleto; os 1.854 pontos de coleta de antes iguais; a rua da 3R
(328 peças, fitas, anéis e pontos de táxi) igual.

### O lixo novo das calçadas (Decoração)
- **Os montes de hoje** ficam nas **mesmas colunas** (o canal 0 do `LixoNasRuas`, 4%); muda só a divisão do canal 1 (`LixoNasRuas.sortear`):
  o saco 12, os sacos 8, o lixo espalhado 12, o entulho 12, o pneu 6, a caixa 12, a papelada 6, a sacola rasgada 12, o jornal 8, a garrafa
  PET 4, as garrafas de vidro 3, as latas 3, os cacos de vidro 2. O preto (o saco, os sacos e o pneu) cai de 42% para 26%; e o saco sai em
  **três cores** (o preto, o verde-escuro e o azul-acinzentado: a lista do blockstate, sorteada pela posição).
- **Os miúdos novos** (no fim da `Mobilia`): `SACOLA_RASGADA`, `JORNAL_NO_CHAO` (as colunas em blocos de cinza, nunca letra),
  `GARRAFA_PET`, `GARRAFAS_DE_VIDRO`, `LATAS_AMASSADAS` e `CACOS_DE_VIDRO` (o vidro de janela; as `GARRAFAS_QUEBRADAS` são os cacos de
  garrafa): sem colisão, dois arranjos pela posição (o espelhado), na meia-laje a camada do `LIXO_NA_LAJE`. O `PNEU_SOLTO` virou o anel
  redondo de oito pedaços, cinza de pó (a arte comum do pneu, §9.7: a banda com a luminância média 76,5; antes 27 a 35), e a `PILHA_DE_PNEUS`
  tombada, três pneus escorregados e deitados (antes, quatro de pé em fila).
- **Os focos** (`LixoNasRuas.focosDaRua`, o plano de cada rua feito uma vez e guardado no cache do Rodovias): em volta da lixeira cheia,
  caída ou só com o poste (90% delas: ~46% das lixeiras), 1 a 3 miúdos a até 2; em volta da caçamba, 2 a 6 (sacos, sacolas, caixas e
  miúdos) a até 3, mais um na tombada, também na pista quando ela está na pista; e a **sarjeta** (a coluna de pista junto do meio-fio, 1%) e o
  meio da pista (0,1%).
- **A cota** (a regra contra a saturação): a calçada de cada lado em células de 8 estações; no máximo 3 coisas de lixo e 1 de volume por
  célula, o dobro na célula de foco; os montes de hoje e os pontos contam e nunca saem; nenhum lado de quarteirão passa de 10% pelo lixo
  novo; nada defronte de uma entrada, nada igual encostado, nada a menos de 1 de uma peça do mobiliário, nada em cima de um monte ou de um
  ponto.
- **No chunk** (`Mobiliar`): os montes, os focos, as **manchas da carga** dos veículos (o contrato `Carga.manchasPerto` do mod Carros, a 1V:
  3 a 8 coisas no círculo, também no asfalto, fora das células que o Carros enche) e o **foco grande da frente de trabalho** do aterro (os
  sacos, as sacolas, as caixas e os miúdos em ~22% das colunas do lixo à mostra, fora das células dos veículos: o caminhão do Carros na
  plataforma, quando a 1V o puser). Conferido na integração da onda 1 (17/10/2026): as manchas saem do `Carga.manchasPerto` de verdade da
  1V (as do veículo do chunk vizinho também) e a frente de trabalho desvia das células do `Estacionar.veiculosDoChunk`; o `NoAterroSanitario`
  ficou fora da 1V (o corte do plano) e entrou na decoração parte 3 (a frente 1C, 18/10/2026: de 1 a 3 caminhões de lixo na frente de
  trabalho, [[09-os-carros]]); a frente de trabalho desvia deles pelo mesmo `Estacionar.veiculosDoChunk`.
- **Os miúdos de verdade** (a decoração parte 3, a frente 1F, 18/10/2026; o pedido do dono: "que não sejam meros pixels"; como funciona em
  [[14-a-decoracao]], "A decoração de fora da parte 3"): as mesmas colunas, a divisão nova do canal 1 (a sacola 11, o jornal no chão 5, o
  enrolado 2, as revistas 1, a pilha de jornais 0,5, a PET 4, as garrafas 3, a LATINHA 2,5, as latas 1, os cacos 2; o preto em 26%) e dos
  focos (a latinha, o enrolado e as revistas na lixeira; a pilha amarrada e a latinha na caçamba); a variante desenhada de cada miúdo pela
  posição (o canal 20: a PET deitada, de pé, amassada, sem a tampa, o grupo; a latinha deitada, de pé, amassada, pisada); os JORNAIS NA
  PORTA (os rolos empilhados na calçada da frente do portão de 5% das casas e dos sobrados: medido 4,4%, o canal 23; 2, 3 ou 4
  rolos, gastos ou não, pelo canal 24) e o CARRINHO DE BEBÊ
  vazio, raríssimo (2 em 1 milhão de colunas de calçada, ~0,06 por cidade: os canais 21 e 22). Os canais 25 a 39 ficam de reserva.

### O aterro sanitário (Ruínas: o pacote `residuos`)
- **O dado real e a raridade** (a crítica, ponto 9; o padrão da pergunta 7 ao dono): o SNIS-RS 2020 dá 1 aterro sanitário para cada 7,0
  municípios, e 87% dos que dividem unidade mandam o lixo para outro: o aterro é **regional**, e o município daqui é a metrópole. Só a
  metrópole sorteia (`AterrosSanitarios.CHANCE`, 62%), e uma parte não acha lugar.
- **O lugar** (`AterrosSanitarios`, o molde do sítio do presídio, no nível 5: lê os povoados, a ferrovia, os aeroportos, as pistas de
  terra, as quedas, os distritos, as bases e os bloqueios militares, os presídios e os postos; ninguém de antes o lê): a raio + folga do
  centro (`FOLGAS` 300, 420, 560, 720), num dos 16 rumos; longe das outras cidades (+250), das rodovias (40), dos trilhos (80), das ruínas,
  dos aeroportos (150), das pistas, das quedas, dos distritos, das bases e dos presídios (64) e dos postos; o chão cru com até 24 de desnível
  **nos pontos medidos** (a grade de 24, como a do presídio: só um piso, a coluna de verdade pode passar; nenhum teto de corte por coluna é
  prometido: o núcleo vai a H e a mistura volta ao natural, [[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]); o ACESSO de asfalto da
  portaria (virada para a cidade) até a beira da rodovia mais perto (até 400).
- **A planta** (`PlantaDoAterroSanitario`, numa caixa local u ao longo da frente e v para dentro, girada para o mundo; o núcleo de 180 a 260 ×
  140 a 200): a faixa da entrada (a portaria com a guarita e a cancela de tubo, a pista de asfalto, a balança de chapa de 3 × 16 no nível da
  pista com a cabine, a administração de 8 × 6: as obras do `DesenhosDoAterroSanitario`, postas pela Colocada da indústria); o **maciço em
  degraus** (2 ou 3 níveis de 5, o talude de 1 em 2, a berma de 3 com a canaleta de meia laje; por dentro 2 de lixo compactado e 1 de terra;
  por cima o chão do bioma e o mato seco); a **rampa** de cascalho na diagonal da face da frente (de 1 em 6 a 1 em 8, cortada de um lado e
  aterrada do outro) até a **frente de trabalho** (20 a 40 × 20 a 30 no topo, o lixo compactado à mostra, 1 abaixo); os **drenos** de gás
  apagados (o tubo, a tampa do queimador, a coroa de brita; sorteados no topo a 14 ou mais uns dos outros, sem grade, e ao longo das bermas;
  o caído só com a tampa no chão); 1 ou 2 **lagoas de chorume secas** (o talude forrado com a manta preta, rasgada pelo estrago, e o lodo seco
  rachado no fundo, 3 de fundo; o tubo que chega do pé do maciço; nada líquido); o **alambrado** nos mourões, com os buracos; o **cinturão**
  de árvores mortas por fora, em 2 ou 3 lados; a guarita sem teto no estrago forte.
- **No chunk** (`ObrasDoAterroSanitario.construir`, o gancho do `Estrada.place` depois dos presídios e antes da energia): o chão de cada
  coluna pelo alvo da planta (o que estava em cima sai, a árvore inteira), o alambrado, os drenos, o tubo da lagoa, as árvores; depois as
  obras pequenas. O terreno reservado (`AterrosSanitariosDoMundo.reservado`, inscrito no `DevilsDenRuinas`) cobre o alcance.
- **Os blocos** (`BlocosDoAterroSanitario`; o `lab/gera_aterro_sanitario.py`, os de material com o prefixo `aterro_`): `lixo_compactado`,
  `manta_de_pead` (a camada de 1 px), `lodo_seco` e `tampa_de_dreno`; o `Material` da 1L aponta para eles (o fardo, fora desta rodada, fica o
  entulho).
- **O contrato** (`AterrosSanitariosDoMundo`, §8.2): `ocupa` (o alcance com a folga de 8: a 1E desvia as torres), `reservado`,
  `lugaresDoCaminhao` (a rampa, a plataforma da frente de trabalho e, no estrago, o tombado: o `NoAterroSanitario` da 1V), `frentesDeTrabalho`
  (a decoração) e `perto`/`planta` (o dev).

## As medidas (17/10/2026, nos testes)

| o quê | medido | o alvo e o teto do plano |
|---|---|---|
| a lixeira | 38,8% das casas e dos sobrados (5 vilas e 2 metrópoles do mundo 11); 0 filas de 4 seguidas | 35 a 45%, teto 55% |
| a caçamba | 1 a cada 5,4 prédios de comércio; 7,3 por 10 km de rua; no máximo 1 por lado de quarteirão | 1 a cada 4 a 6 (~10 por 10 km); teto 15 |
| o lixo da calçada | 4,29% das colunas (os montes, os pontos e os focos); com a sarjeta e a pista, 4,87% | 5 a 6%, teto 6% (um pouco abaixo do alvo: as metrópoles têm menos casas que o estudo contou) |
| o preto | 24,1% do lixo da calçada | ≤ 30% |
| a pista | 0,356% das colunas de pista | ≤ 0,5%, teto 1% |
| o lado de quarteirão | 35 de 2.558 acima de 10%, todos pelos montes de hoje e pelos pontos (0 pelo lixo novo) | nenhum pelo lixo novo |
| o aterro | 77 de 247 metrópoles (31%); 0,343 por círculo de 5 km (mundos 11 e 22); λ 0,050 por caminhada de 10 km (60 caminhadas, nenhuma com dois) | 0,26 a 0,48 por círculo; λ ≤ 0,12 |
| os degraus | 0 vizinhos com mais de 1 de diferença em 12 aterros; da portaria se chega andando à frente de trabalho | — |

## O lixo de verdade da rua (a decoração parte 3, a frente 3I, 05/11/2026)

O pedido do dono é o da decoração parte 3 (a lista, §3.8; as fichas RU 3, 4, 5, 7, 8, 9, 10 e 12) e as palavras dele: "latas no chão,
garrafas plásticas no chão que não sejam meros pixels, mas que sejam realmente um objeto muito pequeno no chão, mas que seja um objeto
distinguível". ⚑ Tudo é proposta do agente. O código fica na decoração (`Rua3I`, `LixoNasRuas`; o como funciona em [[14-a-decoracao]]); a
chave é a `RegraDa3I`. Os miúdos novos têm de 2 a 8 px, com a forma legível de perto: o casco (a garrafa inteira, deitada, o gargalo
partido, o fundo com os dentes, os cacos), o copo (o copinho de café, o de tampa com o canudo, o tombado com o canudo fora, o americano), a
embalagem (a caixa de pizza fechada e aberta, a marmita de isopor, o saco de papel, a caixinha), o guarda-chuva (fechado, de boca para
cima, virado pelo vento, só a armação) e o calçado (o chinelo, o tênis de lado e de sola para cima, o sapato, o boné).
- **O vento da cidade** (a base 8): o lixo que ele leva encosta na face do obstáculo virada contra ele: o lixo acumulado (a rampa de lixo
  misturado com o chão do bioma, o alto de 10 px e o baixo de 4, o quarto de cone no canto, o baixo encostado no painel da grade), a sacola
  e a folha de jornal.
- **Onde cada coisa fica**: o saco rasgado no lugar de 30% dos sacos dos montes e dos focos (o rasgado de lado, o aberto pelo nó, o
  murcho; o grupo com um rasgado; 3 cores); os focos da porta do bar (o casco), da lanchonete (o copo) e do comércio (a embalagem) na calçada
  da frente; os objetos perdidos e o foco da caçamba de entulho na cota (o `PlanoDaRua`: um foco a mais só onde a cota deixa); o lixo
  acumulado na fachada contra o vento (3% das células da beira), no alambrado e no abrigo do ponto (25% dos abrigos); a sacola nas grades
  de ~metade dos prédios com cerca, no tronco morto, na concertina do presídio (metade dos presídios); a folha no alambrado, no vidro do
  abrigo (10%) e no pé do poste inteiro (2,5%); o foco do ponto de ônibus (40% dos pontos da metrópole, 20% dos da vila); os jornais da
  banca aberta e revirada (85% delas); o bota-fora (0,4% das casas: λ 0,33 por 10 km de rua, o teto da ficha 0,5).
- **A cota de hoje fica**: os montes e os focos de antes saem iguais, na mesma ordem (o `Frente3ITest.osFocosDaRuaSoAcrescentam`: 1.419
  focos iguais em 1.330 ruas); o que a 3I acrescenta vai no fim da lista (306 guarda-chuvas, 250 objetos, 44 do foco da caçamba). No
  medidor de repetição (a fonte `lixo`, a `Coleta` do dev), o perdido é a família `perdido`, longe da lixeira de propósito (fora do
  `foco_solto`, que segue em 0: o build inteiro de 05/11/2026 furou nele, 68, antes da família), e o foco da caçamba de entulho cai no
  `foco` (ela também é ponto de coleta).
- **Medido** (o `Frente3ITest`, nas 7 cidades do mundo de teste 11 e nas lojas de mais 6 metrópoles, 05/11/2026): as mesas em 20% dos 94
  bares e lanchonetes; o casco em 38 portas de bar, o copo em 20 de lanchonete e em 30 pontos, a embalagem em 110 lugares; o lixo
  acumulado em 11 fachadas, 7 grades e 18 abrigos; a sacola em 23 grades, 7 troncos e 1 muro; a folha em 7 grades, 4 postes e 1 vidro; 78
  sacolas na concertina de 8 de 16 presídios; a banca com os jornais em 10 de 11 abertas (80 cidades); 5 móveis em 3 barricadas; o lugar dos
  ganchos: 22% dos prédios com cerca contra o vento prendem lixo. A variante que define cada coisa sai (o gargalo partido, o copo tombado,
  a pizza aberta, o guarda-chuva virado, o saco aberto pelo nó, a sacola na concertina, o guarda-sol caído e o na mesa).

## O lixão da vila e o fardo de reciclável (a decoração parte 3, a frente 4R, 10/11/2026)
O `estrada/Lixao4R`: em 10% das vilas (nunca a menos de 2.000 de um aterro), o lixão da BEIRA DA RODOVIA (sem a estrada de terra: a ficha
deixa), numa rodovia da vila, de 60 a 200 além da borda dela, a 24 do eixo (fora da cerca da 3O), sem terraplenagem (o chão do bioma, nada
em cima de árvore nem de água). A mancha irregular de 28 a 44 por 22 a 34: os MONTES de lixo compactado de 1 a 4 (o meio mais alto), os
pneus, o entulho e a laje de entulho, os tambores; no GRANDE (35%), os FARDOS (inteiro, desmanchado, tombado; o queimado só no lixão
queimado); o QUEIMADO (40%: o chão queimado estático em ~40% da mancha, nada aceso). Nada no caminho: as outras rodovias, os povoados, os
postos, as indústrias, as bases e os bloqueios militares, os presídios, os aterros, as subestações, os aeroportos e as minas. O CONTRATO
`Lixao4R.lixao(r, vila)` (o retângulo, o grande, o queimado e o lugar da CARCAÇA, a 4C; os descartes, a decoração); o `perto` lido pelo
medidor (as raras de longe: "lixões das vilas a até 512", no máximo 2, como a pista de terra e o bloqueio militar: o 1º build
com a 4R, 12/11/2026, mediu 2 na pior caminhada, duas vilas vizinhas com o lixão). O FARDO DE RECICLÁVEL (o bloco `fardo_de_reciclavel`: o papelão, a
PET, a lata, o filme, a sucata; inteiro, desmanchado, tombado, queimado) no lixão e junto do portão de 25% dos armazéns (o Industria4R). Medido
(o Frente4RTest): o lixão em 10 das 122 vilas (grande 8, pequeno 2, queimado 4), ~790 colunas de mancha cada, 134 fardos. O barraco do
catador e a cerca caída ficaram de fora (o relatório).

## Onde quebra, e como se percebe
- **O monte que sumiu:** a lixeira (ou a caçamba) ficou na coluna de um monte de hoje: o ponto é das Ruínas e vem antes; o monte não
  entra no mundo (a conta das colunas não mudou: o `LixoNasRuasTest` prova).
- **A lixeira sem bloco:** o entulho do prédio desabado na calçada, o bloco de cima ocupado ou o chão mole; o plano ainda a conta (o foco
  pode sair em volta do nada).
- **O aterro raro demais ou comum demais:** a `CHANCE` ou as `FOLGAS` (a maioria dos candidatos cai no acesso e no Voronoi: os
  "motivos" do `/dd aterro_sanitario contar`); o `AterrosSanitariosTest` mede de novo.
- **O cubo roxo:** um estado sem modelo (rodar o `lab/gera_coleta.py`, o `lab/gera_aterro_sanitario.py` ou o `lab/gera_decoracao.py`).
- **Os pixels de outro bloco no alto do cesto ou na tampa da caçamba:** uma face sem a UV escrita numa peça que passa de 16 px (o jogo faz
  a conta pela posição, sai de 0..16 e lê a textura vizinha no atlas; a prévia sem "uv" estica a textura inteira e não mostra). O
  `lab/gera_coleta.py` escreve a UV de cada face, deslocada para dentro de 0..16, e o `conferir` dele reprova a face sem ela (a revisão de
  17/10/2026: eram 156 faces).

## O que conferir antes de mexer
- Os testes: `PontosDeColetaTest` (a calçada e o topo da conta, as peças, a distância entre os pontos, as frequências, a ordem, os canais),
  `AterrosSanitariosTest` (a média por círculo, o λ por caminhada, a franja, as folgas, a ordem, o resto igual com e sem os aterros, a
  reserva e o contrato, os canais), `PlantaDoAterroSanitarioTest` (o alcance, os degraus, o caminho até a frente de trabalho, os drenos, as
  lagoas, as obras), `PreviaDoAterroSanitarioTest` (`aterro_cima_N.png` e `aterro_3_4_N.png`, na pasta da DEVILSDEN_PREVIAS ou em
  `java.io.tmpdir/devilsden-previas-aterro`) e `LixoNasRuasTest` (a digital das colunas dos montes, o preto, a cobertura e a cota, os
  focos, os canais).
- As prévias dos blocos: `python lab/previa_blocos.py coleta` e `python lab/previa_blocos.py decoracao_miudos --mod decoracao` (a cena com
  os miúdos, o pneu e a pilha).
- No jogo: `/dd coleta ir lixeira|cacamba INDICE VISTA DIST ALT`, `/dd coleta contar RAIO`, `/dd aterro_sanitario ir CENA INDICE VISTA DIST
  ALT` (a cena inteiro, portaria, balanca, administracao, degraus, rampa, frente, drenos, lagoa ou cinturao), `/dd aterro_sanitario contar
  RAIO` e `/dd decoracao foco INDICE`; o roteiro `mods/dev/roteiros/variacao-lixo.txt` (o mundo novo `teste_var_lixo`).
- Os números (as chances, os tamanhos, as folgas, a cota) são proposta do agente, para o dono revisar pelas fotos.

Vizinhos: [[14-a-decoracao]] (os móveis e o lixo de antes) · [[08-cidades-e-estradas]] · [[18-a-energia]] · [[00-mapa]]   Origem:
[[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] · [[arte-texturas-e-modelos]] · [[props-junto-dos-veiculos]]
