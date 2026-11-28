# A Alpha jogável: o plano executável (o plano final)

atualizado: 19/11/2026
cobre: o plano final das 4 frentes da Alpha jogável (as criaturas da noite, o loot sem baú, o som, os gráficos configuráveis) e da publicação, depois das 4 críticas: as leituras do pedido com os padrões, a trava de coerência, a arquitetura (com a noite desenhada como jogo), 24 frentes em 3 anéis com os pacotes, a ordem do dono, o caminho crítico em dois ramos, a pista pesada, a primeira leva com a ordem da pista, a cota com a reserva, as perguntas ao dono em duas mensagens, os riscos e o que a crítica mudou; o pedido de cada frente fica em `pedidos/<id>.md`

19/11/2026, ~22:20 · o revisor final da frota de planejamento da Alpha (só leitura no projeto e na memória; escritos só este plano e
os pedidos em `pedidos/`). A matéria-prima: o pedido do dono (`docs/design/03-alpha-jogavel.md`, inteiro), o rascunho
(`plano-rascunho.md`, inteiro), as 4 críticas (`critica-cobertura.md`, `critica-tecnica.md`, `critica-terror.md`,
`critica-processo.md`, inteiras), os trechos dos 12 relatórios que decidem algo, a memória e o código conferido nesta sessão.

**Como ler.**
- As palavras do dono vão entre aspas, com a linha do pedido (`:NN` é `docs/design/03-alpha-jogavel.md:NN`). Todo o resto é
  **PROPOSTA**, salvo o marcado **FATO** (lido, medido ou citado).
- As fontes: `[lev-X §n]` é o `levantamento-X.md` desta pasta; `[pesq-X §n]`, a `pesquisa-X.md`; `[crit-cob Cn]`, `[crit-tec Mn]`,
  `[crit-ter An]` e `[crit-proc 2.n]`, os achados das críticas. Código: `caminho:linha` (o do jogo 1.20.1 pelo `python lab/fonte_mc.py`).
- O custo vem em **M eq** (1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, cada mensagem uma vez pelo `message.id`) e em
  **pontos** da semanal. A régua tem incerteza (0.3).
- **Qn** é pergunta ao dono (a seção 5), sempre com o padrão que vale até a resposta. Nenhuma trava o começo.
- Os **anéis**: o 1 é o que o dono pediu primeiro (as criaturas, o loot) e a publicação; o 2, o som e os gráficos; o 3, o acabamento
  que pode ir para a Alpha 1.2. A ordem do dono decide quem gasta a cota primeiro (0.4).

**O que se mediu e se conferiu nesta sessão (FATO, 19/11/2026):**
- o `get_usage` às 22:20: o plano "Ultra", a semanal de todos os modelos em **14%** (4% às 19:51, 7% às 20:20, 11% às 20:50, 12% às
  21:44, com a frota rodando), renova em 26/11/2026 às 17:00 de Brasília; o uso extra desligado;
- a lore: "não vai parar até isso conseguir te infectar" e "uma figura toda preta" (`docs/lore/02-o-virus-noturno.md:38-41`); os vulcões
  "para outro momento" (`:43-47`);
- o Trailer 3: "a criatura avança quando elas apagam. A fogueira quase apagando é por que a porta se abre"
  (`docs/video/trailer-03-fora-das-cidades.md:85-86`): quem apaga é a luz, não a criatura;
- o gerador do loot: "a comida vem do loot e das plantas" e "o balde de agua e' raro, e funciona normalmente" (`lab/gera_loot.py:13-14`);
  a memória da água: "a água vira um recurso raro do loot" ([[agua-nao-gerada]]); a lã e o barbante estão em 13 das 14 tabelas, e nada
  mais no mundo os dá (sem ovelha nem aranha): sem eles, nenhuma cama do jogo se fabrica;
- o dono, em 18/10: "um mod gratuito, não comercial, sem implicação legal"; a marca "pode aparecer, contanto que o nome não seja exibido";
  o armário de armas: "Futuramente, o jogador poderá abri-los para obter armas" ([[sem-restricoes-inventadas]]); o ElevenLabs gratuito
  "pede o crédito 'elevenlabs.io' [...] avisar o dono antes de publicar" ([[narracao-pelo-elevenlabs]]);
- a D3 da semana dupla: "de 4 a 6 pacotes ao mesmo tempo: começar com 4", e a D2 a D5 valem para a Alpha com os padrões
  ([[semana-dupla-19-a-26-11]]);
- o código do projeto: a porta gerada é AR (`Arquiteto.java:631-639`); a janela gerada é peça nossa, nenhum `Blocks.GLASS*` nem porta do
  jogo fora das vitrines do dev (grep nos mods); a `Construcao` grava `devilsden_ruinas:chests/<categoria>` (`Construcao.java:345-351`); o
  `GuardadoBlockEntity` tem 27 lugares fixos, o `ChestMenu.threeRows` e o `isOwnContainer` só para o `ChestMenu`
  (`GuardadoBlockEntity.java:29`, `:46-47`, `:73-74`, `:94`); o pedaço do veículo acha o meio até 11 blocos (`ParteDoCarro.java:74-84`); o
  roteiro para em 20 min e não tem passo de movimento (`Roteiro.java:38-51`); o mundo do roteiro nasce no criativo, com o baú bônus
  desligado (`ExecutorRoteiro.java:203-205`);
- os scripts da pista (`C:\Users\pedro\.devilsden-build\integrador\`): o `rodada_em.sh` não olha a `vaga1`, dá a trava das fotos como
  abandonada aos 90 min, apaga o save `teste_*` e não passa argumentos ao Gradle (`:7`, `:10-13`, `:17-19`, `:21`); o `vaga_de_build.sh`
  espera a rodada (`:24`) e roda `build --offline` (`:31`);
- o jogo 1.20.1 e a Fabric API 0.92.12: o `disableSaving()` (`FabricEntityTypeBuilder.java:154`, `:449`); o `shouldRenderAtSqrDistance`
  pela caixa × 64 × `viewScale` (`Entity.java:1524-1532`); o `getVisibilityPercent` não olha a luz (`LivingEntity.java:838-866`); o
  `Player.disableShield` (`Player.java:1264`); o `shouldDespawnInPeaceful` (`Mob.java:671-677`); o `makeMockServerPlayerInLevel`
  (`GameTestHelper.java:227`); o `Container.stillValidBlockEntity` (`Container.java:78-82`); o `ServerLevel.isPositionEntityTicking`
  (`ServerLevel.java:1535`) e o `destroyBlockProgress` do servidor (`:900`); o `ItemEntity.setExtendedLifetime` (`ItemEntity.java:409`); o
  `BlockItem.place` (`BlockItem.java:55`);
- a régua no plano Ultra, pela memória: a 4D (13/11) mediu ~55,6 M eq com a semanal de 37% a 50% "só com a 4D e o integrador"
  ([[frente-4d-feita]]); a autoauditoria da decoração, ~76,6 M eq da agente com a semanal de 51% a ~63%, mais a revisão e a reverificação;
  a frota da rota nova, 66,7 M eq em ~8 pontos ([[estimar-custo-antes]], as medidas 19, 20 e 21);
- os docs 21 a 24 de `docs/arquitetura/` estão livres (o último é o 20); o `lab/t_docs.py` só lê os `.md` da raiz de cada acervo (esta
  pasta não entra nele).

---

## 0. Em uma página

### 0.1 O que entra

Os 4 pedidos de 19/11/2026, inteiros, mais a publicação, em **24 frentes** (3 de base, 7 das criaturas, 4 do loot, 3 do som, 4 dos
gráficos, 2 da publicação e a autoauditoria), cortadas em pacotes de contexto limpo onde o tamanho pede (a D2). A lógica é a que o dono
aprovou na decoração ([[decoracao-aprovada-replicar]]): a lista, a variação medida, as fotos, a autoauditoria com a revisão independente.
A ordem é a do dono: "começar adicionando inimigos" (`:30`), "a nossa segunda edição" (`:59`), "o terceiro recurso" (`:84`), "a quarta
edição" (`:90-91`).

1. **As criaturas** (V0 a V6), um mod novo, `devilsden_criaturas`. A criatura do Trailer 3 vira entidade, montada por um genoma de 64
   bits, "nunca a mesma criatura duas vezes", e volta mudada quando volta. **A noite é desenhada como jogo**: a caçada só acaba pelo
   atordoamento, pelo amanhecer ou quando ela pega o jogador (a lore: "não vai parar"); o abrigo custa (ela rói o que o jogador pôs; a
   fogueira queima lenha e apaga); o escuro esconde quem fica quieto e a luz entrega de longe; o fogo e a luz afastam no contato e no
   facho, sem zona eterna; a noite aparece na tela ("Noite 3 sobrevivida"); a 1ª noite sempre mostra a criatura; as camas da decoração
   marcam o renascer; nunca no disco, nunca de dia. A cama não deixa dormir.
2. **O loot** (L0 a L3): nenhum baú do jogo no mapa (a rede de segurança, as receitas fora, o baú bônus fora, o censo dando 0). Comida,
   espadas, armaduras e o escudo do jogo (o balde de água e as sementes raros, até a resposta da Q10), em todo móvel que "teoricamente
   consegue guardar" (a decoração e as Ruínas) e em todo tipo de veículo que tem um dentro (a moto, o trem e o avião inclusive).
3. **O som** (S0 a S2): o material de cada bloco com o som do material; o eco pelo Sound Physics Remastered; um motor de vento nosso que
   não se repete; os sons da criatura (V6).
4. **Os gráficos** (G0 a G3): o Sodium e o Iris; o conserto da guarda; o "Devils Den Shaders", um fork do Photon no último commit MIT, com
   a noite igual em todos os degraus e a sombra dos veículos só no Ultra; o menu "Qualidade gráfica" com 5 degraus e a escolha na 1ª
   abertura.
5. **A publicação** (P0, P1): o projeto de mod aberto cedo (a moderação começa já), a fumaça do pack de hoje, o jar exato na instalação
   limpa, o servidor dedicado de fumaça e o envio só com o sim do dono, na hora.

**O que a Alpha NÃO tem (pelo pedido e pelos padrões; cada linha com o porquê na seção 1):** armas de fogo; itens novos do modpack
([[loot-overhaul-futuro]]); animação de props e veículos (abrir é a tela do inventário); andar no teto (a emboscada parada entra; Q32); a
erguida, a emendada e a pilha (Q30); a "infecção" da lore (o golpe é dano; Q16); os vulcões como abrigo (a lore guardou; Q13); a busca
cronometrada e a fartura configurável; o AmbientSounds, o LambDynamicLights, o Sodium Extra e o Distant Horizons (Q40, Q44, Q45); o loot por
jogador no multijogador.

### 0.2 As frentes

"Pacotes" são os subagentes de contexto limpo de uma frente (um do começo ao fim de cada pacote; a costura no pedido). "Builds" são os
builds inteiros de que a frente precisa (o trem os junta). "Rodadas", as rodadas no jogo. O pedido de cada uma está em `pedidos/<id>.md`.

| id | o pedido | anel | o que faz | as famílias (4.1) | depende de | alvo / teto (M eq) | horas | builds | rodadas | pacotes |
|---|---|---|---|---|---|---|---|---|---|---|
| **R-A** | todos | 1 | a reserva: R-A1 (o integrador: os cascos, o registro, os GameTests vazios, os contratos do núcleo, as mensagens) e R-A2 (um agente limpo: os ganchos da decoração, do Carros e dos desenhistas) | dev, N, D-r, rend, docs | nada | 22 / 35 | 3-5 | 0 | 0 | 2 |
| **B0** | todos | 1 | a fábrica: as travas nos scripts, a máquina sozinha, o quadro, o relógio, a régua de todas as transcrições, o trem e o expresso, a fila de máquina | fora do repo | nada | 35 / 55 | 5-9 | 1 | 0 | 1 |
| **E1** | todos | 1 | a estação: o `medir_fps` e o FPS de base, o `limite`, o `andar`/`correr`/`olhar`, o jogador de teste, o `gravar`, o WAV do OpenAL provado cedo, a análise do som, o lote e os olhos | dev-rot, dev-jt, L-an | nada | 55 / 80 | 10-16 | 1-2 | 3 | 2 |
| **V0** | 1 | 1 | o tronco: a entidade sem disco, o genoma depois do construtor, o "não morre", o desenho a distância fixa, a noite por faixa, o sono, o Pacífico, o recuo, o diretor mínimo em chunk que tica, o `/dd criatura`, o GameTest em sobrevivência, os encaixes das metas | V-e, V-d, V-g, V-c, dev-gt | R-A1 | 58 / 85 | 10-15 | 1-2 | 1-2 | 1 |
| **V1** | 1 | 1 | o corpo: a conversão do trailer e a biblioteca (o lab), o modelo por indivíduo, a pele, o nível de detalhe, o custo | L-v, V-c | nada (o lab); V0 no main (o Java) | 62 / 90 | 12-18 | 2 | 3 | 2 |
| **V2** | 1 | 1 | a variedade: o genoma, o fenótipo, a assinatura, a memória, os temperamentos, a volta mudada, o crescer pelas noites; as partes; as pranchas nas condições reais | L-v, V-g, V-c | V0 (a conta); V1 no main (as partes) | 60 / 85 | 10-15 | 1-2 | 2 | 2 |
| **V3** | 1 | 1 | as ações: o rastejar procedural, as ações como dado (JSON), os avisos de ritmo, o animador | L-v, V-c | V1 no main | 50 / 72 | 9-13 | 1-2 | 2-3 | 1 |
| **V4** | 1 | 1 | a caça e o abrigo: a percepção, o flanco, o bote e o escudo, o atordoado e a volta mudada; o fogo e a luz no contato e no facho, a fogueira com lenha, o avaliador do caminho, o roer do que foi posto, as portas por noite, as trapaças | V-e, V-n, V-f | V0 no main | 88 / 125 | 16-24 | 2-3 | 3-4 | 2 |
| **V5** | 1 | 1 | o diretor e a noite como jogo: a caçada que não para, a N1 encenada, o vulto que sai andando, a noite pesada, a contagem e as conquistas, a mensagem de morte, o kit da 1ª noite, o grupo; a calibração com o jogador sintético e as noites por roteiro | V-d, V-adv, dev-v | V0 (o diretor); V1, V4 e a V2-conta no main (a calibração) | 95 / 135 | 18-26 | 2-3 | 5-7 | 2 |
| **V6** | 1 e 3 | 1 | os sons da criatura: a conversão, as 3 camadas, a voz por genoma, o timbre como chance, os passos com o chão, o prompt de mais tomadas, o crédito e o portão da licença | V-som | V0 | 32 / 48 | 5-9 | 1 | 1-2 | 1 |
| **L0** | 2 | 1 | o tronco do loot: as 14 tabelas com os mesmos ids, as novas, o Aspecto Flamejante, as receitas e o baú bônus fora, o vasculhar comum, o teste dos ids, o censo | L-t, T, Ru-v, dev-lo | nada | 45 / 65 | 7-11 | 1 | 1 | 1 |
| **L1** | 2 | 1 | os móveis: a rede de segurança, o loot nos fechados, a base, a indústria e o metrô; os tamanhos 5/9/18/27; o vasculhar nos móveis; as camas que marcam o renascer | D-g1, D-g2, D-gu, D-u, dev-l1 | L0 e R-A2 no main | 70 / 100 | 12-18 | 2 | 3 | 2 |
| **L2** | 2 | 1 | os veículos: a tabela por categoria, o clique pelo lado, o contêiner nosso, o inventário fora do pacote, o avião, os trens, as motos, os miúdos | C-g, dev-l2 | L0 no main | 70 / 100 | 12-18 | 2 | 3 | 2 |
| **L3** | 2 | 1 | as Ruínas guardam: a tabela dos ~23 candidatos (guarda ou não, e por quê) e o vasculhar neles | Ru-g, dev-l3 | L0 no main | 40 / 60 | 7-11 | 1 | 1-2 | 1 |
| **S0** | 3 | 2 | o som de cada material: a estimativa, a lista das dúvidas, o `Material` → SoundType, o estado, as camadas finas, o abrir e o fechar | L-ma, N-som, D-ma, C-r, Ru-s | nada (o lab); R-A2 no main (o Java) | 50 / 75 | 10-14 | 2 | 2 | 2 |
| **S1** | 3 | 2 | o eco: o Sound Physics Remastered, o preset, a medida do custo, a prova do eco | M-som | Q1; E1 (o WAV) | 25 / 40 | 4-8 | 0-1 | 2 | 1 |
| **S2** | 3 | 2 (o humor: 3) | o vento que não se repete: o gerador e o motor no cliente; o humor das ruínas | A-s, L-so | nada (o gerador); R-A1 (o `Medo`) | 55 / 80 | 10-15 | 1-2 | 2 | 2 |
| **G0** | 4 | 2 | a guarda consertada e provada com a sombra; o Sodium e o Iris no jogo de teste; as regressões | rend-g, dev-g0 | Q1; E1 (o FPS de base) | 30 / 48 | 5-9 | 1 | 2-3 | 1 |
| **G1** | 4 | 2 | o "Devils Den Shaders": o fork, os perfis, a Atmosfera debaixo do shader, a noite pelo alvo medido, a sombra dos veículos no Ultra | G-sh | G0; Q1 | 55 / 80 | 10-14 | 0 | 3 | 1 |
| **G2** | 4 | 3 | o visual do Devils Den no shader: a cor, os nossos blocos, a criatura, os itens de luz | G-sh, L-gp | G1 | 40 / 60 | 8-12 | 0-1 | 2 | 1 |
| **G3** | 4 | 2 | o menu "Qualidade gráfica": os 5 degraus, a 1ª abertura, as pontes depois do sim, a entrega do shader no `preLaunch`, os padrões pelo YOSBR | G-me, M-cfg | R-A1; G0 (as pontes); Q1 | 52 / 75 | 9-13 | 1-2 | 2 | 1 |
| **P0** | publicar | 1 | o pacote consertado, a fumaça do pack de hoje, o projeto de mod com os módulos de hoje, a página em inglês primeiro | M | R-A1; Q2, Q3 | 28 / 42 | 4-7 | 1 | 0 + a fumaça | 1 |
| **P1** | publicar | 1 | a Alpha montada: o jar exato, a instalação limpa, o pack no app, a 2ª importação, o servidor de fumaça como é, o envio com o sim | M | a AA; o mod aprovado | 40 / 60 | 6-10 | 1 | 1 + a instalação | 1 |
| **AA** | todos | 1 | a autoauditoria: o medidor cheio, as noites com tudo junto, os consertos aos mesmos agentes; a revisão independente e a reverificação; a 2ª noite do dono | leitura | as frentes do corte escolhido | 120 / 160 | 14-22 | 2-3 | 2-3 | 2 |
| **total** | | | | | | **1.277 / 1.855** | ~216 a 332 h de agente | ~27 a 38 (~12 a 16 trens) | ~46 a 55 | 35 |

Por anel (alvo): **o anel 1, 970** (R-A, B0, E1, V0 a V6, L0 a L3, P0, P1, AA); **o anel 2, 267** (S0, S1, S2, G0, G1, G3); **o anel 3,
40** (a G2; mais o humor da S2 e as "partes 2" declaradas, dentro dos tetos). Os pacotes ficam de ~15 a ~55 M eq no alvo, salvo o 1º
da AA (~80: a medida inteira de tudo, como a da decoração, que custou ~77).

### 0.3 O custo total, a régua e a incerteza

- **A soma dos agentes:** alvo 1.277, teto 1.855 M eq. O rascunho somava 970; as críticas acrescentaram ~307: a noite como jogo e a variedade
  (+100 na V4, na V5, na V2 e na V6), a autoauditoria medida (+65), as Ruínas (a L3, +40), os móveis e os veículos (+35 na L0, na L1 e na
  L2), a reserva e as ferramentas das provas (+27 na R-A, no B0 e na E1) e os consertos técnicos e da publicação (+40 na V0, na V1, na V3,
  na S2, na G0, na G1, na G3, na P0 e na P1). O alvo das tecnologias que o projeto nunca fez já leva +50% [lev-processo §5.4]. A economia dos pedidos enxutos
  (de ~110 a ~200 M eq [crit-proc 2.5]) **não** está descontada: ela é a folga.
- **Com o integrador e a folga** (× 1,10 a 1,15 para as ressalvas e os achados; × 1,10 a 1,20 para o integrador, o trem e os olhos):
  **~1.545 (o alvo × 1,21), ~1.650 no meio (× 1,29), ~2.560 no topo (o teto × 1,38) M eq.**
- **A régua (M eq por ponto da semanal) no plano Ultra discorda entre as medidas** (FATO, a memória): a frota de leitura de 14/11 deu ~8,3;
  a 4D (código, 13/11) ~4,3 contando só a frente (os 13 pontos incluem o integrador); a autoauditoria da decoração ~6,4 só com a agente, ~9,6
  com a revisão e a reverificação convertidas. A Alpha é trabalho de código: **planeja-se com ~6**, com a faixa de 4,3 a 8,3.
- **Em pontos:** o melhor caso (~1.545 a 8,3) **~186**; o esperado (~1.650 a 6) **~275**; o de cima (~2.560 a 6) **~430**, e ~595 a 4,3. Por
  anel, no esperado: o 1 ~209, o 2 ~57, o 3 ~9.
- **O que a conta tem (FATO, 22:20 de 19/11):** 14%; com o reinício gratuito do dono aos 100% ([[semana-dupla-19-a-26-11]]), **~186 pontos
  até 26/11 às 17:00** (86 + 100), menos o fim desta frota e o que a sessão de vídeo gastar da mesma conta; mais ~100 a cada renovação
  (26/11, 03/12). **No esperado, nem o anel 1 inteiro cabe antes de 26/11: a obra para na pausa segura da 2ª cota (~22-23/11) e volta em
  26/11 às 17:00.** Só o melhor caso cabe nas duas cotas.
- **A régua se mede de novo nas primeiras 6 h** pela soma de TODAS as transcrições do projeto entre dois `get_usage` com 3 h ou mais de
  intervalo (o script do B0); o integrador refaz o calendário e o diz ao dono [crit-proc 2.1, 2.14].
- **A máquina:** ~55 a 75 h de pista pesada (~12 a 16 trens de 75 a 140 min com as mortes e o Carros refeito; as rodadas das frentes do
  caminho crítico pelo próprio worktree; o lote para as outras; ~12 a 14 h com a máquina sozinha; ~2 h da instalação limpa) [crit-proc 2.6].

### 0.4 A ordem e o calendário

**A ordem da cota é a do dono** [crit-cob C4]: o anel 1 primeiro (as criaturas e o loot, que o "sobreviver às noites" pede, e a
publicação); o anel 2 (o som e os gráficos) só entra quando a régua medida mostrar que ele cabe sem atrasar o anel 1, ou com o uso extra
do dono (Q5), ou depois da renovação de 26/11; o anel 3 vai para a Alpha 1.2 se faltar cota. O paralelo serve o caminho crítico, em dois
ramos [crit-proc 2.6]:

```
R-A1 (~1 h) ─┬─ V0 ──[expresso]──┬─ V4 (a caça ‖ o abrigo) ──────────┐
             │                   ├─ V5 (o diretor) ──[expresso]──────┼─ V5 (a calibração) ─┐
             │                   ├─ V2 (a conta) ─────────────────────┘                    │
             │                   └─ V6 (os sons) ──────────────────────────────────────────┤
V1 (o lab, já) ── V1 (o Java, depois da V0) ──[expresso]── V2 (as partes) ‖ V3 (as ações) ─┼─ AA ── P1 ── o sim ── o envio
L0 (já) ──[trem]── L1 (a rede ‖ os novos) · L2 (o clique → o avião e os miúdos) · L3 ───────┤
E1 (já: o FPS de base, o movimento, o WAV) ─────────────────────────────────────────────────┤
P0 (com a Q2 e a Q3: o projeto de mod enviado cedo; a moderação corre) ─────────────────────┤
anel 2, pela régua: S0 · S1 · S2 · G0 ── G1 · G3 ──────────────────────────────────────────┘
B0 (as travas e o relógio já; o ensaio do trem com a R-A1; o expresso para o caminho crítico)
```

| quando (Brasília) | o que roda (o esperado, a régua ~6) |
|---|---|
| 19/11, ~22:30 a ~23:30 | a R-A1 e a mensagem 1 ao dono (o integrador); o B0.3 (os scripts); a V1 (o lab), a L0 e a E1 já começam |
| 20/11, madrugada | a V0 (com a R-A1); a R-A2 (um agente limpo); o ensaio do trem com a R-A1; o FPS de base da E1 com a máquina sozinha |
| 20/11, dia | o 1º expresso (a R-A2, a V0, a L0); a V4 (2 pacotes), a V5 (o diretor), a V2 (a conta) e a V6; a L1, a L2 e a L3; a P0 com a Q2 e a Q3 |
| 20/11, ~20:00 a 22:00 | o 1º 100% de dia (o aviso aos ~90%, a pausa segura aos 97%); o dono aperta o reinício |
| 21/11 | a V1 (o Java) no main: a V2 (as partes) e a V3; a V4 e a V5 no main: a calibração; o anel 2 se a régua deixar |
| 21 e 22/11 | a 1ª noite do dono (um mundo do zero, 3 noites, ~1 h); o kit de escuta |
| ~22 a 23/11 | a 2ª cota chega à reserva (~35 pontos): só o caminho crítico; aos 97%, a pausa segura e a fila de máquina |
| 23 a 26/11 | o vão: as tarefas do dono (a noite, os sons, as respostas, o "Import" da fumaça) e a fila de máquina sem agente |
| 26/11, 17:00 | a renovação: o que falta do anel 1, depois o anel 2 |
| 27 a 29/11 | o conteúdo fecha; a AA (2 pacotes) e a 2ª noite do dono |
| 28 a 30/11 | a P1 (o jar exato, a instalação limpa, o pack no app, o servidor); o sim do dono; o envio |
| depois | a moderação (duas filas: o mod, depois o pack; sem prazo documentado [pesq-pacote §5]); o projeto de mod já na fila desde ~20-21/11 |

**As três leituras** (a cota é o limite; a conta em 4.5):
- **(b) O esperado** (~275 pontos, a régua ~6): a tabela acima. O conteúdo fecha entre 27 e 29/11; o envio, entre 28 e 30/11.
- **(a) O melhor caso** (~186 pontos, a régua ~8,3): sem pausa; o conteúdo fecha em 24-25/11, o envio em 25-26/11.
- **(c) O de cima** (~430 pontos ou mais): cada renovação rende ~1 dia de obra; o fim vai de ~04 a ~11/12.

**As alavancas são do dono (Q5)** [crit-proc 2.1]: (i) aceitar a pausa (o padrão); (ii) ligar o uso extra, com o preço em dólares
calculado pelo integrador na tabela vigente da conta (decisão e dinheiro dele, nunca do agente); (iii) publicar antes o corte (o anel 1,
ou o 1 e o 2) e o resto na Alpha 1.2.

### 0.5 A primeira leva (agora, sem esperar nada)

- **O integrador** (~1 h): a **R-A1** (o 1º commit: os cascos, o registro, os GameTests vazios, os contratos do núcleo; sem tocar os 5
  arquivos da porta da CurseForge) e o hash nos pedidos; o **B0.3** (a `vaga1` no `rodada_em.sh`, os argumentos do Gradle, a trava das fotos
  com o PID, a `maquina-sozinha`); a **mensagem 1** ao dono (5.1).
- **Os 4 pacotes** (a D3: "começar com 4"; sobe a 5 ou 6 pela régua e pela memória medidas) [crit-proc 2.7]:
  1. **V0**, o tronco da criatura (com o commit da R-A1);
  2. **V1, o pacote 1** (o lab: a conversão, a biblioteca, a prévia), que não depende de nada;
  3. **L0**, o tronco do loot (as tabelas, as receitas, o baú bônus, o vasculhar, o censo);
  4. **E1**, a estação (o `medir_fps` e o FPS de base primeiro; o movimento e o jogador de teste; o WAV).
- **Junto, a R-A2** (um agente limpo, ~2-3 h: os ganchos da decoração, do Carros e dos desenhistas), que não conta como pacote de frente:
  ela é a reserva.
- **O 5º, quando o dono responder a Q2 e a Q3:** a **P0** (o projeto de mod com os módulos de hoje, para a moderação começar). O 6º, pela
  régua: a V4, depois a V5.
- **A ordem de quem entra na pista pesada:**
  1. **o ensaio do trem** (B0): o build inteiro do main com a R-A1, na `vaga1`, logo depois do commit (~70 min): a linha de base das
     digitais e a prova dos scripts consertados;
  2. **a E1, com a máquina sozinha:** o FPS de base nas 3 cenas e o ensaio do WAV e da gravação, assim que os passos compilarem (o
     `rodada_em.sh` compila do worktree);
  3. **o 1º trem expresso:** a R-A2, a V0 e a L0 (o que estiver pronto), com o GameTest depois do build;
  4. **a rodada do 1º trem:** a criatura nascendo à noite e sumindo de dia, sem nada no disco (a V0); o censo (a L0);
  5. **a V1 (o Java):** a vitrine e o custo, com a máquina sozinha;
  6. depois, pela fila da 4.4: o caminho crítico primeiro (os expressos da V4 e da V5, a calibração), o resto no lote.

---

## 1. As leituras

### 1.1 O pedido, frase a frase

| o dono disse | no jogo (PROPOSTA, salvo o que repete o dono) | frente |
|---|---|---|
| "recursos que tornam possível a gente já publicar esse mod pack, de forma que os jogadores consigam jogar o jogo propriamente dito" (`:18-21`); o objetivo "sobreviver às noites" (`:11`, `:81-82`) | a Alpha publicada na CurseForge, instalável pelo app, com o laço "achar comida e armas de dia, sobreviver à noite", e a noite contada na tela | P0, P1, V5 |
| "salvar isso na memória: para depois a gente voltar e trabalhar em cima desse planejamento de ambientação" (`:23-28`, `:99-102`) | **feito antes da frota**: a memória [[ambientacao-guardada-para-depois]] (19/11/2026, ~20:02) | — |
| a ordem: "começar adicionando inimigos" (`:30`), "focasse nessa frente agora" (`:44`), "o primeiro recurso" (`:57`), "a nossa segunda edição" (`:59`), "o terceiro recurso" (`:84`), "a quarta edição" (`:90-91`) | a cota e a pista gastam nessa ordem: o anel 1 (as criaturas, o loot) primeiro; o 2 (o som, os gráficos) pela régua (0.4) | todas |
| "adicionar essa criatura [...] com a pele meio escura" que a sessão de conteúdo fez (`:30-32`) | o corpo do `lab/video/criatura.py` (149 blocos, 50 ossos, as formas A, B e C) é a base; quase preta, pegando a luz | V1 |
| "aparece apenas à noite" (`:34`) | o diretor decide pelo relógio (`dayTime % 24000`), por faixa, nunca pelo `isNight()`: a trovoada é "noite" o dia todo no jogo (`Level.java:582-587`) | V0, V5 |
| "A gente desabilita o recurso do jogador dormir, até porque, mesmo que existam camas dentro do jogo, eu quero que ele não seja capaz de dormir" (`:34-36`) | nenhuma cama deixa dormir; as camas da decoração marcam onde o jogador renasce (a do jogo não se fabrica sem lã; Q22) | V0, L1 |
| "uma frequência não tão rara, mas não tão comum. A gente sabe medir isso" (`:36-37`) | um orçamento por noite (os sinais, os vultos, as caçadas), a escalada entre as noites, calibrado pelas noites medidas, pelo jogador sintético e pela noite do dono | V5 |
| "o jogador, ele tem que ter medo da noite" (`:39`) | a noite como jogo: o aviso antes do golpe, a percepção (o escuro esconde, a luz entrega), o abrigo que custa, a 1ª noite que mostra, a contagem na tela; nenhum susto de tela (⚑ trocado pelo susto que mata no escuro, o pedido de 22/11/2026: a J3) | V4, V5, V6, S2, G1 |
| "não pode ser facilmente eliminada. Não tem um jeito definitivo de matá-la. Tudo o que você pode fazer é só deixá-la meio atordoada ali por algum tempo, mas depois, logo em seguida, ela volta a te perseguir" (`:39-41`) | a vida nunca zera (o piso no `setHealth`); o atordoado em degraus; ela volta a mesma na mesma noite, MUDADA (a marca do atordoamento); a caçada não acaba por si: só pelo atordoamento, pelo amanhecer ou quando ela pega o jogador (Q11) | V0, V4, V5 |
| "A fraqueza dela vai ser o fogo, calor e a luz do sol, tanto que é por isso que essas criaturas não aparecem durante o dia" (`:41-42`) | o fogo e o calor atordoam no contato e afastam enquanto queimam; o sol a enterra e a tira do mundo; a luz (a lore) afasta no facho e impede o nascer, sem zona eterna (Q12) | V4, V5 |
| "nunca se sinta no mesmo lugar duas vezes [...] para os inimigos, isso também se aplique" (`:44-47`) | o genoma por criatura, os temperamentos, a memória por jogador | V2, V5 |
| o vírus que consegue "gerar matéria biológica ou [...] consumir recursos ali para crescer e se expandir" (`:50-51`) | a volta mudada (o toco vira broto); as criaturas das noites tardias maiores e mais complexas (Q14) | V2, V4 |
| "as formas mais bizarras, mais grotescas [...] um padrão tão vasto que o jogador nunca vai conseguir ver a mesma criatura duas vezes, e se ver vai ser um evento extremamente raro" (`:52-55`) | nenhuma assinatura de silhueta repetida para o mesmo jogador; ≥ 10^6 classes grossas; julgado nas condições reais (sem a visão noturna) | V2 |
| "caçam o jogador ali para dificultar um pouco mais a sobrevivência" (`:57-58`) | a caçada a 5,0-5,8 blocos/s (a corrida é 5,612), o golpe de 3 a 6 que a armadura reduz, o bote com aviso que desarma o escudo | V4 |
| "remover todo o baú de madeira padrão do Minecraft do jogo. Não existem mais esses baús no mapa" (`:58-60`) | nenhum baú, barril ou baú com armadilha no mundo gerado (o censo dá 0); as receitas e o baú bônus fora | L0, L1 |
| "Os itens são encontrados dentro dos blocos de decoração [...] gaveteiros, estantes, gavetas, bolsas, malas, mochilas" (`:60-67`) | todo móvel que guarda tem chance de loot; os grandes abrem a tela, os pequenos e os numerosos se vasculham (Q36) | L1, L2, L3 |
| "carros, motos, caminhões, aviões, etc. [...] qualquer tipo de veículo pode ter loot" (`:68-74`) | todo tipo que tem um dentro, pelo lado do clique; a tabela por categoria diz quem não tem um dentro e por quê (a bicicleta, as peças) | L2 |
| "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter loot" (`:74-75`) | a lista inteira, da decoração, do Carros E das Ruínas, cada um com "guarda" ou "não guarda, porque" | L1, L2, L3 |
| "puramente em comida e armas de defesa padrão do jogo [...] não vai trabalhar com armas de fogo [...] puramente trabalhar com espadas, armadura e comida" (`:77-79`) | comida, espadas, armaduras e o escudo; o balde de água e as sementes raros até a resposta (Q10: a única água do jogo); o resto sai (Q33) | L0 |
| "dentro de um espaço fechado, o barulho dos seus passos faz eco, e o barulho da criatura [...] também faz eco. Tem essa questão da reverberação" (`:84-86`) | o eco por raios em todo som com posição (os passos, a criatura, os blocos), pelo Sound Physics Remastered | S1 |
| "o barulho do vento não ser repetitivo" (`:86-87`) | o motor de vento em camadas, com segmentos sorteados e laços de durações primas; dentro de casa, abafado | S2 |
| "blocos metálicos fazem, ou blocos de decoração do modpack de decoração vão fazer, barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira" (`:87-89`) | cada bloco soa o próprio material; hoje 154 dos 282 móveis soam errado [lev-som §2.3] | S0 |
| "gráficos mais realistas e o jogador ser capaz de controlar como se fosse um videogame da vida real [...] do mais baixo até o mais alto [...] do mais realista ao mais básico" (`:91-94`) | 5 degraus, do Mínimo (sem shader) ao Ultra (com a sombra dos veículos); a escolha na 1ª abertura; a noite igual em todos | G0 a G3 |
| "não necessariamente precisa criar do zero [...] baixar isso e criar o nosso próprio" (`:96-97`) | o fork de um shader de licença aberta (o Photon no último commit MIT), com o nome nosso e o crédito | G1, G2 |
| "entrar no modo de planejamento [...] já começar a fase de implementação e não se preocupar com a cota [...] o mais rápido possível" (`:105-107`) | este plano; a primeira leva sem esperar o dono; sem o teto de 75% (o limite é o físico); o custo dito antes e medido; as alavancas da cota ao dono | todas |

### 1.2 Os pontos ambíguos e o padrão adotado

| o ponto | o padrão (vale até o dono responder) | por quê | Q |
|---|---|---|---|
| a ordem dos 4 pedidos com o paralelo | o paralelo fica, mas o anel 1 tem a prioridade na cota e na pista; o anel 2 entra pela régua; a "Alpha mínima" é o anel 1 jogável e publicável | o dono numerou os pedidos (1.1); com a cota presa, mais paralelo só antecipa a pausa [crit-cob C4; crit-proc 2.2] | Q5, Q9 |
| "ela volta a te perseguir" (`:41`) × "nunca [...] a mesma criatura duas vezes" (`:53-55`) | volta a MESMA na mesma noite, mas **mudada**: o atordoamento deixa a marca (o fogo, a crosta; o dano grande, o toco que vira broto; a cada volta, um broto cresce); cada noite traz criaturas novas, e as das noites tardias crescem (maiores, mais braços) | o paradoxo do levantamento: "Se ela voltar igual, o jogador a reconhece" [lev-criatura :399-400]; o V16, o V24 e o V25 custam de baixo a médio [lev-criatura :422-431] [crit-cob C5] | Q14 |
| a caçada que começou | só acaba pelo atordoamento (e ela volta), pelo sol ou pelo amanhecer, ou quando ela pega o jogador (então se enterra e só há sinais até o amanhecer); perdido o jogador (escondido no escuro, quieto), ela procura pelo som; o diretor dosa só o intervalo e a precisão da pista que dá a ela, nunca corta a caçada | a lore: "não vai parar até isso conseguir te infectar" (`docs/lore/02:40-41`); o dono: "Tudo o que você pode fazer é só deixá-la meio atordoada" (`:40`) [crit-cob C2; crit-ter A7] | Q11 |
| "não tão rara, mas não tão comum" | a 1ª noite sempre mostra: a revelação no crepúsculo (12.600 a 13.200, a 32-48 blocos, contra o céu) e uma caçada de ensino curta; a N2 com caçada em ~70%; da N3, uma por noite; da N4, a noite pesada (1 em 5 a 9); da N5, +1 espreitando; da N8, duas caçando; a medida decide | uma 1ª noite sem contato lê como "não acontece nada" [crit-ter A6] | Q21, Q24 |
| "não tem um jeito definitivo de matá-la" | nada do jogador mata; o `/kill` e o vazio removem (o dano que fura tudo) | o pedido; o precedente do Warden [pesq-terror §3.4] | — |
| o sol | ela se enterra na hora e sai do mundo (nada fica, nem no disco) | "não tem um jeito definitivo de matá-la" (`:40`); o "até a noite seguinte" do rascunho contradizia o "nada fica" [crit-cob C5] | — |
| o fogo e o calor (`:41`) | o fogo atordoa longo no contato (a flecha em chamas, o isqueiro, o bloco); a fogueira acesa afasta num raio de 4 a 6 blocos enquanto queima e **apaga sozinha** sem lenha (3 a 6 min; +2 a 4 por tora, carvão ou tábua; teto 12 a 15): "quando apagam, ela avança"; a lava, o magma e o fogo do chão só no contato; **ela nunca apaga nada** | o trailer (`trailer-03-fora-das-cidades.md:85-86`); "A fraqueza dela vai ser o fogo" (`:41`): a fraca ao fogo não vai até ele; a fogueira eterna e a lava viram abrigo grátis [crit-cob C6; crit-ter A2] | Q12, Q13 |
| a luz (a lore) | a luz de bloco ≥ 8 impede o nascer ali e a deixa mais lenta (−30 a −50%), mas ela passa e rói; a luz na mão a afasta no facho (±35°, ≤ 8 blocos) por 1 a 2 s e ela flanqueia; a luz parada não para o roer | a lore: "à exposição solar, à de lanternas e a qualquer fonte de luz" (`docs/lore/02`); sem zona eterna, o "só deixá-la meio atordoada" (`:40`) vale [crit-cob C6; crit-ter A4] | Q12, Q19 |
| o abrigo | ela rói, da N2, os blocos que o JOGADOR pôs (nunca os gerados), pela dureza: < 1, 4 a 8 s; 1 a 2,5, 15 a 30 s; 2,5 a 10, 45 a 90 s; a obsidiana nunca; com a rachadura e o estalo; na N1 só arranha | o mundo gera a porta como ar (`Arquiteto.java:631-639`): sem isso, 2 a 6 blocos duros vencem toda noite [crit-ter A1] | Q17 |
| a percepção | a visão pela luz no jogador (escuro 8 blocos, agachado 4; penumbra 16 a 24; claro ou luz na mão 48 a 64; sempre a ≤ 3); a escuta pelas vibrações do jogo (agachado não vibra; o contêiner de metal 16, o de madeira 6 a 8, comer 6, pôr bloco 16) | o "ver" do jogo ignora a luz (`LivingEntity.java:838-866`): sem isso, esconder-se não existe [crit-ter A3] | Q18 |
| "sem dormir" (`:34-36`) | nenhuma cama deixa dormir; as camas da decoração marcam o renascer forçado (o "mesmo que existam camas" do dono); o que cai de noite dura 10 min | sem lã, a cama do jogo não existe; morrer não pode custar a partida [crit-ter A7] | Q22 |
| a contagem | "Noite N" às 13.000 e "Noite N sobrevivida — recorde: M" às 23.459 (a sequência por jogador; a morte zera); as conquistas "Devils Den"; a mensagem de morte nossa | o único objetivo da Alpha não aparecia na tela [crit-ter A5] | Q20 |
| a luz da 1ª noite | um kit na 1ª vez que o jogador nasce (4 tochas e 2 pães; não é loot) | a tocha pede o carvão vegetal da Floresta Morta (14,3% da área) e o loot estrito tira a tocha [crit-ter A6] | Q21 |
| a tempestade conta como noite? | não: só o relógio | "aparece apenas à noite" (`:34`) | — |
| de dia, escondidas? | não existem de dia; o "se enterram, ficam escondidas em estruturas" da lore é de onde saem à noite | "não aparecem durante o dia" (`:42`) | — |
| os planos do corpo | o do trailer, a aranha de braços e a arrastada sem pernas (a mesma família de animação); a erguida, a emendada e a pilha depois, com o custo dito | cada plano com andar próprio pede animação nova [lev-criatura §9.5] [crit-cob C20] | Q30 |
| quais móveis guardam | todos os que "teoricamente conseguem guardar" (`:74-75`), da decoração, do Carros e das Ruínas; o vazio por desenho (o "cunhete vazio", o caixa eletrônico arrancado, o líquido) é razão escrita para não guardar | as palavras do dono [crit-cob C3, C13] | — |
| quem abre a tela e quem se vasculha | a tela: os armários, os gaveteiros, os guarda-roupas, as geladeiras, os cofres e as estantes grandes; o vasculhar (o clique solta 1 a 3 itens uma vez): as malas, as bolsas, as mochilas, as prateleiras, as gôndolas, as gavetas, as mesas com gaveta, as lixeiras, as caixas | sem bloco com ficha a mais no mercado de dezenas de gôndolas [pesq-loot §3.5] [crit-cob C19] | Q36 |
| "puramente espadas, armadura e comida" (`:79`) | comida, espadas, armaduras e o escudo; **o balde de água e as sementes ficam, raros, nas tabelas de comida**; o papel, o barbante, a vela, a tocha, a pederneira e as pepitas saem | o "puramente" veio junto da recusa das armas de fogo (`:78-79`); tirar o balde tira a única água do jogo (1.3) [crit-cob C1] | Q10, Q33 |
| até onde vão as espadas e as armaduras | madeira, pedra, ferro, couro e malha, sempre gastas; o diamante e o ouro fora, **por escolha do agente** (o equilíbrio), não por regra do dono | o "sem diamante" é "regra do agente" [pesq-loot :120-121] [crit-cob C10] | Q35 |
| a busca com tempo | não: abre na hora | o dono não pediu; "não punir a ação central" [pesq-terror §7] | — |
| a música do jogo à noite | sai à noite (de dia fica); a troca é uma linha | a música calma às 3 h dissolve o pavor [crit-ter M7] | Q28 |
| o "mais básico" e o "mais realista" | o Mínimo sem shader; o Ultra com a sombra dos veículos e o aviso "pede placa forte"; a 1ª abertura mostra a escolha com a sugestão pela placa | "como um jogo da Steam" (`:92-93`) [crit-cob C12] | Q42, Q43 |
| o terror igual nos degraus | a distância de simulação e a das criaturas fixas; a noite pelo mesmo alvo de luminância em todos os degraus | o nascer depende dos chunks que tiquetam (`ServerLevel.java:1543-1545`) e o escuro sem shader é o brilho do jogador [crit-ter M4] | Q44 |
| o Pacífico | nada nasce; trocar para o Pacífico no meio da caçada a faz se enterrar, e a noite não conta na sequência | no Pacífico o jogo apaga todo `Monster` na hora (`Mob.java:677`): seria uma fuga grátis [crit-ter M2] | — |

### 1.3 A trava de coerência: onde o pedido toca uma regra ou decisão antiga do dono

Cada linha cita as duas versões. O padrão vale até o dono dizer qual vale; nenhuma trava o começo.

| a regra antiga (a fonte) | o pedido de 19/11/2026 ou o desenho da Alpha | o padrão |
|---|---|---|
| **A água:** "a água jamais será gerada", mas o balde do loot "funciona normalmente": "a água vira um recurso raro do loot" ([[agua-nao-gerada]], 03/10/2026); "a comida vem do loot e das plantas" ([[sem-mobs-comuns]]; `lab/gera_loot.py:13-14`) | "puramente em comida e armas de defesa [...] espadas, armadura e comida" (`:77-79`) | **o balde de água e as sementes ficam, raros, nas tabelas de COMIDA**; sem eles não há água nenhuma no jogo (nem fonte, nem plantação irrigada) (Q10) |
| **A lore do vírus:** "não vai parar até isso conseguir te infectar" (`docs/lore/02-o-virus-noturno.md:40-41`) | o diretor do rascunho, que encerrava a caçada no pico e mandava a criatura ao bastidor (o ritmo do Left 4 Dead) | a caçada só acaba pelo atordoamento, pelo amanhecer ou quando ela pega o jogador; o alívio vem do esconderijo (Q11) |
| **A lore e o Trailer 3:** "A lanterna e a fogueira são a defesa, e a criatura avança quando elas apagam" (`trailer-03-fora-das-cidades.md:85-86`; [[virus-noturno-e-dia-z]]) | o rascunho leu ao contrário ("da 5ª noite, ela pode apagar a tocha e a fogueira"); e "A fraqueza dela vai ser o fogo" (`:41`) | ela nunca apaga nada; a fogueira apaga sozinha sem lenha, e então ela avança (Q12) |
| **A lore, os vulcões:** "serão as áreas mais seguras contra o vírus [...] isso vai para outro momento" (`docs/lore/02:43-47`) | o calor como fraqueza (`:41`): com o raio de calor, a região vulcânica (5,1% do mapa, o fogo verde eterno com luz 12) viraria o abrigo da Alpha | o calor natural (a lava, o magma, o fogo do chão) só no contato, sem raio: a ideia fica para o "outro momento" que a lore guardou; uma noite medida no vulcânico mostra se ele vira refúgio por acaso (Q13) |
| **A lore, a aparência:** "uma figura toda preta" (`docs/lore/02:38`) | "a pele meio escura" (`:31`) | quase preta e fosca, pegando a luz (o trailer) |
| **A lore, a infecção:** "não vai parar até isso conseguir te infectar" | "deixá-la meio atordoada" (`:40`); um golpe que mata | o golpe é dano (3 a 6; a armadura conta); a infecção fica para depois (Q16) |
| **O ElevenLabs:** o dono, 18/10/2026: "um mod gratuito, não comercial, sem implicação legal" ([[sem-restricoes-inventadas]]); o plano gratuito "pede o crédito 'elevenlabs.io' [...] avisar o dono antes de publicar" ([[narracao-pelo-elevenlabs]]) | a pesquisa: "o gratuito é só para uso não comercial" (os termos de 09/10/2026, §1(c) [pesq-som §6]) | os sons do zip entram no jogo de teste já; no zip publicado, com o sim do dono e o crédito "elevenlabs.io" no arquivo de créditos. A conferir antes (não é FATO): se o programa de recompensas da CurseForge no projeto conta como uso comercial (Q15) |
| **O armário de armas:** "Futuramente, o jogador poderá abri-los para obter armas, que estarão visíveis" ([[sem-restricoes-inventadas]], a resposta 2) | "o aberto é o vazio" (`Mobilia.java:470`; a Alpha sem armas de fogo) | o fechado dá espadas e armaduras; o aberto com as armas desenhadas fica vazio até as armas de fogo |
| **O teto de 75%** ([[cota-semanal-ate-75]], de volta em 14/11) | "não se preocupar com a cota de tokens" (`:106`) | sem o teto na Alpha (a memória já registra); o custo dito e medido ([[estimar-custo-antes]]) |
| **A D3 da semana dupla:** "de 4 a 6 pacotes ao mesmo tempo: começar com 4", com o padrão valendo para a Alpha ([[semana-dupla-19-a-26-11]]) | o rascunho começava com 6 ("o mais rápido possível", `:107`) | começa com 4 e sobe a 5 ou 6 pela régua e pela memória medidas (o padrão da D3) |
| **O Fear The Reaper era o lançamento dos inimigos** ([[lancamentos-e-trailers]], 18/10/2026; `docs/curseforge/02-pagina-e-texto.md:45-47`) | os inimigos entram na Alpha (`:30-57`) | vale o pedido de 19/11 (a memória já registra); o nome Fear The Reaper fica para um lançamento futuro; a P0 troca as frases da página |
| **Os itens exclusivos do overhaul** ([[loot-overhaul-futuro]], 06/10/2026) | "comida e armas de defesa padrão do jogo mesmo" (`:77-78`) | na Alpha, os do jogo; os exclusivos depois (a memória já registra) |
| **"Nenhum mob comum"** ([[sem-mobs-comuns]]; `SemMobsComunsMixin.java:25-31`; `lab/gera_terra.py:244-245`) | a criatura que caça (`:30-32`) | os mobs do jogo seguem fora (o mixin e as listas ficam); só as nossas nascem; a prova é a contagem só com `devilsden_criaturas:*` |
| **"As animações por último"** ([[ordem-depois-do-m4a2]]) | uma criatura "que persegue o jogador" (`:32`) | a criatura se anima (é o pedido); os props e os veículos seguem parados: abrir é a tela do inventário |
| **"Nada de fogo nem de lava"** ([[sem-fogo-nem-lava]], 11/10/2026) | "A fraqueza dela vai ser o fogo" (`:41`) | a regra é do que o mundo GERA; o fogo que o jogador acende e a criatura queimando ao sol são jogo. O fogo do jogador espalha na madeira morta das ruínas (`BlocosTerra.java:68-69`): a V4 mede onde e avisa o dono |
| **A lanterna da lore** × o loot estrito | "puramente com espadas, armadura e comida" (`:79`) | FATO: o ferro das espadas e das armaduras derrete em pepitas (`iron_nugget_from_smelting.json`); a tocha e a fogueira saem da madeira morta; a lanterna existe, pelo derretido |
| **O "baú" que o dono descreveu** × o código: desde 16/10/2026 o baú e o barril do prédio viram o móvel guardado, com a tela do baú [lev-loot §1.3] | "dentro de alguns baús espalhados pelo mapa, você colocou alguns itens" (`:58`) | tratar como o mundo antigo ou a tela parecida; o censo prova 0 baús do jogo num mundo novo; se achar algum, é defeito a caçar |

### 1.4 As divergências de texto (doc × código × web × medida): vale o que roda; o dono confirma o que importa

| o que | uma versão | a outra | o padrão |
|---|---|---|---|
| o Fabric API do manifesto | `lab/monta_modpack.py:4-5`, `:30` e `docs/curseforge/01-o-pacote.md:16`: o 9295874 = 0.92.12+1.20.1 | a CurseForge hoje: o 9295874 é o 0.165.0+26.3; o 0.92.12+1.20.1 é o **8784061** [pesq-pacote §1.1] | o 8784061; todo zip desde 30/10 provavelmente instala o errado |
| o catálogo do pack | `docs/modpack/00-catalogo.md:16-19`: "nenhum mod" | o zip de 30/10: 6 mods e a Fabric API | o zip; a R-A corrige o catálogo |
| a régua no Ultra | o rascunho: "o 8,3 é a única medida no Ultra" | a 4D (~4,3, código) e a autoauditoria (~6,4 a ~9,6) também são do Ultra (a memória) | planejar com ~6; medir nas primeiras 6 h (0.3) |
| a cota | 11% às 20:50 (o rascunho) | 12% às 21:44 (a crítica do processo); **14% às 22:20** (este plano) | o medido mais novo |
| o vidro gerado | a crítica do terror: "o vidro das janelas é gerado" (`Arquiteto.java:641`) | a técnica: "o mundo gerado não usa vidro do jogo" | as duas certas: a janela gerada é peça NOSSA; o vidro do jogo só existe posto pelo jogador. Ela quebra e rói só o que o jogador pôs (a marca do posto), nunca a janela gerada |
| o tempo do dono na instalação limpa | o rascunho: "~2 min" | os passos à mão: ~45-60 min, e o perfil no app 30-45 [lev-cliente §7.2] | ~1 a 1,5 h do dono (Q4) |
| a noite medida | o rascunho: "~25 min cada", "3 noites seguidas" | o roteiro para em 20 min e o `rodada_em.sh` apaga o `teste_*` (`Roteiro.java:51`; `rodada_em.sh:17-19`) | uma noite por roteiro (~8,7 min), o passo `limite`, o mundo de medida sem `teste_` |
| a altura da criatura de pé | ~2,4 m (`lab/video/criatura.py:7`) e ~2,5 m (o diário) | 2,16 a 2,24 m medidos no Blender [lev-criatura §3.1] | o medido ([[medido-no-jogo-vale]]) |
| os ossos e os blocos | 48 e 94 (o lote 2a) | 50 e 149 (o código) | o código |
| os barris do loot | o doc 08: 6 tipos, 1 em 5 deitado | o código: 11 tipos, 30% deitados (`Arquiteto.java:2525-2530`, `:2589-2590`) | o código; a L1 corrige o doc se mexer |
| os zumbis do `m0` | o doc 05: 25 e 26 | o `run/saida/m0/contagem.json`: 15 e 27 | só a linha de base do mundo comum |
| o jar do Carros | 31,7 MB (`docs/curseforge/01-o-pacote.md:26`) | 37,26 MB no zip 1.0.2; 43,23 MB em 06/11 | o medido; a P0 corrige |
| a página da CurseForge | "Nenhum mob comum" (`02-pagina-e-texto.md:43`); a noite do Fear The Reaper (`:45-47`) | a Alpha com a criatura | a P0 reescreve, com o inglês primeiro |
| o Reel 01 | "nenhuma criatura anda pelas terras" (`docs/video/reel-01-devils-den.md:392`) | a Alpha | é da sessão de vídeo: o integrador avisa, não muda |

---

## 2. A arquitetura

Cada decisão traz a evidência e as alternativas descartadas. Tudo aqui é PROPOSTA sobre os FATOS citados.

### 2.1 A criatura

**Onde mora: um mod novo, `mods/criaturas` (`devilsden_criaturas`), que depende só do núcleo e da Terra.**
- FATO: nenhum mod registra entidade hoje [lev-entidades §4.1]. A Terra tem o portão `DevilsDenTerra.ehMundoDevilsDen`
  (`DevilsDenTerra.java:63-65`). Os mods conversam pelo núcleo e pelas tags (`docs/design/02-roteiro-capitulo-1.md:32-41`).
- Sem as Ruínas, o Carros e a decoração: os esconderijos saem da leitura do mundo em jogo (a luz, o teto, o chão mole). Nenhuma geração
  muda: nenhuma digital. A exceção é a marca do posto (abaixo), que é um anexo de chunk, não geração.
- **Descartadas:** dentro da Terra ou da Atmosfera (mistura famílias); a GeckoLib 4.8.4 (a 1ª dependência de terceiros do servidor, sem
  medida, com a animação quebrada debaixo de shader, e a mesma variação de esconder e escalar ossos) [pesq-mob §6].

**A entidade.**
- `CriaturaDoVirus extends Monster`, na `MobCategory.MONSTER` (ganha o "há monstros por perto" da cama e a imunidade à chuva ácida,
  `ChuvaAcida.java:62`). O registro por `FabricEntityTypeBuilder.createMob()` com **`disableSaving()`** (`FabricEntityTypeBuilder.java:449`):
  ela nunca vai para o disco [crit-tec A1]. FATO: sem isso, a persistente é gravada com o chunk que descarrega (`Entity.java:1534-1547`) e
  volta de dia quando o jogador volta.
- **A "mesma criatura na mesma noite" mora no estado do diretor** (`EstadoDaNoite`: a semente, as marcas, o último alvo, o atordoado), que
  a recria se o jogador voltar de noite; ao carregar o mundo, a lista das ativas zera.
- O rastreio em **6 chunks** (96 blocos: cobre os vultos a ≤ 64 e limita o radar do F3) [crit-ter M3]; **o desenho a uma distância fixa**:
  o `shouldRenderAtSqrDistance` com 96 blocos, sem o `viewScale`, e o `getBoundingBoxForCulling` inflado pelo alcance do genoma (o molde do
  `Sniffer.java:441-443`); o "viu" do servidor usa a mesma distância [crit-tec M1]. FATO: sem isso, o cliente só a desenha a ~65 blocos no
  Mínimo e a ~130 no Ultra (`Entity.java:1524-1532`; `LevelRenderer.java:961`), e o terror muda com o degrau.
- A IA pelos `Goal`s, não pelo `Brain` do Warden [pesq-mob §3.2]. A caixa: 0,9 de largura por 1,25 rastejando e 2,2 de pé (`refreshDimensions`);
  o desenho passa da caixa (rastejando o corpo ocupa 1,97 × 2,55 m [lev-criatura §3.1]). No túnel de 1 de altura, ela se enterra e
  reaparece (a caixa de 1,25 não cabe) [crit-tec B3, M4] (⛑ 22/11/2026: com a escala da V2, de 0,70 a 1,40, a caixa rastejando vai de 0,875 a 1,75, e a de escala abaixo de 0,8 cabe e entra andando; o cavar fica para a que não cabe). O degrau sem pulo de 1,0 (`setMaxUpStep`) para o entulho [crit-ter M8]; a
  resistência ao recuo de 0,8 a 1,0 (o Warden tem 1,0) [crit-ter B1].
- **Não some longe** (o `removeWhenFarAway` falso e a persistência; quem a recolhe é o diretor); **no Pacífico não some na hora**
  (`shouldDespawnInPeaceful` falso): se enterra com a animação, e o diretor para [crit-ter M2]. Não monta (o `canRide` falso,
  `Warden.java:158-161`); imune a queda, sufocar e espinho; sem coleira; não solta loot nem XP.

**O genoma.** A semente é escolhida pelo diretor entre N candidatas (a memória do jogador) e gravada num `LONG` sincronizado
(`EntityDataSerializers.java:37`) **antes** do `addFreshEntity`; o `aplicarGenoma()` (no `setSemente`, no `readAdditionalSaveData` e, no
cliente, no `onSyncedDataUpdated`) troca a navegação (o campo não é `final`), o tamanho e os modificadores; as metas que dependem de gene
conferem no `canUse` [crit-tec B1]. FATO: o `Mob` cria a navegação e as metas no construtor (`Mob.java:119-134`), antes do genoma. O UUID
só serve de semente padrão do `/summon`. Nunca em `double`. Os genes são conta pura, no lado comum.

**O modelo: a árvore por indivíduo, montada de uma biblioteca de peças.**
- FATO: o projeto já lê `.bbmodel` em tempo de jogo e monta os `ModelPart` (`ModeloDoCarro.java:258-331`), liga e desliga partes por
  instância (`:223-239`) e desenha passadas tingidas (`CarroRenderer.java:199-205`); os construtores de `ModelPart` e `Cube` são públicos
  (`ModelPart.java:38`, `:207`) [pesq-mob §7.2].
- O corpo de partida é o do Trailer 3 (`lab/video/criatura.py`, só lido): 149 blocos sobre 50 ossos, as formas A, B e C, no pixel do
  jogador (0,9375/16 m). A conversão troca os eixos (X = x, Y = 24 − z, Z = y) [lev-criatura §4, §6.2].
- **Os nomes dos ossos são únicos** (`caroco_1..12`, `braco_<encaixe>_<n>`): o `PartDefinition.addOrReplaceChild` troca em silêncio o filho
  de mesmo nome (`PartDefinition.java:26-30`); a animação acha o osso pelo nome e pula o que falta (`KeyframeAnimations.java:19-21`). **O cache
  do osso mora com a árvore**, por semente, nunca no modelo único [crit-tec B2].
- A pele: 4 a 8 texturas de 128 × 128 por código, quase pretas (sRGB 18 a 39), tingidas, no máximo 2 passadas; nunca uma `DynamicTexture`
  por indivíduo (`RenderType.java:121-123`) [pesq-mob §7.5].
- O custo (FATO, contado): ~3.100 a 3.500 vértices por passada, ~14 mil com as passadas e a sombra do shader; não é o gargalo (um hatch
  custa ~6 vezes) [crit-tec §4]. O nível de detalhe (os dedos e os caroços somem além de 12 a 16 blocos; a silhueta de ~40 caixas além de 32)
  e a medida antes de fechar o orçamento.
- **Descartadas:** o supermodelo com todas as partes (reserva se a árvore falhar); o "Modded Entity" do Blockbench.

**As animações.**
- O rastejar é procedural, no `setupAnim` (o cálculo dos apoios do trailer, `criatura.py:478-498`, ligado ao `limbSwing`; o passo de 10 px, 3 a
  5 voltas por segundo [lev-criatura §6.4]).
- **As ações são DADO:** um JSON por ação em `assets/devilsden_criaturas/acoes/`, lido no recarregar dos recursos e montado com o
  `AnimationDefinition.Builder` (o mesmo caminho do `.bbmodel` do Carros), com os quadros redundantes cortados (fica o quadro onde a
  interpolação erra mais de ~0,5°) [crit-tec M2]. FATO: assadas por osso e por quadro em Java gerado, só o "sair da terra" (~2.600
  quadros-chave) passa do limite de 64 KB por método (JVMS §4.7.3) e não compila. As ações: sair da terra (2,46 s), o enterrar, o bote
  (0,96 s), o giro da cabeça, o recuar da luz, o atordoado, o levantar (1 s antes de voltar) e as poses de espera; a rotação por matriz.
- Sair da terra e o enterrar seguem o Warden (as poses `EMERGING` e `DIGGING`, invulnerável enquanto sai, `Warden.java:126-156`).

**A noite como jogo** (o centro do pedido 1: "o jogador, ele tem que ter medo da noite", `:39`) [crit-ter §0; crit-cob C2, C6]:
1. **A caçada não para** (a lore): só o atordoamento (ela volta), o sol ou o amanhecer, ou o jogador pego (ela se enterra; até o amanhecer,
   só sinais para ele). Perdido o jogador, ela procura pelo som. O alívio vem do esconderijo: **o diretor dosa só a precisão da pista que dá
   a ela** (a região a 12 a 24 blocos do jogador, mais longe quando a intensidade está alta) e o intervalo até o próximo contato, nunca
   corta uma caçada. O medidor de presença não a recolhe: 20 a 40 s à vista a < 12 blocos sem atordoamento viram o bote pelo flanco.
2. **A percepção:** a visão pela luz no jogador; a escuta pelas vibrações do jogo (um ouvinte `VibrationSystem`, o molde do Warden; agachado,
   os passos não vibram, `VibrationSystem.java:387-393`), com os raios pelo evento e o material do contêiner (o da S0). O dilema: com luz,
   seguro de perto e visto de longe; no escuro, escondido se quieto [crit-ter A3].
3. **O abrigo custa:** a marca do posto (um anexo de chunk com as posições que o JOGADOR pôs: um mixin no `BlockItem.place`,
   `BlockItem.java:55`, e a remoção no `PlayerBlockBreakEvents.AFTER`; o `setUnsaved(true)` depois de mexer) diz o que ela pode roer, pela
   dureza, um bloco por vez, com a rachadura (`ServerLevel.destroyBlockProgress`, `:900`) e o estalo a 16 blocos; o que o mundo gerou é
   intocável. A fogueira queima lenha (um mixin no mod das criaturas; o `LIT` vira falso quando acaba) [crit-ter A1, A2].
4. **Encarar não basta:** a luz na mão afasta só no facho (±35°, ≤ 8 blocos); fora dele, ela circula para as costas. O bote vem depois de um
   aviso de 0,6 a 1,0 s e, se bate no escudo, chama o `Player.disableShield(true)` (5 s sem escudo, `Player.java:1264`) [crit-ter A4].
5. **A noite aparece:** os títulos "Noite N" e "Noite N sobrevivida — recorde: M"; as conquistas numa aba "Devils Den" (A primeira noite, Ela
   voltou, A luz, O fogo, No escuro, Noite 7, Noite 30); a mensagem de morte por um tipo de dano nosso em JSON (texto PROPOSTA: "Ela não morre:
   o fogo e a luz a afastam"); a sequência só conta a noite jogada (≥ 90% presente, em sobrevivência, sem o Pacífico, sem comando de tempo)
   [crit-ter A5, B6].
6. **A 1ª noite mostra:** a revelação no crepúsculo (12.600 a 13.200, a única exceção ao "nada antes de 13.000") e a caçada de ensino de 15 a
   25 s entre 180 e 360 s, com o golpe de 2 a 3; o kit da 1ª vez (4 tochas e 2 pães) [crit-ter A6].
7. **A morte tem renascer:** as camas da decoração marcam o renascer forçado no bloco livre ao lado (`Player.java:1346-1370`, o caminho do
   `/spawnpoint`), sem dormir; o que cai de noite ganha o `setExtendedLifetime` (10 min, `ItemEntity.java:409`) [crit-ter A7].
8. **A 10ª noite não repete a 8ª:** a noite pesada (1 em 5 a 9, desde a N4, nunca seguidas, com o vento morrendo no pôr do sol: 2 caçando, o
   roer 30% mais rápido); a atração por ficar (+1 nível por noite seguida a ≤ 64 blocos do mesmo ponto, teto +2); o golpe dela gasta a
   armadura × 3; a seleção pelo contexto (contra o jogador no alto, a que escala; no buraco, a que cava) [crit-ter M1].
9. **As portas e o vidro, numa tabela só por noite:** na N1, a porta de madeira só apanha; da N2, ela a abre em 6 a 10 s, com o rangido, e a
   deixa aberta; o vidro posto quebra em 1 a 2 s; o resto posto, pela dureza; o gerado, nunca [crit-ter M5].
10. **O vulto sai da vista andando** (atrás do beiral, para o escuro, se enterrando no chão mole), nunca some no campo de visão; é encenado onde
    se lê: contra o céu, na borda da luz, no fogo, no clarão dos raios secos, no crepúsculo [crit-ter M6, A9].
    ⚑ **O integrador, 21/11/2026 (a revisão independente, a trava de coerência):** o "no fogo" colide com a 1.2, onde a luz de bloco ≥ 8
    impede o nascer e a fogueira acesa afasta num raio de 4 a 6. A lore diz que ela é "muito sensível a calor e à luz". Até o dono
    responder (a Q50 do `perguntas-ao-dono.md`), vale a 1.2: a encenação não sai da terra na luz ≥ 8, nem no raio de uma fogueira acesa,
    nem a até 4 blocos do fogo do chão. A silhueta contra o fogo, de longe, só entra com o sim dele.
    ⚑ **O dono, 22/11/2026: a Q50 (b), "a cena no fogo volta"** (feita na J4, 26/11/2026, junto das tochas que apagam): a luz e o fogo
    não impedem mais a encenação; perto do fogo, +1 na nota (a medida de 28/11/2026); nunca dentro do fogo; ela recua do calor antes de ir (o doc 21, 6.4).
11. **Os temperamentos** (genes): a que espreita, a corredora, a paciente, a barulhenta e a silenciosa (5 a 10%, nunca na N1 e N2); cada
    um entre 5 e 35% [crit-ter A9].
12. **A pegada nos interiores:** o diretor filtra as candidatas cuja pegada passa de 1,5 × a largura do corredor do lugar; as gigantes, só ao ar
    livre; presa por mais de ~2 s sem avançar, ela se enterra e sai a 16-24 blocos, fora da vista [crit-ter M8, A8].
13. **O grupo:** +1 caçando a cada 2 jogadores do grupo, teto 3 [crit-ter B5].
14. **O ritmo legível:** o levantar de 1 s antes de voltar; o golpe "sem efeito" durante a imunidade (o baque surdo, sem o tranco vermelho); o
    chamado longe ~60 s antes das 13.000 (a hora de voltar ao abrigo) [crit-ter B2, B4].

**O diretor da noite: nosso, não o nascer dos biomas.**
- FATO: o nascer do jogo só pergunta "está escuro?" (`Monster.java:89-104`): nasceria de dia no metrô; o `isNight()` é verdadeiro na
  trovoada [lev-entidades §1.3, §2.1].
- Roda no `ServerTickEvents.END_WORLD_TICK` (o molde da `ChuvaAcida` e dos `Eventos`), por jogador, com o estado salvo com o mundo (o molde
  do `EstadoDoClima`). Copia as chaves do jogo: o `doMobSpawning`, nunca a 24 blocos do ponto de nascer do mundo, só no mundo Devils Den;
  ganha a regra `criaturasDaNoite`, que os roteiros antigos desligam.
- **Lê e põe só em chunk que tica** (`ServerLevel.isPositionEntityTicking`, `:1535`), com a busca espalhada por vários tiques; ler bloco de
  chunk não carregado o carrega no fio principal [crit-tec M5].
- **A janela é uma faixa:** qualquer relógio fora de 12.600 (a revelação) ou 13.000 (as caçadas) a 23.459, por qualquer caminho (o
  `/time set day`, outro mod), recolhe na hora; o 23.000-23.459 é só a saída teatral (todas cavam). Nada fica no disco.
- O aviso antes do golpe: ≥ 5 s de pista (o som longe; o vento caindo em ~80% das caçadas, às vezes sem caçada) antes de ela chegar a < 16;
  nunca nasce à vista nem a < 16; sai do chão em 3 a 7 s, sem tomar dano.
- **Descartado:** o `BiomeModifications.addSpawn` (só ajusta por peso; nasce de dia no escuro).

**O atordoamento no lugar da morte, e a volta mudada.**
- FATO: qualquer caminho que leve a vida a 0 mata (`LivingEntity.java:415-416`). O piso vai no `setHealth` (`:1048-1050`), o pedido de
  atordoado no `actuallyHurt` (`:1601-1620`), o `isImmobile` (`:1924-1926`) desliga o `serverAiStep`; o `/kill` e o vazio removem.
- Os degraus [pesq-terror §6]: o dano acumulado (4 a 8 s), o dano grande (15 a 30 s e se enterra), o fogo e o calor (foge e some 45 a 120 s;
  −25% a cada repetição na mesma noite; mínimo 20 s), o sol (se enterra e sai do mundo). A mesma causa não atordoa de novo por 8 a 15 s. A
  luz na mão não atordoa: afasta (o facho).
- **Cada atordoamento deixa a marca** (um `COMPOUND_TAG` sincronizado: o queimado vira crosta seca; o dano grande, um membro vira toco e depois
  broto; a cada volta, um broto cresce) [lev-criatura :422, :430; crit-cob C5].
- **Descartado como caminho principal:** o `ALLOW_DEATH` (fica como cinto).

**As fraquezas.**
- O fogo: o dano `IS_FIRE` × 3 a 5 e o atordoado longo; a crosta.
- O calor: a fogueira acesa e alimentada afasta num raio de 4 a 6 blocos enquanto queima; a lava, o magma e o fogo do chão ferem no
  contato e ela não pisa (o custo no caminho), sem raio.
- **O caminho enxerga o calor e a luz:** um avaliador próprio (estende o `WalkNodeEvaluator`, entregue por um `createPathFinder` numa
  navegação nossa, que estende a da aranha quando o gene escala); os nós a ≤ 4-6 blocos da fogueira acesa ganham custo muito alto, os de luz
  de bloco ≥ 8 custo moderado (ela prefere o escuro, mas passa); as fontes numa lista refeita a cada ~10 tiques, a luz lida do `Level`
  [crit-tec M3]. FATO: o jogo só marca o perigo de fogo no bloco vizinho (`WalkNodeEvaluator.java:477-495`).
- O sol: a nossa checagem, sem o sorteio do `Mob.isSunBurnTick` nem a exceção da chuva.
- A luz: impede o nascer (luz de bloco ≥ 8); a deixa lenta; a luz na mão, no facho (lido no servidor: `Block.byItem` →
  `getLightEmission`). FATO: a tocha na mão não acende o mundo no jogo puro; o LambDynamicLights é só visual [pesq-pacote §3].

**O dormir desligado.** O `EntitySleepEvents.ALLOW_SLEEPING` devolve um problema com a nossa mensagem; de dia e com a criatura perto,
aparecem antes as do jogo ("só à noite", "monstros por perto", `ServerPlayer.java:878-895`), e o ponto é marcado nos três casos (`:877`):
fica assim [crit-tec B5]. A cama do jogo não se fabrica sem lã: as camas da decoração são as que marcam (7, acima). O phantom segue cortado.

**Os números PROPOSTOS e o jeito de MEDIR** (o medido vale, [[medido-no-jogo-vale]]):

| o número | a faixa de partida | sem o jogo (JUnit) | no jogo |
|---|---|---|---|
| a janela | a revelação de 12.600 a 13.200; as caçadas de 13.000 a 22.500; todas cavam de 23.000 a 23.459; fora da faixa, recolhe | a `JanelaDaNoite` com saltos de relógio | o CSV; o `/time set day` no meio da caçada |
| a 1ª pista | 30 a 90 s depois do anoitecer (N1-N2: 60 a 150 s) | 1.000 noites do diretor | o CSV |
| os sinais | 4 a 8 por noite; ≤ 1 alarme falso a cada 2 a 3 min | idem | o CSV |
| os vultos | 1 a 3 por noite, a 24 a 64 blocos, 2 a 8 s, saindo da vista andando | idem | o CSV; a captura |
| as caçadas | N1 a de ensino (100%); N2 ~70%; N3+ 1; N4+ a noite pesada (1 em 5 a 9); N5+ +1 espreitando; N8+ 2 | idem | o CSV de uma noite por roteiro |
| a busca sem achar | até achar de novo, ser atordoada ou amanhecer; a pista do diretor a 12 a 24 blocos, mais longe na intensidade alta | idem | o jogador sintético; o CSV |
| a visão | escuro 8 (agachado 4); penumbra 16 a 24; claro ou luz na mão 48 a 64; sempre ≤ 3 | — | o GameTest |
| a escuta | andar ~12, correr ~24, agachado 0, pousar 12, bloco 16, contêiner de metal 16, de madeira 6 a 8, comer 6, luta 24 | — | o GameTest |
| a velocidade | caçada 5,0 a 5,8 blocos/s; o bote 7 a 7,5 por 1 a 1,5 s depois de 0,6 a 1,0 s de aviso; −30 a −50% na luz; a escalada 2 a 3 | a conta (blocos/s ≈ 43,2 × s²) | o GameTest; a captura |
| o golpe | 3 a 6, 1 a cada 1 a 1,5 s; a armadura gasta × 3 | — | o GameTest |
| o roer | da N2; dureza < 1: 4 a 8 s; 1 a 2,5: 15 a 30 s; 2,5 a 10: 45 a 90 s; ≥ 10: nunca | — | o GameTest; o CSV ("brecha aberta em X s") |
| a fogueira | 3 a 6 min acesa; +2 a 4 por tora, carvão ou tábua; teto 12 a 15; o raio 4 a 6 só acesa | — | o GameTest |
| as portas | N1 só apanha; N2+ abre em 6 a 10 s; o vidro posto 1 a 2 s | — | o GameTest por número de noite |
| o atordoado | os degraus; a imunidade de 8 a 15 s; o levantar de 1 s | a máquina de estados | o GameTest; a captura |
| a graça | ela pegou o jogador: se enterra, só sinais até o amanhecer; a noite seguinte um nível abaixo | 1.000 noites | o CSV |
| a morte por caçada (a meta) | parado 40 a 70% (da N3); fugindo sem luz 10 a 25%; com a luz e o fogo bem usados < 5%; o abrigo sem defesa rompido em ≥ 50% das noites da N5 | — | o jogador sintético (≥ 100 caçadas por política) |
| o tempo presa | p95 < 1 s por minuto de perseguição nos 10 interiores mais densos | — | a medida da calibração |
| o custo do servidor | o tique com 5 criaturas numa metrópole de noite | — | a máquina sozinha |
| o FPS | 5, 10 e 20 criaturas na vitrine, sem e com o Sodium e o Iris | — | o `medir_fps` |
| a variedade | nenhum traço em 100% (cada um entre 5 e 80%; o timbre da família de 60 a 80%); ≥ 10^6 classes grossas; nenhuma assinatura repetida para o mesmo jogador; cada temperamento entre 5 e 35% | 10.000 genomas | a prancha nas condições reais |

### 2.2 O loot

**O fim dos baús.**
- FATO: só a `Construcao` põe contêiner do jogo (`Blocks.CHEST` e `Blocks.BARREL`, `Construcao.java:433-436`), e o `Mobiliar` troca cada
  um pelo móvel guardado no mesmo passo (`Mobiliar.java:248-280`). O baú ainda sobra na exceção do loop (`:145-147`), no `setBlock` que
  falha, nos chunks de antes de 16/10/2026 e num jogo sem a decoração. O baú bônus põe um baú (`MinecraftServer.java:446-456`) [lev-loot §1,
  §5, §6].
- **O caminho:** (1) o baú da `Construcao` fica como o marcador que a decoração lê (o contrato de hoje); (2) a **rede de segurança** no fim do
  `Mobiliar` de cada chunk: os blocos com ficha (`ChunkAccess.getBlockEntitiesPos()`, `:153-157`, que inclui a ficha pendente "DUMMY" da
  geração, `WorldGenRegion.java:294-310`), e todo baú, barril ou baú com armadilha que sobrar vira o gaveteiro (o tambor, se era barril), com
  a gravação inteira, mesmo depois de uma exceção; (3) as receitas do baú, do barril e do baú com armadilha e os avanços do livro fora, por
  JSON com o `fabric:load_conditions` falso, na Terra; (4) o baú bônus vira `minecraft:no_op`, na Terra; (5) **o censo do mundo**: 0 numa
  amostra que, pela regra de antes, tinha baús.
- **Descartado:** tirar o baú na fonte (muda o contrato entre dois mods e a digital da decoração; é o plano B se o censo achar o que a rede
  não troca).

**As tabelas: os 14 ids ficam** [crit-tec M7].
- FATO: a `Construcao` grava `devilsden_ruinas:chests/<categoria>` (`Construcao.java:345-351`), o `Mobiliar` copia o id para o guardado, e a
  tabela que falta vira o vazio sem erro (`LootDataResolver.java:25-26`). **As 14 tabelas de hoje** (bombeiros, casa, delegacia, entulho,
  escola, escritório, farmácia, galpão, igreja, mercado, obra, posto, presídio, shopping) **ficam com o mesmo id**, reescritas com os itens
  da Alpha: a L0 entrega o loot jogável sozinha.
- **As novas, com ids novos:** o papel do móvel (COMIDA, ROUPA, ARMA, GERAL, REMÉDIO) × o nível do lugar (T0 casa; T1 comércio e serviço; T2
  saúde e resgate; T3 delegacia, presídio e a polícia; T4 a base e os militares), gravadas só pela L1; **uma por papel, sem nível, para o
  vasculhar** (o bloco sem ficha não sabe o nível no clique) [crit-tec M10]; as dos veículos por categoria e compartimento; a da carga.
- Um teste confere que todo id que a `Construcao`, o `Mobiliar`, os `Interiores*`, o `Estacionar` e os vasculháveis podem gravar tem arquivo.
- **Os itens da Alpha:** a comida do jogo; as espadas (madeira, pedra, ferro); as armaduras (couro, malha, ferro); o escudo; **o balde de
  água e as sementes, raros, nas de comida** (Q10); a carne podre e a batata venenosa, raras; sempre gastos (o `set_damage` de 0,15 a 0,65,
  `SetItemDamageFunction.java:39-49`); o encantado só com a lista (Afiação, Proteção, Inquebrável I e II e **o Aspecto Flamejante I em 1 a
  3% das espadas de ferro de T3, T4 e do cofre fechado** [crit-ter M9]; FATO: o `enchant_randomly` sem lista dá a Maldição do Vínculo,
  `EnchantRandomlyFunction.java:47-67`); nenhuma tabela com mais pilhas que o menor contêiner que a usa (`LootTable.java:141-145`); sem
  diamante nem ouro, por escolha do agente (Q35); o formato da 1.20.1 (`functions`, `conditions`, a pasta `loot_tables`).
- As faixas de partida: a comida em pontos (fome + saturação) por móvel, de ~1,5 a ~22; a arma e a armadura de 6% a 40%; os veículos vazios
  de 55 a 85% [pesq-loot §4.7, §5.5].

**Os móveis que guardam.**
- FATO: 19 móveis têm inventário, todos com 27 lugares e o som do barril; os do `Interiores` nascem vazios; o guardado com loot fica fechado
  e o ABERTO é o vazio (`Mobilia.java:470`) [lev-loot §2].
- **Quais:** todos os que "teoricamente conseguem guardar" (`:74-75`): os 19 e a lista do [lev-loot §2.2 e §2.3] na decoração (a L1), os
  miúdos do Carros (a L2) e as Ruínas (a L3).
- **Como abrem (Q36):** o **guardado** (a tela) com o tamanho pelo móvel: o `GuardaDaMobilia` diz o tamanho; o `getContainerSize` e o `load`
  o leem; o menu pelo tamanho: 5 (`HopperMenu`), 9 (`DispenserMenu`), 18 (`new ChestMenu(MenuType.GENERIC_9x2, id, inv, this, 2)`,
  `ChestMenu.java:50`), 27 (`ChestMenu.threeRows`); o `isOwnContainer` pela vaga (`menu.slots.get(0).container == this`, `Slot.java:13`)
  [crit-tec M8]. FATO: o de hoje só reconhece o `ChestMenu` (`GuardadoBlockEntity.java:46-47`): no de 5 e no de 9, a reconferência tocaria o
  som de fechar com a tela aberta. O **vasculhar** (o clique solta de 1 a 3 itens uma vez): a forma aberta, se o desenho a tem; senão, a marca
  num anexo do chunk (`AttachmentRegistry.createPersistent`, experimental na 0.92.12) **com o `chunk.setUnsaved(true)`** depois, ou a marca
  some quando o chunk descarrega e o móvel solta de novo [crit-tec M10]. O vasculhar é **um ajudante só, nas Ruínas** (o mod de baixo que a
  decoração e o Carros usam), escrito pela L0.
- **Quantos:** o loot nos que nascem FECHADOS, com a chance por móvel de 20 a 35% (Q37), menos no prédio destruído; 15% saqueados; o aberto, o
  tombado, o arrombado e o quebrado vazios. O sorteio usa um sal próprio pela posição, sem andar o sorteio do cômodo: nenhuma digital muda.
- **As camas da decoração** (a cama de solteiro, a de casal, o beliche, a hospitalar, o colchão no chão, a maca) marcam o renascer pelo
  clique (o uso do móvel, a família D-u, na L1).
- **Descartados:** o Lootr (só converte os contêineres do jogo); a busca cronometrada; todo móvel como bloco com ficha.

**As Ruínas guardam** [crit-cob C3]. FATO: nas Ruínas nenhum bloco é contêiner, e os que guardariam são ~23 [lev-loot §2.4]: o contêiner (a
porta fechada), a caixa militar (fechada), os cunhetes vazios, o equipamento de soldado, os galões, as gavetas e a porta do cofre, o caixa
eletrônico (aberto ou arrancado), o porta-objetos, a gaiola de botijões, as três lixeiras da calçada (a com tampa "CHEIA, a sacola dentro"),
as duas caçambas, o tambor de óleo, o IBC, a bombona, o latão de leite, a banca de jornal, a banca da feira (os caixotes, a COMIDA
[pesq-loot :432]), a máquina de bilhetes e o guichê. A L3 dá a cada um "guarda (vasculha, a tabela do papel)" ou "não guarda, porque" (o
vazio por desenho: o nome diz "vazio", o líquido, o saqueado desenhado), e o vasculhar comum nos que guardam.

**Os veículos** [crit-cob C11; crit-tec M9].
- FATO: 142 tipos em 12 categorias (`TipoDeCarro.java:937-955`), todos um bloco do meio com a ficha e os pedaços invisíveis; nenhum `use`;
  quebrar não solta nada; a ficha vai inteira ao cliente (`CarroBlockEntity.java:206-207`) e não guarda a semente; a ficha nasce só no
  `Estacionar` (`:414`, `:424`, `:787`, `:789`); o pedaço acha o meio até 11 blocos (`ParteDoCarro.java:74-84`) [lev-loot §3].
- **Quem entra: todo tipo que tem um dentro** (o desenho abre porta, tampa ou compartimento: os bits de `TipoDeCarro.java:978-980`):

| categoria | por trás | pelo lado | entra? |
|---|---|---|---|
| CARRO (hatch, sedã, picape, van, picape dupla) | o porta-malas, a caçamba | o porta-luvas e o banco | sim |
| SERVICO (viatura, ambulância, bombeiro) | o porta-malas; o armário da ambulância | a cabine | sim |
| ONIBUS | — | o salão (as bolsas) | sim |
| CAMINHAO (baú, tanque, aberto, basculante) | o baú; a caçamba | a cabine | sim (o tanque só a cabine: o de trás é líquido) |
| MOTO | o bauleto (25%) ou o baú de entrega (0,7%) | o banco | **sim** |
| BICICLETA | — | — | não: sem um dentro |
| TREM | o vagão fechado (a porta que corre) | a cabine da locomotiva | sim; o tanque, a gôndola e a plataforma não (líquido ou aberto); o vagão do metrô, o salão, se o desenho tiver |
| CARGA (contêiner de 20 e de 40) | a porta | — | sim |
| MAQUINA (32 tipos) | por tipo, pelos bits | a cabine, se houver | a tabela da L2, um por um (a empilhadeira e as de pátio sem um dentro) |
| MILITAR | a rampa, a lona, a porta do shelter | a cabine (o jipe, o helicóptero) | sim; o caça e o reboque não |
| AVIAO (por seção) | o porão nos tonéis | o bagageiro de mão; a cozinha de bordo na cauda; a cabine no nariz | sim |
| PECA | — | — | não, salvo o contêiner de porão (vasculha) |

- **O caminho:** o `use` no bloco do meio e nos pedaços; o lado do clique, trazido ao eixo do veículo, escolhe o compartimento; **o
  compartimento é um contêiner nosso**, cujo `stillValid` mede até o ponto clicado (guardado ao abrir) ou até o pedaço mais perto, com 8
  blocos, e os sons de abrir e fechar tocam no ponto clicado [crit-tec M9]. FATO: a tela do jogo só vale até 8 blocos do bloco da ficha
  (`Container.java:78-91`): na traseira do ônibus e da carreta, abriria e fecharia no tique seguinte. O inventário numa etiqueta que o
  `getUpdateTag` NÃO manda; a tabela e a semente gravadas onde a ficha nasce, com um sal próprio; ao abrir o porta-malas, a ficha passa à
  porta aberta 2 (o "já vasculhado", sem animação); quebrar derrama o que tem; o avião por seção; os miúdos (a mala, as bolsas, a caixa de
  isopor, o carrinho de bordo, o estojo, o malote) vasculham.

**A raridade e o equilíbrio com a criatura.**
- FATO: andar não gasta fome; correr gasta 0,1 de exaustão por metro e curar 6 por ponto de vida (`FoodData.java:46-59`). A conta: um dia
  típico de 20 min com luta gasta ~50 pontos [pesq-loot §4.2]. A meta: um dia de busca (~20 móveis) numa área nova acha ~1,5 × o gasto.
- O gasto real se mede na calibração com o dano real e a morte cancelada (a cura roda; 2.1, a V5) e nas noites do dono.
- O fogo contra a criatura vem do mundo: a tocha (o graveto e o carvão vegetal do tronco morto), a fogueira e o forno saem do mundo; a
  pederneira e a lanterna, do ferro derretido; a espada de fogo, rara, do loot.

### 2.3 O som

**O eco: o Sound Physics Remastered, pelo manifesto, com o preset nosso.**
- FATO da web [pesq-som §3]: Fabric 1.20.1 até o 1.5.1 (alpha; arquivo 7032237) e o 1.4.10 (beta; 6352921), CurseForge 535489, GPL-3.0. A
  reverberação EAX, o abafado atrás dos blocos e a absorção do ar em todo som com posição, por 32 raios com 4 rebatidas; a refletividade pelo
  SoundType, pela tag ou pelo id; pula os `ambient.*`. FATO do jogo: o 1.20.1 não usa o EFX (`Channel.java:113-118`) [lev-som §6].
- **O preset:** o `reverb_gain` 1,0 ("padrão"; o "sutil" 0,7 e o "catedral" 1,4 para o dono ouvir); as linhas por tag dos materiais nossos
  (`#devilsden_nucleo:som/*`); a rajada em 0 no `sound_rates` até a S2 tocá-la na abertura; os fundos com o prefixo `ambient.`.
- **Descartados:** o eco nosso por mixin no áudio; as variantes já mixadas; o Dynamic Surroundings. O Sound Physics Perfected (MIT) é o
  plano B se a medida reprovar.

**O vento que não se repete: um motor nosso, no cliente da Atmosfera.**
- FATO: o vento é um arquivo de 12 s no laço do bioma, repetido ~300 vezes por hora, no volume cheio também dentro de casa
  (`BiomeAmbientSoundsHandler.java:116-146`); o laço manual sorteia outro arquivo a cada volta (`SoundEngine.java:262-263`); o streaming tem
  no máximo 8 canais (`Library.java:88-92`); o `Ceu` mede o "ao ar livre" (`Ceu.java:93`, `:136-150`) [lev-som §1.4; pesq-som §2].
- **O desenho:** a cama em segmentos sorteados com cruzamento (sem repetir os últimos 4); a de dentro, abafada, pela exposição; o assobio em
  laços de durações primas (31, 37, 43 s); as rajadas por Poisson, com posição; a altura, o bioma, a tempestade e a noite; o pico de 4
  canais. **O relógio do motor para com o jogo pausado** (`Minecraft.isPaused()`), e nenhum `play` com ele pausado [crit-tec B6]. **O vento
  cai 6 a 12 dB em ~80% das caçadas** (a silenciosa vem sem o aviso) **e às vezes sem caçada** (≤ 1 a cada 3 min); morre de todo no pôr do
  sol da noite pesada; o chamado longe ~60 s antes das 13.000 [crit-ter M7, M1, B4]. Tudo é ruído do `lab/gera_sons.py`.
- **A música do jogo à noite sai** (de dia fica): uma `Music` vazia à noite (`SoundEvents.EMPTY`) (Q28).
- **Descartado:** o AmbientSounds (traz pássaros e insetos, contra "nenhum mob, nem animal"; 53 MB; o CreativeCore).

**O som de cada material.**
- FATO: a decoração só tem WOOD (85) e METAL (197), e o som sai da ferramenta (`BlocosDaDecoracao.java:38-40`; o registro dá UM som por bloco,
  `:40`); 154 dos 282 móveis soam errado pela estimativa; o METAL do jogo é a pedra no tom 1,5 (`SoundType.java:29-31`); o construtor é
  público (`:652`) e o `getSoundType(BlockState)` muda por estado (`Block.java:461-462`) [lev-som §2; pesq-som §7].
- **O caminho:** o `Material` no núcleo → o SoundType; primeiro os do jogo (NETHERITE_BLOCK, COPPER, CHAIN, LANTERN, WOOL, DECORATED_POT,
  GLASS, BAMBOO_WOOD, NETHER_WOOD, DEEPSLATE, TUFF); os nossos (o plástico, o papel, a borracha, o saco) com os eventos do jogo em outro tom,
  sem arquivo novo; **o `getSoundType(BlockState)` no `BlocoMovel`** lendo o `MateriaisDaMobilia` pelo estado (o gancho da R-A2)
  [crit-proc 2.9]; as camadas finas na tag `combination_step_sound_blocks`; o abrir e o fechar por material (`IRON_DOOR_OPEN`,
  `WOODEN_TRAPDOOR_OPEN`, `BUNDLE_INSERT`, `CHISELED_BOOKSHELF_INSERT`). **Não feito na Alpha:** a gravação orgânica dos materiais novos (o
  rangido, a geladeira, o zíper), por CC0 ou ElevenLabs, para a Alpha 1.2 (a frente futura do som) [crit-cob C20].

**Os sons da criatura** (a V6): as 3 camadas pela distância; a voz por genoma; **o timbre de alarme da família como chance de 60 a 80%**, as
outras com o alarme só delas [crit-cob C8]; **os passos dela somam o passo do material do chão à camada molhada** [crit-ter M7]; a
paleta de 40 a 80 pedaços (os 4 tomadas cortados e as que o dono gerar com o prompt da V6) [crit-ter A9].

**As fontes legais.** A síntese nossa para o ruído; os sons do ElevenLabs do dono: no jogo de teste já, no zip publicado com o sim dele e
o crédito "elevenlabs.io" (Q15); **a reserva são gravações CC0 que o dono baixa** (o freesound filtrado), e a última, os sons do jogo por
referência, longe da assinatura do Warden e do sculk (a criatura não pode ler como "um mod do Warden") [crit-cob C9; crit-ter M7]; o Sonniss
com risco; os sons do jogo só por referência, nunca o arquivo. Um arquivo de créditos viaja com o mod. A música "GHOSTEMANE - BONESAW" do zip
do trailer nunca entra.

**O áudio direcional** vem desligado no jogo (`Options.java:414-417`): ligado no `options.txt` padrão (YOSBR), com "use fones" na tela da 1ª
abertura (a G3) [crit-ter M7].

**A prova do som** precisa de gravação: a E1 prova nas primeiras horas o escritor "wave" do OpenAL Soft que o LWJGL traz (o
`ALSOFT_DRIVERS=wave` e um `alsoft.ini` com `[wave] file=`, pelo `ALSOFT_CONF`; PROPOSTA a conferir) [crit-tec B7]. FATO: o ffmpeg desta
máquina só lista a câmera e dois microfones (`dshow`), sem a "Mixagem estéreo": a captura do Windows gravaria a sala [crit-proc 2.11]. Se o
WAV falhar, a reserva é o dono ligar a "Mixagem estéreo" ou instalar um cabo virtual (ações do dono, pedidas cedo); até lá, a prova é o
ouvido dele (o kit de escuta).

### 2.4 Os gráficos

**O Sodium e o Iris.** FATO [pesq-shaders §2.1; lev-cliente §4.1]: o Sodium `mc1.20.1-0.5.13` (CurseForge 394468/6260639; PolyForm Shield) e
o Iris `1.7.6+1.20.1` (455508/6258195; LGPL-3.0), os últimos do 1.20.1. Pelo manifesto, nunca o jar no zip. **Fora:** o Indium (nenhum mod
nosso usa a Fabric Rendering API, `ModelosDosTrilhos.java:61-66`); o Sodium Extra e o Distant Horizons (Q45).

**O conserto da guarda.** FATO: a `GuardaDoQuadro` marca o BE no primeiro pedido do quadro (`GuardaDoQuadro.java:48`) e só limpa no `START`
(`:39-42`); o Iris desenha a sombra antes do `setupRender` principal. **O conserto:** limpar também no `AFTER_SETUP`, que roda no fim de cada
`setupRender`, o da sombra e o principal (FATO conferido pela crítica: `WorldRendererMixin.java:69-73`; o `ShadowRenderer` do Iris chama o
`setupRender` [crit-tec §2]); a alternativa pelo `IrisApi.isRenderingShadowPass()` mora no `devilsden_graficos`, nunca nas Ruínas
[crit-tec M12]. A prova é a rodada com a sombra dos BEs ligada.

**O shader de partida: o Photon no commit `b7a37418`.** FATO: MIT até o `b7a37418` (08/01/2025); a licença própria a partir do `2f54e66b`. Em
`b7a37418`: os perfis low/medium/high/ultra, a sombra dos BEs só no ultra, o upscaling temporal, o conserto para o Iris 1.7 [pesq-shaders §3,
§4.1]. Plano B: o MakeUp Ultra Fast (LGPL-3.0) nos degraus de baixo; plano C: o Super Duper Vanilla. **Descartados:** o Complementary (o
derivado pede "código novo significativo escrito por humano"); o BSL, o Solas, o Bliss, o Sildur's e o Nostalgia (todos os direitos
reservados); o Photon atual.

**O "Devils Den Shaders".**
1. A Atmosfera debaixo do shader: quando o `fogEnd` for bem menor que o alcance, a neblina linear do jogo por cima, pelos uniforms `fogStart`,
   `fogEnd` e `fogColor` (FATO: o Iris os passa do `RenderSystem`); a manhã a 40 blocos, a poeira a 18, a areia a 9 e as cinzas a 2,5 são
   jogabilidade. O céu fechado pelo `skyColor`.
2. **A noite pelo alvo medido, igual nos degraus** [crit-ter M4]: sem shader, o escuro é o brilho do jogador (`Options.java:637-646`,
   `LightTexture.java:157-159`); o alvo é a luminância da rua à meia-noite no Mínimo, no brilho padrão (0,5); o shader casa com ele (a G1), e
   o cliente da Atmosfera só muda se a medida mostrar que o jogo puro não chega (família A-r, com o integrador). A luz da mão
   (`heldBlockLightValue`) no shader. Escuro demais vira injogável.
3. A cor: cinza e poeira, dessaturada e quente; a névoa de cinza no horizonte; a chuva ácida com a textura que já existe (a G2, anel 3).
4. Os nossos blocos e a criatura: o `block.properties` gerado dos registros, o `entity.properties`, o `item.properties` (a G2).
5. **A sombra dos BEs só no ULTRA** (como o Photon original), com o FPS na 680M anotado e o aviso "pede placa forte"; do ALTO para baixo,
   sem [crit-cob C12]. Sem os programas do Nether.
6. Os perfis em português (`profile.BAIXO` a `ULTRA`, `pt_br.lang`); o `LICENSE` MIT e um `CREDITOS.txt` com o commit de origem.

**Os degraus e o menu "Qualidade gráfica"** (o `devilsden_graficos`, só cliente; os valores de partida, a medida na 680M acerta):

| | Mínimo | Baixo | Médio | Alto | Ultra |
|---|---|---|---|---|---|
| o shader | desligado (só o Sodium) | BAIXO (sem sombra, upscaling) | MEDIO | ALTO | ULTRA (com a sombra dos veículos) |
| a distância de desenho (chunks) | 6 | 8 | 10 | 12 | 16 |
| a simulação e a distância das criaturas | **fixas em todos** (a criatura pelo `shouldRenderAtSqrDistance` fixo, 2.1) | | | | |
| a noite | **o mesmo alvo de luminância em todos** | | | | |
| os gráficos / as partículas / as nuvens | FAST / mínimas / não | FANCY / reduzidas / rápidas | FANCY / todas / rápidas | FANCY / todas / detalhadas | idem |
| as sombras das entidades / a suavização | não / 0 | não / 1 | sim / 2 | sim / 2 | sim / 3 |
| o Sodium: a chuva / as folhas / a vinheta | FAST / FAST / não | FANCY / FAST / sim | FANCY / FANCY / sim | idem | idem |
| os veículos / os aviões / os fios (blocos; o `Desenho` do núcleo) | 64 / 128 / 64 | 96 / 160 / 96 | 128 / 256 / 128 | 128 / 256 / 128 | 160 / 256 / 256 |

- O botão "Qualidade gráfica..." pelo `ScreenEvents.AFTER_INIT` e o `Screens.getButtons` (sem mixin); a tela com os 5 degraus, o atual
  marcado ("Personalizado" se mexeu à mão), o FPS do momento, "Mais opções de vídeo" (`SodiumOptionsGUI.createScreen`) e "Ajustes finos do
  shader" (`IrisApi.openMainIrisScreenObj`).
- A 1ª abertura, como um jogo da Steam: "Escolha a qualidade gráfica", com a sugestão pela placa (`GlUtil.getRenderer()`) e o "use fones"; até
  a escolha, sem shader.
- O aplicar: as opções do jogo com o `allChanged()` à mão (FATO: o `graphicsMode().set` não o chama, `Options.java:182-195`); o brilho sempre
  entre 0 e 1 (o `OptionInstance.set` recusa o resto, `:142-146`); o Sodium por uma ponte que captura o `IllegalStateException` do
  `writeToDisk` quando a configuração é só leitura; o Iris pela API (`setShadersEnabledAndApply` grava e recarrega sempre) e pelo `.txt` do
  perfil; tudo só com o mod carregado (`FabricLoader.isModLoaded`) [crit-tec B7].
- **As pontes compilam contra o Iris e o Sodium** (`modCompileOnly` de `maven.modrinth:iris:1.7.6+1.20.1` e
  `maven.modrinth:sodium:mc1.20.1-0.5.13-fabric`), baixados uma vez com o sim do dono (Q1) e servidos do cache no `--offline`; só o
  `modLocalRuntime` do `runClient` fica atrás da chave [crit-tec M12]. **Antes do sim**, a G3 faz o resto (a tela, os degraus do jogo, o
  `Desenho`, a 1ª abertura) sem as pontes.
- **A entrega do shader (5.4):** o `DevilsDenShaders.zip` dentro do jar, **copiado no `preLaunch`** (antes do jogo e do Iris, o caminho do
  YOSBR) e **regravado quando o hash, ou um `versao.txt` dentro do zip, difere** do que está em `shaderpacks/`; o `DevilsDenShaders.zip.txt`
  (as opções do jogador) nunca é tocado [crit-tec M11]. FATO: o Iris segura o zip aberto num `FileSystem` (o `zipFileSystem` do `Iris.java`)
  até recarregar, e no Windows o arquivo aberto não se regrava; com o "copia se faltar", a versão nova nunca chegaria.

**Os conflitos com a nossa atmosfera** (FATO pelo código; o efeito na tela a provar) [pesq-shaders §2.3]: os nossos 3 mixins de cliente são
`@Inject` e não colidem com os `@Redirect` do Sodium; o corte por neblina do Sodium lê a nossa neblina; a ordem entre o nosso RETURN e o TAIL
do Iris no `setupColor` não é definida; o tremor passa à model-view com o shader; a tecla K do Iris liga e desliga o shader; cada troca de
perfil recompila.

**O FPS.** FATO: nunca medido; cada veículo custa de 2 a 4 desenhos por quadro, até 128 blocos (o avião, 256), sem nível de detalhe
(`CarroRenderer.java:56-57`, `:205-230`). **O FPS de base** (o jogo sem nada, nas 3 cenas fixas: o ermo ao meio-dia, uma avenida com
veículos, a noite com a tempestade; a mediana, o p95 e o 1% mais lento) **é o ensaio do `medir_fps` da E1**; a G0 mede de novo com o Sodium
e o Iris; a G1 e a G3 por perfil e por degrau. Os mods de desempenho só pela medida, um por vez.

### 2.5 A Alpha publicada

- **O pacote:**
  - os nossos mods num projeto de mod só na CurseForge, "Devils Den": um jar com os 8 módulos dentro pelo `include` do Loom (o compilador
    decide), ARR, a versão 0.2.0+1.20.1. **A 1ª entrega vai cedo, com os módulos de hoje** (a P0, com o sim da Q3): a moderação do mod é
    o poste mais longo até o "publicado", e o arquivo novo do mod entra depois pela mesma fila curta [crit-proc 2.7]. FATO: o pack é recusado
    com mod de fora em `overrides/mods` (o artigo 9000197908) [pesq-pacote §1.2];
  - o pack 1.1.0-alpha, "Devils Den Alpha 1.1", do tipo Release (só o Release aparece no app para todos, o artigo 9000197241);
  - o manifesto sai do export do app (Share Profile → Export), nunca à mão;
  - os overrides só com `config/yosbr/...`: o `options.txt` com `version:3465` (`SharedConstants.java:18`) e o `directionalAudio:true`, o
    `iris.properties` e as configs do Sound Physics; o YOSBR copia só o que falta.
- **As dependências** (FATO, conferidas em 19/11/2026 [pesq-pacote §3]; conferir de novo na montagem):

| projeto | CurseForge (projeto / arquivo) | licença | lado |
|---|---|---|---|
| Fabric API 0.92.12+1.20.1 | 306612 / **8784061** | Apache-2.0 (a conferir na ficha) | os dois |
| Sodium 0.5.13 | 394468 / 6260639 | PolyForm Shield 1.0.0 | cliente |
| Iris 1.7.6 | 455508 / 6258195 | LGPL-3.0 | cliente |
| Sound Physics Remastered 1.5.1 (ou 1.4.10) | 535489 / 7032237 (ou 6352921) | GPL-3.0 | cliente |
| YOSBR 0.1.2 | 374274 / 4581910 | LGPL-3.0 | cliente |
| Devils Den (os nossos 8 módulos) | a criar (Q3) | ARR | os dois |
| o "Devils Den Shaders" (o fork do Photon `b7a37418`) | dentro do `devilsden_graficos` | MIT (o `LICENSE` original dentro) | cliente |

- **A fumaça cedo** (a P0, ~20-21/11): o pack de hoje com o Fabric API 8784061 importado numa instância NOVA do app (o dono clica o
  "Import"), para provar a importação, o YOSBR e o `options.txt` antes do fim [crit-proc 2.12].
- **A instalação limpa** (a P1) **com o jar exato que vai à CurseForge** (o jar único), não a lista `MODS`: o dono importa (Q4: ~1 a 1,5 h dele,
  ou o controle do computador com a permissão dele); a memória em 4, 6 e 8 GB; o log; um mundo novo; o `/tp` a uma metrópole; o
  `/clima evento`; o F3 e o F3+L; uma noite; o loot; os 5 degraus; o eco; o export do perfil como o gabarito. **Depois da aprovação do mod e
  antes do envio do pack, uma 2ª importação curta do pack exportado**: o artefato publicado passa pela instalação [crit-proc 2.12].
- **O servidor dedicado, dito como é:** um `runServer` de fumaça com os nossos módulos e a Fabric API: sobe sem erro, os GameTests rodam no
  servidor, o `summon` pelo console funciona; a caçada e o loot com um jogador conectado só se o dono entrar [crit-proc 2.12].
- **A versão e o changelog:** em inglês e em português; "comece um mundo novo" (o loot e a criatura valem nos chunks novos).
- **O envio:** só com o sim do dono, na hora ([[pedido-alpha-jogavel]]). Duas filas por versão. A página com o inglês primeiro, sem as frases
  que ficaram falsas, com "sobreviva o máximo de noites", os créditos (o Photon, o Sound Physics, os sons, o "elevenlabs.io" se os sons
  entrarem) e o aviso do Linux com o JACK. FATO: a moderação revisa ~2.000 projetos por semana, sem prazo documentado [pesq-pacote §5].

---

## 3. As frentes

O pedido de cada frente, pronto para colar num subagente que não viu esta conversa, está em **`pedidos/<id>.md`**: o escopo, os fatos de
que ela precisa com o caminho:linha (o resumo que dispensa ler os relatórios inteiros [crit-proc 2.5]), os passos, os arquivos e as
famílias, os contratos, as provas, o pronto quando, o alvo e o teto, e as regras do pedido comum que valem para ela. Abaixo, o pedido comum
(o canônico) e o bloco curto de cada frente. O integrador troca `<HASH>` pelo hash do main do dia e diz as travas de família livres.

### 3.0 O pedido comum da Alpha (o canônico; cada `pedidos/<id>.md` traz as regras que valem para a frente)

1. **Quem você é e o que ler.** Você é o subagente de UM pacote de uma frente do projeto Devils Den: um modpack de Minecraft 1.20.1, Fabric,
   com os nomes Mojmap. Escreva sempre em português. Leia o `CLAUDE.md` da raiz, o pedido do dono inteiro (`docs/design/03-alpha-jogavel.md`)
   e o seu pedido (`pedidos/<id>.md`). **O contexto enxuto:** os fatos de que você precisa estão no seu pedido, com o caminho:linha; deste
   plano, leia só as seções que o pedido cita; abra um relatório (`levantamento-*.md`, `pesquisa-*.md`) só pela seção citada e só se precisar.
   O contexto do pacote fica abaixo de ~250 mil tokens [crit-proc 2.5]. Nunca leia nem liste a pasta `_Produtor de Conteúdo LinkedIn/`. Nunca
   imprima `*.env`. A lore (`docs/lore/`) é intocável. O `lab/video/` é da sessão "Conteúdo e Divulgação": só se lê.
2. **Um subagente do começo ao fim do pacote** (a D2). Você cria, verifica e julga o próprio trabalho. O build inteiro e as rodadas em lote são
   serviços da fábrica (o trem e a estação, 4.3); as frentes do caminho crítico fazem as próprias rodadas pelo `rodada_em.sh` do worktree,
   com prioridade na pista. O integrador devolve as ressalvas a VOCÊ (SendMessage): o conserto é seu. A frente de 2 pacotes tem a costura no
   pedido: o 2º pacote é outro subagente, de contexto limpo, que lê a passagem do 1º.
3. **O ramo.** O worktree sai do main em `<HASH>`, fora do OneDrive (`C:\Users\pedro\.devilsden-build\wt-alpha-<id>`), sem `docs/design/fotos`
   e sem `docs/video` (o sparse checkout). Só os arquivos das famílias do pedido; antes de começar, a trava de cada família
   (`vagas/familia-<nome>`, com a frente e o PID). Nenhum commit no main; o WIP commitado a cada passo; a pasta de build própria
   (`DEVILSDEN_BUILD`). Para trazer o main (os ganchos, o tronco de outra frente), o merge do main no seu ramo.
4. **A API: nunca a memória do modelo.** O nome exato vem do MCP `mcmodding` (`search_mappings`, `get_class_details`, com `minecraft_version`
   1.20.1; a busca devolve a 26.x primeiro: confira a versão). A verdade é o código do jogo: `python lab/fonte_mc.py Classe --linhas A-B` ou
   `--busca texto`. Tutorial com `Identifier` ou `Item.Settings` é Yarn; o `EntityRenderState` e o `loot_table` no singular não existem no
   1.20.1. O compilador decide.
5. **O build.** Na vaga leve, só os testes das classes que você mudou (`gradlew.bat :<mod>:test --tests <Classe>`; o `build` com `--tests` na
   mesma linha falha); as suítes inteiras do Carros, das Ruínas, da decoração e do dev, e o build inteiro, só pelo trem. **Nenhuma vaga leve
   durante o build inteiro do trem** [crit-proc 2.4]. O teste de tempo que cair com a máquina carregada roda de novo sozinho. Nenhum teste
   novo afirma tempo. Nenhuma dependência nova fora da reserva: o build é `--offline`. **Os GameTests rodam no trem, depois do build**
   [crit-proc 2.16].
6. **O custo.** O alvo e o teto em M eq estão no pedido (1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, cada mensagem uma vez pelo
   `message.id`). Esperas de até ~50 min em passos de 4 min; acima disso, em segundo plano, com o aviso do fim [crit-proc 2.17]. Informe o
   custo da sua transcrição a cada build e a cada rodada. No teto, pare num ponto seguro (o WIP commitado e a passagem escrita) e avise: o que
   faltar vira a parte 2. Na reserva da cota (4.5), o integrador pode pedir a parada segura antes do teto.
7. **As digitais.** Nenhuma geração do mundo muda, salvo se o pedido disser; a prova é o build inteiro verde sem mudar nenhuma constante de
   digital. Se mudar o que se põe no mundo, entra atrás da `RegraDa<id>` (os moldes `RegraDa4D.java` e `RegraDa4R.java`; a regra no
   `ValorDePartidaDasRegrasTest`). Os sais e os canais novos saem do grep do código inteiro e do `SaisTest`; o tipo novo vai no fim do enum;
   toda semente em `long`.
8. **As regras do dono, em toda linha:** nada gerado aceso (o fogo que o jogador acende é jogo); nada flutuando; **nenhuma água gerada (o
   balde do loot funciona)**; nenhum mob do jogo (só as nossas criaturas); letras, números, símbolos e cores livres; **o objeto que lembra uma
   marca pode, o nome dela não aparece** [crit-cob C17]; nada com cara de padrão (nenhum detalhe em todos: cada traço é uma chance, e se
   mede); a peça aberta mostra o de dentro, e o aberto é o vazio; ~200 anos em todo material; só a criatura se mexe (abrir é a tela do
   inventário, sem animação); nenhuma turbina girando; a lore intocada; reaproveitar 100%; nenhuma restrição que o dono não deu (a escolha de
   design entra como PROPOSTA); sem dormir; o loot da Alpha é comida, espadas, armaduras e o escudo do jogo (o balde de água e as sementes
   raros, até a Q10); nenhum baú do jogo no mapa.
9. **A lista e o medidor.** A 1ª tarefa é a lista da frente em `docs/design/estudos/alpha-jogavel/lista-<id>.md` (cada linha: o id, o nome, o
   onde, a chance, as variações, o mínimo e o teto que o teste confere); o integrador a confere antes do código pesado. Um zero na medida é
   defeito, nos dois sentidos. O lugar raro se conta no censo do mundo inteiro. O número medido no jogo vale e se anota.
10. **As provas no jogo.** O roteiro num mundo novo de nome único (`teste_alpha_<id>`, a semente 20261003; o `rodada_em.sh` o apaga antes), que
    só vale com "[roteiro] criando o mundo" no log; **o mundo de várias noites tem nome sem `teste_`** (`medida_alpha_<id>_<n>`; o integrador
    o apaga antes de um lote novo) [crit-proc 2.3]. Os pontos que o JOGO achou (o `/dd`); nenhum "Invalid rotation" nem "Failed to load
    model". De perto, a 3 blocos; a forma com a visão noturna; **o terror, SEM ela, no brilho padrão**. O que se mexe, pela captura (o
    `gravar`); o que se ouve, pela gravação; o que se configura, pelo `medir_fps`. **Cada chamada do `rodada_em.sh` abaixo de 90 min; o
    roteiro de medida usa o passo `limite`.** No Git, só as pranchas comprimidas (e os espectrogramas); o cru fica fora do OneDrive.
11. **A máquina sozinha** para o tempo, o FPS, o som gravado e as noites medidas: **a trava `maquina-sozinha`** (o B0), que fecha as vagas
    leves e confere pelo `tasklist` o `blender.exe` e outro `java.exe`; sem build, sem outro cliente, sem o render da sessão de vídeo.
12. **O cliente e o servidor.** O código do cliente fica no `src/client`. O que roda no servidor passa no servidor dedicado na integração final.
13. **Os mods de fora** só pela reserva: o sim do dono para baixar (Q1), a versão exata para o Fabric 1.20.1, a licença conferida e a ficha em
    `docs/modpack/` com a linha no catálogo.
14. **O som orgânico** (a criatura, os passos, o rangido) vem de gravação ou de gerador com a licença conferida, nunca do código; o código
    serve ao ruído (o vento, a rajada, o estalo).
15. **Os docs.** Você escreve o doc da sua família (o 21 as criaturas, o 22 o loot, o 23 o som, o 24 os gráficos, o 05 as ferramentas do dev,
    o 07 a Atmosfera, o 09 o Carros, o 14 a decoração, `docs/modpack/`, `docs/curseforge/`) e devolve ao integrador as linhas do
    `00-mapa.md`, das lições e da memória. O `python lab/t_docs.py` passa. Script novo no lab ganha a linha na tabela do doc 01.
16. **Nenhum corte calado.** O que você não fizer vira a linha "não feito", com o porquê e a frente que vai fazer. O que cruzar outra frente
    (os contratos) vai ao integrador ANTES de virar corte.
17. **O fim.** O julgamento (a lista contra o feito, as medidas, as pranchas), o custo final pela transcrição e a passagem curta ao integrador
    (o que mudou, onde, as provas, o "não feito", as linhas dos docs e da memória).

### 3.1 A reserva e a fábrica

**R-A — A reserva da Alpha** (`pedidos/R-A.md`). Pedido: "já começar a fase de implementação" (`:106`).
- **R-A1, o integrador, ~1 h, sem tocar os 5 arquivos da porta da CurseForge** [crit-proc 2.8]: os cascos de `mods/criaturas` e
  `mods/graficos` (do molde `lab/mod-teste/`); o `include` no `settings.gradle`, a dependência e o grupo no `mods/dev/build.gradle`, o
  `depends` do dev; **uma classe de GameTest vazia por frente** (V0, V4, V5, L1, L2, L3) no `fabric-gametest` do `fabric.mod.json` do dev
  (`FabricGameTestModInitializer.java:31`) e a execução `gametest` [crit-proc 2.9, 2.16]; as raízes `/dd criatura`, `/dd loot` (com as classes
  vazias da L1, da L2 e da L3), `/dd som`, `/dd graficos`; a lista do `SaisTest`; no núcleo, o contrato do **`Medo`** (o valor de 0 a 1 no
  cliente, o pacote do servidor e o receptor no cliente do núcleo; quem escreve é o diretor da V5, quem lê é a S2) e o **`Desenho`** (o fator
  1,0) [crit-proc 2.19]; os ids e os canais novos; os mundos `teste_alpha_<id>` e `medida_alpha_<id>_<n>`; o hash nos pedidos; as mensagens
  ao dono (5.1).
- **R-A2, um agente de contexto limpo, ~2-3 h, em paralelo à V0:** na decoração, o `MateriaisDaMobilia` (hoje: o `madeira()` dá MADEIRA,
  senão METAL_AGUDO) e o `GuardaDaMobilia` (NADA, GUARDADO com o número de lugares, VASCULHAR, CAMA; o papel); **a escolha da classe e do
  tipo da ficha passam a ler o `GuardaDaMobilia`** (hoje o `m.duplo()` vem antes do `m.guardado()`, `BlocosDaDecoracao.java:43-44`, e o
  tipo sai do `Mobilia::guardado`, `:56`), e a ficha lê o tamanho; **o `getSoundType(BlockState)` no `BlocoMovel`** lendo o
  `MateriaisDaMobilia` pelo estado [crit-proc 2.9]; nos desenhistas (`CarroRenderer`, `CancelaRenderer`, `FiosRenderer`), a distância × o
  `Desenho.fator()`; o comportamento de hoje como padrão; as digitais exatas pelo 1º trem.
- Os docs 21 a 24 nascem com as linhas no `00-mapa.md` e no `lab/t_docs.py` **depois da resposta da Q8** (a porta da CurseForge).
- Toca: dev, N, D-r, rend, docs. Custo: alvo 22, teto 35 M eq; ~3 a 5 h; nenhum build próprio (a R-A2 vai no 1º trem). Pronto quando: a R-A1
  no main e o hash nos pedidos; a mensagem 1 enviada; a R-A2 no 1º trem verde.

**B0 — A fábrica** (`pedidos/B0.md`). Pedido: "o mais rápido possível" (`:107`).
- **B0.3, as travas** (já): o `rodada_em.sh` espera a `vaga1` e passa os argumentos do Gradle (as chaves `-Pdevilsden.render` e
  `-Pdevilsden.som`); a trava das fotos com o PID (o molde da `vaga1`), não a idade de 90 min; a trava `maquina-sozinha` (fecha as vagas
  leves, confere o `blender.exe` e outro `java.exe`); as vagas leves fechadas durante todo o build do trem; os daemons do Gradle (2 GB cada) na
  medida da memória [crit-proc 2.4, 2.18].
- **B0.5, o quadro e o relógio** (já): o quadro (a frente, o pacote, as famílias, o agente, o ramo, o estado, os M eq, o disco livre); **o
  script da régua** (a soma do M eq de todas as transcrições do projeto, pela hora de cada mensagem, entre dois `get_usage` com 3 h ou mais);
  o relógio num agente pequeno (ou nos acordares das notificações), não no laço principal [crit-proc 2.14, 2.17]; o aviso aos ~90%, a pausa
  segura aos 97%; o 1º 100% de dia; **a reserva** e **a fila de máquina** (4.5).
- **B0.1, o trem** (quando houver 3 pacotes prontos) e **o expresso** (o tronco do caminho crítico entra no próximo build livre); o maquinista
  de contexto limpo; os gerados com a versão do main e o gerador do pacote rodado de novo; as digitais remedidas; **o GameTest depois do
  build**, no relatório [crit-proc 2.6, 2.16].
- **B0.4, as cópias e o disco:** os worktrees sem as fotos e o vídeo; nenhuma rodada nova abaixo de ~15 GB livres; ~2 GB por pacote; os PNG
  da captura apagados depois do ffmpeg; nada sai do disco sem o sim do dono (a D5).
- Toca: só `C:\Users\pedro\.devilsden-build\integrador\` e o quadro. Custo: alvo 35, teto 55 M eq; ~5 a 9 h; 1 build (o ensaio). Pronto
  quando: as travas e o quadro antes do 1º pacote; o ensaio do trem verde antes do 1º merge.

**E1 — A estação e as rodadas da Alpha** (`pedidos/E1.md`). Pedido: as provas que a foto parada não dá (o que se mexe, o que se ouve, o que se
configura).
- **Pacote 1 (as medidas):** o `medir_fps SEGUNDOS NOME` (em ~3 h) e o **FPS de base nas 3 cenas** (o ensaio, com a máquina sozinha); o
  `brilho V` (0 a 1); o `sobrevivencia`; o `limite MIN`; o `andar`, o `correr` e o `olhar`; **o jogador de teste** (um comando do dev que
  foge da entidade hostil mais perto e bate nela) [crit-proc 2.3].
- **Pacote 2 (a captura e o som):** o `gravar SEGUNDOS NOME` e a folha de ~12 quadros; **o WAV do OpenAL Soft provado nas primeiras horas**
  (o escritor "wave"); se falhar, o pedido ao dono da "Mixagem estéreo" ou do cabo virtual [crit-proc 2.11]; o `lab/analisa_som.py` (o RT60,
  o centroide, a autocorrelação do vento, o espectrograma); a estação em lote e o roteiro dos olhos.
- Toca: dev-rot (`Roteiro`, `ExecutorRoteiro`, `RoteiroTest`), dev-jt (o jogador de teste), L-an. Custo: alvo 55, teto 80 M eq; ~10 a 16 h;
  1 a 2 builds; 3 rodadas. Pronto quando: os passos com o ensaio; o FPS de base anotado; o WAV provado (ou o pedido ao dono feito); o
  `RoteiroTest` verde; a receita de cada passo no doc 05.

### 3.2 As criaturas (V0 a V6)

**V0 — O tronco da criatura** (`pedidos/V0.md`). Pedido: `:34-36`, `:40-41`. Entra: a `CriaturaDoVirus` com o `disableSaving()`, o rastreio
de 6 chunks, o desenho a 96 blocos fixos e a caixa de recorte, a resistência ao recuo, o degrau 1,0, o `shouldDespawnInPeaceful` falso com
o enterrar; os dados sincronizados (a SEMENTE em `LONG` escrita antes do `addFreshEntity`, a FASE, as MARCAS, a pose) e o `aplicarGenoma()`;
os contratos (o `Genoma` e o `Genomas.sortear`/`assinatura` provisórios; os nomes únicos dos ossos; a API do diretor; os encaixes das metas
`MetasDaCaca.registrar` e `MetasDoAbrigo.registrar` e da navegação, vazios, para a V4 rodar em 2 pacotes paralelos; os ganchos do som); o
"não morre"; a `JanelaDaNoite` por faixa; o sono com a nossa mensagem; o tipo de dano nosso (o JSON e a mensagem PROPOSTA); o diretor mínimo
(uma por jogador, só em chunk que tica, respeitando o `doMobSpawning`, o Pacífico, os 24 blocos e a regra `criaturasDaNoite`; o
`EstadoDaNoite` que a recria); o desenho provisório; o `/dd criatura` (invocar, vitrine, contar, desligar, ligar); o GameTest com o jogador em
**sobrevivência dentro do mundo** (a cópia do `makeMockServerPlayerInLevel` com o `isCreative()` falso [crit-tec B4]) e os 4 primeiros.
Provas: JUnit (`!TIPO.canSerialize()`, a janela com saltos de relógio, a semente que volta igual); o GameTest; no jogo: nasce à noite e não
de dia, a caçada + o `/tp` a 2.000 blocos + o `/time set noon` + a volta: 0 vivas, e o `ler_save.py` nos `entities/*.mca`: 0 ids
`devilsden_criaturas:*`. Custo: alvo 58, teto 85; ~10 a 15 h. Pronto quando: nasce só à noite e só no mundo Devils Den, nunca no disco, não
morre, ninguém dorme; os 4 GameTests verdes no trem; os contratos no main; o doc 21 (o tronco).

**V1 — O corpo** (`pedidos/V1.md`). Pedido: `:31`, `:52`. **Pacote 1 (o lab, já):** a conversão do `criatura.py` (só lido) para a biblioteca de
peças em `.bbmodel` (os eixos trocados, cada caixa no espaço do osso, os nomes únicos), as formas A, B e C como estados, a prévia em PNG.
**Pacote 2 (o Java, depois da V0 no main):** o `ModeloDaCriatura` (a árvore por indivíduo, o cache do osso com a árvore), o
`DesenhistaDaCriatura` (a escala, o nível de detalhe, as faces de dentro cortadas), a pele (4 a 8 texturas), as chamadas do fenótipo e do
animador deixadas vazias para a V2 e a V3 [crit-proc 2.9], a medida do custo (5, 10 e 20 na vitrine, com a máquina sozinha). Custo: alvo 62,
teto 90; ~12 a 18 h; 2 pacotes. Pronto quando: o corpo do trailer no jogo nas 3 formas, com a pele; o FPS medido; o formato da biblioteca no
doc 21.

**V2 — A variedade** (`pedidos/V2.md`). Pedido: `:44-47`, `:50-55`. **Pacote 1 (a conta, depois da V0):** o genoma da Alpha, o `Fenotipo`, a
assinatura grossa, a memória por jogador (a função pura que a V5 aplica), **os 5 temperamentos**, **as marcas da volta mudada** (o toco, o
broto, a crosta), **o crescer pelas noites** (os pesos do tamanho, da massa e dos braços pelo número da noite), **o vestígio do hospedeiro**
raro (Q31), **o timbre da família como gene de 60 a 80%**; o medidor (10.000 genomas). **Pacote 2 (as partes, depois da V1 no main):** as
famílias de partes no lab; a aplicação do fenótipo; **a prancha nas condições reais** (12 pares a 8 e a 24 blocos, sem a visão noturna, no
brilho 0,5: pela lua, pela tocha, queimando, contra o céu) além da de silhuetas; os olhos reprovam o par que lê igual [crit-ter A9].
Custo: alvo 60, teto 85; ~10 a 15 h; 2 pacotes. Pronto quando: o medidor e as pranchas aprovados; a memória pronta para a V5; o doc 21.

**V3 — As ações** (`pedidos/V3.md`). Pedido: `:32`, `:41`. Entra: o rastejar procedural (o `_apoios` portado, o IK de 2 ossos por apoio); **as
ações assadas no Blender (em segundo plano, combinado com a sessão de vídeo) gravadas como JSON por ação**, lidas no recarregar e montadas pelo
`AnimationDefinition.Builder`, com o corte dos quadros redundantes [crit-tec M2]; o levantar de 1 s, o aviso do bote de 0,6 a 1,0 s, o
atordoado em laço [crit-ter B2]; o `AnimadorDaCriatura`; os planos da aranha e da arrastada. Custo: alvo 50, teto 72; ~9 a 13 h. Pronto
quando: as ações nas capturas aprovadas (o pé que não escorrega medido); o doc 21.

**V4 — A caça e o abrigo** (`pedidos/V4.md`). Pedido: `:32`, `:39-42`; a lore. **2 pacotes em paralelo**, nos encaixes da V0:
**pacote 1 (a caça):** a percepção (a visão pela luz, o ouvinte de vibrações com os raios pelo evento e o material); as metas (caçar,
rondar fora da vista, a espreita, a busca pelo som quando perde o jogador, o bote com o aviso, o flanco fora do facho, o bote pelo flanco no
lugar do medidor de presença); o escudo desarmado pelo bote; os degraus do atordoado com a imunidade e o golpe "sem efeito"; **a volta
mudada** (aplica as marcas da V2); os temperamentos no comportamento. **Pacote 2 (o abrigo):** **a navegação nossa** com o avaliador do calor e
da luz (e a da aranha como gene); **a fogueira que queima lenha** (o mixin); **a marca do posto e o roer** pela dureza (o anexo com o
`setUnsaved`, o mixin no `BlockItem.place`, a rachadura, o estalo); a tabela das portas e do vidro por noite; o calor natural só no contato;
as trapaças (o pilar: a base posta cai; o buraco: o tampão é posto; o túnel de 1 de altura: se enterra e reaparece; as flechas do alto);
**a saída de emergência** (presa > ~2 s: se enterra e sai a 16-24 blocos fora da vista); a nota do fogo na madeira morta das ruínas
[crit-ter A1-A4, M5, M8, B3; crit-tec M3, M4]. Provas: um GameTest por meta, degrau, fraqueza e trapaça (o cômodo 3 × 3 × 3 de pedregulho
posto: a brecha em 15 a 30 s; o bloco gerado nunca; a tocha na brecha a faz trocar de parede; a fogueira apaga sem lenha; o corredor com
fogueira: contorna sem o vai-e-vem; o bote desarma o escudo; o jogador encarando com a tocha é flanqueado em ≤ 15 s; agachado no escuro a 10
blocos não é achado). Custo: alvo 88, teto 125; ~16 a 24 h; 2 pacotes. Pronto quando: cada meta, degrau, fraqueza e trapaça com o GameTest
verde; a perseguição na captura aprovada; o doc 21 (a caça e o abrigo).

**V5 — O diretor e a noite como jogo** (`pedidos/V5.md`). Pedido: `:36-37`, `:39`, `:81-82`. **Pacote 1 (o diretor, depois da V0):** o
orçamento e a escalada; a caçada que não para e a pista dosada; o lugar de nascer (24 a 64 blocos, fora do cone, na luz 0, só em chunk que
tica, a busca em vários tiques); **a N1 encenada**; o vulto que sai andando; **a noite pesada**, a atração por ficar, a seleção pelo contexto, a
pegada nos interiores, o grupo; o Pacífico (o enterrar e a noite que não conta); **a contagem das noites, os títulos, as conquistas, a
mensagem de morte, o kit da 1ª noite, o `setExtendedLifetime` na morte noturna**; o `Medo` pelo pacote ao cliente; a dificuldade; o
registro CSV e o `/dd criatura diretor`, o `/dd criatura noite N`. **Pacote 2 (a calibração, com a V1, a V4 e a conta da V2 no main):** **o
dano virtual** no modo de medida (o `ALLOW_DAMAGE` registra o dano que seria e devolve falso) e, para a fome, o dano real com a morte
cancelada pelo `ALLOW_DEATH` [crit-tec M6]; **o jogador sintético** (5 políticas: parado, corredor, lutador, com tocha, encaixotado) num
GameTest de arenas em paralelo, ≥ 100 caçadas por política; **uma noite por roteiro** num mundo `medida_alpha_v5_<n>` (o passo `limite`, o
jogador de teste da E1) [crit-proc 2.3]; os 10 interiores densos (o tempo presa); uma noite no bioma vulcânico; o custo do tique; os
parâmetros num arquivo de dados ajustados pelo CSV. Custo: alvo 95, teto 135; ~18 a 26 h; 2 pacotes. Pronto quando: as faixas das noites e
as metas das políticas dentro (ou o medido anotado); nada no disco; o custo do tique anotado; o que a noite parada prova e o que só o jogador
de teste e o dono provam, escrito; o doc 21 (o diretor).

**V6 — Os sons da criatura** (`pedidos/V6.md`). Pedido: `:85-86`; a lore. Entra: a conversão (um script do lab, o ffmpeg: as 4 tomadas, o grito e
o golpe em pedaços de 0,5 a 2 s, OGG mono, a loudness igualada; NUNCA a música "BONESAW"); **o prompt pronto para o dono gerar mais tomadas**
no ElevenLabs (o molde da narração) até a paleta de 40 a 80 pedaços; o `sounds.json` (as 3 camadas pela distância, os eventos, as legendas
vagas); a voz por genoma; **o timbre como chance** (a V2); **a silenciosa sem som até < 8 blocos**; **os passos dela com o material do chão**; o
arquivo de créditos com o "elevenlabs.io"; **o portão (Q15):** no jogo de teste já, no zip publicado só com o sim; a reserva CC0 (o dono
baixa), e a última os sons do jogo por referência longe do Warden. Custo: alvo 32, teto 48; ~5 a 9 h. Pronto quando: as camadas e a voz no
jogo, medidas; os créditos completos; o portão no doc 23.

### 3.3 O loot (L0 a L3)

**L0 — O tronco do loot** (`pedidos/L0.md`). Pedido: `:58-60`, `:77-79`. Entra: **as 14 tabelas com os mesmos ids**, reescritas com os itens da
Alpha (o balde e as sementes raros nas de comida; a comida de 200 anos rara) [crit-tec M7]; as novas com ids novos (papel × nível; por papel
para o vasculhar; os veículos por categoria e compartimento; a carga); o Aspecto Flamejante I raro; o `--lista`; as receitas fora; o baú
bônus `no_op`, **provado por JUnit sobre o JSON** (o roteiro cria o mundo sem o baú bônus, `ExecutorRoteiro.java:205`) [crit-proc 2.18];
**o vasculhar comum nas Ruínas** (a família Ru-v: o clique, os 1 a 3 itens uma vez, a forma aberta ou a marca no anexo com o `setUnsaved`, a
tabela pelo papel) [crit-tec M10]; **o teste dos ids** (todo id gravável tem arquivo); o censo `/dd loot censo`. Custo: alvo 45, teto 65; ~7 a
11 h. Pronto quando: as tabelas, as receitas, o baú bônus e o vasculhar no main; o censo rodado uma vez; o doc 22.

**L1 — Os móveis que guardam** (`pedidos/L1.md`). Pedido: `:60-67`, `:74-75`. **2 pacotes em paralelo** (famílias separadas): **pacote 1 (a rede e
os fechados):** a rede de segurança; a troca escolhe a tabela pelo papel e pelo nível; o loot nos fechados dos 4 pontos (o sal próprio); a
base, a indústria e o metrô; o cofre fechado raro. **Pacote 2 (os novos e os usos):** os tamanhos 5/9/18/27 com o menu e o `isOwnContainer`
pela vaga [crit-tec M8]; os que guardam e hoje não guardam (a lista inteira da decoração, cada um GUARDADO ou VASCULHAR); o vasculhar nos
móveis (o ajudante da L0); **as camas que marcam o renascer** [crit-ter A7]; o abrir e o fechar pelo material. Provas: o `LootNosMoveisTest`; o
GameTest de abrir e fechar cada tamanho contando os sons; o censo (0 baús numa amostra que tinha); os blocos com ficha por chunk (o alarme
acima de ~128); a cama marca e o renascer ali; no jogo, um móvel de cada papel. Custo: alvo 70, teto 100; ~12 a 18 h. Pronto quando: o censo dá
0; todo papel × nível com loot na amostra; os candidatos guardam ou vasculham; os docs 14 e 22.

**L2 — Os veículos guardam** (`pedidos/L2.md`). Pedido: `:68-74`. **2 pacotes em série:** **pacote 1 (o clique e o contêiner):** a tabela por
categoria (2.2), o `use` no meio e nos pedaços, o lado do clique, **o contêiner nosso com o `stillValid` até o ponto clicado** [crit-tec M9], o
inventário fora do `getUpdateTag`, a tabela na geração (o sal próprio), a tela, o sinal da porta aberta, quebrar derrama; os carros, as
motos, os caminhões, os ônibus, os de serviço e os militares. **Pacote 2 (o resto):** o avião por seção; **os trens e os contêineres de
veículo**; as máquinas, uma por uma; os miúdos vasculham. Provas: o teste puro do lado do clique (cada categoria, os 4 rumos, o avião); o
pacote do chunk sem os itens; os `Frente*Test` e as digitais do Carros exatas; no jogo: abrir a traseira do ônibus e da carreta e ficar 10 s
com a tela aberta; um de cada categoria. Custo: alvo 70, teto 100; ~12 a 18 h. Pronto quando: todo tipo com um dentro abre pelo lado certo
e guarda; a tabela por categoria com as razões; os docs 09 e 22.

**L3 — As Ruínas guardam** (`pedidos/L3.md`; nova, [crit-cob C3]). Pedido: `:74-75` ("Todos"). Entra: a tabela dos ~23 candidatos das Ruínas
(guarda ou não, e por quê); o vasculhar (o ajudante da L0) nos que guardam: a caixa militar fechada (passa à aberta com a palha), a porta
fechada do contêiner, as lixeiras cheias, as caçambas, as gavetas do cofre, o porta-objetos, a banca de jornal, a banca da feira (a COMIDA),
o guichê; a tabela pelo papel de cada um. Toca: Ru-g (os `Blocos*.java` das Ruínas só no `use` desses blocos; o som deles é da S0, família
Ru-s, em arquivo à parte). Custo: alvo 40, teto 60; ~7 a 11 h. Pronto quando: a tabela dos candidatos no doc 22; cada um que guarda
vasculha no jogo; o censo os conta.

### 3.4 O som (S0 a S2; anel 2)

**S0 — O som de cada material** (`pedidos/S0.md`). Pedido: `:87-89`. **Pacote 1 (a estimativa, no lab, já):** o `lab/materiais_da_decoracao.py`
(o volume das caixas de cada modelo, o material pela textura e pelo nome; as 63 variantes); a lista das dúvidas para o dono. **Pacote 2 (os
registros, depois da R-A2):** o `MateriaisDaMobilia` gerado; o `Material` → SoundType; o estado; as Ruínas (os auxiliares viram materiais); os
miúdos do Carros; as camadas finas na `combination_step_sound_blocks`; o abrir e o fechar no `SonsDosMateriais`; as tags
`devilsden_nucleo:som/*`; a linha "não feito" da gravação orgânica. Custo: alvo 50, teto 75; ~10 a 14 h. Pronto quando: todo bloco soa o
material; a lista das dúvidas com o dono; o doc 23.

**S1 — O eco e a reverberação** (`pedidos/S1.md`). Pedido: `:84-86`. Entra (com o sim da Q1): o mod no jogo de teste pela chave
`-Pdevilsden.som` (o 1.5.1, o 1.4.10 de reserva); o preset em `pack/config/yosbr/config/sound_physics_remastered/`; a medida do custo (a
máquina sozinha; < 10% de perda média; senão 24 raios e 3 rebatidas; o Perfected como plano B); a prova pelo RT60 (o WAV da E1); os presets
"sutil", "padrão" e "catedral" no kit de escuta do dono; a ficha. Custo: alvo 25, teto 40; ~4 a 8 h. Pronto quando: o RT60 dentro maior que
fora; o custo abaixo do teto; a config no pack; o doc 23.

**S2 — O vento que não se repete** (`pedidos/S2.md`). Pedido: `:86-87`. **Pacote 1 (o gerador):** os segmentos da cama (16 a 24, 20 a 40 s,
estéreo), as gêmeas de dentro, o assobio em laços primos, as rajadas; só ruído. **Pacote 2 (o motor, depois do `Medo` da R-A1):** a troca pelo
relógio nosso **que para com a pausa**; a exposição; as rajadas por Poisson; **a queda em ~80% das caçadas e os alarmes falsos**; **a noite
pesada (o vento morre)**; **o chamado do crepúsculo**; a música à noite sai (Q28); o humor das ruínas (anel 3). Custo: alvo 55, teto 80; ~10 a 15
h. Pronto quando: a gravação de 10 min sem repetição medida; o vento abafado dentro; o doc 07 e o 23.

### 3.5 Os gráficos (G0 a G3; o G2 no anel 3)

**G0 — A guarda, o Sodium e o Iris no jogo de teste** (`pedidos/G0.md`). Pedido: `:92-93`. Entra: o conserto da guarda no `AFTER_SETUP` com o
teste puro; com o sim (Q1), o Sodium e o Iris no `runClient` (a chave pelo `rodada_em.sh` do B0); o FPS das 3 cenas de novo (a base é da E1);
as regressões (a luz da face rente da ferrovia, o trilho, os translúcidos, a neblina, a areia, o céu fechado, o tremor, as águas, os carros
com a escala −1); o shader cru do Photon com a sombra dos BEs: a cancela, os fios e o avião visíveis. Custo: alvo 30, teto 48; ~5 a 9 h.
Pronto quando: a guarda provada com a sombra; as regressões conferidas; o doc 24 (a base).

**G1 — O "Devils Den Shaders"** (`pedidos/G1.md`). Pedido: `:96-97`. Entra: o fork do Photon `b7a37418` em `pack/shaderpacks/DevilsDenShaders/`
(nunca depois do `2f54e66b`), o `LICENSE`, o `CREDITOS.txt`; os perfis BAIXO a ULTRA (a sombra dos BEs só no ULTRA); a Atmosfera debaixo do
shader; **a noite pelo alvo de luminância medido no Mínimo**, igual nos degraus [crit-ter M4]; o FPS por perfil. Custo: alvo 55, teto 80;
~10 a 14 h. Pronto quando: os 4 perfis com a Atmosfera e a noite; o FPS medido; o doc 24.

**G2 — O visual do Devils Den no shader** (`pedidos/G2.md`; anel 3). Entra: a cor; o `block.properties` gerado pelo lab; o `entity.properties`
da criatura e o `item.properties` da tocha e da lanterna; as regressões no ULTRA e no BAIXO. Custo: alvo 40, teto 60; ~8 a 12 h.

**G3 — O menu "Qualidade gráfica"** (`pedidos/G3.md`). Pedido: `:92-94`. Entra: o botão e a tela; os 5 degraus (a tabela da 2.4); a simulação e a
distância das criaturas fixas; a 1ª abertura com a sugestão e o "use fones"; **as pontes depois do sim** (o `modCompileOnly`, pelo integrador);
**a entrega no `preLaunch` com o hash**; os padrões pelo YOSBR (o `options.txt` com `version:3465` e o `directionalAudio:true`; o
`iris.properties`); o brilho entre 0 e 1; a exceção do "só leitura" do Sodium. Custo: alvo 52, teto 75; ~9 a 13 h. Pronto quando: os 5
degraus aplicam e têm o FPS medido; a 1ª abertura numa pasta nova; a troca de versão do shader provada; o doc 24.

### 3.6 A publicação (P0, P1)

**P0 — O pacote consertado e o projeto de mod** (`pedidos/P0.md`). Pedido: `:104-105`. Entra: o Fabric API 8784061 no script e no doc; a trava de
que cada jar é do commit atual; a versão 0.2.0 (o `mods/gradle.properties` pelo integrador, um commit [crit-proc 2.19]); a `MODS` com as
criaturas e os gráficos; **a fumaça cedo** (o pack de hoje com o 8784061 numa instância nova: o dono clica); **o projeto de mod com os
módulos de hoje** (o jar único pelo `include`, provado fora do `runClient` do dev, que carrega os source sets), a página em inglês primeiro, o
avatar; o dono envia com o sim (Q3); a página do pack reescrita. Custo: alvo 28, teto 42; ~4 a 7 h. Pronto quando: o projeto de mod pronto
e enviado (com o sim); a fumaça feita; o doc da CurseForge atualizado.

**P1 — A Alpha montada, provada e enviada** (`pedidos/P1.md`). Entra: o build do main final; **o jar exato** que vai à CurseForge; a instalação
limpa com ele (o dono; Q4); o pack no app pelo export; **a 2ª importação** do pack exportado depois da aprovação do mod; **o servidor de
fumaça dito como é**; a versão 1.1.0-alpha Release; os créditos; o envio com o sim do dono, na hora. Custo: alvo 40, teto 60; ~6 a 10 h.
Pronto quando: a instalação e o servidor provados; o pack no app; o sim e o envio; o `docs/curseforge/` e a memória.

### 3.7 A autoauditoria (AA)

**AA** (`pedidos/AA.md`). Pedido: a lógica aprovada ([[decoracao-aprovada-replicar]]); "o jogador, ele tem que ter medo da noite" (`:39`).
**Pacote 1 (a medida e os consertos):** o medidor cheio (todas as listas no mundo e nas medidas, a meta de zero cortes); o censo; as noites
medidas com tudo junto (uma por roteiro, o jogador de teste, o jogador sintético de novo); os consertos aos MESMOS agentes; a 2ª noite do
dono depois dos consertos. **Pacote 2 (a revisão independente e a reverificação):** um workflow só de leitura (um cético por achado) e a
reverificação; o custo em M eq pela transcrição, nunca em tokens da notificação [crit-proc 2.10]. Corre sobre o corte que o dono escolher
(Q5). Custo: alvo 120, teto 160 (a AA da decoração mediu ~130); ~14 a 22 h; 2 a 3 builds. Pronto quando: a lista inteira conferida; a revisão
e a reverificação resolvidas; a noite do dono feita e as ressalvas em pacotes.

---

## 4. A ordem e o paralelo

### 4.1 As famílias de arquivo e os donos

A frente diz no pedido TODAS as famílias que trava; a trava é `vagas/familia-<nome>` (o B0.3). O molde é a tabela da rota nova
(`docs/design/estudos/rota-nova/plano.md:291-306`) e a do [lev-processo §3.1], com as linhas que a crítica pediu [crit-proc 2.9, 2.19;
crit-cob C3].

| família | os arquivos | os donos, na ordem | a regra |
|---|---|---|---|
| **dev** | `DevilsDenDev` e `DevilsDenDevClient` (o registro; o cliente desde 20/11/2026), `mods/dev/build.gradle`, o `fabric.mod.json` do dev (o `fabric-gametest`), a lista do `SaisTest` | a R-A1; depois, só o integrador, um commit por vez | quente |
| **build** | `mods/settings.gradle`, `mods/gradle.properties` (o `mod_version`), `mods/build.gradle`, `mods/graficos/build.gradle` (o `modCompileOnly` depois do sim) | a R-A1; depois, só o integrador, um commit por vez, a pedido da frente (a E1, a P0, a G3) | quente |
| **dev-rot**, **dev-jt** | `Roteiro`, `ExecutorRoteiro`, `RoteiroTest`; o jogador de teste | a E1 | as frentes só USAM os passos |
| **dev-gt-<id>** e **dev-<id>** | a classe de GameTest de cada frente (criada vazia pela R-A1; a V4 tem duas, a `GameTestsV4` do pacote 1 e a `GameTestsV4Abrigo` do pacote 2, desde 20/11/2026); os `Comandos*`, `Vitrine*` e `IrNa*` de cada frente (as classes da L1, da L2 e da L3 separadas do `ComandosLoot` da L0) | a própria frente | cada um no seu |
| **N** (o núcleo) | `som/Material`, `som/SonsDosMateriais`, as tags `som/*`; `Medo` (o valor, o pacote, o receptor); `Desenho` | a R-A1 cria; a S0 enche o som; a V5 escreve o `Medo` pelo pacote, a S2 o lê | os outros só chamam |
| **V-e** | `CriaturaDoVirus`, `goals/caca/*` | V0 → V4 (pacote 1) | |
| **V-n**, **V-f** | `navegacao/*` (o avaliador); `goals/abrigo/*`, o mixin da fogueira, a marca do posto | V4 (pacote 2) | arquivos à parte dos da V-e |
| **V-d**, **V-adv** | `DiretorDaNoite`, `EstadoDaNoite`, os parâmetros, o registro; as conquistas, os títulos, o tipo de dano, o kit | V0 (o esqueleto) → V5 | |
| **V-g** | `Genoma`, `Genomas`, `Fenotipo`, `Assinaturas`, `Temperamentos`, `Marcas` | V0 (o contrato) → V2 (pacote 1) | conta pura |
| **V-c** | `ModeloDaCriatura`, `DesenhistaDaCriatura`, `BibliotecaDePecas`, as texturas; `AplicaFenotipo` (V2), `AnimadorDaCriatura` e as ações em JSON (V3) | V0 → V1; a V2 e a V3 só nos arquivos delas | a V1 deixa as duas chamadas vazias |
| **V-som** | `SonsDaCriatura`, o `sounds.json` do mod, os .ogg, os créditos | V6 | |
| **L-v** | `lab/gera_criatura.py`, `lab/criaturas/corpo.py`, `lab/previa_criaturas.py` (V1); `partes_*.py` (V2); `acoes.py` (V3) | um arquivo, uma frente | o `lab/video/` só se lê |
| **L-t**, **T**, **Ru-v** | `lab/gera_loot.py` e as tabelas; as receitas e o baú bônus da Terra; o vasculhar comum nas Ruínas | L0 (a L1, a L2 e a L3 pedem tabela nova à L0, ou depois dela) | no merge, o gerador roda de novo |
| **D-r** | `Mobilia`, `BlocosDaDecoracao`, `BlocoMovel` (o `getSoundType`) | só a R-A2 (os ganchos) | quente |
| **D-g1**, **D-g2**, **D-gu**, **D-u** | `Mobiliar`, `Guardados`, os 4 pontos dos `Interiores*` (pacote 1); `GuardadoBlockEntity`, `BlocoGuardado`, os blocos do vasculhar (pacote 2); `GuardaDaMobilia`; os usos (a cama) | L1 | os pacotes em famílias separadas |
| **D-ma** | `MateriaisDaMobilia` | S0 | |
| **C-g**, **C-r** | `CarroBlockEntity`, `BlocoCarro`, `ParteDoCarro`, `BlocoMiudo`, as 4 linhas do `Estacionar`, o contêiner nosso; `BlocosCarros` | L2; S0 | o `TipoDeCarro` fica de fora |
| **Ru-s**, **Ru-g** | os auxiliares de som dos `Blocos*.java` das Ruínas; o `use` dos blocos que guardam | S0; L3 | os dois no mesmo arquivo? a L3 põe o `use` em classes à parte, ou espera a S0 (o integrador decide pela lista) |
| **rend**, **rend-g** | o gancho do `Desenho` nos desenhistas; a `GuardaDoQuadro` | R-A2; G0 | |
| **A-s**, **A-r** | `SonsAtmosfera`, o `sounds.json`, os .ogg, a linha do som do `BiomasAtmosfera`, a parte dos sons do `Ceu`, o motor; os mixins do céu e da neblina | S2; ninguém (só com o integrador, se a G1 provar que precisa) | |
| **L-so**, **L-ma**, **L-an**, **L-gp** | `lab/gera_sons.py`; `lab/materiais_da_decoracao.py`; os analisadores; o gerador do `block.properties` | S2; S0; E1; G2 | |
| **G-sh**, **G-me** | `pack/shaderpacks/DevilsDenShaders/`; `mods/graficos` | G1 → G2; G3 | |
| **M**, **M-cfg**, **M-som** | `lab/monta_modpack.py`, `docs/curseforge/`, `docs/modpack/`; `pack/config/yosbr/`; a config do Sound Physics | o commit da porta (Q8) → P0 → P1; G3; S1 | um dono por vez |
| **docs** | o 21 (V), o 22 (L), o 23 (S), o 24 (G), o 05 (E1), o 07 (S2), o 09 (L2), o 14 (L1); o 04, o `00-mapa.md`, o catálogo | as frentes nos docs delas; o integrador nos de todos | as notas entram pelo trem |

- **Os cruzamentos certos:** o loot e o som no registro da decoração e do Carros (resolvidos pela R-A2); o vento e os gráficos na Atmosfera
  (arquivos diferentes); o `GuardadoBlockEntity` (a L1) chama o `SonsDosMateriais` (a S0) pelo núcleo; o `Medo` escrito pelo servidor
  (a V5) e lido no cliente (a S2).
- **Os gerados** (o lang, as tags, os modelos): fica a versão do main e roda-se de novo o gerador da frente que entra; o maquinista faz isso.

### 4.2 O que trava o quê

| a frente | começa quando | trava quem |
|---|---|---|
| R-A1 | agora | a V0, a G3 e a P0 (os cascos); a R-A2 |
| R-A2 | o commit da R-A1 | o Java da S0 e o pacote 2 da L1 (os ganchos no main pelo 1º trem) |
| B0 | agora | o trem e o expresso; a `maquina-sozinha` (antes de qualquer medida) |
| E1 | agora | a medida da V1 e da G0 (o `medir_fps`); a calibração (o movimento, o jogador de teste); o som gravado da S0 a S2 e da V6 (o WAV) |
| V1 (o lab) | agora | o Java da V1 (a biblioteca) |
| L0 | agora | a L1, a L2 e a L3 (os ids, as tabelas e o vasculhar no main) |
| V0 | o commit da R-A1 | a V4, a V5, a V6, a conta da V2 e o Java da V1 |
| V1 (o Java) | a V0 no main | as partes da V2, a V3 e a calibração |
| V4, V5 (o diretor), V6, V2 (a conta) | a V0 no main | a calibração espera a V4, a V1 e a conta da V2 no main |
| L1, L2, L3 | a L0 no main (a L1 também a R-A2) | a AA |
| P0 | a R-A1 e a Q2 e a Q3 | a P1 (o mod aprovado) |
| S0 (o lab) | quando a régua deixar (anel 2) | o Java da S0 |
| S1, G0, G1 | o sim (Q1) e a régua | a G1 espera a G0; a G2 e a entrega da G3 esperam a G1 |
| G3 | a R-A1 (o casco); as pontes depois do sim e da G0 | a P1 |
| AA | as frentes do corte escolhido (Q5) no main | a P1 |
| P1 | a AA e o mod aprovado | o envio (o sim do dono) |

**O caminho crítico, em dois ramos, com a latência do trem** [crit-proc 2.6]:
- **o ramo da caça:** R-A1 (~1 h) → V0 (10-15 h) → o expresso (~2-3 h) → V4 (os 2 pacotes em paralelo, 10-14 h) ‖ o diretor da V5 (10-14 h) →
  o expresso → a calibração da V5 (8-12 h) → AA;
- **o ramo do corpo:** V1-lab (6-8 h, já) e V0 → V1-Java (8-10 h) → o expresso → as partes da V2 ‖ V3 (8-12 h) → AA;
- os dois têm ~38 a 45 h; com a AA (14-22 h, em 2 pacotes) e a P1 (6-10 h), **~65 a 75 h de relógio sem pausas** (~3 dias), mais a pausa da
  cota no caso esperado. **O expresso** (o tronco do caminho no próximo build livre, sem esperar a cadência de ~6 h) tira ~3 a 8 h por
  passagem; sem ele, as 4 passagens somariam de ~12 a ~30 h.

### 4.3 A pista pesada, o trem e a estação

- **FATO** [lev-processo §4.1, §4.2; [[vaga-um-build-por-vez]]]: um build inteiro por vez (a `vaga1`), de 65 a 76 min (mais 60 se o Carros
  cair pelo teste de tempo); dois juntos passaram de 4 h 20 min; ~1 build em 3 morreu na onda 4; o build põe ~15,5 GB de executores e daemon
  em 22,7 GB (`mods/gradle.properties:9`; o Carros pede 6.144 MB) [crit-proc 2.4].
- **As regras, agora nos scripts (o B0.3):** o build não começa com a rodada aberta (já era) e **a rodada não começa com o build aberto** (o
  `rodada_em.sh` espera a `vaga1`); as vagas leves fecham durante todo o build do trem; as medidas pegam a `maquina-sozinha`.
- **O trem** (B0.1): a cada ~6 h, ou com 3 a 6 pacotes prontos, UM build inteiro para todos, e o GameTest depois. **O expresso** para o tronco do
  caminho crítico. Os ~27 a 38 builds das frentes viram ~12 a 16 trens.
- **A estação** (a E1): as frentes do caminho crítico (V0, V1, V4, V5) fazem as próprias rodadas pelo worktree, com prioridade; as outras vão
  na rodada em lote de cada trem, com as pranchas automáticas e os olhos (um agente curto que devolve o veredito em texto).
- **A conta:** ~12 a 16 trens de 75 a 140 min (~18 a 33 h); as rodadas das frentes (~20 a 25 h); ~12 a 14 h com a máquina sozinha; ~2 h da
  instalação: **~55 a 75 h** [crit-proc 2.6]. De 19/11 23:00 a 26/11 17:00 há ~162 h: cabe, se a pista não ficar ociosa.
- **O disco** (37-38 GB livres): os worktrees sem as fotos e o vídeo; nenhuma rodada nova abaixo de ~15 GB; ~2 GB por pacote; os PNG da
  captura apagados depois do ffmpeg; nada sai sem o sim do dono (a D5) [crit-proc 2.18].

### 4.4 A primeira leva (agora)

1. **O integrador**, em ~1 h: a R-A1 e o hash nos pedidos; o B0.3 e o B0.5; a mensagem 1 ao dono (5.1).
2. **Os 4 pacotes** (a D3): **V0** (com a R-A1), **V1-lab**, **L0**, **E1**. Junto, a **R-A2** (a reserva, um agente limpo).
3. **Na 1ª vaga**, pela ordem do caminho crítico (o anel 1 primeiro) [crit-proc 2.6, crit-cob C4]: a P0 (com a Q2 e a Q3); a V4 (os 2
   pacotes) e o diretor da V5 (com a V0 no main); a conta da V2; a V6; o Java da V1; a L1 (os 2 pacotes), a L2, a L3 (com a L0 no main); as
   partes da V2 e a V3 (com o Java da V1); a calibração da V5. **O anel 2** (S0, S1, S2, G0, G1, G3) entra pela régua (4.5); o G2 por último.
4. **A ordem da pista pesada** (0.5): o ensaio do trem com a R-A1 → o FPS de base e o WAV da E1 (a máquina sozinha) → o 1º expresso (a R-A2, a
   V0, a L0) → a rodada do 1º trem (a V0 à noite e de dia, o censo) → o Java da V1 (a vitrine e o custo) → os expressos da V4 e do diretor →
   a calibração.
5. **O que nunca roda junto:** duas frentes na mesma família; o build inteiro e a rodada; uma vaga leve e o build do trem; duas medidas da
   máquina sozinha.

### 4.5 O relógio da cota

- **FATO:** a semanal em 14% às 22:20 de 19/11 (renova em 26/11 às 17:00); o uso extra desligado; o reinício gratuito aos 100%
  ([[semana-dupla-19-a-26-11]]).
- **O ritmo:** com 4 pacotes e o integrador, ~2,5 a 4 pontos por hora (o medido com 1 a 4 frentes: de 1,3 a 3,2 [lev-processo §5.3]). O 1º
  100% mira o dia (das 09:00 às 22:00, a D4): ~20/11 à noite ou ~21/11 de manhã; o integrador sobe a 5 ou 6 pacotes, ou segura, para
  acertar a hora; aos ~90%, o aviso ao dono; aos 97%, a pausa segura; o dono aperta o reinício; o `get_usage` confere a data da renovação.
- **A régua se refaz nas primeiras 6 h** (o script do B0 sobre todas as transcrições); com ela, **a regra do anel 2:** a régua ≥ ~7,5: o anel
  2 entra já; de ~5,5 a ~7,5: entra quando a V0, a V4, o diretor da V5 e a L0 estiverem no main, se a conta mostrar que o anel 1 ainda cabe
  com a reserva; abaixo de ~5,5: o anel 2 espera 26/11 (ou o uso extra) [crit-cob C4; crit-proc 2.2].
- **A reserva:** quando a 2ª cota tiver ~35 pontos, só o caminho crítico do anel 1 começa ou segue (os expressos, a calibração); as outras
  frentes terminam o pacote em curso e param num ponto seguro. A reserva paga a calibração e deixa o anel 1 medido antes da pausa; a AA e a P1
  correm depois, sobre o corte que o dono escolher (Q5) [crit-proc 2.2].
- **A fila de máquina:** antes da pausa dos 97%, os builds e as rodadas de medida com o código pronto vão num script, sem agente, e rodam no
  vão; o resultado se lê na renovação.
- **O vão** (o esperado: ~23 a 26/11): as tarefas do dono (a noite dele, o kit de escuta, as respostas, o "Import" da fumaça) e a fila de
  máquina. Ligar o uso extra é decisão e dinheiro do dono (Q5); o agente nunca o liga.
- **O ritmo da noite:** de madrugada, a pista pesada (os trens, as noites medidas) e nenhum pacote novo, para o 100% não cair com o dono
  dormindo.
- **O calendário é refeito e dito ao dono** com a régua das 6 h, a cada 25% da cota e antes de cada cota acabar ([[estimar-custo-antes]]).

---

## 5. As perguntas ao dono

Em duas mensagens [crit-proc 2.13; crit-cob C13, C16]. A 1ª é curta e sai já, com a R-A1: o custo, o calendário e as decisões que travam o
calendário. A 2ª leva o resto, na ordem do impacto. Cada pergunta tem o padrão, que vale até a resposta; nenhuma trava o começo. "Era"
diz o número no rascunho ou o achado da crítica.

### 5.1 A mensagem 1 (curta, já)

**O custo e o calendário (informação):** a Alpha inteira custa de ~186 a ~430 pontos da semanal, o esperado ~275 (a régua de ~6 M eq por
ponto, a medir de novo nas primeiras 6 h); a conta tem ~186 até 26/11 às 17:00 (14% agora, mais o reinício). No esperado, a obra para
~22-23/11 e volta em 26/11 às 17:00; o conteúdo fecha entre 27 e 29/11, o envio entre 28 e 30/11, e a moderação depois (sem prazo). No
melhor caso, o envio sai em 25-26/11. A obra começa já, sem esperar as respostas (o senhor liberou a cota); a ordem é a sua: 1º as
criaturas, 2º o loot, 3º o som, 4º os gráficos.

| Q | a pergunta | o padrão | era |
|---|---|---|---|
| Q1 | O sim para baixar, uma vez, para o cache: o Sodium 0.5.13, o Iris 1.7.6, o Photon no commit `b7a37418`, o Sound Physics Remastered 1.5.1 (e o 1.4.10), o YOSBR 0.1.2 e, para testar, o Presence Footsteps (o nome, a fonte, o tamanho e a licença de cada um vão na mensagem) | nada se baixa antes do sim; o som e os gráficos começam pelo que não depende disso | Q60 |
| Q2 | O arquivo "Devils Den Alpha 1.0" de 30/10 foi aprovado, recusado ou segue em "Processing"? (Só o senhor vê o painel e o e-mail.) | tratar como não publicado | Q57 |
| Q3 | Os nossos mods viram um projeto de mod só na CurseForge ("Devils Den", com os módulos dentro), enviado JÁ com os módulos de hoje, para a moderação correr junto? | um só; o agente prepara, o senhor envia quando der o sim | Q58 |
| Q4 | A instalação limpa pede ~1 a 1,5 h do senhor (o "Import" e os passos com a lista: o mundo, a noite, o loot, os degraus), em duas vezes (a fumaça cedo e a do fim); ou o senhor autoriza o agente a fazer pelo controle do computador? | o senhor faz, com a lista | Q61 |
| Q5 | A cota não deve dar para tudo antes de 26/11. Qual alavanca: (i) aceitar a pausa de ~23 a 26/11; (ii) ligar o uso extra, com o preço em dólares que o integrador calcula na tabela da sua conta; (iii) publicar antes o que estiver pronto (as criaturas e o loot, ou os 4 pedidos sem o acabamento) e o resto na Alpha 1.2? | (i) | novo [crit-proc 2.1] |
| Q6 | O PC na tomada, sem suspender e com o Windows Update pausado de 20 a 30/11, e o "manter acordado" do app ligado? | o integrador pede; o senhor confirma | novo [crit-proc 2.13] |
| Q7 | Nas janelas das medidas (o FPS, o som, as noites: ~12 a 14 h no total, avisadas antes), a sessão de vídeo não renderiza no Blender nem abre o jogo? | o integrador avisa pelo SendMessage e espera | Q63 |
| Q8 | A porta da CurseForge de 30/10 (o `CLAUDE.md`, o `00-mapa.md`, o `t_docs.py` modificados e o `docs/curseforge/` e o `monta_modpack.py` fora do Git): o integrador a commita como está, ou espera a sessão que a fez? | espera; até lá a R-A não toca esses 5 arquivos | novo [crit-proc 2.8] |
| Q9 | A ordem: as criaturas e o loot primeiro na cota; o som e os gráficos quando a medida mostrar que cabem (ou com o uso extra)? | sim | novo [crit-cob C4] |

### 5.2 O que o senhor já disse, e como fica (sem pergunta)

- "adicionar essa criatura" (`:30-34`): o visual é a criatura do Trailer 3, em blocos (era Q1).
- A altura: vale a medida da pose (2,16 a 2,24 m de pé), com o tamanho de 0,7 a 1,4 pelo genoma ([[medido-no-jogo-vale]]; era Q6).
- "Não tem um jeito definitivo de matá-la" (`:40`): o sol só a expulsa (ela se enterra e sai do mundo) (era Q9).
- "aparece apenas à noite" (`:34`): a trovoada não conta; só o relógio (era Q13). "não aparecem durante o dia" (`:42`): nenhuma criatura
  escondida de dia (era Q14).
- "Todos os blocos [...] que, teoricamente, conseguem guardar" (`:74-75`): todos, da decoração, do Carros e das Ruínas, incluindo os que hoje
  nascem vazios, a base militar, a indústria e o metrô; o vazio por desenho fica escrito com a razão (era Q31, Q34 e Q36).
- "qualquer tipo de veículo pode ter loot" (`:74`): todo tipo que tem um dentro; a bicicleta e as peças não têm (era Q33).
- "Não existem mais esses baús no mapa" (`:59-60`): o baú bônus desligado sempre; as receitas do baú, do barril e do baú com armadilha fora,
  sem receita nova (os guardados que o jogador põe servem de baú) (era Q41 e Q35).
- A "pele meio escura" (`:31`): quase preta e fosca, pegando a luz, como no trailer (era Q2).
- O armário de armas (a resposta 2 de 18/10): o fechado dá espadas e armaduras; o aberto com as armas desenhadas fica vazio até as armas de
  fogo.
- "não se preocupar com a cota" (`:106`): sem o teto de 75% na Alpha.
- O Fabric API certo é o 8784061 (a CurseForge, conferido em 19/11); todo zip desde 30/10 provavelmente instalava o errado (era Q56).
- "compacta tudo isso e guarda na memória" (`:99-102`): feito ([[ambientacao-guardada-para-depois]]).

### 5.3 As perguntas de verdade (a mensagem 2, na ordem do impacto)

**A. As que mexem em regra antiga ou na lore (a trava de coerência)**

| Q | a pergunta | o padrão | era |
|---|---|---|---|
| Q10 | O balde de água e as sementes: o senhor decidiu em 03/10 que o balde do loot funciona e que "a água vira um recurso raro do loot", e "a comida vem do loot e das plantas". Na leitura estrita de "puramente espadas, armadura e comida", eles saem, e o jogo fica sem NENHUMA água (nem fonte, nem plantação irrigada; a batata e a cenoura crescem a seco, mais devagar). Ficam, raros, nas tabelas de comida? | ficam, raros | Q28 [crit-cob C1] |
| Q11 | A lore diz que ela "não vai parar até isso conseguir te infectar". A caçada começada só acaba quando o jogador a atordoa (e ela volta), quando amanhece ou quando ela o pega (aí ela vai embora até o dia); o alívio é o jogador se esconder no escuro e ela procurar em outro lugar. Ou o senhor prefere o ritmo de Left 4 Dead: no auge, ela se afasta sozinha por 1,5 a 3 min (o risco do 1º: a caçada longa cansa; o do 2º: ela "desiste", contra a lore)? | a da lore | novo [crit-cob C2; crit-ter A7] |
| Q12 | O fogo e a luz: (a) atordoam e afastam no contato e no facho da lanterna, sem zona segura eterna; a fogueira afasta enquanto queima e apaga sozinha sem lenha (3 a 6 min ao acender; +2 a 4 por tora, tábua ou carvão; o teto de 12 a 15 min), e aí ela avança, como no Trailer 3; a lava e o magma da natureza só no contato; (b) o cômodo iluminado e o raio da fogueira seguros para sempre; (c) ela apaga as luzes (o contrário do trailer e da "fraqueza ao fogo")? | (a) | Q10, Q12 [crit-cob C6; crit-ter A2] |
| Q13 | A lore guardou os vulcões como "as áreas mais seguras contra o vírus" para "outro momento". Ficam para depois, ou entram já na Alpha? | depois; uma noite medida no vulcânico mostra se viram abrigo por acaso | novo [crit-cob C7] |
| Q14 | Ela volta a MESMA na mesma noite, mas mudada a cada atordoamento (o membro vira toco e depois broto; a crosta do fogo), e as criaturas das noites tardias crescem (maiores, mais braços: "crescer e se expandir")? | sim às duas | Q8 [crit-cob C5] |
| Q15 | Os sons da criatura do ElevenLabs: o senhor disse em 18/10 que o mod é gratuito e não comercial, e o plano gratuito permite o uso não comercial com o crédito "elevenlabs.io". Publicamos com esse crédito? (A conferir: se as recompensas da CurseForge no projeto contam como uso comercial.) E o senhor gera mais tomadas com o prompt que a V6 escreve? | no jogo de teste já; no zip publicado só com o sim; sem ele, gravações CC0 que o senhor baixa | Q42 [crit-cob C9; crit-ter M7] |
| Q16 | Quando ela pega o jogador: o dano até morrer (a armadura conta), e a "infecção" da lore depois? | o dano | Q17 [crit-cob C2] |

**B. A noite como jogo**

| Q | a pergunta | o padrão | era |
|---|---|---|---|
| Q17 | Ela rói devagar o que o JOGADOR construiu (nunca o que o mundo gerou), da 2ª noite, pela dureza do bloco, com a rachadura e o barulho, para nenhum abrigo ser garantido? | sim | Q15 [crit-ter QT1, A1] |
| Q18 | O escuro esconde o jogador quieto e agachado (ela só o acha muito perto), a luz na mão o protege de perto mas o entrega de longe, e ela ouve os barulhos (os passos, abrir armário de aço, comer, pôr bloco)? | sim | novo [crit-ter QT3, A3] |
| Q19 | A tocha na mão afasta só no facho (para onde o jogador olha); fora dele ela vem pelas costas; o bote, com aviso, desarma o escudo por 5 s? | sim | Q12 [crit-ter A4] |
| Q20 | A contagem das noites na tela ("Noite 4", "Noite 4 sobrevivida — recorde: 6"), as conquistas que ensinam as regras e a mensagem de morte nossa? | sim | novo [crit-ter QT4, A5] |
| Q21 | A 1ª noite sempre mostra a criatura (de longe, no pôr do sol, e uma caçada curta de ensino)? E a luz da 1ª noite vem: (a) de um kit de 4 tochas e 2 pães na 1ª vez; (b) do nascer perto de uma ruína ou da floresta; (c) da tocha no loot da cozinha? | sim; (a) | Q11, Q24 [crit-ter QT6, A6] |
| Q22 | Sem lã no jogo, a cama do jogo não se fabrica: as camas da decoração passam a marcar onde o jogador renasce (sem dormir)? E o que cai de noite dura até o dia (10 min)? | sim às duas | Q19, Q20 [crit-ter QT5, A7] |
| Q23 | O senhor joga um mundo novo do zero por 3 noites (~1 h) por volta de 21-22/11, com 3 notas por noite (medo, tédio, frustração, de 1 a 5) e o que fez, por voz; e de novo depois dos consertos? | sim | Q26 [crit-ter QT7, A8; crit-proc 2.15] |
| Q24 | A noite pesada (1 em 5 a 9, desde a 4ª, com o vento morrendo no pôr do sol), e mais criaturas onde o jogador fica muitas noites seguidas? | sim às duas | Q22 [crit-ter QT8, M1] |
| Q25 | O golpe dela gasta a armadura 3 vezes mais (o vírus "consome recursos")? | sim | novo [crit-ter QT12] |
| Q26 | Os temperamentos (a que espreita, a corredora, a paciente, a barulhenta, a silenciosa: a rara que não faz som até chegar perto, nunca nas 2 primeiras noites)? | sim | novo [crit-ter A9] |
| Q27 | O grito de alarme da família em 60 a 80% das criaturas, e as outras com o próprio (a regra "nada com cara de padrão")? | sim, como chance medida | novo [crit-cob C8] |
| Q28 | A música do Minecraft sai à noite (de dia fica)? | sai à noite | Q44 [crit-ter QT10, M7] |
| Q29 | A espada com Aspecto Flamejante, rara, no loot da polícia, dos militares e do cofre (é espada do jogo)? | sim | novo [crit-ter QT11, M9] |

**C. O corpo**

| Q | a pergunta | o padrão | era |
|---|---|---|---|
| Q30 | Os planos de corpo: o do trailer, a aranha (só braços) e a arrastada (sem pernas) na Alpha; a erguida, a emendada e a pilha de corpos fundidos pedem um modelo-base e um andar próprios cada uma (o custo "alto" do levantamento [lev-criatura :407]; a estimativa do revisor: ~+30 a +45 M eq, ~5 a 8 pontos, +1 a 2 dias): depois ou já? Duas cabeças ou nenhuma, raras? | as três primeiras e as cabeças raras já; o resto depois | Q3 [crit-cob C20] |
| Q31 | Restos do hospedeiro fundidos na massa (a forma de uma bota, de um capacete), pretos (o custo "baixo" [lev-criatura :427])? | sim, raros | Q4 [crit-cob C10] |
| Q32 | Andar no teto pede movimento e colisão que o jogo não tem ("o mais caro" [lev-criatura :490]; a estimativa do revisor: ~+25 a +40 M eq, ~4 a 7 pontos, +1 dia): depois ou já? A emboscada parada no teto entra | depois; a emboscada entra | Q7 [crit-cob C20] |

**D. O loot**

| Q | a pergunta | o padrão | era |
|---|---|---|---|
| Q33 | Além do balde e das sementes (Q10): o papel, o barbante, a vela, a tocha, a pederneira e as pepitas saem do loot? (A tocha e a fogueira saem da madeira morta; a pederneira e a lanterna, do ferro derretido.) | saem | Q28 |
| Q34 | O escudo conta como "arma de defesa"? E o arco, a besta e o machado? | o escudo sim; o resto não | Q29 |
| Q35 | Diamante e ouro ficam fora por escolha do agente (o equilíbrio: o ferro já reduz ~45% do golpe), não por regra sua. Mantém? | fora | Q30 [crit-cob C10] |
| Q36 | Quem abre a tela (os armários, os gaveteiros, os guarda-roupas, as geladeiras, os cofres, as estantes grandes) e quem se vasculha com um clique que solta 1 a 3 itens (as malas, as bolsas, as mochilas, as prateleiras, as gôndolas, as gavetas, as mesas com gaveta, as lixeiras, as caixas)? | assim | Q32 [crit-cob C19] |
| Q37 | A chance de loot nos móveis fechados: 20 a 35% (o prédio destruído com menos)? E nos veículos, 15 a 45% pelo tipo, o avião por seção? | sim; a medida acerta | Q33, Q34 |

**E. O som e os gráficos**

| Q | a pergunta | o padrão | era |
|---|---|---|---|
| Q38 | O Sound Physics Remastered (GPL-3.0) entra; a força do eco depois de ouvir o kit: "sutil", "padrão" ou "catedral"? | entra; "padrão" | Q43 |
| Q39 | O material de cada móvel sai da conta do gerador e o senhor vê só a lista das dúvidas? Pisar na papelada, nos cacos e no lixo faz barulho? | sim às duas | Q45 |
| Q40 | O vento cai quando ela chega (em ~80% das vezes, às vezes sem ela, para não virar radar) e fica mais grave à noite? O AmbientSounds fica fora (traz pássaros); o Presence Footsteps (o passo por material) entra se o teste com a criatura passar? | sim; fora; testado | Q46 [crit-cob C18; crit-ter M7] |
| Q41 | O áudio direcional ligado no padrão e "use fones" na tela da 1ª abertura? | sim | novo [crit-ter M7] |
| Q42 | O Mínimo sem shader nenhum é "o mais básico"; na 1ª abertura, a tela de escolha com a sugestão pela placa? | sim às duas | Q47 |
| Q43 | O Ultra com a sombra dos veículos (pede placa forte, o aviso no menu); do Alto para baixo, sem? | sim | novo [crit-cob C12] |
| Q44 | A noite igual em todos os degraus (o mesmo escuro medido), para descer ao Mínimo não ajudar a enxergar? A luz na mão sem shader (o LambDynamicLights) fica fora: no Mínimo, a tocha na mão não ilumina | sim; fora | Q25, Q54 [crit-ter M4] |
| Q45 | O Sodium Extra (deixa o jogador desligar a neblina do terror) e o Distant Horizons (desenha longe, sem a nossa neblina) ficam fora? | fora | novo [crit-cob C18] |

### 5.4 Os padrões que seguem sem pergunta (o senhor só fala se quiser mudar)

- ~~Nenhum susto de tela: o susto vem do mundo (era Q21).~~ ⚑ Trocado em 22/11/2026 pelo pedido do dono, o susto que mata no escuro
  (`docs/design/04-ajustes-da-alpha.md`, a frente J3 de 26/11/2026): era padrão do agente, não regra do dono. No escuro, sem luz nenhuma,
  a criatura que caça chega perto e dá o susto, no mundo (sem imagem 2D), e ele morre; desde a 1ª noite (o doc 21, a seção 9). A mão de 7
  dedos do trailer: depois (era Q23).
- Quantas ao mesmo tempo: 1 caçando; +1 espreitando da 5ª noite; 2 da 8ª; +1 por 2 jogadores juntos, até 3 (era Q16).
- No Pacífico nada nasce; trocar para o Pacífico no meio da caçada a faz se enterrar, e a noite não conta (era Q18).
- A noite seguinte a uma morte vem um nível abaixo (era Q20).
- A seleção pelo contexto (contra o jogador no alto, a que escala; no buraco, a que cava) entra; nenhuma "memória" da criatura (a lore: sem
  memória) (era Q22).
- Os pulsos de Escuridão só no auge da caçada, respeitando a opção de acessibilidade do jogo (era Q53).
- O F3+B e as coordenadas continuam visíveis; só o rastreio de 6 chunks limita o radar (era QT13).
- Ela se espreme nos vãos de 1 bloco de largura; no túnel de 1 de altura, se enterra e reaparece (era Q5).
- A busca abre na hora, sem tempo (era Q37); sem a fartura configurável (era Q38); o loot é dividido no multijogador (era Q39); a comida de
  200 anos (a carne podre, a batata venenosa), rara (era Q40).
- Se o senhor lembrar onde viu os baús de madeira com itens (um mundo antigo, as fotos do M3d), diga; o censo prova 0 num mundo novo (era Q27).
- O shader vai dentro do nosso mod e se atualiza sozinho (era Q48); a simulação e a distância das criaturas fixas em todos os degraus (era
  Q49); o Photon como base (era Q50); o visual cinza e poeira (era Q51); os mods de desempenho, um por vez, medidos (era Q52).
- O Fear The Reaper fica como nome de um lançamento futuro (era Q55); a versão é a 1.1.0-alpha, "Devils Den Alpha 1.1", Release, com a
  página em inglês primeiro (era Q59); o servidor dedicado é provado por fumaça (sobe, os GameTests rodam, o summon pelo console) (era Q62).
- 4 pacotes no começo, subindo a 6 pela medida (a D3); nada sai do disco sem o sim do senhor (a D5) (era Q64).

---

## 6. Os riscos e a contenção

| o risco | a contenção |
|---|---|
| **A cota acaba antes de 26/11** (o esperado) | a ordem do dono (o anel 1 primeiro); a régua das 6 h; a reserva de ~35 pontos para o caminho crítico; a fila de máquina no vão; as alavancas ao dono (Q5); o calendário refeito a cada 25% |
| **A régua de 4,3 a 8,3 M eq por ponto** | o script que soma todas as transcrições (o B0) mede nas primeiras 6 h; o calendário refeito e dito |
| **A noite fácil demais** (o abrigo garantido, o calor eterno, encarar que encerra, o Pacífico, o F3) | a noite como jogo (2.1): o roer do posto, a fogueira com lenha, o facho e o flanco, o escudo desarmado, o Pacífico que enterra, o rastreio de 6 chunks; um GameTest por trapaça; o jogador sintético; as noites do dono |
| **A noite difícil demais** (a caçada que não para cansa; a espiral da morte; a 1ª noite sem luz) | o esconderijo como alívio (o escuro esconde quem fica quieto); a pista do diretor mais longe na intensidade alta; ela vai embora depois de pegar o jogador; as camas que marcam o renascer; o kit da 1ª noite; as metas de morte por política; a noite do dono cedo (21-22/11) e de novo depois dos consertos |
| **A criatura no disco** (volta de dia) | o `disableSaving()`; o estado do diretor recria a da noite; a prova pelo `ler_save.py` nos `entities/*.mca` |
| **O vulto que não aparece** (o desenho pelo degrau) | o `shouldRenderAtSqrDistance` fixo e a caixa de recorte pelo genoma; a vitrine a 40, 64 e 96 blocos no Mínimo e no Ultra |
| **O vai-e-vem no calor e na luz** | o avaliador próprio do caminho; o GameTest do corredor com fogueira; o tempo de cada busca (o teto de 768 nós) |
| **A marca do posto** (a API de anexos experimental; o pistão, o bloco que cai, a explosão, o chunk que não grava) | o `setUnsaved(true)`; o teste de sair e voltar ao chunk; os casos de borda listados na lista da V4 (o que não se marca não se rói: o erro é a favor do jogador); a 0.92.12 congelada no pack |
| **As ações que não compilam** (64 KB por método) | as ações como dado (JSON); o corte dos quadros redundantes |
| **O loot vazio em silêncio** (o id da tabela trocado) | os 14 ids ficam; os novos são ids novos; o teste de que todo id gravável tem arquivo |
| **A tela do móvel e do veículo que fecha sozinha** | o menu pelo tamanho e o `isOwnContainer` pela vaga; o contêiner do veículo com o `stillValid` até o ponto clicado; os GameTests de abrir e fechar |
| **O vasculhar infinito** (a marca que não grava) | o `setUnsaved(true)` depois do `setAttached`; a prova de sair e voltar ao chunk |
| **O FPS na 680M** (os veículos sem nível de detalhe, a sombra, as criaturas) | o FPS de base da E1 antes de tudo; o nível de detalhe da criatura; o `Desenho` por degrau; a sombra dos BEs só no Ultra; o plano B do shader; os mods de desempenho só pela medida |
| **As cancelas, os fios e os aviões invisíveis com a sombra** | o conserto da guarda no `AFTER_SETUP`, provado com a sombra ligada; a alternativa pela API do Iris no `devilsden_graficos` |
| **O shader que não se atualiza** | a cópia no `preLaunch` com o hash ou o `versao.txt`; a troca de versão provada |
| **As pontes do `devilsden_graficos` sem o Iris e o Sodium** | o `modCompileOnly` depois do sim (Q1), do cache no `--offline`; antes do sim, a G3 sem as pontes |
| **A moderação da CurseForge** (duas filas, sem prazo; o Fabric API errado; o 1.0 invisível) | o projeto de mod enviado cedo (a P0, com a Q3); o 8784061; o Release; o inglês primeiro; a Q2 decide o caminho (o ticket, se o 1.0 foi recusado) |
| **O artefato publicado que nunca foi testado** | a instalação limpa com o jar exato; a 2ª importação do pack exportado antes do envio |
| **A licença dos sons do ElevenLabs** | o portão (Q15): fora do zip publicado sem o sim; o crédito "elevenlabs.io"; a reserva CC0; a música de terceiros nunca |
| **A criatura que lê como "um mod do Warden"** | a reserva de som é CC0, não o Warden; a Escuridão só no auge |
| **A "aveia"** (diferente nos números, igual no olho) e o traço de todos | a prancha nas condições reais (sem a visão noturna); os temperamentos; o timbre como chance; nenhum traço em 100% |
| **O som sem prova** (o WAV do OpenAL a conferir; o ffmpeg só vê microfones) | a E1 prova o WAV nas primeiras horas; a reserva do dono (a "Mixagem estéreo" ou o cabo virtual); até lá, o kit de escuta e o ouvido dele |
| **A pista pesada** (a rodada no meio do build; a vaga leve junto do trem; o Blender da sessão de vídeo) | as regras nos scripts (o B0.3); a `maquina-sozinha` com o `tasklist`; as janelas combinadas com o dono (Q7) |
| **Os arquivos quentes** (o registro da decoração e do Carros, o dev, o build) | a R-A1 e a R-A2; as famílias `dev` e `build` só pelo integrador, um commit por vez; os GameTests vazios por frente; o trem com os gerados rodados de novo |
| **A rede e o PC** (a internet caiu em 06/11; o PC desligou em 11/11) | o WIP commitado a cada passo; a retomada pelo SendMessage; o `--offline`; o pedido da máquina ligada (Q6) |
| **O disco** (37-38 GB livres) | nenhuma rodada abaixo de ~15 GB; ~2 GB por pacote; os PNG apagados depois do ffmpeg; nada sai sem o sim |
| **O tempo do dono vira fila** | duas mensagens (a curta já); o vão da cota para as tarefas dele; o kit de escuta quando existir |
| **O main sujo de outra sessão** | a R-A1 não toca os 5 arquivos da porta; a Q8 |
| **Os textos públicos desatualizados** (o Reel 01, a página) | a P0 reescreve a página; o Reel 01 é da sessão de vídeo: o integrador avisa |
| **O mundo velho** (o loot e a criatura só nos chunks novos) | o changelog: "comece um mundo novo" |
| **O fogo do jogador queima as ruínas de madeira morta** | a V4 mede onde as estruturas usam a madeira morta e avisa o dono (a regra dele é da geração) |
| **A ambientação guardada com premissas novas** | a memória [[ambientacao-guardada-para-depois]] manda conferir; o doc de cada família registra o que mudou |

---

## 7. O que a crítica mudou

As 4 críticas somaram 83 achados (cobertura 20, técnica 20, terror 24, processo 19). Os fatos contestados foram conferidos nesta sessão (o
cabeçalho). **Aceitas como estão: 72. Aceitas com ajuste: 8** (a M1, a M3 e a M12 técnicas; a A8, a A9 e a M4 do terror; a 2.1 e a 2.5 do
processo). **Aceitas com uma parte rejeitada: 3**: o padrão da C7 (os vulcões como abrigo) e, na A2 e na M1 do terror, a criatura que
apaga as luzes paradas. Nenhum achado foi rejeitado inteiro. Os porquês estão nas tabelas.

### 7.1 A crítica da cobertura (`critica-cobertura.md`)

| achado | a decisão | onde | o porquê |
|---|---|---|---|
| C1 o balde de água e as sementes | aceita | 1.2, 1.3, 2.2, L0, Q10; o item 8 do 3.0 | FATO conferido (`gera_loot.py:13-14`; [[agua-nao-gerada]]): tirá-los tira a única água do jogo sem a trava |
| C2 o diretor que encerra a caçada | aceita | 1.2, 1.3, 2.1 (a noite como jogo, 1), V5, Q11 | FATO conferido (`docs/lore/02:40-41`); o alívio passa a ser o esconderijo e a pista dosada, não o sumiço |
| C3 as Ruínas que guardariam | aceita | 2.2, a frente nova **L3**, a família Ru-g | o "Todos" do dono; os ~23 conferidos no [lev-loot §2.4] |
| C4 a ordem do dono | aceita | 0.4, 1.1, 1.2, 4.4, 4.5, Q9; os anéis | o dono numerou; com a cota presa, a ordem decide o que fica pronto |
| C5 a volta mudada | aceita | 1.2, 2.1, V2, V4, Q14; o sol corrigido | o paradoxo do levantamento; o V16, o V24 e o V25 de custo baixo a médio |
| C6 o fogo e a luz como abrigo; o "ela apaga" ao contrário | aceita | 1.2, 1.3, 2.1, V4, Q12 | FATO conferido (`trailer-03-fora-das-cidades.md:85-86`): quem apaga é a luz |
| C7 os vulcões | **aceita com o padrão rejeitado** | 1.3, Q13, a noite vulcânica da V5 | aceitas a linha na trava, a medida e a pergunta; **o padrão "aceitar os vulcões como abrigo" fica rejeitado**: a lore os guardou explicitamente "para outro momento" (`docs/lore/02:43-47`), e a crítica do terror (A2) mostra o santuário grátis; o padrão segue a lore até o dono puxar |
| C8 o timbre comum a todas | aceita | 2.3, V2, V6, Q27 | [[nada-com-cara-de-padrao]]; vence a A9 do terror, que mantinha o timbre comum |
| C9 a licença do ElevenLabs | aceita | 1.3, 2.3, V6, Q15 | FATO conferido ([[sem-restricoes-inventadas]]; [[narracao-pelo-elevenlabs]]); as recompensas da CurseForge ficam "a conferir" |
| C10 a Q4 e a Q30 com restrições do agente | aceita | 1.2, 2.2, V2, Q31, Q35 | "Se não for [a regra dele], o item entra" |
| C11 os veículos com compartimento | aceita | 0.1, 2.2 (a tabela por categoria), L2, 5.2 | o "qualquer tipo de veículo"; as categorias conferidas no [lev-loot §3.1] |
| C12 o Ultra sem a sombra dos veículos | aceita | 2.4, G1, Q43 | o "mais realista" é das máquinas fortes |
| C13 as oito perguntas já respondidas | aceita | 5.2 | o dono dita por voz; a pergunta inútil irrita |
| C14 os três conflitos menores | aceita | 1.3, 5.2 | as duas versões e o padrão de cada um |
| C15 a memória da ambientação | aceita | 1.1, 5.2 | feito antes da frota |
| C16 a mensagem sem o custo | aceita | 5.1 | [[estimar-custo-antes]] |
| C17 "água nenhuma" e "nenhuma marca real" | aceita | 3.0 item 8 | as regras do dono são mais largas |
| C18 os mods fora sem pergunta | aceita | Q1 (o Presence Footsteps para testar), Q40, Q45 | o padrão da pesquisa ("opcional, depois de testado") volta |
| C19 o vasculhar perguntado só das bolsas | aceita | 1.2, Q36 | a lista inteira na pergunta |
| C20 os adiamentos sem o custo | aceita | Q30, Q32; a linha "não feito" na S0 (2.3) | a troca entre a cota e a pressa é do dono; os custos são estimativa do revisor, com a base escrita |

### 7.2 A crítica técnica (`critica-tecnica.md`)

| achado | a decisão | onde | o porquê |
|---|---|---|---|
| A1 a criatura gravada no disco | aceita | 2.1, V0 (a prova pelo `.mca`) | FATO conferido (`FabricEntityTypeBuilder.java:154`, `:449`) |
| M1 o vulto fora do alcance do desenho | aceita, **com ajuste** | 2.1, V0, V1 | FATO conferido (`Entity.java:1524-1532`); o rastreio fica em 6 chunks (casado com a M3 do terror), o desenho fixo em 96 |
| M2 as ações em Java gerado | aceita | 2.1, V3 | o limite de 64 KB por método é da JVM |
| M3 o calor e a luz fora do caminho | aceita, **com ajuste** | 2.1, V4 | a luz parada vira custo moderado (ela passa; C6), o calor da fogueira acesa custo alto |
| M4 o "atravessar o chão mole" | aceita | 2.1, V4 | sem apoio no jogo; a saída de enterrar e reaparecer |
| M5 o diretor fora dos chunks que tiquetam; a janela por faixa | aceita | 2.1, V0, V5 | FATO conferido (`ServerLevel.java:1535`) |
| M6 a calibração com o imune | aceita | 2.2, V5 | o dano virtual e a morte cancelada |
| M7 os 14 ids | aceita | 2.2, L0 | FATO conferido (`Construcao.java:345-351`) |
| M8 os tamanhos 5/9/18 | aceita | 2.2, L1 | FATO conferido (`GuardadoBlockEntity.java:29`, `:46-47`, `:94`) |
| M9 a tela do veículo comprido | aceita | 2.2, L2 | FATO conferido (`Container.java:78-82`; `ParteDoCarro.java:74-84`) |
| M10 o vasculhar sem nível e sem `setUnsaved` | aceita | 2.2, L0 | a tabela por papel (o caminho curto) e o `setUnsaved` |
| M11 o shader que não se atualiza | aceita | 2.4, G3 | o `preLaunch` e o hash |
| M12 as pontes que não compilam | aceita, **com ajuste** | 2.4, G3, a família `build` | o `modCompileOnly` só depois do sim do download (o build é `--offline`); antes, a G3 sem as pontes |
| B1 o genoma depois do construtor | aceita | 2.1, V0 | o diretor escolhe a semente; o `aplicarGenoma()` |
| B2 os nomes repetidos e o cache | aceita | 2.1, V1 | |
| B3 o túnel e o vidro do mundo | aceita (o vidro subsumido) | 1.4, 2.1, V4 | a marca do posto já cobre: ela só quebra o que o jogador pôs |
| B4 o jogador do GameTest | aceita | V0 | o criativo não é alvo |
| B5 a mensagem do jogo antes da nossa | aceita (fica como está) | 2.1 | é texto, não defeito; o ponto é marcado nos três casos |
| B6 o vento com o jogo pausado | aceita | 2.3, S2 | |
| B7 as miudezas | aceita | 2.3, 2.4, E1, G3, V0 (o `SpawnPlacements` sai) | |

### 7.3 A crítica do terror (`critica-terror.md`)

| achado | a decisão | onde | o porquê |
|---|---|---|---|
| A1 o abrigo garantido | aceita | 1.2, 2.1, V4, Q17 | FATO conferido (`Arquiteto.java:631-639`: a porta é ar) |
| A2 o calor sem custo | aceita, **com uma parte rejeitada** | 1.2, 2.1, V4, Q12 | aceitas a fogueira com lenha e o calor natural só no contato; **rejeitado o "fica apagar a tocha e a lanterna paradas da N5"**: a fraca ao fogo não vai até ele (`:41`), e o trailer diz que a luz apaga sozinha (C6); a luz parada que não para o roer já tira o abrigo grátis |
| A3 a percepção | aceita | 1.2, 2.1, V4, Q18 | FATO conferido (`LivingEntity.java:838-866`) |
| A4 encarar encerra | aceita | 2.1, V4, Q19 | FATO conferido (`Player.java:1264`); o medidor de presença vira o bote pelo flanco (C2) |
| A5 o objetivo invisível | aceita | 2.1, V5, Q20 | |
| A6 a 1ª noite | aceita | 1.2, 2.1, V5, Q21 | o kit como padrão, com a pergunta |
| A7 a morte sem renascer | aceita | 1.2, 2.1, L1 (as camas), V5, Q22 | FATO conferido (a lã e o barbante só no loot; as camas da decoração existem) |
| A8 o medo medido tarde e com o jogador errado | aceita, **com ajuste** | 2.1, E1, V5, AA, Q23 | as 1.000 caçadas por política caem para **≥ 100** em arenas paralelas: 1.000 em tempo real são ~16 h por política |
| A9 a variedade que não se vê | aceita, **com ajuste** | 2.1, V2, V6, Q26 | a prancha nas condições reais e os temperamentos entram; o "timbre de alarme comum fica" perde para a C8 (vira chance) |
| M1 a 10ª noite | aceita, **com uma parte rejeitada** | 2.1, V5, Q24, Q25 | a noite pesada, a atração, a armadura × 3 e a seleção pelo contexto entram; **"as luzes paradas apagadas desde o início" da noite pesada sai**, pelo mesmo porquê da A2 |
| M2 o Pacífico | aceita | 2.1, V0, V5, 5.4 | FATO conferido (`Mob.java:671-677`) |
| M3 o F3 | aceita | 2.1, V0, 5.4 | o rastreio de 6 chunks (casado com a M1 técnica); o `reducedDebugInfo` fica desligado |
| M4 o degrau que muda o terror | aceita, **com ajuste** | 2.4, G1, Q44 | o alvo de luminância casado pelo shader; o cliente da Atmosfera só muda se a medida mostrar que precisa |
| M5 as portas e o vidro | aceita | 2.1, V4 | |
| M6 o vulto que some | aceita | 2.1, V5 | |
| M7 a música, o vento, a voz | aceita | 2.3, S2, V6, Q28, Q40, Q41 | |
| M8 o corpo nas paredes | aceita | 2.1, V0, V4, V5 | |
| M9 a espada de fogo | aceita | 2.2, L0, Q29 | é espada do jogo |
| B1 a B6 | aceitas | 2.1, 2.3, V0, V3, V4, V5, S2 | |

### 7.4 A crítica do processo (`critica-processo.md`)

| achado | a decisão | onde | o porquê |
|---|---|---|---|
| 2.1 o calendário é o melhor caso | aceita, **com ajuste** | 0.3, 0.4, 4.5, Q5 | o (b) é o esperado; a régua planejada em ~6 (a crítica dizia 5,5 a 6,5), com a medida da autoauditoria (~6,4 a ~9,6), que a crítica não usou, somada às duas dela |
| 2.2 sem reserva; seis juntos | aceita | 0.4, 4.5 (a reserva, a fila de máquina), os anéis | |
| 2.3 a calibração não roda como escrita | aceita | 3.0 item 10, E1, V5 | FATO conferido (`Roteiro.java:51`; `rodada_em.sh:11`, `:17-19`) |
| 2.4 a pista pesada fora dos scripts | aceita | 3.0 itens 5 e 11, B0, 4.3 | FATO conferido (o `rodada_em.sh` não olha a `vaga1`) |
| 2.5 os pacotes e a leitura inteira | aceita, **com ajuste** | 0.2 (os pacotes), 3.0 item 1, os pedidos | os pacotes ficam dentro do pedido da frente (a costura declarada), não em frentes novas; cada pedido leva o resumo com o caminho:linha |
| 2.6 o caminho crítico e o trem | aceita | 0.4, 4.2, 4.3 | os dois ramos; o expresso; ~55 a 75 h |
| 2.7 a primeira leva com 6 | aceita | 0.5, 4.4 | a D3 ("começar com 4") vale para a Alpha (a memória) |
| 2.8 a R-A em ~1 h | aceita | R-A1 e R-A2, Q8 | |
| 2.9 os ganchos que não cobrem a S0 e a L1 | aceita | R-A2, 4.1 | FATO conferido (`BlocosDaDecoracao.java:40`, `:43-44`, `:56`) |
| 2.10 a AA subestimada | aceita | AA (alvo 120, teto 160) | |
| 2.11 o som sem gravação | aceita | 2.3, E1 | |
| 2.12 a instalação limpa | aceita | 2.5, P0, P1, Q4 | |
| 2.13 as decisões enterradas | aceita | 5.1 | |
| 2.14 a régua por pacote | aceita | 0.3, B0, 4.5 | |
| 2.15 o dono julga no fim | aceita | Q23, o kit de escuta | |
| 2.16 os GameTests fora do trem | aceita | 3.0 item 5, B0, R-A1 | |
| 2.17 as esperas longas | aceita | 3.0 item 6, B0 | |
| 2.18 as ferramentas que faltam | aceita | B0 (os argumentos do Gradle), L0 (o baú bônus por JUnit), 4.3 (o disco) | FATO conferido (`ExecutorRoteiro.java:205`) |
| 2.19 os contratos sem dono | aceita | 4.1 (o `Medo`, a família `build`) | |

---

## 8. As fontes

- **O pedido e o processo:** `docs/design/03-alpha-jogavel.md` (inteiro); `docs/design/estudos/rota-nova/plano.md` (as famílias, o molde do
  pedido); `docs/design/estudos/rota-nova/semana-dupla.md` (pela memória e pelas críticas).
- **Esta pasta, lidos inteiros:** `plano-rascunho.md`, `critica-cobertura.md`, `critica-tecnica.md`, `critica-terror.md`, `critica-processo.md`.
  **Por trecho:** `levantamento-loot.md` (§2.3 a §3.3), `levantamento-criatura.md` (§9, as linhas 399-510), `pesquisa-som.md` (os termos do
  ElevenLabs, as linhas 33-34 e 527-539). As URLs da web estão nos relatórios.
- **A memória** (`C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`): `MEMORY.md`,
  `pedido-alpha-jogavel`, `ambientacao-guardada-para-depois`, `semana-dupla-19-a-26-11`, `agua-nao-gerada`, `sem-restricoes-inventadas`,
  `narracao-pelo-elevenlabs`, `virus-noturno-e-dia-z`, `frente-4d-feita`, `autoauditoria-final-feita`, `estimar-custo-antes` (as medidas 19 a
  21).
- **A lore** (só leitura): `docs/lore/02-o-virus-noturno.md` (as linhas 15-50). **O vídeo** (só leitura):
  `docs/video/trailer-03-fora-das-cidades.md:80-90`.
- **O código do projeto, lido nesta sessão:** `Arquiteto.java:626-645`; `Construcao.java:340-355`; `GuardadoBlockEntity.java` (o grep);
  `ParteDoCarro.java:70-90`; `Mobilia.java:376-384` e as camas; `Roteiro.java:36-52`; `ExecutorRoteiro.java:196-210`; `lab/gera_loot.py:1-20`;
  as 14 tabelas de `loot_tables/chests/` (a lã, o barbante, o balde, as sementes); `mods/settings.gradle`; `mods/gradle.properties`; o grep de
  `Blocks.GLASS*`, das portas e das camas do jogo nos mods; `lab/t_docs.py` (o que ele lê).
- **O jogo 1.20.1 e a Fabric API 0.92.12** (`python lab/fonte_mc.py`): `FabricEntityTypeBuilder` (o `disableSaving`); `Entity.java:1520-1535`;
  `LivingEntity.java:836-866`; `Player.java:1264`; `Mob.java:671-677`; `GameTestHelper.java:227`; `Container.java:78-82`;
  `ServerLevel.java:898-902`, `:1535`; `ItemEntity.java:409`; `BlockItem.java:53-58`.
- **Fora do repositório:** `rodada_em.sh` e `vaga_de_build.sh` em `C:\Users\pedro\.devilsden-build\integrador\`; a pasta `vagas\` (vazia).
- **As medidas desta sessão (19/11/2026, 22:20):** o `get_usage`; o `date`.
- **O que não foi feito:** nada compilou nem abriu o jogo; nada foi baixado; nenhum arquivo do projeto mudou além deste plano e dos pedidos
  em `pedidos/`; a pasta `_Produtor de Conteúdo LinkedIn/` não foi lida.

Vizinhos: [[../../03-alpha-jogavel]] · [[plano-rascunho]] · [[critica-cobertura]] · [[critica-tecnica]] · [[critica-terror]] ·
[[critica-processo]] · [[../rota-nova/semana-dupla]]
