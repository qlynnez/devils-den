---
title: Um bioma por geometria (e não pelo clima) entra trocando a temperatura no roteador
atualizado: 03/10/2026
forca: FORTE
tema: jogo
responde: "quero um bioma raro, redondo, com algo no centro" · "o bioma tem de ter tamanho mínimo" · "um bioma em volta de uma estrutura"
---

## A regra
O bioma do jogo sai do clima (temperatura, umidade, continentalidade, erosão...) e não tem como
pedir "um disco de 1 km aqui". Para isso:
1. uma função de densidade diz onde fica a região (1 dentro, 0 fora);
2. no roteador do terreno, a **temperatura** vira um `range_choice`: dentro da região, um valor
   fora da faixa normal (1,5); fora dela, a temperatura de sempre, **cortada** (`clamp`) logo
   abaixo do limite;
3. só o bioma novo aceita temperatura acima do limite (1,2), e todos os outros param nele.

A temperatura do roteador só escolhe bioma: o relevo não usa, então nada mais muda.

## O que foi medido
03/10/2026, as Terras Vulcânicas do M1h:
- Região de ~1 km em volta de cada vulcão, com 5,1% do mapa em 33×33 km (alvo 5%).
- Atravessar uma região andando reto leva 896 blocos (mediana).
- O resto continuou calibrado pelo clima: leito seco 41,6%, deserto 20,2%, ermo 18,8% e floresta
  14,3%, para alvos de 40/20/20/15%.
- **De brinde:** a busca do ponto de nascer prefere temperatura entre -1 e 1 (o `spawn_target` do
  terreno), então evita nascer dentro de um vulcão. Na semente 20261003, o vulcânico mais perto do
  início ficou a 710 blocos.

## Como usar
- A calibração dos outros biomas ignora os pontos acima do limite (`--calibrar` em
  lab/gera_terra.py).
- `/locate biome` e `/dd ir_bioma` acham a região normalmente.

## Os limites
- Um parâmetro de clima só serve a um bioma geométrico. Para dois, use faixas diferentes (1,3 e 1,6).
- O mapa de biomas do jogo (`/dd biomas`) mostra a temperatura trocada: 1,5 no CSV é o vulcão.

## De onde veio
`lab/gera_terra.py` (configuracao_de_ruido, fonte_de_biomas) · [[semente-no-terreno-vem-de-um-ruido]] · [[calibrar-biomas-pelo-clima-medido]]
