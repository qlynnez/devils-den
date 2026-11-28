---
title: Crescer um tamanho do mundo separa os leitores dele em três
atualizado: 26/11/2026
forca: FORTE
tema: jogo
responde: "vamos fazer as cidades (a megalópole, a vila grande, o sítio) maiores" · "por que o metrô foi para quase toda metrópole?" · "pus um campo num record e as digitais mudaram" · "o mundo maior muda as digitais?"
---

## A regra
Quando um TAMANHO do mundo cresce (o raio dos povoados, o porte de um sítio), quem lê esse tamanho cai em três classes, e cada uma pede uma
leitura diferente:

1. a **geometria** (o disco, a borda, a folga até a borda, a grade que enche o disco) lê o tamanho NOVO;
2. a **proporção** (quem tem metrô, aeroporto, shopping, hospital: um limiar no tamanho) lê o tamanho de ANTES, senão a fração muda
   sozinha (no raio × 1,14, o corte de 465 deixaria quase toda metrópole com metrô);
3. a **densidade** (a contagem que sobe com o tamanho: as explosões, os estabelecimentos, os bloqueios) é a conta de antes vezes a
   escala da área, com o arredondamento pelo dado (a média fica exata).

E o mundo de antes fica intacto num construtor próprio (o das digitais): o tamanho novo entra DEPOIS de achar o lugar, então os centros, as
sementes e as estradas não andam.

## O que foi medido
26/11/2026, a J2 (os povoados 30% maiores na área; `docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-j2.md`):

- o grep de `.raio()` nos mods achou ~300 leituras: quase todas são geometria (os sítios de fora, a ferrovia, a queda, o Carros, a
  decoração) e ficam como estão; 11 leem o raio de antes (os 10 limiares: o metrô, as 2 e as 3 linhas, o aeroporto e a classe, o
  shopping, o hospital, o banco, o 2º banco, a 2ª oficina; e a regra da vila perto da metrópole, para nenhuma vila sumir) e 9 são
  densidade;
- o `Povoado` ganhou o 6º componente (o raio sorteado). O `HashDeAntes` escreve os records POR REFLEXÃO, componente a componente: sem o
  cuidado, o texto de toda digital que passa por um povoado ganharia ", raioSorteado=..." e mudaria, mesmo com o valor igual. O
  componente novo fica de fora do texto quando é igual ao raio, e o `toString` do povoado fica o de antes (a `FrotaSemAQuedaTest` o
  imprime na linha da digital);
- os números do mundo escalado (as folgas, as frações, a densidade das plantas): o `PovoadosEscaladosTest`, o `PlantasEscaladasTest` e o
  `SitiosNoMundoEscaladoTest` ([[../arquitetura/08-cidades-e-estradas]], "Os povoados 30% maiores, na área").

## Como usar
- Antes de crescer um tamanho: o grep de quem o lê, e cada leitor numa das três classes. A lista vai junto da proposta.
- O tamanho novo num construtor novo (ou numa escala), o de antes intacto para as digitais.
- Componente novo num record: conferir o `toString` (as linhas das digitais) e o `HashDeAntes` (a reflexão); no mundo de antes, o texto
  tem de sair letra a letra o de antes.
- Os mapas estáticos guardados pela semente (o Carros, a decoração) misturam os dois mundos quando eles têm as mesmas sementes na mesma JVM
  de teste: o mundo escalado e o de antes do mesmo sal não se encontram na mesma classe de teste.

## Os limites
- A regra não decide QUAL leitura o dono quer para a proporção: a J2 usou o raio de antes por padrão do integrador (o pedido, item 3); a
  megalópole da rota nova pode pedir outra (a decisão 7 do escopo G2).
- A densidade pela área vale para o que se espalha pelo disco. O que é UM por cidade E TEM LIMIAR (o hospital, o shopping, o banco)
  fica na proporção: a J2 escolhe os n de antes e as vagas a mais pulam esses tipos (a revisão de 28/11/2026). Na vila, os tipos sem limiar
  (os bombeiros, o galpão, a delegacia) ficam com as vagas a mais: o total cresce ×1,15 a ×1,19 (o medido, não ×1,3) e a mistura
  muda. Na metrópole, só os tipos que já se repetiam na ordem ganham entradas a mais (as 7 da J2).
