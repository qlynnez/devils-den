# A Alpha jogável: a porta da pasta (19/11/2026)

atualizado: 22/11/2026
cobre: a porta de `docs/design/estudos/alpha-jogavel/`: o pedido do dono de 19/11/2026 (as criaturas da noite, o loot sem baú, o som, os gráficos configuráveis), o estado, o plano executável com as 24 frentes, o pedido pronto de cada frente e os 18 relatórios da frota que o montou

O pedido do dono está em [[../../03-alpha-jogavel]], inteiro e fiel. As palavras dele valem mais que qualquer resumo desta pasta.
**Tudo nesta pasta é proposta do agente**, salvo o que está entre aspas (o dono) e o que cita o código (o main em `8a60247b`, que
envelhece).

## O estado (22/11/2026, ~14:20): a Alpha pronta do lado do agente

- **No main `2287cc2b`** (o 29º expresso, verde: 1.647 casos, 184 GameTests, as 79 digitais iguais), tudo o que o jogador vai ter: a
  criatura da noite, o loot nos móveis e nos veículos, o som (o eco, o vento que não se repete, o som de cada material) e os gráficos (o
  Sodium, o Iris e o shader, com o menu "Qualidade gráfica").
- **O jar provado:** o `devilsden-0.2.0+1.20.1.jar` (69.649.895 bytes, MD5 3cf0fdcbca968e8cd3f5e5769714f7ac) passou no servidor de fumaça
  (184 GameTests, 0 falhas). Os zips de teste do pack estão prontos, fora do Git, na pasta curseforge/teste do build.
- **A autoauditoria fechou:** a [[aa-1a]] e a [[aa-1b]], e 10 ondas de conserto pelas revisões independentes. A última revisão (22/11)
  não achou nada alto nem médio. O que ficou, de gravidade baixa, está na [[lista-do-depois]].
- **O que é do dono, nesta ordem:**
  1. jogar as noites pelo perfil da CurseForge, com o [[guia-para-jogar]] (a 2ª noite da seção 8 da [[aa-1b]] fica como alternativa);
  2. as respostas da Q46 à Q54 ([[perguntas-ao-dono]]), cada uma com o padrão;
  3. a instalação limpa (a seção 1 da [[lista-p1]]): a importação e a 1ª abertura feitas em 22/11/2026; o resto vai junto das noites;
  4. os envios à CurseForge, só com o sim dele.
- **22/11/2026, ~18:00:** o dono jogou a Alpha pelo perfil da CurseForge, respondeu a Q46 à Q54, aprovou o som ("10/10") e pediu ajustes: os 5 defeitos dos prints, o nascimento pela dificuldade, os assentamentos 30% maiores, o susto que mata no escuro e as tochas que apagam ([[../../04-ajustes-da-alpha]]). O escopo de cada um (o workflow `wf_a7047263-b7c`, só leitura) vai ao dono antes de qualquer código.
- O plano de 19/11, abaixo, fica como registro.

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
| [[guia-para-jogar]] | o passo a passo do dono para jogar pelo perfil da CurseForge, e o registro da instalação limpa (22/11/2026) |
| [[lista-do-depois]] | o que ficou conhecido, de gravidade baixa, depois do main final (22/11/2026) |
