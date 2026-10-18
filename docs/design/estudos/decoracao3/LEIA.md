# A decoração parte 3: a porta da pasta (17/10/2026)

atualizado: 18/10/2026
cobre: a porta de `docs/design/estudos/decoracao3/`: o pedido do dono, o estado (a onda 1 em execução, com o plano e a reserva de 18/10/2026), a ordem de leitura, o que é cada arquivo e os números; com o link para cada documento da pasta

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3 (pedido do dono, 17/10/2026)".
As palavras dele valem mais que qualquer resumo desta pasta: a parte 3 é "focada em expansão" ("explore mais recursos e conceitos que não
apareceram nas duas primeiras versões"), com "pelo menos 100 decorações novas", e a lista "é justamente o que vai ser seguido, riscado e
executado no próximo passo". **Tudo nesta pasta é proposta do agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main
em `f3cf1083`, que envelhece).

## O estado

**A onda 1 em execução (18/10/2026).** O dono respondeu às 13 perguntas e tirou as restrições que o agente tinha inventado
([[sem-restricoes-inventadas]]): a lista as tem na seção 5, com os acréscimos na 1.1. A fase 0 enxuta (o registro, os contratos e as 5
frentes) é o [[plano-onda1]]; a reserva da onda 1 está no código (o ramo `d3/reserva`).

- **Feito (17/10/2026):** a etapa 1 (o inventário), a etapa 2 (as ideias de 8 equipes, 320 candidatos), a etapa 3 (o julgamento da rodada 1:
  289 aceitos) e a etapa 4 (a lista executável e a auditoria). A meta de 100 saiu da rodada 1 (279 decorações aceitas fora as capacidades);
  não houve rodada 2.
- **Antes de executar** (na próxima janela da máquina):
  1. o dono aprova o custo, onda a onda: até a onda 1 com a fase 0, ~7,8 M de tokens e ~12 a 15 h; tudo, ~28 M e ~45 a 55 h (a [[lista]] §6);
  2. o dono responde às 13 perguntas (a [[lista]] §5): cada uma tem um padrão, menos a 7 (a cela do presídio), que espera a resposta;
  3. a fase 0: o plano no código (o registro dos nomes, dos sais, dos canais, dos comandos e dos mundos; os contratos; as digitais e as provas;
     os ganchos da reserva) e a crítica;
  4. a reserva da onda 1, com o hash anotado aqui.
- **A base da onda 1** (o hash da reserva): **`97ee1c7b`** (o ramo `d3/reserva`, 18/10/2026): os ids, os ambientes, os ganchos e os
  contratos vazios ([[plano-onda1]] §5); o build inteiro pelo script de vaga compilou os 7 mods e passou 577 dos 578 testes com as digitais
  de antes iguais; o 578º, o `QuedaNaMetropoleTest.oCusto` (um dos que afirmam tempo), falhou com a máquina carregada e passou sozinho. O
  worktree de cada frente sai deste commit.

## A ordem de leitura

1. **Este arquivo.**
2. **[[plano-onda1]]: a onda 1.** Para o agente de uma frente dela: as seções 1 a 3 e a da frente (a 4).
3. **[[lista]]: o que fazer.** Para o agente de uma frente, o mínimo: o "Como ler" do começo; as linhas da sua frente (procure o código dela
   em negrito, por exemplo **2S**) nas áreas da seção 3, e as bases que elas pedem; a seção 4 (os desenhos compartilhados); a 5 (as perguntas
   que tocam os seus itens); a 7 (as regras, as famílias de arquivo, a sua onda e os arquivos quentes).
4. **A ficha de cada item** na equipe dela (o `[EM 1]` da linha leva ao arquivo e ao número): a forma, as medidas e as dependências que a
   lista resume.
5. **[[julgamento-1]]:** o porquê de cada veredito; o que o juiz conferiu no código; as capacidades que vários itens pedem; os desenhos de
   hoje que mudam; os nomes de ambiente que colidem; as perguntas; as lacunas que ficaram.
6. **[[inventario]]:** o que já existe (a régua do "novo") e as regras firmes.
7. **[[auditoria]]:** como se chegou ao número e o que ele quer dizer.

## Os arquivos

| arquivo | o quê | estado em 17/10/2026 |
|---|---|---|
| [[LEIA]] | esta porta | feito |
| [[plano-onda1]] | a fase 0 enxuta da onda 1: as regras, o registro único, os contratos, as 5 frentes, o que a reserva pôs no código e o que divergiu | feito (18/10/2026) |
| [[lista]] | a lista executável (com as respostas do dono de 18/10/2026): as 10 pendências da variação e os 4 acréscimos do dono, os 289 aceitos por área e por tipo, as 11 bases, os desenhos compartilhados, as perguntas com o padrão, a estimativa e a execução em 4 ondas com os donos dos arquivos | **pronta** |
| [[auditoria]] | o sistema de auditoria e o resultado da rodada 1 (os números, os motivos, se secou, a meta) | feito |
| [[julgamento-1]] | o veredito do juiz para os 320 candidatos | feito |
| [[inventario]] | tudo o que já existe no jogo em 17/10/2026, as regras e as lacunas | feito |
| [[ideias-emergencia]] | 40 ideias: os bombeiros e a polícia | feito |
| [[ideias-militar]] | 40 ideias: os militares e as bases | feito |
| [[ideias-saude]] | 40 ideias: a farmácia, o hospital e o posto de saúde | feito |
| [[ideias-aeroporto]] | 40 ideias: o terminal, o pátio e o hangar | feito |
| [[ideias-industria_mineracao]] | 40 ideias: a indústria por dentro e a mineradora | feito |
| [[ideias-rua_mobilidade]] | 40 ideias: o lixo de verdade, a mobilidade, o ponto, o metrô, as calçadas e as praças | feito |
| [[ideias-comercio_casa]] | 40 ideias: o mercado e o saque, o açougue e a padaria, as lojas, o bar, o escritório e a casa | feito |
| [[ideias-lacunas]] | 40 ideias: o que as outras equipes não cobriam (a obra parada, a energia, a ferrovia, o aterro, a rodovia, o banco, a feira, a escola, a igreja, o presídio) | feito |

## Os números

320 candidatos (8 equipes × 40) → **289 aceitos** (279 decorações e 10 capacidades), 24 fundidos num aceito, 7 rejeitados por pouco valor;
nenhum por já existir, por alucinação ou por quebrar regra. A lista: **314 linhas a riscar** (os 289, as 10 pendências da variação, as 11 bases e os 4 acréscimos das respostas do dono); A 32, B 137, C 120; 4 ondas de 5 frentes, cada onda com as pranchas para o dono no fim.

Vizinhos: [[plano-onda1]] · [[../../01-capitulo-1-ambientacao]] · [[../../02-roteiro-capitulo-1]] · [[../variacao/LEIA]] · [[../expansao/LEIA]]   Origem:
[[estimar-custo-antes]] · [[nada-com-cara-de-padrao]] · [[sem-minerios-por-enquanto]]
