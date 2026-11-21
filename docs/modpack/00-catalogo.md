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

## Estado em 03/10/2026

**O pack ainda não tem nenhum mod.** Nenhum mod nosso, nenhum de terceiros. O mod de
`lab/mod-teste/` serve para provar o ambiente e **não** entra no pack (ver
[[../arquitetura/02-anatomia-de-um-mod]]).

| mod | versão | lado | depende de | conflitos conhecidos | ficha |
|---|---|---|---|---|---|
| (nenhum ainda) | | | | | |

## Os mods de fora da Alpha jogável (desde 20/11/2026)

O sim do dono aos downloads (a Q1) veio em 20/11/2026, ~14:30; os jars ficam no cache local `C:\Users\pedro\.devilsden-build\cache-mods\`
(o `manifesto.json` com o sha512 conferido contra o Modrinth). No jogo de teste, cada um entra atrás de uma chave do Gradle; no pack, pelo
manifesto da CurseForge, nunca o jar no zip.

| mod | versão | lado | depende de | conflitos conhecidos | ficha |
|---|---|---|---|---|---|
| Sodium | `mc1.20.1-0.5.13-fabric` (PolyForm Shield 1.0.0) | cliente | o Loader ≥ 0.12.0; 2 módulos da Fabric API | nenhum com os nossos mods (a G0, 20/11/2026: o FPS e as regressões na ficha) | [[sodium]] |
| Iris | `1.7.6+1.20.1` (LGPL-3.0) | cliente | o Sodium 0.5.x; o Loader ≥ 0.12.3 | a sombra dele apagava a cancela, os fios e os aviões (a guarda do quadro): consertado na G0, 20/11/2026; ⚠ com ele (mesmo sem shader) os veículos perdem as camadas de cima (a ferrugem, a pintura 2, os detalhes): a consertar no desenhista do Carros (a G0, 20/11/2026) | [[iris]] |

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
