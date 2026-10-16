# Militares: as bases, os veículos e os bloqueios das rodovias (o plano, 15/10/2026)

atualizado: 16/10/2026

**O pedido do dono** (08/10/2026): "Bases militares e os veículos associados: jeeps, helicópteros, aviões militares e caminhões
militares. Essas aparições de bloqueios militares devem ser bem menos frequentes que as da polícia nas cidades e as vamos incluir nas
rodovias em pontos específicos." (15/10/2026: "as plantas industriais e os bloqueios militares".) O roteiro do capítulo chama a etapa de
M4A4. Tudo o mais aqui é **proposta do agente**. Caminhos: `R/` `mods/ruinas/src/main/java/com/devilsden/ruinas/`, `C/`
`mods/carros/src/main/java/com/devilsden/carros/`, `D/` `mods/dev/src/main/java/com/devilsden/dev/`.

Depende do M4A3 (o `Bloqueios.java` e o `NoBloqueio.java` ganham a variante militar). Os modelos dos veículos (a trilha B do [[LEIA]])
podem ser adiantados durante o M4A3.

**Situação (15/10/2026): os VEÍCULOS feitos** (a trilha B; [[../../../arquitetura/09-os-carros]], "Os veículos militares"). O que
mudou em relação ao plano abaixo, na execução:
- o **blindado leve** entrou (o BLINDADO, o 6x6 de transporte de tropa com a torre como acessório: o "se couber" da tarefa); o
  caminhão-tanque militar ficou de fora;
- o **helicóptero** coube numa peça só (o rotor de 14 m: o canto mais longe a 141 px, abaixo dos 160 da régua), sem precisar das duas
  seções; o rotor e a cauda são acessórios (inteiro, torto ou sem; inteira ou partida);
- o helicóptero e o caça têm a colisão nas caixas explícitas, mas com a **origem no chão** e a Postura assentando (não são seções de
  avião): `TipoDeCarro.deCaixas`;
- a **camuflagem** é a pintura 2 em variantes (duas manchas e a lisa), tirada de um ruído no espaço do veículo
  (`lab/veiculos/_militar.py`), não um material novo do `gera_carros.py`; o **número pintado** é um acessório (dois ou três por tipo);
- a API é a `Militares` (`montar`, `colocar`, `colocarInteiro`, `transporte`), e não o `NaBase.java` do plano: a base da etapa
  seguinte chama o `montar` com a semente dela (a família de cor e a camuflagem saem dela) e o `colocar` no gancho de cada chunk;
- a vitrine é a `/dd militar vitrine` com o `/dd militar ir` (o roteiro `mods/dev/roteiros/m4a4-militares.txt`, só a vitrine).
Falta: o loot militar e as fotos no jogo.

**Situação (16/10/2026): as BASES e os BLOQUEIOS feitos na conta** (a 1ª rodada; [[../../../arquitetura/16-as-bases-militares]]). O que
mudou em relação ao plano abaixo, na execução:
- o sítio no molde dos distritos industriais (`ruinas/militar/`, não `povoado/` e `estrada/`), lendo também os distritos; os portes
  como no plano, mas a pista da base aérea é curta (dentro do núcleo, ~170 blocos), e a cerca é sempre a dupla de alambrado com a
  concertina (o muro ficou de fora);
- os bloqueios das entradas em 42% das pontas (não 6%): com as recusas (a ponte, o corte, o destruído, os postos), foi o que deu a
  meta de ~1 para cada 8 da polícia (medido: 1 para 8,7);
- o bloco novo é só os sacos de areia (o ouriço ficou de fora); a concertina, o holofote e a barreira são os da polícia;
- os veículos pelo `NaBase` do Carros (não um `NaBase` com o `Estacionar`), a reserva da Frota pelo `BasesDoMundo.reservas`;
- o dev: `/dd base` e `/dd bloqueio_militar` (não o filtro no `/dd bloqueio`); o roteiro `militares-bases.txt`.

## 1. O que entra no mundo

### 1.1 A base militar (um sítio fora da metrópole)

- **Quem tem:** ~15% das metrópoles (~18 por mundo de teste), pelo dado da ficha da metrópole com o sal próprio (canal 1750). Três
  portes, sorteados (canal 1751): o **posto** (50%), o **batalhão** (35%) e a **base aérea** (15%, só nas metrópoles de raio 465 ou
  mais, as que têm metrô).
- **Onde (o sítio):** como a pista de terra (`R/povoado/Pistas.java`): fora da cidade, a uma folga sorteada da borda, num dos 16 rumos,
  longe dos vulcões, das outras cidades, das rodovias, dos trilhos, das ruínas, dos aeroportos e das pistas de terra (lê os sítios
  deles; eles não leem o da base), com o chão cru plano o bastante e a **estrada de acesso** (a trilha das pistas, mas de asfalto) da
  portaria até a rodovia mais perto.
- **O que tem** (o núcleo aplainado em H; o chão volta ao natural na MISTURA):

  | parte | posto (~64 x 64) | batalhão (~128 x 96) | base aérea (+ a pista) |
  |---|---|---|---|
  | a cerca: alambrado com concertina (posto) ou muro (os outros) | x | x | x |
  | a portaria: a guarita, a cancela (o bloco de hoje), os sacos de areia, o mastro | x | x | x |
  | os alojamentos (QUARTEL: 2 andares em fila, os beliches na decoração) | 1-2 | 2-4 | 3-5 |
  | o refeitório e a administração (um prédio de 2 andares) | | x | x |
  | o paiol (o bunker de concreto meio enterrado, a porta de aço; os guardados "militar") | x | x | x |
  | a garagem e a oficina (o galpão de hoje, `Tipo.GALPAO`) e o pátio das viaturas | pátio | x | x |
  | a torre de vigia (a estrutura de viga, a cabine) | 1 | 2 | 2-3 |
  | o heliponto no chão (o desenho do heliponto do hospital: a borda amarela e o H branco que já existem) | | 1-2 | 2-3 |
  | os tanques de combustível (o `Tipo.TANQUES` do aeroporto) | | x | x |
  | a pista de asfalto (de 400 a 560) e 1-2 hangares (o `Tipo.HANGAR` do aeroporto) | | | x |
  | as casamatas de sacos de areia e as trincheiras rasas nos cantos | x | x | x |

- **As cenas** (cada base sorteia as suas): as viaturas em fila no pátio (umas sem roda, uma capotada), o helicóptero no heliponto (inteiro,
  tombado de lado com o rotor quebrado, ou só a fuselagem), o caça ou o transporte no hangar e no pátio da base aérea, o caminhão com a lona
  rasgada na portaria. **O estrago:** o alambrado rasgado, a torre de vigia caída, um alojamento bombardeado (as explosões da planta, como
  as da vila).

### 1.2 Os veículos militares

| veículo | como | o tamanho |
|---|---|---|
| **JIPE** | o tipo novo (`lab/veiculos/jipe.py`): a capota de lona (ou aberta), o estepe atrás, o para-brisa que dobra | ~4 x 1,9 m |
| **CAMINHAO_MILITAR** | o tipo novo, 6 x 6 com a carroceria de lona (`lab/veiculos/caminhao_militar.py`, sobre o `_caminhao.py`) | ~8 x 2,5 m |
| **HELICOPTERO** | o tipo novo, uma peça só (o utilitário médio): a fuselagem, o rotor de 4 pás e o de cauda como acessórios (inteiro, torto ou sem) e as caixas explícitas (como as seções de avião); cabe na régua dos 10 m da origem (o rotor de ~16 m de diâmetro, o comprimento de ~17 m). Se não couber, duas seções pela `FamiliaDeAviao` | ~17 x 16 m |
| **CACA** (o avião militar de combate) | o tipo novo, uma peça só (~15 m de comprimento, ~10 m de envergadura: cabe nos 10 m) | ~15 x 10 m |
| **o TRANSPORTE** (o avião militar de carga) | a família turboélice de hoje (as seções `AVIAO_TR_*`, a asa alta) com a pintura militar: nenhum modelo novo, a montagem de hoje (`Montagem`, `FamiliaDeAviao`) | a do turboélice |

- **A pintura militar** (`Pinturas.militar`): o verde-oliva, o areia e o cinza-azulado (as aeronaves), desbotados; a CAMUFLAGEM de 2 a 3 tons
  em manchas (a textura por código, no `lab/gera_carros.py`); o número pintado (a cauda, o para-choque) pode; **nenhuma estrela, nenhuma
  insígnia, nenhuma palavra** (a regra dos logos).
- **A categoria nova** `TipoDeCarro.Categoria.MILITAR` (no fim do enum): fora da rua (`daRua()` é por ordinal até BICICLETA), então a tabela
  da Mistura não muda e nenhum jipe aparece no trânsito comum. Os militares só aparecem onde a base, o bloqueio e (no corte) a queda os põem.

### 1.3 Os bloqueios militares (nas rodovias, "em pontos específicos")

- **Os pontos específicos:** (1) **na entrada das metrópoles**: na rodovia que chega, de 80 a 220 blocos antes da borda (depois do posto
  de gasolina da entrada), em 6% das pontas que chegam numa metrópole; (2) **no acesso de cada base** (sempre, na estrada dela, perto da
  rodovia); (3) **na cabeceira das pontes longas** em 3% (o corte: pede saber onde a rodovia vira ponte, hoje decidido coluna a coluna na
  `Estrada`).
- **"Bem menos frequentes":** a meta é ~1 militar para cada 8 bloqueios da polícia (medido no `/dd bloqueio contar`).
- **O que tem:** o CAMINHAO_MILITAR atravessado, 1 ou 2 jipes, os SACOS DE AREIA em meia-lua (o ninho), as barreiras de concreto em
  chicane (a do M4A3), os OURIÇOS (as vigas cruzadas), a concertina na beira, o holofote apagado; e **o engarrafamento parado antes** (3 a
  8 carros civis na fila, na faixa do sentido de quem chega: a fila de hoje da Frota, garantida aqui).

## 2. As classes

### As Ruínas

| arquivo | o quê |
|---|---|
| `R/povoado/Bases.java` (novo, conta pura) | o sítio (o molde: `Pistas.java`): quem tem, o porte, o rumo, a folga, o núcleo, a estrada de acesso; lê os povoados, a ferrovia, `Aeroportos.sitio` e `Pistas.sitio`; o sal `SAL_BASE`, os canais 1750 a 1769 na `Bases.CANAIS` |
| `R/estrada/BasesDoMundo.java` (novo) | como o `PistasDoMundo`: os sítios e as plantas guardados, `perto(x0, z0, x1, z1, folga)`, `acessosPerto` |
| `R/estrada/ChaoDaBase.java` (novo) | como o `ChaoDaPista`: aplaina o núcleo em H, a mistura, o asfalto do pátio e da pista, a estrada de acesso |
| `R/cidade/PlantaDaBase.java` (novo) | `implements Planta`: os lotes de cada parte (o arranjo sorteado: canais 1770 a 1789) e os Predios; as explosões |
| `R/cidade/PrediosDaBase.java` (novo) | os desenhos: QUARTEL, PAIOL, GUARITA_MILITAR, TORRE_DE_VIGIA, HELIPONTO, CASAMATA (o hangar e os tanques vêm de `PrediosDoAeroporto.desenhar`; a garagem, do `Estabelecimentos` pelo GALPAO) |
| `R/cidade/Predio.java` | os tipos novos no fim do enum |
| `R/cidade/Arquiteto.java` | os casos no `desenho`; o loot "militar" (o paiol, a guarita) e "casa" (o quartel) |
| `R/cidade/Peca.java`, `R/cidade/Construcao.java` | SACOS_DE_AREIA (as camadas), OURICO |
| `R/BlocosMilitares.java` (novo) | os sacos de areia (camadas de 1 a 4, como o `Camadas`), o ouriço; `lab/gera_militar.py` e `lab/gera_texturas_militar.py` |
| `R/estrada/Rodovias.java` | o campo `bases` (BasesDoMundo), as bases no `plantasPerto`, a ruína que cai na base não nasce (como no aeroporto: `cobre`), os bloqueios das rodovias (`bloqueiosDaRodovia(Trecho)`, um mapa à parte do das cidades) |
| `R/estrada/Estrada.java` | o passo `ChaoDaBase.aplainar` no `place`, ao lado do `ChaoDaPista.construir` |
| `R/estrada/Bloqueios.java` | `daRodovia(trecho, ...)`: a variante MILITAR nos pontos específicos (canais 1790 a 1799); a fila guardada como as estações dela, para o mod Carros |
| `R/cidade/PlantaDaRodovia.java` | nada (o bloqueio lê os postos dela para ficar depois do posto, nunca o contrário) |
| `lab/gera_loot.py` | a categoria "militar" (provisória) |

### Os Carros

| arquivo | o quê |
|---|---|
| `lab/veiculos/_militar.py`, `jipe.py`, `caminhao_militar.py`, `helicoptero.py`, `caca.py` (novos) | os modelos; `lab/gera_carros.py` (a camuflagem), `lab/tipos_java.py` (as fichas) |
| `C/TipoDeCarro.java` | JIPE, CAMINHAO_MILITAR, HELICOPTERO, CACA no fim do enum; `Categoria.MILITAR` no fim |
| `C/Pinturas.java` | `militar(TipoDeCarro, long base, SplittableRandom)` e a do transporte (`PinturasDeAviao`, a família TR) |
| `C/NaBase.java` (novo) | os veículos da base: o pátio em filas, o heliponto, o hangar e o pátio da base aérea (o transporte pela `Montagem`), sorteados pela semente da base e guardados |
| `C/NoBloqueio.java` | a variante militar (o caminhão, os jipes) e a fila civil antes dele (um `Frota.filaParada` público, tirado do `fila` de hoje sem mudar o sorteio dele) |
| `C/Estacionar.java`, `C/DevilsDenCarros.java` | `NaBase` nas listas de antes; o `esquecer` |

### O dev

| arquivo | o quê |
|---|---|
| `D/IrNaBase.java` (novo) | `/dd base ir CENA INDICE VISTA DIST ALT` (CENA: portaria, patio, heliponto, hangar, pista, paiol, inteira) e `/dd base contar RAIO NOME`, como o `IrNaPista` |
| `D/VitrineMilitar.java` (novo) | `/dd militar vitrine`: os veículos militares lado a lado num pátio limpo (todas as pinturas, os acessórios, o helicóptero inteiro e quebrado), como o `VitrineDosAvioes` |
| `D/IrNoBloqueio.java` | o filtro `policia`/`militar` no `/dd bloqueio ir` |
| `mods/dev/roteiros/m4a4-militares.txt` (novo) | o roteiro |

## 3. O que se reaproveita

- **O sítio das pistas de terra** inteiro (a busca do lugar, a trilha até a rodovia, o núcleo em H, a MISTURA, os caches "get, calcular
  fora, putIfAbsent"); o `ChaoDaPista` para o chão; o aeroporto para o hangar, os tanques, a pista de asfalto e as luzes.
- **Os desenhos de hoje:** o galpão (a garagem), o hangar e os tanques (`PrediosDoAeroporto`), o heliponto do hospital, a cancela da
  ferrovia (a portaria), o alambrado e o portão.
- **Os veículos:** a montagem dos aviões (o transporte é a família turboélice repintada), o Amassado, a Pegada, o assento nos apoios, o
  `_caminhao.py` (o caminhão militar), o filtro da queda do Estacionar, a fila do engarrafamento da Frota.
- **O bloqueio do M4A3:** o plano, as reservas, o escritor de blocos e as viaturas; o militar só troca o lugar (a rodovia) e a composição.

## 4. Os testes e as prévias

- `BasesTest` (Ruínas, como o `PistasTest`): ~15% das metrópoles com base (± 3); os portes na proporção; longe de tudo o que o sítio
  respeita; a estrada de acesso livre; o mesmo sítio duas vezes; os canais não se repetem e nenhum é de outra tabela.
- `PlantaDaBaseTest`: as partes não se sobrepõem, cabem no núcleo, a portaria abre para o acesso; nada voando depois do `projetar`.
- `BloqueiosTest` (a parte militar): só nas rodovias, nunca dentro de cidade; depois do posto da entrada; a contagem num mundo sintético
  perto de 1/8 da policial; a fila antes do bloqueio na faixa certa.
- `MilitaresTest` (Carros): as fichas batem com os modelos (o `CarrosTest` de hoje faz isso para os outros); o helicóptero e o caça
  dentro dos 10 m; o `NaBaseTest`: os veículos do pátio não se encostam nem passam da cerca.
- **As prévias sem o jogo:** `PreviaDaBaseTest` (o PNG da planta de cada porte); `python lab/previa_carros.py JIPE`, `CAMINHAO_MILITAR`,
  `HELICOPTERO --extras nenhum` (sem rotor), `CACA`; `python lab/previa_blocos.py militar` (os sacos de areia, o ouriço).

## 5. O roteiro das fotos (`mods/dev/roteiros/m4a4-militares.txt`)

```
mundo teste_m4a4 20261003
# a vitrine dos veículos
comando dd ir -1200 -4600 2 0 0
comando dd militar vitrine
# as bases: o posto, o batalhão e a base aérea (o índice do mais perto ao mais longe)
comando dd base ir inteira 0 diagonal 90 50
comando dd base ir portaria 0 frente 18 4
comando dd base ir heliponto 0 diagonal 25 10
comando dd base ir pista 0 cima 0 60
comando dd base ir hangar 0 frente 30 8
# os bloqueios militares das rodovias, com a fila antes
comando dd bloqueio ir militar 0 diagonal 30 12
comando dd bloqueio ir militar 1 cima 0 35
comando dd base contar 8000 m4a4_bases
comando dd bloqueio contar 8000 m4a4_bloqueios
```

Cada passo com `sincronizar` e `esperar` antes da `foto`. O que olhar: o jipe e o caminhão na escala do hatch, o helicóptero no chão sem
afundar, a camuflagem sem cara de padrão, a fila parada antes do bloqueio, nenhum símbolo pintado.

## 6. O tamanho e o corte

**Grande** (5 a 7 M tokens, 12 a 16 h; estimativa do agente). Se o tempo apertar, nesta ordem:
1. fora a base aérea, o caça e o transporte (o posto e o batalhão ficam; o "avião militar" volta numa segunda rodada);
2. fora o bloqueio na ponte (já está no corte);
3. o caminhão militar como o CAMINHAO_ABERTO com a pintura militar e a lona ligada (sem modelo novo);
4. a camuflagem fora (só as cores lisas).

O núcleo mínimo: o posto e o batalhão, o jipe, o caminhão, o helicóptero e o bloqueio na entrada das metrópoles e no acesso das bases.

## 7. A lore e as regras

A lore não fala de forças armadas: nada contradiz. Sem soldados (sem mobs); sem insígnia, estrela nem palavra (só os números pintados);
sem fogo: o helicóptero e o caça caídos usam o queimado de hoje, nunca a chama; o paiol sem explosivo à vista (o loot é provisório).

Vizinhos: [[LEIA]] · [[m4a3-policia-presidios]] · [[industriais]]
