---
title: Tudo que o build gera fica fora do OneDrive; o código fica nele
atualizado: 03/10/2026
forca: FUNDAMENTAL
tema: build
responde: "Unable to delete directory" · "o build falhou do nada na segunda vez" · "onde ficam os jars e os mundos de teste?"
---

## A regra
O projeto fica no OneDrive (decisão do dono), mas **nada que se refaz sozinho mora lá**:
- a compilação (`build/`);
- o cache do Gradle e do Loom (`.gradle/`);
- o jogo de teste (`run/`, com os mundos e as fotos).

Tudo isso vai para `C:\Users\pedro\.devilsden-build\`. Proposta de pôr pasta gerada de volta
dentro do OneDrive morre aqui.

## O que foi medido
03/10/2026, `mods/`:
- **1º build:** passou, porque as pastas eram novas.
- **2º build:** falhou em `:dev:test` com "Unable to delete directory
  …\build\test-results\test\binary". O teste não falhou: o Gradle não conseguiu apagar o
  resultado anterior.
- **A pasta travada** tinha os atributos 525361: somente leitura, ponto de nova análise
  (reparse) e fixada (pinned). São as marcas do OneDrive.
- **O tamanho em jogo:** só a primeira rodada do jogo de teste pôs 23 MB em `run/` (um mundo), e
  o cache do projeto tinha 61 MB. Tudo isso sincronizaria com a nuvem a cada teste.
- **Depois de mover:** dois builds seguidos (o segundo refazendo todos os testes) passaram, em
  57 s e 11 s.

## Como usar
- Já está configurado no `mods/` ([[../arquitetura/04-os-mods-do-pack]]): projectcachedir no
  `gradle.properties`, buildDirectory no `build.gradle` da raiz, runDirectory no
  `dev/build.gradle`.
- Projeto Gradle novo no OneDrive: copiar as três linhas desde o primeiro dia.
- O `lab/mod-teste/` ainda gera dentro do OneDrive. É o molde, quase não muda e não falhou até
  agora. Se falhar, a correção é a mesma.

## Os limites
- Medido num travamento de pasta de testes. Não foi visto o OneDrive **revertendo** arquivo de
  código (o outro risco da seção 8 do manual); o Git continua sendo a referência para isso.
- A pasta `C:\Users\pedro\.devilsden-build\` não tem backup. Por definição, nada ali é
  insubstituível.

## De onde veio
[[projeto-fica-no-onedrive]] · build de `mods/` em 03/10/2026
