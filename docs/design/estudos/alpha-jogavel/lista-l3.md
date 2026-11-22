# A lista da L3: os blocos das Ruínas que guardam

atualizado: 21/11/2026
cobre: a 1ª tarefa da frente L3 (as Ruínas guardam): a tabela dos 23 candidatos (o id, onde nasce, as formas, guarda ou não e por quê), a tabela e a chance de cada forma que guarda, a forma aberta ou a marca no anexo, os grupos de vários blocos (a porta do contêiner, a banca de jornal, a caçamba de entulho, o guichê), o cuidado contra o abuso (o bloco posto pelo jogador) e o que os testes conferem

> O que está aqui é **PROPOSTA do agente** (as decisões de cada forma, as chances, os grupos), salvo as palavras do dono:
> "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter loot" (`docs/design/03-alpha-jogavel.md:74-75`)
> e "A gente vai puramente trabalhar com espadas, armadura e comida" (`:79`). A regra do pedido (`pedidos/L3.md` 4.1): **guarda** se o bloco
> teoricamente guarda um item; **não guarda** só pela razão do desenho (o nome diz vazio, o líquido, o aberto que mostra o vazio, o saqueado
> desenhado). A fonte, para o código, é a classe `com.devilsden.ruinas.guardam.CandidatosDasRuinas` (a mesma tabela, em dados); o
> `CandidatosDasRuinasTest` confere esta lista contra ela.

## 1. A regra de todos

- **O clique:** o `use` (o `UseBlockCallback` da Fabric API, numa classe à parte: nenhum `Blocos*.java` muda) chama o `Vasculhar` da L0 com
  a tabela e a chance da forma. Solta até 3 pilhas uma vez; depois, a forma aberta do desenho, ou a marca no anexo do chunk onde o desenho
  não tem a aberta.
- **A chance** é a do lugar ("há algo aqui?"); a tabela tem o vazio dela por dentro (`lista-l0.md` 5: arma 27%, comida 6%, geral 35%, lixo
  75%, entulho 92%, roupa 41%, carga 0%). **O medido vale** (o `/dd loot ruinas contar` e a rodada).
- **O mesmo achado no mesmo lugar:** a semente é a do mundo e da posição (a da L0). No bloco de vários (a porta do contêiner, a banca de
  jornal, a caçamba de entulho, o guichê), o sorteio é no bloco-chave do grupo: clicar em qualquer pedaço dá o mesmo achado, uma vez.
- **Contra o abuso:** o lugar onde o JOGADOR põe um bloco vasculhável nasce marcado como já revirado. Sem isso, quebrar a caixa aberta e
  pô-la de novo (o item põe a forma 0, a fechada) daria o loot outra vez. A marca é a central do `Vasculhar` (a L0, desde o `86a3e79f`: o
  gancho de colocação para a tag inteira dos vasculháveis, de todos os mods; a ressalva da L3 de 20/11/2026, a decisão (b) do integrador).
  Nos grupos (a banca de jornal, a caçamba de entulho, o guichê, a porta do contêiner), a chave do grupo cai fora do lugar posto: o
  `revirar` confere o grupo inteiro (se qualquer bloco dele tem a marca, "já revirado") e, ao vasculhar, marca o grupo inteiro (a revisão
  independente de 21/11/2026, o achado confirmado pelo cético; o `GameTestsL3` pelo caminho do item na banca, na caçamba e no guichê; a
  porta do contêiner, pelo `setBlock` e o `revirar` direto). Só o que a geração pôs guarda.
- **Não vasculha:** o espectador; quem agacha com item na mão (como o jogo faz com o `use`); a mão de trás.
- **O som** (provisório, até a S0): o som de bater do próprio bloco (o material dele) no lugar vasculhado. O contrato é da S0.
- **As digitais:** nenhuma geração muda (o clique só existe no jogo; as formas abertas já estão desenhadas).

## 2. Os 23 candidatos

"Lugar" = onde nasce (o arquivo que põe). As tabelas são da `TabelasDoLoot` (`vasculhar/<papel>`, `vasculhar/lixo`,
`vasculhar/entulho`, `carga/mercadoria`). "Depois" = a forma aberta que o vasculhar põe, ou "marca" (o anexo do chunk).

| # | id (`devilsden_ruinas:`) | lugar | as formas | decisão | tabela | chance | depois |
|---|---|---|---|---|---|---|---|
| 1 | `conteiner` | as pilhas do pátio de carga (45%) e do pórtico (`Construcao.java:529-566`), a indústria (`Desenhos.java:1519-1537`) | PARTE: lado, porta, aberta (18% das portas, `PrediosDaFerrovia.java:143`) | **guarda** a PORTA (a fechada, 2 × 2 por contêiner); não: o lado (é a chapa), a aberta (o escuro de dentro: o aberto é o vazio) | `carga/mercadoria` (o `Vasculhar` corta em 3 pilhas, `lista-l0.md` 2.3) | 10% por porta | as 4 da porta passam à ABERTA, e a marca |
| 2 | `caixa_militar` | as bases, a campanha, o acampamento (`militar/`), o paiol lacrado (`InterioresDaBase.java:536-545`), o abrigo do metrô (`Metro3I.java:252`) | FORMA: 0 fechada, 1 aberta com a palha, 2 a tampa no chão, 3 arrombada, 4 desmanchada | **guarda** a 0; não: 1 a 4 (o aberto mostra o vazio) | `vasculhar/arma` | 35% | a 1 (aberta com a palha) |
| 3 | `cunhetes_vazios` | as bases, o paiol (`InterioresDaBase.java:525`, `:545`) | FORMA 0 a 4 | **não guarda:** o nome e o desenho dizem vazias (as latas de munição vazias, `BlocosMilitares.java:133`) | — | — | — |
| 4 | `equipamento_de_soldado` | os quartos da base (`InterioresDaBase.java:469`, `:493`) | FORMA: 0 a mochila de pé, 1 de bruços, 2 o saco de lona, 3 o capacete de boca para cima, 4 de lado, 5 de piloto | **guarda** 0 e 1 (a mochila fechada) e 2 (o saco de lona); não: 3 a 5 (o capacete é a peça: não guarda nada; o de boca para cima mostra o vazio) | 0 e 1 `vasculhar/arma`; 2 `vasculhar/roupa` | 20%; 25% | marca (o desenho não tem a mochila aberta) |
| 5 | `galoes` | as bases, a campanha | — (só a FACING) | **não guarda:** é líquido (o galão de combustível) | — | — | — |
| 6 | `gavetas_do_cofre` | o cofre do banco, a parede de fora e a do fundo (`PrediosDoComercio.java:126-137`) | — (a textura: 16 portinhas, ~70% abertas e vazias, ~30% fechadas com a fechadura, `lab/gera_comercio.py:178-200`) | **guarda:** as portinhas FECHADAS da textura (o raro do banco); as abertas são o vazio | `vasculhar/geral` | 8% por bloco | marca |
| 7 | `porta_do_cofre` | o banco | PARTE 0 a 3 (o disco 2 × 2) | **não guarda:** é a porta (redonda, aberta a 90°); o de dentro do cofre são as gavetas | — | — | — |
| 8 | `caixa_eletronico` | a fachada do banco | FORMA: aberto, arrancado; METADE | **não guarda:** o desenho é o cofre vazio (a porta arrancada da dobradiça, ou a frente toda arrancada) | — | — | — |
| 9 | `porta_objetos` | a porta giratória do banco (`Obras4R.java:287`, 50% aberto) | ESTADO: 0 fechado, 1 aberto (as portinholas a 90°, o miolo vazio: `lab/r4_cidade.py:255-266`) | **guarda** o 0; não: o 1 (o aberto é o vazio) | `vasculhar/geral` | 25% | o 1 |
| 10 | `gaiola_de_botijoes` | o posto (45%), o mercado (10%) (`Obras4R.java:49`) | PARTE 0 e 1, ESTADO 0 a 5, COR | **não guarda:** o conteúdo são os botijões desenhados (a cheia, a metade) ou nada (a vazia, a aberta, a tombada, a amassada); o botijão não é loot da Alpha | — | — | — |
| 11 | `lixeira_suspensa` | a calçada das casas (`ColetaNoChunk.java:105-107`; cheia em 35%, nunca a só o poste, `PontosDeColeta.java:610`) | ESTADO (inteira, torta, caída, só o poste), FERRUGEM, CHEIA | **guarda** a CHEIA (a sacola dentro), em qualquer estado; não: a vazia (o cesto aramado mostra o vazio) | `vasculhar/lixo` | 60% | CHEIA falsa (a sacola sai) |
| 12 | `lixeira_de_grade` | idem | idem | **guarda** a CHEIA, como a suspensa (o cesto de grade retangular) | `vasculhar/lixo` | 60% | CHEIA falsa |
| 13 | `lixeira_com_tampa` | idem | idem | **guarda** a CHEIA, como a suspensa (o cesto com a tampa de chapa) | `vasculhar/lixo` | 60% | CHEIA falsa |
| 14 | `cacamba_de_lixo` | a calçada e a rua do comércio (`ColetaNoChunk.java`) | ESTADO: inteira, gasta (a tampa entreaberta), tombada (a tampa no chão), sem a tampa | **guarda** a inteira e a gasta (a tampa fechada ou quase); não: a tombada e a sem tampa (a boca mostra o dentro escuro e vazio: `lab/gera_coleta.py:193-201`, `:300-315`) | `vasculhar/lixo` | 60% | marca |
| 15 | `cacamba_de_entulho` | a obra, na calçada (`ColetaNoChunk.java:79-89`) | PARTE 0 a 5 (3 × 2), COR, ESTADO: 0 cheia, 1 metade, 2 vazia, 3 tombada, 4 furada | **guarda** 0, 1, 3 e 4 (o entulho à mostra, `lab/gera_rua_3r.py:679-693`); não: a 2 (vazia, o fundo enferrujado) | `vasculhar/entulho` (quase sempre nada) | 50% por caçamba | marca (no bloco-chave) |
| 16 | `tambor` | os postos, as borracharias, a indústria, os aeroportos, a rua (19 arquivos) | — (sem estado) | **não guarda:** o tambor de óleo é líquido | — | — | — |
| 17 | `contentor_ibc` | a indústria | FORMA 0 a 4 | **não guarda:** o desenho diz vazio (o tanque de 1.000 L; líquido; `BlocosDaIndustria.java:54`) | — | — | — |
| 18 | `bombona` | a indústria | FORMA, VARIANTE (a cor) | **não guarda:** o desenho diz vazia (o barril de 200 L; líquido) | — | — | — |
| 19 | `latao_de_leite` | o estrado da porteira (`CercaDaRodovia.java`) | FORMA 0 a 3 | **não guarda:** o desenho diz vazio (o latão de leite; líquido) | — | — | — |
| 20 | `banca_de_jornal` | a rua (`Sinalizacao.java:1599-1636`: fechada 32%, aberta 30%, arrombada 16%, queimada 11%, armação 11%) | PARTE 0 a 6 (3 × 2 por 2 de alto; a 6 a porta no chão), CIMA, ESTADO, COR | **guarda** a FECHADA (as portas abaixadas) e a QUEIMADA (fechada; o fogo levou quase tudo); não: a aberta e revirada, a arrombada, a só armação | `vasculhar/geral` | 40% a fechada; 10% a queimada | a fechada: as 12 passam à ABERTA, e a marca; a queimada: marca |
| 21 | `banca_da_feira` | a feira (`ComercioNaConstrucao.java:56-66`: podre 38%, seca 27%, vazia 20%, balança 15%; a tombada e os caixotes no chão à parte) | FORMA: podre, seca, vazia, balança, tombada, chão | **guarda** a SECA e a BALANÇA (as frutas secas: comida) e a PODRE, a TOMBADA e a do CHÃO (a fruta podre: o lixo); não: a VAZIA (o fundo dos caixotes à mostra) | seca e balança `vasculhar/comida`; podre, tombada, chão `vasculhar/lixo` | seca 30%, balança 20%; podre 40%, tombada e chão 30% | a seca passa à VAZIA; as outras, marca |
| 22 | `maquina_de_bilhetes` | o metrô | CIMA, ESTADO (inteira, tela estilhaçada, arrombada com o cofre vazio, tombada, sem a frente), COR | **não guarda:** o de dentro é o bilhete e a moeda (papel e dinheiro, fora do loot da Alpha); a arrombada mostra o cofre vazio | — | — | — |
| 23 | `guiche` | a bilheteria do metrô (`PlanoDoMetro.java:1128-1131`, `:1642-1645`: inteiro 40%, trincado 35%, sem o vidro 25%) | CIMA (2 de alto), ESTADO: 0 inteiro, 1 trincado, 2 sem o vidro | **guarda** o 0 e o 1 (a concha do troco e o balcão atrás do vidro: o que o bilheteiro deixou, raro), no bloco de baixo; não: o 2 (a bilheteria aberta e revirada) | `vasculhar/geral` | 10% | marca (no de baixo) |

**Em números:** 23 candidatos; **13 guardam** (o contêiner, a caixa militar, o equipamento do soldado, as gavetas do cofre, o
porta-objetos, as 3 lixeiras, as 2 caçambas, a banca de jornal, a banca da feira e o guichê; em cada um, só as formas da tabela) e **10 não
guardam** (os cunhetes vazios, os galões, a porta do cofre, o caixa eletrônico, a gaiola de botijões, o tambor, o IBC, a bombona, o latão de
leite e a máquina de bilhetes). Diferenças da proposta do pedido: nenhuma de decisão por id; dentro dos ids, a banca de jornal QUEIMADA guarda
(fechada, chance baixa), a banca da feira se divide pela fruta desenhada (a seca é comida; a podre, o lixo) e o saco de lona do soldado é
ROUPA.

## 3. Os grupos de vários blocos

- **A porta do contêiner (2 × 2):** a porta é a ponta do contêiner (2 de largura e 2 de altura; as partes em `Conteiner.java:34`). O
  bloco-chave é o de baixo à esquerda; clicar em qualquer um dos 4 (pela face da porta) solta uma vez e abre os 4. ⚑ 21/11/2026, a regra
  (a decisão do integrador; a 4ª onda da revisão): a porta sai da VOTAÇÃO do próprio contêiner (o `PortaDoConteiner`). Dos 4 quadrados
  2 × 2 que contêm o bloco clicado, a porta é o único INTEIRO (os 4 blocos a porta FECHADA, virada para o mesmo lado e da mesma cor) que a
  votação confirma: na fatia da porta e nas do corpo atrás dela, cada linha e cada coluna do quadrado vota pelo trecho seguido de blocos da
  mesma frente e da mesma cor, sem a marca (o bloco posto pelo jogador e a porta já revirada ficam fora); o trecho par vota a favor ou
  contra, o ímpar não vota; passa com 3 votos a mais a favor do que contra nas duas direções. Qualquer outra coisa é "já revirado", que não
  marca nada: a porta quebrada ou aberta, e a dúvida (nenhum ou dois quadrados, sem o corpo atrás). Assim a porta intacta de um contêiner
  gerado sorteia uma vez mesmo com o jogador mexendo em volta (o chão cavado debaixo do corpo, os blocos de contêiner encostados no corpo, o
  corpo do vizinho quebrado em parte do comprimento; e o D16 e o D24 da 3ª onda), a quebrada nunca, e na dúvida vem o "já revirado", nunca o
  quadrado atravessado. O limite, que nenhuma regra sem um dado no próprio bloco fecha, tem duas formas. Dos dois lados: as colunas de fora
  dos vizinhos da mesma cor destruídas no comprimento inteiro, a porta inclusive, deixam o que sobra igual a contêineres inteiros deslocados
  de 1, e os deslocados sorteiam. De um lado só, e sem precisar da porta (a 4ª reverificação): a camada de fora do CORPO do contêiner da
  ponta do trecho, tirada no comprimento do corpo (10 blocos no contêiner de 6, 22 no de 12: a camada de cima do topo da pilha, ou a coluna
  de fora do último da fileira), cala as fatias do corpo dele, e dá "já revirado" toda porta intacta da mesma classe nesse trecho cujo corpo
  fica TODO ao lado do corpo do da ponta (a pilha inteira da mesma cor; de lado, o vizinho com a porta no mesmo plano e o comprimento igual
  ou menor, ou com a porta dentro do corpo do da ponta), mesmo as que nem encostam no estrago, enquanto o estrago ficar. O alcance é pelas
  fatias: o vizinho cujo corpo passa do corpo do da ponta (a porta noutro plano, ou o mais comprido) segue sorteando, porque as fatias fora
  do corpo do da ponta votam por ele (cortado o de 12, os dois param). Com a camada seguinte também tirada, as outras voltam a sortear; a da
  ponta perde o sorteio de vez. No jogo não há bloco de volta: o posto nasce marcado e não vota (com 9 dos 10 blocos tirados, todas ainda
  sorteiam). É com essa ressalva que vale a garantia "com o corpo do vizinho quebrado". O mesmo preço aparece no pátio muito destruído (com
  15% ou mais de todo bloco em volta, de 0,03 a 1,05% das portas intactas ficam sem sortear enquanto o estrago ficar como está; a medida no
  doc 22). Nunca sai loot a mais: cada sorteio gasta 4 portas fechadas sem marca.
- **A banca de jornal (3 × 2 por 2 de alto):** as partes 0 a 2 na frente, da esquerda (o anti-horário da FACING) para a direita, e 3 a 5
  atrás (`Sinalizacao.java:1599-1601`); o bloco-chave é a parte 1 de baixo; o loot sai pela frente.
- **A caçamba de entulho (3 × 2):** as partes como a banca (`PontosDeColeta.java:121-147`); o bloco-chave é a parte 1; o loot sai por cima.
- **O guichê (2 de alto):** o bloco-chave é o de baixo (CIMA falso).

## 4. O que os testes conferem

- `CandidatosDasRuinasTest` (as Ruínas, sem o jogo): os 23 ids, cada um com a decisão e a razão (nenhuma vazia); cada forma que guarda com a
  tabela que existe na `TabelasDoLoot` e com o menor de 3 ou a carga, a chance entre 0 e 1; a tag `vasculhaveis.json` é exatamente a lista dos
  que guardam; esta lista (a tabela da seção 2) bate com a classe.
- `GameTestsL3` (no trem): para cada id que guarda, as propriedades e os valores da classe existem no bloco de verdade; o clique solta uma
  vez e passa à forma aberta (a caixa militar, o porta-objetos, a lixeira, a banca da feira); a marca no anexo nos sem forma aberta (as
  gavetas: o 2º clique "já foi revirado", o chunk marcado para salvar); a porta do contêiner abre os 4 com um sorteio só; a banca de jornal
  abre as 12; o bloco posto pelo jogador nasce marcado. Desde a 4ª onda (21/11/2026), a porta do contêiner em cada cenário de borda da 3ª
  reverificação (o corpo de fora do vizinho quebrado, o túnel, os blocos postos encostados e os que nem votam, os corpos de fora na mesma
  altura, o chão cavado, o corpo de baixo trocado por terra) e o pátio inteiro da mesma cor, 4 sorteios, um por porta.
- `PortaDoConteinerTest` e `VarreduraDaPortaTest` (as Ruínas, sem o jogo): a escolha da porta pela votação, os mesmos cenários e as duas
  formas do limite e o alcance do de um lado só (26 casos); a medida da regra, a vantagem de 3 ao lado da maioria simples e da de 2 (a
  tabela no doc 22).
- A rodada `alpha-l3` (o mundo `teste_alpha_l3`, a semente 20261003): a caixa militar numa base, a lixeira cheia numa calçada, a banca da
  feira e a porta de um contêiner do pátio (a foto antes e depois, de perto, a 3 blocos); o contêiner sobrevive ao chunk descarregar e
  voltar; o `/dd loot censo` da L0 e o `/dd loot ruinas contar` numa metrópole.
