# A lista da V2 (a variedade da criatura): o que entra e o que o medidor confere

atualizado: 20/11/2026
cobre: a lista da frente V2 da Alpha jogável (o pedido em `pedidos/V2.md`; o plano, a 2.1 "A noite como jogo" 8 e 11 e a 3.2): o pacote 1 (a conta pura, no lado comum: o genoma da Alpha com os 27 eixos, a assinatura grossa, a memória por jogador e a escolha da semente, os 5 temperamentos, o timbre, as marcas da volta mudada no formato 2, o crescer pelas noites e o fenótipo), cada linha com o id, o nome, o onde, a chance, as variações, o mínimo e o teto que o medidor confere e o medido; o pacote 2 (as partes e as pranchas) acrescenta as linhas dele no fim

**O pedido do dono** (19/11/2026, `docs/design/03-alpha-jogavel.md`): "Para evitar a repetitividade [...] para os inimigos, isso também se
aplique" (`:44-47`); "o vírus [...] consegue gerar matéria biológica ou [...] consumir recursos ali para crescer e se expandir" (`:50-51`); "as
formas mais bizarras, mais grotescas, e que não exista um padrão na modelagem 3D [...] o jogador nunca vai conseguir ver a mesma criatura duas
vezes, e se ver vai ser um evento extremamente raro" (`:52-55`); "ela volta a te perseguir" (`:41`). **Tudo o mais aqui é proposta do agente.**

**Como ler uma linha.** O id; o nome; o onde (o campo do `Genoma` ou a classe); a chance (os pesos do sorteio, em %); as variações; o
mínimo e o teto da frequência que o medidor confere (o `VariedadeDaCriaturaTest`, 10.000 genomas de sementes ao acaso, a semente do sorteio
fixa); o medido. **A regra** ([[nada-com-cara-de-padrao]]; o pedido, 4.9): nenhum traço em 100% e nenhum em 0%; o traço comum entre 5 e 80%;
o timbre da família de 60 a 80%; cada temperamento de 5 a 35% (a silenciosa de 5 a 10%). **Os raros** (as palavras do pedido: "0 e 2 cabeças
raras", "os gigantes raros", "o vestígio do hospedeiro (raro)") têm a faixa deles, abaixo de 5%, escrita na linha (⚑ raro).

**As perguntas** que seguem o padrão do plano até a resposta, cada uma trocável numa linha (as constantes `Q14_...`, `Q26_...`, `Q27_...`,
`Q30_...`, `Q31_...` do `Genomas`): Q14 sim (a volta mudada e o crescer pelas noites); Q26 sim (os 5 temperamentos); Q27 sim, como chance (o
timbre em 60 a 80%); Q30 os 3 planos da Alpha e as cabeças raras já; Q31 sim, raro (o vestígio).

## O sorteio (a conta pura)

- **Tudo sai da semente** (`long`, nunca `double`): `Genomas.sortear(semente)`. Cada grupo de genes tem o seu sal (`0xA1FA_0200L` a
  `0xA1FA_0227L`, a faixa da V2 no `SaisTest`), e o fluxo de cada grupo é um SplitMix64 próprio: um gene novo, depois, não muda os outros.
- **O sorteio do genoma não depende da noite.** O cliente só recebe a semente e refaz o genoma igual. **O crescer pelas noites** está na
  ESCOLHA da semente (V2.40): a V5 pede ao `Assinaturas.escolher(base, noite, memória, contexto)` e ele aceita cada candidata com o peso da
  noite (a amostragem por rejeição). Por isso o medidor dos 10.000 é o sorteio "puro" (a noite do meio, ~15), e o V2.40 mede cada noite.
- **A idade puxa o resto** (a coerência: a jovem pequena, de poucos braços e rápida; a velha grande, de muitos braços e lenta): o tamanho, o
  número de braços, o comprimento, a massa, os tumores, a velocidade e o tom da voz leem a idade.

## Pacote 1: o genoma da Alpha (os eixos)

| id | o nome | o onde | a chance | as variações | o mínimo e o teto (o medidor) | o medido |
|---|---|---|---|---|---|---|
| V2.1 | o plano do corpo | `plano` | o trailer 62, a aranha de braços 21, a arrastada sem pernas 17 | o trailer (o tronco quebrado, 2 pernas e os braços); a aranha (só braços, 6 a 8 apoios, o tronco suspenso, sem pernas); a arrastada (sem pernas, a metade de baixo é massa, puxa-se com 2 a 4 braços) | o trailer 55 a 70; a aranha 16 a 26; a arrastada 12 a 22 | |
| V2.2 | a idade | `idade` | jovem 30, adulta 45, velha 25 | puxa o tamanho, os braços, o comprimento, a massa, os tumores, a velocidade e o tom | jovem 24 a 36; adulta 38 a 52; velha 19 a 31 | |
| V2.3 | o tamanho | `escala` (0,70 a 1,40) | a faixa pela idade (jovem 28/32/30/9/1; adulta 8/20/44/24/4; velha 3/10/32/45/10), uniforme dentro dela | pequena 0,70-0,85; média-pequena 0,85-0,95; média 0,95-1,10; grande 1,10-1,25; gigante 1,25-1,40 | pequena 8 a 18; média-pequena 16 a 27; média 30 a 44; grande 19 a 31; **gigante 2,5 a 7 (⚑ raro)** | |
| V2.4 | a caixa | `largura()`, `altura(dePe)` | a escala | a largura 0,9 × a escala, com o teto 0,99 (passa na porta de 1 bloco: a caixa não segue o desenho); a altura 1,25 (rastejando) ou 2,2 (de pé) × a escala | a largura ≤ 0,99; rastejando de 0,875 a 1,75; de pé > rastejando | |
| V2.5 | a velocidade | `velocidade` (0,92 a 1,08, a faixa da V0) | pela idade: jovem 1,00-1,08, adulta 0,95-1,05, velha 0,92-1,00 | × a velocidade de partida (a V4 dá a da caçada) | dentro de 0,92 a 1,08; a média da jovem > a da velha | |
| V2.6 | o número de braços | `bracos.size()` (2 a 9) | o trailer 2:6, 3:10, 4:17, 5:20, 6:19, 7:13, 8:9, 9:6 (a jovem −1 e a velha +1 em 30%); a aranha 6 a 8 apoios (35/40/25) + 1 sem apoio na nuca ou no peito em 25%; a arrastada 2 a 4 apoios (35/40/25) + 1 em 30% | as faixas 2-3, 4-5, 6-7, 8-9 (as da assinatura) | 2-3: 14 a 27; 4-5: 23 a 36; 6-7: 27 a 40; 8-9: 11 a 23; cada número de 2 a 9 > 0 | |
| V2.7 | os encaixes | `Braco.encaixe` (12) | sem repetir, pelos pesos do plano, × 1,5 do lado do gene `lado` (× 0,75 do outro) | os 6 do trailer (`a_e`, `a_d` os ombros; `b_e`, `b_d` as costas baixas; `c_d`, `c_e` a barriga) e 6 novos (`d_e`, `d_d` as costas altas; `e_e`, `e_d` o quadril; `f` a nuca; `g` o peito) | cada encaixe com braço em 5 a 80% das criaturas | |
| V2.8 | o apoio | `Braco.apoio` | o trailer: os braços em a, b e e; a aranha: todos menos f e g; a arrastada: os de a, c e g | os apoios do passo (a V3): o trailer ainda tem as 2 pernas | a aranha com 6 a 8 apoios; a arrastada com 2 a 4 | |
| V2.9 | as juntas | `Braco.segmentos` (2 a 6) | por braço: 2:10, 3:22, 4:33, 5:22, 6:13 | o trailer tem 4 (a, b) e 3 (c) | 2: 7 a 13; 3: 18 a 26; 4: 28 a 38; 5: 18 a 26; 6: 10 a 16 (dos braços) | |
| V2.10 | o comprimento | `Braco.comprimento` (0,60 a 1,60 × o do encaixe) | por braço, a faixa pela idade (jovem 30/50/20; adulta 22/50/28; velha 15/45/40) | curto 0,60-0,85; médio 0,85-1,20; longo 1,20-1,60; a referência: 21 px (a, b, d, e), 8 px (c), 12 px (f, g) | curto 17 a 28; médio 42 a 55; longo 23 a 34 (dos braços) | |
| V2.11 | a grossura | `Braco.grossura` (0,70 a 1,40) | por braço, uniforme | fina, média, grossa (terços) | cada terço 28 a 39 (dos braços) | |
| V2.12 | a abertura | `Braco.aberturaFrente`, `aberturaLado` | por braço, uniforme | ±25° para a frente e para trás; ±20° para o lado | — (contínuo; o fenótipo a usa) | |
| V2.13 | as mãos | `Braco.dedos` (2 a 8), `Maos` | a base da criatura 2:8, 3:17, 4:25, 5:22, 6:15, 7:8, 8:5; cada braço −1, 0 ou +1 (25/50/25); o comprimento dos dedos 1,5 a 6 px; em leque 60%; com unha 50% | poucos (2-3), médios (4-5), muitos (6-8) | poucos 20 a 33; médios 39 a 53; muitos 22 a 35 (dos braços); o leque 54 a 66; a unha 44 a 56 | |
| V2.14 | a quebra: onde | `quebra.onde` | nenhuma 8, a cintura 37, o peito 33, as duas em "Z" 22 | a nenhuma é o tronco reto (nem o tronco quebrado em 100%) | nenhuma 5 a 12; cintura 31 a 43; peito 27 a 39; as duas 17 a 27 | |
| V2.15 | a quebra: quanto | `quebra.quanto` (20 a 110°) | uniforme | as faixas 20-50, 50-80, 80-110 | cada faixa 26 a 36 (das criaturas) | |
| V2.16 | a quebra: para onde | `quebra.direcao` | a frente 45, o lado 35 (a esquerda e a direita, metade cada), trás 20 | — | frente 36 a 47; lado 27 a 38; trás 14 a 23 (das criaturas) | |
| V2.17 | a torção | `quebra.torcao` (−60 a 60°) | uniforme no tamanho, o sinal ao acaso | 0-20, 20-40, 40-60 | cada terço 28 a 39 | |
| V2.18 | a cabeça: quantas e onde | `cabeca.numero`, `cabeca.lugar` | 0 cabeças 3 e 2 cabeças 3 (⚑ raras); o lugar: em cima 52, no peito 16, nas costas 16, pendurada abaixo 16 | o traço junto: em cima, no peito, nas costas, pendurada, duas, nenhuma (só a boca no tronco) | em cima 43 a 55; no peito, nas costas e pendurada 11 a 19,5 cada; **duas 1,5 a 5 e nenhuma 1,5 a 5 (⚑ raras)** | |
| V2.19 | o giro da cabeça | `cabeca.giro` (60 a 180°, o sinal ao acaso) | 60-90: 20; 90-120: 28; 120-150: 28; 150-180: 24 | o "rolar" em torno do eixo da frente (o trailer: 100 rastejando, 125, 150 de pé, 160 no teto) | 60-90: 15 a 24; 90-120: 22 a 32; 120-150: 22 a 32; 150-180: 18,5 a 28 (das criaturas) | |
| V2.20 | o pescoço | `cabeca.pescoco` (0 a 5 segmentos), `cabeca.pescocoPx` (0 a 12 px) | 0:8, 1:16, 2:30, 3:22, 4:15, 5:9; 1,6 a 2,8 px por segmento, o teto 12 | o trailer: 2 segmentos, 5,8 px | 0: 7,5 a 14; 1: 11,5 a 19,5; 2: 24 a 34; 3: 17 a 26; 4: 11 a 18,5; 5: 6 a 11,5 | |
| V2.21 | a boca | `boca.tipo`, `boca.angulo` | pendurada 45 (10 a 60°), partida em duas 20, vertical no peito 15, nenhuma 20; sem cabeça, sempre a do peito | — | pendurada 38 a 49; partida 15 a 24; no peito 13,5 a 22; nenhuma 15 a 24 | |
| V2.22 | a massa | `massa` (0,75 a 1,35) | a faixa pela idade (jovem 35/50/15; adulta 22/48/30; velha 15/45/40) | magra 0,75-0,90; média 0,90-1,10; inchada 1,10-1,35 (a grossura do tronco) | magra 19 a 30; média 42 a 54; inchada 23 a 33 | |
| V2.23 | os tumores | `tumores` (0 a 12) | 0:14, 1:8, 2:9, 3:9, 4:9, 5:9, 6:8, 7:7, 8:7, 9:6, 10:5, 11:4, 12:5; a jovem −2 e a velha +2 em 40%; cada um num osso (o tronco, o quadril, o pescoço, a cabeça, o 1º segmento de um braço), 1,5 a 6 px, 4 peças | 0, 1-3, 4-7, 8-12 | 0: 10 a 22; 1-3: 20 a 33; 4-7: 26 a 40; 8-12: 20 a 34 | |
| V2.24 | o lado | `lado` | a esquerda 30, a direita 30, os dois 20, nenhum 20 | onde vão a massa, os tumores, os brotos e os braços a mais (× 1,5 do lado) | esquerda 25 a 35; direita 25 a 35; os dois 16 a 24; nenhum 16 a 24 | |
| V2.25 | a forma (os caroços da V1) | `forma` (0 a 2) | pelo lado: a esquerda dá a B (a massa à esquerda), a direita a C (a massa à direita), nenhum a A, os dois uma das 3 | os 47 caroços do trailer | A 22 a 32; B 31 a 42; C 31 a 42 | |
| V2.26 | o ritmo do passo | `passo` | a ordem dos apoios (0 a 719, uniforme); o tempo no chão 0,5 a 0,8; o passo 3 a 12 px (curto 3-6: 33, médio 6-9: 40, longo 9-12: 27); a altura 2 a 6 px; a cadência (curto 1,00-1,25, médio 0,90-1,10, longo 0,80-1,00); manca (um apoio que nunca toca o chão) 15 | o andar da assinatura: curto e rápido, médio, longo e lento, manco | curto 23 a 33; médio 29 a 40; longo 18,5 a 28; manco 11,5 a 18,5 | |
| V2.27 | a espinha | `espinha` | as vértebras saltadas 0:22, 1-4:38, 5-10:40 (uniforme dentro); os espinhos de 1 a 4 px em 65% das que têm vértebra; as costelas para fora 30 | — | 0: 17 a 27; 1-4: 32 a 44; 5-10: 34 a 46; os espinhos 45 a 57; as costelas 25 a 35 | |
| V2.28 | os brotos | `brotos` (0 a 3) | 0:28, 1:36, 2:24, 3:12; nos encaixes sem braço, × 2 do lado do gene; o crescimento de partida 0,10 a 0,90 | crescem na volta (V2.36) | 0: 22 a 34; 1: 30 a 42; 2: 19 a 29; 3: 8,5 a 15,5 | |
| V2.29 | a pele: o preto e a umidade | `pele` | a textura 0 a 7 (o pacote 2 usa o resto pelo número de texturas da V1); o preto 0 a 1 (o sRGB de ~15 a ~40, sempre preta: a lore); a umidade 0 a 1; as manchas 10 a 40 | terços do preto e da umidade | cada textura 9 a 16; cada terço 28 a 39 | |
| V2.30 | a voz (a V6 lê) | `voz` | a faixa: os estalos 27, a respiração 26, o gemido 25, a áspera 22; o tom 0,75 a 1,25 pela idade (jovem 0,95-1,25, adulta 0,85-1,15, velha 0,75-1,05); o ritmo 0,7 a 1,3; o som do passo molhado 40, seco 30, estalado 30 | a faixa da assinatura | estalos 22 a 32; respiração 21 a 31; gemido 20 a 30; áspera 17,5 a 27; o passo molhado 34 a 46, seco e estalado 25 a 35 | |
| V2.31 | o timbre de alarme da família | `voz.timbreDaFamilia` | 70 | as outras com o alarme só delas (`voz.alarme`, 0 a 15: a V6 escolhe o pedaço) | **60 a 80** (o pedido) | |
| V2.32 | os temperamentos | `temperamento` | a que espreita 25, a corredora 24, a paciente 22, a barulhenta 21, a silenciosa 8 | o comportamento é da V4, o som da V6; a silenciosa nunca nas noites 1 e 2 (V2.40) | **cada um de 5 a 35**; espreita 20 a 30; corredora 19 a 29; paciente 17,5 a 27; barulhenta 16,5 a 26; **silenciosa 5 a 10** | |
| V2.33 | a que escala | `escalador` | a aranha 70, o trailer 30, a arrastada 15 | a navegação da aranha (a V4) | 30 a 41 | |
| V2.34 | a que cava | `cavadora` | a arrastada 70, o trailer 40, a aranha 15 | cava até o jogador num buraco fechado (a V4) | 34 a 46 | |
| V2.35 | o vestígio do hospedeiro (Q31) | `vestigio` | a bota 1,5, o capacete 1,5, a alça de mochila 1,0; preto, num osso | o resto do corpo de onde o vírus nasceu | **algum 2,8 a 5,5 (⚑ raro)**; a bota e o capacete 0,7 a 2,5; a alça 0,4 a 1,8 | |

## Pacote 1: a volta mudada (as marcas, o formato 2)

| id | o nome | o onde | a regra | o mínimo e o teto | o medido |
|---|---|---|---|---|---|
| V2.36 | o formato da volta | `Marcas` (o `COMPOUND_TAG` sincronizado) | `formato` 2; `voltas`; `membros` (12 bytes, por encaixe: 0 como o genoma, 1 toco, 2 broto, 3 toco novo); `cresce` (12 bytes, 0 a 100); `crosta` (0 a 100); `queimas`; `grandes`. O formato 1 da V0 (só as voltas) se lê igual | a volta vazia e a da V0 lidas sem erro; a cópia nova a cada mudança | |
| V2.37 | a marca do atordoar | `Marcas.aoAtordoar(volta, genoma, causa)` (a V4 chama no começo do atordoado) | o fogo: a crosta +20 a 40 (o teto 100); o dano grande: um braço inteiro vira toco novo (nunca o último inteiro); o acumulado e o sol: nada na hora | o fogo sempre muda a crosta até 100; o dano grande sempre tira um braço se houver 2 ou mais inteiros | |
| V2.38 | a marca do levantar | `Marcas.aoLevantar(volta, genoma)` (a V4 chama no LEVANTOU, no lugar do `maisUmaVolta`) | +1 volta; o toco novo vira toco; e UM crescimento, na ordem: o toco de antes vira broto (15 a 30%); senão um broto que volta cresce +20 a 40 (no 100, o braço voltou inteiro); senão um broto do genoma cresce; senão nasce um broto num encaixe livre | ≥ 99% das voltas mudam o que se vê ("ao voltar do atordoamento ela não é a mesma") | |
| V2.39 | o determinismo das marcas | — | cada escolha sai da semente e do número de voltas (nada do `RandomSource`): o cliente e o diretor (o `EstadoDaNoite`) recebem o mesmo | a mesma sequência de causas dá a mesma volta | |

## Pacote 1: a noite, a assinatura e a memória

| id | o nome | o onde | a regra | o mínimo e o teto | o medido |
|---|---|---|---|---|---|
| V2.40 | o crescer pelas noites (Q14) | `Assinaturas.escolher` (o peso da noite) | a complexidade (o tamanho, a massa e os tumores, os braços, a idade, de 0 a 1) pesa contra na noite 1 e a favor da noite 30 em diante, passando pelo neutro na ~15; a candidata é aceita com o peso (a rejeição) | a média do tamanho, dos tumores e dos braços sobe da N1 à N30; em toda noite, nenhum traço do tamanho, da massa e dos braços em 0% ou 100% | |
| V2.41 | a silenciosa nunca na N1 e N2 | `Assinaturas.escolher` | a candidata silenciosa é recusada nas noites 1 e 2 | 0 silenciosas na N1 e na N2; na N3, 5 a 12% | |
| V2.42 | a assinatura grossa | `Assinaturas.de(genoma)`, `Genomas.assinatura(semente)` | 9 eixos de 6 bits num `long` (a versão 2 no byte de cima): o plano (3), a faixa de braços (4), a de tamanho (5), a cabeça (a forma e o giro: 21), o lado (4), a quebra (onde, quanto e para onde: 28), o andar (4), o temperamento (5), a faixa da voz (4) | o produto ≥ 10^6 (11.289.600); o efetivo pelos pesos (1/Σp², pela colisão de ≥ 10^6 genomas) anotado | |
| V2.43 | a distância em eixos | `Assinaturas.distancia(a, b)` | quantos dos 9 eixos diferem | 0 a 9; a de si mesma 0 | |
| V2.44 | a memória por jogador | `Assinaturas.Memoria` | todas as assinaturas que o jogador viu, na ordem (8 bytes cada: o `long[]` para o `EstadoDaNoite`); as últimas 24 para a distância | lida e gravada sem perder nada | |
| V2.45 | a escolha da semente | `Assinaturas.escolher(base, noite, memoria, contexto)` | até 2.048 candidatas: o peso da noite, a silenciosa, o contexto da V5 (a que escala, a que cava, a pegada ≤ X, sem as gigantes), nunca uma assinatura já vista, nunca o temperamento da última, ≥ 3 eixos de diferença de cada uma das últimas 24; o que não achar, a melhor com a folga dita (`Escolha.folga`) | **0 repetidas em 100.000 nascimentos simulados**; 0 temperamentos repetidos em seguida; a folga da distância anotada | |
| V2.46 | os filtros do contexto | `Assinaturas.ESCALA`, `CAVA`, `SEM_GIGANTES`, `pegadaAte(x)` | os pedidos da V5 | cada filtro deixa passar só quem tem o gene; a escolha com o filtro ainda acha | |
| V2.47 | a pegada | `Genoma.pegada()` (blocos) | a largura do corpo rastejando: 1,97 × a escala × o braço dos apoios × o plano (a aranha 1,15, a arrastada 0,85); estimativa, o pacote 2 mede | de ~1,0 a ~3,3 blocos | |
| V2.48 | o alcance do desenho | `Genoma.alcance()` (blocos) | 1,0 + 0,8 × o quanto o braço mais longo passa de 1 (+ 0,3 na aranha), × a escala | de 0,7 a ~3 blocos; ≥ a metade do corpo além da caixa | |

## Pacote 1: o fenótipo

| id | o nome | o onde | a regra | o mínimo e o teto | o medido |
|---|---|---|---|---|---|
| V2.49 | o fenótipo | `Fenotipo.de(genoma, volta)` | o genoma (e a volta) → os ajustes dos ossos do trailer (o visível, os graus, os px, a escala), os braços (o encaixe, a âncora, os segmentos com o comprimento e a grossura em px, a mão, o estado), as partes novas das famílias (o nome único, a família, a peça, a âncora, o lugar na superfície do osso, a escala, o giro) e a pele | os nomes únicos; nenhum número infinito; a escala 0 nunca (o "não existe" é o visível falso) | |
| V2.50 | nenhum traço do fenótipo em 100% | — | as famílias de partes (os tumores, a espinha, os brotos, a 2ª cabeça, as bocas, o vestígio, a massa da arrastada) e os ossos escondidos | cada família presente em mais de 0% e menos de 100% das criaturas | |
| V2.51 | a volta no fenótipo | `Fenotipo.de(genoma, volta)` | o toco e o broto no lugar do braço; os brotos crescidos; as placas da crosta (a placa k sempre no mesmo lugar); a umidade menor com a crosta | o braço que vira toco some e o toco aparece; a crosta de 100 dá 10 placas | |

## Pacote 2 (as partes e as pranchas; o outro subagente acrescenta)
