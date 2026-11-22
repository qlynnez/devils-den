# A AA-1a: a autoauditoria da Alpha no mundo e na medida (o anel 1 e o som)

atualizado: 21/11/2026
cobre: a 1ª parte da autoauditoria da Alpha jogável (o pacote 1 da AA, cortado pelo integrador em 21/11/2026): o medidor na parte que só o mundo e a medida provam (as criaturas V0 a V6, o loot L0 a L3, o som S0 a S2, a estação E1 e os contratos R-A), o censo dos baús e do loot, as noites medidas com tudo junto e sem shader, o jogador sintético de novo, nada no disco ao meio-dia, o custo do tique, os achados com a prova, a frente dona e o conserto sugerido, e o que não foi feito

> Tudo aqui é medida e julgamento do agente da AA-1a; as metas são as PROPOSTAS do plano (a 2.1) e das listas, não números do dono. O que o
> dono pediu: "o jogador, ele tem que ter medo da noite" ([[../../03-alpha-jogavel]], `:39`). Os consertos não são da AA: voltam aos MESMOS
> agentes das frentes, pelo integrador. A leitura do CÓDIGO do mesmo corte é do workflow da revisão independente (em paralelo); aqui, só o
> que o mundo e a medida provam.

## 1. A base e o corte

- **O main medido:** `71ad5ffc` (o 13º expresso, verde em 21/11/2026 às 01:17: 1.510 casos, o GameTest 72/72, as 79 digitais iguais).
- **O ramo:** `alpha-aa` (o worktree `C:\Users\pedro\.devilsden-build\wt-alpha-aa`, sem fotos e sem vídeo pelo sparse checkout; a pasta de
  build `C:\Users\pedro\.devilsden-build\wt-alpha-aa-build`, fora do OneDrive). Só arquivos novos: os roteiros `alpha-aa-*`, este relatório
  e as pranchas `aa-1a-*.jpg`.
- **O corte (o integrador, 21/11/2026):** a AA-1a é o anel 1 e o som, já inteiros no main (V0 a V6, L0 a L3, S0 a S2, a E1 e a R-A). Os
  gráficos (a G0, a G1, a G3 e a G0b), as noites com o shader, a 2ª noite do dono, as pranchas do dono e o kit de escuta final são a AA-1b.
- **Sem shader e sem Sodium** em toda rodada (nenhuma com `-Pdevilsden.render`); o Sound Physics Remastered 1.5.1 ligado pela chave
  `-Pdevilsden.som` (o eco, como o pack vai: a S1).

## 2. Como foi medido

| o quê | o roteiro ou a chamada | o mundo (a semente) | a trava |
|---|---|---|---|
| o jogador sintético (as 5 políticas, 104 caçadas cada) | `DEVILSDEN_CALIBRACAO=1`, o `:dev:runGametest` pela `vaga_de_build.sh` (os 72 GameTests do trem juntos) | o mundo plano do GameTest | a vaga1 |
| 4 noites medidas (o ermo parado, o ermo foge, a avenida foge, o mercado parado), a N3 forçada, o modo de medida | `alpha-aa-noites` | `medida_alpha_aa_2` (20261003) | a máquina sozinha |
| o custo do tique (0, 5 caçando o parado, 5 e ele fugindo, 0 de novo) | `alpha-aa-tique` | `medida_alpha_aa_2` | a máquina sozinha |
| a 1ª noite de um mundo novo, nada forçado, o golpe de verdade (depois do A-08, 20:42) | `alpha-aa-noite1` | `medida_alpha_aa_3` (20261003) | a máquina sozinha |
| o ermo bate (a espada) e o abrigo posto na N5; a marca do posto que sai e volta com o chunk (depois do A-08, 20:55) | `alpha-aa-noites-b` | `medida_alpha_aa_4` (20261003) | a máquina sozinha |
| o censo (6 lugares), o vasculhar, a cama, as Ruínas, as vitrines dos veículos, a criatura de dia e de noite | `alpha-aa-dia` | `medida_alpha_aa_1` (20261003) | a fila do cliente |
| o censo numa semente que nenhuma frente usou e os lugares raros (depois do A-08, 20:28) | `alpha-aa-censo2` | `medida_alpha_aa_5` (20261122) | a fila do cliente |
| os lugares raros e os pátios na semente das frentes (depois do A-08, 20:35) | `alpha-aa-raros` | `medida_alpha_aa_6` (20261003) | a fila do cliente |

Sem o jogo, depois: `lab/calibra_noite.py` (as noites, o sintético, o tique, o tempo presa), `lab/conta_loot_moveis.py` e
`lab/entidades_no_save.py` (o save), e dois leitores só desta auditoria, fora do Git (o resumo do log e o leitor das estruturas, dos
contêineres e das tabelas do save).

## 3. O medidor (a parte do mundo)

**Quantas linhas:** as 17 listas do corte (sem a G0, que é da AA-1b, e sem a P0, a publicação) têm **836 linhas**; **304 são do mundo ou de
uma medida** (M) e 532 só de teste de código (T: a JUnit, o GameTest, o compilador; o trem as prova verdes no `71ad5ffc`, 1.510 casos e o
GameTest 72/72, e o GameTest de novo nesta auditoria, 72 de 72, a seção 6). A conta por lista (a classificação, 21/11/2026):

| as listas | as linhas | M | T |
|---|---|---|---|
| V0, V1, V2, V3, V4 (o abrigo e a caça), V5, V6 | 297 | 58 | 239 |
| L0, L1-p1, L1-p2, L2, L3 | 461 | 206 | 255 |
| S0, S1, S2 | 56 | 20 | 36 |
| E1 | 22 | 20 | 2 |

(as linhas da L1-p2 são os 282 móveis da tabela dela; a L0 não tem linha M: o censo dela fica no `/dd loot censo`, a seção 4)

**Conferidas de novo no mundo de hoje** (o ✓ e o ✗ são do medido aqui; o "—" diz por que não se refez):

### 3.1 As criaturas (V0 a V6: 58 linhas M)

| a linha | o que o mundo prova | hoje | a prova |
|---|---|---|---|
| V0-05 o desenho a 96 blocos | a vitrine vista a 40, 64 e 96 | — (a JUnit prova o corte a 95,9 e 96,1; uma foto a 96 blocos não decide um pixel) | — |
| V0-25 o diretor mínimo | o contar ao meio-dia 0 e à meia-noite 1; a 24 a 64 blocos; na luz 0 | ✓ (à meia-noite `vivas=1`, CACA; ao meio-dia `vivas=0`; o nascer a 27,9 a 59,9, a luz 0) | as noites, a 5.1 |
| V0-26 o estado da noite | a caçada, o salto de 2.000, o meio-dia e a volta: 0 vivas; 0 no disco | ✓ (2 invocadas caçando, o salto de 2.000, o meio-dia, a volta: `vivas=0`; 0 no disco) | o `alpha-aa-dia`; a seção 7 |
| V0-27 a regra | o `desligar` recolhe | ✓ para as do diretor ("o diretor recolhe as ativas no próximo tique"); a invocada pelo `/dd criatura invocar` (não é do diretor) ficou caçando 5 s depois: o esperado, só o dev invoca | o `alpha-aa-dia` |
| V0-28 o desenho | nenhum "Failed to load model"; a vitrine | ✓ (0 em todas as rodadas; a vitrine de 6, "as formas abccab; 6 assinaturas distintas", desenhada de noite) | os logs; `aa-1a-vitrine.jpg` |
| V0-29 o `/dd criatura` | as linhas `[dd] criatura` | ✓ (o contar, o diretor, a medida, a noite, o registrar, o tique, o invocar) | os logs |
| V1.13, V2.63, V2.64 as pranchas do lab | fora do jogo | — (não são do mundo: o lab) | — |
| V1.16 a biblioteca no jogo | lida, 0 recusadas | ✓ "a biblioteca de peças: 64 lidas, 0 recusadas" (a V1 media 1 lida: a V2 a abriu em 64 peças) | os logs |
| V1.20 o cache das árvores | 3 árvores para as 6 da vitrine | — (nenhuma linha do log conta o cache; o teste da V1 o prova) | — |
| V1.21 a vitrine sem o animador | a pose de partida | — (superada: o animador da V3 entrou) | — |
| V1.28 a vitrine no jogo | 0 "Failed to load model", 0 peça recusada; as fotos | ✓ (a vitrine de noite, sem e com a visão noturna) | `aa-1a-vitrine.jpg` |
| V1.24, V1.27 a 2ª passada da pele a 3 blocos, a sombra | as fotos de perto | — (a foto da vitrine é de longe; as de perto são das pranchas da AA-1b) | — |
| V1.29, V2.66 o custo do desenho e o FPS da vitrine | o FPS | — (o FPS é da AA-1b, com a G) | — |
| V2.65 a prancha das condições reais | os olhos | — (as pranchas do dono: a AA-1b) | — |
| V3 P-01 as ações lidas | "16 lidas, 0 recusadas" | ✓ "as ações da criatura: 16 lidas", 0 recusadas | os logs |
| V3 P-07 os erros | nenhum "Invalid rotation", "Failed to load model", NaN nem exceção nossa | ✓ (0 nas rodadas da AA-1a) | os logs |
| V3 P-05, P-06, R-08 a R-10, A-01 a A-16 (21 linhas) | a captura de cada ação | — (a captura das ações, ação por ação, não se refez: as pranchas do dono, a AA-1b; o log mostra as 16 carregadas e nenhum erro) | — |
| V4A-06 o custo de cada busca | o `[medida]` no log | — (o `MedidaDasBuscas` só escreve no GameTest: 0 linhas no mundo) | — |
| V4C-05 a marca do posto sai e volta | o salto de 2.000 blocos | ✓ (o cômodo de 73 blocos postos; 2 roídos na brecha: 40 no chunk e 71 nos 9; a 2.000 blocos, 0; de volta, 40 e 71) | o `alpha-aa-noites-b` (20:55 a 21:16) |
| V4p1 M-04 a espreita | vê alguém a ≤ 6 blocos → caça | ✓ nas arenas (o único "achou" da ESPREITA, a 5,0 blocos); — no mundo (na N5 do abrigo o diretor não pôs caçadora nem espreitadora: a criatura do cômodo matou o jogador de teste 64 vezes, o A-09) | o `sintetico.log` |
| V4p1 M-08 a presença | o aviso e o bote depois de 20 a 40 s à vista | — (nenhuma linha do log a mostra) | — |
| V5-05 os sinais | 4 a 8 por noite | ✓ 4 a 6 | a 5.1 |
| V5-06 os vultos | 1 a 3, a 24 a 64 | ✓ fora (1 a 2, a 24,9 a 60,1); dentro 0 (aberto, a 8.11 do doc 21) | a 5.1 |
| V5-07 a revelação da N1 | 100% das N1, de 12.650 a 13.100, a 32 a 48 blocos | ✓ (às 12.839, a 35,4 blocos, "à vista, contra o céu do crepúsculo; olha 2,3 s", e anda para o escuro; o kit, o chamado às 11.819, o título, a caçada de ensino (6 golpes de 2: o A-10) e a volta ao dia: a 5.2) | o `alpha-aa-noite1` |
| V5-13 o lugar de nascer | 24 a 64; luz 0; fora do cone | ✓ | a 5.1 |
| V5-30 o registro | as colunas do CSV | ✓ (os 4 `noite.csv` e o das arenas) | `run/saida/aa_*` |
| V5-32 nada no disco | 0 criaturas gravadas | ✓ (0 no mundo das noites, 0 no do GameTest) | a seção 7 |
| V5-P2-01 o dano virtual | o golpe virtual, a morte virtual, a graça | ✓ (as linhas `golpe_virtual` e `morte_virtual`; a vida e a fome voltam cheias) | a 5.1 |
| V5-P2-02 a morte por caçada | o parado 40 a 70%; o corredor 10 a 25%; a tocha < 5%; a caixa ≥ 50% | ✗ o parado 100%; ✗ o corredor 46%; ✓ a tocha 0%; ✓ a caixa 104 de 104 | a seção 6 |
| V5-P2-03 as noites medidas | o horário nas faixas | ✓ (as 4 da N3) | a 5.1 |
| V5-P2-04 o tempo presa | o p95 < 1 s | ✗ o p95 3 s (a avenida; igual à V5) | a 5.1 |
| V5-P2-05 o custo do tique | 5 criaturas contra nenhuma | ✓ +0,70 ms (1,4% do tique) | a seção 7 |
| V6-14 os passos | ≤ 5 por segundo; o som do chão | ✓ no máximo 3/s; a areia, a pedra, o cascalho, a grama, a lama | os logs |
| V6-19 a silenciosa | nada a ≥ 8 blocos | — (nenhuma silenciosa nas 4 noites do mundo; nas arenas, 38 de 520, mas o servidor do GameTest não toca som) | — |

### 3.2 A estação (E1: 20 linhas M)

| a linha | hoje |
|---|---|
| E1-3 o `brilho` | ✓ "brilho de 0.50 para 0.50" e "o brilho de volta a 0.50" |
| E1-4 o `sobrevivencia` | ✓ (o modo virou em todas as noites) |
| E1-5 o `limite` | ✓ "limite do roteiro: 70 min" (e 20 no tique) |
| E1-7 o `olhar` | ✓ (as 5 direções do invocar no tique) |
| E1-9, E1-11, E1-12 o jogador de teste (fugir, parado, desligar) | ✓ (os `jogador.csv`: o `fugindo` e o `parado` por tique; o resumo no desligar) |
| E1-10 o `bater` | ✓ (o ermo batendo: indo, carregando e batendo; a atordoou 1 vez) |
| E1-1, E1-2, E1-6 o `medir_fps`, o FPS de base, o `andar` e o `correr` | — (não usados aqui: o FPS é da AA-1b) |
| E1-13 a E1-21 o WAV, o `gravar_som`, o `gravar`, o peso da captura, o `volume`, o `captura.py`, o `analisa_som.py`, a estação, o kit | — (o som gravado e as capturas são o kit e as pranchas da AA-1b) |

### 3.3 O som (S0 a S2: 20 linhas M)

| a linha | hoje |
|---|---|
| S0 os 5 materiais novos "a ouvir" (o vidro, o plástico, o papel, a borracha, o saco) | — (o ouvido do dono: o kit da AA-1b) |
| S1.1 o Sound Physics carrega | ✓ "Initializing Sound Physics", "EFX Extension recognized", 4 aux slots |
| S1.2 fica o 1.5.1 | ✓ (o jar do cache pela chave `-Pdevilsden.som`) |
| S1.3a o arquivo reescrito igual ao do pack | ✓ com o preset copiado à mão (depois da rodada de dia, os 3 arquivos iguais aos do pack: o mod não os estraga); ✗ sem a cópia, o jogo de teste fica com o padrão do mod, sem as 15 tags `#devilsden_nucleo:som/*`: o achado A-03 |
| S1.3b, S1.3c nenhum "Block definition not found" | ✓ (0) |
| S1.4, S1.4b o FPS | — (a AA-1b) |
| S1.5a, S1.5b, S1.6 o RT60 e o kit | — (o WAV e o kit: a AA-1b) |
| S1.7 o Presence Footsteps | — (reprovado pela S1; fora do pack) |
| S2.16 nenhum `ambiente.vento` | ✓ pela conta dos canais (de noite, com a música cortada, o streaming fica em 2/8: a cama e a gêmea do motor; o laço do bioma daria um 3º); o log não nomeia o que toca |
| S2.17 o roteiro chega ao `ddc som` | ✓ |
| S2.18 o `e` dentro < 0,6; a música cortada às 12.000 | ✓ `e=0.26` dentro do mercado; a música `CORTADA` de noite e `DO_JOGO` de dia; a queda de 9,7 dB com o Medo 0,70 |
| S2.19 a gravação de 10 min | — (o kit, a AA-1b) |

### 3.4 O loot (L1-p1, L1-p2, L2, L3: 206 linhas M)

| as linhas | o que o mundo prova | hoje |
|---|---|---|
| L1-p1, os 19 guardados com a tabela do papel e do nível | o censo e o leitor do save | ✓ **18 de 19**, com a tabela (na metrópole: a geladeira 113 de 650, o gaveteiro 138 de 169, o arquivo de aço 195 de 1.317...; nos lugares raros: o armário de bombeiro 7 de 10, o baú de pé de cama 3 de 13, o tambor 3 de 9); — o guarda-volumes do terminal (o aeroporto não teve o contar) |
| L1-p2, os 23 guardados, os 75 vasculháveis e as 7 camas | existem no mundo, com o jeito certo; o vasculhar a 25% × o "há algo"; a cama marca o renascer | ✓ **90 de 105** (21 guardados, 62 vasculháveis e as 7 camas, nos contar da metrópole, da 2ª metrópole, do quartel, da delegacia, do presídio e da base aérea); ✓ o vasculhar em 9 tipos (a 4.3); ✓ a cama; — o guarda-volumes, o armário de provas e 13 vasculháveis do aeroporto e do hospital (sem o contar lá) |
| L2, os 23 tipos do pacote 1, as 34 linhas do pacote 2 e os 12 miúdos | os cliques na vitrine; a chance no mundo | ✓ **69 de 69** (as vitrines: 47 de 54 e 98 de 128, iguais às da L2; os miúdos, 113 de 480; a metrópole e o aeroporto dentro da conta; o pátio da ferrovia com o trem, 43 veículos) |
| L3, os 13 candidatos que guardam | o contar e o revirar | ✓ **9 de 13** (a caixa militar, o contêiner do terminal, as gavetas do cofre, o porta-objetos, 2 das 3 lixeiras, as duas caçambas e a banca da feira); — o equipamento de soldado, a 3ª lixeira, a banca de jornal e o guichê (não nasceram onde o roteiro contou) |

### 3.5 O medidor em números

| o grupo | as linhas M | ✓ hoje | ✗ hoje | — (não refeito: o porquê na linha) |
|---|---|---|---|---|
| as criaturas (V0 a V6) | 58 | 21 | 2 (a V5-P2-02: o parado e o corredor; a V5-P2-04: o tempo presa) | 35 (26 da AA-1b: as 21 ações da V3, as fotos de perto, as pranchas e o FPS; 3 do lab; 6 sem prova no log ou superadas) |
| a estação (E1) | 20 | 8 | 0 | 12 (o FPS, o WAV, a captura e o kit, ou não usados aqui) |
| o som (S0 a S2) | 20 | 8 | 0 (o S1.3a passa com o preset copiado; o A-03 é o processo) | 12 (o ouvido do dono, o FPS e o kit: a AA-1b) |
| o loot (L1-p1 a L3) | 206 | 186 | 0 | 20 (os tipos que não nasceram nas amostras: o guarda-volumes, o armário de provas, 13 vasculháveis do aeroporto e do hospital, 4 das Ruínas) |
| **o total** | **304** | **223** | **2 linhas (3 metas)** | **79** |

Dos 79 "—", **~49 são da AA-1b** (as pranchas, o FPS, o WAV, o kit), 3 são do lab (não do mundo), ~8 não têm prova no log ou foram
superadas, e 19 são tipos que não nasceram onde o censo contou (o contar no aeroporto e no hospital os acharia); nenhum foi cortado calado.

## 4. O censo

### 4.1 Os baús do jogo: 0 (o mundo de dia, `alpha-aa-dia`, 21/11/2026, 11:49 a 11:57, a semente 20261003)

O `dd loot conferir`: as receitas do baú, do barril e do baú com armadilha fora; os 3 avanços fora; o baú bônus é o `no_op` ✓. O `dd loot
censo` em 6 lugares (a "amostra que tinha baús": a metrópole e a vila tinham os baús da `Construcao` antes da L0; a base e a indústria, os
do paiol e do escritório):

| o lugar (o centro) | o raio (os chunks) | os baús, com armadilha, barris | os guardados com a tabela / sem | os veículos (com a tabela) | os vasculháveis | a L0 e a L1-p1 (20/11) |
|---|---|---|---|---|---|---|
| a metrópole (-2720, -4573) | 256 (1.024) | **0, 0, 0** | 989 / 2.368 | 288 (93) | 11.151 | 989 / 2.400; 289 veículos (0 com tabela, antes da L2); 10.834 vasculháveis |
| a vila (-1760, -5472) | 128 (256) | **0, 0, 0** | 95 / 175 | 46 (11) | 663 | 95 com a tabela |
| a base (o posto da metrópole) | 160 (400) | **0, 0, 0** | 10 / 35 | 12 (5) | 19 | 10 de 45 |
| a indústria | 160 (400) | **0, 0, 0** | 23 / 78 | 29 (7) | 602 | 23 de 107 |
| o aeroporto (3232, -20560) | 160 (400) | **0, 0, 0** | 5 / 0 | 215 (65) | 421 | — |
| o pátio da ferrovia (-3054, -8150), a partir do centro da metrópole (o mundo dos lugares raros) | 96 (144) | **0, 0, 0** | 15 / 1 | 43 (8) | 832 | do aeroporto (o mundo de dia): "só há 0 lugares (trem) a até 6.000 blocos", como na L2 |
| os contêineres do terminal do mesmo pátio | 64 (64) | **0, 0, 0** | 1 / 0 | 11 (2) | 315 | — |
| a metrópole da 2ª semente (20261122) | 256 (1.024) | **0, 0, 0** | 807 / 1.940 | 297 (90) | 11.896 | — |
| os lugares raros das duas sementes (os quartéis, as farmácias, as delegacias, os presídios, as bases com refeitório: 20 censos de 36 a 576 chunks) | 48 a 192 | **0, 0, 0 em todos** | de 4 a 36 com a tabela por lugar | — | — | — |

**O save inteiro, sem o jogo** (`lab/conta_loot_moveis.py` e o leitor desta auditoria, 8.754 chunks): **0 baús, 0 baús com armadilha, 0
barris, e nenhum outro contêiner do jogo** (o funil, o ejetor, o liberador, a fornalha, o defumador, o alto-forno, o suporte de poções, o
vaso, a estante entalhada, a caixa de shulker, a areia e o cascalho suspeitos: 0 de cada); **0 estruturas do jogo** (nenhum
`structures.starts` em 8.754 chunks: o mundo não gera nenhuma estrutura do jogo, nem mina com carrinho de baú); as entidades gravadas: 15
blocos caindo e 6 itens no chão (o kit do jogador de teste morto na prova da cama), **nenhum carrinho com baú**. Os blocos com ficha por
chunk: a mediana 0, o p99 13, o máximo 29, nenhum acima de 128.

- **A geração não mudou desde a L1-p1** (a mesma semente e o mesmo centro): os 989 guardados com a tabela da metrópole e os 95 da vila são os
  mesmos; os 2.368 sem a tabela (2.400 antes) e os 11.151 vasculháveis (10.834) mudaram com a L1-p2 e a L3 (a tag dos vasculháveis ganhou
  os blocos das Ruínas: as gavetas do cofre, as caçambas, as lixeiras), e os veículos ganharam a tabela (a L2).

### 4.2 O papel × nível no mundo (a meta do integrador: cada um dos 25 pelo menos uma vez) — **os 25 e o cofre aparecem**

Três mundos (o leitor do save, `lab/conta_loot_moveis.py`): o de dia (`medida_alpha_aa_1`, 20261003, 8.754 chunks: a metrópole, a vila, a
base, a indústria e o aeroporto), o dos lugares raros na mesma semente (`medida_alpha_aa_6`, 7.365 chunks: o pátio da ferrovia, 2 quartéis,
2 farmácias, 2 delegacias, 2 presídios, 2 bases aéreas com refeitório) e o da 2ª semente (`medida_alpha_aa_5`, 20261122, 6.462 chunks: a
metrópole, 2 quartéis, 2 farmácias, 1 delegacia, 2 presídios, 1 batalhão e 1 base aérea com refeitório), depois do conserto do cache (o A-08),
21/11/2026 20:28 a 20:42. **0 baús, 0 baús com armadilha, 0 barris e 0 contêineres do jogo nos três** (e 0 estruturas do jogo).

| o papel | T0 | T1 | T2 | T3 | T4 |
|---|---|---|---|---|---|
| COMIDA | 299 + 78 + 182 | 82 + 49 + 76 | 0 + **2** + 0 | 0 + **2** + **1** | 0 + **2** + 0 |
| GERAL | 462 + 115 + 278 | 297 + 80 + 195 | 1 + 2 + 2 | 5 + 14 + 7 | 0 + **15** + **10** |
| ROUPA | 145 + 83 + 145 | 92 + 41 + 72 | 0 + 7 + 7 | 3 + 6 + 5 | 7 + 10 + 8 |
| REMÉDIO | 56 + 18 + 42 | 5 + 7 + 7 | 30 + 28 + 35 | 0 + **1** + 0 | 1 + 2 + 2 |
| ARMA | 12 + 10 + 21 | 9 + 2 + 12 | 0 + **1** + **1** | 2 + 5 + 5 | 0 + 2 + 1 |
| o cofre fechado | 0 + 0 + **2** | | | | |

(cada célula: o mundo de dia + os lugares raros da 20261003 + a 20261122; em negrito, os 6 que nunca tinham aparecido e o cofre)

- **Os 6 que faltavam existem no mundo:** o `comida_t2` (2, o quartel ou a farmácia da 20261003), o `comida_t3` (2 + 1: a delegacia e o
  presídio), o `comida_t4` (2, o refeitório da base aérea), o `arma_t2` (1 + 1: o armário de bombeiro do quartel, o "achado de outro
  papel"), o `geral_t4` (15 + 10, as bases) e o `remedio_t3` (1, a delegacia ou o presídio). **São raros, não quebrados:** de 1 a 15 por
  lugar raro, nenhum fora dos quartéis, das delegacias, dos presídios e das bases. O cofre fechado: 2 na 2ª semente (a L1-p1-B também o
  achou). Nenhum achado: a resposta à pergunta do integrador é "existem".

### 4.3 Os vasculháveis (a decoração, o Carros e as Ruínas)

- **A decoração** (o `dd loot moveis contar 192` no centro da metrópole, 729 chunks; e o mesmo na metrópole da 2ª semente, num quartel, numa
  delegacia, num presídio e numa base aérea: **21 dos 23 guardados, 62 dos 75 vasculháveis e as 7 camas** no todo; faltam o guarda-volumes
  do terminal e o armário de provas, e 13 vasculháveis do aeroporto e do hospital). Na metrópole sozinha: **18 dos 23 guardados, 52 dos 75 vasculháveis e as 7
  camas**: 3.195 guardados (746 com a tabela, 1.197 vazios pelo desenho), 8.551 vasculháveis (799 vazios pelo desenho), 636 camas; "só nas
  formas vazias" o carro de limpeza, o forno de padaria, a lavadora industrial e o cofre arrombado (amostras de 1 a 11); as fichas por
  chunk, a mediana 3, o p99 25, o máximo 29 ✓. É o mesmo número da L1-p2 (3.194, 8.551 e 636): a geração é a mesma. Faltam na metrópole os
  guardados do quartel, da delegacia, do terminal e da indústria (o armário de bombeiro, o de provas, o baú de pé de cama, o guarda-volumes,
  o tambor), achados depois no quartel (o armário de bombeiro, 7 de 10 com a tabela), na base aérea (o baú de pé de cama, 3 de 13; o tambor) e
  na 2ª metrópole (o tambor, 3 de 9 com a tabela no todo).
- **O vasculhar no mundo** (40 lugares de cada, o clique do jogador; a conta: 25% × o "há algo" da tabela, de ~6% no lixo a ~24% na comida):

  | o móvel (o papel) | revirados | com algo | os itens |
  |---|---|---|---|
  | a gôndola (comida) | 40 | 11 (28%) | maçã, pão, cenoura, biscoito, alga, melancia, batata, sementes de trigo e de abóbora, 1 batata venenosa (igual à L1-p2: a mesma semente e os mesmos 40 lugares) |
  | o armário aéreo (comida) | 40 | 8 (20%) | batata assada, pão, cenoura, biscoito, alga, batata, 2 batatas venenosas |
  | a prateleira de parede (geral) | 40 | 9 (23%) | maçã, biscoito, frutas vermelhas, 1 espada de pedra, 1 batata venenosa |
  | a mesa de escritório (geral) | 40 | 6 (15%) | maçã, biscoito, frutas vermelhas, 1 carne podre, 1 batata venenosa |
  | o balcão (geral) | 40 | 4 (10%) | maçã, biscoito, alga |
  | a pia de cozinha (geral) | 40 | 4 (10%) | maçã, pão, 1 espada de pedra |
  | o espelho de banheiro (remédio) | 40 | 8 (20%) | maçã, mel |
  | a lixeira de poste (lixo) | 13 (todas a 192) | 2 (15%) | batatas venenosas |
  | o carrinho de compras (comida) | 1 (o único que guarda a 192 blocos) | 0 | — |

  Só itens da Alpha (a comida, as espadas, o mel; nada de papel, tocha, pederneira, pepita, arco, machado, diamante nem ouro) ✓.
- **A cama marca o renascer** ✓: a de casal "usar" marcou o renascer forçado ao lado (-2643, 71, -4591); depois do `kill`, o jogador renasceu
  ali.
- **O Carros** (as duas vitrines e os miúdos, as mesmas da L2): a vitrine do pacote 1, **54 cliques e 47 abriram** (a L2: 47 em 54) ✓; a do
  pacote 2, **128 cliques e 98 abriram** (a L2-p2: 98 em 128) ✓; **os miúdos** (20, 12 guardam, 40 de cada): **113 de 480 acharam algo
  (23,5%)** contra a conta de ~22% (a L2-p2: 97 de 480), 0 itens no 2º clique, 0 itens nas formas vazias ✓. Os veículos do mundo contra a
  chance da lista (o `dd loot veiculos medir 10`): a metrópole, **53 de 190 compartimentos (27,9%) contra 25,8%** ✓ (a L2: 27,6% contra
  25,6%); o aeroporto, **80 de 274 (29,2%) contra 27,2%** ✓. No save, 245 de 914 veículos com a tabela, em 11 das 12 tabelas de veículo
  (cabine 133, porta-malas 103, bagageiro 23, bauleto 10, caçamba 8, cozinha de bordo 3, viatura 2, militar 2, ambulância 1, bombeiro 1,
  entrega 1; o carro-forte 0, raro) e a carga em 2.
- **As Ruínas** (o `dd loot ruinas contar 160` na metrópole: 31 lugares que guardam; o revirar a 100%): a caixa militar do paiol, **ACHOU 1
  peitoral de malha** e virou a forma 1 (o 2º revirar não acha lugar que guarda) ✓; a lixeira suspensa (cheia), **ACHOU 2 carnes podres** ✓;
  a banca da feira (seca), **ACHOU 1 pão e 1 mel** ✓; o contêiner do terminal do pátio (a partir do centro da metrópole), **ACHOU 23 pães** (a carga) ✓; do aeroporto, "só há 0 lugares (conteineres) a até 6.000 blocos".

## 5. As noites medidas (o ANTES da onda de consertos)

### 5.1 As 4 noites da N3 forçada, com tudo junto (`alpha-aa-noites`, 21/11/2026, 04:43 a 05:23, a máquina sozinha)

O mundo `medida_alpha_aa_2` (a semente 20261003, "criando o mundo: 1", nenhum ERRO, nenhum comando desconhecido, nenhuma exceção, nenhum
"Failed to load model" nem "Invalid rotation"); o Sound Physics Remastered ligado ("Initializing Sound Physics", "EFX Extension recognized",
4 aux slots); o modo de medida (o golpe virtual e a graça); o jogador de teste da E1; os mesmos 4 lugares da V5 (o `alpha-v5-medida` de
20/11, antes da calibração da caça). A conta: `python lab/calibra_noite.py noites <pasta de build>/run/saida`.

| a noite (o lugar, o jogador de teste) | os sinais (falsos; o aviso) | os vultos (a distância) | a 1ª pista | o nascer (s depois das 13.000; a distância; o lugar) | do aviso ao contato | os golpes | o desfecho | a V5 (20/11) |
|---|---|---|---|---|---|---|---|---|
| o ermo (a floresta morta), PARADO | 6 (2; 1) | 2 (24,9 a 56,0) | 72 s | 248 s; 43,7; o chão mole | 7 s + 12 s = 19 s | 9 (36,9) | **morreu** 26 s depois de nascer; a graça; o degrau 3 → 2 | morreu 17 s depois |
| o ermo, FOGE (`fugir 48`) | 4 (2; 1) | 1 (60,1) | 53 s | 285 s; 33,6; o chão mole | 6 s + 12 s = 18 s | 10 (34,0) | **morreu** 51 s depois de nascer (fugiu 1.013 tiques); a fome no mínimo 14 | **sobreviveu** (1 golpe) |
| a avenida da metrópole, FOGE | 6 (2; 1) | 1 (28,6) | 34 s | 292 s; 59,9; o escuro coberto | 10 s + 160 s | 0 | **sobreviveu** (os carros e os prédios no caminho; 8 pistas dosadas); "Noite 1 sobrevivida" | sobreviveu (7 golpes) |
| DENTRO do mercado mobiliado (o `dd decoracao ir mercado 0`), PARADO | 5 (1; 1) | **0** (2 `sem_lugar`) | 68 s | 228 s; 27,9; o escuro coberto (a luz do céu 13 nos pés: o prédio tem aberturas) | 10 s + 8 s = 18 s | 6 (35,4) | **morreu** 18 s depois de nascer | o depósito de um mercado: morreu 39 s depois, o contato em 22 s |

- **O horário do diretor contra as faixas da lista (a V5-05, 06, 13):** os sinais de 4 a 6 (a faixa 4 a 8) ✓; os vultos de 1 a 2 fora, a
  24,9 a 60,1 blocos (1 a 3; 24 a 64) ✓; a 1ª pista de 34 a 72 s (a N3: 30 a 90) ✓; o nascer de 228 a 292 s (180 a 300) ✓, a 27,9 a 59,9
  blocos (24 a 64) ✓, na luz de bloco 0 ✓; do aviso ao contato, 18 s ou mais (≥ 5 s) ✓. **Tudo dentro, como na V5.**
- **Dentro, os vultos não acham lugar** (0 vultos e 2 `sem_lugar` no mercado, como no depósito da V5): fica aberto (o vulto ouvido e não
  visto, a 8.11 do doc 21).
- **A caça calibrada mata o corredor no ermo:** na V5 o jogador de teste que fugia no ermo sobreviveu com 1 golpe; no ANTES ele morreu 51 s
  depois de ela nascer, com 10 golpes. Na avenida (os carros e os prédios), ele ainda sobrevive. É o mesmo sinal do jogador sintético (o
  corredor em 46%, a seção 6).
- **O contar** (a V0-25): à meia-noite, `vivas=1 (do diretor 1); por estado {CACA=1}`; ao meio-dia depois de cada noite, `vivas=0`. ✓
- **O vento e a música** (o `ddc som` ao longo das noites; a S2 e a Q28, a Q41): a música `DO_JOGO` de dia e `CORTADA` em toda sonda da
  noite ✓; na caçada da 1ª noite, com ela perto, o Medo 0,70 e a queda de **9,7 dB (MEDO)**, o ganho 0,33 ✓; o tom de fora 0,854 a 0,883 de
  noite (0,85 a 0,9) ✓; os canais 2 a 5/247 + 2 a 4/8, **sem canal 0, perdidos 0** ✓.
- **Os sons dela** (as linhas `[som]`, a V6): a voz áspera e os estalos nas três camadas (perto, médio, longe), a ferida, o alarme da família,
  o bote, a terra e o enterrar; **os passos no máximo 3 por segundo** (a lista: ≤ 5) ✓, no som do chão (a areia, a pedra, o cascalho, a grama,
  a lama).
- **O tempo presa** (a V5-P2-04): 3 minutos de perseguição na avenida, os segundos presa por minuto com o p95 **3 s** (a média 1,7; a meta
  PROPOSTA, < 1 s ✗): igual ao da V5 nos lugares densos (o p95 3 s). Nas outras 3 noites a perseguição acabou antes de fechar um minuto.
- **Um aviso no log:** "Can't keep up! ... 6214ms or 124 ticks behind" às 05:05:00, no salto à avenida (o `dd ir` gera a cidade): é a
  geração, não a criatura.

### 5.2 A 1ª noite de um mundo novo, o ermo batendo e o abrigo na N5 (o ANTES; 21/11/2026, 20:42 a 21:16, depois do A-08)

**A 1ª noite natural** (`alpha-aa-noite1`, o mundo novo `medida_alpha_aa_3`, nada forçado, o golpe de verdade, o jogador de teste PARADO no
ponto de nascer; `calibra_noite.py noites` sobre o `aa_n123`): o kit ("4 tochas e 2 pães, a 1ª vez no mundo") ✓; **o chamado** às 11.819
("o som longe, no pôr do sol") ✓; **a revelação** às 12.839 (a faixa 12.650 a 13.100), a 35,4 blocos (32 a 48), "à vista, contra o céu do
crepúsculo; olha 2,3 s", e anda para o escuro ✓ (uma 2ª linha do mesmo vulto, aos 10 s, "não saiu da vista a tempo: se enterra": o
enterrar no chão mole, que a lista aceita); o título "Noite 1" ✓; 7 sinais (3 falsos, 1 aviso) ✓; 2 vultos a 35,4 a 51,3 blocos ✓; **a
caçada de ensino**: o aviso (o som longe e o Medo 0,85 por 21,7 s, "o vento cai"), ela nasce 232 s depois das 13.000 (3 a 6 min) a 48,7
blocos (é a mesma criatura da revelação), chega a < 16 em 15 s, **bate 6 vezes** de 2 (os tiques 7.013 a 7.149 da 5.4; a vida do
jogador de teste de 20 a 11,3, com a cura entre os golpes) e some pelo tempo, 25 s depois (a duração na lista: 15 a 25 s ✓; os golpes
contra o "bate de 2 a 3" da 8.9 do doc 21 ✗: o A-10; ⚑ 22/11/2026, a AA-docs pela revisão independente: a 1ª versão dizia "bate 2
vezes", a mesma leitura errada da queda de 20 a 11,3 que a 5.4 corrigiu); ao amanhecer, "Noite 1 sobrevivida — recorde: 1" ✓ e o degrau 1 → 2. Sem erro no log.

**O ermo batendo** (N3, `alpha-aa-noites-b`, a espada de ferro): o jogador de teste vai até ela, carrega e bate; **a atordoou 1 vez**, ela
voltou e o matou (7 golpes, a morte virtual 42 s depois de nascer), como na V5 (atordoou 1 e morreu 42 s depois) e como o LUTADOR das arenas
(77%) ✓.

**O abrigo posto na N5** (o `dd criatura abrigo comodo 5`: o cômodo de 73 blocos de pedregulho com a marca do posto, e uma caçadora a 8
blocos): **a brecha** em 15,6 s e 19,1 s (2 blocos roídos; a lista: o pedregulho em 15 a 30 s) ✓. Mas a criatura do cômodo **não é do
diretor**: depois de entrar, ela bateu no jogador de teste parado 392 vezes e o "matou" **64 vezes** na mesma noite (uma morte virtual a cada
~7,5 s, das 13.922 às 23.406), sem a graça e sem se enterrar depois de pegar; e o diretor não pôs a caçadora nem a espreitadora da N5 (o
plano não saiu). É o achado A-09 (⚑ 22/11/2026, o integrador, pela conferência da 7ª onda: medido no ANTES `71ad5ffc`; no código de hoje a criatura sem dono que mata o jogador também se enterra e dá a graça, desde o `66dda177`, e o `/summon` também a cria: o doc 21 §6.5 e a V5-AA-24), mas a N5 no mundo tem de ser refeita sem ela (o cômodo
posto, a criatura dele tirada, e a caçada do diretor). **A marca do posto sai e volta** (a V4C-05): 40 no chunk e 71 nos 9 (73 menos os 2
roídos); a 2.000 blocos, 0; de volta, 40 e 71 ✓.

### 5.3 O DEPOIS das 4 noites e do tique (o main `3e387735`; 21/11/2026, 22:18 a 23:05, a máquina sozinha; o preset do eco agora vem pelo build)

O mesmo `alpha-aa-noites` e o mesmo `alpha-aa-tique`, os mundos refeitos do zero (os do ANTES em `run/saves-antes/`); nenhum ERRO.

| a noite | o ANTES (o nascer; o contato; o desfecho) | **o DEPOIS** |
|---|---|---|
| o ermo, PARADO | 248 s, 43,7 blocos; 12 s; morreu 26 s depois de nascer | 181 s, 47,0 blocos; 8 s; **morreu** 26 s depois de nascer (9 golpes) |
| o ermo, FOGE | 285 s, 33,6; 12 s; morreu 51 s depois | 214 s, 61,3; **130 s**; **morreu 4,4 min depois de nascer** (8 golpes; fugiu 4.128 tiques; a fome em 9) |
| a avenida, FOGE | 292 s, 59,9; 160 s; sobreviveu, 0 golpes | 182 s, 55,7; 157 s; **sobreviveu**, 0 golpes |
| DENTRO do mercado, PARADO | 228 s, 27,9; 8 s; morreu 18 s depois; **0 vultos** (2 `sem_lugar`) | 199 s, 44,4; 8 s; **morreu** 22 s depois; **2 vultos, a 41 a 52 blocos** |

- O horário segue nas faixas (os sinais 4 a 8, os vultos 1 a 2 a 30 a 61 blocos, o nascer de 181 a 214 s a 44 a 61 blocos, na luz 0) ✓.
- **O corredor no ermo dura mais** (o contato em 130 s, contra 12; a morte em 4,4 min, contra 51 s): o PROCURA que não sabe onde ele está.
  Mas ainda morre, e nas arenas o corredor morre MAIS (62%: a 6.1). As duas medidas não se contradizem: a arena é um círculo de 40 blocos,
  onde ela corta caminho; no ermo aberto ele vai longe e a fome cai a 9.
- **Dentro do mercado, os vultos agora acham lugar** (2, contra 0): o A-05 parece resolvido pela onda (a V5-p1h, "o vulto na volta"); uma
  noite é uma amostra só.
- **O tempo presa:** 8 minutos de perseguição (o ermo e a avenida), o p95 3 s por minuto (igual ao ANTES; a meta, < 1 s) ✗.
- **O custo do tique:** sem criatura 3,56 ms; 5 paradas 3,64 (+0,08); **5 e o jogador fugindo 4,80 (+1,24 ms; o p99 16,1, o pior 42,3)**,
  contra +0,72 no ANTES: a perseguição custa mais com a onda, ainda 2,5% do tique; sem nenhuma de novo, 3,47.
- **Nada no disco:** 0 entidades `devilsden_` em 16 arquivos `entities/*.mca` ✓; ao meio-dia, `vivas=0` ✓.

### 5.4 O DEPOIS da 1ª noite, do ermo batendo e do abrigo (o main `3e387735`; 22/11/2026, 00:15 a 00:49)

- **⚠ A 1ª noite agora MATA quem fica parado** (o achado A-10): o kit, o chamado (11.815), a revelação (12.775, a 40,1 blocos, "à vista,
  contra o céu do crepúsculo") e o título seguem ✓; mas a caçada de ensino (nascida 314 s depois das 13.000, a 45,8 blocos; o contato em 9 s)
  **bateu 8 vezes de ~3 em 9 s** (das 19.540 às 19.726: a vida de 20 a 0,3) e o jogador de teste morreu ("pela criatura, de noite; 2 itens até
  o dia"); a noite contou como "pego". No ANTES, a mesma caçada bateu **6 vezes** de 2 (a vida de 20 a 11,3, com a cura entre os golpes: os tiques 7.013, 7.048, 7.067, 7.089, 7.114 e 7.149 do `saida-antes/aa_n1_parado/jogador.csv`) e acabou pelo tempo: o defeito já estava lá, escondido pelo teto de dano 2 e pela cura (⚑ 22/11/2026, o integrador, pela V5-p1: a 1ª versão deste parágrafo dizia "bateu 2 vezes", lendo errado a queda de 20 a 11,3). O teto "de 2 a 3" do
  código é do DANO de cada golpe (o `ContextoDaNoite.golpe`), não do número de golpes; com ~1 golpe a cada 1,3 s nos 15 a 25 s do ensino, quem
  não reage morre em ~9 s.
- **O ermo batendo:** a atordoou 2 vezes (o GRANDE, 41 e 49 tiques), ela voltou ("cresce") e o matou (6 golpes): igual ao ANTES ✓.
- **O abrigo na N5 com a caçada do diretor** (a criatura do cômodo tirada, o A-09): o diretor pôs a espreitadora (149 s, a 55 blocos; rondou
  até < 16 em 98 s, sem ver o jogador fechado) e a caçadora (283 s, a 24,2 blocos); **a brecha em 23,6 s e 20,1 s** (2 blocos) ✓; ela o pegou
  **1 vez**, com a graça, e as duas se enterraram (2 mortes virtuais na noite, contra 64 com a criatura sem dono no ANTES) ✓; 0 vultos (2
  `sem_lugar`: fechado, nada à vista). **A marca do posto:** 42 e 73, depois da brecha 42 e 71, a 2.000 blocos 0, de volta 42 e 71 ✓.

## 6. O jogador sintético (o ANTES da onda de consertos)

⚑ **O ANTES** (o integrador, 21/11/2026 ~02:45): a revisão independente confirmou 46 achados, e a onda de consertos (17 frentes) muda a
caça e o diretor depois desta medida (a fogueira segura o aviso e o bote; o golpe não atravessa parede nem vidro; a tocha de parede deixa de
ser zona segura eterna; o PROCURA não sabe onde o jogador está; a silenciosa só depois da 2ª noite de verdade). Tudo desta seção e da 5 é o
main `71ad5ffc`; o DEPOIS é a mesma chamada sobre o main novo (a seção 9).

**A chamada** (21/11/2026, 01:52 a 02:46; a vaga1, depois da rodada da G3): `DEVILSDEN_CALIBRACAO=1 DD_FRENTE=AA-1a
DD_TAREFAS=":dev:runGametest" bash .../integrador/vaga_de_build.sh <worktree>/mods <pasta de build>` (a chave `1`: 8 arenas por política, 13
rodadas, a janela de 240 s, as 5 políticas, o `saber` 0, o ENCAIXOTADO na N5). 40 arenas, ~3,5 min de máquina por rodada, **520 caçadas,
104 por política**; os **72 GameTests do trem verdes** no mesmo `junit.xml` (0 falhas, 0 erros). A conta: `python lab/calibra_noite.py
sintetico <pasta de build>/run-gametest/saida/sintetico/cacadas.csv`.

| a política | morreu (o IC 95%) | a meta (PROPOSTA) | até 60 / 120 / 180 s | a mediana até morrer | o contato (mediana) | o que mais | a V4-p1 (`59cadc33`, 20/11) |
|---|---|---|---|---|---|---|---|
| PARADO | **100%** (96 a 100) | 40 a 70% ✗ | 100 / 100 / 100% | 17 s, 6 golpes | 8 s | ninguém sobrevive de pé ao ar livre | 100% |
| CORREDOR | **46%** (37 a 56) | 10 a 25% ✗ | 8 / 20 / 44% | 150 s | 33 s (em 50 das 104) | os vivos a 19,9 blocos dela no mais perto (a mediana); os mortos acabam com a comida cheia (a mediana 20; os vivos, 15); por temperamento: a corredora 18 de 29 (62%), a que espreita 12 de 24, a barulhenta 10 de 21, a paciente 6 de 19, a silenciosa 2 de 11 | 37% (28 a 46) |
| TOCHA | **0%** (0 a 4) | menos de 5% ✓ | 0 / 0 / 0% | — | 8 s | 3 atordoamentos e 5 fogos por caçada (a mediana); o mais perto, 2,0 blocos | 0% |
| LUTADOR | **77%** (68 a 84) | — | 62 / 75 / 77% | 47 s | 8 s | 101 de 104 a atordoaram; os vivos, 7 vezes (a mediana); os mortos, 1 | 77% |
| ENCAIXOTADO (N5) | 43% de mortes; **a caixa rompida em 104 de 104** (a mediana 32 s) | rompida ≥ 50% ✓ | 43 / 43 / 43% | 38 s | 8 s | o `saber` 0: ela nasce sabendo onde ele está (a V4-p1 mediu o `saber` 8: 92 de 104, a mediana 68 s) | — |

- **O corredor subiu de 37% para 46%** desde a base da decisão do integrador (o `59cadc33`, a arena 1 da V4-p1): entre os dois, o main
  ganhou a sonda do abrigo sem efeito colateral (`57408c25`, `eb122115`) e o bote parado a cada tique (`9567d1a3`). A diferença (9 pontos,
  z ≈ 1,3) cabe no acaso de 104 caçadas, mas as três arenas do corredor agora dão 37%, 49% (com o soltar, tirado) e 46%: **nenhuma perto da
  meta de 10 a 25%**. O achado A-01 (a seção 8).
- **As silenciosas** saíram em 38 das 520 caçadas (7,3%; a faixa da V2, 5 a 10%), todas na N3 e na N5.

### 6.1 O DEPOIS da onda (o main `3e387735`, o 21º expresso; 21/11/2026, 21:20 a 22:01)

A mesma chamada (`DEVILSDEN_CALIBRACAO=1`, 520 caçadas), sobre o ramo `alpha-aa` com o merge do main (`a79bcd86`); **o GameTest do trem
inteiro verde, 142 casos e 0 falhas** no mesmo `junit.xml`.

| a política | o ANTES (`71ad5ffc`) | **o DEPOIS (`3e387735`)** | a meta (PROPOSTA) |
|---|---|---|---|
| PARADO | 100% (96 a 100) | **100%** (96 a 100), a mediana 18 s | 40 a 70% ✗ |
| CORREDOR | 46% (37 a 56) | **62% (52 a 70)**: 12% até 60 s, 21% até 120 s, 54% até 180 s; a mediana 161 s | 10 a 25% ✗ |
| TOCHA | 0% | **0%** (0 a 4) | < 5% ✓ |
| LUTADOR | 77% | **77%** (68 a 84) | — |
| ENCAIXOTADO (N5) | a caixa rompida 104 de 104 (32 s) | **104 de 104** (a mediana 32 s), 38% de mortes | rompida ≥ 50% ✓ |

- **O corredor PIOROU com a onda: de 46% para 62%** (z ≈ 2,3: não é o acaso de 104 caçadas). A meta de 10 a 25% ficou mais longe. Por
  temperamento: a corredora 18 de 22 (82%), a barulhenta 17 de 23 (74%), a que espreita 19 de 32 (59%), a paciente 10 de 27 (37%). Os
  mortos acabam com a comida cheia (a mediana 20; os vivos, 14). O achado A-01 sobe.
- **A silenciosa sumiu das arenas** (0 de 520; no ANTES, 38): é a onda ("só depois da 2ª noite de verdade"), e a arena não tem noite de
  verdade. Explica pouco do corredor: no ANTES ela matava 2 de 11 corredores, e as ~8 caçadas dela por linha, trocadas por temperamentos
  que matam ~60%, dariam ~3 pontos, não 16.

## 7. O custo do tique e nada no disco (o ANTES)

**O custo do tique** (`alpha-aa-tique`, 21/11/2026, 05:23 a 05:31, a máquina sozinha, o Sound Physics ligado; a avenida em (-2715,5;
-4623,9), à meia-noite parada, a regra `criaturasDaNoite` desligada, o modo imortal; `python lab/calibra_noite.py tique`):

| a medida (1.200 tiques) | a média | a mediana | o p95 | o p99 | o pior | os tiques > 20 ms | contra o sem | a V5 (20/11) |
|---|---|---|---|---|---|---|---|---|
| sem criatura | 3,70 ms | 3,44 | 5,38 | 5,93 | 9,1 | 0 | — | 3,45 ms |
| 5 caçando o jogador parado | 4,39 ms | 3,97 | 6,41 | 10,29 | **50,6** | 2 | **+0,70 ms** | 3,67 (+0,22) |
| as 5 e o jogador fugindo | 4,41 ms | 3,96 | 6,53 | 10,81 | 30,8 | 2 | **+0,72 ms** | 4,14 (+0,69) |
| sem criatura de novo (a deriva) | 3,99 ms | 3,52 | 5,99 | 7,90 | 42,4 | 2 | +0,29 ms | 3,52 (+0,07) |

- As 5 criaturas custam ~0,7 ms por tique, paradas ou na perseguição (~0,14 ms cada; **1,4% dos 50 ms**) ✓. Paradas, custam mais que na V5
  (+0,70 contra +0,22 ms): o main ganhou as sondas do abrigo (o `createPath` a cada 20 tiques) e o bote a cada tique.
- **As pontas** (o pior tique de 50,6 ms com as 5, 1 em 1.200; e de 42,4 ms SEM nenhuma, na deriva): não são da criatura (a deriva tem a
  dela), mas o tique de 50 ms é um tranco que o jogador sente. O servidor dedicado com vários jogadores fica para a integração final.

**Nada no disco:** depois do meio-dia que fecha o `alpha-aa-tique` (o save do `sair`), `python lab/entidades_no_save.py
<save>/medida_alpha_aa_2 devilsden_`: **0 entidades** em 14 arquivos `entities/*.mca` ✓. E o mundo do GameTest do jogador sintético (520
caçadas, 72 testes): 0 entidades `devilsden_` em 26 arquivos ✓. O contar ao meio-dia: 0 vivas depois de cada noite ✓.

## 8. Os achados (a lista que o integrador devolve às frentes)

Cada um com a frente dona, a prova e o conserto sugerido. Os da caça e do diretor são do ANTES (o `71ad5ffc`): a onda de consertos pode
mudá-los, e o DEPOIS os mede de novo com os mesmos roteiros.

| # | a frente dona | o achado | a prova | o conserto sugerido |
|---|---|---|---|---|
| A-01 | a V4 (a caça, V-e) e o integrador (a decisão) | **O corredor morre em 46% (37 a 56) no ANTES e em 62% (52 a 70) no DEPOIS da onda (o `3e387735`): a onda o PIOROU** (a 6.1), não nos 37% da base da decisão (o `59cadc33`): o main ganhou as sondas sem efeito colateral (`57408c25`, `eb122115`) e o bote parado a cada tique (`9567d1a3`). A meta PROPOSTA é 10 a 25%. No mundo, o jogador de teste que fugia no ermo, que na V5 sobrevivia, agora morre (51 s depois de ela nascer). As mortes vêm das corredoras (18 de 29, 62%) | `run-gametest/saida/sintetico/cacadas.csv` (520 caçadas); `run/saida/aa_ermo_foge/noite.csv` | a onda não baixou: achar qual conserto da 4ª e da 5ª onda subiu o corredor (a arena com `linhas=CORREDOR`, um conserto por vez); depois, as alavancas da 5.10 do doc 21 (a velocidade da corredora no máximo a corrida dele, 5,6; a caçada curta contra quem corre perto); ou a meta muda com o dono (a Q23) |
| A-02 | a V5 (o diretor: o `saber`) e o dono | **O parado morre sempre, também DENTRO e coberto:** 100% na arena (a céu aberto); no mundo, no ermo (26 s depois de ela nascer) e dentro do mercado mobiliado, no escuro coberto (18 s; a V5, no depósito, 39 s). A meta de 40 a 70% "vale para o parado no escuro e coberto" (a 8.8 do doc 21): o coberto também não a cumpre | `run/saida/aa_mercado_parado/noite.csv`; a seção 6 | a pergunta de desenho do `saber` (o dono, a Q51 nova do integrador); o DEPOIS da onda (o PROCURA) medido no mesmo mercado |
| A-03 | a S1 (o eco) e a B0 (a fábrica) | **O jogo de teste com `-Pdevilsden.som` não leva o preset do pack:** o `run/config/sound_physics_remastered/` fica com o padrão do mod, sem as 15 tags `#devilsden_nucleo:som/*` (30 linhas a menos na oclusão e na refletividade). Toda medida "com tudo junto" que não copia à mão (o doc 23, a linha 917, manda copiar) ouve o eco sem os materiais; as 4 noites e o tique desta auditoria rodaram assim (o horário, a caça e o tique não dependem disso), o resto com o preset copiado | o `diff` do `pack/config/yosbr/config/sound_physics_remastered/` contra o `run/config/` (a cópia de antes em `run/config/sound_physics_remastered-antes-do-preset/`) | o bloco `-Pdevilsden.som` do `mods/dev/build.gradle` copiar os 3 arquivos do preset para o `run/config/` antes do `runClient` (ou o `rodada_em.sh` com a chave) |
| A-04 | a V5 e a V4 (aberto, já anotado) | O tempo presa nos lugares densos: o p95 3 s por minuto na avenida (a meta, < 1 s), igual à V5 | `run/saida/aa_rua_foge/noite.csv` (as linhas `presa`) | a navegação entre os móveis (a proposta da V5 à V4) |
| A-05 | a V5 (aberto, já anotado; **no DEPOIS, 2 vultos dentro do mercado**: a onda parece tê-lo resolvido) | Dentro de um prédio, 0 vultos (2 `sem_lugar`), como na V5 | `run/saida/aa_mercado_parado/noite.csv` | o vulto ouvido e não visto (a 8.11 do doc 21), depois da noite do dono |
| A-06 | a V4 (a lista do abrigo) | A seção G da `lista-v4-abrigo.md` propõe os eventos 104 (roer) e 105 (bater); o código tem `ROER = 106` e `BATER = 107` (104 e 105 são o recuo e o sem efeito, como a V3 e a V6 usam) | `EventosDaCriatura.java:21-27` | a linha da lista |
| A-07 | a V4 e a V2 (as listas) | A V4F-03 diz "a caixa dela (1,25) não cabe" no túnel de 1 bloco; com a escala da V2 (0,70 a 1,40) a caixa rastejando vai de 0,875 a 1,75: abaixo da escala 0,8 ela cabe e entra andando | `Genoma.java:56-62` e `:278-279` | a linha da lista; um GameTest com uma semente pequena, se o túnel precisar valer para todas |
| A-08 | o integrador (o ambiente) — **BLOQUEIO, consertado às 19:03** (o integrador baixou o jar com a rede; as rodadas abriram de novo às 20:28) | **O build `--offline` não configura mais o meu worktree desde as 11:57, nem com a pasta de build nova:** o Loom refaz as mappings em camadas (`LayeredMappingsFactory` → `IntermediaryMappingLayer` → `IntermediaryMappingsProvider.provide`, o `--stacktrace` às 17:15) e pede o `net.fabricmc:intermediary:1.20.1:v2`, que **saiu do cache do Gradle** (a pasta `~/.gradle/caches/modules-2/files-2.1/net.fabricmc/intermediary/` não existe; a limpeza automática do Gradle, o `gc.properties` de 21/11 00:36, tira o que ficou 30 dias sem uso, e o jar é de 03/10). 5 rodadas e 2 testes na vaga leve caíram em 14 a 76 s ("Could not download intermediary-1.20.1-v2.jar ... No cached version available for offline mode"). O trem e a G1 ainda constroem (o cache de configuração deles); **qualquer worktree que reconfigure cai no mesmo muro**. Parei de tentar às 17:15 (cada tentativa reescreve os jars do Minecraft no cache do Loom; o `layered` ficou inteiro, 975.481 bytes) | `saida_alpha-aa-censo2-falhou-1157.log`, `saida_alpha-aa-censo2.log`, `saida_alpha-aa-noite1.log`, `saida_alpha-aa-noites-b.log` (a pasta de build) e `wt-alpha-aa-build2/teste-loom-2.log` (o stacktrace) | o jar de volta ao cache por um build com a rede (o integrador: eu não baixo nada), por exemplo `gradlew.bat :decoracao:compileJava --refresh-dependencies` sem o `--offline`; e a limpeza automática do cache desligada (no Gradle de hoje, um init script em `~/.gradle/init.d/`), para não perder os outros jars de 03/10 |
| A-09 | a V5 (o diretor) e a V4 (a caça) | **A criatura sem dono não respeita a graça:** a do `dd criatura abrigo comodo` (o dev), depois de romper o cômodo na N5, matou o jogador de teste parado 64 vezes na mesma noite (uma a cada ~7,5 s), sem se enterrar depois de pegar; e o diretor não pôs a caçada da N5. No jogo só o dev invoca a criatura sem dono (o diretor põe todas), então não é defeito de quem joga; mas a regra "se enterra depois de pegar" mora no diretor, não na criatura | `run/saida/aa_abrigo_n5/noite.csv` (64 `morte_virtual`, 392 `golpe_virtual`) | a criatura que pega e não é do diretor também se enterra (ou o diretor a adota, como o `porCacadora` das arenas); o roteiro do abrigo tira a criatura do cômodo e deixa a caçada do diretor: feito no DEPOIS (a brecha em 20 a 24 s, 1 morte com a graça, as duas se enterram). ⚑ 22/11/2026 (a AA-docs, pela revisão independente): a 1ª parte já estava no código do DEPOIS, desde o `66dda177` (21/11/2026), que o ANTES (`71ad5ffc`) não tinha: o `DiretorDaNoite.pego` manda o ENTERRAR também à sem dono que o pegou, e o jogador entra na graça (o doc 21, 6.5; a V5-AA-24); ninguém a mediu de novo, porque o DEPOIS tirou a criatura do cômodo; e não só o dev a invoca: o `/summon` também |
| A-10 | a V5 (o diretor: a N1 encenada) e o dono | **No DEPOIS, a caçada de ensino da 1ª noite mata quem fica parado:** 8 golpes de ~3 em 9 s, a morte "pela criatura, de noite" (no ANTES, 6 golpes de 2 com a cura entre eles, o fim pelo tempo; ⚑ corrigido em 22/11/2026: a 1ª versão dizia "2 golpes"). O "golpe de 2 a 3" do plano (a 413) virou um teto de DANO por golpe, e o ensino dura 15 a 25 s: um jogador novo que congela morre na 1ª noite. A pergunta da 8.9 do doc 21 ("deu medo sem matar?") pede o contrário | `run/saida/aa_n1_parado/jogador.csv` e `saida_alpha-aa-noite1.log` (o DEPOIS, 00:15) | um teto de GOLPES no ensino (2 a 3 golpes e ela se enterra), ou a vida mínima no ensino (ela não tira o último ponto); medir de novo a N1 com o jogador parado e com o que foge |


## 9. O que não foi feito, e o DEPOIS

**Não feito (com o porquê e o dono):**
- **O contar dos móveis no aeroporto e no hospital** (o guarda-volumes, o armário de provas e 13 vasculháveis) e 4 das Ruínas (o equipamento
  de soldado, a 3ª lixeira, a banca de jornal, o guichê): não nasceram onde o censo contou.
- **O censo no DEPOIS:** não refeito (o integrador: "o loot muda pouco"); os 3 mundos do censo são do ANTES.
- **Da AA-1b** (fora deste corte): as 21 ações da V3 em captura, as fotos de perto da V1, as pranchas da V2, o FPS (a V1, a V2, a S1, a E1),
  o WAV e o kit de escuta (a S0, a S1, a S2, a E1).

**O DEPOIS (o integrador, 21/11/2026 ~02:45; FEITO às 21:20 a 00:49 sobre o `3e387735`: a 5.3, a 5.4 e a 6.1):** os mesmos roteiros sobre o main novo. Para medir de novo:
1. O ramo `alpha-aa` com o main de então (o merge do main no ramo; os roteiros `alpha-aa-*` só existem aqui).
2. Apagar `<pasta de build>/run/saves/medida_alpha_aa_2`, `_3` e `_4` (o `rodada_em.sh` só apaga os `teste_*`) e mover o `run/saida/aa_*` do
   ANTES para o lado; copiar o preset do eco (`pack/config/yosbr/config/sound_physics_remastered/*.properties` para o
   `run/config/sound_physics_remastered/`, até o A-03 ser consertado).
3. O jogador sintético: `DEVILSDEN_CALIBRACAO=1 DD_FRENTE=AA-1a DD_TAREFAS=":dev:runGametest" bash .../vaga_de_build.sh <worktree>/mods
   <pasta de build>` e `python lab/calibra_noite.py sintetico <pasta de build>/run-gametest/saida/sintetico/cacadas.csv`.
4. As noites e o tique: `bash .../maquina_sozinha.sh AA-1a bash .../rodada_em.sh <worktree> <pasta de build> -Pdevilsden.som alpha-aa-noites
   alpha-aa-tique` (~48 min); depois `bash .../maquina_sozinha.sh AA-1a-n bash .../rodada_em.sh <worktree> <pasta de build> -Pdevilsden.som
   alpha-aa-noite1 alpha-aa-noites-b` (~60 min, com os lugares raros); `python lab/calibra_noite.py noites|tique|presa <pasta de build>/run/saida`.
5. O censo na 2ª semente: `bash .../rodada_em.sh <worktree> <pasta de build> -Pdevilsden.som alpha-aa-censo2` (~35 min); depois
   `python lab/conta_loot_moveis.py <save>` em cada save (os 25 papel × nível).

> ⚑ 22/11/2026: o worktree e a pasta de build da AA-1a foram apagados na limpeza do disco, com o sim do dono. Os logs (os
> `saida_alpha-aa-*.log`, os `chamada*.log`, os `sintetico*.log` e os `depois*.log`) estão guardados em
> `C:\Users\pedro\.devilsden-build\arquivo-alpha\aa-build-logs\`; o `run/saida/aa_*`, os saves e as fotos de `run/screenshots/`
> não ficaram (as pranchas `aa-1a-*.jpg` estão no Git). O parágrafo abaixo descreve a pasta como era.

**A pasta de build** (fora do OneDrive, fora do Git): `C:/Users/pedro/.devilsden-build/wt-alpha-aa-build` (os logs `saida_alpha-aa-*.log`,
`chamada*.log` e `sintetico.log`; o `run/saida/aa_*`, os saves `medida_alpha_aa_1` e `_2`, as fotos em `run/screenshots/`; o
`run-gametest/` do sintético).

## 10. O custo

A transcrição desta AA-1a (o `custo_da_frente.py`, 22/11/2026 00:52): **~47 M eq** (o ANTES e o medidor até 17:18, ~30,6; a retomada depois
do A-08, os lugares raros, a N1, o abrigo e o DEPOIS, ~16) e os 2 subagentes da classificação das listas, ~2,3 M eq: **~49 a 50 M eq** (o
alvo 50, o teto 70). ⚠ Quase metade é a ESPERA na fila do cliente e da vaga1 (o trem com 7 builds inteiros no dia, a G1, a G3 e as frentes da
onda medindo), ~1,5 M eq por hora de espera em chamadas de 3 min: o contexto passou de 400 mil tokens, e cada chamada de espera relê tudo.
