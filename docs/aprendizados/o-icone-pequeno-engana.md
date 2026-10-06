---
title: O desenho de 12 pixels engana; confira na prévia se ele lê como o objeto
atualizado: 06/10/2026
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

## Como usar
- Todo desenho pequeno: os letreiros, os ícones dos itens do loot (M3d), as marcas dos carros (M4),
  os símbolos da radiação (M5).
- Para o símbolo grande (a cruz do hospital na fachada), use blocos inteiros como pixels: 3×3 ou 5×5
  blocos leem de longe.

## Os limites
- **A prévia não é o jogo.** No jogo, o letreiro aparece pequeno e de lado; o dono aprova pela foto.
- **Sem palavras:** o estilo é "sem país" (o dono, 04/10/2026), e letras viram rabisco nesse tamanho.

## De onde veio
`lab/gera_texturas.py` (DESENHOS, _letreiro) · [[../arquitetura/08-cidades-e-estradas]] · [[arte-texturas-e-modelos]]
