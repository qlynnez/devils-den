# A lista da frente B3: os guard rails que se emendam

atualizado: 22/11/2026
cobre: a lista executável da frente B3 dos ajustes de 22/11/2026 (o pedido em `pedidos/B3.md`, a opção B do escopo): o traçado sem escada, a ficha da defensa no block entity, o renderizador da lâmina contínua, as subidas, os postes a cada 2, as pontas, o poste de luz, os testes, o roteiro com o FPS e os docs

**O pedido do dono** (22/11/2026, `docs/design/04-ajustes-da-alpha.md`, o item 3): "eles são blocos que não se conectam [...] Eu queria ver a
mesma coisa com esses guard rails" (como os trilhos). O padrão adotado pelo integrador (`pedidos/B3.md` §3) vale até o dono mudar; **o que
não está lá é proposta do agente** e vem marcado.

**As regras desta lista.** A conta da existência fica pura (o chão cru do greide, como o contrato `amassadas` e a cruz já fazem), para que os
dois vizinhos de uma emenda achem o mesmo número sem ler o mundo. As funções que os outros leem (`onde`, `temNoPedaco`, `forma`, `amassadas`,
`naCidadeDaPonta`) não mudam. Os chunks já gerados ficam como estão (o estado de antes continua com o modelo de antes).

## 1. O traçado e a ficha (o mod das Ruínas, a conta pura)

| id | o que muda | onde | a prova |
|---|---|---|---|
| B3-1 | **A linha da defensa**: a paralela em meia-esquadria a \|lado\| = borda − 0,5 (4,0 na rodovia: o meio do acostamento de 1), ponto a ponto da curva do trecho (os vértices a cada 4); é a linha do poste de luz e da cruz | classe nova `estrada/TracadoDaDefensa.java` | o teste: todo ponto da linha a 4,0 ± 0,01 do eixo (a `Povoados.posicao`) |
| B3-2 | **As juntas e os pedaços**: nos segmentos de eixo maior x, a linha corta cada x inteiro; nos de z, cada z inteiro; um pedaço vai de uma junta à seguinte, e o pedaço da troca de eixo vai da última junta de x à primeira de z (a regra do escopo). A junta é calculada só com os dados do segmento: os dois vizinhos acham o mesmo número | `TracadoDaDefensa` | o teste: a saída de cada pedaço é a entrada do seguinte (a menos de 1e-9), em reta, curva, 45° e na troca de eixo |
| B3-3 | **O dono**: um bloco por pedaço, a coluna que contém o ponto da linha no meio da faixa (no pedaço da troca, a coluna do acostamento mais perto da linha que não é a de um vizinho). Nunca dois no mesmo x da faixa; todo dono numa coluna de acostamento ou de ponte (\|lado\| em [3,5, 4,5)) | `TracadoDaDefensa` | o teste: em N rodovias da semente, um dono por pedaço, nenhum repetido, todos no acostamento |
| B3-4 | **A existência** do pedaço (a estação do meio): s em [8, comprimento − 8], fora da cidade da ponta, não destruído, o `onde` pelo chão do mundo da coluna dona (o que a Estrada lê, como antes da B3), o `temNoPedaco` e a `forma` de hoje. ⚑ A 1ª versão era pelo chão cru do greide: a revisão da junção 30 a desfez (a seção 7) | `Defensas.situacao` | o teste do conjunto com a Estrada; nenhuma digital mede (a prova é o trem) |
| B3-5 | **A ficha** (record puro, `estrada/FichaDaDefensa.java`): a entrada, o meio e a saída (x, y, z relativos ao bloco), a normal para a pista em cada ponta, o amassado de cada ponto, o tipo de cada ponta (CONTINUA, PONTA ou CORTE), o vizinho de cada lado (dx, dy, dz) e o poste; a codificação em int[] para o NBT | classe nova | o teste: ida e volta pelo NBT igual a 1/1024 de bloco |
| B3-6 | **A altura contínua** (a subida sem degrau, §3.3 do pedido): a junta em `Greide.altura(s) + 0,75` (a pista com a laje, a ±4 px); as duas pontas de uma emenda na mesma altura | `TracadoDaDefensa` | o teste: nenhum degrau entre vizinhos (< 1e-6) na fileira da subida |
| B3-7 | **Os postes a cada 2** (§3.4): o poste no pedaço de índice par da faixa (x ou z) e no da troca; o "só o poste" e a pendurada mantêm o deles | `TracadoDaDefensa` | nunca 2 pedaços seguidos sem poste (na troca de eixo podem sair 2 seguidos com: o da troca tem sempre) |
| B3-8 | **As pontas** (§3.5): o fim de cada lado pelo vizinho que está no mundo (o cliente: o `DesenhoDaDefensa.fim`): de pé, CONTINUA; o estragado (o só poste, a pendurada, a deitada contra a de pé), o CORTE; sem ele, o padrão da ficha: o CORTE do estrago pela conta (a arrancada que falta, a pista destruída) ou a PONTA (a lâmina descendo até o chão). ⚑ A 1ª versão decidia na geração (e punha a forma 5 no estado) | `Defensas`, `FichaDaDefensa`, `DesenhoDaDefensa`, `DefensaRenderer` | o teste: a simetria da emenda; pontas e cortes > 0 |
| B3-9 | **O amassado contínuo** (proposta do agente): a amassada e o poste torto viram um afundamento suave ao longo do pedaço de 8 (o seno, zero nas bordas do pedaço de 8): as pontas de uma emenda com o mesmo amassado | `FichaDaDefensa` | o teste: o amassado da saída igual ao da entrada do vizinho |

## 2. O bloco, o block entity e o desenho

| id | o que muda | onde | a prova |
|---|---|---|---|
| B3-10 | **A propriedade `continua`** (a lâmina desenhada pelo block entity): o estado novo da geração; o de antes (os saves velhos, a vitrine, o item) fica com o modelo JSON de hoje | `BlocosDaRua3R.java:135-141` | o JSON gerado; o cliente sem "Failed to load model" |
| B3-11 | **A classe do bloco** `bloco/DefensaMetalica` (a `PecaDaRua3` com o `EntityBlock`): a forma de colisão segue a corda (as caixas da ficha, guardadas no block entity); a luz e a oclusão constantes (nenhuma leitura do block entity fora da linha do jogo) | classe nova; o construtor genérico em `PecaDaRua3.java` | o teste da ficha (as caixas dentro do bloco e sob a lâmina) |
| B3-12 | **O block entity** `bloco/DefensaBlockEntity` (o molde do `CancelaBlockEntity` e do `FiosBlockEntity`): a ficha, o NBT, o pacote, a caixa do desenho e a da colisão; o tipo `TIPO_DEFENSA` | classe nova; `BlocosDaRua3R` | o teste de ida e volta; o GameTest fica com o trem |
| B3-13 | **O renderizador** `client/DefensaRenderer`: a lâmina de junta a junta em meia-esquadria (a normal da linha na junta), o meio como vértice (o amassado), a ponta descendo ao chão, o corte seco, o poste de C atrás da lâmina; o "faltou" do vizinho quebrado (o corte); a `GuardaDoQuadro`; UMA passada (o `cutoutBlockSheet`; a ferrugem é a outra textura); até 256 blocos | classe nova; o registro em `DevilsDenRuinasClient.java:22` | as fotos com o Iris; o FPS |
| B3-14 | **O modelo do estado contínuo**: vazio (só a partícula); os modelos de antes ficam | `lab/gera_rua_3r.py:775-810` e os JSON gerados | o JSON; a foto sem a lâmina dupla |

## 3. A Estrada e o poste de luz

| id | o que muda | onde | a prova |
|---|---|---|---|
| B3-15 | A Estrada pede a defensa com o greide (o `Rodovias` chega ao `construir`) e escreve a ficha no block entity depois do bloco | `Estrada.java:251-317` | as fotos; o teste do `naColuna` |
| B3-16 | **O poste de luz no trecho com defensa: como hoje** (§3.6): some. Hoje some porque a lâmina não é firme por cima (`Estrada.java:513-520`); agora é a regra da mureta (a seção 7): o poste cujo pedaço da linha (o que passa pela coluna dele) tem o bloco pelo chão da coluna dele não nasce. A conta dos postes (e dos fios) não muda | `Estrada.postes` e `Defensas.tiraOPoste` | o teste do conjunto: nenhum poste de luz onde a lâmina passa |

## 4. As provas no jogo e os docs

| id | o que | onde | o critério |
|---|---|---|---|
| B3-17 | Os testes na vaga leve: o `TracadoDaDefensaTest` (B3-1 a B3-9), o `FichaDaDefensaTest` e o `Frente3RTest` (a assinatura do `naColuna`) | `mods/ruinas/src/test/.../estrada/` | verdes |
| B3-18 | O roteiro `ajuste-b3-defensa` (o mundo novo da semente do dono, -977011983113982915): a reta (x -4822, z 424 a 439), a curva torta do print (x -5041 a -5022, z 793 a 798), a subida (x -5530 a -5508, z 883 a 886) e a ponte (x -6307 a -6284, z 973 a 985), de perto e de longe; a amassada pela busca da 3R | `mods/dev/roteiros/ajuste-b3-defensa.txt` | ANTES (o main, num worktree à parte) e DEPOIS (este ramo), com o Iris |
| B3-19 | O FPS na ponte com defensa dos dois lados, no Baixo e no Ultra, ANTES e DEPOIS, dentro do `maquina_sozinha.sh` | o mesmo roteiro | a queda medida e anotada (o número medido vale) |
| B3-20 | A prancha ANTES e DEPOIS | `integrador/prancha_fotos.py` | do mesmo lugar e de perto |
| B3-21 | O doc 08 (a seção da defensa; a linha 865 corrigida: o medido desmente "os vizinhos na diagonal emendam"), o doc 05 (o roteiro) e a lição, se responder uma classe de propostas | `docs/arquitetura/08-cidades-e-estradas.md`, `05-ferramentas-de-teste.md` | o `python lab/t_docs.py` |

## 5. Fora desta frente (para a lista do depois)
- O fio do poste de luz vizinho de um poste tirado pela defensa acaba no meio do vão, no ar (o `apagado` do `Estrada.postes` não inclui a
  regra; já era assim antes da B3, quando o poste sumia pelo `isFaceSturdy`). Somar a regra ao `apagado` pede o chão do mundo da coluna
  do poste vizinho, que pode estar noutro chunk (a revisão da junção 30, o achado baixo).
- Os bloqueios militares nas rodovias tortas (a concertina, as barreiras em chicana e os sacos, em 4 direções e em escada:
  `BloqueiosMilitares.java:381-433`): o mesmo defeito, item à parte (o pedido, §3.7).
- A vitrine da 3R (o `mods/dev`) continua com as peças de antes (fora das famílias desta frente): a defensa contínua se vê no mundo.

## 6. A situação (22/11/2026)
- **Feito no ramo `ajuste-b3`:** B3-1 a B3-17 e B3-21. O código: `estrada/TracadoDaDefensa`, `estrada/FichaDaDefensa`,
  `estrada/DesenhoDaDefensa`, `bloco/DefensaMetalica`, `bloco/DefensaBlockEntity`, `client/DefensaRenderer` (novos); `Defensas`, `Estrada`,
  `BlocosDaRua3R`, `PecaDaRua3`, `DevilsDenRuinasClient`, `lab/gera_rua_3r.py` e os JSON gerados (o `defensa_metalica.json` com o
  `continua`; o modelo vazio `defensa_metalica_continua.json`).
- **Os testes na vaga leve** (as 19:58 e as 20:12): o `DefensaContinuaTest`, 5 de 5 (48.048 pedaços em 13 rodovias do hash, 12 da troca
  de eixo, nenhum sem dono, repetido ou fora do acostamento; 47.263 juntas iguais pelos dois vizinhos em janelas diferentes; 1.622 emendas
  com o pior canto a 6e-8 bloco; a maior inclinação da lâmina num pedaço 0,334, a do greide; as formas: 1.241 inteiras, 196 amassadas,
  110 no chão, 110 tortas, 20 só o poste, 253 pontas, 14 penduradas; os fins: 3.418 continuam, 317 pontas, 153 cortes; o poste de luz
  some em 16 de 422); o `Frente3RTest`, 6 de 6 (as contas da 3R as de antes: 787 dos 1.182 pedaços de 64).
- ⚠ A 1ª versão do teste conferia o desnível de um pedaço (< 0,6) e falhou com 0,72: era o pedaço da troca de eixo, de até 2,8 de
  comprido. O critério certo é a inclinação (no máximo a do greide, 1 em 3).
- **As rodadas no jogo** (o mundo novo da semente do dono, com o Iris; o ANTES no main pelo worktree `wt-ajuste-b3-antes`, o DEPOIS no
  ramo): o `ajuste-b3-defensa` duas vezes de cada lado (as 19:46 e as 20:31 ANTES; as 20:38 e as 20:54 DEPOIS) e o `ajuste-b3-subida` uma
  vez de cada lado (21:02 e 21:04). Nenhum modelo faltando nem erro do código no log do cliente.
- **O FPS na ponte** (o `medir_fps 20` livre, 854 × 480, a placa integrada): no Baixo, ANTES 442 e 503, DEPOIS 428 e 472 (a mediana
  2,06 e 1,81 ms contra 2,14 e 1,95 ms); no Ultra, ANTES 39,5 e 42,9, DEPOIS 50,2 e 45,8 (24,3 e 22,7 ms contra 19,1 e 21,3 ms). Dentro
  da variação entre rodadas do mesmo lado: nenhuma queda que a medida veja.
- **As pranchas** (B3-20): `b3-defensa-1.jpg` (a reta, a curva torta do print e a subida, de perto e de longe) e `b3-defensa-2.jpg` (a
  ponte dos dois lados, a amassada e a ponte no Ultra), nesta pasta; ANTES à esquerda, DEPOIS à direita, no Baixo.
- **Fora:** o GameTest do bloco com a ficha (o escopo o listava; o pedido não, e os GameTests moram no `mods/dev`, fora das famílias desta
  frente): a ficha, a forma pela corda e o desenho foram provados no teste puro e nas fotos.

## 7. A revisão da junção 30 (22/11/2026, o workflow wf_41b8eade-1a4)
Três achados médios, consertados no ramo. A geometria não mudou (as juntas iguais pelos dois vizinhos, o determinismo entre chunks).

| achado | o defeito | o conserto | a prova |
|---|---|---|---|
| 1. a mureta na ponte | a outra coluna do acostamento de um pedaço com a defensa (a lâmina passa por ela) caía na mureta: o cubo de concreto atravessado pela lâmina (de 3% das colunas a 15° a 28% a 44°) | `Defensas.semMureta` (o pedaço pelo `TracadoDaDefensa.daColuna`, pelo chão dela): sem a mureta; a mureta fica nos pedaços sem a defensa, como antes da B3 | o teste do conjunto: nenhum ponto da lâmina por dentro de um cubo |
| 2. a ponte da ravina e da cratera | a existência pelo chão cru não via os carvers nem as crateras: a defensa sumia das pontes deles e a Estrada punha a mureta (a curva torta do print) | a opção (b) da revisão: a existência pelo chão do mundo da coluna dona (o que a Estrada lê); a ponta de cada lado pelo vizinho que está, no cliente; a colisão com as pontas continuando | o teste do conjunto (as emendas, a simetria dos fins) e a foto da curva torta refeita |
| 3. o custo na geração | o chão cru (o `getBaseHeight`, ~2 ms) em toda coluna dona de toda rodovia, até 3 vezes onde há defensa | o chão do mundo já lido pela Estrada (o mesmo array para a defensa, a mureta e o poste de luz): nenhuma medida | o teste (as medidas do `Rodovias.custo()` iguais antes e depois das decisões) e o roteiro `ajuste-b3-custo` no main e no ramo |

**As provas da seção 7** (22/11/2026, 22:54 a 23:22):
- Na vaga leve: o `DefensaContinuaTest` 5 de 5 (o teste novo do conjunto com a Estrada, em 2.608 chunks com as colunas da Estrada: 26.404
  donas, 3.433 colunas sem a mureta, 14.217 com ela, nenhum ponto da lâmina num cubo, 23.722 emendas a 6e-8, 234 de 410 postes tirados e
  nenhum na lâmina, nenhuma medida do chão cru); o `Frente3RTest` 6 de 6; o `ObrasDaQuedaTest` 14 de 14 (a busca da chamada nova no
  `Estrada.place`: a ordem a de antes); o `CacheDeFormasTest` 5 de 5.
- O teste novo achou mais duas coisas, consertadas: a quina da seção na junta entrava até 0,23 bloco na coluna seguinte (na ponta, no cubo
  da mureta): a seção agora é cortada pela linha da faixa; e a lâmina no chão "continuava" com a vizinha um bloco acima, na subida: ela
  agora nunca continua (cada pedaço caído tampado).
- O custo no jogo (o `ajuste-b3-custo`): o main 26.566 medidas do chão cru em 55,9 s, o ramo 24.745 em 53,4 s.
- As fotos refeitas com o código final (o `ajuste-b3-defensa` e o `ajuste-b3-subida`, 23:13 a 23:21): a curva torta de volta com a
  defensa na ponte da ravina; o FPS na ponte 483 no Baixo e 49,1 no Ultra. As pranchas `b3-defensa-1.jpg` e `b3-defensa-2.jpg` refeitas.
