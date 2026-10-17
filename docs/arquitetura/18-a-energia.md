---
title: A energia, a rede elétrica morta do mundo de antes (em construção pela frente 1E da atualização de variação)
atualizado: 16/10/2026
cobre: em construção pela frente 1E da atualização de variação — os postes com fio nas rodovias (de metal perto das metrópoles, de madeira perto das vilas), as subestações das cidades, as linhas de alta tensão e a subestação de cada planta industrial (mod Ruínas e mod Carros); hoje só os esboços do commit de reserva, que não mudam nada no mundo
---

# A energia (em construção)

**Em construção pela frente 1E da atualização de variação.** O pedido do dono está em [[../design/01-capitulo-1-ambientacao]], "A
atualização de variação (pedido do dono, 16/10/2026)". O que vai entrar (os regimes dos postes das rodovias e os fios, as subestações das
cidades, as linhas de alta tensão ao longo da rodovia e a subestação de cada planta), as frequências, os nomes, os sais, os canais e os
contratos estão no plano da variação, `docs/design/estudos/variacao/plano.md` (a seção 5.4 e as seções 8 a 10). Tudo ali é proposta do
agente, salvo o que está entre aspas.

## O que existe hoje (o commit de reserva, 16/10/2026)

Só os esboços: as classes compilam e não fazem nada, o mundo gera igual ao de antes e todo teste dá os mesmos números.

| onde | o esboço |
|---|---|
| Ruínas, o pacote `energia` | `SubestacoesDasCidades` (o sal `SAL_SUBESTACAO`, os canais 1960 a 1979), `LinhasDeTransmissao` (o sal `SAL_LINHA`, os canais 1980 a 1999), `SubestacoesDoMundo` e `LinhasDoMundo` (o contrato do plano §8.4; vazios, com o reservado já inscrito no terreno reservado do `DevilsDenRuinas`) e `ObrasDaEnergia` (o passo do `Estrada.place` depois do aterro sanitário; não põe nada) |
| Ruínas | `BlocosDaEnergia` (nenhum bloco ainda); o bloco da 1E no fim do `Material` e os casos dele na `ObrasDaIndustria`, com os blocos provisórios |
| Ruínas, o cliente | `CamadasDaEnergia` (vazio) |
| dev | `IrNaEnergia` (os comandos reservados, nenhum registrado ainda) |

Os postes de hoje (o poste de metal a cada 36 blocos, as juntas do poste e o carro no poste) continuam como estão em
[[08-cidades-e-estradas]] e [[09-os-carros]]; a subestação do distrito industrial, em [[15-a-industria]]. A frente 1E troca este texto pelo
"como funciona" quando entregar.

Vizinhos: [[08-cidades-e-estradas]] · [[15-a-industria]] · [[17-o-lixo-e-o-aterro]] · [[00-mapa]]
