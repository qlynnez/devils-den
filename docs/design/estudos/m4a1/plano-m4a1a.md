# O plano do M4A1a, com as decisões do dono (07/10/2026)

Proposta do agente, que junta o estudo de 06/10/2026 (`juiz.md`, `partes.md`, `critica.md`) com as cinco
respostas do dono de 07/10/2026 (texto fiel em `docs/design/01-capitulo-1-ambientacao.md`, "O ajuste do M4a
visto pelo dono, e as decisões do M4A1"). Onde este arquivo e o estudo divergem, **vale este arquivo**.

## 1. As decisões do dono e o que elas mudam no estudo

| decisão | palavras do dono | o que muda |
|---|---|---|
| D1 a bitola | "Deixe o trilho com 3 blocos de largura, criando um bloco único para ele." | Vale a bitola larga do `trilho` (24 px entre os eixos, `MEIA_BITOLA = 12`), a coroa de 3 colunas e o **bloco dono** (o modelo em código desenha a via inteira). A bitola de 14,5 px da cancela e os 12 px dos trens saem: **uma constante só**, `GeometriaDoTrilho.MEIA_BITOLA` |
| D2 o trem nas metrópoles | "A linha deve terminar em um pátio fora da cidade. Não é preciso que entre mais nas cidades; mantenha cerca de 3 pátios a cada 10 metrópoles." | Só **pátios terminais** (sai o pátio de passagem: `CHANCE_PASSAGEM = 0`, sem código para ele). **~30% das metrópoles com pátio** (leitura do agente: só elas entram na malha). A fração das que têm trem é constante, para mudar fácil se a leitura estiver errada |
| D3 o metrô | "Apenas as maiores metrópoles terão metrô e estação; as menores ficarão sem." | M4A1c: o corte por tamanho do estudo (raio ≥ 465, ~37%). As menores ficam sem metrô e sem estação |
| D4 os galpões | "Coloque o pátio na borda das metrópoles, próximo ao trem, não ao longo da linha." | M4A1b: os galpões só no pátio da borda da metrópole. Sai o armazém das estações das vilas |
| D5 a cancela | "A lança pode ser desenhada em qualquer ângulo, pois fica mais bonita assim." | A cancela é `CancelaBlockEntity` + renderizador (o desenho da `cancela.md`, seção 6), com a lança no rumo da normal da rodovia, não no eixo do mundo |

## 2. A rede com ~3 pátios a cada 10 metrópoles

- **Quem tem trem:** `dado(sal da ferrovia, m.semente, canal) < FRACAO_COM_TREM` (proposta: 0,35, ajustada pela
  simulação para que, **no fim**, ~30% das metrópoles tenham pátio: a metrópole com trem sem nenhuma linha que dê
  certo fica sem pátio).
- **Quem liga com quem:** a regra do juiz (RNG + a vizinha mais perto + 50% das outras), só entre as metrópoles com
  trem. Com 30% delas, a vizinha com trem fica ~1,8× mais longe: `LIGACAO_MAXIMA` sobe (a simulação escolhe; a busca
  local cresce junto, ±N quadrados de metrópole, e a prova de alcance do juiz é refeita com o N novo).
- **As vilas:** o ramal (o "desvio leva a uma cidade menor") e o "ao lado" ficam como no juiz. Com menos linhas, menos
  vilas têm ramal: medir.
- **A simulação:** `scratchpad/ferro_juiz/topo.py` (com `ferro/mundo.py`) mede a fração com pátio, as linhas por
  metrópole, os km por 100 km² e os ramais. Os números entram no teste de densidade (`FerroviasTest` 11).

## 3. As correções técnicas da crítica (contrato para os implementadores)

1. **Os canais:** todo subsistema novo sorteia sobre uma semente com sal próprio (`mistura(semente ^ SAL_X)`), nunca
   a semente crua do povoado; as faixas de canal: ferrovia 1000-1099, passagem e cancela 1100-1149, pátios e estações
   1150-1199 (M4A1b), metrô 1200-1299 (M4A1c), aeroporto 1300-1399 (M4A1d). O teste confere os pares (sal, canal).
2. **A altura:** uma função só, `Trilhos.topoDoTrilho(Trilho, s)` (px, a regra das camadas de 2 px), que o M4A1b usa
   para os trens no lugar do `Frota.degrau`.
3. **O pátio:** `record Patio(Trilho principal, List<Trilho> vias, double meiaEsquerda, double meiaDireita, double H)`;
   cada via é um `Trilho` de papel PATIO.
4. **A ordem de leitura, sem volta:** `Povoados` → `Ferrovias` (portas, linhas, ramais e, no M4A1b, as reservas dos
   pátios) → a superfície do metrô → `Aeroportos.sitio` → as plantas → o Carros. Ninguém lê quem vem depois.
5. **A ordem no chunk:** Terraplenagem → rodovias → trilhos (com a passagem e o mastro da cancela) → postes (pulam o
   trilho) → Construcao → Mobiliario → DEPOIS (os carros).
6. **`Trecho` pela semente**, nunca pela identidade (o cache LRU recria o record).
7. **A altura dos nós sintéticos** (a porta do pátio, o acesso) só sai da planta que a fixa; teste: pedir o perfil
   antes e depois da planta dá o mesmo valor.
8. **Sem `computeIfAbsent` recursivo:** "get, calcular fora, putIfAbsent" em todo mapa novo.
9. **A linha longe da rodovia:** custo no roteador a menos de 48 de uma rodovia da rede (menos na aproximação de um
   cruzamento a ≥ 45°); teste: km de trilho a menos de 30 de rodovia ≤ 1%.
10. **Os `switch` da `Frota`** (são três, mais os novos da suspensão e do `Leito.faixa`) e o `LeitoTest` (pular
    `!v.rua()`) têm de continuar certos com a `Via.FERROVIA`.
11. **As reservas da passagem** usam o formato que já existe (`List<double[]>` {s0, s1, l0, l1}), somadas às da
    `Sinalizacao`; só por geometria, sem chamar o perfil do trilho pela `Frota` nem pelos postes.
12. **O carro na passagem de nível:** só o de rodas no asfalto pode ficar na zona de NÍVEL (o enterrado, o de
    barranco e o virado, não: a célula do meio dele apagaria o trilho).
13. **O renderizador da cancela:** a guarda do quadro e o frustum num ajudante comum (o mesmo dos carros e, no
    M4A1b, dos trens).

## 4. A divisão do trabalho

| rodada | o quê | depende de |
|---|---|---|
| 1a | a conta pura: `Ferrovias`, `Roteador`, `Desenho` (os donos e as cordas), `PerfilDoTrilho`, os cruzamentos e os tipos de passagem; os testes; `/dd povoados` com a malha | — |
| 1b | os blocos e a arte: `Camadas` (lastro, cascalho), `Trilho`, `TrilhoNaCurva`, `TrilhoNaPassagem`, `ParaChoque`, `TrilhoSolto`, `Trelica`, a placa da cruz, a cancela (bloco, BE e renderizador), `GeometriaDoTrilho`, `ModelosDosTrilhos`, as texturas; `/dd ferrovia vitrine` | — (em paralelo com 1a) |
| 2 | a construção no chunk: `Trilhos.construir` com as obras, a passagem de nível com a cancela, o estrago; a ordem no `Estrada.place`, os postes, as plantas, a `Frota`; `/dd ferrovia ir ...` | 1a e 1b |
| 3 | as fotos no jogo e o mapa da malha para o dono | 2 |

Ligações: [[transportes-m4a1]] · [[respostas-do-ajuste-m4a]]
