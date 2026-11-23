# A lista da B1: o solo que flutua

atualizado: 22/11/2026
cobre: a 1ª tarefa da frente B1 dos ajustes de 22/11/2026 (o pedido `pedidos/B1.md`; a causa, na seção "B1" do `escopo.md`): o piso no factor do relevo do mod Terra, a medida que escolhe o valor, a prova num mundo novo com a semente do dono (o roteiro, as fotos, a varredura), a ferramenta `lab/varre_flutuantes.py`, os docs e o que fica para depois

> O que está aqui é **PROPOSTA do agente** (os nomes, os lugares das fotos, os critérios), salvo as palavras do dono ("mostra alguns
> blocos do solo flutuando e isso precisa ser ajustado", `docs/design/04-ajustes-da-alpha.md:35`; às ~19:05, "Pode alisar", `:87`) e o
> que o pedido B1 manda. As regras comuns estão no `pedidos/comum.md`. A família travada é a **Te-relevo** (`familia.sh toma B1
> Te-relevo`).

## 1. O conserto: o piso no factor (o `lab/gera_terra.py` e o JSON que ele escreve)

| id | o que muda | onde | a prova |
|---|---|---|---|
| B1.1 | a constante `FATOR_MINIMO`, com o porquê (o factor do jogo vale 0,625 nas zonas "estilhaçadas" e solta o chão a mais de 100 blocos) e a medida que escolheu o valor | `lab/gera_terra.py:33-38` (junto do CENTRO, do ACHATAMENTO e dos PICOS) | o valor sai da medida B1.6, com a tabela no doc 06 |
| B1.2 | o `density_function/ermo/factor.json` novo: `max(FATOR_MINIMO, minecraft:overworld/factor)` | `lab/gera_terra.py:84-114` (o `funcoes_de_densidade`); sai em `mods/terra/src/main/resources/data/devilsden_terra/worldgen/density_function/ermo/factor.json` | o JSON gerado; o mundo novo abre com ele (B1.8) |
| B1.3 | o `sloped_cheese` do ermo lê o factor com o piso | `lab/gera_terra.py:110-113` → `density_function/ermo/sloped_cheese.json:27` | nenhum `minecraft:overworld/factor` no sloped_cheese |
| B1.4 | o roteador: o `initial_density_without_jaggedness` (a superfície preliminar) lê o mesmo factor, para ficar coerente com o terreno | `lab/gera_terra.py:212-215` → `noise_settings/ermo.json:234` | nenhum `minecraft:overworld/factor` no `ermo.json` |
| B1.5 | a conferência no gerador: o factor do jogo só aparece dentro do `ermo/factor.json`; se sobrar em outro JSON do relevo, o gerador para com erro | `lab/gera_terra.py` (o fim do `funcoes_de_densidade` e do `configuracao_de_ruido`) | `python lab/gera_terra.py` passa; o diff do JSON só mexe nos 3 arquivos |

## 2. A medida do valor

| id | o que | onde | a prova |
|---|---|---|---|
| B1.6 | refazer a medida do escopo: o `sloped_cheese` do mod simulado em blocos (as células 4 × 8 × 4, sem as cavernas e sem o vulcão), com mais áreas e mais pisos: áreas de 160 × 160 sorteadas por faixa do factor e pesadas pela fração de cada faixa no mapa (32 × 32 km da semente do dono), 2 sorteios para ver se o resultado se mantém; a fração do mapa que cada piso muda | os scripts do escopo, no scratchpad da sessão (`b1/mede_piso.py`, sobre o `ruido_mc.py` e o `simula_3d.py`) | a tabela no doc 06 (o piso × as peças, os blocos, as de vão ≥ 20, o topo mais alto e a fração do mapa mudada); o valor escolhido pela medida, nunca no chute (a curva não é monótona) |

## 3. A ferramenta

| id | o que | onde | a prova |
|---|---|---|---|
| B1.7 | `lab/varre_flutuantes.py`: lê as regiões de um save sem o jogo e conta as peças sem ligação com o chão pelas 6 faces, separadas em terreno, árvore e obra, com o vão até o chão; o recorte `--caixa`; as peças que cruzam a divisa de duas regiões contam (a margem) | `lab/varre_flutuantes.py` (novo, a partir do `nbtler.py`, do `local.py` e do `varre_flutuantes.py` do escopo) e a linha na tabela do `docs/arquitetura/01-ambiente.md` | acha na cópia do save do dono (a do escopo) a lente de 47 blocos do print em (−2857..−2855, 182..186, 568..576) e o L de 4 blocos em (−2848, 160..162, 568..569) |

## 4. A prova no jogo, num mundo novo

| id | o que | onde | a prova |
|---|---|---|---|
| B1.8 | o roteiro `ajuste-b1-flutuantes`: o mundo novo `teste_b1_flutuantes` com a semente do dono (−977011983113982915), ao meio-dia, sem chuva, sem as tempestades e sem as criaturas; o `/dd mapa` de raio 384 em volta de (−3040, 850) (a área medida: 48 × 48 chunks, os 3 pontos dentro); as fotos com a câmera parada (o `tp` absoluto), 2 por ponto do escopo: (−2856, 184, 572), o do print (da câmera do dono e de perto, com o L); (−2730, 100, 897), a ilha de 1.111 blocos; (−3360, 85, 1126), o pedaço de 158; no fim, o `/dd ir_vulcao` (o centro do vulcão mais perto vai ao log) | `mods/dev/roteiros/ajuste-b1-flutuantes.txt` | o ANTES roda no commit desta lista (sem o conserto: o código do main); o DEPOIS, no ramo com o conserto; a mesma rodada, o mesmo quadro |
| B1.9 | a varredura das duas rodadas, na mesma área | `python lab/varre_flutuantes.py <save> --caixa -3424 464 -2657 1231` | ANTES: as peças de terreno com vão ≥ 20, a do print entre elas; DEPOIS: nenhuma peça de terreno alta na área (o "pronto quando" do pedido) |
| B1.10 | a prancha ANTES/DEPOIS, do mesmo lugar e de perto | o `prancha_fotos.py` do integrador; a prancha em `ajustes-22-11/` | a prancha |
| B1.11 | o build do módulo (a Terra não tem teste do relevo: o `SemBauTest` e o `VulcoesTest` não leem o terreno) | a vaga leve: `:terra:compileJava :terra:processResources` | verde; o mundo novo abre com o JSON (B1.8) |

## 5. As digitais

| id | o que | a prova |
|---|---|---|
| B1.12 | as 79 ficam iguais: saem de contas no RelevoDeMentira (`HashDeAntes.java:194` e `:199`), não do terreno; o único dado do terreno que um teste lê é o `legacy_random_source` do `ermo.json` (`QuedasDoMundoTest.java:2846`), que não muda; os GameTests rodam no mundo plano | o trem do integrador |

## 6. Os docs

| id | o que | onde |
|---|---|---|
| B1.13 | "O relevo": o piso, o porquê, a tabela da medida, o que muda no mundo (a fração do mapa), a varredura ANTES/DEPOIS; o "Medido: 94% das colunas entre Y 48 e 79" conferido; o vulcão; "Onde quebra": o chão alto solto | `docs/arquitetura/06-o-chao-do-mundo.md` |
| B1.14 | a lição nova, se responder uma classe de propostas futuras (o factor baixo do jogo solta o chão; o piso se escolhe medindo, porque a curva não é monótona): as duas linhas do índice e a contagem 83 → 84 | `docs/aprendizados/` e o `00-indice.md` |
| B1.15 | a linha da ferramenta | `docs/arquitetura/01-ambiente.md` (só a linha dela) |

## 7. O que fica de fora (para a lista do depois, pelo integrador)

- Os pedaços pequenos rente ao chão, de outras fontes (o escopo, "As notas"): as tampas finas de lama seca sobre as ravinas do Leito Seco
  (o corte reto do canyon do jogo), os degraus dos espinhos de rocha e o escombro das crateras. No save do dono, ~500 peças e ~1.500
  blocos com vão ≥ 8, a maioria de 1 a 3 blocos.

## 8. Os riscos a conferir

- **A B2:** as casas da ruína no espigão (−3043, 906) e (−3032, 892) estão numa zona de factor 3,28 e 0,625 (conta do agente, pelo
  ruído refeito do escopo): o piso muda o relevo dali. Depois da junção, o espigão do print 17:31:36 muda junto.
- **O vulcão:** o cone que cai em factor baixo fica mais liso; conferir o vulcão do M1h (o "topo em Y 172") e o mais perto da área.
- **O save do dono** guarda os flutuantes já gerados; o conserto vale nos chunks novos (a emenda vira degrau). Jogar num mundo novo.

## 9. O resultado (22/11/2026, ~20:05)

| id | feito | onde ficou | a prova |
|---|---|---|---|
| B1.1 a B1.5 | sim | `lab/gera_terra.py:40-53` (`FATOR_MINIMO` 3,5 e o porquê), `:135-140` (o `factor.json` e o sloped_cheese), `:285` (o roteador), `:149-182` (o `RELEVO_DO_JOGO` e o `conferir_relevo`, desde a revisão da junção 30), `:92-108` e `:502-508` (nada se grava antes da conferência); o JSON: `factor.json` (novo), `sloped_cheese.json:27`, `ermo.json:234` | o gerador passa; o diff do JSON só nos 3 arquivos; a conferência pega as 4 voltas do relevo do jogo |
| B1.6 | sim: o 3,5 | a tabela no doc 06, "O relevo" | os 2 sorteios: de 2,67 a 3,95, só o 3,0 deixou pedaço com vão ≥ 20 (0,5 por 100 km², num sorteio); o 3,5 zera nos dois e muda 8,0% do mapa |
| B1.7 | sim | `lab/varre_flutuantes.py` e a linha no `01-ambiente.md` | no save do dono e no ANTES: a lente de 47 (vão 140) e o L de 4 (vão 92), com os outros 15 pedaços de vão ≥ 20 |
| B1.8 a B1.10 | sim | o roteiro; as pranchas `b1-print-antes-depois.jpg` e `b1-ilhas-antes-depois.jpg`, nesta pasta | a trava de terreno da área (o ALTO e a ILHA, desde a revisão da junção 30): 14 (1.473 blocos) → **0**; o topo da área: Y 186 → Y 92; `--zero` sai com 0 no DEPOIS e com 1 na caixa só da ilha de 158 do ANTES |
| B1.11 | sim | a vaga leve; desde a revisão da junção 30, o `RelevoDoErmoTest` novo (mods/terra/src/test) | `:terra:compileJava :terra:processResources` e o `RoteiroTest` (22 casos) verdes; o `RelevoDoErmoTest` (3 casos, a vaga leve de 22:47) verde |
| B1.12 | para o trem | — | — |
| B1.13 a B1.15 | sim | o doc 06, a lição `o-factor-baixo-solta-o-chao` (84 lições), o `01-ambiente.md` | o `python lab/t_docs.py` |

## 10. A revisão independente da junção 30 (22/11/2026, `wf_41b8eade-1a4`): os 5 achados baixos, consertados no ramo

| achado | o conserto | a prova |
|---|---|---|
| 1 (confirmado). O `--zero` só contava o ALTO e deixava passar a ilha baixa ou a cabeça de pináculo solta (a ilha de 158 do roteiro: vão 17, acima 7) | `lab/varre_flutuantes.py`: a trava conta também a ILHA (10 blocos ou mais, vão ≥ 8, acima ≥ 4); o docstring, o help e a saída alinhados | na caixa só da ilha de 158 do ANTES (`--caixa -3370 1118 -3350 1135`), a trava de antes saía 0 e a de agora sai 1; a área inteira: ANTES 14 na trava (sai 1), DEPOIS 0 (sai 0); no save do dono inteiro, o "acima ≥ 4" deixa de fora 14 dos 18 pedaços das zonas sem o piso (as tampas das ravinas, a pedra das cavernas) |
| 2. O piso no roteador tira a regra de superfície do fundo das covas: pedra crua no lugar da areia queimada ou da lama seca; a altura real cai ~5 nas zonas de factor < 0,8 | registrado no doc 06 ("O que muda no mundo") e na lição ("Os limites"); o roteador NÃO volta (a decisão é do dono, levada pelo integrador) | a pedra no topo da área: 16.195 → 17.165 colunas (+6%); o topo médio nas zonas < 0,8: 74,1 → 68,8 |
| 3. "O piso não muda o topo do vulcão" valia só para os 2 medidos | o doc 06 ("O que muda no mundo" e "O vulcão"): ~6% dos vulcões têm o platô em factor < 3,5, e o pico desce até ~20 blocos | 4 dos 64 vulcões de 32 × 32 km na semente do dono (a conta do revisor, refeita; o centro da célula (−1, 0) bate com o log da prova) |
| 4. "Todo piso de 2,67 a 3,95 zera" contradizia a linha do 3,0 | o `gera_terra.py`, o doc 06, a lição e esta lista: "só o 3,0 deixou algum (0,5 por 100 km², num sorteio)" | a tabela do doc 06 |
| 5. A trava do gerador só procurava o texto do factor | o `conferir_relevo` (o depth e o sloped_cheese do jogo em lugar nenhum, o factor, o offset e a jaggedness só nas nossas cópias, e o terreno e a superfície preliminar lendo o nosso factor), ANTES de gravar; o `RelevoDoErmoTest` trava o mesmo no build | o gerador de hoje passa e as 4 voltas plantadas reprovam, no Python e no `RelevoDoErmoTest` (3 casos verdes na vaga leve, `:terra:test`) |
