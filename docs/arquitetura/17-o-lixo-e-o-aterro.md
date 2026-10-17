---
title: O lixo e o aterro sanitário (em construção pela frente 1L da atualização de variação)
atualizado: 16/10/2026
cobre: em construção pela frente 1L da atualização de variação — as lixeiras de metal na frente das casas, as caçambas verdes do comércio, o lixo novo das calçadas e o aterro sanitário regional (mod Ruínas e mod Decoração); hoje só os esboços do commit de reserva, que não mudam nada no mundo
---

# O lixo e o aterro sanitário (em construção)

**Em construção pela frente 1L da atualização de variação.** O pedido do dono está em [[../design/01-capitulo-1-ambientacao]], "A
atualização de variação (pedido do dono, 16/10/2026)". O que vai entrar (as lixeiras, as caçambas, o lixo novo das calçadas e o aterro
sanitário, regional, só nas metrópoles), as frequências, os nomes, os sais, os canais e os contratos estão no plano da variação,
`docs/design/estudos/variacao/plano.md` (a seção 5.3 e as seções 8 a 10). Tudo ali é proposta do agente, salvo o que está entre aspas.

## O que existe hoje (o commit de reserva, 16/10/2026)

Só os esboços: as classes compilam e não fazem nada, o mundo gera igual ao de antes e todo teste dá os mesmos números.

| onde | o esboço |
|---|---|
| Ruínas, `cidade/PontosDeColeta` | o plano das lixeiras e das caçambas (o contrato do plano §8.1); o sal `SAL_COLETA` e os canais 1900 a 1919; por enquanto, nenhum ponto |
| Ruínas, `estrada/ColetaNoChunk` | o passo do `Estrada.place` depois do mobiliário das ruas e antes das peças dos bloqueios; por enquanto, não põe nada |
| Ruínas, o pacote `residuos` | `AterrosSanitarios` (o sal `SAL_ATERRO_SANITARIO`, os canais 1920 a 1959), `AterrosSanitariosDoMundo` (o contrato do plano §8.2; vazio, com o reservado já inscrito no terreno reservado do `DevilsDenRuinas`) e `ObrasDoAterroSanitario` (o passo do `Estrada.place` depois dos presídios; não põe nada) |
| Ruínas | `BlocosDaColeta` e `BlocosDoAterroSanitario` (nenhum bloco ainda); o bloco da 1L no fim do `Material` e os casos dele na `ObrasDaIndustria`, com os blocos provisórios |
| Ruínas, o cliente | `CamadasDoLixo` (vazio) |
| dev | `IrNaColeta` e `IrNoAterroSanitario` (os comandos reservados, nenhum registrado ainda) |

A frente 1L troca este texto pelo "como funciona" quando entregar.

Vizinhos: [[14-a-decoracao]] (o lixo das calçadas de hoje) · [[08-cidades-e-estradas]] · [[18-a-energia]] · [[00-mapa]]
