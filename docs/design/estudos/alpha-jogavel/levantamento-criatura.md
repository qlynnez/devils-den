# A criatura do vírus noturno: a ficha para o jogo (o levantamento do Trailer 3)

atualizado: 19/11/2026
cobre: a criatura que a sessão de vídeo fez para o Trailer 3 (`lab/video/criatura.py`) lida, medida e traduzida para uma entidade do Minecraft 1.20.1: o visual aprovado em números, o esqueleto, as poses e as ações, a variação que já existe, os sons do ElevenLabs do zip e 27 eixos propostos para "nunca a mesma criatura duas vezes"

> Relatório da frota de planejamento (só leitura) da Alpha jogável, o pedido 1 de `docs/design/03-alpha-jogavel.md`.
> **FATO** = lido, medido ou citado (caminho:linha ou URL). **PROPOSTA** = ideia do agente, a decidir. Nada aqui muda a lore.

## 0. Em uma tela

- **A criatura existe, pronta como cinema.** `lab/video/criatura.py` (1.130 linhas, commit 055d894a) monta no Blender 5.2 um corpo de
  **149 blocos pretos sobre 50 ossos**, com **3 formas** (A, B, C), **6 ações** do corpo e uma **mão à parte** (7 dedos, 42 ossos, 113
  blocos). Feita em 22 e 23/10/2026 (os lotes 2a e 2b); o corpo aparece em 9 dos 36 planos do Trailer 3 e a mão em 2 (o vídeo final é
  de 29/10/2026).
- **Ela já nasceu na escala do jogador e em caixas**: o pixel é o do modelo do jogador (0,9375/16 m) e os ossos têm nome. Passar para
  o modelo do jogo é **trocar os eixos**, não remodelar. O que **não** passa direto: o IK (o jogo não tem), as chaves de forma (o jogo
  não tem), a pele úmida (sem shader não há brilho) e **o tamanho rastejando, 1,97 x 2,55 m, maior que uma porta de 1 bloco**.
- **Medido em 19/11/2026** (o Blender em memória, nada salvo): de pé **2,16 a 2,24 m**; rastejando **1,21 a 1,31 m** de altura, com a
  cabeça a 0,64 m do chão; o bote avança **3,05 m em 0,96 s** e sobe até 2,42 m; sair da terra leva **2,46 s**.
- **O dono** aprovou o roteiro com a criatura em 22/10/2026 **sem escolher entre blocos e orgânico** ("vale a proposta... que ele vê na
  produção") e, em 19/11/2026, **adotou-a para o jogo** ("a gente criou uma criatura com a pele meio escura ali"). Não achei nos docs uma
  frase dele sobre o visual depois de pronto, nem sobre o som ("medido, não ouvido").
- **Os sons**: o zip tem **16 MP3 (5,04 MB)**: 13 efeitos do ElevenLabs gerados pelo dono em 22/10/2026, das 20:14 às 20:17 (4 da
  criatura de 4,03 s, 1 grito, 1 golpe em aço, 2 de móveis, 1 porta, 4 de respiração), 2 gerações da voz do narrador e a música
  "Bonesaw" (de terceiros: nunca no jogo). Para o jogo: **OGG mono** (só o mono é posicional), cortados; e **a licença do plano gratuito
  do ElevenLabs** (sem uso comercial, com crédito) é pergunta ao dono.
- **A variação de hoje é pouca e fixa** (3 formas, o 6º braço, o braço que cresce, a semente fixa 23 dos caroços). **PROPOSTA**: 27
  eixos (12 com efeito forte na silhueta, no movimento ou no som), um genoma de 64 bits por criatura e uma memória anti-repetição por
  jogador: ~10^5 silhuetas distintas.

## 1. As fontes e as medidas desta ficha

| fonte | o que deu |
|---|---|
| `docs/design/03-alpha-jogavel.md` | o pedido do dono (19/11/2026), lido inteiro |
| `lab/video/criatura.py` | o modelo, o esqueleto, as poses, as ações, o material, a mão |
| `docs/video/trailer-03-fora-das-cidades.md` | a proposta da criatura (§4), os relances (§5), os sons (§7), as respostas do dono (§10), a produção (§11) |
| `docs/lore/02-o-virus-noturno.md` (somente leitura) | o aspecto, o som, a luz e o calor, nas palavras do dono |
| a memória: virus-noturno-e-dia-z, roteiros-dos-trailers, pedido-alpha-jogavel, sem-mobs-comuns, narracao-pelo-elevenlabs, nada-com-cara-de-padrao, decoracao-aprovada-replicar, arte-texturas-e-modelos, lancamentos-e-trailers | as decisões e o porquê |
| `C:\Users\pedro\.devilsden-build-video\video\trailer-03\producao.md` (fora do repositório) | o diário dos lotes 2a e 2b, o custo, os níveis do som |
| `lab/video/trailer03_*.py`, `lab/video/pos_t3.py` | como cada plano usou a criatura e os sons |
| `...\trailer-03\conferencia\criatura_folha.png` | a folha de 32 quadros do acerto de 23/10/2026 (vista para esta ficha) |
| `python lab/fonte_mc.py` (o código do 1.20.1, Mojmap) | a API do modelo, da animação, do renderer e do Warden |
| minecraft.wiki e elevenlabs.io | o som mono, a corrida do jogador, a licença |

**As medidas novas (19/11/2026), sem gravar nada no projeto:**
- as listas do `criatura.py` lidas em Python (`python -B`, sem bytecode): ossos, blocos por forma, caixas, volumes, a rede de UV;
- o Blender 5.2 em segundo plano com um script do rascunho que monta a criatura **em memória** (`criar` + `acoes`, sem salvar) e mede a
  caixa da malha avaliada em cada forma, pose e quadro das ações (o `__pycache__` do `lab/video` continua de 23/10/2026);
- o zip lido com o `zipfile` sem extrair: nomes, tamanhos, datas internas, a duração contada quadro a quadro nos cabeçalhos MPEG e
  conferida no cabeçalho Info (Xing), e as etiquetas ID3.

## 2. O que o dono pediu e o que ele aprovou

### 2.1 As palavras dele

- **22/10/2026, a lore** (intocável): "puramente obscuro: uma figura toda preta, mas ela não tem uma forma humanoide necessariamente.
  É todo horrendo: o tronco quebrado, a cabeça girada, vários braços, várias formas que são irreconhecíveis" (`docs/lore/02-o-virus-noturno.md:38-39`).
  O som: "um som bizarro, um som de uma criatura mesmo de filme de terror" (`:40`). A luz: "muito sensível a calor e à luz: à
  exposição solar, à de lanternas e a qualquer fonte de luz" (`:30`). "Elas se enterram, ficam escondidas em estruturas e só saem de
  noite" (`:31`). Sem consciência nem memória (`:35`). A origem: o vírus que, numa pilha de corpos, "gera mais material biológico" (`:18-22`).
- **19/11/2026, o pedido da Alpha**: "a gente criou uma criatura com a pele meio escura ali. É basicamente um ser que é um inimigo"
  (`03-alpha-jogavel.md:30-32`); "as formas mais bizarras, mais grotescas, e que não exista um padrão na modelagem 3D [...] um padrão
  tão vasto que o jogador nunca vai conseguir ver a mesma criatura duas vezes, e se ver vai ser um evento extremamente raro" (`:52-55`);
  "Não tem um jeito definitivo de matá-la [...] atordoada [...] volta a te perseguir. A fraqueza dela vai ser o fogo, calor e a luz do
  sol" (`:39-42`).

### 2.2 A linha do tempo (FATO)

| data | o que aconteceu | onde está |
|---|---|---|
| 22/10/2026 | a lore ditada (o aspecto, o som, a luz, o Dia Z) | `lore/02:15-41` |
| 22/10/2026 | o roteiro do Trailer 3 **aprovado**. Sobre a criatura: "o dono não escolheu entre os blocos e o orgânico; vale a proposta (em blocos deformados, a seção 4), que ele vê na produção" | `trailer-03-fora-das-cidades.md:356-366` (o item 7) |
| 22/10/2026 | a proposta que valeu por esse caminho (§4): blocos pretos, foscos e úmidos; "mais braços do que devia (4 a 6, compridos, com articulações demais)"; "o tronco fica dobrado num ângulo errado e a cabeça, virada de lado ou de cabeça para baixo"; **"o volume muda entre uma aparição e outra (o vírus gera material)"**; sem olhos ("seriam clichê"); na visão noturna, um vazio; "a luz a fere: [...] ela recua e se encolhe" | `trailer-03:139-157` |
| 22/10/2026 | os "sons únicos" e a estrutura aprovados (itens 4 e 5) | `trailer-03:362-363` |
| 22/10/2026 | os efeitos gerados **pelo dono** no ElevenLabs com os prompts do agente; ele escolheu as tomadas e mandou mais de uma de alguns "para variar quando o som se repete" | `trailer-03:271-289` |
| 22/10 21:16 a 23/10 01:24 | a criatura feita (lote 2a, 48 ossos e 94 blocos) e acertada (lote 2b, 50 ossos e 149 blocos) por agentes da sessão de vídeo. Os acertos vieram do agente principal: o corpo "magro e limpo demais para um vírus que gera material biológico", o bote "simétrico demais, parece uma mesa", a mão que lia "como uma escada de barras" | `criatura.py:157-159`, `:578`, `:650`; `producao.md:416-469` |
| 24/10/2026 | "Para o dono decidir": a criatura pequena do plano 15 (~60 px) e a cabeça do 25 ("uma massa de blocos cor de brasa") | `trailer-03:407-410`; **sem resposta registrada** |
| 28 e 29/10/2026 | o render em blocos e a pós, a pedido do dono; os mp4; a legenda pedida por ele (a criatura tratada como cinema) | `trailer-03:420-508` |
| 19/11/2026 | **a criatura adotada para o jogo** | `03-alpha-jogavel.md:30-32` |

**O que não achei:** uma frase do dono sobre o visual da criatura depois de pronta, e sobre o som (o som foi "medido, não ouvido",
`trailer-03:457` e `producao.md:120`). A docstring chama o desenho de "A PROPOSTA APROVADA" (`criatura.py:6`), no sentido do item 7.
Nos 9 planos do trailer o público viu a **forma B** (6 planos: 15, 17, 25, 33, 35, 36) e a **C** (3 planos: 10, 13, 29); a **A** só
aparece na folha de conferência.

## 3. O visual aprovado em números (FATO)

### 3.1 A escala e o tamanho

| medida | valor | fonte |
|---|---|---|
| o pixel do corpo | **0,9375/16 m = 5,86 cm**, o pixel do modelo do jogador (o jogo desenha o jogador em 0,9375) | `criatura.py:41`; `soldado.py:48`; `PlayerRenderer.java:153-155` |
| o pixel da mão do close | 1/4 do pixel do corpo = **1,46 cm** | `criatura.py:42` |
| o soldado do trailer (o jogador) | 1,875 m (32 px) | `soldado.py:21` |
| o esqueleto reto (descanso) | a cabeça termina em 43 px; com as massas, o alto em 43,6 px (A, **2,55 m**), 44,4 (B, **2,60 m**), 43,2 (C, **2,53 m**) | `criatura.py:53`; medido |
| **de pé** (a pose `de_pe`) | **2,18 m (A), 2,16 (B), 2,24 (C)** de altura; 2,05 m de largura; 1,08 a 1,20 m de fundo; ~1,16 a 1,2 vezes a altura do jogador; "ela passa da cabeça dele" | medido; `producao.md:421` |
| **rastejando** (a pose `rastejar`) | **1,21 m (A), 1,31 (B), 1,27 (C)** de altura; **1,97 m** de largura; **2,55 m** de comprimento; a cabeça de 0,64 a 0,88 m do chão e 1,04 m à frente da raiz; ~0,65 a 0,7 vezes a altura do jogador | medido |
| no teto (a pose sem o giro da cena) | 1,35 a 1,44 m de "altura" (o quanto ela pende), 1,93 x 2,45 m | medido |
| a malha | 894 faces, 3.576 vértices (a forma base), **149 blocos** | medido |
| o volume (a soma das caixas) | **A 728 L, B 891 L, C 804 L** | medido |

### 3.2 Os blocos e as formas

| | A | B | C |
|---|---|---|---|
| blocos que existem | 129 | 146 | 147 |
| braços | 5 | 6 (o `c_e` aparece) | 6 |
| o que muda | a base | a massa na esquerda, os caroços 1,35 vezes maiores, o 3º broto de dedo | a corcova troca de lado, a massa na direita, os caroços 1,2 ou 1,45 vezes |
| a caixa no descanso (px) | 22,3 x 11,0 x 50,3 | 23,6 x 12,6 x 51,1 | 22,9 x 11,6 x 49,9 |

- Dos 149 blocos, **93 são iguais nas 3 formas**, **32 mudam de tamanho ou de lugar** e **24 somem em alguma forma** (no Blender, o
  bloco que "não existe" numa forma encolhe até o meio da caixa de outra: `criatura.py:93`, `:246-286`). Medido.
- **Todos os 149 blocos têm medidas fracionárias** (do menor, 0,44 x 0,44 x 1,7 px, um dedo do braço da barriga, ao maior, 14 x 7,6 x
  8,4 px, o peito). Medido.
- Por osso: o peito (`tronco_b`) 21 blocos, a barriga (`tronco_a`) 17, a bacia 9, a cabeça 8, a mandíbula 1, o pescoço 3, as pernas 9,
  os braços 43 (segmentos e nós), as mãos e os dedos 32, o broto 6. Medido.

### 3.3 Os braços, as mãos e as pernas

| braço | sai de | segmentos | comprimento até o punho | grossura | dedos (comprimento) | quando |
|---|---|---|---|---|---|---|
| `a_e` (ombro esquerdo) | `tronco_b`, (6, 0, 30) | 4 | 21,7 px (1,27 m) | 2,4 px (14 cm) | 5 (4,5 px) | A, B, C |
| `a_d` (ombro direito) | `tronco_b`, (-6, 0, 30) | 4 | 20,6 px (1,21 m) | 2,1 px | 6 (4,0 px) | A, B, C |
| `b_e` (costas, esquerda) | `tronco_a`, (4, 3, 22) | 4 | 21,3 px (1,25 m) | 1,7 px | 4 (5,0 px) | A, B, C |
| `b_d` (costas, direita) | `tronco_a`, (-4, 3, 21) | 4 | 19,8 px (1,16 m) | 1,6 px | 5 (4,5 px) | A, B, C |
| `c_d` (barriga) | `tronco_a`, (-2,5, -2,5, 19) | 3 | 7,7 px (0,45 m) | 1,1 px | 3 (2,0 px) | A, B, C |
| `c_e` (barriga, o 6º) | `tronco_a`, (2,5, -2,5, 20) | 3 | 6,7 px (0,39 m) | 0,9 px | 3 (1,6 px) | só B e C |
| o broto (o braço a meio crescer) | `tronco_b`, lado direito do peito, (-6,6, 0,6, 27,6) | 2 (`broto_1`, `broto_2`) | 6,4 px | toco grosso | 2 brotos de dedo (o 3º só na B e C) | A, B, C |

- As juntas dos braços grandes vêm em **zigue-zague** no descanso (o y alterna ±0,8 a 0,9 px) para o IK dobrar sempre para o mesmo lado;
  cada segmento afina 8 % e cada junta tem **um nó mais grosso** (`criatura.py:61-69`, `:123-136`). A mão: a palma de 2,2 px e os dedos
  finos em leque, cada um com o comprimento sorteado entre 0,8 e 1,2 vezes (`:137-146`). Somados, **23 dedos na A e 26 na B e na C**.
- O braço grande inteiro (até a ponta do dedo) mede de **1,5 a 1,7 m**, quase o dobro da perna (a bacia está a 15 px, 0,88 m).
- **As pernas**: a esquerda grossa, com um caroço e o **joelho do avesso** (dobra para trás); a direita fina, o joelho para a frente
  (`criatura.py:55-57`, `:100-103`).

### 3.4 O tronco quebrado e a cabeça girada

| | o tronco (frente, lado, torção, em graus) | a cabeça (o giro) | a boca |
|---|---|---|---|
| a regra da pose | `tronco_a` e `tronco_b`, 8 px cada (15 a 23 e 23 a 31 px) | a cabeça de 6,1 x 6 x 6,8 px (0,36 x 0,35 x 0,40 m), **sem olhos**, caroços dos dois lados | a mandíbula pendurada |
| rastejando | `tronco_a` 72 (deitado); `tronco_b` **38, 28, 24** | **100** (deitada de lado) | 22 ± 6 |
| de pé | `tronco_a` 12, -10; `tronco_b` **30, 38, 30** ("dobrado de lado") | **150** (de cabeça para baixo) | 35 |
| no teto | `tronco_a` 68 | **160** (para quem está embaixo) | 35 |
| na espreita (o plano 25) | `tronco_b` 22, 26, 18 | **125** | 32 |

Fontes: `criatura.py:48-54`, `:116-121`, `:501-535`; `trailer03_fogueira.py:914-917`. A **espinha quebrada** salta das costas na junta
dos dois troncos (as vértebras desalinhadas e 6 espinhos tortos), com o tumor do ombro esquerdo (o maior), a massa do flanco direito, a
barriga estufada, o caroço do quadril, os caroços dos braços, das pernas, do pescoço e da cabeça e **26 caroços pequenos sorteados com
a semente fixa 23** (7 deles não existem na A) (`criatura.py:156-204`).

### 3.5 A pele

| | valor | fonte |
|---|---|---|
| a cor | o albedo linear de **0,007 a 0,020**: em sRGB de 8 bits, de **(20, 19, 18)** no molhado a **(39, 36, 35)** no fosco (a conversão medida) | `criatura.py:340-342` |
| a mancha úmida | um mapa de **32 x 32 por código** (a semente 7, 26 manchas, `Closest`), 1 texel por pixel do modelo, repetido pela posição (UV = posição/32) | `:289-301`, `:213-237` |
| a aspereza, o especular, o verniz | 0,66 (fosco) a 0,44 (molhado); 0,22; 0,12 com aspereza 0,2; relevo 0,25. ⛑ com o especular 0,5 e o verniz 0,3 ela saía cinza no estúdio | `:343-357` |
| a pele molhada da mão | aspereza 0,34 a 0,2, especular 0,5, verniz 0,7 liso, relevo 0,4 | `:756-775` |
| a visão noturna | `dd_vn = 1`: preto absoluto, sem reflexo nenhum ("o infravermelho não volta") | `:428-434` |

**No jogo (FATO):** o modelo de entidade só tem a cor da textura (sem especular nem verniz); o desenho padrão do `HierarchicalModel` é
`entityCutoutNoCull` (`HierarchicalModel.java:22-24`). A rede de UV da criatura inteira soma **6.771 texels na A, 8.150 na B e 7.606 na
C** (um quadrado de ~82 a ~90 texels: cabe numa textura de 128 x 128). Medido.

### 3.6 A mão do close (a peça à parte)

7 dedos em **leque** (de -14 a +22 graus), de tamanhos e grossuras diferentes, com 5 a 6 falanges, os nós saltados e a unha cravando na
madeira; 42 ossos, 113 blocos no pixel de 1,46 cm; a ação `criatura_agarrar_porta` de **64 quadros** (2,63 s): a mão avança do escuro,
os dedos chegam fora de ordem, apertam, tremem, e o dedo pequeno solta e volta (`criatura.py:649-879`). É uma peça de cinema, quatro
vezes mais fina que o corpo.

## 4. O esqueleto (FATO, com o pivô no jogo como PROPOSTA de conversão)

Os eixos do `criatura.py`: x para a **esquerda** da criatura, y para **trás**, z para **cima**; os pés na origem, olhando para -Y
(`criatura.py:13`, `:24-28`). No modelo do jogo: **+X = a esquerda, -Y = cima, -Z = a frente, o chão em Y = 24** (FATO:
`LivingEntityRenderer.java:98-100` faz `scale(-1, -1, 1)` e `translate(0, -1.501, 0)`; o `HumanoidModel` põe o braço esquerdo em X = +5,
`HumanoidModel.java:78-82`).
A troca é **X = x, Y = 24 - z, Z = y**, uma rotação própria (determinante +1, sem espelho).

| osso | pai | cabeça no Blender (px) | pivô no jogo (X, Y, Z) | tipo |
|---|---|---|---|---|
| `raiz` | — | (0, 0, 0) | (0, 24, 0) | não deforma; leva os alvos |
| `quadril` | raiz | (0, 0, 15) | (0, 9, 0) | FK (com a posição) |
| `tronco_a` | quadril | (0, 0, 15) | (0, 9, 0) | FK |
| `tronco_b` | tronco_a | (0, 0, 23) | (0, 1, 0) | FK (a quebra) |
| `pescoco_a`, `pescoco_b` | tronco_b, pescoco_a | (0, 0, 31), (0, 0, 34) | (0, -7, 0), (0, -10, 0) | FK |
| `cabeca` | pescoco_b | (0, 0, 36) | (0, -12, 0) | FK (o giro) |
| `mandibula` | cabeca | (0, 1, 37) | (0, -13, 1) | FK |
| `coxa_e`, `canela_e`, `pe_e` | quadril... | (3, 0, 15), (3, 0,9, 8), (3, 0, 1,2) | (3, 9, 0), (3, 16, 0,9), (3, 22,8, 0) | **IK de 2 ossos**; o pé copia o alvo |
| `coxa_d`, `canela_d`, `pe_d` | quadril... | (-3, 0, 15), (-3, -0,9, 8), (-3, 0, 1,2) | (-3, 9, 0), (-3, 16, -0,9), (-3, 22,8, 0) | IK de 2 ossos |
| `braco_a_e_1..4`, `mao_a_e` | tronco_b | o ombro (6, 0, 30) | (6, -6, 0) | **IK de 4 ossos**; a mão copia o alvo |
| `braco_a_d_1..4`, `mao_a_d` | tronco_b | (-6, 0, 30) | (-6, -6, 0) | IK de 4 ossos |
| `braco_b_e_1..4`, `mao_b_e` | tronco_a | (4, 3, 22) | (4, 2, 3) | IK de 4 ossos |
| `braco_b_d_1..4`, `mao_b_d` | tronco_a | (-4, 3, 21) | (-4, 3, 3) | IK de 4 ossos |
| `braco_c_d_1..3`, `mao_c_d` | tronco_a | (-2,5, -2,5, 19) | (-2,5, 5, -2,5) | FK (se debate) |
| `braco_c_e_1..3`, `mao_c_e` | tronco_a | (2,5, -2,5, 20) | (2,5, 4, -2,5) | FK, só B e C |
| `broto_1`, `broto_2` | tronco_b, broto_1 | (-6,6, 0,6, 27,6), (-10,6, 0,6, 27,6) | (-6,6, -3,6, 0,6), (-10,6, -3,6, 0,6) | FK |
| `alvo_a_e`, `alvo_a_d`, `alvo_b_e`, `alvo_b_d`, `alvo_pe_e`, `alvo_pe_d` | raiz | nas mãos e nos pés | — | **só no Blender** (não deformam) |

Total medido: **50 ossos** (43 deformam, a raiz e 6 alvos). No jogo o pivô de uma parte é relativo ao pai: o conversor subtrai o pivô do
pai. As poses do `criatura.py` dizem os ângulos nos **eixos do corpo, na ordem Y, X, Z** (`criatura.py:24-26`, `:438-443`).

## 5. As poses e as ações (FATO; as medidas na forma A, 19/11/2026)

### 5.1 O rastejar em seis apoios

- **A ordem dos apoios** (a fase na volta, "a ordem errada, sem simetria"): `a_e` 0,00; `b_d` 0,17; `pe_d` 0,34; `a_d` 0,50; `b_e`
  0,67; `pe_e` 0,84 (`criatura.py:478-479`).
- **Onde cada apoio pisa** (px; -y é a frente): `a_e` (10, -24), `a_d` (-10, -23), `b_e` (15, -9), `b_d` (-15, -10), `pe_e` (6, 6),
  `pe_d` (-6, 5): as mãos da frente a ~1,4 m da raiz, as das costas abertas a ~0,9 m de cada lado, os pés atrás (`:480`).
- **O passo**: meio passo S = 4 px; o passo inteiro **8 px = 0,47 m por volta**; **20 quadros por volta** (0,83 s a 24 qps), **0,56 m/s**;
  cada apoio fica 65 % da volta no chão e 35 % no ar, num arco de 3,5 px (20 cm); a mão gira -85 graus no chão e -40 no alto do arco, o pé
  +25 (`:481-498`). A cena move a raiz 8 px por volta para o apoio não escorregar (`:481`).
- **O corpo no passo**: a bacia 6 px abaixo e balançando ±0,6 px; o tronco deitado 72 graus; a quebra do `tronco_b`; o pescoço erguido
  (-55); a cabeça deitada a 100 graus com um balanço de ±4; os braços da barriga se debatendo a 2 a 4 vezes a frequência (`:501-515`).
- **No trailer o passo variou**: o plano 15 rodou **5 vezes mais rápido** (uma volta a cada 4 quadros, `trailer03_aeroporto.py:176`) e
  o 35 usou **o passo de 10 px** (1,17 m por volta, `trailer03_fuga.py:1282`).
- **A conferência do movimento** (o `checar_movimento`, `criatura.py:903-938`): **nenhuma virada** de junta nas 6 ações; o maior passo de
  uma junta por quadro: 18,8 cm no rastejar, 19,5 no teto, 22,9 ao sair da terra, 68,4 no bote (o salto, de propósito), 39,3 no recuo
  (o cabeçalho da `criatura_folha.png`).

### 5.2 A tabela das ações e das poses

| ação ou pose | quadros (24 qps) | duração | o que faz (o código) | medido | no trailer |
|---|---|---|---|---|---|
| `criatura_rastejar` | 1 a 21, laço | 0,83 s por volta | o passo de 5.1 | 1,94 a 2,01 x 2,41 a 2,55 x **1,10 a 1,28 m**; ⚠ os dedos descem até **15 cm abaixo do chão** (z mínimo de -0,08 a -0,16 m) | 15 (B), 35 (B) |
| `criatura_andar_no_teto` | 1 a 21, laço | 0,83 s | o mesmo passo, o corpo pendurado (bacia -3 px), o pescoço caído (-85), a cabeça a 160 para quem está embaixo, a boca a 35; **a cena gira o objeto 180 graus em Y** e encosta a raiz no teto | pende 1,33 a 1,51 m | 33 (B) |
| `criatura_girar_cabeca` | 1 a 32 | 1,29 s | parada no rastejar; **dois trancos**: do q8 ao q11 a cabeça gira de 27 a 118 graus, passa do ponto e volta a 105 no q13; do q19 ao q22 vai de 107 a 170 e vira também no outro eixo (de 101 a 172); a boca abre a 40 em cada tranco | a caixa não muda | 13 (C, com um "Damped Track" que vira a cabeça para o soldado, `trailer03_ferrovia.py:189-220`) |
| `criatura_sair_da_terra` | 1 a 60 | 2,46 s | começa enterrada (a bacia **28 px = 1,64 m** abaixo); as mãos rompem uma de cada vez (`a_e` no q10, `a_d` no q16, as de trás no q22); o corpo se puxa (bacia -16 no q30, -9 no q42) até o rastejar no q60 | q1: tudo abaixo do chão (o alto em -0,23 m); q10: as mãos a 0,30 m; q37: o alto a 0,76 m | 17 (B; os quadros 1 a 42 comprimidos em 16) |
| `criatura_bote` | 1 a 24 | 0,96 s | junta (q7), salta com a cabeça endireitada para a frente e a boca a 62 graus (q12), voa (q16) e pousa (q24); cada braço num ângulo e numa altura | a bacia avança **52 px (3,05 m)**; no ar do q12 ao q19 (a parte mais baixa a 0,09 a 0,22 m); o alto chega a **2,42 m** | 36 (B, o único quadro de frente) |
| `criatura_recuar_da_luz` | 1 a 36 | 1,46 s | encolhe até o q6 (a bacia 8 px para trás, o tronco a 85, a cabeça torcida para longe, os braços grandes cobrindo a cabeça) e **treme a cada 2 quadros** (±3 a 6 graus) recuando mais 6 px | recua 0,65 a 0,82 m; a altura sobe a 1,42 m; a largura cai a ~1,7 m | ⚠ **nenhum plano** (grep nos `trailer03_*.py`) |
| pose `de_pe` | — | — | erguida: o tronco dobrado de lado, a cabeça de cabeça para baixo, os braços compridos pendurados | 2,05 x 1,08 x 2,18 m | 10 (C, no telhado, com trancos da cabeça: `trailer03_posto.py:226-235`) |
| pose `ESPREITA` | — | — | de pé atrás da porta, a cabeça a 125 graus | — | 25 (B; `trailer03_fogueira.py:914-946`) |
| `criatura_agarrar_porta` (a mão) | 1 a 64 | 2,63 s | 3.6 | — | 24 e 25 |

Fontes: `criatura.py:501-621`; as medidas, o Blender em memória. As ações estão no `.blend` com usuário falso (`criatura.py:635-646`).

## 6. Do Blender para a entidade do Minecraft 1.20.1

### 6.1 O que o jogo tem (FATO, `python lab/fonte_mc.py`)

| fato | onde |
|---|---|
| **Nenhuma entidade viva existe no projeto hoje**: os mods só têm `BlockEntityType` (o carro, o guardado, os fios, a cancela) | grep em `mods/*/src` |
| o modelo é em caixas de 1/16 de bloco; a parte gira com `Quaternionf.rotationZYX(zRot, yRot, xRot)` (a ordem **Z, Y, X**) e escala por parte (`xScale`, `yScale`, `zScale`) | `ModelPart.java:23-31`, `:150-159` |
| a caixa aceita **medidas fracionárias** (`addBox(float x, y, z, float w, h, d)`); a UV usa as mesmas medidas em float | `CubeListBuilder.java:47`; `ModelPart.java:207-245` |
| os construtores de `ModelPart` e de `ModelPart.Cube` são **públicos**: dá para montar um modelo em tempo de jogo | `ModelPart.java:38`, `:207` |
| as partes têm `visible`, `skipDraw` e `resetPose()` | `ModelPart.java:32-33`, `:55` |
| **um modelo por renderer**, posto em pose a cada entidade e quadro (`setupAnim`) | `LivingEntityRenderer.java:35`, `:115-116` |
| a animação por quadros-chave: `AnimationDefinition` (segundos, laço ou não), `AnimationChannel` (POSITION, ROTATION, SCALE; LINEAR ou CATMULLROM); os valores são **somados** à pose; `posVec` inverte o Y; `degreeVec` em graus | `AnimationDefinition.java:11-39`; `AnimationChannel.java:18-47`; `KeyframeAnimations.java:15-56`; `ModelPart.java:175-191` |
| `HierarchicalModel.animate(AnimationState, def, idade)`, `animateWalk(def, limbSwing, limbSwingAmount, velMax, escala)` e `applyStatic(def)`; o osso é achado **pelo nome** a cada quadro | `HierarchicalModel.java:37-62`; `KeyframeAnimations.java:19` |
| `AnimationState`: `start`, `startIfStopped`, `animateWhen`, `stop` | `AnimationState.java:11-48` |
| o jogador é desenhado em **0,9375**: o renderer da criatura pode aplicar a mesma escala e manter o tamanho do trailer | `PlayerRenderer.java:153-155` |
| **o precedente do "sair da terra"**: o Warden nasce na pose `EMERGING`, avisada no pacote de criação para o cliente começar a animação, e é **invulnerável** enquanto sai ou se enterra; `WARDEN_EMERGE` dura 6,68 s e `WARDEN_DIG` 5,0 s | `Warden.java:126-137`, `:150-156`; `WardenAnimation.java:12`, `:346`; `Pose.java:3-18` |
| **o precedente do "de cabeça para baixo"**: o caminho do nome "Dinnerbone" no renderer (sobe a altura da caixa + 0,1 e gira 180 graus em Z) | `LivingEntityRenderer.java:203-206`, `:261-266` |
| a queima ao sol do zumbi: `Mob.isSunBurnTick()` (de dia, luz > 0,5, vendo o céu, fora da água e da chuva) | `Mob.java:1390-1401` |
| caixas de colisão de referência: aranha **1,4 x 0,9**, aranha da caverna 0,7 x 0,5, Warden 0,9 x 2,9, Enderman 0,6 x 2,9, zumbi 0,6 x 1,95 | `EntityType.java:204`, `:250`, `:451`, `:499`, `:519` |
| o dado sincronizado aceita `LONG` (uma semente de 64 bits) e `COMPOUND_TAG` | `EntityDataSerializers.java:37`, `:107` |
| o registro no Fabric: `EntityModelLayerRegistry.registerModelLayer` e `EntityRendererRegistry.register`; `LayerDefinition.create(malha, largura, altura)` | Fabric API 0.92.12: `EntityModelLayerRegistry.java:35`, `EntityRendererRegistry.java:39`; `LayerDefinition.java:21` |
| o jogador anda a **4,317 m/s** e corre a **5,612 m/s** | https://minecraft.wiki/w/Sprinting |

### 6.2 A conversão (PROPOSTA)

1. **Um conversor em Python no `lab/`** lê as listas do `criatura.py` (`OSSOS`, `BRACOS`, `_blocos`, `_massas`), troca os eixos
   (X = x, Y = 24 - z, Z = y), põe cada caixa no espaço do osso (a caixa menos o pivô) e escreve o `LayerDefinition` em Java. O jeito do
   projeto (a arte por código) continua: o modelo nasce das mesmas listas do trailer.
2. **O IK vira quadros**: no Blender, assar cada ação (o "bake" com a chave visual) e ler, por osso e por quadro, a rotação em relação
   ao pai; recompor em matriz e decompor na ordem Z, Y, X do jogo (os ângulos do `criatura.py` são Euler Y, X, Z nos eixos do corpo e
   **não** dá para copiá-los). Quadros em segundos: t = (q - 1)/24.
3. **As formas viram partes**: os 93 blocos iguais ficam no osso; os 56 que mudam viram partes próprias com o pivô no meio da caixa,
   e a forma vira escala (o "não existe" = escala 0) e posição. O "crescer" animado do Blender (`criatura.py:14`) vira um canal SCALE.
4. **A textura**: 128 x 128 por código, quase preta (sRGB de 18 a 39), as manchas úmidas como o tom mais escuro; o brilho úmido só com
   shader que leia um mapa especular (a frente dos gráficos confere se o shader escolhido lê esse mapa em entidades).
5. **A escala**: o renderer da criatura aplica 0,9375 como o do jogador: os números do trailer valem como estão.
6. **O caminho do jogo, sem biblioteca**: `HierarchicalModel` + `AnimationDefinition` existem no 1.20.1 e não pedem mod de terceiros
   (o catálogo `docs/modpack/00-catalogo.md`, de 03/10/2026, não lista nenhum). O GeckoLib seria a primeira dependência externa do
   pack: só se a frente da entidade achar que precisa.

### 6.3 Cada ação no jogo (PROPOSTA)

| ação do trailer | no jogo | o precedente |
|---|---|---|
| `criatura_rastejar` | o andar em laço pelo `animateWalk`, calibrado para o apoio não escorregar | `HierarchicalModel.java:47-51` |
| `criatura_sair_da_terra` | o nascer da noite: a pose de "emergindo" avisada no pacote, invulnerável enquanto sai, as partículas do bloco de baixo; **a mesma ação ao contrário ao amanhecer** (enterrar) | o Warden (6.1) |
| `criatura_girar_cabeca` | o "achou você": os dois trancos e a cabeça que fica presa no jogador (o `netHeadYaw` somado ao giro de base) | o Damped Track do plano 13; o `WARDEN_SNIFF` |
| `criatura_bote` | o ataque com salto, disparado por evento (`AnimationState.start`) | `AnimationState.java:11` |
| `criatura_recuar_da_luz` | **o atordoamento** (a luz, o fogo, o sol): o encolher (q1 a q6) e o tremor (q8 a q36) em laço enquanto durar | — |
| `criatura_andar_no_teto` | depois da Alpha, ou como emboscada parada (pendurada no teto de um prédio, cai sobre o jogador): o jogo não anda no teto | o caminho do "Dinnerbone" para desenhar de cabeça para baixo |
| poses `de_pe` e `ESPREITA` | a espera e o erguer para olhar por cima | `applyStatic` |
| a mão de 7 dedos | fora da entidade: um evento raro (a mão na porta) com um modelo à parte, depois da Alpha | — |

### 6.4 A caixa de colisão e as passagens (medido x proposta)

- **Medido**: rastejando, o desenho ocupa ~2 x 2,5 m; de pé, 2,05 m de largura. As portas e os vãos do mapa têm 1 bloco.
- **No jogo** a caixa é quadrada no chão (uma só largura) e só passa num vão de 1 bloco com largura menor que 1.
- **PROPOSTA**: a caixa de **0,9 x 1,25 m** rastejando e **0,9 x 2,2 m** de pé (a caixa por pose, trocada com `refreshDimensions`); o
  desenho passa da caixa (os braços atravessam um pouco a parede, como as pernas da aranha passam da caixa dela), e **um rastejar
  estreito** (os apoios
  recolhidos, `CASA` com o x pela metade) quando o corredor aperta. Medir no jogo antes de fechar.
- **A velocidade**: com o passo do trailer (0,47 m por volta), alcançar a corrida do jogador (5,612 m/s) pediria ~12 voltas por
  segundo, ilegível. **PROPOSTA**: o passo do plano 35 (10 px, 1,17 m) ou maior e 3 a 5 voltas por segundo.

## 7. A variação que já existe (FATO)

| eixo | o que varia | onde |
|---|---|---|
| as formas A, B e C | o volume, o 6º braço, a corcova de lado, as massas (129, 146, 147 blocos) | `criatura.py:417-425`, `:280-284` |
| o crescer animado | a forma B ou C ligada num quadro (`forma(arm, f, quadro=)`) | `:14`, `:417-425` |
| o 6º braço (`c_e`) | só na B e na C | `:68`, `:125-146` |
| o braço a meio crescer | o toco com 2 brotos de dedo (o 3º só na B e na C) | `:58-59`, `:183-189` |
| os caroços pequenos | 26, de 0,7 a 1,9 px, **semente fixa 23**; 1,35 vezes na B; 1,2 ou 1,45 na C; 7 não existem na A | `:191-204` |
| a mancha da pele | **semente fixa 7**, 26 manchas | `:289-301` |
| a pele seca e a molhada | 2 materiais (o corpo e a mão) | `:304-362`, `:756-775` |
| o passo | `S` (4 px; 10 px no plano 35) | `:481`; `trailer03_fuga.py:976-995`, `:1282` |
| a velocidade da volta | 5 vezes no plano 15 | `trailer03_aeroporto.py:176` |
| a cabeça por cena | os ângulos sobrepostos à pose (o posto, a ferrovia, a espreita) | `trailer03_posto.py:233-235`; `trailer03_ferrovia.py:189-220`; `trailer03_fogueira.py:914-917` |
| a visão noturna | o vazio (`dd_vn`) | `criatura.py:428-434` |
| a assimetria de fábrica | as pernas diferentes, a grossura e os dedos de cada braço, a ordem dos apoios | `:55-69`, `:478-479` |
| a mão | o ângulo, o tamanho, a grossura e as falanges de cada dedo, a ordem de chegada, o arco | `:662-673` |

**O princípio já aprovado** (22/10/2026, a proposta do §4): "o volume muda entre uma aparição e outra (o vírus gera material): os blocos
crescem e se rearranjam" (`trailer-03:145`). No jogo isso é o pedido de 19/11/2026: a variação, agora entre criaturas.

## 8. Os sons do Trailer 3

### 8.1 O zip, listado sem extrair (FATO, medido em 19/11/2026)

`docs/video/reels/trailer-03-terror/Sons Eleven Labs - Trailer 3.zip`: **4.756.053 bytes**, 17 entradas (a pasta `Sons Eleven Labs/` e
16 arquivos), **5.041.587 bytes** descomprimidos (deflate). Os 13 efeitos são **MP3 MPEG-1 camada III, 192 kbps, 48 kHz, estéreo**, com
a etiqueta ID3 só do codificador (Lavf 59.27.100).

| arquivo | bytes | duração | o que é | usado no trailer (`pos_t3.py`) |
|---|---|---|---|---|
| `Horror_movie_creatur_#1-1792710885660.mp3` | 97.389 | 4,032 s | a criatura, tomada 1 | 13 (19,60 s), 38 (79,0 s) |
| `Horror_movie_creatur_#2-1792710902884.mp3` | 97.389 | 4,032 s | a criatura, tomada 2 | 17 (27,55 s), 31 (63,3 s) |
| `Horror_movie_creatur_#3-1792710906251.mp3` | 97.389 | 4,032 s | a criatura, tomada 3 | 25 (49,6 s), 29 (59,58 s), 33 (66,5 s) |
| `Horror_movie_creatur_#4-1792710907990.mp3` | 97.389 | 4,032 s | a criatura, tomada 4 | 10, 15, 31, 35, 38 |
| `Inhuman_creature_shr_#4-1792710943448.mp3` | 73.197 | 3,024 s | o grito | 36, o bote (71,45 s) |
| `Monster_slamming_int_#4-1792710973585.mp3` | 73.197 | 3,024 s | o golpe na porta de aço | 30 (61,46 e 62,29 s) |
| `Metal_filing_cabinet_#3-1792711005157.mp3` | 73.197 | 3,024 s | o arquivo de aço tombando | 27 (55,75 s) |
| `Metal_filing_cabinet_#4-1792711011807.mp3` | 73.197 | 3,024 s | os móveis caindo | 28 (58,38 s) |
| `Old_heavy_wooden_doo_#3-1792710850202.mp3` | 121.581 | 5,040 s | a porta de madeira rangendo | 23 (44,1 s) |
| `Panicked_heavy_breat_#1` a `#4` (4 arquivos) | 121.581 cada | 5,040 s cada | a respiração e os passos correndo | a fuga, 26 a 36, e o preto do 31 |
| `ElevenLabs_2026-10-22T23_20_03_Leonardo - Deep & Resonant_pvc_sp100_s50_sb75_v4.mp3` | 406.474 | 24,35 s | a voz do narrador, a 1ª geração (as duas tomadas); MP3 128 kbps, 44,1 kHz, **mono**; a etiqueta traz um manifesto **C2PA** (16,9 kB, a marca de conteúdo gerado) | a 2ª tomada (14,60 a 24,35 s do arquivo), de ~1,2 a ~10,6 s |
| `... _v4 (1).mp3` | 414.416 | 24,84 s | a voz, a 2ª geração | não |
| `GHOSTEMANE - BONESAW (OFFICIAL VIDEO).mp3` | 2.930.448 | 122,07 s | a música (192 kbps, 44,1 kHz, estéreo) | a trilha |

### 8.2 O que se sabe deles (FATO)

- **Quem**: o dono, no gerador de efeitos do ElevenLabs, com os 6 prompts em inglês do agente (`trailer-03:271-277`); ele escolheu as
  tomadas (só a #3 da porta, a #4 do grito e do golpe; as 4 da criatura e da respiração) (`:279-289`). A voz: "Leonardo - Deep &
  Resonant", v4, estabilidade 50, semelhança 75 (`:255-256`; o nome do arquivo diz `s50_sb75_v4`).
- **Quando**: o número no fim de cada nome é o instante da geração em milissegundos: de **22/10/2026 20:14:10** (a porta) a
  **20:17:35** (a respiração #4), horário de Brasília; a voz às 20:20:03 (o nome traz 23_20_03, em UTC); a música entrou no zip às
  19:37. Medido.
- **Onde**: o zip no OneDrive, **fora do Git** (a pasta `docs/video/reels/trailer-03-terror/` está como não rastreada); a cópia de
  trabalho em `C:\Users\pedro\.devilsden-build-video\video\trailer-03\sons\` (o mesmo zip, 4.756.053 bytes, e a pasta extraída
  `original\Sons Eleven Labs\`, de onde o `pos_t3.py` lê: `pos_t3.py:39-40`).
- **Como foram usados**: a mistura do `pos_t3.py:504-557` põe o pico de cada efeito no quadro da ação; os efeitos crus vêm de -25 a -47
  dB RMS (`producao.md:77`); a tabela dos níveis está em `producao.md:80-118`. **"Ninguém ouviu (só medido)"** (`producao.md:120`).
- **A regra do projeto**: a voz da criatura, a respiração e o rangido não saem do código; vêm do ElevenLabs ou de gravação livre
  (`docs/aprendizados/o-som-organico-nao-sai-do-codigo.md`).

### 8.3 O estado para o jogo

- **O formato (FATO)**: o jogo lê `.ogg`; "If the sound file has one channel (mono), it can be played locationally"; o estéreo toca
  com o mesmo volume em qualquer distância (https://minecraft.wiki/w/Sounds.json). Os 13 efeitos são estéreo: **todos precisam virar
  OGG mono** (o `ffmpeg` já está na máquina: o `pos_t3.py` o usa). O `sounds.json` dá a cada variante `volume`, `pitch`, `weight`,
  `stream` e `attenuation_distance` (a mesma página).
- **A duração (FATO)**: 3 a 5 s por arquivo. **PROPOSTA**: cortar em pedaços de 0,5 a 2 s (o rosnado parado, o "perto", o ataque, o
  atordoar); das 4 tomadas da criatura devem sair de 8 a 16 pedaços, a contar ao cortar.
- **A licença (FATO + pergunta)**: o dono gera no **plano gratuito** (memória narracao-pelo-elevenlabs, 18/10/2026), que "não tem licença
  comercial e pede o crédito elevenlabs.io". A central de ajuda diz que o gratuito não tem licença comercial
  (https://elevenlabs.io/docs/help-center/legal/can-i-publish-the-content-i-generate-on-the-platform); a página dos termos dos efeitos
  (https://elevenlabs.io/sound-effects-terms) fala em crédito no gratuito. As duas não dizem a mesma coisa sobre os efeitos. O modpack
  na CurseForge pode contar como uso comercial: **o dono decide antes de os sons entrarem no jar**.

| o som | no jogo (PROPOSTA) |
|---|---|
| a criatura (#1 a #4) | a voz da criatura: o ambiente, o "perto", o ferido; cortados e com o tom sorteado por criatura (o eixo V22) |
| o grito (#4) | o bote e o começo do atordoamento (a luz, o fogo) |
| o golpe em aço (#4) | a criatura batendo numa porta ou num móvel de metal |
| a porta rangendo (#3) | a frente do som (as portas de madeira) ou o evento da porta que abre sozinha |
| os móveis caindo (#3, #4) | a criatura derrubando a mobília; o som dos móveis de metal |
| a respiração (#1 a #4) | a camada do medo do jogador quando uma criatura está perto (só a respiração: os passos gravados brigam com os do jogo) |
| a voz do narrador | não (é a narração do trailer) |
| "Bonesaw" | **nunca** (música de terceiros, o arquivo do dono para o vídeo) |

## 9. PROPOSTA: nunca a mesma criatura duas vezes

### 9.1 As regras de partida

- **Fiel à lore**: sempre **toda preta** (só o valor do preto e a umidade variam); não necessariamente humanoide; o tronco quebrado; a
  cabeça girada; vários braços; formas irreconhecíveis; o vírus **gera material** a partir de corpos (a pilha de corpos).
- **A regra do dono para o mundo vale para elas**: "a lógica pode ser padronizada, a impressão do jogador não"; nenhum detalhe obrigatório
  em todas (memória nada-com-cara-de-padrao); a variação e a raridade **medidas**, com fotos e autoauditoria (memória decoracao-aprovada-replicar).
- **O paradoxo**: a mesma criatura VOLTA (ela não morre). Se ela voltar igual, o jogador a reconhece. Por isso ela **muda ao voltar**
  (V16, V24, V25).
- **Silhueta primeiro**: no escuro o jogador vê o contorno e ouve; o detalhe só de perto. Os eixos fortes de silhueta valem mais.

### 9.2 Os 27 eixos

| nº | eixo | a faixa proposta | a âncora | no jogo | silhueta | custo |
|---|---|---|---|---|---|---|
| V01 | **o plano do corpo** | (1) o do trailer, o tronco quebrado em 6 apoios; (2) aranha: só braços, 6 a 8 apoios, o tronco suspenso; (3) arrastada: sem pernas, a metade de baixo é massa, puxa-se com 2 a 4 braços; (4) erguida: 2 pernas tortas, 2,2 a 3 m, os braços arrastando; (5) emendada: dois troncos em fila, 8 a 10 apoios; (6) a pilha: corpos fundidos, braços saindo de todo lado (a mais rara) | "não tem uma forma humanoide necessariamente"; a pilha de corpos | um modelo-base por plano, cada um com o seu andar | fortíssima | alto |
| V02 | o número de braços | 2 a 9 (o trailer: 5 ou 6 e o broto), em ~12 encaixes (os ombros, as costas em 2 alturas, a barriga, os flancos, o pescoço, a nuca, o quadril) | "vários braços" | partes opcionais (`visible`); os braços a mais com a fase do passo sorteada | forte | médio |
| V03 | as juntas e o comprimento | 2 a 6 segmentos por braço (o trailer: 4 e 3); 0,6 a 1,6 vezes o comprimento (o trailer: 1,16 a 1,27 m); 0,8 a 3 px de grossura (o trailer: 0,9 a 2,4) | "articulações demais" (a proposta aprovada) | segmentos opcionais e a escala por parte | forte | médio |
| V04 | a quebra do tronco | onde (a cintura, o peito ou os dois, em "Z"), quanto (20 a 110 graus), para onde (frente, lado, trás), a torção (0 a 60) | "o tronco quebrado" | a rotação de base do `tronco_b` (e de um 3º tronco opcional) somada à animação | forte | baixo |
| V05 | a cabeça girada e o pescoço | o giro de 60 a 180 graus (o trailer: 100, 125, 150, 160); o lugar (em cima, no peito, nas costas, pendurada abaixo); o pescoço de 0 a 5 segmentos, 0 a 12 px (o trailer: 2, 5,8 px) | "a cabeça girada" | a rotação de base da cabeça, o pescoço opcional e o olhar para o jogador somado | forte | baixo |
| V06 | quantas cabeças | 0 (só a boca no tronco), 1, 2 (uma atrofiada); 0 e 2 raras | "formas irreconhecíveis" | partes opcionais | média | baixo |
| V07 | o tamanho | 0,7 a 1,4 vezes (rastejando 0,85 a 1,8 m de altura; de pé 1,5 a 3,1 m); o meio comum, os gigantes raros | "nunca a mesma" | a escala no renderer e a caixa por entidade | forte | médio (a passagem nas portas) |
| V08 | a massa | de magra a inchada: 0 a 12 tumores, 0,5 a 2,5 vezes (o trailer: 728 a 891 L) | "gera material biológico" | tumores como partes com o pivô no centro e a escala | média a forte | baixo |
| V09 | o lado | a corcova, a massa e o broto à esquerda, à direita, nos dois ou em nenhum; o corpo espelhado | a forma C já troca a corcova | a cópia espelhada ao montar (o `mirror` da UV, como o braço esquerdo do `HumanoidModel.java:80`) | média | baixo |
| V10 | o andar | dentro do plano: os 6 apoios, aos saltos, o arrastar, o mancar (um apoio que nunca toca o chão), o ondular | — | ciclos alternativos em laço | forte em movimento | alto |
| V11 | o ritmo do passo | a ordem dos apoios (720 ordens para 6), o tempo no chão (0,5 a 0,8; o trailer 0,65), o passo (S de 3 a 12 px), a altura do passo (2 a 6 px; o trailer 3,5) | — | o cálculo do `_apoios` (`criatura.py:485-498`) portado para Java, com um IK de 2 ossos; ou um banco de ciclos assados | forte em movimento e no som dos passos | médio |
| V12 | as mãos | 2 a 8 dedos (o trailer: 3 a 6; o close: 7), 1,5 a 6 px, em leque ou fechados, com unha ou sem | — | dedos opcionais e escala | fraca | baixo |
| V13 | a boca | a mandíbula pendurada (10 a 60 graus), dividida em duas, uma boca vertical no peito, nenhuma | "formas irreconhecíveis" | partes opcionais e o ângulo de base | média de perto | baixo |
| V14 | a espinha | 0 a 10 vértebras saltadas, espinhos de 1 a 4 px, as costelas para fora | "o tronco quebrado" | partes opcionais | média (as costas no rastejar) | baixo |
| V15 | os caroços pequenos | a semente POR CRIATURA (hoje fixa: 23), 10 a 60 caroços | "gera material biológico" | o modelo montado pelo genoma (os construtores públicos) | fraca | médio |
| V16 | o broto que cresce | 0 a 3 brotos em qualquer encaixe, de 0 a 100 %, **crescendo durante o jogo** (a cada noite, a cada volta do atordoamento) | o volume que muda entre aparições (a proposta aprovada) | a escala animada | média | baixo |
| V17 | as pernas | 0 a 3; os joelhos (o trailer: um do avesso); grossuras desiguais; braços no lugar delas | "não necessariamente humanoide" | partes opcionais (o andar muda junto) | média | médio |
| V18 | o que ela arrasta | uma massa presa atrás, de 0 a 3 segmentos | a pilha de corpos | partes com o balanço procedural | média | baixo |
| V19 | o preto e a umidade | o albedo de 0,005 a 0,03 (sRGB ~15 a ~48); as manchas úmidas (a semente, 10 a 40); a proporção seca e molhada | "toda preta" | um banco de 16 a 64 texturas por código, ou uma textura por genoma | fraca no escuro | baixo |
| V20 | o relevo da pele | lisa, rachada, com veias, em placas, cicatrizada, preto no preto | — | o desenho na textura; o relevo de verdade só com shader | fraca | baixo |
| V21 | o vestígio do hospedeiro (raro) | um pedaço reconhecível fundido na massa, preto: a forma de uma bota, de um capacete, de uma alça de mochila | a pilha de corpos | partes opcionais raras | média (o susto de reconhecer) | baixo (**pergunta ao dono**) |
| V22 | a voz | o tom de 0,75 a 1,25, o subconjunto dos pedaços de som, o ritmo dos estalos e da respiração, o som do passo (molhado, seco, estalado) | "um som bizarro" | variantes e pesos no `sounds.json`, o tom por entidade | forte no escuro | baixo |
| V23 | o jeito de chegar | pelo chão, saindo da terra, pelo teto, espreitando atrás das portas, a que corre, a que para quando é olhada | "se enterram, ficam escondidas em estruturas"; os 8 relances | as metas da IA (outra frente); aqui, as animações que cada uma pede | forte | alto |
| V24 | as marcas da luz e do fogo | o queimado vira crosta seca (sem a umidade, rachada), o membro perdido vira toco e depois broto: **ao voltar do atordoamento ela não é a mesma** | "atordoada... volta"; a fraqueza ao fogo | o estado no NBT (membros perdidos, o crescer), sincronizado | média a forte | médio |
| V25 | a idade | jovem (pequena, poucos braços, rápida) a velha (grande, muitos braços, lenta); cresce a cada noite | o vírus se reproduz | o estágio no NBT; a escala e os brotos | forte ao longo do jogo | baixo |
| V26 | a fusão (raríssima) | duas criaturas grudadas: dois troncos, 8 a 12 apoios, duas cabeças | a pilha de corpos | o plano 5 ou 6 do V01 | fortíssima | alto |
| V27 | o repouso | de pé, deitada, pendurada, enterrada até o peito, encolhida num canto, na espreita | "ficam escondidas em estruturas" | poses paradas (`applyStatic`) | média | baixo |

### 9.3 O genoma e a memória anti-repetição

- **Uma semente de 64 bits por criatura** (o `LONG` sincronizado existe: `EntityDataSerializers.java:37`), salva no NBT; cada eixo sai da
  semente por um sorteio determinístico (o jeito dos geradores do mundo). O que muda com o tempo (V16, V24, V25) num `COMPOUND_TAG`.
- **O modelo**: começar com um **supermodelo** (todas as partes opcionais; `visible`, escala e ângulos de base aplicados no `setupAnim`
  de cada entidade, porque o modelo é um só por renderer); depois, se precisar, o modelo **montado pelo genoma** no cliente e guardado
  por semente (os construtores são públicos). As animações acham os ossos pelo nome: os ossos comuns com o mesmo nome em todos os genomas
  reaproveitam as mesmas animações.
- **A memória por jogador** (no servidor): a assinatura de silhueta das últimas K criaturas que ele viu (o plano, a faixa de braços, a
  faixa de tamanho, o lugar da cabeça, o lado e a faixa da quebra, o andar); quem nasce sorteia N candidatos e fica com o mais distante.
- **O medidor**: 10.000 genomas sorteados, a frequência de cada eixo, as assinaturas distintas, a chance de repetir numa noite; e **a
  prancha de fotos no jogo** de ~48 criaturas sorteadas para o dono (a arte se mostra em fotos do jogo: memória arte-texturas-e-modelos).

### 9.4 A conta (PROPOSTA, as suposições marcadas)

- Silhuetas: V01 (6) x V02 (8 faixas) x V03 (3) x V04 (9) x V05 (12) x V07 (5) x V10 (~3) = **233.280** classes; com os pesos (os
  planos raros), umas **100 mil** efetivas (suposição).
- Pares repetidos esperados (o problema do aniversário, n criaturas vistas): n²/2/100.000. Com **20 por noite** (suposição: o número é da
  frente da IA): **0,002 por noite**; em **30 noites** (600 criaturas): **~1,8 pares** de silhueta igual no jogo inteiro, e ~0 com a
  memória ligada. A repetição exata, com os eixos contínuos: ~0.

### 9.5 A ordem de entrega (PROPOSTA)

- **Para a Alpha**: o plano 1 (o do trailer) com os eixos baratos do supermodelo: V02, V03, V04, V05, V07, V08, V09, V11, V12, V13,
  V14, V16, V19, V22, V25 e o V24 simples (o toco que vira broto). Uma única família de animações (as 6 do trailer convertidas).
- **Depois**: os planos 2 a 6 (V01), os andares (V10), o jeito de chegar (V23), o teto, a fusão (V26), o vestígio (V21) e o modelo por
  genoma (V15).

## 10. As divergências achadas (a trava de coerência)

Nenhuma toca uma decisão do dono; são textos que ficaram para trás do código. **Vale o código e a medida**, salvo a altura (pergunta).

| o que | uma versão | a outra |
|---|---|---|
| a altura de pé | "~2,4 m" (`criatura.py:7`); "~2,5 m reta no esqueleto de descanso" (`producao.md:426`) | **medido**: 2,16 a 2,24 m na pose de pé; 2,53 a 2,60 m no esqueleto reto, com as massas |
| a pele | "aspereza de 0,58 a 0,32, o verniz 0,3" (`producao.md:429-430`) | o código e o próprio diário: 0,66 a 0,44, especular 0,22, verniz 0,12 (`criatura.py:343-357`; `producao.md:423-425`) |
| a ação da mão | "1 a 48" (`producao.md:444`) | 64 quadros (`criatura.py:848`; `producao.md:455`) |
| os ossos e os blocos | 48 e 94 (`producao.md:419`, o lote 2a) | 50 e 149 (o lote 2b, `producao.md:462`; medido) |
| os braços | "4 a 6" (`trailer-03:143`) | 5 na A, 6 na B e na C, mais o broto (coerente) |
| a cor | "toda preta" (a lore) | "pele meio escura" (19/11/2026): o modelo é quase preto e, com luz, parece cinza-escuro; manda a lore |
| a fraqueza | o sol, as lanternas e "qualquer fonte de luz" (a lore) | "o fogo, calor e a luz do sol" (19/11/2026); já registrado na memória pedido-alpha-jogavel: as duas valem |
| a luz que fere | a proposta aprovada: "quando o feixe da lanterna a pega, ela recua" | a ação `criatura_recuar_da_luz` existe mas **nenhum plano a usou**: nunca foi vista em vídeo |

## 11. Os riscos

1. **O tamanho contra as passagens**: 1,97 x 2,55 m rastejando contra vãos de 1 bloco; a caixa pequena faz o desenho atravessar paredes.
2. **Sem IK no jogo**: assadas, as ações não acham o chão de verdade (escadas, desníveis); no rastejar os dedos já descem até 15 cm
   abaixo do chão (medido).
3. **O preto e a luz do jogo**: no escuro ela some; com o brilho do jogador no máximo ela fica cinza; sem shader, sem o úmido. Terror
   contra legibilidade.
4. **Os sons**: a licença do plano gratuito; MP3 estéreo para converter em OGG mono; poucas tomadas e longas (4 da criatura, 1 grito):
   repetem rápido se não forem cortadas e variadas; ninguém ouviu a mistura do trailer.
5. **O escopo**: cada plano novo (V01) e cada andar (V10) pede animações novas; o pedido é "o mais rápido possível".
6. **O desempenho**: 894 faces por criatura na forma base, mais com os eixos; a busca dos ossos pelo nome a cada quadro e entidade
   (`HierarchicalModel.java:37-41`); um modelo por genoma multiplica a memória.
7. **O teto e o "sair da terra"** pedem estados e movimento que o jogo não tem (o único precedente é o Warden, que não anda no teto).
8. **Os números divergentes** da seção 10 podem enganar quem converter.
9. **Shader com entidade**: o desenho da criatura com o shader escolhido não foi conferido (o `13-os-avioes.md` já aponta o Iris como o
   risco maior para os aviões).
10. **A criatura que volta igual** quebra o "nunca a mesma": sem o V24 e o V25 o jogador a reconhece na segunda volta.

## 12. As perguntas ao dono

1. O visual de partida do jogo é a criatura do Trailer 3 (o acerto de 23/10/2026: blocos pretos, 5 ou 6 braços, o tronco quebrado, a
   cabeça girada, sem olhos)? Em 22/10/2026 o senhor não escolheu entre blocos e orgânico; a proposta em blocos valeu por padrão.
2. No jogo ela deve ser **um vazio preto** mesmo perto de uma tocha (como na visão noturna do trailer) ou pegar a luz como o resto do
   mundo (fica cinza-escura, a "pele meio escura")?
3. Além do humanoide quebrado, podem existir criaturas em forma de **aranha** (só braços), **arrastadas** (sem pernas), **erguidas** (2,2 a
   3 m), **emendadas** (dois troncos) e a **pilha** (corpos fundidos)? Duas cabeças? Nenhuma?
4. Restos do hospedeiro fundidos na massa (a forma de uma bota, de um capacete), tudo preto: pode, ou passa da regra "não são pessoas"?
5. O tamanho: a do trailer ocupa ~2 x 2,5 m rastejando e o mapa tem portas de 1 bloco. Ela se espreme (o corpo atravessa um pouco as
   paredes) ou nasce menor?
6. A altura de pé: os textos dizem ~2,4 e ~2,5 m; o medido na pose de pé é 2,2 m. Qual vale?
7. Os sons do ElevenLabs foram gerados em qual plano? O gratuito não tem licença comercial e pede o crédito; o modpack na CurseForge
   conta como uso comercial para o senhor? Gerar de novo num plano pago ou trocar por gravações livres?
8. O andar no teto entra na Alpha (é o mais caro: o jogo não anda no teto) ou depois?
9. A criatura que volta do atordoamento volta **mudada** (um membro a menos, um broto a mais) e cresce de uma noite para a outra?
10. A mão de 7 dedos do close vira um evento raro no jogo (a mão na porta) ou fica só no vídeo?
