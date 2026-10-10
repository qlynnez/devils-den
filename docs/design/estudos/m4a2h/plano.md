---
title: Plano do M4A2h — a queda de avião dentro das metrópoles
atualizado: 10/10/2026
cobre: o plano que junta os três estudos do M4A2h (a técnica, a destruição, a cidade e o jogador) e resolve onde eles discordam; a arquitetura (sem mod novo, e por quê), o algoritmo (o sorteio, o caminho, a faixa, os prédios, o chão, o mobiliário, os carros, o avião), os números (propostas do agente, marcadas), as partes a, b, c, d e e com o que cada uma toca, os testes que devem poder falhar, as medidas, os comandos e os roteiros, os riscos e as duas perguntas ao dono; só leitura
---

# Plano do M4A2h: a queda de avião dentro das metrópoles

Data: 10/10/2026. Este plano junta os três estudos desta pasta e decide onde eles discordam. Nada do projeto foi editado e o jogo
não foi aberto. O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A queda de avião dentro das metrópoles", e na memória
[[queda-na-metropole]]: "quando a cidade já está de pé, simular realmente o avião caindo, levando tudo com ele e destruindo esse
cenário"; 1 em 20 metrópoles; o ermo fica como está; é o ajuste final do M4A2 antes do M4A3. **Tudo o que não cita o dono, o código,
um doc ou uma medida é proposta do agente**; nas tabelas de números, a coluna "de onde" diz qual é qual.

As referências usam a raiz `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`, com as abreviações:
- **Ruínas** (`mods\ruinas\src\main\java\com\devilsden\ruinas\`): **PM** `cidade\PlantaDaMetropole.java`; **AQ** `cidade\Arquiteto.java`;
  **CO** `cidade\Construcao.java`; **ES** `estrada\Estrada.java`; **RO** `estrada\Rodovias.java`; **SI** `estrada\Sinalizacao.java`;
  **QM** `estrada\QuedasDoMundo.java`; **AE** `povoado\Aeroportos.java`.
- **Carros** (`mods\carros\src\main\java\com\devilsden\carros\`): **EST** `Estacionar.java`; **QU** `Quedas.java`; **CDA**
  `ChaoDosAvioes.java`; **CDQ** `ChaoDasQuedas.java`; **CA** `CenasDosAvioes.java`; **CQ** `CenasDasQuedas.java`; **AV** `Avioes.java`;
  **PdV** `PinturasDeAviao.java`.
- Os docs da arquitetura: **doc 05** as ferramentas, **doc 08** as cidades, **doc 11** o metrô, **doc 12** os aeroportos, **doc 13** os aviões.
- Os estudos: **T** `estudo-tecnica.md`, **D** `estudo-destruicao.md`, **C** `estudo-cidade.md`, com o número da seção.

---

## 0. Resumo

**Para o dono, em palavras simples.** Em 1 de cada 20 metrópoles, um avião comercial grande caiu dentro da cidade. Ele entra baixo,
corta o alto das torres numa linha que desce, toca o chão e se arrasta pelas ruas e pelos quarteirões até parar, partido, num
cruzamento, num parque ou dentro de um prédio. Ficam os prédios cortados e arrasados, a rua rasgada, os carros jogados, os postes
caídos e o bairro em volta queimado. Cada queda é diferente: o jeito (três), o avião (quatro), o rumo, onde toca e onde para. Quem
chega a uma dessas cidades vê o rasgo logo na chegada em 4 a 7 de cada 10 vezes; quem visita 15 metrópoles acha uma com ~54% de
chance (C 3.3 e 6). **Não precisa de mod novo**: a queda mexe nos prédios, nas ruas e nos carros, que já moram nos mods
das Ruínas e dos Carros; um mod à parte teria de pedir licença a eles em cada ponto (seção 2.1).

**Para quem implementa:**
- "Depois que a cidade está de pé" quer dizer **depois que a PLANTA da metrópole está pronta**. A geração escreve um chunk de cada
  vez, cada um só nele e nos 8 vizinhos (MC `ChunkStatus.java`:171), e um prédio passa por vários chunks; por isso a queda é simulada
  em **conta pura, uma vez por cidade, sobre a planta pronta**, e cada chunk escreve a parte dele da cidade já destruída (T 0). Para
  o jogador é o mesmo que o avião ter caído na cidade pronta; para o código, é o único jeito de sair igual em qualquer ordem de chunks.
- **A arquitetura mista** (T 4): o plano da queda é o passo 6 da planta (QuedaNaMetropole, Ruínas); os prédios saem já cortados (o
  corte no Arquiteto, achado pelo `Rodovias.volume`); o chão da queda num passo novo do chunk (ObrasDaQueda, depois dos prédios e antes
  do mobiliário); os postes, o mobiliário e os carros decididos na conta; o avião no mod Carros (QuedasNaMetropole e ChaoDaMetropole),
  com as cenas que já existem.
- **O algoritmo** junta o caminho MEDIDO do estudo da cidade (o destroço principal num lugar aberto: 351 de 351 cidades acharam
  caminho com 48 tentativas, C 4.4) com a física do estudo da destruição (a silhueta do avião varrida pela linha, as asas que quebram,
  a força que acaba no chão e às vezes para o avião antes, dentro de um prédio).
- **Zero medida do chão cru**: dentro do raio − 24 o chão da metrópole é o da planta (PM:71, 320). A queda do ermo pede ~1.270
  medidas; a da cidade, nenhuma.
- **As partes**: **a** (o plano, conta pura) primeiro; depois **b** (os prédios), **c** (o chão e o mobiliário) e **d** (o avião e os
  carros) em paralelo; **e** (as ferramentas, o roteiro e a caixa); a integração (seção 5).
- **Duas perguntas ao dono** (seção 7): quantas por mundo (a trava de coerência) e o que é "muito destruída".

---

## 1. As divergências

### 1.1 A trava de coerência: quantas metrópoles há num mundo de teste (pergunta 1 ao dono)

| fonte | o que diz |
|---|---|
| o pedido, a resposta das opções e a memória [[queda-na-metropole]]; D F15 | "~98 metrópoles por mundo de teste, 37 das maiores"; "1 em 20: ~5 por mundo" (⛑ errado, a crítica, 19: são as linhas de baixo; a memória e o capítulo já trazem a correção, 10/10/2026) |
| o FerroviasTest (a saída do build de 09/10/2026, `TEST-com.devilsden.ruinas.povoado.FerroviasTest.xml`, conferida para este plano) | mundos 11, 22, 33, 44 e 55: **115, 132, 104, 136 e 122 metrópoles**, 609 em 5 mundos de 9.664 km², **121,8 por mundo** |
| o AeroportosTest e o PistasTest (doc 12, "Medido") | 126 e 123 por mundo |
| C 1, medido nas plantas de verdade | 46 com metrô por mundo (**37,4%**): o "37 das maiores" do texto parece ser a fração, não a contagem |

Com 1 em 20, são **~6,1 quedas por mundo de teste** (de 5,2 a 6,8 pelos cinco mundos; nenhuma em ~0,2% dos mundos, 0,95^122), não
~5. Para ~5, **1 em 24** (122/24 = 5,1). A frase "quem visita 15 metrópoles acha uma com ~55%" não depende de quantas há (1 − 0,95^15 =
53,7%; com 1 em 24, 47%). **O plano segue 1 em 20, a palavra do dono, até ele responder**; mudar é uma constante.

### 1.2 Onde os estudos discordam, e o que vale

| tema | uma versão | a outra | o que vale, e por quê |
|---|---|---|---|
| os canais das Ruínas | T 4.9: 1700 a 1749 | C F14: 1650 a 1699 | **1650 a 1699**: as duas faixas estão livres (conferido: nenhuma constante de canal de 1650 a 1799 nas Ruínas nem nos Carros; o 1700 de `Pistas.java`:144 é uma distância, não um canal), e esta fica colada à das quedas do ermo (1600 a 1649, QM:765-797) |
| onde o avião para | D 2.3: sai da força (o avião para quando ela acaba) | C 4.1: o destroço principal D escolhido antes, num lugar aberto, e a linha refeita para trás | **os dois**: o caminho é planejado de trás para frente até D (o do C, medido: sempre acha lugar, e as regras de longe de quê valem no caminho inteiro); a força do D decide se o avião para ANTES de D, no mesmo caminho já conferido (a parada dentro de um prédio). Nada sai do caminho conferido |
| o rumo | D 2.2: o rumo do jeito (a avenida, 20 a 70° da grade, qualquer) | C 4.3: 70% do centro para D ±30°, 30% livre (medido: só assim o avião corta as torres no ar) | **o do C no jeito pela grade**, com os 20 a 70° do D dentro da janela; o jeito pela avenida segue a avenida; o mergulho, qualquer |
| a descida | D 2.1: 5 a 10° (avenida), 7 a 14° (grade), 25 a 50° (mergulho) | C 4.3: 4 a 8° (medido: corta 16 prédios no voo contra 3 a 12 a 20°) | **4 a 8° na grade** (medido), 5 a 10° na avenida e 25 a 50° no mergulho (do D; a parte a mede os dois) |
| o comprimento do deslize | D 2.3: o arrasto de 40 a 240 pelo porte | C 4.1: de 70 a 250 pelo porte (o usado na medida) | **o do C**, que foi medido nas 351 cidades |
| como o corte entra nos prédios | C 5: como "explosões da queda" na lista da planta (seis leitores já reagem) | T 3.2 e D 3.2: uma forma nova (a silhueta), não esferas | **a forma nova** (T 3.2: a esfera do tamanho da asa arrasa uma bola de 60 blocos, empurra os objetos para longe do centro em vez de para a frente, não mexe no chão, e ~200 esferas fariam cada leitor olhar ~10 vezes mais). Os leitores que reagiriam às explosões perguntam à queda direto (3.7, 3.8) |
| o estrago de sorteio no prédio cortado | D 4.3: desligar o alto que cai, as feridas e o desabamento de um lado | T 4.3: desligar só o alto que cai | **o do T**: o desabamento de um lado é da ficha (AQ:964) e já é lido pela Construcao, pela sinalização e pelo NaCalcada para pôr o monte na rua; desligá-lo mudaria três leitores. O plano lê o mesmo desabamento e baixa o lado caído |
| onde entra o chão da queda no chunk | C 10: depois das ruas e ANTES dos prédios | T 4.4 e D 13: depois dos prédios e antes do mobiliário | **depois da Construcao e antes do Mobiliario** (ES:154-157): antes, a fundação do prédio encheria a vala (CO:229-235) e a rua em cima dela viraria ponte com o vão maior que 4 (ES:81) ([[../../../aprendizados/a-obra-nova-nao-acorda-o-limiar-pela-metade]]) |
| a cidade com aeroporto | D 2.2: em 50%, o rumo aponta para a cabeceira da pista ±25° | C 4.5: a pista fica de lado para a cidade; o destroço principal do lado do aeroporto | **o do C**: a pista é de lado para a cidade (AE:24, 498), o eixo dela não passa pela cidade |
| as famílias | D 3.1: largo 40, médio 30, turbo-hélice 20, regional 10 | C 3.4 (só para medir): 35, 35, 15, 15 | **o do D**: o largo e o turbo-hélice (os dois que não achavam lugar no ermo, 0 de 2 e 0 de 2 no teste_m4v: `docs/design/02-roteiro-capitulo-1.md`) somam 60% |
| os carros da faixa | C 5: o corredor nas reservas da Sinalizacao (a Frota desvia) | T 4.6: um filtro único no Estacionar, sobre todas as listas | **o filtro único**: pega também as vagas, a frente dos prédios, a calçada, o poste e as paleteiras, num lugar só |
| o fim na rotatória | D 7.3: ~10% do jeito pela avenida | T 4.2 e C 4.3: a rotatória fica de pé | **de pé na primeira versão**: o monumento ignora as explosões (AQ:68-70) e a rotatória é feita antes da queda (PM:243); terminar nela pede mexer no Monumentos, no NaRotatoria e na escada do metrô da praça. Fica para depois, se o dono pedir |
| o metrô | C 5: o sulco raso por cima; o afundamento da queda e o acesso entulhado como opção | T 4.2: longe dos acessos e dos afundamentos; o fundo de no máximo 1 sobre o túnel raso | **o do T** na primeira versão; o afundamento e o acesso entulhado ficam para depois |
| os comandos | T 7: `/dd aviao metropole ir` e `contar` | C 7: `/dd metropole queda ir`, `contar` e `/dd metropole quedas` | **debaixo de `/dd metropole`** (o C): a queda é da cidade; o `/dd aviao contar` ganha a parte das quedas nas metrópoles |
| a chave do mundo de teste | C 7: a propriedade `-Ddevilsden.quedaEmTodaMetropole` | T 7: "uma metrópole forçada pelo /dd" | **um passo do roteiro, só no mod dev** (que nunca entra no pack), antes de criar o mundo (5.6); um teste prova que, sem ele, o sorteio é o de 1 em 20 |
| o mod novo | os três: viável, não melhor agora | — | **dentro das Ruínas e dos Carros** (2.1). A interface `Catastrofe` do T 5.3 espera a segunda catástrofe (as crateras do M5): por ora, uma API pequena e listada (2.2) |
| o estado dos prédios tocados | D 4.3 e 6: o estado × 0,5 a 0,8 nos tocados e × 0,6 a 0,8 no bairro queimado | T: nenhuma mudança na ficha | **sem mudar a ficha na primeira versão**: o estado muda o desabamento que três leitores já leem; o "muito destruída" vem do corte, do bairro queimado e, se o dono quiser, do estado da cidade inteira (pergunta 2) |
| o plano lê o desenho? | T 4.3: nunca (o desenho lê o plano: seria um ciclo) | — | **o plano lê o desenho CRU** (antes do estrago) dos prédios do caminho escolhido (3.5): ele não lê o plano, então não há ciclo, e o golpe sai na forma de verdade (o recuo das torres escalonadas, o corpo da torre dentro do lote) |

### 1.3 Duas notas sobre números lidos

- **O "5,4 s" do M4A2** (T 8): `estudo-destruicao.md`:111 do M4A2 deixou o avião contra prédio para depois porque "exige uma reserva nova
  na planta da metrópole, já aprovada e cara (5,4 s)". Os 5,4 s são a primeira visita inteira (a planta e o terreno, doc 08,
  "Medido"), e a queda deste plano não pede reserva nenhuma: ela vem depois da planta e só estraga. Fica registrado; nada a decidir.
- **O custo da planta**: o doc 11 ("Medido") diz ~5 ms (raio 460) a ~8 ms (raio 500 com o metrô) no relevo de mentira; o programa do
  estudo da cidade mediu 61 ms na mediana (`caminho_final.txt`, o `PlantaDaMetropole.de` sozinho, nas rodovias de verdade dos mundos 11
  e 22). Não muda nenhuma decisão (a queda acrescenta ~1 ms de caminho); a parte a mede os dois do mesmo jeito e a integração corrige o
  doc que estiver errado.

---

## 2. A arquitetura

### 2.1 Mod novo? Não, e por quê

- **O corte tem de acontecer dentro do Arquiteto, antes do `desabar`** (AQ:72-73): é ali que o que ficou sem ligação desaba e vira
  entulho ([[../../../aprendizados/o-que-ficou-solto-desaba]]). Um mod de fora teria de refazer o prédio depois de pronto (D 13).
- **O chão da queda tem de rodar numa posição certa do chunk** (depois dos prédios, antes do mobiliário), e o Fabric não garante a
  ordem dos mods: por isso o mobiliário e o metrô são chamados de dentro do `Estrada.place` (ES:155-160). Um mod novo também teria de ser
  chamado de lá. Uma segunda feature cairia depois da Estrada (o id compara o caminho: `estrada` antes de `queda...`), depois dos
  carros já postos, e deixaria paredes invisíveis ao apagar o bloco do meio de um veículo (T 3.1).
- **Os pontos de contato** (o Arquiteto, os postes, a sinalização, o passo do chunk, os carros, as cenas do avião, que são internas ao
  pacote dos Carros: `Avioes.Mesa` é `static final class` sem `public`, AV:364) continuam nas Ruínas e nos Carros. O mod novo ficaria
  com duas classes e uma interface a manter em cada ponto (T 5.2).
- **O precedente** já testado no build e no jogo: as quedas do ermo (QuedasDoMundo e ChaoDaQueda nas Ruínas; Quedas e CenasDasQuedas
  nos Carros).
- **"O algoritmo novo"** são classes novas: `QuedaNaMetropole`, `FaixaDoAviao`, `ObrasDaQueda` e `Balanco` nas Ruínas;
  `QuedasNaMetropole` e `ChaoDaMetropole` nos Carros.
- **A porta aberta:** os leitores usam uma API pequena (2.2). Quando chegar a segunda catástrofe que reescreve a cidade (as crateras do
  M5: "as zonas de impacto, raras, que sobrescrevem as cidades", `docs/design/02-roteiro-capitulo-1.md`:24), a API vira interface e as
  duas classes podem ir para um mod próprio, sem reescrever os leitores.

### 2.2 As peças

| peça | onde | o que faz | parte |
|---|---|---|---|
| `QuedaNaMetropole` (nova) | Ruínas, `cidade` | o plano: o sorteio, o caminho, o passo, os golpes por prédio, o núcleo, os montes, o fogo, os destroços, o índice por chunk. A API (só conta pura): `corte(Predio)`, `topo(x, z)` e `marca(x, z)` no núcleo, `monte(x, z)`, `apagaPoste(Poste)`, `estadoDoPoste(Poste)`, `estadoDoObjeto(tipo, x, z)`, `engole(pegada)` para os carros, `pontos()` (os impactos), `destrocos()`, `porChunk(cx, cz)` | a |
| `FaixaDoAviao` (nova) | Ruínas, `cidade` | a silhueta de cada família (a tabela de medidas das Ruínas, 4.3) e a interseção das lâminas com uma caixa | a |
| o passo 6 da planta | PM, depois das explosões (PM:266-273) | o dado "tem queda" e, se tem, o plano; `queda()` (null nas outras); tira as explosões da cidade que encostam na faixa | a |
| o desenho cru | AQ | `desenhoCru(Predio)`: o desenho de AQ:51-66 com um `SplittableRandom` novo da semente (o mesmo do AQ:47), antes de qualquer estrago; o `projetar` passa a usar a mesma função (nenhum desenho muda) | a |
| `Rodovias.volume` | RO:500-505 | acha o corte do prédio ANTES do `computeIfAbsent` (a metrópole do círculo, o dado de nível 0, a queda da planta) e o passa ao Arquiteto; as 13 chamadas de hoje ficam como estão (T G8) | b |
| `Arquiteto.projetar(p, explosoes, corte)` | AQ:46-80 | o corte, a fuligem, o vidro, o núcleo vazio, o balanço (3.5); com corte nulo, a sequência de hoje | b |
| `Balanco` (nova) | Ruínas, `cidade` | o balanço e a fatia fina, só nos prédios que a queda tocou | b |
| `ObrasDaQueda` (nova) | Ruínas, `estrada`; uma linha no `Estrada.place` entre ES:154 e ES:157 | o chão do núcleo, as marcas, o fogo no chão e os montes (3.6) | c |
| os postes | ES:390-436 | `apagaPoste` e `estadoDoPoste` da queda, ao lado do da ferrovia (ES:414) | c |
| a sinalização da metrópole | SI:409-433 | o objeto no núcleo ou num monte não nasce; perto, nasce no estado forçado; a faixa de pedestre não é pintada no núcleo | c |
| `QuedasNaMetropole` e `ChaoDaMetropole` (novas) | Carros | o plano do avião (como QU) e o chão da cidade (herda CDA, como CDQ) | d |
| o Estacionar, o NoPoste, o NaCalcada | Carros | o avião no laço dos aviões (como EST:77-80), o filtro único dos carros, os carros jogados | d |
| as cenas | CA, CQ | o destroçado com a ordem da cidade (o `tDoPapel`, CA:2779, vira parâmetro); o cravado e o caiu do céu recebendo os pontos de impacto, não a `Queda` do ermo (CQ:60, 213) | d |
| os comandos e o roteiro | dev | `/dd metropole quedas`, `/dd metropole queda contar` e `ir`; a parte do `/dd aviao contar`; o passo `chave` do roteiro | a, e |

### 2.3 A ordem de leitura (sem ciclo)

| nível | quem | lê | quem lê |
|---|---|---|---|
| 0 | os Povoados, o Greide; o dado "tem queda" (a semente da metrópole) | — | todos; o `/dd metropole quedas` |
| 1 e 1,5 | as Ferrovias; os sítios dos aeroportos | 0 | a planta (o acesso do aeroporto já entra nela: RO:487-497) e, aqui, o lado e a classe do aeroporto |
| 2 | a planta da metrópole (as ruas, a rotatória, o metrô, os lotes, as explosões) | 0, 1 e 1,5 | todos abaixo |
| 2,5 | **QuedaNaMetropole**, o passo 6 da planta | a planta pronta, as fichas, o `Arquiteto.desabamento` (AQ:964), o desenho cru, a `FaixaDoAviao`; **nunca** o desenho final, a sinalização, o QuedasDoMundo ou o mod Carros | o `Rodovias.volume`, a sinalização, os postes, o ObrasDaQueda, o mod Carros |
| 3 | o Volume (Arquiteto), a Sinalizacao, a Construcao, o ObrasDaQueda, o Mobiliario | 2 e 2,5 | o mod Carros |
| 3 (Carros) | QuedasNaMetropole, ChaoDaMetropole, o filtro dos carros | 2,5 e os Volumes | o Estacionar |

As travas: o desenho cru não lê a queda; o plano não lê o desenho final nem a sinalização; as Ruínas não leem os Carros; a queda da
cidade e a do ermo não se leem (a do ermo fica a raio + 200 de toda metrópole: doc 12, "Longe de quê"). A queda é calculada dentro do
`computeIfAbsent` da planta (RO:476-479) sem tocar outro mapa; o sítio do aeroporto entra como argumento, pedido antes, como as rodovias
(um `computeIfAbsent` nunca chama outro no mesmo mapa: o "Recursive update" de RO:114-117).

### 2.4 A ordem no chunk

Terraplenagem → os chãos do aeroporto, da queda do ermo e do terminal → a rotatória → a pista de terra → as ruas → os trilhos → os
postes (com o `apagaPoste` e o estado da queda) → a mobília do aeroporto → a Construcao (os prédios já cortados) → **ObrasDaQueda**
(novo) → o Mobiliario (a sinalização já sem o que a queda pega) → o ObrasDoMetro → os ganchos DEPOIS: o Estacionar (os carros filtrados;
o avião da cidade no laço dos aviões; os jogados; os miúdos e os montes por último). É a ordem de ES:127-163 com uma linha a mais.

### 2.5 Os sorteios

- **Ruínas:** o sal `SAL_QUEDA_NA_METROPOLE` (um valor novo, conferido único entre os sais das Ruínas), sempre misturado com a semente
  da metrópole, e os canais **1650 a 1699** numa tabela `CANAIS` com o teste de pares, como QM:790. O **1650 é o dado "tem queda"**,
  sozinho, tirado antes de tudo: sem a queda, nenhum outro sorteio da cidade muda. A parte a **reserva na tabela os canais das partes b e
  c** (proposta: 1650 a 1669 o plano, 1670 a 1679 os prédios, 1680 a 1689 o chão e o mobiliário, 1690 a 1699 de reserva): assim b e c
  não editam a tabela e não brigam no merge.
- **Carros:** `0xCA77_0018` (a cena), `0xCA77_0019` (os carros jogados) e `0xCA77_001A` (os montes e os miúdos), da faixa livre que o
  doc 13 deixou (doc 13, "Os aviões caídos fora dos aeroportos"; conferido: em uso 0x0001, 0x0002, 0x0004, 0x0006 a 0x0017, 0x0020 a
  0x0022 e 0x0030).
- **Tudo é sorteado antes de conferir**, e cada tentativa de caminho tem os sorteios dela (o molde das quedas do ermo): a sequência não
  muda se um lugar não serve.

### 2.6 O determinismo e os guardados

- **A conta passo a passo amplifica diferenças mínimas** (um bit muda se a asa quebra num prédio ou no seguinte, e o chunk gerado
  amanhã não casaria com o de hoje: T 4.2). Por isso: seno e cosseno pelo `StrictMath` (como QM:261-262); o estado arredondado a cada
  passo (a posição em 1/256 de bloco, o ângulo em 1/4.096 de radiano, a força em inteiro) e toda decisão de limiar sobre o
  arredondado; nenhuma iteração de `HashMap` ou `HashSet` decide nada (listas ordenadas pela semente do prédio).
- **A planta** guarda a queda (o mapa das metrópoles, RO:103); **o desenho** acha o corte fora do `computeIfAbsent` dos volumes (RO:500),
  e quando a lista recomeça (4.000, RO:113) o refeito é igual; **o plano do avião** fica guardado por queda no Carros (até 256, como
  QU:169); **o índice por chunk** (o que a queda tem perto de cada chunk) faz o passo de cada chunk custar o das colunas dele.

---

## 3. O algoritmo

### 3.1 Quem tem

- O dado "tem queda" (canal 1650) contra a chance (4.1): só a ficha da cidade, como a pista de terra (C 3.1). Todas as metrópoles
  concorrem igual: o dono escolheu "1 em 20 metrópoles" de todas (pesar pelo tamanho, C 3.2, fica fora).
- **A sorteada sempre tem a queda**: até 48 tentativas de caminho (QM:554), cada uma com os seus sorteios. Medido no C: 351 de 351
  acharam, a que achou foi a 3ª na mediana e a 26ª no pior caso. Uma cidade "sem lugar" é um defeito que a contagem mostra, não um
  silêncio.

### 3.2 O avião

- A família pela mistura geral (4.1); o teco-teco e o bimotor nunca (pequenos demais para a catástrofe; os deles ficam no ermo e nas
  pistas de terra). **Na cidade com aeroporto** (raio 492 ou mais, AE:50: ~20% das metrópoles), em metade das quedas o avião é do
  aeroporto: a mistura do acidente da planta sem o teco-teco (QM:583-589) e o destroço principal do lado do aeroporto (3.3).
- **O comprimento e a envergadura** (a ponta curta ou longa do jato largo; os comprimentos de cada família) são sorteados nas Ruínas,
  porque a faixa depende deles, e passados ao Carros, que monta a ficha com eles (hoje o Carros sorteia a ficha pelo sal da cena,
  o `SAL_CENA`, QU:54). A pintura e o desgaste continuam no Carros.
- **A tabela de medidas das Ruínas** (`FaixaDoAviao`, 4.3): a meia envergadura por variante, o diâmetro e a altura do eixo da
  fuselagem, a posição e o diâmetro dos motores, a asa baixa ou alta, o diedro, a altura da deriva e os comprimentos. As Ruínas não
  leem o Carros (o porte é só o nome: QM:581-582); um teste do Carros confere a tabela contra os modelos das famílias.

### 3.3 O jeito e o caminho

Os sorteios saem nesta ordem, todos antes de conferir:
1. **O jeito:** pela avenida, pela grade ou o mergulho (4.2).
2. **O destroço principal planejado (D):** um lugar aberto a 0,15 a 0,65 do raio: o cruzamento de duas avenidas, o de uma avenida com
   uma rua, ou um parque ou estacionamento (os quarteirões inteiros), pela chance entre os tipos que a cidade tem ali (C 4.2: 8, 36 e 2
   candidatos por cidade na mediana). No jeito pela avenida, um cruzamento da avenida escolhida. Na cidade com aeroporto, na metade das
   quedas, D do lado do aeroporto: o rumo do centro para D a até ±60° do rumo do centro para a cerca (C 4.5; a pista é de lado para a
   cidade, AE:24).
3. **O rumo:** na grade, 70% "pelo lado do centro" (o rumo do centro para D ±30°: assim a linha corta as torres do miolo, 4 de 10
   andares ou mais na mediana, contra 0 com o rumo livre, C 4.3) e 30% livre (para não virar padrão), sempre de 20 a 70° das linhas da
   grade (D 2.2); na avenida, ao longo dela, para fora do centro, torto de 4 a 12° (reto demais vira trilho de bonde: D 2.2); no
   mergulho, qualquer um.
4. **A descida e a rolagem** (4.2).
5. **O toque (T):** D menos o deslize, pelo porte (4.2); no mergulho, T é D (a cratera), e o campo de peças vai para a frente.
6. **A entrada (E):** de T para trás, subindo no ângulo da descida, até passar de 130 acima do chão ou sair do círculo (C 4.1; medido:
   a linha entra pela borda a ~50 blocos do chão, de 34 a 71).
7. **As conferências** (longe de quê; a de cada linha recusa a tentativa):

| regra | por quê | recusas medidas (C 4.4: 1.468 tentativas em 351 cidades) |
|---|---|---|
| o núcleo, a borda e os montes até o raio − 24 (PM:71) | fora disso o chão volta ao natural e pediria o chão cru | 0 com o rumo pelo centro |
| o deslize fora do quadrado da praça + 4 (PM:62) | a rotatória, o monumento, os carros do anel, a escada da estação da praça | 751 |
| o voo sobre a praça só a 25 ou mais acima do chão | o monumento de até 17 (doc 08, "A rotatória do centro") | 246 |
| o deslize a 12 ou mais de toda caixa de estação do metrô | a estação fica a 2 ou 3 do asfalto | 120 |
| nada nas reservas dos acessos do metrô (PM:256-259) nem nos afundamentos | a escada e o funil são do ObrasDoMetro (T 4.2) | não medido (o deslize tocava um acesso em 8% das cidades com metrô: C 5) |
| a cratera a 3 ou mais de toda linha do metrô; sobre a linha rasa, o sulco com 1 de fundo | o teto do túnel raso fica 2 ou mais abaixo do asfalto (doc 11, "As faixas") | — |
| longe do pedaço de pé das rodovias que chegam (o encontro na primeira rua) | a PARE e as placas da rodovia são de outra conta (SI) | — |
| nos rasantes, 2 prédios ou mais acima do térreo antes de T, e o primeiro toque de 12 a 70 acima da rua | senão a linha não se lê (D 2.2) | não medido |

Fora da primeira versão (cada uma pode voltar se o dono pedir): o fim na rotatória (D 7.3), o afundamento da queda no metrô e o acesso
entulhado (C 5), e a trilha de peças antes da cidade (C 6 e D 14.7: o dono disse que o ermo fica como está).

### 3.4 A faixa e o passo

- **O avião é um conjunto de lâminas presas ao rumo** (D 3.2; T 4.2), giradas pela rolagem: a fuselagem (o círculo do diâmetro, mais 1
  de casca); a asa baixa dos jatos (da barriga para cima, a fenda de 3 de alto na raiz a 1 na ponta, subindo com o diedro) ou a asa alta
  do turbo-hélice (em cima da coroa); os motores (o disco da nacele mais 1); a deriva (1 de cada lado do eixo, da coroa até a altura
  total). **No miolo sai tudo, o aço também; na casca, o `cortar`** (AQ:1325: o concreto cai e o aço fica): a regra das explosões
  (AQ:788-813) com outra forma.
- **O passo** é de 1 bloco ao longo da linha. Os prédios candidatos saem de um índice em grade (quadrados de 16), numa ordem fixa; a
  interseção de cada lâmina com cada prédio é o GOLPE, guardado no corte do prédio.
- **As asas quebram** onde os blocos que cada uma arrancou passam da resistência W dela (nunca mais para dentro que o motor + 2); a
  parte de fora vira um destroço (onde soltou e onde cai), e a faixa daquele lado encolhe. Em T, cada asa que sobrou quebra na raiz em
  50%. O motor sai em T ou quando bate num prédio na altura dele (D 3.2).
- **A força só se gasta no chão** (proposta deste plano, para o avião nunca parar no ar): no voo, a ~75 m/s, ele atravessa (400 blocos
  em ~5 s: D 2.2); o que corta no ar só quebra as asas e solta os motores. De T em diante, cada bloco sólido do miolo custa 1, da casca
  0,5, e cada bloco andado custa o atrito (4.3). **O avião para em S: D, ou antes, onde a força acabar.** Se S cai dentro de um prédio,
  é a parada no prédio (o nariz e a frente da fuselagem de 10 a 25 blocos para dentro do térreo, a fachada de cima desabada sobre eles:
  D 2.3). A força se calibra pelos alvos (4.3), não pelo palpite.
- **Os blocos contados são os do desenho cru** (3.5) dos prédios do caminho escolhido.
- **A saída:** a linha (os pontos com a altura e a largura), os golpes por prédio, os destroços, S e o rumo final, o fogo (o centro no
  tonel da asa, o raio), o bairro queimado, os pontos de impacto (a bacia em T, a cratera), o NÚCLEO (onde o Carros pode pôr peça: a
  faixa no chão de T a S, o assento de S, os pontos das peças soltas) com a borda, e os montes.
- **As explosões da cidade** cuja esfera encosta na faixa varrida ou no núcleo saem da lista da planta, só nessa cidade (D 9: elas
  borrariam a linha); as outras não mudam (o filtro de uma lista pronta).

### 3.5 Os prédios

- **O desenho cru** (proposta deste plano): o plano lê o desenho de antes do estrago dos prédios que o caminho escolhido cruza (algumas
  dezenas). O primeiro toque, a classe de cada prédio e a força saem da forma de verdade: o recuo das torres escalonadas (40% das torres
  de 12 andares ou mais, `PrediosDaMetropole.java`:47), o corpo da torre dentro do lote, a praça em volta. As 48 tentativas usam só as
  caixas e os andares da ficha (baratas: ~1 ms por cidade, C 9); só a escolhida lê os desenhos. Plano B, se o custo passar do teto: só as
  caixas, e o teste do "golpe no ar" (5.3) diz quanto se perde.
- **As cinco classes** (D 4.1): A, só o sopro (o vidro); B, o alto cortado; C, o rasgo nos andares; D, o arrasado (a faixa da fuselagem
  a até 4 do piso: ao piso, com a fundação e o monte que transborda para a frente); E, só a asa (a fenda na fachada, às vezes a quina
  decepada). Os limites estão em 4.4.
- **A regra do fundo** (proposta deste plano): o rasgo (C) com os andares de cima de pé só num prédio de até 20 de fundo ao longo da
  linha (o fundo máximo dos lotes de rua, PM:67). Na torre de quarteirão inteiro (16 a 28 andares), o rasgo vira B: tudo acima do fundo
  da faixa, dentro da largura dela, sai. Assim o avião atravessa e nunca fica preso no alto de uma torre.
- **A silhueta na fachada** (o desenho inteiro do avião no primeiro rasgo): só no primeiro C da queda, em ~50% das quedas (D 4.1).
- **No prédio cortado, o "alto que caiu" do sorteio dele fica desligado** (AQ:736-761; T 4.3): senão o golpe a 80 blocos cairia num
  alto que o sorteio já tirou. As feridas e o desabamento de um lado continuam (1.2); o plano baixa o lado caído pelo mesmo
  `Arquiteto.desabamento`.
- **A ordem no Arquiteto:** o desenho → o `estragar` de hoje (sem o alto, se cortado) → o corte (o miolo e a casca) → a fuligem e o
  vidro → o núcleo vazio (as colunas do núcleo do chão que caem no lote ficam AR do y 0 para cima) → o `desabar` (AQ:1372) → o balanço
  → o núcleo vazio de novo → o monte do lote, o entulho dentro, as bombas, os guardados (AQ:74-79). **Sem corte, a sequência de hoje**,
  sem nenhum sorteio a mais.
- **O balanço e a fatia fina** (regra nova, D 4.2, só nos prédios que a queda tocou): o concreto a mais de 4 blocos de um apoio cai; o
  aço, a mais de 6; a parede de 1 de espessura sozinha mais alta que 12 desce até 8; o que cai vira entulho como no `desabar`. É o
  limite "ligado não é firme" da lição [[../../../aprendizados/o-que-ficou-solto-desaba]].
- **O fogo nas fachadas** sobe das aberturas ([[../../../aprendizados/a-mancha-grande-vira-pele-de-onca]]): as plumas, a borda de cima
  dos rasgos e a coroa dos altos cortados (4.6), com `Peca.QUEIMADO` (vira o concreto queimado: CO:364). Plano B (D 8): um bloco de
  parede queimada, com a textura por código, se a casa de tijolo ou de reboco ler errado nas fotos.
- **O vidro** pela distância da faixa e do fogo (4.4).
- **O bairro queimado** (D 6): os prédios a até o raio dele, sem corte, perdem telhados e toldos e ganham plumas e vidro vazio (4.6),
  sem mudar a ficha (1.2).
- **O loot:** o guardado fica com a chance de hoje (0,45 + 0,55 × estado, AQ:1207) e vem depois do corte: nenhum baú no ar. As malas do
  avião ficam sem loot até o overhaul ([[loot-overhaul-futuro]]).

### 3.6 O chão: o passo ObrasDaQueda

- **Onde:** uma linha no `Estrada.place`, depois da Construcao (ES:154) e antes do Mobiliario (ES:157): o mesmo lugar em que hoje já
  caiu o entulho das explosões.
- **No núcleo, a coluna é da queda:** limpa acima, enche abaixo e escreve o topo pela conta: a base (o asfalto, onde era rua; o chão
  da planta, PM:320, fora dela) mais a marca (o sulco, os riscos, a bacia em T, a cratera, a terra empurrada: 4.5). O que o próprio
  chunk pôs ali antes (a rua, o canteiro, a árvore, o entulho das explosões) sai. Onde o Carros pode pôr peça, só bloco inteiro; a laje
  de asfalto rachado só na borda.
- **Os materiais:** o `asfalto_rachado` onde era rua, com a faixa pintada apagada; a terra revirada do bioma no sulco e na beira dele
  (`Piso.aterro`); o `concreto_queimado` e o `chao_queimado` a até o raio do fogo, com a beira pelo ruído; o rastro do combustível; a
  calçada sem a laje de cima; o canteiro esmagado (D 5.1).
- **Fora do núcleo, os montes** (D 5.2): o alto que caiu para a frente (a fórmula do `Desabamento.monte`, AQ:876, com o segmento
  atravessado ao rumo), o arrasado que transborda e a saída do rasgo. A altura sai da conta; o bloco só entra em chão firme, perto do
  nível do pé do prédio (a regra de CO:163) e nas colunas do próprio chunk, nunca num lote intocado (CO:489).
- **A idade** (D 9): o sulco coberto pelo bioma em 20 a 40% do comprimento, em trechos; a areia de um lado só (um vento por cidade);
  nada fresco.
- **O contrato:** o `ChaoDaMetropole` do Carros devolve o mesmo topo, pela mesma função pura (`QuedaNaMetropole.topo`); no jogo, o
  "no_mundo" do `/dd metropole queda contar` confere coluna a coluna nos chunks carregados (o "chao_no_mundo" das quedas do ermo:
  [[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]).

### 3.7 O que cruza a divisa do chunk (decidido na conta)

- **Os postes das ruas** (ES:390-436): o braço passa até 2 blocos para o vizinho e o caído deita ao longo da rua; se o vizinho fosse
  gerado depois da vala, o braço ficaria por cima dela, e antes não. Por isso `apagaPoste` da queda, ao lado do da ferrovia (ES:414): o
  poste cujo pé, braço ou caído encosta no núcleo ou num monte não nasce. Perto (a faixa da asa baixa, o raio do fogo), nasce no estado
  forçado (4.8), com o caído deitado para fora do núcleo. O NoPoste do Carros lê o mesmo (o carro batido só em poste que nasce, como o
  NoTrilho faz com a ferrovia).
- **O mobiliário** (o semáforo com o braço sobre a rua, o abrigo, a placa, o bicicletário): cada chunk escreve a parte dele, e a coluna do
  núcleo apagando meio objeto deixaria o resto no ar. A `Sinalizacao.daMetropole` lê a queda: o objeto que encosta no núcleo ou num monte
  não nasce; o que fica perto nasce num estado que já existe (4.8); a faixa de pedestre não é pintada no núcleo. Nenhum bloco novo.
- **As árvores:** a do canteiro é de uma coluna só (ES:286-301) e sai com a coluna; a do lote está no Volume
  ([[../../../aprendizados/quem-corta-o-terreno-derruba-a-arvore]]).
- **O resto já é de uma coluna:** a rua, a rotatória (fora da faixa), o metrô.

### 3.8 Os carros

- **O filtro único no Estacionar:** sobre a lista inteira (a Frota, a rotatória, as vagas, a frente dos prédios, as paleteiras), sai o
  carro cuja pegada encosta no núcleo ou num monte, antes de pôr. Depois não dá: o bloco do meio do carro da rua entra sempre
  (EST:89-110) e o pedaço é invisível, só colisão. As vagas dos estacionamentos cortados já saem sozinhas, porque leem o Volume cortado
  (`Vagas.java`:196). O NaCalcada (as motos e as bicicletas) lê o núcleo, como já lê as explosões.
- **Os jogados** ("levando tudo com ele"): dos carros da Frota que a queda tirou (a Frota é conta pura), uma parte volta como destroço,
  empurrada na frente do nariz ou jogada de lado, nas poses de hoje (de lado, capotado, na diagonal só com apoio) e com os amassados
  pesados; a até o raio do fogo, **o queimado barato, sem arte nova**: a cor pelo `PinturasDeAviao.queimada` (PdV:271), a ferrugem 3,
  sem vidro, só os aros (os campos que o `Carro` já tem); o ônibus do ponto, tombado. Nenhum carro dentro do sulco. Os números em 4.8.

### 3.9 O avião

- **QuedasNaMetropole** (Carros, nível 3): o plano por queda, guardado, com as cenas de hoje numa `Avioes.Mesa` de fora do aeroporto e
  o chão **ChaoDaMetropole** (herda o CDA, como o CDQ): no núcleo, o topo da conta; no lote de um prédio cortado, o piso do andar aberto
  pelo Volume, e o desenho como colisão (o caso do hangar, AV:1109, para vários prédios); fora disso, a coluna é proibida.
- **A cena pelo jeito:** pela grade, o destroçado (CA:2796) do primeiro toque a S com a ordem da cidade (4.7: os motores jogados para a
  frente, a cauda ficando para trás; hoje o `tDoPapel`, CA:2779, põe os motores no começo, e vira parâmetro); pela avenida, o partido
  (CA:2247) em S, com as asas de fora já soltas nas fachadas e os motores à frente; no mergulho, o nariz cravado (CQ:60) em 50% ou o
  caiu do céu (CQ:213) em 50%; na parada no prédio, a frente da fuselagem dentro do térreo. O cravado e o caiu do céu passam a receber
  os pontos de impacto (`QuedasDoMundo.Ponto`, público), não a `Queda` do ermo; o ermo sai igual (provado: 5.5).
- **A cauda** (D 7.1 e 7.2): de pé, deitada, ou presa num prédio de alto cortado de 3 a 8 andares antes de T, deitada pelos 3 pontos de
  baixo na laje que ficou (a firmeza lida no Volume); se a laje não serve, deitada.
- **As peças, os miúdos, o fogo, a pintura:** os números em 4.7; o lado de cada peça é o σ = 3 + 0,08·d de hoje cortado na meia largura
  da faixa ali (as peças não voam para dentro dos quarteirões intactos); o fogo põe o tonel da asa no centro e o queimado (a camada 5)
  a até o raio; a pintura é a da companhia da cidade ou do aeroporto, como nas cenas de hoje; meio cobertas como no ermo (QU:57), em
  metade das vezes de entulho no lugar da areia (D 9).

### 3.10 O que nunca entra

Nenhum bloco de água nem dos 4 líquidos do ermo ([[agua-nao-gerada]], [[liquidos-do-ermo]]); nenhum bloco de fogo, lava, fogueira ou
magma (o fogo do jogo é vivo); nenhuma entidade nem mob ([[sem-mobs-comuns]]: o avião e os carros são blocos com BlockEntity); nada fora
do círculo da cidade; nada nas outras 19 de cada 20 cidades. A arte é a que existe ([[arte-texturas-e-modelos]]): nenhum bloco ou
textura novos na primeira versão.

---

## 4. Os números

"D", "C" e "T" com a seção são os estudos; "proposta" é deste plano; código e docs pela referência. Todos os números que não são do
dono são para calibrar no teste e julgar nas fotos.

### 4.1 O sorteio e o avião

| o quê | valor | de onde |
|---|---|---|
| a chance | **1 em 20** de todas as metrópoles (~6,1 por mundo de teste) | o dono, 10/10/2026; a pergunta 1 (1 em 24, ~5,1) |
| o dado | canal 1650, `SAL_QUEDA_NA_METROPOLE` com a semente da metrópole | proposta (C 3.1) |
| as tentativas de caminho | 48 | QM:554; C 4.4 (351 de 351) |
| a família (a mistura geral) | jato largo 40%, jato médio 30%, turbo-hélice 20%, jato regional 10% | D 3.1 |
| a cidade com aeroporto | metade das quedas dela: a família do aeroporto (o regional: turbo-hélice 40, jato regional 29, médio 31; o internacional: médio 50, largo 50) e D do lado do aeroporto (±60°) | proposta, sobre QM:583-589 sem o teco-teco e C 4.5 |
| o comprimento e a envergadura | os de cada família, sorteados igual | proposta (as variantes do doc 13) |

### 4.2 O jeito e o caminho

| jeito | chance | descida | rumo | D | depois de T |
|---|---|---|---|---|---|
| pela avenida ("o piloto tentou a avenida") | 35% | 5 a 10° | ao longo da avenida, para fora do centro, torto de 4 a 12° | um cruzamento da avenida | o deslize |
| pela grade (atravessa os quarteirões) | 45% | **4 a 8°** (medido, C 4.3) | 70% do centro para D ±30°, 30% livre; de 20 a 70° da grade | um lugar aberto | o deslize |
| o mergulho (a queda íngreme) | 20% | 25 a 50° | qualquer | um lugar aberto (a cratera) | o campo de 40 a 120 para a frente |

| o quê | valor | de onde |
|---|---|---|
| D | a 0,15 a 0,65 do raio; avenida com avenida 50, avenida com rua 30, parque ou estacionamento 20 (saíram 56/38/6) | C 4.2 |
| o deslize (de T a D) | turbo-hélice 70 a 150, regional 90 a 180, médio 110 a 220, largo 130 a 250 | C 4.1 |
| a rolagem | 0 a 20°, o lado sorteado, nos rasantes | D 2.2 |
| o primeiro toque, nos rasantes | 12 a 70 acima da rua, com 2 prédios ou mais acima do térreo antes de T | D 2.2 |
| a linha na borda do círculo | ~50 acima do chão (34 a 71) | medido, C 6 |
| as medidas do caminho recomendado | ~630 blocos dentro do círculo (488 no voo, 146 no deslize); 34 prédios tocados (22 a 56; 4,5% da cidade); 4 torres de 10 andares ou mais cortadas no voo e 3 no deslize; o mais alto, 23 andares | medido, C 4.3 e 6 (com o rumo pelo centro e 4 a 8°) |

### 4.3 A faixa e a força

| | turbo-hélice | jato regional | jato médio | jato largo | de onde |
|---|---|---|---|---|---|
| meia envergadura | 13,5 | ~12,75 | ~17 a 17,9 | 23,7 (curta) ou 30,2 (longa) | D 3.1 (doc 13) |
| fuselagem, diâmetro | ~2,9 | 3,19 | ~3,9 | 5,63 (o eixo a 5,5 do chão) | D 3.1 |
| motores, do eixo | ±4,1, na asa alta | ±4,0 | ±5,75 | ±9,34 | D 3.1 (as famílias do Carros) |
| altura com a deriva | 7,65 | ~9,7 | ~11,8 | ~16,8 | D 3.1 |
| a força F | 2.000 a 3.000 | 2.500 a 3.500 | 4.500 a 6.500 | 8.000 a 12.000 | D 2.3 (ponto de partida) |
| o atrito, por bloco no chão | 10 | 12 | 18 | 28 | D 2.3 |
| a resistência de cada asa W | 120 | 120 | 200 | 350 | D 2.3 |

O custo: 1 por bloco sólido do miolo, 0,5 da casca (D 2.3). **Os alvos que calibram F** (proposta): S = D em 65 a 85% das quedas dos
rasantes; S dentro de um prédio em 10 a 20% (a parada no prédio, D 2.3); o resto, parado antes, na rua. A asa quebra nunca mais para
dentro que o motor + 2; em T, cada asa que sobrou quebra na raiz em 50% (D 3.2).

### 4.4 Os prédios

| o quê | valor | de onde |
|---|---|---|
| A, só o sopro | a faixa passa de 1 a 6 acima, ou até 30 de lado | D 4.1 |
| B, o alto cortado | o topo da faixa ≥ o alto > o fundo da faixa; a borda com ±1 de ruído em trechos de 2 a 4; o aço para fora 1 a 4; em 30% das colunas da borda, 1 a 3 de viga deitada no rumo | D 4.1 |
| C, o rasgo | o alto > o topo da faixa, **num prédio de até 20 de fundo ao longo da linha** (senão vira B); o colapso parcial pelo balanço | D 4.1; o fundo, proposta (PM:67) |
| D, o arrasado | o fundo da faixa da fuselagem a até 4 do piso: a faixa da fuselagem + 3 a 6 de cada lado ao piso | D 4.1 |
| E, só a asa | a fenda de 1 a 3 de alto | D 4.1 |
| **o E sem armação é um arrasado** | na casa, na lojinha (a loja, a farmácia, a conveniência), na igreja e no muro, sem aço, a fenda da asa separa o prédio e ele cai: o plano o classifica como D, o arrasado da asa (`Corte.separado`), e tira o lote inteiro do fundo da fenda para cima; o núcleo, os montes e os lugares das peças seguem a classe. Com armação, fica E (os andares de cima presos no aço) | a crítica, 1 (escrito na segunda revisão da parte a, 10/10/2026) |
| a silhueta na fachada | ~50% das quedas, só o primeiro rasgo | D 4.1 |
| o balanço; a fatia fina | concreto 4, aço 6; parede sozinha > 12 desce até 8 | D 4.2 |
| o vidro | na faixa e até 6 dela, vazio 70 / quebrado 30; no raio do fogo, o mesmo; até 20 a 40 da linha, inteiro 10 / quebrado 40 / vazio 50; além, o da cidade | D 4.3 |
| os alvos (rasantes) | prédios tocados: turbo e regional 7 a 20, médio 12 a 32, largo 18 a 45; arrasados 1 a 5, 3 a 8, 4 a 12; altos cortados 2 a 5, 2 a 6, 3 a 8; rasgos 0 a 2, 1 a 3, 1 a 5 | D 4.4 (a conferir contra os 34 medidos no C) |

### 4.5 O chão (D 5.1 e 5.2)

| marca | medida |
|---|---|
| o sulco da fuselagem | de T até 4 a 12 antes do nariz; largura 4 (turbo-hélice, regional), 5 (médio), 7 (largo); fundo 1 a 2, **1 em cima do metrô** |
| a terra empurrada | na frente do nariz, 1 a 2 de alto, em 70% das quedas |
| os riscos dos motores | 60% dos jatos: duas linhas de 2 de largura e 1 de fundo, de T até onde o motor saiu (20 a 60) |
| o risco da ponta da asa | rolagem de 8° ou mais, em 70%: 1 × 1, de 8 a 25 antes de T, do lado da asa de baixo |
| a bacia em T (rasantes) | raio 3 a 6, fundo 1 a 2 |
| a cratera (mergulho) | raio 10 a 14 no largo, 6 a 10 nos outros; fundo 3 a 6, na forma da do aeroporto; a beira de 1 a 2; a 3 ou mais de toda linha do metrô |
| o asfalto | rachado em toda a faixa na rua; 15 a 30% em laje rachada, só na borda do núcleo |
| os montes | o alto cortado: a 0,3 a 1 vez a altura do corte além da fachada, de 2 a 5 de alto e raio de 4 a 10; o arrasado transborda de 3 a 12; a saída do rasgo, 1 a 3 |
| a areia | o sulco coberto em 20 a 40% do comprimento, em trechos (D 9) |

### 4.6 O fogo (D 6)

| | turbo-hélice e regional | jato médio | jato largo |
|---|---|---|---|
| com fogo | 80% | 80% | 80% |
| o raio do fogo, no tonel da asa | 10 a 18 | 16 a 26 | 22 a 35 |
| o bairro queimado | 30 a 55 | 45 a 80 | 60 a 110 |

As plumas: de cada abertura no raio do fogo, 2 a 6 blocos para cima, abrindo 1 a cada 2, de 90% perto a 20% na beira; a borda de cima
de 70% dos rasgos, 2 a 4 queimados; a coroa de 40% dos altos cortados. O rastro: 2 a 6 manchas de 6 a 20, em 30 a 60% do sulco. O bairro:
telhados e toldos somem em 60 a 90%, plumas em 30 a 60% das janelas, o piso perto das aberturas queimado em 20 a 40%, o vidro vazio em
80%. A medida (a lição pele de onça): o queimado dos 3 blocos acima das aberturas contra os 3 de baixo, 5 para 1 ou mais.

### 4.7 O avião (D 7)

| o quê | valor |
|---|---|
| a ordem da cidade (o t: 0 o primeiro toque, 1 S) | a asa de fora, onde quebrou (0,05 a 0,5); painéis 0 a 0,7; **os motores 0,85 a 1,15 (jogados para a frente)**, 6 a 20 de lado, 25% dentro de um térreo aberto; o trem 0,4 a 1,05; a cauda 0,55 a 0,8; a fuselagem de trás 0,6 a 0,8; o tonel da asa 0,8 a 0,95; o nariz 0,92 a 1, contra a última fachada, meio coberto em 40% |
| a cauda | de pé 45%, deitada 30%, presa num prédio 25% (só onde cabe; senão deitada) |
| as quebras da fuselagem | largo 3 ou 4, médio 2 ou 3, regional e turbo-hélice 2 |
| as peças e os miúdos | largo 22 a 45 e 60 a 160; médio 16 a 34 e 40 a 120; regional e turbo-hélice 10 a 24 e 30 a 80 |
| o vidro | vazio em 70% |

### 4.8 Os carros e o mobiliário

| o quê | valor | de onde |
|---|---|---|
| os tirados que voltam jogados | 60% (o resto some debaixo do entulho) | proposta |
| onde | empurrados na frente do nariz (0 a 4, encostados) ou jogados de lado (2 a 10 além da faixa da fuselagem, girados de 30 a 150°) | D 5.3 |
| a pose | capotado 35, de lado 35, na diagonal 15 (só com apoio), de rodas 15 | D 5.3 |
| os esperados na faixa do deslize | ~5 (2,7 a 10,6) | medido, C 5 |

| | no núcleo e nos montes | no miolo do voo baixo (a fuselagem a até 6 acima da rua, antes de T) | na faixa da asa, baixa (até 6 acima da rua) | no raio do fogo |
|---|---|---|---|---|
| poste de luz | não nasce | sumido 50, caído 50 | toco 40, caído 40, sumido 20 | no mínimo toco |
| semáforo | não nasce | caído 50, sumido 50 | estrutura 40, caído 40, sumido 20 | estrutura ou pior |
| placa | não nasce | sumida 60, caída 40 | toco 40, caída 40, sumida 20 | caída ou pior |
| abrigo do ponto | não nasce | sumido 70, destruído 30 | destruído 50, estrutura 50 | estrutura ou pior |
| árvore morta (o canteiro) | sai inteira | sai inteira 70, toco de 1 em 30, nunca meia árvore | o toco ou nada | como está |

(D 5.4, com a coluna "no núcleo" deste plano: nenhum objeto pode encostar na coluna que o ObrasDaQueda reescreve; o caído deita para
fora do núcleo.)

### 4.9 Os tetos de custo (os testes)

| o quê | teto | o que se sabe |
|---|---|---|
| o caminho (as 48 tentativas, só as fichas) | 50 ms por cidade | medido no C: 1,1 ms na mediana, 16,5 no máximo |
| o plano inteiro (com os desenhos crus do caminho escolhido) | 300 ms por cidade sorteada, uma vez | estimativa, a medir na parte a |
| os desenhos dos prédios cortados | 0,3 s por cidade, espalhados pelos chunks | estimativa, a medir na parte b |
| o plano do avião | 150 ms por queda | o do ermo: 21,2 ms por queda na conta (doc 13, "Medido", a junção) |
| o chão cru | **0 medidas** | PM:71, 320. ⛑ 10/10/2026: a crítica, 4b, mudou para "algumas dezenas por cidade sorteada, uma vez"; na revisão da parte a, o teto das células de 4 debaixo do eixo e da ponta da asa de baixo, a cada bloco (a lição o-canto-da-celula-e-o-teto-da-coluna), mediu 300 medidas por cidade na mediana e 795 no pior (~0,6 s e ~1,6 s no jogo, a ~2 ms cada, uma vez na primeira visita da cidade sorteada): o doc 08, "Medido" |
| por chunk | 1 ms a mais | o plano do metrô, ~0,05 ms (doc 11, "Medido") |
| a sinalização da metrópole | + 20% | 120 a 135 ms hoje (doc 08, "Medido") |

---

## 5. As partes

### 5.1 A ordem e as fronteiras de arquivo

**a primeiro, sozinha** (o plano: tudo depende dele), juntada no `main` antes de as outras começarem. Depois **b, c e d em
paralelo**, cada uma num worktree: b só no Arquiteto, no
`Balanco` e no `Rodovias.volume`; c só no `ObrasDaQueda`, no `Estrada.place` e na `Sinalizacao`; d só no mod Carros. Depois **e** (as
ferramentas do jogo e o roteiro, que precisam de tudo). A integração junta na ordem a → b → c → d → e.

Para não brigar no merge:
- **A tabela de canais** é da parte a, com as faixas de b e c já reservadas (2.5).
- **A API da queda** (2.2) sai pronta da parte a, com a saída inteira do plano (os golpes, o núcleo, os montes, os estados sorteados
  dos objetos, os destroços): b, c e d só leem.
- **A prévia** (`PreviaDaQuedaNaMetropoleTest`) é da parte a; b acrescenta a vista das fachadas num método próprio.
- **Os docs:** a parte a cria em `docs/arquitetura/08-cidades-e-estradas.md` a seção "A queda de avião dentro da metrópole (M4A2h)" com
  uma subseção vazia para b e outra para c; d escreve só a seção nova do `13-os-avioes.md`; e escreve só no `05-ferramentas-de-teste.md`.
  Só a integração mexe no `00-mapa`, no roteiro, no capítulo e na memória. Cada parte deixa o `python lab/t_docs.py` passando.
- **O hash de antes:** no começo da parte a, no `main`, tira-se o hash da planta (os prédios, as explosões, as ruas, as reservas), da
  sinalização e de 300 desenhos de 3 metrópoles sem a queda e de 2 vilas, e o dos planos das 940 quedas do ermo e da Frota de uma cidade.
  Ficam como constantes nos testes: é a prova de que as 19 de cada 20 cidades e o ermo não mudam.
  ⛑ 10/10/2026 (a crítica, 8, conferida na revisão da parte a): também os planos dos aviões dos aeroportos e dos teco-tecos das pistas
  de terra (o `CenasDosAvioes.destrocado` e o Contexto servem aos três donos), tirados no main com o mod Carros ainda sem mudança: o
  `AvioesDeAntesTest` do mod Carros. A tabela de quem escreve cada marca, dentro e fora do núcleo, e em que passo, que a crítica pede
  aqui, ficou no doc 08 ([[../../../arquitetura/08-cidades-e-estradas]], "Quem escreve cada marca"), o documento que as partes b, c e d
  leem.

**A fatia no jogo** (proposta, entre c e d): depois de b e c juntadas, uma rodada curta (`m4a2h-fatia.txt`) na queda sorteada mais perto
(achada pelo `/dd metropole quedas` da parte a e alcançada pelo `/dd ir`), a cidade cortada ainda sem o avião, de cima e da rua. Pega
cedo o que a prévia não mostra: a leitura de longe, a luz, o "parece mais uma explosão".

Cada teste abaixo traz **a prova**: o que, quebrado de propósito, o faz falhar. Teste sem prova não conta.

### 5.2 M4A2h-a: o plano da queda (Ruínas, conta pura, nenhum bloco)

- **Arquivos novos:** `cidade/QuedaNaMetropole.java`, `cidade/FaixaDoAviao.java`; os testes `QuedaNaMetropoleTest` e
  `PreviaDaQuedaNaMetropoleTest` (de cima: a faixa, o núcleo, os montes, a classe de cada prédio, D, T, E e S; de lado: a linha contra
  as alturas; os PNG na pasta da variável DEVILSDEN_PREVIAS, como as outras prévias); no dev, `IrNaQuedaDaMetropole.java` só com o
  `/dd metropole quedas` e a linha no `DevilsDenDev`.
- **Arquivos que mudam:** PM (o passo 6, `queda()`, o filtro das explosões); AQ (só a extração do desenho cru, sem mudar nenhum desenho);
  RO (o sítio do aeroporto da metrópole entra no `de`, se a cidade tem).
- **A chave "todas"** (um estático das Ruínas, desligado; só o mod dev liga, parte e): nasce aqui, com o teste.
- **Testes (devem poder falhar):**
  1. *uma em vinte*: nos 5 mundos do FerroviasTest (609 metrópoles), a fração das sorteadas a até 3 desvios de 5% (σ ≈ 0,9 ponto: de
     2,4 a 7,6%). A prova: a chance em 10% reprova.
  2. *as outras dezenove ficam iguais*: o hash de antes (5.1) nas cidades sem a queda, e o `projetar` dos prédios do hash igual ao de
     antes (a extração do desenho cru não muda nenhum desenho). A prova: o dado "tem queda" tirado num canal comum (o 4, o do estado)
     muda o hash.
  3. *toda sorteada acha caminho*, nos mundos de teste e em todas as metrópoles com a chave "todas" (como o C: ≥ 351), com os motivos de
     cada recusa. A prova: com 1 tentativa, alguma fica sem lugar.
  4. *longe de quê*: cada linha da tabela de 3.3, cada uma com a sua prova (a regra desligada reprova).
  5. *a mesma queda em qualquer ordem*: a planta refeita noutra instância, com as cidades pedidas noutra ordem; o índice por chunk igual à
     conta global. A prova: uma lista de `HashSet` decidindo a ordem dos prédios.
  6. *a sensibilidade*: a entrada mexida em 1e-12, 500 quedas iguais. A prova: sem o arredondamento do passo, ao menos uma muda (se
     nenhuma mudar, o teste diz que não tem força e a parte procura outra prova).
  7. *a variedade* ([[../../../aprendizados/o-detalhe-de-todos-vira-padrao]]): em 500 quedas, o jeito, a família, o tipo de D, o rumo
     contra a grade, o lado da asa que quebra primeiro, S em D ou antes, a silhueta e a cauda dentro das chances a 3 desvios; nenhum
     detalhe em todas. A prova: o jeito fixo reprova.
  8. *a linha se lê e o avião para no chão*: nos rasantes, o corte de cada prédio B a até 2 da linha de descida; o primeiro toque de 12
     a 70; 2 prédios ou mais antes de T; S sempre de T em diante, no chão. A prova: a borda sem o limite de ruído; a força gasta no voo
     (algum S fica no ar).
  9. *os canais*: 1650 a 1699 sem par repetido e nenhum de outra tabela (QM, as pistas, os aeroportos, o metrô, a rotatória). A prova:
     um par repetido de propósito.
  10. *as explosões fora da faixa*: na cidade da queda, nenhuma explosão encostando na faixa ou no núcleo; nas outras, a lista igual. A
      prova: o filtro desligado.
  11. *o custo*: os tetos de 4.9 (o caminho, o plano). A prova: a primeira medida real fixa o número.
- **Medidas** (na saída do teste, como as `[medida]` do FerroviasTest): por mundo, as sorteadas; por queda, o jeito, a família, o tipo de D,
  a tentativa que achou e as recusas por motivo, o voo, o deslize, S (em D, num prédio, na rua), os prédios por classe e por tipo, as torres
  cortadas, a altura do primeiro toque, onde cada asa quebrou, as explosões tiradas, o custo; da borda e do encontro da rodovia até o
  primeiro prédio tocado (para comparar com o C 6). E o custo da planta do mesmo jeito do doc 11 (1.3).
- **Comando:** `/dd metropole quedas RAIO NOME [caminho]` (até 64.000): as sorteadas a até RAIO, só pelo dado, em milissegundos; com
  "caminho", a planta de cada uma e o resumo do caminho (~5,4 s por sorteada no jogo), em `saida/NOME/quedas_nas_metropoles.json` (a
  caixa, as sorteadas, as achadas, as sem lugar e os motivos).
- **Pronto quando:** o `gradlew.bat build` passa no ruinas e no dev; o `t_docs` passa; o agente olhou as prévias de ao menos 6 quedas
  de cada jeito e anotou o que lê mal.

### 5.3 M4A2h-b: os prédios cortados (Ruínas)

- **Arquivos:** AQ (o `projetar` com o corte, a ordem de 3.5, o alto desligado, a fuligem, o vidro, o bairro, o núcleo vazio);
  `cidade/Balanco.java` (novo); RO (o `volume` acha o corte antes do `computeIfAbsent`); testes `CorteDaQuedaTest` (novo) e a vista
  das fachadas na prévia.
- **Testes (devem poder falhar):**
  1. *nada solto* (o molde do ArquitetoTest) em todos os prédios tocados de 500 quedas. A prova: o corte depois do `desabar`.
  2. *nada pendurado*: a maior distância de um bloco sólido ao apoio ≤ 4 no concreto e ≤ 6 no aço; a parede sozinha ≤ 12. A prova: o
     `Balanco` desligado.
  3. *o golpe acha o prédio*: em cada golpe, a caixa dele tinha bloco sólido no desenho cru; e, no desenho final, o alto do prédio B fica
     no fundo da faixa (±1). A prova: o alto de sorteio ligado nos prédios cortados.
  4. *o mesmo prédio por qualquer caminho*: pedir o desenho pelo caminho dos Carros (as vagas, `Estacionar.java`:59) antes do da
     Construcao dá o mesmo Volume. A prova: o corte passado pela lista de quem chama, e não achado no `volume`.
  5. *sem corte, o de hoje*: `projetar(p, e, null)` igual ao de antes em todos os prédios do hash de 5.1. A prova: um sorteio a mais
     antes do corte.
  6. *o núcleo vazio*: nenhuma peça sólida do Volume nas colunas do núcleo.
  7. *nenhum baú no ar*: todo guardado em cima de um piso firme.
  8. *o fogo sobe*: o queimado dos 3 blocos acima das aberturas contra os 3 de baixo, 5 para 1 ou mais; a maior mancha queimada ligada
     numa fachada abaixo de um teto (sem parede inteira preta). A prova: a esfera do `PrediosDoAeroporto.queimar` no lugar das plumas.
  9. *o custo*: o desenho de um prédio cortado e os de uma cidade inteira, contra 4.9.
- **Medidas:** por queda, os blocos tirados por classe, os que o balanço derrubou, o golpe no ar (a fração sem bloco sólido no cru), o
  queimado; o tempo de desenho por tipo de prédio.
- **Pronto quando:** o build passa no ruinas, no carros e no dev (as 13 chamadas do volume compilam); o `t_docs`; a prévia das fachadas
  de 10 quedas olhada.

### 5.4 M4A2h-c: o chão, os postes e o mobiliário (Ruínas)

- **Arquivos:** `estrada/ObrasDaQueda.java` (novo: a coluna como função pura `coluna(x, z)` com o topo, o material e o limpar acima, e a
  escrita fina em cima dela; os montes); ES (uma linha entre ES:154 e ES:157; `apagaPoste` e `estadoDoPoste` nos postes); SI (o
  `daMetropole` lê a queda); testes `ObrasDaQuedaTest` (novo) e acréscimos no `SinalizacaoTest`.
- **Testes (devem poder falhar):**
  1. *a ordem dos chunks*: as colunas do núcleo (o topo e o material), os montes e as decisões dos postes e dos objetos iguais com os
     chunks embaralhados (o molde do FerroviaNoMundoTest). A prova: o caído do poste decidido pelo mundo, não pela conta.
  2. *o topo é um só*: a coluna do ObrasDaQueda igual ao `QuedaNaMetropole.topo` em todo o núcleo de 500 quedas.
  3. *nenhum limiar acordado*: o degrau entre a beira do núcleo e a coluna vizinha (a rua, a calçada, o lote) ≤ 2, fora da rampa da
     cratera; nenhuma coluna do núcleo onde a rua viraria ponte. A prova: o passo chamado antes das ruas.
  4. *o metrô*: sobre a linha rasa, o topo do núcleo ≥ o asfalto − 1; a cratera a 3 ou mais de toda linha; nada nas reservas dos acessos
     nem nos afundamentos. A prova: a regra do fundo desligada.
  5. *nada de pé no núcleo*: nenhuma peça de poste (o pé, o braço, o caído), semáforo, placa, abrigo, bicicletário ou faixa de pedestre nas
     colunas do núcleo e dos montes. A prova: o `apagaPoste` da queda desligado (o braço do vizinho entra).
  6. *os estados forçados*: as chances de 4.8 a 3 desvios, em 500 quedas.
  7. *os montes*: nenhum monte num lote intocado nem fora do raio − 24. A prova: o monte sem a regra do lote.
  8. *nenhuma meia árvore*: as árvores do canteiro no núcleo saem inteiras.
  9. *o custo*: por chunk, contra 4.9.
- **Medidas:** por queda, as colunas do núcleo e o corte e o aterro delas (o maior, o fundo do sulco, da cratera), os montes postos, os
  postes e os objetos por estado.
- **Pronto quando:** o build no ruinas e no dev; o `t_docs`; a prévia de cima com os montes e os objetos.

### 5.5 M4A2h-d: o avião e os carros (Carros)

- **Arquivos:** `QuedasNaMetropole.java` e `ChaoDaMetropole.java` (novos); EST (o avião da cidade junto dos aviões, como EST:77-80; o
  filtro único; os jogados e os miúdos por último); `NoPoste.java` e `NaCalcada.java` (leem a queda); CA (o `tDoPapel` como parâmetro do
  destroçado); CQ (o cravado e o caiu do céu com os pontos de impacto); teste `QuedasNaMetropoleTest` (novo).
- **Testes (devem poder falhar):**
  1. *o contrato* (o molde do QuedasTest): um dono por célula, o bloco do meio, nenhuma listra, nada encostado a menos de 0,3, nada
     flutua nem entra no chão (a até 0,03 do chão da conta: o topo do núcleo, o piso do andar aberto pelo Volume).
  2. *nenhuma célula dentro de prédio de pé*: nenhuma célula de avião ou de carro jogado dentro de um bloco sólido do Volume cortado.
  3. *nenhum carro de antes na faixa*: nenhum da Frota, das vagas, da frente dos prédios, da calçada, do poste ou das paleteiras com a
     pegada no núcleo ou num monte. A prova: o filtro desligado.
  4. *a faixa é o avião*: a tabela da `FaixaDoAviao` contra os modelos das famílias (±0,5); a envergadura e o comprimento da cena iguais
     aos da faixa. A prova: a ponta longa do largo trocada pela curta na cena.
  5. *a ordem da cidade*: os motores à frente de S (t de 0,85 a 1,15) e a cauda atrás, nas chances de 4.7; as asas de fora nos prédios
     onde quebraram.
  6. *a cauda*: as três poses nas chances; a presa num prédio com os 3 apoios a até 0,05 da laje.
  7. *os jogados*: as poses, o queimado só a até o raio do fogo, o contrato.
  8. *o ermo igual*: o hash dos planos das 940 quedas do ermo de antes (5.1) e os números da junção (doc 13, "Medido", a junção: 935 de
     940 nas cenas do tipo). A prova: o `tDoPapel` do ermo trocado pelo da cidade.
  9. *as cidades sem a queda iguais*: a Frota e os carros de uma cidade sem a queda, o hash de antes.
  10. *a ordem dos chunks*: iguais com os chunks embaralhados.
  11. *o custo*: o plano do avião e o chunk que o monta, contra 4.9.
- **Medidas:** por queda, as seções, as peças, os miúdos, as recusas por motivo, a cena que coube, a cauda; os carros tirados, jogados e
  queimados; o tempo.
- **Pronto quando:** o build no carros, no ruinas e no dev; o `t_docs`. Os testes rodam com o Volume que existir; na integração, rodam de
  novo com os prédios cortados da parte b.

### 5.6 M4A2h-e: as ferramentas, a caixa e os roteiros

- **Arquivos:** no dev, `IrNaQuedaDaMetropole.java` (o `contar` e o `ir`), `IrNoAviao.java` (a parte das quedas nas metrópoles no
  `/dd aviao contar`), o passo `chave` do roteiro (`Roteiro`, `Passo`, `ExecutorRoteiro` e o `RoteiroTest`); nas Ruínas, o teste da caixa
  no `QuedaNaMetropoleTest`; os roteiros `mods/dev/roteiros/m4a2h-metropole.txt` e `m4a2h-variedade.txt`.
- **Os comandos** (C 7):
  - `/dd metropole queda contar RAIO NOME`: as quedas das metrópoles a até RAIO, pela conta, em `saida/NOME/queda_na_metropole.json`: por
    cidade, o centro, o raio, o metrô e o aeroporto; a família, o jeito, o rumo, a descida, D, T, E, S; os prédios por tipo e por classe;
    o mobiliário forçado; os carros tirados e jogados; a cena do avião (as seções, as peças, os miúdos, as recusas); o custo e **as
    medidas do chão cru (o esperado: 0)**; nos chunks carregados, o **"no_mundo"**: as colunas do núcleo cujo topo difere da conta (o
    esperado: 0).
  - `/dd metropole queda ir CENA INDICE VISTA DIST ALT [JEITO] [FAMILIA]`: a câmera na INDICE-ésima queda mais perto (a até 20.000; sem
    achar, 64.000). As CENAs: principal (S), toque (T), deslize, entrada (de fora do círculo, olhando a cidade), rodovia (no encontro mais
    perto, olhando o rasgo), torre (a torre cortada mais perto, na altura do corte), rasgo (dentro de um andar rasgado), silhueta, cauda,
    metro, rotatoria (de pé, olhando o rasgo), cima (abaixo das nuvens, Y ≤ 180). As VISTAs, como as outras. O chat diz a cidade, a família,
    o jeito, "S em (x, z)" e os prédios tocados.
- **A chave do mundo de teste:** o passo `chave queda_em_toda_metropole`, antes do `mundo`, liga o estático das Ruínas para aquele mundo.
  Só no mod dev (que nunca entra no pack: doc 05, "O que é"); o mundo com ela é outro mundo, só para fotografar a variedade.
- **Testes (devem poder falhar):** *a caixa do roteiro pela semente do jogo*: a lista exata das metrópoles com a queda na caixa de raio
  64.000 da semente 20261003 (o sal dos povoados refeito da semente, como o `aCaixaDoRoteiroPelaSementeDoJogo` do `QuedasDoMundoTest`); outro
  número no jogo é a trava de coerência. *A chave*: sem o passo, o sorteio é o de 1 em 20 (o teste 1 da parte a); o `RoteiroTest` lê o passo.
- **Os roteiros** (a distância de visão 16, o tempo parado ao meio-dia, sem tempestade, como o `m4a2-fg`; o executor tem 20 minutos):
  - `m4a2h-metropole.txt`, num **mundo novo** (as quedas só nascem em chunk novo; a semente 20261003): primeiro a medida sem visitar
    (`/dd metropole quedas 64000 m4a2h_quedas`, o número exato do teste); depois a queda sorteada mais perto (A) e a seguinte (B). Em A: a
    entrada (DIST 250, ALT 60: o skyline com o degrau), a rodovia, a torre cortada, de cima, de lado a 150 de través à linha (a rampa dos
    cortes), de frente no eixo (o V), o deslize, S de 3/4, a cauda, dentro de um andar rasgado, a rotatória de pé; em B, a entrada, de cima,
    S e a rodovia; em cada uma, o `/dd metropole queda contar 1500` (o "no_mundo").
  - `m4a2h-variedade.txt`, num mundo novo com a chave: uma queda de cada jeito perto da origem (o `ir` com o JEITO), o largo e o
    turbo-hélice ao menos uma vez; 3 a 4 fotos cada (de cima, a entrada, S, a cauda).
- **O que olhar nas fotos:** o corte em linha, não em bolas; nada pendurado nem flutuando; nenhum carro inteiro, semáforo de pé ou placa
  inteira no núcleo; a rotatória de pé; nenhuma marca fora do círculo; o queimado subindo das janelas, sem parede inteira preta; o que se
  repete igual entre as quedas.
- **Pronto quando:** o build no dev e no ruinas; o `t_docs`; os dois roteiros rodados.

### 5.7 A integração

- Juntar na ordem a → b → c → d → e; `gradlew.bat build` no ruinas, no carros e no dev; rodar de novo os testes da parte d com os prédios
  cortados; `python lab/t_docs.py`.
- Os docs: o 08 e o 13 com as seções das partes e o "Medido" do estado juntado; o 05 com os comandos; o 11 (o custo da planta, se a medida
  de 1.3 confirmar outro número); o `00-mapa` com as perguntas novas ("a cidade tem a queda?", "por que o avião parou ali?"); o
  `docs/design/02-roteiro-capitulo-1.md` com a situação do M4A2h; a memória [[andamento-capitulo-1]] e [[queda-na-metropole]]; o
  `python lab/backup_memoria.py`; a lição nova, se houver (por exemplo, "o desenho cru não fecha ciclo").
- Os roteiros e a prancha para o dono: `docs/design/fotos/m4a2h/prancha-m4a2h-metropole.png` (a entrada, de cima, a torre cortada, S, a
  cauda, os três jeitos).

---

## 6. Os riscos

| risco | o que acontece | a defesa | a medida |
|---|---|---|---|
| o desenho decidido por quem pede primeiro (13 chamadas: T G8) | o prédio sai inteiro num chunk e cortado no vizinho | o corte achado dentro do `Rodovias.volume` | b, teste 4 |
| a conta caótica | o mesmo prédio atingido numa sessão e não noutra: a costura entre chunks de dias diferentes | `StrictMath`, o estado arredondado, as listas ordenadas | a, testes 5 e 6 |
| o braço do poste e o caído do vizinho na faixa | o braço por cima da vala, conforme a ordem dos chunks | `apagaPoste` no pé, no braço e no caído | c, teste 5 |
| a regra de limiar acordada | a ponte com pilares sobre a vala, a fundação enchendo a vala | o passo depois das ruas e da Construcao | c, teste 3 |
| o avião batendo no ar | o golpe num alto que o sorteio já tirou, no recuo da torre escalonada ou numa explosão | o alto desligado no prédio cortado; o desenho cru; as explosões da faixa tiradas | b, teste 3 |
| o avião parado no alto de uma torre | a imagem errada e a peça sem chão | a força só no chão; o rasgo vira B na torre funda | a, teste 8 |
| meio objeto no ar | o semáforo cortado pela coluna do núcleo | a sinalização lê a queda | c, teste 5 |
| o chão do avião diferente do mundo | a peça boiando ou enterrada | um dono só da coluna (a função pura) | c, teste 2; o "no_mundo" no jogo |
| o metrô aberto | a vala abrindo o teto do túnel raso | 1 de fundo sobre a rasa; longe dos acessos, dos afundamentos e das estações | c, teste 4 |
| a cidade sem lugar | o "1 em 20" vira menos | 48 tentativas; nos jeitos não medidos, a parte a mede | a, teste 3 |
| as 19 de 20 mudarem | um defeito novo em todas as cidades | o dado num canal só dele; o corte nulo sem sorteio | a, teste 2; b, teste 5; d, teste 9 |
| o ermo mudar | as quedas aprovadas saem diferentes | as cenas generalizadas sem mudar o ermo | d, teste 8 |
| parecer mais uma explosão | a queda não se lê | a linha, a fuligem de um lado, o avião; as explosões da faixa tiradas | a, teste 8; as fotos |
| a variedade | as ~6 quedas do mundo parecidas | cada escolha sorteada por queda | a, teste 7; as fotos lado a lado |
| o "Recursive update" | o servidor trava na primeira visita | a queda dentro do `computeIfAbsent` da planta sem tocar outro mapa; o corte achado fora do dos volumes | a e b, os testes de ordem |
| o custo dos desenhos crus | a primeira visita mais lenta | o teto de 300 ms; o plano B só com as caixas | a, teste 11 |
| a cauda presa no prédio | a pose pelos 3 apoios numa laje do Volume falha | cai para a cauda deitada | d, teste 6 |
| a memória dos testes | o executor dos testes dos Carros já usa 1.536 MB (`mods/carros/build.gradle`:32) | soltar o que leu no fim de cada classe | o pico do coletor no teste novo |
| um mundo velho | a cidade gerada pela metade antes da mudança fica com a queda pela metade | nada está publicado ([[nada-publicado-ainda]]); os roteiros usam mundo novo | — |
| a chave no pack | toda metrópole com a queda | só o mod dev liga; o teste prova o 1 em 20 sem ela | e |

---

## 7. Para o dono

### 7.1 As perguntas (só as que só o dono responde)

1. **Quantas por mundo (a trava de coerência, 1.1).** A pergunta das opções dizia ~98 metrópoles e ~5 quedas por mundo de teste; os
   testes medem ~122 metrópoles, e com **1 em 20** ficam **~6 quedas por mundo** (de 5 a 7). Para ~5, seria **1 em 24**. A distância até
   a queda mais perto, de um ponto qualquer, fica em ~19 km com 1 em 20 e ~20 a 21 km com 1 em 24 (entre as medidas de 1 em 20 e 1 em
   30, C 3.3). **Recomendo manter 1 em 20**: é a escolha que o dono fez em palavras, e quem visita 15 metrópoles acha uma em ~54% (com 1
   em 24, ~47%).
   ⛑ Respondida (10/10/2026): o dono escolheu "Manter 1 em 20" ([[../../01-capitulo-1-ambientacao]]). Medido na parte a, no mesmo dia
   (o QuedaNaMetropoleTest, os 5 mundos do FerroviasTest): 31 de 609 metrópoles sorteadas, **6,2 por mundo** (de 4 a 11); o "~98" e o
   "~5" não valem mais em nenhuma conta deste plano.
2. **O "muito destruída".** O dono disse que a cidade "vai estar muito destruída por conta da queda". Nas medidas, o avião toca ~34
   prédios (4,5% da cidade) num rasgo de ~630 blocos; com o bairro queimado em volta, a queda de um jato largo cobre ~6% do chão da
   cidade (D 0). As opções: (a) **só o caminho do
   avião e o bairro queimado** (o resto da cidade como as outras metrópoles: a catástrofe vira um lugar que se acha e se compara); (b)
   isso **e a cidade inteira um pouco mais destruída** (o estado da cidade, hoje de 0,25 a 0,65, PM:242, vezes 0,7 só nas cidades com a
   queda). **Recomendo (a)**, com a (b) pronta como um número para ligar depois das fotos. Pode responder agora ou ao ver as fotos; até
   lá, vale a (a).
   ⛑ Respondida (10/10/2026): o dono escolheu uma terceira, o **"Degradê em volta do rasgo"** (o caminho arrasado, os quarteirões em
   volta mais destruídos e queimados, diminuindo com a distância; longe dele, a cidade normal). Feito na parte a (a crítica, 10): ver
   [[../../../arquitetura/08-cidades-e-estradas]], "A queda de avião dentro da metrópole". E a silhueta, perguntada junto: "em poucas
   quedas" (~20%).

### 7.2 Decidido pelo padrão recomendado (para o dono saber; muda com uma palavra dele)

- Sem mod novo (2.1): o algoritmo novo mora nos mods das Ruínas e dos Carros.
- Os três jeitos: pela avenida 35%, pela grade 45%, o mergulho 20%.
- Os aviões: o jato largo 40%, o médio 30%, o turbo-hélice 20%, o regional 10%; na cidade com aeroporto, metade das quedas com o avião do
  aeroporto e o destroço do lado dele.
- A rotatória fica de pé (o avião passa ao lado); o metrô só ganha o sulco raso por cima.
- A cauda presa no alto de um prédio em 25% das quedas; a parada dentro de um prédio em 10 a 20%.
- Os carros: tirados do caminho, e parte deles jogados e queimados, com a arte que já existe.
- Nada no ermo: a trilha de peças antes da cidade não entra (o ermo fica como está).
- O mundo de teste com todas as metrópoles com a queda, só para fotografar a variedade.

---

## Arquivos

- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\m4a2h\estudo-tecnica.md
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\m4a2h\estudo-destruicao.md
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\m4a2h\estudo-cidade.md
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaMetropole.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Arquiteto.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Construcao.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Estrada.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Rodovias.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Sinalizacao.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\QuedasDoMundo.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\povoado\Aeroportos.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Estacionar.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Quedas.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\ChaoDasQuedas.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\CenasDosAvioes.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\CenasDasQuedas.java
- C:\Users\pedro\.devilsden-build\mods\ruinas\test-results\test\TEST-com.devilsden.ruinas.povoado.FerroviasTest.xml (as metrópoles por mundo)
- As medidas do estudo da cidade: C:\Users\pedro\AppData\Local\Temp\claude\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\8cc5b73d-f8af-43d5-9bd4-984dc5a0c0a6\scratchpad\m4a2h_cidade\ (`caminho_final.txt`, `saida.txt`, `distancia.txt`)
