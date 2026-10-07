---
title: A ferrovia (o M4A1) — a passagem de nível com a cancela, o sinal, a cruz e a placa de aviso
atualizado: 07/10/2026
cobre: a sinalização da passagem de nível do M4A1a no mod Ruínas (estrada/CruzamentoDeNivel, SinalizacaoDaPassagem, FichaDaCancela, PoseDaCancela, EscritorDaPassagem; bloco/Cancela, CancelaBlockEntity, EtiquetasDaCancela, NoMastro, SinalDaFerrovia, CruzDaFerrovia, PecaDaCancela; o client CancelaRenderer e GuardaDoQuadro), o lab/gera_cancela.py, a parte da passagem no lab/gera_texturas.py e no lab/gera_mobiliario.py, e o comando cancela vitrine do devilsden_dev
---

# A ferrovia (M4A1)

## O que é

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

## Como funciona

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
  só o pé). O sinal: apagado 55, quebrado 30, falta uma luz 15. A cruz: inteira 45, desbotada 35, meia 20, e torta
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
  desviarem. Só geometria e o greide da rodovia: não lê o perfil do trilho.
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
- **O renderizador** (CancelaRenderer) desenha com o renderSingleBlock, a luz do lugar de cada grupo e até 96 blocos.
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

### Como entra no mundo (EscritorDaPassagem) e o que falta (rodada 2)
O escritor põe o que cai no chunk: de baixo para cima em cada coluna, parando no primeiro bloco que não cabe (cabe:
ar, planta sem água, entulho); o pé recebe a ficha. Hoje só a vitrine o usa (`/dd cancela vitrine`,
[[05-ferramentas-de-teste]]). Na rodada 2 (plano, seção 4): a malha chama o planejar para cada cruzamento de NÍVEL e o
Trilhos escreve com o escritor, no passo dos trilhos; o daEstrada da Estrada passa a contar a cancela, o sinal e a cruz;
os postes de luz, o mobiliário e a Frota somam as reservas.

## Medido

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

## Onde quebra, e como se percebe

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

## O que conferir antes de mexer

- **As chances e os números:** as constantes do topo da SinalizacaoDaPassagem (proposta do agente); o teste imprime as
  medidas.
- **Um canal novo:** dentro de 1100-1149; o teste dos canais reprova o que sair da faixa ou repetir.
- **A geometria da caixa e da lança:** o pivô (PoseDaCancela) e os modelos das peças (`lab/gera_cancela.py`) andam
  juntos; as caixas do sinal e a chapa da cruz estão copiadas no SinalizacaoDaPassagemTest (a lança não atravessa o
  mastro): mexeu no modelo do sinal ou da cruz, mexa lá também.
- **Um estado novo do sinal ou da cruz:** o enum da ficha e o do bloco têm os mesmos nomes (o teste confere).
- **A ferrugem das placas:** a placa de aviso é uma Placa: quando as placas ganharem a ferrugem, ela entra junto (a
  textura e o modelo de cada grau).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[transportes-m4a1]] · [[respostas-do-ajuste-m4a]] · [[nada-com-cara-de-padrao]] · [[arte-texturas-e-modelos]]
