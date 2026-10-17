---
title: Estudo de variação (fase 0) — o lixo nas ruas, o aterro sanitário e a infraestrutura elétrica
atualizado: 16/10/2026
cobre: os itens 2 (o lixo) e 3 (a energia) da atualização de variação; o que existe hoje (o LixoNasRuas, os postes da rodovia, as juntas, a subestação da indústria, o renderizador da cancela), o jeito das estruturas longas não quebrarem na divisa, a proposta de cada parte, o dado real dos aterros, os arquivos, os nomes reservados, os canais, o tamanho e o corte. Só leitura; tudo proposta do agente
---

# Estudo de variação: a rua e a energia (fase 0, 16/10/2026)

Só leitura: nada mudou em `mods/` nem em `lab/`. Li o código do main em `f84cd3d`, conferi a API do 1.20.1 com `python lab/fonte_mc.py`
e busquei o dado real dos aterros (SNIS, ABREMA; as fontes no fim). O pedido é o do dono ([[../../01-capitulo-1-ambientacao]], "A
atualização de variação"); **o resto é proposta do agente** (⚑). Números: com fonte citada, "conta minha" (mostrada) ou "a medir".
Li também o estudo vizinho `estudo-veiculos.md` (os pedidos dele a esta frente estão na seção 2).

Abreviações. Ruínas (`mods/ruinas/src/main/java/com/devilsden/ruinas/`): **PDL** `estrada/PostesDeLuz.java`, **EST** `estrada/Estrada.java`,
**LEI** `estrada/Leito.java`, **SIN** `estrada/Sinalizacao.java`, **POV** `povoado/Povoados.java`, **DES** `industria/Desenhos.java`, **IND**
`industria/Industrias.java`, **PRE** `presidio/Presidios.java`, **MAT** `industria/Material.java`. Decoração (`mods/decoracao/.../decoracao/`):
**LNR** `LixoNasRuas.java`, **MOB** `Mobilia.java`, **MBR** `Mobiliar.java`. **D08**, **D14**, **D15**: `docs/arquitetura/08-cidades-e-estradas.md`,
`14-a-decoracao.md`, `15-a-industria.md`. **EV**: `estudo-veiculos.md` (esta pasta).

---

## 0. A resposta curta

1. **O lixo de hoje:** um monte em 4% das colunas de calçada das ruas e avenidas (LNR:20, 79-86), nunca na pista nem na rodovia (LNR:83):
   ~1 a cada 6 blocos de rua (conta minha: 2 colunas de calçada de cada lado, POV:49 e 54), 42% pretos (LNR:31-34; EV seção 1). Não existe
   lixeira de casa, caçamba, caminhão de lixo nem aterro (busca em `mods/`: só a LIXEIRA_DE_POSTE da praça).
2. **Proposta do lixo:** os 4% ficam ("o que já funciona"), com mais cor e os miúdos novos (a sacola rasgada, o jornal, as garrafas, as latas:
   o preto cai para 26%); as lixeiras em ~40% das casas e as caçambas verdes do comércio, com o PLANO nas Ruínas (o caminhão de lixo do Carros
   lê: EV seção 5); os focos em volta delas; a cota por 8 blocos de calçada contra a saturação. A cobertura vai de ~4% a ~5,5% (conta minha).
3. **O aterro sanitário:** 652 aterros sanitários para 4.589 municípios (SNIS-RS 2020) = **1 para cada 7,0** (8,5 contando os 5.570). No mapa,
   17,2 cidades por 100 km² (D08:1624). Pelo porte (o aterro é regional): 60% das metrópoles e 8% das vilas = 1 para cada 8,6 cidades, ~2,0 por
   100 km², ~1 visto a cada ~100 km de rodovia. ⚑ São ~4,6 vezes os distritos industriais: o corte é só nas metrópoles.
4. **A energia de hoje:** a rodovia tem poste de ponta a ponta, 1 a cada 36, **alternando o lado**, 35% inteiros (PDL:200-219), todos de metal;
   **não há fio nenhum** no código: a "fiação conectada" de 07–08/10/2026 são as juntas (D08:643-686). A subestação é só um lote de 41% dos
   distritos industriais, com a torre de transmissão (DES:869-923, 969; D15:47), e nenhum cabo sai dela.
5. **Proposta da energia:** a rodovia em regimes (o metal iluminado junto das metrópoles, a madeira com fio junto das vilas e em parte do meio,
   a madeira sem fio, o vazio), os postes de um lado só, os fios desenhados no cliente (o molde da cancela; a API 1.20.1 conferida); as
   subestações na franja de 85% das metrópoles e 30% das vilas; a alta tensão octilinear entre elas (torres treliçadas de 30–38 a cada ~130,
   cabos em catenária); a subestação de cada planta industrial.
6. **A divisa e os riscos:** o cabo **não é bloco** (nenhum chunk o corta) e a torre é uma Obra coluna a coluna (seção 1.3); mexer nos postes
   da rodovia muda o NoPoste (o `RodoviasDeAntesTest`) de propósito; "aterro" já é o aterro da estrada (198 vezes no código): o novo é **aterro
   sanitário**; ISOLADOR e TRANSFORMADOR estavam nos blocos futuros da indústria (D15:34).
7. **Tamanho:** o lixo (rua e aterro) ~6–8 M tokens e 16–23 h; a energia ~9–12 M e 25–36 h; com o corte, ~9–12 M no total (seção 6.4).

---

## 1. O que existe hoje

### 1.1 O lixo

| o quê | como é | onde |
|---|---|---|
| o monte da calçada | 4% das colunas (`CHANCE`), pelo dado da posição com o sal do lixo; só a CALÇADA de rua (a da vila e a avenida); perto do trilho, nada | LNR:20, 52-55, 79-86 |
| o que é | saco 18%, sacos 12%, lixo espalhado 24%, entulho 14%, pneu 12%, caixa 12%, papelada 8% | LNR:31-34 |
| o estado | tombado 25% (se tomba), gasto 40%, inteiro 35%; o rumo pela posição | MBR:332-333, LNR:86 |
| a meia-laje | o volume descido meio bloco ou a camada fina (`naLaje`) | LNR:40-50, MBR:315-325 |
| o topo | pela conta (o greide e o `Leito.topoDaCalcada`), nunca pelo heightmap | MBR:312, LEI:33-39 |
| onde não entra | onde o mundo não tem ar, onde há veículo (a Frota, as vagas, a queda) | MBR:340-346 |
| o desenho | o lixo espalhado é a camada de 0,25 px com 10 a 14 pedacinhos de 1–3 px (papel, lata achatada, plástico, sem rótulo) | `lab/gera_texturas_decoracao.py` (`lixo`) |
| os outros lixos | a lixeira de poste da praça, o lixo da feira e da oficina (D14:243, 240), o lixo do acampamento (`LIXO_DE_ACAMPAMENTO`) | MOB:30, MAT:49-50 |

### 1.2 A energia

| o quê | como é | onde |
|---|---|---|
| o poste da rodovia | a cada 36 (no meio do espaço), o lado alternando pelo k par ou ímpar, na beira de fora do acostamento (a borda − 0,5); a 80 das pontas do trecho, fora do trecho destruído | PDL:177-184, 214-226; EST:89 |
| os estados | inteiro 31,5% (6 de altura, o cotovelo, o braço de 2 e a luminária apagada), batido 3,5% (o carro do NoPoste), toco 25%, caído 20% (4 deitados ao longo da estrada), sumido 20% | PDL:39-48, 200-211 |
| o mundo | o poste só nasce em chão firme na altura da pista (±1) | EST:441-446 |
| a rua e a avenida | 20 e 24, alternando; a laje vira a sapata | PDL:177-179, 284-292 |
| as juntas | o cotovelo, a ponta com a abraçadeira, o toco com as lascas, o caído partido: a regra única pela vizinhança no plano | D08:643-686 |
| fio | **nenhum**: a busca por fio, cabo, fiação, catenária e isolador só acha a subestação da indústria; os "cabos" do metrô são o POSTE deitado | `estrada/PlanoDoMetro.java`:33 |
| a subestação | lote do distrito (peso 14; no máximo uma: 34 em 83 distritos): o cascalho, o alambrado, 2 a 4 transformadores, 2 pórticos com os barramentos, a casa de comando e a torre de 28–36 (+3 de mastro) com os braços de ±5 e ±7 ao longo da frente e as correntes dos isoladores | DES:869-923, 926, 946, 969; IND:63, 70; D15:47 |
| o desenho além do bloco | a cancela (a ficha no BE, a lança em qualquer ângulo, 96 de distância), os carros e os aviões (128 e 256); a guarda do quadro (uma vez por quadro, no campo de visão) | `client/CancelaRenderer.java`:139-146; `client/GuardaDoQuadro.java`:47-53; `carros/client/CarroRenderer.java`:56-57 |
| a API do 1.20.1 | `BlockEntityRenderer`: `shouldRenderOffScreen` (falso), `getViewDistance` (64), `shouldRender`; a guia do jogo (`MobRenderer.renderLeash`) é uma fita de 24 pedaços com `RenderType.leash()` | fonte_mc: `BlockEntityRenderer.java`:14-24, `MobRenderer.java`:49-85, `RenderType.java`:910 |

### 1.3 Como o que é longo não quebra na divisa (os jeitos de hoje)

1. **O plano inteiro, uma vez, conta pura, guardado:** as rodovias por quadrado de 256 (`estrada/Rodovias.java`:67, 383); o greide do trecho
   inteiro na primeira pergunta (D08:76-86); a rota do trilho (o A* octilinear, `povoado/Roteador.java`:12-34); os sítios por região de 256
   (`industria/IndustriasDoMundo.java`:41).
2. **Cada chunk só escreve as colunas dele** e pergunta ao plano o que vai em cada uma; a coluna é de quem tem o menor |lado| (LEI:87-99).
3. **A altura sai do plano, nunca do mundo:** o greide (o chão cru do `getBaseHeight`, ~2,1 ms por medida: D08:1626) e o topo da calçada.
4. **O que passa para o vizinho é planejado inteiro**, e cada chunk põe o pedaço dele (o braço, o caído, o semáforo: D08:604-607); ou só
   entra se cabe num chunk só (o `JuntoDosCarros`: "nunca sai pela metade").
5. **O corredor:** nada nasce a menos da folga (o trilho, 22: `estrada/CorredorDoTrilho.java`; os sítios a 40 das rodovias).
6. **O terreno reservado pela conta** (`terra/TerrenoReservado.java`; `DevilsDenRuinas.java`:63-69), contra a cratera do vizinho.
7. **O que vai pelo ar sem bloco:** a lança da cancela (a ficha no BE, desenhada no cliente). A rede elétrica usa os sete: a torre é uma Obra
   coluna a coluna (o molde da indústria, que as bases reusam: `militar/ObrasDaBase.java`:8-11), e o cabo é o 7.

---

## 2. O lixo nas ruas

### 2.1 O monte de hoje com mais cor (o pedido do EV: "mais cor e menos saco preto")

A mesma chance e as mesmas colunas (o canal 0); muda só a divisão do canal 1 (LNR:31-34). ⚑ Saco 12, sacos 8, lixo espalhado 14, entulho
12, pneu 6 (**redondo**, o pedido do EV), caixa 12, papelada 6 e os novos: **sacola rasgada 12, jornal 8, garrafa PET 4, garrafas de vidro 3,
latas 3** (soma 100). O preto vai de 42% para 26%.

### 2.2 Os miúdos novos (a sacola rasgada e companhia)

| peça (Mobilia, no fim) | a forma | o desenho (16×16 por código, sem letra nem marca) |
|---|---|---|
| SACOLA_RASGADA | o saquinho murcho (6×3×5 px) e o que saiu dele na camada de 0,25 px | o branco sujo com a dobra cinza; o conteúdo: casca, papel, embalagem lisa |
| JORNAL_NO_CHAO | 1 a 3 folhas na camada, uma dobrada (1 px) | cinza claro, as colunas em blocos de cinza, nunca linhas que leiam letra ([[../../../aprendizados/o-icone-pequeno-engana]]); amarelado no gasto |
| GARRAFA_PET | deitada (2,5×2,5×7 px), com a tampa | translúcida (recorte) incolor ou verde-água, sem rótulo |
| GARRAFAS_DE_VIDRO | duas deitadas e um caco | o marrom e o verde dos cacos de hoje |
| LATAS_AMASSADAS | 2 ou 3 cilindros achatados (2×3 px) | o alumínio e uma cor lisa, sem marca |
| (de hoje) GARRAFAS_QUEBRADAS | a camada de cacos | na frente do bar e da lanchonete |

Todas passáveis (sem colisão; só o contorno para quebrar), com 2 a 4 arranjos pela posição (girado, deslocado: [[nada-com-cara-de-padrao]]) e
a versão `_NA_LAJE`. Onde: no sorteio do monte (2.1); na **sarjeta** (a coluna de pista junto do meio-fio), 1% (o vento junta ali); no meio da
pista, 0,1%; e nos focos (2.4). O topo da pista pela conta (o greide e a laje do meio bloco), como o da calçada.

### 2.3 As lixeiras das casas e as caçambas do comércio (o plano nas Ruínas)

O caminhão de lixo é da frente dos veículos (CAMINHAO_DE_LIXO e o `NaColeta`, EV seções 5 e 8) e fica "junto de um ponto de coleta", e o
Carros não lê a decoração (D14:39). Por isso ⚑ o **plano** das lixeiras e das caçambas é uma conta pura nova das Ruínas (`cidade/PontosDeColeta`),
lida pelo Carros e pela decoração, e os blocos são das Ruínas, postos por um passo novo depois do `Mobiliario`. A `Sinalizacao` não muda (o
`HashDeAntes` das cidades fica): o plano novo só lê as reservas dela, como o bicicletário lê os postes (SIN:1972-1980). No aterro, esta frente
dá os lugares do caminhão (a frente de trabalho, a balança); pedido ao EV: `NoAterroSanitario` no lugar de `NoAterro` (seção 5).

**As lixeiras** ("como as do Brasil mesmo, que são estruturas metálicas na frente das casas"):

| | a proposta (⚑) |
|---|---|
| quem tem | CASA e SOBRADO: 45% nas vilas, 35% nas metrópoles; o EDIFICIO, o abrigo de grade de 2 blocos (30%); o MURO (a casa derrubada) guarda a lixeira em 12%, tombada e enferrujada |
| onde | na calçada da fachada (a rua paralela mais perto do meio dela, a conta do bicicletário: SIN:1922, 1963); na coluna do meio-fio (55%, onde o caminhão pega) ou na de dentro (45%, encostada no muro, ao lado do portão); ao longo da frente, só no quarto de fora de cada lado, porque a porta e o portão ficam no meio (`cidade/Arquiteto.java`:185-187, 771); a 1 da divisa do lote, a 3 de outra lixeira, nunca defronte de uma entrada nem a menos de 1 de uma peça do mobiliário |
| os modelos | o cesto aramado redondo no poste (40%), o cesto retangular de grade no poste (30%), a caixa de grade com tampa no poste (20%), a de muro (10%, só onde o lote tem muro ou grade); de 18 a 22 px (pede o bloco de cima livre) |
| o estado | inteira 55%, torta 15% (o poste dobrado 22,5°), caída 12% (o cesto no chão junto do poste), só o poste 12%, sumida 6%; a ferrugem 1 a 3 com as chances dos veículos, em pontos e escorridos ([[../../../aprendizados/a-mancha-grande-vira-pele-de-onca]]); a sacola dentro em 35% (o modelo cheio) |
| quantas | ~32 por vila de raio 130 (72 casas: D08:1635), ~1 a cada 90 blocos de rua (conta minha) |

**As caçambas** ("pequenas caçambas verdes na calçada e no meio da rua onde há comércio"):

| | a proposta (⚑) |
|---|---|
| quem tem | o MERCADO 75% (1 a 3), o SHOPPING 85% (2 a 4, no lado de serviço), a FEIRA 70% (1 a 3, na beira dela), a OFICINA 50%, o HOSPITAL 50%, o POSTO 40%, a CONVENIENCIA 30%, a ESCOLA 25%, a LOJA 20% (a cara de bar, restaurante e lanchonete: 40%), o BANCO 15%, a FARMACIA 12% |
| os modelos | a plástica de 4 rodinhas com tampa (o contêiner de 1.000 L, 70%) e a metálica de 1,2 m³ com os pinos de içar (30%), as duas verdes, lisas; 1 bloco de chão, 20 px de altura |
| onde | na calçada, coluna do meio-fio, ao lado da entrada (50%); na pista, encostada no meio-fio (35%); **no meio da rua**, rolada (15%: de 1 a 4 da calçada, girada, metade tombada com a tampa aberta) |
| o estado | inteira 30%, gasta 45% (o verde desbotado, os amassados, a ferrugem na metálica), tombada 20%, sem a tampa 5%; nada aceso (a derretida, só com o queimado estático: pergunta 4) |
| quantas | ~15 a 25 por metrópole, 2 a 6 por vila (conta minha, a medir) |

### 2.4 Os focos e a cota (a regra que impede a saturação)

- **O foco** (quem põe é a decoração, pela conta: ela lê as Ruínas e o Carros, ninguém a lê): a lixeira cheia, caída ou só com o poste (40%
  delas) ganha 1 a 3 miúdos a até 2; a caçamba, 2 a 6 (os sacos, as sacolas, as caixas de papelão) a até 3, mais na tombada; a **mancha LIXO**
  que o Carros publica (o caminhão com a tampa aberta: a API `Carga`, EV seção 6), 3 a 8, também no asfalto.
- **A cota:** a calçada de cada lado em células de 8 blocos, pela estação do trecho (a mesma em qualquer chunk); por célula, no máximo **3
  coisas** de lixo e **1 de volume** (saco, sacos, caixa, pneu, entulho, lixeira, caçamba); a célula de um foco, 6 e 2. Os montes de hoje contam
  e nunca saem: o novo entra só se cabe. Na mesma conta: nada defronte de uma entrada (as 2 colunas do vão), nada igual encostado (as 8
  vizinhas), nada a menos de 1 de uma peça do mobiliário.
- **A medida** (o `LixoNasRuasTest`): a cobertura das colunas de calçada por lado de quarteirão, hoje ~4%; a meta ~5 a 6% na média e
  **nenhum lado acima de 10%**; o preto abaixo de 30%; a prévia `decoracao_lixo_nas_ruas.png` refeita. A conta: 4% (os montes) + ~0,5% (as
  lixeiras e as caçambas) + ~0,6% (os focos) + ~0,4% (a sarjeta) ≈ 5,5% (conta minha).

---

## 3. O aterro sanitário

### 3.1 O dado real e a calibração

- **SNIS-RS 2020** (Diagnóstico Temático Manejo de RSU, Visão Geral, MDR/SNS, dez/2021): 4.589 municípios na amostra (82,4% dos 5.570, p. 17);
  em operação, **652 aterros sanitários**, 617 aterros controlados e 1.545 lixões (p. 42 e 44); dos 2.500 municípios que dividem unidade, 2.181
  (87,2%) mandam o lixo para outro (p. 43): o aterro é **regional**. **A proporção:** 652 ÷ 4.589 = 1 aterro para cada **7,0** municípios (1
  para 8,5 se os 981 de fora não tiverem nenhum).
- **Depois:** o SNIS 2023 (dados de 2022; Poder360, 02/08/2024): 3.085 municípios usam aterro sanitário, 1.593 lixão, 636 aterro controlado;
  a ABREMA (Panorama 2024, pela imprensa): ~3.000 lixões no fim de 2024, e defende a regionalização. O SNIS 2018 contava 687 aterros.
- **No mapa:** 16 vilas e 1,2 metrópole por 100 km² (medido no jogo, D08:1624) = 17,2 cidades. ⚑ Pelo porte: **60% das metrópoles e 8% das
  vilas** → 0,72 + 1,28 = **2,0 por 100 km²** = 1 para cada 8,6 cidades (dentro do real). O sorteio fica acima do alvo (75% e 10%), porque uma
  parte não acha lugar (no distrito: 60% sorteados, 33,6% com lugar: IND:48, D15:41).
- **Raro?** Por área, ~4,6 vezes os distritos industriais (0,43 por 100 km², D15:41). Para quem anda: a faixa vista de uma rodovia (±250) em
  10 km são 5 km² → 0,1 aterro, ~1 a cada 100 km (conta minha). ⚑ Se o dono achar comum no mapa, o corte é só nas metrópoles: 0,72 por 100 km²,
  1 para cada ~24 cidades (pergunta 2).

### 3.2 O desenho

| parte | o desenho (⚑) | os blocos |
|---|---|---|
| o núcleo | retângulo alinhado ao mundo: 180–260 × 140–200 na metrópole, 100–140 × 80–110 na vila; a frente (a portaria) para o acesso | — |
| a entrada (~24 de fundo) | a guarita e a cancela de tubo (o molde da portaria do distrito); a **balança rodoviária** (a laje de 3 × 16 no nível da pista, o tabuleiro de chapa, a cabine de 2 × 3 com a janela); a administração (8 × 6); o galpão de triagem com os fardos (40%); o lavador de rodas, seco | CONCRETO, CHAPA, VIDRO, FARDO (novo) |
| o maciço | as **células em degraus**: 2 a 4 níveis (1 a 2 na vila) de 5 de altura, o talude de 1 em 2 e a berma de 3 com a canaleta (a laje de concreto); por dentro, 2 de lixo compactado e 1 de terra, em camadas (quem cava vê); as células fechadas cobertas com o chão do bioma (a cobertura da rodovia, D08:160-166) e o mato seco | LIXO_COMPACTADO (novo), a terra do bioma |
| a frente de trabalho | um setor de 20–40 × 20–30 numa beira do topo ou de um degrau, o lixo à mostra, a rampa de cascalho de 1 em 8; os sacos e as sacolas por cima são da decoração (o foco grande); os caminhões, do Carros | LIXO_COMPACTADO, CASCALHO |
| os drenos de gás | no topo e nas bermas, a cada 14–18 com ±2 de sorteio (nada em grade): o tubo de 2–3, a coroa de brita e o queimador **apagado** | TUBO, CASCALHO, TAMPA_DE_DRENO (novo) |
| as lagoas de chorume | 1 a 3, de 14–20 × 18–26, 3 de fundo, o talude forrado com a manta preta, o fundo de lodo **seco** rachado, o tubo que chega do pé do maciço; nada líquido | MANTA, LODO_SECO (novos) |
| os poços de monitoramento | o tubo de 1 com a tampa, a cada ~40 na beira | TUBO |
| a cerca e o cinturão | o alambrado nos mourões, com os buracos; fora, a faixa de árvores mortas (a árvore do canteiro: LEI:52-58) em 2 ou 3 lados | ALAMBRADO, TUBO, tronco morto |
| o estrago (0,25 a 0,9) | o sulco de erosão no talude, o lixo aparecendo onde a cobertura saiu, o dreno torto ou caído, a manta rasgada, a guarita sem teto, o galpão desabado de um lado; nada voando (o `Obra.suporte`: [[../../../aprendizados/o-que-ficou-solto-desaba]]) | — |

As regras: nada de água (as lagoas secas), nada de fogo (o queimador apagado; o queimado estático só se o dono pedir), nenhum urubu (sem mobs),
nenhuma palavra na portaria nem na balança (o número do visor pode). Os veículos (o caminhão de lixo, o basculante de hoje) são do Carros.

### 3.3 O lugar

- **O esquema dos sítios** (Pistas → Industrias → Bases → Presidios: cada um copiou a busca do anterior), no **nível 5**: lê os povoados, a
  ferrovia, os aeroportos, as pistas, as quedas, os distritos, as bases e os bloqueios, os presídios, os postos e o chão cru; ninguém o lê, só a
  energia (nível 6), o Carros, a decoração, a reserva do terreno e o dev.
- **Onde:** a raio + folga do centro (⚑ 300, 420, 560 e 720 na metrópole; 160, 240 e 340 na vila; a NBR 13896 recomenda mais de 500 m dos
  núcleos populacionais, por fonte secundária), nos 16 rumos a partir de um giro sorteado; longe dos vulcões (640), das cidades (raio + 250),
  das rodovias (40), dos trilhos (80) e das reservas (64), das ruínas (raio + 30), dos aeroportos (150 e o corredor da aproximação), das pistas
  (60), das quedas (48), dos distritos, das bases e dos presídios (64), dos postos (32); o acesso até a rodovia mais perto (até 400; asfalto na
  metrópole, cascalho na vila; o jeito do presídio: PRE:84-98); o chão com até 24 de desnível na grade de 24 (o aterro de encosta é variação).
- **O chão** de cada coluna pela conta: o alvo é o perfil dos degraus; só aterra, e corta só o morro acima do primeiro nível; a mistura de 16;
  o piso pelo canto da célula ([[../../../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]). **A reserva** no alcance (o núcleo, a mistura e
  o acesso). **A prova** (o `AterrosSanitariosTest`): as pistas, as quedas, os distritos, as bases e os presídios dos mundos 11 e 22 saem iguais
  com e sem os aterros; a proporção medida fica entre 1 para 10 e 1 para 6.

---

## 4. A energia

### 4.1 Os postes das rodovias com fiação

**Por que não basta pôr fio no poste de hoje:** alternando o lado, o fio cruzaria a pista a cada 36 (PDL:219); com 31,5% inteiros, dois
vizinhos inteiros saem em ~10% dos vãos (conta minha: 0,315²): quase nenhum fio ligaria; e o mesmo poste a cada 36 de ponta a ponta de toda
rodovia é o padrão que o dono quer matar. ⚑ A rodovia passa a ter **regimes** por trecho:

| regime | onde (⚑) | o poste | o passo e o lado | os estados (%) | os vãos (%) |
|---|---|---|---|---|---|
| ILUMINADA (metal) | da primeira rua da metrópole até 500–1.400 dela, sorteado por ponta | o de hoje (6, o cotovelo, o braço, a luminária apagada) e o isolador no alto | 36; um lado só (o da rede) | inteiro 58, torto 6 (o PosteTorto sem carro), batido 3,5, toco 12, caído 12, sumido 8,5 | entre dois de pé: os 2 fios 78, sem fio 16, um partido pendurado 6; com o vizinho caído, o fio vai ao chão |
| REDE DE MADEIRA | da borda da vila até 300–900 dela; e 45% dos trechos do meio | madeira tratada de 7–8 (o tronco de 6 px), a cruzeta de 3 blocos com 3 isoladores, o neutro 1 abaixo; perto da vila, 1 em 3 com o braço da luminária e 1 em 15 com o transformador | 72 (as estações pares do 36); um lado só | inteiro 60, inclinado 14, toco 8, caído 10, sumido 4, sem cruzeta 4 | 3 ou 4 fios 84, sem fio 10, partido 6 |
| MADEIRA SEM FIO | 15% dos trechos do meio | a mesma, sem os fios (o furto de cabo) | 72 | inteiro 45, inclinado 15, toco 14, caído 14, sumido 12 | nenhum |
| VAZIA | 40% dos trechos do meio | nenhum | — | — | — |

- **O meio** do trecho: do fim das zonas das pontas, em pedaços de 400 a 1.200 com o regime sorteado (a semente do trecho, canais 2000+).
  Entre duas metrópoles, metal nas duas pontas; entre duas vilas, madeira. Conta minha: ~85–88% de cada rodovia continua com poste (hoje, 100%).
- **Onde começa e acaba:** a linha começa e termina num poste de fim de linha com o **estai** (o cabo de aço até o chão, a 45°, desenhado como
  o fio); a **travessia** (o fio por cima da pista) só na troca de regime, 30%. Na metrópole a rodovia começa na primeira rua (D08:28); na vila,
  entra até a praça, com os postes a partir de 80 do centro (PDL:182-184, `estrada/Desgaste.java`:30).
- **As situações raras:** a sequência derrubada (3 a 7 postes no chão com os fios na estrada: 1 em 12 trechos com fio, ~1 a cada 15 km), o
  transformador caído ao pé, o carro no poste de madeira (o NoPoste também nela), o fio pendurado sobre a pista.
- **O que fica e a prova:** a rua e a avenida não mudam (o `PostesDeLuzTest`, a `ConferenciaDasJuntas`); o passo de 36 fica (a conta dos
  leitores: a `Sinalizacao` pelo `PostesDeLuz.perto`, o NoPoste, o `NaCalcada`, a queda); o **dado 31** de cada poste fica (o regime só muda os
  cortes). O `RodoviasDeAntesTest` do Carros muda **de propósito** (o NoPoste): o integrador tira a digital nova com a prova do limite; se o
  `HashDeAntes` das cidades mudar (a PARE da chegada desvia dos postes), o protocolo de `docs/design/estudos/expansao/LEIA.md` ("O hash de antes").
- ⚠ **A medir:** um poste da rodovia pode ficar na boca do acesso de um sítio (um não lê o outro; o acesso termina na beira da rodovia:
  D15:84-85). Se a conta mostrar, a `RedeDaRodovia` (nível 6) apaga o poste da boca, lida só pelo escritor, pelo fio e pelo Carros; a
  `Sinalizacao` fica no plano de base, senão fecha o ciclo Bases → Sinalização → Postes → Bases.

### 4.2 O fio desenhado (a ficha, o BE e o renderizador)

**Por que não blocos:** a rodovia é uma curva (o arco e o "S": D08:68-70) e o fio tem flecha; o modelo de bloco só gira de 22,5 em 22,5
(o PosteTorto); o fio de blocos viraria escada, e o bloco no ar na divisa dependeria da ordem dos chunks. Desenhado no cliente, nenhum chunk
o corta. O molde é o da cancela (`FichaDaCancela` + `CancelaBlockEntity` + `CancelaRenderer` + a guarda):

- **`FichaDosFios`** (conta pura): por vão, as pontas (relativas ao bloco do BE), a flecha (1,5–2,5% do vão na rodovia, 4–6% na alta tensão),
  quantos fios e o estado de cada (esticado, partido pendurado, caído até o chão, sumido); no poste inclinado, a inclinação.
- **O BE** no bloco do alto de cada poste em pé (o isolador no de metal, a cruzeta no de madeira, a ponta do mastro na torre), com a ficha do
  vão da frente e, quando o de trás caiu, também a do de trás (quem está de pé desenha).
- **`FiosRenderer`** (cliente): cada fio é uma fita de 24 pedaços como a guia do jogo (`RenderType.leash()`: cor por vértice e luz, sem
  textura), cinza-escuro de 1/16 de bloco (1/10 na alta tensão), a luz de cada ponta (`LevelRenderer.getLightColor`, como a cancela);
  `shouldRenderOffScreen` verdadeiro, `getViewDistance` 128 na rodovia e 256 nas torres; a `GuardaDoQuadro` com a caixa do vão.
- **A curva:** y(t) = (1 − t)·yA + t·yB − 4·f·t·(1 − t) (nessas flechas, a catenária dá o mesmo pixel: proposta); o fio caído termina no
  chão do poste caído, que é o greide (o acostamento fica na altura da pista: EST:441-446).
- **A ponta que faltou** (o poste que a Estrada não pôs: o topo fora de ±1): com o chunk da outra ponta carregado, o renderizador confere o
  bloco do pé; se não é poste, o fio pende 3 blocos da ponta de cá (o "fio arrebentado").
- **O inclinado** (a madeira podre, 8° a 20°): o pé com o mesmo BE desenha o poste girado pelo modelo de bloco (`renderSingleBlock`, como o
  mastro deitado da cancela), os fios no alto girado; a colisão só no pé (⚑). **O custo (a medir):** ~14 BEs por km na madeira, 28 no metal;
  ~10 a 30 na tela; ~50 quadriláteros por fio.

### 4.3 As subestações das cidades

| | a proposta (⚑) |
|---|---|
| quem tem | 85% das metrópoles (a 2ª, do outro lado, em metade das de raio ≥ 465); 30% das vilas ("algumas podem não ter"; as outras recebem pela rede de madeira da rodovia): pergunta 1 |
| onde | na franja, como o presídio (folgas 30, 50, 80 e 120 da borda; o presídio usa 40 a 140: PRE:67), do lado da metrópole vizinha (de onde vem a linha); o acesso até a primeira rua ou a rodovia; nível 5,5 (lê o aterro) |
| o desenho | o da indústria (DES:869-923) em variações: 2 a 4 transformadores, 1 ou 2 pórticos, a casa de comando de um lado ou do outro, 1 ou 2 torres de chegada no fundo; a da vila, a mínima (1 transformador, 1 pórtico, a cabine) |
| os alimentadores | 3 a 8 postes com os fios, do portão até a borda da cidade (o poste e o fio de 4.1: madeira na vila, metal na metrópole) |

### 4.4 A rede de alta tensão

- **Quem liga:** cada subestação de metrópole às **duas mais perto** até 12.000, nos dois sentidos (a regra das rodovias: POV:23-24); cada
  subestação de vila à de metrópole mais perto até 5.000; cada distrito à subestação da metrópole dele (o lote SUBESTACAO; sem ele, a da maior
  planta, 4.5).
- **O traçado** (octilinear, como o trilho: `povoado/Roteador.java`:34): 2 ou 3 pernas retas (o eixo e a diagonal), a torre de ângulo em cada
  vértice; a primeira perna sai pelo fundo da subestação, de través dos braços da torre de chegada (DES:969 põe os braços ao longo da frente);
  vale o primeiro candidato que passa; nenhum, a linha não existe.
- **As torres:** cada perna em vãos iguais de ~130 (100 a 160; ~90 nas vilas e nos distritos); o lugar desliza ±8, 16 ou 24 se cai em algo; a
  altura pela folga do cabo (o ponto mais baixo ≥ chão cru + 10 a 1/4, 1/2 e 3/4 do vão; ≥ greide + 12 sobre a rodovia e o trilho); a família
  por linha: a autoportante (a torre de hoje com as faces em treliça, `TRELICA_CRUZ` entre os anéis: MAT:31), a de ancoragem nos vértices e a
  cada ~10 nas retas longas, a estaiada em V em 30% das linhas (os estais no renderizador); na vila e no distrito, a pequena (18–24); a placa
  com o número (os números valem).
- **Os estados** (⚑): inteira 85%, sem um braço 8% (já existe: DES:969), partida 4% (o alto caído ao lado, o monte de viga, os cabos dos dois
  vãos no chão), só as pernas 3% (o furto); os vãos: os 4 condutores e o para-raios 85%, sem cabo 10%, um condutor partido pendurado 5%.
- **Longe de:** os vulcões, as cidades (o círculo + 60), os aeroportos (o alcance e o corredor de ±200 até 1.500 da cabeceira), as pistas (o
  alcance e ±80 até 400), as quedas, os distritos (menos o destino), as bases, os presídios, os aterros, as ruínas e os postos (o pé); o pé a ≥ 24
  do eixo das rodovias e a ≥ 30 do trilho (o corredor de 22); o cabo cruza a rodovia e o trilho em qualquer ângulo, por cima.
- **No chunk** (nível 6: lê tudo, ninguém lê as linhas, só o escritor, a reserva e o dev): a torre é uma Obra (a `Colocada` de 4 frentes; o
  braço da perna diagonal é a VIGA_DIAGONAL nova, o modelo girado 45°), coluna a coluna; o y0 pelo chão cru no meio (o plano); cada perna desce
  até o chão do mundo na sapata de concreto (como os pilares da ponte: D08:117-120); as árvores do pé derrubadas
  ([[../../../aprendizados/quem-corta-o-terreno-derruba-a-arvore]]); a reserva do terreno no pé e no monte da partida.
- **O custo (a medir):** ~4 medidas do chão cru por torre (~8 ms); a linha de 7,5 km (~58 torres), ~0,5 s, uma vez. **Quantas** (conta minha):
  por 100 km², ~1 subestação de metrópole e ~11 km de rede principal (~80 torres); as vilas somam ~4,8 subestações e ~14 km (o corte natural,
  se as fotos mostrarem linha demais); ~25 km de linha para os 37 km de rodovia (D08:1623).

### 4.5 A subestação de cada planta industrial

- **A leitura do agente:** "cada planta industrial" é cada lote de planta (a metalúrgica, a química, os silos), como a fábrica de verdade tem
  a dela; o lote SUBESTACAO de hoje (41% dos distritos) fica como a subestação do distrito, onde a linha chega.
- **O desenho:** a primeira peça do preenchimento (DES:1120), num retângulo livre de canto sorteado: a **cabine** de concreto com a veneziana de
  grade e o transformador atrás da grade (45%), o **pátio ao tempo** de 12 × 10 de alambrado com 1 ou 2 transformadores e o pórtico de 6 (40%) ou
  o transformador no **H de dois postes** (o lote pequeno, 15%); o estado do lote.
- **A chegada:** a linha do distrito vai à torre do lote SUBESTACAO (o `Lote` passa a dizer as pontas dos braços, sem mudar bloco nenhum) ou, sem
  ele, ao pórtico do pátio maior. Todos têm, porque o dono pediu; a forma, o canto e o estado variam, e o `PlantaDaIndustriaTest` mede as três
  formas e os cantos ([[../../../aprendizados/o-detalhe-de-todos-vira-padrao]]).

---

## 5. Os riscos e as lições

- **(1) A Lona:** um commit de reserva do integrador no main, antes das frentes: os enums com os nomes da tabela 6.2 (MAT, o `PostesDeLuz.Estado`,
  a `Mobilia`), as classes vazias dos blocos, as tabelas dos canais (6.3) e os ganchos de uma linha (o `Estrada.place`, o `DevilsDenRuinas`, o
  cliente). Dono único por arquivo quente: a MAT e o `Estrada.place` com os dois ganchos já postos; a `Mobilia` é da frente do lixo nesta onda
  (a carga espalhada do EV usa os tipos do Carros); o `TipoDeCarro` é do EV.
- **(2) Os testes de tempo:** as medidas novas de custo (o aterro, as linhas, o fio) imprimem e só reprovam acima de 10 vezes o medido; os
  `oCusto` da queda e o `AvioesBaseTest` rodam sozinhos.
- **(3) As fotos:** cada roteiro num mundo novo (`teste_lixo_v1`, `teste_aterro_v1`, `teste_rede_v1`, `teste_energia_v1`); conferir "criando o
  mundo" no log ([[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).
- **O double:** os sítios novos guardam o `Trecho` da junção num record, nunca a semente num `double[]`
  ([[../../../aprendizados/a-semente-no-double-perde-os-bits]]); o `IndustriasDoMundo.java`:153 ainda tem o `(long) a[4]` (não é desta frente).
- **Os nomes que já existem:** "aterro" (198 vezes, o aterro da estrada) → `AterrosSanitarios`, `aterro_sanitario`; "isolador" e
  "transformador" (D15:34, os blocos futuros da indústria) → da energia; "caçamba" (`Pinturas.CACAMBA` e o `cacamba_moto` do EV) →
  `cacamba_de_lixo`; "torre" (o `Predio.Tipo.TORRE`) → `ponta_da_torre`, `TorresDaLinha`.
- **A luz e o desenho:** os modelos de mais de 16 px (a caçamba, a lixeira) pedem o bloco de cima livre e a lição da face paralela
  ([[../../../aprendizados/a-face-paralela-pega-a-luz-do-vizinho]]); o jornal e o símbolo de alta tensão (o raio no triângulo) na prévia ampliada.
- **A lore:** a rede é a do mundo de antes, morta; a energia como moeda (`docs/lore/01-resumo-do-dono.md`, linha 17) e o furto de cabo combinam.
  **Um desenho por objeto real** (EV seção 6): o lixo do acampamento e a lixeira da praça com a arte do lixo da rua, no pente fino.

---

## 6. As partes

### 6.1 Os arquivos

| parte | arquivos (novos em negrito) |
|---|---|
| A. o lixo da rua | Ruínas: **`cidade/PontosDeColeta`**, **`estrada/ColetaNoChunk`**, **`BlocosDaColeta`**, **`lab/gera_coleta.py`** (modelos e texturas); `Estrada.place` (o gancho). Decoração: LNR (o sorteio, a sarjeta, os focos, a cota), MBR (o `lixo`), MOB (no fim), `lab/gera_decoracao.py`, `lab/gera_texturas_decoracao.py` (o pneu redondo, os miúdos); os testes `LixoNasRuasTest`, **`PontosDeColetaTest`**, `PreviaDosInterioresTest`. Dev: `IrNaDecoracao`, **`IrNaColeta`**, o roteiro **`lixo-v1.txt`** |
| B. o aterro sanitário | Ruínas: **o pacote `residuos`** (`AterrosSanitarios`, `AterrosSanitariosDoMundo`, `PlantaDoAterroSanitario`, `ObrasDoAterroSanitario`, `DesenhosDoAterroSanitario`), **`BlocosDoAterroSanitario`**, MAT (no fim), **`lab/gera_aterro_sanitario.py`**; `Estrada.place`, `DevilsDenRuinas` (a reserva). Decoração: MBR (o foco da frente de trabalho). Carros (do EV): `NoAterroSanitario`. Dev: **`IrNoAterroSanitario`**, **`aterro-sanitario.txt`**; os testes **`AterrosSanitariosTest`**, **`PlantaDoAterroSanitarioTest`**, **`PreviaDoAterroSanitarioTest`** |
| C. os postes da rodovia com fio | Ruínas: PDL (os regimes, o lado, os estados novos), **`estrada/RedeDaRodovia`**, **`estrada/FichaDosFios`**, EST (o `postes`: a madeira, o BE), `estrada/JuntasDoPoste` (a cruzeta), **`bloco/PosteDeMadeira`**, **`bloco/Cruzeta`**, **`bloco/IsoladorDoPoste`**, **`bloco/FiosBlockEntity`**, **`BlocosDaEnergia`**, **`client/FiosRenderer`**, `DevilsDenRuinasClient`, **`lab/gera_energia.py`**. Carros: `NoPoste` (a madeira). Testes: `PostesDeLuzTest`, `ConferenciaDasJuntas`, **`RedeDaRodoviaTest`**, `NoPosteTest`, o `RodoviasDeAntesTest` (a digital nova). Dev: `VitrineDosPostes` (as peças 25 em diante), `ComandosRuas`, **`rede-rodovia.txt`** |
| D. as subestações e a alta tensão | Ruínas: **o pacote `energia`** (`SubestacoesDasCidades`, `SubestacoesDoMundo`, `LinhasDeTransmissao`, `LinhasDoMundo`, `TorresDaLinha`, `ObrasDaEnergia`, `DesenhosDaEnergia`), MAT (no fim), DES (as variações da subestação), `Estrada.place`, `DevilsDenRuinas`; o `FiosRenderer` de C. Dev: **`IrNaEnergia`**, **`energia.txt`**; os testes **`SubestacoesTest`**, **`LinhasTest`**, **`PreviaDaEnergiaTest`** |
| E. a subestação de cada planta | DES (o `preencher` e o `Lote` com as pontas dos braços), `PlantaDaIndustriaTest`, `PreviaDaIndustriaTest`; `decoracao/InterioresDaIndustria` (a cabine como sala de controle, opcional) |

A ordem: A, B, C e E correm juntos depois da reserva; D depois de C (o renderizador), de B (lê os aterros) e de E (a chegada no distrito). Duas
frentes bastam: LIXO (A e B) e ENERGIA (C, D e E), que só dividem a MAT, o `Estrada.place` e o `DevilsDenRuinas`, já reservados.

### 6.2 Os nomes reservados

| frente | o quê | os nomes |
|---|---|---|
| LIXO | blocos das Ruínas | `lixeira_suspensa`, `lixeira_de_grade`, `lixeira_com_tampa`, `lixeira_de_muro`, `cacamba_de_lixo`, `cacamba_de_lixo_metalica`, `lixo_compactado`, `manta_de_pead`, `lodo_seco`, `fardo_de_reciclavel`, `tampa_de_dreno` |
| LIXO | MAT (no fim) | LIXO_COMPACTADO, MANTA, LODO_SECO, FARDO, TAMPA_DE_DRENO |
| LIXO | MOB (no fim) | SACOLA_RASGADA, JORNAL_NO_CHAO, GARRAFA_PET, GARRAFAS_DE_VIDRO, LATAS_AMASSADAS e SACOLA_NA_LAJE, JORNAL_NA_LAJE, GARRAFA_PET_NA_LAJE, GARRAFAS_NA_LAJE, LATAS_NA_LAJE; o PNEU_SOLTO muda de desenho, não de nome |
| LIXO | comandos | `/dd coleta lixeira\|cacamba INDICE`, `/dd decoracao foco INDICE`, `/dd aterro_sanitario ir CENA INDICE VISTA DIST ALT` e `contar` |
| ENERGIA | blocos das Ruínas | `poste_de_madeira`, `cruzeta`, `isolador_do_poste`, `transformador_de_poste`, `braco_da_luminaria`, `viga_diagonal`, `ponta_da_torre`, `placa_da_torre`; o BE `fios` |
| ENERGIA | MAT e PDL (no fim) | VIGA_DIAGONAL, PONTA_DA_TORRE; o `PostesDeLuz.Estado` TORTO, INCLINADO, SEM_CRUZETA |
| ENERGIA | comandos | `/dd energia ir subestacao\|torre\|vao\|poste\|linha INDICE VISTA DIST ALT`, `/dd energia contar RAIO NOME` |
| EV (o outro estudo) | Carros | CAMINHAO_DE_LIXO, `NaColeta`, `Carga`, `NoAterroSanitario` (o pedido de nome) |

### 6.3 Os canais

| conta | o sal | os canais |
|---|---|---|
| `PontosDeColeta` | SAL_COLETA (novo) | 1900–1919 |
| `AterrosSanitarios` (o sítio) | SAL_ATERRO_SANITARIO (novo) | 1920–1934 |
| `PlantaDoAterroSanitario` (o desenho e os ruídos R_) | o mesmo | 1935–1959 |
| `SubestacoesDasCidades` | SAL_SUBESTACAO (novo) | 1960–1979 |
| `LinhasDeTransmissao` | SAL_LINHA (novo) | 1980–1999 |
| `RedeDaRodovia` | o `Povoados.dado` com a semente do trecho (o 31 a 33 do poste e o 11 a 18 do desgaste ficam) | 2000–2019 |
| LNR (a decoração) | o SAL de hoje, o dado próprio da posição | 0–3 de hoje; 4–19 novos |

Ocupados hoje: até 1819 (a indústria declara 1800–1849; a decoração tem 1850–1899 reservados no `LEIA.md` da expansão e não usa). Cada tabela
nova com o teste "os canais não se repetem e nenhum é de outra tabela", como o `PistasTest`.

### 6.4 O tamanho e o corte

| parte | o tamanho (estimativa do agente) | o corte possível |
|---|---|---|
| A. o lixo da rua | médio-grande: 2–3 M tokens, 6–9 h | sem a lixeira de muro e a caçamba metálica; sem o "meio da rua"; os `_NA_LAJE` novos viram o LIXO_NA_LAJE de hoje |
| B. o aterro sanitário | grande: 4–5 M, 10–14 h | só nas metrópoles; 2 níveis; sem o galpão de triagem e o sulco de erosão |
| C. os postes com fio | grande: 3–4 M, 9–12 h | sem o poste inclinado (fica o PosteTorto do metal), sem o transformador, o estai e a travessia |
| D. a alta tensão | muito grande: 5–7 M, 14–20 h | só as metrópoles e a rede principal; a torre inteira e sem braço (sem a partida e a estaiada); sem os alimentadores; a linha de 2 pernas sem desvio |
| E. a subestação da planta | pequeno: 0,8–1,2 M, 2–4 h | duas formas em vez de três |
| **total** | **15–20 M, 41–59 h**; com o corte, ~9–12 M e ~25–35 h | |

---

## 7. Perguntas ao dono

1. **As subestações:** 85% das metrópoles e 30% das vilas (as outras pela rede de madeira da rodovia)? Ou "em cada cidade" vale também para as
   vilas (~70%, e a rede de alta tensão quase dobra)?
2. **O aterro:** o dado real (1 para cada 7 a 8,5 municípios) dá ~2 por 100 km² no mapa, 4,6 vezes os distritos industriais. Fica, ou só nas
   metrópoles (1 para cada ~24 cidades)?
3. **Os postes da rodovia** passam a ser de um lado só, com pedaços sem poste no meio das rodovias longas (hoje há poste de ponta a ponta,
   alternando o lado). Pode?
4. **A caçamba derretida** (o plástico com o queimado estático, nada aceso): entra?

## Fontes

- MDR/SNS, SNIS-RS 2020, *Diagnóstico Temático Manejo de Resíduos Sólidos Urbanos — Visão Geral*, dez/2021, p. 17, 42-44:
  [PDF](https://static.poder360.com.br/2023/06/diagnostico-geral-residuos-solidos.pdf)
- Poder360, 02/08/2024, SNIS 2023 (dados de 2022): [reportagem](https://www.poder360.com.br/poder-infra/prazo-para-fim-de-lixoes-acaba-mas-1-593-cidades-ainda-usam-modelo/)
- ABREMA, Panorama 2024 (pela imprensa): [Brasil 61](https://brasil61.com/n/regionalizacao-de-aterros-sanitarios-pode-reduzir-em-30-a-quantidade-de-lixoes-no-brasil-estima-abrema-bras2513803)
- SNIS 2018 (687 aterros sanitários): [Caminhos de Geografia, UFU](https://seer.ufu.br/index.php/caminhosdegeografia/article/download/58390/33661/285452)
- NBR 13896, item 4.1.1 h (mais de 500 m dos núcleos populacionais, recomendação), por fonte secundária:
  [Câmara dos Deputados, 2015](https://www2.camara.leg.br/atividade-legislativa/comissoes/comissoes-permanentes/cmads/apresentacoes-em-eventos/eventos-2015/mesa-redonda-impactos-relacionado-a-implantacao-do-aterro-sanitario-de-marituba-regiao-de-belem-pa/luiz-otavio-pereira-consultor-em-engenharia-sanitaria-ambiental/view)

Vizinhos: [[../../01-capitulo-1-ambientacao]] · [[../../../arquitetura/08-cidades-e-estradas]] · [[../../../arquitetura/14-a-decoracao]] ·
[[../../../arquitetura/15-a-industria]]   Origem: [[nada-com-cara-de-padrao]] · [[agua-nao-gerada]] · [[sem-fogo-nem-lava]] ·
[[arte-texturas-e-modelos]] · [[props-junto-dos-veiculos]]
