---
title: Quem lê o desenho muda junto com ele (a digital do vizinho também anda)
atualizado: 14/11/2026
forca: FORTE
tema: build
responde: "mudei só o desenho do prédio, por que a digital do outro mod mudou?" · "o plano diz que a digital fica igual" · "quais digitais um desenho novo muda?" · "como provar que só o desenho mudou?"
---

## A regra
- O desenho de um prédio (o `Volume` do `Arquiteto`) não é só dele: outros mods o LEEM e põem coisas por ele. Mudar o desenho muda o que
  eles põem, e a digital deles anda junto, mesmo com o lugar, o lote e a frente do prédio intactos.
- Antes de afirmar "o resto das digitais igual", procure quem lê o desenho do tipo: `grep` pelo tipo (`Predio.Tipo.X`) e pelo
  `rodovias.volume(` / `Arquiteto.desenhoCru(` nos outros mods. Cada leitor é uma digital que pode mudar.
- A prova do limite é a REGRA DE ANTES do desenho (um `naRegraDeAntes` num ThreadLocal, o jeito da `RedeDaRodovia`): com ela ligada, a
  digital do vizinho volta ao número velho, número a número. Aí o número novo pode entrar, com o porquê.

## O que foi medido
17/10/2026, a frente 2P da atualização de variação (o posto de 4 para 8 arranjos, `Estabelecimentos.Arranjo`). O plano dizia "o posto muda
só no desenho dele; o resto das digitais igual". O `VariacoesTest.osVeiculosDeAntesDosChunksSaoOsMesmos` (mod Carros) caiu: os carros das
bombas (`Vagas.bombas`: o carro ao lado de cada `BOMBA_BAIXO` da ilha de concreto) leem o desenho do posto, e os postos das rodovias em
volta das 2 metrópoles do teste mudaram de arranjo. Na regra de antes do posto (`Estabelecimentos.naRegraDeAntes`), as duas digitais
velhas voltaram exatas (`0x7B086732BFCA3CB0L` e `0x799D61DFB0E1FE6EL`, 7.645 carros); com os arranjos, `0x968B8EF2CDCE0BD8L` (7.651
carros). Os outros leitores do desenho do posto (as pilhas de pneus, `JuntoDosCarros.doPosto`; a loja e a oficina da decoração,
`Comodos.comOficina`) não têm digital própria hoje: os testes deles passaram sem mudança.
- **06/11/2026, a frente 4C (os leitores dos modelos):** o `CarrosTest` mede a altura em px inteiros e sem os grupos girados: a tampa
  girada do tanque militar (o perfil à mão) e o alto em meio px (a pá, o guidão) não batiam. E o `tipos_java.py` lê todos os modelos:
  a mudança nele (tirar do perfil do acessório o que está no `foraDaCaixa`) mudava 3 fichas de antes (a esteira de porão, a pá
  carregadeira, o cesto do auto-escada) e voltou atrás. Antes de mudar o gerador das fichas, compare TODAS (o `compara_fichas`).
- **12/11/2026, a frente 4R (a Frota e as reservas da vala):** a Frota das ruas lê as reservas da obra parada (o `Rua4R.reservas`), e
  a 1ª versão calculava para isso o plano inteiro da 4R na cidade. A 1ª conta da queda foi a 421,9 ms, contra a trava de 300.
  - As reservas baratas (o retângulo de cada uma das 8 tentativas, só pela rua) a trouxeram a 312,5 ms sob a carga do build, e a 265,6 e
    203,1 sozinha.
  - O teste confere que cada vala cabe numa reserva.
- **14/11/2026, a autoauditoria final (o terceiro trilho e o auto de linha):** o desenho do terceiro trilho é lido pelo Carros (as
  caixas do `AutoDeLinhaDoMetro`). O nível certo pôs a tábua por cima do trilho de fora da via, e o auto de linha saiu de 5 das 19 marcas;
  do lado de fora da via, ele voltou, e o nível certo na rampa ainda o fez andar uma marca, pelo envelope do cubo inclinado
  ([[o-envelope-do-cubo-inclinado-e-maior-que-o-cubo]]).

## Como usar
- No plano de uma mudança de desenho, a tabela das digitais pergunta, para cada tipo mexido: quem lê o desenho dele? (o Carros: vagas,
  bombas, pneus, oficinas, aviões; a decoração: cômodos, móveis, guardados; as Ruínas: a queda na metrópole, o desenho cru).
- O sorteio novo fora do sorteio do desenho (um sal próprio) deixa o jeito de antes ser o de antes, sorteio a sorteio: a regra de antes
  só escolhe o jeito de antes, e a prova fecha.

## Os limites
- A regra de antes só prova o que passa pela mesma linha (o ThreadLocal): o que roda noutra linha, ou o que ficou guardado de antes (os
  carros por prédio, os volumes por Rodovias), precisa ser esquecido antes e depois (`DevilsDenCarros.esquecerOMundo`, um `Rodovias` novo).

## De onde veio
`mods/ruinas/.../cidade/Estabelecimentos.java` (os arranjos e a regra de antes) · `mods/carros/.../Vagas.java` (as bombas) ·
`mods/carros/src/test/.../VariacoesTest.java` (a prova) · [[../arquitetura/08-cidades-e-estradas]] · [[../arquitetura/05-ferramentas-de-teste]]
