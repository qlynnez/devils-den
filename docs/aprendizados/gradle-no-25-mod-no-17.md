---
title: O Gradle roda no Java 25; o mod compila e roda no 17
atualizado: 21/11/2026
forca: FUNDAMENTAL
tema: build
responde: "qual Java eu uso para compilar?" · "o build reclamou da versão do Java" · "dá para usar só o Java 17?"
---

## A regra
No template oficial atual (Loom 1.18, Gradle 9.7.1), são **dois Javas com papéis diferentes**:
- o **25** roda o Gradle e o Loom, apontado por `org.gradle.java.home=C:/Users/pedro/.jdks/temurin-25`
  no `gradle.properties` do mod. O Loom exige **25 ou mais novo**;
- o **17** compila o mod e roda o jogo de teste, pela toolchain `languageVersion = JavaLanguageVersion.of(17)`
  no `build.gradle`. É o mesmo Java que os jogadores da 1.20.1 usam.

Proposta de rodar o Gradle no 17 morre aqui.

## O que foi medido
03/10/2026, `lab/mod-teste`:
- **Gradle no 17**: o build reprovou em 19 s, ainda na configuração, com a mensagem do Loom
  1.18.2: "Dependency requires at least JVM runtime version 25. This build uses a Java 17 JVM."
- **Gradle no 25 + toolchain 17**: build completo passou em 1 min 57 s (primeira vez, com
  downloads). O jar saiu com bytecode versão 61, que é Java 17.
- **Gradle no 27** (o Oracle que já estava na máquina) + toolchain 17: o build completo **também
  passou**, em 11 s, com o mesmo bytecode 61. ⛑ Antes desse teste, o agente tinha dito ao dono que
  o 27 não serviria, lendo a tabela oficial do Gradle (suporte formal ao 27 só a partir da 9.8.0).
  "Fora da tabela" não quer dizer "não funciona": só o teste mostra.

## Por que o 25 e não o 27
Escolha do dono em 03/10/2026 ([[java-do-build]]). O 25 tem suporte longo (LTS) e é a combinação
que o Gradle 9.7.1 suporta oficialmente. O 27 não é LTS e está fora da tabela. Ele funciona hoje,
mas sem garantia na próxima atualização.

## Como usar
- Mod novo: copiar o `gradle.properties` e o bloco da toolchain do molde em `lab/mod-teste/`.
- Atualizar o Java 25: substituir o conteúdo de `C:\Users\pedro\.jdks\temurin-25` sem mudar o
  nome da pasta.
- Se o build reclamar de versão do Java, conferir primeiro se a linha da `org.gradle.java.home`
  está no `gradle.properties` do mod.

## Os limites
- Vale para o template de 26/09/2026. Um template mais antigo, com Loom antigo, rodava no 17.
  Não verificado aqui e sem motivo para voltar a ele.
- Uma versão nova do Loom pode exigir um Java mais novo. A mensagem de erro diz qual.

## De onde veio
[[fabric-1-20-1]] · primeiro build de `lab/mod-teste` em 03/10/2026 ·
https://docs.gradle.org/current/userguide/compatibility.html

Onde valeu de novo: [[../arquitetura/24-os-graficos]] (o LWJGL do dev e a janela do Sodium, a 2.2).
