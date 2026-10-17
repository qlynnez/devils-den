# As ideias da equipe comércio, escritório e casa (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 ideias novas da equipe "comércio, escritório e casa" para a decoração parte 3: o supermercado (as prateleiras quebradas, os produtos, os carrinhos, o açougue e a padaria), as lojas, o restaurante e o bar, o escritório, a casa por dentro (o quarto de criança sem o berço, os estados aberto e quebrado) e por fora (o quintal, a varanda, a garagem). Cada uma com o tamanho, as variações, a raridade, o porquê, a prova de que não existe (o [[inventario]]) e do que depende. Só leitura e este arquivo: nada foi rodado (a máquina do dono renderizava um vídeo)

**O pedido** (17/10/2026, [[../../01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a parte 3 é "focada em
expansão": "explore mais recursos e conceitos que não apareceram nas duas primeiras versões". Das áreas que o dono nomeou, esta equipe
cobre as prateleiras de supermercado quebradas, "com algum andar caído da prateleira, elas espalhadas no chão". O resto do foco (os
produtos nas prateleiras e caídos, os carrinhos, o açougue e a padaria vazios, as lojas, o restaurante e o bar, o escritório, o quarto de
criança sem o berço, a garagem, o quintal, a varanda, os estados quebrado e saqueado) é o foco que a equipe recebeu, não frase do dono:
o texto abaixo só põe entre aspas o que o dono disse.

## Como a lista foi feita

- **Conferida contra o inventário** (as seções 1 a 6) e, onde havia dúvida, contra o código: a gôndola, o carrinho e os miúdos no
  `lab/gera_decoracao.py`; a casa e a varanda no `Arquiteto.casa`; o de parede no `Interiores.livreEmCima`; as caras da loja no
  `Interiores.caraDaLoja`; o gasto do espelho e da tela no `lab/gera_texturas_decoracao.py` (já é o trincado: por isso o espelho trincado
  não entrou no item 31).
- **As regras firmes** (o inventário, 5.1): nenhuma palavra, letra, número nem logo (as notas, as caixas de arquivo, os produtos e o
  guarda-sol são só cor e forma); a arte por código; nada aceso (o forno, a coifa, a máquina de café, o computador, apagados); nada
  líquido (a tinta seca, a garrafa de óleo opaca, o balcão refrigerado sem gelo); sem fogo nem lava (a churrasqueira, o forno e a coifa
  frios, só com a fuligem, o queimado estático); sem bicho e nada com rosto (o açougue sem carne, os brinquedos só forma e cor, o manequim
  continua sem rosto); nenhuma arma (o açougue sem cutelo nem faca, os talheres sem faca); a lore só como âncora, nunca acrescentada.
- **Nada com cara de padrão:** toda ideia tem de 4 a 8 variações, a chance é por objeto e a forma, a cor e o arranjo saem da posição.
- **O raro fica raro** (o inventário, 5.1): cada item em 20 a 60% dos cômodos do ambiente dele (o que define o ambiente pode passar); a
  cena rara abaixo de 0,5 por caminhada de 10 km, no máximo uma por prédio.
- **O que veio de antes** (o inventário, 5.5): 8 itens, cada um com a origem citada. Os outros 32 não estão em lista nenhuma.
- **Fora do foco:** a farmácia, o refeitório, a delegacia e a escola aparecem só como "se a equipe dela quiser".

## A lista (40)

| # | id | o que é | tipo | onde | raridade |
|---|---|---|---|---|---|
| 1 | gondola_com_andar_caido | a gôndola com o andar de cima caído, os dois em V ou só o esqueleto; a prateleira de parede despencada | variante | mercado, vendinha | 40 a 55% dos salões, 1 a 4 gôndolas |
| 2 | prateleiras_caidas | as tábuas da gôndola soltas no chão, cruzadas, com produtos no meio | objeto pequeno | o corredor, na frente da gôndola quebrada | só com a gôndola quebrada (85% delas) |
| 3 | produtos_no_chao | as latas de conserva, a garrafa de óleo, os pacotes, as caixinhas e a longa vida caídos | objeto pequeno | mercado, estoque, vendinha | 35 a 50% dos salões |
| 4 | gondola_ultimos_produtos | a gôndola com os produtos de verdade contados, ou um só | variante | mercado, vendinha | 30 a 45% das gôndolas |
| 5 | carrinhos_encaixados | a fila de carrinhos encaixados; o solto com as compras, sem roda, amassado | bloco | a entrada do mercado | uma fila em 45% dos salões |
| 6 | caixa_registradora_arrombada | a gaveta puxada, a tela furada; as notas sem número no chão | variante | os balcões com caixa, o caixa de mercado | 20 a 35% dos caixas |
| 7 | mercado_saqueado | a cena: as gôndolas quebradas, os produtos, os carrinhos, os caixas, o rastro na calçada | cena | o MERCADO | rara: 3% dos mercados |
| 8 | balcao_refrigerado | o balcão de vidro curvo com as bandejas vazias | bloco | o fundo do mercado, o açougue, a padaria | todo açougue; 35% dos salões |
| 9 | trilho_de_ganchos | a barra de inox com os ganchos vazios | bloco | a parede do açougue | 70% dos açougues |
| 10 | forno_de_padaria | o forno de lastro de três portas, frio | bloco | a padaria, o canto da padaria do mercado | 85% das padarias |
| 11 | expositor_de_paes | a estante com os cestos de vime inclinados, vazios | bloco | padaria, vendinha, lanchonete | toda padaria; 10 a 15% fora |
| 12 | carrinho_de_assadeiras | a estante de rodinhas com as assadeiras | bloco | padaria, cozinha do restaurante | 60% das padarias |
| 13 | caras_novas_da_loja | a padaria, o açougue e o material de construção; os cantos do mercado | capacidade | a loja de rua, o mercado grande | 12% das lojas |
| 14 | sacos_de_cimento | a pilha de sacos de papel com o cimento empedrado | bloco | material de construção, garagem, quintal, ESQUELETO | 70% das lojas de material |
| 15 | latas_de_tinta | as latas de 18 litros com o escorrido seco e o pincel duro | bloco | idem | 80% das lojas de material |
| 16 | carrinho_de_mao | o carrinho de obra | bloco | idem | 70% das obras paradas |
| 17 | manequim_desmontado | o tronco, a cabeça lisa e o braço no chão | objeto pequeno | loja de roupa, shopping | 25 a 35% das lojas de roupa |
| 18 | roupas_no_chao | as roupas e os cabides largados | objeto pequeno | loja de roupa, quarto, lavanderia | 30 a 40% das lojas de roupa |
| 19 | bancada_de_inox | a mesa de cozinha profissional com as panelas embaixo | bloco | restaurante, lanchonete, padaria, açougue | 50% das cozinhas de restaurante |
| 20 | coifa | a coifa de inox com a fuligem velha | bloco | em cima do fogão industrial | 55% dos fogões do restaurante |
| 21 | balcao_chopeira_e_cafeteira | a chopeira e a máquina de café no balcão | variante | bar, padaria, lanchonete | 35% dos bares; 50% das padarias |
| 22 | cacos_de_louca | os cacos de prato de friso, a xícara, o copo americano | objeto pequeno | cozinha, restaurante, bar | 15 a 25% |
| 23 | mesas_na_calcada | as mesas e as cadeiras do bar na calçada; o guarda-sol | cena | a calçada do bar, da lanchonete, da padaria | 25% dos bares |
| 24 | persiana | a persiana de alumínio: inteira, torta, caída | bloco | as janelas do escritório e do banco | troca 45% das cortinas deles |
| 25 | forro_caido | as placas do forro rebaixado no chão | objeto pequeno | escritório, banco, shopping | 25 a 40% no prédio destruído |
| 26 | computador_no_chao | o gabinete aberto e esvaziado, o monitor de bruços | objeto pequeno | escritório, banco, eletrônicos | 20 a 35% das salas |
| 27 | caixas_de_arquivo | a pilha do arquivo morto, arrumada ou desabada | bloco | escritório, banco | 25 a 35% das salas |
| 28 | cofre_arrombado | o cofre pequeno de porta forçada; o fechado raríssimo | bloco | diretoria, agência, vendinha, estoque | raro, um por prédio |
| 29 | armario_aereo | o armário na parede da cozinha, de porta pendurada | bloco | cozinha, quitinete | 45 a 60% das cozinhas |
| 30 | estado_aberto | as portas e as gavetas abertas (o aberto é o vazio) | variante | geladeiras, guarda-roupa, armários, gavetas | 25 a 40% dos postos pela receita |
| 31 | estado_quebrado | a mesa manca, a cadeira desmontada, o sofá afundado, a TV estourada... | variante | casa, restaurante, bar, eletrônicos | 5 a 15% de cada |
| 32 | gaveta_no_chao | a gaveta arrancada, de boca para baixo | objeto pequeno | quarto, sala, cozinha, escritório | 15 a 25% dos quartos |
| 33 | quarto_de_crianca | a cara nova do quarto, sem o berço | cena | o menor quarto | 25% das casas com 2+ quartos |
| 34 | bau_de_brinquedos | o baú pintado com a tampa aberta | bloco | o quarto de criança | 60% deles |
| 35 | brinquedos_no_chao | a bola, os blocos, o carrinho, o xilofone; o tapete de EVA | objeto pequeno | quarto de criança, sala, quintal | 70% dos quartos de criança |
| 36 | quintal_e_varanda | pôr no quintal e na varanda larga | capacidade | o lote da casa e do sobrado | 40 a 60% dos quintais seguem vazios |
| 37 | cadeira_de_fio | a cadeira de área de fio de plástico | bloco | varanda, quintal, oficina | 55% das varandas largas |
| 38 | rede_de_dormir | a rede listrada pendurada em barriga | bloco | sala, quarto, quitinete, varanda, quintal | 3 a 20% |
| 39 | churrasqueira | a de alvenaria e a de ferro, frias | bloco | quintal, varanda, bar, churrascaria | 6 a 10% |
| 40 | garagem_da_casa | a garagem embutida com a porta de aço | estrutura | as casas de corpo largo | 20% delas |

## Os 40, um a um

### O supermercado e o saque

**1. gondola_com_andar_caido — A gôndola com o andar caído** (variante)
- **Onde:** o salão do MERCADO e a vendinha; a mesma quebra na prateleira de parede (a vendinha, o mercado, o estoque, os eletrônicos). A
  farmácia usa o mesmo bloco da gôndola: a equipe dela decide se sorteia.
- **O que é:** três desenhos novos da gôndola de hoje (16 × 16 × 13 px; o rodapé, o painel do meio, as três prateleiras de 0,5 px em y
  1,5, 6,5 e 11,5 de cada face, a fita branca de preço sem letra na beira). (1) O andar de cima caído: a prateleira de y 11,5 de uma face
  solta de uma ponta e inclinada ~25° até apoiar no andar do meio; os pacotes escorregados juntos na ponta baixa e dois no chão da frente.
  (2) Os dois andares em V: a de cima e a do meio soltas de pontas opostas, os pacotes amontoados no rodapé. (3) O esqueleto: só o rodapé,
  o painel do meio de chapa furada (os furos escuros de 1 px a cada 2) e as mãos-francesas de 1 × 3 px espetadas, sem prateleira (as
  tábuas estão no chão: o item 2). Na prateleira de parede, a tábua de cima solta de um lado, em diagonal, com os produtos escorregados
  até o chão. Cada desenho também no gasto.
- **Variações:** o andar de cima caído (a outra face inteira); os dois andares em V; o esqueleto; cada um no gasto (a ferrugem nos
  montantes, a fita descascada); na prateleira de parede, a tábua pendurada de um lado; a ponta caída à esquerda ou à direita (pela
  posição).
- **Raridade:** ocasional. Em 40 a 55% dos salões (mais no prédio destruído), de 1 a 4 gôndolas por salão; 15% das vendinhas; metade das
  gôndolas do mercado saqueado. Menos de 1 em 8 gôndolas: o corredor quebrado é achado, não a regra.
- **Por quê:** é a frase do dono ("prateleiras quebradas, com algum andar caído da prateleira"); quebra a fileira de gôndolas iguais, que
  hoje só varia entre inteira, quase vazia e deitada.
- **É novo porque:** o inventário, 6.1: "a prateleira com um andar caído" não existe; 1.2: a gôndola e a prateleira de parede são IGT, sem
  variante.
- **Depende de:** a gôndola e a prateleira de parede passarem a bloco com variante (o `BlocoMovelComVariante` da parte 2: o 0 é o de
  hoje, 1 a 3 estes, 4 e 5 o item 4); a troca no lugar do pós-passe (sem mexer na digital das receitas); a textura da chapa furada.

**2. prateleiras_caidas — As prateleiras caídas no chão** (objeto pequeno)
- **Onde:** o corredor do mercado, na célula da frente da gôndola quebrada (o item 1) e da prateleira de parede despencada; o mercado
  saqueado; o estoque.
- **O que é:** duas ou três tábuas de gôndola soltas no chão (cada uma 15 × 0,5 × 5,5 px, aço cinza, a fita branca de preço de 0,6 px na
  beira, sem letra), cruzadas a 22,5° e a −30°, uma apoiada na outra (no máximo 1,5 px de alto), com 2 a 4 produtos entre elas (os do item
  3). Passável e sem colisão, como a papelada.
- **Variações:** duas cruzadas; três em leque com os produtos no meio; uma com a mão-francesa ainda presa (o gancho de 2 × 3 px); a tábua
  dobrada em V (2 px); o gasto (a ferrugem, a tábua torta); dois arranjos pela posição.
- **Raridade:** ocasional, e só como consequência: 85% das gôndolas no esqueleto ou no andar caído ganham uma na célula da frente; nunca
  aparece sem a gôndola quebrada perto.
- **Por quê:** é a outra metade da frase do dono ("elas espalhadas no chão"); o corredor ganha o rastro do que caiu.
- **É novo porque:** o inventário, 6.1: só existem a gôndola tombada inteira, o lixo espalhado e as caixas; nenhuma tábua solta (o entulho
  é de concreto; a chapa retorcida é dos aviões).
- **Depende de:** o item 1 (o pós-passe põe a tábua na frente da gôndola quebrada); a camada passável (existe); os materiais de hoje.

**3. produtos_no_chao — Os produtos caídos** (objeto pequeno)
- **Onde:** o salão do mercado (na frente das gôndolas, mais perto das quebradas), o estoque, a vendinha (a saqueada sobretudo), o mercado
  saqueado. Nunca fora dos prédios: lá ficam os miúdos do lixo.
- **O que é:** um grupo de 4 a 7 embalagens fechadas, cada uma com a forma que se reconhece: a lata de conserva (3 × 4 × 3 px, o cilindro
  de duas caixas cruzadas, a folha de flandres prateada com a faixa vermelha, verde ou amarela, sem letra); a garrafa de óleo (2 × 6 × 2 px,
  o plástico amarelado opaco e a tampa vermelha, nada de líquido à vista); o pacote de 5 kg (5 × 2 × 3 px, o travesseiro de plástico
  branco, pardo ou amarelo com a janelinha mais escura); a caixinha (4 × 5 × 1,5 px, deitada, a cor lisa com o quadrado claro); a caixa
  longa vida (2,5 × 4 × 2,5 px, branca com a faixa azul). Passável, sem colisão.
- **Variações:** as latas (duas de pé, uma deitada, uma amassada); os pacotes (um rasgado com o grão espalhado, a mancha clara de 1 px);
  as caixinhas e a longa vida (uma esmagada); a mistura; o fardo de 6 longa vida com o plástico rasgado; dois arranjos e as cores das
  faixas pela posição.
- **Raridade:** comum dentro do mercado, ocasional fora: 35 a 50% dos salões (1 a 6 grupos), 20% dos estoques, 15% das vendinhas (70% das
  saqueadas). No máximo 60%, para o mercado ainda ter corredor limpo.
- **Por quê:** é o produto como objeto, "um objeto muito pequeno no chão, mas que seja um objeto distinguível" (o pedido do dono para o
  lixo, aqui aplicado dentro do mercado); hoje o produto só existe como textura chapada na prateleira.
- **É novo porque:** o inventário, 1.2 e 6.1: os miúdos da 1L (as latas de alumínio amassadas, a garrafa PET, as garrafas de vidro) são
  lixo de rua e "nunca dentro de um prédio"; não existe produto lacrado (só as texturas `pacotes` da gôndola e `produtos` da prateleira).
- **Depende de:** as texturas novas (a lata em 3 cores, o pacote em 3, a caixinha em 3, a longa vida); a camada passável e os arranjos
  pela posição (os dos miúdos); o pós-passe.

**4. gondola_ultimos_produtos — A gôndola com os últimos produtos** (variante)
- **Onde:** o salão do mercado, a vendinha; a prateleira de parede (a vendinha, o mercado, o estoque).
- **O que é:** dois desenhos da gôndola em que a textura chapada `pacotes` sai e ficam os produtos de verdade (os modelos do item 3, de
  pé). (4) Os últimos de pé: no andar de baixo, 5 latas lado a lado, um vão, mais 2; no do meio, 2 pacotes deitados e uma caixinha caída;
  o de cima vazio; na outra face, 3 longa vida encostadas na ponta. (5) O último: as três prateleiras vazias e um produto só no meio de uma
  delas (a lata ou a garrafa de óleo). Na prateleira de parede, o mesmo: os produtos contados em vez da textura.
- **Variações:** os últimos de pé; o último produto sozinho; as cores dos produtos pela posição; o gasto (os produtos tombados e
  desbotados); na prateleira de parede, a fileira de latas com o vão.
- **Raridade:** ocasional: 30 a 45% das gôndolas dos salões (3 a 10 por salão), 20% das vendinhas; "o último" é raro (1 em 20 gôndolas).
- **Por quê:** o produto na prateleira vira objeto contável, e o vão na fileira conta o saque sem nenhuma palavra; o que está na prateleira
  e o que caiu são o mesmo desenho.
- **É novo porque:** o `gondola()` do `lab/gera_decoracao.py` e o inventário, 1.2: a gôndola tem só a textura cheia e o gasto quase
  vazio; nenhum produto modelado.
- **Depende de:** o item 1 (as variantes 4 e 5 do mesmo bloco); os modelos e as texturas do item 3.

**5. carrinhos_encaixados — A fila de carrinhos encaixados** (bloco)
- **Onde:** o salão do mercado, na parede junto da entrada (fora das células reservadas), entre os caixas e a porta; o estoque (10%).
- **O que é:** três carrinhos de compras encaixados num bloco: os cestos de grade sobrepostos com 2 px de recuo cada, as três alças
  vermelhas em degrau atrás, as rodinhas de borracha (a arte do carrinho de hoje: a grade, o cromado, o plástico vermelho); os vizinhos em
  fila fazem a fila comprida (2 ou 3 blocos). Tomba como os outros (a fila deitada de lado, ainda encaixada). E três variantes do carrinho
  solto de hoje: com as compras (3 a 5 produtos do item 3 no cesto), sem uma roda (o cesto inclinado 10° para o canto que falta) e
  amassado (a grade dobrada para dentro).
- **Variações:** a fila de 3; a fila de 2 e o vão; a fila torta (o último a 22,5°); tombada, ainda encaixada; o gasto (a ferrugem, uma
  roda faltando); o solto com as compras; o solto sem uma roda; o solto amassado.
- **Raridade:** ocasional: uma fila em 45% dos salões (duas nos de 200+ células), nenhuma na vendinha; as variantes do solto em 25 a 35%
  dos carrinhos.
- **Por quê:** a entrada do mercado brasileiro tem a fila de carrinhos; o carrinho largado com as compras é o gesto interrompido; os
  carrinhos tombados do foco já existem, mas são todos o mesmo carrinho vazio.
- **É novo porque:** o inventário, 1.2: o `carrinho_de_compras` é um só, vazio, IGT; não há fila nem carrinho com coisa dentro.
- **Depende de:** o pós-passe (acrescenta junto da entrada, onde a densidade e o caminho deixam); o carrinho solto como bloco com
  variante; os produtos do item 3.

**6. caixa_registradora_arrombada — A caixa registradora arrombada e as notas** (variante)
- **Onde:** o balcão com a caixa (a vendinha, a loja de roupa, os eletrônicos, o bar, o restaurante, a lanchonete, a praça de alimentação
  e as caras novas) e o caixa de mercado; o chão em volta.
- **O que é:** a variante arrombada dos dois móveis de caixa: a gaveta da registradora puxada para fora (6 × 1,5 × 4 px, a bandeja de
  moedas com as 5 divisões vazias), a tampa torta e a tela apagada furada; no caixa de mercado, a gaveta pendurada e a esteira cortada.
  Junto, a camada nova `notas_no_chao`: 6 a 12 notas de papel (retângulos de 3 × 1,5 px em verde, azul, pardo e laranja desbotados, com o
  oval claro no meio; nenhuma letra, nenhum número, nenhum rosto), espalhadas e passáveis.
- **Variações:** a gaveta puxada e vazia; a gaveta caída no chão (a do item 32); a registradora arrancada (só o pé e o fio); com as notas
  em volta; o caixa de mercado de gaveta pendurada e esteira cortada.
- **Raridade:** ocasional: 20 a 35% dos caixas em 40% dos salões; 25% dos balcões com caixa (70% na vendinha saqueada); as notas em 30%
  das arrombadas.
- **Por quê:** o caixa é a primeira coisa que se arromba, e marca o saque em todo o comércio, não só na vendinha. As notas largadas no chão
  combinam com a lore (a energia elétrica é a moeda) sem dizer nada além dela (proposta do agente).
- **É novo porque:** o inventário, 1.2: o `balcao_com_caixa` e o `caixa_de_mercado` são IG, sem arrombado; 1.3: o saque só existe na
  vendinha (o tombado em 50%); não há nota nem gaveta solta.
- **Depende de:** os dois móveis como blocos com variante; a textura das notas; o item 7 e o saque da vendinha usam a variante em 70 a 80%.

**7. mercado_saqueado — O mercado saqueado** (cena)
- **Onde:** o salão e o estoque de um MERCADO; a calçada e o estacionamento da frente.
- **O que é:** a cena rara que junta as quebras: metade das gôndolas no andar caído ou no esqueleto (as prateleiras caídas na frente), 30%
  tombadas, os produtos caídos em 70% dos corredores, 60% dos carrinhos tombados ou com as compras, 80% dos caixas arrombados (com as
  notas), as geladeiras de bebidas de porta aberta (o item 30), o estoque com a porta-pallet vazia e as caixas de papelão rasgadas; fora, o
  rastro: 1 a 3 carrinhos e cestas largados na calçada e no estacionamento, a até 12 blocos da porta, um tombado, com produtos em volta.
- **Variações:** o saque leve (só o fundo, as geladeiras e os caixas); o saque pesado (o salão inteiro); com o rastro na calçada; o saque
  só do estoque; a fileira derrubada em dominó (3 gôndolas seguidas tombadas no mesmo rumo).
- **Raridade:** rara: 3% dos mercados (metade dos 6% do EVD B5, porque uma caminhada pelo centro de uma metrópole vê de 5 a 15 mercados), no
  máximo uma por prédio; a meta é ficar abaixo de 0,5 por caminhada de 10 km (o teto das cenas), conferida pela autoauditoria.
- **Por quê:** é onde o pedido das prateleiras quebradas aparece inteiro, como lugar e não como peça solta; os outros mercados continuam
  só gastos, e o saqueado vira o achado.
- **É novo porque:** o inventário, 5.5 e 6.1: "o saque (o mercado, a farmácia, a loja de roupa)" foi proposto no EVD B5 e nunca feito; hoje
  só a vendinha tem saque (12%).
- **Depende de:** os itens 1 a 6 e 30; o `SAL_CENAS` e a regra de uma cena por prédio (os da sala saqueada); o rastro de fora pede a
  colocação na calçada perto do prédio (o modo do `LixoNasRuas`, os focos).

### O açougue e a padaria

**8. balcao_refrigerado — O balcão refrigerado de vidro curvo** (bloco)
- **Onde:** o fundo do salão do mercado (o canto do açougue e dos frios: 3 a 6 módulos no lugar de geladeiras do fundo), o AÇOUGUE e a
  PADARIA (as caras novas, o item 13), a vendinha de 20+ células (1 ou 2).
- **O que é:** um módulo de 16 px de largo, 13 de alto e 14 de fundo (os vizinhos emendam o balcão comprido, como a longarina): a base de
  aço branco com os pés enferrujados e a grade escura do motor embaixo, o tampo de inox atrás (o lado do balconista), a frente de vidro
  curvo em três caixas (a de baixo em pé, a do meio a 30°, a de cima a 60°); dentro, quatro bandejas de inox vazias (3 × 0,5 × 4 px), uma
  faltando, uma tombada. Nada de carne, nada de gelo.
- **Variações:** inteiro, as bandejas no lugar; sem as bandejas; o vidro estourado (só o caixilho, os cacos de janela de hoje dentro e no
  chão da frente); a ponta (o lado fechado com a chapa, para a fila acabar); o gasto (a ferrugem na base, o vidro trincado, a borracha da
  porta de trás pendurada).
- **Raridade:** ocasional no total e comum onde existe: 35% dos salões; todo açougue (o que define o ambiente); 30% das padarias; 10% das
  vendinhas grandes.
- **Por quê:** sem o balcão de vidro curvo não há açougue nem frios que se reconheçam; o vidro vazio com as bandejas soltas mostra o que
  faltou sem mostrar nada (o foco da equipe: o açougue e a padaria vazios).
- **É novo porque:** o inventário, 5.5: o `BALCAO_REFRIGERADO` ("o de frios e de açougue, o vidro curvo") é um dos 47 de prioridade B e
  C do EVD B3 (este, B), nunca feito; 1.2: o mercado só tem as geladeiras de porta, o freezer horizontal e a banca de caixotes.
- **Depende de:** a fila emendada (o desenho da longarina); a troca no lugar das geladeiras do fundo no pós-passe; o vidro inteiro
  espremido na face (o `VIDRO_INTEIRO`, a lição da estufa); o item 13.

**9. trilho_de_ganchos — O trilho de ganchos do açougue** (bloco)
- **Onde:** a parede do fundo do AÇOUGUE, atrás do balcão refrigerado; a parede do canto do açougue no mercado.
- **O que é:** na parede, no bloco de cima do piso: a barra de inox de 16 × 1 × 1 px a 24 px do chão, presa em duas mãos-francesas, com
  3 a 5 ganchos em S (2 × 4 px, aço escuro enferrujado) pendurados, vazios. Sem colisão. Sem carne, sem osso, sem mancha.
- **Variações:** todos os ganchos; faltando ganchos; a barra solta de uma ponta (em diagonal, os ganchos escorregados para a ponta baixa);
  o gasto (a ferrugem escorrida na parede); os ganchos caídos no chão embaixo.
- **Raridade:** ocasional: 70% dos açougues, 50% dos cantos de açougue do mercado; nada fora deles.
- **Por quê:** é o sinal do açougue que se lê de longe, na parede; vazio, dá o tom do lugar sem nenhum bicho.
- **É novo porque:** o inventário, 1.2 e 1.4: os de parede são o relógio, o extintor, o espelho, o quadro e o varal emprestado; nenhum
  gancho.
- **Depende de:** o de parede (existe; o balcão refrigerado tem 13 px e não passa do bloco); o item 13.

**10. forno_de_padaria — O forno de lastro da padaria** (bloco)
- **Onde:** o fundo da PADARIA; o canto da padaria no salão do mercado de 120+ células.
- **O que é:** o forno de inox de 16 × 26 × 14 px (alto: a colisão de 2 blocos): três portas de 14 × 6 px empilhadas, cada uma com o
  visor escuro e o puxador cromado deitado; ao lado, o painel com 3 botões redondos sem número; frio e apagado, o vão de baixo com
  assadeiras velhas.
- **Variações:** as portas fechadas; uma aberta (a pedra do lastro vazia, uma assadeira dentro); a porta caída no chão da frente; o gasto
  (a ferrugem nas juntas, o visor trincado, a fuligem velha na boca: o queimado estático); o forno pequeno de uma porta só (16 px de alto,
  a padaria de vila).
- **Raridade:** comum na padaria (85%: o que a define); 35% dos cantos de padaria do mercado.
- **Por quê:** a padaria é o comércio de esquina mais brasileiro e não existe no jogo; o forno é o que a separa da lanchonete.
- **É novo porque:** o inventário, 1.2 e 1.3: só há o fogão de casa e o industrial; nenhum forno; a loja de rua tem 7 caras e nenhuma é
  padaria.
- **Depende de:** o item 13 (a padaria); o alto de 2 blocos (o `precisaDoDeCima`, existe); nada aceso.

**11. expositor_de_paes — O expositor de pães** (bloco)
- **Onde:** atrás do balcão da PADARIA (1 a 3), o canto da padaria do mercado, a vendinha (10%), a lanchonete (15%).
- **O que é:** a estante de madeira encostada (16 × 16 × 8 px) com três cestos de vime inclinados 30° para o freguês (14 × 3 × 6 px cada),
  vazios, o farelo seco no fundo; em cima, a chapa de acrílico encardida.
- **Variações:** os três cestos vazios; um cesto faltando; o cesto caído de boca para baixo no chão da frente; tombado (os cestos
  espalhados); o gasto (o vime desfiado, a madeira cinza).
- **Raridade:** comum na padaria (todas: o que a define); ocasional fora (10 a 15%).
- **Por quê:** o cesto vazio do pão francês é imagem que todo jogador brasileiro reconhece; é o que faz a padaria vazia ser padaria.
- **É novo porque:** o inventário, 1.2: nenhuma prateleira de pão; o vime só existe no cesto de roupa.
- **Depende de:** o item 13; a textura do vime (existe) com o farelo.

**12. carrinho_de_assadeiras — O carrinho de assadeiras** (bloco)
- **Onde:** o fundo da PADARIA (1 a 3), o canto da padaria do mercado, a cozinha do restaurante (15%); o refeitório, se a equipe da
  indústria quiser.
- **O que é:** a estante de alumínio de rodinhas (14 × 26 × 14 px, alta): quatro montantes, 9 trilhos de cada lado a cada 2,5 px, 4 a 6
  assadeiras escuras (14 × 0,5 × 12 px, o alumínio queimado de forno) enfiadas, uma meio para fora; as quatro rodinhas de borracha.
- **Variações:** cheio; metade (os trilhos de cima vazios); vazio (só os trilhos); tombado de lado com as assadeiras escorregadas em leque
  no chão; o gasto (o alumínio manchado, uma roda faltando, inclinado).
- **Raridade:** ocasional: 60% das padarias, 25% dos cantos de padaria, 15% das cozinhas de restaurante.
- **Por quê:** dá altura e fundo à padaria (o forno e o carrinho contra a parede) e serve às cozinhas grandes.
- **É novo porque:** o inventário, 1.2: os carrinhos são o de compras, o de ferramentas e o de emergência; nenhum de cozinha.
- **Depende de:** o item 13; o alto de 2 blocos.

### As lojas

**13. caras_novas_da_loja — As caras novas da loja e os cantos do mercado** (capacidade)
- **Onde:** a LOJA de rua (vila e metrópole) e o salão do MERCADO grande.
- **O que é:** três caras novas no sorteio da LOJA. A PADARIA: o balcão com a estufa ou a máquina de café (o item 21) e as banquetas, o
  expositor de pães, o forno, o carrinho de assadeiras, a bancada de inox, o balcão refrigerado dos frios, a geladeira de bebidas. O AÇOUGUE:
  o balcão refrigerado em fila a 2 da porta, o trilho de ganchos no fundo, a bancada de inox, o freezer, o balcão com a caixa. O MATERIAL
  DE CONSTRUÇÃO: as prateleiras de parede, os sacos de cimento e as latas de tinta em fileiras, os carrinhos de mão, os engradados, as
  caixas, o balcão com a caixa. A divisão nova: vendinha 20, roupa 16, bar 16, restaurante 12, lanchonete 12, lavanderia 6, cabeleireiro
  6, padaria 6, açougue 3, material de construção 3 (hoje, no `Interiores.caraDaLoja`: 26, 17, 17, 13, 13, 7, 7). E no MERCADO: o canto do
  açougue no fundo do salão (o balcão refrigerado no lugar de 3 a 6 geladeiras, 35%) e, nos salões de 120+, o canto da padaria (o forno, o
  expositor, o carrinho, 25%).
- **Variações:** a padaria de esquina (com a máquina de café e as banquetas); a padaria pequena de vila (o forno de uma porta, o
  expositor, o balcão); o açougue de rua; o canto do açougue no mercado; o canto da padaria no mercado; o material de construção.
- **Raridade:** ocasional: 12% das lojas de rua (6, 3 e 3%); os cantos em 25 a 35% dos salões.
- **Por quê:** a rua tem hoje 7 caras de loja; as três novas são comércio comum de qualquer cidade brasileira, e cada uma dá lugar aos
  blocos novos desta lista (nenhum fica sem onde aparecer).
- **É novo porque:** o inventário, 6.5: "a loja de rua 7" caras; 1.3: não há padaria, açougue nem material de construção, e o mercado não
  tem seções.
- **Depende de:** três `Ambiente` novos no fim do enum (PADARIA, ACOUGUE, MATERIAL_DE_CONSTRUCAO) com as receitas; o sorteio da cara muda
  nas lojas que viram as novas (a digital das receitas muda só nelas, de propósito: o dono aprova pelas fotos); os itens 8 a 12, 14 a 16 e
  19 a 21.

**14. sacos_de_cimento — Os sacos de cimento empedrados** (bloco)
- **Onde:** o MATERIAL DE CONSTRUÇÃO, a garagem da casa (o item 40), o quintal (a obra parada), o ESQUELETO (a obra parada por dentro), o
  galpão (5%).
- **O que é:** a pilha de 8 sacos de papel kraft em 4 camadas cruzadas (cada saco 12 × 3 × 6 px, o pardo-acinzentado sem letra nem marca,
  as pontas dobradas), 12 px de alto. O cimento empedrou dentro: no gasto, a forma torta e rachada, o papel rasgado mostrando o bloco cinza.
- **Variações:** a pilha de 4 camadas; a pilha baixa de 2; o saco rasgado com o cimento empedrado à mostra; tombada (os sacos escorregados
  em leque); em cima do pallet emprestado das Ruínas (o material de construção).
- **Raridade:** ocasional: 70% das lojas de material de construção, 30% dos andares do ESQUELETO, 15% das garagens, 3% dos quintais (a
  obra parada: os sacos, o carrinho de mão e as latas juntos).
- **Por quê:** a obra que nunca terminou é a cena mais brasileira do quintal; e o ESQUELETO, que é a obra abandonada, ganha a própria obra
  parada por dentro.
- **É novo porque:** o inventário, 6.2: o ESQUELETO não tem móvel (só o gaveteiro largado); não existe saco de cimento (o pallet tem os
  sacos de ráfia, outro objeto).
- **Depende de:** o item 13; a receita nova do ESQUELETO (OBRA_PARADA: os sacos, o carrinho de mão, as latas e o entulho de hoje; a linha
  do `Ambiente.POR_NOME` passa de NENHUM para ela); o item 36 para o quintal.

**15. latas_de_tinta — As latas de tinta** (bloco)
- **Onde:** o material de construção, a garagem, a obra parada (o quintal e o ESQUELETO), a área de serviço (5%), o galpão (10%).
- **O que é:** duas ou três latas de 18 litros (6 × 7 × 6 px cada, o cilindro de caixas cruzadas, a lata branca com a alça de arame), sem
  letra; o escorrido seco de uma cor pelo lado (o azul, o verde, o amarelo, o vermelho, o branco ou o cinza); a aberta mostra a crosta seca
  e o pincel duro espetado.
- **Variações:** a pilha de 2 fechadas; três lado a lado de cores diferentes; a aberta com a crosta e o pincel; tombada com a mancha de
  tinta seca no chão (a crosta chata: nada líquido); a lata vazia amassada.
- **Raridade:** ocasional: 80% das lojas de material, 30% das garagens, 60% das obras paradas, 15% dos andares do ESQUELETO.
- **Por quê:** a cor viva do escorrido no cinza do mundo; o pincel duro na crosta conta a obra interrompida.
- **É novo porque:** o inventário, 1.2 e 2.2: o tambor (200 litros) e os galões (do acampamento) são outros objetos; nenhuma lata de tinta.
- **Depende de:** os itens 13, 14 e 40; a textura da lata com o escorrido.

**16. carrinho_de_mao — O carrinho de mão** (bloco)
- **Onde:** o material de construção, a obra parada (o quintal e o ESQUELETO), a garagem, o galpão, a oficina do posto (5%).
- **O que é:** a caçamba de aço cinza afunilada (12 × 6 × 14 px), a roda da frente (a arte comum do pneu, 5 px de diâmetro), as duas alças
  de madeira e os dois pés de trás; a ferrugem nas bordas.
- **Variações:** de pé, vazio; com o entulho dentro (a arte do entulho solto); com um saco de cimento empedrado; encostado de pé na parede
  (a roda no chão, as alças para cima); tombado de lado; sem a roda (o bico no chão).
- **Raridade:** ocasional: 40% das lojas de material, 70% das obras paradas, 25% dos andares do ESQUELETO, 15% das garagens.
- **Por quê:** diz "obra" de qualquer distância; serve ao quintal, à garagem e à obra abandonada.
- **É novo porque:** o inventário, 1.2 e 4.1: os carrinhos são o de compras, o de ferramentas, o de emergência, a paleteira e a carreta de
  bagagem; nenhum de obra.
- **Depende de:** a arte comum do pneu (o plano da variação, §9.7: um desenho por objeto real); os itens 13, 14 e 40.

**17. manequim_desmontado — O manequim desmontado no chão** (objeto pequeno)
- **Onde:** a loja de roupa (o chão e a vitrine), o corredor do shopping, a loja de roupa saqueada.
- **O que é:** as peças do manequim de hoje espalhadas no chão, com a mesma arte e sem rosto: o tronco com a blusa (7 × 7 × 3 px)
  deitado, a cabeça lisa rolada a um canto (4 × 5 × 4), um braço solto (1,5 × 7 × 1); ou só o pé de ferro com a haste, sem o corpo.
  Passável como a cesta.
- **Variações:** o tronco e a cabeça; o tronco, o braço e a cabeça longe; só o pé com a haste; o tronco caído na vitrine, contra o vidro;
  a blusa no vermelho de hoje, no azul ou no branco encardido (pela posição).
- **Raridade:** ocasional: 25 a 35% das lojas de roupa, 15% dos corredores do shopping, 60% das lojas de roupa saqueadas.
- **Por quê:** o manequim inteiro já está em pé e deitado; aos pedaços ele vira a imagem mais estranha da loja, o "espalhado no chão"
  aplicado ao comércio, e continua sem rosto.
- **É novo porque:** o inventário, 1.2: o manequim é IGT e alto (o tombado é ele inteiro deitado); nenhuma peça solta.
- **Depende de:** a arte do manequim (existe); a camada passável; a regra de nada com rosto.

**18. roupas_no_chao — As roupas e os cabides no chão** (objeto pequeno)
- **Onde:** a loja de roupa (o saque sobretudo), o quarto (na frente do guarda-roupa aberto), a lavanderia, a quitinete.
- **O que é:** a camada de roupas largadas (a arte das roupas da arara, em 3 montes de 5 × 1,5 × 5 px) com 3 a 6 cabides vazios por cima e
  em volta (o de plástico preto e o de arame, 6 × 0,5 × 3 px, cada um num ângulo); passável.
- **Variações:** só os cabides (a loja varrida); as roupas em monte com os cabides; uma blusa aberta no chão; o monte encostado no
  guarda-roupa aberto; o gasto (desbotado, empoeirado).
- **Raridade:** ocasional: 30 a 40% das lojas de roupa (80% das saqueadas), 15% dos quartos (50% na frente do guarda-roupa aberto), 20%
  das lavanderias.
- **Por quê:** é o rastro do saque na loja e da fuga dentro de casa, e liga o guarda-roupa aberto (o item 30) ao chão.
- **É novo porque:** o inventário, 5.5: as `ROUPAS_NO_CHAO` são uma das 47 de prioridade B e C do EVD B3 (esta, B), nunca feitas; os
  cabides não existem.
- **Depende de:** a camada passável; a arte das roupas (existe); o item 30.

### O restaurante, o bar e a lanchonete

**19. bancada_de_inox — A bancada de inox** (bloco)
- **Onde:** a cozinha do restaurante, a lanchonete (atrás do balcão), a padaria, o açougue, os cantos do mercado; o refeitório, se a equipe
  da indústria quiser.
- **O que é:** a mesa de trabalho de inox (16 × 14 × 14 px): o tampo com o espelho de trás de 2 px, os quatro pés quadrados, a prateleira
  de baixo a 3 px com 2 panelas de alumínio amassadas empilhadas e uma frigideira, vazias.
- **Variações:** com as panelas embaixo; vazia; com a tábua de corte e o escorredor em cima; a prateleira de baixo caída torta (um canto no
  chão); o gasto (o inox manchado, uma panela tombada no chão).
- **Raridade:** ocasional: 50% das cozinhas de restaurante, 30% das lanchonetes, 60% das padarias, 50% dos açougues.
- **Por quê:** a cozinha do restaurante hoje é só o fogão industrial; a bancada fecha a cozinha de verdade e serve a todos os comércios de
  comida novos.
- **É novo porque:** o inventário, 1.2 e 1.3: o restaurante tem o fogão industrial, o balcão e a geladeira; nenhuma mesa de cozinha (as
  panelas só estavam propostas como variante B do fogão).
- **Depende de:** a corrida na parede da cozinha do fundo (existe), junto do fogão; o item 13.

**20. coifa — A coifa sobre o fogão** (bloco)
- **Onde:** em cima do fogão industrial do restaurante e da chapa da lanchonete e da praça de alimentação; o refeitório, se a equipe da
  indústria quiser.
- **O que é:** na parede, no bloco de cima do piso, em cima do fogão: a coifa de inox em trapézio (16 × 10 × 9 px, a boca a 22 px do
  chão), o duto subindo até o teto, os filtros de grelha na boca, a mancha de gordura e a fuligem velha (o queimado estático; nada aceso).
- **Variações:** inteira; torta (um lado despencado, em diagonal); caída no chão ao lado do fogão; sem os filtros (os buracos escuros); o
  gasto (a gordura escorrida).
- **Raridade:** ocasional: 55% dos fogões industriais do restaurante, 40% das chapas da lanchonete, 35% da praça de alimentação; nunca sem
  o fogão embaixo.
- **Por quê:** fecha a parede da cozinha profissional, hoje vazia em cima, e dá ao fundo do restaurante a altura que falta.
- **É novo porque:** o inventário, 5.5: a coifa está no plano da decoração (`docs/design/estudos/expansao/decoracao.md`, §2, o restaurante e
  o bar), nunca feita.
- **Depende de:** o de parede (existe; o fogão industrial tem 16 px e não passa do bloco); entrar só em cima do fogão.

**21. balcao_chopeira_e_cafeteira — O balcão com a chopeira ou a máquina de café** (variante)
- **Onde:** o balcão do bar e do restaurante (a chopeira); o da padaria, da lanchonete e da praça de alimentação (a máquina de café).
- **O que é:** duas variantes novas do balcão (hoje com 4 desenhos). A chopeira: a coluna cromada de 2 × 6 × 2 px com as duas torneiras de
  alça preta (1 × 3 px) e a bandeja de grelha (6 × 0,5 × 3 px), seca. A máquina de café expresso: a caixa de inox de 8 × 6 × 5 px com os
  dois grupos embaixo, as xícaras brancas empilhadas em cima, os botões redondos sem número; apagada.
- **Variações:** a chopeira inteira; a chopeira com uma torneira arrancada; a máquina com as xícaras; a máquina sem as xícaras e com o
  porta-filtro solto; o gasto nas duas (o cromado manchado).
- **Raridade:** ocasional: a chopeira em 35% dos balcões de bar e 10% dos de restaurante; a máquina de café em 50% das padarias, 25% das
  lanchonetes, 20% das praças de alimentação.
- **Por quê:** o bar e a lanchonete têm o mesmo balcão com os mesmos tampos; a chopeira e o cafezinho dizem o que cada balcão servia.
- **É novo porque:** o inventário, 1.2: o balcão tem 4 desenhos (o de antes, a estufa, o baleiro, os papéis e o telefone); nenhuma
  chopeira nem máquina de café.
- **Depende de:** as variantes 4 e 5 do balcão (sobram dois lugares de 0 a 5); a escolha pela cara do cômodo (como hoje).

**22. cacos_de_louca — Os cacos de louça** (objeto pequeno)
- **Onde:** a cozinha, a quitinete, o restaurante (o salão e a cozinha), a lanchonete, o bar, a padaria.
- **O que é:** a camada de cacos de prato (a louça branca com o friso azul ou verde, 0,25 px, com 2 ou 3 pedaços levantados de 1 px), a
  xícara inteira deitada (2 × 2 × 2 px) ou o copo americano (o de vidro facetado de boteco, 2 × 3 × 2 px, com as estrias) caído ao lado;
  passável.
- **Variações:** o prato quebrado em leque; a xícara inteira e os cacos; o copo americano e os cacos (o bar); a pilha de 3 pratos inteiros
  escorregada; dois arranjos pela posição.
- **Raridade:** ocasional: 20% das cozinhas, 15% das quitinetes, 25% dos restaurantes, 15% das lanchonetes, 25% dos bares.
- **Por quê:** é o caco que se reconhece como de casa (a louça de friso) e de boteco (o copo americano), diferente do vidro da janela e da
  garrafa.
- **É novo porque:** o inventário, 1.2: existem os cacos de garrafa (`garrafas_quebradas`) e os de janela (`cacos_de_vidro`); nenhum de
  louça nem copo.
- **Depende de:** a camada passável; a textura da louça (existe) com o friso; o pós-passe.

**23. mesas_na_calcada — As mesas do bar na calçada e o guarda-sol** (cena)
- **Onde:** a calçada na frente do bar, da lanchonete e da padaria de rua (nunca no shopping).
- **O que é:** o boteco que se espalha para fora: 1 a 3 mesas de bar (as amarelas de hoje) com 2 a 4 cadeiras de plástico na calçada, em
  fila ao longo da fachada, a faixa do meio-fio livre; 40% tombadas, uma cadeira longe. E o bloco novo `guarda_sol`: o mastro cromado de
  1 px numa base de plástico, a lona de 4 gomos (duas caixas cruzadas de 28 × 1 × 28 px vistas de cima, a 30 px do chão: alto, a colisão
  só do mastro), desbotada em vermelho, amarelo, azul ou branco, sem marca; fechado (enrolado no mastro), aberto ou caído (deitado na
  calçada).
- **Variações:** uma mesa e duas cadeiras; três mesas, uma tombada; com o guarda-sol aberto; com o guarda-sol caído atravessado; só as
  cadeiras empilhadas encostadas na fachada.
- **Raridade:** ocasional: 25% dos bares e das lanchonetes de rua, 15% das padarias; o guarda-sol em 35% delas; no máximo uma por prédio, e
  nunca todas as de um quarteirão.
- **Por quê:** o boteco na calçada é a cara da rua brasileira; hoje a calçada só tem lixo e o bar só vive para dentro.
- **É novo porque:** o inventário, 5.2 e 1.6: na calçada a decoração só põe o lixo (o `LixoNasRuas`); nenhum móvel de bar fora da loja;
  não existe guarda-sol.
- **Depende de:** a colocação na calçada da frente da loja (o modo do `LixoNasRuas`: o topo da calçada pela conta, nunca a pista nem a
  frente da porta; o lixo da frente do bar cai pela metade para não amontoar); o `guarda_sol` novo; as mesas e as cadeiras de hoje.

### O escritório

**24. persiana — A persiana do escritório** (bloco)
- **Onde:** as janelas do escritório, da diretoria, da agência e dos caixas; a sala de controle e o consultório, se as equipes deles
  quiserem.
- **O que é:** na janela, como a cortina: o trilho de cima (16 × 1,5 × 1,5 px), as lâminas de alumínio de 16 × 0,5 × 1,5 px a cada 1,5 px
  (o bege, o branco encardido ou o cinza), as duas cordinhas; sem colisão.
- **Variações:** baixada inteira; a meia altura (o bolo de lâminas em cima); torta (uma cordinha partida, as lâminas penduradas em
  diagonal); caída (o trilho solto de uma ponta, o pé amassado no chão); o gasto (lâminas tortas e faltando).
- **Raridade:** comum no escritório: troca 45% das cortinas desses ambientes; a torta e a caída em 30% das persianas (mais no prédio
  destruído).
- **Por quê:** a janela de escritório é de persiana, não de cortina de pano; a persiana torta pendurada é a imagem clássica do escritório
  abandonado.
- **É novo porque:** o inventário, 1.2 (a 4ª leva): a `cortina_rasgada` é a única coisa de janela, e o escritório usa ela.
- **Depende de:** a colocação da cortina (na janela, pede o bloco de cima); a troca no lugar do pós-passe.

**25. forro_caido — As placas de forro caídas** (objeto pequeno)
- **Onde:** o escritório, a diretoria, a agência, os caixas, o corredor do shopping, o salão do mercado (10%).
- **O que é:** uma a três placas do forro rebaixado no chão (10 × 0,5 × 10 px cada, a fibra mineral branca-bege com os furinhos, a borda
  lascada, a mancha amarelada de infiltração velha), às vezes o perfil de alumínio em T torto (16 × 1 × 1 px) atravessado; passável.
- **Variações:** uma placa inteira; duas sobrepostas; os pedaços com o pó branco; a placa com o perfil torto por cima; o gasto (a mancha
  escura).
- **Raridade:** ocasional: 25 a 40% das salas do prédio de escritório destruído, 10% do inteiro; 20% das agências; 15% dos corredores do
  shopping.
- **Por quê:** o teto que cede é o primeiro sinal do prédio comercial abandonado; põe no chão o que o teto não mostra hoje.
- **É novo porque:** o inventário, 5.5: "o painel de forro caído" está no plano da decoração (`expansao/decoracao.md`, §2, o escritório),
  nunca feito.
- **Depende de:** a camada passável; mais tarde, a placa pendurada no teto pede o TETO para outro bloco além da luminária (o inventário,
  5.2: hoje não sabe).

**26. computador_no_chao — O computador no chão, esvaziado** (objeto pequeno)
- **Onde:** o escritório, a diretoria, a agência, os caixas, a sala saqueada, a loja de eletrônicos, o quarto (4%).
- **O que é:** o gabinete bege (4 × 9 × 9 px, o plástico bege com as baias escuras, sem marca) deitado, com a tampa do lado aberta e o
  miolo vazio; o monitor de bruços (8 × 6 × 3 px, plástico preto) com o fio; o teclado (8 × 0,5 × 3 px) solto; ou o estabilizador preto
  (3 × 2 × 4 px). Passável como a cesta.
- **Variações:** o gabinete de pé, aberto e esvaziado, ao lado da mesa; o gabinete deitado e o monitor de bruços; o monitor de tela
  estourada para cima; só o teclado e o estabilizador; dois arranjos pela posição.
- **Raridade:** ocasional: 20 a 35% das salas de escritório, 60% da sala saqueada, 20% das agências e dos caixas, 30% das lojas de
  eletrônicos.
- **Por quê:** o escritório revirado hoje é só papel; o computador arrancado e esvaziado conta o saque do que valia, e combina com a lore
  (a energia é a moeda: o que tinha fio e placa foi levado) sem acrescentar nada a ela (proposta do agente).
- **É novo porque:** o inventário, 1.2: o computador só existe desenhado na mesa (o monitor, o notebook: a variante); nenhum gabinete nem
  monitor no chão.
- **Depende de:** o objeto passável solto; o pós-passe (a sala saqueada usa em 60%).

**27. caixas_de_arquivo — O arquivo morto** (bloco)
- **Onde:** o escritório (os cantos), a diretoria, a agência, os caixas, a garagem (10%); a delegacia e a secretaria da escola, se as
  equipes delas quiserem.
- **O que é:** a pilha de 6 caixas-arquivo encostada (cada uma 8 × 4 × 6 px; 3 de alto e 2 de largo, 12 px), de polionda azul ou amarela
  ou de papelão pardo, a etiqueta em branco (o retângulo claro, sem letra), a alça vazada.
- **Variações:** a pilha arrumada azul; a amarela; a desabada (2 caixas no chão, uma aberta com as pastas e as folhas saindo); a de
  papelão pardo mofado; o gasto (desbotada, a de baixo esmagada).
- **Raridade:** ocasional: 25 a 35% das salas de escritório, 15% das diretorias, 25% das agências e dos caixas.
- **Por quê:** o arquivo morto é a parede de todo escritório brasileiro; a pilha desabada é o revirado do escritório sem repetir o arquivo
  de aço.
- **É novo porque:** o inventário, 5.5: as `CAIXAS_DE_ARQUIVO` são uma das 47 de prioridade B e C do EVD B3 (esta, B), nunca feitas.
- **Depende de:** a corrida na parede (existe); a desabada usa os papéis espalhados de hoje em volta.

**28. cofre_arrombado — O cofre arrombado** (bloco)
- **Onde:** a diretoria, a mesa do gerente da agência, o fundo da vendinha, o estoque do mercado, a padaria e o restaurante (5%), o quarto
  de casal (2%).
- **O que é:** o cofre pequeno de aço (12 × 14 × 12 px, verde-escuro ou cinza, o dial de anel serrilhado sem número, a manopla); a porta
  forçada aberta a 100°, para a célula da frente, com o furo da broca junto da fechadura e a prateleira de dentro vazia. Pesado: não tomba.
- **Variações:** a porta aberta e vazio; a porta arrancada no chão ao lado; virado de costas (arrastado, a porta para cima); fechado e
  intacto (o raríssimo: um guardado, para o loot overhaul); o gasto (a ferrugem, o dial arrancado).
- **Raridade:** rara: 15% das diretorias, 20% das agências, 8% das vendinhas, 10% dos estoques, 5% das padarias e dos restaurantes; no
  máximo um por prédio; o fechado é 1 em 10 cofres.
- **Por quê:** é o primeiro alvo do saque, e o aberto e vazio conta a história; o fechado raro vira a recompensa do explorador quando o
  loot vier.
- **É novo porque:** o inventário, 5.5: "o cofre do escritório (raro)" está no plano da decoração (`expansao/decoracao.md`, §2), nunca
  feito; a `porta_do_cofre` e as `gavetas_do_cofre` das Ruínas são a caixa-forte do banco, outro objeto.
- **Depende de:** o guardado para o fechado (o `BlocoGuardado`, existe); a regra de um por prédio; a porta aberta só com a frente livre (o
  desenho passa do bloco, a colisão não).

### A casa por dentro

**29. armario_aereo — O armário aéreo da cozinha** (bloco)
- **Onde:** a parede da cozinha, em cima da pia e do fogão; a quitinete; a área de serviço (a aprovada); a lanchonete (15%).
- **O que é:** na parede, no bloco de cima do piso: o armário de 16 × 12 × 7 px, de 4 a 16 px desse bloco (1,25 a 2 m do chão), duas
  portas de fórmica bege ou de madeira clara com os puxadores cromados; aberto, a prateleira do meio com 2 ou 3 xícaras e pratos (a
  louça). E o caído: no chão da frente, de frente, as portas abertas, os cacos de louça em volta.
- **Variações:** fechado; uma porta pendurada por uma dobradiça (em diagonal); sem as portas (a prateleira com a louça que ficou);
  despencado (solto de um lado, inclinado 15°); caído no chão com os cacos; o gasto (a fórmica descascando, a madeira inchada).
- **Raridade:** comum na cozinha: 45 a 60% das cozinhas (1 a 3 módulos lado a lado), 40% das quitinetes; o caído em 5% (mais no prédio
  destruído).
- **Por quê:** a parede da cozinha brasileira tem o aéreo; hoje ela é vazia em cima (só o relógio e o quadro), e a porta pendurada é o
  revirado de casa.
- **É novo porque:** o inventário, 1.2 e 6.4: o armário de cozinha (o paneleiro de chão) só existe como guardado; nada na parede da
  cozinha.
- **Depende de:** o de parede como o relógio (o `livreEmCima` sem o "soBaixo" aceita embaixo a pia e o fogão, que passam um pouco do
  bloco: o aéreo começa a 4 px do bloco de cima, acima da torneira); o caído vai no chão da frente, como a luminária caída.

**30. estado_aberto — As portas e as gavetas abertas** (variante)
- **Onde:** a geladeira, a geladeira de bebidas, o guarda-roupa, o armário de aço, o criado-mudo, o gaveteiro e o armarinho do espelho do
  banheiro, em todos os ambientes deles.
- **O que é:** um estado novo ABERTO dos móveis de porta e de gaveta: a porta girada a 100° para a célula da frente (a geladeira mostra as
  prateleiras de vidro quebradas e a gaveta de legumes vazia; a geladeira de bebidas, as garrafas tombadas; o guarda-roupa, o varão com 2
  ou 3 cabides e uma roupa; o armário de aço, as prateleiras vazias e uma caixa de papelão; o armarinho, as prateleirinhas vazias), as
  gavetas puxadas até a metade (o criado-mudo, o gaveteiro).
- **Variações:** a geladeira de porta aberta; a de bebidas com a porta de vidro aberta; o guarda-roupa com uma porta aberta; o
  guarda-roupa com as duas e a roupa saindo; o armário de aço de porta torta; as gavetas puxadas; o armarinho do espelho aberto.
- **Raridade:** ocasional: 25 a 40% desses móveis quando postos pela receita (os que nascem vazios); 70% nas cenas de saque. Nunca no
  guardado que veio de um baú com loot: o aberto é o vazio, e o jogador aprende a ler.
- **Por quê:** é o revirado de cada móvel; a casa saqueada se lê pela porta aberta, e a regra "o aberto está vazio" é uma pista honesta
  para quem explora.
- **É novo porque:** o inventário, 1.1: os estados são inteiro, gasto e tombado; nenhum aberto (o freezer já é desenhado aberto, e o
  arquivo revirado é outro móvel, só do escritório).
- **Depende de:** o ESTADO novo no `BlocoMovel` e no `BlocoGuardado` de porta (os modelos no `lab/gera_decoracao.py`); o Guardados saber a
  origem (o que veio com loot fica fechado); a porta aberta só com a frente livre (o desenho passa do bloco, a colisão não).

**31. estado_quebrado — Os móveis quebrados** (variante)
- **Onde:** a casa (a sala, a cozinha, o quarto, o banheiro), o restaurante, o bar, a loja de eletrônicos.
- **O que é:** um estado novo QUEBRADO, diferente do gasto e do tombado: a mesa de jantar, a de restaurante e a de bar com a perna partida
  (o tampo inclinado com um canto no chão, a perna solta ao lado); a cadeira de madeira desmontada (o encosto solto, 3 pés); o sofá
  afundado (o assento caído, uma mola à mostra); a TV de tubo de tela estourada (o furo de borda em estrela e o escuro do tubo: não é o
  gasto, que só trinca a tela); a privada sem a tampa da caixa (a tampa no chão ao lado); o box sem o vidro (o caixilho e os cacos de
  janela embaixo); o balcão de vidro dos eletrônicos com o vidro de cima estourado; a cama de casal e a de solteiro de estrado partido (o
  colchão afundado em V no meio).
- **Variações:** as três mesas mancas; a cadeira desmontada; o sofá afundado; a TV estourada; a privada sem a tampa; o box sem o vidro; o
  balcão de vidro estourado; a cama de estrado partido.
- **Raridade:** ocasional: 5 a 15% de cada um desses móveis (o prédio destruído mais, o inteiro 3%); nunca mais de 1 em 5 móveis de um
  cômodo.
- **Por quê:** hoje o móvel envelhece (o gasto) ou cai (o tombado), mas nunca quebra; o quebrado é o terceiro jeito de o tempo agir e dá
  ao mesmo cômodo uma leitura nova.
- **É novo porque:** o inventário, 1.1: os estados de todo móvel são inteiro, gasto e tombado; as mesas só tombam de frente; nada partido.
  O espelho trincado ficou de fora: o gasto do espelho já é trincado (`espelho()` no `lab/gera_texturas_decoracao.py`).
- **Depende de:** o ESTADO novo nesses 11 móveis (a cama, de dois blocos, nas duas metades); os cacos de janela de hoje (o box); a taxa
  pelo estado do prédio, como o tombado.

**32. gaveta_no_chao — A gaveta arrancada no chão** (objeto pequeno)
- **Onde:** o quarto e a sala (na frente do gaveteiro e do criado-mudo), a cozinha, o escritório (na frente do arquivo), a vendinha e o
  mercado saqueados (a gaveta da caixa).
- **O que é:** a gaveta solta (12 × 3 × 10 px: a madeira média do gaveteiro, o aço bege do arquivo ou a bandeja de moedas da registradora)
  de boca para baixo ou de lado, com o que tinha derramado: a roupa dobrada, as folhas, os talheres (pontinhos cinza, nenhuma faca);
  passável.
- **Variações:** de boca para baixo; de lado com a roupa saindo; duas empilhadas tortas; a de aço do arquivo com as pastas; a da
  registradora, vazia.
- **Raridade:** ocasional: 15 a 25% dos quartos, 10% das salas e das cozinhas, 15% dos escritórios, 30% das vendinhas e dos mercados
  saqueados, 60% das salas saqueadas.
- **Por quê:** é o revirado da casa, que hoje não tem nenhum; a gaveta no chão é a busca apressada de alguém.
- **É novo porque:** o inventário, 1.2 e 1.4: o `arquivo_revirado` (as gavetas puxadas, ainda no móvel) é a única gaveta à vista, só no
  escritório; nenhuma solta.
- **Depende de:** a camada passável; o item 30 (a gaveta sai na frente do móvel aberto); as artes de hoje (a madeira, o aço bege, as
  folhas).

**33. quarto_de_crianca — O quarto de criança, sem o berço** (cena)
- **Onde:** o menor quarto das casas, dos sobrados e dos apartamentos com 2 quartos ou mais.
- **O que é:** uma cara nova do quarto (como a diretoria é do escritório): a cama de solteiro com a colcha infantil (a variante nova: as
  formas de cor desbotadas, estrelas, quadrados e listras; nenhum bicho, nenhum personagem), o baú de brinquedos (o item 34), os
  brinquedos e o tapete de EVA (o item 35), a mesinha infantil (o bloco novo simples: a mesa de plástico de 10 × 7 × 10 px com duas
  cadeirinhas de 5 × 4 × 5, uma tombada, nas cores primárias desbotadas), a estante de livros de hoje, a cortina e o quadro. Sem berço (a
  pergunta 14 do plano da variação, o padrão fora).
- **Variações:** o quarto arrumado (a cama feita, os brinquedos no baú); o revirado (o baú tombado, os brinquedos espalhados); o de dois
  (duas camas de solteiro); o meio esvaziado (a cama sem colchão, o baú aberto e vazio, as caixas de papelão); com a mesinha ou sem ela.
- **Raridade:** ocasional: 25% das casas e dos apartamentos com 2 quartos ou mais; 10% deles com duas camas.
- **Por quê:** a casa hoje só tem quartos de adulto; o quarto de criança vazio é o detalhe que mais pesa numa cidade sem ninguém, sem
  precisar de berço nem de rosto.
- **É novo porque:** o inventário, 1.3 e 6.4: o quarto tem 11 móveis, todos de adulto; os brinquedos e o berço só foram propostos (o EVD
  B3; a pergunta 14).
- **Depende de:** a cara nova no `Interiores.ambientes` (QUARTO_DE_CRIANCA, com o sal das caras: o menor quarto); a colcha como variante
  da cama de solteiro (o de dois blocos com variante não existe hoje: os 4 móveis com variante são de um bloco); os itens 34 e 35; a
  mesinha infantil.

**34. bau_de_brinquedos — O baú de brinquedos** (bloco)
- **Onde:** o quarto de criança; a sala (5%); a escola infantil, se a equipe dela quiser; o guardado do quarto de criança.
- **O que é:** o baú de madeira pintada (14 × 9 × 10 px; azul, rosa, amarelo ou verde desbotados, a tinta descascando no gasto), a tampa
  aberta a 100° encostada na parede, a bola e os blocos aparecendo por dentro; ou fechado.
- **Variações:** a tampa aberta com os brinquedos; fechado (o guardado); aberto e vazio; tombado de frente, os brinquedos espalhados; as 4
  cores pela posição.
- **Raridade:** ocasional: 60% dos quartos de criança; o baú das Ruínas no quarto de criança vira ele em 50%.
- **Por quê:** diz "criança" sem rosto nenhum; e entra no loot overhaul como mais um guardado que não é o baú do jogo.
- **É novo porque:** o inventário, 1.2 e 1.5: não existe móvel infantil; os guardados do quarto são o guarda-roupa, o gaveteiro e o
  criado-mudo.
- **Depende de:** o `BlocoGuardado` (existe); o item 33; a linha nova no Guardados (o quarto de criança).

**35. brinquedos_no_chao — Os brinquedos e o tapete de EVA** (objeto pequeno)
- **Onde:** o quarto de criança, a sala (8%), o quintal (5%: a bola); a praça e a escola, se as equipes delas quiserem.
- **O que é:** os brinquedos sem rosto: a bola (4 × 4 × 4 px, de duas caixas cruzadas, vermelha ou azul desbotada), os blocos de montar
  (três cubos de 2 px de cores), o carrinho de brinquedo (4 × 2 × 2 px, nenhum veículo de verdade), o xilofone (6 × 1 × 3 px, as teclas de
  cores). E o tapete de EVA: 4 quadrados de 8 × 0,5 × 8 px nas 4 cores, com o encaixe de quebra-cabeça na borda. Passável.
- **Variações:** a bola sozinha; os blocos espalhados; o carrinho de lado e o xilofone; o tapete de EVA inteiro; o tapete faltando uma
  peça (o piso à mostra) e a peça solta enrolada.
- **Raridade:** ocasional: 70% dos quartos de criança, 8% das salas, 5% dos quintais.
- **Por quê:** é o que mais conta a ausência na casa; tudo forma e cor, sem boneca nem bicho de pelúcia (nada com rosto).
- **É novo porque:** o inventário, 5.5: os `BRINQUEDOS_NO_CHAO` são uma das 47 de prioridade B e C do EVD B3 (esta, B: "a bola, os
  blocos, o carrinho; nada com rosto"), nunca feitos; o tapete de EVA não existe (o único tapete é o `tapete_sujo`).
- **Depende de:** a camada passável; o item 33; o item 36 para a bola no quintal.

### A casa por fora

**36. quintal_e_varanda — Pôr no quintal e na varanda** (capacidade)
- **Onde:** o lote da CASA e do SOBRADO: o quintal da frente (1 a 3 blocos), o corredor do lado, o fundo; e a varanda.
- **O que é:** a colocação nova a céu aberto, como o `Comodos.aoAr` da praça: as colunas do quintal (o CHAO do Volume no piso, o ar em
  cima, fora do corpo, dentro do muro), com o caminho do portão até a porta livre, a densidade baixa (5 a 12% das colunas, no máximo 3
  coisas por casa) e 40 a 60% dos quintais vazios. A varanda de hoje (35% das casas com quintal de 2 ou mais: os dois pilares e a laje de
  telha sobre a porta, no `Arquiteto.casa`) é só o abrigo da porta, 1 de fundo e a largura da porta: ali é o caminho, e nada entra. Para a
  varanda com cadeira, a forma nova "a varanda larga" no desenho da casa (as Ruínas, com o sorteio próprio no fim, sem mudar a sequência de
  antes): a laje corre a fachada com um pilar a cada 2 ou 3, e as células dos lados da porta recebem as coisas.
- **Variações:** a varanda larga (os lados da porta); o quintal da frente; o corredor do lado; o fundo, quando há; depois, a calçada da
  frente da casa (a cadeira na calçada, pelo modo do `LixoNasRuas`).
- **Raridade:** a capacidade é comum; cada coisa tem a sua chance, e a maioria dos quintais segue vazia (o chão morto).
- **Por quê:** o foco da equipe pede a casa por fora, e a casa brasileira vive no quintal e na varanda; hoje os dois nunca recebem nada.
- **É novo porque:** o inventário, 5.2: "Não sabe hoje: ... pôr no telhado ou no quintal"; 6.3: os quintais, as lajes e as sacadas sem
  decoração.
- **Depende de:** ler o lote no Volume (o CHAO do `Arquiteto.quintal`, o PILAR e a TELHA_LAJE da varanda); o Mobiliar pôr a céu aberto
  (como a praça e a feira); a varanda larga nas Ruínas (a digital dos desenhos muda só nas casas com ela).

**37. cadeira_de_fio — A cadeira de fio** (bloco)
- **Onde:** a varanda larga (os lados da porta), o quintal da frente (ao lado do caminho), a oficina mecânica (a cadeira do mecânico), a
  sala (5%), as mesas na calçada (10%, no lugar das de plástico); depois, a calçada da frente das casas de vila.
- **O que é:** a cadeira de área: a armação de tubo de aço curvado (1 px, branca ou verde), o assento e o encosto trançados de fio de
  plástico colorido (as cordas paralelas com as frestas, em vermelho, azul, amarelo ou verde desbotados), o assento de 12 × 12 px a 7 px,
  o encosto reclinado até 15 px.
- **Variações:** as 4 cores do fio; o gasto (fios partidos pendurados, a armação enferrujada); só a armação (todo o fio se foi); tombada
  de costas; duas lado a lado viradas para a rua.
- **Raridade:** ocasional: 55% das varandas largas (1 ou 2), 12% dos quintais, 15% das oficinas mecânicas, 5% das salas.
- **Por quê:** é a cadeira da varanda e da calçada do interior do Brasil; a armação nua, sem os fios, é uma das imagens mais fortes de
  casa abandonada.
- **É novo porque:** o inventário, 1.2: as cadeiras são a giratória, a de espera, a de plástico, a de madeira, a fixa, a de diretor, a de
  cabeleireiro e a longarina; nenhuma de área; 6.3: a varanda e o quintal sem nada.
- **Depende de:** o item 36; a textura do fio; a cor pela variante (como a giratória).

**38. rede_de_dormir — A rede de dormir** (bloco)
- **Onde:** a sala, o quarto e a quitinete (de parede a parede, nos vãos de 3 a 5); a varanda larga; o quintal da frente de 3 (do muro à
  fachada, longe do caminho); o restaurante do posto CAMINHONEIRO (10%: a rede do caminhoneiro).
- **O que é:** a rede de algodão listrado (vermelho, amarelo e azul desbotados) pendurada em barriga: 3 ou 4 caixas que descem até ~8 px
  do chão no meio, as cordas nas pontas, nos ganchos da parede; sem colisão; parada (nada que balance: as animações ficam por último). As
  células do chão debaixo dela ficam sem móvel.
- **Variações:** inteira, em barriga; rasgada (o furo com os fios); solta de uma ponta (pendurada de um gancho até o chão); caída no chão
  (o monte); o gasto (desbotada, encardida).
- **Raridade:** rara a ocasional: 3% das salas e dos quartos, 5% das quitinetes, 20% das varandas largas, 3% dos quintais de 3.
- **Por quê:** a rede é a casa e a varanda brasileira; solta de uma ponta, ela é o tempo passando sem ninguém.
- **É novo porque:** o inventário, 1.4 e 2.6: o único de parede a parede é o varal emprestado; nenhuma rede.
- **Depende de:** a colocação de parede a parede do varal (o `Mobiliar.emprestar`, no ar do bloco de cima do piso), agora num bloco da
  decoração; o item 36 para a varanda e o quintal.

**39. churrasqueira — A churrasqueira apagada** (bloco)
- **Onde:** o quintal (no canto, encostada no muro ou na parede do lado, nunca no caminho do portão), a varanda larga, a calçada do bar
  (as mesas na calçada: a de ferro), a churrascaria (10% dos restaurantes: a de alvenaria na parede do fundo do salão).
- **O que é:** duas formas. A de alvenaria: 16 px de largo, a base de tijolinho aparente, a boca com a grelha de ferro enferrujada, a
  fuligem velha acima da boca (o queimado estático) e a chaminé de tijolo subindo para o bloco de cima (alta, 2 blocos). A de ferro: a
  caixa de 12 × 6 × 8 px em quatro pés (13 px de alto), a grelha, a cinza fria dentro. Fria, apagada, nada aceso.
- **Variações:** a de alvenaria com a grelha; a de alvenaria sem a grelha, os tijolos rachados; a de ferro de pé; a de ferro tombada, o
  carvão e a cinza espalhados (a mancha escura); o gasto (a ferrugem, a fuligem escorrida).
- **Raridade:** ocasional: 8% dos quintais (a de alvenaria nos de 3), 6% das varandas largas (a de ferro), 10% das mesas na calçada, 10%
  dos restaurantes.
- **Por quê:** o churrasco é o quintal brasileiro; a churrasqueira fria com a fuligem é a casa que parou num domingo, e cabe na regra (só o
  queimado estático, como o fogão apagado).
- **É novo porque:** o inventário, 6.3: nada no quintal; nenhuma churrasqueira (os fogões que existem, o de casa e o industrial, estão
  apagados).
- **Depende de:** o item 36; a textura do tijolinho; a regra sem fogo nem lava (só a fuligem); a churrascaria pede uma variação da receita
  do restaurante (a parede do fundo).

**40. garagem_da_casa — A garagem da casa** (estrutura)
- **Onde:** as casas e os sobrados de vila e de metrópole com o corpo de 10 ou mais de largo.
- **O que é:** a garagem embutida: um cômodo de 3 × 5 no térreo, de um lado do corpo, com a parede de dentro e a porta de aço de enrolar
  de hoje na fachada (no lugar da janela), e o portão largo no muro em frente; desenhada no fim do `Arquiteto.casa`, com o sorteio próprio
  (a sequência de antes não muda). Dentro, 2 a 5 coisas: o carro em 35% (do Carros, de frente para a porta, nas cores reais), as latas de
  tinta, o carrinho de mão, a prateleira de parede, o pneu solto, as caixas de papelão, os sacos de cimento, a bicicleta deitada (do
  Carros), as caixas de arquivo, a mancha de óleo (a proposta B do EVD B3).
- **Variações:** fechada, a porta de aço baixada; a porta meio aberta; a porta sumida (o vão aberto); virada depósito (sem carro, cheia de
  caixas e tralha); desabada (o teto caído com o entulho, o carro amassado debaixo).
- **Raridade:** ocasional: 20% das casas que cabem; o carro em 35% das garagens.
- **Por quê:** a garagem é parte da casa brasileira e não existe; leva o carro para dentro do lote e dá à casa o cômodo da tralha, que
  nenhum outro tem.
- **É novo porque:** o inventário, 3.1 e 6.3: a CASA tem quintal, varanda, chaminé e muro, nenhuma garagem; as garagens do jogo são a dos
  bombeiros e a das bases.
- **Depende de:** o desenho da casa nas Ruínas (a parede, a porta de aço, o portão largo; a digital dos desenhos muda só nas casas com
  garagem, de propósito); a cara nova GARAGEM no `Ambiente` (sem a linha, a conta de hoje faria dela um quarto); o Carros pôr o carro e a
  bicicleta na garagem (como a vaga); os itens 14 a 16.

## As contas

- **40 itens:** 19 blocos, 9 objetos pequenos, 6 variantes, 3 cenas, 2 capacidades, 1 estrutura.
- **Os blocos novos ao todo:** 31 (os 28 dos blocos e dos objetos pequenos, mais 3 que moram dentro de outros itens: as notas no chão, no
  6; o guarda-sol, no 23; a mesinha infantil, no 33).
- **Os desenhos novos de móveis de hoje:** 33 (a gôndola 5, a prateleira de parede 2, o carrinho solto 3, os dois de caixa 2, o balcão 2,
  o aberto 7, o quebrado 11, a colcha infantil 1).
- **Vieram de antes, com a origem** (o inventário, 5.5): 8. Do EVD B3, prioridade B: o balcão refrigerado (8), as roupas no chão (18), as
  caixas de arquivo (27), os brinquedos no chão (35). Do plano da decoração (`expansao/decoracao.md`, §2): a coifa (20), o forro caído
  (25), o cofre (28). Do EVD B5: o saque do mercado (7). Os outros 32 não estão em lista nenhuma.
- **Os ambientes novos:** 6 (PADARIA, ACOUGUE, MATERIAL_DE_CONSTRUCAO, QUARTO_DE_CRIANCA, GARAGEM, OBRA_PARADA).
- **As capacidades novas:** pôr no quintal e na varanda larga (36); pôr na calçada da frente da loja (23 e o rastro do 7); os estados
  ABERTO e QUEBRADO (30 e 31); o de dois blocos com variante (a colcha, 33). O TETO para outro bloco (o forro pendurado, 25) fica para
  depois.
- **As texturas novas** (umas 20): a lata de conserva, o pacote, a caixinha, a longa vida, a chapa furada, o kraft, a lata de tinta com o
  escorrido, o fio da cadeira, a rede listrada, o tijolinho, a fibra do forro, a polionda, as notas, a colcha infantil, o EVA, a assadeira,
  a louça com o friso, o copo americano, o vime com o farelo, o carvão e a cinza.
- **Os números** (as chances, as densidades, a divisão das caras) são proposta do agente, para o dono revisar.

## Para o juiz e para o dono

1. **A trava de coerência (doc contra código):** o [[14-a-decoracao]], em "O ambiente de cada cômodo", diz a cara da LOJA "a vendinha 30%,
   a roupa 20%, o bar 20%, o restaurante 15%, a lanchonete 15%"; o código (`Interiores.caraDaLoja`) e o parágrafo da 4ª leva do mesmo doc
   dizem 26, 17, 17, 13, 13, 7 e 7. Esta lista parte do código. Nada foi corrigido no doc: o dono decide.
2. **A lore:** as notas no chão (6) e o computador esvaziado (26) se ancoram em "a energia elétrica é a moeda". Se o dono achar que isso
   diz mais do que a lore, os dois ficam sem a frase e continuam valendo como saque.
3. **A varanda de hoje não leva nada:** é só o abrigo da porta (1 de fundo, a largura da porta). A cadeira, a rede e a churrasqueira de
   varanda dependem da varanda larga nas Ruínas (36); sem ela, vão para o quintal da frente.
4. **A gôndola tem 6 lugares de variante** (0 a 5): os itens 1 e 4 usam todos. O balcão tem 2 livres, e o 21 usa os dois.
5. **O sem fogo:** a churrasqueira, o forno e a coifa só têm a fuligem (o queimado estático), como o fogão apagado de hoje.
6. **A raridade da cena** (o mercado saqueado, 3%) é estimativa; quem decide é a medida da autoauditoria (o teto de 0,5 por caminhada).
7. **As áreas de outras equipes** (a farmácia, o refeitório, a delegacia, a escola) só aparecem como "se a equipe dela quiser".

## A reserva (fora da lista: não conta, só se faltar ideia)

Pensadas e cortadas para caber nas 40, cada uma com um porquê de ter ficado atrás: o cepo do açougue (sem o cutelo, lê menos que o
trilho); a mesinha do café do escritório (a garrafa térmica e os copinhos); o cadeirão de bebê do restaurante; o varal de chão sanfonado
(o varal emprestado já cobre a roupa estendida); a estante de vasinhos de barro com as plantas mortas (a varanda e a floricultura); a luz
de emergência e a placa de saída só com o pictograma (outras equipes devem propor); a betoneira da obra parada; a TV variada (a pequena,
a antena de vareta, o videocassete); o aparelho de som três em um e o radinho sem as pilhas; a máquina de costura de pedal (rara); o
piano de armário (raríssimo, de dois blocos); o bidê seco; o balde, a vassoura e o rodo encostados; a tábua de passar com o ferro; a
gaiola de botijões da vendinha; o ventilador de coluna e o de mesa (EVD B3, prioridade B); a máquina de salgadinho de vidro estourado; o
relógio de ponto com o porta-cartões; a casinha de cachorro vazia (encosta na regra sem bicho: perguntar ao dono antes).

Vizinhos: [[inventario]] · [[../../01-capitulo-1-ambientacao]] · [[14-a-decoracao]] · o estudo da parte 2,
`docs/design/estudos/variacao/estudo-vidro-e-decoracao.md`   Origem: [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] ·
[[sem-fogo-nem-lava]] · [[lore-intocavel]]
