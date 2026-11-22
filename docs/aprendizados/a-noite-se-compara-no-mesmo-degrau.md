---
title: A noite se compara no mesmo degrau de desenho e na mesma tela; o Mínimo a 6 chunks mede de 3% a 4% mais escuro que o Sodium a 12
atualizado: 21/11/2026
forca: ÚTIL
tema: jogo
responde: "o perfil clareia a noite em X% contra o Mínimo" · "a G1 e a G3 deram números diferentes para a mesma noite" · "vou calibrar a noite (a cor) de um degrau"
---

## A regra
- A luma da noite muda com o degrau de desenho: o Mínimo do menu (6 chunks, os gráficos rápidos, sem nuvens) mede a noite de 3% a 4% mais
  escura que o mesmo jogo sem shader a 12 chunks. Compare a noite só no mesmo degrau e na mesma tela, ou diga a diferença de régua ao lado
  do número.
- Cada número de noite leva a referência dita: o Mínimo de qual distância, em qual tela, de qual dia.

## O que foi medido
21/11/2026 ([[../arquitetura/24-os-graficos]], as seções 7.4 e 8.7): o Mínimo da G3 mediu 20,90; o Sodium sem shader a 12 chunks mediu
21,78 (a G1) e 21,57 (a G0). Por isso a régua degrau contra degrau da G3 (o Médio +7,5%, o Alto +8,1%, o Ultra +12,0%) e a do shader
sozinho da G1 (o MEDIO +4,1%, o ALTO +3,4%) davam números diferentes para a mesma coisa; contra o 21,78, as fotos da G3 dão o Médio +3,2%,
o Alto +3,7% e o Ultra +7,5%, perto dos da G1.

## Como usar
- Antes de dizer que um perfil clareia ou escurece a noite, confira se a referência foi medida no mesmo degrau (a distância, os gráficos,
  as nuvens) e na mesma tela.
- O alvo da noite de cada perfil se mede contra a mesma referência sempre (a G1 usa o Sodium a 12 chunks, na tela cheia), e a régua do
  jogador (a do menu) se confere à parte.

## Os limites
- O degrau do Mínimo muda três coisas juntas (a distância, os gráficos rápidos e as nuvens): não se separou qual delas escurece a noite.
- Medido na rua da avenida à meia-noite, sem tempestade, no brilho 0,5 (a régua da G0).

## De onde veio
[[../arquitetura/24-os-graficos]] (as seções 7.4 e 8.7, "As duas réguas da noite") · [[pedido-alpha-jogavel]]
