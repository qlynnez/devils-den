# A Alpha jogável: a porta da pasta (19/11/2026)

atualizado: 19/11/2026
cobre: a porta de `docs/design/estudos/alpha-jogavel/`: o pedido do dono de 19/11/2026 (as criaturas da noite, o loot sem baú, o som, os gráficos configuráveis), o estado, o plano executável com as 24 frentes, o pedido pronto de cada frente e os 18 relatórios da frota que o montou

O pedido do dono está em [[../../03-alpha-jogavel]], inteiro e fiel. As palavras dele valem mais que qualquer resumo desta pasta.
**Tudo nesta pasta é proposta do agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main em `8a60247b`, que
envelhece).

## O estado (21/11/2026, ~02:40)

- **No main `71ad5ffc`** (o 13º expresso, verde: 1.510 casos, o GameTest 72/72, as 79 digitais iguais):
  - o anel 1 inteiro: a criatura (V0 a V6) e o loot (L0 a L3);
  - do anel 2: o som de cada material (S0), o eco (S1), o vento (S2) e o Sodium com o Iris no jogo de teste (G0);
  - a publicação preparada (P0): o envio é só do dono.
- **A noite de teste do dono (a Q23) está pronta** desde 01:44: a fumaça passou com o eco e o Sodium.
- **Rodando:** o shader (G1), o menu (G3), as camadas dos veículos com o Iris (G0b) e a 1ª parte da autoauditoria, no mundo (AA-1a).
- **A revisão independente** (o pacote 2 da AA, adiantado; o workflow `wf_26b31566-1ea`, 9 revisores só de leitura, e o `wf_3e7398bf-403`, um cético por pedaço) achou 48 defeitos. Tirados 2 repetidos, os 46 foram CONFIRMADOS.
  - 41 viraram consertos nos mesmos agentes das frentes (17 pacotes, 21/11 ~02:30);
  - 5 são perguntas ao dono (a Q46 a Q50 do [[perguntas-ao-dono]]).
- O plano de 19/11, abaixo, segue valendo.

## O plano em 19/11/2026, ~23:20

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

## Os contratos da R-A1, como ficaram (no main pelo merge `5e8a9a11`, 19/11/2026)

A R-A1 fechou em ~31 min e ~4,6 M eq. Quatro contratos ficaram diferentes do pedido, e o integrador os aceitou:
- **O `Desenho` tem um fator por tipo** (`VEICULO`, `AVIAO`, `FIOS`, `CANCELA`, todos em 1,0):
  - os desenhistas chamam `Desenho.distancia(Tipo, blocos)`;
  - a G3 escreve pelo `Desenho.definir(Tipo, f)`;
  - o porquê: a tabela dos degraus não escala igual (no Ultra, os veículos ×1,25, os aviões ×1, os fios ×2).
- **O `Medo` leva os tiques de segurar:**
  - o servidor chama `Medo.enviar(jogador, nivel[, segurarTiques])`, pelo canal `devilsden_nucleo:medo`;
  - o cliente lê `MedoNoCliente.nivel()`, e o nível cai à metade a cada 5 s;
  - é uma proposta de partida: a V5 e a S2 calibram.
- **O `SonsDosMateriais.tipo(Material)` é a mais:** a R-A2 o chama no registro e no `getSoundType` para manter o som de hoje; a S0 o
  enche. O `som/Material` tem 16 materiais (os 15 da [pesq-som §7.5] e o `METAL_AGUDO` no fim).
- **A `GameTestsAlpha` é uma 7ª classe**, com 2 testes de fumaça: sem nenhum teste, o servidor de teste não sobe ("No test batches
  were given!"). O GameTest roda com `gradlew.bat :dev:runGametest`, e o relatório sai em `<DEVILSDEN_BUILD>/run-gametest/junit.xml`.

Os outros nomes:
- **As raízes do `/dd`:** o `RaizesDaAlpha` registra `criatura`, `loot`, `som` e `graficos`, com as classes vazias de cada frente
  (`ComandosCriatura` da V0, `ComandosCriaturaDiretor` da V5, `ComandosLootMoveis`, `ComandosLootVeiculos` e `ComandosLootRuinas` da
  L1 a L3, `ComandosSom`, `ComandosGraficos`).
- **Os sais:** a faixa `0xA1FA_XXNNL` por frente, no javadoc do `SaisTest`:

  | frentes | XX |
  |---|---|
  | V0 a V6 | 00 a 06 |
  | L0 a L3 | 10 a 13 |
  | S0 a S2 | 20 a 22 |
  | G0 a G3 | 30 a 33 |
  | E1 | 40 |
  | AA | 50 |
  | o integrador | F0 |
- **O mod dos gráficos** é só de cliente (`"environment": "client"`) e fica fora do `depends` do dev, porque o servidor não o carrega.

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
