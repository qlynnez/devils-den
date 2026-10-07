---
title: O metrô — o mod Ruínas (M4A1c): quem tem, a rede debaixo das avenidas, o perfil, as estações, a baldeação, os acessos, o estrago e os blocos
atualizado: 07/10/2026
cobre: mods/ruinas (cidade/PlantaDoMetro; estrada/Envelope, PlanoDoMetro, ObrasDoMetro; BlocosDoMetro; bloco/Azulejo, Aduela, LuminariaDeTeto; o metrô e as reservas da PlantaDaMetropole; o passo do metrô no Estrada.place; o afundamento nas reservas da Sinalizacao.daMetropole), os testes PlantaDoMetroTest, EnvelopeTest, PlanoDoMetroTest e PreviaDoMetroTest, lab/gera_metro.py, "o metro" em lab/gera_texturas.py, os comandos metro ir e metro contar (IrNoMetro) e o metrô no mapa da planta (MapaPlanta) do devilsden_dev
---
# O metrô (mod Ruínas, M4A1c)

## O que é

O metrô subterrâneo das metrópoles grandes, a parte M4A1c da fase dos outros meios de transporte ([[transportes-m4a1]];
o texto fiel em [[../design/01-capitulo-1-ambientacao]], "O M4A1"). O dono, 06/10/2026: "Metrôs: exclusivos das maiores
cidades; nas cidades pequenas, não. Nas grandes cidades, os metrôs interligarão a cidade de forma subterrânea." E a
decisão D3, 07/10/2026 ([[respostas-do-ajuste-m4a]]): "Apenas as maiores metrópoles terão metrô e estação; as menores
ficarão sem." Vale também a D1 (a bitola): "Deixe o trilho com 3 blocos de largura, criando um bloco único para ele." O
metrô usa a mesma via da ferrovia ([[10-a-ferrovia]]): o bloco dono TRILHO, o LASTRO em camadas e o PARA_CHOQUE, na
mesma bitola larga.

**O que existe hoje (07/10/2026): a conta, os blocos, a arte e a construção no chunk, visto no jogo** (as fotos em
`docs/design/fotos/m4a1c/`, mundo teste_m4i; o dono aprovou o corte em raio 465, o tamanho da rede e a escada atrás
da calçada em 07/10/2026, [[metro-e-aeroportos-aprovados]]). A metrópole de
raio 465 ou mais (38% delas) tem de 1 a 3 linhas debaixo das avenidas, com as estações, as baldeações, os acessos nos lotes
reservados e o estrago. As fotos são da rodada de integração, pelo integrador (`/dd metro ir` e `/dd metro contar`,
[[05-ferramentas-de-teste]]). Os vagões ficam para a integração (o mod Carros, outra parte do M4A1): aqui há só o gancho
(abaixo, "Para as próximas rodadas"). A "superfície" do estudo (o metrô saindo do túnel até um pátio fora da cidade) não
foi feita: o dono não pediu.

Todo o "decay" do pedido ("Todas as estruturas devem apresentar efeitos de decadência e destruição"): o túnel cortado
pelo desabamento, o monte de entulho, o afundamento que abre a pista, o trilho arrancado, os cabos levados, as luminárias
que faltam ou pendem, o azulejo rachado, a ponta da estação que caiu, a escada entulhada e a areia nos degraus, a
cobertura do acesso sem teto, caída ou sumida, e o totem caído. Sem luz: não há energia. O resto é proposta do agente, com
os números medidos abaixo, para o dono julgar pelas fotos ([[nada-com-cara-de-padrao]]: cada detalhe com chance).

## A porta: a pergunta e onde está a resposta

| se a pergunta é… | vá para |
|---|---|
| esta metrópole tem metrô? quantas linhas, onde ficam as estações e os acessos? | PlantaDoMetro (a conta, feita dentro da planta da metrópole), e a seção "A rede" |
| a que altura passa o trilho? por que a estação é plana? | PlantaDoMetro (o perfil) e Envelope, na seção "O perfil" |
| o que vai em cada coluna do chunk (a vala, o tubo, a estação, a escada)? | PlanoDoMetro (a conta) e ObrasDoMetro (o mundo), na seção "As seções" |
| por que nenhum prédio fica em cima da escada do acesso? | as reservas da PlantaDaMetropole (o cabe dos lotes), na seção "Os acessos" |
| por que os carros não ficam em cima do buraco da pista? | o afundamento nas reservas da Sinalizacao.daMetropole |
| quais são os blocos novos e de onde vem a arte? | a tabela "Os blocos", `lab/gera_texturas.py` ("o metro") e `lab/gera_metro.py` |
| como fotografar e contar o metrô? | `/dd metro ir` e `/dd metro contar` ([[05-ferramentas-de-teste]]); o mapa do `/dd planta` |
| como ver os cortes sem abrir o jogo? | o PreviaDoMetroTest (os PNG na pasta da variável `DEVILSDEN_PREVIAS`) |
| onde os vagões do metrô vão entrar? | a seção "Para as próximas rodadas" |

## Como funciona

### Quem tem metrô
- A metrópole de raio `RAIO_MINIMO` (465) ou mais. O raio é sorteado de 380 a 520, então ~37% das metrópoles (38,3%
  medido). As menores ficam sem metrô e sem estação (D3). As do aeroporto (os 20% maiores) ficam todas dentro.
- O metrô é feito na planta da metrópole (`PlantaDoMetro.de(...)`, chamado pela PlantaDaMetropole) **depois dos quarteirões
  inteiros e antes dos lotes**: os lotes desviam dos acessos (as reservas). A planta guarda o metrô (`planta.metro()`, null
  na metrópole pequena) e as reservas (`reservas()`).
- O metrô não mede o chão cru nenhuma vez: a altura do asfalto de cada avenida sai da planta (`alturaNaLinha()`), e o chão
  dos lotes dos acessos, do chão aplainado (`chaoDaPlanta()`).

### A rede (as linhas)
- **Quantas:** 1 linha; 2 com a chance 0,3 + 0,7·(raio − 465)/40 (todas a partir de 505); 3 com metade disso entre 490 e
  520. Medido em 48 cidades de raio 465 a 520: 1 linha em 11, 2 em 33, 3 em 4.
- **Quais:** sempre debaixo de uma AVENIDA (a linha do centro e cada terceira linha da grade). A linha 1 fica debaixo da
  avenida do centro em 75% (passa debaixo da praça) e numa a 3 linhas dela no resto; a 2ª é a perpendicular, a do centro
  (a cruz) em 60%; a 3ª é paralela a uma das duas, a 3 ou 6 linhas, e cruza alguma perpendicular.
- **As pontas:** a do centro vai até raio − 48; as outras, até a ponta da avenida menos 24, dentro de raio − 32. Em 30% das
  pontas, a linha acaba antes, numa esquina entre 45% e 80% dela (depois dos cruzamentos).
- **A classe:** as linhas do eixo da linha 1 são RASAS (a vala de teto reto); as do outro eixo, FUNDAS (os dois tubos em
  arco). Linhas paralelas nunca se cruzam, e as perpendiculares sempre têm classes diferentes: a funda passa por baixo.
  Com 1 linha só, ela é funda em 30%.
- **A cor:** uma permutação de vermelho, azul, verde e amarelo (os PAINEL das fachadas): a faixa da parede e o totem.
- **Os dormentes:** de concreto em 80% das linhas, de madeira no resto.

### As estações
- **Onde:** a da praça (na linha do centro), uma em cada cruzamento (a baldeação), as do meio entre duas obrigatórias mais
  longe que 3 quarteirões, e para fora, a cada 2, 2,5 ou 3 quarteirões, enquanto a caixa e o rabicho cabem. Sempre numa
  esquina ou no meio da quadra; nunca a menos de 64 blocos de outra.
- **A caixa:** 49 blocos ao longo da linha (`MEIA_CAIXA` = 24 de cada lado) por 17 de largura (até a coluna 8 de cada lado,
  ainda debaixo da avenida: o lote começa na 9). A linha acaba 32 blocos depois da última caixa (o rabicho), no
  para-choque, com a parede de fundo.
- **Os tipos:** na rasa, as plataformas de lado; na funda, a ilha no meio e o mezanino em cima; na baldeação, a funda sem
  mezanino, com o teto encostado na laje de fundo da rasa.
- **Cada detalhe com a sua chance** (por estação): os pilares no meio (70%) ou as vigas no teto (30%); os bancos (60%); a
  bilheteria no mezanino (70%); a linha de catracas (50%); a faixa da cor (85%, com falhas); a ponta que caiu (12%, de 8 a
  14 blocos, menos na praça); o azulejo da cidade (branco, creme ou cinza: por cidade).
- **A estação sem acesso** é recusada (vira túnel), menos a baldeação (chega-se pela outra linha).

### O perfil (a cota do trilho)
- **A cota** é o topo do lastro (a regra da ferrovia), em px de 2 em 2: o TRILHO no nível 0 a 7 do bloco, o lastro dos lados
  em camadas. O alvo é 10 blocos abaixo do asfalto na rasa e 18 na funda (h = o bloco do asfalto da avenida ali).
- **As faixas:** no túnel, de h − 22 a h − 9 na rasa (o teto em Y + 7 a 2 ou mais abaixo do asfalto) e de h − 30 a h − 17
  na funda; na estação, de h − 15 a h − 9 na rasa e de h − 23 a h − 18 na funda (o teto do mezanino em Y + 15, a 3 ou mais
  abaixo do asfalto).
- **A estação é plana**, de meio em meio bloco (o topo múltiplo de 8 px: a plataforma, 1,5 acima, fica no meio bloco ou no
  bloco inteiro); o **túnel sobe até 1 em 8** (`SUBIDA`; 2 px por bloco) e recupera o que a estação plana perdeu na avenida
  em rampa (as ruas sobem até 1 em 12).
- **O Envelope** (O(n), a conta do estudo): a envoltória aperta as faixas pela subida, numa ida e numa volta; o limitador
  acha o perfil mais perto do alvo dentro delas. As estações entram uma a uma como pinos (na funda, as baldeações primeiro,
  depois a da praça, depois as outras do centro para fora); a que não cabe tenta meio quarteirão para cada lado e, se não
  der, é recusada (a obrigatória, só recusada).
- **A funda debaixo da rasa:** nas fileiras a até 9 da esquina, o topo da funda (Y + 7) fica 3 ou mais abaixo da cota da
  rasa (a laje de fundo dela em Y − 2): `⌊cota da rasa⌋ − 10`. Na baldeação, a funda fica presa nesse valor na caixa
  inteira. A caixa funda com o mezanino nunca fica a menos de uma caixa de um cruzamento.

### As seções, bloco a bloco
l é a coluna a partir do eixo da avenida (o eixo passa no meio do bloco); Y é o bloco do topo do lastro.
- **A vala da rasa** (de −5 a 5): a laje de fundo em Y − 2; as duas vias com o eixo em ±2 (a coroa de 3 colunas: o lastro
  cheio em Y − 1, o TRILHO no dono, o lastro em camadas nas vizinhas; a coluna 0 também de lastro); a passarela em ±4, na
  altura do piso do vagão (a cota mais 1,5, de meio em meio bloco); as paredes em ±5; o ar de Y a Y + 5; o teto de Y + 6 a
  Y + 7 (rachado pelo ruído), com a mísula (a escada de concreto de cabeça para baixo) em ±4 e os cabos (o POSTE deitado ao
  longo da linha) em Y + 4. A luminária velha (a do poste) a cada 16 blocos, alternando o lado.
- **A estação da rasa** (de −8 a 8): as plataformas de 4 a 7, com a BORDA_DA_PLATAFORMA amarela em 4 e a calçada no resto;
  o vagão (de 0,55 a 3,45 do eixo, na bitola larga) passa a 0,05 da borda. A parede em ±8: o azulejo de Y + 2 a Y + 5, a
  faixa da cor em Y + 4 e a PLACA_DO_METRO a cada 12. As luminárias de teto em ±5, a cada 4. Os bancos encostados na parede.
  Na estação sem pilares, a viga de metal de través a cada 8: pendurada em Y + 5 por cima das plataformas e encaixada no
  teto (Y + 6) por cima das vias, para o vagão passar; a luminária de teto pula a fileira dela (⛑ 07/10/2026, a revisão: a
  viga inteira em Y + 5 batia no trem mais alto, e a luminária tomava o lugar de um pedaço dela). Nas fileiras das pontas
  da caixa, a parede do fim (só a vala continua).
- **O tubo da funda** (de −7 a 7): a ADUELA em volta; o arco de cada tubo (o ar até Y + 6 na coluna do trilho, ±4; até Y + 5
  em ±3 e ±5, com a mísula em Y + 6; até Y + 4 em ±2 e ±6, com a mísula em Y + 5); a parede do meio de concreto (de −1 a 1),
  com a passagem de emergência a cada 64 blocos; a passarela e os cabos em ±6.
- **A estação da funda** (de −8 a 8, até Y + 15): a ilha de −2 a 2 (a borda amarela em ±2), as vias em ±4, a prateleira em
  ±6 e o azulejo em ±7; o salão até Y + 7; o **mezanino** com a laje em Y + 8 e Y + 9 (o piso de calçada em cima), o vão de
  Y + 10 a Y + 13 e o teto em Y + 14 e Y + 15, as paredes de azulejo em ±8. As duas escadas do mezanino para a ilha (3 de
  largura, no meio da ilha) descem para o centro da caixa, de 6 a 14 blocos dele, furando a laje, com a grade em volta da
  abertura. No mezanino, as catracas (a grade com os vãos) a 17 do centro, a bilheteria (o balcão, o vidro sujo ou quebrado
  e o teto baixo) numa ponta, os bancos e a placa grande.
- **A baldeação** (a rasa em cima da funda, na esquina): da plataforma da rasa, pela parede dela (as colunas −1 a 1 da
  funda, na coluna 8 da rasa), duas escadas descem para fora, 10 ou 11 degraus, até a ilha da funda, de 9 a 19 blocos da
  esquina. O poço tem a casca de concreto em cima do teto da funda, e o vão da escada fura o teto dela.

### Os acessos
- **Onde:** num lote reservado logo depois da calçada da avenida (as colunas 9 a 13 a partir do eixo; a calçada da avenida
  tem só 2 blocos), com o patamar de baixo dentro da plataforma (ou do mezanino) e a escada subindo ao longo do lote; ou,
  na estação debaixo da praça, dentro da praça (as colunas 4 a 8, as fileiras 1 a 15: os enfeites dela ficam de fora), a
  escada descendo pelo teto da estação.
- **Quantos:** na estação do meio da quadra, 1 (30%) ou 2 (70%), um de cada lado, o lote deslizando ao longo da caixa até
  caber; na baldeação de fora da praça, 2 a 4 (os 4 cantos da esquina); na praça, 2 a 4. Medido: 14,7 acessos por cidade
  (1,66 por estação), 13% deles na praça.
- **A escada:** o patamar de baixo (3 fileiras), os degraus de concreto (um patamar de 2 a cada 6 degraus na avenida, rente
  ao topo do degrau de antes), 3 de pé-direito, o teto enquanto cabe debaixo do chão; depois, aberta para o céu, com a grade
  em cima das paredes e de través onde o teto acaba. Na avenida, a passagem atravessa a parede da estação (a coluna 8) e a
  do lote (a 9). O patamar de cima, calçado e plano na altura do último degrau. O último degrau fica no chão aplainado do
  lote, no meio dele: os degraus são `chão − ⌊piso⌋ + 1` (de 8 a 16, quase todos 8 a 11). O chão do lote varia de 1 de uma
  coluna para outra: onde ele fica abaixo do degrau, o concreto embaixo, e o céu só se abre em cima do degrau (⛑ 07/10/2026,
  a revisão: o patamar do meio ficava 1 bloco alto, o patamar de cima seguia o chão de cada coluna e a limpeza do céu
  apagava o degrau de cima onde o chão do lado era mais baixo; nos três, um ressalto de 1 bloco sem escada).
- **A cobertura** (o estilo, por cidade: as vigas de metal e a chapa enferrujada, ou o concreto e a laje): inteira 30%, sem
  teto (só os pilares) 25%, caída (o teto deitado no patamar de cima) 20%, sumida (os tocos) 25%. Vai do primeiro degrau
  aberto até uma fileira antes do totem: na avenida, as 2 primeiras do patamar de cima; na praça, até o último degrau (⛑
  07/10/2026, a revisão: na praça, o pilar do canto e o totem caíam na mesma coluna).
- **O totem** (70%): o poste, o painel da cor (as duas cores na baldeação) e a placa do metrô com o símbolo, virada para a
  avenida; caído no chão em 25% deles.
- **O estrago da escada:** entulhada até o teto na metade de baixo (20%: o acesso fechado), o entulho espalhado nos degraus
  (30%), a areia (ou o cascalho) do bioma nos 2 degraus de cima nos pisos de areia e de cascalho (60%).
- **A reserva:** o lote do acesso entra nas reservas da planta, e nenhum lote encosta nele (folga 1). O acesso só nasce onde
  o lote cabe pela regra dos lotes (o círculo, a praça, os prédios já postos, as ruas com a calçada e as rodovias), longe das
  outras reservas, e a 26 ou mais da borda do círculo (ali o chão aplainado é puro).

### O estrago
| o quê | regra (proposta do agente) |
|---|---|
| o desabamento | a cada 96 blocos de linha, a chance 0,12 + 0,3·(0,65 − estado da cidade); de 6 a 14 blocos; longe das caixas (8), das pontas e dos cruzamentos (o lugar escorrega pela janela até caber) |
| CORTADO | (rasa 35%, funda 55%) o entulho enche o vão até o teto, em cone nas pontas; o teto vira entulho e concreto rachado (a terra de cima continua apoiada); o vergalhão pendurado nas fileiras de fora |
| MONTE | (rasa 35%, funda 45%) o monte até Y + 3 (dá para passar), o teto rachado |
| AFUNDAMENTO | (só na rasa, 30%, no meio da quadra: 13 ou mais de toda rua que cruza) o funil do teto do túnel até o topo da pista, raio 1 embaixo e 2 em cima (mais largo em cima: a areia do aterro fica apoiada), a 3,5 do eixo, dentro das faixas de rolamento; o entulho em cone no túnel e no funil, até 3 ou 4 abaixo do asfalto |
| o trilho arrancado | a cada 64 blocos, 12% de um pedaço de 6 a 20: sobram os dormentes (60%) ou só o lastro |
| os cabos | levados onde o ruído é baixo (mais na cidade mais destruída) |
| as luminárias | faltam, pendem por uma ponta ou caíram no chão (só no piso inteiro), pelo dado de cada uma e o estado da cidade |
| o azulejo e o teto | rachados pelo dado de cada bloco |
| a ponta da estação | (12%) o entulho em rampa até o teto do salão (Y + 5 na rasa e na baldeação funda, Y + 7 na funda com o mezanino) contra a parede do fim, o teto rachado, o vergalhão |

- **O carro e o buraco:** a Sinalizacao da metrópole põe o afundamento nas reservas da avenida (`metro().afundamentos()`):
  a Frota desvia dele como desvia do mobiliário. Nada muda no mod Carros.
- **Nada solto** ([[../aprendizados/o-que-ficou-solto-desaba]]): o entulho fica no piso ou apoiado; o desabamento nunca
  abre o teto debaixo da terra, menos o afundamento (o funil). Não há água nem lava debaixo da terra ([[agua-nao-gerada]]).

### A construção no chunk (PlanoDoMetro, ObrasDoMetro)
- **A ordem no chunk** (`Estrada.place`): Terraplenagem → as rodovias → os trilhos → os postes → Construcao → Mobiliario →
  **o metrô** (`ObrasDoMetro.construir(...)`) → DEPOIS (os carros). Chamado do Estrada, e não por um gancho DEPOIS: o Fabric
  não garante a ordem dos mods. O afundamento abre a pista pronta.
- **O plano do chunk** é conta pura (`PlanoDoMetro.doChunk(...)`): para cada coluna, as faixas (de y0 a y1, o material e a
  variante) em três camadas: as cascas, os vãos (o vão vence a casca: é assim que a escada fura a parede e a baldeação fura o
  teto) e as peças. Os elementos vêm sempre na mesma ordem: as linhas (a seção de cada fileira), as baldeações, os acessos,
  os desabamentos e as pontas caídas.
- **O mundo** só é lido na própria coluna: o bioma (o aterro, a areia) e o ar debaixo da laje de fundo (a caverna do
  gerador: o aterro do bioma até 12 blocos). O `LIMPAR_ACIMA` (a escada aberta, o funil) é o `Estrada.limparAcima(...)`.
- **Nenhum prédio é cavado:** a Construcao só enche do chão até o piso; o metrô fica debaixo da avenida e da praça (até a
  coluna 8), e o que sobe à superfície fica no lote reservado, na praça ou nas faixas de rolamento (o afundamento).

### Os sorteios
Tudo sai da semente da metrópole misturada com o sal do metrô, nos canais 1200 a 1299 (o plano do M4A1, §3.1): 1200 a
1213 a rede, 1220 a 1228 os acessos, 1240 a 1249 as estações, 1260 a 1268 o estrago, 1280 a 1290 os ruídos e os dados de
coluna. A tabela `CANAIS` e o teste conferem que nenhum se repete nem sai da faixa.

### Os blocos e a arte
| id | classe | estados | o que é |
|---|---|---|---|
| `azulejo` | Azulejo | cor (branco, creme, cinza) × rachado | o ladrilho de metrô (7 × 3 px em fiada corrida), o rejunte, o brilho do esmalte, a sujeira; rachado: a peça caída mostra o reboco |
| `aduela` | Aduela | rachada | o segmento pré-moldado do tubo: as juntas desencontradas, os nichos dos parafusos, a infiltração |
| `laje_de_concreto` | SlabBlock | a laje (a dupla é o concreto); a mesma do cais do terminal (M4A1b): registrada uma vez só, nos `BlocosRuinas` (o `BlocosDoMetro.LAJE_DE_CONCRETO` aponta para ela), e escrita pelo `lab/gera_galpoes.py` | a passarela, o teto de concreto da cobertura |
| `borda_da_plataforma` | SlabBlock | a laje (a dupla, o bloco cheio) | o piso tátil amarelo de alerta, os botões (sem palavra) |
| `luminaria_de_teto` | LuminariaDeTeto | eixo (x, z) × estado (inteira, pendurada, caída) | a calha fluorescente apagada; sem colisão |
| `placa_do_metro` | Letreiro | facing | o símbolo nas duas faces: a frente de um trem (o contorno claro, a janela larga escura, os dois faróis) em fundo azul, sem letra |

- Registrados à parte, em BlocosDoMetro (iniciado depois dos BlocosRuinas), para a mudança ficar num lugar só.
- **As texturas** (`lab/gera_texturas.py`, "o metro", sementes 9701 a 9709; livres: 9705, 9706 e de 9710 em diante): conferidas
  na prévia 3×3 ampliada e a placa em 2×2 ([[../aprendizados/o-icone-pequeno-engana]]); duas correções da prévia: o azulejo
  rachado com duas peças caídas em fiadas vizinhas fazia uma "barra" diagonal repetida (agora uma peça), e a junta das
  aduelas inteira no meio fazia um quadriculado de ladrilho (agora desencontrada).
- **Os JSON** saem do `python lab/gera_metro.py`, com a conferência no fim (cada estado casa com uma chave só, os modelos, os
  ângulos, as texturas e os itens existem). A luminária pendurada gira 22,5° em volta de z na ponta colada no teto (a regra
  da mão direita do FaceBakery, conferida no código do 1.20.1).
- Os reaproveitados: o TRILHO, o LASTRO e o PARA_CHOQUE da ferrovia; o concreto, o rachado, o entulho e a laje dele, o
  vergalhão, a viga de metal, a chapa e a grade enferrujadas, o vidro sujo e o quebrado, os painéis das cores, a escada de
  concreto (os degraus, as mísulas, os bancos), a calçada e a laje dela, o poste (os cabos, o totem) e a luminária velha.

### Para as próximas rodadas
- **Os vagões do metrô** (a integração; o modelo é do mod Carros, outra parte do M4A1, e o TipoDeCarro não ganhou o tipo
  agora): as consultas puras já existem. `planta.metro()` dá o metrô da metrópole (o `metropolesPerto()` do Rodovias acha as
  plantas de um retângulo); nele, as linhas (o eixo, a classe, a cor, de 'de' a 'ate', e `cotaEm()` e `pisoDoVagao()` de cada
  fileira, o piso do vagão pela regra dos trens da ferrovia) e as estações (o centro, o topo, a baldeação), os
  desabamentos (o cortado, onde o vagão bate no entulho) e o trilho arrancado (`arrancadoEm()`).
- **O vão do vagão** (conferido no código em 07/10/2026): a faixa do vagão é ±1,45 do eixo de cada via, de 0,55 a 3,45 do
  eixo da avenida na rasa (as vias em ±2) e de 2,55 a 5,45 na funda (as vias em ±4). Por cima dela, nada de bloco cheio
  abaixo de Y + 6,0: na rasa, o ar vai até Y + 5 (o teto em Y + 6), a viga das estações sem pilares fica encaixada no teto
  por cima das vias e a luminária velha do túnel (em ±3, a cada 16, alternando o lado) é só a caixa de Y + 5,69 a Y + 6; na
  funda, o ar vai até Y + 5 em ±3 e ±5 (a mísula em Y + 6) e até Y + 6 em ±4, com a luminária velha em Y + 6 a cada 32 de
  cada tubo (a caixa de Y + 6,69 a Y + 7); na estação funda com o mezanino, até Y + 7. O trem mais alto do M4A1b (a
  locomotiva, 68 px de corpo, [[09-os-carros]]) em cima do trilho de 3 px, na cota mais alta (Y + 7/8), chega a ~Y + 5,3:
  cabe. O vagão do metrô que vier tem de caber em 4,8 blocos acima da cota (a luminária do túnel raso, na cota mais alta) e
  em ±1,45 de largura (o de 48 px do M4A1b, ±1,5, encostaria na borda da plataforma, a 3,5 do eixo da avenida na rasa).
- **As reservas** (`reservas()`, os lotes dos acessos): o aeroporto (M4A1d) não lê o metrô (a cerca dele fica fora da
  metrópole), e o metrô não lê o aeroporto: a ordem de leitura do plano continua sem volta (os povoados → as ferrovias →
  as plantas, com o metrô dentro → os carros).
- **A superfície** (a opção B do estudo: uma ponta saindo do túnel até um pátio do metrô fora da cidade): só se o dono
  pedir.

## Medido

### Na conta (PlantaDoMetroTest, EnvelopeTest, PlanoDoMetroTest e PreviaDoMetroTest, 07/10/2026)
Num relevo de mentira (o do PlantaDaMetropoleTest, ±9 blocos; uma em quatro cidades num mais acidentado, ±36). Os números
que valem saem do `/dd metro contar` num mundo novo.

| o quê | medida |
|---|---|
| quem tem | 1.219 de 3.179 metrópoles (38,3%) com raio 465 ou mais (80 × 80 quadrados de metrópole); todas as 48 cidades de teste (raio 465 a 520) saíram com metrô |
| as linhas | 1 em 11 cidades, 2 em 33, 3 em 4; 44 rasas e 45 fundas; 1.153 blocos de linha por cidade |
| as estações | 426 (8,9 por cidade): 324 comuns, 22 na praça e 80 de baldeação (40 cruzamentos com estação, de 41) |
| o perfil | o trilho de 9 a 24 blocos abaixo do asfalto (55.328 fileiras); nenhuma fileira com o teto encostando no asfalto, nenhuma subida maior que 2 px por bloco, toda estação plana e de meio em meio bloco |
| os acessos | 707 (14,7 por cidade, 1,66 por estação), 89 na praça; degraus: 569 de 8 a 11, 130 de 12 a 15, 8 de 16 ou mais; nenhum prédio encosta num acesso, e nenhum acesso em outro |
| os detalhes | pilares 309 e vigas 117; bancos 246 de 426; bilheteria 282; catracas 229; ponta caída 42; a cobertura inteira 188, sem teto 181, caída 141, sumida 197; o totem de pé 373, caído 119, sem 215; entulhados 137 |
| o estrago | 112 desabamentos em 48 cidades (56 cortados, 49 montes, 7 afundamentos em 5 cidades); 108 pedaços de trilho arrancado |
| o envelope | 3.000 casos sorteados: a envoltória igual à força bruta em todos (471 viáveis), o limitador dentro das faixas e das subidas |
| a ordem dos chunks | 255 chunks embaralhados numa instância nova (a planta refeita): as 21.826 colunas iguais (o determinismo) |
| a divisa dos chunks | 5 cidades (966 chunks, com 66 acessos, 13 na praça, 8 baldeações, 6 pontas caídas, 6 cortados e 5 montes): as 80.757 colunas feitas chunk a chunk iguais às da cidade inteira feita de uma vez (`doRetangulo`), e nenhuma coluna da cidade fora dos chunks que o metrô diz tocar |
| as escadas | 144 acessos em 8 cidades, 6.348 fileiras de pé em pé (4.638 em degrau, 846 nos patamares do meio): nenhum ressalto de mais de meio bloco sem a escada, nenhum degrau para cima na descida, 2 de altura em todas |
| a superfície | em 6 cidades (1.434 chunks), nenhuma coluna aberta para o céu fora dos lotes dos acessos e dos afundamentos, nenhuma casca acima do chão fora deles e da praça, nenhuma coluna do metrô dentro de um prédio |
| as passagens | 741 colunas de patamar e de passagem (na plataforma, na parede da estação, na do lote e na escada): todas com ar do piso até 2 acima |
| o custo | a planta de raio 500 com o metrô em ~8 ms contra ~5 ms a de raio 460 (o metrô sozinho, ~3 ms) no relevo de mentira: o metrô não mede o chão cru, e a primeira visita de verdade (5,4 s, a do M3c3) fica a mesma; o plano do chunk em ~0,05 ms; ~1.600 blocos escritos por chunk que o metrô toca (no máximo ~9.700, no chunk de uma estação funda) |

### As prévias (PreviaDoMetroTest)
Os cortes de través (a vala e a estação da rasa, o tubo e o mezanino da funda, a baldeação), os de ao longo (a plataforma,
o perfil das linhas, a escada da avenida e a da praça, a escada do mezanino, a baldeação) e cada desabamento, mais a cidade
vista de cima. Conferidos pelo agente em 07/10/2026: a passagem do acesso chega na plataforma, a baldeação desce da rasa até
a ilha, o funil do afundamento é mais largo em cima, o monte deixa 2 blocos livres. Na revisão (07/10/2026), mais quatro:
a escada com a cobertura inteira e o totem de pé, na praça e na avenida, no meio e na parede do totem (o patamar do meio
rente ao degrau de antes; o totem numa fileira só dele, depois do pilar do canto), a fileira da viga de uma estação rasa
sem pilares (pendurada nas plataformas, no teto por cima das vias) e a ponta caída de uma baldeação funda (a rampa até
Y + 5, o rachado no teto de verdade). É para o agente; quem aprova é a foto.

### No jogo
Ainda não: o jogo não foi aberto nesta rodada. As fotos e a medida da primeira visita no mundo novo vêm com a integração
(`/dd metro contar` diz o tempo das plantas e as medidas do chão; `/dd metro ir` leva a câmera).

## O que esta rodada decidiu e difere do estudo (proposta do agente; a trava de coerência)

- **A via é a da ferrovia** (a tarefa e a D1), e não o TRILHO_DE_METRO de 1 bloco do estudo: cada via é a coroa de 3 colunas
  (o dono no eixo, o lastro dos lados). As medidas do estudo já cabiam: o eixo em ±2 na rasa e ±4 na funda.
- **O piso da plataforma** fica 1,5 acima da cota (o piso do vagão da ferrovia, 1,44: o contrato vertical do plano §3.2), e não
  em Y + 2: a estação é plana de meio em meio bloco (o topo múltiplo de 8 px) para a plataforma caber na laje ou no bloco
  cheio. A laje de fundo fica em Y − 2 (o lastro cheio em Y − 1, como no leito da ferrovia).
- **Os canais** são 1200 a 1299 com o sal do metrô (plano §3.1), e não os 901 a 945 do estudo.
- **O afundamento não lê a Sinalização** (o estudo punha um passo separado, o EstragoDoMetro, depois dela): ele fica no meio
  da quadra (13 ou mais de toda rua que cruza: longe das faixas, dos semáforos e das placas), e é a Sinalização da metrópole
  que lê o metrô e põe o buraco nas reservas dos carros. Sem ciclo, e sem mudar o mod Carros.
- **Mais desabamentos que o estudo** (2,3 por cidade, contra a estimativa de 1,3): o lugar sorteado escorrega pela janela
  até ficar longe das caixas, e o afundamento é 30% dos da rasa (o estudo: 15%), senão ele quase não aparece (2 em 48 cidades
  na primeira medida).
- **A escada da praça** não tem patamar no meio e tem só uma fileira em cima (a praça tem 15 blocos de cada lado); a da
  avenida tem o patamar a cada 6. A estação da praça cuja escada não cabe (funda demais) tenta a da avenida.
- **Os blocos novos** são 6: o azulejo, a aduela, a laje de concreto (desde a integração com o M4A1b, a mesma do terminal), a borda da plataforma, a luminária de teto e a placa;
  o estudo pedia também o TRILHO_DE_METRO (vale o da ferrovia) e o próprio para-choque (vale o da ferrovia).
- **O D3** fica como no plano: o corte em raio 465 (as maiores). A crítica recomendava metrô em toda metrópole; o dono
  decidiu "Apenas as maiores metrópoles". **Aprovado pelo dono em 07/10/2026**, junto com o tamanho da rede (1 a 3
  linhas, uma estação a cada 2 a 3 quarteirões) e a escada num lote logo depois da calçada
  ([[metro-e-aeroportos-aprovados]]).

## Onde quebra, e como se percebe

- **Uma linha sem estação, ou uma cidade grande sem metrô:** o perfil recusou a linha (a funda não coube debaixo da rasa) ou
  todas as estações (sem acesso). O `soAsMaioresTemMetro` reprova a cidade grande sem metrô nas 48 de teste.
- **O teto encostando no asfalto, ou um degrau no trilho:** uma faixa da Classe ou a subida mudou; o
  `oTetoFicaDebaixoDoAsfaltoEOPerfilRespeitaAEstacaoEASubida` pega.
- **A funda batendo na rasa:** a restrição do cruzamento (`CRUZAMENTO`, `DEBAIXO`) ou a ordem do perfil (as rasas primeiro);
  o `aFundaPassaDebaixoDaRasaEABaldeacaoEncosta` pega.
- **Um prédio em cima da escada, ou dois acessos colados:** a reserva não entrou no cabe dos lotes; o
  `osAcessosFicamNosLotesReservadosENenhumPredioEncosta` pega.
- **Um buraco na rua fora do afundamento, ou o metrô aparecendo no chão:** uma seção passou do teto; o
  `naSuperficieSoOsAcessosEOsAfundamentosENenhumPredioCavado` pega.
- **A escada que não chega na plataforma** (uma parede no meio): a ordem das camadas (o vão tem de vencer a casca) ou um
  enfeite no caminho (o banco, a bilheteria, a viga: o `noAcesso` os tira); o `aPassagemDoAcessoChegaNaPlataformaOuNoMezanino`
  pega.
- **Um degrau no túnel na divisa de dois chunks:** algo do plano passou a depender do canto do chunk (o corte na borda, a
  conta com o canto no lugar da coluna, um elemento pulado num chunk que ele toca); o `oPlanoNaoDependeDaDivisaDosChunks`
  pega (compara cada coluna com a da cidade inteira feita de uma vez). O `aOrdemDosChunksNaoMudaNada` pega só a planta que
  muda de uma instância para outra.
- **Um ressalto na escada do acesso** (o patamar fora da altura do degrau, um degrau apagado pela limpeza do céu): o
  `aEscadaDoAcessoSobeDegrauADegrau` pega (anda a escada inteira, de pé em pé, nas 3 colunas).
- **A areia do aterro caindo no afundamento:** o funil ficou mais estreito em cima que embaixo.
- **O bloco roxo e preto:** o nome do modelo não bate (`python lab/gera_metro.py` reprova) ou a textura não foi gerada.
- **O carro em cima do buraco da pista:** a Sinalizacao.daMetropole deixou de pôr o afundamento nas reservas da avenida.

## O que conferir antes de mexer

- **O metrô é feito dentro da planta da metrópole** (no computeIfAbsent dela): nada nele pode pedir outra planta, a
  Sinalização ou o Rodovias (o "Recursive update"). Ele só lê a planta e o Povoados.
- **A ordem na planta:** os quarteirões inteiros → o metrô → os lotes. Mexer nela muda quem fica com o lugar.
- **A ordem no chunk:** o metrô depois do Mobiliario e antes do DEPOIS; o afundamento abre a pista que a Estrada fez.
- **Um canal novo** entra na tabela `CANAIS`, dentro de 1200-1299; o teste reprova o repetido.
- **As medidas da seção** (as colunas, o Y + 5, a passarela, a plataforma 1,5 acima) andam junto com o vagão do metrô da
  integração (±1,45 do eixo de cada via, o piso a 1,44 acima do lastro, nada cheio abaixo de Y + 6 por cima das vias: "O
  vão do vagão", acima): mexeu numa, confira a outra.
- **A textura e a UV andam juntas:** a da luminária de teto (as faixas do difusor, da chapa e das pontas) no
  `lab/gera_texturas.py` e no `lab/gera_metro.py`.
- **Os números** (o corte do raio, as chances, as profundidades) são proposta do agente: mudar um pede rodar os testes do
  metrô e trocar as tabelas de cima.

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[10-a-ferrovia]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[transportes-m4a1]] · [[respostas-do-ajuste-m4a]] · [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]]
