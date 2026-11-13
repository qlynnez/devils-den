---
title: O denominador de uma medida é o lugar que a ficha da linha nomeia, não todo cômodo com o mesmo nome no código
atualizado: 13/11/2026
forca: ÚTIL
tema: build
responde: "em quantos % dos lugares ele saiu?" · "a raridade saiu muito abaixo da lista" · "12% das salas" · "o que conta como a sala de controle?"
---

## A regra
- A medida de uma linha ("em X% das casas de comando") divide pelo lugar que a FICHA nomeia, contado como o jogador o vê. Não por todo
  cômodo que o `Comodos` lê e o ambiente dá com o mesmo nome: entre eles pode haver vãos fechados, sem parede livre, onde a peça nunca
  cabe.
- Antes de dar uma raridade como baixa, confira o denominador: o número baixo pode ser o lugar errado no fundo da conta.

## O que foi medido
- **12/11/2026, a frente 4A (o banco de baterias):** a medida dizia "12% das salas da subestação", 48 de 415. Os 415 incluíam 335 vãos
  fechados da subestação, que o `Comodos` lê como cômodos e o ambiente dá como escritório, sem nenhuma parede livre: o banco nunca cabe
  neles. Na casa de comando de verdade, são 48 de 80 (60%). O `Frente4ATest` agora mede assim.
- **13/11/2026, a frente 4S (a chance é da peça, a medida é do cômodo):**
  - A troca do leito de UTI cama a cama (75% cada) deu o leito em 84% das UTIs, que têm de 2 a 4 camas. Agora o que define a sala sorteia
    no cômodo, antes: 78%.
  - O abrigo de mangueira no metrô, a 4% por parede, saiu em quase toda estação (402 em 20 metrôs). O lugar dele é a estação: a 1,5% por
    parede, 47% das estações.

## Como usar
- Escreva o denominador junto do número ("48 de 80 casas de comando") e confira numa amostra que ele é o lugar da ficha. Se o código dá o
  mesmo nome a outra coisa, filtre.

## Os limites
- O denominador certo não muda a chance; muda o número que vai para o dono.

## De onde veio
O `Frente4ATest` (a medida do banco de baterias) · [[../arquitetura/15-a-industria]] · a frente 4A no
`docs/design/estudos/decoracao3/LEIA.md`
