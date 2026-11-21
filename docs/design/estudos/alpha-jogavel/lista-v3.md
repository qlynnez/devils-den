# A lista da V3: as ações da criatura

atualizado: 20/11/2026
cobre: a 1ª tarefa da frente V3 (as ações da criatura da Alpha jogável): o rastejar procedural (os apoios e o IK de 2 ossos), cada ação em JSON (o gatilho, a duração, o laço, os quadros do trailer e os quadros mantidos depois do corte), as camadas do animador, a variação por semente, as provas (o JUnit, o pytest, a captura) e o critério dos olhos de cada uma

> O que está aqui é **PROPOSTA do agente** (os números, os nomes, os jeitos), salvo as palavras do dono: "uma criatura que persegue o
> jogador dentro do jogo" (`docs/design/03-alpha-jogavel.md:32`) e "ela volta a te perseguir" (`:41`). O pedido é o `pedidos/V3.md`; a
> arquitetura, o `plano.md` 2.1 ("As animações"); as ações do trailer, o `lab/video/criatura.py:478-621` (só lido) e o
> `levantamento-criatura.md` §5 e §6. A coluna "mantidos" se enche depois do assado (o corte dos quadros redundantes).

## 1. As regras que valem para todas

- **As ações são DADO, nunca código gerado:** um JSON por ação em `assets/devilsden_criaturas/acoes/` (o limite de 64 KB por método,
  JVMS §4.7.3), lido no recarregar dos recursos (o F3+T relê sem build) e montado com o `AnimationDefinition.Builder`.
- **Os valores são a entrada do `KeyframeAnimations`** (a convenção do formato 1 da biblioteca, o doc 21 2.4): a rotação em graus (o
  `degreeVec`), a posição pelo `posVec` (o jogo troca o Y), absolutos a partir do esqueleto reto, somados à pose do quadro.
- **A rotação passa por matriz:** o Euler Y, X, Z do trailer (nos eixos do corpo) → C·R·Cᵀ → Z, Y, X do jogo; o ângulo desenrolado quadro a
  quadro (a mesma rotação, o Euler mais perto do quadro anterior: nenhum salto de 360°).
- **Sem o giro fixo da cabeça e sem a quebra do tronco do trailer** (o contrato da V2): a `cabeca` perde o ry de base do rastejar (100°) e o
  `tronco_b` perde a quebra (38, 28, 24); o que a ação MEXE em cima disso fica (o tranco do aviso vai de 0 a +72°). O giro e a quebra vêm
  do genoma (o `AplicaFenotipo`).
- **No lugar:** a entidade anda sozinha; a ação não leva o corpo para a frente (o bote e o recuo perdem o avanço do quadril; fica a altura).
- **O corte dos quadros:** fica o quadro onde a interpolação CATMULLROM do jogo (a `Mth.catmullrom`, com as pontas presas como o
  `AnimationChannel` faz) erra mais de 0,5° (a rotação) ou 0,05 px (a posição) contra o assado; a 1ª e a última sempre ficam.
- **Só a criatura se mexe** (os props e os veículos seguem parados). **Nada com cara de padrão:** a velocidade de cada ação × 0,88 a 1,12
  pela semente, o espelho (esquerda ↔ direita) em ~1/2 das sementes nas ações tortas, a espera escolhida entre 2 a cada parada, o tremor
  com a amplitude pela semente; o andar pelo gene da V2 (a ordem dos apoios, o passo, o tempo no chão, a altura, a cadência, o manco).
  ⚑ **21/11/2026** (o conserto da revisão independente): as ações presas à fase não espelhavam e o tremor não variava; agora o LADO é fixo
  por criatura (`JeitoDasAcoes.canhota`, o sal `0xA1FA_0309L`), o mesmo no atordoado, no levantar, na base (o rastejar e as esperas, que
  passaram a espelhar) e no debater; e a AMPLITUDE do tremor × 0,7 a 1,3 pela semente (o sal
  `0xA1FA_030AL`) escala só o desvio em volta do fundo da parte do tremor (o `"tremor"` do JSON: o atordoado, o recuo, o levantar; o fundo
  é a reta entre as pontas mais a média do resto). A prova: o `JeitoDasAcoesTest` (falhou antes, passa depois). ⚑ **21/11/2026** (o pedido
  do integrador): a parte em laço do recuo e a do atordoado FECHAM nas pontas (o gerador tira a deriva dos alvos e prende as pontas como
  quadros-chave); no recuo, as mãos e os pés andavam 6 px no laço e pulavam na volta e quando a marca acabava. A prova: o
  `oLacoDoRecuoFechaNasPontas` (falhou antes, passa depois). ⚑ **21/11/2026** (a 2ª onda, o N12): o LADO vale para TODA ação espelhável (o
  sair da terra, o enterrar e o de pé passaram a espelhar; as de evento deixaram o espelho por evento): toda ação sai da base e volta a ela
  do mesmo lado, e nenhuma emenda abre o espelho (antes, a canhota abria 53,6° no fim do sair da terra e no começo do enterrar, e metade
  dos eventos abria na entrada). A prova: o `asEmendasComABaseFicamDoMesmoLado` (falhou antes, passa depois). ⚑ **21/11/2026** (a 3ª e
  a 4ª ondas): o roteiro `alpha-aa-v3` com o de pé entre duas bases (o passo 6) e o sair da terra gravado depois da troca seca da vitrine;
  o JUnit vê só a rotação dos ossos, e o IK das cadeias nas emendas das canhotas se julga no olho, na rodada (o doc 21, 7.10). A rodada
  de 21/11/2026 17:10: nas 7 emendas com a base, nenhuma troca de lado nem salto de um quadro nas canhotas (as pranchas
  `v3-emendas-fase.jpg` e `v3-emendas-evento-de-pe.jpg`, nesta pasta). A rodada DE PERTO de 21/11/2026 20:21 (`alpha-aa-v3-perto`, uma
  criatura por vez a ~3,4 blocos, a tela de 1920 × 1200): os braços um a um e as pernas passam as 7 emendas sem pulo, sem atravessar o
  corpo e sem o cotovelo virar, nos dois lados (as pranchas `v3-perto-fase.jpg` e `v3-perto-bote-de-pe.jpg`): o N13 fecha.
- **Os sais:** `0xA1FA_0300L` a `0xA1FA_033FL` (o `SaisTest`); toda semente em `long`.
- **Nenhuma geração muda:** nenhuma digital.

## 2. O rastejar procedural (o `setupAnim`, a cada quadro)

| id | o quê | onde | o número de partida | o que o teste confere |
|---|---|---|---|---|
| R-01 | os apoios | `acoes/Passada` (a conta pura) | as pernas (só no plano do trailer) e os braços de apoio do fenótipo (`Fenotipo.Braco.apoio()`, inteiros), na ordem do `Genoma.passo()`; o encaixe sem a cadeia na árvore fica de fora; nenhum apoio achado: os 6 do trailer que existirem | JUnit: a lista em 2.000 genomas (≥ 2 apoios; nenhum repetido) |
| R-02 | a fase de cada apoio | `Passada` | a ordem do gene (`ordem`, a permutação de 6, estendida a 8 pela semente) espalhada na volta: a fase do k-ésimo = k/n + o tremido de ±0,04 pela semente; o manco nunca pisa | JUnit: as fases distintas; nenhuma simetria par a par (os pares e e d nunca a meia volta exata) |
| R-03 | o passo sem escorregar | `Passada` | o pé fica no chão `noChao` da volta (0,5 a 0,8) e vai de y − S a y + S; o corpo anda **D = 2S / noChao** por volta; a fase avança pela distância de verdade (a posição da entidade de quadro a quadro, não o `limbSwing`, que satura em 5 blocos/s); S = o `comprimento` do gene (3 a 12 px) e cresce com a velocidade para a cadência não passar de 4 × a `cadencia` voltas/s (3,2 a 5,0) | JUnit: **o pé no chão parado no mundo** (o deslize ≤ 2% do passo) de 0,5 a 7,5 blocos/s; as voltas/s ≤ 5,0 |
| R-04 | o arco | `Passada` | o pé no ar sobe `altura` (2 a 6 px) num meio seno e volta de y + S a y − S (o cosseno, como o trailer); a mão gira −85° no chão e −40° no alto do arco, o pé +25° | JUnit: a altura máxima = o gene |
| R-05 | a casa de cada apoio | `Passada.casa` e `Passada.aoAlcance` | os 6 do trailer: a `CASA` do `criatura.py:480` (convertida para o jogo); os braços novos: a casa pela letra do encaixe; ⚑ a casa que passa de 0,88 do comprimento da cadeia vem para o ombro (no chão), e o meio passo de cada apoio é o que os dois extremos alcançam a 0,97 (as casas do trailer passam do alcance de alguns braços no rastejar: o Blender esticava a cadeia); o apoio de passo menor fica menos tempo no chão (noChao × S_k / S): nenhum escorrega | JUnit: o punho a ≤ 0,3 px do alvo alcançável |
| R-06 | o IK de 2 ossos | `acoes/Ik` (a conta pura), aplicado no cliente pelo `AnimadorDaCriatura` | a cadeia do encaixe (`braco_<e>_1..n`, `mao_<e>`; as pernas `coxa`, `canela`, `pe`) partida ao meio: a parte de cima (os segmentos 1..⌈n/2⌉) e a de baixo (o resto e o punho), cada uma rígida com o zigue-zague de base; a lei dos cossenos; o cotovelo para fora e para cima (o polo); a parte de cima gira pelo PLANO DE DOBRA (o da cadeia como está para o da solução: o arco mais curto perto de 180° virava a dobra); a correção composta na rotação que o quadro já tinha (o fenótipo fica) e escrita em Z, Y, X | JUnit: o punho no alvo (≤ 0,3 px quando alcança); **nenhuma virada** (a normal do plano de dobra de cada junta DOBRADA, > 8°, não inverte de um quadro ao outro: o `checar_movimento` do trailer portado; a junta quase reta não tem plano) em 300 genomas × 3 formas × 3 voltas; o maior passo de junta por quadro anotado |
| R-07 | o corpo no passo | `rastejar.json` (os ossos de FK do trailer, sem os de IK) | o `p_rastejar(u)` do trailer: a bacia baixa (−6 px, ±0,6), o tronco deitado (72°), o pescoço erguido, a cabeça e a mandíbula balançando, os braços da barriga (`c_d`, `c_e`) e os brotos se debatendo; tocado pela fase u (não pelo tempo) | pytest: o JSON contra o assado ≤ 0,5° |
| R-08 | o braço solto | `AnimadorDaCriatura` | o braço que não é apoio (inteiro): um balanço lento no 1º e no 2º segmento (±6 a 12°, 0,4 a 0,7 Hz pela semente) | os olhos |
| R-09 | a mistura | `AnimadorDaCriatura` | a velocidade < 0,15 blocos/s: a espera (a mistura de 0,25 s); o apoio planta onde está | os olhos: nenhum salto ao parar e ao andar |
| R-10 | a escalada | `AnimadorDaCriatura` | a marca ESCALANDO (o gene escala): a raiz gira −90° em X (a barriga na parede), o mesmo passo no plano da raiz | os olhos (se a semente que escala aparecer na captura) |

## 3. As ações (os JSON)

O tempo do trailer é de 24 quadros por segundo; o do jogo, em segundos (t = (q − 1)/24). "Mantidos" é a soma dos quadros-chave de todos os
canais depois do corte e o tamanho do JSON (o medido em 20/11/2026: as 16 ações, 184 KB ao todo; os ossos entre parênteses). As ações com
"+ os alvos" (o recuo, o atordoado, o levantar, o grito, o roer, o bater) levam as cadeias pelo IK do JOGO até os alvos assados (`"ik": "alvos"`):
o IK do Blender, sem polo, virava a dobra dos braços nas chaves novas (o recuo plantado, o bater, o levantar; medido no assado cru: 7, 3 e 1
juntas dobradas que viram); o IK do jogo tem o polo. As do trailer aprovadas (o sair da terra, o aviso, o bote) e o de pé ficam com a rotação do
Blender, exata, nas cadeias do trailer; a ESPELHADA de cada uma vai pelo IK dos alvos espelhados (o zigue-zague dos dois lados não é o espelho
exato).

| id | a ação (`<nome>.json`) | o gatilho (quem manda) | a duração | o laço | a fonte (quadros) | mantidos | o critério dos olhos |
|---|---|---|---|---|---|---|---|
| A-01 | `rastejar` | o andar (ESPREITA, CACA, PROCURA, FUGINDO) | 1 volta (20 quadros) | pela fase | `p_rastejar(u)`, 21 quadros | 207 (15 ossos), 8,3 KB | o corpo deitado ondula, a cabeça e a boca balançam; nenhum tique no fim da volta |
| A-02 | `espera` | parada (< 0,15 blocos/s) | 3,2 s | laço | nova: o rastejar parado com a respiração (a bacia ±0,5 px, o tronco ±2°, a cabeça ±3°, a boca abrindo devagar) | 93 (15), 4,4 KB | parada mas viva; nada mecânico |
| A-03 | `espera_baixa` | parada (a outra das 2, pela semente e pela parada) | 4,0 s | laço | nova: a bacia 3 px mais baixa, a cabeça rente ao chão farejando de um lado ao outro | 91 (15), 4,1 KB | a espreita: baixa, quieta, a cabeça varrendo |
| A-04 | `de_pe` | a marca DE_PE (o servidor) | 3,2 s | laço | `p_de_pe()` com a respiração | 321 (36), 13,5 KB | erguida, o tronco dobrado de lado, os braços pendurados |
| A-05 | `sair_da_terra` | a fase EMERGINDO (a pose EMERGING; 49 tiques) | 2,46 s | não (segura o fim) | `_acao_terra`, q1 a q60 | 961 (40), 38,1 KB | as mãos rompem o chão uma de cada vez, o corpo se puxa; nada flutua acima do chão no começo |
| A-06 | `enterrar` | a fase ENTERRANDO (a DIGGING; 40 tiques) | 2,0 s | não (segura o fim) | o `sair_da_terra` ao contrário, comprimido de 2,46 a 2,0 s | 885 (40), 35,2 KB | afunda puxada para baixo, as mãos por último |
| A-07 | `aviso` | o evento 102 (o giro; a V4: 12 a 20 tiques antes do bote; o 2º da corredora, 6) | 1,29 s (o bote corta) | não | `_acao_cabeca`, q1 a q32 | 128 (40), 6,6 KB | parada de frente, a cabeça dá o 1º tranco antes de 0,45 s e a boca abre: "achou você" |
| A-08 | `bote` | o evento 100 | 0,96 s | não | `_acao_bote`, q1 a q24, no lugar (sem os 52 px do avanço; fica a altura) | 626 (41), 25,1 KB | junta, salta com a boca a 62° e os braços abertos para a frente, pousa; não desliza para trás |
| A-09 | `recuo` | o evento 104 (a marca RECUANDO, 20 a 40 tiques) | 1,46 s; o tremor (q8 a q36) em laço enquanto a marca durar | a parte do fim | `_acao_recuo`, q1 a q36, no lugar | 204 (15) + os alvos, 8,2 KB | encolhe, cobre a cabeça com os braços, torce a cabeça para longe e treme |
| A-10 | `atordoado` | a fase ATORDOADA (80 a 160 tiques) | o cair 0,5 s; o tremor em laço de 1,5 s | a parte do fim | nova: o corpo desaba rente ao chão, os braços abertos, a cabeça caída; o tremor irregular (±2 a 4°, a cada 2 a 3 quadros) | 284 (15) + os alvos, 10,8 KB | caída e tremendo, sem parecer morta; nenhuma junta virada |
| A-11 | `levantar` | o evento 103 e a fase LEVANTANDO (20 tiques) | 1,0 s | não | nova: o tremor cresce (0 a 0,5 s), o corpo se empurra e volta ao rastejar (0,5 a 1,0 s), o fim igual ao `rastejar` em u = 0 | 225 (15) + os alvos, 8,8 KB | o aviso de 1 s: ela vai voltar; a volta ao andar sem salto |
| A-12 | `grito` | o evento 101 (o fogo; a barulhenta) | 0,8 s | não | nova: o pescoço sobe, a cabeça vai para trás, a boca a ~60°, o corpo tenso e trêmulo | 157 (15) + os alvos, 6,6 KB | o grito se vê de longe (a cabeça erguida contra o céu) |
| A-13 | `sem_efeito` | o evento 105 (o golpe na imunidade) | 0,35 s | não | nova: um tranco curto para trás e a cabeça que sacode | 55 (15), 2,9 KB | o golpe não fez nada: ela mal se mexe |
| A-14 | `roer` | o evento 106 (o abrigo, a V4 pacote 2) | 0,6 s (repete a cada evento) | não | nova: a cabeça baixa no bloco da frente, 3 mordidas com o tranco da cabeça | 92 (14) + os alvos, 4,1 KB | morde o bloco da frente |
| A-15 | `bater` | o evento 107 (o abrigo) | 0,8 s | não | nova: um braço da frente sobe e bate (o outro no espelho) | 101 (15) + os alvos, 4,5 KB | bate na porta com um braço |
| A-16 | `debater` | a fase FUGINDO (o fogo), por cima do rastejar | 0,5 s | laço | nova, só a cabeça, o pescoço, a mandíbula e os braços da barriga (a camada somada) | 73 (6), 3,1 KB | foge se debatendo |

**A mistura:** a ação entra em 0,08 a 0,15 s e sai em 0,15 a 0,25 s (o `"mistura"` do JSON); a locomoção e a espera ficam com o resto do peso
(tudo SOMA no `KeyframeAnimations`: o peso é o `f` do `animate`). O apoio do IK vale com o peso da locomoção.

**A cabeça presa no jogador:** o `cabecaYaw` e o `cabecaPitch` viram um giro no MUNDO (em volta do vertical e do lado), repartido no
`pescoco_a` (25%), no `pescoco_b` (30%) e na `cabeca` (45%), com o teto de ±70° e ±35°; desligada nas ações que mandam na cabeça (o
`"cabeca": "acao"` do JSON).

## 4. O formato das ações (o formato 1; vai ao doc 21)

```
{"devilsden": {"formato": 1, "acao": "<nome>", "fonte": "lab/video/criatura.py", "sha256": "<do criatura.py>", "gerador": "lab/criaturas/acoes.py"},
 "duracao": <s>, "laco": {"de": <s>, "ate": <s>} | true | false, "qps": 24, "interpolacao": "catmullrom",
 "mistura": {"entra": <s>, "sai": <s>}, "cabeca": "jogador" | "acao", "apoios": true | false, "espelhavel": true | false, "camada": "corpo" | "soma",
 "ossos": {"<osso>": {"rotacao": [[t, x, y, z], ...], "posicao": [[t, x, y, z], ...]}, ...}}
```

## 5. As provas

| id | a prova | onde | o que passa |
|---|---|---|---|
| P-01 | toda ação lê e monta do JSON | JUnit `AcoesDaCriaturaTest` (o leitor puro) e o log do jogo ("as ações: N lidas, 0 recusadas") | as 16; nenhum número inválido; os ossos com os nomes do contrato (`Ossos`); o tempo em ordem; o tamanho de cada JSON anotado |
| P-02 | o JSON contra o assado | pytest `lab/criaturas/test_acoes.py` | ≤ 0,5° e ≤ 0,05 px em todo quadro do assado |
| P-03 | nenhuma virada de junta | pytest (as ações, no espelho do jogo do `corpo.py`) e JUnit (o rastejar, 2.000 genomas) | 0 viradas; o maior passo de junta por quadro anotado (o trailer: 18,8 cm no rastejar, 22,9 ao sair, 68,4 no bote, 39,3 no recuo) |
| P-04 | o pé que não escorrega | JUnit `PassadaTest` | o deslize ≤ 2% do passo, de 0,5 a 7,5 blocos/s; as voltas/s ≤ 5 |
| P-05 | as ações no jogo | a captura curta (o `gravar` da E1 pacote 2) no mundo `teste_alpha_v3`, a folha de ~12 quadros por ação | os olhos: o critério da coluna da tabela 3 |
| P-06 | o bote com o aviso, de noite | a mesma captura, SEM a visão noturna, no brilho padrão | o aviso se vê antes do bote |
| P-07 | os erros | o log da rodada | nenhum "Invalid rotation", "Failed to load model", NaN nem exceção nossa |

**O medido (20/11/2026; o detalhe no doc 21, 7.9):** P-01 as 16 lidas e montadas (no jogo: "16 lidas, 0 recusadas"); P-02 todo canal a ≤ 0,5°
e ≤ 0,05 px do assado (27 testes do lab verdes); P-03 0 viradas nas 16 ações e nas espelhadas (3 formas, 24 qps) e no rastejar (300 genomas
no corpo do trailer e 300 árvores inteiras da V2, 3 voltas a 60 qps), o punho a 0,000 px do alvo alcançável em 177.112 casos; P-04 o deslize
0,0000% do passo de 0,5 a 7,5 blocos/s e a cadência ≤ 5,00 voltas/s; P-05 a P-07 as 3 rodadas `alpha-v3` (13:06, 13:14, 13:22): o mundo
criado, 0 erros, as 20 gravações em vídeo e folha (fora do Git: `C:\Users\pedro\.devilsden-build-alpha-v3\run\saida\v3_<ação>\`).
