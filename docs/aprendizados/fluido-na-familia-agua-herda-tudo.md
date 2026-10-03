---
title: Fluido novo na família "água" (ou "lava") herda TUDO, inclusive os furos
atualizado: 03/10/2026
forca: FORTE
tema: jogo
responde: "como faço um líquido novo?" · "por que a contagem de água subiu?" · "dá para encher frasco com água contaminada?"
---

## A regra
O jeito barato de um líquido novo nadar, afogar, apagar fogo ou queimar como os do jogo é pô-lo
na tag "water" ou "lava". Mas aí ele herda **todo** o comportamento, inclusive o que contradiz o
design. Antes de pôr um fluido numa dessas tags, liste o que a tag faz, e tranque o que não serve.

## O que foi medido
03/10/2026, os líquidos do ermo (`mods/terra`, pacote fluido):
- **O frasco de vidro só pergunta se o fluido é "da família água".** Sem trava, a água contaminada
  daria um frasco de água **limpa** e contornaria o "não potável" pedido pelo dono. Trancado pelo
  `GarrafaNaoPotavelMixin`.
- **Ferramentas que contam pela tag erram.** A contagem de "água" do `/dd mapa` usava a tag
  "water" e passaria a contar as águas novas como se fossem água comum. Agora a ferramenta conta
  cada fluido pelo nome.
- **Fonte infinita:** a água do jogo vira fonte infinita (duas fontes geram uma terceira). Nas
  nossas águas isso está desligado (`canConvertToSource` falso), para que água ruim não se cultive.
- **O que ficou herdado de propósito:** nadar, afogar, apagar fogo, virar obsidiana ou pedra com
  lava, hidratar plantação e endurecer concreto. O magma radioativo queima e põe fogo como a lava.

## Como usar
- **Líquido novo:** copiar o padrão de AguaToxica ou MagmaToxico (estendem os do jogo e só trocam a
  identidade) e conferir, um por um, os comportamentos da tag escolhida.
- **Ferramenta ou regra que precisa da água COMUM:** perguntar pelo nome
  (minecraft:water, minecraft:flowing_water), nunca pela tag.

## Os limites
- **Não foi revisada cada leitura da tag no jogo.** Podem existir outros furos, como regadores de
  outros mods ou a interação com caldeirões.
- **Debaixo do magma radioativo**, a neblina continua laranja, porque o jogo decide a cor da
  neblina pela tag "lava". Detalhe visual sem conserto por enquanto.

## De onde veio
`mods/terra` (FluidosTerra, GarrafaNaoPotavelMixin) · `mods/dev` (TarefaMapa) · [[agua-nao-gerada]]
