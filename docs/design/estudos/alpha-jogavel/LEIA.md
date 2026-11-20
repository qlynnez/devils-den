# A Alpha jogável: a porta da pasta (19/11/2026)

atualizado: 19/11/2026
cobre: a porta de `docs/design/estudos/alpha-jogavel/`: o pedido do dono de 19/11/2026 (as criaturas da noite, o loot sem baú, o som, os gráficos configuráveis), o estado, o plano executável com as 24 frentes, o pedido pronto de cada frente e os 18 relatórios da frota que o montou

O pedido do dono está em [[../../03-alpha-jogavel]], inteiro e fiel. As palavras dele valem mais que qualquer resumo desta pasta.
**Tudo nesta pasta é proposta do agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main em `8a60247b`, que
envelhece).

## O estado (19/11/2026, ~23:20)

- **O plano está feito:** 24 frentes em 3 anéis ([[plano]], a seção 0 em uma página).
  - **O anel 1:** as criaturas (V0 a V6), o loot (L0 a L3), a base (R-A, B0, E1), a publicação (P0, P1) e a autoauditoria (AA).
  - **O anel 2:** o som (S0 a S2) e os gráficos (G0, G1, G3).
  - **O anel 3:** o acabamento (a G2 e as partes 2).
- **O custo previsto:** de ~186 a ~430 pontos da semanal; ~275 no esperado, com a régua de ~6 M eq por ponto, a medir de novo nas
  primeiras 6 h. A frota de planejamento (`wf_165d9322-247`, 18 agentes, só leitura) custou ~10 pontos (de 4% a 14%).
- **A primeira leva começou em 19/11/2026, ~23:15**, sem esperar as respostas (o dono liberou a cota). Cada frente sai do main
  `d2e2ae61`, no próprio ramo:
  - a R-A1, a reserva: os cascos dos mods `criaturas` e `graficos`, o GameTest, as raízes do `/dd` e os contratos do núcleo;
  - a B0, a fábrica: as travas nos scripts, o quadro e a régua;
  - a V1, o pacote 1: o corpo do Trailer 3 no lab;
  - a L0, o tronco do loot;
  - a E1, o pacote 1: os passos de medida do roteiro.

  Depois do merge da R-A1 entram a V0 (o tronco da criatura), a R-A2 (os ganchos) e o ensaio do trem.
- **As perguntas:**
  - a mensagem 1 ao dono (Q1 a Q9, a seção 5.1 do [[plano]]) saiu em 19/11/2026;
  - as outras 36 (a 5.3) vão na mensagem 2;
  - cada uma tem o padrão, e nenhuma trava o começo.

## Os arquivos

| arquivo | o que é |
|---|---|
| [[plano]] | o plano final: as leituras do pedido, a trava de coerência, a arquitetura, as frentes, a ordem, a cota, as perguntas, os riscos e o que a crítica mudou |
| `pedidos/<id>.md` | o pedido pronto de cada frente, para colar num subagente de contexto limpo (24 arquivos) |
| [[plano-rascunho]] | o rascunho, antes das críticas |
| `critica-*.md` | as 4 críticas: a cobertura, a técnica, o terror e o processo (83 achados) |
| `levantamento-*.md` | os 6 levantamentos do código: a criatura, as entidades, o loot, o som, o cliente e o pacote, o processo |
| `pesquisa-*.md` | as 6 pesquisas na web: o mob no Fabric, o terror, os shaders, o som, o loot, o pacote |
| `lista-<id>.md` | a lista de cada frente, escrita por ela (a 1ª tarefa de cada uma) |
