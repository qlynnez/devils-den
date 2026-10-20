---
title: A noite de mentira pede profundidade — a lanterna feita na pós só convence se a luz cair com a distância
atualizado: 19/10/2026
forca: ÚTIL
tema: video
responde: "vamos escurecer o vídeo e pôr uma lanterna" · "a lanterna parece pós-edição" · "transformar o dia em noite"
---

## A regra
Uma gravação de dia vira noite com lanterna só quando a luz **cai com a distância de cada ponto**: o que está perto (a parede, o
chão, o objeto na frente) fica claro, e o fundo e o céu ficam quase pretos. Um círculo de luz desenhado na tela, igual para perto e
longe, parece pós-edição. A distância sai de um modelo de profundidade que roda no computador (o Depth Anything V2 Small em ONNX,
~0,2 s por quadro, `lab/video/demo.py`). A luz é a do foco largo dividida pelo quadrado da distância. O rebate entre quatro paredes
só clareia o que está perto, e o preto afunda como na câmera de celular.

## O que foi medido
19/10/2026, as demonstrações do Alpha 1.0 ([[../video/demo-alpha-1-0]]). A 1ª versão, um foco de 480 px desenhado na tela, não
parecia noite. A 2ª, com um foco de 300 px e o entorno azulado, foi aprovada no som mas recusada na luz: "muito evidente de
pós-edição". Com a profundidade, o céu e os prédios longe ficaram quase pretos, e o chão, a cama e a borda da plataforma ficaram na
luz, como na referência do dono (um vídeo de celular num cemitério à noite). O rebate valendo para tudo deixava o céu cinza: ele tem
de cair com a distância também.

## De onde veio
[[../video/demo-alpha-1-0]] · [[o-brilho-precisa-de-margem]] · [[o-volume-longe-se-faz-em-miniatura]]
