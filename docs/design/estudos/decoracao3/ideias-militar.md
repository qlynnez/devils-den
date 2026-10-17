# As ideias da equipe militar (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 propostas da equipe militar para a decoração parte 3 (os alojamentos por dentro, o refeitório militar, a enfermaria de campanha, a sala de comunicações e rádio, o paiol vazio, o hangar, a torre de controle da base aérea, o heliponto, o acampamento e o bloqueio, os veículos), cada uma com o lugar, a forma, as variações, a raridade, o que acrescenta, por que não existe ainda (pelo [[inventario]]) e do que depende. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, `docs/design/01-capitulo-1-ambientacao.md`, "Os cortes da variação e a decoração parte 3"): a parte 3 é
"focada em expansão": "explore mais recursos e conceitos que não apareceram nas duas primeiras versões", com a meta de "pelo menos 100
decorações novas" entre todas as equipes. As áreas dele que cabem a esta equipe: "os bombeiros, a polícia, os militares e as bases
militares" (a parte dos militares e das bases). **Tudo daqui é proposta do agente** (as formas, os tamanhos, as chances); o juiz decide o que
entra, e a palavra final é a foto no jogo.

## Como ler

- **O tipo:** capacidade (o que a decoração precisa saber fazer), bloco (o móvel ou objeto de 1 bloco), objeto pequeno (o miúdo de chão,
  sem colisão), variante (o estado ou a forma nova de algo que já existe: só é nova pelo que muda, dito na ficha), cena (o arranjo raro de
  coisas), estrutura (a obra desenhada no núcleo da base ou no acampamento), veículo (o tipo novo do mod Carros).
- **O dono do bloco** (a regra de um dono por bloco: o mod mais baixo que precisa pô-lo; a decoração lê as Ruínas e os Carros, e ninguém a
  lê): **R** as Ruínas (`BlocosMilitares` e o `Material`, postos pelo `Acampamento`, pelo `BloqueiosMilitares` e pelo `DesenhosDaBase`);
  **D** a decoração (a `Mobilia`, posta pelos interiores da base, a capacidade 1); **C** o Carros (o `TipoDeCarro` e os extras). O bloco
  de R que também aparece dentro dos prédios da base é emprestado pela decoração (o EMP de hoje, como o varal e a mala).
- **As siglas da decoração** são as do inventário (seção 1.2): IGT, IG, G (guardado), A (alto), P (passável), SC (sem colisão), VAR.
- As medidas citadas são as dos docs, com a data; as chances, a proposta.

## A tabela

| # | id | nome | tipo | dono | onde (resumo) | raridade (resumo) |
|---|---|---|---|---|---|---|
| 1 | `interiores_da_base` | Os interiores da base | capacidade | D | todos os prédios da base | estrutural (toda base) |
| 2 | `beliche_do_quartel` | O beliche do quartel: a roupa de cama e o estrado despencado | variante | D | alojamento | comum; o despencado ocasional |
| 3 | `armario_do_soldado` | O armário do soldado: o oliva, o aberto, o arrombado | variante | D | alojamento, sala de rádio, garagem | comum no alojamento |
| 4 | `coturnos` | Os coturnos | objeto pequeno | R | alojamento, barracas, guarita | ocasional |
| 5 | `bau_de_pe_de_cama` | O baú de pé de cama | bloco (G) | D | alojamento | ocasional |
| 6 | `equipamento_de_soldado` | A mochila, o saco de lona e o capacete | objeto pequeno | R | alojamento, guarita, ninho, hangar | ocasional |
| 7 | `partida_as_pressas` | A partida às pressas (o alojamento evacuado) | cena | D | 1 alojamento por base | rara (1 em 4 bases) |
| 8 | `caldeirao_basculante` | O caldeirão basculante do rancho | bloco | D | refeitórios (base, presídio, indústria) | ocasional |
| 9 | `carrinho_porta_bandejas` | O carrinho porta-bandejas | bloco | D | refeitórios | ocasional |
| 10 | `maca_de_lona` | A maca de campanha | bloco | R | barraca hospital, garagem, enfermaria da base | ocasional |
| 11 | `barraca_grande` | A barraca grande: o hospital, o comando, o dormitório | estrutura | R | acampamento das bases | ocasional |
| 12 | `bancada_de_radio` | A bancada de rádio | bloco | D | sala de rádio, torre de controle | ocasional |
| 13 | `radio_de_campanha` | O rádio e o telefone de campanha | objeto pequeno | R | ninho, acampamento, guarita, torre de vigia | ocasional |
| 14 | `mapa_de_operacoes` | O mapa de operações (sem letra) | bloco | R | sala de rádio, torre, barraca de comando | ocasional |
| 15 | `gerador_de_campanha` | O gerador de campanha | bloco | R | acampamento, bloqueio, garagem | ocasional; saqueado em metade |
| 16 | `antenas_da_base` | O mastro estaiado, a parabólica e o radar | estrutura | R | a base (o radar na aérea) | comum na base |
| 17 | `cunhetes_vazios` | Os cunhetes vazios | objeto pequeno | R | paiol, casamatas, ninhos | comum no paiol |
| 18 | `caixa_militar_aberta` | A caixa militar aberta, arrombada, desmanchada | variante | R | acampamento, ninho, paiol | ocasional |
| 19 | `paiol_arrombado` | O paiol arrombado (e o lacrado) | cena | D + R | o paiol de toda base | por base |
| 20 | `plataforma_de_manutencao` | A plataforma de manutenção | bloco (A) | D | hangar do caça, garagem, hangar civil | ocasional |
| 21 | `extintor_sobre_rodas` | O extintor sobre rodas | bloco | R | heliponto, linha de voo, hangar, tanques | ocasional |
| 22 | `turbina_no_berco` | A turbina do caça no berço | veículo (PECA) | C | hangar do caça, hangar civil | ocasional |
| 23 | `pa_do_rotor` | A pá do rotor solta | veículo (PECA) | C | junto do helicóptero sem rotor, queda | ocasional |
| 24 | `caca_em_manutencao` | O caça em manutenção | variante | C | hangar do caça, linha de voo | ocasional |
| 25 | `carrinho_de_partida` | O carrinho de partida | veículo (MAQUINA) | C | linha de voo, hangar, pátio civil | ocasional |
| 26 | `console_de_radar` | O console de radar | bloco | D | torre de controle, sala de rádio | ocasional |
| 27 | `helicoptero_amarrado_e_de_resgate` | O helicóptero amarrado, o de resgate, o escorado | variante | C | helipontos, garagem aérea | ocasional |
| 28 | `cadeira_de_campanha` | A cadeira de campanha | bloco | R | acampamento, ninho, guarita | ocasional |
| 29 | `rede_de_camuflagem` | A rede de camuflagem | bloco | R | ninhos, casamatas, pátio, acampamento | ocasional |
| 30 | `ourico` | O ouriço e o dente de concreto | bloco | R | bloqueios, portaria das bases | ocasional |
| 31 | `sacos_de_areia_rasgados` | Os sacos baixos, rasgados e soltos | variante | R | ninhos, casamatas, guaritas | comum |
| 32 | `acampamento_desmontado` | O acampamento desmontado e a barraca arriada | cena | R | acampamentos | rara |
| 33 | `bloqueio_rompido` | O bloqueio rompido | cena | R + C | bloqueios das entradas | rara |
| 34 | `pertences_largados` | Os pertences largados na revista | cena | C + D + R | bloqueios das entradas | rara |
| 35 | `pista_de_obstaculos` | A pista de obstáculos | estrutura | R | batalhão, base aérea | ocasional |
| 36 | `caminhao_tanque_militar` | O caminhão-tanque militar | veículo | C | pátio, tanques, linha de voo | ocasional |
| 37 | `caminhao_com_shelter` | O caminhão com o shelter: comunicações e ambulância | veículo | C | pátio, antenas, barraca hospital | ocasional |
| 38 | `reboque_militar` | O reboque militar: carga, tanque, gerador, cozinha, torre de luz | veículo | C | pátio, acampamento, bloqueio | ocasional |
| 39 | `viaturas_carregadas` | As viaturas carregadas (jipe, caminhão, blindado) | variante | C | pátio, garagem, bloqueio | por acessório |
| 40 | `queda_de_helicoptero` | A queda do helicóptero | cena | R + C | o ermo perto das bases | raríssima |

As contas: 1 capacidade; 11 blocos novos das Ruínas, 6 da decoração; 4 variantes de blocos (2 da decoração, 2 das Ruínas) e 3 dos
veículos; 6 cenas; 3 estruturas; 6 veículos novos (2 peças, 1 máquina, 3 militares). Por área do foco: os alojamentos 6, o refeitório 2, a
enfermaria de campanha 2, as comunicações 5, o paiol 3, o hangar 4, a torre de controle 1, o heliponto 3, o acampamento e o bloqueio 7, a
base 1, os veículos 5, mais a capacidade.

## As fichas

### Os alojamentos, o refeitório e a enfermaria de campanha

#### 1. Os interiores da base (`interiores_da_base`, capacidade, D)
- **Onde:** todos os prédios das bases: os alojamentos (1 a 5), o refeitório, o paiol, a garagem das viaturas (o hangar do batalhão e da
  base aérea), os hangares dos caças (até 3), a torre de controle, as guaritas da portaria e a casinha de comunicações (a ficha 16).
- **O que é:** a conta do `InterioresDaIndustria` copiada para a base (um `InterioresDaBase`): a obra pronta do núcleo (a `Obra` da
  `PlantaDaBase`, a mesma do pacote indústria) vira o Volume, o `Comodos` acha os cômodos e o NOME DA PARTE do `DesenhosDaBase` dá o
  ambiente: o salão do alojamento (16 a 20 × 7 de dentro, nos dois andares), o térreo do refeitório (14 × 10, a receita REFEITORIO de hoje),
  o paiol (7 × 5, 3 de pé-direito), a garagem (24 a 28 × 20 a 24, a frente aberta), o hangar do caça (~17 × 14 debaixo do arco, em volta do
  caça), a cabine da torre de controle (5 × 5 no y 12) e o fuste (3 × 3), a guarita (2 × 2: a receita mínima de 1 ou 2 objetos) e a
  casinha de comunicações (6 × 4). Os ambientes novos no fim do `Ambiente`: ALOJAMENTO (o nome já reservado no estudo da parte 2),
  SALA_DE_RADIO, PAIOL, GARAGEM_MILITAR, HANGAR_DO_CACA, TORRE_DA_BASE e GUARITA_MILITAR. Com o pós-passe da parte 2 (o CIMA, o VAR e o EMP),
  que a indústria não tem; sem dois blocos (a obra girada: a regra da indústria); a barraca de lona fica de fora (o `Acampamento` já a
  enche). Só lê a obra: as Ruínas não mudam.
- **Variações (as receitas):** o ALOJAMENTO (os beliches nas duas paredes compridas com o corredor no meio, o baú no pé, o armário entre
  um par e outro, os coturnos e o equipamento soltos, o extintor e o relógio de hoje na parede); a SALA_DE_RADIO (as bancadas de rádio em
  fila, a giratória e o arquivo de hoje, o mapa, às vezes o console de radar); o PAIOL (as prateleiras porta-pallet de hoje, as caixas e os
  cunhetes emprestados, o extintor); a GARAGEM_MILITAR (a bancada, o carrinho de ferramentas, o compressor, o macaco, o quadro elétrico e
  os tambores de hoje, a plataforma, o gerador, a maca encostada); o HANGAR_DO_CACA (a plataforma, o extintor sobre rodas, a turbina, os
  tambores de hoje); a TORRE_DA_BASE (o console de radar, o painel de controle e a giratória de hoje, o mapa); a GUARITA_MILITAR (1 ou 2
  entre a cadeira de campanha, o rádio de campanha e o capacete); o 2º andar mobiliado como o térreo (visto da janela e do canto
  desabado); o prédio bombardeado com o tombado e o gasto no máximo.
- **Raridade:** estrutural: toda base que tem o prédio. A base já é rara: 35 de 247 metrópoles (14,2%) nos mundos de teste
  ([[16-as-bases-militares]], 16/10/2026) e 0,137 por círculo de 5 km (a auditoria da variação, 17/10/2026).
- **O que acrescenta:** a maior lacuna do foco: hoje o jogador entra no alojamento, no paiol ou na torre e acha o reboco e o concreto
  vazios; sem ela, nenhum móvel desta lista chega aos prédios da base.
- **Por que é novo:** inventário 3.2 (a base militar: "não (nenhum interior)"), 6.1 ("as obras da base não chegam à decoração; o
  ALOJAMENTO e a sala de rádio só têm o nome reservado") e 5.2 ("Não sabe hoje: pôr fora dos `Predio`").
- **Depende de:** o molde `InterioresDaIndustria` (mods/decoracao); as partes com nome da `PlantaDaBase` (a parte nova "guarita" na
  portaria, que hoje não tem nome); o gancho do chunk da indústria; o pós-passe (`Interiores.parteDois`) ligado na obra; as linhas novas no
  fim do `Ambiente`.

#### 2. O beliche do quartel (`beliche_do_quartel`, variante do `beliche`, D)
- **Onde:** o alojamento (novo); a cela continua com o beliche de antes.
- **O que muda:** o beliche de ferro de hoje (IG, 16 px, a cela) ganha a VAR do que fica em cima dos estrados: o ARRUMADO (o colchão de
  espuma cinza de 2 px com o cobertor verde-oliva esticado, a dobra de 2 px na cabeceira, o travesseiro achatado), o ENROLADO (o colchão
  enrolado e amarrado com o barbante, o rolo de 5 px no pé do estrado nu de molas), o DESFEITO (o cobertor embolado, uma ponta pendurada
  3 px para fora da cama de cima) e o DE ANTES (o colchão listrado nu da cela). E o estado novo DESPENCADO, no lugar do tombado que o beliche
  não tem: o estrado de cima solto de um lado, em diagonal de canto a canto, a ponta no chão e a outra presa na coluna, o colchão de baixo
  amassado debaixo dele. O gasto de hoje: a tinta oliva descascada até a ferrugem, a mola solta.
- **Variações:** o arrumado com o cobertor oliva; o colchão enrolado no estrado nu; o desfeito com o cobertor pendurado; o de antes (o da
  cela); o despencado, o estrado de cima em diagonal até o chão.
- **Raridade:** comum (define o alojamento: 60 a 80% das células das paredes compridas). A variante por cama: o arrumado 35%, o enrolado
  25%, o desfeito 30%, o de antes 10%. O despencado é ocasional: 6 a 10% dos beliches, até 25% no prédio bombardeado, nunca dois vizinhos.
- **O que acrescenta:** a fileira de beliches iguais seria a imagem mais "padrão" do jogo ([[nada-com-cara-de-padrao]]); a cama sorteada uma
  a uma quebra a fila, e o estrado caído é a variação que cria decoração nova, a do pedido.
- **Por que é novo:** o beliche existe (inventário 1.2, a 3ª leva: "de ferro", na cela, IG) sem variante (só 4 móveis têm VAR, seção 0) e
  sem tombado; o alojamento não existe (6.1).
- **Depende de:** a capacidade 1; o `BlocoMovelComVariante` no beliche; o terceiro estado desenhado como o despencado.

#### 3. O armário do soldado (`armario_do_soldado`, variante do `armario_de_aco`, D)
- **Onde:** o alojamento (entre um par de beliches e outro, ou em fila na parede do fundo), a sala de rádio, a garagem militar; o cinza de
  hoje continua na escola, na igreja, nos bombeiros e no galpão.
- **O que muda:** o armário de aço alto de hoje (IGT, G, A: 26 px) ganha a VAR: o CINZA de antes; o do QUARTEL (verde-oliva, duas portas
  estreitas com as venezianas de 3 fendas no alto, o porta-cadeado de argola de 1 px, a plaqueta de identificação em branco: o retângulo
  claro sem letra); o ABERTO E REVIRADO (uma porta escancarada a 100 graus, o cabide torto na barra, a farda de camuflagem de 2 tons caída
  no pé, a prateleira de cima vazia); o ARROMBADO (a porta arrancada no chão ao lado, um pano de chapa de 1 px, o porta-cadeado torto). O
  gasto: a ferrugem nas quinas, a mancha de mão na porta.
- **Variações:** o cinza de antes; o verde-oliva fechado com o porta-cadeado; o aberto com a farda caída no pé; o arrombado com a porta no
  chão; o tombado de hoje.
- **Raridade:** comum no alojamento (1 a cada 2 beliches, ~40% das células da parede); o aberto 25% e o arrombado 10%; ocasional na sala
  de rádio e na garagem (1 ou 2 em 20 a 40% delas).
- **O que acrescenta:** o armário fechado em fila é padrão; o aberto com a farda no chão conta que alguém procurou o que tinha dentro, sem
  mostrar arma nenhuma.
- **Por que é novo:** o `armario_de_aco` existe (inventário 1.2, a 2ª leva) sem variante; o "armário de soldado" foi proposto no plano da
  decoração e nunca feito (5.5, `docs/design/estudos/expansao/decoracao.md` §2): aqui vira a variante, sem bloco novo (um desenho por
  objeto real).
- **Depende de:** a capacidade 1; a VAR num móvel guardado (hoje o `BlocoGuardado` não tem variante: a classe que junta os dois, a
  conferir).

#### 4. Os coturnos (`coturnos`, objeto pequeno, R)
- **Onde:** o alojamento (ao pé e debaixo do beliche), a barraca do acampamento (ao lado do catre), a barraca grande, a guarita, a sala de
  rádio; a cena 7.
- **O que é:** o par de botas de cano alto: cada pé de 4 × 7 px de base e 7 px de alto (o cano de 4 px), o couro preto fosco ou o
  marrom-areia (o de deserto), a sola de borracha de 1 px com os cravos, o cadarço solto com as duas pontas de 1 px no chão. O gasto: o
  couro rachado e cinza de pó, a sola descolando na ponta (o vão de 1 px). Sem marca. SC e P, como os miúdos do lixo.
- **Variações:** o par de pé lado a lado; um de pé e o outro caído de lado; os dois caídos cruzados; um pé só (o outro sumiu); o par
  marrom-areia; o par com o cano dobrado.
- **Raridade:** ocasional: ao pé de 15 a 30% dos beliches (nunca em todos), em 1 de cada 3 barracas; na partida às pressas, até 60% dos
  beliches do prédio.
- **O que acrescenta:** o dono pediu os coturnos; é o objeto que mais diz "aqui dormia um soldado" sem pôr ninguém ([[sem-mobs-comuns]]),
  e é um miúdo com volume que se distingue (o pedido do lixo de verdade).
- **Por que é novo:** não existe calçado nenhum (inventário 1.2, os 138 móveis; 2.6, o acampamento: catre, mesa, galões, caixa, varal,
  lixo).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares`, `lab/gera_militar.py`), porque o `Acampamento` o põe; a decoração empresta no
  alojamento (a capacidade 1).

#### 5. O baú de pé de cama (`bau_de_pe_de_cama`, bloco, G, D)
- **Onde:** o alojamento (no pé dos beliches), a sala de rádio; o guardado do alojamento (o baú das Ruínas que cair ali vira ele).
- **O que é:** o baú de campanha de 14 × 8 px de base e 9 de alto: o compensado verde-oliva (um tom mais escuro que a caixa militar), as
  cantoneiras de chapa de 2 px nos 8 cantos, as alças de corda nas pontas, o fecho de pressão com a argola do cadeado; a tampa abre como a
  do baú (o inventário de 27). O gasto: a tinta lascada até a madeira clara, a cantoneira enferrujada, a tampa empenada (a fresta de 1 px).
  Nenhum estêncil, nenhuma letra.
- **Variações:** fechado com a argola do cadeado; aberto com a tampa em pé e o forro vazio; arrombado com a tampa caída ao lado e o fecho
  arrancado; tombado de lado com a tampa entreaberta; o de madeira crua envernizada (raro).
- **Raridade:** ocasional: no pé de 30 a 50% dos beliches; o guardado do alojamento em 60% (o resto, o armário); o arrombado 15%.
- **O que acrescenta:** o guardado novo que o loot overhaul pede ([[loot-overhaul-futuro]]: armários, estantes, gabinetes, mesas e bolsas,
  sem o baú do jogo) e o ritmo da fileira dos beliches.
- **Por que é novo:** não existe (inventário 1.2); os guardados de hoje (1.5) não têm alojamento, e na base o baú e o barril das Ruínas só
  viram a bancada e o tambor do tipo sem ambiente.
- **Depende de:** a capacidade 1; o `BlocoGuardado` de hoje; o loot: o que a receita põe nasce vazio, e o baú das Ruínas leva o dele (o loot
  "militar" ficou no corte do [[16-as-bases-militares]]).

#### 6. O equipamento largado do soldado (`equipamento_de_soldado`, objeto pequeno, R)
- **Onde:** o alojamento, a guarita, a barraca do acampamento, a barraca grande, o ninho do bloqueio (o capacete), a garagem; o capacete de
  piloto no hangar do caça e na torre de controle.
- **O que é:** um miúdo de chão com 4 desenhos pela VAR (como o tampo da mesa de escritório): a MOCHILA de campanha de pé (8 × 5 px, 11 de
  alto, a lona oliva com os bolsos dos lados, as alças e o isolante cinza enrolado em cima); o SACO DE LONA deitado (o cilindro de 12 × 5 px,
  a boca amarrada, a alça); o CAPACETE de combate (a casca de 7 × 7 px e 4 de alto, oliva fosco com a capa de 2 tons ou a rede, a jugular
  solta); o CAPACETE DE PILOTO (branco ou cinza, a viseira escura descida, a mangueira da máscara de 1 px caída: vazio, nada de rosto). O
  gasto: a lona desbotada com o furo de 2 px, o capacete amassado e riscado. Sem emblema, sem bandeira. SC e P.
- **Variações:** a mochila de pé com o isolante; a mochila tombada de bruços; o saco de lona deitado; o capacete de boca para cima; o
  capacete de lado com a rede; o capacete de piloto com a viseira.
- **Raridade:** ocasional: 1 a 3 por alojamento (10 a 25% das células livres perto dos beliches), em 1 de cada 3 guaritas; o capacete em 30%
  dos ninhos; o de piloto em 1 de cada 4 hangares de caça e torres.
- **O que acrescenta:** os objetos pessoais que fazem do salão um lugar onde alguém viveu; o capacete no ninho vazio é a imagem do bloqueio
  largado, sem arma.
- **Por que é novo:** não existe mochila nem capacete militar (inventário 1.2: os `capacetes_no_gancho` são os de obra e de bombeiro, na
  parede; a MOCHILA da lista B da parte 2, 5.5, é a escolar e nunca foi feita: se o juiz quiser, ela vira a quinta forma deste bloco); o
  acampamento não tem objeto pessoal (2.6).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares`; a VAR num bloco das Ruínas é nova); a decoração empresta.

#### 7. A partida às pressas (`partida_as_pressas`, cena, D)
- **Onde:** um alojamento por base, no máximo.
- **O que é:** o salão de onde a tropa saiu correndo: os beliches desfeitos (o cobertor pendurado em 70%), os armários abertos e
  arrombados (80%), os baús abertos com a tampa em pé, os coturnos largados no corredor (um pé só aqui e ali), as mochilas tombadas e os
  sacos de lona no caminho, os papéis espalhados de hoje em 20 a 40% do chão livre, uma cadeira tombada. Nada quebrado de propósito: a
  bagunça de quem pegou o essencial e foi. A porta do térreo aberta.
- **Variações:** só o térreo revirado (o andar de cima arrumado); os dois andares; o colchão arrastado até a porta, barrando por dentro
  (rara); os capacetes deixados em fila no chão perto da porta.
- **Raridade:** rara: 1 em cada 4 bases, um prédio só (a regra da sala saqueada: no máximo uma por prédio). A sala saqueada mede 0,167 por
  caminhada de 10 km (a auditoria, 17/10/2026); esta fica muito abaixo, porque a base já é rara.
- **O que acrescenta:** uma história lida só pelos objetos, sem gente e sem arma, no lugar mais regular do jogo (o quartel).
- **Por que é novo:** o jogo tem uma cena rara de cômodo (inventário 1.4: a sala saqueada); as 9 propostas da parte 2 (5.5, B5) não têm
  nenhuma militar; o alojamento não existe (6.1).
- **Depende de:** a capacidade 1 e as fichas 2, 3, 4, 5 e 6; o sal das cenas (o da sala saqueada).

#### 8. O caldeirão basculante do rancho (`caldeirao_basculante`, bloco, D)
- **Onde:** o refeitório da base (a cozinha do fundo, ao lado do fogão industrial); também o refeitório do presídio e o da entrada da
  indústria.
- **O que é:** a panela industrial de 100 litros no berço: a cuba de inox de 14 px de diâmetro e 8 de fundo presa nos dois munhões entre os
  pés de tubo quadrado de 12 px, o volante da manivela (o aro de 5 px) num lado, o bico de despejo na frente, a tampa articulada aberta
  para trás. Apagada e SECA: o fundo com a crosta marrom (a mancha seca), nada dentro. O gasto: o inox fosco com as manchas brancas, a
  manivela enferrujada; o tombado: a cuba basculada até o fim, o bico para baixo, a tampa caída no chão (o disco de 1 px).
- **Variações:** a cuba de pé com a tampa aberta; a basculada com o bico para baixo; a sem tampa; a com o volante arrancado; o par lado a
  lado (as vizinhas emendam a bateria).
- **Raridade:** ocasional: em 40 a 60% dos refeitórios da base (1 ou 2, sempre na parede da cozinha); em 30% dos do presídio e da indústria.
- **O que acrescenta:** é a máquina que separa a cozinha de quartel da de restaurante e dá peso de cozinha de verdade ao bandejão.
- **Por que é novo:** a cozinha do refeitório de hoje tem o fogão industrial, o balcão do bandejão e a geladeira (inventário 1.3); o buffet
  aprovado (5.4) é o balcão térmico, outro objeto.
- **Depende de:** a capacidade 1 (a base); a receita do REFEITORIO de hoje (o presídio; a indústria, só pela receita do chão, sem a parte 2).

#### 9. O carrinho porta-bandejas (`carrinho_porta_bandejas`, bloco, A, D)
- **Onde:** o refeitório da base, o do presídio e o da indústria (perto do balcão do bandejão).
- **O que é:** a estante de inox de rodinhas: 12 × 14 px de base e 26 de alto (A), as 8 corrediças de cantoneira dos dois lados, as
  bandejas estampadas de 6 divisões (o retângulo de 10 × 12 px com os vincos) em 2 a 5 delas, os 4 rodízios. O gasto: as corrediças tortas,
  as bandejas amassadas e manchadas, uma roda faltando (adernado 1 px). O tombado: deitado de costas, as bandejas espalhadas em leque no
  chão à frente (3 a 5 bandejas de 1 px).
- **Variações:** cheio; com 2 bandejas; vazio; adernado sem uma roda; tombado com as bandejas espalhadas.
- **Raridade:** ocasional: em 30 a 50% dos refeitórios (1, perto do balcão); o tombado em 20% deles.
- **O que acrescenta:** o bandejão que se reconhece de quartel, presídio e fábrica; as bandejas no chão são a variação "espalhada" do pedido.
- **Por que é novo:** as bandejas eram só a variante B das mesas da lanchonete e do refeitório (inventário 5.5, nunca feita); não existe
  estante de bandejas (1.2).
- **Depende de:** a capacidade 1; a receita do REFEITORIO de hoje.

#### 10. A maca de campanha (`maca_de_lona`, bloco, R)
- **Onde:** a barraca grande hospital, a garagem militar (encostada), a enfermaria de campanha da base (o térreo de um alojamento, em 15% das
  bases); desenhada na ambulância militar e no helicóptero de resgate (as fichas 27, 37 e 39).
- **O que é:** os dois varões de alumínio de 15 px ao longo do bloco (como o catre de hoje, que também cabe num bloco), a lona verde-oliva de
  12 × 6 px esticada entre eles, as duas travessas de abrir, os 4 pezinhos de 1 px; no chão fica a 2 px, nos cavaletes (as duas tesouras de
  tubo em X) a 8 px. O gasto: a lona manchada de pó e de óleo, rasgada no meio (o furo de 3 px), o varão amassado. De pé encostada na
  parede (A) ou dobrada (os varões juntos, a lona enrolada).
- **Variações:** deitada no chão; nos cavaletes em X; de pé encostada na parede; dobrada; rasgada, só a armação.
- **Raridade:** ocasional: 2 a 6 por barraca hospital; em 1 de cada 3 garagens; a enfermaria de campanha em 15% das bases.
- **O que acrescenta:** a "enfermaria de campanha" do foco precisa do objeto que a separa da enfermaria do hospital.
- **Por que é novo:** a maca aprovada para a próxima rodada (inventário 5.4) é a de rodas com o lençol, do hospital: outro objeto; o
  acampamento só tem o catre (2.6).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares` e o `Material`), porque a barraca grande o põe; a decoração empresta; a ficha 11.

#### 11. A barraca grande de campanha (`barraca_grande`, estrutura, R)
- **Onde:** os acampamentos das bases (1 em 35% dos batalhões e das bases aéreas, em 15% dos postos), num lugar livre do núcleo, de frente
  para a portaria; nunca nos bloqueios das rodovias.
- **O que é:** a barraca de duas águas com paredes: 6 de largura × 8 a 10 de fundo, as paredes de lona de pé com 2 blocos (a parede da
  `Lona` de hoje), o teto em rampa até a cumeeira a 4 do chão (o jogador anda de pé dentro), as varas de pé a cada 3 nas paredes compridas e
  no meio, a entrada de 2 com a aba enrolada em cima. A vocação pelo sorteio: o HOSPITAL (a cruz vermelha no quadrado branco no teto dos
  dois lados e na aba, a forma nova da lona; dentro, 4 a 8 catres em duas fileiras, as macas nos cavaletes, as caixas, os galões); o COMANDO
  (as mesas dobráveis emendadas com o rádio de campanha, as cadeiras de campanha, o mapa no cavalete; o gerador do lado de fora com o cabo
  até a porta); o DORMITÓRIO (só os catres e os coturnos). A lona verde-oliva ou areia, desbotada, com os remendos.
- **Variações:** a hospital com a cruz vermelha; a de comando com o mapa e o rádio; o dormitório; a arriada (as varas do meio quebradas, a
  lona caída por cima de tudo, só as pontas de pé); a rasgada com o teto aberto.
- **Raridade:** ocasional: as chances de cima, 1 por base no máximo; cada vocação um terço; a arriada em 25% (mais no estado ruim).
- **O que acrescenta:** conserta o que o doc das bases diz que ficou fraco (a barraca baixa, onde só se entra agachado) e dá o lugar da
  enfermaria de campanha e do comando; muda a silhueta do acampamento.
- **Por que é novo:** só existe a barraca baixa de 4 × 5 ou 6 com a cumeeira a 2 (inventário 2.6; [[16-as-bases-militares]], "O que ficou
  fraco": "o jogador não fica de pé dentro dela"); a enfermaria de campanha não existe (6.1).
- **Depende de:** o `Acampamento` e o `DesenhosDaBase` (a parte nova depois de tudo: os sorteios de antes não mudam); a lona com a cruz (a
  arte por código; a cruz liberada pelo dono em 07/10/2026, [[respostas-do-ajuste-m4a]]); as fichas 10, 13, 14, 15 e 28; o arriado da 32.

### A sala de comunicações e rádio

#### 12. A bancada de rádio (`bancada_de_radio`, bloco, D)
- **Onde:** a sala de rádio (a casinha de comunicações da ficha 16), a cabine e o fuste da torre de controle da base aérea.
- **O que é:** a mesa de aço de 16 px com o bastidor em cima: duas caixas de rádio verde-oliva empilhadas (14 × 6 × 5 px cada), os
  mostradores redondos de 2 px (o vidro sujo, só os riscos, nenhum número), 6 botões, o fone de gancho preto pendurado pelo fio espiral de
  1 px, o fone de ouvido largado no tampo, a chave de Morse (o pino de 1 px). Apagada. O gasto: a tinta riscada, o mostrador trincado, o
  fio arrebentado pendurado. Pede o bloco de cima, como a bancada de ferramentas. Sem letra nem número.
- **Variações:** completa com os dois rádios e o fone; saqueada (o bastidor vazio, as corrediças e os cabos cortados); com um rádio só e o
  buraco do outro; com o fone caído no chão pelo fio; com os papéis no tampo.
- **Raridade:** ocasional: 2 a 4 na sala de rádio (a fila na parede), 1 na cabine da torre em 60%; a saqueada em 40%.
- **O que acrescenta:** a cara da sala de comunicações do foco; a saqueada lê a lore (a energia é a moeda: o que é elétrico some primeiro)
  sem acrescentar nada a ela ([[lore-intocavel]]).
- **Por que é novo:** não existe rádio (inventário 1.2); o "rádio de base" foi uma variante proposta do tampo da mesa de escritório (o
  estudo da parte 2, B3, G1) e não entrou na V6 de hoje; o `painel_de_controle` é o de botões da sala de controle, outro objeto.
- **Depende de:** a capacidade 1 (a SALA_DE_RADIO e a TORRE_DA_BASE); o `BlocoMovelComVariante`; o "pede o bloco de cima" de hoje.

#### 13. O rádio e o telefone de campanha (`radio_de_campanha`, objeto pequeno, R)
- **Onde:** o ninho do bloqueio, o chão ao lado da mesa do acampamento, a barraca de comando, a guarita, a casamata, a cabine da torre de
  vigia, o chão da sala de rádio.
- **O que é:** um miúdo de chão com 4 desenhos (a VAR): o RÁDIO DE MOCHILA (a caixa oliva de 7 × 4 × 9 px na armação de tubo, 3 botões e o
  mostrador em cima, a antena de chicote de 1 px com 18 px dobrada e caída, o fone caído pelo fio espiral); o TELEFONE DE CAMPANHA (a caixa
  de couro marrom-oliva de 6 × 4 × 5 px com a manivela e o fone no gancho); o CARRETEL de fio (o tambor de 6 px no suporte de tubo com a
  manivela, o fio preto de 1 px correndo 4 px no chão até a borda); o RÁDIO ABERTO (a tampa solta ao lado, as placas e os fios para fora: o
  saque do que era elétrico). O gasto: a tinta gasta até o metal, o couro rachado, a antena torta. Apagado, sem letra. SC e P.
- **Variações:** o rádio de mochila com a antena dobrada; o rádio deitado com a antena esticada no chão; o telefone com o fone no gancho; o
  telefone com o fone fora do gancho; o carretel com o fio puxado; o rádio aberto e saqueado.
- **Raridade:** ocasional: em 30 a 40% dos ninhos (o rádio ou o telefone), 1 por barraca de comando, em 1 de cada 3 guaritas; o aberto em 1
  de cada 3.
- **O que acrescenta:** o objeto do último soldado no posto; o telefone no ninho e o carretel na barraca ligam os dois sem arma nenhuma.
- **Por que é novo:** não existe rádio nem telefone (inventário 1.2 e 2.6: o ninho é o U de sacos, a caixa e o lixo); a guarita e as
  casamatas são vazias (6.1).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares`; a VAR num bloco das Ruínas) e o `Material`, para o `Acampamento` e a torre de vigia;
  a decoração empresta.

#### 14. O mapa de operações (`mapa_de_operacoes`, bloco, R)
- **Onde:** a sala de rádio, a cabine da torre de controle, a barraca de comando (no cavalete).
- **O que é:** o painel de 16 × 12 px: o fundo creme amarelado com as CURVAS DE NÍVEL em marrom claro (as linhas fechadas de 1 px), a
  QUADRÍCULA de 4 px em cinza, as estradas em vermelho e as manchas verdes; por cima, o acetato com as SETAS e os círculos a pincel (vermelho
  e azul, só formas) e 3 a 6 alfinetes de cabeça colorida (1 px). Nenhuma letra, número nem coordenada. Na parede: no bloco de cima do piso,
  SC (como o quadro); as vizinhas emendam (a carta de 2 ou 3, a costura da longarina). No cavalete: o mesmo painel no tripé de tubo de 24 px
  (A). O gasto: o papel desbotado e ondulado, um canto descolado e caído (o triângulo de 4 px dobrado).
- **Variações:** o mapa inteiro; a carta grande de dois ou três emendados; o rasgado com o canto pendurado; o arrancado (só os alfinetes e o
  retângulo mais claro na parede); no cavalete de tubo; o cavalete caído.
- **Raridade:** ocasional: em 60% das salas de rádio, 40% das cabines das torres de controle, 1 por barraca de comando; o arrancado em 20%.
- **O que acrescenta:** o objeto que diz "comando" sem uma palavra; as setas e os alfinetes contam uma operação que ninguém terminou.
- **Por que é novo:** na parede só existem o quadro de manchas "sem desenho que se reconheça", os quadros branco e negro limpos, o relógio, o
  extintor e o espelho (inventário 1.2); o mural de avisos da lista B (5.5) é a cortiça com os papéis; não existe mapa.
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares`) com as formas parede e cavalete (a barraca de comando o põe); o CIMA da parte 2 na
  capacidade 1 (o empréstimo na parede, como o varal); a regra das emendas (a da longarina).

#### 15. O gerador de campanha (`gerador_de_campanha`, bloco, R)
- **Onde:** ao lado da barraca de comando e da hospital, a guarita da portaria (do lado de fora), atrás dos sacos do ninho, a garagem
  militar, debaixo da janela da sala de rádio, o pé do mastro de antena.
- **O que é:** o grupo gerador de 1 bloco: o motor e o alternador (14 × 9 px) dentro da armação de tubo de 16 × 10 × 11 px com as alças, o
  tanque de 10 × 6 px em cima com a tampa, o escapamento de 1 px pelo lado, o painel com 4 tomadas e o mostrador sem número, o cabo preto
  enrolado na armação; verde-oliva ou o amarelo de obra (30%). Apagado (o mundo não tem energia). O gasto: a tinta queimada de sol, o
  escapamento enferrujado, a tampa do tanque aberta. O SAQUEADO: o alternador arrancado (o vão na armação, os fios cortados para fora) e o
  cabo levado.
- **Variações:** inteiro com o cabo enrolado; o cabo desenrolado no chão até a barraca; o saqueado sem o alternador; tombado de lado na
  armação; o amarelo de obra; coberto com o pano de lona amarrado.
- **Raridade:** ocasional: em 40% dos acampamentos das bases, 20% dos bloqueios, 30% das garagens; o saqueado em metade deles.
- **O que acrescenta:** o objeto que mais conversa com a lore (a energia é a moeda): o gerador sem o alternador conta quem passou depois,
  sem palavra; dá volume e cor ao acampamento.
- **Por que é novo:** não existe gerador nenhum (inventário 1.2, 2.4 e 2.6: a energia de hoje são os postes, a cruzeta, os fios e as
  subestações); o holofote dos bloqueios não está ligado a nada.
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares` e o `Material`); a decoração empresta na garagem; a forma rebocável é a da ficha 38.

#### 16. As antenas da base (`antenas_da_base`, estrutura, R)
- **Onde:** a base: o mastro em todo porte (com a casinha ao pé), a parabólica no batalhão e na base aérea, o radar só na base aérea (entre
  a torre de controle e a pista).
- **O que é:** o MASTRO de treliça: a coluna de 1 bloco (a treliça cruz de hoje nas 4 faces) de 18 a 26 de alto, os 3 estais de cabo (os
  fios da 1E) até os blocos de concreto a 8 do pé, as varetas do dipolo no alto (o tubo deitado de 3); ao pé, a CASINHA de comunicações (o
  prédio simples de 8 × 6, 1 andar, de concreto: a SALA_DE_RADIO da capacidade 1). A PARABÓLICA: o prato de chapa de 3 × 3 em degraus,
  inclinado, no pedestal de concreto, o braço do alimentador. O RADAR de vigilância: a antena de grade curva de 6 × 2 no pedestal, em cima da
  casinha de concreto de 4 × 4 e 2 de alto, parado no último giro. Tudo apagado e parado (o radar não gira: as animações por último).
- **Variações:** o mastro inteiro com os estais; o mastro partido (a metade de cima no chão ao lado, os estais frouxos); o mastro caído
  deitado; a parabólica inteira; a parabólica rachada (um gomo faltando); o radar no pedestal; o radar tombado no chão, torto.
- **Raridade:** o mastro em 70% das bases (1), a parabólica em 50% dos batalhões e das bases aéreas, o radar em 80% das bases aéreas; o
  caído em 25% (mais no estado ruim).
- **O que acrescenta:** a silhueta da base vista de longe (hoje só as torres de vigia e o mastro sem bandeira sobem) e a sala de
  comunicações num prédio onde se entra.
- **Por que é novo:** o desenho da base não tem antena (inventário 2.15: a torre de controle tem só "a antena de tubo"); não existe radar
  nem parabólica; a torre estaiada e o estai foram cortes da 1E (5.5).
- **Depende de:** o `DesenhosDaBase` (as partes novas no fim, o `achar`); o `Material` de hoje (a treliça, o tubo, a chapa, a grade, o
  concreto); os fios da 1E para os estais (sem eles, o mastro sem estai); a capacidade 1 (a casinha).

### O paiol vazio

#### 17. Os cunhetes vazios (`cunhetes_vazios`, objeto pequeno, R)
- **Onde:** o paiol, as casamatas, o ninho do bloqueio, a garagem militar.
- **O que é:** as latas de aço verde-oliva de tampa de alavanca: cada uma de 10 × 4 px de base e 7 de alto, a alça de 1 px em cima, a trava
  da tampa num lado, as nervuras; em pilha de 2 ou 3 (a de cima desencontrada) ou soltas. VAZIAS: a aberta mostra o fundo escuro, nada
  dentro. O gasto: a ferrugem nas bordas, a lata amassada, a borracha da tampa ressecada. Sem estêncil, sem número. A solta é P; a pilha de
  3, meia colisão.
- **Variações:** a pilha de 3 fechada; a pilha de 2 com a de cima aberta e a tampa em pé; uma lata deitada com a tampa solta ao lado; as
  latas espalhadas; a lata amassada sem a tampa.
- **Raridade:** comum no paiol (20 a 40% do chão livre); ocasional nas casamatas e nos ninhos (30%) e na garagem (15%).
- **O que acrescenta:** o paiol vazio do foco precisa de objeto, e o objeto é o vazio: a lata aberta sem nada diz mais que a cheia.
- **Por que é novo:** a "caixa de munição vazia" do ninho é a `caixa_militar` de madeira (inventário 2.6; o `Acampamento.ninho` põe a
  CAIXA_MILITAR); não existe a lata de aço; o paiol não tem interior (6.1).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares` e o `Material`); a capacidade 1 (o paiol); a cena 19.

#### 18. A caixa militar aberta (`caixa_militar_aberta`, variante da `caixa_militar`, R)
- **Onde:** o acampamento, o ninho do bloqueio, o paiol, a garagem, os pertences largados.
- **O que muda:** a caixa de hoje (a madeira oliva com o ferro, só o rumo) ganha a FORMA: a FECHADA de hoje; a ABERTA (a tampa em pé a 110
  graus, o fundo com a PALHA de embalagem, as fibras de 1 px cor de palha, e nada dentro); a TAMPA NO CHÃO (a tábua de 14 × 1 px ao lado); a
  ARROMBADA (uma tábua do lado arrancada, o vão de 3 px, os pregos tortos, a palha caída em leque no chão); a DESMANCHADA (só 3 ou 4 tábuas
  espalhadas e a armação de ferro torta). O gasto de hoje: a madeira cinza de sol, o ferro enferrujado.
- **Variações:** a fechada de hoje; a aberta com a palha; a aberta com a tampa no chão; a arrombada com a palha espalhada; a desmanchada em
  tábuas.
- **Raridade:** no acampamento das bases, a aberta 40% e a arrombada 15%; no paiol arrombado, quase todas abertas; nos bloqueios, a fechada
  continua a mais comum (60%).
- **O que acrescenta:** a caixa sempre fechada é o padrão do acampamento; a aberta e a desmanchada são o "espalhado" e o "saqueado" do
  pedido.
- **Por que é novo:** a `caixa_militar` existe só com o rumo (inventário 2.6); não existe palha de embalagem.
- **Depende de:** a forma no bloco (`BlocosMilitares`, `lab/gera_militar.py`; o `Material` com a forma no extra, como a LONA); o
  `Acampamento` sorteando a forma.

#### 19. O paiol arrombado e o lacrado (`paiol_arrombado`, cena, D + R)
- **Onde:** o paiol de toda base (1 por base).
- **O que é:** duas leituras do mesmo bunker de 7 × 5. O ARROMBADO (a regra): a porta de aço de duas folhas arrancada (uma deitada no chão
  de fora, a 2 da entrada; a outra torta, aberta), o vão escuro; dentro, as prateleiras porta-pallet de hoje vazias e duas tombadas, as
  caixas militares abertas, arrombadas e desmanchadas, os cunhetes espalhados e abertos, a palha no chão, o extintor de hoje caído. O
  LACRADO (raro): a porta fechada e inteira, e dentro tudo em ordem e vazio: as caixas fechadas em fila nas prateleiras, os cunhetes
  empilhados (vazios: quem abre não acha nada).
- **Variações:** o arrombado com a porta no chão; o arrombado com a porta só torta; o lacrado em ordem; o meio enterrado (a terra entrando
  pela porta, a rampa de entulho até 1/3 do chão).
- **Raridade:** o paiol existe em toda base: o arrombado em 75%, o lacrado 15%, o enterrado 10%; fica raro por ser da base.
- **O que acrescenta:** o dono pediu o paiol vazio: o vazio precisa de leitura, e a porta no chão com as caixas abertas conta o saque sem
  mostrar o que foi levado.
- **Por que é novo:** o paiol é um bunker sem nada dentro (inventário 2.15; [[16-as-bases-militares]]: "o bunker de concreto com a porta
  de aço, o entulho em rampa nos lados, os sacos de areia na frente"); a única cena rara do jogo é a sala saqueada (1.4).
- **Depende de:** a capacidade 1 (o PAIOL); as fichas 17 e 18; o `DesenhosDaBase.paiol` (a folha do PORTAO deitada fora, pela semente da
  base).

### O hangar, a torre de controle e o heliponto

#### 20. A plataforma de manutenção (`plataforma_de_manutencao`, bloco, A, D)
- **Onde:** o hangar do caça (ao lado do nariz ou da asa), a garagem militar (ao lado do caminhão); também o hangar do aeroporto civil.
- **O que é:** a escada-plataforma de aço amarelo-segurança: a base de 14 × 14 px com os 4 rodízios, 4 degraus de chapa xadrez até o
  patamar de 8 × 8 px a 22 px do chão, o guarda-corpo de tubo de 1 px nos 3 lados até 30 px (A). O gasto: o amarelo descascado até o cinza,
  a ferrugem na chapa xadrez, um rodízio torto (inclinada 1 px). O tombado: deitada de lado, o guarda-corpo amassado.
- **Variações:** a amarela de pé; a cinza sem tinta; o guarda-corpo arrancado de um lado; tombada de lado; encostada na parede.
- **Raridade:** ocasional: 1 ou 2 em 60% dos hangares de caça, 1 em 40% das garagens; em 30% dos hangares civis.
- **O que acrescenta:** o hangar do foco ("ferramentas, peças de avião, carrinhos") só tem tambores; a escada amarela ao lado do caça é o que
  faz ler "hangar de manutenção".
- **Por que é novo:** o hangar não tem móvel (inventário 3.1 e 6.2: "todos só com os guardados"); a escada de abrir da lista B (5.5) é a
  de alumínio, outro objeto.
- **Depende de:** a capacidade 1 (o HANGAR_DO_CACA e a GARAGEM_MILITAR); no civil, a linha do HANGAR no `Ambiente.POR_NOME` (hoje NENHUM).

#### 21. O extintor sobre rodas (`extintor_sobre_rodas`, bloco, R)
- **Onde:** a beira dos helipontos, a linha de voo (1 a cada 2 ou 3 vagas), a boca do hangar do caça, os tanques deitados, a garagem;
  também o pátio do aeroporto civil e o heliponto do hospital.
- **O que é:** o cilindro vermelho de 50 kg, de 8 px de diâmetro e 18 de alto, inclinado na armação de tubo com as 2 rodas de 6 px e o pé de
  apoio, a válvula em cima, a mangueira preta enrolada no suporte (o rolo de 4 px) e o bico. O gasto: o vermelho desbotado até o rosa, a
  ferrugem no pé, um pneu murcho (adernado), a mangueira rachada caída no chão.
- **Variações:** de pé com a mangueira enrolada; com a mangueira caída; tombado de costas com as rodas para o alto; sem uma roda,
  adernado; o desbotado quase rosa.
- **Raridade:** ocasional: em 70% dos helipontos, 1 a cada 2 ou 3 vagas ocupadas da linha de voo (nunca todas), 50% dos hangares de caça,
  40% dos tanques.
- **O que acrescenta:** o objeto mais fiel de uma linha de voo de verdade; o vermelho marca o cinza do concreto; serve o heliponto do foco.
- **Por que é novo:** o extintor de hoje é o pequeno de parede (inventário 1.2, a parte 2: "vermelho, no suporte, embaixo, perto da porta");
  a linha de voo e o heliponto não têm objeto (2.15).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares`, ou o do aeroporto) e o `Material`; o `DesenhosDaBase` (o heliponto, a linha de voo,
  os tanques); a decoração empresta no hangar e na garagem.

#### 22. A turbina do caça no berço (`turbina_no_berco`, veículo, PECA, C)
- **Onde:** o hangar do caça (ao lado do caça sem a turbina, ou sozinha num hangar vazio), o pátio do transporte (a carga); a forma larga no
  hangar do aeroporto civil.
- **O que é:** o motor a jato fora do avião, sem a nacele: o cilindro de 1,0 × 4,0 m (16 × 64 px de lado), o anel da entrada com o disco do
  fan (as pás em leque de 1 px), o corpo com os anéis e os tubos, a tubeira de pétalas atrás; deitado no berço de tubo amarelo com 4 rodas e
  a barra de puxar. O gasto: o tom azulado de calor e a fuligem na tubeira (o queimado estático, sem chama: [[sem-fogo-nem-lava]]), as pás
  tortas, o berço enferrujado. A forma larga: o fan de 1,6 m, curta (a do jato civil).
- **Variações:** a do caça no berço amarelo; deitada no chão sem o berço, calçada com 2 cunhas; a do jato civil, de fan largo; a desmontada
  (o corpo aberto, a metade de cima ao lado); o berço vazio, só a armação com as rodas.
- **Raridade:** ocasional: em 35% dos hangares de caça (com o caça sem turbina em metade deles), 15% dos hangares civis; o berço vazio 10%.
- **O que acrescenta:** "as peças de avião" do foco; o motor fora do avião é a imagem mais forte de hangar de manutenção.
- **Por que é novo:** as peças soltas de hoje são a roda, a perna, as poltronas, o contêiner de porão, o painel, a porta, o escombro e as do
  carro (inventário 4.1, PECA); os `AVIAO_*_MOTOR` são a nacele presa na asa dos aviões de linha, não o motor solto; o caça não mostra motor
  (4.2).
- **Depende de:** o modelo (`lab/veiculos/peca_turbina.py`, dentro da régua dos 10 m) e a PECA no fim do enum; o `NaBase` (as células livres
  do hangar); a ficha 24 (o caça sem turbina).

#### 23. A pá do rotor solta (`pa_do_rotor`, veículo, PECA, C)
- **Onde:** em volta do helicóptero sem o rotor (o arrancado de hoje) e do destruído; a queda de helicóptero; os cavaletes da garagem da base
  aérea.
- **O que é:** a pá do rotor principal de 7 m (metade do rotor de 14 m): o aerofólio de 0,5 m de corda e 4 px de espessura, cinza-escuro ou
  verde-oliva, a faixa da ponta em amarelo (só cor), o punho de metal da raiz com os furos, a ponta de chapa. Deitada no chão, torta
  (dobrada para cima no meio, 15 graus) ou partida em duas (a ponta a 1 a 3 blocos). Nos cavaletes: 2 ou 3 pás retas lado a lado em 2
  cavaletes de tubo. O gasto: a pintura descascada, a ponta lascada, a raiz arrancada com os parafusos.
- **Variações:** inteira deitada; torta; partida em duas; nos cavaletes; cravada inclinada no chão (só na queda).
- **Raridade:** ocasional: 1 a 3 pás em volta de 80% dos helicópteros sem rotor e na queda; os cavaletes em 20% das garagens da base aérea.
- **O que acrescenta:** hoje o rotor arrancado some no ar; as pás em volta contam a batida, e o dono pediu as partes espalhadas
  ([[props-junto-dos-veiculos]]).
- **Por que é novo:** o helicóptero tem o rotor inteiro, o torto ou nenhum (inventário 4.2; [[09-os-carros]]: "sem os dois, arrancado");
  não existe a peça solta dele (4.1).
- **Depende de:** o modelo (`lab/veiculos/peca_pa_do_rotor.py`) e a PECA no fim do enum; o junto do veículo (o molde do `JuntoDosCarros`)
  lendo o extra do rotor; o `NaBase`.

#### 24. O caça em manutenção (`caca_em_manutencao`, variante do CACA, C)
- **Onde:** o hangar do caça; a linha de voo (só a escada, as capas e os calços).
- **O que muda:** os acessórios novos do CACA, como o canopi e o trem: a ESCADA de embarque amarela encostada no lado da cabine (o A de tubo
  de 2,5 m, 5 degraus, os ganchos no bordo); as CAPAS de lona vermelha nas tomadas de ar e na tubeira com as FITAS vermelhas penduradas (pano
  liso, sem letra); a CAPA do canopi (a lona cinza amarrada sobre o vidro); os CALÇOS (as cunhas amarelas de 6 × 3 px dos dois lados de
  cada roda, com a corda); o caça NO MACACO (3 macacos tripé amarelos debaixo do nariz e das asas, o caça 6 px acima do chão, o trem pela
  metade); o caça SEM A TURBINA (a cauda aberta, o vão escuro). E as peças tiradas no chão do hangar (PECA): o CANOPI solto (a bolha de vidro
  de 3 m na armação, de lado no chão ou nos cavaletes forrados) e o TANQUE subalar (o charuto de 3 m no carrinho de 4 rodinhas ou no chão,
  amassado).
- **Variações:** a escada encostada; as capas com as fitas; a capa do canopi; os calços; o caça no macaco tripé; o caça sem a turbina; o
  canopi solto no chão; o tanque subalar no carrinho.
- **Raridade:** no hangar, 1 a 3 acessórios novos em 70% dos caças (cada um sorteado: nunca o mesmo kit); na linha de voo, a escada 15%, os
  calços 30%, as capas 20%; o macaco e a cauda aberta só no hangar (25% e 20%); o canopi solto em 20% dos hangares.
- **O que acrescenta:** o caça em fila sempre igual é o padrão da linha de voo (554 caças nas 180 plantas do `PlantaDaBaseTest`,
  16/10/2026); a manutenção pela metade dá a cada um a sua história.
- **Por que é novo:** o caça tem o canopi, o aberto, o tanque, o trem e o número (inventário 4.2; o `TipoDeCarro`); nenhum acessório de solo
  nem peça solta dele.
- **Depende de:** os extras no modelo (`lab/veiculos/caca.py`) e no `Pinturas.coerenteMilitar` (a escada e os calços só com o trem, o
  macaco só sem o trem de pé, as capas só no parado); as PECA do canopi e do tanque; as fichas 22 e 25; o `NaBase`.

#### 25. O carrinho de partida (`carrinho_de_partida`, veículo, MAQUINA, C)
- **Onde:** a linha de voo (ao lado do nariz do caça), a boca do hangar do caça, o pátio do transporte, os helicópteros da base aérea;
  também o pátio do aeroporto civil.
- **O que é:** a caixa do gerador de 2,4 × 1,2 m e 1,2 m de alto (38 × 19 px) sobre 4 rodas pequenas, a barra de reboque dobrada na frente,
  a tampa do motor com as venezianas, o painel lateral com os mostradores sem número, o cabo grosso preto enrolado no suporte e o plugue; o
  verde-oliva (o militar) ou o amarelo-segurança (o civil), desbotados. Apagado. O gasto: a tampa aberta, a ferrugem nas venezianas, um pneu
  murcho, o cabo desenrolado no chão até o avião (1 a 2 blocos).
- **Variações:** o oliva com o cabo enrolado; o amarelo civil; o cabo puxado até o caça; a tampa aberta com o motor saqueado; tombado de
  lado.
- **Raridade:** ocasional: 1 a cada 3 ou 4 vagas ocupadas da linha de voo (nunca todas), em 40% dos hangares de caça; no civil, em 30% das
  posições do pátio com avião.
- **O que acrescenta:** os "carrinhos" do hangar do foco; é o veículo de pátio que falta entre o caça e o transporte, e o saqueado conversa
  com a lore.
- **Por que é novo:** as máquinas de hoje são a empilhadeira, o reach stacker, o auto de linha, a escada de embarque, o trator e a carreta
  de bagagem, a paleteira e o caminhão de lixo (inventário 4.1); nenhuma fonte de solo.
- **Depende de:** o modelo (`lab/veiculos/carrinho_de_partida.py`) e a MAQUINA no fim do enum (fora da rua); o `NaBase` (a linha de voo) e o
  `NoAeroporto` (o pátio civil).

#### 26. O console de radar (`console_de_radar`, bloco, D)
- **Onde:** a cabine da torre de controle da base aérea e o fuste dela, a sala de rádio; também a cabine da torre de controle civil (hoje
  escritório).
- **O que é:** o console inclinado de aço cinza-esverdeado: 16 × 12 px de base e 15 de alto, o tampo inclinado para o operador com a TELA
  REDONDA de 9 px (o vidro verde-escuro quase preto, os anéis concêntricos e a cruz de 1 px gravados: só traço, nenhum número; apagada), o
  capuz de borracha em volta, 6 botões e 2 alavancas, o fone pendurado. O gasto: a tela trincada em estrela, a tinta riscada, o capuz
  rasgado. O tombado: de frente, a tela para o chão.
- **Variações:** inteiro com o capuz; a tela trincada; a tela arrancada (o buraco redondo com os fios: o saque do elétrico); o de duas telas
  (as vizinhas emendam o tampo); tombado.
- **Raridade:** ocasional: 1 ou 2 em 80% das cabines das torres da base aérea, em 25% das salas de rádio; na torre civil, em 40% das cabines
  (se a cabine ganhar a receita própria).
- **O que acrescenta:** a torre de controle do foco não tem nada no militar e só consoles de bloco no civil; a tela redonda é a forma que
  todo mundo reconhece.
- **Por que é novo:** não existe radar nem tela redonda (inventário 1.2: o `painel_de_controle` de botões, o monitor hospitalar; 2.15: os
  consoles da torre civil são a BASE encostada no vidro); a torre militar é vazia e a civil é escritório (6.5).
- **Depende de:** a capacidade 1 (a TORRE_DA_BASE: a cabine de 5 × 5 em y 12, sem acesso: a escada de mão termina debaixo da laje,
  [[16-as-bases-militares]]); na civil, a receita própria da torre (6.5).

#### 27. O helicóptero amarrado, o de resgate e o escorado (`helicoptero_amarrado_e_de_resgate`, variante do HELICOPTERO, C)
- **Onde:** os helipontos da base, o pátio dos helicópteros da base aérea, a garagem da base aérea.
- **O que muda:** extras novos do HELICOPTERO: o ROTOR AMARRADO (as 4 pás alinhadas, cada ponta com a MEIA de lona e a corda descendo até a
  argola no chão: o helicóptero estacionado com cuidado antes do fim); as PORTAS DE CORRER abertas (a ficha `corre` de hoje) com o INTERIOR
  desenhado: os bancos de lona de tropa ou as macas em dois andares; o DE RESGATE (o guincho sobre a porta, o braço com o cabo e o gancho; a
  cruz vermelha no quadrado branco nas portas e no nariz); as CAPAS (a lona cinza nas entradas do motor e no vidro do piloto); a CAUDA
  ESCORADA (o cone da cauda partida apoiado num cavalete de tubo, à espera do conserto: só na garagem).
- **Variações:** o rotor amarrado com as meias; as portas abertas com os bancos de lona; o de resgate com as macas e a cruz; o guincho sobre a
  porta; as capas no motor e no vidro; a cauda partida escorada no cavalete.
- **Raridade:** o amarrado em 25% dos helicópteros parados (o grau 0; nunca no avariado nem no destruído); as portas abertas 30%; o de resgate
  12% (1 por base no máximo); as capas 20%; a cauda escorada em 30% dos helicópteros da garagem.
- **O que acrescenta:** os helicópteros (311 nas 180 plantas, 16/10/2026) só variam no grau; o amarrado e o de resgate contam como a base
  vivia, e o heliponto do foco ganha história.
- **Por que é novo:** o helicóptero tem o rotor inteiro ou torto, a cauda inteira ou partida e o número (inventário 4.2); as portas de correr
  abrem, mas não há nada dentro.
- **Depende de:** os extras no modelo (`lab/veiculos/helicoptero.py`) e no `TipoDeCarro`; o `Pinturas.coerenteMilitar` (o amarrado só com o
  rotor inteiro e o grau 0); a cruz pelo decalque; a ficha 23; o `NaBase`.

### O acampamento e o bloqueio

#### 28. A cadeira de campanha (`cadeira_de_campanha`, bloco, R)
- **Onde:** na frente da mesa dobrável do acampamento (1 ou 2), a barraca de comando, atrás dos sacos do ninho, a guarita, a casamata; os
  pertences largados.
- **O que é:** a cadeira de tubo em X com o assento e o encosto de lona verde-oliva ou areia: 12 × 10 px de base, o assento a 7 px, o
  encosto a 14 px, os braços de tubo. Dobrada: as pernas juntas, a lona caída, de pé encostada numa vara ou deitada no chão. O gasto: a lona
  desbotada com o rombo de 3 px no assento, o tubo torto (adernada). Tombada: de costas, as pernas para o alto.
- **Variações:** aberta na frente da mesa; tombada de costas; dobrada encostada na vara; dobrada deitada no chão; sem a lona do assento (só
  a armação); a areia.
- **Raridade:** ocasional: 1 ou 2 em 60% dos acampamentos (a mesa sem cadeira nos outros 40%), 1 em 30% dos ninhos, nunca todas abertas.
- **O que acrescenta:** a mesa dobrável hoje fica sozinha; a cadeira virada para a via atrás dos sacos é o posto esperando quem nunca chegou,
  e a dobrada é o acampamento desmontado.
- **Por que é novo:** o acampamento não tem assento (inventário 2.6); a cadeira de plástico e o banquinho são da decoração e não chegam ao
  bloqueio (1.2; 5.2).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares` e o `Material`); o `Acampamento` (o lugar ao lado da mesa); a decoração empresta na
  guarita.

#### 29. A rede de camuflagem (`rede_de_camuflagem`, bloco, R)
- **Onde:** por cima dos ninhos e das casamatas (o teto entre as varas), de uma vaga do pátio das viaturas (sobre o jipe ou o caminhão), do
  gerador; caída no chão perto do acampamento.
- **O que é:** a malha com os retalhos de pano: o bloco fino de 2 px com a malha em losango de 1 px e os retalhos em 2 ou 3 tons (o oliva, o
  marrom e o areia, pela cor do acampamento), os buracos recortados (como a lona rasgada). As FORMAS: o TETO (esticado na altura das varas,
  a 2 do chão, caindo 2 px no meio), a PAREDE (pendurada de pé, a barra desfiada), a CAÍDA (amontoada no chão, o volume de 4 px com as
  dobras), a RASGADA (o teto com o rombo e uma ponta pendurada). SC no teto e na parede; a caída é P.
- **Variações:** o teto esticado sobre o ninho; o teto rasgado com a ponta pendurada; a parede pendurada na vara; a caída amontoada; a verde;
  a areia.
- **Raridade:** ocasional: sobre 30% dos ninhos e das casamatas, 1 ou 2 vagas do pátio em 30% das bases, a caída em 20% dos acampamentos.
- **O que acrescenta:** é o que faz o acampamento parecer militar de longe e quebra a silhueta dos sacos e dos veículos, hoje todos à
  mostra.
- **Por que é novo:** a rede só existe como o acessório "rede" do blindado (inventário 4.2: "a rede de camuflagem rasgada no teto"); não há
  bloco de rede (2.6).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares`; recortado no `DevilsDenRuinasClient` como a lona e o varal) e o `Material` com a
  forma; o `Acampamento` e o `DesenhosDaBase` (as varas); na vaga coberta, a rede antes e o veículo depois (o `NaBase` só onde está livre).

#### 30. O ouriço e o dente de concreto (`ourico`, bloco, R)
- **Onde:** os bloqueios militares (em fila antes da concertina, na beira e na pista), a frente da portaria das bases (fora da cerca), o
  acesso das bases; os arrastados do bloqueio rompido.
- **O que é:** o OURIÇO: três vigas de aço em L cruzadas no meio (a estrela de 6 pontas de 16 px; cada viga de 2 × 2 px, as pontas a 45
  graus), as chapas de junção no centro. O DENTE (a outra forma): a pirâmide truncada de concreto de 14 px de base e 12 de alto, rachada, o
  vergalhão à mostra numa quina. O gasto: a ferrugem pesada até o laranja, a viga torta, meio afundado na areia (desenhado 3 px abaixo). É
  o obstáculo de estrada, não arma.
- **Variações:** o ouriço de pé; tombado de lado; meio enterrado na areia; o dente inteiro; o dente partido com o vergalhão; a fila
  arrastada para o acostamento.
- **Raridade:** ocasional: em 60% dos bloqueios militares (3 a 8, de través com os vãos, nunca alinhados de régua), 40% das portarias das
  bases; o tombado em 25%.
- **O que acrescenta:** a cara de bloqueio militar (o policial tem o cone e o cavalete); a fila torta e os arrastados contam que o bloqueio
  foi aberto.
- **Por que é novo:** o ouriço foi proposto e ficou de fora ("o bloco novo é só os sacos de areia (o ouriço ficou de fora)",
  `docs/design/estudos/expansao/militares.md`; o corte no inventário 5.5); não existe obstáculo de concreto (2.6: a barreira new jersey é
  outra coisa).
- **Depende de:** o bloco nas Ruínas (`BlocosMilitares` e o `Material`); o `BloqueiosMilitares` (as peças no chão firme, o `NO_CHAO`) e a
  reserva da Frota (nenhum carro em cima).

#### 31. Os sacos de areia baixos, rasgados e soltos (`sacos_de_areia_rasgados`, variante dos `sacos_de_areia`, R)
- **Onde:** os ninhos dos bloqueios, as casamatas, as guaritas da portaria, o paiol, as chicanas da rua da portaria.
- **O que muda:** os sacos de hoje (a parede de três fiadas desencontradas) ganham a FORMA: a de HOJE; a BAIXA (duas fiadas, o topo a
  10 px); a RASGADA (o saco de cima estourado, a juta aberta em boca, a AREIA escorrida em cone até o chão na frente, o monte de 5 px da cor
  da areia do bioma); o SACO SOLTO (um saco de 12 × 6 × 5 px caído no chão ao lado da parede); a ESVAZIADA (as fiadas murchas, a juta vazia
  dobrada, 6 px). O gasto: a juta desbotada para o cinza, as costuras abertas.
- **Variações:** a parede de 3 fiadas de hoje; a baixa de 2 fiadas; a rasgada com a areia escorrida; o saco solto caído; a esvaziada
  murcha.
- **Raridade:** comum: em cada ninho e casamata, 15 a 30% dos sacos sorteados como baixa, rasgada ou solta (mais no estado ruim); a esvaziada
  rara (5%).
- **O que acrescenta:** a parede inteira e reta é o maior padrão que sobrou no bloqueio (o nível foi corrigido em 17/10/2026; a forma ainda
  é uma só); a areia escorrida é a variação "quebrada e espalhada" do pedido.
- **Por que é novo:** os `sacos_de_areia` têm uma forma só (inventário 2.6: "a parede de três fiadas"; as camadas de 1 a 4 do plano não
  entraram, [[16-as-bases-militares]]).
- **Depende de:** a forma no bloco (`BlocosMilitares`, `lab/gera_militar.py`); o `BloqueiosMilitares.nivelarOsNinhos` (o nível da parede
  continua; só a fiada de cima cai) e o `DesenhosDaBase` (as casamatas, as guaritas).

#### 32. O acampamento desmontado e a barraca arriada (`acampamento_desmontado`, cena, R)
- **Onde:** os acampamentos dos bloqueios e das bases.
- **O que é:** o acampamento onde a tropa começou a levantar e largou: uma barraca de pé e a outra reduzida ao ESQUELETO (as varas de pé e a
  cumeeira deitada, a `Vara` pelo eixo), a LONA DOBRADA no chão ao lado (o fardo de 12 × 8 × 5 px amarrado: a forma nova da lona), os CATRES
  DOBRADOS encostados nas varas (a forma nova: as pernas recolhidas, a lona enrolada, de pé a 45 graus), a MESA dobrável fechada e encostada
  (ou tombada), as caixas fechadas empilhadas como para embarcar, os galões em fila. E o ARRIADO, a outra leitura: a barraca caída por cima
  do que tinha dentro (a lona arriada a 3 ou 5 px por cima dos catres, as varas tombadas).
- **Variações:** a barraca só nas varas com a lona dobrada; a arriada por cima dos catres; os catres dobrados encostados; o catre sem a lona
  (só a armação); a mesa fechada encostada; a mesa tombada de lado.
- **Raridade:** rara: 12% dos acampamentos (cada barraca sorteia a sua, nunca as duas iguais); com os 0,283 bloqueios militares por caminhada
  de 10 km (a auditoria, 17/10/2026) e o acampamento em 88% deles, ~0,03 por caminhada; o arriado em 10% das barracas, mais no estado ruim.
- **O que acrescenta:** o acampamento hoje está sempre montado e igual; o desmontado e o arriado são os estados quebrados, caídos e
  espalhados do pedido, no lugar que o dono já viu e achou superficial.
- **Por que é novo:** a lona tem a rampa, a rasgada e a parede (inventário 2.6); o catre, a mesa e a vara só têm o rumo ou o eixo; não há
  lona dobrada nem barraca caída.
- **Depende de:** as formas novas na `Lona` (DOBRADA, ARRIADA), no catre (DOBRADO, SEM_LONA) e na mesa dobrável (FECHADA, TOMBADA)
  (`BlocosMilitares`, `lab/gera_militar.py`); o `Acampamento.desenhar` com o sorteio da cena (o sal próprio, depois de tudo); as fichas 18
  e 28.

#### 33. O bloqueio rompido (`bloqueio_rompido`, cena, R + C)
- **Onde:** os bloqueios militares das entradas das metrópoles (nunca os dos acessos das bases).
- **O que é:** o bloqueio por onde a fila passou à força: a concertina CORTADA e puxada para os lados (a forma nova: o rolo aberto e
  achatado no acostamento), uma barreira de concreto TOMBADA e outra girada para fora da chicana, os ouriços arrastados para o acostamento,
  um carro civil da fila batido de frente na barreira (o amassado da frente de hoje, o capô e a porta abertos), o caminhão militar empurrado
  na diagonal, as malas e as sacolas caídas na pista (a carga espalhada de hoje), e a fila continua do outro lado, mais rala. O ninho
  inteiro e vazio.
- **Variações:** o carro civil batido na barreira; a barreira tombada no meio da pista; a concertina cortada no acostamento; o caminhão
  militar girado na diagonal; a fila do outro lado do bloqueio.
- **Raridade:** rara: 15% dos bloqueios das entradas (~0,03 por caminhada de 10 km, pelos 0,283 da auditoria de 17/10/2026, 79% deles nas
  entradas); no máximo um por metrópole.
- **O que acrescenta:** os bloqueios são todos a mesma história (fechado, com a fila parada); o rompido conta outra, sem gente e sem arma.
- **Por que é novo:** o bloqueio militar não tem cena (inventário 3.2; [[16-as-bases-militares]]: a concertina, a chicana, os veículos, os
  ninhos, a fila); a concertina e a barreira não têm estado (2.6).
- **Depende de:** as formas novas na concertina (CORTADA; o bloco é da polícia também) e na barreira (TOMBADA, GIRADA); a ficha 30; o
  `NoBloqueio` e a Frota (o carro batido: a pose e o amassado de hoje; a fila do outro lado); a carga espalhada; o sal próprio da cena.

#### 34. Os pertences largados na revista (`pertences_largados`, cena, C + D + R)
- **Onde:** os bloqueios militares das entradas, do lado de quem chegava, entre a fila e a linha da concertina (no acostamento).
- **O que é:** o lugar onde a fila foi revistada e deixou o que não podia passar: a mesa dobrável com 1 ou 2 cadeiras de campanha, e em
  volta, num monte de 3 × 3 a 4 × 5, as malas abertas e fechadas (a mala do Carros nas 4 cores, deitada, de pé ou aberta), as caixas de
  papelão, as sacolas rasgadas, o colchão no chão (o aprovado, inventário 5.4), uma bicicleta deitada (a do Carros) e os papéis espalhados.
  Nada de valor: as malas abertas e reviradas.
- **Variações:** o monte só de malas abertas; o monte com a bicicleta deitada; a mesa com as cadeiras e as malas em volta; o monte espalhado
  até a pista; o monte junto do carro da fila de porta-malas aberto.
- **Raridade:** rara: 20% dos bloqueios das entradas (~0,045 por caminhada de 10 km); nunca junto do bloqueio rompido (uma cena por
  bloqueio).
- **O que acrescenta:** a fila parada de hoje não diz por que parou; o monte de malas na revista diz, e liga o bloqueio às pessoas que
  passaram sem mostrar nenhuma.
- **Por que é novo:** não existe (inventário 2.6 e 3.2); a carga espalhada de hoje (4.3) é a de um carro só, com 1 a 5 malas.
- **Depende de:** a carga espalhada do Carros (as malas, a bicicleta) e a mancha da carga que a decoração enche (as caixas, as sacolas, os
  papéis: o `Mobiliar` já põe "também no asfalto", [[17-o-lixo-e-o-aterro]]), num monte maior; o `BloqueiosMilitares` (a mesa e a cadeira
  de campanha, a ficha 28).

### A base e os veículos

#### 35. A pista de obstáculos (`pista_de_obstaculos`, estrutura, R)
- **Onde:** o batalhão (60%) e a base aérea (40%), num retângulo livre de ~30 × 10 dentro da cerca.
- **O que é:** de 3 a 5 obstáculos sorteados entre 6, na ordem sorteada, ao longo de um caminho de cascalho e terra: o MURO de tábuas de 2
  de alto com a viga de apoio atrás; o PÓRTICO de escalada (dois postes de tubo de 4 de alto, a viga no alto e 2 ou 3 correntes penduradas:
  a corrente do jogo que o pórtico da indústria já usa); as BARRAS (os tubos de pé a 1 do chão em fila de 4); a TRAVE de equilíbrio (a viga
  deitada a 1 do chão por 6 blocos, nos cavaletes); o ARAME BAIXO de rastejar (o alambrado deitado a 1 do chão em piquetes de tubo, 4 × 3); a
  ESCADA horizontal (o tubo de 2 de alto com os degraus). O gasto: a tábua podre faltando, o tubo torto, um obstáculo caído. Nenhum boneco
  (nada com rosto), nenhum alvo (nada de tiro).
- **Variações:** o muro de tábuas; o pórtico com as correntes; as barras em fila; a trave de equilíbrio; o arame baixo; o pórtico caído com
  as correntes no chão.
- **Raridade:** ocasional: 60% dos batalhões e 40% das bases aéreas (no posto falta lugar); 3 a 5 dos 6, a ordem e os vãos sorteados (nunca
  a mesma pista).
- **O que acrescenta:** a coisa mais reconhecível de um quartel, no pátio vazio que o doc das bases aponta ("às vezes fica com pátio vazio
  demais").
- **Por que é novo:** o desenho da base não tem nada de treino (inventário 2.15); o pátio vazio está em "O que ficou fraco" do
  [[16-as-bases-militares]].
- **Depende de:** o `DesenhosDaBase` (a parte nova depois de tudo, o `achar`: os sorteios de antes não mudam); o `Material` de hoje (as
  tábuas, a viga, o tubo, a corrente, o alambrado, o cascalho).

#### 36. O caminhão-tanque militar (`caminhao_tanque_militar`, veículo, MILITAR, C)
- **Onde:** o pátio das viaturas, ao lado dos tanques deitados, a linha de voo e os helicópteros da base aérea.
- **O que é:** o 6x6 da cabine avançada do caminhão militar de hoje (o `_caminhao.py`) com o tanque elíptico de 5,5 m no lugar da carroceria
  de tropa: as 3 bocas de visita em cima, o passadiço de grade e a escada de trás, o carretel da mangueira na traseira, a caixa da bomba
  entre a cabine e o tanque. A pintura militar de hoje (o oliva, o areia, a camuflagem, o número pintado). VAZIO. O gasto: o tanque amassado
  num lado, a mangueira desenrolada no chão até 2 blocos, as tampas das bocas abertas.
- **Variações:** de pé com a mangueira enrolada; a mangueira puxada até o caça ou o tanque deitado; as bocas abertas (alguém procurou
  combustível); o avariado amassado de lado; o destruído no chão queimado (o grau 2 de hoje).
- **Raridade:** ocasional: 1 em 30% das bases (o pátio ou os tanques), 1 em 50% das bases aéreas (a linha de voo); nunca nos bloqueios das
  entradas.
- **O que acrescenta:** completa o pátio, onde o jipe, o caminhão de tropa e o blindado se repetem, e dá aos tanques vazios o veículo que
  os servia.
- **Por que é novo:** estava no plano e ficou de fora ("o caminhão-tanque militar ficou de fora", `docs/design/estudos/expansao/militares.md`,
  a situação de 15/10/2026); o CAMINHAO_TANQUE civil é outro tipo (inventário 4.1).
- **Depende de:** o modelo (`lab/veiculos/caminhao_tanque_militar.py`, sobre o `_caminhao.py` e o `_militar.py`), o tipo no fim do enum
  (MILITAR), o `Militares.montar` (a pintura da base) e o `NaBase`.

#### 37. O caminhão com o shelter (`caminhao_com_shelter`, veículo, MILITAR, C)
- **Onde:** o pátio das viaturas, o pé das antenas da base (o de comunicações), ao lado da barraca hospital (a ambulância).
- **O que é:** o 6x6 de hoje com a CAIXA de alumínio de 4,2 × 2,4 × 2,0 m no lugar da lona: as cantoneiras das quinas, a porta de trás com a
  escadinha dobrável, as janelinhas de veneziana, a caixa do ar na frente, os 4 macacos de canto recolhidos. O de COMUNICAÇÕES: o mastro
  telescópico deitado no berço do teto, o carretel de cabo atrás, as antenas de chicote; oliva ou areia. A AMBULÂNCIA: o quadrado branco com a
  CRUZ VERMELHA dos dois lados e na porta (a cruz liberada em 07/10/2026), a porta de trás aberta com as macas de lona nos suportes (2 a 4,
  uma caída na escadinha). O SHELTER APEADO: a caixa sem o caminhão, no chão sobre os 4 macacos de canto.
- **Variações:** o de comunicações com o mastro deitado; a ambulância com a cruz e a porta aberta; o shelter apeado nos macacos; a caixa
  arrombada (a porta arrancada, os bastidores vazios); o destruído no chão queimado.
- **Raridade:** ocasional: o de comunicações em 30% das bases, a ambulância em 20% (perto da barraca hospital, se houver), o apeado em 25%
  (ao pé do mastro); no máximo um de cada por base.
- **O que acrescenta:** a sala de comunicações e a enfermaria de campanha do foco ganham o veículo delas; a caixa quebra o pátio de lonas
  iguais.
- **Por que é novo:** o caminhão militar só tem a carroceria de tropa (inventário 4.2: a lona, a rasgada, os números); não existe ambulância
  militar nem shelter.
- **Depende de:** o modelo (`lab/veiculos/caminhao_shelter.py` sobre o `_caminhao.py`), o tipo no fim do enum (MILITAR; o apeado, a mesma
  caixa como PECA), a cruz pelo decalque, as macas desenhadas no modelo.

#### 38. O reboque militar (`reboque_militar`, veículo, MILITAR, C)
- **Onde:** engatado atrás do jipe ou do caminhão (o pátio, o bloqueio), solto no pátio, ao lado do acampamento (a cozinha), do ninho e da
  barraca de comando (o gerador, a torre de iluminação), na portaria (a torre).
- **O que é:** o chassi de um eixo de 3,2 × 1,9 m com as 2 rodas de terra (as do jipe), a lança com o olhal e o pé de apoio, os para-lamas;
  os corpos: a CARGA (a caçamba de 1,5 m com a lona amarrada, ou aberta com as caixas e os galões desenhados); o TANQUE (o cilindro deitado
  de 1,5 m, a torneira atrás, vazio); o GERADOR rebocável (a carenagem com as venezianas e o painel); a COZINHA DE CAMPANHA (a de 2 eixos e
  4,5 m: o corpo de inox com as tampas laterais abertas, as 3 panelas fundas e o forno, as 2 chaminés de tubo baixadas, a bancada dobrável
  aberta: apagada e fria); a TORRE DE ILUMINAÇÃO (o mastro telescópico de 4 m com os 4 refletores apagados, de pé, recolhido deitado ou
  tombado, os 4 pés abertos). A pintura militar da base; o gasto: a ferrugem, o pneu murcho, a lança no chão.
- **Variações:** a carga com a lona; a carga aberta com as caixas; o tanque vazio; o gerador rebocável; a cozinha de campanha aberta; a torre
  de iluminação de pé; a torre com o mastro tombado; engatado no jipe ou no caminhão.
- **Raridade:** ocasional: 1 a 3 por base; 1 em 25% dos bloqueios (o gerador ou a torre perto do ninho, a carga engatada no caminhão); a
  cozinha em 30% dos acampamentos das bases, nunca nos bloqueios das entradas.
- **O que acrescenta:** o pátio e o acampamento ganham volume e silhuetas novas (o mastro da torre de iluminação se vê de longe no
  bloqueio); a cozinha de campanha é o rancho do acampamento.
- **Por que é novo:** não existe reboque nenhum (inventário 4.1; a "bicicleta no engate" é um corte da 1V, 5.5, outra coisa); o holofote de
  hoje é a cabeça solta (2.6).
- **Depende de:** os modelos (`lab/veiculos/reboque_militar.py`: o chassi e os corpos como acessórios, como a carga dos caminhões), o tipo no
  fim do enum (MILITAR), o engate (o olhal atrás do veículo, como a fila da carreta de bagagem do aeroporto), o `NaBase` e o `NoBloqueio`; a
  ficha 15 (a forma portátil).

#### 39. As viaturas carregadas (`viaturas_carregadas`, variante do JIPE, do CAMINHAO_MILITAR e do BLINDADO, C)
- **Onde:** o pátio das viaturas, a garagem, o bloqueio, o acesso das bases.
- **O que muda:** extras novos, sorteados um a um. No JIPE: a ANTENA de chicote (o tubo de 1 px de 2,5 m dobrado em arco, preso no
  para-choque), as FERRAMENTAS de sapa (a pá e a picareta presas na lateral, o cabo de madeira) e o JIPE AMBULÂNCIA (o suporte de tubo atrás
  com 2 macas de lona atravessadas, o quadrado branco com a cruz vermelha na lateral e no capô). No CAMINHÃO de tropa: as MOCHILAS e os
  capacetes largados nos bancos (o desenho na carroceria), a LONA ENROLADA nos lados (os arcos à mostra pela metade, o rolo amarrado em
  cima) e a GUARDA caída com a CARGA ESCORREGADA (as caixas e os galões no chão atrás: a carga espalhada de hoje). No BLINDADO: a RAMPA de
  trás baixada com o interior desenhado (os 2 bancos compridos, as mochilas) e a ESCOTILHA de cima aberta.
- **Variações:** o jipe com a antena; o jipe com a pá e a picareta; o jipe ambulância; o caminhão com as mochilas nos bancos; o caminhão com a
  lona enrolada; o caminhão com a carga caída atrás; o blindado com a rampa aberta; o blindado com a escotilha aberta.
- **Raridade:** cada acessório é uma chance por veículo: a antena 35%, as ferramentas 30%, o jipe ambulância 6%; as mochilas 20%, a lona
  enrolada 15%, a carga caída 5%; a rampa aberta 25%, a escotilha 30%. Nenhum em todos.
- **O que acrescenta:** o pátio repete o mesmo trio (728 jipes e 636 caminhões nas 180 plantas da 1ª rodada, `PlantaDaBaseTest`,
  16/10/2026); o acessório por veículo quebra a impressão sem mudar a lógica.
- **Por que é novo:** os extras de hoje: o jipe (a capota, os galões, o para-brisa e o dobrado, o santo-antônio, o número), o caminhão (a
  lona e a rasgada, os espelhos, o quebra-sol, o número), o blindado (as caixas, a rede, a torre, o número) (inventário 4.2; o
  `TipoDeCarro`).
- **Depende de:** os extras nos modelos (`lab/veiculos/jipe.py`, `caminhao_militar.py`, `blindado.py`) e no `TipoDeCarro`; o
  `Pinturas.coerenteMilitar` (a ambulância sem o santo-antônio, a lona enrolada sem a inteira); a carga espalhada da 1V; a cruz pelo decalque.

#### 40. A queda do helicóptero (`queda_de_helicoptero`, cena, R + C)
- **Onde:** o ermo a até 400 blocos de uma base ou de um bloqueio militar (perto da rodovia, nunca nela); rara dentro do núcleo da base
  aérea, fora da pista.
- **O que é:** o helicóptero no grau DESTRUÍDO de hoje (deitado de lado, sem rotor, a cauda partida) no fim de um SULCO de 10 a 18 blocos (o
  das quedas de avião, curto e estreito), a cauda partida a 4 a 10 blocos para trás no sulco, 2 a 4 pás do rotor espalhadas (uma cravada
  inclinada no chão, as outras deitadas e tortas), a porta de correr arrancada no chão, o CHÃO QUEIMADO debaixo e em manchas (o queimado
  estático: nada aceso), a chapa retorcida e os miúdos dos destroços de hoje; em 30%, a maca de lona e o rádio de campanha largados perto (a
  tripulação saiu: ninguém à vista).
- **Variações:** de lado no fim do sulco; capotado com os esquis para cima; de nariz contra um espinho de rocha (onde houver um, o da
  Terra); a cauda longe no começo do sulco; perto do bloqueio, com a rede de camuflagem caída por cima (rara).
- **Raridade:** raríssima: 1 a cada ~6 bases (pela semente da base, longe dela até 400): ~0,02 por círculo de 5 km (as bases em 0,137, a
  auditoria de 17/10/2026); no máximo uma por base.
- **O que acrescenta:** a queda militar que o plano deixou no corte; um ponto de interesse no ermo, que não tem objeto solto nenhum, ligando
  a base ao mundo de fora.
- **Por que é novo:** as quedas de hoje são só de avião (inventário 3.2; 4.1); a queda militar ficou no corte ([[09-os-carros]]: "a base, o
  bloqueio e (no corte) a queda militares"); o ermo não tem objeto solto (6.3).
- **Depende de:** o sítio da queda (o molde do `QuedasDoMundo`: o sulco e o chão queimado do `ChaoDaQueda`), o `Militares.montar` no grau 2,
  a ficha 23, a porta (uma PECA pequena nova ou o painel do casco de hoje na pintura militar), o terreno reservado, a semente da base
  (`Bases`).

## Os pontos de atenção (para o juiz e o dono)

1. **Os prédios simples da base não têm escada por dentro.** O `Desenhos.predioSimples` faz os andares, as janelas e a porta, e nenhuma
   escada: o 2º andar do alojamento e do refeitório só se vê pela janela e pelo canto desabado. A capacidade 1 enche os dois andares (o de
   cima visto de fora); a escada de dentro fica como pergunta ao dono, fora desta lista. Não é divergência (o doc das bases não fala em
   escada); é o que o código faz hoje.
2. **Os donos dos blocos.** Os objetos de campanha (11 blocos) ficam nas Ruínas, porque o `Acampamento`, o `BloqueiosMilitares` e o
   `DesenhosDaBase` os põem e as Ruínas não leem a decoração; dentro dos prédios da base a decoração os empresta (o EMP de hoje). Ficam na
   decoração só os 6 que vivem dentro dos prédios (o baú, o caldeirão, o carrinho porta-bandejas, a bancada de rádio, a plataforma, o
   console de radar) e as 2 variantes de móveis dela.
3. **Nada de dois blocos** na obra girada (a regra do `InterioresDaIndustria`): todos os móveis daqui são de 1 bloco (o alto usa a colisão
   do bloco de cima, como o armário de aço do galpão).
4. **A VAR em lugares novos:** num bloco das Ruínas (o equipamento, o rádio de campanha) e num guardado (o armário, a bancada): hoje só o
   `BlocoMovelComVariante` da decoração tem a variante, e o guardado não tem.
5. **A cruz vermelha** (liberada pelo dono em 07/10/2026, [[respostas-do-ajuste-m4a]]) aparece em 4 lugares: a barraca hospital, o shelter
   ambulância, o jipe ambulância e o helicóptero de resgate. Se o juiz achar demais, ficam a barraca e o shelter.
6. **O que veio de antes, citado:** o armário de soldado (o plano da decoração §2) e a mochila e o rádio de base (a lista B da parte 2)
   entram como variante ou forma, sem bloco repetido; os cortes que voltam são o ouriço e o caminhão-tanque militar (o plano dos militares),
   a queda militar ([[09-os-carros]]) e a torre estaiada com o estai (a 1E).
7. **As armas ficaram de fora de propósito:** nenhuma arma, munição, alvo ou suporte de arma. Recusados: a estante de armamento vazia
   (encosta na regra), o estande de tiro e os alvos, o boneco de treino (rosto), a granada de fumaça e os cartuchos, o carro de combate (o
   canhão).
8. **Nenhuma divergência nova** entre o doc das bases e o código, nas partes lidas para esta lista (as partes, os tamanhos e as chances do
   `DesenhosDaBase` batem com o [[16-as-bases-militares]]). As duas do inventário (1.7) não tocam esta lista.

## O que ficou de fora (as sobras, se faltar ideia)

Não contam entre as 40; ficam para o juiz, se as outras equipes não chegarem às 100: a **térmica de rancho** (a de café de torneira e a
caixa térmica oliva, no acampamento e no refeitório); o **guincho girafa** de motor (a garagem militar e a mecânica da cidade); o **cartaz de
silhuetas** (as silhuetas de aviões e veículos sem letra, na parede do hangar e da torre); a **lanterna de sinais** da torre (apagada); o
**quadro de sombras** das ferramentas (a VAR da bancada: as silhuetas pintadas e as ferramentas levadas); a **estante de paiol** de madeira
(as porta-pallet de hoje servem); a **trincheira** (o corte do plano dos militares: o chão cavado pesa no chunk); a **zona de pouso
improvisada** (os painéis laranja em T no chão, a biruta emprestada); o **defletor de jato** (a cerca inclinada atrás da cabeceira); o
**rebocador de aeronaves** (o trator baixo com a barra); o **cabideiro com a farda** (a parede do alojamento); as **janelas ensacadas** (o
prédio da base fortificado por dentro); a **moto militar** (a pintura oliva na moto de hoje: a moto da polícia é da outra equipe).

Vizinhos: [[inventario]] · [[16-as-bases-militares]] · [[14-a-decoracao]] · [[09-os-carros]] · [[../../01-capitulo-1-ambientacao]]
Origem: [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] · [[sem-fogo-nem-lava]] · [[sem-mobs-comuns]] · [[lore-intocavel]]
