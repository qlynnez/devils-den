# As ideias da equipe do aeroporto (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 ideias novas da equipe do aeroporto para a decoração parte 3 (o pedido do dono de 17/10/2026: "os aeroportos: os tipos de bagagens, os assentos, os televisores, as esteiras e as filas"): o check-in, os cinco sistemas de esteira (a de bagagem do check-in, a de restituição, a rolante plana, a de raio-x e a de porão), a revista, a fila, o portão, os assentos, os painéis de voo sem texto, as lojas do terminal, as bagagens, o pátio, o hangar, os destroços, uma cena do pátio e a capacidade dos ambientes do aeroporto. Cada ideia tem o onde, o tipo, a descrição, as variações, a raridade, o porquê, a novidade (contra o [[inventario]]) e a dependência. Só leitura: nada foi rodado (a máquina do dono estava renderizando um vídeo). Todos os números são proposta do agente.

## Como ler

- **A escala:** 16 px = 1 bloco = 1 m (a escala dos veículos, 1:1). As siglas dos estados são as do inventário: IG, IGT, A (alto, pede o bloco de cima), D (dois blocos), P (passável), SC (sem colisão), G (guardado), VAR (a variante desenhada, no máximo 6 por bloco: `BlocoMovelComVariante.MAXIMO` = 5), CIMA, TETO, EMP.
- **"A capacidade 40"** é a ficha 40 (os ambientes do aeroporto): quase tudo do terminal depende dela, porque hoje o terminal usa a receita do shopping.
- **O que já foi proposto e nunca feito** (inventário 5.5) entra com a origem citada: o pórtico, o raio-x, a esteira de bagagem, o carrinho de bagagem e a mochila do EVD B3 (os ids reservados no plano §9.1).
- **As regras:** nada tem palavra, letra nem logo; os únicos números são os pintados do aeroporto (a exceção de 07/10/2026: o número do portão e o da esteira; o dono pode tirá-los, seção "Para o dono"). Nada aceso, nada com líquido, nada com fogo (só a fuligem estática), nenhum bicho, nenhum rosto, nenhuma arma, nenhum país (sem brasão nem bandeira). Toda textura 16 × 16 por código. Cada detalhe é uma chance por objeto (nada com cara de padrão).

## A lista (40)

| # | id | o que é | tipo | onde | raridade |
|---|---|---|---|---|---|
| 1 | balcao_de_check_in | o balcão do check-in com o monitor e a balança | bloco | a fileira do check-in no saguão | define o saguão; os detalhes em 15 a 25% |
| 2 | esteira_de_bagagem | a esteira coletora atrás do check-in, com a boca e a cortina de tiras | bloco | atrás da fileira do check-in | 80% das fileiras |
| 3 | esteira_de_restituicao | o carrossel de bagagem de verdade (reta, curva, entrada, ilha com o número) | estrutura | o fundo do saguão, no lugar do anel de chapa | define a restituição; a cena em 20% |
| 4 | esteira_rolante_plana | a passarela rolante parada | estrutura | os corredores das alas do internacional | 50% dos internacionais |
| 5 | esteira_de_raio_x | o túnel do raio-x com a mesa de roletes e as bandejas | bloco | a revista do terminal e do presídio | 85% dos terminais |
| 6 | portico_detector | o pórtico detector de metais | bloco | a revista | 1 por linha de raio-x |
| 7 | maquina_de_embalar_malas | a plastificação: o prato, o mastro, o filme verde | bloco | o saguão, perto da porta | 35 a 55% dos terminais |
| 8 | totem_de_autoatendimento | o totem do check-in, a tela apagada | bloco | o saguão | 25 a 55% dos terminais |
| 9 | organizador_de_fila | as 6 variantes do organizador e a serpentina; a cena da fila do último voo | variante | o check-in, a revista, o portão | serpentina 50 a 60%; a cena 25% |
| 10 | medidor_de_bagagem | a gaiola de medir a mala de mão | objeto pequeno | o portão | 40% dos portões |
| 11 | balcao_do_portao | o púlpito do portão e o número pintado na parede | bloco | a sala de embarque | define o portão |
| 12 | assento_de_embarque | a fileira dupla de assentos de costas | bloco | a sala de embarque, o meio do saguão | define a espera; 60% dos saguões |
| 13 | cadeira_de_massagem | a cadeira de massagem de moedas | bloco | o saguão, os corredores | 40% dos terminais |
| 14 | painel_de_palhetas | o painel de voos de palhetas, vazio, e as palhetas no chão | bloco | o alto da parede do saguão | 25 a 60% dos terminais |
| 15 | monitor_de_voo | as telas planas apagadas (parede, pendurada, pedestal) | bloco | o saguão, o portão, a restituição | 35 a 60% |
| 16 | placa_de_pictograma | a placa suspensa com os 6 pictogramas | bloco | todo o terminal | 60% dos cômodos |
| 17 | guarda_volumes | a parede de armários de moeda (o guardado do terminal) | bloco | o saguão | 50% dos terminais |
| 18 | torre_de_perfumes | a gôndola de vidro do free shop | bloco | a cara FREE SHOP (internacional) | define a cara; 25% das lojas |
| 19 | expositor_de_revistas | a estante em degraus da revistaria | bloco | a cara REVISTARIA | define a cara; 20% das lojas |
| 20 | cabine_de_imigracao | o cubículo da imigração, sem país | bloco | o internacional | define a imigração |
| 21 | carrinho_de_bagagem | o carrinho de bagagem e a fila encaixada | bloco | o saguão, a restituição | 60% dos saguões |
| 22 | mala_rigida | a mala rígida de rodinhas (de bordo e grande) | objeto pequeno | o terminal, os destroços, a carga | metade das malas novas |
| 23 | bolsa_de_viagem | a bolsa mole de lona e a sacola xadrez | objeto pequeno | o terminal, a carga, os destroços | 30% das malas novas |
| 24 | mochila | a mochila escolar e a cargueira | objeto pequeno | o terminal, a escola, o quarto, a carga | 15% das malas novas |
| 25 | volumes_especiais | a bolsa de golfe e os estojos de violão e de violino | objeto pequeno | o canto da restituição | 30% dos terminais |
| 26 | carrinho_de_bebe | o carrinho de bebê, sempre vazio | bloco | a fila, o portão, a restituição | raro: no máximo 1 por terminal |
| 27 | caixa_de_isopor | a caixa de isopor com a fita | objeto pequeno | a restituição, a carga, a feira | 40% dos terminais |
| 28 | caixa_de_papelao | a variante da caixa despachada (amarrada, com a etiqueta, embrulhada) | variante | a restituição, a fila, os destroços | 25% das caixas do terminal |
| 29 | calco_de_roda | o par de calços com a corda | objeto pequeno | a roda do nariz dos aviões parados | 40% das rodas do nariz |
| 30 | miudos_do_patio | o colete, o abafador, os bastões, as etiquetas no chão | objeto pequeno | o pátio | 30% das posições |
| 31 | gerador_de_solo | a GPU de reboque, aberta e vazia, com o cabo | veículo | o nariz dos aviões, a faixa de serviço | 25% das posições |
| 32 | rebocador_de_avioes | o rebocador baixo e a barra de reboque | veículo | o nariz dos jatos | 25% das posições com jato |
| 33 | esteira_de_porao | o caminhão da esteira do porão | veículo | a porta do porão | 35% das posições |
| 34 | carreta_de_conteiner | a carreta de roletes com o contêiner ou o pallet | veículo | as filas de bagagem | 40% das filas do internacional |
| 35 | macaco_de_aviao | o macaco tripé amarelo | bloco | o hangar | 60% dos hangares |
| 36 | plataforma_de_manutencao | a escada com o patamar e as rodinhas | bloco | o hangar | 55% dos hangares |
| 37 | motor_no_berco | o motor a jato no berço de transporte; a cena da manutenção | veículo | o hangar grande | 40% dos hangares grandes |
| 38 | carrinho_de_bordo | o carrinho de serviço de bordo | objeto pequeno | os destroços dos aviões | 1 a 3 por jato destroçado |
| 39 | cena_atendimento_parado | o avião no meio do atendimento de solo | cena | uma posição do pátio | 25% dos aeroportos |
| 40 | ambientes_do_aeroporto | o terminal com os seus cômodos, o hangar e a torre | capacidade | o terminal, o hangar, a torre | todos |

## As fichas

### O check-in e as esteiras

**1. balcao_de_check_in — O balcão do check-in (com a balança)**
- **Onde:** o SAGUAO do TERMINAL (regional e internacional): a fileira a 6 da fachada da frente, onde hoje fica a fileira de BASE (5 de cada 7 colunas); o lado do passageiro virado para a porta da frente.
- **Descrição:** o balcão de 1 bloco (16 × 16 px), IG (chumbado, não tomba). O lado do passageiro: a frente lisa de laminado cinza-claro com a faixa azul-acinzentada desbotada (sem logo) e o tampo alto a 16 px; o lado do atendente: a mesa a 12 px com o vão das pernas, o monitor fino apagado (6 × 5 px, passa do bloco até 22 px, como o da mesa de escritório) e o teclado. Entre dois balcões, a BALANÇA (o VAR 3): o bloco baixo com a plataforma de inox de 14 × 12 px a 3 px do chão, a esteirinha de borracha preta e o mostrador apagado num pé de 1 px até 14 px (o retângulo escuro, sem número). Na fileira, o ritmo de verdade: balcão, balança, balcão, balança, balcão, e o vão de 2 do pessoal. Gasto: o laminado descascado (o aglomerado à mostra), a faixa desbotada, a borracha rachada, a poeira no tampo.
- **Variações:** VAR 0, o balcão com o monitor apagado; VAR 1, sem o monitor (o furo no tampo e os cabos: o saque); VAR 2, com a impressora de etiquetas e o rolo desenrolado caindo pela frente; VAR 3, a balança; VAR 4, a balança arrancada (o fosso de 2 px e os parafusos); VAR 5, a ponta da fileira com a divisória de vidro fosco; os estados inteiro e gasto; a fileira saqueada (o VAR 1 em 40 a 70% dos balcões, o rolo da impressora no chão).
- **Raridade:** define o saguão (todo terminal tem a fileira, hoje de BASE). Os detalhes são chances: o monitor arrancado em 25% dos balcões, a impressora em 15%, a balança em 85% dos vãos de balcão a balcão (arrancada em 15% delas), a fileira saqueada em 30% dos terminais. A cor da faixa por fileira (a companhia) pediria a propriedade COR, como a mala: fica para o dono.
- **Por quê:** é a primeira coisa que o jogador vê ao entrar. Hoje a fileira de concreto se lê como um murinho; com o monitor, a balança e a esteira atrás (ficha 2), o lugar se lê como aeroporto de longe, e o monitor arrancado conta o saque.
- **Novidade:** hoje é só desenho de blocos (inventário 2.15: "os balcões do check-in ... a fileira de BASE (5 de cada 7 colunas)"). O GUICHE do EVD B3 (5.5) punha o guichê de vidro no check-in, mas o check-in não tem vidro nem fresta: é o balcão aberto com a balança. Nenhum móvel do inventário 1.2 tem a balança de bagagem.
- **Depende de:** a capacidade 40 (o SAGUAO, com o arranjo novo "a linha do check-in" a 6 da fachada da frente); o PrediosDoAeroporto deixa de pôr a BASE na fileira (a decoração não muda o prédio: lê o Volume pronto); o VAR.

**2. esteira_de_bagagem — A esteira de bagagem do check-in (a coletora, com a cortina de tiras)**
- **Onde:** o SAGUAO, atrás da fileira do check-in (a célula de trás de cada balcão e de cada balança), correndo ao longo dela; a boca no fim da fileira.
- **Descrição:** a esteira baixa de 8 px (IG; fecha o caminho): a lona de borracha preta de 8 px de largura sobre os roletes, as laterais de chapa de inox de 1 px, os pés de cantoneira; as vizinhas emendam (como a longarina) numa linha só. Três peças pelo VAR: a reta, a curva de 90 graus (a lona em leque) e a BOCA, onde a esteira desce numa rampa e some no rasgo escuro do piso (o rasgo de 10 × 8 px é só desenho: nada é cavado), com a CORTINA DE TIRAS pendurada no arco de inox de 14 px (as 7 tiras de PVC amareladas e translúcidas). Gasto: a lona rachada e descolada (os roletes à mostra), o inox opaco, a ferrugem nos parafusos.
- **Variações:** VAR 0, a reta; VAR 1, a curva; VAR 2, a boca com a cortina inteira; VAR 3, a boca com as tiras faltando (3 de 7); VAR 4, a reta sem a lona (só os roletes e a moldura); VAR 5, a reta com uma mala esquecida (o desenho da mala rígida deitada, ficha 22); os estados inteiro e gasto.
- **Raridade:** comum onde há check-in: 80% das fileiras têm a coletora (20% não); a lona arrancada em 15% dos pedaços; a mala esquecida em 4%, no máximo 2 por terminal.
- **Por quê:** é o "sistema de esteiras" do pedido: a mala sai da balança, corre atrás dos balcões e some no piso. Dá profundidade ao check-in, e a cortina de tiras é o detalhe que todo mundo que já viajou reconhece.
- **Novidade:** o id é o reservado da ESTEIRA_DE_BAGAGEM do EVD B3 (inventário 5.5: "parada, em fileira, comum no terminal"), nunca feita. Não existe esteira de bagagem como objeto (2.15: só o anel de CHAPA; 6.1: "a esteira é um anel de chapa, sem modelo"); as esteiras do alto-forno e dos silos são blocos de construção. A cortina de tiras não existe em lugar nenhum.
- **Depende de:** a ficha 1 e a capacidade 40. Se a equipe da indústria propuser a esteira de chão, as duas podem ser a mesma família de desenho (um desenho por objeto real: o juiz junta).

**3. esteira_de_restituicao — A esteira de restituição (o carrossel de bagagem)**
- **Onde:** o fundo do SAGUAO, onde hoje fica o anel de CHAPA de 9 × 5 (a 8 da fachada do pátio); uma no regional, duas ou três lado a lado no internacional.
- **Descrição:** o anel vira a esteira de verdade, em peças de 1 bloco (um bloco novo das Ruínas, no BlocosDoAeroporto, com a peça e o rumo): a RETA (as placas de aço sobrepostas, cinza-escuras, 12 px de largura, inclinadas para fora, a 7 px do chão; a saia de inox escovado por fora; o para-choque de borracha preta de 1 px na beira), a CURVA (as placas em leque, como meias-luas) e a ENTRADA (a rampa que chega do fundo, com o arco e a cortina de tiras). Dentro do anel, a ILHA: o tampo de inox inclinado de 7 × 3 a 9 px por onde as malas desciam e, na ponta, o poste com a placa do NÚMERO da esteira (de 1 a 4: os números pintados valem no aeroporto, 07/10/2026). Gasto: as placas desbotadas, a borracha rachada, a saia amassada a chute, a ferrugem nos parafusos.
- **Variações:** a reta, a curva e a entrada; a placa levantada (uma solta, torta para cima); o vão (duas placas faltando: a corrente e os roletes à mostra); a reta com a mala esquecida (3 desenhos: a rígida deitada, a bolsa mole, a caixa amarrada); as placas arrancadas jogadas no chão em volta do vão (a camada, 1 a 3 blocos); a ilha com o número inteiro, desbotado ou sem a placa; a **cena rara "a restituição esquecida"**: 3 a 8 pedaços do anel com a mala esquecida e, ao lado, o monte aberto (2 a 5 malas das famílias novas abertas, as roupas, um carrinho de bagagem tombado).
- **Raridade:** define a restituição (todo terminal já tem o anel). A placa levantada em 8% dos pedaços, o vão em 5%, a mala esquecida em 6% (no máximo 3 por esteira). A cena em 20% dos terminais, uma por terminal: com aeroporto em ~20% das metrópoles, o λ fica muito abaixo de 0,5 por caminhada de 10 km.
- **Por quê:** é o objeto que o dono nomeou ("as esteiras"). O anel de chapa parece um murinho; o carrossel com as placas em leque e a ilha é o retrato do aeroporto parado, e a mala que ninguém buscou conta a história sem uma palavra.
- **Novidade:** hoje é desenho de blocos (inventário 2.15, "o anel de CHAPA de 9 × 5"; 6.1, "sem modelo"). A ESTEIRA_DE_BAGAGEM do EVD B3 (5.5) era uma peça em fileira, sem a curva, a ilha nem a entrada (o id dela fica com a coletora, ficha 2).
- **Depende de:** o bloco novo nas Ruínas (a textura em "o aeroporto" do `lab/gera_texturas.py`) e o PrediosDoAeroporto trocando o CHAPA do anel por ele; as malas novas (fichas 22 a 27) para o desenho da mala; a cena no chão é da decoração (a capacidade 40, a RESTITUICAO, acha o anel no Volume).

**4. esteira_rolante_plana — A esteira rolante plana (a passarela parada)**
- **Onde:** o corredor comprido das alas do TERMINAL internacional, no andar de cima, entre o saguão e as salas de embarque; nunca no regional.
- **Descrição:** a passarela de 1 bloco de largura e 6 a 14 de comprimento, ao longo do lado comprido do cômodo e longe dos pilares (a cada 12): o piso de placas de alumínio ranhuradas a 2 px do chão (cinza-claro, as ranhuras de 1 px), a balaustrada de vidro dos dois lados (a placa de 1 px de 2 a 14 px, encardida), o corrimão de borracha preta de 2 × 2 px em cima dela, o rodapé de inox. As pontas: o pente de alumínio, a placa de piso e o corrimão que faz a volta para baixo. Parada para sempre (as animações ficam por último). Gasto: o vidro trincado (a textura da vidraça trincada da 2G), o corrimão rasgado e pendurado, a poeira nas ranhuras.
- **Variações:** a ponta (a entrada e a saída, pelo rumo); o meio; o meio sem o vidro de um lado (os cacos no piso da passarela); o meio com o corrimão arrancado e enrolado no piso; a ponta sem o pente (o fosso escuro de 4 px, só desenhado); o meio com a mala de bordo esquecida; os estados inteiro e gasto.
- **Raridade:** ocasional: em 50% dos terminais internacionais, 1 ou 2 por ala onde o corredor tem 20 ou mais; o vidro estilhaçado em 15% dos meios, o corrimão caído em 20% (mais no prédio destruído).
- **Por quê:** o terceiro sistema de esteira do pedido. Dá ao internacional a escala de aeroporto grande, num corredor que hoje seria só piso vazio; o corrimão caído e o vidro estilhaçado são o abandono que se lê de longe.
- **Novidade:** só existe a escada rolante (inventário 1.2, a 2ª leva: IG, D, no corredor do shopping). Nenhuma passarela plana em nenhum mod.
- **Depende de:** a capacidade 40; um arranjo novo, a linha contínua sem vão com as pontas viradas para fora (as FILEIRAS de hoje põem móveis soltos); a vidraça trincada da 2G.

**5. esteira_de_raio_x — A esteira de raio-x da revista (com as bandejas)**
- **Onde:** a REVISTA do terminal (o cômodo do térreo da ala com a escada, a passagem para o embarque), em linha com o pórtico; a REVISTA do presídio (o ambiente reservado, hoje com a receita da cela).
- **Descrição:** o de dois blocos (D, como a sinuca): o TÚNEL (o gabinete bege-acinzentado de 16 × 14 px e 20 px de altura, que pede o bloco de cima; o vão de 10 × 10 px com as cortinas de chumbo de tiras pretas nas duas bocas; o painel do operador de lado, com o monitor apagado) e a MESA DE ROLETES da saída (12 px, os roletes cinzas de 1 px a cada 2, o batente no fim). Junto, as BANDEJAS: o bloco miúdo passável da pilha de bandejas de plástico cinza (14 × 10 px, de 2 a 7 px de altura: 3 a 12 empilhadas), a bandeja jogada no chão (1 px) e a bandeja com os pertences (o cinto, as chaves, as moedas: só formas). Gasto: o bege amarelado, a cortina rasgada, o painel aberto com os cabos arrancados.
- **Variações:** o túnel inteiro; a cortina rasgada (só 2 tiras); o painel arrombado (a tampa caída de lado, os fios para fora: o saque do cobre); a mala presa no túnel, meio para fora; as bandejas: a pilha alta, a pilha caída em leque (3 a 5 no chão), a com os pertences, a virada; o túnel IG (não tomba), as bandejas IG e P.
- **Raridade:** define a revista: 1 linha no regional, 2 ou 3 no internacional, em 85% dos terminais; o painel arrombado em 40%; as bandejas em 70% das linhas (a pilha caída em 30% delas); a mala presa em 5%. No presídio, 1 em 60% das revistas.
- **Por quê:** a revista é o gargalo do aeroporto; sem ela, o terminal é um shopping. As bandejas espalhadas são o "saqueado" desse lugar, e o túnel com as cortinas é uma silhueta que ninguém confunde.
- **Novidade:** a ESTEIRA_DE_RAIO_X do EVD B3 (inventário 5.5, prioridade C; o id reservado) nunca foi feita; as bandejas não existem (6.1: "nada no portão de embarque nem na revista").
- **Depende de:** a capacidade 40 (a REVISTA, reservada no plano §9.1, a mesma para o terminal e o presídio); o D; o alto.

**6. portico_detector — O pórtico detector de metais**
- **Onde:** a REVISTA do terminal (1 ao lado de cada linha de raio-x) e a do presídio.
- **Descrição:** o arco de 1 bloco de largura e 30 px de altura (o alto): os dois painéis laterais de 2 × 12 px de seção, de plástico bege ou cinza-claro, com as fileiras de furinhos do sensor; a trave de cima de 4 px com a coluna de luzinhas apagadas; o tapete de borracha preta de 1 px entre os pés. O vão de 12 px: o jogador passa pelo meio (a colisão é só a dos painéis). Gasto: o bege amarelado, um painel rachado, o tapete descolado.
- **Variações:** inteiro; tombado (deitado, 2 blocos, a trave para um lado); sem um painel (um lado só e a trave torta, pendurada); com a fita de interdição amarrada de lado a lado (a fita do organizador); IGT.
- **Raridade:** 1 por linha de raio-x (85% dos terminais); tombado em 20% (no destruído, 40%); a fita em 15%. No presídio, 1 em 70% das revistas.
- **Por quê:** a silhueta mais reconhecível da segurança; tombado no chão, é o retrato de quando ninguém mais conferia nada.
- **Novidade:** o PORTICO_DETECTOR do EVD B3 (inventário 5.5, prioridade B; o id reservado) nunca foi feito; a revista do presídio hoje recebe a receita da cela (1.7, item 2; 6.1).
- **Depende de:** a capacidade 40 (a REVISTA); o alto com a colisão própria dos dois painéis (o vão livre: o caminho passa por ele).

**7. maquina_de_embalar_malas — A máquina de embalar malas (a plastificação)**
- **Onde:** o SAGUAO, a 3 a 6 passos da porta da frente, antes do check-in; 1 por terminal.
- **Descrição:** a base redonda de 16 × 16 px com o prato giratório de 12 px de diâmetro (a borracha preta riscada) a 3 px do chão; o mastro de alumínio de 2 × 2 px até 28 px num canto (o alto), com o carro do rolo de filme verde-claro translúcido (3 × 3 × 6 px) parado no meio; o balcãozinho do atendente colado (a caixinha cinza de 6 × 4 px e 12 px, sem preço nem letra). Gasto: o filme rasgado pendurado do rolo até o prato, o alumínio opaco, o prato rachado.
- **Variações:** inteira (o rolo cheio); o filme rasgado pendurado; o rolo sumido (o carro vazio); com uma mala embrulhada esquecida no prato (a mala rígida de pé toda no filme verde); tombada (o mastro deitado, o rolo solto ao lado); a mala e a caixa embrulhadas soltas pelo saguão (fichas 22 e 28).
- **Raridade:** ocasional: 1 em 55% dos terminais internacionais e 35% dos regionais; a mala embrulhada esquecida em 20% delas; tombada em 15%.
- **Por quê:** o objeto mais brasileiro do saguão; a mala no filme verde, esquecida, é inconfundível e não precisa de palavra.
- **Novidade:** não existe no inventário (nem a máquina nem a mala embrulhada); a mala de hoje (2.14) é só a mole.
- **Depende de:** a capacidade 40 (o SAGUAO); o alto; a ficha 22.

**8. totem_de_autoatendimento — O totem de autoatendimento do check-in**
- **Onde:** o SAGUAO, entre a porta da frente e o check-in: em fileiras de 3 a 6, de costas um para o outro, ou encostados nos pilares.
- **Descrição:** a coluna de 10 × 8 px de base e 26 px de altura (o alto), IGT: a chapa pintada de cinza-claro com a faixa de cor lisa (sem logo), a tela inclinada de 8 × 7 px apagada (o preto-azulado com o reflexo), a fenda da impressora embaixo dela, o leitor de cartão e a prateleirinha. Gasto: a tela trincada em teia, a pintura descascada, os cantos amassados.
- **Variações:** inteiro; a tela trincada; arrombado (a porta da frente aberta, o miolo vazio, os cabos); o rolo de papel desenrolado até o chão (a fita branca de 2 px saindo da fenda e enrolada no piso); tombado (de frente, a tela para baixo).
- **Raridade:** ocasional: em 55% dos terminais internacionais (3 a 6) e 25% dos regionais (2 ou 3); arrombado em 35%, o rolo no chão em 15%, tombado em 15%.
- **Por quê:** mistura as épocas, como a mesa de escritório (o monitor e o notebook), e traz um desenho limpo que contrasta com o resto velho; o rolo desenrolado é o detalhe espalhado.
- **Novidade:** não existe; o caixa eletrônico (inventário 2.7) é outro objeto: embutido na fachada do banco, de 2 de alto.
- **Depende de:** a capacidade 40 (o SAGUAO); o alto.

### As filas e o portão

**9. organizador_de_fila — O organizador de fila: as variantes e a serpentina**
- **Onde:** na frente da fileira do check-in (a serpentina de 3 a 6 voltas), na frente da revista e no portão de embarque (a fila reta de 2 fileiras); a agência de hoje não muda.
- **Descrição:** o organizador de hoje (o poste cromado com a fita azul sem letra até o próximo, IGT, só na agência) ganha o VAR, com 6 desenhos (o 0 é o de hoje, então a agência fica igual), e o arranjo novo da SERPENTINA: os postes numa grade de 2 × 3 blocos na frente do balcão, as fitas alternando a ponta aberta para formar as voltas, a mesma cor de fita na fila inteira (a companhia, sem logo). Gasto: o cromado manchado e descascado; o tombado de hoje fica.
- **Variações:** VAR 0, a fita azul (a de hoje); VAR 1, a vermelha; VAR 2, a preta; VAR 3, a fita arrebentada (a ponta pendurada até o chão, enrolada); VAR 4, sem a fita (o cassete vazio, o puxador na boca); VAR 5, só a base (o poste arrancado: o disco de ferro de 8 px); a serpentina inteira; a serpentina derrubada (40 a 70% dos postes tombados); a **cena rara "a fila do último voo"**: a serpentina do check-in com 3 a 8 malas, bolsas e mochilas das famílias novas largadas nas voltas, na ordem da fila, 1 ou 2 carrinhos de bagagem e, em 30% das cenas, o carrinho de bebê.
- **Raridade:** a serpentina em 60% dos check-ins e 50% das revistas; a fila reta em 50% dos portões; a fita arrebentada em 20% dos postes, sem a fita em 10%, só a base em 5%. A cena em 25% dos terminais, uma por terminal.
- **Por quê:** "as filas" do pedido: a serpentina é a forma da fila de aeroporto, e a fila com as malas largadas na ordem diz "pararam aqui de uma vez", sem mostrar ninguém.
- **Novidade:** o organizador só existe na agência, em duas fileiras retas (inventário 1.2, o comércio; 6.1: "nenhuma fila (o organizador só na agência)"); não tem variante (inventário 0: só 4 móveis têm VAR); não há serpentina nem fila com malas.
- **Depende de:** o VAR no organizador (BlocoMovelComVariante); o arranjo da serpentina; a capacidade 40; as fichas 21 a 27 para a cena.

**10. medidor_de_bagagem — O medidor de bagagem de mão**
- **Onde:** a sala de embarque (a ESPERA), ao lado do balcão do portão; raro no saguão, perto do check-in.
- **Descrição:** a gaiola de tubo de aço de 9 × 7 px de base e 13 px de altura (o tubo de 1 px), IGT, pintada de uma cor lisa (o azul, o vermelho, o amarelo ou o cinza: a companhia, sem logo), o fundo de chapa com o encaixe das rodinhas, a alça em cima. Gasto: a tinta lascada (o aço por baixo), um tubo torto.
- **Variações:** vazio; com a mala de bordo entalada, meio para fora; torto (o tubo de cima amassado para dentro); tombado de lado; as cores.
- **Raridade:** ocasional: em 40% dos portões, no máximo 3 por terminal; a mala entalada em 25% deles.
- **Por quê:** o objeto pequeno que só existe em aeroporto; a mala entalada é a piada triste do lugar e dá escala humana ao portão.
- **Novidade:** não existe em nenhum mod (inventário 1.2 e 2).
- **Depende de:** a capacidade 40 (a ESPERA, reservada no plano §9.1); a ficha 22.

**11. balcao_do_portao — O balcão do portão de embarque e o número do portão**
- **Onde:** a sala de embarque: ao lado da porta da ponte de embarque (a porta no vidro do fundo, no andar de cima) ou da porta para o pátio (o portão remoto, no térreo do regional); 1 por portão; o número na parede ou no pilar mais perto.
- **Descrição:** o púlpito de 1 bloco, IGT: a caixa de laminado cinza-escuro de 12 × 8 px e 18 px de altura com o tampo inclinado, o monitor embutido apagado, o leitor do cartão de embarque (a caixinha preta com a janelinha), o microfone de haste (1 px, curvo). Na parede ou no pilar mais perto, o NÚMERO DO PORTÃO pintado grande (1 ou 2 dígitos brancos ou amarelos, 7 × 9 px cada, a fonte dos números da pista; nunca a letra do píer). Gasto: o laminado descascado, o microfone torto.
- **Variações:** inteiro; sem o monitor (o furo com os cabos); com a lista de papéis no tampo (só as linhas, sem letra); tombado de frente; o número inteiro, desbotado ou meio apagado (a tinta descascada, como a da pista); o número sozinho na parede (o balcão sumido).
- **Raridade:** define o portão: o balcão em 85% dos portões (tombado em 15%), o número em 90% (desbotado em 50%).
- **Por quê:** o portão é o fim do caminho do passageiro; o número grande na parede é a placa que o jogador lê de longe e que o projeto permite.
- **Novidade:** inventário 6.1: "nada no portão de embarque"; o número pintado só existe no chão (a pista e as posições do pátio: 2.10 e 5.1).
- **Depende de:** a capacidade 40 (a ESPERA e a conta da porta da ponte no andar de cima); um bloco de número de parede (CIMA, SC, com a propriedade do dígito; a fonte 5 × 9 do PlantaDoAeroporto, maior) ou o número desenhado no próprio balcão; o dono confirmar que o número vale dentro do terminal.

### Os assentos

**12. assento_de_embarque — O assento de embarque (a fileira dupla de costas)**
- **Onde:** a sala de embarque (as fileiras viradas para o vidro do pátio, 4 a 10 blocos), o meio do SAGUAO (as ilhas de costas entre o check-in e a restituição), a espera depois da revista (rara).
- **Descrição:** o bloco é um par de assentos de costas um para o outro sobre a viga de aço de 2 × 2 px a 4 px do chão; os pés em T de 2 em 2 blocos; cada assento de 7 × 6 px a 7 px, o encosto até 15 px, os braços de alumínio de 1 px entre os vizinhos; as vizinhas emendam a viga (como a longarina). O assento de aço perfurado (cinza-prata, os furinhos de 1 px) ou estofado de vinil. IGT: a fileira tomba junta, para trás. Gasto: o vinil rasgado (a espuma amarela à mostra), a ferrugem nos furos, um braço solto.
- **Variações:** o perfurado de aço; o estofado azul; o estofado preto; com a mesinha (o assento do meio trocado pela mesinha de laminado com a lixeira embaixo); sem os assentos (só a viga e os braços: o esqueleto); de um lado só (a fileira encostada na parede ou no vidro); a fileira tombada.
- **Raridade:** comum: define a sala de embarque (90% delas, 2 a 6 fileiras) e aparece no meio de 60% dos saguões; sem os assentos em 10% dos blocos, com a mesinha em 15%, tombada em 10% das fileiras.
- **Por quê:** "os assentos" do pedido: a fileira de costas é a imagem do aeroporto. Hoje o terminal não tem assento de espera nenhum.
- **Novidade:** inventário 6.1: "nenhum assento de espera no terminal (a longarina só na recepção, na delegacia e na farmácia)"; a cadeira_em_longarina (1.2) é de plástico, de um lado só, sem a viga baixa nem os braços; a PECA_POLTRONAS (4.1) é a fileira do avião, só nos destroços.
- **Depende de:** a capacidade 40; o emendar das vizinhas (o da longarina); a BANCADA virada para o vidro do pátio.

**13. cadeira_de_massagem — A cadeira de massagem de moedas**
- **Onde:** o SAGUAO e os corredores das alas: 2 a 4 em fila, encostadas na parede ou num pilar; o corredor do shopping (raro).
- **Descrição:** a poltrona reclinada de vinil preto ou vinho de 14 × 16 px e 19 px de altura (o alto), IGT: o encosto inclinado com o volume dos rolos, os braços grossos com os túneis das mãos, o apoio das pernas com as duas calhas, o moedeiro de chapa cromada com a fenda no braço (sem letra nem número). Desligada para sempre. Gasto: o vinil descascado em placas (o tecido e a espuma por baixo), o cromado manchado.
- **Variações:** a preta; a vinho; o moedeiro arrombado (a tampinha aberta e as moedas espalhadas no assento); rasgada (o encosto aberto, os rolos de metal à mostra); tombada de costas.
- **Raridade:** ocasional: em 40% dos terminais (2 a 4 juntas) e 15% dos corredores de shopping; o moedeiro arrombado em 60% delas.
- **Por quê:** um terceiro tipo de assento, o único "luxo" velho do saguão. As moedas largadas no assento dizem, sem palavra, que o dinheiro de antes não vale nada (a lore: a energia elétrica é a moeda; a leitura é proposta do agente e não muda a lore).
- **Novidade:** não existe poltrona reclinada (inventário 1.2: a poltrona da sala, a cadeira de cabeleireiro, a de diretor).
- **Depende de:** a capacidade 40; o alto.

### Os painéis de voo e a sinalização (sem texto)

**14. painel_de_palhetas — O painel de voos de palhetas**
- **Onde:** o SAGUAO (no alto da parede de frente para o check-in, ou suspenso sobre ele: 1 por terminal) e a RESTITUICAO (o pequeno, de 2 blocos); mais no regional.
- **Descrição:** o bloco de 16 × 16 px e 3 px de fundura na parede, SC, que emenda com os vizinhos num painel de 3 a 6 blocos de largura (1 ou 2 de altura): a moldura de alumínio preto e as fileiras de palhetas (cada uma de 2 × 3 px, preta, com a linha fina da dobra), 4 fileiras por bloco. Sem letra nem número: as palhetas mostram só a face preta vazia; umas tortas mostram o branco ou o amarelo liso de trás. Embaixo, as PALHETAS CAÍDAS: a camada passável dos quadradinhos pretos e brancos no chão.
- **Variações:** inteiro (todo preto); com palhetas faltando (os buracos mostram o fundo cinza e os eixos); com palhetas tortas (o branco e o amarelo lisos, como uma letra que não se lê); a moldura vazia (só os eixos); pendurado torto (preso por uma ponta); as palhetas caídas no chão (1 a 4 blocos de camada).
- **Raridade:** ocasional: 1 por terminal em 60% dos regionais e 25% dos internacionais (os outros têm os monitores, ficha 15); as palhetas faltando em 50%, a camada no chão em 40%.
- **Por quê:** "os televisores e os painéis" do pedido, sem texto: o painel de palhetas vazio é o mais bonito de abandonar, e as palhetas no chão são o espalhado.
- **Novidade:** inventário 6.1: "nenhuma TV nem painel no terminal"; os painéis de fachada (2.2) são chapas de cor lisa por fora.
- **Depende de:** a capacidade 40; a parede no ALTO (a CIMA de hoje só põe no bloco de cima do piso: o painel pede o 2º ou o 3º bloco da parede do saguão de pé-direito duplo); o TETO para o suspenso (hoje só a luminária: inventário 5.2).

**15. monitor_de_voo — Os monitores de voo (as telas apagadas)**
- **Onde:** o SAGUAO (sobre o check-in, num pilar ou pendurados), a sala de embarque (atrás do balcão do portão), a RESTITUICAO (uma tela ao lado de cada esteira) e a REVISTA; mais no internacional.
- **Descrição:** as telas planas de 14 × 8 px e 1 px de fundura, a moldura preta fina, apagadas (o preto-azulado com o reflexo diagonal e a poeira), em três suportes: na parede (duas telas uma sobre a outra, SC), pendurado (o tubo de 1 px do teto e as duas telas de costas uma para a outra) e no pedestal (a coluna de 2 × 2 px até 28 px com a tela no alto: o totem do portão, IGT). Gasto: a moldura empoeirada, uma tela trincada em teia.
- **Variações:** as duas apagadas; uma trincada; uma faltando (o suporte com os cabos pendurados); as duas faltando (só o suporte); o pedestal tombado (a tela estilhaçada no chão); o pendurado torto por um cabo.
- **Raridade:** comum no internacional (60% dos saguões, 2 a 6) e ocasional no regional (35%, 1 a 3); a trincada em 30%, a faltando em 20%.
- **Por quê:** o painel de voo moderno, sem texto: as telas pretas em fila dizem "aeroporto" sem uma letra, e a tela faltando com os cabos é o saque.
- **Novidade:** não existe tela plana em nenhum mod: a TV de tubo (inventário 1.2) só na sala, na quitinete e nos eletrônicos; a TV no suporte aprovada para a próxima rodada (5.4) é a de tubo presa no alto.
- **Depende de:** a capacidade 40; a CIMA; o TETO para outros blocos no pendurado; o alto no pedestal.

**16. placa_de_pictograma — A placa de sinalização com pictograma**
- **Onde:** todo o terminal: suspensa no saguão e nos corredores (1 a cada 10 a 14 células) ou presa na parede sobre as portas; a placa de cada lugar (a mala na restituição, o avião subindo na revista e no portão).
- **Descrição:** a caixa de 16 × 5 px e 2 px de fundura, SC: o fundo amarelo com a figura preta (ou o azul-escuro com a figura branca, a 2ª cor por terminal), presa ao teto por dois cabos de 1 px, ou colada na parede. Os 6 pictogramas (o VAR), sem palavra nem número: o avião subindo (o embarque), o avião descendo (o desembarque), a mala sobre a esteira (a restituição), as duas figuras do sanitário (sem rosto), o garfo e a faca (a alimentação) e a seta. Gasto: o desbote, a película descolada num canto, a ferrugem dos cabos.
- **Variações:** os 6 pictogramas; inteira, suspensa; pendurada por um cabo só (inclinada, como a luminária pendurada); caída no chão, a figura para cima; na parede; o fundo amarelo ou o azul.
- **Raridade:** comum: em 60% dos cômodos do terminal; pendurada por um cabo em 20%, caída em 15%.
- **Por quê:** o aeroporto se reconhece pelos pictogramas; é a sinalização que o projeto permite e dá ordem ao lugar: o jogador acha a restituição seguindo a mala.
- **Novidade:** os letreiros de fachada (inventário 2.2) são de fora, e a placa do metrô (2.9) é só o símbolo do trem; não há placa de pictograma dentro de prédio nenhum.
- **Depende de:** a capacidade 40; o TETO para outros blocos (5.2: "pendurar no teto outro bloco que não a luminária" não existe); a CIMA para a de parede (já existe).

### As lojas e os serviços do terminal

**17. guarda_volumes — O guarda-volumes (os armários de moeda)**
- **Onde:** o SAGUAO, perto da restituição ou num canto: uma parede de 3 a 6 blocos, 1 por terminal; a ESTACAO (rara).
- **Descrição:** o armário de aço de 1 bloco de largura e 30 px de altura (o alto), 16 × 12 px de base, G, IG (chumbado): a grade de 3 × 4 portinhas de chapa (cinza, laranja ou azul), cada uma com a fechadura de moeda (o cilindro cromado de 1 px, a fenda sem número); as vizinhas emendam numa parede de armários. É guardado: o baú do terminal vira ele, com o loot; os que a receita põe nascem vazios. Gasto: a chapa riscada, as portinhas arrombadas (tortas, abertas, o fundo vazio).
- **Variações:** todas fechadas (o guardado com o loot); metade arrombada; todas arrombadas (as portinhas penduradas); as portinhas arrancadas no chão na frente (a camada das chapinhas de 6 × 4 px); as 3 cores, uma por terminal.
- **Raridade:** ocasional: em 50% dos terminais; o baú do terminal vira ele em 60% (o resto, o armário de aço de hoje); arrombado em 70% dos que a receita põe.
- **Por quê:** o guardado que o loot overhaul pede para o terminal; a parede de portinhas arrombadas conta o saque de uma vez.
- **Novidade:** não existe; o guardado do terminal hoje é o armário de aço do shopping (inventário 1.5).
- **Depende de:** a capacidade 40; o Guardados (a linha do TERMINAL fora da do shopping); o alto.

**18. torre_de_perfumes — A torre de perfumes do free shop**
- **Onde:** as lojas do terminal internacional, na cara nova FREE SHOP (depois da revista): em ilhas no meio e encostadas nas paredes.
- **Descrição:** a gôndola alta de vidro de 10 × 10 px de base e 28 px de altura (o alto), IGT: a base de laminado preto brilhante, 4 prateleiras de vidro de 1 px com os frascos (de 2 × 2 a 3 × 4 px, de formas e cores diferentes: o âmbar, o rosa, o verde, o transparente; nenhum rótulo, nada de líquido desenhado), o espelho do fundo, o topo com a caixa de luz apagada (o branco liso). Gasto: o espelho manchado, o vidro trincado, o laminado lascado.
- **Variações:** cheia; saqueada (poucos frascos, uma prateleira caída na diagonal); quebrada (o vidro estilhaçado e os cacos na frente: as garrafas_quebradas de hoje, emprestadas); tombada (deitada, os frascos espalhados); a de parede (na corrida).
- **Raridade:** define a cara free shop (2 a 6 por loja); a cara em 25% das lojas do terminal internacional (nenhuma no regional); saqueada em 50%, quebrada em 20%.
- **Por quê:** as lojas do terminal deixam de ser as do shopping; o free shop é a loja que só o aeroporto tem, e os frascos coloridos sem rótulo enchem a loja de cor sem quebrar a regra.
- **Novidade:** inventário 1.3 e 6.5: o terminal é shopping (roupa, lanchonete, eletrônicos, vendinha); o balcão de vidro (1.2) é a vitrine baixa dos eletrônicos.
- **Depende de:** a capacidade 40 (a cara FREE SHOP); o empréstimo das garrafas_quebradas; o alto.

**19. expositor_de_revistas — O expositor de revistas da revistaria**
- **Onde:** as lojas do terminal, na cara nova REVISTARIA (antes e depois da revista), nas paredes e em ilhas; a ESTACAO (rara).
- **Descrição:** a estante em degraus de 16 × 8 px de base e 24 px de altura (o alto), IGT: 5 prateleiras inclinadas de arame cromado com as revistas de frente (os retângulos de 4 × 5 px, cada capa de cor lisa com a mancha de foto e as faixas: só formas, nenhuma letra, nenhum rosto), a última com os livros deitados (as lombadas sem título). Gasto: as capas desbotadas pelo sol, o arame torto.
- **Variações:** cheio; revirado (metade vazio, as revistas caídas no pé: os livros_caidos de hoje, emprestados); vazio (só o arame); tombado de frente (as revistas espalhadas em leque); o de ilha (dois lados, costas com costas).
- **Raridade:** define a revistaria (2 a 5 por loja); a cara em 20% das lojas do terminal (regional e internacional); revirado em 50%.
- **Por quê:** a banca do aeroporto; as capas de cor sem letra enchem a parede de cor, e a estante revirada é o saque fácil de ler.
- **Novidade:** inventário 6.6: a banca de jornal não existe; a estante_de_livros (1.2) tem as lombadas de pé; o EXPOSITOR_GIRATORIO do EVD B3 (5.5) é outro objeto (o giratório) e nunca foi feito.
- **Depende de:** a capacidade 40 (a cara REVISTARIA); o empréstimo dos livros_caidos; o alto.

**20. cabine_de_imigracao — A cabine da imigração**
- **Onde:** só o terminal internacional: a IMIGRACAO da saída (o cômodo entre a revista e o embarque, 4 a 8 cabines em fileira) e a da chegada (no térreo, antes da restituição).
- **Descrição:** o cubículo de 1 bloco e 30 px de altura (o alto), IG: as paredes de laminado cinza-azulado de 1 px nos dois lados e no fundo (o fundo com a portinhola de vaivém), a frente com o balcão alto a 18 px e o vidro fumê sujo de 1 px até 30 px, a fresta do documento, o banquinho alto dentro, o carimbo e a almofada no tampo (só formas). Sem país: nenhum brasão, bandeira nem emblema. As vizinhas ficam lado a lado com o corredor estreito entre elas; a fila passa pela frente.
- **Variações:** inteira; o vidro estilhaçado (a textura da vidraça estilhaçada da 2G); a portinhola arrancada, caída de lado; com os papéis espalhados no tampo e no chão (os papeis_espalhados de hoje, emprestados); revirada (o banquinho tombado, a gaveta puxada).
- **Raridade:** define a imigração: em 100% dos internacionais (o regional não tem); o vidro estilhaçado em 25%, a portinhola arrancada em 20%.
- **Por quê:** dá ao internacional o lugar que o regional não tem; a fileira de cabines vazias é a imagem da fronteira que ninguém mais guarda.
- **Novidade:** não existe; o GUICHE do EVD B3 (5.5) é o balcão com o vidro e a fresta, sem a cabine, pensado para a estação, a rodoviária e o check-in.
- **Depende de:** a capacidade 40 (o ambiente IMIGRACAO, novo); a vidraça da 2G; o alto.

**21. carrinho_de_bagagem — O carrinho de bagagem**
- **Onde:** o SAGUAO (perto da porta da frente e da restituição: soltos e em filas encaixadas) e a RESTITUICAO; debaixo da marquise, se o Comodos a vir como cômodo.
- **Descrição:** o carrinho de aço galvanizado de 9 × 15 px de base, IGT: a plataforma baixa de 9 × 10 px a 2 px do chão (a chapa ranhurada), a cestinha de arame no alto da frente para a bolsa de mão (a 10 px), o puxador em U de tubo de 1 px a 15 px com a barra do freio de borracha preta, as duas rodas grandes atrás (4 px) e as duas rodinhas da frente. Gasto: o galvanizado opaco e manchado, a ferrugem nas soldas, uma roda torta.
- **Variações:** vazio; com a mala rígida e a bolsa empilhadas na plataforma; com a mochila na cestinha; a fila de três encaixados (o bloco desenha os três, um dentro do outro; as vizinhas emendam a fila de 6 a 12); tombado (as rodas para cima); sem uma roda (caído para um canto).
- **Raridade:** comum: em 60% dos saguões (2 a 8 soltos e 1 ou 2 filas encaixadas perto da porta); com malas em 15%; tombado em 20%.
- **Por quê:** o objeto mais reconhecível do saguão; a fila encaixada parada na porta é o aeroporto que fechou numa manhã qualquer.
- **Novidade:** o CARRINHO_DE_BAGAGEM do EVD B3 (inventário 5.5, prioridade C; o id reservado) nunca foi feito; o carrinho_de_compras (1.2) é o de cesta do mercado; a carreta de bagagem (4.1) é o veículo do pátio.
- **Depende de:** a capacidade 40; o VAR; as fichas 22 a 24 para o carregado.

### As bagagens

**22. mala_rigida — A mala rígida de rodinhas (a de bordo e a grande)**
- **Onde:** o terminal (o saguão, a fila, os portões, a restituição, as esteiras), os destroços dos aviões (junto da mala de hoje), a carga espalhada dos carros e a carreta de bagagem.
- **Descrição:** a mala de casco de plástico duro com as nervuras verticais (o relevo de 1 px), as 4 rodinhas giratórias, o puxador telescópico (os dois tubos de 1 px e a alça) e o zíper do meio; dois tamanhos: a de bordo de 0,55 × 0,35 × 0,23 m (9 × 6 × 4 px) e a grande de 0,75 × 0,5 × 0,3 m (12 × 8 × 5 px). As cores reais: a preta (a mais comum), o grafite, o azul-marinho, o prata; o vermelho e o rosa raros (como nos carros). Sem item, como a mala de hoje. Gasto: o casco riscado, um canto rachado, uma rodinha faltando.
- **Variações:** a de bordo de pé com o puxador erguido (até 15 px); a de bordo de pé, recolhida; a grande de pé; a grande deitada; a grande aberta como concha (as duas metades, as fitas em X, a roupa dobrada: a textura da roupa da mala de hoje); a rachada (o casco partido, a roupa saindo); a embrulhada no filme verde (ficha 7); as cores, com o vermelho e o rosa em 5%.
- **Raridade:** comum no terminal: metade das malas novas sorteadas; soltas, de 1 a 4 em 35% dos cômodos do terminal (com a mala de hoje e as outras famílias); nos destroços e na carga, metade das malas passa a ser desta família.
- **Por quê:** "os tipos de bagagens": hoje só existe a mala mole; a rígida de rodinhas é a mala de aeroporto, e o puxador erguido é a silhueta que se reconhece de longe.
- **Novidade:** inventário 2.14 e 6.1: "a bagagem só tem a mala" (o `lab/gera_destrocos.py`: a mala de mão mole de 11 × 7 × 4 px com o zíper e as cantoneiras, deitada, de pé ou aberta, em 4 cores).
- **Depende de:** dois blocos miúdos novos no Carros (a de bordo e a grande; 3 ou 4 formas e 4 cores cada: o BlocoMiudo tem a FORMA de 0 a 2 e a COR de 0 a 3); a decoração os empresta (EMP), como a mala hoje; o Avioes e a carga espalhada os sorteiam junto da mala.

**23. bolsa_de_viagem — A bolsa de viagem mole (a de lona e a sacola xadrez)**
- **Onde:** o terminal (a fila, a restituição, o portão), a carga dos carros, os destroços dos aviões, a estação.
- **Descrição:** a bolsa de lona de 0,6 × 0,3 × 0,3 m (10 × 5 × 5 px): o cilindro achatado, as duas alças de mão e a de ombro (1 px), o zíper em cima; e a SACOLA XADREZ grande, de náilon, de 0,7 × 0,4 × 0,45 m (11 × 6 × 7 px), o xadrez de vermelho, azul e branco desbotados, as alças de fita. Sem item. Gasto: a lona puída e manchada, a costura aberta.
- **Variações:** cheia; murcha (amassada, 3 px); aberta com a roupa saindo; as cores (a preta, a azul-marinho, a esportiva vermelha com a faixa lateral); a sacola xadrez cheia; a sacola xadrez rasgada.
- **Raridade:** comum: 30% das malas novas sorteadas; a xadrez em 1 de cada 4 bolsas (mais no regional).
- **Por quê:** a bagagem mole muda a silhueta do monte de malas; a sacola xadrez é a bagagem mais brasileira que existe.
- **Novidade:** não existe bolsa nenhuma (inventário 1.5: "Não são guardados hoje: ... a bolsa e a mochila"; 6.1: só a mala).
- **Depende de:** um BlocoMiudo novo no Carros (3 formas, 4 cores); EMP na decoração.

**24. mochila — A mochila (a escolar e a cargueira)**
- **Onde:** o terminal (a fila, o portão, a cestinha do carrinho), a sala de aula, o quarto, a espera (a lista do EVD) e a carga dos carros.
- **Descrição:** a mochila de 0,45 × 0,3 × 0,2 m (de pé, 7 × 4 × 8 px), P: o bolso da frente, as alças acolchoadas, a alça de mão; e a CARGUEIRA de viagem de 0,75 m (6 × 5 × 12 px), com a armação, as fivelas e o saco de dormir enrolado em cima. As cores desbotadas: a preta, a azul, a vermelha, a verde. Gasto: o tecido puído, o zíper aberto.
- **Variações:** de pé, encostada; deitada; aberta com as coisas saindo (os papéis, a roupa); a cargueira de pé; a cargueira tombada; as 4 cores.
- **Raridade:** ocasional: 15% das malas novas no terminal; na sala de aula e no quarto, de 20 a 40% dos cômodos (a lista do EVD).
- **Por quê:** a bagagem do estudante e do mochileiro; dá escala humana sem mostrar ninguém.
- **Novidade:** a MOCHILA do EVD B3 (inventário 5.5, prioridade B; o id reservado no plano §9.1) nunca foi feita; aqui ganha a cargueira e o lugar no terminal.
- **Depende de:** o id reservado `mochila` da decoração; o Carros a pede pelo id do registro para os destroços e a carga (como a decoração pede a mala). Se outra equipe propuser a mochila (a militar), é o mesmo objeto: o juiz junta.

**25. volumes_especiais — Os volumes especiais (a bolsa de golfe e os estojos de instrumento)**
- **Onde:** a RESTITUICAO (o canto dos volumes especiais, ao lado da última esteira, encostados na parede); a carga dos carros (rara); o quarto (o estojo de violão, raro).
- **Descrição:** três objetos num bloco miúdo, pela forma: a BOLSA DE GOLFE (o cilindro de 5 × 5 px e 15 px, de náilon azul-marinho ou vinho, a alça, as cabeças dos tacos saindo em cima, duas com a capinha felpuda, o pezinho de apoio); o ESTOJO DE VIOLÃO (o oito de 16 × 6 × 2 px, preto, a alça e os fechos cromados); o ESTOJO DE VIOLINO (8 × 3 × 2 px) aberto, o veludo vinho, vazio. Gasto: o náilon desbotado, o estojo arranhado.
- **Variações:** a bolsa de golfe de pé; deitada com os tacos espalhados em leque (taco não é arma); o estojo de violão deitado; de pé, encostado; o estojo de violino aberto e vazio; as cores (o preto, o azul, o vinho).
- **Raridade:** rara: 1 ou 2 por terminal em 30% dos terminais; na carga dos carros, 1 em 50 malas; 1% dos quartos.
- **Por quê:** as silhuetas que ninguém espera quebram o monte de malas iguais e contam quem viajava.
- **Novidade:** não existe nenhum dos três (inventário 6.1: a bagagem só tem a mala).
- **Depende de:** um BlocoMiudo novo no Carros ou um móvel P da decoração; a capacidade 40 (a RESTITUICAO).

**26. carrinho_de_bebe — O carrinho de bebê vazio**
- **Onde:** a fila do check-in, o portão e a restituição (raro); a sala da casa e a praça (muito raro).
- **Descrição:** o carrinho de 0,55 × 0,85 m e 1 m de altura (9 × 14 px, 16 px), IGT: o chassi de tubo de alumínio de 1 px, as 4 rodas de 3 px (as de trás maiores), o assento de tecido acolchoado, a capota sanfonada, a cestinha embaixo, o puxador de espuma. Sempre vazio. As cores: o azul-marinho, o cinza, o vermelho (raro). Gasto: o tecido desbotado e rasgado, a capota caída, o alumínio manchado.
- **Variações:** aberto com a capota erguida; aberto com a capota baixada; dobrado, de pé encostado; tombado (uma roda para cima); sem uma roda; as 3 cores.
- **Raridade:** rara: no máximo 1 por terminal (30% dos terminais) e 1 em 30% das cenas da fila do último voo; 2% das salas de casa.
- **Por quê:** o objeto mais forte de todos sem mostrar ninguém: o carrinho vazio diz tudo, e por isso fica raro.
- **Novidade:** não existe (o BERCO e os BRINQUEDOS_NO_CHAO do EVD B3, 5.5, também nunca foram feitos).
- **Depende de:** a capacidade 40 (e o ONDE da sala e da praça); a aprovação do dono (seção "Para o dono").

**27. caixa_de_isopor — A caixa de isopor**
- **Onde:** a RESTITUICAO (no chão e na esteira), a carga dos carros (a picape, o porta-malas), a feira; a vendinha (rara).
- **Descrição:** a caixa de 0,6 × 0,4 × 0,4 m (10 × 6 × 6 px): a textura granulada (as bolinhas de 1 px, o branco sujo e amarelado), a tampa encaixada, a fita marrom ou prata em duas voltas, a alça de corda; vazia (nem gelo nem água). Gasto: o branco encardido, as beiras roídas.
- **Variações:** fechada com a fita; aberta, a tampa ao lado; quebrada (um canto partido e os farelos brancos espalhados em volta); amassada (pisada, a tampa rachada); a pequena, de mão (6 × 4 × 4 px).
- **Raridade:** ocasional: 1 a 3 na restituição em 40% dos terminais (mais no regional); 1 em 30 cargas de carro; 20% das feiras.
- **Por quê:** a bagagem do Brasil de verdade (quem voltava com o peixe, o queijo, a fruta), e os farelos brancos no chão são o espalhado mais fácil de ler.
- **Novidade:** não existe (inventário 1.2: a caixa de papelão, o engradado, o tambor; nada de isopor).
- **Depende de:** um BlocoMiudo novo no Carros ou um móvel P da decoração; a capacidade 40; o ONDE da feira.

**28. caixa_de_papelao — A variante da caixa despachada**
- **Onde:** a RESTITUICAO (na esteira e no chão), a fila do check-in, os destroços dos aviões, a carga da carreta de bagagem.
- **Descrição:** a caixa_de_papelao de hoje (sem marca, IGT, um desenho só) ganha o VAR da caixa despachada: a fita marrom em cruz; a corda de náilon azul ou o barbante amarrado em cruz, com o nó em cima e a alça de corda; a etiqueta de bagagem de papel pendurada (a tira branca e verde lisa, sem letra nem código de barras); a caixa embrulhada no filme verde. O VAR 0 é o de hoje: as calçadas, os estoques e a casa não mudam.
- **Variações:** VAR 0, a de hoje; VAR 1, amarrada com a corda azul; VAR 2, com o barbante; VAR 3, a fita em cruz e a etiqueta; VAR 4, embrulhada no filme verde; VAR 5, a amarrada rasgada (a corda arrebentada, a aba aberta).
- **Raridade:** ocasional: a despachada só no terminal e nos destroços (25% das caixas da restituição e da fila); no resto do mundo, a de hoje.
- **Por quê:** a caixa amarrada é a bagagem do brasileiro na esteira; o mesmo bloco ganha a história sem um objeto novo.
- **Novidade:** a caixa_de_papelao (inventário 1.2, a 2ª leva) tem um desenho só, sem variante (inventário 0: só 4 móveis têm VAR).
- **Depende de:** o VAR; a capacidade 40; a ficha 7 para a embrulhada.

### O pátio

**29. calco_de_roda — O calço de roda (o par com a corda)**
- **Onde:** o pátio: na frente e atrás da roda do nariz dos aviões parados nas posições, junto das rodas do trator e do caminhão da escada; soltos perto das posições; a pista de terra (o de madeira, junto do teco-teco).
- **Descrição:** o par de cunhas de borracha preta ou de plástico amarelo de 0,45 × 0,2 × 0,15 m (7 × 3 × 2 px cada; o perfil triangular com a face côncava para a roda), ligadas pela corda de náilon de 1 px; o de madeira (o caibro cortado na diagonal, cinza de velho) nas pistas de terra. SC, P, sem item. Gasto: o amarelo desbotado e lascado, a borracha rachada.
- **Variações:** o par amarrado, solto no chão; o par na roda (um de cada lado da roda do nariz, na célula do chão junto dela); um só; o de madeira; o amarelo; o de borracha preta.
- **Raridade:** comum junto dos aviões parados: 40% das rodas do nariz nas posições e na aviação geral; soltos, 1 a 4 por aeroporto.
- **Por quê:** "os calços" do pedido; o detalhe pequeno que faz o avião parecer estacionado, e não largado do céu.
- **Novidade:** não existe (inventário 2.10 e 4.1: o pátio só tem os tambores, as luzes, os mastros e os veículos).
- **Depende de:** o mod Carros (o Avioes e o NoAeroporto sabem onde fica a roda do nariz); um BlocoMiudo novo, posto por último no chunk (o Estacionar), como a mala dos destroços.

**30. miudos_do_patio — Os miúdos do pátio (o que o pessoal de solo deixou cair)**
- **Onde:** o pátio do aeroporto (perto das posições, das filas de carretas e da faixa de serviço junto do terminal) e o pátio dos hangares; nunca na pista nem na taxiway.
- **Descrição:** a camada de 1 a 3 px no chão, SC, P, com 2 arranjos pela posição (como os miúdos do lixo): o colete refletivo laranja amassado (as faixas cinza-prata de 1 px), o abafador de ouvido amarelo (as duas conchas e o arco), os dois bastões de sinalização laranja (os cilindros de 1 × 6 px, apagados), as etiquetas de bagagem soltas (as tiras brancas e verdes lisas, sem letra nem código), a luva de couro e a cinta de carga, os pedaços de filme verde.
- **Variações:** o colete; o abafador; os bastões; as etiquetas (2 a 5 tiras); a luva e a cinta; o monte misturado (3 coisas juntas); 2 arranjos espelhados.
- **Raridade:** ocasional: 1 a 3 em 30% das posições de avião; na faixa de serviço, 1 a cada 20 colunas; no máximo 3 por célula de 8 (a cota do lixo da calçada).
- **Por quê:** o pátio hoje é limpo (inventário 6.1: "nenhum lixo ... no pátio"); o colete e o abafador no chão são o "foram embora correndo" do pessoal de solo.
- **Novidade:** os miúdos do lixo (1.2, a frente 1L) são de rua, só na calçada e "nunca dentro de um prédio"; nada no pátio.
- **Depende de:** a mobília do pátio (o ChaoDoAeroporto.mobiliar já põe os tambores nas posições: os miúdos entram na mesma lista, no chão firme e livre: `patio`, `chaoLivre`); um bloco novo sem colisão no BlocosDoAeroporto.

**31. gerador_de_solo — O gerador de solo (a GPU) e o cabo**
- **Onde:** o pátio: junto do nariz do avião parado, com o cabo esticado até a tomada do nariz (25% das posições com jato ou turbo-hélice); parado na faixa de serviço; o hangar (1).
- **Descrição:** o carro de reboque de 2,5 × 1,5 m (40 × 24 px) e 1,4 m de altura, MAQUINA: a caixa de chapa com as venezianas do radiador, as 4 rodas pequenas, a barra de reboque na frente, o carretel do cabo grosso (o cabo preto de 2 px enrolado no gancho do lado, ou esticado no chão até o avião). As cores do pátio (o amarelo, o branco, o laranja). Gasto: a ferrugem sempre, as portas de inspeção abertas e o miolo vazio, os cabos de cobre arrancados.
- **Variações:** o cabo esticado até o nariz; o cabo enrolado; o cabo cortado (o toco pendurado); as portas abertas e o miolo vazio; o pneu furado (só o aro); tombado de lado (6%).
- **Raridade:** ocasional: 25% das posições com jato ou turbo-hélice e 1 ou 2 soltos por aeroporto; aberto e vazio em 80% deles.
- **Por quê:** liga o aeroporto à lore: num mundo em que a energia elétrica é a moeda, a máquina que gerava energia ficou aberta e vazia (a leitura é proposta do agente; a lore não muda). E o cabo no nariz faz o avião parecer ligado ao chão.
- **Novidade:** não existe (inventário 4.1: as máquinas do pátio são o caminhão da escada, o trator e a carreta de bagagem).
- **Depende de:** o mod Carros (um tipo novo de MAQUINA, o modelo em `lab/veiculos`); o NoAeroporto (o nariz pela `paradaDoNariz` e pelo avião da posição, como a escada lê a porta 1E).

**32. rebocador_de_avioes — O rebocador de aviões e a barra de reboque**
- **Onde:** o pátio: na frente do nariz do jato parado, engatado pela barra (25% das posições com jato); parado na faixa de serviço; o hangar grande.
- **Descrição:** o trator baixo e pesado de 6,5 × 2,8 m (104 × 45 px) e 1,6 m de altura, MAQUINA: o corpo chato de lastro, as 4 rodas grandes encaixadas nele, o para-choque de borracha, o engate dos dois lados, a cabine baixa num canto (até 2,1 m, os vidros); e a BARRA DE REBOQUE amarela de 4,5 m (72 × 6 px), com as duas rodinhas no meio e a cabeça do engate, que também fica solta no chão (uma peça nova). As cores do pátio. Gasto: a ferrugem, o vidro da cabine quebrado, os amassados.
- **Variações:** engatado no avião pela barra; solto, com a barra engatada atrás; solto, sem a barra; a barra solta deitada no pátio, junto da posição; a cabine sem os vidros; o giroflex apagado no teto da cabine.
- **Raridade:** ocasional: 25% das posições com jato (no máximo 2 por aeroporto); a barra solta em 1 a 3 posições por aeroporto.
- **Por quê:** "os tratores" do pedido: o rebocador é o trator que só o aeroporto tem; engatado no avião parado, é a manobra que nunca terminou.
- **Novidade:** inventário 4.1: só o TRATOR_DE_BAGAGEM (2,75 × 1,4 m) e o caminhão da escada; nenhum rebocador nem barra.
- **Depende de:** o mod Carros (um tipo novo de MAQUINA e uma PECA nova, a barra); o NoAeroporto (o avião entra primeiro e o NoAeroporto lê os aviões).

**33. esteira_de_porao — A esteira de porão (o carregador de bagagem)**
- **Onde:** o pátio: encostada na porta do porão do avião parado (do lado direito, onde fica a fila de bagagem), em 35% das posições com jato ou turbo-hélice; parada na faixa de serviço.
- **Descrição:** o caminhãozinho de 7,5 × 2,1 m (120 × 34 px), MAQUINA, com a cabine baixa de lado e a esteira de borracha preta de 0,8 m de largura (as travessas de 1 px a cada 4, os corrimãos dos dois lados), inclinada de 0,6 m atrás a 3,2 m na frente (na soleira do porão), ou abaixada, quase deitada, quando parada. As cores do pátio (o amarelo, o branco, o azul). Gasto: a lona da esteira rasgada e pendurada, a ferrugem, o corrimão torto.
- **Variações:** erguida na porta do porão; abaixada; com 1 a 3 malas paradas no meio da subida (as famílias novas, no modelo); a lona rasgada pendurada; sem a lona (só os roletes); tombada de lado (5%).
- **Raridade:** ocasional: 35% das posições com jato ou turbo-hélice; as malas na esteira em 30% delas.
- **Por quê:** "as esteiras" do pedido também no pátio; com as malas paradas no meio da subida, é o embarque congelado.
- **Novidade:** inventário 4.1: não existe; a carreta de bagagem leva as malas, mas nada as sobe para o porão.
- **Depende de:** o mod Carros (um tipo novo de MAQUINA; a soleira do porão pela família, como a escada lê a porta 1E); o NoAeroporto; as fichas 22 e 23 para o desenho das malas.

**34. carreta_de_conteiner — A carreta de contêiner e o pallet de avião**
- **Onde:** o pátio: na fila de bagagem dos jatos (trocando parte das carretas de bagagem), soltas na faixa de serviço e junto da carga (o GALPAO do aeroporto).
- **Descrição:** a plataforma baixa de 3,2 × 1,8 m (51 × 29 px) a 0,5 m do chão, MAQUINA rebocada: a mesa de roletes (os cilindros de 1 px a cada 2), os batentes de canto que levantam, a barra e o olhal. Leva o CONTÊINER DE PORÃO (o desenho da PECA_CONTEINER de hoje) ou o PALLET DE AVIÃO (a chapa de alumínio de 2 × 1,5 m com a rede preta de malha larga por cima das caixas). Gasto: a ferrugem, os roletes faltando, os batentes tortos.
- **Variações:** com o contêiner fechado; com o contêiner aberto (a cortina de lona levantada, as malas dentro); com o pallet e a rede; vazia; tombada (o contêiner caído de lado ao lado); o contêiner no chão, fora da carreta.
- **Raridade:** comum nas filas do internacional (40%), rara no regional (15%); no máximo 4 por fila; com o contêiner 60%, com o pallet 20%, vazia 20%.
- **Por quê:** "os dollies" do pedido; o contêiner de porão, que hoje só aparece nos destroços, ganha o lugar dele no pátio inteiro.
- **Novidade:** inventário 4.1: a CARRETA_DE_BAGAGEM existe; a de contêiner não, e a PECA_CONTEINER só nos destroços.
- **Depende de:** o mod Carros (um tipo novo de MAQUINA; o desenho da PECA_CONTEINER emprestado: um desenho por objeto real); a fila de bagagem do NoAeroporto.

### O hangar e os destroços

**35. macaco_de_aviao — O macaco tripé de avião**
- **Onde:** o HANGAR (debaixo das asas e do nariz do avião em manutenção; encostados na parede, 1 a 4) e o hangarzinho (1); o pátio dos hangares (raro, tombado).
- **Descrição:** o tripé de aço amarelo de 16 × 16 px de base e 28 px de altura (o alto), IGT: as três pernas abertas de 2 px com as sapatas, o cilindro hidráulico de 3 px no meio com o fuso de rosca e a cabeça redonda, as travessas entre as pernas, a bombinha de mão. Gasto: o amarelo desbotado e lascado, a ferrugem nas roscas, a mancha escura de óleo seco no pé.
- **Variações:** aberto de pé (o fuso recolhido); erguido (o fuso até o bloco de cima); dobrado e encostado na parede; tombado (deitado, 2 blocos); sem uma perna, caído de lado; debaixo do avião, o fuso tocando a asa (a cena da ficha 37).
- **Raridade:** comum no HANGAR: 60% dos hangares (1 a 4); 30% dos hangarzinhos (1).
- **Por quê:** o hangar hoje não tem móvel nenhum; o tripé amarelo diz "oficina de avião" de longe.
- **Novidade:** inventário 6.2: o HANGAR não tem móvel (só os guardados); o macaco_hidraulico (1.2, a 4ª leva) é o jacaré de carro da oficina.
- **Depende de:** a capacidade 40 (o ambiente HANGAR, novo); o alto. O hangar da base aérea usa o mesmo desenho, mas a base não chega à decoração (inventário 6.3).

**36. plataforma_de_manutencao — A plataforma de manutenção**
- **Onde:** o HANGAR (encostada no motor, na asa ou na parede) e o hangarzinho; o galpão da indústria (raro, se o juiz deixar).
- **Descrição:** a escada de alumínio de 1 bloco de largura, IGT, alta: os degraus de chapa ranhurada subindo até o patamar de 16 × 8 px a 26 px, o guarda-corpo de tubo de 1 px dos dois lados e em volta do patamar, as 4 rodinhas com o freio. Amarela ou cinza-alumínio. Gasto: o alumínio opaco, o guarda-corpo torto, um degrau faltando.
- **Variações:** de pé; tombada (deitada, 2 blocos); sem o guarda-corpo de um lado; um degrau faltando; encostada no motor (a cena da ficha 37); a amarela ou a de alumínio.
- **Raridade:** comum no HANGAR: 55% dos hangares (1 a 3).
- **Por quê:** dá ao hangar a altura humana e a cara de oficina; tombada no chão, é o abandono.
- **Novidade:** inventário 6.2 (o hangar sem móvel); a ESCADA_DE_ABRIR do EVD B3 (5.5) é a de abrir, sem patamar nem rodas.
- **Depende de:** a capacidade 40 (o HANGAR); o alto.

**37. motor_no_berco — O motor de avião no berço**
- **Onde:** o HANGAR grande (ao lado do avião em manutenção ou sozinho num canto) e a carga do aeroporto (o GALPAO, raro).
- **Descrição:** o motor a jato sem a carenagem, de 2,8 × 1,8 m e 1,9 m de altura (45 × 29 px): o fan na frente (as pás cinzas desenhadas na boca), o casco metálico com os tubos e as caixas por fora, o cone de saída atrás; deitado no berço de transporte amarelo (o quadro de viga com as duas selas e as 4 rodas, 3,2 × 2 m). Uma PECA do mod Carros, com o desenho da nacele dos aviões de hoje. Gasto: o metal opaco, a fuligem seca no cone, a ferrugem no berço.
- **Variações:** com a carenagem (a nacele inteira das famílias); sem a carenagem (os tubos à mostra); o berço vazio (o motor levado); com a lona por cima, rasgada; a **cena rara do avião em manutenção**: o jato no hangar grande com a carenagem aberta, o motor no berço ao lado, 1 a 3 plataformas e 2 a 4 macacos em volta.
- **Raridade:** ocasional: 40% dos hangares grandes; o berço vazio em 25% deles; a cena em 10% dos hangares grandes com avião, no máximo uma por aeroporto.
- **Por quê:** o objeto grande e impressionante do hangar; o berço vazio conta que alguém levou o motor inteiro.
- **Novidade:** inventário 4.1: as peças do avião não têm o motor solto; o motor_no_cavalete (1.2, o comércio) é o de carro.
- **Depende de:** o mod Carros (uma PECA nova com o desenho da nacele); o lugar no hangar (os `lugaresDeAviao` têm cada hangar grande); a capacidade 40 e as fichas 35 e 36 para a cena.

**38. carrinho_de_bordo — O carrinho de serviço de bordo**
- **Onde:** os destroços dos aviões (as quedas do ermo, o acidente do aeroporto e a queda na metrópole: 1 a 3 por jato destroçado); no pé do escorregador da porta aberta do avião parado; o hangar (raro).
- **Descrição:** o carrinho de 0,3 × 0,8 × 1 m (5 × 13 px e 16 px de altura): a caixa estreita de alumínio escovado com os rebites, a porta da frente com a trava vermelha, o pedal do freio, as 4 rodinhas. Tombado: as gavetinhas para fora e os copinhos e as latinhas espalhados (formas pequenas, sem marca). Gasto: amassado, riscado, a porta torta.
- **Variações:** de pé, fechado; de pé com a porta aberta (as prateleiras vazias); tombado com as gavetinhas espalhadas; amassado; meio enterrado na areia (as quedas do ermo).
- **Raridade:** ocasional nos destroços: 1 a 3 por jato destroçado (nenhum nos teco-tecos e bimotores); raro fora deles.
- **Por quê:** o objeto que só existe dentro do avião, jogado no meio do deserto: lê-se de longe que era um avião de passageiros.
- **Novidade:** inventário 4.1 e 2.14: os destroços têm as poltronas, o contêiner, o painel, a porta, a mala e a chapa retorcida; nada da cozinha de bordo.
- **Depende de:** o mod Carros (um miúdo novo dos destroços ou uma PECA; o Avioes o espalha em volta do partido e do destroçado, como a mala).

### A cena e a capacidade

**39. cena_atendimento_parado — O avião no meio do atendimento (a cena do pátio)**
- **Onde:** uma posição do pátio com avião de linha (o nariz para o terminal), em 25% dos aeroportos; uma por aeroporto.
- **Descrição:** o avião parado com o atendimento de solo inteiro, como se tudo tivesse parado no meio: os calços na roda do nariz, o gerador com o cabo no nariz, o rebocador engatado pela barra, a escada (ou a ponte) na porta 1E, a esteira de porão erguida na porta do porão com 1 a 3 malas no meio da subida, a fila de bagagem ao lado (as carretas com as malas e a de contêiner), os cones nas pontas das asas e na frente dos motores (o cone das Ruínas, emprestado), os miúdos do pátio no chão; a porta do porão aberta e 1 a 3 malas caídas no chão debaixo dela. Cada peça ainda é uma chance (70 a 90% cada): nada obrigatório.
- **Variações:** a do jato médio (a escada na porta); a do jato largo (a ponte de embarque e as carretas de contêiner: o internacional); a do turbo-hélice (sem a ponte, a esteira de porão atrás); a abandonada às pressas (a escada tombada, uma carreta tombada, as malas espalhadas); a saqueada (o gerador aberto e vazio, o porão aberto, as malas abertas).
- **Raridade:** rara: uma por aeroporto em 25% dos aeroportos (que já são ~20% das metrópoles): muito abaixo de λ 0,5 por caminhada de 10 km.
- **Por quê:** a imagem mais forte do aeroporto parado, o minuto em que tudo parou, sem uma pessoa. Junta os objetos novos do pátio num lugar só; o resto do pátio fica com as peças soltas.
- **Novidade:** hoje cada posição sorteia a escada (55%) e a fila (60%) separadas ([[12-os-aeroportos]], "Os veículos do pátio"); nada junta o atendimento todo, e não há calço, gerador, rebocador, esteira de porão, cone nem miúdo no pátio (inventário 4.1).
- **Depende de:** as fichas 29 a 34 e o cone das Ruínas; o NoAeroporto (lê os aviões; o nariz, a porta e o porão pela família).

**40. ambientes_do_aeroporto — Os ambientes do aeroporto (o terminal, o hangar e a torre)**
- **Onde:** o TERMINAL, o HANGAR (e o hangarzinho) e a TORRE_DE_CONTROLE.
- **Descrição:** o terminal deixa a receita do shopping e ganha os cômodos dele (o `Interiores.ambientes` pelo lugar do cômodo no desenho do PrediosDoAeroporto): o **SAGUAO** (o maior do térreo: a frente com a linha do check-in a 6 da fachada, a serpentina, os totens e a máquina de embalar; o meio com as ilhas de assentos; o fundo, a **RESTITUICAO**, em volta das esteiras, com os carrinhos, o guarda-volumes, os volumes especiais e os monitores); a **REVISTA** (o ambiente reservado do plano §9.1, o mesmo do presídio: o cômodo do térreo da ala com a escada, com o raio-x e o pórtico); a **ESPERA** (a reservada: as salas do andar de cima com a porta da ponte ou de frente para o vidro do pátio, com os assentos virados para o vidro, o balcão do portão, o medidor e os monitores); a **IMIGRACAO** (nova, só no internacional); as lojas com as caras novas (o FREE SHOP no internacional, a REVISTARIA) junto das de hoje (a lanchonete, a roupa, a vendinha); a praça de alimentação de hoje. O **HANGAR** (novo): a corrida de bancadas, armários e quadros elétricos na parede, os tambores, os macacos, as plataformas, o motor, o carrinho de ferramentas, o compressor, sempre longe do meio (o lugar do avião); o hangarzinho, só a corrida da parede e 1 macaco. A **TORRE**: a sala de controle de hoje (os painéis apagados com a cadeira) no lugar do escritório, como o EVD B3 já sugeria.
- **Variações:** o regional (sem imigração nem free shop, 1 revista, 1 esteira, o painel de palhetas mais comum); o internacional (tudo: 2 ou 3 esteiras, a passarela plana); o terminal destruído (a densidade de 15%, as lojas reviradas, mais tombados); o hangar grande e o hangarzinho; a torre como sala de controle.
- **Raridade:** em todo terminal, hangar e torre: são as receitas, e cada móvel tem a chance dele.
- **Por quê:** sem ela, nada do aeroporto acha o lugar: o terminal é um shopping com escada rolante e manequim (inventário 6.5), e o hangar e a torre ficam vazios ou viram escritório.
- **Novidade:** inventário 3.1 e 6.5: o TERMINAL é shopping, a TORRE_DE_CONTROLE é escritório, o HANGAR é NENHUM; a ESPERA e a REVISTA estão só reservadas (plano §9.1).
- **Depende de:** o `Interiores.ambientes` e o `Ambiente.POR_NOME` (as linhas do TERMINAL, do HANGAR e da TORRE_DE_CONTROLE); a conta do lugar no desenho (a fachada da frente, a porta da ponte no andar de cima, o anel da esteira, a escada da ala). Muda o que o terminal mostra hoje: o InterioresTest mede taxas, sem hash, mas as fotos do terminal de antes deixam de valer.

## As dependências que se repetem

| dependência | quem pede | o que é |
|---|---|---|
| a capacidade 40 (os ambientes do aeroporto) | 1 a 21, 24 a 28, 35, 36 | o terminal deixa de ser shopping; o hangar e a torre ganham receita |
| o TETO para outros blocos | 14, 15, 16 | hoje só a luminária vai no teto (inventário 5.2) |
| a parede no alto (o 2º ou 3º bloco) | 14 | a CIMA de hoje só põe no bloco de cima do piso |
| o VAR em blocos de hoje | 9, 28 | o organizador e a caixa de papelão ganham 6 desenhos (o 0 é o de hoje: nada muda onde já estão) |
| o desenho do terminal (Ruínas) | 1, 3 | a fileira de BASE sai; o anel de CHAPA vira o bloco novo da esteira |
| os blocos miúdos do Carros e o EMP | 22, 23, 25, 27, 29, 38 | a família da mala (sem item), emprestada pela decoração |
| o NoAeroporto e os aviões | 29, 31 a 34, 37, 39 | a roda do nariz, a porta 1E, o porão e o hangar pela família |
| a mobília do pátio (Ruínas) | 30 | a mesma lista dos tambores do ChaoDoAeroporto |

## Ficaram de fora (a reserva, se a contagem das 100 pedir)

Pensadas e cortadas para caber em 40; o juiz pode puxar: o ônibus de pátio (o largo, de piso baixo, com as portas dos dois lados: um ONIBUS novo); o caminhão de comissaria (a caixa no pantógrafo, erguida na porta da direita, com os carrinhos de bordo dentro); o caminhão de bombeiro de aeroporto (o grandão de 6 rodas com o canhão no teto, na frente dos bombeiros do aeroporto e perto do avião acidentado: talvez seja da equipe dos bombeiros); a escada rebocável (a escada sem motor, de 4 rodas e barra); o extintor sobre rodas (o de 50 kg no carrinho de 2 rodas: o pátio, o hangar, os tanques); a hélice encostada (a do teco-teco, na parede do hangarzinho e nas pistas de terra); o console de radar da torre (a tela redonda apagada, as fichas de voo sem letra, o microfone); o quiosque de corredor (o do plano da decoração, inventário 5.5); a sala das malas perdidas (a cena: a prateleira porta-pallet com as malas, um VAR); a catraca de vidro do embarque automático; a cabine do escâner corporal; a casa de câmbio (o quiosque de vidro, as notas sem valor no chão); o quadro de chaves do aluguel de carros; o cinzeiro de pé do fumódromo; a placa de piso molhado (só o pictograma); a lixeira de coleta seletiva (as 4 cores, sem letra).

## Para o dono (as perguntas)

1. **Os números dentro do terminal** (o número do portão, ficha 11, e o da esteira, ficha 3): a regra de 07/10/2026 ("os números pintados valem, as letras não") vale também dentro do prédio? Se não, os dois saem e o resto das fichas fica igual.
2. **O carrinho de bebê vazio** (ficha 26) é um objeto de peso: entra raro, como proposto, ou sai?
3. **As figuras do sanitário** no pictograma (ficha 16) são silhuetas sem rosto: valem, ou o desenho troca pelo carrinho de bagagem?
4. **O terminal deixa de ser shopping** (ficha 40): as fotos do terminal de hoje mudam; a fileira de BASE do check-in sai do desenho das Ruínas (ficha 1) e o anel de chapa vira o carrossel (ficha 3).

Vizinhos: [[inventario]] · [[../../01-capitulo-1-ambientacao]] · [[14-a-decoracao]] · [[12-os-aeroportos]] · [[13-os-avioes]] · [[09-os-carros]]   Origem: [[nada-com-cara-de-padrao]] · [[metro-e-aeroportos-aprovados]] · [[loot-overhaul-futuro]] · [[sem-fogo-nem-lava]]
