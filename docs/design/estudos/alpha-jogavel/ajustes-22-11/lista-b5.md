# A lista da frente B5: o porta-malas que levita

atualizado: 22/11/2026
cobre: a 1ª tarefa da frente B5 dos ajustes de 22/11/2026 (o pedido em `pedidos/B5.md`; o escopo na seção "B5" do `escopo.md`): o que muda, onde (o arquivo:linha do main `9307c7ee`) e a prova de cada linha; o que fica de fora, com a razão

> O dono, 22/11/2026: "o porta-malas do carro fica literalmente levitando". A causa (conferida no código): a tampa traseira do HATCH se
> liga à dobradiça (o pivô `(0, 22, 25)` do grupo `porta_malas`) só pelo vidro, um plano de espessura 0; a chapa de baixo fica a 9 px dela.
> O que está aqui é o padrão do pedido (o integrador) e, onde dito, **PROPOSTA do agente**.

## As linhas

| # | o que muda | onde | a prova |
|---|---|---|---|
| 1 | **A moldura** do vidro traseiro do hatch, na cor do carro: as 2 colunas (x ±11 a ±13, y 13 a 22) e a travessa de cima (x −11 a 11, y 20 a 22), em z 24 a 25, no grupo `porta_malas`, encostadas na dobradiça (a aresta y 22, z 25) e na chapa de baixo (y 13). O vidro encolhe para o vão (x −11 a 11, y 13 a 20). Tudo dentro de z ≤ 25 e y ≤ 22 (o perfil manual do HATCH, `lab/tipos_java.py:31-32`) | `lab/gera_carros.py:330-334` (`hatch()`) | o teste novo (linha 7); o `CarrosTest` (a ficha e a Pegada não mudam); as fotos |
| 2 | **Os amassados da moldura:** ela passa pelo `zonear` como o vidro (o corte em y 18: embaixo sem zona, em cima no teto) e o teto pesado a apara na altura do teto baixo, como ao vidro e às colunas da cabine. O `amassados.py` só muda se a conta de hoje não fizer isso | `lab/amassados.py:166-208` (`zonear`), `:877-931` (`teto`) | o teste novo nas formas que abrem; a medida das formas fechadas (nada passa do teto afundado) |
| 3 | **O carro do teto cortado:** a moldura sai junto com o `tampa_vidro`; a abertura 0 no META (a meia tampa não levanta; o porta-malas abre só pela tela) | `lab/veiculos/_sem_teto.py:50` e `:84` | o teste novo (o sem teto sai da conta: a abertura 0); a foto do sem teto aberto |
| 4 | **Gerar de novo** o hatch e o sem teto: o `.bbmodel` e os 7 PNG de cada um | `python lab/gera_carros.py hatch hatch_sem_teto` | o diff só nos 16 arquivos; o `CarrosTest` |
| 5 | **A ficha do sem teto:** a abertura 0 (a linha do `lab/tipos_java.py`) | `mods/carros/.../TipoDeCarro.java:684` | o `CarrosTest` (a ficha contra o META) |
| 6 | **PROPOSTA do agente: o teto pesado emperra a tampa do hatch.** No teto afundado e no torto (as formas 2 a 4), a moldura e o vidro descem com o teto, e a dobradiça fica no ar: aberta, a tampa ficaria de 1 a 3 px solta. Como "a traseira pesada fecha o porta-malas" (`Amassado.coerente`), o teto pesado do hatch segura a tampa fechada no desenho: o `TipoDeCarro.aberturaDaTampa(amassado)` e a linha da abertura do `CarroRenderer` lendo ele. Só o desenho (a ficha e as digitais não mudam); o caso é raro (o hatch de rodas com o teto pesado: a garagem desabada e o de baixo da pilha do lixão) | `TipoDeCarro.java` (o método novo, junto do `temForma`, `:1297`), `CarroRenderer.java:211` | o teste novo (as formas do teto que abrem saem do mesmo método); a revisão do integrador |
| 7 | **O teste novo** `TampaPresaNaDobradicaTest`: em todo tipo com o bit TAMPA e a abertura diferente de 0, em cada vidro (0, 1, 2) e, nas zonas que o `porta_malas` tem, em toda combinação das formas que o tipo tem e que deixam a tampa aberta (a forma sem peça também) (a traseira até o grau 1, a pesada fecha; o teto pela linha 6), a parte SÓLIDA VISÍVEL (as 3 medidas ≥ 1 px e um texel opaco numa camada que o jogo desenha) encosta no eixo da dobradiça (≤ 0,05 px, na projeção dos cantos girados) e nenhuma ilha sólida fica solta (as peças que se tocam, pelos eixos separadores com a folga de 0,05 px) | `mods/carros/src/test/java/com/devilsden/carros/TampaPresaNaDobradicaTest.java` | na vaga leve: falha no main (o HATCH e o HATCH_SEM_TETO) e passa no ramo |
| 8 | **As fotos**, num mundo novo: o `/dd loot veiculos vitrine` e o `provar` (o hatch abre por trás), o `/data merge` na ficha do 2º e do 3º da fila (o hatch sem vidro, o sem teto aberto) e do 4º (o hatch fechado); o `ver` e o `tp` da altura do olho, de cima e de 3/4; o contraste puxado na prancha | `mods/dev/roteiros/ajuste-b5.txt` | a prancha ANTES/DEPOIS em `ajustes-22-11/b5-*.jpg` |
| 9 | **Os docs:** o `09-os-carros.md` (a moldura da tampa do hatch; o sem teto sem a meia tampa; a linha 6), a `lista-l2.md` (o sinal e a linha do sem teto) e uma linha na lição `o-pendurado-preso-de-verdade` (a tampa presa só pelo vidro) | `docs/arquitetura/09-os-carros.md:777-779` e `:2221-2224`, `docs/design/estudos/alpha-jogavel/lista-l2.md:45-46` e `:122`, `docs/aprendizados/o-pendurado-preso-de-verdade.md:16-21` | o `python lab/t_docs.py` |

## O que fica de fora (com a razão)

- **A `tampa=false` do sem teto** no `CompartimentosDoVeiculo.java:212` (o opcional do escopo): a abertura 0 já tira o desenho; a ficha que
  passa à porta aberta 2 não pesa em nada depois da geração (os outros leitores do `portaAberta() == 2` são do sorteio da geração, e o sem
  teto nasce fechado). Menos arquivo mexido.
- **O plano de reserva** (não girar a tampa do hatch sem vidro): a moldura cabe no teto de custo.
- **As outras tampas soltas** que o teste achar fora do hatch (os tipos que não são da família C-hatch): vão ao integrador, com a medida.

## O que a medida achou (22/11/2026)

- **A moldura prende a tampa** (a medida do .bbmodel e dos PNG, o mesmo do teste): o vão do hatch caiu de 9 px (nos 3 vidros: o vidro é um
  plano e não conta como sólido) para 0, com a chapa e a moldura numa ilha só, nas formas da traseira 0, 1 e 5 e do teto 0, 1 e 5.
- **O teto pesado** (o afundado e o torto): a moldura desce com o teto (aparada em y 19 e 21, como as colunas da cabine), e a tampa aberta
  ficaria a 3 px (afundado) e a 1 px (torto) da dobradiça. Daí a linha 6 (a proposta). O escopo dizia que o teto abre nas formas 0, 1 e 5;
  o código não fecha a tampa pelo teto (`Amassado.coerente` só olha a traseira; o `sinalDaTampa` também): o hatch de rodas com o teto pesado
  da garagem desabada (`Garagens4C2`) e o de baixo da pilha do lixão (`LixaoDaVila4C2`) abriam a tampa pelo jogador.
- **O sem teto** sai do modelo igual byte a byte (a moldura sai com o vidro); só a abertura 0 muda.
- **Fora da família:** a picape dupla com a traseira leve (as formas 1 e 5) fica com a tampa 1 px solta (a tampa de pé desliza com a ponta
  batida, `lab/amassados.py`, `ponta`, e o pivô dela fica na face de fora, z 39). O escopo media só a forma normal. O teste a guarda como a
  TAMPA SOLTA CONHECIDA (no máximo 1 px; pede para tirar a linha quando consertarem); o conserto vai ao integrador, e a linha
  está na [[../lista-do-depois]] (a revisão da junção 30). A picape (0,02 px, o
  deslize de 0,02 da ponta batida) e a porta do contêiner (só planos, presa pela beira) passam.

## As provas (22/11/2026)

- **O teste novo** (a pré-checagem numa JVM pequena, fora do Gradle, com as classes compiladas pelas rodadas, porque a vaga leve do Carros
  pede 9 GB e a máquina chegou no máximo a 8,0 GB disponíveis): no ramo, 24 tipos e 177 estados, nenhuma tampa solta (o pior vão: a picape,
  0,02 px; o hatch, 0); a cópia dele no modelo do main (sem o `aberturaDaTampa`), 25 tipos e 207 estados, 57 soltos, exatamente o HATCH e
  o HATCH_SEM_TETO, a 9 px. Os outros 2 testes (o sem teto não levanta; o teto pesado emperra a do hatch) passam no ramo. A rodada oficial
  na vaga leve (o teste novo e o `CarrosTest`) ficou na fila da memória; o trem roda a suíte inteira.
- **O `CarrosTest` na conta do modelo** (o script, nas regras dele): a caixa normal do hatch segue 28 x 23 x 58 (a ficha); o alto do teto
  por forma 23, 23, 20, 22, 22, 23 (o afundado desce 3, o torto 1: as regras do `asFormasDosAmassadosBatemComOModelo`).
- **As fotos** (o roteiro `ajuste-b5`, o mundo novo `teste_ajuste_b5`): o ANTES num worktree à parte no commit `ce0d25d2` (o main com a
  lista e o roteiro), o DEPOIS no ramo; as pranchas `b5-hatch-aberto.jpg`, `b5-de-perto.jpg` e `b5-sem-teto-e-fechado.jpg` (nesta pasta).
  O 1º ANTES saiu sem as fichas trocadas abertas (o `provar` só acha a ficha do tipo da vitrine) e com as vistas do alto caídas (o jogador
  não voava): o roteiro ganhou o `abrir` e o modo espectador, e o ANTES foi refeito.

## As digitais

Nenhuma das 79 muda (o escopo): só o desenho, dentro do mesmo perfil manual; a abertura só é lida no `CarroRenderer`. A prova é o trem.
