---
title: Para emendar uma altura num valor fixo, some a diferença que vai a zero; não misture
atualizado: 04/10/2026
forca: ÚTIL
tema: jogo
responde: "a estrada (o terreno) precisa chegar na altura do povoado" · "nivelar o chão em volta de um prédio" · "a subida ficou íngreme perto da ponta"
---

## A regra
- **Misturar** a altura com um valor fixo, `fixo + (h − fixo) × peso`, com o peso indo de 0 a 1,
  **achata** perto da ponta e depois **empina**. Com o peso numa curva suave (smoothstep), a
  subida chega a **1,69 vez** a do terreno.
- **Somar a diferença** que some, `h + (fixo − h na ponta) × (1 − peso)`, chega no mesmo valor na
  ponta e **mantém a subida do terreno**. Só desloca a altura, e o deslocamento some aos poucos.

## O que foi medido
04/10/2026, o greide das rodovias do M3a (GreideTest, mod Ruínas):
- **O teste:** numa encosta de meio bloco por bloco, a estrada emendada na altura da vila pela
  mistura subiu **0,81 bloco por bloco** logo depois da ponta.
- **A conta:** a derivada da mistura é a inclinação × (9u² − 8u³), que vale 1,69 em u = 0,75.
- **Com a soma da diferença,** a subida voltou à do terreno.

## Como usar
- Toda emenda de altura: a estrada na vila, o chão nivelado de um prédio ou de uma praça (M3b), a
  borda de uma cratera (M5).
- A diferença na ponta costuma ser pequena (a altura fixa sai do próprio terreno ali), e a emenda
  fica quase invisível.

## Os limites
- **A soma não limita a subida.** Se a diferença for grande e a emenda curta, ela fica íngreme.
  Para garantir uma subida máxima, limite depois, como o passo 5 do Greide (idas e voltas que
  cortam o que passa do limite).

## De onde veio
`mods/ruinas/.../estrada/Greide.java` · `GreideTest` · [[../arquitetura/08-cidades-e-estradas]]
