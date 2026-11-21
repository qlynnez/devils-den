# A lista da V5: o diretor e a noite como jogo

atualizado: 21/11/2026 (o pacote 2: o medido nas linhas V5-P2; o conserto da V5-09, a hora da caçada da N4+)
cobre: a 1ª tarefa da frente V5 (o diretor da noite da Alpha jogável): cada número da tabela da 2.1 do plano que a V5 põe ou mede (a janela, os sinais, os vultos, as caçadas, a escalada, a noite pesada, a pista, a intensidade, o Medo, a graça, a contagem, os títulos, as conquistas, o kit, o que cai de noite, o registro), onde mora, o número de partida, como se mede e o mínimo e o teto que o teste confere; o pacote 1 (o diretor) e o pacote 2 (a calibração)

> Tudo aqui é **PROPOSTA do agente** (os números, os nomes, os textos), salvo as palavras do dono citadas no pedido
> (`docs/design/03-alpha-jogavel.md:36-41`, `:81-82`) e a lore (`docs/lore/02-o-virus-noturno.md:40-41`: "não vai parar até isso conseguir te
> infectar"). O pedido é o `pedidos/V5.md`; a arquitetura, o `plano.md` 2.1. O medido no jogo vale e se anota ([[medido-no-jogo-vale]]); o
> pacote 2 calibra pelo CSV e pelo jogador sintético.

## 1. As regras que valem para todas

- **A noite é a do relógio** (o `dayTime` módulo 24.000, a `JanelaDaNoite` da V0), nunca o `isNight()`; fora da faixa [12.600, 23.459], nada.
- **O diretor só lê e põe em chunk que tica** (o `isPositionEntityTicking` antes de ler qualquer bloco); a busca espalhada por tiques.
- **A mente do diretor é conta pura** (`noite/MenteDaNoite`, `noite/PlanoDaNoite`): o mesmo plano para a mesma semente (o mundo, o jogador,
  o dia), testado sem o jogo; o diretor do mundo só a alimenta e cumpre os pedidos dela.
- **A caçada não para** (a lore; a Q11 no padrão): o diretor nunca recolhe nem enterra uma caçada em curso, salvo o amanhecer, o relógio fora
  da faixa, a regra desligada, o Pacífico e a graça (o jogador pego).
- **Os sais** da faixa do pacote 1: `0xA1FA_0500L` a `0xA1FA_057FL` (o `SaisTest`); toda semente em `long`. **Nenhuma geração muda.**
- **As perguntas** Q11, Q20, Q21, Q22 e Q24 seguem o padrão do plano até a resposta, cada uma trocável numa linha de `ParametrosDaNoite`.

## 2. As linhas do pacote 1 (o diretor)

| id | a peça | onde | o número de partida | como se mede: o mínimo e o teto |
|---|---|---|---|---|
| V5-01 | a janela e as horas | `JanelaDaNoite` (V0) e `ParametrosDaNoite` | o chamado às 11.800; o presságio às 12.000; a revelação de 12.600 a 13.200; as caçadas de 13.000 a 22.500; todas cavam de 23.000 a 23.459 | JUnit (1.000 noites): nenhum nascer fora de [12.600, 22.500]; os saltos de relógio pulam o evento passado (nada dispara atrasado mais de 10 s) |
| V5-02 | o degrau da escalada | `EstadoDaNoite` (o jogador), `Escalada` | começa em 1; +1 por noite contada; pego, a seguinte vem um abaixo (mínimo 2); o Difícil +1; a atração +0 a +2 | JUnit: a conta do degrau (pego, contada, não contada, Difícil, atração) |
| V5-03 | a sequência e o recorde | `EstadoDaNoite` | +1 por noite sobrevivida e contada; a morte zera; conta só com ≥ 90% da noite presente, em sobrevivência, sem o Pacífico e sem comando de tempo | JUnit: 89% não conta, 90% conta; o Pacífico e o salto não contam; GameTest: o Pacífico não avança |
| V5-04 | a 1ª pista | `PlanoDaNoite` | 30 a 90 s depois das 13.000 (N1 e N2: 60 a 150 s) | JUnit (1.000 noites por degrau): 100% dentro da faixa |
| V5-05 | os sinais | `PlanoDaNoite`, `SinaisDaNoite` | 4 a 8 por noite, ≥ 40 s entre dois; o alarme falso (nenhuma criatura dele no mundo nem chegando em 60 s) ≤ 1 a cada 120 a 180 s | JUnit: 4 a 8 em 100% das noites sem a graça; nenhum par de alarmes falsos a < 120 s. No jogo: o CSV |
| V5-06 | os vultos | `PlanoDaNoite`, `Encenacao` | 1 a 3 por noite (N1: a revelação e mais 1 a 2); a 24 a 64 blocos, no cone do jogador; à vista 2 a 8 s; saem andando para fora da vista ou se enterram no chão mole; nunca somem à vista | JUnit: 1 a 3 em 100% das noites; no jogo: o CSV (a distância, os segundos à vista, a saída) |
| V5-07 | a revelação da N1 | `PlanoDaNoite`, `Encenacao` | 100% das N1; entre 12.650 e 13.100; a 32 a 48 blocos; o céu atrás e o chão mole preferidos; olha, rasteja para o escuro, sem caçada | JUnit: 100% das N1 com a revelação, 0% das outras; no jogo: o CSV e a captura |
| V5-08 | a caçada de ensino da N1 | `PlanoDaNoite`, `MenteDaNoite` | 100% das N1; começa 180 a 360 s depois das 13.000; dura 15 a 25 s; o golpe 2 a 3; acaba com a vista quebrada ≥ 4 s a ≥ 12 blocos ou pelo tempo, e ela se enterra | JUnit: 100%, dentro das faixas; o fim pelas duas causas |
| V5-09 | as caçadas | `Escalada`, `PlanoDaNoite` | N2 ~70%; N3+ 1 por noite; o começo: N2 de 240 a 360 s, N3 de 180 a 300 s, N4+ de 150 a 300 s (o `degraus.csv`; ⚑ 21/11/2026, a revisão independente: esta linha dizia 120, e o código tem 150 desde o 1º commit, `6a894cd4`); o aviso de 5 a 12 s antes de nascer; o Fácil × 0,7 | JUnit: a N2 entre 65% e 75% em 1.000; a N3+ 100%; o Fácil entre 45% e 53% na N2 |
| V5-10 | a noite pesada | `EstadoDaNoite`, `Escalada` | da N4; 1 a cada 5 a 9 noites contadas, ao acaso, nunca seguidas; 2 caçando (N8+: 3); o roer × 1,3 (a V4 lê); o presságio | JUnit (1.000 noites seguidas): a fração entre 1/9 e 1/5; nenhuma seguida; nenhuma antes da N4 |
| V5-11 | a espreitadora | `Escalada` | da N5, +1, que nasce 60 a 180 s depois das 13.000 com a ordem RONDAR | JUnit: 100% das N5+, 0% antes |
| V5-12 | as duas da N8 | `Escalada`, `MenteDaNoite` | N8+: 2 caçando; nunca as duas a < 24 blocos do jogador ao mesmo tempo (a mais longe fica contida, com a pista a 28 a 40) | JUnit: a regra da contida |
| V5-13 | o lugar de nascer da caçada | `LugarDeNascer` | 24 a 64 blocos; fora do cone de todos; luz de bloco 0; ≥ 24 de todo jogador e do ponto de nascer do mundo; chunk que tica; o chão mole e o escuro de estrutura preferidos | JUnit: nenhum lugar aceito a < 24 (nunca a < 16); no jogo: as distâncias do CSV |
| V5-14 | a intensidade | `MenteDaNoite` | de 0 a 100: +2 por ponto de vida perdido; +10 ao vê-la a < 16 (no máximo 1 a cada 10 s); +1/s em caçada; +15 no quase-golpe (1 a cada 5 s); −1,5/s sem criatura a < 32 | JUnit: cada regra e os limites 0 e 100 |
| V5-15 | a pista dosada | `MenteDaNoite` | na PROCURA: depois de 8 a 20 s × (1 + intensidade/100), a região a 12 + 12 × intensidade/100 blocos do jogador (12 a 24), renovada a cada 15 a 30 s; nunca o bloco | JUnit: a distância e o intervalo nas pontas (0 e 100) |
| V5-16 | a caçada que não para | `MenteDaNoite` | nenhum ENTERRAR nem RECOLHER da caçadora antes de 23.000, salvo a regra, a faixa, o Pacífico e a graça; a que some do mundo volta depois do intervalo | JUnit (1.000 noites): 0 enterros fora dessas causas |
| V5-17 | a graça | `MenteDaNoite`, `MorteNaNoite` | o jogador morreu de noite: as dele se enterram; só sinais até o amanhecer; a noite seguinte um degrau abaixo (mínimo 2) | JUnit: depois da morte, 0 nascer e 0 vulto; o degrau |
| V5-18 | o `Medo` | `MenteDaNoite` → `Medo.enviar` | o aviso 0,85 em 80% das caçadas (segurado até ela chegar a < 16 ou 12 s); o presságio 0,9 segurado 30 s; o vento que cai sem caçada 0,7 por 4 a 8 s (0 a 2 por noite, ≥ 180 s entre duas); na caçada a < 32, 0,4 + 0,6 × intensidade/100; manda só na subida (≥ 0,05) e no máximo 1 vez por segundo | JUnit: o aviso com o Medo entre 70% e 90% das caçadas; nenhuma queda sem caçada a < 180 s da outra |
| V5-19 | os pulsos de Escuridão | `MenteDaNoite` | só no auge: intensidade ≥ 85 e a caçadora a ≤ 12 blocos (nunca antes do contato); 3 a 5 s; ≥ 45 s entre dois; o efeito do jogo (a escala de acessibilidade do cliente vale) | JUnit: nenhum pulso sem a caçadora perto; o intervalo |
| V5-20 | a seleção pelo contexto | `SelecaoPeloContexto` (o filtro) e a escolha da V2 | o jogador no alto → a que escala; no buraco fechado → a que cava; no interior → a pegada ≤ 1,5 × o corredor e nenhuma gigante; a V2 põe a silenciosa nunca na N1 e N2 e afrouxa o contexto por último, dizendo a folga | JUnit: o filtro de cada lugar; a escolha que não serve ao contexto diz a folga |
| V5-21 | a memória do jogador | a `Assinaturas.Memoria` da V2, no `EstadoDaNoite` | nunca uma assinatura já vista (o conjunto inteiro, 8 bytes cada); gravada quando o jogador a vê | JUnit (1.000 noites pela seleção do diretor): 0 repetidas (a V2 mediu 0 em 100.000) |
| V5-22 | o grupo | `MenteDaNoite` | o teto de caçadoras do grupo (os jogadores a < 16) = min(3, o maior plano do grupo + ⌊n/2⌋) | JUnit: 1, 2, 3 e 4 jogadores |
| V5-23 | a atração por ficar | `EstadoDaNoite` | +1 degrau por noite seguida a ≤ 64 blocos da âncora, teto +2; mudar de lugar zera | JUnit: a conta |
| V5-24 | a dificuldade | `Escalada` | Fácil: as caçadas × 0,7 e o atordoado × 1,3 (a V4 lê); Difícil: um degrau à frente; Pacífico: enterram, nada nasce, a noite não conta | JUnit; GameTest (o Pacífico) |
| V5-25 | os títulos | `TitulosDaNoite` | "Noite N" às 13.000 (N = a sequência + 1); "Noite N sobrevivida — recorde: M" às 23.459, só para quem a noite contou | JUnit: as bordas (12.999 não, 13.000 sim; o salto por cima não); GameTest: o título nas bordas |
| V5-26 | as conquistas | `ConquistasDaNoite`, `data/devilsden_criaturas/advancements/noite/` | a aba "Devils Den" e 7: A primeira noite, Ela voltou (ela levanta do 1º atordoamento a ≤ 32 blocos), A luz (o 1º recuo do facho: a V4 chama), O fogo (o 1º atordoamento pelo fogo a ≤ 32), No escuro (uma noite com caçada, sobrevivida, sem luz na mão), Noite 7, Noite 30 | GameTest: "Ela voltou"; o JSON carrega (as 8) |
| V5-27 | o kit da 1ª noite | `KitDaPrimeiraNoite` | 4 tochas e 2 pães na 1ª entrada no mundo Devils Den (não é loot); a marca no estado do jogador | GameTest: dá uma vez, nunca duas |
| V5-28 | o que cai de noite | `MorteNaNoite` | os itens da morte de noite (12.600 a 23.459) com o `setExtendedLifetime` (10 min, até o dia) | GameTest: a idade negativa |
| V5-29 | o chamado do crepúsculo | `MenteDaNoite` → `SonsDoDiretor` | um som longe às 11.800 (60 s antes das 13.000); o som é da V6 (o gancho, mudo até ela) | JUnit: 1 por noite, só se presente às 11.800 |
| V5-30 | o registro | `RegistroDaNoite`, `/dd criatura registrar NOME` | o CSV `saida/NOME/noite.csv`: a hora, o tique, o relógio, o dia, o degrau, o jogador, o evento, a distância, a luz, a fome, a vida, a intensidade, o detalhe | no jogo: as linhas da rodada |
| V5-31 | os comandos | `ComandosCriaturaDiretor` | `/dd criatura registrar NOME` (e `parar`), `/dd criatura diretor`, `/dd criatura noite N`, `/dd criatura encenar TIPO` (sinal, vulto, revelacao, caca, ensino) | GameTest: os subcomandos na árvore |
| V5-32 | nada no disco | a V0 e o diretor | 0 criaturas gravadas | no jogo: o `lab/entidades_no_save.py` depois do `save-all flush` |

## 3. As linhas do pacote 2 (a calibração; o medido em 20/11/2026, o doc 21, a seção 8)

| id | a peça | o número de partida | como se mede | o medido (20/11/2026) |
|---|---|---|---|---|
| V5-P2-01 | o dano virtual (o modo de medida) | o `ALLOW_DAMAGE` registra o dano que seria e devolve falso; a fome com a morte cancelada | o CSV | feito (`ModoDeMedida`): o golpe virtual com a armadura, a vida que vale no diretor e no CSV, a cura pelas regras do `FoodData`, a morte virtual com a graça (ou imortal), a morte cancelada pelo `ALLOW_DEATH`; 4 mortes virtuais nas 6 noites, 0 canceladas |
| V5-P2-02 | a morte por caçada (as metas) | parado 40 a 70% (N3); fugindo sem luz 10 a 25%; com a luz e o fogo < 5%; o abrigo sem defesa rompido em ≥ 50% das N5 | o jogador sintético, ≥ 100 caçadas por política | 1.152 caçadas em 2 calibrações: o PARADO **100%** (104 de 104) ✗; o CORREDOR **0%** (0 de 104; 0 de 80 com o alerta 16 e 0 de 80 com o 12) ✗; a TOCHA **0%** (0 de 104) ✓; a caixa (N5) **rompida em 104 de 104** ✓ (morto 42%); o LUTADOR (sem meta) 81%. O que sai da meta é a caça (a V4), não o diretor: a seção 8.8 |
| V5-P2-03 | as noites medidas | uma por roteiro (`medida_alpha_v5_<n>`, o passo `limite`): a rua, o prédio, o ermo, o vulcão | o CSV deste pacote | 6 noites N3 (`alpha-v5-medida`): o horário do diretor todo dentro das faixas (os sinais 4 a 7, os vultos 1 a 2 a 24 a 48 blocos, a 1ª pista 50 a 86 s, o nascer 194 a 274 s a 29 a 46 blocos na luz 0, ≥ 14 s do aviso ao contato); o parado morreu nas 3 (16 a 30 s depois de nascer; o "escritório" ficou na rua: o `dd decoracao ir` sem o índice) e na noite DENTRO, refeita no depósito de um mercado (39 s; o contato 22 s; dentro, 0 vultos: não há lugar à vista), quem fugiu sobreviveu nas 2, quem bateu morreu; o vulcão não vira refúgio (a Q13); nada no disco |
| V5-P2-04 | o tempo presa | p95 < 1 s por minuto de perseguição nos 10 interiores densos | a medida | 7 minutos de perseguição em 8 lugares densos (o `alpha-v5-presa-b` e a avenida; a plataforma do metrô e o galpão mobiliados não existem a 8.000 blocos): os segundos presa por minuto [2, 0, 3, 0, 0, 3, 2], o **p95 3 s** ✗ (o campo aberto: 1 s); 8 saídas de emergência da V4 (cada uma resolve em 2 s); a proposta à V4: a navegação entre os móveis |
| V5-P2-05 | o custo do tique | 5 criaturas numa metrópole de noite contra nenhuma | a `maquina-sozinha` | a avenida à meia-noite, 1.200 tiques cada: sem criatura 3,45 ms (a média); 5 caçando o parado 3,67 (+0,22); 5 e ele fugindo 4,14 (+0,69; o pior 30 ms); sem de novo 3,52 (a deriva +0,07): menos de 1,5% do tique |
| V5-P2-06 | os parâmetros num arquivo | uma linha por degrau (o `ParametrosDaNoite` de hoje vira dado) | o CSV contra a tabela | feito: o `degraus.csv` (os mesmos valores; o `DegrausDaNoiteTest`); o `MEDO_CACADA_SEGURA` de 2 para 8 s; o resto fica (a seção 8.8) |
