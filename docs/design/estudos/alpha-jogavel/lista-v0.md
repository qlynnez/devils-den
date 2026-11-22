# A lista da V0: o tronco da criatura

atualizado: 21/11/2026
cobre: a 1ª tarefa da frente V0 (o tronco da criatura da Alpha jogável): cada peça do tronco (a entidade sem disco, o "não morre", o desenho a 96 blocos, a noite por faixa, o sono, o Pacífico, o tipo de dano, o diretor mínimo, os contratos e os encaixes, o desenho provisório, o `/dd criatura` e o GameTest), onde mora, o número de partida e o mínimo e o teto que o teste confere

> O que está aqui é **PROPOSTA do agente** (os números, os nomes, os textos), salvo as palavras do dono citadas no pedido
> (`docs/design/03-alpha-jogavel.md:34-42`). O pedido é o `pedidos/V0.md`; a arquitetura, o `plano.md` 2.1. Os números de partida são
> do plano (a tabela "Os números PROPOSTOS"); as frentes de depois (a V2, a V4 e a V5) os calibram pelo medido.

## 1. A regra que vale para todas

- **A criatura nunca vai para o disco** (o `disableSaving()`): o que dura entre um carregar e outro mora no `EstadoDaNoite` (salvo com o
  mundo), não na entidade.
- **A entidade não depende do mundo Devils Den** (o GameTest roda no mundo plano); quem depende é o diretor.
- **A noite é a do relógio** (`dayTime` módulo 24.000), nunca o `isNight()` (verdadeiro o dia todo na trovoada).
- **Os sais** da faixa da V0: `0xA1FA_00NNL` (o `SaisTest`); toda semente em `long`.
- **Nenhuma geração muda:** nenhuma digital.

## 2. As linhas

| id | a peça | onde | o número de partida | o que o teste confere (o mínimo e o teto) |
|---|---|---|---|---|
| V0-01 | o tipo `devilsden_criaturas:criatura`, `MONSTER`, sem disco | `entidade/CriaturaDoVirus` | `disableSaving()`; o rastreio 6 chunks | GameTest: `canSerialize()` falso; o rastreio = 6 (6 a 6). JUnit: a ficha (`SALVA_NO_DISCO` falso, `RASTREIO_CHUNKS` = 6) |
| V0-02 | a caixa | `CriaturaDoVirus.getDimensions` | rastejando 0,9 × 1,25; de pé 0,9 × 2,2; × a escala do genoma | JUnit (o `GenomasTest`, nos 10.000): a largura de 0,63 a 0,89 (0,9 × a escala da V2, de 0,70 a 1,40, com o teto `Genoma.LARGURA_MAXIMA`, 0,89 desde 22/11/2026: ela passa no vão de 1 bloco em qualquer escala, e pela porta e pelo alçapão abertos, o `PortaAbertaMixin`; a 0,99 de antes não passava nem no vão sem porta, a medida da V4-p2); a altura rastejando de 0,875 a 1,75. Os números da V0, antes da escala da V2: a largura de 0,81 a 0,99 e a altura rastejando de 1,125 a 1,375 |
| V0-03 | os atributos | `CriaturaDoVirus.criarAtributos` | vida 40 (a barra do atordoamento), dano 4, velocidade 0,34, seguir 48, recuo 0,9 | GameTest: cada um igual ao de partida; o recuo de 0,8 a 1,0 |
| V0-04 | o degrau | `setMaxUpStep` | 1,0 | GameTest: 1,0 |
| V0-05 | o desenho a distância fixa | `shouldRenderAtSqrDistance` | 96 blocos, sem o `viewScale` | JUnit: desenha a 95,9 e não a 96,1, com qualquer `viewScale` (0,5 a 2,5). No jogo: a vitrine vista a 40, 64 e 96 |
| V0-06 | a caixa de recorte | `getBoundingBoxForCulling` | a caixa inflada pelo alcance do genoma | JUnit: o alcance de 0,9 a 1,1 bloco |
| V0-07 | o "viu" do servidor | `entidade/Visao.viu` | a linha de visão até 96 blocos, no cone de 60° para cada lado | GameTest: vê a 10 blocos de frente; não vê atrás; não vê através do bloco |
| V0-08 | os dados sincronizados | `CriaturaDoVirus` | a SEMENTE (`LONG`), a FASE (`INT`), as MARCAS (`BYTE`), a VOLTA (`COMPOUND_TAG`) | JUnit: a semente volta igual pelo NBT (até 2^63 − 1, e 2^53 + 1, que o `double` perde) |
| V0-09 | os eventos de entidade | `entidade/EventosDaCriatura` | o bote 100, o grito 101, o giro 102, o levantar 103 (os do jogo vão até 63) | JUnit: nenhum id abaixo de 64 nem repetido |
| V0-10 | o genoma depois do construtor | `setSemente` → `aplicarGenoma()` (o servidor; o cliente no `onSyncedDataUpdated`) | troca a navegação, a caixa e o modificador da velocidade | JUnit: o mesmo genoma para a mesma semente (10.000 sementes); GameTest: a semente dada antes do `addFreshEntity` fica |
| V0-11 | o genoma provisório | `genoma/Genoma`, `genoma/Genomas` | a forma (A, B, C), a escala 0,90 a 1,10, a velocidade 0,92 a 1,08, o alcance | JUnit: cada forma entre 25% e 42% em 10.000; a escala e a velocidade dentro da faixa |
| V0-12 | a assinatura provisória | `Genomas.assinatura` | a forma × 5 degraus da escala × 4 da velocidade (60 classes) | JUnit: as 60 classes aparecem em 10.000 sementes |
| V0-13 | os nomes dos ossos | `corpo/Ossos` | os do contrato (a raiz, o quadril, os troncos, os pescoços, a cabeça, a mandíbula, as pernas, os braços, as mãos, os brotos, os caroços) | JUnit: todos únicos |
| V0-14 | os encaixes das metas e da navegação | `goals/caca/MetasDaCaca`, `goals/abrigo/MetasDoAbrigo`, `navegacao/NavegacaoDaCriatura` | vazios (a navegação do chão do jogo) | o compilador; o GameTest com a criatura viva |
| V0-15 | os ganchos do som | `som/SonsDaCriatura` | vazios (o silêncio) | o compilador |
| V0-16 | o "não morre" | o piso no `setHealth`, o pedido no `actuallyHurt`, o `isImmobile` | o piso 1; o atordoado do dano acumulado de 80 a 160 tiques (4 a 8 s); o levantar 20 (1 s) | JUnit: a máquina (atordoa, levanta, volta; a vida volta cheia); GameTest: atordoa e volta |
| V0-17 | o `/kill` e o vazio removem | `hurt` com o `genericKill` e o `fellOutOfWorld` | removida na hora | GameTest: o `/kill` remove |
| V0-18 | a máquina de estados mínima | `entidade/MaquinaDaCriatura`, `entidade/Fase`, `entidade/Ordem` | ESPREITA, CACA, PROCURA, ATORDOADA, LEVANTANDO, EMERGINDO (49 tiques, invulnerável), ENTERRANDO (40 tiques e some) | JUnit: cada ordem (RONDAR, CACAR, PROCURAR, RECOLHER, ENTERRAR) e cada tempo |
| V0-19 | não some longe | `removeWhenFarAway` falso, `requiresCustomPersistence` | — | GameTest: o `checkDespawn` sem jogador perto não a tira |
| V0-20 | o Pacífico enterra | `shouldDespawnInPeaceful` falso; a ordem ENTERRAR | — | GameTest: no Pacífico, ENTERRANDO e depois some |
| V0-21 | o barco não a leva; sem coleira; imune a queda, sufocar e espinho; sem loot nem XP | `canRide`, `canBeLeashed`, `isInvulnerableTo`, `causeFallDamage`, `getExperienceReward` | — | GameTest: o barco não a leva; o dano de queda, de parede e de cacto não fere |
| V0-22 | a `JanelaDaNoite` por faixa | `noite/JanelaDaNoite` | a revelação de 12.600 a 13.200; as caçadas de 13.000 a 22.500; todas cavam de 23.000 a 23.459; fora de 12.600 a 23.459, recolhe | JUnit: as bordas (12.599, 12.600, 22.500, 22.501, 23.000, 23.459, 23.460) e os saltos do relógio (o `/time set day` de 18.000 para 1.000) |
| V0-23 | o sono | `noite/Sono` (o `ALLOW_SLEEPING`) | o problema com a nossa mensagem (PROPOSTA: "Não dá para dormir. A noite tem de passar."); o ponto marcado | GameTest: a cama não deixa dormir e marca o ponto |
| V0-24 | o tipo de dano | `data/devilsden_criaturas/damage_type/criatura.json`, `noite/DanoDaCriatura` | a mensagem de morte PROPOSTA: "%1$s foi alcançado. Ela não morre: o fogo e a luz a afastam." | o JSON lido pelo servidor (o GameTest acha a chave no registro) |
| V0-25 | o diretor mínimo | `noite/DiretorDaNoite` | uma por jogador; nas caçadas; a 24 a 64 blocos; fora da vista; na luz de bloco 0; só em chunk que tica; a busca em até 6 lugares por tique; só no mundo Devils Den; o `doMobSpawning`, o Pacífico, os 24 blocos do ponto de nascer e a regra `criaturasDaNoite` | no jogo: o `contar` ao meio-dia = 0, à meia-noite = 1 (1 a 1); a distância de 24 a 64 |
| V0-26 | o `EstadoDaNoite` | `noite/EstadoDaNoite` (`data/devilsden_noite.dat`) | por jogador: a noite, a semente, as marcas, a volta, o último alvo, o atordoado; as ativas zeram ao carregar | no jogo: a caçada, o `/tp` a 2.000 blocos, o `/time set noon`, a volta: 0 vivas; os `entities/*.mca` com 0 ids `devilsden_criaturas:*` |
| V0-27 | a regra `criaturasDaNoite` | `DiretorDaNoite.REGRA` | ligada; os 2 roteiros antigos que entram na noite a desligam (`m1h-vulcao`, `variacao-energia`) | o grep; no jogo, o `desligar` recolhe |
| V0-28 | o desenho provisório | `client/ModeloDaCriatura`, `client/DesenhistaDaCriatura` | as caixas com os ossos do contrato, a escala 0,9375, a pele quase preta de 64 × 64; as chamadas vazias `AplicaFenotipo` (a V2) e `AnimadorDaCriatura` (a V3) | no jogo: nenhum "Failed to load model"; a vitrine fotografada |
| V0-29 | o `/dd criatura` | `dev/ComandosCriatura` | `invocar SEMENTE ESTADO DIST`, `vitrine N [SEMENTE]` (sem IA, no tablado de concreto), `contar RAIO` (por estado, por semente e os outros mobs), `desligar`, `ligar` | GameTest: os 5 debaixo da raiz; no jogo: as linhas `[dd] criatura` no log |
| V0-30 | o GameTest | `dev/gametest/GameTestsV0` | o jogador de teste em sobrevivência dentro do mundo; os 4 primeiros | os 4 verdes (atordoa e volta; o `/kill` remove; a cama; o barco) e os da linha acima |
| V0-31 | nenhum mob do jogo pelo raio (21/11/2026, a revisão independente da Alpha) | `mods/terra/.../mixin/SemArmadilhaDoRaioMixin` (a família T); a prova: `/dd criatura chuva` e `/dd criatura trovoada VEZES` (dev-v0) e o roteiro `alpha-aa-v0` | o raio natural da trovoada sem o cavalo-esqueleto armadilha no mundo Devils Den (a leitura do `doMobSpawning` do `tickChunk` dá falso); fora dele, nada muda | no jogo: a trovoada acelerada no bioma com chuva, no Difícil, com raios (≥ 100) e 0 cavalos-esqueleto (antes do conserto, ≥ 1) |

## 3. O que não entra (e quem faz)

- As metas, a percepção, a busca, o roer, a fogueira, as fraquezas (o fogo, o calor, o sol): a V4, nos encaixes da linha V0-14.
- O orçamento da noite, a escalada, a N1 encenada, os vultos, a pista dosada, o `Medo`, as conquistas: a V5, no esqueleto da V0-25.
- O genoma de verdade, a memória do jogador, os temperamentos, as marcas da volta mudada: a V2, no contrato da V0-11.
- O corpo do trailer, a pele e o nível de detalhe: a V1 (o desenho da V0-28 é provisório). As ações: a V3. Os sons: a V6.
