# A Alpha jogável: o plano executável (o rascunho do planejador)

atualizado: 19/11/2026
cobre: o plano das 4 frentes da Alpha jogável (as criaturas da noite, o loot sem baú, o som, os gráficos configuráveis) e da publicação: as leituras do pedido com os padrões, a trava de coerência, a arquitetura de cada pedido com a evidência e as alternativas descartadas, 23 frentes com o pedido completo de cada uma, a ordem, o paralelo, a pista pesada, a primeira leva, as perguntas ao dono, os riscos, o custo e o calendário

19/11/2026, ~20:50 a ~22:30 · o planejador da frota de planejamento da Alpha (só leitura no projeto e na memória; o único arquivo
escrito é este). A matéria-prima: o pedido do dono (`docs/design/03-alpha-jogavel.md`, inteiro), os 12 relatórios desta pasta (6
levantamentos e 6 pesquisas, lidos inteiros), o processo aprovado (`docs/design/estudos/rota-nova/plano.md` §2.3 e §3.0, a
`semana-dupla.md` inteira) e a memória (`MEMORY.md` e as que os relatórios citam).

**Como ler.**
- As palavras do dono vão entre aspas, com a linha do pedido (`:NN` é `docs/design/03-alpha-jogavel.md:NN`). Todo o resto é
  **PROPOSTA** do planejador ou dos relatórios, salvo o que está marcado **FATO** (lido, medido ou citado).
- As fontes: `[lev-X §n]` é o `levantamento-X.md` desta pasta; `[pesq-X §n]`, a `pesquisa-X.md`. Código: `caminho:linha` (o do jogo
  1.20.1 pelo `python lab/fonte_mc.py`). A web: a URL está no relatório citado; as que decidem algo vão aqui também.
- O custo vem em **M eq** (M equivalentes = 1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, cada mensagem contada uma vez pelo
  `message.id`; o `custo_da_frente.py` do integrador) e em **pontos** da semanal. A régua tem incerteza (0.3).
- **Qn** é pergunta ao dono (a seção 5), sempre com o padrão que vale até a resposta. Nenhuma trava o começo.

**O que se mediu nesta sessão (FATO, 19/11/2026):**
- o `get_usage` às 20:50: o plano "Ultra", a semanal de todos os modelos em **11%** (4% às 19:51, 7% às 20:20, com esta frota
  rodando), renova em 26/11/2026 às 17:00 de Brasília; o uso extra desligado;
- o main em `8a60247b` (o pedido da Alpha commitado); o `git status` com 5 modificados (`CLAUDE.md`, `docs/arquitetura/00-mapa.md`,
  `lab/t_docs.py` e dois do `.obsidian`) e 5 fora do Git (`docs/curseforge/`, `lab/monta_modpack.py`, esta pasta, o zip e a pasta do
  Trailer 3 em `docs/video/`);
- nenhum `java.exe` rodando e a pasta `C:\Users\pedro\.devilsden-build\vagas\` vazia: a pista pesada está livre;
- o disco C: com **37 GB livres** de 475 (93% usado);
- a `GuardaDoQuadro` (`mods/ruinas/src/client/java/com/devilsden/ruinas/client/GuardaDoQuadro.java:39-53`): o `START` limpa o
  conjunto, o `AFTER_SETUP` só guarda o frustum, e o `desenhar` faz `DESENHADOS.add(be)` antes de olhar o frustum: o primeiro pedido do
  quadro sempre marca o BE (base do conserto da G0);
- o jogo tem `ChunkAccess.getBlockEntitiesPos()` (`net/minecraft/world/level/chunk/ChunkAccess.java:153-157`: os blocos com ficha
  postos e os pendentes do chunk) (base da rede de segurança da L1);
- o jar do jogo tem `data/minecraft/recipes/iron_nugget_from_smelting.json`: a espada e as peças de armadura de ferro derretem em
  pepitas (base da leitura do loot estrito, 1.3).

---

## 0. Em uma página

### 0.1 O que entra

Os 4 pedidos de 19/11/2026, inteiros, mais a publicação, em **23 frentes** (3 de base, 7 das criaturas, 3 do loot, 3 do som, 4 dos
gráficos, 2 da publicação e a autoauditoria). Cada frente é um subagente do começo ao fim, do jeito que o dono aprovou na decoração
([[decoracao-aprovada-replicar]]): a lista, a variação medida, as fotos, a autoauditoria com a revisão independente.

1. **As criaturas** (V0 a V6): um mod novo, `devilsden_criaturas`. A criatura do Trailer 3 vira entidade do jogo, montada por um genoma
   de 64 bits a partir de uma biblioteca de peças, para "nunca a mesma criatura duas vezes". Um diretor da noite nosso decide quando,
   onde e quantas, pelo relógio, e a frequência se calibra pela noite medida. Ela não morre: fica atordoada em degraus e volta. É fraca
   ao fogo, ao calor, ao sol e à luz (a lore). A cama não deixa dormir.
2. **O loot** (L0 a L2): nenhum baú do jogo no mapa (a rede de segurança, as receitas tiradas, o baú bônus desligado, o censo do mundo
   provando 0). Só comida, espadas e armaduras do jogo, nas tabelas por papel do móvel × nível do lugar. O loot passa a estar em todo
   móvel que "teoricamente consegue guardar" e em todo veículo com compartimento: o porta-malas, o porta-luvas, a caçamba e o porão.
3. **O som** (S0 a S2): o material de cada bloco com o som do material; o eco e a reverberação pelo Sound Physics Remastered; um motor
   de vento nosso, em camadas, que não se repete; os sons da criatura (na V6).
4. **Os gráficos** (G0 a G3): o Sodium e o Iris; o conserto da guarda que esconderia as cancelas, os fios e os aviões com sombra; o
   "Devils Den Shaders", um fork do Photon no último commit MIT; o menu "Qualidade gráfica" com 5 degraus, do Mínimo (sem shader) ao
   Ultra, e a escolha na primeira abertura, como um jogo da Steam.
5. **A publicação** (P0, P1): o pacote consertado (o Fabric API certo, os nossos mods como projeto na CurseForge, a página em inglês
   primeiro), a instalação limpa numa instância nova, o servidor dedicado e o envio só com o sim do dono, na hora.

**O que a Alpha NÃO tem (pelo pedido e pelos padrões):** armas de fogo; itens novos do modpack (ficam para o overhaul,
[[loot-overhaul-futuro]]); animação de props e veículos (abrir é a tela do inventário); andar no teto (a emboscada parada no teto entra);
os planos de corpo que pedem animação própria (a erguida, a emendada, a pilha); a busca cronometrada e a fartura configurável; o
AmbientSounds, o Presence Footsteps, o LambDynamicLights, o Sodium Extra e o Distant Horizons; o loot por jogador no multijogador.

### 0.2 As frentes

"Builds" são os builds inteiros de que a frente precisa; com o trem (4.3), eles se dividem entre 3 a 6 frentes. "Rodadas" são as rodadas
no jogo (as fotos, as noites medidas, o FPS, o som gravado).

| id | o pedido | o que faz | as famílias (4.1) | depende de | alvo / teto (M eq) | horas | builds | rodadas |
|---|---|---|---|---|---|---|---|---|
| **R-A** | todos | a reserva: o main limpo, os 2 cascos de mod, os ganchos, os registros, os nomes, a lista dos downloads | dev, N, D-r, rend, M, docs | nada | 10 / 15 | 1-2 | 0 | 0 |
| **B0** | todos | a fábrica: as travas, o quadro e o relógio, o trem, as cópias fora do OneDrive | fora do repo | nada | 30 / 50 | 4-8 | 1 (ensaio) | 0 |
| **E1** | todos | a estação e as rodadas da Alpha: `medir_fps`, `brilho`, `sobrevivencia`, `gravar`, o som gravado, as pranchas, os olhos | dev-rot, L-an | nada | 45 / 70 | 8-14 | 1-2 | 3 |
| **V0** | 1 | o tronco da criatura: a entidade, os contratos, o "não morre", a noite pelo relógio, o sono, o `/dd criatura`, o GameTest | V-e, V-d, V-g, V-c, dev-gt | R-A | 50 / 75 | 8-14 | 1-2 | 1-2 |
| **V1** | 1 | o corpo: a conversão do trailer, a biblioteca de peças, o modelo por indivíduo, a pele, o nível de detalhe, o custo | L-v, V-c | nada (o lab); V0 (o Java) | 60 / 85 | 12-18 | 2 | 3 |
| **V2** | 1 | a variedade: o genoma da Alpha, as famílias de partes, a assinatura, a memória, o medidor e as pranchas | L-v, V-g, V-c | V1 | 45 / 65 | 8-12 | 1-2 | 2 |
| **V3** | 1 | as ações: o rastejar procedural, o sair da terra e o enterrar, o bote, o giro, o atordoado | L-v, V-c | V1 | 45 / 65 | 8-12 | 1-2 | 2-3 |
| **V4** | 1 | a caça: as metas, o atordoamento em degraus, o fogo, o calor, o sol e a luz, as portas, a escalada, as trapaças | V-e | V0 | 55 / 80 | 10-16 | 2 | 2-3 |
| **V5** | 1 | o diretor da noite: o orçamento, a escalada, o lugar, o amanhecer, a memória aplicada, a calibração pela noite medida | V-d | V0; V1 e V4 para a calibração | 50 / 75 | 10-16 | 2 | 4-6 |
| **V6** | 1 e 3 | os sons da criatura: a conversão, as 3 camadas, a voz por genoma, os passos, o sinal do medo | V-som | V0 | 25 / 40 | 4-8 | 1 | 1-2 |
| **L0** | 2 | o tronco do loot: as tabelas da Alpha, as receitas e o baú bônus fora, o censo | L-t, T, dev-lo | nada | 35 / 50 | 5-9 | 1 | 1 |
| **L1** | 2 | os móveis que guardam: a rede de segurança, o loot nos fechados, os que guardam e hoje não guardam | D-g, D-gu | L0, R-A | 60 / 85 | 12-18 | 2 | 3 |
| **L2** | 2 | os veículos guardam: o clique, os compartimentos, a ficha sem os itens, os miúdos | C-g | L0 | 55 / 80 | 10-16 | 2 | 3 |
| **S0** | 3 | o som de cada material: a estimativa, o `Material`, os SoundTypes, os passos nas camadas finas, o abrir e o fechar | L-ma, N, D-ma, C-r, Ru-s | nada (o lab); R-A (o Java) | 50 / 75 | 10-14 | 2 | 2 |
| **S1** | 3 | o eco e a reverberação: o Sound Physics Remastered, o preset nosso, a medida do custo | M-som | o sim do download | 25 / 40 | 4-8 | 0-1 | 2 |
| **S2** | 3 | o vento que não se repete e o humor das ruínas | A-s, L-so | nada | 50 / 75 | 10-14 | 1-2 | 2 |
| **G0** | 4 | o FPS de base, o conserto da guarda, o Sodium e o Iris no jogo de teste, as regressões | rend-g | nada (o código); o sim (a prova); E1 (`medir_fps`) | 35 / 55 | 6-10 | 1 | 3 |
| **G1** | 4 | o "Devils Den Shaders", a base: o fork do Photon `b7a37418`, os perfis, a Atmosfera e a noite no shader | G-sh | G0; o sim | 50 / 75 | 10-14 | 0 | 3 |
| **G2** | 4 | o visual do Devils Den no shader: a cor, os nossos blocos, a criatura, os itens de luz | G-sh, L-gp | G1 | 40 / 60 | 8-12 | 0-1 | 2 |
| **G3** | 4 | o menu "Qualidade gráfica": os 5 degraus, a primeira abertura, as pontes, a entrega do shader, os padrões | G-me, M-cfg | R-A; G0 (as pontes) | 45 / 65 | 8-12 | 1-2 | 2 |
| **P0** | publicar | o pacote consertado e o projeto de mod na CurseForge | M | R-A | 20 / 30 | 3-6 | 1 | 0 |
| **P1** | publicar | a Alpha montada, a instalação limpa, o servidor dedicado, o envio com o sim | M | todas | 35 / 55 | 6-10 | 1 | 1 + a instalação |
| **AA** | todos | a autoauditoria, a revisão independente, a reverificação, a noite do dono | todas (leitura) | todas | 55 / 80 | 10-16 | 2-3 | 2-3 |
| **total** | | | | | **970 / 1.445** | ~175 a 280 h de agente | ~26 a 35 (~10 a 14 trens) | ~44 a 51 |

Nenhuma frente passa de 90 M eq no topo; as de 80 a 85 levam a "parte 2 declarada" no pedido (regra 12 do plano da rota nova).

### 0.3 O custo total, a régua e a incerteza

- **A soma dos agentes:** alvo 970, teto 1.445 M eq. O alvo das frentes de tecnologia que o projeto nunca fez (o 1º mob, o GameTest, o
  desenho de entidade, o motor de som, os mods de render, o shader) já leva +50%; o do loot, que reescreve código medido, +25%
  [lev-processo §5.4].
- **Com o integrador e a folga** (a conta do plano da rota nova, `plano.md:53-56`: × 1,10 a 1,15 para as ressalvas do dono e os achados,
  × 1,10 a 1,20 para o integrador, o trem e os olhos): **de ~1.170 a ~2.000 M eq**.
- **A régua, de 5 a 8,3 M eq por ponto:** o 5 foi medido no Max 5x (31/10/2026); o 8,3 é a única medida no "Ultra", a frota da rota nova
  (66,7 M eq e 8 pontos, 14/11/2026) [lev-processo §5.1]. Os pontos das frentes da 3I à 4D na memória são M eq ÷ 5, não medidos.
- **Em pontos: de ~140 a ~400; no meio (~1.580 M eq a ~6,5 por ponto), ~240.** A régua sozinha move o número em até 66%: o 1º lote
  mede de novo (o `get_usage` no começo e no fim de cada pacote, e o `custo_da_frente.py` em cada transcrição).
- **O pior caso de tecnologia nova** (+100% em vez de +50% nas criaturas, no eco e nos gráficos) soma ~+250 M eq, ~+30 a +50 pontos.
- **O que a conta tem (FATO):** 11% às 20:50 de 19/11; com o reinício gratuito do dono aos 100% ([[semana-dupla-19-a-26-11]]), ~189
  pontos até 26/11 às 17:00; o uso extra desligado. **No caso de baixo, a Alpha cabe nas duas cotas; no meio e no de cima, a obra para na
  pausa segura da 2ª cota e volta na renovação de 26/11 às 17:00** (e na de 03/12, no caso de cima). A ordem (4.2) põe o caminho crítico
  primeiro, para que uma parada por cota deixe o jogável pronto.
- **A máquina:** com o trem e a estação, ~35 a 45 h de pista pesada no total (os ~10 a 14 trens de 65 a 76 min de build e ~1 h de
  rodada em lote; ~11 h de medidas com a máquina sozinha; ~2 h da instalação limpa). Sem o trem seriam ~70 h (4.3).

### 0.4 A ordem e o calendário

A ordem é o caminho crítico, as criaturas ("Esse vai ser o primeiro recurso", `:57`), com o resto em paralelo nas famílias livres:

```
R-A (1-2 h) ─┬─ V0 ─┬─ V4 (a caça) ──────────────────┐
             │      ├─ V5 (o diretor) ── a calibração ┼─ AA ── P1 ── o sim do dono ── o envio
             │      └─ V6 (os sons) ──────────────────┤
V1 (o lab já; o Java depois da V0) ─┬─ V2 (a variedade) ┤
                                    └─ V3 (as ações) ───┤
L0 ──┬─ L1 (os móveis) ─────────────────────────────────┤
     └─ L2 (os veículos) ───────────────────────────────┤
S0 (o lab já) · S2 (o vento) · S1 (com o sim) ──────────┤
E1 (medir_fps primeiro) ─ G0 ─ G1 ─ G2 · G3 ────────────┤
P0 (depois da R-A) ─────────────────────────────────────┘
B0 (as travas e o relógio já; o trem com 3 pacotes prontos)
```

| quando (Brasília) | o que roda |
|---|---|
| 19/11, ~22:30 em diante | a R-A e o B0 (o integrador); a primeira leva (0.5); a mensagem única ao dono (os downloads e as perguntas) |
| 20/11 | a V0 no 1º trem; a V4, a V5 e a V6; a L0 no trem, e a L1 e a L2 começam; com o sim, a G0 com o Iris, a S1 e a G1; a P0 |
| 20/11 à tarde a 21/11 | o 1º 100% (a mira: de dia, das 09:00 às 22:00; o aviso aos ~90%, a pausa segura aos 97%); o reinício do dono |
| 21 a 23/11 | a V1 entrega o tronco: a V2 e a V3; a S0 (o Java), a S2, a G3; as noites medidas da V5; a G2; as rodadas de som e de FPS |
| 24/11 | a AA (a autoauditoria e a revisão independente); a noite do dono |
| 25/11 | os consertos; a P1 (a montagem, a instalação limpa com o clique do dono, o servidor); o sim do dono para o envio |
| 26/11, 17:00 | a renovação natural; o que faltar segue |
| depois | a moderação da CurseForge (duas filas: o mod, depois o pack; sem prazo documentado [pesq-pacote §5]) |

**Três leituras do calendário (a cota é o limite físico; a conta em 4.5):**
- **(a) A cota dá** (a régua de 8,3 M eq por ponto e o custo de baixo, ~140 pontos): o conteúdo fecha entre 24 e 25/11, e o envio sai em 25
  ou 26/11, com o sim do dono. É a tabela acima.
- **(b) O caso do meio** (~240 pontos): no ritmo da fábrica (~3 a 5 pontos por hora), a 2ª cota acaba entre 21 e 23/11; a obra para na
  pausa segura, o dono faz as tarefas dele no vão (ouvir, jogar a noite, responder, clicar o "Import"), e ela volta em 26/11 às 17:00. O
  conteúdo fecha entre 27 e 29/11.
- **(c) O caso de cima** (~400 pontos): cada renovação semanal rende ~1 dia de obra nesse ritmo; o fim vai de ~04 a ~11/12.

Ligar o uso extra da conta encurtaria (b) e (c): é decisão e dinheiro do dono, nunca do agente. O integrador refaz o calendário com o 1º
lote medido e o diz ao dono.

### 0.5 A primeira leva (agora, sem esperar nada)

- **O integrador:** a R-A (o primeiro commit, os cascos e os ganchos, em ~1 h); o B0.3 (as travas) e o B0.5 (o quadro e o relógio); a
  mensagem única ao dono com a lista dos downloads (Q60) e as perguntas.
- **Os pacotes, 6 de uma vez** (o teto da D3, pelo "o mais rápido possível" do dono):
  1. **V1**, o corpo: começa pela conversão no lab, que não depende de nada; o Java entra quando a V0 estiver no main;
  2. **L0**, o tronco do loot: as tabelas, as receitas, o baú bônus e o censo, sem tocar a decoração nem o Carros;
  3. **S2**, o vento: a família da Atmosfera (o som) está livre; o gancho do `Medo` chega com a R-A;
  4. **G0**, a guarda e o FPS de base: o conserto já; a medida quando o `medir_fps` da E1 chegar; o Iris quando o dono der o sim;
  5. **E1**, a estação: o `medir_fps` primeiro (~3 h), porque a G0 e a V1 esperam por ele;
  6. **V0**, o tronco da criatura: logo depois do primeiro commit da R-A (os cascos), em ~1 h.
- **A sétima, na primeira vaga:** a **S0** (a estimativa dos materiais no lab), quando uma das seis for para as fotos ou o julgamento.

---

## 1. As leituras

### 1.1 O pedido, frase a frase

| o dono disse | no jogo (PROPOSTA, salvo o que repete o dono) | frente |
|---|---|---|
| "recursos que tornam possível a gente já publicar esse mod pack, de forma que os jogadores consigam jogar o jogo propriamente dito" (`:18-21`); o objetivo "sobreviver às noites" (`:11`, `:81-82`) | a Alpha publicada na CurseForge, instalável pelo app, com o loop "achar comida e armas de dia, sobreviver à noite" | P0, P1 |
| "adicionar essa criatura [...] com a pele meio escura" que a sessão de conteúdo fez (`:30-32`) | o corpo do `lab/video/criatura.py` (149 blocos, 50 ossos, as formas A, B e C) é a base do modelo; quase preto | V1 |
| "aparece apenas à noite" (`:34`) | o diretor decide pelo relógio (`dayTime % 24000`), não pelo `isNight()`: a trovoada é "noite" o dia todo no jogo (`Level.java:582-587`) | V0, V5 |
| "A gente desabilita o recurso do jogador dormir [...] você é obrigado a passar a noite" (`:34-36`) | nenhuma cama deixa dormir; a cama ainda marca o ponto de renascer (o padrão, Q19) | V0 |
| "uma frequência não tão rara, mas não tão comum. A gente sabe medir isso" (`:36-37`) | um orçamento por noite (sinais, vultos, caçadas), com a escalada entre noites, calibrado pela noite medida (o CSV do jogo) | V5 |
| "o jogador, ele tem que ter medo da noite" (`:39`) | o aviso antes do golpe, o silêncio antes da caçada, o bastidor depois do pico, nunca nascer à vista; a noite escura no shader | V5, V6, S2, G1 |
| "não pode ser facilmente eliminada. Não tem um jeito definitivo de matá-la [...] atordoada [...] volta a te perseguir" (`:40-41`) | a vida nunca zera (o piso no `setHealth`); o atordoado em degraus (de 1 s a até a noite seguinte); ela volta a mesma, na mesma noite | V0, V4 |
| "A fraqueza dela vai ser o fogo, calor e a luz do sol, tanto que é por isso que essas criaturas não aparecem durante o dia" (`:41-42`) | o fogo e o calor atordoam longo e repelem num raio; o sol a enterra; ao amanhecer todas se enterram; pela lore, a luz também a faz recuar (1.3) | V4, V5 |
| "nunca se sinta no mesmo lugar duas vezes [...] para os inimigos, isso também se aplique" (`:44-47`) | o genoma por criatura e a memória por jogador | V2, V5 |
| "as formas mais bizarras, mais grotescas [...] um padrão tão vasto que o jogador nunca vai conseguir ver a mesma criatura duas vezes, e se ver vai ser um evento extremamente raro" (`:52-55`) | nenhuma assinatura de silhueta repetida para o mesmo jogador; ≥ 10^6 classes grossas; a prancha de silhuetas contra a "aveia" | V2 |
| "caçam o jogador ali para dificultar um pouco mais a sobrevivência" (`:57`) | a caçada com a velocidade da fuga (5,0 a 5,8 blocos/s, contra 5,612 da corrida), o golpe de 3 a 6 que a armadura reduz | V4 |
| "remover todo o baú de madeira padrão do Minecraft do jogo. Não existem mais esses baús no mapa" (`:58-60`) | nenhum baú, barril ou baú com armadilha no mundo gerado (o censo dá 0); as receitas tiradas; o baú bônus desligado | L0, L1 |
| "Os itens são encontrados dentro dos blocos de decoração [...] gaveteiros, estantes, gavetas, bolsas, malas, mochilas" (`:60-67`) | todo móvel que guarda tem chance de loot: os 19 guardados de hoje e os que guardam e não guardam (as estantes, as gavetas, a mochila; as malas e as bolsas do Carros) | L1, L2 |
| "carros, motos, caminhões, aviões, etc. [...] qualquer tipo de veículo pode ter loot" (`:68-74`) | o porta-malas, o porta-luvas, a caçamba, o baú do caminhão, o bagageiro e o porão do avião, pelo lado do clique | L2 |
| "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter loot" (`:74-75`) | a lista inteira dos candidatos [lev-loot §2.2 a §2.4], não uma parte (o padrão, Q31) | L1 |
| "puramente em comida e armas de defesa padrão do jogo [...] não vai trabalhar com armas de fogo [...] puramente trabalhar com espadas, armadura e comida" (`:77-79`) | as tabelas só com comida, espadas, armaduras e o escudo (Q28, Q29); o resto sai | L0 |
| "dentro de um espaço fechado, o barulho dos seus passos faz eco, e o barulho da criatura [...] também faz eco. Tem essa questão da reverberação" (`:84-86`) | o eco por raios em todo som com posição (os passos, a criatura, os blocos), pelo Sound Physics Remastered | S1 |
| "o barulho do vento não ser repetitivo" (`:86-87`) | o motor de vento em camadas, com segmentos sorteados e laços de durações primas; dentro de casa, abafado | S2 |
| "blocos metálicos fazem, ou blocos de decoração do modpack de decoração vão fazer, barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira" (`:87-89`) | cada bloco soa o próprio material (o tecido, a louça, o vidro, o plástico, o metal de verdade); hoje 154 dos 282 móveis soam errado [lev-som §2.3] | S0 |
| "gráficos mais realistas e o jogador ser capaz de controlar como se fosse um videogame da vida real [...] do mais baixo até o mais alto" (`:91-94`) | o menu com 5 degraus, do Mínimo ao Ultra; a escolha na primeira abertura, com a sugestão pela placa | G3 |
| "não necessariamente precisa criar do zero [...] baixar isso e criar o nosso próprio" (`:96-97`) | o fork de um shader de licença aberta (o Photon no último commit MIT), com o nome nosso e o crédito | G1, G2 |
| "entrar no modo de planejamento [...] já começar a fase de implementação e não se preocupar com a cota [...] o mais rápido possível" (`:105-107`) | este plano; a primeira leva sem esperar o dono; até 6 pacotes juntos; sem o teto de 75% (o limite é o físico); o custo dito e medido | todas |

### 1.2 Os pontos ambíguos e o padrão adotado

| o ponto | o padrão (vale até o dono responder) | por quê | Q |
|---|---|---|---|
| "não tão rara, mas não tão comum" | a escalada com contato já na 1ª noite: N1 com 4 a 8 sinais, 1 a 2 vultos e uma caçada curta (20 a 40 s) em ~50% das noites; N2 ~70%; N3 em diante, 1 por noite; da N5, 2 em 20 a 30% das noites, as portas de madeira cedendo e as luzes apagadas no caminho, com aviso; da N8, duas ao mesmo tempo. A medida decide os números | a pesquisa propõe N1 e N2 só com sinais [pesq-terror §5.3]; o dono pediu a criatura que caça na Alpha: uma 1ª noite sem contato leria como "não acontece nada" | Q11 |
| "não tem um jeito definitivo de matá-la" | nada do jogador mata; o `/kill` e o vazio continuam removendo (o dano que fura tudo, para os testes e o admin) | o pedido; o precedente do Mr. X e do Warden [pesq-terror §3.4] | — |
| "ela volta a te perseguir" | volta a MESMA, na mesma noite, com a crosta do queimado se o fogo a pegou; cada noite traz criaturas novas, e nada fica no save | "ela volta" é a mesma; criaturas novas a cada noite servem ao "nunca a mesma" e evitam o acúmulo no save [lev-processo §8, risco 11] | Q8 |
| o sol: expulsa ou destrói | expulsa: ao amanhecer todas se enterram (de 23.000 a 23.459); a exposta ao sol se enterra na hora | "não tem um jeito definitivo de matá-la" | Q9 |
| "fogo, calor" | o fogo (o bloco, a flecha em chamas, o isqueiro) e o calor (a lava, o magma, o fogo verde, a fogueira acesa) atordoam no contato e repelem num raio de 4 a 6 blocos; o abrigo com fogo funciona, mas da N5 ela pode apagar a tocha e a fogueira no caminho, com o som antes | a lore e o Trailer 3 têm "a lanterna e a fogueira são defesa (quando apagam, ela avança)" ([[virus-noturno-e-dia-z]]); a fogueira do jogo nunca apaga sozinha (`CampfireBlock.java:182`, [pesq-terror §1.2]): sem o apagar, vira abrigo infinito | Q10 |
| a luz (lore) | a luz de bloco ≥ 8 impede o nascer ali e a faz evitar; o item de luz na mão a ≤ 8 blocos a faz recuar 1 a 2 s e guardar 4 a 6 blocos (lido no servidor, sem luz dinâmica no Mínimo) | a lore: "à exposição solar, à de lanternas e a qualquer fonte de luz" (`docs/lore/02-o-virus-noturno.md`); o pedido: "fogo, calor e a luz do sol"; as duas valem ([[pedido-alpha-jogavel]]) | Q12 |
| "sem dormir" | a cama nunca deixa dormir (o `ALLOW_SLEEPING` com a nossa mensagem) e ainda marca o ponto de renascer | tirar o ponto seria uma restrição que o dono não deu ([[sem-restricoes-inventadas]]); o ponto é marcado antes da hora (`ServerPlayer.java:877`) | Q19 |
| a tempestade conta como noite? | não: só o relógio | o jogo trataria toda trovoada como noite, até no deserto ao meio-dia [lev-entidades §2.1] | Q13 |
| de dia, escondidas? | não existem de dia; a lore "se enterram, ficam escondidas em estruturas" vira o lugar de onde saem à noite (o chão mole, o miolo escuro dos prédios, o metrô) | "não aparecem durante o dia" (`:42`) | Q14 |
| "nunca a mesma criatura duas vezes" | a memória por jogador guarda TODAS as assinaturas grossas que ele viu (8 bytes cada) e nunca repete uma; e a nova difere em ≥ 3 eixos das últimas 20 a 30 | a conta do aniversário: com 10^6 classes e 1.000 vistas, sem a memória, ~39% de ver um par igual [pesq-mob §7.4]; com a memória, 0 até o espaço acabar | — |
| os planos do corpo | o do trailer, mais os que a mesma família de animação serve (a aranha de braços, a arrastada sem pernas); a erguida, a emendada e a pilha depois | cada plano com andar próprio pede animação nova [lev-criatura §9.5] | Q3 |
| quais móveis guardam | a lista inteira dos candidatos: "todos os blocos [...] que, teoricamente, conseguem guardar" (`:74-75`) | as palavras do dono | Q31 |
| as malas, as bolsas e as mochilas | "vasculhar": o clique solta de 1 a 3 itens uma vez e a peça passa à forma aberta, que já está desenhada | sem bloco com ficha a mais; o aberto é o vazio [lev-loot §8 P3] | Q32 |
| "puramente espadas, armadura e comida" | a leitura estrita: comida, espadas, armaduras e o escudo; o papel, a tocha, a pederneira, o balde, as sementes e as pepitas saem | as palavras do dono; as consequências estão na 1.3 | Q28, Q29 |
| até onde vão as espadas e as armaduras | madeira, pedra, ferro, couro e malha, sempre gastas; o diamante e o ouro seguem fora | o status quo das tabelas (`lab/gera_loot.py:171`); acrescentar diamante é escolha de design | Q30 |
| a busca com tempo | não: abre na hora, como hoje | o dono não pediu; o princípio "não punir a ação central" [pesq-terror §7] | Q37 |
| a música do jogo à noite | fica como está; a troca fica pronta (uma linha) | ninguém ouviu o pack com a música [lev-cliente §8]; mudar é escolha dele | Q44 |
| o "mais básico" | o Mínimo é sem shader (só o Sodium); a primeira abertura mostra a tela de escolha, com a sugestão pela placa; até a escolha, sem shader | "como um jogo da Steam" (`:92-93`); o pack de uma FTB que ligou o shader para todos teve de voltar atrás [pesq-pacote §2.4] | Q47 |
| a distância de simulação nos degraus | fixa em todos os degraus (e a das entidades) | o nascer depende dos chunks que tiquetam (`ServerLevel.java:1543-1545`) e o servidor integrado copia a opção do cliente (`IntegratedServer.java:96-105`): o terror não pode depender da placa | Q49 |
| onde vai o shader | dentro do jar do `devilsden_graficos`, copiado para `shaderpacks/` na primeira abertura se faltar, com o nome fixo | uma fila de moderação a menos (o mod já passa por ela); a licença MIT deixa; o nome fixo evita o "sem shader em silêncio" [pesq-shaders §5.2] | Q48 |
| o Pacífico | nenhuma criatura (como os monstros do jogo, que somem no Pacífico, `Mob.java:676-700`); só os sinais de som | o jogo já faz isso com todo `Monster` | Q18 |

### 1.3 A trava de coerência: onde o pedido toca uma regra ou decisão antiga do dono

Cada linha cita as duas versões. O padrão vale até o dono dizer qual vale; nenhuma trava o começo.

| a regra antiga (a fonte) | o pedido de 19/11/2026 | o padrão |
|---|---|---|
| **A lore do vírus:** "muito sensível a calor e à luz: à exposição solar, à de lanternas e a qualquer fonte de luz"; "Elas se enterram, ficam escondidas em estruturas e só saem de noite" (`docs/lore/02-o-virus-noturno.md`, intocável) | "A fraqueza dela vai ser o fogo, calor e a luz do sol" (`:41-42`) | as duas valem: o fogo, o calor e o sol atordoam e expulsam; a luz faz recuar e evitar (1.2). A lore não muda |
| **O Fear The Reaper era o lançamento dos inimigos:** "no futuro, os mods de terror: à noite o Devils Den fica perigoso, com mais inimigos" ([[lancamentos-e-trailers]], 18/10/2026); a página da CurseForge diz que a noite perigosa é do futuro Fear The Reaper (`docs/curseforge/02-pagina-e-texto.md:45-47`) | os inimigos entram na Alpha (`:30-57`) | vale o pedido de 19/11 (a memória já registra); o papel do Fear The Reaper é pergunta (Q55); a P0 troca as frases da página |
| **Os itens exclusivos do overhaul:** "o loot será de itens exclusivos do modpack" ([[loot-overhaul-futuro]], 06/10/2026) | "comida e armas de defesa padrão do jogo mesmo" (`:77-78`) | na Alpha, os itens do jogo; os exclusivos ficam para depois (a memória já registra) |
| **"Nenhum mob comum"**: "nenhum mob comum do Minecraft nasce no mundo" ([[sem-mobs-comuns]], 03/10/2026; o `SemMobsComunsMixin.java:25-31` e as listas vazias, `lab/gera_terra.py:244-245`) | a criatura que caça (`:30-32`) | os mobs do jogo continuam fora (o mixin e as listas ficam); só as nossas criaturas nascem, e a prova é a contagem dos mobs da área, que só pode ter `devilsden_criaturas:*` |
| **"As animações por último"** ([[ordem-depois-do-m4a2]], 08/10/2026: "são muito mais trabalhosas") | uma criatura "que persegue o jogador" (`:32`) | a criatura se anima (é o pedido); os props e os veículos seguem parados: abrir o móvel e o porta-malas é a tela do inventário, sem animação; a animação de abrir segue guardada ([[ambientacao-guardada-para-depois]] §3) |
| **"Nada de fogo nem de lava"** ([[sem-fogo-nem-lava]], 11/10/2026: as quedas e os destroços só com o queimado) | "A fraqueza dela vai ser o fogo" (`:41`) | a regra é do que o mundo GERA: nenhuma estrutura nasce acesa; o fogo que o jogador acende e a criatura queimando ao sol são jogo, não geração ([[pedido-alpha-jogavel]]) |
| **A lanterna da lore** × o loot estrito: sem as pepitas no loot, a lanterna e a pederneira não se fazem do loot direto | "puramente com espadas, armadura e comida" (`:79`) | FATO: a espada e as peças de ferro derretem em pepitas (`data/minecraft/recipes/iron_nugget_from_smelting.json`); a tocha e a fogueira saem da madeira morta (`logs_that_burn`, `planks` [lev-entidades §2.3]). A lanterna existe, pelo derretido: a leitura estrita fica |
| **O "baú" que o dono descreveu** × o código: desde 16/10/2026, todo baú e barril do prédio vira o móvel guardado na geração, com a tela do baú (`ChestMenu.threeRows`, a textura `generic_54`) e o som do barril [lev-loot §1.3] | "dentro de alguns baús espalhados pelo mapa, você colocou alguns itens" (`:58`) | tratar como o mundo antigo ou a tela parecida e provar com o censo (0 baús do jogo num mundo novo); se o censo achar algum, é defeito a caçar (a rede de segurança da L1) (Q27) |

### 1.4 As divergências de texto (doc × código × web): vale o que roda; o dono confirma o que importa

| o que | uma versão | a outra | o padrão |
|---|---|---|---|
| o Fabric API do manifesto | `lab/monta_modpack.py:4-5`, `:30` e `docs/curseforge/01-o-pacote.md:16`: o arquivo 9295874 = 0.92.12+1.20.1, "conferido em 30/10/2026" | a CurseForge hoje: 9295874 = 0.165.0+26.3; o 0.92.12+1.20.1 é o **8784061** (https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/8784061) [pesq-pacote §1.1] | o 8784061 (Q56): todo zip desde 30/10 provavelmente instala o Fabric API errado |
| o catálogo do pack | `docs/modpack/00-catalogo.md:16-19`: "nenhum mod" (03/10/2026) | o zip de 30/10/2026: os 6 mods e a Fabric API | o zip vale; a R-A corrige o catálogo pelo medido |
| o plano da conta | a memória: Max 5x ([[plano-max-5x]], 25/10/2026) | o `get_usage` de 14/11 e de hoje: "Ultra" | a régua se mede de novo no 1º lote |
| a altura da criatura de pé | ~2,4 m (`lab/video/criatura.py:7`) e ~2,5 m (o diário da produção) | medido no Blender em 19/11: 2,16 a 2,24 m na pose de pé [lev-criatura §3.1] | o medido (Q6) |
| os ossos e os blocos da criatura | 48 e 94 (o lote 2a) | 50 e 149 (o lote 2b, o código) | o código |
| os barris do loot | o doc 08: 6 tipos, 1 em 5 deitado (`08-cidades-e-estradas.md:613-614`) | o código: 11 tipos, 30% deitados (`Arquiteto.java:2525-2530`, `:2589-2590`) | o código; a L1 corrige o doc se mexer no Arquiteto |
| os zumbis do `m0` | o doc 05: 25 zumbis e 26 esqueletos (`05-ferramentas-de-teste.md:1578`) | o `run/saida/m0/contagem.json`: 15 e 27 | só a linha de base do mundo comum; não muda nada |
| o tamanho do jar do Carros | 31,7 MB (`docs/curseforge/01-o-pacote.md:26`) | 37,26 MB no zip 1.0.2; 43,23 MB no jar de 06/11 | o medido; a P0 corrige |
| a página da CurseForge | "Nenhum mob comum" (`02-pagina-e-texto.md:43`); a noite do Fear The Reaper (`:45-47`) | a Alpha com a criatura | a P0 reescreve, com o inglês primeiro |
| o Reel 01 | "nenhuma criatura anda pelas terras" (`docs/video/reel-01-devils-den.md:392`) | a Alpha | é da sessão de vídeo: o integrador avisa, não muda |

---

## 2. A arquitetura

Cada decisão traz a evidência e as alternativas descartadas. Tudo aqui é PROPOSTA sobre os FATOS citados.

### 2.1 A criatura

**Onde mora: um mod novo, `mods/criaturas` (`devilsden_criaturas`), que depende só do núcleo e da Terra.**
- FATO: nenhum mod registra entidade hoje (nenhum `EntityType`, `FabricEntityTypeBuilder` nem `EntityRendererRegistry`) [lev-entidades
  §4.1]. A Terra tem o portão `DevilsDenTerra.ehMundoDevilsDen` (`DevilsDenTerra.java:63-65`). A regra do projeto: os mods conversam pelo
  núcleo e pelas tags, para um sair sem quebrar os outros (`docs/design/02-roteiro-capitulo-1.md:32-41`).
- Sem as Ruínas, o Carros e a decoração: os esconderijos saem da leitura do mundo em jogo (a luz do bloco e do céu, o teto, o chão mole),
  que acha o prédio, o metrô e a caverna sozinha. Nenhuma geração do mundo muda: nenhuma digital.
- **Descartadas:** dentro da Terra ou da Atmosfera (mistura famílias e tira a chance de o mod sair sozinho); a GeckoLib 4.8.4 (MIT,
  CurseForge 388172): seria a 1ª dependência de terceiros do lado do servidor, sem medida de custo, com histórico de animação quebrada
  debaixo de shader (o geckoanimfix), e a variação dela é a mesma (esconder e escalar ossos de um modelo compartilhado) [pesq-mob §6].

**A entidade.**
- `CriaturaDoVirus extends Monster`, na `MobCategory.MONSTER` (FATO: ganha de graça o "há monstros por perto" da cama, a imunidade à chuva
  ácida, que só fere quem não é `Enemy` (`ChuvaAcida.java:62`), e o sumiço no Pacífico). O registro por
  `FabricEntityTypeBuilder.createMob()` (`FabricEntityTypeBuilder.java:124`); o alcance de rastreio de 8 a 10 chunks (o padrão do Fabric, 5,
  esconde a silhueta ao longe [lev-entidades §9]).
- A IA pelos `Goal`s, não pelo `Brain` do Warden: menos código e testável [pesq-mob §3.2].
- A caixa de colisão é independente do desenho: 0,9 de largura (passa num vão de 1 bloco) por 1,25 rastejando e 2,2 de pé, trocada pela
  pose (`refreshDimensions`); o desenho passa da caixa, como as pernas da aranha (FATO: rastejando, o corpo do trailer ocupa 1,97 × 2,55 m
  [lev-criatura §3.1]).
- Não some longe (FATO: o jogo apaga o `Monster` a mais de 128 blocos na hora e a mais de 32 ao acaso, `Mob.java:676-700`): o
  `removeWhenFarAway` falso e a persistência; quem a recolhe é o diretor (o bastidor e o amanhecer). Não entra em barco nem carrinho (o
  `canRide` falso, o molde do Warden, `Warden.java:158-161`); imune a queda, sufocar e espinho; sem coleira; não solta loot nem XP.

**O modelo: a árvore por indivíduo, montada de uma biblioteca de peças.**
- FATO: o projeto já lê `.bbmodel` em tempo de jogo e monta os `ModelPart` (`ModeloDoCarro.java:258-331`), liga e desliga partes por
  instância (`:223-239`) e desenha passadas tingidas (`CarroRenderer.java:199-205`). Os construtores de `ModelPart` e de `Cube` são públicos
  (`ModelPart.java:38`, `:207`); o `HierarchicalModel.root()` pode devolver a árvore da criatura da vez, e o `setupAnim` recebe a entidade
  (`EntityModel.java:24`) [pesq-mob §7.2].
- O corpo de partida é o do Trailer 3 (`lab/video/criatura.py`, só lido: é da sessão de vídeo): 149 blocos fracionários sobre 50 ossos,
  as formas A, B e C (129, 146 e 147 blocos), no pixel do jogador (0,9375/16 m; `PlayerRenderer.java:153-155`). A conversão troca os
  eixos (X = x, Y = 24 − z, Z = y) e põe cada caixa no espaço do osso [lev-criatura §4, §6.2].
- Os nomes dos ossos ficam fixos (`raiz`, `quadril`, `tronco_a`, `tronco_b`, `pescoco_a`, `pescoco_b`, `cabeca`, `mandibula`, as pernas,
  `braco_<encaixe>_<n>`, `mao_<encaixe>`, `broto_1`, `broto_2`): a animação acha o osso pelo nome e pula o que falta em silêncio
  (`KeyframeAnimations.java:19-21`), então uma animação serve a corpos diferentes.
- A árvore se monta no cliente na 1ª vez que a criatura aparece, guardada pela semente (com teto e descarte do mais velho) e refeita no
  F3+T; a busca do osso pelo nome ganha um cache (hoje percorre a árvore inteira a cada osso e quadro, `HierarchicalModel.java:37-41`).
- A pele: 4 a 8 texturas de 128 × 128 feitas por código, quase pretas (sRGB de 18 a 39; a mancha úmida como o tom mais escuro), tingidas
  por passada, no máximo 2 passadas. Nunca uma `DynamicTexture` por indivíduo: cada `ResourceLocation` cria um `RenderType` guardado para
  sempre (`RenderType.java:121-123`, o `Util.memoize`) e uma chamada de desenho a mais [pesq-mob §7.5].
- O custo (FATO, contado em 19/11/2026): 3.096 a 3.528 vértices por passada, ~20 zumbis; com shader, a entidade se desenha de novo na
  sombra. Por isso: o nível de detalhe (os dedos e os caroços abaixo de 1,5 px somem além de 12 a 16 blocos; além de 32, a silhueta de ~40
  caixas, o molde dos `perto_*` do Carros, `CarroRenderer.java:148-153`), as faces de dentro cortadas e a medida antes de fechar o
  orçamento de caixas [pesq-mob §8].
- **Descartadas:** o supermodelo com todas as partes opcionais (a variedade se limita ao que está no arquivo, e a árvore inteira se percorre
  em toda criatura: fica como reserva se a árvore por indivíduo falhar); o "Modded Entity" do Blockbench (exporta modelo fixo, só UV de
  caixa, e compilar no 1.20.1 não foi confirmado [pesq-mob §6]).

**O genoma.** A semente é `splitmix64(uuid.msb ^ uuid.lsb)`, num `LONG` sincronizado (`EntityDataSerializers.java:37`) e no NBT; nunca em
`double` (a lição a-semente-no-double-perde-os-bits). Os genes são conta pura, no lado comum: o servidor usa a caixa, os atributos e a
assinatura; o cliente, o desenho. A assinatura de silhueta (grossa) e a memória por jogador estão em 1.2 e na V2.

**As animações.**
- O rastejar é procedural, no `setupAnim`: o cálculo dos apoios do trailer (`criatura.py:478-498`: a ordem dos 6 apoios, 65% no chão, o
  arco de 3,5 px) portado, ligado ao passo real (`limbSwing`), com o passo do plano 35 (10 px) e 3 a 5 voltas por segundo (FATO: com o
  passo de 8 px, alcançar a corrida do jogador pediria ~12 voltas por segundo, ilegível [lev-criatura §6.4]).
- As ações vêm assadas do Blender (o jogo não tem IK): sair da terra (2,46 s), o enterrar (a mesma ao contrário), o bote (0,96 s), o giro
  da cabeça, o recuar da luz (o atordoado em laço) e as poses de espera, em `AnimationDefinition`; a rotação passa por matriz (o trailer
  está em Euler Y, X, Z nos eixos do corpo; o jogo gira Z, Y, X, `ModelPart.java:153`).
- Sair da terra e o enterrar seguem o Warden (FATO: as poses `EMERGING` e `DIGGING`, a caixa a 1,0 de altura, invulnerável enquanto sai,
  o aviso no pacote de nascer, `Warden.java:126-156`; 134 e 100 ticks, `WardenAi.java:49-50`).
- A `AnimationState` não anda o dobro na passada de sombra dos shaders (`AnimationState.java:40-46`).

**A IA (a caça).** As metas: caçar, rondar fora da vista, a espreita, o bote, recuar da luz, cavar ao amanhecer, escalar (a navegação da
aranha como gene; FATO: o caminho não planeja a subida, `WallClimberNavigation.java:43-60`; a física sobe 0,2 bloco por tick,
`LivingEntity.java:2161-2163`), abrir devagar a porta de madeira e deixá-la aberta, forçar a porta (a partir da 5ª noite, com o
`mobGriefing`; FATO: o `BreakDoorGoal` só quebra madeira e leva ≥ 240 ticks, `BreakDoorGoal.java:10`, `:31-39`; o mundo gerado não tem
porta, o vão é ar, `Arquiteto.java:632-639`), quebrar o vidro, a emboscada parada no teto (cai quando o jogador passa embaixo; andar no
teto não existe na física do jogo e fica fora, Q7).

**O diretor que dosa o terror: um diretor da noite nosso, não o nascer dos biomas.**
- FATO: o nascer do jogo só pergunta "está escuro?" (`Monster.java:89-104`): a criatura nasceria de DIA no metrô, nos cômodos escuros e nas
  cavernas; o teto dos monstros é 70 por área (`MobCategory.java:7`), feito para multidão; o `isNight()` é verdadeiro o dia todo na
  trovoada [lev-entidades §1.3, §2.1].
- O diretor roda no `ServerTickEvents.END_WORLD_TICK` (o molde da `ChuvaAcida` e dos `Eventos` da Atmosfera; o `PhantomSpawner`,
  `PhantomSpawner.java:24-81`), por jogador, com o estado salvo com o mundo (o molde do `EstadoDoClima`, `devilsden_clima.dat`). Ele copia
  as chaves do jogo: o `doMobSpawning`, o Pacífico, nunca a 24 blocos do ponto de nascer do mundo (`NaturalSpawner.java:212-216`), só no
  mundo Devils Den. E ganha a regra `criaturasDaNoite` (o `GameRuleRegistry`), que os roteiros antigos desligam.
- O ritmo segue o diretor de Left 4 Dead e o de Alien: Isolation [pesq-terror §3.1, §3.2]: a intensidade sobe com o dano e o susto e
  decai; no pico (3 a 5 s), a criatura vai ao bastidor (90 a 180 s); o diretor sabe onde o jogador está e só "aponta a região"; a
  criatura só sabe o que vê e ouve. O orçamento por noite e a escalada estão em 1.2 (o padrão) e na tabela dos números abaixo.
- O aviso vem antes do golpe: ≥ 5 s de pista (o som da camada longe; o vento caindo 6 a 12 dB pelo `Medo` do núcleo) antes de ela chegar
  a < 16 blocos; nunca nasce à vista nem a < 16; sai do chão em 3 a 7 s, sem tomar dano.
- **Descartado:** o `BiomeModifications.addSpawn` (pouco código, mas a frequência só se ajusta por peso e sorte, e nasce de dia no escuro).

**O atordoamento no lugar da morte.**
- FATO: qualquer caminho que leve a vida a 0 mata (o `baseTick` chama o `tickDeath`, `LivingEntity.java:415-416`); o
  `checkTotemDeathProtection` é privado (`:1206`). O piso vai no `setHealth` (`:1048-1050`), o pedido de atordoado no `actuallyHurt`
  (`:1601-1620`), e o `isImmobile` (`:1924-1926`) desliga o `serverAiStep` (`:2505-2513`; ele é `final` no `Mob`, `Mob.java:703`). O
  `/kill` e o vazio continuam removendo (o `BYPASSES_INVULNERABILITY`) [pesq-mob §4.6].
- Os degraus [pesq-terror §6]: a luz na mão (1 a 2 s, sem dano), o dano acumulado (4 a 8 s), o dano grande (15 a 30 s e se enterra), o
  fogo e o calor (foge e some 45 a 120 s; −25% a cada repetição na mesma noite; mínimo 20 s), o sol (se enterra até a noite seguinte). A
  mesma causa não atordoa de novo por 8 a 15 s (contra o isqueiro em série). A vida é a barra do atordoamento.
- **Descartado como caminho principal:** o `ServerLivingEntityEvents.ALLOW_DEATH` (quem cancela a morte tem de devolver a vida, senão ela
  morre no tick seguinte; fica como cinto de segurança).

**As fraquezas.**
- O fogo: o dano do tipo `IS_FIRE` × 3 a 5 e o atordoado longo; a crosta do queimado fica na criatura (uma marca no `BYTE`).
- O calor: a fogueira acesa, o fogo, a lava, o magma e o fogo verde ganham custo alto no caminho (`setPathfindingMalus`; o Warden faz o
  contrário, `Warden.java:120-123`) e a fazem recuar num raio de 4 a 6 blocos. Da 5ª noite, ela pode apagar a tocha e a fogueira no
  caminho, com o som antes (1.2).
- O sol: a nossa checagem ao amanhecer, sem o sorteio do `Mob.isSunBurnTick` (`Mob.java:1390-1401`) e sem a exceção da chuva.
- A luz: a luz de bloco ≥ 8 (`getBrightness(LightLayer.BLOCK, pos)`) impede o nascer e a faz evitar o lugar; o item de luz na mão do
  jogador, lido no servidor (`Block.byItem` → `getLightEmission`, `Block.java:124`, `BlockBehaviour.java:513`), a ≤ 8 blocos e olhando
  para ela, a faz recuar. FATO: a tocha na mão não acende o mundo no jogo puro; o LambDynamicLights é só visual e o servidor não o vê
  [pesq-pacote §3].

**O sumiço ao amanhecer.** De 23.000 (a neblina da manhã já cheia, `NeblinaDaManha.java:16-19`) a 23.459, todas cavam (3 a 6 s) e saem do
mundo. Nada fica no save: a contagem viva ao meio-dia depois de 3 noites é 0.

**Os sons dela.** Na V6: as 3 camadas pela distância, a voz por genoma, os passos com os sons do jogo por referência, a categoria Hostis
(`Monster.java:36-38`), as legendas vagas. O eco vem da S1 sozinho (o som tem posição).

**O dormir desligado.** O `EntitySleepEvents.ALLOW_SLEEPING` (`EntitySleepEvents.java:64`) devolve um problema, com a nossa mensagem (o jogo
não tem texto para o `OTHER_PROBLEM`, `Player.java:2127-2133`). FATO: o ponto já foi marcado antes (`ServerPlayer.java:877`); o padrão é
deixá-lo (Q19). O phantom continua cortado (`SemMobsComunsMixin.java:25`). O `playersSleepingPercentage` acima de 100 foi descartado (o
jogador deitaria e só não pularia a noite).

**O modo pacífico.** O jogo apaga todo `Monster` no Pacífico: nada nasce; o diretor toca só os sinais de som (Q18).

**Os números PROPOSTOS e o jeito de MEDIR cada um** (o medido no jogo vale sobre a lista, [[medido-no-jogo-vale]]):

| o número | a faixa de partida | a fonte da faixa | sem o jogo (JUnit) | no jogo |
|---|---|---|---|---|
| a janela | nada antes de 13.000; nenhuma caçada nova depois de 22.500; todas cavam de 23.000 a 23.459 | a noite de 12.541 a 23.459 (`Level.java:582-587`, `DimensionType.java:139-143`) | a `JanelaDaNoite` nas bordas | o CSV da noite: nenhum nascimento fora |
| a 1ª pista | 30 a 90 s depois do anoitecer (N1-N2: 60 a 150 s) | [pesq-terror §4 #2] | 1.000 noites do diretor | o CSV: o tempo até o 1º sinal |
| os sinais | 4 a 8 por noite, um a cada 45 a 120 s; ≤ 1 alarme falso a cada 2 a 3 min | #3 | idem | o CSV |
| os vultos | 1 a 3 por noite, a 24 a 64 blocos, visíveis 2 a 8 s | #4 | idem | o CSV e a captura |
| as caçadas | o padrão da 1.2 (N1 ~50% curta; N2 ~70%; N3+ 1; N5+ 2 em 20 a 30%) | #5, ajustado | idem | o CSV de 3 noites × 3 lugares |
| a perseguição | 20 a 60 s, teto 90; perde o jogador sem vê-lo por 6 a 12 s a ≥ 20 a 32 blocos | #7 | idem | o CSV |
| o bastidor | 90 a 180 s | #8 | idem | o CSV |
| o aviso | ≥ 5 s de pista antes de < 16 blocos | #6 | idem | o CSV (o 1º sinal perto contra o contato) |
| a velocidade | caçada 5,0 a 5,8 blocos/s (o atributo × modificador ≈ 0,34 a 0,365); o bote 7 a 7,5 por 1 a 1,5 s; −30 a −50% na luz; a escalada 2 a 3 | blocos/s ≈ 43,2 × s² (`Mob.java:500-503`, `LivingEntity.java:2546`) [pesq-terror §1.4] | a conta | o GameTest (a distância em 5 s); a captura |
| as ativas | 1 caçando; +1 espreitando da N5; 2 caçando da N8, nunca as duas a < 24 blocos | #10 | 1.000 noites | o `/dd criatura contar` |
| o nascer | 24 a 64 blocos, fora do cone de visão, luz de bloco 0, de preferência no chão mole ou no escuro de uma estrutura; nunca a < 16 | #11 | idem | o CSV (a distância e a luz de cada nascimento) |
| o golpe | 3 a 6 de dano, 1 a cada 1 a 1,5 s; 4 a 7 golpes matam sem armadura | #13; a armadura de ferro tira ~45% de um golpe de 6 a 8 [pesq-loot §4.5] | — | o GameTest (com e sem armadura) |
| as portas | da N5, a de madeira cede em 8 a 15 s, depois do som; o vidro em 1 a 2 s; nunca os blocos duros nem o que o mundo gerou | #14 | — | o GameTest |
| o atordoado | os degraus acima | [pesq-terror §6] | a máquina de estados | o GameTest e a captura |
| a imunidade | 8 a 15 s pela mesma causa | idem | idem | o GameTest |
| a luz e o calor | evita a luz de bloco ≥ 8; recua da luz na mão a ≤ 8 blocos e guarda 4 a 6; o calor num raio de 4 a 6 | #16, #17 | — | o GameTest |
| a graça | 20 a 40 s sem caçada depois de renascer; a noite seguinte a uma morte um nível abaixo | #20 | 1.000 noites | o CSV |
| o custo do servidor | o tempo do tique com 5 criaturas numa metrópole de noite, anotado contra o sem criatura | — | — | a medida com a máquina sozinha |
| o FPS | o tempo do quadro com 5, 10 e 20 criaturas na vitrine, sem e com o Sodium e o Iris | [pesq-mob §8] | — | o `medir_fps` da E1 |
| a variedade | nenhum traço em 100% dos indivíduos (cada um entre 5 e 80%); ≥ 10^6 classes grossas pelo produto dos eixos; nenhuma assinatura repetida para o mesmo jogador | [lev-processo §4.3]; [pesq-mob §7.4] | 10.000 genomas | a prancha de 48 criaturas e a de 100 silhuetas |

### 2.2 O loot

**O fim dos baús.**
- FATO: só a `Construcao` põe contêiner do jogo no mundo (`Blocks.CHEST` e `Blocks.BARREL`, `Construcao.java:433-436`; a tabela em `:350`), e
  o `Mobiliar` troca cada um pelo móvel guardado no mesmo passo da geração (`Mobiliar.java:248-280`). O baú ainda sobra: na exceção do
  loop (`Mobiliar.java:145-147`), no `setBlock` que falha depois de tirar a ficha (sobra o baú VAZIO), nos chunks de antes de 16/10/2026 e
  num jogo sem a decoração. O baú bônus (a opção do mundo) põe um baú com madeira do jogo (`MinecraftServer.java:446-456`). O baú se faz com
  8 tábuas mortas (a tag `#minecraft:planks`) [lev-loot §1, §5, §6].
- **O caminho:**
  1. o baú da `Construcao` fica como o marcador que a decoração lê (é o contrato de hoje entre as Ruínas e a decoração: o `Guardados` lê as
     peças do baú, `Guardados.java:42`, `:52`);
  2. a **rede de segurança** no fim do `Mobiliar` de cada chunk: os blocos com ficha do chunk (`ChunkAccess.getBlockEntitiesPos()`,
     `ChunkAccess.java:153-157`, FATO) e todo baú, barril ou baú com armadilha que sobrar vira o gaveteiro (o tambor, se era barril), com
     a gravação inteira (o `paraOGuardado`); roda mesmo depois de uma exceção no loop;
  3. as receitas do baú, do barril e do baú com armadilha, e os avanços do livro, saem por JSON com o `fabric:load_conditions` falso, na
     Terra (FATO: a Fabric API 0.92 tira o JSON cuja condição falha, `JsonDataLoaderMixin.java:58-63`; um falso seguro é o `fabric:not` do
     `any_mod_loaded` de `minecraft`); o jogador guarda as coisas nos 19 guardados postos à mão, que já viram o baú dele
     (`BlocoGuardado.java:40-56`) (Q35);
  4. o baú bônus vira `minecraft:no_op` (`data/minecraft/worldgen/configured_feature/bonus_chest.json`; `Feature.java:58`), na Terra (Q41);
  5. **a prova é o censo do mundo**: 0 baús, barris e baús com armadilha num mundo novo, numa amostra que, pela regra de antes, tinha baús
     (o `/dd baus` conta os do desenho); sem isso, o zero não prova nada (a lição um-zero-na-medida-e-defeito).
- **Descartado como caminho principal:** tirar o baú na fonte (a `Construcao` pôr o móvel). Muda o contrato entre dois mods e a digital da
  decoração (a lição quem-le-o-desenho-muda-junto) e pede tornar pública a `Construcao.semente`. Fica como o plano B se o censo achar o
  que a rede não consegue trocar.

**Os móveis que guardam.**
- FATO: 19 móveis têm inventário (`Mobilia.java:379-381` e os conjuntos das frentes), todos com 27 lugares (`GuardadoBlockEntity.java:29`)
  e o som do barril (`:33`, `:38`); os que o `Interiores` põe nascem vazios (`Mobiliar.java:603`, `:357`; `InterioresDaBase.java:986`;
  `InterioresDoMetro.java:235`): a base militar, a indústria e o metrô não têm loot; o guardado com loot fica sempre fechado
  (`Guardados.java:105`), e o ABERTO desenhado é o vazio (`Mobilia.java:470`) [lev-loot §2].
- **Quais:** todos os que "teoricamente conseguem guardar" (`:74-75`): os 19 de hoje e a lista do [lev-loot §2.2 a §2.4] (as estantes, as
  prateleiras, as gôndolas, os expositores, as mesas com gaveta, a gaveta no chão, as caixas de arquivo, os armários sem contêiner, os
  carrinhos, as caixas de papelão, o cesto de roupa, as lixeiras, a mochila, o objeto perdido; as malas e as bolsas do Carros; nas Ruínas,
  a caixa militar fechada e a porta fechada do contêiner).
- **Como abrem:** dois jeitos. O **guardado** (a tela do inventário, como hoje) para os armários, os gaveteiros, os guarda-roupas, as
  geladeiras, os cofres e as estantes grandes, com o tamanho pelo móvel: 5 (`HopperMenu`), 9 (`DispenserMenu`), 18 ou 27 (`ChestMenu`),
  todos já no cliente [pesq-loot §2.4]. O **vasculhar** para os pequenos e os numerosos: o clique solta de 1 a 3 itens uma vez e a peça
  passa à forma aberta, se o desenho a tem (a mochila 6 e 7, a mala e as bolsas FORMA 2); senão, a marca fica num anexo do chunk
  (`AttachmentRegistry.createPersistent`, experimental na 0.92.12, seguro enquanto o pack ficar nela) [pesq-loot §3.5].
- **Quantos:** o loot nos que nascem FECHADOS (INTEIRO ou GASTO), com a chance por móvel de 20 a 35% (Q34), menos no prédio destruído; 15%
  saqueados como hoje (`Construcao.java:65`); o aberto, o tombado, o arrombado e o quebrado vazios. O sorteio do loot dos móveis do
  `Interiores` usa um sal próprio pela posição, sem andar o sorteio do cômodo (a lição o-sorteio-do-predio-e-um-so): nenhuma digital muda.
- **Descartados:** o Lootr (MIT, só converte os contêineres do jogo, que o pedido tira; seria a 1ª dependência de servidor [pesq-loot
  §2.6]); a busca cronometrada (Q37); todo móvel como bloco com ficha (o mercado com dezenas de gôndolas: o "vasculhar" sem ficha resolve).

**Os veículos.**
- FATO: 142 tipos, todos um bloco do meio com a ficha e os pedaços invisíveis; nenhum bloco do Carros tem `use`; quebrar um pedaço quebra o
  veículo sem soltar nada; a ficha vai inteira ao cliente (`CarroBlockEntity.java:206-207`) e não guarda a semente (`:214-217`); a ficha
  nasce só no `Estacionar` (`:414`, `:424`, `:787`, `:789`); o pedaço acha o meio (`ParteDoCarro.java:84`); o perfil dá a traseira (o z
  maior, `TipoDeCarro.java:1471-1490`) [lev-loot §3].
- **O caminho:** o `use` no bloco do meio e nos pedaços; o lado do clique, no sistema do veículo, escolhe o compartimento (trás: o
  porta-malas, a caçamba, o baú, a rampa; frente e lado: a cabine e o porta-luvas); o inventário numa etiqueta que o `getUpdateTag` não
  manda; a tabela e a semente gravadas onde a ficha nasce, com um sal próprio; ao abrir o porta-malas, a ficha passa à porta aberta 2 (o
  sinal de "já vasculhado", sem animação); quebrar derrama o que tem; o avião por seção (o porão e o bagageiro nos tonéis, a cozinha de
  bordo na cauda, a cabine no nariz); os miúdos (a mala, as bolsas, a caixa de isopor, o carrinho de bordo, o estojo) "vasculham".

**As tabelas.**
- O papel do móvel (COMIDA, ROUPA, ARMA, GERAL, REMÉDIO) × o nível do lugar (T0 casa; T1 comércio e serviço; T2 saúde e resgate; T3
  delegacia, presídio e os veículos da polícia; T4 a base militar e os veículos militares), em `devilsden_ruinas:chests/<papel>_<nivel>`;
  as dos veículos por tipo e compartimento; a da carga (um tipo só: o achado raro) [pesq-loot §4.6, §5.5].
- Os itens da Alpha: a comida do jogo, as espadas (madeira, pedra, ferro), as armaduras (couro, malha, ferro) e o escudo; sempre gastas (o
  `set_damage` de 0,15 a 0,65 da durabilidade que sobra, `SetItemDamageFunction.java:39-49`); o encantado raro só com a lista (FATO: o
  `enchant_randomly` sem lista dá a Maldição do Vínculo e o Remendo, `EnchantRandomlyFunction.java:47-67`); nenhuma tabela com mais pilhas
  que o menor contêiner que a usa (FATO: o resto some com o aviso "Tried to over-fill a container", `LootTable.java:141-145`).
- As faixas de partida (o medido vale): a comida em pontos (fome + saturação) por móvel, de ~1,5 (o resto da casa) a ~22 (o mercado); a
  arma e a armadura de 6% (a bancada) a 40% (o paiol); os veículos vazios de 55 a 85% [pesq-loot §4.7, §5.5].
- O formato da 1.20.1 (`functions`, `conditions`, a pasta `loot_tables`): a página do wiki mostra o da 26.x, e o erro só aparece ao
  carregar os dados [pesq-loot §2.2].

**A raridade e o equilíbrio com a criatura.**
- FATO: andar não gasta fome; correr gasta 0,1 de exaustão por metro e curar 6 por ponto de vida (`FoodData.java:46-59`); só se corre com a
  fome acima de 6. A conta do agente: um dia típico de 20 min com luta gasta ~50 pontos, ~4,5 pães [pesq-loot §4.2]. A comida é o fôlego da
  fuga e o remédio da noite; a armadura economiza comida.
- A meta: um dia de busca (~20 móveis) numa área nova acha ~1,5 × o gasto típico (~75 pontos). A pressão vem do tempo, da distância e da
  noite, não da falta absoluta. O gasto real por noite se mede nas noites medidas (a fome no CSV) e na noite do dono.
- O fogo contra a criatura não vem do loot (o padrão estrito): a tocha (graveto e carvão vegetal do tronco morto), a fogueira e o forno
  (a rocha destruída) saem do mundo; a pederneira e a lanterna, do ferro derretido (1.3).

**Os saqueados.** O saqueado de hoje (15%) fica; o aberto é o vazio; o veículo de porta aberta ou faltando, +30 pontos de vazio; o destroço e
o queimado (os aviões caídos, as carcaças), de 90 a 95% vazios; o veículo de serviço na base dele (a viatura na delegacia), cheio do tipo.

### 2.3 O som

**O eco: o Sound Physics Remastered, pelo manifesto, com o preset nosso.**
- FATO da web [pesq-som §3]: Fabric 1.20.1 até o 1.5.1 (alpha, 25/09/2025; arquivo 7032237) e o 1.4.10 (beta; 6352921), CurseForge 535489,
  GPL-3.0. Dá a reverberação EAX, o abafado atrás dos blocos e a absorção do ar a todo som que tem posição (os passos, a criatura, os
  blocos), lançando 32 raios com 4 rebatidas quando o som começa. A refletividade sai do SoundType (STONE 1,5; METAL 1,25; GLASS 0,75;
  WOOD 0,4; WOOL 0,1; o resto 0,5), da tag ou do id. Pula os ids `ambient.*` e o som na origem; processa as nossas rajadas e o tremor (eles
  tocam na posição do jogador: dentro de casa, a rajada ganharia o eco da sala).
- FATO do jogo: o 1.20.1 não usa o EFX do OpenAL (0 ocorrências de `EXTEfx`), só a atenuação linear (`Channel.java:113-118`) [lev-som §6].
- **O preset:** o `reverb_gain` 1,0 ("padrão"; o "sutil" 0,7 e o "catedral" 1,4 para o dono ouvir, Q43); as linhas por tag dos materiais
  nossos (`#devilsden_nucleo:som/*`); a rajada em 0 no `sound_rates` até a S2 tocá-la na abertura; os fundos novos com o prefixo `ambient.`.
- **Descartados:** o eco nosso por um mixin no áudio (o EFX do LWJGL: frágil, longo, e brigaria com qualquer mod de som); as variantes "com
  eco" já mixadas (não cobrem os passos nem os blocos); o Dynamic Surroundings (parado no 1.20.1, traz a natureza). O Sound Physics
  Perfected (MIT) é o plano B se a medida do custo reprovar.

**O vento que não se repete: um motor nosso, no cliente da Atmosfera.**
- FATO: o vento é um arquivo de 12 s no laço automático do bioma: sorteado uma vez (`AbstractSoundInstance.java:54`) e repetido sem fim
  (`SoundEngine.java:385`), ~300 vezes por hora, no volume cheio também dentro de casa (`BiomeAmbientSoundsHandler.java:116-146`); o laço
  manual sorteia outro arquivo a cada volta (`SoundEngine.java:262-263`); a instância "tickable" muda o tom e o volume a cada tique
  (`:226-246`); o streaming tem no máximo 8 canais (`Library.java:88-92`); o `Ceu` já mede o "ao ar livre" e a distância até o céu aberto
  (`Ceu.java:93`, `:136-150`) [lev-som §1.4; pesq-som §2].
- **O desenho** [pesq-som §5.2]: a cama em segmentos sorteados com cruzamento (sem repetir os últimos 4); a cama de dentro, abafada, pela
  exposição; o assobio em laços de durações primas (31, 37, 43 s: só se realinham a cada ~13,7 h) com o tom e o volume por ruído suave; as
  rajadas por sorteio de Poisson, com posição, na direção do vento ou na abertura; a altura, o bioma, a tempestade e a noite; o pico de 4
  canais de streaming. Tudo é ruído: sai do `lab/gera_sons.py`, como o vento de hoje, que o Reel 01 aprovou.
- **Descartado:** o AmbientSounds (o motor padrão traz pássaros e insetos, contra "nenhum mob, nem animal"; 53 MB; pede o CreativeCore; a
  licença diverge entre os sites) [pesq-som §4.1].

**O som de cada material.**
- FATO: a decoração só tem WOOD (85) e METAL (197), e o som sai da ferramenta declarada no gerador, não do material
  (`BlocosDaDecoracao.java:38-40`; `BlocosDaDecoracaoTest.java:52-53` amarra os dois); pela estimativa do volume dos modelos, 154 dos 282
  móveis soam errado; o METAL do jogo é o passo de pedra no tom 1,5 (`SoundType.java:29-31`); o 1.20.1 tem 103 SoundTypes, o construtor é
  público (`:652`) e o `getSoundType(BlockState)` pode mudar por estado (`Block.java:461-462`) [lev-som §2; pesq-som §7].
- **O caminho:** o `Material` no núcleo (o enum da tabela da pesquisa-som §7.5) → o SoundType; primeiro os do jogo (NETHERITE_BLOCK para o
  aço pesado, COPPER para a chapa, CHAIN para a grade, LANTERN para o metal miúdo, WOOL para o tecido, DECORATED_POT para a louça, GLASS,
  BAMBOO_WOOD para a madeira leve, NETHER_WOOD para a velha, DEEPSLATE e TUFF para a pedra); os nossos (o plástico, o papel, a borracha, o
  saco) feitos com os eventos do jogo em outro tom e volume, sem arquivo novo e sem licença a resolver; a gravação orgânica deles (CC0 ou
  o ElevenLabs pago) fica para depois. A ferramenta e a dureza não mudam.
- O material de cada móvel sai da conta das caixas dos modelos (o método do [lev-som §2.3]), com a lista das dúvidas para o dono (Q45). As
  camadas finas (a papelada, os cacos, o lixo) entram na tag `combination_step_sound_blocks` (FATO: hoje soa o piso debaixo,
  `Entity.java:1042-1045`, `Player.java:1586-1603`). O abrir e o fechar por material usam os eventos do jogo (`IRON_DOOR_OPEN`,
  `WOODEN_TRAPDOOR_OPEN`, `BUNDLE_INSERT`, `CHISELED_BOOKSHELF_INSERT` [pesq-som §7.4]).

**As fontes legais.** A síntese nossa para o ruído; o CC0 (o freesound filtrado, o OpenGameArt conferido um a um) baixado pelo dono; o
ElevenLabs só no plano pago (FATO: os termos de 09/10/2026, §1(c): o gratuito é só não comercial [pesq-som §6]); o Sonniss com risco (proíbe
distribuir os sons "como efeitos", e o .ogg sai do jar); os sons do jogo só por referência ao evento, nunca o arquivo. Um arquivo de créditos
dos sons viaja com o mod: cada .ogg com a origem, o autor, a licença e a data. A música "GHOSTEMANE - BONESAW" do zip do trailer nunca entra.

### 2.4 Os gráficos

**O Sodium e o Iris.** FATO [pesq-shaders §2.1; lev-cliente §4.1]: o Sodium `mc1.20.1-0.5.13` (CurseForge 394468/6260639; PolyForm
Shield 1.0.0 no ramo da 0.5) e o Iris `1.7.6+1.20.1` (455508/6258195; LGPL-3.0), os últimos do 1.20.1 (03/03/2025). A 0.5.13 conserta o
BE desenhado do avesso (o nosso carro desenha com a escala −1, `CarroRenderer.java:125`) e a cor dos fluidos de mod (as nossas águas
tingidas). Sempre pelo manifesto, nunca o jar no zip. **Fora:** o Indium (nenhum mod nosso usa a Fabric Rendering API,
`ModelosDosTrilhos.java:61-66`) e o Sodium Extra (deixa o jogador desligar a neblina do terror).

**O conserto da guarda.** FATO (lido nesta sessão): a `GuardaDoQuadro` marca o BE no primeiro pedido do quadro (`DESENHADOS.add`,
`GuardaDoQuadro.java:48`) e só limpa no `START` (`:39-42`). O Iris desenha a sombra antes do `renderSky`, e o `renderSky` vem antes do
`setupRender` (`LevelRenderer.java:1132`, `:1136`): a sombra marca a cancela, o fio e o avião, e a passada principal os recusa. **O
conserto:** limpar o conjunto também no `AFTER_SETUP` (que roda no fim de cada `setupRender`, o da sombra e o principal), uma linha, sem
dependência [lev-cliente §4.2]; se a rodada mostrar que não basta, a alternativa é o `IrisApi.getInstance().isRenderingShadowPass()`
numa classe-ponte [pesq-shaders §2.4]. A prova é a rodada com a sombra dos BEs ligada.

**O shader de partida e a licença: o Photon no commit `b7a37418`.**
- FATO: o Photon foi MIT até o `b7a37418` (08/01/2025) e trocou para uma licença própria no `2f54e66b` (10/01/2025), que pede permissão
  escrita para a CurseForge. Em `b7a37418` ele já tem os perfis low/medium/high/ultra, a sombra dos BEs só no ultra, o upscaling temporal
  para a máquina fraca e o conserto para o Iris 1.7 [pesq-shaders §3, §4.1].
- **Plano B:** o MakeUp Ultra Fast (LGPL-3.0) nos degraus de baixo, se o Photon pesar demais na 680M; **plano C:** o Super Duper Vanilla
  (a licença FlameRender, 5 perfis).
- **Descartados:** o Complementary (o derivado pede "código novo significativo escrito por humano", §1.3f, e no modpack só entra o
  original pelo sistema da plataforma, §1.2d); o BSL, o Solas, o Bliss, o Sildur's e o Nostalgia (todos os direitos reservados); o Photon
  atual (a licença nova).

**O "Devils Den Shaders": o que muda no visual pós-apocalíptico.**
1. A Atmosfera debaixo do shader: quando o `fogEnd` for bem menor que o alcance, a neblina linear do jogo por cima, pelos uniforms
   `fogStart`, `fogEnd` e `fogColor` (FATO: o Iris os passa do `RenderSystem`, `FogUniforms.java`; os pacotes prontos lidos não usam a
   neblina do jogo). Assim a manhã a 40 blocos, a poeira a 18, a areia a 9 e as cinzas a 2,5 (`Ceu.java:44-47`) seguem, e elas são
   jogabilidade. O céu fechado dos raios secos pelo `skyColor`.
2. A noite do terror: a lua fraca, a luz mínima do céu baixa, a luz da mão (`heldBlockLightValue`); a referência é a noite que o dono aprovou
   nos vídeos (a lição a-noite-de-mentira-pede-profundidade: a luz cai com a distância, o fundo quase preto); escuro demais vira injogável
   (Q25).
3. A cor: cinza e poeira, dessaturada e quente (Q51); a névoa de cinza no horizonte; a chuva ácida com a textura que já existe.
4. Os nossos blocos e a criatura: o `block.properties` gerado dos registros dos mods (o metal reflete, o vidro sujo é vidro, as águas
   contaminada e radioativa são água), o `entity.properties` da criatura, o `item.properties` da tocha e da lanterna.
5. O custo: `shadowBlockEntities=false` em todos os perfis (a sombra dos veículos dobraria o desenho deles); sem os programas do Nether.
6. Os perfis em português: `profile.BAIXO`, `MEDIO`, `ALTO`, `ULTRA` e o `shaders/lang/pt_br.lang`; o `LICENSE` MIT do Photon e um
   `CREDITOS.txt` com o commit de origem.

**Os degraus e o menu "Qualidade gráfica"** (o mod `devilsden_graficos`, só cliente; os valores são de partida e a medida na 680M acerta):

| | Mínimo | Baixo | Médio | Alto | Ultra |
|---|---|---|---|---|---|
| o shader | desligado (só o Sodium) | BAIXO (sem sombra, upscaling) | MEDIO | ALTO | ULTRA |
| a distância de desenho (chunks) | 6 | 8 | 10 | 12 | 16 |
| a distância de simulação e a das entidades | **fixas em todos** (Q49) | | | | |
| os gráficos / as partículas / as nuvens | FAST / mínimas / não | FANCY / reduzidas / rápidas | FANCY / todas / rápidas | FANCY / todas / detalhadas | idem |
| as sombras das entidades / a suavização do bioma | não / 0 | não / 1 | sim / 2 | sim / 2 | sim / 3 |
| o Sodium: a chuva / as folhas / a vinheta | FAST / FAST / não | FANCY / FAST / sim | FANCY / FANCY / sim | idem | idem |
| os veículos / os aviões / os fios (blocos; pelo `Desenho` do núcleo) | 64 / 128 / 64 | 96 / 160 / 96 | 128 / 256 / 128 | 128 / 256 / 128 | 160 / 256 / 256 |

- O botão "Qualidade gráfica..." entra na tela de opções pelo `ScreenEvents.AFTER_INIT` e o `Screens.getButtons` (Fabric API 0.92.12, sem
  mixin); a tela com os 5 degraus, o atual marcado ("Personalizado" se o jogador mexeu), o FPS do momento, "Mais opções de vídeo" (a tela
  do Sodium, `SodiumOptionsGUI.createScreen`) e "Ajustes finos do shader" (`IrisApi.openMainIrisScreenObj`).
- A primeira abertura, como um jogo da Steam: a tela "Escolha a qualidade gráfica" com a sugestão pela placa (`GlUtil.getRenderer()`; a
  integrada sugere Baixo, a dedicada Alto; o texto da 680M a medir); até a escolha, sem shader (Q47).
- O aplicar: as opções do jogo (FATO: o `graphicsMode().set` não chama o `allChanged()`, `Options.java:182-195`: chamar à mão; o mipmap
  não muda), o Sodium por uma ponte (código interno: `SodiumClientMod.options()`), o Iris pela API pública (`setShadersEnabledAndApply`,
  e as opções do perfil escritas no `DevilsDenShaders.zip.txt`) e o nome do pacote pelo código interno numa ponte; tudo só quando o mod
  está carregado (`FabricLoader.isModLoaded`), para o jogo abrir sem eles. O Iris 1.7.6 e o Sodium 0.5.13 são os últimos do 1.20.1: o
  código interno não muda debaixo de nós.
- **A entrega do shader (Q48):** o `DevilsDenShaders.zip` dentro do jar do `devilsden_graficos`, copiado para `shaderpacks/` se faltar, com o
  nome fixo; o `iris.properties` aponta para ele. FATO: o Iris cai sem shader, em silêncio, se o nome do pacote sumir [pesq-shaders §5.2].
  A alternativa é o projeto próprio na CurseForge (a classe Shaders, pelo manifesto), que pede outra fila de moderação.

**Os conflitos com a nossa atmosfera** (FATO pelo código; o efeito na tela a provar) [pesq-shaders §2.3]: os nossos 3 mixins de cliente são
`@Inject` e não colidem com os `@Redirect` do Sodium nem com os mixins do Iris (não se espera crash); o corte por neblina do Sodium lê a
nossa neblina (ganho de FPS sem shader) e o Iris o desliga com o pacote ligado; a ordem entre o nosso `@Inject` RETURN e o TAIL do Iris no
`setupColor` não é definida (efeito pequeno); o tremor passa para a model-view com o shader (a medir); a tecla K do Iris liga e desliga o
shader no meio da noite; cada troca de perfil recompila (o jogo trava alguns segundos).

**O FPS.** FATO: nunca foi medido; cada veículo custa de 2 a 4 desenhos por quadro, até 128 blocos (o avião, 256), sem nível de detalhe
(`CarroRenderer.java:56-57`, `:205-230`), e a sombra os dobraria [lev-cliente §3.4, §5.3]. A medida vem antes de qualquer escolha (a G0): o
jogo sem nada, com o Sodium, com o Iris em cada perfil, em 3 cenas fixas (o ermo ao meio-dia; uma avenida da metrópole com veículos; a noite
com a tempestade), a mediana, o p95 e o 1% mais lento. O ImmediatelyFast e os outros só se a medida provar o ganho sem defeito na foto, um por
vez (Q52).

### 2.5 A Alpha publicada

- **O pacote:**
  - os nossos mods num projeto de mod só na CurseForge, "Devils Den": um jar com os 8 módulos dentro (o núcleo, a Terra, a Atmosfera, as
    Ruínas, o Carros, a decoração, as criaturas e os gráficos) pelo `include` do Loom, licença ARR, a versão 0.2.0+1.20.1 (Q58). FATO: o
    pack é recusado com mod de fora da CurseForge em `overrides/mods` (o artigo 9000197908 da CurseForge), e os nossos são ARR, sem a lista
    aprovada [pesq-pacote §1.2];
  - o arquivo do pack 1.1.0-alpha, "Devils Den Alpha 1.1", do tipo Release (FATO: só o Release aparece no app para todos, artigo
    9000197241) (Q59);
  - o manifesto sai do export do app (Share Profile → Export), nunca à mão (a regra da moderação);
  - os overrides só com `config/yosbr/...`: o `options.txt` com `version:3465` (FATO: a versão de dados do 1.20.1, `SharedConstants.java:18`;
    sem ela o conversor roda desde a versão 0), o `iris.properties` e as configs do Sound Physics. O YOSBR só copia o que falta: a escolha do
    jogador não é atropelada numa atualização.
- **As dependências** (FATO, conferidas em 19/11/2026 [pesq-pacote §3]; conferir de novo na montagem):

| projeto | CurseForge (projeto / arquivo) | licença | lado |
|---|---|---|---|
| Fabric API 0.92.12+1.20.1 | 306612 / **8784061** | Apache-2.0 (a conferir na ficha) | os dois |
| Sodium 0.5.13 | 394468 / 6260639 | PolyForm Shield 1.0.0 | cliente |
| Iris 1.7.6 | 455508 / 6258195 | LGPL-3.0 | cliente |
| Sound Physics Remastered 1.5.1 (ou 1.4.10) | 535489 / 7032237 (ou 6352921) | GPL-3.0 | cliente (servidor opcional) |
| YOSBR 0.1.2 | 374274 / 4581910 | LGPL-3.0 | cliente |
| Devils Den (os nossos 8 módulos) | a criar (Q58) | ARR | os dois |
| o "Devils Den Shaders" (o fork do Photon `b7a37418`) | dentro do `devilsden_graficos` (Q48) | MIT (o `LICENSE` original dentro) | cliente |

- **A instalação limpa** (o roteiro do [lev-cliente §7.2], adaptado): o zip importado numa instância NOVA do app da CurseForge (o dono clica
  o "Import", ~2 min, Q61; nunca a instância do outro pack nem a memória global do app); a memória da instância em 4, 6 e 8 GB, para a RAM
  recomendada com número; o log (os mods, nenhum erro de mixin, "142 modelos de carro lidos"); um mundo novo; o `/tp` a uma metrópole; o
  `/clima evento`; o F3 e o F3+L; uma noite com a criatura; o loot; os degraus; e o export do perfil como o gabarito do manifesto.
- **O servidor dedicado:** um `runServer` de fumaça com o pack (os nossos módulos e a Fabric API): sobe, a criatura nasce, o loot abre (Q62).
- **A versão e o changelog:** em inglês e em português; "comece um mundo novo" (o loot e a criatura valem nos chunks novos).
- **O envio:** só com o sim do dono, na hora ([[pedido-alpha-jogavel]]). Duas filas por versão: o projeto de mod primeiro (o pack só aceita
  arquivo aprovado), depois o pack. A página com o inglês primeiro (o nome em inglês; o resumo e a descrição com o inglês antes), sem as
  frases que ficaram falsas, com os créditos (o Photon, o Sound Physics, os sons) e o aviso do Linux com o JACK (o Sound Physics cai; o
  contorno `ALSOFT_DRIVERS=pulse`). FATO: a moderação revisa ~2.000 projetos novos por semana, sem prazo documentado [pesq-pacote §5].

---

## 3. As frentes

O pedido de cada frente é o **3.0 (o comum) seguido do bloco dela**. O integrador troca `<HASH>` pelo hash do main do dia e diz as
travas de família livres. O molde é a 3.0 do plano da rota nova (`plano.md:358-450`), adaptada à Alpha pelo [lev-processo §2].

### 3.0 O pedido comum da Alpha (o integrador cola em todo pedido, antes do bloco da frente)

1. **Quem você é e o que ler.** Você é o subagente de UMA frente do projeto Devils Den: um modpack de Minecraft 1.20.1, Fabric, com os
   nomes Mojmap. Escreva sempre em português. Antes de tudo, leia: o `CLAUDE.md` da raiz; o pedido do dono, inteiro
   (`docs/design/03-alpha-jogavel.md`); a seção 2 e a 4 deste plano (`docs/design/estudos/alpha-jogavel/plano.md`); e os relatórios que
   o seu bloco cita. Nunca leia nem liste a pasta `_Produtor de Conteúdo LinkedIn/` (regra do dono). Nunca imprima o conteúdo de `*.env`.
   A lore (`docs/lore/`) é intocável. O `lab/video/` é da sessão "Conteúdo e Divulgação": só se lê.
2. **Um subagente do começo ao fim.** Você cria, verifica e julga o próprio trabalho. O build inteiro e as rodadas em lote são serviços da
   fábrica (o trem e a estação, seção 4.3), quando estiverem de pé; senão, você os roda pela vaga (`vaga_de_build.sh`, `rodada_em.sh`, em
   `C:\Users\pedro\.devilsden-build\integrador\`). O integrador devolve as ressalvas a VOCÊ (SendMessage): o conserto é seu.
3. **O ramo.** O worktree sai do main em `<HASH>`, fora do OneDrive (`C:\Users\pedro\.devilsden-build\wt-alpha-<id>`), sem
   `docs/design/fotos` e sem `docs/video` (o sparse checkout). Só os arquivos das famílias da sua frente (o bloco diz quais); antes de
   começar, a trava de cada família (`vagas/familia-<nome>`, com a frente e o PID). Nenhum commit no main; o WIP commitado a cada passo; a
   pasta de build própria (`DEVILSDEN_BUILD`). Para trazer o que entrou no main depois (os ganchos da R-A, o tronco de outra frente), o
   merge do main no seu ramo.
4. **A API: nunca a memória do modelo.** O nome exato vem do MCP `mcmodding` (`search_mappings`, `get_class_details`, com
   `minecraft_version` 1.20.1; a busca devolve a 26.x primeiro: confira a versão de cada resultado). A verdade é o código do jogo:
   `python lab/fonte_mc.py Classe` ou `--busca texto` (`docs/arquitetura/03-fontes-para-1-20-1.md`). Tutorial com `Identifier` ou
   `Item.Settings` é Yarn. A documentação do Fabric da 26.x (o `EntityRenderState`, o `loot_table` no singular) não existe no 1.20.1. O
   compilador decide.
5. **O build.** Durante a frente, só os testes dos mods tocados, na sua pasta (o `--tests` depois do `build` na mesma linha falha). O
   inteiro vai pelo trem ou pela vaga, um por vez, nunca com uma rodada aberta (de 65 a 76 min, mais 60 se o Carros cair pelo teste de
   tempo). O teste de tempo que cair com a máquina carregada roda de novo sozinho. Nenhum teste novo afirma tempo: o custo se imprime e se
   mede no jogo, com a máquina sozinha. Nenhuma dependência nova fora da reserva: o build é `--offline`.
6. **O custo.** O alvo e o teto em M eq estão no seu bloco (M eq = 1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, cada mensagem
   uma vez pelo `message.id`). As esperas em passos de até 4 min; o contexto enxuto (as imagens ficam com os olhos: você recebe o
   veredito em texto). Informe o custo da sua transcrição a cada build e a cada rodada. No teto, pare num ponto seguro (o WIP commitado e a
   passagem escrita) e avise: o que faltar vira a sua parte 2.
7. **As digitais.** Nenhuma geração do mundo muda, salvo se o bloco disser; a prova é o build inteiro verde sem mudar nenhuma constante de
   digital. Se a frente mudar o que se põe no mundo, ela entra atrás da `RegraDa<id>` (o `naRegraDeAntes` num ThreadLocal, só nos testes,
   nos moldes `RegraDa4D.java` e `RegraDa4R.java`; a regra nova no `ValorDePartidaDasRegrasTest`) e prova o limite. Os sais e os canais
   novos saem do grep do código inteiro e do `SaisTest`; o tipo novo vai no fim do enum; toda semente em `long`, nunca em `float` nem em
   `double`.
8. **As regras do dono, em toda linha:** nada gerado aceso (sem fogo nem lava nos lugares; o fogo que o jogador acende contra a criatura é
   jogo); nada flutuando; água nenhuma; nenhum mob do jogo (só as nossas criaturas); letras, números e cores livres, nenhuma marca real;
   nada com cara de padrão (nenhum detalhe em todos: cada traço é uma chance, e se mede); a peça aberta mostra o de dentro, e o aberto é o
   vazio; ~200 anos em todo material; só a criatura se mexe (os props e os veículos seguem parados: abrir é a tela do inventário, sem
   animação); nenhuma turbina girando; a lore intocada; reaproveitar 100%; nenhuma restrição que o dono não deu (a escolha de design entra
   como PROPOSTA); sem dormir; o loot da Alpha é comida, espadas e armaduras do jogo; nenhum baú do jogo no mapa.
9. **A lista e o medidor.** A 1ª tarefa é a lista da sua frente em `docs/design/estudos/alpha-jogavel/lista-<id>.md` (cada linha: o id, o
   nome, o onde, a chance, as variações, e o mínimo e o teto que o teste confere), escrita a partir do seu bloco e dos relatórios; o
   integrador a confere antes do código pesado. Um zero na medida é defeito, nos dois sentidos. O lugar raro se conta no censo do mundo
   inteiro, não na caminhada. O número medido no jogo vale e se anota (não se pergunta).
10. **As provas no jogo.** O roteiro num mundo novo de nome único (`teste_alpha_<id>`, a semente 20261003), que só vale com "[roteiro]
    criando o mundo" no log; os pontos que o JOGO achou (o `/dd`), não os da conta; nenhum "Invalid rotation" nem "Failed to load model".
    De perto, a 3 blocos, na altura dos olhos. A forma, dentro e de noite, com a visão noturna; o terror da noite, SEM ela, no brilho
    padrão. O que se mexe, pela captura curta (a `gravar` da E1); o que se ouve, pela gravação e pelas medidas; o que se configura, pelo
    `medir_fps`. No Git, só as pranchas comprimidas (e os espectrogramas); o cru fica fora do OneDrive.
11. **A máquina sozinha** para o tempo, o FPS e o som gravado: sem build, sem outro cliente, sem o render da sessão "Conteúdo e
    Divulgação" (a `vagas/cliente-video` livre; o integrador combina pelo SendMessage).
12. **O cliente e o servidor.** O código do cliente fica no `src/client` (`mods/build.gradle:23-25`). O que roda no servidor passa no
    servidor dedicado na integração final.
13. **Os mods de fora** só pela reserva: o sim do dono para baixar, a versão exata para o Fabric 1.20.1, a licença conferida e a ficha em
    `docs/modpack/` com a linha no catálogo.
14. **O som orgânico** (a criatura, os passos, o rangido, a respiração) vem de gravação ou de gerador com a licença conferida, nunca do
    código (a lição o-som-organico-nao-sai-do-codigo); o código serve ao ruído (o vento, a rajada, o estalo).
15. **Os docs.** Você escreve o doc da sua família (o 21 as criaturas, o 22 o loot, o 23 o som, o 24 os gráficos, o 05 as ferramentas do
    dev, `docs/modpack/`, `docs/curseforge/`) e devolve ao integrador as linhas do `00-mapa.md`, das lições e da memória. O
    `python lab/t_docs.py` passa. Script novo no lab ganha a linha na tabela de ferramentas do doc 01.
16. **Nenhum corte calado.** O que você não fizer vira a linha "não feito", com o porquê e a frente que vai fazer. O que cruzar outra frente
    (os contratos do seu bloco) vai ao integrador ANTES de virar corte.
17. **O fim.** O julgamento (a lista contra o feito, as medidas, as pranchas), o custo final pela transcrição e a passagem curta ao
    integrador (o que mudou, onde, as provas, o "não feito", as linhas dos docs e da memória).

### 3.1 A reserva e a fábrica

#### R-A — A reserva da Alpha (o integrador)
- **Pedido:** os 4 pedidos, no começo: "já começar a fase de implementação" (`:106`).
- **Entra, nesta ordem (o 1º commit em ~1 h libera a V0 e a G3):**
  1. **Os cascos dos 2 mods novos**, do molde `lab/mod-teste/`: `mods/criaturas` (`devilsden_criaturas`, "Devils Den: Criaturas", depende
     do núcleo e da Terra; o `main` e o `client`) e `mods/graficos` (`devilsden_graficos`, "Devils Den: Gráficos", só cliente, depende do
     núcleo), nos 9 lugares de um mod novo [lev-entidades §7.1]: o `include` de `mods/settings.gradle:16-22`; o `build.gradle` e o
     `fabric.mod.json` de cada um (o Gradle no 25 e o mod no 17, a lição gradle-no-25-mod-no-17); o `mods/dev/build.gradle` (a dependência
     e o grupo no `loom.mods`); o `depends` do dev; a lista do `SaisTest` (`SaisTest.java:35`); a `MODS` do `lab/monta_modpack.py:18`
     (depois do passo 4); o doc 04 e o `00-mapa.md`.
  2. **Os ganchos**, com o comportamento de hoje como padrão (nenhuma digital muda):
     - no núcleo: `som/Material` (o enum da tabela da pesquisa-som §7.5, mais o `METAL_AGUDO`, o METAL de hoje), `som/SonsDosMateriais` (o
       abrir e o fechar por material; hoje o barril), `Medo` (o nível de 0 a 1 que o cliente da criatura escreve e o vento lê) e `Desenho`
       (o fator da distância de desenho dos BERs, 1,0);
     - na decoração: `MateriaisDaMobilia` (o material de cada móvel; hoje o `madeira()` dá MADEIRA, senão METAL_AGUDO) e `GuardaDaMobilia`
       (o jeito de guardar: NADA, GUARDADO com o número de lugares, VASCULHAR; e o papel; hoje os 19 guardados com 27); o
       `BlocosDaDecoracao.java:38-44` passa a ler os dois, com a ferramenta e a dureza ainda pelo `madeira()` (o
       `BlocosDaDecoracaoTest.java:52-53` fica igual);
     - nos desenhistas: o `CarroRenderer.java:56-57`, o `CancelaRenderer` (96 blocos) e o `FiosRenderer` (128 e 256) multiplicam a
       distância pelo `Desenho.fator()`;
     - no dev: as raízes `/dd criatura`, `/dd loot censo`, `/dd som` e `/dd graficos` no `DevilsDenDev`, apontando para classes vazias das
       frentes; a execução `gametest` no `mods/dev/build.gradle` (o `-Dfabric-api.gametest`, ao lado da `server`, `:74-75`); o repositório
       Maven do Modrinth (`https://api.modrinth.com/maven`, só o grupo `maven.modrinth`) e as dependências de fora no `runClient` atrás de
       chaves (`-Pdevilsden.render`, `-Pdevilsden.som`), sem resolver enquanto a chave estiver desligada.
  3. **Os nomes:** os ids, os sais e os canais novos (o grep e o `SaisTest`); os mundos `teste_alpha_<id>`; os docs 21 a 24 (as criaturas,
     o loot, o som, os gráficos) com as linhas no `00-mapa.md` e na lista do `lab/t_docs.py` (quando a rota nova voltar, os docs dela
     pegam o 25 em diante); as travas das famílias da 4.1.
  4. **O main limpo:** commitar os relatórios e este plano; combinar com a sessão dona da porta da CurseForge o commit de `CLAUDE.md`,
     `docs/arquitetura/00-mapa.md`, `lab/t_docs.py`, `docs/curseforge/` e `lab/monta_modpack.py` (modificados ou fora do Git em 19/11); os
     arquivos do vídeo ficam com a sessão dele. Os worktrees saem do commit, e o merge no main sujo misturaria o trabalho de outra sessão.
  5. **O catálogo** (`docs/modpack/00-catalogo.md`) corrigido pelo medido (o zip de 30/10/2026: 6 mods e a Fabric API).
  6. **A mensagem única ao dono:** a lista dos downloads (Q60: o Sodium, o Iris, o Photon no commit `b7a37418`, o Sound Physics Remastered
     e o YOSBR, cada um com a fonte, o tamanho e a licença) e as perguntas da seção 5 com os padrões. Com o sim: baixar uma vez para o
     cache do Gradle (com a rede), conferir o hash, e os builds seguem `--offline`.
- **Toca:** dev (o registro, o `build.gradle`), `settings.gradle`, N (os ganchos), D-r, rend, M (o commit do script), docs.
- **Provas:** a compilação dos mods tocados (`gradlew.bat build -x test`, ~2 min) e os testes da decoração e do dev (as digitais exatas);
  `python lab/t_docs.py`.
- **Custo:** alvo 10, teto 15 M eq; ~1 a 2 h; nenhum build inteiro (o 1º trem o leva).
- **Pronto quando:** o commit no main, com o hash nos pedidos; a mensagem ao dono enviada.

#### B0 — A fábrica (o integrador e os agentes de serviço)
- **Pedido:** "o mais rápido possível" e "não se preocupar com a cota" (`:106-107`): o paralelo máximo seguro.
- **Entra** (a semana dupla, §3 e §4; as decisões D2 a D5 com os padrões, [[semana-dupla-19-a-26-11]]):
  1. **B0.3, as travas** (já): `vagas/familia-<nome>` com a frente e o PID, no molde da `vaga1`; as 2 vagas leves para os testes dos
     pacotes, com a memória medida (o executor do Carros sozinho pede 6.144 MB, `carros/build.gradle:45-46`); nada leve roda junto dos
     testes de tempo do trem.
  2. **B0.5, o quadro e o relógio** (já): o quadro da fábrica num arquivo do backup de trabalho (a frente, as famílias, o agente, o ramo, o
     estado, os M eq); o `get_usage` de hora em hora, no começo e no fim de cada pacote; o aviso ao dono aos ~90%, a pausa segura aos 97%
     (o WIP commitado, nada rodando, nenhuma trava presa); o 1º 100% de dia (das 09:00 às 22:00, a D4).
  3. **B0.1, o trem** (quando houver 3 pacotes prontos): o agente maquinista, de contexto limpo, por trem: o ramo de integração saído do
     main; os merges na ordem do quadro; os gerados (o lang, as tags, os modelos) com a versão do main e o gerador de cada pacote rodado de
     novo; as digitais remedidas, cada mudança com o pacote que a explica; as notas dos pacotes nos docs; UM build inteiro pela vaga, com os
     testes de tempo no fim e a máquina sozinha; o relatório. Verde: o integrador faz o merge no main. Vermelho: a falha volta ao pacote
     dela, e o trem segue sem ele.
  4. **B0.4, as cópias** (já): os worktrees fora do OneDrive, sem as fotos e sem o vídeo; a lista do que pode sair do disco (37 GB livres),
     com a prova; nada sai sem o sim do dono (a D5).
- **Toca:** só `C:\Users\pedro\.devilsden-build\integrador\` e o quadro (fora do repo).
- **Provas:** o ensaio do trem com o main (um build inteiro verde) antes do 1º merge de pacote; o quadro e o relógio rodando.
- **Custo:** alvo 30, teto 50 M eq (de 6 a 13 pontos pela semana dupla, §4, sem a estação, que é a E1); ~4 a 8 h; 1 build (o ensaio).
- **Pronto quando:** as travas e o quadro antes do 1º pacote; o trem ensaiado antes do 1º merge.

#### E1 — A estação e as rodadas da Alpha
- **Pedido:** os 4 pedidos pedem provas que a foto parada não dá: o que se mexe, o que se ouve, o que se configura [lev-processo §4.3].
- **Ler antes:** [lev-processo §4]; [lev-entidades §6]; [lev-cliente §5.3, §6]; `docs/arquitetura/05-ferramentas-de-teste.md:1-80`.
- **O que existe (FATO):** o roteiro tem os passos `mundo`, `esperar`, `comando`, `aguardar_arquivo`, `foto`, `sincronizar`, `distancia`,
  `chave`, `sair` e `entregar` (`mods/dev/src/main/java/com/devilsden/dev/roteiro/Roteiro.java:38-48`), o limite de 20 min (`:51`); a foto
  sai em 854 × 480 pelo `Screenshot.grab` (`ExecutorRoteiro.java:252`), ~3 por segundo no máximo; o mundo abre no criativo
  (`ExecutorRoteiro.java:203`); nada de vídeo, de som gravado ou de FPS; o ffmpeg 9.0.1 está na máquina; o `Screenshot.takeScreenshot`
  existe (`net/minecraft/client/Screenshot.java:76`); o `Minecraft.getFps()` (`Minecraft.java:1264`) e o F3+L (`KeyboardHandler.java:183-186`).
- **Entra, nesta ordem:**
  1. **`medir_fps SEGUNDOS NOME`** (o primeiro a entregar, em ~3 h: a G0 e a V1 esperam por ele): o tempo de cada quadro do cliente num CSV
     de `saida/<nome>/`, com a mediana, o p95 e o 1% mais lento; o log com o resumo.
  2. **`brilho V`** (o gamma do cliente, para a foto de noite sem a visão noturna) e **`sobrevivencia`** (o modo sobrevivência com a
     resistência no máximo, para a criatura caçar o jogador imune: no criativo ele nunca é alvo, `Player.java:868-869`).
  3. **`gravar SEGUNDOS NOME`**: o vídeo curto (medir os dois caminhos: o `takeScreenshot` a cada quadro no `ioPool` e o ffmpeg juntando, ou
     o `gdigrab` do ffmpeg na janela, que pode sair preta numa janela OpenGL) e a folha de ~12 quadros para os olhos
     (`lab/folha_de_quadros.py`).
  4. **O som gravado**: a saída do OpenAL Soft em WAV (a conferir; sem placa de som) ou a captura do Windows pelo ffmpeg; e o
     `lab/analisa_som.py`: o tempo de decaimento (RT60) de um estalo em cada sala contra o ar livre, o centroide e o nível de cada material, a
     autocorrelação do envelope do vento numa gravação de 10 min, o espectrograma em PNG.
  5. **A estação em lote** (o script no integrador, fora do repo): a lista de tiros de cada pacote (os comandos e os lugares), uma rodada por
     trem, as pranchas automáticas (`prancha_fotos.py`) e o roteiro dos olhos: um agente curto, de contexto limpo (pode ser o Sonnet), que
     vê a prancha contra a lista do pacote e devolve o veredito em texto.
  6. **A janela da máquina sozinha**: o pedido à sessão de vídeo pelo SendMessage (a `cliente-video` livre, sem render no Blender) e a
     agenda das medidas (o FPS, o som, as noites) longe dos trens.
- **Toca:** dev-rot (`Roteiro`, `ExecutorRoteiro`, `RoteiroTest`), L-an (os analisadores do lab), o integrador.
- **Contratos:** os passos servem a todas as frentes; o formato dos CSV vai no doc 05.
- **Provas:** o `RoteiroTest` com os passos novos; um ensaio de cada (o FPS no ermo, um vídeo de 20 s, um WAV de 20 s com o espectrograma).
- **Regra de antes e digitais:** nenhuma geração muda; os roteiros de antes rodam iguais.
- **Riscos:** a captura que pesa no próprio FPS (medir com e sem); a janela OpenGL preta no `gdigrab`; o WAV do OpenAL que não sai (o
  reserva é a captura do Windows); o disco (as capturas fora do OneDrive, com o teto por frente).
- **Custo:** alvo 45, teto 70 M eq (+50%: a captura é nova); ~8 a 14 h; 1 a 2 builds (o dev); 3 rodadas de ensaio.
- **Pronto quando:** os 5 passos com o ensaio; o `RoteiroTest` verde; a receita de cada um no doc 05.

### 3.2 As criaturas (V0 a V6)

Ler antes, em toda frente das criaturas: [lev-criatura] (inteiro), [pesq-mob] (inteiro), [pesq-terror §1, §4 a §8], [lev-entidades §1 a
§5], a lore `docs/lore/02-o-virus-noturno.md` (só leitura) e as memórias [[virus-noturno-e-dia-z]], [[pedido-alpha-jogavel]] e
[[sem-mobs-comuns]].

#### V0 — O tronco da criatura
- **Pedido:** "adicionar essa criatura que aparece apenas à noite. A gente desabilita o recurso do jogador dormir" (`:34-36`); "não pode
  ser facilmente eliminada. Não tem um jeito definitivo de matá-la [...] atordoada [...] volta a te perseguir" (`:40-41`).
- **O que existe (FATO):** nenhuma entidade viva no projeto [lev-entidades §4.1]; os mobs do jogo cortados (`SemMobsComunsMixin.java:25-31`;
  as listas vazias, `lab/gera_terra.py:244-245`); no jogo: `FabricEntityTypeBuilder.createMob()` (`:124`), o `LONG` sincronizado
  (`EntityDataSerializers.java:37`), o `setHealth` (`LivingEntity.java:1048-1050`), o `actuallyHurt` (`:1601-1620`), o `isImmobile`
  (`:1924-1926`), o `tickDeath` (`:415-416`), o sumiço longe (`Mob.java:676-700`), o `ALLOW_SLEEPING` (`EntitySleepEvents.java:64`), o ponto
  marcado antes da hora (`ServerPlayer.java:877-880`); a noite do relógio de 12.541 a 23.459 (`Level.java:582-587`); o GameTest na Fabric
  API 0.92.12, nunca usado (o mundo plano, criativo, sem nascer, sem tempo; o `ehMundoDevilsDen` falso lá) [lev-entidades §5.1].
- **Entra:**
  1. **A entidade** `CriaturaDoVirus extends Monster` (MONSTER): a caixa 0,9 × 1,25 rastejando e 0,9 × 2,2 de pé; os atributos de partida
     (a vida 40 como a barra do atordoamento, o dano 4, a velocidade ~0,34, o alcance de seguir 48); o rastreio de 8 a 10 chunks; o registro
     (o `SpawnPlacements` só para o `/summon` e o ovo de teste); os biomas continuam vazios.
  2. **Os dados sincronizados e o NBT:** a SEMENTE em `LONG` (o `splitmix64` do UUID), a FASE em `INT`, as MARCAS em `BYTE` (escalando,
     atordoada, recuando, no teto, queimada), a pose; os eventos de entidade (o bote, o grito, o giro) com ids que não colidem com os do
     jogo (conferir no `handleEntityEvent`).
  3. **Os contratos:** o `Genoma` (record) e o `Genomas.sortear(long)` e `assinatura(long)` provisórios (a V2 completa); os nomes dos ossos
     (2.1); a API do diretor (`ordenar`: RONDAR, CACAR, RECOLHER, ENTERRAR); os ganchos `SonsDaCriatura` (a V6) e o `Medo` do núcleo (a R-A).
  4. **O "não morre":** o piso no `setHealth`, o pedido de atordoado no `actuallyHurt`, o `isImmobile`; o temporizador no NBT; o `/kill` e o
     vazio removem; a máquina de estados mínima (ESPREITA, CACA, ATORDOADA, EMERGINDO, ENTERRANDO).
  5. **Não some longe** (o `removeWhenFarAway` falso e a persistência), o `canRide` falso, imune a queda, sufocar e espinho, sem coleira,
     sem loot nem XP.
  6. **A `JanelaDaNoite`** (conta pura, no molde da `NeblinaDaManha`): nada antes de 13.000, nenhuma caçada nova depois de 22.500, todas cavam
     de 23.000 a 23.459; pelo relógio, nunca pelo `isNight()`.
  7. **O sono:** o `ALLOW_SLEEPING` devolve o problema com a nossa mensagem (pt_br e en_us; o texto na voz da lore, PROPOSTA, o dono
     troca), e a cama marca o ponto (o padrão da Q19).
  8. **O diretor mínimo** (o esqueleto que a V5 completa): uma criatura por jogador, à noite, a 24 a 64 blocos, fora da vista, na luz de
     bloco 0, só no mundo Devils Den, respeitando o `doMobSpawning`, o Pacífico, os 24 blocos do ponto de nascer e a regra nova
     `criaturasDaNoite` (que os roteiros antigos desligam).
  9. **O desenho provisório:** um modelo de caixas com os ossos do trailer, o `DesenhistaDaCriatura` registrado, a escala 0,9375 (a V1
     substitui inteiro).
  10. **O `/dd criatura`:** `invocar SEMENTE ESTADO DIST`, `vitrine N [SEMENTE]` (sem IA, `NoAI`; o tablado do `VitrineDa4R`), `contar
      RAIO` (por estado e semente), `desligar` e `ligar`.
  11. **O GameTest montado** (a execução da R-A, as classes no dev) e os 4 primeiros: atordoa e volta; o `/kill` remove; a cama não deixa
      dormir e marca o ponto; o barco não a leva.
- **Toca:** V-e, V-d (o esqueleto), V-g, V-c (o provisório), dev-gt (os GameTests), os recursos do mod novo.
- **Contratos:** com a V1 (os ossos; o modelo e o desenhista passam a ela), a V2 (o genoma), a V4 (a classe da entidade passa a ela), a V5
  (o diretor passa a ela), a V6 (os ganchos do som), a S2 (o `Medo`).
- **Reaproveita / novo:** o molde `lab/mod-teste/`, o `VitrineDa4R`, o molde da `ChuvaAcida` e dos `Eventos` (o tique do mundo); novo: o
  1º mob e o 1º GameTest do projeto.
- **Provas:** JUnit (a janela nos ticks de borda; o genoma determinístico; a semente que volta igual do NBT); GameTest (os 4); no jogo
  (`teste_alpha_v0`): a criatura nasce à noite e não de dia (o `contar` ao meio-dia e à meia-noite, 3 dias seguidos), a vitrine de 8 a 3
  blocos com a visão noturna, a contagem dos mobs da área só com `devilsden_criaturas:*`.
- **Regra de antes e digitais:** nenhuma geração muda: todas as digitais exatas.
- **Riscos:** o sumiço do jogo apagando a criatura; a cama marcando o ponto antes da hora; o GameTest no mundo plano (o diretor não roda
  lá: a entidade não pode depender do `ehMundoDevilsDen`); o `makeMockSurvivalPlayer` fora do nível (o alvo pode ser outra entidade).
- **Custo:** alvo 50, teto 75 M eq; ~8 a 14 h; 1 a 2 builds; 1 a 2 rodadas. A parte 2 declarada: os GameTests além dos 4 vão para a V4.
- **Pronto quando:** a criatura nasce só à noite e só no mundo Devils Den, não morre (atordoa e volta), não dorme ninguém; os 4 GameTests
  verdes; os contratos no main; o doc 21 (o tronco).

#### V1 — O corpo
- **Pedido:** "a gente criou uma criatura com a pele meio escura ali" (`:31`); "as formas mais bizarras, mais grotescas" (`:52`).
- **O que existe (FATO):** `lab/video/criatura.py` (1.130 linhas): 149 blocos fracionários sobre 50 ossos (43 deformam, 6 alvos de IK), as
  formas A, B e C (129, 146, 147 blocos; 93 iguais, 32 mudam, 24 somem), o pixel do jogador (`criatura.py:41`); medido: de pé 2,16 a 2,24
  m, rastejando 1,21 a 1,31 m de altura e 1,97 × 2,55 m de chão; a rede de UV cabe em 128 × 128; a pele de sRGB (20,19,18) a (39,36,35)
  [lev-criatura §3, §4]; o leitor de `.bbmodel` do Carros (`ModeloDoCarro.java:258-331`); o desenho padrão `entityCutoutNoCull`
  (`HierarchicalModel.java:22-24`).
- **Entra:**
  1. **A conversão** (`lab/gera_criatura.py` e `lab/criaturas/corpo.py`; o `criatura.py` só lido, pelas listas `OSSOS`, `BRACOS`,
     `_blocos`, `_massas`): os eixos trocados (X = x, Y = 24 − z, Z = y), cada caixa no espaço do osso (o pivô relativo ao pai), a
     biblioteca de peças em `.bbmodel` lida em tempo de jogo, com o corpo do trailer: os 93 blocos fixos no osso e os 56 que mudam como
     partes com escala (as formas A, B e C viram estados do genoma).
  2. **A pele:** 4 a 8 texturas de 128 × 128 por código (a arte nossa, [[arte-texturas-e-modelos]]), quase pretas, a mancha úmida como o tom
     mais escuro, a UV dentro do quadro (a lição a-uv-fora-do-quadro-le-o-vizinho); tingidas, no máximo 2 passadas; nenhuma
     `DynamicTexture` por indivíduo; e nada de mancha grande igual (a lição a-mancha-grande-vira-pele-de-onca).
  3. **O modelo** `ModeloDaCriatura extends HierarchicalModel`: a árvore por indivíduo montada da biblioteca pelo genoma (a `BibliotecaDePecas`
     lê no recarregar dos recursos, como o `ModelosDosCarros`), guardada pela semente com teto, refeita no F3+T; o `root()` da vez; o osso
     pelo nome com cache.
  4. **O desenhista** `DesenhistaDaCriatura extends MobRenderer`: a escala 0,9375 × o tamanho do genoma; o nível de detalhe (os dedos e os
     caroços abaixo de 1,5 px somem além de 12 a 16 blocos; além de 32, a silhueta de ~40 caixas); as faces de dentro cortadas (o molde do
     `FacesDoModelo` dos aviões, `ModeloDoCarro.java:337-348`); a sombra do chão pequena.
  5. **A prévia fora do jogo** (`lab/previa_criaturas.py`): a silhueta de frente e de lado em PNG, para os olhos antes do jogo.
  6. **A medida do custo:** a vitrine com 5, 10 e 20 criaturas de noite, o tempo do quadro pelo `medir_fps`, sem e com o Sodium (quando a G0
     o puser), com a máquina sozinha; o orçamento de caixas fechado pelo medido.
- **Toca:** L-v (`lab/gera_criatura.py`, `lab/criaturas/corpo.py`, `lab/previa_criaturas.py`), V-c (`ModeloDaCriatura`, `DesenhistaDaCriatura`,
  `BibliotecaDePecas`, as texturas), os recursos do mod. **Não muda:** o `lab/video/`.
- **Contratos:** os nomes dos ossos (da V0); o formato da biblioteca (a V2 escreve as famílias de partes nele; a V3 anima os mesmos ossos); a
  G2 lê a criatura no `entity.properties` do shader.
- **Provas:** JUnit (a conversão: a pose de descanso dá a altura medida, 2,16 a 2,24 m de pé e 1,21 a 1,31 m rastejando, ± 2%; a UV dentro
  do quadro; a convenção do sinal num caso torto: as lições o-modelo-invertido-inverte-a-rotacao e a-convencao-do-sinal-mora-num-lugar-so);
  no jogo (`teste_alpha_v1`): a vitrine com as formas A, B e C lado a lado, de frente e de lado, a 3 e a 8 blocos, com a visão noturna, e
  uma de noite sem ela, no brilho padrão; nenhum "Failed to load model"; o FPS da vitrine anotado.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a conversão de Euler (por matriz, nunca copiando os ângulos); o preto que some no escuro ou fica cinza com o brilho no máximo;
  o custo de desenho; a memória das árvores (a estimativa: ~300 KB por árvore [pesq-mob §7.2]).
- **Custo:** alvo 60, teto 85 M eq; ~12 a 18 h; 2 builds; 3 rodadas. A parte 2 declarada: o nível de detalhe e a medida com 20 criaturas.
- **Pronto quando:** o corpo do trailer no jogo, nas 3 formas, com a pele; o desenho e o FPS medidos; o formato da biblioteca no doc 21.

#### V2 — A variedade ("nunca a mesma criatura duas vezes")
- **Pedido:** "Para evitar a repetitividade [...] para os inimigos, isso também se aplique" (`:44-47`); "que não exista um padrão na
  modelagem 3D [...] um padrão tão vasto que o jogador nunca vai conseguir ver a mesma criatura duas vezes, e se ver vai ser um evento
  extremamente raro" (`:52-55`).
- **O que existe (FATO):** a variação de hoje é pouca e fixa (as 3 formas, o 6º braço, o broto, os caroços da semente fixa 23, a mancha da
  semente 7) [lev-criatura §7]; os 27 eixos propostos [lev-criatura §9.2] e os 8 eixos da pesquisa do terror [pesq-terror §8.4]; a conta do
  aniversário: uma silhueta grossa de ~466 mil classes repete em ~66% para 1.000 criaturas vistas [pesq-mob §7.4].
- **Entra:**
  1. **O genoma completo da Alpha:** os eixos que o supermodelo e a árvore por indivíduo dão sem animação nova [lev-criatura §9.5]: os braços
     (2 a 9, em ~12 encaixes), as juntas e o comprimento, a quebra do tronco (onde, quanto, para onde, a torção), a cabeça (o giro de 60 a
     180°, o lugar, o pescoço; 0 e 2 cabeças raras), o tamanho (0,7 a 1,4; o meio comum, os gigantes raros), a massa (0 a 12 tumores), o
     lado, o ritmo do passo, as mãos, a boca, a espinha, os brotos, o preto e a umidade, a voz (a faixa que a V6 lê), a idade; e os planos
     de corpo da mesma família de animação (o do trailer, a aranha só de braços, a arrastada sem pernas), se a V3 os anima.
  2. **As famílias de partes** no lab (`lab/criaturas/partes_*.py`, um arquivo por família), no formato da V1.
  3. **O `Fenotipo`** (conta pura: o genoma → as partes, as escalas, os ângulos de base), com nenhum traço em 100% dos indivíduos (a lição
     o-detalhe-de-todos-vira-padrao).
  4. **A assinatura de silhueta** (grossa: o plano, a faixa de braços, a de tamanho, a cabeça, o lado e a faixa da quebra, o andar, a faixa da
     voz) e a distância em eixos.
  5. **A memória por jogador** (a função pura; a V5 a aplica no nascer): nunca uma assinatura grossa que aquele jogador já viu (o conjunto
     inteiro, 8 bytes por assinatura), e ≥ 3 eixos de diferença das últimas 20 a 30 vistas.
  6. **O medidor:** 10.000 genomas; a frequência de cada traço (entre 5 e 80%); as assinaturas distintas (o alvo: ≥ 10^6 classes grossas pelo
     produto dos eixos; o efetivo pelos pesos, anotado); a chance de repetir, dita no doc pela conta do aniversário.
  7. **As pranchas:** a de silhuetas (100 sementes, fora do jogo) e a do jogo (48 criaturas na vitrine, de noite, com a visão noturna); os
     olhos reprovam o par que lê igual de longe (a "aveia" de Kate Compton [pesq-terror §8.3]).
- **Toca:** L-v (`lab/criaturas/partes_*.py`), V-g (`Genoma`, `Genomas`, `Fenotipo`, `Assinaturas`), V-c (só a aplicação do fenótipo, num
  arquivo próprio). **Não muda:** o `DesenhistaDaCriatura` e o `ModeloDaCriatura` da V1, salvo a chamada ao fenótipo.
- **Contratos:** a V5 aplica a memória; a V3 anima os planos que entrarem; a V6 lê a faixa da voz.
- **Provas:** o `VariedadeDaCriaturaTest` (os 10.000; nenhum traço em 100%; as classes; a memória nunca repete em 100.000 nascimentos
  simulados); as duas pranchas; o FPS da vitrine de 48 anotado.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a "aveia" (diferente nos números, igual no olho); um traço em todos virando padrão; a árvore grande pesando no desenho.
- **Custo:** alvo 45, teto 65 M eq; ~8 a 12 h; 1 a 2 builds; 2 rodadas.
- **Pronto quando:** o medidor e as pranchas aprovados pelos olhos; a memória pronta para a V5; o doc 21 (a variedade, com a conta).

#### V3 — As ações (a animação da criatura)
- **Pedido:** "uma criatura que persegue o jogador dentro do jogo" (`:32`); "ela volta a te perseguir" (`:41`).
- **O que existe (FATO):** as 6 ações do trailer com os quadros e as medidas (o rastejar a 0,83 s por volta; sair da terra 2,46 s,
  começando 1,64 m abaixo; o bote de 3,05 m em 0,96 s; o girar a cabeça com dois trancos; o recuar da luz, que nenhum plano usou; o andar
  no teto) e as poses (de pé, espreita) [lev-criatura §5]; o jogo: `AnimationDefinition`, `AnimationChannel`, `KeyframeAnimations` (os
  valores somados à pose; o `posVec` inverte o Y), `HierarchicalModel.animate` e `animateWalk`, `AnimationState` [lev-criatura §6.1]; o
  Warden como o precedente do emergir e do cavar (`WardenAnimation.java:12-56`).
- **Entra:**
  1. **O rastejar procedural** no `setupAnim` (o `_apoios` do `criatura.py:485-498` portado: as fases, o passo, o arco, o tempo no chão; o
     passo de 10 px e 3 a 5 voltas por segundo; um IK de 2 ossos simples por apoio), ligado à velocidade real, com o andar por gene (a
     ordem dos apoios, o passo, o tempo no chão).
  2. **Os quadros-chave assados no Blender** (`lab/criaturas/acoes.py`, com o Blender em segundo plano; o `criatura.py` só lido): sair da
     terra e o enterrar (o mesmo ao contrário), o bote, o girar a cabeça, o recuar da luz e o atordoado (o encolher e o tremor em laço), as
     poses de espera; escritos como `AnimationDefinition` (Java gerado); a rotação por matriz (Euler Y, X, Z → Z, Y, X).
  3. **O `AnimadorDaCriatura`:** as `AnimationState` disparadas pelos eventos de entidade (o bote, o grito, o giro) e pelas poses do jogo (o
     emergir e o cavar); a cabeça que fica presa no jogador (o `netHeadYaw` somado ao giro de base).
  4. **Os planos de corpo da V2** que usam a mesma família (a aranha, a arrastada): o ajuste dos apoios.
- **Toca:** L-v (`lab/criaturas/acoes.py`), V-c (`AnimadorDaCriatura` e as animações geradas). **Não muda:** o modelo e o desenhista da V1,
  salvo a chamada ao animador.
- **Contratos:** os eventos e as poses com a V4 (quem dispara); os ossos com a V1.
- **Provas:** JUnit (nenhuma virada de junta: o `checar_movimento` do trailer portado; o maior passo de junta por quadro anotado; o pé que
  não escorrega: o passo contra a velocidade); no jogo: a captura curta (20 a 30 s) de cada ação pela `gravar`, com a folha de ~12
  quadros para os olhos.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** sem IK no jogo, as ações assadas não acham o chão de verdade (as escadas, os desníveis; os dedos já descem 15 cm abaixo do
  chão no trailer); a conversão de Euler; o Blender em segundo plano junto do render da sessão de vídeo (combinar).
- **Custo:** alvo 45, teto 65 M eq; ~8 a 12 h; 1 a 2 builds; 2 a 3 rodadas (as capturas).
- **Pronto quando:** as ações no jogo, nas capturas aprovadas pelos olhos; o doc 21 (a animação).

#### V4 — A caça e as fraquezas
- **Pedido:** "persegue o jogador" (`:32`); "não pode ser facilmente eliminada [...] atordoada ali por algum tempo, mas depois, logo em
  seguida, ela volta a te perseguir. A fraqueza dela vai ser o fogo, calor e a luz do sol" (`:40-42`); a lore: "muito sensível a calor e à
  luz [...] a qualquer fonte de luz" (`docs/lore/02-o-virus-noturno.md`).
- **O que existe (FATO):** a aranha escala (`Spider.java:71-74`, `:82-88`); o caminho não planeja a subida (`WallClimberNavigation.java:43-60`);
  as portas: só a de madeira, com o `mobGriefing`, ≥ 240 ticks (`BreakDoorGoal.java:10`, `:31-39`; `DoorBlock.java:259-265`); o mundo não gera
  portas (`Arquiteto.java:632-639`); o fogo (`DamageTypeTagsProvider.java:45-46`); o `FleeSunGoal` (`FleeSunGoal.java:27-77`); a
  velocidade cresce com o quadrado do atributo (`Mob.java:500-503`); o barco embarca qualquer ser vivo (`Boat.java:321-338`); a fogueira nunca
  apaga sozinha (`CampfireBlock.java:182`) [pesq-mob §4; pesq-terror §1, §7].
- **Entra:**
  1. **As metas:** caçar (o alcance 48; perde o jogador sem vê-lo por 6 a 12 s a ≥ 20 a 32 blocos; procura 15 a 45 s no último ponto),
     rondar fora da vista, a espreita (as poses de espera), o bote (7 a 7,5 blocos/s por 1 a 1,5 s), recuar da luz, cavar quando o diretor
     mandar, escalar (a navegação da aranha como gene; nem todas escalam), abrir devagar a porta de madeira e deixá-la aberta, forçar a porta
     (a partir da 5ª noite, só com o `mobGriefing`: a madeira em 8 a 15 s, depois do som; o alçapão e o portão em 4 a 8 s), quebrar o vidro
     (1 a 2 s), a emboscada parada no teto (presa sob um bloco, sem gravidade, cai quando o jogador passa embaixo).
  2. **A velocidade e o golpe:** a caçada a 5,0 a 5,8 blocos/s (o atributo × modificador ≈ 0,34 a 0,365), −30 a −50% na luz, a escalada a 2
     a 3 blocos/s; o golpe de 3 a 6 (a armadura conta), 1 a cada 1 a 1,5 s.
  3. **O atordoamento em degraus** (2.1): a luz na mão, o dano acumulado, o dano grande, o fogo e o calor, o sol; a imunidade de 8 a 15 s pela
     mesma causa; −25% a cada repetição do fogo na mesma noite; a crosta do queimado (a marca no `BYTE`); ela volta a mesma e retoma o
     último alvo.
  4. **As fraquezas no mundo:** a luz de bloco ≥ 8 (evita); o item de luz na mão a ≤ 8 blocos olhando para ela (recua 1 a 2 s e guarda 4 a 6
     blocos); o calor num raio de 4 a 6 blocos (o fogo, a fogueira acesa, a lava, o magma, o fogo verde: o custo alto no caminho e o recuo);
     a partir da 5ª noite, apagar a tocha e a fogueira no caminho, com o som antes (a ordem vem da V5); o sol pela nossa checagem.
  5. **As respostas às trapaças**, cada uma com o teste [pesq-terror §7]: o pilar (escala; se não alcança, espera no escuro, embaixo); o
     buraco fechado (atravessa o chão mole a 1 a 2 blocos/s, com o som de terra; o bloco duro não); o barco e o carrinho (o `canRide`
     falso); o vão de 1 bloco (rasteja); a queda, o sufocar e o cacto (imune); as flechas do alto, fora de alcance (se enterra e reaparece
     por outro lado); a coleira e o nome (não a prendem).
- **Toca:** V-e (`CriaturaDoVirus` e as metas, `goals/*`).
- **Contratos:** as ordens e os sinais com a V5 (quem manda cavar, recolher, apagar a luz); os eventos de animação com a V3; os ganchos de
  som com a V6; com o loot: o fogo do jogador vem do craft (a madeira morta), não das tabelas (o padrão da L0).
- **Provas:** GameTest: atordoa por degrau e volta; o fogo atordoa mais e repete menos; recua da tocha na mão; não entra no barco; passa a
  porta de madeira aberta e força a fechada só com a noite ≥ 5 e o `mobGriefing`; escala uma parede de 6 blocos; não toma dano de queda; o
  golpe com e sem a armadura de ferro. No jogo (`teste_alpha_v4`, o passo `sobrevivencia`): a perseguição de noite (a captura curta), a
  tocha na mão, a fogueira acesa, uma porta posta pelo jogador.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a trapaça que não foi testada vira o "macete" da comunidade (Frictional: o jogador trabalha contra você); a escalada sem
  plano parece burra num prédio alto; o fogo contínuo a mantendo atordoada sem fim (o −25% e a imunidade seguram); o custo do caminho
  (`FOLLOW_RANGE × 16` nós por busca, `PathNavigation.java:59`).
- **Custo:** alvo 55, teto 80 M eq; ~10 a 16 h; 2 builds; 2 a 3 rodadas. A parte 2 declarada: as trapaças menos comuns (as flechas do alto,
  a coleira) e a emboscada no teto.
- **Pronto quando:** cada meta, degrau e fraqueza com o GameTest verde; a perseguição na captura aprovada; o doc 21 (a caça).

#### V5 — O diretor da noite e a calibração
- **Pedido:** "Essas criaturas, elas spawnem com uma frequência não tão rara, mas não tão comum. A gente sabe medir isso para que gere
  realmente uma sensação de terror" (`:36-37`); "o jogador, ele tem que ter medo da noite" (`:39`).
- **O que existe (FATO):** o esqueleto da V0; o nascer do jogo (o teto 70, só o escuro, de dia no metrô) [lev-entidades §1.3]; o
  `PhantomSpawner` como molde (`PhantomSpawner.java:24-81`); o estado salvo com o mundo (`EstadoDoClima.java:11`, `:21`); o tique do mundo
  (`Eventos.java:66`); os esconderijos que o mundo já tem (o metrô sem luz em 38,3% das metrópoles, o miolo dos prédios, as cavernas, o chão
  mole do Leito, do Deserto e da Floresta) [lev-entidades §8]; as referências do ritmo [pesq-terror §3, §5].
- **Entra:**
  1. **O `DiretorDaNoite`** (por jogador, salvo com o mundo): a contagem das noites; o orçamento por noite (os sinais, os vultos, as caçadas,
     pela escalada da 1.2); a intensidade de 0 a 100 (+2 por ponto de vida perdido, +10 ao vê-la a < 16, +1/s em caçada, +15 num quase-golpe,
     −1,5/s sem criatura a < 32: no pico ≥ 70, segura 3 a 5 s e encerra a caçada); o bastidor de 90 a 180 s; o medidor de presença (20 a
     40 s a < 12 blocos e à vista recolhem a criatura mesmo sem pico); o teto de ativas por jogador; um grupo a < 16 blocos divide um medidor.
  2. **O lugar de nascer:** 24 a 64 blocos, fora do cone de visão, na luz de bloco 0, de preferência no chão mole (sai da terra) ou no escuro
     de uma estrutura (sai do escuro); nunca a < 16; nunca a 24 do ponto de nascer do mundo; o aviso ≥ 5 s antes de ela chegar a < 16 (o
     `Medo` sobe: o vento cai; a camada longe do som).
  3. **Os sinais e os vultos:** o som longe, a porta que range, o vulto que some quando olhado por 1 a 2 s ou quando a luz o pega; no
     máximo 1 alarme falso a cada 2 a 3 min, e nunca com o timbre de alarme da criatura.
  4. **O amanhecer:** de 23.000 a 23.459 todas cavam e saem; nada fica no save.
  5. **A memória anti-repetição** (a função da V2): no nascer, N candidatos, o mais distante, nunca uma assinatura já vista pelo jogador.
  6. **A dificuldade:** o Pacífico, nada nasce, só os sinais de som; o Fácil, −30% de caçadas e +30% de atordoamento; o Difícil, a escalada
     um nível à frente e a busca +50%.
  7. **A graça ao renascer** (20 a 40 s sem caçada) e a noite seguinte a uma morte um nível abaixo.
  8. **Os pulsos de Escuridão** perto da caçada (o efeito do Warden, que corta o brilho escolhido pelo jogador, `LightTexture.java:157-159`),
     respeitando a opção de acessibilidade do jogo; PROPOSTA (Q53).
  9. **O registro:** `/dd criatura registrar` grava num CSV de `saida/<nome>/` cada sinal, vulto, nascimento, contato, atordoamento e volta,
     com a hora, a distância, a luz e a fome do jogador; `/dd criatura diretor` mostra o que ele decidiu e por quê.
  10. **A calibração pela noite medida:** 3 lugares (a rua de uma metrópole, dentro de um prédio, o ermo) × 3 noites seguidas, o jogador em
      sobrevivência e imune; os parâmetros do diretor num arquivo de dados (uma linha por degrau da escalada), ajustados pelo CSV, no molde
      da lição calibrar-biomas-pelo-clima-medido; o custo do tique com 5 criaturas numa metrópole de noite, com a máquina sozinha.
- **Toca:** V-d (`DiretorDaNoite`, `EstadoDaNoite`, os parâmetros, o registro), dev-v (os subcomandos do `/dd criatura` dele).
- **Contratos:** as ordens à V4; o `Medo` à S2 (o pacote do servidor ao cliente, o molde do `ServerPlayNetworking.send` da Atmosfera,
  `Eventos.java:309`); a memória da V2; a regra `criaturasDaNoite` com os roteiros antigos (só 2 entram na noite: `m1h-vulcao.txt` e
  `variacao-energia.txt`).
- **Provas:** JUnit (1.000 noites simuladas por degrau: os sinais, os vultos e as caçadas dentro das faixas; nunca nasce a < 16 nem de dia;
  a memória nunca repete; o Pacífico sem nascer); no jogo: as 9 noites medidas (o CSV: os contatos por noite em cada lugar, o tempo até o 1º,
  o tempo atordoada e até voltar; a contagem viva ao meio-dia depois de 3 noites = 0); o custo do tique anotado.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a repetição e a presença demais gastam o medo (a crítica ao Alien: Isolation); a 1ª noite sem contato lida como "nada
  acontece"; a espiral da morte (renascer perto da criatura); o diretor que usa o `isNight()` (a trovoada); o custo do servidor com vários
  jogadores.
- **Custo:** alvo 50, teto 75 M eq; ~10 a 16 h; 2 builds; 4 a 6 rodadas (as noites medidas, ~25 min cada).
- **Pronto quando:** a distribuição das noites medidas dentro das faixas (ou o medido anotado); nada no save ao meio-dia; o custo do tique
  anotado; o doc 21 (o diretor e a calibração).

#### V6 — Os sons da criatura
- **Pedido:** "o barulho da criatura exibindo algum som também faz eco" (`:85-86`); a lore: "um som bizarro, um som de uma criatura mesmo
  de filme de terror".
- **O que existe (FATO):** o zip `docs/video/reels/trailer-03-terror/Sons Eleven Labs - Trailer 3.zip` (fora do Git; a cópia de trabalho em
  `C:\Users\pedro\.devilsden-build-video\video\trailer-03\sons\`): 4 tomadas da criatura de 4,0 s, o grito de 3,0 s, o golpe em aço, os
  móveis caindo, a porta e 4 respirações, todos MP3 estéreo de 48 kHz, com 23 dB de diferença de nível e silêncios nas pontas; gerados pelo
  dono no plano gratuito do ElevenLabs (sem uso comercial); e a música "GHOSTEMANE - BONESAW" (de terceiros) [lev-criatura §8; lev-som §5]. O
  jogo pede OGG mono para o som com posição (`lab/gera_sons.py:8`); o mob toca em Hostis (`Monster.java:36-38`); o som ambiente do mob tem
  o intervalo-base de 80 ticks (`Mob.java:232-251`).
- **Entra:**
  1. **A conversão** (um script do lab, o ffmpeg): as 4 tomadas, o grito e o golpe, cortados em 8 a 16 pedaços de 0,5 a 2 s, OGG Vorbis mono
     de 44,1 kHz, igualados pela loudness, sem o silêncio das pontas; NUNCA a música "BONESAW"; o arquivo de créditos (cada .ogg com a
     origem, o autor, a licença e a data).
  2. **O `sounds.json` do mod:** as 3 camadas pela distância (longe, 32 a 96 blocos, com o alcance fixo; médio, 16 a 32; perto, < 16), o
     parado, o "achou você", o bote, o atordoado, o queimar, o sair da terra e o enterrar; os pesos e as variantes; as legendas vagas ("algo
     se arrasta", "estalos molhados").
  3. **A voz por genoma:** o tom de 0,75 a 1,25 e o subconjunto dos pedaços pela faixa da voz (a V2), e o ritmo; o timbre de alarme comum a
     todas (a família se reconhece).
  4. **Os passos** (`playStepSound`) com os sons do jogo por referência ao evento (o Warden, o sculk, o slime, o mel), em outro tom; nada
     copiado do jogo.
  5. **O gate da licença (Q42):** os sons do ElevenLabs entram no jogo de teste; no zip publicado, só com a resposta do dono; sem ela, a
     reserva é a voz montada com os sons do jogo por referência, em outro tom.
- **Toca:** V-som (`SonsDaCriatura`, o `sounds.json`, os .ogg, os créditos).
- **Contratos:** os ganchos da V0; o eco vem da S1 sozinho; o silêncio antes da caçada é da S2 (pelo `Medo`).
- **Provas:** um teste (todo .ogg mono, ≤ 2 s, com a linha de crédito; nenhum arquivo da música); a rodada de som (a criatura a 5, 15 e 30
  blocos, dentro e fora: o nível pela distância e o espectrograma); o dono ouve no fim.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a licença do ElevenLabs; a música de terceiros entrando por engano num lote; 4 tomadas repetem rápido se não forem cortadas e
  variadas; ninguém ouviu a mistura (o agente mede, não ouve).
- **Custo:** alvo 25, teto 40 M eq; ~4 a 8 h; 1 build; 1 a 2 rodadas.
- **Pronto quando:** as camadas e a voz no jogo, medidas; os créditos completos; o gate da licença anotado no doc 23.

### 3.3 O loot (L0 a L2)

Ler antes, em toda frente do loot: [lev-loot] (inteiro), [pesq-loot] (inteiro), as memórias [[loot-overhaul-futuro]],
[[plano-antigo-em-espera]] e [[pedido-alpha-jogavel]], e `docs/arquitetura/14-a-decoracao.md` (os guardados).

#### L0 — O tronco do loot
- **Pedido:** "eu quero remover todo o baú de madeira padrão do Minecraft do jogo. Não existem mais esses baús no mapa" (`:58-60`); "a
  gente vai puramente trabalhar com espadas, armadura e comida" (`:79`).
- **O que existe (FATO):** as 14 tabelas de "itens comuns" do `lab/gera_loot.py` (`:42`; o gasto de 15 a 65%, `:33`; os proibidos, `:171`),
  com 3 a 12 itens fora de "comida, espada, armadura" cada; a espada só na delegacia e no presídio [lev-loot §1.4]; a receita do baú com 8
  tábuas mortas; o baú bônus não tratado [lev-loot §5, §6]; o `/dd loot` e o `/dd baus` contam o desenho e as tabelas, não o mundo
  (`ComandosLoot.java:50-61`, `:138-198`).
- **Entra:**
  1. **As tabelas da Alpha** no `lab/gera_loot.py`: o papel (COMIDA, ROUPA, ARMA, GERAL, REMÉDIO) × o nível (T0 a T4), as dos veículos por
     tipo e compartimento, a da carga e as do avião por seção (2.2); só a comida, as espadas, as armaduras e o escudo (o padrão, Q28 e Q29);
     a comida de 200 anos rara (a carne podre e a batata venenosa, Q40); as faixas da [pesq-loot §4.7, §5.5]; o gasto de hoje; o encantado
     só com a lista (Afiação, Proteção, Inquebrável I e II; nunca o `enchant_randomly` sem lista); nenhuma tabela com mais pilhas que o menor
     contêiner que a usa (5, 9, 18 ou 27); os proibidos de hoje ficam (sem diamante nem ouro, Q30); o formato da 1.20.1.
  2. **O `--lista`** imprime os pontos de comida por guardado e a chance de arma e armadura por tabela.
  3. **As receitas fora:** `data/minecraft/recipes/chest.json`, `barrel.json`, `trapped_chest.json` e os avanços do livro deles, com o
     `fabric:load_conditions` falso, na Terra.
  4. **O baú bônus:** `data/minecraft/worldgen/configured_feature/bonus_chest.json` = `{"type": "minecraft:no_op", "config": {}}`, na Terra.
  5. **O censo** `/dd loot censo RAIO NOME` (no dev): conta no MUNDO, célula a célula (a lição a-busca-larga-ve-so-o-meio), os `ChestBlock`, os
     `BarrelBlock` e os baús com armadilha (a meta é 0), os guardados por tipo (com tabela e sem), os vasculháveis e os veículos com loot; um
     CSV.
- **Toca:** L-t (`lab/gera_loot.py`, `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/`), T (os dados da Terra), dev-lo
  (`ComandosLoot` e o censo), o `LootTest`.
- **Contratos:** os ids das tabelas com a L1 e a L2 (vão na lista da L0, escrita primeiro); o fogo da criatura vem do craft (com a V4).
- **Provas:** o `LootTest` (as categorias = os arquivos; só os itens da Alpha; nenhuma tabela com mais pilhas que o menor contêiner; o
  encantado só com lista; os pontos de comida em ± 20% da faixa); o `/dd loot` em 2.000 sorteios por tabela; no jogo: o baú não aparece no
  livro nem no craft; um mundo novo com o baú bônus marcado não tem o baú; o censo de uma metrópole e de uma vila (os baús que a troca de
  hoje deixa aparecem aqui: a L1 os trata).
- **Regra de antes e digitais:** nenhuma geração muda (as tabelas se sorteiam ao abrir): todas as digitais exatas.
- **Riscos:** o JSON no formato da 26.x (só falha ao carregar os dados); a maldição no loot; o over-fill no porta-luvas e na mochila; o
  override do baú bônus vale em qualquer mundo com o mod (no pack não importa).
- **Custo:** alvo 35, teto 50 M eq; ~5 a 9 h; 1 build; 1 rodada (o censo).
- **Pronto quando:** as tabelas, as receitas e o baú bônus no main; o censo pronto e rodado uma vez; o doc 22 (as tabelas).

#### L1 — Os móveis que guardam
- **Pedido:** "Os itens são encontrados dentro dos blocos de decoração que você adicionou no mod pack: gaveteiros, estantes, gavetas,
  bolsas, malas, mochilas" (`:60-67`); "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter
  loot espalhado ali dentro" (`:74-75`).
- **O que existe (FATO):** a troca do baú pelo móvel (`Mobiliar.java:248-280`, com o `ensureCanWrite` e o `paraOGuardado`); os caminhos de
  falha (a exceção no loop, `:145-147`; o `setBlock` que falha depois de tirar a ficha); os 19 guardados, 27 lugares, o som do barril; os do
  `Interiores` vazios (`Mobiliar.java:603`, `:357`; `InterioresDaBase.java:986`; `InterioresDoMetro.java:235`); o ABERTO é o vazio
  (`Mobilia.java:470`); o cofre fechado, 1 em 10, "para o loot overhaul" (`Escritorio4D.java:58-62`); a lista dos que guardariam e não
  guardam [lev-loot §2.2 a §2.4]; o `ChunkAccess.getBlockEntitiesPos()` (`ChunkAccess.java:153-157`).
- **Entra:**
  1. **A rede de segurança:** no fim do `Mobiliar` de cada chunk, mesmo depois de uma exceção no loop, os blocos com ficha do chunk; todo
     baú, barril ou baú com armadilha que sobrar vira o gaveteiro (o tambor, se era barril), com a gravação inteira; o log diz onde e por
     quê (o caminho de falha achado).
  2. **A troca escolhe a tabela pelo papel do móvel e pelo nível do lugar** (o id trocado; a semente igual).
  3. **O loot nos fechados:** um ajudante só, chamado nos 4 pontos que põem móvel, com um sal próprio pela posição (sem andar o sorteio do
     cômodo): o guardado INTEIRO ou GASTO grava a tabela do papel × nível, com a chance por móvel (20 a 35%, Q34; o prédio destruído com
     menos; 15% saqueados); o aberto, o tombado, o arrombado e o quebrado vazios; a base militar (T4: o paiol e o armário de armas dão
     espadas e armaduras), a indústria e o metrô ganham loot (Q36); o cofre fechado é o raro.
  4. **Os que guardam e hoje não guardam** (a lista inteira, Q31), no `GuardaDaMobilia`: os grandes e fechados viram guardados, com o tamanho
     pelo móvel (5, 9, 18 ou 27: `HopperMenu`, `DispenserMenu`, `ChestMenu`); os pequenos e os numerosos "vasculham" (o clique solta de 1 a 3
     itens uma vez; a forma aberta, se o desenho a tem, como a mochila 6 e 7; senão a marca no anexo do chunk).
  5. **O abrir e o fechar pelo material** (o `SonsDosMateriais` do núcleo, que a S0 enche).
  6. **A parte 2 declarada:** a caixa militar fechada e a porta fechada dos contêineres das Ruínas (vasculhar).
- **Toca:** D-g (`Mobiliar`, `Guardados`, `GuardadoBlockEntity`, `BlocoGuardado`, os 4 pontos dos `Interiores*`, os blocos do vasculhar),
  D-gu (`GuardaDaMobilia`); na parte 2, Ru-mil (o bloco da caixa militar). **Não muda:** o `Mobilia` e o `BlocosDaDecoracao` (os ganchos da
  R-A); o `Arquiteto` e a `Construcao`.
- **Contratos:** o som do abrir com a S0; os ids da L0; o Carros não vê a decoração (as malas do Carros são da L2: a lição
  a-decoracao-que-o-carros-nao-ve).
- **Provas:** o `GuardadosTest`, o `BlocosDaDecoracaoTest` e o novo `LootNosMoveisTest` (todo papel × nível com ao menos um móvel com tabela
  na amostra; o aberto nunca com tabela; o sorteio do cômodo intacto); o censo da L0 num mundo novo: 0 baús do jogo numa amostra que tinha
  baús pela regra de antes (o `/dd baus` do desenho conta os de antes); os blocos com ficha por chunk (a mediana, o p99, o máximo; o alarme
  acima de ~128); no jogo: abrir 1 móvel de cada papel (a foto da tela aberta pelo `/dd loot abrir X Y Z`), a base militar e o metrô.
- **Regra de antes e digitais:** os sais novos não andam os sorteios: todas as digitais da decoração exatas (a prova é o build inteiro verde
  sem mudar constante). Se a rede trocar algum baú no mundo de amostra, anotar onde e por quê.
- **Riscos:** o volume do loot (de 0,5 guardado com loot numa casa para até 5 a 8: a chance por móvel e a meta medida); a busca furada por
  quebrar o móvel ou pelo funil (o jogo sorteia no `getItem`); a API de anexos experimental; mais blocos com ficha no disco.
- **Custo:** alvo 60, teto 85 M eq; ~12 a 18 h; 2 builds; 3 rodadas.
- **Pronto quando:** o censo dá 0 baús do jogo; todo papel × nível com loot no mundo de amostra; os candidatos da lista guardam ou
  vasculham; o doc 14 e o 22 escritos.

#### L2 — Os veículos guardam
- **Pedido:** "carros, motos, caminhões, aviões, etc. Ou seja, qualquer tipo de veículo pode ter loot dentro dele" (`:68-74`).
- **O que existe (FATO):** 142 tipos; nenhum `use`; quebrar não solta nada (`ParteDoCarro.java:64-72`; `09-os-carros.md:662`); a ficha inteira
  no cliente (`CarroBlockEntity.java:206-207`) e sem a semente (`:214-217`); o `acharMestre` (`ParteDoCarro.java:84`); o perfil com a
  traseira no z maior (`TipoDeCarro.java:1471-1490`); as portas e a tampa por tipo (`:978-980`); a ficha nasce em `Estacionar.java:414`,
  `:424`, `:787`, `:789`; os miúdos `BlocoMiudo` (FORMA 0 a 2; a 2 aberta; `BlocoMiudo.java:26-28`); 394 veículos nas ruas de uma metrópole de
  raio 460 [lev-loot §3; pesq-loot §5].
- **Entra:**
  1. **O clique:** o `use` no `BlocoCarro` e no `ParteDoCarro` (o pedaço acha o meio); o lado do clique, trazido ao eixo do veículo (o rumo da
     ficha), escolhe o compartimento: trás (o porta-malas, a caçamba, o baú, a rampa) ou frente e lado (a cabine, o porta-luvas); na van e
     no caminhão baú, a metade de trás é a carga.
  2. **O inventário** na `CarroBlockEntity` (os compartimentos com a tabela, a semente, o "revirado" ou os itens), numa etiqueta que o
     `getUpdateTag` NÃO manda.
  3. **A tabela na geração:** gravada onde a ficha nasce, com um sal próprio (o tipo, o lugar e o estado decidem: a porta aberta ou faltando,
     +30 pontos de vazio; o destroço e o queimado, 90 a 95% vazios; o veículo de serviço na base dele, cheio) (Q33).
  4. **A tela** de 5, 9, 18 ou 27 lugares; o sorteio na abertura (o contexto CHEST, a origem, o jogador).
  5. **O sinal:** ao abrir o porta-malas, a ficha passa à porta aberta 2 (o desenho mostra a tampa aberta: o "já vasculhado", sem animação; a
     colisão não muda).
  6. **Quebrar** o veículo derrama o que ele tem.
  7. **O avião por seção** (o porão e o bagageiro nos tonéis, a cozinha de bordo na cauda, a cabine no nariz); os trens e os contêineres de
     veículo.
  8. **Os miúdos do Carros** (a mala, as bolsas, a caixa de isopor, o carrinho de bordo, o estojo, o malote): vasculhar (o clique solta de 1 a
     3 itens e passa à FORMA aberta).
- **Toca:** C-g (`CarroBlockEntity`, `BlocoCarro`, `ParteDoCarro`, `BlocoMiudo`, as 4 linhas do `Estacionar`, as tabelas por tipo).
  **Não muda:** o `TipoDeCarro` (nenhum tipo novo: a regra 13 da rota nova não se aplica) e o `BlocosCarros` (a S0).
- **Contratos:** os ids das tabelas da L0; o som do abrir da S0; o Carros não vê a decoração.
- **Provas:** um teste puro do lado do clique (cada categoria, os 4 rumos, o avião por seção); um teste de que o pacote do chunk não leva os
  itens (o `getUpdateTag` sem a etiqueta); os `Frente*Test` e as digitais do Carros exatas; no jogo: abrir o porta-malas e o porta-luvas de
  um carro de cada categoria, o avião, o trem, uma mala no chão.
- **Regra de antes e digitais:** o sal próprio não anda o sorteio dos veículos: todas as digitais do Carros exatas.
- **Riscos:** o inventário vazando para o cliente; o loot sumindo ao quebrar; o clique que cai na seção vizinha do avião; o `acharMestre`
  lendo até 9 chunks por clique; o executor dos testes do Carros sem memória (o 6.144 MB e o `forkEvery` 40).
- **Custo:** alvo 55, teto 80 M eq; ~10 a 16 h; 2 builds; 3 rodadas. A parte 2 declarada: os trens e os contêineres de veículo.
- **Pronto quando:** todo veículo com compartimento abre pelo lado certo e guarda; o pacote do chunk sem os itens; o doc 09 e o 22.

### 3.4 O som (S0 a S2)

Ler antes, em toda frente do som: [lev-som] (inteiro), [pesq-som] (inteiro), `docs/arquitetura/07-a-atmosfera.md`, a lição
`docs/aprendizados/o-som-organico-nao-sai-do-codigo.md` e a memória [[narracao-pelo-elevenlabs]] (a licença).

#### S0 — O som de cada material
- **Pedido:** "Atualmente, essa questão do som é muito repetitiva: blocos metálicos fazem, ou blocos de decoração do modpack de decoração
  vão fazer, barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira" (`:87-89`).
- **O que existe (FATO):** os 567 blocos usam 12 dos 103 SoundTypes (METAL 323, WOOD 110, STONE 63, WOOL 44...); a decoração só WOOD (85) e
  METAL (197), pela ferramenta (`BlocosDaDecoracao.java:38-40`; `Mobilia.java:391-413`; o teste `BlocosDaDecoracaoTest.java:52-53`); nas
  Ruínas, o material no nome do auxiliar (o `plastico()` dá WOOD, `BlocosDaIndustria.java:95-97`) e no estado, que o som ignora; no Carros,
  o veículo é METAL e os miúdos WOOL (`BlocosCarros.java:96-98`, `:112-115`); a estimativa: 154 dos 282 móveis soam errado; as camadas finas
  não soam [lev-som §2, §3]; o METAL do jogo é a pedra no tom 1,5 (`SoundType.java:29-31`); o `getSoundType(BlockState)` (`Block.java:461-462`).
- **Entra:**
  1. **A estimativa** (`lab/materiais_da_decoracao.py`, o método do [lev-som §2.3]: o volume das caixas de cada modelo, o material pela função
     que pinta a textura e pelo nome): o material de cada móvel e de cada variante (63 com mais de um); a lista das dúvidas para o dono, só
     as que a conta não decide (Q45).
  2. **O `MateriaisDaMobilia` gerado** e o `Material` → SoundType: os do jogo primeiro (o aço pesado NETHERITE_BLOCK; a chapa e a lata COPPER;
     a grade e a corrente CHAIN; o metal miúdo LANTERN; o tecido WOOL; a louça DECORATED_POT, e o rachado o _CRACKED; o vidro GLASS; a
     madeira leve BAMBOO_WOOD; a velha NETHER_WOOD; a pedra STONE, DEEPSLATE e TUFF); os nossos (o plástico, o papel, a borracha, o saco) com
     os eventos do jogo em outro tom e volume (o construtor público, `SoundType.java:652`), sem arquivo novo; o `getSoundType(BlockState)` nos
     móveis com variantes de material e nos blocos com o material no estado (o tapume de zinco, a escada de madeira, o fardo, a tampa de
     bueiro).
  3. **As Ruínas:** os auxiliares viram materiais (o `plastico()` deixa de soar madeira; os pneus, os cones e a manta, borracha e plástico).
  4. **O Carros:** os miúdos pelo material; o veículo segue METAL (é um bloco só; um som por parte pediria propriedade nova).
  5. **As camadas finas soando:** a papelada, os cacos, as garrafas quebradas e o lixo na tag `minecraft:combination_step_sound_blocks`,
     depois do som delas certo (Q45).
  6. **O abrir e o fechar por material** no `SonsDosMateriais` (os eventos do jogo: `IRON_DOOR_OPEN` e `IRON_TRAPDOOR_OPEN` para o metal,
     `WOODEN_TRAPDOOR_OPEN` para a madeira, `BUNDLE_INSERT` e `BUNDLE_REMOVE_ONE` para a bolsa e a mala, `CHISELED_BOOKSHELF_INSERT` para a
     estante [pesq-som §7.4]).
  7. **As tags `devilsden_nucleo:som/*`** em `data/devilsden_nucleo/tags/blocks/som/` (a S1 cita no Sound Physics).
- **Toca:** L-ma (o lab), N (`som/Material`, `som/SonsDosMateriais`, as tags), D-ma (`MateriaisDaMobilia`), C-r (`BlocosCarros`), Ru-s (os
  `Blocos*.java` das Ruínas: só os auxiliares de som). **Não muda:** a ferramenta e a dureza dos móveis; o `Mobilia` (o gancho da R-A).
- **Contratos:** a L1 e a L2 chamam o `SonsDosMateriais` no abrir; a S1 lê as tags.
- **Provas:** o teste novo (todo bloco nosso tem material; nenhum "metal" com nome de vidro, louça, plástico ou pneu; a ferramenta e a dureza
  iguais às de hoje); o `BlocosDaDecoracaoTest` verde; a rodada de som (os passos em cada material: o centroide e o nível; o espectrograma);
  a lista das dúvidas ao dono.
- **Regra de antes e digitais:** o som não entra nas digitais: todas exatas.
- **Riscos:** a estimativa mede volume, não a superfície que se pisa (a mesa de escritório dá metal pelas pernas): a lista das dúvidas; o
  SoundType nosso cai no padrão do Sound Physics (a linha por tag resolve); os geradores da decoração escrevem as tags de todos (rodar de
  novo no merge).
- **Custo:** alvo 50, teto 75 M eq; ~10 a 14 h; 2 builds; 2 rodadas.
- **Pronto quando:** todo bloco nosso soa o material dele; a lista das dúvidas com o dono; o doc 23 (os materiais).

#### S1 — O eco e a reverberação
- **Pedido:** "dentro de um espaço fechado, o barulho dos seus passos faz eco, e o barulho da criatura exibindo algum som também faz eco.
  Tem essa questão da reverberação" (`:84-86`).
- **O que existe (FATO):** nenhum eco no jogo nem no pack [lev-som §6]; o Sound Physics Remastered (2.3); a única regra de dentro e fora de
  hoje é a rajada a 40% debaixo de teto (`Ceu.java:178`).
- **Entra:**
  1. **O mod no jogo de teste** (pela chave `-Pdevilsden.som` da R-A, depois do sim do dono, Q60): o 1.5.1 primeiro (conserta a direção
     longe e o travamento com muitos sons) e o 1.4.10 como reserva; a escolha pela medida.
  2. **O preset do Devils Den** em `pack/config/yosbr/config/sound_physics_remastered/` (os 4 arquivos): o `reverb_gain` 1,0, o "sutil" 0,7 e
     o "catedral" 1,4 para o dono ouvir (Q43); as linhas por tag dos materiais nossos (estofado 0,1 de refletividade e 1,5 de oclusão;
     plástico 0,4 e 0,5; papel 0,2 e 0,3; borracha 0,15 e 0,8; cerâmica 1,0 e 1,0 [pesq-som §3.9]); a rajada em 0 no `sound_rates` até a
     S2 tocá-la na abertura.
  3. **A medida do custo:** o `performance_logging`, a mesma rota na metrópole e no metrô, com e sem o mod, 5 min cada, com a máquina
     sozinha; aprova se a perda média de FPS ficar abaixo de 10%; senão, 24 raios e 3 rebatidas; o plano B é o Sound Physics Perfected.
  4. **A prova do eco:** o RT60 de um estalo no quarto pequeno, no salão, no túnel do metrô, contra o ar livre (a captura da E1); os passos e
     a criatura dentro e fora.
  5. **A ficha** em `docs/modpack/` e a linha no catálogo; o aviso do Linux com o JACK para a página (a P1).
- **Toca:** M-som (a config no `pack/`), a ficha e o catálogo. **Não muda:** nenhum código nosso (o mod é de fora).
- **Contratos:** as tags da S0; a rajada da S2; o manifesto da P1.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a versão alpha; o custo nas metrópoles densas (a cópia do mundo de 4 chunks); a rajada com o eco da sala; nenhuma issue com o
  Iris achada (não testado).
- **Custo:** alvo 25, teto 40 M eq; ~4 a 8 h; 0 a 1 build; 2 rodadas (a medida e o som gravado).
- **Pronto quando:** o eco nas salas medido (o RT60 dentro maior que fora); o custo abaixo do teto; a config no pack; o doc 23 (o eco).

#### S2 — O vento que não se repete e o humor das ruínas
- **Pedido:** "trabalhar na ambientação sonora, no sentido de o barulho do vento não ser repetitivo" (`:86-87`).
- **O que existe (FATO):** o `vento.ogg` de 12 s no laço automático de 4 biomas (`BiomasAtmosfera.java:27-28`), ~300 repetições por hora, no
  volume cheio também dentro de casa; as rajadas só nas tempestades (`Ceu.java:174-186`); o `lab/gera_sons.py` (ruído filtrado, a semente
  fixa, o ffmpeg em libvorbis q4 mono, `:66-108`, `:129-139`); o humor `ambient.cave` nos 5 biomas; a música do jogo toca no ermo
  (`Minecraft.java:2447`) [lev-som §1; pesq-som §1, §2, §5].
- **Entra:**
  1. **O gerador** (`lab/gera_sons.py`): a cama em 16 a 24 segmentos de 20 a 40 s com as pontas suaves (estéreo, `stream`); as gêmeas de
     dentro (passa-baixa de ~500 a 800 Hz); o assobio em laços de durações primas (31, 37 e 43 s); as rajadas, 24 a 48 curtas e mono; a
     loudness igualada; uma semente por arquivo; só ruído.
  2. **O motor no cliente da Atmosfera** (`ClientTickEvents.END_CLIENT_TICK`): a cama trocada pelo nosso relógio, com o cruzamento de ~4 s e o
     sorteio sem repetir as 4 últimas; a de dentro pela exposição (o `canSeeSky` nos olhos, a distância e as direções do `distanciaAteOCeu`,
     `Ceu.java:93`, `:136-150`); o assobio com o tom (0,8 a 1,3) e o volume (0 a 0,4) por ruído suave; as rajadas por Poisson, com posição, a
     8 a 20 blocos na direção do vento, ou na abertura quando dentro; a altura (mais vento no alto dos prédios), o bioma (a paleta), a
     tempestade e a noite (mais grave); o vento cai 6 a 12 dB em 2 a 4 s quando o `Medo` sobe; o pico de 4 canais de streaming.
  3. **Sai** o `setAmbientSound(VENTO)` de `BiomasAtmosfera.java:27-28`; os ids dos fundos novos com o prefixo `ambient.`.
  4. **O humor das ruínas** (`setMoodSound`, sem código no jogo): estalos da estrutura, entulho caindo longe, o vento pela fresta; por código
     (ruído); nada de gota d'água.
  5. **A música:** fica como está (Q44); a troca pronta (uma `Music` vazia à noite, `SoundEvents.EMPTY`) para a resposta do dono.
- **Toca:** A-s (`SonsAtmosfera`, o `sounds.json`, os .ogg, `BiomasAtmosfera` (só a linha do som), o `Ceu` (só a parte dos sons), o motor
  novo no cliente), L-so (`lab/gera_sons.py`). **Não muda:** os mixins do céu e da neblina (a família A-r, dos gráficos).
- **Contratos:** o `Medo` (o núcleo, escrito pela V5 e pela V6); a rajada na abertura com a S1.
- **Provas:** JUnit (o sorteio sem repetir; a exposição; o Poisson); a medida (a autocorrelação do envelope numa gravação de 10 min no ermo:
  nenhum pico de repetição no período de nenhuma camada; hoje o pico é o de 12 s); a rodada de som (o ermo, dentro de casa, o alto de um
  prédio, a tempestade, a noite); o dono ouve no fim.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** o canal de streaming que falta deixa o som mudo, sem erro no jogo publicado (medir pela F3 e pelo log de desenvolvimento); o
  laço sem posição no volume cheio dentro de casa (a exposição resolve); o tamanho (< 10 MB para tudo da Alpha, a conta [pesq-som §5.7]).
- **Custo:** alvo 50, teto 75 M eq; ~10 a 14 h; 1 a 2 builds; 2 rodadas.
- **Pronto quando:** a gravação de 10 min sem repetição medida; o vento abafado dentro; o humor nosso; o doc 07 e o 23 (o vento).

### 3.5 Os gráficos (G0 a G3)

Ler antes, em toda frente dos gráficos: [lev-cliente] (inteiro), [pesq-shaders] (inteiro), [pesq-pacote §2.3 a §2.5], e as lições
a-face-paralela-pega-a-luz-do-vizinho, duas-faces-no-mesmo-plano-piscam, o-decalque-no-ar e a-noite-de-mentira-pede-profundidade.

#### G0 — O FPS de base, a guarda, o Sodium e o Iris no jogo de teste
- **Pedido:** "o jogador ser capaz de controlar como se fosse um videogame da vida real" (`:92-93`): a base para os degraus.
- **O que existe (FATO):** o FPS nunca medido (`docs/design/estudos/rota-nova/plano.md:970-972`); cada veículo de 2 a 4 desenhos por quadro
  até 128 ou 256 blocos (`CarroRenderer.java:56-57`, `:205-230`); a guarda (`GuardaDoQuadro.java:39-53`, lida); a luz das faces e o piscar
  conferidos sem o Sodium; o dev nunca rodou com o Sodium nem com o Iris; a máquina: a Radeon 680M integrada, 1 GB reservado, a tela de 60 Hz
  [lev-cliente §3 a §5].
- **Entra:**
  1. **O FPS de base, antes de tudo** (com o `medir_fps` da E1, a máquina sozinha): 3 cenas fixas (o ermo ao meio-dia; uma avenida da
     metrópole com veículos; a noite com a tempestade), 60 s cada, no padrão do jogo (12 chunks, Detalhado); a mediana, o p95 e o 1% mais
     lento.
  2. **O conserto da guarda:** limpar o conjunto também no `AFTER_SETUP` (2.4); o teste puro da guarda (dois "quadros" seguidos com um
     `setupRender` entre eles); a alternativa pelo `IrisApi.isRenderingShadowPass()` numa classe-ponte, só se a prova pedir.
  3. **Com o sim do dono (Q60):** o Sodium 0.5.13 e o Iris 1.7.6 no `runClient` (a chave `-Pdevilsden.render` da R-A); o FPS das 3 cenas de
     novo; as regressões (a luz da face rente da ferrovia, o sorteio da variante do trilho, os translúcidos, a neblina da manhã, a tempestade
     de areia, o céu fechado, o tremor, as águas tingidas, os carros desenhados com a escala −1).
  4. **Com o shader cru do Photon `b7a37418`** e a sombra dos BEs ligada (a configuração de fábrica do Iris): a passagem de nível (a cancela),
     os postes e as fitas (os fios) e um avião, visíveis na imagem e não só na sombra.
- **Toca:** rend-g (`GuardaDoQuadro`), dev (os roteiros `alpha-g0*.txt`). **Não muda:** os mixins da Atmosfera.
- **Contratos:** o `medir_fps` da E1; os números de base vão à G3 (os degraus) e à V1 (o custo da criatura).
- **Provas:** as fotos lado a lado (sem nada, com o Sodium, com o Iris e o shader) nos pontos que o jogo achou; os CSV de FPS; nenhum erro de
  mixin no log.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** a guarda que ainda some (a alternativa pela API); a luz da via com o Sodium (a lição da face paralela); o FPS baixo demais na
  680M (o plano B do shader, o MakeUp).
- **Custo:** alvo 35, teto 55 M eq; ~6 a 10 h; 1 build; 3 rodadas.
- **Pronto quando:** o FPS de base anotado; a guarda consertada e provada com a sombra; as regressões conferidas; o doc 24 (a base).

#### G1 — O "Devils Den Shaders": a base
- **Pedido:** "A gente pode já usar algum recurso de shader que esteja disponível na internet, baixar isso e criar o nosso próprio" (`:96-97`).
- **O que existe (FATO):** as licenças (2.4); o Photon em `b7a37418` com 4 perfis, a sombra dos BEs só no ultra, o upscaling temporal e o
  conserto para o Iris 1.7; os arquivos do Iris (`config/iris.properties`, `shaderpacks/<nome>.txt`), os perfis (`profile.NOME`, a tela com
  `<profile>`, o `shaders/lang/*.lang`); os uniforms `fogStart`, `fogEnd`, `fogColor` e `skyColor` [pesq-shaders §3 a §5].
- **Entra:**
  1. **O fork** do Photon no commit `b7a37418` (nunca puxar depois do `2f54e66b`) em `pack/shaderpacks/DevilsDenShaders/` (a pasta,
     versionada; o Iris aceita pasta, e a tecla R recarrega), com o nome nosso, o `LICENSE` MIT original e o `CREDITOS.txt` com o commit de
     origem. Conferir que o "método do viés da sombra" que o README credita ao Complementary é reimplementação e não código copiado.
  2. **Os perfis** BAIXO, MEDIO, ALTO e ULTRA (`shaders/lang/pt_br.lang` e `en_us.lang`); `shadowBlockEntities=false` em todos; sem os programas
     do Nether.
  3. **A Atmosfera debaixo do shader:** quando o `fogEnd` for bem menor que o alcance, a neblina linear do jogo por cima, pelos uniforms; o
     céu fechado dos raios secos pelo `skyColor`.
  4. **A noite do terror:** a lua fraca, a luz mínima do céu baixa, a luz da mão (`heldBlockLightValue`); a medir com o dono (Q25).
- **Toca:** G-sh (`pack/shaderpacks/DevilsDenShaders/`).
- **Contratos:** a G3 entrega o zip e escreve o `.txt` do perfil; a G2 continua o visual; a Atmosfera não muda.
- **Provas:** abre nos 4 perfis sem erro de compilação no log; as fotos antes e depois (a manhã, a tempestade de areia, dentro de casa, a
  noite); os aviões, as cancelas e os fios visíveis; o FPS de cada perfil nas 3 cenas.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** o GLSL é tecnologia nova no projeto; o Photon pesado demais no BAIXO da 680M (o plano B); a noite escura demais (injogável).
- **Custo:** alvo 50, teto 75 M eq; ~10 a 14 h; nenhum build inteiro; 3 rodadas.
- **Pronto quando:** os 4 perfis com a Atmosfera e a noite; o FPS medido; o doc 24 (o shader).

#### G2 — O visual do Devils Den no shader
- **Pedido:** "gráficos mais realistas" (`:91`).
- **Entra:**
  1. **A cor:** a correção dessaturada e quente de cinza e poeira (Q51), a névoa de cinza no horizonte, a chuva ácida com a textura que já
     existe (`mods/atmosfera/src/main/resources/assets/minecraft/textures/environment/rain.png`).
  2. **Os nossos blocos:** o `block.properties` gerado por um script do lab (`lab/gera_propriedades_do_shader.py`) a partir dos registros dos
     mods (o formato aceita `namespace:nome` e o estado): o metal reflete, o vidro sujo e o quebrado são vidro, as águas contaminada e
     radioativa são água, o fogo verde e o magma brilham.
  3. **A criatura e os itens:** o `entity.properties` (a criatura; o úmido pelo especular, se o fork ler o mapa) e o `item.properties` (a
     tocha e a lanterna).
  4. **As regressões** no ULTRA e no BAIXO: o decalque no ar debaixo da sombra, o piscar das faces, a UV fora do quadro.
- **Toca:** G-sh, L-gp (o script do lab).
- **Contratos:** os registros de todos os mods (só lidos); a criatura da V1.
- **Provas:** as fotos lado a lado (o metal, o vidro, as águas, a criatura de noite) e o FPS dos perfis de novo.
- **Regra de antes e digitais:** nenhuma geração muda (o script do lab só lê os registros).
- **Riscos:** a correção de cor que escurece demais a noite; o `block.properties` velho quando um mod ganha bloco (o script roda de novo no
  merge, como os outros gerados); o especular da criatura que o fork não lê (fica o preto fosco).
- **Custo:** alvo 40, teto 60 M eq; ~8 a 12 h; 0 a 1 build; 2 rodadas.
- **Pronto quando:** o visual aprovado pelos olhos nas pranchas; o doc 24 (o visual).

#### G3 — O menu "Qualidade gráfica"
- **Pedido:** "qualquer jogo que você baixa hoje na Steam, por exemplo, você consegue configurar a qualidade dos gráficos, do mais baixo até
  o mais alto [...] do mais realista ao mais básico" (`:92-94`).
- **O que existe (FATO):** as opções do jogo e os ganchos (`Options.java`, o `set` do `graphicsMode` sem o `allChanged`, `:182-195`; o
  `save`, `:1310`); o Sodium (`SodiumClientMod.options()`, `SodiumGameOptions.writeToDisk`); a API do Iris (`isShaderPackInUse`,
  `isRenderingShadowPass`, `openMainIrisScreenObj`, `getConfig().setShadersEnabledAndApply`); o `ScreenEvents.AFTER_INIT` e o
  `Screens.getButtons` (`Screens.java:41`); o `GlUtil.getRenderer()` (`GlUtil.java:19-29`); a simulação decide o nascer
  (`ServerLevel.java:1543-1545`; `IntegratedServer.java:96-105`); o YOSBR (copia só o que falta) [pesq-shaders §5, §6; pesq-pacote §2.5].
- **Entra:**
  1. **O mod `devilsden_graficos`** (o casco da R-A): o botão "Qualidade gráfica..." na `OptionsScreen` (sem mixin); a tela com os 5 degraus
     em botões grandes, o atual marcado ("Personalizado" se mexeu à mão), o FPS do momento, "Mais opções de vídeo" e "Ajustes finos do
     shader".
  2. **Os degraus** (a tabela da 2.4): as opções do jogo (o `allChanged()` à mão), o Sodium pela ponte, o Iris pela API e pelo `.txt` do
     perfil, o nome do pacote pelo código interno numa ponte; tudo só quando o mod está carregado; a distância dos veículos e dos fios pelo
     `Desenho` do núcleo.
  3. **A simulação e a distância das entidades fixas** em todos os degraus (Q49).
  4. **A primeira abertura:** a tela "Escolha a qualidade gráfica" com a sugestão pela placa; sem o arquivo `config/devilsden/graficos.json`,
     ela aparece; até a escolha, sem shader (Q47).
  5. **A entrega do shader:** o `DevilsDenShaders.zip` montado da pasta da G1 dentro do jar do mod, copiado para `shaderpacks/` se faltar,
     com o nome fixo; o mod confere na abertura se o pacote configurado existe e, se não, aponta para o nosso (Q48).
  6. **Os padrões pelo YOSBR** (`pack/config/yosbr/`): o `options.txt` com `version:3465` e só as chaves que importam (o degrau padrão); o
     `config/iris.properties` (`shaderPack=DevilsDenShaders.zip`, `enableShaders=false` até a escolha, `disableUpdateMessage=true`).
- **Toca:** G-me (`mods/graficos`), M-cfg (`pack/config/yosbr/`). **Não muda:** os desenhistas (o gancho `Desenho` é da R-A).
- **Contratos:** o shader da G1 e da G2; os números da G0; a P1 leva o YOSBR e o mod no manifesto.
- **Provas:** JUnit (o arquivo dos degraus válido; a simulação nunca muda); a rodada dos degraus: as 3 cenas × 5 degraus, o FPS na 680M com a
  máquina sozinha, as fotos lado a lado; o degrau aplica sem reiniciar; a primeira abertura numa pasta de jogo nova.
- **Regra de antes e digitais:** nenhuma geração muda.
- **Riscos:** o código interno do Iris e do Sodium (seguro enquanto o pack ficar no 1.7.6 e no 0.5.13, os últimos: isolado em pontes); o
  YOSBR pulando a cópia se o app criar o `options.txt` antes (a conferir na instalação limpa); a tecla K do Iris; a recompilação a cada troca.
- **Custo:** alvo 45, teto 65 M eq; ~8 a 12 h; 1 a 2 builds; 2 rodadas.
- **Pronto quando:** os 5 degraus aplicam e têm o FPS medido; a primeira abertura funciona numa pasta nova; o doc 24 (o menu).

### 3.6 A publicação (P0, P1)

Ler antes: [lev-cliente §1, §7 a §9], [pesq-pacote] (inteiro), `docs/curseforge/00-curseforge.md`, `01-o-pacote.md`, `02-pagina-e-texto.md`
e a memória [[curseforge-modpack]].

#### P0 — O pacote consertado e o projeto de mod
- **Pedido:** "para que a gente já consiga publicar algo para o jogador realmente abrir e jogar um jogo que tem alguma coisa" (`:104-105`).
- **O que existe (FATO):** o zip leva os 6 mods em `overrides/mods` e a Fabric API pelo manifesto com o arquivo 9295874 (`lab/monta_modpack.py:30`),
  que hoje é o da 26.3; a página do projeto 1774805 dá 404; o artigo da CurseForge recusa mod de fora em `overrides/mods`; só o Release
  aparece no app; a página tem de ter o inglês primeiro; o script não confere se o jar é do commit atual (os de hoje são de 06/11); o script
  e a porta estão fora do Git [lev-cliente §1; pesq-pacote §1].
- **Entra:**
  1. **O Fabric API 8784061** no script e no doc (a trava, Q56).
  2. **O script** (depois do commit da R-A): a trava de que cada jar é do commit atual; a versão dos mods 0.2.0 (`mods/gradle.properties:19`);
     a `MODS` com as criaturas e os gráficos.
  3. **O projeto de mod "Devils Den":** um jar com os 8 módulos dentro pelo `include` do Loom (o compilador decide se o `include` entre
     subprojetos funciona no nosso build); a página em inglês primeiro (o nome, o resumo de uma frase, a descrição funcional, o changelog), a
     licença ARR, o avatar 400 × 400 (já existe: `logo-400.png`); pronto para o dono enviar já, com o sim dele (Q58): a moderação corre em
     paralelo ao resto da Alpha.
  4. **A página do pack** com o inglês primeiro e o português embaixo; sem "Nenhum mob comum" nem a noite do Fear The Reaper; a criatura, o
     loot e os gráficos; o tamanho do Carros e a RAM pelo medido (o 6 GB de hoje não tem medida).
- **Toca:** M (`lab/monta_modpack.py`, `docs/curseforge/`), o `build.gradle` raiz só para o jar único (pela reserva, se precisar).
- **Provas:** o jar único abre no jogo de teste (o log com os 8 módulos); o zip de teste com o 8784061 importado na instância nova (a P1).
- **Regra de antes e digitais:** nenhuma geração muda (o jar único só junta os módulos).
- **Riscos:** o `include` entre subprojetos que o Loom não aceita (a saída é um projeto por mod, Q58); o script e a porta da CurseForge com
  outra sessão como dona (a R-A combina antes); os IDs da CurseForge mudam com as versões novas (conferir de novo na montagem).
- **Custo:** alvo 20, teto 30 M eq; ~3 a 6 h; 1 build (o jar); nenhuma rodada.
- **Pronto quando:** o jar único e a página do mod prontos; o sim do dono pedido; o doc da CurseForge atualizado.

#### P1 — A Alpha montada, provada e enviada
- **Pedido:** idem.
- **Entra:**
  1. **O build do main final** pela vaga e o zip local (o `monta_modpack.py`), só para o teste.
  2. **A instalação limpa** numa instância NOVA do app da CurseForge (o roteiro de 9 passos do [lev-cliente §7.2]): o dono clica o "Import"
     (Q61); a memória da instância em 4, 6 e 8 GB; o log; um mundo novo; o `/tp` a uma metrópole; o `/clima evento`; o F3 e o F3+L; uma noite
     com a criatura; o loot; os 5 degraus; o eco. Nunca a instância do outro pack nem a memória global do app.
  3. **O pack no app** (a regra da moderação: o manifesto do export, nunca à mão): o perfil novo com a Fabric API, o Sodium, o Iris, o Sound
     Physics, o YOSBR e o nosso mod aprovado (pelo "Add More Content"); o `config/yosbr/` copiado; o Export marcando só o `config/yosbr`; a
     RAM recomendada pela medida.
  4. **O servidor dedicado:** um `runServer` de fumaça com os nossos módulos e a Fabric API: sobe, a criatura nasce, o loot abre (Q62).
  5. **A versão** 1.1.0-alpha, "Devils Den Alpha 1.1", do tipo Release (Q59); o changelog em inglês e em português ("comece um mundo novo").
  6. **Os créditos:** o Photon (o `LICENSE` MIT dentro do jar dos gráficos), o Sound Physics (GPL-3.0), os sons (o arquivo de créditos), o
     aviso do Linux com o JACK.
  7. **O envio, só com o sim do dono, na hora:** o mod primeiro, depois o pack.
- **Toca:** M.
- **Provas:** o log da instância limpa sem erro; a noite, o loot e os degraus na instância; o servidor de fumaça; o manifesto do export
  conferido contra a lista da 2.5.
- **Riscos:** a moderação (duas filas, sem prazo); o YOSBR e o `options.txt` criado antes pelo app; o arquivo de shader trocando de nome.
- **Custo:** alvo 35, teto 55 M eq; ~6 a 10 h; 1 build; 1 rodada e a instalação.
- **Pronto quando:** a instalação limpa e o servidor provados; o pacote no app; o sim do dono e o envio; o `docs/curseforge/` e a memória.

### 3.7 A autoauditoria (AA)

- **Pedido:** a lógica aprovada: "a lista, a variação medida, as fotos, a autoauditoria" ([[decoracao-aprovada-replicar]]); "o jogador, ele
  tem que ter medo da noite" (`:39`).
- **Entra:**
  1. **O medidor cheio:** todas as listas (as criaturas, o loot, o som, os gráficos) conferidas no mundo e nas medidas, com o alvo de zero
     cortes; o censo (0 baús); as noites medidas de novo com tudo junto (a criatura, o loot, o som, o shader).
  2. **Os consertos** devolvidos aos MESMOS agentes (o SendMessage).
  3. **A revisão independente** (um workflow só de leitura, ~12 agentes, ~3 M na decoração): ela achou o que os testes verdes escondiam
     [lev-processo §5.2]; e a reverificação.
  4. **A noite do dono** (Q26): a rodada à mão pelo passo `entregar` (o roteiro termina sem fechar o jogo e devolve o teclado e o mouse,
     `docs/arquitetura/05-ferramentas-de-teste.md:37`): ao anoitecer, perto de uma cidade, com o loot da Alpha e o degrau que ele escolher;
     o agente escreve a lista do que olhar; as ressalvas dele viram pacotes.
  5. **As pranchas** do dono numa leva só (as criaturas, o loot, o som, os degraus), e o salvamento (o fsck, o bundle, a memória).
- **Toca:** só leitura nas famílias de todas; os consertos voltam às frentes donas; os docs e a memória pelo integrador.
- **Provas:** o medidor cheio verde; o censo; as noites medidas com tudo junto; o servidor dedicado de fumaça (com a P1); a noite do dono.
- **Riscos:** os testes verdes que escondem defeito (a revisão independente achou 9 na decoração); o conserto que anda a digital de outra
  frente (o trem remede); a noite do dono na fila dele (no vão da cota).
- **Custo:** alvo 55, teto 80 M eq (a revisão e a reverificação, ~5 M, dentro); ~10 a 16 h; 2 a 3 builds; 2 a 3 rodadas.
- **Pronto quando:** a lista inteira conferida; a revisão e a reverificação resolvidas; a noite do dono feita e as ressalvas em pacotes.

---

## 4. A ordem e o paralelo

### 4.1 As famílias de arquivo e os donos

O molde é a tabela das famílias da rota nova (`plano.md:291-306`) e a do [lev-processo §3.1], refinada pelas frentes deste plano. A frente
diz, no pedido, TODAS as famílias que trava; a trava é `vagas/familia-<nome>` (o B0.3).

| família | os arquivos | os donos, na ordem | a regra |
|---|---|---|---|
| **dev** | `DevilsDenDev` (o registro), `mods/dev/build.gradle`, `mods/settings.gradle`, o `fabric.mod.json` do dev, a lista do `SaisTest` | só a R-A | quente: um commit só |
| **dev-rot** | `Roteiro`, `ExecutorRoteiro`, `RoteiroTest` | a E1 | as frentes só USAM os passos |
| **dev-gt** e **dev-*** | os GameTests (um arquivo por frente); os `Comandos*`, `Vitrine*` e `IrNa*` de cada frente | a própria frente | cada um nos arquivos dele |
| **N** (o núcleo) | `som/Material`, `som/SonsDosMateriais`, `Medo`, `Desenho`, as tags `som/*` | a R-A cria; a S0 enche o som | os outros só chamam |
| **V-e** | `CriaturaDoVirus`, `goals/*` | V0 → V4 | |
| **V-d** | `DiretorDaNoite`, `EstadoDaNoite`, os parâmetros, o registro | V0 (o esqueleto) → V5 | |
| **V-g** | `Genoma`, `Genomas`, `Fenotipo`, `Assinaturas` | V0 (o contrato) → V2 | conta pura |
| **V-c** | `ModeloDaCriatura`, `DesenhistaDaCriatura`, `BibliotecaDePecas`, as texturas | V0 (o provisório) → V1; a V2 e a V3 só nos arquivos delas (`AplicaFenotipo`, `AnimadorDaCriatura`, as animações geradas) | a V2 e a V3 rodam juntas, em arquivos diferentes |
| **V-som** | `SonsDaCriatura`, o `sounds.json` do mod, os .ogg, os créditos | V6 | |
| **L-v** | `lab/gera_criatura.py`, `lab/criaturas/corpo.py` e `lab/previa_criaturas.py` (V1); `lab/criaturas/partes_*.py` (V2); `lab/criaturas/acoes.py` (V3) | um arquivo, uma frente por vez | o `lab/video/criatura.py` só se lê |
| **L-t** | `lab/gera_loot.py` e as tabelas | L0 (a L1 e a L2 pedem tabela nova à L0, ou depois dela) | no merge, roda-se de novo o gerador |
| **T** | os dados da Terra: as receitas e o baú bônus | L0 | o `SemMobsComunsMixin` e as listas vazias: ninguém mexe |
| **D-r** | `Mobilia`, `BlocosDaDecoracao` | só a R-A (os ganchos) | quente ("todo bloco novo no fim do enum", `lista.md:1713`) |
| **D-g**, **D-gu** | `Mobiliar`, `Guardados`, `GuardadoBlockEntity`, `BlocoGuardado`, os 4 pontos dos `Interiores*`; `GuardaDaMobilia` | L1 | |
| **D-ma** | `MateriaisDaMobilia` | S0 | |
| **C-g** | `CarroBlockEntity`, `BlocoCarro`, `ParteDoCarro`, `BlocoMiudo`, as 4 linhas do `Estacionar`, as tabelas por tipo | L2 | o `TipoDeCarro` fica de fora |
| **C-r** | `BlocosCarros` | S0 | quente |
| **Ru-s**, **Ru-mil** | os auxiliares de som dos `Blocos*.java` das Ruínas; o bloco da caixa militar | S0; a parte 2 da L1 depois da S0 | o mesmo `BlocosMilitares` |
| **rend**, **rend-g** | o `CarroRenderer`, o `CancelaRenderer` e o `FiosRenderer` (só o gancho); a `GuardaDoQuadro` | a R-A; a G0 | |
| **A-s** | `SonsAtmosfera`, o `sounds.json`, os .ogg, a linha do som do `BiomasAtmosfera`, a parte dos sons do `Ceu`, o motor novo | S2 | |
| **A-r** | `NeblinaMixin`, `CeuNubladoMixin`, `TremorMixin`, o resto do `Ceu` | ninguém (o shader lê os uniforms) | só com o integrador |
| **L-so**, **L-ma**, **L-an**, **L-gp** | `lab/gera_sons.py`; `lab/materiais_da_decoracao.py`; os analisadores; o gerador do `block.properties` | S2; S0; E1; G2 | |
| **G-sh** | `pack/shaderpacks/DevilsDenShaders/` | G1 → G2 | |
| **G-me** | `mods/graficos` | G3 | |
| **M**, **M-cfg**, **M-som** | `lab/monta_modpack.py`, `docs/curseforge/`, `docs/modpack/`; `pack/config/yosbr/` (as opções e o Iris); a config do Sound Physics | R-A (o commit) → P0 → P1; G3; S1 | um dono por vez no script |
| **docs** | o 21 (V), o 22 (L), o 23 (S), o 24 (G), o 05 (E1), o 07 (S2), o 09 (L2), o 14 (L1); o 04, o `00-mapa.md` e o catálogo | as frentes nos docs delas; a R-A e o integrador nos de todos | as notas dos pacotes entram pelo trem |

- **Os cruzamentos certos** [lev-processo §3.2]: o loot e o som no registro da decoração e do Carros (resolvidos pelos ganchos da R-A: a S0
  escreve o `MateriaisDaMobilia` e o `BlocosCarros`; a L1 o `GuardaDaMobilia`; a L2 o `C-g`); o vento e os gráficos na Atmosfera (A-s e
  A-r, arquivos diferentes); o `GuardadoBlockEntity` (a L1) chama o `SonsDosMateriais` (a S0) pelo núcleo.
- **Os gerados** (o lang, as tags, os modelos): fica a versão do main e roda-se de novo o gerador da frente que entra (a regra §7.4 da
  decoração 3); o maquinista do trem faz isso.

### 4.2 O que trava o quê

| a frente | começa quando | trava quem |
|---|---|---|
| R-A | agora | V0, G3 e P0 (os cascos, os ganchos, o commit da porta da CurseForge); o `Medo` da S2 e o `MateriaisDaMobilia` da S0 entram por merge |
| B0 | agora | o trem (B0.1), quando houver 3 pacotes prontos |
| E1 | agora | a medida da G0 e da V1 (o `medir_fps`, em ~3 h); as capturas da V3, da V4 e da S0 a S2 (a `gravar`, o som) |
| V1 | agora (o lab); o Java depois do merge da V0 | V2 e V3 (o formato da biblioteca e os ossos no main) |
| L0 | agora | L1 e L2 (os ids e as tabelas no main) |
| S2 | agora | nada (o `Medo` só se lê) |
| G0 | agora (o código); a prova com o sim (Q60) e o `medir_fps` | G1 (o Iris no jogo de teste e a guarda) |
| V0 | o 1º commit da R-A (~1 h) | V4, V5, V6 (a classe, o esqueleto do diretor, os ganchos) e o Java da V1 |
| S0 | na 1ª vaga (o lab); o Java depois da R-A | a S1 (as tags, depois) |
| V4, V5, V6 | o merge da V0 | a calibração da V5 espera a V4 e a V1 no main |
| L1, L2 | o merge do tronco da L0 | a AA |
| S1 | o sim do download | a P1 (a config) |
| G1 | a G0 e o sim (o Photon) | G2; a entrega da G3 |
| G3 | a R-A (o casco); as pontes depois da G0 | a P1 (o YOSBR, o mod) |
| V2, V3 | o merge do tronco da V1 | a V5 (a memória); a AA |
| P0 | a R-A (o commit do script) | a P1; o projeto de mod (o sim do dono) |
| AA | todas as frentes de conteúdo no main | P1 |
| P1 | a AA e o projeto de mod aprovado | o envio (o sim do dono) |

**O caminho crítico:** R-A → V0 → V1 (o Java) → V2 e V3 → a calibração da V5 → AA → P1 → a moderação. São ~6 degraus de ~8 a 14 h:
~2,5 a 4 dias de relógio sem paradas, mais a pista pesada e o dono.

### 4.3 A pista pesada, o trem e a estação

- **FATO** [lev-processo §4.1, §4.2; [[vaga-um-build-por-vez]]]: um build inteiro por vez (a `vaga1`), de 65 a 76 min (mais 60 se o Carros
  cair pelo teste de tempo); dois juntos passaram de 4 h 20 min; nenhum build começa com a rodada de fotos aberta (a trava
  `cliente-modpack`); a rodada leva de 20 min a 1,5 h, e o roteiro para em 20 min; na onda 4, de 2 a 6 builds e de 7 a 10 rodadas por
  frente, e ~1 build em 3 morreu.
- **O trem** (B0.1): a cada ~6 h, ou com 3 a 6 pacotes prontos, UM build inteiro para todos; o pacote nunca roda o build inteiro (roda os
  testes dos mods dele na vaga leve). Os ~26 a 35 builds das frentes viram ~10 a 14 trens.
- **A estação** (a E1): uma rodada em lote por trem, com as listas de tiros dos pacotes; as pranchas automáticas; os olhos. As rodadas que
  pedem a máquina SOZINHA (as noites medidas da V5, o FPS da G0, da G1, da G3 e da V1, o som gravado da S0, da S1, da S2 e da V6: ~11 a 13 h
  no total) vão nas janelas entre os trens, com a sessão de vídeo avisada pelo SendMessage (a `cliente-video` livre, sem render no Blender).
- **A conta:** ~12 trens × (~70 min de build + ~60 min de rodada) ≈ 26 h; mais ~12 h de medidas sozinhas; mais ~2 h da instalação limpa:
  **~35 a 45 h de pista pesada**, ~7 a 9 h por dia em 5 dias. Sem o trem, ~70 h (não caberia).
- **O disco** (37 GB livres): os worktrees sem as fotos e sem o vídeo; as capturas, os WAV e os mundos fora do OneDrive, com um teto por
  frente; os mundos `teste_*` apagados a cada rodada (o `rodada_em.sh`); nada sai do disco sem o sim do dono (a D5).

### 4.4 A primeira leva (agora)

1. **O integrador**, em ~1 h: o 1º commit da R-A (os 2 cascos e os ganchos) e o hash nos pedidos; as travas e o quadro (B0.3, B0.5); a
   mensagem única ao dono (a lista dos downloads, Q60, e as perguntas com os padrões).
2. **Os 6 pacotes** (o teto da D3 pelo "o mais rápido possível"; a D3 dizia começar com 4: o integrador sobe ou desce pela medida da memória,
   das falhas e da cota):
   - **V1** (o lab já: a conversão e a prévia; o Java depois da V0);
   - **L0** (as tabelas, as receitas, o baú bônus, o censo);
   - **S2** (o gerador e o motor do vento);
   - **G0** (a guarda já; o FPS de base com o `medir_fps`; o Iris com o sim);
   - **E1** (o `medir_fps` primeiro, em ~3 h);
   - **V0** (com o commit da R-A).
3. **Na 1ª vaga** (um pacote nas fotos ou no julgamento): a **S0**; depois, pela ordem do caminho crítico: V4, V5, V6, L1, L2, G1 (com o sim),
   S1 (com o sim), G3, P0, V2, V3, G2.
4. **O que nunca roda junto:** duas frentes na mesma família; o build inteiro e a rodada; duas medidas da máquina sozinha.

### 4.5 O relógio da cota

- **FATO:** a semanal em 11% às 20:50 de 19/11 (renova em 26/11 às 17:00); esta frota de planejamento ainda roda; o uso extra desligado; o
  reinício gratuito do dono vale aos 100% ([[semana-dupla-19-a-26-11]]).
- **A conta (estimativa):** com 6 pacotes e o integrador, a semanal deve subir de ~3 a 5 pontos por hora (o medido com 1 a 4 frentes foi de
  1,3 a 3,2 [lev-processo §5.3]). O 1º 100% cai entre a tarde de 20/11 e a madrugada de 21/11; a mira é de dia (das 09:00 às 22:00, a D4):
  aos ~90%, o aviso ao dono; aos 97%, a pausa segura; o dono aperta o reinício; o `get_usage` confere a data da renovação.
- **A 2ª cota acaba antes da renovação:** no mesmo ritmo, os ~100 pontos se vão em ~20 a 33 h, entre 21 e 23/11; sem o uso extra, a obra para
  na pausa segura e volta em 26/11 às 17:00 (+100 pontos). O integrador põe nesse vão o que é do dono: ouvir os sons e os presets do eco,
  jogar a noite, responder as perguntas, clicar o "Import". Ligar o uso extra é decisão e dinheiro do dono; o agente nunca o liga.
- **O ritmo da noite:** de madrugada, a fábrica põe a pista pesada (os trens, as noites medidas) e segura os pacotes novos, para o 100% não
  cair com o dono dormindo.
- **A régua se refaz** com o 1º lote: o `get_usage` no começo e no fim de cada pacote e o `custo_da_frente.py` em cada transcrição; o
  calendário refeito e dito ao dono a cada 25% da cota e antes de cada cota acabar ([[estimar-custo-antes]]).

---

## 5. As perguntas ao dono

Cada uma tem o padrão, que vale até a resposta; nenhuma trava o começo. Vão numa mensagem só (a R-A), na ordem em que importam.

**As criaturas**

| Q | a pergunta | o padrão |
|---|---|---|
| Q1 | O visual de partida é a criatura do Trailer 3 (o acerto de 23/10/2026: blocos pretos, 5 ou 6 braços, o tronco quebrado, a cabeça girada, sem olhos)? Em 22/10 o senhor não escolheu entre blocos e orgânico. | sim, em blocos, como no trailer |
| Q2 | No jogo ela é um vazio preto mesmo perto da tocha (como na visão noturna do trailer) ou pega a luz como o resto do mundo, cinza-escura? | quase preta e fosca, pegando a luz (a "pele meio escura"); o úmido, no shader |
| Q3 | Além do humanoide quebrado, as formas em aranha (só braços) e arrastada (sem pernas) entram na Alpha? A erguida, a emendada e a "pilha" de corpos fundidos, depois? Duas cabeças ou nenhuma, raras? | sim às três primeiras e às cabeças raras; o resto depois |
| Q4 | Restos do hospedeiro fundidos na massa (a forma de uma bota, de um capacete), tudo preto? | não na Alpha |
| Q5 | Rastejando, a do trailer ocupa ~2 × 2,5 m e as portas têm 1 bloco: ela se espreme (o corpo atravessa um pouco a parede) ou nasce menor? | se espreme: a caixa ≤ 0,9 de largura sempre |
| Q6 | A altura de pé: os ~2,4 a 2,5 m dos textos ou os 2,2 m medidos na pose? | o medido, com o tamanho de 0,7 a 1,4 pelo genoma |
| Q7 | Andar no teto entra na Alpha (é o mais caro: o jogo não tem essa física)? | não: a emboscada parada no teto entra; andar no teto, depois |
| Q8 | A atordoada volta a MESMA na mesma noite, e cada noite traz criaturas novas? | sim às duas; nada fica no save |
| Q9 | O sol só a expulsa (ela se enterra) ou a destrói? | expulsa |
| Q10 | O calor inclui a lava, o magma e o fogo verde, e a fogueira do jogo (que nunca apaga) a repele? Da 5ª noite, ela pode apagar a tocha e a fogueira no caminho, com aviso? | sim, num raio de 4 a 6 blocos; sim, da 5ª noite |
| Q11 | A frequência: contato já na 1ª noite (uma caçada curta em ~50% das noites), uma por noite da 3ª, duas da 8ª, e a noite seguinte a uma morte mais calma? | sim; a medida acerta os números |
| Q12 | A tocha (e a lanterna) NA MÃO do jogador espanta a criatura, como no Trailer 3? | sim, pela regra do servidor (≤ 8 blocos) |
| Q13 | A tempestade com trovão conta como noite (o jogo a trata assim)? | não: só o relógio |
| Q14 | De dia, o jogador pode achar uma criatura escondida (parada) no metrô ou numa caverna? | não: elas não existem de dia |
| Q15 | Ela pode quebrar o que o jogador construiu? | só a porta de madeira (da 5ª noite) e o vidro; nunca os blocos duros nem o que o mundo gerou; respeita o `mobGriefing` |
| Q16 | Quantas ao mesmo tempo? | 1 caçando; +1 espreitando da 5ª noite; 2 caçando da 8ª |
| Q17 | Quando ela alcança o jogador: o dano até morrer, ou a "infecção" da lore (um estado que piora até o amanhecer ou a cura)? | o dano (3 a 6 por golpe; a armadura conta); a infecção depois |
| Q18 | No Pacífico, nada nasce (como os monstros do jogo)? | sim; só os sinais de som |
| Q19 | A cama ainda marca o ponto de renascer (só não deixa dormir)? E as camas da decoração seguem só decoração? | sim às duas |
| Q20 | Quem renasce de noite ganha uma trégua curta? | 20 a 40 s |
| Q21 | O susto de tela (a imagem e o grito na cara)? | não: o susto vem do mundo |
| Q22 | A "seleção" (as criaturas da noite seguinte mais fortes contra o truque que o jogador mais usou; leitura do agente sobre a lore)? | não na Alpha |
| Q23 | A mão de 7 dedos do close vira um evento raro no jogo (a mão na porta)? | depois da Alpha |
| Q24 | O jogador nasce no ermo, num lugar qualquer (a vila mais perto a ~1 km, pela conta; a 1ª noite em ~10 min 27 s). Fica assim? | fica |
| Q25 | Quão escura é a noite: só a tocha e a lanterna mostram o caminho, ou a noite "de filme"? A lanterna em cone no shader? | a noite de filme, escura, com a luz da mão no shader; sem shader, a do jogo; o cone depois |
| Q26 | O senhor joga uma noite no fim (a rodada à mão), e as ressalvas viram pacotes? | sim, uma vez, na AA |

**O loot**

| Q | a pergunta | o padrão |
|---|---|---|
| Q27 | Onde o senhor viu os baús de madeira com itens: num mundo novo, num mundo antigo (antes de 16/10/2026) ou nas fotos do M3d? Hoje o baú vira o móvel (que abre na tela do baú) na geração. | tratar como o mundo antigo ou a tela parecida; o censo prova 0 |
| Q28 | "Puramente espadas, armadura e comida": o papel, a tocha, a pederneira, o balde, as sementes e as pepitas saem do loot? (A tocha e a fogueira saem da madeira morta; a lanterna, do ferro derretido.) | saem |
| Q29 | O escudo conta? E o arco, a besta e o machado? | o escudo sim; o resto não |
| Q30 | Até onde vão: madeira, pedra, ferro, couro e malha, sempre gastas? Diamante e ouro no raríssimo da base? | até o ferro e a malha; sem diamante nem ouro |
| Q31 | Todos os móveis que "teoricamente guardam" (a lista: estantes, prateleiras, gôndolas, gavetas, mesas com gaveta, carrinhos, caixas, lixeiras, mochilas, malas, bolsas) passam a ter loot? | todos, com chance |
| Q32 | As malas, as bolsas e as mochilas: abrem numa tela ou "se vasculham" (os itens caem e ela fica aberta)? | vasculhar |
| Q33 | Todo veículo tem chance de loot? O avião por seção (o porão, a cozinha de bordo)? | sim; de 15 a 45% com loot pelo tipo; o avião por seção |
| Q34 | Os móveis que hoje nascem vazios passam a ter loot? Com que chance? | os fechados, 20 a 35%; o destruído com menos |
| Q35 | Tirar a receita só do baú ou também do barril e do baú com armadilha? Uma receita nossa no lugar? | os três; sem receita nova (os guardados postos à mão servem de baú) |
| Q36 | A base militar, a indústria e o metrô (hoje sem loot) entram? | sim |
| Q37 | A busca com tempo (segurar o botão 1 a 4 s, com barulho) ou a tela na hora? | na hora |
| Q38 | A fartura configurável (escassa, padrão, farta)? | não na Alpha |
| Q39 | No servidor com vários jogadores, o loot é dividido (como no jogo) ou por jogador? | dividido |
| Q40 | A comida de 200 anos (a carne podre, a batata venenosa) entra? | sim, rara |
| Q41 | O baú bônus desligado sempre, mesmo marcado na criação do mundo? | sim |

**O som**

| Q | a pergunta | o padrão |
|---|---|---|
| Q42 | Os sons da criatura do ElevenLabs: em qual plano o senhor os gerou? O modpack na CurseForge conta como uso comercial para o senhor? Assinar um plano pago e gerar de novo, ou trocar por gravações livres (CC0, que o senhor baixa)? | os do zip só no jogo de teste até a resposta; sem ela, a voz montada com os sons do jogo por referência |
| Q43 | O Sound Physics Remastered (GPL-3.0, pelo manifesto) entra no pack? E a força do eco, depois de ouvir: "sutil", "padrão" ou "catedral"? | sim; "padrão" |
| Q44 | A música do Minecraft (que toca no ermo a cada 10 a 20 min, também de noite) fica, sai à noite ou dá lugar a uma nossa? | fica; a troca pronta |
| Q45 | O material de cada móvel sai da conta do gerador e o senhor vê só a lista das dúvidas? Pisar na papelada, nos cacos e no lixo faz barulho? | sim às duas |
| Q46 | O vento cai até o silêncio quando a criatura chega perto, e fica mais grave à noite? O AmbientSounds fica fora (traz pássaros) e o Presence Footsteps também? | sim; os dois fora |

**Os gráficos**

| Q | a pergunta | o padrão |
|---|---|---|
| Q47 | O Mínimo sem shader nenhum serve como "o mais básico"? Na primeira abertura, a tela de escolha com a sugestão pela placa? | sim às duas; sem shader até a escolha |
| Q48 | O shader nosso vai dentro do nosso mod (copiado para a pasta na 1ª abertura) ou como projeto próprio na CurseForge? | dentro do mod |
| Q49 | O jogo trava a distância de simulação e a das entidades em todos os degraus, para o terror ser igual para todos? | sim |
| Q50 | A base do shader: o Photon (o último commit MIT) e não o Complementary (que pede código "escrito por humano" no derivado)? | o Photon |
| Q51 | O visual pós-apocalíptico: cinza e poeira dessaturados, ou outra referência (um filme, um jogo)? | cinza e poeira |
| Q52 | Mods de desempenho além do Sodium (ImmediatelyFast, FerriteCore, ModernFix, Entity Culling) entram se a medida provar o ganho sem defeito? | sim, um por vez, medido |
| Q53 | Os pulsos de Escuridão perto da caçada (o efeito do Warden, que escurece a tela), respeitando a opção de acessibilidade do jogo? | sim |
| Q54 | A luz na mão sem shader (o LambDynamicLights, licença própria)? | não: o shader faz a luz da mão |

**A publicação**

| Q | a pergunta | o padrão |
|---|---|---|
| Q55 | Com a criatura na Alpha, o Fear The Reaper muda de papel (por exemplo, a segunda fase do terror)? | o nome fica para um lançamento futuro; nada muda agora |
| Q56 | O Fabric API do manifesto: o doc diz 9295874 = 0.92.12+1.20.1 (30/10/2026); a CurseForge hoje diz 9295874 = 0.165.0+26.3 e 8784061 = 0.92.12+1.20.1. Vale o 8784061? | o 8784061 |
| Q57 | O arquivo "Devils Den Alpha 1.0" de 30/10 foi aprovado, recusado ou segue em "Processing"? (Só o senhor vê o painel e o e-mail.) | tratar como não publicado |
| Q58 | Os nossos mods viram um projeto de mod público na CurseForge, um só ("Devils Den", com os módulos dentro)? Enviar já, para a moderação correr junto? | um só; o agente prepara e o senhor envia quando der o sim |
| Q59 | A Alpha jogável é a versão 1.1.0-alpha, "Devils Den Alpha 1.1", do tipo Release (aparece no app para todos), com a página em inglês primeiro e a RAM recomendada pela medida? | sim |

**O processo**

| Q | a pergunta | o padrão |
|---|---|---|
| Q60 | O sim para baixar: o Sodium 0.5.13, o Iris 1.7.6, o Photon no commit `b7a37418`, o Sound Physics Remastered e o YOSBR (o nome, a fonte, o tamanho e a licença de cada um vão na mensagem)? | nada se baixa antes do sim; as frentes começam pelo que não depende disso |
| Q61 | O teste da instalação limpa: o senhor clica o "Import" no app da CurseForge (~2 min), ou autoriza o agente a fazer pelo controle do computador? | o senhor clica |
| Q62 | A Alpha precisa provar o multijogador (o servidor dedicado sobe, a criatura e o loot funcionam nele)? | sim, num teste de fumaça |
| Q63 | A sessão de vídeo deixa de renderizar no Blender nas janelas das medidas de FPS e de som? | o integrador pede pelo SendMessage e espera |
| Q64 | Até 6 pacotes juntos (a D3 dizia começar com 4)? E o disco (37 GB livres): o integrador lista o que pode sair? | sim, até 6 pela medida; nada sai do disco sem o sim |

---

## 6. Os riscos e a contenção

| o risco | a contenção |
|---|---|
| **O FPS na 680M** (os veículos sem nível de detalhe, a sombra, as criaturas de ~150 caixas): nunca medido | a G0 mede antes de tudo; o nível de detalhe da criatura; a distância dos veículos por degrau (o `Desenho`); `shadowBlockEntities=false`; o plano B do shader; os mods de desempenho só pela medida (Q52) |
| **As cancelas, os fios e os aviões invisíveis com a sombra** (a guarda) | o conserto de uma linha na G0, provado com a sombra ligada antes de qualquer foto com shader; a alternativa pela API do Iris |
| **A moderação da CurseForge** (os jars em `overrides/mods`, o Fabric API errado, o arquivo Alpha invisível, a página em português) | a P0 cedo: o projeto de mod enviado já (com o sim), o 8784061, o Release, o inglês primeiro; duas filas por versão no calendário |
| **A licença dos sons do ElevenLabs** | o gate da V6: fora do zip publicado sem a resposta (Q42); a reserva com os sons do jogo por referência; o arquivo de créditos; a música de terceiros nunca |
| **A criatura é tecnologia nova** (o 1º mob, o GameTest, o modelo por indivíduo, a animação assada) | o tronco antes das folhas; +50% no alvo; o GameTest e a vitrine cedo; a parte 2 declarada; a GeckoLib fora |
| **A "aveia"** (diferente nos números, igual no olho) e o traço de todos virando padrão | a assinatura grossa, a memória por jogador, a prancha de silhuetas e a do jogo julgadas pelos olhos; nenhum traço em 100% |
| **O terror que vira frustração ou rotina** (presença demais, a espiral da morte, a 1ª noite vazia) | o bastidor, a escalada, a graça ao renascer; as noites medidas; a noite do dono; os parâmetros num arquivo de dados |
| **A trapaça que vira o "macete"** | a lista das trapaças da V4, cada uma com o GameTest; a noite do dono |
| **O escuro do cliente não é confiável** (o brilho, o monitor) | o terror vem do servidor: a luz dos blocos, o som, os pulsos de Escuridão (Q53) |
| **O volume do loot** (comida demais apaga o medo; de menos, mata de fome sem animais nem água) | a chance por móvel; os pontos de comida medidos por tabela (± 20%); o gasto real nas noites medidas e na noite do dono |
| **O baú que sobra** | a rede de segurança da L1, as receitas e o baú bônus fora, o censo do mundo (0 numa amostra que tinha baús) |
| **O inventário do veículo vazando ao cliente ou sumindo ao quebrar** | a etiqueta fora do `getUpdateTag`; o teste do pacote do chunk; quebrar derrama |
| **Os arquivos quentes** (o registro da decoração e do Carros, o dev, o `build.gradle`) | os ganchos da R-A num commit só; as travas das famílias; o trem com os gerados rodados de novo |
| **A pista pesada e a máquina sozinha** (a sessão de vídeo no Blender) | o trem e a estação; as janelas das medidas combinadas pelo SendMessage; a vaga solta pelo PID morto |
| **A cota acaba antes de 26/11 às 17:00** (o uso extra desligado) | o caminho crítico primeiro; o aviso aos 90% e a pausa segura aos 97%; o vão usado nas tarefas do dono; o calendário refeito a cada 25% |
| **A régua de 5 a 8,3 M eq por ponto** | o 1º lote mede de novo (o `get_usage` por pacote e a transcrição) |
| **O 1º 100% de madrugada** | o ritmo da noite (a pista pesada, nenhum pacote novo); a fábrica espera o dono acordar |
| **A rede e o PC** (a internet caiu em 06/11; o PC desligou em 11/11) | o WIP commitado a cada passo; a retomada pelo SendMessage; os builds `--offline`; o dono deixa o PC na tomada e sem suspender (a D5) |
| **A Atmosfera sumindo debaixo do shader** (a neblina é jogabilidade) | o fork lê os uniforms (a G1); as fotos da manhã, da areia e das cinzas com o shader |
| **A simulação mudando o terror pela placa** | fixa em todos os degraus (Q49) |
| **O código interno do Iris e do Sodium** | as pontes isoladas; a linha do 1.20.1 está congelada (não muda debaixo de nós) |
| **O custo do Sound Physics nas metrópoles** e a versão alpha | a medida (< 10% de perda); 24 raios e 3 rebatidas; o 1.4.10 e o Perfected como reservas |
| **O canal de streaming que falta** (o som mudo, sem erro) | o motor do vento com o pico de 4 canais; a F3 e o log de desenvolvimento nas rodadas |
| **A criatura no save** (o acúmulo) | todas cavam ao amanhecer; a contagem viva ao meio-dia depois de 3 noites = 0 |
| **Os roteiros antigos de zero entidade** | a regra `criaturasDaNoite` desligada neles (só 2 entram na noite) |
| **O main sujo de outras sessões** | a R-A combina o commit da porta da CurseForge; os worktrees saem de commits |
| **O disco** (37 GB livres) | o sparse sem fotos e vídeo; as capturas com teto por frente; nada sai sem o sim |
| **Os textos públicos desatualizados** (o Reel 01, a página) | a P0 reescreve a página; o Reel 01 é da sessão de vídeo: o integrador avisa |
| **O mundo velho** (o loot e a criatura só nos chunks novos) | o changelog: "comece um mundo novo"; as fotos e os testes em mundo novo |
| **O tempo do dono vira fila** (ouvir, jogar, clicar, responder) | nenhum passo do meio depende dele; tudo numa mensagem e no vão da cota |
| **A ambientação guardada com premissas novas** (os móveis com loot, os sons, o shader) | a memória [[ambientacao-guardada-para-depois]] já manda conferir; o doc de cada família registra o que mudou |

---

## 7. As fontes

- **O pedido e o processo:** `docs/design/03-alpha-jogavel.md` (inteiro); `docs/design/estudos/rota-nova/plano.md` (`:1-120`, `:203-451`, a F1
  em `:529-646` como o molde do pedido completo); `docs/design/estudos/rota-nova/semana-dupla.md` (inteiro).
- **Os relatórios desta pasta, lidos inteiros:** `levantamento-processo.md`, `levantamento-criatura.md`, `levantamento-entidades.md`,
  `levantamento-loot.md`, `levantamento-som.md`, `levantamento-cliente-e-pacote.md`, `pesquisa-mob-fabric.md`, `pesquisa-terror.md`,
  `pesquisa-shaders.md`, `pesquisa-som.md`, `pesquisa-loot.md`, `pesquisa-pacote.md`. As URLs da web estão neles.
- **A memória** (`C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`): `MEMORY.md`,
  `pedido-alpha-jogavel`, `ambientacao-guardada-para-depois`, `cota-semanal-ate-75`, `semana-dupla-19-a-26-11`, `sem-mobs-comuns`,
  `sem-fogo-nem-lava`, `virus-noturno-e-dia-z`, `lancamentos-e-trailers`, `loot-overhaul-futuro`, `ordem-depois-do-m4a2`,
  `decoracao-aprovada-replicar`, `nada-com-cara-de-padrao`, `medido-no-jogo-vale`, `narracao-pelo-elevenlabs`, `curseforge-modpack`,
  `vaga-um-build-por-vez`, `estimar-custo-antes`, `plano-max-5x`, `duas-instancias-do-minecraft`.
- **A lore** (só leitura): `docs/lore/02-o-virus-noturno.md`.
- **O código, lido nesta sessão:** `mods/ruinas/src/client/java/com/devilsden/ruinas/client/GuardaDoQuadro.java` (inteiro);
  `mods/decoracao/src/main/java/com/devilsden/decoracao/Mobiliar.java:130-160`, `:236-310`; o jogo 1.20.1 pelo `python lab/fonte_mc.py`
  (`ChunkAccess.java:150-160`; a busca `getBlockEntitiesPos`); o jar do jogo (`data/minecraft/recipes/iron_nugget_from_smelting.json`,
  `lantern.json`, `campfire.json`, `torch.json`, `flint_and_steel.json`, `charcoal.json`); `docs/curseforge/00-curseforge.md:1-40`; a lista de
  `docs/arquitetura/`.
- **As medidas desta sessão (19/11/2026, ~20:50):** o `get_usage`; o `git log` e o `git status`; o `tasklist` do java; a pasta
  `C:\Users\pedro\.devilsden-build\vagas\`; o `df` do disco C:.
- **O que não foi feito:** nada compilou nem abriu o jogo; nada foi baixado; nenhum arquivo do projeto mudou além deste; a pasta
  `_Produtor de Conteúdo LinkedIn/` não foi lida.

Vizinhos: [[../../03-alpha-jogavel]] · [[../rota-nova/plano]] · [[../rota-nova/semana-dupla]]
