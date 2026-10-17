---
title: Crítica adversária do plano da atualização de variação (fase 0)
atualizado: 16/10/2026
cobre: a crítica do plano.md conferida no código do main em f84cd3d (não nos estudos) — a cobertura do pedido do dono, a realidade dos arquivos, classes, enums, sorteios e da API do 1.20.1, os conflitos entre as frentes da mesma onda, a raridade e o que o medidor consegue provar, os riscos (o custo por chunk, a escrita fora do chunk, o vidro no servidor e no cliente, as regras firmes, os testes de tempo e a carga da máquina) e o orçamento; 14 pontos obrigatórios, já aplicados no plano com "(crítica, ponto N)", e 16 sugestões
---

# A crítica do plano (fase 0, 16/10/2026)

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A atualização de variação (pedido do dono, 16/10/2026)"; as palavras
dele valem mais que este texto. Esta crítica confere o `plano.md` contra o **código do main em `f84cd3d`** (lido arquivo por arquivo, não
citado dos estudos), o jogo 1.20.1 por `python lab/fonte_mc.py`, os logs dos builds de 16/10/2026 em `C:\Users\pedro\.devilsden-build\` e
as fotos das ressalvas (`docs/design/fotos/ressalvas-16-10/`). **Onde a crítica e o plano (ou um estudo) divergem, vale a crítica.**

Os pontos **OBRIGATÓRIOS** já estão aplicados no `plano.md`, cada mudança marcada "(crítica, ponto N)". As **SUGESTÕES** ficam para a
frente dona ou para o integrador decidirem. "Conta minha" é estimativa do agente, mostrada; o resto tem `arquivo:linha` do main.

---

## 0. O veredito

- **14 obrigatórios (aplicados) e 16 sugestões.** Nenhum obrigatório pede conteúdo novo grande: são números, donos, provas e regras que
  estavam errados ou faltando. O que mais pesa:
  1. o aterro com o padrão do dado real não fica raro e reprova o limite duro do próprio plano (ponto 9);
  2. a subestação mínima em 60% das vilas viraria um repetidor novo do tamanho do posto (ponto 11);
  3. o caminhão de lixo no fim do enum quebra dois testes que o plano não cita (ponto 2), e o acessório novo muda em silêncio os carros dos
     distritos industriais (ponto 3);
  4. a 1E e a 1V mudam a MESMA constante do `RodoviasDeAntesTest` (ponto 6), e a roda de avião muda uma digital que a §10 não lista (ponto 5);
  5. 13 testes afirmam tempo, não 3, e quatro builds inteiros ao mesmo tempo não cabem na máquina (ponto 13);
  6. a soma das faixas dá 15,4 M (15,6 com o gasto real desta crítica), acima do aprovado (11 a 14 M), e não havia teto por frente
     (ponto 14).
- **O plano está pronto para a onda 1**, com os obrigatórios aplicados, nesta ordem (a do `LEIA.md`): o integrador copia o
  `estudo-repeticao.md` e as três sondas do worktree `wf_e0e24b42-82b-4`; leva ao dono as 17 perguntas (os padrões das perguntas 4, 5 e 7
  mudaram por esta crítica); faz o 1R (que ganhou os pontos 4 e 6 desta crítica) e só então abre as quatro frentes, com a regra dos
  arquivos gerados do ponto 7, a dos builds do ponto 13 e o teto por frente do ponto 14.

---

## 1. A cobertura do pedido (a)

Cada item do pedido (1 a 8, cada subitem) tem dono, escopo e prova no plano, conferido linha a linha contra o
`01-capitulo-1-ambientacao.md:609-643`. Os buracos são de prioridade, não de ausência:

**Ponto 1 — OBRIGATÓRIO — nenhum item que o dono nomeou fica fora do núcleo nem sai inteiro num corte.**
- Evidência: o dono nomeia o aterro (item 2), a bicicleta "na traseira ou em cima" (item 6) e as subestações "em cada cidade" (item 3). No
  plano, o núcleo da 1L era "A a E" e o aterro, o F, ficava fora (§5.3), com a regra "o revisor aceita o núcleo entregue se o resto não
  couber" (§12); o corte da 1V tirava "a bicicleta em cima" inteira (§5.2); o último corte da 1E tirava "as subestações das vilas" (§5.4).
  Ao mesmo tempo ficavam no núcleo propostas que o dono não pediu: as três cores do saco (1L A) e o lixo da sarjeta e do meio da pista (1L C).
- Aplicado: o aterro mínimo (o lugar com a reserva, a portaria com a balança, o maciço com a frente de trabalho, o alambrado) entra no
  núcleo da 1L; as três cores do saco e o C passam para "se sobrar"; os cortes só reduzem (a bicicleta numa cor e só no HATCH e no SEDA; as
  subestações das vilas de 60% para 30%); a regra entrou no corte de emergência (§12).

O resto da cobertura está certo e fica: as peças reconhecíveis (a porta, o capô, a frente arrancada no lugar do para-choque da frente e o
de trás com a meta de luminância ≥ 55, que alcança o para-choque preto de hoje, (53,50,47)); a roda provada em mundo novo; as cinco
variações; o lixo de cada tipo que o dono listou; os postes por regime, as torres, as subestações e a da planta; o vidro com os níveis; o
exemplo do escritório inteiro (impressora, notebook, papéis na mesa e no chão, a cadeira do chefe); a integração; o pente fino com a
autoauditoria. As leituras ambíguas viraram perguntas com padrão (o baú, o carro cortado ao meio, "cada planta", os postos, o poste de
madeira nas vilas), como manda a trava de coerência.

---

## 2. A realidade: arquivos, classes, enums, sorteios e a API (b)

**Ponto 2 — OBRIGATÓRIO — o `CAMINHAO_DE_LIXO` no fim do enum quebra dois testes que o plano não cita.**
- Evidência: o plano o põe "no fim, depois do `CACA`" (§9.2). O `TrensTest.java:144` exige "depois do primeiro militar, só militares" e o
  `TrensTest.java:146`, só AVIAO e PECA entre os 31 de antes e os militares; o `MilitaresTest.java:56` exige o `CACA` como o último do enum.
  O caminhão é MAQUINA (certo: `TipoDeCarro.java:471-473`, o `daRua` por ordinal; a Mistura protegida, `Mistura.java:45-49`): em qualquer
  lugar depois dos 31, um dos dois testes reprova.
- Aplicado (§9.2 e §5.2): o caminhão fica no fim (nenhum ordinal de antes anda) e a 1V muda as duas regras de propósito, escrito no teste:
  "depois do `CACA`, só os tipos da atualização de variação, na ordem da §9.2"; o revisor confere que o resto das duas asserções (os 31 de
  antes no lugar, os militares juntos e em ordem, o `DIGITAL_DA_RUA`) não mudou. O `CarroBlockEntity` salva o tipo pelo nome
  (`CarroBlockEntity.java:98` e `:143`): as peças novas antes do `JIPE` não estragam os saves.

**Ponto 3 — OBRIGATÓRIO — o acessório novo com a chance 0 muda os carros dos distritos industriais.**
- Evidência: o plano diz "assim o `Pinturas.de` não muda nenhum sorteio (EV §3)" (§5.2). O laço tira um dado por acessório, mesmo com a
  chance 0 (`Pinturas.java:194-198`). Na Frota o sorteio é só da pintura (`Frota.java:461-462`), mas o `NaIndustria.deServico` reusa o `q`
  depois do `Pinturas.de` (`NaIndustria.java:72-73`: a ferrugem, o vidro, as rodas, o amassado e a semente), e os distritos põem HATCH,
  SEDA e PICAPE (`Desenhos.java:921` e `:1370`). O acessório novo desses tipos anda todos os dados seguintes desses carros, e nenhuma
  digital do plano cobre o `NaIndustria`.
- Aplicado (§5.2, §10): o `Pinturas.de` tira o dado só dos acessórios de antes (os novos, que o `Variacoes` liga, não gastam o `q`); o
  `VariacoesTest` confere os carros dos distritos do mundo 11 (`NaIndustria.perto`) iguais aos do main; linha nova na §10.

**Ponto 4 — OBRIGATÓRIO — dois endereços errados no 1R.**
- Evidência: o build separa o cliente (`mods/build.gradle:24`, `splitEnvironmentSourceSets()`); o cliente das Ruínas mora em
  `mods/ruinas/src/client/java/com/devilsden/ruinas/client/` (o `DevilsDenRuinasClient`, o `CamadasDoAeroporto`, o `CancelaRenderer`), mas a
  convenção do plano punha `client/...` debaixo de `src/main/java` (o `CamadasDoLixo`, o `CamadasDaEnergia`, o `FiosRenderer`): no `main`
  nenhuma classe só do cliente (o `RenderType`, o `BlockEntityRenderers`) compila. E o `switch` sem default é o
  `ObrasDaIndustria.estado` (`ObrasDaIndustria.java:190-191`), não um `ObrasDaIndustria.bloco`.
- Aplicado: a convenção (o cabeçalho do plano) e o 1R (§4) com o conjunto `client` e o nome `estado`.

**Ponto 5 — OBRIGATÓRIO — a tabela das digitais (§10) estava incompleta em cinco células.**
1. **A roda de avião muda o `QuedasTest.HASH_DOS_PLANOS_DE_ANTES`** (`QuedasTest.java:1423`, conferido em `:1442` e `:1455`): o hash
   inclui as peças das 940 quedas do ermo (`QuedasTest.java:1430`), e as quedas do ermo pedem as peças ao `CenasDosAvioes.pedido`
   (`CenasDasQuedas.java:245`), o mesmo da roda de pé (`CenasDosAvioes.java:1131`). O `QuedasTest` não estava nos arquivos da 1V: no ramo
   dela, dois testes reprovariam sem dono.
2. **As peças das rodovias mudam por mais que a frente arrancada**: os lugares de cada peça saem das medidas do tipo
   (`JuntoDosCarros.java:231` a porta, `:248` o capô, `:267` o para-choque, `:301` as miudezas), e o plano muda a porta (16 × 20 → 16 × 19), o
   capô (26 × 18 → 24 × 17) e as miudezas (16 × 16 → 12 × 12), e deita a porta de cara em 50%. A prova do limite "difere só pela frente
   arrancada, pelo radiador e pelas metades" não fecharia.
3. **As peças do bloqueio militar mudam na 1C**: o item 2 dela (a parede num nível, o nicho, o trecho que não cabe) muda os
   `SACOS_DE_AREIA` dos ninhos (`BloqueiosMilitares.java:353-358`), e a prova dizia "os lugares, as composições, as peças ... igual depois".
4. **A 1L não pode mexer no `Interiores.java:1461`**: a linha é a chance do tombado de TODO móvel, não a da pilha de pneus; mudá-la
   quebra o "`InterioresTest` igual" da própria 1L. A pilha tombada como pneus escorregados é o modelo (o `gera_decoracao.py`), não a chance.
5. **O kit da vila (2P) muda o `HASH_DOS_DESENHOS`** (`QuedaNaMetropoleTest.java:129`): os 300 desenhos levam 30 prédios de cada uma das 2
   vilas (`HashDeAntes.java:257-265`). A tabela dizia "=".
- Aplicado: a §10 ganhou as linhas e as células; a 1V ganhou o `QuedasTest` (só a constante, com a prova da rolagem forçada) e a prova
  do limite certa; a 1C, a digital do bloqueio sem os sacos dos ninhos; a 1L perdeu o `Interiores.java`; a 2P, o "M" no
  `HASH_DOS_DESENHOS`.

---

## 3. Os conflitos entre as frentes da mesma onda (c)

Conferido: nenhum arquivo de código tem dois editores na mesma onda além das três exceções do plano; o `DevilsDenRuinas`, o
`DevilsDenRuinasClient` e o `DevilsDenDev` só no 1R (e no 2R); cada família nova põe os blocos na aba por conta própria
(`BlocosDoComercio.java:62-66`), então não há lista central de blocos; o `BlocosDaDecoracao` e os geradores da decoração têm um dono por
onda; os ids, as classes, os sais e os canais reservados não existem hoje (busca no main: zero ocorrências). Três conflitos escaparam:

**Ponto 6 — OBRIGATÓRIO — a 1V e a 1E mudam a mesma constante do `RodoviasDeAntesTest`.**
- Evidência: as peças do teste saem dos carros da Frota (`RodoviasDeAntesTest.java:61` e `:65-66`: o `JuntoDosCarros.doCarro` de cada
  carro do `Frota.daEstrada`), e o carro do poste nasce do `PostesDeLuz.doTrecho` (`NoPoste.java:70`). A 1E muda os postes, logo a Frota E as
  peças; a 1V muda as peças. O plano dizia "a 1V muda só a das peças e a 1E só a da Frota, sem conflito no git" (§4, item 7) e, na §10,
  marcava a 1E nas peças como "c" (costura), mas a mudança é da própria 1E: no ramo dela o teste reprova se ela não mexer na constante.
- Aplicado (§4, §5.4, §5.5, §7.1, §10): a 1E muda a da Frota e a das peças, cada uma com a prova do limite (só os carros do poste e as peças
  deles); o conflito da `DIGITAL_DAS_PECAS` no merge da 1E é esperado e o integrador refaz a constante no main com as duas provas. A dos
  pneus não depende de poste nem da Frota (`JuntoDosCarros.java:342-388`): fica "=".

**Ponto 7 — OBRIGATÓRIO — a lição da Lona no nível do arquivo: as texturas e os modelos dos geradores novos.**
- Evidência: a 1L (`gera_coleta.py`, `gera_aterro_sanitario.py`) e a 1E (`gera_energia.py`) escrevem na mesma pasta
  `mods/ruinas/src/main/resources/assets/devilsden_ruinas/textures/block/`, que já tem 339 arquivos de vários geradores, com nomes genéricos
  (`concreto.png`, `cascalho.png`, `galao.png`, `corda.png`, `papelao.png`). A §9 reservava os ids dos blocos, não os nomes dos arquivos de
  material: o "concreto sujo" da guarita do aterro e o da casa de comando da subestação podem nascer com o mesmo nome, ou sobrescrever um de
  hoje.
- Aplicado (§2.5, §2.4, §9.1): todo arquivo que um gerador novo escreve é o id reservado do bloco ou leva o prefixo da família
  (`coleta_`, `aterro_`, `energia_`); nenhum gerador reescreve arquivo que já existe no main; o revisor confere o `git diff --name-only`.

**Ponto 8 — OBRIGATÓRIO — os veículos encostariam nas lixeiras e nas caçambas.**
- Evidência: o plano só fazia a Frota desviar das caçambas da pista (§5.2 G). Mas as motos e as bicicletas da calçada (dentro da Frota), o
  veículo da frente dos prédios no meio-fio (`Estacionar.java:87`), as vagas (`:83`), o pátio da oficina (`:102`) e os caídos e a carga das
  variações também ocupam a calçada e o meio-fio, onde a 1L põe as lixeiras (55% na coluna do meio-fio) e as caçambas (50% na calçada, 35%
  encostadas no meio-fio). O Carros desvia do mobiliário pela conta (as reservas da `Sinalizacao`), não pelo mundo: a moto dentro da
  lixeira seria o "resultado bizarro" do item 1 do dono.
- Aplicado (§5.2 G, §8, §10, §5.5): um **filtro único da coleta** no `Estacionar.veiculosDoChunk`, junto do filtro da queda
  (`Estacionar.java:117-120`): todo veículo de antes cuja pegada encosta numa lixeira ou caçamba do `PontosDeColeta` sai. A 1V deixa de mexer
  no `Frota.java` (o `entrega` fecha o banco no próprio decorador); o `RodoviasDeAntesTest` e o `FrotaSemAQuedaTest` leem o `Frota.daEstrada`
  direto (`RodoviasDeAntesTest.java:61`, `FrotaSemAQuedaTest.java:53`) e ficam "=" também na costura; a costura confere "nenhum veículo numa
  célula de lixeira ou caçamba".

---

## 4. A raridade e o medidor (d)

**Ponto 9 — OBRIGATÓRIO — o aterro com o dado real não fica raro e reprova o limite duro do próprio plano.**
- Evidência: o padrão do plano (60% das metrópoles e 8% das vilas) dá, pelo próprio plano, ~1,5 aterro por círculo de 5 km, 4 vezes o
  presídio (pergunta 7). E o "~1 a cada 100 km de rodovia" (§1.1) supõe o aterro espalhado igual pelo mapa, mas ele fica a 160 a 720 do
  centro de uma cidade, e a caminhada passa por ~5 vilas e 0,33 metrópole a cada 10 km (ER §2). Conta minha, por dois caminhos: (i) o
  presídio fica na franja de ~38% das metrópoles (memória `andamento-capitulo-1`) e é visto 0,08 vez por caminhada (ER §2), então ~0,64 dos
  sítios da franja de uma metrópole por onde a caminhada passa são vistos; o aterro com as vilas dá 5 × 8% × ~0,9 + 0,33 × 60% × ~0,64 ≈ 0,5
  por caminhada; (ii) pela razão do presídio entre a caminhada e o círculo (0,08 ÷ 0,37 ≈ 0,22), 1,5 × 0,22 ≈ 0,33. **De 0,3 a 0,5 aterro
  por caminhada**, 3 a 5 vezes o que o plano dizia. Com λ entre 0,3 e 0,5, de 4% a 9% das caminhadas veem dois: o limite duro "aterro
  sanitário: até 1 por caminhada" (§11) reprova em 2 a 5 das 60 do `VariedadeTest`. O dono escreveu "**raro**".
- O dado real não obriga a contar a vila como município: a vila daqui tem ~72 casas (ERE §2.3), um povoado; e o SNIS diz que 87% dos
  municípios que dividem unidade mandam o lixo para outro (ERE §3.1): o aterro é **regional**. Aplicado na metrópole (o município daqui) e
  na região dela, o dado real e o "raro" concordam.
- Aplicado (§1.1, §5.3 F, §5.3 frequências, §11, §12, pergunta 7): o padrão passa a ser o aterro regional, só nas metrópoles, com a chance
  calibrada pela medida (o ponto de partida: ~40% das metrópoles com aterro): a média por círculo dentro da faixa do presídio (0,26 a 0,48)
  e λ ≤ 0,12 por caminhada (o do distrito); a 1L mede pela caminhada das sondas. O dado com as vilas fica como a outra opção da pergunta 7,
  com os números certos.

**Ponto 10 — OBRIGATÓRIO — os números da raridade das variações se contradiziam, e os limites duros não tinham folga de amostra.**
- Evidência: o teto de cada variação era λ 0,8 por 10 km, e a mesma linha pedia "a mesma duas vezes na caminhada em ≤ 10% delas" (§5.2). Com
  λ 0,8, 1 − e^−0,8 × 1,8 = **19%** das caminhadas veem a mesma duas vezes; o ≤ 10% pede λ ≤ 0,53. E o `VariedadeTest` mede uma amostra fixa
  de 60 caminhadas: um limite duro cujo esperado de caminhadas fora passa de ~0,5 vira cara ou coroa a cada mudança que anda um dado. Já
  hoje a feira (λ 0,72, "até 2", §11) espera 2,2 caminhadas com três (conta minha: 1 − e^−0,72 × 1,979 = 3,6% de 60) e passou por sorte.
- Aplicado (§5.2, §11, pergunta 4): cada variação rara com o alvo λ 0,25 a 0,4 e o teto λ 0,5 (a mesma duas vezes em ≤ 9% das caminhadas);
  a regra da folga na §11 (o limite "até N por caminhada" só onde o esperado fora é ≤ 0,5 em 60; nas outras, a fração de caminhadas com a
  repetição, com folga de 3 desvios sobre o esperado de Poisson).

**Ponto 11 — OBRIGATÓRIO — a subestação mínima em 60% das vilas viraria um repetidor novo.**
- Evidência: "a da vila é a mínima (1 transformador, 1 pórtico, a cabine)" (§5.4 C), um desenho só, em 60% das vilas: ~3 por caminhada de 10
  km (5 vilas × 60%, ER §2). É o tamanho do posto (4,8 por 10 km, 4 arranjos, repetido 2,2 vezes por caminhada: o repetidor nº 1 que a 2P
  existe para matar, ER §4) e contradiz o teto do próprio plano ("o arranjo mais comum ≤ 50%", §5.4). O objetivo mestre é "nunca ver a
  mesma ... estrutura duas vezes andando mais de 10 km".
- Aplicado (§5.4 C, §5.4 frequências, §11, §12, pergunta 5): a subestação da vila sai nas 3 formas da subestação da planta (a cabine, o
  pátio, o H de dois postes: o "um desenho por objeto real" da E) vezes o lado e o porte, ≥ 6 formas, nenhuma acima de 25% (conta minha: com 6
  formas iguais e 3 por caminhada, ~0,5 repetição por caminhada); a catraca nova na §11 (a forma da subestação ≤ 0,8 repetição por
  caminhada, a meta do posto); se não alcançar, a chance da vila desce para 30% (o ERE; a pergunta 5).

**Ponto 12 — OBRIGATÓRIO — a "sala saqueada" a 4% não é rara.**
- Evidência: o 2D marca as cenas como raras em % dos cômodos ("a sala saqueada (4% dos cômodos de 16+)", §6.2), mas o medidor conta por
  caminhada: só o escritório dá 118 cômodos por 10 km na vista de 64 (ER §3). Conta minha: com ~40% deles de 16 células ou mais, 47 × 4% ≈
  1,9 por 10 km, antes da delegacia, da agência e da sala de controle; a mesma cena duas vezes em mais da metade das caminhadas.
- Aplicado (§6.2, §9.6, §11): a meta de cada cena rara em λ por caminhada (≤ 0,5 por 10 km na vista de 64; as raríssimas com o teto por
  cidade, como estava); a chance por cômodo sai da contagem por caminhada (o ponto de partida da sala saqueada: ~0,5% dos cômodos de 16+); a
  fonte `decoracao2` conta as cenas.

O que fica certo na raridade: o "nada com cara de padrão" como chance por objeto em toda a lista; a cota do lixo por célula de 8 (o "visível
mas sem poluir"); o caminhão de lixo como serviço (não é raro) com o teto por cidade; as variações somadas ≤ 3 por 10 km; e o medidor
consegue provar o resto (as famílias novas têm fonte com nome reservado, §9.6), com a regra de folga do ponto 10.

---

## 5. Os riscos (e)

**Ponto 13 — OBRIGATÓRIO — 13 testes afirmam tempo, não 3; e quatro builds inteiros ao mesmo tempo não cabem na máquina.**
- Evidência, os testes: o plano trata três (`QuedasNaMetropoleTest.oCusto`, `QuedaNaMetropoleTest.oCusto`, `AvioesBaseTest`). A busca
  acha 13 com assert de tempo: no Carros `AvioesBaseTest.java:1322-1323`, `AvioesTest.java:1980`, `JuntoDosCarrosTest.java:585` (< 2 ms por
  chunk), `NaOficinaEmTodosOsTamanhosTest.java:154` (< 3 ms por chunk), `NasPistasDeTerraTest.java:435`, `QuedasNaMetropoleTest.java:2870-2872`,
  `QuedasTest.java:1209`; nas Ruínas `AcidenteDoAeroportoTest.java:944`, `CorteDaQuedaTest.java:1777-1778`, `QuedaNaMetropoleTest.java:1602-1603`,
  `ObrasDaQuedaTest.java:2730`, `QuedasDoMundoTest.java:3154`; no dev `VitrineDosAvioesTest.java:285`. O `CorteDaQuedaTest.oCusto` já caiu com a
  máquina carregada em 16/10/2026 (`wf_6929d76f-build2.log`: `CorteDaQuedaTest.java:1778`). Dois estão no código que a 1V muda (o
  `JuntoDosCarros` e o `NaOficina`): lá o custo sobe de verdade e o agente precisa separar a carga do defeito.
- Evidência, a carga: 22,7 GB de memória e 16 núcleos (medido); cada build inteiro é o daemon do Gradle (2 GB, `gradle.properties`) mais
  os executores dos testes em paralelo (1,5 GB nas Ruínas e no Carros, `ruinas/build.gradle` e `carros/build.gradle`): ~6 GB por build,
  ~24 GB com quatro. Em 16/10/2026, com as frentes em paralelo, o build inteiro levou 40 a 68 min (`wf_6929d76f-revA-full.log`: 40 min;
  `build_main.log`: 52 min; `wf_6929d76f-rev-full.log`: 1 h 8 min), e os dois que falharam caíram só em teste de tempo.
- Aplicado (§0, §2.3 item 3, §2.4, §5.5, §6.5, §12): a lista dos 13 com a regra (falhou um teste de tempo da lista com a máquina
  carregada: roda-se ele sozinho com a máquina livre; só é defeito se falhar sozinho); durante o trabalho a frente roda os testes das classes
  dela e as digitais, e o build inteiro só no fim de cada passo do trio; **no máximo 2 builds inteiros ao mesmo tempo** (o integrador
  escalona os fins de passo das quatro frentes); o relógio da onda 1 revisto (~11 a 14 h).

**Ponto 14 — OBRIGATÓRIO — a soma das faixas passa do aprovado, e não havia teto por frente.**
- Evidência: a §12 dizia "10,8 a 14 M". Somando as faixas: 1,5 (a fase 0) + 0,5 (a crítica) + 7,9 (a onda 1) + 5,45 (a onda 2) = **15,4 M**.
  O portão (depois da I1) só corta a onda 2 (os itens 1 a 4: −0,9 M), então o pior caso é 14,5 M; o item 5 (os cortes da onda 1) "se a onda 1
  ainda estiver correndo" nunca roda, porque o portão vem depois dela. O dono aprovou "~11 a 14 M, ~20 a 28 h" ("Tudo, em sequência",
  memória `andamento-capitulo-1`), e a regra dele é avisar antes e no meio do caminho ([[estimar-custo-antes]]). E esta crítica custou mais
  que o previsto (conta minha: ~0,7 M contra 0,4): com ela, a soma das faixas vai a 15,6 M e o pior caso depois do portão, a 14,6 M.
- Aplicado (§0, §12, `LEIA.md`): o teto de cada frente da onda 1 é o topo da faixa dela; passou do topo, a frente entrega o núcleo e para, e
  o integrador avisa o dono; o integrador soma o gasto ao fim de cada frente (não só no portão), o que torna o item 5 do corte possível; no
  portão, o que sobra até 14 M vira o teto das frentes da onda 2, na proporção dos alvos; o portão passa a 8,5 M (2,2 da fase 0 com a
  crítica + 6,3); a faixa verdadeira (11,2 a 15,6 M somando as faixas; ≤ 14 M com o teto por frente e o portão; o alvo ~12,8 M) no resumo
  para o dono.

O que fica certo nos riscos:
- **O vidro no servidor e no cliente**: o `BlockBehaviour.attack` existe no 1.20.1 (`BlockBehaviour.java:338`) e o servidor o chama no
  "começou a quebrar" do sobrevivência (`ServerPlayerGameMode.java:155-158`), antes do `getDestroyProgress`; com o progresso 0 o cliente
  não manda outro "começou" enquanto o botão segue no mesmo bloco, e o criativo destrói direto (`ServerPlayerGameMode.java:142-144`); o
  `Entity.pick(double, float, boolean)` é comum (`Entity.java:1491`). Um detalhe para a 2G: o `attack` roda antes de o servidor ler o progresso
  (`ServerPlayerGameMode.java:157-158`), então o vidro que estoura de primeira vira ar e o servidor marca "quebrando" um bloco de ar, que o
  tique limpa; nada a fazer.
- **O fio desenhado**: a API conferida (`BlockEntityRenderer.java:14-24`; o `RenderType.leash()`, `RenderType.java:910`; o BE com
  `shouldRenderOffScreen` vai para o conjunto global, `ChunkRenderDispatcher.java:656-657`).
- **A torre e o aterro como Obra**, coluna a coluna, com a reserva do terreno: o jeito que já funciona nas bases e nos distritos.
- **As regras firmes**: nenhuma palavra (o baú liso, o jornal sem letra, a balança apagada, a placa só com número), nada de água (as lagoas
  secas), nada aceso (o queimador apagado), nenhum mob, nenhum minério; os 7 nomes novos do `Material` passam nos testes de nome
  (`PlantaDaIndustriaTest.java:118-122`, `RotatoriaTest.java:261-263`); o `Material` cabe nos 8 bits da célula (`Obra.java:30-34`).
- **O custo por chunk**: o plano manda imprimir e não afirmar tempo nos testes novos (certo, com o ponto 13); o cache do `PontosDeColeta` e
  o retângulo da `Carga` estão nas sugestões 26 e 30.

---

## 6. As sugestões

**15. SUGESTÃO — um módulo só da arte do pneu** (`lab/arte_do_pneu.py`), escrito no 1R pela especificação da §9.7 e chamado pelos três
geradores (o `gera_texturas.py`, o `gera_texturas_decoracao.py` e o `lab/veiculos/`): o "um desenho por objeto real" vira código, não três
leituras paralelas de um texto que a 2A só confere no fim.

**16. SUGESTÃO — `Rodovias.semVariacao()` no 1R**, no jeito do `semM4A3` e do `semComercio` (`Rodovias.java:267` e `:276`): as provas
dos hashes de antes voltam a ser "tirando a atualização, a conta é a de antes", mais forte que a prova do limite.

**17. SUGESTÃO — as sondas rodáveis já na onda 1**: o 1R as põe também em `src/test` com
`@EnabledIfEnvironmentVariable(named = "DEVILSDEN_SONDA", matches = "sim")`, para a 1L (o aterro por caminhada, ponto 9) e a 1V (o λ das
variações, ponto 10) medirem pela mesma caminhada que a 2A vai cravar.

**18. SUGESTÃO — as perguntas 2 e 17 mais fáceis de responder.** Na 17, o meio-termo barato: a REDE DE MADEIRA começa a 80 do centro da
vila (o `pontas` da rodovia, `PostesDeLuz.java:181-183`), então a rodovia que atravessa a vila até a praça já mostra o poste de madeira com
fio, sem mexer nas ruas nem no `HashDeAntes`. Na 2, a foto da van (`docs/design/fotos/ressalvas-16-10/pecas_porta_1.png`: a câmera colada
no teto mostra um painel branco cortado por uma linha escura) com a pergunta "é isto o carro cortado ao meio?".

**19. SUGESTÃO — a 2D com "todos os ambientes"**: o teste exige ao menos um item novo (bloco, variante ou empréstimo) em cada ambiente
com receita; o corte A deixa a sala, o quarto, a igreja, a farmácia, a loja de roupa, o galpão e a praça quase só com a luminária.

**20. SUGESTÃO — "cidade" no objetivo mestre**: o miolo da praça das vilas (a praça de 19 × 19 em 100% delas, ER §3; o parquinho sempre o
mesmo trio, `Interiores.java:2472-2497`) variado de graça (1 a 3 dos brinquedos, a falta de um, o lado); e o relatório da 2A lista os
repetidores que ficaram (as torres e os edifícios, a grade da vila), com os números, para a próxima rodada do dono.

**21. SUGESTÃO — 1E, os leitores dos postes**: o `perto`, o `daEstacao` e o `entre` mudam juntos; os leitores da rodovia são as placas
(`Sinalizacao.java:2223`), o carro do poste (`NoPoste.java:70`), a passagem de nível (`PassagensDaRodovia.java:233`) e a Estrada
(`Estrada.java:427`). A cidade não lê poste de rodovia (`Sinalizacao.java:1363`, só na calçada): na 1E o `HashDeAntes` fica "=", não "= ou M".
Os estados novos da madeira num campo novo do `Poste` (a forma), e não no fim do `PostesDeLuz.Estado`: o `switch` de `PostesDeLuz.java:229`
não tem default, e o `QuedaNaMetropole.java:4745` usa o ordinal como grau de estrago.

**22. SUGESTÃO — 1E, o que passa do chunk**: o caído de madeira partido em até 4 deitados, como o de metal (o `Estrada.poste`,
`Estrada.java:468-497`, escreve o braço e o caído no chunk vizinho pelo mundo, e o vizinho gerado depois limpa o acostamento); cada poste
desenha os dois meios-vãos, como as torres (o fio não some inteiro quando um chunk descarrega); a madeira sem `ignitedByLava` (o raio não
acende uma fila de postes: sem fogo vivo); o carro no poste de madeira com o `Amassado.POSTE` de hoje (o `lab/amassados.py` é da 1V).

**23. SUGESTÃO — 1C, a parede de sacos fora da faixa do poste**: `meia + 1` (4,5 do eixo) cai na faixa do poste da rodovia, `borda − 0,5`
= 4,0 (`PostesDeLuz.java:225-226`); vale o nicho no talude. Onde a coluna tem poste, o `ObrasDaBase.peca` recusa o saco
(`ObrasDaBase.java:205`) e a parede fica com o buraco.

**24. SUGESTÃO — 1E, a subestação de cada planta com o sorteio próprio**: os canais 1820 a 1829 da indústria estão reservados e sem uso
(`Industrias.java:43`; usados até 1819, `Industrias.java:155`); nunca o `r` do lote, senão os veículos do lote (`Desenhos.java:921`, `:1370`)
mudam de lugar e a prova "só o canto da subestação" não fecha.

**25. SUGESTÃO — os roteiros cabem nos 20 minutos do executor e em no máximo 2 lugares longe** (o doc 05, "Rodada que não fecha"; a regra
do m4a2h): o aterro regional e as subestações podem ficar longe do spawn; o roteiro da 1L e o da 1E contam antes (o `contar`) e escolhem
os 2 mais perto.

**26. SUGESTÃO — o contrato da `Carga`**: o `manchasPerto` lê os veículos do retângulo do chunk crescido pelo raio da maior mancha (o
`Frota.perto`, `Frota.java:150`, aceita qualquer retângulo e guarda por trecho, `Frota.java:68`), em vez de refazer o `veiculosDoChunk` de 9
chunks para achar a mancha do vizinho.

**27. SUGESTÃO — 2P**: a vocação da feira não muda a taxa da feira (o limite "até 2" já está no fio, ponto 10); e os testes novos da onda 1
não congelam digitais que dependem do kit da vila (as lixeiras e as caçambas das 2 vilas mudam com a 2P).

**28. SUGESTÃO — 2A, o `SaisTest`**: os sais repetidos de hoje são mais que quatro: também `0xCA77_0004L` (`Frota.java:947`, `Vagas.java:94`),
`0xCA77_0010L` e `0xCA77_0011L` (`NoAeroporto.java:117-118`, `VagoesDoMetro.java:111-112`).

**29. SUGESTÃO — 2G, dizer ao dono** que o golpe vai para o mais perto de 9 pontos (a grade de 4 px): perto da borda o furo fica até ~4 px
para dentro do "ponto exato" do pedido, porque a emenda das bordas ficou fora.

**30. SUGESTÃO — 1L, dois cuidados**: a guarita do aterro desenhada no `DesenhosDoAterroSanitario` dela (a portaria das bases,
`DesenhosDaBase.java:331`, é do pacote militar e da 1C: ler a ideia, não chamar o código de outra frente); e o `PontosDeColeta` com um cache
próprio por cidade, com teto de tamanho (o `Rodovias` não muda), porque três mods o chamam em cada chunk.

---

## 7. O que conferi e está certo

- **Os ganchos do 1R**: o `Estrada.place` em `Estrada.java:118`, os presídios em `:145`, o `Mobiliario.construir` em `:172`, as peças dos
  bloqueios em `:175` e o metrô em `:180`; o jeito das reservas do terreno (`DevilsDenRuinas.java:63-69`); os registros de comando
  (`DevilsDenDev.java:25-66`).
- **O diagnóstico do acampamento** bate com as fotos e com o código: o chão no nível do asfalto (`BloqueiosMilitares.java:494-496`), o
  `DESNIVEL_DO_ACAMPAMENTO = 3` (`:63`), a escavação até 4 (`ObrasDaBase.java:143`), os sacos a `meia + 2` (`BloqueiosMilitares.java:353`)
  cada um no topo da coluna dele (`ObrasDaBase.java:196-205`): a escada.
- **Os canais 1900 a 2099 e os sais novos estão livres** (zero ocorrências no main); o comércio de 16/10/2026 usa o SAL dele com os canais
  1 a 12 e 311 (`ComercioDaCidade.java:34` e `:57-58`), sem cruzar. O canal do lixo cabe nos bits 56 a 63 (`LixoNasRuas.java:53`).
- **Os ids novos não colidem** (busca nos `assets` das Ruínas, da decoração e do Carros), nem as classes, nem os comandos (os literais
  `/dd coleta`, `/dd aterro_sanitario`, `/dd energia`, `/dd vidro`, `/dd variedade` não existem).
- **O `JuntoDosCarrosTest.java:425`** exige as peças antes do `JIPE` (as peças novas cabem lá); o `MilitaresTest.java:83` deixa de fora os
  militares e as peças (o caminhão entra nesse `if`); o `TrensTest.java:586-595` só olha os tipos de fora da rua; o bit do acessório é a
  ordem alfabética (`lab/tipos_java.py:108`); o `bau` da moto é de 25% (`TipoDeCarro.java:93`).
- **As linhas do vidro** (`Construcao.java:259-262`, `:312-315`, `:361`; `ObrasDaIndustria.java:215-216`; `ObrasDoMetro.java:154-155`;
  `Mobiliario.java:254`; `DevilsDenRuinasClient.java:24`) e o `HASH_DOS_DESENHOS` (`QuedaNaMetropoleTest.java:129`); só as Ruínas usam os três
  blocos de vidro de hoje (busca em todos os mods).
- **A divergência dos postos** é real: o doc 08 diz "metade" e "um terço" (`08-cidades-e-estradas.md`, "Na beira da rodovia"), o código 60% e
  50% (`PlantaDaRodovia.java:36-37`).
- **O estudo e as sondas** existem no worktree `wf_e0e24b42-82b-4` (323 linhas; 1.002 + 364 + 372 = 1.738 linhas), sem commit.
- **O `t_docs`** não lê as subpastas de `docs/design/` (só o primeiro nível de cada acervo): os `[[links]]` e as citações deste estudo não são
  conferidos por ele; o integrador confere à mão os que forem para um doc de acervo.

## 8. O custo desta crítica

Conta minha pelo contador da sessão: ~0,8 M de tokens no fim da escrita (o plano previa ~0,4). Nas contas da §12 e do `LEIA.md` entrou
como ~0,7; a diferença (0,1 M) cabe na margem do portão (com ela, 2,3 + 7,9 + 4,25 − 0,6 = 13,85 M, ainda dentro dos 14).

Vizinhos: [[plano]] · [[LEIA]] · [[../../01-capitulo-1-ambientacao]] · [[../expansao/LEIA]]   Origem: [[estimar-custo-antes]] ·
[[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]
