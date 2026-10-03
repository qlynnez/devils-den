---
title: A proporção dos biomas se calibra pelo clima medido no jogo, não no chute
atualizado: 03/10/2026
forca: FORTE
tema: jogo
responde: "tem pouco deserto" · "quero mais desse bioma" · "por que esse bioma está tão longe?"
---

## A regra
Para mudar quanto do mundo cada bioma ocupa:
1. medir o clima cru no jogo com `/dd biomas` (o arquivo clima_amplo.csv);
2. pôr a proporção desejada no ALVO de `lab/gera_terra.py`;
3. rodar `python lab/gera_terra.py --calibrar <csv>`;
4. colar os limites que ele imprime.

Mexer nos limites "no olho" erra feio, porque os ruídos de clima não se distribuem por igual.

## O que foi medido
03/10/2026, semente 20261003:
- **No chute** (limites copiados do jeito do vanilla), num quadrado de 16×16 km:
  - ermo 70,8%;
  - deserto 4,9%;
  - vulcânico 1,7%;
  - o deserto mais perto do início estava a 5,5 km.
- **Calibrado** com 262.144 pontos medidos, no mesmo quadrado: exatamente o alvo (35/25/15/15/10).
- **Fora da amostra**, num quadrado diferente (centrado no início do mundo):

| bioma | alvo | obtido |
|---|---|---|
| ermo | 35% | 35,4% |
| deserto | 25% | 24,0% |
| leito seco | 15% | 15,6% |
| floresta morta | 15% | 16,9% |
| vulcânico | 10% | 8,1% |

  Os cinco biomas ficaram a no máximo 544 m do início.
- **Custo:** a amostra de 16×16 km leva cerca de 4 s, porque não gera terreno; só pergunta à fonte
  de biomas.

## Como usar
- O dono pede mais ou menos de um bioma: mudar o ALVO e recalibrar com o CSV que já existe (o
  clima não muda enquanto o relevo não mudar). Depois, uma rodada com `/dd biomas` para conferir.
- **Bioma novo:** ele entra em `fonte_de_biomas()` e em `calibrar()`, com a regra de onde ele cai.

## Os limites
- Uma semente só. A forma dos ruídos de clima é a mesma em toda semente, por isso a proporção deve
  se manter, mas isso não foi conferido em outra semente.
- A calibração usa a altura Y=64. Os nossos biomas são todos de superfície, então serve.
- **Proporção não é tamanho.** O quanto cada mancha de bioma é grande vem da escala dos ruídos,
  que não foi mexida.

## De onde veio
`lab/gera_terra.py` (calibrar) · `mods/dev` (AmostraBiomas) · [[../arquitetura/06-o-chao-do-mundo]]
