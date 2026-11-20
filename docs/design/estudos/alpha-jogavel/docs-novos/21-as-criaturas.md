---
title: As criaturas da noite — o mod Criaturas (nesta versão, o tronco da V0 e o corpo e o formato da biblioteca de peças da V1)
atualizado: 20/11/2026
cobre: o mod devilsden_criaturas da Alpha jogável (o pedido do dono de 19/11/2026); nesta versão, a seção 1, da frente V0 (20/11/2026): o TRONCO (a entidade que nunca vai para o disco, o genoma aplicado depois do construtor, o "não morre" e a máquina de estados, o desenho a 96 blocos fixos e o "viu", a noite por faixa do relógio, o diretor mínimo e o EstadoDaNoite, o sono, o tipo de dano, o /dd criatura, o GameTest e o jogador de teste em sobrevivência, os contratos e os encaixes da V1 à V6, o desenho provisório); e a seção 2, da frente V1, pacote 1 (19/11/2026): o corpo do Trailer 3 convertido para o jogo (lab/criaturas/corpo.py, lab/gera_criatura.py, lab/previa_criaturas.py, os testes lab/criaturas/test_corpo.py e o assado lab/criaturas/corpo_assado.json) e o FORMATO 1 DA BIBLIOTECA DE PEÇAS (o .bbmodel lido em tempo de jogo: os eixos, as partes e os nomes, os caroços, as formas e as poses como animações de um quadro, o que o leitor do jogo faz, como a V2 escreve as famílias e como a V3 anima os mesmos ossos); e a seção 5, da frente V4, pacote 1 (20/11/2026): a CAÇA (a visão pela luz no jogador e o ouvido dos eventos do jogo, a investida com o facho, o flanco, o aviso e o bote que desarma o escudo, a busca pelo som, rondar fora da vista, os degraus do atordoado com a imunidade e o golpe sem efeito, a volta mudada, o golpe com a armadura × 3, a escalada, o sol, os temperamentos provisórios, os contratos com o abrigo, a V5, a V2, a V3 e a V6); as outras frentes (o pacote 2 da V1, o modelo, a pele e o desenhista; a V2, a V3, a V5, a V6; o abrigo da V4) escrevem as seções delas
---

# As criaturas da noite (o mod Criaturas)

## O que é

O mod `devilsden_criaturas` (a pasta `mods/criaturas`) traz os inimigos da noite da Alpha jogável. O pedido do dono, de 19/11/2026
([[../design/03-alpha-jogavel]]): a criatura "com a pele meio escura" do Trailer 3, que só aparece à noite, caça o jogador e não morre de
vez, com "as formas mais bizarras, mais grotescas", e nunca a mesma criatura duas vezes. O plano é o
`docs/design/estudos/alpha-jogavel/plano.md` (a 2.1); a lista da V1, a `docs/design/estudos/alpha-jogavel/lista-v1.md`.

> Esta versão do doc tem a seção 1 (a V0, o tronco, 20/11/2026), a seção 2 (a V1, o pacote 1, 19/11/2026) e a seção 5 (a V4, pacote 1, a
> caça, 20/11/2026). O pacote 2 da V1 (o Java) completa a seção 2; a V2, a V3, a V5, a V6 e o pacote 2 da V4 (o abrigo) escrevem as delas.

## 1. O tronco (a V0)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V0.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v0.md`. Tudo além das
palavras do dono é PROPOSTA (os números, os textos).

### 1.1 Onde mora cada peça (e quem a herda)

| a peça | o arquivo (em `mods/criaturas/src/`) | a família | depois da V0 |
|---|---|---|---|
| a entidade | `main/.../entidade/CriaturaDoVirus.java` | V-e | a V4, pacote 1 |
| a fase, as ordens, a máquina de estados, os eventos, o "viu", o NBT | `entidade/Fase`, `Ordem`, `MaquinaDaCriatura`, `EventosDaCriatura`, `Visao`, `NbtDaCriatura` | V-e | a V4, pacote 1 |
| o rastreio a 96 blocos com qualquer escala | `mixin/RastreioDaCriaturaMixin.java` (no `devilsden_criaturas.mixins.json`, o 1º mixin do mod) | V-e | a V4 (os mixins dela entram no mesmo JSON) |
| as metas da caça | `goals/caca/MetasDaCaca.java` (o encaixe vazio) | V-e | a V4, pacote 1 |
| as metas do abrigo | `goals/abrigo/MetasDoAbrigo.java` (o encaixe vazio) | V-f | a V4, pacote 2 |
| a navegação | `navegacao/NavegacaoDaCriatura.java` (a do chão do jogo) | V-n | a V4, pacote 2 |
| o genoma, as marcas | `genoma/Genoma`, `Genomas`, `Marcas` (provisórios) | V-g | a V2, pacote 1 |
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

### 1.2 A entidade

- **O tipo `devilsden_criaturas:criatura`:** `MONSTER` (o "há monstros por perto" da cama; a chuva ácida não a fere, `ChuvaAcida.java:62`),
  pelo `FabricEntityTypeBuilder.createMob()` com o **`disableSaving()`**: o tipo não serializa (`EntityType.canSerialize()` falso), e o
  chunk que descarrega não a grava. O rastreio de **6 chunks** (96 blocos). O `SpawnPlacements` não entra (nem o `/summon` nem o ovo o
  consultam); os biomas seguem vazios, e o `SemMobsComunsMixin` fica.
- **A caixa:** 0,9 × 1,25 rastejando (o padrão) e 0,9 × 2,2 de pé (a marca `DE_PE`), × a escala do genoma (hoje de 0,90 a 1,10: a largura
  fica abaixo de 1 bloco, ela passa na porta). Trocar a postura ou a semente chama o `refreshDimensions`.
- **Os atributos de partida:** a vida 40 (a barra do atordoamento), o dano 4, a velocidade 0,34 (× o modificador do genoma), o seguir 48, a
  resistência ao recuo 0,9 (a faixa do plano: 0,8 a 1,0); o degrau sem pulo de 1,0.
- **O desenho a 96 blocos fixos**, em duas metades: (1) no cliente, o `shouldRenderAtSqrDistance` responde só pela distância (< 96 blocos),
  sem o `viewScale` do jogo (a caixa × 64 × o degrau e a "Distância das entidades", `Entity.java:1524-1532`, `LevelRenderer.java:961`), e a
  caixa de recorte é a caixa inflada pelo alcance do genoma (o molde do `Sniffer.java:441-443`); (2) no servidor, o rastreio fica nos 96
  blocos com qualquer escala (o `mixin/RastreioDaCriaturaMixin`, no `ChunkMap.TrackedEntity.getEffectiveRange`). ⚑ MEDIDO na rodada 1 da
  V0 (20/11/2026): sem a metade 2, a vitrine sumia a 64 blocos com a "Distância das entidades" em 50%, porque no mundo de um jogador o
  servidor escala o rastreio pela mesma opção do cliente (`IntegratedServer.java:241-243`: 96 × 0,5 = 48 blocos). O teto da distância de
  visão do servidor (`ChunkMap.java:1390`) continua. O terror não muda com o degrau gráfico.
- **O "viu" do servidor** (`Visao.viu(jogador, ponto ou entidade)`, e `CriaturaDoVirus.vistaPor(jogador)`): a até 96 blocos do olho, no
  cone de 60° para cada lado do olhar e sem bloco no caminho (a forma VISUAL: o vidro deixa ver). O diretor o usa para nascer fora da vista;
  a V2 (a memória do jogador) e a V5 (os vultos) também.
- **Os dados sincronizados:** a SEMENTE (`LONG`), a FASE (`INT`, o ordinal), as MARCAS (`BYTE`: escalando 1, atordoada 2, recuando 4, no
  teto 8, queimada 16, de pé 32) e a VOLTA (`COMPOUND_TAG`: o formato 1 só conta as voltas; a V2 o completa); a pose do jogo
  (`EMERGING` saindo da terra, `DIGGING` se enterrando). **Os eventos de entidade** nossos: o bote 100, o grito 101, o giro 102, o
  levantar 103 (os do jogo vão até 63); o cliente guarda o último (`ultimoEvento()`, `tiqueDoUltimoEvento()`) e chama o
  `SonsDaCriatura.evento`.
- **Não some sozinha:** o `removeWhenFarAway` falso e a persistência; no Pacífico, o `shouldDespawnInPeaceful` falso, e ela se ENTERRA
  (a própria criatura, no tique, e o diretor). Não monta (o `canRide` falso, o molde do `Warden.java:158-161`), sem coleira, imune a
  queda, sufocar e espinho (o cacto, a baga, o espinho), sem loot nem XP. O fogo fere: é a fraqueza (a V4 faz o atordoado longo).
- **O golpe** (o `doHurtTarget`, o mesmo do `Mob`) usa o tipo de dano nosso.

### 1.3 O genoma depois do construtor

O `Mob` cria a navegação e as metas DENTRO do construtor (`Mob.java:119-134`), antes de qualquer semente. Por isso:
1. o construtor (no servidor) dá a semente padrão, do UUID (`Genomas.sementeDoUuid`): é a do `/summon` e do GameTest;
2. o diretor e o `/dd criatura` chamam o **`setSemente(long)` ANTES do `addFreshEntity`**: o cliente recebe a semente no 1º pacote;
3. o `setSemente` chama o **`aplicarGenoma()`**: a caixa (os dois lados), a navegação nova (`this.navigation`, que não é `final`) e o
   modificador da velocidade (só no servidor). No cliente, o `onSyncedDataUpdated(SEMENTE)` chama o mesmo; o `readAdditionalSaveData`
   também (o `/summon` com dados).

O genoma de hoje é PROVISÓRIO (`Genomas.sortear`): a forma (A, B, C, cada uma ~1/3), a escala (0,90 a 1,10), a velocidade (0,92 a 1,08),
o alcance do desenho (= a escala, em blocos) e o escalador (falso). A assinatura provisória (`Genomas.assinatura`): a forma × 5 degraus da
escala × 4 da velocidade = 60 classes. Conta pura, a mesma em qualquer máquina, toda semente em `long`.

### 1.4 O "não morre" e a máquina de estados

- **O piso:** o `setHealth` nunca passa abaixo de 1 (qualquer vida 0 mata, `LivingEntity.java:415-416`). A pancada que leva a vida ao piso
  pede o atordoado (o `actuallyHurt`): de 4 a 8 s (80 a 160 tiques, o dano acumulado). Atordoada, o `isImmobile` desliga a IA (o
  `serverAiStep`, `LivingEntity.java:2505-2513`). No fim, ela LEVANTA (1 s, o evento 103), a vida volta cheia, a volta conta uma, e ela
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
  `/kill` remove, a cama, o barco; e o tipo sem disco e os atributos, as imunidades, o não some longe, o "viu", os comandos, o Pacífico num
  lote só dele).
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

A vitrine a 64 e a 94 blocos com o rastreio consertado (o `RastreioDaCriaturaMixin`) é a prova da rodada 2 (o mesmo roteiro), na fila da
pista depois da rodada 1.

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

A ordem por quadro (PROPOSTA ao pacote 2): o resetPose de todas as partes, a forma, a pose ou a ação (a V3), e as marcas (a V2).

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

### 2.6 O que ainda não está aqui

- **O pacote 2 da V1 (o Java):** a `BibliotecaDePecas` (o leitor acima), o `ModeloDaCriatura` (a árvore por indivíduo, o cache por semente),
  a pele (4 a 8 texturas de 128 × 128 por código), o `DesenhistaDaCriatura` (a escala, o nível de detalhe, as faces de dentro cortadas, a
  caixa de recorte), as duas chamadas vazias da V2 e da V3 e a medida do custo; a vitrine no jogo.
- **A V2** (as famílias de partes e o fenótipo) e **a V3** (o rastejar procedural e as ações).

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
| os números pela semente (o golpe, a memória, as velocidades, a presença) e o temperamento provisório | `goals/caca/NumerosDaCaca.java`, `goals/caca/JeitoDaCaca.java` |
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
  VISUAL (o vidro deixa ver). Sem cone: ela não precisa estar virada. O dilema: com luz, seguro de perto e visto de longe; no escuro,
  escondido se quieto.
- **O ouvido** (`OuvidoDaCriatura`): os eventos do jogo (os das vibrações do sculk) com a regra que o jogador conhece (agachado, o passo, o
  pouso, o nado e o tiro não contam; a lã tapa), cada um até o seu raio: andar 12, correr 24, pousar 12, pôr ou quebrar bloco 16, abrir ou
  fechar contêiner de metal 16, de madeira ou tecido 7, de outro material 10, a porta e o alçapão de metal 16 e de madeira 8, comer e beber
  6, a luta 24, o tiro 16, a flecha que cai 12, a explosão 48. O material sai do tipo de som do bloco (o do jogo e os do núcleo); quando a
  S0 trouxer o `MateriaisDaMobilia`, a troca é no `OuvidoDaCriatura.classe`. FATO: o `VibrationSystem` do Warden não serve: ele manda a
  partícula do sculk até o ouvinte (`VibrationSystem.java:285-287`) e o despacho do jogo só procura ouvintes até 16 blocos
  (`GameEventDispatcher.java:20-48`): por isso o mixin no começo do `ServerLevel.gameEvent`. O barulho do criativo e do espectador não chama.
- **O que ela faz com o que percebe** (`Caca`, a cada 4 tiques): vendo, caça (o jogador de verdade); sem ver, vai ao último ponto conhecido
  (o que viu, o que ouviu, a região que o diretor apontou) e procura em volta; sem perceber por 6 a 12 s E a ≥ 20 a 32 blocos, ela o perde
  (a PROCURA). A caçada não para: só o atordoado, o amanhecer (o diretor) ou o sol. Rondando para o diretor (a ESPREITA), ela vê e vigia,
  mas só caça quem chega a 6 blocos; o barulho a manda procurar.

### 5.3 As metas (a prioridade 4; o boiar na 3; o abrigo usa 1 e 2)

- **A investida** (a CACA): segue o jogador na velocidade da caça (5,0 a 5,8 blocos/s pela velocidade do genoma, −30 a −50% na luz de bloco
  ≥ 8 nos pés dela); de 3 a 7 blocos, com a linha livre e fora do facho, o AVISO (12 a 20 tiques, parada, de frente, o evento 102) e o BOTE
  (7,0 a 7,5 blocos/s em linha reta por 20 a 30 tiques, o evento 100); encostada, o golpe a cada 20 a 30 tiques.
- **O facho:** a luz na mão afasta só no cone de ±35° do olhar e a ≤ 8 blocos: ela recua (20 a 40 tiques, a marca RECUANDO, o evento 104;
  3 a 5 s até poder recuar de novo) e flanqueia: vai direto ao ponto a ~115° do olhar dele, a 4 a 6 blocos, pelo lado em que já está (o
  caminho fica fora do cone); nas costas (≥ 100°), o aviso e o bote. Quem a encara com a luz a ≤ 12 blocos é flanqueado sem ela entrar no
  facho.
- **A presença:** 20 a 40 s (pela semente) à vista dele a menos de 12 blocos, sem recuar, viram o aviso e o bote mesmo no facho. Não há
  "recolher" por presença.
- **A busca** (a PROCURA): vai à pista e procura em volta, em pontos a 4 a 10 blocos, de 3 a 6 s cada, na velocidade de 3,5 a 4,0.
- **Rondar** (a ESPREITA): pontos a até 16 blocos, fora da vista de todo jogador, o escuro primeiro, as poses de espera de 3 a 8 s (a pose
  é da V3), a 2,5 a 3,0 blocos/s.
- **A fuga do fogo** (a FUGINDO): corre para longe de quem a queimou até se enterrar.

### 5.4 O atordoado em degraus, a imunidade e a volta mudada

| o degrau | quando | o que acontece |
|---|---|---|
| o acumulado | a barra (40) no piso com menos de 40 de dano nos últimos 100 tiques | caída de 4 a 8 s, o levantar de 1 s (o evento 103), volta |
| o grande | 40 ou mais em 100 tiques, ou explosão | cai (2 a 3 s), se enterra (2 s), some (invisível, invulnerável), sai da terra (2,46 s) perto do alvo, a 12 a 24 blocos e fora da vista dele; tudo em 15 a 30 s |
| o fogo e o calor | qualquer dano de fogo (o fogo, o queimar, a lava, o magma, a bola de fogo), sem esperar a barra; vale até sobre a caída | grita (101), foge (1,5 a 3 s), se enterra (o fogo apaga), some de 45 a 120 s × 0,75 a cada vez na mesma noite (mínimo 20 s), sai da terra perto do alvo; a marca QUEIMADA |
| o sol | em qualquer mundo com o dia (a entidade não depende do mundo Devils Den): o relógio fora da faixa da noite (12.600 a 23.459) e o céu à vista dos olhos, conferidos a cada 20 tiques | grita e se enterra (sai do mundo) |

- **A imunidade:** de 8 a 15 s desde a volta, pela mesma classe (o DANO: o acumulado e o grande; o FOGO). Nela, o golpe é "sem efeito": o
  `hurt` devolve falso (sem dano, sem o tranco vermelho, sem recuo) e o evento 105 (o baque surdo da V6) sai no máximo a cada 10 tiques; o
  fogo na imunidade do fogo apaga nela. O fogo contínuo não a segura caída: a imunidade e o −25% seguram.
- **A volta mudada:** cada volta escreve a história na VOLTA da V0: `voltas` (a V0), `acumulados`, `grandes`, `fogos` e a `causa` da última
  (o nome da chave). A V2 desenha por essas chaves (o fogo, a crosta; o grande, o membro que vira toco e depois broto; a cada volta, um broto
  que cresce). A `fogos` dá o −25% (a VOLTA viaja no `EstadoDaNoite`: a recriada na mesma noite lembra). Na volta, ela retoma o último alvo
  (vivo, no mesmo mundo, a ≤ 64 blocos: a CACA do ponto em que ele está); senão, a PROCURA no último ponto.

### 5.5 O golpe, o escudo, a armadura e a escalada

- **O golpe:** de 3 a 6 por criatura (pela semente; um modificador sobre o dano 4 da V0, que fica a base), 1 a cada 20 a 30 tiques, o alcance
  2,2 blocos; a armadura conta (o tipo de dano da V0).
- **A armadura gasta × 3** (Q25, `GASTO_DA_ARMADURA`): o que o golpe do jogo gastou de cada peça, mais 2 vezes isso (o encantamento da
  durabilidade vale).
- **O escudo:** no bote, o `canDisableShield` é verdadeiro: o golpe que bate no escudo erguido o desarma (o `Player.disableShield(true)`, 100
  tiques), a regra do machado que o jogador já conhece.
- **A escalada:** quando o gene escala (a V2; hoje falso) e ela bate na parede andando, a marca ESCALANDO e o `onClimbable`: a física da
  aranha dá ~2,35 blocos/s ((0,2 − 0,08) × 0,98 × 20). A navegação da aranha é do pacote 2.

### 5.6 Os temperamentos (o comportamento; o gene é da V2, o som da V6)

⚑ PROVISÓRIOS pela semente (o sal `0xA1FA_0400L`) até o genoma da V2 ter o gene: a que espreita, a corredora, a paciente e a barulhenta com
23% cada e a silenciosa com 8%. A troca é uma linha no `NumerosDaCaca.de`. A que espreita, vista a mais de 6 blocos, sai da vista e
flanqueia; a corredora caça a 5,8, perde em 6 s e dá dois botes seguidos; a paciente caça a 5,0, fica a 10 a 14 blocos enquanto vista e,
perdido o jogador, espera parada de 5 a 10 s; a barulhenta grita (101) ao achar o alvo a mais de 16 blocos e a cada 15 a 25 s; a
silenciosa (`silenciosa()`) é para a V6.

### 5.7 Os contratos

| a frente | o que a caça deixa | os nomes |
|---|---|---|
| a V4, pacote 2 (o abrigo) | o enterrar e voltar; a noite; a escalada; as prioridades | `enterrarEVoltar(int tiquesSumida, BlockPos destino)` (null: perto do alvo, fora da vista), `noite()`, `pesada()`, `onClimbable` com a marca ESCALANDO; as metas do abrigo em 1 e 2, as da caça em 4 |
| a V5 (o diretor) | as ordens de sempre, a pista, a noite | `ordenar(Ordem)`, `darPista(BlockPos)` (o ponto a 12 a 24 blocos; com a ordem PROCURAR, ela vai lá), `setNoite(int)`, `setPesada(boolean)`; a `VOLTA` com a história (o `EstadoDaNoite` a guarda); os logs `[caca] achou`, `perdeu`, `atordoada`, `voltou` |
| a V2 (o genoma) | as chaves da volta e o temperamento | lê `acumulados`, `grandes`, `fogos`, `causa` na VOLTA (o formato e a versão são da V2); o gene do temperamento substitui o `JeitoDaCaca.daSemente`; o `escalador()` liga a escalada |
| a V3 (as ações) | as fases e os eventos | as fases FUGINDO (7) e SUMIDA (8, invisível, a pose DIGGING); os eventos 100 (o bote), 101 (o grito), 102 (o aviso), 103 (o levantar), 104 (o recuo), 105 (o sem efeito); as marcas RECUANDO, QUEIMADA, ESCALANDO |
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
| as faixas em 10.000 sementes | o golpe, a memória, a distância de perder, a presença, as velocidades e o freio na luz dentro das faixas; o golpe de < 3,2 a > 5,8 e a caça de < 5,05 a > 5,75 (variam de verdade); cada temperamento de 5 a 35%, a silenciosa de 5 a 10% |
| os GameTests (`GameTestsV4`, 10, cada um num lote) | rodam no trem (o build inteiro); o resultado entra aqui na passagem do trem |
