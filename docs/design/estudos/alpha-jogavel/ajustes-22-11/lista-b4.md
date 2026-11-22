# A lista da frente B4: nada dentro de nada (22/11/2026)

atualizado: 22/11/2026
cobre: a lista da frente B4 dos ajustes da Alpha (o extintor dentro da cadeira de pressão da farmácia e a regra geral de não sobreposição da decoração): o que muda, onde e a prova de cada linha

> O pedido: `pedidos/B4.md` (e o `pedidos/comum.md`); a causa e a medida no mundo do dono: a seção "B4" do `escopo.md`. O ramo `ajuste-b4`,
> o worktree `C:\Users\pedro\.devilsden-build\wt-ajuste-b4`, a família `D-sobreposicao`. O que é escolha do agente vai marcado como
> **proposta**; o padrão do pedido vale até o dono mudar.

| # | o que muda | onde | a prova |
|---|---|---|---|
| 1 | A CAIXA REAL de cada móvel x estado x variante x parte (o duplo), virada para o norte: as caixas dos elementos com o giro (a alinhada e a orientada, a de 22,5 e 45 graus) e a máscara das 27 células em que cada uma entra mais de 0,05 px; as geometrias iguais uma vez só | `lab/caixas_reais.py` (novo) escreve `mods/decoracao/src/main/resources/data/devilsden_decoracao/caixas_reais.json` (novo) | `python lab/caixas_reais.py --confere`; o `BlocosDaDecoracaoTest` refaz a tabela em Java a partir dos JSON e reprova a velha |
| 2 | O LEITOR da tabela e as contas: a geometria virada pelo rumo, a penetração das caixas (o eixo separador, os 15 eixos), o bloco do mundo de cada móvel (a regra do `Mobiliar.porNoLugar`), as brigas de uma lista e as exceções de propósito | `CaixasDaMobilia.java` (novo) | `NadaDentroDeNadaTest.oParDoPrint`: a cadeira de pressão e o extintor do print dão 1,0 px nos 4 rumos (a medida do escopo) |
| 3 | A REGRA DE ANTES da B4 (o molde da `RegraDaAutoauditoria`): o passe final só vale fora dela | `RegraDaSobreposicao.java` (novo) | na regra de antes, as digitais são as do main (o `NadaDentroDeNadaTest` e as provas das frentes de antes, que rodam nela) |
| 4 | O PASSE FINAL do prédio (o `nadaDentroDeNada`), depois do `parteTres` e antes da saída: junta os do chão, os de parede, os do teto e os do ar de todas as salas; cada briga, na ordem da lista: primeiro o estado volta (o tombado fica de pé, o aberto fecha, os dois gastos), se a briga acaba sem nascer outra; senão sai a de menor prioridade (o duplo e o móvel do chão ficam; sai o de parede, o do teto, o do ar ou a camada do chão; empatadas, a menor; o duplo inteiro) | `Interiores.java`: a chamada no `parteDois` (~1863) e o `nadaDentroDeNada` com o `prioridadeNaBriga`, o `quemSai` e o `voltarEstado` (~1907); o `Sala.movelDoChao` (a saída o usa) | `NadaDentroDeNadaTest`: zero pares na amostra das frentes com a regra; o que mudou é só o cômodo com a briga (o estado voltado ou a peça que saiu) |
| 5 | AS EXCEÇÕES de propósito: as duas metades do duplo, as fileiras que emendam (o mesmo móvel lado a lado: o assento de embarque, a longarina, o check-in, a porta-pallet do dominó, a grade da cela, o organizador de fila, as esteiras, o corrimão, a faixa-guia, o trilho de ganchos, o pneu pintado) e a cortina de trilho de 3 blocos | `CaixasDaMobilia.EMENDAM`, `FORA_DA_REGRA`, `mesmoDuplo` | a lista medida na amostra (a linha 9) |
| 6 | A ASSERÇÃO no `InterioresTest.conferir` (como a do `Frente3ITest`, com a caixa real no lugar do `passaDoBloco`): com a regra, nenhum par objeto dentro de objeto no prédio conferido | `InterioresTest.java` (o `conferir`) | todas as provas que chamam o `conferir` com a regra ligada |
| 7 | AS PROVAS DE ANTES na regra de antes da B4 (o `@BeforeEach`/`@AfterEach` delas): as digitais e as frações das frentes de antes não mudam | os testes das frentes que afirmam digitais (a lista fica no relatório) | as 79 linhas `[medida]` do trem iguais à base |
| 8 | O TOPO COM O GIRO no `BlocosDaDecoracaoTest` (o teste de hoje lia só o "to" em y e não viu o carrinho de compras v5, 2,45 px acima) | `BlocosDaDecoracaoTest.java` | o carrinho de compras v5 aparece; o `passaDoBloco` cobre todo modelo que entra no bloco de cima |
| 9 | O CENSO das brigas da amostra na regra de antes (por par de móveis, a maior penetração): a base das exceções e a conta do que a regra muda | `NadaDentroDeNadaTest.oCensoNaRegraDeAntes` | a saída `[NadaDentroDeNadaTest]` |
| 10 | O ROTEIRO `ajuste-b4-sobreposicao` num mundo novo com a semente do dono (-977011983113982915): a farmácia do print em (-4854, 68, 841) e um caso de cada família medida, de perto; a recontagem dos pares no save novo | `mods/dev/roteiros/ajuste-b4-sobreposicao` (novo) | a prancha ANTES/DEPOIS; a recontagem dá 0 |
| 11 | OS DOCS: a regra na decoração por dentro e o lab novo na tabela de ferramentas | `docs/arquitetura/14-a-decoracao.md`, `docs/arquitetura/01-ambiente.md` | `python lab/t_docs.py` |

## O que fica fora (sem corte calado)

- A decoração contra a obra (a parede, o chão, o entulho: 56 de lado e 20 no chão no mundo do dono) e contra os emprestados das Ruínas e
  dos Carros (a luminária caída): outra família, a da conta contra o Volume e o mundo (a D1 do escopo; o pedido B4 §3.3).
- A base e a indústria (as listas do `InterioresDaBase` e do `InterioresDaIndustria`, que não passam pelo `parteDois`): os arquivos delas são
  de outra família. A medida delas vai no relatório.
- O mundo já gerado do dono não muda: a regra vale para chunk novo e mundo novo.
