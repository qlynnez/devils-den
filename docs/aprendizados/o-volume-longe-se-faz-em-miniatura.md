---
title: Volume longe se faz em miniatura, perto da câmera, e entra na cena como placa
atualizado: 17/10/2026
forca: FORTE
tema: video
responde: "vamos pôr uma explosão (nuvem, fumaça) no horizonte" · "o volume saiu em blocos (borrado, um pilar liso)" · "renderizar no Cycles"
---

## A regra
O EEVEE fatia o volume em células que crescem com a distância: uma nuvem a mais de 1 km vira bloco. O jeito que funciona: a
nuvem numa **cena só dela**, em **miniatura** e com a **câmera perto** (a grade do volume fica fina), renderizada com o fundo
transparente; a sequência de imagens entra na cena principal como uma **placa** no céu, longe, cobrindo o mesmo ângulo
(`lab/video/blender_cogumelo.py`: cena_cogumelo e placa). A forma da nuvem é um campo de distância das peças com a borda
empurrada por ruído (o domínio torcido), não malhas de volume soltas.

O **Cycles pela HIP da Radeon 680M** (a placa integrada do notebook) não serve: o volume saiu sólido e estourado e o render
**derrubou o Blender** (as cenas não salvas se perderam). Fica o EEVEE; e o .blend de trabalho se salva antes de todo render pesado.

## O que foi medido
17/10/2026, o cogumelo da introdução do Reel 01:
- quatro malhas de volume a 1,3 km: o caule virou um pilar liso e brilhante e o chapéu sumiu; trazidas para 520 m, o chapéu saiu da
  janela da cena;
- o Cycles, 768 x 1024, 48 amostras: a forma sólida e branca; o Blender fechou sozinho logo depois de salvar a imagem;
- a miniatura (a câmera a 40 m, o campo de 50°), 768 x 768: o chapéu com a borda que ferve, o caule, a saia, a sombra; ~18 s por
  quadro; a placa a 1,3 km mostra o cogumelo pela janela, atrás dos morros.

## De onde veio
O Reel 01 ([[../video/reel-01-devils-den]]) · [[a-neblina-do-blender-vai-numa-caixa]]
