---
title: As criaturas da noite — o mod Criaturas (nesta versão, o tronco da V0 e o corpo da V1: a biblioteca de peças, a árvore por indivíduo, a pele e o desenho)
atualizado: 20/11/2026
cobre: o mod devilsden_criaturas da Alpha jogável (o pedido do dono de 19/11/2026); nesta versão, a seção 1, da frente V0 (20/11/2026): o TRONCO (a entidade que nunca vai para o disco, o genoma aplicado depois do construtor, o "não morre" e a máquina de estados, o desenho a 96 blocos fixos e o "viu", a noite por faixa do relógio, o diretor mínimo e o EstadoDaNoite, o sono, o tipo de dano, o /dd criatura, o GameTest e o jogador de teste em sobrevivência, os contratos e os encaixes da V1 à V6, o desenho provisório); e a seção 2, da frente V1, pacote 1 (19/11/2026): o corpo do Trailer 3 convertido para o jogo (lab/criaturas/corpo.py, lab/gera_criatura.py, lab/previa_criaturas.py, os testes lab/criaturas/test_corpo.py e o assado lab/criaturas/corpo_assado.json) e o FORMATO 1 DA BIBLIOTECA DE PEÇAS (o .bbmodel lido em tempo de jogo: os eixos, as partes e os nomes, os caroços, as formas e as poses como animações de um quadro, o que o leitor do jogo faz, como a V2 escreve as famílias e como a V3 anima os mesmos ossos); e, da V1, pacote 2 (20/11/2026), o CORPO NO JOGO (a biblioteca lida no recarregar dos recursos, a receita e a montagem da árvore por indivíduo com a forma assada, as árvores guardadas por semente e volta, a ordem do quadro e a API da V2 e da V3, a pele de 4 bases e 4 camadas úmidas em cinza com a tinta por passada, o nível de detalhe pelo tipo, as faces de dentro, a escala e a sombra, a medida do custo, a vitrine e o medido); as outras frentes (da V2 à V6) escrevem as seções delas
---

# As criaturas da noite (o mod Criaturas)

## O que é

O mod `devilsden_criaturas` (a pasta `mods/criaturas`) traz os inimigos da noite da Alpha jogável. O pedido do dono, de 19/11/2026
([[../design/03-alpha-jogavel]]): a criatura "com a pele meio escura" do Trailer 3, que só aparece à noite, caça o jogador e não morre de
vez, com "as formas mais bizarras, mais grotescas", e nunca a mesma criatura duas vezes. O plano é o
`docs/design/estudos/alpha-jogavel/plano.md` (a 2.1); a lista da V1, a `docs/design/estudos/alpha-jogavel/lista-v1.md`.

> Esta versão do doc tem a seção 1 (a V0, o tronco, 20/11/2026) e a seção 2 (a V1: o pacote 1, o lab, 19/11/2026, de 2.1 a 2.5; o pacote 2,
> o Java, 20/11/2026, de 2.6 a 2.12). A V2 a V6 escrevem as seções delas.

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
| a receita | `corpo/Receita`, `corpo/Receitas` | o genoma e a volta viram as peças e os estados assados; hoje, o `corpo_trailer` e a `forma_<letra>` do genoma; a V2 troca a fonte (2.7) |
| a montagem | `corpo/Montagem` | a receita vira o PLANO da árvore: os eixos (as regras da 2.4), os estados assados, o nível de detalhe, as faces de dentro, a memória pela conta |
| a guarda | `corpo/GuardaDeArvores` | uma árvore por semente e hash da volta, o teto e o descarte da mais velha pelo uso |
| a pele | `corpo/Pele` e as texturas `textures/entity/criatura/pele_1..4.png`, `umida_1..4.png` (do `lab/gera_pele_criatura.py`) | a escolha e a tinta pela semente (o sal `0xA1FA_0101`) |
| a biblioteca | `client/BibliotecaDePecas` | lê todo `*.bbmodel` da pasta no recarregar dos recursos (o F3+T relê); limpa as árvores |
| a árvore | `client/ArvoreDaCriatura` | o plano em `ModelPart` pelos construtores públicos (`ModelPart.java:38`, `:207`; sem o `PartDefinition`); o mapa dos ossos; o reinício; os estados do quadro resolvidos; as partes do nível de detalhe |
| as árvores guardadas | `client/CacheDeArvores` | o teto de 64; a árvore que não monta sai com o corpo do trailer, e sem ele com a CAIXA DE RESERVA (a criatura nunca fica invisível) |
| o modelo | `client/ModeloDaCriatura` | o `root()` da vez, a ordem do quadro (2.7), a API da V2 e da V3, a tinta da 1ª passada |
| o desenhista | `client/DesenhistaDaCriatura` | a escala, a pele, o nível de detalhe pela distância, a sombra pequena |
| a 2ª passada | `client/CamadaUmida` | os escorridos e o brilho, só de perto |
| a medida | `client/MedidorDoDesenho` | o tempo do quadro e o do desenho das criaturas, só com o arquivo `devilsden_medir_criaturas` na pasta do jogo |
| os roteiros | `mods/dev/roteiros/alpha-v1.txt`, `alpha-v1-custo.txt` | a vitrine e o custo |

A camada de modelo provisória da V0 (o `ModeloDaCriatura.CAMADA`, o `criarCamada` e a tabela das 91 partes) e a `pele_provisoria.png`
saíram: a árvore vem da biblioteca.

### 2.7 A ordem do quadro e os contratos com a V2 e a V3

**A árvore por indivíduo.** Na 1ª vez que o cliente desenha uma criatura, a receita dela (`Receitas.de(genoma, volta)`) vira o plano
(`Montagem.montar`) e o plano vira a árvore; ela fica guardada pela SEMENTE e pelo HASH DA VOLTA (duas com a mesma semente e voltas
diferentes não se refazem a cada quadro), com o teto de 64 e o descarte da mais velha pelo uso; o F3+T (a biblioteca relida) limpa tudo. A
FORMA DO GENOMA nasce assada na árvore (a posição e a escala do caroço viram o PartPose e a caixa dele: o caroço nasce do tamanho da forma,
sem escala no `PoseStack`; o 6º braço some na A pelo `visible` do ombro): o `resetPose` volta à forma, não ao corpo cru.

**O quadro** (`ModeloDaCriatura.setupAnim`), nesta ordem:
1. a árvore da criatura e o REINÍCIO de todas as partes: o PartPose (o esqueleto reto com a forma), a escala 1 (ou a fixa da parte) e o
   `visible` DE BASE. O `visible` volta sozinho a cada quadro: quem a V2 escondeu no quadro anterior aparece de novo (o javadoc do
   `AplicaFenotipo`, "quem esconde, mostra", fica valendo de sobra);
2. o `AplicaFenotipo.aplicar(modelo, criatura)` (a V2);
3. o `AnimadorDaCriatura.animar(modelo, criatura, passo, quantoPasso, idade, cabecaYaw, cabecaPitch)` (a V3);
4. a POSE DE PARTIDA, se o animador não a trocou: a `pose_rastejar` da biblioteca, ou a `pose_de_pe` com a marca `DE_PE`
   (`ModeloDaCriatura.posePadrao`). Como tudo do `KeyframeAnimations` SOMA (a posição, a rotação, a escala), somá-la depois do animador dá o
   mesmo que antes; a V3 a troca com `modelo.pose(nome)` ou a desliga com `modelo.pose(null)` (ela posou);
5. o NÍVEL DE DETALHE do quadro (o desenhista o escolhe antes): esconde as partes FINO e DETALHE, por último, sobre o que a V2 e a V3
   mostraram.

**O que a V2 e a V3 usam** (no `ModeloDaCriatura`):

| o quê | a chamada | a nota |
|---|---|---|
| a parte pelo nome | `parte(nome)` → `Optional<ModelPart>`; `partes()` (os nomes da árvore da vez) | os nomes do `Ossos`; os das famílias da V2; as subpartes `<osso>__detalhe` e `<osso>__fino` são do desenho |
| o osso para o `KeyframeAnimations` | `getAnyDescendantWithName(nome)` usa o MAPA da árvore | o `KeyframeAnimations.animate(modelo, definicao, ms, 1.0F, vetor)` acha os ossos sem percorrer a árvore ("o cache do osso mora com a árvore") |
| um estado de um quadro da biblioteca | `aplicarEstado(nome)`; `estados()` (as poses que a árvore conhece) | soma como o `KeyframeAnimations`; a escala que chega a 0 esconde a parte |
| a pose de partida | `pose(nome)`, `pose(null)`, `pose()` | a V3, no animador |
| o nível de detalhe | `nivel()` (0, 1, 2) | a V3 pode poupar a conta de longe |
| a escala 0 | nunca no `PoseStack` (a conta da normal divide por zero) | esconda pelo `visible` |

**A receita da V2.** A V2 troca a fonte das receitas com `Receitas.registrar((genoma, volta) -> receita)`: uma linha no código dela (o
`static` do `Fenotipo` ou do `Genomas`, que rodam antes do 1º desenho), sem mexer nos arquivos da V1. A receita diz as PEÇAS (a 1ª é o
corpo; as outras encaixam pelo nome e pelo pivô de um osso, o formato da 2.4) e os ESTADOS ASSADOS (as formas, os estados das famílias);
os outros estados das peças ficam para o quadro (`aplicarEstado`). O que a receita pede e não existe (a peça, o estado, o osso do encaixe)
é recusado em voz alta no log, uma vez por receita, e a criatura sai com o corpo do trailer. O nome do CUBO que começa com `fino`,
`detalhe` ou `sempre` escolhe o nível de detalhe dele (senão, a regra do tipo, 2.9).

### 2.8 A pele

- **As texturas** (128 × 128, em CINZA, feitas por código: `lab/gera_pele_criatura.py`): 4 BASES (`pele_<n>.png`: o fosco, o cinza de 112 a
  156 num ruído fino de 2 a 8 texels, e a MANCHA ÚMIDA como o tom mais escuro, o cinza de 72 a 90, em manchas pequenas e escorridos que
  se juntam em regiões: uma parte da pele seca, outra encharcada) e 4 CAMADAS ÚMIDAS (`umida_<n>.png`, recortadas: os escorridos mais
  escuros que a base, o cinza de 56 a 68, e o BRILHO na ponta de ~40% deles, o cinza de 190 a 240, o úmido que "pega a luz" sem shader).
  A proporção do molhado anda da base 1 à 4 (~10, 16, 22 e 28%); a maior mancha ligada (4 vizinhos) fica em 64 texels ou menos (a lição
  [[../aprendizados/a-mancha-grande-vira-pele-de-onca]]).
- **A cor sai da tinta de cada passada** (o jeito do peixe tropical do jogo; nunca uma `DynamicTexture` por indivíduo, que guardaria um
  `RenderType` para sempre, `RenderType.java:121-123`): a tinta nominal 0,25 leva o cinza 72 a 156 ao sRGB 18 a 39, a pele do Trailer 3.
  Cada indivíduo tem a tinta de 0,21 a 0,28 (o preto mais fundo ou mais gasto) e puxa para o quente de 3 a 9% (o vermelho acima, o azul
  abaixo: o trailer é quente); o sRGB final vai de ~14 a ~48. A camada úmida usa a mesma tinta, um pouco mais fria (o molhado).
- **As passadas**: a 1ª sempre (a base, tingida no `renderToBuffer` do modelo: o vermelho do golpe, o contorno do brilho e o invisível do
  jogo seguem valendo); a 2ª (a `CamadaUmida`) só no nível de detalhe 0; nunca 3. A escolha (a base, a úmida, a tinta) é da semente
  (`Pele.de`, o sal `0xA1FA_0101`); cada textura sai em ~25% das criaturas.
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
  `addBox` (`ModelPart.java:248-269`), desde que quem cobre nunca suma antes de quem é coberto; o caroço é parte própria e não corta nada (a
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

⟨MEDIDO⟩

### 2.12 O que ainda não está aqui

⟨NAOFEITO⟩
