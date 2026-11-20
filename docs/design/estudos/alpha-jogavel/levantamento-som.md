# O som de hoje: os sons próprios, o vento, o SoundType de cada bloco e os sons da criatura

atualizado: 19/11/2026
cobre: o levantamento (só leitura) do som do Devils Den em 19/11/2026 para o pedido 3 da Alpha jogável: os 3 eventos de som e os 6 OGG do mod Atmosfera e como o lab/gera_sons.py os faz, o que toca no mundo e com que frequência, o SoundType dos 567 blocos das quatro famílias (com o material estimado dos 282 móveis), os passos, a ausência de mixin de som, os sons do Trailer 3 (o zip do ElevenLabs) e a ausência de eco e de reverberação

> Pedido do dono que este levantamento atende: [[../../03-alpha-jogavel]], o pedido 3 ("o eco e a reverberação nos lugares fechados
> (os passos e a criatura); o vento que não se repete; o som de cada material"). **FATO** é o que foi lido no código, medido ou citado;
> **PROPOSTA** é ideia do agente. As linhas do jogo vêm do código do Minecraft 1.20.1 pelo `python lab/fonte_mc.py` (o número é a linha
> do arquivo-fonte); as contagens dos blocos saíram de uma leitura estática do código (um script no scratchpad desta sessão, fora do
> projeto; o método está em cada seção para refazer).

## 0. Em uma tela

- **FATO:** o pack tem **3 eventos de som próprios e 6 arquivos** (o vento, 3 rajadas, 2 tremores), todos do mod Atmosfera, todos
  **sintetizados por código** (ruído filtrado, sem áudio de terceiros) pelo `lab/gera_sons.py`, sem mudança desde 03/10/2026 (commit
  `f7035121`). Nenhum outro mod tem `sounds.json`.
- **FATO:** **o vento é um laço de 12 s** (`vento.ogg`) que o jogo repete sem parar nos 4 biomas não vulcânicos: ~300 repetições por
  hora, no volume cheio **também dentro dos prédios** (o tocador de laço de bioma do jogo não olha o céu). É a raiz do "o vento é
  repetitivo".
- **FATO:** **567 blocos registrados** nas quatro famílias usam **12 dos 103 SoundTypes** do 1.20.1: METAL 323 (57%), WOOD 110 (19%),
  STONE 63 (11%), WOOL 44 (8%) e o resto com 11 ou menos. A decoração (282 móveis) só tem **dois sons**: WOOD (85) e METAL (197), e o som
  sai da **ferramenta** escolhida no gerador (machado ou picareta), não do material.
- **ESTIMATIVA (o agente, pelo volume das caixas dos modelos):** em **154 dos 282 móveis (55%)** o som de hoje não bate com o material
  que domina o modelo: 50 de plástico, 13 de tecido, 11 de concreto, 5 de louça, 5 de vidro e 5 de borracha soam METAL; 17 de tecido, 14
  de plástico e 12 de papel soam WOOD.
- **FATO:** nas ruínas e nos carros o material existe no nome do auxiliar Java (`metal()`, `pano()`, `plastico()`, `macio()`...), e
  alguns blocos têm uma propriedade de material no estado (o tapume de zinco ou de compensado, a escada de alumínio ou de madeira, o fardo
  de papelão, PET, lata, filme ou sucata, a tampa de bueiro de ferro ou de concreto) que o som **ignora**: um bloco, um SoundType.
- **FATO:** os passos seguem a regra do jogo (o SoundType do bloco debaixo, a cada ~1,67 bloco andado, no volume 0,15). As **camadas finas
  do chão** (papelada, lixo, cacos; tudo abaixo de 3,2 px) **não soam**: soa o piso debaixo delas, porque nenhum bloco nosso está nas tags
  de passo do jogo.
- **FATO:** **não há eco nem reverberação** em lugar nenhum: o 1.20.1 não usa o EFX do OpenAL (0 ocorrências), nenhum mixin nosso toca
  no som, e o pack só tem os 6 mods próprios e o Fabric API. A única regra de "dentro e fora" do som é a rajada abafada a 40% debaixo de
  teto.
- **FATO:** a criatura **não existe no jogo**. O que existe é o zip do Trailer 3: 4 tomadas de 4 s da voz da criatura, 1 grito de 3 s,
  o golpe na porta de aço, os móveis caindo, a porta rangendo e a respiração com os passos, todos MP3 **estéreo** de 48 kHz, gerados no
  **ElevenLabs no plano gratuito** (sem licença comercial; os termos de efeitos proíbem distribuir o áudio como arquivo isolado), mais uma
  música com direitos de terceiros que não pode entrar no mod.

## 1. Os sons próprios

### 1.1 O que existe (FATO)

O único `sounds.json` de `mods/*/src/main/resources/assets/*/` é o do Atmosfera
(`mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds.json`:1-25). Os eventos são registrados em
`mods/atmosfera/src/main/java/com/devilsden/atmosfera/SonsAtmosfera.java`:15-17, todos com `SoundEvent.createVariableRangeEvent`
(:22-25: o alcance de 16 blocos que cresce com o volume; MC `net/minecraft/sounds/SoundEvent.java`:20, 29-35). Nenhum outro
`Registry...SOUND_EVENT` existe nos mods (busca em todo `mods/`).

| evento | arquivos (medidos com ffprobe em 19/11/2026) | nível médio / pico | no sounds.json | legenda |
|---|---|---|---|---|
| `devilsden_atmosfera:ambiente.vento` | `vento.ogg`, 12,000 s | -23,1 / -9,3 dB | `stream: true`, 1 arquivo | nenhuma |
| `devilsden_atmosfera:tempestade.rajada` | `rajada_1..3.ogg`, 3,200 s cada | médios -19,0, -20,2 e -17,4; picos -2,6, -3,4 e -3,0 dB | 3 arquivos, sorteio igual | "Rajada de vento" (`lang/pt_br.json`:4) |
| `devilsden_atmosfera:terremoto.tremor` | `tremor_1..2.ogg`, 3,000 s cada | médios -16,1 e -15,8; picos -2,1 dB | 2 arquivos | "O chão treme" (`lang/pt_br.json`:5) |

Os seis são OGG Vorbis **mono** de 44,1 kHz, 108 KB no total. São os únicos `.ogg` fora de `build/` em `mods/`.

### 1.2 Como são feitos: o `lab/gera_sons.py` (FATO)

- **De onde:** sintetizados por código, "ruído filtrado, nenhum trecho de áudio de terceiros" (`lab/gera_sons.py`:2-10). O numpy e o
  scipy fazem o WAV; o ffmpeg converte para OGG Vorbis mono, qualidade 4, sem metadados (:129-139). Semente fixa: rodar de novo dá o
  mesmo arquivo.
- **Licença:** arte nossa, como as texturas (a memória `arte-texturas-e-modelos`); nenhuma licença de terceiro envolvida.
- **O vento** (:66-77): ruído marrom em banda de 50 a 650 Hz com lufadas lentas (senos de 3,1, 5,3 e 8,7 s) e um assobio fraco de
  500 a 900 Hz; gera 14 s e funde os 2 s do fim com os do começo para o laço de 12 s emendar sem pulo.
- **A rajada** (:80-88): chiado em banda em volta de 550, 700 ou 900 Hz mais um grave, subindo em 0,5 s e sumindo em 1,6 s.
- **O tremor** (:91-108): grave abaixo de 140 Hz com corpo de 90 a 260 Hz (o ⛑ de 03/10/2026: só o grave sumia na caixa de notebook),
  pulsando a 7 Hz, com 9 estalos de pedra.
- **A aprovação:** o roteiro do M2 pedia o dono aprovando "as fotos de cada evento e o que mede cada pedido"
  (`docs/design/02-roteiro-capitulo-1.md`:219); a documentação registra só que os sons "carregaram sem erro no log do jogo"
  (`docs/arquitetura/07-a-atmosfera.md`:139). Não há registro de o dono ter julgado o vento pelo ouvido.

### 1.3 O que toca hoje no mundo, e com que frequência (FATO)

| som | quem toca | onde | quando, com que frequência | categoria (o controle de volume do jogador) |
|---|---|---|---|---|
| o vento (laço de 12 s) | o jogo (`BiomeAmbientSoundsHandler`), porque o `BiomasAtmosfera.java`:27-28 o põe como `ambient_sound` dos biomas da tag `vento` | deserto queimado, ermo de pedra, leito seco, floresta morta (`data/devilsden_atmosfera/tags/worldgen/biome/vento.json`) | sempre, sem pausa; volume 1,0, sem posição (`relative`); só troca ao mudar de bioma, com 2 s de transição (MC `BiomeAmbientSoundsHandler.java`:24, 49-66, 116-146) | Ambiente |
| o laço do delta de basalto (do jogo) | o jogo | terras vulcânicas (`worldgen/biome/terras_vulcanicas.json`:22) | sempre | Ambiente |
| os sons de caverna (`minecraft:ambient.cave`) | o jogo, pelo `mood_sound` dos 5 biomas (`worldgen/biome/*.json`:10-14, `tick_delay` 6000) | onde o sorteio em volta do jogador acha luz do céu 0 e luz de bloco 0: interiores fundos, túneis do metrô, cavernas | o "humor" sobe 1/6000 por tique no escuro total: ~1 a cada 5 min de escuro contínuo; com luz do céu, desce (MC `BiomeAmbientSoundsHandler.java`:73-112). Ao ar livre, à noite, não toca (a luz do céu não depende da hora) | Ambiente |
| as rajadas | `Ceu.sons` (`mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/Ceu.java`:174-181), a cada tique do cliente (`DevilsDenAtmosferaClient.java`:31) | deserto (tempestade de areia) e ermo (de poeira), com a tempestade acima de 0,2 | chance 1/60 por tique: ~1 a cada 3 s; volume 0,72 a 1,2 (0,6 + 0,6 × a força), **× 0,4 debaixo de teto**; tom 0,85 a 1,15; a tempestade dura 2 a 4 min e volta a cada 20 a 40 min (`docs/arquitetura/07-a-atmosfera.md`:72-75) | Clima |
| o tremor | `Ceu.sons` (:182-185) | qualquer bioma no terremoto; a região vulcânica na grande erupção | chance 1/40 por tique: ~1 a cada 2 s; volume 0,8 + 0,6 × a força (até 1,22 no terremoto, 1,4 na erupção); tom 0,8 a 1,0. Terremoto: 15 a 30 s a cada 40 a 80 min; erupção: 60 a 90 s a cada 60 a 120 min, perto de vulcão (07-a-atmosfera.md:77-78) | Ambiente |
| o trovão dos raios secos | o raio do jogo | qualquer bioma | um raio a cada ~4 s perto do jogador, por 1 a 2 min, a cada 25 a 50 min (07-a-atmosfera.md:76) | Clima |
| a chuva | o jogo | só floresta morta e leito seco (a tag `chuva_acida`) | quando chove | Clima |
| o chiado da plantação morta | `ChuvaAcida.java`:87-91, `levelEvent(1501)` = `LAVA_FIZZ` (MC `LevelEvent.java`:45) → `LAVA_EXTINGUISH`, volume 0,5, tom ~2,6 (MC `LevelRenderer.java`:2819-2823) | onde a chuva ácida mata a plantação | raro | Blocos |
| a erupção | `Erupcao.java`:49-51 (`GENERIC_EXPLODE`, `LAVA_POP`, `BLAZE_SHOOT`) e `BombaDeLava.java`:34 (`LAVA_POP`) | a caldeira do vulcão | a cada 2 s durante a erupção | Blocos |
| a vidraça que trinca | `VidroQuebravel.java`:208-214 (`GLASS_BREAK` em 0,35/1,7, 0,7/1,25 e 0,9/1,0 por estágio) | as janelas | a cada golpe | Blocos |
| abrir e fechar um móvel guardado | `GuardadoBlockEntity.java`:30-39, 118-124: **`BARREL_OPEN` e `BARREL_CLOSE` (o barril de madeira) para os 19 guardados**, volume 0,5 | o arquivo de aço, a geladeira, o cofre, o baú de brinquedos... (`Mobilia.java`:376-386) | a cada abrir e fechar | Blocos |
| a música | o jogo: nenhum bioma nosso tem `music`, então toca a do jogo (`Musics.GAME`; MC `Minecraft.java`:2447) | todo o mundo | uma faixa a cada 10 a 20 min (12000 a 24000 tiques; MC `Musics.java`:17-21) | Música |
| os passos, quebrar, pôr, bater e cair em bloco | o jogo, pelo SoundType do bloco (seção 2 e 3) | todo bloco | a cada passo ou golpe | Jogadores / Blocos |
| mobs | **nenhum**: o mundo não gera mob comum (a memória `sem-mobs-comuns`; `SemMobsComunsMixin.java` corta phantom, patrulha, gato, cerco e mercador) | — | — | — |

### 1.4 Por que o vento repete (FATO e conta)

- Um único arquivo de 12 s em laço: em 1 hora de jogo no mesmo bioma, **300 repetições idênticas** (3600 / 12).
- O mesmo laço nos 4 biomas não vulcânicos: atravessar biomas não muda o vento.
- Não varia com a hora, o clima, o lugar nem com estar dentro ou fora: o `LoopSoundInstance` toca em volume 1,0 até o fim do bioma
  (MC `BiomeAmbientSoundsHandler.java`:116-146). Dentro de uma casa fechada, o vento é o mesmo da rua.
- Fora das tempestades não há rajada nenhuma: a única variação do vento são as rajadas, só nas tempestades de areia e de poeira.

## 2. O SoundType de cada família de blocos

### 2.1 Como o jogo usa o SoundType (FATO, MC 1.20.1)

- Um SoundType reúne **5 sons** (quebrar, passo, pôr, bater, cair) mais o volume e o tom (MC `SoundType.java`:644-660). Todo
  `BlockBehaviour.Properties` nasce com **STONE** (MC `BlockBehaviour.java`:907); `.sound(...)` troca (:1020-1021).
- **METAL toca com tom 1,5** (MC `SoundType.java`:29-31): os 323 blocos METAL do pack soam o metal agudo.
- O som vem de `Block.getSoundType(BlockState)` (MC `Block.java`:461-462), chamado pelo estado (MC `BlockBehaviour.java`:799-800): **dá
  para devolver um som por estado** (variante, material, estágio) sem mixin. No 1.20.1 do Fabric o método só recebe o estado (sem o mundo
  nem a posição).
- O construtor de `SoundType` é **público** (MC `SoundType.java`:652): um SoundType próprio com eventos próprios não pede mixin.
- O 1.20.1 tem **103 SoundTypes prontos** (contados no `SoundType.java`), entre eles COPPER, NETHERITE_BLOCK, CHAIN, LANTERN, ANVIL,
  DECORATED_POT (cerâmica), GLASS, WOOL, MOSS_CARPET, BAMBOO_WOOD, NETHER_WOOD, CHERRY_WOOD, CHISELED_BOOKSHELF, DEEPSLATE, TUFF,
  PACKED_MUD, MUD_BRICKS, SCULK, SLIME_BLOCK, HONEY_BLOCK, BONE_BLOCK. **Não há plástico, papel nem borracha.** Nenhum mod nosso cria
  SoundType nem sobrescreve `getSoundType` (busca em `mods/`).

### 2.2 A tabela por família (FATO, contado no código)

Método: em cada `Blocos*.java` (e no `FluidosTerra.java`), cada campo que registra bloco; o som é o primeiro `.sound(SoundType.X)` da
expressão ou do auxiliar que ela chama; sem nenhum, STONE (o padrão). Na decoração, o som sai de `madeira()` (seção 2.4): as tags
`mineable/axe.json` (85) e `mineable/pickaxe.json` (197) dos recursos da decoração, que o teste amarra ao Java. O material que o bloco
representa foi lido no nome, no comentário e no auxiliar de cada bloco.

| família | blocos | SoundType de hoje | o material que os blocos representam | onde o som não bate (exemplos, FATO pelo nome ou comentário) |
|---|---|---|---|---|
| **decoração** (`BlocosDaDecoracao.java`:36-40) | 282 | METAL 197 · WOOD 85 | todos: aço, plástico, madeira, tecido, papel, vidro, louça, borracha, couro, concreto (seção 2.3) | 154 pela estimativa da seção 2.3 |
| **ruínas: rodovias, vilas, prédios, comércio, rua, ferrovia, terminal** (`BlocosRuinas.java`) | 94 | METAL 47 · STONE 28 (padrão) · GRAVEL 6 · GLASS 5 · WOOL 5 · WOOD 1 · CHAIN 1 · LANTERN 1 | asfalto, concreto, reboco, tijolo, calçada, telha, quadra (padrão STONE); aço (viga, vergalhão, chapa, grade, poste, placas, letreiros, trilhos, treliça, contêiner, relógio); vidro; toldo e bandeira (pano); pneus; entulho, lastro, cascalho | pneus (borracha) → WOOL (:184-185); a telha de cerâmica soa pedra (o jogo faz o mesmo com a terracota) |
| ruínas: a frente 4R (`BlocosDa4R.java`) | 33 | METAL 19 · WOOL 8 · STONE 2 · WOOD 2 · SAND 1 · GRASS 1 | o auxiliar `metal()` (:292-294) e o `pano()` (:296-298) | cones (plástico) → WOOL (:204-205); o fardo de papelão, PET, lata, filme ou sucata (:136) → GRASS (:266-267); a escada prolongável de alumínio **ou de madeira** (`lab/r4_cidade.py`:59-61) → METAL (:155); a tabela de basquete de compensado, acrílico ou chapa (`lab/r4_cidade.py`:340) → METAL (:173); o frade de concreto (`lab/r4_obras.py`:42-55), formas 5 a 9 do pilarete → METAL (:212) |
| ruínas: bases militares (`BlocosMilitares.java`) | 21 | WOOL 9 · METAL 5 · WOOD 4 · GRAVEL 1 · CHAIN 1 · STONE 1 | lonas, sacos de areia, catre, varal, rede, coturnos, equipamento e rádio (`miudo()`, :151-155, e `lona()`, :158-160); galões, ouriço, gerador, cunhetes, mastro; vara, mesa, caixa, mapa | o rádio de campanha (aparelho) → WOOL (:126); os coturnos (couro) → WOOL |
| ruínas: rua 2R (`BlocosDaRua2R.java`) | 18 | METAL 11 · STONE 6 · GLASS 1 | sirene, caixa de comando, banca, catraca, portões, totens, máquina de bilhetes (aço); pinturas, calçada do lote, bueiro; guichê | a tampa de bueiro: forma 0 de ferro, 1 grelha de ferro, 2 de concreto (:42-44) → STONE nas três (:115) |
| ruínas: rua 3R (`BlocosDaRua3R.java`) | 12 | METAL 7 · WOOD 3 · WOOL 1 · STONE 1 | cartaz no poste, andaime, caçambas de entulho, coreto, defensa, guarita (aço); tapume, pneu-placa, cruz; cartaz colado; vaga pintada | o tapume: 45% compensado, **35% zinco**, 20% compensado pintado (`cidade/Obras3R.java`:258-262) → WOOD nos três (:103); o pneu-placa (borracha) → WOOD (:124); o cartaz colado (papel) → WOOL (:99) |
| ruínas: energia (`BlocosDaEnergia.java`) | 10 | METAL 5 · WOOD 3 · STONE 2 | postes de madeira e cruzeta; isolador, viga, torre, chave, transformador; o nó dos fios e a âncora do estai | o nó dos fios (invisível, sem colisão) → STONE padrão (não se ouve) |
| ruínas: indústria (`BlocosDaIndustria.java`) | 10 | METAL 4 · WOOD 4 · STONE 1 · WOOL 1 | bobina, moitão, bomba, placa (aço); IBC, bombona, cadeira de plástico; carretel; tampa de concreto; toco de cabo | **o auxiliar se chama `plastico()` e dá WOOD** (:95-97): o contentor IBC, a bombona e a cadeira de plástico (:54-73); o toco de cabo (borracha) → WOOL (:84-85) |
| ruínas: mineradora (`BlocosDaMineradora.java`) | 10 | STONE 5 · METAL 3 · GRAVEL 1 · WOOL 1 | cavas de granito, basalto e calcário, rachão, minério (`rocha()`); britador, correia, peneira; pó de pedra; pneu gigante | o pneu gigante (borracha) → WOOL (:63-64) |
| ruínas: aeroporto (`BlocosDoAeroporto.java`) | 8 | STONE 5 · GRAVEL 1 · METAL 1 · WOOL 1 | placa de concreto, pinturas, concreto queimado; chão queimado; luz de pista; biruta | — |
| ruínas: comércio (`BlocosDoComercio.java`) | 7 | METAL 4 · NETHERITE_BLOCK 1 · WOOD 1 · WOOL 1 | caixa eletrônico, gavetas do cofre, coluna do elevador, porta de aço; **a porta do cofre** (o único metal pesado do pack, :37); banca e lona da feira | — |
| ruínas: rua (`BlocosDaRua.java`) | 6 | METAL 5 · STONE 1 | hidrante, orelhão, painel de anúncio, esteira, mapa do metrô; número pintado | — |
| ruínas: metrô (`BlocosDoMetro.java`) | 5 | STONE 3 · METAL 1 · LANTERN 1 | azulejo, aduela, borda da plataforma; placa; luminária de teto | o azulejo de cerâmica soa pedra (como a terracota do jogo) |
| ruínas: polícia (`BlocosDaPolicia.java`) | 5 | CHAIN · METAL · WOOL · WOOD · STONE (1 cada) | concertina; holofote; cone; cavalete; barreira de concreto | o cone (plástico) → WOOL (:36-37) |
| ruínas: coleta (`BlocosDaColeta.java`) | 4 | METAL 3 · WOOD 1 | as lixeiras de ferro; a caçamba verde, "a plástica de 1.000 L" (:21-23) | a caçamba plástica → WOOD (:31-32) |
| ruínas: aterro (`BlocosDoAterroSanitario.java`) | 4 | GRAVEL 2 · WOOL 1 · METAL 1 | lixo compactado, lodo seco; manta de PEAD; tampa de dreno | a manta de PEAD (plástico) → WOOL (:29-30) |
| ruínas: cerca (`BlocosDaCerca.java`) | 3 | WOOD 2 · METAL 1 | mourão, porteira; latão de leite | — |
| ruínas: logística (`BlocosDaLogistica.java`) | 1 | WOOD 1 | o pallet | — |
| **carros** (`BlocosCarros.java`) | 22 | WOOL 14 · METAL 8 | `CARRO` e `PARTE_DO_CARRO` (:21-23, METAL pelo `propriedades()`, :123-126): **todo veículo é um bloco só** (carro, ônibus, caminhão, moto e avião: o `Estacionar`, as `Quedas`, o `QuedasNaMetropole` e o `OficinaDaMina4C2` os põem); miúdos de metal (chapa retorcida, carrinho de bordo, desencarcerador, peça de bicicleta, cilindro de ar, carrinho enterrado); miúdos "de pano e de plástico" pelo `macio()` (:96-98, 112-115): malas, bolsas, cédulas, malote, luminoso de táxi, caixa de isopor, calço de roda, rolo de mangueira, estojo de violão | o vidro, o pneu, o banco e o plástico do veículo → METAL; as malas rígidas, o luminoso, a caixa de isopor (plástico) e as cédulas (papel) → WOOL |
| **terra** (`BlocosTerra.java`, `vulcao/BlocosVulcao.java`, `fluido/FluidosTerra.java`) | 12 | STONE 7 (3 + 4 líquidos) · WOOD 2 · SAND 1 · BASALT 1 · WOOL 1 | areia queimada (SAND), rocha destruída (STONE), tronco morto e tábuas mortas (WOOD), escória radioativa (BASALT), fogo radioativo (WOOL, sem colisão), respiradouro e bomba de lava; os 4 líquidos (o SoundType não toca) | nenhum: é a família que bate |
| **total** | **567** | METAL 323 · WOOD 110 · STONE 63 · WOOL 44 · GRAVEL 11 · GLASS 6 · CHAIN 3 · SAND 2 · LANTERN 2 · GRASS 1 · NETHERITE_BLOCK 1 · BASALT 1 | | |

O chão de fora não é bloco nosso, na maior parte: a regra de superfície do mundo (`mods/terra/src/main/resources/data/devilsden_terra/worldgen/noise_settings/ermo.json`)
põe gravel, stone, areia queimada, blackstone, basalt, packed mud, rocha destruída, sandstone, sand, coarse dirt, dirt, rooted dirt,
cobblestone e deepslate (contados nas regras em 19/11/2026).

### 2.3 A decoração por dentro: o material de cada móvel (ESTIMATIVA do agente)

**Método (para refazer):** para cada um dos 282 `blockstates/*.json` da decoração, os modelos do estado `inteiro` virado ao norte (todas
as variantes; as duas partes dos duplos); o volume de cada caixa (px³, espessura mínima 0,25), dividido entre as texturas das faces pela
área; cada textura ganha um material por (1) palavras fortes do nome (louça, azulejo, pneu, mangueira, vidro, espelho, cacos, garrafas),
(2) a função que a pinta nos geradores (`metal()`, `plastico()`, `madeira()`, `tecido()`, `concreto()` em
`lab/gera_texturas_decoracao.py`:101-169 e 986-1091, e os pintores das famílias `pintado`/`tinta` → metal, `roda`/`bola` → borracha,
`bau` → madeira, `tecido_liso` → tecido, `cesta` → plástico nos `lab/decoracao3_*.py`), (3) outras palavras do nome; o resto fica
"indefinido". O material do móvel é o de maior volume. **Limites:** volume não é o que se pisa ou se bate (a mesa de escritório dá metal
pelas pernas, mas o tampo é de madeira); o nome da textura pode enganar (o fogão sai "plástico" porque o gerador pintou o corpo com o
`plastico_branco`); 5 móveis ficaram indefinidos. Serve para a ordem de grandeza, não como a lista final.

| som de hoje | material dominante estimado (móveis) | exemplos |
|---|---|---|
| METAL (197) | **metal 97** | armário de aço, arquivo de aço, escada rolante, carrinho de compras, gôndola, cama hospitalar, extintor |
| METAL | plástico 50 | cadeira de plástico, geladeira, freezer, copiadora, engradados, cesta, garrafa PET, lixeiras, mesa de lanchonete, cadeiras empilhadas, monitor hospitalar, TV no suporte |
| METAL | tecido 13 | biombo, beliche, cadeira giratória, manequim, maca, forro caído e pendurado, carrinho de bebê, mangueira enrolada |
| METAL | concreto e pedra 11 | banco de praça, vaso de planta seca, tanque de lavar, churrasqueira, mesa de jogos, entulho solto e na laje |
| METAL | louça 5 | privada, pia de banheiro, box, cacos de louça, vaso decorativo |
| METAL | vidro 5 | garrafas quebradas, cacos de vidro, garrafas de vidro, casco de garrafa, foco cirúrgico |
| METAL | borracha 5 | pilha de pneus, pneu solto, pneu na laje, pneu pintado, cadeira de rodas |
| METAL | madeira 3 · couro 2 · papel 2 · orgânico 1 · indefinido 3 | carteira, gangorra, TV de tubo; cadeira de cabeleireiro e de diretor; placa de pictograma, produtos no chão |
| WOOD (85) | **madeira 31** | guarda-roupa, gaveteiro, estante de livros, camas, banco de igreja, mesa de sinuca, confessionário |
| WOOD | tecido 17 | sofá, poltrona, colchão no chão, cortinas, mochila, rede de dormir, roupas no chão, tapete sujo, guarda-chuva, guarda-sol |
| WOOD | plástico 14 | sacos e sacolas de lixo, copo descartável, lixo espalhado e na laje, caixas de arquivo |
| WOOD | papel 12 | papelada, papéis espalhados, jornais, revistas, caixas de papelão, cédulas espalhadas, remédios espalhados |
| WOOD | metal 4 · borracha 2 · orgânico 2 · concreto 1 · indefinido 2 | mesa de escritório, bancada de ferramentas, banco de vestiário, régua de altura; brinquedos no chão, mangueira estendida |

- **Bate:** 128 (45%: metal que soa METAL, madeira que soa WOOD). **Não bate:** 154 (55%): 100 dos METAL e 54 dos WOOD.
- **63 móveis** têm variantes de material dominante diferente (a gangorra de madeira ou de metal, a gaveta no chão, o guarda-chuva, os
  cacos de louça ou de vidro, a lixeira de coleta seletiva, os remédios de papel ou de vidro). **169 dos 282** têm a propriedade
  `variante` (contados nos blockstates). Hoje todas as variantes de um móvel soam igual.

### 2.4 Como o material é conhecido hoje (FATO)

- **Decoração.** Não existe campo de material. O som é efeito colateral da **ferramenta**: o gerador declara cada móvel como
  `id -> (nome pt, nome en, o desenho, tomba?, a ferramenta)` (`lab/gera_decoracao.py`:1307-1310, e o mesmo nos `lab/decoracao3_*.py`), a
  ferramenta vira as tags `mineable/axe` e `mineable/pickaxe`, o `Mobilia.madeira()` lista os de machado nos conjuntos `DE_MADEIRA*`
  (`mods/decoracao/src/main/java/com/devilsden/decoracao/Mobilia.java`:391-413: "Os de madeira (e os de pano e de papel): o som de madeira
  e o machado"), o `BlocosDaDecoracaoTest.java`:52-53 reprova se o Java e a tag divergirem, e o `BlocosDaDecoracao.java`:38-40 escolhe
  WOOD ou METAL (e a dureza e a cor de mapa) por esse único booleano. A documentação diz o mesmo (`docs/arquitetura/14-a-decoracao.md`:63-64).
  O material de verdade vive **em cada caixa do modelo**: `B(de, ate, mat, ...)` (`lab/gera_decoracao.py`:60), onde `mat` é o nome da
  textura, pintada por `metal()`, `plastico()`, `madeira()`, `tecido()`, `concreto()` ou por um desenho (`lab/gera_texturas_decoracao.py`:986,
  o dicionário `MATERIAIS`; as famílias acrescentam os seus em :1093-1104). Curiosidade: a louça, a cerâmica e a borracha são pintadas
  com o `plastico()`.
- **Ruínas.** O material está no nome do auxiliar Java de cada arquivo: `metal()`, `ferro()`, `pano()`, `lona()`, `miudo()`, `madeira()`,
  `plastico()` (WOOD), `rocha()`, `propriedadesDoAsfalto()`, `propriedadesDoConcreto()`, `parede()`, `propriedadesDaTelha()` (os quatro
  últimos sem `.sound`, logo STONE) (`BlocosRuinas.java`:258-325 e os auxiliares de cada `Blocos*.java`), e nos nomes das texturas dos
  geradores (`lab/gera_texturas.py`, `lab/gera_rua*.py`, `lab/r4_*.py`, `lab/gera_*.py`). Alguns blocos guardam o material **no estado**
  (`MATERIAL_2`, `MATERIAL_3`, `MATERIA_5`; a forma da tampa de bueiro), e o som não lê o estado.
- **Carros.** O modelo de cada veículo é um `.bbmodel` com cubos nomeados (`vidro`, `pneu`, `lataria`, `banco`, `plastico`...) e camadas de
  textura de pintura, detalhes e ferrugem (`lab/gera_carros.py`:1-30), mas no jogo o veículo inteiro é o `CARRO` com os `PARTE_DO_CARRO`
  invisíveis da colisão, que só guardam a altura (`ParteDoCarro.java`: a propriedade `ALTURA`, 1 a 8). O material dos cubos não chega
  ao bloco.
- **Terra.** Blocos simples, cada um com o SoundType do bloco do jogo que imitam (`BlocosTerra.java`:27-43, `BlocosVulcao.java`:25-41).

## 3. Os passos: o que toca ao andar

### 3.1 A regra do jogo (FATO, MC 1.20.1)

- **Quando:** a distância andada soma 0,6 por bloco; o passo toca quando ela passa de um inteiro (MC `Entity.java`:680-694, 955-957):
  **um passo a cada ~1,67 bloco** (conta do agente com as velocidades conhecidas do jogo, ~4,3 e ~5,6 blocos/s: ~2,6 passos/s andando e
  ~3,4 correndo).
- **Qual bloco:** o que fica **0,2 bloco abaixo dos pés** (`getOnPosLegacy`, MC `Entity.java`:647-648, 792-794): a partir do bloco que
  sustenta o jogador, descendo para a linha `floor(y - 0,2)` (:804-820). Consequência: **pisando em algo com menos de 3,2 px de altura
  (ou sem colisão), soa o bloco debaixo dele**.
- **O som:** o passo do SoundType, volume `0,15 × volume do tipo`, no tom do tipo (MC `Entity.java`:1042-1045); na água, abafado
  (`0,05`, tom × 0,8: :1037-1040).
- **O jogador** (MC `Player.java`:1586-1603) olha o bloco **de cima** do chão: se estiver na tag `minecraft:inside_step_sound_blocks`,
  soa só ele; se estiver na `minecraft:combination_step_sound_blocks`, soa ele (0,15) mais o chão abafado (MC `Entity.java`:1025-1035).
  No jogo, a primeira tem neve em pó, veios de sculk, líquen, vitória-régia, broto de ametista e pétalas; a segunda, os tapetes, o tapete
  de musgo, a camada de neve e as raízes (MC `VanillaBlockTagsProvider.java`:809-813). **Nenhum mod nosso põe bloco nessas tags**
  (as tags de bloco dos mods só têm `mineable`, `stairs`, `slabs`, `sand`, `planks`, `logs`, `climbable` e afins).

### 3.2 O que se ouve no Devils Den (FATO, pela regra acima e pela seção 2)

| onde se anda | o bloco | o passo |
|---|---|---|
| o ermo e os biomas | areia queimada · gravel, dirt, coarse dirt · packed mud · rocha destruída, blackstone, sandstone, cobblestone · basalto, escória · deepslate | SAND · GRAVEL · PACKED_MUD · STONE · BASALT · DEEPSLATE (MC `Blocks.java`: o basalto e o deepslate com `.sound`, :2076-2084 e :6713-6721; os de pedra sem, logo STONE) |
| rodovias, ruas, calçadas, praças, pisos e lajes de prédio, escadas de concreto, telhados de telha, quadra, metrô (azulejo, aduela, plataforma), pátio do aeroporto | asfaltos, concreto, calçada, reboco, telha, quadra, azulejo, placa de concreto | **STONE** (quase toda cidade soa pedra) |
| a ferrovia | trilho, para-choque, treliça · lastro e cascalho | METAL (tom 1,5) · GRAVEL |
| entulho, lixo do aterro, chão queimado | entulho, lixo compactado, lodo seco, chão queimado | GRAVEL |
| em cima de um veículo (carro, ônibus, avião) | `PARTE_DO_CARRO` | METAL (tom 1,5), igual no vidro, no pneu e na lataria |
| em cima de um móvel mais alto que 3,2 px | o próprio móvel | WOOD ou METAL (o sofá soa madeira; a cadeira de plástico, metal) |
| papelada, papéis, jornais, lixo espalhado, garrafas quebradas, cacos, roupas no chão, os miúdos do lixo, a manta, o furo da malha | a camada fina (ou sem colisão) | **o piso debaixo** (quase sempre STONE): a camada não soa |
| tábuas mortas, escada de tábuas, pallet | madeira | WOOD |

### 3.3 Os passos da criatura (FATO)

Todo mob usa a mesma regra (o passo do bloco) a menos que sobrescreva `playStepSound`, como o zumbi faz (MC `Zombie.java`:357-365). Não
existe entidade nossa: nenhum `EntityType` registrado nos mods.

## 4. Mixins de som no cliente (FATO)

- **Nenhum.** Os 9 mixins do pack e os alvos: `CeuNubladoMixin` (ClientLevel), `NeblinaMixin` (FogRenderer), `TremorMixin` (GameRenderer),
  `ChuvaNoChaoMixin` (Block), `GarrafaNaoPotavelMixin` (BottleItem), `MundoEstavelMixin` (WorldDimensions), `NetherDesligadoMixin`
  (PortalShape), `SemMobsComunsMixin` (os 5 geradores de mob) e `ServidorSemNetherMixin` (MinecraftServer). Só o Atmosfera e o Terra
  declaram mixins no `fabric.mod.json`.
- Nenhuma classe nossa usa `SoundInstance`, `SoundManager` ou `SoundEngine`. Todo som nosso sai por `level.playSound`,
  `level.playLocalSound` ou `level.levelEvent`: são 15 linhas em todo `mods/` (as da seção 1.3, mais o `levelEvent(2001)` de partícula e
  som de quebra em `ruinas/.../bloco/Bomba.java`:93 e `CaixaEletronico.java`:95).
- O áudio do jogo é OpenAL pelo LWJGL: atenuação **linear** até a distância do som (MC `com/mojang/blaze3d/audio/Channel.java`:113-118),
  sem oclusão (o som atravessa paredes) e com a opção de som direcional por HRTF (MC `Library.java`:25, 113).

## 5. Os sons da criatura do Trailer 3

### 5.1 O zip (FATO: listado com o `zipfile` do Python e medido com ffprobe e ffmpeg em 19/11/2026)

`docs/video/reels/trailer-03-terror/Sons Eleven Labs - Trailer 3.zip` (4,76 MB; 17 entradas, 5,04 MB descompactado; a mesma cópia em
`C:\Users\pedro\.devilsden-build-video\video\trailer-03\sons\`). O prompt de cada efeito está em `docs/video/trailer-03-fora-das-cidades.md`:271-276;
o uso no trailer, em :279-289.

| arquivo | o que é (o prompt) | duração | formato | nível médio / pico | silêncio nas pontas (abaixo de -45 dB) |
|---|---|---|---|---|---|
| `Horror_movie_creatur_#1` | a criatura: "wet guttural clicking, distorted inhuman breathing and a twisted low moan" | 4,0 s | MP3 estéreo 48 kHz, ~195 kbps | -15,6 / -0,4 dB | nenhum |
| `Horror_movie_creatur_#2` | idem | 4,0 s | idem | **-39,0 / -24,3 dB** | 0,77 s no fim |
| `Horror_movie_creatur_#3` | idem | 4,0 s | idem | -29,2 / -9,4 dB | 0,32 s no fim |
| `Horror_movie_creatur_#4` | idem | 4,0 s | idem | -21,2 / -5,2 dB | 0,46 s no começo, 0,34 s no fim |
| `Inhuman_creature_shr_#4` | o grito: "shriek layered with cracking bones" | 3,0 s | idem | -25,6 / -9,0 dB | 0,44 s e 0,68 s |
| `Monster_slamming_int_#4` | o golpe na porta de aço | 3,0 s | idem | -32,2 / -8,9 dB | trechos de 0,3 s |
| `Metal_filing_cabinet_#3` e `#4` | o arquivo de aço e as cadeiras caindo no concreto | 3,0 s cada | idem | (#3) -22,4 / -0,1 dB | (#3) 0,48 s no fim |
| `Old_heavy_wooden_doo_#3` | a porta de madeira rangendo | 5,0 s | idem | -46,0 / -18,6 dB | 0,75 s e 1,33 s |
| `Panicked_heavy_breat_#1` a `#4` | a respiração e os passos correndo no concreto | 5,0 s cada | idem | (#1) -35,8 / -12,2 dB | nenhum |
| `ElevenLabs_..._Leonardo - Deep & Resonant_..._v4` (2) | a narração do trailer (voz) | 24,3 e 24,8 s | MP3 mono 44,1 kHz | — | — |
| `GHOSTEMANE - BONESAW (OFFICIAL VIDEO).mp3` | **a música do trailer, de terceiros** (2,9 MB) | — | — | — | — |

Ou seja, para a criatura: **4 tomadas de voz e 1 grito**, com 23 dB de diferença de nível entre a mais alta e a mais baixa.

### 5.2 As regras e a licença (FATO)

- **A lição** `docs/aprendizados/o-som-organico-nao-sai-do-codigo.md`:9-25 (FORTE, 22/10/2026): o som por código serve para o que já é
  ruído (o vento, o ronco, a rajada, o vidro, o baque); **a voz da criatura, o rangido, a respiração e os passos** saem falsos por código e
  vêm do gerador de efeitos do ElevenLabs ou de gravação livre. Medido no Trailer 2: os rangidos por código foram "horríveis".
- Antes da lição, a demo de 19/10/2026 teve um rosnado e um grito **por código, com o eco do túnel** por convolução
  (`lab/video/demo.py`:191-215; `docs/video/demo-alpha-1-0.md`:65): é vídeo, fora do jogo, e a lição de 22/10 vale por cima.
- **A lore** (só leitura): a criatura "produz um som bizarro, um som de uma criatura mesmo de filme de terror"
  (`docs/lore/02-o-virus-noturno.md`:40); elas "se enterram, ficam escondidas em estruturas e só saem de noite" (:30).
- **A licença:** os efeitos saíram do plano **gratuito** do ElevenLabs (a memória `narracao-pelo-elevenlabs`, 18/10/2026: "não tem licença
  comercial e pede o crédito elevenlabs.io"). A central de ajuda, conferida em 19/11/2026: "The free plan does not include a commercial
  license and cannot be used for any commercial purpose" (https://elevenlabs.io/docs/help-center/legal/can-i-publish-the-content-i-generate-on-the-platform).
  Os termos dos efeitos sonoros (https://elevenlabs.io/sound-effects-terms, lidos em 19/11/2026): o efeito pode ir num jogo **só se o plano
  permitir uso comercial**, combinado com outro material, e **é proibido distribuí-lo como arquivo de áudio isolado ou como biblioteca de
  sons**. Um mod leva os `.ogg` soltos dentro do `.jar`: é zona cinzenta, e decisão do dono.
- **A música do Ghostemane** é obra de terceiros: nunca entra no mod.

### 5.3 O que o jogo pede para um som de criatura (FATO técnico)

- **Mono:** "o jogo pede OGG Vorbis MONO (som posicional)" (`lab/gera_sons.py`:8). Os efeitos do zip são estéreo de 48 kHz: precisam virar
  mono e OGG.
- **Categoria:** um `Monster` toca em **Hostis** (`SoundSource.HOSTILE`; MC `Monster.java`:36-38), com o ferimento e a morte genéricos de
  hostil por padrão (:70-77).
- **Frequência da voz:** o mob tenta o som ambiente com intervalo-base de 80 tiques e chance que cresce a cada tique (MC `Mob.java`:232-251).
- **Alcance:** o evento "variável" ouve-se a 16 blocos × volume; o "fixo" tem o alcance que se escolher (MC `SoundEvent.java`:20, 29-35).

## 6. Eco e reverberação hoje (FATO: nada)

- O Minecraft 1.20.1 **não usa o EFX** do OpenAL: 0 ocorrências de `EXTEfx`, `ALC_EXT_EFX` e `AL_REVERB` no jogo e no Fabric API (pelo
  `lab/fonte_mc.py --busca`). Só há a atenuação linear e o HRTF (seção 4).
- Nenhum mixin nosso toca no som (seção 4).
- O pack tem só os 6 mods próprios e o Fabric API como dependência (`docs/curseforge/00-curseforge.md`:22; `lab/monta_modpack.py`:4, 30);
  o catálogo de mods de terceiros está vazio (`docs/modpack/00-catalogo.md`:17-23).
- **O que existe de "dentro e fora" no som:** só a rajada abafada a 40% debaixo de teto (`Ceu.java`:178). O cliente já calcula o que um
  sistema de eco precisaria: se a câmera vê o céu (`Ceu.java`:93, `canSeeSky`) e, debaixo de teto, a distância até o céu aberto mais perto
  em 16 direções até 24 blocos (`Ceu.distanciaAteOCeu`, :136-150; a cada 10 tiques).
- O mais perto de "som de interior" é o som de caverna do jogo no escuro total (seção 1.3).
- O eco que existe está no **vídeo**: a convolução do túnel do `lab/video/demo.py`:209-215 (resposta de impulso sintética de 2,2 s,
  decaimento de 0,45 s), feita fora do jogo.

### 6.1 Uma referência de fora, para o plano (FATO da web, 19/11/2026)

O **Sound Physics Remastered** (https://modrinth.com/mod/sound-physics-remastered; código em https://github.com/henkelmax/sound-physics-remastered)
faz atenuação, reverberação e absorção pelos blocos; tem versões Fabric 1.20.1 (de 1.1.1 a 1.5.1 no Modrinth; a 1.4.2 corrigiu a
atenuação do eco e pôs a opção da distância dele); licença **GPL-3.0-only**; sem dependência obrigatória. **A refletividade de cada bloco é escolhida pelo SoundType** (o `ReflectivityConfig.java` do ramo 1.20.1:
STONE 1,5, COPPER 1,25, NETHERRACK 1,1, GLASS 0,75, WOOD 0,4, GRASS 0,3, SAND 0,2, SNOW 0,15, WOOL 0,1; o resto, o padrão 0,5); a conta
padrão traça 32 raios com 4 rebatidas por som (o `SoundPhysicsConfig.java` do ramo 1.20.1). Ou seja: o SoundType errado de hoje também
erraria o eco.

## 7. Riscos e armadilhas

1. **Licença do ElevenLabs:** plano gratuito sem uso comercial; os termos proíbem o efeito como arquivo isolado; o `.jar` do mod tem os
   arquivos soltos. Vale para a criatura e para qualquer passo ou rangido que venha de lá.
2. **A música do Ghostemane** está no mesmo zip dos efeitos: o risco é ela entrar por engano num lote de conversão.
3. **Desligar o som da ferramenta quebra um teste:** o `BlocosDaDecoracaoTest.java`:52-53 amarra `madeira()` à tag do machado; separar o
   som da ferramenta pede mudar o teste, e mudar a ferramenta muda o que o jogador precisa para quebrar 282 móveis.
4. **O veículo é um bloco só:** o `PARTE_DO_CARRO` não sabe se é vidro, pneu, asa ou teto, e o `getSoundType` do 1.20.1 só recebe o estado.
5. **Os passos não saem do código:** a lição de 22/10 põe "os passos" entre os sons que pedem gravação ou o ElevenLabs
   (`o-som-organico-nao-sai-do-codigo.md`:6, 23); os passos dos materiais novos (papel, plástico, borracha, a carne da criatura) caem
   nela. O vento, as rajadas e os estalos podem continuar por código.
6. **Os efeitos do trailer não estão prontos para o jogo:** estéreo, 48 kHz, 23 dB de diferença de nível, silêncios nas pontas, e só 4
   tomadas para "nunca a mesma criatura duas vezes".
7. **A estimativa de material (seção 2.3) é de volume:** serve para dimensionar; a lista final precisa da conferência (por fotos ou pelo
   dono).
8. **Um eco por raios custa CPU por som** (o Sound Physics traça 32 × 4 raios por som): na metrópole, com chuva, passos e criaturas, medir.
9. **O vento de hoje toca dentro de casa no volume cheio:** com eco, o laço sem posição também precisaria de regra própria.

## 8. As alavancas que o código de hoje oferece (PROPOSTA do agente)

1. **Um material explícito**, separado da ferramenta. Na decoração, o gerador pode calcular o material de cada móvel e de cada variante
   pelas caixas (o método da 2.3) e escrever uma lista de dados; as exceções vão para o dono. Nas ruínas, os auxiliares viram materiais
   (`plastico()` deixa de soar WOOD). Um lugar só troca 282 móveis: o laço do `BlocosDaDecoracao.java`:37-40.
2. **Primeiro os SoundTypes prontos** (louça → DECORATED_POT, metal pesado → NETHERITE_BLOCK, metal leve → COPPER ou CHAIN, tecido → WOOL,
   vidro → GLASS, pedra variada → DEEPSLATE ou TUFF); **depois os próprios** (plástico, papel, borracha, a carne da criatura), com o
   construtor público.
3. **O som por estado** (`getSoundType(BlockState)`): o tapume de zinco, a escada de madeira, o fardo, a tampa de bueiro, as 63 variantes
   de material, o estado `quebrado` com cacos.
4. **As camadas do chão soando:** pôr a papelada, os cacos, as garrafas quebradas e o lixo na tag `minecraft:combination_step_sound_blocks`
   (só dados, sem código), depois de o som delas estar certo.
5. **O vento que não repete:** várias camadas longas e diferentes, rajadas soltas em intervalos sorteados também fora das tempestades,
   variando com o bioma, a hora e o clima, e o volume caindo dentro de casa pelo `aoArLivre` e pelo `distanciaAteOCeu` que o `Ceu` já tem;
   o vento é ruído, então o `gera_sons.py` pode continuar fazendo.
6. **O eco:** o Sound Physics Remastered no pack (um mod de terceiros: decisão do dono), ou o nosso pelo EFX do LWJGL num mixin do áudio,
   ou variantes "com eco" já mixadas para os sons que importam (passos e criatura), escolhidas pelo teste de dentro e fora.
7. **A criatura:** a voz em Hostis, mono, normalizada, com muitas tomadas e o tom e o filtro sorteados por criatura; sons próprios para
   atordoada, queimando e no sol; os passos próprios pelo `playStepSound`.
8. **O abrir e fechar por material:** hoje todo guardado soa barril; com o loot nos móveis e nos veículos (o pedido 2), o número de
   recipientes cresce, e a porta do carro, o zíper da mala e a geladeira pedem sons próprios (orgânicos: gravação ou ElevenLabs).

## 9. Perguntas ao dono

1. O plano do ElevenLabs hoje é o gratuito? Os sons da criatura vão no mod publicado na CurseForge: dá para assinar um plano pago, ou os
   sons vêm de gravação livre?
2. Um mod de terceiros para o eco (o Sound Physics Remastered, GPL-3.0) pode entrar no pack, ou o eco tem de ser nosso?
3. A música do jogo (a do Minecraft, que toca a cada 10 a 20 min) fica, some à noite ou dá lugar a uma nossa?
4. O som de caverna do jogo, que toca nos interiores escuros, fica?
5. O material de cada móvel pode sair do gerador (a conta pelas caixas), com o dono vendo só a lista das dúvidas?
6. Pisar na papelada, nos cacos e no lixo deve fazer barulho?

## Fontes

- Código do projeto: `mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds.json`; `mods/atmosfera/src/main/java/com/devilsden/atmosfera/SonsAtmosfera.java`,
  `BiomasAtmosfera.java`, `chuva/ChuvaAcida.java`; `mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/Ceu.java`,
  `DevilsDenAtmosferaClient.java`; `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/*.json` e `noise_settings/ermo.json`;
  os `Blocos*.java` de `mods/ruinas`, `mods/carros`, `mods/decoracao` e `mods/terra`; `mods/decoracao/src/main/java/com/devilsden/decoracao/Mobilia.java`,
  `bloco/GuardadoBlockEntity.java`, `bloco/BlocoMovel.java`; `mods/decoracao/src/test/java/com/devilsden/decoracao/BlocosDaDecoracaoTest.java`;
  `mods/carros/src/main/java/com/devilsden/carros/bloco/ParteDoCarro.java`; `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Obras3R.java`,
  `bloco/VidroQuebravel.java`; `mods/terra/src/main/java/com/devilsden/terra/vulcao/Erupcao.java`, `BombaDeLava.java`, `mixin/SemMobsComunsMixin.java`.
- Geradores: `lab/gera_sons.py`, `lab/gera_decoracao.py`, `lab/gera_texturas_decoracao.py`, `lab/decoracao3_*.py`, `lab/r4_cidade.py`,
  `lab/r4_obras.py`, `lab/gera_carros.py`, `lab/video/demo.py`, `lab/monta_modpack.py`.
- Documentos: `docs/design/03-alpha-jogavel.md`, `docs/arquitetura/07-a-atmosfera.md`, `docs/arquitetura/14-a-decoracao.md`,
  `docs/arquitetura/19-o-vidro.md`, `docs/aprendizados/o-som-organico-nao-sai-do-codigo.md`, `docs/video/trailer-03-fora-das-cidades.md`,
  `docs/video/demo-alpha-1-0.md`, `docs/lore/02-o-virus-noturno.md`, `docs/curseforge/00-curseforge.md`, `docs/modpack/00-catalogo.md`;
  a memória `narracao-pelo-elevenlabs.md`.
- Minecraft 1.20.1 (pelo `lab/fonte_mc.py`): `SoundType`, `Block`, `BlockBehaviour`, `Entity`, `Player`, `Zombie`, `Monster`, `Mob`,
  `SoundEvent`, `BiomeAmbientSoundsHandler`, `Minecraft`, `Musics`, `LevelEvent`, `LevelRenderer`, `VanillaBlockTagsProvider`,
  `com/mojang/blaze3d/audio/Channel` e `Library`.
- Web (19/11/2026): https://modrinth.com/mod/sound-physics-remastered ·
  https://modrinth.com/mod/sound-physics-remastered/version/fabric-1.20.1-1.4.2 · https://github.com/henkelmax/sound-physics-remastered ·
  https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/ReflectivityConfig.java ·
  https://raw.githubusercontent.com/henkelmax/sound-physics-remastered/1.20.1/common/src/main/java/com/sonicether/soundphysics/config/SoundPhysicsConfig.java ·
  https://elevenlabs.io/docs/help-center/legal/can-i-publish-the-content-i-generate-on-the-platform · https://elevenlabs.io/sound-effects-terms

Vizinhos: [[../../03-alpha-jogavel]] · [[../../../arquitetura/07-a-atmosfera]] · [[../../../arquitetura/14-a-decoracao]] · [[../../../aprendizados/o-som-organico-nao-sai-do-codigo]]
