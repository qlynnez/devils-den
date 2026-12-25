---
title: O vídeo do lançamento — 30 s de cortes dos trailers anunciando que o modpack está disponível
atualizado: 25/12/2026
cobre: o pedido, a análise, o plano, o levantamento e o registro do vídeo curto do Instagram que anuncia o lançamento do Devils Den para download (link na bio), montado com cortes do Reel 01 e dos Trailers 2 e 3 na batida de "Bonesaw" (Ghostemane)
---

# O vídeo do lançamento

## 1. O pedido (o dono, 25/12/2026)

Um vídeo rápido, de uns 30 segundos, com cortes dos trailers já feitos, "uma combinação de todos eles", para dizer no Instagram
que o modpack lançou oficialmente e que todo mundo pode baixar. A publicação na CurseForge ainda espera a avaliação do time de lá.
Por isso o dono deve subir o pack no Mediafire ou em outro serviço de arquivos, para as pessoas baixarem e instalarem localmente.

## 2. A análise

- **A trava de coerência.** Os trailers mostram a lore antiga: o céu normal, as ruínas do holocausto nuclear e a criatura do vírus
  noturno. O jogo para download é o teto do Nether (desde 02/12/2026), com o céu vermelho, os piglins, o dragão, as gárgulas e os
  anjos, e nenhum vídeo nosso mostra essa versão. Perguntei ao dono, e ele escolheu **só cortes dos trailers** (25/12/2026).
- **A chamada.** O link do Mediafire ainda não existe. O dono escolheu **"link na bio"**, que não envelhece se o site mudar.
- **A música.** O dono escolheu **a do Trailer 3**, "Bonesaw", já medida em 22/10/2026
  ([[trailer-03-fora-das-cidades]]). O trecho vai de 20,31 a 50,61 s do arquivo: o último grave da introdução, a subida, a 1ª
  estrofe e o começo da pausa de 49,6 s, onde o letreiro fica.
- **A montagem de cortes.** Não houve render no Blender: os planos saem dos mp4 finais sem música, que já trazem o @ do dono.
  Ficaram de fora os letreiros de cada trailer, que dizem "Disponível em breve na CurseForge", e a montagem da decoração 3, que é de
  fotos paradas com o texto dos temas.

## 3. O plano (a linha do tempo)

A batida k cai em 0,855 + k × 0,857 s do vídeo (70 bpm).

| tempo do vídeo | batidas | o quê | de onde |
|---|---|---|---|
| 0 a 0,88 s | antes da 0 | a cidade de noite, saindo do preto | Trailer 3 |
| 0,88 a 7,71 s | 0 a 8, 2 por plano | o mundo de dia: a caminhonete ("Tudo gerado pelo próprio jogo"), as ruínas, o pátio dos trens, a cidade | Reel 01 |
| 7,71 a 14,58 s | 8 a 16, 1 por plano | as decorações: a caçamba, a loja, as carteiras, a lavanderia, os armários, as prateleiras, o vaso, o restaurante | Trailer 2 |
| 14,58 a 24,88 s | 16 a 28, 1 por plano | fora das cidades, de noite: o avião, a visão noturna, a sala azul, a mão e a lanterna, o acampamento, a fogueira, a porta, a fuga, a criatura | Trailer 3 |
| 24,88 a 30,3 s | 28 em diante | o letreiro de pancada: a caveira no símbolo, MINECRAFT, DEVILS DEN com o sangue, "Já disponível" inclinado e "Baixe agora · link na bio", com o @; apaga no fim | — |

Os efeitos:
- uma falha curta de VHS em cada corte;
- o VHS forte nos quatro buracos da batida (2,74, 6,59, 9,69 e 14,39 s do vídeo); o último faz a virada para a noite;
- o clarão na entrada do letreiro;
- a música apaga nos últimos 0,8 s.

## 4. O levantamento

| material | onde |
|---|---|
| o Reel 01, o Trailer 2 e o Trailer 3 (sem música) | `docs/video/reels/<peça>/` |
| a música | `C:\Users\pedro\.devilsden-build-video\video\trailer-03\musica.mp3` |
| o script | `lab/video/lancamento.py` (`mapa`, `teste Q...`, `render`) |
| os quadros de teste e a prévia | `C:\Users\pedro\.devilsden-build-video\video\lancamento\` |

**A estimativa (25/12/2026):** de 150 a 250 mil tokens, ou 15 a 30% da janela de 5 horas do plano Pro, em cerca de 1 hora. A janela
estava em 5% e a semanal em 1%.

## 5. O registro

- **25/12/2026:** os planos dos três trailers mapeados pela diferença entre quadros (18, 28 e 40 planos), a linha do tempo
  montada, 20 quadros de teste conferidos na folha e o render em 214 s. O final tem 30,29 s, 727 quadros, 1080 x 1920 e 53 MB,
  com o som em -8,8 dB de média e 0,0 dB de pico. Ficaram os mp4 com e sem música em `reels/lancamento/` e a prévia de
  540 x 960, enviada ao dono. O sincronismo não foi ouvido daqui: os cortes caem na grade medida.
- **25/12/2026:** aprovado pelo dono ("Aprovado, commitar").
- **25/12/2026:** a legenda do post, pedida pelo dono (a seção 6).

## 6. A legenda do Instagram (25/12/2026)

**O pedido do dono:** "Sim, fazer a legenda", no formato das anteriores ([[02-nomes-e-legendas]]). A legenda tem **1.138
caracteres**; o limite é 2.200, e o título mais o gancho cabem nos ~125 que o Instagram mostra antes do "mais".

**As propostas do agente, para o dono conferir:**
- **O título.** Este post não é um trailer. A proposta é `☢️ DEVILS DEN · LANÇAMENTO | Alpha`, sem número de versão, porque o
  arquivo que vai para o link ainda não foi escolhido.
- **O diário.** A seção "Como jogar" troca as de conteúdo, porque o vídeo só repete os trailers. Os passos são os da importação
  dos perfis de teste no app da CurseForge.
- **O rodapé.** "Em breve na CurseForge" vira "Download pelo link na bio · em breve na CurseForge". O crédito do ElevenLabs vale
  para os sons do jogo, porque o vídeo não tem narração.
- **O que ficou de fora.** Nada do teto do Nether entra: o vídeo não mostra essa versão.

```
☢️ DEVILS DEN · LANÇAMENTO | Alpha

Chegou o dia: o Devils Den está disponível. Baixe agora, de graça, pelo link na bio. 🔗

Foram meses construindo este mundo bloco a bloco: as cidades por dentro, os lugares que ficaram fora delas e o que espreita quando a luz apaga. Agora é a sua vez de entrar.

Você aguenta a primeira noite? 👁️

📓 DIÁRIO DE DESENVOLVIMENTO · Alpha

📥 Como jogar
1. Baixe o arquivo .zip pelo link na bio
2. Abra o app da CurseForge e vá em Criar perfil → Importar
3. Escolha o .zip e dê Play

🔜 Próximos passos
A publicação na CurseForge está em avaliação; quando sair, o link muda para lá. E o desenvolvimento segue: este é só o começo.

🎬 As cenas vêm dos Trailers 1, 2 e 3, gravadas em mundos gerados pelo próprio modpack. O soldado, a criatura e as animações são cinematográficos.
🧱 Minecraft Java 1.20.1 · Fabric
📦 Download pelo link na bio · em breve na CurseForge
🎵 Ghostemane: Bonesaw
🎙️ Sons do jogo gerados no ElevenLabs (elevenlabs.io)
Não é um produto oficial do Minecraft. Não é aprovado pela Mojang nem pela Microsoft, nem associado a elas.

#DevilsDen #Minecraft #Modpack #MinecraftMods #PosApocaliptico
```

Vizinhos: [[00-videos]] · [[trailer-03-fora-das-cidades]] · [[montagem-decoracao-3]] · [[../curseforge/00-curseforge]]   Origem: [[pedido-dos-videos]]
