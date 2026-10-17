# As ideias da equipe de saúde (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 ideias novas da equipe de SAÚDE para a decoração parte 3 (a farmácia; o hospital inteiro: os setores, o corredor, a enfermaria e a UTI, o consultório, o raio-x, o laboratório, o centro cirúrgico, a lavanderia e o necrotério sem corpo; a ambulância por dentro e por fora; o heliponto; o posto de saúde), cada uma com o lugar, o tipo, a forma, as variações, a raridade, o porquê, a prova de que não existe (o [[inventario]]) e a dependência; mais os pontos para o dono decidir e a reserva. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, [[01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a parte 3 é "focada em
expansão" ("explore mais recursos e conceitos que não apareceram nas duas primeiras versões"), com "pelo menos 100 decorações novas"; entre
as áreas que ele nomeou, "as farmácias e os hospitais ('que eu acabei não vendo nas pranchas')". O resto é **proposta do agente**: as
ideias, os tamanhos e todos os números (as chances), para o juiz e para o dono revisarem.

**Como ler:** os tamanhos em px são largura × fundo × altura, num bloco de 16. As siglas são as do inventário (seção "Como usar"): **IGT**
inteiro, gasto e tombado; **IG** inteiro e gasto; **D** dois blocos; **G** guardado; **A** alto (pede o bloco de cima); **P** passável;
**SC** sem colisão; **V*n*** *n* variantes desenhadas; **CIMA** o bloco de cima do piso, na parede; **TETO** o bloco debaixo do teto; **VAR**
a variante desenhada no próprio bloco. "O item 39" é a regra dos setores do hospital: muitas ideias dependem dela, porque hoje todo cômodo
do hospital fora a recepção é enfermaria (inventário 6.1 e 6.5).

**As regras que a lista respeita** (inventário 5.1): nenhuma palavra, letra nem logo (só pictograma e cor; a cruz vermelha vale); arte
16 × 16 por código; nada de água, líquido, fogo nem lava (o soro, o umidificador, o lavabo, a cuspideira e o balde vazios e secos); nada
aceso (as telas, o negatoscópio, o foco e as luzes apagados); nada com rosto, nenhum corpo, nenhum sangue; nada que se mexa (o expositor
não gira, a cortina não balança); cada item numa chance por cômodo, com o lugar sorteado ("nada com cara de padrão",
[[nada-com-cara-de-padrao]]); o raro fica raro (20 a 60% dos cômodos do ambiente, salvo o que define o ambiente; a cena com λ ≤ 0,5 por
10 km e no máximo uma por prédio).

## 0. As contas

| o quê | quantos |
|---|---|
| ideias | **40**: 25 blocos, 4 variantes de móveis de hoje, 4 objetos pequenos, 3 cenas, 2 estruturas, 1 capacidade, 1 veículo |
| blocos novos da decoração | ~37: os 25, mais os 6 irmãos (a escadinha, a coluna do raio-x, o cabide dos aventais, o foco cirúrgico, a placa do piso, a chapa de raio-x), os 4 objetos pequenos, a bolsa de resgate e o lençol no chão |
| móveis de hoje que ganham variante | 6: a prateleira de remédios, a balança de farmácia, a cadeira de rodas, a cama hospitalar, o suporte de soro, o carrinho de emergência |
| ambientes novos | 15: 10 do hospital (corredor, triagem, consultório, raio-x, laboratório, farmácia interna, centro cirúrgico, UTI, lavanderia, necrotério) e 5 do posto (espera, vacina, curativo, odontologia, farmácia básica; o consultório é o mesmo) |
| fora da decoração | Ruínas: o tipo POSTO_DE_SAUDE, o letreiro dele, a biruta e as luzes no heliponto; Carros: o tipo AMBULANCIA_DE_CAIXA, 2 acessórios da ambulância, as pinturas da van da saúde e do helicóptero de resgate |
| do que já foi proposto e nunca feito (inventário 5.5) | 5, com a origem citada: os remédios espalhados, o expositor giratório, a maca de exame, a mesa cirúrgica com o foco e a farmácia saqueada |

## 1. A lista

| # | id | o que é | onde | tipo | raridade |
|---|---|---|---|---|---|
| 1 | `cadeira_de_pressao` | a cadeira do aparelho automático de pressão | farmácia, espera do posto | bloco | ocasional |
| 2 | `geladeira_de_vacinas` | a geladeira médica branca, de vidro, os frascos vazios | farmácia, sala de vacina, farmácia interna, laboratório | bloco | ocasional |
| 3 | `prateleira_de_remedios_desabada` | a prateleira de remédios com um andar caído | farmácia, farmácia interna | variante | ocasional |
| 4 | `remedios_espalhados` | as caixinhas, as cartelas e os frascos no chão, com volume | farmácia, farmácia interna, enfermaria | objeto pequeno | ocasional |
| 5 | `expositor_giratorio` | o "pinheirinho" dos óculos e dos pentes | farmácia, conveniência | bloco | ocasional |
| 6 | `balanca_de_farmacia_antiga` | a balança de mostrador redondo e a de moeda | farmácia, posto | variante | ocasional |
| 7 | `farmacia_saqueada` | a farmácia revirada | farmácia, farmácia interna | cena | rara |
| 8 | `faixa_guia_no_piso` | as faixas de cor no chão dos corredores | corredor do hospital e do posto | objeto pequeno | ocasional |
| 9 | `corrimao_de_parede` | o corrimão com o bate-maca | corredor do hospital e do posto | bloco | comum no corredor |
| 10 | `cadeira_de_rodas_dobrada` | a cadeira de rodas fechada, em fila na parede | hall do corredor, recepção, posto | variante | ocasional |
| 11 | `porta_prontuarios` | o escaninho das pastas de cor | posto de enfermagem, recepção, UTI | bloco | ocasional |
| 12 | `carro_de_medicacao` | o carrinho de gavetinhas coloridas | corredor, farmácia interna, UTI | bloco | ocasional |
| 13 | `carro_de_limpeza` | o carrinho da limpeza e a placa de piso escorregadio | corredor, recepção, posto | bloco | ocasional |
| 14 | `regua_de_gases` | o painel de cabeceira com as tomadas de gás | enfermaria, UTI, emergência, centro cirúrgico | bloco | comum na UTI |
| 15 | `cortina_de_trilho` | a cortina pregueada que desce do trilho do teto | enfermaria, UTI, emergência, consultório | bloco | ocasional |
| 16 | `leito_de_uti` | a cama erguida, o soro com as bombas, o desfibrilador | UTI, emergência | variante | comum na UTI |
| 17 | `respirador` | o ventilador mecânico com os tubos em laço | UTI, emergência | bloco | ocasional |
| 18 | `hamper` | o aro de inox com o saco de roupa suja | corredor, centro cirúrgico, lavanderia | bloco | ocasional |
| 19 | `maca_de_exame` | o divã do consultório com o papel e a escadinha | consultório, triagem, posto | bloco | comum no consultório |
| 20 | `carrinho_de_curativo` | o carrinho de inox de 2 bandejas | curativo, emergência, consultório, centro cirúrgico | bloco | ocasional |
| 21 | `negatoscopio` | a caixa de luz apagada com a radiografia | consultório, raio-x | bloco | ocasional |
| 22 | `aparelho_de_raio_x` | a mesa de raio-x e a coluna do tubo | sala de raio-x | bloco | rara |
| 23 | `biombo_de_chumbo` | o biombo de chumbo e o cabide dos aventais | raio-x, centro cirúrgico | bloco | ocasional no raio-x |
| 24 | `bancada_de_laboratorio` | a bancada de fórmica com o microscópio e os tubos | laboratório, farmácia interna, posto | bloco | comum no laboratório |
| 25 | `cadeira_de_coleta` | a poltrona com a prancha do braço | coleta, sala de vacina, triagem | bloco | ocasional |
| 26 | `mesa_cirurgica_e_foco` | a mesa cirúrgica e o foco pendurado no teto | centro cirúrgico | bloco | rara |
| 27 | `carro_de_anestesia` | a estação de anestesia com o fole | centro cirúrgico | bloco | rara |
| 28 | `lavabo_cirurgico` | a cuba longa de inox com as torneiras altas | porta do centro cirúrgico, UTI | bloco | rara |
| 29 | `lavadora_industrial` | a lavadora de escotilha | lavanderia do hospital | bloco | rara |
| 30 | `camara_fria_de_gavetas` | as gavetas de inox do necrotério, vazias | necrotério | bloco | rara |
| 31 | `lixeira_de_pedal` | a lixeira branca de pedal | todos os lugares de saúde | objeto pequeno | comum |
| 32 | `cartaz_de_saude` | os cartazes só de figura | espera do posto, corredor, consultório | objeto pequeno | ocasional |
| 33 | `posto_de_saude` | o posto de saúde, o tipo de prédio novo | vilas sem hospital, metrópoles | estrutura | ocasional |
| 34 | `balanca_antropometrica` | a balança alta de cursores | consultório do posto, triagem | bloco | ocasional |
| 35 | `cadeira_de_dentista` | o equipo do dentista | odontologia do posto | bloco | rara |
| 36 | `corredor_lotado` | o corredor cheio de leitos | um andar do hospital | cena | rara |
| 37 | `socorro_na_marquise` | a ambulância de ré e o socorro interrompido | frente do hospital | cena | raríssima (o socorro) |
| 38 | `heliponto_completo` | a biruta, as luzes e o helicóptero de resgate | laje do hospital | estrutura | ocasional (raríssimo o helicóptero) |
| 39 | `setores_do_hospital` | a regra que dá a cada sala o seu setor | todo hospital | capacidade | em todo hospital |
| 40 | `ambulancia_de_caixa` | a ambulância de módulo quadrado | frente do hospital, ruas | veículo | ocasional entre as ambulâncias |

## 2. Cada ideia

### 2.1 A farmácia

**1. `cadeira_de_pressao`: a cadeira de medir pressão** (bloco)
- **Onde:** a farmácia de 40 ou mais células, num canto perto da vitrine, de lado para a porta; a espera do posto de saúde.
- **O que é:** o aparelho automático das farmácias de bairro. A poltroninha de vinil (12 × 12 px, o assento a 6 px, o encosto até 14) vem
  presa ao console de plástico bege do lado (5 × 12 × 20 px). O console tem o túnel da braçadeira (o anel cinza-escuro de 6 px, de 8 a
  13 px do chão), a telinha apagada no alto (a `tela` de hoje, 4 × 3 px) e dois botões redondos de 1 px, o verde e o vermelho
  desbotados. É alta (A, 20 px) e não tem palavra nem marca. O gasto: o vinil rachado com a espuma amarela, o anel solto e a tela
  trincada. O tombado: de costas, com o console por cima.
- **Variações:** a azul-petróleo e a vinho (pela posição); gasta; tombada; sem o anel (só o furo do túnel).
- **Raridade:** ocasional: 35% das farmácias grandes e 20% dos postos, uma por prédio. Só a farmácia tem, mas nem toda.
- **Por quê:** é a cara da farmácia de bairro. Quebra a "loja de prateleiras" com uma silhueta que nenhum outro lugar tem.
- **Não existe:** não há aparelho de pressão em lugar nenhum. A farmácia de hoje tem o balcão, a prateleira de remédios, a gôndola baixa, a
  balança, a cadeira de espera, a longarina e a cesta (inventário 1.3).
- **Depende de:** um modelo A no `lab/gera_decoracao.py` (como a cadeira de cabeleireiro); o vinil (ou o `tecido_azul` de hoje); a linha
  no `Interiores.ONDE`.

**2. `geladeira_de_vacinas`: a geladeira de vacinas** (bloco)
- **Onde:** a farmácia (atrás do balcão, 25%); a sala de vacina do posto (é ela que define a sala); a farmácia interna do hospital (60%);
  o laboratório (40%).
- **O que é:** a geladeira médica vertical, baixa e branca (13 × 12 × 15 px, o `aco_branco` de hoje). A porta é de vidro, com a moldura
  cinza e a borracha preta. Dentro, 3 prateleiras de arame com as caixinhas brancas e fileiras de frascos pequenos **vazios** (1 × 2 px, o
  vidro e o âmbar; nada de líquido). Em cima da porta fica o termômetro de mostrador (3 px, só os traços, apagado) e, no trinco, o
  cadeado aberto pendurado. Sem marca. O gasto: a porta entreaberta (30°), as prateleiras tortas e vazias, a borracha solta e o vidro
  trincado. O tombado: de frente. Na farmácia e na farmácia interna, é guardada (G): o baú do cômodo vira ela, com o loot da farmácia.
- **Variações:** inteira (as caixinhas e os frascos); gasta (entreaberta e vazia); tombada; guardada.
- **Raridade:** ocasional na farmácia (25%). Comum só na sala de vacina, que ela define.
- **Por quê:** é o frio que acabou: a geladeira do remédio caro, parada e aberta. Separa a farmácia da vendinha, que tem a geladeira de
  bebidas, e dá identidade à sala de vacina.
- **Não existe:** a única geladeira de porta de vidro é a de bebidas (as garrafas; na vendinha, no mercado, no bar, no restaurante e na
  lanchonete). A farmácia não tem geladeira nenhuma (inventário 1.2 e 1.3).
- **Depende de:** o molde da `geladeira_de_bebidas`, mais baixo, no gerador; a textura dos frascos vazios; a linha nos `Guardados` (na
  farmácia, o baú vira o armário de remédios ou ela).

**3. `prateleira_de_remedios_desabada`: a prateleira de remédios com o andar caído** (variante)
- **Onde:** a farmácia e a farmácia interna do hospital; mais vezes na farmácia saqueada.
- **O que é:** a prateleira de remédios de hoje ganha a variante desenhada (o `BlocoMovelComVariante` da parte 2). O andar do meio se solta
  de um lado: a tábua de aço branco fica inclinada a ~30°, com a ponta apoiada no andar de baixo. As caixinhas escorregam e se amontoam
  na ponta baixa, e 2 a 4 delas caem no pé do bloco (1 a 2 px de alto, no próprio modelo). O andar de cima continua cheio. A prateleira
  fica em pé e encostada (o tombado continua o de hoje). Na célula da frente, em 60%, vai a camada dos remédios espalhados (o item 4).
- **Variações:** o andar do meio caído para a esquerda; para a direita; o de cima caído (o do meio aguenta); os dois caídos (quase vazia).
- **Raridade:** ocasional: 12% das prateleiras de remédio; 40% na farmácia saqueada.
- **Por quê:** é o pedido do dono para o mercado ("algum andar caído da prateleira, elas espalhadas no chão") levado à farmácia. Quebra a
  fileira igual de prateleiras.
- **Não existe:** a prateleira de remédios é IGT, sem variante (inventário 1.2). O andar caído não existe em prateleira nenhuma
  (inventário 6.1).
- **Depende de:** a variante (V4) no bloco e os 4 modelos no gerador. Se a equipe do mercado propuser o mesmo para a gôndola e a
  prateleira de parede, é a mesma lógica com os modelos irmãos.

**4. `remedios_espalhados`: os remédios espalhados no chão** (objeto pequeno)
- **Onde:** a farmácia (o chão na frente das prateleiras), a farmácia interna, a enfermaria (5%), a farmácia básica do posto.
- **O que é:** a camada passável e sem colisão (P, SC), mas com volume que se distingue, como o dono pediu para o lixo ("um objeto muito
  pequeno no chão, mas que seja um objeto distinguível"). São 5 a 8 caixinhas de remédio deitadas e abertas (2 × 3 × 1 px, brancas com
  uma faixa de cor: vermelha, azul, verde, amarela ou laranja; sem letra). Junto vão 2 ou 3 cartelas de comprimido prateadas (3 × 2 ×
  0,5 px, os alvéolos furados), 1 ou 2 frascos âmbar deitados e vazios (1,5 × 3 × 1,5 px, a tampa branca ao lado) e a bula dobrada
  (papel). Nada passa de 3 px. Há 2 arranjos pela posição (o espelhado), como nos miúdos da 1L.
- **Variações:** o monte (muitas caixinhas); o rastro (poucas, em linha, saindo do pé de uma prateleira); só as cartelas e os frascos; o
  espelhado.
- **Raridade:** ocasional: 30% das farmácias, com 1 ou 2 camadas. Comum só na farmácia saqueada (30 a 50% do chão livre).
- **Por quê:** é o saque contado no chão, pelo objeto que todo mundo procuraria no fim do mundo.
- **Não existe:** foi reservado na parte 2 (REMEDIOS_ESPALHADOS, prioridade C, `estudo-vidro-e-decoracao.md` B3; inventário 5.5) e nunca
  feito. A receita da farmácia não põe nada no chão (`Interiores.farmacia`).
- **Depende de:** o molde dos miúdos da 1L (SC, P, os 2 arranjos); a textura das caixinhas e das cartelas.

**5. `expositor_giratorio`: o expositor giratório** (bloco)
- **Onde:** a farmácia de 40 ou mais células (perto do balcão com a caixa); a vendinha e a conveniência (15%).
- **O que é:** o mostruário de chão. A base é redonda, de 8 px (o aço cinza), e o tubo de 1 px sobe até 26 px (A). Os 4 lados têm
  ganchos com óculos de leitura (as armações de 3 × 1 px, pretas e marrons), pentes, escovas e elásticos de cor, sem marca. No topo, o
  chapeuzinho cromado. Fica parado: nada gira (as animações ficam por último). O gasto: meio vazio, os ganchos tortos, os óculos caídos
  ao pé. O tombado: deitado, com os óculos espalhados.
- **Variações:** com os óculos; com os pentes e as escovas; meio vazio; tombado com os óculos no chão.
- **Raridade:** ocasional: 40% das farmácias grandes, um por prédio.
- **Por quê:** a silhueta do "pinheirinho de arame" no meio da loja, que só a farmácia e a conveniência têm.
- **Não existe:** foi reservado na parte 2 (EXPOSITOR_GIRATORIO, prioridade C; inventário 5.5) e nunca feito. Não há expositor de chão: a
  gôndola e as prateleiras são de corredor e de parede.
- **Depende de:** um modelo A; a textura dos óculos e dos pentes; a linha no `ONDE`.

**6. `balanca_de_farmacia_antiga`: a balança de mostrador e a balança de moeda** (variante)
- **Onde:** a farmácia; a espera do posto; a recepção do hospital (10%).
- **O que é:** a balança de hoje (a base de 8 × 8 com a borracha, a coluna e a cabeça com a tela) ganha duas variantes desenhadas. (1) A
  de mostrador: a cabeça vira o disco redondo de 7 px em pé, o fundo creme com os traços pretos sem número, o ponteiro vermelho parado e
  a moldura cromada; a coluna fica mais grossa (2,5 px). (2) A de moeda: o mesmo mostrador, mais a fenda da moeda e a caixinha do cofre
  na coluna (aberta e vazia no gasto). A digital de hoje fica em 60%.
- **Variações:** a digital (a de hoje); a de mostrador; a de moeda; a de moeda arrombada (a caixinha aberta).
- **Raridade:** ocasional: o mostrador em 25% das balanças, a de moeda em 15%.
- **Por quê:** tira a mesma balança de toda farmácia ("nada com cara de padrão"). A balança de moeda é memória de infância de muita gente.
- **Não existe:** a balança é um desenho só, IGT sem variante. Só 4 móveis têm variante (inventário 0 e 1.2).
- **Depende de:** a variante (V3) no bloco; os modelos no gerador.

**7. `farmacia_saqueada`: a farmácia saqueada** (cena)
- **Onde:** o salão da farmácia de rua; a farmácia interna do hospital, com metade da chance.
- **O que é:** a farmácia que foi a primeira a ser revirada. 40% das prateleiras estão com o andar caído (o item 3) e 30% tombadas. A
  gôndola baixa está tombada, os remédios espalhados (o item 4) cobrem 30 a 50% do chão livre e o armário de remédios guardado está
  aberto e vazio (o "já saqueado" dos Guardados). A geladeira de vacinas, se houver, ficou entreaberta; o baleiro do balcão, vazio; as
  cestas, no chão; a balança, tombada. Não entra lixo além disso. Se a decoração puder pedir o estágio do vidro da 2G, a vitrine fica
  estilhaçada em 70%; como hoje o prédio não muda, senão a cena fica só no interior.
- **Variações:** a saqueada por dentro (só as prateleiras e o chão); a arrombada (com a vitrine estilhaçada); a meio saqueada (um
  corredor só).
- **Raridade:** rara: 8% das farmácias, no máximo uma por prédio, com o sal das cenas. A auditoria mede o λ por 10 km (o alvo é ≤ 0,5).
- **Por quê:** a farmácia é o primeiro lugar que se saqueia. A cena conta isso sem palavra e conversa com o saque da vendinha (12%).
- **Não existe:** foi reservada na parte 2 (o saque, B5: o mercado, a farmácia e a loja de roupa; inventário 5.5) e nunca feita. O
  inventário 6.1 diz: "a farmácia não tem o saque".
- **Depende de:** os itens 2, 3 e 4; o mecanismo das cenas (`Interiores.Cena`, o mesmo da sala saqueada).

### 2.2 O corredor e a recepção do hospital

**8. `faixa_guia_no_piso`: as faixas coloridas no chão** (objeto pequeno)
- **Onde:** os corredores do hospital, em todos os andares (no térreo, saindo da recepção); o corredor do posto de saúde.
- **O que é:** a faixa de vinil colada no piso, com 2 px de largura e 0,25 px de alto (a camada passável, SC), nas 4 cores desbotadas do
  protocolo de cor (vermelho, azul, verde e amarelo), sem letra. É desenhada na beira da célula, pelo rumo, para que duas células lado a
  lado deem a linha no meio do corredor de 2. As peças: a reta, a curva (entrando numa porta), o T (onde a faixa se divide) e a ponta com a
  seta (o triângulo de 3 px). O gasto: descascada (buracos de 1 a 3 px, a cola amarela à mostra) e com a ponta enrolada. A faixa some nas
  entradas das portas, onde o tráfego gastou, e debaixo do entulho.
- **Variações:** a reta; a curva; o T; a ponta com a seta; a descascada; 1 a 3 faixas paralelas (cada cor vira para um setor).
- **Raridade:** ocasional: 40% dos hospitais (e, neles, em todos os corredores), com 1 a 3 cores por hospital; 30% dos postos.
- **Por quê:** o corredor escuro vira hospital ao primeiro olhar, com as linhas de cor que levavam a algum lugar. É sinalização sem
  palavra, do jeito da regra.
- **Não existe:** não há sinalização de piso dentro de prédio nenhum. A `pintura_amarela` e a `faixa_amarela` são blocos do pavimento do
  aeroporto, e a `borda_da_plataforma` é o bloco do piso tátil do metrô (inventário 2.9 e 2.10). O corredor do hospital hoje recebe a
  receita da enfermaria (inventário 6.5).
- **Depende de:** o CORREDOR do hospital como ambiente (o item 39); uma receita de "linha" que segue o corredor (como os caminhos da
  praça); a camada de 1 px (como a papelada).

**9. `corrimao_de_parede`: o corrimão com o bate-maca** (bloco)
- **Onde:** o corredor do hospital; o corredor do posto; as paredes livres da recepção.
- **O que é:** o tubo de apoio redondo de 2 px (cromado ou de plástico bege) fica a 13 px do chão, nos suportes de 1 × 2 px a cada 8 px.
  Embaixo dele corre a faixa de proteção de 4 px de alto e 1 de fundo, de 7 a 11 px do chão (a madeira clara, o plástico azul-claro ou o
  bege). Tudo fica colado na parede (2 px de fundo) e sem colisão. As vizinhas emendam, como na longarina, e a ponta faz a curva para a
  parede. O gasto: o bate-maca rachado e faltando pedaço, o tubo amassado. Há 2 estados próprios: a ponta solta (o tubo inclinado até o
  chão) e o arrancado (só os suportes e os furos).
- **Variações:** cromado com a faixa bege; bege com a faixa azul; rachado; a ponta solta caída; só os suportes.
- **Raridade:** comum no corredor do hospital (60%), em trechos de 3 a 10 blocos. Nunca vai de ponta a ponta: as portas e os trechos
  arrancados quebram a linha. Ocasional no posto.
- **Por quê:** é a linha horizontal que o olho reconhece como corredor de hospital. As pontas soltas contam o estrago sem entulho.
- **Não existe:** o corrimão do aeroporto é o POSTE deitado do desenho ([[08-cidades-e-estradas]], a regra dos postes), e os dos veículos
  são partes dos modelos. Os corredores não têm nada na parede além do extintor e do relógio (inventário 1.4).
- **Depende de:** o CORREDOR (o item 39); a corrida de parede com a emenda das vizinhas (a da longarina); SC.

**10. `cadeira_de_rodas_dobrada`: a cadeira de rodas dobrada, e a fila delas** (variante)
- **Onde:** o hall da escada dos andares do hospital; a recepção (ao lado do balcão); a espera do posto.
- **O que é:** uma variante nova da cadeira de rodas de hoje: fechada em X, de pé e encostada na parede. Tem 4 px de fundo, as duas rodas
  grandes juntas (11 px, a borracha), o assento de lona dobrado para cima e as manoplas no alto. A colisão fica só na beira. Em fila de 2 a
  4, faz o "estacionamento" das cadeiras. O gasto: a lona rasgada e uma roda só no aro.
- **Variações:** dobrada e sozinha; a fila de 2 a 4; dobrada e caída de lado.
- **Raridade:** ocasional: 35% dos halls do hospital, 20% das recepções.
- **Por quê:** a fila de cadeiras de rodas dobradas é uma imagem forte de hospital, bem diferente da cadeira aberta e solta que já
  existe.
- **Não existe:** a cadeira de rodas é IGT, sempre aberta e sem variante (inventário 1.2).
- **Depende de:** a variante (V2) no bloco; a corrida na parede de hoje.

**11. `porta_prontuarios`: o escaninho dos prontuários** (bloco)
- **Onde:** o posto de enfermagem (no hall do corredor de cada andar, na parede atrás do balcão); atrás do balcão da recepção; a UTI; o
  consultório (20%).
- **O que é:** o escaninho de aço cinza na parede (14 × 4 × 12 px, no CIMA): uma grade de 4 × 3 nichos com as pastas em pé. As lombadas
  têm cor (azul, verde, vermelha e amarela; 1 px cada, sem letra); algumas pastas estão tortas, outras faltam. O gasto: meio vazio, as
  pastas tombadas, a porta de um nicho pendurada. O caído: arrancado e no chão, com as pastas e a camada dos papéis espalhados de hoje na
  célula ao lado.
- **Variações:** cheio; meio vazio; vazio (só a grade); caído no chão com as pastas.
- **Raridade:** ocasional: 50% dos postos de enfermagem, 25% das recepções.
- **Por quê:** monta o posto de enfermagem que todo andar de hospital tem. É a papelada do hospital, com cara de hospital.
- **Não existe:** o papel de hoje é do escritório (a papelada, os papéis espalhados, o arquivo revirado; inventário 1.2). Não existe
  escaninho nem pasta de prontuário.
- **Depende de:** o CIMA da parte 2 (o do extintor e do relógio); o posto de enfermagem na receita do CORREDOR (o item 39).

**12. `carro_de_medicacao`: o carro de medicação de gavetinhas** (bloco)
- **Onde:** o corredor do hospital (perto do posto de enfermagem); a farmácia interna; a UTI; a enfermaria (10%).
- **O que é:** o carrinho de dose única, com o corpo de plástico bege e azul-claro (13 × 11 × 14 px). A frente é toda de gavetinhas (5
  colunas × 4 fileiras de 2 × 2 px), cada uma com uma etiqueta de cor sem letra. Em cima, o tampo com a borda e a prancheta; atrás, a
  barra de empurrar cromada; embaixo, 4 rodinhas. O gasto: gavetinhas puxadas e vazias (algumas no chão, no pé do bloco), o plástico
  amarelado e rachado. O tombado: de lado, com as gavetinhas caídas.
- **Variações:** fechado; com as gavetinhas puxadas; vazio, sem as gavetinhas; tombado.
- **Raridade:** ocasional: 40% dos corredores do hospital, 50% das farmácias internas.
- **Por quê:** a frente de gavetinhas coloridas não lembra nada do que existe, e dá cor ao corredor cinza.
- **Não existe:** o único carrinho do hospital é o de emergência, vermelho, com 4 gavetas grandes e guardado (inventário 1.2). O carrinho de
  ferramentas é da oficina.
- **Depende de:** o modelo novo; a textura das gavetinhas; as receitas do CORREDOR e da FARMÁCIA INTERNA (o item 39).

**13. `carro_de_limpeza`: o carrinho da limpeza e a placa de piso escorregadio** (bloco)
- **Onde:** o corredor do hospital (25% dos andares); a recepção (10%); o corredor do posto (20%).
- **O que é:** o carrinho funcional, com a armação de plástico cinza-escuro e amarelo (14 × 10 × 14 px) e 4 rodinhas. Leva o balde amarelo
  com o espremedor de pedal (vazio e seco: nada de líquido), o esfregão de pé (o cabo de alumínio de 1 px até 24 px, por isso A) e a
  vassoura. No aro fica pendurado o saco preto (o desenho do saco de lixo de hoje); na prateleira de cima, os frascos de plástico vazios e
  sem rótulo. Ao lado, em 40%, vai a placa amarela de piso escorregadio: o bloco pequeno irmão, um cavalete dobrável de 6 × 4 × 10 px com o
  pictograma do boneco escorregando, sem rosto nem letra. O gasto: o balde rachado, o saco rasgado, o esfregão caído no chão. O tombado: de
  lado, com o balde rolado.
- **Variações:** completo; sem o esfregão; com a placa ao lado; a placa sozinha, caída; tombado.
- **Raridade:** ocasional: um por andar em 25% dos andares do hospital.
- **Por quê:** o carrinho esquecido no corredor é o retrato da hora em que todo mundo saiu. A placa amarela é um ponto de cor forte no
  escuro.
- **Não existe:** a decoração não tem material de limpeza nenhum (inventário 1.2). O saco de lixo só existe largado no chão.
- **Depende de:** o A de hoje (o cabo); a placa como bloco pequeno (P); o pictograma por código. O carrinho também caberia no shopping, na
  escola e no escritório: a parte 3 decide. O `ONDE` começa só com os lugares de saúde.

### 2.3 A enfermaria e a UTI

**14. `regua_de_gases`: a régua de gases da cabeceira** (bloco)
- **Onde:** a parede da cabeceira das camas da enfermaria (40%), da UTI, da sala de emergência e do centro cirúrgico.
- **O que é:** o painel de cabeceira, uma calha horizontal de plástico bege (16 × 2 × 5 px) na parede, no CIMA. Tem 3 tomadas de gás de
  cor (o bico verde, o amarelo e o cinza; 1 × 1 px, sem letra), o fluxômetro de pé (o tubinho de 1 × 3 px com a bolinha), o copo do
  umidificador transparente e **vazio** (2 × 3 px; nada de líquido), o interruptor e a luz de cabeceira apagada. O gasto: o fluxômetro
  arrancado, a calha rachada, a tampa de uma tomada solta. Há ainda o estado pendurado: a calha solta de uma ponta, inclinada.
- **Variações:** completa; só as tomadas (sem o fluxômetro e o copo); rachada; pendurada de uma ponta; só os furos e um resto de calha.
- **Raridade:** comum na UTI (90% das camas, parte do que a define); ocasional na enfermaria (40% das camas).
- **Por quê:** a parede atrás da cama é o que mais diz "quarto de hospital". Hoje a cama encosta numa parede lisa.
- **Não existe:** na parede do quarto há só o extintor, o relógio e a cortina da janela (inventário 1.4). O oxigênio de hoje é o cilindro
  de chão.
- **Depende de:** o CIMA da parte 2, ligado à receita das CAMAS (a régua vai no bloco de cima da cabeceira).

**15. `cortina_de_trilho`: a cortina hospitalar de trilho** (bloco)
- **Onde:** entre as camas da enfermaria (30% dos quartos com 2 ou mais camas); a UTI; a sala de emergência; o consultório (na frente da
  maca de exame, 25%).
- **O que é:** a cortina de 3 blocos de alto, sem colisão, posta só onde o pé-direito é 3 (o andar do hospital). Em cima, o trilho de
  alumínio colado no teto (1 px) com a faixa de tela furada (4 px, a rede). No meio e embaixo, o pano pregueado (as pregas de 1 px de luz
  e sombra), em verde-água, azul-claro ou bege de quadradinhos, terminando a 4 px do chão. Corre num lado da célula, pelo rumo, e as
  vizinhas emendam o trilho. O gasto: rasgada, com os buracos e a barra desfiada. Há ainda 2 estados: meio caída (o pano solto de uma
  ponta, na diagonal) e só o trilho (o pano no chão).
- **Variações:** fechada; meio aberta (o pano amontoado numa ponta); rasgada; caída de uma ponta; só o trilho com os ganchos.
- **Raridade:** ocasional: 30% dos quartos de 2 ou mais camas, 25% dos consultórios.
- **Por quê:** o pano pregueado entre as camas, no escuro, é das imagens mais fortes de hospital abandonado. Divide o quarto sem parede.
- **Não existe:** o único divisor é o biombo de três folhas, de chão (inventário 1.2). Do teto só desce a luminária emprestada (inventário
  1.4, o TETO).
- **Depende de:** o TETO aberto para os blocos da decoração (hoje só a luminária) e o móvel de 3 de alto sem colisão (o pé, o meio e o
  trilho: o duplo de hoje, em pé).

**16. `leito_de_uti`: o leito de UTI, em três variantes de móveis de hoje** (variante)
- **Onde:** a UTI (todas as camas); a sala de emergência; a enfermaria em 10%.
- **O que é:** o kit do leito de UTI, sem bloco novo. (a) A cama hospitalar com a cabeceira erguida a ~45° (o colchão dobrado na
  cabeceira) e as grades dos lados levantadas (os tubos cromados de 11 a 14 px). (b) O suporte de soro com 2 ou 3 bombas de infusão presas
  no cano (as caixinhas cinza de 3 × 2 × 3 px com a telinha apagada, de 8 a 13 px) e a bolsa vazia pendurada. (c) O carrinho de
  emergência com o desfibrilador em cima (a caixa amarela e cinza de 6 × 4 × 5 px, as duas pás penduradas pelo fio enrolado e a tela
  apagada).
- **Variações:** a cama erguida com as grades; a cama erguida com uma grade baixada; o soro com 2 bombas; com 3; o carrinho com o
  desfibrilador; o desfibrilador caído ao pé do carrinho.
- **Raridade:** comum na UTI, que é rara (1 a 3 salas por hospital grande); ocasional na emergência; rara na enfermaria (10%).
- **Por quê:** a silhueta da cabeceira erguida e o cano cheio de bombas mudam a leitura do quarto sem bloco novo.
- **Não existe:** a cama hospitalar (IG, D), o suporte de soro e o carrinho de emergência (IGT) têm um desenho só. Só 4 móveis têm variante
  (inventário 0 e 1.2).
- **Depende de:** a variante nos três (o `BlocoMovelComVariante`; na cama, a variante nas duas partes do duplo); o ambiente UTI (o item 39).

**17. `respirador`: o respirador da UTI** (bloco)
- **Onde:** a UTI (60% das camas); a sala de emergência (40%).
- **O que é:** o ventilador mecânico de rodinhas, sobre o pé de estrela de hoje com a coluna. A unidade é de plástico bege-acinzentado
  (8 × 6 × 9 px, de 8 a 17 px do chão), com a tela grande apagada virada para a cama e os botões redondos. Um braço articulado cromado
  (1 px) segura as traqueias, os tubos corrugados azul-claros de 1,5 px (as estrias desenhadas), que fazem um laço até a cama; há também o
  filtro branco. É alto (A, 22 px). O gasto: a tela trincada, os tubos soltos no chão. O tombado: de lado, com os tubos enrolados.
- **Variações:** inteiro; com os tubos soltos no chão; sem o braço; tombado.
- **Raridade:** ocasional: 60% das camas de UTI, 40% das salas de emergência.
- **Por quê:** a máquina ao lado da cama, com os tubos em laço, é o símbolo da UTI.
- **Não existe:** o único aparelho de cabeceira é o monitor, a caixa bege com a tela no pé de estrela (inventário 1.2). Nenhum tem tubo.
- **Depende de:** um modelo A; a textura do tubo corrugado; o ambiente UTI (o item 39).

**18. `hamper`: o hamper de roupa suja** (bloco)
- **Onde:** o corredor do hospital (perto das portas dos quartos); o centro cirúrgico; a lavanderia do hospital (2 a 4); a enfermaria
  (15%); a sala de curativo do posto.
- **O que é:** o aro de inox de 10 × 10 px fica a 13 px do chão, sobre 4 pernas finas com rodízios. Tem a tampa basculante com o pedal no
  pé e o saco de pano pendurado no aro (verde-água, azul ou branco encardido; 9 px de fundo, a barriga para baixo). O gasto: o saco
  rasgado e murcho, a tampa caída. O tombado: deitado, com o saco escapando para o chão.
- **Variações:** o saco cheio (barrigudo); o saco murcho; só o aro; tombado com o saco para fora.
- **Raridade:** ocasional: 25% dos corredores, 70% dos centros cirúrgicos; 2 a 4 na lavanderia.
- **Por quê:** é uma silhueta própria, o aro com o saco, e liga a lavanderia, a enfermaria e o centro cirúrgico.
- **Não existe:** os cestos de hoje são o de vime (na lavanderia e no cabeleireiro) e o carrinho de compras (inventário 1.2).
- **Depende de:** um modelo novo; a linha no `ONDE`.

### 2.4 O consultório, o raio-x e o laboratório

**19. `maca_de_exame`: a maca de exame do consultório, com a escadinha** (bloco)
- **Onde:** o consultório do hospital e o do posto (90%: é ela que define o consultório); a triagem (50%); a sala de curativo do posto.
- **O que é:** o divã de exame, com a armação de aço branco (16 de largo, 9 px de alto, 1 bloco) e o estofado de vinil azul-petróleo ou
  preto. O terço da cabeceira fica erguido a 20°. Na ponta vai o rolo de papel (o cilindro de 2 px), com o lençol de papel até o meio
  (branco amarelado), e sob o assento, a gaveta. Ao pé, em 60%, a escadinha de dois degraus: o bloco pequeno irmão, de aço cromado com a
  borracha preta (10 × 8 × 8 px), que também vai ao lado das camas da enfermaria (10%). O gasto: o vinil rachado com a espuma, o papel
  rasgado pendurado até o chão, o rolo caído. Não tomba.
- **Variações:** com o papel; sem o papel; o papel rasgado pendurado; só a armação (sem estofado); com a escadinha ao pé; com a escadinha
  tombada.
- **Raridade:** comum no consultório, que hoje não existe (vem com o item 39 e o posto).
- **Por quê:** é o móvel que diz consultório. Com ele, o hospital ganha a sala que todo mundo conhece.
- **Não existe:** foi reservada na parte 2 (MACA_DE_EXAME, prioridade B, para o CONSULTORIO reservado; inventário 5.5) e nunca feita. A
  maca aprovada (inventário 5.4) é outra: a de rodas com o lençol, de corredor. A escadinha é nova.
- **Depende de:** o ambiente CONSULTÓRIO (os itens 33 e 39); 2 modelos; o papel como textura.

**20. `carrinho_de_curativo`: o carrinho de inox de curativo** (bloco)
- **Onde:** a sala de curativo do posto (90%: é ele que a define); a sala de emergência (50%); o consultório (30%); a enfermaria (15%); o
  centro cirúrgico (como a mesa de instrumental, 60%).
- **O que é:** o carrinho de inox de 2 bandejas (12 × 9 × 13 px), com a borda virada de 1 px e 4 rodízios. Em cima, os 2 potes de inox
  com tampa (3 × 3 px: o do algodão e o da gaze) e a cuba-rim (a bandeja em forma de feijão, 4 × 2 px). Embaixo, os pacotes de gaze
  brancos e o rolo de esparadrapo. Nada de sangue. O gasto: as bandejas vazias, um pote caído e destampado, a tampa no chão, o inox fosco e
  manchado. O tombado: de lado, com os potes rolados.
- **Variações:** o de curativo (os potes e a cuba); a mesa de instrumental (as caixas de inox furadas e a bandeja vazia: a do centro
  cirúrgico); vazio; tombado.
- **Raridade:** ocasional (30 a 60%, conforme a sala); comum só na sala de curativo.
- **Por quê:** traz o metal frio do hospital, diferente do branco das camas e do vermelho do carrinho de emergência.
- **Não existe:** o hospital só tem o carrinho de emergência, vermelho e de gavetas (inventário 1.2). Não há carrinho de bandejas.
- **Depende de:** o inox (o `cromado` de hoje ou um material novo); a variante (V2: o de curativo e o de instrumental).

**21. `negatoscopio`: o negatoscópio com a radiografia esquecida** (bloco)
- **Onde:** o consultório (50%); a sala de raio-x (80%); a sala de emergência (20%); o consultório do posto (30%).
- **O que é:** a caixa de pendurar radiografia, na parede (14 × 3 × 10 px, no CIMA). Tem a moldura de aço branco, o painel leitoso apagado
  (o branco-acinzentado; nada aceso) e a barra de presilhas em cima. Presos nela, 1 ou 2 filmes: o azul quase preto, com as formas claras
  em traços de 1 px (as costelas em arcos, a mão com os ossos dos dedos ou o joelho; sem rosto). O gasto: o painel rachado em estrela, o
  filme torto, preso por uma presilha só. O caído: a caixa no chão, com o filme solto ao lado (a chapa no chão, a camada passável irmã).
- **Variações:** vazio; com o tórax; com a mão e o joelho; rachado; o filme caído no chão (a chapa).
- **Raridade:** ocasional: 50% dos consultórios; quase toda sala de raio-x.
- **Por quê:** a radiografia esquecida no negatoscópio apagado é o hospital parado no tempo.
- **Não existe:** na parede de hoje há o quadro branco, o quadro de manchas, o relógio, o extintor e o espelho (inventário 1.2 e 1.4).
  Nada de filme nem de caixa de luz.
- **Depende de:** o CIMA; a textura do filme por código; a pergunta ao dono sobre os ossos (a seção 3).

**22. `aparelho_de_raio_x`: o aparelho de raio-x (a mesa e a coluna)** (bloco)
- **Onde:** a sala de raio-x do hospital (60% dos hospitais; é ele que define a sala).
- **O que é:** dois blocos novos que se juntam. (a) A mesa de raio-x, de dois blocos (D): o tampo creme a 11 px sobre o pedestal largo, o
  colchonete preto e fino, a gaveta do chassi embaixo. (b) A coluna do tubo, ao lado da cabeceira (A, até 30 px): o trilho de pé de aço
  creme, o braço que avança 8 px sobre a mesa e o cabeçote do tubo (a caixa de 5 × 5 × 4 px com o colimador e os botõezinhos), apagado. O
  gasto: o colchonete rasgado, o cabeçote pendurado torto, a gaveta aberta. A coluna tomba (o cabeçote vai ao chão); a mesa não.
- **Variações:** completo; o cabeçote pendurado; a coluna tombada sobre a mesa; só a mesa (a coluna arrancada, os parafusos no chão).
- **Raridade:** rara no mundo (um por hospital, em 60% deles); ocasional entre os hospitais.
- **Por quê:** uma máquina grande e reconhecível dá ao térreo uma sala que não é quarto.
- **Não existe:** não há máquina médica de chão nenhuma, e a sala de raio-x não existe (inventário 6.1).
- **Depende de:** o ambiente RAIO_X (o item 39); o D e o A de hoje; 2 modelos, mais o gasto.

**23. `biombo_de_chumbo`: o biombo de chumbo e os aventais** (bloco)
- **Onde:** a sala de raio-x (80%); o centro cirúrgico (20%).
- **O que é:** o biombo de proteção, uma placa de 14 × 3 × 26 px (A) revestida de vinil cinza-azulado (o chumbo), com o visor de vidro
  esverdeado (5 × 4 px) no alto e a base de 4 rodízios. Junto, na parede (no CIMA), vai o cabide dos aventais de chumbo: o bloco irmão, a
  barra cromada com 2 ou 3 aventais pesados pendurados (azul-marinho, verde-escuro e vinho; 4 × 10 px cada). O gasto: o vinil rasgado
  mostrando a chapa cinza, o visor trincado. O tombado: de costas.
- **Variações:** inteiro; rasgado; tombado; o cabide com 3 aventais, com 1 ou vazio; um avental caído no chão.
- **Raridade:** ocasional dentro da sala de raio-x (80%), que é rara.
- **Por quê:** traz o pesado e o escuro do raio-x, longe do biombo de pano da enfermaria. O avental pendurado é detalhe de quem conhece
  hospital.
- **Não existe:** o biombo de hoje é o de três folhas de pano (inventário 1.2): outro objeto.
- **Depende de:** o A de hoje; o CIMA para o cabide; o ambiente RAIO_X (o item 39).

**24. `bancada_de_laboratorio`: a bancada de laboratório** (bloco)
- **Onde:** o laboratório do hospital (a corrida em 1 ou 2 paredes; é ela que define o laboratório); a farmácia interna (30%); a sala de
  coleta do posto (40%).
- **O que é:** a bancada de fórmica branca (16 × 14 × 13 px), com o rodapé de armário (as portinhas de aço bege) e o tampo de borda
  arredondada. No tampo vai a variante desenhada (VAR; nunca um bloco em cima de outro): (0) o microscópio cinza e preto (6 × 4 × 7 px; pede
  o bloco de cima); (1) a centrífuga redonda de tampa; (2) as estantes de tubos de ensaio **vazios** com as tampinhas de cor (vermelha,
  roxa, azul e amarela); (3) os frascos âmbar e a pipeta; (4) a balança de precisão na caixinha de vidro; (5) a vazia, só com as manchas.
  O gasto: as portinhas penduradas, o tampo descascado, os tubos caídos. Não tomba.
- **Variações:** as 6 variantes do tampo; o gasto.
- **Raridade:** comum no laboratório (presente em 50% dos hospitais); ocasional na farmácia interna e no posto.
- **Por quê:** o laboratório ganha mesa de verdade, e os tubinhos de cor dão a escala pequena. A variante evita a fileira igual.
- **Não existe:** a bancada de hoje é a de ferramentas, com a morsa e o painel (inventário 1.2); a bancada com espelho é a do cabeleireiro.
  Não existe laboratório (inventário 6.1).
- **Depende de:** a variante (V6); o bloco de cima livre para o microscópio (como a bancada com espelho); o ambiente LABORATÓRIO (o item 39).

**25. `cadeira_de_coleta`: a poltrona de coleta de sangue** (bloco)
- **Onde:** a sala de coleta do laboratório (1 ou 2, perto da porta); a sala de vacina do posto (50%); a triagem (30%).
- **O que é:** a poltrona de vinil (azul-escuro, verde ou bege; 12 × 12 × 16 px), com os braços largos e a prancha de apoio articulada
  (estofada, 3 × 9 px, inclinada para fora, de um lado ou dos dois), sobre a coluna cromada e o pé de 4 apoios. O gasto: o vinil rachado, a
  prancha solta pendurada. O tombado: de lado.
- **Variações:** com uma prancha; com as duas; gasta; tombada; a prancha solta.
- **Raridade:** ocasional: 1 ou 2 por laboratório, 50% das salas de vacina.
- **Por quê:** a cadeira com a "asa" da prancha só existe na coleta, e com ela a sala se explica sozinha.
- **Não existe:** nenhuma das cadeiras de hoje (a de espera, a longarina, a fixa, a giratória, a de diretor, a de cabeleireiro, a de rodas,
  a de plástico e a de madeira; inventário 1.2) tem a prancha do braço.
- **Depende de:** um modelo novo; o ambiente LABORATÓRIO (o item 39) e a sala de vacina do posto (o item 33).

### 2.5 O centro cirúrgico, a lavanderia e o necrotério

**26. `mesa_cirurgica_e_foco`: a mesa cirúrgica e o foco no teto** (bloco)
- **Onde:** o centro cirúrgico, uma por sala, no meio (são eles que definem a sala); o foco fica no teto, em cima da mesa.
- **O que é:** dois blocos. (a) A mesa: a coluna cromada larga (6 × 6 px) sobre a base de aço creme e o tampo estreito de 2 blocos (D, 8 px
  de largura), com o colchonete preto ou azul-escuro em seções, as duas pranchas de braço abertas em T (3 × 8 px) e as manivelas. (b) O
  foco, no TETO: a cúpula de fixação, os braços articulados cromados de 2 px e 1 ou 2 cúpulas redondas de 8 px (o branco-acinzentado, as
  lentes apagadas em favo), a 2 m do chão. O gasto da mesa: o colchonete rasgado, um braço caído. O gasto do foco: um braço partido e a
  cúpula pendurada torta. O caído: a cúpula de lado no chão, ao pé da mesa.
- **Variações:** a mesa com os braços abertos; com os braços recolhidos; com o colchonete rasgado; o foco de 1 cúpula; de 2; o foco
  pendurado torto; o foco caído no chão.
- **Raridade:** rara: um centro cirúrgico por hospital de 4 ou mais andares, e em 50% dos de 3. Dentro dele, sempre.
- **Por quê:** é a sala mais marcante do hospital, e hoje não existe. A cúpula pendurada no escuro fica na memória.
- **Não existe:** foi reservada na parte 2 (MESA_CIRURGICA e FOCO_CIRURGICO, prioridade C, para o CENTRO_CIRURGICO reservado; inventário
  5.5) e nunca feita.
- **Depende de:** o ambiente CENTRO_CIRÚRGICO (o item 39); o D de hoje; o TETO aberto para os blocos da decoração; a receita "no meio"
  (como a sinuca solta).

**27. `carro_de_anestesia`: o carro de anestesia** (bloco)
- **Onde:** o centro cirúrgico (75%), na cabeceira da mesa.
- **O que é:** a estação de anestesia, um carro largo de aço creme e cinza (14 × 14 × 28 px, A), com a bancada e as gavetas. Leva o fole
  sanfonado dentro do cilindro transparente (3 × 6 px, as dobras), os 2 vaporizadores de cor na barra (amarelo e roxo desbotados, vazios), o
  monitor apagado em cima, os 2 cilindros presos atrás (o verde e o cinza, desenhados como o cilindro de hoje) e as traqueias em laço. O
  gasto: o fole rasgado e murcho, o monitor pendurado pelo fio, uma gaveta aberta. O tombado: de lado.
- **Variações:** inteiro; com o fole murcho; sem o monitor; tombado.
- **Raridade:** rara (só no centro cirúrgico).
- **Por quê:** a máquina estranha com o fole é o que separa a sala de cirurgia de um quarto com mesa.
- **Não existe:** não há máquina médica de chão nenhuma. O monitor de hoje é a caixa no pé de estrela (inventário 1.2).
- **Depende de:** o A de hoje; o ambiente CENTRO_CIRÚRGICO (o item 39).

**28. `lavabo_cirurgico`: o lavabo de escovação** (bloco)
- **Onde:** o corredor junto da porta do centro cirúrgico (2 ou 3 lado a lado); a entrada da UTI (1); o necrotério (1).
- **O que é:** a cuba longa de inox (16 × 7 × 9 px, de 9 a 14 px do chão), presa na parede, com a saia de inox até o chão. Tem a torneira
  alta de pescoço de ganso (o cano de 1 px que sobe 5 e curva), o pedal de joelho (a plaquinha na saia) e o dispensador de sabão na
  parede, vazio. Tudo seco. As vizinhas emendam a cuba: 2 ou 3 viram a calha comprida. O gasto: a torneira torta, a cuba amassada e
  manchada, o dispensador caído.
- **Variações:** a cuba sozinha; 2 ou 3 emendadas; a torneira arrancada; a cuba amassada.
- **Raridade:** rara no mundo (o centro cirúrgico é um por hospital); ali, 75%.
- **Por quê:** marca a porta do centro cirúrgico no corredor sem placa nenhuma. O inox comprido e as torneiras altas não se confundem com
  nada.
- **Não existe:** as pias de hoje são a de cozinha e a de banheiro (inventário 1.2). Não há cuba de inox nem pedal.
- **Depende de:** a receita do CORREDOR (a parede ao lado da porta do centro cirúrgico; o item 39), com a emenda das vizinhas.

**29. `lavadora_industrial`: a lavadora industrial de escotilha** (bloco)
- **Onde:** a lavanderia do hospital (1 a 3 na parede do fundo; é ela que define a sala). Também na lavanderia do presídio, se a equipe da
  polícia criar essa sala.
- **O que é:** a lavadora extratora, com o gabinete de inox (16 × 14 × 28 px, A), a porta redonda de vidro grosso (a escotilha de 9 px com
  o aro cromado e a trava), o tambor de furinhos atrás, o painel de botões apagado em cima e a base de concreto. O gasto: a porta aberta e
  pendurada (90°), o tambor vazio, o inox riscado, o vidro trincado. Não tomba.
- **Variações:** fechada; com a porta aberta; com o vidro estilhaçado; a porta caída no chão.
- **Raridade:** rara (a lavanderia existe em 35% dos hospitais).
- **Por quê:** a escotilha grande é uma silhueta que o jogo não tem, e dá ao fundo do hospital o lado de serviço.
- **Não existe:** a máquina de lavar de hoje é a doméstica da lavanderia de rua (1 bloco, em fila; inventário 1.2).
- **Depende de:** o A de hoje; o ambiente LAVANDERIA_HOSPITALAR (o item 39).

**30. `camara_fria_de_gavetas`: as gavetas do necrotério, sem corpo nenhum** (bloco)
- **Onde:** o necrotério do hospital (a sala do fundo do térreo, em 25% dos hospitais), com 2 ou 3 lado a lado na parede.
- **O que é:** o bloco de inox (16 × 14 × 28 px, A) com 2 portas quadradas empilhadas (7 × 7 px, o aro de borracha preta e a alavanca
  cromada grande de trava). As vizinhas emendam e fazem a parede de portas. Nunca há corpo: a gaveta aberta mostra só a bandeja de inox
  lisa e vazia, às vezes com o lençol dobrado. O gasto: uma porta aberta e a bandeja puxada 6 px para fora, o inox fosco e riscado. Há
  ainda a porta arrancada no chão (a peça no pé do bloco).
- **Variações:** fechada; uma aberta, com a bandeja vazia; as duas abertas; uma porta caída no chão; a bandeja com o lençol dobrado.
- **Raridade:** rara: 25% dos hospitais, uma sala.
- **Por quê:** fecha o "hospital inteiro" com a sala mais silenciosa. Sem corpo, só com o frio que não existe mais.
- **Não existe:** as gavetas do cofre do banco são os escaninhos pequenos do cofre (inventário 2.7): outro objeto.
- **Depende de:** o A, com a emenda das vizinhas; o ambiente NECROTÉRIO (o item 39); a pergunta ao dono (a seção 3).

### 2.6 O que vai em todo lugar de saúde

**31. `lixeira_de_pedal`: a lixeira de pedal do hospital** (objeto pequeno)
- **Onde:** o consultório, a enfermaria, a UTI, a emergência, o centro cirúrgico (a de inox), o laboratório, a farmácia interna, o posto e
  a farmácia de rua (atrás do balcão, 30%).
- **O que é:** o corpo de plástico branco (ou de inox, ou o branco de tampa vermelha), de 7 × 7 × 10 px, com a tampa abaulada e o pedal
  preto na frente, sem símbolo nem letra. Na boca, o saco branco leitoso dobrado. O gasto: a tampa aberta e presa (o pedal quebrado), o
  saco saindo, o plástico amarelado. O tombado: de lado, com o saco para fora (e, em 50%, a camada do lixo espalhado de hoje na célula da
  frente).
- **Variações:** branca; de inox; branca de tampa vermelha; com a tampa aberta e o saco; tombada.
- **Raridade:** comum nos lugares de saúde: uma por cômodo, em 50% deles.
- **Por quê:** é o objeto pequeno que está em todo canto de hospital. Repete sem parecer padrão (3 corpos e 3 estados).
- **Não existe:** as lixeiras de hoje são de rua (a de poste, as de casa das Ruínas, a caçamba; inventário 1.2 e 2.5). O cesto de papel de
  tela só está reservado (inventário 5.5).
- **Depende de:** um modelo novo; o `ONDE` dos ambientes de saúde. Se a equipe do lixo criar a lixeira de pedal da casa, esta é a variante
  dela (um desenho por objeto real).

**32. `cartaz_de_saude`: os cartazes de saúde, só de figura** (objeto pequeno)
- **Onde:** a espera do posto (2 a 4); o corredor do hospital (30% das paredes livres); a recepção; o consultório (1); a farmácia (25%).
- **O que é:** o cartaz de papel colado na parede (10 × 0,5 × 14 px, no CIMA), com um pictograma grande, sem palavra, em cores chapadas
  sobre o fundo branco ou de cor: as duas mãos com as bolhas (lavar as mãos), a seringa, o dente, o coração com a cruz, a pílula partida
  ou a maçã. A moldura fina vai na cor do posto. O gasto: desbotado do sol, rasgado num canto. Há ainda o descolado de uma ponta (curvado
  para fora) e o que sobrou (a fita e o papel rasgado).
- **Variações:** os 6 pictogramas (pela posição); desbotado; rasgado; descolado; só os restos.
- **Raridade:** ocasional: 30% das paredes livres do corredor; 2 a 4 por espera de posto.
- **Por quê:** dá cor e assunto às paredes de saúde, sem palavra. O pictograma diz o lugar.
- **Não existe:** o quadro na parede de hoje são manchas "sem desenho que se reconheça" (inventário 1.2, a 4ª leva). Não há cartaz. O metrô
  também pede cartazes (inventário 6.1): se a equipe do metrô criar o bloco do cartaz, estes são as variantes de saúde dele.
- **Depende de:** o CIMA; 6 texturas de pictograma por código.

### 2.7 O posto de saúde

**33. `posto_de_saude`: o posto de saúde, um tipo de prédio novo** (estrutura)
- **Onde:** as vilas sem hospital (num lote da cruz das ruas principais, em 70% delas); a metrópole (2 a 4, nos lotes de casa longe do
  centro); as ruínas soltas (peso 4, como a farmácia).
- **O que é:** o tipo POSTO_DE_SAUDE, a unidade básica. Tem só o térreo, 16 a 20 × 12 a 14, de reboco branco com a faixa de painel azul
  ou verde. O letreiro tem um pictograma próprio, a casinha com a cruz vermelha pequena dentro, sem letra (não é a cruz grande do hospital
  nem a verde da farmácia). Na entrada, a marquise pequena com o banco do ponto emprestado e a rampa de concreto com o corrimão de tubo (o
  POSTE deitado) ao lado dos degraus; as janelas são altas e com grade. Dentro, a ESPERA é o maior cômodo: as longarinas, o balcão de
  recepção, a TV no suporte aprovada, o bebedouro, os cartazes, a faixa-guia, as cadeiras de rodas dobradas e o carro de limpeza. Um
  corredor leva a 4 a 6 salas de 9 a 16 células: 2 ou 3 CONSULTÓRIOS; a SALA DE VACINA (a geladeira de vacinas, a mesa, a cadeira de coleta,
  a lixeira de pedal); a SALA DE CURATIVO (a maca de exame, o carrinho de curativo, o hamper); a ODONTOLOGIA (em 70%); a FARMÁCIA BÁSICA (em
  60%: o balcão, as prateleiras de remédio, o armário); 1 ou 2 banheiros. Na frente, em 20%, fica a van da saúde: a van de hoje numa
  pintura nova (branca com a faixa da cidade e a cruz pequena na porta), como o escolar é uma pintura do ônibus.
- **Variações:** inteiro; meio desabado (pelo estado do prédio); com o muro e o portão; com a van na frente; sem a odontologia; sem a
  farmácia básica.
- **Raridade:** ocasional: um por vila sem hospital, em 70% delas; 2 a 4 por metrópole.
- **Por quê:** hoje a vila pequena não tem nada de saúde além da farmácia. O posto é o "hospital da vila": pequeno, visitável, e junta
  quase toda esta lista.
- **Não existe:** não está entre os 35 tipos de prédio (inventário 3.1). O hospital só sai em 45% das vilas de raio 100 ou mais
  ([[08-cidades-e-estradas]]).
- **Depende de:** o tipo novo nas Ruínas (o `Predio.Tipo`, o desenho e as linhas da `PlantaDaVila` e da metrópole); o letreiro novo; a linha
  no `Ambiente.POR_NOME` no mesmo commit (o `InterioresTest` reprova o tipo sem linha); os ambientes ESPERA_DO_POSTO, CONSULTÓRIO,
  SALA_DE_VACINA, SALA_DE_CURATIVO, ODONTOLOGIA e FARMÁCIA_BÁSICA; a pintura nova da van e a linha no `NaFrente` do Carros.

**34. `balanca_antropometrica`: a balança antropométrica de cursores** (bloco)
- **Onde:** o consultório do posto (60%); a triagem do hospital (40%); o consultório do hospital (25%).
- **O que é:** a balança mecânica de posto. A plataforma é de aço branco com a borracha preta estriada (10 × 12 × 3 px), e a coluna de 2 px
  sobe até 28 px (A). No alto fica o braço de pesos (a régua com os dois cursores de 1 px, os traços sem número, o fiel); atrás, a haste da
  régua de altura com a paleta dobrável. O gasto: os cursores caídos, a haste torta, a plataforma enferrujada. O tombado: de lado, com a
  coluna no chão.
- **Variações:** inteira; sem a haste de altura; com os cursores caídos; tombada.
- **Raridade:** ocasional: 60% dos consultórios do posto, 40% das triagens.
- **Por quê:** a balança alta de cursores é memória de posto de saúde de qualquer brasileiro. A silhueta fininha com o braço é só dela.
- **Não existe:** a balança de farmácia de hoje é a baixinha de pé, sem coluna alta nem cursor (inventário 1.2).
- **Depende de:** o A de hoje; os ambientes CONSULTÓRIO e TRIAGEM (os itens 33 e 39).

**35. `cadeira_de_dentista`: a cadeira de dentista** (bloco)
- **Onde:** a odontologia do posto (em 70% dos postos, uma por sala; é ela que define a sala); o consultório do hospital (5%).
- **O que é:** o equipo de dois blocos (D). A cadeira é de vinil (verde-água, azul ou bege), com o encosto reclinado e o apoio de cabeça,
  sobre a base cromada. Em cima da cabeceira fica o refletor no braço articulado (a cuia de 5 px, apagada, até 26 px: pede o bloco de
  cima). Do lado, a mesinha das canetas no braço (a bandeja, com as canetas penduradas pelos fios) e a cuspideira de louça branca, seca, na
  coluna. No bloco dos pés, o mocho de rodinhas desenhado ao lado. O gasto: o vinil rasgado, o refletor pendurado torto, a cuspideira
  rachada. Não tomba.
- **Variações:** verde-água; azul; com o refletor pendurado; sem o refletor; com o vinil rasgado.
- **Raridade:** rara no mundo (uma por posto com odontologia); comum ali.
- **Por quê:** é um objeto inconfundível, numa sala que ninguém espera achar: bem longe da cara de "mais uma cama".
- **Não existe:** não há cadeira reclinável nem equipo nenhum (inventário 1.2). A cadeira de cabeleireiro é outro objeto.
- **Depende de:** o D de hoje com o bloco de cima na cabeceira (seria o primeiro D com A; se o motor não aceitar, o refletor sai e vira
  variante); o ambiente ODONTOLOGIA (o item 33).

### 2.8 As cenas, o heliponto, a regra dos setores e a ambulância nova

**36. `corredor_lotado`: o corredor lotado** (cena)
- **Onde:** o corredor de um andar de cima do hospital (o CORREDOR do item 39); na variante do térreo, a recepção.
- **O que é:** o hospital dos últimos dias. O corredor de um andar fica com os leitos encostados nas paredes (a cama hospitalar e a maca
  aprovada, alternadas), cada um com o soro ou o monitor e com os biombos de pano entre eles. Há cadeiras de rodas soltas, o corrimão
  arrancado em trechos, a papelada e os lençóis no chão (uma camada branca e verde-clara; se as roupas no chão da parte 2 entrarem, é a
  variante delas). O meio fica livre: no corredor de 2, os leitos ficam numa parede só. É o que a receita de hoje já faz em todo corredor
  de cima (a enfermaria, uma cama a cada 7 células); a cena faz disso uma coisa rara.
- **Variações:** o corredor inteiro; só o hall da escada; com os biombos; sem os biombos; a triagem do térreo (a cena reservada na parte 2,
  com as macas e as camas em fileira na recepção).
- **Raridade:** rara: 8% dos hospitais, um andar só, no máximo uma por cidade (o hospital de menor dado, a regra B5).
- **Por quê:** conta uma história sem palavra e tira a cara de padrão de hoje, em que todo corredor de cima é uma enfermaria.
- **Não existe:** hoje todo cômodo do hospital fora a recepção é enfermaria, inclusive o corredor (inventário 6.5; a seção 3 aqui). A
  triagem está reservada (inventário 5.5) e fica na recepção.
- **Depende de:** o item 39 (o corredor deixa de ser enfermaria); a maca aprovada (inventário 5.4); as cenas (`Interiores.Cena`) com o teto
  por cidade.

**37. `socorro_na_marquise`: a ambulância de ré na marquise e o socorro interrompido** (cena)
- **Onde:** a frente do hospital, debaixo da marquise das ambulâncias do desenho (quando ela existe).
- **O que é:** duas coisas. (1) Um lugar novo: 40% das ambulâncias do hospital param de ré debaixo da marquise, com a traseira a 1 bloco da
  porta do saguão. A van cabe (42 px contra os 48 de vão); a de caixa, não. (2) O socorro interrompido, em 20% das ambulâncias do hospital
  com a porta de trás aberta (no meio-fio ou na marquise). Atrás da ambulância ficam a maca aprovada no chão (de pé ou tombada de lado), a
  bolsa de resgate aberta ao lado (um bloco pequeno novo: a mochila de lona laranja ou vermelha de 8 × 6 × 5 px, com os bolsos abertos e as
  fitas pretas, vazia) e o cilindro de oxigênio de hoje, tombado. Por dentro, a maca não está (o bit novo "sem maca" na ficha da
  ambulância) e o armário de dentro está aberto (o bit "armário aberto").
- **Variações:** de ré e fechada; de ré com a porta aberta; o socorro com a maca de pé; com a maca tombada; só a bolsa e o cilindro.
- **Raridade:** a ré na marquise é ocasional (40% das ambulâncias do hospital). O socorro é raríssimo (~2 a 3% dos hospitais).
- **Por quê:** a porta do pronto-socorro ganha uma história, e a variação dos veículos conversa com a decoração (o item 7 do pedido de
  variação do dono).
- **Não existe:** a ambulância fica no meio-fio da fachada (30%, com a porta de trás aberta em 35%; [[09-os-carros]], o NaFrente). A
  marquise é só desenho (inventário 2.15), e a carga espalhada é de malas, tambores, pallets e lixo (inventário 4.3). Por dentro, a maca,
  o banco e o armário são sempre os mesmos (`lab/veiculos/ambulancia.py`).
- **Depende de:** o `NaFrente` (o lugar na marquise, lendo o desenho); os 2 grupos novos no `ambulancia.py` (a maca e o armário como
  acessórios); um tipo novo de mancha no contrato `Carga.manchasPerto` (o socorro); a maca aprovada; o bloco da bolsa de resgate.

**38. `heliponto_completo`: o heliponto completo do hospital** (estrutura)
- **Onde:** a laje dos hospitais com o heliponto pintado (3 ou mais andares e a laje grande: quase todo hospital de metrópole).
- **O que é:** o heliponto ganha o que um heliponto de verdade tem: a biruta do aeroporto num mastro na quina da laje (emprestada, inteira,
  rasgada ou sem o pano; 70%) e as luzes de borda (a `luz_de_pista`, apagada, inteira ou quebrada) nos cantos e no meio dos lados do
  quadrado amarelo (60%); em 30%, a tela em volta (o alambrado). A raríssima é o helicóptero de resgate pousado, branco com a faixa da
  cidade e a cruz vermelha nas portas, sem número: inteiro, ou tombado com o rotor partido. O helicóptero de hoje é o médio militar (12,7 m
  com a cauda, rotor de 14 m) e só cabe onde a laje deixa 14 × 4 blocos livres. O melhor é um tipo novo, o helicóptero leve (uns 10 m, de
  patins), que também serviria às bases.
- **Variações:** só a biruta; a biruta e as luzes; com a tela; a biruta caída (o mastro deitado); o helicóptero pousado; o helicóptero
  tombado com o rotor partido.
- **Raridade:** a biruta e as luzes são ocasionais (60 a 70% dos helipontos). O helicóptero é raríssimo (1 em 15 helipontos).
- **Por quê:** quem sobe a escada até a laje acha um lugar completo, e às vezes a grande surpresa.
- **Não existe:** o heliponto do hospital é só a pintura, o H e a borda (inventário 2.15). A biruta e a luz de pista só existem no
  aeroporto e nas pistas de terra (inventário 2.10; [[12-os-aeroportos]]); o helicóptero, só nas bases (inventário 4.1).
- **Depende de:** o desenho do hospital (Ruínas) pondo os blocos do aeroporto (o mesmo mod); a pintura nova do helicóptero (ou o tipo leve)
  e um lugar novo no Carros (a laje do hospital, lendo o `Predio`, como o `NaFrente` lê a fachada).

**39. `setores_do_hospital`: os setores do hospital** (capacidade)
- **Onde:** todo HOSPITAL (nas vilas, nas metrópoles e nas ruínas soltas).
- **O que é:** a regra que dá a cada cômodo o seu setor. Hoje, o maior do térreo é a recepção e todo o resto é enfermaria. A regra decide
  pelo andar e pela distância à escada e ao saguão (o `Comodos.distancia` da 4ª leva), com o sal das caras e a ordem embaralhada pela
  semente:
  - **em cada andar de cima**, a sala grande (o corredor, o hall da escada e as 2 primeiras salas, que se emendam a eles) vira o CORREDOR:
    o posto de enfermagem no hall (o balcão com o porta-prontuários e a giratória), uma espera curta (2 a 4 longarinas), as cadeiras de
    rodas dobradas, a maca aprovada encostada, o carro de medicação, o carro de limpeza, o hamper, a faixa-guia, o corrimão, os cartazes e
    o lavabo ao lado da porta do centro cirúrgico;
  - **no térreo**, as 2 salas mais perto do saguão viram a SALA DE EMERGÊNCIA (a TRIAGEM); depois vêm o RAIO-X (60% dos hospitais), o
    LABORATÓRIO (50%), a FARMÁCIA INTERNA (60%), 2 a 4 CONSULTÓRIOS, a LAVANDERIA (35%, numa sala do fundo) e o NECROTÉRIO (25%, a sala mais
    longe do saguão);
  - **no 1º andar**, o CENTRO CIRÚRGICO (uma sala nos hospitais de 4 ou mais andares, em 50% dos de 3) e a UTI (as 1 a 3 salas vizinhas);
  - **o resto** é ENFERMARIA, como hoje, mais a régua, a cortina, o hamper e a lixeira; 15% das salas de cima viram CONSULTÓRIO.
- **Variações:** começar pela ponta do saguão ou pela do fundo; o hospital pequeno (3 andares) sem centro cirúrgico; o destruído (os
  setores do térreo só onde o cômodo sobrou).
- **Raridade:** vale em todo hospital (é a regra); cada setor tem a sua chance (acima).
- **Por quê:** o dono não viu o hospital nas pranchas. Hoje ele é uma recepção e dezenas de quartos iguais; com os setores, cada porta
  abre numa sala diferente.
- **Não existe:** o inventário 6.1 e 6.5: "todo outro cômodo, em todos os andares, é enfermaria". Os ambientes CONSULTORIO e
  CENTRO_CIRURGICO estão só reservados (inventário 5.5).
- **Depende de:** os ambientes novos no fim do enum `Ambiente` (CORREDOR_DO_HOSPITAL, TRIAGEM, CONSULTORIO, RAIO_X, LABORATORIO,
  FARMACIA_INTERNA, CENTRO_CIRURGICO, UTI, LAVANDERIA_HOSPITALAR, NECROTERIO); as receitas no `Interiores`; o `InterioresTest` medindo as
  taxas; os itens desta lista.

**40. `ambulancia_de_caixa`: a ambulância de caixa (a UTI móvel)** (veículo)
- **Onde:** a frente do hospital (35% das ambulâncias do hospital da metrópole; 10% na vila); as ruas (30% das ambulâncias da Mistura). Há
  ainda a do resgate dos bombeiros, se a equipe dos bombeiros quiser.
- **O que é:** o tipo novo AMBULANCIA_DE_CAIXA. Na frente, a cabine baixa de caminhão leve (30 px de largura, 32 de alto); atrás, o módulo
  quadrado, mais largo e mais alto que ela (36 × 46 px, os cantos retos com o friso); são 100 px de comprimento (6,2 m na escala 0,9 da
  frota). É branca (os 3 brancos da ambulância de hoje), com a faixa da cidade embaixo e no alto e a cruz vermelha de 14 px nos lados do
  módulo e de 16 no teto. Tem a barra do giroflex no alto da frente do módulo, as luzes das quinas de trás, 2 armários de fora de cada lado
  (as portinhas com a veneziana), a porta lateral de correr com a janelinha (do lado direito), as 2 folhas de trás (as duas abrem) e o
  degrau de trás. Pela porta aberta se vê o de dentro: a maca no meio, o banco do lado, a poltrona do socorrista na cabeceira, os armários
  de porta transparente, o cilindro verde preso e o trilho do soro no teto. A ferrugem, os amassados nas 5 zonas e as poses são os de
  sempre.
- **Variações:** as folhas de trás fechadas ou abertas; a porta de correr aberta; 1 a 3 armários de fora abertos; com ou sem o giroflex
  (80%); a do resgate dos bombeiros (vermelha com a faixa branca e a cruz vermelha num quadrado branco).
- **Raridade:** ocasional entre as ambulâncias (35% das do hospital da metrópole); rara no mundo (as ambulâncias são 0,6% da Mistura).
- **Por quê:** o dono pediu "tipos novos" de veículo ([[veiculos-do-dono]]). A ambulância de caixa é a outra forma que todo mundo
  conhece: de silhueta quadrada, bem diferente da van de teto alto.
- **Não existe:** a ambulância de hoje é o furgão de teto alto (`lab/veiculos/ambulancia.py`: 88 × 32 × 40 px, uma folha de trás, sem porta
  lateral nem armário de fora). Os 103 tipos não têm outra (inventário 4.1).
- **Depende de:** o modelo novo em `lab/veiculos/` (o molde da ambulância e do caminhão-baú); o tipo no fim do `TipoDeCarro`; os pesos na
  Mistura e no NaFrente. Não cabe debaixo da marquise (50 px contra 48).

## 3. Para o dono decidir (a trava de coerência e as perguntas)

1. **A farmácia de 2 andares, uma divergência entre o desenho e a decoração.** O comentário de `Estabelecimentos.lojinha` (vale para a
   loja, a farmácia e a conveniência) diz que, "com 2 andares, a casa de cima tem janelas e a escada". A decoração faz o andar de cima da
   LOJA e do POSTO virar a casa do dono. Já o da FARMÁCIA (35% delas têm 2 andares) cai no `default` do `Interiores.ambientes` e recebe de
   novo a receita da farmácia: o balcão, as prateleiras e a espera no andar de cima. O que vale para o andar de cima: a casa do
   farmacêutico (como na loja), o estoque da farmácia (as caixas, a prateleira porta-pallet, a geladeira de vacinas) ou a farmácia de novo?
   Não mexi em nada.
2. **O corredor dos andares de cima do hospital** (pela leitura do código, sem rodar nada). No desenho (`Estabelecimentos.hospital`), as
   paredes do corredor começam em bx0 + 4 e as divisórias dos quartos em bx0 + 8. Assim, o corredor, o hall da escada e as 2 primeiras
   salas de cada lado formam um cômodo só por andar (~60 a 100 células), que vira ENFERMARIA: com uma cama a cada 7 células, são ~9 a 14
   leitos encostados no corredor. Não diverge do doc 14 ("o resto, os quartos"), mas é uma cara de padrão. O item 39 faz desse cômodo um
   corredor, e o item 36 guarda a imagem como cena rara. Fica a conferir na prévia `decoracao_hospital_quartos` quando a máquina estiver
   livre.
3. **As perguntas sensíveis.** Sobre a ambulância, o dono disse (07/10/2026, `lab/veiculos/ambulancia.py`): "estamos tratando de um jogo
   quadrado para crianças". Por isso pergunto: o necrotério entra, mesmo sem corpo (o item 30)? E os filmes de raio-x com os ossos (o item
   21)? Se a resposta for não, o necrotério sai do item 39 e o negatoscópio fica vazio ou com o filme escuro, sem forma.
4. **O que deixei de fora de propósito.** O berço do berçário, porque a pergunta 14 do plano da variação (o berço vazio) está em aberto.
   Também ficaram fora o sangue, a seringa no chão, o corpo, o que acende e o líquido: o soro, o umidificador, a cuspideira, o lavabo, a
   lavadora e o balde estão sempre secos e vazios.

## 4. A reserva (não conta entre as 40: o que ficou fora do corte, se o juiz precisar de mais)

- `totem_de_senha` com o `painel_de_senhas`: o totem de pé com o botão e o rolo de papel, e o painel preto de pontinhos apagados acima do
  balcão (na recepção, no posto e na agência).
- `poltrona_de_acompanhante`: a poltrona de vinil reclinável do quarto, com o descanso de pés.
- `andador_e_muletas`: o andador de alumínio e o par de muletas encostado (na enfermaria e no corredor).
- `coletor_de_remedios`: a caixinha verde e branca de descarte, com a fenda, na porta da farmácia.
- `caixa_de_perfurocortantes`: a caixa amarela de papelão no suporte da parede.
- `caixa_de_primeiros_socorros`: reservada na parte 2 (B): a branca de cruz vermelha e a verde de cruz branca, aberta e vazia.
- `estante_de_caixas_bin`: a estante de aço com as caixas plásticas de cor da farmácia interna (encosta na "estante de peças" reservada).
- `calandra`: a passadeira de rolo da lavanderia do hospital (D).
- `espelho_convexo`: o espelho redondo do canto do teto da farmácia (pede o TETO na parede).
- `mesa_de_necroterio`: a mesa de inox comprida (D); depende da pergunta 3.
- `tomografo`: o anel do tomógrafo com a mesa, no hospital grande (pede um móvel de 2 × 2).
- A prateleira de parede com os lençóis dobrados (a rouparia, uma variante) e a caixa térmica de vacina (a azul de tampa branca, vazia).

Vizinhos: [[inventario]] · [[01-capitulo-1-ambientacao]] · [[14-a-decoracao]] · [[09-os-carros]] · [[08-cidades-e-estradas]] ·
[[12-os-aeroportos]]   Origem: [[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] · [[sem-mobs-comuns]] ·
[[veiculos-do-dono]] · [[props-junto-dos-veiculos]]
