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
| as 3 primeiras noites de um mundo novo, nada forçado, o golpe de verdade | `alpha-aa-noite1` | `medida_alpha_aa_3` (20261003) | a máquina sozinha |
| o ermo bate (a espada) e o abrigo posto na N5; a marca do posto que sai e volta com o chunk | `alpha-aa-noites-b` | `medida_alpha_aa_4` (20261003) | a máquina sozinha |
| o censo (6 lugares), o vasculhar, a cama, as Ruínas, as vitrines dos veículos, a criatura de dia e de noite | `alpha-aa-dia` | `medida_alpha_aa_1` (20261003) | a fila do cliente |
| o censo numa semente que nenhuma frente usou | `alpha-aa-censo2` | `medida_alpha_aa_5` (20261122) | a fila do cliente |

Sem o jogo, depois: `lab/calibra_noite.py` (as noites, o sintético, o tique, o tempo presa), `lab/conta_loot_moveis.py` e
`lab/entidades_no_save.py` (o save), e dois leitores só desta auditoria, fora do Git (o resumo do log e o leitor das estruturas, dos
contêineres e das tabelas do save).

## 3. O medidor (a parte do mundo)

(a preencher com o medido)

## 4. O censo

(a preencher)

## 5. As noites medidas

(a preencher)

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

## 7. O custo do tique e nada no disco

(a preencher)

## 8. Os achados

(a preencher)

## 9. O que não foi feito

(a preencher)

## 10. O custo

(a preencher)
