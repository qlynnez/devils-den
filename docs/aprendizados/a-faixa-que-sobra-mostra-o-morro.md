---
title: A faixa entre a rua e o lote que nenhum prédio cobre mostra o morro (e o talude da rua)
atualizado: 06/10/2026
forca: ÚTIL
tema: jogo
responde: "o prédio grande encolhe para desviar da praça (de algo)" · "monte de terra na frente do prédio" · "quarteirão com o prédio recuado" · "como fazer os quarteirões da metrópole?"
---

## A regra
- Cada coluna que **nenhum lote cobre** fica como a geração deixou: o chão natural e, perto da rua,
  o **talude** que a Estrada faz para a rua cortada no morro (a rampa de até 8 blocos ao lado da
  calçada). O lote esconde isso porque é nivelado por inteiro; a faixa que sobra, não.
- No plano, a faixa é só chão. **No morro, vira um monte em degraus** na frente do prédio.
- Ao **encolher um lote** para desviar de algo (a praça, uma rodovia), confira a faixa que sobra:
  use o lote só onde ela é plana (o chão a até 1 bloco do piso) ou cubra a faixa com outro lote
  (calçada, pátio).
- Vire a fachada para o lado que **não** encolheu: a faixa fica do lado do prédio, não na frente.

## O que foi medido
06/10/2026, os estabelecimentos do M3c2 (mod Ruínas), vila em (-615, -887), Leito Seco:
- **Rodada 1 (mundo teste_m3h):** o quarteirão do canto da praça perde 5 blocos para não encostar
  nela. Sobrou uma faixa de 6 por 17 entre a rua principal e a delegacia, de frente para ela: um
  monte de terra em 5 degraus na foto m3c2_delegacia.
- **Rodada 2 (mundo teste_m3i):** o quarteirão aparado ficou de frente para a outra rua principal
  e só vale se a faixa for plana (medida no chão cru, de 4 em 4 blocos). A delegacia foi para um
  quarteirão inteiro, sem monte na frente.

## Como usar
- As metrópoles (M3c3): quarteirões grandes, prédios recuados, praças e estacionamentos. Toda área
  entre a rua e o prédio que não for de nenhum lote precisa de um dono (calçada, pátio) ou de chão
  plano.
- Qualquer obra que recua da estrada: o posto da beira da rodovia tem o pátio a 5 blocos do meio da
  pista e fica só onde o chão está a até 4 blocos do asfalto.

## Os limites
- **O lote de casa tem a faixa de 1 bloco** entre a calçada e o quintal, e ela também mostra o morro.
  Com 1 bloco, o degrau mal aparece; a regra é para faixas largas.
- **O chão cru não tem as crateras** nem as ravinas: uma cratera na faixa passa pela medida.

## De onde veio
`mods/ruinas/.../cidade/PlantaDaVila.java` (estabelecimentos) · fotos da rodada m3c2-estabelecimentos ·
[[../arquitetura/08-cidades-e-estradas]]
