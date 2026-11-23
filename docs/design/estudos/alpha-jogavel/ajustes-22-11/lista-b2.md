# A lista da B2: a ruína pendurada no morro

atualizado: 22/11/2026
cobre: a 1ª tarefa da frente B2 dos ajustes de 22/11/2026 (o pedido `pedidos/B2.md`, a causa no `escopo.md`, seção "B2"): o que muda na `PlantaDaRuina`, onde, e a prova de cada linha; as linhas citam o main de antes (`9307c7ee`)

> O padrão é o do pedido (o integrador; o dono pode mudar): o limite 4, as 16 tentativas, a ruína sem prédio fica só com o entulho. O que
> está marcado **PROPOSTA do agente** é escolha desta frente, com o porquê.

## 1. O que muda

| # | o que muda | onde (o main de antes) | a prova |
|---|---|---|---|
| 1 | **O declive por prédio:** depois do `livre` de cada tentativa, o chão cru é medido nos cantos das células de 4 do gerador (`QuedasDoMundo.CELULA_DO_GERADOR`) que limitam as colunas do lote com 1 bloco de folga (desde a revisão da junção 30, só esses: o fim da faixa é o ceilDiv); o lugar vale se nenhum canto fica a mais de `DECLIVE = 4` do piso (pela lição do canto da célula, o corte e o aterro de CADA coluna ficam até 4) | `PlantaDaRuina.java:92-102` (o `livre` e o piso) | o `PlantaDaRuinaTest`: no relevo nas células e no serrilhado nas células, nenhum prédio de ruína com um canto ou uma coluna a mais de 4 do piso |
| 2 | **O piso:** o de hoje (o chão cru do meio do lote) quando cabe; senão, o meio entre o canto mais alto e o mais baixo (o `Math.floorDiv(maior + menor, 2)`, como o nível do assento das quedas); se os cantos variam mais que 8, o lugar não serve | `PlantaDaRuina.java:102` | o teste conta os pisos que mudaram (nenhuma medida zero) |
| 3 | **As tentativas de 8 para 16**, as 8 primeiras com os sorteios de hoje (`k*131 + t*7` não colide até t = 15). **PROPOSTA do agente:** as 8 a mais só valem para o prédio que o declive recusou numa tentativa; o prédio que só esbarra no `livre` (num outro prédio, numa rodovia, num trilho) fica com as 8 de hoje. Assim, onde nenhum canto fica a mais de 4 do piso de antes (o chão plano, o chão de ondas dos mundos das digitais), nada é recusado, o piso fica o de antes e a planta sai idêntica à de hoje, bit a bit (a frase de antes, "onde o declive não recusa nada", era falsa: o piso de antes que não cabe muda sem recusa; a revisão da junção 30) | `PlantaDaRuina.java:82` | o teste: as 200 plantas do chão plano com a digital tirada do main ANTES do conserto |
| 4 | **Os cantos guardados** num mapa da ruína (as tentativas e os prédios não medem duas vezes o mesmo canto); a conta para cedo quando os cantos já variam mais que 8 | nova, na `PlantaDaRuina` | o teste conta as medidas do chão cru por ruína (o custo: hoje ~3 a 5) |
| 5 | **A ruína sem prédio** guarda só o entulho das explosões (as explosões não dependem dos prédios: `PlantaDaRuina.java:109-116` fica como está) | nada muda no código | o teste conta as ruínas sem prédio |
| 6 | **A regra de antes, só para as provas:** o `deAntes` (8 tentativas, o piso no chão do meio, sem o declive), pacote; no jogo, nunca | nova, na `PlantaDaRuina` | o teste: a digital do `deAntes` no relevo igual à do main ANTES do conserto (a calibração e a contagem comparam com a regra de antes de verdade) |

Não mudam (o pedido, 3.4): o `Povoado` da ruína e os 8 leitores do `ruinaDaCelula`; os povoados inteiros; as vilas (`PlantaDaVila`); o
estabelecimento solto (`PlantaDaRuina.java:120-144`, os 4 cantos a até 5).

## 2. As provas

| prova | onde | o que confere |
|---|---|---|
| o teste da planta (a vaga leve) | `PlantaDaRuinaTest` | (a) o chão plano: as 200 plantas iguais às do main (a digital de antes); (b) no relevo nas células e no serrilhado nas células (as ruínas de verdade do `Povoados.ruinaDaCelula`): nenhum prédio de ruína com o corte ou o aterro acima de 4, coluna a coluna e canto a canto; (c) a calibração: a regra de antes, no mesmo relevo, dá prédios acima de 4 (no mundo do dono, 30%); (d) a contagem de prédios contra a de hoje (o padrão: pelo menos 90%), as ruínas sem prédio, os pisos mudados e as medidas do chão cru por ruína; nenhuma medida zero |
| o roteiro no jogo | `mods/dev/roteiros/ajuste-b2-ruina.txt`, num mundo NOVO com a semente do dono `-977011983113982915` | as fotos de perto do espigão em (-3043, 120, 906): ANTES (o main) e DEPOIS (o ramo); as duas casas saem do pináculo ou mudam de lugar |
| a medida no save | os scripts do escopo (`...\scratchpad\escopo\B2\`), adaptados | o corte e o aterro dos prédios de ruína na área gerada, antes e depois |
| a prancha | `prancha_fotos.py` | ANTES e DEPOIS, do mesmo lugar e de perto |
| as digitais | o trem | nenhuma das 79 muda (o escopo); o `PlantaDaRuinaTest` traz uma linha `[medida]` nova (a digital das ruínas), conferida pelo próprio teste |

## 3. Os docs

- `docs/arquitetura/08-cidades-e-estradas.md`: "As ruínas soltas" (a regra), "Medido" (a linha das ruínas) e "Onde quebra" (a ruína
  pendurada no morro);
- `docs/aprendizados/o-canto-da-celula-e-o-teto-da-coluna.md`: o "O que foi medido" (a ruína: a regra nos cantos e o que a calibração
  mediu);
- a lição nova `docs/aprendizados/a-regra-de-lugar-compensa-so-quem-ela-recusa.md` (a linha 3 da tabela de cima, que responde a classe
  "a regra nova tira prédios: vamos subir as tentativas" e "o declive nas vilas"), com as duas linhas do índice (84 lições).

## 4. O que saiu (22/11/2026)

**O teste** (a vaga leve, `:ruinas:test --tests PlantaDaRuinaTest`): 5 de 5 verdes. As digitais de antes foram tiradas rodando o
mesmo teste no código do main (o `deAntes` trocado pelo `de` de antes): o chão plano `0xEA04F341643E0DACL`, o relevo
`0xD2E69A8152F916D8L`, o serrilhado `0x202C6189A2B9EA5FL` e o morro `0xA76CF5E68301BE58L`; com a B2, o chão plano igual e o `deAntes`
igual ao main nos três relevos.

| o relevo (nas células) | antes: prédios, acima de 4 / 8 / 15 (a pior coluna do lote) | com a B2 (dos de antes), as ruínas sem prédio | o pior canto e a pior coluna (o lote e a folga) | medidas por ruína |
|---|---|---|---|---|
| o relevo | 2.443; 2,8% / 0,0% / 0 (9) | 2.412 (98,7%); 12 (0,9%) | 4 e 4 | 32,2 (eram 3,2) |
| o serrilhado | 2.530; 13,9% / 1,2% / 0 (14) | 2.366 (93,5%); 40 (2,9%) | 4 e 4 | 37,5 |
| o morro (dentes 42) | 2.575; 26,8% / 19,1% / 8,0% (37) | 1.958 (76,0%); 292 (20,8%) | 4 e 4 | 43,3 |

(Com os cantos da revisão da junção 30. Com a fileira a mais, a 1ª versão: 98,1%, 91,3% e 74,8%; 18, 64 e 317 ruínas sem prédio; 35,4,
41,7 e 46,2 medidas.)

**A calibração** ([[o-chao-de-mentira-se-calibra-pelo-jogo]] no acervo das lições): o relevo de sempre é suave para esta regra (2,8%
acima de 4, contra 30,7% no save do dono). Uma grade de 9 serrilhados (o limiar 0,3 / 0 / −0,4 × os dentes 14 / 28 / 42) achou o
**morro** (o limiar 0,3 e os dentes 42): 26,8% / 19,1% / 8,0% / 3,1% acima de 4 / 8 / 15 / 20, a ordem do save (30,7 / 13,7 / 7,0 / 4,8).
Na contagem, porém, o morro é mais duro que o mundo do dono (a serra de dentes altos não tem chão plano no disco): a contagem calibrada
é a do serrilhado (93,5%, contra 94,4% no save). O teste cobra: o serrilhado acima de 4 em ≥ 10% e a contagem ≥ 90%; o morro acima de
4 em ≥ 20%, acima de 15 em ≥ 4% e a contagem ≥ 70% (registrado como prova de esforço).

**No relevo do save do dono** (o `simula_b2.py` da frente, no scratchpad da sessão, sobre o `relevo.pkl` do escopo; o mesmo sorteio de
6.000 ruínas): a regra de antes, 1,86 prédios por ruína, 30,7% / 13,7% / 7,0% / 4,8% acima de 4 / 8 / 15 / 20; **a B2, 94,4% dos
prédios, 2,2% das ruínas sem prédio, ~45 cantos por ruína** (com os cantos da revisão da junção 30; com a fileira a mais eram 93,5%,
2,8% e ~51); a variante do escopo (16 tentativas para todos), 96,4% e 2,2% (eram 95,5% e 2,8%). No heightmap (o mundo, e não o chão
cru), 9,4% dos prédios da B2 ainda têm uma coluna a mais de 4 do piso, 1,5% a mais de 8 (eram 13,7%).

**No jogo, SÓ A B2, NO RELEVO DO MAIN** (sem a B1; a 1ª rodada do roteiro `ajuste-b2-ruina`, 22/11/2026 das ~19:40 às ~20:17, num
mundo novo com a semente do dono; ANTES no worktree do main `wt-ajuste-b2-antes`, DEPOIS no ramo, com o assento de antes da revisão da
junção 30; o lote e o piso pelo `/dd ir_predio` e a posição da câmera, o chão em volta lido do save pelo `mede_ruina.py` e o
`conta_ruina.py` da frente, sobre o leitor de chunks do escopo):
- ANTES, as mesmas casas do print e as medidas do escopo: a de reboco no lote (-3048, 902) a (-3038, 910), o piso 78, o chão em volta
  de 70 a 103 (o entalhe de 25, o pedestal de 8); a de tijolo no lote (-3038, 889) a (-3029, 895), o piso 118, de 94 a 133 (o paredão de
  15, a fundação pendurada de 24);
- DEPOIS, nenhuma casa no espigão (a casa mais perto a 400 blocos, o esqueleto a 586): a ruína guardou um MURO de reboco no ombro a
  sudeste do topo, o lote (-3024, 907) a (-3017, 913), o piso 103, o chão em volta de 99 a 107 (o corte e o aterro até 4); nos lotes das
  casas de antes, só o entulho das explosões (14 e 1 blocos); no quadrado de 90 × 90 do espigão, 138 blocos das Ruínas (eram 628);
- a prancha: `b2-ruina-antes-depois.jpg`, nesta pasta (5 pares; as fotos de 854 × 480, a janela padrão do cliente de teste). A foto de
  perto do muro pelo `ir_predio` (a câmera a 16 blocos da fachada norte) caiu dentro do morro; a foto do ombro, de sudeste (`b2_ombro`),
  entrou no roteiro, mas a rodada dela não rodou: o cliente ficou com as medidas da B3 das ~20:02 às ~21:00, e a frente parou a fila
  dela para não segurar o trem. Rodar de novo o roteiro (no ramo e no main) dá o 6º par.
- ⚑ **Na junção com a B1, o espigão vira morro** (o topo das colunas em volta de Y 100–133 para Y 62–83: o doc 06, "O relevo"; a
  lista-b1 avisava) e esta medida não vale lá: o muro do piso 103 não sai. Pela leitura do save da B1 (o verificador da junção 30, uma
  estimativa), as duas casas devem voltar ao lugar do print, num morro baixo, com o corte e o aterro até 4. A prova da B1 + B2 é a
  rodada do integrador no HEAD da junção, com o roteiro de agora (os alvos refeitos para o morro novo; as casas de frente e de quina).

**A linha 3, proposta do agente:** as 8 tentativas a mais só para o prédio que o declive recusou custam 2 pontos da contagem (94,4%
contra 96,4%) e compram as digitais: com as 16 para todos, o prédio que hoje esbarra 8 vezes no `livre` (perto de uma rodovia ou de
outro prédio) ganharia um lugar novo mesmo no chão plano, e as plantas dos mundos das digitais mudariam (o chão de ondas do Carros e da
decoração varia até ~2 nos cantos: ali nenhum canto passa de 4 do piso de antes, nada é recusado e o piso fica). Se o dono preferir os
96,4%, é trocar a linha das tentativas e tirar as digitais novas no trem.

## 5. A revisão da junção 30 (22/11/2026, o workflow wf_41b8eade-1a4)

| achado | o que foi feito |
|---|---|
| MÉDIO: a prova no jogo e os docs descrevem o espigão do relevo do main, que a B1 apaga na junção (o doc 06, "O relevo", dizia o contrário) | o "No jogo" do doc 08 e o §4 daqui marcados como "só a B2, no relevo do main (sem a B1)", com a ligação ao doc 06 e a previsão do verificador (as casas de volta ao lugar do print, num morro baixo); a prancha com o título refeito; o roteiro com o cabeçalho corrigido, os alvos do morro novo (Y 76 a 85) e as casas de frente e de quina pelo `ir_predio`. A rodada B1 + B2 é do integrador, no HEAD da junção |
| baixo 1: o assento media uma fileira de cantos a mais em +x/+z quando x1 + 1 (ou z1 + 1) é múltiplo de 4 | o fim da faixa de cantos virou o ceilDiv no `assento`; o `piorCanto` do teste conta os cantos coluna a coluna (à parte da conta do assento) e a `piorColuna` da prova cobre o lote e a folga; as digitais `COM_A_B2_*` refeitas (as de antes e a do chão plano iguais) |
| baixo 2: o noodle do ermo fica fora do interpolated; o túnel que abre num canto rebaixa o canto | registrado no javadoc do `assento`, no "Onde quebra" do doc 08 e no "Os limites" da lição do canto da célula (raro: o corte pode passar de 4 pela fundura do túnel, até ~4) |
| baixo 3: "onde o declive não recusa nada, a planta sai idêntica" é falso (o piso muda sem recusa) | a frase trocada pela condição real (nenhum canto a mais de 4 do piso de antes) no javadoc da `PlantaDaRuina`, no teste, no doc 08, na lição nova e aqui |
| baixo 4: a conferência das ruínas sem prédio era vazia (`vaziasHoje >= vaziasAntes`, com 0 antes) | agora `vaziasHoje > vaziasAntes` nos três relevos (12, 40 e 292), com a mensagem dos números |
