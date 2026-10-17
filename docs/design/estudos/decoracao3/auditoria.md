# A auditoria da decoração parte 3 (o sistema e o resultado)

atualizado: 17/10/2026
cobre: o sistema de auditoria das ideias da decoração parte 3 (o inventário, as 8 equipes, o juiz, a contagem por rodada, a regra de parada, a lista) e o resultado da rodada 1: os propostos por equipe, os aceitos, os fundidos e os rejeitados por motivo, os exemplos de cada motivo, as notas, se as ideias secaram e, com honestidade, se a meta de 100 foi alcançada. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, [[../../01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): "pelo menos 100
decorações novas", com um sistema de auditoria: "se, depois da auditoria, você vir que os subagentes não estão conseguindo mais ter ideias
novas ou que façam sentido, tudo bem: a gente vai com o número que der". O workflow dele: uma equipe que gera as ideias; um agente que julga
(o que faz sentido, e se algum agente alucinou ou repetiu o que já existe); a lista de tudo o que entra.

## 1. O sistema

| etapa | quem | o que faz | onde |
|---|---|---|---|
| 1. o inventário | um agente | tudo o que já existe no jogo em 17/10/2026 (os 138 móveis e os 37 ambientes da decoração, os 144 blocos das Ruínas, os objetos que são só desenho de blocos, os 35 tipos de prédio, os 23 lugares, os 103 tipos de veículo), as regras firmes e as lacunas: a régua do "já existe" | [[inventario]] |
| 2. as ideias | 8 equipes, 40 ideias cada | o formato fixo por ideia: o id, o onde, a forma, as variações, a raridade, o porquê, a prova de que não existe (citando o inventário) e do que depende. As equipes: a emergência, a militar, a saúde, o aeroporto, a indústria e a mineração, a rua e a mobilidade, o comércio e a casa, e as lacunas (o generalista, para o que as outras não cobriam) | `ideias-*.md` (as 8, no [[LEIA]]) |
| 3. o julgamento | um juiz | cada candidato contra o inventário, o código e os docs (só leitura) e contra as regras firmes: a decisão (aceito, fundido num aceito, rejeitado), o motivo de uma lista fechada e a nota de 1 a 5 (a imersão, a novidade, a viabilidade) | [[julgamento-1]] |
| 4. a contagem | o script do workflow | os candidatos e os aceitos novos de cada rodada | a saída do orquestrador |
| 5. a regra de parada | — | a rodada com menos de 8 aceitos novos quer dizer que as ideias secaram: para, e vale o número que deu (o pedido do dono) | — |
| 6. a lista | este agente | só os aceitos, com o que os fundidos trouxeram; a conferência por script (os ids, as fichas, as notas, as contagens) | [[lista]] |

**Os motivos** (a lista fechada do juiz): `bom` (o aceito: novo, dentro das regras, com lugar claro e viável; o que foi proposto antes e
nunca chegou ao jogo, o inventário 5.5, conta como novo, com a origem citada); `fundido_em_outro` (o mesmo objeto real ou o mesmo id
proposto por duas equipes: fica o que cobre mais, e o fundido traz as variações e os lugares que o outro não tinha); `repetido_entre_agentes`
(a repetição que nada traz); `ja_existe` (já está no inventário: como bloco, estado, forma, variante, acessório ou desenho); `alucinacao` (o
objeto, o lugar ou o fato que não é como a equipe diz); `quebra_regra` (uma regra firme); `pouco_valor` (a nota 2: quase igual a algo que
existe ou a outro aceito, ou pequeno demais para valer um bloco).

## 2. O resultado da rodada 1 (17/10/2026)

A contagem do orquestrador, `[{"rodada": 1, "candidatos": 320, "aceitos": 289}]`, bate com o [[julgamento-1]]: **320 candidatos, 289
aceitos (279 decorações e 10 capacidades), 24 fundidos num aceito, 7 rejeitados.**

### 2.1 Por equipe

| equipe | propostos | aceitos | fundidos | rejeitados | nota 5 | nota 4 | nota 3 |
|---|---|---|---|---|---|---|---|
| a emergência | 40 | 37 | 2 | 1 | 2 | 14 | 21 |
| a militar | 40 | 36 | 4 | 0 | 1 | 20 | 15 |
| a saúde | 40 | 35 | 2 | 3 | 1 | 12 | 22 |
| o aeroporto | 40 | 36 | 1 | 3 | 4 | 17 | 15 |
| a indústria e a mineração | 40 | 37 | 3 | 0 | 5 | 21 | 11 |
| a rua e a mobilidade | 40 | 40 | 0 | 0 | 8 | 25 | 7 |
| o comércio e a casa | 40 | 39 | 1 | 0 | 5 | 15 | 19 |
| as lacunas | 40 | 29 | 11 | 0 | 0 | 15 | 14 |
| **total** | **320** | **289** | **24** | **7** | **26** | **139** | **124** |

As notas são só dos aceitos. As 10 capacidades (5 de nota 5 e 5 de nota 4) abrem o lugar para as outras; sem elas, as decorações aceitas são
21 de nota 5, 134 de nota 4 e 124 de nota 3.

### 2.2 Por motivo, com os exemplos

| motivo | quantos | os exemplos |
|---|---|---|
| `bom` (aceito) | 289 | a `moto_da_policia` (nota 5: o pedido direto do dono; o inventário 4.4 confirma que não existe); a `gondola_com_andar_caido` (nota 5: o pedido palavra por palavra); o `poste_de_descida` (nota 4: proposto na parte 2 e nunca feito, aceito com a origem citada) |
| `fundido_em_outro` | 24 | o `carrinho_de_mao` das lacunas no do comércio e da casa (o mesmo id e o mesmo objeto; trouxe o de cabeça para baixo, a feira e o aterro); a `turbina_no_berco` da militar no `motor_no_berco` do aeroporto (o mesmo objeto real: virou a segunda forma, a fina do caça); o `outdoor` das lacunas no `painel_de_anuncio` (o tamanho grande; trouxe as camadas velhas e o tombado); o `cartaz_de_saude` no `cartaz_colado` (o mesmo papel colado, dentro e fora). 11 dos 24 vieram das lacunas |
| `repetido_entre_agentes` | 0 | as 24 repetições viraram fusões: todas traziam uma variação ou um lugar, e nenhuma veio vazia |
| `ja_existe` | 0 | nenhum: as equipes leram o inventário. Os quase: a `catraca` existe hoje só como desenho de blocos (a grade com os vãos do `PlanoDoMetro`) e foi aceita como o bloco de verdade; a `maca_de_lona` e a `maca_de_exame` são outros objetos que a `maca` aprovada (o inventário 5.4); a `balanca_de_farmacia_antiga` caiu por pouco valor, não por existir (a balança de pé existe, e a antiga muda pouco o que se vê) |
| `alucinacao` | 0 | nenhum objeto, lugar nem fato de código inventado: as afirmações que o juiz conferiu no código bateram (o `case LOTE` do `InterioresDaIndustria`, a grade das catracas no `PlanoDoMetro`, o `patioDosVeiculos` do presídio, as fichas dos caminhões e da viatura, a bicicleta sempre com as rodas...). Mas o juiz achou o que é parente de alucinação, e anotou sem mudar o veredito: **4 citações postas na boca do dono que não estão no registro** ("os tratores", "os dollies", "tombado, encostado, as estações", "mapas de linha SEM texto": podem ter vindo do ditado, que o registro resume; o dono confirma); **1 frase fora do contexto** ("jogo quadrado para crianças", de 07/10/2026, dita sobre a cruz vermelha da ambulância e citada pela saúde sobre o tom do necrotério); e **2 dependências não ditas** (a variante da mesa já está no teto, `BlocoMovelComVariante.MAXIMO = 5`; a escada erguida do auto-escada passa do raio de 10 m dos veículos) |
| `quebra_regra` | 0 | nenhum. As zonas cinzentas foram para o dono como perguntas, com o padrão mais seguro: a imagem do anúncio que lembra uma marca real (a regra do logo: o padrão é trocar); o armário de armas aberto (a regra das armas: o padrão é fechado); a lenha da fogueira junina (sem fogo: o padrão é fora); o necrotério (o tom: fora); os ossos no raio-x (só o filme escuro); os números pintados fora do aprovado (sem número) |
| `pouco_valor` | 7 | o `fichario` (fica entre o arquivo de aço, o arquivo revirado, os papéis e as caixas de arquivo); a `balanca_de_farmacia_antiga` (uma variante de algo que existe, que muda pouco); o `hamper` (perto do cesto de roupa de hoje); o `biombo_de_chumbo` (um segundo biombo numa sala rara); o `totem_de_autoatendimento` (mais uma tela apagada num saguão que já ganha muitas); a `cadeira_de_massagem` (curiosidade de um lugar só); os `volumes_especiais` (a bolsa de golfe e o violino dizem pouco; o estojo de violão virou forma da `bolsa_de_viagem`) |

## 3. As ideias secaram?

**Não.** A regra: a rodada com menos de 8 aceitos novos secou. A rodada 1 deu 289 aceitos novos, 36 vezes o limiar; a meta saiu dela, e não
houve rodada 2. Os sinais de onde o espaço afina, para uma rodada 2 se o dono quiser mais:
- **A equipe das lacunas repetiu 11 das 40** (27,5%), contra 0 a 4 das outras: o generalista recebeu o inventário, mas não as listas das
  outras equipes. O juiz recomenda que uma rodada 2 receba a lista dos aceitos, não só o inventário.
- **As lacunas que ficaram sem candidato** (o [[julgamento-1]], "As lacunas que ficam"): a escola por dentro (a secretaria, a biblioteca, a
  cantina); o banheiro (só o `estado_quebrado`); a estação de trem por dentro (só a `balanca_decimal`); o cabeleireiro e os eletrônicos; o
  presídio (o parlatório, a cozinha, as guaritas, o pátio dos veículos); o aterro (a administração, a guarita e a cabine da balança); a
  guarita do estacionamento, os tanques do aeroporto, as pistas de terra, a rotatória e as sacadas; o ermo (nenhum objeto solto) e as quedas
  no ermo. Uma rodada 2 iria aí, e é ela que diria se secou.

## 4. A meta de 100 foi alcançada?

**Sim, na rodada 1, com folga.**
- **279 decorações novas aceitas**, fora as 10 capacidades: 2,8 vezes a meta.
- **Só as de nota 4 e 5: 155** (1,5 vez); só as de nota 5: 21.
- **No sentido estrito de decoração** (sem os 22 veículos novos, as 12 variantes de veículo, as 24 estruturas e as 10 capacidades): **221**
  (os blocos, os objetos pequenos, os estados e as cenas), ainda 2,2 vezes.
- Toda área que o dono nomeou está coberta: os bombeiros, a polícia e o presídio, os militares e as bases, as farmácias e os hospitais, os
  aeroportos (as bagagens, os assentos, os televisores, as esteiras e as filas), as indústrias (as máquinas, as esteiras, o processamento),
  o metrô (os posters), as prateleiras quebradas, o lixo de verdade e os jornais, a mineradora com os veículos, a moto da polícia e o
  patinete.

**O que o número não diz** (com honestidade):
1. **Aceito não é feito.** São 289 ideias julgadas, nada construído nem rodado. O que vai existir no jogo depende do custo que o dono aprovar:
   a lista inteira custa ~28 M de tokens e ~45 a 55 h de relógio (a [[lista]] §6), cerca de 2 vezes a atualização de variação; só a onda 1,
   com a fase 0, ~7,8 M.
2. **As perguntas podem tirar itens.** Com o "não" do dono em todas, saem 2 itens inteiros (a `camara_fria_de_gavetas` e o
   `carrinho_de_bebe`) e algumas variações (os números, os ossos, a lenha, o armário de armas aberto); a meta continua longe.
3. **A nota é a opinião do juiz** (a imersão, a novidade, a viabilidade), não uma medida. As frequências das fichas são propostas; a palavra
   final é a foto no jogo e o medidor.
4. **24 ideias vivem dentro de outras** (as fusões): não se perderam, mas não contam à parte.
5. **A lista mudou 10 prioridades** (por dependência, não pela nota: 6 de B para A, 4 de C para B), cada uma com o porquê na linha; a ordem do
   corte continua a do juiz (o C primeiro).
6. **O juiz só leu.** Parte das dependências vai aparecer no código, na fase 0 (como apareceram o teto da variante e o raio dos veículos).

## 5. O que a lista conferiu (por script, 17/10/2026)

- **289 linhas de item** na [[lista]], uma por id aceito do julgamento: nenhum repetido, nenhum faltando, nenhum sobrando.
- **A ficha de cada linha** (o `[EM 1]`...) aponta para a linha certa da tabela da equipe: 289 de 289.
- **A prioridade de cada linha bate com a nota do juiz** (5 → A, 4 → B, 3 → C), salvo as 10 promoções, todas com o porquê.
- **As contagens** por área, por tipo e por frente (a [[lista]] §2 e §7.3): A 32, B 137, C 120; mais as 10 pendências e as 11 bases, 310
  linhas a riscar.

Vizinhos: [[LEIA]] · [[lista]] · [[julgamento-1]] · [[inventario]] · [[../variacao/auditoria]]   Origem: [[estimar-custo-antes]] ·
[[nada-com-cara-de-padrao]]
