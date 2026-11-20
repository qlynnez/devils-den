# A Alpha jogável: o jeito de trabalhar das frentes (o levantamento do processo)

atualizado: 19/11/2026
cobre: o processo que o dono aprovou na decoração parte 3 (a rota nova §2.3 e §3.0, a semana dupla, as memórias da cota, da vaga, do custo e das duas instâncias, as lições) adaptado às 4 frentes da Alpha: o pedido comum, as famílias de arquivo, as regras do build, das fotos e dos testes com os números, a régua do custo e a incerteza dela, e as 43 lições que valem

Levantamento só de leitura, feito em 19/11/2026 (~19:58 a ~20:45) por um agente da frota de planejamento da Alpha. Nada rodou no
Gradle nem no jogo, e nada mudou no projeto além deste arquivo. **FATO** é o que foi lido, medido ou citado (caminho:linha; a memória pelo
nome, entre colchetes duplos). O resto é **PROPOSTA** deste agente. As palavras do dono vão entre aspas.

---

## 0. Em uma página

- **O que fica.** O jeito aprovado em 14/11/2026, com "muito mais variações do que o esperado" ([[decoracao-aprovada-replicar]]):
  - a pesquisa e a lista com as linhas;
  - um subagente do começo ao fim;
  - as peças depois das de antes;
  - o medidor e nada com cara de padrão;
  - as fotos;
  - a autoauditoria com a revisão independente no fim.

  As regras do dono continuam, com duas leituras novas:
  - "nenhum mob comum" segue valendo para os mobs do jogo: só as nossas criaturas nascem;
  - "nada se mexe" deixa de valer só para as criaturas. Os props e os veículos seguem parados, e abrir é a tela do inventário, sem
    animação.
- **O que muda:**
  1. **A cota.** A Alpha não tem o teto de 75%. O limite é o físico: a pausa segura aos ~97% e o reinício gratuito, que o dono aperta aos
     100%. Dizer o custo e medir continua.
  2. **A prova.** Só o loot muda a geração do mundo (o baú sai da `Construcao`), e só ele leva a regra de antes. Nas criaturas, no som e
     nos gráficos, a prova é que TODAS as digitais de antes saem exatas.
  3. **As rodadas.** A foto parada não prova o que se mexe, o que se ouve nem o que se configura. Entram:
     - a noite medida;
     - a rodada de som;
     - a rodada de presets;
     - a prova do loot pelo censo e pelo save;
     - o jogo do dono, no fim.
  4. **As coisas de fora** (o Sodium, o Iris, o shader pack e talvez um mod de som):
     - o download só com o sim do dono;
     - a licença conferida;
     - a ficha em `docs/modpack/`;
     - a dependência baixada uma vez, na reserva, porque o build da vaga e a rodada rodam `--offline`.
- **As famílias (PROPOSTA):**
  - **as criaturas:** um mod novo (o servidor, o cliente e o lab delas);
  - **o loot:** as tabelas, a `Construcao`, os guardados da decoração, o Carros que guarda e as mochilas das obras;
  - **o som:** os sons do clima e o som novo;
  - **os gráficos:** os presets e o shader, o render do clima e o pack.

  Dois cruzamentos são certos:
  - o loot e o som batem no registro da decoração (`BlocosDaDecoracao.java:38-40` e o `Mobilia`) e no do Carros (`BlocosCarros`);
  - o vento e os gráficos ficam no mesmo mod, a Atmosfera, mas em arquivos diferentes, e dá para separar.
- **Os números:**
  - **o build inteiro:** de 65 a 76 min em 14/11/2026, mais 60 min quando o Carros é refeito pelo teste de tempo;
  - **um por vez:** dois juntos passaram de 4 h 20 min, e nenhum começa com a rodada aberta;
  - **a rodada de fotos:** de 20 min a 1,5 h; o roteiro para em 20 min;
  - **na onda 4:** de 2 a 6 builds e de 7 a 10 rodadas por frente; ~1 build em 3 morreu.

  A pista pesada é uma só, e é ela que trava, não os tokens.
- **A régua:**
  - **a conta:** M eq = 1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída;
  - **por ponto:** de ~5 a ~8 M eq. O 5 foi medido no Max 5x, e o `get_usage` de hoje diz "Ultra";
  - **por linha:** de 1,4 a 5,5 M eq nas frentes da decoração 3;
  - **a incerteza:** o projeto nunca fez o 1º mob, o GameTest, o motor de som nem um mod de render no pack. PROPOSTA: +50 a 100% nessas
    frentes até a 1ª medida.
- **O relógio:**
  - **agora:** a semanal estava em 7% às 20:20 de 19/11/2026 (4% às 19:51) e renova em 26/11 às 17:00;
  - **o 1º 100%:** no ritmo medido das frentes (1,3 a 3,2 pontos por hora), cai entre a madrugada de 21/11 e a noite de 22/11;
  - **a mira:** o relógio tem de levar o 100% para o dia (o padrão da D4: das 09:00 às 22:00).
- **As lições:** 43 das 75 tocam este trabalho (seção 6). As mais pesadas:
  - o som orgânico não sai do código;
  - a conta não é o mundo e um zero na medida é defeito;
  - a ficha idêntica derruba o medidor e o detalhe de todos vira padrão;
  - a face paralela pega a luz do vizinho (conferida sem o Sodium);
  - o modelo invertido inverte a rotação;
  - as três das fontes do 1.20.1.

---

## 1. O que se leu e se mediu hoje (FATO)

### 1.1 O pedido e o que o dono disse do jeito

- **O pedido inteiro:** `docs/design/03-alpha-jogavel.md:16-107`; os 4 pedidos em uma linha cada, `:111-119`.
- **O jeito, nas palavras dele:** "entrar no modo de planejamento, planejar [...] do passo a passo, já começar a fase de implementação e
  não se preocupar com a cota de tokens, porque eu quero que isso seja realizado, feito e finalizado o mais rápido possível" (`:105-107`).
- **O que o agente principal registrou** em [[pedido-alpha-jogavel]] (19/11/2026):
  - lançar a primeira leva sem esperar o dono, e as perguntas vão com o padrão, sem travar;
  - "O teto de 75% não vale para a Alpha [...]. Ainda assim, dizer o custo e medir cada frente";
  - "Um subagente por frente, do começo ao fim, e as regras do dono";
  - "O envio à CurseForge só sai com o sim do dono, na hora".

  A trava de coerência dele não achou conflito real. As memórias que o pedido toca: [[sem-mobs-comuns]], [[sem-fogo-nem-lava]],
  [[virus-noturno-e-dia-z]], [[lancamentos-e-trailers]] e [[loot-overhaul-futuro]].
- **A semana dupla mudou de dono** ([[semana-dupla-19-a-26-11]], o parágrafo de 19/11/2026): "a fábrica proposta serve à Alpha. A D1 [...]
  e a D6 [...] caíram; a D2 a D5 valem para as frentes da Alpha, com os padrões". Os padrões (`docs/design/estudos/rota-nova/semana-dupla.md:394-401`):
  - **D2:** um subagente por pacote, com o build e as fotos como serviços: sim;
  - **D3:** começar com 4 pacotes ao mesmo tempo e subir pela medida, até 6;
  - **D4:** o 1º 100% das 09:00 às 22:00;
  - **D5:** nada sai do disco sem o sim do dono.
- **A cota** ([[cota-semanal-ate-75]], 19/11/2026): "Para a Alpha não há teto de 75%; o limite é o físico da conta (o reinício gratuito aos
  100% [...]). Dizer o custo e medir continua."

### 1.2 A cota e a máquina (medido em 19/11/2026)

- **O `get_usage` às 20:20:**
  - o plano é "Ultra" e só a semanal aparece, sem a janela de 5 h;
  - a semanal de todos os modelos está em 7% e renova em 26/11/2026 às 16:59:59 de Brasília;
  - o uso extra está desligado.

  Às 19:51 ela estava em 4% ([[pedido-alpha-jogavel]]). São 3 pontos em ~29 min com esta frota de 18 agentes rodando, ~6 por hora; a
  resolução é de 1 ponto, e as outras sessões do dono podem ter gastado junto.
- **A máquina:** o Ryzen 7 7735HS (8 núcleos, 16 threads) e 22,7 GB (`docs/arquitetura/01-ambiente.md:12-13`). A placa de vídeo é só a
  integrada: o Windows mostra "AMD Radeon(TM) Graphics" com 1 GB, a 680M de [[estimar-custo-antes]].
- **O disco C:** 38 GB livres de 475 (93% usado), o mesmo de 14/11/2026 (`semana-dupla.md:121-122`).
- **A pista pesada, às ~20:15:** nenhum `java.exe` rodando e a pasta `C:\Users\pedro\.devilsden-build\vagas\` vazia. Está livre.
- **O main, no `874c9e02`, não está limpo:**
  - no `git status` do começo desta sessão: os modificados `CLAUDE.md`, `docs/arquitetura/00-mapa.md`, `lab/t_docs.py` e os do
    `.obsidian`; os não versionados `docs/design/03-alpha-jogavel.md`, `docs/curseforge/`, `lab/monta_modpack.py`,
    `docs/video/reels/trailer-03-terror/` e um zip em `docs/video/`;
  - minutos depois, também `docs/design/00-capitulos.md`, `docs/design/02-roteiro-capitulo-1.md` e
    `docs/design/estudos/rota-nova/LEIA.md` modificados.

### 1.3 O código que as frentes vão tocar

| o tema | o que existe hoje | a fonte |
|---|---|---|
| a criatura | nenhum mob: nenhum `extends Monster`, `Mob`, `PathfinderMob` ou `LivingEntity` nos 7 mods (o grep de 19/11/2026); os veículos são blocos com BlockEntity, desenhados por um `BlockEntityRenderer`; a criatura será a 1ª entidade viva do projeto | `CarroRenderer.java:54`; `DevilsDenCarrosClient.java:14` |
| o "nenhum mob comum" | o `SemMobsComunsMixin` (33 linhas) desliga o phantom, a patrulha, o gato, o cerco e o mercador; as listas de spawn dos biomas estão vazias. Sem dormir, o phantom continua fora | doc 06:233-234; [[sem-mobs-comuns]] |
| os testes | JUnit "de lógica pura (sem Minecraft rodando)"; o GameTest não aparece em nenhum `.gradle`, `.json` ou `.java` de `mods/`, mas está na Fabric API 0.92.12 e liga com `-Dfabric-api.gametest` | `mods/build.gradle:33`; `FabricGameTest.java:26`; o `package-info.java:59-74` dele |
| o 1.20.1, conferido pelo `python lab/fonte_mc.py` | não há o `/tick` (0 `class TickCommand`), e o mob para com o `NoAI`; o sol só queima a céu aberto (`canSeeSky`) e não na chuva; o sono tem o `EntitySleepEvents.ALLOW_SLEEPING`; o dado de entidade tem o `LONG`; o mob não caça o jogador invulnerável (o criativo) | `Mob.java:410`, `:464`, `:1390-1401`; `EntitySleepEvents.java:64`; `EntityDataSerializers.java:37`; `Player.java:868-870`; `MeleeAttackGoal.java:82` |
| o baú do jogo | só a `Construcao` das Ruínas põe o baú e o barril do jogo, com a tabela e a semente. A decoração troca cada um pelo móvel guardado do cômodo, com o MESMO loot, mas só onde a região deixa escrever: senão nada muda e o baú do jogo fica. Os móveis que o `Interiores` põe nascem vazios | `Construcao.java:433-436`, `:350`; `Guardados.java:14-22`, `:42`; `Mobiliar.java:248-256`; doc 14:66-70 |
| as tabelas do loot | 15 arquivos (de bombeiros a shopping), gerados pelo `lab/gera_loot.py` | `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/`; doc 01:109 |
| o som dos blocos | na decoração, só madeira ou metal; nas Ruínas, 11 tipos (34 METAL, 18 WOOL, 18 WOOD, 6 GRAVEL, 6 GLASS...); no Carros, METAL e WOOL (o grep de 19/11/2026) | `BlocosDaDecoracao.java:38-40` |
| o vento | o `vento.ogg`, de 12 s, "que emenda sem pulo"; o projeto tem 6 OGG, feitos por código | doc 07:117; `lab/gera_sons.py` |
| o render | o pack não tem mod de terceiros: o zip leva os 6 mods nossos e a Fabric API pelo manifesto; os modelos da ferrovia feitos em código são modelos de bloco comuns, "nada de FabricBakedModel, nada de Indium" | `lab/monta_modpack.py:18`, `:30`; `ModelosDosTrilhos.java:61-66` |
| o desempenho do render | cada veículo é desenhado sozinho a cada quadro até 128 blocos, sem nível de detalhe, e o FPS nunca foi medido | o plano da rota nova, a B5: `docs/design/estudos/rota-nova/plano.md:970-972` |
| a luz dos modelos | conferida no jogo puro e no Indigo; "O Sodium não está no pack: a regra dele não foi conferida no código" | a lição a-face-paralela-pega-a-luz-do-vizinho |
| o céu e a neblina | 3 mixins no cliente da Atmosfera: o `NeblinaMixin`, o `TremorMixin` e o `CeuNubladoMixin` | `devilsden_atmosfera.client.mixins.json` |
| a criatura de referência | o Blender da sessão de vídeo: as massas, a espinha quebrada, o braço a meio crescer, as formas A, B e C, o IK de 4 braços e 2 pernas, 6 ações | `lab/video/criatura.py`; doc 01:151 |
| a lore (intocável) | "muito sensível a calor e à luz: à exposição solar, à de lanternas e a qualquer fonte de luz"; "só saem à noite. Elas se enterram, ficam escondidas em estruturas" | `docs/lore/02-o-virus-noturno.md:30-31` |
| o mod novo | entra no `include` do `settings.gradle`, nas dependências e no `loom.mods` do `mods/dev/build.gradle` e na tabela do doc 04; no pack, na lista `MODS` | doc 04:28-29; `lab/monta_modpack.py:18` |

---

## 2. (a) O pedido comum das frentes da Alpha

O molde é o §3.0 da rota nova (`plano.md:358-450`), que veio da lista §7.1 da decoração 3 (`docs/design/estudos/decoracao3/lista.md:1641-1662`).

### 2.1 Regra a regra: o que continua, o que muda e o que entra

| o § 3.0 | a regra de hoje | na Alpha |
|---|---|---|
| 1. o subagente | um do começo ao fim; o integrador revisa as fotos e devolve ao MESMO agente | CONTINUA. Vale por pacote, com o build inteiro e as fotos como serviços da fábrica (a D2, padrão "sim"). Os olhos e o maquinista do trem são agentes de serviço |
| 2. o ramo | o worktree sai do main limpo do dia; só os arquivos das famílias da frente | CONTINUA. A reserva limpa o main antes do 1º worktree (1.2) |
| 3. o build | durante a frente, só os mods tocados; o inteiro no fim, pela vaga, um por vez | CONTINUA. NOVO: a dependência de fora se baixa uma vez, na reserva (o build é `--offline`) |
| 4. o custo | o alvo e o teto em M eq; as esperas de até 4 min; o contexto enxuto; o teto é da frente | CONTINUA. MUDA: sai o teto semanal de 75%; fica o limite físico |
| 5. as de antes | a `RegraDaX` atrás das peças; as digitais de antes exatas; os sais pelo grep; o tipo no fim do enum | SÓ NO LOOT, que muda a geração. Nas outras três, a prova é mais forte: TODAS as digitais de antes exatas, sem regra de antes. Os sais e o enum continuam |
| 6. as regras do dono | a lista do dono | ADAPTADA (a 2.2) |
| 7. o medidor | de 20 a 60% dos lugares, até 80% no que define o lugar, λ ≤ 0,5 por caminhada, o censo do lugar raro, o medido vale | MUDA DE OBJETO: a ficha da criatura e os gêmeos; o loot por tipo de contêiner; o som e os gráficos por cena |
| 8. as fotos | o roteiro num mundo novo; de perto; dentro com a visão noturna; os pontos que o jogo achou | CONTINUA para o que se vê parado. NOVO: as rodadas da 4.3 |
| 9. os docs | o doc da família; as linhas ao integrador; o `t_docs.py` passa | CONTINUA. NOVO: um doc por família nova (21 a 24, PROPOSTA) e as fichas dos mods de fora em `docs/modpack/` |
| 10. antes de lançar | dizer o custo; a admissão até 75%; a em andamento termina; parar a ~95–97%; o resumo nos 75% | MUDA: saem a admissão e o resumo dos 75%. Ficam o custo dito, a reserva feita, a pausa segura aos ~97% e o reinício só pelo dono |
| 11. nenhum corte calado | a linha "não feito", com o porquê; o contrato vai ao integrador antes de virar corte | CONTINUA. Os contratos da Alpha estão na 3.2 |
| 12. o tamanho | nenhuma frente acima de 90 M eq no topo; a parte 2 declarada de 80 a 90 | CONTINUA. As frentes de tecnologia nova entram já em pacotes, o tronco antes das folhas |
| 13. os tipos do Carros | o `ALCANCE_DA_RUA`; a tabela da `Mistura` pelo ordinal | SÓ SE o loot criar um tipo de veículo, o que não deve: o inventário vai no `CarroBlockEntity` |
| 14. a chave da rota nova | o mundo novo separado do velho | NÃO SE APLICA: a rota está guardada e a chave nunca foi feita. PROPOSTA: a nota da versão pede um mundo novo |
| 15. a máquina sozinha | toda medida de tempo ou de FPS | CONTINUA e CRESCE: o FPS dos presets, o tempo do tick com N criaturas e o som gravado |
| NOVA 16 | — | o servidor dedicado: o que roda no servidor passa nele na integração final |
| NOVA 17 | — | os mods de fora: o sim do dono, a versão exata, a licença, a ficha |
| NOVA 18 | — | o som orgânico vem de gravação ou de gerador, com a licença conferida, nunca do código |
| NOVA 19 | — | o jogo do dono fecha a frente das criaturas |

### 2.2 As regras do dono na Alpha

| a regra (a fonte) | na Alpha |
|---|---|
| nada de fogo nem de lava; "nada aceso" ([[sem-fogo-nem-lava]], [[medido-no-jogo-vale]]) | CONTINUA no que o mundo gera: nenhum bloco de fogo nem de lava. O fogo que o jogador usa contra a criatura é jogo, não geração, pela leitura do agente principal ([[pedido-alpha-jogavel]], a trava de coerência) |
| nada flutuando (a lição o-pendurado-preso-de-verdade) | CONTINUA nos blocos e nos móveis que passam a guardar. PROPOSTA: a criatura nasce apoiada no chão |
| água nenhuma ([[agua-nao-gerada]]) | CONTINUA |
| nenhum mob comum ([[sem-mobs-comuns]]) | CONTINUA para os mobs do jogo: o `SemMobsComunsMixin` e as listas vazias ficam. Só as nossas criaturas nascem (a memória, 19/11/2026). A prova é a contagem dos mobs da área, que o `contagem.json` do `/dd mapa` traz (doc 05:57-58) |
| letras, números, símbolos e cores livres; nenhuma marca real ([[letras-e-simbolos-liberados]]) | CONTINUA no mundo. Os mods de fora levam o crédito que a licença deles pede |
| nada com cara de padrão ([[nada-com-cara-de-padrao]]) | VIRA O CENTRO: "nunca a mesma criatura duas vezes", e o vento "não repetitivo". Vale também para o loot: nem todo móvel guarda algo, e nem o mesmo |
| a peça aberta mostra o de dentro | CONTINUA |
| ~200 anos em todo material ([[decoracao-aprovada-replicar]]) | CONTINUA no mundo e nos móveis que guardam. Os itens são os do jogo, como o dono pediu. A criatura é viva, sem o envelhecimento |
| nada se mexe; as animações por último ([[ordem-depois-do-m4a2]]) | NÃO VALE para as criaturas: andar, caçar, cair atordoada e voltar é o pedido. CONTINUA para os props e os veículos: abrir é a tela do inventário, e a animação de abrir segue guardada ([[ambientacao-guardada-para-depois]] §3). Nenhuma turbina girando (rota nova) |
| a lore intocada ([[lore-intocavel]]) | CONTINUA. A criatura segue `docs/lore/02-o-virus-noturno.md` |
| reaproveitar 100% | CONTINUA (a lista vem logo abaixo da tabela) |
| nenhuma restrição inventada ([[sem-restricoes-inventadas]]) | CONTINUA: a escolha de design entra como PROPOSTA |
| NOVA (o pedido 1) | sem dormir; só à noite; caça o jogador; quase imortal (atordoa e volta); fraca ao fogo, ao calor e ao sol; nunca a mesma. A lore soma "qualquer fonte de luz" ([[pedido-alpha-jogavel]]: "a luz conta") |
| NOVA (o pedido 2) | nenhum baú de madeira do jogo no mapa; o loot nos móveis que guardam e em qualquer veículo; só comida, espadas e armaduras do jogo, sem armas de fogo |
| NOVA (o pedido 3) | o eco e a reverberação nos lugares fechados (os passos e a criatura); o vento que não se repete; o som de cada material |
| NOVA (o pedido 4) | a qualidade "do mais realista ao mais básico", "como se fosse um videogame da vida real"; pode partir de um shader pronto e virar o nosso |
| NOVA (a entrega) | o envio à CurseForge só com o sim do dono ([[pedido-alpha-jogavel]]) |

O que se reaproveita (a regra "reaproveitar 100%"):
- os guardados e o `paraOGuardado` da decoração;
- o `guardar` do `Arquiteto` e as tabelas do `gera_loot.py`, "o lugar da troca" ([[loot-overhaul-futuro]]);
- a criatura do `lab/video/criatura.py`, só lida: o `lab/video/` é da sessão de vídeo;
- o molde do `ModeloDoCarro`;
- o `lab/gera_sons.py`.

### 2.3 O texto para colar em todo pedido (PROPOSTA)

1. **Um subagente do começo ao fim**, um por pacote. Ele cria, verifica e julga. O build inteiro e as rodadas são serviços da fábrica, se
   ela estiver de pé; senão, ele mesmo os roda pela vaga. O integrador devolve as ressalvas ao MESMO agente, pelo SendMessage.
2. **O ramo.** O worktree sai do main limpo do dia (o hash vai no pedido):
   - fora do OneDrive, sem `docs/design/fotos` e sem `docs/video`;
   - só os arquivos das famílias da frente, todas ditas no pedido;
   - nenhum commit no main;
   - o WIP commitado a cada passo.
3. **O build:**
   - durante a frente, só os testes dos mods tocados, na pasta de build da frente;
   - o inteiro pela vaga, um por vez, nunca com a rodada aberta (65 a 76 min, mais 60 se o Carros cair pelo teste de tempo);
   - o teste de tempo que cair com a máquina carregada roda sozinho; nenhum teste novo afirma tempo;
   - nenhuma dependência nova fora da reserva.
4. **O custo:**
   - o alvo e o teto em M eq vão no pedido;
   - as esperas em passos de até 4 min, e o contexto enxuto (as imagens ficam com os olhos);
   - o custo da transcrição informado a cada build e a cada rodada;
   - no teto, o ponto seguro e a passagem; o que faltar vira a parte 2 do MESMO agente;
   - não há teto semanal: o integrador avisa aos ~90% e para tudo aos ~97%.
5. **Antes e depois:**
   - a frente que muda a geração (o loot) entra atrás da `RegraDaX`: o `naRegraDeAntes` num ThreadLocal, só nos testes;
   - ela prova o limite, e a regra nova entra no `ValorDePartidaDasRegrasTest`;
   - as outras provam todas as digitais de antes exatas;
   - os sais saem do grep e do `SaisTest`, e o tipo novo vai no fim do enum;
   - a semente vai em `long`, nunca em `float` nem em `double`.
6. **As regras do dono** (a 2.2):
   - nada gerado aceso, sem fogo nem lava; o fogo do jogador contra a criatura é jogo;
   - nada flutuando; água nenhuma; nenhum mob do jogo;
   - letras livres, nenhuma marca;
   - nada com cara de padrão;
   - a peça aberta mostra o de dentro; 200 anos em todo material;
   - só a criatura se mexe; nenhuma turbina girando;
   - a lore intocada; reaproveitar 100%; nenhuma restrição que o dono não deu;
   - sem dormir; o loot só comida, espadas e armaduras do jogo; nenhum baú do jogo.
7. **A lista e o medidor:**
   - cada linha da frente (o id, o nome, o onde, a raridade, as variações) tem o mínimo e o teto no teste;
   - um zero é defeito, e o lugar raro se conta no censo do mundo inteiro;
   - o número medido no jogo vale, e se anota;
   - a ficha da criatura, o contêiner com o denominador da ficha, a cena do som e o preset.
8. **As provas no jogo:**
   - o roteiro num mundo novo de nome único (`teste_alpha_<frente>`, a semente 20261003); só vale com "[roteiro] criando o mundo" no log;
   - os pontos que o jogo achou;
   - nenhum "Invalid rotation" nem "Failed to load model";
   - a rodada da frente, conforme a 4.3;
   - no Git, só as pranchas; o cru fica fora do OneDrive.
9. **Os docs.** A frente escreve o doc da família e devolve ao integrador as linhas do mapa, das lições e da memória. O
   `python lab/t_docs.py` passa. Script novo no lab ganha a linha no doc 01.
10. **Nenhum corte calado.** O que não for feito vira a linha "não feito", com o porquê e a frente que vai fazer. O que cruzar outra
    frente (a 3.2) vai ao integrador antes de virar corte.
11. **O tamanho:** nenhuma frente acima de 90 M eq no topo, e o tronco antes das folhas.
12. **A máquina sozinha** para o tempo, o FPS e o som gravado: sem build, sem outro cliente e sem o render da sessão "Conteúdo e
    Divulgação".
13. **O servidor e o cliente:**
    - o código do cliente fica no `src/client` (o `splitEnvironmentSourceSets`, `mods/build.gradle:23-25`);
    - o que roda no servidor passa no servidor dedicado na integração.
14. **Os mods de fora:**
    - só com o sim do dono para baixar (o nome, a fonte, o tamanho);
    - a versão exata para o Fabric 1.20.1 e a licença conferida;
    - a ficha em `docs/modpack/` e a linha no catálogo, no mesmo dia.
15. **O som orgânico** (a criatura, os passos, o rangido) vem de gravação ou de gerador, com a licença conferida, nunca do código.
16. **O jogo do dono** fecha a frente das criaturas (o passo `entregar`), e as ressalvas dele viram pacotes.

---

## 3. (b) As famílias de arquivo do trabalho novo (PROPOSTA)

O molde é a tabela das famílias da rota nova (`plano.md:291-306`) e a da decoração 3 (`lista.md:1664-1672`). Os nomes das famílias novas e
dos mods novos são PROPOSTA. Os arquivos e as linhas de hoje são FATO.

### 3.1 A tabela

| família | o mod | o que é dela (hoje) | as frentes | a regra |
|---|---|---|---|---|
| **V-s**, as criaturas, o servidor | um mod novo (`mods/criaturas`, o id `devilsden_criaturas`) | nada existe | criaturas | o mod novo entra no `settings.gradle`, no `dev/build.gradle`, no doc 04 (doc 04:28-29) e na `MODS` (`monta_modpack.py:18`): esses quatro, pela reserva |
| **V-c**, as criaturas, o cliente | o mesmo, no `src/client` | — | criaturas | o modelo por partes no molde do `ModeloDoCarro` (X e Y invertidos: a lição) |
| **L-v**, o lab das criaturas | lab | `lab/gera_criaturas.py`, `lab/criaturas/` (um arquivo por família de partes, no molde do `lab/veiculos/`) e `lab/previa_criaturas.py`; o `lab/video/criatura.py` é da sessão de vídeo e só se lê | criaturas | duas folhas no mesmo arquivo do lab nunca juntas (`plano.md:311-312`) |
| **L-t**, as tabelas do loot | Ruínas (dados) e lab | `lab/gera_loot.py` e as 15 tabelas de `ruinas/.../loot_tables/chests/` | loot | no merge, roda-se de novo o gerador |
| **N**, o núcleo | núcleo | o `DevilsDenNucleo.java` (21 linhas) | loot: o contrato do "o que guarda", que os 4 mods leem (todos dependem do núcleo) | só a reserva |
| **Rc-c**, a cidade | Ruínas | `cidade/Construcao.java` (609 linhas; o baú e o barril em `:433-436`, a tabela em `:350`) e `cidade/Arquiteto.java` (2.935; o `guardar`) | loot: o baú sai na fonte | a `RegraDaX` e a prova do limite. Quem lê o Volume anda junto: o `Guardados` lê as peças do baú (`Guardados.java:42`, `:52`) |
| **Ro-m**, as mochilas e as bolsas das obras | Ruínas | os blocos militares da 2B (a mochila de campanha: `lab/militar_2b.py`, `lab/mochila.py`) | loot, se viram guardados | o `lab/mochila.py` é desenho comum (`lista.md:1554`): quem mexe roda os geradores de quem usa |
| **D-g**, os guardados | decoração | `Guardados.java` (204), `Mobiliar.java` (831; o `trocarGuardado` em `:248-280`), `bloco/BlocoGuardado.java` (89) e `bloco/GuardadoBlockEntity.java` (126) | loot | — |
| **D-r**, o registro da decoração | decoração | `Mobilia.java` (o enum) e `BlocosDaDecoracao.java` (84; o som em `:38-40`) | loot E som | QUENTE: só a reserva, ou uma frente por vez (`lista.md:1713`) |
| **C-g**, o Carros que guarda | Carros | `bloco/CarroBlockEntity.java` (321) e `bloco/BlocoCarro.java` (61) | loot: o porta-malas, a caçamba, o bagageiro do avião | o `TipoDeCarro` fica de fora (sem tipo novo) |
| **C-r**, o registro do Carros | Carros | `BlocosCarros.java` (131; os miúdos, como as malas e as bolsas da 2C) | loot E som | QUENTE, como a D-r |
| **A-s**, os sons do clima | Atmosfera | `SonsAtmosfera.java` (30), o `sounds.json`, os 6 OGG e o `lab/gera_sons.py` | som: o vento | — |
| **A-r**, o render do clima | Atmosfera (cliente) | o `NeblinaMixin`, o `CeuNubladoMixin`, o `TremorMixin` e o `Ceu` | gráficos: a neblina e o céu debaixo do shader | — |
| **S**, o som novo | um mod de cliente novo (`mods/som`) ou um mod de fora | nada existe | som: o eco, a reverberação e a tabela dos materiais | o material por id de bloco, dentro do mod do som, não toca a D-r nem a C-r: é o caminho sem briga |
| **G**, os gráficos | um mod de cliente novo ou só configurações, mais o shader nosso | nada existe | gráficos | o shader derivado fica versionado (`pack/shaderpacks/`) e o `monta_modpack.py` o zipa |
| **M**, o pack | lab e docs | `lab/monta_modpack.py` (a `MODS` em `:18`, o manifesto em `:30`), `docs/modpack/` e `docs/curseforge/` | gráficos, criaturas e a entrega | um dono por vez; o envio só com o sim do dono |
| **dev** | dev | `DevilsDenDev.java` (140; o registro), o `dev/build.gradle` (o `loom.mods` e os mods de fora no `runClient`) e o medidor (`variedade/`) | todas | o registro e o `build.gradle` só pela reserva (`lista.md:1720`). Cada frente fica no seu `IrNa*`, `Vitrine*` e `Comandos*` e nos roteiros dela (`mods/dev/roteiros/alpha-<frente>*.txt`) |
| **T**, a Terra | Terra | o `SemMobsComunsMixin` (33) e as listas de spawn vazias (`lab/gera_terra.py`) | ninguém: o nascer da criatura é nosso e não passa pelas listas | quem mexer trava a T inteira |
| **docs** | docs | os quentes: 05 (1.960 linhas), 08 (2.553), 09 (2.246), 14 (1.356) e 07 (164) | todas | um doc novo por família nova (21-as-criaturas, 22-o-loot, 23-o-som, 24-os-graficos); as notas dos pacotes entram pelo trem |

Os gerados (os `lang/*.json` e as tags) seguem a regra de sempre: fica a versão do main, e roda-se de novo o gerador da frente que entra
(`lista.md:1721`). As travas da fábrica seguem a semana dupla: `vagas/familia-<nome>`, com o pacote e o PID (`semana-dupla.md:264-266`).

### 3.2 Os arquivos quentes e onde as frentes se cruzam

- **O registro da decoração** (D-r). O `Mobilia` e o `BlocosDaDecoracao` já eram quentes na decoração 3 ("todo bloco novo da decoração
  entra no fim do enum", `lista.md:1713`). Na Alpha:
  - o loot precisa marcar quais móveis guardam (os gaveteiros, as estantes, as gavetas, as bolsas, as malas, as mochilas) e talvez criar os
    blocos que guardam;
  - o som precisa do material de cada móvel: hoje a escolha é `madeira ? SoundType.WOOD : SoundType.METAL` (`BlocosDaDecoracao.java:38-40`).

  Há dois caminhos (PROPOSTA):
  - a reserva põe as duas colunas (o "guarda?" e o material) no enum num commit só, e as duas frentes viram folhas em arquivos delas;
  - ou o som troca o `SoundType` pelo id do bloco dentro do mod dele, sem tocar a decoração.

  Nunca as duas frentes no mesmo arquivo ao mesmo tempo.
- **O registro do Carros** (C-r). O `BlocosCarros` registra os miúdos (as malas e as bolsas). O loot põe o inventário no
  `CarroBlockEntity` e o som mexe no metal dos veículos. Vale o mesmo cuidado. O enum `TipoDeCarro` tem as armadilhas da regra 13 da
  rota nova (o `ALCANCE_DA_RUA` e a tabela da `Mistura` pelo ordinal, `plano.md:436-440`), e a frente do loot não deve tocar nele.
- **A Atmosfera.**
  - O vento (o `SonsAtmosfera`, o `sounds.json` e os OGG) fica com o som.
  - O céu e a neblina (os 3 mixins do cliente) ficam com os gráficos.

  São arquivos diferentes no mesmo mod: duas famílias, A-s e A-r.
- **O dev.** O `DevilsDenDev` e o `dev/build.gradle` só pela reserva. Isso inclui o mod novo no `loom.mods` e os mods de fora no
  `runClient` da estação de fotos.
- **Os docs da arquitetura.** O 05 foi mexido pelas 6 frentes da onda 4, e o 14, por 5 (`semana-dupla.md:133-136`). Por isso, um doc
  novo por família nova.
- **Os contratos entre as frentes.** Vão ao integrador antes de virar corte (a regra 10 da 2.3):
  - **a criatura e o loot.** A fraqueza é "o fogo, calor e a luz do sol", e o loot da Alpha é "puramente com espadas, armadura e comida".
    De onde vem o fogo do jogador: do craft, da tocha, da fogueira? Combina-se na reserva, antes das duas frentes;
  - **a criatura e a Atmosfera.** No jogo, a chuva protege do sol (`Mob.java:1394-1395`). A chuva ácida do Devils Den conta como chuva? E
    "abrigado" é o `canSeeSky` (a lição dentro-de-casa-e-nao-ver-o-ceu);
  - **a criatura e o som.** O eco da criatura dentro de casa (o pedido 3) usa o mesmo motor do eco dos passos. O som da criatura nasce na
    V-c, e o eco, na S;
  - **o loot e a decoração.** O Carros não vê a decoração (a lição a-decoracao-que-o-carros-nao-ve): o loot do veículo não pode depender
    do que a decoração pôs no mesmo lugar.

### 3.3 O paralelo

- **A regra** (`plano.md:308-310`): uma frente por família de cada vez; duas juntas, só de famílias diferentes; uma terceira, só quando uma
  das duas estiver nas fotos ou no julgamento. A semana dupla propôs de 4 a 6 pacotes juntos (a D3: começar com 4); a onda 4 rodou 3 e 4
  frentes (`semana-dupla.md:285-286`).
- **Na Alpha**, os 4 pedidos caem em famílias quase separadas: as criaturas (um mod novo) ‖ o loot ‖ o som ‖ os gráficos. Só os
  cruzamentos da 3.2 pedem a ordem: os troncos do loot e do som no registro da decoração e do Carros, pela reserva ou um depois do outro.
- **A pista pesada.** O paralelo no código não é paralelo na máquina: 4 frentes juntas são 4 filas para a mesma vaga do build e a mesma
  janela de fotos (4.1).

### 3.4 O tronco e as folhas de cada pedido (exemplos)

A regra da semana dupla (`semana-dupla.md:222-233`): o tronco abre o ponto de encaixe; depois as folhas vêm em paralelo, cada uma nos
arquivos dela, e uma folha só começa com o tronco no main.

| o pedido | o tronco | as folhas |
|---|---|---|
| as criaturas | a entidade registrada; a semente de 64 bits por criatura (o `LONG`); a ficha (a lista das partes); o modelo que lê as partes; o nascer mínimo à noite; o `/dd criaturas` (a vitrine e o registro) | as famílias de partes (os troncos, os braços, as cabeças, as massas, as pernas); os comportamentos (perseguir; atordoar e voltar; a luz, o calor e o sol; o enterrar-se de dia); os sons da criatura; o sono; a calibração da frequência |
| o loot | o contrato do "o que guarda" nos 4 mods; as tabelas da Alpha (a comida, as espadas e as armaduras do jogo); o baú tirado na fonte (a `Construcao`, com a regra de antes); o censo | os móveis que guardam; as bolsas, as malas e as mochilas (no Carros, nas Ruínas e na decoração); os veículos (os carros, as motos, os caminhões, os aviões) |
| o som | a tabela dos materiais por bloco e o gancho dela | cada material (madeira, metal, vidro, tecido, plástico, papel, concreto, terra); o vento sem repetição (A-s); o eco e a reverberação (S); o som da criatura com o eco |
| os gráficos | os mods de fora no `runClient` do dev e no manifesto; o FPS de base, sem eles | cada preset; o shader nosso, derivado; a tela da qualidade; a Atmosfera debaixo do shader (A-r) |

---

## 4. (c) As regras do build, das fotos e dos testes

### 4.1 O build (FATO, salvo o que diz PROPOSTA)

- **O build inteiro de 14/11/2026:** 65 min (00:03–01:08; 1.266 casos em 226 classes) e 76 min (03:05–04:21; 1.269 casos em 228 classes).
  O Carros refeito sozinho pelo teste de tempo levou mais 60 min (04:29–05:29) (`docs/design/estudos/decoracao3/LEIA.md:639-643`). "O
  Carros é quase o build inteiro" (`semana-dupla.md:109-111`).
- **Um build inteiro por vez**, na `vaga1`, solta pelo PID morto ou com 6 h (`C:\Users\pedro\.devilsden-build\integrador\vaga_de_build.sh:5-8`,
  `:25-26`). Dois juntos levaram o da 3D a mais de 4 h 20 min, contra ~1 h sozinho, e furaram os testes de tempo
  ([[vaga-um-build-por-vez]]).
- **Nenhum build inteiro começa com a rodada de fotos aberta** (a trava `cliente-modpack`, `vaga_de_build.sh:23-24`).
- **O build da vaga e a rodada rodam `--offline`** (`vaga_de_build.sh:31`; `rodada_em.sh:21`). Toda dependência de fora entra uma vez
  pela reserva, com a rede e o sim do dono, antes do 1º build das frentes: os mods de render, um mod de som, um repositório Maven novo.
  Hoje o `settings.gradle` só declara o Maven da Fabric, o Maven Central e o portal dos plugins.
- **Durante a frente**, só os testes dos mods tocados, na pasta de build da frente (o `DEVILSDEN_BUILD`), nunca na pasta de um build
  inteiro vivo. O `--tests` depois do `build`, na mesma linha, falha (a lição o-build-inteiro-divide-a-pasta-e-o-executor).
- **Os executores dos testes:**
  - o Carros com 6.144 MB e o `forkEvery` de 40 (`carros/build.gradle:45-46`);
  - as Ruínas, a decoração e o dev com 2.560 MB (`ruinas/build.gradle:31`, `decoracao/build.gradle:30`, `dev/build.gradle:32`);
  - PROPOSTA: o mod novo começa no padrão do Gradle e sobe pela medida, e o teste que monta um mundo grande o solta no `@AfterAll`.
- **Os testes de tempo.** São 13 que afirmam tempo (`lista.md:1651-1653`). O que cair com a máquina carregada roda sozinho: o
  `QuedasNaMetropoleTest.oCusto` deu 312,5 ms sob a carga, contra a trava de 300, e 250,0 ms sozinho (`LEIA.md:641-643`). Nenhum teste
  novo afirma tempo: o custo se imprime nos testes e se mede no jogo, com a máquina sozinha (`plano.md:368-371`).
- **Na onda 4:** de 2 a 6 builds inteiros por frente, e ~1 em 3 morreu, sem memória, com o PC desligado ou com a pasta dividida
  (`semana-dupla.md:114-115`).
- **O servidor dedicado** (PROPOSTA): na integração final, um `runServer` de fumaça com o pack inteiro (o servidor sobe, a criatura nasce,
  o loot abre). A rota nova já pedia a prova no servidor dedicado (`plano.md:449`).

### 4.2 As fotos de hoje (FATO)

- **A rodada** (`rodada_em.sh`):
  - apaga o save `teste_*` do roteiro (`:18`);
  - para se o jogo da sessão de vídeo estiver aberto, pela trava `cliente-video` (`:7`);
  - a trava `cliente-modpack` é exclusiva e é dada como abandonada aos 90 min (`:11`);
  - o log diz quantos mundos foram criados e quantos reabertos.
- **A foto só prova** com "[roteiro] criando o mundo" no log (a lição foto-de-mudanca-so-em-mundo-novo), sem nenhum "Invalid rotation" nem
  "Failed to load model" (`plano.md:414`).
- **O roteiro para em 20 min** (`mods/dev/src/main/java/com/devilsden/dev/roteiro/Roteiro.java:51`). O mundo de dentro, a ~25 s por foto,
  cabe em ~45 fotos por roteiro (a lição comando-do-roteiro-so-envia).
- **As esperas:** depois de um comando demorado, `sincronizar`; num lugar longe, `esperar 500` (25 s) antes da foto (a mesma lição).
- **As buscas.** A busca do jogo cresce com a área: ~1 min 40 s a 16.000 blocos e ~6 min a 32.000; a de 64.000 travou o servidor por mais
  de 6 min. Cada busca tem o seu limite e parte de uma origem fixa, e o roteiro vai aos pontos que o JOGO achou (a lição
  o-chao-de-mentira-se-calibra-pelo-jogo).
- **Os enquadramentos** (`plano.md:412`): de perto, a 3 blocos, na altura dos olhos; dentro, com a visão noturna; de longe, sem as nuvens.
- **A máquina:** a rodada custa pouco em tokens e de 20 min a 1,5 h de máquina ([[estimar-custo-antes]]). Na onda 4 foram de 7 a 10
  rodadas por frente.
- **No Git, só as pranchas comprimidas**; as fotos cruas ficam fora do OneDrive. É o P28, "Ok" do dono em 14/11/2026
  ([[respostas-da-rota-nova]]). O `docs/design/fotos` tinha 1,2 GB e 2.596 arquivos em 14/11/2026 (`plano.md:328-330`).
- **As pranchas, o dono as vê depois**, sem pergunta por foto: "eu mesmo volto depois e vejo as fotos" ([[cota-semanal-ate-75]]).
- **As duas instâncias.** A sessão "Conteúdo e Divulgação" abre o jogo na pasta dela, cria a `cliente-video` e renderiza no Blender por
  horas na placa de vídeo ([[duas-instancias-do-minecraft]]). Nunca mexer no jogo dela, nunca compilar na pasta dela; a janela marcada
  diz qual jogo é de quem ([[instancia-do-jogo-separada]]).
- **O mundo do roteiro abre no criativo** (a lição a-janela-do-teste-recebe-o-teclado), e o mob do jogo não caça o jogador invulnerável
  (`Player.java:868-870`).

### 4.3 As rodadas novas (PROPOSTA)

**(1) A noite medida: as criaturas.**
- **Por quê.** A criatura nasce em tempo de jogo, anda, cai e volta. A foto parada não prova a frequência nem o terror; a prova é o registro
  do jogo.
- **Como:**
  - um roteiro por lugar (a rua de uma cidade, dentro de um prédio, o ermo), num mundo novo de nome único;
  - o jogador em sobrevivência e imune (a resistência no máximo), porque no criativo a criatura não o caçaria;
  - o `time set` no começo da noite;
  - um `/dd criaturas registrar` grava num CSV de `saida/<nome>/` cada nascimento, o primeiro contato, cada atordoar e cada volta, com a
    distância e a luz;
  - no amanhecer, o registro do que queima, se enterra ou some.

  A noite do jogo tem ~8 min (do tick 13.000 ao 23.000), e o roteiro para em 20 min: cabe uma noite e o amanhecer por roteiro.
- **Os números da frente:**
  - os contatos por noite em cada lugar e o tempo até o primeiro;
  - o tempo atordoada e o tempo até voltar;
  - a contagem viva ao meio-dia depois de 3 noites (nada se acumula: a criatura fica no save);
  - o tempo do tick do servidor com N criaturas, com a máquina sozinha.

  A calibração do "não tão rara, mas não tão comum" sai dessa medida, no molde da lição calibrar-biomas-pelo-clima-medido.
- **A vitrine.** As criaturas paradas pelo `NoAI` (o 1.20.1 não tem o `/tick`), de noite com a visão noturna ou debaixo de um teto: o sol
  do jogo queima pelo céu aberto. A vitrine mostra o modelo; a foto do terror é sem a visão noturna.
- **O movimento.** Uma captura curta (20 a 30 s) por comportamento, cortada numa folha de ~12 quadros para os olhos. O vídeo fica fora do
  Git.
- **O medidor da variedade:**
  - a ficha da criatura é o que se vê: o plano do corpo, os braços, as pernas, a cabeça, as massas, o tom e o tamanho, em passos que o
    olho distingue. A pose não entra, como na ficha dos veículos;
  - nenhum par de fichas iguais numa amostra de 10.000 sorteios;
  - o espaço efetivo das combinações escrito no doc;
  - a chance de repetir dita ao dono pela conta do aniversário: ~1 − e^(−k²/2S), com S fichas distintas e k criaturas vistas. Para
    k = 1.000: S = 10^6 dá ~39%; S = 10^7, ~4,9%; S = 10^8, ~0,5%. "Se ver vai ser um evento extremamente raro" pede S da ordem de 10^8.
- **O jogo do dono.** No fim da frente, a rodada à mão: o passo `entregar` termina o roteiro sem fechar o jogo e devolve o teclado e o
  mouse ao dono (doc 05:37). Ao anoitecer, perto de uma cidade, com o loot da Alpha; o agente escreve a lista do que olhar. A palavra do
  dono sobre o terror é a prancha desta frente.

**(2) A rodada de som.**
- **Por quê.** Os olhos não ouvem, e o som orgânico não sai do código (a lição). A prova é a medida e o ouvido do dono.
- **Como.** O roteiro põe o jogador em cada cena e grava o som do jogo:
  - o ermo;
  - um quarto pequeno, um salão grande e o túnel do metrô;
  - dentro de um veículo;
  - os passos em cada material;
  - a criatura a 5, 15 e 30 blocos, dentro e fora.

  A captura, a conferir: o OpenAL Soft, o som do jogo pelo LWJGL, tem uma saída que escreve o mix num arquivo WAV, sem placa de som; ou a
  captura do Windows pelo ffmpeg, que já está instalado (doc 01:72-73).
- **As medidas, em Python:**
  - o tempo de decaimento (o RT60) de um estalo em cada sala, contra o ar livre;
  - o centroide do espectro e o nível de cada material;
  - a repetição do vento, pela autocorrelação do envelope. Hoje o vento é um laço de 12 s (doc 07:117).
- **A prancha de som:** os espectrogramas vão para o Git e os WAV ficam fora do OneDrive; o dono ouve depois.
- **O teste da conta:** todo bloco nosso tem um material da tabela, e nenhum tecido, vidro ou papel com o som de metal.

**(3) A rodada de presets.**
- **Por quê.** A qualidade "do mais realista ao mais básico" é configuração; a prova é a imagem e o quadro por segundo de cada nível.
- **Antes de tudo**, o FPS de base, sem os mods de render: ele nunca foi medido (`plano.md:970-972`).
- **Os pontos, os mesmos em todo preset:**
  - as vitrines das frentes de antes, a regressão do que o dono já aprovou;
  - a divisa da ferrovia, onde mora a luz da via;
  - a cidade de noite, a neblina da manhã e a chuva ácida;
  - um interior com tocha.
- **O FPS:** o tempo do quadro (a mediana, o p95 e o 1% mais lento) por cena e por preset, 60 s cada, com a máquina sozinha. O log sem
  erro de compilação do shader.
- **O veredito:** os olhos comparam os presets lado a lado, e o dono escolhe o padrão.

**(4) A prova do loot.**
- **Por quê.** Abrir o móvel pede o clique, e o roteiro não clica. A prova é o mundo.
- **O censo**, um `/dd loot censo RAIO`: num mundo novo, numa área grande e nos lugares raros do mundo inteiro, como o `CensoDaParte3`. Ele
  conta:
  - os baús, os barris e os baús com armadilha do jogo, que têm de dar 0;
  - os contêineres nossos por tipo, quantos com tabela, e os itens.

  Tudo num CSV.
- **O save:** o `ler_save.py` do integrador lê o bloco e a tabela nos pontos que o censo deu (a lição a-peca-no-save-e-nada-na-foto).
- **A foto da tela aberta,** opcional: um `/dd loot abrir X Y Z` que abre o menu para o jogador antes da `foto`.

**(5) O jogo do dono no fim da Alpha.** Uma rodada à mão no pack montado, com o sim do dono. É o zip do `monta_modpack.py` numa
instância nova da CurseForge: ele nunca foi testado assim (`docs/curseforge/00-curseforge.md`, a tabela do estado).

### 4.4 Os testes (PROPOSTA)

- **A conta pura** (o JUnit de sempre):
  - **as criaturas:** a ficha a partir da semente; os gêmeos numa amostra; a regra do nascer (a noite, a luz, a distância) como função
    pura; os tempos do atordoar e da volta como máquina de estados;
  - **o loot:** as tabelas, só com a comida, as espadas e as armaduras do jogo; a parte dos contêineres com loot; o Volume sem a peça do
    baú na regra da Alpha;
  - **o som:** a tabela dos materiais cobrindo todo bloco;
  - **os gráficos:** o arquivo dos presets válido.
- **O GameTest**, tecnologia nova a montar uma vez, na reserva ou no tronco das criaturas. Serve ao que só o servidor diz:
  - a criatura que atordoa e volta;
  - a que queima no sol;
  - a cama que não deixa dormir;
  - o loot que sai do contêiner aberto.

  A Fabric API o traz (`FabricGameTest.java:26`), mas o projeto nunca o usou.
- **Um zero na medida é defeito, nos dois sentidos.** Todo tipo de contêiner da lista sai com loot ao menos uma vez na amostra. E o "0
  baús do jogo" só vale numa amostra que, na regra de antes, tinha baús: senão o zero não prova nada.
- **A regra de antes, só no loot.** O `naRegraDeAntes` num ThreadLocal, só nos testes, e a regra nova no `ValorDePartidaDasRegrasTest`.
  Quem lê o desenho muda junto: o `Guardados` lê as peças do baú, então a digital da decoração anda com elas.
- **As outras três frentes:** todas as digitais de antes exatas.
- **Os sais:** pelo grep do código inteiro e pelo `SaisTest` do dev. A semente da criatura nunca vai num `float` ou num `double`.

### 4.5 A fábrica da semana dupla, na Alpha (PROPOSTA)

- **As peças** (`semana-dupla.md:203-335`):
  - o pacote: de 3 a 6 pontos, com o contexto abaixo de ~250 mil;
  - o trem: a cada ~6 h, de 3 a 6 pacotes e UM build;
  - a estação de fotos: uma rodada em lote por trem, as pranchas automáticas e os olhos;
  - as travas das famílias, o relógio da cota, o "nada para" e a fila de reserva.

  A preparação da semana dupla somava de ~21 a 43 pontos e ~10 a 14 h, mas com a F0, a R0 e a AR0 da rota nova. Só as peças da fábrica
  (da B0.1 à B0.5) somam de 9 a 19 pontos, e com a B0.6, de 13 a 27 (`semana-dupla.md:339-354`).
- **A ordem, para a Alpha:**
  1. primeiro o barato, que rende já: as travas (B0.3, de 1 a 3 pontos), o quadro e o relógio (B0.5, de 1 a 2);
  2. os troncos das 4 frentes começam ao lado, do jeito de hoje: no começo eles não pedem a pista pesada;
  3. o trem (B0.1, de 3 a 6) quando houver 3 pacotes prontos;
  4. a estação (B0.2, de 3 a 6) já com as rodadas da 4.3, não só a das fotos;
  5. as cópias fora do OneDrive, sem as fotos e sem o vídeo (B0.4, de 1 a 2), porque o disco tem 38 GB livres;
  6. o build mais curto (B0.6) fica opcional.
- **O ganho que a semana dupla esperava, por semana:** de ~30 a 36 builds para ~8 a 10; de ~24 a 29 rodadas para ~8 a 12; de 20 a 40%
  menos pontos por obra. É estimativa, a medir no 1º lote (`semana-dupla.md:233`, `:249`, `:260`).

---

## 5. (d) A régua do custo e a incerteza dela

### 5.1 A conta (FATO)

- **A fórmula:** M eq = 1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, com cada mensagem contada uma vez, pelo `message.id`. É o
  `C:\Users\pedro\.devilsden-build\integrador\custo_da_frente.py` ([[estimar-custo-antes]]). Somar todas as entradas da transcrição dobra
  a conta: a mesma mensagem vem em ~1,9 entradas no Opus e em ~3,1 no Sonnet (a 21ª medida).
- **Os M eq por ponto:**
  - **~5:** o agente só, nas frentes 2B a 2S, em 31/10/2026, no Max 5x;
  - **8,3:** a frota da rota nova, em 14/11/2026, no plano "Ultra": 66,7 M eq e 8 pontos medidos;
  - **de 3,2 a 5,0:** o M eq do agente por ponto medido nas 2B, 2R, 2C e 2S, com o integrador junto (41/10; 42/13; 69/19; 25/5).
- **Os pontos que não foram medidos.** Os pontos das frentes da 3I à 4D e da autoauditoria, nas tabelas da memória, são o M eq dividido
  por 5, não o `get_usage` de cada uma: elas rodaram juntas.
- **Para onde vão os pontos.** ~80% do custo é o contexto relido. A espera longa regrava o contexto (a 2C, com as esperas longas, custou
  quase 4 vezes a 2S), e a retomada relê a conversa inteira (`semana-dupla.md:151-161`).

### 5.2 O que se mediu, frente a frente (FATO; [[estimar-custo-antes]], as medidas 3 a 21)

| a frente | o que fez | M eq | M eq por linha | builds inteiros | rodadas | pontos |
|---|---|---|---|---|---|---|
| 2B | 16 linhas | ~41 | 2,6 | 2 | 4 | 10 (medido, com o integrador) |
| 2R | 11 linhas | ~42 | 3,8 | 2 | 5 | 13 (medido) |
| 2C | 17 linhas | ~69 | 4,1 | — | 14 | 19 (medido) |
| 2S | 16 linhas | ~25 e a revisão | 1,6 | 1 | 6 | 5 (medido) |
| 2A | 19 linhas | 27,2 | 1,4 | 2 | 4 | ~5 (medido) |
| 3O | 11 linhas | 28,0 | 2,5 | 2 | 5 | ~5 (medido) |
| 3R | 9 linhas e o ponto de táxi | 26,7 | 2,7 | 3 (2 caíram) | 8 | ~5 (medido) |
| 3C | 8 linhas e 5 acréscimos | 28,5 | 2,2 | 3 | 5 | ~5 (medido) |
| o conserto das respostas | 5 pontos do dono | 32,6 | — | 2 e o Carros | 2 | ~6,5 (medido, com outras sessões) |
| 3I | 20 linhas e 4 acréscimos | 50,2 | 2,1 | 2 | 8 | ~10 (÷5) |
| 3D | 21 linhas e 2 acréscimos | 66,8 | 2,9 | 2 (1 morreu) | 4 | ~13,4 (÷5) |
| 4C, a 1ª parte | 17 linhas de veículos | 93,4 | 5,5 | 3 (1 morreu) | 7 | ~18,7 (÷5) |
| 4A | 20 linhas e 8 cortes | 79,8 | 2,9 | 2 | 10 | ~16,0 (÷5) |
| 4R | 29 linhas | 85,8 | 3,0 | 6 (2 morreram) | 9 | ~17,2 (÷5) |
| 4S | 30 linhas e 7 cômodos | 53,1 | 1,4 | 2 | 7 | ~10,6 (÷5) |
| 4C, a 2ª parte | 17 cortes e 5 linhas | — | — | 4 (3 caíram) | 9 | ~9 (o script do agente), fora os 12 subagentes de 0,5 a 0,9 M |
| 4D | 22 linhas e 10 cortes | 55,6 | 1,7 | 2 | 9 | ~11,1 (÷5) |
| a autoauditoria | o medidor cheio e 11 consertos | 76,6, mais a revisão (12 agentes, ~3,1 M) e a reverificação (5, ~1,9 M) | — | 3 | antes e depois | ~15,3 (÷5) |
| a frota da rota nova | 23 agentes, só leitura | 66,7 | — | 0 | 0 | ~8 (medido) |

O que a tabela diz:
- **Por linha:** de 1,4 a 5,5 M eq; os veículos, com os modelos, são os mais caros (5,5).
- **Por frente:** de ~25 a ~95 M eq, ou de ~5 a ~19 pontos.
- **A revisão independente** "achou o que os testes verdes escondiam: vale o custo numa etapa final" (a 20ª medida).

### 5.3 O tempo (FATO)

- **A máquina:** ~10 a 20 h por frente na onda 4 (`plano.md:91-94`).
- **O agente:** de ~3 h (a 2A) a ~15 h (a 4C, a 1ª parte, com a queda da internet) de relógio ([[estimar-custo-antes]]).
- **O ritmo da semanal:** de 1,3 a 3,2 pontos por hora com as frentes rodando, ~2 em média; uma frente com o integrador faz ~2,1
  (`semana-dupla.md:80-93`). O que derruba a meta é parar: a queda da internet, o PC desligado, a sessão caída, a noite esperando o dono.

### 5.4 A incerteza e como medir de novo (PROPOSTA, salvo o citado)

- **Nenhuma frente parecida foi medida.** As 4 frentes da Alpha são de tecnologia que o projeto nunca fez:
  - o 1º mob (nenhum hoje);
  - o GameTest (nunca usado);
  - o motor de som (o projeto só tem os OGG);
  - os mods de render (nenhum de fora no pack).

  A rota nova pôs +25 a 50% nas estruturas novas de tecnologia conhecida (`plano.md:15-16`). Para a Alpha:
  - +50 a 100% nas criaturas, no eco e nos presets;
  - +25 a 50% no loot, que reescreve código medido.

  Vale até a 1ª medida de cada uma.
- **A régua por ponto, de 5 a 8,3,** move os pontos em até 66%. O plano "Ultra" de hoje pode ter outra conversão; só o `get_usage`
  decide.
- **O que se mede:**
  - o `get_usage` de hora em hora, e no começo e no fim de cada pacote;
  - o `custo_da_frente.py` na transcrição de cada agente;
  - o calendário refeito com o 1º lote (`semana-dupla.md`, a seção 6, "A régua").
- **O teto escrito não segura sozinho:** a 2R e a 2S passaram do teto sem avisar (`plano.md:375-376`). O integrador confere o custo a cada
  build e a cada rodada.

### 5.5 O relógio da cota agora

- **19/11/2026, 20:20:** a semanal em 7%; faltam 93 pontos até o 1º 100%.
  - A 3,2 pontos por hora: ~29 h, e o 100% cai em 21/11, ~01:30, de madrugada.
  - A 2: ~47 h, em 21/11, ~19:00.
  - A 1,3: ~72 h, em 22/11, ~20:00.

  O ritmo desta frota (~6 por hora) é de planejamento e não se sustenta nas frentes.
- **O 1º 100% de dia** (D4: das 09:00 às 22:00), pelo `semana-dupla.md`, §3.5:
  - o aviso aos ~90%;
  - a pausa segura aos 97%: o WIP commitado, nada rodando, nenhuma trava presa;
  - o dono aperta o reinício;
  - o `get_usage` confere a data da renovação.
- **A 2ª cota vai até 26/11 às 17:00.** O uso extra está desligado: o que acabar antes dessa hora para até a renovação. PROPOSTA: a fila
  guarda o trabalho de máquina que quase não gasta tokens (a noite medida, os presets, o censo) para os vãos.

---

## 6. (e) As lições que valem

São 43 das 75 (`docs/aprendizados/00-indice.md:10`). A coluna do meio traz a regra e o porquê dela aqui.

**As fontes**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| yarn-nao-e-mojmap | o código é Mojmap; o tutorial com `Identifier` ou `Item.Settings` é Yarn. As entidades, o som e o render têm muito tutorial Yarn | `docs/aprendizados/yarn-nao-e-mojmap.md` |
| mcp-devolve-a-versao-mais-nova | o MCP devolve a 26.x primeiro: conferir a versão de cada resultado. A IA dos mobs e o render mudaram muito depois do 1.20.1 | `docs/aprendizados/mcp-devolve-a-versao-mais-nova.md` |
| o-que-veio-depois-do-1-20-1 | o que é do 1.20.5 em diante não existe aqui; conferir no `lab/fonte_mc.py`. Exemplo: o `/tick`, que não existe no 1.20.1 | `docs/aprendizados/o-que-veio-depois-do-1-20-1.md` |

**O build**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| gradle-no-25-mod-no-17 (FUNDAMENTAL) | o Gradle roda no 25 e o mod no 17: os mods novos (as criaturas, o som, os gráficos) copiam o `gradle.properties` e a toolchain do molde | `docs/aprendizados/gradle-no-25-mod-no-17.md` |
| gerado-fora-do-onedrive (FUNDAMENTAL) | o que se refaz fica em `C:\Users\pedro\.devilsden-build`: também as gravações, as capturas, os mundos das noites e o shader montado | `docs/aprendizados/gerado-fora-do-onedrive.md` |
| o-build-inteiro-divide-a-pasta-e-o-executor | parar o build é parar o gradle; o teste com mundo grande solta no `@AfterAll`; o executor tem memória contada | `docs/aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor.md` |
| o-recurso-de-teste-vaza-pelo-classpath | o dev põe a saída de teste dos outros mods no caminho dele: a extensão de teste do mod novo, ou a regra de antes do loot, vaza se não olhar o pacote | `docs/aprendizados/o-recurso-de-teste-vaza-pelo-classpath.md` |
| o-sal-novo-se-le-no-codigo | o sal da criatura e o do loot saem do grep do código inteiro e do `SaisTest` | `docs/aprendizados/o-sal-novo-se-le-no-codigo.md` |
| a-semente-no-double-perde-os-bits | a semente de 64 bits num `double` volta outra: a da criatura vai em `long` (o `EntityDataSerializers.LONG`), nunca em `float` | `docs/aprendizados/a-semente-no-double-perde-os-bits.md` |

**As fotos e as rodadas**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| foto-de-mudanca-so-em-mundo-novo | a foto da mudança só vale num mundo novo: o loot muda a geração, e a criatura fica gravada no save | `docs/aprendizados/foto-de-mudanca-so-em-mundo-novo.md` |
| comando-do-roteiro-so-envia | o `comando` só envia: o `sincronizar`, o `esperar 500` no lugar longe e o roteiro de 20 min (uma noite por roteiro) | `docs/aprendizados/comando-do-roteiro-so-envia.md` |
| a-janela-do-teste-recebe-o-teclado | o jogo abre na tela do dono e ignora o teclado; no jogo do dono, pelo `entregar`, o teclado volta | `docs/aprendizados/a-janela-do-teste-recebe-o-teclado.md` |
| a-foto-de-dentro-pede-a-visao-noturna | dentro, a visão noturna. Ela clareia tudo: serve à vitrine da criatura, não à foto do terror | `docs/aprendizados/a-foto-de-dentro-pede-a-visao-noturna.md` |
| o-chao-de-mentira-se-calibra-pelo-jogo | o teste mede o mundo de mentira e o jogo é a referência; o roteiro vai aos pontos que o jogo achou, com a busca limitada | `docs/aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo.md` |
| a-busca-larga-ve-so-o-meio | a busca pelas plantas de perto vê ~6.000 blocos: o censo do loot percorre as cidades célula a célula | `docs/aprendizados/a-busca-larga-ve-so-o-meio.md` |

**A medida e a variedade**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| um-zero-na-medida-e-defeito | todo item tem um mínimo no teste; o "0 baús" só prova numa amostra que tinha baús | `docs/aprendizados/um-zero-na-medida-e-defeito.md` |
| a-conta-nao-e-o-mundo | o que o plano põe não é o que o mundo aceita: o contêiner com a tabela e a criatura que nasce se provam no mundo | `docs/aprendizados/a-conta-nao-e-o-mundo.md` |
| a-peca-no-save-e-nada-na-foto | quando a conta diz e a foto não mostra, lê-se o save (o `ler_save.py`), também a tabela do loot | `docs/aprendizados/a-peca-no-save-e-nada-na-foto.md` |
| a-caminhada-nao-ve-o-lugar-raro | a caminhada só vê o que fica a 64 blocos da estrada: o loot da base, da indústria e do metrô se conta no censo do mundo | `docs/aprendizados/a-caminhada-nao-ve-o-lugar-raro.md` |
| o-lugar-da-ficha-e-o-denominador | "X% dos contêineres" divide pelo lugar da ficha, não por todo bloco com o nome | `docs/aprendizados/o-lugar-da-ficha-e-o-denominador.md` |
| a-ficha-identica-derruba-o-medidor | duas fichas iguais na mesma caminhada reprovam: a criatura tem a ficha do que se vê, e o sorteio leva o lugar e o tempo | `docs/aprendizados/a-ficha-identica-derruba-o-medidor.md` |
| o-detalhe-de-todos-vira-padrao | o detalhe que todos têm vira padrão: cada traço da criatura é uma chance, e se mede | `docs/aprendizados/o-detalhe-de-todos-vira-padrao.md` |
| a-variante-que-procura-o-lugar-muda-a-chance | a variante que procura o lugar com a própria forma muda a chance: a criatura grande acha menos lugar para nascer. O lugar se acha com a forma mais larga, e a variante vem depois | `docs/aprendizados/a-variante-que-procura-o-lugar-muda-a-chance.md` |
| calibrar-biomas-pelo-clima-medido | a proporção se calibra pela medida do jogo, nunca no chute: a frequência "não tão rara, mas não tão comum" também | `docs/aprendizados/calibrar-biomas-pelo-clima-medido.md` |

**A criatura**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| o-modelo-invertido-inverte-a-rotacao | no modelo de entidade, X e Y invertidos, e a rotação das partes também: os braços e a cabeça girada da criatura | `docs/aprendizados/o-modelo-invertido-inverte-a-rotacao.md` |
| a-convencao-do-sinal-mora-num-lugar-so | uma convenção de sinal num lugar só, conferida no caso torto: a pose e o andar das partes | `docs/aprendizados/a-convencao-do-sinal-mora-num-lugar-so.md` |
| o-acessorio-e-a-cadeia-de-grupos | no lab, "é parte de quê?" se pergunta pela cadeia de pais do grupo: as partes da criatura montadas de modelos | `docs/aprendizados/o-acessorio-e-a-cadeia-de-grupos.md` |
| dentro-de-casa-e-nao-ver-o-ceu | abrigado é não ver o céu (`canSeeSky`): é a regra do sol do jogo (`Mob.isSunBurnTick`) e a do lugar fechado do eco | `docs/aprendizados/dentro-de-casa-e-nao-ver-o-ceu.md` |
| a-mancha-grande-vira-pele-de-onca (vale em parte) | a mancha grande e igual lê como camuflagem: a pele da criatura não pode virar estampa | `docs/aprendizados/a-mancha-grande-vira-pele-de-onca.md` |

**O loot**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| quem-le-o-desenho-muda-junto | quem lê o desenho muda junto: o `Guardados` lê o baú do Volume, então tirar o baú anda a digital da decoração | `docs/aprendizados/quem-le-o-desenho-muda-junto.md` |
| o-desenho-cru-tem-leitores | o desenho cru é lido pela queda e pelas silhuetas: tirar a peça do baú do desenho muda esses leitores | `docs/aprendizados/o-desenho-cru-tem-leitores.md` |
| o-escritor-e-quem-chama | quem escreve o bloco é quem chama o método: achar todos os que põem baú ou contêiner antes de dizer "só a `Construcao`" | `docs/aprendizados/o-escritor-e-quem-chama.md` |
| o-sorteio-do-predio-e-um-so | o sorteio do prédio é um só: o loot novo usa o dado do cômodo ou um sal próprio, senão anda os cômodos de depois | `docs/aprendizados/o-sorteio-do-predio-e-um-so.md` |
| a-decoracao-que-o-carros-nao-ve | o Carros não vê a decoração: o loot do veículo não depende do que a decoração pôs | `docs/aprendizados/a-decoracao-que-o-carros-nao-ve.md` |
| a-copia-do-arranjo-nao-conta-o-comodo | o móvel a mais se confere no cômodo de verdade | `docs/aprendizados/a-copia-do-arranjo-nao-conta-o-comodo.md` |
| o-acrescimo-vem-depois-de-todos | o acréscimo à cena de outra frente entra depois de todos: o loot nas cenas dos veículos | `docs/aprendizados/o-acrescimo-vem-depois-de-todos.md` |

**O render e os gráficos**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| a-face-paralela-pega-a-luz-do-vizinho | a luz das faces foi conferida no jogo e no Indigo, não no Sodium: as fotos de regressão com os mods de render | `docs/aprendizados/a-face-paralela-pega-a-luz-do-vizinho.md` |
| duas-faces-no-mesmo-plano-piscam | o piscar não aparece na prévia nem na foto parada: conferir de novo com o shader | `docs/aprendizados/duas-faces-no-mesmo-plano-piscam.md` |
| a-uv-fora-do-quadro-le-o-vizinho | a UV fora do quadro lê o vizinho no atlas: vale para os modelos da criatura e debaixo do shader | `docs/aprendizados/a-uv-fora-do-quadro-le-o-vizinho.md` |
| o-giro-do-modelo-so-tem-cinco-angulos | o modelo de bloco só gira em 5 ângulos; o log do cliente diz quando não | `docs/aprendizados/o-giro-do-modelo-so-tem-cinco-angulos.md` |
| o-decalque-no-ar | o decalque fica de 0,3 a 0,7 px de uma chapa: conferir debaixo das sombras do shader | `docs/aprendizados/o-decalque-no-ar.md` |
| a-noite-de-mentira-pede-profundidade | a noite que o dono aprovou: a luz cai com a distância, e o fundo fica quase preto. É a referência para a noite dos presets | `docs/aprendizados/a-noite-de-mentira-pede-profundidade.md` |

**O som**

| a lição | a regra, e por que aqui | o caminho |
|---|---|---|
| o-som-organico-nao-sai-do-codigo | o som com "voz" (a criatura, a respiração, os passos, o rangido) vem do ElevenLabs ou de gravação livre; o código serve ao ruído (o vento, a rajada) | `docs/aprendizados/o-som-organico-nao-sai-do-codigo.md` |

---

## 7. As divergências achadas (a trava de coerência: citar as duas versões; o dono diz qual vale)

1. **O catálogo do pack.**
   - `docs/modpack/00-catalogo.md` (03/10/2026): "O pack ainda não tem nenhum mod. Nenhum mod nosso, nenhum de terceiros".
   - `docs/curseforge/00-curseforge.md` (30/10/2026) e o `lab/monta_modpack.py:18`, `:30`: o zip com os 6 mods nossos e a Fabric API.

   A frente dos gráficos põe mods de fora no pack, e o catálogo é a porta deles.
2. **O plano da conta.**
   - A memória diz Max 5x: a 1ª linha do `MEMORY.md` e [[plano-max-5x]], de 25/10/2026.
   - O `get_usage` diz "Ultra": em 14/11/2026 (`semana-dupla.md:90`) e hoje, às 20:20.

   A régua de ~5 M eq por ponto é do Max 5x; a única medida no Ultra deu 8,3.
3. **Os pontos das frentes da 3I à 4D e da autoauditoria.** Nas tabelas de [[estimar-custo-antes]], eles são o M eq dividido por 5, não a
   medida: "a 4R custou ~17 pontos" é uma conversão. Quem refizer a régua usa os M eq e o `get_usage` dos períodos
   (`semana-dupla.md:80-87`).

---

## 8. Os riscos do processo

1. **A pista pesada é o gargalo, e a Alpha a alonga.** As rodadas novas (a noite, o som, os presets) também pedem a máquina, e a medida
   do FPS e do som pede a máquina SOZINHA: sem build e sem a sessão de vídeo renderizando no Blender.
2. **O loot e o som batem no mesmo registro**, o da decoração (`BlocosDaDecoracao.java:38-40` e o `Mobilia`) e o do Carros
   (`BlocosCarros`). Sem a reserva, o merge briga.
3. **"Nenhum baú" não sai da troca de hoje.** Onde a região não deixa escrever, o `Mobiliar` não troca, e o baú do jogo fica
   (`Mobiliar.java:250`). O baú tem de sair na fonte (`Construcao.java:433-436`), e a prova é o censo do mundo, não só o teste.
4. **A tecnologia é nova e não tem régua:** o 1º mob, o GameTest, o motor de som e os mods de render (+50 a 100%).
5. **Os mods de fora podem mudar o que o dono já aprovou:**
   - o Sodium desenha os blocos por outro caminho, e a luz da via e o piscar foram conferidos sem ele (a lição). Que o Iris pede o
     Sodium no 1.20.1 se confere na ficha;
   - o shader pack pode passar por cima da neblina e do céu da Atmosfera (os mixins do cliente);
   - cada veículo é desenhado a cada quadro, sem nível de detalhe, e o FPS nunca foi medido, numa máquina só com a placa integrada.
6. **A foto parada não julga o que se mexe nem o que se ouve.** Sem a noite medida, a captura e o jogo do dono, o "terror" e o "eco" ficam
   sem prova.
7. **O som e a licença.** O som orgânico vem do ElevenLabs ou de gravação livre (a lição). O plano grátis do ElevenLabs "não tem licença
   comercial e pede o crédito" ([[narracao-pelo-elevenlabs]]), e o pack sai publicado na CurseForge.
8. **O relógio.**
   - A 3,2 pontos por hora, o 1º 100% cai na madrugada de 21/11, e a obra espera o dono acordar.
   - A 2ª cota pode acabar antes de 26/11 às 17:00: sem o uso extra, tudo para até a renovação.
9. **O main sujo** (a 1.2): o 1º worktree herdaria o que não foi commitado.
10. **O disco tem 38 GB livres (93% usado).** As gravações, as capturas, os mundos das noites e as cópias de trabalho somam, e nada sai do
    disco sem o sim do dono (a D5).
11. **A criatura fica no save.** Sem a regra do amanhecer, as criaturas se acumulam noite a noite: o custo do servidor sobe e o terror vira
    rotina.
12. **O tempo do dono vira fila.** O jogo à mão, o ouvir dos sons e as gerações do ElevenLabs são passos dele; se a frente depender deles
    no meio, ela para.

---

## 9. As perguntas ao dono (cada uma com o padrão, que vale até a resposta)

1. **O terror se julga jogando.** O dono passa uma noite no fim da frente das criaturas, na rodada à mão, e as ressalvas dele viram
   pacotes? *Padrão:* sim, uma vez, no fim; até lá vale o medido no jogo ([[medido-no-jogo-vale]]).
2. **Os sons orgânicos** (a criatura, os passos, a madeira, o metal): o ElevenLabs pago, com a licença comercial, as gravações livres
   (CC0), ou os dois? *Padrão:* as gravações livres, com o crédito no doc; o ElevenLabs só com a licença confirmada.
3. **Os mods de fora** (o Sodium, o Iris, o shader pack de partida e um mod de som, se o eco vier de fora):
   - o sim para baixar cada um (o nome, a fonte e o tamanho);
   - a regra de entrada no zip: só pelo manifesto, quando a licença não deixar pôr o arquivo.

   *Padrão:* o integrador traz a lista uma vez, com a licença de cada um, e nada se baixa antes do sim.
4. **Só a criatura se mexe.** O resto continua parado, e abrir o móvel ou o porta-malas é a tela do inventário, sem animação: confere?
   *Padrão:* sim.
5. **O servidor dedicado:** a Alpha precisa provar o multijogador (que o servidor sobe, que a criatura e o loot funcionam nele)?
   *Padrão:* sim, num teste de fumaça na integração final.
6. **A máquina sozinha:** a sessão de vídeo combina não renderizar no Blender nas janelas das medidas de FPS e de som? *Padrão:* o
   integrador pede pelo SendMessage e espera a `cliente-video` livre.
7. **O zip antes do envio:** testar numa instância nova da CurseForge, o que nunca foi feito? *Padrão:* sim, com o sim do dono para criar a
   instância; o envio, só com o sim dele.
8. **As divergências da seção 7:** qual vale, o catálogo de 03/10/2026 ou o zip de 30/10/2026; e o plano da conta, Max 5x ou "Ultra"?
   *Padrão:* o zip vale, e a reserva corrige o catálogo; a régua se mede de novo no 1º lote.

---

## 10. As fontes

- **O pedido:**
  - `docs/design/03-alpha-jogavel.md` (inteiro).
- **A rota nova e a semana dupla:**
  - `docs/design/estudos/rota-nova/plano.md:1-120` (o resumo e a régua), `:203-354` (a ordem, a 2.3, o calendário), `:356-451` (a 3.0) e
    `:856-983` (a base técnica: a B1 e a B5);
  - `docs/design/estudos/rota-nova/semana-dupla.md` (inteiro);
  - `docs/design/estudos/rota-nova/LEIA.md`.
- **A decoração 3:**
  - `docs/design/estudos/decoracao3/lista.md:1600-1727` (a §6, a §7.1 a §7.4);
  - `docs/design/estudos/decoracao3/LEIA.md:630-660`.
- **A memória**
  (`C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`):
  - o processo: `decoracao-aprovada-replicar`, `cota-semanal-ate-75` (com o trecho de 19/11/2026), `vaga-um-build-por-vez` e
    `estimar-custo-antes`;
  - a semana dupla e a Alpha: `semana-dupla-19-a-26-11` (com o trecho de 19/11/2026), `pedido-alpha-jogavel` e
    `ambientacao-guardada-para-depois`;
  - as duas instâncias: `instancia-do-jogo-separada` e `duas-instancias-do-minecraft`;
  - as regras tocadas: `sem-mobs-comuns`, `virus-noturno-e-dia-z`, `loot-overhaul-futuro`, `sem-fogo-nem-lava`, `ordem-depois-do-m4a2`,
    `medido-no-jogo-vale`, `respostas-da-rota-nova` (a P28) e `narracao-pelo-elevenlabs` (a licença);
  - o índice: `MEMORY.md`.
- **As lições:**
  - `docs/aprendizados/00-indice.md` e os 43 arquivos da seção 6, lidos inteiros.
- **A arquitetura:**
  - `docs/arquitetura/00-mapa.md`, `01-ambiente.md`, `04-os-mods-do-pack.md`;
  - `05-ferramentas-de-teste.md:1-80`;
  - os trechos do 06, do 07 e do 14 citados acima.
- **O pack:**
  - `docs/modpack/00-catalogo.md` e `docs/curseforge/00-curseforge.md`.
- **O código, lido em 19/11/2026:**
  - os de build: `mods/build.gradle`, `mods/settings.gradle`, `mods/gradle.properties`, `mods/dev/build.gradle` e o `maxHeapSize` dos
    `build.gradle` do Carros, das Ruínas e da decoração;
  - as Ruínas: `Construcao.java:350`, `:433-436`;
  - a decoração: `Guardados.java:1-60`, `Mobiliar.java:236-285`, `BlocosDaDecoracao.java:38-40`;
  - o cliente das Ruínas: `ModelosDosTrilhos.java:55-99`;
  - o dev: `Roteiro.java:51`;
  - as greps dos `SoundType`, dos baús, das entidades, do GameTest e do sono;
  - o pack: `lab/monta_modpack.py:1-40`;
  - o lab: `lab/t_docs.py:60-140`, para saber o que ele confere.
- **O código do jogo,** pelo `python lab/fonte_mc.py`:
  - `Mob.java:410`, `:464`, `:1390-1401`; `Player.java:868-870`; `MeleeAttackGoal.java:82`;
  - `EntityDataSerializers.java:33-151`;
  - `EntitySleepEvents.java:64`; `FabricGameTest.java:26`; `package-info.java:59-74` (o GameTest);
  - o `TickCommand`, com 0 ocorrências.
- **Fora do repositório:**
  - `C:\Users\pedro\.devilsden-build\integrador\vaga_de_build.sh`, `rodada_em.sh` e `custo_da_frente.py`;
  - a pasta `vagas\`.
- **As medidas de 19/11/2026:**
  - o `get_usage` (20:20);
  - o `df` do disco C:;
  - o `tasklist` do java;
  - o `Win32_VideoController` e o `Win32_Processor`.
