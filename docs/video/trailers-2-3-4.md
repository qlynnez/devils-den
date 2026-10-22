---
title: Trailers 2, 3 e 4 — o plano (o pedido, a análise, o inventário do jogo e a receita de produção)
atualizado: 20/10/2026
cobre: o plano dos três próximos trailers do Devils Den antes da grande atualização (o Trailer 2 com as decorações e a cidade por dentro, de dia; o Trailer 3 com as estruturas fora das cidades, de noite; o Trailer 4 com os biomas e as catástrofes), o que existe no jogo para cada um, as dúvidas do dono e o custo
---

# Trailers 2, 3 e 4 — o plano

> **Estado em 20/10/2026: ROTEIROS ESCRITOS, com as seis decisões do dono aplicadas (a seção 5); a produção espera o plano
> Max 20x.** Os roteiros: [[trailer-02-decoracoes]],
> [[trailer-03-fora-das-cidades]] e [[trailer-04-biomas]]. Nada foi aberto no Blender. O áudio (a trilha, a narração do ElevenLabs)
> fica para uma conversa de pós-produção, quando a produção for disparada.
> **22/10/2026:** o Trailer 2 foi renderizado e ganhou a pós; o roteiro do Trailer 3 foi reescrito com o pedido novo do dono
> (a criatura do vírus noturno, a fogueira, a fuga; [[trailer-03-fora-das-cidades]]).

## 1. O pedido (o dono, 20/10/2026)

Antes de uma atualização massiva do mod (mais de 150 decorações, estruturas novas e melhorias na geração do mundo, a ser feita com
o plano Max 20x), mostrar em vídeo o que o jogo já tem hoje, em três trailers. O Trailer 1 é a referência de formato e de qualidade.
Desta vez o trabalho é de roteirista: os roteiros por escrito, com o jogo de câmera e a apresentação de cada trailer, guardados como
receita para quando a produção começar.

- **Trailer 2, as decorações e a exploração urbana:** os arredores da cidade em detalhe, as decorações, os props e a interação do
  personagem com eles. Entrar nas estruturas ainda não mostradas (mercados, comércios, escolas, hospitais...). Animar props no
  Blender para dar imersão: o personagem abrindo uma caçamba, uma garrafa rolando na rua, lixo voando, a porta do carro abrindo, o
  porta-malas abrindo. Objetivo: bater o recorde de visualizações do Trailer 1. De dia, para as decorações aparecerem.
- **Trailer 3, as estruturas fora das cidades:** as que não apareceram no Trailer 1 (armazém, mercado de fora, aeroporto, base
  militar, prisão, metrô e as demais), por dentro. De noite: a visão noturna, a lanterna e o terror.
- **Trailer 4, os biomas:** todos, em detalhe, com as mecânicas (as tempestades de areia e de poeira, os raios, o vulcão, o
  terremoto), o mais visual possível. As catástrofes ficam reservadas para este trailer.
- **Para os três:** o mesmo realismo do Trailer 1 (o shader com a luz e a refração realistas), as animações de interação sempre que
  fizer sentido, e a hora do dia como parte da composição.

## 2. A análise

- **Os nomes**: "DEVILS DEN · TRAILER 2 | Alpha 1.0", e assim o 3 e o 4 ([[02-nomes-e-legendas]]). Os três mostram o que existe
  hoje, antes da atualização. O subtítulo inclinado do letreiro diz o tema: Decorações, Fora das cidades, Biomas.
- **A divisão por hora do dia** dá a cada trailer uma cara própria e um crescendo: o 2 é claro e curioso (o dia, o detalhe), o 3 é
  escuro e tenso (a noite, a lanterna), o 4 é épico (o ciclo de um dia inteiro, com as catástrofes no fim).
- **O que já foi mostrado** (o Trailer 1 e as três demonstrações) não volta, salvo de passagem: os biomas de longe, a metrópole com o
  avião, o engarrafamento, a caçamba, a metalúrgica, o bloqueio militar, o metrô, os pontos de ônibus, o mercado, a lanchonete, o
  restaurante, a casa, a recepção e os quartos do hospital e a capela.
- **⚠ O "nada inventado" e as animações.** No jogo de hoje, os props são poses fixas: a porta do carro aberta é uma ficha, não um
  movimento. Só a vidraça reage ao golpe (5 estágios de trinca) e o móvel com gaveta abre como um baú. A animação de verdade (o
  M4b) está adiada pelo dono para o fim ([[ordem-depois-do-m4a2]]). Animar a porta, o porta-malas, a tampa, a garrafa e o lixo no
  Blender mostra algo que o jogo ainda não faz. Os roteiros marcam cada animação como **do jogo** ou **cinematográfica**, e o
  dono decidiu: um aviso no começo de cada trailer diz que as animações são cinematográficas (a seção 5).
- **A mão em primeira pessoa.** No Trailer 1 o personagem não aparece. Abrir uma caçamba pede uma mão: o dono decidiu um braço em
  blocos do jogo, com a roupa militar, como se o personagem fosse um soldado (arte nossa, sem copiar a pele da Mojang,
  [[arte-texturas-e-modelos]]), preso à câmera nos planos de interação e segurando a lanterna no Trailer 3.
- **As regras do dono que valem nas cenas**: nenhum mob ([[sem-mobs-comuns]]): o terror do Trailer 3 é só sugerido (som, sombra,
  coisa que balança com o vento); nenhuma água comum; nenhuma letra nas texturas (só números e STOP); nada aceso nas estruturas: de
  noite, a única luz é a do personagem; o avião caído só com o queimado, sem fogo ([[sem-fogo-nem-lava]]).
- **O realismo do Trailer 1**: o mundo do jogo levado bloco a bloco para o Blender, o EEVEE, a neblina em caixa, o vidro por
  transparência, o volume longe em miniatura ([[01-como-fazemos-um-video]]). O que pesa em cada trailer está no custo, abaixo.
- **O formato**: vertical 1080 x 1920, 24 quadros/s, 50 a 60 s (o Trailer 1 teve 39,8 s). O gancho nos primeiros 3 s decide se a
  pessoa fica: cada roteiro abre com um plano de impacto. Os cortes caem na batida quando a música for escolhida; os roteiros já
  marcam as viradas em segundos.

## 3. O inventário do jogo (levantado em 20/10/2026)

Levantado por um agente de leitura nos documentos e na memória, no código do main (o ae607b95). EXISTE é o que está no código e no
mundo gerado.

| o quê | onde e quanto | por dentro | trailer | fonte |
|---|---|---|---|---|
| os ambientes da cidade ainda não mostrados: farmácia, escola, banco (o cofre aberto), loja de roupa e shopping (os manequins, a escada rolante parada), bar (a cena rara da "última rodada"), lavanderia, cabeleireiro, oficina, escritório e diretoria, feira, igreja inteira, mercado saqueado | nas cidades e soltos nas ruínas | sim (154 móveis) | 2 | `docs/arquitetura/14-a-decoracao.md` |
| a rua: hidrante, orelhão, painel de anúncio, mapa do metrô; a caçamba e as lixeiras; garrafas, latas, jornais, sacolas | em toda cidade | — | 2 | idem; `lab/gera_coleta.py`, `lab/gera_decoracao.py` |
| a vidraça que trinca em 5 estágios a cada golpe | prédios | — | 2 | `/dd vidro golpe mira` |
| os carros com a porta e o porta-malas como partes do modelo | rodovias e ruas | não (sem interior) | 2 | `mods/carros/.../models/carro/` |
| o posto de estrada (8 arranjos: loja e oficina) | metade das entradas de cidade, e mais pela rodovia | sim | 3 | `docs/arquitetura/08-cidades-e-estradas.md` |
| a ruína solta com um estabelecimento sozinho (o mercado, a delegacia, a igreja, o galpão...) | 45% das células de 640 blocos | sim | 3 | idem |
| a ferrovia: armazéns com cais, contêineres, trens (a metade descarrilada), a cancela, a estação | 31% das metrópoles | estação e escritório | 3 | `docs/arquitetura/10-a-ferrovia.md` |
| o aeroporto (o saguão, a esteira, a revista, o hangar, a torre) e a pista de terra com teco-tecos | 20% das metrópoles; 1 em 20 cidades sem aeroporto | ⚠ o saguão não foi achado pela câmera em 18/10 | 3 | `docs/arquitetura/12-os-aeroportos.md` |
| o avião caído no ermo (só o queimado) | ~1 por 170 km² | não | 3 | `docs/arquitetura/13-os-avioes.md` |
| a base militar (posto, batalhão ou base aérea): alojamento, paiol com o armário de armas aberto, garagem, torre | 14% das metrópoles | sim | 3 | `docs/arquitetura/16-as-bases-militares.md` |
| o presídio: celas, refeitório | ~38% das metrópoles, na franja | sim | 3 | `docs/arquitetura/08-cidades-e-estradas.md` |
| o distrito industrial: metalúrgica, química, silos, subestação; sala de controle, refeitório, tornos | 34% das metrópoles | sim | 3 | `docs/arquitetura/15-a-industria.md` |
| a mineradora (a cava grande), o aterro sanitário, as linhas de alta tensão | ~31%, ~31% e quase toda rodovia | não | 3 | `docs/arquitetura/20-a-mineradora.md`, `17-o-lixo-e-o-aterro.md`, `18-a-energia.md` |
| o metrô (já nas demonstrações, nunca num trailer) | 38% das metrópoles | plataforma | 3 | `docs/arquitetura/11-o-metro.md` |
| os 5 biomas: Leito Seco (41,6% do mapa), Deserto Queimado (20,2%), Ermo de Pedra (18,8%), Floresta Morta (14,3%), Terras Vulcânicas (5,1%, o vulcão de ~100 blocos) | — | — | 4 | `docs/arquitetura/06-o-chao-do-mundo.md` |
| os eventos: a neblina da manhã, a chuva ácida (Floresta e Leito), a tempestade de areia (Deserto, visão 9), a tempestade de poeira (Ermo, visão 18), os raios secos, o terremoto (a câmera treme, cai o bloco sem apoio), a grande erupção (as cinzas, as crateras de lava novas, a lava passageira) | onde diz | — | 4 | `docs/arquitetura/07-a-atmosfera.md` |
| os líquidos: a água contaminada (oliva), a radioativa (verde, brilha), o magma radioativo (roxo) | Floresta, Ermo, Vulcânicas | — | 4 | idem |

Não existe um mercado de beira de estrada próprio: o "mercado de fora" do pedido é o mercado solto nas ruínas ou a loja do posto.
Plano, e fica fora dos trailers: fazendas, zonas de radiação, estações do ano, flora mutante, monstros noturnos (o Fear The
Reaper), os setores grandes do hospital.

**Para filmar** (os comandos em `docs/arquitetura/05-ferramentas-de-teste.md`; todos pedem o mod dev, que a instância do vídeo
leva): `/dd decoracao ir AMBIENTE INDICE [MOVEL]` e `/dd decoracao cena ...` (os interiores e as cenas raras); `/dd ir_carro`,
`/dd coleta ir`, `/dd vidro golpe mira` (os props); `/dd ir_predio`, `/dd ir_povoado` e os `/dd <estrutura> ir` (as estruturas
de fora); `/dd ir_bioma` e `/dd ir_vulcao` (os biomas); `/clima evento TIPO` e `/clima raio` (os eventos); `time set` e as
gamerules do ciclo (a hora parada).

## 4. A receita de produção (comum aos três)

1. **O documento da peça**: o roteiro de cada trailer já é o começo dele; ganha a análise final, o levantamento e o registro quando
   a produção for disparada.
2. **A cópia fixa do jogo**: o commit estável que a sessão do modpack indicar (hoje o ae607b95, [[trailer-2-material]]), num mundo
   NOVO, na instância do vídeo ([[instancia-do-jogo-separada]]).
3. **A rodada de locação**: cada plano do roteiro vira uma linha de roteiro do jogo (os comandos acima), com a foto e a posição da
   câmera. O mapa visto de cima do importador acha os lugares antes.
4. **O mundo no Blender** pelo importador, por área. Novo em relação ao Trailer 1: **os props animados saem como objetos
   separados** (a porta e o porta-malas pelos grupos do modelo, a tampa da caçamba pelo elemento dela, a garrafa e os papéis como
   peças soltas). É uma ferramenta a fazer no `lab/video/`.
5. **As cenas, a luz e a câmera**, uma por locação, como no Trailer 1; a mão em primeira pessoa, se o dono aprovar.
6. **UM quadro final de cada cena** no tamanho e nas amostras finais antes de prometer a hora do render ([[estimar-custo-antes]]).
7. **O render** na fila retomável, desacoplado; **a pós**: sem VHS (ele esconde as decorações), o glitch intermitente de uma
   câmera velha com defeito, o aviso das animações no começo, os títulos e o letreiro do Trailer 1; **o som** na conversa de
   pós-produção.

**O custo estimado** (pela medida do Trailer 1: ~2,3 M tokens e ~12 h de render para 39,8 s, com o importador por fazer):

| trailer | tokens | render | o que pesa |
|---|---|---|---|
| 2, as decorações (~50 s, de dia) | 2 a 3 M | 10 a 14 h | as animações dos props e a mão; os planos de detalhe com o desfoque |
| 3, fora das cidades (~55 s, de noite) | 2 a 3 M | 8 a 14 h | muitas locações (8 estruturas); a lanterna com a poeira no feixe |
| 4, os biomas (~60 s, um dia inteiro) | 3 a 4 M | 20 a 40 h | os volumes das tempestades e da erupção (a introdução do Trailer 1, com volumes, custou ~104 s por quadro) |

No plano Pro, um trailer inteiro não cabe numa cota: a produção espera o Max 20x voltar (a decisão do dono).

## 5. As decisões do dono (20/10/2026)

1. **A mão**: um braço em blocos do próprio jogo, com a roupa militar na pele do personagem, como se fosse um soldado (arte nossa).
2. **A logo e as letras**: as nossas, as mesmas em todos os trailers: a fonte em pixel do Trailer 1 e o símbolo do Devils Den (a
   caveira na frente do símbolo nuclear). Nada da logo oficial do Minecraft ([[02-nomes-e-legendas]]).
3. **O saguão do aeroporto**: se confere ao importar a área do jogo para o Blender. Se não existir (uma falha de quem fez o
   conteúdo), o aeroporto é filmado por fora, com os aviões e os detalhes em volta, e o personagem pode subir na torre de controle.
4. **Sem VHS** nos três: ele esconde o detalhe das decorações. No lugar, um glitch intermitente, de câmera velha com defeito, só na
   pós (não muda nada no Blender).
5. **O aviso** no começo de cada trailer: as animações são cinematográficas. "Extremamente importante" (o dono). Ele vai por cima
   do gancho, em letra pequena no alto, na nossa fonte, para não roubar os primeiros segundos; e vai também na legenda.
6. **A produção espera o plano Max 20x**: a cota semanal do Pro (~4 M tokens) não aguenta um trailer. Até lá, só a parte criativa e
   a redação.

Vizinhos: [[00-videos]] · [[01-como-fazemos-um-video]] · [[reel-01-devils-den]] · [[demo-alpha-1-0]]   Origem: [[lancamentos-e-trailers]] · [[trailer-2-material]]
