---
title: O som da Alpha — nesta versão, os sons da criatura e o portão da licença (a frente V6)
atualizado: 20/11/2026
cobre: o som da Alpha jogável (o pedido do dono de 19/11/2026, o 3º pedido); nesta versão, a seção 1, da frente V6 (20/11/2026): os SONS DA CRIATURA (o cliente de quem ouve decide; as 3 camadas pela distância e a curva do nível; a voz pelo genoma: o tom, a faixa e o subconjunto, o ritmo, o alarme da família como chance e o só dela, a silenciosa muda a 8 blocos; os passos com o material do chão; os eventos e as fases; as legendas vagas; o script lab/sons_da_criatura.py e a lista lab/criaturas/sons_da_criatura.json; os 159 .ogg das tomadas do ElevenLabs; os créditos), o PORTÃO DA LICENÇA (a Q15: o jogo de teste já, o zip publicado só com o sim do dono, a reserva CC0 e a dos sons do jogo por referência), o PROMPT de mais tomadas para o dono, os contratos (a V4 do abrigo e a V5 do diretor, com a costura pronta; a S0, a S1, a S2) e o que o medido mostrou; as frentes do som (a S0, os materiais; a S1, o eco; a S2, o vento) escrevem as seções delas
---

# O som da Alpha

O pedido do dono, de 19/11/2026 ([[../design/03-alpha-jogavel]], `:84-89`): "dentro de um espaço fechado, o barulho dos seus passos faz eco, e
o barulho da criatura exibindo algum som também faz eco"; o vento que não se repete; o metal soa metal, a madeira soa madeira. A lore: a
criatura "produz um som bizarro, um som de uma criatura mesmo de filme de terror" (`docs/lore/02-o-virus-noturno.md:40`). O plano é a 2.3
do `docs/design/estudos/alpha-jogavel/plano.md`.

> Esta versão do doc tem a seção 1 (a V6, os sons da criatura e o portão da licença, 20/11/2026). A S0 (o som de cada material), a S1 (o eco
> e a reverberação) e a S2 (o vento) escrevem as delas. Tudo além das palavras do dono é PROPOSTA (os números, as legendas, os cortes).

## 1. Os sons da criatura (a V6)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V6.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v6.md`.

### 1.1 Onde mora cada peça (a família V-som)

| a peça | o arquivo |
|---|---|
| a LISTA (dado): as origens com a licença, as fontes, os 77 cortes, os 25 eventos com as camadas e as entradas | `lab/criaturas/sons_da_criatura.json` |
| o script que corta, filtra, iguala e codifica; o `--portao`; a prancha; o kit de escuta | `lab/sons_da_criatura.py` |
| os .ogg (159: OGG Vorbis mono, 44,1 kHz, q4, bit a bit iguais a cada rodada), o `sounds.json`, os créditos | `mods/criaturas/src/main/resources/assets/devilsden_criaturas/sounds/criatura/<camada>/<corte>.ogg`, `.../assets/devilsden_criaturas/sounds.json`, `.../sounds/creditos.txt` |
| o catálogo (os nomes dos eventos e as camadas: o que o Java toca) | `mods/criaturas/src/main/java/com/devilsden/criaturas/som/CatalogoDosSons.java` |
| a voz pelo genoma, as camadas pela distância, a curva, a silenciosa (conta pura) | `som/VozDaCriatura.java` |
| o registro, os ganchos da V0 e os de fora (o roer, o arranhar) | `som/SonsDaCriatura.java`; o lado do cliente se põe pelo `som/OuvinteDoSom.java` |
| quem toca, no cliente (o relógio da voz, as fases, os passos, os eventos) | `mods/criaturas/src/client/java/com/devilsden/criaturas/client/som/TocadorDaCriatura.java`, `SomDaCriatura.java` (o som que anda com ela e a entrada escolhida), `SonsDaCriaturaClient.java` (a 2ª entrada "client" do `fabric.mod.json`) |
| as legendas | os `lang/pt_br.json` e `lang/en_us.json` do mod (as chaves `subtitles.devilsden_criaturas.*`, no fim) |
| o teste | `mods/criaturas/src/test/java/com/devilsden/criaturas/SonsDaCriaturaTest.java` |

Os sais: a faixa da V6, `0xA1FA_0600L` a `0xA1FA_0604L` (o `SaisTest`).

### 1.2 Quem decide é o cliente de quem ouve

O servidor só manda o estado: a semente (o genoma), a fase, os eventos 100 a 105 e a pancada. O cliente de CADA jogador, a cada tique, para
cada criatura que conhece (o rastreio da V0 vai a 96 blocos), decide pela distância DELE (a câmera): a camada, o volume, a silenciosa, o tom
e o pedaço. Por isso os ganchos que o jogo chama no servidor ficam mudos: o `ambiente` (a voz tem o relógio do cliente), o `passo` (o
cliente conta os passos) e a `ferida` no servidor (o cliente a toca pelo `handleDamageEvent`). Dois jogadores perto dela ouvem cada um a
sua camada. O som tem posição e a atenuação linear do jogo: o eco e a reverberação dentro de casa vêm da S1 (o Sound Physics Remastered
trata todo som com posição), sem nada daqui.

### 1.3 As 3 camadas e a curva do nível

| a camada | quem ouve a | o arquivo | o `attenuation_distance` |
|---|---|---|---|
| perto | menos de 16 blocos | o corte inteiro (só o passa-alta de 60 Hz) | 24 |
| médio | 16 a 32 | o passa-baixa de 4 kHz (2ª ordem), −1,5 dB | 48 |
| longe | 32 a 96 (o evento tem o alcance fixo de 96) | o passa-baixa de 1,2 kHz (4ª ordem: o ar e a distância comem o agudo), −3 dB | 96 |

O volume de cada toque segue UMA curva: cheio até 4 blocos, −5 dB a cada distância dobrada (o expoente 0,83; −22,9 dB a 96 blocos),
descontada a atenuação linear do OpenAL da camada (o ganho 1 − d/atenuação, `SoundEngine.java:338`). O nível não pula na troca das
camadas (o teste: ≤ 1,5 dB a 16 e a 32 blocos) e sempre cai com a distância; perto de 96, a camada longe some. O som que não tem a camada da
distância não toca (o bote e o alarme só até 32; o passo, o golpe sem efeito, o roer e o arranhar só até 16).

### 1.4 A voz pelo genoma (a V2 dá os genes)

- **O tom** (`voz.tom`, 0,75 a 1,25 pela idade) multiplica todo som dela, com ±3% a cada vez; o tom de cada entrada do `sounds.json` vai por
  cima (de 0,68 a 1,12). O jogo prende o tom final entre 0,5 e 2 (`SoundEngine.java:422-424`).
- **A faixa** (`voz.faixa`: os estalos 27%, a respiração 26%, o gemido 25%, a áspera 22%) escolhe o evento da voz; **o subconjunto** dela são
  60% das entradas da faixa (o mínimo 2), pela semente; a vez escolhe no subconjunto, nunca o mesmo pedaço duas vezes seguidas. A entrada sai
  pelo 1º número do sorteio da instância do som (`SomDaCriatura.Escolha`: o `WeighedSoundEvents.getSound` sorteia a entrada por ele), e
  quantas entradas há vem do `sounds.json` carregado: com as tomadas novas, o subconjunto cresce sozinho.
- **O relógio da voz:** na ESPREITA de 160 a 300 tiques, na PROCURA de 90 a 180, na CACA de 50 a 110, ÷ o ritmo (`voz.ritmo`, 0,7 a 1,3),
  × o temperamento (a barulhenta 0,6, a corredora 0,9, a que espreita 1,2, a paciente 1,3): de 23 a 557 tiques. Achou o jogador (a fase
  passa a CACA), a voz vem em 10 a 30 tiques. As outras fases não têm a voz do relógio: têm o som delas (1.6).
- **O alarme** (o aviso de 0,6 a 1,0 s antes do bote, o evento 102): **o da família** nas que têm o gene `timbreDaFamilia` (70,2% medido; o
  pedido: 60 a 80%; a Q27), o guincho curto do grito que o jogador aprende; **o só dela** nas outras: a entrada é o gene `alarme` (0 a 15),
  16 receitas distintas (os rosnados das tomadas ao contrário: crescem e param de golpe).
- **A silenciosa** (o temperamento, 7,9%, nunca nas noites 1 e 2): nenhum som a 8 blocos ou mais de quem ouve: nem a voz, nem os eventos,
  nem os passos. Abaixo de 8, tudo.

### 1.5 Os passos com o material do chão

A cada passo andado no chão (o comprimento pelo andar do genoma: 0,8, 1,1 ou 1,45 bloco, o manco alternando 0,75 e 1,5; × a raiz da escala; acima de 2,5 blocos/s o passo alonga na mesma proporção, e a cadência fica em ~3 passos
por segundo: a caçada a 5 a 6 blocos/s não vira uma metralhadora de passos),
o cliente toca **o passo do MATERIAL** do bloco debaixo (o `SoundType` do bloco, o som do jogo por referência: o metal soa metal, a madeira
soa madeira; o da S0 entra sozinho quando ela der o material de cada móvel), no tom 0,74 a 0,82 (abaixo do do jogador, pelo tom dela), e,
em 3 de 4 passos, **a camada molhada dela** (o gene `voz.passo`: o molhado, o seco, o estalado). O tapete e a neve fina soam por dentro (as
tags `inside_step_sound_blocks` e `combination_step_sound_blocks`, como o jogo faz). Só até 16 blocos.

### 1.6 Os eventos e as fases

| o que | quando | o som |
|---|---|---|
| o bote | o evento 100 | o estouro das tomadas 1 e 4 |
| o grito | o evento 101 (o fogo, o sol, a barulhenta) | o grito (`Inhuman_creature_shr_#4`), 4 cortes |
| o alarme | o evento 102 (o aviso) | 1.4 |
| o levantar | o evento 103 | a subida da tomada 4 (do silêncio ao rosnado), o gemido da 2, a respiração da 4 |
| o recuo do facho | o evento 104 | o fim do grito, a respiração, a áspera |
| o golpe sem efeito | o evento 105 | o baque surdo: o golpe no aço com o passa-baixa de 450 Hz |
| a ferida | o `handleDamageEvent` do cliente (no máximo 1 a cada 8 tiques) | os estouros curtos |
| o queimar | a ferida pelo fogo | o grito no tom 0,75 a 0,8 + o chiado do fogo do jogo por referência (`entity.generic.burn`, o tom 0,7) |
| o atordoado | a fase passa a ATORDOADA | o gemido que cai (o fim da tomada 1, a 2) |
| o sair da terra | a fase passa a EMERGINDO (ou ela aparece já saindo) | o gemido baixo + a terra do jogo por referência (`block.rooted_dirt.break`, `block.gravel.break`) |
| o enterrar | a fase passa a ENTERRANDO ou SUMIDA | o gemido que cai + a terra do jogo (`block.rooted_dirt.hit`, `block.gravel.hit`) |

Depois de um evento, a voz do relógio espera ao menos 25 tiques. Nenhum som do Warden nem do sculk (o teste e o script recusam a
referência): a criatura não pode ler como "um mod do Warden".

### 1.7 As legendas vagas

Uma por som (pt_br e en_us), sem dizer o que é: "Estalos molhados", "Uma respiração que não é a sua", "Um gemido", "Algo raspa a garganta",
"Um guincho curto" (o alarme da família), "Um rosnado que cresce" (o só dela), "Algo salta", "Um grito que não é humano", "Algo se levanta",
"Algo recua, chiando", "Um baque surdo", "Carne que estala", "Algo desaba", "Algo queima e grita", "A terra se mexe", "Algo cava", "Algo se
arrasta" (os passos), "Algo rói", "Algo arranha", "Um chamado ao longe", "Algo ao longe", "Algo se aproxima", "A noite chama". O dono troca
qualquer uma numa linha do lang.

### 1.8 As fontes, os cortes e a paleta

As fontes (o zip `Sons Eleven Labs - Trailer 3.zip` do dono, só lido: o script o lê na memória, nada dele vai para o repositório), com os
prompts do `docs/video/trailer-03-fora-das-cidades.md`:

| a fonte | o que é (medido) | os cortes |
|---|---|---|
| `Horror_movie_creatur_#1` (c1) | o rosnado gutural alto, contínuo até 2,6 s, e a cauda que cai | a áspera, os estalos, o gemido que cai, o bote, o passo molhado, a camada longa |
| `#2` (c2) | o gemido grave e sonoro (a harmonicidade 0,7 a 0,9), baixo: −38 dB | o gemido, o levantar, a camada longa |
| `#3` (c3) | a respiração rouca (o centro de 1,5 a 2,6 kHz) e um rosnado no fim | a respiração, os estalos, o passo seco, o arranhar |
| `#4` (c4) | o silêncio até 0,9 s, a subida e o rosnado com ar | a áspera, a respiração, o levantar, o bote, o passo molhado |
| `Inhuman_creature_shr_#4` (g) | o grito (de 0,4 a 2,3 s, o centro de 3,1 a 3,8 kHz) com o osso estalando | o grito, o alarme da família, o recuo, o passo estalado |
| `Monster_slamming_int_#4` (p) | o golpe no aço e o raspar da cauda | o golpe sem efeito, o arranhar, o passo estalado |

Ficam de fora: as respirações (`Panicked_heavy_breat_*`: a do jogador em pânico, com os passos dele), os móveis e a porta (sons do mundo:
o S0 e o abrigo), a narração e **a música "GHOSTEMANE - BONESAW", que nunca entra** (o script recusa pelo nome e por durar mais de 10 s; o
teste confere que nenhum arquivo, nenhum crédito e nenhuma linha da lista a citam).

**Os cortes:** cada um procura o vale do som a até 40 ms do ponto pedido, perde o silêncio das pontas (40 dB abaixo do pico), ganha as
rampas (a voz 8 e 70 ms; o curto 3 e 30; o ao contrário 60 e 20), o passa-alta de 60 Hz, o filtro da camada e o nível eficaz igual (a voz
−18 dBFS, o curto −20, a longa −20; o pico ≤ −1 dBFS). **A paleta de hoje:** 77 cortes (26 da voz em 4 faixas, 16 alarmes ao contrário, 6 do
grito, 3 do bote, 13 do passo, 4 do roer, 3 do arranhar, 2 do baque, 3 longos e 1 do levantar) em 159 .ogg (as camadas), 1,9 MB, de 0,16 a
3,72 s. A meta do pedido (40 a 80 pedaços DE VOZ distintos) vem com as tomadas do prompt (1.11).

### 1.9 O portão da licença (a Q15)

- **A regra** (o pedido da V6, 4.7): os sons do ElevenLabs entram no jogo de teste já; **no zip publicado, só com o sim do dono**, com o
  crédito "elevenlabs.io"; sem o sim, **a reserva são gravações CC0** que o dono baixa (o freesound filtrado por CC0, conferidas uma a uma);
  **a última reserva**, os sons do jogo por referência ao evento, em outro tom, longe do Warden e do sculk.
- **Por quê:** as tomadas saíram do plano gratuito do ElevenLabs: "only for non-commercial purposes" (os termos de 09/10/2026, §1(c)); os
  termos dos efeitos sonoros pedem o plano com uso comercial para pôr o efeito num jogo e proíbem distribuí-lo como arquivo isolado ou
  biblioteca (`docs/design/estudos/alpha-jogavel/levantamento-som.md`, 5.2). O dono, 18/10/2026: o mod é "gratuito, não comercial, sem
  implicação legal". A conferir (não é FATO): se as recompensas da CurseForge contam como uso comercial. Decisão do dono.
- **O mecanismo:** a origem de cada som é DADO, na lista (`origens`: `elevenlabs` com `"publica": false`; `cc0` e `jogo` com `true`). O
  `python lab/sons_da_criatura.py --portao` sai com 1 se algum .ogg do mod vem de origem sem o sim (hoje: os 159, do ElevenLabs) e diz o
  que fazer. **A P0/P1 (a montagem do zip publicado) chama o `--portao` antes de montar** (o `lab/monta_modpack.py` é da porta da
  CurseForge, intocável até a Q8: a linha entra por ela).
- **Trocar, sem mexer no Java:**
  - o dono diz SIM: na lista, `"publica": true` na origem `elevenlabs`; o `--portao` abre; o crédito "elevenlabs.io" já está em cada linha
    do `creditos.txt`, que viaja no `.jar`, e vai também na página da CurseForge (o texto é da P1);
  - a reserva CC0: o dono baixa os arquivos; na lista, cada fonte nova com `"origem": "cc0"`, o `arquivo`, o `autor` e a `url`; os cortes
    apontam a fonte nova; `python lab/sons_da_criatura.py --fontes PASTA`; o teste e o `--portao` conferem;
  - a última reserva: a entrada do evento troca `{"corte": ...}` por `{"jogo": "minecraft:<evento>", "tom": 0.6}` (o `sounds.json` sai com o
    `"type": "event"`); o script e o teste recusam o Warden e o sculk. Sem as camadas filtradas (o som do jogo é um só).

### 1.10 Os contratos

| a frente | o que a V6 deixa | os nomes |
|---|---|---|
| a V0 (o tronco) | os ganchos cheios | `SonsDaCriatura.registrar()`, `ambiente(c)` e `passo(c, pos, chao)` mudos, `ferida(c, fonte)` (o cliente toca), `evento(c, id)` |
| a V2 (o genoma) | lê a voz | `VozDaCriatura.de(genoma)`: o `voz.tom`, a `voz.faixa`, o `voz.ritmo`, o `voz.passo`, o `voz.timbreDaFamilia`, o `voz.alarme`; o `andar()` e a `escala()`; a silenciosa pelo `JeitoDaCaca.de(genoma)` (o mesmo do `CriaturaDoVirus.silenciosa()`) |
| a V3 (as ações) | nada novo | ela lê os mesmos eventos (`ultimoEvento()`); os sons não dependem da animação |
| a V4, pacote 1 (a caça) | os eventos 104 e 105, as fases FUGINDO e SUMIDA | 1.6 |
| a V4, pacote 2 (o abrigo) | o roer e o arranhar nossos, no servidor | `SonsDaCriatura.roer(level, pos, estado)`, `arranhar(level, pos, estado)`; a costura abaixo |
| a V5 (o diretor) | os 4 sons do diretor (a atenuação 16: o volume que ela manda já cobre a distância) | `SonsDaCriatura.evento(Som.DIRETOR_CHAMADO, Camada.LONGE)`, e o `DIRETOR_LONGE`, o `DIRETOR_AVISO`, o `DIRETOR_PRESSAGIO`; a costura abaixo |
| a S0 (o material) | o passo dela lê o `SoundType` do bloco | quando o `getSoundType(BlockState)` do `BlocoMovel` der o material, o passo dela soa certo sem mudar nada aqui |
| a S1 (o eco) | todo som dela tem posição e a atenuação linear | nada a fazer: o Sound Physics trata |
| a S2 (o vento) | — | o silêncio antes da caçada é dela (pelo `Medo`) |

**A costura com o abrigo e o diretor** (quando a V4, pacote 2, e a V5 estiverem no main; os ganchos deles são `SonsDoAbrigo.trocar` e
`SonsDoDiretor.definir`, que não existem no main de hoje). No fim do `SonsDaCriatura.registrar()`:

```java
SonsDoDiretor.definir(SonsDoDiretor.Som.CHAMADO, evento(Som.DIRETOR_CHAMADO, Camada.LONGE));
SonsDoDiretor.definir(SonsDoDiretor.Som.LONGE, evento(Som.DIRETOR_LONGE, Camada.LONGE));
SonsDoDiretor.definir(SonsDoDiretor.Som.AVISO, evento(Som.DIRETOR_AVISO, Camada.LONGE));
SonsDoDiretor.definir(SonsDoDiretor.Som.PRESSAGIO, evento(Som.DIRETOR_PRESSAGIO, Camada.LONGE));
SonsDoAbrigo.trocar(new TocadorDoAbrigo());
```

e a classe `som/TocadorDoAbrigo` (o `roer` e o `arranhar` são os nossos; o resto são sons do mundo, a porta, a terra e a fogueira, e
ficam os do `SonsDoAbrigo.PROVISORIO`):

```java
final class TocadorDoAbrigo implements SonsDoAbrigo.Tocador {
	private static final SonsDoAbrigo.Tocador MUNDO = SonsDoAbrigo.PROVISORIO;
	@Override public void roer(Level l, BlockPos p, BlockState e) { SonsDaCriatura.roer(l, p, e); }
	@Override public void arranhar(Level l, BlockPos p, BlockState e) { SonsDaCriatura.arranhar(l, p, e); }
	@Override public void bater(Level l, BlockPos p, BlockState e) { MUNDO.bater(l, p, e); }
	@Override public void rangido(Level l, BlockPos p) { MUNDO.rangido(l, p); }
	@Override public void terra(Level l, BlockPos p) { MUNDO.terra(l, p); }
	@Override public void cavar(Level l, BlockPos p) { MUNDO.cavar(l, p); }
	@Override public void apagar(Level l, BlockPos p) { MUNDO.apagar(l, p); }
	@Override public void lenha(Level l, BlockPos p) { MUNDO.lenha(l, p); }
}
```

O compilador decide na hora da costura (as assinaturas são as do ramo `alpha-v4p2` em 20/11/2026, `67037365`).

### 1.11 O prompt de mais tomadas (para o dono)

No ElevenLabs, a ferramenta **Sound Effects** (não a de voz), a duração escrita à mão (a de cada prompt), a "prompt influence" em ~0,6, sem
o laço. Cada geração dá 4 variações: baixe TODAS (o MP3), ponha num zip só e mande. Com os 10 prompts, ~40 tomadas, ~80 pedaços: a paleta
do pedido. O que fica valendo é o que o dono ouvir e aprovar; o agente escolhe pela medida (o nível, a duração, o silêncio).

1. "Horror creature: rapid wet clicking and cracking from deep inside a broken throat, slimy, close, no voice, no music, 2 seconds"
2. "Inhuman creature breathing right next to the listener: slow, wet, rattling breaths through a ruined throat, very close, no music, 4 seconds"
3. "Horror creature sudden short alarm call: a sharp rising screech with a wet click at the end, as if it just found its prey, close, no music, 1 second"
4. "Horror creature collapsing, stunned: a falling wet groan that fades into weak twitching clicks, close, no music, 3 seconds"
5. "Horror creature getting back up: bones cracking back into place and a low guttural growl rising, close, no music, 2 seconds"
6. "Horror creature claws slowly scraping on a concrete wall and a metal door, close, no music, 3 seconds"
7. "Horror creature gnawing and chewing on a wooden door: wet bites and splintering wood, close, no music, 3 seconds"
8. "Distant inhuman creature call echoing across an empty ruined city at night, far away, long, mournful and twisted, no music, 5 seconds"
9. "Many-limbed horror creature crawling fast on concrete: wet slapping steps and dragging flesh, close, no music, 3 seconds"
10. "Horror creature low twisted moan, inhuman and slow, wet, close and unsettling, no music, 4 seconds"

A licença é a mesma (o plano gratuito: 1.9). Se o dono gerar num plano pago, essas tomadas ganham a origem própria na lista.

### 1.12 Como rodar

- `python lab/sons_da_criatura.py` (gera tudo, ~10 s; `--prancha X.png`, `--kit PASTA`, `--fontes PASTA`, `--zip ZIP`) e
  `python lab/sons_da_criatura.py --portao`.
- O teste: `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.SonsDaCriaturaTest` (e `:criaturas:compileClientJava`, o cliente).
- No jogo de teste, cada toque escreve a linha `[som]` no log (o som, o porquê, a camada, a distância, o volume, o tom, a entrada, a
  semente, a fase; o passo com o bloco e o som do material): só com o mod do dev carregado.

### 1.13 O que o medido mostrou (20/11/2026)

| a prova | o medido |
|---|---|
| o script (`python lab/sons_da_criatura.py`, ~10 s) | 159 .ogg em 77 cortes e 25 eventos, 1,9 MB; de 0,16 a 3,72 s; o nível eficaz de −23 a −18 dBFS (a voz −18, o curto −20, as camadas médio −19,5 e longe −21), o pico ≤ −1 dBFS; rodar de novo dá os mesmos bytes (o md5 da pasta igual nas duas rodadas); a prancha dos espectrogramas em `v6-espectrogramas.jpg` (nesta pasta, `docs/design/estudos/alpha-jogavel/`): a camada longe sem o agudo |
| o `--portao` | sai com 1: "PORTÃO FECHADO: 159 .ogg de origem sem o sim do dono para o zip publicado (elevenlabs; a Q15)" |
| o teste (`:criaturas:compileClientJava :criaturas:test --tests com.devilsden.criaturas.SonsDaCriaturaTest`, a vaga leve, 20/11/2026 08:29) | 6 de 6 verdes: 159 .ogg mono de 44,1 kHz, cada um com a linha de crédito e o "elevenlabs.io"; as 3 longas ≤ 4,0 s, as outras ≤ 2,0 s; nenhum arquivo, crédito ou linha da lista com a música do trailer; o `sounds.json`, o catálogo do Java e a lista do lab com os mesmos 46 eventos (25 sons × as camadas); as camadas de cada som com os mesmos cortes na mesma ordem; as 25 legendas nas duas línguas; em 10.000 genomas, **o timbre da família 70,2%** (a fatia: 60 a 80%), **a silenciosa 7,9%**, as faixas 26,5/26,2/25,7/21,7%, os passos 40,1/29,8/30,1%, o intervalo de 23 a 549 tiques, nenhum pedaço em mais de 75% das criaturas da faixa, os 16 alarmes só dela distintos; as camadas trocam a 16 e a 32 blocos sem pulo (≤ 1,5 dB) e o nível sempre cai |
| a curva (o nível que sai, em relação ao de 4 blocos) | 5 blocos −2,0 dB; 10, −6,6; 16, −10,0 (a troca para o médio); 32, −15,0 (a troca para o longe); 60, −19,5; 90, −24,1; a 95, nada |
| a compilação e a suíte | o comum e o cliente da V6 compilam (o `:criaturas:compileClientJava`); o `:criaturas:test` inteiro, 65 de 65 nas 12 classes (a vaga leve, 08:37, e de novo às 12:18, depois do `creditos.txt` em minúsculas e dos merges: os da V0, da V2, da V4, pacote 1, e os 6 da V6); o `SaisTest` (os sais `0xA1FA_0600L` a `0604L` sem dono repetido) e o `RoteiroTest` (10 de 10: o `alpha-v6.txt` se lê) do dev, verdes (08:44); de novo depois do merge do main (o 4º expresso) e do `alpha-e1p2` (o `volume` e o `gravar_som` do roteiro): o `SaisTest` e o `RoteiroTest` 22 de 22 (10:34) |
| o kit de escuta do dono (fora do Git: `C:\Users\pedro\.devilsden-build\wt-alpha-v6-build\v6\kit\`) | 41 faixas, 1,5 MB: cada evento na camada perto (a voz e o grito também no médio e no longe; os do diretor), e 6 criaturas, cada uma com as 6 primeiras vozes do subconjunto dela no tom dela e o alarme no fim; o `LEIA.txt` diz o que ouvir |

**A rodada 1** (o roteiro `alpha-v6`, o mundo `teste_alpha_v6`, a semente 20261003, 20/11/2026 das 10:52 às 10:58, com a máquina sozinha e
o escritor "wave": "criando o mundo" no log) — o que o LOG provou (as 119 linhas `[som]`: 71 toques e 48 passos):

| a prova | o medido |
|---|---|
| a voz pela distância (a mesma criatura, 20261143, sem IA, na fase da caça) | a 5 blocos, a camada perto, o volume 1,00; a 15, perto, 0,89; a 30, o médio, 0,50; a 60, o longe, 0,28; 6 vozes em cada janela de 24 s, as entradas 4, 5, 2, 4, 2 e 1 do subconjunto dela (nunca a mesma duas vezes seguidas), o tom de 0,85 a 0,88 |
| a silenciosa (20261170) | a 12 blocos, NENHUM toque em 18 s; a 5 blocos, a voz |
| os passos | 48: no ferro 21, nas tábuas 10, na pedra 9 e na areia queimada do Ermo 8 (o som do material de cada bloco), com a camada molhada em 35 (73%; a regra: 3 de 4) |
| os eventos | o alarme da família 2 e o só dela (o 2, da 20261131) 1; o bote 3; o grito 4; o levantar 1; o golpe sem efeito 1; a ferida 4; o queimar 5; o atordoado 2; o enterrar 2; o sair da terra 1 |
| os erros | nenhum "Failed to load model" nem "Invalid rotation"; nenhum som nosso faltando; o único erro de recurso era o nome `CREDITOS.txt` em maiúsculas ("Invalid path in mod resource-pack": o pacote de recursos só aceita minúsculas), consertado para `creditos.txt` |
| o WAV | NÃO vale para o nível: a música do jogo tocou por cima de tudo (o piano, com os picos em 330, 370, 392, 440 e 494 Hz em todas as janelas; o volume 0 só calava o vento e o tempo). A rodada 2 cala todas as categorias menos a dos hostis |

**A rodada 2** (o mesmo roteiro com todas as categorias caladas menos a dos hostis, 20/11/2026 das 12:04 às 12:11, a máquina sozinha e o
escritor "wave"; os trechos medidos pelo `python lab/analisa_som.py tudo <BD>/run/saida`; o log, 65 toques e 32 passos, repetiu a rodada 1):

| o trecho (o `gravar_som`) | o medido no WAV do jogo |
|---|---|
| sem criatura (6 s) | −99,3 dBFS: o silêncio digital (nada mais toca) |
| a voz a 5 blocos (perto) | o nível ativo −29,3 dBFS, o pico −10,0; o centroide 1.289 Hz; 6 eventos (as 6 vozes do log) |
| a 15 blocos (perto) | −36,7 dBFS (−7,4 dB; a curva pede −7,5), o pico −17,4; o centroide 1.294 Hz |
| a 30 blocos (médio) | −43,2 dBFS (−13,9 dB; a curva, −13,0), o pico −24,1; o centroide 1.141 Hz |
| a 60 blocos (longe) | −49,6 dBFS (−20,3 dB; a curva, −18,1, mais os −3 dB e o grave só da camada longe), o pico −31,0; o centroide **846 Hz** (o agudo foi embora) |
| a silenciosa a 12 blocos | **−99,3 dBFS: nada** (0 eventos) |
| a silenciosa a 5 blocos | −29,5 dBFS ativo, o pico −8,2; 4 eventos |
| a caça no ferro | o centroide **1.738 Hz** (o pico −7,8): os passos no metal são mais claros |
| a caça nas tábuas | o centroide **1.016 Hz** (o pico −7,8): os da madeira, mais surdos |
| os eventos; o grande e o fogo | 9 e 8 eventos; o centroide do fogo 3.878 Hz (o grito e o chiado) |

A prancha: `docs/design/estudos/alpha-jogavel/v6-rodada-2.png` (os 6 trechos, de 0 a 8 kHz). O kit de escuta do dono com o som do JOGO (os
10 trechos, os WAV e os espectrogramas, com o `OUVIR.txt`): `C:\Users\pedro\.devilsden-build\wt-alpha-v6-build\v6\kit-jogo\` (fora do Git).
O eco (dentro e fora de casa) não está aqui: é da S1, e o jogo de teste não tem o Sound Physics.
