---
title: As criaturas da noite — o mod Criaturas (nesta versão, o tronco da V0, o corpo da V1 — a biblioteca de peças, a árvore por indivíduo, a pele e o desenho —, a variedade da V2, o abrigo e a caça da V4, o diretor da V5 e o susto que mata no escuro da J3)
atualizado: 06/12/2026
cobre: o mod devilsden_criaturas da Alpha jogável (o pedido do dono de 19/11/2026); nesta versão, a seção 1, da frente V0 (20/11/2026): o TRONCO (a entidade que nunca vai para o disco, o genoma aplicado depois do construtor, o "não morre" e a máquina de estados, o desenho a 96 blocos fixos e o "viu", a noite por faixa do relógio, o diretor mínimo e o EstadoDaNoite, o sono, o tipo de dano, o /dd criatura, o GameTest e o jogador de teste em sobrevivência, os contratos e os encaixes da V1 à V6, o desenho provisório); e a seção 2, da frente V1, pacote 1 (19/11/2026): o corpo do Trailer 3 convertido para o jogo (lab/criaturas/corpo.py, lab/gera_criatura.py, lab/previa_criaturas.py, os testes lab/criaturas/test_corpo.py e o assado lab/criaturas/corpo_assado.json) e o FORMATO 1 DA BIBLIOTECA DE PEÇAS (o .bbmodel lido em tempo de jogo: os eixos, as partes e os nomes, os caroços, as formas e as poses como animações de um quadro, o que o leitor do jogo faz, como a V2 escreve as famílias e como a V3 anima os mesmos ossos); e a seção 3, da frente V2, pacote 1 (20/11/2026): a VARIEDADE (o genoma da Alpha com os 27 eixos e os 12 encaixes dos braços, a assinatura grossa e a conta do aniversário, a memória por jogador e a escolha da semente com o crescer pelas noites, os 5 temperamentos, o timbre da família, a volta mudada no formato 2 e as regras do atordoar e do levantar, o fenótipo e o contrato com o pacote 2, as perguntas Q14 a Q31 numa linha cada); e a seção 5, da frente V4, pacote 1 (20/11/2026): a CAÇA (a visão pela luz no jogador e o ouvido dos eventos do jogo, a investida com o facho, o flanco, o aviso e o bote que desarma o escudo, a busca pelo som, rondar fora da vista, os degraus do atordoado com a imunidade e o golpe sem efeito, a volta mudada pelas regras da V2, o golpe com a armadura × 3, a escalada, o sol, os temperamentos no comportamento, os contratos com o abrigo, a V5, a V2, a V3 e a V6); as outras frentes (o pacote 2 da V1, o modelo, a pele e o desenhista; a V3, a V5, a V6; o abrigo da V4) escrevem as seções delas; e a seção 6, da frente V5, pacote 1 (20/11/2026): o DIRETOR e a noite como jogo (a mente pura e o plano por semente, a escalada da N1 à N8, a noite pesada, a caçada que não para e a pista dosada, a graça, a revelação e os vultos que saem da vista andando, os sinais do mundo, o Medo e a Escuridão no auge, a contagem e os títulos, as 8 conquistas, o kit, o que cai de noite, o registro CSV e os comandos do diretor, os contratos com a V2, a V4, a V6 e a S2, o medido sem o jogo e no jogo); e as 3.11 a 3.17, da frente V2, pacote 2 (20/11/2026): as PEÇAS DAS 10 FAMÍLIAS no lab (lab/criaturas/partes_*.py: 63 peças em 24 bases, no formato 1), a ÁRVORE DO FENÓTIPO (a MontagemDoFenotipo: os braços da família, as partes, o estilo da espinha e o esticão), o ORÇAMENTO do desenho de perto (200 caixas), a POSE DE PARTIDA do fenótipo (o desconto da quebra e do giro do trailer, os jeitos dos braços, o corpo no chão; o AplicaFenotipo) e as PRANCHAS (as silhuetas fora do jogo com a conta da semelhança, as condições reais e a vitrine de 48); e a seção 7, da frente V3 (20/11/2026): as AÇÕES (o rastejar procedural da Passada: o pé que não escorrega, o passo pelo gene, a casa ao alcance; o IK de 2 ossos do Esqueleto puro, pelo plano de dobra e com o giro limitado; as 16 ações como DADO em JSON, assadas no Blender pelo lab/criaturas/acoes.py, cortadas pela CATMULLROM e lidas no recarregar; o formato 1 das ações; o AnimadorDaCriatura: a ação pela fase, pelo evento e pela marca, a mistura, a cabeça que segue o jogador, a vitrine dd_acao; o contrato com a V2-p2: o posaAPartida(false) e a postura dela reaproveitada; o medido: os testes, o assado e as 3 rodadas no jogo); seção 4, da V4, pacote 2 (20/11/2026): o ABRIGO (a navegação que enxerga o calor e a luz, a fogueira que queima lenha, a marca do posto, o roer pela dureza, as portas e o vidro por noite, as trapaças, a saída de emergência e a nota da madeira morta); e a seção 8, da frente V5, pacote 2 (20/11/2026): a CALIBRAÇÃO da noite (o modo de medida com o golpe virtual, o jogador sintético nas arenas do GameTest com as 5 políticas, as noites medidas, o tempo presa, o custo do tique, os degraus como dado, o medido contra as metas); e a seção 9, da frente J3 (26 a 28/11/2026): o SUSTO QUE MATA NO ESCURO (a meta da caça no escuro com o aviso, o bote ao rosto, o susto e o recobrar, a regra de jogo sustoNoEscuro, o tipo de dano e a graça, o modo de medida, a rede só à vítima, a cena no cliente com a câmera, o emissivo, a vinheta e o som, os GameTests e as rodadas no cliente); e a seção 10, o Topo do Nether, etapa 2 (02/12/2026): OS MOBS DO NETHER (o DiretorDoNether das Ruínas e os alvos por cidade e por bioma, o PiglinSemTrocaMixin, o GhastSemFogoMixin, o piglin_safe, a bolha dos 100 blocos, a espada do kit, os pesadelos surdos ao barulho dos 4, o drop do piglin, os comandos, os GameTests e o medido); e a seção 14 (05/12/2026): OS SONS DO ELEVENLABS dos 4 mobs do Nether (o assets/minecraft/sounds.json com o replace) e das criaturas novas; e a seção 12, o Topo do Nether (03/12/2026): a RETEXTURIZAÇÃO dos mobs do Nether (a base: os renderizadores do jogo com os modelos nossos, a variação pelo UUID, as partes que ligam, o medidor; o piglin: a malha, as 12 texturas geradas, as partes pelo UUID, as expressões, o tipo do desenho com o Iris, o medido; as 12.3 a 12.5 das frentes do ghast, do hoglin e do wither skeleton)
---

# As criaturas da noite (o mod Criaturas)

## O que é

O mod `devilsden_criaturas` (a pasta `mods/criaturas`) traz os inimigos da noite da Alpha jogável. O pedido do dono, de 19/11/2026
([[../design/03-alpha-jogavel]]): a criatura "com a pele meio escura" do Trailer 3, que só aparece à noite, caça o jogador e não morre de
vez, com "as formas mais bizarras, mais grotescas", e nunca a mesma criatura duas vezes. O plano é o
`docs/design/estudos/alpha-jogavel/plano.md` (a 2.1); a lista da V1, a `docs/design/estudos/alpha-jogavel/lista-v1.md`.

> Esta versão do doc tem a seção 1 (a V0, o tronco, 20/11/2026), a seção 2 (a V1, o pacote 1, 19/11/2026), a seção 3 (a V2, o pacote 1,
> 20/11/2026), a seção 5 (a V4, pacote 1, a caça, 20/11/2026), a seção 6 (a V5, pacote 1, o diretor, 20/11/2026), a seção 7 (a V3, as
> ações, 20/11/2026) e a seção 8 (a V5, pacote 2, a calibração, 20/11/2026). O pacote 2 da V1 (o Java)
> completa a seção 2, o pacote 2 da V2 a seção 3, o pacote 2 da V5 (a calibração) a seção 6; a V3, a V6 e o pacote 2 da V4 (o abrigo)
> escrevem as delas.

> Esta versão do doc tem a seção 1 (a V0, o tronco, 20/11/2026), a seção 2 (a V1: o pacote 1, o lab, 19/11/2026, de 2.1 a 2.5; o
> pacote 2, o Java, 20/11/2026, de 2.6 a 2.12) e a seção 3 (a V2, o pacote 1, 20/11/2026). O pacote 2 da V2 completa a seção 3; a V3
> a V6 escrevem as seções delas.

## 1. O tronco (a V0)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V0.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v0.md`. Tudo além das
palavras do dono é PROPOSTA (os números, os textos).

### 1.1 Onde mora cada peça (e quem a herda)

| a peça | o arquivo (em `mods/criaturas/src/`) | a família | depois da V0 |
|---|---|---|---|
| a entidade | `main/.../entidade/CriaturaDoVirus.java` | V-e | a V4, pacote 1 |
| a fase, as ordens, a máquina de estados, os eventos, o "viu", o NBT | `entidade/Fase`, `Ordem`, `MaquinaDaCriatura`, `EventosDaCriatura`, `Visao`, `NbtDaCriatura` | V-e | a V4, pacote 1 |
| o rastreio a 96 blocos com qualquer escala | `mixin/RastreioDaCriaturaMixin.java` (no `devilsden_criaturas.mixins.json`, o 1º mixin do mod) | V-e | a V4 (os mixins dela entram no mesmo JSON; em 22/11/2026 são 9: o rastreio, o `BlocoPostoMixin`, o `FogueiraMixin` e o `FogueiraDoBlocoMixin`, o `OuvidoDoMundoMixin`, o `QuebraCaladaMixin` da V6, os acessores `AlvoDaAranhaAcessor` e `EstadoDoCaminhoAcessor`, e o `PortaAbertaMixin`, a folha encostada da porta e do alçapão sem colisão só para ela, e o olhar pela forma do jogo: a 4.5) |
| as metas da caça | `goals/caca/MetasDaCaca.java` (o encaixe vazio) | V-e | a V4, pacote 1 |
| as metas do abrigo | `goals/abrigo/MetasDoAbrigo.java` (o encaixe vazio) | V-f | a V4, pacote 2 |
| a navegação | `navegacao/NavegacaoDaCriatura.java` (a do chão do jogo) | V-n | a V4, pacote 2 |
| o genoma, as marcas | `genoma/Genoma`, `Genomas`, `Marcas` (provisórios na V0; desde 20/11/2026 os da V2, com o `Assinaturas`, o `Temperamentos` e o `Fenotipo`: o §3) | V-g | a V2, pacote 1 (feito) |
| os nomes dos ossos | `corpo/Ossos.java` | V-c | a V1 (a V2 e a V3 só leem) |
| a janela, o diretor, o estado da noite, o sono, o tipo de dano | `noite/JanelaDaNoite`, `DiretorDaNoite`, `EstadoDaNoite`, `Sono`, `DanoDaCriatura` | V-d, V-adv | a V5 |
| os ganchos do som | `som/SonsDaCriatura.java` (o silêncio) | V-som | a V6 |
| o modelo e o desenhista provisórios | `client/.../ModeloDaCriatura`, `DesenhistaDaCriatura` | V-c | a V1, pacote 2 |
| as duas chamadas vazias do desenho | `client/.../AplicaFenotipo` (a V2), `AnimadorDaCriatura` (a V3) | V-c | a V2 e a V3 |
| o `/dd criatura` | `mods/dev/.../ComandosCriatura.java` | dev-v0 | (a V5 tem o `ComandosCriaturaDiretor`) |
| o GameTest | `mods/dev/.../gametest/GameTestsV0.java` | dev-gt-v0 | — |
| o roteiro | `mods/dev/roteiros/alpha-v0.txt` | — | — |
| as entidades gravadas num save | `lab/entidades_no_save.py` | — | a V5 (a contagem ao meio-dia) |

Os recursos: o lang (pt_br e en_us), o tipo de dano `data/devilsden_criaturas/damage_type/criatura.json` e a pele provisória
`assets/devilsden_criaturas/textures/entity/criatura/pele_provisoria.png` (64 × 64, o sRGB de 18 a 39, feita por código).

O estado de cada peça na tabela (o "provisório", o "vazio") é o que a V0 deixou em 20/11/2026; o de hoje está na seção da frente que a
herdou: o corpo no §2, a variedade no §3, o abrigo no §4, a caça no §5.

### 1.2 A entidade

- **O tipo `devilsden_criaturas:criatura`:** `MONSTER` (o "há monstros por perto" da cama; a chuva ácida não a fere, `ChuvaAcida.java:62`),
  pelo `FabricEntityTypeBuilder.createMob()` com o **`disableSaving()`**: o tipo não serializa (`EntityType.canSerialize()` falso), e o
  chunk que descarrega não a grava. O rastreio de **6 chunks** (96 blocos). O `SpawnPlacements` não entra (nem o `/summon` nem o ovo o
  consultam); os biomas seguem vazios, e o `SemMobsComunsMixin` fica.
- **A caixa:** 0,9 × 1,25 rastejando (o padrão) e 0,9 × 2,2 de pé (a marca `DE_PE`), × a escala do genoma (de 0,70 a 1,40, a da V2: o
  §3.2), com a LARGURA no teto de 0,89 (`Genoma.LARGURA_MAXIMA`, o `largura()` = mín(0,9 × a escala, 0,89)): de 0,63 a 0,89. É o teto,
  não a escala, que a deixa abaixo de 1 bloco (sem o teto, a gigante teria 0,9 × 1,4 = 1,26), e ela passa no vão de 1 bloco em qualquer
  escala, e pela porta e pelo alçapão abertos (o `PortaAbertaMixin`: a 4.5). O teto é 0,89 desde 22/11/2026 (a decisão do integrador, a
  7ª onda): a 0,99 de antes não passava nem no vão sem porta (a medida da V4-p2, 22/11/2026: com 0,005 de folga de cada lado, ela ficava
  presa na boca do vão até a saída de emergência a levar; a 0,89 passou em 49 tiques). O desenho e a escala seguem como antes: só a caixa
  da grande estreitou (até ~10%). A altura rastejando vai de 0,875 a 1,75 (`Genoma.ALTURA_MAXIMA_RASTEJANDO`); o lugar de nascer confere a
  maior caixa, 0,89 × 1,75 (o `LugarDeNascer.CAIXA_MAIOR`, da V5, pelas constantes do genoma). Trocar a postura ou a semente chama o
  `refreshDimensions`.
- **Os atributos de partida:** a vida 40 (a barra do atordoamento), o dano 4, a velocidade 0,34 (× o modificador do genoma), o seguir 48, a
  resistência ao recuo 0,9 (a faixa do plano: 0,8 a 1,0); o degrau sem pulo de 1,0.
- **O desenho a 96 blocos fixos**, em duas metades: (1) no cliente, o `shouldRenderAtSqrDistance` responde só pela distância (< 96 blocos),
  sem o `viewScale` do jogo (a caixa × 64 × o degrau e a "Distância das entidades", `Entity.java` l. 1524-1532, `LevelRenderer.java` l. 961), e a
  caixa de recorte é a caixa inflada pelo alcance do genoma (o molde do `Sniffer.java` l. 441-443; o alcance da V2 sai do braço mais longo e da
  escala: de 0,70 a 2,49 blocos medidos, o §3.9); (2) no servidor, o rastreio fica nos 96
  blocos com qualquer escala (o `mixin/RastreioDaCriaturaMixin`, no `ChunkMap.TrackedEntity.getEffectiveRange`). ⚑ MEDIDO na rodada 1 da
  V0 (20/11/2026): sem a metade 2, a vitrine sumia a 64 blocos com a "Distância das entidades" em 50%, porque no mundo de um jogador o
  servidor escala o rastreio pela mesma opção do cliente (`IntegratedServer.java` l. 241-243: 96 × 0,5 = 48 blocos). O teto da distância de
  visão do servidor (`ChunkMap.java` l. 1390) continua. O terror não muda com o degrau gráfico.
- **O "viu" do servidor** (`Visao.viu(jogador, ponto ou entidade)`, e `CriaturaDoVirus.vistaPor(jogador)`): a até 96 blocos do olho, no
  cone de 60° para cada lado do olhar e sem bloco no caminho (a forma VISUAL: o vidro deixa ver). É o "viu de fato": a V2 (a memória do
  jogador), a V5 (o lugar do vulto, que ele precisa ver, e os segundos à vista) e a V4 (o que a caça faz quando é vista). O nascer fora da
  vista não o usa: desde 21/11/2026 (a V5-AA-07), a caçada nasce fora da TELA de todos, o cone de 80° (`LugarDeNascer.foraDaVistaDeTodos`
  → `naTelaDe`), o mesmo do tirar do mundo (o §6.4) e dos lugares fora da vista da V4 (a `Visao.naTela`).
- **Os dados sincronizados:** a SEMENTE (`LONG`), a FASE (`INT`, o ordinal), as MARCAS (`BYTE`: escalando 1, atordoada 2, recuando 4, no
  teto 8, queimada 16, de pé 32; o `1 << 6` segue livre) e a VOLTA (`COMPOUND_TAG` no formato 2 da V2: as voltas, o estado de cada encaixe
  (o toco, o broto), o quanto cada broto cresceu e a crosta; a V4 a escreve no atordoar e no levantar, o §3.5; o formato 1 da V0 só contava
  as voltas e se lê igual); a pose do jogo (`EMERGING` saindo da terra, `DIGGING` se enterrando). **Os eventos de entidade** nossos
  (`EventosDaCriatura`, de 100 a 107; os do jogo vão até 63): o bote 100, o grito 101, o giro 102 e o levantar 103 (da V0); o recuo do
  facho 104, o golpe "sem efeito" 105, o roer 106 e o bater 107 (da V4). O cliente guarda o último (`ultimoEvento()`,
  `tiqueDoUltimoEvento()`) e chama o `SonsDaCriatura.evento`.
- **Não some sozinha:** o `removeWhenFarAway` falso e a persistência; no Pacífico, o `shouldDespawnInPeaceful` falso, e ela se ENTERRA
  (a própria criatura, no tique, e o diretor). Não monta (o `canRide` falso, o molde do `Warden.java` l. 158-161), sem coleira, imune a
  queda, sufocar e espinho (o cacto, a baga, o espinho), sem loot nem XP. O fogo fere: é a fraqueza (a V4 faz o atordoado longo).
- **O golpe** (o `doHurtTarget`, o mesmo do `Mob`) usa o tipo de dano nosso.

### 1.3 O genoma depois do construtor

O `Mob` cria a navegação e as metas DENTRO do construtor (`Mob.java` l. 119-134), antes de qualquer semente. Por isso:
1. o construtor (no servidor) dá a semente padrão, do UUID (`Genomas.sementeDoUuid`): é a do `/summon` e do GameTest;
2. o diretor e o `/dd criatura` chamam o **`setSemente(long)` ANTES do `addFreshEntity`**: o cliente recebe a semente no 1º pacote;
3. o `setSemente` chama o **`aplicarGenoma()`**: a caixa (os dois lados), a navegação nova (`this.navigation`, que não é `final`) e,
   só no servidor, o modificador da velocidade e o do golpe (o da V4: de 3 a 6 pela semente, sobre o dano 4 da V0, o §5.5). No cliente, o
   `onSyncedDataUpdated(SEMENTE)` chama o mesmo; o `readAdditionalSaveData` também (o `/summon` com dados).

**O genoma é o da Alpha, da V2** (`Genomas.sortear`, o §3.2): os 27 eixos sorteados pela semente, cada grupo de genes com o seu sal e o
seu fluxo; a escala de 0,70 a 1,40 (a gigante, a partir de 1,25, rara), a velocidade de 0,92 a 1,08 (pela idade), o alcance do desenho pelo
braço mais longo e pela escala, o escalador em ~36% (pelo plano: o trailer 30%, a aranha 70%, a arrastada 15%). **A assinatura grossa**
(`Genomas.assinatura`, o §3.3): 9 eixos, 11.289.600 classes (o efetivo pelos pesos, medido, ~2 milhões). Conta pura, a mesma em qualquer
máquina, toda semente em `long`. Na V0 (20/11/2026), o genoma era o provisório (a forma, a escala de 0,90 a 1,10, a velocidade, o
escalador falso) e a assinatura tinha 60 classes; a V2 o trocou no mesmo dia.

### 1.4 O "não morre" e a máquina de estados

- **O piso:** o `setHealth` nunca passa abaixo de 1 (qualquer vida 0 mata, `LivingEntity.java` l. 415-416). A pancada que leva a vida ao piso
  pede o atordoado (o `actuallyHurt`): de 4 a 8 s (80 a 160 tiques, o dano acumulado). Atordoada, o `isImmobile` desliga a IA (o
  `serverAiStep`, `LivingEntity.java` l. 2505-2513). No fim, ela LEVANTA (1 s, o evento 103), a vida volta cheia, a volta conta uma, e ela
  volta: a CACA se tem o alvo; senão a PROCURA (quem caçava) ou a ESPREITA.
- **O `/kill` e o vazio** passam pelo `hurt` (o `genericKill`, o `fellOutOfWorld`): ela sai do mundo na hora (`KILLED`), sem morte.
- **A máquina** (`MaquinaDaCriatura`, conta pura): ESPREITA, CACA, PROCURA, ATORDOADA, LEVANTANDO, EMERGINDO (49 tiques, 2,46 s,
  invulnerável), ENTERRANDO (40 tiques, e sai do mundo). As ordens do diretor (`ordenar(Ordem)`): RONDAR, CACAR, PROCURAR (nas fases
  paradas, ficam para depois), RECOLHER (sai na hora), ENTERRAR (a animação e sai). A vitrine (sem IA) não roda a máquina.

### 1.5 A noite por faixa, o diretor mínimo e o estado da noite

- **A `JanelaDaNoite`** (conta pura, o relógio = o `dayTime` módulo 24.000, nunca o `isNight()`): a revelação de 12.600 a 13.200; as
  caçadas de 13.000 a 22.500; a madrugada de 22.501 a 22.999 (nada nasce); todas cavam de 23.000 a 23.459. **Por faixa:** fora de [12.600,
  23.459], por qualquer caminho, nenhuma criatura. O número da noite é o dia do relógio (a noite cabe num dia).
- **O `DiretorDaNoite`** (o esqueleto; no fim do tique de cada mundo, só no Overworld do mundo Devils Den): fora da faixa ou com a regra
  `criaturasDaNoite` desligada, RECOLHE as ativas na hora; no fim da noite e no Pacífico, todas se ENTERRAM e nada nasce; a cada segundo,
  a que saiu do mundo sai da lista; nas caçadas e com o `doMobSpawning`, UMA criatura por jogador (não espectador), a 24 a 64 blocos dele,
  a ≥ 24 de todo jogador e do ponto de nascer do mundo, fora da vista de todos, na luz de bloco 0, SÓ em chunk que tica (o
  `isPositionEntityTicking` antes de ler qualquer bloco). A busca é espalhada: um jogador por tique, até 6 lugares, perto da altura dele
  (±8: o metrô, o prédio, a caverna) e depois o chão de cima. Ela sai da terra (o EMERGINDO) com a ordem CACAR e o alvo no jogador.
- **A regra `/gamerule criaturasDaNoite`** (ligada; o `GameRuleRegistry`): os dois roteiros antigos que entram na noite a desligam
  (`m1h-vulcao.txt`, `variacao-energia.txt`).
- **O `EstadoDaNoite`** (`data/devilsden_noite.dat`, o molde do `EstadoDoClima`): por jogador, a noite, a semente, as marcas, a volta, o
  último alvo, o atordoado e as vezes. A mesma noite, a mesma semente: se o chunk dela descarrega (o jogador foi longe) e ele está de
  noite, o diretor a RECRIA perto dele, com a mesma semente e as marcas. Noite nova, semente nova. As ativas não se salvam: ao carregar o
  mundo, a lista zera.

### 1.6 O sono e o tipo de dano

- **Sem dormir** (o `Sono`, em todo mundo): o `EntitySleepEvents.ALLOW_SLEEPING` entra no começo do `Player.startSleepInBed`, DEPOIS do
  `setRespawnPosition` do `ServerPlayer` (`:877`): a cama marca o ponto e não deixa dormir. O problema é o `OTHER_PROBLEM` (o jogo não o
  escreve), e a nossa mensagem vai na barra de ação: "Não dá para dormir. A noite tem de passar." (PROPOSTA). De dia e com monstro a < 8
  blocos, as mensagens do jogo vêm antes, e fica assim.
- **O tipo de dano `devilsden_criaturas:criatura`** (o molde do `mob_attack` do jogo: a exaustão 0,1, a escala quando causado por um ser
  vivo que não é jogador); a mensagem de morte, PROPOSTA: "%1$s foi alcançado. Ela não morre: o fogo e a luz a afastam." (o dono troca).

### 1.7 Os contratos com as outras frentes

| a frente | o que a V0 deixa | os nomes e os parâmetros |
|---|---|---|
| a V1 (o corpo) | os nomes dos ossos; o modelo e o desenhista para trocar | `Ossos` (os 44 ossos e os 47 caroços, conferidos contra o `corpo_trailer.bbmodel` pelo `OssosEVisaoTest`); `ModeloDaCriatura.CAMADA`, `ModeloDaCriatura.parte(nome)`; o `DesenhistaDaCriatura` (a escala 0,9375 × a escala do genoma) |
| a V2 (a variedade) | o genoma e a assinatura para encher; as marcas e a volta | `Genomas.sortear(long) → Genoma`, `Genomas.assinatura(long) → long` (os corpos trocam, as assinaturas ficam); o `record Genoma` ganha campos (o `largura()`, o `altura(dePe)` e o `alcance()` ficam); `Marcas` (os bits novos no fim: o `1 << 6`), a volta `COMPOUND_TAG` com o `formato`; `AplicaFenotipo.aplicar(ModeloDaCriatura, CriaturaDoVirus)` (vazia, chamada a cada quadro, depois do `resetPose`) |
| a V3 (as ações) | o animador vazio; os eventos e as fases | `AnimadorDaCriatura.animar(modelo, criatura, passo, quantoPasso, idade, cabecaYaw, cabecaPitch)` (vazia, depois do `AplicaFenotipo`); `criatura.fase()`, a pose `EMERGING`/`DIGGING`, `criatura.ultimoEvento()`/`tiqueDoUltimoEvento()`; os tempos `MaquinaDaCriatura.TIQUES_EMERGINDO` (49), `TIQUES_ENTERRANDO` (40), `TIQUES_LEVANTANDO` (20) |
| a V4 (a caça e o abrigo) | a classe da entidade; os 3 encaixes em arquivos separados; a máquina | `MetasDaCaca.registrar(CriaturaDoVirus, GoalSelector metas, GoalSelector alvos)` (pacote 1), `MetasDoAbrigo.registrar(CriaturaDoVirus, GoalSelector)` e `NavegacaoDaCriatura.criar(CriaturaDoVirus, Level) → PathNavigation` (pacote 2). ⚑ Os dois `registrar` rodam DENTRO do construtor do `Mob`: a meta não lê o genoma nem a máquina no construtor dela, e pede sempre o `getNavigation()` (o `aplicarGenoma` troca o campo). O atordoado: `pedirAtordoado(DamageSource)` (a V4 põe os degraus pela causa) |
| a V5 (o diretor) | o esqueleto do diretor e o estado da noite; a API das ordens | `DiretorDaNoite` (`REGRA`, `recolherTodas`, `ordenarTodas`, `sementeNova`), `EstadoDaNoite` (`registroDaNoite`, `ativar`, `ativa`, `atualizar`), `criatura.ordenar(Ordem.RONDAR/CACAR/PROCURAR/RECOLHER/ENTERRAR)`, `emergir()`, `setDono(UUID)`; o `vistaPor(jogador)`; o `DanoDaCriatura.CHAVE`. O `Medo` é só dela |
| a V6 (o som) | os ganchos, hoje o silêncio | `SonsDaCriatura.registrar()`, `ambiente(c)`, `ferida(c, fonte)`, `passo(c, pos, chao)`, `evento(c, id)` (no cliente) |
| a V4 e a V5 (os GameTests) | o jogador de teste em sobrevivência | `GameTestsV0.jogadorEmSobrevivencia(ajudante)` (dentro do mundo, o `isCreative()` falso, o modo sobrevivência) e `GameTestsV0.remover(ajudante, jogador)`; `GameTestsV0.criatura(ajudante, relativo, semente)` |

### 1.8 Como rodar

- **Os testes sem o jogo:** `gradlew.bat :criaturas:test` (a janela com os saltos do relógio, o genoma, a semente que volta igual, a
  máquina, os ossos contra o `.bbmodel`, o desenho a 96, o cone, os eventos).
- **O GameTest:** `gradlew.bat :dev:runGametest` (o trem, depois do build); os 10 da `GameTestsV0` (os 4 do pedido: atordoa e volta, o
  `/kill` remove, a cama, o barco; e o tipo sem disco e os atributos, as imunidades, o não some longe, o "viu", os comandos; o Pacífico, o
  "viu" e o não some longe num lote só de cada um: com as metas da caça da V4, a criatura de um teste caça o jogador em sobrevivência de
  outro).
- **No jogo:** `bash rodada_em.sh <worktree> <pasta> alpha-v0` (o roteiro `alpha-v0`: o meio-dia e a meia-noite, o salto de 2.000 blocos,
  o `/time set day`, a regra, o Pacífico, a vitrine a 40, 64 e 94 blocos com a "Distância das entidades" em 50%) e depois
  `python lab/entidades_no_save.py <save> devilsden_criaturas` (sai com 1 se alguma criatura foi gravada).
- **O `/dd criatura`:** `invocar SEMENTE ESTADO DIST`, `vitrine N [SEMENTE]`, `contar RAIO`, `desligar`, `ligar` (o javadoc do
  `ComandosCriatura`).

### 1.9 O que o medido mostrou (a rodada 1 da V0, 20/11/2026, o mundo `teste_alpha_v0`, a semente 20261003)

| a prova | o medido |
|---|---|
| ao meio-dia, a 1.000 blocos do ponto de nascer, 2 contagens 30 s separadas | 0 e 0 vivas; 0 outros mobs |
| à meia-noite | 1 posta, a 51,0 blocos, na CACA depois do sair da terra; 0 outros mobs |
| o salto a 2.000 blocos, ainda de noite (a distância de visão 2) | o chunk dela descarregou, e o diretor a RECRIOU perto do jogador em 2 s: a mesma semente, "vez 2", a 26,6 blocos |
| o meio-dia lá e a volta ao lugar de antes | "recolhidas 1"; 0 vivas lá e 0 vivas na volta (nada voltou do disco) |
| o `/time set day` no meio da caçada | "recolhidas 1" no tique seguinte (o relógio 1.000); 0 vivas |
| a regra desligada à meia-noite, 30 s; ligada | 0 vivas; ligada, 1 posta na hora (a 47,1 blocos) |
| o Pacífico | 0 vivas em 11 s (se enterrou); de volta ao Normal, 1 posta |
| as distâncias do nascer, nas 6 vezes | 51,0, 26,6, 47,1, 34,9, 47,1 e 63,3 blocos (a faixa: 24 a 64) |
| a semente | a mesma nas 6 vezes (a noite 0: o `/time set` põe o relógio absoluto, o mesmo dia) |
| os `entities/*.mca` depois do `save-all flush` (o `lab/entidades_no_save.py`) | 2 chunks com a lista gravada (os da vitrine) e 0 entidades: nenhum `devilsden_criaturas:*`, nem as 6 da vitrine vivas no save |
| a vitrine (6, as sementes 20261120 a 20261125) | as formas c, b, c, a, a, a; 4 assinaturas distintas; vistas de perto e a 40 blocos; a 64 e a 94, NÃO (a "Distância das entidades" em 50% cortava o rastreio a 48: o conserto é a metade 2 do desenho, na 1.2) |
| os erros | nenhum "Failed to load model" nem "Invalid rotation"; a única exceção do log é a do Realms (a conta de teste) |
| os testes sem o jogo (`:criaturas:test`) | 23 de 23 (as 5 classes); o `SaisTest` e o `RoteiroTest` do dev verdes |
| o GameTest (`:dev:runGametest`, 20/11/2026 01:30) | "All 12 required tests passed": os 2 da fumaça da R-A1 e os 10 da V0 (o 1º pedido, o `oViu`, falhou porque o teste virava o corpo e não a cabeça do jogador: o olhar é o `yHeadRot`; consertado no teste) |

**A rodada 2** (o mesmo roteiro, com o rastreio consertado e o main de 20/11/2026, das 02:57 às 03:03) repetiu tudo: 0 ao meio-dia; 1 à
meia-noite; a recriada no salto, com a mesma semente; 0 na volta; o `/time set day`, o `desligar` e o Pacífico zerando; as 6 vezes a 54,1,
24,7, 24,0, 37,3, 32,2 e 59,6 blocos; 0 outros mobs. Nos `entities/*.mca`, 13 `minecraft:falling_block` (a areia caindo; e a prova de que o
leitor conta entidade gravada) e 0 `devilsden_criaturas:*`. **E a vitrine aparece inteira a 64 e a 94 blocos com a "Distância das
entidades" em 50%** (as 6 criaturas nas duas fotos, `v0_vitrine_64.png` e `v0_vitrine_94.png`): o rastreio fixo funciona.

## 2. O corpo (a V1)

### 2.1 De onde vem

- **O corpo de partida é o do Trailer 3**, que o dono aprovou (a folha das poses, `trailer-03/conferencia/criatura_folha.png` da pasta
  de vídeo): o `lab/video/criatura.py`, da sessão "Conteúdo e Divulgação", que o lab **só lê**. São 149 blocos de medidas fracionárias
  sobre 50 ossos (43 deformam, a raiz e 6 alvos do IK), as formas A, B e C e as poses `de_pe`, `rastejar`, `rastejar_meio` e `teto`.
- **O `lab/criaturas/corpo.py`** lê o `criatura.py` como dado (o texto executado num módulo à parte: sem o bpy e sem gravar o `.pyc` em
  `lab/video/`), troca os eixos, monta a árvore do jogo (os ossos com os blocos fixos e os caroços), empacota a UV e escreve as formas e as
  poses. Tem também o **espelho do jogo** em Python (o leitor da biblioteca, o resetPose, o KeyframeAnimations e o ModelPart), que os
  testes e a prévia usam: o que eles medem é o que o jogo vai desenhar.
- **O `lab/gera_criatura.py`** escreve a biblioteca no mod e, com `--assar`, roda o Blender em segundo plano (o Blender 5.2, com o
  `--factory-startup` e o nosso script; antes olha o `tasklist`: com um `blender.exe` aberto, o da sessão de vídeo, ele espera) e grava o
  `lab/criaturas/corpo_assado.json`: a pose de cada osso como o Blender a resolve (o IK dos 4 braços grandes e das 2 pernas; as mãos e os pés
  que copiam o alvo) e a caixa de cada bloco na malha avaliada, por pose e por forma. O assado guarda o SHA256 do `criatura.py` (com o fim de
  linha em LF). **Se a sessão de vídeo mudar o `criatura.py`** (ela é a dona dele), o gerador e o teste param: o corpo do jogo só segue o
  trailer novo com o sim do dono (a trava de coerência); com o sim, o `--assar` e o gerador de novo.
- **O `lab/previa_criaturas.py`** desenha a prancha do que o jogo desenha, fora do Git e do OneDrive
  (`C:\Users\pedro\.devilsden-build\previas\criaturas\`): as silhuetas de frente e de lado, o 3/4 com a câmera da folha do trailer, a
  conferência contra a malha do Blender e as ilhas da UV.

### 2.2 Como rodar

```
python lab/gera_criatura.py                  # escreve models/criatura/corpo_trailer.bbmodel no mod
python lab/gera_criatura.py --conferir       # o arquivo do mod está em dia? o assado é da versão atual?
python lab/gera_criatura.py --assar          # reassa as poses no Blender (só quando o criatura.py mudar; ~5 s)
python lab/previa_criaturas.py               # a prancha
python -m pytest lab/criaturas -q -p no:cacheprovider     # os 17 testes da conversão
```

### 2.3 As contas (medidas em 19/11/2026)

| o quê | o medido |
|---|---|
| os blocos do trailer | 149: 93 iguais nas 3 formas, 56 que mudam (24 somem em alguma forma, 32 mudam de tamanho ou de lugar); visíveis: A 129, B 146, C 147 |
| a árvore do jogo | 91 partes: os 44 ossos (os 50 do Blender menos os 6 alvos do IK) e 47 caroços; 149 cubos |
| o 6º braço (o `braco_c_e_1` e a cadeia dele) | os 9 blocos dele existem só na B e na C: viram o estado do osso do ombro (o braço some e cresce do ombro de uma vez) |
| de pé (`pose_de_pe`) | 2,183 m (A), 2,159 (B), 2,242 (C); 2,04 m de largura; 1,07 a 1,20 m de fundo; os pés a 0,001 m do chão |
| rastejando (`pose_rastejar`) | 1,213 m (A), 1,306 (B), 1,268 (C) de altura; 1,97 m de largura; 2,55 m de comprimento |
| no teto (`pose_teto`, sem o giro da cena) | 1,347 a 1,435 m |
| o esqueleto reto (o repouso do modelo) | o topo em 2,556 m (A), 2,602 (B), 2,532 (C) |
| o jogo contra o Blender | os cantos dos 149 blocos a ≤ 0,0012 px da malha avaliada, nas 4 poses × 3 formas; o FK da conta a 4,5e-7 |
| a UV | 149 ilhas em 128 × 128, até a linha 86 (53% do quadro), nenhuma sobreposta |
| a biblioteca | o `corpo_trailer.bbmodel`, 347 KB (com a textura das ilhas para o Blockbench) |

As alturas batem com as do levantamento da criatura (medidas no Blender em 19/11/2026: de pé 2,16 a 2,24 m, rastejando 1,21 a 1,31 m).

### 2.4 O formato 1 da biblioteca de peças

É o contrato do pacote 2 (que lê), da V2 (que escreve as famílias de partes) e da V3 (que anima os mesmos ossos). O espelho em Python de
tudo o que está aqui é o `lab/criaturas/corpo.py` (o `montar`, o `posar`, o `cantos_no_modelo`).

**Onde.** Os arquivos `*.bbmodel` em `assets/devilsden_criaturas/models/criatura/` (no mod, em `src/main/resources`). A 1ª peça é o
`corpo_trailer.bbmodel`. O jogo lê a pasta no recarregar dos recursos (como o `ModelosDosCarros` do Carros, [[09-os-carros]]; o F3+T relê).

**O arquivo.** O JSON do Blockbench 4.5, como o do Carros: o `model_format` "modded_entity", o `box_uv` ligado, a `resolution` de 128 × 128
(o tamanho da textura que o LayerDefinition usa). A textura embutida (as ilhas da UV, quase pretas com a borda clara) é só para o Blockbench:
o jogo usa a pele do pacote 2. O campo `"devilsden"` diz o formato (1), a peça, a fonte (o `criatura.py` e o SHA256 dele) e o gerador; o
leitor confere o formato.

**Os eixos (os do Blockbench, os mesmos do Carros).** Em pixels do modelo: X para a DIREITA da criatura, Y para cima, Z para trás (a frente
em −Z, o norte), o chão em Y = 0. Do trailer (x para a esquerda, y para trás, z para cima): X = −x, Y = z, Z = y. As posições são absolutas,
como o Blockbench guarda; o leitor as faz relativas.

**As partes e os nomes.** Cada grupo do `outliner` é uma parte (um ModelPart); o aninhamento é a árvore. O `name` do grupo é o nome da parte e
é **único na árvore inteira** (o addOrReplaceChild troca em silêncio o filho de mesmo nome, e a animação acha o osso pelo nome em qualquer
galho). O `origin` é o pivô; a `rotation` (graus, no espaço do Blockbench) é opcional: o corpo do trailer não tem nenhuma (o repouso é o
esqueleto reto). Os tipos:
- **os ossos**, com os nomes do contrato da V0: `raiz` (o grupo de cima, o pivô no chão, em 0, 0, 0), `quadril`, `tronco_a`, `tronco_b`,
  `pescoco_a`, `pescoco_b`, `cabeca`, `mandibula`, `coxa_e`, `canela_e`, `pe_e`, `coxa_d`, `canela_d`, `pe_d`, `broto_1`, `broto_2`, os
  braços `braco_<encaixe>_<n>` com a mão `mao_<encaixe>` (os encaixes a_e, a_d, b_e e b_d com n de 1 a 4; c_d e c_e com n de 1 a 3). Os
  alvos do IK (alvo_*) não vão ao jogo. Os blocos fixos são cubos do osso;
- **os caroços**, de `caroco_1` a caroco_47 na ordem do trailer: cada bloco que muda com a forma fica sozinho numa parte, filha do osso dele,
  com o pivô no meio da caixa de referência (a da 1ª forma em que o bloco existe) e o cubo centrado nele. A forma move e escala essa parte.

**Os cubos.** O `from` e o `to` absolutos (fracionários), o `uv_offset` inteiro (o texOffs) e a UV de caixa do jogo: a pegada de 2(d + w) ×
(d + h) a partir do `uv_offset`, com w, h e d os tamanhos em X, Y e Z. Toda pegada fica dentro do quadro e nenhuma invade a vizinha; a do caroço
cabe a maior das formas ([[../aprendizados/a-uv-fora-do-quadro-le-o-vizinho]]). As faces têm a `"texture": 0` (nunca a nula: no leitor do
Carros, a face nula não se monta). O cubo do formato 1 não gira (o que gira é o grupo). O `name` do cubo do trailer é `bloco_<n>` (o índice no
`criatura.py`); o jogo não o usa.

**As animações de um quadro: as formas e as poses.** No `animations` do arquivo, cada uma com um quadro no tempo 0 por parte (o `animators`,
pela uuid do grupo, com o `name` da parte e os `keyframes`):
- `forma_a`, `forma_b` e `forma_c`: a escala e a posição de cada caroço e do osso do 6º braço;
- `pose_de_pe`, `pose_rastejar`, `pose_rastejar_meio` e `pose_teto`: a rotação de cada osso que sai do repouso e a posição do quadril (ele desce
  6 px rastejando e 3 no teto).

Os valores são **a entrada do KeyframeAnimations do jogo**: a rotação em graus vai pelo degreeVec e se SOMA ao xRot, ao yRot e ao zRot (a
ordem Z, Y, X do ModelPart); a posição vai pelo posVec (o Y troca de sinal) e se soma ao x, y e z (nos eixos do pai); a escala vai pelo
scaleVec (menos 1) e se soma à escala, que começa em 1 (conferido no código do jogo: o KeyframeAnimations, os alvos do AnimationChannel e o
ModelPart somam). Um AnimationDefinition de duração 0 por animação, **sem o laço**, aplicado como o applyStatic, dá a forma e a pose (com o
laço, o tempo é o resto da divisão pela duração, e a duração 0 dá um número inválido; o `"loop"` do arquivo é do Blockbench e o leitor o
ignora). Se o Blockbench mostra essas poses do mesmo jeito ao abrir o arquivo não foi conferido (a verdade é o jogo e o espelho, que
batem com o Blender). Três regras:
- **a escala 0 em qualquer eixo é o "não existe"**: a parte vira `visible = false`, nunca o PoseStack com escala 0 (a conta da normal divide
  por zero; o `PoseStack.scale(0)` deixa a normal sem número);
- **o resetPose (o loadPose) devolve a escala a 1** e a posição e a rotação ao PartPose: a forma se aplica a cada quadro, depois do resetPose
  (ou a árvore do indivíduo já nasce na forma, com a caixa da forma e o caroço que não existe fora dela; a ilha da UV cabe a maior forma);
- **as poses e as ações são absolutas, a partir do esqueleto reto** (o repouso do modelo), não diferenças de outra pose.

A ordem por quadro (a PROPOSTA ao pacote 2 era o resetPose de todas as partes, a forma, a pose ou a ação, e as marcas): a adotada, com a forma assada na árvore e o contrato da V0 (o fenótipo antes do animador), está na 2.7.

**O que o leitor do jogo faz** (as regras do `ModeloDoCarro.grupo` do Carros, com a raiz no chão; o `corpo.montar` é o espelho):

```
para cada grupo g (o pivô o, o do pai po; na raiz, po = 0):
    PartPose.offsetAndRotation(-(o.x - po.x), -(o.y - po.y), o.z - po.z, rad(-r.x), rad(-r.y), rad(r.z))
    ... e no grupo de cima (a raiz) o Y é 24 - o.y: o chão do modelo de entidade é o Y = 24
        (o LivingEntityRenderer: scale(-1, -1, 1) e translate(0, -1,501, 0))
para cada cubo (from f, to t, uv_offset u, v), no grupo dele:
    texOffs(u, v).addBox(-(t.x - o.x), -(t.y - o.y), f.z - o.z, t.x - f.x, t.y - f.y, t.z - f.z)
o nome repetido: erro em voz alta (o log e a peça recusada), nunca o addOrReplaceChild trocando em silêncio
LayerDefinition.create(malha, 128, 128) e o bakeRoot
```

Do trailer direto para o modelo do jogo, isso dá X = x, Y = 24 − z, Z = y (a troca do levantamento da criatura). O desenhista aplica a escala
0,9375 (a do jogador) vezes o tamanho do genoma, no gancho scale do LivingEntityRenderer, entre o scale(−1, −1, 1) e o translate de 1,501: os
pés ficam no chão em qualquer escala.

**Como a V2 escreve as famílias de partes nele (PROPOSTA).** Mais peças são mais arquivos `.bbmodel` na mesma pasta, no mesmo formato, cada um
com o `"devilsden"` dizendo a peça e a família. O grupo de cima de uma peça tem o nome de um osso que já existe (o encaixe, com o mesmo `origin`
dele; o diferente é erro): os cubos e os subgrupos dele entram nesse osso da árvore do indivíduo; os subgrupos de nome novo são partes novas
(o nome único na árvore inteira). Os estados da família (como as formas) vão nas animações de um quadro, com o nome da família no começo. A
UV: a faixa livre do corpo do trailer (as linhas 86 a 128 da textura) ou uma textura própria da família (uma passada a mais no desenho).

**Como a V3 anima os mesmos ossos.** As ações (o JSON por ação do plano) usam os nomes dos ossos daqui e os valores na mesma convenção (a
entrada do KeyframeAnimations, absolutos a partir do esqueleto reto). As contas da conversão estão no `corpo.py`: a `rotacao_do_jogo`
(o Euler YXZ do trailer, nos eixos do corpo, em graus → C·R·Cᵀ → Z, Y, X, em graus), a `posicao_do_jogo` (o deslocamento (dx, dy, dz) do
trailer vira (dx, dz, dy)) e a `escala_do_jogo` ((kx, ky, kz) vira (kx, kz, ky)); a pose dos ossos de IK só sai do Blender (o assado: a
`pose_do_assado` decompõe as matrizes).

### 2.5 O que o medido mostrou (FATO, 19/11/2026)

- **Rastejando, as mãos do trailer afundam 0,153 m no chão** (o Blender mede igual): a altura de 1,21 m é a caixa inteira; acima do chão, o
  topo fica em 1,06 m (A), 1,15 (B) e 1,12 (C). O rastejar do jogo é o da V3 (com a mão no chão); a vitrine que usar a `pose_rastejar` mostra
  as mãos enterradas.
- **No esqueleto reto, os braços pendurados passam do chão** (0,39 m): o repouso é a referência das contas; a criatura aparece sempre numa
  pose.
- **A pose com IK não está nos ângulos do trailer.** Os ossos de FK convertidos pela conta batem com o Blender a 4,5e-7; os do IK só saem do
  assado. A conferência é pela geometria, num caso torto: o sinal de um eixo do `tronco_b` trocado de propósito tira os cantos do lugar em 18
  a 27 px, e o teste pega ([[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]], [[../aprendizados/o-modelo-invertido-inverte-a-rotacao]]).
- **O Euler do trailer é YXZ (o Rz·Rx·Ry do Blender); o jogo gira Z, Y, X (Rz·Ry·Rx).** Copiar os três ângulos daria outra pose: a conversão
  passa por matriz. As duas ordens foram medidas, não lembradas: a do Blender pelo assado (o FK a 4,5e-7) e a do jogo rodando o
  `rotationZYX` do JOML 1.10.5 (o jar do jogo, no cache do Gradle) contra a conta Rz·Ry·Rx num vetor torto (iguais até a precisão do float, ~1e-7).

- **O nível de detalhe só pela medida apagaria os braços:** 92 dos 149 cubos têm a menor medida abaixo de 1,5 px, entre eles 29 cubos dos
  ossos dos braços (os segmentos, os nós e os caroços deles), 29 das mãos (os 26 dedos e 3 palmas finas) e 23 caroços. O corte de longe vai
  pelo tipo (os dedos e os caroços pequenos), não só pela medida. As 40 maiores caixas somam 87% do volume: a silhueta de ~40 caixas além de
  32 blocos cabe.
- **A conta de vértices:** 149 cubos × 24 = 3.576 vértices por passada com todas as faces (o levantamento contou o mesmo).

### 2.6 O corpo no jogo (o pacote 2, 20/11/2026)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V1.md` (o pacote 2); a lista: `lista-v1.md`, de V1.16 a V1.30. O ramo `alpha-v1p2`. Tudo
além das palavras do dono é PROPOSTA (os números, as distâncias, as texturas).

**Onde mora cada peça** (a família V-c; em `mods/criaturas/src/`). A conta pura fica no lado comum (`main/.../corpo/`), para o teste sem o
jogo; o cliente (`client/.../client/`) só a transforma em `ModelPart` e desenha.

| a peça | o arquivo | o que faz |
|---|---|---|
| o leitor | `corpo/LeitorDePecas`, `corpo/Peca` | o `.bbmodel` vira a `Peca` (os grupos, os cubos, os estados de um quadro); recusa em voz alta o formato que não é o 1, a resolução que não é 128 × 128, o nome repetido, o cubo girado, o cubo solto, o estado de mais de um quadro |
| a receita | `corpo/Receita`, `corpo/Receitas` | a BASE da árvore: o `corpo_trailer` e a `forma_<letra>` do genoma (os estados assados) |
| a montagem | `corpo/Montagem` | a receita vira o PLANO da árvore: os eixos (as regras da 2.4), os estados assados, a EDIÇÃO do indivíduo (o `Rascunho`, 2.7), o nível de detalhe, as faces de dentro, a memória pela conta |
| a montagem do fenótipo | `corpo/MontagemDoFenotipo` (a chamada VAZIA, o arquivo da V2) | o fenótipo da V2 na árvore do indivíduo, uma vez por árvore (2.7) |
| a guarda | `corpo/GuardaDeArvores` | uma árvore por semente e hash da volta, o teto e o descarte da mais velha pelo uso |
| a pele | `corpo/Pele` e as texturas `textures/entity/criatura/pele_1..4.png`, `umida_1..4.png` (do `lab/gera_pele_criatura.py`) | a escolha e a tinta pelos genes da V2 (a textura, o preto, a umidade com a crosta) e o tom pela semente (o sal `0xA1FA_0101`) |
| a biblioteca | `client/BibliotecaDePecas` | lê todo `*.bbmodel` da pasta no recarregar dos recursos (o F3+T relê); limpa as árvores |
| a árvore | `client/ArvoreDaCriatura` | o plano em `ModelPart` pelos construtores públicos (`ModelPart.java` l. 38, `:207`; sem o `PartDefinition`); o mapa dos ossos; o reinício; os estados do quadro resolvidos; as partes do nível de detalhe |
| as árvores guardadas | `client/CacheDeArvores` | o teto de 64; a árvore que não monta sai com o corpo do trailer, e sem ele com a CAIXA DE RESERVA (a criatura nunca fica invisível) |
| o modelo | `client/ModeloDaCriatura` | o `root()` da vez, a ordem do quadro (2.7), a API da V2 e da V3, a tinta da 1ª passada |
| o desenhista | `client/DesenhistaDaCriatura` | a escala, a pele, o nível de detalhe pela distância, a sombra pequena |
| a 2ª passada | `client/CamadaUmida` | os escorridos e o brilho, só de perto |
| a medida | `client/MedidorDoDesenho` | o tempo do quadro e o do desenho das criaturas, só com o arquivo `devilsden_medir_criaturas` na pasta do jogo |
| os roteiros | `mods/dev/roteiros/alpha-v1.txt`, `alpha-v1-custo.txt` | a vitrine e o custo |

A camada de modelo provisória da V0 (o `ModeloDaCriatura.CAMADA`, o `criarCamada` e a tabela das 91 partes) e a `pele_provisoria.png`
saíram: a árvore vem da biblioteca.

### 2.7 A ordem do quadro e os contratos com a V2 e a V3

**A árvore por indivíduo.** Na 1ª vez que o cliente desenha uma criatura, a receita dela (`Receitas.de(genoma, volta)`: o corpo do trailer
na forma do genoma) vira o plano (`Montagem.montar`), a `MontagemDoFenotipo` (a V2) o EDITA, e o plano vira a árvore, com a pele dos genes;
ela fica guardada pela SEMENTE e pelo HASH DA VOLTA (duas com a mesma semente e voltas diferentes não se refazem a cada quadro), com o teto
de 64 e o descarte da mais velha pelo uso; o F3+T (a biblioteca relida) limpa tudo. A FORMA DO GENOMA nasce assada na árvore (a posição e a
escala do caroço viram o PartPose e a caixa dele: o caroço nasce do tamanho da forma, sem escala no `PoseStack`; o 6º braço some na A pelo
`visible` do ombro), e o que a edição fizer também: o `resetPose` volta ao indivíduo, não ao corpo cru.

**O quadro** (`ModeloDaCriatura.setupAnim`), nesta ordem:
1. a árvore da criatura e o REINÍCIO de todas as partes: o PartPose (o esqueleto reto com a forma e a edição), a escala 1 (ou a fixa da
   parte) e o `visible` DE BASE. O `visible` volta sozinho a cada quadro: quem a V2 escondeu no quadro anterior aparece de novo (o javadoc do
   `AplicaFenotipo`, "quem esconde, mostra", fica valendo de sobra). E a PELE do quadro (a da árvore) e a POSE DE PARTIDA (a do passo 4), que
   o fenótipo e o animador podem trocar;
2. o `AplicaFenotipo.aplicar(modelo, criatura)` (a V2);
3. o `AnimadorDaCriatura.animar(modelo, criatura, passo, quantoPasso, idade, cabecaYaw, cabecaPitch)` (a V3);
4. a POSE DE PARTIDA, se o fenótipo e o animador não a trocaram: a `pose_rastejar` da biblioteca, ou a `pose_de_pe` com a marca `DE_PE`
   (`ModeloDaCriatura.posePadrao`). Como tudo do `KeyframeAnimations` SOMA (a posição, a rotação, a escala), somá-la depois do animador dá o
   mesmo que antes; a V3 (ou a V2) a troca com `modelo.pose(nome)` ou a desliga com `modelo.pose(null)` (ela posou). Ela só mexe nas partes
   DA BIBLIOTECA: o braço que a edição pôs com o nome de um do trailer não leva a pose do trailer (a V3 o anima). ⚑ A pose do trailer traz a
   quebra do tronco e o giro da cabeça do trailer (o `tronco_b` e a `cabeca`); com o fenótipo da V2, que põe a quebra e o giro do genoma no
   PartPose, as duas se SOMAM: a V2 ou a V3 trocam a pose (o `pose(null)` e a delas) quando o fenótipo entrar;
5. o NÍVEL DE DETALHE do quadro (o desenhista o escolhe antes): esconde as partes FINO e DETALHE, por último, sobre o que a V2 e a V3
   mostraram.

**O que a V2 e a V3 usam** (no `ModeloDaCriatura`):

| o quê | a chamada | a nota |
|---|---|---|
| a parte pelo nome | `parte(nome)` → `Optional<ModelPart>`; `partes()` (os nomes da árvore da vez) | os nomes do `Ossos`; os das famílias da V2; as subpartes `<osso>__detalhe` e `<osso>__fino` são do desenho |
| o osso para o `KeyframeAnimations` | `getAnyDescendantWithName(nome)` usa o MAPA da árvore | o `KeyframeAnimations.animate(modelo, definicao, ms, 1.0F, vetor)` acha os ossos sem percorrer a árvore ("o cache do osso mora com a árvore") |
| um estado de um quadro da biblioteca | `aplicarEstado(nome)`; `estados()` (as poses que a árvore conhece) | soma como o `KeyframeAnimations`; a escala que chega a 0 esconde a parte |
| a pose de partida | `pose(nome)`, `pose(null)`, `pose()` | a V3, no animador (a V2, no fenótipo) |
| a pele do quadro | `pele()`, `pele(Pele)` | a da árvore (os genes); a V2 a troca, se quiser |
| o nível de detalhe | `nivel()` (0, 1, 2) | a V3 pode poupar a conta de longe |
| a escala 0 | nunca no `PoseStack` (a conta da normal divide por zero) | esconda pelo `visible` |

**A árvore do fenótipo (a V2; a nota do integrador de 20/11/2026).** O fenótipo da V2 (`Fenotipo.de(genoma, volta)`, o pacote 1 dela) é
DADO; a árvore dele se monta na `MontagemDoFenotipo.montar(rascunho, genoma, volta)`, a chamada VAZIA da V1 que a V2 enche (o arquivo dela,
como o `AplicaFenotipo`). Ela roda UMA vez por árvore (a semente e a volta), depois da forma assada e ANTES do fecho (o nível de detalhe e
as faces de dentro valem para o que ela puser). O `Montagem.Rascunho` tem:

| a chamada | o que faz | o fenótipo |
|---|---|---|
| `ajustar(osso, Montagem.Ajuste)` | os graus de base e os px no pivô vão para o PartPose (o `resetPose` volta a eles); a ESCALA DOS CUBOS em volta do pivô, nunca a do osso (que passaria aos filhos: `ModelPart.java` l. 150-159), e os caroços do osso vão junto (eles moram na superfície); o escondido (o osso e os filhos); o "sem cubos" (os filhos ficam) | o `Fenotipo.Ajuste`, campo a campo |
| `mostrar(nome, visivel)` | o `visible` de base dito | o `braco_c_e_1` que a `forma_a` escondeu |
| `tirar(nome)` | a parte e tudo o que pende dela saem; os nomes ficam livres | o `semBraco()`, o braço com o `doTrailer` falso, o toco e o broto |
| `porCaixa(nome, pai, pivô, graus, caixa, nível)` | uma caixa nova (a UV na faixa de baixo da textura, linhas 88 a 128); o nível dado vale para a parte inteira | os segmentos, a palma e os dedos (FINO) dos braços novos, com os MESMOS nomes (`braco_<encaixe>_<n>`, `mao_<encaixe>`) |
| `porPeca(nome, peça, pai, pivô, graus, escala)` | uma instância de uma peça da biblioteca (um grupo de cima, que vira `nome`; os subgrupos viram `nome_<subgrupo>`), com a escala nos cubos | as peças das famílias (`Fenotipo.FAMILIAS`, os `.bbmodel` do pacote 2 da V2) |
| `superficie(osso, aoLongo, emVolta)` → `Lugar` | o lugar e a normal na casca da caixa do osso (a convenção do `Fenotipo`: 0 a base, 1 a ponta; 0 a frente, 0,25 a esquerda) | o lugar do encaixe e das partes |
| `Montagem.grausParaNormal(n, giro)` | os graus que põem a parte de pé na normal (o −y do modelo) com o giro | o `giro` das partes |
| `caixaDoOsso`, `tem`, `nomes`, `pai`, `filhos` | a leitura | — |

O EXEMPLO é o `MontagemDoFenotipoTest.editar`: 2.000 fenótipos de verdade (a volta mudada em 1 de cada 4) montados assim, com CAIXAS no
lugar das peças das famílias, sem nenhuma recusa e com toda parte e todo segmento do fenótipo na árvore (o tamanho medido na 2.11). As
partes que a edição põe não recebem a pose do trailer (o quadro, passo 4). O nome do CUBO que começa com `fino`, `detalhe` ou `sempre`
escolhe o nível de detalhe dele (senão, a regra do tipo, 2.9). A pele sai dos genes (2.8).

### 2.8 A pele

- **As texturas** (128 × 128, em CINZA, feitas por código: `lab/gera_pele_criatura.py`): 4 BASES (`pele_<n>.png`: o fosco, o cinza de 112 a
  156 num ruído fino de 2 a 8 texels, e a MANCHA ÚMIDA como o tom mais escuro, o cinza de 72 a 90, em manchas pequenas e escorridos que
  se juntam em regiões: uma parte da pele seca, outra encharcada) e 4 CAMADAS ÚMIDAS (`umida_<n>.png`, recortadas: os escorridos mais
  escuros que a base, o cinza de 56 a 68, e o BRILHO na ponta de ~40% deles, o cinza de 190 a 240, o úmido que "pega a luz" sem shader).
  A proporção do molhado anda da base 1 à 4 (~10, 16, 22 e 28%); a maior mancha ligada (4 vizinhos) fica em 64 texels ou menos (a lição
  [[../aprendizados/a-mancha-grande-vira-pele-de-onca]]).
- **A cor sai da tinta de cada passada** (o jeito do peixe tropical do jogo; nunca uma `DynamicTexture` por indivíduo, que guardaria um
  `RenderType` para sempre, `RenderType.java` l. 121-123): a tinta nominal 0,25 leva o cinza 72 a 156 ao sRGB 18 a 39, a pele do Trailer 3.
- **Os genes da V2** (`Pele.doFenotipo`: a pele do fenótipo, com a umidade já seca pela crosta): a BASE é a textura do gene (0 a 7) pelo resto
  das 4 bases; a TINTA vai de 0,21 (o preto 0, o mais fundo) a 0,28 (o preto 1) e puxa para o quente de 3 a 9% pela semente (o sal
  `0xA1FA_0101`; o trailer é quente: o vermelho acima, o azul abaixo); o sRGB final vai de ~14 a ~48. A UMIDADE abaixo de 0,2 não tem a
  camada úmida (a pele seca, ~20%: a crosta); acima, escolhe a camada, da rala (1) à encharcada (4). As manchas do gene (10 a 40) ficam nas
  bases (o molhado de 10 a 28%), não na conta. A camada úmida usa a tinta da base, um pouco mais fria (o molhado).
- **As passadas**: a 1ª sempre (a base, tingida no `renderToBuffer` do modelo: o vermelho do golpe, o contorno do brilho e o invisível do
  jogo seguem valendo); a 2ª (a `CamadaUmida`) só em quem tem a camada e só no nível de detalhe 0; nunca 3. Cada textura sai entre 5 e 80%
  das criaturas (o `PeleTest`, nos genes de 10.000 genomas).
- **O brilho úmido de verdade** (o especular, o verniz do trailer) só com shader que leia um mapa especular: é da G2 (a criatura no
  `entity.properties`); a máscara do molhado é o tom mais escuro da base (o cinza ≤ 90) e o escuro da úmida.

### 2.9 O nível de detalhe, as faces de dentro e o desenho

- **O nível de detalhe pelo TIPO** (nunca só pela medida, que apagaria os braços, 2.5). Num osso, o maior cubo (o volume) é SEMPRE; os
  outros cubos das MÃOS são FINO (os 26 dedos); os outros, DETALHE (os nós das juntas, os calombos dos braços e do tronco). O caroço vai
  inteiro: FINO abaixo de 1,5 px no maior lado, DETALHE abaixo de 3 px, SEMPRE acima. Os cubos DETALHE e FINO de um osso vão para as
  subpartes `<osso>__detalhe` e `<osso>__fino`, com o PartPose zero (o mesmo lugar do osso, que elas seguem em toda pose).
- **As distâncias**: o FINO some além de 14 blocos; o DETALHE além de 32 (a SILHUETA: um cubo por osso e os caroços grandes); a distância é
  a da câmera ÷ o tamanho do genoma, com a histerese de 1 bloco (`Montagem.nivel`: a criatura parada na divisa não pisca). Todo osso que
  tem cubo guarda uma caixa: os braços nunca somem.
- **As faces de dentro**: a face de um cubo coberta por outro cubo DO MESMO OSSO (o mesmo lugar em toda pose) sai do conjunto de faces do
  `addBox` (`ModelPart.java` l. 248-269), desde que quem cobre nunca suma antes de quem é coberto; o caroço é parte própria e não corta nada (a
  V2 pode escalá-lo no quadro).
- **A escala** 0,9375 (o pixel do jogador) × o tamanho do genoma, no gancho `scale`; **a sombra** do chão 0,45 × o tamanho (o corpo
  rastejando passa da caixa, e a sombra do jogo é um borrão redondo).

### 2.10 Como rodar

```
python lab/gera_pele_criatura.py              # escreve as 8 texturas e diz as medidas
python lab/gera_pele_criatura.py --conferir   # as texturas do mod estão em dia?
python lab/gera_pele_criatura.py --previa     # e a prancha (C:\Users\pedro\.devilsden-build\previas\criaturas\pele_v1p2.png)
gradlew.bat :criaturas:test --tests com.devilsden.criaturas.MontagemTest --tests com.devilsden.criaturas.PeleTest
bash rodada_em.sh <worktree> <pasta> alpha-v1          # a vitrine (as fotos v1_*)
bash maquina_sozinha.sh V1-p2 bash rodada_em.sh <worktree> <pasta> alpha-v1-custo     # o custo (com a marca na run)
```

Para a medida: o arquivo vazio `devilsden_medir_criaturas` na pasta `run` (a do jogo) liga o `MedidorDoDesenho`; no `options.txt` da run,
`enableVsync:false` e `maxFps:260` (o quadro sem a trava do monitor).

### 2.11 O que o medido mostrou (o pacote 2, 20/11/2026)

| a prova | o medido |
|---|---|
| os testes sem o jogo (`:criaturas:test`: o `MontagemTest`, o `PeleTest`, o `MontagemDoFenotipoTest`) | 20 de 20 (a vaga leve, 04:25); o cliente compila |
| a biblioteca no jogo (a rodada `alpha-v1`, o mundo `teste_alpha_v1`: "criando o mundo" 1) | 1 peça lida (o `corpo_trailer`, 7 estados), 0 recusadas; nenhum "Failed to load model" nem "Invalid rotation"; as exceções do log, só as do Realms (a conta de teste) |
| as árvores das 3 formas (o log do jogo) | 118 partes (as 91 e 27 subpartes do nível de detalhe), 149 cubos, 35 faces cortadas; as caixas nos níveis 0/1/2: a A 129/91/49, a B 146/110/56, a C 147/109/54; os vértices de uma passada: a A 2.964/2.136/1.176, a B 3.364/2.584/1.344, a C 3.388/2.560/1.296; ~228 KB por árvore pela conta (o teto de 64: ~15 MB) |
| as alturas (o teste, a forma assada contra o lab) | de pé 2,183, 2,159 e 2,242 m; rastejando 1,213, 1,306 e 1,268; o topo do reto 2,556, 2,602 e 2,532: todas a ± 0,003 m das do lab |
| a silhueta (o nível 2) | 49 a 56 caixas (o plano dizia ~40: a regra do tipo guarda um cubo por osso, e os braços nunca somem) |
| a pele (10.000 genomas da V2) | as bases em 25, 24, 26 e 25%; a camada úmida (nenhuma, 1 a 4) em 20, 20, 20, 20 e 20%; o sRGB final de 13,8 a 47,5 |
| as texturas | as bases: o molhado 10, 16, 22 e 28%, a maior mancha de 49 a 64 texels; as úmidas: cobrem de 2,8 a 8,3%, o brilho de 0,2 a 0,6%, a maior mancha de 17 a 61 |
| os 2.000 fenótipos da V2 montados pelo rascunho (as caixas no lugar das peças das famílias; a volta mudada em 1 de cada 4) | nenhuma recusa, nenhum nome repetido, toda parte e todo segmento na árvore; 7.848 braços novos e 1.920 do trailer (os inteiros); 16,1 partes por criatura; os cubos: a mediana 140, o p95 181, o máximo 211; as caixas no nível 0: 125, 167 e 202; no 1: 94, 119 e 143; no 2: 54, 73 e 92; os vértices de uma passada no nível 0: 2.956, 3.944 e 4.792; a memória: 225, 290 e 341 KB (o teto de 64: ~19 MB no p95) |
| a vitrine (22 fotos) | com a visão noturna, rastejando e de pé, de frente e de lado, a 8 e a 3 blocos (as formas a, b e c: as sementes 20261129, 20261126 e 20261124, a escala ~1,02); de noite sem ela, no brilho padrão; e com a tocha a ~3 blocos. As pranchas, fora do Git: `C:\Users\pedro\.devilsden-build\previas\criaturas\prancha_v1p2_*.jpg`. O corpo do trailer aparece inteiro e preto; de noite sem a visão noturna ela é uma sombra contra o concreto claro; na tocha, cinza-escura, com o volume dos blocos |
| o custo do desenho (a rodada `alpha-v1-custo`, 20/11/2026 08:36; o `MedidorDoDesenho`, janelas de 10 s; de noite, sem a visão noturna; a janela de 854 × 480, sem a sincronia vertical e sem o teto de quadros; sem o Sodium e o Iris) — ⚑ INDICATIVO: sem a máquina sozinha (abaixo) | 0 criaturas: o quadro de 1,03 ms (~970 FPS; no fim, 0,96 a 1,03: sem deriva). 5 de perto (o nível 0, as 2 passadas): o quadro de 2,26 a 2,33 ms (~435 FPS), o desenho delas 1,24 a 1,26 ms (~0,25 ms cada), 33.736 vértices. 10 de perto: 3,42 a 3,74 ms (~280 FPS), o desenho 2,28 a 2,43 ms, 60.696 vértices. 20 (11 no nível 0 e 9 no 1): 5,16 a 5,31 ms (~190 FPS), o desenho 3,77 ms, 88.440 vértices. As mesmas 20 de meia distância (1/18/1): 3,81 a 4,54 ms, o desenho 2,61 a 3,04 ms, 52.600 vértices. De longe (0/2/18): 2,67 a 2,75 ms (~370 FPS), o desenho 1,58 a 1,60 ms (~0,08 ms cada), 28.352 vértices |
| o orçamento (a conta do medido) | o desenho custa ~40 a 55 ns por vértice montado na CPU (o caminho do `ModelPart` do jogo); a criatura de perto, com as 2 passadas, ~0,25 ms; de meia distância (1 passada, sem os dedos), ~0,15 ms; de longe (a silhueta), ~0,08 ms. O diretor põe 1 a 3 caçando: ≤ ~0,8 ms por quadro de perto (o quadro de 60 FPS tem 16,7). A árvore do fenótipo da V2 no p95 (3.944 vértices por passada) fica em ~0,3 ms de perto. O teto que fica: a árvore de perto em ~4.800 vértices por passada (~200 caixas, o máximo dos 2.000 fenótipos) e ≤ 5 de perto ao mesmo tempo (~1,5 ms) |
| a medida com a máquina sozinha | ⚑ NÃO RODOU: o `maquina_sozinha.sh` (com a senha 04:42) não sossegou em 600 s por um `Gradle Worker Daemon` ocioso (o `GradleWorkerMain`, 0% de CPU) que o daemon do Gradle guarda para reusar: o `maquina.py` o conta como "executor de testes" e ocupa sempre (a nota ao integrador). A medida parou para não segurar a fila; o roteiro e a marca estão prontos para rodar de novo |

### 2.12 O que ainda não está aqui

- **A árvore do fenótipo** (a `MontagemDoFenotipo`, vazia) e **as peças das famílias** (`lab/criaturas/partes_*.py`): o pacote 2 da V2. ⚑ Feitas no pacote 2 da V2 (20/11/2026): a 3.11 a 3.17. O
  exemplo de como montar com o rascunho é o `MontagemDoFenotipoTest.editar` (as caixas no lugar das peças).
- **O rastejar e as ações** (o `AnimadorDaCriatura` e o leitor das ações): a V3. Até lá, a pose de partida é a do trailer, com as mãos 0,153 m
  dentro do chão (2.5) e a quebra e o giro do trailer, que se somam aos do fenótipo quando ele entrar (2.7, o passo 4). A pose do teto (a
  marca `NO_TETO`) não entra na pose de partida: sem o giro da cena ela não fica no teto (a V3).
- **O brilho úmido de verdade** (o especular, o verniz do trailer): só com shader que leia um mapa especular (a G2; a máscara do molhado é o
  tom mais escuro da base).
- **O FPS com o Sodium e o Iris**: a G0 ainda não os pôs; o `MedidorDoDesenho` mede com eles quando entrarem. A medida da E1 (o
  `medir_fps`) não estava no main: a do custo usou o `MedidorDoDesenho` (o quadro de um fim do desenho do mundo ao outro e o desenho das
  criaturas dentro dele).
- **A medida do custo com a máquina sozinha**: a de 2.11 é INDICATIVA (uma rodada comum); a da máquina sozinha ficou presa no
  `Gradle Worker Daemon` ocioso que o `maquina.py` conta como ocupado. Para rodar: o arquivo vazio `devilsden_medir_criaturas` e o
  `options.txt` (`enableVsync:false`, `maxFps:260`) na `run`, e `bash maquina_sozinha.sh V1-p2 bash rodada_em.sh <worktree> <pasta>
  alpha-v1-custo`.
- **A memória da árvore** é a conta dos objetos (2.11), não um perfil da memória do jogo.

## 3. A variedade (a V2)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V2.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v2.md` (cada eixo com a
faixa, os pesos, o mínimo e o teto da frequência). O dono: "o jogador nunca vai conseguir ver a mesma criatura duas vezes, e se ver vai ser
um evento extremamente raro" (`docs/design/03-alpha-jogavel.md:52-55`). Tudo além das palavras do dono é PROPOSTA (os eixos, os pesos, os
números). Esta é a seção do pacote 1 (a conta pura, no lado comum, 20/11/2026); o pacote 2 (as famílias de partes no lab, o
`AplicaFenotipo` e as pranchas) acrescenta a dele.

### 3.1 Onde mora cada peça

| a peça | o arquivo (em `mods/criaturas/src/main/java/com/devilsden/criaturas/genoma/`) |
|---|---|
| o genoma (os 27 eixos da Alpha) e a caixa | `Genoma` (o `record`, com os tipos de cada eixo) |
| o sorteio pela semente, as faixas e as respostas do dono (Q14 a Q31) | `Genomas` |
| a assinatura grossa, a distância, a memória do jogador, a escolha da semente, o peso da noite e os filtros | `Assinaturas` |
| os 5 temperamentos e a regra da noite | `Temperamentos` |
| os bits e a volta mudada (o formato 2, as regras do atordoar e do levantar) | `Marcas` |
| o fenótipo (o genoma e a volta → os ossos, os braços e as partes) | `Fenotipo` |
| os testes (o medidor e as provas) | `src/test/.../VariedadeDaCriaturaTest`, `MarcasDaVoltaTest`, `FenotipoTest`, `GenomasTest` |

Os sais: a faixa da V2, de `0xA1FA_0200L` a `0xA1FA_0239L` (o `SaisTest`); de `0xA1FA_0280L` a `02FF` fica para o pacote 2.

### 3.2 O genoma da Alpha

`Genomas.sortear(long semente)` dá o genoma, conta pura, a mesma em qualquer máquina. **Cada grupo de genes tem o seu sal e o seu fluxo**
(um SplitMix64): um gene novo, depois, não muda os outros; cada braço sai do fluxo do encaixe dele. **A idade puxa o resto** (a jovem
pequena, de poucos braços e rápida; a velha grande, de muitos braços e lenta). **A noite não entra no sorteio:** o cliente só recebe a
semente e refaz o genoma igual; o crescer pelas noites mora na escolha da semente (3.4). Os eixos, em uma linha cada (os pesos e as faixas
na lista):

- **o plano** (o trailer 62%, a aranha de braços 21%, a arrastada sem pernas 17%), **a idade** (jovem, adulta, velha) e **o tamanho** (0,70 a
  1,40: a pequena, a média-pequena, a média, a grande e a gigante, rara);
- **os braços:** de 2 a 9, cada um num dos **12 encaixes** (os 6 do trailer, `a_e`, `a_d`, `b_e`, `b_d`, `c_d`, `c_e`, e 6 novos: `d_e`,
  `d_d` as costas altas, `e_e`, `e_d` o quadril, `f` a nuca, `g` o peito), pelos pesos do plano, × 1,5 do lado do gene `lado`; cada braço com
  as juntas (2 a 6 segmentos), o comprimento (0,60 a 1,60 × o do encaixe), a grossura, a abertura, os dedos (2 a 8) e se é apoio do passo
  (a aranha tem 6 a 8 apoios, a arrastada 2 a 4);
- **a quebra do tronco** (nenhuma 8%, a cintura, o peito, as duas em "Z"; 20 a 110°; para a frente, o lado ou trás; a torção até 60°);
- **a cabeça** (em cima, no peito, nas costas, pendurada; duas e nenhuma raras, 3% cada; o giro de 60 a 180°; o pescoço de 0 a 5
  segmentos, até 12 px) e **a boca** (pendurada, partida em duas, vertical no peito, nenhuma; sem cabeça, a do peito);
- **a massa** (magra a inchada) e **os tumores** (0 a 12, num osso, do lado do gene em 70%); **o lado** (a esquerda, a direita, os dois,
  nenhum); **a forma** dos caroços da V1 sai do lado (a B tem a massa à esquerda, a C à direita, a A nenhuma);
- **o ritmo do passo** (a ordem dos apoios, o tempo no chão, o passo de 3 a 12 px, a altura, a cadência; manca em 15%); **as mãos**;
  **a espinha** (as vértebras saltadas, os espinhos, as costelas); **os brotos** (0 a 3, nos encaixes sem braço);
- **a pele** (sempre preta: o preto, a umidade, as manchas, a textura) e **a voz** (a faixa: os estalos, a respiração, o gemido, a áspera;
  o tom de 0,75 a 1,25 pela idade; o ritmo; o som do passo; **o timbre de alarme da família em 70%**, as outras com o alarme só delas);
- **o temperamento** (a que espreita 25%, a corredora 24%, a paciente 22%, a barulhenta 21%, a silenciosa 8%), **a que escala** (36%) e **a
  que cava** (40%);
- **o vestígio do hospedeiro** (a bota, o capacete, a alça de mochila; preto; 4% ao todo: Q31).

**A caixa não segue o desenho:** a largura é 0,9 × a escala com o teto 0,89, de 0,63 a 0,89 (desde 22/11/2026; antes 0,99, que não
passava nem no vão sem porta: a 1.2): ela passa no vão de 1 bloco em qualquer escala, e pela porta e pelo alçapão abertos (o
`PortaAbertaMixin`); o desenho e a escala de 0,70 a 1,40 seguem como antes. A altura
rastejando vai de 0,875 a 1,75 (`Genoma.ALTURA_MAXIMA_RASTEJANDO`). **A pegada** (`Genoma.pegada()`, a largura do corpo rastejando em
blocos) e **o alcance** do desenho (`Genoma.alcance()`) são estimativas da conta; o pacote 2 as mede no desenho.

### 3.3 A assinatura grossa, a memória e a escolha

- **A assinatura** (`Assinaturas.de(genoma)`, e o `Genomas.assinatura(semente)` do contrato da V0): os 9 eixos que se distinguem de longe
  e no escuro, 6 bits cada num `long` (a versão 2 no byte de cima): o plano (3), a faixa de braços (2-3, 4-5, 6-7, 8-9), a de tamanho (5), a
  cabeça (a forma e o giro: 21), o lado (4), a quebra (onde, quanto e para onde: 28), o andar (4), o temperamento (5) e a faixa da voz (4).
  **O produto: 11.289.600 classes.** A distância (`Assinaturas.distancia`) é quantos eixos diferem.
- **A memória** (`Assinaturas.Memoria`): as assinaturas que o jogador viu, na ordem, sem repetir; 8 bytes cada (o `paraLongs()` e o
  `deLongs()` para o `putLongArray` do `EstadoDaNoite`); as últimas 24 contam na distância.
- **A escolha** (`Assinaturas.escolher(base, noite, memoria, contexto)`): as candidatas saem da `base` (a semente da noite), uma a uma;
  fica a 1ª que passa em tudo: (1) a silenciosa nunca nas noites 1 e 2; (2) nunca o temperamento da última vista; (3) nunca uma assinatura
  já vista; (4) o peso da noite (3.4); (5) o contexto da V5; (6) ≥ 3 eixos de diferença de cada uma das últimas 24. As 3 primeiras nunca
  relaxam; se nenhuma das 2.048 candidatas passa em tudo, fica a melhor com a folga dita (`Escolha.folga()`: a distância, a noite ou o
  contexto). **Os filtros do contexto:** `Assinaturas.ESCALA` (a que escala), `CAVA` (a que cava), `SEM_GIGANTES` e `pegadaAte(blocos)`.
- **A conta do aniversário** (a chance de o jogador ver alguma repetida entre K criaturas, sem a memória: 1 − e^(−K(K−1)/2N), com o N
  efetivo medido em 3.9: ~2 milhões; 22% entre 1.000 vistas). **Com a memória, 0** até o espaço acabar (medido: 0 em 100.000 nascimentos).

### 3.4 O crescer pelas noites (Q14)

As noites tardias trazem as maiores e mais complexas ("crescer e se expandir", `:50-51`). **A complexidade** de um genoma (de 0 a 1) é a
média do tamanho, da massa (a grossura e os tumores), do número de braços e da idade. **O peso da noite** (`Assinaturas.pesoDaNoite`) é a
chance de a candidata ser aceita: e^(β·c) com β < 0 (a noite 1: β = −4) e e^(β·(c − 1)) com β > 0 (da noite 30 em diante: β = +4),
passando pelo neutro na ~15 (a amostragem por rejeição). Nunca 0: nenhum traço some, nenhum fica em 100% (o medido em 3.9).

### 3.5 A volta mudada (as marcas, o formato 2)

O dono: "ela volta a te perseguir" (`:41`) e "nunca [...] a mesma criatura duas vezes" (`:53-55`): ela volta a MESMA na mesma noite, mas
mudada. O `COMPOUND_TAG` sincronizado (`CriaturaDoVirus.volta()`):

| a chave | o que é |
|---|---|
| `formato` | 2 (o 1 da V0 só tinha as voltas e se lê igual: o que falta é zero) |
| `voltas` | os atordoamentos que acabaram |
| `membros` | 12 bytes, um por encaixe (a ordem do `Genoma.ENCAIXES`): 0 como o genoma, 1 toco, 2 broto, 3 toco novo |
| `cresce` | 12 bytes, de 0 a 100: o quanto o broto do encaixe cresceu |
| `crosta` | de 0 a 100, o quanto do corpo virou crosta seca |
| `queimas`, `grandes` | quantas vezes o fogo e o dano grande a atordoaram |

**As regras** (a V4 aplica): `Marcas.aoAtordoar(volta, genoma, causa)` no começo do atordoado: o FOGO seca a crosta (+20 a 40, o teto
100); o dano GRANDE tira um braço inteiro (vira toco novo; nunca o último inteiro); o ACUMULADO e o SOL não marcam. `Marcas.aoLevantar(volta,
genoma)` no LEVANTOU (no lugar do `maisUmaVolta` da V0): +1 volta, o toco novo vira toco, e UM crescimento, na ordem: o toco de antes vira
broto (15 a 30%); senão um broto que volta cresce +20 a 40 (no 100, o braço voltou inteiro); senão um broto do genoma cresce; senão nasce um
broto num encaixe livre. **Cada escolha sai da semente e das contagens** (nada do `RandomSource`): o cliente e o `EstadoDaNoite` têm a mesma
volta; toda mudança devolve uma cópia nova. Nenhum bit novo nas `Marcas` (o `1 << 6` segue livre).

### 3.6 O fenótipo (o contrato com o pacote 2)

`Fenotipo.de(genoma, volta)` é DADO (conta pura); quem desenha é o `AplicaFenotipo` do pacote 2. **As convenções** (as do `ModelPart`,
conferidas no código do 1.20.1): x para a esquerda da criatura, y para BAIXO, z para trás, em px do modelo; os graus somam ao `xRot`, `yRot`
e `zRot`; com o osso em pé, o `xRot` positivo leva os filhos para a frente e o `zRot` positivo para a esquerda; com o braço pendurado, o
`xRot` positivo o leva para trás e o `zRot` positivo para a direita. **⚑ A escala de um osso passa aos filhos** (o
`ModelPart.translateAndRotate` escala o PoseStack antes de desenhar os filhos, `ModelPart.java` l. 150-159): por isso o fenótipo NUNCA pede a
escala do osso; a grossura e o comprimento vêm como a escala dos CUBOS do osso (em volta do pivô, na montagem da árvore do indivíduo) e
como px. O lugar de uma parte: `aoLongo` de 0 (o pivô) a 1 (a ponta) e `emVolta` de 0 a 1 (0 a frente, 0,25 a esquerda, 0,5 trás, 0,75
a direita).

- **`ossos()`** (o nome → `Ajuste`: o visível, o "sem cubos" do `skipDraw`, os graus, a escala dos cubos, os px no pivô): o tronco (a massa
  nos cubos; a quebra e a torção), as pernas (escondidas na aranha e na arrastada), o pescoço (o lugar da cabeça pelo giro do pescoço; o
  comprimento pelos cubos e pelos pivôs dos filhos; o de 0 segmentos sem cubos), a cabeça (o giro no `zRot`), a mandíbula (o ângulo da
  pendurada; escondida nas outras bocas) e o `broto_1` do trailer (escondido: os brotos são do genoma).
- **`bracos()`**, TODOS: o encaixe, a âncora, o apoio, o estado da volta (inteiro, toco, broto), os segmentos (`braco_<encaixe>_<n>`, o
  comprimento e a grossura em px, os graus de base: o 1º com a direção do encaixe e a abertura, os outros o zigue-zague das juntas) e a mão
  (`mao_<encaixe>`, os dedos, o comprimento dos dedos, o leque, a unha). `doTrailer` verdadeiro: a cadeia do trailer serve (o encaixe é do
  trailer, os segmentos são os dele, o braço está inteiro); falso: a cadeia do trailer SAI da árvore do indivíduo e a família `bracos` monta
  outra com os MESMOS nomes (a V3 acha os ossos pelo nome). `semBraco()`: os encaixes do trailer sem braço (o `braco_<encaixe>_1` escondido).
- **`partes()`** (o nome único, a família, a peça, a âncora, o lugar, o tamanho em px, o giro): os `tumor_<n>`, as `vertebra_<n>`, os
  `espinho_<n>` e as `costela_<n>_e/_d` (a espinha), a `cabeca_2` (a atrofiada), a `mandibula_partida_e/_d` e a `boca_vertical`, os
  `broto_<encaixe>` (o do genoma, o que nasceu na volta e o do braço que volta), os `toco_<encaixe>`, as `crosta_<k>` (a placa k sempre no
  mesmo lugar: a crosta de 100 dá 10), o `vestigio` e a `massa_arrastada`. As famílias: `Fenotipo.FAMILIAS` (os arquivos
  `lab/criaturas/partes_<família>.py` do pacote 2).
- **A pele:** a textura, o preto e a umidade (já com a crosta: a crosta seca).

**A forma dá só os caroços:** a `forma_a` esconde o `braco_c_e_1`; o fenótipo manda nele (visível ou não depois da forma).

### 3.7 Os contratos com as outras frentes

| a frente | o que a V2 deixa | os nomes |
|---|---|---|
| o pacote 2 da V2 (as partes, o `AplicaFenotipo`, as pranchas) | o fenótipo (3.6); as famílias e os nomes das peças | `Fenotipo.de(genoma, volta)`; `Fenotipo.FAMILIAS`; `semBraco()`; a ordem por quadro da V1 (o resetPose, a forma, a pose da V3, o fenótipo) é a proposta: os ângulos de base podem ir no PartPose da árvore do indivíduo (o cache por semente e volta) |
| a V1 (o modelo) | a forma e a escala, como antes | `letraDaForma()`, `escala()` (de 0,70 a 1,40 agora) |
| a V3 (as ações) | os apoios e o ritmo; o giro e a quebra | `Genoma.passo()` (a ordem dos apoios: as pernas primeiro e depois os braços de apoio, na ordem dos encaixes; o `manco`), `Fenotipo.Braco.apoio()`; o giro da cabeça e a quebra do tronco são do genoma: as poses da V3 não trazem o giro fixo do trailer (100, 125, 150, 160) nem a quebra (o `tronco_b` 38, 28, 24), ou o descontam |
| a V4 (a caça e o abrigo) | as marcas da volta; os temperamentos; o "escala" | `Marcas.aoAtordoar(volta, genoma, Marcas.Causa)` no pedir do atordoado (o ACUMULADO, o GRANDE, o FOGO, o SOL); `Marcas.aoLevantar(volta, genoma)` no LEVANTOU, no lugar do `maisUmaVolta`; `genoma().temperamento()`; `escalador()`, `cavadora()`; `Genomas.Q26_TEMPERAMENTOS` |
| a V5 (o diretor) | a escolha da semente com a memória, a noite e o contexto | `Assinaturas.escolher(base, noite, memoria, contexto)` ANTES do `addFreshEntity`; `memoria.viu(assinatura)` quando o jogador a vê; `Memoria.paraLongs()`/`deLongs()` no `EstadoDaNoite`; os filtros `ESCALA`, `CAVA`, `SEM_GIGANTES`, `pegadaAte(x)`; ⚑ a caixa maior passa a 0,99 × 1,75 rastejando (o `CAIXA_MAIOR` do diretor era 0,99 × 1,375; desde 22/11/2026, 0,89 × 1,75, pelas constantes do genoma: a 1.2): o lugar de nascer se confere pela caixa do genoma escolhido (`largura()`, `altura(false)`) |
| a V6 (o som) | a voz | `genoma().voz()`: a `faixa` (os estalos, a respiração, o gemido, a áspera), o `tom` (0,75 a 1,25), o `ritmo`, o `passo` (molhado, seco, estalado), o `timbreDaFamilia` (70%) e o `alarme` (0 a 15, o só dela); a silenciosa é o `temperamento` |
| o `/dd criatura` (a V0, o dev) | a assinatura em palavras | `Assinaturas.texto(assinatura)` |

### 3.8 As perguntas ao dono (o padrão do plano, trocável numa linha)

As constantes do `Genomas`: `Q14_VOLTA_MUDADA` e `Q14_CRESCER_PELAS_NOITES` (sim); `Q26_TEMPERAMENTOS` (sim; desligado, o sorteio fica e a
V4 e a V6 os ignoram); `Q27_TIMBRE_COMO_CHANCE` (sim; desligado, todas têm o timbre da família); `Q30_PLANOS` e `Q30_CABECAS_RARAS` (sim;
desligados, só o plano do trailer e sempre uma cabeça); `Q31_VESTIGIO` (sim, raro). A resposta "não" muda o medidor: as faixas da lista
dessas linhas.

### 3.9 O que o medido mostrou (20/11/2026, o `:criaturas:test` na vaga leve: 47 testes verdes, 8 classes)

| a prova | o medido |
|---|---|
| os traços em 10.000 genomas (cada um contra o mínimo e o teto da lista) | **todos dentro**; o maior traço comum, o braço no ombro (`a_e`, `a_d`), em 70,0%; nenhum em 0% nem em 100% (a tabela inteira na lista, a coluna "o medido") |
| o timbre da família | **70,2%** (o pedido: 60 a 80) |
| os temperamentos | a que espreita 23,8%, a corredora 25,0%, a paciente 22,3%, a barulhenta 21,0%, **a silenciosa 7,9%** (o pedido: cada um de 5 a 35; a silenciosa de 5 a 10) |
| os raros | a gigante 4,7%; duas cabeças 3,1%, nenhuma 2,8%; o vestígio 3,7% (a bota 1,4, o capacete 1,5, a alça 0,8) |
| as classes grossas | o produto **11.289.600**; o efetivo pelos pesos (1/Σp², pela colisão de 2.000.000 genomas) **1.996.045**; 1.403.000 classes vistas nos 2 milhões; a mais comum 19 vezes (0,00095%) |
| a conta do aniversário, sem a memória (a chance de ver alguma repetida entre K) | K = 30: 0,02%; K = 100: 0,25%; K = 300: 2,2%; K = 1.000: 22%; K = 3.000: 89% |
| **a memória** (100.000 nascimentos de um jogador só, a noite subindo 1 a cada 10) | **0 assinaturas repetidas**; 0 temperamentos repetidos em seguida; 0 silenciosas nas noites 1 e 2; 0 abaixo de 3 eixos das últimas 24; nenhuma folga; 9,2 candidatas por nascimento em média, 117 no máximo |
| a distância entre duas criaturas ao acaso | 3 eixos 0,3%; 4: 3,2%; 5: 9,3%; 6: 22,6%; 7: 31,6%; 8: 24,8%; 9: 8,4% |
| os filtros do contexto (1.000 escolhas cada, a noite 10, com a memória) | a que escala, a que cava, sem as gigantes, a pegada até 1,5: 1.000 de 1.000 sem folga; o contexto impossível devolve a folga dita |
| a pegada e o alcance | a pegada de 0,63 a 3,81 blocos (até 1,5: 8,5%); o alcance de 0,70 a 2,49 blocos |
| a volta mudada (5.000 criaturas × 8 atordoamentos, as causas ao acaso) | **99,98% das voltas mudam o que se vê** (39.993 de 40.000); a mesma sequência dá a mesma volta; o toco vira broto na volta seguinte e o braço volta inteiro; o dano grande nunca tira o último braço inteiro; a crosta de 100 dá 10 placas, cada uma no mesmo lugar |
| o fenótipo em 10.000 | os nomes únicos, os números finitos, a escala dos cubos > 0; as famílias: os tumores 85,2%, a espinha 84,7%, a 2ª cabeça 3,1%, as bocas 37,0%, os brotos 71,5%, o vestígio 3,8%, a massa da arrastada 16,1%; as pernas escondidas 37,5%; o pescoço escondido 2,9%; a mandíbula escondida 54,1%; o tronco reto 8,0%; **o braço que a família monta 99,4%** (a cadeia do trailer só serve quando o encaixe e as juntas são os dele) |

**O crescer pelas noites** (20.000 escolhas por noite, a memória vazia; as faixas do tamanho, dos braços, da massa e dos tumores em %):

| a noite | o tamanho | os braços | os tumores | as gigantes | o tamanho por faixa | os braços por faixa (2-3, 4-5, 6-7, 8-9) | a silenciosa | as candidatas |
|---|---|---|---|---|---|---|---|---|
| 1 | 0,958 | 4,77 | 4,18 | 2,0% | 23,2 / 27,3 / 33,2 / 14,3 / 2,0 | 31,2 / 31,6 / 27,4 / 9,8 | 0% | 5,6 |
| 2 | 0,962 | 4,79 | 4,22 | 2,0% | 22,1 / 27,4 / 33,4 / 15,1 / 2,0 | 31,5 / 30,7 / 27,6 / 10,2 | 0% | 5,0 |
| 3 | 0,968 | 4,82 | 4,29 | 2,2% | 20,6 / 27,3 / 34,0 / 15,9 / 2,2 | 30,6 / 31,3 / 27,8 / 10,3 | 7,7% | 4,2 |
| 5 | 0,974 | 4,93 | 4,33 | 2,4% | 19,8 / 25,9 / 35,2 / 16,6 / 2,4 | 29,0 / 30,7 / 28,8 / 11,5 | 8,0% | 3,4 |
| 10 | 0,996 | 5,15 | 4,66 | 3,4% | 15,8 / 23,8 / 36,5 / 20,6 / 3,4 | 24,8 / 30,1 / 31,2 / 13,9 | 8,2% | 1,9 |
| 15 | 1,016 | 5,37 | 4,95 | 4,4% | 12,8 / 21,8 / 36,7 / 24,3 / 4,4 | 21,4 / 29,1 / 33,1 / 16,5 | 8,1% | 1,1 |
| 20 | 1,036 | 5,60 | 5,16 | 5,6% | 10,5 / 18,7 / 36,8 / 28,5 / 5,6 | 18,2 / 27,1 / 35,1 / 19,6 | 8,4% | 1,9 |
| 30 | 1,075 | 6,03 | 5,76 | 8,8% | 6,3 / 13,7 / 35,2 / 36,1 / 8,8 | 12,5 / 24,3 / 36,6 / 26,6 | 8,3% | 6,9 |
| 50 | 1,077 | 6,05 | 5,76 | 9,2% | 5,9 / 13,6 / 35,4 / 35,9 / 9,2 | 12,4 / 24,1 / 36,9 / 26,6 | 8,1% | 7,0 |

Nenhuma faixa em 0% ou 100% em noite nenhuma; da noite 30 em diante, o mesmo peso (a N50 igual à N30, dentro do ruído).

### 3.10 O que ainda não está aqui

- **O pacote 2 da V2:** as famílias de partes no lab (`lab/criaturas/partes_*.py`, uma por família de `Fenotipo.FAMILIAS`, no formato 1 da ⚑ Feito (20/11/2026): a 3.11 a 3.17.
  biblioteca), o `AplicaFenotipo` (no cliente), a medida da pegada e do alcance no desenho, as pranchas (a de silhuetas de 100 sementes; a das
  condições reais, SEM a visão noturna, no brilho 0,5, que aprova a V2; a de 48 com a visão noturna só para a forma) e o FPS da vitrine.
- **O uso pela V4 e pela V5** (as famílias delas): o `aoAtordoar`/`aoLevantar` no lugar do `maisUmaVolta`; o `escolher` com a memória no
  `EstadoDaNoite`; a caixa maior do diretor.
- **O `/dd criatura`** (o dev da V0) mostra a assinatura como número; o `Assinaturas.texto` a dá em palavras (a troca é uma linha da família
  dev-v0).

### 3.11 O pacote 2: as partes, a árvore do fenótipo e a pose de partida (20/11/2026)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V2.md` (o pacote 2); a lista: `lista-v2.md`, de V2.52 em diante; o ramo `alpha-v2p2`. O
dono: "as formas mais bizarras, mais grotescas, e que não exista um padrão na modelagem 3D" (`docs/design/03-alpha-jogavel.md:52-53`). Tudo
além das palavras do dono é PROPOSTA (as peças, as chances, o orçamento, a pose de partida).

| a peça | o arquivo | o que faz |
|---|---|---|
| as famílias no lab | `lab/criaturas/partes_<família>.py` (as 10 de `Fenotipo.FAMILIAS`) e `partes_base.py` (o formato 1, a UV, o gerador) | cada família devolve as peças dela; o gerador escreve um `.bbmodel` por peça e confere o mod |
| as peças no mod | `assets/devilsden_criaturas/models/criatura/<peça>_v<k>.bbmodel` (63, ao lado do `corpo_trailer`) | a biblioteca lê todas no recarregar dos recursos (64 peças) |
| a árvore do fenótipo | `corpo/MontagemDoFenotipo` (`montar`, `editar`, `orcamento`, `variante`) | o fenótipo na árvore do indivíduo pelo rascunho da V1, uma vez por árvore |
| a pose de partida | `corpo/MontagemDoFenotipo` (`postura`, `jeito`, `desconto`, a conta do `ModelPart` em double) | conta pura: o corpo posto → o que somar em cada parte |
| o quadro | `client/AplicaFenotipo` | a pose da biblioteca com o desconto e a pose de partida, guardadas por árvore e por pose |
| os testes | `PartesDaCriaturaTest` (o mod) e `lab/criaturas/partes_test.py` (o lab) | a biblioteca contra a tabela, os fenótipos montados, o orçamento, as variantes, a pose assentada; o despejo da prancha |
| as pranchas | `lab/criaturas/partes_prancha.py` | a de silhuetas (100, fora do jogo) e a conta da semelhança; as das fotos do jogo |
| os roteiros | `mods/dev/roteiros/alpha-v2.txt` (as condições reais e a vitrine de 48) e `alpha-v2-custo.txt` (o custo) | as rodadas no mundo `teste_alpha_v2` |

Os sais: `0xA1FA_0280L` a `0xA1FA_0284L` (a variante, o esticão, o braço, a postura, os nós).

### 3.12 As famílias de partes (o lab)

Cada peça é UM grupo de cima com o pivô na BASE (o ponto da superfície do osso) e cresce para +Y do Blockbench, que o `grausParaNormal` põe na
normal de fora; as do braço PENDEM (o −Y), como o braço pendurado do fenótipo. Toda variante de uma base tem a MESMA maior medida (o
`tamanho` do fenótipo é ela: a instância é o tamanho ÷ a medida) e o MESMO número de cubos (o orçamento conta pela base); o nome do cubo que
começa com `fino` ou `detalhe` escolhe o nível de detalhe (os dentes, os nós das juntas, as garras). A UV de cada peça fica na faixa de baixo
da pele (as linhas 88 a 128), com a folga de 1,3 (a pele é ruído: duas peças podem ler o mesmo pedaço).

| a família | as peças (as variantes) | os cubos | a maior medida |
|---|---|---|---|
| tumores | `tumor_0` o cacho, `tumor_1` o saco, `tumor_2` a placa, `tumor_3` as uvas (3 variantes cada) | 2 | 6 px |
| espinha | `vertebra` (o calombo, o alongado, o achatado), `espinho` (o reto, o torto, o de ponta em gancho), `costela` (a curva para a frente, para trás, a quebrada) | 1, 2, 2 | 2,5; 4,8; 5 px |
| cabecas | `cabeca_atrofiada` (o crânio com a mandíbula caída, a derretida em dois lobos, a de focinho com os dentes) | 3 | 4,5 px |
| bocas | `mandibula_partida_e`/`_d` (a reta, a com o gancho; a direita é o espelho), `boca_vertical` (a fechada, a escancarada, a torta) | 2, 3 | 3,5; 6 px |
| brotos | `broto` (o talo que entorta, o enrolado, o bifurcado, o de bulbo) | 2 | 7 px |
| tocos | `toco` (o rasgado com a ponta do osso, o achatado com a aba de pele, o fechado) | 2 | 6 px |
| crosta | `placa_0` a larga, `placa_1` a estreita e alta, `placa_2` a quadrada (2 variantes cada) | 1 | 5 px |
| vestigios | `bota`, `capacete`, `alca` (2 variantes cada: a tombada, a amassada, a arrebentada) | 3 | 5; 5; 6 px |
| massas | `massa_arrastada` (a cauda de gomos, a bolsa caída, a torta) | 3 | 12,2 px |
| bracos | `no` (o calombo, o nó duplo, o anel), `espora` (2), `palma` (a chata, a em concha, a ossuda), `garra` (a reta, a em gancho) | 1, 1, 2, 1 | 2; 2; 2,6; 1,4 px (na grossura 1) |

```
python lab/criaturas/partes_base.py             # escreve as 63 peças no mod e diz as contas
python lab/criaturas/partes_base.py --conferir  # as peças do mod estão em dia com o lab?
python lab/criaturas/partes_base.py --lista     # as peças, a família, os cubos e a maior medida
python -m pytest lab/criaturas -q -p no:cacheprovider     # os 21 testes do lab (os 17 do corpo e os 4 das peças)
```

### 3.13 A árvore do fenótipo e o orçamento do desenho

1. Os AJUSTES dos ossos do trailer (o `Fenotipo.Ajuste` campo a campo).
2. Os encaixes do trailer sem braço saem. O braço que a cadeia do trailer serve fica (o `c_e` que a forma A escondeu aparece). O outro sai, e a
   família `bracos` monta um com os MESMOS nomes (`braco_<encaixe>_<n>`, `mao_<encaixe>`): cada segmento é uma CAIXA do comprimento e da
   grossura do gene; o NÓ da junta em parte das criaturas; a ESPORA, rara; a PALMA da criatura (uma das 3, na grossura da mão); os DEDOS (caixas
   FINO, em leque ou não, curvados); as GARRAS nas mãos com unha. O braço da nuca de uma criatura SEM CABEÇA (o pescoço escondido levaria o braço
   junto) sai do alto das costas (o `tronco_b`).
3. As PARTES das famílias: a variante pela semente e pelo nome da parte (na espinha e na crosta, o ESTILO da criatura, e 20% das partes fogem
   dele: as vértebras de uma são do mesmo jeito, as de outra, de outro); a escala do `tamanho`; o ESTICÃO de 0,8 a 1,25 em cada eixo (0,9 a 1,1 na
   espinha e na crosta); de pé na normal, girada em volta dela pelo `giro` do fenótipo.

**O orçamento do desenho de perto.**

O teto medido da V1 (2.11): ~4.800 vértices por passada no nível 0, **200 caixas**. A conta (`MontagemDoFenotipo.orcamento`, a mesma da
montagem) soma o corpo do trailer da forma (58, 65 e 66 caixas sem os braços e sem o broto do trailer; menos as pernas da aranha e da
arrastada, o pescoço da sem cabeça e a mandíbula escondida), os braços do trailer que ficam (9 a 15 cada), os da família (os segmentos, a palma e
os dedos) e as partes (os cubos da base). Se passa de 200, corta nesta ordem até caber: os espinhos (do último), as placas da crosta além de 4,
os tumores menores além de 4, as costelas, uma vértebra sim e uma não, e por fim os dedos (um a menos por mão, em volta, nunca menos que 2).
Com a sobra, os ENFEITES: as garras (a mão inteira ou nada), os nós e as esporas. A conta é por cima do desenho (as faces cortadas não
entram): o teste confere que ela nunca fica abaixo do desenhado.

### 3.14 A pose de partida (`MontagemDoFenotipo.postura`, no quadro pelo `AplicaFenotipo`)

Até a V3 posar, a criatura fica parada numa pose de partida que mostra o fenótipo:
- **a pose da biblioteca** (a de rastejar, ou a de pé com a marca `DE_PE`) aplicada pelo `AplicaFenotipo` (e tirada do passo 4 com o
  `pose(null)`), **com o DESCONTO** (o `desconto`): a rotação que ela soma no `tronco_b` (a quebra do trailer) e o giro em z da `cabeca` saem,
  porque o fenótipo já pôs a quebra e o giro do genoma no PartPose (o ⚑ da 2.7);
- **os braços do fenótipo num JEITO cada** (o `jeito`, pela semente e pelo encaixe): o de apoio é a **PERNA**, que alcança o chão pelo FABRIK a
  partir do joelho erguido (a mão deitada no chão, para fora; o rumo pelo encaixe: os ombros para a frente, o quadril para trás); os outros:
  **ERGUIDO** (40%: para fora e para cima, de 30 a 65°, e curvado por cima como uma garra, no máximo 150° no braço inteiro), **PARA A FRENTE** (25%; o do quadril vira CAÍDO), **CAÍDO** (20%: arrasta
  para trás, a ponta no chão) e **ENCOLHIDO** (15%: dobrado em Z junto do corpo); de pé, o apoio PENDE. A conta é sobre o corpo POSTO (o
  `ModelPart` lido depois da pose: o mesmo que o jogo desenha), na ordem Z, Y, X do jogo; cada segmento aponta o pivô do próximo para a junta
  seguinte;
- **os ESTILOS DA PERNA, por criatura** (desde o veredito da rodada 1, 3.16; `estiloDaCriatura`, `estiloDaPerna`): a ALTA (a aranha: o joelho
  de 35 a 60°, o alcance de 0,75 a 0,85 do braço; 35%), a BAIXA (o rastejo esparramado: o joelho de 0 a 12°, 0,92 a 0,98; 30%), a DOBRADA
  (agachada: o joelho de 55 a 80°, as pernas recolhidas, 0,45 a 0,6; 20%) e a TORTA (cada perna de um jeito; 15%);
- **o corpo assenta no chão**: nada enterrado (o ponto mais baixo do corpo sobe ao chão), a arrastada e a sem pernas de pé descem até ele, e,
  com os braços postos, a criatura de pernas desce até a mais curta tocar o chão.

A conta roda UMA vez por árvore e por pose (o `AplicaFenotipo` a guarda num mapa fraco pela árvore); o quadro só soma os números.

**Os contratos do pacote 2.**

| a frente | o que a V2-p2 deixa | os nomes |
|---|---|---|
| a V3 (o animador) | os nomes dos ossos de sempre (os braços da família com os nomes do trailer); a pose de partida DESLIGÁVEL; os jeitos como dado | `AplicaFenotipo.posaAPartida(false)` quando o animador posar a criatura inteira (sem isso, a pose de partida soma por baixo do que ele fizer); `MontagemDoFenotipo.jeito(semente, braco, dePe)`; `MontagemDoFenotipo.postura(...)` (a conta pura, se a V3 quiser partir dela); `MontagemDoFenotipo.desconto(parte, rotacao)` |
| a V4 e a V5 (a caixa, o lugar de nascer) | a largura do desenho medida contra a `Genoma.pegada()` | a 3.15 |
| a V1 (o desenho) | o teto de 200 caixas respeitado; nenhuma peça nova recusada | `MontagemDoFenotipo.ORCAMENTO`, `CUBOS`, `MEDIDAS`, `VARIANTES` |

**As perguntas Q30 e Q31 (o padrão do plano).**

A Q30: o plano do trailer, a aranha e a arrastada já (os três montam e posam), e as cabeças raras (a 2ª cabeça, a atrofiada, em ~3%; a sem
cabeça, com o braço da nuca nas costas); a erguida, a emendada e a pilha ficam para depois (não há peça nem plano delas). A Q31: os restos do
hospedeiro raros (a bota, o capacete e a alça, ~4%).

**Como rodar.**

```
gradlew.bat :criaturas:test --tests com.devilsden.criaturas.PartesDaCriaturaTest          # na vaga leve
set DD_PRANCHA=C:\Users\pedro\.devilsden-build\previas\criaturas\v2p2   (e o mesmo teste)   # o despejo das 100 árvores postas
python lab/criaturas/partes_prancha.py C:\Users\pedro\.devilsden-build\previas\criaturas\v2p2       # a prancha de silhuetas e a semelhança
bash rodada_em.sh <worktree> <pasta> alpha-v2                                              # as condições reais e a vitrine de 48
python lab/criaturas/partes_prancha.py --fotos <pasta>\run\screenshots                       # as pranchas das fotos
bash maquina_sozinha.sh V2-p2 bash rodada_em.sh <worktree> <pasta> alpha-v2-custo            # o custo (o devilsden_medir_criaturas na run)
```

### 3.15 O que o medido mostrou (o pacote 2, 20/11/2026)

| a prova | o medido |
|---|---|
| os testes sem o jogo (o `:criaturas:test` na vaga leve: o `PartesDaCriaturaTest`, o `MontagemDoFenotipoTest` e o `MontagemTest`) | verdes; os 21 testes do lab (os 17 do corpo e os 4 das peças) |
| a biblioteca | 64 peças (o corpo e as 63 das famílias), 24 bases: a maior medida, as variantes e os cubos batem com a tabela da montagem |
| 4.000 fenótipos montados com as peças (a volta mudada em 1 de cada 4) | nenhuma recusa, nenhum nome repetido, todo segmento e toda mão na árvore; toda parte na árvore ou cortada pelo orçamento |
| o tamanho das árvores | os cubos: a mediana 170, o p95 217, o máximo 235; as caixas no nível 0: 155 / 200 / 200; no 1: 112 / 144 / 164; no 2: 64 / 87 / 112; os vértices de uma passada no nível 0: 3.656 / 4.720 / 4.760 (**0 acima de 4.800**); a memória pela conta: 276 / 357 / 397 KB (o teto de 64 árvores: ~23 MB no p95). A V1 com as caixas no lugar das peças: 2.956 / 3.944 / 4.792 vértices |
| o orçamento | 82 de 4.000 criaturas cortadas (2,1%); a conta nunca abaixo do desenho; os enfeites que couberam: 6.928 mãos com garra, 17.470 nós e 4.334 esporas |
| a primeira medida, SEM o orçamento e com as peças de 2 a 10 cubos (o 1º teste, 11:15) | os vértices 4.312 / 6.428 / 9.864, 35% acima de 4.800: as peças foram enxugadas (1 a 3 cubos, o mesmo número em toda variante de uma base) e o orçamento entrou |
| as variantes (entre as criaturas que têm a base) | de 27,7% a 57,7%, todas saem; na espinha e na crosta, o estilo da criatura (antes do estilo, cada variante da costela aparecia em ~91% das criaturas que tinham costela: todas misturadas em todas) |
| a pose de partida (1.500) | 0 enterradas, 0 flutuando (o ponto mais baixo a ±0,15 px do chão); dos 7.288 braços inteiros: PERNA 72,5%, ERGUIDO 11,3%, PARA A FRENTE 6,8%, CAÍDO 5,4%, ENCOLHIDO 4,0% (o apoio é do genoma: a aranha tem 6 a 8); a mão da perna acima do chão: a mediana 1,9 px, o p90 5,9 |
| a pegada no desenho | a largura rastejando de 1,33 / 2,32 / 3,70 m (o p5, a mediana, o p95); ÷ a `Genoma.pegada()`: 0,73 / 1,13 / 1,62 (a estimativa do pacote 1 acerta na média e erra até 60% numa criatura) |
| a prancha de silhuetas (100, fora do jogo: `C:\Users\pedro\.devilsden-build\previas\criaturas\prancha_v2p2_silhuetas.png`) | a semelhança de longe (o nível 2, de lado, 64 × 40): a IoU mediana 0,40, o p95 0,58, a maior 0,74; **0 de 4.950 pares acima de 0,8**; a altura de 0,86 a 4,54 m (a mais alta, uma gigante de 9 braços com as pernas de joelho alto), a largura de frente de 1,02 a 4,95 m. Os 12 pares mais parecidos lado a lado: `prancha_v2p2_pares.png`; as 63 peças: `prancha_v2p2_pecas.png` |
| os estilos da perna (1.500 criaturas, o teste das 12:34) | a alta 33,9%, a baixa 29,6%, a dobrada 20,3%, a torta 16,2%; 0 enterradas e 0 flutuando; a largura do desenho 1,34 / 2,43 / 4,02 m (÷ a pegada: 0,75 / 1,19 / 1,74); a prancha de silhuetas: a IoU mediana 0,393 (antes 0,403), o p95 0,566 (0,579), a maior 0,711 (0,736), 0 pares acima de 0,8; a altura de 0,86 a 4,68 m |
| **o FPS da vitrine de 48 com a MÁQUINA SOZINHA** (a rodada `alpha-v2-custo`, 20/11/2026 12:40 a 12:44, o `maquina_sozinha.sh V2-p2`; o `MedidorDoDesenho`, janelas de 10 s; de noite, sem a visão noturna; 854 × 480, sem a sincronia vertical e sem o teto de quadros; sem o Sodium e o Iris) | 0 criaturas: o quadro de 1,06 a 1,16 ms (~860 a 945 FPS). As 48 de meia distância (os níveis 0/1/2: 4/36/8): o quadro de 7,9 a 8,7 ms (~115 a 126 FPS), o desenho delas 6,35 a 6,89 ms (~0,14 ms cada), 135.532 vértices (~47 a 51 ns por vértice, o mesmo da V1). De perto (12/32/2): 9,2 a 10,0 ms (~100 a 109 FPS), o desenho 7,3 a 8,0 ms, 159.580 vértices. De longe (0/0/48): 6,1 a 6,2 ms (~162 FPS), o desenho 4,4 ms (~0,09 ms cada), 74.808 vértices. 0 de novo no fim: 1,06 a 1,21 ms (sem deriva). A vitrine é o caso de estresse (o diretor põe 1 a 3 caçando): a criatura de perto com as peças fica em ~0,25 ms, ≤ 5 de perto em ~1,3 ms |
| o braço ERGUIDO (a prancha, a 1ª versão) | subia em zigue-zague e virava um poste de até ~4 m: trocado pela garra curvada por cima (30 a 65° e a curva) |

### 3.16 As pranchas nas condições reais e o veredito da variedade (a rodada `alpha-v2`, 20/11/2026 12:12, o mundo `teste_alpha_v2`)

A rodada: "criando o mundo" 1; a biblioteca com 64 peças lidas, nenhuma recusada; as árvores no jogo batem com o teste (a 1ª: 200 caixas e
4.720 vértices no nível 0); a pose de partida calculada no 1º quadro de cada árvore; nenhuma exceção além das do Realms (a conta de teste).
As fotos (854 × 480, de noite, SEM a visão noturna, o brilho 0,5 pelo passo `brilho` do roteiro, no chão de areia queimada) e as pranchas,
fora do Git: `C:\Users\pedro\.devilsden-build\previas\criaturas\prancha_v2p2_reais_a.jpg` (os pares 1 a 6) e `_b.jpg` (7 a 12), cada par
a 8 blocos, a 24 e o de 24 ampliado 2×. Os pares: 6 dos de silhueta mais parecida na prancha do lab (o pior caso) e 6 ao acaso.

| a condição | o que se vê |
|---|---|
| pela lua (os pares 1 a 3) | a 8 blocos, duas sombras pretas contra o chão claro, com os membros fora do contorno; a 24, duas manchas pequenas: a diferença que fica é o tamanho e o contorno grosso (as pernas abertas contra o caroço) |
| pela tocha a 4 blocos (4 a 6) | o chão aceso e a criatura preta contra ele: a melhor leitura da forma (as pernas, a garra erguida, o corpo baixo) |
| queimando (7 a 9) | o fogo cobre a forma, e o golpe do fogo pinta a criatura de vermelho: lê-se "duas coisas pegando fogo", não a forma; ela some em ~5 s (a V4: foge, se enterra) |
| contra o céu (10 a 12) | a criatura some no céu: o preto dela é o preto da noite; só com o contraste puxado aparece o contorno a 8 blocos (`v2p2_ceu_contraste.jpg`). ⚑ O tablado do teste era de areia, que CAI (o bloco com gravidade): as criaturas ficaram num monte de 1 a 3 blocos, e o monte tapou as fotos fileira a fileira da vitrine de 48 (a rodada 2 troca para a rocha) |

**O veredito (os olhos, nas condições reais):** nenhum dos 12 pares lê igual a 8 blocos: o tamanho, a postura (a aranha de pernas altas, o
caroço agachado, a de garra erguida), os membros fora do contorno e a cabeça fora do eixo separam cada um. A 24 blocos, só o contorno grosso
e o tamanho ficam, e dois pares do pior caso (o 1, dois caroços; o 3, duas aranhas) leem como "o mesmo tipo" sem ser a mesma criatura. O
achado: a PERNA era 72% dos braços (o apoio é do genoma) e o joelho alto dava a muitas a cara de ARANHA; por isso entraram os ESTILOS DA PERNA
por criatura (a alta, a baixa esparramada, a dobrada agachada, a torta: `MontagemDoFenotipo.estiloDaCriatura`), que quebram esse contorno.
**A V2 se aprova pela prancha das condições reais**, com a ressalva: de noite, longe e contra o céu, a forma quase some (o escuro apaga a
variedade, como o risco do pedido previa); a luz da lua no contorno é do shader (a G1/G2).

**A rodada 2** (20/11/2026 12:33 a 12:38, os estilos da perna; as pranchas em `C:\Users\pedro\.devilsden-build\previas\criaturas\rodada2\`;
as fotos da rodada 1 guardadas em `...\arquivo-alpha\v2p2-fotos-rodada1\`, desde 22/11/2026): os mesmos 12 pares. O par 3, as duas aranhas da rodada 1, agora é
uma aranha alta contra uma esparramada e baixa; o par 1, os dois caroços, ganhou a postura (uma em pé nas pernas dobradas, a outra rastejando).
A vitrine de 48 fileira a fileira (a 14 blocos, com a visão noturna) e as 48 de cima: as formas variam fileira a fileira (`prancha_v2p2_vn48.jpg`).
Contra o céu, o tablado de rocha (7 blocos de fundo) tapou as criaturas vistas de baixo: o roteiro agora usa 3 de fundo (a linha de visada passa a
borda), não rodado de novo; o achado da rodada 1 (a criatura some contra o céu) fica. **O veredito fica: nenhum par lê igual a 8 blocos; a 24, o
contorno grosso e o tamanho separam os pares, e os estilos tiraram a "cara de aranha" que se repetia.**

### 3.17 O que ainda não está aqui

- **O céu de novo** com o tablado estreito (o roteiro `alpha-v2.txt` já está assim; gerado pelo `lab/criaturas/partes_roteiro.py` a partir do
  despejo do teste e dos pares).
- **A pose de partida é PROPOSTA até a V3:** o rastejar procedural da V3 desliga com `AplicaFenotipo.posaAPartida(false)`; a pose de pé (a marca
  `DE_PE`) não foi fotografada.
- **O que se mexe por quadro** (o broto que pulsa, a crosta que racha): o `AplicaFenotipo` só põe a pose; o resto fica para a V3.
- **A erguida, a emendada e a pilha** (a Q30, depois) e a textura própria dos vestígios (pretos como a pele, a Q31) não entram.
- **A UV das peças escaladas** é conferida no lab no tamanho do desenho × 1,3 (a pegada da caixa); a palma e o nó crescem com a grossura (até
  ~2,5 ×) e ficam no quadro pela folga, sem prova no jogo.
- **A largura do desenho** passa da `Genoma.pegada()` em até 60% (3.15): o lugar de nascer da V5 confere pela caixa, não pelo desenho.

## 4. O abrigo (a V4, pacote 2)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V4.md` (o pacote 2); a lista: `docs/design/estudos/alpha-jogavel/lista-v4-abrigo.md`. O dono:
"A fraqueza dela vai ser o fogo, calor e a luz do sol" ([[../design/03-alpha-jogavel]]); a Q12 (a) e a Q17 seguem o padrão do plano (a
fogueira apaga sozinha sem lenha; ela rói só o que o JOGADOR pôs, da 2ª noite). Tudo além das palavras do dono é PROPOSTA (os números, os
textos, os sons provisórios). A seção 3 é a variedade (a V2); a 5, a caça (a V4, pacote 1).

### 4.1 Onde mora cada peça

| a peça | o arquivo (em `mods/criaturas/src/main/java/.../criaturas/`) | a família |
|---|---|---|
| a navegação (a do chão ou a da aranha, pelo gene) | `navegacao/NavegacaoDaCriatura`, `NavegacaoDoChao`, `NavegacaoQueEscala` | V-n |
| o avaliador do caminho (o calor, a luz, o modo brecha) | `navegacao/AvaliadorDaCriatura`, `CustosDoCaminho`, `FontesDeCalor`, `MedidaDasBuscas` | V-n |
| as metas do abrigo e o estado | `goals/abrigo/MetasDoAbrigo`, `EstadoDoAbrigo`, `RoerOAbrigo`, `PlanoDaBrecha`, `TempoDeRoer`, `FugirDoCalor`, `SaidaDeEmergencia`, `TrapacasDoAbrigo`, `LugaresDeSair` | V-f |
| a marca do posto | `goals/abrigo/MarcaDoPosto`, `MarcasDoChunk`; o mixin `mixin/BlocoPostoMixin` | V-f |
| a fogueira que queima lenha | `goals/abrigo/Fogueiras`, `LenhaDaFogueira`; os mixins `mixin/FogueiraMixin` e `FogueiraDoBlocoMixin`; a tag `data/devilsden_criaturas/tags/items/lenha.json` | V-f |
| as luzes do jogador que apagam (desde 26/11/2026, a J4; a 4.15) | `goals/abrigo/LuzesQueApagam`, `RelogiosDoChunk`, `LuzInteira` (a condição de loot), `TesteDasLuzes` (o gancho do GameTest); o mixin `mixin/RelogioDaLuzMixin` (o `ServerLevel.tickBlock`) e o gancho no `BlocoPostoMixin`; os blocos `blocos/BlocosDasLuzes`, `TochaBaixa`, `TochaBaixaNaParede`, `TochaQueimada`, `TochaQueimadaNaParede`; a camada `client/CamadaDasLuzes`; as tabelas de loot do jogo em `data/minecraft/loot_tables/blocks/` (torch, soul_torch, lantern, soul_lantern, jack_o_lantern) e as dos blocos novos; o gerador `lab/gera_tochas.py`; o JUnit `LuzesQueApagamTest`; os GameTests `GameTestsTochas` (`j4_*`); o roteiro `ajuste-j4-tochas` | V-f |
| a folha encostada que não a segura (desde 22/11/2026, a 7ª e a 8ª onda) | o mixin `mixin/PortaAbertaMixin` (no `DoorBlock` e no `TrapDoorBlock`: a colisão vazia da folha ENCOSTADA, só para a `CriaturaDoVirus`, e o olhar pela forma do jogo) e o `navegacao/Folhas` (o lado da folha: encostada ou de través); a passagem aberta gerada das Ruínas pela marca `nucleo/AtravessaPassagemAberta`; a seção 4.5 | V-f e V-n |
| os ganchos do som e os avisos | `goals/abrigo/SonsDoAbrigo` (a V6 troca), `AvisosDoAbrigo` (a V5 ouve) | V-f |
| o som da silenciosa no abrigo (a V6, desde a 3ª onda da revisão) | `som/TocadorDoAbrigo`, `som/QuebraCalada`; o mixin `mixin/QuebraCaladaMixin` (o `@Inject` cancelável na cabeça do `ServerLevel.levelEvent`: só desvia o 2001 dentro da zona da silenciosa; o doc 23, V6.1 e V6.4) | V-som |
| a ponte com a entidade (a noite N, a pesada e o enterrar do pacote 1) | `goals/abrigo/PonteDaEntidade` | V-f |
| a sonda do caminho, sem efeito colateral (a seção 4.12) | `goals/abrigo/MetasDoAbrigo.sondar`; o mixin `mixin/EstadoDoCaminhoAcessor` (o estado do `PathNavigation`) e o getter do `mixin/AlvoDaAranhaAcessor` (o acessor é da V-e) | V-f |
| o `/dd criatura abrigo` (só com o mod de teste) | `goals/abrigo/ComandosDoAbrigo` | V-f |
| os GameTests | `mods/dev/.../gametest/GameTestsV4Abrigo.java` (38 testes desde 21/11/2026: 32 com criatura, cada um num lote próprio; 6 sem criatura: 4 num lote só deles, o `v4a_sem_criatura`, e 2 em lotes próprios, o `v4a_silenciosa_tabela` e o `v4a_silenciosa_pendurado_mudo`, que muda uma regra do jogo); `GameTestsV4Corrida.java` (as corridas e as portas, 34 testes desde a 9ª onda, 22/11/2026, cada um num lote próprio, `v4c_*`: a escaladora presa na parede e a presa que não fica pendurada pelo tampão, a seção 4.14; a fogueira e o cavar, a fogueira dentro perto dele, o passageiro que desarma o cavar, o alçapão aberto no piso e a luz da tocha perto da fogueira, a 4.6; a fogueira além dele e a além do destino, a 4.2; a porta e o alçapão abertos (cada largura do corpo num teste), o alçapão de través, a veneziana, a cabine da polícia, a porta posta longe dele e de cada lado, e o laço (a porta entre cercas e entre grades, o alçapão com a barreira), a 4.5; o ROER a cada estalo; o gancho do levantar) | dev-gt-v4-abrigo; a `GameTestsV4Corrida` à parte (a V4-p2) |
| o JUnit | `mods/criaturas/src/test/.../AbrigoTest.java`; `LinguasDasCriaturasTest.java` (as chaves do módulo inteiro nas duas línguas, desde 21/11/2026) | V-f |
| o roteiro | `mods/dev/roteiros/alpha-v4p2.txt`; `alpha-aa-v4p2e.txt` (o `/test runall GameTestsV4Corrida` no cliente) | — |

O `onInitialize` do mod chama o `MetasDoAbrigo.iniciar()` (uma linha no registro, a família V-d): o anexo da marca precisa existir ANTES do 1º
chunk lido do disco (o anexo de tipo desconhecido é jogado fora na leitura).

### 4.2 O caminho enxerga o calor e a luz

FATO: o jogo só marca o perigo do fogo no bloco vizinho (`WalkNodeEvaluator.java` l. 477-495), e a luz não entra no tipo do nó (o avaliador lê
uma região sem luz). O `AvaliadorDaCriatura` (estende o `WalkNodeEvaluator`, entregue pelo `createPathFinder` das duas navegações):
- **a fogueira ACESA fecha os nós a ≤ R blocos** (R de 4 a 6 por criatura, a semente com o sal `0xA1FA_0480`). O plano dizia "custo muito
  alto"; fechado, porque o jogador fica DENTRO do raio, e com custo todo caminho até ele passaria pelo raio. A fogueira em cujo raio ela já
  está fica de fora da busca (senão ela nem sairia), e a meta `FugirDoCalor` (prioridade 1) a tira de lá;
- **a luz de bloco ≥ 8 custa** 1,5 por nó (de 8 a 11) e 3 (de 12 a 15), lida do `Level` no fio do servidor: ela prefere o escuro, mas passa;
- **a lava, o magma e o fogo do chão: ela não pisa** (os custos da criatura: `LAVA` e `DAMAGE_FIRE` fechados) **e não há raio** (o
  `DANGER_FIRE`, o vizinho do fogo, custa 0): ela anda rente à lava;
- **as fontes** (`FontesDeCalor`): as entidades de bloco `CAMPFIRE` acesas dos chunks já carregados num cubo de ±12 em volta dela e do
  alvo, refeitas a cada 10 tiques (ler as entidades de bloco custa menos que o cubo de 13 do plano bloco a bloco), com UM centro do alvo
  em todas as chamadas: o jogador, quando ela tem alvo; o alvo do caminho, só sem ele (desde 21/11/2026, a seção 4.13); o destino de uma
  busca longe dela e do alvo (a pista da PROCURA, o recuo) tem o cubo dele varrido na busca, sem mudar o centro nem o relógio (a 2ª onda).
  A 1ª chamada sempre varre (desde 28/11/2026: antes, o "agora − `Long.MIN_VALUE`" estourava para negativo, e ela sem alvo e sem
  caminho, como a encenada parada no olhar, não sentia o raio da fogueira até a 1ª busca; o trem da junção 34, a J4).
  O cubo do ALVO é varrido sempre que ele passa de 4 blocos dela (Chebyshev: `MEIO_LADO - RAIO_MAX - 2`, 12 − 6 − 2: as contas que leem
  a lista olham até 8 blocos em volta dele, a fogueira que fecha o caminho perto dele e o lugar de sair do cavar); antes, só a ≥ 12, e com
  ele a 9 dela a fogueira 4 além dele ficava fora das duas listas (a 7ª onda, 22/11/2026; o GameTest `aFogueiraAlemDoJogadorFicaNaLista`).
  O destino só confia no cubo do alvo quando ele foi varrido, e o plano da brecha inclui o lugar dele (o `PlanoDaBrecha.planejar` chama o
  `incluirDestino`). Um cubo (o dela, o do alvo ou o de um destino já varrido) cobre o destino a até 4 blocos do centro: a folga do
  maior raio + 2, a mesma do cubo do alvo (a 8ª onda, 22/11/2026; antes, a folga do maior raio, 6: o destino a 5 ou 6 do centro dela
  ficava sem o cubo próprio, e a fogueira a 7 ou 8 além dele, fora da lista; o GameTest `aListaVeAFogueiraAlemDoDestino`);
- **a medida** (`MedidaDasBuscas`): os nós visitados e o tempo de cada busca; o teto é o do jogo, o seguir × 16 = 768 (a busca para em
  767: conferir o teto não pode falhar). A meta de 500 nós (PROPOSTA) vale em campo aberto, onde pode falhar (o GameTest
  `oCaminhoLongeEnxergaAFogueiraDoDestino`); o corredor fechado tem ~44 lugares e não tem meta.

### 4.3 A fogueira que queima lenha

FATO: a fogueira do jogo nunca apaga sozinha. Nas duas (a comum e a das almas): acesa pela 1ª vez, a lenha da receita dá de 3 a 6 min; o
clique com tora, tábua ou carvão (a tag `devilsden_criaturas:lenha`, a madeira morta da Terra junto) soma de 2 a 4 min até o teto de 12 a 15
min (o teto de cada fogueira sai da posição; cheia, recusa sem gastar), acesa ou apagada; acabou, apaga (o `LIT` falso, o chiado); acesa de
novo sem lenha, apaga no tique seguinte. A lenha mora no NBT da fogueira. Ela nunca apaga a fogueira nem a tocha: na parede, a célula que
segura a luz não se rói (a brecha sai pela coluna ao lado); no pilar que afunda, a base que segura a luz se rói, e a luz fica, presa no
bloco que desce (a 2ª decisão do integrador, 21/11/2026); a fogueira acesa no topo da coluna desce acesa, com a mesma lenha (o §4.5).
⚑ Desde 26/11/2026 (a J4), a tocha, a lanterna e a abóbora acesa postas pelo jogador também queimam e apagam (a 4.15).

### 4.4 A marca do posto

Um anexo de chunk (`devilsden_criaturas:postos`, a API de anexos da Fabric 0.92.12, experimental): {o bloco: [as posições]} que o JOGADOR pôs.
Grava no `BlockItem.place` (um `@WrapOperation` no `placeBlock`: as duas metades da porta e da cama), só com jogador; apaga no
`PlayerBlockBreakEvents.AFTER`; toda mudança chama o `setUnsaved(true)`. Vale só se o lugar ainda tem o bloco que o jogador pôs: a marca velha
(o pistão, a explosão, o bloco que caiu, o que mudou sozinho) some quando lida. O que não se marca não se rói (o erro a favor do jogador; os
casos na lista, C). O anexo só existe nos chunks em que o jogador pôs: nenhuma digital muda.

### 4.5 O roer, as portas e o vidro

Quando a caçada não tem caminho até onde ela ACHA que ele está (a ≤ 32 blocos), o `PlanoDaBrecha` faz um 2º caminho, só dela, com o
avaliador no MODO BRECHA: o que o jogador pôs e ela pode abrir vira passagem (`BlockPathTypes.BREACH`, que o chão do jogo nunca usa), com o
custo de 0,5 por segundo de roer (ela anda ~11 blocos para não roer um pedregulho de 22,5 s, e prefere a porta, o vidro, a parede mais
fina); a passagem só é tentada quando o vizinho do jeito do jogo não serve, e o degrau de 1 bloco posto continua sendo subido. A 1ª
passagem do caminho é a brecha. O buraco tampado tem um plano à parte (o tampão é chão para o caminho): o 1º bloco posto acima da cabeça
dele.

**O que ela sabe** (21/11/2026, a revisão independente): o abrigo, o cavar e a saída de emergência agem sobre o `MetasDoAbrigo.ondeEle`, só o
que ela percebe (a regra da caça, a `lista-v4p1.md`): na CACA com ele percebido agora (a vista, o faro), o lugar dele; na CACA sem
perceber (a memória), o último ponto conhecido; na PROCURA, a pista (o som, o diretor, o último visto). Até 21/11/2026 eles usavam o
`getTarget()`, que a perda não tira (o `Caca.perceber` só muda a fase): quem se trancava a até 32 blocos era achado e roído sem vista, som
nem faro. As flechas do alto seguem sobre o atirador (ferida, ela sente de onde veio), e o "fora da vista dele" é do jogador de verdade.

| a noite | a porta de madeira posta | o vidro posto | o resto posto | o gerado |
|---|---|---|---|---|
| N1 | só apanha (uma batida a cada 1 a 1,5 s) | só arranha | só arranha | nunca |
| N2 em diante | a FECHADA abre em 6 a 10 s, com o rangido, e fica aberta; a folha que JÁ ESTÁ ABERTA e de través é ROMPIDA no mesmo tempo (o bloco sai, com o som de romper, as duas metades da porta juntas, e as marcas do posto apagadas) | quebra em 1 a 2 s | pela dureza: < 1, 4 a 8 s; 1 a 2,5, 15 a 30 s; 2,5 a 10, 45 a 90 s; ≥ 10, nunca | nunca |

O vidro é o das tags da convenção, o do som de vidro do jogo (`SoundType.GLASS`) e o VIDRO da S0 (`SonsDosMateriais.tipo(Material.VIDRO)`,
outro objeto: o balcão, o box e as garrafas da decoração; desde 21/11/2026). Na N1 ela troca de lugar a cada 15 a 30 s. A noite pesada:
tudo 30% mais rápido (÷ 1,3). O que dá luz não se rói, e a célula que SEGURA uma luz também não (`TempoDeRoer.seguraLuz`: a tocha de
parede presa nela, a luz em pé em cima, a lanterna pendurada embaixo; ela nunca apaga nada). A rachadura é o `destroyBlockProgress` (os
dois lados, a 32 blocos); o estalo molhado a cada 1 s desde o 1º, a 16 blocos (o volume 1). Da silenciosa (a regra da V6, "só a menos
de 8 blocos"; desde 21/11/2026), a porta que ela abre e o bloco que ela rói também: o som da porta (nos BLOCOS, como o `setOpen`) e o
evento do bloco que quebra (o 2001: as partículas e o som juntos) vão pelo pacote direto, só a quem está a menos de 8 blocos, e quem está
de 8 a 64 blocos vê as partículas do bloco, sem o som; a porta abre e o bloco quebra igual. Desde a 3ª onda da revisão (21/11/2026, com
a V6), também o que quebra por tabela com o bloco dela (a outra metade da porta de ferro, a escada, a placa, o botão e a alavanca presos;
a moldura, o quadro e o nó da guia, que caem na hora): a `som/QuebraCalada` (o doc 23, V6.4). Os sons dela pelo tocador (o roer, o
arranhar, a batida, o rangido, a terra) decidem por QUEM os faz: o contrato `SonsDoAbrigo` passa a criatura. A ANIMAÇÃO (desde 22/11/2026,
o A-06 da AA-docs): cada estalo do roer manda o evento ROER (106) aos clientes, e cada batida (a porta, e o arranhar e o bater da N1), o
BATER (107): o contrato do `EventosDaCriatura`, que a V3 anima pelo último evento (as ações `roer` e `bater`). Antes saía só o `swing` do
jogo, que o nosso modelo não mostra (ele não lê o `attackTime`): a ação nunca aparecia. O evento não toca som (o `TocadorDaCriatura` não
tem caso para o 106 e o 107): o som segue só pelo `SonsDoAbrigo`.

**A folha encostada não a segura** (22/11/2026: a 7ª onda da revisão, o item 1, o conserto (a) aprovado pelo integrador; a 8ª onda, os
itens 2 a 4): a folha da porta aberta (e a do alçapão aberto de pé, usado como porta) ocupa 3/16 do vão, e a navegação a leva pelo meio do
bloco; a caixa dela batia na folha, e a casa com a porta aberta (a que ela forçou na N2, ou a que o jogador deixou) virava zona segura,
contra a Q17 e a V4E-01 (MEDIDO antes do conserto, na rodada no cliente do `a12e09d5`: a porta deixada aberta e o alçapão aberto a
seguraram no vão, e a saída de emergência a levou).
- **Só a folha ENCOSTADA some** (o `navegacao/Folhas`, pelo lado da folha no `getShape` do jogo): o `mixin/PortaAbertaMixin` acrescenta
  ao `DoorBlock` e ao `TrapDoorBlock` (que no 1.20.1 não têm `getCollisionShape` próprio) a colisão VAZIA, só para a `CriaturaDoVirus` (o
  contexto de colisão da entidade), da folha encostada num vizinho de face cheia: a porta aberta no batente, o alçapão aberto contra a
  parede, a porta de lado fechada contra a parede do corredor. Ela passa pelo vão inteiro, e a folha desenhada atravessa o corpo dela
  (aceito pelo integrador).
- **A de través segue parede para ela** (a 8ª onda, o item 2: antes, toda folha aberta sumia, e ela atravessava o alçapão de través até
  na N1): a folha de pé no meio do vão, sem nada atrás (a porta comum fechada, o alçapão posto no chão do vão e aberto, a porta de lado
  aberta). Na busca comum, a aberta de través é `BLOCKED`, e a porta de lado fechada encostada é passagem (`DOOR_OPEN`). Da N2, o
  `TempoDeRoer.aForcar` dá PORTA à folha de través posta (aberta ou fechada) e ao alçapão e ao portão fechados, e forçar é tirar a folha
  do vão: a FECHADA abre e fica aberta; a que JÁ ESTÁ ABERTA de través (a porta de lado, o alçapão posto no chão do vão, a porta entre
  cerca, grade, muro, escada ou folha de árvore, batentes sem face firme) é ROMPIDA (o `RoerOAbrigo.romperAFolha`: sai como o bloco
  roído, com o som de romper, o 2001, a outra metade da porta junto, e as marcas do posto das duas metades apagadas; a 9ª onda,
  22/11/2026, a decisão do integrador). Cada folha cede no máximo duas vezes (abrir, depois romper), e nenhuma porta posta fica zona
  segura: na 8ª onda, forçar a aberta a FECHAVA, e a porta entre cercas abria pela metade de baixo, fechava pela de cima e o plano
  seguinte a abria de novo, sem fim (o laço). A porta de lado fechada fica encostada e não vira porta de novo. Na N1 ela só bate.
- **O olhar dela segue a forma do jogo** (a 8ª onda, o item 3): o `getVisualShape` do mixin devolve a colisão do jogo para todo mundo (o
  do jogo chamaria o `getCollisionShape` do mixin, e a folha sumia também da linha de visão dela: a 5.2). A forma do bloco, o desenho, o
  caminho, o jogador e os outros bichos ficam como no jogo; o portão da cerca aberto já não tinha colisão no jogo (`FenceGateBlock.java`
  l. 84-90).
- **As Ruínas** (a 8ª onda, o item 4): a porta gerada dos prédios é AR (o `Arquiteto.porta`). A porta aberta e o vão GERADOS da cabine da
  polícia (a `PAREDE_DA_CABINE`: os batentes de 3/16 deixam 0,625, menos que a menor largura do genoma) deixam ela passar pela marca do
  núcleo `nucleo/AtravessaPassagemAberta`, que a `CriaturaDoVirus` leva: a `PecaDaRua3`, com o `comPassagem(...)` do registro, dá a
  colisão vazia só para esse corpo, e o olhar pela forma do bloco. Sem mixin novo, e nada da geração mudou.
- **Os GameTests**, na `GameTestsV4Corrida`: a porta forçada, a deixada aberta e o alçapão deixado aberto, cada largura do corpo num
  teste, passam se ela ENTRA no cômodo OU o acerta do vão (o que a regra pede: a casa com a porta aberta não é zona segura); o alçapão de
  través na N1 (`oAlcapaoAtravessadoSeguraElaNaN1`) e na N2 (`oAlcapaoAtravessadoElaForcaNaN2`: ela entra depois de forçar, no máximo
  uma forçada por folha), o laço (`aPortaEntreCercasNaoPrendeEla`, `aPortaEntreGradesNaoPrendeEla` e
  `oAlcapaoAtravessadoComBarreiraSemLaco`: no máximo 2 forçadas, e ela chega à barreira de dentro), a veneziana
  (`aVenezianaEscondeOJogador`) e a cabine (`aCabineDaPoliciaDeixaPassarPelaPortaAberta` e `aCabineDaPoliciaDeixaPassarPeloVao`). O
  `aPortaForcadaDeixaPassarALargura080` não é obrigatório desde a 9ª onda (`required = false`): o limite conhecido, na V4E-01 da lista.

**A porta posta longe dele também é brecha** (a 8ª onda da revisão, 22/11/2026, o item 1): o nó da porta, do portão ou da cerca postos
FECHADOS vira passagem quando a busca o expande (o `getNeighbors` do `AvaliadorDaCriatura`, no modo brecha, troca o tipo da casa,
`DOOR_WOOD_CLOSED`, `DOOR_IRON_CLOSED` ou `FENCE`, de colisão parcial, por `BREACH` no `findAcceptedNode`): os vizinhos de dentro contam
como os de um nó livre. Antes (o limite que a V4-p2 achou na 7ª onda), cada vizinho passava pela varredura da caixa DELA a partir do
lugar onde ela está (o `canReachWithoutCollision` do jogo, `WalkNodeEvaluator.java` l. 192-212 e 246-248), que batia na folha: a porta
virava beco, o plano só a usava quando ela era o ponto alcançável mais perto dele, e com ele no fundo do prédio ela cavava para dentro, ao
lado dele. **O teto e o alcance da busca da brecha são o dobro** (o `PlanoDaBrecha.PROFUNDIDADE` = 2: 1.536 nós e o alcance 96; a região,
esse alcance + 8): a caçada a leva para trás da parede mais perto dele, e dali o caminho até a porta dá a volta no prédio (~1.000 nós no
vão de 9 × 9 com a porta do outro lado, contra o teto do jogo de 768); e o andado de cada nó no `PathFinder` do jogo é o do último pai que
o olhou, não o do melhor (`PathFinder.java` l. 89-91), e na volta em torno do prédio ele incha: com o alcance de 48, a porta nunca entrava
na fila (a sonda `aPortaPostaEAchadaDeCadaLado`). A navegação segue com o teto e o alcance do jogo. O custo MEDIDO (a pior busca da
brecha, que os testes da porta posta longe dele põem na medida): a pior 7,8 ms, a média de 4,6 a 5,3 ms, no máximo uma vez a cada 20
tiques por criatura, mais a busca sem o calor; ACEITO pelo integrador, com o servidor a 20 TPS. **O limite que sobra:** um prédio maior,
com a porta do outro lado, ainda passa do teto; aí o plano sai nulo, e o cavar cobre o caso (da N2, a ≤ 10 blocos de onde ela acha que
ele está: a 4.6). Os GameTests, na `GameTestsV4Corrida`: `aPortaPostaLongeDeleDaOPlano` (ele no fundo, a 8,5 da porta: ela força a
porta, e nenhuma cavada), `aPortaGuardadaPeloFogoNaoArmaOCavar`, `aFogueiraDentroPertoDeleNaoArmaOCavar` e `aPortaPostaEAchadaDeCadaLado`
(ela parada em 6 lugares de fora: de cada um, o plano sai pela porta).

**A luz na brecha** (reescrita em 21/11/2026) a faz largar em só três casos, como o pedido (V4:134, "a luz na mão ou o fogo NA BRECHA"): o
fogo ou a fogueira acesa no cubo 3 × 3 × 3 em volta da célula; o alvo a ≤ 3 blocos dela com luz ≥ 8 na mão; a luz que APARECEU no cubo
depois da 1ª rachadura (ou batida) daquele plano, a reação do jogador. A rachadura some e o lugar (2 blocos em volta) fica evitado 45 s.
**A luz parada não para o roer:** a que já estava lá quando ela começou não conta, perto ou longe da brecha; a casa 5 × 5 com as 4 tochas
do kit se rói pela coluna ao lado da que segura cada tocha. Até 21/11/2026 qualquer luz no cubo a fazia largar, e as tochas de parede de
dentro protegiam a casa para sempre: a opção (b) da Q12, que o dono não escolheu ("sem zona segura eterna" é a (a)). **O pilar:** roída a
célula da coluna posta debaixo do alvo, a coluna afunda um bloco (as marcas descem junto) e ela rói de novo. A luz presa na coluna DESCE
junto (a decisão do integrador, 21/11/2026): a tocha de parede fica na mesma face, uma altura abaixo, e a luz em pé fica em cima do bloco
novo do topo; se o lugar novo não a aceita (ocupado, ou sem apoio), ela fica no lugar de antes, sem cair como item. A luz presa na BASE
também não o deixa de pé (a 2ª decisão, 21/11/2026): no pilar que afunda (`RoerOAbrigo.doPilar`: a célula debaixo de onde ela acha que ele
está, com a coluna posta em cima), a base que segura a luz se rói, inclusive no planejador, e a luz fica no mesmo lugar, presa no bloco que
desce para a altura da base; sem apoio ali, desce junto. O pendurado preso na base (a moldura, o quadro, o nó da guia) fica preso no
bloco que desce, se ele o segura (o vaso de flor, por exemplo, não segura a moldura; o nó só fica se o que desce é outra cerca), com a
comum e com a silenciosa; senão, cai como no jogo (com a silenciosa, na hora, depois de a coluna descer). A zona calada da base não o
procura antes de a coluna descer (a 4ª onda da revisão, 21/11/2026; a 5ª, a condição; o doc 23, V6.4). Nas paredes, a célula que segura a luz continua sem se roer. Os dados da entidade
de bloco descem com a luz (a fogueira acesa no topo desce acesa, com a mesma lenha). O pilar com a luz não fica de pé (sem zona segura
eterna), e ela não apaga nada.

### 4.6 As trapaças e a saída de emergência

- **O buraco e o túnel** (da N2): sem caminho, sem brecha e a ≤ 10 blocos de onde ela acha que ele está (4.5), ela cava e sai na célula
  livre mais perto dali (sem pegar o corpo dele), senão no chão mole a ≤ 2 blocos, senão na pedra a ≤ 2 blocos: de dentro da terra, imune a sufocar, sem mudar nada do mundo;
  nunca no raio de uma fogueira acesa. O chão do lugar de sair é a colisão com ela no contexto (o `LugaresDeSair.temChao`), e a porta e o
  alçapão ABERTOS nunca são chão (a 8ª onda da revisão, 22/11/2026: o alçapão aberto do piso contava como chão, e ela saía em cima dele e
  caía pelo vão; o GameTest `oAlcapaoAbertoNoPisoNaoEhChao`). O som de terra no destino ANTES de ela sair. O "sem brecha" é o plano da
  brecha que não saiu (o
  `semPlanoEm` do `RoerOAbrigo`, nos últimos 40 tiques); o sem plano PELO CALOR é PASSAGEIRO (o calor fecha a brecha só enquanto queima; a
  brecha posta segue lá) e não arma o cavar (o 22º expresso, 22/11/2026: a fogueira apagava, o cavar, que olha a cada 10 tiques, vinha
  antes do plano seguinte do roer, a cada 20, e ela saía dentro do cômodo de terra posta). Decidido pela CAUSA (a 7ª onda da revisão,
  22/11/2026, o item 3): com o plano nulo e alguma fogueira acesa na lista, o `PlanoDaBrecha.motivoSemCalor` refaz a mesma busca com as
  fogueiras apagadas (o `AvaliadorDaCriatura.definirSemCalor`: sem o raio delas, e a luz que elas explicam, a emissão menos a distância
  pela soma dos eixos, 15 na comum e 10 na das almas, não custa; a da tocha e da lanterna segue custando: a 8ª onda, o GameTest
  `aLuzDaTochaPertoDaFogueiraCustaSemOCalor`); se o plano sai assim, o nulo é do calor, o cavar não arma, e o veredito desfaz o "sem
  brecha" de outra causa de antes (o `semPlanoEm` volta a nunca, como no plano achado: a 8ª onda, o GameTest
  `oPassageiroDesarmaOCavarArmadoAntes`); senão, arma, e o motivo dessa busca vai ao diagnóstico. No máximo uma
  busca a mais a cada 20 tiques, e só com fogueira. Antes, pela distância (a fogueira a ≤ o raio dela + 2 dela ou de onde ela acha que ele
  está): a que fecha a única porta longe dos dois armava o cavar com a brecha posta lá, e a perto que não fecha nada segurava o cavar sem
  brecha nenhuma. Os GameTests, na `GameTestsV4Corrida`: `aFogueiraQueApagaNaoArmaOCavar`, `oBuracoComFogueiraForaDoPontoElaCava`,
  `aPortaGuardadaPeloFogoNaoArmaOCavar` e `aFogueiraDentroPertoDeleNaoArmaOCavar`.
- **As flechas do alto** (qualquer noite): ferida por projétil do alvo que ela não alcança, sai do outro lado dele, a 4 a 8 blocos.
- **A saída de emergência:** PRESA é o caminho andando (o fim a mais de 1,5 bloco) e, em 2 s, nem 0,5 bloco mais perto do alvo nem 1 bloco
  fora do lugar (fora da borda do raio de uma fogueira); ela se enterra e sai a 16 a 24 blocos de onde ela acha que ele está (4.5), fora da
  TELA dele (o cone de 80° do `LugarDeNascer.naTela`, o mesmo da V5 e da V4-p1, desde 21/11/2026; os 60° da `Visao.viu` caíam dentro da
  tela com o FOV de 90 a 110 ou numa 21:9), de preferência no escuro. As flechas do alto preferem o lugar fora da tela pelo mesmo cone. Os tiques presa ficam no `EstadoDoAbrigo` (a V5 mede nos interiores densos).
- **A queda, o sufocar e o cacto:** imune (a V0). **A emboscada no teto:** a parte 2 (declarada).

O enterrar é o `enterrarEVoltar(tiques, destino)` da entidade (o pacote 1: o ENTERRANDO, a SUMIDA invisível e invulnerável, e o
EMERGINDO no destino); o abrigo toca o som de terra no destino na hora do pedido (o aviso, ~3 s antes de ela sair).

### 4.7 Os contratos

| com | o quê |
|---|---|
| o pacote 1 (V-e) | lê `noite()` e `pesada()` (quem escreve é a V5) e chama `enterrarEVoltar(int, @Nullable BlockPos)` (feito no merge do `ccf842f4`); o `onClimbable` e a marca ESCALANDO são dele, a navegação da aranha é daqui, e a `NavegacaoDaCriatura.criar` religa o `setCanFloat(true)` (o `aplicarGenoma` troca a navegação); as prioridades: o abrigo 1 e 2, o boiar 3, a caça 4; os eventos de animação ROER (106) e BATER (107) do `EventosDaCriatura` (reservados pelo integrador em 20/11/2026; o 104 e o 105 são o recuo do facho e o golpe sem efeito, da caça), que o `RoerOAbrigo` manda desde 22/11/2026 (a 4.5) |
| a V5 | `AvisosDoAbrigo.ouvir(...)`: a brecha aberta em X tiques, a porta, o vidro, as batidas, a troca de parede, a coluna, o cavar, a saída de emergência, as flechas, a fogueira que apagou, o fugir do calor, o sair da terra, a luz posta que apagou e a chama que baixou (a J4, a 4.15); `MetasDoAbrigo.estado(c).tiquesPresa` (o tempo presa); `NavegacaoDaCriatura.avaliador(c).medida()` (o custo das buscas) |
| a V6 | `SonsDoAbrigo.trocar(tocador)`: o roer, o arranhar, o bater, o rangido, a terra, o cavar, o apagar e a lenha; desde 20/11/2026 o tocador é o `TocadorDoAbrigo` da V6 (posto pelo `SonsDaCriatura`): o roer e o arranhar são os dela (as tomadas gravadas), e o que é do mundo (a batida e o rangido da porta, a terra, o cavar, o apagar e a lenha da fogueira) segue o som do jogo (o `SonsDoAbrigo.PROVISORIO`) |
| a V3 | o roer, o bater e o arranhar como animação: as ações `roer` (o evento 106, o `EventosDaCriatura.ROER`) e `bater` (o 107, o `BATER`) da V3, pelos eventos que o `RoerOAbrigo` manda desde 22/11/2026 (o ROER no 1º estalo e a cada 20 tiques do roer; o BATER a cada batida na porta e a cada batida ou arranhão da N1); antes, o `swing` do jogo, que o nosso modelo não mostra (a 4.5) |
| a L0 | a tora, a tábua e o carvão como lenha; a espada de fogo |

### 4.8 Como rodar

- **As luzes que apagam (a J4):** a 4.15 ("Como rodar").
- **Sem o jogo:** `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.AbrigoTest` (as faixas do roer, os tiques e a noite pesada, os
  custos, o raio por semente, o teto da lenha, a marca que grava com o chunk e volta igual) e `--tests
  com.devilsden.criaturas.LinguasDasCriaturasTest` (toda chave do código do mod no `en_us` e no `pt_br`).
- **O GameTest:** `gradlew.bat :dev:runGametest` (o trem); no cliente de teste, `/test runall GameTestsV4Abrigo` (o nome da classe como está: a 4.10; o roteiro `alpha-v4p2`
  faz isso no começo) e `/test runall GameTestsV4Corrida` (o roteiro `alpha-aa-v4p2e`; a classe entra no `fabric-gametest` pelo
  `--gametest GameTestsV4Corrida:GameTestsV4Abrigo` do expresso). Cada teste com criatura num lote próprio (`v4a_*`, `v4c_*`), e cada um
  põe o próprio chão (no cliente, a limpeza do jogo deixa ar embaixo da estrutura). A falha de um teste do roer mostra o `estado.motivo` (a
  seção 4.14): o porquê da última olhada do `canUse`.
- **No jogo:** `bash rodada_em.sh <worktree> <pasta> alpha-v4p2`; o `/dd criatura abrigo comodo NOITE [BLOCO]`, `postos`, `fogueira
  SEGUNDOS`, `noite N [PESADA]` e `estado`; o log mostra cada `[abrigo] ...`.

### 4.9 A nota ao dono: a madeira morta

O tronco e as tábuas mortas queimam como o carvalho, e o fogo espalha. O mundo as usa nas casas de estilo MADEIRA (paredes, pisos, lajes,
telhados e pilares; as borracharias sorteiam a madeira em 45%, as estações em 15%), no piso do estilo TIJOLO, nas árvores mortas, na cerca
da rodovia, na indústria, no aterro, na rotatória, na estrada, na pista e no mobiliário da rua (a escada de tábuas mortas não queima). **O fogo
que o jogador acende contra ela pode queimar uma vila de madeira.** A regra "nada gerado aceso" é da geração; o fogo do jogador é jogo. Fica
assim, ou a madeira das construções não pega fogo?

### 4.10 O que o medido mostrou (20/11/2026)

| a prova | o medido |
|---|---|
| o `AbrigoTest` (a vaga leve, antes e depois do merge da caça) | 5 de 5: as faixas do roer; o pedregulho de 300 a 600 tiques nos 5.000 lugares; o raio da fogueira 4, 5 e 6 em 0,333, 0,331 e 0,335 das criaturas; o teto da lenha de 12 a 15 min; a marca que grava com o chunk e volta igual (o caminho do `ChunkSerializer` pela Fabric API) |
| o módulo dev (os GameTests) | compila depois do merge do `ccf842f4` |
| a rodada 1 (o `teste_alpha_v4p2`, a semente 20261003, 06:21 a 06:32): a casa tapada | o cômodo de 73 blocos postos de pedregulho à meia-noite, a noite 2, a tocha de dentro acesa: o 1º bloco roído em 590 tiques (29,5 s; a faixa: 15 a 30 s); as fotos `v4p2_casa_rachando_2` (a rachadura por dentro) e `v4p2_casa_brecha` (o buraco e a rachadura no bloco de cima), sem a visão noturna, no brilho padrão |
| a rodada 1: a marca volta com o chunk | 52 postos no chunk 81 0 e 72 nos 9 em volta, antes do salto de 2.500 blocos e depois da volta |
| a rodada 1: a fogueira | acesa com 8 s de lenha: o `[abrigo] fogueira_apagou` 8 s depois; as fotos acesa e apagada |
| a rodada 1: os GameTests no cliente | não rodaram: o `/test runall` pede o nome da classe como está (`GameTestsV4Abrigo`), não em minúsculas (`GameTestRegistry.java` l. 33-45); o roteiro foi consertado para a rodada 2 |

### 4.11 As ressalvas do 6º e do 7º expresso (20/11/2026)

Os 20 GameTests rodaram pela 1ª vez no 6º expresso: 15 verdes, 5 vermelhos (as portas N1 e N2, a fogueira que apaga, a saída de emergência
e a lava). As causas achadas, e o conserto (os commits `23777696`, `b5023902`, `9f9b29f8` e o do 8º, do ramo `alpha-v4p2`):
- **a porta fechada:** o jogo marca o nó da porta, do portão e da cerca fechados como "fechado" no A* (`WalkNodeEvaluator.java` l. 316-321), e
  a passagem da brecha usava o mesmo nó: a porta nunca entrava no plano (na N1, nenhuma batida; na N2, ela cavava). Agora a marca do jogo
  feita na mesma chamada sai quando a célula vira passagem;
- **o corpo da V2:** a escala vai de 0,70 a 1,40 (a largura do corpo de 0,63 a 1,26; a da CAIXA tem o teto, 0,99 e desde 22/11/2026 0,89:
  a 1.2): a brecha e o "ao lado" passaram a valer para o corpo todo, e os testes de geometria de 1 bloco escolhem a semente pelo tamanho
  (`sementeDeTamanho`; pela largura sem o teto desde 22/11/2026). A brecha tem 1 coluna de largura para toda criatura: o `PlanoDaBrecha`
  conta as colunas pela caixa, no molde da busca do jogo (`Mth.floor(c.getBbWidth() + 1.0F)`, a mesma conta com que o caminho a trata
  como 1 coluna), e a caixa, sempre abaixo de 1 bloco pelo teto, cabe no vão de 1; a altura da brecha sai do mesmo jeito, pela altura da
  caixa. O 2 × 2 da criatura larga que esta linha dizia contava a largura sem o teto (a decisão do integrador, 22/11/2026: vale o
  código);
- **a lava:** a luz dela fazia a bolha (a luz de 12 a 13 nas 2 primeiras voltas); o vizinho do fogo (`DANGER_FIRE`) não paga a luz;
- **a saída de emergência:** o bote da caça anda sem caminho, e a conta zerava; agora conta o tempo em que ela QUER andar (o caminho ou o
  passo do corpo) sem sair do lugar, e a pausa do aviso não zera;
- **o kit da V5 no cliente:** no mundo do Devils Den o jogador de teste ganha 4 tochas na mão (a luz na mão perto da brecha): o teste o
  esvazia;
- **a fogueira que apaga** (o 8º expresso, pelo diagnóstico): o plano saía certo (`[abrigo] plano: ficar em ...`, 4 vezes), mas ela
  esperava a fogueira a 1 bloco do lugar de roer, e o `moveTo(x, y, z, velocidade)` do jogo usa o alcance 1 (`PathNavigation.java` l. 163-164):
  o caminho "chegava" no nó dela, ela não andava, e a 1 bloco a parede não fica "ao lado". O conserto: o caminho até o lugar de roer com o
  alcance 0, e o último passo pelo controle do corpo se o caminho acabou antes.

### 4.12 A sonda não deixa mais nada na navegação (21/11/2026, depois do 11º expresso)

A pergunta "a caçada alcança o alvo?" (o `MetasDoAbrigo.alcanca`, no `RoerOAbrigo.canUse` a cada 20 tiques com o alvo e o ponto, a
seção 4.14, no fim do plano e nas trapaças) busca um caminho até ele sem andar. O `createPath` do jogo, porém, MUDA a navegação mesmo sem
andar:
- na da aranha, guarda o bloco do alvo como destino (`WallClimberNavigation.java` l. 18-28), e o tick dela, sem caminho, empurra o controle de
  movimento até lá a cada tique, na velocidade dela: por cima do aviso parado (o 6º expresso) e do bote (o 11º: com a velocidade 0 de uma
  navegação que nunca andou, o bote parou no lugar, e o escudo não caiu);
- em todas, troca o alvo e o alcance do caminho e zera o relógio de travado (`PathNavigation.java` l. 154-158): o `createPath` seguinte
  devolvia o caminho VELHO a quem pedia o alvo da sonda (:144: a caça seguia para onde ele estava), e o `recomputePath` de um bloco mudado
  perto do caminho refazia o caminho de agora até o alvo da sonda, o lugar de verdade do jogador (a busca o acharia sem perceber).

Desde 21/11/2026 a busca é a `MetasDoAbrigo.sondar`: lê antes o destino da aranha, o alvo, o alcance e o relógio de travado (o
`EstadoDoCaminhoAcessor` e o getter do `AlvoDaAranhaAcessor`) e repõe tudo depois. **A sonda não deixa mais o destino da aranha, nem nada:
a navegação fica como estava.** A lista das fontes de calor do avaliador fica: é um cache que sempre cobre o lugar dela, com um centro
só do alvo desde 21/11/2026 (a seção 4.13: antes a busca, o tick da navegação e a saída de emergência passavam centros diferentes, e a
lista se refazia a cada chamada). A caça segue apagando o destino da aranha onde assume o movimento (o aviso parado, cada tique do
bote, o recobrar: a seção 5.9), para qualquer outra busca que o deixe. A mesma sonda serve à saída da encenação da V5 (a seção 6.4).

### 4.13 A revisão independente (21/11/2026)

A revisão independente da Alpha (9 revisores só de leitura sobre a junção `18aedb39`) e os céticos confirmaram 7 achados no abrigo. O
conserto de cada um, no ramo `alpha-aa-v4p2`, com o teste que falha sem ele (o commit dos testes vem antes do dos consertos):

| o achado | o conserto | a prova |
|---|---|---|
| a tocha de parede por dentro protegia a casa para sempre (gravidade alta) | a luz na brecha só em três casos e a luz parada não conta; a célula que segura a luz não se rói (4.5) | GameTest `aCasaComAsTochasDoKitSeRoi` (a casa 5 × 5 com as 4 tochas do kit, N2) |
| na PROCURA o abrigo sabia onde ele estava (média) | o abrigo, o cavar e a saída sobre o `ondeEle` (4.5) | GameTest `naProcuraElaNaoSabeOndeEleEsta` (a caixa a 25 blocos, a pista a 20 do outro lado, 600 tiques) |
| o pilar derrubava a tocha presa no lado do topo (baixa) | a luz presa na coluna DESCE junto ao afundar; sem lugar novo, fica no lugar de antes, sem cair (4.5; a decisão do integrador, no ramo `alpha-aa-v4p2b`: no 1º conserto, o `449c80e6`, ela trocava de parede e o pilar ficava de pé, a zona segura que a Q12 (a) proíbe) | GameTests `oPilarComTochaNoTopoAfundaComALuz` (a coluna afunda e a tocha desce acesa) e `oPilarComTochaSemLugarNovoAfundaEATochaFica` |
| a luz presa na BASE mantinha o pilar de pé (a 2ª decisão do integrador, no ramo `alpha-aa-v4p2c`) | no pilar que afunda (`doPilar`), a base que segura a luz se rói, também no planejador; a luz fica no mesmo lugar, presa no bloco que desce (sem apoio, desce junto) | GameTest `oPilarComTochaNaBaseAfunda` |
| a fogueira em cima do topo descia com os dados, sem teste (a cobertura) | — | GameTest `oPilarComAFogueiraNoTopoAfundaComALenha` (a coluna de 8 afunda; a fogueira desce acesa, com a mesma lenha) |
| a 2ª onda, N1 (a regressão do centro único): o caminho até um destino longe dela e do jogador não enxergava a fogueira acesa perto do destino | no `medir`, o cubo do destino também é varrido quando ele está longe (`FontesDeCalor.incluirDestino`), sem mudar o centro nem o relógio | GameTest `oCaminhoLongeEnxergaAFogueiraDoDestino` |
| a silenciosa: a porta que ela abre (o `setOpen`) e o bloco que ela rói (o `levelEvent` 2001) chegavam a 16 blocos (o pedido do integrador, achado pela V6) | da silenciosa, o som da porta e o evento do bloco pelo pacote direto, só a quem está a menos de 8 blocos (o caminho do `TocadorDoAbrigo`); mais longe, as partículas sem o som. Desde a 3ª onda (21/11/2026, com a V6): o som da porta nos BLOCOS (o D14), as partículas até 64 blocos (o D15) e o que quebra por tabela pela `QuebraCalada` (o FALTA) | GameTests `aPortaQueASilenciosaAbreSoSeOuveDePerto` (desde a 3ª onda, a porta e o rangido separados pelo tom, o D13) e `oBlocoQueASilenciosaRoiSoSeOuveDePerto` (dois jogadores que guardam os pacotes, a ~2 e a ~12 blocos); `aPortaDeFerroQueASilenciosaRoiSoSeOuveDePerto` e `oQueCaiComOBlocoDaSilenciosaSoSeOuveDePerto` |
| a 2ª onda, N2: a meta de 200 nós do corredor não podia falhar (~44 lugares) | a meta (500 nós, PROPOSTA) vai para o campo aberto, onde a busca pode ir ao teto; o corredor fica sem meta, e a javadoc corrigida | GameTests `oCaminhoLongeEnxergaAFogueiraDoDestino` e `oCorredorComFogueira` |
| as fontes de calor se refaziam ~1 vez por tique na caça (baixa) | um centro do alvo em todas as chamadas (`NavegacaoDaCriatura.centroDoAlvo`) | GameTest `asFontesSeRefazemACada10Tiques` (≤ 36 varreduras em 300 tiques, e o `[medida]`) |
| duas asserções do GameTest não podiam falhar (baixa) | a bandeira do chunk limpa antes de cada mudança de marca sem mudança de bloco; a meta de 200 nós no corredor | `oAnexoGravaOPostoEApagaOQuebrado` e `oCorredorComFogueira` |
| o vidro da decoração (o VIDRO da S0) não contava como vidro (baixa) | o `TempoDeRoer.vidro` aceita o VIDRO da S0 | GameTest `oVidroDaDecoracaoEVidro` |
| o "fora da vista" da saída de emergência pelos 60° da `Visao` (o pedido do integrador, no ramo `alpha-aa-v4p2b`) | o `LugaresDeSair.visto` pelo cone de 80° do `LugarDeNascer.naTela` (o fora da TELA, o mesmo da V5 e da V4-p1) | GameTest `oForaDaVistaDaSaidaEOForaDaTela` (a ~70° do olhar conta como visto; a ~84°, não) |
| as mensagens da fogueira sem a chave nas duas línguas (baixa) | o `Component.translatable` e as chaves no `en_us.json` e no `pt_br.json` | JUnit `LinguasDasCriaturasTest` (o módulo inteiro: o pedido do integrador, da proposta da V4-p1; antes do conserto, só as duas da fogueira faltavam) |

O que muda fora daqui: na PROCURA, a caixa (o ENCAIXOTADO da calibração da V5-p2) só cai quando ela o percebe (a vista, o faro, o som) ou
quando a pista cai nela; o "saber" do diretor (a 5.10 e a pergunta ao dono) mede agora o jogo como ele é.

### 4.14 A escaladora presa na parede e a olhada sem o ponto (21/11/2026, as quedas só no cliente)

Dois testes do roer caíram só no cliente de teste (o mundo do Devils Den), verdes no trem: o `aBrechaNoComodoDePedregulho` (a rodada de
antes da 3ª onda da V6) e o `oBlocoQueASilenciosaRoiSoSeOuveDePerto` (a de depois). Nos dois a criatura nunca chegou ao `PlanoDaBrecha`, e
nenhuma linha dela saiu no log: as saídas do `RoerOAbrigo.canUse` antes do planejador eram mudas.
- **O diagnóstico:** cada saída deixa o porquê no `estado.motivo`, que os GameTests mostram na falha: não caça (a fase, o livre), se
  enterrando, sem alvo, sem ponto, longe, no raio de uma fogueira acesa, e a caçada alcança (o `MetasDoAbrigo.alcancaPorque`: no ar, no ar
  escalando, presa na parede, o caminho de agora, o caminho que chega, com os nós). As do "no ar", de sem alvo e de sem ponto também vão ao
  log, no máximo uma a cada 10 s por criatura. Na falha, o motivo vazio é o último plano que saiu OU o `canUse` que nunca rodou (outra
  meta de prioridade 1 ou 2 com o movimento). O plano: o `PlanoDaBrecha.planejar` zera o motivo ao achar a brecha ou o tampão, e,
  enquanto ela anda até a parede, bate e rói, nada o reescreve até o plano seguinte (o `motivo()` do `EstadoDoAbrigo`: "vazio se achou"; as olhadas
  da `GameTestsV4Corrida` leem o vazio como o PLANO); a linha `[abrigo] plano:` do log e as contas da falha (as batidas, as rachaduras)
  separam os dois casos. Toda olhada fora da vaga de 20 tiques (o `proximoPlano`) escreve o seu; a de dentro da vaga sai sem escrever,
  e fica o motivo de antes.
- **A 1ª olhada é sempre sem o ponto:** o `CriaturaDoVirus.tick()` roda o `super.tick()` (as metas) ANTES do `caca().tique()` (a percepção,
  a cada 4 tiques): no 1º tique dela o último ponto ainda não existe. Até aqui essa olhada gastava a vaga de 20 tiques (o `proximoPlano`), e a
  2ª vinha ~1 s depois, com a escaladora já podendo estar na parede.
- **A escaladora presa na parede:** fora do chão o `createPath` do jogo devolve null antes de buscar (`PathNavigation.java` l. 140, o
  `canUpdatePath`), e por isso o `alcanca` diz "no ar: na dúvida, alcança" (nada de roer nem cavar por engano no pulo e na queda). Debaixo do
  beiral de um abrigo fechado (o telhado 1 bloco além das paredes, como nos prédios do Devils Den), a escaladora sobe e fica presa, fora do
  chão em toda olhada: nenhum plano, nunca; só a saída de emergência a tirava de lá (e sem um lugar de sair, nem isso).

O conserto (aprovado pelo integrador, 21/11/2026 ~19:4x: ela cerca e rompe o abrigo):
- a olhada sem alvo ou sem ponto não gasta a vaga: a próxima vem no tique seguinte das metas (a conta é barata, sem busca); desde
  21/11/2026 22:2x, nem a olhada no ar (o parágrafo da olhada no ar, abaixo);
- a escaladora PRESA na parede (o `MetasDoAbrigo.presaNaParede`: o gene, a marca ESCALANDO, fora do chão e a cabeça batendo em cima, o
  `verticalCollision` do último passo) não conta como no ar: o alcançar se julga pelo chão debaixo dela (o `MetasDoAbrigo.sondarDoChao`: a
  mesma busca do `createPath(lugar, 0)` da navegação dela, o alvo ajustado como o do chão, `GroundPathNavigation.java` l. 42-72, direto no
  `PathFinder`, com o avaliador e as fontes de calor dela; a busca começa no chão debaixo de quem está fora dele, `WalkNodeEvaluator.getStart`
  l. 66-78), e o plano da brecha sai dali (o `PlanoDaBrecha` já busca do chão debaixo dela);
- o pulo, a queda e a subida LIVRE (o pilar, a parede sem beiral) seguem como antes: a que escala sobe (V4F-01), e lá em cima, no chão, a
  conta é a de sempre;
- a presa não planeja o TAMPÃO (a 7ª onda da revisão, 22/11/2026, o item 2): presa na parede, a altura dela não é o "acima dele", e o
  `PlanoDaBrecha.planoDoTampao` dá nulo com o `MetasDoAbrigo.presaNaParede` (antes, o tampão a deixava pendurada a noite toda, sem cavar
  nem sair); sem plano, o cavar arma (da N2) e a saída de emergência conta.

**A regra estreita, e o porquê** (aprovada pelo integrador, 21/11/2026 20:1x): "presa" é só a que não sobe mais, o gene de escalar, a marca
ESCALANDO, fora do chão E a cabeça batendo em cima (no beiral ou no teto). A larga (toda escaladora na parede) quebraria a V4F-01 ("a que
escala sobe"): no meio da subida do pilar, o chão debaixo dela não alcança o alvo lá em cima, e ela largaria a subida para ir roer a base. O
caso que a regra deixa de fora, de propósito: a PAREDE SEM BEIRAL de um abrigo fechado (o telhado rente às paredes, o cômodo do
`aEscaladoraNaParedeSemOPontoRoi`). Ali ela sobe livre ("no ar", na dúvida, alcança), chega ao telhado, e lá em cima, no chão, a olhada
não acha caminho até ele e planeja a brecha do telhado.

**A olhada no ar também não gasta a vaga** (aprovado pelo integrador, 21/11/2026 22:2x; o `RoerOAbrigo.canUse` com o
`MetasDoAbrigo.noAr`): no ar (o pulo, a queda, o sair da terra, a subida livre), na dúvida, alcança, e a próxima olhada vem no tique
seguinte das metas: ela planeja no 1º momento em que PISA, no telhado ou na base. O porquê, medido nas duas rodadas no cliente de
21/11/2026 (22:08 e 22:13): na parede sem beiral ela sobe, chega ao alto, cai e sobe de novo, e com a olhada no ar gastando a vaga de 20
tiques as olhadas a pegavam fora do chão a cada volta; o plano vinha por volta do tique 120 (6 s), e é o provável retrato da queda do
`aBrechaNoComodoDePedregulho` no cliente (50 s sem plano). A olhada no ar não busca nada (a conta é barata), e a V4F-01 fica: na subida
livre ela segue subindo, e lá em cima, no chão, a conta é a de sempre.

A prova (a lição do pilar da V6: o teste que passa no código antigo não prova nada): a `GameTestsV4Corrida` (a família dev-gt-v4-abrigo
estava com a AA-V6), cada teste num lote próprio, com a escaladora da queda do cliente (a `4a02`) encostada na face de fora da parede, no
ar, quando a caçada começa; a falha mostra cada olhada (o tique, o motivo, no chão, na parede ou no ar, o y):
- `aEscaladoraNaParedeSemOPontoRoi` (o cômodo do teste da brecha, sem beiral): o PLANO em até 3 s (desde 21/11/2026 22:2x: o 1º momento em
  que ela pisa), a 1ª rachadura em 15 s, e a 1ª olhada sem o ponto (o cenário). O critério do limite: vermelho no código com a olhada no ar
  gastando a vaga (o teste sozinho no `9e267055`, a rodada no cliente), verde com o conserto;
- `aEscaladoraPresaSobOBeiralRoi` (o abrigo fechado com beiral, o vão de 5 × 5): a 1ª rachadura em 15 s, sem a saída de emergência antes. O
  critério: vermelho no código de antes (a rodada no cliente no `05196a90`, o roteiro `alpha-aa-v4p2e`, com as olhadas "no ar, escalando"),
  verde com o conserto (a rodada no cliente e o trem);
- `aEscaladoraPresaNaoFicaPenduradaPeloTampao` (o mesmo abrigo com beiral, as paredes GERADAS e só o telhado posto, na N2): em 15 s ela
  cava ou sai (a 7ª onda, 22/11/2026).

### 4.15 As luzes do jogador que apagam (a J4, 26/11/2026)

O pedido: `docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/J4.md`; a lista: `ajustes-22-11/lista-j4.md`. O dono, 22/11/2026: "Uma
lógica em que as tochas apagam na chuva e apagam depois de algum tempo, quando você deixa elas colocadas no chão (porque eu estava jogando
aqui e percebi que, se você só colocar uma tocha, a criatura só foge, então não é tão interessante)". Os números são o padrão que o
integrador adotou do escopo (26/11/2026), PROPOSTA até o dono mudar; o que a lista marca como PROPOSTA do agente também.

- **O relógio** (`LuzesQueApagam`): só a luz que o JOGADOR põe pelo item (o `BlocoPostoMixin` chama o `LuzesQueApagam.aoPor`): a tocha e a
  das almas (no chão e na parede), de 3 a 6 min (a faixa da fogueira sem lenha); a lanterna, a das almas e a abóbora acesa, de 10 a 15
  min. O relógio (o resto, a janela do aviso de 20 a 40 s e o tique em que foi posta) mora no anexo do chunk `devilsden_criaturas:relogios`
  (`RelogiosDoChunk`, o molde da marca do posto, a 4.4). A luz posta por `setBlock` (os GameTests, os comandos) e a posta num mundo de antes
  desta versão não têm relógio: ficam acesas e voltam inteiras.
- **O pulso:** o tique agendado do jogo a cada 2 s (o `scheduleTick`), entregue pelo `RelogioDaLuzMixin` na cabeça do `ServerLevel.tickBlock`.
  O jogo salva o atraso relativo e só roda o tique em chunk que tica: o relógio para com o chunk parado, como a lenha da fogueira; e não
  repete o tique do mesmo lugar e bloco. A escolha, contra o laço do servidor sobre um índice das tochas, está na lista (a lição
  [[../aprendizados/o-bloco-que-muda-com-o-tempo-vai-no-tique-agendado]]).
- **A chuva:** a cada pulso, com o `isRainingAt` (o céu à vista e o bioma com chuva: a Floresta Morta e o Leito Seco), 25% de apagar a
  tocha: ~5 s na mediana, 95% em ~21 s. Debaixo de teto e nos biomas secos, só o tempo. A lanterna e a abóbora não apagam na chuva. As
  tempestades de areia e de poeira não apagam, por ora.
- **O aviso:** na janela, a tocha vira a TOCHA BAIXA (`blocos/TochaBaixa`, a luz 10; a das almas, 6), com a chama pequena, a fumaça e o
  estalo no cliente: o círculo de luz ≥ 8 encolhe de ~6 para ~2 blocos. A lanterna e a abóbora soltam a fumaça e o estalo a cada pulso,
  sem a luz cair.
- **O apagar:** a tocha vira a TOCHA QUEIMADA (no chão e na parede, a luz 0), a lanterna, a LANTERNA APAGADA (a luz 0, pendurada ou no
  chão), e a abóbora volta a ser a entalhada do jogo, com a face; o chiado da fogueira (o `SonsDoAbrigo.apagar`), a fumaça e o aviso
  `[abrigo] tocha_apagou em X Y Z: N tiques (...); a criatura -; a tocha, pela chuva` (a idade e a causa; na janela, o `chama_baixou`). A
  marca do posto passa ao bloco novo.
- **A arrancada** (o loot com a condição `devilsden_criaturas:luz_inteira`, a `LuzInteira`): a tocha acesa (ou baixa) arrancada vira um
  graveto; nos primeiros 3 s depois de posta, volta inteira (o clique errado), e sem relógio também. A queimada dá um graveto; a lanterna
  apagada, as 8 pepitas de ferro e um graveto (com a picareta, como a do jogo); a lanterna acesa arrancada depois dos 3 s, o mesmo; a
  abóbora acesa, a entalhada e um graveto. O relógio da luz que saiu sai no próximo pulso (o tique cai no lugar sem a luz), não no
  `PlayerBlockBreakEvents.AFTER`: o da Fabric dispara no `Block.destroy`, antes do loot, e a condição ficaria sem o relógio.
- **O pilar que afunda** leva o relógio (a 4.5): o `RoerOAbrigo.porDeVolta` (a luz presa que desce) e a coluna (a abóbora acesa posta nela)
  chamam o `LuzesQueApagam.mover`, e o pulso se agenda no lugar novo. A queimada e a lanterna apagada não são luz: presas no topo da
  coluna, caem com ele (o graveto).
- **Os blocos novos** (`BlocosDasLuzes`, os primeiros do mod): nenhum tem item nem é gerado ("nada gerado aceso"). Cada um se
  registra na hora em que nasce (o `dropsLike` da de parede pede a tabela da do chão já registrada: a lição
  [[../aprendizados/o-dropslike-pede-o-bloco-ja-registrado]]). A textura é por código
  (`lab/gera_tochas.py`, sem copiar a arte do jogo: só a UV dos modelos `template_torch` e `template_lantern` que eles usam de pai): a
  ponta carbonizada com a fuligem subindo pelo cabo em linha, a brasa pequena, o vidro escurecido. A camada recortada no cliente
  (`CamadaDasLuzes`) e, no shader, a chama baixa nos grupos da tocha acesa (o 10036) e da das almas (o 10043).
- **Ela nunca apaga nada** (a Q12): quem apaga é o tempo e a chuva. Sem a luz, o caminho deixa de pagar, o freio da luz some, a célula que
  segurava a luz se rói, e a encenação e a volta da terra passam a caber ali: o efeito é emergente, sem lógica nova de "avançar quando
  apaga".
- **A cena no fogo** (a Q50 (b)): na 6.4. A encenada perto do fogo ou no raio de uma fogueira acesa recua do calor antes de ir, e o
  `FugirDoCalor` não age nela (o `livre()` da caça).
- **Nenhum golem** (a revisão, 28/11/2026): a abóbora acesa que apaga volta a ser a entalhada, que chamaria o golem de neve ou de ferro
  (o `CarvedPumpkinBlock.trySpawnGolem`); no mundo do Devils Den ele não nasce (o `mixin/SemGolemDaAboboraMixin`: "nenhum mob comum"),
  nem pela abóbora posta pelo jogador.
- **O perdão de 3 s vale na chuva** (a revisão): o pulso não sorteia a chuva nos primeiros 3 s; e o relógio só muda de lugar com uma luz
  que queima (o que ficou num lugar sem ela sai no `mover`).

**Como rodar:** `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.LuzesQueApagamTest` (as faixas, a chuva, o codec); os
GameTests da `GameTestsTochas` (um lote por teste, `j4_*`; desde a revisão, os recuos no raio da fogueira fora da caixa, o loot da
lanterna e da abóbora, a tocha nos pés e a medida `aFracaoDasEncenacoesPertoDoFogo`) e o `aEncenacaoNaLuzEPertoDoFogoServe` da
`GameTestsV5` (com a B4: o mesmo lugar não serve à caçada na luz); no jogo, o
`/dd criatura abrigo tocha` (as luzes com relógio a ≤ 8 blocos), `tocha SEGUNDOS`, `tocha relogio SEGUNDOS` (o relógio também à luz sem
ele) e `encenacoes` / `encenacoes zerar` (a conta do mundo aberto); o roteiro `mods/dev/roteiros/ajuste-j4-tochas.txt`.

**O que o medido mostrou** (26/11/2026, na vaga leve): o `LuzesQueApagamTest` 3 de 3: a tocha de 3,0 a 6,0 min, a lanterna de 10,0 a 15,0,
a janela de 20 a 40 s; a conta do modelo da chuva com as constantes (não o código do pulso; a prova no jogo é o GameTest da chuva): 4,9 s
na mediana, 95% em 20,8 s, 94,5% até 20 s (200.000 sorteios, a fase do pulso junto); o anexo com 3 relógios grava com o chunk e volta
igual. O `AbrigoTest` (5 de 5) e o `LinguasDasCriaturasTest` (1 de 1) seguem
verdes. Os GameTests no cliente (o roteiro `ajuste-j4-gametests`, no mundo Devils Den; 28/11/2026 00:11, com o shader): 9 de 9 (a tocha
posta apaga no tempo com a chama baixa antes, no chão e na parede; a do `setBlock` não ganha relógio; a arrancada dá graveto e nos 3 s
volta inteira, a queimada dá graveto; o pilar leva o relógio; a lanterna e a abóbora; os blocos sem item e com a tabela certa; nunca
dentro do fogo; o da V5 invertido; a chuva, na Floresta Morta: a exposta apaga, a coberta e a lanterna não). As duas rodadas de antes
acharam dois defeitos, consertados: o relógio saía no `PlayerBlockBreakEvents.AFTER`, que a Fabric dispara antes do loot, e o
`dropsLike` antes do registro deixava a queimada sem loot (as lições ligadas acima). O `aEncenadaRecuaDoCalorENaoFoge` roda só no
servidor do trem (no mundo Devils Den o diretor de verdade tica as encenações junto). No jogo, a sequência de uma tocha só pelo `/dd`:
a chama baixa no 1º pulso e o apagar em 400 tiques (20,0 s), "pelo tempo". As pranchas (sem e com o shader) estão em
`docs/design/estudos/alpha-jogavel/ajustes-22-11/j4-*.jpg` e `j4s-*.jpg`: com o shader, a brasa da chama baixa brilha e a poça de luz
encolhe, e o toco queimado fica escuro.

### 4.16 O lampião (o Topo do Nether, etapa 3, 02/12/2026)

O pedido: `docs/design/estudos/topo-do-nether/00-pedido.md` (a seção O lampião): "dura pelo menos 5 vezes a tocha comum"; "apagado,
reacende com o botão direito, com uma tocha acesa na mão, no lampião posto no bloco; a duração volta a 5 vezes"; "quebrado, pode ser usado
na mão"; "o item guarda o tempo já aceso ao ser posto e retirado". A especificação, com as 8 decisões do agente e as correções dos
críticos no quadro do topo: `docs/design/estudos/topo-do-nether/03-etapa3-especificacao.md`. Mora no ramo `topo-e3` (a base é o `topo-e2`);
NADA disto está aprovado: as perguntas da seção 13 da especificação esperam o dono. Os números são PROPOSTA até ele mudar.

| a peça | o arquivo (em `mods/criaturas/src/main/java/com/devilsden/criaturas/`) |
|---|---|
| os 2 blocos, os 2 itens, a função de loot, as constantes, o reacender | `lampiao/Lampiao.java` |
| o aceso (a propriedade `baixa`, a forma, o `setPlacedBy`) e o apagado (o `use`) | `lampiao/BlocoDoLampiao.java`, `lampiao/BlocoDoLampiaoApagado.java` |
| a barra e a dica do item | `lampiao/ItemDoLampiao.java` |
| a etiqueta `tempo_aceso` e a conta pura | `lampiao/TempoDoLampiao.java` |
| a função `devilsden_criaturas:tempo_do_lampiao` | `lampiao/TempoDoLampiaoNoLoot.java` |
| o tipo, o pulso, a chama baixa, o apagar | `goals/abrigo/LuzesQueApagam.java` (o `Tipo.LAMPIAO`) |
| a arte, os modelos, as tabelas dos blocos, os nomes | `lab/gera_tochas.py` (a seção do lampião; as cores no `lab/test_gera_tochas.py`) |
| o drop | o 4º pool do `entities/piglin.json` ([[22-o-loot]]) |
| a luz na mão com o shader | o `block.properties` e o `item.properties` do `DevilsDenShaders` ([[24-os-graficos]], 7.2) |
| os comandos, os GameTests, os roteiros | `mods/dev`: `ComandosLampiao`, `gametest/GameTestsE3`, `roteiros/topo-nether-e3-*.txt` ([[05-ferramentas-de-teste]]) |

- **Dois blocos e dois itens:** o `lampiao` (aceso; a luz 15, e 11 com `baixa=true`) e o `lampiao_apagado` (0). Dois porque a luz na mão
  com o shader é a do ESTADO PADRÃO do bloco do item (a lição [[../aprendizados/o-iris-le-a-luz-na-mao-pelo-bloco-do-item]]). Do
  `LanternBlock` do jogo, só o pendurar e o alagar; a forma, os 6 modelos (o pai é só o `block/block`) e as texturas são nossos
  ([[arte-texturas-e-modelos]]): um lampião de vidro estreito com a vela dentro, o pé largo, a tampa, a chaminé e a alça de arame; pendurado,
  o gancho até encostar no bloco de cima. As propriedades partem do zero (não da lanterna do jogo, que só cai com a picareta): quebra na mão
  e volta inteiro. Sem receita; na aba de blocos funcionais do criativo.
- **O tempo no item:** a etiqueta `tempo_aceso` (o tempo JÁ aceso, de 0 a 35.999 tiques; ausente é cheio). O 1.20.1 não tem os
  componentes de item. A barra mostra o que resta (a cor fixa; o comprimento é o que se lê) e a dica diz "Resta N min de chama" e "A chama
  só corre com o lampião posto".
- **O pôr:** o `BlocoDoLampiao.setPlacedBy` (o `BlockItem.place`, depois do `placeBlock`) dá o relógio do anexo com o resto = 36.000 − o
  tempo do item e a janela da chama baixa de 60 a 120 s, sorteada ali; o item que já está na janela (o resto ≤ a janela) nasce JÁ com
  `baixa=true` (a luz 11; a revisão de 02/12/2026: antes, o `getStateForPlacement` punha a luz 15 e a chama só baixava no 1º pulso, 2 s
  depois). O `aoPor` (o sorteio das tochas) ignora o lampião. O do `setBlock` não ganha relógio: fica aceso e volta cheio.
- **O pulso** é o das tochas (a 4.15): 2 s, só em chunk que tica. Na janela, o mesmo bloco com `baixa=true` (a luz 15 → 11), a fumaça e o
  aviso `chama_baixou` ("o lampião, a chama baixa"); depois, a fumaça e o estalo a cada pulso. A chuva não o apaga (o `Tipo.LAMPIAO(false)`); e nem chegaria a ele: o lampião tem colisão e
  sobe o heightmap MOTION_BLOCKING, e o pulso pergunta o `isRainingAt` do próprio lugar, sempre falso para ele. O GameTest da chuva só
  confere que ele segue aceso; quem guarda a escolha é o `LuzesQueApagamTest`.
- **O fogo:** o aceso (a chama inteira e a baixa) é FOGO para a encenação e o nascer (o `chamaAcesa` com o `Tipo.LAMPIAO`, lido pelo
  `LugarDeNascer.ehFogo` e o `pertoDoFogo`): os pesadelos recuam do lampião posto como da tocha. O apagado não é fogo (o GameTest
  `oAcesoEFogoEOApagadoNao`, desde a revisão).
- **O apagar:** o `lampiao_apagado` (pendurado continua pendurado), o som da vela (`CANDLE_EXTINGUISH`), a fumaça e o aviso
  `tocha_apagou … o lampião, pelo tempo` com a idade.
- **O tirar:** a tabela `blocks/lampiao.json` com a função `tempo_do_lampiao` grava no item o tempo já aceso (pelo relógio, que só sai no
  próximo pulso); por qualquer caminho de quebra. Erro de até 40 tiques por vez (o pulso), até ~79 se o mesmo lugar é reocupado em menos
  de 2 s (o jogo guarda um tique por lugar e bloco).
- **O reacender** (`BlocoDoLampiaoApagado.use`): o clique direito com a tocha comum ou a das almas na mão no apagado posto: o aceso cheio
  (o relógio de 36.000), o riscar, a chama e a linha `[abrigo] lampiao_aceso em X Y Z`; a tocha não se gasta e não vai ao bloco ao lado
  (o `use` devolve o sucesso nos dois lados). A mão vazia e os outros itens: nada. Agachado, o jogo não chama o `use` do bloco (a tocha vai
  ao lado, como em todo bloco que se usa).
- **A luz na mão:** os pesadelos sentem o lampião aceso na mão (a `Percepcao.luzNaMao`: 15, mais que os 14 da tocha; o apagado, 0), com e
  sem o shader, de qualquer jogador. A luz VISÍVEL na mão só com o shader, e só para quem segura: ⚑ SEM o shader, a frase do pedido
  "quebrado, pode ser usado na mão" NÃO se cumpre como luz que o jogador veja (a medida abaixo); não conta como feita até o dono responder. Na mão o tempo não corre: na mão, o
  lampião é uma luz que não acaba (a decisão 3, que vai ao dono).
- **O drop:** o 4º pool do piglin (8% mais 2% por Saque, o aceso e cheio; [[22-o-loot]]); o `LampiaoSoNoPiglinTest` prova que nenhuma
  estrutura, móvel ou outra tabela o cita.

**Como rodar:** `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.TempoDoLampiaoTest` (e o `LuzesQueApagamTest`, o
`PiglinLootTest`, o `LampiaoSoNoPiglinTest`); `python -m pytest lab/test_gera_tochas.py -q -p no:cacheprovider`; os GameTests da
`GameTestsE3` (o roteiro `topo-nether-e3-gametests`); no jogo, o `/dd lampiao` e os roteiros `topo-nether-e3-*`; as fotos com o
`python lab/mede_lampiao.py <pasta> [e3|e3s]`.

**O que o medido mostrou** (02/12/2026, o ramo `topo-e3`, a semente 20261003; as saídas em `C:\Users\pedro\.devilsden-build-topo-e3\run\saida\`
e as fotos em `run\screenshots\`):

- **Os testes de unidade (a vaga leve, 21:15):** o `:criaturas:build` verde, 193 testes e 0 falhas (o `TempoDoLampiaoTest` 4 de 4, o
  `LuzesQueApagamTest` 4 de 4: o lampião 36.000 tiques, 5,0 × a tocha mais longa, a janela de 60 a 120 s; o `PiglinLootTest` 5 de 5, o
  `LampiaoSoNoPiglinTest` 1 de 1, que pegou na 1ª rodada a tag da picareta, inofensiva e aceita); o `RoteiroTest` 26 de 26; o
  `lab/test_gera_tochas.py` 6 de 6.
- **Os GameTests no cliente** (o roteiro `topo-nether-e3-gametests`, 23:06): **13 de 13, 0 falhas** (os 11 da especificação e os 2 da
  revisão). Antes: a 1ª rodada (21:15) deu 9 de 11, e os 2 defeitos eram dos TESTES: a luz do lugar no `apagaNoTempo` (7: a luz do lampião
  baixo do teste vizinho, a 4 blocos; a prova da luz ficou no roteiro) e o controle da chuva (o lampião tem colisão e sobe o heightmap: o
  `isRainingAt` do próprio lugar é sempre falso; o controle passou ao bloco de cima); a 2ª (21:20) deu 11 de 11; a 3ª, já com os 13
  (22:55), deu 12 de 13: o `oAcesoEFogoEOApagadoNao` leu no apagado a **luz 6 que vinha de fora** da área dele. A fonte, medida na 4ª (o
  log `[e3_fogo]`): o **farol** (`minecraft:beacon`, a luz 15) que o próprio GameTest põe em (−1, −1, −1) do bloco de estrutura de cada
  teste que termina (o `ReportGameListener.spawnBeacon`); o do teste anterior (o `oBlocoComOModeloNosso`, no mesmo lugar) ficava a 9
  blocos do pé: 15 − 9 = 6. O teste agora roda dentro de uma caixa fechada de pedra (o chão, as 4 paredes e o teto; a caixa do
  `pertoDoFogo`, ±4 do pé, é toda dele), com a mesma asserção.
- **Os GameTests no servidor de testes (o `:dev:runGametest`, 03/12/2026, o ramo `topo-e5` com o `topo-e4`): 262 de 262 em 2 rodadas**
  (06:18 e 06:19, a vaga1). No trem do 41º expresso (06:11, 262 testes) o `apagaNoTempo` falhou: "a luz do lugar não caiu ao apagar: 7
  (antes do lampião, 3)"; no do 40º passara com o antes 7 e o apagado 7. A fonte, medida pelo log `[e3_apaga]` (as fontes até 15
  blocos do lugar): um **farol** (`minecraft:beacon`, a luz 15, o que o `ReportGameListener.spawnBeacon` põe no canto (−1, −1, −1) de
  um bloco de estrutura) em (11, −61, −1), já lá no começo do teste, a **8 blocos** do lugar (14, −59, 2): 15 − 8 = 7. Com os testes
  das etapas 4 e 5 a ordem dos lotes mudou (o `e3_apaga` passou a ser o 2º lote, logo depois do `e3_baixa`; no trem do 40º era o 4º);
  o "antes" (3) era lido enquanto a luz do farol ainda se espalhava. Agora o teste
  roda na mesma caixa fechada de pedra do `oAcesoEFogoEOApagadoNao`, espera o lugar ficar escuro, lê o "antes" (0) e só então põe os
  lampiões; a asserção é a mesma. Medido nas 2 rodadas: o antes 0, o aceso 15, o apagado 0 (o farol segue lá, a 8 blocos, de fora da
  caixa). O `oItemNoFimPoeComAChamaBaixa`, que também lê a luz do lugar (e pede o 11 exato), entrou na caixa pelo mesmo motivo (o log
  `[e3_item_baixa]`: um farol a 12 blocos). Os outros GameTestsE3 leem a emissão do estado, não a luz do lugar.
- **A luz medida** (`/dd lampiao luz`, 3 lampiões sozinhos): o aceso 15, 14, 13 … 5 (−1 por bloco, de 0 a 10 blocos); a chama baixa 11,
  10 … 1; o apagado 0 em todos.
- **A troca no mundo** (o roteiro `topo-nether-e3-troca`, 22:56 a 23:00, sem `setBlock`: o jogador em sobrevivência põe pelo `usar`; a
  `luz_do_lugar` é a do motor de luz do mundo): o **A**, com o resto 2.500, nasceu **aceso (a luz do lugar 15; 15, 14 … 5 de 0 a 10
  blocos a leste)**, `chama_baixou` com o resto 1.980 (a janela sorteada 1.998; o pulso de 2 s), aos 1.376 de idade **baixo (11; 11 … 1)**
  com o resto 1.140, e `tocha_apagou … o lampião, pelo tempo` com a idade 2.520 (126 s): **apagado (0 em todos), sem relógio**. O **B**,
  com o resto 200 (abaixo da menor janela), nasceu **JÁ com a chama baixa** (aos 7 tiques: a luz do lugar 11; 11 … 1; a janela 1.644) e
  apagou com a idade 200 (10,0 s): **0 em todos**, sem relógio. A luz 15 do item no fim (a de antes da revisão) não apareceu.
- **As fotos sem o shader** (o `lab/mede_lampiao.py`, a luma do recorte do meio, a chama; o arquivo
  `run\screenshots\mede_lampiao.json`, com o `e3` e o `e3s`, refeito na revisão de 02/12/2026 com as fotos de 21:47-21:48): à meia-noite o
  aceso 72,9 (o máximo 242,0), a chama baixa 60,4 (162,9), o apagado 46,4 (127,8), a lanterna do jogo 86,9: **o aceso é 1,57 × o
  apagado** (a régua: ≥ 1,5). De dia, 73,1 / 72,7 / 71,2 (o máximo do aceso 242, a chama; o dos outros, ~192, a cera). ⚑ Os números da 1ª
  escrita (a baixa 61,1, o apagado 46,2, a lanterna 87,1, a razão 1,58) não se reproduziam: a rodada com o shader tinha escrito por cima
  do `e3` no JSON (o script agora junta os prefixos).
- **O tempo no item** (o roteiro `topo-nether-e3-tempo`, em sobrevivência, pelo passo `usar` e pela quebra do jogador): posto cheio, o
  relógio 36.000; 6.000 tiques depois, **t1 = 30.000** (a régua: ± 40); quebrado e pego, **t2 = 6.000** na etiqueta; posto noutro lugar, o
  relógio 30.000; mais 6.000, **t3 = 12.000** (± 80); 3 s depois, **t4 = 0 relógios** no raio de 32. Exatos.
- **O reacender** (o roteiro `topo-nether-e3-reacender`, em sobrevivência): apagado pelo relógio de 3 s; com 4 tochas, o clique direito
  (`SUCCESS`) deu o aceso com o resto **36.000**, as **4 tochas seguem 4**, 0 tochas nos 6 vizinhos e no raio de 8; a mão vazia e o
  graveto deixaram o apagado; a tocha das almas reacendeu (36.000, as 2 seguem 2).
- **O drop** (o roteiro `topo-nether-e3-drops`, no Leito Seco): o lampião em **144 de 2.000 rolagens (7,2%)** e numa 2ª série **167 de
  2.000 (8,35%)** (a régua: 8% ± 1,5); 0 no Nether real (a tabela vazia); 0 obsidiana; a carne em 2.000 de 2.000; nas 200 mortes de
  verdade, **12 lampiões (6%)**.
- **A luz na mão SEM o shader** (o roteiro `topo-nether-e3-mao`, a sala fechada à meia-noite, o brilho 0,5): a luma média do chão com a
  mão vazia 11,84; a tocha, o aceso, o apagado e o aceso na secundária, 11,80 todos (o máximo 14,0 em todos). **Sem o shader nada
  aparece** (o FATO que vai ao dono: a decisão 4): a frase "quebrado, pode ser usado na mão" NÃO está cumprida sem o shader.
- **O desempenho** (o roteiro `topo-nether-e3-desempenho`, o tique do servidor por 60 s): sem lampião 2,476 ms (antes) e 2,126 ms
  (depois); com **255 lampiões** acesos com relógio, **2,249 ms** de média, o p99 2,96 ms, o pior 12,6 ms (a régua: ≤ a base + 0,3 ms e o
  p99 < 50 ms: passa).
- **A duração lado a lado** (o roteiro `topo-nether-e3-duracao`, o lampião cheio e uma tocha comum postos pelo `usar` no mesmo instante,
  o jogador parado a ~8 blocos, 21:55 a 22:25): a tocha `chama_baixou` com o resto 553 e **`tocha_apagou … a tocha, pelo tempo` com a
  idade N_t = 4.960 tiques (4,1 min)** — a 1ª tocha natural medida do começo ao fim no jogo, dentro dos 3 a 6 min; o lampião com o resto
  24.000 aos 10 min e 12.000 aos 20 min, `chama_baixou` com o resto 1.520 (a janela de 1.200 a 2.400) e **`tocha_apagou … o lampião, pelo
  tempo` com N_l = 36.000 tiques (30,0 min)**. A GARANTIA é **5,0 × a tocha mais longa possível** (36.000 = 5 × 7.200), exata e sem
  folga; o N_l / N_t = 7,26 desta rodada é o de UMA tocha sorteada. Se a chama baixa contar como "apagando", o pior caso é 4,94 × (o
  lampião 36.000 − 2.400 contra a tocha 7.200 − 400): vai ao dono (a pergunta 2). O bloco terminou apagado.
- **Com o shader** (o perfil ALTO; os roteiros `-shader`, com "Using shaderpack: DevilsDenShaders.zip" no log; a 1ª rodada, 22:25, saiu
  SEM o shader porque o `iris.properties` sem degrau escolhido fica com o `enableShaders` false, e os roteiros passaram a escolher o ALTO
  antes das fotos): à meia-noite o recorte da chama do aceso 104,9 contra o apagado 37,7 (**2,78 ×**), a chama baixa 59,6, a lanterna do
  jogo 142,1. **A luz na mão** (a luma média do chão): a mão vazia 15,59, **a tocha 50,44, o lampião aceso 52,40 (≥ a tocha × 0,95 e ≥ 3 ×
  a vazia: passa), o aceso na mão secundária 52,43, o apagado 15,59** (= a vazia). O critério "a armação do aceso não brilha" (o anel do
  `lab/mede_lampiao.py`) não se mede assim: o anel em volta pega o chão iluminado pela própria chama (146,6 no aceso, 69,8 no apagado); as
  pranchas lado a lado vão ao dono.
- **As pranchas** para o dono (o "nada da Mojang" e o desenho são dele): `docs/design/estudos/topo-do-nether/e3-lampiao-sem-shader.jpg` e
  `e3-lampiao-shader.jpg` (de dia e de noite, de perto o aceso e o apagado, os pendurados e o chão com o aceso na mão).

## 5. A caça (a V4, pacote 1)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V4.md` (o pacote 1); a lista: `docs/design/estudos/alpha-jogavel/lista-v4p1.md`. As
palavras do dono: "não pode ser facilmente eliminada [...] só deixá-la meio atordoada ali por algum tempo, mas depois, logo em seguida, ela
volta a te perseguir. A fraqueza dela vai ser o fogo, calor e a luz do sol" ([[../design/03-alpha-jogavel]], `:39-42`). Tudo além disso é
PROPOSTA (os números, o jeito); cada número é uma constante com nome, trocável numa linha, e a V5 (a calibração) os ajusta pelo medido. O
abrigo (o roer, as portas, a fogueira, as trapaças, a navegação) é o pacote 2 da V4.

### 5.1 Onde mora cada peça (a família V-e)

| a peça | o arquivo (em `mods/criaturas/src/main/java/com/devilsden/criaturas/`) |
|---|---|
| a visão pela luz no jogador, o facho, o ângulo do flanco | `percepcao/Percepcao.java` |
| os raios da escuta (conta pura) | `percepcao/RaiosDaEscuta.java` |
| o ouvido (os eventos do jogo → a pista), a lista das criaturas carregadas | `percepcao/OuvidoDaCriatura.java` e `mixin/OuvidoDoMundoMixin.java` |
| a caça de cada criatura (a percepção, a memória, a pista, a presença, os degraus, a imunidade, a volta mudada, o sol) | `goals/caca/Caca.java` |
| os números pela semente (o golpe, a memória, as velocidades, a presença) e o jeito de cada temperamento (o gene da V2) | `goals/caca/NumerosDaCaca.java`, `goals/caca/JeitoDaCaca.java` |
| as metas: a investida (o facho, o flanco, o aviso, o bote, o golpe), a busca, rondar, a fuga do fogo | `goals/caca/MetaDaInvestida`, `MetaDaBusca`, `MetaDeRondar`, `MetaDaFuga`, registradas no `MetasDaCaca` |
| os degraus na máquina (o grande, o fogo, o enterrar e voltar), as fases novas | `entidade/MaquinaDaCriatura.java`, `entidade/Fase.java` (FUGINDO e SUMIDA, no fim) |
| os eventos novos (o recuo 104, o sem efeito 105) | `entidade/EventosDaCriatura.java` |
| a entidade: o golpe, o escudo, a armadura × 3, a escalada, a volta da terra, a API do pacote 2 e da V5 | `entidade/CriaturaDoVirus.java` |
| os testes sem o jogo | `src/test/.../DegrausDoAtordoadoTest`, `PercepcaoEEscutaTest`, `NumerosDaCacaTest` |
| os GameTests (cada um num lote próprio) | `mods/dev/.../gametest/GameTestsV4.java` (a família dev-gt-v4) |
| o roteiro do jogo | `mods/dev/roteiros/alpha-v4p1.txt` |

### 5.2 A percepção

- **A visão pela luz no jogador** (`Percepcao.alcance`): a luz nos olhos é a do jogo para os monstros (`getMaxLocalRawBrightness`: o maior
  entre a luz de bloco e a do céu menos o escurecer da hora). O escuro (≤ 3) dá 8 blocos, agachado 4; a penumbra (4 a 7) de 16 a 24, agachado
  × 0,75; o claro (≥ 8) de 48 a 64; a luz na mão (um item cujo bloco emite ≥ 8: a tocha, a lanterna, a tocha das almas) também de 48 a 64;
  sempre a ≤ 3. A céu aberto à meia-noite a luz é 4 (a penumbra: 16 blocos); debaixo de um teto, ≤ 3 (o escuro). A linha de visão é a
  VISUAL (o vidro deixa ver), e a folha da porta e do alçapão tapa a vista dela como a de todo mundo: o `getVisualShape` do
  `PortaAbertaMixin` devolve a forma do jogo (a 8ª onda, 22/11/2026; antes, a folha aberta sumia também da linha de visão dela, e a
  veneziana de alçapão no vidro não escondia o jogador: o GameTest `aVenezianaEscondeOJogador`). Sem cone: ela não precisa estar virada.
  O dilema: com luz, seguro de perto e visto de longe; no escuro,
  escondido se quieto.
- **O ouvido** (`OuvidoDaCriatura`): os eventos do jogo (os das vibrações do sculk) com a regra que o jogador conhece (agachado, o passo, o
  pouso, o nado e o tiro não contam; a lã tapa), cada um até o seu raio: andar 12, correr 24, pousar 12, pôr ou quebrar bloco 16, abrir ou
  fechar contêiner de metal 16, de madeira ou tecido 7, de outro material 10, a porta e o alçapão de metal 16 e de madeira 8, comer e beber
  6, a luta 24, o tiro 16, a flecha que cai 12, a explosão 48. O material sai do tipo de som do bloco (o do jogo e os do núcleo); quando a
  S0 trouxer o `MateriaisDaMobilia`, a troca é no `OuvidoDaCriatura.classe`. FATO: o `VibrationSystem` do Warden não serve: ele manda a
  partícula do sculk até o ouvinte (`VibrationSystem.java` l. 285-287) e o despacho do jogo só procura ouvintes até 16 blocos
  (`GameEventDispatcher.java` l. 20-48): por isso o mixin no começo do `ServerLevel.gameEvent`. O barulho do criativo e do espectador não chama.
- **O que ela faz com o que percebe** (`Caca`, a cada 4 tiques): vendo, caça (o jogador de verdade); sem ver, vai ao último ponto conhecido
  (o que viu, o que ouviu, a região que o diretor apontou) e procura em volta; sem perceber por 6 a 12 s E a ≥ 20 a 32 blocos, ela o perde
  (a PROCURA). A caçada não para: só o atordoado, o amanhecer (o diretor) ou o sol. Rondando para o diretor (a ESPREITA), ela vê e vigia,
  mas só caça quem chega a 6 blocos; o barulho a manda procurar.
- **Quem está na graça** (21/11/2026, com o conserto da graça da V5-p1): o jogador que uma criatura pegou nesta noite
  (`DiretorDaNoite.emGraca`) não é escolhido como alvo novo (`Caca.acharQuemVe`) até o amanhecer: em grupo, a caçadora de outro jogador,
  que volta em 10 a 30 s, não o caça de novo. O GameTest `naGracaNinguemOEscolheComoAlvo` (o lote `v4_graca`). Nem na volta (21/11/2026,
  a reverificação, N11 e N24): depois de um atordoado ou de um enterrar, o `Caca.aoVoltar` e o `alvoParaAVolta` não retomam quem está na
  graça, nem o alvo de agora nem o último visto. O GameTest `aGracaValeNaVolta` (o lote `v4_graca_volta`).

### 5.3 As metas (a prioridade 4; o boiar na 3; o abrigo usa 1 e 2)

- ⚑ **A presa** (o Topo do Nether, etapa 4, 02/12/2026; a 11.5): a `MetaDaPresa` na prioridade 3 (o MOVE e o LOOK), acima do rondar e
  da busca: sem jogador percebido, na ESPREITA ou na PROCURA, ela caça o mob do Nether que vê fora do abrigo. Nunca junto do susto (um exige
  o jogador, o outro nenhum); a presa larga no tique em que o jogador é percebido.
- ⚑ **O susto** (a J3, 26/11/2026; a seção 9): no escuro, sem luz nenhuma, a `MetaDoSusto` (na prioridade 3, acima da investida) toma o
  lugar do aviso, do bote e do golpe: o aviso do susto, o bote ao rosto, o susto (o evento 108) e a morte. Com luz (na mão ou nos olhos),
  a investida abaixo, como sempre.
- **A investida** (a CACA): segue o jogador na velocidade da caça (5,0 a 5,8 blocos/s pela velocidade do genoma, −30 a −50% na luz de bloco
  ≥ 8 nos pés dela); de 3 a 7 blocos, com a linha do golpe e fora do facho, o AVISO (12 a 20 tiques, parada, de frente, o evento 102) e o
  BOTE (7,0 a 7,5 blocos/s em linha reta por 20 a 30 tiques, o evento 100); encostada, o golpe a cada 20 a 30 tiques.
- **O facho:** a luz na mão afasta só no cone de ±35° do olhar e a ≤ 8 blocos: ela recua (20 a 40 tiques, a marca RECUANDO, o evento 104;
  3 a 5 s até poder recuar de novo) e flanqueia: vai direto ao ponto a ~115° do olhar dele, a 4 a 6 blocos, pelo lado em que já está (o
  caminho fica fora do cone); nas costas (≥ 100°), o aviso e o bote. Quem a encara com a luz a ≤ 12 blocos é flanqueado sem ela entrar no
  facho.
- **A presença:** 20 a 40 s (pela semente) à vista dele a menos de 12 blocos, sem recuar, viram o aviso e o bote mesmo no facho (nunca com
  a fogueira acesa, abaixo). Não há "recolher" por presença.
- **A fogueira acesa segura o bote** (21/11/2026, a revisão independente; o achado grave: o raio só existia no caminho, e o bote, pelo
  controle do corpo, entrava nele e golpeava quem estava ao lado da fogueira): com o alvo no raio de uma fogueira acesa (de 4 a 6 blocos,
  o mesmo do caminho, `CustosDoCaminho.raioDaFogueira`; o `FontesDeCalor` da V-n, só lido) ou com a reta dela até ele passando pelo raio,
  nada de aviso nem de bote, nem o do flanco, nem com a presença estourada: ela espera na borda (o caminho fecha os nós do raio; o destino
  da aranha se apaga, para a que escala não seguir reto para dentro). O bote para no tique em que o próximo passo entraria no raio; o
  flanco escolhe pontos fora dele; de dentro do raio, nenhum golpe (`Caca.fogueiraSegura`, `noRaioDaFogueira`, `foraDoRaio`).
- **A busca** (a PROCURA): vai à pista e procura em volta, em pontos a 4 a 10 blocos, de 3 a 6 s cada, na velocidade de 3,5 a 4,0.
- **Rondar** (a ESPREITA): pontos a até 16 blocos, fora da vista de todo jogador (desde 21/11/2026, fora da TELA: o cone de 80° da V5,
  `Visao.naTela`, e não os 60° do "viu de fato": ela nunca aparece no campo de visão), o escuro primeiro, as poses de espera de 3 a 8 s (a pose
  é da V3), a 2,5 a 3,0 blocos/s.
- **A fuga do fogo** (a FUGINDO): corre para longe de quem a queimou até se enterrar.

### 5.4 O atordoado em degraus, a imunidade e a volta mudada

| o degrau | quando | o que acontece |
|---|---|---|
| o acumulado | a barra (40) no piso com menos de 40 de dano nos últimos 100 tiques | caída de 4 a 8 s, o levantar de 1 s (o evento 103), volta |
| o grande | 40 ou mais em 100 tiques, ou explosão | cai (2 a 3 s), se enterra (2 s), some (invisível, invulnerável), sai da terra (2,46 s) perto do alvo, a 12 a 24 blocos e fora da vista dele (desde 21/11/2026, fora da TELA: o cone de 80°, `CriaturaDoVirus.pesNaTela`); tudo em 15 a 30 s |
| o fogo e o calor | qualquer dano de fogo (o fogo, o queimar, a lava, o magma, a bola de fogo), sem esperar a barra; vale até sobre a caída | grita (101), foge (1,5 a 3 s), se enterra (o fogo apaga), some de 45 a 120 s × 0,75 a cada vez na mesma noite (mínimo 20 s), sai da terra perto do alvo; a marca QUEIMADA |
| o sol | em qualquer mundo com o dia (a entidade não depende do mundo Devils Den): o relógio fora da faixa da noite (12.600 a 23.459) e o céu à vista dos olhos, conferidos a cada 20 tiques | grita e se enterra (sai do mundo) |

- **A imunidade:** de 8 a 15 s desde a volta, pela mesma classe (o DANO: o acumulado e o grande; o FOGO). Nela, o golpe é "sem efeito": o
  `hurt` devolve falso (sem dano, sem o tranco vermelho, sem recuo) e o evento 105 (o baque surdo da V6) sai no máximo a cada 10 tiques; o
  fogo na imunidade do fogo apaga nela. O fogo contínuo não a segura caída: a imunidade e o −25% seguram.
- **A volta mudada** pelas regras da V2 (a seção 3): no COMEÇO do atordoado, o `Marcas.aoAtordoar(volta, genoma, causa)` (o fogo seca a
  crosta e conta a queima; o grande tira um braço, o toco novo; o acumulado e o sol não marcam na hora); na volta (o LEVANTOU do acumulado e
  o sair da terra do grande e do fogo), o `Marcas.aoLevantar(volta, genoma)` (+1 volta, o toco vira broto, o broto cresce); a marca QUEIMADA
  no fogo. As `queimas` da V2 dão o −25% (a VOLTA viaja no `EstadoDaNoite`: a recriada na mesma noite lembra; com a Q14 desligada, a conta
  fica na criatura). Na volta, ela retoma o último alvo (vivo, no mesmo mundo, a ≤ 64 blocos e fora da graça: a CACA do ponto em que ele
  está); senão, a PROCURA no último ponto. Quem está na graça (o `DiretorDaNoite.emGraca`) não volta a ser alvo, nem o de agora nem o último
  (o `Caca.aoVoltar` e o `alvoParaAVolta`; a reverificação de 21/11/2026, o N24; o GameTest `aGracaValeNaVolta`).

### 5.5 O golpe, o escudo, a armadura e a escalada

- **O golpe:** de 3 a 6 por criatura (pela semente; um modificador sobre o dano 4 da V0, que fica a base), 1 a cada 20 a 30 tiques, o alcance
  2,2 blocos de centro a centro; a armadura conta (o tipo de dano da V0).
- **A linha do golpe** (21/11/2026, a revisão independente: o golpe atravessava a parede de 1 bloco, com os dois colados, os pés a 2,0
  blocos, e o faro dava o "ver"): o golpe, o aviso e o bote pedem a linha de COLISÃO do olho dela ao olho ou ao meio do corpo dele
  (`Percepcao.linhaDoGolpe`; a parede, a porta fechada, o vidro e o painel a cortam: o vidro e o painel têm a forma VISUAL vazia). O "ver"
  segue pela VISUAL e pelo faro: ela o vê pela janela e o sente através da parede, mas não golpeia através delas. Colada na parede sem a
  linha, ela segue o caminho (dá a volta pela passagem) em vez de parar ali; esperando (na parede sem passagem, ou na borda da fogueira),
  o caminho se refaz a cada 10 tiques.
- **A armadura gasta × 3** (Q25, `GASTO_DA_ARMADURA`): o que o golpe do jogo gastou de cada peça, mais 2 vezes isso (o encantamento da
  durabilidade vale).
- **O escudo:** no bote, o `canDisableShield` é verdadeiro: o golpe que bate no escudo erguido o desarma (o `Player.disableShield(true)`, 100
  tiques), a regra do machado que o jogador já conhece.
- **A escalada:** quando o gene escala (a V2; hoje falso) e ela bate na parede andando, a marca ESCALANDO e o `onClimbable`: a física da
  aranha dá ~2,35 blocos/s ((0,2 − 0,08) × 0,98 × 20). A navegação da aranha é do pacote 2.

### 5.6 Os temperamentos (o comportamento; o gene é da V2, o som da V6)

O jeito vem do gene da V2 (`Genoma.temperamento()`, as fatias e o filtro da silenciosa nas noites 1 e 2 são dela; o `JeitoDaCaca.de`); com a
Q26 desligada, todas caçam do jeito COMUM. A que espreita, vista a mais de 6 blocos, sai da vista e
flanqueia; a corredora caça a 5,8, perde em 6 s e dá dois botes seguidos; a paciente caça a 5,0, fica a 10 a 14 blocos enquanto vista e,
perdido o jogador, espera parada de 5 a 10 s; a barulhenta grita (101) ao achar o alvo a mais de 16 blocos e a cada 15 a 25 s; a
silenciosa (`silenciosa()`) é para a V6.

### 5.7 Os contratos

| a frente | o que a caça deixa | os nomes |
|---|---|---|
| a V4, pacote 2 (o abrigo) | o enterrar e voltar; a noite; a escalada; as prioridades; os eventos | `enterrarEVoltar(int tiquesSumida, BlockPos destino)` (null: perto do alvo, fora da vista), `noite()`, `pesada()`, `onClimbable` com a marca ESCALANDO; as metas do abrigo em 1 e 2, as da caça em 4; os eventos `EventosDaCriatura.ROER` (106) e `BATER` (107), reservados para ele |
| a V5 (o diretor) | as ordens de sempre, a pista, a noite; e a caça LÊ o `ContextoDaNoite` dela (desde o merge do `alpha-v5p1`, 20/11/2026) | `ordenar(Ordem)`, `darPista(BlockPos)` (o ponto a 12 a 24 blocos; com a ordem PROCURAR, ela vai lá), `setNoite(int)`, `setPesada(boolean)`; a `VOLTA` (o `EstadoDaNoite` a guarda); os logs `[caca] achou`, `perdeu`, `atordoada`, `voltou`. A caça lê: a `contida` (não pega alvo novo nem reengaja pelo som), a `encenada` (o vulto e a revelação: não percebe, e as quatro metas ficam paradas pelo `Caca.livre()` no `canUse`), o `atordoado` (× 1,3 no Fácil, no acumulado, no grande e no fogo), o `golpe` (o teto da caçada de ensino); e chama o `ConquistasDaNoite.recuouDoFacho` no recuo do facho |
| a V2 (o genoma) | usa a conta dela | o `Marcas.aoAtordoar` no começo do atordoado e o `Marcas.aoLevantar` na volta (o `Caca.causaDe(degrau)` dá a `Marcas.Causa`; o sol, a SOL); o `temperamento()` no `JeitoDaCaca.de`; as `queimas` no −25%; o `escalador()` liga a escalada |
| a V3 (as ações) | as fases e os eventos | as fases FUGINDO (7) e SUMIDA (8, invisível, a pose DIGGING); os eventos 100 (o bote), 101 (o grito), 102 (o aviso), 103 (o levantar), 104 (o recuo), 105 (o sem efeito) e, reservados para o abrigo (o integrador, 20/11/2026), 106 (o roer) e 107 (o bater); as marcas RECUANDO, QUEIMADA, ESCALANDO |
| a V6 (o som) | os eventos e a silenciosa | o `SonsDaCriatura.evento(c, id)` recebe 104 e 105; `c.silenciosa()` |
| a S0 (o material) | a escuta pelo material | o `OuvidoDaCriatura.classe(BlockState)` troca para o `MateriaisDaMobilia` |
| a V0 | o GameTest dela | o `GameTestsV0.atordoaEVolta` com o `timeoutTicks` 800 (o sim do integrador, 20/11/2026): a pancada de 1000 é o dano grande |

### 5.8 Como rodar

- **Os testes sem o jogo:** `gradlew.bat :criaturas:test` (a máquina com os degraus, as contas do fogo e do grande, a visão pela luz, o ângulo
  do flanco, os raios, os números em 10.000 sementes, as fatias dos temperamentos).
- **Os GameTests:** `gradlew.bat :dev:runGametest` (o trem): os 10 da `GameTestsV4`, cada um num lote próprio (`v4_*`); cada um põe a
  meia-noite (o mundo do GameTest é de dia, e ao ar livre de dia ela se enterra: o sol), tira, no começo, as criaturas e os jogadores de
  teste que outros testes deixaram, e no fim os seus. Regra para todo GameTest com criatura ao ar livre: a noite e um lote só dele.
- **No jogo:** `bash rodada_em.sh <worktree> <pasta> alpha-v4p1` (a meia-noite com o jogador parado, a tocha na mão, o fogo aos pés dela;
  as linhas `[caca]` e `[noite]` do log e as fotos).

### 5.9 O que o medido mostrou (20/11/2026)

| a prova | o medido |
|---|---|
| os testes sem o jogo (`:criaturas:test`, a vaga leve, 02:58) | 39 de 39 nas 8 classes: os 16 novos da V4 (`DegrausDoAtordoadoTest` 8, `PercepcaoEEscutaTest` 5, `NumerosDaCacaTest` 3) e os 23 da V0 (a máquina da V0 continua verde com as fases novas) |
| as faixas em 10.000 sementes | o golpe, a memória, a distância de perder, a presença, as velocidades e o freio na luz dentro das faixas; o golpe de < 3,2 a > 5,8 e a caça de < 5,05 a > 5,75 (variam de verdade); cada temperamento de 5 a 35%, a silenciosa de 5 a 10% (depois do merge da V2, pelo gene dela) |
| depois do merge da V2 (`alpha-v2p1`, `09b38ca3`), a vaga leve (04:19) | `:criaturas:test`: 59 de 59 nas 11 classes (os 16 da V4, os 23 da V0 e os 20 da V2); `:dev:test --tests SaisTest` verde (o dev compila com a `GameTestsV4` e a `GameTestsV0` mudada; os sais `0xA1FA_0400L` a `0407L` sem dono repetido) |
| a rodada 1 (`alpha-v4p1`, o mundo `teste_alpha_v4p1`, a semente 20261003, 04:20 a 04:25) | "criando o mundo: 1"; o diretor a pôs a 41,9 blocos, à meia-noite; a CACA por 1 min com o jogador parado em sobrevivência; o fogo aos pés dela: `[caca] atordoada (FOGO) por inFire`, a FUGINDO de 50 tiques e depois a SUMIDA nas duas contagens seguintes; nenhum "Invalid rotation" nem "Failed to load model"; nenhuma exceção além da do Realms (a conta de teste). As 7 fotos, sem a visão noturna e no brilho padrão: a noite escura do Ermo, ela não aparece no quadro (o jogador olha para um lado só); a perseguição vista pede a captura da E1 |
| os GameTests no 3º expresso (`expresso-3-trem`, `ca45dc0a`, 20/11/2026 06:17) | 8 de 10 verdes (o acumulado, o grande, o fogo, o sem efeito, o facho e o flanco, o escudo, a velocidade, a escuta); os 10 da V0 verdes com a caça. As 2 falhas eram do TESTE, consertadas sem afrouxar: (1) a armadura vestida no jogador de teste não protegia, porque o jogo só aplica os atributos dela no tique do ser vivo (o `detectEquipmentUpdates`) e ele não tica: agora o teste aplica os atributos ao vestir e confere os 15 de armadura; (2) na sala recém-fechada, o motor de luz leva alguns tiques para tirar a luz do céu, e nesses tiques o jogador estava na penumbra da meia-noite (12 blocos agachado): agora os sentidos dela só ligam com a sala escura. O conserto vai no próximo expresso |
| o 6º expresso (20/11/2026 ~10:40, com o abrigo, o corpo em Java e o som de cada material) | o `obotedesarmaoescudo` falhou: a semente do teste (20261120) ESCALA, e com o abrigo ela ganhou a navegação da aranha (o `WallClimberNavigation`), que guarda o último destino pedido e, sem caminho, empurra o controle de movimento até ele a cada tique, na velocidade velha (`WallClimberNavigation.java` l. 43-60); o `stop()` não o apaga. No jogo, a que escala andava no aviso (que é parado) e corria o bote na velocidade da caça, para o canto do bloco do alvo; perto, o golpe comum (sem o bote) não desarma o escudo. O conserto na caça: o `Caca.pararANavegacao()` (o `stop()` e o destino guardado apagado pelo `mixin/AlvoDaAranhaAcessor`) onde a caça assume o movimento. E o jogador de teste agora fica de pé num chão de pedra (ele não tica, então não cai: posto no ar, o caminho até ele não fecha, e o abrigo leria a trapaça do buraco) |
| o 11º expresso (20/11/2026 21:13, `6986ce08`, com o bote contra quem foge) | o `obotedesarmaoescudo` falhou de novo, por tempo (500 tiques sem desarmar), e a causa NÃO era o bote contra quem foge: o jogador de teste não tica (nem anda nem cai; o recuo do golpe só muda a velocidade dele), o teste o repõe no mesmo ponto, e o `alvoFoge()` fica falso. A causa: o conserto do 6º apagava o destino da aranha no aviso e no recobrar, mas NÃO a cada tique do bote, e a sonda do abrigo (o `MetasDoAbrigo.alcanca`, o `createPath` do `RoerOAbrigo.canUse` a cada 20 tiques) o guarda de novo; o tick da navegação, que roda depois das metas (`Mob.serverAiStep`), reapontava o bote para o canto do bloco do alvo na velocidade DELA (`WallClimberNavigation.java` l. 47-54): a da caça, ou 0 na navegação que nunca andou (o aviso logo à vista, ~1 em 8 pelas fases do tique; o `speedModifier` só muda num `moveTo` que deu certo). Com 0, o bote parou no lugar; parado a menos de 3 blocos, ela chega encostada e fica no golpe comum, que não desarma, contra um jogador que nunca se afasta. Era sorte: 7 rodadas verdes antes (os expressos 7 a 10, as 2 arenas, a fumaça), mas 3 delas (o expresso 10 e a fumaça com 8 barras do progresso, a arena 1 com 7; uma barra a cada 20 tiques) levaram de ~54 a ~114 tiques na caça, mais do que um aviso e um bote (~20 a 40): pela conta, o bote travado que parou a 3 blocos ou mais e deu lugar a um 2º aviso. O conserto: o `Caca.pararANavegacao()` a cada tique do bote parado; o teste agora sonda a cada tique e confere o 1º bote, a velocidade e o alvo de cada tique do bote e o jogador nunca lido como quem foge (sem o conserto, falha sempre no 1º tique do bote) |
| a revisão independente (21/11/2026, o workflow `wf_26b31566-1ea` e os céticos `wf_3e7398bf-403`, sobre o main `71ad5ffc`) | 4 achados da caça, CONFIRMADOS: (1) a fogueira acesa não segurava o bote (grave): o conserto acima, e os GameTests M-G5 (os raios 4, 5 com a que escala, e 6; o jogador a céu aberto a 1 bloco da fogueira, ela a 8); (2) o golpe atravessava a parede de 1 bloco: a linha do golpe, e os GameTests M-G6 (a parede de pedregulho na N1 e na N2, o painel de vidro na N1 e na N2) e M-G7 (o cômodo com a passagem: todo dano com ela dentro, e ela entra); (3) o sol sem teste que falhe: o GameTest A-G5 (`v4_sol`, ao meio-dia; o grito, o ENTERRANDO em ≤ 20 tiques, fora do mundo em ≤ 80; a coberta fica), com o tique de cada evento guardado no servidor (`CriaturaDoVirus.emitidoEm`); (4) as mensagens fixas em português: nenhuma no código da caça (as do abrigo são da V4-p2). Os GameTests provam-se no trem |

### 5.10 A calibração do jogador sintético (a V5-p2, 20/11/2026)

O medido pela V5 (a seção 8.7 e a 8.8; 1.152 caçadas na N3): o PARADO morria em 100% (a meta, 40 a 70%), o CORREDOR em 0% (a meta, 10 a
25%), a TOCHA em 0% (a meta, < 5%: bate). O que mudou na caça (aceito pelo integrador, ~18:00):

- **O bote contra quem FOGE** (o `Caca.alvoFoge()`: o alvo anda para longe dela a 2 blocos/s ou mais, pela posição a cada tique, porque o
  jogador sintético anda pelo `move`): o aviso é ANDANDO (o giro, o evento 102, avisa do mesmo jeito, e ela segue atrás dele na velocidade
  da caça), a até 5 blocos (`MetaDaInvestida.BOTE_EM_QUEM_FOGE`), e não há o recobrar parado depois do bote. Contra quem não foge, o aviso
  parado e o recobrar ficam. A causa, achada pela V5: o aviso parado e o recobrar devolviam a cada ciclo a distância que o bote ganhava.
- **O faro** (`Percepcao.FARO`): a até 3 blocos ela percebe o jogador mesmo através da parede (o calor, o cheiro). Antes, a caixa fechada era
  binária: sabendo onde ele estava, rompida sempre; sem saber, nunca achada, nem a 2 blocos.
- **O parado, sem mudança na caça:** a arena não é escura, e não é o ouvido. O jogador fica de pé a céu aberto à meia-noite (luz 4 nos
  olhos, a penumbra: 16 blocos), o diretor a põe sabendo onde ele está, e ele não se mexe: ela vai até ele, e a até 3 blocos sempre o
  percebe. Com o "saber" 0, nenhum parado sobrevive, nem no escuro e agachado (4 blocos). A meta de 40 a 70% fica para a noite do dono e
  para um lugar coberto.

⚑ **A pergunta de desenho (do integrador, 20/11/2026):** "o diretor põe a criatura sabendo onde o jogador está". Sabendo, o parado e a
caixa fechada são achados sempre; sem saber (só a região), a caixa só cai pelo faro e o parado no escuro e agachado pode passar a noite.
Quem decide é o dono; a alavanca é o `saber` da V5.

**O medido** (a arena da V5-p2 pela vaga do build, 104 caçadas por linha, na N3, o `saber` 0; o código `cfc7a64c`; 20/11/2026, 18:58 a
19:35; o mesmo GameTest inteiro, 72 casos e 0 falhas):

| a linha | antes (a V5) | depois | a meta |
|---|---|---|---|
| PARADO | 100% | 100% (96 a 100) | 40 a 70% ✗ (a pergunta de desenho acima) |
| CORREDOR | 0% | **37%** (28 a 46): 5% até 60 s, 33% até 180 s, a mediana em 167 s | 10 a 25% ✗ (passou) |
| TOCHA | 0% | 0% | < 5% ✓ |
| LUTADOR | 81% | 77% | — |
| ENCAIXOTADO, saber 8 (N5) | 0%; a caixa nunca rompida | 48% de mortes; **a caixa rompida em 92 de 104** (a mediana 68 s): o faro | a caixa rompida em ≥ 50% ✓ |

A 2ª medida (a arena 2, 20:15 a 20:43, `linhas=CORREDOR;LUTADOR;TOCHA`, 104 caçadas por linha), com o "soltar" a mais (a presa ferida
que foge e é alcançada, solta por 1 a 2 s): o CORREDOR em **49%** (40 a 59; nenhuma morte até 120 s, 27% até 180 s, a mediana em 174 s), a
TOCHA em 0%, o LUTADOR em 74%; o GameTest inteiro, 72 casos e 0 falhas. Não ajudou, e o soltar saiu do código (`1cb59b3c`).

**A decisão do integrador (20/11/2026, ~20:50): fica o `59cadc33`** (o código do `cfc7a64c`) como a base da Alpha, no 11º expresso, junto da
V5-p2: o corredor em 37%, a caixa rompida, a tocha em 0%. As metas de 10 a 25% e de 40 a 70% são PROPOSTAS do plano, não números do dono, e a
arena tem dois vieses (o corredor anda em círculo; o parado fica com o saber 0 a céu aberto): tunar contra ela pode estragar o jogo de verdade.

**O porquê do corredor acima da meta** (as 2 arenas): os corredores mortos acabam com a comida CHEIA (a mediana 20: não é a fome que os
entrega); as mortes se concentram nas CORREDORAS (13 de 38 na arena 1; 27 de 51 na arena 2), que caçam a 5,8 blocos/s, mais que a corrida
dele (5,612); e o corredor da arena corre num círculo de 40 blocos, onde ela corta caminho.

**O que fica aberto** (para a noite do dono, a Q23, e para a autoauditoria), cada um trocável numa linha:
1. **A velocidade da corredora:** hoje no teto da caça (5,8, `NumerosDaCaca`), acima da corrida do jogador; o plano cruza a corrida de
   propósito (5,0 a 5,8).
2. **A caçada curta da corredora:** hoje ela perde o alvo em 6 s, mas só a 20 a 32 blocos (`NumerosDaCaca.distanciaDePerder`): contra quem
   corre perto, a caçada não encurta.
3. **A arena sem o círculo** (a V5): o corredor numa linha aberta, para medir a caça sem o atalho do círculo.
4. **O saber do parado** (a V5; a pergunta de desenho acima).
5. **O bote contra quem foge corre na velocidade da caça** (achado no conserto do 11º expresso, 21/11/2026; a pergunta está com o
   integrador): depois do aviso ANDANDO, o caminho até ele segue ativo, e o tick da navegação, que roda depois das metas, reaponta o controle
   de movimento para o próximo nó na velocidade da caça; o bote de 7,0 a 7,5 blocos/s só vale depois do aviso parado. As duas arenas mediram o
   corredor (37% e 49%) com ele assim. Parar o caminho no começo do bote o faz correr a 7,0 a 7,5, como o plano pede, e o corredor deve
   morrer mais: só com o sim do integrador e a medida de novo.

## 6. O diretor e a noite como jogo (a V5, pacote 1)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V5.md` (o pacote 1); a lista: `docs/design/estudos/alpha-jogavel/lista-v5.md`. O dono:
"o jogador, ele tem que ter medo da noite" e "O objetivo do jogador nessa versão alfa é sobreviver às noites"; a lore: "não vai parar até isso
conseguir te infectar". Tudo além disso é PROPOSTA (os números, os textos, as conquistas); as perguntas Q11, Q20, Q21, Q22 e Q24 seguem o
padrão do plano, cada uma trocável numa linha do `ParametrosDaNoite`.

### 6.1 Onde mora cada peça (em `mods/criaturas/src/main/java/.../noite/`)

| a peça | o arquivo | a família |
|---|---|---|
| todos os números (as horas, os sinais, os vultos, as caçadas, a pista, a intensidade, o Medo, a Escuridão, a noite pesada, a dificuldade, o grupo, a atração, a tabela dos degraus) | `ParametrosDaNoite` | V-d |
| a sorte (o SplitMix64, toda semente em `long`) | `Sorte` | V-d |
| as contas da escalada (o degrau, a contagem, a noite pesada, o grupo, a atração) | `Escalada` | V-d |
| o plano de uma noite (a hora de cada coisa, sorteada pela semente do mundo, do jogador e do dia) | `PlanoDaNoite` | V-d |
| a mente de um jogador numa noite (conta pura, um passo por segundo) | `MenteDaNoite` | V-d |
| a seleção pelo contexto (o filtro do lugar para a escolha da V2) | `SelecaoPeloContexto` | V-d |
| o diretor no mundo (a cola: o relógio, a faixa, as mentes, as buscas, os pedidos) | `DiretorDaNoite` | V-d |
| o estado salvo (as vagas, o jogador, a memória da V2 de cada um, a conta da noite) | `EstadoDaNoite` | V-d |
| as buscas de lugar, a saída do vulto, o contexto do jogador | `LugarDeNascer` | V-d |
| o vulto e a revelação no palco | `Encenacao` | V-d |
| os sinais do mundo (a porta, os cacos, o metal, o móvel) | `SinaisDaNoite` | V-d |
| o gancho dos sons orgânicos (a V6 enche) | `SonsDoDiretor` | V-d |
| o volume desses sons pela distância, com e sem o Sound Physics (a lei do núcleo; 21/11/2026) | `VolumeDoDiretor` | V-d |
| o que o diretor diz a cada criatura (a V4 lê) | `ContextoDaNoite` | V-d |
| o CSV e as linhas `[noite]` do log | `RegistroDaNoite` | V-d |
| os ganchos dos GameTests | `TesteDoDiretor` | V-d |
| os títulos, as conquistas, o kit, a morte de noite | `TitulosDaNoite`, `ConquistasDaNoite`, `KitDaPrimeiraNoite`, `MorteNaNoite` | V-adv |
| as 8 conquistas da aba "Devils Den" | `data/devilsden_criaturas/advancements/noite/` | V-adv |
| os textos (os títulos, o kit, as conquistas) | o lang das criaturas (pt_br e en_us) | V-adv |
| os comandos | `mods/dev/.../ComandosCriaturaDiretor.java` | dev-v5 |
| os GameTests | `mods/dev/.../gametest/GameTestsV5.java` | dev-gt-v5 |
| os testes sem o jogo | `MilNoitesTest`, `EscaladaEMemoriaTest`, `MenteDaNoiteTest` (em `src/test`; e a correção do `JanelaDaNoiteTest` da V0, 21/11/2026) | V-d |
| os roteiros | `mods/dev/roteiros/alpha-v5.txt` e `alpha-v5-encenar.txt` | (o pacote 2 herda) |

O `JanelaDaNoite`, o `Sono` e o `DanoDaCriatura` da V0 ficaram como estavam; a API da V0 no `EstadoDaNoite` (o `registroDaNoite`, o
`ativar`, o `ativa`, o `atualizar`, o `temAtiva`, o `ativas`) fala da vaga principal, e o NBT da V0 carrega igual.

### 6.2 A mente e o plano: a conta pura

O diretor do mundo é só a cola. Quem decide é a `MenteDaNoite`, uma por jogador e por noite, sobre o `PlanoDaNoite`:
- **o plano** sai de uma vez da semente (o mundo, o jogador, o dia), com a hora de cada coisa: a 1ª pista, a revelação e o ensino (N1), o
  nascer de cada caçadora e o aviso antes, a espreitadora, os vultos, os sinais (cada um de verdade ou alarme falso) e as quedas do vento.
  A mesma semente dá a mesma noite: depois de recarregar o mundo, o plano volta igual, e o que já passou não dispara de novo (⚑ desde
  21/11/2026 também a revelação e a caçada de ensino da N1: o `EstadoDaNoite` guarda as duas feitas, e a mente refeita as retoma, o
  `MenteDaNoite.retomar`, com a caçada e a luz na mão somadas ao que já havia; antes, recarregar depois do ensino o repetia);
- **a mente**, uma vez por segundo (cada jogador na sua fase do segundo), recebe o `Olhar` (o relógio, o Pacífico, o `doMobSpawning`, a
  presença, a vida perdida, a luz na mão, o quase-golpe, o grupo e o que se vê de cada vaga) e devolve os `Pedido` (o sinal, o chamado, o
  presságio, o vulto, a revelação, o nascer, a pista, a contida, o soltar, o enterrar, o Medo, a Escuridão, a queda do vento). ⚑ Desde
  21/11/2026 a mente, o dia dela e a vida de antes saem da memória do diretor (o `DoMundo`) quando a noite fecha (o passo das 23.459, no
  mesmo tique, não a refaz: a conta fechada não tem mente), e o resto do jogador (o último título) quando ele sai do jogo fora da noite;
  antes, o mapa crescia com cada jogador que passou uma noite, até o servidor parar;
- **o evento atrasado não dispara:** passou há mais de 10 s (o salto do relógio, o jogador que entrou depois), pula. A caçada atrasada, sim:
  começa com o aviso curto;
- **as vagas** de cada jogador: a PRINCIPAL (a criatura da noite: a revelação, os vultos, a 1ª caçadora, o ensino), a SEGUNDA e a TERCEIRA
  (as outras caçadoras) e a ESPREITA. Cada vaga tem a sua semente da noite no `EstadoDaNoite`; a mesma noite, a mesma criatura. A mente
  refeita no meio da noite (o `/dd criatura noite`) adota as que já estão no mundo.

### 6.3 A escalada, a contagem e a dificuldade

- **O degrau** do jogador começa em 1 (a N1 encenada) e sobe uma vez por noite CONTADA; a noite em que ela o pegou faz a seguinte vir um
  degrau abaixo (nunca abaixo de 2). O degrau DA NOITE soma o Difícil (+1) e a atração por ficar (+1 por noite seguida a ≤ 64 blocos da
  âncora, o teto +2; mudar de lugar zera).
- **A noite conta** com o jogador presente em ≥ 90% dela (12.600 a 23.459), em sobrevivência, sem o Pacífico e sem comando de tempo DENTRO
  dela (o salto de dia não mexe na noite que vem), e só pela borda natural das 23.459. ⚑ O relógio que VOLTA (21/11/2026): o `/time set`
  do 1.20.1 é absoluto (o day vai a 1.000, o noon a 6.000, o night a 13.000 e o midnight a 18.000, todos no dia 0), e o número da noite que
  vem pode ser o de uma conta que já fechou. O diretor trata a volta antes de tudo: as contas abertas fecham sem contar, as contas e as
  sementes das vagas daquela noite em diante se esquecem (a noite que vem abre, conta e sorteia criaturas novas pela escolha da V2, com a
  memória), as mentes e as buscas saem. Antes, a noite seguinte do mesmo número não abria, a mente velha voltava e a criatura já vista se
  repetia. ⚑ A reverificação (21/11/2026): a volta DENTRO da noite aberta (o /time set 13.000 às 14.000) não fecha nem reabre a conta (a
  noite segue, sem contar, com as noites abertas, a atração, a graça e as sementes de antes); e a volta para fora da noite esquece a marca
  do salto, e a noite que vem, jogada do começo, conta (antes, depois de um /time set night e de um /time set day, toda noite 0 nascia
  como salto). ⚑ A 2ª reverificação (21/11/2026, D9): na volta dentro da noite aberta, a mente fica, e os prazos dela andam com o relógio
  (o `MenteDaNoite.relogioVoltou`, chamado pelo diretor com o tamanho exato da volta): o que faltava de cada um fica. O aviso segue nos 5
  a 12 s (a V5-09) e a caçada de ensino nos 15 a 25 s (a V5-08); a volta da ausente, a pista, o Medo segurado e os intervalos também
  andam. O plano não muda: o que já passou não se repete, e o que ainda vem chega na hora dele. (Refazer a mente pelo plano, como antes da
  V5-AA-18, tocaria de novo os sinais e os vultos já tocados.)
  ⚑ A 3ª reverificação (21/11/2026): a volta para o crepúsculo (12.600 a 12.999, ainda a noite aberta) não põe criatura antes das
  13.000: o aviso, o nascer e a volta da ausente esperam as caçadas (o `progredir`). O aviso que ainda cabe nos 12 s nasce às 13.000; o
  que não cabe, e o nascer que não achou lugar, ganham às 13.000 o reaviso curto (5 s) e nascem depois dele. O `nascerForaDaJanela`
  conta todo nascer antes das 13.000. A busca de lugar que já rodava na hora da volta também espera: a cada tique, o diretor pergunta à
  mente (o `daBusca`), e a busca segue só se a vaga ainda espera o nascer e o relógio está nas caçadas; antes das 13.000 ela espera, e
  sai se a vaga virou ausente (nada põe a criatura numa vaga ausente). O `/dd criatura encenar caca` no crepúsculo diz a hora de
  verdade (às 13.000, ou o reaviso das 13.000 e o nascer às 13.100), pelo `MenteDaNoite.nascerDoForcado`. ⚑ A 4ª reverificação
  (21/11/2026): a busca também sai depois das 22.500 (na madrugada nada nasce; a vaga desiste no fim do prazo dela); na volta para
  o crepúsculo, a busca do vulto que rodava sai (o vulto já passou e não se repete); e de 22.372 em diante, quando o nascer pode não
  caber até as 22.500 (o passo é a cada segundo, e a busca só aceita o lugar bom nos 10 tiques do começo, o `NASCER_PREFERIR`, e sai
  às 22.501; a 5ª reverificação: antes, de 22.372 a 22.381, a mensagem prometia o nascer sem chão mole), o encenar não começa o
  aviso e diz que é tarde.
- **A noite do calendário** (21/11/2026) é outra conta: as noites ABERTAS do jogador (ele no mundo em algum segundo das 11.700 às 23.459),
  salvas no `EstadoDaNoite`. Hoje só o filtro da silenciosa a usa (a seção 6.4); o degrau segue no resto (a pergunta das noites reais ou do
  degrau, no guia da Q23, é do dono).
- **A sequência** (as noites sobrevividas seguidas; a do título) sobe na noite contada e não pega; a morte, de dia ou de noite, a zera, e a
  noite em que ele morreu não é sobrevivida (o `morreu`, 21/11/2026). O recorde é a maior.
- **A tabela dos degraus** (o `DEGRAUS` do `ParametrosDaNoite`): a N1 com a revelação e o ensino; a N2 com caçada em 70%; da N3, uma por
  noite; da N4, a noite pesada (a 1ª de 0 a 4 noites contadas depois de chegar, depois 1 a cada 5 a 9, nunca seguidas: uma caçadora a mais,
  o roer × 1,3, o presságio); da N5, a espreitadora; da N8, duas caçando, nunca as duas a < 24 do jogador (a mais longe fica contida, com a
  pista a 28 a 40).
- **A dificuldade:** o Fácil tira 30% das caçadas e dá × 1,3 no atordoado (a V4 lê); o Difícil, um degrau à frente; o Pacífico enterra todas,
  nada nasce, e a noite não conta.

### 6.4 O nascer, a encenação e os sinais

- **A caçada nasce** (o `LugarDeNascer`) a 24 a 64 blocos, fora da TELA de todos (o cone de 80°, a seção do vulto abaixo), a ≥ 24 de todo
  jogador e do ponto de nascer do mundo, na luz de bloco 0, só em chunk que tica; a nota prefere o chão mole (o que a pá cava: ela sai da
  terra) e o escuro coberto. O ensino, de 24 a 32, e só onde o chão leva até ele (a linha do chão, a 6.5; o A-11d; a altura dele só até
  a metade da busca; depois de uma busca inteira sem lugar, sem a linha: o poço). As buscas são
  espalhadas: até 6 lugares por tique, somadas todas. A semente sai ANTES do `addFreshEntity`, pela
  escolha da V2 (`Assinaturas.escolher`, a seção 3): o diretor dá a semente da noite e da vaga, o degrau da noite (o peso do crescer), a
  memória do jogador e o filtro do lugar (a que escala contra o jogador no alto, a que cava no buraco fechado, a pegada ≤ 1,5 × o corredor e
  nenhuma gigante no interior); a V2 põe o resto (nunca uma assinatura já vista, o crescer pelas noites) e diz a folga. ⚑ A criatura da
  noite do ensino (a N1: a revelação, os vultos e o ensino são a mesma, a da principal) nunca é a que espreita nem a paciente (o A-11d,
  22/11/2026: a 6.5), e isso nunca afrouxa; a caçadora posta na principal pelo GameTest fica como era. ⚑ A silenciosa nunca
  nas 2 primeiras noites DO CALENDÁRIO (21/11/2026): o filtro dela vai pela noite do calendário (a seção 6.3), não pelo degrau, que a
  atração por ficar e o Difícil adiantam (antes, quem passava a 1ª noite e ficava na base chegava ao degrau 3 na 2ª, e a silenciosa
  passava); o filtro nunca afrouxa (no filtro do contexto e, se a V2 ainda a devolver pela folga do contexto, a escolha se refaz com a
  noite). Quando o jogador a vê, a assinatura entra na memória dele (`Memoria.viu`), salva no `EstadoDaNoite`. A caixa do lugar é a maior da
  V2 rastejando (0,89 × 1,75 desde 22/11/2026, pelas constantes do genoma; antes, 0,99 × 1,75), e a da própria criatura se confere de
  novo antes de pôr.
- ⚑ **A encenação que não acha lugar alarga** (a 7ª onda, 22/11/2026, o A-11): sem lugar à vista na faixa até o `preferirAte` da busca,
  o vulto busca de 16 a 88 blocos (antes, só de 24 a 64) e a revelação de 24 a 64 (antes, de 32 a 48); o vulto busca até 30 s, com o
  lugar guardado (abaixo), nunca depois das 22.500 nem com a principal em uso (o aviso da caçada: a 8ª onda). O à vista, o escuro e o céu atrás seguem valendo. ⚑ Vale em TODA noite, não só na N1 (a conferência da
  7ª onda; aceito pelo integrador, 22/11/2026: o vulto aparece em vez de sair em "nenhum lugar serviu a tempo"). Na AA-1b (o jogador parado no ponto de nascer), a revelação e os 2 vultos
  saíram em "nenhum lugar serviu a tempo".
  ⚑ O controle da AA-1b (22/11/2026, sem o shader, o mesmo ponto e olhar) mostrou que é ONDE ELE OLHA: o lugar só se sorteia no cone
  do olhar e tem de estar à vista, e quem olha para a encosta perto não ganha nenhum, com qualquer faixa. Agora (o A-11a), sem
  lugar até o preferir, o sorteio vai ao olhar inteiro do "à vista" (60°, antes 45°), e 1 em cada 3 sorteios (o 2º dos 3 de cada busca por tique)
  vai a toda a volta
  atrás de um lugar só na linha livre, que fica GUARDADO e dispara quando ele vira para lá (conferido de novo, à vista: o à vista, o
  escuro e a luz seguem); o vulto espera até 30 s (o `VULTO_ESPERA`), a revelação até as 13.200 (⚑ e a hora dela sai de 12.650 a
  12.880, pelo menos 15 s de busca antes das 13.200 com o passo da mente na fase do jogador, até 19 tiques depois da hora (a 10ª onda,
  22/11/2026: com 12.900, o mínimo era 14,05 s): na rodada do A-11d, 22/11/2026, a sorteada às 13.066 tinha 6,7 s e saiu em "nenhum
  lugar serviu a tempo"; antes, até as 13.100; o sorteio é o mesmo, e o resto do plano não muda). Quem não vira nunca para um lugar à
  vista não ganha a encenação: o "à vista" é a regra.
- **O aviso:** de 5 a 12 s antes de ela nascer, o som longe (a V6) e, em ~80% das caçadas, o Medo de 0,85 (o vento cai, a S2). ⚑ A
  silenciosa vem sem o Medo do aviso (21/11/2026): ao pedir o aviso, a mente pergunta ao diretor se a vaga terá a silenciosa, e o diretor
  escolhe a semente da vaga ali (o registro da noite, que o nascer reaproveita; o evento `escolha` no registro).
- **O vulto e a revelação** (a `Encenacao`): a criatura da noite sai da terra À VISTA, a 24 a 64 (a revelação, 32 a 48), num lugar onde se
  lê (o céu atrás, o crepúsculo, a borda da luz de 1 a 6, o chão mole); olha o jogador e vai embora: se enterra no chão mole ou anda para
  fora da vista e para o escuro, e sai do mundo só fora da TELA de todos; à vista por 10 s, se enterra ali. ⚑ **A cena no fogo** (a Q50 (b) do dono, 22/11/2026: "a cena no fogo volta"; a J4, 26/11/2026; de 21/11 a 26/11 valia o "nunca na luz
  nem no fogo" do plano 1.2): a luz de bloco e o fogo não impedem o lugar; a ≤ 4 blocos de um fogo cuja luz chega aos pés dela (a tag do
  fogo, o verde do vulcão junto; a fogueira acesa; a tocha e a lanterna acesas, a D8 (1); a abóbora acesa não), +1 na nota (a medida de 28/11/2026; era +2) e ", perto do
  fogo" no porquê (o `ParametrosDaNoite.NOTA_PERTO_DO_FOGO`); nunca DENTRO do fogo (a caixa dela sem fogo, fogueira acesa, tocha, lanterna nem chama baixa: o
  `LugarDeNascer.serve`, que vale também para a saída e a caçada); antes de ir, a encenada perto do fogo ou no raio de uma fogueira acesa
  RECUA DO CALOR (o passo RECUANDO da `Encenacao`: o
  `Caca.recuar`, a marca RECUANDO e o evento 104, de 1 a 2 s no lugar; o evento `vulto_recuou` no registro), e o `FugirDoCalor` não age
  nela. A caçada segue nascendo só na luz 0. A medida: o GameTest `aFracaoDasEncenacoesPertoDoFogo` (12 tochas em anel a 24-64 blocos e a
  regra do diretor: o melhor de 3 por tique, o "boa" 5) e, no jogo, o `/dd criatura abrigo encenacoes`; se passar de ~1 em 3, o +2 vira +1 (o vulto sempre nas tochas teria cara de padrão). ⚑ Medido em
  28/11/2026 (no cliente, a laje de grama plana do roteiro `ajuste-j4-medida`): o vulto 33% perto do fogo com o +2 (40 de 120, na linha) e
  29% com o +1; a revelação 23% e 20%; 7,6% e 9,3% dos sorteios caem perto do fogo: virou +1. ⚑ A TELA é o cone de 80° para cada lado do olhar (21/11/2026, o `LugarDeNascer.naTela`):
  o campo de visão do jogo é vertical, e a borda da tela 16:9 fica a 60,6° no FOV 90, a 68,6° no 110 e, correndo no 110, o canto a ~76°;
  com os 60° da `Visao`, ela podia sumir na borda, à vista. Vale para o RECOLHER do vulto que sai andando, o fim da saída, o encerrar, a nota
  da saída e o nascer fora da vista da caçada; a memória da V2 e os segundos à vista do registro seguem nos 60°. Os até 10 lugares da saída
  (`LugarDeNascer.saida`) se sondam pela sonda sem efeito colateral do abrigo (`MetasDoAbrigo.sondar`, a seção 4.12; desde 21/11/2026):
  nenhum lugar sondado e não escolhido fica na navegação dela.
- **Os sinais do mundo** (o `SinaisDaNoite`): o som do próprio bloco perto dela (o sinal de verdade) ou longe do jogador (o alarme falso, ≥
  120 s do outro): a porta que range, os cacos (o vidro do jogo e, desde 21/11/2026, o da S0: o `SonsDosMateriais.tipo(Material.VIDRO)`
  dos cacos de vidro, das garrafas, do balcão de vidro, do box e dos espelhos), o metal, o móvel que cai. Sem nada que soe ali, o som longe
  da V6 (o `SonsDoDiretor`, que a V6 enche). ⚑ Nunca no lugar da silenciosa (21/11/2026; a V6 achou ao consertar os sons dela): o sinal de
  verdade soa perto de uma criatura dele que SOA; só com a silenciosa no mundo, ele vai longe dela, ao acaso em volta do jogador, como o
  alarme falso (nem a voz do diretor nem o mundo em volta dela a entregam). ⚑ O som do bloco vai SÓ ao jogador, no nível do SUSSURRO no
  ouvido a qualquer distância, com e sem o Sound Physics (21/11/2026, o `VolumeDoDiretor.doSinal` e o `ParametrosDaNoite.SUSSURRO_*`: o pico
  de cada toque no nível da cama do vento calmo, −34,6 dBA; a calibração na lista V5, a V5-AA-15). Antes, o volume não cobria a distância e
  o sinal além de ~16 a 28 blocos nem chegava.

### 6.5 A caçada que não para, a pista dosada e a graça

- A mente nunca enterra nem recolhe uma caçadora antes das 23.000: só o amanhecer, o relógio fora da faixa, a regra desligada, o Pacífico e
  a graça. A que some do mundo (o chunk descarregou, a saída de emergência da V4) volta depois de 10 a 30 s × (1 + intensidade/100), com o
  aviso curto.
  ⚑ A 3ª reverificação (21/11/2026): a volta do relógio que sai do fim da noite (o /time set night às 23.100, com a conta aberta)
  devolve as vagas que o amanhecer (das 23.000) ou a desistência (depois das 22.500) encerrou, se o relógio cai antes desse limite e
  fora da graça (o `MenteDaNoite.reabrirNaVolta`): a livre volta livre (a caçada do plano começa na hora dela), a que estava em uso
  volta ausente, pelo reaviso curto depois dos 10 a 30 s, e a que ainda está no mundo, a meio de se enterrar, fica como estava. A de
  ensino não volta. Os sinais, os vultos e as quedas que já passaram não voltam (a 6.3). Antes, a noite seguia ~8,7 min sem caçada.
  ⚑ A 4ª reverificação (21/11/2026): o aviso que o `/dd criatura encenar` põe numa vaga encerrada apaga o fim guardado dela (o
  `iniciarAviso`): a volta do relógio não a reabre com o papel novo (o encenar ensino na vaga da caçadora encerrada a fazia voltar
  como a de ensino).
- **A intensidade** (0 a 100): +2 por ponto de vida perdido, +10 ao vê-la a < 16 (1 a cada 10 s), +1/s em caçada, +15 no quase-golpe (1 a
  cada 5 s), −1,5/s sem criatura a < 32.
- **A pista:** a caçadora na PROCURA (a V4 a põe lá) recebe, depois de 8 a 20 s × (1 + intensidade/100), a REGIÃO a 12 + 12 × intensidade/100
  blocos do jogador (12 a 24), renovada a cada 15 a 30 s: na intensidade alta, a pista é mais longe e chega mais tarde (o alívio vem do
  esconderijo).
- **A caçada de ensino** da N1: nasce de 180 a 360 s depois das 13.000, o golpe com o teto de 2 a 3, e acaba (ela se enterra) quando o
  jogador quebra a vista (≥ 4 s sem a linha livre, a ≥ 12 blocos) ou pelo tempo (15 a 25 s depois de sair da terra).
  ⚑ **Desde 26/11/2026 a regra "a 1ª noite ensina e nunca mata" mudou** (a J3; a decisão do dono de 22/11/2026, ~19:05, no
  `docs/design/04-ajustes-da-alpha.md`: "o susto que mata vale desde a 1ª noite"): a trava abaixo vale para os GOLPES do ensino, que
  seguem sem matar; no escuro, sem luz nenhuma, o ensino dá o susto, e o susto mata (a seção 9). Com a tocha na mão, o ensino é o de antes.
  ⚑ A AA-1a (22/11/2026, o A-10): "ela vem, bate de 2 a 3 e vai embora" (a 8.9) vale para os GOLPES, não só para o dano: de 2 a 3
  golpes, pela semente da noite (o `PlanoDaNoite.ensinoGolpes`, numa sorte à parte; o ensino forçado fora da N1, 2), cada um com o
  teto de dano de sempre; no último ela se enterra (a ordem de sempre do fim do ensino, sem ficar perto dele sem bater), e o golpe a
  mais não sai. E a trava: o golpe do ensino nunca tira o último ponto de vida (a vida que vale do modo de medida, e o × 1,5 do Difícil
  contado), e (a 7ª onda) o golpe do ensino não empurra: a trava tira o dano e o empurrão do golpe do ensino, na N1 (no Difícil a 1ª
  noite é a N2, sem ensino). Tudo no `ContextoDaNoite.golpe`. Antes, o "2 a 3" era só o teto do dano: no
  DEPOIS da AA-1a, o jogador de teste parado levou 8 golpes de 3 em 9 s e morreu (no ANTES, 6 golpes de 2 em ~7 s, com a vida subindo
  entre eles, até o fim do tempo: o golpe da semente era 2, e ela levou 15 s para chegar, contra 9 s no DEPOIS).
  ⚑ A 7ª onda (22/11/2026): o empurrão de 0,4 do jogo (o `LivingEntity.knockback` de todo dano com entidade) jogava da beira de
  uma queda o jogador que a trava deixou com 1,0 de vida, e a queda o matava; agora o golpe do ensino sai sem o empurrão (a resistência
  ao empurrão até o fim do tique, o `ContextoDaNoite.empurra`), e o da caçada comum empurra como no jogo. E o A-11 (a AA-1b): os 15
  a 25 s contam do CONTATO (a < 16 blocos), não de sair da terra; até ele, o teto de segurança de 60 s depois de sair da terra (o
  `ENSINO_TETO`). Na AA-1b ela nasceu a 52,9 blocos, chegou no máximo a 19,6 (~1,4 bloco/s) e se enterrou pelo tempo sem contato:
  quem fica parado via o aviso e nada mais.
  E (o A-11b, o controle da AA-1b) o ensino NASCE de 24 a 32 blocos, fora da vista (a faixa de sempre só depois da metade da busca,
  sem lugar ali): a 52,9 blocos ela empacou a ~20 dele; a 31,4, chegou em 6 s.
  ⚑ O A-11d (a AA-1b, 22/11/2026): o ensino SÓ NASCE ONDE O CHÃO LEVA ATÉ ELE e SABE ONDE ELE ESTÁ até o contato. O ponto parado da
  AA-1b fica na borda de uma ravina de ~38 blocos: ela nasceu do outro lado, caiu nela indo direto para ele (o caminho de quem caça aceita
  a queda longa, o `Mob.getMaxFallDistance` do jogo), perdeu-o a 31,5 blocos e ficou no fundo, 34 a 37 blocos abaixo dele, debaixo do
  beiral da parede, até o teto, sabendo onde ele estava (o facho da tocha não entrou: ela nunca chegou a menos de 18,5, e ele só virou para
  ela depois da perda). Agora a busca do lugar do ensino (o `LugarDeNascer.doEnsino`) anda a linha reta do lugar até os pés dele, coluna a
  coluna e só em chunk que tica: o chão de cada coluna é o mais PERTO do da anterior (de y descendo até y-5; só sem chão ali, de y+1 a
  y+4), com os 2 blocos livres da altura dela (⚑ a 10ª onda, 22/11/2026: antes, o mais alto, com 1 bloco livre, e nos prédios o piso de
  cima a +4 virava o chão e a linha subia um andar por coluna); o chão que cai mais de 5 blocos recusa o lugar (o `ENSINO_QUEDA_MAX`); a
  parede não (a linha segue na altura de antes: ela escala ou contorna); e a linha tem de chegar à altura dele, ±5 (o lugar no fundo de
  um buraco não serve). No save
  da AA-1b, o lugar onde ela nasceu cai na borda da ravina, e o anel de 24 a 32 serve só do lado dele. ⚑ A volta da altura (o
  integrador, 22/11/2026): a exigência da altura vale até a metade da busca (os 24 a 32); sem lugar até ali, ela cai e fica só a da queda,
  e quem está num telhado a mais de 5 blocos da rua também ganha o ensino: ela nasce no chão perto do prédio e o procura. O LIMITE: depois
  da metade, sem lugar na altura dele, o fundo de um buraco ou de uma ravina pode servir (a linha de lá só sobe, e a parede não recusa); o
  outro lado da ravina segue recusado pela queda. Na rodada da AA-1b com o conserto (o `alpha-aa1b-n1-v`, 22/11/2026) ela nasceu do lado
  dele, a 28,3 blocos, e fez contato em 5,0 s. ⚑ E o jeito (o integrador, 22/11/2026): a criatura do ensino nunca é a que espreita nem a
  paciente. Com ele olhando para ela, a que espreita recua (vista a mais de 6 blocos, sai da vista e volta por outro lado; o bote só fora
  da vista) e a paciente fica a 10 a 14 blocos: nenhuma das duas bate de 2 a 3. A escolha da V2 (o `SelecaoPeloContexto.escolher` com
  o ensino) as tira das candidatas da criatura da noite do ensino (a N1: a mesma da revelação e dos vultos), e isso nunca afrouxa: na
  folga do contexto, a escolha se refaz de outra base só com esse filtro (até 8 vezes), com a noite do calendário, como a silenciosa. O
  "nunca a mesma duas vezes" segue: na N1, o ensino sai dos 2 jeitos que sobram (a corredora e a barulhenta; a silenciosa nunca na N1).
  O limite: o ensino forçado (o `/dd criatura encenar ensino`) numa noite sem ensino no plano reusa a criatura da principal como estiver.
  ⚑ O poço (a 10ª onda, 22/11/2026): com o jogador no fundo de um poço aberto de 6 ou mais, a queda recusava toda linha, o ensino nunca
  nascia, e a principal presa no nascer pulava os vultos do resto da N1. Agora a linha é preferência, não exigência: depois de uma busca
  inteira do ensino sem lugar (vencida, ou trocada pelo nascer de novo da mente nos mesmos 15 s), a seguinte, na mesma noite, vai sem a
  linha (o `DoMundo.ensinoSemLinha`), e o ensino sempre nasce.
  E até o contato a mente dá a ela a
  pista exata (o raio 0) a cada segundo, como a revelação sabe onde ele olha: a perdida não fica só com a pista da hora da perda. ⚑ A
  pista exata são os PÉS dele (o `blockPosition`; a 10ª onda, 22/11/2026: antes, o `pontoA`, cujo `acharChao` varre de 8 acima para baixo
  e devolve o chão mais alto da coluna: no térreo de um prédio de 2 andares ou mais, ou numa caverna com o chão a até 8 acima, a pista
  caía no andar de cima ou no telhado, e ela ia para lá); a pista de raio maior (a da caçadora) segue como região. O contato segue a
  distância de menos de 16 em 3D, mesmo através da laje: com a pista nos pés dele, a que ela guarda no contato é o lugar certo, e ela segue
  para lá; exigir a linha livre mudaria o abrigo fechado da N1 (sem a linha, o ensino arranharia até o teto de 60 s em vez dos 15 a 25 s do
  contato), e o mesmo andar pediria a altura no que o diretor diz à mente. A
  caçada comum fica como era.
  ⚑ A prova da AA-1b (22/11/2026): o ensino dava só 1 golpe e ia embora 7 a 9 s depois do contato (o "sumiu" do registro é o texto de
  sempre da saída do mundo; aqui era o enterrar do último golpe, 40 tiques depois dele). O golpe contava cada chamada, e o bote logo
  depois do golpe caía nos 10 tiques de invulnerabilidade dele: não feria, mas contava. Agora (⚑ a 8ª onda) o golpe do ensino na janela de invulnerabilidade dele, aberta por QUALQUER fonte (o golpe dela, a queda,
  o fogo, a fome), sai com 0: não fere e não conta; o que o escudo segura também não conta. São 2 a 3 golpes que ferem. No modo de
  medida o golpe virtual não abre a janela: cada um fere e conta. A saída de emergência da V4 não entrou.
- **A graça:** ELA o pegou (⚑ 21/11/2026: a morte pela criatura, ou com uma caçadora na CAÇA atrás dele a < 16 blocos, a queda na fuga, o
  empurrão dela; o plano, a tabela da 2.1, "ela pegou o jogador", e a Q11 no padrão): todas as dele se enterram, e também a que o pegou e
  toda criatura do diretor com ele como alvo (em grupo, a caçadora de outro jogador); daí até o amanhecer só sinais; a noite seguinte vem
  um degrau abaixo. As outras mortes de noite (a queda longe dela, a fome, o fogo dele, o /kill) não dão a graça: a caçada segue, o degrau
  não desce, a noite não é sobrevivida e a sequência zera. Até 21/11/2026 qualquer morte de noite dava a graça (a lista V5-17 tinha
  alargado a regra). O `DiretorDaNoite.emGraca(level, uuid)` diz quem está na graça: a V4 o pula ao escolher alvo novo (o
  `Caca.acharQuemVe`, desde o `1a9999e3`) e na volta de um atordoado ou de um enterrar (o `aoVoltar` e o `alvoParaAVolta`, desde
  21/11/2026; a seção 5.2).
  ⚑ A criatura sem dono (a do `dd criatura abrigo comodo` do mod dev, ou a do `/summon`: o `setDono` só o `DiretorDaNoite.criar` chama)
  também se enterra quando O PEGA, desde o `66dda177` (21/11/2026): o golpe dela é a fonte da morte, o `MorteNaNoite.depois` lê a
  criatura no `getEntity` (na morte de verdade e na virtual do modo de medida com a graça, o `comoNoJogo`), o `morteDeNoite` chama o
  `pego` com ela, e o `pego` lhe manda o ENTERRAR (o ramo `quemPegou.dono() == null`, `DiretorDaNoite.java` l. 1126-1130 no `16f6616b`:
  "a que nasceu sem o diretor (o /summon) também se enterra"); o jogador entra na graça como com as do diretor. O que fica de fora: a
  morte sem o golpe dela (a queda na fuga, o empurrão) não dá a graça nem a enterra, porque o `cacandoPerto` só olha as do diretor (o
  `estado.todasAsAtivas()`); e a sem dono que o caçava sem tê-lo pegado não recebe o ENTERRAR (só deixa de escolhê-lo como alvo novo:
  o `emGraca` no `Caca.acharQuemVe`). As 64 mortes da N5 do abrigo da AA-1a (o A-09) são do ANTES, o main `71ad5ffc`, sem esse código;
  o DEPOIS tirou a criatura do cômodo e não a mediu de novo (⚑ 22/11/2026, a AA-docs pela revisão independente: a 1ª versão deste ⚑
  dizia o contrário, que ela não se enterra depois de pegar e que quem a usa num teste mede sem a graça).
- **Quem sai do jogo de noite** (o `DISCONNECT`, 21/11/2026) leva as dele: se enterram (fora da janela, saem na hora), e as buscas e as
  encenações dele saem. A mente fica até a noite fechar: quem volta acha a vaga vazia, e a criatura volta pelo aviso de volta (a caçada
  não para). Antes, a caçadora seguia no mundo sem a mente e caçava outro jogador, fora do teto do grupo.

### 6.6 O Medo, a Escuridão e o vento

O diretor manda o nível (0 a 1) pelo `Medo.enviar` do núcleo, só na SUBIDA (≥ 0,05 acima do que o cliente tem pela conta dele; a queda é a
do próprio cliente, a meia-vida de 5 s), no máximo 1 vez por segundo: o aviso (0,85, segurado até ela chegar a < 16 ou 12 s depois de
nascer), o presságio da noite pesada (0,9 às 12.000, segurado 30 s), a queda do vento sem caçada (0,7 por 4 a 8 s, 0 a 2 por noite, ≥ 180 s
entre duas) e a caçada a < 32 (0,4 + 0,6 × intensidade/100), ⚑ desde 21/11/2026 só na vaga que tirou o Medo do aviso (as ~80% do plano,
até o amanhecer, na volta também) e nunca na silenciosa (o `VagaVista.silenciosa`): o vento não vira um radar de 32 blocos (a Q40 no padrão;
antes caía em ~100% das caçadas, a silenciosa incluída; a prova da M7 na seção 6.10). Os pulsos de Escuridão (o efeito do jogo, que
respeita a escala de acessibilidade do cliente) só no auge: a intensidade ≥ 85 e a caçadora já chegou, a ≤ 12; 3 a 5 s, ≥ 45 s entre dois.

### 6.7 A noite na tela, as conquistas, o kit e o que cai de noite

- **Os títulos** (o `TitulosDaNoite`): "Noite N" às 13.000 (N = a sequência + 1) e "Noite N sobrevivida" com o subtítulo "recorde: M" às
  23.459, só para quem a noite contou e não foi pego; a borda é a do relógio andando 1 por tique (o salto por cima não mostra nada).
- **As conquistas** (a aba "Devils Den", o `ConquistasDaNoite`): a raiz ao entrar no mundo; A primeira noite; Noite 7 e Noite 30 (a
  sequência); No escuro (a noite sobrevivida com ≥ 10 s de caçada e sem luz na mão nela); Ela voltou (ela levanta do atordoamento a ≤ 32); O
  fogo (o atordoamento pelo fogo a ≤ 32); A luz (a V4 chama o `recuouDoFacho`).
- **O kit da 1ª noite:** 4 tochas e 2 pães na 1ª entrada no mundo Devils Den (não é loot), a marca no estado do jogador.
- **O que cai de noite dura até o dia:** os itens da morte de noite ganham o `setExtendedLifetime` (10 min). A mensagem de morte pela
  criatura é a do tipo de dano da V0.

### 6.8 Os contratos

| com | o que | os nomes |
|---|---|---|
| a V4 (a caça e o abrigo) | o que o diretor diz a cada criatura | ⚑ com a V4 no ramo (o merge do `alpha-v4p1`): o diretor escreve na entidade o `setNoite` e o `setPesada` (o abrigo lê o roer × 1,3 e a tabela das portas) e manda a pista pelo `darPista` (com a ordem PROCURAR, ela vai procurar lá); o golpe do ensino tira o modificador da semente e põe a base de 2 a 3; o tempo que faltava da SUMIDA (e do atordoado) fica no registro, e a que sai do mundo assim volta quando o tempo dela acabaria. O resto mora no `ContextoDaNoite` (`papel`, `pista`, `contida`, `encenada`, `golpe`, `atordoado`, `definirNoite`), e a V4 lê a contida (o `Caca.perceber` não pega alvo novo), a encenada (o `livre()` no `canUse`) e o atordoado × 1,3 do Fácil (o `CriaturaDoVirus`) desde o `1d10c052` (20/11/2026). ⚑ 21/11/2026: o `DiretorDaNoite.emGraca(level, uuid)`: a V4 pula quem está na graça no `Caca.acharQuemVe` (o `1a9999e3`) e na volta (o `aoVoltar` e o `alvoParaAVolta`, a reverificação) |
| a V4 (os ganchos) | o registro e a conquista | `DiretorDaNoite.brechaAberta(c, onde, segundos)`; `ConquistasDaNoite.recuouDoFacho(jogador)` |
| a V2 (a variedade) | a escolha, a memória e os filtros | o diretor chama o `Assinaturas.escolher(base, noite, memoria, contexto)` antes do `addFreshEntity` e o `memoria.viu(...)` quando o jogador a vê; guarda a memória pelo `paraLongs()` e o `deLongs()`; o contexto com os filtros `ESCALA`, `CAVA`, `SEM_GIGANTES` e `pegadaAte(x)` (o ramo `alpha-v2p1`, juntado no da V5) |
| a V6 (os sons) | os sons orgânicos do diretor | `SonsDoDiretor.definir(Som, evento)`: CHAMADO, LONGE, AVISO, PRESSAGIO; a V6 os enche (o `SonsDaCriatura`, registrado no `DevilsDenCriaturas`). ⚑ 21/11/2026: o volume pela lei do jogo do núcleo (`AtenuacaoDoJogo`, a da V6 e da S2): o `VolumeDoDiretor` dá o mesmo nível com e sem o Sound Physics, pelo nível que sai (o `nivelQueSai`: o produto do volume pelo fator da distância cortado em 1, a medida do WAV da V6; a lista V5, a V5-AA-16) |
| a S2 (o vento) | o nível do medo | o `Medo.enviar` do núcleo; a S2 lê o `MedoNoCliente.nivel()`. ⚑ 21/11/2026: o Medo da caçada só nas ~80% e nunca na silenciosa, nem no aviso dela; a tabela 1.9 do doc 23 e a javadoc da `QuedaDoVento` (a S2) dizem o mesmo desde o `b1ec21a8` (a AA-S2p2c, no main pela junção 18) |
| a S0 (o som dos materiais) | o vidro nos sinais | ⚑ 21/11/2026: o `SinaisDaNoite.toque` lê o `SonsDosMateriais.tipo(Material.VIDRO)` como os cacos (a linha da V5 está nos contratos da S0 do doc 23, desde 21/11/2026) |
| o pacote 2 (a calibração) | os números e o CSV | o `ParametrosDaNoite` (a tabela vira dado), o CSV do `RegistroDaNoite`, os comandos abaixo |

### 6.9 Como rodar

- **Os testes sem o jogo:** `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.MilNoitesTest` (as 1.000 noites por degrau, num
  mundo de brinquedo, e a prova da M7, que grava `$DEVILSDEN_BUILD/m7/vento-das-cacadas.csv`), `--tests com.devilsden.criaturas.EscaladaEMemoriaTest`
  e `--tests com.devilsden.criaturas.MenteDaNoiteTest`.
- **Os GameTests:** os da `GameTestsV5`, no trem (`gradlew.bat :dev:runGametest`), cada um com criatura e jogador num lote próprio.
- **No jogo:** `bash rodada_em.sh <worktree> <pasta> alpha-v5` (uma noite natural) e `alpha-v5-encenar` (as encenações forçadas, a N5, a
  N8, o Pacífico, o dia); depois, `python lab/entidades_no_save.py <save> devilsden_criaturas`.
- **Os comandos:** `/dd criatura registrar NOME` (o CSV `saida/NOME/noite.csv`), `/dd criatura registrar parar`, `/dd criatura diretor` (o
  que ele decidiu e por quê; o degrau, o desta noite e a noite do calendário, desde 21/11/2026), `/dd criatura noite N`, `/dd criatura encenar sinal|vulto|revelacao|caca|ensino`.

### 6.10 O que o medido mostrou

**Sem o jogo (a vaga leve, 20/11/2026 04:25): 18 de 18** (`MilNoitesTest` 6, `EscaladaEMemoriaTest` 6, `MenteDaNoiteTest` 6). Depois do
merge da V2 e da V4 no ramo, a suíte inteira das criaturas (06:15): **77 de 77** (as 14 classes da V0, da V2, da V4 e da V5).

| a prova | o medido |
|---|---|
| as 1.000 noites por degrau (N1 a N9, no Normal, o mundo de brinquedo) | os sinais de 4 a 8 e os vultos de 1 a 3 em 100% das noites; a 1ª pista na faixa (N1-N2: 60 a 150 s; N3+: 30 a 90 s) em 100%; nenhum par de alarmes falsos a < 120 s; nenhum pedido de nascer fora de [12.600, 22.500]; nenhuma caçadora enterrada antes das 23.000 fora da graça; a revelação e o ensino em 100% das N1 e em 0% das outras; a caçada da N3+ em 100%; a espreitadora em 100% das N5+ e em 0% antes |
| a N2 (a caçada em ~70%) | dentro de 650 a 750 em 1.000; no Fácil (× 0,7), dentro de 440 a 540 |
| o Pacífico | 0 pedidos em 1.000 noites |
| a noite pesada | 2 caçadoras na N4 e 3 na N8, com o presságio; nenhuma antes da N4; em 1.000 noites seguidas de 20 jogadores, a fração entre 1/9 e 1/5, nunca duas seguidas |
| a graça | depois de pego, só os alarmes falsos, o chamado e o Medo zerado |
| o salto do relógio (de 14.000 para 20.000) | no segundo do salto, no máximo 2 sinais (o do segundo e o aviso da caçada atrasada); nada fora da janela |
| a memória pela escolha da V2 | 1.000 noites sem nenhuma assinatura repetida para o mesmo jogador |
| as regras da mente | a intensidade (os limites 0 e 100, o +10 a cada 10 s); a pista depois de 8 a 20 s, a 12 + 12 × intensidade/100; o Medo só na subida; a Escuridão nunca sem a caçadora perto; a contida da N8 e a soltura; as bordas do título; o mesmo plano para a mesma semente |
| ⚑ o achado da medida | numa N2 sem caçada, os alarmes falsos sorteados ao acaso ocupavam a janela e o 4º sinal não cabia (o espaço de 120 s): o mínimo de 4 passou a entrar encaixado da esquerda, e só os de sobra ao acaso |

**No jogo (os roteiros `alpha-v5` e `alpha-v5-encenar`, a semente 20261003, os mundos `teste_alpha_v5` e `teste_alpha_v5b`, a 1.000 blocos do
ponto de nascer, com a V2 e a V4 no ramo; o jogador parado em sobrevivência com a Resistência V):**

| a prova | o medido |
|---|---|
| ⚑ a rodada 1 (04:25) | a busca da revelação derrubou o servidor: o `ClipContext` do 1.20.1 com a entidade nula (o céu atrás). Consertado com o jogador no lugar (o `LugarDeNascer`) |
| a noite natural (a rodada 3, 06:32 a 06:45) | o kit na 1ª entrada (4 tochas e 2 pães); a noite aberta às 11.708 no degrau 1 (o plano N1: a revelação, o ensino, 2 vultos, 7 sinais); o chamado às 11.808 (mudo até a V6); o título "Noite 1" às 13.000 |
| a revelação | às 13.051, a 40,4 blocos, à vista, contra o céu do crepúsculo, no chão mole; olhou 2,4 s, andou para o escuro e saiu do mundo fora da vista de todos (à vista 9,9 s); a assinatura entrou na memória |
| ⚑ a caçada de ensino | o aviso às 17.728 (o Medo 0,85 segurado 23 s), o nascer às 17.968 a 36,0 blocos no chão mole (a mesma criatura da noite); acabou 4 s depois pela "vista quebrada", que contava desde o sair da terra (ela nasce fora da vista de propósito). Consertado: só conta depois de ela o ver ou chegar a < 16. Com o conserto (o ensino forçado do 2º roteiro): nasceu a 59,6, a caça da V4 a levou ao contato a 11,3 blocos em 12 s (a tocha do kit na mão a fez vê-lo de longe) e acabou pelo tempo, a 1,9 blocos |
| os vultos | a 36,1 blocos (contra o céu, se enterrou no chão mole, à vista 6,2 s) e a 42,7 (andou, não saiu da vista a tempo e se enterrou ali, à vista 6,0 s); no 2º roteiro, a 33,7 (à vista 7,6 s). Nenhum sumiu à vista |
| os sinais | 7 (o plano: 7): 2 alarmes falsos, o aviso e 4 sinais. No ermo, nenhum bloco que soe por perto (a porta, o vidro, o metal, a madeira): todos no som longe, mudo até a V6 |
| o fim da noite | às 23.459, "Noite 1 sobrevivida — recorde: 1"; a presença 100%; o degrau 1 → 2 |
| as encenações forçadas e a escalada (a rodada 3, 06:45 a 06:52) | o salto para as 14.000 marcou a noite (não conta); a N5 com a espreitadora (nasceu a 42,3 na ESPREITA); a caçada forçada (a mesma criatura, vez 2) a 33,2 com o contato a 12,5 em 6 s; a intensidade no auge deu 3 pulsos de Escuridão (4,1, 3,5 e 4,1 s, ≥ 45 s entre dois); a N8 com as 2 caçadoras e a 2ª contida quando as duas chegaram a < 24 |
| o Pacífico e o dia | o Pacífico: 0 vivas (todas se enterraram); de volta ao Normal, a 2ª caçadora voltou a 25,2 (a caçada não para); o `/time set day`: recolhidas na hora, a noite fechada sem contar (a presença 60%, o Pacífico, o comando de tempo) |
| nada no disco | 0 criaturas gravadas nos dois saves (o `lab/entidades_no_save.py`) |
| o Medo | na caçada, ~1 envio a cada 3 s (a subida com a intensidade, o segurar de 2 s): o pacote 2 e a S2 calibram o segurar (⚑ o pacote 2: o segurar de 8 s, ~1 envio a cada 9 s; a seção 8.5) |

**Os consertos da revisão independente (21/11/2026; o ramo `alpha-aa-v5p1`; a lista V5, a seção 4):** cada achado com o teste que falha com
o comportamento de antes e passa com o conserto. Na vaga leve, as 5 classes da noite (`DegrausDaNoiteTest`, `EscaladaEMemoriaTest`,
`JanelaDaNoiteTest`, `MenteDaNoiteTest`, `MilNoitesTest`): **31 de 31** com o conserto (a fase B, 02:47) e **25 de 31** com a API nova e o
comportamento de antes (a fase A, 02:53): falham só os 6 testes novos, cada um pelo achado dele (a conta fechada da noite 0 não se
esquecia; 329 silenciosas em 4.000 na 2ª noite de verdade; a revelação de novo depois de recarregar; o vento nas 20%; os 60,6° fora do cone;
o vento em 100% na prova da M7, a silenciosa incluída: 171 de 171, e o Medo do aviso em 142 delas). Os 8 GameTests novos do `GameTestsV5`
(cada um no seu lote: `v5_saiu`, `v5_relogio_volta`, `v5_queda`, `v5_fuga`, `v5_graca_grupo`, `v5_mente_sai`, `v5_encenacao_luz`, e o do
vidro no lote comum) compilados pelo javac (03:20, com o `GameTestsV5Calibracao`, o `GameTestsV0`, o `ComandosCriatura`, o
`ComandosCriaturaDiretor` e o `MedidorDoTique`, contra as classes novas das criaturas): a prova é o trem.

| a prova | o medido |
|---|---|
| a silenciosa na 2ª noite de verdade (V5-AA-01) | 0 em 4.000 escolhas em cada caso do degrau inflado (o Normal parado: o degrau 3; o Difícil: 4; o morto na 1ª: 3); na 3ª noite, ela volta |
| a prova da M7 (V5-AA-11; o CSV `$DEVILSDEN_BUILD/m7/vento-das-cacadas.csv`, 2.000 noites da N3 no mundo de brinquedo) | o vento da caçada perto em **1.462 de 1.829** caçadas comuns (**79,9%**: exatamente as que tiraram o Medo do aviso no plano); nas **171** silenciosas, o vento em **0** e o Medo do aviso em **0** (antes do conserto: 100% e a silenciosa incluída) |
| a mente refeita (V5-AA-06) | em 40 N1, recarregar logo depois da revelação não a repete, e depois do ensino não volta nem o aviso dele nem o nascer; a caçada soma |
| o cone da tela (V5-AA-07) | 60,6° (a borda no FOV 90), 64,7°, 68,6° (no 110), 75°, 76° (o canto correndo) e 79° na tela; 81° fora |
| o relógio que volta (V5-AA-03) | as contas da noite do relógio em diante se esquecem, e as de antes ficam; o `JanelaDaNoiteTest` agora com o `/time set` absoluto |
| ⚑ o teste da V5-p2 | o `DegrausDaNoiteTest.oMedoDaCacadaPertoNaoMandaACada3s` usava o plano da semente 77, que é das ~20% sem o Medo do aviso: agora pega o 1º plano com ele a partir dela (o que ele mede, o segurar de 8 s, não mudou) |

### 6.11 O que ainda não está aqui

- **O vento** é da S2: o nível do Medo já vai ao cliente; o que ele faz com o vento é dela.
- **Os sons do diretor com o Sound Physics** (21/11/2026): o `SonsDoDiretor.tocar` manda o volume que dá o nível do desenho (o do jogo puro)
  pela lei do jogo do núcleo; vale no mundo de um jogador. Além do alcance do desenho, mudo também com o mod (com o fator abaixo de 1, o
  alcance dele passa do desenho; a reverificação, N28). No servidor dedicado, o servidor não sabe do mod de cada cliente (a integração
  final). ⚑ Os sinais do mundo, achados na mesma conta (21/11/2026): iam com o volume 0,25 a 0,8 × (d/16 + 0,3) pelo `level.playSound`,
  e o alcance do som é 16 × o volume: além de ~16 a 28 blocos, o jogador nem recebia o pacote (a porta a 30 blocos: o volume 1,74, o
  alcance 27,8), e o sinal perto dela e o alarme falso quase sempre ficavam mudos. Consertado no mesmo dia (o integrador aprovou): o som vai
  só ao jogador, no sussurro (a seção 6.4; o teste `VolumeDoDiretorTest.oSinalDoMundoChegaNoSussurro`). Falta o ouvido: a rodada com o
  vento ligado e o dono decidem se o sussurro está no ponto.
- **O Medo e o aviso em grupo:** vão só ao dono da caçadora (o `SonsDoDiretor.tocar` e a mente dele); quem é caçado pela criatura de outro
  jogador não os recebe. Medir no servidor dedicado com 2 jogadores (o plano 3.0, item 12).
- **O clarão dos raios secos** como palco do vulto e **a tempestade de poeira como a hora dela**: pedem a Atmosfera (o mod das criaturas não
  depende dela); ficam com a parte 2 declarada.
- **O grupo** é o teto de caçadoras do grupo (a caçada de quem está num grupo cheio espera); a caçadora PODE trocar de alvo para outro
  jogador do grupo (a percepção da V4 decide; a revisão de 21/11/2026 corrigiu a frase de antes), fora de quem está na graça (a linha da V4
  acima).
- **"A porta posta que range":** o sinal range qualquer porta perto (a gerada também); separar a posta pede a marca do posto da V4 (o pacote 2
  dela).
- **A morte e a graça no jogo** só têm o GameTest (os roteiros põem a Resistência V no jogador parado). O modo de medida do pacote 2 segue
  a regra desde 21/11/2026 (o `ecf3c62b` da V5-p2): a morte virtual e a cancelada passam pelo `MorteNaNoite.depois`, e a graça só vem quando
  ela o pegou (a seção 8.2).
- **As noites medidas, o jogador sintético, o dano virtual, o tempo presa, o custo do tique e os parâmetros num arquivo** são do pacote 2: a
  seção 8.

## 7. Os sons (a V6)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V6.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v6.md`; **como funciona, o
portão da licença e o prompt de mais tomadas: o doc 23, a seção da V6** ([[23-o-som]], V6.1 a V6.13). Em uma tela: o servidor só manda o estado
(a semente, a fase, os eventos 100 a 105, a pancada) e o cliente de cada jogador decide pela distância DELE (a câmera): a camada (perto
< 16, médio 16 a 32, longe 32 a 96), o volume pela curva, a silenciosa (nada a 8 blocos ou mais), o tom e o pedaço pelo genoma
(`som/VozDaCriatura`), o relógio da voz, as fases (o atordoado, o sair da terra, o enterrar) e os passos (o material do chão + a camada
molhada). Os ganchos da V0 que o jogo chama no servidor (`ambiente`, `passo`, a `ferida` no servidor) ficam mudos; a `ferida` toca no
cliente (o `handleDamageEvent`). Os sons são as tomadas do ElevenLabs do Trailer 3, cortadas pelo `lab/sons_da_criatura.py` a partir da
lista `lab/criaturas/sons_da_criatura.json` (159 .ogg, os créditos no `creditos.txt`); trocar um som não muda o Java.

| a frente | o que a V6 lê ou deixa |
|---|---|
| a V2 | a voz do genoma (o tom, a faixa, o ritmo, o passo, o timbre da família, o alarme) e a silenciosa pelo `JeitoDaCaca.de(genoma)` |
| a V4, pacote 1 | os eventos 104 (o recuo) e 105 (o sem efeito); as fases FUGINDO e SUMIDA |
| a V4, pacote 2, e a V5 | o roer, o arranhar e os 4 sons do diretor; a costura com o `SonsDoAbrigo` e o `SonsDoDiretor`, feita em 20/11/2026 (o doc 23, V6.10) |
| o dev (o GameTest) | `mods/dev/.../gametest/GameTestsV6.java` (a família dev-gt-v6, 21/11/2026): o caminho do som do abrigo da silenciosa, do contrato ao pacote (o doc 23, V6.4); roda no trem |


## 7. As ações (a V3)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V3.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v3.md` (cada ação com o
gatilho, a duração, os quadros e o critério dos olhos). As palavras do dono: "uma criatura que persegue o jogador dentro do jogo" e "ela volta
a te perseguir" ([[../design/03-alpha-jogavel]], `:32` e `:41`). Tudo além disso é PROPOSTA (as ações novas, os números, os jeitos). Só a
criatura se mexe: os props e os veículos seguem parados.

### 7.1 Onde mora cada peça

| a peça | o arquivo | a família |
|---|---|---|
| as ações (as do trailer e as novas, no formato do trailer), o assado no Blender, a conversão, o corte e os JSON | `lab/criaturas/acoes.py` (e o `lab/criaturas/test_acoes.py`; o assado convertido em `lab/criaturas/acoes_assadas.json.gz`) | L-v (V3) |
| os JSON das ações (16) | `mods/criaturas/src/main/resources/assets/devilsden_criaturas/acoes/<nome>.json` | V-c (V3) |
| a ação lida (a conta pura) e o leitor | `main/.../acoes/Acao.java`, `LeitorDeAcoes.java` | V-c (V3) |
| o esqueleto puro (o FK do `ModelPart`, o giro no mundo, o IK de 2 ossos, a normal de dobra) | `main/.../acoes/Esqueleto.java` | V-c (V3) |
| a passada (as fases, o passo que não escorrega, o arco, os apoios, a casa e o polo, o alcance) | `main/.../acoes/Passada.java` | V-c (V3) |
| o leitor no recarregar dos recursos e o `AnimationDefinition` | `client/.../AcoesDaCriatura.java` (e uma linha no `DevilsDenCriaturasClient`) | V-c (V3) |
| o animador por quadro | `client/.../AnimadorDaCriatura.java` | V-c (V3) |
| os testes | `src/test/.../AcoesDaCriaturaTest`, `PassadaTest` e o `EsqueletoDoPlano` (o esqueleto do plano da `Montagem` com as ações somadas) | V-c (V3) |
| o roteiro da captura | `mods/dev/roteiros/alpha-v3.txt` | — |

Os sais: `0xA1FA_0300L` (a velocidade das ações), `0301` (o espelho por evento: saiu em 21/11/2026, toda ação segue o lado), `0302` (a
ordem dos apoios), `0303` (o tremido das fases), `0304` (a
espera), `0305`, `0307` e `0308` (o balanço dos braços soltos: a frequência, a força e a fase), `0309` (o LADO da criatura: toda ação
espelhável) e `030A` (a amplitude do tremor); o `0306` (o espelho do debater) saiu em 21/11/2026: o debater segue o lado.

### 7.2 O caminho: do trailer ao jogo, como DADO

1. **As chaves** (o `lab/criaturas/acoes.py`): as ações do trailer (`_acao_terra`, `_acao_cabeca`, `_acao_bote`, `_acao_recuo` e o
   `p_rastejar(u)` do `lab/video/criatura.py:501-621`, só lido) e as novas, escritas no MESMO formato (os ossos de FK em graus, Euler Y, X, Z
   nos eixos do corpo; o `quadril_loc`; os alvos do IK). Em todas: (a) o apoio que o trailer deixou no meio do passo (o `rastejar(0)`) desce
   para a casa: a espera e o aviso são parados; (b) **no lugar**: o bote e o recuo perdem o avanço do quadril, e os alvos andam junto (a
   entidade anda sozinha: o bote do trailer levava o corpo 52 px para a frente); (c) **sem o giro fixo da cabeça nem a quebra do tronco do
   trailer** (o contrato da V2, 3.7): o ry de base da `cabeca` (100° no rastejar, 150° de pé) e os três ângulos do `tronco_b` da pose de
   base saem; o que a ação mexe em cima fica (o 2º tranco do aviso: 0 a +72°).
2. **O assado** (`--assar`, pela trava `maquina-sozinha`: a janela com a sessão de vídeo): o Blender 5.2 em segundo plano monta a criatura
   pelo `criatura.py`, grava as chaves (a interpolação do Blender) e lê, quadro a quadro a 24 qps, a matriz e a cabeça de cada osso como ele
   resolve (o IK dos 4 braços grandes e das 2 pernas). O cru fica fora do Git.
3. **A conversão**: a rotação local de cada osso (Δ = O_pose·O_repouso⁻¹, L = Δ_pai⁻¹·Δ, C·L·Cᵀ em Z, Y, X: a mesma do `pose_do_assado` da
   V1), **desenrolada** quadro a quadro (das duas soluções Z, Y, X e dos 360°, a mais perto do quadro anterior: nenhum salto); a posição do
   quadril (a entrada do `posVec`); os alvos no espaço da raiz.
4. **O corte**: fica o quadro onde a CATMULLROM do jogo (a `Mth.catmullrom`, as pontas presas como o `AnimationChannel` faz) erra mais de
   0,5° (0,05 px na posição, 0,2 px nos alvos) contra o assado.
5. **O jogo** (`AcoesDaCriatura`, no recarregar dos recursos: o F3+T relê sem build): o `LeitorDeAcoes` confere e o
   `AnimationDefinition.Builder` monta (um canal ROTATION pelo `degreeVec` e um POSITION pelo `posVec` por osso, em CATMULLROM, sem o laço:
   o animador dá o tempo). A ação espelhável ganha a cópia espelhada. A recusada fica de fora com o porquê no log.
6. **As cadeias: a rotação do Blender ou o IK do jogo** (`"ik"` do JSON). As ações do trailer aprovadas (o `sair_da_terra`, o `enterrar`, o
   `aviso`, o `bote`) e o `de_pe` levam a rotação assada das cadeias (`"ik": "assado"`): o Blender, exato, nas cadeias do trailer. As novas e
   o recuo (`recuo`, `atordoado`, `levantar`, `grito`, `roer`, `bater`) levam as cadeias pelo IK do JOGO até os alvos assados (`"ik":
   "alvos"`): o JSON não traz a rotação dos braços e das pernas. O porquê, MEDIDO no assado cru (20/11/2026): o IK do Blender não tem polo,
   e nas chaves novas a dobra virava (o recuo com o apoio plantado no 1º quadro: 7 juntas dobradas que viram; o bater: 3; o levantar: 1); o
   IK do jogo tem o polo. A ESPELHADA de uma ação assada também vai pelo IK (os alvos espelhados): o zigue-zague de repouso dos braços dos
   dois lados não é o espelho exato, e a rotação de um no outro virava a dobra (medido no bote espelhado).

### 7.3 O formato 1 das ações

```
{"devilsden": {"formato": 1, "acao": "<nome>", "fonte": "lab/video/criatura.py", "sha256": "<do criatura.py>", "gerador": "lab/criaturas/acoes.py"},
 "duracao": <s, o tempo do último quadro-chave>,
 "laco": true | false | {"de": <s>, "ate": <s>},          # a ação inteira em laço, ou a parte do fim em laço enquanto a fase ou a marca vale
 "qps": 24, "interpolacao": "catmullrom",
 "gatilhos": ["andar" | "espera" | "evento:<id>" | "fase:<FASE>" | "marca:<MARCA>", ...],
 "mistura": {"entra": <s>, "sai": <s>},
 "cabeca": "jogador" | "acao",                              # a cabeça segue o jogador por cima, ou a ação manda nela
 "apoios": true | false,                                    # o IK dos apoios por baixo (o JSON não traz os ossos das cadeias)
 "espelhavel": true | false, "camada": "corpo" | "soma",    # a "soma" vai por cima do andar (o debater)
 "tremor": {"de": <s>, "ate": <s>},                        # a parte do tremor: o jogo escala o desvio dela em volta do fundo (× 0,7 a 1,3)
 "ossos": {"<osso>": {"rotacao": [[t, x, y, z], ...], "posicao": [[t, x, y, z], ...]}, ...},
 "alvos": {"a_e": [[t, X, Y, Z], ...], ...}}               # os punhos no espaço da raiz (X para a esquerda, Y para BAIXO, Z para trás, px)
```

- **Os valores são a entrada do `KeyframeAnimations`** (a convenção do formato 1 da biblioteca, 2.4): a rotação em graus, a posição pelo
  `posVec` (o jogo troca o Y), absolutos a partir do esqueleto reto e SOMADOS à pose do quadro (o PartPose com o fenótipo da V2). O tempo de
  cada quadro-chave em segundos; o 1º em 0, o último na `duracao`.
- **Os nomes** são os do contrato (`Ossos`): a ação acha o osso pelo nome em qualquer árvore e pula o que falta.
- **Os alvos** dizem onde o punho de cada apoio do trailer vai (o assado): o caminho para o IK das cadeias que a V2 monta com os mesmos nomes
  e outra geometria (7.7).
- **O espelho** (no jogo, `Acao.espelhada`): os ossos de um lado trocam com os do outro (`braco_a_e_1` ↔ `braco_a_d_1`, `mao_b_e` ↔
  `mao_b_d`, `a_e` ↔ `a_d`), a rotação (x, y, z) vira (x, −y, −z) e a posição (−x, y, z); as pernas ficam (os joelhos do trailer dobram
  para lados opostos).

### 7.4 O animador por quadro (o `AnimadorDaCriatura.animar`, depois do `AplicaFenotipo`)

1. **A ação da vez**: pela FASE (EMERGINDO → `sair_da_terra`; ENTERRANDO e SUMIDA → `enterrar`; ATORDOADA → `atordoado`, o tremor em laço
   enquanto durar; LEVANTANDO → `levantar`), pelo ÚLTIMO EVENTO (`ultimoEvento()` no tique em que chegou: 100 `bote`, 101 `grito`, 102
   `aviso`, 103 `levantar`, 104 `recuo` com o tremor em laço enquanto a marca RECUANDO durar, 105 `sem_efeito`, 106 `roer`, 107 `bater`), pela
   marca DE_PE (`de_pe`) ou A BASE: o `rastejar` tocado pela FASE DO PASSO (não pelo tempo) misturado com a espera (uma de 2, escolhida a cada
   parada) pela velocidade. A troca mistura as duas pelo `"mistura"` do JSON (o peso é o `f` do `KeyframeAnimations.animate`: tudo soma).
   Na FUGINDO, o `debater` soma por cima do andar. A pose de partida da biblioteca fica de fora (`modelo.pose(null)`); sem nenhuma ação
   lida, nada muda.
2. **O esqueleto** (o `Esqueleto` puro, com os campos copiados das partes): a escalada (a marca ESCALANDO: a raiz gira −90° em X, a barriga
   na parede); o IK dos APOIOS (7.5) com o peso da base e das ações com `"apoios"`; o IK das ações pelos alvos (todas as cadeias na ação
   `"ik": "alvos"`; nas outras, só a cadeia que não é a do trailer); o balanço dos braços que não são apoio; a CABEÇA que segue o jogador (o
   `cabecaYaw` e o `cabecaPitch` como giros no mundo, até ±70° e ±35°, 25% no `pescoco_a`, 30% no `pescoco_b` e 45% na `cabeca`), desligada
   nas ações com `"cabeca": "acao"`. Só as partes que o esqueleto mudou voltam ao modelo.
3. **A cadeia do trailer pela GEOMETRIA** (o `Estrutura.doTrailer`): as pernas sempre; o braço, se tem os segmentos do trailer e cada pivô
   (o PartPose do segmento no espaço do anterior, e o da mão) é o da peça `corpo_trailer` da biblioteca a 0,05 px. O fenótipo diz o que a V2
   quer (`doTrailer()` falso em 99,4% dos braços); a árvore, o que está montado: hoje (a montagem do fenótipo vazia) os 6 encaixes do trailer
   têm a cadeia do trailer, e a rotação assada vale. A cadeia que a V2 remontar com os mesmos nomes NÃO soma a rotação assada do trailer (a
   soma de Euler sobre a pose de base dela não é uma rotação composta): fica a do fenótipo, e o IK dos alvos a põe.
4. **O relógio** (por criatura, no cliente): quando cada fase começou (a criatura vista pela 1ª vez no EMERGINDO começa no tique 0, o
   nascer), a velocidade de verdade (a posição de quadro a quadro, alisada: o `limbSwing` do jogo satura em 5 blocos/s) e a fase do passo. O
   mesmo quadro desenhado duas vezes (a sombra do shader) não anda nada.
5. **O contrato com a V2, pacote 2** (o integrador, 20/11/2026): com as ações lidas, o `AcoesDaCriatura` chama
   `AplicaFenotipo.posaAPartida(false)` (a pose de partida do fenótipo sai: o animador posa a criatura inteira). A conta pura da V2
   (`MontagemDoFenotipo.postura`) roda UMA vez por árvore sobre o rastejar do animador no começo da volta (o corpo posto lido como a V2 o lê,
   e as partes devolvidas como estavam): ficam o ASSENTO (a altura da raiz: nada enterrado, nada flutuando) e o JEITO dos braços inteiros que
   não pisam (o erguido, o para a frente, o caído, o encolhido), somados com o peso da base; os alvos dos apoios descontam o assento (o chão
   de verdade não sobe com a raiz). O braço do encaixe novo (d, e, f, g; e o c remontado) segue nas ações a trilha do encaixe do trailer
   mais perto (d e f e g pelo a, e pelo pé, c pelo b), deslocada pela diferença entre os ombros.
6. **A vitrine das ações** (a prova no jogo): a criatura SEM IA com o nome `dd_acao:<ação>[:espelho]` toca a ação em laço;
   `dd_acao:rastejar:<blocos/s>` e `dd_acao:debater:<blocos/s>` andam no lugar (a esteira). Sem o comando, o jogador não tem criatura sem IA.

### 7.5 O rastejar procedural (a `Passada`)

- **Os apoios** (`Passada.escolher`): as pernas cuja cadeia existe e se vê; os braços de apoio do fenótipo (`Fenotipo.Braco.apoio()`,
  inteiros); o encaixe do trailer com a cadeia na árvore e sem braço no fenótipo (a árvore sem a edição da V2) pisa como no trailer; com
  menos de 2 apoios, os braços do trailer que existirem. O manco (`Genoma.Passo.manco`) nunca pisa: fica no alto, balançando.
- **As fases**: a permutação semeada pela `ordem` do gene e pela semente espalha os apoios na volta (o k-ésimo em k/n), e o tremido de
  ±0,04 tira toda simetria exata.
- **O pé que não escorrega**: no trailer, o apoio ia de y − S a y + S em 65% da volta e a cena andava 2S por volta (deslizava 54% da
  velocidade). Aqui **o corpo anda D = 2S / noChao por volta** e a fase avança pela distância andada (du = d / D): no chão, o apoio volta
  exatamente o que o corpo andou. O meio passo S é o do gene (3 a 12 px) e cresce com a velocidade para a volta não passar de 4 × a
  cadência por segundo (3,2 a 5,0: "3 a 5 voltas por segundo", o levantamento da criatura §6.4). Andar para trás roda a fase ao contrário;
  girar no lugar também anda os apoios.
- **O alcance** (`Passada.aoAlcance`): as casas do trailer (`criatura.py:480`) passam do alcance de alguns braços no rastejar (o Blender
  esticava a cadeia): a casa vem para o ombro até 0,88 do comprimento da cadeia, e o meio passo de cada apoio é o que os dois extremos
  alcançam a 0,97; o apoio de passo menor fica menos tempo no chão (noChao × S_k / S), na mesma volta: nenhum escorrega.
- **O arco**: no ar, o apoio volta pelo cosseno do trailer e sobe a `altura` do gene (2 a 6 px) num meio seno; a mão gira de −85° (no chão,
  os dedos para a frente) a −40° (no alto), o pé de 0 a +25°.
- **O IK de 2 ossos** (`Esqueleto.ik`): a cadeia (`braco_<e>_1..n` e o punho `mao_<e>`; as pernas `coxa`, `canela` e o punho `pe`) partida
  ao meio, cada parte rígida com o zigue-zague de base; a lei dos cossenos põe o cotovelo do lado do polo (o braço para fora e para cima, um
  pouco para trás: a aranha; o joelho esquerdo para trás e o direito para a frente, como no trailer). A parte de cima gira pelo PLANO DE
  DOBRA (o plano da cadeia como está, o ombro, o cotovelo e o punho, vai para o da solução); a de baixo, pelo arco mais curto dentro do
  plano. ⚑ O arco mais curto na parte de cima (a 1ª versão) virava a dobra: a cadeia pendurada para trás e o cotovelo para a frente ficam
  perto de 180°, e o giro em volta do braço ficava solto. A correção é COMPOSTA na rotação que a parte já tinha (o fenótipo e a ação
  ficam) e escrita em Z, Y, X. A mão e o pé apontam pelo arco mais curto.

### 7.6 Nada com cara de padrão

A velocidade das ações × 0,88 a 1,12 pela semente (as ações presas à fase, como o sair da terra, seguem o tempo da fase); **o LADO da
criatura** (`JeitoDasAcoes.canhota`, fixo pela semente, metade das sementes) em TODA ação espelhável (`JeitoDasAcoes.espelhoDoLado`): as
presas à fase (o sair da terra, o enterrar, o atordoado, o levantar: ela sai da terra, cai, levanta e se enterra do mesmo lado), as de
evento, o de pé, a base (o rastejar e as esperas) e o debater. Toda ação sai da base e volta a ela do mesmo lado: a emenda não abre o
espelho (a cabeça de −25° a +25° em Y, o broto_1 62°; o `asEmendasComABaseFicamDoMesmoLado`); **a amplitude do tremor** ×
0,7 a 1,3 pela semente (`JeitoDasAcoes.amplitudeDoTremor`), só no DESVIO em volta do FUNDO da parte do tremor (o `"tremor"` do JSON: o
atordoado e o recuo na parte em laço, o levantar no começo). O fundo (`JeitoDasAcoes.media`) é a reta entre as pontas da parte mais a
média do resto: na parte que fecha nas pontas (o atordoado e o recuo), é a média; numa parte com deriva, a reta a segue e a deriva fica
inteira (só o tremor escala). No jogo, o fundo × (1 − f) mais a ação × f, no mesmo tempo: a pose da queda inteira, a borda de 0,08 s
na entrada (e na saída, fora do laço), e a volta do laço pula só o que a ação assada pula; os alvos do IK, do mesmo jeito. A espera
escolhida a cada parada (`espera` ou `espera_baixa`); o balanço dos braços soltos (0,4 a 0,7 Hz, 6 a 12°) pela semente; o andar pelo gene
da V2 (a ordem, o tempo no chão, o passo, a altura, a cadência, o manco).

### 7.7 Os contratos

| a frente | o que a V3 usa ou deixa | os nomes |
|---|---|---|
| a V0 (o tronco) | a chamada e os eventos | `AnimadorDaCriatura.animar(modelo, criatura, passo, quantoPasso, idade, cabecaYaw, cabecaPitch)`; a `fase()`, o `ultimoEvento()`, o `tiqueDoUltimoEvento()`, as marcas |
| a V1 (o corpo) | a árvore pelo nome | o `getAnyDescendantWithName` (o mapa da árvore), `modelo.partes()`, `parte(nome)`, `pose(null)`; as cadeias pelos nomes de `Ossos` |
| a V2 (a variedade) | os apoios, o ritmo; o giro e a quebra ficam com ela | `Genoma.passo()`, `Fenotipo.Braco.apoio()`, `estado()`; as ações sem o giro de base da cabeça e sem a quebra do `tronco_b` (somam por cima do PartPose do fenótipo); ⚑ hoje, com o `AplicaFenotipo` e a `MontagemDoFenotipo` vazios, a criatura no jogo anda SEM a quebra e SEM o giro (o tronco reto, a cabeça sem o giro): eles voltam com o pacote 2 da V2. A cadeia que a V2 remontar (a geometria muda) vai pelo IK dos alvos e não soma a rotação assada (7.4) |
| a V4 (a caça e o abrigo) | quem dispara | os eventos 100 a 107 e as fases FUGINDO e SUMIDA; a marca RECUANDO segura o tremor do recuo; a ESCALANDO gira a raiz |
| a V6 (o som) | nada novo | o som do evento é dela (`SonsDaCriatura.evento`); o passo dos apoios no chão é o momento do som do passo, se ela quiser (`Passada.alvo`: o "ar" volta a 0) |

### 7.8 Como rodar

```
python lab/criaturas/acoes.py --assar      # o Blender assa (bash maquina_sozinha.sh V3 python lab/criaturas/acoes.py --assar)
python lab/criaturas/acoes.py              # escreve os JSON no mod a partir do assado
python lab/criaturas/acoes.py --conferir   # os JSON em dia
python -m pytest lab/criaturas -q -p no:cacheprovider
gradlew.bat :criaturas:test --tests com.devilsden.criaturas.AcoesDaCriaturaTest --tests com.devilsden.criaturas.PassadaTest
bash rodada_em.sh <worktree> <pasta> alpha-v3      # a vitrine das ações, a caça na luz e no escuro; depois python lab/captura.py <pasta>/run/saida
```

### 7.9 O que o medido mostrou (20/11/2026)

| a prova | o medido |
|---|---|
| o assado (`--assar`, pela trava `maquina-sozinha`, 12:12) | o Blender 5.2 em 5 s; 15 ações, 575 quadros; o assado convertido em `lab/criaturas/acoes_assadas.json.gz`, 197 KB |
| os JSON (16) | **184 KB ao todo**; os quadros-chave e o tamanho de cada um na lista (A-01 a A-16): o maior, o `sair_da_terra` (961 quadros-chave, 38 KB); o menor, o `sem_efeito` (55, 2,9 KB). Com as cadeias assadas, o `atordoado` passava de 1.034 quadros-chave (40 KB): o IK dos alvos o levou a 284 (11 KB) |
| o JSON contra o assado (o pytest, P-02) | todo canal a ≤ 0,5° e ≤ 0,05 px de cada quadro assado, como o jogo interpola; o `--conferir` em dia; 27 testes do `lab/criaturas` verdes (os 6 da V3 com os da V1 e da V2) |
| as viradas no assado cru do Blender (a junta dobrada mais de 8°, o `checar_movimento` do trailer) | **7 no recuo** (o apoio plantado no 1º quadro mudou o caminho da mão), **3 no bater**, **1 no levantar**; 0 no sair da terra, no aviso, no bote e no de pé. Daí o `"ik": "alvos"` |
| toda ação lê e monta (o JUnit `AcoesDaCriaturaTest`, P-01) | as 16; os ossos do contrato (`Ossos`), os gatilhos que existem, cada evento de 100 a 107 com ação, ≥ 2 esperas; o espelho troca os lados e o sinal; o JSON quebrado é recusado (o formato, o tempo fora de ordem, o número a menos, a interpolação, o laço fora da duração). **No jogo: "as ações da criatura: 16 lidas, 0 recusadas"** |
| nenhuma virada (o JUnit, P-03) | as 16 ações e as espelhadas, nas 3 formas, a 24 qps: **0** (a cadeia do IK do jogo pela dobra do cotovelo; a assada, por junta). O rastejar a 5 blocos/s, **300 genomas no corpo do trailer e 300 árvores inteiras (com a montagem da V2), 3 voltas a 60 qps: 0** |
| o maior passo de junta por quadro (a 24 qps; o trailer: 18,8 cm no rastejar, 22,9 ao sair, 68,4 no bote, 39,3 no recuo) | o rastejar (o corpo) 11,3 cm; o sair da terra 27,8; o enterrar 30,1; o bote 53,0 (o espelhado 53,2); o recuo 41,4 (42,5); o bater 54,9; o levantar 19,2; o atordoado 13,5; o grito 12,5; o debater 24,5; o roer 7,5; o sem efeito 8,2; o de pé 3,2; as esperas 0,7 e 0,3. **O rastejar com o IK a 5 blocos/s: 103 cm num quadro de 1/60 s** (o arco de volta: a mão volta 2S em ~2 quadros; não é salto de pose) |
| o punho no alvo (o IK de 2 ossos) | **0,000 px** em 177.112 alvos alcançáveis (nem longe demais nem dobrado demais) |
| o pé que não escorrega (o JUnit `PassadaTest`, P-04) | **o deslize no chão: 0,0000% do passo**, de 0,5 a 7,5 blocos/s, em 400 genomas × 3 comprimentos de cadeia; **a cadência no máximo 5,00 voltas/s** |
| as fases | nenhum par esquerda e direita a meia volta exata; 2,2% a ±0,005 dela (o tremido de ±0,04); duas fases nunca a menos de 0,04 |
| os apoios no corpo do trailer (a forma B, 2.000 genomas) | 5 apoios em 7; 6 em 1.418; 7 em 416; 8 em 159 |
| o IK, o caminho até o zero (FATO, para a próxima frente) | o arco mais curto na parte de cima: 641 viradas (o braço pendurado para trás e o cotovelo para a frente, perto de 180°); o plano de dobra alinhado: 0 no corpo do trailer, mas 816 nas árvores da V2 (o braço curto da barriga dobrado sobre si, o alvo perto do ombro: o arco da parte de baixo sem eixo); o giro da parte de baixo pela normal do plano e a casa ao alcance contínua (o ombro balança e a casa pulava para a crua); a decisão de pisar uma vez por árvore; e o giro do plano de dobra limitado a ~10 rad/s (nenhum polo fixo serve a toda trajetória): 0 |

**No jogo** (o roteiro `alpha-v3`, o mundo `teste_alpha_v3`, a semente 20261003, à meia-noite, SEM a visão noturna, no brilho padrão; 3 rodadas
em 20/11/2026, 13:06, 13:14 e 13:22): o mundo criado nas 3, 0 exceção, 0 "Invalid rotation" e 0 "Failed to load model"; "as ações da criatura:
16 lidas, 0 recusadas"; a biblioteca de peças com as 64 da V2. As 20 gravações viraram vídeo e folha de 12 quadros (o `lab/captura.py`), fora do
Git: `C:\Users\pedro\.devilsden-build-alpha-v3\run\saida\v3_<ação>\video.mp4` e `folha.png`. A 1ª rodada teve a câmera longe e o jogador abaixo
do tablado (o ermo é irregular); a 2ª e a 3ª, o chão plano aceso de 31 × 31 e a vitrine de 3/4 a ~7 blocos. O que os olhos viram (a 2ª
rodada): o rastejar na esteira lê como um bicho curvado de braços compridos que vão ao chão um de cada vez (as três criaturas, cada uma num
corpo da V2: a massa com espinhos, a curvada de braços longos, a pequena); o bote junta, salta com os braços para a frente e pousa, no lugar; o
sair da terra e o atordoado ficam rentes ao chão; a caça na luz mostra o rastejar de verdade vindo pelo chão e a criatura flanqueando para fora
da vista (o jeito da V4), e o bote acontece fora do quadro (o jogador não vira a câmera); a 3ª rodada, na esteira a 5,5 blocos/s, mostra quadro a quadro os
braços compridos trocando de apoio com as mãos no chão; e a caça no escuro mostra a criatura quase invisível ao longe e, aos 10,2 s, a massa
preta tomando a esquerda da tela no bote, a câmera indo ao chão com o golpe.

### 7.10 O que ainda não está aqui

- **21/11/2026, o conserto da revisão independente** (o workflow `wf_26b31566-1ea`, confirmado pelo cético `wf_3e7398bf-403`; o ramo
  `alpha-aa-v3`): o atordoado e o levantar NUNCA espelhavam (o `daFase` tocava sempre a versão sem espelho) e o tremor não variava pela
  semente (só a velocidade), contra a lista (§1: "nada com cara de padrão"); toda criatura desabava com a cabeça e os braços do mesmo lado.
  FEITO: o lado fixo da criatura (canhota em 1.033 de 2.000 sementes) e a amplitude do tremor (de 0,700 a 1,300) em volta do fundo (7.6);
  o `JeitoDasAcoesTest` falhou com o comportamento de antes (0 de 2.000 espelhadas; a amplitude de 1,000 a 1,000) e passa com o conserto.
  A emenda do fim do levantar no rastejar (o que o cético pediu para conferir), pela conta sobre os JSON: 0,00° com os dois do mesmo lado
  (a base espelha junto), contra 53,6° na cabeça se o levantar espelhasse e a base não. A vitrine (o roteiro `alpha-aa-v3`) ficou pronta e
  não rodou: a fila do cliente estava atrás do build do trem (21/11/2026, 04:42).
- **21/11/2026, o laço do recuo que fecha nas pontas** (o achado do conserto acima; o pedido do integrador, no mesmo ramo): a parte em
  laço do recuo tinha a deriva do corpo (as mãos e os pés andavam 6 px do modelo em relação à raiz em 1,17 s: o corpo que se afastava das
  mãos plantadas, uma vez só no trailer). Com a marca RECUANDO (20 a 40 tiques) além da 1ª volta (~1,3 a 1,7 s, pela velocidade), os alvos
  pulavam 6 px na volta e, quando a marca acabava, de novo (o `Acao.tempo` sem segurar vai ao fim da ação). FEITO no gerador
  (`lab/criaturas/acoes.py`): o `laco_fechado` tira dos alvos a deriva da parte em laço (a reta do começo ao fim dela) e o `cortar` prende as
  pontas da parte como quadros-chave; os ossos já fechavam no assado e ficam como estão (a reta desfaria um Euler equivalente). Os JSON do
  recuo e do atordoado mudaram: a volta do laço pulava 5,985 px no recuo e 0,322° na mandíbula do atordoado (o corte), e agora 0; as mãos
  e os pés do recuo ficam a ≤ 0,015 px do fim no laço. No jogo a entidade foge sozinha na velocidade da caça: as mãos não ficavam plantadas
  de todo jeito. A prova: o `oLacoDoRecuoFechaNasPontas` (o `JeitoDasAcoesTest`) falhou com os JSON de antes e passa com os novos; o
  `test_a_parte_em_laco_fecha_nas_pontas` do lab.

- **21/11/2026, a 2ª onda** (a reverificação `wf_147ca426-c11` sobre a junção 17 `4437c628`; o ramo `alpha-aa-v3b`). **O N12** (a
  regressão do conserto acima): a base passou a tocar do lado da criatura, mas o sair da terra e o enterrar não espelhavam; nas canhotas, a
  emenda de 53,6° (a cabeça de −25° a +25° em Y, o pescoço 13° e 18°, o broto_1 62°) foi para o fim de todo EMERGINDO (0,2 s) e o começo de
  todo ENTERRANDO e SUMIDA (0,12 s): a revelação, os vultos à vista, o amanhecer e a graça. FEITO: o sair da terra, o enterrar e o de pé
  espelham (as cadeias pelo IK dos alvos espelhados, como o bote e o aviso), e TODA ação segue o lado da criatura. As de evento espelhavam por
  evento (o sal `0301`, desde a entrega da V3) e a emenda delas com a base abria o espelho inteiro em metade dos eventos: agora seguem o lado
  (a lista promete o espelho "em ~1/2 das sementes"). A prova: o `asEmendasComABaseFicamDoMesmoLado` (o `JeitoDasAcoesTest`: as quatro
  transições de fase em 0° nos dois lados; em toda ação, a canhota emenda igual à destra) falhou com a junção 17 (o sair da terra e o
  enterrar a 61,7° na canhota) e passa com o conserto. **O N13:** o roteiro `alpha-aa-v3` cobre o EMERGINDO, o ENTERRANDO e o bote entre
  duas bases (o integrador o roda nas pranchas da autoauditoria). **O N14:** a javadoc do `AnimadorDaCriatura` conta o lado em toda ação e a
  amplitude do tremor; na vitrine, a ação toca do lado da criatura e o `:espelho` mostra o outro lado (antes, numa canhota, a de fase não
  tinha como tocar sem espelho).
- **21/11/2026, a 3ª e a 4ª ondas** (as reverificações `wf_07a119d2-20a` sobre a junção 18 e `wf_51adc9e5-f10` sobre a 19; o ramo
  `alpha-aa-v3c`, os commits `fafd9248` e o seguinte). O roteiro `alpha-aa-v3` cobre também **o de pé entre duas bases** (o passo 6, a
  gravação `v3aa_rastejar_de_pe`: o de pé passou a espelhar nas canhotas na 2ª onda). **O que o JUnit garante e o que fica para o olho:** o
  `asEmendasComABaseFicamDoMesmoLado` compara só a ROTAÇÃO dos ossos que a ação e o rastejar têm (0° nas 4 transições de fase; nas outras, a
  canhota igual à destra); o IK das cadeias nas emendas (os braços a e b pelos alvos espelhados, os c pela trilha do b, as pernas pelos
  alvos sem espelho) nenhum teste vê, e se julga na vitrine. O fim do bote fica a 46,2° do rastejar(0) nos dois lados (o broto_1; o do
  aviso a 134,7°, o do recuo a 98,8°) e o de pé é outra pose: a mistura mostra esse giro, que é da própria ação. O roteiro manda o nome do
  sair da terra ANTES de gravar (a troca seca da vitrine, o "entra" 0, fica de fora) e conta o tempo de cada passo como o executor roda (um
  passo por tique; o 1º quadro no 3º tique do gravar); no passo 1, os 6 s pegam dois recomeços da vitrine (a queda de novo), que o jogo não
  tem. As javadocs da `VITRINE` (o `:espelho` inverte o lado) e do `canhota` (as 16 ações) acertadas com o código.
- **21/11/2026 17:10, a rodada da vitrine `alpha-aa-v3`** (o ramo `alpha-aa-v3c`, o roteiro de `8ac699a5`; na fila do cliente desde as
  12:45): o mundo criado, 0 erros, as 16 ações lidas e 0 recusadas, as 6 gravações e a foto (o vídeo e a folha fora do Git:
  `C:\Users\pedro\.devilsden-build-alpha-v3\run\saida\v3aa_*\`). **O olho**, nas pranchas `docs/design/estudos/alpha-jogavel/v3-emendas-fase.jpg`
  e `v3-emendas-evento-de-pe.jpg` (os quadros seguidos, a 20/s, de cada troca; a destra 20261142 e as canhotas 20261141 e 20261140): as
  canhotas caem no atordoado com os braços para o lado delas, espelhadas da destra; nas 7 emendas com a base (o fim do levantar, o fim do
  sair da terra, o começo do enterrar, as duas pontas do bote e as do de pé), NENHUMA troca de lado e nenhum salto de um quadro: a pose passa
  na mistura do JSON, do mesmo lado, e os braços longos da 20261141 varrem do plantado (o IK dos alvos espelhados) ao passo do rastejar em
  4 a 5 quadros. As trocas curtas (o começo do enterrar, 0,12 s, e o do bote, 0,06 s) são rápidas nos DOIS lados: é o `"entra"` do JSON,
  não o lado. A medida da mudança da silhueta quadro a quadro confirma: o maior pico de cada canhota cai dentro da própria mistura, espalhado
  em 2 a 5 quadros, como o da destra. O que o olho não alcança: a ~10 blocos e a 854 × 480, as criaturas pretas são silhuetas de ~50 px;
  o lado e o salto se leem, cada braço (a, b ou c) não. Para ver braço a braço, uma câmera a ~3 blocos de uma criatura por vez.
- **21/11/2026 20:21, a rodada DE PERTO** (`alpha-aa-v3-perto`, o pedido do integrador para fechar o N13; o roteiro de `5e12c948`): UMA
  criatura por vez (a destra 20261142 e as canhotas 20261141 e 20261140), a câmera a ~3,4 blocos dela (de frente, 1 bloco acima, o olhar a
  30°), a tela de 1920 × 1200 (a sobreposição no `options.txt` da pasta de jogo; não havia `options.txt` antes, e voltar é apagá-lo), o
  quadro gravado em 960 × 587. 0 erros, as 16 ações lidas, as 15 gravações (o vídeo e a folha fora do Git:
  `C:\Users\pedro\.devilsden-build-alpha-v3\run\saida\v3p_*\`). **O olho**, nas pranchas `docs/design/estudos/alpha-jogavel/v3-perto-fase.jpg` e
  `v3-perto-bote-de-pe.jpg` (as 7 emendas, os quadros seguidos a 20/s, as 3 criaturas): de perto, os braços se leem um a um (os longos da
  20261141, os curtos da 20261140) contra o chão claro. Nas 7 emendas, cada braço e cada perna passa a mistura sem pulo de um quadro, sem
  atravessar o corpo e sem o cotovelo virar: na canhota, os braços pelo IK dos alvos espelhados vão do plantado (o triângulo dos braços
  longos à esquerda da tela) ao passo do rastejar em 3 a 5 quadros, e voltam igual; os c seguem a trilha do b sem descolar. A troca
  mais rápida, o começo do enterrar (0,12 s) e o do bote (0,06 s), muda a pose em 1 a 2 quadros nos dois lados (o `"entra"` do JSON). A
  mudança da silhueta quadro a quadro confirma: o maior pico de cada gravação cai na própria mistura, nas 3 criaturas. O N13 fecha: o IK
  das cadeias nas emendas das canhotas, que o JUnit não vê, conferido de perto.
- **O julgamento dos olhos do dono e do integrador** sobre as capturas (as folhas e os vídeos acima). A vitrine mostra uma criatura por ação em
  laço; o aviso e o bote VISTOS DE FRENTE numa caçada de verdade, à noite e sem a visão noturna, pedem o jogador que vira a câmera para ela (o
  passo do roteiro que olha para uma entidade não existe: o `olhar` vai a um ponto). A caça no escuro está gravada (`v3_caca_no_escuro`).
- **A escalada** (a raiz a −90° com a marca ESCALANDO) não aparece nas capturas: nenhuma semente gravada escala.
- **O de pé** (a marca DE_PE) não tem quem a ligue (o `setDePe` não é chamado por nenhuma frente): a ação existe e toca na vitrine.
- **As ações em JSON com as cadeias assadas** (o sair da terra, o aviso, o bote, o enterrar, o de pé) valem exatas nas cadeias do trailer; nos
  braços que a V2 monta com outra geometria elas vão pelo IK dos alvos (a trilha do encaixe do trailer mais perto nos encaixes novos), sem a
  rotação assada: a forma fina do braço da V2 nessas ações é do IK de 2 ossos.
- **A soma de Euler** (o contrato do formato 1: as ações somam ao PartPose) com os ângulos de base da V2 no PartPose (a quebra do tronco, o giro
  da cabeça) não é uma rotação composta: a cabeça e o tronco nas ações do trailer seguem a convenção; uma composição por matriz pediria o
  `KeyframeAnimations` nosso (o caminho está no `Esqueleto.girarNoMundo`).
- **O som dos passos** (a V6): o pé que pousa é o momento (a `Passada.alvo` volta o "ar" a 0); o gancho não foi ligado.

## 8. A calibração da noite (a V5, pacote 2)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V5.md` (o pacote 2); a lista: `docs/design/estudos/alpha-jogavel/lista-v5.md` (as linhas
V5-P2). O dono: "uma frequência não tão rara, mas não tão comum. A gente sabe medir isso para que gere realmente uma sensação de terror" e "o
jogador, ele tem que ter medo da noite" ([[../design/03-alpha-jogavel]], `:36-39`). As metas são PROPOSTA do plano (a 2.1); o medido no jogo
vale e se anota aqui ([[medido-no-jogo-vale]]). A seção 6 é o diretor (o pacote 1); esta é a régua dele.

### 8.1 Onde mora cada peça

| a peça | o arquivo | a família |
|---|---|---|
| o modo de medida (o golpe virtual, a morte cancelada, a cura que roda, o tempo presa) | `mods/criaturas/.../noite/ModoDeMedida.java` (o `DiretorDaNoite.iniciar` o liga; o diretor lê a vida que vale; o `RegistroDaNoite` a escreve) | V-d |
| os degraus da escalada como DADO (uma linha por degrau) | `mods/criaturas/src/main/resources/devilsden_criaturas/noite/degraus.csv`, lido pelo `ParametrosDaNoite.lerDegraus` | V-d |
| o segurar do Medo da caçada | `ParametrosDaNoite.MEDO_CACADA_SEGURA` | V-d |
| os ganchos do GameTest | `TesteDoDiretor.criaturasDe` e `TesteDoDiretor.plano` | V-d |
| os testes sem o jogo | `src/test/.../DegrausDaNoiteTest` | V-d |
| o jogador sintético (as arenas) | `mods/dev/.../gametest/GameTestsV5Calibracao.java` e a linha dele no `fabric-gametest` do `fabric.mod.json` do dev (no main desde o 13º expresso, o `71ad5ffc`; sem a chave, o teste passa na hora: a 8.3) | dev-gt-v5 |
| os comandos `medida` e `tique` | `mods/dev/.../ComandosCriaturaDiretor.java` e `MedidorDoTique.java` | dev-v5 |
| os roteiros | `mods/dev/roteiros/alpha-v5-medida.txt` (as 6 noites), `alpha-v5-presa.txt` (o tempo presa e o custo do tique), `alpha-v5-presa-b.txt` (os 9 lugares refeitos com o índice e a noite parada dentro), `alpha-v5-dono.txt` (a 1ª noite do dono) | — |
| a conta | `lab/calibra_noite.py` (`noites`, `sintetico`, `presa`, `tique`, `degraus`, `trocar`) | — |

### 8.2 O modo de medida (o dano virtual)

> ⚑ A J3 (26 a 28/11/2026) mudou o modo de medida: o `depoisDaArmadura` respeita as tags de dano como o jogo, e o susto conta à parte dos
> golpes (a linha `susto_virtual`, a conta `sustos`, a coluna `sustos` das arenas, a causa "o susto" na morte virtual). Está na 9.4.

FATO: a Resistência V das rodadas do pacote 1 mentia (nenhum golpe tirava vida, a cura não rodava e a fome caía menos), e a morte de verdade
leva o jogador ao ponto de nascer e acaba a medida (a crítica técnica M6). O `/dd criatura medida ligar` (ou o GameTest da calibração):
- **o golpe da criatura é virtual:** o `ServerLivingEntityEvents.ALLOW_DAMAGE` (a Fabric o chama no `LivingEntity.hurt` antes do sono, do
  escudo e do tempo de invulnerável: o `LivingEntityMixin` da `fabric-entity-events-v1` 1.6.1) conta o dano que seria, já com a armadura e a
  dureza (`CombatRules.getDamageAfterAbsorb`), a Resistência e a proteção dos encantamentos (`getDamageAfterMagicAbsorb`), e devolve falso;
  o golpe no escudo erguido passa ao jogo (o dano vai a zero e o bote desarma o escudo, a V4);
- **a vida que vale** é a do jogo menos o dano virtual acumulado: é ela que o diretor lê no `Olhar` (a intensidade, "+2 por ponto de vida
  perdido", e o quase-golpe) e que o CSV escreve na coluna `vida`;
- **a cura roda:** o dano virtual sara pelas regras do `FoodData.tick` (a fome cheia com saturação: a cada 10 tiques; a fome ≥ 18: 1 ponto a
  cada 80 tiques), e cada ponto curado gasta 6 de exaustão de verdade: a fome cai como cairia;
- **a morte virtual:** a vida que vale chega a 0: a linha `morte_virtual`, e a vida e a fome voltam cheias sem sair do lugar. O
  `/dd criatura medida imortal` só conta e enche a vida (a caçada segue: o tempo presa e o custo do tique pedem a perseguição que não acaba);
- **o resto do dano é de verdade** (a fome, a queda, o fogo), com a morte cancelada pelo `ALLOW_DEATH` (a vida e a fome devolvidas, a linha
  `morte_cancelada`);
- ⚑ **a morte do modo é a morte do jogo** (o conserto de 21/11/2026, sobre a regra nova da graça da V5-p1): com a graça ligada, as duas
  mortes (a virtual, com a fonte do golpe dela, e a cancelada, com a fonte dela) passam pelo `MorteNaNoite.depois`, o mesmo caminho da morte
  de verdade: a sequência zera e, de noite, o `DiretorDaNoite.morteDeNoite` decide. **A graça só quando ela o pegou** (a fonte é a criatura,
  ou uma caçadora na CAÇA atrás dele a < 16 blocos); nas outras (a queda longe dela, a fome), a noite fica `morreu` (não sai como
  sobrevivida), a caçada segue e o degrau não desce. Antes, o modo dava a graça ele mesmo em toda morte virtual de noite, e a morte cancelada
  não marcava nada. Na calibração de 20/11 toda morte virtual foi pelo golpe dela (a graça vale igual), e nenhuma foi cancelada nas noites
  medidas: o medido da 8.7 fica. As provas: o `MorteDoModoTest` (a guarda do código: o modo não dá a graça por conta própria) e o GameTest
  `aMorteDoModoSegueARegraDaNoite` (no trem: a virtual pelo golpe dela dá a graça; a queda sem ela, não; a queda com ela atrás, sim);
- **o que o modo NÃO reproduz:** o empurrão do golpe, o tranco vermelho na tela e o desgaste da armadura × 3 da V4 (o golpe virtual não chega
  ao `hurt`). As linhas novas do CSV: `golpe_virtual`, `morte_virtual`, `morte_cancelada` e `presa`.

### 8.3 O jogador sintético (as arenas)

O `GameTestsV5Calibracao.oJogadorSintetico` (o lote `v5_calibracao`, opcional: `required = false`) **só roda com a chave** `DEVILSDEN_CALIBRACAO`
no ambiente (`1`, ou `arenas=8,rodadas=13,janela=240,politicas=PARADO+CORREDOR,saber=0+24`, ou as linhas uma a uma:
`linhas=CORREDOR:alerta=16;PARADO:saber=48;ENCAIXOTADO:saber=8:noite=5`); sem ela, passa na hora: o trem não paga a calibração. O servidor do GameTest não espera o relógio (o `GameTestServer.waitUntilNextTick` só roda as tarefas): a hora de jogo passa mais
depressa que a de máquina, e nada aqui é de tempo.
- **As arenas:** no mundo plano, a partir de x = z = 3.000 (longe das estruturas dos outros testes), uma linha por política (e por variante)
  e uma coluna por arena, a 256 blocos uma da outra (a criatura vê no máximo 64). Os chunks de cada arena (13 × 13, 96 blocos
  para cada lado do centro) ficam FORÇADOS durante o lote (o bilhete do jogo, nível 31: as entidades tiquetam; o servidor do GameTest vem com
  a distância de simulação 0, e a criatura a 64 blocos do jogador ficaria parada), e a 1ª rodada espera todos tiquetarem; um erro no meio
  desliga o modo de medida, o registro e os chunks forçados antes de subir (eles são do servidor inteiro).
- **Cada rodada:** o relógio às 13.100 de um dia novo; em cada arena, um jogador sintético NOVO (o jogador em sobrevivência da V0, que não
  tica: a política o move com o `move`, o vira, bate e faz a fome andar com o `FoodData.tick`) no degrau da política, e a caçadora do diretor
  de verdade (`TesteDoDiretor.porCacadora`: a semente pela memória e pelo contexto da V2, a ordem CAÇAR; a mente do diretor a adota e dosa a
  pista quando ela o perde), nascida a 24 a 64 blocos, atrás dele (±90° do olhar). O diretor roda tique a tique por ali; o golpe é virtual; a
  1ª morte virtual acaba a caçada da arena; a janela (contada do nascer da criatura daquela arena) acaba as outras. A rodada fecha quando todas acabam ou a janela passa; tudo é tirado (as
  criaturas, o estado do diretor e do modo, o jogador).
- **As políticas:** o PARADO (de pé, sem luz, olhando para um lado só); o CORREDOR (sem luz: com ela a ≤ 24 blocos, corre para longe a 5,6
  blocos/s dentro de um círculo de 40 blocos, ao longo da borda quando chega nela; a ≥ 32, para; corre só com a fome acima de 6, e a corrida
  gasta 0,1 de exaustão por metro, como no jogo); o LUTADOR (sem luz, a espada de ferro: de frente para ela, o golpe de 6 a cada 13 tiques a ≤
  3 blocos, com o empurrão de 0,4; atordoada ela, corre para longe até ela voltar); a TOCHA (a tocha na mão, sempre de frente para ela, e o
  fogo aos pés dela a ≤ 3,5 blocos e a ≤ 50° da frente, o isqueiro a cada 3 s: "a luz e o fogo bem usados"); o ENCAIXOTADO (na N5, dentro de
  uma caixa de pedregulho posto, 3 × 3 × 3, cada bloco com a marca do posto da V4, sem luz).
- **As variantes de cada linha:** o `saber` (0 é o jogo de hoje: o diretor põe a caçadora com o alvo nele, e ela "começa sabendo onde ele
  estava agora", a V4; R > 0 é a alavanca proposta: ela nasce na PROCURA só com a região, a R blocos dele, como a pista dosada), o `alerta`
  (a distância em que o jogador sintético percebe a criatura e reage: 24 sem dizer; o corredor para a 8 blocos além dele) e a `noite`.
- **A saída:** `run-gametest/saida/sintetico/cacadas.csv` (uma linha por caçada: a política, o saber, a semente, a assinatura, o
  temperamento, a escala e a velocidade, a distância do nascer, o desfecho, o tempo até morrer e até o contato, a menor distância, os golpes,
  o dano e o curado, os atordoamentos, os fogos, as espadadas, a brecha, a fome no fim e o plano da noite) e `noite.csv` (o registro do
  diretor das arenas); `python lab/calibra_noite.py sintetico <cacadas.csv>` faz a tabela.

### 8.4 As noites medidas, o tempo presa e o custo do tique

- **As noites medidas** (`alpha-v5-medida`, o mundo `medida_alpha_v5_1`, a semente 20261003, com a máquina sozinha): seis noites inteiras
  (12.400 a 23.500, ~9,2 min cada), todas na N3, com o modo de medida ligado (a graça vale) e o jogador de teste da E1: o ermo fugindo
  (`fugir 48`), o ermo parado, o ermo batendo (a espada de ferro), a avenida da metrópole fugindo, o escritório parado (`dd decoracao ir
  escritorio 0`; na 1ª rodada, sem o índice, o comando falhou: a nota na 8.7) e o bioma vulcânico parado (`dd ir_vulcao 140 0 0`, a Q13). Antes de cada noite, as mãos vazias (o kit dá tochas) e a fome
  cheia; depois de cada ir, o modo de jogo refeito (os comandos de ir põem o voo). Cada noite começa às 12.400 de um dia novo pelo `time set`
  absoluto (o salto é de dia: a noite conta).
- **O tempo presa** (`alpha-v5-presa`, o mundo `medida_alpha_v5_2`): em 10 lugares densos (o mercado, o escritório, o corredor do hospital, a
  plataforma do metrô, o shopping, a praça de alimentação, o restaurante, o galpão, o depósito e a avenida), a caçada forçada do diretor
  (`dd criatura encenar caca`) com o jogador de teste fugindo por 90 s, no modo imortal (o `dd decoracao ir LUGAR 0`; o
  `alpha-v5-presa-b` refaz os 9 com o índice e acrescenta a noite parada DENTRO: pedida na plataforma do metrô, saiu no depósito de um
  mercado, a nota na 8.7). O modo conta, a cada segundo, cada criatura do
  diretor em caça ou procura que QUER andar (o caminho com o fim a mais de 1,5 bloco, ou o passo pedido ao corpo: a regra da saída de
  emergência da V4) e não sai do lugar (< 0,25 bloco); a cada minuto de perseguição dela, a linha `presa` (os segundos presa no minuto, e as
  saídas de emergência e os tiques presa da V4). Cada lugar num dia novo (o meio-dia recolhe a de antes).
- **O custo do tique** (o fim do `alpha-v5-presa`): na avenida, à meia-noite parada, com a regra `criaturasDaNoite` desligada, o
  `dd criatura tique 60 NOME` (o `MedidorDoTique`: de um `START_SERVER_TICK` ao `END_SERVER_TICK` seguinte, cada tique do servidor
  integrado) sem criatura, com 5 caçando o jogador parado (o `dd criatura invocar ... CACA 16` em 5 direções), com as 5 e o jogador fugindo,
  e sem nenhuma de novo no fim (a deriva).

### 8.5 Os degraus como dado e o Medo da caçada

- **O `degraus.csv`** (uma linha por degrau: `n`, a 1ª pista, os vultos, a chance de caçada, a hora da 1ª caçadora, quantas caçam, a
  espreitadora) é lido uma vez, quando a classe `ParametrosDaNoite` carrega. O arquivo quebrado não sobe calado: o cabeçalho, as 10 colunas,
  a ordem dos degraus, o mínimo acima do máximo, a chance fora de 0 a 1, as caçadoras fora de 0 a 3, a espreita que não é `sim` nem `nao` e a
  caçada depois das 22.500 param a classe com a linha e o porquê (o `DegrausDaNoiteTest` confere antes do build; desde 21/11/2026 ele
  confere também a hora da 1ª caçadora de cada degrau contra a faixa da lista V5-09, em 1.000 planos: a N2 de 240 a 360 s, a N3 de 180 a 300,
  da N4 em diante de 150 a 300). Trocar uma linha: `python
  lab/calibra_noite.py trocar N coluna=valor` (confere de novo) e o `MilNoitesTest`.
- **O segurar do Medo da caçada** (o pacote 1 pediu a revisão): com 2 s, a meia-vida de 5 s do cliente o deixava 0,05 abaixo ~0,5 s depois do
  segurar, e a mente (1 passo por segundo) mandava de novo: ~1 envio a cada 3 s, o vento subindo e descendo em degraus. Agora 8 s: com a
  caçadora parada perto, 1 envio a cada ~9 s (a subida da intensidade ainda manda antes, quando passa de 0,05); quando ela se afasta para além
  de 32 ou cai, o vento volta 8 s depois, mais a meia-vida: o medo fica um pouco depois do perigo.

### 8.6 Como rodar

- **Sem o jogo:** `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.DegrausDaNoiteTest` (e o `MilNoitesTest`, o
  `MenteDaNoiteTest`, o `EscaladaEMemoriaTest`).
- **O jogador sintético** (pela vaga do build, como o GameTest do trem, com a chave no ambiente):
  `DEVILSDEN_CALIBRACAO="arenas=8,rodadas=13,janela=240,saber=0+24" DD_FRENTE=V5-p2 DD_TAREFAS=":dev:runGametest" bash
  .../integrador/vaga_de_build.sh <worktree>/mods <pasta de build>`; depois `python lab/calibra_noite.py sintetico <pasta de
  build>/run-gametest/saida/sintetico/cacadas.csv`.
- **As noites e o tempo presa:** `bash .../maquina_sozinha.sh V5-p2 bash .../rodada_em.sh <worktree> <pasta de build> alpha-v5-medida` (e
  `alpha-v5-presa` e `alpha-v5-presa-b`); depois `python lab/calibra_noite.py noites <pasta de build>/run/saida`, `presa` e `tique`.
- **Os comandos:** `/dd criatura medida ligar|imortal|desligar|estado`; `/dd criatura tique SEGUNDOS NOME`.

### 8.7 O que o medido mostrou

**Sem o jogo (a vaga leve, 20/11/2026 13:46):** 22 de 22 (`DegrausDaNoiteTest` 3, `MilNoitesTest` 6, `MenteDaNoiteTest` 6,
`EscaladaEMemoriaTest` 6, o `SaisTest` do dev 1). O Medo da caçada perto, na conta: ~1 envio a cada 9 s no teto da intensidade (o pacote 1
media ~1 a cada 3 s).

**O jogador sintético, a 1ª calibração** (20/11/2026, 13:53 a 14:45, o `runGametest` do ramo com a chave
`arenas=8,rodadas=13,janela=240,saber=0+24`: 64 arenas ao mesmo tempo, 13 rodadas, **832 caçadas, 104 por linha**; a N3, e a N5 no
encaixotado; o servidor do GameTest a ~20 tiques por segundo com as 64 arenas, 4 min de máquina por rodada; os 72 GameTests verdes, o lote
`v5_calibracao` incluído):

| a política | o saber | as caçadas | morreu (o IC 95%) | a meta (PROPOSTA) | até 60 s | o contato (< 16 blocos), a mediana | o que mais |
|---|---|---|---|---|---|---|---|
| PARADO | sabe | 104 | **100%** (96 a 100) | 40 a 70% ✗ | 100% | 7,5 s depois de nascer | morre a mediana 18 s depois de nascer, com 4 a 9 golpes; o temperamento não muda nada (a mediana de 17 a 19 s em todos) |
| PARADO | 24 | 104 | **99%** (95 a 100) | 40 a 70% ✗ | 99% | 7,7 s | a região a 24 blocos não salva quem fica de pé ao ar livre: ela o vê a 16 na penumbra da lua |
| CORREDOR (alerta 24) | sabe | 104 | **0%** (0 a 4) | 10 a 25% ✗ | 0% | 32,8 s (em 54 das 104) | ela chega a 4,4 blocos no mais perto (a mediana 13), mas nunca bate; a fome cai de 20 a 6-20 (a mediana 11): a corrida gasta |
| CORREDOR (alerta 24) | 24 | 104 | **0%** (0 a 4) | 10 a 25% ✗ | 0% | 37,0 s (em 47) | o mesmo |
| TOCHA | sabe | 104 | **0%** (0 a 4) | menos de 5% ✓ | 0% | 8,7 s | ela recua e cai no fogo em todas: 2 a 4 atordoamentos e 3 a 8 fogos por caçada; o mais perto, 0,7 a 3,0 blocos |
| LUTADOR (a espada de ferro) | sabe | 104 | **81%** (72 a 87) | — | 55% | 8,5 s | 101 das 104 a atordoaram ao menos uma vez; os 20 que sobreviveram a derrubaram 6 a 7 vezes (42 a 52 golpes); os 84 que morreram, 1 vez (a mediana): a imunidade de 8 a 15 s depois da volta deixa a espada "sem efeito" enquanto ela bate |
| ENCAIXOTADO (N5) | sabe | 104 | 42% morreu; **a caixa rompida em 104 de 104** (a mediana 33 s, de 20 a 43 s) | rompida ≥ 50% ✓ | 40% | 8,0 s | dos 60 que não morreram, a brecha não deu acesso ao corpo dele na janela (0 ou 1 golpe) |
| ENCAIXOTADO (N5) | 24 | 104 | 0%; **a caixa nunca rompida** | rompida ≥ 50% ✗ | 0% | 16,9 s | ela chegou a 2 blocos da caixa (a mediana), mas sem o alvo: o jogador fechado não faz barulho e a parede tapa a vista |

**A 2ª calibração, as alavancas** (20/11/2026, 14:45 a 15:10, a chave
`arenas=8,rodadas=10,janela=240,linhas=CORREDOR:alerta=16;CORREDOR:alerta=12;PARADO:saber=48;ENCAIXOTADO:saber=8`: 32 arenas, 10 rodadas,
**320 caçadas, 80 por linha**; os 72 GameTests verdes):

| a linha | as caçadas | morreu (o IC 95%) | o que mais |
|---|---|---|---|
| CORREDOR, alerta 16 (ele só a percebe a 16 blocos) | 80 | **0%** (0 a 5) | o contato em 8 s (a mediana), e ela a 4,1 blocos no mais perto (a mediana 5,6); a fome em 6 no fim de TODAS (anda a 4,3 blocos/s e ainda assim não é alcançado) |
| CORREDOR, alerta 12 | 80 | **0%** (0 a 5) | o mesmo (o mais perto 4,1; a mediana 5,3) |
| PARADO, saber 48 (a região a 48 blocos) | 80 | **100%** (95 a 100) | a mediana até morrer, 18 s: ela acha quem está de pé ao ar livre de qualquer jeito |
| ENCAIXOTADO, saber 8 (a região a 8 blocos) | 80 | 0%; **a caixa nunca rompida** | ela chega a 2 blocos da caixa (a mediana), sem o alvo |

O rastro de uma arena do corredor (alerta 12, a arena 5, a rodada 2, pelo lugar do jogador no CSV): a caçadora atrás dele o tempo todo, a 6 a 10
blocos em cada minuto (as linhas `presa`), a intensidade em 100 e 4 pulsos de Escuridão (ela a ≤ 12), 4 minutos sem um golpe.

- **O tempo presa no campo aberto** (as linhas `presa` das arenas, 1.214 minutos de perseguição): o p95 de 1 s por minuto, a média 0,11, o
  pior 2. É o piso da régua: a pausa do aviso antes do bote conta como "quer andar e não sai do lugar". Os lugares densos se medem contra ele.
- **O que isto diz** (a leitura do agente; o medido vale):
  1. **Ela nasce sabendo onde o jogador está** (o diretor põe o alvo nele; a caça da V4 "começa sabendo onde ele estava agora"): quem não
     reage ao aviso morre sempre, e toda caixa é achada e rompida. Com a região (o `saber`), a caixa fica 100% segura (ela não percebe quem
     está fechado e quieto) e o parado ao ar livre morre igual (a lua o mostra a 16 blocos). **Não existe um `saber` que ponha os dois nas
     metas**: o que decide é a percepção (a V4), não o diretor.
  2. **Quem se afasta nunca é pego no plano, atento ou não, correndo ou andando**: a velocidade da caça (5,0 a 5,8 blocos/s) empata com a
     corrida (5,6), e contra quem anda (4,3, a fome em 6) o ciclo do ataque perde distância: o aviso parado (0,6 a 1,0 s) devolve 2,6 a 4,3
     blocos, o bote (7 a 7,5 blocos/s por 1 a 1,5 s, seguindo o alvo) tira 2,7 a 4,8 e o recobrar (0,5 a 1,0 s) devolve 2,2 a 4,3. É a caça
     (a V4) que decide.
  3. **A luz e o fogo bem usados salvam sempre** (a meta), e **a espada sozinha perde** 4 de 5 vezes: o pedido do dono ("não pode ser
     facilmente eliminada"; "a fraqueza dela vai ser o fogo, calor e a luz do sol") está no medido.

**As noites medidas** (o roteiro `alpha-v5-medida`, 20/11/2026 15:10 a 16:08, o mundo `medida_alpha_v5_1`, a semente 20261003, com a máquina
sozinha; 6 noites inteiras, todas na N3, com o modo de medida e a graça; "criando o mundo: 1"; nenhum ERRO; `python lab/calibra_noite.py noites`):

| a noite (o lugar, o jogador de teste) | os sinais (falsos; o aviso conta) | os vultos (a distância) | a 1ª pista | o nascer (depois das 13.000; a distância; o lugar) | o contato (depois de nascer) | os golpes | o desfecho |
|---|---|---|---|---|---|---|---|
| o ermo, FOGE (`fugir 48`) | 5 (1) | 2 (24 a 36) | 58 s | 272 s; 29,1; o chão mole | 7 s | 1 (3,6) | **sobreviveu**; a fome caiu a 6 (a corrida); ele fugiu 3.426 dos 11.108 tiques, ela a 1,8 a 48 blocos (a média 25) |
| o ermo, PARADO | 5 (3) | 1 (29) | 59 s | 197 s; 42,4; o chão mole | 7 s | 6 (35,4) | **morreu** 17 s depois de nascer; a graça; a noite contou, o degrau 3 → 2 |
| o ermo, BATE (a espada de ferro) | 6 (3) | 2 (29 a 37) | 50 s | 201 s; 39,3; o chão mole | 9 s | 5 (27,5) | ele a atordoou 1 vez; ela voltou 27 s depois e o **matou** (42 s depois de nascer) |
| a avenida da metrópole, FOGE | 7 (1) | 1 (26) | 79 s | 274 s; 31,5; o escuro coberto | **95 s** (os carros e os prédios no caminho) | 7 (23,1) | **sobreviveu** (a cura entre os golpes); 2 pulsos de Escuridão |
| "o escritório" (na verdade, a rua: o comando falhou), PARADO ⚠ | 4 (1) | 1 (28) | 86 s | 194 s; 42,6; o chão mole | 8 s | 4 (20,8) | **morreu** 16 s depois de nascer. ⚠ o `dd decoracao ir escritorio` falhou (sem o índice) e ele ficou na rua da metrópole, a 90 blocos da avenida (a luz do céu 15 nos pés), e a noite começou com a vida que vale em 5 (o dano virtual da avenida: o roteiro agora religa o modo a cada noite); a noite DENTRO foi refeita na plataforma do metrô (o `alpha-v5-presa-b`) |
| o bioma vulcânico (a 141 blocos do centro do vulcão, na encosta, y 114), PARADO | 4 (1) | 2 (42 a 48) | 77 s | 209 s; 45,9; o escuro coberto | 11 s | 7 (36,4) | **morreu** 30 s depois de nascer: **o vulcão não vira refúgio** (a Q13) |
| DENTRO: o depósito de um mercado arruinado (o `alpha-v5-presa-b`, 17:14 a 17:23, o mundo `medida_alpha_v5_3`; a busca da plataforma do metrô não achou nenhuma mobiliada a 8.000 blocos e ele ficou no depósito do lugar de antes; a luz do céu 13 nos pés: o prédio tem aberturas), PARADO | 5 (1) | **0** (2 `sem_lugar`: dentro, não há onde ela apareça à vista a 24 blocos) | 53 s | 167 s; 27,6; o escuro coberto (a N4: a atração por ficar somou 1) | **22 s** | 8 (33,6) | **morreu** 39 s depois de nascer: dentro, ela leva o triplo para chegar e o dobro para matar, mas chega |

- **Dentro, os vultos não acham lugar** (a noite do depósito: 0 vultos, 2 `sem_lugar`): o vulto pede um lugar à vista a 24 a 64 blocos, e
  dentro de um prédio não há; a faixa de 1 a 3 vultos vale para quem passa a noite fora (proposta: o vulto de dentro, ouvido e não visto,
  fica para depois da noite do dono).
- **O horário do diretor, contra as faixas da lista:** os sinais de 4 a 7 por noite (a faixa 4 a 8; depois da morte, a graça pula os sinais
  de verdade: 1 a 3 pulados, e ficam os alarmes falsos); os vultos de 1 a 2 (1 a 3), a 24 a 48 blocos (24 a 64); a 1ª pista de 50 a 86 s
  depois das 13.000 (a N3: 30 a 90); o nascer de 194 a 274 s depois das 13.000 (a N3: 180 a 300), a 29 a 46 blocos (24 a 64), na luz de bloco
  0, no chão mole ou no escuro coberto; o aviso (o som longe, e o Medo em 5 das 6) de 7 a 10 s antes de nascer, e o contato de 7 a 11 s
  depois de nascer ao ar livre: ≥ 14 s entre o aviso e ela a < 16 (o pedido: ≥ 5 s). **Tudo dentro.**
- **A caça no mundo de verdade confirma as arenas:** quem fica parado morre em 16 a 30 s depois de ela nascer, no ermo, na rua e na encosta do
  vulcão; quem foge sobrevive (no ermo, 1 golpe em 4 minutos; na avenida, 7 golpes e a cura entre eles); quem bate a
  derruba uma vez e morre na volta dela (a imunidade).
- **Nada no disco:** `python lab/entidades_no_save.py <save> devilsden_criaturas`: 0 entidades em 18 arquivos `entities/*.mca` (o
  `save-all flush` do fim).

**O tempo presa nos lugares densos** (o `alpha-v5-presa-b`, 20/11/2026 16:57 a 17:15, o mundo `medida_alpha_v5_3`, com a máquina sozinha: os 9
lugares com o índice: o mercado com 10 gôndolas e 11 prateleiras, o escritório de um hangar, o corredor de um hospital, o shopping, a praça
de alimentação, o restaurante de uma loja e o depósito de um mercado; a plataforma do metrô e o galpão mobiliados não existem a 8.000
blocos ("só há 0 prédios": o jogador ficou no lugar de antes, e os 2 repetiram); a caçada forçada e o jogador de teste fugindo
90 s; o modo imortal; e a avenida do `alpha-v5-presa`): **7 minutos de perseguição** amostrados (a linha `presa` sai a cada minuto inteiro de
caça ou procura; em 4 lugares ela passou a janela atordoada, sumida ou chegando, e não fechou o minuto): os segundos presa por minuto
**[2, 0, 3, 0, 0, 3, 2]**: o **p95 3 s** (a meta PROPOSTA, < 1 s: ✗), a média 1,4, o pior 3; **8 saídas de emergência da V4** nesses 7
minutos (2 no mercado, 2 no corredor do hospital, 2 no restaurante, 1 no shopping, 1 na avenida; o contador da V4: 40 tiques presa por
saída). Contra o campo aberto das arenas (o p95 1 s, a média 0,11, 1.214 minutos), os lugares densos prendem ~13 vezes mais na média; a
saída de emergência resolve cada uma em 2 s (ela some na terra e volta a 16 a 24 blocos). O contato, dentro: de 7 a 29 s depois de nascer
(a mediana ~10 s). A amostra é pequena (7 minutos): a proposta à V4 é a navegação entre os móveis (as gôndolas, as mesas), medida de novo
pelo mesmo roteiro com janelas maiores.

⚑ No `alpha-v5-presa` (16:08 a 16:31) o `dd decoracao ir AMBIENTE`
saiu "Unknown or incomplete command" (o comando pede o índice: `dd decoracao ir AMBIENTE INDICE [MOVEL]`), e os 9 lugares mediram o mesmo
campo perto do ponto de nascer (0 a 3 s presa por minuto); só a avenida (pelo `dd ir`) valeu: 2 s presa no 1º minuto e 1 saída de
emergência da V4. O mesmo erro levou a noite do "escritório" do `alpha-v5-medida` para a rua (a nota na tabela das noites). Os roteiros
agora levam o índice 0, e o `alpha-v5-presa-b` refaz os 9 lugares e a noite parada DENTRO (a plataforma do metrô).

**O custo do tique** (o fim do `alpha-v5-presa`, 20/11/2026 16:25 a 16:31, com a máquina sozinha: a avenida da metrópole em (-2715,5;
-4623,9), à meia-noite parada, a regra `criaturasDaNoite` desligada; o servidor integrado, 60 s = 1.200 tiques cada; `python
lab/calibra_noite.py tique`):

| a medida | a média | a mediana | o p95 | o p99 | o pior | contra o sem |
|---|---|---|---|---|---|---|
| sem criatura | 3,45 ms | 3,33 | 4,65 | 5,62 | 11,3 | — |
| 5 caçando o jogador parado (todas na CAÇA, a mais perto a 0,8 bloco: batendo) | 3,67 ms | 3,54 | 4,89 | 6,16 | 16,9 | **+0,22 ms** |
| as 5 e o jogador fugindo (a caça pela cidade, os chunks que ele carrega correndo) | 4,14 ms | 3,73 | 6,32 | 12,3 | 30,0 | **+0,69 ms** |
| sem criatura de novo, no fim (a deriva) | 3,52 ms | 3,42 | 4,59 | 5,63 | 12,9 | +0,07 ms |

As 5 criaturas custam ~0,2 ms por tique paradas e ~0,7 ms na perseguição (com a corrida do jogador junto): ~0,04 a 0,14 ms por criatura, menos
de 1,5% dos 50 ms do tique. O pior tique da perseguição (30 ms) ainda cabe nos 50. O servidor dedicado com vários jogadores fica para a
integração final.

### 8.8 Os parâmetros: antes, depois e por quê

| o parâmetro | antes | depois | por quê (o medido) |
|---|---|---|---|
| `MEDO_CACADA_SEGURA` (o Medo da caçada a < 32 segurado no cliente) | 2 s | **8 s** | o pacote 1 mediu ~1 envio a cada 3 s na caçada (o vento subindo e descendo em degraus de 0,05); com 8 s, a conta dá ~1 a cada 9 s com a intensidade parada (o `DegrausDaNoiteTest`), e as arenas mandaram 15.167 Medos em ~2.170 minutos de caçada (as 832 da 1ª calibração): ~1 a cada 8,6 s por jogador, com o aviso e a queda do vento juntos |
| a tabela dos degraus (`DEGRAUS`) | no código | **no `degraus.csv`, os mesmos valores** | o pedido (4.P2.6): uma linha por degrau, trocável sem compilar a conta; nenhum valor mudou: o CSV das noites e das arenas não pede troca no horário (a seção 8.7: o que sai da meta é a caça, não o horário) |
| o nascer da caçadora (o diretor põe o alvo nele: ela nasce sabendo onde ele está) | sabe | **sabe (fica)** | medido o `saber` 8, 24 e 48 (a região): o parado ao ar livre morre igual (99 a 100%), e a caixa fechada passa a NUNCA ser achada (0 de 104 com o 24; 0 de 80 com o 8); sabendo, a caixa é rompida em 104 de 104 (a meta da caixa, ≥ 50%). Trocar mataria a meta da caixa sem salvar o parado |
| a pista dosada (12 a 24 blocos; 8 a 20 s; 15 a 30 s) | — | **fica** | o corredor não morre por falta de pista: a caçadora fica a 4 a 10 blocos dele por minutos (as linhas `presa` e o `dist_min`), sem alcançá-lo; a pista não muda isso |

**As propostas que não são da V5** (a caça, a V4, a família V-e; o integrador decide, e a arena mede de novo com uma linha de chave):
1. **O bote contra quem foge** (o `MetaDaInvestida`: o AVISO de 12 a 20 tiques parada, o BOTE de 20 a 30 tiques a 7,0 a 7,5 blocos/s, que
   segue o alvo, e o RECOBRAR de 10 a 20 tiques): contra quem anda para longe a 4,3 blocos/s (a fome em 6), o aviso devolve 2,6 a 4,3 blocos,
   o bote tira 2,7 a 4,8 e o recobrar devolve 2,2 a 4,3: a cada volta do ciclo ela PERDE distância, e fica a 4 a 10 blocos dele por minutos
   (o medido: o `dist_min` de 4,4 a 6,7 e as linhas `presa` com ela a 6 a 10 blocos, a intensidade em 100 e os pulsos de Escuridão). A
   proposta: sem o aviso (ou com ele andando) quando o alvo se afasta, ou o recobrar mais curto; a meta do corredor (10 a 25%) se mede de novo
   com `linhas=CORREDOR;CORREDOR:alerta=16`.
2. **A percepção do fechado:** a caixa é binária (sabendo, rompida sempre; sem saber, nunca achada, mesmo com ela a 2 blocos): um sentido
   curto através da parede (o calor do corpo, o cheiro, a ≤ 3 a 4 blocos) daria o meio-termo que o `saber` não dá.
3. **O parado ao ar livre morre sempre** (a lua o mostra a 16 blocos): a meta de 40 a 70% vale para o parado no escuro e coberto, que a arena
   não tem; as noites medidas (o escritório, o vulcão) e a noite do dono dizem se ela se mantém.

### 8.9 A lista do que olhar (a 1ª noite do dono, a Q23)

O roteiro `alpha-v5-dono` cria um mundo novo do zero (`dono_alpha_1`, a semente 20261121), põe o brilho padrão (o terror se julga SEM a visão
noturna), liga o registro do diretor (o CSV `saida/dono_noite/noite.csv`, para comparar o que a noite fez com o que o senhor sentiu) e
ENTREGA o jogo de dia, no ponto de nascer, em sobrevivência, no Normal, com o modo de medida desligado: a criatura fere e mata. Três noites,
~1 h (a 1ª noite cai ~10 min depois de nascer). **Ao fim de cada noite, 3 notas de 1 a 5, por voz:** o MEDO (1 nenhum, 5 muito), o TÉDIO
(1 nenhum, 5 muito) e a FRUSTRAÇÃO (1 nenhuma, 5 muita), e o que o senhor fez (escondeu, correu, lutou, construiu, acendeu fogo).

⚑ **A noite do jogo não é o degrau do diretor** (o conserto da revisão independente, 21/11/2026; a seção 6.3). O degrau da noite (o "N" abaixo)
é o degrau do jogador (começa em 1 e sobe 1 por noite que conta) **mais 1 por noite seguida em que ele FICA** (a atração por ficar, o teto
+2) **e mais 1 no Difícil**. Ficar é começar a noite a ≤ 64 blocos da âncora, o lugar onde ele estava quando começou a 1ª noite ali; a noite
que começa longe dela (mudar) zera a atração e põe a âncora no lugar novo. A sessão é no Normal, mas a atração entra, e as 3 primeiras
noites têm 4 caminhos: **se o senhor ficar nas duas, a 2ª noite é a N3 e a 3ª é a N5** (e a 4ª, a N6); se mudar nas duas, a 2ª é a N2 e a
3ª a N3; se mudar na 2ª e ficar na 3ª, a 2ª é a N2 e a 3ª a N4; **se ficar na 2ª e mudar na 3ª, a 2ª é a N3 e a 3ª também a N3** (mudar
zera a atração; fica o degrau do jogador, que já é 3). **A morte** (a regra desde a V5-AA-04): se foi ELA (o golpe dela, ou a
morte com uma caçadora na caça atrás do senhor a menos de 16 blocos: a queda na fuga), as criaturas que caçavam o senhor se enterram, daí
até o amanhecer só sinais (a graça) e a noite seguinte vem um degrau abaixo (nunca abaixo de 2); nas outras mortes de noite, longe dela (a
queda, a fome, o fogo do senhor), não há graça: a caçada segue e o degrau não desce (se a noite contou, ainda sobe). Em toda morte a sequência zera, e a noite da
morte não sai como sobrevivida. A noite com menos de 90% de presença não sobe o degrau. O CSV mostra o degrau e a noite de verdade de cada
noite (a linha "abre a noite ...: degrau N (o do jogador D, ficou F); a noite K do jogador"). **O que conta as noites de verdade e o que conta
o degrau:** a silenciosa (a Q26, "nunca nas 2 primeiras noites") já conta as noites de verdade (a noite do calendário do jogador, desde a
V5-AA-01): ela nunca vem na 1ª nem na 2ª noite, nem para quem fica. A revelação e a caçada de ensino da 1ª noite (a Q21), a noite pesada
"desde a 4ª" (a Q24) e o roer "da 2ª noite" (a Q17) contam pelo degrau; se essas também devem contar as noites de verdade é a pergunta Q47 ao
senhor.

| a noite | o que deve acontecer (o plano; o medido no pacote 1 e aqui) | o que olhar |
|---|---|---|
| antes da 1ª | o kit ao entrar: 4 tochas e 2 pães; ~1 min antes de escurecer, um som longe (o chamado: a hora de voltar) | o kit apareceu? o chamado se ouve e se entende como aviso? |
| a 1ª (N1, a encenada) | o título "Noite 1"; **a revelação** no crepúsculo: ela sai do chão a 32 a 48 blocos (⚑ de 24 a 64 no alargar, a 7ª onda), contra o céu vermelho, olha e rasteja para o escuro, sem caçar; 1 a 2 vultos (aparece à vista e sai andando: nunca some na frente do senhor); 4 a 8 sinais (a porta que range, o vidro, o metal, um som longe), no máximo 1 alarme falso a cada 2 a 3 min; **a caçada de ensino** entre 3 e 6 min de noite: o som longe 5 a 12 s antes (e o vento cai em ~80% das vezes), ela vem, bate de 2 a 3, e vai embora quando o senhor quebra a vista dela (≥ 4 s a ≥ 12 blocos) ou 15 a 25 s depois de chegar a menos de 16 blocos do senhor (⚑ a 7ª onda, 22/11/2026; sem chegar, ela se enterra até ~1 min depois de sair da terra, o teto de segurança); ao amanhecer, "Noite 1 sobrevivida — recorde: 1" | deu medo sem matar? (⚑ desde 26/11/2026, no escuro sem luz nenhuma o ensino mata de susto: a seção 9) o aviso chegou antes dela? ela sumiu alguma vez na frente do senhor (defeito)? ficou presa em algum canto (defeito)? |
| a 2ª: a **N2** se o senhor mudou de lugar; a **N3** se ficou (a ≤ 64 blocos de onde estava quando a 1ª começou) | na N2, em ~70% das noites, uma caçada de verdade, 4 a 6 min depois de escurecer; na **N3, a caçada em 100% das noites, 3 a 5 min depois de escurecer**; nas duas, a silenciosa (a que não faz som até chegar perto) ainda não vem: ela nunca vem nas 2 primeiras noites de verdade. A caçada não para até o senhor se esconder dela, atordoá-la, ou o dia chegar; ela ouve correr a 24 blocos e andar a 12 (agachado, nada); com a tocha na mão ela o vê a 48 a 64 blocos, no escuro só a 8; a até 3 blocos ela o sente mesmo através da parede (o faro); quem foge já não escapa sempre (o aviso andando atrás dele, a V4-p1: a seção 5); a tocha de frente para ela a faz recuar e dar a volta (o flanco); o fogo aos pés dela a derruba por 45 a 120 s; a espada a derruba por 4 a 8 s, e ela volta mudada (a crosta, o toco); a porta posta ela abre em 6 a 10 s, o vidro em 1 a 2, o pedregulho em 15 a 30; a fogueira com lenha a segura a 4 a 6 blocos | o senhor entendeu sozinho a luz e o fogo? a caçada cansou (tédio) ou apertou (medo)? morrer pareceu justo? |
| a 3ª: a **N3** se mudou de lugar nas duas, ou se ficou na 2ª e mudou na 3ª (mudar zera a atração); a **N4** se mudou na 2ª e ficou na 3ª; a **N5** se ficou nas duas | na N3, uma caçada por noite, 3 a 5 min depois de escurecer; na **N4, a caçada 2,5 a 5 min depois de escurecer e, em 1 de 5 dessas noites, a noite pesada** (abaixo); na **N5, a caçada 2,5 a 5 min depois de escurecer, mais a espreitadora** (a que ronda fora da vista e dá a volta, 1 a 3 min depois de escurecer) **e, em 1 de 5 dessas noites, a noite pesada**: o presságio (o vento morre no pôr do sol), 2 caçadoras e o roer 30% mais rápido. Da 3ª noite de verdade em diante, **a silenciosa pode vir** (~8% das criaturas). Morto de noite, o que caiu dura até o dia; a noite seguinte só vem um degrau abaixo se foi ELA | ela ainda assusta na 3ª vez? a escalada da 1ª à 3ª pareceu justa ou depressa demais? as criaturas pareceram diferentes umas das outras? o FPS caiu com ela perto? |
| no Difícil (não é o da sessão) | tudo um degrau à frente: **a 1ª noite já é a N2, sem a revelação e sem a caçada de ensino**, com a caçada de verdade em ~70% e a criatura que já rói e abre a porta posta | — |

Depois das 3 noites: `python lab/calibra_noite.py noites <run/saida>` lê o CSV do senhor; as notas e o CSV, lado a lado, dizem o que trocar
no `degraus.csv` e nos números da caça (a V4).

### 8.10 O que cada prova prova (e o que não prova)

| a prova | prova | não prova |
|---|---|---|
| o JUnit (`DegrausDaNoiteTest`, `MilNoitesTest`) | o arquivo dos degraus carrega e a escalada da 1.2 do plano está nele; o arquivo quebrado não sobe; o Medo da caçada perto manda ~1 vez a cada 9 s; as 1.000 noites por degrau dentro das faixas (o pacote 1) | nada do mundo: o lugar de nascer, a caça, o medo |
| o jogador sintético (as arenas) | a morte por caçada de cada política, com o intervalo de 95%, num campo aberto e plano à meia-noite (a penumbra da lua), com a caçadora e o diretor de verdade; o efeito de cada alavanca (o `saber`, o `alerta`) com tudo o mais igual | o terreno e as estruturas (o escuro coberto, o caminho entre os prédios, o chão mole), o aviso antes do nascer (a arena põe a criatura direto), o jogador de verdade (as políticas são cruas: o corredor sabe onde ela está até 24 blocos e corre em círculo; ninguém se esconde, acende fogueira, constrói ou pula) |
| as noites medidas (o roteiro) | o horário do diretor no mundo de verdade (os sinais, os vultos, as distâncias e a luz do nascer, a 1ª pista, o aviso antes do contato), o modo de medida e a graça numa noite inteira, a caça pelo terreno e pela cidade contra o jogador de teste (o que foge e o que bate), o vulcão como refúgio (a Q13) | a morte por caçada (uma noite por lugar é uma amostra só), o medo (o jogador de teste não sente) |
| o tempo presa e o custo do tique | quanto a caçadora fica presa por minuto de perseguição nos 10 lugares mais densos, e o que 5 criaturas custam ao tique do servidor numa metrópole de noite | o servidor dedicado com vários jogadores (a integração final), o FPS do cliente (a V1 e a G) |
| a 1ª noite do dono (a Q23) | o medo, o tédio e a frustração de verdade, e se a escalada das 3 primeiras noites faz sentido | — (é ela que decide os números) |

### 8.11 O que ainda não está aqui

- **As alavancas medidas e não aplicadas:** o `saber` (a criatura nascer só com a região) e as que são da caça (a V4: a escuta da corrida, a
  visão na penumbra, a velocidade); a seção 8.8 diz o medido e a proposta. Nenhuma muda sem a noite do dono (a Q23) e o integrador.
- **O empurrão do golpe e o desgaste da armadura × 3 no modo de medida** (o golpe virtual não chega ao `hurt`): o jogador de teste não é
  empurrado; as noites medidas não gastam a armadura (nenhuma das 6 usa armadura).
- **O jogador sintético no mundo de verdade** (o terreno, a cidade, o escuro coberto): as arenas são planas e abertas; o terreno fica com as
  noites medidas e com o dono.
- **O servidor dedicado** com vários jogadores (o grupo, o custo do diretor por jogador): na integração final (o pedido comum, 3.0 item 12).
- **O tempo presa com a amostra curta** (7 minutos em 8 lugares: a janela de 90 s fecha 1 minuto por lugar, e em 3 nenhum) e **a
  plataforma do metrô e o galpão** (não existem mobiliados a 8.000 blocos da semente 20261003): o mesmo roteiro com janelas de 3 a 5 min e
  outra semente.
- **O vulto de dentro:** a noite dentro de um prédio fica sem vultos (não há lugar à vista); a proposta (o vulto ouvido e não visto) espera
  a noite do dono.

## 9. O susto que mata no escuro (a J3, 26/11/2026)

O pedido do dono, de 22/11/2026 ([[../design/04-ajustes-da-alpha]], "O susto que mata no escuro"): "Caso o cara fique no escuro ou andando
durante a noite sem iluminação nenhuma e tiver uma criatura por perto, ela nem ataque ele. Ela deu um jump scare, ou seja, assusta o jogador,
e aí ele morra". A decisão dele, às ~19:05: **"o susto que mata vale desde a 1ª noite"**. O pedido da frente:
`docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/J3.md`; a lista: `.../ajustes-22-11/lista-j3.md`; o escopo: a seção G3 do
`.../ajustes-22-11/escopo.md`. Tudo além das palavras do dono é o PADRÃO do integrador (o `04-ajustes-da-alpha.md`, "J3, o susto") ou
PROPOSTA do agente, cada número uma constante do `ParametrosDoSusto`.

### 9.1 Onde mora cada peça

| a peça | o arquivo (em `mods/criaturas/src/`) |
|---|---|
| o escuro: a luz de BLOCO nos olhos ≤ 3 e nada que acende nas duas mãos (a emissão ≥ 8 do facho) | `main/.../percepcao/Percepcao.java` (`semLuz`, `luzDeBlocoNosOlhos`) |
| a permissão do diretor (o campo `susto` do contexto, escrito no nascer pelo papel) | `main/.../noite/ContextoDaNoite.java` (`assusta`, `podeAssustar`) |
| os números (contas puras) e a regra de jogo `sustoNoEscuro` | `main/.../noite/ParametrosDoSusto.java` e `main/.../noite/RegraDoSusto.java` |
| a meta: o aviso do susto, o bote ao rosto, o susto e a morte | `main/.../goals/caca/MetaDoSusto.java`, na prioridade 3 do `MetasDaCaca` |
| a cena pela semente (o lado, os tempos, o tremor, as variantes do som) | `main/.../goals/caca/CenaDoSusto.java` (conta pura, a mesma nos dois lados) |
| o pacote só à vítima (o AVISO, a CENA, o FIM) | `main/.../goals/caca/RedeDoSusto.java` (o canal `devilsden_criaturas:susto`) |
| o silêncio antes (o Medo 1,0) e a linha do registro | `main/.../noite/DiretorDaNoite.java` (`silencioDoSusto`, `doSusto`) e o `MenteDaNoite.medoDoSusto` |
| o tipo de dano e as tags | `main/.../noite/DanoDaCriatura.java` (`SUSTO`), `main/resources/data/devilsden_criaturas/damage_type/susto.json`, `main/resources/data/minecraft/tags/damage_type/bypasses_*.json` |
| o evento 108 e a animação | `main/.../entidade/EventosDaCriatura.java` (`SUSTO`); o `acoes/grito.json` (o gatilho `evento:108`, também no `lab/criaturas/acoes.py`); a marca `DE_PE` |
| a cena na tela (a câmera, a 1ª pessoa, a vinheta, o clarão, o tremor) | `client/.../client/SustoNaTela.java` (registrada no `DevilsDenCriaturasClient`) |
| só ela se acende (e fica preta) | `client/.../client/CamadaDoSusto.java` (a pele emissiva na cor dela, com e sem o shader); o botão desligado no `client/.../client/DesenhistaDaCriatura.java` (o `getBlockLightLevel`) |
| o som: a respiração no ouvido, o impacto e o chiado (só a vítima); a voz dela no 108 (todos) | `client/.../client/som/SonsDoSusto.java`; o caso do 108 no `client/.../client/som/TocadorDaCriatura.java` |
| o impacto grave e o chiado feitos por código (4 variantes de cada) | `lab/sons_da_criatura.py` (a origem `codigo`, o `gerar`); `lab/criaturas/sons_da_criatura.json` (as fontes `gi1` a `gc4`, os cortes `si1` a `sc4`, os eventos `susto.impacto` e `susto.chiado`) |
| os testes sem o jogo | `test/.../SustoTest.java` |
| os GameTests (cada um num lote só dele) | `mods/dev/.../gametest/GameTestsSusto.java`; a chave `susto` das arenas no `GameTestsV5Calibracao` |
| a rodada no cliente | `mods/dev/roteiros/j3-susto.txt` |

### 9.2 A regra: o escuro, o perto, a permissão e a chave

- **O escuro** (a D1 (a)): a luz de BLOCO nos olhos ≤ 3 (o `getBrightness(LightLayer.BLOCK)` do bloco dos olhos) e nada que acende nas duas
  mãos: o que afasta no facho (a tocha 14, a lanterna 15, a tocha das almas 10; a tocha de redstone, 7, não). O céu da noite e a lua não
  contam: a céu aberto à meia-noite, sem tocha, é o escuro (a VISÃO dela vê a penumbra de 4, a do céu; o susto, só a de bloco). A tocha posta
  a até 10 blocos protege (a luz 14 cai 1 por bloco). A tocha que a J4 apaga tem luz 0: as duas regras concordam sem código a mais (a D9 (a)).
- **O perto** (a D2 (a)): onde a investida abriria o aviso ou daria o golpe: vendo-o; de 3 a 7 blocos (e encostada: no escuro, o golpe
  também vira o susto), até 5 contra quem foge; com a linha do golpe (a parede, a porta fechada e o vidro a cortam); fora da fogueira acesa
  (o alvo no raio, a reta pelo raio, ela no raio); a que espreita, vista a mais de 6, e a paciente, vista a menos de 10, não abrem (como na
  investida; a presença estourada abre). ⚑ A revisão independente (28/11/2026): o alcance tem a folga de 0,6 bloco
  (`ParametrosDoSusto.FOLGA_DO_ABRIR`, PROPOSTA: 7,6; 5,6 contra quem foge; 9,6 com a presença estourada, o forçado da investida), e o
  "vendo-o" vale pela percepção guardada OU pela de agora (`Percepcao.ve`). O motivo: a investida tica a cada tique, o `GoalSelector` só
  troca de meta nos tiques pares e a percepção roda a cada 4 tiques, depois das metas; sem os dois, a investida chegava ao alcance (ou ao
  "vendo-o") num tique ímpar e avisava (o giro, o evento 102: o alarme que todos ouvem) um tique antes de o susto abrir.
- **A permissão** (a D3, a decisão do dono): o campo `susto` do `ContextoDaNoite`, escrito no nascer pelo papel. As encenadas (o vulto e a
  revelação) nunca; a caçadora, a espreitadora e o ENSINO sim, desde a 1ª noite. A criatura sem diretor (o `/summon`, os GameTests da V4)
  fica com a noite comum: assusta. Quem está na graça não é vítima.
- **Sempre que as condições batem** (a D4 (a)); **igual em todas as dificuldades** (a D7 (a): o tipo de dano não escala; o Pacífico não tem
  criatura).
- **A regra de jogo** `/gamerule sustoNoEscuro` (a D8 (a)), ligada no jogo; desligada, a caçada de antes. ⚑ PROPOSTA do agente: no
  servidor dos GameTests (a propriedade `-Dfabric-api.gametest` do `:dev:runGametest`) ela NASCE DESLIGADA: os GameTests de antes (a V0, a
  V4, a V5, a V6) rodam no mundo plano à meia-noite, que é o escuro do susto, e mediriam o susto em vez da caçada que provam. Os
  `GameTestsSusto` a ligam no `@BeforeBatch` do lote deles e a desligam no `@AfterBatch` (que o jogo roda também quando o teste falha ou
  estoura o tempo); as arenas a põem pela chave `susto` (o padrão, ligada). No `/test runall` do cliente (o mundo Devils Den, sem a
  propriedade), ela vem ligada: quem roda os GameTests de antes ali põe `/gamerule sustoNoEscuro false` antes (os 5 roteiros que o fazem já
  a põem: a 9.7). A lição: [[../aprendizados/comportamento-novo-nasce-desligado-no-gametest]].

### 9.3 A meta (a `MetaDoSusto`, a prioridade 3)

| o passo | o tempo | o que acontece | o que salva |
|---|---|---|---|
| o AVISO | 12 a 20 tiques (a cena) | ela para (ou anda atrás de quem foge, na velocidade da caça) e olha para ele; o pacote AVISO vai só a ele (a respiração dela no ouvido); o diretor manda o Medo 1,0 (o vento morre de vez), segurado até o fim da cena | a luz na mão ou nos olhos; a linha do golpe cortada (a porta fechada); a fogueira; o atordoar (o golpe, o fogo): a meta para, o FIM vai a ele, e a investida volta |
| o BOTE AO ROSTO | até 30 tiques | em linha reta, sem teleporte, na velocidade do bote do genoma (7,0 a 7,5 blocos/s; a navegação parada a cada tique, como no bote da investida), até ~1,2 bloco dele (de centro a centro, no chão): na FRENTE (e DO ALTO), para o ponto diante do rosto dele; nos outros lados, direto a ele | o mesmo do aviso (PROPOSTA: a luz salva também no bote); sem chegar ao rosto nem ao alcance do golpe (2,2, com a linha), o RECOBRAR |
| o SUSTO | 8 a 14 tiques (a cena) | o evento 108; a marca `DE_PE` (só se a caixa de pé cabe ali: no vão de 1 bloco ela segue rastejando; DE BAIXO, na metade); de frente, no rosto dele (se ele andou, ela volta ao rosto); o pacote CENA só a ele | só o fogo nela (a fuga: a fase muda, a meta para, o FIM vai a ele). A pancada fere e não a atordoa (o `Caca.noSusto` no `pedirAtordoado`), o abrigo não interrompe (o `isInterruptable` falso no susto), e o alvo fica nele; o enterrar e a regra desligada também param (a revisão, 28/11/2026) |
| a MORTE | no fim do susto | o dano `devilsden_criaturas:susto` com ela como a fonte: a vida cheia, mais a absorção, mais 1 (PROPOSTA: finito) | o totem da imortalidade (o tipo não tem o `bypasses_invulnerability`); no modo de medida, a morte é virtual. Sem a morte de verdade, o RECOBRAR |
| o RECOBRAR | 10 a 20 tiques | depois do bote que não chegou e do susto que não matou: o FIM vai a ele; ela só segue, na velocidade da caça, sem evento, sem aviso e sem golpe (a meta segura o andar e o olhar: a investida não entra). No fim, a meta acaba sem outro recobrar, e o susto reabre no mesmo tique do `GoalSelector` se as condições batem (a meta vem antes da investida na lista). A revisão independente (28/11/2026): antes, a meta parava, e a investida avisava (o 102), dava o bote e golpeava no escuro nesse tempo | a luz, a linha cortada, a fogueira, a fase e o abrigo param a meta: a investida volta, e nenhum susto novo dela até o fim do recobrar |

O lado da cena sai da semente (a FRENTE 40%, as COSTAS 33%, DE BAIXO 27%); a FRENTE pedida com ela atrás dele (a mais de 100° do olhar)
vira as COSTAS. ⚑ O DO ALTO (a que escala) saiu do sorteio na 3ª rodada (28/11/2026): a câmera inclinada para cima, sem ela lá em cima,
olhava por cima dela; ela no teto, caindo no rosto dele, fica para depois. A linha `[noite] susto_aviso`, `susto`, `susto_morte` ou `susto_escapou` (com o porquê) vai ao log a cada
passo, com a luz de bloco nos olhos, o que está em cada mão e a emissão, a distância, o lado e os tempos. A meta interrompida por outra (o
abrigo, nas prioridades 1 e 2) também manda o FIM; no susto, nada a interrompe.

### 9.4 A morte, a graça e o modo de medida

- **O tipo de dano** `devilsden_criaturas:susto` (o `damage_type/susto.json`: sem a escala da dificuldade, sem a exaustão) e as tags do jogo
  `bypasses_armor`, `_shield`, `_effects`, `_resistance`, `_enchantments` e `_cooldown`: a armadura (e o desgaste dela), o escudo erguido, a
  Resistência (até a V), a Proteção e o intervalo do golpe não seguram (o `LivingEntity.hurt` e o `getDamageAfter*Absorb` do 1.20.1).
- **A mensagem** nas 3 chaves de hoje (a simples, a `.player` e a `.item`): "%1$s morreu de medo no escuro." (en_us: "%1$s was scared to
  death in the dark.").
- **A graça:** a criatura é a fonte, então a morte é "ela o pegou" pelo caminho de hoje (o `MorteNaNoite.depois` lê o `getEntity`, e o
  `DiretorDaNoite.morteDeNoite` chama o `pego`): as dele se enterram, até o dia só sinais, a noite seguinte um degrau abaixo, e o que cai
  dura até o dia. No máximo um susto por noite para cada jogador: a morte dá a graça (no modo de medida imortal, a caçada segue).
- **O modo de medida** conta a morte virtual: o `ModoDeMedida.depoisDaArmadura` agora respeita as tags de dano como o jogo (antes, a
  Resistência V zerava o dano virtual de qualquer fonte), e o dano do susto leva a vida que vale a 0. ⚑ O susto não é golpe (a revisão
  independente, 28/11/2026): a linha `susto_virtual` (e não `golpe_virtual`), a conta `sustos` à parte (a coluna `sustos`, no fim do
  `cacadas.csv` das arenas; os `golpes` e o `dano` ficam só dos golpes), a causa "o susto" na `morte_virtual`, e o `susto_morte` diz "a
  morte virtual (o modo de medida)". Sem a morte de verdade, o RECOBRAR (o FIM desfaz a cena do cliente); no modo imortal, o susto volta
  depois dele: o laço de ~1,6 a 3 s da perseguição que não acaba, agora sem o golpe da investida no meio.

### 9.5 A rede e a cena no cliente (a D5 (a): no mundo, sem imagem 2D)

O pacote `devilsden_criaturas:susto` vai SÓ à vítima (o molde do `Medo` do núcleo): o tipo (AVISO, CENA, FIM), a criatura (o id da
entidade), a semente da cena, o lado no mundo e os tiques. Os outros jogadores veem a criatura de pé no rosto dele e ouvem a voz dela (o
evento 108). No cliente da vítima, a `SustoNaTela`:

- **a câmera** é puxada para o rosto dela em 2 a 4 tiques (~0,15 s, a saída suave), pelo giro e pela inclinação do jogador a cada quadro
  (o `WorldRenderEvents.START`: vale do quadro seguinte). A mira é a CABEÇA QUE SE VÊ, onde a ação a puser: o meio dos cubos da cabeça e
  da mandíbula da árvore dela, pelas mesmas contas do desenho (o giro do corpo, o `scale(-1, -1, 1)`, a escala, o translate de 1,501 e cada
  osso pelo `ModelPart.visit`), com a pose do quadro desenhado por último (`SustoNaTela.cabeca`; sem a árvore, a frente do corpo a 0,7 da
  caixa de quem rasteja). As rodadas: mirada nos olhos da caixa (a 1ª, 27/11/2026), a câmera passava por cima dela, porque a caixa de pé da
  marca `DE_PE` fica acima do que se vê (a ação do 108 é o grito, sobre o rastejar); mirada na frente do corpo (a 3ª), o pico mostrava as
  costas e os espinhos, e não a cara (a ressalva do integrador, 28/11/2026). DE BAIXO começa 10 a 20 graus mais para baixo e acaba no rosto; a 1ª pessoa é forçada (e devolvida no fim); a tela aberta (o inventário, o chat) fecha; os passos param (a entrada
  parada; a de antes volta no fim). ⚑ A revisão independente (28/11/2026): a tela de contêiner (o móvel do loot, o inventário) fecha pelo
  jogo (o `closeContainer`, com o pacote ao servidor); **o mouse não gira a câmera** na cena (o `MouseDoSustoMixin`, no
  `MouseHandler.turnPlayer`: a cena escreve a mira depois do `Camera.setup` e do giro do mouse, e cada quadro mostrava a mira anterior somada
  ao mouse deste, um tremor mesmo com a escala dos efeitos em 0); e **a guarda da mira** (PROPOSTA, `ParametrosDoSusto.mira`): o bote para a
  1,2 bloco dele qualquer que seja a escala, e numa gigante (até 1,40), com a cabeça pendurada ou o tronco quebrado para a frente, a cabeça
  fica debaixo do olho ou passa dele (o giro, a conta de um vetor quase nulo, rodava a imagem); então a cabeça conta pelo menos 0,35 bloco à
  frente do olho, no rumo dela (do olho ao meio do corpo), e a inclinação para em 75°. A medida de cada cena (a cabeça à frente do olho, de
  quanto a quanto, e os quadros com a guarda) vai ao log, a linha `[susto] a mira`. E, no servidor, o bote para a 1,2 bloco × a escala dela
  acima de 1 (PROPOSTA; a 6ª rodada: a gigante de cabeça pendurada, a 1,2, punha o olho dele dentro dela);
- **só ela se acende** no desenho, e fica PRETA: a `CamadaDoSusto` põe a pele dela de novo por cima, EMISSIVA (o `RenderType.eyes`, que o
  Iris desenha como emissivo), NA COR DA PRÓPRIA PELE (a base cinza × a tinta quase preta × 1,5, PROPOSTA): a forma se lê no escuro e a pele
  fica escura. Com um pacote de shader em uso (a API pública do Iris, por reflexão: o mod não depende do Iris), a cor vai compensada (R ×
  0,74, G × 1,08, B × 1,37): o Devils Den Shaders esquenta o emissivo (a 4ª rodada, 28/11/2026: a mesma cor saía R57 G54 B52 no Mínimo e R77
  G50 B38 no Ultra, a luma igual), e a compensação a deixa o mesmo carvão neutro nos 3 degraus. Sobe em 1 tique, ou em 8 com o "ocultar os clarões" (`hideLightningFlash`), e cai no fim.
  A luz de bloco do desenho (`DesenhistaDaCriatura.getBlockLightLevel`, `ParametrosDoSusto.LUZ_NO_DESENHO`) fica como botão, desligada (0).
  Nada se acende no mundo, e os outros a veem como sempre. ⚑ As rodadas de 27 e 28/11/2026: só a luz de bloco (11), ela lia pálida no
  Mínimo e ficava uma silhueta preta no Baixo e no Ultra (o shader não acende a luz de bloco do desenho); o emissivo cinza neutro (0,32) e a
  luz 7 a deixavam cinza médio no Mínimo e marrom avermelhado no Ultra, e a lore diz que elas são pretas (a ressalva do integrador);
- **o tremor** da câmera (1,5 a 3 graus, crescendo no susto) × a escala dos efeitos de distorção do jogo (`screenEffectScale`: 0 desliga).
  ⚑ PROPOSTA: o pedido (a J3, item 9) dizia o tremor "pelo HUD"; a câmera treme o mundo, e o HUD fica parado;
- **o clarão** curto (3 tiques, 18% de um tom pálido), só sem o "ocultar os clarões";
- **a vinheta** fecha no preto pelas bordas (12 faixas, do começo dela, uma fração do susto, ao fim do susto), pelo HUD
  (`HudRenderCallback`); o preto inteiro no fim;
- **o fim:** o FIM do servidor (só o da criatura da cena: o FIM de outra não a desfaz nem cala a respiração desta; o AVISO de outra,
  com uma cena correndo, não toca por cima: a revisão, 28/11/2026), ela fora da caça no cliente (o fogo), a tela de morte (o preto se desfaz atrás dela em 1 s: ela ainda está
  ali, até se enterrar), nenhuma morte em 30 tiques depois do susto (o modo de medida, o totem) ou o teto de 80 tiques: a vinheta se desfaz,
  a câmera e os passos voltam. Sair do mundo no meio da cena também devolve a câmera (o tipo de antes). O F1 esconde a vinheta e o clarão
  (são do HUD); a câmera, a luz nela e o som ficam.

### 9.6 O som (sem copiar nenhum jogo)

- **A respiração** dela no aviso, no ouvido da vítima: o `voz.respiracao` perto, no tom da voz do genoma e do subconjunto dela. Os sons
  "no ouvido" (a respiração, o impacto e o chiado) tocam na posição de quem ouve, seguida a cada tique, sem atenuação (a revisão,
  28/11/2026: no `relative` em (0, 0, 0), a legenda do jogo apontava a seta para a origem do mundo).
- **A voz** no 108, com posição, para todos: o grito, ou o alarme (o da família ou o só dela), pela vez dela (o `TocadorDaCriatura`).
- **Por baixo, só no ouvido da vítima:** o IMPACTO grave (um seno que cai de ~92-128 Hz a ~41-56 Hz, o corpo com saturação e o estalo de
  ruído do ataque; de 1,15 a 1,33 s) e o CHIADO (ruído de 1,5 a 9 kHz que sobe em 0,2 a 0,3 s e se desfaz, com o tremor da amplitude; de
  0,75 a 0,95 s), feitos por código no lab: o ruído e o baque, nunca a voz (a lição [[../aprendizados/o-som-organico-nao-sai-do-codigo]]).
  4 variantes de cada (as sementes 6201 a 6204 e 6211 a 6214), a variante e o tom pela semente da cena. A origem `codigo` da lista
  (`publica`: o portão da Q15 segue aberto); os créditos no `creditos.txt`. Os .ogg de antes saem bit a bit iguais.

### 9.7 O que mudou do que valia

- **"A 1ª noite ensina e nunca mata"** (a seção 6.5) mudou pela decisão do dono: a trava vale para os GOLPES do ensino; no escuro, sem luz
  nenhuma, o ensino dá o susto, e o susto mata. Com a tocha na mão, o ensino é o de antes.
- **"Nenhum susto de tela"** (o `plano.md` 5.4 e o `pedidos/V5.md`, item 8) era padrão do agente (a antiga Q21), listado no pedido da V5 por
  engano como regra do dono; o pedido de 22/11/2026 o troca (as duas linhas corrigidas, com a fonte).
- **"O escuro esconde quem fica quieto e agachado"** (a Q18 e a Q19; a 5.2) passa a valer só contra a que procura depois de perdê-lo: com a
  Q51 (a), "ela nasce sabendo onde você está", quem passa a caçada no escuro é achado (o faro a ≤ 3 blocos) e morre no 1º contato.
- **Atordoá-la no escuro** só dá nos 0,6 a 1,0 s do aviso (e no bote). Sem luz, lutar vira morrer.
- **Os roteiros de antes:** no cliente a regra nasce ligada, e todo roteiro de noite com o jogador sem luz na mão (o `clear @s`) e no
  escuro muda de resultado: com o modo de medida, a morte (virtual) vem no 1º contato; no imortal, o susto se repete a cada ~1,6 a 3 s, com a
  câmera puxada e a vinheta (as fotos, o FPS e o custo do tique mudam). Os 19 que comparam com medidas de antes ganharam, logo depois do
  `mundo`, a linha `comando gamerule sustoNoEscuro false` (a única mudança neles, autorizada pelo integrador, 28/11/2026): os 5 que rodam os
  GameTests de antes pelo `/test` (o `alpha-aa-v4p2e`, o `alpha-aa-v4p2i`, o `alpha-aa-v6c`, o `alpha-aa-v6d` e o `alpha-v4p2`); os do modo
  imortal (o `alpha-aa-tique`, o `alpha-aa1b-fps`, o `alpha-v5-presa` e o `alpha-v5-presa-b`); as noites medidas (o `alpha-aa-noites`, o
  `alpha-aa-noites-b`, os 6 `alpha-aa1b-n-*` e o `alpha-v5-medida`); e o `alpha-v4p1`, que só mudaria depois da linha 36, quando a mão
  esvazia. O `alpha-v5` e o `alpha-aa-dia` não mudam: o kit põe as 4 tochas na mão, e eles não a limpam. Para medir o jogo de hoje (com o
  susto), um roteiro novo, sem a linha.

### 9.8 Os contratos

| com | o que |
|---|---|
| a J4 (as tochas que apagam, a cena no fogo) | o susto lê a luz do MOMENTO (a de bloco nos olhos e a da mão): a tocha que a J4 apaga deixa o lugar escuro (luz 0), e a queimada não vai à mão. O `ParametrosDaNoite`, o `LugarDeNascer`, o `Encenacao` e a pasta `goals/abrigo/` são da J4; o susto só chama o `Fogueiras.definirLenha` nos GameTests. As duas se medem juntas nas arenas da V5-p2 depois da junção |
| a V4 (a caça e o abrigo) | a meta do susto lê o `Caca` (a vista, quem foge, a presença, o jeito, a fogueira, a navegação parada); a investida não muda. As metas do abrigo (1 e 2) passam na frente: a interrompida manda o FIM |
| a V5 (o diretor) | o `ContextoDaNoite.podeAssustar` (o campo escrito no nascer), o `DiretorDaNoite.silencioDoSusto` (só o diretor escreve o Medo) e o `doSusto` (o registro); a graça pelo caminho de hoje |
| a V3 (as ações) | o evento 108 dispara o grito (o `evento:108` no `grito.json` e no gerador); a marca `DE_PE` dispara o de pé |
| a V6 (o som) | o caso do 108 no `TocadorDaCriatura`; os 2 sons novos no `CatalogoDosSons` (`SUSTO_IMPACTO`, `SUSTO_CHIADO`, só a camada perto) e na lista do lab |
| a S2 (o vento) | o Medo 1,0 do silêncio: o vento morre de vez; a graça manda o 0 |
| o dev | os `GameTestsSusto` (a família Dev-gt-susto), a chave `susto` das arenas, o roteiro `j3-susto` |

### 9.9 Como rodar

- **Os testes sem o jogo:** `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.SustoTest` (o escuro de 0 a 15 com as mãos de 0 a
  15, a permissão por papel e por noite, a cena em 10.000 sementes nas duas criaturas, a cor do emissivo, o silêncio na conta da mente, a
  guarda da mira e as gigantes).
- **Os GameTests:** os 17 da `GameTestsSusto` no trem (`gradlew.bat :dev:runGametest`), os lotes `j3_*` (com a revisão de 28/11/2026: o
  bote que não chega, a chegada no escuro e a fogueira pela reta; a luz 4 com o controle).
- **No jogo:** `bash maquina_sozinha.sh J3 bash som_wav.sh <BD> bash rodada_em.sh <worktree> <BD> -Pdevilsden.render=iris j3-susto` (os
  quadros de cada cena com a interface, em `saida/j3_*/quadros`, e o WAV, em `saida/j3_*/som.wav`).
- **As arenas** com o susto: `DEVILSDEN_CALIBRACAO=...,susto=1` (o padrão) ou `susto=0` (a caçada de antes).

### 9.10 O que o medido mostrou

| a prova | o medido |
|---|---|
| os testes sem o jogo (a vaga leve, 26/11/2026 20:41 a 20:44, o ramo `ajuste-j3`) | o `:criaturas:compileClientJava` e **54 de 54** nas 8 classes das peças mudadas: o `SustoTest` 4 (o escuro na grade de 0 a 15 da luz por 0 a 15 da mão; a permissão nos 5 papéis e nas 9 noites, com a trava do golpe do ensino; a cena; o silêncio), o `PercepcaoEEscutaTest` 6, o `SonsDaCriaturaTest` 6 (o catálogo e o `sounds.json`, os .ogg mono de 44,1 kHz com o crédito), o `RevisaoDosSonsTest` 5, o `AcoesDaCriaturaTest` 5 (o 108 tem ação), o `LinguasDasCriaturasTest` 1, o `MorteDoModoTest` 2 e o `MenteDaNoiteTest` 25 |
| a cena em 10.000 sementes (o `SustoTest`, a vaga leve de 28/11/2026 03:18) | na que não escala: a FRENTE 4.033, as COSTAS 3.224, DE BAIXO 2.743, DO ALTO 0; na que escala: 4.002, 3.249, 2.749 e 0 (o DO ALTO fora do sorteio desde a 3ª rodada); o aviso nos 9 valores de 12 a 20, o susto nos 7 de 8 a 14, as 4 variantes de cada som acima de 1/6 |
| o dev (a vaga leve, 27/11/2026 23:06 a 23:09) | o `:dev:compileJava` com os `GameTestsSusto` e a chave da calibração; o `SaisTest` verde (os sais `0xA1FA_6201L` e `6202L` sem dono repetido) |
| a vaga leve final (28/11/2026 01:56, o commit das rodadas) | **66 de 66** nas 10 classes (as 8 de cima, mais o `DegrausDaNoiteTest` 4 e o `MilNoitesTest` 7, da mente e do Medo), o `:criaturas:compileClientJava`, o `:dev:compileJava` e o `SaisTest` |
| o `SustoTest` depois das rodadas (a vaga leve, 28/11/2026 01:26) | 5 de 5: com o `aCorDoEmissivo` (a cor compensada × o que o shader faz volta ao carvão do Mínimo, os canais e a luma a ±8%) e o DO ALTO fora do sorteio |
| a revisão independente (a vaga leve, 28/11/2026 03:17 a 03:18) | **71 de 71** nas 8 classes das peças mudadas: o `SustoTest` 7 (com o `aMiraDaCamera` e o `asGigantes`: a escala de 1,30 ou mais em 3,2% de 20.000 sementes), o `MorteDoModoTest` 2, o `DegrausDoAtordoadoTest` 8, o `MaquinaDaCriaturaTest` 6, o `PercepcaoEEscutaTest` 6, o `EscaladaEMemoriaTest` 11, o `MenteDaNoiteTest` 25 e o `SonsDaCriaturaTest` 6; o `:criaturas:compileClientJava` (o mixin do mouse) e o `:dev:compileJava` (os 17 GameTests) |
| os GameTests (o trem) | a rodar no trem do integrador (os 17 lotes `j3_*`; compilados no `:dev:compileJava`) |
| a 1ª rodada `j3-susto` (27/11/2026 23:28 a 23:32, o Iris; os degraus Mínimo, Baixo e Ultra) | o susto nas 5 cenas: o aviso, o bote ao rosto (a 0,8 a 1,0 bloco), o 108, o FIM no modo de medida imortal e, no fim, a morte de verdade ("Player356 was scared to death in the dark.", a graça: "1 ... se enterram"). ⚑ A câmera mirava os olhos da caixa de pé e passava por cima dela |
| a 2ª (28/11/2026 00:04 a 00:08) | a mira na frente do corpo: o rosto no Mínimo (pálido, com a luz 11 no desenho); no Baixo e no Ultra, uma silhueta preta (o shader não acende a luz de bloco do desenho) |
| a 6ª (28/11/2026 03:49 a 03:53, depois da revisão) | no modo imortal, depois de cada uma das 6 mortes virtuais, o recobrar (de 10 a 19 tiques) e nenhum golpe da investida (nenhuma linha `golpe_virtual` na rodada inteira; antes, um de 3,1 a 5,5 depois de cada susto); a linha `susto_virtual` e a causa "o susto"; o mixin do mouse carregou; a tela de morte com "Player681 was scared to death in the dark.". O tom no quadro do rosto, o mesmo da 5ª: o Mínimo de frente R57 G54 B52 (55), de costas R54 G51 B48 (52), o Baixo R46 G45 B48 (46), o Ultra R59 G58 B64 (59). A mira medida (a linha `[susto] a mira`): a cabeça de -0,20 a 1,71 bloco à frente do olho, no rumo dela; a guarda em 8 a 16 dos 10 a 19 quadros nas cenas de escala 0,82 e 1,11 (a cabeça já passava do olho nelas também: -0,04 e -0,20), e a imagem não rodou em nenhuma. ⚑ A gigante de cabeça pendurada (20261284, a escala 1,344: a cabeça de 0,07 a 1,00 à frente, a guarda em 15 de 19) punha o olho dele DENTRO dela: a tela cheia dos planos cinza de dentro, sem a cara; a gigante quebrada para a frente (20262419, 1,368: de 0,23 a 1,39) se lia. O conserto: o rosto × a escala dela acima de 1 (o servidor) |
| a 7ª (28/11/2026 04:22 a 04:27, o rosto × a escala) | o rosto × a escala acima de 1: a gigante de cabeça pendurada com a cabeça de 0,85 a 1,34 bloco à frente do olho (na 6ª, de 0,07 a 1,00) e a guarda em 0 de 21 quadros: ela se lê de fora, o corpo e os braços; a quebrada, de 1,69 a 2,18 (ela inteira na tela, menor); a de 1,107, de 0,17 a 1,86; as de escala até 1 como antes (a 0,823: de -0,04 a 1,04, a guarda em 14 de 17). O tom: o Mínimo R57 G54 B52 (55), de costas R54 G51 B48 (52), o Baixo R46 G45 B48 (46), o Ultra R59 G58 B64 (59), as gigantes R47 G45 B42 e R47 G45 B43 (45). Nenhum golpe da investida na rodada; o recobrar de 11 a 20 tiques, e o susto voltou depois dele em 3 cenas; a morte: "Player547 was scared to death in the dark.". A prancha `../design/estudos/alpha-jogavel/ajustes-22-11/j3-susto-cena.png` (a da 7ª) e os MP4 e os WAV, em `C:\Users\pedro\.devilsden-build\wt-ajuste-j3-build\entrega\rodada7\` |
| a 3ª (00:39 a 00:43) | o emissivo cinza neutro (0,32): ela lê nos 3 degraus, mas cinza médio no Mínimo e marrom avermelhado no Ultra; o pico mostrava as costas, e não a cara; o DO ALTO, no Baixo, olhava por cima dela (as ressalvas do integrador) |
| a 4ª (00:59 a 01:00) | a mira na cabeça do osso e o emissivo na cor da pele: a cabeça no centro e grande; no Mínimo R57 G54 B52 (a luma 54); no Ultra R77 G50 B38 (a mesma luma, o shader esquenta o emissivo) |
| **a 5ª (01:50 a 01:52)** (a prancha dela, em `C:\Users\pedro\.devilsden-build\wt-ajuste-j3-build\entrega\rodada5\`) | a compensação com o shader: a mediana dos pixels dela no quadro do rosto, no Mínimo de frente **R56 G53 B51, a luma 54**; de costas R54 G51 B48, 52; no **Baixo R46 G45 B48, 46** (a criatura menor, 8% do meio da tela); no **Ultra R57 G57 B63, 58**; na morte R57 G54 B51, 55; o fundo a ~8. O som (o WAV de cada cena): o silêncio antes do susto a -42 a -44 dB, o susto a -15 dB, o pico de -3,4 a -5,4 dBFS |

### 9.11 O que ainda não está aqui

- **O "de baixo, saindo do chão" e o "do alto" de verdade:** DE BAIXO é a câmera que começa mais para baixo, para ela rente ao chão; ela não
  cava nem sai da terra no meio do susto (o sair da terra leva 2,46 s). O DO ALTO (a que escala, no teto, caindo no rosto dele) está fora do
  sorteio: a câmera para cima sem ela lá em cima olhava por cima dela (a 3ª rodada).
- **Ela não "se ergue" na tela:** a marca `DE_PE` vai no susto, mas a ação do 108 é o grito, sobre o rastejar, e dura 0,79 s, mais que o
  susto (0,4 a 0,7 s): ela grita rastejando no rosto dele. As saídas, do dono: fica assim; o 108 toca o de pé; ou uma ação nova "susto",
  assada no Blender.
- **O totem salva** do susto; no Devils Den nenhum mob o deixa, e o loot não o traz (o dono decide se vier).
- **Quem sai do jogo no meio da cena não morre** (o padrão do agente do escopo, o risco 7): o alvo sai do mundo e a meta para.
- **As arenas da V5-p2** com o susto e as tochas da J4, depois da junção (o escopo prevê as linhas sem luz perto de 100% de mortes).
- **O servidor dedicado** com vários jogadores e o atraso da rede (a cena e a tela de morte podem descasar: a morte sai 0,4 a 0,7 s depois
  do começo do susto).
- **Duas criaturas no mesmo jogador** (a noite pesada da N4 à N7, a espreitadora da N5): o FIM e o AVISO de outra não desfazem mais a cena;
  a CENA de outra, com uma cena correndo, ainda a troca (uma cena só por vítima é escolha do dono). A prova, numa rodada com 2 criaturas.
- **O que sobra da corrida da investida no escuro** (a folga e o "vendo-o" de agora cobrem a chegada): a linha do golpe que abre num tique
  ímpar (a esquina a menos de 7 blocos, no tique em que a percepção roda) e o flanco da luz, se ele apaga a tocha com ela a 7,6 a 8 blocos
  atrás; ali a investida ainda avisa (o 102) um tique antes do susto. Fechar de vez pede um portão na investida, fora desta revisão.
## 10. Os mobs do Nether (o Topo do Nether, etapa 2, 02/12/2026)

O pedido do dono, de 02/12/2026: `docs/design/estudos/topo-do-nether/00-pedido.md` ("Os mobs do Nether" e "O início"); a especificação, com
as decisões do agente e as correções dos críticos no quadro do topo: `docs/design/estudos/topo-do-nether/02-etapa2-especificacao.md`. Tudo
desta seção mora no ramo `topo-e2` (a base é o `topo-e1`) e **só age no tipo `devilsden_terra:ermo`** (os mundos criados desde a etapa 1,
[[06-o-chao-do-mundo]], "O tipo de mundo"): nos saves da 0.2.4 o piglin viraria zumbi em 15 s, e lá nada muda. Todo número é PROPOSTA até a
medida (o [[medido-no-jogo-vale]]); os medidos estão em 10.6.

### 10.1 Onde mora cada peça

| a peça | o arquivo |
|---|---|
| a chave "as regras valem aqui", a tag dos 4 e a marca do diretor | `mods/terra/.../RegrasDoNether.java` (`ativo`, `DO_NETHER`, `MARCA`, `forcarNosTestes`) e `data/devilsden_terra/tags/entity_types/do_nether.json` |
| o piglin sempre hostil e sem troca | `mods/terra/.../mixin/PiglinSemTrocaMixin.java` (4 injeções no `PiglinAi`) |
| o ghast sem fogo | `mods/terra/.../mixin/GhastSemFogoMixin.java` (o `LargeFireball.onHit`) |
| a zumbificação desligada | o `"piglin_safe": true` do `ermo.json`, pelo `tipo_de_dimensao()` do `lab/gera_terra.py` |
| a bolha dos 100 blocos | `mods/terra/.../ProtecaoDoInicio.java` ([[06-o-chao-do-mundo]], "Onde o jogador nasce") |
| o diretor, os números, os alvos e o lugar | `mods/ruinas/.../nether/` (`DiretorDoNether`, `ParametrosDoNether`, `PopulacaoDoNether`, `LugarDoNether`, `RegraDaHora`) |
| o drop do piglin | `mods/criaturas/src/main/resources/data/minecraft/loot_tables/entities/piglin.json` ([[22-o-loot]]); desde a etapa 3 (02/12/2026), o 4º pool, o lampião (a 4.16) |
| a espada de madeira do kit | `mods/criaturas/.../noite/KitDaPrimeiraNoite.java` (`comEspada`, `darSeFalta`) e o `KIT_ESPADAS` do `ParametrosDaNoite` |
| os pesadelos surdos ao barulho dos 4 | `mods/criaturas/.../percepcao/OuvidoDaCriatura.java` (`doNether`) |
| os comandos, os GameTests e os roteiros | `mods/dev`: `ComandosNether`, `gametest/GameTestsE2`, `roteiros/topo-nether-e2-*.txt` ([[05-ferramentas-de-teste]]) |

O diretor mora nas Ruínas porque precisa do `Povoados` (o criaturas não depende das Ruínas). Ele lê só o `nosPerto(x, z, 1)` (as vilas e as
metrópoles, cacheadas) e o `ruinaDaCelula` (um sorteio, sem planta): nunca o `trechosPerto` nem as plantas (refazer uma planta custa de 295 a
752 ms, medido em 26/11/2026).

### 10.2 O diretor (`DiretorDoNether`, no `END_WORLD_TICK`)

- **A saída rápida:** fora do overworld do tipo do ermo, nada; com o `doMobSpawning` desligado ou o `/dd nether pausar on`, a fila se esvazia.
- **À noite** (a etapa 4, 02/12/2026; a seção 11): na janela de 12.000 a 23.459 o diretor NÃO põe (o `RegraDaHora.FORA_DA_NOITE`, o padrão
  provisório; a pergunta 5 da `docs/design/estudos/topo-do-nether/04-etapa4-especificacao.md`) e a fila se esvazia; o `FugaDoNether` conduz
  os marcados a cada tique (também nos GameTests, pela chave dos testes).
- **Uma vez por segundo por jogador** (a fase pelo UUID, como a noite; o espectador fica fora): os alvos (10.3) e os vivos marcados a até 128
  blocos dele (no plano). Para cada tipo abaixo do alvo, e se o teto global (60) deixar, 1 evento de nascer na fila (um por jogador e tipo).
- **A cada tique, no máximo 6 colunas** (`LUGARES_POR_TIQUE`) entre os eventos, em rodízio; o evento desiste depois de 24 colunas
  (`TENTATIVAS_POR_EVENTO`).
- **Com o lugar** (`LugarDoNether.achar`), o `criar`: o `EntityType.create`, o `finalizeSpawn` do jogo (`MobSpawnType.NATURAL`: a besta ou a
  espada de ouro do piglin, a espada de pedra do wither, o `initMemories`), o `ajustar` e a marca `devilsden_nether`, e o
  `tryAddFreshEntityWithPassengers`. O hoglin nasce em grupo de 2 a 3 no mesmo lugar. Nunca `setPersistenceRequired`: o despawn é o do jogo
  (a mais de 128 blocos sai na hora; depois de 32, ao acaso).
- **O `ajustar`:** o piglin e o hoglin sempre adultos e o piglin sempre armado (a decisão 4). ⚑ O `setBaby(false)` ANTES do `finalizeSpawn`
  (a correção do crítico) não basta: o `Piglin.finalizeSpawn` (linhas 211-216) sorteia os 20% de bebê DEPOIS dele, e o bebê sai sem arma.
  Por isso o `ajustar` repete o `setBaby(false)` depois e, com a mão vazia, dá a arma do `createSpawnWeapon` (a besta ou a espada de ouro,
  meio a meio). O wither skeleton fica com o `setCanPickUpLoot(false)`.
- **O teto global por um contador:** o `ENTITY_LOAD` e o `ENTITY_UNLOAD` da Fabric mantêm o conjunto dos marcados carregados; a contagem
  por jogador anda nesse conjunto (no máximo 60), sem `getEntities` e sem varrer o mundo.
- **O gancho da noite** (a etapa 4): o `regraDaHora.podeNascer` (`RegraDaHora.SEMPRE`, hoje).
- **A bolha do início:** com ela ativa, o nascer fica a 116 ou mais do ponto (a folga de 16 além dos 100), e uma vez por segundo o
  `esvaziarABolha` tira do mundo o marcado que entrou nela andando ou flutuando, se ninguém o vê (o conserto medido, 10.6).
- **O bioma sem esperar chunk:** o `LugarDoNether.bioma` lê o chunk inteiro carregado (`getChunkNow`) ou a conta do clima da fonte dos
  biomas; nunca o `level.getNoiseBiome`, que faz o servidor esperar o chunk em geração (10.6).
- **O aquecimento:** no SERVER_STARTED do mundo do tipo do ermo, o `aquecer` cria e solta um de cada um dos 4 (o carregar das classes fica
  atrás da tela de carregar); desde a revisão de 02/12/2026 passa também pelo `finalizeSpawn`, o `ajustar`, o `serve`, o `clip` e os dois
  caminhos do bioma (de 204 a 314 ms nas sessões medidas).
- **O relógio:** o próprio custo (`System.nanoTime`) no log a cada 60 s: `[nether] o diretor: média X ms, pior Y ms em 1200 tiques; N vivos
  marcados; postos {...}`; o tique acima de 50 ms sai na hora, com a parte (`[nether] tique lento: X ms em ...`).
- **A hora, a luz e a dificuldade:** o diretor põe a qualquer hora e luz (o dono não deu regra; a do jogo esvaziaria a rua de dia). No
  Pacífico, sem ghast e sem wither skeleton (o jogo os apaga lá); o piglin e o hoglin ficam (não ferem: o `Player.hurt` zera o dano).

### 10.3 Os alvos (`PopulacaoDoNether`, conta pura)

O círculo de presença tem 128 blocos (a correção dos críticos: a população conta até o despawn do jogo).

| mob | onde | o alvo por jogador |
|---|---|---|
| piglin | nos discos de cidade: a metrópole, a vila e a ruína (a decisão 2: a ruína é cidade pequena) | `round(Σ fração × CHEIO)`, até 12; o CHEIO: a metrópole 12, a vila 6, a ruína 2 |
| hoglin | fora dos discos mais 16, a céu aberto | 4 × a parte do círculo fora das cidades; em grupos de 2 a 3 |
| wither skeleton | o vulcão (`terras_vulcanicas`) e os arredores (fora dele, com o vulcão numa das 4 amostras N, S, L, O a 32 blocos) | `round(4 × fração no vulcão + 2 × fração nos arredores)`, de 1 a 4 se houver algum |
| ghast | todos os 5 biomas, as cidades incluídas | `round(3 × fração no deserto + 1 × o resto)` |

- **A fração do piglin** é a área da lente (o círculo de presença com o disco) dividida pela MENOR das duas áreas: o círculo, na metrópole
  (de 433 a 593 de raio) e na vila maior que 128; o disco, na ruína (de 16 a 39) e na vila aparada. Assim o miolo da metrópole dá 12, o da
  vila 6 e a ruína inteira perto do jogador 2, e a borda, um valor entre os dois. A especificação contava 64 amostras do círculo; a lente
  é o mesmo número no limite, exata, sem o serrilhado na ruína pequena (o desvio está no relatório da etapa).
- **Os biomas** (o wither e o ghast) saem de 64 amostras fixas do círculo (o girassol), cada uma por um `getNoiseBiome` (o chunk não
  carregado sai da conta do clima, sem carregar).
- **Os mesmos tipos dentro dos 128 contam juntos:** dois jogadores perto dividem o alvo, não somam.

### 10.4 O lugar (`LugarDoNether.achar`)

Uma coluna por tentativa, por igual na área do anel de 24 a 128 blocos (a correção: "o anel do diretor vai até 128"); a zona pelo tipo (a
conta pura); a bolha do início (`ProtecaoDoInicio.bloqueia`); o `isPositionEntityTicking` antes de ler bloco; e a altura:

- **o piglin:** do heightmap `MOTION_BLOCKING_NO_LEAVES` até 48 abaixo, todos os lugares que servem (o `NaturalSpawner.isSpawnPositionOk`
  ON_GROUND, a caixa do tipo livre, nunca em cima do `nether_wart_block`), um deles por igual: o telhado, um andar, a rua ou o metrô;
- **o hoglin:** o topo da coluna, com o `canSeeSky`; **o wither skeleton** e **o ghast:** o topo, com a caixa do tipo livre (a do ghast,
  4 × 4); o líquido e o fogo ficam fora pela regra do ON_GROUND;
- **o despawn em 3D** (a revisão de 02/12/2026): o `Mob.checkDespawn` do jogo mede em 3D até o jogador mais perto e apaga o MONSTER a
  mais de 128 na hora; o anel sorteia no plano e o pé do piglin desce até 48, então o pé a mais de 120 em 3D
  (`ParametrosDoNether.LONGE_EM_3D`, a conta `PopulacaoDoNether.cabeNoDespawn`) é recusado;
- **sempre:** a 24 ou mais do ponto de nascer do mundo e de todo jogador, e fora da tela de todos (o cone de 80° para cada lado do olhar
  até 96 blocos, com a linha livre: a cópia pequena do `LugarDeNascer.foraDaVistaDeTodos`). Depois de 96 blocos, fora da vista.

### 10.5 O piglin, o ghast, os pesadelos e o kit

- **O `PiglinSemTrocaMixin`**, cada injeção só com o `RegrasDoNether.ativo`: o `isWearingGold` devolve falso (o sensor sempre acha o
  jogador "sem ouro" e o piglin mira quem usa ouro); o `canAdmire` devolve falso (dar o lingote cai no PASS); o `wantsToPickup` recusa o
  lingote e a tag `piglin_loved` (sem pegar o ouro, o "admirar", que vem antes da luta, não acontece; a comida e as armas seguem); o
  `getBarterResponseItems` devolve a lista vazia (a obsidiana da troca nunca sai). O piglin bruto fica fora (só nasce por estrutura).
- **A zumbificação some sem código:** no 1.20.1 o `piglinSafe()` só é lido no `AbstractPiglin.isConverting` e no `Hoglin.isConverting`.
- **O `GhastSemFogoMixin`:** no tipo do ermo, a explosão da bola de fogo grande sai sem fogo e sem quebrar bloco
  (`Level.ExplosionInteraction.NONE`); o dano nas entidades fica (a decisão 6).
- **Os pesadelos não seguem o barulho dos 4** (a correção dos críticos): o `OuvidoDaCriatura.doNether` descarta o evento cuja fonte, ou o
  dono do projétil, está na tag `#devilsden_terra:do_nether`. Sem isso a caçada ao jogador se perderia atrás dos piglins.
- **A espada de madeira:** o `KitDaPrimeiraNoite.aoEntrar` calcula `comEspada` (o tipo do ermo) e o passa ao `darSeFalta`; o kit sai uma
  vez por jogador por mundo, com 1 `wooden_sword` a mais e o texto `devilsden_criaturas.noite.kit_espada`. O amigo que entra depois ganha.
- **A porta de madeira não segura o piglin** (a revisão de 02/12/2026; vai ao dono): o `AbstractPiglin` liga o `setCanOpenDoors(true)` no
  construtor e o `PiglinAi` tem o `InteractWithDoor` no núcleo, e o diretor o põe a toda hora, inclusive dentro dos prédios. A criatura
  da noite rói a porta (o `TempoDeRoer`); o piglin a abre. Nada mudou: a especificação não trata de porta, e a decisão é do dono.
- **O piglin que veste fica persistente** (a revisão; vai ao dono): a arma ou a armadura que ele pega do chão (o que o jogador solta ao
  morrer) passa pelo `Mob.equipItemIfPossible`, que liga o `persistenceRequired` (o `GameTestsE2.oPiglinQueVesteFicaPersistente` prova:
  o peitoral de ferro vestido, persistente). Ele nunca sai pelo despawn; enquanto está carregado, conta no alvo daquela área (o teto de
  12 segue valendo). O despawn desses é da etapa 4 (a especificação, linha 317).
- **A decisão 3:** a bolha dos 100 blocos vale SÓ para os mobs do Nether; os pesadelos da 1ª noite seguem as regras deles (o
  `LugarDeNascer` não mudou, ao contrário do texto da seção 1.3 da especificação).

### 10.6 O que o medido mostrou (02/12/2026, o ramo `topo-e2`, a semente 20261003, os roteiros `topo-nether-e2-*`)

**Qual código cada prova mediu.** Tudo abaixo, fora o mundo de antes, foi medido de novo depois da revisão dos 3 revisores (02/12/2026),
com o código dos commits `f0f45446` (o despawn em 3D, o aquecimento maior, as ferramentas), `d4beb506` (só um GameTest) e `89a9c2a9` (só a
contagem e o roteiro `troca`), entre 18:33 e 19:43: `criacao`, `criacao-dificil`, `troca` (2 vezes), `jogo`, `desempenho` (2 vezes),
`cidades` e `biomas`. O `topo-nether-e2-antigo` NÃO rodou de novo: o que a revisão mudou só age no tipo do ermo (o diretor e o `aquecer`
saem antes no `minecraft:overworld`); o número dele é o da rodada das 17:20. As saídas em
`C:\Users\pedro\.devilsden-build-topo-e2\run\saida\e2_*` (a 1ª do desempenho em `saida-desempenho-1`; as de antes da revisão em
`saida-antes-revisao`, os logs em `logs-antes-revisao`). Os GameTests: **223 verdes** (os 214, os 6 `GameTestsE2` e os 3 da revisão), o
`:dev:runGametest` pela vaga1 às 18:43. Os testes de unidade: o `LugarDoNetherTest` 4, o `PopulacaoDoNetherTest` 5, o `RoteiroTest` 25,
o `:criaturas:test` 185 e o `:terra:test` 35, sem falha.

- **O início no Normal** (`topo-nether-e2-criacao`, a metrópole (-2720, -4573), o ponto (-2771, 64, -4603)): aos 20 s, 12 piglins; aos
  60 s, 12 piglins e 1 ghast, **todos de 100 a 128 do ponto**, **0 inimigos a menos de 100**, a bolha ativa, 1 espada de madeira. **A 1ª
  noite** (o `time set 13000` com a bolha ativa e as criaturasDaNoite ligadas, 2 min parado no ponto, até o dayTime 15.402): **0 inimigos a
  menos de 100**, 12 piglins de 100 a 128 (o `esvaziarABolha` tirou 4). São só 2 min da noite: a decisão 3 (a bolha não segura os
  pesadelos) não foi posta à prova inteira. A 150 blocos a bolha desliga; de volta, 2 min depois, 10 piglins, 1 ghast e 1 criatura a
  menos de 100.
- ⚑ **A cidade NÃO se vê infestada do ponto** (o passo `entidades` aos 60 s; a trava de coerência, vai ao dono): o cliente desenha o piglin
  até 1,05 × 64 × o `viewScale` blocos. Na distância 12 (o ALTO), **12 piglins conhecidos e 0 desenháveis** (o mais perto a 104,0; o limite
  100,8); na 16 (o ULTRA), 10 conhecidos e **10 desenháveis** (o limite 134,4); na 6 (o MÍNIMO), **0 conhecidos** (o servidor nem os
  manda); à noite, na 12, 12 e 0. O ghast (a caixa 4) se desenha até 384. No Difícil, na 12: 6 conhecidos e 0 desenháveis. A conta: a
  bolha de 100 contra o desenho de ~67 (MÍNIMO e BAIXO), 84 (MÉDIO) e 101 (ALTO). Fora do ULTRA, ninguém vê um piglin do ponto de nascer
  enquanto a bolha vale: o "infestada de piglins" e o "nenhum a menos de 100" do pedido só cabem juntos no ULTRA. O dono escolhe.
- **O início no Difícil** (`topo-nether-e2-criacao-dificil`, a vila (-615, -887) de raio 121): aos 60 s, 6 piglins e 1 ghast, todos de 100
  a 128, 0 inimigos a menos de 100.
- **Os piglins por cidade** (`topo-nether-e2-cidades`): a metrópole ao meio-dia 12 (o alvo 12: 2 na rua, 10 cobertos) e à meia-noite 12; a
  vila 6 (o alvo 6); a ruína 2 (o alvo 2); o ermo 0 piglin e 4 hoglins. 0 zombified_piglin, 0 zoglin, 0 persistentes, 0 bebês, 0 outros.
- **Os outros três por bioma** (`topo-nether-e2-biomas`): os hoglins 4, 5, 5, 4 e 4 (a floresta, o leito, o deserto, o ermo, o vulcão; o
  alvo 4); os ghasts 3 no deserto e 1 nos outros; os wither skeletons 4 no vulcão, 2 na borda dele, 0 nos outros.
- **O piglin sem troca** (`topo-nether-e2-troca`, 2 rodadas): na 1ª, o piglin de besta deu 2,5 de dano em 15 s no jogador de ouro inteiro
  com a Resistência II (a vida mínima 17,48, sem morte); na 2ª, o de espada o matou (a vida a 0, a distância mínima 0,61). O lingote no chão
  ficou no chão nas 2. **As botas:** o jogador de ouro inteiro morto (o `kill`) com 1 piglin a 4 a 6 blocos e espectador por 15 s (não pega
  item): **as 4 peças seguiam no chão**, as botas incluídas, e o piglin sem nenhuma delas. Na rodada da morte pelo piglin, o jogador que
  renasceu ao lado pegou do chão o pão e as tochas: é o caminho mais provável das botas que faltavam antes (não provado para aquela rodada,
  que não contava o inventário).
- **A carne entre piglins** (a `troca`: 3 piglins, 1 morto no `kill` com 3 porkchops e 3 beefs postos aos pés dele): 5 tiques depois, 2
  porkchops e 3 beefs no chão (ele pegou 1 porkchop antes de morrer); 10 s depois, os mesmos 2 e 3, com os outros 2 piglins a 8 a 24 blocos.
  O piglin come a porkchop ao lado dele; os vizinhos a alguns blocos não vieram em 10 s. Vai ao dono com a [[22-o-loot]].
- **O mundo de antes** (`topo-nether-e2-antigo`, a rodada das 17:20): 0 mob do Nether em 1 min na metrópole; o piglin posto à mão ficou
  neutro com o jogador de ouro (começou a 6,98 blocos e se afastou até 10,67 a 13,0, sem dano de piglin; a vida caiu só pela queda do voo,
  de 20 a 9 no tique 12) e virou zombified_piglin em 15 s.
- **O drop e o ghast:** a carne em 2.000 de 2.000, 0 obsidiana, o Nether real vazio; no ermo, 0 fogo depois das 3 bolas; no mundo de
  antes, 9. O `GameTestsE2.aBolaDoGhastFereSemFogo`: o piglin atingido de 16 para 10,0 e 10,48 de vida (2 rodadas), 0 fogo, nenhum bloco a
  menos. O `GameTestsE2.oOuvidoIgnoraOsDoNether` prova o `OuvidoDaCriatura.doNether`.
- **A jogabilidade** (`topo-nether-e2-jogo`): os 3 min "batendo" na metrópole deram **740 tiques com um piglin a até 24, a vida até 1,33,
  0 mortes** (antes da revisão, 150 tiques e a vida 20: a variação entre rodadas é grande). Com 4 piglins postos a 10 a 16: o jogador
  batendo 60 s matou 3 e caiu a 8 de vida (a distância mínima 0,73); o jogador parado 30 s, **0 dano e 0 piglins com o alvo nele**: o
  `encher` os põe no topo da coluna (2 dos 4 nos telhados), e o piglin só acha o jogador que ele enxerga a até 16 blocos (o sensor do
  jogo). O piglin ataca quem ele vê; quem fica parado na rua é pouco achado pelos que estão nos prédios. Vai ao dono (a densidade).
- **O desempenho** (`topo-nether-e2-desempenho`, o centro da metrópole, a distância 12, o diretor pausado; 2 rodadas, 19:00 e 19:32; a
  média do tique em ms, o p99 entre parênteses; o N é o das entidades medidas, não o rótulo):

| a medida | a 1ª (19:00) | a 2ª (19:32) |
|---|---|---|
| sem nenhum | 2,521 (3,39) | 2,630 (3,40) |
| "12" (10 a 13 medidos) | 3,855 (6,59) | 3,420 (5,08) |
| "24" (22 a 24) | **5,568 (8,30): +3,05, fora da régua** | 3,684 (4,84) |
| "48" (42 a 43) | 7,483 (10,92) | 4,613 (5,85) |
| 12 caçando o jogador em sobrevivência (a Resistência V) | 3,821 (10,87; o pior 22,8) | 3,510 (8,10; o pior 37,2) |
| 4 hoglins, 4 withers, 3 ghasts | 3,833 | 3,088 |
| o diretor ligado 2 min | 4,301 (7,27; **o pior 57,2**) | 3,462 (5,52; o pior 21,6) |
| o FPS sem e com o diretor | 67,7 e **53,7 (-21%)** | 62,9 e 74,9 |

  A 1ª rodada saiu toda mais pesada e a 2ª volta aos números de antes da revisão: a máquina variou entre as rodadas. **O teto de 12
  passa nas duas** (a régua: a base + 3 ms e o p99 < 50); o 24 passa numa e não na outra; o FPS não se decide por 2 medidas tão
  diferentes. O tique de 57,2 ms da 1ª não veio do diretor (o pior dele naquele minuto, 4,3 ms; nenhum "tique lento" no log). Os 12
  caçando: 10 a 12 com o alvo no jogador aos 10 s, a média como a dos 12 parados, o p99 mais alto (8 a 11 ms).
- **O diretor** (o relógio no log, o 1º minuto de cada sessão, com o aquecimento novo, nas 9 sessões): a média de **0,033 a 0,092 ms** e
  o pior de **12,2 a 27,5 ms** (a criação 0,088 e 23,7; o Difícil 0,066 e 13,9; a troca 0,033 e 16,2 / 0,046 e 27,5; o jogo 0,081 e 20,2;
  o desempenho 0,043 e 17,4 / 0,039 e 18,2; as cidades 0,092 e 22,9; os biomas 0,065 e 12,2): **a régua de 0,2 ms passa em todas**, e
  nenhum "tique lento" (> 50 ms) em nenhum log. Depois do 1º minuto, de 0,001 a 0,049 ms, o pior até 4,8 ms; **a viagem de 150 blocos no
  Difícil deu 2,4 ms de pior** (antes da revisão, 52,5 ms naquele minuto, numa rodada sem o aquecimento). Antes da revisão, o 1º minuto
  de 4 das 5 sessões medidas ficou em 0,45 a 0,48 ms, com o pior de 390 a 494 ms: o aquecimento de antes só existia na rodada das 18:01.
- **A rotatividade** (o despawn em 3D, 10.4): na criação, 25 piglins postos no 1º minuto e 55 em 3 min para 12 a 13 vivos (antes, 38 e
  84); nas cidades, 22 no 1º minuto (antes, 31). O resto é o despawn ao acaso do jogo (depois de 32 blocos, parado) e o piglin que sai.
- **A situação:** a etapa 2 está no código e medida, NÃO aprovada pelo dono; os números da seção 3 seguem PROPOSTA. Vão ao dono: a cidade
  que não se vê do ponto (a conta acima), a densidade e o piglin que não acha quem está parado, a porta de madeira, o piglin que veste e
  fica persistente, a porkchop comida pelos piglins e o drop pelo bioma ([[22-o-loot]]), a 1ª noite (só 2 min medidos), a vila do
  Difícil, a ruína com 2 piglins e o desempenho que variou entre as 2 rodadas.

## 11. A noite dos mobs do Nether (o Topo do Nether, etapa 4, 02/12/2026)

> O pedido do dono (`docs/design/estudos/topo-do-nether/00-pedido.md`, "A noite"): os mobs do Nether correm para os abrigos fugindo dos
> pesadelos, o jogador vê os piglins correndo para dentro dos assentamentos, fora da render distance eles somem, os pesadelos atacam
> qualquer criatura do Nether. A especificação com as decisões do agente, as correções dos críticos e as 15 perguntas ao dono:
> `docs/design/estudos/topo-do-nether/04-etapa4-especificacao.md`. **No ramo `topo-e4`, NÃO aprovado.** Tudo só no tipo do ermo
> (`RegrasDoNether.ativo`) e só nos mobs MARCADOS pelo diretor (a fuga e o despawn); a presa vale para a tag `#devilsden_terra:do_nether`.

### 11.1 Onde mora cada peça

| peça | mod | faz |
|---|---|---|
| `NoiteDoNether` | terra | a janela pelo relógio (12.000 a 23.459; a rampa de 0 a 299 tiques e a saída de 0 a 539 pelo UUID: `emPanico(hash, dayTime)`), a máquina pela hora (`pelaHora`), o `Info` de cada mob só na memória (o estado, o abrigo reservado, o destino, a velocidade), o `abrigado(mob)` pela POSIÇÃO (os pés a até 1,5 do lugar), o `abrigoOcupadoPerto`, o `alvoPermitido` e as contagens da noite. O relógio forçado dos GameTests (`relogioDosTestes`); fora do tipo do ermo, sem ele, o relógio é o meio-dia (nada da noite age) |
| `NoiteDoNetherPiglinMixin`, `NoiteDoNetherHoglinMixin` | terra | o `findNearestValidAttackTarget` no RETORNO: na fuga só fica o alvo permitido (o jogador do revide, o `ANGRY_AT`; abrigado, o jogador a até 6); o `wasHurtBy` no HEAD: o atacante na tag `#devilsden_terra:pesadelos` não é revidado (nem os vizinhos chamados), e o mob busca outro abrigo longe dele |
| `NoiteSemDespawnAoAcasoMixin` | terra | o `Mob.checkDespawn` não roda no marcado em estado da fuga (o despawn do jogo ao acaso esvaziava o bairro à noite dentro da distância de renderização: a 11.7) |
| `MetasDoMobAcessor`, `QuedaDoQueFoiPegoInvoker` | terra | o `goalSelector` do `Mob` (a meta da noite do wither e do ghast) e o `dropCustomDeathLoot` (o despawn solta o que ele pegou) |
| `FugaDoNether` | ruinas | o condutor, a cada tique, para cada marcado carregado (os `vivos` do diretor, no máximo 60) |
| `AbrigoDoNether` | ruinas | o critério do lugar e a melhor candidata de uma coluna |
| `MetaDoAbrigoDoNether` | ruinas | a prioridade 0 do wither (anda ao destino) e do ghast (sobe e se afasta; o ponto só vale com a linha reta livre para a caixa dele, a conta do `GhastMoveControl.canReach`: senão os desvios de 45 em 45 graus, a subida reta e subidas menores; a revisão de 03/12/2026) |
| `DespawnDaNoite` | ruinas | uma vez por segundo, na janela: o marcado fora do alcance de rastreio de todo jogador sai, soltando o que pegou |
| `RegraDaHora.FORA_DA_NOITE` | ruinas | o diretor não põe na janela (o padrão provisório; a pergunta 5) e a fila se esvazia |
| `Presa`, `MetaDaPresa`, a presa no `Caca`, o `Percepcao.veMob` | criaturas | o pesadelo que não percebe jogador caça o mob do Nether que vê fora do abrigo |

### 11.2 A fuga, tique a tique (`FugaDoNether`)

- **A hora:** a rampa do mob chegou → `BUSCANDO` (o ghast, `SUBINDO`); o relógio saiu da janela dele por QUALQUER caminho (o fim, o sono, o
  `/time set`) → `SAINDO` na hora: a reserva solta, o `HUNTED_RECENTLY` da noite apagado, o destino é o céu aberto mais perto (até 16
  blocos, até 6 de altura); chegou ou 20 s → o estado some (o `DIA`).
- **O começo da noite dele:** a velocidade sorteada pelo UUID (1,15 a 1,40), o som do recuo do jogo (`PIGLIN_RETREAT`/`HOGLIN_RETREAT`) em
  70% dos mobs (pelo UUID), uma vez por noite; sem luta nova: o `WALK_TARGET`, o `AVOID_TARGET`, o alvo e a raiva que não são de jogador
  saem; o piglin ganha o `HUNTED_RECENTLY` até o fim da noite (não caça o hoglin) e a tag `devilsden_caca_da_noite` (a revisão de
  03/12/2026: a memória vai ao disco com o piglin e o estado não; no `ENTITY_LOAD`, o piglin com a tag e sem estado perde a memória e a tag,
  o descarregado à noite e carregado de dia volta a caçar).
- **`BUSCANDO`:** pede a busca à fila. A fila lê no máximo 136 células por tique entre todas as buscas; cada coluna de pés + 8 a pés − 8
  abaixo do mapa de alturas (no máximo 17 células). O PLANO da busca (a revisão da busca, 03/12/2026; antes, 12 colunas: a do mob e 11
  sorteadas num disco de 16): a coluna do próprio mob; as 9 colunas em volta de cada uma das 2 PISTAS mais perto (o lugar que um vizinho do
  mesmo tipo achou nesta noite, a até 16: o próprio lugar e as 8 a 2 blocos; achou ali, a busca conclui sem a grade); a GRADE de passo 5
  numa fase sorteada, do perto para o longe (30 a 34 colunas no disco de 16; todo cômodo de 5 × 5 inteiro no disco tem uma coluna dela). Na
  conclusão, das 3 melhores candidatas vale a 1ª com o CAMINHO que chega (o `createPath` do mob e o `canReach`; 2 conferências por tique
  entre todas as buscas; sem orçamento, a busca espera na cabeça da fila); a que não chega vai aos recusados, a que chega vira pista.
  Achou → `FUGINDO`; 3 buscas sem lugar → `SEM_ABRIGO`. Cada busca leva a GERAÇÃO do estado do mob; a busca largada no meio (o golpe do
  pesadelo, a recusa, a saída) sobe a geração, e a da fila com outra geração sai sem concluir (a revisão de 03/12/2026: nunca duas buscas
  do mesmo mob na fila).
- **`FUGINDO`:** o `WALK_TARGET` (o piglin e o hoglin) ou o destino da meta (o wither), na velocidade dele; os pés a até 1,5 do lugar →
  `ABRIGADO`; 30 s sem chegar, o caminho sem alcance há 5 s (`CANT_REACH_WALK_TARGET_SINCE`) ou preso (sem andar 0,5 bloco em 3 s) → o
  lugar recusado nesta noite, `BUSCANDO`. O preso que troca de lugar 3 vezes sem sair de 2 blocos de onde a 1ª troca o achou (o telhado sem
  descida, o vão sem passagem) → `SEM_ABRIGO` (a revisão de 03/12/2026: antes trocava de abrigo a noite toda sem sair do bloco).
- **`ABRIGADO`:** o destino REPOSTO A CADA TIQUE (o `MoveToTargetSink` apaga o `WALK_TARGET` ao chegar e o passeio do ocioso põe outro no
  tique seguinte: sem o repor, o piglin sai pela porta); com a luta permitida (o acuado, o revide), nada o puxa. O ACUADO conta do jogador ao
  LUGAR reservado (até 6), não ao mob (a revisão de 03/12/2026): o mob que saiu atrás do jogador larga o alvo quando o jogador se afasta do
  abrigo, e o condutor o puxa de volta; o jogador cruzado na rua longe do abrigo não é alvo. Uma vez por segundo o lugar
  se confere (o teto e o céu): o jogador quebrou o teto → `BUSCANDO`.
- **`SEM_ABRIGO`:** foge do pesadelo mais perto (o que o feriu ou o que está a até 24; o `DefaultRandomPos.getPosAway`, 16 blocos); sem
  pesadelo, o piglin DENTRO da cidade anda 16 blocos para outro lado (a praça aberta: a 11.7) e o de fora vai ao povoado mais perto; o
  hoglin ao povoado a até 96, aos pedaços de 16; antes disso tudo (fora a fuga do pesadelo), a PISTA mais perto do mesmo tipo a até 48
  puxa, aos pedaços de 16 (a revisão da busca, 03/12/2026); nova busca a cada 2 s (era 5 s), em volta de onde ele estiver; a pista olhada
  numa busca sem lugar vai aos recusados dele.
- **O alvo do wither e do ghast** se filtra a cada tique (`alvoPermitido`); o golpe do pesadelo e o do jogador neles se leem pelo
  `getLastHurtByMob`.
- **O revide** ao jogador vale por uma janela própria de 200 tiques desde o golpe (`NoiteDoNether.REVIDE`; o `wasHurtBy` do piglin e do
  hoglin a grava no HEAD; o wither e o ghast, pelo condutor): o `getLastHurtByMob` do jogo some em 100 tiques (`LivingEntity`, l. 432-433) e
  o hoglin não tem o `ANGRY_AT`; antes, o condutor apagava em 5 s o `ATTACK_TARGET` de 200 tiques que o `HoglinAi.wasHurtBy` grava.
- **Um destino NOVO por tique** gasta 1 de 4 (`CAMINHOS_POR_TIQUE`); repor o mesmo, não.
- O custo vai ao log a cada 60 s, na janela: `[nether] a noite: média X ms, pior Y ms; abrigados A de N; ...`; o tique acima de 50 ms, na hora.

### 11.3 O abrigo (`AbrigoDoNether`)

O lugar serve: o chunk tica; o TETO (o mapa `MOTION_BLOCKING` acima da cabeça do tipo; o vidro NÃO protege: a luz do céu passa); a luz do
CÉU no lugar até 12 (pelo menos 3 blocos de corredor coberto até o céu aberto; a luz do céu crua não muda com a hora); a 16 ou mais de todo
jogador que não é espectador; a 2 ou mais de outra reserva; fora dos lugares recusados; e só então o chão do jogo
(`NaturalSpawner.isSpawnPositionOk` ON_GROUND e a caixa livre) e nada de fogo, lava nem fogueira acesa nos pés. A nota: a luz do céu
primeiro, depois a distância; o piglin dentro do disco do povoado e a luz de bloco ≥ 8 valem 1 de céu cada. O piglin passa pela porta de
1 × 2 (abre a de madeira); o hoglin (1,3965 de largura) e o wither (2,4 de altura) não: caverna, viaduto, garagem, metrô.

### 11.4 O despawn da noite (`DespawnDaNoite`)

Uma vez por segundo, na janela (12.000 a 23.459): o marcado fora do ALCANCE DE RASTREIO de todo jogador do mundo (o espectador incluído) sai.
O alcance é a conta do `ChunkMap.TrackedEntity.updatePlayer`, no plano: `min(getScaledTrackingDistance(clientTrackingRange × 16),
clamp(viewDistance, 2, 32) × 16)`: 128 o piglin, o hoglin e o wither, 160 o ghast, vezes a "distância das entidades"; 80 na distância de
renderização 5. Sai com ou sem a persistência, MENOS o nomeado, o amarrado, o montado e o que carrega alguém. Antes, o
`dropCustomDeathLoot` com o "pelo jogador" falso: cai só o equipamento de queda garantida (o que ele pegou do chão) e o inventário de 8 do
piglin; sem a tabela de loot, sem XP. O parado fora da simulação NÃO sai (a pergunta 14).

O despawn do JOGO segue, menos o sorteio: o `NoiteSemDespawnAoAcasoMixin` troca só o `this.random.nextInt(800)` do `Mob.checkDespawn`
(l. 691, o único `nextInt` do método) por 1 no marcado em fuga (o despawn ao acaso esvaziava o bairro DENTRO da distância de renderização:
a 11.7). O descarte do Pacífico (l. 677-678) e o dos 128 blocos (l. 685-687) ficam como no jogo (a revisão de 03/12/2026: antes, o método
inteiro era cancelado no HEAD e os dois caíam junto).

### 11.5 A presa (o criaturas)

A cada 20 tiques, sem presa e sem jogador percebido (`alvoVisto` falso), na ESPREITA ou na PROCURA, a criatura que não é a encenada, a contida
nem a do ENSINO (a CACADORA e a ESPREITADORA do diretor caçam; a posta à mão também), só no tipo do ermo: o mob da tag `do_nether` mais perto
numa caixa de 24 que ela VÊ (`Percepcao.veMob`: o alcance pela luz nos olhos DELE, a linha visual, o faro a 3), fora do abrigo (pela
posição), fora do raio de fogueira acesa (dele e dela) e, na ESPREITA, os dois fora da tela de todo jogador. A `MetaDaPresa` (a prioridade 3,
o MOVE e o LOOK: tira o rondar e a busca) vai à presa na velocidade da caça e golpeia pela linha do golpe, a 2,2, a cada 20 a 30 tiques,
sem aviso nem bote (a pergunta 13). A presa cai no tique em que ela percebe um jogador (o `canContinueToUse` relê a cada tique), quando a
presa se abriga ou morre, em 15 s, e na ESPREITA quando ELA entra na tela de alguém; depois, 10 s sem presa. O `getTarget()` não muda.
O mob do Nether não revida o pesadelo (as injeções); o pesadelo não morre: ele sempre vence.

### 11.6 Os comandos e as provas

- `/dd nether noite estado RAIO NOME` (o `noite.json`), `/dd nether noite relogio N|off`, `/dd nether noite despawn on|off`
  ([[05-ferramentas-de-teste]]); o `lab/mede_noite_nether.py` junta a série ([[01-ambiente]]).
- Os testes de unidade: `NoiteDoNetherTest` (terra, 6), `AbrigoDoNetherTest` (9; os 3 da revisão da busca: a chance de
  achar o cômodo de 5 × 5, a grade e a pista), `DespawnDaNoiteTest` (3), `RegraDaHoraTest` (1) (as Ruínas),
  `PresaTest` (3) e `AsDuasNoitesTest` (1) (o criaturas). Os 10 `GameTestsE4` (o dev; o 10º, da revisão de 03/12/2026: o revide do hoglin
  passa dos 100 tiques e o acuado conta do abrigo) e os roteiros `topo-nether-e4-*`.
- O `noite.json` traz o `uuid` de cada mob e os `removidos` (cada marcado que saiu do mundo na janela: o motivo do jogo, a causa da morte,
  onde, a distância ao jogador); o `lab/mede_noite_nether.py` segue a COORTE pelo UUID (a revisão de 03/12/2026).

### 11.7 O que o medido mostrou

Medido em 03/12/2026 (o ramo `topo-e4`, a semente 20261003, os roteiros `topo-nether-e4-*`; as saídas em
`C:/Users/pedro/.devilsden-build-topo-e4/run/saida/e4_*` e as cópias das rodadas em `rodada2-saida` a `rodada11-saida` ao lado).
**NÃO aprovado: a régua do pânico não passou** (a trava de coerência: os números vão ao dono). A revisão de 03/12/2026 (os 3 críticos) está
no fim desta seção; ela corrige números de cima (marcados com ⚑).

- **Os testes de unidade** (a vaga leve): o terra 41 de 41 (o `NoiteDoNetherTest` 6), o criaturas 198 de 198 (o `PresaTest` 3, o
  `AsDuasNoitesTest` 1), o nether das Ruínas 19 de 19 (o `AbrigoDoNetherTest` 6, o `DespawnDaNoiteTest` 3, o `RegraDaHoraTest` 1).
- **Os GameTests no cliente** (o `topo-nether-e4-gametests`, 01:04 a 01:09): **9 de 9**. O piglin se abrigou em 167 tiques (o céu do lugar
  12; nas rodadas de antes, 160 e 34 tiques); a presa escolhida no tique 60 (o piglin da rua, não o do túnel) e largada **4 tiques** depois
  do jogador à vista; o ghast subiu 31,6 blocos em 300 tiques (antes 21,7 e 29,5), sem alvo. Consertos dos TESTES no caminho (o chão de
  verdade do mundo: o piglin foi a um vão natural a 19 blocos; o piglin em fuga a mais de 16 blocos do jogador não revida, o alcance do jogo).
- **⚑ O despawn do jogo esvaziava o bairro à noite** (a 2ª rodada do pânico): dos 8 marcados a até 96 blocos em 12.000, 1 em 13.000, e o
  despawn da noite não tirou nenhum: o `Mob.checkDespawn` tira ao acaso (1 em 800 por tique) o mob a mais de 32 blocos parado há 30 s, DENTRO
  da distância de renderização. O conserto: o `NoiteSemDespawnAoAcasoMixin` (na fuga, o sorteio do jogo não roda). ⚑ A frase "a população
  a até 96 fica (22 a 23 de 12.300 a 13.000)" começava DEPOIS da perda (26 → 22 de 12.000 a 12.300, sem morte nem descarte contados): a
  revisão segue a coorte pelo UUID (abaixo).
- **O pânico** (a 5ª rodada, 01:14, na rotatória de uma metrópole; 20 piglins a mais postos a 16 a 64 blocos): dos **20** marcados a até 64
  em 12.000, abrigados **8 (40%) em 12.600** e **11 de 20 (55%) em 13.000** (⚑ antes escrito "61%", com a contagem do momento, 11 de 18,
  no denominador; a régua conta a coorte de 12.000) (a régua pedia 80%); a céu aberto fora os SEM_ABRIGO em 13.000: **2** pelo
  `canSeeSky` dos olhos (⚑ pelo ESTADO, fora do abrigo e fora os SEM_ABRIGO, eram 5, 3 deles parados na rua com a luz do céu 14 e 15; a
  régua pedia 0; 3 dos "abrigados" já estavam cobertos em 12.000 e não correram); a mediana até abrigar **9,3 s** (passa: ≤ 20), o p90 23,7 s; a luz do céu dos 14 abrigos: 0 (1), 9 (4), 10 (3),
  11 (4), 12 (2); a velocidade dos que fugiam: a mediana **3,05 blocos/s**, o máximo 4,93 (17 amostras). Na 4ª rodada (antes de 2 consertos:
  o piglin SEM_ABRIGO dentro da cidade andava ao centro, que era a própria praça aberta, e ficava; o preso no caminho esperava os 30 s),
  32% em 12.600 e 47% em 13.000, 6 SEM_ABRIGO parados na praça. O que falta: a busca de 12 colunas num raio de 16 não acha teto na praça
  aberta, e parte dos FUGINDO fica num caminho que não chega (o preso de 3 s os manda buscar de novo, a cada vez).
- **O despawn** (a 3ª rodada, 00:48): com a distância 12, o jogador a 160 blocos: **11 piglins e 1 ghast** saíram pelo despawn da noite e
  caiu **1 item** (o capacete de queda garantida do persistente); o **nomeado ficou**; de volta e com a distância 5 (o alcance 80): **0
  marcados a mais de 80** fora o nomeado; nenhum marcado sem nome fora do alcance de todos em nenhuma foto.
- **O amanhecer** (a 2ª rodada, 00:23): em 23.300, 10 de 13 abrigados; em 0 (24.000), **nenhum em estado da fuga** (10 DIA e 2 SAINDO); em
  600, todos DIA; o diretor voltou a pôr depois de 23.460 (os postos de 21 a 24 piglins).
- **Os pesadelos** (as criaturas do diretor no degrau 5, o jogador fechado no escuro): na 3ª rodada (os piglins a 8 a 20 do jogador, a
  tocha do kit na mão), **1 presa** escolhida pela espreitadora a 14,6 blocos, que 8 s depois achou o jogador a 2,5 blocos (a tocha): **0
  mortos**. Na 5ª (os piglins a 24 a 40, a mão vazia, 2 caçadas encenadas, depois dos consertos), **24 de 26 se abrigaram e 0 presas**: o
  abrigo protegeu, e a caça à presa no jogo **não foi vista matar** (a escolha e o largar estão provados no GameTest 7). No chão no fim: 1
  carneiro, 1 carvão, 2 gravetos.
- **O desempenho** (a 3ª rodada, 00:56; 51 e 54 marcados postos a até 30 blocos, o tique por 60 s): a média ao meio-dia 4,93 e 4,89 ms, no
  anoitecer (de 11.950 a 13.150) 4,11 e 4,57 ms, o p99 5,68 e 6,27 ms, o pior 8,6 e 51,4 ms (um tique, uma vez); o condutor: a média 0,022
  a 0,049 ms. ⚑ Essa medida NÃO valia: os pesadelos desligados (0 criaturas) e, dos 51 e 54 postos, só 26 e 39 no pico (as brigas de dia);
  "abaixo da base; passa" comparava cargas diferentes. ⚑ O pior do condutor nas rodadas de antes: 9,1 ms (o pânico), 8,1 ms (os pesadelos),
  4,65 ms (o desempenho), sempre no 1º minuto da noite (o aquecimento: o 1º lote de buscas). A medida que vale é a da revisão, abaixo.
- **O mundo de antes** (o `antigo_overworld_e4`, à noite): o relógio da noite não vale fora do tipo do ermo (nenhum estado da fuga,
  nenhum descarte, 0 presas).

**A revisão de 03/12/2026** (os 3 críticos; os consertos no código: o acuado do abrigo, a janela do revide, a geração das buscas, o preso
que vira SEM_ABRIGO, o ghast com a linha livre, o despawn do jogo só sem o sorteio, a tag da caça; as rodadas 02:00 a 02:12):

- **Os GameTests no cliente: 10 de 10** (01:46 a 01:51). O 10º novo: 150 tiques depois do golpe (o `getLastHurtByMob` já nulo) o hoglin
  em fuga segue com o jogador no `ATTACK_TARGET`; o jogador a ~5,7 do piglin ABRIGADO mas a ~32 do lugar dele não é alvo, e a até 6 do
  lugar é. O piglin se abrigou em 349 tiques; o ghast subiu 30,9 blocos; a presa caiu 4 tiques depois do jogador.
- **Os GameTests no servidor de testes (o `:dev:runGametest`, 03/12/2026): 246 de 246, em 2 rodadas** (04:00 e 04:01, a vaga1; o
  piglin abrigado em 805 e 28 tiques). No trem do 40º expresso (03:34) o `oPiglinAchaOAbrigo` falhou (245 de 246: SEM_ABRIGO, 17 buscas sem
  lugar) e a falha se repetiu numa rodada do ramo (03:49). A causa, medida: o critério estava certo (as 25 colunas do miolo do cômodo davam
  candidata, a luz do céu de 6 a 12, nenhum jogador, nenhuma reserva); o piglin errou as 3 primeiras buscas (12 colunas ao acaso num disco
  de 16: a chance de nenhuma cair no miolo de 5 x 5 a 10 blocos é de ~35%, contada por sorteio) e, SEM_ABRIGO, andou de 16 em 16 blocos
  para o povoado mais perto do mundo dos testes (a semente 0): a 18 blocos em 100 tiques, a 64 em 1.500. No cliente o mundo de verdade tem
  teto por perto. O conserto é do TESTE: um cercado de paredes de 2 sem teto em volta do chão limpo (o piglin fica a até ~17 do cômodo;
  cada busca de 5 em 5 s acha o miolo com 24% ou mais, do pior canto); o que ele prova não muda. ⚑ Fica para o dono: o piglin a 10 blocos
  de um abrigo erra as 3 buscas em ~35% das vezes e desiste para o povoado (os 12 e os 3 do `ParametrosDoNether` são PROPOSTA; a régua
  do pânico não passou).
- **O pânico, a 7ª rodada** (o jogador no lugar de sempre; a coorte pelo UUID: os **21** piglins a até 64 em 12.000): abrigados **13 de
  21 (61,9%) em 12.600** e **15 de 21 (71,4%) em 13.000** (a régua: 80%, **não passa**); fora do abrigo pelo ESTADO, fora os SEM_ABRIGO,
  em 13.000: **3** (a régua: 0, **não passa**); SEM_ABRIGO 3; **0 ausentes**: nenhum da coorte saiu do mundo (os 2 removidos à noite
  foram 1 piglin de fora da coorte descartado pelo sorteio do jogo em 12.000, ainda de DIA, a 60,7 blocos, e o ghast pelos 128 do jogo).
  Os 15 abrigados em 13.000 CORRERAM (nenhum tinha o lugar a até 2 blocos de onde estava em 12.000). A mediana até abrigar **5,55 s**
  (passa), o p90 22,3 s; a luz do céu dos 18 abrigos: 0 (2), 8 (3), 9 (4), 10 (1), 11 (3), 12 (5). Os parados 20 s ou mais fora do
  abrigo: **2** (um no telhado a y 153 por 36 s, um na rua a y 69 por 52 s, SEM_ABRIGO no fim). O condutor: a média 0,056 ms, o pior
  7,6 ms (o 1º minuto).
- **A 6ª rodada não vale para a régua**: o jogador foi levado em 12.000 a um ponto a 71 blocos do lugar de sempre (para a câmera) e o
  despawn do jogo dos 128 blocos (agora de volta) tirou 6 da coorte; 1 morreu de QUEDA (o piglin do telhado a y 121, `KILLED:fall`). Ela
  serviu para provar o destino pelo UUID (os `removidos`). A perda da 5ª rodada (4 de 26 de 12.000 a 12.300) não tinha o UUID e fica sem
  prova; o caminho visto na 7ª é o sorteio do jogo no mob ainda de DIA (a rampa de até 300 tiques: o mixin só vale num estado da fuga).
- **O jogador vê os piglins entrando? NÃO PROVADO.** A câmera do ponto A (6ª) ficou atrás de um telhado; a do lugar de sempre olhando o
  abrigo mais perto (7ª, a ~40 blocos) mostra a rua, mas o piglin fica com poucos pixels na foto de 960: não dá para contar quem entra.
- **O ghast na metrópole** (o roteiro do desempenho, 6 ghasts postos a 8 a 30 blocos): todos subiram e se afastaram (de y 66 a 75 para 98
  a 126, ~9 a 23 blocos em 5 s) até o despawn do jogo a 128 blocos; nenhum parado no ar (na 5ª rodada, antes do conserto, 1 ficou 900
  tiques em y 115).
- **O desempenho, a 4ª rodada** (os 59 postos 2 s antes de cada medida: 59 vivos na base e 59 em 11.880; o diretor pausado; o jogador em
  sobrevivência numa caixa de pedra 30 acima da rua): a base (30 s ao meio-dia) 5,87 e 4,92 ms de média (p99 10,1 e 6,3); o pico do
  anoitecer (60 s de 11.950) **5,85 e 5,36 ms** (p99 8,1 e 7,1; de 12.000 a 12.600, 6,15 e 5,41); o pior **20,6 e 61,0 ms**. ⚑ No
  anoitecer do jogo NÃO há pesadelos (o plano da noite põe a 1ª caçadora em ~16.240; 0 criaturas no pico): por isso a TARDE (os 59 de
  novo em 16.150, já em fuga, 60 s com as criaturas do diretor, a média 0,88 criatura): **5,98 e 6,26 ms** (p99 8,1 e 9,4), o pior **64,3** e
  11,4 ms; 0 presas escolhidas (a busca da presa roda; nenhuma achou mob fora do abrigo à vista). A fila: 25 e 20 buscas de uma vez em
  16.150 (44 a 47 BUSCANDO), vazia 30 s depois; no anoitecer, no máximo 7 BUSCANDO juntos (a rampa de 300 espalha). O condutor: a média
  0,04 a 0,08 ms, o pior 7,5 ms (o 1º minuto) e depois 0,29 a 0,54 ms. A régua (a média ≤ a base + 3 ms, o p99 < 50): passa nas duas
  rodadas. ⚑ Mas há 1 tique acima de 50 ms em 2 das 4 medidas da noite (61,0 no pico, 64,3 na tarde), e no mesmo minuto o pior do
  condutor foi < 0,6 ms: o custo veio de fora dele (sem o perfil do servidor, a causa não foi achada; a hipótese é o caminho do cérebro, o
  `MoveToTargetSink`, a partir dos `WALK_TARGET` repostos). Vai ao dono junto da régua.

**A revisão da busca (03/12/2026, 04:00 a 05:00; o ramo `topo-e4`)**: o pedido "um piglin perto de um abrigo válido quase sempre o acha",
sem mudar o critério do lugar (a 11.3). O código: a GRADE de passo 5, as PISTAS dos vizinhos, o SEM_ABRIGO que busca a cada 2 s e anda
para a pista, e a conferência do CAMINHO na conclusão (a 11.2; os números novos são PROPOSTA no `ParametrosDoNether`). As rodadas: a 9ª
(a grade e as pistas, sem a conferência), a 10ª e a 11ª (o código final); as cópias em `rodada9-saida` a `rodada11-saida`. O critério e a
conta são os mesmos de cima (a coorte de 12.000 pelo UUID, o `lab/mede_noite_nether.py`).

- **A conta da busca** (o `AbrigoDoNetherTest.aBuscaAchaOComodo5x5`, 40.000 sorteios do rumo e da posição; as 25 colunas do miolo servem):
  o cômodo de 5 × 5 com o centro a **10 blocos**: antes **29,3%** numa busca e 64,7% em 3 (erra as 3 em **35,3%**); agora **100%** numa
  (a grade de passo 5 tem uma coluna em todo quadrado de 5 × 5). A **16 blocos** (metade do cômodo fora do disco: o caminho de 256 nós não
  passa dos 16): antes **15,3%** numa e 38,7% em 3; agora **46,4%** numa e **83,7%** em 3 (o teto dessa densidade é ~12 colunas de 25).
  A busca lê de 30 a 34 colunas da grade (antes 12), mais 9 por pista.
- **A 9ª rodada mostrou o defeito seguinte**: dos **18** da coorte, abrigados **8 (44,4%) em 12.600** e **10 (55,6%) em 13.000**; fora do
  abrigo pelo estado 4; SEM_ABRIGO 2; ausentes 2 (1 descartado, 1 morto de queda). Os SEM_ABRIGO por não achar caíram (antes 3 piglins
  com 3 a 9 buscas sem lugar; agora só o do telhado a y 143, sem lugar a ±8 de altura), mas os FUGINDO que nunca chegavam subiram: 3
  parados 50 s no mesmo bloco com o lugar a 6 a 14 blocos. Um deles, lido no save: o PEITORIL de uma janela quebrada (o reboco em y 65 e
  as vidraças em y 66 e 67, em -2742 -4601): o piglin sobe no peitoril a caminho de um lugar do outro lado da parede e fica. No desempenho
  da 9ª, os FUGINDO foram de 4 a 12 para 18 a 30 e o tique do servidor subiu (a tarde 7,92 e **8,35 ms** contra a base 6,66 e 5,20: a
  2ª passa da régua de base + 3); o condutor ficou em 0,07 a 0,15 ms de média: o custo veio dos caminhos do cérebro.
- **Por isso a conferência do caminho** (o `createPath` e o `canReach` das 3 melhores, 2 por tique): na 10ª e na 11ª, de 254 e 315
  caminhos conferidos, **199 e 260 (78% e 83%) não chegavam**: o lugar com teto e céu ≤ 12 achado a até 16 blocos quase sempre fica do
  outro lado de uma parede ou num andar sem escada.
- **O pânico com o código final**, contra a 7ª rodada (antes: **21** da coorte, **61,9%** em 12.600, **71,4%** em 13.000, fora do abrigo
  pelo estado 3, SEM_ABRIGO 3, 0 ausentes, a mediana 5,55 s, o p90 22,3 s):

  | rodada | coorte | abrigados em 12.600 | em 13.000 | fora pelo estado (13.000) | SEM_ABRIGO | ausentes | mediana | p90 |
  |---|---|---|---|---|---|---|---|---|
  | 7ª (antes) | 21 | 13 (61,9%) | 15 (71,4%) | 3 | 3 | 0 | 5,55 s | 22,3 s |
  | 10ª (agora) | 19 | 13 (68,4%) | 13 (68,4%) | **0** | 2 | 4 | 1,8 s | 7,3 s |
  | 11ª (agora) | 23 | 13 (56,5%) | 14 (60,9%) | 1 | 5 | 3 | 1,68 s | 14,3 s |

  **A régua (80%) NÃO passa** em nenhuma; a de 0 fora do abrigo passa na 10ª e não na 11ª. A mediana e o p90 caíram (o lugar conferido
  chega). O que segura a régua agora não é a busca: (1) os **ausentes** (4 e 3): todos DESCARTADOS (o motivo do jogo), de 38 a 69 blocos do
  jogador, com o relógio entre 12.010 e 12.210, vistos pela última vez em DIA (dentro da rampa de até 300 tiques: o sorteio do despawn do
  jogo, 1 em 800 por tique, no mob parado antes de a fuga dele começar; o mixin só vale num estado da fuga; na 7ª foram 0); fora deles, 13 de 15 (86,7%) e 14 de 20 (70%); (2) os SEM_ABRIGO sem lugar que
  chegue: os do telhado (y 106 e 153) e os da rua parados 20 s ou mais (5 na 10ª, 7 na 11ª). Vai ao dono: o despawn do mob de DIA no
  crepúsculo e o telhado sem descida.
- **O desempenho com o código final** (a 10ª, o mesmo roteiro da 4ª de cima): a base 5,99 e 5,21 ms; o pico do anoitecer **5,51 e 5,54**
  (p99 7,8 e 7,6; o pior 25,4 e 50,3); a tarde **6,14 e 5,76** (p99 19,1 e 8,7; o pior 50,0 e 11,7). A régua (a média ≤ a base + 3, o p99
  < 50) passa; 1 tique de 50,0 e 1 de 50,3 ms (antes 61,0 e 64,3). Os abrigados no minuto: 13, 18, 28 e 31 de 48 a 56 (antes 12, 12, 7 e
  25 de 49 a 58). **O condutor ficou mais caro**: a média 0,12 a 0,33 ms (antes 0,04 a 0,08), o pior **5,8 ms** no 1º minuto (antes 7,5)
  e **2,2 a 2,6 ms** depois (antes 0,29 a 0,54): as conferências de caminho, no máximo 2 por tique. No pânico, o pior do condutor no 1º
  minuto: **9,6 e 10,8 ms** (antes 7,6), a média 0,14 e 0,16 ms.
- **Os testes**: o nether das Ruínas 22 de 22 na vaga leve (o `AbrigoDoNetherTest` 9). O `:dev:runGametest` (a vaga1): na 1ª e na 2ª
  rodada, 245 de 246: o `GameTestsE2.oPiglinQueVesteFicaPersistente` com o piglin nascido de peitoral de OURO (o equipamento sorteado do
  jogo pelo random do mundo, que a busca nova também gasta; o de ferro ficou no chão); o conserto é do TESTE (o encaixe do peito vazio
  antes, como o GameTest 5 da etapa 4; a medida não muda). Depois: **246 de 246 em 2 rodadas** (04:52 e 04:53; o piglin do
  `oPiglinAchaOAbrigo` abrigado em 54 e 70 tiques). O tique lento do condutor no servidor de testes (63 a 79 ms, 2 vivos) já existia
  antes da revisão (os logs das 03:39, 04:00 e 04:01). Na 1ª rodada do `topo-e5` com o `topo-e4` (03/12/2026 06:16, 260 de 262), o
  `GameTestsE4.oDespawnSoltaOQuePegou` caiu no mesmo sorteio, na cabeça: o piglin nasceu de capacete de OURO (o log `[e4_despawn]`:
  `1 golden_helmet`; o `Piglin.canReplaceCurrentItem` não troca o ouro pelo ferro); o conserto é do teste (o encaixe da cabeça vazio
  antes). Na mesma rodada o `oGhastSobe` subiu 14,9 blocos em 300 tiques (pede 16); nas 2 seguintes, 28,9 e 28,6. A subida do ghast é
  sorteada pelo UUID (24 a 40 acima do chão), e o teste ganhou a trilha no log `[e4_ghast]` (a posição e o ponto a cada 30 tiques) para
  a próxima falha; a asserção não mudou.

## 12. A retexturização dos mobs do Nether (o Topo do Nether, 03/12/2026)

> O pedido: `docs/design/estudos/topo-do-nether/00-pedido.md`, "O pedido da retexturização das criaturas" ("Pode começar pela versão
> completa", 03/12/2026). A especificação, com as 20 correções dos críticos: `docs/design/estudos/topo-do-nether/06-retexturizacao-especificacao.md`.
> Os sons ficaram fora; desde 05/12/2026 os do ElevenLabs trocam os do jogo (a seção 14). Esta seção descreve o ramo `tex-base` (a base e o piglin); o ghast, o hoglin e o wither skeleton escrevem as
> suas (12.3 a 12.5) nas frentes paralelas. Nada está no main.

### 12.1 A base

- **Os renderizadores do jogo continuam, com modelos NOSSOS.** O `RegistroDoNether.registrar()` (chamado no
  `DevilsDenCriaturasClient`, depois do `SustoNaTela`) chama o `registrarPiglin()`, o `registrarGhast()`, o `registrarHoglin()` e o
  `registrarWither()`, cada um delegando ao `Registro<Criatura>` do pacote dele (`client/nether/<criatura>/`); os 3 últimos nascem
  vazios. Cada renderizador nosso é posto pelo `EntityRendererRegistry` da Fabric no lugar do do jogo, herda do do jogo e assa a NOSSA
  `LayerDefinition` (registrada pelo `EntityModelLayerRegistry`, que recusa a mesma camada duas vezes), com os nomes de partes que o
  modelo do jogo exige; as partes novas (`dd_*`) são FILHAS das do jogo, então a animação, o item na mão, a armadura e o que vai na
  cabeça continuam os do jogo.
- **A variação pelo UUID** (`nether/aparencia/VariacaoDoNether`, no `main`, sem classe do cliente): `mistura(uuid, sal)` é o
  finalizador do SplitMix64 sobre `msb ^ rotl(lsb, 29) ^ (sal.hashCode() × φ64)`, mais uma rodada; `unidade`, `indice`, `chance` e
  `faixa` partem dela. Um sal fixo por traço (`"piglin/presas"`...). Nada vai à rede nem ao save: o mesmo mob tem a mesma cara em todo
  cliente e no servidor (o `/dd tex vitrine` usa a mesma conta). Os valores de 5 UUIDs estão gravados no `VariacaoDoNetherTest`: mudar a
  conta muda a cara dos mobs em todos os saves.
- **As partes que ligam e desligam** (`client/nether/PecasLigaveis`): cada parte nossa é registrada com a pose do molde (`storePose`), os
  vértices e se é opcional; o `zerar()`, a cada quadro, volta TODAS à pose, à escala 1 e ao visível padrão (a correção 5: o modelo é um
  só para todos os mobs do tipo, e o que um indivíduo mexe não pode vazar para o próximo).
- **O último desenho** (`client/nether/EstadoDoDesenho`, a interface que cada renderizador nosso implementa): a textura, a variante, as
  partes, a expressão, os cubos e os vértices do último quadro de cada entidade; o `/ddc tex estado` lê daí.
- **As texturas** (`client/nether/TexturasDoNether`): `devilsden_criaturas:textures/entity/nether/<criatura>/<criatura>_NN.png`, geradas
  pelo `lab/gera_texturas_nether.py` ([[01-ambiente]]): do ZERO por código (o ruído de semente fixa, as formas, a paleta), na UV dos
  NOSSOS modelos; nenhum PNG da Mojang é lido (o pytest prova). As cores estão pelo nome e pelo número na especificação, 3.2.
- **Só para as fotos** (`client/nether/AparenciaForcada`): a variante, a expressão e a textura trocada, por tipo; vazia, não faz nada.
  Os comandos que a mexem (`/ddc tex variante` e `/ddc tex expressao`) estão no mod dev ([[05-ferramentas-de-teste]]).
- **O medidor** (`client/MedidorDoDesenho`, 2.11): o `ligado()` ficou público e ganhou o `contarNether(tipo, nanos, vértices)`; a cada
  10 s, com o arquivo `devilsden_medir_criaturas` na `run`, a linha `[devilsden_criaturas] o desenho do Nether (N quadros): X ms por
  quadro; piglin ...` (o tempo do `render` do nosso renderizador, as chamadas por quadro e os vértices pela conta).
- **O medido** (03/12/2026): o `tex-desempenho` (a laje em y 200, a câmera parada, a distância 12, 854 × 480, sem
  o VSync e sem o teto; a máquina SOZINHA pelo `maquina_sozinha.sh`, 20:45 a 21:11) no worktree do main `eb89fa61` (o desenho do jogo) e
  no `tex-base` (o nosso), com o pacote (`-Pdevilsden.render=sodium` e `=iris` com o degrau alto). O quadro em ms (a mediana / o p99):

| piglins na tela | main, Sodium | tex-base, Sodium | main, Iris | tex-base, Iris |
|---|---|---|---|---|
| 0 | 0,39 / 1,53 | 0,39 / 1,59 | 6,62 / 7,83 | 6,49 / 7,73 |
| 12 | 0,79 / 2,19 | 0,82 / 2,13 | 6,91 / 9,93 | 6,61 / 10,59 |
| 24 | 1,04 / 2,34 | 1,23 / 2,61 | 7,33 / 10,86 | 7,32 / 11,16 |
| 48 | 1,65 / 2,93 | 1,97 / 3,38 | 8,07 / 13,93 | 7,86 / 14,20 |
| 60 | 1,95 / 3,31 | 2,20 / 3,57 | 8,50 / 15,55 | 8,41 / 15,43 |
| a cidade cheia (48 piglins, 3 ghasts, 4 hoglins, 4 withers) | 2,09 / 3,52 | 2,17 / 3,64 | 8,57 / 15,58 | 8,58 / 15,12 |

  Com 60 piglins, o nosso custa **+0,25 ms na mediana e +0,26 ms no p99 com o Sodium** (494 → 439 FPS) e nada que se separe do ruído
  com o Iris (−0,09 e −0,12 ms; a placa manda): **a régua da especificação (+1,0 ms na mediana, +2,0 ms no p99) passa nos dois.** O
  `MedidorDoDesenho` (o `render` inteiro do nosso, o do jogo dentro): com o Sodium, 50 a 60 piglins desenhados por quadro em **1,04 a
  1,25 ms** (~21 µs por piglin); com o Iris, 100 a 120 desenhos por quadro (a passada da sombra desenha de novo) em **3,4 a 4,1 ms**
  (~34 µs por desenho). ⚑ Este número passa da régua "≤ 2,5 ms por quadro" da especificação, que não contava a passada da sombra; o
  main não tem o medidor do Nether para comparar, e o quadro inteiro não mudou: a decisão fica com o dono (a pendência da 12.2).

### 12.2 O piglin

> O piglin foi feito em 03/12/2026 (o commit e7031167) e REFEITO no mesmo dia pelo ajuste do crítico de arte (as 10 correções; o
> motivo dele: "à primeira vista a criatura ainda é o homem-porco rosa do jogo com manchas vermelhas"). O ajuste foi conferido nas
> fotos e fechado em 04/12/2026. Esta seção descreve o estado depois do ajuste; o que mudou está em "O ajuste do crítico", abaixo.

- **O desenho** (`client/nether/piglin/`): o `RenderizadorDoPiglin extends PiglinRenderer` com a `CamadaDoPiglin` (128 × 64), registrado
  para o `PIGLIN` e o `PIGLIN_BRUTE` (cada um com as camadas de armadura dele); o `ZOMBIFIED_PIGLIN` continua o do jogo (não nasce no
  ermo; a pergunta 13.2 ao dono). A malha nasce do ZERO com os 14 nomes que o `PiglinModel` e o `PlayerModel` exigem (`head` com
  `left_ear` e `right_ear`; `hat`, `ear` e `cloak` vazios; o corpo, a jaqueta, os braços, as mangas, as pernas e as calças nas medidas
  e nos pivôs do jogo), para nenhuma UV do jogo sobrar. As orelhas do jogo viram pivôs vazios e as nossas (a inteira e a rasgada) são
  filhas deles: acompanham o balanço do `setupAnim`.
- **As partes novas** (a tabela na especificação, 4.1, e o `UV` do `lab/texturas_nether/piglin.py`, que é o espelho da `CamadaDoPiglin`):
  o focinho; a BOCA LARGA: a goela (um plano de 8 × 4 de Preto-fuligem, no fundo), a fileira de cima (um plano de 8 × 3 pendurado
  debaixo do focinho) e a mandíbula (8 × 2 × 3, a dobradiça atrás), com a fileira de baixo (8 × 3), as presas e os tocos como filhos,
  que abrem com ela; as 2 sobrancelhas como o OSSO DA TESTA (4 × 1 × 1, metade enterrada: sai 0,5); o tumor (3 × 4 × 4, sai 2,5 do
  lado da cabeça); a estaca (2 × 2 × 16, atravessada no tronco: sai 6 de cada lado); a tanga (um plano); a ombreira no braço de fora
  da arma (pelo `getMainArm()`). As presas do jogo saíram.
- **O tipo do desenho:** o `PlayerModel` do jogo desenha o piglin com o `RenderType.entityTranslucent`; com o Iris, a cabeça contra o
  céu SUMIA (as fotos de 03/12/2026, 20:28). O `getRenderType` do nosso devolve o `entityCutoutNoCull` (o do zumbi e do esqueleto do
  jogo, também sem o descarte das faces de trás): o plano de 1 face aparece dos dois lados e o alfa 0/255 recorta. O invisível e o
  contorno seguem os do jogo.
- **O que o UUID decide** (`AparenciaDoPiglin`, PROPOSTA, a pergunta 13.6): a textura (12 = 4 peles × 3 roupas); as presas (as duas 55%,
  uma quebrada 30% com o lado sorteado, nenhuma 15%); a orelha rasgada (30% de cada lado); o tumor (25%; o lado, e o deslocamento y ±1,5
  e z ±2); a estaca (15%; o lado); a ombreira (30%); a tanga (40%); as mangas (70%); a mandíbula em repouso (0,05 a 0,20 rad), torta (o
  `zRot` ±0,12) em 25%; as sobrancelhas (−0,15 a +0,25 rad, cada uma). Medido em 100.000 UUIDs: ≥ 4.000 combinações discretas e a mais
  comum ≤ 1%.
- **O bruto** (`AparenciaDoPiglin.deBruto`, desde o ajuste): as mesmas contas e, por cima, a textura dele (as 4 da couraça R4, uma por
  pele: o arquivo `12 + textura ÷ 3`, os `piglin_13` a `piglin_16`), a mandíbula maior (a escala de 1,15 a 1,35 do indivíduo, pelo pivô:
  os dentes e as presas crescem junto) e SEMPRE uma peça que quebra a silhueta (a estaca em 55%, senão o tumor). Na textura, 2 feridas
  a mais, 3 a 4 costuras (o piglin 1 a 2) e 4 a 6 cicatrizes (o piglin 0 a 2).
- **As 16 texturas** (o `lab/texturas_nether/piglin.py`): a variante i (de 0 a 11) tem a pele i ÷ 3 e a roupa i mod 3; as 4 do bruto
  têm a pele e a R4. As peles e a distância de cor (ΔE CIEDE2000) de cada uma à pele do piglin do jogo, **#D59574 (213, 149, 116)**
  (a mediana da cabeça dele, lida do jar do cliente SÓ para medir, na `delta_das_peles`; nenhum pixel do jogo entra na nossa):

  | a pele | o hex | o RGB | a luma | o ΔE ao jogo | as variantes |
  |---|---|---|---|---|---|
  | Lívido-arroxeado | `#64586E` | (100, 88, 110) | 92,1 | **36,8** | 0 a 2 e o bruto `piglin_13` |
  | Verde-pútrido | `#626C54` | (98, 108, 84) | 104,1 | **34,1** | 3 a 5 e o `piglin_14` |
  | Cinza-azulado-morto | `#5C646C` | (92, 100, 108) | 98,9 | **35,3** | 6 a 8 e o `piglin_15` |
  | Pardo-necrosado | `#604A42` | (96, 74, 66) | 78,1 | **35,6** | 9 a 11 e o `piglin_16` |

  Entre elas, o ΔE vai de 13,4 (o Lívido-arroxeado e o Cinza-azulado-morto) a 29,8 (o Lívido-arroxeado e o Verde-pútrido). As de ANTES do
  ajuste, medidas pela mesma conta: Rosa-cadáver `#A8706C` (168, 112, 108) **16,4**, Pardo-sujo `#86624E` (134, 98, 78) **21,8**,
  Cinza-rosado `#8C7A77` (140, 122, 119) **19,4** e Vermelho-queimado `#7A3B31` (122, 59, 49) 35,2. A régua do pytest: cada pele a
  ≥ 25 do jogo e ≥ 10 entre si. As roupas: R1, os trapos de Pano-cinza-sujo `#55504A` (85, 80, 74) com buracos e as mangas e as calças
  cortadas; R2, o colete de Couro-podre `#3E2A1C` (62, 42, 28) aberto, com as tiras em X e a fivela de Ouro-sujo `#8A7330` (138, 115,
  48); R3, a cota de faixas de Ferrugem `#6B3A1F` (107, 58, 31) e Couro-podre, com os rebites (`#7B4324`, (123, 67, 36)), o anel de
  Ouro-sujo num braço e as joelheiras; R4 (o bruto), a couraça de couro escuro `#2B1D14` (43, 29, 20) com 2 placas de Ferrugem no
  peito, a placa grande nas costas, o cinto com a fivela de Ouro-sujo, os braços NUS e as joelheiras.
- **O rosto** (em cada textura, pela semente): os 2 olhos de **3 × 2** texels com a órbita funda de Preto-fuligem `#1A1414` (26, 20, 20)
  em volta, cada um de um tipo: o olho de bode (Pus-sujo `#9C8A3A` (156, 138, 58) com a pupila em fenda de Preto-fuligem), o injetado
  (Branco-osso `#D9D0B9` (217, 208, 185) riscado de Vermelho-ferida `#8E1B1B` (142, 27, 27)), o vazio (a órbita oca com a borda de
  Carne-viva `#B04A4F` (176, 74, 79)) e o inchado (a pálpebra de Carne-viva com a fenda de Vermelho-sangue-seco `#4E0E0E` (78, 14,
  14)); a gengiva de Gengiva-escura `#5E1A26` (94, 26, 38); os DENTES: as 2 fileiras serrilhadas de 8 colunas, cada dente de 1 texel, as
  alturas desiguais (o vizinho nunca da mesma), as falhas (o alfa 0: a goela aparece) e os podres de Dente-podre `#6F5E33` (111, 94,
  51) em ~25%; os sãos de Dente-amarelado `#CDBB8A` (205, 187, 138), e o dente ALTO com a raiz de Dente-podre (o conserto de 04/12/2026,
  abaixo). De 11 a 16 dentes por textura (o `piglin_01`, 8 + 8 = 16; o `_02`, 7 + 7; o `_04`, 7 + 6); a 2× (só no mod dev) tem 16 por
  fileira. As narinas (a rasgada em 1 de cada 3), o brinco de Ouro-sujo em metade.
- **As feridas** (desde o ajuste): POUCAS e grandes, de forma lida, uma por face: 1 a 2 na cabeça e 3 a 4 no corpo (o bruto 5 a 6), cada
  uma o corte (o talho de 3,5 a 7 texels com o miolo de 1 pixel e a borda de Carne-viva), o buraco (o miolo de Preto-fuligem de 2 a 3
  texels com o anel de Carne-viva) ou o osso exposto (a carne aberta de Vermelho-ferida com 1 a 2 texels de Branco-osso no meio); o miolo a ≥ 36 de luma da pele (a régua é 30); metade escorre o Vermelho-sangue-seco para baixo, de 1 a 4
  texels. Mais as costuras (a cicatriz reta com os pontos de Preto-fuligem a cada 2 texels), as cicatrizes finas e as pústulas de Pus-sujo.
- **As expressões** (`ExpressaoDoPiglin`): o calmo (a mandíbula no repouso, respirando: + 0,03 · sen(t · 0,08)); o agressivo (o
  `isAggressive()` ou a pose de golpe ou de besta: a mandíbula escancarada a **0,62** com o tremor 0,06, as sobrancelhas franzidas
  +0,35 e BAIXADAS 0,6 sobre os olhos); o pânico (a MESMA conta do servidor, `NoiteDoNether.emPanico(uuid.hashCode(), dayTime)`, só no
  mundo do ermo: os dentes batendo, 0,28 + 0,10 · sen(t · 2,6), 0,50 correndo; a boca TORCE para o lado, o `zRot` a mais de 0,16; as
  sobrancelhas SOBEM 1,0, o ângulo −0,35). O agressivo vence. Os limites: a mandíbula de 0 a 0,70 e a sobrancelha ±0,50 (o
  `ExpressaoDoPiglinTest` mede que a ponta de fora nunca passa do contorno da cabeça). A troca se suaviza pelo TEMPO (a fração
  1 − e^(−Δt/2), em tiques: 95% em 6 tiques em qualquer FPS); o estado (a mandíbula, as sobrancelhas, a altura e a torção) fica num
  `WeakHashMap` por entidade dentro do renderizador.
- **A conta dos vértices:** o piglin do jogo, 16 cubos = 384; o nosso, de **372** (15 cubos e 3 planos) a **544** (22 cubos e 4 planos,
  +42%); o teto é o `AparenciaDoPiglin.TETO_VERTICES` = 544 (era 540 antes da goela). O desempenho NÃO foi medido de novo: a goela é 1
  plano (4 vértices), e a medida da 12.1 (+0,25 ms na mediana com 60 piglins) continua a referência.
- **Os testes:** o `VariacaoDoNetherTest`, o `AparenciaDoPiglinTest`, o `ExpressaoDoPiglinTest` e o `TexturasDoPiglinTest` (17, no
  `:criaturas:test`); o `lab/test_texturas_nether.py` (14: entre eles, o `test_dentes_finos_e_muitos`, ≥ 5 dentes de 1 pixel por fileira
  com alturas desiguais, e o `test_peles_longe_do_piglin_do_jogo`, as réguas de ΔE acima).
- **O medido no jogo** (04/12/2026, depois do ajuste): as rodadas `tex-piglin`, `tex-comparar-escala` e `tex-piglin-cidade` (05:55 a
  06:02) e as cópias `-shader` com o Iris (06:02 a 06:11), e a `tex-piglin-jogo` no `wt-tex-ref` (o main eb89fa61, 05:42) e no
  `tex-base` (05:53), sem nenhuma linha de "Missing texture" nem de "Failed to load" nos logs. O `/ddc tex estado` (05:36 e 05:37):
  de dia, **27 de 27** piglins com o renderizador nosso, as **12 variantes**, **0 texturas do jogo**, os vértices na média 400 e no
  máximo **544** (o teto); os brutos com as texturas 13 a 16 e no máximo 520; à noite, 31 de 31 piglins e 5 de 5 brutos; com a IA,
  7 de 7 e 5 de 5 (o wither skeleton, a frente 12.5, ainda o do jogo). As pranchas, com as cores pelo nome e pelo número, na pasta
  `docs/design/estudos/topo-do-nether/`: `tex-piglin-prancha.jpg` (as 12 de dia e o máximo), `-rostos` (os 3 estados de 3 variantes,
  com a contagem dos dentes), `-shader`, `-armados`, `-noite` (a laje e a cidade sem lanterna), `-comparar-escala` (a 1× contra a 2×),
  `-bruto`, `-jogo` (o do jogo ao lado do nosso) e `-texturas` (as 16 planificadas).

#### O ajuste do crítico de arte (03/12/2026, conferido nas fotos em 04/12/2026)

| # | a correção do crítico | o que se fez |
|---|---|---|
| 1 | a boca com 2 ou 3 placas chatas ("dentes de castor") | **feita**: a boca larga, a goela escura atrás, as 2 fileiras serrilhadas de 8 dentes de 1 texel; a contagem na legenda da prancha dos rostos |
| 2 | os olhos de 2 × 2, "pontinhos" | **feita**: 3 × 2 com a órbita funda de Preto-fuligem e os 4 tipos de contraste forte. **Não feita** a camada de olhos que brilham no escuro: o crítico a pôs como PROPOSTA ao dono, e mexe na leitura do medo à noite (a mesma pergunta do olho leitoso do hoglin) |
| 3 | a pele no rosa do jogo; com o Iris, pêssego | **feita**: as 4 peles lívidas e pútridas, todas a ΔE ≥ 34 do jogo (a tabela acima) |
| 4 | as sobrancelhas de "emoji bravo" | **feita**: o osso da testa na cor da pele, saindo só 0,5; a ponta de fora nunca passa do contorno (medido no teste) |
| 5 | as feridas viraram ruído | **feita a 1×**: poucas e grandes (o corte, o buraco, o osso, a costura). **Recusada** a troca para a 2×: a densidade é a pergunta 13.1 ao dono, com a prancha `tex-piglin-comparar-escala.jpg` como prova; o agente não escolhe por ele |
| 6 | as 3 expressões quase iguais | **feita**: o agressivo a 0,62 com as sobrancelhas baixadas; o pânico com os dentes batendo, a boca torta e as sobrancelhas no alto |
| 7 | o bruto igual ao piglin | **feita**: a couraça R4 (as texturas 13 a 16), a mandíbula de 1,15 a 1,35, sempre a estaca ou o tumor, mais feridas, costuras e cicatrizes; a prancha `tex-piglin-bruto.jpg` |
| 8 | a estaca, o tumor e a orelha rasgada não se veem | **feita**: a estaca 2 × 2 × 16 (era 1 × 1 × 7) e o tumor 3 × 4 × 4 (era 2 × 3 × 3); as fotos do máximo de frente, de 3/4 e de lado |
| 9 | falta o piglin do jogo ao lado; falta a cidade à noite | **feita** sem o shader: o roteiro `tex-piglin-jogo` rodou no worktree do main (`wt-tex-ref`, eb89fa61) e no `tex-base`, a prancha `tex-piglin-jogo.jpg`; o `tex-piglin-cidade` (e o `-shader`) na prancha da noite. **Não rodada** a cópia `tex-piglin-jogo-shader` (a economia de 04/12/2026) |
| 10 | não mexer no desempenho, nas camadas e no `entityCutoutNoCull` | **cumprida**: nada disso mudou; os vértices remedidos pelo teste (o teto 544) e pelo `/ddc tex estado` |

- **O conserto achado nas fotos (04/12/2026):** na rodada das 00:48, de perto, cada fileira de dentes lia como uma BARRA creme com 4
  fendas, não como 8 dentes: com as alturas de 1 e 2 texels alternando, a linha de base dos 8 dentes vizinhos ficava toda de
  Dente-amarelado. O `_fileira` passou a pintar a RAIZ do dente alto (o texel junto da gengiva) de Dente-podre: a base alterna claro e
  escuro e a ponta, cheio e vazio, e cada dente aparece sozinho (a rodada das 05:34). Nenhum sorteio mudou (a raiz não gasta o gerador):
  as mesmas caras, só os dentes mais legíveis.
- **O conserto da pele com o shader (04/12/2026):** na rodada `tex-piglin-shader` das 05:44, o Lívido-arroxeado da 1ª versão do ajuste,
  `#705C6C` (112, 92, 108), ΔE 32,8 do jogo, ainda lia ROSA-malva de perto com o Iris (o vermelho acima do azul; o shader aquece e
  satura): a mesma queixa 3 do crítico. Passou a `#64586E` (100, 88, 110): o azul acima do vermelho, o violeta acinzentado; o ΔE ao
  jogo subiu a 36,8 e o menor entre as peles ficou em 13,4 (a régua é 10). Mudou só a pele das variantes 0 a 2 e do `piglin_13`
  (as feridas dessas 4 se sortearam de novo: o miolo depende da luma da pele); os dentes, a mesma contagem.
  Na rodada das 06:02 com o Iris, a pele das variantes 0 a 2 lê LILÁS de perto (não mais o rosa-pêssego do jogo; ao lado do do jogo, a
  prancha `tex-piglin-jogo.jpg`), mas ainda clareia sob o céu vermelho: as 2 voltas de conserto deste ajuste acabaram aqui; puxar mais
  para o cinza fica para o dono julgar nas pranchas.

### 12.3 O ghast

A frente do ghast escreve abaixo desta linha.

- **O desenho** (`client/nether/ghast/`): o `RenderizadorDoGhast extends MobRenderer<Ghast, GhastModel<Ghast>>` com a `CamadaDoGhast`
  (128 × 64 declarado; o PNG tem 256 × 128, 2 pixels por unidade, porque o ghast é desenhado 4,5 vezes maior), registrado para o `GHAST`
  pelo `RegistroDoGhast`. O `GhastRenderer` do jogo assa a camada do jogo fixa: por isso o nosso herda do `MobRenderer` e repete o que ele
  faz (a sombra 1,5, o `scale` 4,5 e a textura do "atirando" no `isCharging()`). O `GhastModel` do jogo continua mexendo os tentáculos. A
  malha nasce do ZERO com o `body` e os `tentacle0` a `tentacle8` (filhos da RAIZ, nas posições do jogo e com os comprimentos do jogo:
  o `RandomSource.create(1660L).nextInt(7) + 8` dá 8, 13, 9, 11, 11, 10, 12, 9 e 12, escritos por extenso na camada e conferidos pelo
  `AparenciaDoGhastTest` com o `java.util.Random`, o mesmo gerador). No jogo, os 9 tentáculos usavam a UV do corpo; os nossos têm um lugar
  cada um na textura, em (8k, 32). O tipo do desenho é o do `GhastModel` do jogo, o `entityCutoutNoCull` (o problema do piglin com o Iris
  não acontece aqui: as rodadas com o shader mostraram o ghast inteiro).
- **As partes novas** (filhas do `body`, menos a ponta, que é filha do tentáculo; refeitas em 04/12/2026 pelas correções do crítico de
  arte, a revisão no fim desta seção): a **mandíbula** 14 × 4 × 9 (a dobradiça DENTRO do corpo, em y 5 e z −2; fechada, ocuparia y 5 a 9
  e z −11 a −2, 3 unidades para fora da frente). Ela NUNCA fica fechada: em repouso, de 0,28 a 0,40 rad, o queixo pesado sai ~2,6
  unidades para a frente e desce ~3 abaixo do corpo (a silhueta de perfil muda contra a do ghast do jogo), e a boca fica sempre
  entreaberta. Os **dentes** em 3 planos de 1 face: os **de cima** (14 × 4, pendurados no rosto em z −8,15, a 0,15 da face: não
  coplanar), cuja ponta entra atrás do queixo; os **de baixo** em 2 fileiras DE PÉ na borda de cima da mandíbula (acima dela, nenhum
  plano dentro de caixa): a da frente (14 × 3, 0,6 atrás da frente do queixo) e a de trás (13 × 3, 1,8 atrás, deslocada 0,4 para o lado:
  a fileira torta). Os **3 tumores** (a mesma caixa 5 × 5 × 3, metade enterrada, a profundidade virada para fora: o 1 no flanco, o 2 no
  alto, o 3 nas costas), com a escala da parte de 0,6 a 1,0 e o deslocamento de ±1,5 pela face. Os **2 feixes de ossos** (cada um com 3
  ossos 2 × 2 × 5 saindo do mesmo ponto, como costelas, 4 unidades para fora: o flanco do outro lado e as costas; os 3 do feixe dividem
  a área da textura). A **ponta rasgada** de cada tentáculo (a caixa 2 × 3 × 2 inflada em 0,2 sobre as 3 últimas unidades, torta para um
  lado nos pares e para o outro nos ímpares; o tentáculo continua do tamanho do jogo). As 9 pontas usam a MESMA área da textura, (72, 48).
- **O que o UUID decide** (`AparenciaDoGhast`, PROPOSTA, as perguntas 13.7 e 13.8): a textura (12 = 6 famílias × 2 padrões de buracos);
  a ponta rasgada (25% em cada tentáculo, à parte); os tumores (0, 1, 2 ou 3: 25/35/25/15%; quais, pelo sal `ghast/tumores_quais`; cada um
  presente em ~43%); os feixes de ossos (0, 1 ou 2: 50/35/15%; cada um em ~32,5%); o tamanho do desenho (de 0,92 a 1,08, só o desenho: a
  caixa de colisão é a do jogo); o ângulo das pontas (0,20 a 0,55 rad); a mandíbula em repouso (0,28 a 0,40 rad; até 03/12/2026, 0,03 a
  0,12, que não se percebia). Medido em 100.000 UUIDs: ≥ 4.000 combinações discretas e a mais comum ≤ 1%.
- **A mandíbula** (`AparenciaDoGhast.mandibula`): o calmo, o repouso do indivíduo + 0,03 · sen(t · 0,07) (o respirar lento); o atirando
  (o `isCharging()`, ou o `/ddc tex expressao ghast atirando`), 0,8 + 0,04 · sen(t · 0,9) (o renderizador limita a 0,95). A troca se
  suaviza pelo TEMPO, com a conta do piglin (1 − e^(−Δt/2), em tiques), num `WeakHashMap` por entidade dentro do renderizador.
- **As 24 texturas** (o `lab/texturas_nether/ghast.py`; o `ghast_NN.png` e o `ghast_NN_atirando.png`): a variante v tem a família v ÷ 2 e o
  padrão v mod 2 (o par: 6 a 9 buracos grandes, de 3,5 a 6 texels; o ímpar: 10 a 14 pequenos, de 2 a 4). **As famílias** (o nome, o hex,
  o RGB e a luma Rec. 709):

| família | hex | RGB | luma | a borda dos buracos |
|---|---|---|---|---|
| Preto-carvão | `#1E1A1A` | (30, 26, 26) | 27 | Carne-viva `#B04A4F` e os tons claros dela (× 1,3 `#E56067`, × 1,45 `#FF6B73`) |
| Roxo-hematoma | `#4F2840` | (79, 40, 64) | 50 | a Carne-viva e os tons claros dela |
| Vermelho-escuro | `#9B2A26` | (155, 42, 38) | 66 | a Carne-viva clara (× 1,3 e × 1,45) |
| Carne-viva-pálida | `#A4464C` | (164, 70, 76) | 90 | a Carne-viva clara (× 1,45, `#FF6B73`, luma 139) |
| **Ocre-podre** (04/12/2026) | `#9C7533` | (156, 117, 51) | 121 | a Carne-viva escura (× 0,7, `#7B3437`, luma 67) |
| **Verde-bile** (04/12/2026) | `#869148` | (134, 145, 72) | 137 | a Carne-viva escura (× 0,7) |

  O Vermelho-escuro foi ajustado pela frente em 03/12/2026 (o `#7A1A1A` da especificação, luma 46, ficava a 2 do roxo; a régua é 15). O
  **Ocre-podre** e o **Verde-bile** entraram em 04/12/2026 no lugar do Cinza-de-cinza-claro `#77726C` (119, 114, 108; luma 115) e do
  Branco-osso-sujo `#D6CDB5` (214, 205, 181; luma 205), que de longe, e com a neblina do shader, voltavam a parecer o ghast branco do jogo
  (o crítico de arte). Os **buracos**, em todas as faces do corpo (no rosto, só na faixa de cima): RASGADOS (a forma alongada num ângulo
  sorteado, a beira deformada e de 1 a 3 rasgos estreitos), com o degradê de profundidade de fora para dentro: a borda FINA (1 pixel) e
  QUEBRADA (os arcos sorteados viram carne), a carne funda de Gengiva-escura `#5E1A26` (94, 26, 38) com pintas de Vermelho-sangue-seco
  `#4E0E0E` (78, 14, 14), e o fundo de Preto-fuligem `#1A1414` (26, 20, 20) deslocado (o poço); 1 ou 2 filamentos de carne (a Carne-viva
  × 0,7) atravessando o fundo e, em ~45%, de 2 a 4 dentes apontando para dentro. Nunca dois buracos lado a lado na mesma altura da mesma
  face. A borda fica a ≥ 44 de luma do corpo e do fundo (a régua é 40). O Branco-osso `#D9D0B9` e o Dente-amarelado `#CDBB8A` (os anéis
  claros de 03/12/2026, que pareciam olhinhos de desenho) só entrariam se nenhum tom da carne servisse, e hoje não entram em família
  nenhuma. ⚑ A **Vermelho-ferida** `#8E1B1B` (142, 27, 27; luma 51) saiu SÓ da borda dos buracos (ela fica a 30 de luma do fundo e nunca
  passa na régua dos 40); ela continua nas veias dos corpos claros, no branco dos olhos injetados, na garganta do atirando e no rasgo da
  língua. As **veias** (1 pixel, tortas, com galhos): a Carne-viva no corpo escuro, o Vermelho-sangue-seco no médio, a Vermelho-ferida no
  claro. As feridas (3 a 6), as pústulas de Pus-sujo `#9C8A3A` (156, 138, 58; luma 136; nenhuma no Verde-bile, onde ela some pela
  clareza). **O rosto CALMO** (o mais visto: o ghast passa quase o tempo todo assim): a sobrancelha FRANZIDA (a linha funda que desce para
  o meio: a pele × 0,5, ou a Carne-viva × 0,7 no corpo escuro) e, por olho, sorteado: o olho ENTREABERTO encarando (a fenda de 5 × 2 sob a
  pálpebra funda, o branco de Dente-amarelado cheio de veias de Vermelho-ferida, a íris de sangue seco e a pupila de 1 texel NO MEIO, a
  beira de baixo em Carne-viva), o injetado (o branco todo de Vermelho-ferida e a pupila clara) ou a órbita COSTURADA (a carne repuxada de
  Carne-viva × 0,7, a fenda fechada de Preto-fuligem e 3 pontos em X da linha preta); os dois olhos em alturas um pouco diferentes; a
  lágrima de sangue é só um detalhe (1 em 3 olhos, curta). **O rosto ATIRANDO**: as órbitas ORGÂNICAS (a forma irregular, nenhum
  quadrado): a borda de Carne-viva e o olho esbugalhado (o branco sujo com as veias, a íris de Vermelho-ferida, a pupila de 1 texel) ou a
  órbita vazia com o fundo em DEGRADÊ AVERMELHADO (a Vermelho-ferida, o Vermelho-sangue-seco e só o miolo de Preto-fuligem, com as veias
  de carne dentro; o fundo preto puro refletia o céu com o shader e parecia vidro), e de 2 a 3 lágrimas de sangue. **A boca**, sempre
  entreaberta: o fundo Preto-fuligem com a gengiva no rosto e o céu da boca embaixo do corpo; no calmo, a garganta funda de
  Vermelho-sangue-seco; no atirando, a garganta de Vermelho-ferida com o miolo de Carne-viva. A língua de Carne-viva na mandíbula. **Os
  dentes** (as 3 fileiras): o Dente-amarelado `#CDBB8A` (205, 187, 138) e o podre Dente-podre `#6F5E33` (111, 94, 51) na gengiva de
  0,5 texel, 1 texel de largura (às vezes 1,5), de 2 a 3,5 texels de altura em cima e de 1,5 a 2,5 embaixo, cada um com a ponta torta e
  afinando, com poucas falhas. **Os tumores**: a cratera é UMA só, irregular e rasgada (o Pus-sujo com o miolo de sangue seco fora do
  centro), ou de 3 a 5 bolinhas de pus de meio texel espalhadas, cada uma numa linha (as 2 crateras redondas lado a lado viravam um
  focinho de porco). **Os ossos**: o Branco-osso manchado de Dente-podre, a raiz de sangue seco e a PONTA LASCADA (o último texel dos
  lados recortado em dentes pelo alfa 0, a face da ponta de Dente-podre com o tutano). Os tentáculos com a ponta podre (a pele × 0,7, ou
  × 1,4 no escuro), o fim em carne viva e, em metade, o corte. O "atirando" é a MESMA textura com só o rosto trocado (o pytest confere
  pixel a pixel).
- **A conta dos vértices:** o ghast do jogo, 10 cubos = 240; o nosso, de **276** (11 cubos e 3 planos) a **708** (29 cubos e 3 planos, o
  teto teórico: as 9 pontas, os 3 tumores e os 2 feixes de 3 ossos, ~1 em 12 milhões). Até 03/12/2026, de 272 a 608.
- **O mod dev:** a `VitrineDoGhast` (sem equipamento; os traços `cheio`, `liso`, `pontas`, `tumores=N`, `ossos=N`, `grande`, `pequeno` e
  o `v=N`, só da vitrine, que escolhe a variante: o ghast tem 4,5 blocos de largura e a fileira do comando põe um a cada 1,5, então o
  roteiro chama a vitrine com N = 1 e `v=N`, um ghast por chamada, 6 blocos entre eles). Os roteiros `tex-ghast` e `tex-ghast-shader`
  (o mundo novo, a semente 20261003, a câmera no modo espectador): as 12 no ar em 2 fileiras (y 206 e 216), o cheio (v5) e o liso (v8);
  de dia de frente, de 3/4, de lado e de costas; de perto o rosto dos v 0, 4, 7 e 10 com o calmo e o atirando forçados; o cheio por trás,
  pelo outro lado e de baixo; 1 livre (com a IA) de longe; à meia-noite sem luz e com os blocos de luz invisíveis; o `/ddc tex estado`.
  Desde 04/12/2026, também o PERFIL do v0 (o calmo e o atirando, de lado, para a mandíbula) e o rosto do v4 calmo com a câmera 1,7 bloco
  mais baixa e 3,5 mais alta (a prova da faixa do shader). Os roteiros `tex-desempenho-ghast` e `tex-desempenho-ghast-shader` (só
  comandos que o main já tem: rodam no worktree do main e no do ramo) medem o quadro com 0, 3, 7, 14 e 21 ghasts parados na tela.
- **Os testes:** o `AparenciaDoGhastTest` (7: as chances, as combinações, os vértices (de 276 a 708 desde 04/12/2026), os traços da vitrine, a mandíbula, os sais e os
  comprimentos do jogo) e o `TexturasDoGhastTest` (2: as 24 existem, 256 × 128, o alfa 0/255, nenhuma sobra), verdes no
  `:criaturas:test --tests 'com.devilsden.criaturas.nether.*'` (24 com os da base); o `lab/test_texturas_ghast.py` (15: o determinismo e o
  `--conferir`, os tamanhos e os nomes, as cores da paleta e dos derivados, as famílias a ≥ 15 de luma, o contraste dos buracos (a borda
  ≥ 40 do corpo e do fundo) e das feridas (≥ 30) e das 3 fileiras de dentes (≥ 70 da gengiva; o podre ≥ 40), o tamanho dos buracos, a variedade, o
  atirando só no rosto, a UV igual à do `CamadaDoGhast.java` e os comprimentos, sem sobreposição, e nada da Mojang aberto).
  `python -m pytest lab/test_texturas_ghast.py -q -p no:cacheprovider`.
- **O medido no jogo na 1ª versão** (03/12/2026; a revista, no fim da seção): as rodadas `tex-ghast` (21:37 a 21:41 e, com os olhos refeitos, 21:51 a 21:54) e `tex-ghast-shader`
  (21:42 a 21:48), sem nenhuma linha de "Missing texture" nem de "Failed to load" no log. O `/ddc tex estado`: de dia, **14 de 14** ghasts
  com o renderizador nosso, **0 texturas do jogo**, o máximo de **464** vértices; com o livre, 15 de 15; à noite, 15 de 15 (com e sem o
  shader). O atirando troca a textura e abre a boca. O `MedidorDoDesenho` (a rodada das 21:51, sem o shader, a máquina NÃO sozinha: as
  frentes do hoglin e do wither rodavam; **INDICATIVA**): com 14 ghasts na tela, 0,366 ms por quadro no desenho do Nether (~26 µs por
  ghast, 5.107 vértices); com 3 (o teto do diretor, 10.3), ~0,08 ms. ⚑ Com o Iris, a neblina do shader clareia os ghasts a mais de ~25
  blocos (o chão clareia junto): é a neblina, não a textura. ⚑ A 1ª rodada (21:37) mostrou as pálpebras do Vermelho-escuro claras demais
  (× 1,5) e os olhos escancarados quadrados: a pálpebra passou a escurecer (× 0,65) a partir da luma 60 e o olho ganhou os cantos
  arredondados. As pranchas, com as cores pelo nome e pelo número: `tex-ghast-prancha.jpg` (as 12 de dia e de noite), `-rostos` (o calmo
  e o atirando), `-shader`, `-partes` (os tumores, os ossos, as pontas, o livre) e `-texturas` (as 24 planificadas), na pasta
  `docs/design/estudos/topo-do-nether/`.
- **O build** (03/12/2026, a vaga1, 21:57 a 23:28, 1 h 30 min, com as frentes do hoglin e do wither rodando fotos e builds): o
  `gradlew.bat build` inteiro passou em tudo menos num teste de TEMPO das Ruínas, o `QuedaNaMetropoleTest.oCusto` (o plano no pior em
  347 ms, o teto é 300; as Ruínas não mudaram nesta frente). Sozinho, na vaga leve (04/12/2026, 00:48 a 00:54), os 25 testes do
  `QuedaNaMetropoleTest` passaram (o plano no pior em 139,8 ms). O build inteiro do trem fica para a integração.

Fim da 12.3.

### 12.4 O hoglin

A frente do hoglin escreve abaixo desta linha.

> O ramo `tex-hoglin` (do `tex-base` `e7031167`). A especificação: 4.3 (o hoglin), 2.3 (o desenho) e 7.4 (as fotos). Nada está no main.

- **O desenho** (`client/nether/hoglin/`): o `RenderizadorDoHoglin extends MobRenderer<Hoglin, HoglinModel<Hoglin>>` (o
  `HoglinRenderer` do jogo assa a camada do jogo fixa), com o `HoglinModel` do jogo sobre a NOSSA `CamadaDoHoglin` (128 × 128),
  registrado pelo `RegistroDoHoglin` só para o `HOGLIN` (o `ZOGLIN` continua o do jogo). Ficam do jogo a animação (a cabeça baixa, o
  golpe que a levanta, as orelhas, as pernas), o filhote, a sombra de 0,7 e o tremor da conversão (`isShaking || isConverting`). O tipo
  do desenho é o do `AgeableListModel`, o `entityCutoutNoCull`. A malha nasce do ZERO com os nomes que o `HoglinModel` exige (`body`
  com `mane`; `head` com `right_ear` e `left_ear`; as 4 pernas) nas medidas e nos pivôs do jogo; os chifres (`right_horn` e
  `left_horn`, 2 × 11 × 2) são nossos (o modelo do jogo não os mexe).
- **As partes novas** (`dd_*`, filhas das do jogo): a mandíbula com volume (12 × 3 × 14, pivô no fundo da boca, no y 3 e no z −4 da
  cabeça), com os 2 planos de dentes (0 × 3 × 12, de 1 face, nos lados de dentro) e as presas de baixo (1 × 6 × 1, inclinadas para
  fora) como filhas, que abrem com ela; os tocos dos chifres quebrados (2 × 4 × 2); o tumor (4 × 4 × 3, na testa, de um lado); as 3 costelas por fora
  de um flanco (1 × 8 × 1, no x ±8,5: a caixa de 8 a 9, fora do corpo de 16 de largura) e os 3 espinhos do lombo (1 × 3 × 1, inclinados
  para trás). As 3 costelas usam a MESMA área da textura nos dois flancos (a `COMPARTILHADAS` do gerador).
- **O que o UUID decide** (`AparenciaDoHoglin`, PROPOSTA): a textura (8 = 4 pelagens × 2 padrões de ferida); cada chifre inteiro em
  70% (senão o toco); as presas de baixo em 35%; as costelas (nenhuma 40%, 1 25%, 2 20%, 3 15%; o flanco 50/50); os espinhos (nenhum
  45%, 1 25%, 2 18%, 3 12%); o tumor em 20% (o lado 50/50; o z ±2,5); a mandíbula em repouso (0,06 a 0,22 rad), torta (o `zRot`
  ±0,10) em 25%. Medido em 100.000 UUIDs (o `AparenciaDoHoglinTest`): ≥ 4.000 combinações discretas e a mais comum ≤ 1%.
- **As 8 texturas** (o `lab/texturas_nether/hoglin.py`): a variante i tem a pelagem i ÷ 2 e o padrão i mod 2. As pelagens: Preto-sarna
  `#2B2321` (43, 35, 33), Pardo-cinza `#5C4B41` (92, 75, 65), Ferrugem-pelo `#6E3B25` (110, 59, 37) e Cinza-pálido `#8B827A` (139,
  130, 122), com os fios mais escuros (× 0,75) e as falhas de sarna no Couro-doente `#9A6A62` (154, 106, 98). Os padrões: A, "a carne
  aberta" (a ferida grande no flanco esquerdo; as garras no direito e na anca); B, "o lombo esfolado" (a ferida grande no flanco
  direito, a faixa esfolada no lombo com as vértebras de Branco-osso `#D9D0B9` (217, 208, 185); as garras no esquerdo). As feridas em
  Carne-viva `#B04A4F` (176, 74, 79), Vermelho-ferida `#8E1B1B` (142, 27, 27) e Vermelho-sangue-seco `#4E0E0E` (78, 14, 14), o miolo
  a ≥ 30 de luma do pelo em volta; a boca e as narinas em Preto-fuligem `#1A1414` (26, 20, 20) e Gengiva-escura `#5E1A26` (94, 26, 38);
  os dentes em Dente-amarelado `#CDBB8A` (205, 187, 138) com os podres de Dente-podre `#6F5E33` (111, 94, 51); os chifres e os ossos em
  Branco-osso; as cicatrizes em Cinza-de-cinza `#6E6A66` (110, 106, 102). O olho leitoso nas variantes 0, 3, 5 e 6.
- **A boca** (`ExpressaoDoHoglin`): o calmo (o repouso + 0,03 · sen(0,07 t)); o agressivo (o `isAggressive()`: 0,30 + 0,06 · sen(0,8
  t)); o golpe (o `getAttackAnimationRemainingTicks()` do jogo, a mesma conta do `HoglinModel`: l = 1 − |10 − 2k| / 10) soma 0,60 · l,
  com o teto de 0,85 rad. A troca se suaviza pelo tempo (o `ExpressaoDoPiglin.Suave`). Só para as fotos, o golpe FORÇADO (`/ddc tex
  expressao hoglin golpe`) também levanta a cabeça (o `Modelo`, filho do `HoglinModel`, põe o `head.xRot` em −π/9 depois do
  `setupAnim`); no jogo de verdade, quem levanta é o `setupAnim` do jogo.
- **A conta dos vértices:** o hoglin do jogo, 11 cubos = 264; o nosso, de **296** (12 cubos e 2 planos) a **512** (21 cubos e 2 planos,
  +94%). O teto: 512.
- **O que mudou da especificação (o medido nas fotos):** o toco do chifre quebrado com o pivô no y −1 (no y 2 ficava inteiro dentro da
  cabeça); as costelas no x ±8,5 (no ±8,0 sumiam rentes ao pelo); os planos dos dentes com 3 de altura (com 2, os dentes não passavam da
  gengiva; a especificação dava 0 × 2 × 12); o `Modelo` do golpe forçado (sem ele, a foto do golpe era igual à do
  calmo: a cabeça baixa esconde a boca).
- **Os testes:** o `AparenciaDoHoglinTest` (6) e o `TexturasDoHoglinTest` (2), no `:criaturas:test`; o `lab/test_texturas_hoglin.py`
  (16: o determinismo, o `--conferir`, os tamanhos e o alfa, a paleta, o pus ≤ 2%, o contraste das feridas e dos dentes, a UV contra o
  Java, nada da Mojang).
- **O medido no jogo:** (04/12/2026) as rodadas `tex-hoglin` (02:12 a 02:19, sem o shader) e `tex-hoglin-shader`
  (03:54 a 03:57, com o Iris no degrau alto), sem nenhuma linha de "Missing texture" nem de "Failed to load" no log. O `/ddc tex estado`: de dia,
  **20 de 20** hoglins com o renderizador nosso, **0 texturas do jogo**, os vértices no máximo **512** (o teto); à noite, 20 de 20, o
  mesmo; com a IA, 2 de 2 (o máximo 320); na cena do custo, 24 de 24 (o máximo 440). Com a IA e o jogador em sobrevivência, a mandíbula
  abre no golpe do jogo (a língua, as 2 fileiras de dentes e a presa de baixo nas fotos `ia_6`, `ia_9` e `ia_10`). O custo (a máquina
  NÃO estava sozinha: os builds das outras frentes rodavam; 854 × 480, sem o VSync e sem o teto, sem o shader): o `medir_fps` 20 s com
  0 hoglins na tela, a mediana 0,79 ms e o p99 3,46 ms; com 24, a mediana 1,47 ms e o p99 3,82 ms. O `MedidorDoDesenho` (o `render`
  inteiro do nosso, o do jogo dentro): 24 hoglins desenhados por quadro em **0,41 a 0,42 ms** (~17 µs por hoglin), 8.784 vértices por
  quadro (366 por hoglin, na média). Com o Iris: o `medir_fps` com 0 hoglins, a mediana 5,82 ms e o p99 6,75 ms; com 24, 6,96 e
  9,10 ms (a placa em 95 a 96% do quadro); o medidor, 48 desenhos por quadro (a passada da sombra desenha de novo) em 1,39 a 1,54 ms
  (~30 µs por desenho), 17.568 vértices. ⚑ A régua da especificação (+1,0 ms na mediana com muitos mobs) foi medida para o piglin com a
  máquina sozinha (12.1); a do hoglin, com a máquina dividida, é indicativa: falta a medida sozinha (a pendência). As pranchas, com as
  cores pelo nome e pelo número: `tex-hoglin-prancha.jpg`, `-cabecas`, `-ia`, `-noite`, `-shader` e `-texturas`, na pasta
  `docs/design/estudos/topo-do-nether/`.

#### 12.4.1 As correções do crítico de arte (04/12/2026)

O crítico julgou as 6 pranchas do commit `56e74951` e achou que, à distância e no calmo ou no agressivo, o bicho ainda se lia como o
hoglin do jogo com sarna. O que mudou, item por item (o que está acima nesta seção é o de antes; vale o daqui):

1. **A boca agressiva** (`ExpressaoDoHoglin.MANDIBULA_AGRESSIVO`): de 0,30 para **0,52 rad** (+ 0,06 · sen(0,8 t)). O teste confere
   que o agressivo abre no mínimo 0,19 rad a mais que o repouso mais aberto (0,22 + 0,03). ⚑ Só o ângulo não bastou (medido nas fotos
   de 04/12/2026, 04:37 a 05:00, com a câmera baixa: o calmo e o agressivo saíram iguais, pixel a pixel, de frente): com a cabeça baixa
   do jogo (0,87 rad, o focinho 50° para baixo), a mandíbula abre para trás, para o peito, e o focinho a esconde de quem está na frente.
   Por isso, no agressivo a **cabeça sobe para 0,45 rad** (`ExpressaoDoHoglin.cabeca`, suavizada pelo tempo; o golpe do jogo continua
   por cima, pela mesma conta do `HoglinModel`): a boca aberta fica de frente para o jogador. Do mesmo jeito, as fotos de perto saíam
   com a câmera alta demais (o olho no y 200,6 via só a testa): a vala do roteiro agora tem 2 de fundo (o olho no y ~199,6).
2. **Os dentes de cima com volume e o focinho:** a fileira da frente é uma caixa de 12 × 4 × 1 (`dd_dentes_frente`, os dentes
   recortados pelo alfa e as faces concordando entre si: a frente, a de trás espelhada, as pontas de baixo só nos dentes de 3), pendurada
   da borda de baixo do focinho, por FORA da boca: aparece com a boca fechada. As presas de canto (as colunas 1 e 10, às vezes 2 e 9) têm
   3 de comprimento. Mais 2 planos de dentes de cima nos lados (`dd_dentes_cima_e/_d`, 0 × 3 × 11, x ±5,8), por fora da mandíbula. A
   face da frente do focinho foi redesenhada: o couro pelado numa mancha torta (não o retângulo rosa), as ventas DESIGUAIS (uma grande,
   rasgada até a borda, com a carne viva; a outra, uma fenda torta), a pele rasgada mostrando o osso do focinho em Branco-osso `#D9D0B9`
   (217, 208, 185) com a borda de Vermelho-sangue-seco `#4E0E0E` (78, 14, 14), e a gengiva em Gengiva-escura `#5E1A26` (94, 26, 38) na
   borda de baixo. O céu da boca ganhou os sulcos do palato em Carne-viva × 0,8 `#8D3B3F` (141, 59, 63) sobre a Gengiva-escura.
3. **Os chifres nossos:** o chifre reto do jogo (2 × 11 × 2 no pivô ±7, 2, −12) saiu. Cada chifre tem **3 segmentos encadeados**
   (`dd_chifre_e/_d_1..3`: a base 3 × 5 × 3, o meio 2 × 5 × 2, a ponta 1 × 4 × 1), abertos para fora e **curvados pelo indivíduo**: a
   curva vai de −0,50 (para trás e para cima, em crescente) a +0,30 (para a frente, de chifrar), mais forte na ponta (× 0,4, × 1,0 e
   × 1,2 por segmento); a abertura de 0,25 a 0,65 rad; o tamanho (a escala da base, que leva o chifre inteiro) de 0,85 a 1,20. Cada
   lado: inteiro (3 segmentos) em 55%, partido no meio em 25%, só o toco em 20%. A textura: a casca de Dente-podre `#6F5E33` (111, 94,
   51) com os anéis, a raiz e os anéis mais escuros (Dente-podre × 0,75, `#534626` (83, 70, 38)) e a rachadura em zigue-zague de Preto-fuligem
   `#1A1414` (26, 20, 20); o meio em Dente-amarelado `#CDBB8A` (205, 187, 138); a ponta em Branco-osso, com o sangue seco em metade; a
   ponta de cada segmento é a PARTIDA (o osso com o miolo escuro), que aparece no toco e no partido.
4. **As costelas de fora:** o pivô no alto do flanco (o y −5 do corpo, rente ao pelo no x ±8,5), a ponta de baixo ARQUEADA para fora
   (zRot ±0,30 a ±0,36: **2,5 px para fora** no pé) e abertas em leque (xRot ±0,14). O roteiro tira 1 hoglin sozinho com as 3 costelas
   forçadas (o traço `costelas=3`) dos 2 lados e de cima.
5. **Os padrões de ferida, agora distintos:** A, "a carne aberta": SÓ o flanco esquerdo aberto até as costelas (a oval grande com as 3
   costelas pintadas); o direito de pelo, com o rasgo estreito no alto, de onde saem as costelas de verdade, e as garras. B, "o lombo
   esfolado": nenhuma oval; a faixa larga de carne ao longo da espinha com as vértebras e as tiras de couro arrancadas descendo pelos 2
   flancos. O pytest `test_padroes_de_ferida_distintos` mede: no A, o osso pintado só no flanco esquerdo; no B, nenhum osso nos flancos e
   ≥ 30 pixels de carne no lombo.
6. **As fotos com a IA:** o jogador em pé na laje (sem a cova), os 2 hoglins nascendo a ~12 blocos: a 1ª rajada (a cada 2 ticks) pega
   a INVESTIDA, a cara agressiva chegando de ~6 a 3 blocos; a 2ª (a cada 3 ticks), o golpe. ⚑ Os 3 a 4 blocos pedidos não dão com o
   golpe de verdade: o hoglin só golpeia a até **~2,9 blocos** de pé a pé (o `Mob.getMeleeAttackRangeSqr` do 1.20.1: (2 × 1,3965)² +
   0,6 = 8,4), e a cara dele fica ~1,5 a 1,9 bloco à frente do próprio pé; a câmera fica no mais longe que o golpe deixa. As 2 coisas
   que o crítico não reconheceu: o "cubinho cor de osso com o miolo escuro" era o **toco do chifre** do outro hoglin, visto de ponta (a
   face partida, Branco-osso com o miolo de Preto-fuligem), no lugar; o "risco preto fino acima da cabeça" era a **crina** (o plano de
   espessura 0 do jogo, 0 × 10 × 19) vista de frente, pelo fio. Nenhuma peça flutuando.
7. **A mandíbula:** de 12 × 3 × 14 para **10 × 3 × 12**, mais estreita que a cabeça (14) e mais curta; o pivô no z −6 (a ponta no z
   −18, atrás da fileira de dentes da frente). Aberta no golpe (0,85 rad), a ponta desce 9 px (antes, 10,5). Os dentes de baixo e as
   presas de baixo acompanharam (os planos com 11, as presas no x ±5,5).
8. **A pelagem das variantes 5 e 6:** a Ferrugem-pelo `#6E3B25` (110, 59, 37) saiu; entrou a **Vermelho-negro `#5A221C` (90, 34,
   28)**, com mais sarna (2 a 3 manchas a mais em 4 faces) e 3 feridas a mais no corpo.
9. **O olho leitoso que brilha (PROPOSTA, o dono decide):** a `CamadaDoOlhoLeitoso` desenha 2 planos sobre os olhos
   (`dd_olho_brilho_e/_d`, desligados no desenho de sempre) no `RenderType.eyes` (o da aranha) com a textura da variante; só as
   variantes com o olho leitoso (1, 4, 6 e 7) têm a área pintada, do lado dele, em Branco-osso × 0,75, `#A39C8B` (163,
   156, 139), com a pupila em Cinza-de-cinza × 0,75, `#52504C` (82, 80, 76); nas outras, transparente. Na 1ª rodada, com × 0,55
   (`#777266`), o olho mal se via à meia-noite; subiu para × 0,75. O filhote não brilha. Para desligar: `CamadaDoOlhoLeitoso.LIGADO = false`.

**A conta nova dos vértices:** os fixos são 11 cubos (o corpo, a crina, a cabeça, as 2 orelhas, as 4 pernas, a mandíbula, a fileira dos
dentes da frente) e 6 planos (os dentes de baixo, os de cima dos lados e os 2 do olho); os chifres, de 2 a 6 cubos. O mínimo, **336**
(os 2 tocos e nada opcional); o máximo, **648** (+145% sobre os 264 do jogo; antes, 512). ⚑ A especificação 06 (4.3) diz o teto de 512:
o teto subiu para 648 com os chifres e os dentes; a integração atualiza a 4.3 (o hoglin anda em grupos de até 4, o doc 21, 10.2).

**O medido no jogo (04/12/2026, o build inteiro verde às 05:18, com os testes do hoglin: 6 + 2 no Java, 18 no pytest):**

| a rodada | as cenas: nossos / vértices máx. / texturas do jogo | o quadro, 0 hoglin → 24 hoglins (mediana; p99) |
|---|---|---|
| sem o shader, 05:18 a 05:22 | dia 20/20, 648, 0; IA 2/2, 456, 0; noite 21/21, 648, 0; fps 24/24, 576, 0 | 0,60 → 1,36 ms; 1,98 → 2,82 ms |
| com o shader (Iris, o degrau alto), 05:22 a 05:26 | dia 20/20, 648, 0; IA 2/2, 456, 0; noite 21/21, 648, 0; fps 24/24, 576, 0 | 5,45 → 6,54 ms; 6,13 → 9,14 ms |

Nenhum "Missing texture" nem "Failed to load" nas 2. O `MedidorDoDesenho` (a rodada das 04:37, a cabeça ainda baixa): os 24 hoglins
custam 0,590 a 0,601 ms por quadro, 11.208 vértices (antes do crítico, 0,41 a 0,42 ms e 8.784); com o shader, 1,978 ms e 22.416
vértices (2 passadas). ⚑ A máquina não estava sozinha (o build do wither rodava junto): os tempos são indicativos.
O que as fotos mostram: o calmo e o agressivo agora diferem de frente (a cabeça erguida, a boca aberta com o palato e as 2 fileiras de
dentes); na investida, a ~4 blocos, a cabeça erguida e o focinho com os dentes (`tex_hoglin_ia_5`); colada, a boca aberta
(`ia_6`). À meia-noite sem luz, o olho leitoso aparece como um ponto claro na fileira escura (sem o shader); com o shader (Iris) o
brilho quase some na foto (o Iris desenha o tipo dos olhos pelo programa dele).

**Recusado:** nada; todos os 9 itens procedem. Só o 6 saiu pela metade: os 3 a 4 blocos valem para a investida, não para o golpe
(impossível com o golpe de verdade, pelo motivo acima).

Fim da 12.4.

### 12.5 O wither skeleton

A frente do wither escreve abaixo desta linha.

- **O desenho** (`client/nether/wither/`, o ramo `tex-wither`, 03/12/2026): o `RenderizadorDoWither extends SkeletonRenderer` (o
  construtor de 4 argumentos) com a `CamadaDoWither` (64 × 64) e as camadas de armadura do wither do jogo, registrado para o
  `WITHER_SKELETON`; repete a escala 1,2 do `WitherSkeletonRenderer`. O tipo do desenho fica o do `HumanoidModel` (o
  `entityCutoutNoCull`: o plano de 1 face aparece dos 2 lados). A malha nasce do ZERO com os 7 nomes do `HumanoidModel` (a cabeça, o
  corpo e as pernas nas medidas e nos pivôs do jogo); os BRAÇOS do jogo viram pivôs vazios (o `setupAnim` e o `translateToHand` os
  usam: o item na mão cai no lugar) e, debaixo de cada um, o braço inteiro (2 × 12 × 2) e o partido no cotovelo (o de cima 2 × 6 × 2, o
  antebraço pendurado 2 × 6 × 2 torto para trás e para fora, a lasca de osso 1 × 2 × 1 na quebra). O `hat` do jogo é o capuz de trapos
  (+0,5).
- **As partes novas** (a tabela na especificação, 4.4, com os desvios abaixo): a mandíbula com volume (6 × 2 × 4, a dobradiça atrás,
  debaixo do crânio; desce 1 abaixo do queixo do jogo), os dentes de cima num plano 6 × 3 na frente do crânio e os de baixo num plano
  6 × 3 filho da mandíbula (abrem com ela); as 2 costelas quebradas para fora do peito (1 × 1 × 3, num dos 4 lugares do peito pelo UUID,
  a ponta de Branco-osso); a lasca do fêmur (1 × 3 × 1, numa perna).
- **Os desvios medidos da especificação** (±1, a regra da seção 4): os planos dos dentes têm 3 de altura (não 2), em (20, 32) e (20, 35),
  para caber a gengiva e os dentes de 2 texels; a mandíbula é (−3, 0, −4) a partir do pivô (0, −1, −0,5), a mesma caixa 6 × 2 × 4 da
  tabela; o braço partido, o antebraço e a lasca do braço dividem a mesma área nos 2 lados ((0, 40), (8, 40), (16, 40)), como a lasca do
  fêmur ((48, 32)). A mandíbula abria 0,40 rad no `isAggressive()` (desde 04/12/2026, 0,75 rad e desce 1,2: a rodada do crítico, abaixo) com o tremor 0,06 · sen(t · 1,1); em repouso, de 0,04 a 0,16 rad, a
  respiração 0,02 · sen(t · 0,07); a troca suavizada pelo tempo (a fração do piglin, τ = 2 tiques).
- **O que o UUID decide** (`AparenciaDoWither`, PROPOSTA): a textura (8 = 4 ossos × 2 padrões); o capuz (35%); o braço SEM a arma partido
  (30%: o lado vem do `getMainArm()` no quadro, o canhoto troca; o braço da arma NUNCA parte); as costelas quebradas (0: 40%, 1: 35%, 2:
  25%; o lugar de cada uma); a lasca do fêmur (25%; a perna); a mandíbula torta (o `zRot` ±0,10, 30%); os olhos de brasa (1 de cada 3);
  os ângulos do antebraço partido (0,45 a 1,05 rad para trás, 0,15 a 0,45 para fora). Medido no `AparenciaDoWitherTest` em 100.000
  UUIDs: cada chance a ± 1,5 ponto, nenhum traço fora de 10% a 90%, ≥ 3.000 combinações discretas, a mais comum ≤ 1%.
- **As 8 texturas e a dos olhos** (o `lab/texturas_nether/wither.py`): a variante i tem o osso i ÷ 2 e o padrão i mod 2. Os ossos:
  Osso-carvão `#2A2725` (42, 39, 37), Osso-fuligem `#3B3631` (59, 54, 49), Osso-queimado `#4D3F36` (77, 63, 54) e Cinza-cinza `#5D5954`
  (93, 89, 84), manchados (× 0,88 e × 1,08). P1, as rachaduras finas; P2, o crânio partido (mais rachaduras e o PEDAÇO QUE FALTA no alto
  ou num lado: o buraco de Preto-fuligem `#1A1414` (26, 20, 20) com a borda partida de Branco-osso `#D9D0B9` (217, 208, 185)). Toda
  rachadura é a linha de Preto-fuligem com a borda de Branco-osso (lê-se pela clareza em qualquer osso). As órbitas de Preto-fuligem com
  a borda do osso clareado × 2 e a "sobrancelha" de Branco-osso; as costelas recortadas pelo alfa (o vão entre as faixas: vê-se o osso de
  dentro), 1 a 3 partidas com a ponta de Branco-osso; a espinha e as juntas (o osso × 0,7); a carne seca grudada (no osso escuro, o
  miolo de Carne-viva `#B04A4F` (176, 74, 79); no claro, o de Preto-fuligem ou de Vermelho-ferida `#8E1B1B` (142, 27, 27) e
  Vermelho-sangue-seco `#4E0E0E` (78, 14, 14)); os dentes de Dente-amarelado `#CDBB8A` (205, 187, 138) com os podres de Dente-podre
  `#6F5E33` (111, 94, 51), a falha de 30 a 45%, a gengiva seca de Gengiva-escura `#5E1A26` (94, 26, 38) só nos de cima; os trapos de
  Couro-podre `#3E2A1C` (62, 42, 28) na cintura e nas coxas em 4 das 8 (a 2, a 3, a 6 e a 7); o capuz de Couro-podre e Pano-cinza-sujo
  `#55504A` (85, 80, 74), furado, desfiado e aberto na frente. O `wither_olhos.png` (desde 04/12/2026, um por variante: `wither_NN_olhos.png`, com a rachadura acesa): as órbitas de Brasa `#E2571E` (226, 87, 30), o nariz e
  o fundo da boca de Brasa-fraca `#7A2A12` (122, 42, 18), o resto transparente.
- **Os olhos de brasa** (`CamadaDosOlhosDoWither`): no indivíduo sorteado, uma passada a mais que desenha só o crânio e as filhas (a
  mandíbula e os 2 planos dos dentes: 56 vértices) com o `RenderType.eyes` (a luz cheia, somada; brilha no escuro). A expressão forçada
  `olhos`/`sem_olhos` (`/ddc tex expressao wither ...`) manda antes do UUID, só para as fotos.
- **A conta dos vértices:** o wither do jogo, 7 cubos = 168; o nosso, de **176** (7 cubos e 2 planos) a **392** (16 cubos e 2 planos,
  desde 04/12/2026: era 320 antes da ponta do capuz e dos farrapos), e **448** com os olhos. O teto: 392 no corpo.
- **A vitrine** (`mods/dev`, `VitrineDoWither`): todos com a espada de pedra; o nº 5 de cada fileira é CANHOTO (`setLeftHanded`). Os
  traços: `maximo`, `minimo`, `olhos`, `sem_olhos`, `partido`, `inteiro`, `capuz`, `sem_capuz`, `costelas=0..2`, `lasca`, `torta`.
- **Os testes:** o `AparenciaDoWitherTest` (7) e o `TexturasDoWitherTest` (2), no `:criaturas:test`; o `lab/test_texturas_wither.py`
  (16: o determinismo e o `--conferir`, os tamanhos e o alfa, as cores da paleta, a Brasa só nos olhos, o contraste da carne seca, das
  rachaduras, das órbitas e dos dentes, os olhos nas órbitas, a variedade, metade com trapos e metade com o pedaço, a UV igual à do
  `CamadaDoWither.java` e sem sobreposição, e nada da Mojang).
- **O medido no jogo** (03/12/2026): as rodadas `tex-wither` (21:41 a 21:45; e 21:54 a 21:57, depois do conserto da boca) e
  `tex-wither-shader` (04/12/2026, 01:55 a 01:58, o degrau alto do Iris: de dia 20 de 20 nossos e as 8 variantes, com a IA 7 de 7, à noite 26 de 26, 0 texturas do jogo, o máximo 376 vértices; o osso fica mais quente, puxado ao marrom, e os olhos de Brasa brilham no escuro), sem nenhuma linha de "Missing texture" nem de "Failed to load" no log. O `/ddc tex estado`: de dia,
  **20 de 20** withers com o renderizador nosso, as **8 variantes** vistas, **0 texturas do jogo**, os vértices na média 256 e no máximo
  376 (o 320 do corpo com os 56 dos olhos); com a IA, 7 de 7 (2 agressivos, a mandíbula aberta) e os piglins atacando; à noite, 26 de 26,
  11 com os olhos (os 6 da fileira `olhos` e 5 sorteados). Em todas as fases, o braço partido NUNCA no braço da arma (15 partidos à noite,
  4 canhotos). ⚑ A 1ª rodada (21:44) mostrou a boca como uma faixa vermelha e amarela (as 3 linhas de gengiva e os dentes juntos) e as
  órbitas apagadas no osso escuro: a falha dos dentes subiu para 30 a 45%, o plano de baixo ficou sem a gengiva, a boca do crânio sem a
  linha de gengiva, e a borda da órbita passou de × 1,6 a × 2 com a sobrancelha de Branco-osso; a rodada das 21:57 mostrou os dentes
  separados e as órbitas legíveis. As pranchas, com as cores pelo nome e pelo número: `tex-wither-prancha.jpg`, `-rostos`, `-noite`,
  `-armados` e `-shader`, na pasta `docs/design/estudos/topo-do-nether/` (refeitas em 04/12/2026 com a rodada do crítico, abaixo).

- **A rodada do crítico de arte** (04/12/2026, 02:00 a 04:30; o crítico não aprovou a 1ª versão: de longe e de dia, o wither do jogo com
  manchas; de perto, o rosto quadrado com a faixa vermelha e amarela "mais engraçado que horrendo"; a mandíbula agressiva igual à calma; sem
  a foto com armadura e sem o custo em ms). As 8 correções, o que se fez e o que ficou de fora:

| a correção | o que se fez | recusado / parcial, e o porquê |
|---|---|---|
| 1. o rosto (as órbitas, a gengiva, os dentes) | as órbitas ASSIMÉTRICAS: uma grande (3 × 2 ou 3 × 3) e uma pequena (2 × 1 ou 2 × 2) em alturas diferentes, o lado e a altura de cada uma pela variante (`wither.rosto(i)`); a grande RACHADA pela testa até a borda de cima, e a rachadura passa para o alto do crânio; a faixa de Gengiva-escura saiu de tudo (o fundo da boca de Preto-fuligem `#1A1414` (26, 20, 20), de lado a lado, 8 de largura); os dentes de cima num plano 8 × 7 NA FRENTE da mandíbula, de 1 a 3 texels, com o vão escuro depois de cada um (75%) e 2 ou 3 PRESAS de 6 a 7 que passam do queixo; os de baixo num plano 8 × 3, de 1 a 2; a mandíbula 8 × 2 × 4 (a largura do crânio) logo abaixo dele | PARCIAL: a assimetria é por VARIANTE (8 rostos, sorteados pelo UUID), não por indivíduo: a textura dos olhos de brasa tem de cair nas órbitas, e um PNG por rosto já são 16; o crânio inteiro (o rosto, a cabeça caída, a mandíbula torta, o repouso) continua sem nenhum igual em mais de 1% (o `AparenciaDoWitherTest`) |
| 2. a mandíbula agressiva | abre **0,75 rad** (era 0,40; o tremor 0,05) e DESCE até 1,2 com a abertura; o chão da boca virou a LÍNGUA SECA de Vermelho-ferida `#8E1B1B` (142, 27, 27) com manchas de Carne-viva `#B04A4F` (176, 74, 79): fechada, fica debaixo do crânio; aberta, vira para a frente. A 2ª rodada (04:00) mostrou que só o giro, com o chão escuro, ainda sumia no peito escuro; a 3ª (04:07) mostra a boca vermelha aberta de frente. As fotos de perto, de frente (os n 0, 1 e 3) e de lado (os n 0 e 5 da fileira do mínimo, sem capuz: o capuz tapa o perfil) | — |
| 3. a silhueta de longe | todo wither tem PELO MENOS UM traço (`AparenciaDoWither`, PROPOSTA): a cabeça caída para um lado (o `zRot` de 0,30 a 0,50 rad, 50%), a coluna curvada (a pose agachada do `HumanoidModel` pelo `crouching`, 40%), os farrapos nos ombros (5 × 6 × 5 em volta do braço de cima, desfiados, 40%) e o capuz com a PONTA para trás (3 × 3 × 5, 35%); quem não tirou nenhum ganha um dos 3 primeiros. Medido: 20 de 20 de dia, 26 de 26 à noite com 1 traço ou mais; a 8 e a 16 blocos as cabeças tortas e os corpos curvados quebram a fileira | — |
| 4. os pontos brancos | o Branco-osso `#D9D0B9` só onde ENCOSTA no escuro da rachadura (o teste `test_branco_so_encostado_no_escuro`) e nas pontas partidas; nos membros a rachadura corre AO LONGO do osso (era atravessada e virava ponto); a "sobrancelha" branca saiu; as costelas com a ponta de fora na sombra (× 0,7) e o meio claro (× 1,15); o vão atrás e nos lados ficou ESCURO (× 0,4) em vez de recortado: pela frente vê-se o fundo da caixa, não o céu | — |
| 5. o capuz | os remendos de Pano-cinza-sujo `#55504A` sobre o Couro-podre `#3E2A1C` (ou o contrário), as dobras em pé (× 0,6), os furos de 1,2 a 2,0 (o osso aparece), a barra desfiada em PENTE (3 a 4 texels nas colunas alternadas), a SOMBRA (× 0,35) na aba, nas tiras da frente e nas 2 colunas da frente de cada lado (o lado de dentro, visto pela abertura); a ponta | — |
| 6. a prova da armadura | a cena C do roteiro: 12 withers com o capacete e o peitoral de ferro e de ouro, 6 com o capuz e 6 sem, todos com os olhos forçados, de dia e de noite. Debaixo do capacete a PONTA do capuz some (furaria); debaixo do peitoral, as costelas para fora e os farrapos somem (o `/ddc tex estado`: 12 armados, 0 com costela, farrapo ou ponta). O capacete e o peitoral seguem a cabeça caída e a coluna curvada (o `copyPropertiesTo` do jogo). Nas fotos: o capuz (+0,5) fica dentro do capacete (+1,0) sem piscar; os olhos de brasa só aparecem pela abertura do capacete de ferro e do de ouro, nunca por cima dele | — |
| 7. o custo em ms | o roteiro `tex-desempenho-wither` (e a cópia `-shader`), só com o `summon`: 0, 30 e 60 withers ao acaso na tela, a máquina sozinha, contra o main (o `wt-tex-ref`, `eb89fa61`), com o Sodium e com o Iris (o degrau alto): a tabela abaixo | — |
| 8. P1 e P2 pela forma | P1: a CARNE SECA em manchas grandes (o lado do crânio, as costas, o peito, o flanco: 21 a 24 px de miolo); P2: o PEDAÇO QUE FALTA no canto de cima da testa, do lado da órbita pequena, VISÍVEL DE FRENTE (7 a 10 px na face da frente, que passa para o alto e o lado) e quase nenhuma carne (2 a 4 px, só na nuca) | — |

- **O medido no jogo, a 3ª rodada** (04/12/2026, `tex-wither` 04:07 a 04:14 e `tex-wither-shader` 04:15 a 04:18, o degrau alto do Iris), 0
  linhas de "Missing texture" ou "Failed to load", 0 texturas do jogo: de dia **20 de 20** com o renderizador nosso, as **8 variantes**, os
  vértices na média 290 e no máximo 448 (392 do corpo com os 56 dos olhos); com a IA 19 de 19 (2 agressivos; 12 armados da cena C no
  raio); à noite 26 de 26 (11 com os olhos); a armadura 12 de 12 (média 256, máximo 304). O braço partido NUNCA no braço da arma (32 de 32
  partidos nas 4 fases). As texturas: 16 PNG (`wither_01` a `_08` e `wither_01_olhos` a `_08_olhos`); o `lab/test_texturas_wither.py` tem
  20 testes (os novos: as órbitas assimétricas, sem gengiva e os dentes a ≥ 100 de luma do fundo da boca, as presas além do queixo, o
  branco encostado no escuro, P1 e P2 pela forma, os olhos de cada variante nas órbitas dela).
- **O desempenho** (a correção 7; o roteiro `tex-desempenho-wither`, a câmera parada, a distância 12, o `medir_fps 30` livre, a máquina
  SOZINHA pelo `maquina_sozinha.sh`, 04/12/2026 04:18 a 04:36). O quadro em ms (a mediana / o p99):

| withers | main, Sodium | tex-wither, Sodium | diferença | main, Iris (shader) | tex-wither, Iris | diferença |
|---|---|---|---|---|---|---|
| 0 | 0,344 / 1,012 | 0,333 / 0,888 | -0,011 / -0,124 | 5,394 / 8,527 | 5,395 / 6,318 | +0,001 / -2,209 |
| 30 | 0,689 / 1,765 | 0,977 / 2,148 | +0,288 / +0,383 | 5,804 / 8,912 | 6,110 / 9,662 | +0,306 / +0,750 |
| 60 | 0,961 / 2,119 | 1,586 / 2,767 | +0,625 / +0,648 | 6,109 / 9,605 | 6,350 / 12,257 | +0,241 / +2,652 |

  A leitura: sem o shader, com 60 withers na tela, o wither novo custa +0,63 ms na mediana e +0,65 ms no p99, dentro da
  régua (+1,0 / +2,0). Com o Iris, a mediana fica dentro (+0,24), mas o p99 com 60 passou da régua (+2,65 contra +2,0).
  O p99 do Iris é ruidoso: com 0 withers (a mesma cena, sem criatura nenhuma) ele variou -2,2 ms entre as duas rodadas.
  Por isso o ponto fica como pendência para medir de novo, e não como aprovado. 60 withers juntos não acontecem no
  jogo normal (o wither skeleton aparece em grupos pequenos nas fortalezas). A placa: AMD Radeon(TM) Graphics, 854x480.
  Os dados: `run/saida/tex_desw_*` e `texs_desw_*` das duas pastas (`.devilsden-build-tex-ref` = main,
  `.devilsden-build-tex-wither`).

Fim da 12.5.

## 13. As criaturas novas (o Topo do Nether, 04/12/2026): o dragão deformado, as gárgulas e os anjos adormecidos

> O pedido: `docs/design/estudos/topo-do-nether/00-pedido.md`, "A aprovação da retexturização e o pedido das criaturas novas" ("Pode
> fazer as três juntas, do jeito que você propôs", 04/12/2026). A especificação, com o quadro das correções da crítica:
> `docs/design/estudos/topo-do-nether/08-criaturas-novas-especificacao.md`. Os sons ficaram fora (os provisórios do jogo, por referência);
> desde 05/12/2026, os do ElevenLabs (a seção 14).
> Esta seção descreve o ramo `novo-base` (a base comum, sem as criaturas em si); o dragão, a gárgula e o anjo escrevem as suas (13.2 a
> 13.4) nas frentes paralelas. Nada está no main.
> Desde 05/12/2026 as 3 frentes estão juntas no ramo de integração `novo` (o merge `72aa0cc3`); o resultado do trem está em 13.5.

### 13.1 A base

- **Os 3 tipos** (`novas/RegistroDasNovas`, chamado no `onInitialize` do criaturas): `devilsden_criaturas:dragao_deformado` (2,2 × 1,3,
  rastreio 10 chunks), `:gargula` (0,9 × 1,6, 8 chunks) e `:anjo_adormecido` (0,8 × 2,1, 8 chunks, a posição a cada tique: a correção
  A5), pelo `FabricEntityTypeBuilder.createMob`, com os atributos pelo `defaultAttributes` (a gárgula com o `FLYING_SPEED`). Os números
  todos (PROPOSTA) em `novas/comum/ParametrosDasNovas`. Nenhum tem `SpawnPlacements`: só o diretor, a geração e os comandos as põem.
- **Os esqueletos** (um pacote por criatura: `novas/dragao/`, `novas/gargula/`, `novas/anjo/`; as metas `MetasDo<X>.registrar` vazias):
  - o `DragaoDeformado` (`FlyingMob`, `Enemy`): a âncora no NBT, o corpo que segue o giro (a B6), some só fora dos 128
    (`removeWhenFarAway`, nunca pelo sorteio: a A3), sai no Pacífico;
  - a `Gargula` (`Monster`): o estado sincronizado PEDRA / ACORDANDO / ACORDADA / VOLTANDO / PETRIFICANDO, o poleiro no NBT (o 1º tique do servidor
    grava a própria posição), o `FlyingMoveControl` e o `FlyingPathNavigation`; na pedra, `isImmobile`, imune, sólida, sem empurrão, sem
    gravidade desligada e com o giro preso (a B4);
  - o `AnjoAdormecido` (`Monster`): DORMENTE / ACORDADO e o CONGELADO sincronizado; a origem no NBT; o `comoPedra()` (o acordado fora do
    pânico conta como dormente: a A6);
  - as duas estátuas: persistentes, ficam no Pacífico, não impedem o sono, desenhadas até 128; o golpe na pedra toca a dor e solta as
    partículas do bloco (`novas/comum/PedraDaEstatua`, a B5).
- **As contas puras** (testadas sem o jogo): `EstadoDaEstatua` (o relógio do `NoiteDoNether`, a rampa do UUID, a bolha do início, o
  Pacífico), `LuzQueAfasta` (a luz ≥ 8 no chão, a luz na mão só no facho, o freio de 30 a 50% pelo UUID).
- **A aparência** (`novas/aparencia/AparenciaDo<X>`): os `SAIS` vazios; o `SaisDasNovasTest` junta os sais do Nether e das novas e falha
  se algum repetir.
- **O som, o nome e o drop:** 16 eventos (`dragao.*`, `gargula.*`, `anjo.*`) no `sounds.json`, cada um apontando para um som do jogo
  (`"type": "event"`, sem arquivo novo; desde 05/12/2026, 15 deles apontam os .ogg do ElevenLabs, e desde 06/12/2026 o `anjo.morte`
  também, com o pedido 31: nenhum segue provisório; a seção 14), escritos pelo `lab/sons_da_criatura.py` a partir do `lab/criaturas/sons_das_novas.json`; os
  nomes e as legendas no `lang`; as 3 tabelas de loot (sem obsidiana e sem a membrana de phantom: a B10).
- **O cliente:** o `client/novas/RegistroDasNovas` delega a `RegistroDoDragao/DaGargula/DoAnjo`, que põem o `NoopRenderer` (a frente
  troca o seu).
- **O ouvido dos pesadelos:** a tag `#devilsden_terra:criaturas_novas` (no terra, `required: false`); o `OuvidoDaCriatura` descarta o
  som que vem delas (ou de um projétil delas).
- **O diretor do Nether (as Ruínas):** o `Mob.DRAGAO`, o alvo `floor(ghasts / 3 + u)` com o `u` de um SplitMix64 local sobre (o UUID do
  jogador, a janela de 6.000 tiques), nenhum no Pacífico (a A2); o tipo pelo `getOptional` (a A1: sem o criaturas, o dragão fica
  desligado, com uma linha no log); o lugar no anel de 24 a 128, em 70% das vezes num disco de cidade, a +24 a +40 do `MOTION_BLOCKING`;
  à noite só o dragão nasce (a regra da hora o libera) e a fuga o pula (a A3).
- **As estátuas na geração** (`ruinas/estatuas/`): o `EstatuasNoChunk.construir` é a última linha do `Estrada.place`, depois dos
  `DEPOIS` (a B2). Só roda num mundo novo: a `MarcaDasEstatuas` (o `SavedData` `devilsden_estatuas`) liga quando o arquivo dela nasce
  junto de um mundo ainda não inicializado (a B1). Pede os pontos ao `PoleirosDasGargulas` e ao `LugaresDosAnjos` (vazios na base), fica
  com os da coluna deste chunk, confirma o apoio firme e o ar livre lendo o chunk, recusa o lugar com entidade a menos de 1,5, e cria a
  entidade com o UUID determinístico (a semente e a posição), a tag `devilsden_estatua` e a persistência. **Nenhum bloco muda:** o passo
  só fala com o chunk pelo `LeitorDoChunk` (só lê) e pelo `Criador` (só cria entidade). A porta `anjoEm` fica para os cemitérios.
- **O dev:** `/dd novas estado|acordar|petrificar|olhar`, `/dd tex vitrine dragao|gargula|anjo` (vazias), `/ddc tex estado` com os 3,
  o `/dd nether encher dragao N` ([[05-ferramentas-de-teste]]).
- **As provas da base:** os JUnit (`PopulacaoDoNetherTest`, `EstatuasNoChunkTest`, `EstadoDaEstatuaTest`, `LuzQueAfastaTest`,
  `SaisDasNovasTest`, `LootDasNovasTest`, o `SonsDaCriaturaTest`) e os GameTests `GameTestsNovasBase` (os 3 tipos, a persistência, o
  Pacífico, o dragão fora da fuga, as estátuas sem mudar bloco, a criação fora da thread) e o 1º teste de cada criatura.
- **O laboratório:** o `gera_texturas_nether.py --so dragao|gargula|anjo` (diz "nada ainda"), os módulos vazios, as cores da seção 6 da
  especificação na `PALETA_DAS_NOVAS` do `comum.py` (a D1) e os `test_texturas_<x>.py` no molde.

### 13.2 O dragão deformado

A frente do dragão escreve abaixo desta linha.

**O que é (a frente `novo-dragao`, 04/12/2026; a especificação 08, seções 2, 6.1 e 9).** O dragão deformado voa alto sobre as cidades,
dá voltas, mergulha no jogador para morder (6 de dano, 60%) ou arranhar (4 de dano, 40%) e sobe de novo. Ele não tem fogo. Aparece em
qualquer mundo, pelo diretor do Nether da base (a conta de ~1 dragão para cada 3 ghasts é da base, no `PopulacaoDoNether`). Os sons eram
os provisórios da base; desde 05/12/2026, os do ElevenLabs (a seção 14).

**As classes (o servidor, `mods/criaturas/src/main/java/com/devilsden/criaturas/novas/dragao/`):**

| classe | o que faz |
|---|---|
| `DragaoDeformado` | a entidade: a fase (`CIRCULO`, `MERGULHO`, `SUBIDA`), o golpe sorteado, a âncora, a fuga da luz (`fugaAte`, `pontoDaFuga`, lidos pelo `fimDaFuga()` e pelo `pontoDaFuga()`), as contagens (`cortesPelaLuz`, `ultimoFim`), o `golpeForcado` (só os GameTests: o golpe de todo mergulho) e o texto do estado para o `/dd novas estado`. Ao carregar do disco, o mergulho vira `SUBIDA` (o alvo não se salva) |
| `ParametrosDoDragao` | os números: o cruzeiro 0,6 e o mergulho 1,4 por tique; o raio do círculo de 18 a 36; o turno de 120 a 240 tiques entre os mergulhos (o primeiro de 20 a 60); o mergulho de no máximo 120 tiques; a subida de 20 a 32 blocos; a fuga da luz de 16 a 24 blocos por 200 a 400 tiques |
| `AlturaDoCeu` | a altura do cruzeiro (a correção A3): o menor de (o telhado mais alto de 9 amostras + 20 a 32) e (o y do alvo + 72) |
| `VooDoDragao` | o voo sem caminho: o giro limitado (4° no cruzeiro, 8° no mergulho), a inclinação até 75°, a subida de 4 blocos diante da parede |
| `ContaDoMergulho` | o fim do mergulho, conta pura, nesta ordem: a luz, o toque (o golpe), a parede, o acerto, o tempo |
| `MetasDoDragao`, `MetaDoAlvoDoDragao`, `MetaDaEstrategia`, `MetaDoCirculo`, `MetaDoMergulho` | as metas: o alvo (o jogador a até 64 blocos no plano; perde a 96), o turno, o círculo sobre o alvo, o mergulho e o golpe |

**A luz.** O `LuzQueAfasta` da base: a luz de BLOCO nos olhos do alvo ≥ 8, ou o dragão no facho dele (a luz na mão, ±35°, até 8 blocos),
corta o mergulho. O dragão foge para longe da luz (16 a 24 blocos) e só volta a mergulhar depois de 200 a 400 tiques.

**O desenho (o cliente, `mods/criaturas/src/client/java/com/devilsden/criaturas/client/novas/dragao/`):** `CamadaDoDragao` (a textura de
128 × 128 declarada, a tabela dos UV), `ModeloDoDragao` (as partes ligáveis pelo `PecasLigaveis`; as poses do círculo, do mergulho com a
mordida ou o arranhão e da subida com as batidas) e `RenderizadorDoDragao` (o corpo inclina com o `xRot` do voo em volta do meio do corpo;
as expressões forçadas das fotos `planar`, `mordida`, `arranhao` e `batendo`). O `RegistroDoDragao` troca o `NoopRenderer` da base.

**As variações pelo UUID (o `AparenciaDoDragao`):** as asas inteiras, rasgadas ou furadas (cada uma por si); 1 ou 2 cabeças meio fundidas;
o pescoço torto (o giro e o tombo de −0,5 a 0,5 rad por segmento desde a revisão; antes ±0,35); os chifres (o par, um quebrado ou nenhum);
os espinhos do dorso; as costelas à mostra; a cauda inteira ou o cotoco; a perna atrofiada; a escala; e 8 texturas.

**A deformação contínua (a revisão de 04/12/2026, a crítica 4: o desenho pouco deformado, a silhueta de cruz e o preto com espinhos que
lembrava o Ender Dragon, [[nada-com-cara-de-padrao]]).** Sem sal novo: as medidas saem da semente do indivíduo por sub-sementes fixas, e
nada disso muda a conta das combinações discretas.
- o pescoço em S de abutre no voo (sobe do peito, a cabeça pende para a frente e para baixo), com o torto INTEIRO também no mergulho (antes,
  pela metade);
- a mandíbula torta (−0,18 a 0,18 rad) e a cabeça tombada para o outro lado;
- a 2ª cabeça FUNDIDA na 1ª: as duas se sobrepõem e dividem o crânio (a 2ª a 2 unidades do meio, girada 0,30 e tombada 0,45 rad; a 1ª cede
  1,2 para o outro lado); antes, 2 cubos lado a lado, cada um com a sua cara;
- os chifres curvos: a base sobe para trás e para fora, e a ponta (um cubo filho, a MESMA área da textura) dobra para baixo e mais para
  fora, o arco do chifre de bode; o quebrado é um toco sem a ponta. Por isso o `COMPARTILHADAS` do `dragao.py` diz 4 chifres, e os PNG
  não mudaram;
- os espinhos desiguais e tortos (a altura de 0,55 a 1,75 e o tombo de −0,45 a 0,45 rad cada), nada da fileira regular;
- a cauda que pende e faz a curva de lado (0,12 a 0,30 rad por segmento, o lado pela semente);
- as asas desiguais: uma mais curta (0,78 a 0,93 do tamanho) e caída (0,05 a 0,22 rad); a RASGADA tem o painel do braço encurtado (0,72) e o
  do meio em farrapo (0,55), além do painel de fora que já não aparecia (a crítica 3: de longe, a rasgada e a inteira pareciam iguais);
- o mergulho de ave de rapina: as asas varridas para trás com as pontas para cima (o V), nada da pipa fechada.

**As poses do golpe (a crítica 5).** A MORDIDA: a mandíbula a 1,15 rad (a da 2ª cabeça a 0,95), a cabeça para cima, as pernas recolhidas
para trás e o corpo a 35° nas fotos. O ARRANHÃO: a boca fechada, as pernas para baixo e para a frente do peito (a coxa a −0,95 rad, a 55°
da vertical, abertas 0,35 rad) com as garras à frente, e o corpo a 15° nas fotos (`INCLINACAO_DO_ARRANHAO`). Na 1ª tentativa da revisão, as
pernas a −1,65 rad ficavam rentes à barriga e sumiam de lado na foto; a coxa a −0,95 as mostra.

Os vértices: o MÁXIMO passou de 732 para **780** (os 2 cubos das pontas dos chifres) e o MÍNIMO continua **392** (a régua é ≤ 800). A
leitura do `/ddc tex estado` na revisão (04/12/2026, 22:00): o máximo da vitrine com 780 vértices, o mínimo com 392, 100% com o
renderizador nosso, 0 textura do jogo. O render é o padrão do `MobRenderer` com o `HierarchicalModel`: o `entityCutoutNoCull` (recorte,
NÃO translúcido).

**As texturas (`lab/texturas_nether/dragao.py`, do zero, por código; nada da Mojang):** 8 arquivos `dragao_01.png` a `dragao_08.png`
(256 × 256, a densidade 2), 4 couros, 2 texturas por couro:

| couro | o nome e o número |
|---|---|
| v0 e v1 | Preto-escama #1F1B1D (31, 27, 29), luma 28 |
| v2 e v3 | Vinho-podre #5C1E24 (92, 30, 36), luma 44 |
| v4 e v5 | Pardo-queimado #6B4A36 (107, 74, 54), luma 80 |
| v6 e v7 | Cinza-cadáver #8A817A (138, 129, 122), luma 130 |

As veias das membranas escuras (a correção C1) são **Carne-viva #B04A4F (176, 74, 79), luma 96**, no Vinho-podre e no Preto-escama; no
Pardo-queimado e no Cinza-cadáver, o Vermelho-ferida #8E1B1B (142, 27, 27). O padrão par (v0, v2, v4, v6) tem as escamas, as cicatrizes
e as escamas soltas; o ímpar, as manchas e as feridas. A barriga é o couro × 1,2; a membrana, o couro × 1,25. A legenda completa, com o nome, o hex, o RGB e a luma de cada cor, sai do próprio `dragao.py`. O
`lab/test_texturas_dragao.py` (21 testes) prova a cobertura de cada área, o contraste das veias, das marcas, dos buracos, dos chifres e
dos dentes, as bordas recortadas das membranas, os UV iguais aos do Java e nada da Mojang.

**Os testes (04/12/2026):**

- JUnit: `AparenciaDoDragaoTest` (as chances, as combinações, os vértices 780 e 392 desde a revisão, as asas, as batidas), `TexturasDoDragaoTest` (os 8
  arquivos, o alfa só 0 ou 255) e `VooDoDragaoTest` (a altura sobre os telhados, as 9 amostras, a parede, o começo e o fim do mergulho).
- Os GameTests (`GameTestsDragao`, no `mods/dev`), cada um num lote só dele: `oTipoRegistrado`; `dragao_mergulha` e `dragao_arranha`
  (a revisão, a crítica 7: o golpe forçado pelo `golpeForcado`; a vida do jogador cai EXATAMENTE o dano do golpe, a mordida 6 e o arranhão
  4, na escala da dificuldade do `Player.hurt`, e em ≤ 100 tiques depois do golpe o dragão está ≥ 8 acima); `dragao_luz` (a pedra
  luminosa: nenhum mergulho em 600 tiques); `dragao_facho` (a tocha na mão, olhando para ele, corta o mergulho; desde a revisão, A FUGA: o
  ponto da fuga a 16 a 24 blocos do jogador no plano, a fuga de 200 a 400 tiques e, com a tocha guardada e o jogador no escuro de novo,
  nenhum mergulho até a fuga acabar); `dragao_teto` (a laje); `dragao_beco` (a revisão: o jogador no fundo de um poço de 3 × 3 com paredes
  de 16, a céu aberto, o dragão de lado: a linha bate na parede, nenhum mergulho em 600 tiques: o "beco fundo" da 2.4); e `dragao_some` (a
  E3: o dragão longe, sobre a torre de 90, não some à vista do jogador).
- A rodada da revisão: o build inteiro e os GameTests pela vaga1, SOZINHOS na máquina (nenhuma outra frente rodando o ruinas: a vaga1 é exclusiva), de 23:37 de 04/12 a 00:41 de 05/12/2026 (`build :dev:runGametest`): **"All 278 required tests passed"** (os 276 de antes, mais o `dragao_arranha` e o `dragao_beco`) e **BUILD SUCCESSFUL em 1 h 3 min 50 s**, nenhum teste falhou (o `QuedaNaMetropoleTest.oCusto` da 1ª rodada, que falhou com outra frente rodando o ruinas junto, passou). Os 21 testes Python das texturas passam.

**A raridade medida, a REVISÃO (04/12/2026, 21:17 a 21:47; a crítica 2).** A 1ª rodada (15:31 a 16:04: 6 pontos, 30 leituras a cada 10 s,
a razão 0,236) NÃO testou a régua: o `u` do dragão muda por janela de 6.000 tiques (o `ParametrosDoNether.DRAGAO_JANELA`), e os 30 × 200
tiques de cada ponto cabiam em 1 janela (no máximo 2). Os 6 pontos eram 6 sorteios do `u`, e os zeros da vila, da floresta e do leito (1
ghast: a chance de 1 dragão é 1/3 por janela) eram o acaso. O 0,236 era ruído, não a medida da regra; a média da conta
`floor(g/3 + u)` é exatamente g/3, e o `PopulacaoDoNetherTest` já a prova. A sugestão de "subir a chance na base" saiu.

O roteiro novo (`novo-dragao-raridade`): em cada um dos 6 pontos, **12 janelas**. Em cada janela, o `/dd dragao pular 6000` (o comando
novo do `mods/dev`, no `VitrineDoDragao`: avança o RELÓGIO do jogo, o `gameTime`, não a hora do dia), os dragões e os ghasts tirados
(o `kill`: o diretor repõe os ALVOS da janela nova, sem a sobra da anterior) e, 20 s depois, o `/dd nether contagem 128`. A conta no
`lab/mede_noite_nether.py --raridade`, o prefixo `nova_dragao_rar2_` (72 leituras):

| ponto | janelas | dragões (média) | ghasts (média) | a razão |
|---|---|---|---|---|
| a metrópole | 12 | 0,25 | 1,0 | 0,25 |
| a vila | 12 | 0,583 | 1,0 | 0,583 |
| o deserto queimado | 12 | 0,917 | 3,0 | 0,306 |
| o vulcão (a borda) | 12 | 0,667 | 2,0 | 0,334 |
| a floresta morta | 12 | 0,25 | 1,0 | 0,25 |
| o leito seco | 12 | 0,417 | 0,917 | 0,455 |
| **o total** | **72** | **0,514** | **1,486** | **0,346** |

**A régua (PROPOSTA) de 0,25 a 0,45 PASSOU: 0,346** (a conta pede 1/3 = 0,333). Por ponto, com 12 janelas, a razão ainda varia (0,25 a
0,58), como deve: com 1 ghast, cada janela dá 0 ou 1 dragão com a chance 1/3. No deserto (3 ghasts, o alvo é sempre 1 dragão), 1 das 12
leituras saiu com 0: o dragão ainda não tinha sido reposto nos 20 s.

**A sobra (o mesmo roteiro, no fim; o prefixo `nova_dragao_acu_`):** na metrópole, 8 janelas SEM o kill, o que o jogador parado vê: os
dragões 1, 0, 0, 0, 0, 0, 1, 1 (a média 0,375 para 1 ghast). O dragão de uma janela NÃO ficou acumulado nas seguintes, embora ele só suma
a mais de 128: o medido vale; o porquê (o voo dele para longe sem alvo, o diretor ou o despawn) não foi investigado nesta revisão.

**As fotos (a revisão de 04/12/2026, 21:55 a 22:15; os roteiros `novo-dragao` e `novo-dragao-shader`, tiradas no jogo, sem e com o
shader).** As pranchas, em `docs/design/estudos/topo-do-nether/` (as `-shader` com o Iris no degrau alto):
- `nova-dragao-mergulho` e `nova-dragao-mergulho-noite` (a crítica 1 e a 8): o dragão SOZINHO (nenhuma vitrine carregada, as mãos vazias
  pelo `clear @s`), a câmera seguindo-o em 30 quadros a cada 6 tiques, cada um com a fase e a distância do `/dd novas estado`. Ao
  meio-dia, sem o shader: o CÍRCULO a ~32 blocos, o MERGULHO, o quadro do golpe a 1,0 bloco do jogador e a SUBIDA até ~27 acima. Nas 4
  sequências (sem e com o shader, de dia e de noite), 2 mergulhos em cada uma, sem FUGA_DA_LUZ; o quadro mais perto de cada mergulho a 1,0
  a 4,8 blocos do jogador (um quadro a cada 6 tiques: a ~19 blocos/s, o golpe cai entre 2 quadros). O dano de cada golpe é provado pelos
  GameTests, não pelas fotos. À MEIA-NOITE sem luz nenhuma (o que o
  jogador vê): o dragão é uma sombra quase sem cor contra o céu escuro, e no golpe a cara dele enche a tela;
- `nova-dragao-variacoes` e `nova-dragao-variacoes-2` (a crítica 3): uma peça por linha, de lado, de cima e de 3/4 pela frente, com o que o
  `/ddc tex estado` disse que aquele dragão liga e os vértices: o MÁXIMO (780: as 2 cabeças, os 6 espinhos, as costelas, os chifres, a cauda
  inteira, a asa furada), o MÍNIMO (392: uma cabeça, as 2 asas rasgadas, sem chifres, o cotoco), o pescoço quebrado, os chifres (o par, um
  quebrado, nenhum), as costelas, o cotoco, a perna atrofiada, as 2 cabeças, as 3 asas (inteiras, rasgadas, furadas, a mesma textura v6),
  o grande e o pequeno. O `/dd tex vitrine` acha o PRIMEIRO UUID que cumpre os traços: na 1ª tentativa, com a mesma textura, o máximo, o
  pescoço quebrado e as costelas saíram o MESMO dragão; a 2ª usa texturas e traços que os separam;
- `nova-dragao-poses` (a crítica 5): o voo, a mordida, o arranhão e as batidas, de lado de perto, de 3/4 e de baixo pela frente: na
  mordida, a boca escancarada (o vermelho da boca de baixo); no arranhão, as pernas e as garras à frente;
- `nova-dragao-vitrine`: as 8 texturas ao meio-dia, de baixo (a silhueta: o pescoço em S e as asas desiguais, nada da cruz), à
  meia-noite SEM luz e à meia-noite com a luz invisível 13 (só para ler as cores);
- `nova-dragao-distancia` (a crítica 6): o v6 e o v0 contra o céu a 8, 16, 32, 48, 64 e 96 blocos.

**O shader e a distância (a crítica 6, medido nas fotos de 04/12/2026 pela luma Rec. 709 dos pixels do dragão menos a do céu do
meio-dia, ~100).** O render é o recorte (`entityCutoutNoCull`), não o translúcido: o clarão é a NÉVOA do pacote de shader, que clareia
do mesmo jeito a laje ao longe. Sem o shader, o v0 (Preto-escama) fica 65 a 79 abaixo do céu de 8 a 96 blocos, e o v6 (Cinza-cadáver) 13
a 26 abaixo. Com o shader, o v0 fica 23 abaixo do céu a 8 e a 16 blocos e já 25 ACIMA a 32 (o v6: 14 e 15 acima a 8 e 16, 25 acima a
32): **entre 16 e 32 blocos, o dragão troca o escuro pelo claro e vira a silhueta pálida**; a 48 ou mais, é um ponto pálido do tamanho
de poucos pixels. Ele voa de 20 a 32 acima do telhado: com o shader, o jogador o vê quase sempre pálido no céu. Nada no dragão causa isso;
a decisão (a névoa do pacote, ou aceitar) fica para o dono.

**O custo da frente** (a crítica 9; [[plano-max-5x]], [[estimar-custo-antes]]): a revisão começou às 19:41 de 04/12/2026 com a semanal (todos os modelos) em
19% pelo `get_usage` e estava em 23% às 22:20, antes do build inteiro, e em 25% às 00:45 de 05/12, no fim (a conta é da semanal da conta inteira: as frentes da gárgula e do
anjo rodaram ao mesmo tempo, então os 6 pontos são o teto do custo desta frente, não a medida dela). As horas de máquina desta frente: o
jogo 47 min (as fotos sem o shader 2 vezes, ~5 min cada; a raridade 30 min; as fotos com o shader 7 min), os testes da vaga leve 31 s e o
build inteiro com os GameTests 1 h 4 min; a espera na fila das vagas (os builds e as rodadas da gárgula e do anjo) somou ~1 h 20 min.

**As recusas da crítica.** Nenhuma das 10 correções foi recusada. A observação de design do crítico fica para o dono, sem mudança: pela
regra aceita (2.5), na luz posta o dragão não mergulha mas continua circulando sobre o jogador; e o facho do item que acende, na mão do
jogador do mundo novo, corta o mergulho sempre que o jogador aponta para ele (foi a causa da FUGA_DA_LUZ das fotos da 1ª rodada).

Fim da 13.2.

### 13.3 A gárgula

A frente da gárgula escreve abaixo desta linha.

A frente `novo-gargula` (04/12/2026, saída do `novo-base`; o pedido do dono: "as três juntas, do jeito que você propôs"). Tudo PROPOSTA
até o dono jogar; as cores pelo nome e pelo número (o dono é daltônico).

- **O comportamento** (`novas/gargula/Gargula`, a máquina de estados no `tick` do servidor; os números em `ParametrosDaGargula`):
  - PEDRA → ACORDANDO pelo `EstadoDaEstatua` (a janela do `NoiteDoNether.emPanico`, a bolha do início, o Pacífico), conferido a cada 10
    tiques escalonados pelo UUID (o acordar atrasa no máximo 0,5 s); 30 tiques de transição e o `gargula.acordar`; ACORDADA pousada no
    poleiro, vigiando (a cabeça segue o jogador a até 16).
  - O alvo, a cada 20 tiques: o jogador em sobrevivência a até 40 no plano, com a linha VISUAL livre do olho DEBRUÇADO dela (o olho 0,6
    para o lado dele: do meio do bloco do poleiro, a linha para quem está no pé do prédio passaria pelo próprio bloco) aos olhos dele, fora
    da luz, num chunk com as entidades rodando, e no máximo 3 gárgulas no mesmo jogador.
  - O planar pela velocidade direta, 0,5 bloco por tique, pela conta pura `ContaDoPlanar` (a A7: a reta até 70° de descida; mais íngreme, a
    espiral de raio 3 a 5 pelo UUID em volta do eixo do alvo, a 70°, até a descida caber, nunca abaixo do alvo + 4). O controle do voo é o
    `ControleDoVooDaGargula` (o `FlyingMoveControl` do jogo, que fica quieto no voo direto: o dele, parado, desliga o `noGravity`). Sem a
    linha COLLIDER livre, a `FlyingPathNavigation` (sem abrir porta).
  - O golpe: o dano 4 a cada 20 tiques, a até 2 no plano e 2,2 na altura, com a `Percepcao.linhaDoGolpe`, o `gargula.golpe`. **Ela fica no
    ar ao lado do jogador, à altura do peito dele, e golpeia a cada segundo** (a 3.4 da especificação: o ataque "no chão", corpo a corpo,
    voando baixo); NÃO sobe depois do golpe: o "mergulha, golpeia e sobe" é o do dragão (2.4). Cada golpe que acerta zera a conta dos 30 s,
    e ela só larga o jogador pela volta do relógio (22.500 + a rampa), pelo alvo que deixa de valer (o espectador, o criativo, a morte, mais
    de 60 no plano) ou por 30 s sem acertar; aí larga (5 s sem procurar) e volta a vigiar no poleiro; o alvo num chunk sem as entidades
    rodando (a B9): larga e volta. (A legenda da 1ª prancha da noite e o resumo da frente diziam "golpeia, sobe e volta": estava errado, e
    foi corrigido na crítica de 04/12/2026; veja abaixo.)
  - A luz (3.7): o alvo com a luz ≥ 8 nos olhos não é escolhido; já no alvo, a luz nos olhos dele ou o FACHO dela: o recuo de 4 a 6 blocos
    (UUID) para longe dele e a espera de 3 a 5 s (UUID); os pés na luz: o freio de 30 a 50% (`LuzQueAfasta`).
  - A volta (3.5): de 22.500 + a rampa (ou 60 s sem alvo): sobe reto 0,3/tique até o poleiro + 2, segue em linha reta acima dele (a batida
    na parede sobe mais 4, até +16), desce 0,2/tique e encaixa no centro do bloco com o giro de origem; com 40 s sem chegar, a navegação do
    voo. O poleiro quebrado: a borda firme mais perto a até 6 (o apoio firme e 2 de ar); aceso: a escura a até 8; nenhuma: o chão onde ela
    está.
  - A pedra (3.6): a janela fechada, pousada → PETRIFICANDO (30 tiques, o `gargula.petrificar`) → PEDRA; fora do pouso, a gravidade de volta,
    cai a prumo e só petrifica com o `onGround` (nada flutuando).
  - **Desvio da especificação (3.1), registrado:** o alvo, o planar, o golpe, a volta, a vigia e o recuo NÃO são metas separadas: rodam na
    máquina de estados do `tick`, porque na pedra e nas transições o `isImmobile` desliga as metas (e o acordar precisa rodar ali) e porque
    o planar é tique a tique pela velocidade, como o `VooDoDragao`. O golpe não usa o `MeleeAttackGoal`: a mesma cadência (20 tiques) e a
    mesma linha. O `MetasDaGargula` registra só o boiar na água.
  - **O tique da pedra parada** (a seção 10): no servidor, a estátua de pedra com o apoio embaixo roda o tique inteiro 1 vez em 20 (o fogo, o
    vazio, a física); nos outros, nada (o apoio é conferido a cada tique: sem ele, o tique inteiro, e ela cai).
  - O gancho dos testes: `Gargula.bolhaDosTestes` (nulo no jogo; o mundo dos GameTests não é do tipo do ermo).
- **Onde aparece** (`ruinas/estatuas/PoleirosDasGargulas`, a conta pura, o sorteio próprio pela semente do prédio e o sal
  `estatua/gargula`, um `SplittableRandom` novo: o da planta não é tocado): o estado ≥ 0,4; as chances da 7.2 (a IGREJA 70%, a TORRE 30%,
  o EDIFICIO 25%, o HOSPITAL, a ESCOLA, o BANCO, a DELEGACIA, a ESTACAO e o SHOPPING 20%, o SOBRADO 10%); de 1 a 2 (a igreja até 3); o canto
  (50%: no quadrante do canto, a coluna mais alta do `Volume`, no empate a mais para o canto), o meio de uma borda (30%: a 1ª coluna do
  telhado de fora para dentro na linha do meio) ou o degrau da torre escalonada (20%: a beira do telhado de baixo com a parede da torre, 3
  ou mais acima, a até 4 colunas; sem degrau, um canto); nunca o canto do lote; a faixa do topo do `Volume` + 1 ao piso + 4; o giro para
  fora (do centro à coluna) com ±15°. **Nenhum bloco muda** (só entidades): as digitais não mudam por esta frente.
- **O desenho** (o cliente, `client/novas/gargula/`): a `CamadaDaGargula` (128 × 64, 1 pixel por unidade; o lado direito é o espelho; os
  planos que se veem por trás, as 4 membranas, as orelhas, a barba, a língua e as garras, têm as COSTAS: a cópia virada meia volta, com a
  mesma área da textura espelhada, 0,1 unidade atrás, para a luz do lado de trás usar a normal certa), o
  `ModeloDaGargula` (`HierarchicalModel`, as peças ligáveis pelo `PecasLigaveis`), a `PoseDaGargula` (a conta pura no main: as 4 poses de
  pedra com os pés SEMPRE no bloco, o `apoiar` desce o quadril até a sola mais baixa tocar o chão e centra os apoios, nada além da
  beirada; a pose viva agachada, andando, voando, o golpe), o `RenderizadorDaGargula` (a textura de pedra ou a `_acordada`, trocada na
  metade dos 30 tiques do acordar e do petrificar; a pose suavizada τ = 4 tiques; o corte de longe a 48: a face, as garras, a língua e a
  barba) e a `CamadaDosOlhosDaGargula` (o `RenderType.eyes` do `gargula_olhos.png`, só nos sorteados, 1 de 3, e só acordada).
- **A aparência** (`AparenciaDaGargula`, pelo UUID): a textura 1 de 8 (4 pedras × 2 rachaduras); os chifres (nenhum 15%, curtos 25%, curvos
  25%, de bode 20%, um quebrado 15%); o focinho comprido 40%; as orelhas 35%; a barba 20%; a língua 25%; a face (a careta, a boca, os olhos
  vazios); as asas (abertas 40%, a capa 35%, uma quebrada 25%); a cauda (inteira 60%, o cotoco 25%, sem 15%); a pose 1 de 4; os olhos 1 de
  3; a escala 0,90 a 1,10; o giro da cabeça ±0,35 rad. Os vértices pela conta: de **396 a 660** (eram 380 a 620 antes das costas dos
  planos, a crítica de 04/12/2026: 24 por cubo, 4 pela face, 8 pelos outros planos).
- **As texturas** (`lab/texturas_nether/gargula.py`, tudo gerado do zero, nada da Mojang): as 4 pedras Basalto-sujo #3A393B (58, 57, 59;
  luma 57), Pedra-de-telhado #5B5955 (91, 89, 85; luma 89), Arenito-encardido #8E7D62 (142, 125, 98; luma 127) e Calcário-claro #A7A196
  (167, 161, 150; luma 161), manchadas em 3 tons, com o encardido e as arestas gastas; P1 as rachaduras finas, P2 a pedra lascada; a
  rachadura é a pedra x0,45 (≥ 30 de luma abaixo); o olho é o buraco de Preto-fuligem #1A1414 (26, 20, 20; luma 21). As 8 `_acordada`: as
  mesmas rachaduras ABERTAS (desde a crítica de 04/12/2026, sempre 2 pixels de largura e 40% descendo 1; antes, 60% ganhavam 1 pixel) mais
  as FENDAS DO DESPERTAR (iguais nas 8: o rasgo do peito, a testa partida, as costas ao longo da espinha e a frente das coxas; nunca nas
  órbitas nem na boca): o miolo passou de 38 a 46 pixels para 98 a 141 por textura (medido nos PNG), o Carne-viva #B04A4F (176, 74, 79; luma 96) no Basalto-sujo e Vermelho-ferida #8E1B1B
  (142, 27, 27; luma 51) nas outras (≥ 36 de luma da pedra), a língua de Carne-viva. O `gargula_olhos.png`: a Brasa #E2571E (226, 87, 30;
  luma 112) e a Brasa-fraca #7A2A12.
- **O dev:** a `VitrineDaGargula` (as 8 variantes e os traços `pose=`, `chifres=`, `asas=`, `cauda=`, `face=`, `olhos`, `maximo`, `minimo`
  e os outros da `cumpre`; desde a crítica de 04/12/2026, `textura=K`, a textura K no lugar da da ordem); os roteiros `novo-gargula`, `novo-gargula-shader` e `novo-gargula-recon` (as linhas no 05 vão com a
  integração, a D2).
- **As provas:** os JUnit `AparenciaDaGargulaTest`, `PoseDaGargulaTest` (os pés no chão do modelo nas 4 poses em 20.000 UUIDs),
  `ContaDoPlanarTest`, `TexturasDaGargulaTest` (criaturas) e `PoleirosDasGargulasTest` (ruinas); o pytest `lab/test_texturas_gargula.py`
  (15 casos, a UV igual à do Java); os GameTests do `GameTestsGargula`: 10 verdes em 04/12/2026 às 15:24 e, com o ajuste da crítica, 14
  verdes às 20:56.
- **As medidas (04/12/2026, o GameTest no worktree `wt-novo-gargula`):**
  - o planar e o golpe: o poleiro a 10 e o jogador a 12, o 1º golpe no tique 67 (o acordar leva 30); o poleiro a 40 e o jogador a 8 (a
    espiral), no tique 127;
  - a volta (de 22.700 a 24.100) e o poleiro quebrado: de PEDRA, no chão, no poleiro (±0,5) ou na borda;
  - **o custo da pedra:** 40 gárgulas de pedra de dia, **0,111 ms por tique** (a régua: ≤ 0,5). A 1ª medida, com o tique inteiro a cada
    tique, deu 1,330 ms (a régua furada): daí o tique da pedra parada;
  - **a raridade, no mundo** (a semente 20261003, o `/dd novas estado 256` nas 2 rotatórias mais perto, só os chunks carregados): 2 gárgulas
    num prédio (as 2 no telhado, em y 75) a até 256 da 1ª e 3 a até 256 da 2ª (2 numa torre, em y 163). O custo do passo da geração no log
    (`[estatuas] o passo`, a cada 1.000 chunks com plantas) não saiu nas rodadas curtas: fica para a integração, no `novo-cidade`.
- **As fotos** (04/12/2026, os roteiros `novo-gargula` e `novo-gargula-shader`, a semente 20261003; as legendas com as cores por nome e
  número): `docs/design/estudos/topo-do-nether/nova-gargula-1-predio.jpg` (o prédio de verdade ao meio-dia, de longe e a 4 blocos, e a
  torre), `nova-gargula-2-vitrine.jpg` (as 8 de pedra e acordadas, a meia-noite com os olhos de Brasa), `nova-gargula-3-poses.jpg` (as 4
  poses, os chifres, a mais completa e a mais simples), `nova-gargula-4-noite.jpg` (o acordar, o planar, a volta, a pedra ao amanhecer) e
  `nova-gargula-5-texturas.jpg` (as 17 texturas). Sem e com o shader.

**A crítica de 04/12/2026 e o ajuste (o ramo `novo-gargula`, depois do f2a0197b).** As 8 correções, uma a uma:

1. **"Golpeia, sobe e volta" não era o que o código faz** (a trava de coerência). O código segue a 3.4 da especificação aprovada pelo
   dono ("do jeito que você propôs"): o ataque corpo a corpo, no ar ao lado do jogador, a cada segundo. O errado era o texto (a legenda 6
   da prancha da noite e o resumo da frente). **Corrigido o texto, não o código** (o caminho b da crítica): o "mergulha, golpeia e sobe" é
   o do dragão (2.4), e o pedido do dono para a gárgula é "descem planando e atacam". Se o dono quiser a gárgula também subindo entre os
   golpes, é uma mudança pequena no `Gargula.cacar` (depois do golpe, subir 4 a 6 e mergulhar de novo), com o GameTest da subida.
2. **A foto do golpe no escuro:** o roteiro da noite agora acorda a gárgula às 15.000 (o escuro, não o fim da tarde) e, com o jogador em
   sobrevivência (a resistência III, para a vida cair sem matar), vira a câmera para ela (`tp ... facing entity`) e fotografa o golpe 2
   vezes, com o `data get entity @s Health` e o `Pos` no log e o `/dd novas estado 8` (a posição dela) a cada foto; o inventário limpo
   (`clear @s`) e, só para a foto, o bloco de luz invisível de nível 7 um bloco atrás da cabeça do jogador (nos olhos dele, 6: abaixo dos 8
   que afastam). A gárgula da noite é de
   Calcário-claro e com os olhos de Brasa (`textura=6 olhos`). A câmera é o próprio jogador (o roteiro não tem a 3ª pessoa): a foto mostra
   a gárgula a menos de 2 blocos, do ponto de vista de quem apanha. **O facho, visto no jogo:** na 1ª rodada (04/12/2026, 21:51) o
   jogador tinha o kit do mundo novo (4 tochas, a tocha na mão); quando a câmera virou para ela, a 7,3 blocos, ela recuou para mais de 8
   e não golpeou (o `/dd novas estado 8` vazio, a vida em 20,0): é a regra 3.7 funcionando. O roteiro passou a limpar o inventário
   (`clear @s`) antes do golpe. **O golpe, medido e sem foto (05/12/2026, 00:50):** com a luz 7 e o `brilho 1.0`, ela golpeou a ~1,04
   bloco (ela em 400,09 200,0 27,5; o jogador em 400,5 200,0 28,46) e a vida caiu de 20 para 17,8; mas a foto, tirada com a câmera
   colada nela, saiu escura e sem forma, e o passo para trás (`tp @s ^ ^ ^-1.6`, que segue a inclinação do olhar) levou o jogador para
   fora da plataforma: ele caiu e as fotos seguintes da rodada sem shader viraram a tela da morte. Na prancha da noite, o 5º quadro
   (ela descendo sobre o jogador, as asas abertas) leva o golpe medido na legenda, e a volta, o poleiro e a pedra ao amanhecer vêm da
   rodada com o shader (a das 22:04, antes do passo). O roteiro passou a dar o passo na horizontal (`execute rotated ~ 0 run tp @s
   ^ ^ ^-1.6`); a rodada não foi refeita (a fila da vaga, ~1 h).
3. **As membranas pretas:** a causa era a da crítica (o plano de uma face só, a luz do lado de trás pela normal da frente). As costas dos
   planos (acima, "O desenho"); a vitrine ganhou a foto das COSTAS das 8 (as membranas vistas por trás).
4. **O acordar que não se via:** as rachaduras abertas em 2 pixels e as fendas do despertar (acima, "As texturas"); o miolo de ~3 vezes a
   área. As 3 fotos do acordar de longe saíram; no lugar, o par de perto (a 3 blocos, pedra e acordada no mesmo ângulo, a vitrine) e, na
   noite, a pedra de perto ao anoitecer e a acordada de perto às 15.000 (a 4 blocos).
5. **As poses e os chifres** agora de Calcário-claro (167, 161, 150) (o `textura=6` da vitrine), com o nome de cada traço escrito na
   prancha embaixo de cada uma (o `CustomName` não aparece: as fotos escondem o HUD) e as câmeras dos chifres e do máximo e do mínimo mais
   altas e mais longe (o olho do espectador fica 1,62 acima do `tp`: a 2,8 blocos e com 5° para baixo, as do meio ficavam fora da foto).
6. **Os GameTests que faltavam** (o `GameTestsGargula`, agora 14): `oFachoFazAGargulaRecuar` (a tocha na mão, o olhar nela),
   `aLuzQueAcendeFazAGargulaRecuar` (o glowstone posto ao lado da cabeça com ela já caçando), `aQuartaGargulaNaoEscolheOJogador` (o teto de 3),
   `oPoleiroAcesoElaPousaNaBordaEscura` (o bloco de luz 9 no poleiro e a saliência escura a 2) e, no `aGargulaDesceEmEspiral`, o ângulo da
   descida real a cada tique acima do chão da espiral (≤ 70,5°).
7. **A foto de frente no parapeito** ao meio-dia (a câmera no ar, do lado de fora da quina, a ~4 blocos).
8. **O custo:** a cota semanal medida pelo `get_usage` no começo deste ajuste: 19% (Weekly, todos os modelos; o reinício em 10/12/2026);
   no fim (05/12/2026, 00:55), 25% (os 6 pontos incluem as frentes do dragão e do anjo, que rodaram ao mesmo tempo). A cota da frente de antes (o f2a0197b) não foi medida e não se reconstrói. **Recusado, com o porquê:** o custo do
   passo da geração (`[estatuas] o passo`) continua para a integração: o log só o escreve a cada 1.000 chunks com plantas, e os roteiros
   curtos da frente não chegam lá; medir pede o roteiro longo da cidade (o `novo-cidade`).

**As medidas do ajuste (04/12/2026; o build e o `:dev:runGametest` pela vaga às 20:53, BUILD SUCCESSFUL em 13 min 57 s; os 284 GameTests
do dev verdes, os 14 da gárgula entre eles):**
- o facho e a luz que acende: com ela a 4,85 no plano, no tique 51, a luz; em 100 tiques ela foi a 9,05 (o recuo de 4,20) e não golpeou
  mais (os 2 testes deram os mesmos números: o mesmo cenário, e o recuo pelo UUID dos 2 caiu perto);
- o teto: 4 acordadas em volta de 1 jogador, no máximo 3 caçando juntas em 300 tiques;
- o poleiro aceso (a luz 9 no poleiro, 7 na saliência): de PEDRA, no chão, na saliência escura a 2 blocos;
- a espiral (o poleiro a 40, o jogador a 8): a descida real mais íngreme 70,0° em 72 tiques de voo descendo acima do alvo + 4; o 1º golpe
  no tique 127 (o mesmo de antes); o poleiro a 10: 41,7° em 12 tiques, o golpe no tique 67;
- o custo da pedra: 40 de pedra de dia, 0,0684 ms por tique nesta rodada (a régua ≤ 0,5; antes, 0,111: a mesma conta, a máquina com
  outra carga).

Fim da 13.3.

### 13.4 O anjo adormecido

A frente do anjo escreve abaixo desta linha.

A frente `novo-anjo` (04/12/2026; a especificação 08, 4.2 a 4.4, 6.3, 7.2 e 9; tudo PROPOSTA até o dono ver as fotos). Nada está no main.

- **O comportamento** (`novas/anjo/`): o `AnjoAdormecido.passoDoServidor` (antes do `super.tick()`):
  - a troca de pose pela hora (o `EstadoDaEstatua.acordada`, o mesmo relógio da gárgula), conferida no máximo 1 vez a cada 10 tiques
    e SÓ num tique em que ninguém olha: o anjo nunca muda de pose na frente de ninguém; o `/dd novas acordar|petrificar` (o
    `forcarAcordada`) desliga a troca pela hora;
  - o alvo (`MetasDoAnjo.reverAlvo`, a cada 20 tiques, FORA das metas: o congelado fica sem IA pelo `isImmobile`): o jogador em
    sobrevivência mais perto, a até 40 no plano e 64 na altura; perde a 64; ele não precisa ver o jogador;
  - o OLHAR (`OlharSobreOAnjo`, a cada tique, com alvo ou com alguém a até 16): olhado se algum jogador não espectador e não cego (o
    `BLINDNESS`, ou o `DARKNESS` no auge, ≥ 0,9) a até 128 tem algum dos 3 pontos (os olhos, o peito, os pés + 0,2) no cone de 80° (o
    `LugarDeNascer.naTela`) do olhar de agora OU do previsto 2 tiques à frente (a variação do giro guardada por jogador, 1 vez por tique:
    a A4), com o raio `VISUAL` livre (o vidro não esconde, a pedra esconde); a memória de 6 tiques; o orçamento de 64 raios por tique
    (esgotado, conta como olhado: na dúvida, congela). No tique em que congela: a navegação para, o andar zera. A luz não entra;
  - a `MetaDoAnjo` (descongelado): anda até o alvo a cada 10 tiques e golpeia a até 1,6 (a linha do golpe livre, a cada 25 tiques, o
    som `anjo.golpe`); o passo (`anjo.passo`) só toca descongelado.
- **A aparência** (`novas/aparencia/AparenciaDoAnjo`, pelo UUID, 11 sais `anjo/*`): a textura (8), as asas (inteiras 30%, 1 quebrada
  35%, as 2 quebradas 20%, os tocos 15%), o rosto (o sereno 40%, o rachado 35%, o sem rosto 25%), o sono (as mãos nos olhos 20%, no
  peito 30%, os braços caídos 30%, 1 braço estendido 20%), o antebraço quebrado (20%), o véu (35%), a cabeça inclinada (±0,30 rad;
  reta abaixo de 0,10) e o tamanho (0,95 a 1,08). Medido no `AparenciaDoAnjoTest` (100.000 UUIDs): as chances a ±1,5 ponto, mais de 4.000
  combinações e a mais comum em até 1%.
- **O desenho** (`client/novas/anjo/`): a `CamadaDoAnjo` (128 × 64, a UV toda nossa: a túnica em 2 cubos, o torso, a cabeça com o véu,
  as 3 faces em 2 metades de plano com a fenda atrás, os braços com o antebraço ou o toco, as asas com o osso, 2 penas em plano, a pena
  rasgada e o toco), o `ModeloDoAnjo` e o `RenderizadorDoAnjo` (a escala 0,93 × o tamanho): o sono (as 4 poses), a noite (os pés, o
  balanço da túnica, os braços que sobem de 16 a 3 blocos, as asas abertas, a cabeça que tomba e o rosto que RACHA AO MEIO a até 2,5:
  as metades da face se afastam e a fenda aparece), o passo PRESO: congelado, o cliente não atualiza a fase do passo, os braços nem a
  fenda (a pose fica no meio do movimento). O `/ddc tex expressao anjo sono|noite|passo|golpe|livre` força a pose nas fotos. Os
  vértices MEDIDOS no jogo (`/ddc tex estado`, 04/12/2026, 17 anjos): de 300 a 340 por anjo; abaixo da régua de 430, por isso o corte de
  longe da especificação não foi feito (o desvio: não havia o que cortar).
- **As texturas** (`lab/texturas_nether/anjo.py`, `gera_texturas_nether.py --so anjo`; o `lab/test_texturas_anjo.py`, 18 casos): 8, a
  pedra (o índice / 2: Mármore-encardido #B9B4A8 (185, 180, 168), luma 180; Calcário-cinza #8F8B83 (143, 139, 131), luma 139;
  Granito-rosado-sujo #8A6F68 (138, 111, 104), luma 116; Pedra-de-túmulo #5F5D5A (95, 93, 90), luma 93) e o musgo seco (o índice % 2:
  pouco ou muito; o tom a ≥ 30 de luma da pedra: Musgo-seco #6B6A3C (107, 106, 60), luma 103, no mármore e no calcário com pouco;
  Musgo-seco-escuro #4C4B2A (76, 75, 42), luma 73, no calcário com muito e no granito; Musgo-seco-claro #8E8C55 (142, 140, 85), luma 136,
  na pedra de túmulo); a sujeira escorrida e as rachaduras de Preto-fuligem #1A1414 (26, 20, 20), luma 21; a fenda: o miolo
  Preto-fuligem e a borda Carne-viva #B04A4F (176, 74, 79), luma 96, ou, no granito e na pedra de túmulo (a Carne-viva fica a menos
  de 30 deles), o Vermelho-ferida #8E1B1B (142, 27, 27), luma 51 (a C3; a fenda é pintada sem o grão, para a régua valer na cor
  exata). Na 1ª rodada de fotos os riscos de sujeira compridos em todas as faces liam como buracos pretos: ficaram curtos (1 a 3) e
  em 35 a 60% das faces, e as dobras da túnica mais claras (x0,90) e mais espaçadas.
- **Onde aparece** (`ruinas/estatuas/LugaresDosAnjos`, pela semente do prédio com o sal `estatua/anjo`; o `LugaresDosAnjosTest`):
  a IGREJA (75% sorteado; 1 ou 2; diante da fachada 40%, num lado 35% ou nos fundos 25%, a 2 blocos da parede, ou a 1 sem lugar a 2,
  sempre a 1,5 ou mais do eixo da porta), a PRACA (50%; 1 ou 2 na calçada com 3 de ar) e o PARQUE (60%; 1 a 3 na calçada, fora do
  chafariz). A fachada e os fundos da igreja são a 1ª e a última fileira (sem a borda do lote) com 3 ou mais blocos construídos na faixa
  do eixo ±3, e um ponto CERCADO de construído nos 4 lados (sem contar a borda) é recusado: até 05/12/2026 a conta tomava a parede do
  lote por fachada e punha o anjo DENTRO da nave, sobre os bancos (achado no mundo novo; o `aIgrejaNuncaDentro` prova nas 4 frentes e
  3 tamanhos). MEDIDO sobre os prédios do `Arquiteto` (600 de cada, nas 4 frentes, 05/12/2026): a igreja (18 × 24) com anjo em 72,8%
  (antes 62,8%; o resto não coube no lote), a praça (17 × 17) em 50,8%, o parque (24 × 24) em 59,7%.
- **O custo do olhar** (MEDIDO no jogo, 04/12/2026, a rodada `novo-anjo`, `/dd novas olhar`): 1 anjo acordado, com alvo e olhado, numa
  janela de 1.200 tiques: a média de 0,0233 ms por tique e o pior de 0,1251 ms (a 3ª rodada: 0,0239 e 0,1358); 1 raio por tique (o pior), longe do teto de 64. O
  `OrcamentoDoOlhar` escreve a linha `[anjos] o olhar` no log a cada janela.
- **As provas:** os JUnit `AparenciaDoAnjoTest`, `OlharSobreOAnjoTest` (o 79° vê e o 81° não, o previsto, a memória de 6, o cego, o
  espectador, a parede, os 128, o orçamento esgotado), `TexturasDoAnjoTest` e `LugaresDosAnjosTest`; os GameTests `GameTestsAnjo` (um lote
  cada: de dia é pedra; à noite, de costas, acorda e anda; olhado, não anda; congela em até 2 tiques depois do olhar (o teste vira o
  jogador no tique 60 e confere no 62: a ordem entre o tique do teste e o do anjo não é fixa); a pedra esconde e o vidro não; basta 1
  olhar e a memória solta; de costas, ele golpeia; desde 05/12/2026, ao amanhecer, olhado, segue acordado e só dorme de costas; a luz
  não o afasta); a vitrine `/dd tex vitrine anjo` (as 8 texturas e os traços do
  `AparenciaDoAnjo.cumpre`). O build inteiro verde e os GameTests verdes ("All 278 required tests passed", os 8 do anjo entre eles;
  04/12/2026 23:32, pela vaga); com os 2 novos, 280 (05/12/2026 02:56).
- **As fotos** (`mods/dev/roteiros/novo-anjo.txt` e `novo-anjo-shader.txt`; as pranchas `nova-anjo-*.jpg` em
  `docs/design/estudos/topo-do-nether/`): as 8 texturas, as 4 poses do sono, os 3 rostos e o véu de perto, as asas, a noite, o passo, o
  golpe (a fenda) e a PROVA DO OLHAR (a cena B: olhado, dorme; de costas por 3 s, acorda e anda; a foto o pega congelado; 3 s depois,
  no mesmo lugar; o `/dd novas estado` grava DORMENTE e depois ACORDADO/CONGELADO). Desde 05/12/2026 também `nova-anjo-mundo.jpg`
  (a igreja, a praça e o parque do mundo novo), `nova-anjo-longe.jpg` (48 e 64 blocos) e o olhar na igreja com a noite de verdade.

**A revisão pela crítica (05/12/2026; os 9 itens da crítica independente do anjo).** Aplicados:

1. **O xadrez nos tocos:** a ponta partida (o toco do antebraço e o da asa) é agora a pedra "de dentro" (x1,15), 1 lasca (x1,05) num
   canto e 1 rachadura Preto-fuligem #1A1414 (26, 20, 20) ligada pelos lados (`rachadura_do_toco`, do meio para fora, com 1 dente); o
   `test_os_tocos_sem_xadrez` proíbe a janela 2 × 2 alternada e o texel diferente de todos os vizinhos, e o
   `test_a_regra_do_xadrez_pega_o_defeito_antigo` prova que a regra pega o desenho velho.
2. **A fenda de longe:** a fenda é peça OPCIONAL (`registrar(..., true)`), ligada só com o rosto aberto (o golpe); os planos ficaram a
   0,13 px um do outro (a fenda no z −4,12, as metades no −4,25; antes −4,02 e −4,06, a 0,04 px). As fotos de 48 e 64 blocos, sem e com o
   Iris, não mostram o pontilhado (`nova-anjo-longe.jpg`, `nova-anjo-shader.jpg`). O limite: a janela do jogo de teste tem 854 × 480 e a
   foto é parada; o tremor ao andar só se vê jogando (fica para a partida do dono).
3. **A prova no mundo novo:** o `/dd novas ir_anjo igreja|praca|parque INDICE VISTA DIST ALT` (`mods/dev/.../IrNoAnjo.java`) leva a
   câmera ao anjo gerado (a conta do `LugaresDosAnjos`, a até 8.000 blocos, nas vilas e nas metrópoles; se o anjo já está no mundo, pela
   posição dele). Na 1ª rodada o anjo da igreja NÃO apareceu: a conta punha o ponto dentro da nave (o conserto está acima, em "Onde
   aparece"). Na rodada de 05/12/2026 01:26 (sem o shader): o anjo da igreja (2539,5; 775,5) DORMENTE de dia e olhado à noite (o relógio
   do jogo às 18.000, o jogador em sobrevivência); de costas 3 s: ACORDADO/CONGELADO em (2541,6; 782,4); de novo: em (2542,9; 783,9),
   colado na câmera, com a fenda aberta. A praça (1053,5; 70; 2304,5) e o parque (−1979,5; 70; 8324,5): DORMENTE, gerados. Na rodada com
   o Iris (01:33 a 01:40) o anjo chegou antes da 3ª foto e MATOU o jogador de teste ("slain by Sleeping Angel", às 01:38:59): o jogo com
   o shader anda mais devagar entre os passos do roteiro. É a mecânica certa; a foto ficou na prancha.
4. **Parado, dá medo:** as pálpebras subiram para as fileiras 2 e 3 do rosto, na pedra −40 de luma (o que já era: o Preto-fuligem só na
   rachadura); as lágrimas ficaram com 4 texels (do canto do olho ao queixo) no tom de escorrido (a pedra −32); a barra da túnica desce
   até o chão (`CamadaDoAnjo.BARRA_ATE_O_CHAO`, 1,25) e só a ponta dos pés (0,5 px) aparece. **Recusado em parte:** o pedestal rachado
   não foi feito: a crítica deu as 2 saídas e a túnica até o chão resolve o mesmo defeito (os pés de boneco) sem mudar a altura do anjo
   nem a caixa de colisão. O pedestal fica como proposta, se o dono quiser.
5. **O custo da frente:** o `get_usage` da semanal (todos os modelos) marcava 26% no começo desta revisão (05/12/2026 ~01:00) e ainda 26% no fim
   (05/12/2026 02:57: a leitura é em pontos inteiros, então a revisão custou menos de 1 ponto); as 3 frentes das criaturas correm juntas, então a parte só do anjo não se separa por essa leitura. A máquina: 4 rodadas de
   fotos de 6 a 7 minutos cada (o anjo e o anjo com o Iris), 5 vagas leves de 1 a 3 minutos, o build inteiro (1 h 12 min 39 s, das 01:41 às 02:53) e 2 rodadas dos GameTests (1 a 2 min cada).
6. **Os 2 GameTests novos:** `aoAmanhecerSoDormeSemOlhar` (acordado e olhado quando o relógio vira dia: segue acordado e congelado; de
   costas, dorme na troca seguinte) e `aLuzNaoAfastaOAnjo` (um caminho de glowstone e tochas, a luz ≥ 13: acorda, tem alvo e anda).
7. **A pergunta 2 da seção 14 da especificação 08** (o anjo volta ao lugar de origem?) agora traz o efeito escrito: hoje ele fica onde
   parou, nunca some, e noite após noite os anjos se juntam na porta da base. É pergunta ao dono; nada mudou no código.
8. **A face de baixo da mão** (a ponta do antebraço): os 3 dedos no gasto, os 2 vãos (−40) e a dobra da palma (x0,90) na última fileira.
9. **"Congela no tique seguinte":** o texto dizia 1 tique e o teste confere no 62 depois de virar no 60; o texto agora diz "em até 2
   tiques" e explica a ordem entre o tique do teste e o do anjo.

O custo do olhar, de novo no jogo (05/12/2026, a 1ª rodada, 1.200 tiques): a média de 0,0219 ms e o pior de 0,1652 ms por tique. As
digitais das cidades não mudam: o anjo é entidade, e a mudança do `LugaresDosAnjos` só mexe onde ele nasce. O build inteiro verde pela vaga (05/12/2026 02:53) e os GameTests:
na 1ª rodada (02:55) 279 de 280, o `aParedeEscondeOVidroNao` falhou (o teste velho, sem mudança nesta revisão; o log não diz qual das
2 conferências); na 2ª, sem mudar nada (02:56), "All 280 required tests passed". É um teste INSTÁVEL e fica anotado para conserto.
O conserto (05/12/2026, na integração) está em 13.5: o defeito era do palco do teste, não do anjo.

Fim da 13.4.

### 13.5 A integração (o ramo `novo`, 05/12/2026)

- **O ramo:** `novo`, saído do `novo-base`, com os merges do `novo-dragao` (`4116d6d2`), do `novo-gargula` (`c62baf13`) e do `novo-anjo`
  (`72aa0cc3`). Nada está no main.
- **O 45º expresso** (o trem `f32b8b5e`, o merge de `72aa0cc3`; o relatório `relatorio-expresso-45.md` na pasta do trem,
  `C:\Users\pedro\.devilsden-build\wt-alpha-trem-build`): o build inteiro verde pela vaga1 (das 03:00 às 04:14 de 05/12/2026, 73 min
  58 s), **1.972 testes, 0 falhas, 0 erros, 2 pulados** (atmosfera 65, carros 388, criaturas 288, decoração 217, dev 94, gráficos 34,
  núcleo 10, ruínas 820, terra 56). As digitais: as 87 linhas `[medida]` (222 números de 64 bits) **idênticas às do `76cc34f0`, 0
  sumidas e 0 novas** (conferido número a número em 05/12/2026; o relatório compara com a base mais velha `7b5bf2fb` e por isso lista 8
  "novas", que já estavam no `76cc34f0`). Os gerados contra o main: lang ~2, loot_tables +3, sounds.json ~1, tags +1, textures +33.
- **Os GameTests do expresso:** 299 de 300 (o anjo 10, o dragão 8, a gárgula 14 e a base das novas 6 entre eles); falhou o
  `aParedeEscondeOVidroNao` ("congelou atrás da pedra"), o mesmo que já tinha falhado 1 vez em 2 rodadas sem mudança na frente do anjo
  (13.4).
- **A causa, MEDIDA (05/12/2026, 04:22):** 30 cópias do palco do teste, cada uma num lote, com a posição do anjo e o que cada jogador
  do mundo via no tique 40. Em **10 das 30** o anjo congelou entre os tiques 35 e 40, e em TODAS ele estava no mesmo lugar: (−0,58; 0,00;
  7,21) relativos, FORA do chão de pedra e AO LADO da ponta da parede. O chão e a parede tinham 5 de largura (x 0 a 4) e o mundo plano em
  volta fica 2 abaixo do chão: o anjo descia e contornava a parede pela ponta, e o olho dele ficava à vista do jogador (o raio livre,
  dentro do cone). Nas outras 20 ele ainda não tinha chegado lá (de −0,57 a 0,09 no x, de 5,9 a 7,0 no z). As outras hipóteses caíram pela
  mesma medida: 1 jogador só no mundo em todas as 30 (nenhum jogador falso de outro teste por perto), o giro dele assentado (180,0 / 0,0)
  e a luz fora da conta do olhar. O acaso é a hora em que o anjo pega o alvo (a cada 20 tiques, pelo `gameTime` e pelo id da entidade):
  de 0 a 19 tiques de atraso decidem se ele chega à ponta da parede antes do tique 40. **O anjo estava certo** (fora da sombra da parede,
  ele é visto e congela): o defeito era do palco.
- **O conserto (o teste, não o anjo):** o 6 roda numa CAIXA de pedra (`GameTestsAnjo.caixa`: as paredes dos lados em x 0 e x 4 e as das
  pontas em z 0 e z 13, y 2 a 5); o vão de dentro (x 1 a 3) é todo coberto pela parede de z 7, então o anjo só chega à parede, nunca ao
  lado dela. O que o teste prova não afrouxou: além de não congelar atrás da pedra, o anjo agora tem de ter ANDADO pelo menos 1,5 bloco
  no tique 40 ("a pedra esconde: ele anda"), e congela atrás do vidro no 60; as mensagens de falha dizem onde ele está. A prova: as 30
  cópias com a caixa, 30 de 30 verdes (05/12/2026, 04:24 a 04:26, mais o próprio 6; na mesma rodada, com os 30 lotes a mais mudando o lugar de cada teste, o `GameTestsE4.oPiglinAchaOAbrigo` caiu, 329 de 330: SEM_ABRIGO com 39 buscas sem lugar, o sorteio das buscas já anotado em 11.7; fora desta mudança), e as 4 rodadas seguidas do `:dev:runGametest` pela vaga: **"All 300 required tests passed" nas 4** (05/12/2026 às 04:29, 04:30, 04:32 e 04:33; os logs `novo-base-gt-rodada1.log` a `-rodada4.log`, com os `junit.xml`, em `C:\Users\pedro\.devilsden-build`).

## 14. Os sons do ElevenLabs dos mobs do Nether e das criaturas novas (05/12/2026, o ramo `sons-eleven`)

> O pedido: os prompts 1 a 31 do `docs/design/estudos/topo-do-nether/07-sons-das-criaturas-do-nether.md`, que o dono gerou no
> ElevenLabs Sound Effects e mandou num zip em 05/12/2026. A tabela pedido a pedido (as fontes, os .ogg, as durações e o evento do jogo)
> está na seção "Os sons gerados (05/12/2026)" do 07-sons. Fora do main até a etapa da versão (o expresso). O pedido 31 (a morte do
> anjo) não veio no zip: o dono o gerou em 06/12/2026 e ele entrou pelo ramo `som-31`, com os mesmos critérios.

**Onde mora cada peça:**

| a peça | o arquivo |
|---|---|
| a LISTA (dado): de onde vêm as variações de cada pedido e para onde vão; os eventos do jogo trocados, com a legenda e o volume do jogo; o 31 com a `"data"` própria (06/12/2026) | `lab/criaturas/sons_eleven.json` |
| o que saiu de cada corte (gerado: a fonte, o hash dela, o trecho, o ganho, a duração, o nível, o pico) | `lab/criaturas/sons_eleven_cortes.json` |
| o script que escolhe, corta, nivela e codifica (`python -I lab/sons_eleven.py --fontes PASTA`, a pasta do zip extraído, só lida) | `lab/sons_eleven.py` |
| quem escreve os dois sounds.json e o creditos.txt e confere o portão (o `--so-json` reescreve só eles, sem áudio) | `lab/sons_da_criatura.py` |
| os 128 .ogg (mono, 44,1 kHz, Vorbis q4, bit a bit iguais a cada rodada; 2.513.043 bytes: os 124 do zip, 2.440.203, e os 4 do pedido 31) | `mods/criaturas/src/main/resources/assets/devilsden_criaturas/sounds/nether/<mob>/<som>N.ogg`, `.../sounds/dragao/`, `.../sounds/gargula/`, `.../sounds/anjo/` |
| os sons do JOGO trocados (os 4 mobs do Nether e o bruto) | `mods/criaturas/src/main/resources/assets/minecraft/sounds.json` (19 eventos, todos com o `"replace": true`) |
| os eventos das criaturas novas | o `sounds.json` do mod, pelo `lab/criaturas/sons_das_novas.json` (o `"pedido"` e o `"volume"`; desde 06/12/2026, nenhum com o `"jogo"`) |
| os créditos (uma linha por .ogg, com o crédito "elevenlabs.io" e a data 05/12/2026; a do pedido 31, 06/12/2026) | `.../assets/devilsden_criaturas/sounds/creditos.txt` (295 linhas: as 167 da V6, as 124 de 05/12/2026 e as 4 do pedido 31) |
| os testes | `SonsElevenTest` (novo; desde 06/12/2026, 31 pedidos, nenhum pendente, 128 .ogg, a data de cada pedido no crédito) e `SonsDaCriaturaTest` (o das criaturas novas aceita o arquivo ou a referência, e desde 06/12/2026 conta 0 provisórios; o .ogg fora da `criatura/` vai até 5,0 s) |

**Como o jogo troca o som de um mob dele.** O `assets/minecraft/sounds.json` de um mod é um pacote de recursos acima do do jogo: o
evento com o `"replace": true` troca as entradas do jogo pelas nossas (sem ele, o jogo SOMA as nossas às dele). O `replace` troca também
a legenda, por isso cada evento leva a legenda do jogo (`subtitles.entity.piglin.ambient`...; o aviso do ghast, a dele,
`subtitles.entity.ghast.shoot`). O volume de cada entrada é o maior das entradas do jogo daquele evento (o piglin parado 0,66, o bravo
0,7, a morte 0,8, o pânico 0,65; o bruto 0,9, 0,9, 0,65 e 0,8; o hoglin parado 0,9, a morte 0,9): o equilíbrio da mistura fica o do jogo.
Nenhuma linha de Java muda: quem toca é o jogo (o `getAmbientSound` do mob, o `PiglinAi.getSoundForCurrentActivity`: o bravo na luta, o
pânico no recuo e na conversão; o aviso do ghast pelo evento de nível 1015, no volume 10). Nenhum mixin.

**Os eventos trocados** (os nomes conferidos no código do 1.20.1 pelo `lab/fonte_mc.py`): `entity.piglin.ambient`, `.angry`, `.hurt`,
`.death`, `.retreat`; `entity.piglin_brute.ambient`, `.angry`, `.hurt`, `.death` (o bruto é o piglin retexturizado, 12.2); `entity.ghast.ambient`,
`.warn`, `.hurt`, `.death`; `entity.hoglin.ambient`, `.angry`, `.death`; `entity.wither_skeleton.ambient`, `.hurt`, `.death`. Ficam os do
jogo: os passos, o tiro do ghast, o golpe, o ferido e o recuo do hoglin (nenhum prompt), o admirar, o comemorar e o ciúme do piglin e
todo som do piglin zumbificado e do zoglin (o desenho deles é o do jogo).

**As criaturas novas:** os 16 eventos apontam as 4 variações do pedido, com o volume do som do jogo que substituíram (o dragão: o
ambiente 0,8, a asa 0,9, o mergulho 0,7, a dor 0,75); o `anjo.morte` foi o último provisório (`block.stone.break`) até 06/12/2026, quando
o pedido 31 chegou (o volume 1,0 do `block.stone.break`; a legenda a mesma).

**O corte** (a regra inteira no 07-sons): o silêncio das pontas a 40 dB do pico, as rampas, o nivelamento leve dentro de cada pedido
(±6 dB em direção à mediana, o pico ≤ -1 dBFS) e o piso de -30 dBFS por pedido (o golpe do anjo veio a -48 dBFS e subiu +17 a +21 dB).
Os 124 .ogg do zip: de 0,47 a 4,47 s; os 4 do pedido 31, de 1,44 a 1,72 s (os 124 saíram bit a bit iguais na rodada de
06/12/2026, conferidos pelo SHA-256). As cópias idênticas (o hash) entram uma vez só: a do pedido 9 (o lote duplo) ficou de fora.

**As travas:** o `python lab/sons_da_criatura.py --portao` cobre também os 128 (a origem é a `elevenlabs` da lista da V6, com o
`"publica": true`); a trava 4 do `lab/monta_modpack.py` (o `confere_creditos`) conta os 291 .ogg da pasta dos sons e acha a linha de
cada um (05/12/2026, rodada sobre a pasta: "cobre os 291 .ogg (283 do ElevenLabs)").

Fim da 14.

Vizinhos: [[00-mapa]] · [[23-o-som]] (os sons da criatura, a V6) · [[07-a-atmosfera]] (o Medo e o vento, a S2) · [[24-os-graficos]] (a
criatura com o Sodium e o Iris) · a retexturização dos mobs do Nether, 12: `docs/design/estudos/topo-do-nether/06-retexturizacao-especificacao.md` · as criaturas novas, 13: `docs/design/estudos/topo-do-nether/08-criaturas-novas-especificacao.md` · [[05-ferramentas-de-teste]] (o dev e os roteiros) · [[04-os-mods-do-pack]] · a lição
[[../aprendizados/a-base-nova-confere-todas-as-emendas]] (a emenda das ações com a base, nos dois lados)   Origem: [[pedido-alpha-jogavel]] ·
[[virus-noturno-e-dia-z]] · [[sem-mobs-comuns]] · [[medido-no-jogo-vale]]
