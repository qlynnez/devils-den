# A rota nova: a porta da pasta (14/11/2026)

atualizado: 14/11/2026
cobre: a porta de `docs/design/estudos/rota-nova/`: o pedido do dono de 14/11/2026 (as megalópoles, as estruturas fora das cidades, as águas secas), o estado, o plano executável, a engenharia da semana dupla (19 a 26/11/2026) e os 18 relatórios da frota que o montou

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A rota nova: as megalópoles, as estruturas fora das cidades e as águas
secas (pedido do dono, 14/11/2026)". As palavras dele valem mais que qualquer resumo desta pasta. **Tudo nesta pasta é proposta do
agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main em `a6ca9ee6`, que envelhece).

## O estado (14/11/2026)

⚑ **27/11/2026, ~23:00: RECOMEÇOU.** O dono, por voz: "por mais que não dê para fazer tudo dentro de uma semana, você já pode começar a
rodada do nosso master plan para a criação das megalópoles e oceanos. [...] Você já pode pegar o item que vá consumir a menor quantidade
de tokens, para a gente já chegar o mais longe possível e começar a trabalhar em cima dele."
- A ordem passa a ser a do custo: o alvo em M eq de cada frente, com as dependências do plano.
- A 1ª é a F0, a varredura dos cortes (só leitura, alvo 15 M eq): o workflow `wf_002ea593-e24`, com a saída no `cortes-final.md` e na
  `lista-do-fecho.md` desta pasta.
- A régua nova é de ~9 M eq por ponto da semanal, no plano Ultra (medida em 22/11/2026). O plano conta ~5.
- A jogabilidade da Alpha (as frentes J1 a J4 dos ajustes de 22/11/2026) roda ao mesmo tempo.
- **A F0 fechou em 28/11/2026:**
  - os 35 cortes seguem em aberto, e a Alpha não fez nenhum;
  - há 6 achados novos confirmados;
  - o fecho custa de ~578 a ~757 M eq (~64 a 84 pontos no Ultra);
  - 5 decisões ficam com o dono, cada uma com o padrão.

  Os arquivos são o [[cortes-final]] e a [[lista-do-fecho]]. Os pedidos das frentes que já saíram estão em `pedidos/`:
  - a F1, os presos do poste e os relógios;
  - a B4, as máscaras do mar, das lagoas e dos rios;
  - a F6, o articulado e o ônibus de 3 partes;
  - a F3, as caixas, que sai da junção 34 porque usa o medidor da F1;
  - a AR0b, a medida da oferta da Floresta Morta para as fazendas (28/11/2026), a mais barata que podia rodar com a F3 e a F6 abertas.
    Ela fechou no mesmo dia (~7,4 M eq), com a conferência `wf_bf89e2c2-738`: pela pegada com 80% de Floresta (a regra da P38), a fazenda
    grande cabe em ~440 manchas por mundo de 98 × 98 km; pelo disco de 250 todo na Floresta, em ~10. A P40 virou a escolha do critério
    (o padrão: o da P38). A medida está no doc 06 e no [[estudo-area-rural]]; a prancha é a `ar0b-floresta-faixas.jpg`.

  - a B1, a memória dos testes e os guardados por bytes (28/11/2026), a mais barata depois da 0.2.3 e a resposta ao executor do Carros
    que caiu sem memória no 35º expresso.

  A F1 e a B4 fecharam em 28/11/2026 e entraram no main na versão 0.2.2 (`56a773b5`); a F3 e a F6, na 0.2.3 (`52c4ad52`), com a J2.

⚑ **19/11/2026: EM ESPERA.** O dono passou para a Alpha jogável (`docs/design/03-alpha-jogavel.md`). Nada desta pasta roda até a
Alpha sair; o plano inteiro está compactado na memória ([[ambientacao-guardada-para-depois]]), para voltar depois.

**O plano está feito e respondido. Nada começou no código.**
- **As etapas:** 94 frentes em 5 etapas, cada frente com um subagente do começo ao fim:
  - o fecho da decoração: as 3 ressalvas e os cortes;
  - a base técnica, com os veículos por dentro;
  - o M8, as megalópoles, com os prédios por dentro (as portas, as escadas, o elevador) e as passarelas;
  - o M9, as estruturas fora das cidades, com a área rural (as fazendas);
  - o M10, as águas secas e os portos.
- **O custo previsto, com tudo:** de ~1.000 a 1.775 pontos da semanal, ou de ~15,5 a 27,5 semanas a ~65 pontos por semana. É a régua
  das frentes da decoração 3; a primeira frente mede de novo, e o calendário se refaz.
- **O dono respondeu (14/11/2026, ~11:30):**
  - a versão completa;
  - o "5 vezes" na área;
  - uma megalópole por célula de 100 km²;
  - o centro da cidade grande na horizontal, sem diagonal;
  - nenhuma turbina girando;
  - os padrões do fecho;
  - as fotos só em prancha no Git;
  - os escritórios lotados só nos prédios comerciais.

  No mesmo recado, ele acrescentou as portas, as escadas, o elevador, os veículos por dentro e as passarelas: é a seção 3.7 do
  [[plano]], com as perguntas P33 a P37. As outras perguntas seguem abertas, cada uma com o padrão.
- **A área rural:** ainda em 14/11/2026, o dono a trouxe para a rota (o P31). É a seção 3.8 do [[plano]], no M9, e o estudo dela (a
  AR0) roda na renovação, junto da F0. **A AR0 fechou em 28/11/2026** (o workflow `wf_39d612a5-390`, só de leitura): o
  [[estudo-area-rural]] e a [[lista-area-rural]], com as 4 frentes do plano divididas em 8 (nenhuma acima de 90 M eq no teto), a medida
  da oferta da Floresta Morta (a AR0b) antes de todas e as perguntas P38 a P47, cada uma com o padrão.
- **O começo:** "vamos começar quando tivermos mais cota". A semanal fechou o dia em 74%. Pelo teto de 75%
  ([[cota-semanal-ate-75]]), a R0 e a F0 começam na renovação, em 19/11/2026 às 17:00 de Brasília.

- **A semana dupla (o dono, 14/11/2026, ~12:00):** ele tem um reinício gratuito da semanal e quer gastar a cota inteira duas vezes,
  de 19/11 às 17:00 a 26/11 às 17:00. Pediu a engenharia, não o conteúdo. A proposta (a fábrica: o pacote com o tronco e as folhas,
  o trem da integração, a estação de fotos, as travas das famílias, o relógio da cota) e as 6 decisões dele estão em
  [[semana-dupla]].

## Os arquivos

| arquivo | o que é |
|---|---|
| [[semana-dupla]] | a engenharia da semana dupla (19 a 26/11/2026): o que se mediu, a fábrica para gastar duas cotas inteiras, a preparação, o calendário e as decisões do dono (proposta, 14/11/2026) |
| [[cortes-final]] | a saída da F0 (28/11/2026): os 35 cortes conferidos no código de hoje, os achados novos, o custo do fecho por frente e as decisões do dono |
| [[lista-do-fecho]] | a lista do fecho no formato da lista da decoração 3: os 35 cortes e os achados, por frente, com o "Onde" e a prova |
| [[lista-b4]] | a lista da B4 (28/11/2026): as máscaras do mar, das lagoas e dos rios e a reserva dos lagos, com o "onde" e a prova de cada linha, e o estado no fim |
| [[estudo-area-rural]] | a saída da AR0 (28/11/2026): a área rural item a item, o que o código já tem, a pesquisa das fazendas e das máquinas do Brasil, a proposta, os riscos, as perguntas P38 a P47 e o custo firme das 8 frentes |
| [[lista-area-rural]] | a lista da área rural no formato da lista do fecho: a AR0b e as frentes AR1a a AR4, com o "Onde", a prova e o custo |
| [[plano]] | o plano executável, em 9 seções: (0) em uma página; (1) as leituras e as divergências; (2) a ordem e o calendário; (3) as frentes, cada uma pronta para virar o pedido de um agente; (4) a rastreabilidade de cada item do pedido; (5) os riscos; (6) o que fica para depois; (7) as perguntas ao dono; (8) o que a crítica mudou |
| [[levantamento-povoados-e-escala]] | as grades dos povoados, os portes e a escala da megalópole; a geração, o custo por chunk, a altura do mundo, as digitais |
| [[levantamento-ruas-e-rodovias]] | as vias de hoje (as larguras, a pintura, a rotatória), as rodovias e quem lê as vias; a hierarquia de faixas e o overhaul |
| [[levantamento-predios-e-interiores]] | como os prédios nascem, a decoração por dentro e o inventário para reaproveitar 100% |
| [[levantamento-veiculos]] | o catálogo do Carros, as cenas e o que falta (o ônibus de 3 partes, os de estrada, as motos, a fila, os navios) |
| [[levantamento-ressalvas-da-decoracao]] | o tênis do poste, o papel, as caixas e os relógios: onde estão e como fazer a mistura |
| [[levantamento-cortes]] | os 35 cortes da decoração 3: por que ficaram, o que pedem, onde entram |
| [[levantamento-terreno-e-aguas]] | o Terra (o Leito Seco, o relevo, o mundo sem água) e o que pede o relevo das águas secas |
| [[levantamento-sitios-fora-e-energia]] | o molde dos sítios fora das cidades e a energia, para os parques, os cemitérios, a usina, a eólica e a hidrelétrica |
| [[pesquisa-centro-da-megalopole]] | os arranha-céus e os quebrados ao meio, os cassinos, os museus, os teatros, a arte |
| [[pesquisa-comercio-e-servicos]] | o hipermercado, o shopping, o hospital grande, as torres de escritório |
| [[pesquisa-mobilidade]] | o aeroporto grande, o ônibus de 3 partes, o trânsito, a sinalização, os estacionamentos pagos |
| [[pesquisa-contraste-social]] | os bairros de elite, a periferia e as favelas |
| [[pesquisa-vias-e-rodovias]] | as faixas e a pintura pelo padrão brasileiro, o centro com o monumento, as rodovias duplicadas, os ônibus de estrada |
| [[pesquisa-parques]] | o parque de diversões (sem a marca) e o parque aquático, destruídos |
| [[pesquisa-cemiterios]] | os três portes de cemitério e como ficam em 200 anos |
| [[pesquisa-energia]] | a usina nuclear, os parques eólicos, as hidrelétricas secas |
| [[pesquisa-aguas-e-portos]] | os leitos secos, os barcos e os navios, o porto, os mercados de peixe |
| [[pesquisa-o-que-mais]] | o que mais só existe numa megalópole (tudo proposta) |

## Como a frota foi feita (14/11/2026, ~08:20 a ~10:55)

- **O workflow `wf_10af95a9-904`, só de leitura:**
  - 8 levantadores (Opus) no código e nos docs;
  - 10 pesquisadores (Sonnet) na web;
  - o planejador;
  - 3 críticos independentes: a cobertura, a técnica, e o custo e o processo. Eles trouxeram 73 problemas, todos conferidos;
  - o revisor final, que levou o plano de 57 para 82 frentes.
- **O custo:**
  - a semanal foi de 66% a 74% (~8 pontos, com o integrador), contra a estimativa de 3 a 5;
  - pela transcrição, ~67 M equivalentes, contando cada mensagem uma vez.
- **Fora do Git**, no backup de trabalho (`C:/Users/pedro/.devilsden-build/backup-git/trabalho-2026-11-14/rota/`): o rascunho do
  planejador, os scripts da conta (`calc/`) e as notas soltas de um levantador.
