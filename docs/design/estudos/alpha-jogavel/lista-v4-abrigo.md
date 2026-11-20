# A lista da V4, pacote 2: o abrigo

atualizado: 20/11/2026
cobre: a lista do pacote 2 da V4 (o abrigo: as famílias V-n e V-f) da Alpha jogável: cada meta, degrau, fraqueza e trapaça com o número de partida, o onde, o GameTest e o critério; os casos de borda da marca do posto; o que fica para a parte 2; a nota ao dono sobre a madeira morta

> O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V4.md` (o pacote 2). O pacote 1 (a caça) tem a lista dele à parte. Tudo além das palavras do
> dono é PROPOSTA (os números, os textos, os sons provisórios): o medido vale ([[medido-no-jogo-vale]]). Os GameTests ficam na `GameTestsV4Abrigo`
> (a família `dev-gt-v4-abrigo`), cada teste com criatura num lote próprio (a regra do integrador, 20/11/2026 ~02:35).

## As palavras do dono que mandam aqui

"A fraqueza dela vai ser o fogo, calor e a luz do sol" (`docs/design/03-alpha-jogavel.md:41-42`); "Não tem um jeito definitivo de matá-la"
(`:40`). A Q12 (a): a fogueira afasta enquanto queima e apaga sozinha sem lenha; a Q17: ela rói devagar o que o JOGADOR construiu, nunca o que o
mundo gerou, da 2ª noite, pela dureza (o padrão do plano até a resposta).

## A. A navegação (a família V-n: `navegacao/*`)

| id | o quê | o número de partida | o onde | a prova |
|---|---|---|---|---|
| V4A-01 | a navegação nossa | a do chão (`NavegacaoDoChao`) ou a da aranha (`NavegacaoQueEscala`, da `WallClimberNavigation`) quando o gene escala; as duas com o avaliador nosso | `NavegacaoDaCriatura.criar` | GameTest `aNavegacaoEhANossa` |
| V4A-02 | a fogueira ACESA fecha o caminho | os nós a ≤ R blocos dela ficam fechados (o "custo muito alto" do plano, na prática o nó fechado: com custo, ela entraria no raio atrás do jogador); R de 4 a 6 por criatura (a semente, o sal `0xA1FA_0480`) | `AvaliadorDaCriatura` | GameTests `oCorredorComFogueira` e `aFogueiraApagaEElaChega` |
| V4A-03 | a luz de bloco ≥ 8 custa | +1,5 por nó na luz de 8 a 11; +3 de 12 a 15 (ela prefere o escuro, mas passa) | `CustosDoCaminho.custoDaLuz` | JUnit `AbrigoTest`; GameTest `elaPrefereOEscuro` |
| V4A-04 | a lava, o magma e o fogo do chão: não pisa, sem raio | `DAMAGE_FIRE` e `LAVA` fechados; o `DANGER_FIRE` (o vizinho do fogo, raio 1 do jogo) custa 0 | os custos da criatura (`setPathfindingMalus`) | GameTest `oLagoDeLavaNaoFazBolha` |
| V4A-05 | as fontes de calor | a lista das fogueiras acesas (as entidades de bloco `CAMPFIRE`, a do jogo e a das almas) num cubo de 13 (±6) em volta dela e do alvo, refeita a cada 10 tiques; só nos chunks carregados | `FontesDeCalor` | GameTests da fogueira |
| V4A-06 | o custo de cada busca | os nós visitados ≤ 768 (o seguir 48 × 16) e o tempo de cada busca anotado (nenhum teste afirma tempo) | `MedidaDasBuscas` | GameTest `oCorredorComFogueira` (o `[medida]` no log) |
| V4A-07 | fugir do calor | dentro do raio de uma fogueira acesa, ela sai (para longe dela) e não volta enquanto queima | `FugirDoCalor` (prioridade 1) | GameTest `elaFogeDoCalor` |

## B. A fogueira que queima lenha (a família V-f: o mixin no mod das criaturas)

| id | o quê | o número de partida | o onde | a prova |
|---|---|---|---|---|
| V4B-01 | acesa, queima | 3 a 6 min na 1ª vez que acende (a lenha da receita: as 3 toras) | `FogueiraMixin` (`CampfireBlockEntity.cookTick`) | GameTest `aFogueiraQueimaLenha` |
| V4B-02 | a lenha soma | o clique com tora, tábua ou carvão (a tag `devilsden_criaturas:lenha`): +2 a 4 min; o teto de 12 a 15 min guardados (o teto de cada fogueira sai da posição); cheia, recusa sem gastar | `FogueiraMixin` (`CampfireBlock.use`) | idem |
| V4B-03 | acabou, apaga | o `LIT` vira falso, com o chiado e a fumaça; a lenha fica em 0; acesa de novo sem lenha, apaga no tique seguinte ("Sem lenha.") | idem | idem |
| V4B-04 | o raio só acesa | o avaliador só lê a fogueira com o `LIT` | `FontesDeCalor` | GameTest `aFogueiraApagaEElaChega` |
| V4B-05 | ela nunca apaga | nenhum código dela apaga a fogueira ou a tocha; a tocha presa no bloco que ela rói está "na brecha" (D-05): ela troca de parede antes de o bloco sair | — | GameTests `aFogueiraApagaEElaChega` e `aTochaNaBrechaATrocaDeParede` |

## C. A marca do posto (V-f: `MarcaDoPosto`, o mixin do `BlockItem`)

| id | o quê | o número de partida | o onde | a prova |
|---|---|---|---|---|
| V4C-01 | o anexo do chunk | `devilsden_criaturas:postos`, persistente: {o bloco: [as posições]}; só existe no chunk em que o jogador pôs | `MarcaDoPosto` | GameTest `oAnexoGravaOPostoEApagaOQuebrado` |
| V4C-02 | grava ao pôr | o `BlockItem.place` (um `@WrapOperation` no `placeBlock`), só com jogador; as duas metades da porta e da cama; o `setUnsaved(true)` depois de cada mudança | `BlocoPostoMixin` | idem |
| V4C-03 | apaga ao quebrar | o `PlayerBlockBreakEvents.AFTER` | `MarcaDoPosto.iniciar` | idem |
| V4C-04 | vale só o mesmo bloco | a marca só vale se o bloco do lugar é o que o jogador pôs; a marca velha some quando lida | `MarcaDoPosto.posto` | idem |
| V4C-05 | sair e voltar ao chunk | a marca volta igual: o chunk gravado leva o anexo, e o lido o devolve | — | GameTest (o `ChunkSerializer` do próprio chunk) e a rodada (o salto de 2.000 blocos e a volta) |

Os casos de borda (o que não se marca não se rói: o erro a favor do jogador):

| o caso | o que acontece |
|---|---|
| o pistão empurra o bloco posto | o bloco no lugar novo não tem marca (não se rói); a marca velha fica sem efeito (o lugar tem outro bloco) e some quando lida |
| o bloco que cai (a areia, o cascalho, a bigorna) | a marca fica no lugar onde foi posto; o bloco que pousou não tem marca |
| a explosão, o fogo que queima, a água que leva | o lugar muda de bloco: a marca perde o efeito |
| o balde (água, lava) | não é `BlockItem`: nada se marca. O balde de neve fofa é: a neve posta se rói (< 1: 4 a 8 s) |
| o bloco que muda sozinho (a terra que vira grama, o pó de concreto que endurece, o cobre que oxida) | o bloco não é mais o posto: não se rói |
| o `/setblock`, o `/fill`, a estrutura, o dispensador | sem jogador: nada se marca |
| o pistão que leva um bloco igual para um lugar marcado e vazio | a marca volta a valer (o único erro contra o jogador; raro) |

## D. O roer (V-f: `RoerOAbrigo`, o `PlanoDaBrecha`)

| id | o quê | o número de partida | o onde | a prova |
|---|---|---|---|---|
| V4D-01 | só o posto | ela rói só as posições marcadas; o que o mundo gerou é intocável | `PlanoDaBrecha` | GameTest `oBlocoGeradoNunca` |
| V4D-02 | onde roer | quando a caçada não tem caminho até o alvo, um 2º caminho que atravessa os blocos postos (o custo pelo tempo de roer) diz onde abrir: a 1ª célula posta do caminho, as duas alturas do corpo dela | `PlanoDaBrecha` | GameTest `aBrechaNoComodoDePedregulho` |
| V4D-03 | pela dureza | um bloco por vez: < 1, 4 a 8 s; 1 a 2,5, 15 a 30 s; 2,5 a 10, 45 a 90 s; ≥ 10 (ou o inquebrável), nunca | `TempoDeRoer` | JUnit `AbrigoTest`; GameTest `aBrechaNoComodoDePedregulho` (o 1º bloco de pedregulho sai de 15 a 30 s depois da 1ª rachadura) |
| V4D-04 | a rachadura e o estalo | o `destroyBlockProgress` (os dois lados a 32 blocos) e o estalo molhado a 16 blocos a cada 1 s, desde o 1º segundo | `RoerOAbrigo` | GameTest (a rachadura medida) |
| V4D-05 | a luz na brecha a faz trocar de parede | uma fonte de luz (tocha, lanterna, fogo, a fogueira acesa) no cubo 3 × 3 × 3 em volta do bloco roído, ou o alvo a ≤ 3 blocos dele com luz ≥ 8 na mão: ela larga, a rachadura some e o lugar fica evitado por 45 s | `RoerOAbrigo` | GameTest `aTochaNaBrechaATrocaDeParede` |
| V4D-06 | a luz parada não para | a tocha de dentro, a ≥ 2 blocos da brecha, não conta | idem | idem (a tocha de dentro fica acesa o teste todo) |
| V4D-07 | a N1 só arranha e bate | na N1 nada sai nem abre: ela arranha (o som do material) e bate, uma vez a cada 1 a 1,5 s, e troca de lugar a cada 15 a 30 s | `RoerOAbrigo` | GameTest `aPortaNaN1SoApanha` |
| V4D-08 | a noite pesada | o roer 30% mais rápido (o tempo ÷ 1,3); a ordem é do diretor (a V5), na entidade (`pesada()`) | `TempoDeRoer` | JUnit `AbrigoTest` |

## E. As portas e o vidro, por noite

| id | o quê | N1 | N2 em diante | a prova |
|---|---|---|---|---|
| V4E-01 | a porta de madeira posta (a porta, o alçapão, o portão da cerca) | só apanha (as batidas) | ela a abre em 6 a 10 s, com o rangido, e a deixa aberta | GameTests `aPortaNaN1SoApanha` e `aPortaNaN2Abre` |
| V4E-02 | o vidro posto (os blocos e os painéis: as tags de vidro, ou o som de vidro) | só arranha | quebra em 1 a 2 s | GameTest `oVidroPostoQuebra` |
| V4E-03 | o resto posto (a porta de ferro: dureza 5, 45 a 90 s) | só arranha | pelo roer (D-03) | — |
| V4E-04 | a janela gerada (o `vidro` das Ruínas) | nunca | nunca (não tem marca) | GameTest `oBlocoGeradoNunca` |

## F. As trapaças

| id | a trapaça | o que ela faz | a prova |
|---|---|---|---|
| V4F-01 | o pilar | a que escala sobe (a navegação da aranha e o `onClimbable` do pacote 1); a que não escala rói a base posta, e a coluna posta de cima cai (`FallingBlockEntity`); a V5 escolhe a que escala | GameTest `oPilarAfunda` |
| V4F-02 | o buraco tampado | o tampão posto se rói (da N2); se não se rói (o tampão sem marca, duro), ela cava e sai na célula livre mais perto do jogador dentro do buraco, ou no chão a ≤ 2 blocos dele, com o som de terra antes | GameTests `oBuracoTampadoSeRoi` e `oBuracoSemTampaoPostoElaCava` |
| V4F-03 | o túnel de 1 de altura | a caixa dela (1,25) não cabe: ela se enterra e sai ao lado do jogador (o mesmo cavar) | GameTest `oTunelDeUmDeAltura` |
| V4F-04 | as flechas do alto | ferida por flecha do alvo que ela não alcança: se enterra e sai do outro lado do alvo | GameTest `asFlechasDoAlto` |
| V4F-05 | a queda, o sufocar, o cacto | imune (a V0) | `GameTestsV0.asImunidades` |
| V4F-06 | a saída de emergência | presa por mais de 2 s (40 tiques) com o caminho andando e sem chegar 0,5 bloco mais perto do alvo: se enterra e sai a 16 a 24 blocos do alvo, fora da vista dele; o tempo presa fica medido para a V5 | GameTest `aSaidaDeEmergencia` |
| V4F-07 | a emboscada no teto | PARTE 2 (declarada no pedido): presa sob um bloco, sem gravidade, cai quando o jogador passa embaixo | — |

O cavar, as flechas e a saída usam o `enterrarEVoltar(tiques, destino)` da entidade (o pacote 1, no ramo desde o merge do `ccf842f4`),
pela `PonteDaEntidade`, que toca o som de terra no destino na hora do pedido.

## G. Os contratos

| com | o quê |
|---|---|
| o pacote 1 (V-e) | `noite()`, `pesada()` (a V5 escreve; o abrigo só lê); `enterrarEVoltar(int, @Nullable BlockPos)`; o `onClimbable` e o ESCALANDO; o `setCanFloat(true)` religado na `NavegacaoDaCriatura.criar`; as prioridades (o abrigo 1 e 2, o boiar 3, a caça 4); os eventos 104 (o roer) e 105 (o bater) propostos (hoje o `swing`) |
| a V5 | a noite N e a pesada na entidade; os avisos do abrigo (`AvisosDoAbrigo`: a brecha aberta em X s, a porta aberta, a troca de parede, a saída de emergência, o cavar) para o registro; o tempo presa (`EstadoDoAbrigo.tiquesPresa`) |
| a V6 | os ganchos do som (`SonsDoAbrigo`: o roer, o arranhar, o bater, o rangido, a terra, o apagar da fogueira), hoje com os sons do jogo provisórios |
| a V3 | o roer, o bater e o arranhar como animação (os eventos 104 e 105, a pedir ao V-e) |
| a L0 | a lenha da fogueira (a tora, a tábua e o carvão) e a espada de fogo |

## H. A nota ao dono: a madeira morta nas construções

O tronco e as tábuas mortas queimam como o carvalho (`BlocosTerra.java:68-69`), e o fogo espalha (`FireBlock.java:188-215`). Onde o mundo os usa
(o grep de 20/11/2026): as casas de estilo MADEIRA (paredes, pisos, lajes e telhados de tábuas mortas, pilares e faixas de tronco morto,
`Construcao.java:86-87`), que as borracharias (45%), as estações (15%) e os prédios sorteiam; o piso de tábuas do estilo TIJOLO (`:83`); o
tronco das obras (`:403`) e as tábuas no furo (`:471`); as árvores mortas (`ArvoreMorta.java`); a cerca da rodovia (`CercaDaRodovia.java:649`);
a indústria, o aterro, a rotatória, a estrada, a pista e o mobiliário da rua. A escada de tábuas mortas (`BlocosRuinas.java:140`) NÃO queima
(não está no `FlammableBlockRegistry`). **O fogo que o jogador acende contra ela pode queimar uma vila de madeira.** A regra "nada gerado
aceso" é da geração; o fogo do jogador é jogo. A pergunta ao dono: fica assim (o fogo espalha), ou a madeira das construções não pega fogo?

## I. A parte 2 (declarada)

A emboscada no teto (V4F-07). Se o teto do custo chegar antes: as flechas do alto (V4F-04).
