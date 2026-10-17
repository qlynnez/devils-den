# A atualização de variação: a porta da pasta (16/10/2026)

atualizado: 17/10/2026

O pedido do dono está em [[../../01-capitulo-1-ambientacao]], "A atualização de variação (pedido do dono, 16/10/2026)". As palavras dele
valem mais que qualquer resumo desta pasta. O objetivo mestre: "nunca ver a mesma situação, cidade ou estrutura duas vezes andando mais de
10 km". A auditoria: "As ocorrências raras precisam permanecer raras e a decoração deve ser complementar ao ambiente". O dono aprovou fazer
tudo em sequência: a fase 0 (estudos, plano, crítica), a onda 1 (correções, lixo, rede elétrica, veículos raros) e a onda 2 (vidro,
decoração parte 2, pente fino com a autoauditoria), com uma revisão por frente.

**Tudo nesta pasta é proposta do agente**, salvo o que está entre aspas (o dono), o que cita o código (`arquivo:linha`, do main em
`f84cd3d`, que envelhece) e o que é medida de um estudo. **Onde o plano e um estudo divergem, vale o plano** (`plano.md`, seção 1).

## A ordem de leitura

1. **Este arquivo** (o estado e o que falta antes da onda 1).
2. **`plano.md`**: o que vale. Para o agente de uma frente, o mínimo: a seção 2 (as regras de todas as frentes), a 3 (a ordem e a ordem
   dos merges), a seção da sua frente (4 a 6), a 7 (o mapa de conflitos: os arquivos de que você é dono), a 8 (os contratos que você expõe
   ou chama), a 9 (os nomes, os sais, os canais, os comandos e o seu mundo novo) e a 10 (as digitais que você muda e a prova).
3. **O estudo da sua frente** (os desenhos, as medidas e os porquês em detalhe):

   | frente | o estudo |
   |---|---|
   | 1C correções do chão | `plano.md` §5.1 (não há estudo próprio; a leitura das fotos está lá) |
   | 1V veículos | `estudo-veiculos.md` |
   | 1L lixo, 1E energia | `estudo-rua-e-energia.md` |
   | 2G vidro, 2D decoração parte 2 | `estudo-vidro-e-decoracao.md` |
   | 2P pente fino, 2A autoauditoria | `estudo-repeticao.md` |

4. **`critica.md`**: a crítica adversária do plano (16/10/2026). Os 14 pontos obrigatórios já estão no `plano.md` (cada mudança marcada
   "(crítica, ponto N)"); as 16 sugestões ficam para a frente dona ou para o integrador decidirem. Para o agente de uma frente: as
   sugestões da sua frente (a seção 6 da crítica).
5. Depois: `auditoria.md` (o relatório da 2A, na onda 2).

## Os arquivos

| arquivo | o quê | estado em 16/10/2026 |
|---|---|---|
| `LEIA.md` | esta porta | feito |
| `plano.md` | o plano executável: as frentes, a reserva, o mapa de conflitos, os contratos, o registro dos nomes, as digitais, a autoauditoria, o orçamento, as perguntas ao dono | **pronto, com a crítica aplicada** |
| `estudo-veiculos.md` | a roda, as peças "pretas", as peças novas, as variações raras, o caminhão de lixo, a integração | feito |
| `estudo-rua-e-energia.md` | o lixo nas ruas, as lixeiras e as caçambas, o aterro sanitário (o dado real do SNIS), os postes com fio, as subestações, a alta tensão | feito |
| `estudo-vidro-e-decoracao.md` | o vidro que racha no ponto do golpe; a decoração parte 2 (os 62 itens, as capacidades, as cenas raras) | feito |
| `estudo-repeticao.md` | a repetição medida em 600 km de caminhada, o medidor proposto, o orçamento de saturação | feito (copiado do worktree `wf_e0e24b42-82b-4` para esta pasta em 16/10/2026, no commit da fase 0) |
| `sondas/*.java.txt` | as três sondas da repetição, base do medidor da 2P | **copiadas no 1R** (16/10/2026), do mesmo worktree, iguais byte a byte, com a extensão `.java.txt` (fora do build): `SondaDaRepeticaoTest` (das Ruínas), `SondaDosCarrosTest` (do Carros) e `SondaDosComodosTest` (da decoração); 1.738 linhas. Para rodar uma, ela volta para o `src/test/java` do mod dela, no pacote de origem |
| `critica.md` | a crítica adversária do plano, conferida no código do main em `f84cd3d`: 14 obrigatórios (aplicados no plano) e 16 sugestões | feito |
| `auditoria.md` | o relatório da autoauditoria | **feito** (17/10/2026): as 73 checagens do `VariedadeTest` cheio passam; a sala saqueada consertada; o que fica para o dono no fim dele |

## O estado

- **Fase 0: plano pronto, crítica aplicada** (16/10/2026). Os quatro estudos, o plano e a crítica feitos; os 14 obrigatórios da crítica estão
  no `plano.md`. Gasto até aqui: ~2,2 M de tokens dos agentes (~1,5 dos estudos e do plano, ~0,7 da crítica, conta dela). **O plano está
  pronto para a onda 1** depois dos três passos abaixo.
- **Antes da onda 1 (o integrador):**
  1. copiar o `estudo-repeticao.md` e as três sondas do worktree `wf_e0e24b42-82b-4` **antes de limpá-lo** (sem isso, o medidor da onda 2
     perde a base, e a 1L mede o aterro por caminhada com a caminhada delas: crítica, ponto 9). **Feito** (16/10/2026: o estudo no commit
     da fase 0, as sondas no 1R);
  2. levar ao dono as 17 perguntas do `plano.md` §13.1 (cada uma tem um padrão; nada para esperando a resposta) e registrar as respostas
     no `docs/design/01-capitulo-1-ambientacao.md` e na memória. A crítica mudou três padrões: o aterro regional, só nas metrópoles (pergunta
     7), a subestação da vila em 6 formas ou mais (pergunta 5) e a régua de cada variação rara (pergunta 4); e o custo para o dono é o da
     §12 com a crítica (o alvo ~12,8 M; somando as faixas, até 15,6 M; o teto por frente segura os 14 M aprovados);
  3. fazer o commit de reserva (o 1R, `plano.md` §4, com os pontos 4 e 6 da crítica: o cliente no `src/client/java` e o
     `RodoviasDeAntesTest` dividido sabendo que a 1E muda também a das peças) e escrever o hash aqui embaixo. **Feito** (o código e as
     digitais em 16/10/2026; o build inteiro e o commit em 17/10/2026, logo depois da meia-noite: o hash na linha "A base da onda 1"; as
     três digitais novas do `RodoviasDeAntesTest`, juntas, dão a de antes).
- **Durante a onda 1:** no máximo 2 builds inteiros ao mesmo tempo, e a regra dos 13 testes de tempo (`plano.md` §2.3; crítica, ponto 13);
  o gasto de cada frente somado ao fim dela contra o teto (o topo da faixa; `plano.md` §12; crítica, ponto 14).
- **A base da onda 1** (o hash do 1R): `bbb0562` (`bbb0562444d0acf92cdf7b3038e5abe9cd4d6aeb`, 17/10/2026): o worktree de cada frente da onda 1 sai dele.
- **A onda 1** (1C, 1V, 1L, 1E em paralelo; os merges 1C → 1L → 1V → 1E; a costura e as fotos na I1): **feita e integrada** (17/10/2026)
  no ramo `variacao/integracao-onda1`, que sai do main `509614a`: os merges na ordem (1C `61e3c55`, 1L `9f02ccf`, 1V `37dcc38`, 1E
  `5cbbcb0`: os JSON pelo gerador, a `DIGITAL_DAS_PECAS` refeita com as duas provas) e a costura (o `NoPoste.semPosteNoMundo` no
  `Frota.daEstrada`, com as digitais novas e a prova; o caminhão de lixo junto das caçambas; as conferências entre as frentes; as lições
  da 1L e da 1E; os docs). **Faltam as fotos** (os quatro roteiros `variacao-*` das frentes, cada um no seu mundo novo, e o
  `variacao-onda1.txt` da integração, ainda não escrito), as pranchas para o dono e o portão do orçamento.
- **O portão do orçamento** (depois da I1, `plano.md` §12): o gasto real da fase 0 e da onda 1 contra os 8,5 M previstos (2,2 + 6,3); o que
  sobra até 14 M vira o teto das frentes da onda 2.
- **A base da onda 2** (o hash do 2R): o ramo `variacao/reserva-onda2` (o commit "Reserva da atualização de variação, onda 2", 17/10/2026, sobre a onda 1 integrada `2ed3d10a`): o worktree de cada frente da onda 2 sai dele.
- **A onda 2** (2G, 2D, 2P em paralelo; os merges 2G → 2D → 2P; a 2A; a I2): **feita e integrada** (17/10/2026) no ramo
  `variacao/integracao-onda2`, que sai do main `90f9258` (a onda 1 com as pranchas): os merges na ordem, sem conflito (2G `70b4fde`, 2D
  `02bd107`, 2P `42e351a`; os JSON pelo gerador, iguais) e a costura (a posição nas cinco chamadas do `ObrasDaIndustria.estado` das bases,
  do aterro sanitário e da energia, com as digitais delas iguais; o andar de cima do sobrado do posto como a casa do dono no `Interiores`;
  a `DIGITAL_DAS_RECEITAS` refeita com a prova da regra de antes do posto; as lições da 2G e da 2D no índice; o registro do plano §9 e
  §10; os docs) e a **autoauditoria 2A** (`auditoria.md`: seis fontes do medidor, o `SaisTest`, as 73 checagens do `VariedadeTest`
  cheio passando, as catracas apertadas, a sala saqueada de 0,5% para 0,25% dos cômodos; ficam para o dono três raras acima do teto
  nominal na caminhada, o flanco do pneu e o lixo do acampamento). **Faltam as fotos** (os roteiros `variacao-vidro`, `variacao-decoracao2` e `variacao-pente-fino`, cada um no seu mundo
  novo, e o `variacao-onda2.txt` da integração), as pranchas e o fast-forward do main (o integrador).

## O custo previsto (o `plano.md` §12)

~12,8 M de tokens dos agentes para a atualização inteira, com a crítica (somando as faixas de todas as etapas, de 11,2 a 15,6 M: acima do
aprovado de 11 a 14 M no pior caso; por isso cada frente tem um teto, o topo da faixa dela, e o portão entre as ondas corta a onda 2 até
caber em 14 M; crítica, ponto 14), e ~19 a 24 h de relógio (no máximo 2 builds inteiros ao mesmo tempo: crítica, ponto 13). O loop do
integrador soma por cima ([[estimar-custo-antes]]).

## Os mundos novos das fotos

Cada frente tem o seu: `teste_var_correcoes`, `teste_var_veiculos`, `teste_var_lixo`, `teste_var_energia`, `teste_var_onda1`, `teste_var_vidro`,
`teste_var_decoracao2`, `teste_var_pente_fino`, `teste_var_onda2` (a semente 20261003). Repetiu a rodada: sufixo `_b`, `_c`. A foto só prova
se o log diz `[roteiro] criando o mundo` ([[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).

Vizinhos: [[plano]] · [[critica]] · [[../../01-capitulo-1-ambientacao]] · [[../../02-roteiro-capitulo-1]] · [[../expansao/LEIA]]   Origem:
[[estimar-custo-antes]] · [[nada-com-cara-de-padrao]]
