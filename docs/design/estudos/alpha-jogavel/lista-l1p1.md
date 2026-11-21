# A lista da L1, pacote 1: a rede de segurança e o loot nos fechados

atualizado: 20/11/2026
cobre: a 1ª tarefa do pacote 1 da L1 (a família D-g1): o nível de cada lugar, a chance de cada caso, o vazio por desenho, os 19 guardados
com o papel e o achado de outro papel, o paiol, a troca do baú, a rede de segurança, o que o LootNosMoveisTest confere (o mínimo e o
teto), a medida no jogo, os contratos com o pacote 2 e com a L0, e as perguntas ao integrador

O pedido é a seção "Pacote 1" de `pedidos/L1.md`; o tronco do loot é o `docs/arquitetura/22-o-loot.md` (a L0). Tudo além das palavras do dono é
**PROPOSTA do agente**: os números são de partida, e a medida (o teste e o censo no jogo) acerta.

## 1. O que o pacote faz

1. **A rede de segurança** (no fim do `Mobiliar.construir` de cada chunk, mesmo depois de uma exceção): todo baú, baú com armadilha ou
   barril do jogo que sobrar no chunk vira o GAVETEIRO (o barril, o TAMBOR), com a gravação inteira; o log diz onde e por quê.
2. **A troca escolhe a tabela pelo papel e pelo nível:** o baú da `Construcao` traz `chests/<categoria>` (um dos 14); o móvel que nasce
   no lugar dele grava `chests/<papel>_<nível>` (o papel do achado, a seção 5; o nível da categoria), com a MESMA semente.
3. **O loot nos fechados dos 4 pontos que põem móvel** (o `Mobiliar.por` dos prédios, o `Mobiliar.industria`, o
   `InterioresDaBase.construir`, o `InterioresDoMetro.construir`): um ajudante só, `LootNosMoveis` (conta pura) mais a gravação na ficha;
   o "tem algo?" e a semente saem da semente do mundo e da posição, com os sais da faixa `0xA1FA_11NN` (o pacote 1 de `00` a `7F`):
   nenhum sorteio da decoração anda.
4. **O `LootNosMoveisTest`** (a seção 8).

## 2. O nível do lugar

| lugar | o nível | de onde vem |
|---|---|---|
| o prédio (os móveis do `Interiores` e os de fora dele: a calçada da 3D, da 4A, o térreo da 4D, o macaco do hangar) | o da categoria do tipo | `TabelasDoLoot.nivel(Arquiteto.categoriaDoLoot(tipo))`: T0 casa, sobrado, edifício, esqueleto, muro; T1 o comércio, a torre, a escola, a igreja, o galpão, o terminal, o hangar, a estação, o banco, a oficina; T2 a farmácia, o hospital, o posto de saúde, os bombeiros; T3 a delegacia, o presídio |
| o prédio sem categoria (a praça, o parque, a feira, os tanques, o pórtico, a plataforma, a rotatória) | T1 | PROPOSTA: o serviço público |
| a base militar | T4 | o pedido ("a base militar (T4...)") |
| a indústria (a entrada e os lotes) | T1 | a categoria do galpão |
| o metrô | T1 | PROPOSTA: o serviço público |
| a troca (o baú da Construcao) e a rede | o da categoria do id que o baú trouxe | `TabelasDoLoot.nivel(ResourceLocation)`; o id que não é um dos 14 fica como está |

## 3. A chance (o vazio do móvel inteiro é deste pacote: a Q37)

| caso | a chance de ter a tabela | porquê |
|---|---|---|
| o guardado FECHADO (a seção 4) no prédio e na indústria | **0,20 + 0,15 × o estado** (35% no inteiro, 20% no destruído) | a Q37, "o prédio destruído com menos" |
| na base | a mesma conta, pelo estado da base; a parte bombardeada, o estado 0 (20%) | |
| no metrô | 0,25 | sem estado |
| o paiol LACRADO / ARROMBADO / meio ENTERRADO | 60% / 15% / a da base | o lacrado é o achado bom; o arrombado já foi saqueado |
| o alojamento da partida às pressas | 15% | os soldados levaram o que deu |
| o cômodo da cena saqueada (a sala saqueada, o mercado saqueado, a farmácia saqueada) e a vendinha saqueada | 15% | "15% nos saqueados" |
| o guarda-volumes metade arrombado (as variantes 3 a 5) | a metade da conta | a metade que ficou fechada |
| o COFRE fechado (a variante 4, 1 em 10 cofres) | 80%, com `chests/cofre_fechado` | o raro; nem todo cofre fechado tem algo (nada com cara de padrão) |
| a troca (o baú da Construcao) | a de hoje: ~85% (os 15% saqueados nascem sem tabela, `Construcao.SAQUEADO`, nas Ruínas), também no prédio destruído e no cômodo saqueado | o marcador do desenho; ⚑ FORA da faixa da Q37 (a nota abaixo) |
| a rede | o conteúdo do baú inteiro | |

⚑ **A troca fora da faixa** (a revisão independente da Alpha, 21/11/2026; os céticos confirmaram): a faixa da Q37 (de 20 a 35%; 15% nos
saqueados) vale para tudo o que o `LootNosMoveis` grava (os prédios, a base, a indústria, o metrô, a barricada), mas NÃO para o guardado da
troca: a chance dele mora no `Construcao.SAQUEADO` (~85%), e a linha do `LootNosMoveis` não o alcança. Ele é ~47% dos guardados com loot
de uma metrópole (462 de 989, a medida de 20/11/2026). O destruído tem menos só pela quantidade de baús (o `Arquiteto.guardar`, 0,45 + 0,55
× o estado), não por móvel. Pôr a troca na faixa leva os com loot da metrópole de 989 para ~650 a 700. O código fica até o dono responder
(a pergunta é do integrador).

## 4. O vazio por desenho (nunca com tabela)

- Os estados ABERTO, TOMBADO e QUEBRADO (o arrombado do baú de pé de cama é o QUEBRADO).
- As variantes desenhadas abertas ou arrombadas: o armário de aço 2 (o oliva aberto e revirado) e 3 (o arrombado); o armário de bombeiro 3
  e 4 (os abertos e vazios); o baú de brinquedos 4 a 11 (a tampa aberta); o guarda-volumes 6 a 11 (todo arrombado; 3 a 5, a metade da
  chance); a geladeira de vacinas 1 (entreaberta e vazia); o cofre 0 a 3 (a porta aberta, arrancada, virado de costas, sem o dial).
- O armário de armas ABERTO (as armas à mostra): vazio até as armas de fogo (a resposta 2 do dono, 18/10/2026).

## 5. Os 19 guardados de hoje: o papel e o achado de outro papel

O papel é o do `GuardaDaMobilia` (o pacote 2 é dono dele). **O achado de outro papel** (PROPOSTA, a chance pela posição, um sal só): a
gaveta com os remédios, o facão no alto do guarda-roupa; dá a variedade e enche os 25 papel × nível (sem ele, a ARMA de T0 a T2 e o
REMÉDIO de T0 e de T4 ficariam sem nenhum móvel: o zero que o teste reprova).

| id | o nome | o papel | o achado de outro papel | onde (os principais) | o vazio por desenho |
|---|---|---|---|---|---|
| `geladeira` | a geladeira | COMIDA | — | a cozinha, a quitinete; a obra | o ABERTO, o TOMBADO |
| `armario_de_cozinha` | o armário de cozinha | COMIDA | REMÉDIO 15% (a caixinha de remédios) | a cozinha, o bar, o restaurante, o refeitório | o ABERTO, o TOMBADO |
| `geladeira_de_bebidas` | a geladeira de bebidas | COMIDA | — | o mercado, a vendinha, o bar, a lanchonete | o ABERTO, o TOMBADO |
| `guarda_roupa` | o guarda-roupa | ROUPA | ARMA 8% (o facão no alto) | o quarto, a loja de roupa, a quitinete | o ABERTO, o TOMBADO |
| `armario_de_aco` | o armário de aço | ROUPA | ARMA 6% (o do segurança) | o escritório, a escola, o shopping, a cela, o alojamento, o vestiário | o ABERTO, o TOMBADO; as variantes 2 e 3 |
| `armario_de_bombeiro` | o armário de bombeiro | ROUPA | ARMA 15% (o facão de mato do resgate) | os bombeiros; o vestiário da fábrica | o ABERTO, o TOMBADO; as variantes 3 e 4 |
| `bau_de_pe_de_cama` | o baú de pé de cama | ROUPA | REMÉDIO 15% (o kit do soldado) | o alojamento da base | o ABERTO, o QUEBRADO, o TOMBADO |
| `guarda_volumes` | o guarda-volumes | ROUPA | — | o saguão e a restituição do terminal | as variantes 6 a 11 (3 a 5: a metade) |
| `armario_de_armas` | o armário de armas | ARMA | — | a delegacia, o presídio, o paiol, o alojamento, a sala de rádio | o ABERTO (as armas à mostra), o TOMBADO |
| `cofre_arrombado` | o cofre | ARMA (o fechado: `cofre_fechado`) | — | a diretoria, a agência, a vendinha, o estoque | as variantes 0 a 3 |
| `armario_de_remedios` | o armário de remédios | REMÉDIO | — | a farmácia, a recepção, a enfermaria, o hospital | o ABERTO, o TOMBADO |
| `carrinho_de_emergencia` | o carrinho de emergência | REMÉDIO | — | a enfermaria, o hospital | o TOMBADO |
| `geladeira_de_vacinas` | a geladeira de vacinas | REMÉDIO | — | a farmácia, o laboratório | a variante 1; o TOMBADO |
| `gaveteiro` | o gaveteiro | GERAL | REMÉDIO 15% (a gaveta dos remédios) | o quarto, a sala, o banheiro, a igreja, os caixas | o ABERTO, o TOMBADO |
| `criado_mudo` | o criado-mudo | GERAL | REMÉDIO 20% | o quarto | o ABERTO, o TOMBADO |
| `arquivo_de_aco` | o arquivo de aço | GERAL | — | o escritório, a delegacia, o hospital, a torre | o ABERTO, o TOMBADO |
| `bau_de_brinquedos` | o baú de brinquedos | GERAL | — | o quarto de criança | as variantes 4 a 11; o TOMBADO |
| `bancada_de_ferramentas` | a bancada de ferramentas | GERAL | ARMA 10% (o facão na bancada) | o galpão, a oficina, a garagem, a indústria, o hangar | — (não tomba) |
| `tambor` | o tambor | GERAL | COMIDA 15% (o tambor de mantimentos) | o galpão, a indústria, a base, o hangar | o TOMBADO |

**O papel pelo cômodo:** no PAIOL da base, todo guardado é ARMA (o pedido: "o paiol e o armário de armas fechado dão espadas e armaduras").

**Os guardados novos do pacote 2** (os de tamanho 5, 9, 18 e 27) entram sozinhos no ajudante: todo móvel com a ficha (o `GuardaDaMobilia`
diz GUARDADO) põe a tabela do papel dele, com a mesma chance; o vazio por desenho deles é a lista que o pacote 2 manda (a seção 10).

## 6. A rede de segurança

- No fim do `Mobiliar.construir` de cada chunk (um `finally`: também depois de uma exceção), os blocos com ficha do chunk
  (`ChunkAccess.getBlockEntitiesPos()`, com a ficha pendente "DUMMY" da geração); todo `ChestBlock` (o baú e o com armadilha) vira o
  GAVETEIRO virado como ele; todo `BarrelBlock`, o TAMBOR. O estado pela posição (INTEIRO ou GASTO, nunca tombado).
- A gravação inteira (`Mobiliar.paraOGuardado`: a tabela e a semente, ou os itens, e o nome), com a tabela trocada como na troca (GERAL
  do nível do id).
- O log, uma linha por baú: o lugar, o bloco, o móvel e o porquê: "a troca falhou ali", "a troca do chunk caiu numa exceção" ou "fora dos
  guardados do desenho".
- Medida: 0 na amostra é o esperado (a troca de hoje não deixou baú nas amostras da L0); o teste prova a conta pura (o baú vira o
  gaveteiro, o barril o tambor, o rumo, a gravação inteira).

## 7. As variações (nada com cara de padrão)

O "tem algo?" sai de um dado da posição (cada móvel o seu); a semente da tabela também (nunca 0); o achado de outro papel, de um dado à
parte; a mesma posição dá sempre a mesma resposta (o chunk gerado de novo é igual). Nenhuma chance é 0 nem 100%: o fechado vazio existe
em todo lugar, e o cofre fechado vazio também.

## 8. O que o `LootNosMoveisTest` confere (o mínimo e o teto)

A amostra sem o jogo: os prédios de cada tipo (o `InterioresTest.predio` e o `Arquiteto.projetar`, com a troca dos baús), as bases dos 3
portes, as obras da indústria, o metrô de mentira do `InterioresDoMetroTest`.

| o quê | o mínimo | o teto |
|---|---|---|
| os 25 papel × nível: os móveis com a tabela na amostra | 1 em cada | — |
| o aberto, o tombado, o quebrado e a variante aberta com a tabela | — | 0 |
| a fração dos fechados com a tabela, por caso da seção 3 | a conta − 3 pontos | a conta + 3 pontos |
| o cofre fechado com o `cofre_fechado` | 70% | 90% |
| o cofre arrombado com tabela | — | 0 |
| os guardados com a tabela por casa (a média; a troca e os do `Interiores`) | 0,5 | 8 |
| todo id gravado é da `TabelasDoLoot` e o menor dele cabe nos lugares do móvel | — | — |
| a mesma resposta duas vezes; a semente nunca 0; a resposta não depende da ordem | — | — |
| o sorteio do cômodo intacto: a lista dos móveis igual antes e depois do ajudante; as digitais da decoração exatas (o trem) | — | — |
| a rede (conta pura): o baú vira o gaveteiro, o barril o tambor, virado como ele, com a gravação inteira e a tabela trocada | — | — |

## 9. A medida no jogo (o mundo `teste_alpha_l1p1`, a semente 20261003)

- O censo da L0 (`/dd loot censo`) numa metrópole e numa vila: **0 baús do jogo**; os guardados com tabela (a L0 mediu 462 de 2.821 na
  metrópole, raio 256) sobem para a conta da seção 3.
- O leitor das regiões (um script do lab, sem o jogo, pelo save): os guardados por tabela (os 25 e o cofre), e os blocos com ficha por
  chunk (a mediana, o p99, o máximo; o alarme acima de ~128).
- A base militar e o metrô: o censo perto deles.

## 10. Os contratos

- **Com o pacote 2:** o papel e a ficha vêm do `GuardaDaMobilia` (deles); o ajudante não lê o tamanho (toda tabela da L0 cabe em 5). Eles
  mandam, para cada guardado novo, as variantes desenhadas abertas ou arrombadas (o vazio por desenho); sem a lista, só o estado ABERTO,
  TOMBADO e QUEBRADO esvaziam. **Os sais:** o pacote 1 tira de `0xA1FA_1100` a `0xA1FA_117F`; o pacote 2, de `0xA1FA_1180` a `0xA1FA_11FF`.
- **Com a L0:** só os ids da `TabelasDoLoot` (nenhum à mão; nenhuma tabela nova). O censo por id seria bom no `/dd loot censo` (a família
  da L0); até lá, o leitor das regiões.
- **O metrô:** hoje nenhum móvel do metrô é guardado (o `InterioresDoMetro` e o `Metro3I` põem os miúdos, a caixa de papelão, o objeto
  perdido e o colchão): o loot do metrô vem dos vasculháveis do pacote 2; o gancho do pacote 1 fica pronto para o guardado que entrar lá.

## 11. As perguntas ao integrador

1. **A barricada da 3I** (`Rua3I.barricada`: a geladeira e o guarda-roupa de pé na pista, 65% deles): PROPOSTA, entram com 20% (o
   ajudante, T0). O `Rua3I` é fora da D-g1: posso tocar nele, ou fica vazio com o porquê?
2. **O achado de outro papel** (a seção 5): sem ele, a ARMA de T0 a T2 e o REMÉDIO de T0 e de T4 ficam sem móvel.
3. **O turno interrompido da 3I** (1 em 8 distritos) põe de pé o tombado depois do `Mobiliar.industria`: ele fica vazio (a decisão do loot
   é a do lugar). Fica assim?
