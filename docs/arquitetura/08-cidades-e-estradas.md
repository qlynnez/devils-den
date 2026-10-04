---
title: As cidades e as estradas — o mod Ruínas (os povoados e as rodovias)
atualizado: 04/10/2026
cobre: mods/ruinas (DevilsDenRuinas, BlocosRuinas, TagsRuinas, os pacotes povoado (Povoados, SalDosPovoados), estrada (Rodovias, Greide, Desgaste, Piso, Estrada) e bloco (AsfaltoComFaixa, Poste, Luminaria)), a parte das rodovias em lab/gera_texturas.py e os comandos povoados, ir_estrada e ir_povoado do devilsden_dev
---

# As cidades e as estradas (mod Ruínas)

## O que é

O mod `devilsden_ruinas` é o M3 do capítulo 1, as cidades e as estradas, pedido pelo dono em
04/10/2026 ([[../design/01-capitulo-1-ambientacao]], "O M3 em detalhe"). Hoje (M3a) ele tem:
- **o mapa dos povoados:** onde ficam as ruínas, as vilas e as metrópoles. Os prédios vêm no M3b e
  no M3c; por enquanto, só o lugar de cada um;
- **as rodovias** entre as vilas e as metrópoles, construídas no mundo. O asfalto muda com o bioma,
  a estrada tem estrago, aterro, corte, ponte com pilares e postes quebrados.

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

## O que conferir antes de mexer

- **A distribuição:** as constantes de Povoados, o PovoadosTest e o mapa do `/dd povoados`.
- **A largura, as pontes e os postes:** as constantes de Estrada.
- **A subida máxima e a suavidade:** as constantes de Greide (o GreideTest confere).
- **O estrago:** as constantes de Desgaste.
- **O material de cada bioma:** Piso e as tags piso_*. Um bioma novo com estrada entra na tag
  tem_estradas e numa piso_*; nenhum código muda.

Vizinhos: [[00-mapa]] · [[06-o-chao-do-mundo]] · [[07-a-atmosfera]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]]
