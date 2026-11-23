---
title: A regra nova de lugar compensa só quem ela recusou, e o resto do sorteio fica o de antes
atualizado: 22/11/2026
forca: ÚTIL
tema: build
responde: "a regra nova tira prédios: vamos subir as tentativas" · "o declive vai mudar as digitais?" · "o piso de todos vai para o meio?" · "vamos pôr o declive também nas vilas" · "como provar que a regra só mexeu onde devia?"
---

## A regra
Uma regra nova que recusa um lugar sorteado (o declive, uma folga, uma reserva) muda a planta onde ela morde e não deve mudar onde ela
não morde. Para isso:
1. a regra entra DEPOIS das conferências de antes, na mesma tentativa, e os sorteios das tentativas de antes ficam os mesmos (a semente
   de cada tentativa não muda; as tentativas novas vêm depois delas);
2. o que a regra devolve (o piso, a altura) é o de antes quando ele já cabe; só o que não cabe vai para o valor novo (o meio do intervalo);
3. as tentativas a mais compensam só o que a regra recusou: o item que nunca foi recusado por ela fica com as tentativas de antes,
   mesmo que esbarre nas outras conferências. Assim, num chão em que o valor de antes cabe em todo lugar tentado (nada é recusado e
   nada muda de valor), a planta sai igual à de antes, bit a bit, e as digitais dos mundos de teste não mudam. "A regra não recusa
   nada" não basta: o valor de antes que não cabe muda sem recusa (o item 2);
4. a regra de antes fica num caminho só das provas (o `deAntes`), e o teste confere a digital dele contra a tirada do main ANTES do
   conserto: a calibração e a contagem comparam com o de antes de verdade.

## O que foi medido
22/11/2026 (a B2 dos ajustes da Alpha, a ruína pendurada no morro, [[../arquitetura/08-cidades-e-estradas]], "As ruínas soltas"):
- o `PlantaDaRuinaTest`: no chão plano, as 200 plantas da regra nova com a mesma digital do main de antes (`0xEA04F341643E0DACL`); o
  `deAntes` com a digital do main no relevo, no serrilhado e no morro; o piso de antes guardado em todo lote que cabe (no relevo, só 154
  de 2.412 pisos mudaram);
- o preço da compensação só para quem a regra recusou, no relevo do save do dono (o sorteio de 6.000 ruínas do escopo): 94,4% dos
  prédios de antes, contra 96,4% com as 16 tentativas para todos (que dá tentativas a mais também a quem só esbarra noutro prédio e muda
  as plantas do chão plano); as ruínas sem prédio, 2,2% nos dois (com os cantos da revisão da junção 30);
- os mundos das digitais (o chão de ondas de ±3 do Carros e da decoração) variam até ~2 blocos nos cantos de um lote: ali nenhum canto
  passa de 4 do piso de antes, nada é recusado e o piso de antes fica.

## Como usar
- Antes de pôr uma regra de lugar, ache as digitais que leem o que ela muda ([[quem-le-o-desenho-muda-junto]]) e o chão dos mundos delas.
- Escreva a regra como um filtro depois das conferências de antes, com o valor de antes quando ele cabe e as tentativas a mais só para
  quem ela recusou; prove no chão em que ela não morde (as plantas iguais) e no chão calibrado em que ela morde
  ([[o-chao-de-mentira-se-calibra-pelo-jogo]]).

## Os limites
- A identidade pede as duas coisas: nenhuma recusa e o valor de antes cabendo. A revisão da junção 30 (22/11/2026) achou falsa a frase
  da B2 "onde o declive não recusa nada, a planta sai idêntica": numa rampa de meio bloco por bloco, nada é recusado e o piso muda.
- Vale para a regra que corrige um lugar. Quando a mudança é de propósito em todo lugar (o raio maior, mais prédios), as digitais mudam e
  a prova é a `RegraDa<id>` com as constantes novas.
- A compensação parcial guarda um pouco menos do que a total (2 pontos na B2): se a contagem pesar mais que as digitais, a escolha é do
  dono.

## De onde veio
O `PlantaDaRuina.de`, o `assento` e o `deAntes` · o `PlantaDaRuinaTest` (`noChaoPlanoAsPlantasSaoAsDeAntes` e os três relevos) · o
`simula_b2.py` da frente (o relevo do save do dono, lido pelo escopo da B2) · `docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-b2.md`
