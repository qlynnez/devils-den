---
title: Plano da atualização de variação — a reserva, a onda 1 e a onda 2
atualizado: 16/10/2026
cobre: o plano executável que junta os quatro estudos da fase 0 (veículos, rua e energia, vidro e decoração, repetição) e decide onde eles divergem; as frentes da onda 1 (correções, veículos, lixo, energia) e da onda 2 (vidro, decoração parte 2, pente fino, autoauditoria), cada uma com o escopo nas palavras do dono, os arquivos de que é dona, os nomes, sais e canais reservados, a ordem das entradas nos enums, as frequências e os tetos, os testes e as digitais, as fotos num mundo novo, o corte e a estimativa; o commit de reserva; o mapa de conflitos; os contratos entre as frentes; a autoauditoria; o orçamento e as perguntas ao dono. Só planejamento: nada do projeto foi alterado. A crítica adversária (critica.md, 16/10/2026) está aplicada: cada mudança marcada "(crítica, ponto N)"
---

# Plano da atualização de variação (fase 0, 16/10/2026)

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A atualização de variação (pedido do dono, 16/10/2026)". As palavras
dele valem mais que qualquer resumo deste plano. O objetivo mestre: "nunca ver a mesma situação, cidade ou estrutura duas vezes
andando mais de 10 km". A auditoria: "As ocorrências raras precisam permanecer raras e a decoração deve ser complementar ao ambiente".
O dono aprovou fazer tudo em sequência: esta fase 0 (estudos, plano, crítica), depois a onda 1 e a onda 2, com uma revisão por frente.

**A convenção.** Entre aspas, o dono. Com `arquivo:linha`, o código do main em `f84cd3d` (16/10/2026; as linhas envelhecem, confira
antes de usar). "Medido", uma medida de um estudo. **Todo o resto é proposta do agente**; onde a decisão pesa, o texto diz "(proposta)".
Onde este plano e um estudo divergem, **vale o plano** (a seção 1 diz cada divergência e por quê).

Os estudos (esta pasta): **EV** `estudo-veiculos.md`; **ERE** `estudo-rua-e-energia.md`; **EVD** `estudo-vidro-e-decoracao.md`; **ER**
`estudo-repeticao.md` (em 16/10/2026 ainda no worktree `.claude/worktrees/wf_e0e24b42-82b-4`: o integrador o copia no commit de reserva,
seção 4). Os caminhos curtos: Ruínas `mods/ruinas/src/main/java/com/devilsden/ruinas/`; Carros `mods/carros/src/main/java/com/devilsden/carros/`;
decoração `mods/decoracao/src/main/java/com/devilsden/decoracao/`; dev `mods/dev/src/main/java/com/devilsden/dev/`; os testes no
`src/test/java` do mesmo pacote. O `client/` de cada mod mora no conjunto do cliente, `mods/<mod>/src/client/java/com/devilsden/<mod>/client/`
(o build separa os dois, `mods/build.gradle:24`; no `src/main` nenhuma classe só do cliente compila) (crítica, ponto 4).

A crítica adversária está em `critica.md` (esta pasta): 14 pontos obrigatórios, já aplicados aqui com "(crítica, ponto N)", e 16 sugestões
para as frentes e o integrador. Onde ela e este plano divergiam, valeu a crítica.

---

## 0. O resumo

**Para o dono, em palavras simples.** O trabalho vai em duas ondas. Na primeira, quatro frentes trabalham ao mesmo tempo: as
correções do chão (o acampamento dos soldados que ficava num buraco e os sacos de areia em escada), os veículos (as peças de carro
reconhecíveis, a roda deitada provada numa foto nova, o motor, o radiador e as engrenagens, as cinco variações raras e o caminhão de
lixo), o lixo (as lixeiras de metal na frente das casas, as caçambas verdes do comércio, o lixo novo espalhado e o aterro sanitário) e a
energia (os postes com fio nas rodovias, de metal perto das metrópoles e de madeira perto das vilas, as subestações das cidades, as
torres de alta tensão e a subestação de cada fábrica). Na segunda, três frentes: o vidro que racha no ponto do golpe, a decoração
parte 2 (o escritório com notebook, impressora e papéis, a cadeira do chefe, e o mesmo raciocínio nos outros cômodos) e o pente fino
(o posto e o kit das vilas, os dois que mais se repetem hoje), seguidos da autoauditoria com um medidor de repetição. O custo previsto
de toda a atualização: **~12,8 M de tokens dos agentes**; somando as faixas de todas as etapas, de 11,2 a 15,6 M, e por isso cada frente
tem um teto (o topo da faixa dela: passou, entrega o núcleo e o dono é avisado) e o portão entre as ondas corta a onda 2 até o total
caber nos 14 M aprovados; **~19 a 24 h de relógio** (crítica, ponto 14). Há 17 perguntas ao dono (seção 13); cada uma tem um padrão, e
nada para esperando a resposta. O aterro sanitário fica raro de verdade: um por região de metrópole, não um a cada nove vilas (crítica,
ponto 9).

**Para quem implementa.**
- **A ordem:** o commit de reserva (1R) → a onda 1 (1C, 1V, 1L, 1E em paralelo) → a integração (I1) → o portão do orçamento → a
  reserva da onda 2 (2R) → a onda 2 (2G, 2D, 2P em paralelo) → a autoauditoria (2A) → a integração (I2). Os merges seguem a ordem fixa da
  seção 3.3.
- **O reagrupamento (proposta):** as peças de carro (uma correção) e o caminhão de lixo (do item do lixo) ficam na frente dos veículos,
  porque moram nos mesmos arquivos das variações raras (`TipoDeCarro`, `JuntoDosCarros`, `Estacionar`, `lab/veiculos/`): um dono por
  enum e por arquivo. A ordem das ondas do dono fica: tudo o que era da onda 1 continua na onda 1.
- **A lição da Lona** (duas frentes criaram o mesmo bloco): cada nome, sal, canal, comando, roteiro e mundo novo está reservado na
  seção 9, com dono. Os arquivos quentes ganham os ganchos no commit de reserva, e nenhuma frente da mesma onda edita o mesmo arquivo
  (a seção 7; as três exceções, o `Material`, o `ObrasDaIndustria` e as constantes do `RodoviasDeAntesTest`, em blocos reservados separados;
  a `DIGITAL_DAS_PECAS` muda na 1V e na 1E e é refeita no merge da 1E: crítica, ponto 6). Os arquivos que os geradores novos escrevem levam
  o id reservado ou o prefixo da família (crítica, ponto 7).
- **Os cortes reduzem, nunca tiram inteiro um item que o dono nomeou** (o aterro, a bicicleta, as subestações das vilas: crítica, ponto 1).
- **As provas:** cada frente diz que digital muda de propósito e como prova que o resto não muda (a seção 10). São 13 os testes que
  afirmam tempo (a lista na seção 2.3), não três: falham com a máquina carregada, rodam sozinhos com a máquina livre, no máximo 2 builds
  inteiros correm ao mesmo tempo, e nenhum teste novo afirma tempo (crítica, ponto 13).
- **As fotos:** cada frente tem um roteiro num mundo novo de nome único (`teste_var_<frente>`); a foto só prova se o log diz
  `[roteiro] criando o mundo` ([[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).

---

## 1. As divergências e o que vale

### 1.1 Entre os estudos

| tema | um estudo | o outro | o que vale (e por quê) |
|---|---|---|---|
| quando nasce o medidor de repetição | ER §8: o esqueleto entra no começo da onda 1, e cada frente preenche a sua fonte | — | **na onda 2, inteiro na frente 2P**, e as fontes das famílias novas pela 2A depois dos merges (proposta). Na onda 1, cada frente prova as próprias frequências no teste dela; um dono só para o medidor tira a disputa pelo arquivo das fontes e cabe no orçamento |
| a frequência do aterro sanitário | ERE §3: o dado real, 60% das metrópoles e 8% das vilas = 1 para cada 8,6 cidades (~2 por 100 km²) | ER §6: até 0,5 por círculo de 5 km (o aterro serve a uma região) | **o aterro regional, só nas metrópoles** (crítica, ponto 9). O dado com as vilas dá ~1,5 por círculo (4 vezes o presídio) e 0,3 a 0,5 por caminhada de 10 km (não "~1 a cada 100 km": o aterro fica a 160–720 do centro de uma cidade, e a estrada liga as cidades), e reprova o limite duro "até 1 por caminhada" da §11. O SNIS mostra o aterro regional (87% dos municípios que dividem unidade mandam o lixo para outro, ERE §3.1) e a vila daqui (~72 casas) é povoado, não município: na metrópole e na região dela, o dado real e o "raro" do dono concordam. A chance calibrada pela medida (partida: ~40% das metrópoles), com a média por círculo na faixa do presídio (0,26 a 0,48) e λ ≤ 0,12 por caminhada. Pergunta 7 ao dono |
| quantas vilas têm subestação | ERE §4.3: 30% das vilas | ER §6: 60 a 80% das cidades, nunca 100% | **85% das metrópoles e 60% das vilas** (proposta): o dono disse "em cada cidade ('algumas podem não ter')", que é a maioria. A da vila em ≥ 6 formas (são ~3 por caminhada); se a forma ainda se repetir mais que a catraca da §11, 30% das vilas (crítica, ponto 11). Pergunta 5 |
| a fiação entre dois postes de pé | ERE §4.1: 78% (metal) e 84% (madeira) | ER §6: 50 a 70% | **60 a 80%, teto 85%** (proposta): "alguns sem fiação" do dono, sem padrão de "todos com fio" |
| o traçado da alta tensão | ERE §4.4: pernas octilineares livres entre as subestações | — | **a linha acompanha a rodovia** entre duas cidades com subestação, de um lado só, a 40–70 do eixo (proposta, simplificação para caber no orçamento; o jogador a vê da estrada). Pergunta 9 |
| a distância entre as torres | ERE §4.4: ~130 (100 a 160) | ER §6: 250 a 350 | **180 a 260** (proposta): menos torres iguais em fila, o cabo ainda cabe no alcance do desenho (cada torre desenha os dois meios-vãos) |
| onde mora a camada `CACOS_DE_VIDRO` | EVD C1: nas Ruínas, criada pela frente do lixo | — | **na decoração** (`Mobilia`), criada pela 1L: o lixo da rua é da decoração, e as Ruínas nunca leem a decoração (a ordem Ruínas ← Carros ← decoração, doc 14 linha 39) |
| os 3 blocos de vidro de hoje | EVD A2: saem do registro | — | **ficam registrados**, com as constantes Java renomeadas `*_DE_ANTES` e fora da geração (proposta): o compilador acha os 4 escritores do mesmo jeito, e os saves de teste do dono não perdem bloco |
| a regra dos tipos das peças no enum | EV §8: "junto das peças dos carros, antes dos militares" | — | **antes do `JIPE`**, como diz o EV: o `JuntoDosCarrosTest.java:425` exige as peças antes dos militares |
| os `_NA_LAJE` do lixo novo | ERE §6.2: 5 blocos novos `_NA_LAJE` | ERE §6.4 (o corte): viram o `LIXO_NA_LAJE` de hoje | **o corte** (proposta): na meia-laje, o lixo novo sai como o `LIXO_NA_LAJE`; os nomes ficam reservados |

### 1.2 A trava de coerência (o código ou o doc contra o pedido): perguntas ao dono, sem escolher sozinho

1. **O baú da moto já existe** em 25% das motos (`TipoDeCarro.java:93`; medido 25,0% em ER §3), e o dono pede a "moto com baú de
   entrega" como rara. Pergunta 1; o padrão está na seção 13.
2. **"O carro cortado ao meio" não existe no código** (EV §7, busca em `mods/` e `docs/`); o dono o citou como peça a ficar
   reconhecível. Pergunta 2.
3. **Os postos:** o doc 08 (linhas 339-341) diz "metade" na entrada e "um terço" no caminho; o código diz 60% e 50%
   (`PlantaDaRodovia.java:36-37`). Nada deste plano depende da resposta; o doc segue o que o dono disser. Pergunta 16.
4. **"Cada planta industrial"** pode ser por distrito ou por lote de planta; hoje a subestação é um tipo de lote, em 41% dos distritos
   (`Industrias.java:52`; doc 15). Pergunta 6.

### 1.3 O que este plano muda nos estudos para caber no orçamento

As estimativas dos estudos somam bem mais que o aprovado (só o lixo e a energia: 15 a 20 M, ou 9 a 12 M com o corte, ERE §6.4). Este
plano corta mais fundo, ordena o conteúdo de cada frente por prioridade (o núcleo primeiro) e põe um portão entre as ondas (seção 12).
O que sai está escrito em cada frente ("Fora", "Se sobrar") para o dono saber o que não entrou.

---

## 2. As regras de todas as frentes

### 2.1 As regras firmes do dono

| regra | onde pesa nesta atualização |
|---|---|
| nenhuma palavra nem logo; só o STOP e os números pintados | o baú de entrega liso, sem marca ("estilo motoboy/iFood" no pedido: o baú sai liso, na cor sem marca); o jornal sem letra (blocos de cinza); a portaria e a balança do aterro sem palavra (o visor da balança fica apagado); a placa da torre só com o número; nenhum pictograma de alta tensão (proposta) |
| texturas 16x16 geradas por código, nunca arte da Mojang | cada frente gera no seu `lab/gera_*.py`; usar um bloco do jogo é usar o bloco, nunca copiar a arte |
| sem água gerada | as lagoas de chorume do aterro secas (a manta e o lodo rachado); nenhum bloco de água |
| sem fogo nem lava vivos (só o queimado estático) | o queimador do dreno de gás apagado; nada aceso; nenhuma caçamba "derretida" (pergunta 10) |
| sem mobs | nenhum urubu no aterro, nenhum gari, nenhum soldado |
| sem minérios | nada aqui usa minério |
| lore intocável (`docs/lore/` somente leitura) | a rede elétrica é a do mundo de antes, morta; a energia como moeda (`docs/lore/01-resumo-do-dono.md`) combina com o furto de cabo |
| a API do 1.20.1 conferida | `python lab/fonte_mc.py Classe` e o MCP `mcmodding` (a busca devolve versões novas primeiro: confira a versão, [[../../../aprendizados/mcp-devolve-a-versao-mais-nova]]); nomes Mojmap ([[../../../aprendizados/yarn-nao-e-mojmap]]) |
| nada com cara de padrão ([[nada-com-cara-de-padrao]]) | todo detalhe novo é chance por objeto, com lugar e tamanho sorteados, e o teste mede a variedade ([[../../../aprendizados/o-detalhe-de-todos-vira-padrao]]) |

### 2.2 As lições que pesam (a coluna "a regra" de [[../../../aprendizados/00-indice]])

| lição | quem | o que fazer |
|---|---|---|
| [[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]] | todas | o roteiro de cada frente num mundo nunca usado; conferir `[roteiro] criando o mundo` no log; repetição com sufixo `_b`, `_c` |
| [[../../../aprendizados/a-semente-no-double-perde-os-bits]] | 1C (o conserto), 1L e 1E (os sítios novos) | nunca a semente num `double[]`; o `Trecho` da junção num record; o teste da busca falha quando o plano B roda |
| [[../../../aprendizados/o-detalhe-de-todos-vira-padrao]] | todas | lixeira, subestação, fio, variante de móvel: chance por objeto e medida |
| [[../../../aprendizados/a-mancha-grande-vira-pele-de-onca]] | 1V, 1L, 1E | a ferrugem da lixeira, da caçamba, da torre e das peças em ponto, linha e escorrido |
| [[../../../aprendizados/o-icone-pequeno-engana]] | 1L, 1V, 2D | o jornal, o mostrador do relógio, o pneu sem pseudo-letra: prévia com `--escala 10` |
| [[../../../aprendizados/duas-faces-no-mesmo-plano-piscam]] | 1V (os acessórios), 2G (as bordas das placas), 2D (o que fica em cima do tampo) | a peça encostada a 0,3 px ou a face escondida é "nada" |
| [[../../../aprendizados/a-face-paralela-pega-a-luz-do-vizinho]] | 1L, 1E, 2D | modelo de mais de 16 px (a caçamba, a lixeira, o poste de madeira) pede o bloco de cima livre e a face inclinada 1/128 |
| [[../../../aprendizados/a-ligacao-termina-na-primeira-rua]] | 1E | a linha de alta tensão termina na subestação da franja; nunca atravessa a cidade |
| [[../../../aprendizados/o-que-ficou-solto-desaba]] | 1C, 1L, 1E | a torre partida, a guarita sem teto, o acampamento: `Obra.suporte` no fim |
| [[../../../aprendizados/a-feature-do-vizinho-escreve-no-chao-de-antes]] | 1L, 1E | o terreno do aterro, das subestações e do pé das torres reservado pela conta (`TerrenoReservado`) |
| [[../../../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]] e [[../../../aprendizados/a-obra-nova-nao-acorda-o-limiar-pela-metade]] | 1C, 1L, 1E | o chão do acampamento, do aterro e das subestações: o limite conferido nos cantos de toda célula; a obra morre inteira na divisa |
| [[../../../aprendizados/quem-corta-o-terreno-derruba-a-arvore]] | 1L, 1E | o pé da torre e o aterro derrubam a árvore inteira |
| [[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]] | 1L, 1E, 2P | as contas que dependem do relevo no `RelevoDeMentira` calibrado; a palavra final é a foto |
| [[../../../aprendizados/comando-do-roteiro-so-envia]] e [[../../../aprendizados/a-janela-do-teste-recebe-o-teclado]] | todas | `sincronizar` depois de comando demorado; o dono não usa o computador durante a rodada de fotos |
| [[../../../aprendizados/gerado-fora-do-onedrive]] | todas | cada worktree com o seu `DEVILSDEN_BUILD` (ex.: `C:\Users\pedro\.devilsden-build\var-1L`): duas cópias nunca dividem a pasta de build |

### 2.3 O trabalho de cada frente

1. **A base:** o worktree sai do commit de reserva da onda (1R ou 2R; o hash fica no `LEIA.md`). O ramo: `variacao/<id>-<nome>`
   (ex.: `variacao/1L-lixo`; proposta).
2. **Só os arquivos da frente** (a seção dela e a seção 7). Precisa de outro arquivo: parar e pedir ao integrador, que registra no plano.
3. **O build** (crítica, ponto 13): durante o trabalho, a frente roda só os testes das classes dela e as digitais da seção 10
   (`gradlew.bat :carros:test --tests "com.devilsden.carros.NomeDoTest"`); o `gradlew.bat build` inteiro na pasta `mods` só no fim de cada
   passo do trio, e **no máximo 2 builds inteiros ao mesmo tempo** na máquina (o integrador escalona os fins de passo; 22,7 GB de memória:
   cada build inteiro pede ~6 GB, o daemon e os executores das Ruínas e do Carros; carregado, ele levou de 40 a 68 min em 16/10/2026). O
   build passa. **Os 13 testes que afirmam tempo:** no Carros `AvioesBaseTest`, `AvioesTest`, `JuntoDosCarrosTest` (< 2 ms por chunk),
   `NaOficinaEmTodosOsTamanhosTest` (< 3 ms por chunk), `NasPistasDeTerraTest`, `QuedasNaMetropoleTest`, `QuedasTest`; nas Ruínas
   `AcidenteDoAeroportoTest`, `CorteDaQuedaTest` (caiu com a máquina carregada em 16/10/2026), `QuedaNaMetropoleTest`, `ObrasDaQuedaTest`,
   `QuedasDoMundoTest`; no dev `VitrineDosAvioesTest`. Se um deles falhar com a máquina carregada, roda-se ele sozinho com a máquina livre
   (`gradlew.bat :carros:test --tests "com.devilsden.carros.AvioesBaseTest"`, o mesmo para os outros); só é defeito se falhar sozinho, ou
   fica para o integrador. A 1V mexe no código de dois deles (o `JuntoDosCarros` e o `NaOficina`): mede o custo novo por chunk sozinha,
   antes de entregar.
4. **Nenhum teste novo afirma tempo:** o custo só é impresso (ou reprova acima de 10 vezes o medido).
5. **As prévias sem o jogo** (os PNG do `lab/previa_*.py` e as prévias Java) conferidas pelo agente; a foto no jogo é da integração.
6. **O roteiro** da frente escrito em `mods/dev/roteiros/` com o mundo novo dela (seção 9.5); o integrador roda as rodadas de fotos, uma
   por vez, com a máquina livre (I1, I2).
7. **Os docs da frente** (a seção 2.6); `python lab/t_docs.py` passa.
8. **Nenhum commit:** o integrador commita.
9. **O relatório final** (o que a frente devolve): os arquivos mudados (`git diff --stat`), os testes rodados, cada digital (a velha, a
   nova e a prova), as frequências medidas contra o alvo e o teto, o roteiro, o que ficou fora, as linhas para os docs do integrador (05,
   02, o índice das lições, a memória) e os tokens gastos.

### 2.4 A revisão (uma por frente: fazer → revisar → arrematar)

O revisor confere, nesta ordem:
1. `git diff --name-only <base>...HEAD` só com os arquivos da frente (seção 7); fora da lista, parar.
2. As regras firmes (2.1) e as lições que pesam (2.2).
3. As digitais da seção 10: iguais, ou mudadas com a prova do limite.
4. As frequências contra o alvo e o teto da frente; o "nada com cara de padrão".
5. As prévias: nada voando, nada enterrado, nada dentro de outra coisa, nada preto onde não devia, nenhuma letra.
6. O roteiro: o mundo novo, as câmeras mais perto do que se quer provar.
7. Os nomes usados são os reservados (seção 9); nenhum nome fora da tabela. Os arquivos gerados: o do bloco pelo id reservado, o de
   material com o prefixo da família; nenhum arquivo que já existia no main reescrito (crítica, ponto 7).
8. O build (com a regra dos 13 testes de tempo, 2.3) e o `t_docs`.

### 2.5 Os JSON gerados que várias frentes tocam

Os geradores acrescentam no `lang/pt_br.json`, no `lang/en_us.json` e nas tags de ferramenta (`data/minecraft/tags/blocks/mineable/*.json`)
pelo `setdefault` (o jeito de `lab/gera_militar.py:414-431`). **No merge, esses JSON não se resolvem à mão:** o integrador fica com a versão
do main e roda de novo o gerador da frente que entra (ele só acrescenta o que falta). Vale para as Ruínas (1L e 1E) e para qualquer outro.

**Os arquivos de textura e de modelo** (crítica, ponto 7: a lição da Lona no nível do arquivo). Os geradores novos das Ruínas
(`gera_coleta.py`, `gera_aterro_sanitario.py`, `gera_energia.py`) escrevem na mesma pasta `assets/devilsden_ruinas/textures/block/`, que já
tem 339 arquivos de vários geradores com nomes genéricos (`concreto.png`, `cascalho.png`, `galao.png`, `corda.png`). Regra: todo arquivo que
um gerador novo escreve é o id reservado do bloco (seção 9.1) ou leva o prefixo da família (`coleta_`, `aterro_`, `energia_`; na onda 2,
`vidraca_`); nenhum gerador reescreve um arquivo que já existe no main; o revisor confere o `git diff --name-only` (2.4, passo 7).

### 2.6 Os docs: quem escreve o quê

| doc | onda 1 | onda 2 |
|---|---|---|
| `docs/arquitetura/08-cidades-e-estradas.md` | 1E (os postes da rodovia) | 2P (o posto e o kit da vila) |
| `09-os-carros.md`, `13-os-avioes.md` | 1V | — |
| `14-a-decoracao.md` | 1L (o lixo nas calçadas) | 2D |
| `15-a-industria.md` | 1E (a subestação de cada planta) | — |
| `16-as-bases-militares.md` | 1C | — |
| `17-o-lixo-e-o-aterro.md` (novo; o esboço no 1R) | 1L | — |
| `18-a-energia.md` (novo; o esboço no 1R) | 1E | — |
| `19-o-vidro.md` (novo; o esboço no 2R) | — | 2G |
| `05-ferramentas-de-teste.md` | o integrador (as linhas dos roteiros) | 2P (o medidor); depois o integrador (os roteiros) |
| `00-mapa.md`, `02-roteiro-capitulo-1.md`, `docs/design/*`, o índice das lições, a memória (e o `python lab/backup_memoria.py`) | o integrador | o integrador |
| uma lição nova em `docs/aprendizados/` | a frente escreve o arquivo; as duas linhas do `00-indice.md` e a contagem ("São N lições") vão no relatório para o integrador | idem |
| `docs/aprendizados/a-semente-no-double-perde-os-bits.md` | 1C (fecha o "Fica para a rodada deles") | — |
| `docs/design/estudos/variacao/auditoria.md` (novo) | — | 2A |

---

## 3. A ordem

### 3.1 O diagrama

```
 fase 0: estudos ─► plano ─► crítica
                                 │
 1R  o commit de reserva (o integrador)
  │
  ├─► 1C  correções do chão (Ruínas: militar, o conserto do double, a arte do pneu das Ruínas)
  ├─► 1V  veículos (Carros: a roda, as peças, as peças novas, as variações, o caminhão de lixo, a Carga)
  ├─► 1L  lixo (Ruínas: lixeiras, caçambas, aterro; decoração: o lixo da calçada e os focos)
  └─► 1E  energia (Ruínas: postes com fio, subestações, linhas, a subestação das plantas; Carros: o NoPoste)
                                 │
 I1  merges 1C → 1L → 1V → 1E, a costura, as fotos, os docs  ─►  o PORTÃO do orçamento
                                 │
 2R  a reserva da onda 2 (o integrador)
  ├─► 2G  vidro (Ruínas)
  ├─► 2D  decoração parte 2 (decoração)
  └─► 2P  pente fino e o medidor (dev; Ruínas: o posto e o kit da vila)
                                 │
 merges 2G → 2D → 2P  ─►  2A  a autoauditoria  ─►  I2  as fotos, os docs, a prancha final
```

### 3.2 Por que essa ordem e esse agrupamento

1. **A ordem das ondas é a do dono.** Tudo o que ele pôs na onda 1 (correções, lixo, rede elétrica, veículos raros) está na onda 1; o
   vidro, a decoração parte 2 e o pente fino com a autoauditoria estão na onda 2.
2. **As peças de carro e o caminhão de lixo vão para a 1V** (proposta): eles crescem o `TipoDeCarro`, o `JuntoDosCarros`, o
   `Estacionar` e o `lab/veiculos/`, os mesmos arquivos das variações raras; dois agentes no mesmo enum foi o erro da Lona.
3. **A 1C fica só nas Ruínas** (o acampamento, os sacos, o conserto do double e a arte do pneu das Ruínas); a prova da roda deitada é
   uma foto, e quem tem as rodas é a 1V.
4. **O medidor vai inteiro para a onda 2** (seção 1.1).
5. **A autoauditoria é a última** porque audita tudo, inclusive o vidro e a decoração 2: ela roda depois dos merges da onda 2.

### 3.3 A ordem dos merges

- **Onda 1: 1C → 1L → 1V → 1E.** A 1C é pequena e independente (a 1E confere os postes contra o acampamento dela). A 1L dá o
  `PontosDeColeta` e o aterro, que a 1V e a 1E leem. A 1V prova que a Frota das rodovias não mudou antes de a 1E mudá-la de propósito.
  A 1E lê tudo e entra por último.
- **Onda 2: 2G → 2D → 2P, depois a 2A.** O 2G não muda nenhuma digital; o 2P muda as das vilas e dos postos de propósito, e a prova do
  limite dele é tirada em cima do 2G.
- **Antes de cada merge:** o integrador junta o main no ramo da frente e roda o build no ramo; o que quebrar por causa de outra frente é
  a costura (I1, I2), nunca uma troca silenciosa de constante.

---

## 4. 1R — o commit de reserva (antes da onda 1)

**Quem:** o integrador (ou um agente dele), no main, sem revisão: o build e as digitais provam. **Custo:** ~0,25 M, 0,5 a 1 h.
**A regra:** nada muda no mundo; todo teste passa com os mesmos números (a única constante nova é a divisão do `RodoviasDeAntesTest`, tirada
com a mesma conta).

1. **As cópias** do worktree `.claude/worktrees/wf_e0e24b42-82b-4` antes de limpá-lo: o `estudo-repeticao.md` para esta pasta; as três
   sondas (`mods/ruinas/src/test/java/com/devilsden/ruinas/cidade/SondaDaRepeticaoTest.java`, `mods/carros/src/test/java/com/devilsden/carros/SondaDosCarrosTest.java`,
   `mods/decoracao/src/test/java/com/devilsden/decoracao/SondaDosComodosTest.java`; 1.738 linhas) para `docs/design/estudos/variacao/sondas/`
   com a extensão `.java.txt` (fora do build). Elas são a base do medidor do 2P.
2. **As classes vazias das Ruínas** (compilam, não fazem nada; a API exata está na seção 8; os sais e os comentários dos canais, na 9.4):
   - `cidade/PontosDeColeta.java` (`SAL_COLETA`; `perto(...)` devolve a lista vazia);
   - `estrada/ColetaNoChunk.java` (`construir(...)` devolve `false`); `BlocosDaColeta.java` (`iniciar()` vazio);
   - o pacote `residuos/`: `AterrosSanitarios.java` (`SAL_ATERRO_SANITARIO`), `AterrosSanitariosDoMundo.java` (`de`, `ocupa`, `reservado`,
     `lugaresDoCaminhao`, `frentesDeTrabalho`: vazios), `ObrasDoAterroSanitario.java` (`construir` → `false`); `BlocosDoAterroSanitario.java`;
   - o pacote `energia/`: `SubestacoesDasCidades.java` (`SAL_SUBESTACAO`), `LinhasDeTransmissao.java` (`SAL_LINHA`), `SubestacoesDoMundo.java` e
     `LinhasDoMundo.java` (`de`, `ocupa`, `reservado`: vazios), `ObrasDaEnergia.java` (`construir` → `false`); `BlocosDaEnergia.java`;
   - o cliente: `client/CamadasDoLixo.java` e `client/CamadasDaEnergia.java` (`iniciar()` vazios, como o `CamadasDoAeroporto`), no conjunto
     do cliente, `mods/ruinas/src/client/java/com/devilsden/ruinas/client/`, ao lado do `DevilsDenRuinasClient` (crítica, ponto 4).
3. **O `Material`** (`industria/Material.java`): no fim, dois blocos, cada um com o seu javadoc (pelo menos 3 linhas sem mudança entre
   eles, para o git juntar os dois ramos sem conflito):
   - o bloco da 1L: `LIXO_COMPACTADO(SIMPLES, true), MANTA(SIMPLES, false), LODO_SECO(SIMPLES, true), FARDO(VIRADO, true), TAMPA_DE_DRENO(SIMPLES, false)`;
   - o bloco da 1E: `VIGA_DIAGONAL(VIRADO, false), PONTA_DA_TORRE(SIMPLES, false)`.
   E no `ObrasDaIndustria.estado` (o `switch` sem `default`, `industria/ObrasDaIndustria.java:190-191`; não existe um `bloco`: crítica,
   ponto 4), os 7 casos com um bloco provisório de hoje
   (`ENTULHO`, `CONCRETO`, `VIGA_DE_METAL`), nos mesmos dois blocos separados, com o comentário "provisório: a frente troca". Cada frente
   mexe só nas linhas do bloco dela (o `Jeito` e o `cheio` também, se precisar).
4. **Os ganchos de uma linha:**
   - `estrada/Estrada.java` (`place`, `:118-185`): depois dos presídios (`:145`), `ObrasDoAterroSanitario.construir(level, x0, z0, rodovias)` e
     depois `ObrasDaEnergia.construir(level, x0, z0, rodovias)` (o nível 5 antes do 6); depois do `Mobiliario.construir` (`:172`) e antes das
     peças dos bloqueios, `ColetaNoChunk.construir(level, x0, z0, rodovias, trechos)`;
   - `DevilsDenRuinas.java`: `BlocosDaColeta.iniciar()`, `BlocosDoAterroSanitario.iniciar()`, `BlocosDaEnergia.iniciar()` e três linhas do
     `TerrenoReservado.RESERVAS` (aterros, subestações, linhas), no jeito das dos presídios;
   - `client/DevilsDenRuinasClient.java`: `CamadasDoLixo.iniciar()` e `CamadasDaEnergia.iniciar()`.
5. **Carros:** `Carga.java` vazio (a API da seção 8; o sal `0xCA77_0041L`).
6. **Dev:** `IrNaColeta.java`, `IrNoAterroSanitario.java` e `IrNaEnergia.java` com o `registrar(dispatcher)` vazio, e as três linhas no
   `DevilsDenDev.java` (o jeito das de `:25-66`).
7. **O `RodoviasDeAntesTest`** passa a afirmar três digitais em vez de uma: `DIGITAL_DA_FROTA`, `DIGITAL_DAS_PECAS` e `DIGITAL_DOS_PNEUS` (as três
   colunas que ele já calcula por trecho), tiradas neste commit com a mesma conta, cada constante com o seu javadoc (pelo menos 3 linhas
   entre elas, como no `Material`). A 1V muda a das peças; a 1E muda a da Frota **e também a das peças**, porque as peças do teste saem
   dos carros da Frota (`RodoviasDeAntesTest.java:61-66`) e o carro do poste nasce dos postes (`NoPoste.java:70`): o conflito da
   `DIGITAL_DAS_PECAS` no merge da 1E é esperado, e o integrador a refaz no main com as duas provas. A dos pneus não depende da Frota nem dos
   postes e fica igual nas duas (crítica, ponto 6).
8. **Os docs:** o esboço de `docs/arquitetura/17-o-lixo-e-o-aterro.md` e de `18-a-energia.md` (o título, o `atualizado:` e "em construção
   pela frente 1L/1E da atualização de variação") e as duas linhas no `00-mapa.md`; `python lab/t_docs.py` passa.
9. **O commit:** "Reserva da atualização de variação, onda 1: os ganchos, as classes vazias, os nomes, os sais e os canais (plano §4)".
   O hash vai para o `LEIA.md` ("a base da onda 1").

**O que não entra no 1R:** nenhum bloco, nenhuma entrada de `Mobilia` nem de `TipoDeCarro` (precisam dos modelos e das texturas): são das
frentes donas, na ordem da seção 9.2.

---

## 5. A onda 1

### 5.1 1C — as correções do chão

**O escopo (o registro do pedido, item 1; entre aspas, o dono):** sacos de areia e barracas, "mais inteligência na geração para evitar
resultados bizarros/antinaturais"; na foto do bloqueio, "a tenda aparece literalmente enfincada dentro dos blocos de areia".

**O que as fotos mostram** (leitura do agente, `docs/design/fotos/ressalvas-16-10/bloqueio_acampamento_frente.png` e `_diagonal.png`): o
acampamento fica num buraco retangular de paredes retas de ~3 blocos, cavado no terreno. A rodovia ali corre num corte; o chão do
acampamento é o nível do asfalto (o `nivel`), e o `DESNIVEL_DO_ACAMPAMENTO = 3` deixa o chunk cavar até 3 (`militar/BloqueiosMilitares.java:56-62`,
`:596-676`). As paredes de sacos dos acostamentos ficam a `meia + 2` do eixo (5,5: já no talude do corte) e cada saco no chão da coluna dele,
em escada (`:350-358`). Os "blocos de areia" podem ser o chão cor de areia ou os sacos: os dois se consertam.

**O conteúdo, em ordem de prioridade (o núcleo é 1 a 4; tudo proposta):**
1. **O chão do acampamento:** no nível do terreno onde ele está (a mediana do chão no retângulo), não no do asfalto quando o asfalto está
   abaixo; o lugar só serve se o chão varia até 1 dentro do retângulo; nenhuma parede reta de 2 ou mais na beira: a beira desce em talude
   de 1 para 1 com o chão do bioma; o acesso da pista por uma rampa quando ele fica mais alto que o asfalto. Sem lugar num lado, o outro,
   depois mais longe (`ACAMPAMENTO_MAIS`), depois nenhum.
2. **A parede de sacos dos acostamentos:** num nível só (a altura do acostamento), contínua (o topo de todos os sacos da mesma parede
   igual); onde o talude começa na beira, a parede vai para `meia + 1` ou corta o talude atrás dela (o nicho); nenhum saco voando nem
   enterrado mais de 1; o trecho de parede que não cabe não sai.
3. **Dentro do acampamento** (`militar/Acampamento.java`, o `desenhar`): nenhuma célula de lona, vara, catre ou mesa dentro de um saco do ninho
   ou por cima dele; a barraca a pelo menos 1 do ninho.
4. **A mesma conferência** nos acampamentos das bases (`militar/DesenhosDaBase.java`) e no bloqueio do acesso da base (`BloqueiosMilitares.java:680-709`).
5. (proposta: o conserto pendente da lição [[../../../aprendizados/a-semente-no-double-perde-os-bits]]) `BasesDoMundo.trechoDaJuncao` e
   `IndustriasDoMundo.trechoDaJuncao` comparam como double, ou guardam o `Trecho` num record; o teste falha quando o plano B roda.
6. (proposta: um desenho por objeto real) o bloco `pneus` das Ruínas (`lab/gera_texturas.py:1493-1514`, o `pneus_lado` e o `pneus_topo`) com a
   arte comum do pneu (seção 9.7).

**Os arquivos de que é dona:** Ruínas `militar/BloqueiosMilitares.java`, `militar/Acampamento.java`, `militar/DesenhosDaBase.java`, `militar/ObrasDaBase.java`,
`militar/BasesDoMundo.java`, `industria/IndustriasDoMundo.java`; `lab/gera_texturas.py` (só as duas funções do pneu); os testes `militar/BloqueiosMilitaresTest`,
`PreviaDoAcampamentoTest`, `BasesTest`, `PlantaDaBaseTest`, `PreviaDaBaseTest`, `industria/IndustriasTest`; dev `IrNaBase.java` (só se faltar uma câmera);
o roteiro novo; os docs `16-as-bases-militares.md` e a lição do double. **Não toca:** o Carros (os veículos do bloqueio ficam), o
`Estrada.java`, o `Material`.

**Nomes, sais e canais:** nenhum bloco novo. Os sorteios novos do acampamento saem no fim do `SplittableRandom` dele (o `C_ACAMPAMENTO`,
1793), nunca no da composição (`C_COMPOSICAO`, 1792: os veículos dependem dele).

**As frequências:** os bloqueios militares nos mesmos lugares (0,28 por 10 km, ER §2); o acampamento em ≥ 80% deles (hoje 88%, ER §3);
nenhuma beira de acampamento com degrau de 2 ou mais sem talude; nenhuma parede de sacos em escada.

**As provas:** a digital dos bloqueios militares sem o acampamento e sem os sacos de areia dos ninhos dos acostamentos (os lugares, as
composições, as outras peças) tirada no main antes e igual depois; os sacos dos ninhos (`BloqueiosMilitares.java:353-358`) mudam de propósito
pelo item 2, com a prova do limite: com a regra velha dos ninhos, as peças velhas (crítica, ponto 5); o `RodoviasDeAntesTest` com as três digitais iguais (a reserva da Frota nos sacos fica, `BloqueiosMilitares.java:492-493`); no Carros,
o `NaBaseTest` e o `MilitaresSemSobreposicaoTest` com os mesmos números; o conserto do double: o trecho achado em todos os acessos das
bases e dos distritos dos mundos 11 e 22, a altura da junção igual ao greide dele, e só as colunas do acesso entre a junção e a portaria
mudam (a prova do limite no `BasesTest` e no `IndustriasTest`).

**As fotos:** `mods/dev/roteiros/variacao-correcoes.txt`, `mundo teste_var_correcoes 20261003`: três bloqueios militares com o acampamento
(um no corte da rodovia, o caso da foto do dono; um no aterro; um no plano), cada um de frente, de 3/4 e de cima, e os sacos de perto; o
acampamento de uma base; a junção do acesso de uma base e de um distrito, de lado, na altura do asfalto; a pilha de pneus de um posto.

**O corte:** saem primeiro o 6 e o 5 (propostas); o núcleo é 1 a 4.
**A estimativa:** 0,6 a 0,9 M (alvo 0,75), 2 a 3 h.

### 5.2 1V — os veículos

**O escopo (o registro do pedido; entre aspas, o dono):**
- item 1: a roda do carro batido continua a 90° na foto (o agente verificou: a foto saiu do mundo antigo `teste_pecas`; a ressalva de
  origem: "vi uma roda de um carro perpendicular 90 graus em relação ao solo"); as peças estão "indistinguíveis — parecem blocos pretos
  genéricos", e o dono quer a porta caída, o carro cortado ao meio, o para-choque e o capô reconhecíveis; nas peças novas (motor, radiador,
  engrenagens), "priorizar textura e reduzir o tamanho do objeto";
- item 2: o caminhão de lixo;
- item 6: a moto com baú de entrega; a picape com moto na caçamba; a bagagem presa no teto; a carga espalhada no chão em volta do veículo; a
  bicicleta atrelada na traseira ou em cima;
- item 7 (o lado dos veículos): "a variação de veículos deve conversar com a variação de decoração/ambiente"; os exemplos do lado dos
  veículos: a moto tombada na caçamba, a bagagem espalhada ao lado do carro.

**O conteúdo, em ordem de prioridade (A a G é o núcleo; tudo proposta, os desenhos do EV):**
- **A. A roda:** a roda de avião `PECA_RODA` deitada (±90) nos destroços (`CenasDosAvioes.java:1131`: hoje de pé em 35%; padrão da pergunta 3); a
  perna de um eixo deitada, o truque de 4 rodas pode ficar de pé (`:1132-1133`); o javadoc velho de `NaOficina.java:31`; a foto num mundo novo.
- **B. As peças reconhecíveis** (EV §2.3: contraste e altura antes de detalhe): a porta de 2 px com o forro (50% caída de cara no chão), o capô
  em tenda, a **frente arrancada** (o tipo novo, na cor do carro, com a grade e os dois faróis) no lugar do para-choque da frente do batido
  pesado (60%, `JuntoDosCarros.java:261-282`; o para-choque fica o de trás), as miudezas maiores, a pilha de pneus com o vão escuro; a arte
  comum do pneu (9.7). Meta: a cor do carro em ≥ 35% das peças postas (hoje 13%, EV §0); nenhuma peça com a luminância média abaixo de 55
  (hoje a pilha tem 27).
- **C. As peças novas:** `PECA_MOTOR` (9×7×6 px; a mesma arte do `MOTOR_NO_CAVALETE` da decoração: é o mesmo motor), `PECA_RADIADOR` (14×10×2),
  `PECA_ENGRENAGENS` (7×6×2). Onde: o radiador em 20% da frente "parede", ao lado da frente arrancada; o motor em 30% das oficinas
  (`NaOficina`); as engrenagens em 40% das oficinas e em 15% dos caminhões sem rodas.
- **D. O caminhão de lixo:** `CAMINHAO_DE_LIXO` (Categoria.MAQUINA: fora da Mistura e do `TrensTest`), 136×40×52 px, 2 eixos; o modelo
  `lab/veiculos/caminhao_de_lixo.py` (a caixa compactadora, a tampa de trás que levanta, os estribos; sem palavra nem brasão); `Pinturas.daColeta`
  (a caixa na cor da coleta da cidade, pela semente dela); `NaColeta` (≈1,3 por metrópole, 25% das vilas, no máximo 3 por cidade; no
  meio-fio de rua com comércio ou junto de uma caçamba do `PontosDeColeta`, sem encostar na Frota nem numa caçamba); as cenas: tampa
  fechada 50%, levantada com os sacos caídos atrás 35% (a mancha LIXO da Carga), batido ou virado 15%.
- **E. As variações** (o decorador `Variacoes` no fim do `Estacionar.veiculosDoChunk`, `Estacionar.java:72`; as regras de EV §4.3): bagagem no
  teto (HATCH, SEDA, VAN, PICAPE_DUPLA: o bagageiro com as malas ou a lona e as cintas; 0,4%, 1,5% no engarrafamento); bicicleta em cima
  (HATCH, SEDA, PICAPE_DUPLA; 0,25%, 0,8% no engarrafamento); moto na caçamba (PICAPE, de pé 60% e tombada 40%, a tampa aberta; 4%); baú de
  entrega (MOTO; 0,8%; liso, na cor sem marca); a carga espalhada (as MALAS do `BlocoMiudo` de hoje, os TAMBORES e os PALLETS das Ruínas; 1 a
  5 malas, 40% abertas; o virado espalha tudo); o que caiu (a moto e a bicicleta deitadas ao lado do virado). O `bau` de hoje (25% das
  motos) vira o bauleto comum, menor e arredondado, com o mesmo sorteio (padrão da pergunta 1).
- **F. A Carga** (o contrato da seção 8): as malas, os tambores e os pallets que o `Estacionar` põe no passo dos miúdos, e as manchas
  {x, z, raio, tipo, as células ocupadas} que a decoração enche.
- **G. O filtro único da coleta** (crítica, ponto 8; antes, só a Frota desviava das caçambas da pista): no `Estacionar.veiculosDoChunk`,
  junto do filtro da queda (`Estacionar.java:117-120`), todo veículo de antes cuja pegada encosta numa lixeira ou numa caçamba do
  `PontosDeColeta.perto` sai: a Frota (com as motos e as bicicletas da calçada), o da frente dos prédios no meio-fio (`Estacionar.java:87`),
  as vagas (`:83`), a oficina (`:102`), os caídos e a carga das variações. O `Frota.daEstrada` não muda.
- **Se sobrar (prioridade B):** o carro partido (`PECA_METADE_DIANTEIRA` e `PECA_METADE_TRASEIRA`, o sedã cortado por uma função do lab;
  2% dos batidos de frente da rodovia, λ ≈ 0,15 por 10 km; padrão da pergunta 2); o `NoAterroSanitario` (1 a 3 caminhões no aterro: depende
  da 1L no main).
- **Fora:** a bicicleta no engate (fica a de cima: o dono disse "na traseira ou em cima"), a caçamba de mudança e a de bicicleta, o motor no
  batido com o capô aberto.

**Os arquivos de que é dona:** Carros `TipoDeCarro.java`, `JuntoDosCarros.java`, `NaOficina.java`, `Estacionar.java`, `Pinturas.java`
(o `Frota.java` não: o filtro da coleta mora no `Estacionar` e o `entrega` fecha o banco da moto no próprio decorador; crítica, ponto 8),
`CenasDosAvioes.java` (só `:1131-1133`), `DevilsDenCarros.java`, `BlocosCarros.java` (se a mala
ganhar estado), o cliente do Carros (se o tipo novo pedir); os novos `Variacoes.java`, `NaColeta.java`, `NoAterroSanitario.java` (B) e o `Carga.java`
(do esboço); os testes `MilitaresTest`, `TrensTest`, `JuntoDosCarrosTest`, `CarrosTest`, `NaOficinaTest`, `AvioesDeAntesTest` (só pela roda de
avião), `QuedasTest` (só a `HASH_DOS_PLANOS_DE_ANTES`, pela mesma roda: crítica, ponto 5), `RodoviasDeAntesTest` (só a digital das peças) e
os novos `VariacoesTest` e `NaColetaTest`; lab `gera_carros.py`, `tipos_java.py`,
`amassados.py` (se precisar), `lab/veiculos/*` (os novos da seção 9.3), `previa_carros.py`; dev `IrNasPecas.java` e `ComandosCarros.java`; o
roteiro novo; os docs 09 e 13. **Não toca:** nada das Ruínas nem da decoração (o que é delas vai pelo contrato), o `NoPoste.java` (da 1E).

**Os enums e os nomes:** a ordem na seção 9.2; os acessórios com o nome depois dos de hoje do mesmo tipo e a chance 0 na ficha (o
decorador liga). Isso não basta para o `Pinturas.de` não mudar nenhum sorteio (crítica, ponto 3): o laço tira um dado por acessório, mesmo
com a chance 0 (`Pinturas.java:194-198`), e o `NaIndustria.deServico` reusa o sorteio depois do `Pinturas.de` (`NaIndustria.java:72-73`: a
ferrugem, o vidro, as rodas, o amassado e a semente) nos HATCH, SEDA e PICAPE dos distritos (`Desenhos.java:921`, `:1370`). O laço passa a
tirar o dado só dos acessórios de antes; os novos, ligados pelo `Variacoes`, não gastam o sorteio. Sais `0xCA77_0040L` a `0x0047L` (9.4).

**As frequências** (λ por 10 km do trecho onde a variação vale; EV §4 e ER §6):

| o quê | alvo | teto |
|---|---|---|
| cada variação rara | λ 0,25 a 0,4 | λ 0,5: a mesma duas vezes em ≤ 9% das caminhadas (com o λ 0,8 de antes eram 19%, e o "≤ 10%" pede λ ≤ 0,53: crítica, ponto 10) |
| as variações somadas | ~1,5 por 10 km de rodovia, ~2,5 por 10 km de rua | 3 por 10 km |
| a carga espalhada | — | 1 cena por 10 km |
| o caminhão de lixo | λ 0,3 a 0,6 por 10 km de rua de cidade | λ 0,8; 3 por cidade |
| o carro partido (B) | λ ≈ 0,15 por 10 km de rodovia | 0,3 |
| as peças soltas candidatas por 10 km | as de hoje ±20% (97, ER §2) | — |

**As provas:** o `MilitaresTest.DIGITAL_DA_RUA` igual (o `CAMINHAO_DE_LIXO` fica fora do primeiro laço junto dos militares e das peças:
`MilitaresTest.java:83`); o `TrensTest.java:144-146` e o `MilitaresTest.java:56` exigem os militares no fim do enum e o `CACA` como o último:
a 1V muda as duas regras, escrito nos testes, para "depois do `CACA`, só os tipos da atualização de variação, na ordem da §9.2", e o resto
das duas asserções (os 31 de antes no lugar, os militares juntos e em ordem) não muda (crítica, ponto 2); o `RodoviasDeAntesTest` com a
Frota e os pneus iguais e as peças novas, com a prova do limite (cada trecho mudado difere só pela frente arrancada no lugar do para-choque
da frente, pelo radiador, pelas metades, pelas medidas novas da porta, do capô e das miudezas, porque os lugares saem delas,
`JuntoDosCarros.java:231`, `:248` e `:301`, e pela porta de cara no chão; a prova: com as medidas e a regra de antes, a digital velha;
crítica, ponto 5); o `FrotaSemAQuedaTest` igual sempre (ele lê o `Frota.daEstrada`, e o filtro da coleta mora no `Estacionar`: crítica, ponto
8); o `AvioesDeAntesTest`: os três números mudam só pela rolagem das rodas e das pernas (a prova: com a rolagem forçada de volta, os
números velhos), e o `QuedasTest.HASH_DOS_PLANOS_DE_ANTES` (`QuedasTest.java:1423`) também, porque as quedas do ermo pedem as peças ao mesmo
`CenasDosAvioes.pedido` (`CenasDasQuedas.java:245`), com a mesma prova (crítica, ponto 5); o `VariacoesTest`: as frequências por tipo (5.000
carros), o λ nas 252 rodovias do mundo 11 e numa metrópole, as regras (uma variação por veículo; nunca na polícia, na ambulância, nos da
oficina, do presídio e dos bloqueios; o preso só no de rodas e na diagonal), os carros dos distritos do mundo 11 (`NaIndustria.perto`) iguais
aos do main (crítica, ponto 3), o custo por chunk impresso; o `TrensTest` com as faces que piscam conferidas também nos
acessórios novos dos carros da rua (`TrensTest.java:586-595` olha hoje só os de fora da rua).

**As fotos:** `variacao-veiculos.txt`, `mundo teste_var_veiculos 20261003`: as rodas (4), a porta, o capô, a frente arrancada, as miudezas e a
pilha, de perto (3 a 4 blocos, a 2 de altura, como o `pecas-soltas.txt`); o motor, o radiador e as engrenagens; cada variação duas vezes; o
caminhão de lixo nas três cenas; a roda de avião numa queda; a carga espalhada; (B) o carro partido.

**O corte (em ordem):** o carro partido, o `NoAterroSanitario`, as engrenagens no caminhão sem rodas, a bicicleta em cima reduzida a uma
cor e ao HATCH e ao SEDA (nenhum item que o dono nomeou sai inteiro: crítica, ponto 1).
**A estimativa:** 1,5 a 2,1 M (alvo 1,7), 4,5 a 6 h. **O revisor confere também:** o PNG e o `.bbmodel` regerados juntos (doc 09, linhas
1204-1205); as texturas dentro do limite de 512 linhas; nada de letra no baú nem no caminhão.

### 5.3 1L — o lixo

**O escopo (o registro do pedido, item 2 menos o caminhão; entre aspas, o dono):** as lixeiras nas casas, "como as do Brasil mesmo, que
são estruturas metálicas na frente das casas"; pequenas caçambas verdes na calçada e no meio da rua onde há comércio; o aterro sanitário,
raro, com a chance calibrada por "dados reais (proporção de aterros por número de cidades)"; o lixo espalhado como sacola rasgada (sacolas
plásticas, jornais, papel, vidro quebrado, garrafas, latas), "visível mas sem poluir visualmente o cenário". E o lado da decoração do item 7
(a bagagem espalhada ao lado do carro: as manchas da Carga). E o preto: a maior parte dos "blocos pretos" das fotos é o lixo da calçada
(EV §2.2: ~670 montes pretos por 10 km de rua).

**O conteúdo, em ordem de prioridade (o núcleo: A sem as três cores do saco, B, D, E e o aterro mínimo de F, porque o aterro é um item
que o dono nomeou e as três cores e a sarjeta são propostas do agente: crítica, ponto 1; os desenhos do ERE):**
- **A. Os montes de hoje com mais cor:** as mesmas colunas (o canal 0 do `LixoNasRuas`, `LixoNasRuas.java:20`: 4%); muda só a divisão do canal 1:
  saco 12, sacos 8, lixo espalhado 12, entulho 12, pneu 6, caixa 12, papelada 6, sacola rasgada 12, jornal 8, garrafa PET 4, garrafas de
  vidro 3, latas 3, cacos de vidro 2 (soma 100; o preto cai de 42% para ≤ 26%). O `PNEU_SOLTO` redesenhado redondo com a arte comum do pneu
  (9.7); a `PILHA_DE_PNEUS` tombada vira 2 ou 3 pneus escorregados e deitados (hoje os 4 pneus ficam de pé em fila: é o modelo tombado, no
  `gera_decoracao.py`, não a chance do tombado); o `SACO_DE_LIXO` em três cores de saco (preto, verde-escuro, azul-acinzentado; proposta; se
  sobrar, depois do aterro: crítica, ponto 1).
- **B. Os miúdos novos** (no fim da `Mobilia`, na ordem da 9.2): a sacola rasgada, o jornal no chão (sem letra), a garrafa PET, as garrafas
  de vidro, as latas amassadas e os cacos de vidro (o vidro de janela, claro; as `GARRAFAS_QUEBRADAS` de hoje são os cacos de garrafa); todos
  passáveis, 2 a 4 arranjos pela posição; na meia-laje viram o `LIXO_NA_LAJE` de hoje.
- **C. Onde o lixo novo cai:** no sorteio do monte (A); nos focos (E); e, se sobrar depois do aterro (crítica, ponto 1), na sarjeta (a coluna
  de pista junto do meio-fio) 1% e no meio da pista 0,1%.
- **D. As lixeiras e as caçambas** (o plano nas Ruínas, `PontosDeColeta`; os blocos `BlocosDaColeta`; postos pelo `ColetaNoChunk` depois do
  `Mobiliario`, lendo as reservas da `Sinalizacao` sem mudá-la): as lixeiras em 35 a 45% das casas e dos sobrados, na calçada da fachada, no
  quarto de fora da frente (a porta e o portão ficam no meio: `cidade/Arquiteto.java:185-187`, `:771`), três modelos (a suspensa 45%, a de
  grade 35%, a com tampa 20%), os estados (inteira 55, torta 15, caída 12, só o poste 12, sumida 6), a sacola dentro em 35%; o `MURO` (a casa
  derrubada) guarda a lixeira caída em 12%. As caçambas verdes, lisas (a plástica de 4 rodinhas, 1.000 L), no comércio pela tabela de ERE
  §2.3: 50% na calçada, 35% na pista encostada no meio-fio, 15% rolada no meio da rua (de 1 a 4 da calçada, girada, metade tombada); os
  estados (inteira 30, gasta 45, tombada 20, sem a tampa 5).
- **E. Os focos e a cota** (a decoração, pela conta): em volta da lixeira cheia, caída ou só com o poste (40% delas), 1 a 3 miúdos a até 2;
  da caçamba, 2 a 6 a até 3; da mancha da Carga, 3 a 8, também no asfalto, fora das células ocupadas. A cota: a calçada de cada lado em
  células de 8 blocos (pela estação do trecho), no máximo 3 coisas de lixo e 1 de volume por célula (6 e 2 numa célula de foco); os montes de
  hoje contam e nunca saem; nada defronte de uma entrada; nada igual encostado.
- **F. O aterro sanitário** (o pacote `residuos`; o sítio no nível 5: lê todos os sítios de antes e ninguém de antes o lê): **regional, só
  nas metrópoles** (crítica, ponto 9; padrão da pergunta 7). O SNIS-RS 2020 dá 652 aterros sanitários para 4.589 municípios (1 para cada
  7,0) e 87% dos municípios que dividem unidade mandam o lixo para outro (ERE §3.1): o aterro é regional, e o município daqui é a metrópole
  (a vila de ~72 casas é povoado). Com as vilas (60% das metrópoles e 8% das vilas) seriam ~1,5 por círculo de 5 km e 0,3 a 0,5 por caminhada
  de 10 km: não raro, e o limite duro da §11 reprovaria. A chance calibrada pela medida, partindo de ~40% das metrópoles, até a média por
  círculo de 5 km ficar na faixa do presídio (0,26 a 0,48) e o λ por caminhada de 10 km (a caminhada das sondas, ER §1) ≤ 0,12. **A parte
  do aterro que entra na prioridade de cima da frente** (crítica, ponto 1): o lugar e a reserva, a portaria (a guarita, a cancela de tubo e a
  balança), o maciço em degraus com a frente de trabalho e a rampa, o alambrado; depois, nesta ordem, os drenos, as lagoas secas, o estrago e
  o cinturão. O lugar como o do
  presídio (a raio + folga do centro, longe de tudo, o acesso até a rodovia mais perto); o desenho do
  núcleo: a portaria (a guarita e a cancela de tubo), a balança (a laje no nível da pista e a cabine), a administração, o maciço em degraus
  de 5 (2 a 3 níveis na metrópole, 1 a 2 na vila) com as células cobertas pelo chão do bioma, a frente de trabalho com o lixo à mostra e a
  rampa de cascalho, os drenos de gás apagados (a cada 14 a 18, nada em grade), 1 ou 2 lagoas de chorume secas (a manta preta e o lodo
  rachado), o alambrado com buracos, o cinturão de árvores mortas, o estrago (o dreno torto, a manta rasgada, a guarita sem teto); o terreno
  reservado; o foco grande da frente de trabalho (decoração).
- **Fora:** a lixeira de muro, a caçamba metálica, o abrigo de grade do edifício, o galpão de triagem com os fardos, o sulco de erosão, os
  poços de monitoramento, o lavador de rodas, os `_NA_LAJE` novos.

**Os arquivos de que é dona:** Ruínas `cidade/PontosDeColeta.java`, `estrada/ColetaNoChunk.java`, `BlocosDaColeta.java` (os três do esboço), os blocos
novos `bloco/Lixeira.java` e `bloco/Cacamba.java`, o pacote `residuos/` (do esboço e os novos `PlantaDoAterroSanitario.java` e
`DesenhosDoAterroSanitario.java`), `BlocosDoAterroSanitario.java`, `client/CamadasDoLixo.java`; só o bloco 1L do `Material` e do `ObrasDaIndustria`;
decoração `LixoNasRuas.java`, `Mobiliar.java`, `Mobilia.java`, `BlocosDaDecoracao.java` (o `Interiores.java` não: o `Interiores.java:1461` é a
chance do tombado de TODO móvel, e mudá-la quebraria o "`InterioresTest` igual"; a pilha tombada é o modelo, no `gera_decoracao.py`:
crítica, ponto 5), o cliente da decoração (se as camadas pedirem); lab novos `gera_coleta.py` e `gera_aterro_sanitario.py`, e
`gera_decoracao.py`, `gera_texturas_decoracao.py`, `previa_blocos.py`; os testes da decoração `LixoNasRuasTest`, `BlocosDaDecoracaoTest`,
`PreviaDosInterioresTest` e os novos das Ruínas `PontosDeColetaTest`, `AterrosSanitariosTest`, `PlantaDoAterroSanitarioTest`, `PreviaDoAterroSanitarioTest`;
dev `IrNaColeta.java`, `IrNoAterroSanitario.java` (dos esboços) e `IrNaDecoracao.java`; o roteiro novo; os docs 14 e 17. **Não toca:** o
`Estrada.java`, o `DevilsDenRuinas`, o cliente das Ruínas, o `DevilsDenDev` (os ganchos são do 1R), a `Sinalizacao`, o `Rodovias` (o sítio novo
usa o próprio cache, `AterrosSanitariosDoMundo.de(rodovias)`, como o `BasesDoMundo.de(rodovias)`), o Carros (só o contrato).

**Os nomes, os sais e os canais:** seção 9 (`SAL_COLETA` 1900 a 1919; `SAL_ATERRO_SANITARIO` 1920 a 1959; o `LixoNasRuas` usa o SAL de hoje,
canais 4 a 19).

**As frequências:**

| o quê | alvo | teto |
|---|---|---|
| o lixo da calçada (o de hoje mais o novo) | 5 a 6% das colunas de calçada (hoje 4,00%, ER §2) | 6%; nenhum lado de quarteirão acima de 10%; o preto ≤ 30% |
| o lixo na pista da cidade | ≤ 0,5% | 1%; nada na rodovia longe das cidades |
| a lixeira de casa | 35 a 45% das casas e sobrados | 55%; nenhuma rua de 6 casas ou mais com todas; nunca 4 seguidas |
| a caçamba | 1 para cada 4 a 6 prédios de comércio (~10 por 10 km de rua) | 1 por lado de quarteirão; 15 por 10 km |
| o aterro sanitário (regional: crítica, ponto 9) | a média por círculo de 5 km de 0,26 a 0,48 (a faixa do presídio), nos mundos 11 e 22 | λ ≤ 0,12 por caminhada de 10 km (o "até 1 por caminhada" da §11 com folga na amostra de 60) |

**As provas:** o `HashDeAntes` igual (as plantas e a sinalização das cidades não mudam); os sítios de antes (as pistas, as quedas, os
distritos, as bases e os presídios dos mundos 11 e 22) iguais com e sem os aterros; o `MilitaresTest`, o `RodoviasDeAntesTest` e o
`FrotaSemAQuedaTest` iguais (nada do Carros); no `LixoNasRuasTest`, as colunas dos montes de hoje idênticas (a digital das posições, tirada
no main) e só o tipo mudado, a cobertura, o preto e a cota; o `InterioresTest` igual (o lixo é de fora); no `AterrosSanitariosTest`, a
média por círculo, o λ por caminhada (a caminhada das sondas, copiada no 1R) e a reserva do terreno (crítica, ponto 9).

**As fotos:** `variacao-lixo.txt`, `mundo teste_var_lixo 20261003`: uma rua de vila com as lixeiras (os três modelos e os estados), uma rua de
comércio com as caçambas (na calçada, encostada, rolada), o lixo novo de perto (cada miúdo), a mesma rua de cima (a cota: nada de
saturação), o aterro de cima e de 3/4, a balança, os degraus, os drenos, a lagoa seca e a frente de trabalho.

**O corte (em ordem; só reduz, nunca tira o aterro nem as lixeiras e as caçambas: crítica, ponto 1):** o lixo novo da sarjeta e do meio da
pista, as três cores do saco, o cinturão e o estrago do aterro, as lagoas secas, a terceira lixeira.
**A estimativa:** 1,3 a 1,9 M (alvo 1,5), 4 a 5 h.

### 5.4 1E — a energia

**O escopo (o registro do pedido, item 3; entre aspas, o dono):** postes de iluminação nas rodovias, de metal nas grandes cidades e de
madeira nas pequenas, com fiação visível, e desgaste (caídos, tortos, quebrados, fios no chão, alguns sem fiação); torres de alta tensão e
subestações em cada cidade ("algumas podem não ter"); uma subestação própria dentro de cada planta industrial.

**O conteúdo, em ordem de prioridade (A a E é o núcleo; os desenhos do ERE §4):**
- **A. Os regimes da rodovia** (`RedeDaRodovia`, conta pura pelo trecho): ILUMINADA (o poste de metal de hoje, com o isolador; da primeira rua
  da metrópole até 500 a 1.400 dela), REDE DE MADEIRA (o poste de madeira de 7 a 8, a cruzeta de 3 blocos com 3 isoladores; da beira da vila
  até 300 a 900 dela e em 45% dos pedaços do meio), MADEIRA SEM FIO (15% do meio), VAZIA (40% do meio). O meio em pedaços de 400 a 1.200; um
  lado só por pedaço (padrão da pergunta 8); o passo de 36 no metal e de 72 na madeira (as estações pares do 36); o dado 31 de cada poste
  fica (o regime só muda os cortes); os estados por regime (ERE §4.1); a sequência derrubada (3 a 7 postes no chão com os fios na pista: 1 em
  12 pedaços com fio). As ruas e as avenidas não mudam.
- **B. Os fios** (`FichaDosFios`, `FiosBlockEntity`, `FiosRenderer`, no molde da cancela: `FichaDaCancela`, `CancelaBlockEntity`, `client/CancelaRenderer.java`):
  por vão, as pontas, a flecha (1,5 a 2,5% do vão), quantos fios e o estado de cada (esticado, partido pendurado, caído até o chão do
  poste caído, sumido); a fita de 24 pedaços como a guia do jogo (`RenderType.leash()`), `shouldRenderOffScreen` verdadeiro, `getViewDistance`
  128 nos postes e 256 nas torres (a API conferida em ERE §1.2). Cada torre desenha os dois meios-vãos (proposta: a outra ponta não some).
- **C. As subestações das cidades** (`SubestacoesDasCidades`; nível 5,5: lê o aterro): 85% das metrópoles, 60% das vilas (padrão da pergunta 5);
  na franja, como o presídio, do lado da rodovia que leva a linha; o desenho da subestação da indústria (`industria/Desenhos.java`, o lote
  SUBESTACAO) em variações (2 a 4 transformadores, 1 ou 2 pórticos, a casa de comando de um lado ou do outro, 1 ou 2 torres de chegada). A
  da vila **não é uma só** (crítica, ponto 11: em 60% das vilas são ~3 por caminhada de 10 km, o tamanho do posto, o repetidor nº 1): as 3
  formas da subestação da planta (E: a cabine, o pátio de alambrado, o H de dois postes) vezes o lado e o porte, **≥ 6 formas, nenhuma acima
  de 25%**; se a catraca da forma (§11) não fechar, a chance da vila desce para 30%.
- **D. As linhas de alta tensão ao longo da rodovia** (proposta, a simplificação da seção 1.1; padrão da pergunta 9): no trecho entre duas
  cidades com subestação (chance 0,8 se uma ponta é metrópole, 0,5 entre vilas), de um lado só, a 40 a 70 do eixo, terminando nas
  subestações da franja (nunca atravessa a cidade); as torres a cada 180 a 260, deslizando ±8, 16 ou 24 para fugir do que houver; a torre
  é a da indústria (um desenho por objeto real: a mesma função no lote SUBESTACAO e na linha), a autoportante e a de ancoragem nas pontas;
  os estados (inteira 85%, sem um braço 8%, partida 4% com o alto caído ao lado e os cabos no chão, só as pernas 3%); os vãos (os condutores
  e o para-raios 85%, sem cabo 10%, um condutor partido pendurado 5%); o pé fora das rodovias (≥ 24 do eixo), do corredor do trilho (≥ 30),
  dos sítios (aeroportos, pistas, quedas, distritos, bases, presídios, aterros), dos postos e das ruínas soltas.
- **E. A subestação de cada planta** (`industria/Desenhos.java`, a primeira peça do preenchimento): a cabine (45%), o pátio de alambrado (40%) ou o
  transformador no H de dois postes (15%), num canto sorteado de cada lote de metalúrgica, química e silos (padrão da pergunta 6); o lote
  SUBESTACAO de hoje fica a do distrito.
- **Se sobrar:** a linha do distrito (do lote SUBESTACAO até a torre ou a subestação mais perto, a até 1.500); o poste de madeira inclinado; o
  braço da luminária no poste de madeira perto da vila; o transformador de poste; a torre estaiada.
- **Fora:** os alimentadores (os postes do portão da subestação até a cidade), o estai e a travessia da pista na troca de regime.

**Os arquivos de que é dona:** Ruínas `estrada/PostesDeLuz.java`, `estrada/Estrada.java` (só o método `postes`), `estrada/JuntasDoPoste.java`, os novos
`estrada/RedeDaRodovia.java`, `estrada/FichaDosFios.java`, `bloco/PosteDeMadeira.java`, `bloco/Cruzeta.java`, `bloco/IsoladorDoPoste.java`, `bloco/FiosBlockEntity.java`,
`BlocosDaEnergia.java` (do esboço), `client/FiosRenderer.java`, `client/CamadasDaEnergia.java` (do esboço), o pacote `energia/` (dos esboços e os
novos `TorresDaLinha.java` e `DesenhosDaEnergia.java`), `industria/Desenhos.java`; só o bloco 1E do `Material` e do `ObrasDaIndustria`; lab novo
`gera_energia.py`; Carros `NoPoste.java` (o carro no poste de madeira; o `NoPoste.tipo` não muda); os testes `PostesDeLuzTest`,
`ConferenciaDasJuntasTest`, `JuntasDoPosteTest`, `PlantaDaIndustriaTest`, `PreviaDaIndustriaTest` e os novos `RedeDaRodoviaTest`, `SubestacoesTest`,
`LinhasTest`, `PreviaDaEnergiaTest`; no Carros `NoPosteTest` e as digitais da Frota e das peças do `RodoviasDeAntesTest` (crítica, ponto 6);
dev `IrNaEnergia.java` (do esboço),
`VitrineDosPostes.java`, `ComandosRuas.java`; o roteiro novo; os docs 08, 15 e 18. **Não toca:** o resto do `Estrada.java`, o `DevilsDenRuinas`, o
cliente das Ruínas, o `Rodovias`, o `IndustriasDoMundo` (da 1C), o `previa_blocos.py` (da 1L: a 1E usa `--modelo NOME` e as prévias Java).
Cuidado com os nomes: o `estrada/FioEsticado.java` é o greide do trilho, não fio elétrico; "torre" já é o `Predio.Tipo.TORRE` (por isso
`TorresDaLinha` e `ponta_da_torre`).

**Os nomes, os sais e os canais:** seção 9 (`SAL_SUBESTACAO` 1960 a 1979; `SAL_LINHA` 1980 a 1999; a `RedeDaRodovia` 2000 a 2019 pelo
`Povoados.dado` com a semente do trecho; Carros `0xCA77_0048L` a `0x004BL`).

**As frequências:**

| o quê | alvo | teto |
|---|---|---|
| o comprimento das rodovias com poste | 85 a 88% (hoje 100%) | — |
| os vãos entre dois postes de pé com fio esticado | 60 a 80% | 85%; fio esticado com uma ponta sem poste: nunca |
| o poste torto | — | 10% dos postes |
| a subestação das cidades | 85% das metrópoles, 60% das vilas; a da vila em ≥ 6 formas, nenhuma acima de 25% (crítica, ponto 11) | nunca 100%; a mesma forma ≤ 0,8 repetição por caminhada (a catraca da §11) |
| a rodovia com linha ao lado | 15 a 35% dos km | 45%; nunca as duas margens |
| a torre partida / o vão sem cabo | — | 15% / 30% |
| a subestação da planta | 100% dos lotes de planta; 3 formas | a forma mais comum ≤ 50% |

**As provas:** o `PostesDeLuzTest` (as ruas e as avenidas iguais) e a `ConferenciaDasJuntas`; o `RodoviasDeAntesTest` com a Frota nova e as
peças novas (as peças do teste saem dos carros da Frota), cada uma com a prova do limite (com a regra velha dos postes, as digitais velhas:
só os carros do `NoPoste`, os que saíram para eles e as peças deles mudaram); no merge da 1E, o conflito da `DIGITAL_DAS_PECAS` com a da 1V é
esperado e o integrador a refaz no main (crítica, ponto 6); o `MilitaresTest` igual (o
`NoPoste.tipo` intacto); o `HashDeAntes` igual, ou o protocolo de [[../expansao/LEIA]] ("O hash de antes") se a PARE da chegada mudar (o
limite: só a PARE perto de um poste); os sítios de antes iguais; o `PlantaDaIndustriaTest` com o limite (só o canto da subestação de cada
lote); o `RedeDaRodoviaTest` (as partes de cada regime, os vãos com fio, nenhum fio para um poste que falta, nenhum poste dentro de um
bloqueio, de um acampamento ou do acesso de um sítio); o `LinhasTest` (nenhuma torre dentro de um sítio, os aterros conferidos depois da
1L no main; os km com linha; nunca as duas margens); o custo impresso.

**As fotos:** `variacao-energia.txt`, `mundo teste_var_energia 20261003`: a rodovia perto de uma metrópole (o metal com fio, de dia e no fim
da tarde), perto de uma vila (a madeira com fio), o meio (a madeira sem fio, o pedaço vazio), os estados (o torto, o caído com o fio no chão,
o fio partido, a sequência derrubada), a subestação de uma metrópole e de uma vila, a linha de alta tensão ao longo da rodovia (de longe, de
perto, a torre partida), a subestação de uma planta.

**O corte (em ordem; só reduz: crítica, ponto 1):** as linhas que só ligam vilas (ficam as de metrópole), a torre partida, as subestações das
vilas de 60% para 30% (o dono é avisado). A terceira forma da subestação da planta não sai: a da vila usa as três (crítica, ponto 11).
**A estimativa:** 1,5 a 2,2 M (alvo 1,8), 4,5 a 6 h.

### 5.5 I1 — a integração da onda 1 (o integrador e, se precisar, um agente da costura)

1. **Os merges** na ordem 1C → 1L → 1V → 1E; antes de cada um, o main no ramo e o build no ramo.
2. **Depois de cada merge:** o build inteiro; os testes de tempo da lista da 2.3 que falharem, sozinhos com a máquina livre (crítica, ponto
   13); as digitais da seção 10 (a nova vai na mensagem do commit com o porquê); os JSON gerados pela regra 2.5.
3. **A costura** (as conferências que só valem com duas frentes no main):
   - nenhum veículo numa célula de lixeira ou de caçamba (o filtro da coleta da 1V com os pontos reais da 1L); o `FrotaSemAQuedaTest` e o
     `RodoviasDeAntesTest` não mudam por isso, porque leem o `Frota.daEstrada` direto (crítica, ponto 8);
   - o `NaColetaTest` com os pontos reais: o caminhão junto das caçambas;
   - as manchas da Carga viram lixo da decoração (a 1L lê a 1V): o `LixoNasRuasTest` conta os focos de mancha e nenhum objeto numa célula
     ocupada;
   - nenhuma torre nem subestação dentro de um aterro (a 1E lê a 1L);
   - nenhum poste dentro de um acampamento nem de uma parede de sacos (a 1E lê a 1C);
   - as três digitais do `RodoviasDeAntesTest` depois da 1V (as peças) e depois da 1E (a Frota e as peças: o conflito esperado da
     `DIGITAL_DAS_PECAS`, refeita no main com a prova da 1V e a da 1E; crítica, ponto 6).
4. **As fotos:** os quatro roteiros das frentes, um por vez, cada um no seu mundo novo, e o `variacao-onda1.txt` no `teste_var_onda1` (as
   cenas da integração: o caminhão junto da caçamba, a bagagem ao lado do carro com o lixo da decoração, uma rodovia com postes, fios e um
   acampamento, o aterro); conferir `[roteiro] criando o mundo` em cada log; as pranchas para o dono.
5. **Os docs de todos** (2.6), a memória (e o `python lab/backup_memoria.py`), o `t_docs`.
6. **O gasto de cada frente**, somado ao fim dela contra o teto (o topo da faixa; seção 12), e **o portão do orçamento** (crítica, ponto 14).

**A estimativa:** 0,2 a 0,5 M (alvo 0,3: o agente da costura e as conferências; o loop do integrador soma à parte), 3 a 5 h (as fotos
pesam no relógio, não nos tokens).

---

## 6. A onda 2

### 6.0 2R — a reserva da onda 2 (o integrador, minutos)

1. `cidade/Arquiteto.java:128`: o `desenhoCru` passa a público (uma palavra; o medidor lê o desenho sem o estrago).
2. As duas linhas no `DevilsDenDev.java` (`IrNoVidro`, `ComandosVariedade`) com as classes vazias.
3. O esboço de `docs/arquitetura/19-o-vidro.md` e a linha no `00-mapa.md`.
4. O commit; o hash no `LEIA.md` ("a base da onda 2"). Custo ~0,05 M.

### 6.1 2G — o vidro

**O escopo (o registro do pedido, item 4; entre aspas, o dono):** em vez de blocos inteiros, "gerar formas circulares/geométricas no ponto
exato do impacto — com níveis de quebra (um clique pode rachar pela metade, ou estourar de primeira com certa probabilidade)".

**O conteúdo (o corte do EVD, A6; os desenhos e a tabela do golpe em EVD A2 a A4):**
- a placa própria de 2 px `VidroQuebravel` (Ruínas), dois materiais (`vidraca`, `vidraca_fume`), cinco estágios (inteiro, trincado, furado,
  metade, estilhaçado), **os 9 pontos de dentro** (4, 8 e 12 px): 31 texturas por material, ~130 arquivos, por código (`lab/gera_vidro.py`);
- o golpe pelo `BlockBehaviour.attack` do 1.20.1 (o gancho do bloco de nota), o ponto refeito no servidor pela mira (`player.pick`), o
  `getDestroyProgress` em 0 (1 clique = 1 golpe; padrão da pergunta 12), a tabela do golpe (o comum estoura de primeira em 10% e some em média
  em 2,9 cliques; o fumê em 35% e 1,9), nada cai, o som e as partículas do vidro do jogo; o criativo quebra inteiro; o toque de seda colhe o
  inteiro;
- a geração na `Construcao` (a peça vira o estado pela vizinhança, como o comércio, `cidade/Construcao.java:259-262`): o Volume, o
  `HASH_DOS_DESENHOS` e a decoração não mudam; o quebrado de hoje vira trincado 30%, furado 25%, metade 25%, estilhaçado 20%; os outros 3
  escritores (a indústria, o metrô, o ponto de ônibus) pelo dado da posição;
- os 3 blocos de antes ficam registrados com as constantes renomeadas `*_DE_ANTES` e fora da geração (seção 1.1).
- **Fora:** a opção B (pergunta 11), a emenda das janelas de 1×2 e 2×2 (os 8 pontos de borda e de canto), a fileira de furos (pergunta
  13), os cacos no chão no golpe, o som próprio, a flecha, segurar o botão.

**Os arquivos de que é dona:** Ruínas `BlocosRuinas.java` (as linhas dos vidros), `cidade/Construcao.java` (`:259-262`, `:312-315`, `:361`),
`industria/ObrasDaIndustria.java` (só os casos `VIDRO` e `VIDRO_QUEBRADO`, `:215-216`), `estrada/ObrasDoMetro.java` (`:154-155`), `estrada/Mobiliario.java`
(`:254`), `client/DevilsDenRuinasClient.java` (`:24`), `lab/gera_texturas.py` (as 3 seções do vidro); os novos `bloco/VidroQuebravel.java`,
`cidade/QuebraDoVidro.java`, `cidade/VidroNaConstrucao.java`, `lab/gera_vidro.py`, os testes `QuebraDoVidroTest` e `VidroNaConstrucaoTest`; dev
`IrNoVidro.java` (do esboço: `/dd vidro ir`, `contar` e `golpe`, este para a foto de um golpe); o roteiro novo; o doc 19.

**Os sais e os canais:** `SAL_VIDRO` 2020 a 2039 (o dado da janela num `long`, nunca num `double[]`).

**As frequências:** a mistura inteiro, quebrado e vão de cada estado do prédio igual à de hoje (o Volume não muda); a forma mais comum
≤ 40% dos vidros quebrados de uma caminhada; nenhuma fachada com 6 ou mais vidros quebrados toda na mesma forma.

**As provas:** o `HASH_DOS_DESENHOS` (`QuedaNaMetropoleTest.java:129`) igual; as plantas e a sinalização das 5 cidades iguais; o `InterioresTest`
igual (a decoração lê a peça); o `QuebraDoVidroTest` (a tabela soma 1, a média de cliques ±0,2, o ponto mais perto) e o `VidroNaConstrucaoTest`
(o mesmo duas vezes, as frações por tipo de prédio, nenhum inteiro furado).

**As fotos:** `variacao-vidro.txt`, `mundo teste_var_vidro 20261003`: a casa, a loja, a torre com a pele de vidro e o ponto de ônibus; os cinco
estágios de perto; o golpe (o `/dd vidro golpe` antes e depois).

**O corte:** o fumê vira só o comum com a cor (um material de arte, dois registros).
**A estimativa:** 1,0 a 1,4 M (alvo 1,1), 3 a 4 h.

### 6.2 2D — a decoração, parte 2

**O escopo (o registro do pedido, itens 5 e 7; entre aspas, o dono):** "identificar itens complementares aos já existentes"; o exemplo do
escritório: impressora, notebook, papéis no chão ou empilhados nas mesas, a cadeira do chefe diferente da dos funcionários; o mesmo
raciocínio vale para todos os ambientes. E, da integração, a folha de papel na mesa e no chão.

**O conteúdo (o corte do EVD, C3; os itens e os ambientes em EVD B3 e B4):**
- **as quatro capacidades** de colocação num pós-passe com o sal próprio (os cômodos aprovados não mudam): VAR (a variante desenhada no
  móvel: `bloco/BlocoMovelComVariante.java`), CIMA (o de parede acima do móvel baixo), TETO (o bloco debaixo do teto) e EMP (o empréstimo de um
  bloco das Ruínas ou dos Carros);
- **os 15 blocos de prioridade A**, na ordem da seção 9.2: a cadeira de diretor, a cadeira fixa, o arquivo revirado, os papéis espalhados,
  o relógio de parede (a mesma arte do mostrador do `Relogio` da estação das Ruínas, uma face só), o extintor, a TV no suporte, o espelho do
  banheiro, o botijão de gás, o tanque de lavar, o colchão no chão, o buffet, a maca, a cadeira em longarina e os livros caídos;
- **as variantes A:** a mesa de escritório (o notebook no lugar do monitor, os papéis empilhados com as pastas, a impressora de mesa, o
  telefone, a vazia; o monitor de hoje fica em ~55% das mesas), a cadeira giratória em 3 cores, o balcão (a estufa de salgados, o baleiro, os
  papéis e o telefone da recepção), a mesa de bar (as garrafas e os copos);
- **os empréstimos A:** a luminária de teto do metrô (`BlocosDoMetro.java:47`), o varal e a mala (a dos Carros);
- **as caras novas:** a DIRETORIA (a sala de uma mesa só do escritório, a delegacia e a agência: a cadeira e a mesa do chefe) e a ÁREA DE
  SERVIÇO (o tanque, a máquina de lavar, o varal, o cesto de roupa);
- **3 cenas raras** (crítica, ponto 12: a meta de cada uma em λ por caminhada de 10 km, ≤ 0,5 na vista de 64 do medidor, e a chance por
  cômodo sai dessa conta): a sala saqueada (a 4% dos cômodos de 16+ seriam ~2 por 10 km só nos escritórios, que são 118 por 10 km, ER §3; o
  ponto de partida passa a ~0,5%), o teto caído (metade dos buracos do teto) e a última rodada (5% dos bares); no máximo uma cena por prédio.
- **Se sobrar:** os blocos de prioridade B (EVD B3), as roupas no chão também nas manchas BAGAGEM da Carga, os cacos dentro da vitrine
  estilhaçada (depende do 2G no main: a I2 costura).
- **Fora:** a prioridade C, o berço (pergunta 14), o orelhão (pergunta 15), as outras 9 cenas.

**Os arquivos de que é dona:** decoração `Mobilia.java` (no fim, depois dos 6 da 1L), `Ambiente.java` (no fim), `Interiores.java`, `Comodos.java`,
`Mobiliar.java`, `BlocosDaDecoracao.java`, o novo `bloco/BlocoMovelComVariante.java`, o cliente da decoração; lab `gera_decoracao.py`,
`gera_texturas_decoracao.py`, `previa_blocos.py`; os testes `InterioresTest`, `BlocosDaDecoracaoTest`, `PreviaDosInterioresTest`; dev
`IrNaDecoracao.java`; o roteiro novo; o doc 14. **Não toca:** as Ruínas e o Carros (os emprestados são lidos, não mudados).

**Os sais:** `Interiores.SAL_PARTE_2` e `Interiores.SAL_CENAS` (9.4).

**As frequências:** cada item novo em 20 a 60% dos cômodos do ambiente dele; nenhum acima de 80%, salvo os que definem o ambiente (o
espelho no banheiro, o tanque na área de serviço); a cadeira do chefe uma por escritório, em 40 a 70% deles; cada cena entre a metade e o
dobro do alvo, e o alvo de cada cena rara ≤ 0,5 por caminhada (crítica, ponto 12); as raríssimas com teto por cidade. **A complementaridade:** cada item novo só nos ambientes da lista dele (a coluna "onde"
de EVD B3); o teste reprova o item fora.

**As provas:** os cômodos de hoje iguais antes do pós-passe (a digital dos móveis postos pelas receitas de hoje em 200 prédios de cada tipo,
tirada no main antes da frente); as taxas de hoje do `InterioresTest` iguais; as taxas novas nas faixas; o `BlocosDaDecoracaoTest` com os
arquivos de cada entrada nova.

**As fotos:** `variacao-decoracao2.txt`, `mundo teste_var_decoracao2 20261003`: a diretoria, o escritório (o notebook, os papéis, a
impressora), o banheiro com o espelho, a cozinha com o botijão, a área de serviço, a recepção do hospital com a longarina e a maca, o
restaurante com o buffet, a sala saqueada, o teto caído, a última rodada; a vitrine dos móveis.

**O corte (em ordem):** de 3 cenas para 1 (a sala saqueada), de 15 blocos A para 10 (saem o buffet, a maca, a TV, o colchão e o tanque com a
área de serviço).
**A estimativa:** 1,2 a 1,7 M (alvo 1,4), 3,5 a 4,5 h.

### 6.3 2P — o pente fino e o medidor

**O escopo (o registro do pedido, item 8, e o objetivo mestre; entre aspas, o dono):** a "operação de pente fino" e a autoauditoria; cobrir
tudo: estruturas, ruas, povoados, a decoração (partes 1 e 2) e os veículos. A 2P corrige os maiores repetidores pela razão nota ÷ custo de
ER §4 e constrói o medidor; a auditoria ("As ocorrências raras precisam permanecer raras e a decoração deve ser complementar ao ambiente")
é a 2A.

**O conteúdo, em ordem de prioridade:**
- **A. O medidor** (ER §5): o pacote `com.devilsden.dev.variedade` (`Caminhadas`, `Assinaturas`, `Fonte`, `Fontes`, `Medicao`, `Relatorio`), o
  `ComandosVariedade` (`/dd variedade [caminhadas] [km]`, `/dd variedade circulo [raio]`) e o `VariedadeTest`, portados das três sondas (as
  cópias do 1R, `sondas/*.java.txt`); o `testImplementation` da saída de teste das Ruínas, do Carros e da decoração no `mods/dev/build.gradle`; os limites
  duros e as faixas de hoje (seção 11). O teste roda no build com a amostra pequena (10 caminhadas por mundo, proposta) e cheio com
  `-Dvariedade=cheia` (60 caminhadas e os 578 círculos, ~2,5 min, ER §8).
- **B. O posto:** de 4 para 8 arranjos ou mais (a cobertura de lado, a loja na frente, duas coberturas, o de caminhoneiro com o pátio, o
  pequeno de uma bomba...; ER §8), sem mudar onde ele nasce. Hoje o mesmo arranjo aparece 2,23 vezes por caminhada (ER §5).
- **C. O kit da vila:** a ordem e as chances sorteadas por vila (uma "vocação": a da estrada, a da igreja, a da feira, a da escola), nenhuma
  vila com o kit da vizinha; a igreja, o mercado e a escola continuam comuns (±15 pontos dos 78, 84 e 76% de hoje). Hoje o mesmo kit 1,13
  vez por caminhada.
- **Se sobrar:** as cenas da estrada (o batido no poste com 4 composições ou mais, a fila nas duas faixas: Carros `NoPoste` e `Frota`, sais
  `0xCA77_004CL` a `0x004FL`); a oficina, o galpão e a lojinha com 2 a 3 corpos (`PrediosDoComercio.java:275`, `Estabelecimentos.java:143` e `:1195`).
- **Fora:** as torres e os edifícios (a queda na metrópole lê o desenho cru deles: o mais caro), os estabelecimentos grandes, a grade da
  vila.

**Os arquivos de que é dona:** dev `variedade/*`, `ComandosVariedade.java` (do esboço), `VariedadeTest`, `mods/dev/build.gradle`; Ruínas
`cidade/Estabelecimentos.java` (o posto, `:261-390`), `cidade/PlantaDaVila.java` (`:311-343`), os testes `PlantaDaVilaTest` e as digitais das vilas e dos
desenhos em `QuedaNaMetropoleTest.java:125-129` (só se mudarem, com a prova); (se sobrar) Carros `NoPoste.java`, `Frota.java`,
`RodoviasDeAntesTest`, `PrediosDoComercio.java`; o roteiro novo; os docs 08 e 05. **A regra:** nenhuma `Peca` nem bloco novo (a 2G está na
`Construcao` e no `BlocosRuinas`).

**Os sais e os canais:** `SAL_ARRANJO_DO_POSTO` 2040 a 2059; `SAL_VOCACAO` 2060 a 2079; 2080 a 2099 de reserva (9.4).

**As metas (as catracas da 2A):** a repetição do arranjo do posto ≤ 0,8 por caminhada; a do kit da vila ≤ 0,4; (se sobrar) as silhuetas da
oficina, do galpão e da loja ≤ 30, 35 e 30%.

**As provas:** as plantas das vilas mudam só no kit: as ruas, os quarteirões e as casas iguais (a prova do limite; a digital nova das 2 vilas
com o porquê); o `HASH_DOS_DESENHOS` muda também, porque os 300 desenhos levam 30 prédios de cada uma das 2 vilas
(`HashDeAntes.java:257-265`), com a prova de que só os prédios do kit mudaram (crítica, ponto 5); o posto muda só no desenho dele; os sítios
iguais; o resto das digitais igual.

**As fotos:** `variacao-pente-fino.txt`, `mundo teste_var_pente_fino 20261003`: oito postos de arranjos diferentes, três vilas de vocações
diferentes, de cima e da entrada.

**O corte:** o kit da vila sai (fica o posto e o medidor).
**A estimativa:** 0,9 a 1,3 M (alvo 1,0), 3 a 4 h.

### 6.4 2A — a autoauditoria (depois dos merges da 2G, da 2D e da 2P)

1. **As fontes** das famílias novas (os oito nomes de 9.6), lendo as APIs públicas das frentes (seção 8).
2. **O `VariedadeTest` cheio** (60 caminhadas de 10 km e 578 círculos nos mundos 11 e 22) com os limites da seção 11; as catracas com os
   números medidos agora (quem melhorou aperta o número no mesmo commit); o orçamento de saturação.
3. **A complementaridade:** a matriz item × ambiente da decoração (partes 1 e 2), os focos de lixo só perto de lixeira, caçamba ou mancha, o
   caminhão só em rua de cidade, nenhuma rara perto de outra da mesma família.
4. **Um desenho por objeto real:** a lista dos objetos com mais de um desenho (o pneu nos três mods, o tambor das Ruínas e o da decoração, a
   banca da feira e a de caixotes, a lixeira de poste e o lixo do acampamento) e se as artes leem iguais (a prancha dos pares).
5. **O `SaisTest`** (dev): nenhum sal novo repetido; os quatro repetidos de hoje (`0xCA77_0020`, `0x0021`, `0x0022`, `0x0030`: EV §3) numa lista
   de exceções com o porquê (trocá-los mudaria os mundos).
6. **O relatório** `docs/design/estudos/variacao/auditoria.md`: o que passou, o que falhou, o que foi consertado (até 0,2 M de consertos
   pequenos) e o que fica para o dono.

**A estimativa:** 0,4 a 0,6 M (alvo 0,5), 1,5 a 2 h.

### 6.5 I2 — a integração da onda 2

Os merges 2G → 2D → 2P, a 2A, o build, os testes de tempo da lista da 2.3 sozinhos (crítica, ponto 13), as digitais; a costura (os cacos na vitrine estilhaçada, se a 2D
fizer); as fotos dos três roteiros e o `variacao-onda2.txt` no `teste_var_onda2` (proposta: a volta final de 10 km por rodovia e rua, uma foto
por km); as pranchas; os docs; a memória. **A estimativa:** 0,1 a 0,4 M (alvo 0,2: o agente da costura; o loop
do integrador à parte), 2 a 4 h.

---

## 7. O mapa de conflitos

### 7.1 Onda 1: arquivo × frente (depois do 1R)

Legenda: **E** edita; **R** só lê; **—** não toca. Nenhum arquivo tem dois **E** na mesma onda, salvo as três exceções marcadas.

| arquivo | 1R | 1C | 1V | 1L | 1E | I1 |
|---|---|---|---|---|---|---|
| Ruínas `estrada/Estrada.java` | os 3 ganchos | — | — | — | E (só o `postes`) | — |
| Ruínas `DevilsDenRuinas.java`, `client/DevilsDenRuinasClient.java` | as linhas | — | — | — | — | — |
| Ruínas `industria/Material.java` e `industria/ObrasDaIndustria.java` | as 7 entradas e os 7 casos | — | — | E (o bloco 1L) | E (o bloco 1E) | confere o merge |
| Ruínas `industria/Desenhos.java` | — | — | — | — | E | — |
| Ruínas `industria/IndustriasDoMundo.java` | — | E (o double) | — | R | R | — |
| Ruínas `militar/*` (bloqueios, acampamento, bases) | — | E | — | R | R | — |
| Ruínas `estrada/PostesDeLuz.java`, `JuntasDoPoste.java` | — | — | — | — | E | — |
| Ruínas `estrada/Sinalizacao.java`, `estrada/Rodovias.java`, `cidade/Arquiteto.java` | — | — | — | R | R | — |
| Ruínas `cidade/PontosDeColeta.java`, `estrada/ColetaNoChunk.java`, `BlocosDaColeta.java`, `residuos/*`, `BlocosDoAterroSanitario.java`, `client/CamadasDoLixo.java` | esboços | — | R (contrato) | E | R (contrato) | — |
| Ruínas `energia/*`, `BlocosDaEnergia.java`, `client/CamadasDaEnergia.java`, `client/FiosRenderer.java` | esboços | — | — | — | E | — |
| Carros `TipoDeCarro`, `JuntoDosCarros`, `Estacionar`, `Pinturas`, `NaOficina`, `CenasDosAvioes`, `DevilsDenCarros`, `BlocosCarros` | — | — | E | — | — | — |
| Carros `Frota` | — | — | — (o filtro da coleta mora no `Estacionar`: crítica, ponto 8) | — | — | — |
| Carros `Carga.java` | esboço | — | E | R (contrato) | — | — |
| Carros `NoPoste.java` | — | — | — | — | E | — |
| Carros testes `MilitaresTest`, `TrensTest`, `JuntoDosCarrosTest`, `CarrosTest`, `NaOficinaTest`, `AvioesDeAntesTest`, `QuedasTest` (só a `HASH_DOS_PLANOS_DE_ANTES`: crítica, ponto 5) | — | — | E | — | — | — |
| Carros `RodoviasDeAntesTest` | divide em 3 | — | E (as peças) | — | E (a Frota e as peças: crítica, ponto 6) | refaz a das peças no merge da 1E; as digitais finais |
| Carros `NoPosteTest` | — | — | — | — | E | — |
| Carros `FrotaSemAQuedaTest` | — | — | — (igual) | — | — | — (igual também na costura: crítica, ponto 8) |
| decoração `LixoNasRuas`, `Mobiliar`, `Mobilia`, `BlocosDaDecoracao`, o cliente (o `Interiores` ninguém edita na onda 1: crítica, ponto 5) | — | — | — | E | — | — |
| `lab/gera_texturas.py` | — | E (só o pneu) | — | — | — | — |
| `lab/gera_carros.py`, `tipos_java.py`, `amassados.py`, `lab/veiculos/*`, `previa_carros.py` | — | — | E | — | — | — |
| `lab/gera_decoracao.py`, `gera_texturas_decoracao.py`, `previa_blocos.py` | — | — | — | E | — | — |
| `lab/gera_coleta.py`, `gera_aterro_sanitario.py` (novos) | — | — | — | E | — | — |
| `lab/gera_energia.py` (novo) | — | — | — | — | E | — |
| os JSON gerados das Ruínas (`lang/*.json`, as tags de ferramenta) | — | — | — | E (gerador) | E (gerador) | regera (2.5) |
| dev `DevilsDenDev.java` | as linhas | — | — | — | — | — |
| dev `IrNasPecas.java`, `ComandosCarros.java` | — | — | E | — | — | — |
| dev `IrNaDecoracao.java`, `IrNaColeta.java`, `IrNoAterroSanitario.java` | esboços | — | — | E | — | — |
| dev `IrNaEnergia.java`, `VitrineDosPostes.java`, `ComandosRuas.java` | esboço | — | — | — | E | — |
| dev `IrNaBase.java` | — | E (se faltar câmera) | — | — | — | — |
| `mods/dev/roteiros/variacao-*.txt` | — | o seu | o seu | o seu | o seu | `variacao-onda1.txt` |
| docs: a tabela 2.6 | 00-mapa, 17 e 18 (esboços) | 16, a lição | 09, 13 | 14, 17 | 08, 15, 18 | 00-mapa, 02, 05, o índice, a memória |

**As três exceções:** o `Material` e o `ObrasDaIndustria` têm dois editores (1L e 1E), e as constantes do `RodoviasDeAntesTest` outros dois
(1V e 1E); cada um mexe só no seu bloco reservado pelo 1R, separado do outro por pelo menos 3 linhas sem mudança: o git junta os ramos sem
conflito; o integrador confere no merge. Menos uma constante (crítica, ponto 6): a `DIGITAL_DAS_PECAS` muda nas duas (a 1V pelas peças; a
1E porque as peças saem dos carros da Frota), então o merge da 1E tem conflito nela, esperado, e o integrador a refaz no main com as duas
provas. Os JSON gerados seguem a regra 2.5; as texturas e os modelos, o prefixo da família (2.5; crítica, ponto 7).

### 7.2 Onda 2: arquivo × frente (depois do 2R)

| arquivo | 2R | 2G | 2D | 2P | 2A | I2 |
|---|---|---|---|---|---|---|
| Ruínas `cidade/Arquiteto.java` | o `desenhoCru` público | — | — | R | R | — |
| Ruínas `BlocosRuinas.java`, `cidade/Construcao.java`, `estrada/ObrasDoMetro.java`, `estrada/Mobiliario.java`, `client/DevilsDenRuinasClient.java` | — | E | — | — | — | — |
| Ruínas `industria/ObrasDaIndustria.java` | — | E (só o vidro) | — | — | — | — |
| Ruínas `cidade/Estabelecimentos.java`, `cidade/PlantaDaVila.java`, `PrediosDoComercio.java` (se sobrar) | — | — | — | E | — | — |
| Ruínas `QuedaNaMetropoleTest` (as digitais das vilas e dos desenhos) | — | — (igual) | — | E | — | — |
| `lab/gera_texturas.py` | — | E (o vidro) | — | — | — | — |
| `lab/gera_vidro.py` (novo) | — | E | — | — | — | — |
| decoração (tudo), `lab/gera_decoracao.py`, `gera_texturas_decoracao.py`, `previa_blocos.py` | — | — | E | — | R | — |
| Carros `NoPoste.java`, `Frota.java`, `RodoviasDeAntesTest` (se sobrar) | — | — | — | E | — | — |
| dev `DevilsDenDev.java` | as linhas | — | — | — | — | — |
| dev `IrNoVidro.java` | esboço | E | — | — | — | — |
| dev `IrNaDecoracao.java` | — | — | E | — | — | — |
| dev `variedade/*`, `ComandosVariedade.java`, `VariedadeTest`, `mods/dev/build.gradle` | esboço do comando | — | — | E | E (as fontes, as catracas) depois do merge da 2P | — |
| dev `SaisTest` (novo) | — | — | — | — | E | — |
| docs | 00-mapa, 19 (esboço) | 19 | 14 | 08, 05 (o medidor) | `auditoria.md` | 00-mapa, 02, 05 (os roteiros), a memória |

### 7.3 Os ativos compartilhados: um dono, e quem consome espera o merge

| ativo | dono (onda) | quem consome | quando |
|---|---|---|---|
| a arte comum do pneu (a especificação 9.7) | a especificação neste plano; cada mod desenha no seu gerador: 1C (as Ruínas), 1L (a decoração), 1V (o Carros) | a 2A confere que os cinco desenhos leem igual | onda 2 |
| `CACOS_DE_VIDRO`, `SACOLA_RASGADA`, `JORNAL_NO_CHAO`, `GARRAFA_PET`, `GARRAFAS_DE_VIDRO`, `LATAS_AMASSADAS` (decoração) | 1L | 1L nos focos das manchas; 2D (o lixo de dentro; os cacos na vitrine, se sobrar) | I1; onda 2 |
| a MALA (`BlocoMiudo`, Carros, `BlocosCarros.java:31`) | 1V | 2D (o empréstimo) | onda 2 |
| o TAMBOR, o PALLET, o VARAL, o CATRE, a MESA_DOBRAVEL, os GALOES, a CAIXA_MILITAR, o CONE, o CAVALETE (Ruínas, existem) | ninguém muda os blocos (a 1C mexe no desenho do acampamento, não neles) | 1V (a carga), 2D (o empréstimo) | — |
| a `LUMINARIA_DE_TETO` do metrô (Ruínas, existe) | ninguém muda | 2D (o empréstimo) | onda 2 |
| o mostrador do `Relogio` da estação (Ruínas, existe) | ninguém muda | 2D (o relógio de parede usa a mesma arte) | onda 2 |
| o motor (a arte do `MOTOR_NO_CAVALETE` da decoração) | decoração (ninguém muda) | 1V (a `PECA_MOTOR` copia a arte no gerador dela) | onda 1 |
| `PontosDeColeta` (o plano das lixeiras e caçambas) | 1L | 1V (o `NaColeta` e o desvio da Frota), 1L (os focos) | a costura da I1 |
| `AterrosSanitariosDoMundo` | 1L | 1E (as torres desviam), 1V (o `NoAterroSanitario`, se sobrar) | a costura da I1 |
| `Carga` (as manchas) | 1V | 1L (os focos); 2D (as roupas, se sobrar) | a costura da I1; onda 2 |
| `BloqueiosMilitares` e `Acampamento` (as reservas) | 1C | 1E (os postes desviam) | a costura da I1 |
| a torre de transmissão (o desenho) | 1E (`Desenhos`; a mesma no lote SUBESTACAO e na linha) | — | — |
| o `FiosRenderer` | 1E | — | — |
| `VidroNaConstrucao` (o estágio, conta pura) | 2G | 2D (se sobrar), 2A (a fonte) | I2 |
| o medidor (`variedade.Fonte`) | 2P | 2A | depois dos merges da onda 2 |

---

## 8. Os contratos de integração (quem expõe e quem chama)

As assinaturas são do 1R (os esboços) e não mudam sem o integrador; a frente dona pode acrescentar, nunca trocar. Tudo é conta pura,
o mesmo em qualquer ordem dos chunks.

1. **`com.devilsden.ruinas.cidade.PontosDeColeta`** (dona 1L). Chamam: o `NaColeta` e o filtro da coleta do `Estacionar` (1V; não a `Frota`:
   crítica, ponto 8), o `LixoNasRuas` (1L), o dev.
   ```java
   public enum Tipo { LIXEIRA, CACAMBA }
   public record Ponto(int x, int z, int y, Tipo tipo, int modelo, int estado, int rumo, boolean naPista) {}
   /** Os pontos de coleta cujo bloco cai no retângulo (y: o topo da calçada ou da pista pela conta). */
   public static List<Ponto> perto(Rodovias rodovias, int x0, int z0, int x1, int z1)
   ```
2. **`com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo`** (dona 1L). Chamam: a 1E (`ocupa`), a 1V (`lugaresDoCaminhao`), a decoração
   (`frentesDeTrabalho`), o `TerrenoReservado` (`reservado`), o dev.
   ```java
   public static AterrosSanitariosDoMundo de(Rodovias rodovias)
   public boolean ocupa(int x0, int z0, int x1, int z1)        // o aterro, o acesso e a folga
   public boolean reservado(int x0, int z0, int x1, int z1)
   public enum Cena { RAMPA, PLATAFORMA, TOMBADO }
   public record LugarDoCaminhao(double x, double z, int y, float rumo, Cena cena) {}
   public List<LugarDoCaminhao> lugaresDoCaminhao(int x0, int z0, int x1, int z1)
   public List<int[]> frentesDeTrabalho(int x0, int z0, int x1, int z1)  // {x0, z0, x1, z1, y}
   ```
3. **`com.devilsden.carros.Carga`** (dona 1V). Chamam: o `LixoNasRuas` ou o `Mobiliar` (1L; a 2D se sobrar), o dev.
   ```java
   public enum Tipo { BAGAGEM, MUDANCA, MERCADORIA, LIXO }
   public record Mancha(double x, double z, double raio, Tipo tipo, long semente, List<int[]> ocupadas) {}
   /** As manchas cujo círculo encosta no chunk, de qualquer veículo (também do chunk vizinho); 'ocupadas': as células que o Carros enche. */
   public static List<Mancha> manchasPerto(Rodovias rodovias, int x0, int z0, QuedasNaMetropole.NoChunk metropole)
   ```
   (O mesmo jeito do `Estacionar.veiculosDoChunk(rodovias, x0, z0, queda)`, que a decoração já chama em `Mobiliar.java:411`.)
4. **`com.devilsden.ruinas.energia.SubestacoesDoMundo` e `LinhasDoMundo`** (dona 1E): `de(Rodovias)`, `ocupa(...)`, `reservado(...)`, e para o dev e
   o medidor `subestacoes(x0, z0, x1, z1)` e `torres(x0, z0, x1, z1)`.
5. **`com.devilsden.ruinas.estrada.PostesDeLuz`** (dona 1E): o `doTrecho` e o `perto` de hoje mantêm a assinatura (leem a `Sinalizacao`, o
   `NoPoste`, o `NaCalcada`, a queda); novo `regime(Trecho t, double estacao)`.
6. **`com.devilsden.carros.Variacoes`** (dona 1V): `aplicar(List<Carro>)`, chamado no fim do `Estacionar.veiculosDoChunk` (a decoração passa a ver
   os carros já decorados pelo mesmo método de hoje); `rotulo(Carro)` (o nome da variação ou `null`) para o `IrNasPecas` e o medidor.
7. **`com.devilsden.ruinas.cidade.VidroNaConstrucao`** (dona 2G): o estágio de uma peça de vidro, público e conta pura (a 2D se sobrar; a 2A).
8. **`com.devilsden.dev.variedade.Fonte`** (dona 2P): `String nome()` e `List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1)`, com
   `record Coisa(String familia, double x, double z, String rotulo, long assinatura)`; a 2A escreve as oito fontes.

---

## 9. O registro único: nomes, enums, sais, canais, comandos e mundos

### 9.1 Os blocos novos (o id, sem acento)

| frente | namespace | os ids (os do corte entre parênteses: reservados, não feitos agora) |
|---|---|---|
| 1L | `devilsden_ruinas` | `lixeira_suspensa`, `lixeira_de_grade`, `lixeira_com_tampa`, `cacamba_de_lixo`, `lixo_compactado`, `manta_de_pead`, `lodo_seco`, `tampa_de_dreno` (`lixeira_de_muro`, `cacamba_de_lixo_metalica`, `fardo_de_reciclavel`) |
| 1L | `devilsden_decoracao` | `sacola_rasgada`, `jornal_no_chao`, `garrafa_pet`, `garrafas_de_vidro`, `latas_amassadas`, `cacos_de_vidro` (os `_na_laje` de cada um) |
| 1E | `devilsden_ruinas` | `poste_de_madeira` e os ids com esse prefixo que as partes pedirem, `cruzeta`, `isolador_do_poste`, `viga_diagonal`, `ponta_da_torre`, `placa_da_torre`; o block entity `fios` (`braco_da_luminaria`, `transformador_de_poste`) |
| 1V | `devilsden_carros` | nenhum bloco novo (os tipos são veículos; a mala é o `BlocoMiudo` de hoje) |
| 2G | `devilsden_ruinas` | `vidraca`, `vidraca_fume` |
| 2D | `devilsden_decoracao` | os 15 da 9.2 em minúsculas; os outros 47 de EVD B3 reservados (com `TANQUE_DE_LAVAR` no lugar de `TANQUE`: "tanque" já é o tanque da indústria) |

Nenhum colide com os ids de hoje (conferido em 16/10/2026: as Ruínas têm `poste`, `poste_caido`, `poste_torto`, `viga_de_metal` e os três vidros;
a decoração, `garrafas_quebradas`, `lixeira_de_poste`, `tambor`).

**Os arquivos que os geradores escrevem** (crítica, ponto 7): o do bloco pelo id desta tabela; o de material (as texturas e os modelos de
apoio) com o prefixo da família (`coleta_`, `aterro_`, `energia_`, `vidraca_`); nenhum arquivo que já existe no main é reescrito.

### 9.2 Os enums: um dono por enum, as entradas na ordem

| enum | dono | onde e em que ordem |
|---|---|---|
| `TipoDeCarro` (Carros) | 1V | depois de `PECA_PNEUS_EMPILHADOS` (antes do `JIPE`: `JuntoDosCarrosTest.java:425`): `PECA_FRENTE_DE_CARRO`, `PECA_MOTOR`, `PECA_RADIADOR`, `PECA_ENGRENAGENS`, `PECA_METADE_DIANTEIRA`, `PECA_METADE_TRASEIRA`; no fim, depois do `CACA`: `CAMINHAO_DE_LIXO`. O `TrensTest.java:144-146` e o `MilitaresTest.java:56` exigem hoje os militares no fim e o `CACA` como o último: a 1V muda as duas regras para "depois do `CACA`, só os tipos da atualização de variação, nesta ordem", sem mexer no resto das duas asserções (crítica, ponto 2). O tipo é salvo pelo nome (`CarroBlockEntity.java:98`, `:143`): as peças antes do `JIPE` não estragam os saves |
| os acessórios (`extras`, por tipo) | 1V | HATCH, SEDA, VAN, PICAPE_DUPLA: `teto_bagageiro`, `teto_bicicleta`, `teto_bicicleta_b`, `teto_lona`, `teto_malas_a`, `teto_malas_b` (e, reservados, `traseira_bicicleta`, `traseira_bicicleta_b`, `traseira_engate`); PICAPE: `cacamba_cintas`, `cacamba_moto`, `cacamba_moto_tombada`; MOTO: `entrega`; CAMINHAO_DE_LIXO: `basculador`, `espelhos`, `giroflex`, `quebra_sol`, `sacos`. Os nomes vêm depois dos de hoje de cada tipo (o bit é a ordem alfabética, `lab/tipos_java.py:108`) e com a chance 0 na ficha; o laço do `Pinturas.de` tira o dado só dos acessórios de antes (crítica, ponto 3) |
| `Material` (Ruínas) | o 1R põe; a 1L e a 1E mexem só no seu bloco; a 2G só troca o bloco do `VIDRO` e do `VIDRO_QUEBRADO` | no fim: `LIXO_COMPACTADO`, `MANTA`, `LODO_SECO`, `FARDO`, `TAMPA_DE_DRENO`; depois `VIGA_DIAGONAL`, `PONTA_DA_TORRE` |
| `PostesDeLuz.Estado` e as partes do poste (Ruínas) | 1E | no fim: `TORTO`, `INCLINADO`, `SEM_CRUZETA`; as partes novas no fim do enum delas |
| `Mobilia` (decoração) | 1L na onda 1; 2D na onda 2 | 1L, no fim: `SACOLA_RASGADA`, `JORNAL_NO_CHAO`, `GARRAFA_PET`, `GARRAFAS_DE_VIDRO`, `LATAS_AMASSADAS`, `CACOS_DE_VIDRO`. 2D, depois desses: `CADEIRA_DE_DIRETOR`, `CADEIRA_FIXA`, `ARQUIVO_REVIRADO`, `PAPEIS_ESPALHADOS`, `RELOGIO_DE_PAREDE`, `EXTINTOR`, `TV_NO_SUPORTE`, `ESPELHO_DE_BANHEIRO`, `BOTIJAO_DE_GAS`, `TANQUE_DE_LAVAR`, `COLCHAO_NO_CHAO`, `BUFFET`, `MACA`, `CADEIRA_EM_LONGARINA`, `LIVROS_CAIDOS`; os de prioridade B e C, se entrarem, na ordem de EVD B3 |
| `Ambiente` (decoração) | 2D | no fim: `DIRETORIA`, `AREA_DE_SERVICO`; reservados: `SALA_DE_REUNIAO`, `CONSULTORIO`, `CENTRO_CIRURGICO`, `ESPERA`, `ALOJAMENTO`, `ADMINISTRACAO`, `REVISTA`, `PARLATORIO` |
| `Peca`, `Predio.Tipo` (Ruínas) | ninguém | nenhuma entrada nesta atualização (os sítios novos são obras, não prédios). Se for preciso, pede-se ao integrador, e a linha do `Ambiente.POR_NOME` (`Ambiente.java:102`) vai no mesmo commit (o `InterioresTest.java:428` reprova o tipo sem linha) |
| `Carga.Tipo`, `PontosDeColeta.Tipo`, o estágio do `VidroQuebravel` | o dono da classe | novos |
| `Estabelecimentos.Arranjo` (Ruínas) | 2P | novo (registrado na integração da onda 2, 17/10/2026): `CLASSICO`, `DE_LADO`, `LOJA_NA_FRENTE`, `DUAS_COBERTURAS`, `CAMINHONEIRO`, `PEQUENO`, `INTEGRADO`, `SOBRADO`; o `CLASSICO` é o desenho de antes, sorteio a sorteio, e o `naRegraDeAntes` (só as provas) põe todo posto nele |
| `Interiores.Emprestimo`, `Interiores.Cena` (decoração) | 2D | novos (registrados na integração da onda 2): `LUMINARIA_DE_TETO`, `VARAL`, `MALA`; `SALA_SAQUEADA` (a única cena do corte 2) |

### 9.3 As classes e os pacotes novos

- **1L:** Ruínas `cidade/PontosDeColeta`, `estrada/ColetaNoChunk`, `BlocosDaColeta`, `bloco/Lixeira`, `bloco/Cacamba`, o pacote `residuos`
  (`AterrosSanitarios`, `AterrosSanitariosDoMundo`, `PlantaDoAterroSanitario`, `ObrasDoAterroSanitario`, `DesenhosDoAterroSanitario`), `BlocosDoAterroSanitario`,
  `client/CamadasDoLixo`; testes `PontosDeColetaTest`, `AterrosSanitariosTest`, `PlantaDoAterroSanitarioTest`, `PreviaDoAterroSanitarioTest`; dev
  `IrNaColeta`, `IrNoAterroSanitario`; lab `gera_coleta.py`, `gera_aterro_sanitario.py`. "Aterro" sozinho já é o aterro da estrada (198 vezes no
  código): o novo é sempre "aterro sanitário".
- **1E:** Ruínas `estrada/RedeDaRodovia`, `estrada/FichaDosFios`, `bloco/PosteDeMadeira`, `bloco/Cruzeta`, `bloco/IsoladorDoPoste`, `bloco/FiosBlockEntity`,
  `BlocosDaEnergia`, `client/FiosRenderer`, `client/CamadasDaEnergia`, o pacote `energia` (`SubestacoesDasCidades`, `SubestacoesDoMundo`, `LinhasDeTransmissao`,
  `LinhasDoMundo`, `TorresDaLinha`, `ObrasDaEnergia`, `DesenhosDaEnergia`); testes `RedeDaRodoviaTest`, `SubestacoesTest`, `LinhasTest`, `PreviaDaEnergiaTest`;
  dev `IrNaEnergia`; lab `gera_energia.py`.
- **1V:** Carros `Variacoes`, `Carga`, `NaColeta`, `NoAterroSanitario`; testes `VariacoesTest`, `NaColetaTest`; lab `lab/veiculos/peca_frente_de_carro.py`,
  `peca_motor.py`, `peca_radiador.py`, `peca_engrenagens.py`, `peca_metade_dianteira.py`, `peca_metade_traseira.py`, `caminhao_de_lixo.py`,
  `_carga_no_carro.py`.
- **2G:** Ruínas `bloco/VidroQuebravel`, `cidade/QuebraDoVidro`, `cidade/VidroNaConstrucao`; testes `QuebraDoVidroTest`, `VidroNaConstrucaoTest`; dev
  `IrNoVidro`; lab `gera_vidro.py`. (O método `Estabelecimentos.vidraca` tem o mesmo nome do bloco novo: só confunde, não colide.)
- **2D:** decoração `bloco/BlocoMovelComVariante`. Registrados na integração da onda 2 (17/10/2026), os nomes que a frente criou fora da
  tabela: no `Interiores`, os records `Emprestado` e `Mobiliado`, os enums `Emprestimo` e `Cena` (9.2), a classe do pacote `Sala` (o cômodo
  do pós-passe), o `deAntes(Predio, Volume)` (as receitas, antes do pós-passe: o que a digital das receitas lê) e o `mobiliado(Predio, Volume)`
  (com o pós-passe); no `Mobiliar`, o `mobiliadoDoPredio(Rodovias, Planta, Predio)`; as texturas `folhas_soltas` e `resma` (com os `_gasto`)
  da decoração; o argumento `MOVEL` do `/dd decoracao ir` (9.5).
- **2P:** dev o pacote `variedade` (`Caminhadas`, `Assinaturas`, `Fonte`, `Fontes`, `Medicao`, `Relatorio`), `ComandosVariedade`; teste `VariedadeTest`.
  Registrados na integração da onda 2: o enum `Estabelecimentos.Arranjo` das Ruínas (9.2) e o `Estabelecimentos.naRegraDeAntes`; os
  subcomandos `/dd variedade postos` e `/dd variedade posto` (9.5); a constante `VariacoesTest.DIGITAL_DOS_CHUNKS_COM_OS_POSTOS` (seção 10).
- **2A:** dev o pacote `variedade.fontes` (as oito) e o teste `SaisTest`. Feito na integração da onda 2 (17/10/2026): seis fontes (`Coleta`
  para o `lixo`, `Aterro`, `Rede`, `Decoracao2`, `VeiculosRaros`, `Integracao`; os ajudantes `PorMundo` e `VeiculosDoChunk`), o `postes` e o
  `vidro` vazios (o orçamento); no `Relatorio`, o `saturacao` e o `complementaridade`; no `Medicao.Resumo`, o `chaves`; a constante
  `Medicao.PERTO_DA_MESMA` (160); o `SaisTest` com a lista `EXCECOES`.

### 9.4 Os sais e os canais

Ocupados no código de 16/10/2026 (conferido): a planta da metrópole até ~720; a sinalização 801 a 874; a ferrovia 1020 a 1299; os aeroportos
1300 a 1399; as pistas 1400 a 1449; a rotatória 1500 a 1549; as quedas 1600 a 1649; a queda na metrópole 1650 a 1699; o presídio 1700 a 1709;
os bloqueios 1710 a 1749; as bases 1750 a 1763; os bloqueios militares 1790 a 1793; a indústria 1800 a 1849 (usa até 1819); a decoração
1850 a 1899 (reservado no [[../expansao/LEIA]], sem uso). Os sais do Carros vão de `0xCA77_0001L` a `0xCA77_0030L`, mais `0x0A55` e `0x0BA5`.

| conta (dona) | o sal (valor reservado) | os canais |
|---|---|---|
| `PontosDeColeta` (1L) | `SAL_COLETA = 0xC01E_7A5A_1001_1900L` | 1900 a 1919 |
| `AterrosSanitarios` e `PlantaDoAterroSanitario` (1L) | `SAL_ATERRO_SANITARIO = 0xA7E2_205A_417A_1920L` | 1920 a 1934 o sítio; 1935 a 1959 o desenho e os ruídos |
| `SubestacoesDasCidades` (1E) | `SAL_SUBESTACAO = 0x5B57_AC40_E1E7_1960L` | 1960 a 1979 |
| `LinhasDeTransmissao` (1E) | `SAL_LINHA = 0x11A4_DE7A_A5A0_1980L` | 1980 a 1999 |
| a subestação de cada planta, `Desenhos.subestacaoDaPlanta` (1E; registrado na integração da onda 1, 17/10/2026) | `SAL_DA_SUBESTACAO_DA_PLANTA = 0x5B57_0820_0000_1820L` | 1820 a 1829 (os da indústria, livres: a indústria usava até 1819); o `r` do lote não anda |
| `RedeDaRodovia` (1E) | o `Povoados.dado` com a semente do trecho (o 31 a 33 do poste e o 11 a 18 do desgaste ficam) | 2000 a 2019 |
| `VidroNaConstrucao` (2G) | `SAL_VIDRO = 0x71D2_0A00_0ACA_2020L` | 2020 a 2039 |
| o arranjo do posto (2P) | `SAL_ARRANJO_DO_POSTO = 0x9057_0A22_A410_2040L` | 2040 a 2059 |
| a vocação da vila (2P) | `SAL_VOCACAO = 0x70CA_CA0D_A71A_2060L` | 2060 a 2079; 2080 a 2099 de reserva |
| `LixoNasRuas` (1L) | o `SAL` de hoje (`LixoNasRuas.java:21`) | 0 a 3 de hoje; 4 a 19 novos |
| o pós-passe e as cenas da decoração (2D) | `SAL_PARTE_2 = 0xDEC0_2A00_0000_2002L`, `SAL_CENAS = 0xCE4A_5A2A_0000_2003L` | (`SplittableRandom`) |
| o acampamento (1C) | o de hoje (`C_ACAMPAMENTO`, 1793): os sorteios novos no fim | — |
| Carros (1V) | `0xCA77_0040L` `Variacoes`, `0x0041` `Carga`, `0x0042` `NaColeta`, `0x0043` `NoAterroSanitario`, `0x0044` o carro partido, `0x0045` as peças novas, `0x0046` e `0x0047` de reserva | — |
| Carros (1E) | `0xCA77_0048L` a `0x004BL` (o carro no poste de madeira) | — |
| Carros (2P) | `0xCA77_004CL` a `0x004FL` (as cenas da estrada, se sobrar) | — |

Cada tabela de canais nova tem o teste "os canais não se repetem e nenhum é de outra tabela", como o `PistasTest`.

### 9.5 Os comandos, os roteiros e os mundos

| frente | comandos novos | o roteiro (`mods/dev/roteiros/`) | o mundo novo |
|---|---|---|---|
| 1C | (os de hoje: `/dd bloqueio_militar acampamento`, `/dd base`) | `variacao-correcoes.txt` | `teste_var_correcoes` |
| 1V | `/dd pecas ir variacao NOME INDICE VISTA DIST ALT`, `/dd pecas ir coleta INDICE ...` | `variacao-veiculos.txt` | `teste_var_veiculos` |
| 1L | `/dd coleta ir lixeira\|cacamba INDICE VISTA DIST ALT`, `/dd coleta contar RAIO`, `/dd aterro_sanitario ir CENA INDICE VISTA DIST ALT`, `/dd aterro_sanitario contar RAIO`, `/dd decoracao foco INDICE` | `variacao-lixo.txt` | `teste_var_lixo` |
| 1E | `/dd energia ir subestacao\|torre\|vao\|poste\|linha INDICE VISTA DIST ALT`, `/dd energia contar RAIO` | `variacao-energia.txt` | `teste_var_energia` |
| I1 | — | `variacao-onda1.txt` | `teste_var_onda1` |
| 2G | `/dd vidro ir ESTAGIO INDICE VISTA DIST ALT`, `/dd vidro contar RAIO`, `/dd vidro golpe X Y Z` | `variacao-vidro.txt` | `teste_var_vidro` |
| 2D | (os de hoje do `/dd decoracao`, com os ambientes novos `diretoria` e `sala_saqueada`), `/dd decoracao vitrine parte2` e o argumento opcional `MOVEL` do `/dd decoracao ir AMBIENTE INDICE MOVEL` (a câmera de perto do móvel novo; registrados na integração da onda 2) | `variacao-decoracao2.txt` | `teste_var_decoracao2` |
| 2P | `/dd variedade [caminhadas] [km]`, `/dd variedade circulo [raio]`, `/dd variedade postos RAIO`, `/dd variedade posto ARRANJO INDICE VISTA DIST ALT` (os dois últimos registrados na integração da onda 2) | `variacao-pente-fino.txt` | `teste_var_pente_fino` |
| I2 | — | `variacao-onda2.txt` | `teste_var_onda2` |

A semente de todos é 20261003 (a de sempre). Uma rodada repetida depois de um conserto usa o mundo com sufixo (`teste_var_lixo_b`), nunca o
mesmo nome.

### 9.6 As fontes do medidor (os nomes reservados)

`lixo` (as lixeiras por lote, as caçambas por quarteirão, o lixo novo por coluna), `aterro`, `postes` (o estado, o material, o vão), `rede` (as
torres, as linhas, as subestações, com a forma de cada uma), `vidro` (as janelas por estágio e forma), `decoracao2` (os móveis novos por
ambiente e as cenas raras, contadas por caminhada: crítica, pontos 11 e 12), `veiculos_raros`
(cada variação e o caminhão de lixo, pelo rótulo), `integracao` (o par veículo e lixo). Todas escritas pela 2A.

### 9.7 A arte comum do pneu (um desenho por objeto real)

Os cinco desenhos de pneu de hoje (o `pneus` das Ruínas, a `PILHA_DE_PNEUS` e o `PNEU_SOLTO` da decoração, a `PECA_PNEUS_EMPILHADOS` e a
`PECA_RODA_DE_CARRO` do Carros: EV §6) passam a seguir uma especificação só (EV §2.3; proposta): a banda com os sulcos na diagonal; o flanco
cinza de pó e sol (~(70,66,60)), não preto, com o anel do talão; o vão escuro entre os pneus empilhados (o ombro redondo); o pó por cima;
nenhuma pseudo-letra no flanco (conferir com `--escala 10`); o aro claro (~(146,146,142) ou o preto com os 4 parafusos) só na roda com aro.
Meta: a luminância média da face de lado ≥ 70 (hoje 27 a 35 na pilha e no pneu solto). Cada mod desenha no gerador dele; a 2A compara.

---

## 10. As digitais: o que muda de propósito e como se prova o resto

Legenda: **=** fica igual; **M** muda de propósito, com a prova do limite; **c** muda como consequência de outra frente, na costura.

| digital (onde) | 1C | 1V | 1L | 1E | 2G | 2D | 2P |
|---|---|---|---|---|---|---|---|
| `MilitaresTest.DIGITAL_DA_RUA` | = | = (o `CAMINHAO_DE_LIXO` fora do laço) | = | = (o `NoPoste.tipo` intacto) | = | = | = |
| `RodoviasDeAntesTest`: a Frota | = | = | = | **M** (o `NoPoste` com os regimes) | = | = | M (se sobrar) |
| `RodoviasDeAntesTest`: as peças | = | **M** (a frente, o radiador, as metades, as medidas novas da porta, do capô e das miudezas, a porta de cara: crítica, ponto 5) | = | **M** (as peças saem dos carros da Frota: as dos carros do poste mudam; o conflito com a 1V é refeito no merge: crítica, ponto 6) | = | = | = |
| `RodoviasDeAntesTest`: os pneus do acostamento | = | = | = | = | = | = | = |
| `FrotaSemAQuedaTest` (as duas) | = | = (também na costura: o filtro da coleta mora no `Estacionar`, e o teste lê o `Frota.daEstrada`; crítica, ponto 8) | = | = | = | = | = |
| `AvioesDeAntesTest` (os três) | = | **M** (só a rolagem das rodas de avião) | = | = | = | = | = |
| `QuedasTest.HASH_DOS_PLANOS_DE_ANTES` (`QuedasTest.java:1423`: as 940 quedas do ermo, com as peças) | = | **M** (só a rolagem das rodas e das pernas de avião: `CenasDasQuedas.java:245` pede o mesmo `CenasDosAvioes.pedido`; crítica, ponto 5) | = | = | = | = | = |
| os carros dos distritos (`NaIndustria.perto`, mundo 11; a digital nova, tirada na 1V antes da mudança) | = | = (o laço do `Pinturas.de` só com os acessórios de antes: crítica, ponto 3) | = | = ou M (só os veículos do canto da subestação da planta, com a prova) | = | = | = |
| o `HashDeAntes`: a planta e a sinalização das 3 metrópoles e 2 vilas (`QuedaNaMetropoleTest.java:125-128`) | = | = | = | = ou M (a PARE perto de um poste: o protocolo) | = | = | **M** (o kit das 2 vilas) |
| `HASH_DOS_DESENHOS` (`QuedaNaMetropoleTest.java:129`) | = | = | = | = | = (a escolha do bloco na `Construcao`) | = | **M** (os 300 desenhos levam 30 prédios de cada uma das 2 vilas, `HashDeAntes.java:257-265`, e o kit muda prédios delas; também se a oficina, o galpão ou a loja entrarem: crítica, ponto 5) |
| os sítios de antes (as pistas, as quedas, os distritos, as bases, os presídios) | **M** (só a junção do acesso das bases e dos distritos) | = | = (o aterro lê, ninguém o lê) | = | = | = | = |
| os montes de lixo de hoje (as colunas) | = | = | = (as posições); M (o tipo) | = | = | = | = |
| os cômodos de hoje (antes do pós-passe) | = | = | = | = | = | = | c (onde o kit da vila muda o prédio) |
| `InterioresTest.DIGITAL_DAS_RECEITAS` (a decoração; a digital das receitas antes do pós-passe, tirada pela 2D na base `8259b42e`: `0xD4500E78B75EBA7A` em 162.067 móveis, guardada como `DIGITAL_DAS_RECEITAS_DE_ANTES`) | = | = | = | = | = | = (o pós-passe não mexe nas receitas: a prova da 2D) | **c** (na integração, 17/10/2026: os arranjos do posto mudam os cômodos dos postos, e o andar de cima do SOBRADO do posto é a casa do dono; a nova `0xB24015796F1595AB` em 161.327 móveis; a prova: na regra de antes do posto, `Estabelecimentos.naRegraDeAntes`, a conta dá `0xD4500E78B75EBA7A` em 162.067, exata: `naRegraDeAntesDoPostoAsReceitasSaoAsDeAntes`) |
| `VariacoesTest.DIGITAL_DOS_CHUNKS_COM_OS_POSTOS` (o Carros; os veículos dos chunks com os carros das bombas, que leem o desenho do posto) | = | = | = | = | = | = | **M** (a 2P, 17/10/2026: a nova `0x968B8EF2CDCE0BD8`; na regra de antes do posto, as duas de antes, exatas; registrada na integração da onda 2) |
| as digitais das obras das bases, do aterro sanitário e da energia | = | = | = | = | = (as cinco chamadas do `ObrasDaIndustria.estado` passam a posição na costura da integração: o vidro é o bloco do mundo, não a conta) | = | = |
| os bloqueios militares (os lugares, as composições e as peças, menos os sacos dos ninhos dos acostamentos) | = (a digital nova, tirada no main; os sacos dos ninhos mudam de propósito, com a prova: crítica, ponto 5) | = | = | = | = | = | = |

**A regra (o protocolo de [[../expansao/LEIA]], "O hash de antes"):** nunca trocar uma constante para o teste passar sem a prova do limite; a
prova é uma conta que reproduz o número velho com a regra velha (ou que lista exatamente o que mudou); a constante nova vai no commit do
integrador com o porquê.

---

## 11. A autoauditoria: o que confere e os limites que crava

O `VariedadeTest` (2P constrói, a 2A crava) mede nos mundos 11 e 22: as caminhadas de 10 km pelas rodovias (as vistas de 160, 64 e 512), os
círculos de 5 km, as assinaturas de ER §1 (idêntico, fachada, silhueta, forma; nos veículos idêntico, gêmeo, parecido; nos cômodos arranjo,
kit, conjunto). Os números de "hoje" são de ER §2 a §5.

| tipo | limite | hoje |
|---|---|---|
| duro, em toda caminhada | 0 estruturas com o desenho cru idêntico; 0 obras idênticas (bases, lotes, acampamentos, aterros, subestações) | 0 |
| duro | 0 veículos com a ficha idêntica | 0 |
| duro | no máximo 1 par de fachadas iguais, e só casa ou sobrado | máx 1 |
| duro, a até 512 | base, aeroporto, presídio, distrito, queda fora, queda na metrópole, aterro sanitário (regional): até 1 por caminhada; pista de terra e bloqueio militar: até 2; a feira, pela fração das caminhadas com três (a folga da amostra, abaixo; crítica, ponto 10) | 1 e 2 |
| duro | a mesma rara com a mesma forma duas vezes na caminhada: nunca | 0 |
| faixa (média por círculo de 5 km, ±30%) | metrópole 0,7–1,3; base 0,09–0,18; distrito 0,25–0,45; presídio 0,26–0,48; aeroporto 0,12–0,23; queda fora 0,31–0,58; queda na metrópole ≤ 0,10; pista 0,5–0,92; feira 1,0–1,9; bloqueio militar 0,47–0,87; aterro sanitário 0,26–0,48, a faixa do presídio (crítica, ponto 9) | 0,99; 0,13; 0,35; 0,37; 0,17; 0,45; 0,06; 0,71; 1,48; 0,67 |
| faixa (por 10 km de estrada) | postos 3–7; bloqueios policiais 1–2,5; batidos no poste ≤ 10 | 4,8; 1,6; 7,8 |
| catraca (repetidos ÷ vistos por caminhada; não piorar; a meta aperta) | o arranjo do posto ≤ 0,8; o kit da vila ≤ 0,4; as silhuetas da oficina, do galpão, da loja, da conveniência e da farmácia não pioram (≤ 30, 35, 30, 20, 20% se a 2P mexer nelas); escola, mercado, posto, torre e edifício não pioram; o conjunto do cômodo: cozinha ≤ 50%, banheiro ≤ 70%, enfermaria ≤ 50%, sala de aula ≤ 50%, escritório ≤ 45%, quarto ≤ 40%; o veículo gêmeo ≤ 13% e o mais repetido ≤ 6; a forma da subestação das cidades ≤ 0,8 repetição por caminhada, a meta do posto (crítica, ponto 11) | 2,23; 1,13; 62, 52, 37, 25, 22%; 80, 95, 71, 67, 65, 53%; 12,6% e 7; — (nova) |
| o orçamento de saturação | os tetos de cada frente (5.2 a 6.2): o lixo ≤ 6% da calçada; a lixeira ≤ 55%; a caçamba ≤ 15 por 10 km; o caminhão λ ≤ 0,8; cada variação λ ≤ 0,5 (crítica, ponto 10) e todas ≤ 3 por 10 km; a carga espalhada ≤ 1 por 10 km; o vão com fio ≤ 85%; o poste torto ≤ 10%; a linha ≤ 45% dos km; a subestação nunca 100%; o aterro λ ≤ 0,12 por caminhada (crítica, ponto 9); o vidro: a forma mais comum ≤ 40%; a decoração: nenhum item novo acima de 80% e cada cena rara ≤ 0,5 por caminhada (crítica, ponto 12) | — |
| a complementaridade | cada móvel só nos ambientes dele (partes 1 e 2); os focos de lixo só perto de lixeira, caçamba ou mancha; o caminhão só em rua de cidade e no aterro | — |
| as correções | os bloqueios militares 0,28 por 10 km ±20% e o acampamento em ≥ 80%; as peças soltas candidatas ±20% | 0,28; 88%; 97 |

**A folga da amostra** (crítica, ponto 10). O `VariedadeTest` mede uma amostra fixa (60 caminhadas, 578 círculos): um limite que o esperado
fura em mais de ~0,5 caminhada vira cara ou coroa a cada mudança que anda um dado. Por isso o limite duro "até N por caminhada" só vale para
quem tem o esperado de caminhadas fora ≤ 0,5 em 60 (o "até 1" pede λ ≤ ~0,13 por caminhada: a base, o aeroporto, o presídio, o distrito, as
quedas e o aterro regional; o "até 2", λ ≤ ~0,4: a pista de terra e o bloqueio militar). Nos outros (a feira, com λ 0,72, já espera ~2
caminhadas com três; as variações raras), o limite é a fração de caminhadas com a repetição, com a folga de 3 desvios sobre o esperado de
Poisson.

Nenhuma checagem é de tempo; o custo só é impresso. **O que o medidor não vê** (ER §5): a luz, a textura e o modelo; o que o chunk recusa no
mundo; o save reaberto. A palavra final é a foto.

---

## 12. O orçamento (tokens e horas) e o corte

A base das estimativas é a tabela medida de [[estimar-custo-antes]] (um trio pequeno 0,7 a 0,8 M; médio 0,9 a 1,1 M; pesado com código e
prévias ~1,6 M) e o tamanho de cada frente depois do corte.

| etapa | tokens dos agentes (alvo, M) | faixa | horas de máquina |
|---|---|---|---|
| fase 0: os 4 estudos (gasto) e este plano | ~1,5 | — | — |
| a crítica do plano | ~0,7 (gasto, conta da própria crítica; o previsto era 0,4: crítica, ponto 14) | — | ~1,5 |
| 1R | 0,25 | 0,2–0,3 | 0,5–1 |
| 1C | 0,75 | 0,6–0,9 | 2–3 |
| 1V | 1,7 | 1,5–2,1 | 4,5–6 |
| 1L | 1,5 | 1,3–1,9 | 4–5 |
| 1E | 1,8 | 1,5–2,2 | 4,5–6 |
| I1 (o agente da costura) | 0,3 | 0,2–0,5 | 3–5 (as fotos) |
| **onda 1** | **6,3** | 5,3–7,9 | relógio ~11 a 14 h (as frentes em paralelo, no máximo 2 builds inteiros ao mesmo tempo: crítica, ponto 13) |
| 2R | 0,05 | — | 0,3 |
| 2G | 1,1 | 1,0–1,4 | 3–4 |
| 2D | 1,4 | 1,2–1,7 | 3,5–4,5 |
| 2P | 1,0 | 0,9–1,3 | 3–4 |
| 2A | 0,5 | 0,4–0,6 | 1,5–2 |
| I2 (o agente da costura) | 0,2 | 0,1–0,4 | 2–4 (as fotos) |
| **onda 2** | **4,25** | 3,7–5,5 | relógio ~8 a 10 h |
| **total da atualização** | **~12,8 M** | **11,2 a 15,6 M somando as faixas**; ≤ 14 M com o teto por frente e o portão (crítica, ponto 14) | **~19 a 24 h de relógio** |

Os números são dos agentes (o que o aprovado conta); o loop do integrador soma por cima ([[estimar-custo-antes]]).

**O teto por frente** (crítica, ponto 14). A soma das faixas passa do aprovado (11 a 14 M), e o portão só corta a onda 2 (−0,9 M nos itens 1 a
4): sem mais nada, o pior caso seria ~14,6 M. Por isso: o teto de cada frente da onda 1 é o topo da faixa dela; passou do topo, a frente
entrega o núcleo (que tem todo item que o dono nomeou: crítica, ponto 1), para, e o dono é avisado; o integrador soma o gasto ao fim de cada
frente, não só no portão, e é isso que torna possível o item 5 do corte abaixo. No portão, o que sobra até 14 M é dividido pelas frentes da
onda 2 na proporção dos alvos, e esse é o teto delas.

**O portão do orçamento (depois da I1):** o integrador soma o gasto real (fase 0 + onda 1). Se passar de 8,5 M (o alvo, 2,2 + 6,3), a onda 2
corta pela lista abaixo até o total previsto caber em 14 M, e o dono é avisado com os números antes da onda 2 começar (a regra da memória:
"Avisar também no meio do caminho quando o custo passar da estimativa"). Com a onda 1 no teto da faixa (7,9), a onda 2 cabe com os dois
primeiros cortes (2,2 + 7,9 + 4,25 − 0,6 = 13,75 M).

**O corte de emergência, em ordem** (o que devolve; só reduz, nenhum item que o dono nomeou sai inteiro: crítica, ponto 1):
1. 2P: o kit da vila (fica o posto e o medidor): −0,3 M;
2. 2D: de 3 cenas para 1 e de 15 blocos A para 10: −0,3 M;
3. 2A: as fontes do vidro e da decoração 2 (valem os testes delas): −0,2 M;
4. 2G: o fumê como cor do comum: −0,1 M;
5. (na onda 1, pelo teto por frente) 1E: as linhas só entre metrópoles e as subestações das vilas em 30%: −0,3 M; 1V: o carro partido e o
   `NoAterroSanitario` fora: −0,2 M; 1L: o cinturão, o estrago e as lagoas do aterro: −0,2 M (crítica, pontos 1 e 14).

**O maior risco** é o tamanho da 1V, da 1L e da 1E: cada uma tem o conteúdo em ordem de prioridade, e o revisor aceita o núcleo entregue
se o resto não couber (o núcleo tem todo item que o dono nomeou: crítica, ponto 1).

---

## 13. Para o dono

### 13.1 As perguntas (cada uma com o padrão que vale se ele não responder; nada para esperando)

1. **O baú de entrega:** a moto já tem um baú em 25% delas. Padrão: o baú de hoje vira o bauleto comum (menor, arredondado) e o baú de
   entrega, quadrado e liso, entra raro (0,8% das motos, ~0,4 por 10 km de rua). A outra: o de hoje fica como está.
2. **"O carro cortado ao meio" não existe no jogo.** Padrão: a 1V faz as duas metades (o sedã partido no batido de frente, ~1 a cada 70 km de
   rodovia), se couber no orçamento; é o primeiro corte.
3. **A roda de avião de pé** (35% dos destroços): padrão: deitada como a do carro; o trem de 4 rodas pode ficar de pé.
4. **A régua da raridade:** cada variação rara vista ~1 vez a cada 25 a 40 km (no máximo 1 a cada 20 km), e todas juntas ~2 por 10 km.
   Padrão: sim (crítica, ponto 10).
5. **As subestações:** padrão: 85% das metrópoles e 60% das vilas, a da vila em 6 formas ou mais, para não se repetir como o posto; se ainda
   se repetir demais, 30% das vilas (crítica, ponto 11). A outra: todas menos poucas.
6. **"Cada planta industrial":** padrão: cada fábrica do distrito (a metalúrgica, a química, os silos) com a sua, em 3 formas; a subestação
   grande do distrito continua.
7. **O aterro sanitário** (crítica, ponto 9): o dado real (1 aterro para cada 7 a 8,5 municípios) contando cada vila como cidade dá ~1
   aterro a cada 9 cidades: ~1,5 num raio de 5 km (4 vezes o presídio) e ~1 a cada 20 a 30 km de estrada, porque ele fica perto das cidades que a
   estrada liga. Não fica raro. Padrão: o aterro regional, só nas metrópoles (o mesmo dado mostra que a maioria das cidades manda o lixo para
   o aterro de outra), raro como o presídio (~0,4 num raio de 5 km, ~1 a cada 100 km de estrada). A outra: o dado com as vilas.
8. **Os postes da rodovia de um lado só, com pedaços sem poste no meio das rodovias longas** (hoje há poste de ponta a ponta, alternando o
   lado): padrão: sim, porque o fio visível pede postes seguidos do mesmo lado.
9. **As torres de alta tensão ao longo das rodovias** (a linha acompanha a estrada entre duas cidades com subestação, de um lado só):
   padrão: sim (mais barato e visto da estrada). A outra: linhas pelo campo, em pernas retas (o estudo, mais caro).
10. **A caçamba derretida** (só a marca de queimado, nada aceso): padrão: não.
11. **Menos janela vazia** (parte dos vãos vira vidro quebrado; muda o desenho de todos os prédios): padrão: não; o dono decide pelas fotos
    do vidro novo.
12. **Segurar o botão quebra mais vidro:** padrão: não, só o clique conta.
13. **A fileira de furos de bala no vidro do banco, da delegacia e do presídio:** padrão: fica para depois.
14. **O berço vazio no quarto de criança:** padrão: fora desta atualização.
15. **O orelhão na calçada e na praça:** padrão: fora desta atualização.
16. **(a trava de coerência) Os postos:** o doc 08 diz "metade" na entrada e "um terço" no caminho; o jogo usa 60% e 50%. Qual vale? Nada
    deste plano depende da resposta.
17. **(a leitura do agente) "de metal nas grandes cidades e de madeira nas pequenas":** padrão: nas rodovias, perto delas (o pedido diz "nas
    rodovias"); as ruas das vilas ficam com o poste de metal de hoje. A outra: o poste de madeira também nas ruas das vilas (muda as cidades
    e o hash delas).

### 13.2 Decidido pelo padrão recomendado (para o dono saber; muda com uma palavra dele)

- O medidor de repetição nasce na onda 2, com o pente fino (seção 1.1).
- Os cacos de vidro do lixo são da decoração (seção 1.1).
- Os 3 blocos de vidro de antes ficam registrados, fora da geração (seção 1.1).
- A fiação entre dois postes de pé em 60 a 80% dos vãos; as torres a cada 180 a 260 blocos (seção 1.1).
- A pilha de pneus tombada vira pneus escorregados e deitados; o saco de lixo em três cores (se sobrar); o pneu solto redondo (5.3).
- O caminhão de lixo na cor da coleta de cada cidade (5.2).
- Pela crítica (`critica.md`): o aterro regional, só nas metrópoles (ponto 9); a subestação da vila em 6 formas ou mais (ponto 11); cada
  variação rara com no máximo λ 0,5 por 10 km (ponto 10); as cenas raras da decoração contadas por caminhada (ponto 12); os cortes que só
  reduzem (ponto 1); o teto de gasto por frente (ponto 14).

Vizinhos: [[LEIA]] · [[critica]] · [[../../01-capitulo-1-ambientacao]] · [[../../02-roteiro-capitulo-1]] · [[../expansao/LEIA]] · [[../../../arquitetura/00-mapa]] ·
[[../../../aprendizados/00-indice]]   Origem: [[nada-com-cara-de-padrao]] · [[props-junto-dos-veiculos]] · [[loot-overhaul-futuro]] ·
[[veiculos-do-dono]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] · [[arte-texturas-e-modelos]] · [[estimar-custo-antes]]
