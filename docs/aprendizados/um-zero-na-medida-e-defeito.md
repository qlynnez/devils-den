---
title: Um zero na medida é defeito: todo item novo tem um teste que exige ao menos um no mundo de amostra
atualizado: 14/11/2026
forca: FORTE
tema: build
responde: "os testes passaram, mas não aparece nenhum" · "a medida deu 0" · "o teste de não encostar passou" · "todos verdes e a foto vazia" · "é só raro" · "a variante saiu sem a marca dela"
---

## A regra
Os testes de proteção ("não encosta", "não sobrepõe", "não sai do lote", "é raro") passam com zero itens: nada encosta em nada.
Todo item novo precisa também de um teste que EXIJA ao menos um no mundo de amostra (ou a faixa medida); sem ele, uma regra que
recusa tudo passa verde. Na medida da entrega, um zero não é "raro": é um defeito a explicar antes do build.

## O que foi medido
- **30/10/2026, a frente 2C:** a 1ª medida deu 0 rebocadores em 8 aeroportos (o nariz do avião para a 12 blocos do terminal, e o
  rebocador engatado pede uns 10) e 0 camburões nos bloqueios (a regra "nenhuma reserva",
  [[a-troca-no-lugar-confere-so-o-que-e-novo]]). Os dois passavam por todos os testes de "não encosta". Os consertos: sem lugar na
  frente do nariz, o rebocador fica solto ao lado do avião (7 em 8 aeroportos); o camburão troca 190 de 817 viaturas dos bloqueios.
- **31/10/2026, a frente 2S:** o paiol meio enterrado (10% das bases) saía sem a terra: a receita procurava a entrada do cômodo, que o
  cômodo da base não marca, e a lista das células perto dela ficava vazia, em silêncio. Os testes do paiol passavam, porque nenhum exigia
  a terra; só a foto achou. O conserto: a terra entra por um lado sorteado, e o `Frente2STest` exige a terra em todo paiol enterrado da
  amostra. Na revisão do integrador, o miúdo de entulho ainda não se lia como terra (a ficha pede a rampa até 1/3 do chão): agora a areia
  queimada sobe 2 blocos na beira e desce em meios blocos, e o teste exige em todo paiol enterrado ao menos 3 colunas e a mais alta com
  1,5 bloco ou mais.
- **31/10/2026, a frente 2A:** o painel de palhetas na parede deu zero, e o suspenso escondia o zero na soma: o saguão não tem parede de
  verdade no alto, só pilares e vidro. Agora o painel vai num bloco no pilar em 60% desses casos, antes do suspenso. O telhado do terminal
  também escondia os pendurados (8% antes do conserto).
- **31/10/2026, a frente 3O (o espelho do zero):** o carretel e o pneu gigante saíam em TODAS as minas, contra a regra do dono de nada com
  cara de padrão. O teste da frente passou a cobrar o teto de 80% em cada linha, ao lado do mínimo.
- **06/11/2026, a frente 3D (dois zeros):** os mínimos acusaram "a cadeira de fio e a churrasqueira na laje: 0": a conta da laje
  pedia o TELHADO no alto, e o sobrado tem a LAJE no último andar (a sonda do Volume no y do topo dos prédios da amostra); sem o zero,
  a laje nunca teria nascido. E "o armário aéreo na área de serviço: 0 de 2 lugares": a área de serviço quase só nasce nos
  apartamentos do edifício; o mínimo pede a amostra com o lugar (mais 400 edifícios só para ele), não a troca da chance.
- **10/11/2026, a frente 4A (dois zeros no jogo):** na 1ª rodada, a busca do jogo não achou nenhum medidor de bagagem: ele saiu no
  mundo só depois de ir para os portões (40% deles). E o macaco erguido debaixo da asa deu zero no mundo com a conta dizendo que ele
  estava lá: ia no meio do hangar, e o mundo, sem a asa em cima, o trocava pelo comum. Virou a conta do mundo, pelo plano dos aviões
  ([[a-conta-nao-e-o-mundo]]).
- **10 a 12/11/2026, a frente 4R (dois zeros e um raro):** o terceiro trilho e o extintor dos tanques mediram zero e eram defeito.
  As macas, zero na primeira amostra, eram só raras: 9 barracas.
- **13/11/2026, a autoauditoria final (a fonte vazia):** as fontes da base e da indústria do medidor saíram vazias e as cenas delas
  mediram 0: a caminhada não chega a esses lugares ([[a-caminhada-nao-ve-o-lugar-raro]]).

## Como usar
- Para cada linha nova da frente, ponha um mínimo no teste (">0 no mundo de amostra", ou a faixa da ficha) ao lado dos testes de
  proteção, e o teto quando a ficha pede raridade.
- Item que só tem teto (`<= N`) ou que passa com `== 0 ||` não está provado.
- O mínimo mede também o que DEFINE cada variante (a terra do paiol enterrado, o pano no chão da cortina caída), não só o item: a variante
  que nasce sem a sua marca passa nos testes do item. E cada "onde" da lista se conta à parte: o total de um item esconde o zero de
  um dos lugares (o painel na parede e o suspenso, na 2A).

## Os limites
- O mínimo vale no mundo de amostra do teste; no jogo, a prova é a foto num mundo novo ([[a-conta-nao-e-o-mundo]]).

## De onde veio
[[../arquitetura/09-os-carros]] ("A decoração parte 3, a frente 2C") · o `Frente2CTest` · o `Frente2STest` e o paiol da 2S ([[../arquitetura/16-as-bases-militares]]) · as frentes 2C e 2S no
`docs/design/estudos/decoracao3/LEIA.md`
