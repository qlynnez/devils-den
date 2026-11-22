# A lista da B2: a ruína pendurada no morro

atualizado: 22/11/2026
cobre: a 1ª tarefa da frente B2 dos ajustes de 22/11/2026 (o pedido `pedidos/B2.md`, a causa no `escopo.md`, seção "B2"): o que muda na `PlantaDaRuina`, onde, e a prova de cada linha; as linhas citam o main de antes (`9307c7ee`)

> O padrão é o do pedido (o integrador; o dono pode mudar): o limite 4, as 16 tentativas, a ruína sem prédio fica só com o entulho. O que
> está marcado **PROPOSTA do agente** é escolha desta frente, com o porquê.

## 1. O que muda

| # | o que muda | onde (o main de antes) | a prova |
|---|---|---|---|
| 1 | **O declive por prédio:** depois do `livre` de cada tentativa, o chão cru é medido nos cantos das células de 4 do gerador (`QuedasDoMundo.CELULA_DO_GERADOR`) que cobrem o lote com 1 bloco de folga; o lugar vale se nenhum canto fica a mais de `DECLIVE = 4` do piso (pela lição do canto da célula, o corte e o aterro de CADA coluna ficam até 4) | `PlantaDaRuina.java:92-102` (o `livre` e o piso) | o `PlantaDaRuinaTest`: no relevo nas células e no serrilhado nas células, nenhum prédio de ruína com um canto ou uma coluna a mais de 4 do piso |
| 2 | **O piso:** o de hoje (o chão cru do meio do lote) quando cabe; senão, o meio entre o canto mais alto e o mais baixo (o `Math.floorDiv(maior + menor, 2)`, como o nível do assento das quedas); se os cantos variam mais que 8, o lugar não serve | `PlantaDaRuina.java:102` | o teste conta os pisos que mudaram (nenhuma medida zero) |
| 3 | **As tentativas de 8 para 16**, as 8 primeiras com os sorteios de hoje (`k*131 + t*7` não colide até t = 15). **PROPOSTA do agente:** as 8 a mais só valem para o prédio que o declive recusou numa tentativa; o prédio que só esbarra no `livre` (num outro prédio, numa rodovia, num trilho) fica com as 8 de hoje. Assim, onde o declive não recusa nada (o chão plano, o chão de ondas dos mundos das digitais), a planta sai idêntica à de hoje, bit a bit | `PlantaDaRuina.java:82` | o teste: as 200 plantas do chão plano com a digital tirada do main ANTES do conserto |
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
  mediu).
