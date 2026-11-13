---
title: O desenho de 12 pixels engana; confira na prévia se ele lê como o objeto
atualizado: 13/11/2026
forca: ÚTIL
tema: jogo
responde: "vamos fazer um letreiro (placa, símbolo, ícone)" · "o desenho não se entende no jogo" · "a textura parece outra coisa"
---

## A regra
- Num bloco de 16×16, o desenho tem uns **12×12 pixels**. Nesse tamanho, um detalhe a mais muda o
  que o olho lê: linhas escuras por dentro viram números, uma alça redonda vira cadeado.
- Desenhe a **silhueta mais simples** do objeto, com o contraste no contorno, e deixe o miolo claro.
- **Confira na prévia ampliada** (a textura repetida 2×2, ampliada 6 a 8 vezes) antes de ir para o
  jogo, perguntando "o que é isto?" sem saber a resposta.
- Prefira o objeto que todo mundo reconhece pela forma: a cruz, a bomba de gasolina, o carrinho, a
  estrela, a chama, a etiqueta de preço.

## O que foi medido
06/10/2026, os letreiros dos estabelecimentos do M3c2 (lab/gera_texturas.py):
- **1ª prévia:** o livro da escola, com as linhas do texto em preto, parecia um "88" de calculadora;
  a sacola de compras da loja, com a alça em arco em cima, parecia um cadeado.
- **2ª prévia:** o livro aberto com as linhas claras e a lombada escura lê como livro; a loja trocou
  a sacola pela etiqueta de preço. A cruz, a bomba, o carrinho, a estrela e a chama passaram de
  primeira.

07/10/2026, a PARE com STOP e a ferrugem das placas (lab/gera_texturas.py, _enferrujar e _furada):
- **A ferrugem da borda comeu a última coluna do P**, que fica na beira do octógono, e a placa lia
  "STOI". O desenho passou a enferrujar pouco (no máximo 25% da cor da ferrugem por cima).
- **Um furo de bala na letra** (o furo e o anel de metal em volta, 3×3 pixels) fazia STOP ler "UTS". Os
  furos passaram a cair longe do desenho. Sorteados no que sobrava, 3 dos 4 furos da placa de ônibus
  caíam no contorno, onde o pixel transparente vira um dente na silhueta: o furo e o anel passaram a
  ficar inteiros dentro da chapa, sem encostar um no outro.
- **06/11/2026, a frente 3D (o mesmo vale para o modelo inteiro):** na 1ª rodada, o forno de lastro sem o visor lia como um gaveteiro
  de inox; a churrasqueira de tambor, uma caixa; o balcão de vidro estourado e o carrinho de pipoca de vidro quebrado, um vidro fosco
  inteiro (a textura do vidro quebrado da 2S é quase opaca: o estourado se lê pelo vidro que FALTA, os cacos presos no caixilho); os
  blocos de concreto, duas latas (a UV cortada repartia os furos entre os blocos). O que define o objeto (o visor, a curva, o furo, a
  falta) entra no modelo antes da foto.
- **12/11/2026, a frente 4A (o painel deitado e a UV fora do bloco):** no julgamento final, o console de radar voltou por três coisas:
  a tela redonda, escura no gabinete escuro, não se lia; a mesa com os dois mostradores brancos do painel de hoje tinha cara de fogão; e
  a face da tela, de 7 px de altura, mostrava só um arco, porque a UV que o gerador calculava saía do bloco e cortava a textura na
  metade de cima. O conserto: a moldura redonda clara, a textura inteira na tela e uma mesa própria. O leque do expositor tombado saía
  cinza pelo mesmo defeito de UV, e os cacos da torre de perfumes tombada também; refeitos nas rodadas `d3-4a_i` e `_j`.
- **13/11/2026, a frente 4S (quatro leituras erradas):**
  - o rolo da mangueira, com a textura emprestada do rolo vermelho, virou um tapete de pontos;
  - as costelas de 2 em 2 linhas no filme de raio-x viraram uma escada;
  - a mão e o joelho sem a carne em volta liam como letras;
  - a balança com o travessão no meio da coluna virou uma cruz.
  Refeitos com a espiral da lona, a carne em volta dos ossos e o travessão para um lado só. O joelho ainda lê como um H de longe: a revisão
  do integrador anotou para o dono.
- **13/11/2026, a frente 4D (o que deita no chão se lê pela silhueta):**
  - o cabide das roupas no chão, em T e depois num triângulo achatado preto, lia como uma pistola; virou um triângulo de 6 por 3 com o
    gancho, de plástico claro e de arame, na proporção de verdade e na cor neutra;
  - o gabinete do computador lia como uma caixa bege: virou a caixa oca sem a tampa do lado, com as baias e o botão;
  - a máquina de café lia como um micro-ondas: ganhou os porta-filtros e a bandeja;
  - a balança decimal com a haste comprida lia como uma forca: o gancho ficou curto, com os pesos logo embaixo do travessão.

## Como usar
- Todo desenho pequeno: os letreiros, os ícones dos itens do loot (M3d), as marcas dos carros (M4),
  os símbolos da radiação (M5).
- Para o símbolo grande (a cruz do hospital na fachada), use blocos inteiros como pixels: 3×3 ou 5×5
  blocos leem de longe.

## Os limites
- **A prévia não é o jogo.** No jogo, o letreiro aparece pequeno e de lado; o dono aprova pela foto.
- **Sem palavras:** o estilo é "sem país" (o dono, 04/10/2026), e letras viram rabisco nesse tamanho.
  A única exceção é a PARE, que leva STOP, em inglês, por decisão do dono de 07/10/2026 ("Você pode
  escrever a palavra 'stop'; isso é válido. Use o termo em inglês"): 4 letras da fonte de 3×5 cabem
  nos 15 pixels do octógono, com o anel branco aberto nas linhas do texto. Números também valem (o dono
  aprovou em 07/10/2026 os dígitos pintados nas cabeceiras da pista e nas posições do pátio do aeroporto,
  [[metro-e-aeroportos-aprovados]]); letras, não.
- **Em cima do desenho, nada que mude a letra:** a ferrugem, o furo ou a sujeira na letra trocam a
  palavra (STOI, UTS). Proteja os pixels do desenho e confira o pior grau.

## De onde veio
`lab/gera_texturas.py` (DESENHOS, _letreiro, placa_pare, _enferrujar, _furada) · [[../arquitetura/08-cidades-e-estradas]] · [[arte-texturas-e-modelos]]
