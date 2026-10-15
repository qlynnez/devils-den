# A corrida de expansão: a ordem, as dependências e o que corre em paralelo (15/10/2026)

atualizado: 15/10/2026

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], nas seções "A ordem depois do M4A2" (08/10/2026) e "A corrida de
expansão" (15/10/2026). Ele escolheu **"Sim, tudo em sequência"**: queda → M4A3 (polícia e presídios) → militares → plantas
industriais → decoração, com uma revisão só por etapa e sem parar para perguntar. As palavras dele que valem para todas as etapas:
"O objetivo não é acertar tudo de primeira, mas criar uma base que eu possa revisar e ajustar futuramente" e "Não buscamos perfeição,
apenas cobrir o maior terreno possível no menor tempo."

**Tudo nestes planos é proposta do agente**, salvo o que está entre aspas (o dono) ou cita o código. As referências a classes são do
código de 15/10/2026 (o main em `6bebf0a`) e envelhecem: confira antes de usar.

## Os arquivos

| arquivo | a etapa | o tamanho | a estimativa (proposta) |
|---|---|---|---|
| `m4a3-policia-presidios.md` | M4A3: o presídio, o ônibus de presos, os bloqueios da polícia | médio-grande | 3 a 5 M tokens, 8 a 12 h |
| `militares.md` | M4A4 (o nome do roteiro): a base militar, os veículos militares, os bloqueios das rodovias | grande | 5 a 7 M, 12 a 16 h |
| `industriais.md` | o distrito industrial e as fábricas (nome proposto: M4A5) | grande | 4 a 6 M, 10 a 14 h |
| `decoracao.md` | o mod de decoração (os props dos interiores; nome proposto: M4A6) | grande | 5 a 8 M, 12 a 18 h |

A soma (17 a 26 M) bate com a estimativa que o dono aceitou (16 a 25 M, 32 a 50 h). Cada plano traz um **corte** para o caso de o
tempo apertar: o núcleo mínimo que ainda entrega a etapa.

## A ordem e o porquê

```
 M4A2h (a queda, outro agente) ──► M4A3 ──► militares ──► industriais
                                     │          │
                                     └── os bloqueios: o militar estende o da polícia (o mesmo Bloqueios.java)

 decoração (mod novo) ─────────────── corre do começo ao fim, em paralelo ─────────────► integra no fim
 veículos (lab/veiculos, modelos) ── pode adiantar os modelos militares durante o M4A3 ──►
```

1. **A queda (M4A2h) primeiro, e merge no main** antes de qualquer etapa: ela mexe nos mesmos arquivos quentes (Arquiteto, Estacionar,
   PlantaDaMetropole, Rodovias).
2. **M4A3 antes dos militares**, porque o bloqueio militar é a variante de rodovia do bloqueio policial (`Bloqueios.java`, `NoBloqueio.java`):
   quem faz o segundo herda a estrutura do primeiro.
3. **Militares antes dos industriais**, porque os dois são SÍTIOS fora da cidade (o molde é o das pistas de terra, `Pistas.java`), e o sítio
   que vem depois lê o de antes para não se sobrepor (a regra de leitura sem volta do projeto: o aeroporto não lê as pistas, as pistas leem
   o aeroporto). Ordem de leitura proposta: Aeroportos → Pistas → Bases → Indústrias.
4. **A decoração corre em paralelo desde o início**: é um mod novo (`mods/decoracao`), que só LÊ as Ruínas e os Carros (nível 4, como o mod
   Carros é nível 3). O trabalho dela (os blocos, os modelos, as texturas e a conta dos interiores) não toca nenhum arquivo das outras
   etapas. Só no fim ela recebe a tabela dos tipos novos (o presídio, o quartel, a fábrica) para mobiliar também esses.

## O que pode correr em paralelo sem conflito de arquivos

| trilha | arquivos que só ela toca | pode correr junto com |
|---|---|---|
| A. as Ruínas (estruturas) | as classes novas de cada etapa (`PrediosDoPresidio`, `Bases`, `PlantaDaBase`, `Industrias`...) | B e C |
| B. os veículos | `lab/veiculos/*.py` novos (jipe, caminhão militar, helicóptero, caça), as texturas de camuflagem | A e C |
| C. a decoração | tudo em `mods/decoracao/`, `lab/gera_decoracao.py`, `lab/gera_texturas_decoracao.py` | A e B |

**Os arquivos quentes** (mais de uma etapa mexe; um agente por vez, ou a costura fica com o integrador): `Predio.java` (o enum Tipo),
`Peca.java`, `Arquiteto.java` (o `desenho` e as tabelas do loot: `categoriaDoLoot`, `quantosGuardados` e `usaBarril` são switch sem
default, e o compilador obriga o caso novo), `Construcao.java` (o `bloco` de cada peça nova), `Rodovias.java` (os campos e o
`plantasPerto`), `Estrada.java` (o passo do chão de cada sítio no `place`), `PlantaDaMetropole.java`, `TipoDeCarro.java`,
`Pinturas.java`, `Estacionar.java`, `Frota.java`, `DevilsDenRuinas.java`, `DevilsDenCarros.java`, `ComandosDev.java`,
`lab/tipos_java.py`, `lab/gera_loot.py`, `lab/gera_texturas.py`, `mods/settings.gradle`.

Regras para não brigar (proposta):
- **Cada etapa registra os blocos numa classe própria** (`BlocosDaPolicia`, `BlocosMilitares`, `BlocosDaIndustria`, como já são
  `BlocosDoAeroporto` e `BlocosDaLogistica`) e gera as texturas e os JSON num script próprio (`lab/gera_policia.py`,
  `lab/gera_texturas_policia.py`...), nunca acrescentando seções no `lab/gera_texturas.py`.
- **Os enums crescem só no fim** (`Predio.Tipo`, `Peca`, `TipoDeCarro`, `TipoDeCarro.Categoria`): a ordem dos de antes não muda (a Mistura
  e as fichas guardadas leem pela ordem; o `estabelecimento()` é por ordinal).
- **Cada etapa tem a sua faixa de canais de sorteio e o seu sal** (as faixas ocupadas hoje: a planta da metrópole até ~720, a sinalização
  801 a 874, a ferrovia 1020 a 1299, os aeroportos 1300 a 1399, as pistas 1400 a 1449, a rotatória 1500 a 1549, as quedas 1600 a 1649, a
  queda na metrópole 1650 a 1699; nenhum `C_` nem `dado` acima de 1699 no código de 15/10/2026):

  | etapa | canais | a tabela |
  |---|---|---|
  | M4A3 | 1700 a 1749 (presídio 1700-1719, bloqueios 1720-1739, ônibus 1740-1749) | `PrediosDoPresidio.CANAIS`, `Bloqueios.CANAIS` |
  | militares | 1750 a 1799 (sítio 1750-1769, planta 1770-1789, bloqueio de rodovia 1790-1799) | `Bases.CANAIS` |
  | industriais | 1800 a 1849 | `Industrias.CANAIS` |
  | decoração | 1850 a 1899 (só se usar o `Povoados.dado`; o normal ali é `SplittableRandom` com sal próprio) | `Interiores.CANAIS` |

  Cada etapa ganha o teste "os canais não se repetem e nenhum é de outra tabela", como o `PistasTest.osCanaisNaoSeRepetem`.
- **O sorteio novo nunca mexe no de antes**: sal próprio e `SplittableRandom` à parte (o padrão do `Arquiteto.guardar` e do
  `NaFrente.sortear`). Onde a etapa só sobe um limiar (a viatura da delegacia de 25% para 45%), os carros de antes ficam onde estavam.

## O hash de antes (o risco que atravessa todas as etapas)

O `HashDeAntes` (`mods/ruinas/src/test/java/com/devilsden/ruinas/cidade/HashDeAntes.java`) guarda, como constantes, o hash das plantas,
da sinalização e de 300 desenhos de 3 metrópoles sem a queda e de 2 vilas, e, no mod Carros, a Frota de uma cidade sem a queda
(`FrotaSemAQuedaTest`) e os aviões de antes (`AvioesDeAntesTest`). Ele prova que a queda não mexeu nas 19 de cada 20 cidades. Toda
etapa que muda uma planta (o presídio num quarteirão), a Frota (as reservas dos bloqueios) ou um desenho (nenhuma, se a decoração ficar no
mod próprio) quebra essas constantes. Proposta:
1. **Desenhar para não mudar o que não precisa**: os bloqueios num objeto à parte (não dentro da Sinalizacao), a decoração lendo o Volume
   pronto (não escrevendo nele), os sítios fora das cidades (as plantas das cidades não mudam).
2. Onde a mudança é de propósito, o teste da etapa prova o limite dela ("a planta com o presídio é a de antes menos os lotes do quarteirão
   dele, mais o presídio"), e **o integrador tira o hash de novo no main** com a mensagem do commit dizendo por quê. Nunca trocar a
   constante para o teste passar sem a prova do limite.

## As regras firmes, conferidas em cada plano

| regra | onde pesa |
|---|---|
| sem água gerada | a caixa d'água, a bacia de contenção, o bebedouro e a pia saem secos; nenhum bloco de água |
| sem mobs comuns | nenhum preso, guarda, soldado nem operário: o lugar está vazio |
| sem minérios | nenhuma cimenteira nem siderúrgica com minério à vista; nenhum bloco de minério; a gôndola do trem segue com o "minerio" em 0 |
| nada de palavras nem logos (exceto o STOP e os números pintados) | sem "POLÍCIA" na viatura (a farda já é só cor), sem estrela militar nem insígnia, sem marca nas geladeiras; o número da cauda e o da placa do quartel podem |
| texturas 16x16 por código, nunca arte da Mojang | cada etapa com o seu `lab/gera_texturas_*.py`; usar um bloco do jogo (a corrente, a escada de mão) é usar o bloco, não copiar a arte |
| lore intocável | conferido em cada plano (`docs/lore/01-resumo-do-dono.md`): nada contradiz. A usina nuclear fica de fora das indústrias (o reator é o do último bastião, Devils Den): perguntar antes de propor |
| sem fogo nem lava vivos | o chão queimado e o concreto queimado valem; nenhuma chama, nenhum flare aceso, nenhuma chaminé fumegando |
| nada com cara de padrão | cada estrutura sorteia arranjo, tamanho, estado e o que tem e o que não tem |

## O que cada etapa entrega no fim (a definição de pronto, proposta)

- `gradlew.bat build` passou na pasta `mods` (todos os mods; os testes de unidade de cada etapa verdes).
- As prévias sem o jogo geradas e conferidas pelo agente (os PNG das plantas, `lab/previa_blocos.py`, `lab/previa_carros.py`).
- O roteiro de fotos rodado num mundo novo (`mods/dev/roteiros/*.txt`), as fotos na prancha para o dono.
- Os docs: a arquitetura nova (`docs/arquitetura/14-...` em diante, com a linha no `00-mapa.md`), a situação no
  `docs/design/02-roteiro-capitulo-1.md`, a memória do que foi decidido; `python lab/t_docs.py` passa.
- Nenhum commit pelo agente da etapa: o integrador commita.

Vizinhos: [[../../01-capitulo-1-ambientacao]] · [[../../02-roteiro-capitulo-1]]
