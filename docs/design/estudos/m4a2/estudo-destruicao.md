# Estudo M4A2: a destruição e o lugar dos aviões (08/10/2026)

O estudo foi só de leitura: não mexi no projeto. As referências usam a raiz `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`, com as abreviações:
- **PA**: `mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDoAeroporto.java`
- **AE**: `…\ruinas\povoado\Aeroportos.java`
- **PdA**: `…\ruinas\cidade\PrediosDoAeroporto.java`
- **CdA**: `…\ruinas\estrada\ChaoDoAeroporto.java`
- **ES**: `…\ruinas\estrada\Estrada.java`
- **NA**: `mods\carros\src\main\java\com\devilsden\carros\NoAeroporto.java`
- **SF**: `…\carros\Sanfona.java`; **TR**: `…\carros\Trens.java`; **CO**: `…\carros\Composicoes.java`; **EST**: `…\carros\Estacionar.java`; **PG**: `…\carros\Pegada.java`; **PO**: `…\carros\Postura.java`; **TC**: `…\carros\TipoDeCarro.java`
- **PdC**: `…\carros\bloco\ParteDoCarro.java`; **CR**: `mods\carros\src\client\java\com\devilsden\carros\client\CarroRenderer.java`

Os números sem fonte no código são proposta do agente. As medidas de avião são referências da vida real, com 1 bloco = 1 m; a largura do avião é 1:1 com o pátio (doc 12, linha 192).

---

## 1. O que o código já dá, e o que isso obriga

| # | Fato (com a fonte) | Consequência para o M4A2 |
|---|---|---|
| F1 | `lugaresDeAviao()` (PA:331, plano em PA:1433-1458). Os tipos de lugar: POSICAO (no meio da posição, v = (vPatio0+vTerminal0)/2, ou seja 122 no regional e 174 no internacional; nariz para +v; tamanho 36/48); HANGAR (só hangar ≥ 24 × 24; nariz para −v, para fora; tamanho = min(L,P) − 4, ou seja 28 no regional e 36 a 44 no internacional); PISTA (u sorteado em ±Lp/3, v = 0, nariz ao longo de u, tamanho 31/45); TAXIWAY (o eixo, nariz no sentido contrário ao da pista); FORA_DA_PISTA (v = −(meia + acostamento + 22), ou seja −41/−50; tamanho 30; **nariz na diagonal (±1, +1), virado PARA a pista**, PA:1451). | Os ganchos existem, mas só a POSICAO é usada hoje (NA:250). O rumo do FORA_DA_PISTA vira dica: a cena decide o rumo. |
| F2 | Os **hangarzinhos** (12 × 12, regional, 40%, de 4 a 8) **não têm lugar**: só hangar ≥ 24 ganha (PA:1440-1444). O pátio na frente deles tem só 10 blocos de fundo (v de 80 a 89; PA:832). Por dentro sobram 10 × 10 (paredes na borda, PdA:313-326). | Falta o gancho da aviação geral, uma mudança de nível 2. O teco-teco de 10 a 11 m de envergadura **não cabe dentro**: fica na frente. |
| F3 | No pátio: o nariz para na barra (vTerminal0 − 12, ou seja 142/210) ou 4 blocos antes da faixa das pontes (134 − 4 = 130 no regional; 202 − 4 = 198 no internacional), conforme NA:298-307. O pátio vai de v = 80 a 153 (74 de fundo) no regional e de 115 a 221 (107) no internacional (PA:592). Há um mastro entre cada duas posições, em v = vTerminal0 − 22 (132/200), a 18/24 do eixo (PA:1088). Em 30% das posições há um tambor a +11 do eixo, em v = 114/166 (PA:1152-1162). | O corredor único (37,6 × 35,8) cabe na posição de 36. O widebody grande (64,8 de envergadura) **passa a ponta da asa 8,4 m para dentro de cada vizinha**. Mesmo assim cabe: a ponta da asa dele fica ~25 m atrás da asa de um corredor único vizinho, e o mastro (em v = 200) fica à frente da asa do 777. Só uma conferência em 3D (a caixa com a altura, §6.3) libera isso. |
| F4 | O hangar (PdA:304-421): no regional, h de 11 a 14. O portão de aço (PdA:367) tem a abertura de 6 a 9 no teto em arco e de 10 a 13 no plano; no internacional, h de 14 a 20 e abertura de 8 a 14 (arco) ou de 13 a 19 (plano). O portão fica fechado em 40%, meio descido em 35% e aberto em 25% (`Estabelecimentos.portaDeAco`, :1358-1369). A oficina ocupa 8 × 7 no fundo (PdA:388), com 3 a 8 tambores, 1 a 4 pilhas de pneus e entulho (PdA:420). O hangar desaba em 30% (PA:150, PA:826). | O avião no hangar lê o **Volume** do hangar, como já fazem as Paleteiras: o portão, a oficina e o entulho. O ATR (27 × 27 × 7,7) cabe inteiro no regional. O E190 e o A320 (36 a 38 m de comprimento) **ficam meio para fora** do regional, só com o portão aberto ou meio descido acima do nariz. A deriva do A320 (11,8 m) pede h ≥ 12,3. |
| F5 | A fileira de crateras: 70% dos aeroportos, centro em \|u\| < Lp/3, de 3 a 8 crateras (PA:939-959). O lugar PISTA fica na mesma faixa de u. | **Monte Carlo** (200.000 sorteios com as distribuições do código; script no scratchpad, `crateras_mc.py`): o avião do lugar PISTA encosta numa cratera da fileira em **12,7%** dos aeroportos (regional, A320), 9,9% (regional, ATR), 9,2% (internacional, A320) e 15,2% (internacional, 777). Uma roda cai no miolo da cratera em **1,9 a 2,7%**. É uma interação obrigatória: vira cena (§4, E). |
| F6 | As explosões do terminal: de 1 a 3, raio de 6 a 12 (PA:723). As pontes de embarque ficam em lugar sorteado, **sem alinhar com as posições** (PdA:214-222). | O avião perto de uma explosão queima mais (a coerência da cena). Encostar a ponte na porta não dá sem mudar o nível 2 (fica para depois). |
| F7 | As luzes de aproximação: 0, 1 ou 2 cabeceiras (25/45/30%), um mastro a cada 30 até 150/300, a barra em 150 (PA:1127-1150). Fora da cerca: regional 90, 120 e 150; internacional de 120 a 300. A cerca tem rombos de 12 a 30 (PA:246). | O acidente na cabeceira (overrun/undershoot) derruba as luzes e rompe a cerca. Isso precisa estar na planta (nível 2), antes de `mobilia`. |
| F8 | O sítio garante uma faixa limpa em volta da cerca: rodovia a 112 ou mais, trilho a 80 + meia largura, reservas a 64, povoados a raio + 148 (AE:62-73). O alcance da planta vai até lp/2 + aproximação + 2 + MISTURA (AE:276). | Um overrun de até **60 além da cerca** fica dentro do alcance e longe das rodovias e dos trilhos sem mudar `ALCANCE` (2.700, AE:89). |
| F9 | `TipoDeCarro.ALCANCE` = meia diagonal do maior tipo + 1 = **11**, a locomotiva (TC:192, TC:297). A busca do bloco do meio varre os chunks em ±ALCANCE (PdC:78-99). Quebrar um pedaço quebra o veículo inteiro. | Um avião inteiro num veículo só daria ALCANCE ~27 (corredor único) a **~50** (777): até 8 × 8 chunks por bloco quebrado, e quebrar a ponta da asa sumiria com o 777 inteiro. Daí a base da §2. |
| F10 | A Pegada (PG:55-62) só conta a coluna com ≥ 3 das 16 retas e arredonda a base com `floor(baixo + 0,5)`. | Peça fina não tem colisão nem célula na coluna do meio (o caso do timão da paleteira). A deriva, a ponta da asa, o flap, a pá da hélice e a porta precisam do **perfil engrossado** (o META "perfil"). |
| F11 | `Postura.aplicar`: o rumo, depois a inclinação em volta da origem, depois o **assento pela seção** (centra de lado e encosta o ponto mais baixo), depois a rolagem (PO:127-160). | A peça montada no avião não pode ser "assentada" sozinha. É preciso compensar o assento dela ao pôr (§2.3). |
| F12 | `CarroRenderer.getViewDistance()` devolve **128** (CR:181-182). | O avião na outra ponta de uma pista de 832 a 992 fica invisível do terminal. Isso é do estudo do desenho, mas o avião é marco da paisagem. |
| F13 | A escada sobe até no máximo 3,79 m (LANCA_DO_LUGAR, NA:65). O avião esperado hoje é MEIA_FUSELAGEM 2,0 com a porta 6,0 atrás do nariz (NA:67-68). | A soleira do widebody (~5,3 m) passa do alcance da escada: **nada de escada na porta de widebody** (só a escada parada). |
| F14 | O chão: dentro da cerca, H exato, menos o miolo da cratera (H − fundura·(1 − (d/r)²)), o monte da duna e o buraco, que o `firmeEmH` exclui (PA:1356). Fora: `Greide.chaoEm` é o chão **cru**, sem as crateras e as ravinas do gerador. O `Trens.Chao` usa o cru (TR:363, 378) e por isso aceita o risco de flutuar. | Dentro do aeroporto, conta = mundo. Fora dele, só com o **passo de chão próprio** do lugar da queda (§6.1). |
| F15 | O Estacionar põe o bloco do meio na célula livre mais baixa da coluna do meio, e os pedaços só em ar, planta ou entulho (EST:116-176). | O avião que "entra" em parede ou em árvore fica sem colisão ali e com o desenho atravessando. O nível 2 tem de garantir o espaço: limpar as árvores, abrir a explosão. |

**Trava de coerência.** O pedido calculado diz "texture memory today ~115.8 MB (docs 09)". O doc 09, em "Os veículos de serviço", mediu **118,5 MB para os 31 tipos** em 07/10/2026; os 115,8 MB eram dos 27 tipos, antes dos 4 de serviço (2,65 MB). Vale o 118,5 do doc, a não ser que o dono diga outra coisa.

---

## 2. A base técnica: o avião é uma montagem de pedaços (proposta)

1. **Cada avião é um conjunto de veículos PECA na posição exata**: o nariz, de 2 a 5 seções da fuselagem, a cauda (o cone, a deriva e os estabilizadores), as asas em 2 pedaços de cada lado (a interna e a externa com a ponta) e os motores. O trem de pouso e as portas são partes do Mecanismo da seção.
   - Inteiro, são ~8 pedaços (turbo-hélice), ~10 (jato regional), ~11 (corredor único) e ~13 (widebody). O teco-teco é **um** veículo (meia diagonal ~7, dentro do ALCANCE de hoje).
   - Destruído, são **os mesmos modelos**, cada um noutro lugar e noutra pose. O inteiro e o destroço saem de uma arte só, com a mesma pintura (a `cor` e a `cor2` do avião passam para cada pedaço) e a ferrugem de cada pedaço.
2. **O ALCANCE fica ≤ 14 se o maior pedaço tiver meia diagonal ≤ 13**, ou seja, até ~24 × 16 m. A asa interna do widebody (15 m de semienvergadura com o enflechamento, caixa ~15 × 22) passa disso: corta em 3 ou aceita o ALCANCE ~15. Fica para o estudo dos modelos decidir; a trava é a meia diagonal da maior peça (`alcanceDoEnum`, TC:297).
3. **A montagem.** Para o pedaço com a origem `o` no referencial do avião, mesmo rumo, inclinação e rolagem do avião: X_pedaço = P_avião + Ry·Rx·(a_avião + Rz·o − a_pedaço), onde `a` é o `Postura.assento` de cada um (PO:148). Isso dá o (x, chão, z) de cada pedaço. **Teste:** cada ponto de junta calculado pelos dois caminhos fica a menos de 0,05 px.
4. **As juntas inteiras não piscam.** A ponta "emenda" de cada seção não tem tampa (face "nada"). A ponta "rasgada" é uma forma da zona frente ou traseira (o sistema de Amassado), com as cavernas, a chapa rasgada e os fios. O `TrensTest.asFacesPintadasDePecasDiferentesNaoDividemOMesmoPlano` passa a valer também entre peças vizinhas na montagem.
5. **A pose pelos apoios** (para o inteiro e o avariado). O META de cada modelo lista os pontos de apoio: a roda do nariz, as duas principais, o radome de baixo, o fundo das naceles, as pontas das asas e o cone de cauda. A cena escolhe os 3 apoios ativos. A conta acha a arfagem e a rolagem que encostam os 3 no chão da conta e troca o apoio de um lado se algum ponto reserva ficar abaixo do chão (a nacele encosta antes da ponta da asa no jato de asa baixa). Os limites são de −8° a +15° de arfagem (o tail tip encosta a ~11,5° no A320) e ±12° de rolagem.
   - O pneu murcho baixa o apoio em ~0,3 m (dá 1 a 2° de caimento).
   - Os pedaços soltos usam o `Trens.Chao.apoiar` (9 amostras, vão máximo de 0,85, TR:454; CO:87).

---

## 3. Os três eixos do estrago (o pedido: "graus de ferrugem, amassados e de literal destruição")

**A destruição, por avião:**

| grau | o que é | onde aparece |
|---|---|---|
| G0 parado | inteiro; a ferrugem, a tinta desbotada, o vidro (inteiro 20%, trincado 45%, sem 35%, como os de serviço em NA:536) | posição, hangar, aviação geral, taxiway |
| G1 avariado leve | os pneus murchos (pelo menos um em 60%: a borracha apodreceu); uma porta aberta (30%); a rampa de evacuação murcha pendurada (8% das abertas); a carenagem do motor aberta (10%); um painel faltando | idem, mais a pista |
| G2 avariado | o trem do nariz quebrado, com o nariz no chão; um principal quebrado, com a nacele ou a ponta da asa no chão; o tail tip (sentado na cauda); o motor caído junto da asa; a ponta da asa quebrada no chão; uma seção queimada | posição (25%), hangar esmagado, aviação geral, fora da pista, pista |
| G3 partido | a fuselagem em 2, quase inteira (o pouso de barriga: quebra à frente da asa ou à frente da cauda), as asas no lugar, os motores arrancados no sulco | pista, overrun, ermo |
| G4 destroçado | de 3 a 6 pedaços da fuselagem, as asas soltas, o campo de destroços na direção do movimento, a cauda de pé em 60% | acidente, queda fora do aeroporto, "atingido pela fileira" |
| G5 queimado | o G4 ou o casco parado com a seção central queimada até o piso (sem a coroa: as cavernas à mostra, uma forma nova da zona "teto"); sobram reconhecíveis a cauda e as pontas das asas | 5% das posições; 60% dos acidentes |

**A ferrugem** (o avião é de alumínio: a "ferrugem" é a oxidação branca, a pintura descascando até o metal, os escorridos de óleo e de fuligem atrás dos motores; o aço do trem enferruja de laranja, "da mesma forma que temos nos veículos"):
- graus 1, 2 e 3 por pedaço;
- parado: o avião inteiro num grau só (envelhece junto), pouca 30%, média 45%, muita 25%;
- avariado: 20/45/35;
- destroços: 10/40/50, com o grau sorteado por pedaço;
- **grau 4, queimado** (proposta): uma camada a mais do tamanho da de ferrugem, com a fuligem, a tinta empolada e os furos transparentes (como os da lona rasgada). Vale para os pedaços a até R do centro do fogo (§5.2), em 80% deles. É barato: um PNG por tipo de peça.

**Os amassados** (as zonas de hoje: frente, traseira, teto e os dois lados):
- parado: 85% sem nenhum, 12% leve, 3% pesado;
- avariado: a zona que bateu (o radome amassado no nariz caído, o fundo da nacele raspado, a ponta da asa esmagada, o teto afundado debaixo do teto do hangar);
- destruído: a ponta rasgada sempre que quebrou ali, a coroa afundada em 50%, um lado pesado em 40%, depois o `Amassado.coerente` (a porta do lado amassado emperra).

**A variação entre aeroportos:** as chances de G2 para cima multiplicam por (1,5 − estado), com o estado de 0,2 a 0,7 (PA:132-133). O aeroporto pior tem os aviões piores, para não ficar com cara de padrão.

---

## 4. O catálogo das cenas, com chances e contagens (tudo proposta do agente)

**As classes de porte**, ligadas aos tipos de voo do dono:
- intermunicipal: P (o teco-teco de 1 motor e o bimotor leve, de 7 a 12 m) e TH (o turbo-hélice regional, ~27 m);
- nacional: JR (o jato regional, de 30 a 36 m) e CU (o corredor único, ~38 × 36);
- internacional: WM (o widebody com envergadura ≤ 48) e WG (de 60 a 65 m), mais CU.

### 4.1 Dentro do aeroporto

| Lugar | Cena e chance | Detalhes |
|---|---|---|
| **A. Posições** (POSICAO) | A **lotação do aeroporto** é sorteada uma vez: regional de 15 a 85%, internacional de 25 a 95%. Cada posição tem avião com essa chance. | Regional: TH 40%, JR 30%, CU 30%. Internacional: CU 45%, JR 15%, WM 15%, WG 25%; o WG só entra se as asas não cruzarem as do vizinho (§6.3). Estado: G0/G1 70%, G2 25%, G5 5% (com uma explosão do terminal a ≤ 15 do nariz, G2 queimado ou G5 sobe para 50%). Extras: o pushback interrompido (10%: o trator de reboque, um tipo novo, engatado no nariz, o avião girado de 5 a 25° da linha de entrada); o caminhão-tanque de abastecimento debaixo da asa direita (8%: o CAMINHAO_TANQUE de hoje com as cores do pátio); a porta caída ao pé da porta aberta (8%). A escada e a fila de bagagem passam a ler o avião (§6.7). |
| **B. Hangares** (HANGAR) | Avião em 50%. O tamanho é o que cabe: a envergadura na largura de dentro (38 / 46 a 62), a deriva debaixo de h. | **Portão fechado**: inteiro lá dentro, o nariz a 2 ou mais do portão. **Meio descido ou aberto**: meio para fora, se o nariz passa debaixo da abertura (A320 e E190 no regional). Manutenção (25%): um motor no chão, num cavalete, as carenagens abertas. **Hangar desabado (30%)**: o avião ESMAGADO (a deriva quebrada e deitada ao lado, o teto da fuselagem afundado, uma asa caída) e de 2 a 4 peças de escombro do teto em cima da fuselagem (PECA, na altura exata). |
| **C. Aviação geral** (hangarzinhos; um **lugar novo no nível 2**: um por hangarzinho, o meio em (u do hangarzinho, v ≈ 84,5), nariz para +v) | Por hangarzinho: avião P na frente e amarrado 55%, dentro (se couber) 15%, nada 30% (sobram as argolas). | Dos que estão na frente: virado pelo vento 12% (de costas, de 3 a 10 blocos a sotavento, as cordas arrebentadas), capotado de nariz (a hélice no chão, a cauda para o alto) 10%, uma asa no chão 15%, o resto G0/G1 (pneu murcho 40%, a porta aberta). As argolas são um bloco pequeno posto pelo nível 3; a corda é acessório do modelo. |
| **D. Taxiway** (TAXIWAY) | 40% com avião; desses, 25% com um segundo atrás, a 1 ou 2 comprimentos (a fila). | G0/G1 70%, G2 30% (a roda num buraco ou numa cratera avulsa). Proposta: ancorar na marca de espera da saída mais perto da cabeceira (uma mudança pequena no nível 2). |
| **E. Pista** (PISTA) | 30% com avião: alinhado ou abortado, G0/G1 30%; trem do nariz quebrado ou pneus queimados, G2 30%; pouso de barriga, G3 40% (partido em 2 em 40% desses; o sulco riscado atrás). | **Forçado**: se o contorno encosta numa cratera da fileira (9 a 15%, F5), a cena vira **ATINGIDO PELA FILEIRA**: G4/G5 com o centro na cratera e os pedaços jogados em raio, não ao longo do movimento. |
| **F. Fora da pista** (FORA_DA_PISTA) | 20%: a saída de pista. | O nariz enterrado na terra (de −4 a −6°), uma ponta de asa baixa, os sulcos do trem principal na terra revirada (nível 2). |
| **G. O ACIDENTE** (um registro novo do nível 2, `Acidente`: o ponto do primeiro toque, a direção, o comprimento, a meia largura, o centro do fogo) | Regional 30%, internacional 40% dos aeroportos. | **G1 overrun (35%)**: passa a área de parada (32/48) e a terra (32/48), rompe a cerca (um rombo novo na travessia) e para a 0 a 60 além dela, entre as luzes de aproximação daquela ponta (forçadas a quebrada ou caída). G3 em 50%. **G2 undershoot (25%)**: o toque a 60 até a aproximação além da cabeceira, o campo de destroços na direção da pista, as luzes no caminho quebradas, a cerca intacta ou rompida. G4, queimado em 60%. **G3 na pista (40%)**: de 120 a 300 ao longo da pista; o destroço principal sai para a terra entre a pista e a taxiway (v de 19/28 a 62/90) ou para o lado de fora; o rachado e a fuligem no pavimento; as luzes de borda no caminho quebradas. Com fileira, em 50% começa na cratera (a causa e o efeito, como a sanfona depois do trilho arrancado). Porte: regional CU/JR 60%, TH 40%; internacional WG 35%, WM 15%, CU 50%. |

O lugar PISTA ou FORA_DA_PISTA que cai no caminho do acidente sai da lista (no `planejarLugares`).

### 4.2 Fora do aeroporto ("pelo ambiente": **proposta para o dono confirmar**)

| Cena | Taxa | O que é |
|---|---|---|
| H1. Queda na linha de aproximação ou decolagem | 15% dos aeroportos | De 400 a 3.000 da cabeceira, a até ±150 do prolongamento do eixo (fora do alcance da planta). G4/G5 com caminho de 200 a 450. |
| H2. Ermo | uma grade própria de **8.192 × 8.192 com 13%**: 1 a cada **~516 km²**, ~18,6 num mundo de 98 × 98 km | A queda inteira (G4/G5, caminho de 200 a 500) 45%. O pouso de barriga no ermo (G3, sulco de 80 a 200, o avião no fim) 20%. "O que caiu do céu": de 1 a 3 pedaços sozinhos (uma asa na areia, uma seção meio enterrada de −20 a −35°, um motor numa cratera de 6 a 15, a cauda de pé) 25%. A queda de um P perto de uma vila (de 100 a 300 da borda) 10%. |
| H3. Avião contra prédio da cidade | **não agora** | Exige uma reserva nova na planta da metrópole, já aprovada e cara (5,4 s). Dentro do aeroporto já dá com segurança: o terminal (o nariz pela fachada, numa explosão da planta) e o hangar desabado (B). Proposta para depois. |

### 4.3 As contagens

Com as chances acima (simulação de 20.000 aeroportos por classe, script `contagem.py` no scratchpad):

| | Regional | Internacional |
|---|---|---|
| Aviões por aeroporto | **5,7** (1,7 do porte P) | **6,8** |
| Estado | 3,3 G0/G1, 1,9 G2, 0,5 G4/G5 | 4,0, 2,1, 0,7 |
| Blocos com ficha dos aviões | ~40 | ~78 |
| Destroços médios (veículo) | ~18 | ~23 |
| Destroços pequenos (bloco) | ~46 | ~60 |

- Os veículos de serviço de hoje dão 5,5 por aeroporto (131 em 24, doc 12).
- **Densidade** (os aeroportos dão 1 a cada 340 km²: 226 em 76.832 km², doc 12):
  - dentro dos aeroportos: ~1,7 a 2,0 aviões por 100 km²;
  - H1: 1 a cada ~2.270 km²;
  - H2: 1 a cada ~516 km².
  - Para comparar: 3,1 veículos de trilho por 100 km² (ComposicoesTest). Os aviões ficam mais esparsos que os trens.

---

## 5. As peças espalhadas

### 5.1 A lista

Medidas: corredor único / widebody. "Veículo" quer dizer PECA, com o renderizador e a pose livre. "Bloco" quer dizer modelo JSON, para o miúdo e numeroso.

| Peça | Medida | Tipo | Onde e quantas por queda |
|---|---|---|---|
| Nariz (cabine e radome) | 6–7 / ~10 m | veículo | G3+ (1); 40% girado de 90 a 180° |
| Seção da fuselagem (as pontas emenda ou rasgada) | 8–9 / 11–13 m | veículo | 2–3 / 4–5; de pé 55%, de lado 30%, de costas 15% |
| Cauda (cone, deriva, estabilizadores) | 8 × 12,5 × 6 / 12 × 21 × 9 | veículo | G4: **de pé 60%**, de lado 25%, invertida 15% |
| Deriva solta / estabilizador solto | 6 / 9 m; 6 / 10 m | veículo | esmagado (1); G4 20% / 30% |
| Asa interna e externa (com a ponta) | 9 + 7 / 15 + 14 m | veículo | G2 (a ponta quebrada); G4 de 2 a 4, de 45 a 90° do caminho |
| Motor (nacele e pilone) | 4,4 × 2,4 / 7,3 × 3,4 | veículo | G2 caído junto da asa (15% dos G2); G4 arrancado (80%) |
| Hélice torta / motor a pistão com hélice | 2–4 m | veículo | TH e P (40% ao lado da nacele) |
| Perna do trem do nariz / principal (2 rodas; o WG com o truque de 6) | 2–3 / 4–5 m | veículo | overrun, G4 (de 1 a 3) |
| Roda solta (pneu inteiro, murcho, só o aro) | 1,1 / 1,3 m | veículo pequeno (como o TRUQUE) | G1 (a roda tirada, ao lado do trem); G4 de 2 a 8 |
| Porta de passageiro (às vezes com a rampa murcha) | 0,8 × 1,9 / 1,1 × 1,9 | veículo | G1 8%; G4 de 1 a 4 |
| Painel de chapa, carenagem, porta do porão | 1–3 m | veículo | G2 (debaixo do motor); G4 de 4 a 12 |
| Flap, aileron, spoiler | 3–8 m | veículo | G4 de 1 a 4 |
| Fileira de poltronas (2 ou 3 lugares) | 1,1–1,6 × 0,7 × 1,1 | veículo | G4 de 6 a 25 / de 15 a 40; em volta das quebras |
| Carrinho do serviço de bordo | 0,3 × 0,8 × 1,0 | veículo pequeno ou bloco | G4 de 2 a 8 |
| Contêiner de porão (o ULD, com o canto chanfrado) | 1,5 × 1,6 × 1,6 | veículo | CU e WG, G4 de 2 a 10 |
| Escombro do teto do hangar (chapa e viga tortas) | 2–4 m | veículo | só o esmagado (de 2 a 4) |
| Malas (de 1 a 3, uma aberta) | 0,5–0,8 m | **bloco** | G4 de 20 a 100. Liga com o overhaul do loot: a "bolsa" é um guardado futuro ([[loot-overhaul-futuro]]) |
| Pedacinhos (chapa de 0,5 m, almofadas, coletes) | camada fina | **bloco** | G4 de 20 a 80 |
| Argola de amarração | — | **bloco** | aviação geral (3 por lugar) |

### 5.2 Como o campo de destroços se arruma (G4/G5)

Tudo é medido em t, de 0 a 1, ao longo do caminho, a partir do primeiro toque:
- **t de 0 a 0,15**: o sulco (fora do pavimento, 1 a 2 de fundo e 3 a 9 de largura, com a terra jogada dos lados) ou o rachado e a fuligem no pavimento, e o que é leve: os painéis, as portas do trem, uma roda.
- **t de 0,15 a 0,45**: os motores e as pernas do trem. O motor, pesado, vai mais longe e mais para o lado.
- **t de 0,35 a 0,7**: as asas, a externa primeiro.
- **t de 0,6 a 0,85**: a cauda.
- **t de 0,7 a 1**: o destroço principal (de 2 a 4 seções), com o nariz mais à frente.
- As poltronas, as malas, os carrinhos e os ULD ficam junto de cada quebra (±15 ao longo), mais um rastro ralo.
- O espalhamento de lado é σ = 3 + 0,08·d, cortado na meia largura do corredor do nível 2 (de 15 a 30).
- **O fogo**: o centro fica no pedaço da caixa da asa, com raio de 10 a 25. Pinta a fuligem no chão (nível 2: o `concreto_queimado`, que já existe, no pavimento; um bloco novo ou uma camada de fuligem na terra) e queima os pedaços (o grau 4).

---

## 6. As regras do lugar

### 6.1 O chão: a conta tem de ser igual ao mundo

- **Dentro da cerca**, a conta já é o mundo: H, o miolo da cratera pela fórmula de PA:997, o `firmeEmH` (PA:1356). A roda do avião e todo pedaço deitado ficam só em coluna firme. O destroço pequeno pode cair DENTRO do miolo da cratera (o fundo é conhecido), o que dá um detalhe natural.
- **A faixa da mistura e o overrun além da cerca**: o `ChaoDoAeroporto.aplainar` (CdA:57) ganha as colunas do corredor do acidente. Põe o chão da conta (`alvo` com o cru), tapa as ravinas e as crateras do gerador (F14) e limpa as árvores.
- **H1 e H2**: um passo novo, `ChaoDaQueda.aplainar`, no `Estrada.place` logo depois do `ChaoDoAeroporto.aplainar` (ES:128). Faz a superfície planejada (o cru suavizado, o sulco, a cratera do impacto, a fuligem), tapa o que o gerador cavou e derruba as árvores do corredor, deixando de 2 a 6 troncos partidos na Floresta Morta.
- **O lugar só serve** se o cru numa grade de 16 dentro do corredor variar ≤ 8 e ficar fora do bioma vulcânico.

### 6.2 Nada flutua

- Avião inteiro ou avariado: a pose pelos 3 apoios (§2.5).
- Pedaço: o `apoiar` com vão ≤ 0,85 (CO:87); senão o lugar é recusado e a conta tenta a próxima posição, como a sanfona faz: o giro inteiro, depois 0,7, 0,5, o outro lado e o recuo (SF:285).
- Bloco pequeno: só em coluna firme pela conta e só em célula livre (o `livre` de EST:173). Nunca em cima de uma célula PARTE.
- **Meio enterrado**: o pedaço afunda de 15 a 45% da altura no Deserto Queimado, de 5 a 20% no Leito Seco e 0 no Ermo de Pedra e no pavimento. O monte de areia em volta (as células a 1 ou 2 da caixa, só no ar) é posto pelo Estacionar, calculado na conta.

### 6.3 Nada encosta: a caixa com a altura

- Estender o `Trens.Caixa` (TR:229) com o intervalo de altura [baixo, alto] de cada pedaço. Dois pedaços colidem se as caixas 2D se cruzam (FOLGA 0,3, CO:79) **e** as alturas se sobrepõem.
- A asa passa por cima do tambor (1 m), do mastro toco (1 a 3 m), do mastro caído, da luz de borda e da carreta (1,9 m). Não passa por cima do mastro de pé (14 a 18 m), da biruta nem de prédio.
- A mobília entra com a altura de cada objeto (`objetosEm`, PA:1420).
- Os pedaços de baixo (a roda, o fundo da fuselagem, a nacele, a cauda caída) exigem o `chaoLivre` (PA:376). A asa exige só "nada alto".

### 6.4 Longe de quê (o corredor do nível 2 já respeita; o nível 3 confere de novo)

| | Rodovia e acesso | Trilho | Reservas | Vila ou metrópole | Ruína | Aeroporto |
|---|---|---|---|---|---|---|
| Acidente (G) | — | — | — | — | — | ≤ 60 além da cerca (F8); dentro, fora dos lotes e das ruas (o `pertoDeLote` e o `pertoDeRua` +1, PA:883-907) |
| H1 | borda + 40 | folga + 40 | 30 | raio + 200 | raio + 60 | — |
| H2 | ≥ 200 | ≥ 150 + folga | ≥ 64 | raio + 200 (o P: raio + 100) | raio + 60 | ≥ 300 do alcance de qualquer aeroporto, ≥ 640 do vulcão |

Os acessos do metrô ficam dentro da cidade e saem pelo raio. Os postos ficam na beira da rodovia e saem pela distância da rodovia.

### 6.5 A ordem dos chunks não muda nada

- Cada aeroporto e cada queda é calculado uma vez, pela semente, e guardado ("get, calcular fora, putIfAbsent", LRU de 256 como em NA:173-188).
- Cada chunk pede os pedaços com o meio a ±ALCANCE dele e escreve só as células dele. O bloco do meio vai na célula livre mais baixa da coluna do meio (EST:116-160). Todo pedaço passa no `temMeio` (PG, a coluna do meio): o pedaço solto desliza até meio bloco (`comMeio`, NA:505); o montado não desliza, e o modelo garante a célula.
- Os sorteios usam canais novos (1358 em diante; livres hoje: 1314, 1332, 1338, 1348, 1349 e de 1358 a 1399, na tabela `CANAIS`) e sais novos no Carros (0xCA77_0013 em diante). A sequência de hoje não muda; só mudam as luzes e a cerca onde houver acidente.

### 6.6 Com as crateras, as luzes, a cerca e os prédios

- **A fileira**: o avião da pista vira "atingido" (F5). O acidente na pista começa na cratera em 50%. O avião da posição e o da taxiway desviam o trem do miolo (é o `firmeEmH`).
- **As luzes de borda e de aproximação no caminho**: o estado é forçado (quebrada, caída ou sumida) pela planta, em `mobilia`, que lê o `Acidente`. As peças das juntas continuam as do `pecas` (PA:1236).
- **A cerca**: um rombo novo na travessia (o `cerca()`, PA:1024, já lê a lista de rombos).
- **Os prédios**: só os do aeroporto (B, esmagado; a fachada do terminal numa explosão). O nível 3 confere no Volume que as células do avião estão em ar.

### 6.7 Os veículos de serviço vêm depois do avião

- O `NoAeroporto` passa a ler o avião da posição:
  - a porta 1E de verdade (a posição e a soleira no META do modelo) dá a `lancaPara(soleira)` quando a soleira é ≤ 3,79; acima disso (WM, WG), só a escada parada;
  - o porão direito dá a fila de bagagem;
  - as caixas do avião entram no `Patio.cabe` (NA:208) com a altura.
- No TH, a porta tem a escada embutida no modelo: sem o caminhão da escada.
- **Tipos novos opcionais** (decisão do dono): o trator de reboque (pushback) e a esteira de porão.

---

## 7. A ordem de leitura (sem ciclo)

| Nível | Quem | Lê | Quem lê |
|---|---|---|---|
| 0 | Povoados, Greide, Desgaste | — | todos |
| 1 | Ferrovias | 0 | o sítio, as plantas, as quedas |
| 1,5 | `Aeroportos.sitio` (só geometria, LRU) | 0, 1 | a planta do aeroporto, **QuedasDoMundo** |
| 2 | **PlantaDoAeroporto** (com o `Acidente`, os lugares da aviação geral, os estados forçados das luzes e da cerca, a fuligem e o sulco no `superficie`) | 0, 1, 1,5 | ChaoDoAeroporto, Construcao, Rodovias, Carros |
| 2 | **QuedasDoMundo** (novo: H1 e H2; o corredor, o centro do fogo, o tipo) | 0, 1, 1,5; **nunca** uma planta | ChaoDaQueda (o passo novo no Estrada.place), Carros |
| 3 | **Avioes** (novo, no Carros: os pedaços, as poses, os destroços e os blocos miúdos) | o nível 2, mais os Volumes do hangar e do terminal (`rodovias.volume`, como as Paleteiras) | NoAeroporto, Estacionar |
| 3' | NoAeroporto | o nível 2 e o Avioes | Estacionar |

**A ordem dentro da planta:** `pistaETaxi → predios → ruas → planejarCrateras → planejarAcidente (novo) → mobilia (lê o acidente) → deitar → planejarLugares (pula o que cai no acidente; acrescenta a aviação geral)`, em PA:274-284.

**A ordem no chunk:** `Terraplenagem → ChaoDoAeroporto.aplainar (com o corredor do acidente) → ChaoDaQueda.aplainar → ruas e trilhos e postes → ChaoDoAeroporto.mobiliar → Construcao → Mobiliario → ObrasDoMetro → DEPOIS: Frota… → Composicoes → VagoesDoMetro → Avioes → NoAeroporto → Paleteiras → os blocos miúdos por último`.

**As travas:**
- A planta nunca lê o Avioes nem as quedas: o H1 fica sempre além do alcance dela, e as quedas ficam a ≥ 300 de todo alcance.
- As quedas leem só os sítios.
- No nível 3, o avião nunca lê o NoAeroporto.

---

## 8. Os testes a escrever, e o que muda nas medidas

**Testes novos:**
- a montagem (as juntas a < 0,05 px);
- o `temMeio` de toda peça em 24 rumos e nas 5 posturas;
- nada flutua (os apoios e o vão ≤ 0,85; o bloco miúdo em chão firme);
- nada encosta (a caixa com a altura, FOLGA 0,3; nada em lote, rua, trilho, reserva ou miolo proibido);
- a ordem dos chunks (embaralhada, os mesmos pedaços);
- as contagens contra as chances (como em PlantaDoAeroportoTest:464);
- a variedade: nenhuma cena com mais de ~35% dos aviões, a cauda de pé ≈ 60%, nenhuma combinação igual de pintura e estado em dois aviões do mesmo aeroporto acima do esperado;
- o custo: ms por aeroporto e por queda, e a Pegada da maior peça.

**O que muda nos testes de hoje:**
- os números do **NoAeroportoTest** (as posições com avião mudam a escada e as filas);
- o **PlantaDoAeroportoTest** (os objetos e a cerca onde houver acidente);
- a tabela **CANAIS** no AeroportosTest (os canais novos).

---

## 9. Riscos, e o que é do dono

1. **Ainda não existe pátio remoto.** As posições à frente da faixa das pontes já são as "remotas" (NA:298). O FORA_DA_PISTA e a taxiway completam.
2. **A ponte encostada na porta** exige alinhar as pontes com as posições (PdA:214-219). Fica para depois.
3. **O teco-teco dentro do hangarzinho** exige 14 de largura no lugar de 12 (proposta pequena no nível 2).
4. **A distância de desenho** (128, F12) e o **orçamento de textura** dos pedaços (uma camada a mais com o queimado) são do estudo do desenho. Os destroços médios somam ~15 tipos de ~0,3 MB.
5. **Para o dono (propostas a confirmar):**
   - as quedas fora do aeroporto (H1 e H2: a taxa de 1 a cada ~516 km² e os 4 tipos);
   - o "queimado" como grau novo;
   - avião contra prédio só dentro do aeroporto por agora (H3 depois);
   - os veículos novos (o pushback e a esteira);
   - a pista de terra perto das vilas para o voo intermunicipal (pergunta aberta);
   - a taxa de 20% de aeroportos, que o M4A2 revê. Os números deste estudo não dependem dela.