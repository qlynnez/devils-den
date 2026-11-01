---
title: O cubo de um modelo embutido mora num subgrupo do acessório; "é acessório?" se pergunta pela cadeia de grupos, não pelo nome do grupo dele
atualizado: 31/10/2026
forca: FORTE
tema: arte
responde: "embuti a bicicleta (a moto, outro modelo) num acessório do carro" · "o teto afundado do carro mudou sem eu mexer no teto" · "a ficha (o afunda, o perfil) mudou com um acessório novo" · "o acessório amassou junto com a lataria"
---

## A regra
- No `lab/`, o acessório é o grupo `extra_<nome>` e TUDO o que está debaixo dele, também os subgrupos (os grupos girados de um modelo
  embutido: o garfo da moto, os tubos da bicicleta, as cintas). Quem pergunta "este cubo é de um acessório?" pergunta pela CADEIA de pais
  do grupo do cubo (`m.pais`), até achar um `extra_` ou chegar no `carro`; o `c["grupo"].startswith("extra_")` só vê o cubo que mora direto
  no grupo do acessório.
- O jogo e as fichas já fazem assim (o `extra_de` do `lab/tipos_java.py`, o `ModeloDoCarro` monta a hierarquia); o que olhava só o nome
  eram os amassados (`lab/amassados.py`: o `zonear` dos 4 carros do começo, a altura da lataria e a meia largura), consertados com o
  `de_acessorio`.
- Mexeu num modelo com acessório novo: rode o `python lab/tipos_java.py TIPO` e compare a ficha com a de antes linha a linha: além dos
  `.extras` e dos trechos novos do perfil (os que têm o bit), nada pode mudar (o `afunda`, as formas, o perfil da base).

## O que foi medido
17/10/2026, a atualização de variação, a frente 1V ([[../arquitetura/09-os-carros]], "A atualização de variação"): a bicicleta do tipo
BICICLETA embutida no teto do hatch, do sedã e da picape dupla (`lab/veiculos/_carga_no_carro.py`, `embutir`), com os grupos dela debaixo do
`extra_teto_bicicleta`.
- **Antes do conserto:** o `zonear` viu os cubos dos subgrupos da bicicleta como lataria em cima do teto: eles entraram na zona "teto" e
  ganharam as formas amassadas (o teto afundado com a bicicleta dentro), e a altura da lataria passou a ser a do guidão da bicicleta. A ficha
  saiu outra sem ninguém mexer no teto: o `afunda` do hatch e do sedã de 3 para 4 px, o da picape dupla de 2 para 0; a picape (com a moto
  embutida na caçamba) ia de ~830 para 1.356 cubos (as motos duplicadas nas formas).
- **Depois** (o `de_acessorio` nos quatro lugares do `amassados.py`): as fichas de antes iguais (o `afunda` 3, 3, 2 e 1), só com os
  acessórios novos; a picape com 832 cubos.
- **31/10/2026, a frente 3C (o bit 24):** o bit de cada acessório é a ordem alfabética, e o acessório novo vem depois dos de antes; nenhum
  chega ao bit 24 (o `AvioesBaseTest`). O vagão do metrô tinha 20 acessórios: a 3C ficou com 4 e pôs as outras variações nas peças que
  faltam da base 9, que não gastam bit.

## Como usar
- Ao embutir um modelo (ou criar um subgrupo girado) dentro de um acessório, procure no `lab/` os `startswith("extra_")` que olham o
  grupo do cubo e troque pela cadeia.
- O perfil do acessório com subgrupos girados vem do próprio modelo (o alto dos cubos não girados, a regra do `CarrosTest`:
  `m.perfil_extras`): a conta do `tipos_java.py` não gira os grupos.

## Os limites
- O `lab/previa_carros.py` esconde o acessório pelo nome do grupo dele, e o desenho esconde os filhos junto: ali o nome basta.

## De onde veio
`lab/amassados.py` (de_acessorio, zonear) · `lab/veiculos/_carga_no_carro.py` (embutir, alto_sem_giro) · `lab/tipos_java.py` (extra_de,
o perfil_extras do modelo) · `lab/gera_carros.py` (_teto) · [[../arquitetura/09-os-carros]]
