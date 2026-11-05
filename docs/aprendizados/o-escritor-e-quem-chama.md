---
title: O escritor de um bloco é quem chama o método que o escreve, não só quem tem o case
atualizado: 05/11/2026
forca: ÚTIL
tema: build
responde: "quem põe este bloco no mundo?" · "troquei o bloco e as bases (o aterro) mudaram junto" · "o mapa de conflitos diz que o arquivo é só meu" · "o método não tem a posição"
---

## A regra
Antes de dizer **quem escreve** um bloco (o plano, o mapa de conflitos, "os N escritores"), procure também **quem chama o método** que o
escreve: o grep da constante do bloco acha o `case`, não os chamadores. Um ajudante compartilhado (o `ObrasDaIndustria.estado`, o
`Mobiliario.estado`) tem chamadores em arquivos de outras frentes; mudar o `case` muda todos eles juntos, e o que o `case` precisa a mais (a
posição, a semente) só chega pelos arquivos deles.

## O que foi visto
17/10/2026, a frente 2G da atualização de variação (o vidro, [[../arquitetura/19-o-vidro]]): o plano contou 4 escritores do vidro pela
constante (`Construcao`, `ObrasDaIndustria`, `ObrasDoMetro`, `Mobiliario`) e deu à 2G "só os casos VIDRO e VIDRO_QUEBRADO" do
`ObrasDaIndustria.estado`. Esse método não recebe a posição e é chamado também pela `ObrasDaBase` (duas vezes), pela
`ObrasDoAterroSanitario` e pela `ObrasDaEnergia` (duas vezes), de outras frentes: o vidro pela posição (o estágio e o ponto de cada
janela) só cabia num método novo com a posição, usado pela indústria; as bases e o aterro ficaram com o painel de antes até o integrador
passar a posição nas cinco chamadas.
- **05/11/2026, a frente 3I:** quem chama decide também ONDE o método roda: o `LixoNasRuas.daCidade` saía antes no chunk sem rua, e
  os ganchos do miolo do parque e do presídio fora da cidade nunca nasceriam; o conserto foi o `Rua3I.semRua` na saída.

## Como usar
- No plano: para cada bloco que muda, `grep` da constante E do método que a devolve; a lista dos chamadores vai no mapa de conflitos.
- O método compartilhado ganha a versão nova AO LADO da de antes (o mesmo nome, mais parâmetros), e a de antes segue igual: os chamadores
  de outra frente passam para a nova no merge, um de cada vez, sem quebrar o build no meio.

## Os limites
- Vale para o código que escreve no mundo (as obras, o mobiliário); a conta pura (o desenho, o Volume) tem os próprios testes de digital.

## De onde veio
A frente 2G da atualização de variação (17/10/2026) · `docs/design/estudos/variacao/plano.md` (§6.1 e §7.2) · vizinhos:
[[a-feature-do-vizinho-escreve-no-chao-de-antes]]
