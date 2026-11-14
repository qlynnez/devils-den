# A rota nova: o plano executável (o plano final)

atualizado: 14/11/2026

14/11/2026 · o revisor final da frota da rota nova. Só leitura no projeto e na memória: nada rodou, nada mudou. A matéria-prima: o
rascunho do planejador (`plano-rascunho.md`, no backup de trabalho, fora do Git), os 18 relatórios desta pasta (8 levantamentos do código e dos docs, 10 pesquisas na web),
as três críticas (a cobertura; a técnica; o custo e o processo) e o código do main de 14/11/2026 (`a6ca9ee6`), conferido onde a crítica
dependia dele. A seção 8 diz o que a crítica mudou e o que foi rejeitado.

**Como ler.**
- O que o dono pediu vai entre aspas ou pelo número do item do pedido (a seção 4 numera todos). Tudo o mais é **PROPOSTA** do planejador,
  dos levantadores ou do revisor.
- **⚑ CONFIRMAR** é pergunta ao dono, sempre com o padrão que vale até ele responder. A seção 7 junta as perguntas (P1 a P32), na ordem em
  que cada uma trava o trabalho.
- **◇** marca a frente de ESTRUTURA NOVA (um planejador que o projeto nunca fez). A régua da decoração 3 nunca mediu frente assim: a
  estimativa dela tem de +25 a 50% de incerteza, conferida nos pontos de controle (seção 2.4).
- As fontes: `[lev-X §n]` é o `levantamento-X.md` desta pasta; `[pesq-X §n]`, a `pesquisa-X.md`; arquivo:linha é o código do main;
  "doc NN:linha" é o `docs/arquitetura/NN-*.md`.
- O custo vem em **M eq** (M equivalentes = 1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, pela transcrição dos agentes) e em
  **pontos** da semanal (~5 M eq = 1 ponto) [memória estimar-custo-antes, 31/10/2026]. A régua são as frentes da decoração parte 3: a 2A
  (19 linhas) ~27 M eq; a 3I (20) ~50; a 3D (21) ~67; a 4C, 1ª parte (17 linhas de veículos) ~93; a 4A (20 linhas e 8 cortes) ~80; a 4R
  (29) ~86; a 4S (30) ~53; a 4D (22 e 10 cortes) ~56; a autoauditoria ~77 + ~5 da revisão. Cada frente traz o **alvo** e o **teto**.

**⚑ As respostas do dono (14/11/2026, ~11:30).**
- O dono escolheu a versão completa e respondeu à 1ª rodada (a seção 7.0): o "5 vezes" na área; uma megalópole por célula de
  100 km²; o centro da cidade grande com a horizontal (a cruz de hoje, sem diagonal); NENHUMA turbina girando; os padrões do fecho;
  as fotos só em prancha no Git; os escritórios lotados só nos prédios comerciais.
- O começo fica para a renovação da cota, em 19/11/2026 às 17:00.
- No mesmo dia ele acrescentou as portas, as escadas, o elevador, os veículos por dentro e as passarelas: é a seção 3.7, com o
  custo e as perguntas P33 a P37.
- Ainda em 14/11/2026, ele trouxe a área rural para a rota (o P31): é a seção 3.8.

---

## 0. Em uma página

**O que entra.** Tudo o que o dono pediu em 14/11/2026, em 5 etapas e 82 frentes, mais a reserva de cada etapa (o integrador). Cada
frente é um subagente do começo ao fim, do jeito que o dono aprovou na decoração ([[decoracao-aprovada-replicar]]).

| etapa | frentes | o que faz | pontos dos agentes | com a folga, o integrador e a reserva | semanas a ~65 por semana |
|---|---|---|---|---|---|
| **O fecho da decoração** | R0; F0 a F8 e a FA (10) | as 3 ressalvas (o tênis e os outros presos do poste, o papel, as caixas, os relógios); 34 dos 35 cortes (o degrau vai para a 8.20c, ⚑ P25) e os que a F0 achar; o ônibus de 3 partes junto das variações do articulado; uma autoauditoria curta | 82 a 127 | 100 a 177 | 1,5 a 2,7 |
| **A base técnica** | B1, B2a, B2b, B3, B4, B5 (6) | nada muda no jogo: a memória dos testes e os guardados por bytes; o índice das plantas nos 3 mods e a sonda; a via por propriedades; as máscaras do mar, das lagoas e dos rios e a reserva dos lagos; os quadros por segundo | 43 a 67 | 52 a 92 | 0,8 a 1,4 |
| **M8 — As megalópoles** | R8; 8.1a a 8.23 (41) | o mapa do mundo novo (a grade, a chave, as vilas fora da franja, o mar fora dos povoados, as ligações); a tinta; as vias novas; a planta e o desempenho, com o portão; as rodovias e os ônibus de estrada; a franja e o aeroporto MEGA; os arranha-céus e os quebrados; o comércio grande; o hospital e a elite; a periferia e a favela; a cultura, o centro antigo e o terminal; a arte e a rua; os interiores; o trânsito e os lugares; a cidade grande com 3 faixas e o degrau; as cidades menores; a autoauditoria | 357 a 537 | 437 a 751 | 6,7 a 11,6 |
| **M9 — As estruturas fora das cidades** | R9; 9.1 a 9.10 (12) | a base dos sítios (os lagos fora, o acesso, a chave) e a derivação da energia; os cemitérios; a usina; a eólica; o parque de diversões; o parque aquático; os por dentro; a autoauditoria | 116 a 178 | 143 a 251 | 2,2 a 3,9 |
| **M10 — As águas secas e os portos** | R10; 10.1 a 10.10 (13) | o relevo (e como ele fica só no mundo novo); os planejadores; o porto e o portêiner; os contêineres; os barcos; os navios; o mercado de peixe e o fundo seco; a hidrelétrica; a autoauditoria | 113 a 175 | 140 a 246 | 2,1 a 3,8 |
| **total** | **82** | | **711 a 1.084** (3,6 a 5,4 mil M eq) | **~870 a 1.520** | **~13 a 23** |
| **os acréscimos de 14/11/2026** (3.7) | VD1, VD2, PD1 a PD4, 8.8b (7) | os veículos por dentro; as portas, as escadas e o elevador dos prédios; as passarelas | 64 a 102 | ~77 a 141 | ~1,2 a 2,2 |
| **total com os acréscimos** | **89** | | **775 a 1.186** | **~950 a 1.660** | **~14,5 a 25,5** |
| **a área rural** (3.8) | AR0 a AR4 (5) | o estudo; o sítio e as plantações; a sede e as construções; os veículos rurais; por dentro | 40 a 90 (provisório) | ~50 a 115 | ~0,8 a 1,8 |
| **total com a área rural** | **94** | | **815 a 1.276** | **~1.000 a 1.775** | **~15,5 a 27,5** |

- **A conta da coluna "com a folga":** os agentes × 1,10 a 1,15 (a folga para as ressalvas do dono depois das pranchas e para os achados
  da F0: na decoração 3 elas custaram de 12 a 19% das ondas) × 1,10 a 1,20 (o integrador), mais a reserva e a lista de cada etapa (R0 1 a
  2 pontos, R8 5 a 10, R9 e R10 3 a 5 cada). O script da conta (`calc/soma2.py`) está no backup de trabalho de 14/11/2026
  (`C:/Users/pedro/.devilsden-build/backup-git/trabalho-2026-11-14/rota/`).
- **Fora da conta:** o risco ◇ (as frentes de estrutura nova somam 1.485 a 2.260 M eq; +25 a 50% delas são de +~75 a +~225 pontos) e as
  frentes opcionais (3.6), cada uma só com o sim do dono. Os M5 a M7 continuam reservados ao plano antigo ([[plano-antigo-em-espera]]).
- **Com os acréscimos (3.7), o fim anda de ~1 a 2 semanas:** de ~05/03 a ~21/05/2027, com a 1ª frente em 19/11/2026. A
  tabela do calendário (2.4) é a de antes dos acréscimos.

**As duas versões (⚑ P27).** A regra estimar-custo-antes manda oferecer a versão mais barata quando o custo é grande.

| | a completa (o padrão) | a mínima (ainda atende cada item pedido) |
|---|---|---|
| o que muda | tudo o que está na seção 3 | sem o pacote da frota (a 8.14c, a 8.14d e a rua de comércio popular da 8.15b); o degrau desenhado na F4 em vez do de verdade (8.20c); as ruas da cidade grande em 1 + 1 (só as avenidas alargam: −12 a −17 pontos [lev-ruas §6.1]); sem a FA e sem a 9.10 (a 8.23 e a 10.10 cobrem); ~10% menos variações e estados em cada frente e os tamanhos no piso das faixas |
| pontos, com tudo | ~870 a 1.520 | ~730 a 1.270 |
| semanas a ~65 | ~13 a 23 | ~11 a 20 |
| o fim, com a 1ª frente em 19/11/2026 | ~25/02 a ~06/05/2027 | ~10/02 a ~08/04/2027 |
| o que se perde | — | os prédios do centro antigo e o terminal rodoviário; o degrau de verdade; a rua 2 + 2 da cidade grande; uma rede de segurança antes do M8 e do M10; parte da variação |

Mesmo a mínima custa de 3 a 5 meses no teto: o peso é o próprio pedido (a megalópole e as estruturas novas), não a régua.

**A ordem** (seção 2): R0 → F0 → o fecho → a base → M8 → M9 → M10, a ordem do pedido. A B4 (as máscaras do mar, das lagoas e dos rios, e a
reserva dos lagos) vem antes do M8, e a 8.1b tira o mar de TODOS os povoados do mundo novo: assim o mapa do mundo novo se fixa uma vez só,
antes da planta da megalópole, e o M8 e o M9 não se refotografam quando as águas chegarem. No máximo 2 frentes ao mesmo tempo, de famílias
de arquivo diferentes; os builds em fila, um por vez.

**O custo e o calendário.** O teto padrão do dono é 75% da semanal, que renova toda quinta-feira às 17:00 de Brasília. O que se mediu com
o teto valendo foi ~65 pontos de obra por semana: na semana de 29/10 a 05/11/2026 a obra foi de 1% a ~69% e parou, e as outras sessões do
dono levaram a semanal a 87% [memória cota-semanal-ate-75]. O plano conta 65; a fatia do vídeo se combina com o dono (⚑ P27).

| etapa | termina entre (a ~65 por semana; 1ª frente em 19/11/2026; ~4 dias de espera pelas respostas antes do M8) |
|---|---|
| o fecho | 30/11 e 08/12/2026 |
| a base | 06/12 e 18/12/2026 |
| M8 | 26/01 e 13/03/2027 |
| M9 | 10/02 e 09/04/2027 |
| M10 | 25/02 e 06/05/2027 |

A ~75 por semana (o teto sem as outras sessões), o fim cai entre 13/02 e 14/04/2027. Cada frente usa a máquina por ~10 a 20 h: na onda 4
foram de 2 a 6 builds inteiros por frente (~1 em 3 morreu) e de 7 a 10 rodadas de fotos [memória estimar-custo-antes, 12 e 13/11/2026];
o build inteiro de 14/11/2026 levou de 65 a 76 min, e o Carros refeito pelo teste de tempo, mais 60 min (LEIA:640-642; o
"~2 h 16 min" de antes somava os dois, corrigido em 14/11/2026). O limite que trava primeiro é a cota; a máquina fica ocupada de ~7 a 11 h
por dia.

**O que começa primeiro.** ⚑ 14/11/2026, ~12:00: o dono anunciou a semana dupla (de 19/11 às 17:00 a 26/11 às 17:00, duas cotas
inteiras, com o reinício gratuito dele). O jeito de rodar a obra nela (o pacote, o trem, a estação de fotos, as travas) e as
decisões dele estão em [[semana-dupla]]; a lista abaixo é a de antes.
1. **A R0, a reserva do fecho** (o integrador, 1 a 2 pontos): o main limpo (o texto da rota nova commitado; a porta da CurseForge combinada
   com a sessão dela), os relatórios e este plano em `docs/design/estudos/rota-nova/` (o scratchpad some num reinício; o PC desligou em
   11/11/2026), e os nomes do fecho (seção 3.1).
2. **A F0, a varredura dos cortes** (2 a 4 pontos, com os leitores no Sonnet): só se o `get_usage`, lido no fim da frota, der 71% ou
   menos; senão, na renovação.
3. **A F1, os presos do poste e os relógios** (alvo 30 M eq, teto 40; ~4 a 7 h): na renovação (19/11/2026, 17:00), ou antes, se o dono
   liberar. O pedido dela está completo na seção 3.1.

**O que precisa do sim do dono** (a seção 7 tem as perguntas com o padrão):
- **Com o sim ao plano:** a versão e a fatia do vídeo (P27), as fotos (P28), o "5 vezes" (P6) e a frequência (P7): elas dimensionam a B1 e
  a B2.
- **Antes do fecho:** P1 a P4, o degrau (P25) e os cortes mais antigos (P26).
- **Antes da 8.1a** (travam o mapa do mundo novo): P5, P8 a P15, a usina (P19), o limite do mar pelas fotos da B4 (P21), os números do
  portão (P29) e a passagem no engarrafamento (P30). A espera pela resposta está no calendário.
- **Antes do M9:** P16 a P18, P20 e a área rural (P31). **Antes do M10:** o bioma e a fundura (P21), P22, P23 e o relevo só no mundo novo
  (P32). **Depois da rota:** P24.
- **A lista curta das divergências** (1.2): o dono diz qual versão vale; nada se corrige antes.

---

## 1. As leituras adotadas

### 1.1 Os pontos ambíguos e os conflitos

Um conflito entre o pedido e uma regra do dono não se resolve sozinho: a tabela cita as duas versões, e vale o padrão até ele responder.

| # | o ponto | o que se tem | a leitura adotada (o padrão) | o porquê | ⚑ |
|---|---|---|---|---|---|
| 1 | **As ruas secundárias da megalópole** | o dono disse primeiro "só 1 faixa" e depois "2 faixas"; ele mesmo escreveu "Adotar 2 como padrão e confirmar" | 2 faixas por sentido: a RUA_2, 2 + 2, ~15 blocos de calçada a calçada [lev-ruas §6.2] | foi o que o dono mandou adotar; o "por sentido" é a leitura da linha 2 | ⚑ P5 |
| 2 | **"N faixas": por sentido ou no total?** | 5 na megalópole, 3 nas avenidas da cidade grande, 2 nas ruas e nas cidades menores, "1 faixa de ida e 1 de volta" nas vilas | por sentido: 5 + 5, 3 + 3, 2 + 2, 1 + 1. PROPOSTA (⚑ P5): dentro da megalópole, uma AVENIDA_3 a cada N linhas, entre as avenidas de 5. O dono disse que as 5 faixas "substituem as 3 faixas ditas antes": a AVENIDA_3 de dentro é ideia do planejador | é a única ordem coerente (5 > 3 > 2 > 1). Na vila ele disse por sentido. No total, a cidade menor "com 2" seria igual à vila, e a avenida de "3" teria menos que as 4 de hoje [lev-ruas §6.1]. A Paulista tem 4 por sentido [pesq-vias §1.1]. **O preço:** a cidade grande se replaneja: a avenida passa de 15 para ~25 blocos, a rua de 9 para ~15 e o quarteirão de 46-57 para ~56-67 [lev-ruas §6.2]. **A saída mais barata:** as ruas da cidade grande ficam 1 + 1 e só as avenidas alargam (−12 a −17 pontos) | ⚑ P5 |
| 3 | **A largura da faixa** | o dono não deu medida | PROPOSTA: 3 blocos na cidade e 4 na rodovia; toda linha da tinta numa coluna inteira (o eixo passa no meio do bloco, Povoados.java:373-399) | as faixas reais medem de 3,0 a 3,6 m [pesq-vias §1.1]; o ônibus de 2,5 cabe | — |
| 4 | **"A cada 100 km²" e "aparece (ou tem chance de aparecer)"** | as grades de hoje: metrópole 6.144 (50%), vila 2.048 (75%), ruína 640 (45%), vulcão 4.096 (Povoados.java:96-101; Vulcoes.java:19-25) | uma 4ª grade, de células de 10.000 × 10.000, com uma megalópole em 100% das células onde couber; o número medido vale | o dono escreveu "aparece". ⚠ Assim a megalópole fica tão comum quanto a cidade grande de hoje: 1,2 a 1,3 por 100 km² [lev-povoados §1.3; doc 08:1876-1877] | ⚑ P7 |
| 5 | **"As áreas quadradas das primeiras fotos"** | nenhuma foto tem a grade desenhada; as fotos mostram os vulcões quase regulares (m1h/biomas_33km.png) e o "método das grades" explicado no M3a (02-roteiro:234-236) [lev-povoados §1.2] | é o método das grades, como o dos vulcões | é o que existe | com o P7 |
| 6 | **"No mínimo 5 vezes" o tamanho da cidade grande** | área ou raio? a cidade típica (raio 450) ou a maior (520)? | na **área**, contra a **maior**: raio sorteado de 1.170 a 1.400 (4,3 a 6,2 km², de 5,1 a 7,3 vezes a área da maior) [lev-povoados §5.1] | "no mínimo" medido contra a maior garante o mínimo. Cabe nas buscas de hoje (o teto é raio ~1.900) e entre os vulcões, sem mexer na Terra. O custo por chunk sobe de 6 a 8 vezes, contra 25 no raio. **No raio** (2.250 a 2.600, 25 vezes a área): +3 frentes (~20 a 31 pontos), as buscas reescritas e um desvio dos vulcões que mexe na proporção de biomas aprovada [lev-povoados §5.7]. A resposta vem com o sim ao plano: ela dimensiona a B1 e a B2 | ⚑ P6 |
| 7 | **A megalópole é um tipo novo?** | — | é uma metrópole de raio ≥ `RAIO_MEGA`. O record `Povoado` e o enum `Tipo` não mudam. Ela nasce de um construtor novo do `Povoados` e só no mundo novo (a chave da rota nova, linha 48) | os 127 `Tipo.METROPOLE` e as 49 leituras da `PlantaDaMetropole` no Carros seguem valendo. Um tipo novo apagaria em silêncio as cenas "só na metrópole" [lev-veiculos §3.10; lev-povoados §4.3]. **Nos docs:** em outubro, o dono chamava as metrópoles de hoje de "megalópoles" (01-capitulo-1-ambientacao.md:345, 354). Daqui em diante, "cidade grande" é a metrópole de hoje e "megalópole" é a nova | — |
| 8 | **As cidades vizinhas da megalópole** | o `calcularNo` de hoje olha só a metrópole mais perto PELO CENTRO e esvazia a célula de vila a menos de raio + 1.229 dela, medido do meio da célula (Povoados.java:171-217) | no construtor novo: somem as metrópoles a menos de R + 520 + ~1.500 do centro; as vilas e as ruínas somem num raio de exclusão que reserva a franja (PROPOSTA: R + 1.229 + 1.000 a 1.500), conferindo TODAS as metrópoles e megalópoles da janela pela distância à BORDA e medido do PONTO da vila, que anda até ~800 do meio da célula (:150-164) | com raios mistos, a regra de hoje deixaria nascer vila dentro do anel da megalópole, onde ficam o aeroporto, os sítios e o cemitério [lev-povoados §5.3] | ⚑ P7 |
| 9 | **As regras de metrópole valem na megalópole?** | o metrô (raio ≥ 465), o aeroporto (≥ 492), os sítios, a queda de avião 1 em 20 | o metrô sempre; o aeroporto MEGA em 100% onde couber (o dono pediu); os sítios da franja (o trem, o terminal de carga, a indústria, a base, o presídio, o aterro, a mina, a subestação) por chance, mais alta que a da metrópole (PROPOSTA: ~60 a 80% cada), com o mínimo medido no censo e o zero como defeito; a queda de avião vale (1 em 20), com o custo medido no portão (8.5g) | o dono pediu o aeroporto; o resto em 100% daria o mesmo anel em volta de toda megalópole ("nada com cara de padrão") e contrariaria as taxas que ele deu às metrópoles (o pátio em ~3 de cada 10, 07/10/2026). A trava de 300 ms do `oCusto` é das cidades de hoje: a megalópole se mede no portão, contra os números da P29 | ⚑ P7 |
| 10 | **O centro da cidade grande** | o dono, no item das CIDADES GRANDES: "O centro tem um monumento central, com uma avenida na diagonal e outra na vertical, cruzando norte-sul e leste-oeste" | três leituras fiéis ao texto: (1) a cruz de hoje (norte-sul e leste-oeste) com o monumento na rotatória, que já existe (Rotatoria, Monumentos: doc 08:487-546), se "diagonal" foi o ditado de "horizontal": **o padrão**; (2) a diagonal de verdade NA CIDADE GRANDE, como ele disse, na 8.24 logo depois da 8.20b (que já replaneja a cidade e move todas as digitais); (3) também na megalópole | "cruzando norte-sul e leste-oeste" descreve a cruz; "diagonal" pode ser o ditado de "horizontal". A diagonal quebra os lotes, o chão aplainado, a queda, a rotatória de 4 braços e as linhas de ônibus [lev-ruas §2.3]. O modelo real com diagonais é Belo Horizonte [pesq-vias §3] | ⚑ P8 |
| 11 | **"Cidades menores: novas variações com 2 faixas"** | não há porte entre a vila (até raio 150) e a metrópole (desde 380) [lev-povoados §2.1]. Em outubro, "cidades menores" virou vila três vezes, com o aval do dono: o ramal "que leva a uma cidade menor" em 30% das vilas (doc 10:228-229), as feirinhas (doc 08:1786-1788) e os bicicletários (doc 09:83) | **a vila grande**: novas variações das vilas maiores com a cruz 2 + 2 (a avenida de hoje), só no mundo novo. A alternativa é a **cidade média**: um porte novo de raio ~200 a 370, numa camada nova da grade (8.1b), +8 a 12 pontos | é a leitura mais barata e a do vocabulário do dono. ⚠ No mesmo pedido, "os aeroportos das cidades menores" (01-capitulo-1-ambientacao.md:790) são os das cidades grandes de hoje: ali "menores" quer dizer "menores que a megalópole" | ⚑ P9 |
| 12 | **As vilas, 1 + 1** | — | é a rua de hoje (5 de asfalto, Povoados.java:47); ela só ganha a tinta (8.2) | já está no jogo | — |
| 13 | **"Tinta branca e amarela"** | hoje só a rodovia tem a linha (a amarela tracejada); a rua e a avenida não têm nenhuma (Desgaste.java:81-83) | a amarela entre sentidos opostos; a branca entre as faixas do mesmo sentido, no bordo e na retenção; o desgaste por trecho (sobra de 20 a 50%); o anel da rotatória, hoje amarelo entre as faixas do mesmo sentido (Rotatoria.java:562-563), passa a branco. As setas e a palavra no chão ficam de fora pelo escopo e pelo custo; PROPOSTA: entram depois, se o dono quiser (as letras valem desde 01/11/2026) | é o padrão brasileiro [pesq-vias §2] | ⚑ P13 |
| 14 | **O overhaul das rodovias** | "diversas faixas" em vez de "uma mão que vai e outra que vem". Hoje cada nó liga às 2 mais perto, até 4.000 (Povoados.java:106-107, :245-256), e há ~16 vilas para ~1,3 metrópole por 100 km² (doc 08:1876-1877): quase toda ligação toca uma vila | **a malha larga**: toda ligação que toca uma cidade grande, uma megalópole (ou uma cidade média, se houver) é PISTA DUPLA (2 + 2) ou DUPLICADA (3 + 3, nas que tocam uma megalópole e entre cidades grandes); das ligações só de vilas, PROPOSTA ~40% viram PISTA DUPLA (sorteadas por ligação) e o resto fica SIMPLES, a estrada vicinal. A alternativa: **a rede tronco**, uma malha nova entre as cidades no molde da ferrovia que liga as grandes, na 8.1b, com as vilas ligando nela. A 8.6a mede os km de cada tipo no mapa de 32 km | "pelo porte das duas pontas", a regra do rascunho, deixava quase toda a malha simples, o contrário do pedido. A estrada vicinal simples é o real e foge do padrão [lev-ruas §6.4; pesq-vias §4] | ⚑ P10 |
| 15 | **Os pontos de ônibus nas rodovias** | o abrigo com baia da 2R já existe perto das vilas (Sinalizacao.java:1944-2077), sem ônibus | estender a todas as pontas de cidade e ao meio do caminho, com o ônibus parado na baia (8.8) | é estender, não criar do zero [lev-ruas §3.3] | — |
| 16 | **"A variação do ônibus intermunicipal e de excursão"** | o "rodoviário" de hoje é o urbano pintado (Pinturas.java:170-182) | um modelo novo, o RODOVIARIO (13 a 14 m, com o bagageiro), e o de excursão como pintura dele; o de dois andares é opcional. Ele fica fora das categorias de rua do Carros ou ganha a linha dele na `Mistura` (3.0, regra 13) | o urbano pintado lê como urbano [lev-veiculos §3.2] | ⚑ P11 |
| 17 | **"O escritório vai ter a torto e a rodo"** | ambíguo no ditado; o pedido diz "Escritórios: torres e prédios lotados" | "a torto e a direito" (em toda parte) e "a rodo" (em grande quantidade): os escritórios da megalópole, nas torres e nos prédios, lotados de papéis, arquivos, computadores, monitores e bebedouros, sem dois andares iguais. PROPOSTA (⚑ P12): o andar vazio e o desabado como variação rara | é o sentido das expressões; o andar de escritório de hoje tem densidade de 15 a 40%, de 1 a 3 arquivos e o bebedouro em 60% (Interiores.java:480-510) | ⚑ P12 |
| 18 | **Os arranha-céus "altíssimos"** | o teto do mundo é Y 319 (ermo.json: min_y −64, height 384); o chão fica em Y 48 a 79 em 94% das colunas (doc 06:62); a torre de hoje vai a 28 andares (PlantaDaMetropole.java:728) | até ~50 andares (~200 blocos acima do chão) e a antena até Y 316; o quebrado ao meio em ~15% das torres de 30 andares ou mais (PROPOSTA), sempre com o que caiu no chão. O topo encostado na torre vizinha fica de fora: ou ele flutua, ou o Balanço o derruba [lev-predios §5.1] | a Construcao não trava a altura e o que passa de Y 319 some calado (lev-povoados §2.3); ~55 a 58 andares é o teto físico | ⚑ P12 |
| 19 | **Os cassinos, museus e teatros** | "nada com cara de padrão" (nenhum detalhe obrigatório em todos) | toda megalópole tem os tipos que o dono listou (PROPOSTA: 1 a 2 cassinos, 2 a 4 museus, 1 a 2 teatros), variando o desenho, o tema, o tamanho e o estado | o dono os pôs como a cara da megalópole; o "nada com cara de padrão" vale dentro de cada um | — |
| 20 | **O aeroporto MEGA** | o dono: "Viracopos (cerca de 31 gates) contra Uberlândia (4 gates)"; as fontes: Viracopos tem 28 pontes de embarque, e Uberlândia, 6 portões desde 07/07/2026 [pesq-mobilidade §0]. O internacional de hoje tem a pista de 832 a 992 × 45 e de 5 a 8 posições; o regional, 576 a 704 × 31 (doc 12:138) | de 28 a 34 portões (em volta dos ~31 do dono) em 2 ou 3 píeres; a pista ACIMA da do internacional: PROPOSTA 1.024 a 1.280 × 45, ou duas paralelas de 832 a 992, com o custo medido na 8.9b (a real tem 3.240 m) | o "grotescamente maior" pede passar o internacional em tudo; a pista real é o maior custo de geração [pesq-mobilidade §1] | ⚑ P14 |
| 21 | **O ônibus de 3 partes** | o articulado de 2 caixas mora no `Articulados.java`, com os 4 cortes dele | o modelo e a conta de N caixas entram no fecho (F6), junto das variações do articulado; no jogo, ele só aparece na megalópole (8.18b), na faixa de ônibus. PROPOSTA | é o mesmo arquivo, e assim o trabalho não se refaz [lev-veiculos §3.1; lev-cortes C5] | — |
| 22 | **As motos de entregador "com a caçamba"** | o baú de entrega existe, em 0,7% das motos (TipoDeCarro.java:124; Variacoes.java:62) | ligar o baú nas motos da megalópole (PROPOSTA: ~40 a 60%; o medido vale), no corredor entre as faixas paradas e caídas contra um carro | é reaproveitar a arte [lev-veiculos §3.3] | — |
| 23 | **As placas de parada e o estacionamento pago "se o jogo comportar"** | — | comporta: o pago de cascalho é um tipo de lote (PROPOSTA: 5 a 10 por megalópole); as placas, o meio-fio pintado e as vagas permitidas só na megalópole | nas cidades de hoje, a reserva no meio-fio mudaria a Frota delas e as digitais [lev-veiculos §3.10] | — |
| 24 | **O contraste social** | o dono: os bairros de elite "no lado oposto de bairros periféricos humildes e favelas", com "uma favela a poucos quilômetros" | o gradiente do texto: a elite perto do centro e das avenidas de 5, a classe média em volta, a periferia e a favela do lado oposto, na borda, a quilômetros da elite. PROPOSTA (⚑ P15): as proporções da pesquisa (elite ~12%, classe média ~35%, periferia ~38%, favela ~10%, borda ~5%); a favela só na megalópole; o "ponto de fronteira" (a favela colada no muro do condomínio) raro, em parte das megalópoles. O táxi aéreo é o helicóptero de hoje, pintado de executivo, nos helipontos das torres | é o que o dono escreveu; o "sempre colada" do rascunho vinha da pesquisa [pesq-contraste §1, §4.5] e contrariava o "lado oposto" | ⚑ P15 |
| 25 | **O cemitério gigante da megalópole** | "infinitamente maior"; o real, o Vila Formosa, tem ~780.000 m², ~885 blocos de lado [pesq-cemiterios §0] | de 420 a 600 blocos de lado (0,18 a 0,36 km²), o maior do mapa, no anel de fora, com a frente e o estacionamento | o de 885 de lado pesa como uma cidade grande inteira (0,45 a 0,85 km²) [lev-povoados §2.4] | ⚑ P20 |
| 26 | **"Reutilizar 100%; criar só se necessário"** | — | cada frente diz o que reaproveita e o mínimo novo. No M8 faltam ~12 peças (o cassino 3, o teatro 2, o museu 3, o cemitério 4) [lev-predios §3.4]. PROPOSTA (⚑ P15): a biblioteca de estátuas cresce de 6 para 12 a 20, porque as 6 de hoje se repetiriam numa cidade de 5.700 a 8.200 prédios. O parque, a usina e o porto têm as exclusivas que o dono autorizou ("cemitérios e parques de diversões terão decorações exclusivas") | é a regra do dono | — |
| 27 | **"Um a cada 100 km" do parque de diversões** | o próprio dono anotou "provavelmente 100 km² como na megalópole; confirmar" | 100 km²: uma tentativa por célula de 10 km, com sal próprio, presente onde couber | é a leitura do dono. ⚠ Assim o parque fica ~3,4 vezes mais comum que os aeroportos de hoje (0,29 por 100 km²) [lev-sitios §1.4] | ⚑ P16 |
| 28 | **O parque aquático, "~300 blocos quadrados"** | 300 × 300 ou 300 m²? | 300 × 300 blocos (9 ha). A frequência não foi dita: PROPOSTA em ~20% das cidades grandes e das megalópoles | 300 m² seria 17 × 17, menor que uma casa; o Wet'n Wild real tem de 116 mil a 160 mil m² [lev-sitios §2.2] | ⚑ P17 |
| 29 | **Os cemitérios "em 15% das cidades"** | na vila: "às vezes perto da igrejinha"; a igreja da vila fica no quarteirão mais perto do centro (PlantaDaVila.java:366-401) | 15% das vilas e 15% das cidades grandes (e das vilas grandes da linha 11); 100% das megalópoles (o item 3 pede o dela). Na vila: em ~1/4, o quarteirão vizinho ao da igreja (muda a planta da vila só no mundo novo); nos outros, na beira de uma via que sai da vila, com uma capelinha | "às vezes" pede as duas; "igrejinha" pode ser a igreja da vila ou a capelinha do cemitério | ⚑ P20 |
| 30 | **A usina "bem afastada de qualquer cidade, no meio do nada"** | a 2 km de toda vila não cabe em lugar nenhum do mapa de hoje [lev-sitios §2.4]; o maior vazio mede 1.466 blocos (doc 08:1878); a megalópole cria vazio tirando vilas [lev-povoados §5.6] | **no meio do nada de verdade**: a usina numa camada do `Povoados` do mundo novo que reserva o lugar dela e tira as vilas num raio de 2 a 3 km, como a megalópole faz (8.1b; +5 a 10 M eq), ~1 a cada 500 km² (PROPOSTA). A alternativa, mais barata: a ~1 km das vilas e a ~3 km das cidades grandes, no nível 9 (9.3). O urânio só como decoração (os tambores, os cascos, o símbolo), nenhum minério no chão | é o texto do dono. A regra sem-minerios fica. A lore apoia a usina ("o reator nuclear", lore/01-resumo-do-dono.md:20-21). O inventário de 17/10/2026 a dava "fora pela lore e pela regra do minério" (inventario.md:760): vale o pedido de 14/11 | ⚑ P19 |
| 31 | **"Turbinas girando" × "as animações por último"** | o pedido de 14/11/2026 contra a regra do dono de 08/10/2026 ("muito mais trabalhosas, consomem mais tempo e exigem mais recursos") | o rotor feito desde o começo como bloco com renderizador (o molde da `CancelaRenderer` e do `FiosBlockEntity`), PARADO num ângulo sorteado pela semente; ligar o giro é uma linha, só quando o dono disser | só o dono abre exceção à regra dele. O giro custa ~10 a 20% de uma frente e quase nada de CPU [lev-sitios §5.3] | ⚑ P18, respondida em 14/11/2026: "Nenhuma turbina deve estar girando" (o rotor parado, sem renderizador; a 9.5) |
| 32 | **As frequências da eólica e da hidrelétrica** | não ditas | PROPOSTA: a eólica ~1 a cada 200 a 300 km², em aglomerado de 8 a 25 aerogeradores; a hidrelétrica onde o rio seco tiver garganta, ~1 a cada 300 a 500 km² | [pesq-energia §2, §3; lev-sitios §2.5] | ⚑ P19 |
| 33 | **As atrações do parque** | o dono nomeou: "elevador, chapéu mexicano, montanhas-russas (incluindo a de madeira e a no escuro) e áreas temáticas de Egito, Velho Oeste, shows e 'hora do horror'". No parque real, a hora do horror é um evento de outubro e novembro [pesq-parques §1.1] | todas as atrações nomeadas existem em todo parque, variando o estado, a planta, o tamanho e o lugar (como os cassinos, linha 19); a hora do horror vira área permanente; o chapéu mexicano é o brinquedo em forma de sombrero (o "Hat"). As raridades da pesquisa (a no escuro em ~50%, o Egito em ~90%...) ficam como a alternativa | o dono listou o que o parque tem; o parque é raro (1 por 100 km²), e o jogador quase nunca vê dois | ⚑ P16 |
| 34 | **Os mares e oceanos secos** | o Leito Seco (41,6% do mapa) já é o antigo fundo do mar, raso, ~13 blocos abaixo da planície [lev-terreno §1.3] | aprofundar o Leito e nomear a parte funda (o bioma novo Fundo do Oceano, dentro dos 40% do Leito, para não mexer na proporção do dono 40/20/20/15/5); o fundo de 30 a 45 blocos abaixo da costa; os rios pela estranheza do jogo, com uma máscara, e a garganta (o rio mais fundo onde o chão em volta é alto, para a hidrelétrica [lev-terreno §4.3]); as lagoas por geometria, no molde do vulcão. Água nenhuma: o nível do mar em −64, o fluido padrão de ar e nenhum aquífero (gera_terra.py:205-209) | a pesquisa propôs de 70 a 80 blocos a partir de um nível do mar em Y 63 que não existe aqui, e o fundo mais fundo corta mais cavernas e lagos de lava do jogo [lev-terreno §2.1] | ⚑ P21 |
| 35 | **Os navios** | a seção de avião limita a peça a ~20 m de diâmetro; o Panamax tem 294 × 32 m [lev-veiculos §3.8] | os pequenos (até ~19 m) como veículos do Carros; os médios e os grandes como estruturas de blocos das Ruínas, em 3 classes; o de 400 m é lendário | o molde dos aviões não serve ao navio grande | ⚑ P23 |
| 36 | **O contêiner em duas escalas** | o veículo tem 2,44 m de largura; a pilha de blocos, 2 × 2 (doc 10:1548); a pesquisa propõe 3 | ficam as duas escalas de hoje; a de 3 de largura só se a foto do porto mostrar o descompasso | é o menor trabalho | ⚑ P23 |
| 37 | **A volta do plano antigo e a fase do jogador** | a fase do jogador vem "depois de todos os pedidos haverem sido concluídos"; o plano antigo "voltará depois" | depois do M10, perguntar. Se o dono não disser: a fase do jogador primeiro (é a "próxima fase" do pedido), depois o plano antigo (o M4b, o M4c, o overhaul do loot, os M5 a M7) e as animações por último (a regra de 08/10/2026) | o pedido não diz a ordem entre os dois | ⚑ P24 |
| 38 | **Os 6 cortes com o "seguir como está" de 10/11/2026** | a curva e o T da faixa-guia, a mangueira na rua, a geladeira guardada, a cabine tombada, o parque sem quadra, o letreiro dos carrinhos | entram todos | a palavra de 14/11 ("implementar todos") é a mais nova [lev-cortes §9] | — |
| 39 | **As divergências da decoração 3** | — | ficam como estão: a cor da doca, a rede do caminhoneiro, a cabine BASE_COMUNITARIA, o EPI em 60%, os pares do `MESMA_COISA`, o mundo da conta do dev; e, pela leitura, o teto das cenas com a folga, as catracas do caminhão de lixo, a balança e o que só a ficha pedia. A F0 confere que nenhuma frente as refaz | é o pedido [lev-cortes §5] | — |
| 40 | **Caderno, apostila e envelope** | não existem como peça (só o caderno da mochila aberta da 4A) [lev-ressalvas §2.2] | PROPOSTA: desenhos nas listas dos móveis de contexto (a carteira, a mesa do professor, a mesa de escritório, o balcão da recepção), sem bloco novo | o dono fala deles como se existissem | ⚑ P2 |
| 41 | **"Qualquer tipo de caixa"** | — | PROPOSTA: papelão, madeira e plástico: as caixas, os caixotes, os engradados, as caixas de arquivo e as desenhadas dentro de outros móveis. Ficam de fora a caixa de comando, o quadro elétrico e o baú de metal, que já têm o aberto e a ferrugem | [lev-ressalvas §5.2, ponto 13] | ⚑ P3 |
| 42 | **A caixa murcha ou desmanchada** | o que baixa a peça muda a colisão, e a lista do cliente não muda a colisão | fica de fora: só os desgastes do mesmo volume, pela lista. A murcha pela conta muda a digital e pede a regra de antes (+~10 M eq) | o jogador pisaria no ar [lev-ressalvas §2.4] | ⚑ P3 |
| 43 | **Os cadarços "iguais às da fiação"** | a cor ou só a finura? | o cinza do cabo, com 1 px, o texto ao pé da letra; a foto decide | [lev-ressalvas §1.5] | ⚑ P1 |
| 44 | **Os outros relógios** | o dono pediu o de parede | PROPOSTA: as mesmas faces rachadas também no relógio de ponto e nos das Ruínas (a estação, a torre de 4 relógios, o centro da rotatória) | a face é compartilhada (o `_relogio(hora)`, lab/gera_texturas.py:2494), e o custo é quase zero | ⚑ P4 |
| 45 | **As três outras formas presas no poste** | o dono reparou só no tênis | a pipa, a armação e a sacola se consertam junto: flutuam os mesmos 6 px | é a regra "nada flutuando" do dono, não uma escolha [lev-ressalvas §1.2] | — |
| 46 | **O degrau entre os lotes (o corte R3)** | a lista pede "o degrau entre os lotes" (lista.md:1086); a altura da calçada é lida pela conta pelos 3 mods (CalcadaDosLotes.java:39-41); o dono: "implementar todos" | **o degrau de verdade**, nas calçadas do mundo novo (a vila, a cidade grande e a megalópole), na 8.20c, onde as calçadas já se refazem (a regra de antes é a chave desligada). A alternativa barata: o degrau DESENHADO (uma faixa de 2 px, 5 a 8 M eq) já na F4, nas cidades de hoje | trocar o degrau por um desenho muda o item que o dono mandou fazer; o de verdade custa de 15 a 25 M eq e move as digitais de 3 mods [lev-cortes §4.3] | ⚑ P25 |
| 47 | **"Todos" os cortes** | o dono falou da lista do ciclo anterior (a decoração 3) | os 35 da decoração 3; os mais antigos (a energia: o braço da luminária e a placa da torre, 18-a-energia.md:146, 269) vão ao dono com o custo | o escopo do "todos" é ambíguo [lev-cortes §9.6] | ⚑ P26 |
| 48 | **O mundo velho** | a Alpha foi enviada à CurseForge em 30/10/2026 (docs/curseforge/00-curseforge.md:27) | tudo o que muda o que existe ou nasce novo só existe no mundo novo, pela chave da rota nova (3.0, regra 14); o relevo das águas tem a decisão própria (⚑ P32) | um save velho geraria meia megalópole e meio parque na emenda com os chunks de antes [lev-povoados §4.3] | ⚑ P32 |
| 49 | **O conteúdo da frota** | o dono: "Estruturas exclusivas de megalópole: museus, teatros, obras de arte, o tipo de coisa que existe no centro de São Paulo e não em cidades menores"; e "fazer o deploy de uma frota de subagentes para trazer o conteúdo" | entra no padrão o "pacote mínimo" do centro, que reaproveita quase tudo: o centro antigo (a estação com a torre de relógio, o mercado municipal, os prédios históricos: 8.14c), o terminal rodoviário (8.14d, com os ônibus da 8.8) e a rua de comércio popular (8.15b); e os essenciais que cabem em frentes do padrão: a faixa de ônibus (8.3a, 8.18b), o muro, o portão e o pórtico do cemitério (9.2b), o farol e o quebra-mar (10.4a). O resto fica opcional, com o motivo (3.6) | são "o tipo de coisa que existe no centro de São Paulo" [pesq-centro §9; pesq-o-que-mais; pesq-mobilidade §9; pesq-cemiterios §6; pesq-aguas §10] | ⚑ P15 |

### 1.2 As divergências achadas (a trava de coerência)

**As do projeto (para o dono dizer qual vale; nada se corrige antes, e nenhuma frente depende da resposta):**

| # | o que se lê | o que roda ou se mediu | o que o plano faz até a resposta |
|---|---|---|---|
| D1 | doc 08:62: "Nada nasce nas regiões vulcânicas" | o `Povoados` confere só o centro (Povoados.java:160); pela simulação do levantador, sem medida no jogo, ~13% das metrópoles encostam numa região vulcânica [lev-povoados §1.4] | a megalópole confere o disco inteiro de qualquer jeito (8.1a); as cidades de hoje ficam como estão |
| D2 | doc 06:227-228: "só a metrópole reserva o terreno" | 9 reservas no código (DevilsDenRuinas.java:86-102) [lev-terreno §5.4] | nada (o texto do doc espera a palavra do dono) |
| D3 | doc 08:2477-2483: o executor das Ruínas com 1.536 MB | `ruinas/build.gradle:31`: 2.560 MB | a B1 mede o que roda |
| D4 | o javadoc de `Sinalizacao.java:1946`: o abrigo da rodovia "em 45%" | o código (:1955) e o doc 08:756: 70% | a 8.8 parte do código (70%) |
| D5 | o comentário de `FiosRenderer.java:199`: o tênis do vão "4 × 2 px cada" | o código desenha 4 × 4 | a F1 refaz o tênis do vão pelo código |
| D6 | a memória `frente-4r-feita` (13/11/2026): "nada flutuando" | a geometria (o tênis, a pipa, a armação e a sacola a 6 px do braço) e a foto do dono de 14/11/2026 [lev-ressalvas §1.2] | não é escolha: a medida desmente o que o integrador afirmou antes. A F1 conserta, e o integrador registra a correção na memória |

**Erros dos relatórios da frota, corrigidos aqui (não pedem o dono):**
- [lev-ressalvas §2.1]: "nenhum blockstate do projeto usa a chave `weight` ainda". 13 blockstates das Ruínas já usam, escritos pelo
  `lab/gera_mobiliario.py:93-100`; a decoração, nenhum (conferido em 14/11/2026). É o molde da F1.
- [lev-ressalvas §1.5]: `r4_base.uv_dentro`. O `uv_dentro` mora em `lab/uv_no_quadro.py:26`.
- [lev-veiculos §2]: "a rodovia não tem ponto". O abrigo com baia da 2R existe (Sinalizacao.java:1944-2077) [lev-ruas §3.3].
- O rascunho deste plano: o `PRACA = 26` mora em `PlantaDaMetropole.java:63`, não em `Rotatoria.java:63` (que é o `SAL` da rotatória).

**Não é divergência:** o `inventario.md:760` punha a usina nuclear e o porto "fora"; o pedido de 14/11/2026 pede os dois. É a palavra mais
nova do dono, e vale.

---

## 2. A ordem

### 2.1 As etapas e o porquê

**(a) O fecho antes da megalópole.** O dono: "Falta aplicar as ressalvas abaixo, depois partir para o objetivo principal". Com os cortes
antes, os que dividem arquivos com a megalópole não brigam no merge, porque andam em sequência: o articulado e o ônibus de 3 partes no
`Articulados.java`, o sanfonado nas fachadas, a banca na praça seca das torres. O fecho também vem antes das águas, que mudam o terreno da
semente 20261003: as fotos dos cortes em lugares raros (a mina, o paiol, o lixão, o abrigo) saem antes da mudança [lev-cortes §8]. O
degrau entre os lotes é a exceção: o de verdade vai para a 8.20c, onde as calçadas do mundo novo se refazem (⚑ P25).

**(b) O terreno e a largura das ruas.** Com disciplina, nem um nem outro muda as digitais dos testes de hoje:
- **as águas** entram com o padrão "sem águas" nos testes (o molde do `SEM_VULCOES`, Ferrovias.java:276) [lev-terreno §3.4];
- **a megalópole** e tudo o que é do mundo novo entram por um construtor novo e pela chave da rota nova [lev-povoados §4.3];
- **as vias, as plantas e as calçadas de hoje** só mudam no mundo novo (a 8.6a, a 8.20b, a 8.20c), e nos testes a regra de antes é a
  chave desligada.

O que se move é o MUNDO DO JOGO: as posições, as fotos, os roteiros e as medidas dos docs. As três opções e o custo de cada uma:

| opção | o que acontece quando as águas chegarem | custo |
|---|---|---|
| **A. A ordem do pedido, com as máscaras antes do M8 (a B4) e o mar fora dos povoados do mundo novo desde a 8.1b. Recomendada** | o mapa do mundo novo nasce final quanto ao mar e às lagoas: a megalópole, as cidades, as rodovias, os parques e a usina já nascem fora deles, e o rio pode cruzar a franja. No M10 sobram a ponte sobre o leito largo, a ferrovia e os sítios de antes conferidos | a B4: 6 a 10 pontos; a 8.1b já está na conta; o retrabalho, ~3 a 6 pontos (as fotos de costa refeitas depois do relevo) |
| B. A ordem do pedido, sem as máscaras | a megalópole ou o parque das fotos podem cair no mar (a fração do mapa no mar não está medida; no pior caso, ~44% [lev-terreno §3.2]) e são realocados e fotografados de novo; as lagoas (~1 a cada 24 km², de raio 60 a 260) e os rios caem dentro de ~1 em 4 a 5 megalópoles | ~20 a 40 pontos de retrabalho (as fotos e os roteiros de 4 a 8 frentes; estimativa do planejador) |
| C. O esqueleto das águas primeiro (10.1 a 10.3 antes do M8) | nada se realoca, e a megalópole na costa pode nascer com o porto | ~30 a 48 pontos antes do objetivo principal (~0,5 semana de atraso), contra a ordem do pedido |

**Para as larguras:**
1. **A via por propriedades (B3)** vem primeiro e sozinha: as digitais saem exatas, e o conflito nos arquivos quentes some
   (`Sinalizacao.java` com 3.799 linhas, `Frota.java` com 1.126, `Estrada.java` com 774; contados em 14/11/2026).
2. **A tinta (8.2)** vem cedo: não muda planta nenhuma, e o dono a vê logo.
3. **As vias novas (8.3a e 8.3b)** vêm antes da planta da megalópole.
4. **As rodovias (8.6a a 8.8)** vêm antes do M9, porque todo sítio mede a distância da borda da via e os parques pedem o acesso das
   rodovias largas; e depois da 8.1b, que fixa as ligações do mundo novo.
5. **A cidade grande com 3 faixas (8.20a a 8.21b)** fica no fim do M8. Ela muda as cidades que o dono aprovou, só no mundo novo, e as
   fotos da decoração nas cidades grandes se refazem uma vez só. Ela reaproveita a avenida 3 + 3, já provada na megalópole. O degrau de
   verdade (8.20c) vai junto, porque refaz as mesmas calçadas.

**(c) As decisões que travam o mapa.** O mapa do mundo novo (onde ficam as megalópoles, as cidades, as vilas, as rodovias, o vazio da
usina e o mar) se fixa uma vez só, na 8.1a e na 8.1b, antes da 8.4a. Por isso o "5 vezes" (P6) e a frequência (P7) vêm com o sim ao plano
(dimensionam a B1 e a B2), e as cidades menores (P9), as rodovias (P10), a usina (P19) e o limite do mar (P21, pelas fotos da B4) vêm antes
da 8.1a. Uma escolha que mude o mapa depois disso refaz as fotos e as digitais de ~20 frentes.

**(d) O paralelo.** Ver 2.3.

### 2.2 O desenho

```
até 19/11      R0 a reserva do fecho (o integrador) · F0 a varredura dos cortes (só leitura, sem build), se couber

O FECHO        F1 presos do poste e relógios ── F2 o papel ── F3 as caixas              (L-decoração: um por vez)
(19/11 →)      F4 os cortes das Ruínas ─────────────────────────────┐                  (Rc, Rt, Ro)
               F5 os cortes do Carros ── F6 o articulado e o de 3 ──┤                   (C: um dono do enum por vez)
                                         F7 os cortes de contrato ◄─┘ ── F8 os da decoração ── FA a autoauditoria curta

A BASE         B1 a memória e os guardados ── B5 os quadros por segundo (a máquina sozinha)
               B2a o índice e a sonda ── B3 a via por propriedades     (Rc)
               B2b os laços e as contas por cidade                       (C e D)
               B4 as máscaras e a reserva dos lagos                      (T, ao lado)
               ── as respostas do dono: P5, P8 a P15, P19, P21 (o limite, pelas fotos da B4), P29, P30 ──

M8             R8 a reserva e a lista do M8
               8.1a a grade, a chave e as vilas fora da franja ── 8.1b o mapa do mundo novo
               8.2 a tinta ── 8.3a as vias novas (Rc) ‖ 8.3b (C)
               8.4a a planta ── 8.4b o desempenho ── 8.5 superquadras e bairros ── 8.5g O PORTÃO (ponto de controle)
               8.6a a via larga ── 8.6b o que se mede da via ── 8.7 (C) ── 8.8 os ônibus de estrada
               8.9a a franja ── 8.9b o MEGA (Rt) ‖ 8.9c (C)
               8.10a as torres ── 8.10b o quebrado ao meio ── 8.11a shopping e garagem ── 8.11b hiper ── 8.12 hospital e elite
                   ── 8.13a periferia ── 8.13b favela ── 8.14a cassino ── 8.14b museu, teatro, catedral ── 8.14c o centro antigo
                   ── 8.14d o terminal ── 8.15a a arte ── 8.15b a rua                          (Rc, nas subfamílias)
               8.16 interiores 1 ── 8.17 interiores 2 (D)  ‖  8.18a a fila ── 8.18b motos e ônibus ── 8.19 lugares (C)
               8.20a a varredura das larguras ── 8.20b a cidade grande 3+3 ── 8.20c o degrau ── 8.21a (C) ‖ 8.21b (D)
               8.22 as cidades menores ── 8.23 a autoauditoria do M8

M9             R9 · 9.1 a base, os lagos e a derivação ── 9.2a as peças do cemitério ‖ 9.2b os cemitérios ── 9.3 a usina
                   ── 9.5 a eólica ── 9.6 o parque: sítio e estacionamento ── 9.7a montanhas-russas ── 9.7b os outros brinquedos
                   ── 9.8a as áreas temáticas ‖ 9.8b os por dentro (a usina e o parque) ── 9.9 o aquático ── 9.10 autoauditoria
                   (PONTO DE CONTROLE depois da 9.3)

M10            R10 · 10.1 o relevo ── 10.2 planejadores 1 ── 10.3 planejadores 2 ── 10.4a o porto ── 10.4b o portêiner
               10.5 contêineres ‖ 10.6a o assento dos barcos ── 10.6b os barcos ── 10.7a o casco e os navios médios
                   ── 10.7b o navio grande ── 10.8 peixe e fundo seco ── 10.9 hidrelétrica ── 10.10 autoauditoria
```

**Os acréscimos de 14/11/2026 (3.7):**
- a VD1 e a VD2, na faixa do Carros, na etapa da base (depois da B2b);
- a PD1 a PD4, entre a 8.1b e a 8.4a, antes das torres da 8.10a;
- a 8.8b, depois da 8.8.

### 2.3 O paralelo e os builds

As famílias de arquivo, no molde da lista §7.2 da decoração 3. A frente diz, no pedido, TODAS as famílias que trava.

| família | mod | os arquivos de que é dona | frentes |
|---|---|---|---|
| **N** (o núcleo) | núcleo | a chave da rota nova (a Terra e as Ruínas dependem do núcleo; a Terra não depende das Ruínas: terra/build.gradle:5) | 8.1a (cria); 10.1 (lê, se a P32 for a densidade com a chave) |
| **Rc-p** (os povoados) | Ruínas | `povoado/` (`Povoados`, `SalDosPovoados`) e o `estrada/Rodovias` (o centro de tudo: quem o toca trava o Rc inteiro) | B2a, B3, 8.1a, 8.1b, 8.4b, 10.2 |
| **Rc-c** (a cidade) | Ruínas | `cidade/` (`PlantaDaMetropole`, `PlantaDaVila`, `Estabelecimentos`, `Arquiteto`, `Construcao`, `PrediosDaMetropole`, os desenhos) | F4, 8.4a, 8.5, 8.10a a 8.15b, 8.20b, 8.22 |
| **Rc-e** (a estrada) | Ruínas | `estrada/` sem o `Rodovias` e sem a base 7 (`Estrada`, `Leito`, `Greide`, `Sinalizacao`, `Rotatoria`, `CalcadaDosLotes`, `Lixao4R`, `CercaDaRodovia`) | F4, 8.2, 8.3a, 8.6a, 8.6b, 8.8 (a baia), 8.15b, 8.20c |
| **Rt** (os transportes) | Ruínas | `ferrovia/`, `metro/`, `aeroporto/` | F4 (o R9), F7 (o metrô), 8.9a (o trem), 8.9b, 10.4a (o pátio) |
| **Ro** (as obras) | Ruínas | `industria/` (o `Material`), `militar/`, `energia/`, `residuos/`, `mineradora/`, `presidio/` e os sítios novos | F4 (o R4), F7, 8.9a, 9.1, 9.2b, 9.3, 9.5 a 9.9 (por fora), 10.4a, 10.4b, 10.6a, 10.7a, 10.7b, 10.9 |
| **Fi** (a base 7, os fios) | Ruínas | `estrada/FichaDosFios`, `FioEsticado`, o `FiosRenderer` do client e o `FiosBlockEntity` | F1 (o tênis do vão), F8 (os fios novos), 8.13b (o "gato") |
| **C** (o Carros) | Carros | `TipoDeCarro`, `Pinturas`, `Frota`, `Estacionar`, `Articulados`, `Mistura`, `Vagas`, os lugares | F5, F6, F7, B1 (o guardado da Frota), B2b, B3 (os casos), 8.3b, 8.7, 8.8, 8.9c, 8.18a, 8.18b, 8.19, 8.21a, 10.5, 10.6b |
| **D** (a decoração) | decoração | `Interiores*`, `Comodos`, `Mobiliar`, `Mobilia`, `Ambiente`, `LixoNasRuas`, `Guardados`, `Rua*`, os pós-passes | F4 (os leitores), F7, F8, B1 (o mobiliado), B2b, 8.16, 8.17, 8.21b, 9.8b, 10.8 |
| **T** (a Terra) | Terra | `lab/gera_terra.py`, `Vulcoes`, os JSON da Terra, as tags | B4, 10.1 |
| **L-x** (os geradores do lab) | todos | um módulo por família: `gera_decoracao.py`; `gera_texturas.py`; `gera_texturas_decoracao.py` e os `decoracao3_*.py`; `gera_mobiliario.py`; `gera_rua_2r.py`; o `gera_4r.py` e cada `r4_*.py`; `calcado.py`; `gera_carros.py` e `lab/veiculos/`; `amassados.py` | F1 (`r4_obras`, `calcado`, `gera_texturas`, `gera_decoracao`), F2 e F3 (`gera_texturas_decoracao`, `gera_decoracao`), F4 (`gera_rua_2r`, `r4_cidade`, o do lixão), F5 e F6 (`lab/veiculos`, `amassados`), 8.2 e 8.15b (`gera_mobiliario`), 8.17, 9.2a, 9.8a |
| **dev** | dev | os `IrNa*`, as `Vitrine*`, a `variedade/`, os registros | os registros só na reserva; cada frente no seu `IrNa` e na sua `Vitrine`; B5 |

- **A regra:** uma frente por família de cada vez. Duas frentes juntas só de famílias diferentes. Uma terceira só quando uma das duas
  estiver nas fotos ou no julgamento. No M8, o Rc é a família do caminho crítico (26 frentes): as subfamílias deixam uma frente de `cidade/`
  correr ao lado de uma de `estrada/` quando nenhuma toca o `Rodovias` nem o `Povoados`.
- **Os geradores (a lista §7.4 da decoração 3):** duas frentes no mesmo módulo do lab, nunca juntas. No merge, fica a versão do main e
  roda-se de novo o gerador da frente que entra.
- **Os builds** fazem fila na vaga, um por vez: dois builds juntos levaram o da 3D a mais de 4 h 20 min, contra ~1 h sozinho
  ([[vaga-um-build-por-vez]]). Durante a frente, só os mods tocados; o inteiro no fim.
- **A máquina sozinha:** toda medida de tempo ou de quadros por segundo (a B2a, a B5, a 8.4b, o portão 8.5g, a 8.23) toma a máquina
  sozinha: a vaga ocupada, nenhum outro cliente aberto, o sinal `cliente-video` conferido e o render do vídeo combinado antes com a sessão
  "Conteúdo e Divulgação" ([[duas-instancias-do-minecraft]]).
- **A reserva de cada etapa** (o integrador, antes das frentes; R0, R8, R9, R10, com o custo na conta da etapa) registra:
  - os nomes (os ids, os sais, os canais, os comandos, os mundos);
  - os ganchos nos arquivos quentes e as assinaturas vazias dos contratos;
  - os tipos novos no `Predio.Tipo` com a linha no `Ambiente.POR_NOME` (sem ela, o `InterioresTest` reprova);
  - a lista da etapa, com as linhas no formato da `lista.md` (o id, o nome, a frente, o onde, a raridade, as variações, ⚑ e ◆), escritas
    a partir da seção 3 e dos relatórios da frota, em `docs/design/estudos/rota-nova/`; na decoração 3 isso foi uma etapa própria (o
    inventário, 8 equipes, o juiz e a lista, 11 agentes), e por isso a lista tem linha de custo: 5 a 10 pontos no M8, 3 a 5 no M9 e no M10.
  - **Na R8, também:** o doc novo da megalópole (PROPOSTA: `docs/arquitetura/21-a-megalopole.md`) e, se a 8.6a pedir, um das rodovias
    largas, com a linha no `00-mapa.md` e na lista do `lab/t_docs.py` (o doc 08 tem 2.553 linhas e o 09, 2.246, contados em 14/11/2026;
    16 frentes do M8 escreveriam no 08). Na R9 e na R10, o doc dos sítios novos e o das águas, do mesmo jeito.
  - **A regra das fotos (⚑ P28):** no Git, só as pranchas comprimidas; as fotos cruas fora do OneDrive, numa pasta local, com um teto por
    frente. O `docs/design/fotos` tem 1,2 GB e 2.596 arquivos no Git (o `du` e o `git ls-files` de 14/11/2026; eram 633 MB em
    31/10/2026, [[fotos-para-divulgacao]]). As de hoje ficam onde estão, como o dono pediu em 01/11/2026.

### 2.4 O calendário (a ~65 pontos por semana, o medido)

O caso de cima de cada faixa, pela fila real das famílias:

| quando (a renovação é na quinta, às 17:00) | o que roda | no topo, com a folga e o integrador |
|---|---|---|
| até 19/11/2026 | a R0 (o integrador); a F0, se o `get_usage` lido no fim da frota der 71% ou menos | 3 a 6 |
| 1ª semana (19 a 26/11) | F1 (L, Fi) ‖ F4 (Rc-c, Rc-e, Rt, Ro); depois a F2 (L-decoração) | ~55 |
| 2ª (26/11 a 03/12) | F5 → F6 (C) ‖ F3 (L-decoração) | ~54 |
| 3ª (03 a 10/12) | F7 → F8 (os dois mexem no D: um depois do outro); a FA começa no fim | ~60 |
| 4ª (10 a 17/12) | a FA; a B1 (ela mexe nos guardados do Rc, do C e do D) e, depois dela, a B5 com a máquina sozinha; a B4 (T) ao lado | ~60 |
| 5ª (17 a 24/12) | B2a → B3 (Rc-p) ‖ B2b (C, D); as fotos do mar da B4 e as perguntas de antes da 8.1a vão ao dono | ~55 |
| 6ª (24 a 31/12) em diante | a espera das respostas (~4 dias); a R8; 8.1a → 8.1b → 8.2 ... com o C e o D ao lado assim que a planta deixar | ~65 por semana |
| o fim de cada etapa | o fecho de 30/11 a 08/12/2026; a base de 06/12 a 18/12/2026; o M8 de 26/01 a 13/03/2027; o M9 de 10/02 a 09/04/2027; o M10 de 25/02 a 06/05/2027 | |

- **A fila e a cota:** as datas do fim de cada etapa saem da cota (~65 por semana). Nas primeiras semanas, a fila das famílias pode empurrar
  o fim da base para ~24/12/2026 no caso de cima.
- **Os pontos de controle:** depois do portão (8.5g) e depois da usina (9.3), o integrador refaz pela medida a estimativa das frentes do
  mesmo tipo (as ◇). Se o total andar mais de 20%, avisa o dono antes de seguir.
- **O custo de cada etapa** vai ao dono antes dela, com o que foi medido até ali (não só uma vez, no começo).
- **As datas** andam com o que as outras sessões gastarem: o integrador mede cada frente pela transcrição e refaz o calendário a cada semana.

---

## 3. As frentes

### 3.0 O pedido comum de toda frente

São as regras que o integrador cola em todo pedido. O molde é a lista §7.1 da decoração 3 e o processo de 25/10 a 14/11/2026, que o dono
aprovou e mandou replicar ([[decoracao-aprovada-replicar]]).

1. **Um subagente do começo ao fim.** Ele cria e verifica: os testes, o medidor, o build inteiro pela vaga e as rodadas de fotos pelos
   roteiros do `devilsden_dev`. Ele julga o próprio trabalho. O integrador revisa as fotos e devolve ao MESMO agente; depois faz o merge
   no main, os docs, as pranchas e a memória.
2. **O ramo.** O worktree sai do main limpo do dia (o hash vai no pedido). Só os arquivos das famílias da frente (2.3), todas ditas no
   pedido. Os WIP ficam no ramo; nenhum commit no main. Nos geradores do lab, a regra do merge da 2.3.
3. **O build.** Durante a frente, só os mods tocados (o build inteiro de 14/11/2026 levou de 65 a 76 min, mais 60 min do Carros refeito pelo teste de tempo, LEIA:640-642); o inteiro no
   fim, pela vaga, um por vez. O teste de tempo que cair com a máquina carregada roda sozinho (o `QuedasNaMetropoleTest.oCusto` deu
   312,5 ms sob a carga, contra a trava de 300, e 250,0 ms sozinho). Nenhum teste novo afirma tempo: o custo se imprime nos testes e se
   mede no jogo, com a máquina sozinha (regra 15).
4. **O custo da frente.** Cada pedido traz o alvo e o teto em M eq. As esperas em passos curtos (até 4 min) e o contexto enxuto. O agente
   informa o custo da transcrição a cada build e a cada rodada; o integrador confere. No teto, a frente para num ponto seguro (o WIP e a
   passagem), e o integrador avisa o dono: o que faltar vira a parte 2 do MESMO agente, com o sim dele (regra 11). Este é o teto da
   frente, não o da semana (regra 10). A 2R e a 2S passaram do teto sem avisar: o teto escrito não segura sozinho
   [memória estimar-custo-antes].
5. **Depois das de antes.**
   - Cada peça entra depois das peças de antes, atrás da `RegraDaX` da frente: o ThreadLocal com o `naRegraDeAntes`, nos moldes
     `RegraDa4D.java` e `RegraDa4R.java`. Ela vale SÓ nos testes ("No jogo, nunca": RegraDa4R.java:14-15). No jogo, quem separa o antes do
     depois é a chave da rota nova (regra 14).
   - Na regra de antes, todas as digitais de antes saem exatas. Com a frente, a prova do limite mostra que só muda o que é dela.
   - A regra nova entra no `ValorDePartidaDasRegrasTest`.
   - Os sais e os canais saem do grep do código e do `SaisTest` (a lição o-sal-novo-se-le-no-codigo).
   - O tipo novo vai no fim do enum. O `p.tipo() ==`, que o compilador não cobra, se acha pelo grep (o `Tipo.HOSPITAL` aparece em 35
     linhas: [lev-predios §1.6]).
6. **As regras do dono, em toda linha:**
   - nada de fogo nem de lava: só o queimado e a fuligem;
   - nada flutuando: toda peça presa ou apoiada, provada pelos `Presos*Test` nos modelos e pela regra do mundo na conta;
   - água nenhuma: piscina, caixa d'água, rio, lago e mar, tudo seco;
   - nenhum mob comum: esqueletos e ossos são decoração;
   - letras, números, símbolos e cores livres; nenhum nome de marca real (o texto é livre, sem marca);
   - nada com cara de padrão: nenhum detalhe obrigatório em todos, cada detalhe é uma chance;
   - a peça aberta mostra o de dentro;
   - tudo envelhecido por ~200 anos, inclusive o papel, o papelão e a madeira;
   - nada se mexe: as animações ficam por último;
   - a lore fica intocada;
   - reaproveitar 100%, e criar peça nova só quando a estrutura não funcionar sem ela;
   - nenhuma restrição que o dono não deu ([[sem-restricoes-inventadas]]): o que for escolha de design entra como PROPOSTA, nunca como
     regra.
7. **O medidor.**
   - Cada item fica na família dele e no teto: de 20 a 60% dos lugares dele, até 80% o que define o lugar, a cena com λ ≤ 0,5 por
     caminhada de 10 km.
   - Ele confere que o item está SÓ nos lugares da lista e também que está em TODOS eles (foi assim que a cela e o metrô passaram sem
     aviso na decoração 3 [lev-cortes §8]).
   - Um zero na medida é defeito.
   - O lugar raro (a megalópole, os parques, a usina, os cemitérios) se conta num censo do mundo inteiro, não na caminhada (a lição
     a-caminhada-nao-ve-o-lugar-raro).
   - O número medido vale sobre o da lista, e se anota.
8. **As fotos.**
   - Um roteiro num mundo novo de nome único (`teste_rn_<frente>`, a semente 20261003). Ele só vale com "[roteiro] criando o mundo" no
     log, e o mundo novo tem a chave da rota nova ligada.
   - De perto: a 3 blocos, na altura dos olhos. Dentro, com a visão noturna. De longe, com as nuvens desligadas.
   - Os pontos que o JOGO achou (o `/dd`), não os da conta.
   - Nenhum "Invalid rotation" nem "Failed to load model" no log.
   - A regra das fotos da 2.3 (⚑ P28).
9. **Os docs.** A frente escreve o doc de arquitetura da família dela (o 08 a cidade de hoje, o doc novo da megalópole, o 09 o Carros, o
   10 a ferrovia, o 11 o metrô, o 12 o aeroporto, o 14 a decoração, o 15 a indústria, o 16 as bases, o 17 o lixo, o 18 a energia, e os
   docs novos do M9 e do M10) e devolve ao integrador as linhas do mapa, das lições e da memória. O `python lab/t_docs.py` passa.
10. **Antes de lançar** (o integrador):
    - dizer o custo ao dono;
    - a admissão: só começa a frente se a semanal, mais o topo do que falta às frentes em andamento, mais o topo da nova, couber em 75%;
    - a frente em andamento termina mesmo passando dos 75% (o dono, 30/10/2026: "não interrompa o trabalho em andamento"; a memória
      cota-semanal-ate-75: "a em andamento termina mesmo passando"); ela só para num ponto seguro perto do limite físico (~95 a 97%, a
      regra de 05/11/2026);
    - nos 75%, nenhuma frente nova começa, e vai ao dono o resumo das perguntas e das decisões pendentes;
    - a reserva da etapa feita.
11. **Nenhum corte calado.** Nenhuma linha da lista nem item do dono se corta. O que a frente não fizer vira, no julgamento dela, uma linha
    "não feito", com o porquê e a frente que vai fazê-lo. O integrador só aceita um corte com o sim do dono, pedido no resumo dos 75%. O
    "Pronto quando" de toda frente conta as linhas feitas contra as da lista; a autoauditoria de cada etapa confere cada item em todos os
    lugares da lista, com o alvo de zero cortes. O que cruzar a família da frente ou um contrato (a causa de muitos dos 35 cortes:
    "o Carros não lê a decoração", "falta uma conta pura que os dois leiam" [lev-cortes §4]) vai ao integrador ANTES de virar corte, para
    entrar no contrato ou noutra frente.
12. **O tamanho.** O alvo e o teto de cada frente estão na seção 3. Nenhuma frente passa de 90 M eq no topo: as que passavam foram
    divididas antes (na decoração 3, a 4A cortou 6 de 14 cortes a ~80 e a 1ª parte da 4C deixou os 20 cortes a ~93). As que têm o topo
    entre 80 e 90 levam no pedido a "parte 2 declarada": a ponta do escopo que vai para a parte 2 do mesmo agente, se o teto chegar.
13. **Os tipos novos do Carros.** O `ALCANCE_DA_RUA` sai do enum: a meia diagonal do maior tipo de rua, mais 1 (TipoDeCarro.java:976,
    :1098-1107); hoje dá 7. A `Mistura` lê os pesos pelo ordinal numa tabela de 15 linhas (Mistura.java:18-34, :45-49): um tipo de rua novo
    no fim do enum dá ArrayIndexOutOfBounds em todo sorteio. Por isso: o tipo novo comprido fica fora das categorias de rua, como o
    articulado (MAQUINA: TipoDeCarro.java:893-895), ou fica fora do `alcanceDoEnum` por exceção com o gancho próprio; o tipo que a
    `Mistura` sorteia ganha a linha dele na tabela; e um teste (da R0) trava o `ALCANCE_DA_RUA` em 7 e o `ALCANCE` em 11.
14. **A chave da rota nova.** Tudo o que muda o que já existe (as vias da 8.6a, a planta da 8.20b, o degrau da 8.20c, a vila da 9.2b) ou
    nasce novo (a megalópole, a cidade menor, o vazio da usina, os sítios do M9, as águas e os portos) só existe no mundo novo:
    - a chave mora no núcleo (a Terra pode lê-la; a Terra não depende das Ruínas), é salva no mundo e lida no LOAD, na thread do servidor;
    - ela liga sozinha em todo mundo NOVO (o level.dat não inicializado no LOAD) e recusa o mundo velho; o molde é a recusa da
      `ChaveDaQuedaNaMetropole` (o `podeLigar`), que é chave de teste e fica "desligada sempre" no pack (ChaveDaQuedaNaMetropole.java:17-30);
    - o `Rodovias` a lê uma vez, ao nascer, e passa o parâmetro às plantas e aos sítios, no molde do `semParte3` e do
      `QuedaNaMetropole.Regras` (Rodovias.java:141, :290);
    - nos testes, o "antes" é a chave desligada, sem embrulhar os testes de antes;
    - a prova (8.1a): o mundo velho reaberto, o mundo novo e o servidor dedicado.
15. **A máquina sozinha** para toda medida de tempo ou de quadros por segundo (2.3).

### 3.1 O fecho da decoração (R0, F0 a F8, FA)

O pedido: os itens 1.1 e 1.2 (os cortes; as divergências) e 2.1 a 2.9 (as ressalvas). São 10 frentes e a reserva, de 82 a 127 pontos dos
agentes.

#### R0 — A reserva do fecho (o integrador)
- **Entra:**
  - **o main limpo:** commitar o texto da rota nova (`docs/design/01-capitulo-1-ambientacao.md`, +126 linhas no `git diff` de 14/11/2026)
    e combinar com a sessão da CurseForge o commit da porta dela (`CLAUDE.md`, `docs/arquitetura/00-mapa.md` e `lab/t_docs.py`
    modificados; `docs/curseforge/` e `lab/monta_modpack.py` fora do Git), ou guardá-la à parte; os arquivos do vídeo ficam com a sessão
    dele. Os worktrees saem do commit, e um merge no main sujo trava ou mistura o trabalho de outra sessão;
  - **os relatórios da frota, as críticas e este plano** em `docs/design/estudos/rota-nova/`;
  - **os nomes do fecho:** os ids, os sais e os canais (o grep e o `SaisTest`), as `RegraDaF1` a `RegraDaF8` no
    `ValorDePartidaDasRegrasTest`, os `/dd` e os mundos `teste_rn_f*`;
  - **o teste do alcance** (3.0, regra 13);
  - **a lista do fecho** no formato da `lista.md`, que a F0 completa;
  - **a correção da memória** `frente-4r-feita` (D6 da 1.2) e a área rural na memória `plano-antigo-em-espera` (seção 6).
- **Custo:** 5 a 10 M eq (1 a 2 pontos).

#### F0 — A varredura dos cortes (só leitura)
- **Pedido:** 1.1 ("implementar todos") e 1.2 (as divergências ficam).
- **Entra:** a lista dos 35 cortes (3.1.1), conferida lugar a lugar. Para cada "onde" da `lista.md` e de cada corte: o lugar existe no
  código e recebe o item? Os exemplos já achados:
  - o posto de saúde não tem corredor (Saude4S.java:48-49), e a lista põe nele a faixa-guia e o corrimão (lista.md:554, 605);
  - a embalagem de comida ficou fora da cela (Cortes4D.java:38);
  - ninguém pôs os empréstimos do metrô.

  Também: os cortes mais antigos (a energia: o braço da luminária e a placa da torre, 18-a-energia.md:146, 269), com o custo, para a P26;
  a conferência de que nenhuma frente refaz uma divergência; e a coluna "por que ficou" de cada corte, para a mensagem ao dono.
- **Como:** um workflow só de leitura, no molde desta frota: um leitor por mod (no Sonnet, como os 10 pesquisadores) e um consolidador.
  Nenhum build, nenhuma máquina.
- **Custo:** alvo 15 M eq, teto 20 (2 a 4 pontos), ~1 a 2 h.
- **Pronto quando:** o `cortes-final.md`, em `docs/design/estudos/rota-nova/`, põe cada corte numa frente (F4 a F8 ou 8.20c), marca os
  achados novos e soma o custo; a lista do fecho da R0 está completa. Só então o custo do fecho vai ao dono, já com os achados.

#### 3.1.1 Os 35 cortes, por que ficaram e onde entram [lev-cortes §4]

O dono "não entendeu o motivo de terem sido cortados": esta tabela vai na mensagem a ele, uma linha por corte.

| corte | o que é | por que ficou | entra na |
|---|---|---|---|
| C1 | o triciclo de carga do ambulante | o Carros não lê a decoração, e o lugar do ambulante é sorteado nela | F5 |
| C2 | a van sem maca | a maca é um cubo fixo do modelo; tirá-la mudaria todas as vans | F5 |
| C3 | a empilhadeira do dominó | o dominó é sorteado dentro do cômodo pela decoração, e o Carros não vê | F7 |
| C4 | o vagão ao lado do abrigo no metrô | faltava uma conta pura nas Ruínas que os dois mods lessem | F7 |
| C5 | as variações do articulado (o canivete, a sanfona rasgada, a desengatada, a tombada) | a 4C2 fez só o reto e o dobrado | F6 |
| C6 | os amassados do fora de estrada | o "amassa" do modelo é falso desde a 1C; ligá-lo mudaria o tombado de antes | F5 |
| C7 | o alforje aberto e o guidão torto da moto da polícia | a 4C2 fez só as pinturas | F5 |
| C8 | o patinete encostado na parede | o chão da coluna do talude é desconhecido para o Carros | F5 |
| C9 | a bicicleta infantil encostada no muro | ficou de fora na 4C1 | F5 |
| C10 | a mesa e as cadeiras de campanha na revista | a 4R pôs a cadeira só no acampamento e no ninho | F7 |
| C11 | o caminhão-pipa raro no aterro | ficou de fora na 4C1 | F5 |
| D1 | o monitor de pedestal e o de parede | pediam variantes novas de um bloco da 2A e um lugar novo no saguão | F8 |
| D2 | a mina por dentro e o laboratório | a decoração não recebe os prédios da mina | F7 |
| D3 | o varal e a lona do abrigo no metrô | pediam dois apoios, uma base nova | F8 |
| D4 | o guarda-chuva a mais na chuva ácida | o bioma da chuva é da Atmosfera, que a decoração não lê | F8 |
| D5 | a sacola enrolada no cano | a decoração não sabe dos canos | F8 |
| D6 | a curva e o T da faixa-guia | a curva entra na porta, que a 2S deixa sem faixa; o dono disse "seguir como está" em 10/11 | F8 |
| D7 | a mangueira na rua | a decoração de dentro não decora a rua, e faltava o lugar do caminhão de bombeiro | F8 (o contrato na F5) |
| D8 | a geladeira de vacinas como guardado | mudaria o loot | F8 (o mesmo loot) |
| D9 | a embalagem de comida na cela | o corte 1 da 4D não pôs a cela | F8 |
| D10 | o painel de botões do forno | o forno tem 16 px de largura e as portas, 14 | F8 |
| D11 | o letreiro nos carrinhos | não foi feito; o dono disse "fica sem fazer" em 10/11 | F8 |
| D12 | as bandeirinhas na rua da vila | as ruas da vila não andam no eixo, e o cordão na diagonal pedia um desenho novo | F8 |
| D13 | as armas largadas da partida às pressas | a 2S cortou: o desenho das armas era do armário aberto da 1F (pedido do dono, 18/10/2026) | F8 |
| D14 | a vitrine dos blocos da 2R | não existe no dev | F8 |
| D15 | os empréstimos no metrô (o assento, o monitor, a placa) | nenhum dos três entrou | F8 |
| R1 | o portão sanfonado nas lojas e farmácias | "por tempo e cota" | F4 |
| R2 | a banca tombada e a banca na praça seca | a banca tem 5 estados, sem o tombado, e só fica na praça da vila e na rotatória | F4 |
| R3 | o degrau entre os lotes | a altura da calçada é lida pela conta pelos 3 mods | 8.20c (⚑ P25) |
| R4 | a correia nos silos e no alto-forno | mudaria a digital ("o dono decide pelas fotos") | F4 |
| R5 | a porta do paiol no chão ou torta | o desenho do bunker é das Ruínas e a porta ficava fechada | F7 |
| R6 | a cabine da polícia tombada | o dono disse "seguir como está" em 10/11 | F4 |
| R7 | a quadra no parque, para a tabela | o dono disse "o parque segue sem quadra" em 10/11 | F4 |
| R8 | o barraco do catador e a cerca caída do lixão | ficaram de fora na 4R | F4 |
| R9 | o sinal de mastro na garganta do pátio | ficou de fora na 4R | F4 |

#### F1 — Os presos do poste e os relógios (o piloto da mistura pelo cliente) · O PEDIDO COMPLETO

- **Pedido:** 2.1 (o tênis flutua: "duas linhas finas, iguais às da fiação elétrica, funcionando como cadarços"), 2.2 ("refazer para
  parecer um tênis de verdade"), 2.3 ("reduzir para uma escala coerente"), 2.9 ("os relógios de parede: variações com pequenas rachaduras
  ou quebras") e 2.8 ("alguns itens continuam inteiros"). Pela regra "nada flutuando": as outras três formas do mesmo bloco (a linha 45
  da tabela 1.1).
- **O que está errado (medido no código, 14/11/2026):**
  - **O tênis da rua da vila** é o bloco `pipa_presa`, forma 2 (`BlocosDa4R.java:113`, `:223`), posto pelo `Rua4R.pipasNosPostes`
    (`Rua4R.java:938-967`: a pipa 45%, a armação 25%, o tênis 20%, a sacola 10%). O `Rua4R.noPoste` (`:1269-1303`) acha o braço e põe a
    peça logo abaixo dele.
  - **O braço** é o `poste` deitado: uma barra de 4 × 4 px no meio do bloco (`poste.json`: de 6 a 10). A face de baixo dele fica no
    **y 22** do bloco do tênis.
  - **O modelo** (`lab/r4_obras.py:425-433`, a forma 2; o comentário em :426) supõe o apoio "do apoio de cima, o y 16". O cadarço termina
    6 px abaixo do braço, e o tênis, 3 px abaixo. A pipa e a armação vão até o z 16, e a face do poste fica no z 22; a sacola prende a alça
    no y 16. As quatro flutuam [lev-ressalvas §1.2].
  - **A forma:** cada pé é o `calcado.tenis` deitado de lado (`lab/calcado.py:122`). O comprimento de 7 px virou altura, e os cadarços
    ficam atrás dos pés, na mesma altura deles: de lado, lê como um balão. O par mede 7,5 × 7 × 4 px, mais alto que a cúpula da luminária
    vizinha (~8 × 5 px) [lev-ressalvas §1.3-1.4].
  - **Os relógios:** a face é a mesma em todos. O relógio de parede (`lab/gera_decoracao.py:1262-1266`) usa a textura das Ruínas
    `relogio_N` (o `EXTERNAS`, `:1529`). O blockstate lista só as 4 horas (`blockstates/relogio_de_parede.json`: 20 chaves, 4 modelos por
    chave), e o gasto não troca a face.
  - **⚠ A face de hoje já tem "o vidro trincado: uma rachadura clara"** (`lab/gera_texturas.py:2522-2526`: de 4 a 8 px a 40% de branco),
    e o dono mesmo assim viu "todos perfeitos". Um rachado fraco de 1 px seria quase o desenho de hoje e voltaria como ressalva.
- **O que entra:**
  1. **O tênis refeito** (a forma 2):
     - **As medidas:** cada pé com ~4,5 px de comprido, 2 de largo e 2 de alto no calcanhar; a sola de 0,5 a 1 px, clara; o cabedal na
       cor; a boca e a biqueira. O par fica com ~5 × 5 px, pendurado de 3 a 5 px abaixo do braço, nunca maior que a cúpula da luminária.
       Uma função própria (`tenis_pendurado`, ou um parâmetro de comprimento com o padrão 7), para não mudar o tênis perdido da 3I
       (`decoracao3_3i.py:1375-1376`).
     - **Os dois cadarços:** elementos de 1 × 1 px, a grossura do cabo da fiação, no cinza do cabo (~RGB 56; ⚑ P1). Cada um sai da boca de
       um pé e sobe até a face de baixo do braço (y 22); os dois se cruzam por cima dele, com o nó em y 26-27, um pé de cada lado. Eles
       ficam girados ±22,5° em volta do eixo do braço (um dos 5 ângulos aceitos: a lição o-giro-do-modelo-so-tem-cinco-angulos). A volta
       por cima do braço fica a 0,3 px das faces de lado dele (a lição duas-faces-no-mesmo-plano-piscam). O elemento que passa do bloco
       leva a UV explícita (o `uv_dentro`, `lab/uv_no_quadro.py:26`).
     - **A conferência:** na prévia ampliada, antes do jogo, o par lê como tênis, não como balão (a lição o-icone-pequeno-engana).
  2. **As outras três formas presas:**
     - a pipa (forma 0) e a armação (forma 1): a linha vai até a face do poste (z 22) e dá a volta no cano (x 5,7 a 10,3; z 21,7 a 26,3);
     - a sacola (forma 3): a alça dá a volta no braço (y 22);
     - a pipa da árvore (`Obras4R.java:945-971`, ao lado do `tronco_morto`, que é um bloco cheio): o que passa do z 16 fica escondido no
       tronco. Um modelo só serve aos dois apoios, sem estado novo.
  3. **O tênis do vão (PROPOSTA, pela coerência):** no `FiosRenderer` (`mods/ruinas/src/client/.../FiosRenderer.java:241-257`, `:283-295`),
     cada pé vira uma caixinha 3D (4,5 × 2 × 2 px), e o cadarço fica com 1 px.
  4. **As faces dos relógios** no `_relogio(hora)` (`lab/gera_texturas.py:2494`), por hora, LEGÍVEIS a 3 a 5 blocos (o contraste, o
     comprimento e a sombra ao lado da trinca, conferidos contra a foto de hoje):
     - o `relogio_N_rachado`: 2 ou 3 trincas claras e longas, ramificadas, com a linha escura ao lado, cruzando o vidro sem parecer ponteiro;
     - o `relogio_N_quebrado`: a estrela de trincas saindo de um ponto, 1 a 3 cacos faltando e o mostrador mais escuro por baixo;
     - o `relogio_N_sem_ponteiro`, opcional;
     - PROPOSTA: o inteiro perde a trinca fraca de hoje, para o contraste entre o inteiro e o rachado se ler. A face é das Ruínas: o relógio
       da estação muda junto (a foto confere).
  5. **O relógio de parede na mistura:** a lista do blockstate passa a 4 horas × as faces, com o peso, mais duas formas do mesmo volume no
     mesmo lugar:
     - o torto: girado 22,5° no prego, encostado na parede;
     - o sem vidro: a face funda com a moldura, a receita do relógio de ponto da 3I (`decoracao3_3i.py:807-848`).

     Os pesos de partida (PROPOSTA; o medido vale): INTEIRO, inteiro 50%, rachado 30%, torto 10%, quebrado 10%; GASTO, inteiro 15%,
     rachado 35%, quebrado 30%, sem vidro 20%. PROPOSTA (⚑ P4): as mesmas faces nas listas do relógio de ponto e do relógio das Ruínas (a
     estação, `PrediosDaFerrovia.java:698-700`; a torre de 4 relógios, `Monumentos.java:23`; o centro da rotatória, `Rotatoria.java:85`).
  6. **O peso na decoração:** o `lab/gera_decoracao.py` (onde escreve as listas, `:1672-1690`) ganha o peso por modelo, no molde do
     `var(m, y, peso)` do `lab/gera_mobiliario.py:93-100`, que já escreve 13 blockstates das Ruínas com `weight`.
  7. **O medidor da mistura (a versão mínima):** um teste puro novo na decoração, que serve depois à F2 e à F3.
     - Antes de escrever, conferir a regra exata no código do jogo, nada de memória: `python lab/fonte_mc.py WeightedBakedModel` e a
       semente da posição (`BlockBehaviour...getSeed`, `Mth.getSeed`).
     - Ele lê os blockstates e calcula, posição a posição, o modelo que o cliente escolhe.
     - Ele confere a faixa do inteiro em cada chave; que cada desgaste aparece ao menos uma vez na amostra (um zero é defeito); e que
       nenhum visual passa de 50% da família.
  8. **A foto certa:** o `/dd ... tenis_poste` (IrNa4R.java:66, :260) pega `estado > PIPA_ARMACAO`, que também acha a sacola (~1 vez em 3,
     pelos sorteios da Rua4R.java:952). Restringir ao `TENIS_PENDURADO` e criar o `sacola_poste`.
- **Toca:**
  - o lab (L): `r4_obras.py` (a `pipa`, `:408-439`), `calcado.py`, `gera_texturas.py`, `gera_decoracao.py`, `decoracao3_3i.py` (se a
    PROPOSTA 5 entrar) e `gera_mobiliario.py` (só a lista do relógio das Ruínas, se entrar);
  - os JSON gerados (os modelos e os blockstates das Ruínas e da decoração);
  - a base 7 (Fi): o `FiosRenderer.java`, com o comentário de `:199` corrigido ("4 × 2 px"; o código desenha 4 × 4);
  - o dev: o `IrNa4R` (o seletor) e a vitrine dos relógios.
  - **Não muda:** nenhuma conta Java de geração (o `Rua4R`, os `PostesDeLuz`); o lugar e a chance ficam.
- **Contratos:** nenhum novo. A decoração lê as faces das Ruínas pelo nome, como já faz.
- **Reaproveita / novo:**
  - reaproveita o bloco `pipa_presa` e as 5 formas, o `calcado`, a luminária pendurada (a medida certa: a haste vai até o y 22, gerada
    em `lab/gera_mobiliario.py:380`), o `PenduradosPresosTest` e o `Presos3ITest` (o molde do apoio no z 22) e a receita do relógio sem
    vidro da 3I;
  - de novo, só modelos e texturas: as faces de relógio e o torto e o sem vidro como modelos da lista. Nenhum bloco novo.
- **Provas:**
  - **O `PresosDa4RTest`**, novo, nas Ruínas, no molde do `Presos3ITest`. Nos modelos (voxels de 1/4 de px, girados): o tênis e a sacola
    encostam no plano y 22 por um elemento de 1 px ou mais; a pipa e a armação, no plano z 22; nada sobra solto. Na amostra do
    `Frente4RTest`, cada `pipa_presa` tem logo acima o braço (o poste deitado), ou o cano ao lado, ou o tronco.
  - **O `PenduradosPresosTest`** passa a ler TODOS os modelos da lista de cada pendurado. Hoje ele lê pelo nome da variante (`modelo()`,
    `:58`) e não veria o torto nem o sem vidro.
  - O medidor da mistura (o relógio); o `GiroDosModelosTest`; a conferência da UV do gerador.
  - O tempo de abrir o jogo, antes e depois (os modelos se assam ao abrir), com a máquina sozinha.
- **Regra de antes e digitais:** nenhuma digital muda. A conta e os blocos postos são os mesmos: o `Frente4RTest` segue com 90 presos e 20
  tênis em 3.347 postes (doc 08:2331), e as digitais da decoração hasheiam o `Movel`, não o modelo (InterioresTest.java:839-851). A prova é
  o build inteiro verde sem mudar nenhuma constante. PROPOSTA: o gerador ganha a chave `--sem-mistura`, que escreve os blockstates de
  antes, para as fotos de antes e de depois.
- **Fotos** (o mundo novo `teste_rn_f1`, a semente 20261003):
  - o `/dd ... tenis_poste` de perto, a 3 blocos, de baixo e do lado da rua, com a luminária no quadro (a escala);
  - a pipa, a armação e a sacola no poste (o `sacola_poste` novo) e a pipa na árvore;
  - o `/dd fios vitrine` (VitrineDosFios.java) para o tênis do vão;
  - uma vitrine dos relógios: uma grade N × N do mesmo estado, onde a mistura aparece, a 3 e a 5 blocos;
  - um escritório com a visão noturna (a lição a-foto-de-dentro-pede-a-visao-noturna);
  - o relógio da estação e o da rotatória (se a PROPOSTA entrar).
- **Riscos:**
  - a regra do sorteio do cliente escrita errada (conferir no código do jogo);
  - um elemento fora do bloco sem a UV explícita (o roxo);
  - o cadarço que pisca com o braço;
  - o tênis que ainda lê como balão (a prévia ampliada antes do jogo);
  - a trinca que não se lê de longe (a foto a 5 blocos);
  - o `lab/gera_decoracao.py` escreve todos os blockstates: a F1, a F2 e a F3 não rodam juntas;
  - a lista não muda a colisão: o torto e o sem vidro têm o mesmo volume e não baixam a peça.
- **Custo:** alvo 30 M eq, teto 40 (5 a 8 pontos), ~4 a 7 h de agente, 2 builds e 2 a 3 rodadas de fotos.
- **Pronto quando:**
  - as 4 formas estão presas (o `PresosDa4RTest`);
  - o tênis tem cara de tênis e a escala certa, na foto de perto com a luminária, e os cadarços de 1 px estão no braço;
  - os relógios estão na mistura (o medidor), com a trinca lida a 5 blocos;
  - nenhuma digital mudou, o build inteiro passou, e as fotos saíram sem cubo roxo nem "Failed to load model";
  - o doc 08, o 14 e o 18 (este, se o tênis do vão entrar) estão escritos.

  Ao integrador: a lição candidata "o apoio fino fica no meio do bloco: o pendurado encosta no apoio, não na divisa" (o poste de metal fica
  a 6 px da divisa, o de madeira a 5) [lev-ressalvas §1.6].

#### F2 — O papel
- **Pedido:** 2.4 a 2.6 e 2.8 (o papel, os livros, os cadernos, as apostilas, os envelopes, os jornais e as revistas; o rasgado, o
  triturado, o amarelado e o marrom de umidade; "alguns itens continuam inteiros").
- **Entra:**
  - **A faixa 1, onde o papel é a peça:** 24 blocos da decoração [lev-ressalvas §2.2]:
    - a papelada e a da laje, os papéis espalhados, os livros caídos, a estante de livros, o arquivo revirado;
    - os jornais (no chão, enrolado, a pilha), as revistas, o expositor de revistas, a folha presa;
    - o quadro de investigação, o porta-prontuários, a gaveta no chão, a pasta da mesa de interrogatório;
    - os desenhos de papel da mesa de escritório, do balcão e da mesa do professor;
    - as cédulas (também `carros:cedulas`), a estante de partitura, os cartões do relógio de ponto e o lixo acumulado.

    Os 4 desgastes, cada um com 2 desenhos:
    - **amarelado:** o tom puxado para (200, 180, 122), as bordas mais escuras e o foxing;
    - **marrom de umidade:** de 1 a 3 marcas d'água com a linha da maré, mais carregadas embaixo ou num canto, e as rugas;
    - **rasgado:** a máscara de recorte, reaproveitando o `linha_do_rasgo`, o `colar(rasgo=)`, os farrapos e o `desbotar` do cartaz da 3R
      (`lab/gera_rua_3r.py:147-191`);
    - **triturado:** tiras e farelos de 1 a 2 px, só do papel.

    Nas peças 3D, o desenho próprio: o livro com as folhas arrancadas em volta, a pilha com a folha de cima rasgada, a pasta aberta com as
    folhas saindo, a estante com a lombada desbotada e a prateleira de baixo mofada.
  - **A faixa 2, onde o papel é detalhe** (PROPOSTA, ⚑ P2): só o amarelado e o úmido (o saco rasgado, o lençol da maca de exame, os
    remédios, os balcões do aeroporto, as bandeirinhas, os sacos de cimento, a embalagem de comida...). O rasgado e o triturado ficam para
    a faixa 1, onde o papel se lê.
  - **Os pesos** (PROPOSTA, ⚑ P2; o medido vale): a lista do INTEIRO, com inteiro 35%, amarelado 30%, úmido 20% e rasgado 15%; a do
    GASTO, com amarelado 25%, úmido 35%, rasgado 25% e triturado 15%. Como o gasto já sobe no prédio destruído e a céu aberto, o papel
    inteiro fica entre ~10% e ~25% conforme o prédio ("é improvável que papel ou papelão sobrevivesse em bom estado").
  - **O caderno, a apostila e o envelope** (PROPOSTA, ⚑ P2): desenhos nas listas da carteira e da mesa do professor (o caderno aberto, a
    apostila grampeada), da mesa de escritório e do balcão da recepção (os envelopes).
  - **A vitrine:** o `/dd decoracao vitrine papel`, uma grade do mesmo estado.
- **Toca:** L (`lab/gera_texturas_decoracao.py`: o `papel` em :283-297, `folhas_soltas` :300-317, `resma` :320-332, `jornal` :642-656,
  `livros` :470-490; `lab/gera_decoracao.py`; os `lab/decoracao3_*.py`), os testes da decoração e o dev.
- **Reaproveita / novo:** reaproveita os desenhos de hoje, o rasgado do cartaz da 3R e o medidor da F1. De novo, ~80 a 150 modelos
  desenhados, +400 a 800 modelos-filho e 130 a 200 texturas de 16 × 16 (+20 a 35% dos modelos da decoração) [lev-ressalvas §2.5].
  Nenhum bloco novo.
- **Provas:** o medidor da mistura completo, em todas as peças de papel; o `PenduradosPresosTest` lendo as listas (a folha presa, o
  quadro, o porta-prontuários, o expositor); o giro; a prévia ampliada; o tempo de abrir o jogo, com a máquina sozinha.
- **Regra de antes e digitais:** nenhuma digital muda (só o cliente sorteia). A chave `--sem-mistura` do gerador dá o antes.
- **Riscos:** o rasgado que, a 12 px, lê como outra coisa (o ícone pequeno engana); a troca de textura global (o `papel_gasto` das mesas
  serve a muitos blocos): a troca vale por modelo, nunca pela textura; o tempo de abrir o jogo.
- **Custo:** alvo 65 M eq, teto 80 (11 a 16 pontos), ~6 a 10 h, 2 builds e 3 rodadas de fotos (o escritório, a escola, a banca, a calçada,
  a delegacia, a sala).
- **Pronto quando:** cada peça da faixa 1 tem os 4 desgastes e a faixa 2 os 2; o medidor passa (o inteiro na faixa, nenhum zero, nenhum
  visual acima de 50%); as fotos mostram a mistura sem cubo roxo; o doc 14 está escrito.

#### F3 — As caixas
- **Pedido:** 2.7 ("as caixas de papelão e qualquer tipo de caixa") e 2.8.
- **Entra:** os desgastes do mesmo volume, pela lista, conforme o material:
  - **papelão:** desbotado, úmido escurecido, rasgado e desmanchando. A caixa de papelão (os 6 desenhos), a caixa na laje, as caixas de
    arquivo; e as caixas desenhadas dentro de outros móveis, só com a troca de textura: a porta-pallet, o `ruinas:pallet` (22 modelos), a
    esteira de roletes, a pizza da embalagem, os pacotes da gôndola, das prateleiras, dos produtos no chão e do carrinho de compras;
  - **madeira:** a ripa quebrada ou faltando, apodrecida, desbotada para o cinza. A banca de caixotes, a `ruinas:banca_da_feira`, a
    `ruinas:caixa_militar`, os `ruinas:dentes_soltos`, o cunhete, o baú de pé de cama e o de brinquedos;
  - **plástico:** desbotado e rachado, com o canto faltando. Os engradados (troca por modelo: o `plastico_vermelho` serve a dezenas de
    blocos), a polionda do arquivo, a `carros:caixa_de_isopor`;
  - PROPOSTA (⚑ P3): ficam de fora a caixa de comando, o quadro elétrico e o baú de metal, que já têm o aberto e a ferrugem.

  A caixa rasgada mostra as faces de dentro, como a `d4d_caixa_aberta` (a peça aberta mostra o de dentro). A murcha e a desmanchada pela
  conta ficam de fora (⚑ P3).
- **Toca:** L (os mesmos geradores da F2, os `lab/r4_*.py` do pallet, da feira e da caixa militar, e o `gera_carros.py`, só a textura do
  isopor) e o dev.
- **Reaproveita / novo:** os desenhos de hoje; nenhum bloco novo.
- **Provas:** o medidor da mistura nas caixas e a colisão conferida (nenhuma caixa da lista baixa a altura).
- **Regra de antes e digitais:** nenhuma digital muda. Se o dono pedir a murcha pela conta: a `RegraDaF3`, a variante com a
  `alturaDaVariante` e as digitais novas.
- **Custo:** alvo 45 M eq, teto 60 (7 a 12 pontos), ~4 a 7 h, 2 builds e 2 rodadas de fotos (o mercado, o depósito, a feira, a calçada, a
  base).
- **Pronto quando:** as três famílias estão na mistura, o medidor passa, as fotos saíram e o doc 14 está escrito.

#### F4 — Os cortes das Ruínas
- **Pedido:** 1.1. Os cortes R1, R2, R4, R6, R7, R8 e R9 [lev-cortes §4.3], mais os das Ruínas que a F0 achar e, se o dono quiser (⚑ P26),
  os cortes antigos da energia. O R3, o degrau, vai para a 8.20c (⚑ P25); se o dono escolher o desenhado, ele entra aqui (+5 a 8 M eq).
- **Entra:**
  - **R1, o portão sanfonado nas lojas e nas farmácias:** a peça na fachada. Leem esse desenho a decoração (os cômodos e a porta), o lixo
    da fachada da 3I e o térreo aberto da 4D.
  - **R2, a banca:** o 6º estado, a banca tombada; e a banca na praça seca das torres (PrediosDaMetropole.java:36). A 3I lê a banca para
    os jornais (Sinalizacao.java:413).
  - **R4, a correia nos silos e no alto-forno:** o `TRECHO_DE_CORREIA` (BlocosDaMineradora.java:41) no lugar da chapa, nos `Desenhos` da
    indústria. As 6 digitais do `InterioresDaIndustriaTest` e a máscara da 3O ficam exatas na regra de antes.
  - **R6, a cabine da polícia tombada,** arrancada da base, em 5%. A cara BASE_COMUNITARIA da 4D pula a tombada.
  - **R7, a quadra no parque**, para a tabela de basquete. A base 5 e a mesa de pingue-pongue da 4D leem a quadra.
  - **R8, o barraco do catador e a cerca caída do lixão** (`Lixao4R.java`), longe do ponto da carcaça que a 4C2 lê.
  - **R9, o sinal de mastro na garganta do pátio do terminal** e nas pontas da via de carga (doc 10:824-825).
- **Toca:** Ruínas: Rc-c (as fachadas, `PrediosDaMetropole`, a praça e o parque), Rc-e (`Sinalizacao`, `Lixao4R`), Ro
  (`industria/Desenhos`), Rt (o terminal da ferrovia); L (`gera_rua_2r.py`, `r4_cidade.py`, o módulo do lixão); D (os leitores, na regra
  de antes).
- **Contratos:** os leitores da decoração ganham a regra de antes da F4 (o sanfonado, a quadra, a cabine).
- **Reaproveita / novo:** reaproveita a correia (o bloco existe), a banca, a cabine, a tabela, o barraco da `Borracharias` e o sinal da
  4R. De novo, o 6º estado da banca.
- **Provas:** a `RegraDaF4` (Ruínas e decoração), com a regra de antes exata e a prova do limite (só as fachadas, as praças, os parques,
  os lixões e os pátios dos cortes mudam); os pendurados; o medidor, em todos os lugares da lista.
- **Riscos:** o desenho que tem leitores (as lições quem-le-o-desenho-muda-junto e o-desenho-cru-tem-leitores).
- **Custo:** alvo 65 M eq, teto 80 (11 a 16 pontos), ~8 a 13 h, 3 builds e 3 a 4 rodadas de fotos.
- **Pronto quando:** os 7 cortes (e os achados) estão no jogo, com foto de cada um no mundo (ou na vitrine, quando o lugar não se acha a até
  32.000 blocos); as digitais de antes saem exatas na regra de antes; os docs 08, 10 e 15 estão escritos.

#### F5 — Os cortes do Carros e o contrato do caminhão de bombeiro
- **Pedido:** 1.1. Os cortes C1, C2, C6, C7, C8, C9 e C11 [lev-cortes §4.1]; o contrato que o D7 pede. O C5 vai para a F6 e o C10 para a
  F7.
- **Entra:**
  - **C1, o triciclo de carga do ambulante** (picolé, churros, gás): um tipo novo no fim do `TipoDeCarro`, com o modelo em `lab/veiculos/`
    e as variações, fora das categorias de rua ou com a linha dele na `Mistura` (3.0, regra 13). O lugar (a praça, o parque, a frente da
    escola, a saída do metrô) vem da planta das Ruínas, com sal próprio. O contrato é invertido: o Carros decide, e a decoração, que lê o
    Carros, desvia (como o corte 6 da 4D, Rua4D.java:39-40). É da mesma família das motos de entregador.
  - **C2, a van sem maca:** a maca vira um grupo do modelo, escondido por um bit novo (o molde é o "falta" da base 9). As vans de antes
    saem iguais.
  - **C6, os amassados do fora de estrada:** as formas novas no `lab/amassados.py`, atrás da regra (o tombado de antes exato).
  - **C7, o alforje aberto e o guidão torto da moto da polícia:** dois extras do modelo e a chance (MotosDaPolicia.java:34).
  - **C8, o patinete encostado na parede:** o chão da coluna do talude lido pela conta das Ruínas, ou só onde o lote não tem talude
    (PatinetesEncostados.java:52-53).
  - **C9, a bicicleta infantil encostada no muro:** a pose do patinete encostado (Calcada4C.java:29).
  - **C11, o caminhão-pipa raro no aterro:** o lugar no `NoAterroSanitario`, com a catraca da fonte `veiculos_raros`.
  - **O contrato do D7:** o Carros publica, por conta pura, a posição do caminhão de bombeiro da rua (o `Bombeiros4C` hoje só publica os
    sais, :43-46), no máximo 1 por metrópole.
- **Toca:** C (`TipoDeCarro`, `Bombeiros4C`, os lugares), L (`lab/veiculos/`, `lab/gera_carros.py`, `lab/amassados.py`); D (só o desvio do
  C1).
- **Provas:** a `RegraDaF5`, com a regra de antes exata; o mínimo por linha (um zero é defeito); o teto do raro; a prova do limite; a
  UV e o decalque no ar dos modelos novos; o teste do alcance (regra 13).
- **Riscos:** a memória do executor do Carros (6.144 MB, com o `forkEvery` de 40: carros/build.gradle:45-46); o sal repetido (o
  `SaisTest`).
- **Custo:** alvo 60 M eq, teto 75 (10 a 15 pontos), ~6 a 10 h, 2 a 3 builds e 3 rodadas de fotos.
- **Pronto quando:** os 7 cortes estão no jogo e nas fotos, o contrato está publicado, a prova do limite passa e o doc 09 está escrito.

#### F6 — O articulado e o ônibus de 3 partes
- **Pedido:** 1.1 (o C5) e 3.22 ("ônibus de 3 partes (o articulado atual tem 2)").
- **Entra:**
  - **Os 4 cortes do articulado** (lista.md:1131-1134): o canivete (as caixas a 20-60°, fechando a avenida: muda a colisão da Frota), a
    sanfona rasgada, a caixa de trás desengatada e a de trás tombada.
  - **A conta de 2 para N caixas:** o `Par` vira uma corrente com dois pivôs (`Articulados.java:44-75`).
  - **A caixa do meio:** um modelo novo, a frente da caixa de trás com a sanfona mais a traseira da da frente com o pivô, recombinadas no
    `_articulado.py`. O resultado tem ~27 m (150 + 143 + 143 px); os reais têm de 24 a 28 m [pesq-mobilidade §2].
  - **O tipo:** na categoria MAQUINA, como o articulado (TipoDeCarro.java:893-895), fora da `Mistura` e do `ALCANCE_DA_RUA`; a margem do
    `Articulados.perto` (`ALCANCE_DA_RUA + 12`, Articulados.java:144) cresce para caber a caixa do meio.
  - **A vitrine** do de 3 partes, inteiro e nas mesmas variações. No jogo, ele só aparece na megalópole (8.18b).
- **Toca:** C (`Articulados.java`, `TipoDeCarro`, `Frota`), L (`lab/veiculos/_articulado.py`).
- **Provas:** a `RegraDaF6` (a `RegraDa4C2` e a prova da regra de antes em ~10.000 chunks são o molde); o pivô (nada fora da pista,
  as caixas no chão); a prova do limite; o teste do alcance.
- **Riscos:** o canivete que fecha a avenida não pode pôr outro carro dentro dele.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~5 a 9 h; a textura sobe ~4,2 MB.
- **Pronto quando:** os 4 cortes estão no jogo e o de 3 partes na vitrine, com as provas e o doc 09.

#### F7 — Os cortes de contrato
- **Pedido:** 1.1. Os cortes C3, C4, D2, R5 e C10 [lev-cortes §4].
- **Entra** (a ordem dentro da frente é Ruínas → Carros → decoração):
  - **C4, o vagão ao lado do abrigo no metrô:** a conta `estacaoDoAbrigo` (decoracao/Metro3I.java:158-190) vai para as Ruínas com o mesmo
    sal e a mesma fórmula (as digitais da 3I ficam exatas). O `VagoesDoMetro` do Carros lê e acrescenta o vagão de portas abertas, depois
    de todos (a lição o-acrescimo-vem-depois-de-todos).
  - **R5, a porta do paiol no chão ou torta:** o `paiolDe(semente)` (InterioresDaBase.java:391-398) vai para as Ruínas com o mesmo sal. O
    `DesenhosDaBase.paiol` (:968) deita ou entorta a porta do arrombado.
  - **C3, a empilhadeira do dominó** (a opção a): o Carros põe a empilhadeira (o tipo existe, TipoDeCarro.java:160) nos galpões grandes,
    pela conta dele. A decoração, que lê o Carros, começa o dominó junto dela. O dominó da 3I muda atrás da regra, com a prova do limite.
  - **D2, a mina por dentro:** as Ruínas publicam o escritório e a oficina da mina como `Obra.Pronta` colocada, como a indústria
    (DesenhosDaMineradora.java:262-289). A decoração mobília com as receitas que existem (o posto de solda, o turno interrompido, o relógio
    de ponto, a bancada de laboratório, o torno). O laboratório vira uma sala dentro do escritório (PROPOSTA: a mina não tem prédio de
    laboratório). O fardo de sucata fica na oficina, e o caminhão nos cavaletes da 4C2 desvia.
  - **C10, a mesa e as cadeiras de campanha nos pertences largados da revista:** as Ruínas publicam o ponto da mesa no bloqueio (os blocos
    da 4R, o `Material.CADEIRA_DE_CAMPANHA`) e a põem; o Carros lê o ponto e põe as malas em volta.
- **Toca:** Ro (`militar/DesenhosDaBase`, a mina, `Militar4R`), Rt (o metrô), C (`VagoesDoMetro`, `Maquinas`, os pertences) e D
  (`Metro3I`, `InterioresDaBase`, `Industria3I`, a mina).
- **Provas:** a regra de antes em cada mod (`RegraDaF7`); as contas movidas provadas pela digital de antes (mesmo sal, mesma fórmula); a
  prova do limite nos três mods.
- **Riscos:** a regra de antes do Carros que vaza pelo classpath (a lição o-recurso-de-teste-vaza-pelo-classpath).
- **Custo:** alvo 65 M eq, teto 80 (11 a 16 pontos), ~8 a 13 h, 3 builds e 3 rodadas de fotos (lugares raros: a mina grande, o paiol, o
  abrigo).
- **Pronto quando:** os 5 cortes estão no jogo, com as fotos (ou a vitrine) e os docs 09, 11, 14, 16 e 20.

#### F8 — Os cortes da decoração
- **Pedido:** 1.1. Os cortes D1 e D3 a D15 [lev-cortes §4.2] e os da decoração que a F0 achar.
- **Entra:**
  - **D1:** o monitor de pedestal (de pé e tombado com a tela no chão) e o de parede (a base 2), com o lugar no saguão, no portão e na
    restituição.
  - **D3:** o varal e a lona do abrigo no metrô, pela base 7 (o `FichaDosFios.Fio` com a flecha e a grossura).
  - **D4:** o guarda-chuva a mais nas cidades da chuva ácida: as Ruínas publicam o `Rodovias.chuvaAcidaEm(x, z)` (no jogo, a tag
    `devilsden_atmosfera:chuva_acida` do bioma lida pelo id, sem depender do mod; nos testes, um falso, como o `EstilosEm`:
    Rodovias.java:152-160), e a decoração lê por ele (LixoNasRuas.java:564, 692). Hoje nada no Carros nem na decoração lê a chuva.
  - **D5:** a sacola enrolada no cano do poste, da placa e do bicicletário.
  - **D6:** a curva e o T da faixa-guia, só onde dois corredores se cruzam, nunca na porta.
  - **D7:** a mangueira na rua: do hidrante (`Sinalizacao.hidrantesPerto`, :3788) ao caminhão do contrato da F5, no máximo 1 por
    metrópole.
  - **D8:** a geladeira de vacinas como o guardado da farmácia, com o mesmo loot (o molde do guarda-volumes da 4A, Guardados.java:106-110).
  - **D9:** a embalagem de comida na cela, com sorteio próprio.
  - **D10:** o painel de botões do forno (só o modelo).
  - **D11:** o letreiro nos carrinhos ambulantes (texto livre, sem marca).
  - **D12:** as bandeirinhas na rua da vila: um cordão da base 7 de poste a poste, em qualquer direção, com a prova de nada no ar e da
    altura sobre a pista.
  - **D13:** as armas largadas da partida às pressas (o dono, 18/10/2026; lista.md:465-467): um bloco novo que reaproveita o desenho das
    armas do armário aberto da 1F, deitado no chão (de 22,5° em 22,5°).
  - **D14:** a vitrine dos blocos da 2R (dev).
  - **D15:** os empréstimos no metrô (o assento de embarque, o monitor pendurado, a placa de pictograma), na plataforma e no mezanino, com
    a prova no plano do chunk.
- **Toca:** D (`Interiores*`, `LixoNasRuas`, `Rua*`, `Guardados`, `Mobilia`), L (os geradores da decoração), Fi (`FichaDosFios`,
  `FiosRenderer`: os fios novos), Rc-p (só o `chuvaAcidaEm` no `Rodovias`) e o dev.
- **Provas:** a `RegraDaF8`; a prova do limite; os `Presos*Test` (o varal, a lona, o cordão, o monitor de parede); o medidor (a família,
  o teto e a complementaridade de cada item, em todos os lugares da lista).
- **Riscos:** o cordão na diagonal a meia altura (nada no ar); a tag da chuva sem o mod.
- **Custo:** alvo 70 M eq, teto 90 (12 a 18 pontos), ~8 a 13 h, 2 a 3 builds e 3 a 4 rodadas de fotos. A parte 2 declarada (regra 12): o
  D12 e o D15.
- **Pronto quando:** os 14 cortes estão no jogo e nas fotos, as provas e o medidor passam e os docs 14 e 18 estão escritos.

#### FA — A autoauditoria curta do fecho
- **Pedido:** 0.1 (a lógica aprovada: a autoauditoria com a revisão independente no fim). O fecho é a primeira coisa que o dono vai olhar e
  traz um mecanismo novo, a mistura pelo cliente, que o `VariedadeTest` não vê [lev-ressalvas §2.5].
- **Entra:** o medidor da mistura cheio (F1 a F3) em todas as peças de papel, nas caixas e nos relógios; o medidor das linhas dos cortes
  em TODOS os lugares da lista; os consertos que as frentes mandaram; a revisão independente só de leitura (um cético por achado), de volta
  ao mesmo agente.
- **Toca:** os testes da decoração, o dev e o que os achados pedirem.
- **Custo:** alvo 35 M eq, teto 50 (5 a 10 pontos), 1 build e 1 a 2 rodadas.
- **Pronto quando:** o medidor da mistura passa em todas as famílias, cada corte está em todos os lugares dele, e os achados da revisão
  estão resolvidos ou levados ao dono.

### 3.2 A base técnica (B1, B2a, B2b, B3, B4, B5)

Nada muda no jogo. É o que a megalópole precisa para não estourar a memória, o tempo e as digitais. São 6 frentes, de 43 a 67 pontos.

#### B1 — A memória dos testes e os guardados por bytes
- **Pedido:** nenhum item direto. É o pré-requisito da megalópole: o risco "a memória dos builds" (seção 5).
- **Entra:**
  - **Achar quem segura o mundo das Ruínas:** o heap dump, ou o histograma das classes (`jcmd GC.class_histogram`), no fork dos testes do
    Carros. O vazamento são os objetos do mundo das Ruínas presos em 16 mapas estáticos, crescendo ~150 MB por minuto num fork, com 4,2
    milhões de `Sinalizacao$Pintura` e 5,5 milhões de `Sinalizacao$Bloco` (doc 05:939-946; a autoauditoria B.8). Soltá-los no `@AfterAll`
    ou com referências fracas; baixar o executor do Carros (hoje 6.144 MB e o `forkEvery` de 40, carros/build.gradle:45-46).
  - **Os guardados com teto que esvaziam inteiros** viram LRU por BYTES, seguros entre threads (o Guava do jogo: o `CacheBuilder` com o
    `maximumWeight` e o peso do `Volume` e do mobiliado), com o orçamento escrito por guardado e a soma abaixo de um teto do heap do jogo
    (PROPOSTA; o heap se mede na 8.5g e na 8.23). Por contagem não basta: uma torre de 55 andares tem ~1,9 MB [lev-predios §1.5]. Os
    primeiros: os volumes (4.000, Rodovias.java:126), o mobiliado (1.500, estáticos, Mobiliar.java:60-64), o das sinalizações (2.000
    cidades, esvazia de uma vez: Rodovias.java:142), o da `Frota.cidade` (8.192 ruas, Frota.java:133-135) e o mapa das plantas, que não
    tem teto (Rodovias.java:116). Há ~26 guardados assim nas Ruínas, ~64 no Carros e ~8 na decoração [lev-povoados §3.3].
- **Toca:** os `build.gradle` dos testes, os guardados do Rodovias (Rc-p), da Frota (C) e do Mobiliar (D): a B1 trava as três famílias.
- **Provas:** nenhuma digital muda (o resultado é o mesmo; só a CPU e a memória mudam); o build inteiro com o executor menor; o tempo do
  build antes e depois.
- **O plano B:** se o vazamento não se achar até o teto, o executor de hoje com um `forkEvery` menor (o build mais lento, a memória
  segura), e o vazamento fica anotado como dívida.
- **Custo:** alvo 40 M eq, teto 50 (6 a 10 pontos), ~5 a 9 h, 3 a 4 builds.
- **Pronto quando:** o executor do Carros desce sem cair (ou o plano B está provado), os guardados pesam por bytes e o doc 05 está escrito.

#### B2a — O índice das plantas e a sonda
- **Entra:**
  - **O índice espacial por célula, na ordem da planta,** nos laços das Ruínas que percorrem a cidade inteira em cada chunk: o
    `trechosPerto` (Rodovias.java:441-446) e a `Construcao`, que percorre todos os prédios e chama o `Arquiteto.desabamento` em cada um
    (Construcao.java:127, :158-159). O molde é a lição o-leito-de-todas-as-ruas-estoura-o-custo, que levou a sinalização de 330,7 para
    15,6 ms.
  - **O `prediosPerto(retângulo)`** publicado pelas plantas, indexado, para os outros mods (a B2b troca os laços deles).
  - **O filtro do `trechosPerto` pela borda de cada trecho** (`t.via().borda + TALUDE + 1`), não por um alcance global: o
    `Rodovias.ALCANCE` (:65, a borda da AVENIDA mais o talude) subiria de ~16,5 para ~29,5 com a AVENIDA_5 e alargaria o filtro em todo
    chunk do mundo [lev-ruas §4.1].
  - **A sonda de custo** (só impressa nos testes; no jogo, o `/dd sonda`, com a máquina sozinha): a 1ª visita a uma metrópole medida de
    novo (era 5,4 s em 06/10/2026, doc 08:1948, antes do M4); o custo por chunk numa planta sintética de raio 1.400; e a lista das contas
    "uma vez por cidade" dos 3 mods, com o tempo de cada uma. Elas saem inteiras no primeiro pedido, dentro de um `computeIfAbsent`, com
    as outras threads esperando: a `Sinalizacao.daMetropole` (Rodovias.java:718-728), os `Bloqueios`, a `Frota.cidade`, as cenas e o bairro
    estáticos do Carros e os planos por cidade da decoração.
  - **A proposta dos números do portão** (⚑ P29), pela medida da sonda.
- **Toca:** Rc-p (`Rodovias`), Rc-c (`Construcao`, as plantas) e o dev.
- **Provas:** todas as digitais exatas; o custo impresso antes e depois.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~5 a 9 h, 2 a 3 builds.
- **Pronto quando:** os laços das Ruínas estão indexados, o `prediosPerto` está publicado, as digitais estão exatas, a 1ª visita está
  medida, a lista das contas por cidade está escrita com os tempos e o doc 08 está escrito.

#### B2b — Os laços e as contas por cidade do Carros e da decoração
- **Entra:**
  - **Os laços sobre todos os prédios** perto de cada chunk no Carros e na decoração, trocados pelo `prediosPerto` da B2a: 63 chamadas a
    `.encosta(` em 35 arquivos e de 36 a 47 laços `for (... Predio p : ...predios())` (o grep de 14/11/2026; por exemplo
    Estacionar.java:124-159, Compartilhados4C2.java:206, PatinetesEncostados.java:418). Na megalópole, com 5.700 a 8.200 prédios contra os
    979 de hoje [lev-povoados §3.3], cada laço ficaria de 6 a 8 vezes mais caro, em cada um dos 16.800 a 24.000 chunks.
  - **As contas "uma vez por cidade" dos dois mods** (a `Frota.cidade`, as cenas e o bairro estáticos do Carros, os planos por cidade da
    decoração), feitas por setor, sob demanda, ou adiantadas por um gancho, com o resultado igual.
- **Toca:** C e D (a B2b trava os dois).
- **Provas:** todas as digitais exatas; o custo por chunk na planta sintética de raio 1.400, antes e depois.
- **Custo:** alvo 50 M eq, teto 65 (8 a 13 pontos), ~6 a 10 h, 2 a 3 builds.
- **Pronto quando:** nenhum laço sobre a cidade inteira sobra nos dois mods, as digitais estão exatas e os docs 09 e 14 estão escritos.

#### B3 — A via por propriedades
- **Entra:**
  - **As propriedades da `Via`** (Povoados.java:44-73): o canteiro, as faixas por sentido, a largura da faixa, as colunas das linhas, o
    espaço do poste e o "é avenida principal".
  - **A praça e o quarteirão como propriedades da planta:** o `PlantaDaMetropole.PRACA = 26` (PlantaDaMetropole.java:63) é uma constante
    de compilação lida em ~10 arquivos das Ruínas e do Carros (`Rotatoria`, `QuedaNaMetropole`, `PlantaDoMetro`, `Sinalizacao`,
    `ObrasDaQueda`, `Frota`, `NaCalcada`, `NaColeta`, `NoPoste`, `Articulados`); a 8.4a e a 8.20b precisam dela por cidade.
  - **Os leitores:** o `Leito.faixa` lê o canteiro da via (Leito.java:77); a tabela da `Mistura`, lida pelo ordinal (Mistura.java:45-49),
    fica pronta para um lugar novo.
  - **As comparações:** as 56 com a AVENIDA, as 17 com a RODOVIA, as 7 com a RUA e as 19 constantes `Via.RODOVIA.borda`/`meiaPista`
    viram propriedades [lev-ruas §4.1], só onde o trecho é sempre a rodovia; no resto, o comportamento mudaria. Os números fixos das
    larguras que não são comparações (por exemplo Frota.java:317-322) ficam para a varredura 8.20a.
  - **A regra que fica:** as vias novas entram antes da FERROVIA, "sempre a última do enum" (Povoados.java:57).
- **Toca:** Rc-p, Rc-e e C (os casos de AVENIDA do Carros).
- **Provas:** **nenhuma geometria muda: todas as digitais ficam exatas.** É a prova da frente.
- **Riscos:** o arquivo quente (a `Sinalizacao`, a `Frota`, a `Estrada`); a troca de `Via.RODOVIA.borda` por `t.via().borda` onde `t` nem
  sempre é a rodovia.
- **Custo:** alvo 60 M eq, teto 75 (10 a 15 pontos), ~6 a 10 h, 2 builds.
- **Pronto quando:** nenhuma comparação por tipo sobra nos leitores, a praça e o quarteirão são da planta, as digitais estão exatas e o doc
  08 está escrito.

#### B4 — As máscaras do mar, das lagoas e dos rios, e a reserva dos lagos
- **Pedido:** 5.1 e 5.2 (preparar). A opção A da 2.1.
- **Entra:**
  - **A medida, sem mexer nos mods:** o `/dd biomas` (o CSV traz x, z, t, h, c, e, w: AmostraBiomas.java:56) e o `/dd povoados` num mundo
    da semente 20261003; a fração da área em cada faixa de continentalidade, a largura dos vales e o gradiente da costa.
  - **A continentalidade e a estranheza do jogo refeitas no teste:** o `lab/gera_terra.py`, que já lê o jar, escreve os parâmetros dos
    ruídos num arquivo que os testes leem (o molde do `salDoJogo`).
  - **As três contas puras nas Ruínas,** iguais no jogo e no teste: o `Mar.noMar(x, z)`, pelo limite (no jogo, pelo amostrador do clima
    que o `Rodovias` já tem, Rodovias.java:243-253); as lagoas por geometria, no molde do vulcão (~1 a cada 24 km², de raio 60 a 260
    [lev-terreno §2.3]); e o corredor dos rios (a estranheza do jogo com a máscara nova [lev-terreno §2.2]). Os planejadores NOVOS (a
    megalópole, os parques, a usina) leem as três desde o primeiro dia; a 8.1b põe o mar e o miolo das lagoas no `proibido` de todos os
    povoados do mundo novo.
  - **O teste que diz** quantos povoados caem no mar e se as origens dos roteiros caem nele (a principal é a metrópole das rodadas, em
    −2720, −4573).
  - **As fotos do mapa com o mar em 2 ou 3 limites**, para o dono escolher (⚑ P21) antes da 8.1a. O padrão é o limite que deixa a costa
    em −0,19 (a faixa do jogo [lev-terreno §1.8]); o escolhido vira uma constante com teste.
  - **A reserva dos lagos (Terra).** Os lagos da Terra não leem o `TerrenoReservado` (só a Cratera.java:39 e o EspinhoDeRocha.java:37
    leem). O Ermo de Pedra tem o `lake_lava_surface` do jogo (1 a cada 200 chunks: doc 06:71; ermo_de_pedra.json:45) e o magma radioativo
    (1 a cada 700), que "herda TODO o comportamento da lava do jogo — queima, põe fogo em volta" (MagmaToxico.java:16-17); a Floresta Morta
    tem o lago contaminado (1/100) e o radioativo (1/200); e todo bioma tem o `lake_lava_underground` e o `spring_lava`
    (lab/gera_terra.py:259-260). Num sítio de ~3.900 chunks no ermo cairiam ~20 lagos de lava e ~6 de magma (conta do crítico, sem
    medida). A B4 troca esses lugares por cópias com um filtro de posição, que confere a caixa do lago inteira numa lista nova, a
    `RESERVAS_DA_ROTA_NOVA` do `TerrenoReservado`. A lista fica vazia até a 8.4a (a megalópole) e a 9.1 (os sítios), que se registram nela
    só com a chave: o mundo de hoje fica igual, sem chave na Terra.
- **Toca:** T (o lab e os JSON dos lugares dos lagos), Rc-p (as contas novas, em arquivos novos) e o dev.
- **Provas:** as contas iguais no jogo e no teste, em pontos de amostra; nenhuma digital muda (ninguém de hoje as lê); o mundo igual com a
  lista vazia (a amostra de alturas e de fluidos, antes e depois).
- **Custo:** alvo 40 M eq, teto 50 (6 a 10 pontos), ~4 a 6 h, 1 a 2 builds e 1 rodada (o mapa).
- **Pronto quando:** o limite proposto e as fotos do mapa estão com o dono; as três contas estão provadas; a reserva dos lagos está provada
  com a lista vazia; o doc 06 está escrito.

#### B5 — A prova dos quadros por segundo (a máquina sozinha)
- **Entra:**
  - **A vitrine dos veículos** (dev) com 300, 600 e 1.000 parados, medindo os quadros por segundo e o tempo do quadro no PC do dono (a
    680M integrada). Cada veículo é desenhado sozinho a cada quadro, até 128 blocos, sem nível de detalhe (CarroRenderer.java:56-57), e
    o FPS nunca foi medido (13-os-avioes.md:1327-1329).
  - **O mesmo com um horizonte de torres de 50 andares** e com a memória das texturas: os veículos já somam 319,5 MB [lev-veiculos §1.1;
    medido em 14/11/2026].
  - **A máquina só para ela** (3.0, regra 15): sem build, sem outra instância do jogo, o render do vídeo combinado. Por isso vem depois da
    B1, numa janela livre.
  - **A saída:** o teto de veículos por chunk para a fila (8.18a) e os estacionamentos gigantes (9.6), a altura que o PC aguenta e, se o
    teto ficar abaixo do "engarrafamento de ponta a ponta" (~860 a 1.430 veículos por km de avenida 5 + 5 [lev-veiculos §3.4]), as saídas
    com o custo, para uma pergunta ao dono antes da 8.18a: menos densidade; os veículos parados e longe desenhados como modelo assado no
    chunk (1 ou 2 frentes novas no Carros); ou um mod de desempenho no pack.
- **Toca:** só o dev, e o jogo aberto.
- **Custo:** alvo 30 M eq, teto 35 (5 a 7 pontos), ~3 a 5 h, 1 build e 1 a 2 rodadas no jogo.
- **Pronto quando:** os números estão medidos e anotados nos docs 09 e 13, com o teto proposto e as saídas.

### 3.3 M8 — As megalópoles (R8, 8.1a a 8.23)

O pedido: o item 3 inteiro. São 41 frentes, de 357 a 537 pontos dos agentes. Antes delas, a R8. As peças da megalópole só entram com o
raio ≥ `RAIO_MEGA` e no mundo novo (a chave): as cidades de hoje (raio até 520) nunca passam por esses ramos, e as digitais delas ficam
exatas por construção. Dentro da megalópole, cada frente atualiza o hash de 3 megalópoles (o `HashDaMegalopole`, nascido na 8.1a, que
amostra setores e nunca desenha a cidade inteira) atrás da regra dela, para as provas das frentes de antes seguirem exatas.

#### R8 — A reserva e a lista do M8 (o integrador)
- **Entra:** os nomes (os ids, os sais, os canais, os `/dd`, os mundos `teste_rn_8*`); os ganchos nos arquivos quentes; as assinaturas
  vazias dos contratos (as zonas, as âncoras, os pontos das viaturas, o meio-fio reservado, as vagas por andar, as caras das salas, a
  altura da calçada por lote); os tipos novos no `Predio.Tipo` com a linha no `POR_NOME` (o EDIFICIO_GARAGEM, o CASSINO, o MUSEU, o
  TEATRO, o MONUMENTO, a ESTACAO_ANTIGA, o MERCADO_MUNICIPAL, o TERMINAL_RODOVIARIO); a regra da chave escrita (3.0, regra 14); o doc novo
  da megalópole; a lista do M8 em `docs/design/estudos/rota-nova/`.
- **Custo:** 25 a 50 M eq (5 a 10 pontos).

#### 8.1a — A grade, a chave e as vilas fora da franja ◇
- **Pedido:** 3.1 e 3.2 (o porte).
- **Entra:**
  - **A camada 4 do `Povoados`:** células de 10.000 × 10.000, com sal próprio, em 100% das células onde couber (⚑ P7). O raio é sorteado
    de 1.170 a 1.400 (⚑ P6).
  - **A busca:** de 16 a 32 candidatos em ordem fixa, com o centro a raio + 1.500 ou mais da borda da célula. Vale o disco inteiro (+ 577
    da região, + ~48 da mistura) longe das regiões vulcânicas (os centros do `Ferrovias.Vulcoes`), do mar e do miolo das lagoas (as
    contas da B4, com o limite da P21). A costa pode encostar: é ela que dá o porto no M10.
  - **A supressão, no construtor novo:** somem as metrópoles a menos de R + 520 + ~1.500 do centro; as vilas e as ruínas somem num raio de
    exclusão que reserva a franja (PROPOSTA: R + 1.229 + 1.000 a 1.500), medido do PONTO da vila (que anda até ~800 do meio da célula:
    Povoados.java:150-164). O `calcularNo` novo confere TODAS as metrópoles e megalópoles da janela pela distância à BORDA; o de hoje olha
    só a metrópole mais perto pelo centro (:171, :204-217) e deixaria nascer vila no anel da megalópole.
  - **O construtor novo:** o `Povoados.comMegalopoles(...)`, usado pelo `SalDosPovoados.java:23-28` no mundo da chave. O construtor de hoje
    fica igual e é o mundo SEM megalópole; isso vai escrito na doc da classe.
  - **A chave da rota nova** (3.0, regra 14): no núcleo; liga sozinha em todo mundo novo e recusa o velho; o `Rodovias` a lê ao nascer.
  - **O mundo de amostra do construtor novo** (PROPOSTA: 30 × 30 km, com 6 a 9 megalópoles), onde rodam também, parametrizados, os testes
    de invariantes de hoje: toda vila com estrada (723 de 723, doc 08:1865), nenhum sítio sobre outro, a cerca fora dos acessos, as folgas.
    Sem desenhar cidades inteiras.
  - **O resto:** o LRU do `metropoleDaCelula`, o `MapaPovoados` e o `/dd megalopole ir|contar`.
- **Toca:** Rc-p (`Povoados`, `SalDosPovoados`, `Rodovias`), N (a chave) e o dev.
- **Contratos:** a megalópole é uma metrópole de raio ≥ `RAIO_MEGA`; quem só serve à megalópole pergunta o raio; a chave é lida pelo
  `Rodovias` e passada às plantas e aos sítios.
- **Provas:**
  - o `MegalopolesTest`: a contagem por 100 km², os vulcões, o mar e as lagoas, as distâncias, o zero como defeito, e nenhuma vila nem ruína
    no anel ou na franja de nenhuma megalópole, com a prova que falha (a regra velha tem de reprovar);
  - a prova do limite: com e sem megalópoles, toda planta e todo sítio a mais de D delas sai idêntico (o molde do
    `asOutrasDezenoveFicamIguais`);
  - os invariantes de hoje no mundo de amostra;
  - a chave: o mundo velho reaberto (ela recusa), o mundo novo (ela liga) e o servidor dedicado;
  - o `HashDaMegalopole`; os testes amostram e soltam o mundo no `@AfterAll`.
- **Regra de antes e digitais:** nenhuma digital de hoje muda: os 64 arquivos de teste que fazem `new Povoados(...)` e os 20 que usam os
  mundos do `HashDeAntes` ficam no construtor de hoje [lev-povoados §4.2].
- **Riscos:** acima do raio ~1.900, o anel de fora some calado nas buscas de alcance 1 (a lição a-busca-larga-ve-so-o-meio); a chave que
  ligasse num mundo velho (a recusa é conta pura, com teste).
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos), ~6 a 9 h, 2 builds e 1 rodada (o mapa e uma vista de cima).
- **Pronto quando:** as megalópoles aparecem no mapa do mundo novo na contagem esperada, nenhuma em região vulcânica, no mar ou numa lagoa;
  nenhuma vila na franja; as digitais de hoje estão exatas; a chave está provada.

#### 8.1b — O mapa do mundo novo ◇
- **Pedido:** 5.1 (as consequências), e, conforme as respostas, 3.7 (P9), 3.11 (P10) e 4.11 (P19).
- **Entra:**
  - **O mar e o miolo das lagoas no `proibido` de TODOS os povoados do construtor novo** (as contas da B4). Os povoados de hoje que cairiam
    no mar não existem no mundo novo.
  - **A vila da costa:** as vizinhas escolhidas DEPOIS do teste do `proibido` (hoje antes: Povoados.java:245-256, :302-318), só no
    construtor novo.
  - **As ligações da megalópole** (PROPOSTA: 6 vizinhas, até ~6.000 medidos da borda; o "até 4.000 do centro" de hoje mal passa da borda
    de uma cidade de raio ~1.400 [lev-ruas §6.4]); o alcance do `trechosPerto` sobe uma célula.
  - **As cidades menores (⚑ P9):** no padrão (a vila grande), o raio das vilas grandes, se passar de 150; na alternativa, a camada da
    cidade média (o raio de ~200 a 370), com a supressão e as ligações.
  - **O vazio da usina (⚑ P19, o padrão):** a camada que reserva o lugar dela (~1 a cada 500 km², fora do mar) e tira as vilas num raio de
    2 a 3 km.
  - **A rede tronco (⚑ P10, só na alternativa):** a malha nova entre as cidades, no molde da ferrovia que liga as grandes.
  - **O mapa do mundo novo** e a origem dos roteiros conferida (a metrópole das rodadas fora do mar).
- **Toca:** Rc-p (`Povoados` no construtor novo) e o dev.
- **Provas:** nenhuma vila sem estrada no mundo novo; nenhum povoado no mar nem no miolo de uma lagoa; a contagem por porte; os invariantes
  no mundo de amostra; o `HashDaMegalopole`; a prova do limite.
- **Regra de antes e digitais:** o construtor de hoje fica intocado.
- **Custo:** alvo 50 M eq, teto 65 (8 a 13 pontos), ~6 a 9 h, 2 builds e 1 rodada (o mapa).
- **Pronto quando:** o mapa do mundo novo fica fixo (é o que todas as fotos do M8 em diante usam), com o mar, as lagoas, as ligações, os
  portes e o vazio da usina; o doc da megalópole e o 08 têm o mapa novo.

#### 8.2 — A tinta das vias
- **Pedido:** 3.10 ("tinta branca e amarela na sinalização das faixas das ruas e avenidas") e 3.8 (a vila 1 + 1, pintada).
- **Entra:**
  - **Um bloco novo de asfalto pintado,** no molde da `faixa_de_pedestre`: o próprio asfalto, nunca uma camada por cima (nada flutua, e
    duas faces no mesmo plano piscariam). O PISO (os 4 asfaltos do bioma) × a LAJE × o EIXO × a TINTA (a amarela simples, a amarela
    dupla, a branca, a retenção e a linha na beira do bloco). O desgaste em 3 desenhos, sorteados pela posição na lista com peso (o
    `gera_mobiliario.py` já faz). São ~96 estados.
  - **A linha na beira do bloco:** a divisa das faixas da avenida de hoje fica a ±3,5, na emenda de dois blocos, e só se pinta com ela
    [lev-ruas §1.1]. PROPOSTA.
  - **A `PinturaDaVia`** (conta pura): por via e por estação, as colunas das linhas e o tipo (a tracejada; a contínua na curva, na ponte e
    perto do cruzamento; a dupla; nenhuma); o desgaste em 3 graus; o amarelo que vira ocre e o branco que vira cinza. Ela é uma FUNÇÃO da
    via e da estação, sem lista guardada, no molde do `Desgaste.faixa` (Estrada.java:394): o vazamento dos testes já tem 4,2 milhões de
    `Sinalizacao$Pintura` (doc 05:939-946).
  - **A `Estrada`** escreve a tinta no lugar do asfalto, como faz com a amarela de hoje (Estrada.java:394-403). Com a LAJE, a linha não
    some mais no meio bloco. A linha para antes do cruzamento e da janela da zebra.
  - **A retenção,** pela `Sinalizacao`, numa conta à parte e com sal próprio.
  - **Onde:** no mundo novo (a chave), a rua da vila e a da metrópole, a avenida, a rodovia de hoje (com a branca de bordo) e o anel da
    rotatória, que passa a branco (⚑ P13). A vaga do estacionamento e a parada da vila ficam como estão.
- **Toca:** Rc-e (o bloco novo, `Estrada`, `Desgaste`, `Sinalizacao`, `Rotatoria`), L (`gera_mobiliario.py`) e os leitores do asfalto:
  `Mobiliario.pisoDoAsfalto` (:141-152, a zebra e a tampa), `TrilhoNaPassagem.java:46`, `ObrasDaQueda.java:335-336` e
  `ObrasDaRotatoria.java:113`.
- **Contratos:** todo leitor do asfalto aceita o bloco novo; senão a zebra e a tampa somem em silêncio onde passa a linha (a lição
  a-conta-nao-e-o-mundo).
- **Provas:** a planta não muda (as digitais ficam exatas, e a chave desligada dá o mundo sem tinta); a regra do mundo no plano do chunk (a
  zebra e a tampa continuam nos lugares delas); a contagem das linhas por via; o custo e a memória na sonda da B2a.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~5 a 8 h, 2 builds e 2 rodadas de fotos (a vila, a avenida, a rodovia, a rotatória,
  a curva, a ponte).
- **Pronto quando:** as linhas estão nas vias do mundo novo, com o desgaste variando; a zebra e a tampa ficam intactas; o doc 08 está
  escrito.

#### 8.3a — As vias novas (Ruínas)
- **Pedido:** 3.3 (a avenida de 5 faixas), 3.9 (as ruas de 2) e a base do 3.4; a faixa de ônibus (pacote da frota).
- **Entra:**
  - **As vias, antes da FERROVIA,** com as larguras da PROPOSTA [lev-ruas §6.2]: a AVENIDA_5 (5 + 5: canteiro 5, 14 de asfalto por lado,
    calçada 4: 41 blocos), a AVENIDA_3 (3 + 3: canteiro 3, 8 por lado, calçada 3: 25) e a RUA_2 (2 + 2: 15).
  - **A faixa de ônibus** na AVENIDA_5 (PROPOSTA: a faixa junto do canteiro, de cada sentido), pintada pela tinta da 8.2, com o ponto do
    biarticulado onde o reto de ~35 blocos couber [pesq-mobilidade §3, §9].
  - **O corte transversal** na `Estrada` e no `Leito`: o canteiro com as árvores mortas e, na de 5, as peças de monumento.
  - **A `Sinalizacao`** pelas propriedades: o braço do semáforo, a zebra da largura das faixas, as tampas nas colunas das faixas e as
    linhas de ônibus.
  - **A `Rotatoria`** de N faixas: o anel de 3 faixas, com a praça de ~34 a 36 (a propriedade da B3).
  - **A escada do metrô** atrás da calçada larga (PlantaDoMetro.java:78-79).
  - **As caixas das ruas da queda** (QuedaNaMetropole.java:861-864) e as colunas da tinta (a `PinturaDaVia`).
  - **A vitrine das vias** (dev): um trecho reto de cada via.
- **Toca:** Rc-p (`Povoados.Via`), Rc-e (`Estrada`, `Leito`, `Sinalizacao`, `Rotatoria`), Rt (`PlanoDoMetro`), Rc-c (`QuedaNaMetropole`)
  e o dev.
- **Provas:** nenhuma cidade de hoje usa as vias novas, e as digitais ficam exatas; os testes do corte transversal; a tinta nas colunas.
- **Custo:** alvo 60 M eq, teto 70 (10 a 14 pontos), ~7 a 11 h, 2 a 3 builds e 1 a 2 rodadas (a vitrine).
- **Pronto quando:** as 3 vias estão na vitrine, pintadas, com a faixa de ônibus; as digitais de hoje estão exatas; o doc da megalópole e
  o 08 estão escritos.

#### 8.3b — As vias novas (Carros)
- **Entra:** as posições das faixas da `Frota` para 3 + 3 e 5 + 5 (hoje fixas para 2: Frota.java:321-329), os raios do `NaRotatoria`
  (:104), os 24 casos de AVENIDA do Carros pelas propriedades e a faixa de ônibus respeitada. Assim, as fotos da 8.4a em diante já têm os
  carros nas faixas certas.
- **Toca:** C.
- **Provas:** a Frota nas faixas novas (nenhum carro fora da pista nem no canteiro); as digitais de hoje exatas.
- **Custo:** alvo 30 M eq, teto 40 (5 a 8 pontos), ~3 a 6 h, 1 a 2 builds e 1 rodada (a vitrine).
- **Pronto quando:** os carros estão nas faixas das 3 vias, na vitrine, e o doc 09 está escrito.

#### 8.4a — A planta da megalópole ◇
- **Pedido:** 3.2 (o tamanho), 3.3, 3.9 e 3.14 ("no centro").
- **Entra:**
  - **O ramo `RAIO_MEGA` da `PlantaDaMetropole`,** nos mesmos 8 passos (PlantaDaMetropole.java:178-337).
  - **O traçado:** a cruz do centro com a AVENIDA_5 (PROPOSTA: as duas avenidas principais, norte-sul e leste-oeste); a AVENIDA_3 a cada N
    linhas (PROPOSTA, ⚑ P5) e a RUA_2 no resto; o quarteirão de ~56 a 67 [lev-ruas §6.2]; a rodovia que chega termina numa avenida, não
    na primeira rua cruzada (hoje é qualquer rua: PlantaDaMetropole.java:427-455).
  - **O centro:** a praça cívica com o monumento mestre (PROPOSTA: a rotatória grande da 8.3a, com a praça de ~80 a 120, pela propriedade
    da B3).
  - **As zonas por anel:** o núcleo de arranha-céus, a coroa média e histórica, os corredores de torres ao longo das avenidas de 5, a
    transição e a periferia [pesq-centro §8].
  - **As alturas:** a trava de andares pelo teto do mundo, conferida no código do jogo (`python lab/fonte_mc.py` para o
    `getMaxBuildHeight`).
  - **O estilo por bairro:** o bioma de cada setor, não o do centro (Rodovias.java:647); o bioma troca a cada ~224 blocos (doc 06:112).
  - **Os quarteirões inteiros pela área,** não pelo raio (a fórmula 6 + raio/60: PlantaDaMetropole.java:699).
  - **O rio que cruza a franja** (o corredor da B4): a planta deixa o canal como faixa sem lotes (o leito das marginais da 8.25).
  - **A reserva do chão** da megalópole na `RESERVAS_DA_ROTA_NOVA` (a B4), só com a chave.
- **Toca:** Rc-c (`PlantaDaMetropole`), Rc-p (`Rodovias`) e o dev.
- **Contratos:** as zonas publicadas para a decoração e o Carros.
- **Provas:** o `PlantaDaMegalopoleTest`, que amostra sem desenhar a cidade inteira; o `HashDaMegalopole`; a prova do limite (as cidades
  de hoje iguais); nenhum fluido da Terra no alcance da megalópole, em qualquer ordem dos chunks (a lição
  a-feature-do-vizinho-escreve-no-chao-de-antes); nenhum bloco acima de Y 319.
- **Riscos:** a memória dos desenhos (~5 bytes por célula do `Volume`).
- **Custo:** alvo 60 M eq, teto 75 (10 a 15 pontos), ~8 a 12 h, 2 a 3 builds e 2 rodadas (de cima, as avenidas).
- **Pronto quando:** a megalópole sai inteira no mundo novo, com a hierarquia das vias, as zonas e o centro, na foto de cima; o doc da
  megalópole está escrito.

#### 8.4b — O desempenho da megalópole ◇
- **Pedido:** 3.2 (a cidade 5 vezes maior tem de caber no jogo).
- **Entra:**
  - **Menos chão cru:** a medida só nas esquinas das avenidas, interpolada no resto. Hoje são ~2,1 ms por medida, e a megalópole teria
    ~1.400 a 2.000 esquinas: ~3 a 4 s [lev-povoados §3.3].
  - **A planta adiantada numa thread** quando o jogador se aproxima (é conta pura, e sai igual).
  - **As contas por cidade das Ruínas** (a sinalização, os bloqueios) por setor ou adiantadas, pela lista da B2a.
  - **O metrô e as explosões** na escala nova.
  - **A queda de avião 1 em 20,** com o custo medido.
  - **O `CensoDaMegalopole`** para o medidor (o molde do `CensoDaParte3`).
- **Toca:** Rc-p (`Rodovias`), Rc-c (`QuedaNaMetropole`), Rt (`PlantaDoMetro`) e o dev.
- **Provas:** o `HashDaMegalopole`; a prova do limite; a 1ª visita e o custo por chunk medidos com a máquina sozinha, contra os números
  da P29.
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos), ~7 a 11 h, 2 a 3 builds e 1 a 2 rodadas.
- **Pronto quando:** a 1ª visita e o custo por chunk estão medidos e dentro dos números da P29 (ou levados ao dono); o censo está pronto; o
  doc da megalópole está escrito.

#### 8.5 — As superquadras e os bairros ◇
- **Pedido:** 3.18 a 3.20 (os lotes grandes), 3.26 (o contraste: o zoneamento) e 3.27 (o lugar do cemitério gigante).
- **Entra:**
  - **As superquadras** (quarteirões fundidos) para as âncoras: o hipermercado (80 × 120 a 120 × 160), o shopping (90 × 150), o hospital
    grande, o cassino, os museus, o teatro, a estação antiga, o mercado municipal e o terminal rodoviário [pesq-comercio §1, §2;
    pesq-o-que-mais §4-6]. O estádio e o parque urbano só se o dono aprovar a 8.25.
  - **O zoneamento social por setor, pelo texto do dono:** a elite (1 a 2 setores) perto do centro e das avenidas de 5; a classe média em
    volta; a periferia e a favela do lado OPOSTO, na borda, a quilômetros da elite; a borda com o cemitério. As proporções são PROPOSTA (⚑
    P15). PROPOSTA rara (⚑ P15): o "ponto de fronteira" (a favela colada no muro de um condomínio) em parte das megalópoles.
  - **O lugar das âncoras**, cada uma na zona dela, publicado.
  - **O rumo do cemitério gigante** num setor da borda (a 9.2b o faz).
  - **Os lotes vazios** publicados (o caminho do posto de saúde da 4R: PlantaDaMetropole.java:141-153).
- **Toca:** Rc-c (`PlantaDaMetropole`, os lotes).
- **Provas:** o `HashDaMegalopole` atrás da `RegraDa8_5`; cada âncora com lugar em toda megalópole da amostra (um zero é defeito); a
  distância entre a elite e a favela medida (o "a poucos quilômetros").
- **Custo:** alvo 65 M eq, teto 80 (10 a 16 pontos), ~6 a 10 h, 2 builds e 1 rodada (de cima).
- **Pronto quando:** as superquadras e os setores estão na planta e na foto de cima, com o contrato publicado.

#### 8.5g — O portão de desempenho (o ponto de controle)
- **Pedido:** nenhum item direto. É o portão entre a planta e as ~30 frentes de conteúdo que vêm em cima dela.
- **Entra:** a rodada no jogo com a máquina sozinha: a 1ª visita à megalópole (o tempo parado do servidor), o TPS e o FPS com a megalópole
  inteira vista de cima, o heap do jogo e o tamanho do save por km², contra os números combinados com o dono (⚑ P29). Se algum número
  passar: parar e replanejar (o raio, a planta por setor, a densidade) antes da 8.9a, com o dono. E o ponto de controle do custo (2.4).
- **Toca:** só o dev, e o jogo aberto.
- **Custo:** alvo 30 M eq, teto 40 (5 a 8 pontos), ~3 a 6 h, 1 build e 1 a 2 rodadas.
- **Pronto quando:** os números estão medidos e anotados no doc da megalópole, e o dono viu os que passaram.

#### 8.6a — A via larga das rodovias
- **Pedido:** 3.11.
- **Entra:**
  - **Os tipos (⚑ P10),** no mundo novo, no lugar onde hoje toda ligação é RODOVIA (Povoados.java:340), pela regra da malha larga (a linha
    14 da 1.1):
    - a PISTA_DUPLA: 2 + 2, com faixas de 4, o canteiro de 3 com a barreira e o acostamento de 3: 27 blocos;
    - a DUPLICADA: 3 + 3, com o canteiro e a barreira: 35 blocos;
    - a SIMPLES de hoje, a estrada vicinal [lev-ruas §6.2].
  - **A medida:** os km de cada tipo no mapa de 32 km, para o P10.
  - **O corte transversal e a ponte** com um par de pilares por pista (hoje um par a ±2,5: Estrada.java:83-87).
  - **O talude medido nas duas bordas** (com 1 em 3 de través, 15 de meia largura dão ~5 de corte: Estrada.java:422-443).
  - **A passagem de nível:** a pista dupla nunca tem uma; o trilho passa por cima ou por baixo (PROPOSTA).
  - **A defensa e a barreira:** a defensa da 3R e, no canteiro, a barreira dos bloqueios (Sinalizacao.java:113-117).
  - **O que faz parecer rodovia** (PROPOSTA, as baratas): a placa verde de direção (texto livre, nomes inventados), o marco de km e a
    branca de bordo (da 8.2). O pórtico, o pedágio, a pesagem, a passarela e o retorno ficam na 8.25.
- **Toca:** Rc-p (`Povoados` no construtor novo, `Rodovias`), Rc-e (`Estrada`, `Greide`, `Defensas`, `PassagensDaRodovia`) e Rt (a
  ferrovia: `ObrasDoTrilho.java:306`, `PlanoDaFerrovia.java:327, 333`).
- **Regra de antes e digitais:** as rodovias de hoje ficam no mundo velho e com a chave desligada; as digitais do `RodoviasDeAntesTest`
  saem exatas assim; com a chave, a prova do limite.
- **Riscos:** o greide da via larga numa encosta; o rio seco (a ponte sobre o leito largo vem na 10.2).
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** os tipos estão no mundo novo, com a ponte e o talude, e os km medidos foram ao dono; o doc das rodovias largas está
  escrito.

#### 8.6b — O que se mede da via
- **Pedido:** 3.11 (a consequência).
- **Entra:** tudo pela borda da via, não pelo número de hoje: o posto (5, PlantaDaRodovia.java:39), a borracharia (7,
  Borracharias.java:28-32) e o abrigo (4 a 7); a cerca (13,5 a 17,5, CercaDaRodovia.java:34-37), a subestação (16 a 28) e a linha (44 a
  70); as 6 junções de acesso (Pistas.java:941; Industrias.java:784; Bases.java:558; Presidios.java:611; AterrosSanitarios.java:584;
  Mineradoras.java:638); o bloqueio militar da largura da via (BloqueiosMilitares.java:99-101) e a cancela.
- **Toca:** Rc-e (`CercaDaRodovia`, `Borracharias`, `PlantaDaRodovia`) e Ro (os sítios, a energia, os bloqueios).
- **Regra de antes e digitais:** as digitais do `BloqueiosMilitaresTest` e dos sítios exatas com a chave desligada; com ela, a prova do
  limite.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 1 a 2 rodadas.
- **Pronto quando:** cada sítio, cerca, linha e bloqueio mede da borda das vias largas, nas fotos; o doc das rodovias largas está escrito.

#### 8.7 — As rodovias (Carros)
- **Pedido:** 3.11 e 3.23 (a fila e os acidentes na rodovia).
- **Entra:**
  - **A Frota nas faixas novas,** com o acostamento de 3 (hoje o lado 1,75 e o acostamento a 3,4: Frota.java:306-330).
  - **A fila de 1 a 3 faixas lado a lado** (hoje uma faixa só, em 10% dos lugares: Frota.java:306, 351), começando atrás de uma causa: o
    caminhão tombado atravessado ou o engavetamento (PROPOSTA, "a causa e o efeito").
  - **O resto da rodovia nas larguras novas:** o `NoPoste`, os pneus, o carro partido, o resgate, o carro-forte e a defensa amassada.
- **Toca:** C.
- **Provas:** a `RegraDa8_7`, com o `RodoviasDeAntesTest` (as 3 digitais: RodoviasDeAntesTest.java:53, 71, 77) exato com a chave
  desligada; a prova do limite (só as vias novas mudam); o teto de veículos por chunk da B5.
- **Custo:** alvo 70 M eq, teto 80 (12 a 16 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** a Frota está nas vias largas, com a fila larga; as provas passam e o doc 09 está escrito.

#### 8.8 — Os ônibus de estrada e os pontos
- **Pedido:** 3.12 e 3.13.
- **Entra:**
  - **O RODOVIARIO,** um modelo novo (13 a 14 m, uma porta na frente, o bagageiro com as portinholas, as janelas escuras) [pesq-vias §5],
    fora das categorias de rua ou com a linha dele na `Mistura`, e com o gancho próprio (a meia diagonal passa do `ALCANCE_DA_RUA`, e sem o
    gancho o ônibus sai cortado na divisa do chunk) (3.0, regra 13). O de excursão é uma pintura dele, de cor viva, com o nome inventado da
    agência. O de dois andares é opcional (⚑ P11).
  - **A troca no lugar** do "rodoviário" pintado na Frota da rodovia (3% dela e 4% da fila, Mistura.java:27), onde o mais comprido cabe.
  - **A baia:** nas Ruínas, o abrigo da 2R estendido a todas as pontas de cidade e ao meio do caminho. Na pista dupla, a baia de ~30
    blocos (8 de afunilamento, 14 retos, 8 de afunilamento). O contrato `pontosDeOnibus(trecho)` fica publicado.
  - **O ônibus parado na baia** (o ramo da rodovia do `noPonto`), com o bagageiro aberto mostrando as malas (a `Carga`).
  - O javadoc de `Sinalizacao.java:1946` espera a palavra do dono (D4 da 1.2); a frente parte do código (70%).
- **Toca:** C (`TipoDeCarro`, `Pinturas`, a Frota, o gancho), L (`lab/veiculos/`) e Rc-e (a baia: `Sinalizacao`).
- **Provas:** a regra de antes nas duas pontas (a chave desligada); o mínimo do ônibus na baia; a UV e o decalque; o teste do alcance.
- **Custo:** alvo 65 M eq, teto 80 (10 a 16 pontos), ~6 a 10 h, 2 a 3 builds e 2 rodadas; a textura sobe ~8,4 MB por modelo
  [lev-veiculos §3.2].
- **Pronto quando:** o rodoviário e o de excursão estão na rodovia e na baia; os pontos estão em todas as pontas; os docs 08 e 09 estão
  escritos.

#### 8.9a — A franja
- **Pedido:** 3.21 (o entorno do aeroporto) e as regras de metrópole (a linha 9 da 1.1).
- **Entra:** o trem e o terminal de carga; a indústria, a base, o presídio, o aterro, a mina e a subestação por chance (PROPOSTA: ~60 a
  80% cada, ⚑ P7), com o lugar achado medido e o mínimo no censo.
- **Toca:** Rt (`Ferrovias`) e Ro (as classes dos sítios).
- **Provas:** a prova do limite (os sítios das cidades de hoje iguais); o `HashDaMegalopole`; o censo da franja (um zero é defeito, e
  nenhuma megalópole com o mesmo anel de sítios de outra).
- **Custo:** alvo 40 M eq, teto 50 (6 a 10 pontos), ~5 a 8 h, 2 builds e 1 rodada.
- **Pronto quando:** a franja está no mundo novo, variando de megalópole para megalópole; o doc da megalópole está escrito.

#### 8.9b — O aeroporto MEGA (Ruínas) ◇
- **Pedido:** 3.21.
- **Entra:**
  - **O aeroporto MEGA,** uma classe nova acima de `RAIO_MEGA` (hoje o regional vai até o raio 505 e o internacional começa no 506:
    Aeroportos.java:50-52, 339-346):
    - o terminal de 3 andares com 2 ou 3 píeres e 28 a 34 pontes de embarque (⚑ P14), cada ponte presa no terminal e apoiada nas pernas;
    - a pista ACIMA da do internacional (832 a 992 × 45, doc 12:138): PROPOSTA 1.024 a 1.280 × 45, ou duas paralelas de 832 a 992, com o
      custo medido; a taxiway paralela e as saídas;
    - o pátio com as posições remotas e o ônibus de pátio;
    - a torre de controle (60 a 90 blocos, a cabine de vidro quebrada);
    - o terminal de cargas;
    - os bombeiros (o CCI existe), o parque de combustível (os tanques secos), os hangares e o estacionamento (o edifício-garagem da
      8.11a; sem ele, o de superfície);
    - a cerca e a perimetral [pesq-mobilidade §1].
  - **O Voronoi pesado pelo raio** quando um dos dois é megalópole (Aeroportos.java:595-603).
- **Toca:** Rt (`Aeroportos`, `PlantaDoAeroporto`, `PrediosDoAeroporto`). A decoração do terminal (o aeroporto por dentro) vem de graça.
- **Provas:** a prova do limite (os aeroportos de hoje iguais); o `HashDaMegalopole`; o mínimo das pontes; o apoio das pontes de embarque
  (a conta e a foto de perto).
- **Custo:** alvo 65 M eq, teto 75 (10 a 15 pontos), ~8 a 12 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** o MEGA está em toda megalópole onde couber, com a tabela regional × internacional × MEGA medida; o doc 12 está
  escrito.

#### 8.9c — O aeroporto MEGA (Carros)
- **Entra:** as posições, os aviões parados e os veículos de pátio, o ônibus de pátio, nas medidas do MEGA.
- **Toca:** C (`NoAeroporto`, `Aeroporto4C`, `AtendimentoDeSolo`).
- **Provas:** a regra da frente (a chave desligada dá os aeroportos de hoje); o mínimo dos aviões; o teste do alcance.
- **Custo:** alvo 30 M eq, teto 40 (5 a 8 pontos), ~4 a 6 h, 1 a 2 builds e 1 rodada.
- **Pronto quando:** o pátio do MEGA está cheio nas fotos e o doc 13 está escrito.

#### 8.10a — As torres ◇
- **Pedido:** 3.14 e 3.17 (as torres de escritório).
- **Entra:**
  - **A TORRE de 30 a ~50 andares,** com a trava do Y 319 (⚑ P12).
  - **As silhuetas** (PROPOSTA): o vidro espelhado; o déco escalonado com a coroa; o concreto aparente sobre pilotis; a curva em S; o
    pódio; as gêmeas [pesq-centro §2.1; lev-predios §3.4].
  - **Os coroamentos:** o heliponto (hoje em 30%: PrediosDaMetropole.java:175), a antena treliçada, a casa de máquinas com a caixa d'água
    seca, o letreiro de topo (texto livre, sem marca) e, rara, a piscina seca na cobertura.
  - **A torre residencial alta** (o EDIFICIO com mais de 14 andares), para os condomínios.
- **Toca:** Rc-c (`PrediosDaMetropole`, `Arquiteto`, `PlantaDaMetropole`).
- **Provas:** a trava da altura (nenhum bloco acima de Y 319); o `HashDaMegalopole` atrás da `RegraDa8_10a`; o apoio dos coroamentos.
- **Riscos:** a memória (~1,9 MB por `Volume` de 55 andares em 40 × 40 [lev-predios §1.5]); a foto de longe acima das nuvens (Y 192).
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** o horizonte da megalópole aparece na foto de longe, com as torres variando; o doc da megalópole está escrito.

#### 8.10b — O quebrado ao meio ◇
- **Pedido:** 3.14 ("variações quebradas ao meio para reforçar a destruição").
- **Entra:**
  - **O quebrado ao meio** em ~15% das torres de 30 andares ou mais (PROPOSTA, ⚑ P12): o `desabarUmLado` com a fração 1
    (Arquiteto.java:1163-1195), o monte grande na praça seca e na rua (o `Desabamento.monte`, fora do lote e nunca em outro lote) e as
    fatias da fachada deitadas sobre o entulho. PROPOSTA: o "esqueleto sem pele" e o "só a base", que o estrago já sabe fazer. Fica de
    fora o topo encostado na torre vizinha.
  - **O Balanço** passa a rodar também aqui (hoje só nos prédios da queda).
  - Ela ESTENDE a torre desabada do M3c3 (aprovada em 06/10/2026), não compete com ela [pesq-centro §11].
- **Toca:** Rc-c (`Arquiteto`, `Desabamento`, `Balanco`).
- **Provas:** uma prova automática por receita, no molde do `PenduradosPresosTest` e do `Presos3ITest`: o apoio bloco a bloco das fatias;
  o desabar e o Balanço; os leitores do `desabamento(p)` (a sinalização, a interdição, o Carros) veem o monte novo; o `HashDaMegalopole`.
- **Riscos:** as explosões só vão até 70 acima do chão; a peça que flutua (a de maior risco para a regra do dono).
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 2 rodadas (de longe e de perto).
- **Pronto quando:** as quebradas aparecem de longe e de perto, apoiadas, com as provas por receita; o doc da megalópole está escrito.

#### 8.11a — O shopping e o edifício-garagem ◇
- **Pedido:** 3.19.
- **Entra:**
  - **O SHOPPING de 4 a 6 andares,** só na megalópole: o desenho já anda por `andares` (Estabelecimentos.java:1306-1414). O terraço na laje
    tem a mureta e a escada; o lado da decoração vem na 8.16.
  - **O EDIFICIO_GARAGEM,** tipo novo no fim do enum, com a linha no `POR_NOME`: as lajes, os pilares a cada 5 ou 6, a mureta, a `VAGA`
    em todo andar e a RAMPA, uma `Peca` nova em meio bloco (a `laje_de_asfalto` de hoje). Reaproveita a guarita e a cancela; entra na
    lista do estrago de andares (Arquiteto.java:1014).
  - **O contrato das vagas por andar** para o Carros (hoje a vaga só se lê no y 0: Vagas.java:125).
- **Toca:** Rc-c (`Estabelecimentos`, `Predio`, `Peca`, `Arquiteto`).
- **Provas:** o `HashDaMegalopole` atrás da `RegraDa8_11a`; a rampa apoiada; a prova do limite (o shopping de hoje igual: o ramo só passa
  de 3 andares na megalópole).
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** o shopping e a garagem estão em toda megalópole da amostra, com a foto de cada um; o doc da megalópole está escrito.

#### 8.11b — O hipermercado
- **Pedido:** 3.18.
- **Entra:** o MERCADO num lote de 1 a 2 quarteirões (o ramo pelo tamanho), com o pé-direito de 6 a 8, 2 ou 3 entradas, 2 a 4 docas, o
  estoque maior e o estacionamento grande (Estabelecimentos.java:831-925). Inspirado no porte das redes citadas, sem nome nenhum.
- **Toca:** Rc-c (`Estabelecimentos`).
- **Provas:** o `HashDaMegalopole`; a prova do limite (o mercado de hoje igual: o ramo só passa de ~45 de lote na megalópole).
- **Custo:** alvo 40 M eq, teto 50 (6 a 10 pontos), ~5 a 7 h, 2 builds e 1 rodada.
- **Pronto quando:** o hiper está em toda megalópole da amostra, na foto; o doc da megalópole está escrito.

#### 8.12 — O hospital grande e os bairros de elite ◇
- **Pedido:** 3.20 e 3.26 (a elite).
- **Entra:**
  - **O HOSPITAL em alas** acima de 8 andares: a torre de internação de 9 a 16 andares (o corredor e os quartos de hoje), o pronto-socorro
    baixo com a marquise das ambulâncias (o contrato do `NoHospital`), o heliponto (o `Obras4R` lê o HOSPITAL) e o estacionamento ou a
    garagem. As alas mantêm o contrato que os setores da 2S e da 4S leem: o corredor de 2, o hall da escada e as 2 primeiras salas (a
    lição quem-le-o-desenho-muda-junto).
  - **O condomínio de torres:** o muro de 4 a 5, com a cerca elétrica (a concertina ou o alambrado de hoje), a portaria com a cancela
    dupla, as torres com varandas (o EDIFICIO alto da 8.10a) e o lazer (a piscina seca no azulejo do metrô, as quadras, o parquinho, o
    salão).
  - **O condomínio de mansões:** a CASA no lote grande, com 2 ou 3 andares, a piscina seca, a garagem da 4R e a quadra; as ruas internas.
  - **O heliponto residencial.**
- **Toca:** Rc-c (`Estabelecimentos`, `PrediosDaMetropole`, `Arquiteto`, `Obras4R`).
- **Provas:** o contrato dos setores (os testes da 2S e da 4S passam no hospital grande); o `HashDaMegalopole`; nada flutuando nas
  varandas.
- **Custo:** alvo 75 M eq, teto 90 (12 a 18 pontos), ~8 a 13 h, 3 builds e 2 rodadas. A parte 2 declarada (3.0, regra 12): o condomínio de
  mansões e o heliponto residencial.
- **Pronto quando:** o hospital grande e os dois condomínios estão em toda megalópole, com as fotos e os docs da megalópole e 14.

#### 8.13a — A periferia ◇
- **Pedido:** 3.26 (a periferia humilde).
- **Entra:**
  - **A casa de autoconstrução,** de 5-6 × 10-14, com 1 a 3 andares: o tijolo à mostra (o estilo TIJOLO), a laje com o ferro de espera (o
    vergalhão das Ruínas), a caixa d'água azul seca (o `Arquiteto.caixaDagua` numa cor nova), os puxadinhos apoiados, a escada externa, o
    varal, a parabólica, as fileiras geminadas sem duas iguais.
  - **O comércio de esquina:** o bar com a porta de enrolar, a igrejinha e o campinho de terra.
  - **As ruas estreitas com as escadarias** onde o chão sobe.
- **Toca:** Rc-c (`Arquiteto`, os desenhos, a planta dos bairros).
- **Provas:** o apoio de cada puxadinho e de cada laje; o medidor de repetição (a fachada sorteada por casa, nunca por bairro); o
  `HashDaMegalopole`.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 2 rodadas.
- **Pronto quando:** a periferia está em toda megalópole, nas fotos; o doc da megalópole está escrito.

#### 8.13b — A favela ◇
- **Pedido:** 3.26 (as favelas).
- **Entra:**
  - **O gerador de becos** de 1 a 2 blocos (uma planta própria, um campo de ruído); as casas empilhadas de 2 a 5 andares, com o balanço de
    no máximo 1 bloco, sempre apoiado; a colcha de cores; o "gato" de fios (a base 7: o poste curto com 6 a 20 fios ligados nas casas); as
    escadarias.
  - PROPOSTA: o córrego canalizado como vala seca desenhada pela própria planta; as lajes-ponte ficam como luxo.
  - O ponto de fronteira, só se o dono quiser (⚑ P15).
- **Toca:** Rc-c (a planta da favela, `Arquiteto`, `Borracharias` para o barraco) e Fi (o "gato").
- **Provas:** o apoio de cada balanço e de cada laje; o medidor de repetição; o custo por chunk (a favela é a mais densa em blocos); o
  FPS com a máquina sozinha.
- **Riscos:** a cara de padrão; o FPS.
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** a favela está em toda megalópole, longe da elite, nas fotos; o doc da megalópole está escrito.

#### 8.14a — O cassino e o hotel ◇
- **Pedido:** 3.15.
- **Entra:** o CASSINO (tipo novo, com a linha no `POR_NOME`): o pódio de 3 a 4 andares sem janelas, com o salão, e 1 a 2 torres de hotel
  em cima, apoiadas nele; o hotel em corredor (o molde do corredor do hospital); o letreiro com texto livre, sem marca real, inteiro ou
  caído; os temas de fachada (PROPOSTA); as caras das salas publicadas (o molde `PostosDeSaude.caraEm`, :396) para a 8.17.
- **Toca:** Rc-c (`Predio`, `Arquiteto`, os desenhos novos) e D (a linha do `POR_NOME`, com um ambiente de base até a 8.17).
- **Provas:** o grep dos `==` por tipo; o `HashDaMegalopole`; o apoio do hotel no pódio.
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** o cassino está em toda megalópole, por fora e com as salas publicadas.

#### 8.14b — O museu, o teatro, o monumento e a catedral ◇
- **Pedido:** 3.16.
- **Entra** (os tipos novos no fim do enum, com a linha no `POR_NOME`):
  - **O MUSEU:** o de vão livre (a caixa sobre 4 pilares e 2 vigas, sempre ligada ao pilar; a variação do vão cedido no meio, as duas
    metades apoiadas), o histórico com o jardim seco e o de estação (o galpão da ferrovia).
  - **O TEATRO:** o foyer, a plateia plana ou em patamares (o cômodo é por y; ver lev-predios §2.2), o palco alto com o alcance do hangar,
    o fosso seco e os camarins.
  - **O MONUMENTO:** os monumentos fora da rotatória e a praça cívica.
  - PROPOSTA: a catedral, como a IGREJA na escala da megalópole (a nave, as 2 torres, uma partida) [pesq-centro §7.1].
  - **As caras de cada sala** publicadas pelas Ruínas, para a 8.17.
- **Toca:** Rc-c (`Predio`, `Arquiteto`, os desenhos novos, `Monumentos`) e D (a linha do `POR_NOME`).
- **Provas:** o grep dos `==` por tipo; o `HashDaMegalopole`; o apoio da caixa do museu.
- **Custo:** alvo 60 M eq, teto 75 (10 a 15 pontos), ~8 a 12 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** os tipos estão em toda megalópole, por fora e com as salas publicadas; o doc da megalópole está escrito.

#### 8.14c — O centro antigo ◇
- **Pedido:** 3.16 ("o tipo de coisa que existe no centro de São Paulo e não em cidades menores"); o pacote da frota (a linha 49 da 1.1,
  ⚑ P15).
- **Entra:**
  - **A estação antiga com a torre de relógio:** a gare de 40 a 50 blocos de vão com os arcos de treliça e o vidro quebrado (a frente do
    vidro, doc 19), a torre quadrada de 40 a 50 blocos, os 4 mostradores com as faces da F1 (rachados, parados em horas diferentes), os
    trens parados; as variações: inteira, sem o topo, tombada contra o prédio ao lado (apoiada), a gare só com as nervuras
    [pesq-o-que-mais §5].
  - **O mercado municipal:** a nave de ~60 × 120, altura 14 a 18, os vitrais de vidro colorido quebrados, o mezanino, as bancas em
    fileiras; as variações: os vitrais inteiros em 1 de cada 4, o teto parcial, o mezanino desabado e apoiado [pesq-o-que-mais §6].
  - **Os prédios históricos** em núcleo denso na coroa histórica (a fachada ornamentada, 4 a 12 andares, o térreo comercial)
    [pesq-centro §7.5].
  - 0 a 1 estação e 0 a 1 mercado por megalópole (a pesquisa); os históricos em toda coroa histórica.
- **Toca:** Rc-c (os desenhos novos, `Estabelecimentos`) e Rt (os trens parados, os `PrediosDaFerrovia`).
- **Provas:** o `HashDaMegalopole`; o apoio da torre tombada e do mezanino; o medidor.
- **Custo:** alvo 60 M eq, teto 75 (10 a 15 pontos), ~8 a 12 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** o centro antigo está nas megalópoles da amostra, nas fotos; o doc da megalópole está escrito.

#### 8.14d — O terminal rodoviário ◇
- **Pedido:** 3.12 e 3.13 (os ônibus de estrada têm onde chegar); o pacote da frota (⚑ P15).
- **Entra:** o prédio de 120 a 200 blocos de comprimento, o saguão de 2 pavimentos com os balcões (o balcão do aeroporto), as passarelas e o
  mezanino, o pátio com as plataformas em dente de serra (PROPOSTA: 20 a 40), a cobertura caída em partes; 1 por megalópole
  [pesq-o-que-mais §4]. Os ônibus nas plataformas vêm na 8.19.
- **Toca:** Rc-c (os desenhos novos).
- **Provas:** o `HashDaMegalopole`; o apoio da cobertura caída; as plataformas publicadas para o Carros.
- **Custo:** alvo 45 M eq, teto 55 (7 a 11 pontos), ~6 a 9 h, 2 builds e 1 a 2 rodadas.
- **Pronto quando:** o terminal está nas megalópoles da amostra, nas fotos, com as plataformas publicadas.

#### 8.15a — A arte
- **Pedido:** 3.16 (as obras de arte) e 3.24 (as estátuas, os monumentos, os grafites e as pichações).
- **Entra:**
  - **A biblioteca de estátuas e monumentos:** PROPOSTA de 12 a 20 peças com 3 estados cada (inteira, rara; quebrada; caída), a partir dos
    6 de hoje. Os temas são escolha de design (PROPOSTA: figuras humanas, o cavalo, o abstrato, o obelisco).
  - **O grafite, a pichação e os murais:** decalques colados pelo `Volume.colar` da 3R. A pichação fica no alto, nas empenas acima do 10º
    andar e no topo das caixas d'água; o grafite, nos muros, nos tapumes e nos pilares; os murais, nas empenas. O texto é livre, sem nome
    de marca real; desbotado, uma por cima da outra. PROPOSTA de design: o traço ilegível típico da pichação.
- **Toca:** Rc-c (`Monumentos`, `Volume.colar`, `PrediosDaMetropole`) e L (os desenhos).
- **Provas:** o decalque colado na face (a lição o-decalque-no-ar); o apoio das estátuas caídas; o medidor.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 2 rodadas.
- **Pronto quando:** as estátuas, as pichações e os murais estão na megalópole, com as fotos de perto.

#### 8.15b — A rua da megalópole
- **Pedido:** 3.24 (as viaturas fixas: os pontos) e 3.25; o pacote da frota (a rua de comércio popular).
- **Entra:**
  - **As placas:** proibido estacionar, proibido parar, parada rápida, carga e descarga, embarque e desembarque, zona azul, idoso e PCD,
    somente ambulância (as placas da família de hoje, com o desgaste pela lista). Ficam na frente do hospital, do hiper e do comércio,
    nunca em todos.
  - **O chão:** o meio-fio pintado e as vagas permitidas ao longo da calçada.
  - **O estacionamento pago de cascalho:** um tipo de lote com o cascalho, a cerca, a guarita e a cancela de hoje, a placa de preço (os
    números) e as vagas marcadas por pneus enterrados ou estacas (PROPOSTA: de 5 a 10 por megalópole).
  - **A rua de comércio popular:** ruas de 8 a 10 blocos tomadas por filas de barracas 2 × 3 (as da feira, em pé, caídas, reviradas), o
    corredor central de 3; 1 a 3 por megalópole [pesq-o-que-mais §8].
  - **Os pontos das viaturas fixas** (a praça, a esquina central, a estação, o banco, o shopping, o hospital) e da base comunitária,
    publicados para o Carros.
  - **A reserva do meio-fio** (o proibido estacionar) publicada para a Frota.
- **Toca:** Rc-e (`Sinalizacao`), Rc-c (o lote novo) e L (as placas em `lab/gera_mobiliario.py`).
- **Provas:** as placas e as vagas por lote; o medidor; o `HashDaMegalopole`.
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos), ~7 a 10 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** as placas, os estacionamentos e a rua popular estão na megalópole, com as fotos; os contratos estão publicados.

#### 8.16 — Os interiores da megalópole, 1 (decoração)
- **Pedido:** 3.17 ("a torto e a rodo"), 3.18, 3.19 (o terraço), 3.20 e 3.26 (as casas).
- **Entra:**
  - **O escritório lotado:** um pós-passe nas torres E nos prédios de escritório da megalópole, com a densidade acima dos 15-40% de hoje e
    mais arquivos, caixas de arquivo, papéis, computadores, monitores e bebedouros (⚑ P12). Os andares-tipo sorteados: a planta aberta, a
    reunião, o arquivo, as baias, a diretoria; PROPOSTA (⚑ P12): o andar vazio e o desabado, raros.
  - **O hipermercado:** a linha de caixas pela largura da fachada (hoje no máximo 6: Interiores.java:561) e os setores como pedaços (a
    padaria, o açougue, o hortifrúti, as bebidas, o eletro, o bazar, a roupa, a farmácia), no molde da 4A.
  - **O shopping:** o terraço ao ar (o `case SHOPPING` no `Interiores3D.comAoAr`: as mesas, as cadeiras, o guarda-sol, as lixeiras), a
    praça de alimentação e as lojas.
  - **O hospital grande:** os setores proporcionais (um centro cirúrgico por ala, as UTIs, a maternidade com o berço e a cama).
  - **O hotel** do cassino (o quarto, o banheiro, o carrinho de limpeza, a recepção).
  - **As casas:** a elite (os apartamentos, as mansões, o lazer ao ar), a periferia e a favela (cheias: o colchão, o botijão, o fogão, a
    TV de tubo).
- **Toca:** D (`Interiores`, `Escritorio4D`, `Arranjo`, `Interiores3D`, os setores).
- **Provas:** a `RegraDa8_16`; as digitais de hoje exatas (só os prédios da megalópole mudam); o medidor pelo `CensoDaMegalopole`; o custo
  do `caminho()` no salão grande, só impresso (ele refaz a busca a cada móvel: Interiores.java:3183-3229).
- **Custo:** alvo 65 M eq, teto 80 (10 a 16 pontos), ~7 a 11 h, 2 builds e 2 a 3 rodadas (com a visão noturna).
- **Pronto quando:** os interiores estão nas fotos de dentro, o medidor passa e o doc 14 está escrito.

#### 8.17 — Os interiores da cultura e do centro antigo (decoração)
- **Pedido:** 3.15 e 3.16 (por dentro); o pacote da frota (por dentro).
- **Entra:**
  - **As peças novas, o mínimo** (~8 a 12) [lev-predios §3.4; pesq-centro §11]: o caça-níquel, a mesa de roleta, a mesa de carteado (as
    fichas como variante das cédulas), a poltrona de teatro (a fileira que emenda), a cortina de palco, o pedestal com a peça exposta, a
    vitrine de pé do museu e o quadro grande. PROPOSTA: o órgão de tubos e o vitral, para a catedral.
  - **Os cômodos:** o salão do cassino (as fileiras de caça-níqueis, as mesas, o caixa com o cofre e as cédulas, o bar com a sinuca, o palco
    com a estante de partitura); as galerias do museu (os quadros, os pedestais, as vitrines, o cordão do organizador de fila, os bancos) e
    a reserva técnica (as caixas de arquivo, a porta-pallet); o teatro (o foyer com o bar, a plateia, o palco, as coxias, o camarim com a
    bancada de espelho, a arara e o manequim).
  - **Reaproveitando:** a catedral, a estação antiga (a bilheteria, a sala de espera), o mercado municipal (as bancas, a balança, a câmara
    fria da 4S) e o terminal (os balcões, as malas, os bancos do aeroporto).
- **Toca:** D (`Mobilia` no fim, `Ambiente` com as caras novas) e L (um módulo novo do lab).
- **Provas:** os `Presos*Test`; o giro; a prévia ampliada; o medidor (as peças só nos lugares delas e em todos eles).
- **Custo:** alvo 70 M eq, teto 85 (11 a 17 pontos), ~8 a 12 h, 2 builds e 2 rodadas. A parte 2 declarada: o centro antigo e o terminal
  por dentro.
- **Pronto quando:** o cassino, o museu, o teatro e o centro antigo estão mobiliados nas fotos, e o doc 14 está escrito.

#### 8.18a — A fila de ponta a ponta e os acidentes (Carros)
- **Pedido:** 3.23 ("engarrafamentos gigantes cortando a avenida de ponta a ponta, acidentes e carros batidos").
- **Entra:**
  - **A fila de ponta a ponta na avenida de 5:** várias faixas, começando atrás de uma causa; a densidade presa no teto da B5. A conta do
    levantador dá de ~860 a 1.430 veículos por km de avenida 5 + 5 cheia de 60% a 100% [lev-veiculos §3.4].
  - **A regra de parada:** se o teto da B5 não comportar a avenida parada de ponta a ponta, a frente para, e o integrador leva ao dono as
    saídas da B5 (o desenho simplificado de longe, a densidade, a extensão), em vez de cortar.
  - PROPOSTA: os trechos mais cheios e mais vazios e a passagem do jogador (⚑ P30).
  - **Os acidentes:** o caminhão tombado atravessado em 2 ou 3 faixas, a moto caída, o engavetamento e o capotado na diagonal.
- **Toca:** C (`Frota`, `Variacoes`, `Mistura`).
- **Provas:** a `RegraDa8_18a`; a prova do limite (as cidades de hoje iguais); o teto por chunk; o FPS medido no jogo, com a máquina
  sozinha.
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** a avenida parada de ponta a ponta aparece na foto, dentro do teto de FPS (ou o dono escolheu a saída); o doc 09 está
  escrito.

#### 8.18b — As motos, o ônibus de 3 partes e os táxis (Carros)
- **Pedido:** 3.22 (no jogo) e 3.23 ("muito mais motos de entregador, com a caçamba").
- **Entra:**
  - **As motos de entregador:** a troca no lugar liga o baú nas motos da megalópole (PROPOSTA: ~40 a 60%); as motos no corredor entre as
    faixas paradas, caídas contra um carro e na frente do restaurante e do hiper.
  - **O ônibus de 3 partes** (da F6) na faixa de ônibus, parado no ponto e no engarrafamento das avenidas, onde o reto de ~35 blocos couber.
  - **Os táxis.** PROPOSTA: o guincho (1 modelo, opcional).
- **Toca:** C (`Frota`, `Articulados`, `Variacoes`, `Mistura`).
- **Provas:** a `RegraDa8_18b`; a prova do limite; o mínimo por linha.
- **Custo:** alvo 45 M eq, teto 55 (7 a 11 pontos), ~6 a 8 h, 2 builds e 2 rodadas.
- **Pronto quando:** as motos, o biarticulado e os táxis estão nas fotos da megalópole, e o doc 09 está escrito.

#### 8.19 — Os lugares da megalópole (Carros)
- **Pedido:** 3.13 (o de excursão parado), 3.19 (o estacionamento), 3.24 (as viaturas fixas), 3.25 e 3.26 (o táxi aéreo, os carros dos
  bairros).
- **Entra:**
  - **As viaturas fixas** nos pontos da 8.15b: 1 ou 2 por ponto, com a porta aberta e a moto ao lado; e a base comunitária, o
    `PECA_SHELTER` (TipoDeCarro.java:823) na cor da cidade.
  - **As vagas por andar:** o `Vagas` lê todo andar, e o `temCarros` passa a incluir os tipos novos (senão o prédio fica vazio sem erro).
  - **O estacionamento pago,** com os carros nas vagas marcadas.
  - **A frente dos prédios novos:** as regras do `NaFrente` para o hiper, o hospital grande (as ambulâncias), o cassino e a torre.
  - **O proibido estacionar** respeitado pela Frota, só na megalópole.
  - **Os ônibus de estrada parados:** o de excursão no estacionamento do shopping e do hiper [pesq-vias §5]; os rodoviários e os de
    excursão nas plataformas do terminal (8.14d).
  - **O helicóptero executivo nos helipontos:** o `HELICOPTERO` de hoje, com a pintura nova, pela conta do `Helipontos4C2`.
  - **Os carros dos bairros:** na favela, as carcaças, a carroça, a bicicleta depenada e as motos; na elite, o sedã e a picape dupla em
    tons escuros.
- **Toca:** C (`Vagas`, `NaFrente`, `Helipontos4C2`, `Pinturas`, os lugares).
- **Provas:** a `RegraDa8_19`; o mínimo por lugar; a prova do limite.
- **Custo:** alvo 65 M eq, teto 80 (11 a 16 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** os lugares estão cheios na foto (a garagem com os carros nos andares, o terminal com os ônibus) e o doc 09 está escrito.

#### 8.20a — A varredura das larguras (só leitura)
- **Pedido:** a base da 8.21a e da 8.21b.
- **Entra:** os números fixos ligados às larguras nos 3 mods, além das comparações que a B3 trocou (por exemplo, na Frota,
  Frota.java:317-322: 3,4; 1,55; 2,6; 4,4, que põem os carros e os miúdos no canteiro ou na calçada sem erro quando a via alarga). A saída
  é a lista da 8.21a e da 8.21b.
- **Como:** só leitura, no molde da F0, com os leitores no Sonnet. Nenhum build.
- **Custo:** alvo 15 M eq, teto 20 (2 a 4 pontos), ~1 a 2 h.
- **Pronto quando:** a lista dos números fixos, com o arquivo:linha e o leitor de cada um, está em `docs/design/estudos/rota-nova/`.

#### 8.20b — A cidade grande com 3 faixas (Ruínas)
- **Pedido:** 3.4, 3.5 e 3.6.
- **Entra:**
  - **A metrópole de hoje no mundo novo** (raio 380 a 520) com a AVENIDA_3 nas avenidas principais e a RUA_2 nas ruas (⚑ P5; se o dono
    escolher 1 + 1, a rua fica), o quarteirão de ~56 a 67 e os recuos.
  - **A rotatória do centro** com 3 faixas: a praça de 26 para ~34 a 36 (a propriedade da B3; PlantaDaMetropole.java:63). Os cantos e a
    escada do metrô andam junto.
  - **O que lê a planta:** o metrô, a queda (o `HASH_DOS_PLANOS` anda no mundo novo), a sinalização.
  - **A diagonal:** se o dono escolher a leitura 2 da P8, a 8.24 vem logo depois desta frente, na cidade grande.
- **Toca:** Rc-c (`PlantaDaMetropole`, `QuedaNaMetropole`), Rc-e (`Rotatoria`, `Sinalizacao`) e Rt (`PlanoDoMetro`).
- **Regra de antes e digitais:** a chave desligada dá a cidade de hoje. Todas as provas de antes rodam assim (`HashDeAntes`,
  `QuedaNaMetropoleTest`, `HidrantesTest`, `Frente3RTest`, `Frente4RTest`, `Varandas3DTest`, `PontosDeColetaTest`, `CorteDaQuedaTest`,
  `VidroNaConstrucaoTest`, `BloqueiosMilitaresTest`, `PlantaDaMineradoraTest` [lev-ruas §4.2]). Só o mundo novo muda.
- **Riscos:** as cenas e as fotos da decoração aprovada se refazem (a 8.21b).
- **Custo:** alvo 70 M eq, teto 80 (12 a 16 pontos), ~9 a 13 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** a cidade grande nova está no mundo novo, com as 3 faixas e a rotatória; as provas estão exatas com a chave
  desligada; o doc 08 está escrito.

#### 8.20c — O degrau entre os lotes (o corte R3, ⚑ P25)
- **Pedido:** 1.1 (o corte R3: "o degrau entre os lotes", lista.md:1086).
- **Entra:** o degrau de verdade (meio bloco, ou a laje) entre os lotes, nas calçadas do mundo novo: a vila, a cidade grande e a megalópole.
  A altura da calçada de cada lote vira uma conta publicada (a `CalcadaDosLotes`, :39-41), lida pela `Sinalizacao` aqui e pelo
  `LixoNasRuas` e pelo `NaCalcada` na 8.21b e na 8.21a. Se o dono escolher o desenhado, esta frente sai, e ele entra na F4.
- **Toca:** Rc-e (`CalcadaDosLotes`, `Estrada`, `Sinalizacao`).
- **Regra de antes e digitais:** a chave desligada (a calçada de antes, bloco a bloco).
- **Provas:** nada flutua nem afunda no degrau (o que pousa na calçada lê a altura nova); a prova do limite.
- **Custo:** alvo 35 M eq, teto 40 (5 a 8 pontos), ~4 a 6 h, 1 a 2 builds e 1 rodada.
- **Pronto quando:** o degrau está nas calçadas do mundo novo, na foto de perto, e o doc 08 está escrito.

#### 8.21a — A cidade grande no Carros
- **Pedido:** 3.4 a 3.6 (os veículos nas larguras novas).
- **Entra:** a Frota, o `NaRotatoria`, os `Articulados`, os `Bloqueios`, o `NaFrente`, os `Taxis` e o `NaCalcada` (o degrau) nas
  larguras novas, pela lista da 8.20a.
- **Toca:** C.
- **Provas:** a chave desligada dá todas as provas do Carros de antes; a prova do limite.
- **Custo:** alvo 60 M eq, teto 75 (10 a 15 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** a cidade grande nova está cheia, sem carro no canteiro nem na calçada, e o doc 09 está escrito.

#### 8.21b — A decoração na cidade replanejada
- **Pedido:** 3.4 a 3.6 (os móveis e a decoração aprovada nas larguras novas).
- **Entra:** no molde da autoauditoria: o medidor cheio e o censo das 314 linhas nas cidades grandes do mundo novo; as rodadas por área;
  os consertos (o `LixoNasRuas` no degrau; os números fixos da lista da 8.20a). A validação por foto que o dono aprovou não cabe em 2
  rodadas: só a autoauditoria final da decoração teve 9 rodadas e ~77 M eq (LEIA:641-646).
- **Toca:** D.
- **Provas:** a chave desligada dá todas as provas da decoração de antes; o medidor nas faixas de hoje.
- **Custo:** alvo 70 M eq, teto 80 (12 a 16 pontos), ~9 a 13 h, 2 builds e 3 a 5 rodadas.
- **Pronto quando:** as 314 linhas estão nas faixas delas na cidade nova, com as fotos por área, e o doc 14 está escrito.

#### 8.22 — As cidades menores (⚑ P9)
- **Pedido:** 3.7 ("cidades menores: novas variações com 2 faixas").
- **Entra:**
  - **O padrão, a vila grande:** variações novas das vilas maiores com a cruz 2 + 2 (a AVENIDA de hoje) na `PlantaDaVila`, só no mundo
    novo (o raio, se passar de 150, já entrou na 8.1b); as cenas da avenida de hoje servem ao Carros e à decoração.
  - **A alternativa, a cidade média:** a planta da metrópole de hoje no porte de raio ~200 a 370 (a camada na 8.1b), com as avenidas 2 + 2
    e as ruas 1 + 1; o raio já resolve (sem metrô abaixo de 465, sem aeroporto abaixo de 492, os sítios com chance menor).
- **Toca:** Rc-c (`PlantaDaVila` ou `PlantaDaMetropole` pelo porte) e o dev.
- **Provas:** a chave desligada dá as vilas de hoje; a contagem; a prova do limite; o medidor nas cidades menores.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 1 a 2 rodadas.
- **Pronto quando:** as cidades menores aparecem no mundo novo, nas fotos, e o doc 08 está escrito.

#### 8.23 — A autoauditoria do M8
- **Pedido:** 0.1 (a lógica aprovada: a autoauditoria com a revisão independente no fim).
- **Entra:**
  - **O medidor cheio** da megalópole: o `CensoDaMegalopole`, os tetos, a complementaridade e a repetição (a silhueta das torres).
  - **O medidor das 314 linhas** da decoração no mundo de amostra do construtor novo (a 8.1a), por setores e sem desenhar cidades
    inteiras, contra as faixas de hoje: a megalópole é METROPOLE (todo conteúdo "só na metrópole" roda nela) e tira vilas.
  - **Os custos no jogo,** com a máquina sozinha: a 1ª visita, o custo por chunk, a memória, o FPS e o tamanho do save por km².
  - **Os consertos** que as frentes mandaram.
  - **A revisão independente** do integrador: um workflow só de leitura, um cético por achado, de volta à mesma agente.
- **Custo:** alvo 70 M eq, teto 85 (12 a 17 pontos), mais ~5 da revisão; ~10 a 15 h, 3 builds e 2 rodadas (antes e depois). A parte 2
  declarada: os consertos que sobrarem.
- **Pronto quando:** as checagens passam, os custos estão medidos e anotados, nenhum item da lista do M8 está cortado sem o sim do dono, e
  os achados da revisão estão resolvidos.

### 3.4 M9 — As estruturas fora das cidades (R9, 9.1 a 9.10)

O pedido: o item 4 e o 3.27 (o cemitério gigante). São 12 frentes, de 116 a 178 pontos dos agentes. Toda estrutura nova é uma conta pura
de nível 9 ou acima: ela lê os níveis de baixo, e nenhum de antes a lê [lev-sitios §1.1]. E só existe no mundo novo (a chave): sem ela, o
parque de ~1 km², a usina e os cemitérios nasceriam nos saves velhos da Alpha cortados na divisa do que já estava gerado.

#### R9 — A reserva e a lista do M9 (o integrador)
- **Entra:** os nomes, os ganchos, os sais por estrutura, a lista do M9 e o doc novo dos parques, dos cemitérios e da energia nova.
- **Custo:** 15 a 25 M eq (3 a 5 pontos).

#### 9.1 — A base dos sítios novos, os lagos fora e a derivação da energia ◇
- **Pedido:** a base do 4.1, do 4.7 a 4.9, do 4.11, do 4.15 e do 4.16.
- **Entra:**
  - **A grade de 10 km dos sítios novos** (o molde da queda H2, a grade de 8.192 com 41% e 48 lugares tentados: 12:923-927), com um sal
    por estrutura. A usina usa o lugar que a 8.1b reservou (o padrão da P19).
  - **O leitor dos obstáculos** de nível 9 ou acima: os sítios de hoje, a megalópole, as torres da linha, o mar, as lagoas e os rios (a B4).
  - **A chave:** os sítios novos só existem no mundo novo.
  - **O acesso privado** com o perfil do `Greide` num trecho só dele (o `Greide.altura` serve a qualquer `Trecho`: Greide.java:151-157);
    ele não entra na lista de trechos do `Rodovias` (senão a Frota e o medidor mudam), e a junção foge das estações dos postes. O acesso
    INTEIRO se confere contra os trilhos, as linhas, as ruínas e os sítios de antes: o candidato que cruza é recusado ou ganha a passagem
    por cima. Os acessos de hoje vão de 200 a 400; o da usina iria até ~1.500, e a ferrovia (nível 1 a 2) não o vê [lev-sitios §1].
  - **Os lagos fora:** o sítio se registra na `RESERVAS_DA_ROTA_NOVA` (o filtro dos lagos da Terra, feito na B4) e no `TerrenoReservado`
    (DevilsDenRuinas.java:85-102); e troca o líquido no terreno dele, como a mina faz e como a `Terraplenagem` e o `ChaoDoAeroporto`
    tratam pelo `getFluidState`, contra o lago que vem do chunk vizinho (a lição a-feature-do-vizinho-escreve-no-chao-de-antes).
  - **Os ganchos:**
    - o passo novo no `Estrada.place`, depois do helicóptero (:146-155);
    - a `CercaDaRodovia` (:402-408), senão o arame farpado atravessa o acesso novo;
    - o `plantasDeForaPerto`, um método à parte, lido só pela `Construcao`, pelo Carros e pela decoração. Entregar pelo `plantasPerto`
      criaria o ciclo energia → parque → energia (Rodovias.java:872-912; SubestacoesDasCidades.livre :339);
    - o `sitioDaVariacao` e o `/dd ir|contar` célula a célula;
    - a linha "raras a até 512" no `Relatorio` (:86-97).
  - **A derivação:** uma classe só para a usina, a eólica, a hidrelétrica e o distrito (a "linha do distrito" que ficou de fora: 18:268-270).
    A linha vai da subestação ao ponto da rede mais perto: uma torre de hoje a até ~2.500, a torre livre da subestação da metrópole, ou a
    linha partida. Ela não grava nada no block entity das torres de antes. O `livre` de hoje fica intocado, e uma cópia o estende aos
    níveis 7, 8 e novos.
  - **A conferir:** a mineradora não está no `RedeDaRodovia.apagaNoMundo` (:246-249).
- **Toca:** Ro (a base nova, a energia), Rc-p (o `plantasDeForaPerto` no `Rodovias`), Rc-e (o `Estrada.place`, a `CercaDaRodovia`) e o dev.
- **Provas:** as digitais de hoje exatas; a cerca e as crateras mudam só onde devem, com a chave desligada dando o mundo de hoje; nenhum
  fluido da Terra no alcance de nenhum sítio novo, em qualquer ordem dos chunks; nenhum acesso cruza um trilho, uma linha ou uma ruína; o
  mundo velho reaberto não ganha sítio novo; os canais (3400 a 3999 parecem livres; conferir no `SaisTest`).
- **Custo:** alvo 65 M eq, teto 80 (11 a 16 pontos), ~7 a 11 h, 2 a 3 builds e 1 rodada.
- **Pronto quando:** a base está provada com um sítio de teste, sem lago dentro, e a derivação desenha uma linha do distrito; os docs 15 e
  18 estão escritos.

#### 9.2a — As peças exclusivas do cemitério
- **Pedido:** 4.10 ("cemitérios e parques de diversões terão decorações exclusivas, que não se reaproveitam em outros lugares").
- **Entra:** a cova rasa com a cruz (4 variações), o jazigo (8: rachado, aberto com os ossos, desabado), o vaso e as flores de plástico, a
  coroa, o anjo (6 a 8 modelos com 3 estados), o paredão de gavetas e ossários (5 danos), a capela de família (4 desenhos × 3 estados), o
  cruzeiro, o caixão, a urna, a banca de flores e o toco de vela apagado; o muro, o portão e o pórtico em 3 estados (o essencial da
  pesquisa [pesq-cemiterios §6]). Onde a variação é só de desenho, ela vai na lista com peso da F1.
- **Toca:** L (um módulo novo do lab), as Ruínas (os blocos de fora, no molde dos `BlocosDa4R`) e D (o caixão e a urna, de dentro).
- **Provas:** os `Presos*Test` (a coroa no jazigo, o vaso, o paredão); o giro; a prévia ampliada; a UV; o medidor (só nos cemitérios).
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 1 a 2 rodadas (a vitrine).
- **Pronto quando:** as peças estão na vitrine, com os estados, e o doc 14 está escrito.

#### 9.2b — Os cemitérios (os 3 portes) ◇
- **Pedido:** 3.27 e 4.7 a 4.9.
- **Entra:**
  - **Na vila,** em 15%: o pequeno e simples (30 × 50), na beira de uma via que sai da vila (o molde da subestação da vila) ou, em ~1/4, no
    quarteirão vizinho ao da igreja (o passo igual ao da feira, PlantaDaVila.java:209-213, no fim da planta), só no mundo novo (⚑ P20).
  - **Na cidade grande** (e nas cidades menores da P9), em 15%: na franja (o molde do presídio), de 120 a 250 × 100 a 200.
  - **Na megalópole,** em 100%: o gigante de 420 a 600 de lado no rumo da 8.5, com as quadras numeradas, as ruas internas, o velório, a
    administração, a capela, o paredão de gavetas e, rara, a torre vertical; a frente com os ambulantes, as barracas e as floriculturas;
    o grande estacionamento.
  - **Em todos os portes:** o muro, o portão e o pórtico da 9.2a.
  - **O que reaproveita:** a cruz de beira de estrada e a capelinha (BlocosDaRua3R.java:91, 138), a banca e a lona da feira, o carrinho
    ambulante, o velário, a IGREJA, o ESTACIONAMENTO e o escritório (a administração).
- **Toca:** Ro (o sítio novo), Rc-c (a variante da `PlantaDaVila` no mundo novo), D (o velório e a capela por dentro) e C (o estacionamento;
  PROPOSTA: a cena de Finados parada; o ônibus de excursão).
- **Provas:** a chave desligada dá a vila de hoje; o medidor (os 15% medidos; o censo); nada flutuando; o esqueleto e os ossos só nas
  covas e nas gavetas abertas; nenhum fluido no sítio.
- **Custo:** alvo 60 M eq, teto 70 (9 a 14 pontos), ~8 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** os 3 portes estão no mundo novo, com as fotos (o gigante de cima e a frente de perto); os docs 08 e 14 estão escritos.

#### 9.3 — A usina nuclear ◇ (o ponto de controle depois dela)
- **Pedido:** 4.11 a 4.13.
- **Entra:**
  - **O lugar (⚑ P19):** no padrão, o vazio que a 8.1b reservou, no meio do nada (~1 a cada 500 km²); na alternativa, a grade da 9.1, a ~1
    km das vilas e a ~3 km das cidades grandes.
  - **O núcleo** (de ~500 a 700 × 400 a 500): o domo, um cilindro de raio 18 a 22 com a cúpula (1 ou 2 reatores, PROPOSTA 40% com 2); o
    prédio da turbina; a sala de controle.
  - **As torres de resfriamento hiperbólicas,** feitas por anéis, como função por coluna (a `Obra` guarda o material em 8 bits: no máximo
    256, hoje 114). Têm 90 a 140 de altura e 6 estados: a intacta (~10%), a coroa quebrada, o rombo, a meia torre, a caída em segmentos e
    só as colunas com a bacia seca. O entulho fica no chão de cada coluna [pesq-energia §1.3].
  - **O resto:** a subestação, a derivação, o combustível usado (os cascos em grade irregular e a piscina seca com a marca do nível), a
    tomada d'água seca (uma bacia artificial até o M10), a cerca dupla com a concertina, as guaritas e as torres de vigia (da base:
    16:357-365), o estacionamento, o ônibus de turno, o acesso longo e o bloqueio no acesso.
  - **O urânio** só como decoração (os tambores e o símbolo).
- **Toca:** Ro (o sítio novo, `Material`, as obras) e C (o estacionamento, o ônibus).
- **Provas:** nada flutuando (o `Obra.suporte`; os segmentos da torre caída no chão); a altura (nada acima de Y 319); o medidor raro (o
  censo); nenhum fluido no sítio; a chave.
- **Custo:** alvo 75 M eq, teto 90 (12 a 18 pontos), ~8 a 13 h, 3 builds e 2 rodadas. A parte 2 declarada: o combustível usado e a tomada
  d'água seca.
- **Pronto quando:** a usina está no mundo novo, com as torres quebradas e caídas na foto de longe; os docs 15 e 18 estão escritos. Depois
  dela, o ponto de controle (2.4).

A antiga 9.4 (a usina por dentro) foi fundida na 9.8b, que faz todos os por dentro fora das cidades.

#### 9.5 — O parque eólico ◇
- **Pedido:** 4.15.
- **Entra:**
  - **O aglomerado:** de 8 a 25 aerogeradores em 2 a 4 fileiras tortas, nos biomas abertos, ~1 a cada 200 a 300 km² (PROPOSTA, ⚑ P19),
    com o espaçamento a ~50% do real [pesq-energia §2].
  - **A torre** em cone de 80 a 110 (PROPOSTA: 2/3 da escala real, porque o aerogerador a 1:1 chega a y ~300 [lev-sitios §5.2]), a
    nacele e o cubo.
  - **O rotor:** PARADO, num ângulo sorteado por aerogerador, como modelo estático, sem renderizador. O dono, em 14/11/2026: "Nenhuma
    turbina deve estar girando" (o P18 respondido).
  - **As 7 quebradas:** a pá partida, a pá no chão, as duas faltando, a torre dobrada, a nacele caída, a torre caída em segmentos e só a
    fundação. Tudo apoiado; a queda tem um rumo comum por parque (o vento).
  - **O resto:** as estradas de cascalho (o molde da trilha da pista de terra, 12:635), a coletora e a derivação.
- **Toca:** Ro (o sítio, as obras, a energia).
- **Provas:** o rotor não colide (como os cabos); a distância do desenho (256 a 384) e o FPS com a máquina sozinha; nada flutuando (a pá
  no chão, a nacele caída); a chave.
- **Custo:** alvo 60 M eq, teto 75 (9 a 15 pontos; sem o renderizador do rotor), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** o parque está no mundo novo, com as quebradas, e nenhuma turbina gira; o doc 18 está escrito.

#### 9.6 — O parque de diversões: o sítio, o estacionamento e o acesso ◇
- **Pedido:** 4.1, 4.2, 4.4 e 4.5.
- **Entra:**
  - **O lugar:** uma tentativa por célula de 10 km (⚑ P16), ancorado numa rodovia, como o real na Bandeirantes.
  - **O arranjo** (~1 km² ao todo): o parque de ~600 × 600 e, em volta, a entrada, o estacionamento e o acesso [pesq-parques §0].
  - **Os terraços por área temática,** cada um com o seu H e as rampas.
  - **A planta preguiçosa por pedaço:** cada brinquedo é uma obra colocada; só se calcula a que encosta no chunk. São ~4.000 chunks
    [lev-sitios §5.1].
  - **O estacionamento gigante** (~400 × 300), de 3% a 8% ocupado (o teto da B5), com os carros e os ônibus de excursão (da 8.8).
  - **A rodovia de acesso** de 4 a 6 faixas, escrita pela própria obra, e a portaria.
  - **A entrada:** o portal, as bilheterias e as catracas (a catraca da 2R).
  - **O lago seco** do parque, com o barco quebrado.
- **Toca:** Ro (o sítio, as obras) e C (o estacionamento).
- **Provas:** o espaço achado medido; a prova do limite; a 1ª visita medida com a máquina sozinha; nenhum fluido no sítio; o acesso sem
  cruzar trilho; a chave.
- **Custo:** alvo 75 M eq, teto 90 (12 a 18 pontos), ~8 a 13 h, 3 builds e 2 rodadas. A parte 2 declarada: o lago seco e a portaria.
- **Pronto quando:** o parque vazio, com a entrada, o estacionamento e o acesso, está no mundo novo; o doc novo do parque foi criado.

#### 9.7a — As montanhas-russas ◇
- **Pedido:** 4.3 ("montanhas-russas (incluindo a de madeira e a no escuro)") e 4.4.
- **Entra:** o gerador de curva com semente, em segmentos (a reta, a curva, a subida, a queda, o loop), com pilar a cada 4 a 6 blocos: a de
  madeira (um esqueleto de ~42 de altura com ~1 km de trilho), a de aço com loops e a no escuro (dentro da pirâmide do Egito, da 9.8a, ou
  de um galpão) — todas em todo parque (o padrão da linha 33), variando o traçado, o tamanho e o estado: o inteiro com desgaste (~10%), o
  com parte caída (~40%), o esqueleto (~30%) e os destroços (~20%). Tudo preso por pilar, ou caído e apoiado no chão.
- **Toca:** Ro (as obras por função de coluna e segmento).
- **Provas:** nada flutuando, conferido segmento a segmento na conta; o custo de cada brinquedo; a chave.
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** as três montanhas-russas estão nas fotos, apoiadas e destruídas.

#### 9.7b — Os outros brinquedos ◇
- **Pedido:** 4.3 (o elevador, o chapéu mexicano) e 4.4.
- **Entra:** a torre de queda livre (o "elevador", de 45 a 70 de altura; partida, com a gôndola presa no alto ou no chão); o chapéu mexicano
  (o sombrero de 21 × 21; ⚑ P16); a roda-gigante, o carrossel, o barco viking e o bate-bate; os mesmos 4 estados. São peças exclusivas do
  parque (o chapéu "não cabe em uma cidade").
- **Toca:** Ro (as obras) e L (as peças).
- **Provas:** nada flutuando (as correntes e as cadeiras penduradas presas, as caídas no chão); os `Presos*Test` nas peças; a chave.
- **Custo:** alvo 50 M eq, teto 60 (8 a 12 pontos), ~6 a 9 h, 2 builds e 2 rodadas.
- **Pronto quando:** o elevador, o chapéu e os outros brinquedos estão nas fotos, apoiados e destruídos.

#### 9.8a — As áreas temáticas ◇
- **Pedido:** 4.3 (Egito, Velho Oeste, shows, "hora do horror"), 4.4 e 4.10.
- **Entra:** o Egito (a pirâmide com a montanha no escuro, a esfinge e os obeliscos); o Velho Oeste (a rua de fachadas, com o saloon, o banco
  e o xerife); os shows (o anfiteatro e o palco); a hora do horror (o casarão, o labirinto, as lápides cenográficas de isopor e fibra, que
  são peças PRÓPRIAS do parque, nunca as exclusivas do cemitério, e os bonecos quebrados, 6 a 10 modelos com 3 estados); a área infantil
  (os balanços e os escorregadores da praça, o mini trem). Todas em todo parque (o padrão da linha 33), variando o lugar, o tamanho e o
  estado.
- **Toca:** Ro (as fachadas e os desenhos do parque) e L (as peças exclusivas do parque).
- **Provas:** nada flutuando (os `Presos*Test` nas peças; a regra do mundo no plano do chunk); o medidor (as peças só no parque); a chave.
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** as 4 áreas e a infantil estão nas fotos de fora, com as caras dos cômodos publicadas para a 9.8b.

#### 9.8b — Os por dentro fora das cidades: a usina e o parque
- **Pedido:** 4.12 (a usina: "reatores... e outros") e 4.3 (o parque por dentro).
- **Entra:**
  - **A usina:** reaproveitando os ambientes da 4A, da 2S e da 3I (o escritório, o refeitório, o vestiário, o laboratório, a sala de
    controle com o `painel_de_controle` e o `console_de_radar`), e por dentro do domo (o vaso, os geradores de vapor, a piscina de recarga
    seca). Se a sala de controle não ler como de usina: PROPOSTA de uma peça nova, o painel curvo.
  - **O parque:** as lojas, as lanchonetes e os banheiros, e o saloon, o banco e o xerife do Velho Oeste (o balcão, as garrafas, a cela),
    com as decorações de hoje e a fachada do tema.
- **Toca:** D (`Interiores`, os ambientes, as caras publicadas pela 9.3 e pela 9.8a).
- **Provas:** a `RegraDa9_8b`; os pendurados; o medidor (as peças nos lugares delas e em todos eles); as digitais de hoje exatas.
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos), ~6 a 10 h, 2 builds e 2 rodadas (com a visão noturna).
- **Pronto quando:** a usina e o parque estão mobiliados nas fotos de dentro, e o doc 14 está escrito.

#### 9.9 — O parque aquático ◇
- **Pedido:** 4.6.
- **Entra:**
  - **O lugar:** 300 × 300 (⚑ P17), no molde do parque, ancorado numa rodovia, perto de uma cidade grande ou de uma megalópole.
  - **Os toboáguas:** tubos em curva de 3 × 3 com o buraco de visão (a peça aberta mostra o de dentro), as torres de escada de 8 a 25 e de
    3 a 5 por torre.
  - **O seco:** a piscina de ondas em leque, seca, com o azulejo e a casa de máquinas aberta; o rio lento seco em anel; o balde; o lodo seco
    no fundo (o bloco do aterro, 17:123-125). Nenhum líquido: a reserva dos lagos e a troca da 9.1.
  - **O resto:** os vestiários (os armários de hoje), a cadeira de salva-vidas, as espreguiçadeiras e os guarda-sóis, a entrada e o
    estacionamento.
- **Toca:** Ro (o sítio, os toboáguas por segmento, as piscinas secas, as torres de escada), D (os vestiários) e C (o estacionamento).
- **Provas:** o apoio segmento a segmento dos toboáguas e das torres de escada (a conta); os `Presos*Test` (a cadeira de salva-vidas, os
  guarda-sóis); nenhum líquido no sítio; a chave.
- **Custo:** alvo 65 M eq, teto 80 (10 a 16 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** o parque aquático seco está no mundo novo, com as fotos, e o doc do parque está escrito.

#### 9.10 — A autoauditoria do M9
- **Entra:** o censo do mundo inteiro (os parques, as usinas, as eólicas, os cemitérios); a linha das raras no `Relatorio` (o teto de 2
  parques por caminhada, como o da pista [lev-sitios §6.3]); os custos no jogo, com a máquina sozinha; os consertos; a revisão independente;
  nenhum item da lista do M9 cortado sem o sim do dono.
- **Custo:** alvo 60 M eq, teto 75 (9 a 15 pontos), mais ~5 da revisão; 2 builds e 2 rodadas.
- **Pronto quando:** as checagens passam, os custos estão anotados e os achados resolvidos.

### 3.5 M10 — As águas secas e os portos (R10, 10.1 a 10.10)

O pedido: o item 5 e o 4.16 (a hidrelétrica). São 13 frentes, de 113 a 175 pontos dos agentes. Nos testes, o padrão "sem águas" mantém as
digitais de hoje [lev-terreno §3.4]. O mapa do mundo novo já nasceu sem povoados no mar e nas lagoas (a 8.1b).

#### R10 — A reserva e a lista do M10 (o integrador)
- **Entra:** os nomes, os ganchos, a lista do M10 e o doc novo das águas secas.
- **Custo:** 15 a 25 M eq (3 a 5 pontos).

#### 10.1 — O relevo das águas (Terra) ◇
- **Pedido:** 5.1 e 5.2; a base do 4.16 (a garganta).
- **Entra:**
  - **O oceano:** um termo novo D(c), somado por fora no `offset.json` (uma spline sobre a continentalidade do jogo, que vale 0,0 exato na
    terra firme: a terra fica bit a bit igual). A plataforma, o talude e o fundo de 30 a 45 blocos abaixo da costa (⚑ P21), mais as fossas.
    O limite é o que o dono escolheu pelas fotos da B4.
  - **Os rios e os riachos:** a spline nos picos e vales do jogo, vezes a máscara de ruído novo (`devilsden_terra:rios`) da B4. A várzea,
    as margens e o canal; o rio fundo, raso, ou que some e volta; o riacho de 4 a 8 blocos pela densidade.
  - **A garganta:** a fundura do rio cresce onde o chão em volta é alto (no ermo e nas serras), para a hidrelétrica ter vales de 20 blocos
    ou mais [lev-terreno §4.3; lev-sitios §2.5].
  - **As lagoas secas** pela geometria da B4: ~1 a cada 24 km², de raio 60 a 260.
  - **O bioma Fundo do Oceano** dentro dos 40% do Leito (⚑ P21), SEM o `spring_lava` e sem os lagos de lava: a `fonte_de_biomas`, o
    `calibrar`, o `analisa_biomas.py`, a regra de superfície, o `Cores.java`, as tags `tem_estradas` (DevilsDenRuinas.java:77-78) e as 7
    da Atmosfera, a neblina e o céu.
  - **A paleta:** a areia, o cascalho, a lama seca, a crosta de sal, o coral MORTO do jogo, a alga seca e a rocha no talude.
  - **Água nenhuma:** nenhum termo usa o nível do mar nem o fluido.
  - **O mundo velho (⚑ P32):** o relevo é JSON do roteador de ruído e vale para todo mundo que carrega o mod; a Terra não lê as Ruínas. O
    padrão: os termos novos numa função de densidade Java na Terra (o molde da `DensidadeVulcao`), ligada pela chave da rota nova (no
    núcleo), fixada antes do primeiro chunk, com a prova num mundo velho reaberto (sem o paredão do talude na emenda). A alternativa: o
    relevo novo para todos, com "mundo novo obrigatório" no texto da versão da CurseForge.
- **Toca:** T (`lab/gera_terra.py`, a classe de densidade da lagoa e a dos termos novos), N (lê a chave), as tags das Ruínas e da
  Atmosfera e o dev.
- **Provas:** 0 água no `/dd mapa` (o campo `fluidos`); nenhuma lava nem fonte de lava exposta ao céu no fundo e nos leitos (a amostra de
  fluidos); a terra firme igual FORA dos corredores dos rios e das lagoas (a amostra de alturas, pela máscara e pela geometria), e dentro
  deles a fundura medida e o zero de água; nenhuma digital muda; o mundo velho reaberto, sem emenda.
- **Riscos:** a lava exposta pelo fundo mais fundo (gera_terra.py:259-260); o rio de menos de 4 blocos não sai pela densidade.
- **Custo:** alvo 70 M eq, teto 85 (11 a 17 pontos), ~7 a 12 h, 2 builds e 2 rodadas (o mapa, a costa, o rio, a garganta, a lagoa). A
  parte 2 declarada: a paleta e as tags da Atmosfera.
- **Pronto quando:** o mundo novo tem o mar, os rios, as gargantas e as lagoas secos, nas fotos, com 0 água e nenhuma lava exposta; o doc
  06 está escrito.

#### 10.2 — Os planejadores sabem da água (1): as rodovias, a ponte e a ferrovia
- **Pedido:** 5.1 (as consequências).
- **Entra:**
  - **A rodovia que cruzaria o mar** some (⚑ P22). O mapa do mundo novo (a 8.1b) já não liga povoados pelo mar; esta frente confere as
    ligações longas e os acessos.
  - **A ponte sobre o leito largo** do rio seco e da lagoa (hoje o greide só faz ponte no vale de até 32 blocos: doc 08:77-79).
  - **A ferrovia,** com o mar e as lagoas como obstáculos.
- **Toca:** Rc-p (`Rodovias`), Rc-e (`Greide`, `Estrada`: a ponte) e Rt (`Ferrovias`).
- **Provas:** o "sem águas" em todas as provas de antes; os testes com o mar refeito (o molde do `salDoJogo`); nenhuma rodovia nem trilho no
  mar no mundo novo; a ponte apoiada (os pilares até o fundo do leito).
- **Regra de antes e digitais:** as digitais de hoje exatas com o "sem águas" e a chave desligada.
- **Custo:** alvo 50 M eq, teto 60 (7 a 12 pontos), ~6 a 9 h, 2 builds e 1 rodada.
- **Pronto quando:** o mapa do mundo novo mostra as rodovias e os trilhos longe do mar, com as pontes nos leitos largos.

#### 10.3 — Os planejadores sabem da água (2): os sítios, os roteiros e as medidas
- **Entra:**
  - **Os 22 sítios** que olham o vulcão, conferidos um a um, com o mar (a queda no fundo seco fica: é coerente).
  - **As reservas** do `TerrenoReservado` para as obras da costa: a cratera e o espinho do Leito passam ao chunk vizinho e ficariam voando
    sobre a obra.
  - **O mapa novo do mundo** e os roteiros com as origens novas.
  - **As medidas dos docs** refeitas: 12 metrópoles, 164 vilas e 381,7 km de rodovia em 32 × 32 km (doc 08:1876-1877) viram história.
- **Toca:** Ro (os sítios de nível 1 a 8), o `TerrenoReservado`, o dev (os roteiros) e os docs.
- **Provas:** nenhum núcleo de sítio no mar (a prova no plano do chunk); nenhuma cratera nem espinho sobre uma obra da costa; os roteiros
  rodam no mundo novo ("[roteiro] criando o mundo"); o "sem águas" nas provas de antes.
- **Regra de antes e digitais:** as digitais de hoje exatas.
- **Custo:** alvo 55 M eq, teto 65 (8 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** os sítios estão provados, os roteiros rodam no mundo novo e os docs 05, 06 e 08 têm as medidas novas.

#### 10.4a — A cidade costeira e o porto ◇
- **Pedido:** 5.5.
- **Entra:**
  - **A costa:** a cidade grande ou a megalópole é costeira quando o mar fica a até raio + 300 de algum lado (32 rumos em 4 distâncias).
  - **O terminal portuário** fora do círculo, do lado do mar (o molde do terminal de carga da ferrovia).
  - **O cais:** a parede de concreto até o fundo, com a marca d'água; o canal dragado de 12 a 15 blocos; a reserva do chão.
  - **O pátio:** o bloco `conteiner` e as pilhas do terminal, com o pórtico de pátio (PrediosDaFerrovia.java:582-630) nas medidas do RTG.
  - **O resto:** os cabeços, as defensas presas por corrente, os trilhos e os armazéns; o farol e o quebra-mar (essenciais [pesq-aguas
    §10]).
- **Toca:** Ro (o sítio portuário novo, a obra do cais) e Rt (o pátio: o pórtico).
- **Provas:** o cais até o fundo (cada coluna no chão); as defensas presas (os `Presos*Test`); a reserva do chão; a prova do limite (as
  cidades não costeiras iguais); a chave.
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** o porto está numa cidade costeira do mundo novo, com o cais, o pátio, o farol e o quebra-mar nas fotos.

#### 10.4b — O portêiner ◇
- **Pedido:** 5.5 ("o guindaste metálico que movimenta containers").
- **Entra:** o portêiner, estrutura nova das Ruínas, por função de coluna: o portal de 30 de largura, de 40 a 60 de altura, com a lança de 60
  a 75; ~80 a 90 com a lança levantada, presa pelos tirantes. Em 3 modelos e estados variados (inteiro, a lança caída e apoiada, tombado);
  de 2 a 12 por cais, em espaçamento irregular [pesq-aguas §6.1]. Não é o pórtico de pátio de hoje (12 a 16 de altura) [lev-veiculos].
- **Toca:** Ro (a obra do portêiner).
- **Provas:** o apoio da lança e dos tirantes segmento a segmento (a conta); a altura (nada acima de Y 319); a foto de perto e de longe; a
  chave.
- **Custo:** alvo 45 M eq, teto 55 (7 a 11 pontos), ~6 a 9 h, 2 builds e 2 rodadas.
- **Pronto quando:** os portêineres estão nos cais, apoiados, nas fotos.

#### 10.5 — Os contêineres e os caminhões
- **Pedido:** 5.4.
- **Entra:**
  - **A fase barata:** o `CAMINHAO_ABERTO` com o contêiner de 20 pés.
  - **O cavalo e a carreta:** o `CAVALO_MECANICO` (a cabine do `_caminhao.py`) e a `CARRETA_PORTA_CONTEINER`, ligados pelo pino na conta
    de N caixas da F6, fora das categorias de rua ou com a linha na `Mistura` (3.0, regra 13). As poses: o reto, o canivete, o desengatado
    nos pés, o cavalo sozinho, o tombado com o contêiner caído e aberto.
  - **A carga** dentro do contêiner aberto (as caixas da F3, os pallets, os pneus).
  - **Os lugares:** a fila do portão, debaixo do guindaste, o pátio, as docas (o lugar DOCA existe) e a rodovia de acesso.
  - **A escala do contêiner** (⚑ P23).
- **Toca:** C (`TipoDeCarro`, os lugares) e L (`lab/veiculos/`).
- **Provas:** a `RegraDa10_5`; o pino (nada fora da pista; as caixas no chão); o mínimo por lugar; a UV e o decalque; o teste do alcance; a
  prova do limite (só o porto e a rodovia de acesso mudam).
- **Custo:** alvo 60 M eq, teto 70 (10 a 14 pontos), ~7 a 10 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** as carretas estão no porto e na rodovia de acesso, nas fotos; o doc 09 está escrito.

#### 10.6a — O assento dos barcos no fundo seco ◇
- **Pedido:** 5.3 (a base: onde os barcos ficam).
- **Entra:** um sítio com o assento planejado pelas Ruínas (o molde da queda de avião, que pediu 4 revisões: 13-os-avioes.md:656-845): o
  chão do leito (do rio, da lagoa e do mar) planejado sob o casco; a marina seca com os cavaletes, os píeres no chão, o porto pesqueiro; os
  lugares publicados para o Carros.
- **Toca:** Ro (o sítio dos barcos).
- **Provas:** o casco tocando o chão nos pontos medidos pelo chão do jogo (a regra do mundo no plano do chunk); nada flutuando; nenhum fluido;
  a chave.
- **Custo:** alvo 45 M eq, teto 55 (7 a 11 pontos), ~6 a 9 h, 2 builds e 2 rodadas.
- **Pronto quando:** os lugares dos barcos estão publicados e provados no fundo, com uma peça de teste apoiada na foto.

#### 10.6b — Os barcos pequenos
- **Pedido:** 5.3 (os barcos, os jet skis e as lanchas).
- **Entra:** os barcos em uma peça, como a locomotiva de 19 m: o jet ski, o bote, a canoa, a lancha, o veleiro (o mastro pela exceção de só
  desenho), o pesqueiro de até ~19 m, o bote salva-vidas e a carreta de barco; fora das categorias de rua (3.0, regra 13); as poses nos
  lugares da 10.6a; a lancha na carreta atrás da picape e na garagem da mansão.
- **Toca:** C e L (`lab/veiculos/`).
- **Provas:** a `RegraDa10_6b`; a UV; o mínimo; o `ALCANCE` travado em 11 pelos testes (acima de ~19 m numa peça só, o gancho próprio).
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** os barcos estão apoiados no fundo, nas fotos, e o doc 09 está escrito.

#### 10.7a — O casco e os navios pequenos e médios ◇
- **Pedido:** 5.3 (os navios).
- **Entra:**
  - **Os navios em estrutura de blocos,** por seção (a proa, o meio, a popa): o pequeno (60 a 120) e o médio (150 a 250); o rebocador, a
    balsa e o pesqueiro grande. PROPOSTA: isso dispensa a família de navio por seções do Carros.
  - **Apoiados:** a quilha num berço, tombados no costado, ou partidos em dois. O casco estragado, e "o que ficou solto desaba".
  - **O convés** com o bloco `conteiner`; a ponte e as cabines como cômodos publicados que a decoração mobília pela zona; a sala de máquinas.
  - **Em volta** (o Carros): os contêineres caídos e os botes salva-vidas.
- **Toca:** Ro (o navio como `Obra` por seção), D (a zona: a ponte e as cabines) e C (em volta).
- **Provas:** o apoio bloco a bloco (a quilha no berço; o costado no chão; as duas metades do partido apoiadas); o desabar; os
  `Presos*Test`; a regra do mundo; a altura; a chave.
- **Custo:** alvo 55 M eq, teto 65 (9 a 13 pontos), ~7 a 10 h, 2 builds e 2 rodadas.
- **Pronto quando:** os navios pequenos e médios estão no fundo seco do mundo novo, apoiados e abertos por dentro.

#### 10.7b — O navio grande (o cargueiro) ◇
- **Pedido:** 5.3 ("navios cargueiros").
- **Entra:** o grande (290 a 400; o de 400 m lendário, ⚑ P23) pelas mesmas seções da 10.7a, com o convés de contêineres empilhados (caídos
  e abertos), por partes preguiçosas (cada seção uma obra colocada) e com o teto de custo por chunk.
- **Toca:** Ro.
- **Provas:** as da 10.7a; o custo da 1ª visita, com a máquina sozinha.
- **Custo:** alvo 45 M eq, teto 55 (7 a 11 pontos), ~6 a 9 h, 2 builds e 2 rodadas.
- **Pronto quando:** o cargueiro está no fundo seco, apoiado, na foto de longe e de perto.

#### 10.8 — O mercado de peixe e o fundo seco
- **Pedido:** 5.6 e 5.7.
- **Entra:**
  - **O mercado de peixe:** o galpão de ferro e as bancas de azulejo e inox, reaproveitando o trilho de ganchos da 4D, a balança, a caixa
    de isopor do Carros e a câmara fria da 4S; as redes, as boias e as escamas e espinhas secas.
  - **As decorações do fundo seco:** as âncoras, as correntes, as hélices, as boias de sinalização, as redes e os covos, as conchas e o
    esqueleto de baleia (⚑ P23).
  - **Os lagos:** o píer sobre estacas e o pedalinho de cisne.
  - **As salinas** (boas de ter).
- **Toca:** Rc-c (o galpão do mercado), Ro (as peças do fundo seco como obra), D (as bancas, o por dentro) e L (as peças novas).
- **Provas:** os `Presos*Test` (as redes, as boias por corda, o trilho de ganchos); o píer sobre estacas (cada estaca até o chão); o medidor
  (só nos lugares deles); a chave.
- **Custo:** alvo 65 M eq, teto 80 (10 a 16 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** o mercado e as decorações estão nas fotos, e os docs 14 e o das águas estão escritos.

#### 10.9 — A hidrelétrica seca ◇
- **Pedido:** 4.16 ("a água secou, mas a estrutura existe").
- **Entra:**
  - **O lugar:** o sítio na garganta da 10.1, na conta pura, procurando o trecho mais fundo.
  - **A barragem:** de gravidade, oca, de arco ou de enrocamento, SEM altura fixa: ela sai do vale medido pela conta pura, até ~200 a 400 de
    comprimento (a de Itaipu tem 7,9 km [pesq-energia §3]).
  - **O resto:** o vertedouro com as comportas, a casa de força com as tampas dos geradores, os condutos, a subestação e a linha (a
    derivação da 9.1).
  - **A represa seca:** o próprio vale, com a marca d'água nas margens, as árvores mortas e os achados. PROPOSTA: a torre da igreja da vila
    afogada. A represa cavada por carver fica na 10.11 (opcional): a garganta da 10.1 já dá o vale.
- **Toca:** Ro (o sítio, a barragem por função de coluna, a energia).
- **Provas:** a barragem oca apoiada (cada coluna até o chão); a altura pelo vale medido, com a foto de longe; nenhum fluido; a linha; a
  chave.
- **Custo:** alvo 65 M eq, teto 80 (10 a 16 pontos), ~7 a 11 h, 2 a 3 builds e 2 rodadas.
- **Pronto quando:** a hidrelétrica está no mundo novo, com a foto de longe, e o doc 18 está escrito.

#### 10.10 — A autoauditoria do M10
- **Entra:** o censo do mundo (o mar, os portos, os navios, os barcos, as hidrelétricas); os custos no jogo, com a máquina sozinha; os
  consertos; a revisão independente; nenhum item da lista do M10 cortado sem o sim do dono.
- **Custo:** alvo 60 M eq, teto 75 (9 a 15 pontos), mais ~5 da revisão; 2 builds e 2 rodadas.
- **Pronto quando:** as checagens passam, os custos estão anotados e os achados resolvidos.

### 3.6 As frentes opcionais (PROPOSTA: só com o sim do dono)

| frente | o que faz | depende de | custo |
|---|---|---|---|
| **8.24 As diagonais** | as avenidas diagonais da praça até o 1º anel ou até a borda, onde o dono escolher na P8: na cidade grande (a leitura 2, logo depois da 8.20b) e/ou na megalópole (a leitura 3, depois da 8.4a); a rotatória de 8 bocas; os triângulos viram praça seca, parque ou estacionamento; nenhum prédio de frente para a diagonal [lev-ruas §2.3] | ⚑ P8 | na cidade grande, 40 a 60 M eq (6 a 12); na megalópole, 75 a 95 M eq (15 a 19), em duas partes |
| **8.25 As outras propostas da frota** | uma frente cada, com o motivo de estarem fora do padrão: as marginais com o rio canalizado seco (dependem dos rios do M10 e do canal que a 8.4a deixa); o elevado de 300 a 600 blocos (uma ponte sobre a cidade: o apoio e o custo); a ponte estaiada (depende do M10); o bairro oriental (o portal e as lanternas nos fios); o estádio (a maior superquadra, 150 × 200: a pesq-comercio o marca essencial, a pesq-o-que-mais "bom de ter", e o dono não o nomeou); o parque urbano com o lago seco e a marquise; os outdoors (a lei real os tirou em 2007: escolha do dono); o prédio em S; o pórtico, o pedágio, a pesagem, a passarela e o retorno da rodovia [pesq-o-que-mais; pesq-vias §4] | ⚑ P15 | ~40 a 90 M eq cada (8 a 18) |
| **10.11 O resto das águas** | os riachos finos por carver, o leito pintado, a represa cavada (por carver: pela densidade cria um ciclo), as ilhas e a tempestade de sal [lev-terreno §5.1] | 10.1 | 25 a 50 M eq (5 a 10) |
| **A área rural** | ENTROU na rota em 14/11/2026 (o P31 respondido): a seção 3.8 | — | — |

### 3.7 Os acréscimos do dono (14/11/2026, ~11:30): as portas, as escadas, o elevador, os veículos por dentro e as passarelas

O pedido está em `docs/design/01-capitulo-1-ambientacao.md`, "As respostas do dono e os detalhes que ficaram de fora"; aqui os itens vão
de 8.1 a 8.12 (a seção 4).

**Esta seção é do integrador, sem frota.** A semanal estava em 74%, no teto.
- Os lugares no código vêm dos levantamentos desta pasta e de uma conferência rápida no main de 14/11/2026.
- O custo é estimado pela régua da seção 0, com a mesma incerteza das ◇.
- Cada frente começa conferindo o código, e o custo dela vai ao dono antes.

**O que existe hoje** (conferido em 14/11/2026):
- **As escadas:**
  - só as peças `ESCADA_*` do `Volume` (`cidade/Peca.java`), sem variação por tipo de prédio [lev-predios §1.2];
  - o sobrado tem a escada em zigue-zague (doc 08:282).
- **As portas:**
  - as Ruínas não usam a porta do jogo: nenhum `*_DOOR` no código, só o alçapão de ferro da grade de piso
    (`ObrasDaIndustria.java:228`);
  - as portas próprias que existem são a do cofre do banco, a giratória (4R) e a de aço da loja de rua (fechada, meio aberta ou
    arrombada, doc 08:329);
  - a casa tem a porta na fachada como vão (doc 08:219).
- **O elevador:**
  - a TORRE já tem "o núcleo com a escada e o poço do elevador vazio" (`PrediosDaMetropole.java:35-179`) [lev-predios §1.3];
  - o Arquiteto deixa o vão da escada e do poço aberto nas lajes (`Arquiteto.java:1916-1931`);
  - o `Peca.ELEVADOR` de hoje é a coluna do elevador de carro da oficina (`ComercioNaConstrucao.java:54-55`), não o de prédio.
- **Os veículos:**
  - a colisão é de células cheias, pela `Pegada`: o perfil é cortado coluna a coluna, com a altura em oitavos (doc 09:650-662);
  - por isso, dentro do ônibus, do vagão ou da caçamba a célula é maciça, e o jogador fica em cima dela, com cara de flutuar;
  - o helicóptero e o caça já usam a colisão por CAIXAS explícitas (`TipoDeCarro.deCaixas`, doc 09:797), que é o molde da colisão oca.

**As frentes** (os nomes são PROPOSTA):

#### PD1 — As portas (Ruínas e decoração)
- **Pedido:** 8.3, as portas personalizadas para entrar nos apartamentos e as variações: quebradas, rachadas, estouradas, derrubadas e
  arrombadas.
- **Entra:**
  - **As famílias** (PROPOSTA): um bloco de porta do mod em várias famílias: a de madeira, do apartamento e da casa; a de vidro e
    alumínio, do escritório e da loja; a corta-fogo de metal, da escada e do serviço; a de grade.
  - **Os estados** de cada família:
    - inteira, fechada ou entreaberta;
    - rachada;
    - quebrada: o painel furado ou faltando;
    - estourada: a folha em pedaços e o batente lascado;
    - derrubada: a folha no chão do cômodo, sem flutuar;
    - arrombada: aberta, com a fechadura arrancada.
  - **Abrir e passar:** a porta inteira abre com o botão direito, como a do jogo, trocando o estado sem animação (⚑ P33). As outras
    deixam passar.
  - **Onde:** os vãos de porta dos prédios (a entrada do apartamento, a da sala, a da escada) ganham a porta. A mistura dos estados vem
    do prédio: quanto mais destruído, mais porta estourada e derrubada.
  - **As de antes ficam:** o cofre, a giratória e a de aço.
- **Toca:**
  - Rc-c: o `Construcao`, o `Arquiteto`, as peças;
  - D: a porta do cômodo; os móveis desviam da folha derrubada;
  - L: os modelos.
- **Provas:**
  - a chave da rota nova: a porta só existe no mundo novo, e nos testes vale a regra de antes;
  - a porta derrubada está apoiada;
  - nenhum vão de passagem fica fechado sem a porta abrir;
  - o medidor dos estados.
- **Custo:** alvo 60 M eq, teto 80 (10 a 16 pontos).

#### PD2 — As escadas (Ruínas)
- **Pedido:**
  - 8.1: "escadarias personalizadas do nosso próprio mod", "escadas de metal", "variar um pouco as escadas que existem no interior dos
    prédios";
  - 8.6: os prédios menores e mais antigos das vilas só com a escada de madeira.
- **Entra:**
  - **Os tipos** (PROPOSTA), pelo tipo e pela idade do prédio:
    - a de madeira: as vilas, a casa e o sobrado antigos; às vezes com o degrau faltando ou quebrado;
    - a de concreto com o corrimão de metal: os prédios da cidade;
    - a de metal: a de serviço, a do poço do elevador e a escada de incêndio por fora, em alguns prédios;
    - a caracol, rara: a loja de dois andares, a cobertura;
    - a marinheiro: o telhado, o poço, a caixa d'água.
  - **Os estragos:**
    - o degrau faltando;
    - o corrimão torto ou caído;
    - o lance desabado, com o entulho embaixo e nada no ar (a lição o-que-ficou-solto-desaba).
  - A escada rolante do shopping fica.
- **Toca:**
  - Rc-c: as `ESCADA_*` e o `Construcao`;
  - L: os modelos;
  - D: a decoração lê a escada para desviar.
- **Provas:**
  - a chave (só no mundo novo);
  - o caminho aberto até o último andar: o jogador sobe;
  - o lance desabado apoiado;
  - o medidor.
- **Custo:** alvo 60 M eq, teto 80 (10 a 16 pontos).

#### PD3 — O elevador: quem tem, o núcleo e o poço (Ruínas)
- **Pedido:**
  - 8.4: o elevador detalhado, com o poço ("o pulso dele", no ditado), "as cordas de aço" e "uma variação em que o elevador caiu e está
    todo estourado no térreo";
  - 8.5: "não todos, mas alguns, e criar toda uma lógica para que a gente entenda quais prédios vão ter elevadores e quais não";
  - 8.6: o sobrado e o prédio de dois andares sem elevador;
  - 8.7: as grandes torres e os condomínios residenciais, "todos eles vão ter o elevador".
- **A lógica** é a do dono; os números são PROPOSTA (⚑ P34):
  - na vila e nos prédios de 1 e 2 andares, como o sobrado, só a escada (de madeira nos antigos);
  - de 3 e 4 andares, o elevador por chance (~30%);
  - de 5 andares para cima, sempre;
  - as torres, os edifícios residenciais (os condomínios), o hospital, o shopping e as torres de escritório, sempre;
  - as torres altas têm mais de um poço (PROPOSTA: de 2 a 4 a partir de 30 andares);
  - nenhum funciona: não há energia.
- **O poço:**
  - o poço vazio da torre de hoje vira o poço de verdade;
  - os prédios que não o tinham ganham o núcleo, com a escada e o poço lado a lado;
  - dentro do poço: os trilhos-guia, as cordas de aço da altura toda (presas na casa de máquinas, que fica na laje), o contrapeso parado e
    o fosso no fundo;
  - em cada andar, a porta de pavimento: fechada, entreaberta, forçada ou faltando, com o vão aberto para o poço e o perigo de queda.
- **Toca:**
  - Rc-c: o núcleo, o `Arquiteto`, as lajes e o Balanço;
  - D: os cômodos desviam do núcleo.
- **Provas:**
  - a chave;
  - o núcleo em cada prédio que tem elevador;
  - o poço aberto da casa de máquinas até o fosso;
  - as cordas inteiras e presas, nada solto;
  - a prova do limite: só os prédios mudam;
  - o medidor de quem tem.
- **Custo:** alvo 75 M eq, teto 90 (13 a 18 pontos). A parte 2 declarada: os poços múltiplos das torres altas.

#### PD4 — O elevador: a cabine, o caído e entrar nele (Ruínas, decoração)
- **Pedido:** 8.4 e 8.7 ("Seria interessante que o jogador conseguisse adentrar dentro desse elevador").
- **Entra:**
  - **A cabine:**
    - feita de blocos, oca: o piso, as paredes de aço escovado, o espelho rachado, o corrimão, o painel de botões e o teto com o alçapão
      de emergência aberto;
    - parada num andar sorteado, com as portas fechadas, entreabertas ou forçadas;
    - o jogador entra por elas;
    - às vezes, no shopping, a cabine é panorâmica, de vidro.
  - **O caído** (PROPOSTA: ~1 em cada 4 poços, ⚑ P35): a cabine estourada no fosso do térreo, amassada, com as cordas frouxas enroladas em
    cima e o entulho, tudo apoiado.
- **Toca:**
  - Rc-c;
  - L: os modelos da cabine;
  - D: a cabine conta como um cômodo pequeno, sem mobília além da dela.
- **Provas:**
  - a cabine é oca e alcançável: o jogador tem caminho até ela;
  - o caído está apoiado;
  - nada flutua;
  - a chave.
- **Custo:** alvo 55 M eq, teto 70 (9 a 14 pontos).

#### VD1 — Os veículos por dentro: a colisão oca (Carros)
- **Pedido:**
  - 8.8 a 8.11: entrar no metrô; entrar no ônibus "quando a porta estivesse aberta"; subir nas caçambas abertas dos caminhões, das vans e
    das picapes "para não dar a impressão de que o jogador está flutuando"; "O carro-forte também";
  - 8.12: "pegar os modelos de veículos e métodos de transporte que nós temos que tenham interior feito e permitir que o jogador adentre
    dentro dele".
- **Entra:**
  - **A colisão oca:** a colisão por caixas explícitas e OCAS nos tipos com o interior desenhado, no molde do `TipoDeCarro.deCaixas` do
    helicóptero e do caça.
    - São o piso, as paredes, o teto e o vão da porta aberta, girados na pose e cortados por bloco nos pedaços invisíveis
      (`ParteDoCarro`).
    - Na caçamba aberta (a picape, o caminhão, a van de carga), o piso da caçamba fica na altura do desenho, e o jogador pisa NELE, não em
      cima da célula.
  - **O que não muda:** a `Pegada`, que acha as células. Muda só a forma da colisão de cada célula.
  - **Os mundos velhos ganham junto:** a forma do bloco é lida ao vivo.
  - **A conferir no começo:** se alguma conta da geração lê a forma da colisão dos pedaços. Se nenhuma ler, nenhuma digital muda; se ler,
    vale a regra de antes.
- **Toca:**
  - C: a `Pegada`, a `ParteDoCarro` e o `TipoDeCarro`;
  - L: o `lab/tipos_java.py`, a saída das caixas.
- **Provas:**
  - a colisão bate com o desenho: nenhuma célula maciça onde o modelo é oco por dentro, e nenhum buraco onde ele tem parede; a
    conferência é por voxel, como nos `Presos*Test`;
  - o jogador, com 2 de altura, cabe onde o desenho deixa;
  - o tempo da colisão com muitos veículos.
- **Custo:** alvo 60 M eq, teto 80 (10 a 16 pontos).

#### VD2 — Os veículos por dentro: as famílias (Carros)
- **Entra:** a lista dos tipos com o interior desenhado, conferida tipo a tipo (PROPOSTA, ⚑ P36):
  - o vagão do metrô, pelas portas abertas;
  - os ônibus, pela porta aberta: o urbano, o articulado, o de 3 partes (da F6) e o rodoviário (da 8.8);
  - as vans de caixa: a ambulância, o camburão, a de carga;
  - as caçambas abertas: a picape, o caminhão, o basculante;
  - o carro-forte, pela traseira arrombada;
  - os vagões de passageiros e a cabine dos aviões grandes, se o desenho tiver o interior.

  A porta fechada não deixa entrar.
- **Toca:** C e L.
- **Provas:**
  - as fotos de dentro: o jogador dentro do ônibus, de pé na caçamba, dentro do vagão;
  - a prova da VD1 em cada família.
- **Custo:** alvo 50 M eq, teto 70 (8 a 14 pontos).

#### 8.8b — As passarelas (Ruínas)
- **Pedido:** 8.2: "as passarelas suspensas que atravessam de um lado para o outro da rodovia, da melhor avenida"; e, na rodovia, "uma
  passarela que leva de um lado para o outro, com um ponto de ônibus perto".
- **Entra:**
  - **Onde:**
    - sobre a rodovia larga, junto do ponto de ônibus da 8.8, com a baia dos dois lados;
    - sobre as avenidas de 5 faixas da megalópole;
    - a frequência é PROPOSTA (⚑ P37): uma a cada 500 a 800 blocos de avenida; na rodovia, perto das cidades e dos pontos.
  - **O desenho:**
    - a rampa ou a escada nas duas pontas;
    - o tabuleiro de concreto ou a treliça de metal;
    - o guarda-corpo com a tela e, às vezes, a cobertura;
    - os pilares no canteiro.
  - **O estrago:** o vão caído na pista (com o entulho, nada no ar), o guarda-corpo arrancado, a escada desabada e a pichação.
- **Toca:**
  - Rc-e: o `Sinalizacao` e a baia;
  - Rc-c: a avenida da megalópole.
- **Provas:**
  - o vão livre sobre a pista: os veículos passam embaixo, e a Frota não põe carro dentro do pilar;
  - nada no ar;
  - a chave.
- **Custo:** alvo 45 M eq, teto 60 (8 a 12 pontos).

**A ordem** (o desenho da 2.2):
- **A VD1 e a VD2** ficam na etapa da base, na faixa do Carros, depois da B2b. Não dependem da megalópole e melhoram o mundo de hoje.
- **A PD1 a PD4** ficam entre a 8.1b e a 8.4a, na família Rc-c.
  - Precisam da chave (8.1a): mudam os prédios que já existem, mas só no mundo novo.
  - Vêm antes das torres da megalópole (8.10a), que nascem com o núcleo e o elevador.
  - A ordem entre elas: a PD1 e a PD2 lado a lado, depois a PD3, depois a PD4.
- **A 8.8b** vem depois da 8.8, que faz os pontos de ônibus.

**O custo dos acréscimos:**
- os agentes: de 64 a 102 pontos;
- com a folga e o integrador: ~77 a 141 pontos, de ~1,2 a 2,2 semanas a ~65 por semana;
- o plano inteiro passa a ~950 a 1.660 pontos, de ~14,5 a 25,5 semanas.

**As perguntas novas** (com o padrão):
- **P33.** A porta inteira abre com o botão direito, como a do jogo, trocando o estado sem animação? As quebradas, as estouradas e as
  derrubadas deixam passar? *Padrão: sim e sim.*
- **P34.** Quem tem elevador:
  - na vila e nos prédios de 1 ou 2 andares, só a escada;
  - de 3 e 4 andares, por chance (~30%);
  - de 5 para cima, sempre;
  - as torres e os condomínios, sempre, com de 2 a 4 poços nas de 30 andares ou mais.

  *Padrão: sim.*
- **P35.** A cabine caída e estourada no fosso em ~1 de cada 4 poços? E a porta de pavimento aberta para o poço vazio em alguns andares,
  com o perigo de queda? *Padrão: sim e sim.*
- **P36.** Entram por dentro todos os veículos com o interior desenhado? São o vagão do metrô, os ônibus pela porta aberta, as vans de
  caixa, as caçambas abertas e o carro-forte arrombado; os vagões de passageiros e os aviões, se tiverem o interior. *Padrão: sim.*
- **P37.** As passarelas sobre as rodovias, perto dos pontos de ônibus, e sobre as avenidas de 5 faixas da megalópole, algumas caídas?
  *Padrão: sim.*

### 3.8 A área rural (o pedido de 18/10/2026; entrou na rota em 14/11/2026)

**O pedido.**
- 18/10/2026 (`01-capitulo-1-ambientacao.md`, "Sem restrições inventadas, as 13 respostas e a área rural"):
  - "criar um trator, pois implica que podemos adicionar uma área rural ao jogo, com fazendas, plantações, armazéns de grãos e casas
    simples. A plantação estará morta, mas seria legal inserir fazendas no bioma de floresta morta, que já é rara (cerca de 15 % de
    chance de aparecer). Assim, a ocorrência de fazendas seria ainda mais rara";
  - "com todo o equipamento rural: coleta de grãos, casas de ferramentas, depósitos e decoração relacionada".
- 14/11/2026 (o P31 respondido): "As fazendas, os silos e que deveria tomar parte nas florestas mortas, com as grandes plantações,
  tratores, carroças, enfim, veículos rurais, colheitadeiras, por aí vai"; "eu também gostaria de adicionar essa questão das fazendas
  dentro do jogo".

**O que já existe e se reaproveita** (pelos docs de 14/11/2026):
- a Floresta Morta, 14,3% do mapa (doc 06:72);
- os silos de grãos com o elevador e a esteira, nos distritos industriais (doc 15): o molde do silo da fazenda e do armazém;
- a carroça de catador (a 3C, doc 09:1170): o molde da carroça da fazenda;
- a cerca e a porteira da rodovia (a 3O, doc 08);
- a feira das vilas (doc 08).

O trator do aeroporto (o de bagagem, doc 09:575) não serve de trator de fazenda.

**O que falta** (PROPOSTA; a lista sai do estudo):
- **O sítio:** as fazendas só na Floresta Morta, "ainda mais raras", pelo molde dos sítios da 9.1; a frequência se mede.
- **A sede e a colônia:** a sede da fazenda com o terreiro, e a colônia com as casas simples.
- **As construções:** o galpão de máquinas, a casa de ferramentas, o depósito, a tulha, o armazém de grãos, os silos metálicos e o
  secador.
- **O resto do terreno:** o curral vazio (nenhum animal), o bebedouro e a caixa d'água secos, a cerca de arame e a porteira.
- **As plantações mortas:** as grandes lavouras em fileiras (a soja, o milho, a cana, o café), secas, com o pivô de irrigação parado e o
  açude seco.
- **Os veículos rurais:** o trator, a colheitadeira, a plantadeira, o pulverizador, a carreta agrícola, o caminhão graneleiro e a carroça;
  parados, tombados ou desmontados, alguns atolados na lavoura.
- **Por dentro:** a sede, a casa de ferramentas, o depósito e o galpão.

**As frentes** (PROPOSTA; o estudo pode mudar):
- **AR0 — o estudo da área rural:**
  - uma frota pequena, só de leitura: os leitores do código (a Floresta Morta, os sítios, os silos, a carroça) e os pesquisadores no
    Sonnet (as fazendas e as máquinas do Brasil);
  - depois, a lista no formato da `lista.md` e a crítica;
  - de 2 a 4 pontos.
- **AR1 — o sítio e as plantações** (Ruínas).
- **AR2 — a sede, a colônia e as construções** (Ruínas).
- **AR3 — os veículos rurais** (Carros).
- **AR4 — a fazenda por dentro** (decoração).

A autoauditoria da área rural entra na 9.10.

**A ordem:** no M9, depois da 9.1, a base dos sítios. A AR0 roda antes, quando a cota deixar (PROPOSTA: junto da F0, na renovação).

**O custo provisório:**
- os agentes: de 40 a 90 pontos, com a AR1 a AR4 de ~8 a 22 cada (o escopo cresceu em 14/11/2026, com as colheitadeiras e as grandes
  plantações);
- com a folga e o integrador: ~50 a 115 pontos, de ~0,8 a 1,8 semana a ~65 por semana;
- o custo firme sai da AR0.

**O plano inteiro com a área rural:** 94 frentes, de ~1.000 a 1.775 pontos, de ~15,5 a 27,5 semanas.

---

## 4. A rastreabilidade

| item do pedido | a frente | observação |
|---|---|---|
| 0.1 A decoração aprovada; a lógica replicada nos conteúdos futuros | todas (3.0); as autoauditorias FA, 8.23, 9.10 e 10.10 | memória `decoracao-aprovada-replicar` (feita pelo integrador, 14/11/2026) |
| 0.2 Aplicar as ressalvas, depois partir para o objetivo principal | a ordem (2.1) | o fecho antes do M8 |
| 1.1 Os cortes que ficaram de fora: implementar todos | F0, F4, F5, F6, F7, F8, FA; o R3 na 8.20c | os 35, mais os que a F0 achar; a regra contra o corte calado (3.0, regra 11); ⚑ P25, P26 |
| 1.2 As divergências: manter como estão | nenhuma frente (a F0 confere) | a linha 39 da tabela 1.1 |
| 1.3 O plano antigo: desvio de rota; salvar os próximos passos na memória | feito pelo integrador; a área rural acrescentada na R0 | a memória `plano-antigo-em-espera` (14/11/2026); a seção 6 |
| 2.1 O tênis flutua; duas linhas finas como as da fiação | F1 | e as outras 3 formas presas |
| 2.2 O tênis parece um balão: refazer | F1 | |
| 2.3 O tênis grande demais: a escala | F1 | |
| 2.4 Os papéis, livros, cadernos, apostilas, envelopes, jornais e revistas sempre inteiros | F2 | caderno, apostila e envelope: ⚑ P2 |
| 2.5 O contexto: ~200 anos, o papel não sobrevive | F2, F3 | o papel inteiro em ~10 a 25% (PROPOSTA) |
| 2.6 Rasgado, triturado, amarelado, marrom de umidade | F2 | |
| 2.7 O mesmo princípio nas caixas de papelão e em qualquer caixa | F3 | ⚑ P3 |
| 2.8 Variação, não deteriorar tudo: alguns ficam inteiros | F1 (o medidor da mistura), F2, F3, FA | os pesos (PROPOSTA) |
| 2.9 Os relógios de parede com rachaduras e quebras | F1 | ⚑ P4 |
| 3.1 Uma megalópole a cada 100 km² (as áreas quadradas) | 8.1a | ⚑ P7 |
| 3.2 No mínimo 5 vezes a cidade grande | 8.1a, 8.4a, 8.4b, 8.5g | ⚑ P6 |
| 3.3 Megalópole: a avenida principal com 5 faixas | 8.3a, 8.3b, 8.4a | ⚑ P5 |
| 3.4 Cidade grande: as avenidas principais com 3 faixas | 8.3a (a via), 8.20b, 8.21a, 8.21b | |
| 3.5 O centro com o monumento e as avenidas cruzando | já existe (a rotatória); 8.20b (3 faixas); 8.24 (a diagonal na cidade grande, se for a leitura 2) | ⚑ P8 |
| 3.6 Cidade grande: as ruas que saem das avenidas com 2 faixas | 8.20b, 8.21a, 8.21b | ⚑ P5 |
| 3.7 Cidades menores: as variações com 2 faixas | 8.22 (e a 8.1b, se o porte for novo) | ⚑ P9 |
| 3.8 Vilas: 1 de ida e 1 de volta | já é a rua de hoje; 8.2 (a tinta) | |
| 3.9 As ruas secundárias da megalópole: 2 (confirmar) | 8.3a, 8.4a | ⚑ P5 |
| 3.10 A tinta branca e amarela | 8.2 | ⚑ P13 |
| 3.11 O overhaul das rodovias, com várias faixas | 8.1b (a rede tronco, se escolhida), 8.6a, 8.6b, 8.7 | ⚑ P10 |
| 3.12 Os pontos de ônibus nas rodovias | 8.8, 8.14d | |
| 3.13 O ônibus intermunicipal e o de excursão | 8.8 (o modelo); 8.19, 9.2b e 9.6 (onde o de excursão para) | ⚑ P11 |
| 3.14 Os arranha-céus altíssimos, alguns quebrados ao meio | 8.4a (as zonas), 8.10a, 8.10b | ⚑ P12 |
| 3.15 Os cassinos em prédios gigantes | 8.14a, 8.17 | |
| 3.16 Os museus, os teatros, as obras de arte, "o tipo de coisa que existe no centro de São Paulo" | 8.14b, 8.14c, 8.15a, 8.17 | o pacote da frota: ⚑ P15 |
| 3.17 Os escritórios: torres e prédios lotados | 8.10a, 8.16 | "a torto e a rodo": ⚑ P12 |
| 3.18 Os hipermercados muito grandes | 8.5, 8.11b, 8.16 | sem marca |
| 3.19 O shopping com 4 andares ou mais, terraço e estacionamento | 8.11a, 8.16, 8.19 | |
| 3.20 O hospital de grande porte | 8.12, 8.16 | sem marca |
| 3.21 O aeroporto grotescamente maior | 8.9a, 8.9b, 8.9c | ⚑ P14 |
| 3.22 O ônibus de 3 partes | F6 (o modelo), 8.3a (a faixa de ônibus), 8.18b (no jogo) | |
| 3.23 O trânsito de São Paulo e as motos de entregador | 8.7 (a rodovia), 8.18a, 8.18b | ⚑ P30 |
| 3.24 O paisagismo: estátuas, monumentos, grafites, pichações, viaturas fixas | 8.15a, 8.15b, 8.19 | |
| 3.25 A sinalização, o estacionamento permitido e os pagos de cascalho | 8.15b, 8.19 | |
| 3.26 O contraste social e o táxi aéreo | 8.5, 8.12, 8.13a, 8.13b, 8.16, 8.19 | ⚑ P15 |
| 3.27 O cemitério gigante na periferia da megalópole | 8.5 (o lugar), 9.2a, 9.2b | ⚑ P20 |
| 3.28 Reutilizar 100%; criar só o necessário | todas (3.0, regra 6) | ~12 peças novas no M8 |
| 3.29 A frota de subagentes para trazer o conteúdo | feita em 14/11/2026 (os 18 relatórios); o pacote no padrão (8.14c, 8.14d, 8.15b) e o resto na 8.25 | ⚑ P15 |
| 4.1 O parque de diversões, um a cada 100 km² | 9.1, 9.6 | ⚑ P16 |
| 4.2 O parque com ~1 km² | 9.6 | |
| 4.3 O elevador, o chapéu mexicano, as montanhas-russas; Egito, Velho Oeste, shows, hora do horror | 9.7a, 9.7b, 9.8a, 9.8b | todas em todo parque; ⚑ P16 |
| 4.4 O parque todo destruído | 9.6, 9.7a, 9.7b, 9.8a | |
| 4.5 O estacionamento gigantesco e a rodovia de acesso | 9.6 | |
| 4.6 O parque aquático, ~300 blocos, sem água | 9.9 | ⚑ P17 |
| 4.7 Os cemitérios em 15% das cidades, na periferia | 9.2b | ⚑ P20 |
| 4.8 O cemitério da vila, às vezes perto da igrejinha | 9.2b | ⚑ P20 |
| 4.9 O cemitério das cidades grandes e da megalópole | 9.2b | |
| 4.10 As decorações exclusivas dos cemitérios e dos parques | 9.2a, 9.7b, 9.8a | as lápides do parque são próprias |
| 4.11 A usina nuclear, bem afastada, no meio do nada | 8.1b (o vazio), 9.1, 9.3 | ⚑ P19 |
| 4.12 Os reatores, o estacionamento e o resto | 9.3, 9.8b | |
| 4.13 As chaminés de resfriamento quebradas e caídas | 9.3 | |
| 4.14 O reator explodido (no futuro) | fica para depois (seção 6) | depende do que a radiação faz (o M5) |
| 4.15 A eólica, com as turbinas girando e as quebradas | 9.5 | o dono, 14/11/2026: "Nenhuma turbina deve estar girando" (o rotor parado) |
| 4.16 As hidrelétricas secas | 10.1 (a garganta), 10.9 | |
| 5.1 Os rios, riachos, lagos, mares e oceanos secos | B4, 8.1b, 10.1, 10.2, 10.3 | ⚑ P21, P32 |
| 5.2 Onde havia oceano fica o fundo do oceano | 10.1 | |
| 5.3 Os barcos, os navios, os jet skis, as lanchas e os cargueiros | 10.6a, 10.6b, 10.7a, 10.7b | ⚑ P23 |
| 5.4 Os contêineres e os caminhões de contêiner | 10.5 | |
| 5.5 As cidades portuárias, o porto e o guindaste | 10.4a, 10.4b | |
| 5.6 Os mercados de peixe | 10.8 | |
| 5.7 As decorações que antes eram impensáveis | 10.8 | |
| 6.1 A próxima fase: o jogador | fica para depois (seção 6) | ⚑ P24 |
| 7.1 Salvar o plano antigo na memória | feito pelo integrador; a área rural acrescentada na R0 | |
| 7.2 Criar o plano executável | este documento | |
| 8.1 As escadas personalizadas do mod (as de metal), variadas por dentro dos prédios | PD2 | o acréscimo de 14/11/2026 (3.7) |
| 8.2 As passarelas sobre a rodovia e a avenida, com o ponto de ônibus perto | 8.8b | ⚑ P37 |
| 8.3 As portas personalizadas dos apartamentos: quebradas, rachadas, estouradas, derrubadas, arrombadas | PD1 | ⚑ P33 |
| 8.4 O elevador detalhado: o poço, as cordas de aço, o caído estourado no térreo; sem funcionar (sem energia) | PD3, PD4 | ⚑ P35 |
| 8.5 A lógica de quais prédios têm elevador (não todos) | PD3 | ⚑ P34 |
| 8.6 Os prédios menores e mais antigos das vilas só com a escada de madeira; o sobrado e o de 2 andares sem elevador | PD2, PD3 | |
| 8.7 As grandes torres e os condomínios residenciais, todos com elevador; o jogador entra nele | PD3, PD4 | |
| 8.8 Entrar no metrô | VD1, VD2 | |
| 8.9 Entrar no ônibus com a porta aberta | VD1, VD2 | |
| 8.10 Subir nas caçambas abertas dos caminhões, das vans e das picapes, sem parecer flutuar | VD1, VD2 | |
| 8.11 O carro-forte também | VD2 | |
| 8.12 Todos os veículos com o interior feito: o jogador entra | VD2 | ⚑ P36 |
| 8.13 A área rural: as fazendas e os silos nas florestas mortas, as grandes plantações, os tratores, as carroças, os veículos rurais, as colheitadeiras; e, de 18/10/2026, os armazéns de grãos, as casas simples, as casas de ferramentas, os depósitos e a decoração | AR0 a AR4 | o P31 respondido (14/11/2026); a seção 3.8 |
| A transcrição: "Hop Harry" = Hopi Hari, "Vira Copus" = Viracopos, o Vera Cruz | só referência de porte, nenhum nome no jogo | 3.0, regra 6 |
| "O escritório vai ter a torto e a rodo" | a linha 17 da tabela 1.1; 8.16 | ⚑ P12 |

---

## 5. Os riscos gerais e a contenção

1. **O tempo de geração de uma cidade 5 vezes maior.**
   - **O que se sabe:** a 1ª visita a uma metrópole parou o servidor 5,4 s (doc 08:1948, 06/10/2026). Pela conta das esquinas, a megalópole
     soma ~3 a 4 s só no chão cru [lev-povoados §3.3]; pelo 5 no raio, seriam ~135 s [lev-ruas §4.3]. As contas "uma vez por cidade" dos 3
     mods também saem inteiras na 1ª visita, com as outras threads esperando.
   - **A contenção:** o raio na área (⚑ P6); o índice e o `prediosPerto` nos 3 mods (B2a, B2b); as contas por cidade por setor ou
     adiantadas (B2b, 8.4b); o chão cru só nas avenidas; a planta adiantada numa thread; a planta preguiçosa por pedaço nos parques; e o
     PORTÃO (8.5g), com os números combinados com o dono (⚑ P29), antes das ~30 frentes de conteúdo.
   - **Os testes:** os de tempo só imprimem; a medida que vale é a do jogo, com a máquina sozinha.
2. **A altura do mundo para os arranha-céus.**
   - **O que se sabe:** o último bloco é Y 319 (ermo.json), e o chão fica entre Y 48 e 79 (doc 06:62): cabem ~55 a 58 andares. A
     `Construcao` não trava a altura, e o que passa some calado. As nuvens ficam em Y 192.
   - **A contenção:** a trava na planta (até ~50 andares, a antena até Y 316), conferida com o `getMaxBuildHeight` do jogo; as fotos de
     longe com as nuvens desligadas.
3. **A memória dos builds, dos testes e do jogo.**
   - **O que se sabe:** o executor do Carros está em 6.144 MB, com o `forkEvery` de 40, e o das Ruínas em 2.560 MB. A máquina tem 22,7 GB.
     O vazamento segue aberto (a B.8 da autoauditoria). Os guardados contam itens, não bytes. O build cresce: 1.269 casos hoje.
   - **A contenção:** a B1 (o vazamento, com o teto de 50 M eq e o plano B; os guardados por bytes); os testes da megalópole amostram e
     nunca desenham a cidade inteira; um build por vez; só os mods tocados durante a frente; o heap do jogo medido na 8.5g e na 8.23.
4. **As digitais.**
   - **O que se sabe:** 64 arquivos de teste fazem `new Povoados(...)`, 20 usam o `HashDeAntes` e 127 testes leem `Tipo.METROPOLE`.
   - **A contenção:** o construtor novo; a chave da rota nova como parâmetro (a regra de antes do jogo é o mundo velho; a dos testes, a
     chave desligada); o ramo pelo raio; a B3 exata; a `RegraDaX` de cada frente, só nos testes; o "sem águas"; nunca um ThreadLocal no
     `Povoados` (os guardados dele brigariam); nunca mexer no `RelevoDeMentira` nem no `HashDeAntes`.
5. **O tamanho dos saves.**
   - **O que se sabe:** uma megalópole tem de ~16.800 a 24.000 chunks e de 5.700 a 8.200 prédios [lev-povoados §3.3], com veículos e fios
     (block entities).
   - **A contenção:** o save por km² medido na 8.5g e na 8.23; os tetos de densidade (a B5); a ocupação de 3 a 8% nos estacionamentos
     gigantes.
6. **As fotos dos lugares raros.**
   - **O que se sabe:** com 1 megalópole por 100 km², a mais perto pode ficar a 5 a 10 km da origem; o parque, a usina e o navio são raros.
   - **A contenção:** o `/dd` célula a célula, pela conta da grade (a lição a-busca-larga-ve-so-o-meio), com o `tp` aos pontos que o jogo
     achou (a lição o-chao-de-mentira-se-calibra-pelo-jogo); a espera da 1ª visita no roteiro; as nuvens desligadas e a visão noturna
     dentro; a vitrine quando o lugar não se acha a até 32.000 blocos; o censo do mundo no medidor; a origem dos roteiros fora do mar desde
     a 8.1b.
7. **Os quadros por segundo.**
   - **O que se sabe:** nunca foram medidos. A avenida 5 + 5 parada tem de ~860 a 1.430 veículos por km; o `CarroRenderer` não tem nível
     de detalhe; o PC do dono tem a 680M integrada.
   - **A contenção:** a B5 com a máquina sozinha; o teto por chunk; a regra de parada da 8.18a e as saídas com o custo, que vão ao dono
     antes de qualquer corte.
8. **As texturas.**
   - **O que se sabe:** os veículos somam 319,5 MB; o orçamento escrito em outubro era ~82 + 50 MB (doc 09:396); o pedido soma ~40 a 60 MB
     [lev-veiculos §4.4]; os modelos da decoração crescem de 20 a 35% (F2).
   - **A contenção:** a medida na B5 e no tempo de abrir o jogo; as pinturas em vez de modelos onde servir.
9. **A cota.**
   - **O que se sabe:** com o teto valendo, a obra fez ~65 pontos por semana; as frentes da decoração 3 custaram de 5 a 19 pontos; a
     espera longa regrava o contexto (~350 mil tokens) [memória estimar-custo-antes]; a 2R e a 2S passaram do teto sem avisar.
   - **A contenção:** as esperas curtas; o custo pela transcrição a cada build e rodada; o alvo e o teto de cada frente; a admissão que
     soma o que falta às frentes em andamento; a frente em andamento que termina; o custo de cada etapa reapresentado antes dela; os
     pontos de controle.
10. **Os conflitos de arquivo.**
    - **O que se sabe:** a `Sinalizacao` (3.799 linhas), a `Frota` (1.126), a `Estrada` (774), o `Povoados`, o `Rodovias`, o `Interiores`,
      a `Mobilia` e os geradores do lab são quentes; o Rc tem 26 frentes no M8.
    - **A contenção:** as famílias e as subfamílias (2.3), ditas em cada pedido; a regra dos geradores; a reserva de cada etapa com os
      ganchos; a ordem dos merges (as Ruínas das obras → as Ruínas da cidade → o Carros → a decoração).
11. **Nada flutuando.**
    - **O que se sabe:** os pontos de maior risco são o quebrado ao meio, as montanhas-russas, os toboáguas, as lanças do portêiner, os
      navios, as pontes de embarque, as palafitas, os fios e as lajes em balanço. E a memória `frente-4r-feita` já registrou um "nada
      flutuando" que a geometria desmentiu.
    - **A contenção:** o desabar e o Balanço; a prova bloco a bloco ou segmento a segmento na conta (a 8.10b por receita, a 9.7a, a 9.9, a
      10.4b, a 10.7a); os `Presos*Test` em TODOS os modelos da lista; a regra do mundo no plano do chunk; a foto de perto no critério de
      pronto.
12. **A água, o fogo e a lava.**
    - **O que se sabe:** os lagos da Terra (os de lava do ermo, o magma que queima, os contaminados) não leem o `TerrenoReservado`; o fundo
      mais fundo corta mais lagos de lava do jogo (gera_terra.py:259-260).
    - **A contenção:** a reserva dos lagos (B4), o registro da megalópole (8.4a) e dos sítios (9.1), a troca do líquido no terreno das
      obras; o bioma novo sem a lava; a prova de nenhuma lava exposta (10.1); a fundura de 30 a 45 blocos. Nada aceso: as velas só
      apagadas, o forno do crematório só com fuligem.
13. **O mundo velho e a CurseForge.**
    - **O que se sabe:** a Alpha foi enviada em 30/10/2026 (docs/curseforge/00-curseforge.md:27).
    - **A contenção:** a chave da rota nova (no núcleo, provada na 8.1a) evita a meia megalópole, o meio parque e as vias largas na emenda
      dos saves velhos. O relevo das águas é JSON e valeria para todos: ou a densidade Java ligada pela chave (o padrão), ou "mundo novo
      obrigatório" na versão (⚑ P32). A versão da rota nova diz "mundo novo" no texto, de qualquer jeito.
14. **A conta não é o mundo.**
    - **O que se sabe:** as bases, o hospital e as minas do jogo não ficam onde a conta diz.
    - **A contenção:** as fotos pelos pontos do jogo (o `/dd ... onde`) e os testes com o mar refeito.
15. **A marca real.**
    - **A contenção:** nenhum Hopi Hari, Viracopos, Vera Cruz, Sonda, Iga, Pague Menos, Marcopolo nem nome de atração real. O texto é livre,
      sem marca; as cores e os símbolos, livres.
16. **O corte calado.**
    - **O que se sabe:** a decoração 3 deixou 79 cortes, muitos por cruzar a família ou um contrato, e 10 nem entraram em lista
      [lev-cortes §4, §8]; o dono "não entendeu o motivo".
    - **A contenção:** a regra 11 do 3.0 (nenhum corte sem o sim do dono), a regra 12 (o tamanho e a parte 2 declarada) e as autoauditorias
      com o alvo de zero cortes.
17. **A incerteza das estruturas novas (◇).**
    - **O que se sabe:** a queda na metrópole, a última estrutura nova antes desta rota, levou ~40 agentes, ~16 M de tokens e 24 h e não
      ficou pronta [memória estimar-custo-antes]; as ◇ somam de 1.485 a 2.260 M eq.
    - **A contenção:** os pontos de controle depois do portão (8.5g) e da usina (9.3); o aviso ao dono se o total andar mais de 20%.
18. **O repositório e o OneDrive.**
    - **O que se sabe:** o `docs/design/fotos` tem 1,2 GB e 2.596 arquivos no Git (14/11/2026); as 82 frentes somariam alguns GB.
    - **A contenção:** a regra das fotos (⚑ P28).
19. **O main e o scratchpad.**
    - **O que se sabe:** o main de 14/11/2026 tem o texto da rota nova e a porta da CurseForge fora do commit; os relatórios e este plano
      estão no scratchpad, que um reinício apaga.
    - **A contenção:** a R0 (o main limpo e os relatórios em `docs/design/estudos/rota-nova/`). Os relatórios e este plano entraram
      nessa pasta em 14/11/2026, no commit do integrador; o rascunho e a conta ficaram no backup de trabalho.

---

## 6. O que fica para depois

1. **O plano antigo,** guardado em [[plano-antigo-em-espera]] (14/11/2026). Os nomes e o estado vêm do `docs/design/02-roteiro-capitulo-1.md`
   (:405-412 e :743-748):
   - **o M4b — procurar o loot nos carros:** o botão direito abre o porta-malas ou a porta, com o loot provisório; a animação de abrir vai
     para o fim;
   - **o M4c — a sucata:** minerar o carro solta a sucata de metal, o primeiro item próprio do modpack;
   - **o overhaul do loot:** nenhum baú do jogo, o loot nos móveis e os itens exclusivos ([[loot-overhaul-futuro]]);
   - **a área rural** ENTROU na rota em 14/11/2026 (o P31 respondido): é a seção 3.8, no M9;
   - **as animações, por último:** o porta-malas, as portas, os guindastes, o
     giroflex, as esteiras e as cancelas;
   - **o M5 — radiação e crateras**, **o M6 — estações e temperatura** e **o M7 — flora mutante.** O dono nunca disse a posição do M4c nem
     dos M5 a M7: perguntar quando chegarem.
   - **Ao integrador:** feito em 14/11/2026 (a área rural foi para a memória `plano-antigo-em-espera` e, depois, para a rota).
2. **O que o dono deixou para capítulos próprios:** a cidade de Devils Den, "a última de pé e habitada", que "fica para um capítulo
   próprio" (01-capitulo-1-ambientacao.md:234), e os veículos funcionais, "no futuro" (:67).
3. **O reator explodido** (o 4.14): depende do que a radiação faz no jogo (o M5). A pesquisa deixou o desenho pronto: a cúpula arrancada,
   o entulho radial, o chão de fuligem, sem fogo [pesq-energia §1.8].
4. **A fase do jogador** (o 6.1): a câmera e o movimento do personagem, os gráficos e os shaders, a jogabilidade e a interface. ⚠ Um
   renderizador como o Sodium pode sortear diferente o modelo de cada posição: a proporção da mistura da F1 a F3 se mantém, mas a peça
   exata de cada lugar não [lev-ressalvas §5.1].
5. **O capítulo 2 da lista do dono de 03/10/2026:** os NPCs, as lutas, os itens especiais, o que dropa, o visual, a jogabilidade, o boss, o
   objetivo e a ligação entre tudo (`docs/design/00-capitulos.md:24`).
6. **As opcionais da seção 3.6,** se o dono não as escolher agora.

---

## 7. As perguntas ao dono

Cada pergunta tem o padrão adotado, que vale se ele não responder. Estão na ordem em que travam o trabalho.

**7.0 As respostas do dono (14/11/2026, ~11:30)**, fiéis (`01-capitulo-1-ambientacao.md`, "As respostas do dono e os detalhes
que ficaram de fora"):
- **P27:** "Completo". Vale a versão completa, com o custo de cada etapa reapresentado antes dela.
- **P6:** "Área". O "5 vezes" é na área, contra a maior cidade grande (o raio de 1.170 a 1.400).
- **P7:** "Sim, mantenha". Uma megalópole em toda célula de 100 km² onde couber; os subitens ficam no padrão.
- **P8:** "Isso, horizontal, sem diagonal". O centro da cidade grande é a cruz de hoje, com o monumento; a diagonal (a 8.24) não
  entra.
- **P18:** "Nenhuma turbina deve estar girando". O rotor fica parado, sem renderizador (a 9.5).
- **P1, P2, P3, P4 e P25:** "Exatamente". Valem os padrões do fecho:
  - os cadarços cinza de 1 px;
  - o caderno, a apostila e o envelope desenhados;
  - o papel inteiro em ~10 a 25%;
  - a caixa murcha e as caixas de metal fora;
  - as rachaduras também nos outros relógios;
  - o degrau de verdade, na 8.20c.
- **P28:** "Ok". Daqui em diante, só as pranchas comprimidas vão para o Git.
- **P12, a parte dos escritórios:** "Entendeu corretamente sobre os escritórios, já que estava me referindo exclusivamente à prédios
  comerciais". Os escritórios lotados ficam nos prédios comerciais (as torres e os prédios de escritório), não nos residenciais.
- **O começo:** "vamos começar quando tivermos mais cota". A R0 e a F0 começam na renovação de 19/11/2026, às 17:00.
- **P31 (a área rural), em 14/11/2026 ~11:44:** "Exato, podemos seguir dessa maneira. Além disso, se eu não me engano, em algum momento
  eu falei sobre as áreas rurais, certo? As fazendas, os silos e que deveria tomar parte nas florestas mortas, com as grandes
  plantações, tratores, carroças, enfim, veículos rurais, colheitadeiras, por aí vai. Isso já está incluso no plano ou foi algo que a
  gente só desconversou e acabou se esquecendo? Porque eu também gostaria de adicionar essa questão das fazendas dentro do jogo." A
  área rural entra na rota, no M9 (a seção 3.8); o estudo dela (a AR0) roda na renovação, junto da F0.

Seguem abertas, com o padrão:
- P5, P9 a P11, P13 a P17, P19 a P24, P26, P29, P30 e P32;
- a parte das torres na P12;
- as novas P33 a P37 (3.7).

**Com o sim ao plano (antes da R0 e da B1)**
- **P27.** A versão: a completa (~870 a 1.520 pontos, ~13 a 23 semanas a ~65 por semana; o fim entre ~25/02 e ~06/05/2027) ou a mínima
  (~730 a 1.270 pontos; sem o pacote da frota, o degrau desenhado, as ruas da cidade grande em 1 + 1, menos variação)? E a fatia da
  semanal do vídeo? *Padrão: a completa, com o custo de cada etapa reapresentado antes dela; a obra até 75% (~65 pontos por semana, o
  medido), o resto para as outras sessões.*
- **P28.** As fotos: daqui em diante, no Git só as pranchas comprimidas, e as fotos cruas fora do OneDrive, com um teto por frente? (o
  `docs/design/fotos` tem 1,2 GB.) *Padrão: sim; as de hoje ficam onde estão.*
- **P6.** "5 vezes o tamanho": na área, contra a maior cidade grande (raio de 1.170 a 1.400), ou no raio (25 vezes a área, +3 frentes e o
  desvio dos vulcões)? *Padrão: na área.*
- **P7.** Uma megalópole em toda célula de 100 km² onde couber (fica tão comum quanto a cidade grande de hoje)? As cidades grandes vizinhas
  somem da franja dela? A queda de avião (1 em 20) vale nela? Os sítios da franja (o trem, a indústria, a base, o presídio, o aterro, a
  mina, a subestação) entram por chance, e só o aeroporto em 100%? *Padrão: sim, sim, sim; os sítios em ~60 a 80% cada.*

**Antes do fecho**
- **P1.** Os cadarços do tênis: o cinza do cabo da fiação ou o branco-sujo de cadarço velho? *Padrão: o cinza do cabo, 1 px.*
- **P2.** O papel: caderno, apostila e envelope como desenhos dentro da carteira, da mesa do professor, da mesa de escritório e do balcão
  (não existem como peça)? Onde o papel é só detalhe, só o amarelado e o úmido? O papel inteiro em ~10 a 25% conforme o prédio? *Padrão:
  sim, sim e sim (o medido vale).*
- **P3.** As caixas: a murcha ou desmanchada (mais baixa) muda a colisão e a digital: entra? A caixa de comando, o quadro elétrico e o baú
  de metal (já têm o aberto e a ferrugem) entram no "qualquer tipo de caixa"? *Padrão: não e não.*
- **P4.** As rachaduras também no relógio de ponto e nos relógios da estação, da torre e da rotatória? *Padrão: sim (a face é a mesma).*
- **P25.** O degrau entre os lotes (o corte R3): o de verdade, nas calçadas do mundo novo, no fim do M8 (8.20c, 25 a 40 M eq), ou o
  desenhado (uma faixa de 2 px) já no fecho, nas cidades de hoje (5 a 8 M eq)? *Padrão: o de verdade.*
- **P26.** Os cortes mais antigos, de antes da decoração 3 (a energia: o braço da luminária e a placa da torre), também entram? *Padrão:
  sim, na F4, se a F0 confirmar que custam pouco.*

**Antes da 8.1a (travam o mapa do mundo novo)**
- **P5.** "N faixas" é por sentido: 5 + 5 na megalópole, 3 + 3 nas avenidas da cidade grande, 2 + 2 nas ruas e nas cidades menores, 1 + 1
  nas vilas? As ruas que saem das avenidas da cidade grande: 2 + 2 (a cidade se replaneja) ou 1 + 1 (mais barato)? Dentro da megalópole,
  avenidas de 3 entre as de 5 (ideia do planejador)? *Padrão: por sentido; ruas 2 + 2; sim.*
- **P8.** "Uma avenida na diagonal e outra na vertical" no centro da cidade grande: (1) era a horizontal (a cruz de hoje, com o monumento);
  (2) a diagonal de verdade na cidade grande (8.24, +40 a 60 M eq); ou (3) também na megalópole (+75 a 95 M eq)? *Padrão: (1).*
- **P9.** "Cidades menores": a vila grande com a cruz 2 + 2 (em outubro, "cidades menores" virou vila três vezes) ou um porte novo, a
  cidade média (raio ~200 a 370, +8 a 12 pontos)? *Padrão: a vila grande.*
- **P10.** As rodovias: a malha larga (toda ligação que toca uma cidade em 2 + 2 ou 3 + 3, e ~40% das ligações só de vilas em 2 + 2; o
  resto, a vicinal simples) ou uma rede tronco nova entre as cidades, com as vilas ligando nela? A 8.6a mede os km de cada tipo. *Padrão: a
  malha larga.*
- **P11.** O intermunicipal e o de excursão: modelo novo ou só a pintura do urbano? E o de dois andares? *Padrão: modelo novo; o de dois
  andares fica de fora.*
- **P12.** Os arranha-céus até ~50 andares, com ~15% quebrados ao meio (o topo encostado na torre vizinha fica de fora)? "A torto e a rodo"
  = os escritórios, torres e prédios, lotados em toda parte, sem dois andares iguais, com o andar vazio e o desabado raros? *Padrão: sim e
  sim.*
- **P13.** A tinta: só as linhas, sem setas nem palavra no chão (elas podem vir depois); o anel da rotatória passa a branco (o padrão
  brasileiro)? *Padrão: sim.*
- **P14.** O aeroporto MEGA com 28 a 34 portões e a pista acima da do aeroporto internacional de hoje (1.024 a 1.280 blocos, contra 832 a
  992), ou duas pistas paralelas? (Viracopos tem 28 pontes; Uberlândia, 6 portões desde 07/07/2026.) *Padrão: 28 a 34 portões e uma pista
  de 1.024 a 1.280.*
- **P15.** O contraste: a elite perto do centro e das avenidas de 5, a periferia e a favela do lado oposto, a quilômetros, com ~12% de
  elite, ~38% de periferia e ~10% de favela, a favela só na megalópole e o "ponto de fronteira" (a favela colada no muro) só em parte delas?
  12 a 20 estátuas novas (as 6 de hoje se repetiriam)? E o pacote da frota (o centro antigo com a estação de relógio e o mercado municipal,
  o terminal rodoviário, a rua de comércio popular) entra, com o resto (marginais, elevado, ponte estaiada, bairro oriental, estádio,
  parque urbano, outdoors) como opcional? *Padrão: sim, sim, sim e sim.*
- **P19.** A usina: no meio do nada de verdade (uma camada que tira as vilas num raio de 2 a 3 km, só no mundo novo, +5 a 10 M eq) ou a ~1
  km das vilas e a ~3 km das cidades? ~1 a cada 500 km²; a eólica a cada 200 a 300 km²; a hidrelétrica a cada 300 a 500 km²; o urânio só
  como decoração? *Padrão: no meio do nada; sim.*
- **P21 (o limite).** O limite do mar, pelas fotos do mapa da B4. *Padrão: o que deixa a costa em −0,19.*
- **P29.** Os números do portão de desempenho (8.5g): a 1ª visita em até ~10 s; nenhuma conta por cidade parada acima de ~2 s; o FPS com a
  megalópole à vista não abaixo de ~70% do de uma cidade grande de hoje (medido na B5)? *Padrão: sim; se algum passar, parar e replanejar com
  o dono.*
- **P30.** O engarrafamento de ponta a ponta: sem passagem nenhuma, ou com um buraco a cada ~50 blocos para o jogador? E, se o PC não
  aguentar a avenida inteira parada, qual saída: menos densidade, o desenho simplificado de longe ou um mod de desempenho? *Padrão: o buraco
  a cada ~50 blocos; a saída vem com o custo, da B5.*

**Antes do M9**
- **P16.** O parque de diversões: 1 por 100 km² (fica ~3 vezes mais comum que os aeroportos) ou 1 por 100 × 100 km? Todas as atrações que
  o dono nomeou em todo parque, variando o estado e a planta? A hora do horror como área fixa? O "chapéu mexicano" é o brinquedo em forma
  de sombrero? *Padrão: 1 por 100 km²; sim; sim; sim.*
- **P17.** O parque aquático: 300 × 300 blocos, em ~20% das cidades grandes e das megalópoles? *Padrão: sim.*
- **P18.** As turbinas girando agora, como exceção à regra das animações por último, ou paradas até a fase das animações? *Padrão: feitas
  para girar, paradas em ângulos sorteados; o giro liga com uma linha quando o dono disser.*
- **P20.** O cemitério gigante com 420 a 600 blocos de lado (o real teria ~885)? Na vila, "perto da igrejinha" em ~1/4 dos casos, e nos
  outros na beira da estrada com a capelinha? *Padrão: sim e sim.*
- **P31.** A área rural (o pedido de 18/10/2026: o trator, as fazendas, os armazéns de grãos) entra no M9, junto das estruturas fora das
  cidades (+25 a 45 pontos)? *Padrão: não agora; fica no plano antigo.* **Respondida em 14/11/2026: entra na rota, no M9 (a seção 3.8).**

**Antes do M10**
- **P21 (o fundo).** O fundo do oceano: um bioma novo dentro dos 40% do Leito Seco, com a chuva ácida, a 30 a 45 blocos abaixo da costa?
  *Padrão: sim.*
- **P22.** A rodovia que cruzaria o mar some, ou vira uma ponte longa e rara? *Padrão: some.*
- **P23.** Os navios: o grande em blocos, com o de 400 m lendário? O contêiner fica nas duas escalas de hoje? O esqueleto de baleia entra? O
  naval militar e a cidade afundada (a lore é intocável)? *Padrão: sim, sim, sim, não, não.*
- **P32.** O relevo das águas: só no mundo novo (a densidade Java ligada pela chave, sem emenda nos saves velhos) ou para todos, com "mundo
  novo obrigatório" na versão da CurseForge? *Padrão: só no mundo novo.*

**Depois da rota**
- **P24.** Depois do M10: a fase do jogador primeiro, depois o plano antigo (o M4b, o M4c, o overhaul do loot, os M5 a M7) e
  as animações por último? *Padrão: sim.*

**As divergências (D1 a D6 da 1.2):** para cada uma, o dono diz qual versão vale; nada se corrige antes, e nenhuma frente depende da
resposta.

---

## 8. O que a crítica mudou

As três críticas trouxeram 73 problemas. Conferi no código e nos relatórios os que dependiam de fato: o `calcularNo` olha só a metrópole
mais perto pelo centro (Povoados.java:171-217); as ligações às 2 vizinhas até 4.000 (:106-107, :245-256); as `RegraDaX` "No jogo, nunca"
(RegraDa4R.java:14-15); a `ChaveDaQuedaNaMetropole` "desligada sempre" (:17-30); a Terra só depende do núcleo (terra/build.gradle:5); o
`MagmaToxico` queima; o ermo tem o `lake_lava_surface`; o `PRACA` em PlantaDaMetropole.java:63; o `ALCANCE_DA_RUA` e a tabela da `Mistura`
(TipoDeCarro.java:969-976, :1098-1107; Mistura.java:18-49); a pista do internacional (doc 12:138); a trinca de hoje no relógio
(gera_texturas.py:2522-2526); o seletor `tenis_poste` (IrNa4R.java:260); os números fixos da Frota (:317-322); o main sujo e as fotos (1,2
GB, 2.596 arquivos); a área rural fora da memória; e a regra dos 75% na memória. Todos se confirmaram.

**A cobertura (24)**
- Consertado: as rodovias viram a malha larga, com a rede tronco como alternativa (linha 14; P10).
- Consertado: a diagonal é da cidade grande; o P8 tem as três leituras fiéis ao texto.
- Consertado: a favela fica no lado oposto, a quilômetros; o ponto de fronteira vira PROPOSTA rara (P15).
- Consertado: saíram o "sem nome de pessoa" e o "sem pessoa real"; o texto é livre, sem marca; a pichação ilegível e os temas das estátuas
  são PROPOSTA de design.
- Consertado: a área rural, a cidade de Devils Den e os veículos funcionais na seção 6; a área rural vai à memória pela R0 (P31).
- Consertado: a regra 11 (nenhum corte calado) e a tabela 3.1.1 com o "por que ficou" de cada corte, para a mensagem ao dono.
- Consertado em parte: o pacote da frota entra no padrão (8.14c, 8.14d, a rua popular na 8.15b; a faixa de ônibus; o muro, o portão e o
  pórtico do cemitério; o farol e o quebra-mar como essenciais). O resto fica opcional, com o motivo: o "tudo" do item 7.2 é o conteúdo do
  dono, e só o "tipo de coisa do centro de São Paulo" (3.16) puxa as essenciais do centro.
- Consertado: todas as atrações nomeadas do parque em todo parque; as porcentagens viram a alternativa (P16).
- Consertado: a usina no meio do nada é o padrão (o vazio na 8.1b); a ~1 km, a alternativa (P19).
- Consertado: o precedente das "cidades menores" citado; a vila grande é o padrão (P9).
- Consertado: a garganta na 10.1; a barragem sai do vale medido.
- Consertado: a reserva dos lagos (B4), o registro na 8.4a e na 9.1, a troca do líquido, o bioma sem lava e a prova na 10.1.
- Consertado: o Toca, as Provas e a Regra de antes na 9.8a, 9.8b, 9.9 e 10.2 a 10.10.
- Consertado: a regra de parada no engarrafamento; os buracos como PROPOSTA; a passagem do jogador no P30.
- Consertado: os sítios da franja por chance; só o aeroporto em 100% (P7).
- Consertado: o degrau de verdade é o padrão (8.20c); o desenhado, a alternativa (P25).
- Consertado: a rastreabilidade (o 3.29 saiu da 8.1; o de excursão na 8.19; o 4.4 na 9.8a).
- Consertado: o escritório lotado nas torres e nos prédios; o andar vazio é PROPOSTA (P12).
- Consertado: as setas ficam de fora pelo escopo, não pela regra revogada.
- Consertado: 28 a 34 portões nos três lugares, com a divergência das fontes no P14.
- Consertado: a faixa 2 do papel, os pesos (o inteiro em ~10 a 25%) e as caixas de metal marcados como PROPOSTA (P2, P3).
- Consertado: as divergências separadas: as do projeto vão ao dono; os erros dos relatórios se corrigem aqui.
- Consertado: as lápides cenográficas são peças próprias do parque.
- Consertado: a AVENIDA_3 de dentro, a biblioteca de estátuas, o baú das motos e os pagos marcados como PROPOSTA.
- Nota: o "1 a cada 200 chunks" dos lagos de lava do ermo, que eu ia contestar, está certo: é o `lake_lava_surface` do jogo
  (ermo_de_pedra.json:45; doc 06:71).

**A técnica (25)**
- Consertado: o `calcularNo` novo confere todas as cidades pela borda e mede do ponto da vila; o `MegalopolesTest` com a prova que falha
  (8.1a).
- Consertado: o degrau (o mesmo item da cobertura).
- Consertado em parte: o filtro dos lagos sai da Terra, mas sem chave: ele lê uma lista nova do `TerrenoReservado` que só a megalópole e
  os sítios do mundo novo preenchem. O efeito é o mesmo, e a Terra não precisa de chave.
- Consertado: o mar e as lagoas no `proibido` de todos os povoados do mundo novo, e a vila da costa, na 8.1b (a 8.1 virou 8.1a e 8.1b).
- Consertado: o limite do mar e o P9 antes da 8.1a, com a espera no calendário.
- Consertado: o relevo é JSON e vale para todos; a P32 escolhe; a chave mora no núcleo; o risco 13 foi reescrito.
- Consertado: a regra 14 separa a chave do jogo das `RegraDaX` dos testes; a chave liga sozinha no mundo novo e tem as 3 provas.
- Consertado: o M9 só existe com a chave (9.1 prova num mundo velho reaberto).
- Consertado: a camada da cidade menor, se for nova, vai na 8.1b.
- Consertado: o mundo de amostra do construtor novo com os invariantes (8.1a) e o medidor das 314 linhas nele (8.23).
- Consertado: os números do portão (P29), a lista das contas por cidade (B2a), as contas por setor (B2b, 8.4b) e a 8.4 dividida.
- Consertado em parte: os guardados por bytes com o Guava; o orçamento fica PROPOSTA, medido no jogo, em vez dos 512 MB por guardado.
- Consertado: o `prediosPerto` nos 3 mods (B2a e B2b).
- Consertado: a regra 13 dos tipos novos do Carros, o teste do alcance (R0) e a margem do `Articulados.perto` (F6).
- Consertado: a pista do MEGA acima da do internacional, com a tabela no P14.
- Consertado: a B5 com a máquina sozinha, depois da B1, e as saídas para o dono.
- Consertado: a varredura das larguras (8.20a) e a 8.21 em duas.
- Consertado: a praça e o quarteirão como propriedades da planta, e o filtro pela borda de cada trecho (B3, B2a).
- Consertado: o acesso conferido inteiro contra os trilhos e as linhas (9.1).
- Consertado: o `Rodovias.chuvaAcidaEm` (F8, o D4).
- Consertado: a base 7 é a família Fi; os geradores do lab, famílias por módulo.
- Consertado: as semanas 1 e 2 refeitas no topo; os mods tocados durante a frente.
- Consertado: a prova da terra firme fora dos corredores dos rios e das lagoas (10.1).
- Consertado: a regra das fotos, com a pergunta (P28).
- Consertado: a `PinturaDaVia` é uma função, sem lista guardada.

**O custo e o processo (24)**
- Consertado: a frente em andamento termina mesmo passando dos 75%; a admissão soma o que falta às frentes em andamento (regra 10). O limite
  físico ficou em ~95 a 97%, a regra de 05/11/2026 da memória.
- Consertado em parte: as 8 frentes grandes foram divididas (a 8.4, a 8.9 em três, a 8.13, a 8.14, a 8.15, a 9.2, a 9.7 e a 10.7), e também
  as que passavam de 90 no topo (a 8.3, a 8.6, a 8.10, a 8.11, a 8.18, a 8.20, a 10.4, a 10.6); a 8.1 e a 8.21 se dividiram pela crítica
  técnica. Não adotei o teto de 75 em toda frente: a 4R fez as
  29 linhas a ~86 M eq, e dividir tudo acima de 75 somaria ~20 frentes e ~60 pontos de custo fixo. No lugar, o teto de 90, a parte 2
  declarada e a regra contra o corte calado (regras 11 e 12).
- Consertado: a regra contra o corte calado (o mesmo item da cobertura).
- Consertado: o degrau como pergunta, com os dois custos.
- Consertado: o calendário a ~65 pontos por semana, o medido, com o topo de verdade.
- Consertado: a folga de 10 a 15% por etapa, fora dos 10 a 20% do integrador; o custo do fecho vai ao dono depois da F0.
- Consertado: as ◇ com +25 a 50% de incerteza, os pontos de controle depois da 8.5g e da 9.3, o custo reapresentado por etapa e a B1 com o
  teto de 50 e o plano B.
- Consertado: o portão de desempenho (8.5g), com o custo na conta.
- Consertado: a B4 com as lagoas e os rios (+2 a 4 pontos).
- Consertado: o P6 e o P7 com o sim ao plano; o limite do mar antes da 8.1a.
- Consertado: a cidade menor decidida antes da 8.1 (o mesmo da técnica).
- Consertado: a máquina sozinha em toda medida de tempo ou FPS (regra 15).
- Consertado: a R0 e as listas de cada etapa como linhas de custo.
- Consertado: o main limpo na R0, com o hash no pedido.
- Consertado: a F1 com a trinca legível, o seletor do tênis, o dev no Toca e o alvo de 30 e o teto de 40.
- Consertado: as duas versões na seção 0 (P27).
- Consertado: o alvo e o teto em cada frente, e o custo informado a cada build e rodada (regra 4).
- Consertado: a 8.21 em duas, a da decoração no molde da autoauditoria.
- Consertado: as semanas pela fila real das famílias e a máquina medida (de 2 a 6 builds e de 7 a 10 rodadas por frente na onda 4).
- Consertado: a tabela das famílias completa (Rt, Ro, Fi, as subfamílias do Rc, os geradores) e a regra dos geradores no 3.0.
- Consertado: a B5 subiu para 25 a 35 M eq; a 9.4 foi fundida na 9.8b, que faz todos os por dentro fora das cidades.
- Consertado: a F0 só depois do `get_usage` (71% ou menos), com os leitores no Sonnet, e os relatórios salvos em `docs/` pela R0.
- Consertado: o doc novo da megalópole (e o das rodovias largas, o dos sítios e o das águas), criado nas reservas.
- Consertado: a FA, a autoauditoria curta do fecho.

**O que o revisor acrescentou, além das críticas:** a chave no núcleo (para a Terra poder lê-la na 10.1); as subfamílias do Rc, porque ele
tem 26 frentes no M8; a P26 (os cortes antigos da energia, que o levantamento deixou como ponto ambíguo); e a 8.3 dividida pela família.

**O efeito no total:** de 57 para 82 frentes, e de ~640 a 1.060 para ~870 a 1.520 pontos com tudo. O que mais pesou: as divisões (o custo
fixo de cada frente nova), o pacote da frota, a B2b, o portão, o degrau de verdade e a folga, que o rascunho não tinha. A versão mínima
(P27) volta a ~730 a 1.270.
