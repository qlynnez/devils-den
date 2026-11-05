---
title: A faixa entre a rua e o lote que nenhum prédio cobre mostra o morro (e o talude da rua)
atualizado: 05/11/2026
forca: FORTE
tema: jogo
responde: "o prédio grande encolhe para desviar da praça (de algo)" · "monte de terra na frente do prédio" · "quarteirão com o prédio recuado" · "como fazer os quarteirões da metrópole?" · "a cidade grande ficou sobre o morro"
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
- **Na cidade grande, aplaine tudo antes** (a metrópole, M3c3): o chão entre as ruas vai para a altura
  combinada delas, antes das ruas e dos prédios. Aí nenhuma faixa fica sem dono.

## O que foi medido
06/10/2026, os estabelecimentos do M3c2 (mod Ruínas), vila em (-615, -887), Leito Seco:
- **Rodada 1 (mundo teste_m3h):** o quarteirão do canto da praça perde 5 blocos para não encostar
  nela. Sobrou uma faixa de 6 por 17 entre a rua principal e a delegacia, de frente para ela: um
  monte de terra em 5 degraus na foto m3c2_delegacia.
- **Rodada 2 (mundo teste_m3i):** o quarteirão aparado ficou de frente para a outra rua principal
  e só vale se a faixa for plana (medida no chão cru, de 4 em 4 blocos). A delegacia foi para um
  quarteirão inteiro, sem monte na frente.

06/10/2026, as metrópoles do M3c3, metrópole em (-2720, -4573), raio 485:
- **Rodada 1 (mundo teste_m3l):** a regra na escala da cidade. Sem dono, o miolo dos quarteirões e a
  faixa entre a calçada e os prédios mostraram o morro: montes de terra em degraus, e o parque (um
  quarteirão inteiro no piso da rua da frente) num caixote 3 blocos acima das outras ruas, que subiam
  1 em 3.
- **Rodada 2 (mundo teste_m3m):** o chão da metrópole inteiro aplainado antes de tudo (a
  Terraplenagem), com as ruas subindo no máximo 1 em 12. Medido com o `/dd perfil` (563 pontos em
  volta de uma avenida): fora dos lotes e das ruas, nenhum ponto diferente do chão planejado.
- **05/11/2026, a frente 3I (a beira do lote):** nas ruas das cidades a calçada começa a 1 do lote; a coluna do meio é o talude da
  rua. O que encosta no lote (o lixo da fachada, a sacola cheia no muro, o colchão em pé) fica nessa coluna, no chão dela: na
  metrópole, o chão aplainado depois do talude (`Rua3I.chaoDaBeira`, a conta do `Estrada.talude`); na vila, o chão natural, que a
  conta não sabe: nada ali. Com o topo da calçada no lugar do chão da beira, a conta punha 11 lixos na fachada e o mundo, quase nenhum.

## Como usar
- As metrópoles (M3c3): o dono de todo o chão é o chão aplainado. O preço: no morro, o chão sobe
  em degraus de 1 bloco ao lado das ruas (a subida delas, 1 a cada 12 no máximo).
- Qualquer obra que recua da estrada: o posto da beira da rodovia tem o pátio a 5 blocos do meio da
  pista e fica só onde o chão está a até 4 blocos do asfalto.

## Os limites
- **O lote de casa tem a faixa de 1 bloco** entre a calçada e o quintal, e ela também mostra o morro.
  Com 1 bloco, o degrau mal aparece; a regra é para faixas largas.
- **O chão cru não tem as crateras** nem as ravinas: uma cratera na faixa passa pela medida.

## De onde veio
`mods/ruinas/.../cidade/PlantaDaVila.java` (estabelecimentos) · `cidade/Terraplenagem.java` e
`PlantaDaMetropole.chaoAplainado` (M3c3) · fotos das rodadas m3c2-estabelecimentos e m3c3-metropoles ·
[[../arquitetura/08-cidades-e-estradas]]
