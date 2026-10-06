---
title: As cidades e as estradas — o mod Ruínas (os povoados, as rodovias, as vilas e as ruínas)
atualizado: 04/10/2026
cobre: mods/ruinas (DevilsDenRuinas, BlocosRuinas, TagsRuinas, os pacotes povoado (Povoados, SalDosPovoados), estrada (Rodovias, Greide, Desgaste, Piso, Estrada), cidade (PlantaDaVila, PlantaDaRuina, Planta, Predio, Explosao, Arquiteto, Volume, Peca, Construcao) e bloco (AsfaltoComFaixa, Poste, Luminaria, Viga, Vergalhao), e o client DevilsDenRuinasClient), as partes das rodovias e das vilas em lab/gera_texturas.py e os comandos povoados, planta, ir_estrada, ir_povoado e ir_predio do devilsden_dev
---

# As cidades e as estradas (mod Ruínas)

## O que é

O mod `devilsden_ruinas` é o M3 do capítulo 1, as cidades e as estradas, pedido pelo dono em
04/10/2026 ([[../design/01-capitulo-1-ambientacao]], "O M3 em detalhe"). Hoje ele tem:
- **o mapa dos povoados (M3a):** onde ficam as ruínas, as vilas e as metrópoles;
- **as rodovias (M3a)** entre as vilas e as metrópoles, construídas no mundo. O asfalto muda com o
  bioma, a estrada tem estrago, aterro, corte, ponte com pilares e postes quebrados;
- **as vilas e as ruínas (M3b):** ruas em grade com calçada, a praça, os prédios (casas, sobrados,
  esqueletos de concreto, muros), as explosões e o entulho; e as ruínas soltas no ermo;
- **os prédios completos e variados (M3c1):** cada prédio desenhado inteiro (Arquiteto), com telhado,
  escada interna, vidro nas janelas, entulho dentro e as vigas de aço onde o concreto caiu.
  Os estabelecimentos (M3c2) e as metrópoles (M3c3) ainda não existem.

Depende do núcleo e da Terra (os biomas, os blocos de chão e o sal dos vulcões, onde nada é
construído). Fala com a Terra **pelas tags de bioma**, como a Atmosfera.

## Como funciona

### Onde ficam os povoados (Povoados, SalDosPovoados)
Três grades sobrepostas, como a dos vulcões. Cada quadrado de cada grade tem no máximo um povoado,
num ponto sorteado pela semente, longe da borda o bastante para o raio caber. Por isso eles não se
amontoam, e nenhum pedaço do mapa fica longe demais de algo.

| tipo | quadrado da grade | chance por quadrado | raio |
|---|---|---|---|
| metrópole | 6.144 blocos | 50% | 380 a 520 |
| vila | 2.048 blocos | 75% | 90 a 150 |
| ruína | 640 blocos | 45% | 14 a 34 |

- **A metrópole** ocupa o quadrado de vila onde cai. Os quadrados de vila perto demais dela
  ficam vazios.
- **A ruína** nunca cai dentro de uma vila ou metrópole: precisa de 60 blocos de folga.
- **Nada nasce nas regiões vulcânicas** (Vulcoes.naRegiao).
- **O sal** é o mesmo número dos vulcões (SalDosVulcoes), misturado com um número nosso. Os
  povoados não seguem os vulcões ([[../aprendizados/semente-no-terreno-vem-de-um-ruido]]).
- ⚑ **Os números são proposta do agente**, para o dono ajustar pelo mapa e pelas fotos.

### As rodovias (Povoados.trecho, Rodovias)
- **Quem liga com quem:** cada vila e cada metrópole liga às duas mais perto, até 4.000 blocos.
- **O desenho:** a rodovia vai de centro a centro, numa curva suave (um arco de até 6% do
  comprimento e um "S" de até 3%). Os pontos da curva ficam a cada 4 blocos.
- **Rodovia que cruzaria uma região vulcânica não existe.**
- **Um objeto por mundo (Rodovias):** guarda as rodovias perto de cada quadrado de 256 blocos, o
  greide e o desgaste. A geração roda em várias threads, e todas usam o mesmo.

### A altura do asfalto (Greide)
O perfil de cada rodovia é calculado inteiro, na primeira vez que um chunk pergunta:
1. o chão é medido no meio da pista a cada 16 blocos, no máximo. É o terreno "cru" do gerador
   (getBaseHeight), sem as crateras e as ravinas, que vêm depois e a estrada atravessa por cima;
2. cada medida vira a mediana das 5 em volta: some o vale estreito, de até 32 blocos (vira
   ponte), e o morrote estreito (vira corte);
3. o perfil é a média das medianas em ±32 blocos, com mais peso no meio;
4. perto de cada ponta, soma-se a diferença até a altura do povoado, sumindo em 40 blocos. Todas
   as estradas chegam no povoado na mesma altura;
5. a subida nunca passa de 1 bloco a cada 3 andados. Onde o terreno é mais íngreme, a estrada corta
   o morro ou passa de ponte.

O chão cru sai da semente e da posição. Por isso o greide de um ponto é o mesmo, seja qual for o
chunk gerado primeiro.

### A construção, chunk a chunk (Estrada)
A feature roda uma vez em cada chunk, no último passo da geração (TOP_LAYER_MODIFICATION), depois
das árvores, das crateras e dos lagos. Ela só mexe nas colunas do próprio chunk; o braço do poste
pode passar 2 blocos para o vizinho. Em cada coluna, olha a rodovia mais perto e a altura do
asfalto ali:

| faixa | distância do meio da pista | o que é |
|---|---|---|
| pista | até 3,5 (7 blocos) | o asfalto do bioma, a faixa amarela tracejada no meio e a laje quando o greide está no meio bloco |
| acostamento | de 3,5 a 4,5 | o chão do bioma (não há calçada); na ponte, concreto com mureta quebrada |
| talude | de 4,5 a 12,5 | a rampa de 45°, descendo do aterro ou subindo para o morro |

- **Por baixo do asfalto:**
  - com até 4 blocos de vão até o chão, ATERRO;
  - com mais, PONTE: o tabuleiro de concreto e um par de pilares a cada 16 blocos, a 2,5 do meio,
    descendo até o chão.
- **Por cima:** sai tudo o que estiver acima do asfalto (o morro, as árvores, os arbustos), menos o
  que a própria estrada pôs. Se a estrada corta um tronco, o resto da árvore cai junto (até 64
  troncos encostados): o galho de fora do corte não fica voando.
- **Trecho destruído:** a pista some e sobra o aterro com entulho. Na ponte, sobra o vão e os
  pilares, mais baixos.
- **Os postes:** um a cada 36 blocos, alternando o lado, no acostamento, longe dos povoados. 35%
  inteiros (6 blocos, braço de 2 e a luminária apagada), 25% um toco de 1 a 3, 20% caídos ao longo
  da estrada (só em chão firme) e 20% sumidos.

### O asfalto de cada bioma (Piso, tags piso_*)
| bioma | asfalto | acostamento e talude | aterro | coberto por |
|---|---|---|---|---|
| Deserto Queimado | arenoso (levemente amarelado) e, em manchas, rachado | areia queimada | areia queimada | areia queimada, com montes |
| Ermo de Pedra | empoeirado (cinza apagado) e, em manchas, rachado | cascalho | rocha destruída | cascalho, com pedregulho |
| Leito Seco | rachado e comum | lama seca | lama seca | lama seca |
| Floresta Morta | rachado e comum | terra grossa | terra | terra grossa, com arbustos mortos |

### O estrago (Desgaste)
| estrago | como | quanto |
|---|---|---|
| trecho destruído | em cada 80 blocos, um pedaço sem asfalto | 30% de chance, de 5 a 23 blocos |
| trecho coberto | em cada 56 blocos, o bioma cobre parte da pista | 25% de chance, até 3/4 da pista no meio do pedaço |
| buraco | manchas de 1 a 3 blocos | cerca de 3% da pista |
| borda esfarelada | a última fileira de cada lado vira chão | cerca de 20% dela |
| faixa apagada | a faixa é tracejada (6 pintados, 6 não) | 30% dos traços sumiram |

- Perto dos povoados (80 blocos), a estrada fica inteira.
- Tudo sai da semente e da posição: o mesmo mundo dá sempre o mesmo estrago.
- ⚑ **As chances são proposta do agente.**

### Os blocos (BlocosRuinas, texturas em lab/gera_texturas.py)
Todos são duros como pedra e pedem picareta:
- **asfalto**: o comum, o rachado, o arenoso e o empoeirado;
- **asfalto com faixa**: gira para seguir a estrada (eixo X ou Z);
- **as quatro lajes de asfalto**: cada laje dupla vira duas ao quebrar;
- **concreto e concreto rachado**: as pontes;
- **poste**: um cano de 4 pixels, em pé ou deitado;
- **luminária apagada**: sem energia no ermo.

### As vilas (PlantaDaVila, M3b)
A planta de cada vila é feita uma vez e guardada (Rodovias.planta):
- **As ruas** formam uma grade dentro do círculo da vila, alinhada ao mundo: a cruz principal pelo
  centro e ruas paralelas a cada 32 a 40 blocos (sorteado), algumas mais curtas. Cada trecho entre
  duas esquinas é uma rua de 5 blocos de asfalto e 2 de calçada de cada lado, meio bloco acima da
  pista (o meio-fio), com postes a cada 20 blocos. A rua usa a mesma construção da rodovia (Estrada),
  com outro corte.
- **A altura das esquinas** sai do chão de cada uma e é combinada com as vizinhas para nenhuma rua
  subir mais que 1 bloco a cada 3. O centro fica na altura da vila, a mesma das rodovias que chegam
  nele. A rua vai em linha reta entre as duas esquinas.
- **A praça** é um quadrado de 19 blocos de calçada no centro, onde as rodovias chegam.
- **Os lotes** se enfileiram dos dois lados de cada rua, com 8 a 13 blocos de frente e 8 a 12 de
  fundo, a partir do 6º bloco do meio da rua (sobra 1 de quintal). As esquinas ficam com as ruas
  norte-sul. Nenhum lote sai do círculo, encosta na praça, na faixa de uma rua ou numa rodovia.
- **Os prédios:** mais perto do centro, mais lotes ocupados e mais sobrados; na borda, casas, muros
  e lotes vazios.

| tipo | andares | como é |
|---|---|---|
| casa | 1 ou 2 | paredes do estilo, janelas de 1 bloco a cada 3, a porta na fachada |
| sobrado | 2 a 4 | pilares de concreto a cada 4 blocos, janelas largas e mais altas |
| esqueleto | 2 a 5 | só a estrutura de concreto: pilares e lajes |
| muro | — | o muro baixo, com falhas, e entulho dentro |

- **O estilo** sai do bioma no centro da vila (Piso.estilos), sorteado prédio a prédio. ⚑ Proposta
  do agente:

| bioma | reboco | tijolo queimado | concreto | madeira morta |
|---|---|---|---|---|
| Deserto Queimado | 50 | 15 | 30 | 5 |
| Ermo de Pedra | 25 | 25 | 45 | 5 |
| Leito Seco | 35 | 35 | 20 | 10 |
| Floresta Morta | 20 | 30 | 15 | 35 |

- **O quanto sobrou** (o estado, de 0 a 1): cada vila sorteia um estado entre 0,35 e 0,8, e cada
  prédio varia ±0,3 em volta dele; 12% sobram quase inteiros, com telhado.
- **As explosões:** 2 + raio/40 esferas de raio 7 a 16, soltas pela vila.

### As ruínas soltas (PlantaDaRuina, M3b)
Em cada ruína do mapa, de 1 a 3 prédios bem destruídos (estado de 0,1 a 0,5): casa, esqueleto ou
muro, de 7 a 12 blocos de lado, na altura do chão do seu centro, sem se encostar e longe das
rodovias. Mais 1 ou 2 explosões que espalham entulho em volta: "pedaços destruídos que o jogador
nem reconhece" (o dono).

### O prédio desenhado inteiro (Arquiteto, Volume, Peca; M3c1)
O pedido do dono (06/10/2026): prédios que pareçam completos, com escada interna, restos de vidro e de
blocos dentro, e variações de verdade, sem "Ctrl+C / Ctrl+V". Cada prédio é desenhado inteiro, peça
por peça (um Volume de Peca), uma vez só, e guardado (Rodovias.volume). O desenho sai com a frente
para o norte e gira para a rua do lote; tudo sai da semente do prédio.

| tipo | o que sorteia |
|---|---|
| casa | o quintal (1 a 3 blocos na frente); telhado de duas águas com telha (60%, a cumeeira em X ou em Z) ou laje com mureta; janelas simples, duplas ou altas; porta de 1 ou 2; rodapé de pedra; varanda com postes; chaminé; ar-condicionado na parede; uma parede por dentro; muro, grade com portão ou nada; com 2 andares, a escada |
| sobrado | pilares a cada 3 ou 4; faixa de concreto nas lajes; janelas em faixa, em pares ou simples; sacadas com grade; loja no térreo (vitrine); ar-condicionado na fachada; escada em zigue-zague até a laje, com a casinha da escada; caixa d'água, ar-condicionado e antena em cima; a parede entre os apartamentos |
| esqueleto | pilares em grade (também por dentro), lajes com buracos, paredes de tijolo começadas, vergalhões para fora, escada; sempre de concreto |
| muro | o contorno baixo com falhas, o piso, entulho e, às vezes, a chaminé de pé |
| praça | calçada com placas quebradas, o monumento, bancos, canteiros com árvore morta e postes |

**O estrago**, depois do desenho:
1. só o prédio com estado abaixo de 0,6 perde o alto, com a borda irregular. Ali o concreto cai: na
   laje com viga, fica a viga de aço; no pilar, a coluna de aço;
2. as explosões da planta arrancam pedaços (no miolo, até o aço);
3. buracos nas paredes e nas lajes, paredes gastas, vergalhões para fora no alto dos pilares
   cortados;
4. **desabar:** o que ficou sem ligação com o chão cai, e um terço vira entulho no andar de baixo
   ([[../aprendizados/o-que-ficou-solto-desaba]]);
5. entulho espalhado pelos pisos, mais no prédio mais destruído (nunca na escada).

**O vidro** de cada janela é sorteado: inteiro e sujo (mais no prédio inteiro), quebrado ou vazio.

### A construção dos prédios (Construcao)
Roda no mesmo chunk, logo depois das estradas, coluna por coluna do lote:
- a **fundação** enche do chão até o piso (no prédio, com a base do estilo; no quintal, com o aterro
  do bioma). Na encosta fica à mostra, como um muro de arrimo;
- acima do piso, sai o morro e a árvore (com o "derrubar" das estradas);
- o desenho, peça por peça, com o bloco do estilo (o esqueleto é sempre de concreto); o chão do
  quintal é o do bioma;
- **fora dos lotes**, em volta de cada explosão (até 1,7 raio), entulho espalhado no chão firme.

### Os blocos das vilas (M3b e M3c1)
- **M3b:** reboco e reboco rachado (as lascas mostram o tijolo), tijolo queimado, entulho (e a laje,
  para os montes), vidro quebrado (painel translúcido com furos; só sai com toque de seda) e calçada
  (e a laje, que faz o meio-fio).
- **M3c1:** a viga de metal (perfil I, em pé ou deitada), o vergalhão, a chapa enferrujada, a grade
  enferrujada, o vidro sujo (o que sobrou inteiro), a telha (com a escada e a laje dela), as escadas
  de concreto e de tábuas mortas e o ar-condicionado.
- Texturas em lab/gera_texturas.py.

## Medido

### Na conta (PovoadosTest e GreideTest, 04/10/2026, sal de teste)
| o quê | medida |
|---|---|
| povoados em 64×64 km | 665 vilas e 58 metrópoles |
| a vila mais perto de cada vila | 1.660 blocos em média; a mais perto de todas, 635 |
| povoados com estrada | 723 de 723 |
| ruínas em 40×40 quadrados de 640 blocos | 723 (45%) |
| distância de qualquer ponto até a borda do povoado mais perto | 364 blocos em média; o maior vazio, 1.385 |
| greide num vale de 16 blocos de largura e 20 de fundura | a estrada não desce (fica acima de 68,5 num chão de 70) |
| greide num penhasco de 40 blocos | sobe no máximo 1/3 de bloco por bloco, e chega nos povoados na altura deles |

### No jogo (rodada m3a-estradas, mundo teste_m3c, semente 20261003, 04/10/2026)
| o quê | medida |
|---|---|
| mapa de 32×32 km (`/dd povoados 16000 32`) | 12 metrópoles, 164 vilas, 1.002 ruínas e 381,7 km de rodovia |
| por 100 km² | 1,2 metrópole, 16 vilas e 98 ruínas |
| de qualquer ponto até a estrada ou o povoado mais perto | 382 blocos em média; 833 em 95% dos pontos; o maior vazio, 1.466 |
| o custo de uma medida do chão cru (getBaseHeight) | ~2,1 ms; uma rodovia de 2 km pede ~145 medidas (0,3 s de geração, uma vez só) |
| blocos da estrada num quadrado de 256 blocos em volta dela, no deserto | 715 de asfalto rachado, 555 de arenoso, 239 de empoeirado, 220 de comum, 687 lajes, 235 de concreto, 59 com faixa, 35 de poste e 3 luminárias |

As fotos estão em `docs/design/fotos/m3a/` (a prancha: `prancha-m3a.png`; o mapa:
`mapa-povoados.png`).

### As vilas e as ruínas (M3b, 04/10/2026)
| o quê | medida |
|---|---|
| uma vila de raio 130 (PlantaDaVilaTest, conta pura) | 84 trechos de rua, 50 casas, 22 sobrados, 14 esqueletos, 16 muros e a praça |
| 200 ruínas (PlantaDaRuinaTest) | 372 prédios, 1,9 por ruína |
| a vila em (-615, -887), raio 106, no Leito Seco (rodada m3b-vilas, mundo teste_m3e) | 55 trechos de rua; 33 casas, 4 sobrados, 7 esqueletos, 6 muros e a praça; 18 de tijolo, 15 de reboco, 10 de concreto e 7 de madeira; 4 explosões |
| blocos num quadrado de 320 blocos em volta dela | 5.942 de calçada e 2.169 lajes de calçada; 984 de tijolo queimado; 859 de reboco (357 rachado); 819 de entulho e 361 lajes; 185 vidros quebrados; 91 de poste e 9 luminárias |

As fotos estão em `docs/design/fotos/m3b/` (a prancha: `prancha-m3b.png`; a planta da vila:
`planta-da-vila.png`). Na 1ª rodada, quase nenhum prédio tinha telhado; na 2ª, 12% sobram quase
inteiros.

### Os prédios completos (M3c1, 06/10/2026)
| o quê | medida |
|---|---|
| 400 prédios sorteados, de todos os tipos, com e sem explosão (ArquitetoTest) | nenhuma peça solta |
| 200 casas do mesmo tamanho | 200 desenhos diferentes; 125 com telhado de duas águas |
| 100 casas inteiras (estado 0,97) | todas com vidro nas janelas e telhado |
| 50 sobrados destruídos (estado 0,2) | todos com vigas de aço à mostra |
| sobrados e casas de 2 andares | a escada chega em todos os andares (e na laje do sobrado) |

Fotos da mesma vila do M3b, com o gerador novo: `docs/design/fotos/m3c1/prancha-m3c1.png` (rodada
m3c1-predios, mundo teste_m3g). Na 1ª rodada, um esqueleto saiu de madeira (o estilo da vila); agora
a estrutura é sempre de concreto.

### O que as rodadas ensinaram
Foram três rodadas no jogo (mundos teste_m3, teste_m3b e teste_m3c). A 1a achou:
- **o asfalto do deserto e o do ermo, claros demais,** sumiam no chão. Ficaram mais escuros que a
  areia e a pedra, com o amarelado e a poeira só no tom;
- **a estrada virava escada na encosta íngreme:** entrou a subida máxima (1/3);
- **o galho da árvore cortada ficava voando:** entrou o "derrubar"
  ([[../aprendizados/quem-corta-o-terreno-derruba-a-arvore]]);
- **o estrago cobria demais a pista,** e de cima ela parecia estreita. A cobertura passou a ir até
  3/4 da pista, com menos buracos e menos borda esfarelada;
- **a faixa saía dobrada na estrada em diagonal:** agora é uma coluna só por estação;
- **o mapa grande só achava as estradas do meio:** a busca passou a crescer com a área.
A 2a mediu o custo do chão cru (~2 ms por medida), e a medida passou de 8 em 8 blocos para 16 em 16.

## Onde quebra, e como se percebe

- **Nenhuma estrada no mundo:** a tag tem_estradas não achou os biomas. A Terra saiu do pack, ou
  um id de bioma mudou.
- **Degrau ou buraco na divisa de dois chunks:** algo na Estrada passou a depender da ordem em que
  os chunks nascem. Só o greide e a posição podem decidir.
- **Estrada que some no chão:** o asfalto ficou da cor do bioma. As texturas do deserto e do ermo
  já passaram por isso (ver "O que as rodadas ensinaram", acima).
- **"Feature order cycle" ao criar o mundo:** outra feature entrou no mesmo passo, em ordem
  diferente em cada bioma.
- **O /dd ir_estrada ponte não acha as pontes sobre crateras e ravinas:** ele mede o chão cru, que
  não tem crateras nem ravinas.
- **Prédio no meio da rua:** algum lote encostou na faixa de uma rua. O PlantaDaVilaTest confere
  todas as colunas de todos os prédios.
- **Bloco voando num prédio:** o desabar do Arquiteto deixou passar algo. O ArquitetoTest confere 400
  prédios sorteados; se aparecer no jogo, foi peça posta depois dele (o entulho de fora fica só em
  chão firme).
- **Vila com um lado vazio:** é o corredor da rodovia que passa por ela (nenhum lote encosta).
- **Prédio com o piso fora da rua:** o piso sai da altura da rua da frente; se mudar o greide das
  ruas, o piso muda junto.

## O que conferir antes de mexer

- **A distribuição:** as constantes de Povoados, o PovoadosTest e o mapa do `/dd povoados`.
- **A largura, as pontes e os postes:** as constantes de Estrada.
- **A subida máxima e a suavidade:** as constantes de Greide (o GreideTest confere).
- **O estrago:** as constantes de Desgaste.
- **O material de cada bioma:** Piso e as tags piso_*. Um bioma novo com estrada entra na tag
  tem_estradas e numa piso_*; nenhum código muda.
- **O traçado das vilas:** as constantes de PlantaDaVila (MEIA_RUA, RECUO, PRACA) e o sorteio do
  quarteirão; confira pela planta (`/dd planta`) antes de gerar o mundo.
- **O desenho e o estrago dos prédios:** o Arquiteto (cada tipo tem a sua função; o estrago, o
  desabar e o entulho no fim) e os estados em PlantaDaVila e PlantaDaRuina. Confira pelas fotos do
  `/dd ir_predio` (por fora e por dentro).

Vizinhos: [[00-mapa]] · [[06-o-chao-do-mundo]] · [[07-a-atmosfera]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]]
