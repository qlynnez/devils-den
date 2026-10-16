# M4A3: polícia e presídios (o plano, 15/10/2026)

atualizado: 16/10/2026

**Situação (16/10/2026): feito, para o dono revisar.** O que mudou do plano, na feitura: as grades do ônibus são poucas (duas barras e a
travessa por janela: a textura de 512 não cabia mais); a barreira de concreto só na avenida (na rua os dois lados são de quem chega); a
terceira viatura só na avenida; o rombo deixa o entulho por dentro do lote (fora dele é a rua, que o desenho não toca); o semiaberto tem
o alambrado simples, não o duplo; o comboio na rodovia ficou no corte (6, item 1). Os comandos novos são `/dd presidio ir|contar` e
`/dd bloqueio ir|contar` (o `IrNaPolicia`); o roteiro é `mods/dev/roteiros/m4a3.txt`. Como funciona hoje: docs/arquitetura/08 e 09.

**16/10/2026: o presídio saiu da cidade** (a ressalva 1 do dono: "jamais seria construído um presídio no meio de prédios comerciais").
O lugar no quarteirão do anel de fora (o passo 4c, a seção 2 abaixo) e o bloqueio da rua da fachada valem só como história: o presídio
agora fica na franja da cidade, no molde das bases militares, com a cerca de fora, a faixa de segurança, a esplanada com o bloqueio
policial e o acesso próprio até a rodovia (docs/arquitetura/08, "O presídio fora da cidade"). O presídio murado é o mesmo desenho.

**O pedido do dono** (08/10/2026): "Prisões e presídios: incluir o ônibus dos presidiários e mais presença nas ruas da polícia, como
viaturas fazendo bloqueios." Tudo o mais aqui é **proposta do agente**. Caminhos: `R/` é `mods/ruinas/src/main/java/com/devilsden/ruinas/`,
`C/` é `mods/carros/src/main/java/com/devilsden/carros/`, `D/` é `mods/dev/src/main/java/com/devilsden/dev/`.

## 1. O que entra no mundo

### 1.1 O presídio (o quarteirão inteiro, na borda da metrópole)

- **Onde:** um quarteirão inteiro do anel de fora da metrópole (a distância ao centro acima de 0,6 do raio), como hoje os galpões e os
  bombeiros (`deFora` em `PlantaDaMetropole.quarteiroes`). Um por metrópole, em **~50% das metrópoles** (proposta; ~60 por mundo de teste,
  que tem ~122 metrópoles). As vilas ficam sem: a delegacia delas já tem as celas (`Estabelecimentos.delegacia`).
- **Por que no quarteirão e não num sítio fora:** é o caminho mais curto. O quarteirão já tem as ruas, o chão aplainado, a Construcao, o
  loot e os carros da rua; um sítio fora (como o aeroporto) pede o chão, o acesso e a costura no Estrada. O "complexo penitenciário" fora
  da cidade fica como a evolução, se o dono pedir.
- **O que tem** (o lote de ~34 a 48 de cada lado, depois dos recuos; o desenho de frente para o norte, como todos):
  - a **muralha** de concreto de 6 a 8 blocos, com a CONCERTINA (o arame em rolo) por cima; em 25% (o "semiaberto"), o alambrado duplo
    com a concertina no lugar da muralha;
  - as **guaritas** nos cantos (2 a 4): a torre de concreto que passa 3 a 4 blocos da muralha, a cabine de vidro e grade, o HOLOFOTE
    apagado;
  - a **portaria** na fachada: a eclusa (dois PORTAO de aço com o vão entre eles), a sala da revista e o mastro;
  - a **administração**: 2 andares encostados na muralha da frente, por dentro, com a escada (os guardados: "presidio");
  - os **pavilhões** (1 a 3): 2 a 3 andares, o corredor no meio com as grades, as celas de 3 x 4 dos dois lados (a porta de grade, a
    janelinha gradeada no alto); em fileira ou ligados por um corredor coberto (sorteado);
  - o **pátio do banho de sol** entre os pavilhões: a QUADRA, o alambrado alto com a concertina;
  - o **pátio dos veículos** atrás da portaria: o chão de asfalto, onde o mod Carros põe o ônibus de presos e as viaturas;
  - **o estrago** (além do de todo prédio): a muralha rompida em 1 ou 2 pontos em 40% (o rombo da fuga, com o entulho para fora), uma
    guarita caída em 30%, as grades das celas arrombadas (de 10% a 40% das portas, pelo estado).

### 1.2 O ônibus de presos

- O ONIBUS de hoje com o **acessório novo "grades"** (as janelas gradeadas e a grade atrás do motorista; a chance da ficha é 0, como o
  "braco_parada": quem liga é a pintura) e a **pintura de presídio** (branco ou cinza claro com a faixa escura da farda da polícia da
  cidade; sem palavra).
- **Onde:** no pátio dos veículos do presídio (1 ou 2 em 60% dos presídios); de vez em quando na frente da delegacia da metrópole (8%,
  sorteio próprio). O COMBOIO na rodovia (o ônibus parado com 1 ou 2 viaturas batidas, em 1 de cada ~40 rodovias que saem de uma
  metrópole com presídio) fica no corte.

### 1.3 Mais polícia: os bloqueios e as viaturas

- **O bloqueio policial** (abandonado, como tudo): 2 ou 3 viaturas (POLICIA) atravessadas na pista, em V, em linha ou uma de lado; as
  portas abertas em 55%; os CONES (em pé e caídos) em leque antes delas; os CAVALETES listrados; às vezes a BARREIRA de concreto. Em 20%,
  uma viatura batida (o Amassado de hoje). Na rua, fecha a pista inteira; na avenida, um lado do canteiro (às vezes os dois).
- **Quantos:** na metrópole, `1 + raio / 150` (3 ou 4), mais **um sempre na rua da fachada do presídio**; nas vilas, 25% com um. A
  proporção entre avenida e rua: 60/40.
- **Onde não:** a menos de 12 blocos de um cruzamento (os semáforos e as faixas), num ponto de ônibus, numa reserva da Sinalizacao, num
  trecho destruído (Desgaste), na rampa do metrô, no núcleo ou num monte da queda na metrópole.
- **A viatura na delegacia**: a chance sobe de 25% para 45% (`NaFrente.sortear`; só o limiar sobe, o sorteio é o mesmo: as viaturas de
  antes ficam onde estavam).
- A tabela da Mistura (POLICIA de 12 a 15 por mil) **não muda**: mexer nela trocaria os carros de todas as ruas.

## 2. As classes

### As Ruínas

| arquivo | o quê |
|---|---|
| `R/cidade/Predio.java` | `Tipo.PRESIDIO` no fim do enum (depois de ROTATORIA: conta como estabelecimento) |
| `R/cidade/PrediosDoPresidio.java` (novo) | `desenhar(w, d, andares, estado, semente, r)`: a muralha, as guaritas, a portaria, a administração, os pavilhões, o pátio; `patioDosVeiculos(Predio)` (o retângulo do pátio no mundo, para o mod Carros); usa `Arquiteto.corpo`, `laje`, `lajeComMureta`, `escadaria`, `porta`, `janelas` e o `Estabelecimentos.vidraca`/`portaDeAco` (o `mastro` e o `cercaDeAlambrado` são private: passar para package) |
| `R/cidade/Arquiteto.java` | o caso PRESIDIO no `desenho`; `categoriaDoLoot` → "presidio"; `quantosGuardados` (3 a 7); `usaBarril` (sim) |
| `R/cidade/Peca.java` | `CONCERTINA`, `HOLOFOTE` no fim |
| `R/cidade/Construcao.java` | os dois casos no `bloco` |
| `R/cidade/PlantaDaMetropole.java` | o passo 4c, depois dos lotes e antes das explosões e da queda: `presidio(povoados, ...)` com o sal próprio (`SAL_PRESIDIO`, canal 1700 "tem", 1701 qual quarteirão). Escolhe entre os quarteirões livres do anel de fora (o `quarteiroes` passa a guardar os que sobraram), tira os lotes que caem nele e põe o PRESIDIO. Sem o presídio, nada muda; a queda (o passo 6) já o vê |
| `R/BlocosDaPolicia.java` (novo) | CONCERTINA, HOLOFOTE, CONE, CAVALETE, BARREIRA_DE_CONCRETO; os blocos em `R/bloco/` (Cone e Cavalete com a forma em pé/caído e o FACING; Concertina ao longo, como o Alambrado) |
| `R/estrada/Bloqueios.java` (novo, conta pura) | o plano dos bloqueios de uma cidade (`daMetropole`, `daVila`): `record Bloqueio(Trecho t, double estacao, Tipo tipo, List<Sinalizacao.Objeto> objetos, List<Lugar> viaturas, List<double[]> reservas)`; `Tipo { POLICIA, MILITAR }` (o MILITAR é dos militares); as reservas no formato da Sinalizacao (`{estação de, até, lado de, até}`); lê a planta, a Sinalizacao (as reservas, os pontos), o Desgaste, as reservas do metrô e o plano da queda |
| `R/estrada/Rodovias.java` | o mapa `bloqueiosDasCidades` (como o `sinaisDasCidades`, fora do computeIfAbsent dele), `bloqueiosPerto(x0, z0, x1, z1)` e `bloqueiosDe(Trecho)` |
| `R/estrada/Mobiliario.java` | escrever os objetos dos bloqueios com o mesmo `colocar` (as regras da peça em pé e da deitada valem) |
| `R/DevilsDenRuinas.java` | `BlocosDaPolicia.iniciar()` |
| `lab/gera_policia.py`, `lab/gera_texturas_policia.py` (novos) | os JSON (blockstates, modelos, itens, loot dos blocos) e as texturas 16x16 |
| `lab/gera_loot.py` | a categoria "presidio" (o provisório: como a "delegacia", mais pobre) |

### Os Carros

| arquivo | o quê |
|---|---|
| `lab/veiculos/onibus.py` | o acessório "grades"; `lab/tipos_java.py` regera a ficha |
| `C/TipoDeCarro.java` | o ONIBUS com o extra "grades" (chance 0) |
| `C/Pinturas.java` | `presidio(TipoDeCarro, long cidade, SplittableRandom)`, como o `escolar` (liga as grades); o `Pinturas.de` não muda |
| `C/NoBloqueio.java` (novo) | as viaturas de cada bloqueio (`Frota.naPista` com a pose atravessada; o sorteio pelo sal `0xCA77_0020L`), guardadas; `esquecer()` |
| `C/NoPresidio.java` (novo) | os ônibus e as viaturas do pátio do presídio (lê `PrediosDoPresidio.patioDosVeiculos`) |
| `C/Estacionar.java` | `NoBloqueio.perto` e `NoPresidio.doPredio` nas listas de antes (passam pelo filtro único da queda); a janela do NoBloqueio com o `ALCANCE` |
| `C/Frota.java` | no `daEstrada`, as reservas dos bloqueios somadas às da Sinalizacao: o carro sorteado ali é descartado (o sorteio não muda) |
| `C/NaFrente.java` | DELEGACIA 0,25 → 0,45; o ônibus de presos na delegacia (8%, sal próprio) como o segundo veículo possível |
| `C/DevilsDenCarros.java` | `NoBloqueio.esquecer()` e `NoPresidio.esquecer()` no `esquecerOMundo` |

### O dev

| arquivo | o quê |
|---|---|
| `D/IrNoBloqueio.java` (novo) | `/dd bloqueio ir INDICE VISTA DIST ALT` (o índice do mais perto ao mais longe; vistas frente, lado, cima, diagonal) e `/dd bloqueio contar RAIO NOME` (o JSON da contagem em `saida/`) |
| (nada novo) | o presídio: `/dd ir_predio presidio INDICE VISTA DIST ALT PITCH` (o comando de hoje acha o tipo pelo nome; vistas fora, dentro, quina, fundo) |
| `mods/dev/roteiros/m4a3-policia.txt` (novo) | o roteiro das fotos |

## 3. O que se reaproveita

- **A planta da metrópole:** o anel de quarteirões livres (`quarteiroes`), o chão aplainado, o `estado` da cidade, as explosões. O
  presídio é um Predio como os outros: a Construcao põe, o Arquiteto estraga, o loot entra, a queda o corta se passar por ele.
- **Os desenhos:** a delegacia (as grades, o pátio murado com o alambrado, o mastro, o portão de aço) é o embrião do presídio; o corredor
  com os quartos do hospital é o embrião do pavilhão.
- **A Sinalizacao e o Mobiliario:** o objeto de blocos (`Sinalizacao.Objeto`), as reservas no formato que a Frota já lê, as regras de
  escrever (em pé, deitado, só em chão firme).
- **Os veículos:** a viatura (POLICIA, com a farda da cidade e o giroflex), o Amassado, a porta aberta, o filtro da queda do Estacionar, o
  `NaFrente` para o ônibus na delegacia; o escolar (`Pinturas.escolar`) é o molde da pintura de presídio.

## 4. Os testes e as prévias

- `PrediosDoPresidioTest` (Ruínas): 200 sementes: a muralha fecha o lote menos a portaria e os rombos; toda cela tem a porta para o
  corredor; a escada liga todos os andares; o pátio dos veículos sai livre (nenhuma peça sólida); nada voando depois do `projetar`;
  a guarita cabe no canto em todo tamanho de lote.
- `PresidioNaMetropoleTest` (Ruínas): em 300 metrópoles sintéticas, 50% ± 5 com presídio; sempre no anel de fora; **a planta com o
  presídio é a de antes, menos os lotes do quarteirão dele, mais o PRESIDIO** (o limite da mudança; a prova para o hash de antes).
- `BloqueiosTest` (Ruínas): o número por metrópole e por vila; nenhum a menos de 12 de um cruzamento, num ponto de ônibus, numa reserva,
  num trecho destruído, no núcleo da queda; toda reserva dentro da faixa da via; os objetos só na pista e na calçada; o mesmo plano duas
  vezes; os blocos de cada chunk iguais em qualquer ordem de chunks; os canais (1700 a 1749) não se repetem.
- `NoBloqueioTest` (Carros): as viaturas do bloqueio não se encostam (Pegada), nenhum carro da Frota encosta nelas, todas apoiadas na
  pista; o filtro da queda as tira do núcleo. O `CarrosTest` confere a ficha do ônibus com as grades contra o modelo.
- **As prévias sem o jogo:** `PreviaDoPresidioTest` (os PNG da planta de cima e do corte dos pavilhões, como a `PreviaDaRotatoriaTest`, na
  pasta `DEVILSDEN_PREVIAS`); `python lab/previa_blocos.py bloqueio` (a cena nova: o cone em pé e caído, o cavalete, a barreira, a
  concertina, o holofote); `python lab/previa_carros.py ONIBUS --extras grades --cor D8D6CE --cor2 2C3E66`.

## 5. O roteiro das fotos (`mods/dev/roteiros/m4a3-policia.txt`)

Mundo novo, a semente das metrópoles de sempre (`mundo teste_m4a3 20261003`), o meio-dia parado, o clima parado, como o `m4a2-integracao`:

```
# o presídio inteiro, de cima da quina; a portaria, da rua; o pátio, de dentro
comando dd ir_predio presidio 0 quina 30 22 -25
comando dd ir_predio presidio 0 fora 12 2 0
comando dd ir_predio presidio 0 dentro 0 2 0
# o segundo (o arranjo diferente) e o terceiro pelo fundo (o rombo, se tiver)
comando dd ir_predio presidio 1 quina 30 22 -25
comando dd ir_predio presidio 2 fundo 20 10 -15
# os bloqueios 0 a 4, da diagonal e de cima
comando dd bloqueio ir 0 diagonal 14 6
comando dd bloqueio ir 0 cima 0 20
# a viatura e o ônibus na delegacia; a contagem no fim
comando dd ir_predio delegacia 0 fora 10 2 0
comando dd bloqueio contar 4000 m4a3_bloqueios
```

Cada `comando` seguido de `sincronizar 4000`, `esperar 300` e `foto m4a3_...` (o `#` só vale no começo da linha: o Roteiro não aceita o
comentário depois do passo). O que olhar: a muralha fechada (sem o vão estranho), as
celas em fila com as grades, o ônibus no pátio, a viatura atravessada sem afundar no asfalto, os cones caídos no chão (não voando).

## 6. O tamanho e o corte

**Médio-grande** (3 a 5 M tokens, 8 a 12 h; estimativa do agente). Se o tempo apertar, nesta ordem:
1. fora o comboio na rodovia (já está fora do núcleo);
2. fora o bloqueio nas vilas e o ônibus na delegacia;
3. o pavilhão de 1 andar só, sem o corredor coberto, e sem o semiaberto;
4. o ônibus de presos só com a pintura (sem o acessório "grades": sem mexer no modelo).

O núcleo mínimo: o presídio no quarteirão, o ônibus pintado no pátio dele e os bloqueios nas ruas das metrópoles.

## 7. A lore e as regras

Nada na lore (`docs/lore/01-resumo-do-dono.md`) fala de prisões nem de polícia: nada contradiz. Sem gente (nenhum preso nem guarda: sem
mobs comuns); sem palavra na viatura, no ônibus e no presídio (a farda é só cor; a estrela do letreiro da delegacia já existe e não se
repete aqui); o holofote apagado (sem luz acesa, sem fogo).

Vizinhos: [[LEIA]] · [[militares]]
