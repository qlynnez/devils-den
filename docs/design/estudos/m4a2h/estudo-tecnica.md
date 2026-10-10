---
title: Estudo M4A2h — a técnica (como destruir, na geração, uma metrópole que já está de pé)
atualizado: 10/10/2026
cobre: como a metrópole é gerada hoje (a feature única, a ordem no chunk, a planta, o Volume dos prédios, quem escreve fora do próprio chunk, os guardados), as opções para pôr a queda DEPOIS da cidade (destruir no mundo, a cadeia de explosões, tudo na planta, a mista), a arquitetura recomendada (o plano da queda no fim da planta, o corte no Arquiteto, o passo das colunas no Estrada.place, os filtros na conta, o avião no mod Carros), a ordem de leitura, os sais e os canais livres, o determinismo, o custo, o mod novo (viável, não melhor agora), os riscos e a fatia vertical; só leitura, tudo proposta do agente
---

# Estudo M4A2h: a técnica (10/10/2026)

O estudo foi só de leitura: não mexi no projeto e não abri o jogo. O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A queda
de avião dentro das metrópoles", e na memória [[queda-na-metropole]]: "quando a cidade já está de pé, simular realmente o avião caindo,
levando tudo com ele e destruindo esse cenário", "gere um novo algoritmo, gere um novo mod, se necessário"; 1 em 20 metrópoles; o ermo
fica como está. **Tudo o que o dono não disse é proposta do agente**: a arquitetura, os nomes, os números e as regras abaixo. O que a
queda faz em cada prédio, rua e avião (os jeitos, a faixa, o fogo) é do estudo irmão, `estudo-destruicao.md`; aqui é COMO isso entra na
geração.

As referências usam a raiz `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`, com as abreviações:
- **Ruínas** (`mods\ruinas\src\main\java\com\devilsden\ruinas\`): **DR** `DevilsDenRuinas.java`; **AQ** `cidade\Arquiteto.java`; **CO**
  `cidade\Construcao.java`; **PM** `cidade\PlantaDaMetropole.java`; **TE** `cidade\Terraplenagem.java`; **PE** `cidade\Peca.java`; **ES**
  `estrada\Estrada.java`; **RO** `estrada\Rodovias.java`; **SI** `estrada\Sinalizacao.java`; **MO** `estrada\Mobiliario.java`; **QM**
  `estrada\QuedasDoMundo.java`.
- **Carros** (`mods\carros\src\main\java\com\devilsden\carros\`): **DC** `DevilsDenCarros.java`; **EST** `Estacionar.java`; **QU**
  `Quedas.java`; **AV** `Avioes.java`; **CDA** `ChaoDosAvioes.java`; **CDQ** `ChaoDasQuedas.java`; **NC** `NaCalcada.java`; **PDC**
  `bloco\ParteDoCarro.java`.
- **MC**: o código do Minecraft 1.20.1 e da Fabric API 0.92.12, lido com `python lab/fonte_mc.py Classe` (o número é a linha do arquivo).
- Os docs: **doc 08** `docs/arquitetura/08-cidades-e-estradas.md`, **doc 11** o metrô, **doc 12** os aeroportos, **doc 13** os aviões.

Três tipos de número: o que tem fonte (citada); as **contas minhas** (aritmética, mostrada); e as **estimativas** (marcadas "a medir").

---

## 0. A resposta curta

1. **"Depois que a cidade está de pé" tem de ser "depois que a PLANTA está pronta".** A geração escreve um chunk de cada vez, e cada um
   só pode escrever nele e nos 8 vizinhos (MC `ChunkStatus.java`:171, `WorldGenRegion.java`:251-280), no último passo da decoração (MC
   `GenerationStep.java`:39), que a Estrada já ocupa (DR:44-45). Um prédio passa por vários chunks, e a regra "o que ficou solto desaba"
   precisa do prédio inteiro (AQ:1372; [[../../../aprendizados/o-que-ficou-solto-desaba]]). Por isso a queda é simulada em **conta pura,
   sobre a planta pronta** (as caixas dos prédios, as ruas, as alturas), uma vez por metrópole, e cada chunk escreve a parte dele da
   cidade **já destruída**. Para o jogador é o mesmo que "o avião caiu na cidade pronta"; para o código, é o único jeito de sair igual em
   qualquer ordem de chunks.
2. **Recomendação: a arquitetura mista (C, seção 4)**, a mesma divisão que já funciona nas quedas do ermo (o QuedasDoMundo e o ChaoDaQueda
   nas Ruínas, o Quedas e o CenasDasQuedas nos Carros):
   - o **plano da queda** (`QuedaNaMetropole`, Ruínas) é o último passo da planta da metrópole: lê só a planta pronta, nunca um desenho;
   - os **prédios saem já cortados**: o Volume do Arquiteto recebe o corte (a regra das explosões com outra forma) antes do `desabar`;
   - o **chão** (o sulco, o leito, os montes, a fuligem) num passo novo por coluna no `Estrada.place` (`ObrasDaQueda`), depois dos
     prédios e antes do mobiliário, no lugar onde hoje cai o entulho das explosões;
   - o que um chunk escreve no vizinho (o poste, o poste caído) e o que passa de uma coluna para outra (o mobiliário) é **decidido na
     conta**: o poste não nasce, o semáforo já nasce caído;
   - os carros e o avião ficam no **mod Carros**, nível 3 (o Estacionar e a mesa dos aviões com um chão novo, `ChaoDaMetropole`).
3. **Zero medida do chão cru.** Dentro de raio − 24 o chão da metrópole é o da planta, qualquer que seja o relevo (PM:473-487, TE). Uma
   queda do ermo pede ~100 medidas do chão cru só para o plano das cenas (até 724 num jato largo) e ~1.270 para o chão inteiro (doc 13
   e doc 12, "Medido"), ~2,1 ms cada (doc 08:774); a da cidade, nenhuma. É isso que faz os aviões grandes caberem na cidade, e não no
   ermo, onde o chão é que os recusa.
4. **As 19 de 20 metrópoles sem queda ficam iguais, bloco a bloco** (a planta, os desenhos, os carros): o sorteio "tem queda" é um dado
   num canal novo, e sem queda nenhum outro sorteio muda. Isso vira teste.
5. **Mod novo: viável, não melhor agora** (seção 5). Ele dependeria só das Ruínas, mas os pontos de contato (o Arquiteto, os postes, a
   sinalização, o passo do chunk, os carros) continuam nas Ruínas e nos Carros; o mod novo ficaria com duas classes e uma interface a
   manter. Recomendo escrever dentro, atrás de uma interface pequena, para separar depois sem reescrever.
6. **Os três riscos que mais mordem** (seção 6): o desenho de um prédio é decidido por quem o pede primeiro (13 chamadas em 3 mods); a
   simulação passo a passo amplifica diferenças mínimas de conta (StrictMath e números arredondados a cada passo); e as escritas dos
   vizinhos (o braço e o caído do poste) dentro da faixa.

---

## 1. Como a metrópole é gerada hoje (medido no código)

| # | Fato (com a fonte) | O que isso obriga |
|---|---|---|
| G1 | **Uma feature só**, a Estrada, entra no passo TOP_LAYER_MODIFICATION dos biomas da tag tem_estradas (DR:44-45) e roda uma vez em cada chunk (ES:116-165). O TOP_LAYER é o último passo da decoração (MC `GenerationStep.java`:39), e o laço roda os passos em ordem (MC `ChunkGenerator.java`:320). | Não existe "um passo depois" da cidade. |
| G2 | **A ordem no chunk** (ES:127-163): Terraplenagem → chão do aeroporto → chão da queda do ermo → chão do terminal → rotatória → pista de terra → as ruas → os trilhos → os postes → a mobília do aeroporto → **Construcao** (os prédios) → **Mobiliario** → **ObrasDoMetro** → os ganchos **DEPOIS** (os carros). | Quem vem depois vê o que veio antes, no mesmo chunk. |
| G3 | **O Fabric não garante a ordem dos mods**: por isso o mobiliário e o metrô são chamados de dentro da Estrada, e não por gancho (ES:156, 159). O mod Carros entra pelo gancho (DC:25; ES:99-105, 161-163). | Um passo que tem de vir numa posição certa é chamado de dentro, nunca por gancho de outro mod. |
| G4 | **A escrita da geração** vai até os 8 vizinhos (MC `ChunkStatus.java`:171: o raio 1; `WorldGenRegion.java`:251-280: fora disso, recusa). A Estrada se limita: só as colunas do próprio chunk, menos o poste, que passa até 2 blocos (ES:44), e o "derrubar" das árvores (ES:549-571). O mobiliário: "Nada é lido nem escrito fora dele" (MO:40). | O único bloco que entra no chunk vizinho é do poste (e o tronco que sai). |
| G5 | **A planta da metrópole** (PM:133-275), conta pura, guardada uma vez por cidade (RO:476-479): as esquinas (o chão cru só nelas, PM:203), a rotatória (PM:243), os quarteirões inteiros (PM:253), o metrô (PM:256), os lotes (PM:262-264) e, por último, as explosões, 8 + raio/25 (PM:266-273). | A queda cabe como o passo 6, depois das explosões, lendo tudo o que já está pronto. |
| G6 | **O chão da cidade é a planta**: a Terraplenagem leva cada coluna ao `chaoAplainado`, que dentro de raio − BORDA_DO_CHAO (24) é o asfalto combinado + 1, sem olhar o chão natural (PM:71, 473-487; TE). O `chaoDaPlanta` dá isso sem o mundo (PM:320-322). | A queda sabe a altura de cada coluna sem medir nada, desde que fique dentro de raio − 24. |
| G7 | **Os prédios**: cada um é desenhado inteiro, uma vez, num Volume (AQ:46-79: o desenho, o `estragar` com as explosões, o `desabar`, o monte do lote, o entulho dentro, os guardados), guardado pela semente (RO:500-505, até 4.000). A Construcao escreve só a parte do chunk (CO:90-138, 103), mais o entulho espalhado em volta das explosões fora dos lotes (CO:123-127, 459) e o monte do desabamento na rua (CO:128-136, 146-185). | O corte de um prédio tem de estar no Volume: é o único jeito de cada chunk escrever a parte certa. |
| G8 | **O Volume é decidido por quem pede primeiro.** O `Rodovias.volume(p, explosoes)` guarda o primeiro desenho pela semente (RO:504). Há **13 chamadas** fora dos testes: 1 nas Ruínas (CO:103), 7 nos Carros (AV:333; EST:59, 66; `Maquinas.java`:117, 278; `NasPistasDeTerra.java`:78; `Paleteiras.java`:145) e 5 no dev; todas passam `planta.explosoes()`. | Se o corte entrar por uma lista que nem todos passam, o prédio sai com ou sem corte conforme o chunk que pediu primeiro. |
| G9 | **As explosões são um canal comum**: o Arquiteto (AQ:788-818), o entulho da Construcao (CO:459), a sinalização (SI:569: o objeto perto cai para longe dela), o NaCalcada (NC:161) e o hangar dos aviões (AV:822). | Mudar o que é uma explosão muda cinco leitores de uma vez. |
| G10 | **A conta pura lida por muitos já tem precedente**: o desabamento de um lado (`Arquiteto.desabamento`, AQ:964, só da ficha) é lido pela Construcao (CO:131), pela sinalização (SI:517) e pelo NaCalcada (NC:227). | É o molde do plano da queda: uma conta, muitos leitores, nenhum desenho no meio. |
| G11 | **O afundamento do metrô** entra nas reservas da sinalização, e os carros desviam (SI:415-431). O teto do túnel raso fica 2 ou mais abaixo do asfalto (doc 11:99). | O jeito de tirar os carros da faixa já existe; a vala sobre o metrô tem limite de fundo. |
| G12 | **O Estacionar** (EST:49-134) junta os carros da Frota, da rotatória, das vagas e da frente dos prédios, os trens, o metrô, os aviões dos aeroportos com as quedas do ermo e as pistas de terra (EST:77-78), o pátio e as paleteiras; cada chunk põe só as células dele. O pedaço só entra em ar, planta ou entulho (EST:265-267); o bloco do meio do carro da rua entra sempre. O pedaço do veículo é invisível, só colisão (PDC:59-60). | Apagar o bloco do meio de um veículo depois deixa paredes invisíveis. A faixa tem de tirar o carro antes de ele nascer. |
| G13 | **A mesa dos aviões aceita um chão de fora do aeroporto** (CDA:57-66: o ChaoDasQuedas e o da pista de terra herdam) e um desenho de prédio como colisão (o hangar: AV:853-864; a mesa com os desenhos, AV:413). | O chão da cidade é mais uma subclasse; a peça dentro de um prédio cortado é o caso do hangar. |
| G14 | **O queimado dos prédios já existe**: `Peca.QUEIMADO` vira o concreto queimado (PE:61; CO:364), usado no terminal (`PrediosDoAeroporto.java`:292). | A fuligem nas fachadas é uma peça do Volume, sem bloco novo. |
| G15 | **As Ruínas não leem o mod Carros**: o porte do avião é só o nome da família, com a meia largura e o meio comprimento numa tabela das Ruínas (QM:581-593). | O plano da queda usa a mesma tabela (com a altura da fuselagem a mais), e um teste do Carros confere contra os modelos. |
| G16 | **A queda do ermo fica a raio + 200 das metrópoles** (doc 12, "Longe de quê"). | A queda da cidade e a do ermo nunca se encostam: nenhuma lê a outra. |

---

## 2. O que a técnica tem de obedecer

- **R1, chunk a chunk:** cada chunk escreve só as colunas dele (o poste é a exceção de hoje, G4) e o resultado não depende da ordem.
- **R2, a ordem fixa:** o que precisa vir numa posição é chamado de dentro da Estrada, não por gancho (G3).
- **R3, conta pura e guardada:** "get, calcular fora, putIfAbsent" (RO:104-107), sem efeito colateral (a planta da metrópole fixa as
  alturas das esquinas no greide, PM:231-235; a queda não pode fixar nada).
- **R4, nada solto:** desenhar, estragar, derrubar o que ficou solto (o Volume); fora dele, só em chão firme.
- **R5, a conta é o mundo:** o chão que o mod Carros lê é o que as Ruínas escrevem (o contrato do ermo: CDQ:10-18).
- **R6, nenhuma regra de limiar acordada:** a rua vira ponte se o vão até o chão passa de 4 (ES:81, 217), e a fundação da
  Construcao enche do chão até o piso (CO:229-235). Uma vala cavada ANTES das ruas ou dos prédios acorda as duas
  ([[../../../aprendizados/a-obra-nova-nao-acorda-o-limiar-pela-metade]]).
- **R7, as 19 de 20 iguais:** sem queda, nenhum sorteio, desenho ou carro muda.
- **R8, sem entidade, fogo nem líquido:** as seções do avião são blocos com BlockEntity, como hoje; o fogo é só a marca queimada (o
  bloco de fogo do jogo se espalha quando o chunk carrega); nada de água ([[agua-nao-gerada]]) nem de mob ([[sem-mobs-comuns]]).
- **R9, nada com cara de padrão:** cada queda sorteia o jeito, o rumo, a família, onde para e o que cai ([[nada-com-cara-de-padrao]]);
  o teste mede a variedade.

---

## 3. As opções

### 3.1 Destruir no mundo, depois da cidade (A) — descartada

| variante | como seria | por que não serve |
|---|---|---|
| A1. uma segunda feature | outra feature no TOP_LAYER, que apaga os blocos da faixa | O Fabric ordena as modificações por fase, ordem e id (MC `BiomeModificationImpl.java`:45), e o id compara primeiro o caminho (MC `ResourceLocation.java`:137-144): `...:queda_na_metropole` cai **depois** de `devilsden_ruinas:estrada` ("e" antes de "q"), e os passos rodam na ordem da lista (MC `ChunkGenerator.java`:358-372). Ela rodaria depois dos carros (o gancho DEPOIS é dentro da Estrada): cortaria o bloco do meio de veículos já postos e deixaria paredes invisíveis (G12). E a ordem dependeria de um nome. |
| A2. o fim do `Estrada.place`, lendo o mundo | apagar no mundo o que está na faixa | O prédio passa de um chunk; o pedaço de cima de uma torre cortada embaixo, noutro chunk, só se sabe solto olhando o prédio inteiro (G7, R4). Teria de refazer o Volume de qualquer jeito: é a opção C, escrevendo duas vezes. |
| A3. quando o chunk carrega | o evento `ServerChunkEvents.CHUNK_LOAD` (MC `ServerChunkEvents.java`:33), com a cidade "pronta" | A cidade de raio 380 a 520 nunca está inteira gerada; o chunk já foi enviado e iluminado; o resultado dependeria de quais vizinhos existiam. |
| A4. a física do jogo | explosões, blocos caindo, em tempo de jogo | Entidades, só nos chunks carregados, sem repetição, pesado; quebra R1, R5 e R8. |

### 3.2 A cadeia de explosões (D) — descartada como final

A faixa vira uma fila de explosões (`Explosao`, esferas) somadas à lista da planta. Vantagem: os cinco leitores (G9) e as 13 chamadas
(G8) reagem sem mudar uma linha. Por que não:
- a asa é uma lâmina fina (de 1 a 2 de espessura e até 65 de envergadura); a esfera do tamanho dela arrasa uma bola de 60 blocos;
- a explosão é redonda em volta de um centro: a sinalização derruba os objetos "para longe" dele (SI:928-933), e o avião joga tudo
  PARA A FRENTE;
- a explosão não mexe no chão nem na rua (o sulco, o leito, os montes ficariam sem dono, e o mod Carros sem chão: R5);
- uma faixa de 400 blocos com uma esfera a cada 2 são ~200 explosões contra as 23 a 28 de hoje (PM:267): cada objeto da sinalização e
  cada carro da calçada passaria a olhar ~10 vezes mais esferas.

Serve só como comparação numa foto de teste, se alguém quiser ver o "antes".

### 3.3 Tudo na planta, cada escritor lê a queda (B)

O jeito do acidente do aeroporto (doc 12, "O acidente": as luzes e a cerca forçadas dentro da planta): a rua, a calçada, o canteiro, a
rotatória, o metrô e a terraplenagem passam a saber da faixa e escrevem a coluna já estragada. É o mais "limpo" por coluna, mas toca
cada escritor do chunk (só a coluna da Estrada tem sete caminhos: o talude, o entulho, o canteiro, a pista, a ponte, a calçada e o
acostamento, ES:221-260), e o chão do avião ficaria espalhado em todas essas regras.

### 3.4 A mista (C) — a recomendada

- **Na conta, o que atravessa uma divisa:** o prédio (no Volume), o poste (o braço e o caído entram no vizinho), o objeto do mobiliário
  (passa de uma coluna para outra), o carro (o pedaço invisível).
- **Num passo só de colunas, o que é local:** o chão da faixa (o leito, o sulco, a fuligem) e os montes, escritos pelo próprio chunk,
  depois de tudo o que ele já escreveu ali.
- **Nos Carros, o que é veículo:** os carros filtrados e o avião, lendo a conta.

| critério | A (no mundo) | D (explosões) | B (tudo na planta) | **C (mista)** |
|---|---|---|---|---|
| a mesma cidade em qualquer ordem de chunks | não | sim | sim | **sim** |
| nada solto | não | sim (no Volume) | sim | **sim** |
| a forma do avião (a lâmina da asa, a linha) | sim | não | sim | **sim** |
| o chão do avião = o mundo (R5) | não | não | difícil (6 regras) | **sim (um dono: o passo das colunas)** |
| quantos lugares mudam | poucos, mas não funciona | nenhum | muitos (todo escritor) | **médio (seção 4.1)** |
| as 19 de 20 iguais | — | sim | sim | **sim** |

---

## 4. A arquitetura recomendada (proposta do agente)

### 4.1 As peças

| peça | onde | o que faz |
|---|---|---|
| `QuedaNaMetropole` (nova) | Ruínas, pacote cidade | o plano da queda (4.2) e as perguntas puras: `corte(Predio)`, `topo(x, z)` e `marca(x, z)` no núcleo, `monte(x, z)` fora dele, `apagaPoste(Poste)`, `estadoDoObjeto(...)`, `engole(...)` para os carros, o índice por chunk |
| o passo 6 da planta | PM, depois das explosões (PM:266-273) | o dado "tem queda" e, se tem, o plano; a planta guarda e entrega `queda()` (null nas outras 19) |
| `Rodovias.volume` | RO:500-505 | acha o corte do prédio ANTES de entrar no `computeIfAbsent` (4.3) e o passa ao Arquiteto |
| `Arquiteto.projetar(p, explosoes, corte)` | AQ:46-79 | o corte entre o `estragar` e o `desabar` (4.3); com corte nulo, a sequência de hoje |
| `ObrasDaQueda` (nova) | Ruínas, pacote estrada; uma linha no `Estrada.place`, entre a Construcao (ES:154) e o Mobiliario (ES:157) | o chão da faixa e os montes (4.4) |
| os postes | ES:390-436 (o `apagaPoste` ao lado do da ferrovia, ES:414) | o poste que encostaria na faixa não nasce, ou nasce no estado que a queda manda |
| a sinalização da metrópole | SI:409-433 | o objeto na faixa sai ou nasce caído; a faixa entra nas reservas (como o afundamento) |
| `QuedasNaMetropole` e `ChaoDaMetropole` (novos) | Carros | o plano do avião, como o Quedas (QU:134-180), e o chão da cidade, como o ChaoDasQuedas |
| o Estacionar | EST:49-134 | o avião no laço dos aviões (como EST:77-78) e o filtro dos carros antes de pôr |
| NoPoste e NaCalcada | Carros | o mesmo `apagaPoste` (como o NoTrilho faz com a ferrovia) e a faixa |
| a câmera e a contagem | dev (`IrNaQueda` ou um irmão) | `/dd aviao metropole ir` e `contar` (4.11) |

### 4.2 O plano da queda (o "algoritmo novo", em conta pura)

**Quem tem.** O dado do nível 0: a semente da metrópole com o sal da queda, num canal novo, contra 1/20. Não precisa da planta: o `/dd`
lista as cidades da queda sem calcular nada. Conta minha (binomial): num mundo de teste de ~98 metrópoles, a média é 4,9; nenhuma em
0,7% dos mundos, até 2 em 12,7%, 8 ou mais em 11,8% (⛑ 10/10/2026, a crítica, 19: o mundo de teste tem ~122 metrópoles, não ~98;
a média é ~6,1, e a parte a mediu 6,2 por mundo, 31 em 609; com 122, nenhuma em ~0,2% dos mundos, até 2 em ~5,3%, 8 ou mais em
~26,7%, a revisão da parte a, a mesma conta binomial). Se o dono quiser menos variação entre mundos, dá para sortear uma por grupo de ~20
metrópoles vizinhas, com a mesma média (proposta; o sorteio independente é o mais simples).

**A entrada** (só o que a planta já tem pronto, nada desenhado):
- as fichas dos prédios: a caixa, o piso, os andares, o tipo, e o desabamento de um lado (`Arquiteto.desabamento`: só da ficha, G10);
- as ruas e as alturas (`chaoDaPlanta`, `alturaNaLinha`), a rotatória (o quadrado da praça, PM:57-62), o metrô (as reservas dos acessos e
  os afundamentos), as rodovias que chegam (o pedaço de pé dentro do círculo) e as explosões;
- a tabela de portes das Ruínas (QM:581-593), com a altura da fuselagem a mais;
- os sorteios da queda, todos tirados antes de conferir (o molde do acidente do aeroporto: "a sequência não muda se algo não couber").

**O passo** (de 1 bloco, ao longo da linha): o avião é um conjunto de lâminas presas ao rumo (a cápsula da fuselagem, as asas por
painel, a deriva, os motores). A cada passo:
1. os prédios candidatos saem de um índice em grade (as caixas por quadrado de 16), numa **ordem fixa** (pela semente);
2. a interseção de cada lâmina com cada caixa dá o GOLPE: o pedaço da faixa dentro do prédio, guardado no corte dele;
3. a força gasta (o estudo irmão, seção 2) e a asa que quebra (o painel de fora vira um destroço ali, com o lugar onde cai) mudam a
   largura da faixa daquele lado e o rumo;
4. no chão (a altura da planta), o avião arrasta: o sulco e a frenagem; para quando a força acaba.

**A saída:** a linha (os pontos com a altura e a largura), os cortes por prédio, os destroços (qual peça, onde soltou, onde parou), o
destroço principal e o rumo final, o fogo, e o NÚCLEO: tudo onde o mod Carros pode pôr peça (a faixa no chão, o assento do destroço
principal, os pontos onde caem as peças soltas), com a BORDA de volta ao chão da planta. Se o estudo irmão tirar as explosões da faixa
(a seção 13 dele), é um filtro da lista já pronta: o dado de cada explosão sai pelo índice dela (PM:269-272), e as outras não mudam.

**Para sair igual em toda máquina e em qualquer sessão** (a simulação é passo a passo: uma diferença de um bit numa conta pode mudar se
a asa quebra num prédio ou no seguinte, e o chunk gerado amanhã não casaria com o de hoje):
- seno e cosseno pelo `StrictMath`, como o QuedasDoMundo já faz ("a mesma conta em toda máquina", QM:309) e o PerfilDoTrilho;
- o estado arredondado a cada passo (a posição em 1/256 de bloco, o ângulo em 1/4.096 de radiano, a força em inteiro), e toda decisão
  de limiar feita sobre o arredondado;
- nenhuma iteração de HashMap ou HashSet decide nada (listas ordenadas pela semente);
- um teste de sensibilidade: a mesma queda com a entrada mexida em 1e-12 sai igual.

**Sempre acha lugar.** A cidade é grande: conta minha, na menor (raio 380), o disco útil tem raio 380 − 24 (a borda do chão aplainado)
− 12 (a borda da queda) = 344; fora da praça (o meio lado 26 vezes √2 mais 4, ~41) e com a meia largura do jato largo (36, QM:592), a
linha passa a 77 ou mais do centro, e a corda ali tem 2·√(344² − 77²) ≈ 670 blocos, mais que o maior rasgo do estudo irmão (520). O
plano tenta até 48 rumos e pontos de entrada (como o ermo), cada um com os sorteios dele, e encolhe o rasgo antes de desistir. A meta
é nenhuma cidade sorteada sem queda: o "1 em 20" fica exato, e um caso sem lugar é um defeito a reportar, não um silêncio.

**Longe de quê** (proposta para a primeira versão; cada uma pode cair depois):

| coisa | regra | por quê |
|---|---|---|
| a borda da cidade | o núcleo e a borda dentro de raio − 24 | fora disso o chão volta ao natural (PM:473-487) e pediria o chão cru |
| a rotatória | fora do quadrado da praça (PM:62) | o monumento ignora as explosões (AQ:68-70) e o plano dela é feito antes da queda (PM:243, 261); o fim na rotatória (o estudo irmão, 14.6) pede uma passada nova da rotatória depois da queda |
| os acessos do metrô e os afundamentos | fora das reservas (PM:256-259) | a escada e a cobertura são escritas pelo ObrasDoMetro; o fundo da vala sobre o túnel raso, no máximo 1 (doc 11:99) |
| as rodovias que chegam | longe do pedaço de pé delas dentro do círculo | as placas da rodovia são de outra conta, que não lê a planta da metrópole (SI:435-439) |
| os trilhos e as reservas da ferrovia | como as quedas do ermo | o trilho é de outra conta |

### 4.3 Os prédios já cortados (Arquiteto e Rodovias.volume)

- **O corte chega ao Arquiteto pelo `Rodovias.volume`, não pela lista de quem chama.** Antes do `computeIfAbsent`, o volume acha a
  metrópole cujo círculo tem o prédio, pega a queda da planta dela e o `corte(p)` pela semente (null se o prédio não foi atingido).
  Assim as 13 chamadas (G8) ficam como estão e o desenho guardado é o mesmo, peça quem pedir primeiro. Achar o corte antes do
  `computeIfAbsent` segue o molde "get, calcular fora, putIfAbsent" (RO:104-107) e não segura o mapa dos desenhos enquanto a planta da
  metrópole, se ainda não existir, é feita (a primeira visita leva segundos no jogo: doc 08:843).
- **A ordem no Arquiteto** (o estudo irmão, 13): o desenho → o `estragar` de hoje → **o corte** (o miolo: tudo sai; a casca: o
  `cortar`, que deixa o aço, AQ:1325-1339; a fuligem `QUEIMADO` só onde a lição deixa: sobe das aberturas,
  [[../../../aprendizados/a-mancha-grande-vira-pele-de-onca]]) → **o núcleo vazio** (as colunas do núcleo que caem no lote ficam AR do
  y 0 para cima) → `desabar` → o núcleo vazio de novo (o entulho que o desabar jogasse ali) → o monte do lote, o entulho dentro, os
  guardados. Os guardados vêm depois do corte: nenhum baú no ar.
- **O prédio atingido perde o corte aleatório do alto** (só ele). Sem isso, a conta acharia o golpe a 80 blocos numa torre cujo alto o
  sorteio dela já tirou: o avião "bateria" no ar. O alto da torre só se sabe pelo desenho, e o plano não pode ler o
  desenho (o desenho lê o plano: seria um ciclo). As feridas, o desabamento de um lado (conta da ficha, que o plano lê) e as
  explosões continuam. O corte aleatório do alto está em AQ:736-761.
- **Sem corte, a sequência de hoje**: o `SplittableRandom` do prédio (AQ:47) não consome nada a mais. O teste compara os desenhos
  antes e depois, prédio a prédio, nas cidades sem queda e nos prédios não atingidos.

### 4.4 O chão: o passo `ObrasDaQueda`

- **Onde:** uma linha no `Estrada.place`, logo depois da Construcao (ES:154) e antes do Mobiliario (ES:157): o mesmo lugar em que hoje
  cai o entulho das explosões ("depois dos prédios (o entulho já caiu)", ES:155), e com a mesma regra do mobiliário que vem depois ("o
  poste estava lá antes de o entulho cair", MO:43-44).
- **Por que depois das ruas e dos prédios** (R6): se a vala viesse antes, a rua em cima dela viraria ponte com pilares (ES:217) e a
  fundação do prédio a encheria (CO:233-235).
- **No núcleo, a coluna é da queda:** limpa acima, enche abaixo e escreve o topo pela conta (`topo` e `marca`: o leito de entulho, o
  asfalto queimado, o chão do bioma revirado), como o ChaoDaQueda faz no ermo. O que o próprio chunk pôs ali antes (a rua, o canteiro,
  a árvore, o entulho das explosões) sai. Depois dele, no mesmo chunk, só o Mobiliario (a conta já tirou os objetos do núcleo, 4.5) e o
  ObrasDoMetro (a queda fica longe dos acessos e dos afundamentos, e a vala não desce ao túnel).
- **Fora do núcleo, os montes:** a altura sai da conta (como o `Desabamento.monte`, CO:156), e o bloco só entra em chão firme e na
  célula livre do próprio chunk (a regra do `monteNaRua`, CO:146-185). Nunca dentro de lote fora da faixa (CO:159, 489).
- **O contrato** (R5): o `ChaoDaMetropole` do mod Carros devolve o mesmo `topo` no núcleo; o `/dd aviao metropole contar` confere no
  mundo, coluna a coluna, nos chunks carregados (o "chao_no_mundo" das quedas do ermo, doc 12).

### 4.5 O que cruza a divisa do chunk (decidido na conta)

- **Os postes da rua e da avenida:** o braço passa até 2 blocos para o vizinho (ES:44) e o caído deita ao longo da rua; se o vizinho
  for gerado depois da vala, o braço ou o caído aparece por cima dela, e antes, não. A regra já existe para a ferrovia: o poste não
  nasce se o pé ou as colunas do caído encostam (`PassagensDaRodovia.apagaPoste`, usado na Estrada, ES:414, e nos Carros, no NoTrilho).
  A queda dá o `apagaPoste` dela pelo mesmo critério (o pé, o braço e o caído contra o núcleo e os montes) ou força o estado (TOCO,
  CAIDO para a frente do avião: o estudo irmão, F8); quem o lê é a Estrada e, nos Carros, o NoPoste (o carro batido no poste).
- **O mobiliário** (o semáforo com o braço sobre a rua, o abrigo, a placa): cada chunk escreve a parte dele (MO:40); a coluna do núcleo
  apagando meio objeto deixaria o resto no ar. A `Sinalizacao.daMetropole` lê a queda: o objeto que encosta no núcleo não nasce, o que
  fica perto nasce caído (os estados de hoje), e a faixa entra nas reservas dos carros (como o afundamento, SI:415-431).
- **As árvores:** a do canteiro é de uma coluna só (ES:286-301) e sai com a coluna; o "derrubar" de um vizinho só tira tronco (ES:549-571).
- **O resto já é de uma coluna:** a rua (ES:207-261), a rotatória (fora da faixa), o metrô (MO e ObrasDoMetro só no próprio chunk).

### 4.6 O mod Carros: os carros e o avião

- **O avião** (`QuedasNaMetropole`): o plano por queda, guardado como o Quedas (QU:70, 162-180: "get, calcular fora, putIfAbsent", até
  256), com as cenas de hoje (o destroçado, o partido, o cravado, a cauda de pé) numa `Avioes.Mesa` de fora do aeroporto (AV:413: o chão,
  a semente, o estado da cidade, a cor da companhia local e os desenhos dos prédios). O `ChaoDaMetropole` herda o `ChaoDosAvioes`
  (CDA:57-66): no núcleo, o `topo` da queda; no lote de um prédio cortado, o piso, e o desenho como colisão (o caso do hangar, AV:853-864,
  generalizado para vários prédios); fora disso, a coluna é proibida (como o ChaoDasQuedas). A peça no alto de um prédio (a cauda presa,
  o estudo irmão 14.4) é a mesma regra: a laje do andar cortado, lida no desenho (o nível 3 lê o Volume, como já faz no hangar).
- **No chunk** (o Estacionar): o avião da cidade entra junto com os aviões dos aeroportos e as quedas do ermo (o molde de EST:77-78), no
  laço das seções e das peças (EST:118-123), antes dos veículos do pátio; os montes e os miúdos, por último. Três linhas.
- **Os carros da faixa:** saem ANTES de nascer (G12). O filtro fica num lugar só, no Estacionar, sobre a lista inteira (a Frota, a
  rotatória, as vagas, a frente dos prédios): sai o carro cuja pegada encosta no núcleo ou num monte. As vagas dos estacionamentos já
  saem sozinhas, porque leem o desenho cortado ("sem nada de pé... nem no Volume", `Vagas.java`:196). O NoPoste usa o `apagaPoste` da
  queda (o carro batido num poste que não nasce, como no NoTrilho), e o NaCalcada a faixa (como as explosões, NC:161).
- **"Levando tudo com ele"** (proposta; o estudo irmão, 5): os carros tirados da faixa são uma conta pura (a Frota é pura), então dá para
  pô-los de novo como destroços jogados para a frente e para os lados (de lado, capotados, os amassados pesados de hoje), no laço das
  peças do avião; o carro queimado é arte nova (a ferrugem 4 e 5 é só dos aviões: `Carro.java`:20).

### 4.7 A ordem de leitura (sem ciclo)

| nível | quem | lê | quem lê |
|---|---|---|---|
| 0 | Povoados, Greide, Desgaste; o dado "tem queda" | — | todos; o `/dd` |
| 1 | Ferrovias | 0 | as plantas, as quedas |
| 1,5 | os sítios dos aeroportos (só se a queda vier na linha da pista: o estudo irmão, 14.2) | 0, 1 | a planta do aeroporto, as quedas do ermo e, nesse caso, a queda da cidade |
| 2 | PlantaDaMetropole (a grade, a rotatória, o metrô, os lotes, as explosões) | 0, 1 e o acesso do aeroporto (RO:487-498) | todos abaixo |
| 2,5 | **QuedaNaMetropole**, o passo 6 da planta | a planta pronta, a ficha dos prédios, o `Arquiteto.desabamento` e a tabela de portes; **nunca** um desenho, a sinalização, o QuedasDoMundo ou o mod Carros | o `Rodovias.volume`, a sinalização, os postes, o ObrasDaQueda, o mod Carros |
| 3 | o Volume (Arquiteto), a Sinalizacao, a Construcao, o ObrasDaQueda, o Mobiliario | 2 e 2,5 | a Construcao, o Mobiliario, o mod Carros |
| 3 (Carros) | QuedasNaMetropole; os filtros da Frota, do NoPoste e do NaCalcada | 2,5 e o Volume | o Estacionar |

As travas: o plano não lê o desenho (o desenho lê o plano); o plano não lê a sinalização (ela lê o plano); as Ruínas não leem os Carros;
a queda da cidade e a do ermo não se leem (G16).

### 4.8 A ordem no chunk (proposta)

Terraplenagem → os chãos do aeroporto, da queda do ermo e do terminal → a rotatória → a pista de terra → as ruas → os trilhos → os postes
(com o `apagaPoste` da queda) → a mobília do aeroporto → a Construcao (o desenho já cortado) → **ObrasDaQueda** (novo) → o Mobiliario (a
sinalização já sem o que a queda pega) → o ObrasDoMetro → DEPOIS: o Estacionar (os carros filtrados; o avião da cidade no laço dos
aviões; os miúdos e os montes por último).

### 4.9 Os sais e os canais

- **Ruínas:** um sal novo para a queda (do jeito dos outros, por exemplo `0xC1DA_DE5A_1700L`), sempre misturado com a semente da
  metrópole, e a faixa de canais **1700 a 1749**, numa tabela `CANAIS` com o teste de pares, como o QuedasDoMundo (QM:790). Livre:
  procurei constantes de canal de 1650 a 1799 nas Ruínas e nos Carros e não há nenhuma; as faixas usadas são 1000-1099 (a ferrovia e as
  obras do trilho), 1150-1199 (o terminal e as estações), 1200-1299 (o metrô), 1300-1399 (o aeroporto), 1400-1449 (as pistas de terra),
  1500-1549 (a rotatória) e 1600-1649 (as quedas do ermo). A planta da metrópole sorteia com a semente CRUA da metrópole (os canais 1 a 8
  e 30 em diante: PM:139-150, 242, 269-272, 613), da rua (PM:682-704) e do prédio (PM:634-639, 799-818, 907-919); a queda mistura a
  semente com o sal próprio, como a rotatória: os pares não se encontram.
- **Carros:** 0xCA77_0018 (a cena), 0xCA77_0019 (os carros jogados) e 0xCA77_001A (os montes e os miúdos), da faixa que o doc 13 deixou
  para as partes do M4A2 (doc 13:620). Conferido: em uso hoje estão 0x0001, 0x0002, 0x0004, 0x0006 a 0x0017, 0x0020 a 0x0022 e 0x0030.
- **O dado "tem queda"** sai antes de tudo e num canal só dele: sem queda, nenhum outro sorteio muda (R7).

### 4.10 Os guardados e a ordem dos chunks

- **A planta** guarda a queda (ela é calculada dentro do `computeIfAbsent` da planta, RO:476-479, sem tocar outro mapa; se a queda for
  ler o sítio do aeroporto, ele entra como argumento, pedido antes, como as rodovias da cidade já entram); o plano não tem efeito
  colateral (R3).
- **O desenho** acha o corte fora do `computeIfAbsent` (4.3); quando a lista de desenhos recomeça (4.000, RO:113), o refeito é igual.
- **O plano do avião** (Carros) guardado por queda; cada chunk põe só as células dele (EST:199-260).
- **O índice por chunk** (o que a queda tem perto do chunk), como o `porChunk` da sinalização (SI:208, 240): o passo de cada chunk custa o
  das colunas dele.
- **O teste da ordem:** o mesmo pedaço de cidade gerado chunk a chunk em ordens embaralhadas sai igual (o molde dos trens e das quedas).

### 4.11 O custo

| o quê | hoje (medido) | com a queda |
|---|---|---|
| o chão cru da planta | só nas esquinas (PM:203), ~2,1 ms cada (doc 08:774) | **+ 0** |
| a planta (conta pura) | ~5 ms (raio 460) a ~8 ms (raio 500 com o metrô), no relevo de mentira (doc 11:377) | + o plano da queda, só na cidade sorteada: estimativa abaixo de 10 ms, a medir (as outras pagam um dado) |
| a primeira visita da metrópole | 5,4 s (doc 08:843) | a mesma: a queda não mede o chão |
| a sinalização da metrópole | 120 a 135 ms (doc 08:888) | + um teste por objeto contra o índice da faixa |
| o desenho de um prédio atingido | sem medida achada | estimativa, a medir: o laço das explosões já varre a caixa (AQ:788-818); uma torre de 20 × 20 × 112 tem ~45.000 células, e com 20 a 40 pedaços de faixa por prédio são alguns ms; dezenas de prédios, menos de 0,2 s, espalhados pelos chunks |
| o plano do avião | a queda do ermo: 8 a 21 ms de conta e ~100 medidas do chão cru (até 724), o chunk que monta o plano até ~1,5 s; o chão inteiro, ~1.270 medidas por queda (doc 13 e doc 12, "Medido") | a mesma ordem de conta e **nenhuma medida**: estimativa abaixo de 50 ms |
| por chunk | o plano do metrô, ~0,05 ms por chunk (doc 11:377) | a mesma ordem |
| a memória | até 4.000 desenhos guardados (RO:113) | o mesmo teto; o plano da queda são listas pequenas |

O teste fica com tetos (como o das quedas do ermo): o plano da queda, o desenho do prédio atingido e o plano do avião, com a primeira
medida real fixando o número.

---

## 5. Um mod novo?

### 5.1 Viável: como seria

- **`devilsden_catastrofes`** (o id sem acento, [[ids-em-portugues]]), dependendo do núcleo, da Terra e das Ruínas; **não** dos Carros:
  os Carros leem a queda por uma interface das Ruínas, e o gráfico fica sem ciclo.
- **Sem feature nem modificação de bioma** (3.1, A1): as Ruínas ganham listas de registro, consultadas só na geração, muito depois de
  todo `onInitialize` (a ordem de registro não importa com um registrante só):
  - um registro de catástrofes da metrópole, chamado no passo 6 da planta;
  - o corte do prédio, pelo `Rodovias.volume`;
  - o passo das colunas, numa posição fixa do `Estrada.place` (não no gancho DEPOIS, cuja ordem entre mods não é garantida: G3);
  - o `apagaPoste`, o estado do objeto da sinalização e o `engole` dos carros.
- **O build** (doc 04, "Mod novo"): o `include` no `settings.gradle`, a pasta com `build.gradle` (as dependências `namedElements` e o
  chão de relevo dos testes, como os Carros: `testImplementation` da saída de teste das Ruínas) e o `fabric.mod.json` (só o
  `main`; nenhum bloco, nenhum cliente), o `loom.mods` e as dependências do `mods/dev/build.gradle`, e a tabela do doc 04.
- A documentação do Fabric achada pelo MCP não promete ordem entre os `onInitialize` dos mods; o projeto já trata como não garantida
  (ES:156, 159).

### 5.2 Por que não é melhor agora

| | dentro das Ruínas e dos Carros | mod novo |
|---|---|---|
| o corte do prédio, os postes, a sinalização, o passo das colunas | uma chamada direta em cada lugar | uma interface nas Ruínas em cada lugar (as mesmas mudanças, mais a interface) |
| o avião na cidade | no Carros, ao lado do Quedas, usando a mesa e as cenas, que são internas ao pacote (CDA:29, `CenasDosAvioes.java`:61, AV:364) | igual: o avião continua nos Carros, lendo a queda pela interface das Ruínas (o mod novo não pode depender dos Carros e ser lido por eles: seria um ciclo) |
| o que o mod novo teria | — | o plano da queda e o passo das colunas (duas classes) |
| a ordem | fixa, chamada de dentro | fixa também, mas por uma lista que precisa existir antes |
| os testes | os chãos de teste e a planta das Ruínas, direto | um terceiro projeto com a saída de teste das Ruínas no caminho |
| o precedente | o mesmo das quedas do ermo, já testado no build e no jogo | um terceiro jeito |
| tirar do pack | não dá sem mexer no código | dá (mas as interfaces ficam nas Ruínas) |

A regra do dono é "mods **separados que se conversam**" e "**próprios, do zero**" ([[ambientacao-e-a-base]]): mods nossos, não um mod
por recurso. Os aviões já são veículos do mod Carros ("os aviões são veículos do mod dos carros", doc 12:1440), e a cidade é das Ruínas.

### 5.3 A recomendação

Escrever dentro das Ruínas e dos Carros, com o lado das Ruínas atrás de uma interface pequena (`Catastrofe`: o corte, o topo e a marca, o
monte, o `apagaPoste`, o estado do objeto, o `engole`, o índice por chunk), com a `QuedaNaMetropole` como a primeira implementação. Se o
dono quiser o mod separado, ou quando chegarem as crateras do M5 (o roteiro prevê o mod `devilsden_crateras`, com "as zonas de
impacto, raras, que sobrescrevem as cidades", e o registro de zonas no núcleo: `docs/design/02-roteiro-capitulo-1.md`:20, 24 e 34-36), a
mudança é mover duas classes e registrar, sem reescrever os consumidores.

---

## 6. Os riscos, e como medir cada um

| risco | o que acontece | a defesa | a medida |
|---|---|---|---|
| o desenho decidido por quem pede primeiro (G8) | o prédio sai inteiro num chunk e cortado no vizinho | o corte achado dentro do `Rodovias.volume`, não na lista de quem chama | pedir o desenho pelo caminho dos Carros antes do da Construcao: o mesmo |
| a simulação caótica | o mesmo prédio "atingido" numa sessão e não noutra: a costura entre chunks de dias diferentes | StrictMath, o estado arredondado, as listas ordenadas | a entrada mexida em 1e-12 sai igual; duas contas, o mesmo resultado |
| o poste e o caído do vizinho dentro da faixa | o braço por cima da vala, conforme a ordem dos chunks | o `apagaPoste` da queda, no pé, no braço e no caído | nenhuma peça de poste nas colunas do núcleo e dos montes |
| a regra de limiar acordada (R6) | a ponte com pilares sobre a vala, a fundação enchendo a vala | o passo das colunas depois das ruas e da Construcao | o chão final, com e sem a queda, na divisa da faixa ([[../../../aprendizados/a-obra-nova-nao-acorda-o-limiar-pela-metade]]) |
| o avião batendo no ar | o golpe num alto que o sorteio do prédio já tirou | o prédio atingido sem o corte aleatório do alto | em todo golpe, a caixa do corte tem bloco sólido no desenho antes do corte |
| meio objeto no ar | o semáforo cortado pela coluna do núcleo | a sinalização lê a queda | nenhum bloco de mobiliário nas colunas do núcleo; nada solto |
| o chão do avião diferente do mundo | a peça boiando ou enterrada | um dono só para o núcleo (o passo das colunas) | o "chao_no_mundo" no jogo ([[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]) |
| o metrô | a vala abrindo o teto do túnel raso | fundo de no máximo 1 sobre o túnel (doc 11:99); longe dos acessos e dos afundamentos | o plano do metrô do chunk contra o fundo da vala |
| a cidade sem lugar | o "1 em 20" vira menos | 48 tentativas e o rasgo que encolhe | todas as cidades sorteadas dos mundos de teste com queda |
| as 19 de 20 mudarem | um defeito novo em todas as cidades | o dado em canal próprio; o corte nulo não consome sorteio | os desenhos e os carros de antes e de depois, iguais |
| a variedade | as cinco quedas do mundo parecidas | cada escolha sorteada por queda | a distribuição dos rumos, dos jeitos, das famílias e de onde para, no teste |
| a memória dos testes | o executor dos testes dos Carros já usa 1.536 MB (`mods/carros/build.gradle`) | soltar o que leu no fim de cada classe, como os outros | o pico do coletor no teste novo |

---

## 7. A fatia vertical e os testes (proposta)

**A fatia:** uma metrópole forçada pelo `/dd` (o sorteio ignorado), o jato largo, o rasante pela grade, as cinco classes de prédio do
estudo irmão, o passo das colunas, os carros filtrados e o avião nas cenas de hoje. Fotos de cima (abaixo das nuvens), da rua, do alto
cortado em linha e de dentro de um prédio rasgado; o `contar` com o "chao_no_mundo".

**Nas Ruínas** (conta pura, o chão de relevo dos testes):
- as cidades sem queda e os prédios não atingidos: os desenhos iguais aos de antes;
- toda cidade sorteada com queda; o núcleo e a borda dentro de raio − 24, fora da praça, dos acessos do metrô, dos afundamentos e das
  rodovias que chegam;
- nada solto nos prédios atingidos (o molde do ArquitetoTest) e nenhum baú no ar;
- a ordem dos chunks embaralhada: o mesmo mundo;
- os canais 1700 a 1749 únicos, e nenhum de outra tabela;
- a sensibilidade (1e-12) e a variedade (as distribuições).

**Nos Carros** (o molde do QuedasTest): nada flutua nem entra no chão da conta; nenhuma célula de avião dentro de bloco de prédio
(pelo desenho); nenhum carro na faixa; o carro batido só em poste que nasce; a tabela de portes das Ruínas confere com as famílias.

**No jogo:** `/dd aviao metropole ir` (as cenas) e `/dd aviao metropole contar RAIO` (as cidades da queda pelo dado, sem planta; com a
opção "plano", os prédios atingidos, o tamanho do rasgo, as medidas do chão cru, que devem ser zero, e o tempo).

---

## 8. Para o dono decidir (e a trava de coerência)

**A trava de coerência:** o estudo da destruição do M4A2 (`docs/design/estudos/m4a2/estudo-destruicao.md`:111) deixou o "avião contra
prédio da cidade" para depois porque ele "exige uma reserva nova na planta da metrópole, já aprovada e cara (5,4 s)". As medidas dizem
outra coisa: os 5,4 s são a primeira visita inteira ("a planta e o terreno em volta", doc 08:843), e a conta da planta, no relevo de
mentira (sem o custo do chão cru de verdade), leva ~5 a 8 ms (doc 11:377): o grosso é o chão cru e o terreno, e a queda não acrescenta
nenhum dos dois. E a técnica daqui não pede reserva: a queda vem depois da planta pronta e só estraga; os lotes e as ruas não mudam.

Para o dono (a recomendação do agente entre parênteses):
1. **Mod novo ou dentro dos mods de hoje?** (Dentro, com a porta aberta para separar; seção 5.) Em palavras simples: a queda mexe nos
   prédios, nas ruas e nos carros, que já moram nas Ruínas e nos Carros; um mod à parte teria de pedir licença a eles em cada ponto.
2. **O que a queda evita na primeira versão:** a rotatória, os acessos do metrô e a chegada das rodovias. (Evitar agora; o fim na
   rotatória do estudo irmão pede uma passada nova da rotatória, que pode vir depois.)
3. **O sorteio por cidade** (o "1 em 20" independente: 4,9 por mundo de teste na média, nenhuma em 0,7% dos mundos; ⛑ 10/10/2026, a
   crítica, 19: com as ~122 metrópoles do mundo de teste, ~6,1 por mundo, 6,2 medido na parte a, e nenhuma em ~0,2% dos mundos) **ou um
   por grupo de ~20 cidades** (mais uniforme). (O independente.)
4. **Os carros da faixa:** só somem, ou voltam jogados para a frente (sem arte nova), ou queimados (arte nova por tipo de carro). (Jogados.)

---

## Arquivos

- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\DevilsDenRuinas.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Estrada.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Rodovias.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Sinalizacao.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Mobiliario.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\QuedasDoMundo.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaMetropole.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Arquiteto.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Construcao.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Terraplenagem.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\DevilsDenCarros.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Estacionar.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Quedas.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Avioes.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\ChaoDosAvioes.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\ChaoDasQuedas.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\bloco\ParteDoCarro.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\m4a2h\estudo-destruicao.md (o estudo irmão)
