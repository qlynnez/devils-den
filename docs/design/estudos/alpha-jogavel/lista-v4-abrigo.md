# A lista da V4, pacote 2: o abrigo

atualizado: 21/11/2026 (a revisão independente: a luz parada, o que ela sabe na PROCURA, o pilar com a tocha, as fontes de calor, as duas asserções, o vidro da S0 e as mensagens; depois, as decisões do integrador: a luz desce com o pilar, e a luz da base não o deixa de pé; a 2ª onda: o destino longe nas fontes de calor, a meta de nós em campo aberto e a silenciosa na porta e no bloco roído; e as quedas só no cliente: a olhada sem o ponto e a escaladora presa na parede, V4D-09)
cobre: a lista do pacote 2 da V4 (o abrigo: as famílias V-n e V-f) da Alpha jogável: cada meta, degrau, fraqueza e trapaça com o número de partida, o onde, o GameTest e o critério; os casos de borda da marca do posto; o que fica para a parte 2; a nota ao dono sobre a madeira morta

> O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V4.md` (o pacote 2). O pacote 1 (a caça) tem a lista dele à parte. Tudo além das palavras do
> dono é PROPOSTA (os números, os textos, os sons provisórios): o medido vale ([[medido-no-jogo-vale]]). Os GameTests ficam na `GameTestsV4Abrigo`
> (a família `dev-gt-v4-abrigo`), cada teste com criatura num lote próprio (a regra do integrador, 20/11/2026 ~02:35); os da corrida da escaladora
> na parede (V4D-09), na `GameTestsV4Corrida` (21/11/2026: a família estava com a AA-V6).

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
| V4A-05 | as fontes de calor | a lista das fogueiras acesas (as entidades de bloco `CAMPFIRE`, a do jogo e a das almas) num cubo de 25 (±12) em volta dela e do alvo, refeita a cada 10 tiques ou quando o alvo anda 4 blocos; só nos chunks carregados. O centro do alvo é UM só em todas as chamadas: o jogador, quando ela tem alvo; o alvo do caminho, só sem ele (21/11/2026: antes o tique da navegação passava o alvo do caminho e a saída de emergência o jogador, e a lista se refazia ~1 vez por tique na PROCURA). O DESTINO de uma busca longe dela e do alvo (a pista da PROCURA, o recuo, o rondar) também entra: a busca varre o cubo dele, sem mudar o centro nem o relógio (a 2ª onda, 21/11/2026: com o centro único, o caminho até a pista a mais de 12 blocos não enxergava a fogueira acesa perto dela) | `FontesDeCalor`, `NavegacaoDaCriatura.centroDoAlvo` e `FontesDeCalor.incluirDestino` | GameTests da fogueira, `asFontesSeRefazemACada10Tiques` (≤ 36 varreduras em 300 tiques; o `[medida]` dá as varreduras por tique e os µs de cada uma) e `oCaminhoLongeEnxergaAFogueiraDoDestino` |
| V4A-06 | o custo de cada busca | os nós visitados e o tempo de cada busca anotados (nenhum teste afirma tempo). O teto é o do jogo (o seguir 48 × 16 = 768: a busca para em 767), e conferir o teto não pode falhar. A META de ≤ 500 nós vale em CAMPO ABERTO (PROPOSTA: o caminho de ~20 blocos que contorna o raio de uma fogueira acesa), onde a busca pode ir ao teto e a meta pode falhar; o corredor fechado tem ~44 lugares e não tem meta (a de 200, até a 2ª onda de 21/11/2026, não podia falhar) | `MedidaDasBuscas` | GameTests `oCaminhoLongeEnxergaAFogueiraDoDestino` (a meta) e `oCorredorComFogueira` (o `[medida]` no log) |
| V4A-07 | fugir do calor | dentro do raio de uma fogueira acesa, ela sai (para longe dela) e não volta enquanto queima | `FugirDoCalor` (prioridade 1) | GameTest `elaFogeDoCalor` |

## B. A fogueira que queima lenha (a família V-f: o mixin no mod das criaturas)

| id | o quê | o número de partida | o onde | a prova |
|---|---|---|---|---|
| V4B-01 | acesa, queima | 3 a 6 min na 1ª vez que acende (a lenha da receita: as 3 toras) | `FogueiraMixin` (`CampfireBlockEntity.cookTick`) | GameTest `aFogueiraQueimaLenha` |
| V4B-02 | a lenha soma | o clique com tora, tábua ou carvão (a tag `devilsden_criaturas:lenha`): +2 a 4 min; o teto de 12 a 15 min guardados (o teto de cada fogueira sai da posição); cheia, recusa sem gastar | `FogueiraMixin` (`CampfireBlock.use`) | idem |
| V4B-03 | acabou, apaga | o `LIT` vira falso, com o chiado e a fumaça; a lenha fica em 0; acesa de novo sem lenha, apaga no tique seguinte ("Sem lenha.") | idem | idem |
| V4B-06 | as mensagens nas duas línguas | "A fogueira está cheia." e "Lenha para uns N min." pelo `Component.translatable`, com as chaves `devilsden_criaturas.fogueira.cheia` e `.lenha` no `en_us.json` e no `pt_br.json` (os textos são PROPOSTA); nenhum texto fixo ao jogador no código do mod (o `/dd criatura abrigo` é só do mod de teste) (21/11/2026) | `Fogueiras` | JUnit `LinguasDasCriaturasTest` (o módulo inteiro: toda chave do código nas duas línguas, os dois arquivos com as mesmas chaves; o pedido do integrador, da proposta da V4-p1) |
| V4B-04 | o raio só acesa | o avaliador só lê a fogueira com o `LIT` | `FontesDeCalor` | GameTest `aFogueiraApagaEElaChega` |
| V4B-05 | ela nunca apaga | nenhum código dela apaga a fogueira ou a tocha. A célula que SEGURA uma luz não se rói (D-06): a tocha de parede presa nela, a luz em pé em cima, a lanterna pendurada embaixo. No pilar (F-01), a luz presa na coluna DESCE junto ao afundar: a tocha de parede fica na mesma face, uma altura abaixo, e a luz em pé fica em cima do bloco novo do topo; se o lugar novo não a aceita (ocupado, ou sem apoio), ela fica no lugar de antes, sem cair como item (a decisão do integrador, 21/11/2026: o pilar com a luz não fica de pé, sem zona segura eterna; no 1º conserto, o `449c80e6`, ela trocava de parede e o pilar ficava de pé). A luz presa na BASE do pilar também não o deixa de pé: a base que a segura se rói (D-06), e a luz fica no mesmo lugar, presa no bloco que desce para a altura da base, na mesma face; sem apoio ali, desce junto, como a do topo (a 2ª decisão do integrador, 21/11/2026). Os dados da entidade de bloco descem com a luz: a fogueira acesa no topo desce acesa, com a mesma lenha | `TempoDeRoer.seguraLuz`, `RoerOAbrigo.afundarColuna` e `RoerOAbrigo.doPilar` | GameTests `aFogueiraApagaEElaChega`, `aCasaComAsTochasDoKitSeRoi`, `oPilarComTochaNoTopoAfundaComALuz`, `oPilarComTochaSemLugarNovoAfundaEATochaFica`, `oPilarComTochaNaBaseAfunda` e `oPilarComAFogueiraNoTopoAfundaComALenha` (nenhuma tocha nem item cai) |

## C. A marca do posto (V-f: `MarcaDoPosto`, o mixin do `BlockItem`)

| id | o quê | o número de partida | o onde | a prova |
|---|---|---|---|---|
| V4C-01 | o anexo do chunk | `devilsden_criaturas:postos`, persistente: {o bloco: [as posições]}; só existe no chunk em que o jogador pôs | `MarcaDoPosto` | GameTest `oAnexoGravaOPostoEApagaOQuebrado` |
| V4C-02 | grava ao pôr | o `BlockItem.place` (um `@WrapOperation` no `placeBlock`), só com jogador; as duas metades da porta e da cama; o `setUnsaved(true)` depois de cada mudança | `BlocoPostoMixin` | idem: desde 21/11/2026 a bandeira do chunk sai antes de cada mudança de marca SEM mudança de bloco (o marcar, o desmarcar e a marca velha que a leitura apaga) e tem de voltar (antes, o próprio teste mudava blocos no chunk: a conferência não podia falhar) |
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
| V4D-02 | onde roer | quando a caçada não tem caminho até onde ela ACHA que ele está, um 2º caminho que atravessa os blocos postos (o custo pelo tempo de roer) diz onde abrir: a 1ª célula posta do caminho, as duas alturas do corpo dela. Ela só sabe o que percebe (a regra da caça, `lista-v4p1.md`): na CACA com ele à vista ou no faro, o lugar dele; na CACA sem perceber, o último ponto conhecido; na PROCURA, a pista (o som, o diretor, o último visto); nunca o lugar de verdade sem sentido nenhum (21/11/2026: antes o abrigo e o cavar usavam o `getTarget()`, que a perda não tira) | `PlanoDaBrecha`, `MetasDoAbrigo.ondeEle` | GameTests `aBrechaNoComodoDePedregulho` e `naProcuraElaNaoSabeOndeEleEsta` |
| V4D-03 | pela dureza | um bloco por vez: < 1, 4 a 8 s; 1 a 2,5, 15 a 30 s; 2,5 a 10, 45 a 90 s; ≥ 10 (ou o inquebrável), nunca | `TempoDeRoer` | JUnit `AbrigoTest`; GameTest `aBrechaNoComodoDePedregulho` (o 1º bloco de pedregulho sai de 15 a 30 s depois da 1ª rachadura) |
| V4D-04 | a rachadura e o estalo | o `destroyBlockProgress` (os dois lados a 32 blocos) e o estalo molhado a 16 blocos a cada 1 s, desde o 1º segundo. Da SILENCIOSA (a regra da V6, "só a menos de 8 blocos"; o pedido do integrador, achado pela V6, 21/11/2026), a porta que ela abre e o bloco que ela rói só se ouvem a menos de 8 blocos: o som da porta (o do `setOpen`, nos BLOCOS desde a 3ª onda) e o evento do bloco que quebra (o 2001) vão pelo pacote direto, o caminho do `TocadorDoAbrigo`; quem está de 8 a 64 blocos vê as partículas do bloco, sem o som (o limite das partículas desligado desde a 3ª onda: antes, só até 32). Desde a 3ª onda (21/11/2026, com a V6), também o que quebra por tabela com o bloco dela (a outra metade da porta de ferro, a escada, a placa, o botão e a alavanca presos, a planta comum em cima; a moldura, o quadro e o nó da guia, que caem na hora, com o som nas mesmas condições do jogo): a `QuebraCalada` (a porta abre e o bloco quebra igual); no pilar que afunda, o pendurado da base fica preso no bloco que desceu, se ele o segura (o vaso de flor, por exemplo, não segura), e senão cai como no jogo (a 4ª e a 5ª onda); fica de fora o que quebra num tique depois, pelo tique agendado: a cana-de-açúcar, o cacto, o bambu já crescido, as trepadeiras-choronas, as retorcidas e as das cavernas, a alga (e o talo de alga), a planta e a flor do coro, o caule da plantaforma grande, o andaime, o espeleotema pontiagudo em pé e o bloco que cai; e o que se apoia neles quebra junto, no tique deles, também fora da zona (por exemplo, a folha da plantaforma grande em cima do caule; a tocha, a placa, o botão, a alavanca ou a escada presos no bloco que cai, que estouram com o som do jogo); a muda de bambu e a trepadeira comum quebram na hora e já saem caladas (o doc 23 V6.4) | `RoerOAbrigo`, `som/QuebraCalada` | GameTests (a rachadura medida), `aPortaQueASilenciosaAbreSoSeOuveDePerto` (a porta e o rangido separados pelo tom), `oBlocoQueASilenciosaRoiSoSeOuveDePerto`, `aPortaDeFerroQueASilenciosaRoiSoSeOuveDePerto`, `oQueCaiComOBlocoDaSilenciosaSoSeOuveDePerto`, `oPenduradoDaSilenciosaSoaComoNoJogo` e `osPenduradosNaBaseDoPilarFicamComASilenciosa` |
| V4D-05 | a luz NA BRECHA a faz trocar de parede (reescrita em 21/11/2026) | só três casos, como o pedido (V4:134, "a luz na mão ou o fogo NA BRECHA"): o fogo ou a fogueira acesa no cubo 3 × 3 × 3 em volta da célula; o alvo a ≤ 3 blocos dela com luz ≥ 8 na mão; a luz que APARECEU no cubo depois da 1ª rachadura (ou batida) daquele plano, a reação do jogador. Ela larga, a rachadura some e o lugar fica evitado por 45 s. Antes, QUALQUER luz no cubo contava: as tochas de parede de dentro protegiam a casa para sempre. O pilar com a luz presa não é caso de troca: a luz desce com a coluna (B-05) | `RoerOAbrigo.luzNaBrecha` | GameTest `aTochaNaBrechaATrocaDeParede` (a tocha posta na 1ª rachadura) |
| V4D-06 | a luz PARADA não para o roer (reescrita em 21/11/2026) | a luz que já estava lá quando ela começou não conta, perto ou longe da brecha: a tocha de dentro, a de parede junto da brecha, as 4 do kit. Só a célula que SEGURA a luz não se rói (ela nunca apaga nada, B-05): a brecha sai pela coluna ao lado. A exceção é o pilar que afunda (`RoerOAbrigo.doPilar`: a célula debaixo de onde ela acha que ele está, com a coluna posta em cima): a base que segura a luz se rói, e a luz fica presa no bloco que desce (B-05; 21/11/2026). Sem zona segura eterna: a Q12 (a); o cômodo iluminado seguro para sempre era a (b), que o dono não escolheu | `TempoDeRoer.seguraLuz` | GameTests `aCasaComAsTochasDoKitSeRoi` (a casa 5 × 5 de pedregulho posto com as 4 tochas do kit no meio de cada face de dentro, N2: a brecha em até 2 min, nenhuma troca, nenhuma tocha cai) e `aTochaNaBrechaATrocaDeParede` (a tocha de dentro acesa o teste todo) |
| V4D-07 | a N1 só arranha e bate | na N1 nada sai nem abre: ela arranha (o som do material) e bate, uma vez a cada 1 a 1,5 s, e troca de lugar a cada 15 a 30 s. Cada batida (e a da porta na N2) manda o evento BATER (107) e cada estalo do roer o ROER (106), que a V3 anima (o contrato do `EventosDaCriatura`; desde 22/11/2026: antes só o `swing`, que o nosso modelo não mostra) | `RoerOAbrigo` | GameTests `aPortaNaN1SoApanha` e `aPortaNaN2Abre` (o BATER saiu) e `aBrechaNoComodoDePedregulho` (o ROER saiu) |
| V4D-08 | a noite pesada | o roer 30% mais rápido (o tempo ÷ 1,3); a ordem é do diretor (a V5), na entidade (`pesada()`) | `TempoDeRoer` | JUnit `AbrigoTest` |
| V4D-09 | quando ela olha, e a escaladora presa na parede (21/11/2026, as quedas só no cliente; o conserto aprovado pelo integrador ~19:4x: ela cerca e rompe o abrigo) | a olhada (o `canUse`) vem a cada 20 tiques quando ela sabe do alvo e de um ponto; sem um deles, a olhada NÃO gasta a vaga (no 1º tique dela as metas vêm antes da percepção, e o ponto ainda não existe). A caçada alcança? pela busca do caminho; no ar (o pulo, a queda, o sair da terra, a subida livre da que escala), na dúvida, alcança (nada de roer nem cavar por engano). A escaladora PRESA na parede (o gene, escalando, fora do chão e batendo em cima: o beiral, o teto) não conta como no ar: o alcançar se julga pelo chão debaixo dela, e a brecha sai dali. A regra é a ESTREITA (aprovada pelo integrador, 21/11/2026 20:1x): "presa" é só a que não sobe mais; a larga (toda escaladora na parede) quebraria a F-01 ("a que escala sobe"), porque no meio da subida do pilar o chão debaixo dela não alcança o alvo lá em cima, e ela largaria a subida para roer a base. A subida livre (o pilar, a parede sem beiral) segue como antes, "no ar". O caso que ela deixa de fora, de propósito: a parede SEM beiral de um abrigo fechado (o telhado rente às paredes), onde ela sobe, chega ao telhado e, lá em cima, no chão, planeja a brecha do telhado. A olhada NO AR também não gasta a vaga (aprovado pelo integrador, 21/11/2026 22:2x): ela planeja no 1º momento em que pisa, no telhado ou na base; antes, na parede sem beiral, as olhadas a pegavam fora do chão a cada volta (sobe, chega ao alto, cai, sobe de novo), e o plano vinha por volta do tique 120 (as rodadas no cliente de 21/11/2026, 22:08 e 22:13). A F-01 fica: na subida livre ela segue subindo. Cada saída da olhada deixa o porquê no `estado.motivo` (o diagnóstico), que a falha dos GameTests mostra | `RoerOAbrigo.canUse`, `MetasDoAbrigo.noAr`, `presaNaParede` e `sondarDoChao` | GameTests `aEscaladoraNaParedeSemOPontoRoi` (o cômodo da brecha, sem beiral: o plano em até 3 s; vermelho com a olhada no ar gastando a vaga) e `aEscaladoraPresaSobOBeiralRoi` (o abrigo fechado com beiral: a 1ª rachadura em 15 s, sem a saída de emergência antes; vermelho no código de antes, com as olhadas "no ar, escalando") |

## E. As portas e o vidro, por noite

| id | o quê | N1 | N2 em diante | a prova |
|---|---|---|---|---|
| V4E-01 | a porta de madeira posta (a porta, o alçapão, o portão da cerca) | só apanha (as batidas) | ela a abre em 6 a 10 s, com o rangido, e a deixa aberta | GameTests `aPortaNaN1SoApanha` e `aPortaNaN2Abre` |
| V4E-02 | o vidro posto (os blocos e os painéis: as tags de vidro da convenção, o som de vidro do jogo ou o VIDRO da S0: o balcão, o box, as garrafas; 21/11/2026) | só arranha | quebra em 1 a 2 s | GameTests `oVidroPostoQuebra` e `oVidroDaDecoracaoEVidro` |
| V4E-03 | o resto posto (a porta de ferro: dureza 5, 45 a 90 s) | só arranha | pelo roer (D-03) | — |
| V4E-04 | a janela gerada (o `vidro` das Ruínas) | nunca | nunca (não tem marca) | GameTest `oBlocoGeradoNunca` |

## F. As trapaças

| id | a trapaça | o que ela faz | a prova |
|---|---|---|---|
| V4F-01 | o pilar | a que escala sobe (a navegação da aranha e o `onClimbable` do pacote 1); a que não escala rói a base posta, e a coluna posta de cima AFUNDA um bloco (o `setBlock` de cada bloco, as marcas descem junto; não o `FallingBlockEntity` que esta linha dizia até 21/11/2026); a luz presa na coluna desce junto, e a presa na base fica, presa no bloco que desce (B-05); a V5 escolhe a que escala | GameTests `oPilarAfunda`, `oPilarComTochaNoTopoAfundaComALuz`, `oPilarComTochaSemLugarNovoAfundaEATochaFica`, `oPilarComTochaNaBaseAfunda` e `oPilarComAFogueiraNoTopoAfundaComALenha` |
| V4F-02 | o buraco tampado | o tampão posto se rói (da N2); se não se rói (o tampão sem marca, duro), ela cava e sai na célula livre mais perto de onde ela acha que ele está (D-02: o percebido, o último ponto, a pista) dentro do buraco, ou no chão a ≤ 2 blocos dali, com o som de terra antes. O cavar (e o do túnel, F-03) só arma com o plano da brecha que não saiu SEM fogueira acesa perto (a ≤ o raio dela + 2 dela ou de onde ela acha que ele está): o sem plano pelo calor é passageiro, a brecha posta segue lá (o 22º expresso, 22/11/2026: a fogueira apagava e ela cavava para dentro do cômodo de terra posta) | GameTests `oBuracoTampadoSeRoi`, `oBuracoSemTampaoPostoElaCava` e `aFogueiraQueApagaNaoArmaOCavar` (na `GameTestsV4Corrida`: a fogueira apaga logo depois de uma olhada sem plano; vermelho antes, sempre) |
| V4F-03 | o túnel de 1 de altura | a caixa rastejando é 1,25 × a escala da V2 (de 0,70 a 1,40): de 0,875 a 1,75. Abaixo da escala 0,8 ela fica abaixo de 1 bloco, cabe e entra andando (há caminho, e o cavar não arma); a que não cabe se enterra e sai ao lado do jogador (o mesmo cavar). ⛑ 22/11/2026: antes, a linha dizia que a caixa de 1,25 nunca cabia (a escala da V0) | GameTest `oTunelDeUmDeAltura` (com a semente que não cabe: a caixa acima de 1,05) |
| V4F-04 | as flechas do alto | ferida por flecha do alvo que ela não alcança: se enterra e sai do outro lado do alvo | GameTest `asFlechasDoAlto` |
| V4F-05 | a queda, o sufocar, o cacto | imune (a V0) | `GameTestsV0.asImunidades` |
| V4F-06 | a saída de emergência | presa por mais de 2 s (40 tiques) com o caminho andando e sem chegar 0,5 bloco mais perto do alvo: se enterra e sai a 16 a 24 blocos de onde ela acha que ele está (D-02; 21/11/2026: antes, do lugar de verdade), fora da TELA dele (o cone de 80° do `LugarDeNascer.naTela`, o mesmo da V5 e da V4-p1; 21/11/2026, o pedido do integrador: os 60° da `Visao.viu` caíam dentro da tela com o FOV de 90 a 110 ou numa 21:9); o tempo presa fica medido para a V5 | GameTests `aSaidaDeEmergencia` e `oForaDaVistaDaSaidaEOForaDaTela` (a ~70° do olhar conta como visto; a ~84°, não) |
| V4F-07 | a emboscada no teto | PARTE 2 (declarada no pedido): presa sob um bloco, sem gravidade, cai quando o jogador passa embaixo | — |

O cavar, as flechas e a saída usam o `enterrarEVoltar(tiques, destino)` da entidade (o pacote 1, no ramo desde o merge do `ccf842f4`),
pela `PonteDaEntidade`, que toca o som de terra no destino na hora do pedido.

## G. Os contratos

| com | o quê |
|---|---|
| o pacote 1 (V-e) | `noite()`, `pesada()` (a V5 escreve; o abrigo só lê); `enterrarEVoltar(int, @Nullable BlockPos)`; o `onClimbable` e o ESCALANDO; o `setCanFloat(true)` religado na `NavegacaoDaCriatura.criar`; as prioridades (o abrigo 1 e 2, o boiar 3, a caça 4); os eventos 106 (o roer) e 107 (o bater), reservados pelo integrador em 20/11/2026 (`EventosDaCriatura.ROER` e `BATER`; o 104 e o 105 são o recuo do facho e o golpe sem efeito, da caça); o `RoerOAbrigo` os manda desde 22/11/2026 (o ROER no 1º estalo e a cada 20 tiques do roer, o BATER a cada batida e arranhão; o `swing` saiu: a V4D-07) |
| a V5 | a noite N e a pesada na entidade; os avisos do abrigo (`AvisosDoAbrigo`: a brecha aberta em X s, a porta aberta, a troca de parede, a saída de emergência, o cavar) para o registro; o tempo presa (`EstadoDoAbrigo.tiquesPresa`) |
| a V6 | os ganchos do som (`SonsDoAbrigo`: o roer, o arranhar, o bater, o rangido, a terra, o apagar da fogueira); desde 20/11/2026 o `TocadorDoAbrigo` da V6: o roer e o arranhar são os dela, e a batida e o rangido da porta, a terra, o cavar e a fogueira seguem o som do jogo (o `PROVISORIO`) |
| a V3 | o roer, o bater e o arranhar como animação: as ações dos eventos 106 (`roer`) e 107 (`bater`) já existem na V3, e o abrigo os emite desde 22/11/2026 (a V4D-07) |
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
