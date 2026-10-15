# As plantas industriais (o plano, 15/10/2026)

atualizado: 15/10/2026

**O pedido do dono** (08/10/2026): "Já criamos cidades, prédios e cidades menores, mas ainda faltam as plantas industriais: um local no
mapa com fábricas e estruturas tipicamente industriais. Precisamos mapear essas plantas e seus componentes." (15/10/2026: "as plantas
industriais".) O nome M4A5 é do agente. Tudo o mais aqui é **proposta do agente**. Caminhos: `R/`
`mods/ruinas/src/main/java/com/devilsden/ruinas/`, `C/` `mods/carros/src/main/java/com/devilsden/carros/`, `D/`
`mods/dev/src/main/java/com/devilsden/dev/`.

Depende dos militares só pela ordem de leitura dos sítios (o sítio da indústria lê o da base para não se sobrepor).

## 1. O mapa das plantas e dos componentes (o que o dono pediu para mapear)

### 1.1 Os tipos de planta

| planta | os componentes que a identificam de longe | na 1ª rodada? |
|---|---|---|
| **metalúrgica / fábrica de máquinas** | os galpões de **dente de serra** (o telhado em serra com o vidro inclinado), a ponte rolante dentro (as vigas e a corrente), a **chaminé** de tijolo, o pátio de sucata e de bobinas | sim |
| **química** | os **tanques** cilíndricos (verticais e deitados), as **torres de processo** (as colunas altas de chapa, a escada de mão, as plataformas de grade), a **tubovia** (o pórtico de tubos ligando as partes), a bacia de contenção (o muro baixo; **seca**), o mastro do flare **apagado** | sim |
| **grãos / cimento** | a bateria de **silos** cilíndricos, a torre do elevador, a **correia transportadora** inclinada, o forno deitado (o cilindro comprido), o pó cinza no chão | sim |
| **montadora** | os galpões longos, o **pátio dos carros novos** em fileiras (o mod Carros, as vagas de hoje), a pista de teste em volta | corte |
| **subestação e termelétrica** | os transformadores, os pórticos de viga com os isoladores, a torre de transmissão; na termelétrica, a caldeira e a chaminé de concreto alta | a subestação sim (a energia é a moeda da lore); a termelétrica no corte |

⚑ Fora de propósito: a **usina nuclear** (a lore põe o reator no último bastião; perguntar ao dono antes), a **siderúrgica com minério**
e a **mineração** (a regra "sem minérios"), a chama do flare e a fumaça das chaminés (a regra "sem fogo").

### 1.2 Os componentes comuns a toda planta

A **portaria** com a cancela e a guarita; o **muro** ou o alambrado; o **estacionamento** dos funcionários (o `Tipo.ESTACIONAMENTO` de
hoje: as vagas, com carros); o **escritório** (2 a 3 andares, janelas em fita); o **refeitório**; a **caixa d'água elevada** (vazia); a
**doca de carga** com os pallets, as paleteiras e a empilhadeira (a logística de hoje); os **contêineres** empilhados; os tambores e os
pneus; as faixas de segurança listradas no chão (amarelo e preto: listra, não palavra).

## 2. O que entra no mundo

- **O distrito industrial** (um sítio fora da cidade): ~35% das metrópoles (~40 por mundo de teste), a uma folga da borda, do lado de uma
  rodovia de saída. De **2 a 5 plantas** de tipos sorteados (nenhum distrito igual ao outro), cada uma num lote de 60 a 120 blocos, em
  volta de **uma ou duas ruas internas** de asfalto (como as ruas da metrópole: `Povoados.rua` entre os nós do sítio), com o acesso
  asfaltado até a rodovia.
- **A fábrica solta** (corte): uma planta só, perto de 10% das vilas, na saída de uma rodovia.
- **O estrago:** as plantas como o resto (o estado, as explosões, o desabar); o galpão sem metade das telhas da serra, o silo rachado, o
  tanque amassado, a chaminé partida a meia altura (o pedaço caído no pátio, como o monte do desabamento de hoje).

## 3. As classes

### As Ruínas

| arquivo | o quê |
|---|---|
| `R/povoado/Industrias.java` (novo, conta pura) | o sítio do distrito: quem tem (canal 1800), o tamanho, o rumo, a folga, as ruas internas, os lotes; lê os povoados, a ferrovia e os sítios dos aeroportos, das pistas e das bases; o sal `SAL_INDUSTRIA`, os canais 1800 a 1829 na `Industrias.CANAIS` |
| `R/estrada/IndustriasDoMundo.java` (novo) | como o `PistasDoMundo`/`BasesDoMundo` |
| `R/estrada/ChaoDaIndustria.java` (novo) | o chão aplainado do distrito, o asfalto das ruas internas e do acesso |
| `R/cidade/PlantaDaIndustria.java` (novo) | `implements Planta`: as plantas do distrito e os Predios de cada uma (canais 1830 a 1849) |
| `R/cidade/PrediosDaIndustria.java` (novo) | os desenhos: FABRICA (o dente de serra), SILOS, TORRE_DE_PROCESSO, CHAMINE (isolada, de 30 a 50 blocos), TUBOVIA (o lote comprido e estreito entre duas partes), SUBESTACAO, CAIXA_DAGUA_ELEVADA, ESCRITORIO_FABRIL. Reaproveitados: `TANQUES` (do aeroporto), `PATIO_DE_CARGA` e `ARMAZEM` (da ferrovia), `ESTACIONAMENTO` e `GALPAO` |
| `R/cidade/Predio.java`, `Arquiteto.java`, `Peca.java`, `Construcao.java` | os tipos e as peças novas no fim; os casos no `desenho`, no loot ("industria") e no `bloco` |
| `R/BlocosDaIndustria.java` (novo) | o TUBO (com o eixo, como o poste; a curva e o T como formas), a GRADE_DE_PISO (a plataforma vazada), o ISOLADOR, o TRANSFORMADOR, a FAIXA_DE_SEGURANCA (o chão listrado); `lab/gera_industria.py` e `lab/gera_texturas_industria.py` |
| `R/estrada/Rodovias.java`, `R/estrada/Estrada.java` | o campo `industrias`, o `plantasPerto`, as ruínas cobertas, o passo do chão no `place` |
| `lab/gera_loot.py` | a categoria "industria" (provisória, perto da "galpao") |

### Os Carros

| arquivo | o quê |
|---|---|
| `C/Vagas.java` | as vagas do estacionamento da fábrica (o `ESTACIONAMENTO` já tem); na montadora (corte), o pátio dos carros novos |
| `C/Paleteiras.java`, `C/Estacionar.java` | as docas das fábricas: o laço dos prédios do `veiculosDoChunk` (hoje só o MERCADO chama o `Paleteiras.doMercadoPerto`) aceita a FABRICA; o `doMercado` lê os pallets do Volume e serve igual (a FABRICA põe os pallets pela `Logistica`) |
| `C/NaIndustria.java` (novo) | a empilhadeira e o caminhão na doca (os tipos de hoje: EMPILHADEIRA, CAMINHAO_BAU, CAMINHAO_TANQUE na química, BASCULANTE na de cimento), pelo lugar `DOCA` da Mistura |
| `C/Estacionar.java`, `C/DevilsDenCarros.java` | a lista nova e o `esquecer` |

### O dev

| arquivo | o quê |
|---|---|
| `D/IrNaIndustria.java` (novo) | `/dd industria ir CENA INDICE VISTA DIST ALT` (CENA: inteira, fabrica, quimica, silos, subestacao, portaria) e `/dd industria contar RAIO NOME` |
| (nada novo) | cada parte também pelo `/dd ir_predio fabrica 0 quina 30 20 -20` (o comando de hoje) |
| `mods/dev/roteiros/m4a5-industria.txt` (novo) | o roteiro |

## 4. O que se reaproveita

- O **sítio** das pistas de terra e o das bases (a busca, o acesso, o núcleo, a mistura), agora com ruas internas: o pedaço da planta da
  metrópole que liga os nós (`Povoados.rua`) e o mobiliário das ruas (o poste, a placa de atenção; a `Sinalizacao` da cidade não entra, só
  a regra do poste).
- Os **desenhos** de hoje: os tanques (aeroporto), o armazém e o pátio de carga (ferrovia), o galpão com as treliças e o mezanino
  (`Estabelecimentos.galpao`), o estacionamento, a caixa d'água da laje (`Arquiteto.caixaDagua`), o contêiner e o pallet.
- Os **veículos** de hoje sem modelo novo: a empilhadeira, a paleteira, os caminhões, o basculante.

## 5. Os testes e as prévias

- `IndustriasTest` (como o `PistasTest`): ~35% das metrópoles com distrito; longe das bases, das pistas, dos aeroportos e dos trilhos; o
  acesso livre; o mesmo sítio duas vezes; os canais.
- `PlantaDaIndustriaTest`: as plantas não se sobrepõem, todas de frente para uma rua interna, a portaria no acesso; todo distrito com 2 a 5
  plantas e nenhum com dois tipos iguais lado a lado.
- `PrediosDaIndustriaTest`: 200 sementes de cada desenho: a chaminé partida tem o pedaço no chão (nada voando); a tubovia apoiada nos
  pórticos; os silos ocos com a escada; nenhum bloco de água nem de fogo nos volumes.
- **As prévias sem o jogo:** `PreviaDaIndustriaTest` (o PNG do distrito de cima e a fachada de cada desenho); `python lab/previa_blocos.py
  industria` (o tubo reto, a curva e o T, a grade de piso, o isolador, o transformador).

## 6. O roteiro das fotos (`mods/dev/roteiros/m4a5-industria.txt`)

```
mundo teste_m4a5 20261003
comando dd industria ir inteira 0 diagonal 120 70
comando dd industria ir fabrica 0 quina 30 20
comando dd industria ir quimica 0 diagonal 40 25
comando dd industria ir silos 0 frente 35 15
comando dd industria ir subestacao 0 cima 0 30
comando dd ir_predio chamine 0 fora 30 10 -30
comando dd industria ir inteira 1 diagonal 120 70
comando dd industria contar 8000 m4a5_industrias
```

O que olhar: o distrito lido de longe como "indústria" (a serra, a chaminé, os silos), as plantas diferentes entre os distritos, o chão
sem degraus entre os lotes, a doca com os pallets e as paleteiras.

## 7. O tamanho e o corte

**Grande** (4 a 6 M tokens, 10 a 14 h; estimativa do agente). Se o tempo apertar, nesta ordem:
1. fora a montadora e a termelétrica (já no corte) e a fábrica solta das vilas;
2. o distrito sem ruas internas: um pátio de asfalto só, com as plantas em volta;
3. só dois tipos de planta (a metalúrgica e a química) mais a subestação;
4. a tubovia fora (os tubos só dentro de cada planta).

O núcleo mínimo: o distrito com 2 a 3 plantas (a serra com a chaminé, os tanques com as torres) e os componentes comuns.

## 8. A lore e as regras

A lore fala da "mineração extremamente agressiva" e do reator que gera a energia do último bastião (`docs/lore/01-resumo-do-dono.md`):
as fábricas abandonadas do ermo não contradizem. O que encosta no tema da lore fica de fora até o dono dizer (a usina nuclear, a mina).
Sem água (os tanques, a bacia e a caixa d'água vazios), sem minério, sem chama nem fumaça, sem logotipo de empresa (as cores lisas e as
listras de segurança).

Vizinhos: [[LEIA]] · [[militares]] · [[decoracao]]
