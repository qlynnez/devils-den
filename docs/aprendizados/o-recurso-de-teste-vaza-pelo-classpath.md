---
title: O recurso de teste de um módulo vaza para os testes de outro pelo classpath
atualizado: 14/11/2026
forca: FORTE
tema: build
responde: "uma extensão do JUnit registrada sozinha" · "o junit-platform.properties" · "o META-INF/services nos testes" · "o medidor mede o que não está no jogo" · "o build verde não disse nada"
---

## A regra
- O `dev/build.gradle` põe a saída de teste de outros módulos no classpath de teste do dev (`sourceSets.test.output`), e essa saída leva
  também os RECURSOS de teste: o `junit-platform.properties` e o `META-INF/services`. Uma extensão do JUnit registrada sozinha num módulo
  roda em toda classe de teste do outro.
- A extensão que muda o comportamento (uma "regra de antes", um estado global) olha o pacote da classe e só age no próprio módulo. E quem
  mede confere, antes de medir, que as regras estão no jogo de verdade (a trava).

## O que foi medido
- **13/11/2026, a autoauditoria final da decoração parte 3:** a extensão `NaRegraDeAntesDaAutoauditoria`, registrada nos testes do Carros
  para as provas de antes, vazou para o dev pelo classpath. O `VariedadeTest`, os testes das buscas e as vitrines rodaram com os consertos
  do Carros DESLIGADOS (o carro-forte, a carroça, o para-choque, a fita): o medidor mediu um Carros que não existe no jogo, e o limite duro
  dos veículos de ficha idêntica ficou cego ao conserto do para-choque. O build passou verde. Uma revisão independente achou; o conserto:
  a extensão só no pacote `com.devilsden.carros`, e o `VariedadeTest` confere as regras ligadas antes de medir.

## Como usar
- Ao registrar uma extensão sozinha (o `junit-platform.properties` com o autodetection, o `META-INF/services`), procure quem põe a saída de
  teste do módulo no classpath (o `testImplementation ... sourceSets.test.output` dos outros `build.gradle`).
- Uma regra que muda o mundo nos testes sempre vem com a trava do lado de quem mede.

## Os limites
- A extensão sem efeito no comportamento (a que só solta memória, como a `EsquecerDepoisDaClasse`) pode valer nos dois módulos.

## De onde veio
A `NaRegraDeAntesDaAutoauditoria` e a trava do `VariedadeTest` · a autoauditoria final no `docs/design/estudos/decoracao3/LEIA.md` ·
[[../arquitetura/05-ferramentas-de-teste]]
