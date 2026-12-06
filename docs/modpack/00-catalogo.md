---
title: Modpack — a porta de entrada
atualizado: 06/12/2026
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

O pack tem **um mod nosso** (o jar único com os 8 módulos) e **uma dependência obrigatória** (o Fabric API). Os mods de fora
da Alpha, baixados com o sim do dono em 20/11/2026 (o Sodium, o Iris, o Sound Physics Remastered e o YOSBR), entram no pack pelo
manifesto da CurseForge (a seção abaixo): o pack da Alpha é da P1, ainda não montado, e hoje eles estão nos zips de teste da fumaça
([[../curseforge/01-o-pacote]]). As fichas do Sodium e do Iris (a G0) e a do Sound Physics (a S1) estão feitas, e a do YOSBR (a P1, 22/11/2026) também. O mod de
`lab/mod-teste/` serve para provar o ambiente e **não** entra no pack (ver [[../arquitetura/02-anatomia-de-um-mod]]).

| mod | versão | lado | depende de | conflitos conhecidos | ficha |
|---|---|---|---|---|---|
| Devils Den (o jar único: núcleo, terra, atmosfera, ruínas, carros, decoração, criaturas e gráficos) | 0.2.10+1.20.1 | ambos (o gráficos só no cliente) | Fabric API | nenhum medido; o Sodium e o Iris na frente dos gráficos | [[devils-den]] |
| Fabric API | 0.92.12+1.20.1 (CurseForge 306612, arquivo 8784061) | ambos | Fabric Loader | nenhum | [[fabric-api]] |

## Os mods de fora da Alpha jogável (desde 20/11/2026)

O sim do dono aos downloads (a Q1) veio em 20/11/2026, ~14:30; os jars ficam no cache local `C:\Users\pedro\.devilsden-build\cache-mods\`
(o `manifesto.json` com o sha512 conferido contra o Modrinth). No jogo de teste, cada um entra atrás de uma chave do Gradle; no pack, pelo
manifesto da CurseForge, nunca o jar no zip.

| mod | versão | lado | depende de | conflitos conhecidos | ficha |
|---|---|---|---|---|---|
| Sodium | `mc1.20.1-0.5.13-fabric` (PolyForm Shield 1.0.0) | cliente | o Loader ≥ 0.12.0; 2 módulos da Fabric API | nenhum com os nossos mods (a G0, 20/11/2026: o FPS e as regressões na ficha) | [[sodium]] |
| Iris | `1.7.6+1.20.1` (LGPL-3.0) | cliente | o Sodium 0.5.x; o Loader ≥ 0.12.3 | a sombra dele apagava a cancela, os fios e os aviões (a guarda do quadro): consertado na G0, 20/11/2026; com ele (mesmo sem shader) os veículos perdiam as camadas de cima (a ferrugem, a pintura 2, os detalhes): consertado na G0b, 20/11/2026 (a `OrdemDasPassadas` do Carros; a lição [[../aprendizados/o-iris-inverte-as-passadas-do-block-entity]]) | [[iris]] |
| Sound Physics Remastered (a Alpha, a S1: o eco) | fabric-1.20.1-1.5.1 (a reserva: 1.4.10) | cliente (o `environment` é `*`) | o Fabric Loader 0.14.21+, o Java 17 (não pede o Fabric API) | o Linux com o JACK (o contorno no OpenAL; as issues #143 e #285); nenhum com o Sodium nem o Iris achado (19/11/2026); o custo no FPS medido: nenhum (20/11/2026) | [[sound-physics-remastered]] |
| YOSBR (os padrões da 1ª abertura: a G3 e a S1) | 0.1.2 (LGPL-3.0-only; a CurseForge 374274, o arquivo 4581910) | `*` (na prática, o cliente) | só o Fabric Loader | nenhum; o risco do `options.txt` criado antes pelo app (a prova na instalação limpa da P1) | [[yosbr]] |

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
