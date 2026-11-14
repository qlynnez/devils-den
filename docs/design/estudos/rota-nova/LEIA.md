# A rota nova: a porta da pasta (14/11/2026)

atualizado: 14/11/2026
cobre: a porta de `docs/design/estudos/rota-nova/`: o pedido do dono de 14/11/2026 (as megalópoles, as estruturas fora das cidades, as águas secas), o estado, o plano executável e os 18 relatórios da frota que o montou

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A rota nova: as megalópoles, as estruturas fora das cidades e as águas
secas (pedido do dono, 14/11/2026)". As palavras dele valem mais que qualquer resumo desta pasta. **Tudo nesta pasta é proposta do
agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main em `a6ca9ee6`, que envelhece).

## O estado (14/11/2026)

**O plano está feito e espera o dono. Nada começou no código.**
- **As etapas:** 82 frentes em 5 etapas, cada frente com um subagente do começo ao fim:
  - o fecho da decoração: as 3 ressalvas e os cortes;
  - a base técnica;
  - o M8, as megalópoles;
  - o M9, as estruturas fora das cidades;
  - o M10, as águas secas e os portos.
- **O custo previsto, com tudo:** de ~870 a 1.520 pontos da semanal, ou de ~13 a 23 semanas a ~65 pontos por semana. A versão mínima
  custa de ~730 a 1.270. É a régua das frentes da decoração 3; a primeira frente mede de novo, e o calendário se refaz.
- **O que o dono decide:**
  - a versão;
  - as perguntas da seção 7 do [[plano]]. Cada uma tem um padrão, que vale até a resposta.
  O custo de cada etapa vai a ele antes de ela começar.
- **A cota:** a semanal fechou a frota em 74%. Pelo teto de 75% ([[cota-semanal-ate-75]]), a primeira frente só começa na renovação, em
  19/11/2026 às 17:00 de Brasília, salvo palavra do dono.

## Os arquivos

| arquivo | o que é |
|---|---|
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
