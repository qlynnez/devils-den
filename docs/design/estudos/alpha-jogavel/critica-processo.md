# A Alpha jogável: a crítica do processo, do custo e do calendário

atualizado: 19/11/2026
cobre: a crítica independente do `plano-rascunho.md` da Alpha no jeito de trabalhar (o paralelo, a pista pesada, as famílias, os merges, as provas, o pacote e a instalação limpa), no custo (a régua medida, os alvos, a cota) e no calendário (o caminho crítico, a primeira leva, o relógio), com a gravidade, o onde, o problema e a correção de cada ponto

19/11/2026, ~21:00 a ~22:30 · um crítico da frota de planejamento da Alpha, só leitura no projeto e na memória (o único arquivo escrito
é este). Leu inteiros o pedido (`docs/design/03-alpha-jogavel.md`), o plano (`docs/design/estudos/alpha-jogavel/plano-rascunho.md`) e o
`levantamento-processo.md`; leu por seção a `pesquisa-pacote.md` (§4, §5, §7, §8) e o `levantamento-cliente-e-pacote.md` (§7, §8); a
fábrica (`docs/design/estudos/rota-nova/semana-dupla.md:42-401`); a memória do custo, da vaga, da cota e das frentes medidas; os
scripts da vaga e da rodada; o código que as provas usam. E mediu a conta, a máquina e as ferramentas.

**Como ler.** O plano é citado por linha (`:NN` é `plano-rascunho.md:NN`). **FATO** é o que foi lido, medido ou citado; **PROPOSTA** é
deste crítico. As memórias vão entre colchetes duplos; `[lev-X §n]` e `[pesq-X §n]` são os relatórios desta pasta.

---

## 0. Em uma página

**O veredito.** A arquitetura e as famílias do plano estão boas: os 4 pedidos caem em mods e arquivos quase separados, o tronco abre o
encaixe e as folhas vêm depois, nada se baixa sem o sim do dono e nenhum corte fica calado. O que não fecha é o modelo do tempo e do
custo, e as ferramentas de parte das provas:

1. **A cota é o limite, e o calendário da 0.4 é o melhor caso.** A tabela pede ao mesmo tempo o custo de baixo e a régua de 8,3 M eq por
   ponto. Outra janela medida no plano Ultra (a 4D, 13/11) aponta ~5 a 6 para o trabalho de código. No meio, a Alpha custa ~250 a ~300
   pontos contra ~185 até 26/11 às 17:00: o esperado é a obra parada de ~22-23/11 a 26/11, o conteúdo fechando em ~27 a 29/11 e as duas
   filas de moderação depois.
2. **Seis pacotes de uma vez gastam a 2ª cota nas folhas.** Não há reserva para o fim do caminho crítico (a calibração, a AA, a P1), e a
   fila põe a V2 e a V3 atrás da G1, da S1, da G3 e da P0. Com a cota presa, mais paralelo antecipa a parada, não a entrega.
3. **A calibração da V5 não roda como está escrita.** O roteiro para em 20 min, a rodada apaga o mundo `teste_*` a cada roteiro, a trava
   das fotos cai aos 90 min, e não há passo de movimento: as "3 noites seguidas" não existem, e a noite com o jogador parado e imune não
   mede a caça.
4. **A pista pesada não está garantida pelos scripts.** A rodada começa no meio do build do trem, as vagas leves rodam junto do build, os
   testes do Carros não são leves, e nenhum script olha o Blender da sessão de vídeo.

**O calendário** (PROPOSTA, seção 4): sem mudança, vale o (b) do próprio plano. Com a reserva, o corte da Alpha 1.1, quatro pacotes no
começo, o trem expresso no caminho crítico e os pedidos enxutos, o núcleo pode caber nas duas cotas e a AA e a P1 caírem em 24 e 25/11;
a régua medida nas primeiras 6 h decide. As alavancas que só o dono move: aceitar a parada, ligar o uso extra (com o preço dito) ou
cortar a 1.1.

**Os 19 pontos** (seção 2): 4 de gravidade alta, 12 média e 3 baixa.

---

## 1. O que se conferiu (FATO)

- **A conta**, pelo `get_usage` às 21:44 de 19/11/2026: o plano "Ultra"; a semanal de todos os modelos em **12%**, renova em 26/11/2026
  às 20:00 UTC (17:00 de Brasília); o uso extra desligado. A série com esta frota rodando: 4% às 19:51, 7% às 20:20, 11% às 20:50
  ([[pedido-alpha-jogavel]]; [lev-processo §1.2]; `:21`) e 12% às 21:44.
- **O contexto deste crítico**, no mesmo `get_usage`: 460.787 tokens (46% de 1 M), ~59 mil deles fixos (as ferramentas 22.039, as do
  MCP 12.602, os skills 9.951, a memória 9.670, o prompt 4.941), depois de ler o plano, o levantamento do processo, oito memórias e
  trechos de outros arquivos.
- **A máquina às 21:44:** nenhum `java.exe` e nenhum `blender.exe`; a pasta `C:\Users\pedro\.devilsden-build\vagas\` vazia; o disco C:
  com 38 GB livres de 475 (92%, o `df`); o `run` das rodadas com 6,15 GB e a cópia do código sem `docs/design` e `docs/video` com
  ~0,7 GB.
- **O main** no `8a60247b`. O `git diff --stat`: `CLAUDE.md` (+1), `docs/arquitetura/00-mapa.md` (+1) e `lab/t_docs.py` (+2 −1), a porta
  da CurseForge de 30/10/2026; `docs/curseforge/` e `lab/monta_modpack.py` fora do Git; a junção do cofre
  (`C:\Users\pedro\Obsidian\DevilsDen\curseforge`) já existe desde 30/10/2026.
- **Os scripts da pista** (`C:\Users\pedro\.devilsden-build\integrador\`):
  - o `vaga_de_build.sh` espera a `cliente-modpack` (`:24`) e roda `gradlew.bat build --offline` (`:31`);
  - o `rodada_em.sh` para pela `cliente-video` (`:7`), espera a `cliente-modpack` e a dá como abandonada aos 90 min (`:10-13`), apaga o
    save `teste_*` de cada roteiro (`:17-19`) e roda o `:dev:runClient --offline` do worktree, sem argumentos do Gradle (`:21`). Ele
    não olha a `vaga1`;
  - o `custo_da_frente.py` lê uma transcrição por vez.
- **O roteiro:** os passos são `mundo`, `esperar`, `comando`, `aguardar_arquivo`, `foto`, `sincronizar`, `distancia`, `chave`, `sair` e
  `entregar` (`mods/dev/src/main/java/com/devilsden/dev/roteiro/Roteiro.java:38-48`); o limite de 20 min é uma constante (`:51`); o mundo
  novo nasce no criativo, com o baú bônus desligado (`new WorldOptions(semente, true, false)`), e o mundo que existe é reaberto
  (`mods/dev/src/client/java/com/devilsden/dev/client/ExecutorRoteiro.java:198-206`).
- **O build:** `org.gradle.parallel=true` e o daemon com `-Xmx2G` (`mods/gradle.properties:8-9`); os executores dos testes: o Carros com
  6.144 MB (`mods/carros/build.gradle:45`), as Ruínas, a decoração e o dev com 2.560 MB cada; o dev só tem as execuções `client` e
  `server` (`mods/dev/build.gradle:69-77`) e carrega os módulos pelos source sets (`:36-67`); `mod_version=0.1.0`
  (`mods/gradle.properties:19`).
- **O GameTest:** a classe se registra no ponto de entrada `fabric-gametest`
  (`net/fabricmc/fabric/impl/gametest/FabricGameTestModInitializer.java:31`, pelo `python lab/fonte_mc.py --busca fabric-gametest`); os
  pontos de entrada do dev ficam no `fabric.mod.json` dele (`mods/dev/src/main/resources/fabric.mod.json:12`).
- **A decoração**, para os ganchos (`mods/decoracao/src/main/java/com/devilsden/decoracao/`): o som fixo por bloco
  (`BlocosDaDecoracao.java:40`); a classe escolhida pelo `m.duplo()` antes do `m.guardado()` (`:43-44`); o tipo da ficha pelo
  `Mobilia::guardado` (`:56`); a ficha com 27 lugares fixos e a tela de 3 linhas (`bloco/GuardadoBlockEntity.java:29`, `:73-74`, `:94`).
- **O som gravado:** o `ffmpeg -list_devices true -f dshow` lista só a câmera e dois microfones; o ffmpeg desta máquina tem os
  dispositivos `dshow`, `gdigrab` e `lavfi`.
- **A régua no plano Ultra**, pela memória:
  - a frota da rota nova: 66,7 M eq e 8 pontos, e a notificação dizia 8,56 M de tokens (14/11; [[estimar-custo-antes]], a 21ª medida);
  - a 4D: 55,6 M eq, com a semanal de 37% a 50% em 13/11 das 09:50 às 16:00, "só com a 4D e o integrador rodando" (a 19ª medida;
    [[frente-4d-feita]]; `semana-dupla.md:85`);
  - a AA da decoração: ~92,8 M eq da agente com a última passada, mais a revisão (~3,1 M) e a reverificação (~1,9 M) em tokens da
    notificação ([[autoauditoria-final-feita]]).
- **As somas do plano:** a tabela da 0.2 confere (970 / 1.445 M eq; 175 a 279 h; 26 a 35 builds; 44 a 51 rodadas), e a conta da 0.3
  também (1.174 a 1.994 M eq; 141 a 400 pontos; ~243 no meio).

---

## 2. Os problemas

### 2.1 [alta] A cota prende a obra no caso esperado, e o calendário da 0.4 é o melhor caso das duas incertezas juntas

**Onde:** 0.3 (`:100-117`), 0.4 (`:137-157`), 4.5 (`:1589-1602`).

**O problema (FATO):**
- A tabela do calendário (`:137-146`) é a leitura (a), que o próprio plano define como o custo de baixo (~1.170 M eq) **e** a régua de
  8,3 M eq por ponto (`:149-150`): as duas pontas favoráveis ao mesmo tempo.
- O plano diz que o 8,3 "é a única medida no 'Ultra'" (`:107-108`). Não é. A 4D rodou no Ultra de 09:50 às 16:00 de 13/11, só com o
  integrador: 55,6 M eq da frente em 13 pontos, ~4,3 M eq por ponto só com ela. Para dar 8,3, o integrador e as outras sessões teriam de
  gastar ~52 M eq em 6,2 h, ~8,4 M eq por hora, quase o ritmo da própria frente (~9,0). As duas janelas do Ultra discordam: a frota de
  leitura dá ≥ 8,3, e a frente de código, de ~4,3 a ~6. A Alpha é trabalho de código.
- A cota que existe: 12% às 21:44, com os críticos ainda rodando. A 1ª leva começa com ~85 pontos na 1ª cota; com o reinício, ~185 até
  26/11 às 17:00, menos o que a sessão de vídeo gastar (ela gasta da mesma conta: [[duas-instancias-do-minecraft]];
  `semana-dupla.md:298`). O plano conta 189 e não desconta as outras sessões (`:112-113`).

**A conta (PROPOSTA):** o meio do plano (~1.580 M eq) a 5,5 a 6,5 M eq por ponto dá ~245 a ~290 pontos; com a AA corrigida (2.10),
~250 a ~300. Faltam de ~65 a ~115 pontos depois das duas cotas: o (b) do plano é o esperado (o conteúdo fecha em ~27 a 29/11), e a ponta
de cima passa da cota de 26/11 (100 pontos) e entra na de 03/12.

**A correção (PROPOSTA):**
- a 0.4 mostra o (b) como o esperado, e o (a) como o melhor caso;
- a mensagem curta ao dono (2.13) leva o custo em pontos e em cotas, o calendário esperado e as três alavancas: (i) aceitar a parada; (ii)
  ligar o uso extra, com o preço em dólares calculado pelo integrador na tabela vigente da conta (decisão e dinheiro do dono, nunca do
  agente); (iii) o corte da Alpha 1.1 (2.2), com o resto na 1.2;
- a régua se refaz nas primeiras 6 h, pela soma de todas as transcrições (2.14), e o calendário vai de novo ao dono.

### 2.2 [alta] Não há reserva de cota para o fim do caminho crítico; com seis juntos, a 2ª cota vai para as folhas

**Onde:** 0.3 (`:114-115`), 0.5 (`:163-170`), 4.2 (`:1544`, `:1551-1552`), 4.4 item 3 (`:1585-1586`), 4.5 (`:1596-1598`).

**O problema (FATO):**
- O próprio plano diz que a 2ª cota acaba "entre 21 e 23/11" no ritmo de 3 a 5 pontos por hora (`:1596-1598`).
- O fim do caminho é sequencial: a calibração da V5 espera a V4 e a V1 no main (`:1544`); a AA, "todas as frentes de conteúdo no main"
  (`:1551`); a P1, a AA e o projeto de mod aprovado (`:1552`). No próprio (a), a AA cai em 24/11 e a P1 em 25/11 (`:143-144`).
- A fila da 4.4 (`:1585-1586`) põe a G1, a S1, a G3 e a P0 antes da V2 e da V3, que o plano diz estarem no caminho crítico (`:1554`).
  Quando o tronco da V1 chegar ao main, as vagas podem estar cheias de folhas.
- Logo, "uma parada por cota deixe o jogável pronto" (`:114-115`) não se garante: a cota acaba com as folhas andando e a calibração, a
  AA e a P1 sem cota. A semana dupla mediu que "o que derruba a meta é PARAR" (`semana-dupla.md:48-50`); o (b) para a obra inteira por
  ~3 a 4 dias.
- Com a cota presa, mais paralelo não adianta a entrega: só antecipa a parada.

**A correção (PROPOSTA):**
- **a reserva:** ~25 a 40 pontos para a calibração da V5, a AA (corrigida, 2.10) e a P1, pelos alvos do plano × 1,21. Quando o que
  resta da 2ª cota chegar à reserva, nenhuma frente fora do caminho começa;
- **o corte da Alpha 1.1**, escrito antes da 1ª leva: o que entra se a cota acabar. Um exemplo: V0, V1, V4, V5, a V6 com a voz reserva,
  L0, L1 sem a parte 2, L2 sem os trens, S0, S1, S2 sem o humor, G0, G1 e G3; a G2 e os planos de corpo extras da V2 vão para a 1.2. A
  AA e a P1 rodam sobre o corte;
- **a fila:** a frente do caminho crítico passa à frente (uma vaga fica reservada para ela);
- **o ritmo:** com a cota presa, o paralelo que leva a 2ª cota até perto de 26/11 às 17:00 sem parar o caminho crítico;
- **a fila de máquina:** antes da pausa segura dos 97%, os builds e as rodadas de medida que já têm código pronto vão num script, sem
  agente, e rodam no vão; o resultado se lê na renovação.

### 2.3 [alta] As noites medidas da V5 (no caminho crítico) e os "dias seguidos" da V0 não rodam com o roteiro de hoje, e a noite parada não mede a caça

**Onde:** V5 itens 1, 9 e 10, as provas e o custo (`:1027-1030`, `:1043-1047`, `:1052-1054`, `:1059`); V0 provas (`:866-868`); 3.0 regra 10
(`:704-708`); E1 (`:787-818`).

**O problema (FATO):**
- O roteiro para em 20 min, uma constante (`Roteiro.java:51`). A V5 conta "~25 min cada" (`:1059`).
- A noite da `JanelaDaNoite` vai de 13.000 a 23.459 ticks (`:848-849`): 10.459 ticks, ~8,7 min. Cabe uma noite por roteiro, como o próprio
  levantamento escreveu ([lev-processo §4.3]).
- O `rodada_em.sh` apaga o save `teste_*` de cada roteiro antes de rodar (`:17-19`), e a regra 10 manda os mundos `teste_alpha_<id>`
  (`:704`). As "3 noites seguidas" (`:1045-1046`), "a contagem viva ao meio-dia depois de 3 noites" (`:1054`) e os "3 dias seguidos" da
  V0 (`:866-867`, uma hora de jogo) não têm como rodar no mesmo mundo. O executor reabre o mundo que existe
  (`ExecutorRoteiro.java:198-200`): o caminho é um nome sem `teste_`, que o plano não prevê.
- A trava das fotos é dada como abandonada aos 90 min (`rodada_em.sh:11`): um lote de 9 noites (~2,5 h) perde a trava no meio, e outra
  rodada abre o jogo junto.
- O roteiro não tem passo de movimento (`Roteiro.java:38-48`). O jogador da noite medida fica parado e imune: não foge, não bate e não
  perde vida. A intensidade do diretor sobe com o dano (+2 por ponto de vida, `:1028`), o atordoado vem do golpe do jogador, e a graça
  pede a morte. A perseguição (20 a 60 s), o "perde o jogador", o tempo atordoada e a graça ao renascer não se medem assim.

**A correção (PROPOSTA):**
- a E1 ganha, antes da calibração:
  - o limite por roteiro (um passo `limite MIN`, só nos roteiros de medida);
  - a trava das fotos com o PID, no molde da `vaga1` de 06/11 ([[vaga-um-build-por-vez]]);
  - os passos `andar`, `correr` e `olhar`;
  - um comando do dev que faz o jogador fugir da criatura e bater nela (o "jogador de teste");
- a V5 mede uma noite por roteiro, num mundo de nome sem `teste_` (que o script não apaga); um `/dd criatura noite N` põe o degrau da
  escalada; cada chamada do `rodada_em.sh` fica abaixo de 90 min;
- a V5 escreve o que a noite parada prova (o horário do diretor: os sinais, os vultos, as distâncias e a luz do nascer) e o que só o
  jogador de teste e a noite do dono provam (a caça, o atordoado, a graça);
- o "~25 min" vira ≤ 20 min, ou passa a usar o limite novo.

### 2.4 [alta] A pista pesada: as regras do build e das fotos não estão nos scripts, e as vagas leves não são leves

**Onde:** B0.3 (`:769-771`), 4.3 (`:1557-1571`), 4.4 item 4 (`:1587`), 3.0 regras 5 e 11 (`:681-684`, `:709-710`), E1 item 6 (`:809-810`).

**O problema (FATO):**
- O build não começa com a rodada aberta (`vaga_de_build.sh:24`), mas a rodada não olha a `vaga1`: o `rodada_em.sh` só para pela
  `cliente-video` (`:7`) e espera a `cliente-modpack` (`:10-13`). A rodada começa no meio do build do trem. A regra da 4.4 (`:1587`)
  vale num sentido só.
- A B0.3 só proíbe o leve "junto dos testes de tempo do trem" (`:770-771`). A regra da memória é maior: "Enquanto o build inteiro ou as
  fotos da frente do caminho crítico rodam, a outra não roda módulo inteiro nem teste de tempo" ([[vaga-um-build-por-vez]]).
- O build roda os executores em paralelo (`mods/gradle.properties:9`): o Carros com 6.144 MB, as Ruínas, a decoração e o dev com 2.560 MB
  cada, e o daemon com 2 GB (`:8`): até ~15,5 GB de 22,7 GB. Na onda 4, ~1 build em 3 morreu, vários sem memória
  (`semana-dupla.md:114-115`).
- "Os testes dos mods tocados" (`:681`) não são leves para quem toca o Carros: o Carros refeito sozinho levou 60 min em 14/11 ([lev-processo
  §4.1]). A L2 e a S0 (que toca o núcleo, a decoração, as Ruínas e o Carros) rodariam quase um build inteiro numa "vaga leve".
- A sessão de vídeo renderiza no Blender por horas na placa, sem a trava `cliente-video` ([[duas-instancias-do-minecraft]]); nenhum script
  olha o `blender.exe`. A combinação pelo SendMessage pode ficar presa na aprovação do dono do outro lado (a mesma memória).

**A correção (PROPOSTA):**
- a B0.3 põe no `rodada_em.sh` a espera da `vaga1`;
- uma trava `maquina-sozinha` (o FPS, o som gravado, as noites, os testes de tempo) que fecha as vagas leves e confere pelo `tasklist` o
  `blender.exe` e outro cliente `java.exe`; as janelas dela combinadas com o dono na mensagem curta (2.13), não só pelo SendMessage;
- as vagas leves fecham durante o build inteiro do trem, não só nos testes de tempo;
- nas vagas leves, só os testes das classes mudadas (`:carros:test --tests X`; nunca o `build` com `--tests` na mesma linha, a lição); as
  suítes inteiras do Carros, das Ruínas, da decoração e do dev só no trem;
- os daemons do Gradle entram na medida da memória (um por build ao mesmo tempo, 2 GB cada).

### 2.5 [média] O pacote de 3 a 6 pontos não foi aplicado, e a leitura obrigatória de relatórios inteiros infla o contexto de toda frente

**Onde:** 0.2 (`:71-96`), 0.5 (`:163`), 3.0 regra 1 (`:663-667`), os "Ler antes" (`:822`, `:1097`, `:1210`, `:1310`).

**O problema (FATO):**
- A fábrica que o dono aprovou (a D2) define o pacote como "de 3 a 6 pontos", com "o contexto do agente abaixo de ~250 mil"
  (`semana-dupla.md:207-208`). Das 23 frentes, 14 têm alvo ≥ 45 M eq (de 5,4 a 9 pontos na régua de 5 a 8,3) e teto de até 85. O plano
  chama as frentes de "pacotes" (`:163`), mas não as cortou.
- O contexto medido das frentes da decoração: a 3D releu 536,5 M em 953 chamadas (~563 mil por chamada); a 3O, a 3R e a 3C, de ~440 a
  ~470 mil ([[estimar-custo-antes]], as medidas 8, 9, 10 e 13). ~80% do custo é o contexto relido (`semana-dupla.md:151-156`).
- Os 12 relatórios têm de 42 a 71 KB; o plano, 189 KB, são 90.304 tokens pela ferramenta de leitura (~2,1 bytes por token): cada
  relatório tem de ~20 a ~34 mil tokens. Uma frente das criaturas lê dois relatórios inteiros, partes de outros dois, as seções 2 e 4 do
  plano, o CLAUDE.md, o pedido e a lore: ~110 a ~140 mil tokens, mais ~59 mil fixos (seção 1). Ela começa perto dos 250 mil antes de
  trabalhar.

**A conta (PROPOSTA):** carregar os relatórios (~110 mil a mais que um resumo) em 500 a 950 chamadas custa de ~5 a ~10 M eq por frente
(0,1 × o contexto × as chamadas); nas ~20 frentes, de ~110 a ~200 M eq, de ~13 a ~40 pontos.

**A correção (PROPOSTA):**
- cada pedido leva um resumo de ≤ ~20 mil tokens (os trechos exatos, com o caminho:linha); o relatório se abre por seção, só quando
  preciso;
- as frentes de alvo ≥ 45 viram dois pacotes nas costuras que o plano já declara: V1 (o lab | o Java), V4 (as metas e o atordoado | as
  fraquezas e as trapaças), V5 (o diretor | a calibração), L1 (a rede e as tabelas | os novos guardados e o vasculhar), L2 (o clique e o
  inventário | o avião e os miúdos), S0 (a estimativa | os registros), S2 (o gerador | o motor);
- o contexto de cada pacote no relatório dele, para a régua.

### 2.6 [média] O caminho crítico está escrito errado e sem a latência do trem; a estação em lote não serve às frentes que iteram

**Onde:** 4.2 (`:1544`, `:1554-1555`), 4.3 (`:1563-1569`), 3.0 regra 3 (`:671-675`), o diagrama da 0.4 (`:123-135`).

**O problema (FATO):**
- A linha `:1554` diz R-A → V0 → V1 (o Java) → V2 e V3 → a calibração da V5. A tabela da mesma seção diz que a calibração espera "a V4 e a
  V1 no main" (`:1544`): a V2 e a V3 não a seguram, e a V4 (10 a 16 h, 2 builds) falta no caminho escrito. São dois ramos de tamanho
  parecido.
- "Uma folha só começa depois que o tronco dela está no main" (`semana-dupla.md:266`), e o main só recebe pelo trem, "a cada ~6 h"
  (`:1563`), com o build de 65 a 76 min, mais 60 se o Carros cair pelo teste de tempo. Cada passagem de tronco a folha espera de ~3 a ~8
  h. O caminho tem 4 passagens (a V0, a V1, a V4, a calibração): de ~12 a ~30 h que os "~2,5 a 4 dias" (`:1554-1555`) não contam.
- A tabela da 0.2 soma de 44 a 51 rodadas de frente. A conta da 4.3 (`:1568-1569`) supõe ~12 rodadas em lote, uma por trem, e não conta
  os builds que morrem (~1 em 3 na onda 4) nem o Carros refeito. As frentes que iteram no olho (a V1 com 3 rodadas, a V3 com 2 a 3, a G0
  e a G1 com 3) teriam uma olhada por trem.
- O `rodada_em.sh` compila e abre o jogo do próprio worktree (`:21`), sem o build inteiro: a frente pode olhar sem esperar o trem.

**A conta (PROPOSTA):** ~12 trens de 90 a 140 min (com as mortes e o Carros), ~33 a ~38 h de rodadas das frentes e ~2 h da instalação
dão ~55 a ~70 h de pista pesada, ~11 a ~14 h por dia em 5 dias, contra os ~35 a 45 h da 4.3.

**A correção (PROPOSTA):**
- o caminho escrito em dois ramos (V0 → V1 → V2 ‖ V3 → AA; V0 → V4 → a calibração, com a V1 → AA), com a latência do trem em cada
  passagem;
- o trem expresso no caminho crítico: o tronco do caminho entra no próximo build livre da pista, sem esperar a cadência de 6 h;
- as frentes do caminho crítico fazem as próprias rodadas pelo `rodada_em.sh` do worktree, com prioridade na pista; a estação em lote
  fica para as outras;
- a fila da 4.4 com a V2 e a V3 antes da G1, da S1, da G3 e da G2.

### 2.7 [média] A primeira leva: seis contra o padrão da D3, com a G0 parada e a P0 em 9º lugar, embora a moderação seja o poste mais longo

**Onde:** 0.5 (`:159-170`), 4.4 (`:1573-1587`), Q64 (`:1702`).

**O problema (FATO):**
- O padrão da D3 é "começar com 4 e subir pela medida" (`semana-dupla.md:398`), e a memória diz que a D2 a D5 valem para a Alpha com os
  padrões ([[semana-dupla-19-a-26-11]], o parágrafo de 19/11). O plano começa com 6 (`:163`) e dá à Q64 o padrão 6 (`:1702`). A trava de
  coerência do `CLAUDE.md` pede citar as duas versões e perguntar, não escolher.
- A G0 entra na leva, mas o Iris espera o sim da Q60 (a mensagem sai depois das 22:30) e a medida espera o `medir_fps`, que só chega ao
  main pelo trem, depois da B0.1 e do ensaio (`:783-785`). A S2 não está no caminho crítico.
- A P0 é a 9ª da fila (`:1585-1586`). A moderação tem duas filas por versão, sem prazo documentado ([pesq-pacote §5]); a página do projeto
  1774805 dá 404 (`:1423`); a pesquisa recomenda abrir o projeto de mod "já", com o código de hoje ([pesq-pacote §7] item 3).

**A correção (PROPOSTA):** começar com quatro (a V0, a V1 no lab, a L0, a E1). A P0 entra assim que a Q58 tiver resposta, com a 1ª entrega
curta: o projeto de mod com os módulos de hoje, para o dono enviar e o relógio da moderação começar. A G0 e a S2 entram com a Q60 e o
`medir_fps` no main. Sobe a seis pela régua medida e pela memória medida.

### 2.8 [média] A R-A em "~1 h" é otimista, toca os arquivos de outra sessão e segura a V0

**Onde:** R-A (`:727-764`), 4.2 (`:1535`), 0.5 (`:161`).

**O problema (FATO):**
- A R-A tem de mexer no `00-mapa.md`, no `lab/t_docs.py` e na `MODS` do `lab/monta_modpack.py` (os itens 1 e 3, `:730-735`, `:750-752`),
  e a P0 no `docs/curseforge/`. Os três primeiros estão modificados no main com a porta da CurseForge, parada desde 30/10/2026, e os dois
  últimos estão fora do Git (seção 1). O item 4 manda "combinar com a sessão dona" (`:753-755`), e ninguém sabe ainda quem ela é.
- A prova da R-A inclui os testes da decoração e do dev com as digitais exatas (`:761-762`): são suítes que entram no build de 65 a 76 min.
- A R-A é do integrador, o laço principal, de contexto grande. A regra da memória: "A produção pesada vai para um agente de contexto
  limpo, e o principal só dispara e confere" ([[estimar-custo-antes]]).

**A correção (PROPOSTA):**
- **R-A1** (~1 h, sem tocar os 5 arquivos sujos): os 2 cascos, o registro no dev (com os GameTests de todas as frentes já no
  `fabric-gametest`, 2.9), o `SaisTest` e o `Medo` no núcleo. Libera a V0;
- **R-A2**, em paralelo à V0, por um agente de contexto limpo: os ganchos da decoração, do Carros e dos desenhistas, com as digitais;
- **a porta da CurseForge:** perguntar na mensagem curta se o integrador a commita como está (é pequena e completa, com a junção do cofre
  feita) ou se espera a sessão dona. Até lá, a R-A não toca o `00-mapa.md` nem o `t_docs.py`.

### 2.9 [média] Os ganchos da R-A não cobrem a S0 e a L1, e há arquivos quentes sem dono

**Onde:** R-A item 2 (`:736-749`), S0 item 2 (`:1225-1230`), L1 itens 3 e 4 (`:1147-1153`), as provas da L1 e da L2 (`:1163-1164`,
`:1199-1201`), a V2 e a V3 (`:938-939`, `:965-966`), 4.1 (`:1496-1513`).

**O problema (FATO):**
- O registro dá UM som por bloco (`BlocosDaDecoracao.java:40`); escolhe a classe pelo `m.duplo()` antes do `m.guardado()` (`:43-44`: o
  móvel de dois blocos não guarda); e monta o tipo da ficha pelo `Mobilia::guardado` (`:56`). A ficha tem 27 lugares fixos e a tela de 3
  linhas (`GuardadoBlockEntity.java:29`, `:73-74`, `:94`).
- A S0 quer o `getSoundType(BlockState)` nos móveis com variantes (`:1228-1230`), um método das classes `bloco/BlocoMovel*.java`. A L1
  quer os guardados de 5, 9, 18 e 27 lugares e o vasculhar (`:1151-1153`): a escolha da classe, o tipo da ficha e a ficha. O gancho da
  R-A, que "passa a ler os dois" (`:742`), só troca o som fixo e a lista: a S0 e a L1 acabam no registro quente (D-r) e nas mesmas classes
  de `bloco/`.
- Os GameTests se registram no `fabric-gametest` (seção 1). O `fabric.mod.json` do dev é da família dev, "só a R-A" (`:1498`), e a V0, a
  V4 e quem mais escrever GameTest mexem nele.
- A L1 e a L2 rodam juntas, e as duas precisam abrir o contêiner por comando para a foto (`:1164`, `:1200-1201`); o `ComandosLoot` é da
  L0 (`:1120`).
- A V2 e a V3 rodam juntas, e cada uma põe "a chamada" no modelo e no desenhista da V1 (`:938-939`, `:965-966`).

**A correção (PROPOSTA):**
- a R-A2 põe no `BlocoMovel` o `getSoundType(BlockState)` que lê o `MateriaisDaMobilia` pelo estado;
- a escolha da classe e do tipo da ficha passam a ler o `GuardaDaMobilia` (GUARDADO com o número de lugares, VASCULHAR, os de dois
  blocos), e a ficha lê o tamanho;
- a R-A1 registra uma classe de GameTest vazia por frente;
- o comando de abrir fica em duas classes, uma da L1 e uma da L2;
- a V1 deixa vazias as duas chamadas (o fenótipo e o animador) no modelo.

### 2.10 [média] A AA está subestimada por uma mistura de unidades

**Onde:** AA (`:1484`), a tabela da 0.2 (`:95`).

**O problema (FATO):** a AA diz "alvo 55, teto 80 M eq (a revisão e a reverificação, ~5 M, dentro)". Os ~3,1 M e ~1,9 M da decoração são
tokens da notificação, não M eq ([[estimar-custo-antes]], a 20ª medida). A 21ª medida, também um workflow de leitura, dá ~7,8 M eq por
token da notificação (66,7 / 8,56): a revisão e a reverificação mediram ~24 + ~15 ≈ ~39 M eq. A agente da AA da decoração custou ~92,8 M eq
com a última passada ([[autoauditoria-final-feita]]): a AA da decoração inteira mediu ~130 M eq. A da Alpha cobre quatro domínios, as
noites medidas de novo e a noite do dono.

**A correção (PROPOSTA):** a AA com alvo ~110 a 130 e teto ~160 M eq, em dois pacotes (a medida e os consertos | a revisão independente
e a reverificação); o custo dos workflows sempre em M eq, pela transcrição.

### 2.11 [média] O som não tem como ser gravado pelo caminho reserva nesta máquina, e os passos não tocam sem movimento

**Onde:** E1 item 4 (`:803-805`); as provas da S0 (`:1242-1244`), da S1 (`:1266`), da S2 (`:1299-1301`) e da V6 (`:1087-1088`).

**O problema (FATO):**
- O ffmpeg desta máquina só lista a câmera e dois microfones no `dshow`, sem dispositivo de saída ("Mixagem estéreo") e sem captura WASAPI
  (seção 1). A "captura do Windows pelo ffmpeg" (`:804`) grava a sala, não o jogo.
- O escritor de WAV do OpenAL Soft é "a conferir" (`:804`): hoje nenhuma prova de som tem caminho testado.
- Sem passo de movimento (`Roteiro.java:38-48`), os passos não tocam: a S0 e a S1 não gravam os passos em cada material, nem dentro e
  fora.

**A correção (PROPOSTA):**
- a E1 prova o WAV do OpenAL Soft nas primeiras horas (pelo ambiente do `runClient` ou do `rodada_em.sh`; o nome das variáveis e do
  arquivo de configuração se conferem no OpenAL que o LWJGL traz);
- se falhar, o reserva é ligar a "Mixagem estéreo" do Windows ou instalar um cabo virtual de áudio: as duas são ações do dono
  (configuração do sistema e download), e vão na mensagem curta;
- o passo `andar` (2.3);
- até a gravação existir, a prova do som é só o ouvido do dono (2.15).

### 2.12 [média] A instalação limpa prova outro zip, é toda à mão e só acontece no fim; a fumaça do servidor não prova o que promete

**Onde:** P0 (`:1427-1438`), P1 (`:1447-1464`), Q61 (`:1699`), Q62 (`:1700`).

**O problema (FATO):**
- O pack não leva o mod dev: na instância da CurseForge não há roteiro, e todos os passos do item 2 da P1 (o log, o mundo, o `/tp`, o
  `/clima`, o F3, a noite, o loot, os 5 degraus, o eco, a memória de 4, 6 e 8 GB) são à mão. O roteiro do levantamento dá ~45 a 60 min
  do dono (os passos 3, 4, 6 e 7) e o perfil no app outros 30 a 45 min ([lev-cliente §7.2]). A Q61 fala em "~2 min".
- O zip testado é o local, do `monta_modpack.py`, com os jars em `overrides/mods` (`:1447`). O publicado é o export do app com o jar único
  do projeto de mod (`:1451-1453`), que só existe depois da aprovação do arquivo do mod ([pesq-pacote §7] item 7). O artefato publicado
  nunca passa pela instalação limpa.
- A prova da P0, "o jar único abre no jogo de teste" (`:1437`), não roda no `runClient` do dev, que carrega os módulos pelos source sets
  (`mods/dev/build.gradle:36-67`).
- A fumaça do servidor promete "sobe, a criatura nasce, o loot abre" (`:1454`). O diretor nasce por jogador, o loot abre com o clique, e
  o roteiro não conecta a um servidor.

**A correção (PROPOSTA):**
- uma fumaça cedo, na P0 (20 ou 21/11): o pack de hoje com o Fabric API 8784061, importado numa instância nova, para provar a
  importação, o YOSBR e o `options.txt` antes do fim;
- a instalação limpa com o jar exato que vai à CurseForge (o jar único), não a lista `MODS`;
- uma 2ª importação curta, do pack exportado, depois da aprovação do mod e antes do envio do pack;
- o tempo do dono reservado no calendário (~1 a 1,5 h), ou o controle do computador com a permissão dele (com o custo das capturas de
  tela dito);
- a fumaça do servidor dita como é: sobe sem erro, os GameTests no servidor, o `summon` pelo console; a criatura caçando e o loot com um
  jogador conectado só se o dono entrar.

### 2.13 [média] As decisões que travam o calendário estão enterradas em 64 perguntas; faltam a pergunta da cota e o pedido da máquina ligada

**Onde:** R-A item 6 (`:757-759`), seção 5 (`:1606-1702`), 0.4 (`:156-157`), 4.5 (`:1597-1598`), seção 6 (`:1727`).

**O problema (FATO):**
- Quatro perguntas travam o calendário: a Q60 (os downloads) trava o Iris da G0, a G1, a G2, as pontes da G3 e a S1; a Q57 decide o
  caminho da moderação (se o 1.0 foi recusado, "apagar e reenviar" é recusado, e o caminho é o ticket: [pesq-pacote §5]); a Q58 trava o
  envio da P0; a Q61, o tempo do dono. Elas vão misturadas a 60 perguntas de desenho com padrão.
- O uso extra aparece só no texto (`:156-157`, `:1597-1598`), sem pergunta, sem preço e sem o corte de escopo. A regra
  [[estimar-custo-antes]] pede dizer o custo e "o que dá para cortar".
- A máquina na tomada, sem suspender e com o Windows Update pausado (a D5) está só nos riscos (`:1727`). O PC desligado em 11/11 matou o
  build da 4R (`semana-dupla.md:99`).

**A correção (PROPOSTA):** a mensagem curta sai primeiro, com: o custo e o calendário esperado (2.1); as três alavancas (a parada, o uso
extra com o preço, o corte da 1.1); a Q60, a Q57, a Q58 e a Q61; o pedido da máquina ligada (e o "manter acordado" do app); as janelas da
máquina sozinha (2.4); a porta da CurseForge (2.8). As outras 60 vão na 2ª mensagem, com os padrões.

### 2.14 [média] A régua não se mede "por pacote" com seis juntos

**Onde:** 0.3 (`:109-110`), 4.5 (`:1601-1602`), B0.5 (`:772-773`).

**O problema (FATO):** o `get_usage` tem a resolução de 1 ponto e é da conta inteira (4%, 7%, 11% e 12% nesta noite, com esta frota). O
`custo_da_frente.py` lê uma transcrição por vez. Com seis pacotes, o integrador, o trem, os olhos e a sessão de vídeo gastando juntos, "o
get_usage no começo e no fim de cada pacote" não separa o pacote.

**A correção (PROPOSTA):** um script que soma o M eq de todas as transcrições do projeto (a sessão principal, os subagentes, os workflows
e a sessão de vídeo), pela hora de cada mensagem, em janelas de 3 h ou mais entre dois `get_usage`. Ele dá a régua e o ritmo, e o
calendário se refaz com eles nas primeiras 6 h. O pacote que "gasta sem avançar" aparece no quadro.

### 2.15 [média] O dono julga o terror e os sons só no fim

**Onde:** AA item 4 (`:1476-1478`), Q26 (`:1639`), V6 (`:1088`), S2 (`:1301`), Q43 (`:1666`), E1 item 3 (`:802`), V3 provas (`:968-970`).

**O problema (FATO):** a noite do dono é uma só, na AA (`:1476-1478`). Os sons, "o dono ouve no fim" (`:1088`, `:1301`). A noite medida
não mede a caça (2.3), e os olhos veem uma folha de ~12 quadros de 20 a 30 s de captura (`:802`), que não mostra o tranco nem o pé
escorregando. O que o dono pedir na AA vira mais uma volta, depois de tudo pronto.

**A correção (PROPOSTA):** a noite do dono 1 logo que a V4 e a V5 tiverem a 1ª versão (~22/11), pelo `entregar`, com a lista do que
olhar; o kit de escuta (os WAV e os espectrogramas do eco nos 3 presets, do vento e da voz) enviado ao dono assim que existir, para ele
ouvir quando puder, com o padrão valendo até a resposta.

### 2.16 [média] Os GameTests não entram no build do trem

**Onde:** R-A item 2 (`:747-748`), V0 item 11 (`:859-860`), V4 provas (`:1007-1010`), B0.1 (`:775-779`).

**O problema (FATO):** a R-A cria a execução `gametest` no `mods/dev/build.gradle` (`:747`), onde hoje só há o `client` e o `server`
(`mods/dev/build.gradle:69-77`). O trem roda `gradlew.bat build` (`vaga_de_build.sh:31`), que não roda as execuções do Loom. As provas do
"não morre", da cama, do barco e das fraquezas ficam fora do build verde.

**A correção (PROPOSTA):** o roteiro do maquinista roda o GameTest depois do build, e o relatório do trem dá o resultado (ou o `check` do
dev passa a depender dele); a subida do servidor de teste entra no tempo do trem.

### 2.17 [baixa] A espera longa em passos de 4 min e o relógio de hora em hora no laço principal custam mais que o necessário

**Onde:** 3.0 regra 6 (`:685-688`), B0.5 (`:772-773`), 4.5 (`:1601-1602`).

**O problema (FATO, pela fórmula do projeto):** a releitura custa 0,1 × o contexto por passo, e a regravação, 1,25 × o contexto. Passos de 4
min só compensam em esperas de até ~50 min (12,5 passos). O build do maquinista (65 a 130 min) e as chamadas de noites medidas passam
disso. O `get_usage` de hora em hora acorda o laço principal (contexto de ~300 a ~500 mil): parado há mais de 5 min, cada acordar regrava
o contexto (~0,4 a ~0,6 M eq).

**A correção (PROPOSTA):** as esperas acima de ~50 min vão em segundo plano, com o aviso do fim; o relógio fica com um agente pequeno (ou no
acordar das notificações que já chegam), que escreve no quadro.

### 2.18 [baixa] Detalhes de ferramenta que o plano supõe e que não existem

**Onde:** G0 item 3 (`:1325`), S1 item 1 (`:1258`), L0 provas (`:1124-1126`), 4.3, o disco (`:1570-1571`).

**O problema (FATO):**
- O `rodada_em.sh:21` não passa argumentos ao Gradle: as chaves `-Pdevilsden.render` e `-Pdevilsden.som` da R-A não chegam ao `runClient`
  da rodada.
- O passo `mundo` cria o mundo com o baú bônus desligado (`ExecutorRoteiro.java:205`): a prova da L0 "um mundo novo com o baú bônus
  marcado" não roda.
- O disco tem 38 GB livres, e o `run` de hoje tem 6,15 GB (seção 1); o "teto por frente" do plano não tem número.

**A correção (PROPOSTA):** a B0 dá ao `rodada_em.sh` os argumentos do Gradle; a L0 prova o baú bônus por JUnit ou GameTest sobre o JSON
(ou a E1 dá a opção ao `mundo`); o quadro mostra o disco livre, nenhuma rodada nova começa abaixo de ~15 GB, cada pacote fica em ~2 GB, e
os quadros PNG da captura saem depois que o ffmpeg os junta.

### 2.19 [baixa] Contratos e arquivos sem dono na 4.1

**Onde:** 4.1 (`:1491-1529`), R-A (`:738-739`), V5 contratos (`:1049-1050`), P0 item 2 (`:1428`).

**O problema (FATO):**
- O `Medo` tem dois escritores e um canal sem dono: a R-A diz que "o cliente da criatura escreve" (`:738-739`); a V5 manda "o pacote do
  servidor ao cliente" (`:1049-1050`); a S2 lê.
- A P0 muda o `mod_version` (`mods/gradle.properties:19`, hoje 0.1.0), arquivo de todos os mods que não está em família nenhuma.
- O `mods/dev/build.gradle` e o `mods/settings.gradle` são "só a R-A", mas a E1 (o ambiente do WAV), a P0 (o projeto do jar único) e o
  GameTest pedem mudanças depois dela.

**A correção (PROPOSTA):** a R-A2 fixa o contrato do `Medo` (quem escreve, de que lado, por qual canal e em que mod mora o receptor); o
`gradle.properties`, o `settings.gradle` e o `dev/build.gradle` depois da R-A passam pelo integrador, um commit por vez; a 4.1 ganha as
linhas.

---

## 3. O custo refeito (PROPOSTA sobre os FATOS da seção 1)

| o item | o plano | esta crítica |
|---|---|---|
| a cota até 26/11, 17:00 | ~189 pontos (11% às 20:50) | ~185 (12% às 21:44, os críticos ainda rodando), menos a sessão de vídeo |
| a régua (M eq por ponto) | de 5 a 8,3; "o 8,3 é a única do Ultra" | as janelas do Ultra discordam: ≥ 8,3 na frota de leitura, ~4,3 a ~6 na frente de código (a 4D): planejar com 5,5 a 6,5 |
| a AA | 55 / 80 M eq | ~110 a 130 / ~160 (2.10) |
| o total, no meio | ~1.580 M eq | ~1.630 a ~1.660 (com a AA), antes da economia |
| os pontos, no meio | ~240 | ~250 a ~300 |
| o que falta depois das duas cotas | ~50 (o caso b) | ~65 a ~115; a ponta de cima passa da cota de 26/11 |
| a pista pesada | ~35 a 45 h | ~55 a 70 h (2.6) |
| a economia possível | — | os pedidos enxutos (~13 a ~40 pontos, 2.5); o corte da 1.1 (a G2, os planos extras da V2, as partes 2: ~15 a ~25); 4 pacotes no começo (menos trabalho do integrador) |

O que a conta diz: sem mudar o jeito, a Alpha passa das duas cotas no caso esperado. Com os pedidos enxutos e o corte da 1.1, o núcleo
fica perto dos ~185 pontos; a régua medida nas primeiras 6 h decide se cabe.

## 4. O calendário (PROPOSTA)

| quando | o plano, no caso esperado (b) | com as correções |
|---|---|---|
| 19/11, ~22:30 | a R-A (~1 h) e o B0; 6 pacotes; a mensagem única | a R-A1 (~1 h) e a mensagem curta; 4 pacotes (V0, V1 no lab, L0, E1); a R-A2 por um agente limpo |
| 20/11 | a V0 no 1º trem; V4, V5 e V6; L1 e L2; G0, S1 e G1 com o sim; a P0 | o trem expresso da V0; V4, V5 e V6; a P0 abre o projeto de mod; a G0 e a S2 com a Q60 e o `medir_fps`; a E1 com o que falta (2.3, 2.11) |
| 20/11, tarde, a 21/11 | o 1º 100% | o 1º 100% de dia, pela régua medida |
| 21 e 22/11 | V1 → V2 e V3; a 2ª cota acaba entre 21 e 23/11 | V1 e V4 no main pelo expresso; V2 ‖ V3; a calibração, uma noite por roteiro; a noite do dono 1; a reserva guardada |
| 23 a 25/11 | parado | a AA e a P1 sobre o corte da 1.1, se a reserva segurar; a fila de máquina nos vãos |
| 26/11, 17:00 | a renovação; a AA e a P1 | as folhas da 1.2 (ou da 1.1, se o dono quiser tudo junto) |
| 27 a 29/11 | o conteúdo fecha | — |
| depois | as duas filas de moderação | as mesmas, com o projeto de mod aberto desde 20 ou 21/11 |

## 5. O que fica como está

- As famílias quase separadas por pedido; a medida da onda 4 dá 98% dos arquivos com uma frente só (`semana-dupla.md:129-131`).
- O tronco e as folhas, os ganchos da reserva como encaixe e o "nenhum corte calado" com a parte 2 declarada.
- O GameTest para o que só o servidor diz e o JUnit das 1.000 noites do diretor; o mundo novo de nome único para a foto de mudança.
- O `--offline` e os downloads uma vez, com o sim do dono; o envio só com o sim dele, na hora.
- A P0 com o projeto de mod, o Fabric API 8784061, o tipo Release e a página em inglês primeiro.
- As perguntas com o padrão; as tabelas da trava de coerência e das divergências.

## 6. As fontes

- **O pedido e o plano:** `docs/design/03-alpha-jogavel.md` e `docs/design/estudos/alpha-jogavel/plano-rascunho.md`, inteiros.
- **Os relatórios:** `levantamento-processo.md` (inteiro); `pesquisa-pacote.md` (§4, §5, §7, §8); `levantamento-cliente-e-pacote.md`
  (§7, §8); o tamanho dos 12 (o `wc -c`).
- **A fábrica:** `docs/design/estudos/rota-nova/semana-dupla.md:42-401`.
- **A memória** (`C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`):
  `MEMORY.md`, `estimar-custo-antes`, `vaga-um-build-por-vez`, `semana-dupla-19-a-26-11`, `pedido-alpha-jogavel`, `cota-semanal-ate-75`,
  `duas-instancias-do-minecraft`, `plano-max-5x`, `curseforge-modpack`, `frente-4d-feita`, `autoauditoria-final-feita`.
- **O código:** `Roteiro.java:36-51`; `ExecutorRoteiro.java:196-215`; `mods/dev/build.gradle` (inteiro); `mods/gradle.properties`;
  `mods/settings.gradle`; `BlocosDaDecoracao.java:25-84`; `GuardadoBlockEntity.java` (as linhas citadas); o `maxHeapSize` dos
  `build.gradle`; os pontos de entrada do `fabric.mod.json` do dev.
- **Fora do repositório:** `vaga_de_build.sh`, `rodada_em.sh` e `custo_da_frente.py` em `C:\Users\pedro\.devilsden-build\integrador\`; a
  pasta `vagas\`; a lista do cofre `C:\Users\pedro\Obsidian\DevilsDen\`.
- **O jogo:** `python lab/fonte_mc.py --busca fabric-gametest`.
- **As medidas de 19/11/2026, ~21:44:** o `get_usage`; o `date`; o `tasklist` do `java.exe` e do `blender.exe`; o `df`; o tamanho das
  pastas de `C:\Users\pedro\.devilsden-build\` e da cópia do código; o `ffmpeg -list_devices` e o `ffmpeg -devices`; o `git log`, o
  `git status` e o `git diff --stat`.
- **O que não foi feito:** nada compilou; o jogo não abriu; o WAV do OpenAL não foi testado; a web não foi aberta (os prazos da moderação
  vêm da `pesquisa-pacote.md`); os outros nove relatórios não foram lidos inteiros (o foco é o processo); nenhum arquivo mudou além
  deste; a pasta `_Produtor de Conteúdo LinkedIn/` não foi lida.

Vizinhos: [[plano-rascunho]] · [[levantamento-processo]] · [[../../03-alpha-jogavel]] · [[../rota-nova/semana-dupla]]
