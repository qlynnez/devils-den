# Levantamento "veiculos": o mod Carros para a megalópole, as rodovias e os portos (14/11/2026)

Levantador "veiculos" da frota da rota nova. Só leitura no projeto e na memória. As fontes são o código (`mods/carros`, `mods/ruinas`,
`lab/veiculos`), os docs 05, 08, 09, 10, 12 e 13 de `docs/arquitetura/`, o índice das lições, a memória e as pesquisas já entregues em
`rota/`. "Medido por mim" é leitura que fiz hoje. Ideia minha vem marcada PROPOSTA; ⚑ pede a palavra do dono.

---

## 1. O catálogo de hoje e como uma família nasce

### 1.1 O tamanho (medido por mim, 14/11/2026)
- **142 tipos** no `TipoDeCarro` e 142 `.bbmodel`.
- 155 scripts em `lab/veiculos/` e 114 classes de produção (44.549 linhas), mais 63 arquivos de teste.
- **1.061 PNG** de veículo, que somam **319,5 MB** em RGBA sem mipmap; 49,3 MB são dos aviões. Pelo tipo: o ônibus 8,39 MB, cada caixa do
  articulado 4,19, cada caminhão 8,39, o contêiner de 20 pés 1,80, o de 40 pés 3,93 e a moto 0,26.

### 1.2 O que existe, pelo que o pedido toca (`TipoDeCarro.java`)
| família | tipos | o que interessa |
|---|---|---|
| a rua | os 15 da Mistura, HATCH a BICICLETA, :44-127 | só eles saem do sorteio da rua (`daRua` é pelo ordinal, :952-954) |
| o ônibus | ONIBUS :80 (11 m, duas portas à direita) | a cor da cidade, 12% da outra empresa, 8% de fretamento, 12% escolar. **Na rodovia, o "rodoviário" é só uma pintura** do modelo urbano (`Pinturas.java:18-19`, :170-182) |
| o articulado | ONIBUS_ARTICULADO :895 (150 px) e _TRAS :905 (143 px, com a sanfona na base 9) | duas caixas ligadas pelo pivô (`Articulados.java:20-43`, o `Par` em :75) |
| as motos | MOTO :118, MOTO_DA_POLICIA :615; o mototáxi é acessório | a MOTO tem o bauleto (25%) e o **baú de entrega**, que existe mas sai em só 0,7% delas (`:124`; `Variacoes.java:62`) |
| as duas rodas | BICICLETA, BICICLETA_DEPENADA :744 (com a caixa térmica de entrega), BICICLETA_INFANTIL, PATINETE | — |
| os caminhões | BAU, TANQUE, ABERTO, BASCULANTE :85-104 (rígidos, de 8 a 9,5 m); DE_LIXO, CARRO_FORTE, FORA_DE_ESTRADA | **não há cavalo mecânico nem carreta de estrada**; a cabine `lab/veiculos/_caminhao.py` serve de base (já serve ao militar, ao de lixo e ao auto-resgate) |
| o contêiner | CONTEINER_20 :151 (96 x 39 x 41 px), CONTEINER_40 :154 | é veículo (CARGA) só em cima da plataforma do trem e na garra do reach stacker. A pilha do pátio é de BLOCOS das Ruínas (`10-a-ferrovia.md:1543-1554`). Aberto, mostra o piso e as paredes vazios |
| a carreta do aeroporto | CARRETA_DE_CONTEINER :785 | é a do contêiner de avião (LD3), não de estrada |
| a polícia | POLICIA com os acessórios da 4C, o camburão (a PICAPE_DUPLA com o xadrez), as motos | as cenas fixas de hoje são a delegacia, os bloqueios, o presídio e o pátio de apreensão |
| o helicóptero | HELICOPTERO :590, com os acessórios civis de resgate | o heliponto do hospital já põe um (`Helipontos4C2`, `09-os-carros.md:1462-1464`) |
| o porto em terra | EMPILHADEIRA :160, REACH_STACKER :164, PALETEIRA :200, os trens | o pátio de contêiner do terminal de carga |
| os aviões | 48 seções de 6 famílias e 8 peças | o molde para o navio (3.8) |
| outros | PECA_SHELTER :823 (6 x 2,8 m), os bombeiros, a ambulância de caixa | o shelter pode virar a base comunitária (3.6) |

Não achei: barco, navio, jet ski, lancha, cavalo mecânico, carreta de estrada, guincho, ônibus rodoviário de verdade, carro de luxo ou SUV, carro
funerário.

### 1.3 Como uma família nasce (a receita das frentes 2C a 4C2)
1. O modelo é código, em `lab/veiculos/<tipo>.py`, com as ajudas por família (`_caminhao`, `_trem`, `_articulado`, `_duas_rodas`...).
2. O `lab/gera_carros.py` escreve o `.bbmodel` e as texturas: a pintura, a pintura 2, o vidro inteiro, trincado ou sem, e a ferrugem 1 a 3.
3. O `lab/tipos_java.py` imprime a ficha, que entra **no fim do enum**. Os testes conferem modelo e ficha: o CarrosTest, o TrensTest (as
   faces no mesmo plano), a UV e o decalque no ar.
4. O estado (a ferrugem sempre, o vidro, as rodas, as portas), a cor real em tons (o tom de ±10, [[a-ficha-identica-derruba-o-medidor]]), os
   amassados por zona e a pose (`Postura`; nas máquinas, a base 9 do `Mecanismo`).
5. **O lugar** é uma classe com um sal próprio ([[o-sal-novo-se-le-no-codigo]]), uma chave `RegraDaXX` (o molde é o `RegraDa4C2.java`: a
   regra de antes, só nas provas) e um gancho no fim do `Estacionar.veiculosDoChunk` (`Estacionar.java:112-241`). A troca mantém o lugar e a
   semente ([[a-troca-no-lugar-confere-so-o-que-e-novo]]).
6. As provas: o mínimo por linha (um zero é defeito), o teto do raro e a prova do limite. Depois, a vitrine e as fotos do `/dd` num mundo
   novo, e o medidor.

---

## 2. As cenas de hoje
- **A Frota** (`Frota.java:284-340`):
  - na rodovia, um veículo a cada ~150 blocos, na faixa da direita (o lado 1,75);
  - na rua, um a cada ~75; na avenida, um a cada ~60 nas **duas** faixas de cada lado (os lados 2,6 e 4,4, fixos em :321-329);
  - 10% batidos, mais os virados.
- **A fila.** O ENGARRAFAMENTO só existe na rodovia: em 10% dos lugares, de 3 a 8 veículos **numa faixa só**, com o engavetamento de 8% por
  par (35% depois de uma batida) (`Frota.java:306-308`, `:343-403`). **A cidade não tem engarrafamento.**
- **A geometria é a `Via` das Ruínas** (`Povoados.java:45-73`): a RODOVIA tem 7 de asfalto e 1 de acostamento; a RUA, 5; a AVENIDA, 4 de
  asfalto por lado e o canteiro de 3. A FERROVIA é "sempre a última do enum".
- **A Mistura** (`Mistura.java:11-33`) tem 8 lugares: RODOVIA, FILA, AVENIDA, RUA_METROPOLE, RUA_VILA, VAGA, BOMBA e DOCA.
- **Os lugares fixos:**
  - a frente de cada tipo de prédio (`NaFrente`);
  - o ônibus no ponto: 15% dos abrigos da metrópole e 5% das placas da vila, sempre o ONIBUS, na faixa do meio-fio (`Frota.java:237-253`).
    **A rodovia não tem ponto** (`08-cidades-e-estradas.md:689-690`);
  - as vagas do estacionamento, do mercado, do shopping, do posto e do terminal (`Vagas.java:42-48`), **lidas só no térreo** (`:125`);
  - o poste, o hidrante, a calçada (motos e patinetes), a rotatória, o táxi (2,5% mais os pontos), o articulado (20% no sorteio, ~8,7% que
    cabem), o carro-forte, o resgate, o carro partido, a defensa, a fita, a garagem, o lixão e o heliponto;
  - os aviões, a ferrovia, o metrô, os militares, a mina e o aterro.
- **Os contratos.**
  - O Carros lê das Ruínas as plantas, as reservas do mobiliário, o `Leito`, o `Volume` dos prédios e os marcos que cada frente publica. Nada
    nas Ruínas lê o Carros.
  - A decoração não põe móvel nas células dos veículos e enche as manchas da `Carga`. A peça solta do Carros não vê a da decoração
    ([[a-decoracao-que-o-carros-nao-ve]]).
  - O veículo só nasce em chunk novo; cada chunk põe só as células dele.

---

## 3. O que falta para o pedido

### 3.1 O ônibus de 3 partes
- **O que existe:** o articulado, com a conta do pivô, as caixas na pista, o reto ou dobrado e o vizinho a 32 blocos (`Articulados.java:44-72`).
- **O que falta:**
  - **1 modelo novo, a caixa do meio.** É a frente da caixa de trás (com a sanfona) mais a traseira da da frente (o pivô), recombinadas no
    `_articulado.py`;
  - **a conta generalizada de 2 para N caixas**: o `Par` vira uma corrente com dois pivôs;
  - o resultado tem ~27 m (150 + 143 + 143 px); a pesquisa dá 24 a 28 m (`pesquisa-mobilidade.md:22`).
- **Os cortes do articulado** (o canivete, a sanfona rasgada, a caixa desengatada e o tombado) ficaram de fora (`09-os-carros.md:1476-1479`).
  O item 1 do pedido manda fazer todos, e eles moram no mesmo `Articulados`. ⚑ O mesmo agente faz os dois, senão dois ramos brigam no arquivo.
- **Onde (PROPOSTA):** a avenida principal e o corredor de ônibus da megalópole, parado no engarrafamento, e o terminal, se houver. Com 27 m ele
  cabe em menos lugares que o de 18: o teto se mede.
- **A textura:** ~+4,2 MB.

### 3.2 O intermunicipal, o de excursão e os pontos da rodovia
- ⚑ **A "variação".**
  - **PROPOSTA:** um modelo novo, o RODOVIARIO (13 a 14 m, uma porta na frente, o bagageiro com as portinholas; as medidas da
    `pesquisa-vias-e-rodovias.md:153`), com o de excursão como pintura dele (cor viva; o nome da agência inventado, porque letras valem).
  - O de dois andares fica opcional.
  - A saída barata é só pintar o ONIBUS de hoje, mas ele lê como urbano.
- **A abertura:** o bagageiro aberto mostra as malas pela `Carga` e pelos miúdos que já existem.
- **O lugar:**
  - a troca no lugar do ONIBUS da Frota da rodovia (3% dela e 4% da fila, `Mistura.java:27`), só onde o mais comprido cabe;
  - com 14 m a meia diagonal passa do `ALCANCE_DA_RUA` (7): o tipo precisa de um gancho com a margem dele, como o articulado, senão sai cortado
    na divisa do chunk;
  - o ponto da rodovia (a baia e o abrigo) é das Ruínas; o `noPonto` ganha o ramo da rodovia, com o ônibus na baia;
  - o de excursão vai aos estacionamentos do parque, do cemitério (Finados), do shopping e da rodoviária.
- **A textura:** ~8,4 MB por modelo.

### 3.3 As motos de entregador
- **A arte está feita:** o baú de entrega da moto e a bicicleta de entrega.
- **O que falta (PROPOSTA, sem modelo):**
  - na megalópole, uma troca no lugar das motos da Frota e da calçada, que liga a entrega em ~40 a 60%;
  - as motos no **corredor** entre as faixas paradas e as caídas contra um carro;
  - a moto na frente do restaurante e do hipermercado;
  - a mochila térmica, um miúdo novo e opcional.
- **O corredor pede faixa de ~3 blocos.** A avenida de hoje tem ~2 e o carro 1,75: não sobra vão.

### 3.4 O engarrafamento de ponta a ponta na avenida de 5 faixas
- **A via é das Ruínas, e não existe.**
  - ⚑ "5 faixas" pode ser por sentido (a Paulista tem 4 por sentido, `pesquisa-vias-e-rodovias.md:28`) ou no total.
  - Por sentido, com faixa de 3, a avenida passa de ~35 a 50 blocos.
- **A Frota nova (Carros):** a fila em várias faixas, com trechos cheios, buracos e faixas livres.
  - PROPOSTA: ela começa atrás de uma CAUSA (o caminhão tombado atravessado, o engavetamento) e fica livre depois, "a causa e o efeito" que a
    sanfona do trem já usa.
  - Os ônibus no corredor e as motos no vão.
  - As posições de faixa estão fixas para 2 faixas; uma `Via` nova pede o caso dela nos `switch` do Carros (24 referências à AVENIDA em 12
    arquivos; o compilador acusa os de expressão).
- **A escala.** A metrópole de raio 460 tinha 394 veículos nas ruas (`09-os-carros.md:1498`, 06/10/2026). A minha conta, pela regra da fila
  de hoje: ~140 veículos por km por faixa, e **~860 a 1.430 por km de avenida de 5+5** cheia de 60% a 100%.
  - Um km de avenida parada é duas a três vezes a metrópole inteira.
  - O jogador anda por cima, porque os carros são sólidos (⚑ a faixa livre é a pergunta P8 da pesquisa de mobilidade).
- **O desenho e o custo são o maior risco técnico (4.5).**

### 3.5 Os acidentes e os batidos
- **Tudo existe:** os batidos da Frota, o engavetamento, os virados, o poste, o hidrante, a ilha, a defensa, o carro partido, o resgate do teto
  cortado e as peças soltas.
- **O que falta são CENAS (PROPOSTA):**
  - o caminhão tombado atravessado em 2 ou 3 faixas (a pose "de lado" existe);
  - a moto caída contra o carro;
  - a fila que nasce no acidente.
- **Opcional:** o guincho (1 modelo e a regra do "em cima"; o dono não pediu).

### 3.6 As viaturas fixas
- **Existem** a viatura com os acessórios da 4C, o camburão e a moto.
- **Falta a cena (PROPOSTA):** na praça do monumento, na esquina central, na estação, no banco, no shopping e no hospital; uma ou duas
  viaturas, a porta aberta, a moto ao lado. Os pontos são marcos que as Ruínas publicam.
- **A base comunitária (PROPOSTA):** o PECA_SHELTER na farda da cidade, sem camuflagem. Se não ler como polícia, vira um reboque novo.

### 3.7 Os caminhões com contêiner
- **O que existe:**
  - os contêineres (veículos) e a regra do "em cima" do trem (`NaFerrovia.emCima`, fora do teste de encostar);
  - o bloco do meio "na célula mais baixa livre" (`Estacionar.java:47-51`).
- **O que falta:**
  1. **A fase barata (PROPOSTA):** o CAMINHAO_ABERTO com o contêiner de 20 pés. A carroceria tem 97 px (`caminhao_aberto.py`, `ZC0, ZC1 =
     -34, 63`) e o contêiner 96, mas as guardas dos lados saem por um acessório ou pela `falta_k`.
  2. **A carreta: 2 modelos.** O CAVALO_MECANICO (a cabine de `_caminhao.py`, a quinta roda, 3 eixos) e a CARRETA_PORTA_CONTEINER (o chassi
     esqueleto, as travas, os pés).
     - Ligados no pino pela conta de N caixas da 3.1.
     - As poses: reto, em L (o canivete), desengatada nos pés, o cavalo sozinho, tombada com o contêiner caído e aberto.
  3. **A carga dentro do contêiner aberto (PROPOSTA):** caixas, pallets, pneus. Hoje ele abre vazio.
- **Onde:** a fila do portão do porto, debaixo do guindaste, o pátio, as docas (o lugar DOCA já existe) e a rodovia de acesso (1 a cada 20 a
  40 carros, `pesquisa-aguas-e-portos.md:133`).
- **⚑ A escala do contêiner:** o veículo é real (2,44 x 2,56 m), o bloco da pilha tem 2 x 2 (`10-a-ferrovia.md:1548`) e a pesquisa propõe
  3 x 3. Escolher uma escala só antes do porto.

### 3.8 Os barcos e os navios: a seção de avião serve de molde?
- **O que é a seção** (`13-os-avioes.md:42-123`): os tipos AVIAO montados pela `Montagem`, um dono por célula e a pose por 3 apoios com o
  centro de massa (`PoseNosApoios`).
  - **Todo canto fica a até 10 m da origem.** O jato largo tem 55 a 68 m em 17 a 19 seções e 15,77 MB (:893, :910).
- **Para o NAVIO GRANDE, não serve.**
  - O raio limita a seção a ~20 m de diâmetro; o Panamax tem 294 x 32,3 m (`pesquisa-aguas-e-portos.md:94`), e seriam dezenas de seções.
  - Cada seção é desenhada a cada quadro, até 256 blocos.
  - A colisão é de células cheias: não se entra no porão.
  - **PROPOSTA:** o navio grande é **estrutura de blocos das Ruínas**, como o prédio. O casco é estragado e "o que ficou solto desaba"; o convés
    leva o bloco `conteiner` que já existe; a ponte e as cabines são cômodos mobiliados pela decoração. O Carros só põe em volta os contêineres
    caídos e os botes salva-vidas.
- **Para os médios (o rebocador, a balsa, o iate, o pesqueiro grande, de ~20 a 40 m e boca de até ~16 m), SERVE.**
  - A `Montagem`, o dono da célula e a pose por apoios: o casco encalhado na quilha e no bojo é o caso do tombo.
  - As cenas e o chão das quedas fora do aeroporto (os montes de areia em volta da peça meio coberta) servem de molde para o naufrágio.
  - O custo: a família de avião é feita para avião (`FamiliaDeAviao.Papel` tem NARIZ, TONEL, ASA...). Pede uma família de navio e a
    `Montagem` generalizada.
- **Os pequenos cabem numa peça só, como a locomotiva de 19 m:** o jet ski, o bote, a canoa, a lancha, o veleiro (o mastro pela exceção de
  só desenho) e o pesqueiro de até ~19 m. As medidas estão na `pesquisa-aguas-e-portos.md:78-85`, a maioria sem fonte.
- ⚑ **Acima de ~19 m numa peça, o `ALCANCE` sobe.** Os testes afirmam "continua 11" (`09-os-carros.md:1514` e `:1521`), e ele alarga as
  janelas de 18 arquivos do mod.
- **O chão é o difícil.** O barco no leito seco precisa do chão certo antes de o chunk vizinho nascer.
  - **PROPOSTA:** um sítio com o assento planejado pelas Ruínas, como a queda do avião.
  - As quedas pediram 4 revisões disso (`13-os-avioes.md:656-845`).
- **Os lugares (PROPOSTA):**
  - a marina seca e os barcos nos cavaletes (como a oficina da mina);
  - o leito do rio e do lago, o porto pesqueiro, o caminhão frigorífico do mercado de peixe (um acessório do baú);
  - a lancha na carreta atrás da picape e na garagem da mansão (`Garagens4C2`);
  - os aviões caídos no fundo seco, se o sítio da queda aceitar o chão novo.

### 3.9 O guindaste do porto: o pórtico serve?
- **O pórtico de hoje** são blocos das Ruínas (`PrediosDaFerrovia.java:582-630`): dois quadros de vigas a 6 a 9 blocos, de 12 a 16 de altura
  (:446), o carrinho, a corrente e às vezes uma perna caída. Conta como maquinário (`10-a-ferrovia.md:1509-1512`).
  - É o **guindaste de PÁTIO**: o RTG tem 20,8 a 32,4 m de vão e 12,3 a 21 m de elevação (`pesquisa-aguas-e-portos.md:163`). Para o pátio do
    porto, serve com outras medidas.
- **O guindaste de CAIS** (o portêiner) **é outro:** 30 a 35,5 m de bitola, 65 a 75 m de alcance, 52,5 a 57,5 m de elevação, ~80 a 90 blocos
  com a lança levantada (`pesquisa-aguas-e-portos.md:155-158`).
  - **É estrutura de blocos das Ruínas.** Reaproveita o vocabulário do pórtico (as vigas, a chapa, a corrente), a perna caída e
    [[o-que-ficou-solto-desaba]]; a lança é presa pelos tirantes.
  - O Carros entra debaixo dele: a carreta (3.7), o reach stacker, a empilhadeira e as paleteiras, que existem.

### 3.10 O resto do pedido que toca o Carros
- **A rodovia nova.**
  - Todas as cenas da rodovia leem a geometria de hoje: a Frota, a fila, o poste, a passagem de nível, os pneus, o carro partido, o resgate, o
    carro-forte, a rede, os bloqueios e a defensa.
  - São 19 referências à `Via.RODOVIA`, 54 testes de `.rua()` e 41 leituras de `meiaPista` e `borda`.
  - **PROPOSTA:** uma `Via` NOVA, com a de hoje ficando para as vilas; o compilador acusa os casos e a regra de antes fica natural. As filas nas
    rodovias que chegam à megalópole também são PROPOSTA.
- **Os estacionamentos.**
  - O shopping de 4 andares e o edifício-garagem pedem as `Vagas` por andar.
  - Todo prédio novo com carros entra no `temCarros`, senão fica vazio sem erro.
  - O pago de cascalho funciona se as Ruínas marcarem as vagas com a `Peca.VAGA`.
- **O "proibido estacionar"** é uma reserva nova no meio-fio. Nas cidades de hoje, muda a Frota delas.
- **A frente dos prédios novos** (o hipermercado, o hospital grande, o cassino, a torre) são regras novas no molde da `NaFrente`.
- **O contraste social:**
  - o táxi aéreo é o HELICOPTERO de hoje, pintado de executivo, nos helipontos das torres, pela conta do `Helipontos4C2`;
  - a favela usa as carcaças do lixão, a carroça, a bicicleta depenada e as motos;
  - a elite usa o sedã e a picape dupla em tons escuros.
- **O aeroporto grande:** o reaproveitamento com as posições novas (hoje 3 a 5 de 36 e 5 a 8 de 48, `12-os-aeroportos.md:142`).
- **Os parques, o cemitério e a usina:** o ônibus de excursão e o de turno (o fretamento de hoje), a fila de Finados (a lógica da 3.4) e o
  triciclo do ambulante, que é um corte do item 1.
- **⚑ A megalópole como planta.**
  - O Carros tem 49 referências à `PlantaDaMetropole` em 18 arquivos e 56 testes de `.metropole()` (o táxi, o articulado, o patinete, a moto
    da polícia na calçada, o auto-escada...). Numa classe nova, essas cenas somem sem erro.
  - **PROPOSTA:** a megalópole é uma metrópole de porte MEGA; só as cenas novas perguntam o porte.
  - A queda de avião na metrópole (1 em 20) valeria nela também: decidir.

---

## 4. Os limites

### 4.1 As digitais
- **`DIGITAL_DA_RUA`** (`MilitaresTest.java:81`) passa por todo lugar da Mistura (`Mistura.Lugar.values()`, :158). Um lugar novo a muda por
  construção: o teste o deixa de fora, com a prova dos de antes. Todo tipo novo entra numa lista de fora.
- **As três digitais das rodovias** (`RodoviasDeAntesTest.java:53`, `:71`, `:77`: a Frota, as peças e os pneus de 252 trechos) andam com
  qualquer mudança da RODOVIA de hoje.
- **A prova do limite da 4C2** (`Frente4C2Test.java:320`, 5.106 veículos), as 4 digitais dos militares e as da decoração, porque o veículo
  novo toma células ([[quem-le-o-desenho-muda-junto]]).
- **O ponto central:** o pedido mexe nas cidades de HOJE (a avenida da cidade grande a 3 faixas, a vila a 1+1). Alargar as vias de hoje
  muda o lote, o prédio e a Frota de toda metrópole, e as digitais de todos os mods. A `RegraDaXX` com a regra de antes segura, mas cada
  frente paga a prova.

### 4.2 A memória dos testes
- **A escada do executor** (`mods/carros/build.gradle:26-46`): 512, 768, 1.536, 2.560, 3.584, 4.608 e hoje **6.144 MB, com um executor novo
  a cada 40 classes** (13/11/2026). Caiu sem memória a cada onda.
- **A causa** (`05-ferramentas-de-teste.md:939-946`): o mundo das Ruínas, preso por 16 mapas estáticos, cresce ~150 MB por minuto num fork. O
  heap dump "fica para depois". A máquina tem 22,7 GB.
- **A megalópole nos mundos de teste derruba de novo** se o vazamento não for achado antes.

### 4.3 O tempo do build
- **O build inteiro:** 55 min em 13/11/2026 (1.233 casos, [[frente-4c-parte-2-feita]]) e 65 min em 14/11/2026
  ([[autoauditoria-final-feita]]). Hoje são 1.269 casos em 228 classes.
- **O executor do Carros:** ~36 min nos dois forks, 23 + 13 min (`05-ferramentas-de-teste.md:941-942`).
- Dois builds juntos passaram de 4 h 20 min ([[vaga-um-build-por-vez]]). Os testes de tempo (o `oCusto`, a trava de 300 ms) caem sob carga.

### 4.4 A textura
- O orçamento escrito é "uns 50 MB a mais" sobre ~82 MB (`09-os-carros.md:396`, 07/10/2026). Hoje a soma é **319,5 MB**.
- O jogo carrega a textura quando desenha o tipo, então o teto real depende de quantos tipos o jogador vê. O PC do dono tem a 680M integrada
  ([[o-volume-longe-se-faz-em-miniatura]]).
- O pedido soma ~+40 a 60 MB. ⚑ O dono não vê esse número desde outubro.

### 4.5 O desenho e o custo por chunk
- **O desenho.** Cada veículo é desenhado sozinho a cada quadro, em até 4 passadas, até 128 blocos e sem nível de detalhe
  (`CarroRenderer.java:38`, `:56-57`).
  - Os quadros por segundo **nunca foram medidos** (`13-os-avioes.md:1327-1329`; o engarrafamento da rodovia estava na lista).
  - Uma avenida parada põe centenas de veículos na tela ao mesmo tempo.
- **O custo por chunk** era de 0,17 a 0,29 ms, com a trava de 2 ms (`09-os-carros.md:1566-1568`, `:1603`). A fila multiplica isso.
- **PROPOSTA:** uma PROVA antes de tudo. Numa vitrine, 300, 600 e 1.000 veículos, medindo os quadros por segundo e o F3 no PC do dono. Se
  cair, entra um desenho simplificado de longe, ou a densidade desce.

---

## 5. A proposta, os riscos e o esforço

### 5.1 O que vem antes (das Ruínas e do integrador)
1. **A planta da megalópole** como metrópole de porte MEGA. ⚑ "5 vezes" na área (o raio sobe ~2,2) ou no lado (a área sobe 25)?
2. **A avenida de 5 faixas e a rodovia de várias faixas** como `Via` novas, de faixa de ~3 blocos. As de hoje ficam.
3. **Os contratos de lugar:** os pontos das viaturas, os helipontos das torres, as baias, o corredor de ônibus, as vagas por andar e o sítio
   dos barcos.
4. **A saúde do build:** o heap dump e os 16 mapas estáticos.
5. **A prova dos quadros por segundo.**

### 5.2 As frentes do Carros
| # | a frente | modelos | depende de | a estimativa |
|---|---|---|---|---|
| V1 | o ônibus de 3 partes e os 4 cortes do articulado (a conta de N caixas) | 1 | 5.1 item 1, só para o lugar | 40 a 60 M, 8 a 12 pontos |
| V2 | o rodoviário e o de excursão (o de dois andares é opcional), a troca na rodovia, o ponto da rodovia | 1 a 2 | as baias das Ruínas | 40 a 60 M, 8 a 12 pontos |
| V3 | a Frota na rodovia nova: as cenas da rodovia, a fila de várias faixas, a regra de antes | 0 | o overhaul das Ruínas | 60 a 95 M, 12 a 19 pontos |
| V4 | o trânsito: a fila de ponta a ponta, as motos de entregador e o corredor, os acidentes, o biarticulado, os táxis | 0 a 1 | 5.1 itens 1, 2 e 5 | 60 a 95 M, 12 a 19 pontos |
| V5 | os lugares da megalópole: as viaturas fixas e a base comunitária, as vagas por andar e o estacionamento pago, a frente dos prédios novos, os helipontos, a favela e a elite, Finados, a excursão | 0 a 1 | 5.1 item 3 | 50 a 80 M, 10 a 16 pontos |
| V6 | os caminhões de contêiner: o aberto, o cavalo e a carreta, as poses, a carga, o porto | 2 a 3 | V1; a planta do porto | 50 a 70 M, 10 a 14 pontos |
| V7 | as embarcações pequenas (o jet ski, a lancha, o bote, a canoa, o pesqueiro, o veleiro, o bote salva-vidas, a carreta de barco); a pose no fundo seco; a marina, o leito e o porto | 6 a 8 | as águas secas e o sítio | 70 a 95 M, 14 a 19 pontos |
| V8, opcional | os médios por seções e o naufrágio no molde das quedas | 4 a 8 seções | V7; a decisão de 3.8 | 80 a 95 M, ou zero se forem blocos |
| — | o aeroporto grande, na parte do Carros | 0 | a planta do aeroporto | 15 a 25 M, 3 a 5 pontos |
| — | os outros cortes do Carros do item 1: a van sem maca, o triciclo, a empilhadeira do dominó, o vagão do abrigo, os amassados do fora de estrada | 0 a 1 | contratos com a decoração e as Ruínas | 30 a 50 M, 6 a 10 pontos |

**O total, sem a V8: ~8 a 9 frentes, ~90 a 140 pontos da semanal** (~450 a 700 M). A base são as frentes de antes: a 4C, 1ª parte, ~18,7
pontos; a 2C ~19; a 4C2 ~9; a 3C ~5; a autoauditoria ~92,8 M e ~18,6 pontos. Com o teto de 75%, é quase duas semanas de cota só nos
veículos.

### 5.3 A ordem (PROPOSTA)
1. Os itens 4 e 5 de 5.1.
2. A V1 e os modelos da V2 e da V6 andam antes da megalópole existir: o modelo, a conta e a vitrine não pedem a planta.
3. A V3 depois do overhaul das rodovias.
4. A V4 e a V5 depois da planta da megalópole.
5. A V6, no porto, e a V7 depois das águas secas.
6. A V8 por último, ou nunca.

### 5.4 Os riscos
- As digitais das cidades e vias de hoje.
- A memória dos testes e o tempo do build.
- Os quadros por segundo, nunca medidos.
- A textura de 319,5 MB.
- O chão dos barcos (o histórico das quedas).
- O contêiner em duas escalas.
- A megalópole como classe nova.
- O `ALCANCE` travado em 11.

### 5.5 As perguntas para o dono (⚑ CONFIRMAR, com o padrão adotado)
1. "5 faixas" é por sentido? O padrão adotado é sim, com faixa de 3 blocos.
2. O intermunicipal e o de excursão ganham modelo novo, ou só pintura? O padrão adotado é o modelo novo.
3. A fila deixa faixa livre? O padrão adotado é a fila que começa atrás de um acidente, com trechos livres.
4. O navio grande vira blocos? O padrão adotado é sim; os barcos pequenos são veículos.
5. O contêiner tem 2 ou 3 blocos de largura? O veículo fica em escala real.
6. O helicóptero dos helipontos é o de hoje, pintado? O padrão adotado é sim.
7. "Megalópole" é um porte novo acima da metrópole? Antes, o dono chamava de "megalópoles" as cidades grandes
   (`docs/design/01-capitulo-1-ambientacao.md:345` e `:354`). E "5 vezes" é na área ou no lado?
8. A textura de ~320 MB, mais ~50 do pedido, está aceita no PC dele?
