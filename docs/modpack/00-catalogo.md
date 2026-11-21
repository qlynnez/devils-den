---
title: Modpack — a porta de entrada
atualizado: 20/11/2026
cobre: os mods que estão no pack Devils Den, suas dependências, e os conflitos conhecidos entre eles
---

# Catálogo do modpack

Comece aqui quando a pergunta for:
- "esse mod vai dar **conflito** com aquele?"
- "o que **muda** no projeto se a gente adicionar, remover ou atualizar X?"
- "esse mod existe para **Fabric 1.20.1**?"

São as perguntas mais frequentes do dono ([[acervos-pelas-perguntas-do-dono]]).

## Estado em 03/10/2026 (e a Alpha, desde 20/11/2026)

> Desde 20/11/2026 a Alpha jogável põe os primeiros mods de fora, cada um com a ficha (o sim do dono para baixar, a Q1).

**O pack ainda não tem nenhum mod.** Nenhum mod nosso, nenhum de terceiros. O mod de
`lab/mod-teste/` serve para provar o ambiente e **não** entra no pack (ver
[[../arquitetura/02-anatomia-de-um-mod]]).

| mod | versão | lado | depende de | conflitos conhecidos | ficha |
|---|---|---|---|---|---|
| Sound Physics Remastered (a Alpha, a S1: o eco) | fabric-1.20.1-1.5.1 (a reserva: 1.4.10) | cliente (o `environment` é `*`) | o Fabric Loader 0.14.21+, o Java 17 (não pede o Fabric API) | o Linux com o JACK (o contorno no OpenAL; as issues #143 e #285); nenhum com o Sodium nem o Iris achado (19/11/2026); o custo no FPS medido: nenhum (20/11/2026) | [[sound-physics-remastered]] |

## Como se faz uma ficha de mod

Uma ficha por mod, nesta pasta, entrando nesta tabela no mesmo dia. Campos:

- **nome e origem**: Modrinth ou CurseForge, com o link;
- **versão exata** do arquivo que está no pack (e confirmação de que é Fabric 1.20.1);
- **lado**: cliente, servidor ou ambos;
- **depende de / quebra com**: o que o `fabric.mod.json` do próprio mod declara;
- **o que ele mexe**: registros novos, worldgen, mixins em classes do jogo;
- **conflitos conhecidos**: cada um **com fonte e data** (issue, log, teste nosso);
- **por que está no pack**: link para a memória da decisão.

## Como se responde "conflita?" (roteiro de partida)

> ⚠ Roteiro de **conhecimento geral** sobre Fabric. Nenhum passo foi medido neste projeto ainda.
> Quando um conflito real for investigado, a lição vai para [[../aprendizados/00-indice]] e este
> roteiro é corrigido pelo que se viu.

1. As duas fichas: os dois mexem na mesma coisa (mesmo sistema, mesmo bioma, mesma tela)?
2. O que cada mod **declara**: dependências de versão incompatíveis, campo de quebra no `fabric.mod.json`.
3. Mixins nas mesmas classes e métodos do jogo: é a origem mais comum de crash entre mods Fabric.
4. A página do mod e as issues dele: o conflito pode já ser conhecido.
5. **O teste real decide**: montar a instância com os dois e ler o log de inicialização. Sem esse
   passo, a resposta é "provável", nunca "não conflita".

Outros acervos: [[../arquitetura/00-mapa]] · [[../aprendizados/00-indice]] · [[../lore/00-canone]]
